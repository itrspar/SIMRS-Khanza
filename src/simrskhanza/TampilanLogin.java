package simrskhanza;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * [juli] 13 Nov 2026 — tata letak dialog login versi FlatLaf 3 (kartu putih, kolom berikon, captcha sebaris,
 * pesan galat di dalam kartu, peringatan Caps Lock, footer versi).
 *
 * Kelas ini HANYA mengatur tampilan. Komponen & logika (captcha, LoginGuard, hak akses, tombol mata)
 * tetap milik frmUtama; komponen yang sama dipindah ke posisi baru di kartu.
 */
public final class TampilanLogin {
    static final Color TEKS = new Color(0x1B, 0x27, 0x33);
    static final Color TEKS_2 = new Color(0x6B, 0x76, 0x80);
    static final Color TEKS_3 = new Color(0xA7, 0xB0, 0xB8);
    static final Color GARIS = new Color(0xE3, 0xE8, 0xEC);
    static final Color BIRU = new Color(0x2E, 0x6F, 0xA0);
    static final Color MERAH_LATAR = new Color(0xFC, 0xEB, 0xEB);
    static final Color MERAH_GARIS = new Color(0xF7, 0xC1, 0xC1);
    static final Color MERAH_TEKS = new Color(0xA3, 0x2D, 0x2D);
    static final Color KUNING_TEKS = new Color(0x85, 0x4F, 0x0B);

    private static final int KIRI = 34, LEBAR = 292;

    private final JLabel pesan = new JLabel();
    private final JLabel capsLock = new JLabel();
    private final JPasswordField edAdmin, edPwd;
    private final JTextField txtCaptcha;

    public TampilanLogin(Container kartu, JLabel logo1, JLabel logo2, JLabel namaRs, JLabel subjudul,
                         JPasswordField edAdmin, JPasswordField edPwd, JToggleButton mata,
                         JLabel lblCaptcha, JButton gantiCaptcha, JTextField txtCaptcha,
                         JButton btnMasuk, JButton btnBatal, JLabel footer) {
        this.edAdmin = edAdmin;
        this.edPwd = edPwd;
        this.txtCaptcha = txtCaptcha;

        kartu.removeAll();
        kartu.setLayout(null);
        kartu.setBounds(0, 0, 360, 500);
        kartu.setPreferredSize(new java.awt.Dimension(360, 500));
        if (kartu instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) kartu).setBorder(BorderFactory.createLineBorder(GARIS));
        }

        JLabel aksen = new JLabel();
        aksen.setOpaque(true);
        aksen.setBackground(BIRU);
        tambah(kartu, aksen, 0, 0, 360, 4);

        tambah(kartu, logo1, 130, 20, 50, 60);
        tambah(kartu, logo2, 195, 20, 55, 60);

        namaRs.setHorizontalAlignment(SwingConstants.CENTER);
        namaRs.setFont(new Font("Segoe UI", Font.BOLD, 18));
        namaRs.setForeground(TEKS);
        tambah(kartu, namaRs, 0, 84, 360, 26);
        subjudul.setHorizontalAlignment(SwingConstants.CENTER);
        subjudul.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subjudul.setForeground(TEKS_2);
        tambah(kartu, subjudul, 0, 108, 360, 18);

        tambah(kartu, judulKolom("ID user"), KIRI, 140, LEBAR, 16);
        gayaKolom(edAdmin, "Masukkan ID user", new IkonPengguna());
        tambah(kartu, edAdmin, KIRI, 158, LEBAR, 36);

        tambah(kartu, judulKolom("Password"), KIRI, 202, LEBAR, 16);
        gayaKolom(edPwd, "Masukkan password", new IkonGembok());
        // tombol mata lama (membuka ID user & password sekaligus) ditaruh di DALAM kolom password
        // gaya tombol di dalam kolom diatur FlatLaf (jangan beri border sendiri: FlatLaf menerapkan
        // gaya 'toolbar.margin' ke FlatButtonBorder dan melempar UnknownStyleException)
        mata.setFocusable(false);
        mata.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        mata.setToolTipText("Tampilkan / sembunyikan ID user dan password");
        edPwd.putClientProperty("JTextField.trailingComponent", mata);
        tambah(kartu, edPwd, KIRI, 220, LEBAR, 36);

        capsLock.setText("Caps Lock aktif");
        capsLock.setIcon(new IkonPeringatan());
        capsLock.setIconTextGap(5);
        capsLock.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        capsLock.setForeground(KUNING_TEKS);
        capsLock.setVisible(false);
        tambah(kartu, capsLock, KIRI, 258, LEBAR, 16);

        tambah(kartu, judulKolom("Kode keamanan (hitung hasilnya)"), KIRI, 276, LEBAR, 16); // [juli] 26 Nov: captcha soal hitungan
        lblCaptcha.setBorder(BorderFactory.createLineBorder(GARIS));
        tambah(kartu, lblCaptcha, KIRI, 294, 150, 40);
        gantiCaptcha.setText("");
        gantiCaptcha.setToolTipText("Ganti soal");
        gantiCaptcha.putClientProperty("JButton.buttonType", "borderless");
        tambah(kartu, gantiCaptcha, KIRI + 154, 296, 36, 36);
        gayaKolom(txtCaptcha, "Jawaban", null);
        txtCaptcha.setHorizontalAlignment(SwingConstants.CENTER);
        tambah(kartu, txtCaptcha, KIRI + 194, 294, LEBAR - 194, 40);

        pesan.setOpaque(true);
        pesan.setBackground(MERAH_LATAR);
        pesan.setForeground(MERAH_TEKS);
        pesan.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pesan.setIcon(new IkonSilang());
        pesan.setIconTextGap(6);
        pesan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MERAH_GARIS), BorderFactory.createEmptyBorder(1, 8, 1, 8)));
        pesan.setVisible(false);
        tambah(kartu, pesan, KIRI, 340, LEBAR, 48); // muat 3 baris (pesan kunci LoginGuard)

        btnMasuk.setText("Masuk");
        btnMasuk.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tambah(kartu, btnMasuk, KIRI, 394, LEBAR, 38);
        btnBatal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tambah(kartu, btnBatal, KIRI, 434, LEBAR, 26);

        JLabel garisFooter = new JLabel();
        garisFooter.setOpaque(true);
        garisFooter.setBackground(GARIS);
        tambah(kartu, garisFooter, 1, 466, 358, 1);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setForeground(TEKS_3);
        footer.setText(teksFooter());
        tambah(kartu, footer, 0, 472, 360, 20);

        // pesan hilang begitu pengguna mulai mengetik lagi; Caps Lock dipantau di kolom yang diketik
        DocumentListener hapusPesan = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { sembunyikanPesan(); }
            public void removeUpdate(DocumentEvent e) { }
            public void changedUpdate(DocumentEvent e) { }
        };
        KeyAdapter pantauCaps = new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { perbaruiCapsLock(); }
        };
        FocusAdapter fokusCaps = new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { perbaruiCapsLock(); }
        };
        for (JTextField k : new JTextField[]{edAdmin, edPwd, txtCaptcha}) {
            k.addKeyListener(pantauCaps);
            k.addFocusListener(fokusCaps);
            k.getDocument().addDocumentListener(hapusPesan);
        }
        kartu.revalidate();
        kartu.repaint();
    }

    /** Tampilkan pesan galat di kartu (pengganti JOptionPane). */
    public void tampilkanPesan(String teks) {
        String aman = teks == null ? "" : teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>");
        pesan.setText("<html>" + aman + "</html>");
        pesan.setVisible(true);
        Toolkit.getDefaultToolkit().beep();
    }

    public void sembunyikanPesan() {
        if (pesan.isVisible()) pesan.setVisible(false);
    }

    public void perbaruiCapsLock() {
        boolean nyala = false;
        try {
            nyala = Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_CAPS_LOCK);
        } catch (UnsupportedOperationException e) {
            // platform tanpa dukungan status Caps Lock: peringatan tidak ditampilkan
        }
        if (capsLock.isVisible() != nyala) capsLock.setVisible(nyala);
    }

    // ---- bantuan tampilan ----

    private static void tambah(Container c, Component k, int x, int y, int w, int h) {
        c.add(k);
        k.setBounds(x, y, w, h);
    }

    private static JLabel judulKolom(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(TEKS_2);
        return l;
    }

    private static void gayaKolom(JTextField k, String petunjuk, Icon ikon) {
        k.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        k.setForeground(TEKS);
        k.setOpaque(true);
        k.setBorder(UIManager.getBorder(k instanceof JPasswordField ? "PasswordField.border" : "TextField.border"));
        k.putClientProperty("JTextField.placeholderText", petunjuk);
        if (ikon != null) k.putClientProperty("JTextField.leadingIcon", ikon);
        k.putClientProperty("FlatLaf.style", "arc: 8; focusWidth: 2; borderColor: #C9D2DA; focusedBorderColor: #2E6FA0");
    }

    private static String teksFooter() {
        String rilis = "";
        try {
            java.security.CodeSource cs = TampilanLogin.class.getProtectionDomain().getCodeSource();
            if (cs != null) {
                java.io.File f = new java.io.File(cs.getLocation().toURI());
                if (f.isFile()) rilis = " · rilis " + new java.text.SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date(f.lastModified()));
            }
        } catch (Exception e) {
            // tanpa tanggal rilis
        }
        return "SIMKES Khanza · Java " + System.getProperty("java.specification.version") + rilis;
    }

    // ---- ikon garis sederhana (digambar, tanpa berkas gambar) ----

    private abstract static class IkonGaris implements Icon {
        final int ukuran;
        final Color warna;
        IkonGaris(int ukuran, Color warna) { this.ukuran = ukuran; this.warna = warna; }
        public int getIconWidth() { return ukuran; }
        public int getIconHeight() { return ukuran; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            gambar(g2);
            g2.dispose();
        }
        abstract void gambar(Graphics2D g);
    }

    static final class IkonPengguna extends IkonGaris {
        IkonPengguna() { super(16, TEKS_3); }
        void gambar(Graphics2D g) {
            g.draw(new Ellipse2D.Double(5, 2, 6, 6));
            g.draw(new Arc2D.Double(2, 9.5, 12, 10, 0, 180, Arc2D.OPEN));
        }
    }

    static final class IkonGembok extends IkonGaris {
        IkonGembok() { super(16, TEKS_3); }
        void gambar(Graphics2D g) {
            g.draw(new RoundRectangle2D.Double(3, 7, 10, 7.5, 2, 2));
            g.draw(new Arc2D.Double(5, 2, 6, 8, 0, 180, Arc2D.OPEN));
            g.drawLine(5, 6, 5, 7);
            g.drawLine(11, 6, 11, 7);
        }
    }

    static final class IkonPeringatan extends IkonGaris {
        IkonPeringatan() { super(12, KUNING_TEKS); }
        void gambar(Graphics2D g) {
            g.drawPolygon(new int[]{6, 11, 1}, new int[]{1, 11, 11}, 3);
            g.drawLine(6, 5, 6, 7);
            g.drawLine(6, 9, 6, 9);
        }
    }

    static final class IkonSilang extends IkonGaris {
        IkonSilang() { super(14, MERAH_TEKS); }
        void gambar(Graphics2D g) {
            g.draw(new Ellipse2D.Double(1, 1, 12, 12));
            g.drawLine(5, 5, 9, 9);
            g.drawLine(9, 5, 5, 9);
        }
    }
}
