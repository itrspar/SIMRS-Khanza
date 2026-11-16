package widget;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/**
 * Tombol standar Khanza, gaya "tanpa kotak" (FlatLaf borderless):
 * normal hanya ikon + teks; saat disorot mouse / ditekan muncul isi biru muda tanpa garis.
 * Saat fokus keyboard (Tab/Enter) diberi isi biru sangat muda supaya tetap terlihat.
 * Warna diatur SEKALI di TemaKhanza (bukan per tombol) agar pembuatan form tetap ringan.
 * setCornerRadius/setRoundRect/setGlassColor dipertahankan agar form lama kompatibel.
 */
public class Button extends JButton {
    private static final long serialVersionUID = 3L;
    private static final int ARC = 12;   // diameter lengkung isi fokus (= Button.arc 6 x 2)

    public Button() {
        super();
        setIconTextGap(4);
        setFocusPainted(false);
        putClientProperty("JButton.buttonType", "borderless");
    }

    /** Isi lembut saat fokus keyboard (borderless tidak menggambar tanda fokus sendiri). */
    @Override
    protected void paintComponent(Graphics g) {
        if (isFocusOwner() && isEnabled() && !getModel().isRollover() && !getModel().isPressed()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TemaKhanza.TOMBOL_FOKUS);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            g2.dispose();
        }
        super.paintComponent(g);
    }

    /** Mengatur lengkung sudut tombol. */
    public void setCornerRadius(int radius) {
        putClientProperty("FlatLaf.style", "arc: " + radius);
    }

    /** Tidak digunakan. Disediakan agar kompatibel dengan pemanggilan lama. */
    public void setRoundRect(boolean round) {
    }

    /** Tidak digunakan. Disediakan agar kompatibel dengan pemanggilan lama. */
    public void setGlassColor(Color color) {
    }
}
