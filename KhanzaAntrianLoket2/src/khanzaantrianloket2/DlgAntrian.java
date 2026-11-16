package khanzaantrianloket2;

import fungsi.BackgroundMusic;
import fungsi.koneksiDB;
import java.sql.ResultSet;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// JavaFX untuk video player
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;

public class DlgAntrian extends javax.swing.JFrame implements ActionListener {

    private volatile Connection koneksi = koneksiDB.condb();
    private final Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
    private static final Properties prop = new Properties();
    private String antri = "0", loket = "0", nol_detik, detik;
    private PreparedStatement pshapus, pssimpan, pscari;
    private ResultSet rs;
    private BackgroundMusic music;
    private int nilai_detik;
    private static final int BATAS_PANGGIL = 3;
    private boolean jam2Aktif = false, isDisplay = false, manualStop = false;
    private Thread threadPemanggilan;
    private static final long JEDA_ULANG_MS = 12_000; // jeda sebelum panggilan yang sama diulang
    private Timer timerJam, timerAnimasi;
    private JLabel lblKoneksi;
    private volatile boolean koneksiOk = true;

    // Komponen display modern
    private JDialog DlgDisplay;
    private JLabel labelantri2, labelLoket, TanggalJam;
    private JLabel lblTanggalRef, lblNamaRSRef;
    private JPanel panelVideo, panelAntrian, panelRunText, panelHeader;

    // Running text marquee (scroll kanan → kiri dengan pixel)
    private String teksRunText = "Selamat Datang - Silakan Tunggu Antrian Anda     ";
    private float marqueeX = 0;          // posisi x teks (float → gerak halus)
    private boolean marqueeSiap = false;  // false = mulai lagi dari ujung kanan
    private long marqueeTerakhir = 0;     // nanoTime tick sebelumnya
    private int lebarTeksRun = -1;        // cache lebar teks (piksel)
    private static final float KECEPATAN_RUNTEXT = 110f; // piksel per detik
    private static final Font FONT_RUNTEXT = new Font("Arial", Font.BOLD, 34);
    private Timer timerRuntext;

    // Strip "panggilan sebelumnya" + sisa antrean (diisi thread pemanggil)
    private JPanel panelRiwayat;
    private volatile List<String[]> riwayatTampil = new ArrayList<>(); // {nomor, loket}
    private volatile int sisaAntrean = -1;

    // Variabel untuk animasi scale (pulse) nomor antrean
    private volatile float pulseScale = 1.0f;

    // JavaFX video — MediaPlayer/MediaView, dikelola kelas PemutarFx
    private JFXPanel jfxPanel;
    private volatile PemutarFx pemutar;

    // Kontrol panel (form utama)
    private JButton BtnDisplay, BtnStopDisplay, BtnKeluar, BtnNext, BtnReset, BtnReset1, BtnStop, BtnUlangi;
    private JTextField Antrian;
    private JComboBox<String> comboBox1, cmbloket;
    private JLabel lblStatTotal, lblStatSisa, lblKoneksiKontrol, label3;
    private JLabel lblStatus, lblInfoSumber;
    private JCheckBox chkAutoDisplay;

    // Pengaturan per PC — di luar folder aplikasi (folder aplikasi disinkron Nextcloud)
    private static final File FILE_PENGATURAN = new File(
            System.getenv("APPDATA") != null ? System.getenv("APPDATA") : System.getProperty("user.home"),
            "KhanzaAntrianLoket2" + File.separator + "pengaturan.properties");
    private final Properties pengaturan = new Properties();
    private boolean memuatPengaturan = false;
    private volatile boolean latarBuramAktif = true; // pengaturan latar_video_buram (PC lemah: tidak)

    // Kontrol volume & sumber media
    private JSlider sliderVolume, sliderVolumeSuara;
    private volatile double volumeSuara = 0.8;
    private JRadioButton rbLokal, rbDatabase;
    private JLabel lblDashboardAntrian, lblDashboardLoket;
    private JButton BtnTerapkan;
    private double volumeSekarang = 0.8; // default 80%
    private Timer timerSlideshowDB; // slideshow jika DB punya lebih dari 1 gambar
    private List<byte[]> gambarDB = new ArrayList<>();
    private int idxGambarDB = 0;

    // ── Tema High-Contrast Medical (Biru Navy & Warna Neon Terang) ────────────
    private static final Color BG_DARK     = new Color(10, 15, 30);   // Navy sangat gelap
    private static final Color BG_DARK_2   = new Color(20, 30, 60);   // Navy sedikit terang (gradient)
    private static final Color BG_CARD     = new Color(15, 25, 45);   // Latar belakang kartu antrian
    private static final Color BG_HEADER   = new Color(10, 20, 40);   // Header atas
    private static final Color ACCENT_BLUE   = new Color(0, 255, 255); // Cyan Terang menyala (Antrian)
    private static final Color ACCENT_PURPLE = new Color(0, 150, 255); // Biru terang untuk garis pembatas
    private static final Color ACCENT_PINK   = new Color(255, 220, 0); // Kuning Emas terang (Loket)
    private static final Color ACCENT_GOLD   = ACCENT_PINK; // Alias
    private static final Color TEXT_WHITE  = new Color(255, 255, 255);
    private static final Color TEXT_DIM    = new Color(180, 200, 230);
    private static final Color DIVIDER     = new Color(50, 80, 120);

    private String[] urut = {"", "./suara/satu.mp3", "./suara/dua.mp3", "./suara/tiga.mp3",
        "./suara/empat.mp3", "./suara/lima.mp3", "./suara/enam.mp3", "./suara/tujuh.mp3",
        "./suara/delapan.mp3", "./suara/sembilan.mp3", "./suara/sepuluh.mp3", "./suara/sebelas.mp3"};

    public DlgAntrian(java.awt.Frame parent, boolean modal) {
        super("Antrian Loket - Panel Operator"); // parent/modal diabaikan (kini JFrame)
        initComponents();
        // Ikon khusus Antrian Loket 2 (sama dengan AntrianLoket2_baru.ico) → mudah dikenali di taskbar
        List<Image> ikon = new ArrayList<>();
        for (int n : new int[]{16, 24, 32, 48, 256}) {
            java.net.URL u = getClass().getResource("/picture/antrian_loket2_" + n + ".png");
            if (u != null) ikon.add(new ImageIcon(u).getImage());
        }
        if (!ikon.isEmpty()) {
            setIconImages(ikon);
            DlgDisplay.setIconImages(ikon);
        }

        try {
            prop.loadFromXML(new FileInputStream("setting/database.xml"));
        } catch (IOException ex) {
            System.out.println(ex);
        }

        muatPengaturan();
        pasangTombolPintas();
        tampilkanStatistikAntrian();
        javax.swing.Timer timer = new javax.swing.Timer(15, this); // running text ~60 fps
        timer.start();

        if (chkAutoDisplay.isSelected()) {
            // Beri waktu form & koneksi siap, lalu tampilkan display di monitor tersimpan
            Timer t = new Timer(1500, e -> {
                ((Timer) e.getSource()).stop();
                if (!DlgDisplay.isVisible()) BtnDisplayActionPerformed(null);
            });
            t.start();
        }

        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopVideo();
                if (threadPemanggilan != null && threadPemanggilan.isAlive()) {
                    threadPemanggilan.interrupt();
                }
                jam2Aktif = false;
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        // ── Buat DlgDisplay modern ────────────────────────────────────────────
        DlgDisplay = new JDialog();
        DlgDisplay.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        DlgDisplay.setModalExclusionType(Dialog.ModalExclusionType.APPLICATION_EXCLUDE);
        DlgDisplay.setUndecorated(true);
        DlgDisplay.getContentPane().setBackground(BG_DARK);
        DlgDisplay.getContentPane().setLayout(new BorderLayout());

        // Header: nama RS + tanggal/jam besar
        panelHeader = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BG_HEADER, getWidth(), getHeight(), BG_DARK_2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // garis bawah bercahaya gradient biru → ungu → pink
                GradientPaint glowLine = new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PINK);
                g2.setPaint(glowLine);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.setStroke(new BasicStroke(5f));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.30f));
                g2.drawLine(0, getHeight() - 3, getWidth(), getHeight() - 3);
                g2.dispose();
            }
        };
        panelHeader.setPreferredSize(new Dimension(100, 100));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));

        // Panel kiri: label sistem + nama RS (ditumpuk vertikal)
        JLabel lblSistem = new JLabel("SISTEM ANTRIAN LOKET");
        lblSistem.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSistem.setForeground(new Color(150, 160, 255));

        lblNamaRSRef = new JLabel("Memuat...");
        lblNamaRSRef.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblNamaRSRef.setForeground(TEXT_WHITE);

        JPanel panelKiri = new JPanel(new BorderLayout(0, 2));
        panelKiri.setOpaque(false);
        panelKiri.add(lblSistem, BorderLayout.NORTH);
        panelKiri.add(lblNamaRSRef, BorderLayout.CENTER);

        // Panel kanan: tanggal + jam besar (ditumpuk vertikal)
        JLabel lblTanggal = new JLabel("Memuat...");
        lblTanggal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTanggal.setForeground(new Color(190, 175, 240));
        lblTanggal.setHorizontalAlignment(SwingConstants.RIGHT);

        TanggalJam = new JLabel("00:00:00");
        TanggalJam.setFont(new Font("Arial", Font.BOLD, 68));
        TanggalJam.setForeground(TEXT_WHITE);
        TanggalJam.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel panelKanan = new JPanel(new BorderLayout(0, 2));
        panelKanan.setOpaque(false);
        panelKanan.add(lblTanggal, BorderLayout.NORTH);
        panelKanan.add(TanggalJam, BorderLayout.CENTER);

        // Indikator koneksi DB — hanya tampil saat database tidak terjangkau
        lblKoneksi = new JLabel("⚠  KONEKSI DATABASE TERPUTUS — mencoba menyambung ulang...", SwingConstants.CENTER);
        lblKoneksi.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblKoneksi.setForeground(new Color(255, 90, 90));
        lblKoneksi.setVisible(false);

        panelHeader.add(panelKiri, BorderLayout.WEST);
        panelHeader.add(lblKoneksi, BorderLayout.CENTER);
        panelHeader.add(panelKanan, BorderLayout.EAST);
        DlgDisplay.getContentPane().add(panelHeader, BorderLayout.NORTH);

        // Simpan referensi agar bisa diupdate timer & DB
        this.lblTanggalRef = lblTanggal;

        // Panel tengah: video (kiri) + antrian (kanan) — dipisah JSplitPane yg bisa digeser
        JPanel panelCenter = new JPanel(new BorderLayout(0, 0));
        panelCenter.setBackground(BG_DARK);

        // Panel video (kiri)
        panelVideo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(8, 6, 26), getWidth(), getHeight(), new Color(20, 10, 40));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panelVideo.setPreferredSize(new Dimension(650, 100));
        panelVideo.setMinimumSize(new Dimension(150, 100));

        // Placeholder sebelum video dimuat
        JLabel lblVideoPlaceholder = new JLabel("VIDEO", SwingConstants.CENTER);
        lblVideoPlaceholder.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblVideoPlaceholder.setForeground(new Color(90, 80, 160));
        panelVideo.add(lblVideoPlaceholder, BorderLayout.CENTER);

        // Panel antrian (kanan) - desain modern card
        panelAntrian = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();

                // Latar gradient diagonal indigo → ungu
                GradientPaint gp = new GradientPaint(0, 0, BG_CARD, w, h, BG_DARK_2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Cahaya radial lembut di belakang nomor antrian (glow biru)
                RadialGradientPaint glow1 = new RadialGradientPaint(
                    new Point2D.Float(w * 0.5f, h * 0.30f), Math.max(w, h) * 0.42f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(0, 255, 255, 70), new Color(0, 255, 255, 0)});
                g2.setPaint(glow1);
                g2.fillOval(-w/2, (int)(h*0.30f - h*0.5f), w*2, h);

                // Cahaya radial lembut di belakang nomor loket (glow pink)
                RadialGradientPaint glow2 = new RadialGradientPaint(
                    new Point2D.Float(w * 0.5f, h * 0.78f), Math.max(w, h) * 0.38f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(255, 220, 0, 55), new Color(255, 220, 0, 0)});
                g2.setPaint(glow2);
                g2.fillOval(-w/2, (int)(h*0.78f - h*0.5f), w*2, h);

                // garis pembatas kiri — gradient biru → ungu → pink
                GradientPaint edge = new GradientPaint(0, 0, ACCENT_BLUE, 0, h, ACCENT_PINK);
                g2.setPaint(edge);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(1, 0, 1, h);
                g2.dispose();
            }
        };
        // Atas: nomor + loket (mengisi ruang tersisa). Bawah: strip riwayat tinggi tetap.
        panelAntrian.setLayout(new BorderLayout());
        JPanel panelNomor = new JPanel(new GridBagLayout());
        panelNomor.setOpaque(false);
        panelAntrian.add(panelNomor, BorderLayout.CENTER);
        panelAntrian.setPreferredSize(new Dimension(380, 100));
        panelAntrian.setMinimumSize(new Dimension(180, 100));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(6, 20, 6, 20);
        gbc.weightx = 1;

        // Label "NOMOR ANTRIAN"
        JLabel lblJudulAntrian = new JLabel("NOMOR ANTRIAN", SwingConstants.CENTER);
        lblJudulAntrian.setFont(new Font("Arial", Font.BOLD, 24));
        lblJudulAntrian.setForeground(new Color(185, 190, 255));
        lblJudulAntrian.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        gbc.gridy = 0;
        panelNomor.add(lblJudulAntrian, gbc);

        // Nomor antrian — Sans-Serif Bold untuk visibilitas maksimal dengan Animasi Denyut
        labelantri2 = new JLabel("-", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                String txt = getText();
                int fs = Math.max(40, Math.min(300, Math.min(getWidth() * 50 / 100, (int) (getHeight() * 1.1))));
                Font f = new Font("Arial", Font.BOLD, fs);
                g2.setFont(f);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(txt)) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                
                // Terapkan animasi Pulse (Berdenyut)
                g2.translate(getWidth() / 2.0, getHeight() / 2.0);
                g2.scale(pulseScale, pulseScale);
                g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);

                // Bayangan / Outline Hitam tebal untuk kontras maksimal di TV
                g2.setColor(new Color(0, 0, 0, 200));
                g2.drawString(txt, tx + 6, ty + 6);
                g2.setColor(getForeground());
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
        };
        labelantri2.setFont(new Font("Arial", Font.BOLD, 160));
        labelantri2.setForeground(ACCENT_BLUE);
        labelantri2.setPreferredSize(new Dimension(340, 210));
        labelantri2.setMinimumSize(new Dimension(100, 60));
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.6;
        panelNomor.add(labelantri2, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        // Divider
        JSeparator sep1 = new JSeparator();
        sep1.setForeground(DIVIDER);
        sep1.setBackground(DIVIDER);
        gbc.gridy = 2;
        panelNomor.add(sep1, gbc);

        // Label "LOKET"
        JLabel lblJudulLoket = new JLabel("LOKET", SwingConstants.CENTER);
        lblJudulLoket.setFont(new Font("Arial", Font.BOLD, 24));
        lblJudulLoket.setForeground(new Color(255, 170, 220));
        lblJudulLoket.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
        gbc.gridy = 3;
        panelNomor.add(lblJudulLoket, gbc);

        // Nomor loket — Sans-Serif Bold
        labelLoket = new JLabel("-", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                String txt = getText();
                int fs = Math.max(36, Math.min(240, Math.min(getWidth() * 40 / 100, (int) (getHeight() * 1.05))));
                Font f = new Font("Arial", Font.BOLD, fs);
                g2.setFont(f);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(txt)) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                
                g2.translate(getWidth() / 2.0, getHeight() / 2.0);
                g2.scale(pulseScale, pulseScale);
                g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);

                g2.setColor(new Color(0, 0, 0, 200));
                g2.drawString(txt, tx + 5, ty + 5);
                g2.setColor(getForeground());
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
        };
        labelLoket.setFont(new Font("Arial", Font.BOLD, 130));
        labelLoket.setForeground(ACCENT_GOLD);
        labelLoket.setPreferredSize(new Dimension(340, 170));
        labelLoket.setMinimumSize(new Dimension(100, 50));
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.4;
        panelNomor.add(labelLoket, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        // Strip panggilan sebelumnya (loket lain) + sisa antrean
        panelRiwayat = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(DIVIDER);
                g2.fillRect(0, 0, w, 1);

                g2.setFont(new Font("Arial", Font.BOLD, 15));
                FontMetrics fm = g2.getFontMetrics();
                int sisa = sisaAntrean;
                String ts = sisa >= 0 ? "SISA ANTREAN: " + sisa : "";
                String judul = "PANGGILAN SEBELUMNYA";
                if (fm.stringWidth(judul) + fm.stringWidth(ts) + 16 > w) judul = "SEBELUMNYA";
                g2.setColor(TEXT_DIM);
                g2.drawString(judul, 2, 22);
                if (sisa >= 0) {
                    g2.setColor(ACCENT_GOLD);
                    g2.drawString(ts, w - fm.stringWidth(ts) - 2, 22);
                }

                List<String[]> isi = riwayatTampil;
                int top = 32, ch = h - top - 2;
                if (isi.isEmpty() || ch < 20) {
                    g2.setColor(new Color(120, 140, 170));
                    g2.setFont(new Font("Arial", Font.PLAIN, 14));
                    g2.drawString("Belum ada panggilan lain", 2, top + 22);
                    g2.dispose();
                    return;
                }
                int n = Math.min(isi.size(), w >= 560 ? 4 : 3);
                int gap = 10, cw = (w - gap * (n - 1)) / n;
                for (int i = 0; i < n; i++) {
                    int x = i * (cw + gap);
                    g2.setColor(new Color(255, 255, 255, 16));
                    g2.fillRoundRect(x, top, cw, ch, 14, 14);
                    g2.setColor(new Color(0, 150, 255, 110));
                    g2.drawRoundRect(x, top, cw - 1, ch - 1, 14, 14);

                    String nomor = isi.get(i)[0], loket = "LOKET " + isi.get(i)[1];
                    int fsN = Math.max(16, Math.min((int) (ch * 0.52), (int) (cw * 0.30)));
                    g2.setFont(new Font("Arial", Font.BOLD, fsN));
                    FontMetrics f1 = g2.getFontMetrics();
                    g2.setColor(TEXT_WHITE);
                    g2.drawString(nomor, x + (cw - f1.stringWidth(nomor)) / 2, top + (int) (ch * 0.58));

                    g2.setFont(new Font("Arial", Font.BOLD, Math.max(11, Math.min(16, ch / 5))));
                    FontMetrics f2 = g2.getFontMetrics();
                    g2.setColor(ACCENT_GOLD);
                    g2.drawString(loket, x + (cw - f2.stringWidth(loket)) / 2, top + ch - 10);
                }
                g2.dispose();
            }
        };
        panelRiwayat.setOpaque(false);
        panelRiwayat.setPreferredSize(new Dimension(340, 118));
        panelRiwayat.setMinimumSize(new Dimension(160, 70));
        JPanel wadahRiwayat = new JPanel(new BorderLayout());
        wadahRiwayat.setOpaque(false);
        wadahRiwayat.setBorder(BorderFactory.createEmptyBorder(0, 20, 14, 20));
        wadahRiwayat.add(panelRiwayat, BorderLayout.CENTER);
        panelAntrian.add(wadahRiwayat, BorderLayout.SOUTH);

        // JSplitPane: video kiri, antrian kanan — divider bisa digeser mouse
        JSplitPane splitCenter = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelVideo, panelAntrian);
        splitCenter.setDividerSize(6);
        splitCenter.setResizeWeight(0.65); // 65% video, 35% antrian saat pertama tampil
        splitCenter.setContinuousLayout(true);
        splitCenter.setBackground(BG_DARK);
        splitCenter.setBorder(null);
        // Hilangkan border default komponen JSplitPane
        splitCenter.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI() {
            @Override public javax.swing.plaf.basic.BasicSplitPaneDivider createDefaultDivider() {
                return new javax.swing.plaf.basic.BasicSplitPaneDivider(this) {
                    @Override public void paint(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setPaint(new GradientPaint(0, 0, ACCENT_BLUE, 0, getHeight(), ACCENT_PURPLE));
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.dispose();
                    }
                };
            }
        });
        panelCenter.add(splitCenter, BorderLayout.CENTER);
        DlgDisplay.getContentPane().add(panelCenter, BorderLayout.CENTER);

        // Panel bawah: running text
        Font fontRunText = FONT_RUNTEXT;
        panelRunText = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

                // Background gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(18, 10, 40), getWidth(), 0, new Color(10, 6, 28));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Garis atas — gradient biru → pink
                g2.setPaint(new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PINK));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(0, 0, getWidth(), 0);

                // Gambar teks running
                g2.setFont(fontRunText);
                int textH = g2.getFontMetrics().getAscent();
                int y = (getHeight() + textH) / 2 - 3;
                g2.setColor(TEXT_WHITE);
                g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
                g2.drawString(teksRunText, marqueeX, y);

                g2.dispose();
            }
        };
        panelRunText.setPreferredSize(new Dimension(100, 52));

        DlgDisplay.getContentPane().add(panelRunText, BorderLayout.SOUTH);

        // ── Form kontrol utama (panel operator) ──────────────────────────────
        //  JFrame (bukan JDialog) → punya tombol minimize & tampil di taskbar.
        //  Tema FlatLaf dipasang di main() (pasangTema) sebelum form dibuat.
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setTitle("Antrian Loket - Panel Operator");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent evt) {
                System.exit(0);
            }
        });

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(K_LATAR);

        // ── Header gelap (selaras dengan layar display) ─────────────────────
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, BG_HEADER, getWidth(), getHeight(), BG_DARK_2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setPaint(new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), 0, ACCENT_PINK));
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 14, 16));
        JLabel hKecil = new JLabel("SISTEM ANTRIAN LOKET");
        hKecil.setFont(new Font("Segoe UI", Font.BOLD, 11));
        hKecil.setForeground(ACCENT_BLUE);
        JLabel hBesar = new JLabel("Panel Operator");
        hBesar.setFont(new Font("Segoe UI", Font.BOLD, 20));
        hBesar.setForeground(Color.WHITE);
        JPanel hKiri = new JPanel(new GridLayout(2, 1));
        hKiri.setOpaque(false);
        hKiri.add(hKecil);
        hKiri.add(hBesar);
        header.add(hKiri, BorderLayout.WEST);
        lblKoneksiKontrol = new JLabel("●  Terhubung");
        lblKoneksiKontrol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblKoneksiKontrol.setForeground(new Color(80, 230, 160));
        header.add(lblKoneksiKontrol, BorderLayout.EAST);
        isi.add(header, BorderLayout.NORTH);

        JPanel badan = new JPanel();
        badan.setOpaque(false);
        badan.setLayout(new BoxLayout(badan, BoxLayout.Y_AXIS));
        badan.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        // ── Kartu 1: Panggilan ──────────────────────────────────────────────
        JPanel kPanggil = kartu();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        kPanggil.add(judulKartu("PANGGILAN"), c);

        // kiri: loket + nomor + statistik
        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setOpaque(false);
        GridBagConstraints k = new GridBagConstraints();
        k.insets = new Insets(3, 0, 3, 8); k.anchor = GridBagConstraints.WEST;
        k.gridx = 0; k.gridy = 0;
        kiri.add(teksKecil("Loket"), k);
        cmbloket = new JComboBox<>(new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9"});
        cmbloket.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cmbloket.setPreferredSize(new Dimension(70, 32));
        k.gridx = 1;
        kiri.add(cmbloket, k);
        k.gridx = 0; k.gridy = 1;
        kiri.add(teksKecil("Nomor"), k);
        Antrian = new JTextField("0");
        Antrian.setFont(new Font("Segoe UI", Font.BOLD, 15));
        Antrian.setHorizontalAlignment(SwingConstants.CENTER);
        Antrian.setPreferredSize(new Dimension(70, 32));
        Antrian.setToolTipText("Nomor yang diumumkan ulang saat tombol Ulangi ditekan");
        k.gridx = 1;
        kiri.add(Antrian, k);

        JPanel stat = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        stat.setOpaque(false);
        lblStatTotal = chip("Total -", new Color(232, 238, 246), K_TEKS);
        lblStatSisa = chip("Menunggu -", new Color(255, 243, 214), new Color(150, 100, 0));
        BtnReset1 = new JButton("⟳");
        BtnReset1.setToolTipText("Muat ulang statistik");
        BtnReset1.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
        BtnReset1.putClientProperty("JButton.buttonType", "borderless");
        BtnReset1.setMargin(new Insets(0, 6, 0, 6));
        BtnReset1.addActionListener(evt -> tampilkanStatistikAntrian());
        stat.add(lblStatTotal);
        stat.add(Box.createHorizontalStrut(6));
        stat.add(lblStatSisa);
        stat.add(BtnReset1);
        k.gridx = 0; k.gridy = 2; k.gridwidth = 2; k.insets = new Insets(8, 0, 0, 0);
        kiri.add(stat, k);

        c.gridy = 1; c.gridwidth = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 0, 0);
        kPanggil.add(kiri, c);

        // kanan: kartu gelap nomor yang sedang dipanggil
        JPanel panelDashboard = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, BG_CARD, getWidth(), getHeight(), BG_DARK_2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        panelDashboard.setOpaque(false);
        panelDashboard.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        panelDashboard.setPreferredSize(new Dimension(150, 112));
        JLabel lblDashTitle = new JLabel("SEDANG DIPANGGIL", SwingConstants.CENTER);
        lblDashTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblDashTitle.setForeground(TEXT_DIM);
        panelDashboard.add(lblDashTitle, BorderLayout.NORTH);
        lblDashboardAntrian = new JLabel("-", SwingConstants.CENTER);
        lblDashboardAntrian.setFont(new Font("Arial", Font.BOLD, 46));
        lblDashboardAntrian.setForeground(ACCENT_BLUE);
        panelDashboard.add(lblDashboardAntrian, BorderLayout.CENTER);
        lblDashboardLoket = new JLabel("Loket -", SwingConstants.CENTER);
        lblDashboardLoket.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDashboardLoket.setForeground(ACCENT_GOLD);
        panelDashboard.add(lblDashboardLoket, BorderLayout.SOUTH);
        c.gridx = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE; c.anchor = GridBagConstraints.NORTHEAST;
        kPanggil.add(panelDashboard, c);

        // tombol utama
        BtnNext = new JButton("Panggil Berikutnya      F1");
        BtnNext.setFont(new Font("Segoe UI", Font.BOLD, 15));
        BtnNext.setBackground(K_AKSEN);
        BtnNext.setForeground(Color.WHITE);
        BtnNext.setPreferredSize(new Dimension(100, 46));
        BtnNext.setToolTipText("Ambil & panggil nomor antrian berikutnya (F1)");
        BtnNext.addActionListener(evt -> BtnNextActionPerformed(evt));
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL; c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(12, 0, 0, 0);
        kPanggil.add(BtnNext, c);

        // tombol sekunder
        JPanel baris2 = new JPanel(new GridLayout(1, 3, 8, 0));
        baris2.setOpaque(false);
        BtnUlangi = tombolSekunder("Ulangi   F2", "Umumkan ulang nomor yang sedang dipanggil (F2)");
        BtnUlangi.addActionListener(evt -> BtnUlangiActionPerformed(evt));
        BtnStop = tombolSekunder("Stop   F3", "Hentikan pengulangan suara loket ini (F3)");
        BtnStop.addActionListener(evt -> BtnStopActionPerformed(evt));
        BtnReset = tombolSekunder("Reset   F4", "Kosongkan panggilan loket ini dari layar (F4)");
        BtnReset.setForeground(new Color(190, 50, 50));
        BtnReset.addActionListener(evt -> BtnResetActionPerformed(evt));
        baris2.add(BtnUlangi);
        baris2.add(BtnStop);
        baris2.add(BtnReset);
        c.gridy = 3; c.insets = new Insets(8, 0, 0, 0);
        kPanggil.add(baris2, c);

        lblStatus = new JLabel("Siap.");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(K_REDUP);
        c.gridy = 4; c.insets = new Insets(10, 2, 0, 0);
        kPanggil.add(lblStatus, c);
        badan.add(kPanggil);
        badan.add(Box.createVerticalStrut(10));

        // ── Kartu 2: Display & media ────────────────────────────────────────
        JPanel kMedia = kartu();
        GridBagConstraints m = new GridBagConstraints();
        m.gridx = 0; m.gridy = 0; m.gridwidth = 3; m.anchor = GridBagConstraints.WEST;
        m.fill = GridBagConstraints.HORIZONTAL; m.weightx = 1;
        kMedia.add(judulKartu("DISPLAY & MEDIA"), m);

        label3 = teksKecil("Monitor");
        comboBox1 = new JComboBox<>();
        isiDaftarMonitor();
        m.gridy = 1; m.gridwidth = 1; m.weightx = 0; m.insets = new Insets(8, 0, 0, 10);
        kMedia.add(label3, m);
        m.gridx = 1; m.gridwidth = 2; m.weightx = 1; m.insets = new Insets(8, 0, 0, 0);
        kMedia.add(comboBox1, m);

        rbLokal = new JRadioButton("Video lokal");
        rbLokal.setOpaque(false);
        rbLokal.setSelected(true);
        rbDatabase = new JRadioButton("Gambar iklan (database)");
        rbDatabase.setOpaque(false);
        ButtonGroup bgSumber = new ButtonGroup();
        bgSumber.add(rbLokal);
        bgSumber.add(rbDatabase);
        JPanel pSumber = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pSumber.setOpaque(false);
        pSumber.add(rbLokal);
        pSumber.add(Box.createHorizontalStrut(14));
        pSumber.add(rbDatabase);
        m.gridx = 0; m.gridy = 2; m.gridwidth = 1; m.weightx = 0; m.insets = new Insets(8, 0, 0, 10);
        kMedia.add(teksKecil("Sumber"), m);
        m.gridx = 1; m.gridwidth = 2; m.weightx = 1; m.insets = new Insets(8, 0, 0, 0);
        kMedia.add(pSumber, m);

        lblInfoSumber = new JLabel("Video dari folder ./video/ akan diputar berulang");
        lblInfoSumber.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfoSumber.setForeground(K_REDUP);
        m.gridy = 3; m.insets = new Insets(0, 4, 0, 0);
        kMedia.add(lblInfoSumber, m);
        rbLokal.addItemListener(e -> { perbaruiInfoSumber(); simpanPengaturan(); });
        rbDatabase.addItemListener(e -> { perbaruiInfoSumber(); simpanPengaturan(); });

        JLabel lblVolPersen = teksKecil("80%");
        sliderVolume = new JSlider(0, 100, 80);
        sliderVolume.setOpaque(false);
        sliderVolume.addChangeListener(e -> {
            int vol = sliderVolume.getValue();
            lblVolPersen.setText(vol + "%");
            terapkanVolume(vol / 100.0);
            if (!sliderVolume.getValueIsAdjusting()) simpanPengaturan();
        });
        m.gridx = 0; m.gridy = 4; m.gridwidth = 1; m.weightx = 0; m.insets = new Insets(8, 0, 0, 10);
        kMedia.add(teksKecil("Vol. video"), m);
        m.gridx = 1; m.weightx = 1; m.insets = new Insets(8, 0, 0, 6);
        kMedia.add(sliderVolume, m);
        m.gridx = 2; m.weightx = 0; m.insets = new Insets(8, 0, 0, 0);
        kMedia.add(lblVolPersen, m);

        JLabel lblVolSuaraPersen = teksKecil("80%");
        sliderVolumeSuara = new JSlider(0, 100, 80);
        sliderVolumeSuara.setOpaque(false);
        sliderVolumeSuara.addChangeListener(e -> {
            int vol = sliderVolumeSuara.getValue();
            lblVolSuaraPersen.setText(vol + "%");
            volumeSuara = vol / 100.0;
            if (!sliderVolumeSuara.getValueIsAdjusting()) simpanPengaturan();
        });
        m.gridx = 0; m.gridy = 5; m.insets = new Insets(4, 0, 0, 10);
        kMedia.add(teksKecil("Vol. suara"), m);
        m.gridx = 1; m.weightx = 1; m.insets = new Insets(4, 0, 0, 6);
        kMedia.add(sliderVolumeSuara, m);
        m.gridx = 2; m.weightx = 0; m.insets = new Insets(4, 0, 0, 0);
        kMedia.add(lblVolSuaraPersen, m);

        chkAutoDisplay = new JCheckBox("Tampil otomatis saat dibuka");
        chkAutoDisplay.setOpaque(false);
        chkAutoDisplay.setToolTipText("Display langsung tampil di monitor tersimpan saat aplikasi dijalankan");
        chkAutoDisplay.addItemListener(e -> simpanPengaturan());
        BtnTerapkan = tombolSekunder("Terapkan", "Ganti sumber media saat display sedang tampil");
        BtnTerapkan.addActionListener(evt -> terapkanSumberMedia());
        m.gridx = 0; m.gridy = 6; m.gridwidth = 2; m.weightx = 1; m.insets = new Insets(10, 0, 0, 0);
        kMedia.add(chkAutoDisplay, m);
        m.gridx = 2; m.gridwidth = 1; m.weightx = 0; m.fill = GridBagConstraints.NONE;
        m.anchor = GridBagConstraints.EAST;
        kMedia.add(BtnTerapkan, m);
        badan.add(kMedia);

        comboBox1.addActionListener(e -> simpanPengaturan());
        cmbloket.addActionListener(e -> simpanPengaturan());
        isi.add(badan, BorderLayout.CENTER);

        // ── Footer: kendali layar display ───────────────────────────────────
        JPanel kaki = new JPanel(new BorderLayout());
        kaki.setOpaque(false);
        kaki.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        JPanel kakiKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kakiKiri.setOpaque(false);
        BtnDisplay = new JButton("Tampilkan Display");
        BtnDisplay.setFont(new Font("Segoe UI", Font.BOLD, 13));
        BtnDisplay.setBackground(K_HIJAU);
        BtnDisplay.setForeground(Color.WHITE);
        BtnDisplay.setMnemonic('D');
        BtnDisplay.setToolTipText("Tampilkan layar antrean di monitor terpilih (Alt+D)");
        BtnDisplay.addActionListener(evt -> BtnDisplayActionPerformed(evt));
        BtnStopDisplay = tombolSekunder("Tutup Display", "Tutup layar antrean (Ctrl+Shift+X di layar display)");
        BtnStopDisplay.setEnabled(false);
        BtnStopDisplay.addActionListener(evt -> BtnStopDisplayActionPerformed());
        kakiKiri.add(BtnDisplay);
        kakiKiri.add(Box.createHorizontalStrut(8));
        kakiKiri.add(BtnStopDisplay);
        BtnKeluar = new JButton("Keluar");
        BtnKeluar.putClientProperty("JButton.buttonType", "borderless");
        BtnKeluar.setForeground(new Color(190, 50, 50));
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setToolTipText("Tutup aplikasi (Alt+K)");
        BtnKeluar.addActionListener(evt -> BtnKeluarActionPerformed(evt));
        kaki.add(kakiKiri, BorderLayout.WEST);
        kaki.add(BtnKeluar, BorderLayout.EAST);
        isi.add(kaki, BorderLayout.SOUTH);

        setContentPane(isi);
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setLocationRelativeTo(null);
    }

    // ── Palet & pembuat komponen panel operator ──────────────────────────────
    private static final Color K_LATAR = new Color(238, 242, 247);
    private static final Color K_GARIS = new Color(218, 225, 234);
    private static final Color K_TEKS  = new Color(31, 45, 61);
    private static final Color K_REDUP = new Color(105, 120, 138);
    private static final Color K_AKSEN = new Color(10, 124, 193);
    private static final Color K_HIJAU = new Color(22, 150, 100);

    /** Kartu putih bersudut bulat dengan GridBagLayout. */
    private static JPanel kartu() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(K_GARIS);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private static JLabel judulKartu(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(K_REDUP);
        return l;
    }

    private static JLabel teksKecil(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(K_TEKS);
        return l;
    }

    private static JLabel chip(String teks, Color latar, Color warna) {
        JLabel l = new JLabel(teks) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(latar);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(warna);
        l.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return l;
    }

    private static JButton tombolSekunder(String teks, String tip) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setToolTipText(tip);
        b.setMargin(new Insets(6, 8, 6, 8));
        return b;
    }

    /** Tema FlatLaf (modern, tombol minimize/maximize di title bar). Panggil sebelum form dibuat. */
    public static void pasangTema() {
        try {
            UIManager.put("defaultFont", new javax.swing.plaf.FontUIResource("Segoe UI", Font.PLAIN, 13));
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("CheckBox.arc", 6);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("TitlePane.menuBarEmbedded", false);
            UIManager.put("TitlePane.unifiedBackground", false); // bawaan true → title bar ikut warna isi (teks putih tak terbaca)
            UIManager.put("TitlePane.background", new Color(10, 20, 40));
            UIManager.put("TitlePane.inactiveBackground", new Color(20, 30, 55));
            UIManager.put("TitlePane.foreground", Color.WHITE);
            UIManager.put("TitlePane.inactiveForeground", new Color(170, 185, 210));
            UIManager.put("Component.accentColor", K_AKSEN);
            UIManager.put("Slider.thumbColor", K_AKSEN);
            UIManager.put("Slider.trackValueColor", K_AKSEN);
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Throwable t) {
            System.out.println("Tema FlatLaf tidak tersedia, pakai tampilan bawaan: " + t);
        }
    }

    private void BtnDisplayActionPerformed(ActionEvent evt) {
        try {
            // Jika display sudah terbuka dan media sedang berjalan → tampilkan notif
            if (DlgDisplay.isVisible() && (timerSlideshowDB != null || jfxPanel != null)) {
                JOptionPane.showMessageDialog(this,
                    "Display sudah aktif dan media sedang berjalan.\n\n" +
                    "Untuk mengganti sumber media, gunakan tombol  [ Terapkan ]\n" +
                    "setelah memilih sumber yang diinginkan.",
                    "Display Sudah Aktif", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int selectedDisplay = comboBox1.getSelectedIndex();
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] screens = ge.getScreenDevices();

            if (selectedDisplay >= 0 && selectedDisplay < screens.length) {

                isDisplay = true;
                isTampil();

                // Kunci aplikasi dalam Mode Kiosk (True Fullscreen)
                screens[selectedDisplay].setFullScreenWindow(DlgDisplay);
                // Satu monitor: jangan selalu di atas agar form kontrol bisa dijangkau (Alt+Tab).
                // Tutup display dari keyboard: Ctrl+Shift+X
                DlgDisplay.setAlwaysOnTop(screens.length > 1);

                setTanggalJam();

                if (!jam2Aktif && isDisplay) {
                    jam2();
                }

                DlgDisplay.setVisible(true);
                BtnDisplay.setEnabled(false);
                BtnStopDisplay.setEnabled(true);
                mulaiMedia();

            } else {
                JOptionPane.showMessageDialog(this, "Display tidak tersedia.");
            }
        } catch (Exception e) {
            System.out.println("Error Display: " + e);
        }
    }

    private void BtnStopDisplayActionPerformed() {
        stopVideo();
        DlgDisplay.setVisible(false);
        isDisplay = false;
        
        // Hapus status full screen jika ada
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] screens = ge.getScreenDevices();
        int selectedDisplay = comboBox1.getSelectedIndex();
        if (selectedDisplay >= 0 && selectedDisplay < screens.length) {
             screens[selectedDisplay].setFullScreenWindow(null);
        }
        
        BtnDisplay.setEnabled(true);
        BtnStopDisplay.setEnabled(false);
        System.out.println("Display ditutup.");
    }

    private void BtnKeluarActionPerformed(ActionEvent evt) {
        stopVideo();
        if (threadPemanggilan != null && threadPemanggilan.isAlive()) {
            threadPemanggilan.interrupt();
        }
        System.exit(0);
    }

    private String loketTerpilih() {
        Object o = cmbloket.getSelectedItem();
        return o == null ? "" : o.toString().trim();
    }

    private void setTombolOperator(boolean aktif) {
        BtnNext.setEnabled(aktif);
        BtnStop.setEnabled(aktif);
        BtnReset.setEnabled(aktif);
        BtnUlangi.setEnabled(aktif);
    }

    /**
     * Jalankan pekerjaan database operator di thread latar (form tidak beku).
     * kerja mengembalikan Runnable yang dijalankan di thread UI bila sukses.
     * Bila gagal: pesan jelas ke operator + coba sambung ulang koneksi.
     */
    private void jalankanOperator(String aksi, java.util.concurrent.Callable<Runnable> kerja) {
        setTombolOperator(false);
        new SwingWorker<Runnable, Void>() {
            @Override
            protected Runnable doInBackground() throws Exception {
                try {
                    return kerja.call();
                } catch (SQLException e) {
                    setStatusKoneksi(false);
                    cobaSambungUlang();
                    throw e;
                }
            }

            @Override
            protected void done() {
                setTombolOperator(true);
                try {
                    Runnable ui = get();
                    setStatusKoneksi(true);
                    if (ui != null) ui.run();
                } catch (Exception e) {
                    Throwable c = (e instanceof java.util.concurrent.ExecutionException && e.getCause() != null)
                            ? e.getCause() : e;
                    System.out.println("Error " + aksi + ": " + c);
                    status("Gagal " + aksi + ".", true);
                    JOptionPane.showMessageDialog(DlgAntrian.this,
                            "Gagal " + aksi + ":\n" + c.getMessage()
                            + "\n\nPeriksa jaringan/database, lalu coba lagi.",
                            "Gagal", JOptionPane.ERROR_MESSAGE);
                }
                tampilkanStatistikAntrian();
            }
        }.execute();
    }

    private void BtnResetActionPerformed(ActionEvent evt) {
        String loket = loketTerpilih();
        if (loket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih loket terlebih dahulu!");
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Kosongkan panggilan loket " + loket + " dari layar display?",
                "Reset Loket", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        jalankanOperator("reset loket " + loket, () -> {
            try (PreparedStatement ps = koneksi.prepareStatement("DELETE FROM antriloket WHERE loket=?")) {
                ps.setString(1, loket);
                ps.executeUpdate();
            }
            return () -> {
                Antrian.setText("0");
                labelantri2.setText("-");
                labelLoket.setText("-");
                if (lblDashboardAntrian != null) lblDashboardAntrian.setText("-");
                if (lblDashboardLoket != null) lblDashboardLoket.setText("Loket -");
                status("Loket " + loket + " direset.", false);
            };
        });
    }

    private void BtnUlangiActionPerformed(ActionEvent evt) {
        String loket = loketTerpilih();
        String antrian = Antrian.getText().trim();
        if (loket.isEmpty() || antrian.isEmpty() || "0".equals(antrian)) {
            JOptionPane.showMessageDialog(this, "Loket dan Antrian tidak boleh kosong!");
            return;
        }
        // Hapus + simpan ulang → waktu_input baru → display mengumumkan lagi
        jalankanOperator("mengulang panggilan", () -> {
            try (PreparedStatement ps = koneksi.prepareStatement("DELETE FROM antriloket WHERE loket=?")) {
                ps.setString(1, loket);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "INSERT INTO antriloket (loket, antrian, waktu_input) VALUES (?, ?, CURRENT_TIMESTAMP)")) {
                ps.setString(1, loket);
                ps.setString(2, antrian);
                ps.executeUpdate();
            }
            return () -> status("Nomor " + antrian + " diumumkan ulang di loket " + loket + ".", false);
        });
    }

    private void BtnStopActionPerformed(ActionEvent evt) {
        String loket = loketTerpilih();
        if (loket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih loket terlebih dahulu!");
            return;
        }
        // Baris loket dihapus → pemanggil membatalkan pengulangan yang tertunda (≤2 detik)
        jalankanOperator("menghentikan loket " + loket, () -> {
            try (PreparedStatement ps = koneksi.prepareStatement("DELETE FROM antriloket WHERE loket=?")) {
                ps.setString(1, loket);
                ps.executeUpdate();
            }
            return () -> status("Loket " + loket + " dihentikan (pengulangan suara dibatalkan).", false);
        });
    }

    private void BtnNextActionPerformed(ActionEvent evt) {
        String loket = loketTerpilih();
        if (loket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih loket terlebih dahulu!");
            return;
        }
        jalankanOperator("memanggil antrian berikutnya", () -> {
            String nomor = ambilNomorBerikutnya(loket);
            if (nomor == null) {
                return () -> {
                    Toolkit.getDefaultToolkit().beep();
                    status("Tidak ada antrian berikutnya yang menunggu.", true);
                };
            }
            final String tampil = nomor.replaceFirst("^0+(?!$)", "");
            // Tampilan & suara di layar display diurus thread pemanggil (polling antriloket)
            return () -> {
                Antrian.setText(tampil);
                if (lblDashboardAntrian != null) lblDashboardAntrian.setText(tampil);
                if (lblDashboardLoket != null) lblDashboardLoket.setText("Loket " + loket);
                status("Loket " + loket + " memanggil nomor " + tampil + ".", false);
            };
        });
    }

    /**
     * Ambil nomor 'belum' terkecil hari ini dan tandai 'dipanggil' secara aman.
     * UPDATE ... AND status='belum' hanya berhasil untuk satu loket; bila loket lain
     * lebih dulu mengambil nomor yang sama (affected=0), coba nomor berikutnya.
     * @return nomor yang didapat, atau null bila antrean habis.
     */
    private String ambilNomorBerikutnya(String loket) throws SQLException {
        for (int coba = 0; coba < 5; coba++) {
            String nomor = null;
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "SELECT nomor FROM antriloketcetak WHERE status='belum' AND tanggal=CURRENT_DATE "
                    + "ORDER BY LENGTH(nomor), nomor LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) nomor = rs.getString("nomor");
            }
            if (nomor == null) return null;

            int diubah;
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "UPDATE antriloketcetak SET status='dipanggil', jam_panggil=current_time() "
                    + "WHERE nomor=? AND status='belum' AND tanggal=CURRENT_DATE")) {
                ps.setString(1, nomor);
                diubah = ps.executeUpdate();
            }
            if (diubah != 1) {
                System.out.println("Nomor " + nomor + " sudah diambil loket lain, coba nomor berikutnya");
                continue;
            }
            try (PreparedStatement ps = koneksi.prepareStatement("DELETE FROM antriloket WHERE loket=?")) {
                ps.setString(1, loket);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "INSERT INTO antriloket (loket, antrian, waktu_input) VALUES (?, ?, CURRENT_TIMESTAMP)")) {
                ps.setString(1, loket);
                ps.setString(2, nomor);
                ps.executeUpdate();
            }
            return nomor;
        }
        throw new SQLException("Nomor antrian terus bentrok dengan loket lain, silakan coba lagi.");
    }

    // ── Animasi flash & pulse saat antrian dipanggil ──────────────────────────
    private void animasiPanggil() {
        if (timerAnimasi != null) timerAnimasi.stop(); // cegah timer animasi bertumpuk
        Timer flashTimer = new Timer(30, null); // 30ms = ~33fps (Sangat halus)
        timerAnimasi = flashTimer;
        final long startTime = System.currentTimeMillis();
        
        flashTimer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed > 4000) { // Berjalan selama 4 detik
                ((Timer) e.getSource()).stop();
                pulseScale = 1.0f; // Kembalikan ukuran normal
                labelantri2.setForeground(ACCENT_BLUE);
                labelLoket.setForeground(ACCENT_GOLD);
            } else {
                // Efek scale sinus (berdenyut membesar hingga 12%)
                pulseScale = 1.0f + 0.12f * (float) Math.abs(Math.sin(elapsed / 150.0));
                
                // Warnanya menyala menjadi putih saat teks membesar
                if (Math.sin(elapsed / 150.0) > 0.5) {
                    labelantri2.setForeground(Color.WHITE);
                    labelLoket.setForeground(Color.WHITE);
                } else {
                    labelantri2.setForeground(ACCENT_BLUE);
                    labelLoket.setForeground(ACCENT_GOLD);
                }
            }
            labelantri2.repaint();
            labelLoket.repaint();
        });
        flashTimer.start();
    }

    // ── Running text ticker (scroll kanan → kiri) ────────────────────────────
    //  Gerak berbasis waktu (px/detik) sehingga kecepatan tetap walau timer tersendat.
    //  Bug lama: paint() mereset posisi ke kanan begitu x < 0 → teks panjang tak pernah terbaca utuh.
    @Override
    public void actionPerformed(ActionEvent e) {
        if (panelRunText == null || !DlgDisplay.isVisible()) {
            marqueeTerakhir = 0;
            return;
        }
        int lebarPanel = panelRunText.getWidth();
        if (lebarPanel <= 0) return;
        long now = System.nanoTime();
        float dt = marqueeTerakhir == 0 ? 0f : (now - marqueeTerakhir) / 1_000_000_000f;
        marqueeTerakhir = now;
        if (dt > 0.1f) dt = 0.1f; // setelah jeda panjang jangan melompat jauh
        if (!marqueeSiap) {
            marqueeX = lebarPanel;
            marqueeSiap = true;
        }
        if (lebarTeksRun < 0) {
            lebarTeksRun = panelRunText.getFontMetrics(FONT_RUNTEXT).stringWidth(teksRunText);
        }
        marqueeX -= KECEPATAN_RUNTEXT * dt;
        if (marqueeX < -lebarTeksRun) {
            marqueeX = lebarPanel; // teks sudah keluar penuh di kiri → mulai lagi dari kanan
        }
        panelRunText.repaint();
    }

    // ── Isi data dari DB (runtext / nama RS) ─────────────────────────────────
    //  Semua baris runtext dengan aktifkan='Yes' digabung; dibaca ulang tiap 5 menit
    //  sehingga perubahan teks di SIMRS tampil tanpa restart.
    private void isTampil() {
        if (timerRuntext == null) {
            timerRuntext = new Timer(5 * 60 * 1000, e -> isTampil());
            timerRuntext.start();
        }
        new Thread(() -> {
            ambilNamaRS();
            StringBuilder sb = new StringBuilder();
            boolean ok = false;
            try (java.sql.Statement st = koneksi.createStatement();
                 ResultSet rs = st.executeQuery("SELECT teks FROM runtext WHERE aktifkan='Yes'")) {
                while (rs.next()) {
                    String t = rs.getString("teks");
                    if (t == null || t.trim().isEmpty()) continue;
                    if (sb.length() > 0) sb.append("        •        ");
                    sb.append(t.trim().replaceAll("\\s+", " "));
                }
                ok = true;
            } catch (SQLException e) {
                System.out.println("Error runtext: " + e.getMessage());
            }
            if (!ok) return; // DB gagal: pertahankan teks lama
            final String baru = (sb.length() == 0
                    ? "Selamat Datang - Silakan Tunggu Antrian Anda"
                    : sb.toString()) + "                ";
            SwingUtilities.invokeLater(() -> {
                if (baru.equals(teksRunText)) return; // sama: jangan ulang dari kanan
                teksRunText = baru;
                lebarTeksRun = -1;
                marqueeSiap = false;
            });
        }, "muat-runtext").start();
    }

    // ── Tampilkan iklan gambar dari tabel runtext ─────────────────────────────
    private void tampilkanIklanDatabase() {
        if (timerSlideshowDB != null) { timerSlideshowDB.stop(); timerSlideshowDB = null; }
        gambarDB.clear();
        idxGambarDB = 0;

        new Thread(() -> {
            try {
                // Gunakan getBytes() langsung — lebih kompatibel dari getBlob() di semua JDBC driver
                // Ambil semua baris, tidak filter aktifkan agar tidak ada yang terlewat
                String sql = "SELECT gambar FROM runtext WHERE gambar IS NOT NULL";
                try (PreparedStatement ps = koneksi.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        byte[] data = rs.getBytes("gambar");
                        if (data != null && data.length > 0) {
                            gambarDB.add(data);
                            System.out.println("Gambar DB dimuat: " + data.length + " bytes");
                        }
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error SQL gambar DB: " + e.getMessage());
                e.printStackTrace();
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(DlgAntrian.this,
                        "Gagal membaca gambar dari database:\n" + e.getMessage(),
                        "Error DB", JOptionPane.ERROR_MESSAGE));
                return;
            }

            System.out.println("Total gambar dari DB: " + gambarDB.size());

            if (gambarDB.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    bersihkanPanelVideo();
                    JLabel lbl = new JLabel(
                        "<html><center><br><span style='color:#6688aa;font-size:14pt;'>" +
                        "Tidak ada gambar iklan di tabel runtext</span></center></html>",
                        SwingConstants.CENTER);
                    lbl.setOpaque(true); lbl.setBackground(Color.BLACK);
                    panelVideo.add(lbl, BorderLayout.CENTER);
                    panelVideo.revalidate(); panelVideo.repaint();
                });
                return;
            }

            // Buat ImageIcon dari byte[] — mendukung GIF animasi, JPEG, PNG
            final List<ImageIcon> icons = new java.util.ArrayList<>();
            for (byte[] data : gambarDB) {
                ImageIcon ic = new ImageIcon(data);
                // Tunggu sampai gambar selesai dimuat
                MediaTracker mt = new MediaTracker(new java.awt.Canvas());
                mt.addImage(ic.getImage(), 0);
                try { mt.waitForID(0); } catch (InterruptedException ignored) {}
                if (ic.getIconWidth() > 0) {
                    icons.add(ic);
                    System.out.println("ImageIcon OK: " + ic.getIconWidth() + "x" + ic.getIconHeight());
                } else {
                    System.out.println("ImageIcon gagal dimuat (format tidak dikenal)");
                }
            }

            if (icons.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    bersihkanPanelVideo();
                    JLabel lbl = new JLabel(
                        "<html><center><br><span style='color:#aa6655;font-size:14pt;'>" +
                        "Format gambar tidak didukung (harus JPEG/PNG/GIF)</span></center></html>",
                        SwingConstants.CENTER);
                    lbl.setOpaque(true); lbl.setBackground(Color.BLACK);
                    panelVideo.add(lbl, BorderLayout.CENTER);
                    panelVideo.revalidate(); panelVideo.repaint();
                });
                return;
            }

            SwingUtilities.invokeLater(() -> {
                bersihkanPanelVideo();

                // JPanel custom: gambar di-draw dengan ImageObserver = this
                // → GIF animasi berjalan karena imageUpdate() memicu repaint setiap frame
                JPanel pnlGambar = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (icons.isEmpty()) return;
                        ImageIcon ic = icons.get(idxGambarDB % icons.size());
                        int iw = ic.getIconWidth();
                        int ih = ic.getIconHeight();
                        if (iw <= 0 || ih <= 0) return;

                        int pw = getWidth(), ph = getHeight();
                        double s = Math.min((double) pw / iw, (double) ph / ih);
                        int dw = (int)(iw * s);
                        int dh = (int)(ih * s);
                        int dx = (pw - dw) / 2;
                        int dy = (ph - dh) / 2;

                        g.setColor(Color.BLACK);
                        g.fillRect(0, 0, pw, ph);
                        // 'this' sebagai ImageObserver → GIF animasi berjalan otomatis
                        g.drawImage(ic.getImage(), dx, dy, dw, dh, this);
                    }
                };
                pnlGambar.setBackground(Color.BLACK);
                pnlGambar.setOpaque(true);
                panelVideo.add(pnlGambar, BorderLayout.CENTER);
                panelVideo.revalidate();
                panelVideo.repaint();

                System.out.println("Menampilkan " + icons.size() + " gambar (GIF animasi didukung).");

                if (icons.size() > 1) {
                    timerSlideshowDB = new Timer(5000, ev -> {
                        idxGambarDB = (idxGambarDB + 1) % icons.size();
                        pnlGambar.repaint();
                    });
                    timerSlideshowDB.start();
                    System.out.println("Slideshow " + icons.size() + " gambar, interval 5 detik.");
                }
            });
        }, "db-iklan-thread").start();
    }

    /** Bersihkan panelVideo dari semua komponen dan hentikan JavaFX jika aktif */
    private void bersihkanPanelVideo() {
        if (jfxPanel != null) {
            final PemutarFx p = pemutar;
            pemutar = null;
            jfxPanel  = null;
            if (p != null) Platform.runLater(p::hentikan);
        }
        panelVideo.removeAll();
        panelVideo.revalidate();
        panelVideo.repaint();
    }

    private void ambilNamaRS() {
        try (PreparedStatement ps = koneksi.prepareStatement(
                "SELECT nama_instansi, alamat_instansi FROM setting LIMIT 1")) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String nama = rs.getString("nama_instansi");
                if (nama != null && !nama.trim().isEmpty()) {
                    SwingUtilities.invokeLater(() -> {
                        if (lblNamaRSRef != null) lblNamaRSRef.setText(nama.toUpperCase());
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Info: tabel setting tidak ditemukan - " + e.getMessage());
            // Fallback: nama default
            if (lblNamaRSRef != null) {
                SwingUtilities.invokeLater(() -> lblNamaRSRef.setText("RUMAH SAKIT"));
            }
        }
    }

    // ── Video Player (JavaFX MediaPlayer + MediaView) ─────────────────────────
    // Satu MediaPlayer BARU per klip (yang lama di-dispose) agar sumber daya native tidak
    // menumpuk saat display menyala berhari-hari. Pengawas (watchdog) di sisi Java memantau
    // kemajuan waktu putar; bila macet >12 detik klip dilewati. Event 'ended' yang tidak
    // terpicu (bug klasik WebView/JavaFX) juga tertangani karena posisi berhenti bergerak.
    private static final String[] EKSTENSI_VIDEO = {".mp4", ".m4v", ".flv", ".avi", ".mkv", ".mov"};

    private static List<File> pindaiFolderVideo() {
        List<File> hasil = new ArrayList<>();
        File[] files = new File("./video").listFiles();
        if (files != null) {
            for (File f : files) {
                if (!f.isFile()) continue;
                String n = f.getName().toLowerCase();
                for (String e : EKSTENSI_VIDEO) {
                    if (n.endsWith(e)) { hasil.add(f); break; }
                }
            }
            hasil.sort(java.util.Comparator.comparing(f -> f.getName().toLowerCase()));
        }
        return hasil;
    }

    /** Periksa header MP4 di latar; video berisiko macet (gambar beku, suara jalan) dilaporkan. */
    private void laporkanVideoBerisiko(List<File> daftar) {
        final List<File> salinan = new ArrayList<>(daftar);
        new Thread(() -> {
            List<String> nama = new ArrayList<>();
            for (File f : salinan) {
                List<String> w = CekVideo.periksa(f);
                if (w.isEmpty()) continue;
                nama.add(f.getName());
                System.out.println("PERINGATAN video " + f.getName() + " -> " + String.join("; ", w)
                        + "  (saran: konversi dgn tools\\konversi_video.bat)");
            }
            if (!nama.isEmpty()) {
                SwingUtilities.invokeLater(() -> status(nama.size() + " video berisiko macet: "
                        + String.join(", ", nama) + " (lihat console)", true));
            }
        }, "cek-video").start();
    }

    private void inisialisasiVideoPlayer() {
        List<File> awal = pindaiFolderVideo();
        if (awal.isEmpty()) {
            System.out.println("INFO: Tidak ada video di folder ./video/");
            return;
        }
        System.out.println("INFO: Ditemukan " + awal.size() + " video di folder ./video/");
        laporkanVideoBerisiko(awal);

        // Cegah JavaFX shutdown saat JFXPanel dicopot dari Swing hierarchy
        Platform.setImplicitExit(false);

        jfxPanel = new JFXPanel();
        panelVideo.removeAll();
        panelVideo.add(jfxPanel, BorderLayout.CENTER);
        panelVideo.revalidate();
        panelVideo.repaint();

        final JFXPanel panelRef = jfxPanel;
        final PemutarFx p = new PemutarFx(awal);
        pemutar = p;
        Platform.runLater(() -> {
            try {
                p.mulai(panelRef);
            } catch (Exception e) {
                System.out.println("Pemutar video error: " + e);
                e.printStackTrace();
            }
        });
    }

    /** Seluruh state pemutar dipakai HANYA di thread JavaFX. */
    private class PemutarFx {
        private final List<File> daftar = new ArrayList<>();
        private boolean aktif = true;
        private JFXPanel panel;
        private javafx.scene.media.MediaPlayer player;
        private javafx.scene.media.MediaView view, latar;
        private StackPane root;
        private javafx.scene.control.Label lblSisa, lblPesan;
        private javafx.animation.Timeline pengawas, pemulih;
        private int idx = 0, gagalBeruntun = 0;
        private double posTerakhir = -1;
        private long waktuProgres = 0;
        // Deteksi "gambar beku, suara jalan": cuplikan kecil MediaView dibandingkan tiap 2 detik
        private long hashGambar = 0;
        private double posGambarBerubah = 0;  // posisi audio (ms) saat gambar terakhir berubah
        private int pemulihanBeku = 0;
        private int idxDicobaUlang = -1;  // klip yang sudah dicoba buka ulang setelah error
        private int detakPengawas = 0;
        private static final double BATAS_BEKU_MS = 10_000;
        private String teksSisa = "";

        PemutarFx(List<File> awal) { daftar.addAll(awal); }

        void mulai(JFXPanel panelRef) {
            panel = panelRef;

            lblSisa = new javafx.scene.control.Label();
            lblSisa.setVisible(false);
            lblSisa.setStyle("-fx-text-fill:white;-fx-font-size:14px;-fx-font-weight:bold;"
                    + "-fx-background-color:rgba(10,6,28,0.72);-fx-border-color:#b060e0;"
                    + "-fx-border-width:1.5;-fx-border-radius:20;-fx-background-radius:20;"
                    + "-fx-padding:4 14 4 14;");
            StackPane.setAlignment(lblSisa, javafx.geometry.Pos.BOTTOM_RIGHT);
            StackPane.setMargin(lblSisa, new javafx.geometry.Insets(0, 16, 14, 0));

            lblPesan = new javafx.scene.control.Label();
            lblPesan.setVisible(false);
            lblPesan.setWrapText(true);
            lblPesan.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
            lblPesan.setStyle("-fx-text-fill:#ff8080;-fx-font-size:16px;-fx-alignment:center;");

            root = new StackPane(lblSisa, lblPesan);
            javafx.scene.shape.Rectangle klip = new javafx.scene.shape.Rectangle();
            klip.widthProperty().bind(root.widthProperty());
            klip.heightProperty().bind(root.heightProperty());
            root.setClip(klip);
            root.widthProperty().addListener((o, a, b) -> aturLatar());
            root.heightProperty().addListener((o, a, b) -> aturLatar());
            root.setStyle("-fx-background-color:black;");
            pasangViewBaru();
            panel.setScene(new Scene(root, javafx.scene.paint.Color.BLACK));

            pengawas = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                    javafx.util.Duration.seconds(1), e -> periksa()));
            pengawas.setCycleCount(javafx.animation.Animation.INDEFINITE);
            pengawas.play();

            putar(0);
        }

        void putar(int i) {
            if (!aktif) return;
            buang();
            if (daftar.isEmpty()) {
                tampilPesan("Tidak ada video di folder ./video\nMenunggu file video...");
                jadwalPulih();
                return;
            }
            idx = ((i % daftar.size()) + daftar.size()) % daftar.size();
            File f = daftar.get(idx);
            try {
                final javafx.scene.media.Media media = new javafx.scene.media.Media(f.toURI().toString());
                final javafx.scene.media.MediaPlayer p = new javafx.scene.media.MediaPlayer(media);
                player = p;
                p.setVolume(volumeSekarang);
                p.setOnPlaying(() -> { if (p == player) { gagalBeruntun = 0; idxDicobaUlang = -1; lblPesan.setVisible(false); } });
                p.setOnEndOfMedia(() -> { if (p == player) selesai(); });
                p.setOnError(() -> gagalBuka(p, "error " + p.getError()));
                media.setOnError(() -> gagalBuka(p, "media error " + media.getError()));
                p.setOnStalled(() -> log("stalled: " + f.getName()));
                p.currentTimeProperty().addListener((o, a, b) -> { if (p == player) perbaruiSisa(p); });
                // view & latar selalu baru (lihat pasangViewBaru) → aman dipasangi player
                view.setMediaPlayer(p);
                latar.setMediaPlayer(p);
                latar.setVisible(false);
                p.setOnReady(() -> { if (p == player) aturLatar(); });
                posTerakhir = -1;
                hashGambar = 0;
                posGambarBerubah = 0;
                pemulihanBeku = 0;
                waktuProgres = System.currentTimeMillis();
                lblSisa.setVisible(false);
                teksSisa = "";
                p.setAutoPlay(true);
                log("play: " + f.getName());
            } catch (Exception e) {
                lewati(player, "exception " + e);
            }
        }

        private void selesai() {
            int next = idx + 1;
            if (next >= daftar.size()) { // akhir putaran: baca ulang folder (video baru/dihapus)
                segarkan();
                next = 0;
            }
            putar(next);
        }

        private void segarkan() {
            List<File> baru = pindaiFolderVideo();
            if (!baru.equals(daftar)) {
                daftar.clear();
                daftar.addAll(baru);
                log("playlist diperbarui — " + daftar.size() + " video");
            }
        }

        /**
         * GStreamer JavaFX kadang gagal membuka berkas yang sehat (ERROR_MEDIA_INVALID sesekali,
         * teramati di PC dev). Coba buka sekali lagi setelah 1 detik sebelum klip dilewati.
         */
        private void gagalBuka(javafx.scene.media.MediaPlayer sumber, String alasan) {
            Platform.runLater(() -> {
                if (!aktif || sumber != player) return;
                if (idxDicobaUlang != idx) {
                    idxDicobaUlang = idx;
                    final int ulang = idx;
                    log("gagal buka (" + alasan + "), coba sekali lagi: "
                            + (idx < daftar.size() ? daftar.get(idx).getName() : "?"));
                    buang();
                    javafx.animation.PauseTransition jeda = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1));
                    jeda.setOnFinished(e -> { if (aktif && player == null) putar(ulang); });
                    jeda.play();
                    return;
                }
                lewati(sumber, alasan);
            });
        }

        /** Lewati klip sumber (aman dipanggil dari callback; dieksekusi tertunda). */
        private void lewati(javafx.scene.media.MediaPlayer sumber, String alasan) {
            Platform.runLater(() -> {
                if (!aktif || sumber != player) return; // callback basi
                log("lewati (" + alasan + "): " + (idx < daftar.size() ? daftar.get(idx).getName() : "?"));
                gagalBeruntun++;
                if (gagalBeruntun >= Math.max(2, daftar.size())) {
                    buang();
                    tampilPesan("Video tidak dapat diputar\nGunakan MP4 H.264 + AAC (HandBrake / FFmpeg)\n"
                            + "Sistem mencoba lagi otomatis");
                    gagalBeruntun = 0;
                    jadwalPulih();
                    return;
                }
                selesai();
            });
        }

        /** Pengawas 1 detik: posisi putar harus bergerak. */
        private void periksa() {
            if (!aktif || player == null) return;
            long now = System.currentTimeMillis();
            double pos;
            try {
                pos = player.getCurrentTime().toMillis();
            } catch (Exception e) {
                lewati(player, "pos exception " + e);
                return;
            }
            if (pos != posTerakhir) {
                posTerakhir = pos;
                waktuProgres = now;
            } else if (now - waktuProgres > 12000) {
                lewati(player, "macet status=" + player.getStatus() + " pos=" + (long) pos + "ms");
                return;
            }
            if (++detakPengawas % 2 == 0) periksaGambarBeku(pos);
        }

        /**
         * Audio (patokan waktu) terus maju tetapi gambar tidak berubah → decoder video tertinggal
         * (PC lemah / video berat / keyframe jarang). Pulihkan sekali dengan seek ke posisi sekarang;
         * bila beku lagi, lewati klip. Video yang memang diam >10 dtk berturut juga akan
         * dipulihkan/dilewati — konsekuensi yang diterima demi layar tidak macet.
         */
        private void periksaGambarBeku(double pos) {
            if (player == null || view == null || !view.isVisible()
                    || player.getStatus() != javafx.scene.media.MediaPlayer.Status.PLAYING) return;
            long h;
            try {
                javafx.scene.SnapshotParameters sp = new javafx.scene.SnapshotParameters();
                sp.setFill(javafx.scene.paint.Color.BLACK);
                sp.setTransform(javafx.scene.transform.Transform.scale(0.08, 0.08));
                javafx.scene.image.WritableImage im = view.snapshot(sp, null);
                javafx.scene.image.PixelReader pr = im.getPixelReader();
                int w = (int) im.getWidth(), t = (int) im.getHeight();
                if (w < 4 || t < 4) return;
                h = 1125899906842597L;
                for (int y = 0; y < t; y += 2) {
                    for (int x = 0; x < w; x += 2) h = 31 * h + (pr.getArgb(x, y) & 0xF0F0F0);
                }
            } catch (Exception e) {
                return;
            }
            if (h != hashGambar || pos < posGambarBerubah) {
                hashGambar = h;
                posGambarBerubah = pos;
                return;
            }
            if (pos - posGambarBerubah < BATAS_BEKU_MS) return;
            String nama = idx < daftar.size() ? daftar.get(idx).getName() : "?";
            if (pemulihanBeku == 0) {
                pemulihanBeku = 1;
                posGambarBerubah = pos;
                log("gambar beku " + (long) (BATAS_BEKU_MS / 1000) + " dtk (suara jalan) di " + nama
                        + " pos=" + (long) (pos / 1000) + "s -> coba pulihkan (seek)");
                try { player.seek(player.getCurrentTime()); } catch (Exception ignored) {}
            } else {
                lewati(player, "gambar beku (suara jalan) - video terlalu berat/keyframe jarang, konversi ulang " + nama);
            }
        }

        private void perbaruiSisa(javafx.scene.media.MediaPlayer p) {
            javafx.util.Duration total = p.getTotalDuration();
            if (total == null || total.isUnknown() || total.isIndefinite()) {
                lblSisa.setVisible(false);
                return;
            }
            long s = (long) Math.max(0, Math.ceil((total.toSeconds()) - p.getCurrentTime().toSeconds()));
            String t = "-" + (s / 60) + ":" + (s % 60 < 10 ? "0" : "") + (s % 60);
            if (!t.equals(teksSisa)) { // hanya update bila detik berganti
                teksSisa = t;
                lblSisa.setText(t);
            }
            lblSisa.setVisible(true);
        }

        private void tampilPesan(String teks) {
            lblSisa.setVisible(false);
            lblPesan.setText(teks);
            lblPesan.setVisible(true);
        }

        private void jadwalPulih() {
            if (pemulih != null) pemulih.stop();
            pemulih = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                    javafx.util.Duration.seconds(30), e -> {
                        if (!aktif) return;
                        gagalBeruntun = 0;
                        segarkan();
                        putar(0);
                    }));
            pemulih.play();
        }

        private void buang() {
            javafx.scene.media.MediaPlayer p = player;
            player = null; // callback yang terpicu saat stop/dispose dianggap basi
            if (p != null) {
                try { p.stop(); } catch (Exception ignored) {}
                try { p.dispose(); } catch (Exception ignored) {}
            }
            // JANGAN view.setMediaPlayer(null): bila 1 player dipakai 2 MediaView (video + latar),
            // MediaPlayer.removeView() JavaFX 14 melempar ConcurrentModificationException
            // (hapus elemen HashMap di dalam perulangannya) dan stop/dispose tak sempat jalan.
            // Ganti saja dengan sepasang MediaView baru; yang lama lepas dari layar.
            if (root != null) pasangViewBaru();
        }

        /** Buat MediaView video + latar baru (belum punya player) dan pasang di lapis bawah root. */
        private void pasangViewBaru() {
            if (view != null) root.getChildren().remove(view);
            if (latar != null) root.getChildren().remove(latar);

            view = new javafx.scene.media.MediaView();
            view.setPreserveRatio(true);
            view.fitWidthProperty().bind(root.widthProperty());
            view.fitHeightProperty().bind(root.heightProperty());

            // Latar: video yang sama, diperbesar menutup layar, digelapkan + diburamkan.
            // Dirender kecil (1/SKALA) lalu diperbesar agar blur murah untuk CPU/GPU.
            latar = new javafx.scene.media.MediaView();
            latar.setPreserveRatio(false);
            latar.setVisible(false);
            latar.setMouseTransparent(true);
            javafx.scene.effect.ColorAdjust gelap = new javafx.scene.effect.ColorAdjust(0, -0.25, -0.45, 0);
            javafx.scene.effect.GaussianBlur blur = new javafx.scene.effect.GaussianBlur(6);
            blur.setInput(gelap);
            latar.setEffect(blur);

            root.getChildren().add(0, latar);
            root.getChildren().add(1, view);
        }

        private static final double SKALA_LATAR = 8;

        /** Tampilkan latar buram hanya bila rasio video jauh beda dari area (portrait / 4:3). */
        private void aturLatar() {
            javafx.scene.media.MediaPlayer p = player;
            if (p == null || latar == null || root == null) return;
            double vw = p.getMedia().getWidth(), vh = p.getMedia().getHeight();
            double w = root.getWidth(), h = root.getHeight();
            if (vw <= 0 || vh <= 0 || w <= 0 || h <= 0) { latar.setVisible(false); return; }
            double rasioVideo = vw / vh, rasioArea = w / h;
            boolean beda = latarBuramAktif && Math.abs(rasioVideo - rasioArea) / rasioArea > 0.15;
            latar.setVisible(beda);
            if (!beda) return;
            double s = Math.max(w / vw, h / vh) / SKALA_LATAR; // "cover", versi kecil
            latar.setFitWidth(vw * s);
            latar.setFitHeight(vh * s);
            latar.setScaleX(SKALA_LATAR * 1.06);
            latar.setScaleY(SKALA_LATAR * 1.06);
        }

        void setVolume(double v) {
            javafx.scene.media.MediaPlayer p = player;
            if (p != null) {
                try { p.setVolume(v); } catch (Exception ignored) {}
            }
        }

        void hentikan() {
            aktif = false;
            if (pengawas != null) pengawas.stop();
            if (pemulih != null) pemulih.stop();
            buang();
            try { if (panel != null) panel.setScene(null); } catch (Exception ignored) {}
        }

        private void log(String pesan) {
            System.out.println("Video: " + pesan);
        }
    }

    // ── Volume ────────────────────────────────────────────────────────────────
    private void terapkanVolume(double vol) {
        volumeSekarang = vol;
        final PemutarFx p = pemutar;
        if (p == null) return; // pemutar belum aktif
        Platform.runLater(() -> p.setVolume(vol));
    }

    // ── Terapkan sumber media dari form kontrol ───────────────────────────────
    private void terapkanSumberMedia() {
        if (!DlgDisplay.isVisible()) {
            JOptionPane.showMessageDialog(this,
                "Display belum dibuka. Klik tombol  [ Display ]  terlebih dahulu.",
                "Display Belum Aktif", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        // Hentikan media yang sedang berjalan, lalu mulai yang baru
        stopVideo();
        // Beri jeda 600ms agar Platform.runLater di stopVideo selesai dieksekusi
        new Timer(600, e -> {
            ((Timer) e.getSource()).stop();
            mulaiMedia();
        }).start();
    }

    /** Mulai media sesuai pilihan radio button saat ini */
    private void mulaiMedia() {
        if (rbDatabase != null && rbDatabase.isSelected()) {
            tampilkanIklanDatabase();
        } else {
            // Default: Lokal video
            inisialisasiVideoPlayer();
        }
    }

    private void stopVideo() {
        // Stop slideshow DB
        if (timerSlideshowDB != null) { timerSlideshowDB.stop(); timerSlideshowDB = null; }

        // Bersihkan panel Swing dari gambar iklan
        panelVideo.removeAll();
        panelVideo.revalidate();
        panelVideo.repaint();

        if (jfxPanel == null) return;

        // Capture referensi lokal sebelum di-null, hindari race condition
        final PemutarFx p = pemutar;
        pemutar   = null;
        jfxPanel  = null;

        if (p != null) Platform.runLater(p::hentikan);
    }

    // ── Panggil suara antrian ─────────────────────────────────────────────────
    private static final double GAIN_SUARA = 1.3;  // boost kata-kata agar seimbang dengan chime
    private static final double GAIN_CHIME = 0.45; // chime pembuka/penutup lebih pelan

    private void panggil(int antrian) {
        try {
            if (antrian < 12) {
                playAndWait(urut[antrian], 1000, GAIN_SUARA);
            } else if (antrian < 20) {
                playAndWait(urut[antrian - 10], 1000, GAIN_SUARA);
                playAndWait("./suara/belas.mp3", 1000, GAIN_SUARA);
            } else if (antrian < 100) {
                playAndWait(urut[antrian / 10], 1000, GAIN_SUARA);
                playAndWait("./suara/puluh.mp3", 1000, GAIN_SUARA);
                panggil(antrian % 10);
            } else if (antrian < 200) {
                playAndWait("./suara/seratus.mp3", 1000, GAIN_SUARA);
                panggil(antrian - 100);
            } else if (antrian < 1000) {
                panggil(antrian / 100);
                playAndWait("./suara/ratus.mp3", 1000, GAIN_SUARA);
                panggil(antrian % 100);
            }
        } catch (Exception e) {
            System.out.println("Error panggil: " + e);
        }
    }

    // ── Pemanggil: polling antriloket + antrean pengumuman berurutan ─────────
    //  Tabel antriloket berisi 1 baris per loket (DELETE lalu INSERT tiap panggil).
    //  Setiap perubahan (loket, antrian, waktu_input) = 1 panggilan baru → masuk antrean
    //  sehingga dua loket yang memanggil berdekatan sama-sama diumumkan.
    //  Tiap panggilan diumumkan maksimal BATAS_PANGGIL kali dengan jeda JEDA_ULANG_MS.
    //  Semua state di bawah HANYA disentuh thread "pemanggil-antrian".
    private static final class Panggilan {
        final int loket;
        final String antrian, kunci;
        int sudah = 0;
        long bolehSetelah = 0;
        Panggilan(int loket, String antrian, String kunci) {
            this.loket = loket; this.antrian = antrian; this.kunci = kunci;
        }
    }
    private final java.util.Map<Integer, String> kunciTerlihat = new java.util.HashMap<>();
    private final List<Panggilan> antreanPanggil = new ArrayList<>();
    private boolean pollPertama = true;
    private int gagalPoll = 0;
    private final java.util.LinkedHashMap<Integer, String> sudahTampil = new java.util.LinkedHashMap<>(); // urut = terlama → terbaru
    private int loketTampil = -1; // loket yang sedang tampil besar

    private void jam2() {
        if (jam2Aktif) return;
        jam2Aktif = true;
        threadPemanggilan = new Thread(() -> {
            long pollBerikut = 0;
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    long now = System.currentTimeMillis();
                    if (now >= pollBerikut) {
                        pollAntriloket();
                        pollBerikut = System.currentTimeMillis() + 2000;
                    }
                    Panggilan p = pilihPanggilan(System.currentTimeMillis());
                    if (p != null) {
                        umumkan(p);
                    } else {
                        Thread.sleep(300);
                    }
                } catch (InterruptedException e) {
                    break;
                } catch (Throwable t) {
                    System.out.println("Pemanggil error: " + t);
                    try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
                }
            }
        }, "pemanggil-antrian");
        threadPemanggilan.setDaemon(true);
        threadPemanggilan.start();
    }

    private void pollAntriloket() {
        java.util.Map<Integer, String[]> baris = new java.util.LinkedHashMap<>(); // loket -> {antrian, kunci}
        try (PreparedStatement ps = koneksi.prepareStatement(
                "SELECT loket, antrian, waktu_input FROM antriloket "
                + "WHERE waktu_input >= CURDATE() ORDER BY waktu_input, loket");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int lk = rs.getInt("loket");
                String an = rs.getString("antrian");
                baris.put(lk, new String[]{an, lk + "|" + an + "|" + rs.getString("waktu_input")});
            }
            try (PreparedStatement ps2 = koneksi.prepareStatement(
                    "SELECT COUNT(*) FROM antriloketcetak WHERE tanggal=CURDATE() AND status='belum'");
                 ResultSet r2 = ps2.executeQuery()) {
                if (r2.next() && r2.getInt(1) != sisaAntrean) {
                    sisaAntrean = r2.getInt(1);
                    SwingUtilities.invokeLater(() -> { if (panelRiwayat != null) panelRiwayat.repaint(); });
                }
            }
        } catch (Exception e) {
            gagalPoll++;
            System.out.println("Error DB pemanggil (" + gagalPoll + "x): " + e.getMessage());
            setStatusKoneksi(false);
            if (gagalPoll >= 2) cobaSambungUlang();
            return;
        }
        if (gagalPoll > 0) System.out.println("Koneksi DB pulih.");
        gagalPoll = 0;
        setStatusKoneksi(true);

        // Panggilan yang barisnya hilang (Stop/Reset) atau sudah diganti nomor baru → batalkan
        antreanPanggil.removeIf(p -> {
            String[] b = baris.get(p.loket);
            return b == null || !p.kunci.equals(b[1]);
        });
        kunciTerlihat.keySet().retainAll(baris.keySet());
        if (sudahTampil.keySet().retainAll(baris.keySet())) perbaruiRiwayat(); // loket di-Stop/Reset

        Panggilan terakhir = null;
        for (java.util.Map.Entry<Integer, String[]> e : baris.entrySet()) {
            String kunci = e.getValue()[1];
            if (kunci.equals(kunciTerlihat.get(e.getKey()))) continue;
            kunciTerlihat.put(e.getKey(), kunci);
            Panggilan p = new Panggilan(e.getKey(), e.getValue()[0], kunci);
            if (pollPertama) {
                sudahTampil.put(p.loket, p.antrian.replaceFirst("^0+(?!$)", ""));
                terakhir = p; // saat display baru dibuka: riwayat lama hanya ditampilkan, tidak diumumkan
            } else {
                antreanPanggil.add(p);
            }
        }
        if (pollPertama) {
            pollPertama = false;
            if (terakhir != null) tampilkanPanggilan(terakhir, false);
        }
    }

    /** Panggilan baru (belum pernah diumumkan) didahulukan, FIFO; lalu pengulangan yang sudah jatuh tempo. */
    private Panggilan pilihPanggilan(long now) {
        for (Panggilan p : antreanPanggil) {
            if (p.sudah == 0) return p;
        }
        Panggilan pilih = null;
        for (Panggilan p : antreanPanggil) {
            if (p.bolehSetelah <= now && (pilih == null || p.bolehSetelah < pilih.bolehSetelah)) pilih = p;
        }
        return pilih;
    }

    private void umumkan(Panggilan p) {
        tampilkanPanggilan(p, true);
        boolean suaraAktif = "player".equalsIgnoreCase(prop.getProperty("ANTRIAN"));
        if (!suaraAktif) {
            antreanPanggil.remove(p); // tanpa suara: cukup tampil sekali
            return;
        }
        putarSuara(p.antrian, String.valueOf(p.loket));
        p.sudah++;
        if (p.sudah >= BATAS_PANGGIL) {
            antreanPanggil.remove(p);
        } else {
            p.bolehSetelah = System.currentTimeMillis() + JEDA_ULANG_MS;
        }
    }

    private void tampilkanPanggilan(Panggilan p, boolean animasi) {
        final String fa = p.antrian.replaceFirst("^0+(?!$)", "");
        final String fl = String.valueOf(p.loket);
        sudahTampil.remove(p.loket);
        sudahTampil.put(p.loket, fa);
        loketTampil = p.loket;
        perbaruiRiwayat();
        SwingUtilities.invokeLater(() -> {
            Antrian.setText(fa);
            labelantri2.setText(fa);
            labelLoket.setText(fl);
            if (lblDashboardAntrian != null) lblDashboardAntrian.setText(fa);
            if (lblDashboardLoket != null) lblDashboardLoket.setText("Loket " + fl);
            if (animasi) animasiPanggil();
            DlgDisplay.repaint();
        });
    }

    /** Riwayat = loket lain yang sudah dipanggil, terbaru dulu (maks 4). */
    private void perbaruiRiwayat() {
        List<java.util.Map.Entry<Integer, String>> e = new ArrayList<>(sudahTampil.entrySet());
        List<String[]> l = new ArrayList<>();
        for (int i = e.size() - 1; i >= 0 && l.size() < 4; i--) {
            if (e.get(i).getKey() == loketTampil) continue;
            l.add(new String[]{e.get(i).getValue(), String.valueOf(e.get(i).getKey())});
        }
        riwayatTampil = l;
        SwingUtilities.invokeLater(() -> { if (panelRiwayat != null) panelRiwayat.repaint(); });
    }

    private void setStatusKoneksi(boolean ok) {
        if (ok == koneksiOk) return;
        koneksiOk = ok;
        SwingUtilities.invokeLater(() -> {
            if (lblKoneksi != null) lblKoneksi.setVisible(!ok);
            if (lblKoneksiKontrol != null) {
                lblKoneksiKontrol.setText(ok ? "●  Terhubung" : "●  Database terputus");
                lblKoneksiKontrol.setForeground(ok ? new Color(80, 230, 160) : new Color(255, 110, 110));
            }
        });
    }

    /** Ganti koneksi bila sudah tidak valid. Dipakai thread pemanggil & operator. */
    private synchronized void cobaSambungUlang() {
        try {
            Connection c = koneksi;
            if (c != null && c.isValid(3)) return;
            koneksi = koneksiDB.sambungUlang();
            System.out.println("Sambung ulang database berhasil.");
        } catch (Exception e) {
            System.out.println("Sambung ulang database gagal: " + e.getMessage());
        }
    }

    // ── Voice Routine ala Bandara ────────────────────────────────────────────
    //  Pola pengumuman publik bandara:
    //    Chime (nada ganda)  →  Perhatian / Panggilan
    //                        →  Nomor Antrean + angka
    //                        →  Menuju Loket + angka
    //                        →  (opsional) Ucapan penutup
    //
    //  File wajib  : chime.mp3, nomor-urut.mp3, loket.mp3, angka (satu..sebelas, belas, puluh, ratus, seratus)
    //  File opsional: perhatian.mp3, nomor-antrean.mp3, menuju-loket.mp3, terima-kasih.mp3
    //  Bila file opsional tidak ada, rutin otomatis memakai file lama sebagai fallback.
    private void putarSuara(String antrian, String loket) {
        // Turunkan volume video agar suara pemanggil terdengar jelas
        setVolumeVideo(0.12);
        try {
            // 1. CHIME pembuka — nada ganda khas bandara (ding … dong)
            playAndWait("./suara/chime.mp3", 0, GAIN_CHIME);
            jedaSuara(220);
            playIfExists("./suara/chime.mp3", GAIN_CHIME * 0.8); // dentang kedua, sedikit lebih pelan
            jedaSuara(650);

            // 2. PERHATIAN / PANGGILAN (opsional — lewati bila file tidak tersedia)
            if (playIfExists("./suara/perhatian.mp3", GAIN_SUARA)) {
                jedaSuara(500);
            }

            // 3. NOMOR ANTREAN + angka
            if (!playIfExists("./suara/nomor-antrean.mp3", GAIN_SUARA)) {
                playAndWait("./suara/nomor-urut.mp3", 0, GAIN_SUARA); // fallback: "nomor urut"
            }
            jedaSuara(250);
            sebutAngka(antrian);
            jedaSuara(750); // jeda dramatis sebelum tujuan loket

            // 4. MENUJU LOKET + angka
            if (!playIfExists("./suara/menuju-loket.mp3", GAIN_SUARA)) {
                playAndWait("./suara/loket.mp3", 0, GAIN_SUARA); // fallback: "loket"
            }
            jedaSuara(250);
            sebutAngka(loket);

            // 5. UCAPAN PENUTUP (opsional)
            if (playIfExists("./suara/terima-kasih.mp3", GAIN_SUARA)) {
                // sudah diputar
            } else {
                jedaSuara(300);
                playIfExists("./suara/chime.mp3", GAIN_CHIME * 0.7); // chime penutup bila tak ada ucapan
            }
        } catch (Exception e) {
            System.out.println("Error putarSuara: " + e);
        } finally {
            // Kembalikan volume video ke setting semula
            setVolumeVideo(volumeSekarang);
        }
    }

    /** Ucapkan angka 1..999 dari rekaman; nomor lain dilewati (tampil di layar tetap jalan). */
    private void sebutAngka(String teks) {
        int n;
        try {
            n = Integer.parseInt(teks.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            System.out.println("Nomor tidak bisa diucapkan: " + teks);
            return;
        }
        if (n < 1 || n > 999) {
            System.out.println("Tidak ada rekaman untuk angka " + n + " (hanya 1-999)");
            return;
        }
        panggil(n);
    }

    /** Jeda antar-segmen pengumuman (meniru cadence pengumuman bandara). */
    private void jedaSuara(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Putar file MP3 hanya bila benar-benar ada di folder ./suara.
     *  @return true bila file ditemukan &amp; diputar, false bila dilewati. */
    private boolean playIfExists(String path, double gainFactor) {
        if (!new File(path).isFile()) return false;
        playAndWait(path, 0, gainFactor);
        return true;
    }

    private void setVolumeVideo(double vol) {
        // Hanya lakukan jika JavaFX sedang aktif (mode video lokal)
        final PemutarFx p = pemutar;
        if (p == null) return;
        try {
            Platform.runLater(() -> p.setVolume(vol));
        } catch (IllegalStateException ignored) {
            // JavaFX toolkit belum/sudah tidak aktif — skip ducking volume
        }
    }

    private void playAndWait(String path, int delayMs) {
        playAndWait(path, delayMs, 1.0);
    }

    /**
     * @param gainFactor pengali volume relatif terhadap volumeSuara.
     *                   < 1.0 = lebih pelan, > 1.0 = lebih keras (max 1.0 setelah dikali).
     */
    private void playAndWait(String path, int delayMs, double gainFactor) {
        float vol = (float) Math.min(1.0, volumeSuara * gainFactor);
        try (FileInputStream fis = new FileInputStream(path)) {
            javazoom.jl.player.Player player = new javazoom.jl.player.Player(
                fis, new VolumeAudioDevice(vol));
            player.play();
        } catch (Exception e) {
            System.out.println("Gagal playAndWait: " + e);
        }
    }

    /** AudioDevice JLayer dengan volume control via scaling PCM — berjalan di background thread. */
    private static class VolumeAudioDevice extends javazoom.jl.player.JavaSoundAudioDevice {
        private final float volume;
        VolumeAudioDevice(float volume) { this.volume = volume; }

        @Override
        public void write(short[] samples, int offs, int len)
                throws javazoom.jl.decoder.JavaLayerException {
            if (volume != 1.0f && samples != null) {
                for (int i = offs; i < offs + len; i++) {
                    samples[i] = (short) Math.max(Short.MIN_VALUE,
                        Math.min(Short.MAX_VALUE, (int)(samples[i] * volume)));
                }
            }
            super.write(samples, offs, len);
        }
    }

    private void tampilkanStatistikAntrian() {
        new SwingWorker<int[], Void>() {
            @Override
            protected int[] doInBackground() throws Exception {
                try (PreparedStatement ps = koneksi.prepareStatement(
                        "SELECT COUNT(*), COALESCE(SUM(status='belum'),0) FROM antriloketcetak WHERE tanggal=CURRENT_DATE");
                     ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? new int[]{rs.getInt(1), rs.getInt(2)} : new int[]{0, 0};
                }
            }

            @Override
            protected void done() {
                try {
                    int[] h = get();
                    lblStatTotal.setText("Total " + h[0]);
                    lblStatSisa.setText("Menunggu " + h[1]);
                    setStatusKoneksi(true);
                } catch (Exception e) {
                    System.out.println("Statistik error: " + e);
                    lblStatTotal.setText("Total ?");
                    lblStatSisa.setText("Menunggu ?");
                    setStatusKoneksi(false);
                }
            }
        }.execute();
    }

    // ── Kemudahan operator: status, pintasan, monitor, pengaturan per PC ─────
    private void status(String teks, boolean peringatan) {
        String jam = new SimpleDateFormat("HH:mm:ss").format(new Date());
        lblStatus.setForeground(peringatan ? new Color(190, 90, 0) : new Color(40, 110, 60));
        lblStatus.setText(jam + "  " + teks);
    }

    private void perbaruiInfoSumber() {
        lblInfoSumber.setText(rbDatabase.isSelected()
                ? "Gambar iklan dari tabel runtext akan ditampilkan"
                : "Video dari folder ./video/ akan diputar berulang");
    }

    private void ikat(JRootPane rp, String tombol, String nama, Runnable aksi) {
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tombol), nama);
        rp.getActionMap().put(nama, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) { aksi.run(); }
        });
    }

    /** F1–F4 berlaku di form kontrol DAN di layar display (PC satu monitor). */
    private void pasangTombolPintas() {
        for (JRootPane rp : new JRootPane[]{getRootPane(), DlgDisplay.getRootPane()}) {
            ikat(rp, "F1", "panggil", () -> { if (BtnNext.isEnabled()) BtnNext.doClick(); });
            ikat(rp, "F2", "ulangi",  () -> { if (BtnUlangi.isEnabled()) BtnUlangi.doClick(); });
            ikat(rp, "F3", "stop",    () -> { if (BtnStop.isEnabled()) BtnStop.doClick(); });
            ikat(rp, "F4", "reset",   () -> { if (BtnReset.isEnabled()) BtnReset.doClick(); });
        }
        ikat(DlgDisplay.getRootPane(), "ctrl shift X", "tutupDisplay",
                () -> { if (DlgDisplay.isVisible()) BtnStopDisplayActionPerformed(); });
    }

    private void isiDaftarMonitor() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] layar = ge.getScreenDevices();
        GraphicsDevice utama = ge.getDefaultScreenDevice();
        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        for (int i = 0; i < layar.length; i++) {
            DisplayMode dm = layar[i].getDisplayMode();
            m.addElement("Monitor " + (i + 1) + "  " + dm.getWidth() + "x" + dm.getHeight()
                    + (layar[i] == utama ? "  (utama)" : ""));
        }
        comboBox1.setModel(m);
    }

    private static int angka(String s, int bawaan) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return bawaan; }
    }

    private void muatPengaturan() {
        memuatPengaturan = true;
        try {
            if (FILE_PENGATURAN.isFile()) {
                try (FileInputStream in = new FileInputStream(FILE_PENGATURAN)) {
                    pengaturan.load(in);
                }
                System.out.println("Pengaturan dimuat: " + FILE_PENGATURAN);
            }
            String lk = pengaturan.getProperty("loket");
            if (lk != null) cmbloket.setSelectedItem(lk.trim());

            int jml = comboBox1.getItemCount();
            int mon = angka(pengaturan.getProperty("monitor"), jml > 1 ? 1 : 0); // bawaan: monitor ke-2 bila ada
            if (jml > 0) comboBox1.setSelectedIndex(Math.max(0, Math.min(jml - 1, mon)));

            if ("database".equalsIgnoreCase(pengaturan.getProperty("sumber_media", "lokal").trim())) {
                rbDatabase.setSelected(true);
            } else {
                rbLokal.setSelected(true);
            }
            sliderVolume.setValue(Math.max(0, Math.min(100, angka(pengaturan.getProperty("volume_video"), 80))));
            sliderVolumeSuara.setValue(Math.max(0, Math.min(100, angka(pengaturan.getProperty("volume_suara"), 80))));
            chkAutoDisplay.setSelected("ya".equalsIgnoreCase(pengaturan.getProperty("auto_display", "tidak").trim()));
            latarBuramAktif = !"tidak".equalsIgnoreCase(pengaturan.getProperty("latar_video_buram", "ya").trim());
        } catch (Exception e) {
            System.out.println("Pengaturan tidak terbaca (" + FILE_PENGATURAN + "): " + e);
        } finally {
            memuatPengaturan = false;
        }
        perbaruiInfoSumber();
    }

    private void simpanPengaturan() {
        if (memuatPengaturan || chkAutoDisplay == null || sliderVolumeSuara == null) return;
        pengaturan.setProperty("loket", loketTerpilih());
        pengaturan.setProperty("monitor", String.valueOf(Math.max(0, comboBox1.getSelectedIndex())));
        pengaturan.setProperty("sumber_media", rbDatabase.isSelected() ? "database" : "lokal");
        pengaturan.setProperty("volume_video", String.valueOf(sliderVolume.getValue()));
        pengaturan.setProperty("volume_suara", String.valueOf(sliderVolumeSuara.getValue()));
        pengaturan.setProperty("auto_display", chkAutoDisplay.isSelected() ? "ya" : "tidak");
        pengaturan.setProperty("latar_video_buram", latarBuramAktif ? "ya" : "tidak"); // edit manual bila PC lemah
        try {
            FILE_PENGATURAN.getParentFile().mkdirs();
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(FILE_PENGATURAN)) {
                pengaturan.store(out, "Pengaturan Antrian Loket 2 (per PC) - boleh diedit manual");
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan pengaturan: " + e);
        }
    }

    private void setTanggalJam() {
        SimpleDateFormat sdfJam     = new SimpleDateFormat("HH:mm:ss", new Locale("id", "ID"));
        SimpleDateFormat sdfTanggal = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        if (timerJam != null) return; // sudah berjalan
        timerJam = new Timer(1000, e -> {
            Date now = new Date();
            TanggalJam.setText(sdfJam.format(now));
            if (lblTanggalRef != null) lblTanggalRef.setText(sdfTanggal.format(now));
        });
        timerJam.start();
    }

    public static void main(String args[]) {
        pasangTema();
        // Inisialisasi JavaFX toolkit
        try {
            new JFXPanel(); // init toolkit
        } catch (Exception e) {
            System.out.println("JavaFX tidak tersedia: " + e);
        }

        java.awt.EventQueue.invokeLater(() -> {
            DlgAntrian dialog = new DlgAntrian(new JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }
}