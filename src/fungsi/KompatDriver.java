package fungsi;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;

/**
 * Menyamakan perilaku MySQL Connector/J 8.x dengan driver 5.1 yang selama ini dipakai SIMRS:
 * - getString kolom DATE/DATETIME bernilai nol (0000-00-00) menjadi null, seperti
 *   zeroDateTimeBehavior=convertToNull di driver 5.1 (driver 8.x mengembalikan teks "0000-00-00");
 * - getString DATETIME/TIMESTAMP diakhiri ".0" seperti driver 5.1;
 * - getString DOUBLE/FLOAT memakai teks asli server (driver 8.x: "50000.0", "1.5E7");
 * - getObject DATETIME mengembalikan java.sql.Timestamp, bukan java.time.LocalDateTime;
 * - statement tanpa tipe eksplisit dibuat TYPE_SCROLL_INSENSITIVE agar rs.last()/beforeFirst() tetap boleh.
 * Pakai: connection=KompatDriver.bungkus(dataSource.getConnection());
 */
public final class KompatDriver {
    private static final Method BUAT_STATEMENT,SIAPKAN_STATEMENT,SIAPKAN_CALL;

    static {
        try {
            BUAT_STATEMENT=Connection.class.getMethod("createStatement",int.class,int.class);
            SIAPKAN_STATEMENT=Connection.class.getMethod("prepareStatement",String.class,int.class,int.class);
            SIAPKAN_CALL=Connection.class.getMethod("prepareCall",String.class,int.class,int.class);
        } catch (NoSuchMethodException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private KompatDriver(){}

    public static Connection bungkus(Connection c){
        return bungkus(c,true);
    }

    public static Connection bungkus(Connection c,boolean tanggalNolKeNull){
        if(c==null||Proxy.isProxyClass(c.getClass())){
            return c;
        }
        Penangan p=new Penangan(c,tanggalNolKeNull);
        p.proxy=Proxy.newProxyInstance(KompatDriver.class.getClassLoader(),new Class<?>[]{Connection.class},p);
        return (Connection) p.proxy;
    }

    /**
     * [juli] Proxy TETAP untuk koneksi utama (koneksiDB.condb()): setiap panggilan diteruskan ke koneksi asli
     * terkini dari PenjagaKoneksiDB, sehingga form yang menyimpan objek ini di field tetap jalan setelah
     * sambung ulang. Galat jaringan dilaporkan ke PenjagaKoneksiDB. Lihat PenjagaKoneksiDB.
     */
    static Connection bungkusTetap(){
        Penangan p=new Penangan(null,true);
        p.tetap=true;
        p.dijaga=true;
        p.proxy=Proxy.newProxyInstance(KompatDriver.class.getClassLoader(),new Class<?>[]{Connection.class},p);
        return (Connection) p.proxy;
    }

    private static final class Penangan implements InvocationHandler {
        private final Object asli;
        private final boolean tanggalNolKeNull;
        private Object proxy,induk;
        private int[] tipe;
        // [juli] tetap: proxy koneksi utama yang asli-nya diambil dari PenjagaKoneksiDB setiap panggilan;
        // dijaga: proxy ini (atau turunannya) milik koneksi utama -> galat jaringan dilaporkan;
        // milik: koneksi asli tempat statement/resultset ini dibuat.
        private boolean tetap,dijaga;
        private Connection milik;
        private String sql; // [juli] teks SQL PreparedStatement (untuk PesanGalatDB)

        Penangan(Object asli,boolean tanggalNolKeNull){
            this.asli=asli;
            this.tanggalNolKeNull=tanggalNolKeNull;
        }

        private Object turunan(Object hasil,Class<?> antarmuka){
            return turunan(hasil,antarmuka,null);
        }

        private Object turunan(Object hasil,Class<?> antarmuka,Connection koneksiAsli){
            Penangan p=new Penangan(hasil,tanggalNolKeNull);
            p.induk=proxy;
            p.dijaga=dijaga;
            p.milik=koneksiAsli!=null?koneksiAsli:milik;
            p.proxy=Proxy.newProxyInstance(KompatDriver.class.getClassLoader(),new Class<?>[]{antarmuka},p);
            return p.proxy;
        }

        @Override
        public Object invoke(Object pr,Method m,Object[] a) throws Throwable {
            String n=m.getName();
            int jml=a==null?0:a.length;
            if(n.equals("equals")&&jml==1){
                return pr==a[0];
            }
            if(n.equals("hashCode")&&jml==0){
                return System.identityHashCode(pr);
            }
            if(tetap){
                return invokeTetap(m,a,n,jml);
            }
            if(dijaga&&asli instanceof Statement&&n.startsWith("execute")){
                long token=PenjagaKoneksiDB.mulaiEksekusi();
                try {
                    return invokeBiasa(m,a,n,jml);
                } catch (SQLException e) {
                    // [juli] galat data (terlalu panjang, wajib isi, dst.) -> pesan yang dipahami petugas
                    PesanGalatDB.dariProxy(e,jml>=1&&a[0] instanceof String?(String) a[0]:sql);
                    throw e;
                } finally {
                    PenjagaKoneksiDB.selesaiEksekusi(token);
                }
            }
            return invokeBiasa(m,a,n,jml);
        }

        /** [juli] Koneksi utama: method status/transaksi ditangani penjaga, sisanya ke koneksi asli terkini. */
        private Object invokeTetap(Method m,Object[] a,String n,int jml) throws Throwable {
            switch(n){
                case "isClosed":
                    return false; // proxy tetap tidak pernah tertutup; koneksi asli diganti otomatis
                case "close":
                case "abort":
                    return null;  // koneksi bersama seluruh aplikasi: jangan ditutup oleh form
                case "isValid":
                    return PenjagaKoneksiDB.sehat(jml==1?(Integer) a[0]:3);
                case "getAutoCommit":
                    return PenjagaKoneksiDB.autoCommitDiminta();
                case "setAutoCommit":
                    PenjagaKoneksiDB.setAutoCommit((Boolean) a[0]);
                    return null;
                case "commit":
                    PenjagaKoneksiDB.commit();
                    return null;
                case "rollback":
                    if(jml==0){
                        PenjagaKoneksiDB.rollback();
                        return null;
                    }
                    break;
                case "toString":
                    return "KoneksiUtama";
                default:
                    break;
            }
            Connection c=PenjagaKoneksiDB.ambil();
            if(n.equals("createStatement")&&jml==0){
                m=BUAT_STATEMENT;
                a=new Object[]{ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY};
            }else if(n.equals("prepareStatement")&&jml==1){
                m=SIAPKAN_STATEMENT;
                a=new Object[]{a[0],ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY};
            }else if(n.equals("prepareCall")&&jml==1){
                m=SIAPKAN_CALL;
                a=new Object[]{a[0],ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY};
            }
            Object hasil;
            try {
                hasil=m.invoke(c,a);
            } catch (InvocationTargetException e) {
                PenjagaKoneksiDB.tanganiGalat(c,e.getCause());
                throw e.getCause();
            }
            Object st=null;
            if(hasil instanceof CallableStatement){
                st=turunan(hasil,CallableStatement.class,c);
            }else if(hasil instanceof PreparedStatement){
                st=turunan(hasil,PreparedStatement.class,c);
            }else if(hasil instanceof Statement){
                st=turunan(hasil,Statement.class,c);
            }else if(hasil instanceof ResultSet){
                return turunan(hasil,ResultSet.class,c);
            }else{
                return hasil;
            }
            if(a!=null&&a.length>0&&a[0] instanceof String&&(n.equals("prepareStatement")||n.equals("prepareCall"))){
                ((Penangan) Proxy.getInvocationHandler(st)).sql=(String) a[0];
            }
            return st;
        }

        private Object invokeBiasa(Method m,Object[] a,String n,int jml) throws Throwable {
            if(asli instanceof ResultSet){
                if(n.equals("getString")&&jml==1){
                    return getString(a[0]);
                }
                if(n.equals("getObject")&&jml==1){
                    Object o=panggil(m,a);
                    return o instanceof LocalDateTime?Timestamp.valueOf((LocalDateTime) o):o;
                }
                if(n.equals("getStatement")&&induk!=null){
                    return induk;
                }
                return panggil(m,a);
            }
            if(n.equals("getConnection")&&jml==0&&induk!=null){
                return induk;
            }
            if(asli instanceof Connection){
                // driver 5.1 membolehkan rs.last()/rs.beforeFirst() pada ResultSet bawaan (dipakai
                // ratusan kali untuk menghitung baris); driver 8.x menolaknya pada TYPE_FORWARD_ONLY.
                // Statement tanpa tipe eksplisit dibuat scroll-insensitive (hasil dimuat penuh, sama seperti 5.1).
                if(n.equals("createStatement")&&jml==0){
                    m=BUAT_STATEMENT;
                    a=new Object[]{ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY};
                }else if(n.equals("prepareStatement")&&jml==1){
                    m=SIAPKAN_STATEMENT;
                    a=new Object[]{a[0],ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY};
                }else if(n.equals("prepareCall")&&jml==1){
                    m=SIAPKAN_CALL;
                    a=new Object[]{a[0],ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY};
                }
            }
            Object hasil=panggil(m,a);
            if(hasil instanceof ResultSet){
                return turunan(hasil,ResultSet.class);
            }
            if(asli instanceof Connection){
                if(hasil instanceof CallableStatement){
                    return turunan(hasil,CallableStatement.class);
                }
                if(hasil instanceof PreparedStatement){
                    return turunan(hasil,PreparedStatement.class);
                }
                if(hasil instanceof Statement){
                    return turunan(hasil,Statement.class);
                }
            }
            return hasil;
        }

        private Object panggil(Method m,Object[] a) throws Throwable {
            try {
                return m.invoke(asli,a);
            } catch (InvocationTargetException e) {
                if(dijaga){
                    PenjagaKoneksiDB.tanganiGalat(milik,e.getCause());
                }
                throw e.getCause();
            }
        }

        private String getString(Object kolom) throws Exception {
            ResultSet rs=(ResultSet) asli;
            int i=kolom instanceof Integer?(Integer) kolom:rs.findColumn((String) kolom);
            if(tipe==null){
                ResultSetMetaData md=rs.getMetaData();
                tipe=new int[md.getColumnCount()+1];
                for(int k=1;k<tipe.length;k++){
                    tipe[k]=md.getColumnType(k);
                }
            }
            int t=i<tipe.length?tipe[i]:Types.OTHER;
            if(t==Types.DOUBLE||t==Types.FLOAT||t==Types.REAL){
                // teks asli dari server, seperti driver 5.1 (driver 8.x memberi "50000.0" / "1.5E7")
                byte[] b=rs.getBytes(i);
                return b==null?null:new String(b,StandardCharsets.ISO_8859_1);
            }
            String v=rs.getString(i);
            if(v==null||v.length()<10||(t!=Types.TIMESTAMP&&t!=Types.DATE)){
                return v;
            }
            if(tanggalNolKeNull&&v.startsWith("0000-00-00")){
                return null;
            }
            if(t==Types.TIMESTAMP&&v.length()==19){
                return v+".0";
            }
            return v;
        }
    }
}
