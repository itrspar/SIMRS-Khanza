package bridging;

import fungsi.akses;
import fungsi.koneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * [juli] Data pendukung SSRME di database RS: log permintaan (audit internal), hak akses khusus
 * SSRME, dan penghapusan log lama. Tidak menyimpan token maupun URL (shlinkUrl/verificationUrl).
 *
 * Hak akses sengaja di tabel sendiri (ssrme_hak_akses), tidak menambah kolom di tabel user Khanza.
 * Tanpa baris = tidak berhak (konsisten dengan hak akses Khanza lain). Admin Utama selalu berhak.
 */
public class SatuSehatSSRMEData {

    public static final String JENIS_PERSETUJUAN = "PERSETUJUAN";
    public static final String JENIS_DARURAT = "PERSETUJUAN-DARURAT";
    public static final String JENIS_BUKA = "BUKA-RME";

    private static volatile boolean tabelSiap = false;
    private static volatile boolean sudahBersih = false;

    /** Satu baris log, untuk ditampilkan. */
    public static class BarisLog {
        public String waktu, noRawat, noRm, jenis, petugas, hasil, pesan, requestId;
    }

    /** Satu user beserta hak SSRME-nya, untuk layar pengaturan. */
    public static class HakUser {
        public String kode, nama;
        public boolean minta, buka;
    }

    private static boolean admin() {
        return "Admin Utama".equals(akses.getkode());
    }

    /** Buat tabel bila belum ada (diam-diam gagal bila user DB tak punya hak CREATE; lihat ssrme_log_hak_akses.sql). */
    private static void siapkanTabel() {
        if (tabelSiap) {
            return;
        }
        synchronized (SatuSehatSSRMEData.class) {
            if (tabelSiap) {
                return;
            }
            try (Statement st = koneksiDB.condb().createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS ssrme_log (id bigint(20) NOT NULL AUTO_INCREMENT,"
                        + "waktu datetime NOT NULL,no_rawat varchar(17) NOT NULL DEFAULT '',"
                        + "no_rkm_medis varchar(15) NOT NULL DEFAULT '',"
                        + "jenis enum('PERSETUJUAN','PERSETUJUAN-DARURAT','BUKA-RME') NOT NULL,"
                        + "petugas varchar(50) NOT NULL DEFAULT '',hasil enum('Berhasil','Gagal') NOT NULL,"
                        + "kode_hasil varchar(40) NOT NULL DEFAULT '',pesan varchar(255) NOT NULL DEFAULT '',"
                        + "request_id varchar(64) NOT NULL DEFAULT '',PRIMARY KEY (id),KEY waktu (waktu),"
                        + "KEY no_rawat (no_rawat),KEY no_rkm_medis (no_rkm_medis)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
                st.execute("CREATE TABLE IF NOT EXISTS ssrme_hak_akses (kode varchar(50) NOT NULL,"
                        + "minta_persetujuan tinyint(1) NOT NULL DEFAULT 0,buka_rme tinyint(1) NOT NULL DEFAULT 0,"
                        + "PRIMARY KEY (kode)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            } catch (Exception e) {
                System.out.println("SSRME siapkanTabel: " + e);
            }
            tabelSiap = true;
        }
    }

    // ------------------------------------------------------------------ hak akses

    public static boolean bolehMintaPersetujuan() {
        return admin() || hak("minta_persetujuan");
    }

    public static boolean bolehBukaRme() {
        return admin() || hak("buka_rme");
    }

    private static boolean hak(String kolom) {
        siapkanTabel();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "select " + kolom + " from ssrme_hak_akses where kode=?")) {
            ps.setString(1, akses.getkode());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (Exception e) {
            System.out.println("SSRME hak: " + e);
            return false;
        }
    }

    public static boolean adalahAdmin() {
        return admin();
    }

    public static List<HakUser> daftarHak() {
        siapkanTabel();
        List<HakUser> hasil = new ArrayList<HakUser>();
        String sql = "select convert(AES_DECRYPT(user.id_user,'nur') using utf8) as kode, ifnull(pegawai.nama,'') as nama,"
                + "ifnull(h.minta_persetujuan,0) as minta, ifnull(h.buka_rme,0) as buka from user "
                + "left join pegawai on pegawai.nik=convert(AES_DECRYPT(user.id_user,'nur') using utf8) "
                + "left join ssrme_hak_akses h on h.kode=convert(AES_DECRYPT(user.id_user,'nur') using utf8) "
                + "order by kode";
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HakUser u = new HakUser();
                u.kode = rs.getString("kode");
                u.nama = rs.getString("nama");
                u.minta = rs.getBoolean("minta");
                u.buka = rs.getBoolean("buka");
                hasil.add(u);
            }
        } catch (Exception e) {
            System.out.println("SSRME daftarHak: " + e);
        }
        return hasil;
    }

    public static boolean simpanHak(List<HakUser> daftar) {
        if (!admin()) {
            return false;
        }
        siapkanTabel();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "insert into ssrme_hak_akses(kode,minta_persetujuan,buka_rme) values(?,?,?) "
                + "on duplicate key update minta_persetujuan=values(minta_persetujuan),buka_rme=values(buka_rme)")) {
            for (HakUser u : daftar) {
                ps.setString(1, u.kode);
                ps.setBoolean(2, u.minta);
                ps.setBoolean(3, u.buka);
                ps.addBatch();
            }
            ps.executeBatch();
            return true;
        } catch (Exception e) {
            System.out.println("SSRME simpanHak: " + e);
            return false;
        }
    }

    // ------------------------------------------------------------------ log

    public static void catat(String noRawat, String noRm, String jenis, boolean berhasil, String kodeHasil,
            String pesan, String requestId) {
        siapkanTabel();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "insert into ssrme_log(waktu,no_rawat,no_rkm_medis,jenis,petugas,hasil,kode_hasil,pesan,request_id) "
                + "values(now(),?,?,?,?,?,?,?,?)")) {
            ps.setString(1, potong(noRawat, 17));
            ps.setString(2, potong(noRm, 15));
            ps.setString(3, jenis);
            ps.setString(4, potong(akses.getkode(), 50));
            ps.setString(5, berhasil ? "Berhasil" : "Gagal");
            ps.setString(6, potong(kodeHasil, 40));
            ps.setString(7, potong(berhasil ? "" : pesan, 255));
            ps.setString(8, potong(requestId, 64));
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("SSRME catat log: " + e);
        }
    }

    private static String potong(String s, int maks) {
        if (s == null) {
            return "";
        }
        return s.length() <= maks ? s : s.substring(0, maks);
    }

    /** Ringkasan permintaan persetujuan berhasil terakhir untuk kunjungan ini, mis. "diminta oleh X, 19/10 10:48"; kosong bila belum ada. */
    public static String persetujuanTerakhir(String noRawat) {
        siapkanTabel();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "select date_format(waktu,'%d/%m %H:%i') as w, petugas, jenis from ssrme_log "
                + "where no_rawat=? and hasil='Berhasil' and jenis in ('PERSETUJUAN','PERSETUJUAN-DARURAT') "
                + "order by waktu desc limit 1")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ("PERSETUJUAN-DARURAT".equals(rs.getString("jenis")) ? "Persetujuan darurat" : "Persetujuan")
                            + " diminta oleh " + rs.getString("petugas") + ", " + rs.getString("w");
                }
            }
        } catch (Exception e) {
            System.out.println("SSRME persetujuanTerakhir: " + e);
        }
        return "";
    }

    public static List<BarisLog> logTerbaru(int batas) {
        siapkanTabel();
        List<BarisLog> hasil = new ArrayList<BarisLog>();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "select date_format(waktu,'%d/%m/%Y %H:%i:%s') as w,no_rawat,no_rkm_medis,jenis,petugas,hasil,"
                + "concat(kode_hasil,if(kode_hasil='' or pesan='','',' - '),pesan) as ket,request_id "
                + "from ssrme_log order by id desc limit ?")) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BarisLog b = new BarisLog();
                    b.waktu = rs.getString("w");
                    b.noRawat = rs.getString("no_rawat");
                    b.noRm = rs.getString("no_rkm_medis");
                    b.jenis = rs.getString("jenis");
                    b.petugas = rs.getString("petugas");
                    b.hasil = rs.getString("hasil");
                    b.pesan = rs.getString("ket");
                    b.requestId = rs.getString("request_id");
                    hasil.add(b);
                }
            }
        } catch (Exception e) {
            System.out.println("SSRME logTerbaru: " + e);
        }
        return hasil;
    }

    // ------------------------------------------------------------------ hapus log lama

    /** Lama simpan log (hari) dari property SSRMELOGHARI; bawaan 90, minimal 7. */
    public static int lamaSimpanHari() {
        int hari = 90;
        try {
            hari = Integer.parseInt(koneksiDB.SSRMELOGHARI());
        } catch (Exception ignored) {
        }
        return Math.max(7, hari);
    }

    /** Hapus log lebih tua dari N hari. Mengembalikan jumlah baris terhapus, -1 bila gagal. */
    public static int bersihkan(int hari) {
        siapkanTabel();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "delete from ssrme_log where waktu < date_sub(now(), interval ? day)")) {
            ps.setInt(1, Math.max(7, hari));
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("SSRME bersihkan log: " + e);
            return -1;
        }
    }

    /** Pembersihan otomatis sesuai SSRMELOGHARI, cukup sekali setiap aplikasi dijalankan. */
    public static void bersihkanSekali() {
        if (sudahBersih) {
            return;
        }
        sudahBersih = true;
        int n = bersihkan(lamaSimpanHari());
        if (n > 0) {
            System.out.println("SSRME: " + n + " baris log lama dihapus");
        }
    }
}
