package khanzaanjunganmandiri;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Papan angka layar sentuh: kolom tampilan, baris pesan, dan tombol 0-9, HAPUS, LANJUT.
 */
public class PapanAngka extends JPanel {

    private final StringBuilder isi = new StringBuilder();
    private final int maks;
    private final String petunjuk;
    private final Layar layar = new Layar();
    private final JLabel pesan = new JLabel(" ", SwingConstants.CENTER);

    public PapanAngka(String petunjuk, int maks, Consumer<String> lanjut) {
        super(new BorderLayout(0, Tema.px(10)));
        this.maks = maks;
        this.petunjuk = petunjuk;
        setOpaque(false);

        JPanel atas = new JPanel(new BorderLayout(0, Tema.px(6)));
        atas.setOpaque(false);
        layar.setPreferredSize(new Dimension(10, Tema.px(84)));
        atas.add(layar, BorderLayout.CENTER);
        pesan.setFont(Tema.font(Font.BOLD, 19));
        pesan.setForeground(Tema.MERAH);
        pesan.setPreferredSize(new Dimension(10, Tema.px(30)));
        atas.add(pesan, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        JPanel tombol = new JPanel(new GridLayout(4, 3, Tema.px(10), Tema.px(10)));
        tombol.setOpaque(false);
        for (String k : new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "HAPUS", "0", "LANJUT"}) {
            Tema.Gaya gaya = k.equals("LANJUT") ? Tema.Gaya.UTAMA : (k.equals("HAPUS") ? Tema.Gaya.NETRAL : Tema.Gaya.PILIHAN);
            Tema.Tombol b = new Tema.Tombol(k, gaya, k.length() > 1 ? 21 : 32);
            b.addActionListener(e -> {
                tekan(k, lanjut);
            });
            tombol.add(b);
        }
        add(tombol, BorderLayout.CENTER);
        pasangKeyboard(lanjut);
    }

    /**
     * Keyboard fisik: angka 0-9 (juga tombol angka di numpad), Backspace/Delete = HAPUS, Enter = LANJUT,
     * Esc = kosongkan. Berlaku selama papan ini tampil di jendela yang aktif; papan yang tersembunyi di kartu lain
     * tidak ikut menerima ketikan.
     */
    private void pasangKeyboard(Consumer<String> lanjut) {
        javax.swing.InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap am = getActionMap();
        for (char c = '0'; c <= '9'; c++) {
            final String k = String.valueOf(c);
            im.put(javax.swing.KeyStroke.getKeyStroke(c), "angka" + k);
            am.put("angka" + k, aksi(() -> tekan(k, lanjut)));
        }
        im.put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_BACK_SPACE, 0), "hapus");
        im.put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0), "hapus");
        am.put("hapus", aksi(() -> tekan("HAPUS", lanjut)));
        im.put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ENTER, 0), "lanjut");
        am.put("lanjut", aksi(() -> tekan("LANJUT", lanjut)));
        im.put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), "kosong");
        am.put("kosong", aksi(this::kosongkan));
    }

    private static javax.swing.Action aksi(Runnable r) {
        return new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                r.run();
            }
        };
    }

    /** Ditaruh di tengah dengan lebar terbatas agar tombol tidak terlalu lebar. */
    public JPanel dipusatkan() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        setPreferredSize(new Dimension(Tema.px(560), Tema.px(520)));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.VERTICAL;
        c.weighty = 1;
        p.add(this, c);
        return p;
    }

    private void tekan(String k, Consumer<String> lanjut) {
        info("", false);
        switch (k) {
            case "HAPUS":
                if (isi.length() > 0) {
                    isi.deleteCharAt(isi.length() - 1);
                }
                break;
            case "LANJUT":
                lanjut.accept(isi.toString());
                return;
            default:
                if (isi.length() < maks) {
                    isi.append(k);
                }
        }
        layar.repaint();
    }

    public String teks() {
        return isi.toString();
    }

    public void kosongkan() {
        isi.setLength(0);
        info("", false);
        layar.repaint();
    }

    /** @param galat true = merah, false = abu-abu (mis. "Mohon tunggu...") */
    public void info(String teks, boolean galat) {
        pesan.setForeground(galat ? Tema.MERAH : Tema.REDUP);
        pesan.setText(teks == null || teks.isEmpty() ? " " : teks);
    }

    private class Layar extends JPanel {
        Layar() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.aa(g2);
            int w = getWidth(), h = getHeight(), r = Tema.px(22);
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, r, r));
            g2.setColor(Tema.UTAMA);
            g2.setStroke(new BasicStroke(Tema.px(2.5f)));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, r, r));
            boolean kosong = isi.length() == 0;
            g2.setFont(Tema.font(kosong ? Font.PLAIN : Font.BOLD, kosong ? 22 : 44));
            g2.setColor(kosong ? new Color(0x9AABBC) : Tema.UTAMA_GELAP);
            String t = kosong ? petunjuk : isi.toString();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(t, (w - fm.stringWidth(t)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
