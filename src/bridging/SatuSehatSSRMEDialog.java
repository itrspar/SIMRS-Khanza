package bridging;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/**
 * [juli] Dialog SATUSEHAT Rekam Medis: (1) minta persetujuan pasien -> halaman consent terbuka di
 * jendela RME di dalam aplikasi (SatuSehatRMETertanam, WebView); (2) sesudah pasien memberi Kode Akses,
 * buka RME Nasional di jendela yang sama. Browser terpisah hanya cadangan bila WebView gagal.
 * Pemakaian dari form: SatuSehatSSRMEDialog.pasangTombol(...) atau pasangMenu(...).
 */
public class SatuSehatSSRMEDialog extends JDialog {

    private static final Color TEAL = new Color(0x0E9F94);
    private static final Color TEAL_GELAP = new Color(0x0A7C84);
    private static final Color LATAR = new Color(0xF3F7F8);
    private static final Color TEKS = new Color(0x23323A);
    private static final Color TEKS_PUDAR = new Color(0x607480);
    private static final Color GARIS = new Color(0xDCE5E9);
    private static final Color INFO = new Color(0x2E6FA0);
    private static final Color OK = new Color(0x1E8E5A);
    private static final Color GALAT = new Color(0xC62828);

    private SatuSehatSSRME ssrme; // dibuat saat pertama dipakai
    private final String noRawat, noRm;
    private final JLabel status = new JLabel();
    private final JLabel titik = new JLabel("●");
    private final JProgressBar sibuk = new JProgressBar();
    private final JButton btnConsent = new JButton("Minta Persetujuan");
    private final JButton btnRme = tombolLogo(190);
    private final JCheckBox chkDarurat = new JCheckBox("Kondisi darurat (lewati persetujuan pasien)");
    private final JButton btnPengaturan = new JButton("Pengaturan");
    private boolean bolehMinta, bolehBuka;

    public SatuSehatSSRMEDialog(Window owner, String noRawat, String noRm, String nmPasien) {
        super(owner, "SATUSEHAT Rekam Medis", ModalityType.MODELESS);
        this.noRawat = noRawat;
        this.noRm = noRm;
        bolehMinta = SatuSehatSSRMEData.bolehMintaPersetujuan();
        bolehBuka = SatuSehatSSRMEData.bolehBukaRme();

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(LATAR);
        isi.add(buatHeader(nmPasien), BorderLayout.NORTH);
        isi.add(buatLangkah(), BorderLayout.CENTER);
        isi.add(buatStatus(), BorderLayout.SOUTH);
        setContentPane(isi);

        btnConsent.addActionListener(e -> jalankan(true));
        btnRme.addActionListener(e -> jalankan(false));
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        terapkanHak();
        String terakhir = SatuSehatSSRMEData.persetujuanTerakhir(noRawat);
        tampilkanStatus(terakhir.isEmpty()
                ? "Siap. Mulai dari langkah 1 bila pasien belum memberi persetujuan."
                : esc(terakhir) + ". Langkah 2 bisa langsung dipakai bila pasien sudah memasukkan Kode Akses.", INFO, false);
        new Thread(SatuSehatSSRMEData::bersihkanSekali).start(); // hapus log lama, sekali per sesi aplikasi

        pack(); // tinggi mengikuti isi (aman untuk skala layar/font berbeda)
        setSize(Math.max(getWidth(), 620), getHeight() + 12);
        setLocationRelativeTo(owner);
    }

    // ---------------------------------------------------------------- tampilan

    private JComponent buatHeader(String nmPasien) {
        JPanel h = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, TEAL, getWidth(), getHeight(), TEAL_GELAP));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        h.setOpaque(false);
        h.setLayout(new BoxLayout(h, BoxLayout.Y_AXIS));
        h.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel judul = new JLabel("SATUSEHAT Rekam Medis");
        judul.setFont(new Font("Tahoma", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Lihat riwayat rekam medis nasional pasien dengan persetujuan pasien");
        sub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        sub.setForeground(new Color(0xD7F4F0));

        JPanel kartu = new RoundPanel(new Color(255, 255, 255, 235), new Color(255, 255, 255, 0), 14);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel lblPasien = new JLabel("PASIEN");
        lblPasien.setFont(new Font("Tahoma", Font.BOLD, 9));
        lblPasien.setForeground(TEKS_PUDAR);
        JLabel nama = new JLabel(nmPasien.isEmpty() ? "-" : nmPasien);
        nama.setFont(new Font("Tahoma", Font.BOLD, 14));
        nama.setForeground(TEKS);
        JLabel rinci = new JLabel("No. RM " + noRm + (noRawat.isEmpty() ? "" : "   •   No. Rawat " + noRawat));
        rinci.setFont(new Font("Tahoma", Font.PLAIN, 11));
        rinci.setForeground(TEKS_PUDAR);
        kartu.add(lblPasien);
        kartu.add(nama);
        kartu.add(rinci);
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel barisJudul = new JPanel(new BorderLayout());
        barisJudul.setOpaque(false);
        barisJudul.add(judul, BorderLayout.CENTER);
        if (SatuSehatSSRMEData.adalahAdmin()) {
            btnPengaturan.setFocusPainted(false);
            btnPengaturan.setToolTipText("Hak akses dan log SSRME (khusus Admin Utama)");
            btnPengaturan.addActionListener(e -> new SatuSehatSSRMEPengaturan(this).setVisible(true));
            barisJudul.add(btnPengaturan, BorderLayout.EAST);
        }
        barisJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        h.add(barisJudul);
        h.add(Box.createVerticalStrut(2));
        h.add(sub);
        h.add(Box.createVerticalStrut(14));
        h.add(kartu);
        return h;
    }

    private JComponent buatLangkah() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        // Langkah 1
        JPanel k1 = kartuLangkah("1", "Persetujuan pasien",
                "Pasien membuat <b>Kode Akses</b> (6 karakter, berlaku 24 jam) di aplikasi SATUSEHAT Mobile, "
                + "lalu kode itu dimasukkan di halaman persetujuan yang terbuka.");
        chkDarurat.setOpaque(false);
        chkDarurat.setForeground(TEKS);
        chkDarurat.setFont(new Font("Tahoma", Font.PLAIN, 11));
        chkDarurat.setFocusPainted(false);
        chkDarurat.setToolTipText("Hanya untuk keadaan darurat yang mengancam keselamatan pasien");
        gayaUtama(btnConsent);
        JPanel aksi1 = new JPanel(new BorderLayout(10, 0));
        aksi1.setOpaque(false);
        aksi1.add(chkDarurat, BorderLayout.CENTER);
        aksi1.add(btnConsent, BorderLayout.EAST);
        aksi1.setAlignmentX(Component.LEFT_ALIGNMENT);
        isiKartu(k1).add(Box.createVerticalStrut(10));
        isiKartu(k1).add(aksi1);

        // Langkah 2
        JPanel k2 = kartuLangkah("2", "Rekam medis nasional",
                "Buka setelah persetujuan tercatat. Halaman rekam medis terbuka di jendela terpisah.");
        JPanel aksi2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        aksi2.setOpaque(false);
        aksi2.add(btnRme);
        aksi2.setAlignmentX(Component.LEFT_ALIGNMENT);
        isiKartu(k2).add(Box.createVerticalStrut(8));
        isiKartu(k2).add(aksi2);

        p.add(k1);
        p.add(Box.createVerticalStrut(12));
        p.add(k2);
        p.add(Box.createVerticalGlue());
        return p;
    }

    /** Kartu putih bersudut bulat: lencana angka di kiri, isi (judul, deskripsi, aksi) di kanan. */
    private JPanel kartuLangkah(String nomor, String judul, String deskripsiHtml) {
        RoundPanel kartu = new RoundPanel(Color.WHITE, GARIS, 14);
        kartu.setLayout(new BorderLayout(14, 0));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 16));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lencana = new JLabel(nomor, JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TEAL);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lencana.setFont(new Font("Tahoma", Font.BOLD, 14));
        lencana.setForeground(Color.WHITE);
        lencana.setPreferredSize(new Dimension(32, 32));
        JPanel kolomLencana = new JPanel(new BorderLayout());
        kolomLencana.setOpaque(false);
        kolomLencana.add(lencana, BorderLayout.NORTH);

        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        JLabel j = new JLabel(judul);
        j.setFont(new Font("Tahoma", Font.BOLD, 13));
        j.setForeground(TEKS);
        j.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel d = new JLabel("<html><body style='width:390px'>" + deskripsiHtml + "</body></html>");
        d.setFont(new Font("Tahoma", Font.PLAIN, 11));
        d.setForeground(TEKS_PUDAR);
        d.setAlignmentX(Component.LEFT_ALIGNMENT);
        kanan.add(j);
        kanan.add(Box.createVerticalStrut(3));
        kanan.add(d);
        kartu.putClientProperty("isi", kanan);

        kartu.add(kolomLencana, BorderLayout.WEST);
        kartu.add(kanan, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel isiKartu(JPanel kartu) {
        return (JPanel) kartu.getClientProperty("isi");
    }

    private JComponent buatStatus() {
        JPanel s = new JPanel(new BorderLayout(8, 0));
        s.setBackground(Color.WHITE);
        s.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, GARIS),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)));
        titik.setFont(new Font("Tahoma", Font.PLAIN, 14));
        titik.setVerticalAlignment(JLabel.TOP);
        status.setFont(new Font("Tahoma", Font.PLAIN, 11));
        status.setVerticalAlignment(JLabel.TOP);
        sibuk.setIndeterminate(true);
        sibuk.setPreferredSize(new Dimension(90, 6));
        sibuk.setVisible(false);
        JPanel kananStatus = new JPanel(new BorderLayout());
        kananStatus.setOpaque(false);
        kananStatus.add(sibuk, BorderLayout.NORTH);
        s.add(titik, BorderLayout.WEST);
        s.add(status, BorderLayout.CENTER);
        s.add(kananStatus, BorderLayout.EAST);
        s.setMinimumSize(new Dimension(100, 84));
        return s; // tinggi mengikuti isi pesan (lihat tampilkanStatus) agar tidak terpotong
    }

    private static void gayaUtama(JButton b) {
        b.setFont(new Font("Tahoma", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(INFO);
        b.setFocusPainted(false);
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(170, 34));
        // FlatLaf (dipakai TemaKhanza): tombol bersudut bulat dengan isi warna
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.putClientProperty("FlatLaf.style", "background: #2E6FA0; foreground: #ffffff; "
                + "hoverBackground: #3A82B8; pressedBackground: #25597F; focusWidth: 0; borderWidth: 0");
    }

    private void tampilkanStatus(String pesan, Color warna, boolean sedangProses) {
        titik.setForeground(warna);
        status.setForeground(warna == INFO ? TEKS : warna);
        status.setText("<html><body style='width:450px'>" + pesan + "</body></html>");
        sibuk.setVisible(sedangProses);
        if (isDisplayable()) { // pesan panjang: tinggi jendela ikut membesar, lebar tetap
            int lebar = getWidth();
            pack();
            setSize(Math.max(lebar, getWidth()), getHeight() + 12);
        }
    }

    /** Kartu bersudut bulat dengan isi dan garis tepi sendiri. */
    private static class RoundPanel extends JPanel {
        private final Color isi, garis;
        private final int radius;

        RoundPanel(Color isi, Color garis, int radius) {
            this.isi = isi;
            this.garis = garis;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------------------------------------------------------------- aksi

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Atur tombol sesuai hak akses user: langkah 1 (minta persetujuan) dan langkah 2 (buka RME) terpisah. */
    private void terapkanHak() {
        btnConsent.setEnabled(bolehMinta);
        chkDarurat.setEnabled(bolehMinta);
        btnRme.setEnabled(bolehBuka);
        if (!bolehMinta) {
            btnConsent.setToolTipText("Anda tidak punya hak meminta persetujuan SSRME (hubungi Admin)");
            chkDarurat.setToolTipText("Anda tidak punya hak meminta persetujuan SSRME");
        }
        if (!bolehBuka) {
            btnRme.setToolTipText("Anda tidak punya hak membuka RME Nasional (hubungi Admin)");
        }
    }

    /** Satu jendela RME per dialog: langkah 1 (persetujuan) dan langkah 2 (RME) dimuat di jendela yang sama. */
    private SatuSehatRMETertanam panelRme;

    private void tampilDiAplikasi(String url, boolean consent) {
        Window jendela = panelRme == null ? null : SwingUtilities.getWindowAncestor(panelRme);
        if (jendela == null || !jendela.isDisplayable()) {
            // pemilik = form asal, agar jendela RME tetap terbuka walau dialog kecil ini ditutup
            panelRme = SatuSehatRMETertanam.bukaJendela(getOwner(),
                    "SATUSEHAT Rekam Medis - " + noRm + (noRawat.isEmpty() ? "" : " / " + noRawat), noRawat, noRm);
        } else {
            jendela.toFront();
        }
        panelRme.muat(url);
    }

    private void jalankan(final boolean consent) {
        final boolean darurat = consent && chkDarurat.isSelected();
        if (darurat && JOptionPane.showConfirmDialog(this,
                "Mode DARURAT melewati persetujuan pasien dan hanya boleh dipakai bila keselamatan pasien terancam.\n"
                + "Tindakan ini tercatat atas nama Anda. Lanjutkan?",
                "Konfirmasi kondisi darurat", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        btnConsent.setEnabled(false);
        btnRme.setEnabled(false);
        chkDarurat.setEnabled(false);
        tampilkanStatus(consent ? "Meminta tautan persetujuan ke SATUSEHAT..." : "Membuka rekam medis nasional...", INFO, true);
        new Thread(() -> {
            if (ssrme == null) {
                ssrme = new SatuSehatSSRME();
            }
            SatuSehatSSRME.Hasil h = consent ? ssrme.mintaConsent(noRawat, noRm, darurat) : ssrme.bukaRme(noRawat, noRm);
            String err = "";
            if (h.ok) {
                // Tampil di jendela dalam aplikasi (WebView); browser terpisah hanya cadangan bila WebView gagal.
                try {
                    final String url = h.url;
                    SwingUtilities.invokeAndWait(() -> tampilDiAplikasi(url, consent));
                } catch (Exception ex) {
                    err = "Tautan berhasil dibuat tetapi tampilan gagal dibuka: " + ex.getMessage();
                }
            }
            final boolean berhasil = h.ok && err.isEmpty();
            final String teksGalat = err.isEmpty() ? h.pesan : err;
            SatuSehatSSRMEData.catat(noRawat, noRm,
                    consent ? (darurat ? SatuSehatSSRMEData.JENIS_DARURAT : SatuSehatSSRMEData.JENIS_PERSETUJUAN) : SatuSehatSSRMEData.JENIS_BUKA,
                    berhasil, h.kode, teksGalat, h.requestId);
            final String pesan = berhasil
                    ? (consent ? "Halaman persetujuan dibuka. Masukkan <b>Kode Akses</b> dari pasien di halaman itu, lalu lanjut ke langkah 2."
                            : "Rekam medis nasional dibuka di jendela RME (di dalam aplikasi).")
                    : esc(teksGalat);
            final String rujukan = h.requestId.isEmpty() ? "" : "<br><font color='#607480' size='2'>ID permintaan: " + esc(h.requestId) + "</font>";
            SwingUtilities.invokeLater(() -> {
                terapkanHak();
                tampilkanStatus(pesan + rujukan, berhasil ? OK : GALAT, false);
            });
        }).start();
    }

    // ---------------------------------------------------------------- pemasangan di form

    /** Logo tombol resmi SATUSEHAT Rekam Medis (juknis), diskalakan ke lebar tertentu. */
    private static javax.swing.ImageIcon logo(int lebar) {
        java.net.URL u = SatuSehatSSRMEDialog.class.getResource("/picture/satusehat-rekam-medis.png");
        if (u == null) {
            return null; // gambar belum ikut ter-build: tombol tampil sebagai teks
        }
        javax.swing.ImageIcon asli = new javax.swing.ImageIcon(u);
        int tinggi = Math.round(lebar * 240f / 752f);
        return new javax.swing.ImageIcon(asli.getImage().getScaledInstance(lebar, tinggi, java.awt.Image.SCALE_SMOOTH));
    }

    private static JButton tombolLogo(int lebar) {
        javax.swing.ImageIcon ikon = logo(lebar);
        JButton b = ikon == null ? new JButton("SATUSEHAT Rekam Medis") : new JButton(ikon);
        b.setBorderPainted(ikon == null);
        b.setContentAreaFilled(ikon == null);
        b.setFocusPainted(false);
        b.setMargin(new java.awt.Insets(0, 0, 0, 0));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        b.setToolTipText("SATUSEHAT Rekam Medis");
        return b;
    }

    /** Tambah tombol ke panel ber-layout null (panelGlass12 di DlgRawatJalan/DlgRawatInap). Tinggi panel diperbesar bila perlu. */
    public static void pasangTombol(JPanel panel, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien, int x, int y) {
        // Logo diperkecil (lebar 124, tinggi ~40) agar selaras dengan tombol di sekitarnya (lebar 180, tinggi 33),
        // rata kanan seperti tombol lain di kolom itu.
        JButton b = tombolLogo(124);
        b.addActionListener(e -> tampil(panel, tNoRw, tNoRm, tPasien));
        panel.add(b);
        b.setBounds(x + 56, y - 3, 124, 40);
        java.awt.Dimension d = panel.getPreferredSize();
        if (d.height < y + 44) {
            panel.setPreferredSize(new java.awt.Dimension(d.width, y + 44));
        }
    }

    /**
     * Tambah tombol logo ke bar bertata letak mengalir (FlowLayout), mis. panelGlass5 di RMRiwayatPerawatan,
     * tepat sebelum komponen terakhir (tombol Keluar). No. Rawat boleh kosong (riwayat lintas kunjungan).
     */
    public static void pasangTombolBar(JPanel bar, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien) {
        JButton b = tombolLogo(100);
        b.addActionListener(e -> tampil(bar, tNoRw, tNoRm, tPasien, false));
        bar.add(b, Math.max(0, bar.getComponentCount() - 1));
    }

    /**
     * Untuk panel input ber-layout null (FormInput di DlgReg): pasang tombol logo SSRME dengan tepi kanan di
     * x = tepiKanan dan tepi atas di y, serta (opsional) garis pemisah polos di sekeliling kontrol lain
     * (mis. kontrol antrian) yang diberi ruang longgar agar label dan tombol di dalamnya tidak terpotong.
     */
    public static void pasangKotak(JPanel panel, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien,
            int tepiKanan, int y, java.awt.Rectangle kelompokLain) {
        int lebarTombol = 150, tinggiTombol = Math.round(lebarTombol * 240f / 752f);
        JButton b = tombolLogo(lebarTombol);
        b.addActionListener(e -> tampil(panel, tNoRw, tNoRm, tPasien));
        panel.add(b);
        b.setBounds(tepiKanan - lebarTombol, y, lebarTombol, tinggiTombol);
        if (kelompokLain != null) {
            JPanel garis = new JPanel(null);
            garis.setOpaque(false);
            garis.setBorder(BorderFactory.createLineBorder(new Color(0xB8C7CE)));
            panel.add(garis);
            garis.setBounds(kelompokLain);
            panel.setComponentZOrder(garis, panel.getComponentCount() - 1); // di belakang kontrol agar tidak menutupi
        }
    }


    /**
     * Untuk panel input ber-layout null: pasang tombol logo SSRME di pojok kanan atas panel (jarak margin dari
     * tepi kanan dan atas). Posisi ikut bergeser bila panel dilebarkan/disempitkan (mis. jendela di-maximize).
     */
    public static void pasangSudutKanan(JPanel panel, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien, int margin) {
        pasangSudutKanan(panel, tNoRw, tNoRm, tPasien, margin, true);
    }

    /** Sama, tetapi wajibNoRawat=false mengizinkan dialog dibuka tanpa kunjungan (hanya No. RM), mis. di riwayat perawatan. */
    public static void pasangSudutKanan(JPanel panel, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien, int margin, boolean wajibNoRawat) {
        pasangSudutKananAksi(panel, margin, e -> tampil(panel, tNoRw, tNoRm, tPasien, wajibNoRawat));
    }

    /** Sama, tetapi aksi klik ditentukan pemanggil (mis. Riwayat Perawatan: pindah ke tab "RME Satu Sehat"). */
    public static void pasangSudutKananAksi(JPanel panel, int margin, java.awt.event.ActionListener aksi) {
        final int lebarTombol = 150, tinggiTombol = Math.round(lebarTombol * 240f / 752f);
        final JButton b = tombolLogo(lebarTombol);
        b.addActionListener(aksi);
        panel.add(b);
        final int tinggiAsli = panel.getPreferredSize().height;
        final Runnable letakkan = () -> {
            // Tepi kanan terjauh kontrol lain: logo di pojok kanan atas hanya bila tidak menimpa kontrol;
            // bila panel terlalu sempit, logo turun ke baris baru di bawah (panel ditinggikan secukupnya).
            int tepiKontrol = 0;
            for (java.awt.Component c : panel.getComponents()) {
                if (c != b && c.isVisible()) {
                    tepiKontrol = Math.max(tepiKontrol, c.getX() + c.getWidth());
                }
            }
            int x = Math.max(0, panel.getWidth() - lebarTombol - margin);
            boolean cukup = panel.getWidth() > 0 && x >= tepiKontrol + 8;
            int tinggiPanel = cukup ? tinggiAsli : tinggiAsli + tinggiTombol + margin;
            b.setBounds(x, cukup ? margin : tinggiAsli, lebarTombol, tinggiTombol);
            if (panel.getPreferredSize().height != tinggiPanel) {
                panel.setPreferredSize(new java.awt.Dimension(panel.getPreferredSize().width, tinggiPanel));
                panel.revalidate();
            }
        };
        letakkan.run();
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                letakkan.run();
            }
        });
    }


    /** Tambah item ke menu popup (DlgIGD: MnBridging). */
    public static void pasangMenu(JMenu menu, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien) {
        JMenuItem mi = logo(150) == null ? new JMenuItem("SATUSEHAT Rekam Medis") : new JMenuItem(logo(150));
        mi.setToolTipText("SATUSEHAT Rekam Medis");
        mi.setBackground(new java.awt.Color(255, 255, 254));
        mi.setForeground(new java.awt.Color(50, 50, 50));
        mi.setFont(new java.awt.Font("Tahoma", 0, 11));
        mi.setPreferredSize(new java.awt.Dimension(320, 52));
        mi.addActionListener(e -> tampil(menu, tNoRw, tNoRm, tPasien));
        menu.add(mi);
    }

    private static void tampil(java.awt.Component asal, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien) {
        tampil(asal, tNoRw, tNoRm, tPasien, true);
    }

    private static void tampil(java.awt.Component asal, JTextComponent tNoRw, JTextComponent tNoRm, JTextComponent tPasien, boolean wajibNoRawat) {
        if ((wajibNoRawat && tNoRw.getText().trim().isEmpty()) || tNoRm.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Silahkan pilih data pasien terlebih dahulu.");
            return;
        }
        Window w = asal == null ? null : SwingUtilities.getWindowAncestor(asal);
        new SatuSehatSSRMEDialog(w, tNoRw.getText().trim(), tNoRm.getText().trim(), tPasien.getText().trim()).setVisible(true);
    }
}
