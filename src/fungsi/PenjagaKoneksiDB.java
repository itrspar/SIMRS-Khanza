package fungsi;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.sql.SQLTransientConnectionException;
import java.sql.Statement;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * [juli] Penjaga koneksi database utama (koneksiDB.condb()) untuk kasus listrik padam / switch mati:
 * jaringan ke server putus beberapa menit, sementara server dan PC klien tetap hidup (UPS).
 *
 * Masalah lama:
 * - Setiap form/sekuel menyimpan hasil condb() di field; setelah sambung ulang mereka tetap memegang
 *   koneksi lama yang mati -> "No operations allowed after connection closed" terus sampai aplikasi ditutup.
 * - Kueri yang sedang berjalan saat jaringan putus bisa menggantung sampai socketTimeout (10 menit) di EDT.
 * - Sesi lama di server (yang tak tahu kliennya hilang) tetap hidup berjam-jam, menahan kunci baris
 *   transaksi yang belum selesai -> PC lain ikut "Lock wait timeout".
 * - Petugas tidak tahu data belum tersimpan (pesan hanya di konsol, atau "kemungkinan data sama").
 *
 * Cara kerja:
 * - condb() mengembalikan SATU proxy tetap (KompatDriver.bungkusTetap) yang setiap panggilan mengambil
 *   koneksi asli terkini dari sini. Koneksi asli boleh diganti tanpa form tahu.
 * - Galat jaringan (SQLState 08xxx dsb.) dari koneksi mana pun dilaporkan ke laporPutus(): status PUTUS,
 *   koneksi lama diputus paksa, pita merah tampil. Selama PUTUS setiap kueri langsung gagal (tidak menggantung).
 * - Thread penjaga (latar) tiap 3 detik: saat PUTUS mencoba sambung ulang; saat normal memeriksa kueri yang
 *   berjalan > 15 detik dan memastikan server masih bisa dihubungi (bila 2x gagal: koneksi diputus paksa
 *   supaya EDT lepas dari kueri yang menggantung).
 * - Setelah tersambung lagi: sesi lama di server di-KILL (transaksi setengah jalan di-rollback server,
 *   kunci dilepas), pita hijau tampil.
 * - Transaksi (setAutoCommit(false)) yang terpotong putus: semua kueri berikutnya ditolak sampai aplikasi
 *   memanggil rollback()/setAutoCommit(true); commit() ditolak. Mencegah sisa transaksi tersimpan setengah.
 */
public final class PenjagaKoneksiDB {
    static final String PESAN_PUTUS="Sambungan ke server database terputus (menunggu sambung ulang otomatis)";
    static final String PESAN_TRANSAKSI="Transaksi dibatalkan karena sambungan ke server database sempat terputus; data tidak tersimpan";

    private static final long BATAS_DIAM=60_000;      // koneksi diam > 60 dtk dicek isValid sebelum dipakai
    private static final long BATAS_EKSEKUSI=15_000;  // kueri > 15 dtk -> pastikan server masih bisa dihubungi
    private static final long JEDA_CEK_SERVER=10_000;  // cek server saat kueri lama, paling sering tiap 10 dtk
    private static final int TIMEOUT_PROBE=2_000;

    private static final Object KUNCI=new Object();
    private static volatile Connection asli;
    private static volatile long idSesi=-1, idSesiLama=-1;
    private static volatile boolean putus=false, transaksiPutus=false, autoCommit=true, ditutup=false;
    private static volatile long putusSejak=0, terakhirDipakai=System.currentTimeMillis(), terakhirCekServer=0;
    private static volatile int gagalCekServer=0;
    private static volatile String host="", port="3306";
    private static final ConcurrentHashMap<Long,Long> eksekusi=new ConcurrentHashMap<>();
    private static final AtomicLong nomor=new AtomicLong();
    private static ScheduledExecutorService penjaga;

    private PenjagaKoneksiDB(){}

    /** Dipanggil koneksiDB setelah koneksi pertama berhasil. */
    static void pasangAwal(Connection c,String hostServer,String portServer){
        synchronized(KUNCI){
            host=hostServer==null?"":hostServer.trim();
            port=portServer==null||portServer.trim().isEmpty()?"3306":portServer.trim();
            asli=c;
            idSesi=bacaIdSesi(c);
            putus=false;
            ditutup=false;
            terakhirDipakai=System.currentTimeMillis();
            if(penjaga==null){
                penjaga=Executors.newSingleThreadScheduledExecutor(r->{
                    Thread t=new Thread(r,"PenjagaKoneksiDB");
                    t.setDaemon(true);
                    return t;
                });
                penjaga.scheduleWithFixedDelay(PenjagaKoneksiDB::periksa,3,3,TimeUnit.SECONDS);
            }
        }
    }

    /** Sumber koneksi asli bagi proxy tetap. Melempar SQLException segera bila sedang putus. */
    static Connection ambil() throws SQLException {
        if(putus){
            throw new SQLException(PESAN_PUTUS,"08S01");
        }
        if(transaksiPutus){
            throw new SQLException(PESAN_TRANSAKSI,"08S01");
        }
        Connection c=asli;
        long kini=System.currentTimeMillis();
        if(c==null||c.isClosed()){
            c=sambungSekarang(c);
        }else if(kini-terakhirDipakai>BATAS_DIAM){
            // lama tidak dipakai: bisa saja sudah diputus server (wait_timeout) atau jaringan sempat hilang
            boolean sehat;
            try {
                sehat=c.isValid(3);
            } catch (SQLException e) {
                sehat=false;
            }
            if(!sehat){
                c=sambungSekarang(c);
            }
        }
        terakhirDipakai=kini;
        return c;
    }

    /** Sambung ulang sinkron (jalur ambil()); hanya bila server terjangkau, supaya EDT tidak menggantung lama. */
    private static Connection sambungSekarang(Connection lama) throws SQLException {
        synchronized(KUNCI){
            Connection kini=asli;
            if(kini!=null&&kini!=lama&&!putus&&!kini.isClosed()){
                return kini; // thread lain sudah menggantinya
            }
            if(putus){
                throw new SQLException(PESAN_PUTUS,"08S01");
            }
            if(!serverTerjangkau()){
                laporPutus(lama,null);
                throw new SQLException(PESAN_PUTUS,"08S01");
            }
            try {
                Connection baru=koneksiDB.bukaKoneksiAsli();
                if(!autoCommit){
                    baru.setAutoCommit(false);
                }
                long idBaru=bacaIdSesi(baru);
                long idLama=idSesi;
                asli=baru;
                idSesi=idBaru;
                tutupPaksa(lama);
                bunuhSesi(baru,idLama);
                return baru;
            } catch (SQLException e) {
                laporPutus(lama,e);
                throw new SQLException(PESAN_PUTUS,"08S01",e);
            }
        }
    }

    /**
     * Dipanggil proxy (KompatDriver) setiap kali galat jaringan muncul dari koneksi gagal.
     * Galat dari koneksi lama yang sudah diganti diabaikan.
     */
    static void laporPutus(Connection gagal,Throwable sebab){
        boolean baruPutus=false;
        long sejak;
        synchronized(KUNCI){
            if(ditutup||putus){
                return;
            }
            if(gagal!=null&&gagal!=asli){
                return;
            }
            putus=true;
            baruPutus=true;
            putusSejak=System.currentTimeMillis();
            if(!autoCommit){
                transaksiPutus=true;
            }
            idSesiLama=idSesi;
            Connection c=asli;
            asli=null;
            tutupPaksa(c);
            sejak=putusSejak;
        }
        if(baruPutus){
            System.out.println("Notifikasi : sambungan ke server database terputus"+(sebab==null?"":" ("+sebab+")")+". Menyambung ulang otomatis...");
            StatusSambunganDB.putus(sejak);
            ScheduledExecutorService p=penjaga;
            if(p!=null){
                try {
                    p.execute(PenjagaKoneksiDB::cobaSambung); // langsung coba (kasus koneksi diputus server, jaringan sehat)
                } catch (Exception e) {
                }
            }
        }
    }

    /** Tugas berkala thread penjaga. */
    private static void periksa(){
        try {
            if(ditutup){
                return;
            }
            if(putus){
                cobaSambung();
                return;
            }
            long kini=System.currentTimeMillis();
            long tertua=Long.MAX_VALUE;
            for(Long mulai:eksekusi.values()){
                if(mulai<tertua){
                    tertua=mulai;
                }
            }
            if(tertua==Long.MAX_VALUE||kini-tertua<BATAS_EKSEKUSI){
                gagalCekServer=0;
                return;
            }
            if(kini-terakhirCekServer<JEDA_CEK_SERVER){
                return;
            }
            terakhirCekServer=kini;
            // kueri berjalan lama: laporan berat (wajar) atau jaringan putus (menggantung)?
            // Dicek dengan sambungan JDBC sungguhan, bukan sekadar TCP, agar tidak menambah hitungan
            // max_connect_errors di server.
            boolean sehat=false;
            if(serverTerjangkau()){
                try (Connection uji=koneksiDB.bukaKoneksiAsli()) {
                    sehat=uji.isValid(3);
                } catch (Exception e) {
                    sehat=false;
                }
            }
            if(sehat){
                gagalCekServer=0;
            }else if(++gagalCekServer>=2){
                gagalCekServer=0;
                laporPutus(asli,new SQLException("server database tidak merespons saat kueri berjalan","08S01"));
            }
        } catch (Throwable t) {
            System.out.println("Notifikasi : PenjagaKoneksiDB "+t);
        }
    }

    private static void cobaSambung(){
        if(!putus||ditutup){
            return;
        }
        if(!serverTerjangkau()){
            return;
        }
        Connection baru=null;
        try {
            baru=koneksiDB.bukaKoneksiAsli();
            long idBaru=bacaIdSesi(baru);
            long idLama;
            synchronized(KUNCI){
                if(!putus||ditutup){
                    tutupPaksa(baru);
                    return;
                }
                if(!autoCommit){
                    baru.setAutoCommit(false);
                }
                idLama=idSesiLama;
                asli=baru;
                idSesi=idBaru;
                idSesiLama=-1;
                terakhirDipakai=System.currentTimeMillis();
                putus=false;
            }
            bunuhSesi(baru,idLama);
            long lama=(System.currentTimeMillis()-putusSejak)/1000;
            System.out.println("Notifikasi : sambungan ke server database pulih setelah "+lama+" detik.");
            StatusSambunganDB.pulih();
        } catch (Exception e) {
            if(baru!=null&&baru!=asli){
                tutupPaksa(baru);
            }
        }
    }

    /**
     * Sesi lama di server tidak tahu kliennya hilang; bila sedang dalam transaksi ia menahan kunci baris
     * berjam-jam. KILL membuat server me-rollback transaksi itu dan melepas kuncinya.
     * User boleh meng-KILL sesi miliknya sendiri tanpa hak PROCESS/SUPER.
     */
    private static void bunuhSesi(Connection baru,long id){
        if(id<=0||baru==null){
            return;
        }
        try (Statement st=baru.createStatement()) {
            st.execute("KILL CONNECTION "+id);
            System.out.println("Notifikasi : sesi database lama #"+id+" dihentikan (transaksi setengah jalan dibatalkan server).");
        } catch (SQLException e) {
            // "Unknown thread id": server sudah menutupnya sendiri -> tidak apa-apa
        }
    }

    private static long bacaIdSesi(Connection c){
        if(c==null){
            return -1;
        }
        try (Statement st=c.createStatement(); ResultSet rs=st.executeQuery("SELECT CONNECTION_ID()")) {
            return rs.next()?rs.getLong(1):-1;
        } catch (SQLException e) {
            return -1;
        }
    }

    private static void tutupPaksa(Connection c){
        if(c==null){
            return;
        }
        try {
            // abort() memutus soket seketika: thread yang sedang menunggu jawaban server ikut lepas
            c.abort(r->{
                Thread t=new Thread(r,"TutupKoneksiDB");
                t.setDaemon(true);
                t.start();
            });
        } catch (Throwable e) {
            try {
                c.close();
            } catch (Throwable e2) {
            }
        }
    }

    /** true hanya bila sambungan TCP ke port database benar-benar terbentuk (ditolak / timeout = tidak). */
    private static boolean serverTerjangkau(){
        if(host.isEmpty()){
            return true;
        }
        try (Socket s=new Socket()) {
            s.connect(new InetSocketAddress(host,Integer.parseInt(port)),TIMEOUT_PROBE);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ---- dipakai proxy tetap untuk method Connection yang bersifat status/transaksi ----

    static boolean autoCommitDiminta(){
        return autoCommit;
    }

    static void setAutoCommit(boolean b) throws SQLException {
        autoCommit=b;
        if(transaksiPutus){
            // aplikasi menutup transaksi yang terpotong: anggap dibatalkan
            transaksiPutus=false;
            Connection c=asli;
            if(c!=null&&!putus){
                try {
                    c.rollback();
                } catch (SQLException e) {
                }
                try {
                    c.setAutoCommit(b);
                } catch (SQLException e) {
                    tanganiGalat(c,e);
                }
            }
            return;
        }
        Connection c=ambil();
        try {
            c.setAutoCommit(b);
        } catch (SQLException e) {
            tanganiGalat(c,e);
            throw e;
        }
    }

    static void commit() throws SQLException {
        if(transaksiPutus){
            throw new SQLException(PESAN_TRANSAKSI,"08S01");
        }
        Connection c=ambil();
        try {
            c.commit();
        } catch (SQLException e) {
            tanganiGalat(c,e);
            throw e;
        }
    }

    static void rollback() throws SQLException {
        if(transaksiPutus){
            transaksiPutus=false;
            Connection c=asli;
            if(c!=null&&!putus){
                try {
                    c.rollback();
                } catch (SQLException e) {
                }
            }
            return; // sisa transaksi di sesi lama di-rollback server (KILL)
        }
        Connection c=ambil();
        try {
            c.rollback();
        } catch (SQLException e) {
            tanganiGalat(c,e);
            throw e;
        }
    }

    static boolean sehat(int detik){
        Connection c=asli;
        if(putus||c==null){
            return false;
        }
        try {
            return c.isValid(detik);
        } catch (SQLException e) {
            return false;
        }
    }

    static void tanganiGalat(Connection milik,Throwable t){
        if(apakahPutus(t)){
            laporPutus(milik,t);
        }
    }

    static long mulaiEksekusi(){
        long n=nomor.incrementAndGet();
        eksekusi.put(n,System.currentTimeMillis());
        return n;
    }

    static void selesaiEksekusi(long n){
        eksekusi.remove(n);
    }

    /** Apakah galat ini karena sambungan ke server (bukan kesalahan data/query)? */
    public static boolean apakahPutus(Throwable t){
        int batas=0;
        while(t!=null&&batas++<10){
            if(t instanceof SQLNonTransientConnectionException||t instanceof SQLTransientConnectionException){
                return true;
            }
            String kelas=t.getClass().getName();
            if(kelas.endsWith("CommunicationsException")||kelas.endsWith("ConnectionIsClosedException")){
                return true;
            }
            if(t instanceof SQLException){
                String state=((SQLException) t).getSQLState();
                if(state!=null&&state.startsWith("08")){
                    return true;
                }
            }
            String pesan=t.getMessage();
            if(pesan!=null&&(pesan.contains("No operations allowed after connection closed")
                    ||pesan.contains("Communications link failure")||pesan.contains(PESAN_PUTUS))){
                return true;
            }
            t=t.getCause();
        }
        return false;
    }

    /**
     * Untuk jalur simpan (sekuel): bila galat karena sambungan putus, tampilkan pesan yang jelas ke petugas
     * dan kembalikan true (pemanggil tidak perlu menampilkan pesan "data sama"/"kesalahan query").
     */
    public static boolean tangani(Throwable t){
        if(!apakahPutus(t)){
            return false;
        }
        StatusSambunganDB.dialogBelumTersimpan(transaksiPutus||(t.getMessage()!=null&&t.getMessage().contains(PESAN_TRANSAKSI)),putusSejak);
        return true;
    }

    public static boolean sedangPutus(){
        return putus;
    }

    /** Dipanggil koneksiDB.closeConnection() saat aplikasi ditutup. */
    static void tutup(){
        Connection c;
        synchronized(KUNCI){
            ditutup=true;
            c=asli;
            asli=null;
            if(penjaga!=null){
                penjaga.shutdownNow();
                penjaga=null;
            }
        }
        if(c!=null){
            try {
                c.close();
                System.out.println("Koneksi database ditutup.");
            } catch (SQLException e) {
                System.out.println("Gagal menutup koneksi: "+e.getMessage());
            }
        }
    }
}
