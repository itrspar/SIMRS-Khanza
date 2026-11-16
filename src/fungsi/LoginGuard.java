package fungsi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Lock-out login sementara (Security Assessment Faskes butir 1.3 dan 1.4).
 * Setelah MAKS_GAGAL kali salah, ID tersebut dikunci selama DURASI_KUNCI_MENIT.
 * Dicatat di tabel login_gagal (dibuat otomatis) agar tidak hilang saat aplikasi
 * ditutup. Kunci berlaku untuk ID yang diketik, ada maupun tidak di tabel user,
 * sehingga perilakunya tidak membocorkan keberadaan akun.
 * Bila database bermasalah, pengecekan dilewati (tidak memblokir login).
 */
public class LoginGuard {
    public static final int MAKS_GAGAL = 3;
    public static final int DURASI_KUNCI_MENIT = 5;
    private static final int RESET_HITUNG_MENIT = 15;
    private static boolean tabelSiap = false;

    private static String kunci(String user) {
        String k = user == null ? "" : user.trim().toLowerCase();
        return k.length() > 100 ? k.substring(0, 100) : k;
    }

    private static synchronized void siapkanTabel(Connection c) throws Exception {
        if (tabelSiap) {
            return;
        }
        try (Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS login_gagal ("
                    + "id_user VARCHAR(100) NOT NULL,"
                    + "jumlah INT NOT NULL DEFAULT 0,"
                    + "terakhir DATETIME NOT NULL,"
                    + "kunci_sampai DATETIME NULL,"
                    + "PRIMARY KEY (id_user)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
        tabelSiap = true;
    }

    /**
     * @return sisa detik kunci, 0 bila tidak sedang dikunci
     */
    public static int sisaKunciDetik(String user) {
        try {
            Connection c = koneksiDB.condb();
            siapkanTabel(c);
            try (PreparedStatement ps = c.prepareStatement(
                    "select greatest(0,timestampdiff(second,now(),kunci_sampai)) from login_gagal where id_user=?")) {
                ps.setString(1, kunci(user));
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi LoginGuard : " + e);
            return 0;
        }
    }

    public static void catatGagal(String user) {
        try {
            Connection c = koneksiDB.condb();
            siapkanTabel(c);
            String k = kunci(user);
            // hitung dimulai ulang bila gagal terakhir sudah lama atau kunci sudah lewat
            try (PreparedStatement ps = c.prepareStatement(
                    "insert into login_gagal(id_user,jumlah,terakhir,kunci_sampai) values(?,1,now(),null) "
                    + "on duplicate key update "
                    + "jumlah=if(terakhir<date_sub(now(),interval " + RESET_HITUNG_MENIT + " minute)"
                    + " or (kunci_sampai is not null and kunci_sampai<=now()),1,jumlah+1),"
                    + "kunci_sampai=if(kunci_sampai is not null and kunci_sampai>now(),kunci_sampai,null),"
                    + "terakhir=now()")) {
                ps.setString(1, k);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "update login_gagal set kunci_sampai=date_add(now(),interval " + DURASI_KUNCI_MENIT
                    + " minute),jumlah=0 where id_user=? and jumlah>=" + MAKS_GAGAL)) {
                ps.setString(1, k);
                ps.executeUpdate();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi LoginGuard : " + e);
        }
    }

    public static void reset(String user) {
        try {
            Connection c = koneksiDB.condb();
            siapkanTabel(c);
            try (PreparedStatement ps = c.prepareStatement("delete from login_gagal where id_user=?")) {
                ps.setString(1, kunci(user));
                ps.executeUpdate();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi LoginGuard : " + e);
        }
    }

    public static String pesanKunci(int sisaDetik) {
        int menit = (sisaDetik + 59) / 60;
        return "Terlalu banyak percobaan login yang gagal.\nLogin dikunci sementara, coba lagi sekitar "
                + menit + " menit lagi.";
    }
}
