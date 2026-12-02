/*
  Dilarang keras menggandakan/mengcopy/menyebarkan/membajak/mendecompile
  Software ini dalam bentuk apapun tanpa seijin pembuat software
  (Khanza.Soft Media). Bagi yang sengaja membajak softaware ini ta
  npa ijin, kami sumpahi sial 1000 turunan, miskin sampai 500 turu
  nan. Selalu mendapat kecelakaan sampai 400 turunan. Anak pertama
  nya cacat tidak punya kaki sampai 300 turunan. Susah cari jodoh
  sampai umur 50 tahun sampai 200 turunan. Ya Alloh maafkan kami
  karena telah berdoa buruk, semua ini kami lakukan karena kami ti
  dak pernah rela karya kami dibajak tanpa ijin.
 */

package fungsi;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.CubicCurve2D;
import java.awt.image.BufferedImage;
import java.security.SecureRandom;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTextField;

/**
 * CAPTCHA gambar (Security Assessment Faskes butir 1.3).
 * [juli] 26 Nov 2026: soal diganti dari 5 huruf acak menjadi hitungan dasar
 * (penjumlahan / pengurangan, hasil tidak pernah negatif) agar mudah bagi user.
 * Soal tetap digambar dengan rotasi, noise, garis, dan gelombang agar sulit dibaca
 * OCR. Jawaban hanya berlaku sekali (setiap pengecekan, benar atau salah,
 * menghanguskan soal) dan kedaluwarsa setelah BERLAKU_MS.
 */
public class CaptchaHelper {
    private static final int ANGKA_MIN = 1, ANGKA_MAKS = 10;
    private static final long BERLAKU_MS = 120000L;
    private static final SecureRandom rand = new SecureRandom();
    private static final String[] FONT = {Font.SERIF, Font.SANS_SERIF, Font.MONOSPACED};

    private static String captchaAnswer;
    private static long dibuatPada;

    /**
     * Dipertahankan agar kode lama tetap terkompilasi; CAPTCHA gambar tidak memakai batas angka.
     */
    public static void setBatas(int bawah, int atas) {
    }

    /**
     * Buat soal baru dan tampilkan sebagai gambar pada label.
     * @param labelCaptcha label untuk menampilkan gambar captcha
     */
    public static void generateCaptcha(JLabel labelCaptcha) {
        int a = ANGKA_MIN + rand.nextInt(ANGKA_MAKS - ANGKA_MIN + 1);
        int b = ANGKA_MIN + rand.nextInt(ANGKA_MAKS - ANGKA_MIN + 1);
        String soal;
        if (rand.nextBoolean()) {
            soal = a + "+" + b + "=?";
            captchaAnswer = String.valueOf(a + b);
        } else {
            if (a < b) { int t = a; a = b; b = t; } // hasil tidak negatif
            soal = a + "-" + b + "=?";
            captchaAnswer = String.valueOf(a - b);
        }
        dibuatPada = System.currentTimeMillis();

        int w = labelCaptcha.getWidth() > 0 ? labelCaptcha.getWidth() : 258;
        int h = labelCaptcha.getHeight() > 0 ? labelCaptcha.getHeight() : 50;
        labelCaptcha.setText("");
        labelCaptcha.setIcon(new ImageIcon(gambar(soal, w, h)));
    }

    private static Color warna(int min, int maks) {
        return new Color(min + rand.nextInt(maks - min), min + rand.nextInt(maks - min), min + rand.nextInt(maks - min));
    }

    private static BufferedImage gambar(String teks, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, warna(215, 250), w, h, warna(215, 250)));
        g.fillRect(0, 0, w, h);

        // noise titik
        for (int i = 0; i < w * h / 90; i++) {
            g.setColor(warna(120, 230));
            g.fillRect(rand.nextInt(w), rand.nextInt(h), 2, 2);
        }
        // garis lengkung di belakang teks
        for (int i = 0; i < 2; i++) {
            garisLengkung(g, w, h, warna(170, 215));
        }

        // karakter: font, ukuran, rotasi, dan posisi vertikal acak
        int lebarSel = (w - 14) / teks.length();
        for (int i = 0; i < teks.length(); i++) {
            char c = teks.charAt(i);
            boolean simbol = !Character.isDigit(c); // + - = ? : tegak & tebal agar tidak salah baca
            // ukuran dibatasi lebar sel agar soal 7 karakter tetap muat di label sempit
            int ukuran = (int) Math.min(h * (0.68 + rand.nextDouble() * 0.14), lebarSel * 1.4);
            g.setFont(new Font(simbol ? Font.SANS_SERIF : FONT[rand.nextInt(FONT.length)], Font.BOLD, ukuran));
            g.setColor(warna(20, simbol ? 70 : 130));
            double sudut = simbol ? 0 : (rand.nextDouble() - 0.5) * 0.5;
            int lebarHuruf = g.getFontMetrics().charWidth(c);
            int x = 7 + i * lebarSel + Math.max(0, (lebarSel - lebarHuruf) / 2) + (simbol ? 0 : rand.nextInt(3) - 1);
            int y = (int) (h * 0.78) + (simbol ? 0 : rand.nextInt(Math.max(1, h / 8)) - h / 16);
            AffineTransform lama = g.getTransform();
            g.rotate(sudut, x + lebarHuruf / 2.0, h / 2.0);
            g.drawString(String.valueOf(c), x, y);
            g.setTransform(lama);
        }

        // garis lengkung di atas teks
        g.setStroke(new BasicStroke(1.0f));
        for (int i = 0; i < 2; i++) {
            garisLengkung(g, w, h, warna(90, 160));
        }
        g.dispose();

        return gelombang(img);
    }

    private static void garisLengkung(Graphics2D g, int w, int h, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(1.0f + rand.nextFloat() * 0.5f));
        g.draw(new CubicCurve2D.Double(0, rand.nextInt(h), w * 0.3, rand.nextInt(h),
                w * 0.7, rand.nextInt(h), w, rand.nextInt(h)));
    }

    // distorsi gelombang sinus horizontal dan vertikal
    private static BufferedImage gelombang(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        double fasaX = rand.nextDouble() * Math.PI * 2, fasaY = rand.nextDouble() * Math.PI * 2;
        double ampX = 1.5 + rand.nextDouble() * 1.5, ampY = 1 + rand.nextDouble() * 1.5;
        double periode = 18 + rand.nextDouble() * 14;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int sx = (int) (x + ampX * Math.sin(2 * Math.PI * y / periode + fasaX));
                int sy = (int) (y + ampY * Math.sin(2 * Math.PI * x / (periode * 1.7) + fasaY));
                sx = Math.max(0, Math.min(w - 1, sx));
                sy = Math.max(0, Math.min(h - 1, sy));
                out.setRGB(x, y, src.getRGB(sx, sy));
            }
        }
        return out;
    }

    /**
     * Cek jawaban. Soal langsung hangus setelah dicek, benar atau salah, sehingga
     * jawaban yang sama tidak bisa dipakai ulang.
     * @param textCaptcha inputan user
     * @return true jika captcha benar
     */
    public static boolean cekCaptcha(JTextField textCaptcha) {
        String jawaban = captchaAnswer;
        long umur = System.currentTimeMillis() - dibuatPada;
        captchaAnswer = null;
        if (jawaban == null || umur > BERLAKU_MS || textCaptcha.getText().trim().isEmpty()) {
            return false;
        }
        return jawaban.equals(textCaptcha.getText().trim());
    }

    /**
     * Reset field captcha
     * @param textCaptcha inputan user
     */
    public static void resetCaptchaInput(JTextField textCaptcha) {
        textCaptcha.setText("");
    }
}
