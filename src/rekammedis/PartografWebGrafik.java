package rekammedis;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Grafik Partograf WHO 16 jam untuk data WEB (tabel partograf_identitas + partograf_kala12).
 * Aturan penempatan SAMA dengan versi produksi lembar1.php (aturan GARIS WASPADA):
 *  - titik nol = waktu entri persalinan PERTAMA (pembukaan terisi); bila belum ada, waktu mulai identitas;
 *  - offset = max(0, pembukaan pertama - 4) jam: pembukaan 4 cm -> jam 0, 5 cm -> jam 1, ... 10 cm -> jam 6;
 *  - menit tiap data = max(0, waktu - titik nol) + offset (data sebelum titik nol dijepit ke 0 + offset); jam fase = menit / 60;
 *  - kotak 30 menit = floor(menit / 30); DJJ / pembukaan / penurunan diplot tepat pada menitnya;
 *  - garis waspada (0 jam/4 cm -> 6 jam/10 cm) dan bertindak (+4 jam) tetap.
 * Penggambar diadaptasi dari renderer lembar RM.016.
 */
public final class PartografWebGrafik {

    private PartografWebGrafik() {}

    // ====================== MODEL DATA ======================
    public static class Obs {
        public String id = "";
        public Date waktu;
        public double jam;              // jam fase = (menit sejak titik nol + offset) / 60
        public double djj = Double.NaN, pembukaan = Double.NaN, penurunan = Double.NaN;
        public double kontraksiJml = Double.NaN, sistole = Double.NaN, diastole = Double.NaN, nadi = Double.NaN;
        public String airKetuban = "", penyusupan = "", kontraksiDurasi = "", oksitosinUnit = "", oksitosinTetes = "",
                obatCairan = "", suhu = "", urineVol = "", urineProt = "", urineAseton = "";
    }

    public static class Data {
        public final List<Obs> obs = new ArrayList<>();
        public double offsetJam = 0;     // offset garis waspada (jam) = max(0, pembukaan pertama - 4)
        public Date t0;                  // titik nol: waktu entri persalinan pertama (atau waktu mulai identitas)
        public double jamTerakhir() {
            double m = 0;
            for (Obs o : obs) m = Math.max(m, o.jam);
            return m;
        }
    }

    // ---- Garis waspada / bertindak (sama dengan lembar1.php) ----
    private static final double WASPADA_JAM_AWAL = 0, WASPADA_CM_AWAL = 4, WASPADA_JAM_AKHIR = 6, WASPADA_CM_AKHIR = 10;
    private static final double BERTINDAK_GESER_JAM = 4;

    static double angka(String s) {
        if (s == null) return Double.NaN;
        s = s.trim().replace(',', '.');
        if (s.isEmpty()) return Double.NaN;
        try { return Double.parseDouble(s); } catch (Exception e) { return Double.NaN; }
    }

    private static String teks(String s) { return s == null ? "" : s.trim(); }

    private static boolean isi(Map<String, String> r, String k) { return !teks(r.get(k)).isEmpty(); }

    /**
     * Acuan waktu grafik versi produksi: {titik nol (ms), offset (menit)}. Titik nol = entri persalinan pertama
     * (pembukaan_serviks terisi, waktu paling awal); bila tidak ada = waktu mulai. null bila keduanya tidak ada.
     */
    public static long[] acuan(Date mulai, List<Map<String, Object>> baris) {
        Date pertama = null;
        double pemb = Double.NaN;
        for (Map<String, Object> r : baris) {
            Object p = r.get("pembukaan_serviks");
            if (p == null || p.toString().trim().isEmpty()) continue;
            Date w = (Date) r.get("tgl_jam");
            if (pertama == null || w.before(pertama)) {
                pertama = w;
                pemb = angka(p.toString());
            }
        }
        Date t0 = pertama != null ? pertama : mulai;
        if (t0 == null) return null;
        long off = (pertama != null && !Double.isNaN(pemb)) ? Math.max(0, (long) pemb - 4) * 60L : 0L;
        return new long[]{t0.getTime(), off};
    }

    /** Menit posisi grafik untuk waktu w: max(0, w - titik nol) + offset (sama dengan recomputeMenit() di web). */
    public static long menit(long[] ac, Date w) {
        if (ac == null) return 0;
        return Math.max(0L, (w.getTime() - ac[0]) / 60000L) + ac[1];
    }

    /**
     * Bentuk Data dari waktu mulai dan baris partograf_kala12 (kunci = nama kolom, tambah "tgl_jam" = Date, "id").
     * Aturan baris sama dengan lembar1.php: tiap parameter tampil bila kolomnya tidak kosong.
     */
    public static Data bentuk(Date mulai, List<Map<String, Object>> baris) {
        Data d = new Data();
        long[] ac = acuan(mulai, baris);
        if (ac == null) return d;
        d.t0 = new Date(ac[0]);
        d.offsetJam = ac[1] / 60.0;
        for (Map<String, Object> raw : baris) {
            @SuppressWarnings("unchecked") Map<String, String> r = (Map<String, String>) (Map<?, ?>) raw;
            Date w = (Date) raw.get("tgl_jam");
            Obs o = new Obs();
            o.id = teks(r.get("id"));
            o.waktu = w;
            o.jam = menit(ac, w) / 60.0;
            if (isi(r, "djj")) o.djj = angka(r.get("djj"));
            if (isi(r, "air_ketuban")) o.airKetuban = teks(r.get("air_ketuban"));
            if (isi(r, "moulage")) o.penyusupan = teks(r.get("moulage"));
            if (isi(r, "suhu")) o.suhu = teks(r.get("suhu"));
            if (isi(r, "oksitosin")) { o.oksitosinUnit = teks(r.get("oksitosin")); o.oksitosinTetes = teks(r.get("oksitosin_tetes")); }
            if (isi(r, "volume_urin")) {
                o.urineVol = teks(r.get("volume_urin")).equals("-") ? "" : teks(r.get("volume_urin"));
                o.urineProt = teks(r.get("protein_urin"));
                o.urineAseton = teks(r.get("aseton"));
            }
            if (isi(r, "obat_lain")) o.obatCairan = (teks(r.get("obat_lain")) + " " + teks(r.get("cairan_iv"))).trim();
            if (isi(r, "tensi")) {
                String[] p = teks(r.get("tensi")).split("/");
                double s = p.length > 0 ? angka(p[0]) : Double.NaN, di = p.length > 1 ? angka(p[1]) : Double.NaN;
                if (!Double.isNaN(s) && s > 0) o.sistole = s;
                if (!Double.isNaN(di) && di > 0) o.diastole = di;
            }
            if (isi(r, "nadi")) { double n = angka(r.get("nadi")); if (!Double.isNaN(n) && n > 0) o.nadi = n; }
            if (isi(r, "kontraksi_freq")) {
                o.kontraksiJml = angka(r.get("kontraksi_freq"));
                double lama = angka(r.get("kontraksi_durasi"));
                o.kontraksiDurasi = Double.isNaN(lama) ? "" : (lama > 40 ? ">40" : (lama >= 20 ? "20-40" : "<20"));
            }
            if (isi(r, "pembukaan_serviks")) {
                o.pembukaan = angka(r.get("pembukaan_serviks"));
                double pk = angka(r.get("penurunan_kepala"));
                o.penurunan = Double.isNaN(pk) ? 0 : pk;
            }
            d.obs.add(o);
        }
        return d;
    }

    // ====================== RENDERER ======================
    /** Ukuran logis grafik (satuan = point Jasper; 555 = lebar kolom A4). */
    public static final int W = 555, H = 618;

    private static final double LBL = 115;          // kolom label kiri
    private static final double GX = LBL;           // awal grid
    private static final int JAM = 16, SEL = JAM * 2;
    private static final double GW = 432;           // lebar grid
    private static final double CW = GW / SEL;      // lebar 1 kotak (30 menit)
    private static final double HW = CW * 2;        // lebar 1 jam

    // posisi vertikal tiap bagian
    private static final double H_DJJ = 126, H_AK = 20, H_PB = 132, H_WK = 11, H_KT = 45,
            H_OK = 20, H_OC = 30, H_TD = 132, H_SH = 12, H_UR = 30;
    private static final double Y_DJJ = 2;                          // DJJ 80..200, 12 baris
    private static final double Y_AK = Y_DJJ + H_DJJ + 6;           // air ketuban + penyusupan
    private static final double Y_PB = Y_AK + H_AK + 6;             // pembukaan 0..10
    private static final double Y_WK = Y_PB + H_PB + 12;            // waktu (jam), di bawah angka jam
    private static final double Y_KT = Y_WK + H_WK + 6;             // kontraksi 1..5
    private static final double Y_OK = Y_KT + H_KT + 6;             // oksitosin U/L + tetes
    private static final double Y_OC = Y_OK + H_OK + 4;             // obat & cairan IV
    private static final double Y_TD = Y_OC + H_OC + 4;             // nadi / TD 60..180
    private static final double Y_SH = Y_TD + H_TD + 6;             // suhu
    private static final double Y_UR = Y_SH + H_SH + 6;             // urine 3 baris

    private static final Color GRID = new Color(150, 150, 150);
    private static final Color GRID_HALUS = new Color(205, 205, 205);

    // ---- gaya gambar (diset per pemanggilan gambar(), yang synchronized) ----
    private static boolean WARNA = false;   // false = hitam-putih seperti kertas (untuk cetak)
    private static Obs SOROT = null;        // observasi yang ditandai (baris tabel yang diklik)

    // palet warna tampilan layar
    private static final Color C_DJJ = new Color(0, 90, 200);
    private static final Color C_DJJ_NORMAL = new Color(215, 245, 215);
    private static final Color C_PEMBUKAAN = new Color(200, 0, 0);
    private static final Color C_TURUN = new Color(0, 70, 170);
    private static final Color C_WASPADA = new Color(235, 140, 0);
    private static final Color C_BERTINDAK = new Color(200, 0, 0);
    private static final Color C_NADI = new Color(190, 0, 110);
    private static final Color C_TD = new Color(0, 70, 160);
    private static final Color C_TD_NORMAL = new Color(220, 232, 252);
    private static final Color C_KT_RENDAH = new Color(220, 170, 0);
    private static final Color C_KT_SEDANG = new Color(235, 110, 0);
    private static final Color C_KT_KUAT = new Color(190, 20, 20);
    private static final Color C_SOROT = new Color(255, 230, 60, 120);
    private static final Color C_SOROT_GARIS = new Color(230, 150, 0);

    private static Color w(Color c) { return WARNA ? c : Color.BLACK; }

    /** Render hitam-putih seperti kertas (dipakai untuk cetak). scale = piksel per point. */
    public static BufferedImage gambar(Data d, double scale) {
        return gambar(d, scale, false, null);
    }

    /**
     * Render grafik. warna = true untuk tampilan layar; idSorot = id observasi yang ditandai
     * (pita kuning pada kolom waktunya & titik-titiknya dilingkari), null bila tidak ada.
     */
    public static BufferedImage gambar(Data d, double scale, boolean warna, String idSorot) {
        int w = (int) Math.ceil(W * scale), h = (int) Math.ceil(H * scale);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, w, h);
        g.scale(scale, scale);
        lukis(g, d, warna, idSorot);
        g.dispose();
        return img;
    }

    /**
     * Gambar grafik langsung ke Graphics2D dalam satuan point (W x H); pemanggil yang mengatur
     * skala/geser. Dipakai panel grafik di form agar tajam pada ukuran berapa pun.
     */
    public static synchronized void lukis(Graphics2D g, Data d, boolean warna, String idSorot) {
        if (d == null) d = new Data();
        WARNA = warna;
        SOROT = null;
        if (idSorot != null) {
            for (Obs o : d.obs) if (idSorot.equals(o.id)) SOROT = o;
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        try {
            gambarKe(g, d);
        } finally {
            WARNA = false;
            SOROT = null;
        }
    }

    /**
     * id observasi pada titik klik (koordinat point). Kolom satu observasi = dari garis waktunya
     * sampai 1 kotak (30 menit) ke kanan. Bila beberapa observasi berdekatan, diambil yang terdekat.
     */
    public static String idPadaTitik(Data d, double xPt, double yPt) {
        if (d == null || xPt < GX - 3 || xPt > GX + GW || yPt < Y_DJJ || yPt > Y_UR + H_UR) return null;
        String hasil = null;
        double terbaik = Double.MAX_VALUE;
        for (Obs o : d.obs) {
            if (!dalamGrid(o.jam)) continue;
            double x0 = xJam(o.jam);
            if (xPt >= x0 - 3 && xPt <= x0 + CW) {
                double jarak = Math.abs(xPt - (x0 + CW / 2));
                if (jarak < terbaik) { terbaik = jarak; hasil = o.id; }
            }
        }
        return hasil;
    }

    /** Posisi x (point) kolom observasi yang ditandai; -1 bila tidak ada. Untuk menggulir tampilan. */
    public static double xSorot(Data d, String idSorot) {
        if (d == null || idSorot == null) return -1;
        for (Obs o : d.obs) if (idSorot.equals(o.id) && dalamGrid(o.jam)) return xJam(o.jam);
        return -1;
    }

    private static void gambarKe(Graphics2D g, Data d) {
        if (WARNA) latarWarna(g);
        if (SOROT != null && dalamGrid(SOROT.jam)) pitaSorot(g);
        bagianDJJ(g, d);
        bagianKetuban(g, d);
        bagianPembukaan(g, d);
        bagianWaktu(g, d);
        bagianKontraksi(g, d);
        bagianOksitosin(g, d);
        bagianObat(g, d);
        bagianNadiTD(g, d);
        bagianSuhu(g, d);
        bagianUrine(g, d);
        if (SOROT != null && dalamGrid(SOROT.jam)) lingkariSorot(g);
    }

    /** Pita zona normal: DJJ 120-160 (hijau muda), tekanan darah 90-140 (biru muda). */
    private static void latarWarna(Graphics2D g) {
        g.setColor(C_DJJ_NORMAL);
        double y160 = yNilai(160, 80, 200, Y_DJJ, H_DJJ), y120 = yNilai(120, 80, 200, Y_DJJ, H_DJJ);
        g.fill(new Rectangle2D.Double(GX, y160, GW, y120 - y160));
        g.setColor(C_TD_NORMAL);
        double y140 = yNilai(140, 60, 180, Y_TD, H_TD), y90 = yNilai(90, 60, 180, Y_TD, H_TD);
        g.fill(new Rectangle2D.Double(GX, y140, GW, y90 - y140));
        // daerah di kanan garis bertindak diberi merah sangat muda
        Path2D p = new Path2D.Double();
        double geser = BERTINDAK_GESER_JAM * HW;
        p.moveTo(xJam(WASPADA_JAM_AWAL) + geser, yNilai(WASPADA_CM_AWAL, 0, 10, Y_PB, H_PB));
        p.lineTo(xJam(WASPADA_JAM_AKHIR) + geser, yNilai(WASPADA_CM_AKHIR, 0, 10, Y_PB, H_PB));
        p.lineTo(GX + GW, Y_PB);
        p.lineTo(GX + GW, yNilai(WASPADA_CM_AWAL, 0, 10, Y_PB, H_PB));
        p.closePath();
        g.setColor(new Color(255, 225, 225));
        g.fill(p);
    }

    /** Pita kuning vertikal pada kolom waktu observasi yang dipilih, dari DJJ sampai urine. */
    private static void pitaSorot(Graphics2D g) {
        double x = xJam(SOROT.jam);
        double y0 = Y_DJJ, y1 = Y_UR + H_UR;
        g.setColor(C_SOROT);
        g.fill(new Rectangle2D.Double(x - 2.5, y0, CW + 2.5, y1 - y0));
        g.setColor(C_SOROT_GARIS);
        g.setStroke(new BasicStroke(0.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{2f, 1.5f}, 0));
        g.draw(new Line2D.Double(x, y0, x, y1));
    }

    /** Lingkari titik-titik observasi terpilih + label jamnya. */
    private static void lingkariSorot(Graphics2D g) {
        Obs o = SOROT;
        double x = xJam(o.jam);
        g.setColor(C_SOROT_GARIS);
        g.setStroke(new BasicStroke(1.1f));
        double r = 4.2;
        if (ada(o.djj)) g.draw(new Ellipse2D.Double(x - r, yNilai(Math.max(80, Math.min(200, o.djj)), 80, 200, Y_DJJ, H_DJJ) - r, r * 2, r * 2));
        if (ada(o.pembukaan) && o.pembukaan > 0) g.draw(new Ellipse2D.Double(x - r, yNilai(Math.min(10, o.pembukaan), 0, 10, Y_PB, H_PB) - r, r * 2, r * 2));
        if (ada(o.penurunan)) g.draw(new Ellipse2D.Double(x - r, yNilai(Math.max(0, Math.min(5, o.penurunan)), 0, 10, Y_PB, H_PB) - r, r * 2, r * 2));
        if (ada(o.nadi)) g.draw(new Ellipse2D.Double(x - r, yNilai(Math.max(60, Math.min(180, o.nadi)), 60, 180, Y_TD, H_TD) - r, r * 2, r * 2));
        // label jam di atas grafik DJJ
        String s = new java.text.SimpleDateFormat("HH:mm").format(o.waktu);
        g.setFont(font(5.6, true));
        FontMetrics fm = g.getFontMetrics();
        double lw = fm.stringWidth(s) + 4, lx = Math.min(x - lw / 2, GX + GW - lw), ly = Y_DJJ + 1;
        g.setColor(C_SOROT_GARIS);
        g.fill(new Rectangle2D.Double(lx, ly, lw, 7.5));
        g.setColor(Color.WHITE);
        g.drawString(s, (float) (lx + 2), (float) (ly + 6));
    }

    // ---------- helper gambar ----------
    private static Font font(double size, boolean bold) {
        return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, 10).deriveFont((float) size);
    }

    private static void garis(Graphics2D g, double x1, double y1, double x2, double y2, Color c, float tebal) {
        g.setColor(c);
        g.setStroke(new BasicStroke(tebal));
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void kotak(Graphics2D g, double x, double y, double w, double h) {
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(0.8f));
        g.draw(new Rectangle2D.Double(x, y, w, h));
    }

    /** Teks rata kanan pada (xKanan, yTengah). */
    private static void teksKanan(Graphics2D g, String s, double xKanan, double yTengah, double size, boolean bold) {
        g.setColor(Color.BLACK);
        g.setFont(font(size, bold));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (float) (xKanan - fm.stringWidth(s)), (float) (yTengah + fm.getAscent() / 2.0 - 0.6));
    }

    private static void teksKiri(Graphics2D g, String s, double x, double yTengah, double size, boolean bold) {
        g.setColor(Color.BLACK);
        g.setFont(font(size, bold));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (float) x, (float) (yTengah + fm.getAscent() / 2.0 - 0.6));
    }

    /** Teks di tengah kotak; dikecilkan bila tidak muat. */
    private static void teksTengah(Graphics2D g, String s, double x, double y, double w, double h, double size, Color c) {
        if (s == null || s.isEmpty()) return;
        g.setColor(c);
        Font f = font(size, false);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        while (fm.stringWidth(s) > w - 0.6 && f.getSize2D() > 3.2f) {
            f = f.deriveFont(f.getSize2D() - 0.3f);
            g.setFont(f);
            fm = g.getFontMetrics();
        }
        g.drawString(s, (float) (x + (w - fm.stringWidth(s)) / 2.0), (float) (y + h / 2.0 + fm.getAscent() / 2.0 - 0.6));
    }

    /** Teks diputar 90 derajat (dibaca dari bawah ke atas), di tengah kotak. */
    private static void teksTegak(Graphics2D g, String s, double cx, double cy, double maks, double size, boolean bold) {
        if (s == null || s.isEmpty()) return;
        AffineTransform lama = g.getTransform();
        g.translate(cx, cy);
        g.rotate(-Math.PI / 2);
        g.setColor(Color.BLACK);
        Font f = font(size, bold);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        while (fm.stringWidth(s) > maks && s.length() > 1) {
            s = s.substring(0, s.length() - 1);
        }
        g.drawString(s, (float) (-fm.stringWidth(s) / 2.0), (float) (fm.getAscent() / 2.0 - 0.6));
        g.setTransform(lama);
    }

    /** Grid kolom 32 kotak (garis jam lebih tebal) + baris horizontal sebanyak 'baris'. */
    private static void grid(Graphics2D g, double y, double h, int baris) {
        for (int c = 1; c < SEL; c++) {
            double x = GX + c * CW;
            garis(g, x, y, x, y + h, c % 2 == 0 ? GRID : GRID_HALUS, c % 2 == 0 ? 0.45f : 0.3f);
        }
        for (int r = 1; r < baris; r++) {
            double yy = y + r * h / baris;
            garis(g, GX, yy, GX + GW, yy, GRID, 0.35f);
        }
        kotak(g, GX, y, GW, h);
    }

    private static boolean ada(double v) { return !Double.isNaN(v); }

    private static double xJam(double jam) { return GX + jam * HW; }

    /** Tengah kotak 30 menit (tekanan darah & nadi pada lembar web diplot di tengah kolom). */
    private static double xKolom(double jam) { int c = sel(jam); return GX + ((c < 0 ? 0 : c) + 0.5) * CW; }

    private static boolean dalamGrid(double jam) { return jam >= -0.001 && jam <= JAM + 0.001; }

    /** Indeks kotak 30 menit (0..31) untuk posisi jam; -1 bila di luar lembar. */
    private static int sel(double jam) {
        if (!dalamGrid(jam)) return -1;
        int i = (int) Math.floor(jam * 2 + 1e-6);
        return Math.min(Math.max(i, 0), SEL - 1);
    }

    private static double yNilai(double v, double min, double max, double y, double h) {
        return y + (max - v) / (max - min) * h;
    }

    private static void titik(Graphics2D g, double x, double y, double r, Color c) {
        g.setColor(c);
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }

    // ---------- DJJ ----------
    private static void bagianDJJ(Graphics2D g, Data d) {
        double y = Y_DJJ, h = H_DJJ;
        grid(g, y, h, 12);
        teksKiri(g, "Denyut", 72, y + 44, 6.2, false);
        teksKiri(g, "Jantung", 72, y + 51, 6.2, false);
        teksKiri(g, "Janin", 72, y + 58, 6.2, false);
        teksKiri(g, "( /menit)", 72, y + 65, 6.2, false);
        for (int v = 80; v <= 200; v += 10) {
            teksKanan(g, String.valueOf(v), GX - 2, yNilai(v, 80, 200, y, h), 5.4, false);
        }
        double px = -1, py = -1;
        for (Obs o : d.obs) {
            if (!ada(o.djj) || !dalamGrid(o.jam)) { continue; }
            double x = xJam(o.jam), yy = yNilai(Math.max(80, Math.min(200, o.djj)), 80, 200, y, h);
            if (px >= 0) garis(g, px, py, x, yy, w(C_DJJ), 0.7f);
            px = x; py = yy;
        }
        for (Obs o : d.obs) {
            if (!ada(o.djj) || !dalamGrid(o.jam)) continue;
            double x = xJam(o.jam), yy = yNilai(Math.max(80, Math.min(200, o.djj)), 80, 200, y, h);
            titik(g, x, yy, 1.6, (o.djj < 120 || o.djj > 160) ? Color.RED : w(C_DJJ));
        }
    }

    // ---------- Air ketuban / penyusupan ----------
    private static void bagianKetuban(Graphics2D g, Data d) {
        double y = Y_AK, h = H_AK;
        grid(g, y, h, 2);
        teksKanan(g, "Air Ketuban", GX - 3, y + h / 4, 6.2, false);
        teksKanan(g, "Penyusupan", GX - 3, y + h * 3 / 4, 6.2, false);
        for (Obs o : d.obs) {
            int c = sel(o.jam);
            if (c < 0) continue;
            Color ck = "M".equals(o.airKetuban) ? new Color(140, 90, 0) : "D".equals(o.airKetuban) ? Color.RED
                    : "J".equals(o.airKetuban) ? new Color(0, 110, 200) : Color.BLACK;
            teksTengah(g, o.airKetuban, GX + c * CW, y, CW, h / 2, 6, w(ck));
            teksTengah(g, o.penyusupan, GX + c * CW, y + h / 2, CW, h / 2, 6, Color.BLACK);
        }
    }

    // ---------- Pembukaan & penurunan + garis waspada/bertindak ----------
    private static void bagianPembukaan(Graphics2D g, Data d) {
        double y = Y_PB, h = H_PB;
        grid(g, y, h, 10);
        for (int v = 0; v <= 10; v++) {
            teksKanan(g, String.valueOf(v), GX - 2, yNilai(v, 0, 10, y, h), 5.6, false);
        }
        // label tegak seperti kertas
        teksTegak(g, "Pembukaan Serviks (cm) beri tanda X", 8, y + h / 2, h, 6, false);
        garis(g, 18, y + 4, 18, y + h - 2, Color.BLACK, 0.5f);
        garis(g, 15, y + 4, 21, y + 4, Color.BLACK, 0.5f);
        garis(g, 15, y + h - 2, 21, y + h - 2, Color.BLACK, 0.5f);
        teksTegak(g, "Turunnya Kepala", 55, yNilai(2.5, 0, 10, y, h), 64, 5.6, false);
        teksTegak(g, "beri tanda O", 62, yNilai(2.5, 0, 10, y, h), 64, 5.6, false);
        double yt5 = yNilai(5, 0, 10, y, h), yt0 = yNilai(0, 0, 10, y, h);
        garis(g, 46, yt5, 46, yt0, Color.BLACK, 0.5f);
        garis(g, 43, yt5, 49, yt5, Color.BLACK, 0.5f);
        garis(g, 43, yt0, 49, yt0, Color.BLACK, 0.5f);

        // garis waspada & bertindak: posisi tetap
        double xw1 = xJam(WASPADA_JAM_AWAL), yw1 = yNilai(WASPADA_CM_AWAL, 0, 10, y, h);
        double xw2 = xJam(WASPADA_JAM_AKHIR), yw2 = yNilai(WASPADA_CM_AKHIR, 0, 10, y, h);
        double geser = BERTINDAK_GESER_JAM * HW;
        garis(g, xw1, yw1, xw2, yw2, w(C_WASPADA), WARNA ? 1.4f : 1.0f);
        garis(g, xw1 + geser, yw1, xw2 + geser, yw2, w(C_BERTINDAK), WARNA ? 1.4f : 1.0f);
        double sudut = Math.atan2(yw2 - yw1, xw2 - xw1);
        labelMiring(g, "WASPADA", xw1 + (xw2 - xw1) * 0.42, yw1 + (yw2 - yw1) * 0.42 - 2.5, sudut, w(C_WASPADA));
        labelMiring(g, "BERTINDAK", xw1 + geser + (xw2 - xw1) * 0.42, yw1 + (yw2 - yw1) * 0.42 - 2.5, sudut, w(C_BERTINDAK));

        // angka jam 0..16 di bawah grid
        for (int j = 0; j <= JAM; j++) {
            g.setFont(font(5.6, false));
            FontMetrics fm = g.getFontMetrics();
            String s = String.valueOf(j);
            g.setColor(Color.BLACK);
            g.drawString(s, (float) (xJam(j) - fm.stringWidth(s) / 2.0), (float) (y + h + 7.5));
        }

        // pembukaan (X) + garis
        double px = -1, py = -1;
        for (Obs o : d.obs) {
            if (!ada(o.pembukaan) || !dalamGrid(o.jam)) continue;
            double x = xJam(o.jam), yy = yNilai(Math.min(10, o.pembukaan), 0, 10, y, h);
            if (px >= 0) garis(g, px, py, x, yy, w(C_PEMBUKAAN), 0.7f);
            px = x; py = yy;
        }
        for (Obs o : d.obs) {
            if (!ada(o.pembukaan) || !dalamGrid(o.jam)) continue;
            double x = xJam(o.jam), yy = yNilai(Math.min(10, o.pembukaan), 0, 10, y, h);
            g.setColor(w(C_PEMBUKAAN));
            g.setStroke(new BasicStroke(1.0f));
            double r = 2.6;
            g.draw(new Line2D.Double(x - r, yy - r, x + r, yy + r));
            g.draw(new Line2D.Double(x - r, yy + r, x + r, yy - r));
        }
        // turunnya kepala (O): skala 5/5..0/5 pada garis 5..0
        px = -1; py = -1;
        for (Obs o : d.obs) {
            if (!ada(o.penurunan) || !dalamGrid(o.jam)) continue;
            double x = xJam(o.jam), yy = yNilai(Math.max(0, Math.min(5, o.penurunan)), 0, 10, y, h);
            if (px >= 0) {
                g.setColor(w(C_TURUN));
                g.setStroke(new BasicStroke(0.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{2f, 1.5f}, 0));
                g.draw(new Line2D.Double(px, py, x, yy));
            }
            px = x; py = yy;
        }
        for (Obs o : d.obs) {
            if (!ada(o.penurunan) || !dalamGrid(o.jam)) continue;
            double x = xJam(o.jam), yy = yNilai(Math.max(0, Math.min(5, o.penurunan)), 0, 10, y, h);
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(x - 2.4, yy - 2.4, 4.8, 4.8));
            g.setColor(w(C_TURUN));
            g.setStroke(new BasicStroke(0.8f));
            g.draw(new Ellipse2D.Double(x - 2.4, yy - 2.4, 4.8, 4.8));
        }
    }

    private static void labelMiring(Graphics2D g, String s, double x, double y, double sudut, Color c) {
        AffineTransform lama = g.getTransform();
        g.translate(x, y);
        g.rotate(sudut);
        g.setFont(font(6, WARNA));
        g.setColor(c);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, (float) (-fm.stringWidth(s) / 2.0), 0f);
        g.setTransform(lama);
    }

    // ---------- Waktu (jam) ----------
    private static void bagianWaktu(Graphics2D g, Data d) {
        double y = Y_WK, h = H_WK;
        for (int j = 1; j < JAM; j++) garis(g, xJam(j), y, xJam(j), y + h, GRID, 0.45f);
        kotak(g, GX, y, GW, h);
        teksKanan(g, "Waktu", GX - 3, y + 2, 6.2, false);
        teksKanan(g, "(Jam)", GX - 3, y + 9, 6.2, false);
        if (d.t0 == null) return;
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("HH:mm");
        int mulai = (int) Math.floor(d.offsetJam + 1e-6);
        for (int j = mulai; j < JAM; j++) {
            long ms = d.t0.getTime() + Math.round((j - d.offsetJam) * 3600000.0);
            teksTengah(g, f.format(new Date(ms)), xJam(j), y, HW, h, 5.6, Color.BLACK);
        }
    }

    // ---------- Kontraksi ----------
    private static void bagianKontraksi(Graphics2D g, Data d) {
        double y = Y_KT, h = H_KT, rh = h / 5;
        grid(g, y, h, 5);
        for (int r = 1; r <= 5; r++) {
            teksKanan(g, String.valueOf(r), GX - 2, y + h - (r - 0.5) * rh, 5.6, false);
        }
        teksKiri(g, "Kontraksi", 2, y + 14, 6.2, false);
        teksKiri(g, "Tiap", 2, y + 21, 6.2, false);
        teksKiri(g, "10 Menit", 2, y + 28, 6.2, false);
        // legenda seperti kertas
        double lx = 48, lw = 12, lh = 7;
        String[] ket = {"< 20", "20 - 40", "> 40"};
        String[] dur = {"< 20", "20 - 40", "> 40"};
        for (int i = 0; i < 3; i++) {
            double ly = y + 2 + i * 10;
            isiKontraksi(g, lx, ly, lw, lh, dur[i]);
            teksKiri(g, ket[i], lx + lw + 2, ly + lh / 2, 5.4, false);
        }
        teksKiri(g, "(detik)", lx + lw + 2, y + 2 + 30 + lh / 2, 5.4, false);

        for (Obs o : d.obs) {
            int c = sel(o.jam);
            if (c < 0 || !ada(o.kontraksiJml) || o.kontraksiJml <= 0) continue;
            int n = (int) Math.min(5, Math.round(o.kontraksiJml));
            for (int b = 0; b < n; b++) {
                double by = y + h - (b + 1) * rh;
                isiKontraksi(g, GX + c * CW + 0.6, by + 0.6, CW - 1.2, rh - 1.2, o.kontraksiDurasi);
            }
        }
    }

    /** &lt;20 detik = titik-titik, 20-40 detik = arsir miring, &gt;40 detik = blok hitam. */
    private static void isiKontraksi(Graphics2D g, double x, double y, double w, double h, String durasi) {
        String dz = durasi == null ? "" : durasi.replace(" ", "");
        java.awt.Shape klipLama = g.getClip();
        g.clip(new Rectangle2D.Double(x, y, w, h));
        if (dz.startsWith(">")) {
            g.setColor(w(C_KT_KUAT));
            g.fill(new Rectangle2D.Double(x, y, w, h));
        } else if (dz.startsWith("20")) {
            if (WARNA) {
                g.setColor(new Color(255, 225, 190));
                g.fill(new Rectangle2D.Double(x, y, w, h));
            }
            g.setColor(w(C_KT_SEDANG));
            g.setStroke(new BasicStroke(0.45f));
            for (double s = -h; s < w + h; s += 2.0) {
                g.draw(new Line2D.Double(x + s, y + h, x + s + h, y));
            }
        } else {
            if (WARNA) {
                g.setColor(new Color(255, 245, 200));
                g.fill(new Rectangle2D.Double(x, y, w, h));
            }
            for (double px = x + 1; px < x + w; px += 1.8) {
                for (double py = y + 1; py < y + h; py += 1.8) {
                    titik(g, px, py, 0.35, w(C_KT_RENDAH));
                }
            }
        }
        g.setClip(klipLama);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(0.5f));
        g.draw(new Rectangle2D.Double(x, y, w, h));
    }

    // ---------- Oksitosin ----------
    private static void bagianOksitosin(Graphics2D g, Data d) {
        double y = Y_OK, h = H_OK;
        grid(g, y, h, 2);
        teksKanan(g, "Oksitosin U/L", GX - 3, y + h / 4, 6.2, false);
        teksKanan(g, "(tetes/menit)", GX - 3, y + h * 3 / 4, 6.2, false);
        for (Obs o : d.obs) {
            int c = sel(o.jam);
            if (c < 0) continue;
            teksTengah(g, o.oksitosinUnit, GX + c * CW, y, CW, h / 2, 5.4, Color.BLACK);
            teksTengah(g, o.oksitosinTetes, GX + c * CW, y + h / 2, CW, h / 2, 5.4, Color.BLACK);
        }
    }

    // ---------- Obat & cairan IV ----------
    private static void bagianObat(Graphics2D g, Data d) {
        double y = Y_OC, h = H_OC;
        grid(g, y, h, 1);
        teksKanan(g, "Obat dan", GX - 3, y + h / 2 - 4, 6.2, false);
        teksKanan(g, "Cairan IV", GX - 3, y + h / 2 + 4, 6.2, false);
        for (Obs o : d.obs) {
            int c = sel(o.jam);
            if (c < 0) continue;
            teksTegak(g, o.obatCairan, GX + c * CW + CW / 2, y + h / 2, h - 2, 4.8, false);
        }
    }

    // ---------- Nadi & tekanan darah ----------
    private static void bagianNadiTD(Graphics2D g, Data d) {
        double y = Y_TD, h = H_TD;
        grid(g, y, h, 12);
        for (int v = 60; v <= 180; v += 10) {
            teksKanan(g, String.valueOf(v), GX - 2, yNilai(v, 60, 180, y, h), 5.4, false);
        }
        teksKiri(g, "Nadi", 72, y + 14, 6.2, false);
        titik(g, 66, y + 14, 1.5, w(C_NADI));
        teksKiri(g, "Tekanan", 66, y + 70, 6.2, false);
        teksKiri(g, "Darah", 66, y + 77, 6.2, false);
        garis(g, 58, y + 62, 58, y + 86, Color.BLACK, 0.6f);
        garis(g, 55, y + 62, 61, y + 62, Color.BLACK, 0.6f);
        garis(g, 55, y + 86, 61, y + 86, Color.BLACK, 0.6f);

        // tekanan darah: panah sistole (atas) - diastole (bawah)
        for (Obs o : d.obs) {
            if (!ada(o.sistole) || !ada(o.diastole) || !dalamGrid(o.jam)) continue;
            double x = xKolom(o.jam);
            double ys = yNilai(Math.max(60, Math.min(180, o.sistole)), 60, 180, y, h);
            double yd = yNilai(Math.max(60, Math.min(180, o.diastole)), 60, 180, y, h);
            garis(g, x, ys, x, yd, w(C_TD), WARNA ? 0.9f : 0.7f);
            Path2D atas = new Path2D.Double();
            atas.moveTo(x - 1.8, ys - 2.6); atas.lineTo(x, ys); atas.lineTo(x + 1.8, ys - 2.6);
            Path2D bawah = new Path2D.Double();
            bawah.moveTo(x - 1.8, yd + 2.6); bawah.lineTo(x, yd); bawah.lineTo(x + 1.8, yd + 2.6);
            g.setStroke(new BasicStroke(0.7f));
            g.draw(atas);
            g.draw(bawah);
        }
        // nadi: titik + garis
        double px = -1, py = -1;
        for (Obs o : d.obs) {
            if (!ada(o.nadi) || !dalamGrid(o.jam)) continue;
            double x = xKolom(o.jam), yy = yNilai(Math.max(60, Math.min(180, o.nadi)), 60, 180, y, h);
            if (px >= 0) garis(g, px, py, x, yy, w(C_NADI), 0.6f);
            px = x; py = yy;
        }
        for (Obs o : d.obs) {
            if (!ada(o.nadi) || !dalamGrid(o.jam)) continue;
            double x = xKolom(o.jam), yy = yNilai(Math.max(60, Math.min(180, o.nadi)), 60, 180, y, h);
            titik(g, x, yy, 1.5, w(C_NADI));
        }
    }

    // ---------- Suhu ----------
    private static void bagianSuhu(Graphics2D g, Data d) {
        double y = Y_SH, h = H_SH;
        grid(g, y, h, 1);
        teksKanan(g, "Suhu °C", GX - 3, y + h / 2, 6.2, false);
        for (Obs o : d.obs) {
            int c = sel(o.jam);
            if (c < 0) continue;
            double sh = angka(o.suhu);
            teksTengah(g, o.suhu, GX + c * CW, y, CW, h, 5, w(ada(sh) && sh >= 37.5 ? Color.RED : Color.BLACK));
        }
    }

    // ---------- Urine ----------
    private static void bagianUrine(Graphics2D g, Data d) {
        double y = Y_UR, h = H_UR, rh = h / 3;
        grid(g, y, h, 3);
        teksKanan(g, "Protein", GX - 3, y + rh * 0.5, 6, false);
        teksKanan(g, "Aseton", GX - 3, y + rh * 1.5, 6, false);
        teksKanan(g, "Volume", GX - 3, y + rh * 2.5, 6, false);
        teksKiri(g, "Urine", 44, y + rh * 1.5, 6.2, false);
        garis(g, 68, y + rh * 0.5, 68, y + rh * 2.5, Color.BLACK, 0.5f);
        garis(g, 68, y + rh * 0.5, 72, y + rh * 0.5, Color.BLACK, 0.5f);
        garis(g, 68, y + rh * 2.5, 72, y + rh * 2.5, Color.BLACK, 0.5f);
        for (Obs o : d.obs) {
            int c = sel(o.jam);
            if (c < 0) continue;
            teksTengah(g, o.urineProt, GX + c * CW, y, CW, rh, 5, Color.BLACK);
            teksTengah(g, o.urineAseton, GX + c * CW, y + rh, CW, rh, 5, Color.BLACK);
            teksTengah(g, o.urineVol, GX + c * CW, y + rh * 2, CW, rh, 5, Color.BLACK);
        }
    }
}
