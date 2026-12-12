package bridging.klaim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * [juli] Ingatan "Analisa dari Billing": komponen tarif yang dipilih/disetujui petugas untuk satu nama tarif billing
 * (tabel {@code idrg_billing_belajar}, migrasi_klaim_belajar_billing_20261212.sql). Koreksi TERAKHIR yang dipakai,
 * sehingga petugas selalu bisa membetulkan ingatan yang keliru. Bila tabel belum ada, semua fungsi diam (tanpa ingatan).
 * Isi tabel hanya nama tarif + jenis + komponen, tanpa data pasien.
 */
public final class KlaimBelajarBilling {

    /** Penanda "diabaikan (bukan tarif RS)" di kolom komponen. */
    static final String ABAIKAN = "-";

    private KlaimBelajarBilling() {
    }

    /** Satu ingatan: komponen (null = diabaikan), total koreksi untuk item itu, tanggal terakhir. */
    static final class Ingatan {
        String komponen;
        int jumlah;
        String terakhir = "";
    }

    static String kunci(String nama, String status) {
        return (nama == null ? "" : nama.trim().toUpperCase(Locale.ROOT)) + "|" + (status == null ? "" : status.trim());
    }

    /** Semua ingatan (tabel kecil: satu baris per nama tarif × komponen). Kosong bila tabel belum ada. */
    static Map<String, Ingatan> baca(Connection conn) {
        Map<String, Ingatan> m = new HashMap<String, Ingatan>();
        if (conn == null) return m;
        try (PreparedStatement ps = conn.prepareStatement(
                "select nm_perawatan,status,komponen,jumlah,date_format(diperbarui,'%Y-%m-%d %H:%i:%s') from idrg_billing_belajar order by diperbarui, jumlah")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String k = kunci(rs.getString(1), rs.getString(2));
                    String tgl = rs.getString(5) == null ? "" : rs.getString(5);
                    Ingatan ig = m.get(k);
                    if (ig == null) {
                        ig = new Ingatan();
                        ig.terakhir = null;
                        m.put(k, ig);
                    }
                    ig.jumlah += rs.getInt(4);
                    // koreksi terbaru menang
                    if (ig.terakhir == null || tgl.compareTo(ig.terakhir) >= 0) { // urut naik: baris terakhir menang
                        ig.terakhir = tgl;
                        String kom = rs.getString(3);
                        ig.komponen = ABAIKAN.equals(kom) ? null : kom;
                    }
                }
            }
        } catch (SQLException e) {
            // tabel belum dibuat (migrasi belum dijalankan) → tanpa ingatan
            if (!String.valueOf(e.getMessage()).contains("doesn't exist")) System.out.println("Notif KlaimBelajarBilling baca : " + e);
        }
        return m;
    }

    /**
     * Simpan pilihan petugas untuk item yang DIUBAH atau tebakannya DISETUJUI (bukan yang pasti dan tidak disentuh).
     * @return jumlah item yang diingat, -1 bila tabel belum ada
     */
    static int simpan(Connection conn, List<KlaimDialogBilling.Item> items, String petugas) {
        if (conn == null || items == null) return 0;
        int n = 0;
        try (PreparedStatement ps = conn.prepareStatement(
                "insert into idrg_billing_belajar(nm_perawatan,status,komponen,jumlah,petugas,diperbarui) values(?,?,?,1,?,now()) "
                + "on duplicate key update jumlah=jumlah+1,petugas=values(petugas),diperbarui=now()")) {
            for (KlaimDialogBilling.Item it : items) {
                if (!perluDiingat(it)) continue;
                ps.setString(1, potong(it.nama, 200));
                ps.setString(2, potong(it.status, 30));
                ps.setString(3, it.pilih == null ? ABAIKAN : it.pilih);
                ps.setString(4, potong(petugas == null ? "" : petugas, 20));
                ps.executeUpdate();
                n++;
            }
        } catch (SQLException e) {
            if (String.valueOf(e.getMessage()).contains("doesn't exist")) return -1;
            System.out.println("Notif KlaimBelajarBilling simpan : " + e);
        }
        return n;
    }

    /** Diubah petugas, atau tebakan perkiraan yang disetujui; ingatan yang diterima apa adanya tidak ditulis ulang. */
    static boolean perluDiingat(KlaimDialogBilling.Item it) {
        boolean diubah = it.pilih == null ? it.otomatis != null : !it.pilih.equals(it.otomatis);
        if (diubah) return true;
        return it.dicek && !it.pasti && it.diingat == 0;
    }

    private static String potong(String s, int maks) {
        String t = s == null ? "" : s.trim();
        return t.length() > maks ? t.substring(0, maks) : t;
    }
}
