package rekammedis;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * HelperPartograf.java
 * ─────────────────────────────────────────────────────────────
 * Utility class: penghubung SIMRS Java ↔ Web Partograf PHP.
 *
 * Tidak ada GUI. Tidak ada JDialog. Tidak extends apapun.
 * Semua method static — panggil langsung tanpa instansiasi.
 *
 * Lokasi file ini  : rekammedis/HelperPartograf.java
 * Web server       : http://[IP]/websimrs/partograf/
 * ─────────────────────────────────────────────────────────────
 *
 * CARA PAKAI (dari kelas pemanggil, misal RawatInap.java):
 *
 *   // Buka Lembar 1 (Grafik)
 *   HelperPartograf.bukaLembar1(noRawat, nipPetugas);
 *
 *   // Buka Lembar 2 (Catatan Persalinan)
 *   HelperPartograf.bukaLembar2(noRawat, nipPetugas);
 *
 *   // Cek apakah sudah ada data partograf
 *   boolean ada = HelperPartograf.sudahAdaData(koneksi, noRawat);
 *
 *   // Ambil ringkasan terakhir (untuk ditampilkan di info panel)
 *   String[] info = HelperPartograf.getRingkasanTerakhir(koneksi, noRawat);
 *   // info[0]=tanggal, info[1]=jam, info[2]=pembukaan, info[3]=djj, info[4]=nip
 */
public class HelperPartograf {

    // Nama halaman PHP
    private static final String LEMBAR1 = "lembar1.php";
    private static final String LEMBAR2 = "lembar2.php";


    // ═════════════════════════════════════════════════════════
    // 1. BUKA BROWSER
    // ═════════════════════════════════════════════════════════

    /**
     * Buka Lembar 1 (Grafik Kemajuan Persalinan) di browser.
     *
     * @param noRawat   No. Rawat pasien  (misal "2024/12/20/000001")
     * @param nip       NIP petugas yang sedang login
     */
    public static void bukaLembar1(String noRawat, String nip) {
        bukaHalaman(LEMBAR1, noRawat, nip);
    }

    /**
     * Buka Lembar 2 (Catatan Persalinan) di browser.
     */
    public static void bukaLembar2(String noRawat, String nip) {
        bukaHalaman(LEMBAR2, noRawat, nip);
    }

    /**
     * Core: bangun URL dan buka di default browser.
     */
    private static void bukaHalaman(String halaman, String noRawat, String nip) {
        if (noRawat == null || noRawat.trim().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "No. Rawat belum dipilih.", "Partograf", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            // Tautan bertanda tangan (lihat buildUrl); timestamp t mencegah cache browser
            String url = buildUrl(halaman, noRawat, nip, false);

            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                // Fallback ProcessBuilder (Windows / Linux / Mac)
                String os = System.getProperty("os.name").toLowerCase();
                ProcessBuilder pb;
                if      (os.contains("windows")) pb = new ProcessBuilder("cmd", "/c", "start", "\"\"", url);
                else if (os.contains("mac"))      pb = new ProcessBuilder("open", url);
                else                              pb = new ProcessBuilder("xdg-open", url);
                pb.start();
            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Gagal membuka browser:\n" + e.getMessage(),
                "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }


    // ═════════════════════════════════════════════════════════
    // 2. CEK & QUERY DATA PARTOGRAF
    //    (koneksi dioper dari pemanggil, tidak dibuat sendiri)
    // ═════════════════════════════════════════════════════════

    /**
     * Cek apakah sudah ada data partograf (kala12 atau identitas) untuk no_rawat.
     * Berguna untuk enable/disable tombol atau memberi peringatan.
     */
    public static boolean sudahAdaData(Connection kon, String noRawat) {
        try {
            PreparedStatement ps = kon.prepareStatement(
                "SELECT COUNT(*) FROM partograf_kala12 WHERE no_rawat = ?");
            ps.setString(1, noRawat);
            ResultSet rs = ps.executeQuery();
            boolean ada = rs.next() && rs.getInt(1) > 0;
            rs.close(); ps.close();
            return ada;
        } catch (Exception e) {
            System.out.println("HelperPartograf.sudahAdaData: " + e.getMessage());
            return false;
        }
    }

    /**
     * Ambil ringkasan observasi terakhir untuk ditampilkan di info panel SIMRS.
     *
     * @return String[6]: [0]=tgl_perawatan, [1]=jam_rawat, [2]=pembukaan_serviks,
     *                    [3]=djj, [4]=tensi, [5]=nama_petugas
     *         atau null jika belum ada data.
     */
    /**
     * Ambil data identitas pasien lembar 1.
     * @return String[6]: [0]=tanggal, [1]=jam(HH:mm), [2]=mules_sejak,
     *                    [3]=pecah_ketuban_sejak, [4]=catatan, [5]=nama_petugas
     *         atau null jika belum ada.
     */
    public static String[] getIdentitas(Connection kon, String noRawat) {
        try {
            PreparedStatement ps = kon.prepareStatement(
                "SELECT pi.tanggal, pi.jam, pi.mules_sejak, pi.pecah_ketuban_sejak, " +
                "       pi.catatan, COALESCE(pt.nama, pi.nip) AS nama_petugas " +
                "FROM partograf_identitas pi " +
                "LEFT JOIN petugas pt ON pi.nip = pt.nip " +
                "WHERE pi.no_rawat = ? " +
                "ORDER BY pi.tanggal DESC, pi.jam DESC LIMIT 1");
            ps.setString(1, noRawat);
            ResultSet rs = ps.executeQuery();
            String[] hasil = null;
            if (rs.next()) {
                hasil = new String[]{
                    rs.getString("tanggal"),
                    rs.getString("jam") != null ? rs.getString("jam").substring(0, Math.min(5, rs.getString("jam").length())) : "",
                    rs.getString("mules_sejak"),
                    rs.getString("pecah_ketuban_sejak"),
                    rs.getString("catatan"),
                    rs.getString("nama_petugas")
                };
            }
            rs.close(); ps.close();
            return hasil;
        } catch (Exception e) {
            System.out.println("HelperPartograf.getIdentitas: " + e.getMessage());
            return null;
        }
    }

    public static String[] getRingkasanTerakhir(Connection kon, String noRawat) {
        try {
            PreparedStatement ps = kon.prepareStatement(
                "SELECT pk.tgl_perawatan, pk.jam_rawat, pk.pembukaan_serviks, " +
                "       pk.djj, pk.tensi, COALESCE(pt.nama, pk.nip) AS nama_petugas " +
                "FROM partograf_kala12 pk " +
                "LEFT JOIN petugas pt ON pk.nip = pt.nip " +
                "WHERE pk.no_rawat = ? " +
                "ORDER BY pk.tgl_perawatan DESC, pk.jam_rawat DESC LIMIT 1");
            ps.setString(1, noRawat);
            ResultSet rs = ps.executeQuery();
            String[] hasil = null;
            if (rs.next()) {
                hasil = new String[]{
                    rs.getString("tgl_perawatan"),
                    rs.getString("jam_rawat"),
                    rs.getString("pembukaan_serviks"),
                    rs.getString("djj"),
                    rs.getString("tensi"),
                    rs.getString("nama_petugas")
                };
            }
            rs.close(); ps.close();
            return hasil;
        } catch (Exception e) {
            System.out.println("HelperPartograf.getRingkasanTerakhir: " + e.getMessage());
            return null;
        }
    }

    /**
     * Ambil jumlah total entri kala12 (untuk label "X observasi tersimpan").
     */
    public static int jumlahObservasi(Connection kon, String noRawat) {
        try {
            PreparedStatement ps = kon.prepareStatement(
                "SELECT COUNT(*) FROM partograf_kala12 WHERE no_rawat = ?");
            ps.setString(1, noRawat);
            ResultSet rs = ps.executeQuery();
            int n = rs.next() ? rs.getInt(1) : 0;
            rs.close(); ps.close();
            return n;
        } catch (Exception e) {
            System.out.println("HelperPartograf.jumlahObservasi: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Cek apakah catatan persalinan (Lembar 2) sudah diisi.
     */
    public static boolean sudahAdaCatatanPersalinan(Connection kon, String noRawat) {
        try {
            PreparedStatement ps = kon.prepareStatement(
                "SELECT COUNT(*) FROM partograf_catatan_persalinan WHERE no_rawat = ?");
            ps.setString(1, noRawat);
            ResultSet rs = ps.executeQuery();
            boolean ada = rs.next() && rs.getInt(1) > 0;
            rs.close(); ps.close();
            return ada;
        } catch (Exception e) {
            System.out.println("HelperPartograf.sudahAdaCatatanPersalinan: " + e.getMessage());
            return false;
        }
    }


    // ═════════════════════════════════════════════════════════
    // 3. FORMAT HELPER
    //    Logika format yang diekstrak dari RMPartografWHO
    //    (bebas dari GUI/Swing, bisa dipakai di mana saja)
    // ═════════════════════════════════════════════════════════

    /**
     * Format waktu sekarang sebagai HH:mm:ss.
     * Pengganti getFormattedTime() / getJamString() yang bergantung pada ComboBox.
     */
    public static String jamSekarang() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        return String.format("%02d:%02d:%02d",
                c.get(java.util.Calendar.HOUR_OF_DAY),
                c.get(java.util.Calendar.MINUTE),
                c.get(java.util.Calendar.SECOND));
    }

    /**
     * Format tanggal java.util.Date → "yyyy-MM-dd" (format DB).
     */
    public static String formatTglDB(java.util.Date tgl) {
        if (tgl == null) return "";
        return new java.text.SimpleDateFormat("yyyy-MM-dd").format(tgl);
    }

    /**
     * Format tanggal java.util.Date → "dd-MM-yyyy" (format tampil).
     */
    public static String formatTglTampil(java.util.Date tgl) {
        if (tgl == null) return "";
        return new java.text.SimpleDateFormat("dd-MM-yyyy").format(tgl);
    }

    /**
     * Konversi string tanggal dari format DB (yyyy-MM-dd) ke tampil (dd-MM-yyyy).
     */
    public static String dbTglKeTampil(String tglDb) {
        if (tglDb == null || tglDb.trim().isEmpty()) return "";
        try {
            java.util.Date d = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tglDb.trim());
            return new java.text.SimpleDateFormat("dd-MM-yyyy").format(d);
        } catch (Exception e) {
            return tglDb; // kembalikan apa adanya jika gagal parse
        }
    }

    /**
     * Deskripsi penurunan kepala dari nilai 0–5.
     * Diekstrak dari getPenurunanDescription() di RMPartografWHO.
     */
    public static String deskripsiPenurunan(String nilai) {
        if (nilai == null) return "-";
        switch (nilai.trim()) {
            case "0": return "0 – Kepala masih tinggi (floating)";
            case "1": return "1 – Sebagian kepala masuk PAP";
            case "2": return "2 – Sebagian besar kepala masuk PAP";
            case "3": return "3 – Kepala sudah engagement";
            case "4": return "4 – Kepala hampir lahir";
            case "5": return "5 – Kepala di perineum";
            default:  return nilai;
        }
    }

    /**
     * Hitung umur dalam format "X tahun Y bulan" dari tgl_lahir DB (yyyy-MM-dd).
     * Diekstrak dari calculateAge() di RMPartografWHO.
     */
    public static String hitungUmur(Connection kon, String noRkm) {
        if (noRkm == null || noRkm.trim().isEmpty()) return "-";
        try {
            PreparedStatement ps = kon.prepareStatement(
                "SELECT TIMESTAMPDIFF(YEAR,  tgl_lahir, CURDATE()) AS tahun, " +
                "       TIMESTAMPDIFF(MONTH, tgl_lahir, CURDATE()) % 12 AS bulan " +
                "FROM pasien WHERE no_rkm_medis = ?");
            ps.setString(1, noRkm);
            ResultSet rs = ps.executeQuery();
            String hasil = "-";
            if (rs.next()) {
                int tahun = rs.getInt("tahun");
                int bulan = rs.getInt("bulan");
                hasil = tahun > 0 ? tahun + " tahun " + bulan + " bulan" : bulan + " bulan";
            }
            rs.close(); ps.close();
            return hasil;
        } catch (Exception e) {
            System.out.println("HelperPartograf.hitungUmur: " + e.getMessage());
            return "-";
        }
    }

    /**
     * Safe getText dari String — hindari null, trim otomatis.
     * Pengganti getTextSafe / getTextValueSafe yang bergantung pada widget.TextBox.
     */
    public static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    /**
     * Safe numeric — kembalikan defaultVal jika kosong/null/bukan angka.
     * Pengganti getNumericSafe() di RMPartografWHO.
     */
    public static String safeNum(String s, String defaultVal) {
        if (s == null || s.trim().isEmpty()) return defaultVal;
        try {
            Double.parseDouble(s.trim());
            return s.trim();
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }


    // ═════════════════════════════════════════════════════════
    // 4. KONSTANTA NILAI DROPDOWN
    //    Referensi nilai yang dipakai di web form & Java form
    // ═════════════════════════════════════════════════════════

    /** Nilai valid untuk dropdown Air Ketuban */
    public static final String[] AIR_KETUBAN = {"U", "J", "M", "D", "K"};
    // U=Utuh, J=Jernih, M=Mekonium, D=Darah, K=Kering

    /** Nilai valid untuk dropdown Moulage */
    public static final String[] MOULAGE = {"0", "1", "2", "3"};
    // 0=Tidak ada, 1=Tumpang tindih (bisa dikurangi), 2=Tumpang tindih (tidak bisa dikurangi), 3=Tidak bisa diraba

    /** Nilai valid untuk Penurunan Kepala */
    public static final String[] PENURUNAN = {"0", "1", "2", "3", "4", "5"};

    /** Nilai valid untuk Garis Waspada */
    public static final String[] GARIS_WASPADA = {"Tidak", "Ya"};

    /** Nilai valid untuk Status Rujukan */
    public static final String[] STATUS_RUJUKAN = {"Tidak Dirujuk", "Dirujuk"};


    // ═════════════════════════════════════════════════════════
    // 5. VALIDASI
    // ═════════════════════════════════════════════════════════

    /**
     * Validasi DJJ: normal 110–160 bpm.
     * @return pesan error, atau "" jika valid/kosong.
     */
    public static String validasiDJJ(String djj) {
        if (djj == null || djj.trim().isEmpty()) return "";
        try {
            int val = Integer.parseInt(djj.trim());
            if (val < 60 || val > 200)
                return "DJJ " + val + " di luar rentang wajar (60–200 bpm)";
            if (val < 110 || val > 160)
                return "DJJ " + val + " di luar normal (110–160 bpm), periksa kembali";
        } catch (NumberFormatException e) {
            return "DJJ harus berupa angka";
        }
        return "";
    }

    /**
     * Validasi pembukaan serviks: 0–10 cm.
     */
    public static String validasiPembukaan(String pembukaan) {
        if (pembukaan == null || pembukaan.trim().isEmpty()) return "";
        try {
            double val = Double.parseDouble(pembukaan.trim());
            if (val < 0 || val > 10)
                return "Pembukaan serviks harus 0–10 cm";
        } catch (NumberFormatException e) {
            return "Pembukaan serviks harus berupa angka";
        }
        return "";
    }

    /**
     * Validasi suhu: 35.0–42.0 °C.
     */
    public static String validasiSuhu(String suhu) {
        if (suhu == null || suhu.trim().isEmpty()) return "";
        try {
            double val = Double.parseDouble(suhu.trim());
            if (val < 35.0 || val > 42.0)
                return "Suhu " + val + "°C di luar rentang wajar (35–42°C)";
        } catch (NumberFormatException e) {
            return "Suhu harus berupa angka";
        }
        return "";
    }

    // ═════════════════════════════════════════════════════════
    // 4. URL BUILDER — untuk embed link di JEditorPane
    // ═════════════════════════════════════════════════════════

    /**
     * Bangun URL lengkap Lembar 1 (siap dipakai sebagai href di HTML JEditorPane).
     */
    public static String getUrlLembar1(String noRawat, String nip) {
        return buildUrl(LEMBAR1, noRawat, nip, false);
    }

    public static String getUrlLembar2(String noRawat, String nip) {
        return buildUrl(LEMBAR2, noRawat, nip, false);
    }

    public static String getUrlCetakLembar1(String noRawat, String nip) {
        return buildUrl(LEMBAR1, noRawat, nip, true) + "&cetak=1";
    }

    public static String getUrlCetakLembar2(String noRawat, String nip) {
        return buildUrl(LEMBAR2, noRawat, nip, true) + "&cetak=1";
    }

    /**
     * URL cetak Lembar 1 dengan grafik Model 2 (Grid Sinkron) orientasi landscape.
     * Dipakai integrasi Berkas Klaim (render via Chrome headless → PDF).
     */
    public static String getUrlCetakLembar1Model2Landscape(String noRawat, String nip) {
        return getUrlCetakLembar1(noRawat, nip) + "&model=2&orient=landscape";
    }

    // Masa berlaku tautan; harus sama dengan PARTOGRAF_TAUTAN_DETIK / PARTOGRAF_TAUTAN_CETAK_DETIK
    // di webapps/partograf/sesi_partograf.php.
    private static final long TAUTAN_DETIK       = 15 * 60;    // buka untuk entri data
    private static final long TAUTAN_CETAK_DETIK = 12 * 3600;  // cetak (Riwayat Perawatan, Berkas Klaim)

    /**
     * Keamanan 11-11-2026: tautan bertanda tangan.
     * sig = HMAC-SHA256(no_rawat|nip|exp|mode, kunci = PASHYBRIDWEB) — kunci yang sama ada di
     * webapps/conf/conf.php. Server menolak tautan yang dipalsukan/kedaluwarsa, dan nip petugas
     * diambil dari tautan ini (tidak bisa diganti lewat URL).
     */
    private static String buildUrl(String halaman, String noRawat, String nip, boolean cetak) {
        String nr = noRawat != null ? noRawat.trim() : "";
        String np = nip     != null ? nip.trim()     : "";
        String mode = cetak ? "cetak" : "edit";
        long exp = System.currentTimeMillis() / 1000L + (cetak ? TAUTAN_CETAK_DETIK : TAUTAN_DETIK);
        try {
            return fungsi.koneksiDB.URLPARTOGRAF() + "/" + halaman
                + "?no_rawat=" + URLEncoder.encode(nr, "UTF-8")
                + "&nip="      + URLEncoder.encode(np, "UTF-8")
                + "&exp="      + exp
                + "&mode="     + mode
                + "&sig="      + tandaTangan(nr + "|" + np + "|" + exp + "|" + mode)
                + "&t="        + System.currentTimeMillis();
        } catch (Exception e) {
            System.out.println("Partograf: gagal membuat tautan bertanda tangan: " + e);
            return fungsi.koneksiDB.URLPARTOGRAF() + "/" + halaman + "?no_rawat=" + nr;
        }
    }

    static String tandaTangan(String pesan) throws Exception {
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        mac.init(new javax.crypto.spec.SecretKeySpec(
                fungsi.koneksiDB.PASHYBRIDWEB().getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] h = mac.doFinal(pesan.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(h.length * 2);
        for (byte b : h) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
