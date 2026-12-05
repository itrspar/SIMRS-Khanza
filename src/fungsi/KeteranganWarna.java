package fungsi;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

/**
 * [juli] Strip keterangan warna di bawah tabel berstatus (Registrasi, IGD, Kasir Ralan).
 * Warna diambil dari fungsi.WarnaKhanza sehingga selalu sama dengan renderer.
 *
 * Pemakaian (di konstruktor form, setelah initComponents()):
 *   KeteranganWarna.pasangDiBawah(Scroll, KeteranganWarna.untukIGD());
 */
public class KeteranganWarna extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Font HURUF = new Font("Tahoma", Font.PLAIN, 11);

    private static final int POLOS = 0, TEBAL = 1, KEDIP = 2, PILIH = 3;

    public KeteranganWarna() {
        super(new FlowLayout(FlowLayout.LEFT, 10, 3));
        setBackground(new Color(0xF7F9FA));
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xDDE3E8)));
        JLabel judul = new JLabel("Keterangan warna :");
        judul.setFont(HURUF.deriveFont(Font.BOLD));
        judul.setForeground(WarnaKhanza.TEKS);
        add(judul);
    }

    /** Tinggi menyesuaikan lebar: item turun ke baris berikutnya bila layar sempit. */
    @Override
    public java.awt.Dimension getPreferredSize() {
        int lebar = getParent() != null ? getParent().getWidth() : 0;
        if (lebar <= 0) return super.getPreferredSize();
        FlowLayout fl = (FlowLayout) getLayout();
        java.awt.Insets in = getInsets();
        int maks = lebar - in.left - in.right - fl.getHgap() * 2;
        int x = 0, tinggiBaris = 0, total = in.top + in.bottom + fl.getVgap();
        for (Component k : getComponents()) {
            java.awt.Dimension d = k.getPreferredSize();
            if (x > 0 && x + d.width > maks) {
                total += tinggiBaris + fl.getVgap();
                x = 0; tinggiBaris = 0;
            }
            x += d.width + fl.getHgap();
            tinggiBaris = Math.max(tinggiBaris, d.height);
        }
        total += tinggiBaris + fl.getVgap();
        return new java.awt.Dimension(lebar, total);
    }

    private KeteranganWarna item(String teks, Color warna, int gaya) {
        JLabel l = new JLabel(teks, new Kotak(warna, gaya), JLabel.LEFT);
        l.setFont(gaya == TEBAL ? HURUF.deriveFont(Font.BOLD) : HURUF);
        l.setForeground(WarnaKhanza.TEKS);
        l.setIconTextGap(4);
        add(l);
        return this;
    }

    private KeteranganWarna statusLayanan() {
        return item("Belum", Color.WHITE, POLOS)
              .item("Berkas Diterima", WarnaKhanza.BERKAS_DITERIMA, POLOS)
              .item("Sudah", WarnaKhanza.SUDAH, POLOS)
              .item("Batal", WarnaKhanza.BATAL, POLOS)
              .item("Dirawat", WarnaKhanza.DIRAWAT, POLOS)
              .item("Dirujuk / Pulang Paksa", WarnaKhanza.DIRUJUK_PULANG_PAKSA, POLOS)
              .item("Meninggal", WarnaKhanza.MENINGGAL, TEBAL)
              .item("Sudah Bayar", WarnaKhanza.SUDAH_BAYAR, POLOS);
    }

    public static KeteranganWarna untukIGD() {
        return new KeteranganWarna().statusLayanan()
              .item("BPJS belum terbit SEP (No.Reg dan Jenis Bayar)", WarnaKhanza.BELUM_SEP_IGD, POLOS)
              .item("BPJS SEP sudah terbit", WarnaKhanza.SUDAH_SEP_IGD, POLOS)
              .item("Baris dipilih", WarnaKhanza.PILIH, PILIH);
    }

    public static KeteranganWarna untukKasirRalan() {
        return new KeteranganWarna().statusLayanan()
              .item("Online belum dilayani", WarnaKhanza.ONLINE_BELUM, POLOS)
              .item("MJKN belum check-in (berkedip)", WarnaKhanza.KEDIP_NYALA, KEDIP)
              .item("BPJS belum terbit SEP (Jenis Bayar, No.Reg)", WarnaKhanza.BELUM_SEP, POLOS)
              .item("BPJS SEP sudah terbit", WarnaKhanza.SUDAH_SEP, POLOS)
              .item("Baris dipilih", WarnaKhanza.PILIH, PILIH);
    }

    public static KeteranganWarna untukRegistrasi() {
        return new KeteranganWarna()
              .item("Onsite", Color.WHITE, POLOS)
              .item("MJKN sudah check-in", WarnaKhanza.MJKN, POLOS)
              .item("MJKN belum check-in (berkedip)", WarnaKhanza.KEDIP_NYALA, KEDIP)
              .item("Pasien baru MJKN, data perlu dilengkapi (kolom RM dan pasien)", WarnaKhanza.BELUM_LENGKAP, POLOS)
              .item("BPJS belum terbit SEP", WarnaKhanza.BELUM_SEP, POLOS)
              .item("BPJS SEP sudah terbit", WarnaKhanza.SUDAH_SEP, POLOS)
              .item("Baris dipilih", WarnaKhanza.PILIH, PILIH);
    }

    /**
     * Membungkus scroll tabel dengan panel dan memasang strip di bawahnya, tanpa mengubah .form.
     * Mendukung scroll yang berada di tab (JTabbedPane) atau di BorderLayout.
     */
    public static void pasangDiBawah(JScrollPane scroll, KeteranganWarna ket) {
        Container induk = scroll.getParent();
        if (induk == null) return;
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        if (induk instanceof JTabbedPane) {
            JTabbedPane tab = (JTabbedPane) induk;
            int i = tab.indexOfComponent(scroll);
            if (i < 0) return;
            // tukar isi tab DULU (judul tab tetap), baru pindahkan scroll ke pembungkus;
            // kalau dibalik, add() mencabut scroll dari tab sehingga tab-nya ikut hilang
            tab.setComponentAt(i, bungkus);
            bungkus.add(scroll, BorderLayout.CENTER);
            bungkus.add(ket, BorderLayout.SOUTH);
        } else {
            LayoutManager lm = induk.getLayout();
            if (!(lm instanceof BorderLayout)) return;
            Object posisi = ((BorderLayout) lm).getConstraints(scroll);
            induk.remove(scroll);
            bungkus.add(scroll, BorderLayout.CENTER);
            bungkus.add(ket, BorderLayout.SOUTH);
            induk.add(bungkus, posisi);
        }
        // Java 21+/25: JTabbedPane.setComponentAt() membiarkan komponen lama (scroll) dalam
        // keadaan setVisible(false) -> tabel tidak tampil walau data terbaca. Pastikan tampil.
        scroll.setVisible(true);
        bungkus.setVisible(true);
        induk.revalidate();
    }

    /** Kotak contoh warna. */
    private static final class Kotak implements Icon {
        private final Color warna;
        private final int gaya;
        Kotak(Color warna, int gaya) { this.warna = warna; this.gaya = gaya; }
        @Override public int getIconWidth() { return 22; }
        @Override public int getIconHeight() { return 13; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getIconWidth(), h = getIconHeight();
            if (gaya == KEDIP) {
                g2.setColor(warna);                  g2.fillRect(x, y, w / 2, h);
                g2.setColor(WarnaKhanza.KEDIP_PADAM); g2.fillRect(x + w / 2, y, w - w / 2, h);
            } else if (gaya == PILIH) {
                g2.setColor(Color.WHITE); g2.fillRect(x, y, w, h);
                g2.setColor(warna); g2.setStroke(new BasicStroke(2f));
                g2.drawLine(x, y + 1, x + w, y + 1); g2.drawLine(x, y + h - 1, x + w, y + h - 1);
            } else {
                g2.setColor(warna); g2.fillRect(x, y, w, h);
            }
            g2.setColor(new Color(0xB8C2CA)); g2.setStroke(new BasicStroke(1f));
            g2.drawRect(x, y, w - 1, h - 1);
            g2.dispose();
        }
    }
}
