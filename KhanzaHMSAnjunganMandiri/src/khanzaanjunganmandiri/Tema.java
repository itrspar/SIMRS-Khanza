package khanzaanjunganmandiri;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Tema tampilan kiosk: warna, huruf, dan komponen yang digambar sendiri
 * (tombol bulat, kartu menu, banner info, ikon) supaya semua layar seragam.
 * Ukuran mengikuti tinggi layar (dasar 768 piksel) agar pas di monitor 15 inci.
 */
public final class Tema {

    public static final Color LATAR_ATAS = new Color(0xE8F1FA);
    public static final Color LATAR_BAWAH = new Color(0xF8FBFF);
    public static final Color UTAMA = new Color(0x1E6FB8);
    public static final Color UTAMA_GELAP = new Color(0x134F86);
    public static final Color UTAMA_TERANG = new Color(0xE3F0FB);
    public static final Color HIJAU = new Color(0x1E9E6A);
    public static final Color MERAH = new Color(0xC9302C);
    public static final Color TEKS = new Color(0x16283A);
    public static final Color REDUP = new Color(0x62768A);
    public static final Color GARIS = new Color(0xCFDCE9);
    public static final Color AMBER = new Color(0xE0802B);
    public static final Color INFO_LATAR = new Color(0xFFF4D6);
    public static final Color INFO_TEPI = new Color(0xF0C36D);
    public static final Color INFO_TEKS = new Color(0x6B4700);

    /** Skala ukuran terhadap layar 768 piksel (tidak kurang dari 0,8). */
    public static final float SKALA = Math.max(0.8f, Toolkit.getDefaultToolkit().getScreenSize().height / 768f);
    private static final String HURUF = pilihHuruf();

    private Tema() {}

    private static String pilihHuruf() {
        List<String> ada = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : new String[]{"Segoe UI", "Calibri", "Tahoma"}) {
            if (ada.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int gaya, int ukuran) {
        return new Font(HURUF, gaya, px(ukuran));
    }

    public static int px(int nilai) {
        return Math.round(nilai * SKALA);
    }

    public static float px(float nilai) {
        return nilai * SKALA;
    }

    static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private static Color campur(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    // ---- latar bergradasi ----

    public static class Latar extends JPanel {
        public Latar(LayoutManager lm) {
            super(lm);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, LATAR_ATAS, 0, getHeight(), LATAR_BAWAH));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // ---- pita judul ----

    public static class Pita extends JPanel {
        public Pita(String judul, String sub) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(px(18), px(36), px(18), px(36)));
            JLabel j = new JLabel(judul);
            j.setFont(font(Font.BOLD, 34));
            j.setForeground(Color.WHITE);
            add(j, BorderLayout.CENTER);
            if (sub != null && !sub.isEmpty()) {
                JLabel s = new JLabel(sub);
                s.setFont(font(Font.PLAIN, 18));
                s.setForeground(new Color(0xD6E8F8));
                add(s, BorderLayout.SOUTH);
            }
            String rs = Identitas.nama();
            if (!rs.isEmpty()) {
                JLabel r = new JLabel(rs, SwingConstants.RIGHT);
                r.setFont(font(Font.BOLD, 20));
                r.setForeground(new Color(0xD6E8F8));
                add(r, BorderLayout.EAST);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, UTAMA_GELAP, getWidth(), 0, UTAMA));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // ---- tombol bulat ----

    public enum Gaya { UTAMA, NETRAL, HIJAU, BAHAYA, PILIHAN }

    public static class Tombol extends JButton {
        private final Gaya gaya;

        public Tombol(String teks, Gaya gaya, int ukuranHuruf) {
            super(teks);
            this.gaya = gaya;
            setFont(font(Font.BOLD, ukuranHuruf));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(gaya == Gaya.PILIHAN ? TEKS : Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(px(10), px(26), px(10), px(26)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight(), r = Math.min(h, px(30));
            Color dasar;
            switch (gaya) {
                case NETRAL:
                    dasar = new Color(0x6B7F93);
                    break;
                case HIJAU:
                    dasar = HIJAU;
                    break;
                case BAHAYA:
                    dasar = MERAH;
                    break;
                case PILIHAN:
                    dasar = Color.WHITE;
                    break;
                default:
                    dasar = UTAMA;
            }
            boolean tekan = getModel().isPressed();
            boolean sorot = getModel().isRollover();
            Color isi = dasar;
            if (gaya == Gaya.PILIHAN) {
                isi = tekan ? new Color(0xCFE4F7) : (sorot ? UTAMA_TERANG : Color.WHITE);
            } else if (tekan) {
                isi = campur(dasar, Color.BLACK, 0.18f);
            } else if (sorot) {
                isi = campur(dasar, Color.WHITE, 0.10f);
            }
            if (gaya != Gaya.PILIHAN) { // bayangan lembut
                g2.setColor(new Color(0, 0, 0, 28));
                g2.fill(new RoundRectangle2D.Float(1, px(3), w - 2, h - px(3), r, r));
            }
            g2.setColor(isi);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h - (gaya == Gaya.PILIHAN ? 0 : px(3)), r, r));
            if (gaya == Gaya.PILIHAN) {
                g2.setColor(sorot ? UTAMA : GARIS);
                g2.setStroke(new BasicStroke(px(2)));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, r, r));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---- ikon ----

    public enum Ikon { TIKET, PASIEN, PONSEL, CENTANG, SILANG, INFO }

    static void gambarIkon(Graphics2D g, Ikon ikon, double cx, double cy, double r, Color warna) {
        g.setColor(warna);
        g.setStroke(new BasicStroke((float) (r * 0.14), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (ikon) {
            case TIKET:
                g.fill(new RoundRectangle2D.Double(cx - r * 0.85, cy - r * 0.55, r * 1.7, r * 1.1, r * 0.25, r * 0.25));
                break;
            case PASIEN:
                g.fill(new Ellipse2D.Double(cx - r * 0.36, cy - r * 0.85, r * 0.72, r * 0.72));
                g.fill(new java.awt.geom.Arc2D.Double(cx - r * 0.8, cy + r * 0.02, r * 1.6, r * 1.5, 0, 180, java.awt.geom.Arc2D.PIE));
                break;
            case PONSEL:
                g.fill(new RoundRectangle2D.Double(cx - r * 0.5, cy - r * 0.9, r, r * 1.8, r * 0.28, r * 0.28));
                break;
            case CENTANG: {
                g.setColor(warna);
                Path2D c = new Path2D.Double();
                c.moveTo(cx - r * 0.5, cy + r * 0.02);
                c.lineTo(cx - r * 0.12, cy + r * 0.42);
                c.lineTo(cx + r * 0.55, cy - r * 0.38);
                g.setStroke(new BasicStroke((float) (r * 0.22), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(c);
                break;
            }
            case SILANG:
                g.setStroke(new BasicStroke((float) (r * 0.22), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.38, cy - r * 0.38, cx + r * 0.38, cy + r * 0.38));
                g.draw(new java.awt.geom.Line2D.Double(cx + r * 0.38, cy - r * 0.38, cx - r * 0.38, cy + r * 0.38));
                break;
            default: // INFO: titik dan batang
                g.fill(new Ellipse2D.Double(cx - r * 0.12, cy - r * 0.62, r * 0.24, r * 0.24));
                g.fill(new RoundRectangle2D.Double(cx - r * 0.12, cy - r * 0.22, r * 0.24, r * 0.8, r * 0.1, r * 0.1));
        }
    }

    /** Lingkaran berisi ikon status (centang hijau atau silang merah) untuk layar hasil. */
    public static class IkonStatus extends JComponent {
        private Ikon ikon = Ikon.CENTANG;
        private Color warna = HIJAU;

        public IkonStatus() {
            setPreferredSize(new Dimension(px(120), px(120)));
        }

        public void set(boolean baik) {
            ikon = baik ? Ikon.CENTANG : Ikon.SILANG;
            warna = baik ? HIJAU : MERAH;
            repaint();
        }

        /** Ikon informasi oranye, untuk arahan netral seperti "silakan menuju loket". */
        public void setInfo() {
            ikon = Ikon.INFO;
            warna = AMBER;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            double d = Math.min(getWidth(), getHeight()) - 4;
            double cx = getWidth() / 2.0, cy = getHeight() / 2.0;
            g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 36));
            g2.fill(new Ellipse2D.Double(cx - d / 2, cy - d / 2, d, d));
            g2.setColor(warna);
            g2.fill(new Ellipse2D.Double(cx - d * 0.36, cy - d * 0.36, d * 0.72, d * 0.72));
            gambarIkon(g2, ikon, cx, cy, d * 0.3, Color.WHITE);
            g2.dispose();
        }
    }

    // ---- kartu menu utama ----

    public static class KartuMenu extends JButton {
        private final String judul, ket;
        private final Ikon ikon;
        private final Color warna;

        public KartuMenu(String judul, String ket, Ikon ikon, Color warna) {
            this.judul = judul;
            this.ket = ket;
            this.ikon = ikon;
            this.warna = warna;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight(), r = px(28), s = px(10);
            boolean tekan = getModel().isPressed(), sorot = getModel().isRollover();
            // bayangan berlapis
            for (int i = 0; i < 5; i++) {
                g2.setColor(new Color(20, 60, 110, 10 + i * 3));
                g2.fill(new RoundRectangle2D.Float(s - i * 2, s - i * 2 + px(4), w - 2 * s + i * 4, h - 2 * s + i * 4, r + i * 2, r + i * 2));
            }
            float y0 = tekan ? px(3) : 0;
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(s, s + y0, w - 2 * s, h - 2 * s, r, r));
            g2.setColor(sorot || tekan ? warna : GARIS);
            g2.setStroke(new BasicStroke(sorot || tekan ? px(3) : px(1.5f)));
            g2.draw(new RoundRectangle2D.Float(s, s + y0, w - 2 * s, h - 2 * s, r, r));

            // lingkaran ikon
            double d = Math.min(w * 0.42, h * 0.34);
            double cx = w / 2.0, cy = h * 0.34 + y0;
            g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 30));
            g2.fill(new Ellipse2D.Double(cx - d / 2 - px(10), cy - d / 2 - px(10), d + px(20), d + px(20)));
            g2.setPaint(new GradientPaint((float) (cx - d / 2), (float) (cy - d / 2), campur(warna, Color.WHITE, 0.18f),
                    (float) (cx + d / 2), (float) (cy + d / 2), warna));
            g2.fill(new Ellipse2D.Double(cx - d / 2, cy - d / 2, d, d));
            if (ikon == Ikon.TIKET) {
                gambarTiket(g2, cx, cy, d * 0.3);
            } else if (ikon == Ikon.PONSEL) {
                gambarPonsel(g2, cx, cy, d * 0.3);
            } else {
                gambarIkon(g2, ikon, cx, cy - d * 0.04, d * 0.3, Color.WHITE);
            }

            // teks
            g2.setColor(TEKS);
            g2.setFont(font(Font.BOLD, 26));
            FontMetrics fm = g2.getFontMetrics();
            int ty = (int) (h * 0.62 + y0);
            for (String baris : bungkus(judul, fm, w - 2 * s - px(30))) {
                g2.drawString(baris, (w - fm.stringWidth(baris)) / 2, ty);
                ty += fm.getHeight();
            }
            g2.setColor(REDUP);
            g2.setFont(font(Font.PLAIN, 17));
            fm = g2.getFontMetrics();
            ty += px(6);
            for (String baris : bungkus(ket, fm, w - 2 * s - px(40))) {
                g2.drawString(baris, (w - fm.stringWidth(baris)) / 2, ty);
                ty += fm.getHeight();
            }
            g2.dispose();
        }

        private void gambarTiket(Graphics2D g, double cx, double cy, double r) {
            double w = r * 2.1, h = r * 1.4;
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(cx - w / 2, cy - h / 2, w, h, r * 0.3, r * 0.3));
            g.setColor(warna);
            g.fill(new Ellipse2D.Double(cx - w / 2 - r * 0.17, cy - r * 0.17, r * 0.34, r * 0.34));
            g.fill(new Ellipse2D.Double(cx + w / 2 - r * 0.17, cy - r * 0.17, r * 0.34, r * 0.34));
            g.setStroke(new BasicStroke((float) (r * 0.1), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[]{(float) (r * 0.18), (float) (r * 0.18)}, 0));
            g.draw(new java.awt.geom.Line2D.Double(cx + w * 0.18, cy - h * 0.38, cx + w * 0.18, cy + h * 0.38));
            g.setStroke(new BasicStroke((float) (r * 0.16), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new java.awt.geom.Line2D.Double(cx - w * 0.34, cy - h * 0.12, cx + w * 0.02, cy - h * 0.12));
            g.draw(new java.awt.geom.Line2D.Double(cx - w * 0.34, cy + h * 0.14, cx - w * 0.08, cy + h * 0.14));
        }

        private void gambarPonsel(Graphics2D g, double cx, double cy, double r) {
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(cx - r * 0.78, cy - r * 1.3, r * 1.56, r * 2.6, r * 0.4, r * 0.4));
            g.setColor(warna);
            g.fill(new RoundRectangle2D.Double(cx - r * 0.6, cy - r * 1.05, r * 1.2, r * 1.9, r * 0.2, r * 0.2));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(cx - r * 0.12, cy + r * 0.96, r * 0.24, r * 0.24));
            Path2D c = new Path2D.Double();
            c.moveTo(cx - r * 0.34, cy - r * 0.08);
            c.lineTo(cx - r * 0.06, cy + r * 0.22);
            c.lineTo(cx + r * 0.38, cy - r * 0.34);
            g.setStroke(new BasicStroke((float) (r * 0.2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(c);
        }
    }

    static List<String> bungkus(String teks, FontMetrics fm, int lebar) {
        List<String> hasil = new ArrayList<>();
        StringBuilder baris = new StringBuilder();
        for (String kata : teks.split(" ")) {
            String coba = baris.length() == 0 ? kata : baris + " " + kata;
            if (fm.stringWidth(coba) > lebar && baris.length() > 0) {
                hasil.add(baris.toString());
                baris = new StringBuilder(kata);
            } else {
                baris = new StringBuilder(coba);
            }
        }
        if (baris.length() > 0) {
            hasil.add(baris.toString());
        }
        return hasil;
    }

    // ---- banner informasi (kuning) ----

    public static class Banner extends JPanel {
        private final JLabel isi = new JLabel();

        public Banner(String htmlTeks) {
            super(new BorderLayout(px(14), 0));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(px(14), px(70), px(14), px(22)));
            isi.setFont(font(Font.PLAIN, 19));
            isi.setForeground(INFO_TEKS);
            isi.setText("<html>" + htmlTeks + "</html>");
            add(isi, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight(), r = px(20);
            g2.setColor(INFO_LATAR);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, r, r));
            g2.setColor(INFO_TEPI);
            g2.setStroke(new BasicStroke(px(2)));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, r, r));
            double d = Math.min(h - px(20), px(40));
            double cx = px(36), cy = h / 2.0;
            g2.setColor(INFO_TEPI);
            g2.fill(new Ellipse2D.Double(cx - d / 2, cy - d / 2, d, d));
            gambarIkon(g2, Ikon.INFO, cx, cy, d * 0.42, Color.WHITE);
            g2.dispose();
        }
    }

    // ---- kartu putih membulat (isi verifikasi data) ----

    public static class Kartu extends JPanel {
        public Kartu(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(px(22), px(34), px(22), px(34)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight(), r = px(24);
            for (int i = 0; i < 4; i++) {
                g2.setColor(new Color(20, 60, 110, 10 + i * 3));
                g2.fill(new RoundRectangle2D.Float(i, i + px(3), w - 2 * i, h - 2 * i - px(3), r + i * 2, r + i * 2));
            }
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(4, 2, w - 8, h - px(8), r, r));
            g2.setColor(GARIS);
            g2.setStroke(new BasicStroke(px(1.5f)));
            g2.draw(new RoundRectangle2D.Float(4, 2, w - 8, h - px(8), r, r));
            g2.dispose();
        }
    }

    // ---- pil pesan di bagian bawah ----

    public static class Pil extends JLabel {
        public Pil() {
            super(" ", SwingConstants.CENTER);
            setFont(font(Font.BOLD, 21));
            setForeground(Color.WHITE);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(px(12), px(30), px(12), px(30)));
        }

        public void pesan(String teks) {
            setText(teks == null || teks.trim().isEmpty() ? " " : teks);
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (getText().trim().isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(UTAMA_GELAP);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
