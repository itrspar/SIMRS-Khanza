package rekammedis;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Cetak Partograf versi web dalam bentuk gambar halaman A4 (dipakai untuk pratinjau & cetak):
 *  - Lembar 1: kop, identitas, grafik partograf WHO, tabel observasi & catatan tambahan;
 *  - Lembar 2: Catatan Persalinan Kala I-IV, bayi baru lahir, tabel pemantauan Kala IV.
 * Sumber data = tabel web (partograf_identitas, partograf_kala12, partograf_catatan_persalinan, partograf_observasi_kala4).
 */
public final class PartografWebCetak {

    private PartografWebCetak() {}

    public static final int PW = 595, PH = 842;          // A4 dalam point
    private static final double M = 30, CW = PW - 2 * M; // margin & lebar isi
    private static final double SKALA = 2.5;             // piksel per point
    private static final Color GARIS = new Color(120, 120, 120);

    private static final class Kop {
        String namaInstansi = "", alamat = "", kabupaten = "", kota = "", email = "", kontak = "", namaPt = "";
        BufferedImage logo;
    }

    private static final class Kertas {
        final List<BufferedImage> halaman = new ArrayList<>();
        Graphics2D g;
        double y;
        final Kop kop;
        final String[] identitas;   // baris blok pasien (dua kolom bergantian)
        String judulBagian = "";

        Kertas(Kop kop, String[] identitas) {
            this.kop = kop;
            this.identitas = identitas;
        }

        void baru(String judul) {
            if (g != null) g.dispose();
            judulBagian = judul;
            BufferedImage img = new BufferedImage((int) Math.ceil(PW * SKALA), (int) Math.ceil(PH * SKALA), BufferedImage.TYPE_INT_RGB);
            g = img.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, img.getWidth(), img.getHeight());
            g.scale(SKALA, SKALA);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            halaman.add(img);
            y = M;
            kopSurat();
            judulUtama(judul);
            blokPasien();
        }

        void selesai() {
            if (g != null) g.dispose();
            g = null;
            int n = halaman.size();
            for (int i = 0; i < n; i++) {
                Graphics2D gg = halaman.get(i).createGraphics();
                gg.scale(SKALA, SKALA);
                gg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gg.setColor(Color.GRAY);
                gg.setFont(font(7, false));
                String s = "Halaman " + (i + 1) + " / " + n + "   |   Dicetak " + new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
                gg.drawString(s, (float) (PW - M - gg.getFontMetrics().stringWidth(s)), (float) (PH - 16));
                gg.dispose();
            }
        }

        FontMetrics fm(Font f) {
            g.setFont(f);
            return g.getFontMetrics();
        }

        void kopSurat() {
            double x = M;
            if (kop.logo != null) {
                g.drawImage(kop.logo, (int) M, (int) y, 40, 40, null);
                x += 46;
            }
            g.setColor(Color.BLACK);
            g.setFont(font(11, true));
            if (!kop.namaPt.isEmpty()) g.drawString(kop.namaPt, (float) x, (float) (y + 17));
            double xr = PW - M;
            double yy = y + 8;
            String[] baris = {kop.namaInstansi, kop.alamat, kop.kota, kop.email.isEmpty() ? "" : "E-mail : " + kop.email, kop.kontak};
            for (int i = 0; i < baris.length; i++) {
                if (baris[i] == null || baris[i].isEmpty()) continue;
                g.setFont(font(i == 0 ? 8.5 : 7.5, i == 0));
                g.drawString(baris[i], (float) (xr - g.getFontMetrics().stringWidth(baris[i])), (float) yy);
                yy += 8.6;
            }
            y += 45;
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(1.2f));
            g.drawLine((int) M, (int) y, (int) (PW - M), (int) y);
            y += 8;
        }

        void judulUtama(String judul) {
            g.setColor(Color.BLACK);
            g.setFont(font(12, true));
            FontMetrics f = g.getFontMetrics();
            g.drawString(judul, (float) ((PW - f.stringWidth(judul)) / 2.0), (float) (y + 10));
            y += 20;
        }

        void blokPasien() {
            g.setFont(font(8, false));
            double kolom = CW / 2;
            for (int i = 0; i < identitas.length; i += 2) {
                g.setColor(Color.BLACK);
                g.drawString(identitas[i], (float) M, (float) (y + 8));
                if (i + 1 < identitas.length) g.drawString(identitas[i + 1], (float) (M + kolom), (float) (y + 8));
                y += 11;
            }
            g.setColor(GARIS);
            g.setStroke(new BasicStroke(0.5f));
            g.drawLine((int) M, (int) (y + 1), (int) (PW - M), (int) (y + 1));
            y += 6;
        }

        void pastikan(double tinggi) {
            if (y + tinggi > PH - 24) baru(judulBagian);
        }

        void bagian(String teks) {
            pastikan(26);
            y += 1;
            g.setColor(new Color(225, 238, 228));
            g.fill(new Rectangle2D.Double(M, y, CW, 11.5));
            g.setColor(new Color(20, 80, 40));
            g.setFont(font(9, true));
            g.drawString(teks, (float) (M + 4), (float) (y + 9));
            y += 13.5;
        }

        /** Baris "Label : nilai" dengan nilai yang dibungkus. */
        void isi(String label, String nilai) {
            double xl = M + 4, xv = M + 175, lebarV = PW - M - xv;
            g.setFont(font(8, false));
            List<String> bar = bungkus(nilai == null || nilai.trim().isEmpty() ? "-" : nilai.trim(), lebarV, font(8, false));
            double tinggi = Math.max(1, bar.size()) * 8.0;
            pastikan(tinggi + 2);
            g.setColor(Color.BLACK);
            g.setFont(font(8, false));
            List<String> lab = bungkus(label, 165, font(8, false));
            for (int i = 0; i < lab.size(); i++) g.drawString(lab.get(i), (float) xl, (float) (y + 8 + i * 8.0));
            g.drawString(":", (float) (xv - 7), (float) (y + 8));
            for (int i = 0; i < bar.size(); i++) g.drawString(bar.get(i), (float) xv, (float) (y + 8 + i * 8.0));
            y += Math.max(tinggi, lab.size() * 8.0) + 0.8;
        }

        List<String> bungkus(String teks, double lebar, Font f) {
            List<String> hasil = new ArrayList<>();
            FontMetrics m = fm(f);
            for (String para : teks.split("\\r?\\n")) {
                StringBuilder baris = new StringBuilder();
                for (String kata : para.split(" ")) {
                    String coba = baris.length() == 0 ? kata : baris + " " + kata;
                    if (m.stringWidth(coba) > lebar && baris.length() > 0) {
                        hasil.add(baris.toString());
                        baris = new StringBuilder(kata);
                    } else {
                        baris = new StringBuilder(coba);
                    }
                }
                hasil.add(baris.toString());
            }
            return hasil;
        }

        /** Tabel dengan lebar kolom relatif; baris dipecah ke halaman baru bila perlu. */
        void tabel(String[] judulKol, double[] rel, List<String[]> baris, int ukuranFont) {
            double total = 0;
            for (double r : rel) total += r;
            double[] w = new double[rel.length];
            for (int i = 0; i < rel.length; i++) w[i] = CW * rel[i] / total;
            Font f = font(ukuranFont, false), fh = font(ukuranFont, true);
            double lh = ukuranFont + 2.5;
            gambarBarisTabel(judulKol, w, fh, lh, true);
            for (String[] b : baris) {
                // tinggi baris
                int maxBaris = 1;
                List<List<String>> sel = new ArrayList<>();
                for (int i = 0; i < w.length; i++) {
                    List<String> bb = bungkus(i < b.length && b[i] != null ? b[i] : "", w[i] - 4, f);
                    sel.add(bb);
                    maxBaris = Math.max(maxBaris, bb.size());
                }
                double tinggi = maxBaris * lh + 2;
                if (y + tinggi > PH - 28) {
                    baru(judulBagian);
                    gambarBarisTabel(judulKol, w, fh, lh, true);
                }
                gambarSel(sel, w, f, lh, tinggi, false);
            }
            y += 4;
        }

        /** Tabel Kala IV seperti web: selalu 6 baris, jam ke-1 = 4 baris, jam ke-2 = 2 baris (sel jam ke- digabung). */
        void tabelKala4(List<Map<String, String>> k4) {
            String[] jud = {"Jam ke", "Pukul", "Tekanan Darah", "Nadi", "Suhu", "Tinggi Fundus Uteri", "Kontraksi Uterus", "Kandung Kemih", "Perdarahan"};
            double[] rel = {4, 5, 8, 6, 6, 11, 10, 9, 8};
            double tot = 0;
            for (double r : rel) tot += r;
            double[] w = new double[rel.length];
            for (int i = 0; i < w.length; i++) w[i] = CW * rel[i] / tot;
            Font f = font(8, false), fb = font(8, true), fh = font(8, true);
            double lh = 10.5, th = lh + 2;
            gambarBarisTabel(jud, w, fh, lh, true);
            pastikan(th * 6 + 4);
            int[][] grup = {{1, 4}, {2, 2}};
            String[] kunci = {"waktu", "tekanan_darah", "nadi", "suhu", "tfu", "kontraksi_uterus", "kandung_kemih", "perdarahan"};
            int idx = 0;
            for (int[] gr : grup) {
                double y0 = y;
                for (int r = 0; r < gr[1]; r++) {
                    Map<String, String> b = idx < k4.size() ? k4.get(idx) : null;
                    double x = M + w[0];
                    for (int i = 0; i < kunci.length; i++) {
                        g.setColor(GARIS);
                        g.setStroke(new BasicStroke(0.5f));
                        g.draw(new Rectangle2D.Double(x, y, w[i + 1], th));
                        String v = b == null || b.get(kunci[i]) == null ? "" : b.get(kunci[i]);
                        g.setColor(Color.BLACK);
                        g.setFont(f);
                        g.drawString(v, (float) (x + 2), (float) (y + lh - 1));
                        x += w[i + 1];
                    }
                    y += th;
                    idx++;
                }
                g.setColor(GARIS);
                g.draw(new Rectangle2D.Double(M, y0, w[0], y - y0));
                g.setColor(Color.BLACK);
                g.setFont(fb);
                FontMetrics m = g.getFontMetrics();
                String lab = String.valueOf(gr[0]);
                g.drawString(lab, (float) (M + (w[0] - m.stringWidth(lab)) / 2), (float) (y0 + (y - y0) / 2 + 3));
            }
            y += 4;
        }

        /** Bagian VERIFIKASI: QR tanda tangan elektronik bidan & dokter DPJP (isi QR sama dengan lembar2.php). */
        void verifikasi(String namaBidan, java.awt.Image qrBidan, String namaDokter, java.awt.Image qrDokter) {
            pastikan(82);
            bagian("7. VERIFIKASI");
            double kolom = CW / 2, qr = 46;
            String[] nama = {namaBidan, namaDokter};
            String[] peran = {"Bidan Penanggung Jawab", "Dokter DPJP"};
            java.awt.Image[] gambar = {qrBidan, qrDokter};
            for (int i = 0; i < 2; i++) {
                double cx = M + kolom * i + kolom / 2;
                if (gambar[i] != null) g.drawImage(gambar[i], (int) (cx - qr / 2), (int) y, (int) qr, (int) qr, null);
                g.setColor(Color.BLACK);
                g.setFont(font(8, true));
                String n = nama[i] == null || nama[i].isEmpty() ? "-" : nama[i];
                g.drawString(n, (float) (cx - g.getFontMetrics().stringWidth(n) / 2.0), (float) (y + qr + 10));
                g.setFont(font(7.5, false));
                g.setColor(Color.DARK_GRAY);
                g.drawString(peran[i], (float) (cx - g.getFontMetrics().stringWidth(peran[i]) / 2.0), (float) (y + qr + 19));
            }
            y += qr + 20;
        }

        private void gambarBarisTabel(String[] judulKol, double[] w, Font fh, double lh, boolean header) {
            int maxBaris = 1;
            List<List<String>> sel = new ArrayList<>();
            for (int i = 0; i < w.length; i++) {
                List<String> bb = bungkus(judulKol[i], w[i] - 4, fh);
                sel.add(bb);
                maxBaris = Math.max(maxBaris, bb.size());
            }
            pastikan(maxBaris * lh + 4);
            gambarSel(sel, w, fh, lh, maxBaris * lh + 2, header);
        }

        private void gambarSel(List<List<String>> sel, double[] w, Font f, double lh, double tinggi, boolean header) {
            double x = M;
            for (int i = 0; i < w.length; i++) {
                if (header) {
                    g.setColor(new Color(230, 236, 242));
                    g.fill(new Rectangle2D.Double(x, y, w[i], tinggi));
                }
                g.setColor(GARIS);
                g.setStroke(new BasicStroke(0.5f));
                g.draw(new Rectangle2D.Double(x, y, w[i], tinggi));
                g.setColor(Color.BLACK);
                g.setFont(f);
                List<String> bb = sel.get(i);
                for (int j = 0; j < bb.size(); j++) g.drawString(bb.get(j), (float) (x + 2), (float) (y + lh * (j + 1) - 1));
                x += w[i];
            }
            y += tinggi;
        }
    }

    private static Font font(double size, boolean bold) {
        return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 10).deriveFont((float) size);
    }

    private static String s(String v) { return v == null ? "" : v.trim(); }

    /** "x|y|z" -> "a. x; b. y; c. z" */
    private static String daftar(String v) {
        if (s(v).isEmpty()) return "";
        String[] p = v.split("\\|");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.length; i++) {
            if (p[i].trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append("; ");
            sb.append((char) ('a' + i)).append(". ").append(p[i].trim());
        }
        return sb.toString();
    }

    private static String ket(String nilai, String label, String alasan) {
        String n = s(nilai), a = s(alasan);
        if (n.isEmpty() && a.isEmpty()) return "";
        return a.isEmpty() ? n : (n.isEmpty() ? "" : n + ", ") + label + ": " + a;
    }

    private static String gabung(String sep, String... v) {
        StringBuilder sb = new StringBuilder();
        for (String x : v) {
            if (s(x).isEmpty()) continue;
            if (sb.length() > 0) sb.append(sep);
            sb.append(s(x));
        }
        return sb.toString();
    }

    private static Kop muatKop(Connection k) {
        Kop kop = new Kop();
        try (PreparedStatement ps = k.prepareStatement(
                "select nama_instansi,alamat_instansi,kabupaten,propinsi,kontak,email,nama_pt,logo from setting limit 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                kop.namaInstansi = s(rs.getString(1));
                kop.alamat = s(rs.getString(2));
                kop.kabupaten = s(rs.getString(3));
                kop.kota = gabung(", ", rs.getString(3), rs.getString(4));
                kop.kontak = s(rs.getString(5));
                kop.email = s(rs.getString(6));
                kop.namaPt = s(rs.getString(7));
                byte[] b = rs.getBytes(8);
                if (b != null && b.length > 0) {
                    try { kop.logo = javax.imageio.ImageIO.read(new ByteArrayInputStream(b)); } catch (Exception e) { }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif Kop Partograf : " + e);
        }
        return kop;
    }

    /** Susun semua halaman cetak (Lembar 1, lalu Lembar 2) untuk satu No.Rawat. */
    public static List<BufferedImage> buat(Connection k, String noRawat) throws Exception {
        Kop kop = muatKop(k);
        PartografWebDao.Pasien p = PartografWebDao.pasien(k, noRawat);
        if (p == null) throw new Exception("Pasien tidak ditemukan");
        PartografWebDao.Identitas id = PartografWebDao.identitas(k, noRawat);
        List<Map<String, Object>> baris = PartografWebDao.kala12(k, noRawat);
        Map<String, String> c = PartografWebDao.catatan(k, noRawat);
        List<Map<String, String>> k4 = PartografWebDao.kala4(k, noRawat);
        String tglMasuk = "";
        try (PreparedStatement ps = k.prepareStatement("select date_format(tgl_registrasi,'%d-%m-%Y') from reg_periksa where no_rawat=?")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) tglMasuk = s(rs.getString(1));
            }
        }
        SimpleDateFormat fTampil = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        String[] ident = {
            "No. Rawat : " + noRawat, "Nama Pasien : " + p.nama,
            "No. RM : " + p.noRM, "Tgl. Lahir / Umur : " + p.tglLahir + (p.umur.isEmpty() ? "" : " / " + p.umur + " th"),
            "Tgl. Masuk : " + tglMasuk, "Bidan Penanggung Jawab : " + (c != null ? s(c.get("nama_petugas")) : PartografWebDao.namaPetugas(k, id == null ? "" : id.nip))
        };
        Kertas kt = new Kertas(kop, ident);

        // ================= LEMBAR 1 =================
        kt.baru("Partograf WHO 1994 - Lembar 1");
        java.util.Date mulai = PartografWebDao.waktuMulai(id, baris);
        kt.g.setFont(font(8, false));
        kt.g.setColor(Color.BLACK);
        String[] kepala = {
            "Waktu mulai observasi : " + (mulai == null ? "-" : fTampil.format(mulai)),
            "Ketuban pecah sejak : " + (id == null || id.ketubanPecah.isEmpty() ? "-" : waktuId(id.ketubanPecah)),
            "Mulas sejak : " + (id == null || id.mulesSejak.isEmpty() ? "-" : waktuId(id.mulesSejak)),
            "Keterangan : " + (id == null || id.catatan.isEmpty() ? "-" : id.catatan)
        };
        for (int i = 0; i < kepala.length; i += 2) {
            kt.g.drawString(kepala[i], (float) M, (float) (kt.y + 8));
            kt.g.drawString(kepala[i + 1], (float) (M + CW / 2), (float) (kt.y + 8));
            kt.y += 11;
        }
        kt.y += 3;
        PartografWebGrafik.Data d = PartografWebGrafik.bentuk(mulai, baris);
        double tersisa = PH - 28 - kt.y;
        double cadangan = 30 + 10.5 * (Math.min(baris.size(), 10) + 1);   // ruang tabel data observasi di bawah grafik
        double skala = Math.min(CW / PartografWebGrafik.W, (tersisa - cadangan) / PartografWebGrafik.H);
        BufferedImage grafik = PartografWebGrafik.gambar(d, 3);
        kt.g.drawImage(grafik, (int) M, (int) kt.y, (int) (PartografWebGrafik.W * skala), (int) (PartografWebGrafik.H * skala), null);
        kt.y += PartografWebGrafik.H * skala + 4;
        if (d.jamTerakhir() > 16) {
            kt.g.setColor(Color.GRAY);
            kt.g.setFont(font(7, false));
            kt.g.drawString("Catatan: observasi melewati 16 jam; titik setelah jam ke-16 tidak tergambar pada grafik.", (float) M, (float) (PH - 30));
        }

        // data observasi: di halaman yang sama dengan grafik bila muat, selebihnya lanjut ke halaman berikutnya
        kt.bagian("DATA OBSERVASI");
        List<String[]> rows = new ArrayList<>();
        List<String[]> catatanTambahan = new ArrayList<>();
        for (Map<String, Object> r : baris) {
            java.util.Date w = (java.util.Date) r.get("tgl_jam");
            long menit = PartografWebGrafik.menit(PartografWebGrafik.acuan(mulai, baris), w);
            String freq = str(r, "kontraksi_freq"), pemb = str(r, "pembukaan_serviks");
            String td = str(r, "tensi");
            rows.add(new String[]{fTampil.format(w), String.valueOf(menit), str(r, "djj"), str(r, "air_ketuban"), str(r, "moulage"),
                pemb, pemb.isEmpty() ? "" : str(r, "penurunan_kepala"), freq.isEmpty() ? "" : freq + "x/" + str(r, "kontraksi_durasi") + "dtk",
                str(r, "nadi"), td.equals("0/0") ? "" : td, str(r, "suhu"), gabung("/", str(r, "oksitosin"), str(r, "oksitosin_tetes")),
                gabung("/", str(r, "protein_urin"), str(r, "aseton"), str(r, "volume_urin")),
                gabung(" ", str(r, "obat_lain"), str(r, "cairan_iv"))});
            if (!str(r, "catatan_kala12").isEmpty()) catatanTambahan.add(new String[]{str(r, "jam").substring(0, 5), str(r, "catatan_kala12")});
        }
        if (rows.isEmpty()) kt.isi("Observasi", "Belum ada data observasi.");
        else kt.tabel(new String[]{"Waktu", "Menit", "DJJ", "Ket.", "Mol.", "Pemb.", "Turun", "Kontraksi", "Nadi", "TD", "Suhu", "Oks U/L / tts",
            "Urine P/A/Vol", "Obat & Cairan IV"}, new double[]{12, 4, 4, 3.5, 3.5, 4.5, 4, 8, 4, 6, 4, 6.5, 8, 14}, rows, 6);
        if (!catatanTambahan.isEmpty()) {
            kt.bagian("CATATAN TAMBAHAN PERSALINAN");
            kt.tabel(new String[]{"Waktu", "Catatan"}, new double[]{1, 9}, catatanTambahan, 8);
        }

        // ================= LEMBAR 2 =================
        kt.baru("Catatan Persalinan - Partograf Lembar 2");
        if (c == null) {
            kt.isi("Catatan Persalinan", "Belum ada catatan persalinan.");
        } else {
            kt.bagian("1. DATA UMUM PERSALINAN");
            kt.isi("1. Tanggal persalinan", tglId(c.get("tgl")));
            kt.isi("2. Nama bidan penanggung jawab", c.get("nama_petugas"));
            kt.isi("Gravida / Para / Abortus", gabung(" / ", c.get("gravida"), c.get("para"), c.get("abortus")));
            kt.isi("3. Tempat persalinan", c.get("tempat_persalinan"));
            kt.isi("4. Alamat tempat bersalin", c.get("alamat_tempat_bersalin"));
            kt.isi("5. Catatan rujukan kala", c.get("catatan_rujukan_kala"));
            kt.isi("6. Alasan merujuk", c.get("alasan_merujuk"));
            kt.isi("7. Tempat rujukan", c.get("tempat_merujuk"));
            kt.isi("8. Pendamping saat merujuk", c.get("pendamping_saat_merujuk"));

            kt.bagian("2. KALA I");
            kt.isi("9. Partograf melewati garis waspada", c.get("garis_waspada"));
            kt.isi("10. Masalah lain yang ditemukan", c.get("masalah_kala1"));
            kt.isi("11. Penatalaksanaan masalah tersebut", c.get("penatalaksanaan_kala1"));
            kt.isi("12. Hasilnya", c.get("hasil_kala1"));

            kt.bagian("3. KALA II");
            kt.isi("13. Episiotomi", ket(c.get("episiotomi"), "indikasi", c.get("indikasi_episiotomi")));
            kt.isi("14. Pendamping saat persalinan", c.get("pendamping"));
            kt.isi("15. Gawat janin", ket(c.get("gawat_janin"), "tindakan", daftar(c.get("tindakan_gawat_janin"))));
            kt.isi("16. Distosia bahu", ket(c.get("distosia_bahu"), "tindakan", daftar(c.get("tindakan_distosia"))));
            kt.isi("17. Masalah lain", c.get("masalah_kala2"));
            kt.isi("18. Penatalaksanaan masalah tersebut", c.get("penatalaksanaan_kala2"));
            kt.isi("19. Hasilnya", c.get("hasil_kala2"));

            kt.bagian("4. KALA III");
            kt.isi("20. Lama Kala III", s(c.get("lama_kala3")).isEmpty() ? "" : c.get("lama_kala3") + " menit");
            kt.isi("21. Pemberian oksitosin 10 IU", gabung(", ", c.get("oksitosin_100"),
                    s(c.get("waktu_oksitosin_100")).isEmpty() ? "" : "waktu " + c.get("waktu_oksitosin_100") + " menit",
                    s(c.get("alasan_tidak_oksitosin_100")).isEmpty() ? "" : "alasan: " + c.get("alasan_tidak_oksitosin_100")));
            kt.isi("22. Pemberian ulang oksitosin (2x)", ket(c.get("oksitosin_lain"), "alasan", c.get("alasan_tidak_oksitosin_lain")));
            kt.isi("23. Penegangan tali pusat terkendali", ket(c.get("penegang_tali"), "alasan", c.get("alasan_tidak_penegang")));
            kt.isi("24. Masase fundus uteri", ket(c.get("masase_fundus"), "alasan", c.get("alasan_tidak_masase")));
            kt.isi("25. Plasenta lahir lengkap", ket(c.get("plasenta_lengkap"), "tindakan", daftar(c.get("tindakan_plasenta_tidak_lengkap"))));
            kt.isi("26. Plasenta tidak lahir > 30 menit", ket(c.get("plasenta_tidak_lahir_30"), "tindakan", daftar(c.get("tindakan_plasenta_tidak_lahir"))));
            kt.isi("27. Laserasi", ket(c.get("laserasi"), "lokasi", c.get("lokasi_laserasi")));
            kt.isi("28. Derajat laserasi perineum", c.get("derajat_laserasi"));
            kt.isi("29. Atonia uteri", ket(c.get("atonia_uteri"), "tindakan", daftar(c.get("tindakan_atonia"))));
            kt.isi("30. Jumlah perdarahan", s(c.get("jumlah_perdarahan")).isEmpty() ? "" : c.get("jumlah_perdarahan") + " ml");
            kt.isi("31. Masalah lainnya", c.get("masalah_kala3"));
            kt.isi("32. Penatalaksanaan masalah tersebut", c.get("penatalaksanaan_kala3"));
            kt.isi("33. Hasilnya", c.get("hasil_kala3"));

            kt.bagian("5. BAYI BARU LAHIR");
            String lk = s(c.get("lingkar_kepala"));
            try { if (!lk.isEmpty()) lk = String.valueOf(Double.parseDouble(lk)).replaceAll("\\.0$", ""); } catch (Exception e) { }
            kt.isi("34-35. Berat / panjang / lingkar kepala", gabung(" / ", s(c.get("berat_badan_bayi")).isEmpty() ? "" : c.get("berat_badan_bayi") + " gr",
                    s(c.get("panjang_badan_bayi")).isEmpty() ? "" : c.get("panjang_badan_bayi") + " cm", lk.isEmpty() ? "" : lk + " cm"));
            String jk = s(c.get("jenis_kelamin_bayi"));
            kt.isi("36. Jenis kelamin", jk.equals("L") ? "Laki-laki" : jk.equals("P") ? "Perempuan" : jk);
            kt.isi("37. Penilaian bayi baru lahir", c.get("penilaian_bayi"));
            String lahir = s(c.get("bayi_lahir"));
            String tind = lahir.equals("Asfiksia") ? gabung(", ", c.get("tindakan_asfiksia"), c.get("tindakan_asfiksia_lain")) : c.get("tindakan_bayi");
            kt.isi("38. Bayi lahir", ket(lahir, "tindakan", tind));
            kt.isi("Cacat bawaan", c.get("cacat_bawaan"));
            kt.isi("Hipotermi, tindakan", daftar(c.get("hipotermi_tindakan")));
            kt.isi("39. Pemberian ASI", gabung(", ", c.get("pemberian_asi"),
                    s(c.get("waktu_pemberian_asi")).isEmpty() ? "" : "waktu " + c.get("waktu_pemberian_asi") + " jam setelah lahir",
                    s(c.get("alasan_tidak_asi")).isEmpty() ? "" : "alasan: " + c.get("alasan_tidak_asi")));
            kt.isi("40. Masalah lain", c.get("masalah_lain_bayi"));
            kt.isi("Hasilnya", c.get("hasilnya_bayi"));

            kt.bagian("6. PEMANTAUAN KALA IV");
            kt.tabelKala4(k4);
            kt.isi("Masalah yang ditemukan", c.get("masalah_kala4"));
            kt.isi("Tindakan yang dilakukan", c.get("penatalaksanaan_kala4"));
            kt.isi("Hasil akhir Kala IV", c.get("hasilnya_kala4"));

            // 7. VERIFIKASI (QR bidan & dokter DPJP, isi sama dengan web)
            String tglSimpan = tglId(c.get("tgl")).replace('-', '/');
            String namaBidan = s(c.get("nama_petugas")), nipBidan = s(c.get("nip"));
            String namaDokter = "", kdDokter = "";
            try (PreparedStatement ps = k.prepareStatement("select d.kd_dokter,d.nm_dokter from surat_penetapan_dpjp sp "
                    + "inner join dokter d on d.kd_dokter=sp.kd_dokter where sp.no_rawat=? order by sp.tanggal desc limit 1")) {
                ps.setString(1, noRawat);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) { kdDokter = s(rs.getString(1)); namaDokter = s(rs.getString(2)); }
                }
            } catch (Exception ex) {
                System.out.println("Notif DPJP cetak : " + ex);
            }
            kt.verifikasi(namaBidan, qr(kop, namaBidan, nipBidan, tglSimpan),
                    namaDokter.isEmpty() ? "Dokter DPJP tidak ditemukan" : namaDokter,
                    namaDokter.isEmpty() ? null : qr(kop, namaDokter, kdDokter, tglSimpan));
        }
        kt.selesai();
        return kt.halaman;
    }

    /** yyyy-MM-dd -> dd-MM-yyyy */
    private static String tglId(String v) {
        v = s(v);
        return v.matches("\\d{4}-\\d{2}-\\d{2}") ? v.substring(8, 10) + "-" + v.substring(5, 7) + "-" + v.substring(0, 4) : v;
    }

    /** yyyy-MM-ddTHH:mm -> dd-MM-yyyy HH:mm */
    private static String waktuId(String v) {
        v = s(v).replace('T', ' ');
        return v.length() >= 16 && v.charAt(4) == '-' ? tglId(v.substring(0, 10)) + v.substring(10) : v;
    }

    /** QR tanda tangan elektronik; isi teks sama dengan generateBarcode() di lembar2.php. */
    private static java.awt.Image qr(Kop kop, String nama, String nip, String tgl) {
        try {
            String isi = "Dikeluarkan di " + kop.namaInstansi + "\nKabupaten/Kota " + kop.kabupaten
                    + "\nDitandatangani secara elektronik oleh " + nama + " " + nip + " " + tgl;
            // [juli] 16 Nov 2026: iText 5 (CVE) diganti iText 8 barcodes (matriks modul identik, sudah termasuk
            // zona tepi). iText 8 membuat 1 piksel per modul -> diperbesar nearest-neighbor agar tetap tajam.
            java.awt.Image modul = new javax.swing.ImageIcon(
                    new com.itextpdf.barcodes.BarcodeQRCode(isi).createAwtImage(Color.BLACK, Color.WHITE)).getImage();
            int w = modul.getWidth(null), h = modul.getHeight(null);
            if (w <= 0 || h <= 0) return null;
            int k = Math.max(1, 128 / w);
            java.awt.image.BufferedImage b = new java.awt.image.BufferedImage(w * k, h * k, java.awt.image.BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = b.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(modul, 0, 0, w * k, h * k, null);
            g.dispose();
            return b;
        } catch (Throwable e) {
            System.out.println("Notif QR cetak : " + e);
            return null;
        }
    }

    private static String str(Map<String, Object> r, String k) {
        Object o = r.get(k);
        return o == null ? "" : o.toString().trim();
    }
}
