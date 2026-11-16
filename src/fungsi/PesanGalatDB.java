package fungsi;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * [juli] Menerjemahkan galat MySQL/MariaDB menjadi pesan yang dipahami petugas
 * (mis. "Isian 'Letak' terlalu panjang, maksimal 50 karakter") alih-alih
 * "Ada kesalahan Query" / teks mentah di konsol. Detail teknis tetap tersedia lewat tombol "Detail untuk IT".
 *
 * Dua jalur:
 * - dariProxy(): dipanggil KompatDriver saat INSERT/UPDATE/DELETE di koneksi utama gagal. Hanya galat yang
 *   TIDAK PERNAH disengaja (terlalu panjang, wajib isi, format, tanda petik, struktur DB, data terkunci)
 *   yang langsung ditampilkan, dan hanya di EDT (aksi petugas). Berlaku untuk semua form, termasuk yang
 *   tidak lewat sekuel.
 * - tampilkan(): dipakai sekuel di tempat yang memang menampilkan pesan gagal; juga menerjemahkan duplikat
 *   dan relasi (yang di jalur lain bisa sengaja dipakai sebagai "coba insert, kalau ada lalu update").
 * Galat yang sudah ditampilkan ditandai, jadi tidak muncul dua kali.
 */
public final class PesanGalatDB {
    private static final Set<Throwable> SUDAH=Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Map<String,Long> TERAKHIR=new ConcurrentHashMap<>();
    private static final Map<String,String[]> INFO_KOLOM=new ConcurrentHashMap<>();

    // galat yang tidak pernah merupakan alur normal -> aman ditampilkan langsung dari proxy
    private static final Set<Integer> KERAS=Set.of(1406,1048,1364,1366,1292,1264,1265,1146,1054,1136,1064,1142,1143,1044,1205,1213,1690);

    private static final Pattern P_TOO_LONG=Pattern.compile("Data too long for column '([^']+)'");
    private static final Pattern P_NULL=Pattern.compile("Column '([^']+)' cannot be null");
    private static final Pattern P_DEFAULT=Pattern.compile("Field '([^']+)' doesn't have a default value");
    private static final Pattern P_INCORRECT=Pattern.compile("Incorrect (\\w+) value: '(.*?)' for column (?:`[^`]*`\\.)*[`']?([^`'.\\s]+)[`']?");
    private static final Pattern P_RANGE=Pattern.compile("Out of range value for column '([^']+)'");
    private static final Pattern P_TRUNC=Pattern.compile("Data truncated for column '([^']+)'");
    private static final Pattern P_DUP=Pattern.compile("Duplicate entry '(.*)' for key '(?:[^'.]+\\.)?([^']+)'");
    private static final Pattern P_FK=Pattern.compile("\\(`[^`]*`\\.`([^`]+)`, CONSTRAINT `[^`]*` FOREIGN KEY \\(`([^`]+)`\\) REFERENCES `([^`]+)`");
    private static final Pattern P_TABEL_TIDAK_ADA=Pattern.compile("Table '(?:[^.']*\\.)?([^']+)' doesn't exist");
    private static final Pattern P_KOLOM_TIDAK_ADA=Pattern.compile("Unknown column '(?:[^'.]+\\.)?([^']+)'");
    private static final Pattern P_TABEL_SQL=Pattern.compile("^\\s*(?:insert\\s+(?:ignore\\s+)?into|replace\\s+into|update|delete\\s+from)\\s+`?(\\w+)`?",Pattern.CASE_INSENSITIVE);

    private PesanGalatDB(){}

    /** Hasil terjemahan: judul, isi untuk petugas. */
    public static final class Pesan {
        public final String judul,isi;
        Pesan(String judul,String isi){ this.judul=judul; this.isi=isi; }
        @Override public String toString(){ return judul+" | "+isi; }
    }

    // ------------------------------------------------------------------ jalur proxy

    /** Dipanggil KompatDriver saat eksekusi di koneksi utama gagal. sql boleh null. */
    static void dariProxy(Throwable t,String sql){
        try {
            if(sql==null||PenjagaKoneksiDB.apakahPutus(t)){
                return;
            }
            String aksi=aksiDariSql(sql);
            if(aksi==null){
                return; // SELECT dsb.: bisa saja dipakai sengaja (cek struktur), jangan ganggu petugas
            }
            SQLException e=sqlException(t);
            if(e==null||!KERAS.contains(e.getErrorCode())){
                return;
            }
            if(!SwingUtilities.isEventDispatchThread()||GraphicsEnvironment.isHeadless()){
                return; // proses latar (service, timer thread): tidak memunculkan dialog
            }
            tampilkanSekarang(e,aksi,tabelDariSql(sql),null);
        } catch (Throwable x) {
            System.out.println("Notifikasi : PesanGalatDB "+x);
        }
    }

    // ------------------------------------------------------------------ jalur sekuel

    /**
     * Untuk sekuel: tampilkan pesan yang sesuai untuk galat ini.
     * aksi: "menyimpan" / "mengubah" / "menghapus" / "menjalankan"; tabelAtauSql: nama tabel atau teks SQL;
     * sama: nama data kunci (mis. "No.Rawat"), boleh null.
     */
    public static void tampilkan(Throwable t,String aksi,String tabelAtauSql,String sama){
        try {
            if(PenjagaKoneksiDB.tangani(t)){
                return;
            }
            if(t!=null&&SUDAH.contains(t)){
                return;
            }
            String tabel=tabelAtauSql;
            if(tabel!=null&&tabel.trim().contains(" ")){
                String a=aksiDariSql(tabel);
                tabel=tabelDariSql(tabel);
                if(a!=null&&"menjalankan".equals(aksi)){
                    aksi=a;
                }
            }
            if(GraphicsEnvironment.isHeadless()){
                System.out.println("Notifikasi : "+terjemah(t,aksi,tabel,sama));
                return;
            }
            final String ak=aksi,tb=tabel;
            if(SwingUtilities.isEventDispatchThread()){
                tampilkanSekarang(t,ak,tb,sama);
            }else{
                SwingUtilities.invokeLater(()->tampilkanSekarang(t,ak,tb,sama));
            }
        } catch (Throwable x) {
            System.out.println("Notifikasi : PesanGalatDB "+x);
        }
    }

    // ------------------------------------------------------------------ penerjemah

    /** Terjemahkan galat menjadi pesan petugas (tanpa menampilkan). Dipakai juga untuk uji. */
    public static Pesan terjemah(Throwable t,String aksi,String tabel,String sama){
        String belum=belumKalimat(aksi);
        String judul="Gagal "+(aksi==null?"menyimpan":aksi)+" data";
        judul=Character.toUpperCase(judul.charAt(0))+judul.substring(1);
        SQLException e=sqlException(t);
        if(e==null){
            return new Pesan(judul,belum+"\n\nTerjadi kesalahan pada aplikasi. Hubungi IT dan tekan \"Detail untuk IT\".");
        }
        String m=e.getMessage()==null?"":e.getMessage();
        int kode=e.getErrorCode();
        Matcher x;
        switch(kode){
            case 1406: {
                String kol=cari(P_TOO_LONG,m,1);
                String[] info=infoKolom(tabel,kol);
                String batas=info!=null&&info[1]!=null?"maksimal "+info[1]+" karakter":"melebihi batas";
                return new Pesan(judul,belum+"\n\nIsian \""+label(kol)+"\" terlalu panjang ("+batas+").\n"+
                        "Perpendek isian tersebut, lalu simpan lagi.");
            }
            case 1048:
            case 1364: {
                String kol=kode==1048?cari(P_NULL,m,1):cari(P_DEFAULT,m,1);
                return new Pesan(judul,belum+"\n\nIsian \""+label(kol)+"\" wajib diisi.\nLengkapi isian tersebut, lalu simpan lagi.");
            }
            case 1366:
            case 1292: {
                x=P_INCORRECT.matcher(m);
                if(x.find()){
                    String jenis=x.group(1).toLowerCase(Locale.ROOT), nilai=x.group(2), kol=x.group(3);
                    String harus;
                    if(jenis.contains("date")||jenis.contains("time")){
                        harus="harus berisi tanggal/jam yang benar";
                    }else if(jenis.contains("int")||jenis.contains("decimal")||jenis.contains("double")||jenis.contains("float")){
                        harus="harus berisi angka";
                    }else{
                        harus="berisi nilai yang tidak sesuai";
                    }
                    return new Pesan(judul,belum+"\n\nIsian \""+label(kol)+"\" "+harus+" (isian saat ini: \""+potong(nilai)+"\").\n"+
                            "Perbaiki isian tersebut, lalu simpan lagi.");
                }
                return new Pesan(judul,belum+"\n\nAda isian dengan format yang tidak sesuai (angka atau tanggal).\nPeriksa kembali isian, lalu simpan lagi.");
            }
            case 1264: {
                String kol=cari(P_RANGE,m,1);
                return new Pesan(judul,belum+"\n\nNilai pada isian \""+label(kol)+"\" terlalu besar / di luar batas.\nPeriksa kembali angka tersebut.");
            }
            case 1265: {
                String kol=cari(P_TRUNC,m,1);
                String[] info=infoKolom(tabel,kol);
                if(info!=null&&info[2]!=null&&info[2].toLowerCase(Locale.ROOT).startsWith("enum(")){
                    return new Pesan(judul,belum+"\n\nPilihan pada isian \""+label(kol)+"\" tidak dikenali.\nPilihan yang boleh: "+
                            info[2].substring(5,info[2].length()-1).replace("','","', '")+".");
                }
                return new Pesan(judul,belum+"\n\nIsian \""+label(kol)+"\" tidak sesuai (terpotong / format salah).\nPeriksa kembali isian tersebut.");
            }
            case 1062: {
                x=P_DUP.matcher(m);
                String nilai=x.find()?x.group(1):"";
                String kunci=sama!=null&&!sama.trim().isEmpty()?sama.trim():"data";
                return new Pesan(judul,belum+"\n\n"+kunci+" \""+potong(nilai)+"\" sudah tercatat sebelumnya"+
                        (tabel==null?"":" di "+label(tabel))+".\nGunakan tombol Ganti/Edit untuk mengubah data yang sudah ada, atau periksa kembali isian.");
            }
            case 1451: {
                x=P_FK.matcher(m);
                String anak=x.find()?x.group(1):null;
                return new Pesan(judul,belum+"\n\nData ini masih dipakai"+(anak==null?" di data lain":" di data \""+label(anak)+"\"")+".\n"+
                        "Hapus/ubah dulu data yang memakainya, baru ulangi.");
            }
            case 1452: {
                x=P_FK.matcher(m);
                if(x.find()){
                    return new Pesan(judul,belum+"\n\nIsian \""+label(x.group(2))+"\" tidak ditemukan di data induk \""+label(x.group(3))+"\".\n"+
                            "Pilih data yang sudah terdaftar (gunakan tombol cari), lalu simpan lagi.");
                }
                return new Pesan(judul,belum+"\n\nAda isian yang tidak ditemukan di data induknya.\nPilih data yang sudah terdaftar, lalu simpan lagi.");
            }
            case 1064:
                return new Pesan(judul,belum+"\n\nKemungkinan ada isian yang mengandung tanda petik ( ' ) atau garis miring terbalik ( \\ ).\n"+
                        "Hapus tanda tersebut dari isian, lalu simpan lagi. Bila masih gagal, hubungi IT.");
            case 1205:
            case 1213:
                return new Pesan(judul,belum+"\n\nData yang sama sedang diproses oleh pengguna lain.\nTunggu beberapa detik, lalu simpan lagi.");
            case 1142:
            case 1143:
            case 1044:
                return new Pesan(judul,belum+"\n\nAkun database aplikasi tidak punya izin untuk proses ini"+
                        (tabel==null?"":" (tabel "+tabel+")")+".\nHubungi IT.");
            case 1146: {
                String tb=cari(P_TABEL_TIDAK_ADA,m,1);
                return new Pesan(judul,belum+"\n\nTabel \""+(tb==null?tabel:tb)+"\" belum ada di database.\nDatabase perlu diperbarui. Hubungi IT.");
            }
            case 1054: {
                String kol=cari(P_KOLOM_TIDAK_ADA,m,1);
                return new Pesan(judul,belum+"\n\nStruktur database belum sesuai aplikasi (kolom \""+kol+"\" tidak ada"+
                        (tabel==null?"":" di tabel "+tabel)+").\nDatabase perlu diperbarui. Hubungi IT.");
            }
            case 1136:
                return new Pesan(judul,belum+"\n\nStruktur tabel"+(tabel==null?"":" \""+tabel+"\"")+" tidak sesuai dengan aplikasi (jumlah kolom berbeda).\n"+
                        "Database perlu diperbarui. Hubungi IT.");
            case 1690:
                return new Pesan(judul,belum+"\n\nHasil perhitungan angka di luar batas (mis. stok menjadi minus).\nPeriksa kembali jumlah yang dimasukkan.");
            default:
                return new Pesan(judul,belum+"\n\nTerjadi kesalahan database (kode "+kode+").\nHubungi IT dan tekan \"Detail untuk IT\".");
        }
    }

    // ------------------------------------------------------------------ tampilan

    private static void tampilkanSekarang(Throwable t,String aksi,String tabel,String sama){
        if(t!=null){
            if(SUDAH.contains(t)){
                return;
            }
            SUDAH.add(t);
        }
        SQLException e=sqlException(t);
        // galat sama berulang (mis. simpan per baris dalam perulangan): satu dialog per 10 detik
        String kunciUlang=(e==null?"?":e.getErrorCode()+"|"+e.getMessage())+"|"+tabel;
        long kini=System.currentTimeMillis();
        Long sebelum=TERAKHIR.get(kunciUlang);
        if(sebelum!=null&&kini-sebelum<10000){
            return;
        }
        TERAKHIR.put(kunciUlang,kini);
        if(TERAKHIR.size()>200){
            TERAKHIR.clear();
        }
        Pesan p=terjemah(t,aksi,tabel,sama);
        System.out.println("Notifikasi : "+(t==null?"":t.toString())+" -> "+p.isi.replace('\n',' '));
        Object[] tombol={"OK","Detail untuk IT"};
        int pilih=JOptionPane.showOptionDialog(null,p.isi,p.judul,JOptionPane.DEFAULT_OPTION,JOptionPane.WARNING_MESSAGE,null,tombol,tombol[0]);
        if(pilih==1){
            JTextArea ta=new JTextArea(detail(t,tabel));
            ta.setEditable(false);
            ta.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
            ta.setLineWrap(true);
            ta.setWrapStyleWord(true);
            JScrollPane sp=new JScrollPane(ta);
            sp.setPreferredSize(new Dimension(560,200));
            JOptionPane.showMessageDialog(null,sp,"Detail untuk IT (bisa disalin)",JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static String detail(Throwable t,String tabel){
        SQLException e=sqlException(t);
        StringBuilder sb=new StringBuilder();
        sb.append("Waktu     : ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append('\n');
        sb.append("Tabel     : ").append(tabel==null?"-":tabel).append('\n');
        if(e!=null){
            sb.append("Kode      : ").append(e.getErrorCode()).append("  (SQLState ").append(e.getSQLState()).append(")\n");
        }
        sb.append("Galat     : ").append(t==null?"-":t.getClass().getName()).append('\n');
        sb.append("Pesan     : ").append(t==null?"-":t.getMessage()).append('\n');
        return sb.toString();
    }

    // ------------------------------------------------------------------ bantu

    private static String belumKalimat(String aksi){
        if("menghapus".equals(aksi)){
            return "Data BELUM terhapus.";
        }
        if("mengubah".equals(aksi)){
            return "Perubahan data BELUM tersimpan.";
        }
        return "Data BELUM tersimpan.";
    }

    static String aksiDariSql(String sql){
        String s=sql.trim().toLowerCase(Locale.ROOT);
        if(s.startsWith("insert")||s.startsWith("replace")){
            return "menyimpan";
        }
        if(s.startsWith("update")){
            return "mengubah";
        }
        if(s.startsWith("delete")){
            return "menghapus";
        }
        return null;
    }

    static String tabelDariSql(String sql){
        return sql==null?null:cari(P_TABEL_SQL,sql,1);
    }

    private static SQLException sqlException(Throwable t){
        int batas=0;
        while(t!=null&&batas++<10){
            if(t instanceof SQLException){
                return (SQLException) t;
            }
            t=t.getCause();
        }
        return null;
    }

    private static String cari(Pattern p,String s,int grup){
        if(s==null){
            return null;
        }
        Matcher m=p.matcher(s);
        return m.find()?m.group(grup):null;
    }

    // singkatan nama kolom yang lazim di database Khanza
    private static final Map<String,String> SINGKATAN=Map.ofEntries(
        Map.entry("kd","Kode"),Map.entry("nm","Nama"),Map.entry("tgl","Tanggal"),Map.entry("jk","Jenis Kelamin"),
        Map.entry("jns","Jenis"),Map.entry("stts","Status"),Map.entry("sts","Status"),Map.entry("ket","Keterangan"),
        Map.entry("almt","Alamat"),Map.entry("no","No."),Map.entry("jml","Jumlah"),Map.entry("pj","Penanggung Jawab"),
        Map.entry("td","TD"),Map.entry("bb","BB"),Map.entry("tb","TB"),Map.entry("gcs","GCS"),Map.entry("rr","RR"),
        Map.entry("spo2","SpO2"),Map.entry("nip","NIP"),Map.entry("nik","NIK"),Map.entry("rm","RM"),Map.entry("sep","SEP"),
        Map.entry("bpjs","BPJS"),Map.entry("icd","ICD"),Map.entry("hpht","HPHT"),Map.entry("tp","TP"),Map.entry("djj","DJJ"),
        Map.entry("tfu","TFU"),Map.entry("lila","LILA"),Map.entry("imt","IMT"),Map.entry("ttv","TTV"));

    /** "pemeriksaan_kebidanan_letak" -> "Pemeriksaan Kebidanan Letak", "tgl_lahir" -> "Tanggal Lahir" */
    static String label(String kolom){
        if(kolom==null||kolom.isEmpty()){
            return "?";
        }
        String[] k=kolom.replace('`',' ').trim().split("[_\\s]+");
        StringBuilder sb=new StringBuilder();
        for(String w:k){
            if(w.isEmpty()){
                continue;
            }
            if(sb.length()>0){
                sb.append(' ');
            }
            String s=SINGKATAN.get(w.toLowerCase(Locale.ROOT));
            if(s!=null){
                sb.append(s);
            }else{
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
            }
        }
        return sb.toString();
    }

    private static String potong(String s){
        if(s==null){
            return "";
        }
        return s.length()>40?s.substring(0,40)+"...":s;
    }

    /** {DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, COLUMN_TYPE} dari information_schema; null bila tidak ketemu. */
    private static String[] infoKolom(String tabel,String kolom){
        if(kolom==null||PenjagaKoneksiDB.sedangPutus()){
            return null;
        }
        String kunci=(tabel==null?"":tabel)+"."+kolom;
        String[] ada=INFO_KOLOM.get(kunci);
        if(ada!=null){
            return ada.length==0?null:ada;
        }
        String[] hasil=null;
        try {
            Connection c=koneksiDB.condb();
            String sql="SELECT DATA_TYPE,CHARACTER_MAXIMUM_LENGTH,COLUMN_TYPE FROM information_schema.COLUMNS "+
                    "WHERE TABLE_SCHEMA=DATABASE() AND COLUMN_NAME=?"+(tabel==null?"":" AND TABLE_NAME=?");
            try (PreparedStatement ps=c.prepareStatement(sql)) {
                ps.setString(1,kolom);
                if(tabel!=null){
                    ps.setString(2,tabel);
                }
                try (ResultSet rs=ps.executeQuery()) {
                    // tanpa nama tabel: hanya dipakai bila semua tabel yang punya kolom itu sepakat
                    while(rs.next()){
                        String[] r={rs.getString(1),rs.getString(2),rs.getString(3)};
                        if(hasil==null){
                            hasil=r;
                        }else if(!java.util.Objects.equals(hasil[1],r[1])||!java.util.Objects.equals(hasil[2],r[2])){
                            hasil=null;
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            hasil=null;
        }
        INFO_KOLOM.put(kunci,hasil==null?new String[0]:hasil);
        return hasil;
    }
}
