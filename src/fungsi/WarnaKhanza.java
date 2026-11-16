package fungsi;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.border.Border;

/**
 * [juli] Standar warna status tabel SIMRS Khanza (RS Parindu).
 * Satu warna = satu arti di semua tabel. Warna teks dipilih otomatis
 * (hitam/putih) dari kontras terhadap latar, sehingga selalu terbaca.
 *
 * Arti warna mengikuti master Khanza (mis. "Sudah" = merah) agar petugas
 * yang terbiasa dengan Khanza tidak salah baca.
 * Dipakai oleh renderer custom juli: WarnaTable1, WarnaTableIGD,
 * WarnaTableKasirRalan, WarnaTableKasirRanap, WarnaTableMapingDiet,
 * WarnaTableResep, WarnaTableStokObat.
 */
public final class WarnaKhanza {
    private WarnaKhanza() {}

    // ---- status layanan (IGD / Kasir) : arti sama dengan master Khanza ----
    public static final Color BERKAS_DITERIMA = new Color(61, 133, 198);
    public static final Color SUDAH           = new Color(200, 0, 0);
    public static final Color BATAL           = new Color(255, 243, 109);
    public static final Color DIRAWAT         = new Color(198, 216, 112);
    /** Abu-abu KHUSUS pasien meninggal (kesan berkabung); ditampilkan tebal & mengalahkan status bayar. */
    public static final Color MENINGGAL       = new Color(152, 152, 156);
    /** Dirujuk / Pulang Paksa: biru-abu muda (di master Khanza abu-abu, dipisah agar abu hanya berarti meninggal). */
    public static final Color DIRUJUK_PULANG_PAKSA = new Color(190, 205, 225);
    public static final Color SUDAH_BAYAR     = new Color(50, 50, 50);

    // ---- pendaftaran online / MJKN ----
    public static final Color MJKN            = new Color(204, 255, 204);   // MJKN sudah check-in
    public static final Color ONLINE_BELUM    = new Color(230, 255, 230);   // daftar online, belum dilayani
    public static final Color TEKS_ONLINE     = new Color(0, 100, 0);
    public static final Color KEDIP_NYALA     = new Color(30, 110, 30);     // MJKN belum check-in, fase terang
    public static final Color KEDIP_PADAM     = Color.WHITE;                // fase padam: beda jelas dari MJKN sudah check-in
    public static final Color TEKS_KEDIP_PADAM = new Color(0, 110, 0);

    // ---- data pasien belum lengkap (DlgReg: kotak nama pasien dan kolom pasien di daftar registrasi) ----
    public static final Color BELUM_LENGKAP      = new Color(0xFF, 0xD6, 0xD6);
    public static final Color TEKS_BELUM_LENGKAP = new Color(0x8A, 0x1C, 0x1C);

    // [juli] pasien penjamin BPJS yang SEP-nya belum terbit (belum ada di bridging_sep)
    public static final Color BELUM_SEP      = new Color(0xFF, 0xE0, 0x99);
    public static final Color TEKS_BELUM_SEP = new Color(0x7A, 0x45, 0x00);
    public static final Color SUDAH_SEP      = new Color(0xD3, 0xE8, 0xFF);   // BPJS, SEP sudah terbit
    public static final Color TEKS_SUDAH_SEP = new Color(0x13, 0x4F, 0x86);
    // IGD: seluruh baris sudah berwarna status, jadi tanda SEP memakai warna yang tidak bentrok dengan status itu
    public static final Color SUDAH_SEP_IGD      = new Color(0x9F, 0xE0, 0xD8);   // teal
    public static final Color TEKS_SUDAH_SEP_IGD = new Color(0x00, 0x57, 0x4F);
    public static final Color BELUM_SEP_IGD      = new Color(0xFF, 0xB0, 0x66);   // oranye
    public static final Color TEKS_BELUM_SEP_IGD = new Color(0x6B, 0x34, 0x00);

    // ---- stok / mapping ----
    public static final Color KURANG          = new Color(255, 200, 200);   // stok habis/kurang, belum dimapping
    public static final Color PAS             = new Color(255, 255, 200);
    public static final Color CUKUP           = new Color(200, 255, 200);

    // ---- netral ----
    public static final Color TEKS            = new Color(50, 50, 50);
    public static final Color PILIH           = new Color(128, 0, 128);     // sorotan baris tabel status (ungu, tidak bentrok status apa pun)

    private static final Border GARIS_PILIH = BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 2, 0, PILIH),
            BorderFactory.createEmptyBorder(0, 2, 0, 2));

    /** Tandai baris pasien meninggal: abu-abu + teks tebal (penanda selain warna, untuk buta warna). */
    public static void tandaiMeninggal(JComponent c) {
        warnai(c, MENINGGAL);
        c.setFont(c.getFont().deriveFont(Font.BOLD));
    }

    /** Warna teks (hitam/putih) dengan kontras terbaik terhadap latar. */
    public static Color teksUntuk(Color latar) {
        return luminansi(latar) > 0.179 ? new Color(20, 20, 20) : Color.WHITE;
    }

    /** Pasang latar + teks otomatis. */
    public static void warnai(JComponent c, Color latar) {
        c.setBackground(latar);
        c.setForeground(teksUntuk(latar));
    }

    /**
     * Tandai baris terpilih.
     * Baris berwarna status: warna status TETAP terlihat, diberi garis ungu atas-bawah + teks tebal.
     * Baris biasa: latar ungu penuh seperti sebelumnya.
     */
    public static void tandaiPilih(JComponent c, boolean barisBerstatus) {
        if (barisBerstatus) {
            c.setBorder(GARIS_PILIH);
            c.setFont(c.getFont().deriveFont(Font.BOLD));
        } else {
            c.setBackground(PILIH);
            c.setForeground(Color.WHITE);
        }
    }

    private static double luminansi(Color c) {
        double[] v = {c.getRed() / 255.0, c.getGreen() / 255.0, c.getBlue() / 255.0};
        for (int i = 0; i < 3; i++) {
            v[i] = v[i] <= 0.03928 ? v[i] / 12.92 : Math.pow((v[i] + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * v[0] + 0.7152 * v[1] + 0.0722 * v[2];
    }
}
