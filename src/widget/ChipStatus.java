package widget;

import fungsi.WarnaKhanza;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * [juli] Label status pasien bergaya "chip" (kotak membulat berwarna) untuk info SEP BPJS dan peringatan.
 * Dipasang ke JLabel yang sudah ada (sebagai Icon), jadi .form tidak perlu diubah.
 * Chip yang tidak muat di lebar label disembunyikan dari kanan; teks lengkap ada di tooltip.
 */
public final class ChipStatus implements Icon {

    private static final int TINGGI = 19, ARC = 10, PAD = 8, JARAK = 5, IKON = 12;
    private static final Font HURUF = new Font("Tahoma", Font.BOLD, 11);
    private static final Pattern POLA_SEP =
            Pattern.compile("^(\\S+) \\(([^)]+)\\)(?: Poli: (\\S+))?(?: (?:HaK )?Kelas: (\\S+))?.*$");

    private enum Tanda { TIDAK, CENTANG, SERU }

    private static final class Chip {
        final String teks; final Color latar, tulisan; final Tanda tanda;
        Chip(String teks, Color latar, Color tulisan, Tanda tanda) {
            this.teks = teks; this.latar = latar; this.tulisan = tulisan; this.tanda = tanda;
        }
    }

    private final List<Chip> chips = new ArrayList<>();

    private ChipStatus() {}

    /**
     * Tampilkan status pasien di label.
     * @param teksSep    hasil CacheSEP.getCache() bila SEP ditemukan, atau null/kosong bila tidak ada
     * @param bpjsTanpaSep true bila pasien BPJS tapi SEP belum ada (chip peringatan merah)
     * @param statusTB   hasil CacheLabelTB.getCache(), kosong bila tidak ada
     */
    public static void tampilkan(JLabel label, String teksSep, boolean bpjsTanpaSep, String statusTB) {
        ChipStatus ikon = new ChipStatus();
        StringBuilder tip = new StringBuilder();

        if (teksSep != null && !teksSep.isEmpty()) {
            Matcher m = POLA_SEP.matcher(teksSep.trim());
            if (m.matches()) {
                String jenis = m.group(2);
                ikon.chips.add(new Chip(m.group(1),WarnaKhanza.SUDAH_SEP, WarnaKhanza.TEKS_SUDAH_SEP, Tanda.CENTANG));
                ikon.chips.add(new Chip(jenis, warnaJenis(jenis), Color.WHITE, Tanda.TIDAK));
                if (m.group(3) != null) ikon.chips.add(new Chip("Poli " + m.group(3), TemaKhanza.BIRU_MUDA, TemaKhanza.TEKS, Tanda.TIDAK));
                if (m.group(4) != null) ikon.chips.add(new Chip("Kelas " + m.group(4), TemaKhanza.BIRU_MUDA, TemaKhanza.TEKS, Tanda.TIDAK));
            } else {
                ikon.chips.add(new Chip(teksSep.trim(), WarnaKhanza.SUDAH_SEP, WarnaKhanza.TEKS_SUDAH_SEP, Tanda.CENTANG));
            }
            tip.append("SEP: ").append(teksSep.trim());
        } else if (bpjsTanpaSep) {
            ikon.chips.add(new Chip("BELUM ADA SEP – KONFIRMASI KE PETUGAS SEP", WarnaKhanza.SUDAH, Color.WHITE, Tanda.SERU));
            tip.append("Pasien BPJS belum memiliki SEP. Silakan konfirmasi ke petugas SEP.");
        }

        if (statusTB != null && !statusTB.isEmpty()) {
            ikon.chips.add(new Chip("PASIEN TB", WarnaKhanza.BELUM_LENGKAP, WarnaKhanza.TEKS_BELUM_LENGKAP, Tanda.SERU));
            if (tip.length() > 0) tip.append(" | ");
            tip.append(statusTB);
        }

        label.setText("");
        label.setHorizontalAlignment(SwingConstants.LEFT);
        label.setIcon(ikon.chips.isEmpty() ? null : ikon);
        label.setToolTipText(tip.length() > 0 ? tip.toString() : null);
        label.revalidate();
        label.repaint();
    }

    /** Kosongkan label (pengganti setText("")). */
    public static void kosongkan(JLabel label) {
        label.setText("");
        label.setIcon(null);
        label.setToolTipText(null);
    }

    private static Color warnaJenis(String jenis) {
        if (jenis.equalsIgnoreCase("RI")) return TemaKhanza.BIRU_TUA;
        if (jenis.toUpperCase().contains("KONTROL")) return WarnaKhanza.TEKS_SUDAH_SEP_IGD; // teal tua
        return TemaKhanza.AKSEN;
    }

    // ---------- Icon ----------

    private static FontMetrics fm() {
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).getGraphics().getFontMetrics(HURUF);
    }

    private static int lebarChip(Chip c, FontMetrics f) {
        return PAD * 2 + f.stringWidth(c.teks) + (c.tanda == Tanda.TIDAK ? 0 : IKON + 4);
    }

    @Override
    public int getIconWidth() {
        FontMetrics f = fm();
        int w = 0;
        for (Chip c : chips) w += (w == 0 ? 0 : JARAK) + lebarChip(c, f);
        return w;
    }

    @Override
    public int getIconHeight() {
        return TINGGI;
    }

    @Override
    public void paintIcon(Component komponen, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(HURUF);
            FontMetrics f = g.getFontMetrics();
            int batas = komponen != null && komponen.getWidth() > 0 ? komponen.getWidth() : Integer.MAX_VALUE;
            int cx = x;
            for (int i = 0; i < chips.size(); i++) {
                Chip c = chips.get(i);
                int w = lebarChip(c, f);
                if (i > 0 && cx + w > batas) break; // chip berikut tak muat: lihat tooltip
                g.setColor(c.latar);
                g.fillRoundRect(cx, y, w, TINGGI, ARC, ARC);
                int tx = cx + PAD;
                if (c.tanda != Tanda.TIDAK) {
                    gambarTanda(g, c, tx, y + (TINGGI - IKON) / 2);
                    tx += IKON + 4;
                }
                g.setColor(c.tulisan);
                g.drawString(c.teks, tx, y + (TINGGI - f.getHeight()) / 2 + f.getAscent());
                cx += w + JARAK;
            }
        } finally {
            g.dispose();
        }
    }

    private static void gambarTanda(Graphics2D g, Chip c, int x, int y) {
        g.setColor(c.tulisan);
        g.fillOval(x, y, IKON, IKON);
        g.setColor(c.latar);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (c.tanda == Tanda.CENTANG) {
            g.drawLine(x + 3, y + 6, x + 5, y + 8);
            g.drawLine(x + 5, y + 8, x + 9, y + 4);
        } else {
            g.drawLine(x + 6, y + 3, x + 6, y + 7);
            g.fillOval(x + 5, y + 8, 2, 2);
        }
    }
}
