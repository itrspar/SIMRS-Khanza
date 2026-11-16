/*
 * Pemantauan Suhu Ruangan (PPI)
 * Satu record per pengukuran. Kategori (Pagi/Siang/Malam) otomatis dari jam.
 *
 * SQL:
 * CREATE TABLE IF NOT EXISTS ppi_suhu_ruangan (
 *   nip        VARCHAR(20)   NOT NULL,
 *   tanggal    DATETIME      NOT NULL,
 *   id_ruang   VARCHAR(20)   NOT NULL,
 *   kategori   VARCHAR(10)   NOT NULL,
 *   suhu       DECIMAL(5,2)  NOT NULL,
 *   kelembaban DECIMAL(5,2)  NOT NULL,
 *   keterangan VARCHAR(200)  DEFAULT NULL,
 *   PRIMARY KEY (nip, tanggal)
 * ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
 *
 * Migrasi dari versi lama (kolom ruangan teks → id_ruang FK):
 *   ALTER TABLE ppi_suhu_ruangan CHANGE ruangan id_ruang VARCHAR(20) NOT NULL;
 *
 * Aturan kategori otomatis:
 *   05:00–10:59 → Pagi
 *   11:00–17:59 → Siang
 *   18:00–04:59 → Malam
 *
 * Rentang normal: suhu 20°C–26°C, kelembaban 40%–60%
 */
package inventaris;

import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import kepegawaian.DlgCariPetugas;
import kepegawaian.DlgCariRuangAuditKepatuhan;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.geom.Ellipse2D;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.block.BlockBorder;
import org.jfree.chart.title.TextTitle;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.ui.RectangleInsets;

public final class PpiSuhuRuangan extends javax.swing.JDialog {

    private final DefaultTableModel tabMode;
    private Connection koneksi = koneksiDB.condb();
    private final sekuel Sequel = new sekuel();
    private final validasi Valid = new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;
    private DlgCariPetugas petugas;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    public PpiSuhuRuangan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8, 1);
        setSize(720, 674);

        tabMode = new DefaultTableModel(null, new Object[]{
            "No.", "NIP", "Petugas", "Tanggal", "Kategori", "ID Ruang", "Nama Ruang", "Suhu (°C)", "Kelembaban (%)", "Keterangan"
        }) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tbObat.setModel(tabMode);
        tbObat.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] w = {35, 80, 150, 130, 60, 60, 120, 70, 95, 180};
        for (i = 0; i < w.length; i++) tbObat.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        Suhu.setDocument(new batasInput((byte) 8).getKata(Suhu));
        Kelembaban.setDocument(new batasInput((byte) 8).getKata(Kelembaban));
        KdRuang.setDocument(new batasInput((byte) 20).getKata(KdRuang));
        Keterangan.setDocument(new batasInput((int) 200).getKata(Keterangan));
        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));

        // Auto-update Kategori setiap kali jam Tanggal berubah
        Tanggal.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                updateKategori();
            }
        });

        ChkInput.setSelected(false);
        isForm();
    }

    /**
     * Kategori otomatis dari jam (format Indonesia):
     *   05:00–10:59 → Pagi
     *   11:00–17:59 → Siang  (siang di Indonesia mulai sekitar jam 11)
     *   18:00–04:59 → Malam
     */
    private void updateKategori() {
        try {
            String s = Tanggal.getSelectedItem().toString(); // dd-MM-yyyy HH:mm:ss
            int jam = Integer.parseInt(s.substring(11, 13));
            if (jam >= 5 && jam < 11) {
                Kategori.setSelectedItem("Pagi");
            } else if (jam >= 11 && jam < 18) {
                Kategori.setSelectedItem("Siang");
            } else {
                Kategori.setSelectedItem("Malam");
            }
        } catch (Exception ex) { /* biarkan jika format belum siap */ }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        internalFrame1 = new widget.InternalFrame();
        Scroll         = new widget.ScrollPane();
        tbObat         = new widget.Table();
        jPanel3        = new javax.swing.JPanel();
        panelGlass8    = new widget.panelisi();
        BtnSimpan      = new widget.Button();
        BtnBatal       = new widget.Button();
        BtnHapus       = new widget.Button();
        BtnEdit        = new widget.Button();
        BtnPrint       = new widget.Button();
        BtnAll         = new widget.Button();
        BtnKeluar      = new widget.Button();
        panelGlass9    = new widget.panelisi();
        jLabel19       = new widget.Label();
        DTPCari1       = new widget.Tanggal();
        jLabel21       = new widget.Label();
        DTPCari2       = new widget.Tanggal();
        jLabel6        = new widget.Label();
        TCari          = new widget.TextBox();
        BtnCari        = new widget.Button();
        jLabel7        = new widget.Label();
        LCount         = new widget.Label();
        PanelInput     = new javax.swing.JPanel();
        FormInput      = new widget.PanelBiasa();
        // Baris 1
        jLabel5        = new widget.Label();
        KdPetugas      = new widget.TextBox();
        btnPetugas     = new widget.Button();
        NmPetugas      = new widget.TextBox();
        jLabel8        = new widget.Label();
        Tanggal        = new widget.Tanggal();
        // Baris 2
        jLblKategori   = new widget.Label();
        Kategori       = new widget.ComboBox();
        jLabel3        = new widget.Label();
        KdRuang        = new widget.TextBox();
        Ruangan        = new widget.TextBox();
        btnRuangan     = new widget.Button();
        jLabel10       = new widget.Label();
        Suhu           = new widget.TextBox();
        jLblKelembaban = new widget.Label();
        Kelembaban     = new widget.TextBox();
        jLabel16       = new widget.Label();
        Keterangan     = new widget.TextBox();
        ChkInput       = new widget.CekBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) { formWindowOpened(evt); }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)),
            "::[ Pemantauan Suhu Ruangan ]::",
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50)));
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12));
        internalFrame1.setName("internalFrame1");
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll");
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(500, 200));

        // ── Popup menu klik kanan ──────────────────────────────────────────────
        jPopupMenu1 = new javax.swing.JPopupMenu();

        MnGrafikLine = new javax.swing.JMenuItem();
        MnGrafikLine.setBackground(new java.awt.Color(255, 255, 254));
        MnGrafikLine.setFont(new java.awt.Font("Tahoma", 0, 11));
        MnGrafikLine.setForeground(new java.awt.Color(50, 50, 50));
        MnGrafikLine.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        MnGrafikLine.setText("Grafik Line – Garis Lurus");
        MnGrafikLine.setPreferredSize(new java.awt.Dimension(255, 26));
        MnGrafikLine.addActionListener(evt -> tampilGrafik(false, false));
        jPopupMenu1.add(MnGrafikLine);

        MnGrafikLinePutus = new javax.swing.JMenuItem();
        MnGrafikLinePutus.setBackground(new java.awt.Color(255, 255, 254));
        MnGrafikLinePutus.setFont(new java.awt.Font("Tahoma", 0, 11));
        MnGrafikLinePutus.setForeground(new java.awt.Color(50, 50, 50));
        MnGrafikLinePutus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        MnGrafikLinePutus.setText("Grafik Line – Garis Putus-putus");
        MnGrafikLinePutus.setPreferredSize(new java.awt.Dimension(255, 26));
        MnGrafikLinePutus.addActionListener(evt -> tampilGrafik(false, true));
        jPopupMenu1.add(MnGrafikLinePutus);

        MnGrafikBatang = new javax.swing.JMenuItem();
        MnGrafikBatang.setBackground(new java.awt.Color(255, 255, 254));
        MnGrafikBatang.setFont(new java.awt.Font("Tahoma", 0, 11));
        MnGrafikBatang.setForeground(new java.awt.Color(50, 50, 50));
        MnGrafikBatang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        MnGrafikBatang.setText("Grafik Batang – Perbandingan Suhu");
        MnGrafikBatang.setPreferredSize(new java.awt.Dimension(255, 26));
        MnGrafikBatang.addActionListener(evt -> tampilGrafik(true, false));
        jPopupMenu1.add(MnGrafikBatang);

        jPopupMenu1.addSeparator();

        MnCetak = new javax.swing.JMenuItem();
        MnCetak.setBackground(new java.awt.Color(255, 255, 254));
        MnCetak.setFont(new java.awt.Font("Tahoma", 0, 11));
        MnCetak.setForeground(new java.awt.Color(50, 50, 50));
        MnCetak.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png")));
        MnCetak.setText("Cetak Data Ini");
        MnCetak.setPreferredSize(new java.awt.Dimension(255, 26));
        MnCetak.addActionListener(evt -> MnCetakActionPerformed(evt));
        jPopupMenu1.add(MnCetak);

        MnCetakGrafik = new javax.swing.JMenuItem();
        MnCetakGrafik.setBackground(new java.awt.Color(255, 255, 254));
        MnCetakGrafik.setFont(new java.awt.Font("Tahoma", 0, 11));
        MnCetakGrafik.setForeground(new java.awt.Color(50, 50, 50));
        MnCetakGrafik.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png")));
        MnCetakGrafik.setText("Cetak Grafik (Semua Data Tampil)");
        MnCetakGrafik.setPreferredSize(new java.awt.Dimension(255, 26));
        MnCetakGrafik.addActionListener(evt -> MnCetakGrafikActionPerformed());
        jPopupMenu1.add(MnCetakGrafik);

        tbObat.setAutoCreateRowSorter(true);
        tbObat.setToolTipText("Klik kiri: pilih data | Klik kanan: grafik / cetak");
        tbObat.setName("tbObat");
        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(MouseEvent evt) { tbObatMouseClicked(evt); }
        });
        tbObat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent evt) { tbObatKeyReleased(evt); }
        });
        Scroll.setViewportView(tbObat);
        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        // ── Tombol aksi ───────────────────────────────────────────────────────
        jPanel3.setName("jPanel3");
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8");
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        tambahBtn(BtnSimpan, "Simpan", 'S', "/picture/save-16x16.png",     evt -> BtnSimpanActionPerformed(evt), panelGlass8);
        tambahBtn(BtnBatal,  "Baru",   'B', "/picture/Cancel-2-16x16.png", evt -> BtnBatalActionPerformed(evt),  panelGlass8);
        tambahBtn(BtnHapus,  "Hapus",  'H', "/picture/stop_f2.png",        evt -> BtnHapusActionPerformed(evt),  panelGlass8);
        tambahBtn(BtnEdit,   "Ganti",  'G', "/picture/inventaris.png",      evt -> BtnEditActionPerformed(evt),   panelGlass8);
        tambahBtn(BtnPrint,  "Cetak",  'T', "/picture/b_print.png",         evt -> BtnPrintActionPerformed(evt),  panelGlass8);
        tambahBtn(BtnAll,    "Semua",  'M', "/picture/Search-16x16.png",    evt -> BtnAllActionPerformed(evt),    panelGlass8);
        tambahBtn(BtnKeluar, "Keluar", 'K', "/picture/exit.png",            evt -> BtnKeluarActionPerformed(evt), panelGlass8);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        // ── Filter / cari ─────────────────────────────────────────────────────
        panelGlass9.setName("panelGlass9");
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel19.setText("Tanggal :");
        jLabel19.setPreferredSize(new java.awt.Dimension(57, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"12-02-2026"}));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d."); jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel21);

        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"12-02-2026"}));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :"); jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); TCari.setPreferredSize(new java.awt.Dimension(200, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { TCariKeyPressed(evt); }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setMnemonic('3'); BtnCari.setToolTipText("Alt+3");
        BtnCari.setName("BtnCari"); BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(evt -> BtnCariActionPerformed(evt));
        panelGlass9.add(BtnCari);

        jLabel7.setText("Record :"); jLabel7.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0"); LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);
        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        // ── Panel Input (2 baris) ─────────────────────────────────────────────
        PanelInput.setName("PanelInput");
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(72, 96));
        PanelInput.setLayout(new java.awt.BorderLayout(1, 1));

        FormInput.setName("FormInput");
        FormInput.setPreferredSize(new java.awt.Dimension(70, 165));
        FormInput.setLayout(null);

        // Baris 1 — Petugas + Tanggal ─────────────────────────────────────────
        jLabel5.setText("Petugas :"); FormInput.add(jLabel5); jLabel5.setBounds(0, 10, 60, 23);

        KdPetugas.setEditable(false); KdPetugas.setHighlighter(null); KdPetugas.setName("KdPetugas");
        KdPetugas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { KdPetugasKeyPressed(evt); }
        });
        FormInput.add(KdPetugas); KdPetugas.setBounds(64, 10, 100, 23);

        NmPetugas.setEditable(false); NmPetugas.setHighlighter(null); NmPetugas.setName("NmPetugas");
        FormInput.add(NmPetugas); NmPetugas.setBounds(168, 10, 200, 23);

        btnPetugas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png")));
        btnPetugas.setMnemonic('2'); btnPetugas.setToolTipText("Alt+2"); btnPetugas.setName("btnPetugas");
        btnPetugas.addActionListener(evt -> btnPetugasActionPerformed(evt));
        FormInput.add(btnPetugas); btnPetugas.setBounds(372, 10, 28, 23);

        jLabel8.setText("Tanggal :"); FormInput.add(jLabel8); jLabel8.setBounds(408, 10, 60, 23);

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"12-02-2026 08:00:00"}));
        Tanggal.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        Tanggal.setName("Tanggal"); Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { TanggalKeyPressed(evt); }
        });
        FormInput.add(Tanggal); Tanggal.setBounds(472, 10, 155, 23);

        // Baris 2 — Kategori + Ruangan (id + nama + btn) + Suhu + Kelembaban + Keterangan
        jLblKategori.setText("Kategori :"); FormInput.add(jLblKategori); jLblKategori.setBounds(0, 40, 62, 23);

        Kategori.setModel(new javax.swing.DefaultComboBoxModel(new String[]{"Pagi", "Siang", "Malam"}));
        Kategori.setName("Kategori"); Kategori.setOpaque(false);
        Kategori.setPreferredSize(new java.awt.Dimension(80, 23));
        Kategori.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { KategoriKeyPressed(evt); }
        });
        FormInput.add(Kategori); Kategori.setBounds(66, 40, 80, 23);

        jLabel3.setText("Ruangan :"); FormInput.add(jLabel3); jLabel3.setBounds(152, 40, 62, 23);

        KdRuang.setEditable(false); KdRuang.setHighlighter(null); KdRuang.setName("KdRuang");
        KdRuang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { KdRuangKeyPressed(evt); }
        });
        FormInput.add(KdRuang); KdRuang.setBounds(218, 40, 55, 23);

        Ruangan.setEditable(false); Ruangan.setHighlighter(null); Ruangan.setName("Ruangan");
        Ruangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { RuanganKeyPressed(evt); }
        });
        FormInput.add(Ruangan); Ruangan.setBounds(275, 40, 150, 23);

        btnRuangan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png")));
        btnRuangan.setMnemonic('2');
        btnRuangan.setToolTipText("Pilih Ruangan (Alt+2)");
        btnRuangan.addActionListener(evt -> btnRuanganActionPerformed());
        FormInput.add(btnRuangan); btnRuangan.setBounds(427, 40, 26, 23);

        jLabel10.setText("Suhu (°C) :"); FormInput.add(jLabel10); jLabel10.setBounds(459, 40, 66, 23);

        Suhu.setHighlighter(null); Suhu.setName("Suhu");
        Suhu.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { SuhuKeyPressed(evt); }
        });
        FormInput.add(Suhu); Suhu.setBounds(527, 40, 50, 23);

        jLblKelembaban.setText("Kelembaban (%) :"); FormInput.add(jLblKelembaban); jLblKelembaban.setBounds(583, 40, 100, 23);

        Kelembaban.setHighlighter(null); Kelembaban.setName("Kelembaban");
        Kelembaban.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { KelembabanKeyPressed(evt); }
        });
        FormInput.add(Kelembaban); Kelembaban.setBounds(685, 40, 50, 23);

        jLabel16.setText("Keterangan :"); FormInput.add(jLabel16); jLabel16.setBounds(741, 40, 76, 23);

        Keterangan.setHighlighter(null); Keterangan.setName("Keterangan");
        Keterangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent evt) { KeteranganKeyPressed(evt); }
        });
        FormInput.add(Keterangan); Keterangan.setBounds(819, 40, 170, 23);

        PanelInput.add(FormInput, java.awt.BorderLayout.CENTER);

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png")));
        ChkInput.setMnemonic('I'); ChkInput.setText(".: Input Data  |  Klik kanan tabel → Grafik Suhu");
        ChkInput.setToolTipText("Alt+I"); ChkInput.setBorderPainted(true); ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false); ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setName("ChkInput"); ChkInput.setPreferredSize(new java.awt.Dimension(350, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png")));
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png")));
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png")));
        ChkInput.addActionListener(evt -> ChkInputActionPerformed(evt));
        PanelInput.add(ChkInput, java.awt.BorderLayout.PAGE_END);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);
        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents

    /** Helper singkat agar initComponents tidak berulang-ulang. */
    private void tambahBtn(widget.Button btn, String teks, char mnemonic, String icon,
                           java.awt.event.ActionListener al, widget.panelisi panel) {
        btn.setIcon(new javax.swing.ImageIcon(getClass().getResource(icon)));
        btn.setMnemonic(mnemonic);
        btn.setText(teks); btn.setToolTipText("Alt+" + teks.charAt(0));
        btn.setName("btn" + teks); btn.setPreferredSize(new java.awt.Dimension(100, 30));
        btn.addActionListener(al);
        panel.add(btn);
    }

    // =========================================================================
    // CRUD
    // =========================================================================

    private boolean validasi() {
        if (NmPetugas.getText().trim().isEmpty())  { Valid.textKosong(KdPetugas, "petugas yang bertugas"); return false; }
        if (KdRuang.getText().trim().isEmpty())    { Valid.textKosong(btnRuangan, "Ruangan"); return false; }
        if (Suhu.getText().trim().isEmpty())       { Valid.textKosong(Suhu, "Suhu"); return false; }
        if (Kelembaban.getText().trim().isEmpty()) { Valid.textKosong(Kelembaban, "Kelembaban"); return false; }
        return true;
    }

    private String tglString() {
        return Valid.SetTgl(Tanggal.getSelectedItem() + "") + " "
                + Tanggal.getSelectedItem().toString().substring(11, 19);
    }

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        if (!validasi()) return;
        if (Sequel.menyimpantf("ppi_suhu_ruangan", "?,?,?,?,?,?,?", "Data", 7, new String[]{
                KdPetugas.getText(), tglString(),
                KdRuang.getText(), Kategori.getSelectedItem().toString(),
                Suhu.getText(), Kelembaban.getText(), Keterangan.getText()}) == true) {
            runBackground(this::tampil);
            emptTeks();
        }
    }

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {
        emptTeks(); ChkInput.setSelected(true); isForm();
    }

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        if (tbObat.getSelectedRow() > -1) {
            Sequel.meghapus("ppi_suhu_ruangan", "nip", "tanggal",
                    tbObat.getValueAt(tbObat.getSelectedRow(), 1).toString(),
                    tbObat.getValueAt(tbObat.getSelectedRow(), 3).toString());
            runBackground(this::tampil);
            emptTeks();
        }
    }

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {
        if (!validasi() || tbObat.getSelectedRow() < 0) return;
        if (Sequel.mengedittf("ppi_suhu_ruangan", "nip=? and tanggal=?",
                "nip=?,tanggal=?,id_ruang=?,kategori=?,suhu=?,kelembaban=?,keterangan=?",
                9, new String[]{
                    KdPetugas.getText(), tglString(),
                    KdRuang.getText(), Kategori.getSelectedItem().toString(),
                    Suhu.getText(), Kelembaban.getText(), Keterangan.getText(),
                    tbObat.getValueAt(tbObat.getSelectedRow(), 1).toString(), // nip lama
                    tbObat.getValueAt(tbObat.getSelectedRow(), 3).toString()  // tanggal lama
                }) == true) {
            runBackground(this::tampil);
            emptTeks();
        }
    }

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, tidak ada data yang bisa dicetak.");
            BtnBatal.requestFocus();
        } else {
            java.util.Map<String, Object> param = new java.util.HashMap<>();
            param.put("namars",    akses.getnamars());
            param.put("alamatrs",  akses.getalamatrs());
            param.put("kotars",    akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",  akses.getkontakrs());
            param.put("emailrs",   akses.getemailrs());
            param.put("logo",      Sequel.cariGambar("select setting.logo from setting"));
            param.put("namapt",    Sequel.cariIsi("select setting.nama_pt from setting"));

            String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem() + "");
            String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem() + "");
            String kata = TCari.getText().trim();
            String qry;
            if (kata.isEmpty()) {
                qry = "select p.nip, COALESCE(pt.nama,'') as nama, p.tanggal, p.kategori, " +
                      "p.id_ruang, COALESCE(r.nama_ruang,'') as ruangan, p.suhu, p.kelembaban, COALESCE(p.keterangan,'') as keterangan " +
                      "from ppi_suhu_ruangan p left join petugas pt on p.nip=pt.nip " +
                      "left join ruang_audit_kepatuhan r on p.id_ruang=r.id_ruang " +
                      "where p.tanggal between '" + tgl1 + " 00:00:00' and '" + tgl2 + " 23:59:59' " +
                      "order by p.tanggal";
            } else {
                qry = "select p.nip, COALESCE(pt.nama,'') as nama, p.tanggal, p.kategori, " +
                      "p.id_ruang, COALESCE(r.nama_ruang,'') as ruangan, p.suhu, p.kelembaban, COALESCE(p.keterangan,'') as keterangan " +
                      "from ppi_suhu_ruangan p left join petugas pt on p.nip=pt.nip " +
                      "left join ruang_audit_kepatuhan r on p.id_ruang=r.id_ruang " +
                      "where p.tanggal between '" + tgl1 + " 00:00:00' and '" + tgl2 + " 23:59:59' " +
                      "and (p.id_ruang like '%" + kata + "%' or r.nama_ruang like '%" + kata + "%' " +
                      "or pt.nama like '%" + kata + "%' " +
                      "or p.kategori like '%" + kata + "%' or COALESCE(p.keterangan,'') like '%" + kata + "%') " +
                      "order by p.tanggal";
            }
            if (!pastikanJasper()) return;
            Valid.MyReportqry("rptPpiSuhuRuangan.jasper", "report",
                    "::[ Pemantauan Suhu Ruangan ]::", qry, param);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {
        TCari.setText(""); runBackground(this::tampil);
    }

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) { runBackground(this::tampil); }
    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) { dispose(); }

    // =========================================================================
    // Keyboard
    // =========================================================================

    private void BtnSimpanKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) BtnSimpanActionPerformed(null);
        else Valid.pindah(evt, Keterangan, BtnBatal);
    }
    private void BtnBatalKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) emptTeks();
        else Valid.pindah(evt, BtnSimpan, BtnHapus);
    }
    private void BtnHapusKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) BtnHapusActionPerformed(null);
        else Valid.pindah(evt, BtnBatal, BtnEdit);
    }
    private void BtnEditKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) BtnEditActionPerformed(null);
        else Valid.pindah(evt, BtnHapus, BtnPrint);
    }
    private void BtnPrintKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) BtnPrintActionPerformed(null);
        else Valid.pindah(evt, BtnEdit, BtnKeluar);
    }
    private void BtnKeluarKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) dispose();
        else Valid.pindah(evt, BtnPrint, TCari);
    }
    private void BtnAllKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) { TCari.setText(""); runBackground(this::tampil); }
        else Valid.pindah(evt, BtnCari, BtnKeluar);
    }
    private void TCariKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) BtnCariActionPerformed(null);
        else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) BtnCari.requestFocus();
        else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP)   BtnKeluar.requestFocus();
    }
    private void KdPetugasKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) NmPetugas.setText(Sequel.CariPetugas(KdPetugas.getText()));
        else if (evt.getKeyCode() == KeyEvent.VK_UP)   btnPetugasActionPerformed(null);
        else Valid.pindah(evt, TCari, Tanggal);
    }
    private void TanggalKeyPressed(KeyEvent evt)   { Valid.pindah(evt, btnPetugas, Kategori); }
    private void KategoriKeyPressed(KeyEvent evt)  { Valid.pindah(evt, Tanggal, KdRuang); }
    private void KdRuangKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_ENTER || evt.getKeyCode() == KeyEvent.VK_F2
                || evt.getKeyCode() == KeyEvent.VK_UP) {
            btnRuanganActionPerformed();
        } else {
            Valid.pindah(evt, Kategori, Suhu);
        }
    }
    private void RuanganKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_ENTER || evt.getKeyCode() == KeyEvent.VK_F2
                || evt.getKeyCode() == KeyEvent.VK_UP) {
            btnRuanganActionPerformed();
        } else {
            Valid.pindah(evt, KdRuang, Suhu);
        }
    }
    private void SuhuKeyPressed(KeyEvent evt)       { Valid.pindah(evt, Ruangan, Kelembaban); }
    private void KelembabanKeyPressed(KeyEvent evt) { Valid.pindah(evt, Suhu, Keterangan); }
    private void KeteranganKeyPressed(KeyEvent evt) { Valid.pindah(evt, Kelembaban, BtnSimpan); }
    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) { isForm(); }

    // =========================================================================
    // Mouse (tabel)
    // =========================================================================

    private void tbObatMouseClicked(MouseEvent evt) {
        if (SwingUtilities.isLeftMouseButton(evt) && tabMode.getRowCount() != 0)
            try { getData(); } catch (NullPointerException e) { }
    }

    private void tbObatKeyReleased(KeyEvent evt) {
        if (tabMode.getRowCount() != 0) {
            int k = evt.getKeyCode();
            if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN)
                try { getData(); } catch (NullPointerException e) { }
        }
    }

    // =========================================================================
    // Popup menu actions
    // =========================================================================

    private void MnCetakActionPerformed(java.awt.event.ActionEvent evt) {
        if (tbObat.getSelectedRow() < 0) return;
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        java.util.Map<String, Object> param = new java.util.HashMap<>();
        param.put("namars",    akses.getnamars());
        param.put("alamatrs",  akses.getalamatrs());
        param.put("kotars",    akses.getkabupatenrs());
        param.put("propinsirs",akses.getpropinsirs());
        param.put("kontakrs",  akses.getkontakrs());
        param.put("emailrs",   akses.getemailrs());
        param.put("logo",      Sequel.cariGambar("select setting.logo from setting"));
        param.put("namapt",Sequel.cariIsi("select setting.nama_pt from setting"));

        // Filter berdasarkan nip + tanggal baris yang dipilih
        String nipPilih = val(tbObat.getSelectedRow(), 1);
        String tglPilih = val(tbObat.getSelectedRow(), 3);
        String qry = "select p.nip, COALESCE(pt.nama,'') as nama, p.tanggal, p.kategori, " +
                     "p.id_ruang, COALESCE(r.nama_ruang,'') as ruangan, p.suhu, p.kelembaban, COALESCE(p.keterangan,'') as keterangan " +
                     "from ppi_suhu_ruangan p left join petugas pt on p.nip=pt.nip " +
                     "left join ruang_audit_kepatuhan r on p.id_ruang=r.id_ruang " +
                     "where p.nip='" + nipPilih + "' and p.tanggal='" + tglPilih + "'";
        if (!pastikanJasper()) { this.setCursor(Cursor.getDefaultCursor()); return; }
        Valid.MyReportqry("rptPpiSuhuRuangan.jasper", "report",
                "::[ Pemantauan Suhu Ruangan ]::", qry, param);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void tampilGrafik(boolean batang, boolean putus) {
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Tidak ada data untuk ditampilkan pada grafik.");
            return;
        }

        // ── Build dataset dari baris tabel ────────────────────────────────────
        // Line chart  → seri "Suhu" + seri "Kelembaban" (satu sumbu, rentang 20–60 masih terbaca).
        //               Label X menyertakan inisial kategori (P/S/M) agar tetap terbaca.
        // Bar chart   → seri terpisah per kategori (Pagi/Siang/Malam) untuk perbandingan suhu.
        DefaultCategoryDataset dcd = new DefaultCategoryDataset();
        for (int r = 0; r < tabMode.getRowCount(); r++) {
            try {
                String tgl      = tabMode.getValueAt(r, 3).toString();
                String kategori = tabMode.getValueAt(r, 4).toString();
                double suhu     = Double.parseDouble(tabMode.getValueAt(r, 7).toString());
                // Inisial kategori: Pagi→P, Siang→S, Malam→M
                String inisial  = kategori.isEmpty() ? "" : kategori.substring(0, 1).toUpperCase();
                // Label sumbu X: "dd/MM HH:mm (P)"
                String label    = tgl.length() >= 16
                        ? tgl.substring(8,10) + "/" + tgl.substring(5,7)
                          + " " + tgl.substring(11,16) + " (" + inisial + ")"
                        : tgl;
                if (!batang) {
                    dcd.addValue(suhu, "Suhu (°C)", label);
                    try {
                        double lembab = Double.parseDouble(tabMode.getValueAt(r, 8).toString());
                        dcd.addValue(lembab, "Kelembaban (%)", label);
                    } catch (Exception ex) { /* kelembaban kosong → lewati */ }
                } else {
                    // Seri per kategori untuk grafik batang
                    dcd.addValue(suhu, kategori, label);
                }
            } catch (Exception ex) { /* skip baris kosong/null */ }
        }

        String tgl1    = tabMode.getValueAt(0, 3).toString().substring(0, 10);
        String tgl2    = tabMode.getValueAt(tabMode.getRowCount() - 1, 3).toString().substring(0, 10);
        String periode = tgl1.equals(tgl2) ? tgl1 : tgl1 + " s.d. " + tgl2;
        String judul   = "Grafik Suhu Ruangan   " + periode;

        // ── Buat chart ────────────────────────────────────────────────────────
        JFreeChart chart;
        if (!batang) {
            chart = ChartFactory.createLineChart(judul, null, "Suhu (°C) / Kelembaban (%)",
                    dcd, PlotOrientation.VERTICAL, true, true, false);

            CategoryPlot plot = chart.getCategoryPlot();
            LineAndShapeRenderer rend = new LineAndShapeRenderer();
            Ellipse2D.Double titik = new Ellipse2D.Double(-5, -5, 10, 10);

            // Stroke: lurus atau putus-putus
            BasicStroke strokeLurus = new BasicStroke(2.5f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
            BasicStroke strokePutus = new BasicStroke(2.5f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10f, new float[]{8f, 5f}, 0f);
            BasicStroke strokeAktif = putus ? strokePutus : strokeLurus;

            // Seri 0 "Suhu" biru tua, seri 1 "Kelembaban" hijau
            rend.setSeriesPaint(0, new Color(0, 70, 160));
            rend.setSeriesStroke(0, strokeAktif);
            rend.setSeriesShape(0, titik);
            rend.setSeriesShapesVisible(0, true);
            rend.setSeriesShapesFilled(0, true);

            rend.setSeriesPaint(1, new Color(34, 139, 34));
            rend.setSeriesStroke(1, strokeAktif);
            rend.setSeriesShape(1, titik);
            rend.setSeriesShapesVisible(1, true);
            rend.setSeriesShapesFilled(1, true);

            // Label nilai di setiap titik
            rend.setBaseItemLabelsVisible(true);
            rend.setBaseItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}",
                    new java.text.DecimalFormat("0.0")));
            rend.setBaseItemLabelFont(new Font("Tahoma", Font.BOLD, 9));
            rend.setBasePositiveItemLabelPosition(
                    new org.jfree.chart.labels.ItemLabelPosition(
                            org.jfree.chart.labels.ItemLabelAnchor.OUTSIDE12,
                            org.jfree.ui.TextAnchor.BOTTOM_CENTER));

            plot.setRenderer(rend);

            // Garis referensi batas suhu normal ruangan (20°C–26°C) — merah putus-putus
            float[] dash = {6f, 4f};
            BasicStroke dashedStroke = new BasicStroke(1.5f,
                    BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, dash, 0f);

            ValueMarker markerBawah = new ValueMarker(20.0, Color.RED, dashedStroke);
            markerBawah.setLabel("Min 20°C");
            markerBawah.setLabelFont(new Font("Tahoma", Font.PLAIN, 9));
            markerBawah.setLabelPaint(Color.RED);

            ValueMarker markerAtas = new ValueMarker(26.0, Color.RED, dashedStroke);
            markerAtas.setLabel("Max 26°C");
            markerAtas.setLabelFont(new Font("Tahoma", Font.PLAIN, 9));
            markerAtas.setLabelPaint(Color.RED);

            plot.addRangeMarker(markerBawah);
            plot.addRangeMarker(markerAtas);

            // Styling plot
            plot.setBackgroundPaint(Color.WHITE);
            plot.setRangeGridlinePaint(new Color(210, 210, 210));
            plot.setRangeGridlinesVisible(true);
            plot.setDomainGridlinesVisible(false);
            plot.setOutlineVisible(false);

            // X-axis: label miring 45°
            CategoryAxis domainAxis = plot.getDomainAxis();
            domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
            domainAxis.setTickLabelFont(new Font("Tahoma", Font.PLAIN, 8));
            domainAxis.setTickLabelPaint(new Color(60, 60, 60));
            domainAxis.setAxisLinePaint(new Color(180, 180, 180));

            // Y-axis: tidak mulai dari nol, tampilkan skala lebih jelas
            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            rangeAxis.setAutoRangeIncludesZero(false);
            rangeAxis.setTickLabelFont(new Font("Tahoma", Font.PLAIN, 9));

        } else {
            chart = ChartFactory.createBarChart(judul, null, "Suhu (°C)",
                    dcd, PlotOrientation.VERTICAL, true, true, false);

            CategoryPlot plot = chart.getCategoryPlot();
            BarRenderer rend = (BarRenderer) plot.getRenderer();
            rend.setMaximumBarWidth(0.06);

            for (int s = 0; s < dcd.getRowCount(); s++) {
                String nama = dcd.getRowKey(s).toString();
                Color warna;
                if      (nama.equalsIgnoreCase("Pagi"))  warna = new Color(34, 139, 34);
                else if (nama.equalsIgnoreCase("Siang")) warna = new Color(220, 100, 0);
                else                                     warna = new Color(0, 70, 160);
                rend.setSeriesPaint(s, warna);
            }

            rend.setBaseItemLabelsVisible(true);
            rend.setBaseItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}°C",
                    new java.text.DecimalFormat("0.0")));
            rend.setBaseItemLabelFont(new Font("Tahoma", Font.BOLD, 9));

            plot.setBackgroundPaint(Color.WHITE);
            plot.setRangeGridlinePaint(new Color(210, 210, 210));
            plot.setOutlineVisible(false);

            CategoryAxis domainAxis = plot.getDomainAxis();
            domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
            domainAxis.setTickLabelFont(new Font("Tahoma", Font.PLAIN, 8));

            NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
            rangeAxis.setAutoRangeIncludesZero(false);
            rangeAxis.setTickLabelFont(new Font("Tahoma", Font.PLAIN, 9));
        }

        // ── Kop surat & judul di-embed dalam chart (konsisten di layar & cetak) ──
        chart.setBackgroundPaint(new Color(248, 248, 248));
        chart.setTitle(new TextTitle(akses.getnamars(), new Font("Tahoma", Font.BOLD, 13)));
        chart.addSubtitle(new TextTitle(
                akses.getalamatrs() + ", " + akses.getkabupatenrs() + ", " + akses.getpropinsirs(),
                new Font("Tahoma", Font.PLAIN, 9)));
        chart.addSubtitle(new TextTitle(
                akses.getkontakrs() + "  |  Email: " + akses.getemailrs(),
                new Font("Tahoma", Font.PLAIN, 9)));

        TextTitle ttJudul = new TextTitle("GRAFIK SUHU RUANGAN   " + periode,
                new Font("Tahoma", Font.BOLD, 11));
        ttJudul.setFrame(new BlockBorder(2.0, 0.0, 0.0, 0.0, new Color(80, 80, 80)));
        ttJudul.setPadding(new RectangleInsets(5, 0, 2, 0));
        chart.addSubtitle(ttJudul);

        chart.addSubtitle(new TextTitle(
                "Rentang normal: suhu 20°C – 26°C, kelembaban 40% – 60%  |  " + tabMode.getRowCount() + " data",
                new Font("Tahoma", Font.ITALIC, 9)));

        chart.getLegend().setItemFont(new Font("Tahoma", Font.PLAIN, 10));
        chart.getLegend().setBackgroundPaint(new Color(248, 248, 248));

        // ── Tampilkan dalam JDialog (parent = form ini, selalu di depan) ─────
        java.awt.Frame parentFrame = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlgGrafik = new JDialog(parentFrame, "Grafik Suhu Ruangan – " + periode, false);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(900, 600));
        dlgGrafik.setContentPane(chartPanel);
        dlgGrafik.pack();
        dlgGrafik.setSize(940, 660);
        dlgGrafik.setLocationRelativeTo(this);
        dlgGrafik.setIconImage(new ImageIcon(getClass().getResource("/picture/addressbook-edit24.png")).getImage());
        dlgGrafik.setVisible(true);
    }

    // =========================================================================
    // Petugas dialog
    // =========================================================================

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {
        if (petugas == null || !petugas.isDisplayable()) {
            petugas = new DlgCariPetugas(null, false);
            petugas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            petugas.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if (petugas.getTable().getSelectedRow() != -1) {
                        KdPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 0).toString());
                        NmPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 1).toString());
                    }
                    KdPetugas.requestFocus();
                    petugas = null;
                }
            });
            petugas.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
            petugas.setLocationRelativeTo(internalFrame1);
        }
        if (petugas == null) return;
        if (!petugas.isVisible()) { petugas.isCek(); petugas.emptTeks(); }
        if (petugas.isVisible())  { petugas.toFront(); return; }
        petugas.setVisible(true);
    }

    private void btnRuanganActionPerformed() {
        DlgCariRuangAuditKepatuhan ruang = new DlgCariRuangAuditKepatuhan(null, false);
        ruang.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (ruang.getTable().getSelectedRow() != -1) {
                    KdRuang.setText(ruang.getTable().getValueAt(ruang.getTable().getSelectedRow(), 0).toString());
                    Ruangan.setText(ruang.getTable().getValueAt(ruang.getTable().getSelectedRow(), 1).toString());
                }
                KdRuang.requestFocus();
            }
        });
        ruang.emptTeks();
        ruang.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        ruang.setLocationRelativeTo(internalFrame1);
        ruang.setVisible(true);
    }

    private void formWindowOpened(java.awt.event.WindowEvent evt) {
        if (koneksiDB.CARICEPAT().equals("aktif")) {
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e)  { if (TCari.getText().length() > 2) runBackground(PpiSuhuRuangan.this::tampil); }
                @Override public void removeUpdate(DocumentEvent e)  { if (TCari.getText().length() > 2) runBackground(PpiSuhuRuangan.this::tampil); }
                @Override public void changedUpdate(DocumentEvent e) { if (TCari.getText().length() > 2) runBackground(PpiSuhuRuangan.this::tampil); }
            });
        }
    }

    // =========================================================================
    // Data
    // =========================================================================

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            ps = koneksi.prepareStatement(
                    "SELECT p.nip, COALESCE(pt.nama,''), p.tanggal, p.kategori, " +
                    "p.id_ruang, COALESCE(r.nama_ruang,''), p.suhu, p.kelembaban, COALESCE(p.keterangan,'') " +
                    "FROM ppi_suhu_ruangan p " +
                    "LEFT JOIN petugas pt ON p.nip=pt.nip " +
                    "LEFT JOIN ruang_audit_kepatuhan r ON p.id_ruang=r.id_ruang " +
                    "WHERE p.tanggal BETWEEN ? AND ? " +
                    "AND (p.id_ruang LIKE ? OR r.nama_ruang LIKE ? OR pt.nama LIKE ? " +
                    "OR p.kategori LIKE ? OR COALESCE(p.keterangan,'') LIKE ?) " +
                    "ORDER BY p.tanggal");
            try {
                String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem() + "") + " 00:00:00";
                String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem() + "") + " 23:59:59";
                String kata = "%" + TCari.getText().trim() + "%";
                ps.setString(1, tgl1); ps.setString(2, tgl2);
                ps.setString(3, kata); ps.setString(4, kata);
                ps.setString(5, kata); ps.setString(6, kata);
                ps.setString(7, kata);
                rs = ps.executeQuery();
                i = 1;
                while (rs.next()) {
                    tabMode.addRow(new Object[]{
                        i + "",
                        rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6),
                        rs.getString(7), rs.getString(8), rs.getString(9)
                    });
                    i++;
                }
            } catch (Exception e) { System.out.println("Notif tampil: " + e); }
            finally { if (rs != null) rs.close(); if (ps != null) ps.close(); }
        } catch (Exception e) { System.out.println("Notifikasi: " + e); }
        LCount.setText("" + tabMode.getRowCount());
    }

    public void emptTeks() {
        Suhu.setText(""); Kelembaban.setText(""); KdRuang.setText(""); Ruangan.setText(""); Keterangan.setText("");
        Tanggal.setDate(new Date());
        updateKategori(); // set kategori sesuai jam sekarang
        Suhu.requestFocus();
    }

    private void getData() {
        int row = tbObat.getSelectedRow();
        if (row < 0) return;
        KdPetugas.setText(val(row, 1));
        NmPetugas.setText(val(row, 2));
        Valid.SetTgl2(Tanggal, val(row, 3));
        Kategori.setSelectedItem(val(row, 4));
        KdRuang.setText(val(row, 5));
        Ruangan.setText(val(row, 6));
        Suhu.setText(val(row, 7));
        Kelembaban.setText(val(row, 8));
        Keterangan.setText(val(row, 9));
    }

    private String val(int row, int col) {
        Object v = tbObat.getValueAt(row, col);
        return v != null ? v.toString() : "";
    }

    /**
     * Kompilasi rptPpiSuhuRuangan.jrxml → .jasper jika belum ada atau jrxml lebih baru.
     * Return true jika .jasper siap dipakai.
     */
    private boolean pastikanJasper() {
        // [juli] 13 Nov 2026: pakai .jasper jadi bila ada. Kompilasi jrxml saat jalan tidak bisa di jre25
        // (tanpa modul jdk.compiler; ECJ bawaan Jasper 6.8 tak bisa membaca JDK modular), dan tanggal berkas
        // hasil sinkron Nextcloud bisa membuat .jrxml tampak lebih baru sehingga cetak gagal.
        java.io.File jrxml  = new java.io.File("./report/rptPpiSuhuRuangan.jrxml");
        java.io.File jasper = new java.io.File("./report/rptPpiSuhuRuangan.jasper");
        if (jasper.exists()) {
            return true;
        }
        try {
            net.sf.jasperreports.engine.JasperCompileManager
                    .compileReportToFile(jrxml.getPath(), jasper.getPath());
            return true;
        } catch (Throwable e) {
            System.out.println("Notifikasi : gagal compile " + jrxml.getName() + " : " + e);
            JOptionPane.showMessageDialog(null,
                    "File rptPpiSuhuRuangan.jasper belum tersedia.\n" +
                    "Silakan buka rptPpiSuhuRuangan.jrxml di Jaspersoft Studio,\n" +
                    "klik kanan → Compile, lalu simpan ke folder report/",
                    "Compile Report", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    private boolean pastikanJasperGrafik() {
        // [juli] 13 Nov 2026: pakai .jasper jadi bila ada. Kompilasi jrxml saat jalan tidak bisa di jre25
        // (tanpa modul jdk.compiler; ECJ bawaan Jasper 6.8 tak bisa membaca JDK modular), dan tanggal berkas
        // hasil sinkron Nextcloud bisa membuat .jrxml tampak lebih baru sehingga cetak gagal.
        java.io.File jrxml  = new java.io.File("./report/rptPpiSuhuRuanganGrafik.jrxml");
        java.io.File jasper = new java.io.File("./report/rptPpiSuhuRuanganGrafik.jasper");
        if (jasper.exists()) {
            return true;
        }
        try {
            net.sf.jasperreports.engine.JasperCompileManager
                    .compileReportToFile(jrxml.getPath(), jasper.getPath());
            return true;
        } catch (Throwable e) {
            System.out.println("Notifikasi : gagal compile " + jrxml.getName() + " : " + e);
            JOptionPane.showMessageDialog(null,
                    "File rptPpiSuhuRuanganGrafik.jasper belum tersedia.\n" +
                    "Silakan buka rptPpiSuhuRuanganGrafik.jrxml di Jaspersoft Studio,\n" +
                    "klik kanan → Compile, lalu simpan ke folder report/",
                    "Compile Report", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    private void MnCetakGrafikActionPerformed() {
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, tidak ada data yang bisa dicetak.");
            return;
        }
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        java.util.Map<String, Object> param = new java.util.HashMap<>();
        param.put("namars",     akses.getnamars());
        param.put("alamatrs",   akses.getalamatrs());
        param.put("kotars",     akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs",   akses.getkontakrs());
        param.put("emailrs",    akses.getemailrs());
        param.put("logo",       Sequel.cariGambar("select setting.logo from setting"));
        param.put("namapt",     Sequel.cariIsi("select setting.nama_pt from setting"));

        String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem() + "");
        String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem() + "");
        String kata = TCari.getText().trim();
        String qry;
        if (kata.isEmpty()) {
            qry = "select p.nip, COALESCE(pt.nama,'') as nama, p.tanggal, p.kategori, " +
                  "p.id_ruang, COALESCE(r.nama_ruang,'') as ruangan, p.suhu, p.kelembaban, COALESCE(p.keterangan,'') as keterangan " +
                  "from ppi_suhu_ruangan p left join petugas pt on p.nip=pt.nip " +
                  "left join ruang_audit_kepatuhan r on p.id_ruang=r.id_ruang " +
                  "where p.tanggal between '" + tgl1 + " 00:00:00' and '" + tgl2 + " 23:59:59' " +
                  "order by p.tanggal";
        } else {
            qry = "select p.nip, COALESCE(pt.nama,'') as nama, p.tanggal, p.kategori, " +
                  "p.id_ruang, COALESCE(r.nama_ruang,'') as ruangan, p.suhu, p.kelembaban, COALESCE(p.keterangan,'') as keterangan " +
                  "from ppi_suhu_ruangan p left join petugas pt on p.nip=pt.nip " +
                  "left join ruang_audit_kepatuhan r on p.id_ruang=r.id_ruang " +
                  "where p.tanggal between '" + tgl1 + " 00:00:00' and '" + tgl2 + " 23:59:59' " +
                  "and (p.id_ruang like '%" + kata + "%' or r.nama_ruang like '%" + kata + "%' " +
                  "or pt.nama like '%" + kata + "%' " +
                  "or p.kategori like '%" + kata + "%' or COALESCE(p.keterangan,'') like '%" + kata + "%') " +
                  "order by p.tanggal";
        }
        if (!pastikanJasperGrafik()) { this.setCursor(Cursor.getDefaultCursor()); return; }
        Valid.MyReportqry("rptPpiSuhuRuanganGrafik.jasper", "report",
                "::[ Grafik Suhu Ruangan ]::", qry, param);
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void isForm() {
        if (ChkInput.isSelected()) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH, 96));
            FormInput.setVisible(true);
            ChkInput.setVisible(true);
        } else {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH, 20));
            FormInput.setVisible(false);
            ChkInput.setVisible(true);
        }
    }

    public void isCek() {
        BtnSimpan.setEnabled(akses.getppi_suhu_ruangan());
        BtnHapus.setEnabled(akses.getppi_suhu_ruangan());
        BtnEdit.setEnabled(akses.getppi_suhu_ruangan());
        if (akses.getjml2() >= 1) {
            KdPetugas.setEditable(false);
            btnPetugas.setEnabled(false);
            KdPetugas.setText(akses.getkode());
            NmPetugas.setText(Sequel.CariPetugas(KdPetugas.getText()));
        }
    }

    private void runBackground(Runnable task) {
        if (ceksukses) return;
        if (executor.isShutdown() || executor.isTerminated() || !isDisplayable()) return;
        ceksukses = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            executor.submit(() -> {
                try { task.run(); }
                finally {
                    ceksukses = false;
                    SwingUtilities.invokeLater(() -> { if (isDisplayable()) setCursor(Cursor.getDefaultCursor()); });
                }
            });
        } catch (RejectedExecutionException ex) { ceksukses = false; }
    }

    @Override public void dispose() { executor.shutdownNow(); super.dispose(); }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            PpiSuhuRuangan d = new PpiSuhuRuangan(new javax.swing.JFrame(), true);
            d.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosing(java.awt.event.WindowEvent e) { System.exit(0); }
            });
            d.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPopupMenu  jPopupMenu1;
    private javax.swing.JMenuItem   MnGrafikLine, MnGrafikLinePutus, MnGrafikBatang, MnCetak, MnCetakGrafik;
    private widget.Button    BtnAll, BtnBatal, BtnCari, BtnEdit, BtnHapus, BtnKeluar, BtnPrint, BtnSimpan;
    private widget.CekBox    ChkInput;
    private widget.Tanggal   DTPCari1, DTPCari2;
    private widget.PanelBiasa FormInput;
    private widget.ComboBox  Kategori;
    private widget.TextBox   KdPetugas, KdRuang, Kelembaban, Keterangan;
    private widget.Label     LCount;
    private widget.TextBox   NmPetugas;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox   Ruangan;
    private widget.ScrollPane Scroll;
    private widget.TextBox   Suhu;
    private widget.TextBox   TCari;
    private widget.Tanggal   Tanggal;
    private widget.Button    btnPetugas, btnRuangan;
    private widget.InternalFrame internalFrame1;
    private widget.Label     jLabel10, jLabel16, jLabel19, jLabel21, jLabel3;
    private widget.Label     jLabel5, jLabel6, jLabel7, jLabel8, jLblKategori, jLblKelembaban;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi  panelGlass8, panelGlass9;
    private widget.Table     tbObat;
    // End of variables declaration//GEN-END:variables
}
