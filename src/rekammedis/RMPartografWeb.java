package rekammedis;

import fungsi.akses;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Partograf WHO versi Java yang memakai TABEL WEB (partograf_identitas, partograf_kala12,
 * partograf_catatan_persalinan, partograf_observasi_kala4) tanpa perubahan database.
 * Dipakai untuk uji lewat menu terpisah "Partograf Java (Uji)".
 *
 * Tampilan (28 Nov 2026, Java 25 + FlatLaf):
 *  - kepala: identitas pasien + ringkasan status (pembukaan terakhir, posisi terhadap garis waspada/bertindak,
 *    DJJ terakhir, pengingat jadwal pemantauan yang terlambat);
 *  - tab Observasi: kiri isian cepat SATU jam untuk banyak parameter (PanelObservasiCepat),
 *    kanan grafik + riwayat semua observasi (klik = sorot di grafik, klik 2x = edit jam itu);
 *  - tab Data Awal (waktu mulai observasi) dan Catatan Persalinan (Lembar 2).
 * Aturan data = webapps/partograf/lembar1.php + partograf_api.php (lewat PanelParameterWeb.Spec & PartografWebDao).
 */
public final class RMPartografWeb extends JDialog implements PanelParameterWeb.Konteks {

    private final Connection koneksi = koneksiDB.condb();
    private final SimpleDateFormat fTgl = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat fJam = new SimpleDateFormat("HH:mm");
    private final SimpleDateFormat fJamSaja = new SimpleDateFormat("HH:mm");
    private final SimpleDateFormat fTglJam = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
    private final SimpleDateFormat fTampil = new SimpleDateFormat("dd-MM-yyyy HH:mm");

    private String noRawat = "";
    private String nip = "";
    private PartografWebDao.Identitas identitas;
    private List<Map<String, Object>> baris = new ArrayList<>();
    private PartografWebGrafik.Data dataGrafik = new PartografWebGrafik.Data();
    private String idSorot;
    private boolean boleh = true;       // hak akses form
    private boolean pemilikOk = true;   // pemilik data (identitas.nip)
    private final List<PanelParameterWeb.Spec> semuaSpec = PanelParameterWeb.daftarParameter();

    // ---- kepala ----
    private final JLabel lblNama = new JLabel(" ");
    private final JLabel lblInfo = new JLabel(" ");
    private final PanelObservasiCepat.Pil pilMulai = new PanelObservasiCepat.Pil();
    private final PanelObservasiCepat.Pil pilKemajuan = new PanelObservasiCepat.Pil();
    private final PanelObservasiCepat.Pil pilGaris = new PanelObservasiCepat.Pil();
    private final PanelObservasiCepat.Pil pilDjj = new PanelObservasiCepat.Pil();
    private final PanelObservasiCepat.Pil pilPengingat = new PanelObservasiCepat.Pil();
    private final PanelObservasiCepat.Pil pilCekData = new PanelObservasiCepat.Pil();   // data janggal (mis. pembukaan turun)
    private final PanelObservasiCepat.Pil pilAkses = new PanelObservasiCepat.Pil();

    private final JTabbedPane tab = new widget.TabPane();
    private final PanelObservasiCepat panelObs = new PanelObservasiCepat(this, () -> tab.setSelectedIndex(1));
    private final PanelCatatanPersalinanWeb panelCatatan = new PanelCatatanPersalinanWeb();
    private final javax.swing.Timer jamDinding = new javax.swing.Timer(60000, e -> detik());

    // ---- tab data awal / waktu mulai ----
    private final widget.Tanggal spMulai = spinner();
    private final JCheckBox ckKetuban = cek("Ketuban pecah sejak");
    private final widget.Tanggal spKetuban = spinner();
    private final JCheckBox ckMulas = cek("Mulas sejak");
    private final widget.Tanggal spMulas = spinner();
    private final JTextField tfKet = new widget.TextBox(34);
    private final widget.Button btnSimpanIdentitas = PanelParameterWeb.tombol("Simpan Waktu Mulai", "/picture/save-16x16.png");
    private final JLabel lblIdentitas = new JLabel(" ");

    // ---- riwayat semua observasi ----
    private static final int K_DJJ = 2, K_KETUBAN = 3, K_NADI = 8, K_TD = 9, K_SUHU = 10;
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Waktu", "Jam ke-", "DJJ", "Ketuban", "Molase",
        "Pembukaan", "Turun", "Kontraksi", "Nadi", "TD", "Suhu", "Oks U/L", "Tetes", "U.Prot", "U.Aseton", "U.Vol", "Obat", "Dosis/IV",
        "Catatan", "Petugas", "ID"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = buatTabel(model);
    private final JLabel lblJumlah = new JLabel(" ");
    private final PanelGrafik panelGrafik = new PanelGrafik();
    private final widget.ScrollPane scrollGrafik = new widget.ScrollPane();
    private final JLabel lblZoom = new JLabel(" ");
    private final widget.Button btnLebarkan = PanelParameterWeb.tombol("Lebarkan Grafik", "");
    private JSplitPane utama;
    private int letakPembagi = 470;

    private static widget.Tanggal spinner() {
        widget.Tanggal s = new widget.Tanggal();
        s.setDisplayFormat("dd-MM-yyyy HH:mm");
        s.setPreferredSize(new Dimension(150, 23));
        return s;
    }

    private static widget.CekBox cek(String teks) {
        widget.CekBox c = new widget.CekBox();
        c.setText(teks);
        return c;
    }

    private static JTable buatTabel(DefaultTableModel m) {
        widget.Table t = new widget.Table();
        t.setModel(m);
        return t;
    }

    public RMPartografWeb(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("Partograf WHO - Java (Uji) - tabel web");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        widget.InternalFrame internalFrame1 = new widget.InternalFrame();
        internalFrame1.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(240, 245, 235)),
                "::[ Partograf WHO - Java (Uji) - tabel web ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION, new Font("Tahoma", 0, 11), new Color(50, 50, 50)));
        internalFrame1.setLayout(new BorderLayout(0, 0));
        getContentPane().add(internalFrame1, BorderLayout.CENTER);

        internalFrame1.add(buatKepala(), BorderLayout.PAGE_START);

        tab.addTab("Observasi & Grafik", buatTabObservasi());
        tab.addTab("Waktu Mulai & Data Awal", buatTabIdentitas());
        tab.addTab("Catatan Persalinan (Lembar 2)", panelCatatan);
        tab.setToolTipTextAt(0, "Catat observasi kala I dan lihat grafik partograf");
        tab.setToolTipTextAt(1, "Titik 0 observasi: tanggal & jam mulai, ketuban pecah, mulas");
        internalFrame1.add(tab, BorderLayout.CENTER);

        widget.panelisi bawah = new widget.panelisi();
        bawah.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        widget.Button btnMuat = PanelParameterWeb.tombol("Muat Ulang", "/picture/refresh.png");
        btnMuat.setToolTipText("Muat ulang data dari database (mis. bila diisi juga lewat web)");
        btnMuat.addActionListener(e -> {
            muatSemua();
            if (panelCatatan.adaPerubahan() && JOptionPane.showConfirmDialog(this, "Catatan Persalinan (Lembar 2) punya perubahan yang belum disimpan.\n"
                    + "Muat ulang Lembar 2 juga (perubahan dibuang)?", "Muat Ulang", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            panelCatatan.muat(noRawat, nip, boleh);
        });
        widget.Button btnCetak = PanelParameterWeb.tombol("Cetak", "/picture/b_print.png");
        btnCetak.setMnemonic('T');
        btnCetak.setToolTipText("Alt+T");
        btnCetak.addActionListener(e -> cetak());
        widget.Button keluar = PanelParameterWeb.tombol("Keluar", "/picture/exit.png");
        keluar.setMnemonic('K');
        keluar.setToolTipText("Alt+K");
        keluar.addActionListener(e -> {
            if (panelCatatan.adaPerubahan() && JOptionPane.showConfirmDialog(this, "Catatan Persalinan (Lembar 2) punya perubahan yang belum disimpan.\n"
                    + "Tetap keluar (perubahan dibuang)?", "Keluar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            dispose();
        });
        bawah.add(btnMuat);
        bawah.add(btnCetak);
        bawah.add(keluar);
        internalFrame1.add(bawah, BorderLayout.PAGE_END);

        btnSimpanIdentitas.addActionListener(e -> simpanIdentitas());
        ckKetuban.addActionListener(e -> spKetuban.setEnabled(ckKetuban.isSelected()));
        ckMulas.addActionListener(e -> spMulas.setEnabled(ckMulas.isSelected()));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = tabel.getSelectedRow();
            idSorot = r < 0 ? null : String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(r), model.getColumnCount() - 1));
            panelGrafik.repaint();
        });
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) editTerpilih(); }
        });
        jamDinding.setRepeats(true);
        setSize(1180, 720);
    }

    @Override public void dispose() {
        jamDinding.stop();
        super.dispose();
    }

    // ================= UI =================
    private JPanel buatKepala() {
        JPanel atas = new JPanel(new BorderLayout(10, 0));
        atas.setBackground(widget.TemaKhanza.BIRU_MUDA);
        atas.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        JPanel kiri = new JPanel(new BorderLayout(0, 1));
        kiri.setOpaque(false);
        lblNama.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblNama.setForeground(widget.TemaKhanza.TEKS);
        lblInfo.setForeground(PanelObservasiCepat.C_REDUP);
        kiri.add(lblNama, BorderLayout.NORTH);
        kiri.add(lblInfo, BorderLayout.SOUTH);
        atas.add(kiri, BorderLayout.WEST);
        // dua baris: status klinis di atas, pengingat & mode akses di bawah (satu baris FlowLayout terpotong bila layar sempit)
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        chips.setOpaque(false);
        chips.add(pilMulai);
        chips.add(pilKemajuan);
        chips.add(pilGaris);
        chips.add(pilDjj);
        JPanel chips2 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        chips2.setOpaque(false);
        chips2.add(pilAkses);
        chips2.add(pilCekData);
        chips2.add(pilPengingat);
        JPanel kanan = new JPanel(new BorderLayout(0, 2));
        kanan.setOpaque(false);
        kanan.add(chips, BorderLayout.NORTH);
        kanan.add(chips2, BorderLayout.SOUTH);
        atas.add(kanan, BorderLayout.CENTER);
        return atas;
    }

    private JPanel buatTabIdentitas() {
        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(14, 18, 16, 18)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        JLabel judul = new JLabel("Waktu Mulai Observasi");
        judul.setFont(new Font("Tahoma", Font.BOLD, 14));
        judul.setForeground(widget.TemaKhanza.AKSEN);
        c.gridx = 0; c.gridy = y++; c.gridwidth = 2; kartu.add(judul, c);
        JLabel panduan = new JLabel("<html><div style='width:460px'>Isi waktu pasien mulai diobservasi (fase aktif, pembukaan &ge; 4 cm), "
                + "lalu klik <b>Simpan Waktu Mulai</b>. Waktu ini menjadi <b>titik 0</b> sebelum ada data pembukaan serviks. "
                + "Centang <i>Ketuban pecah</i> / <i>Mulas</i> hanya bila diketahui.</div></html>");
        panduan.setForeground(PanelObservasiCepat.C_REDUP);
        c.gridy = y++; c.insets = new Insets(0, 5, 10, 5); kartu.add(panduan, c);
        c.insets = new Insets(5, 5, 5, 5);
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = y; kartu.add(bold("Tanggal & jam mulai *"), c);
        c.gridx = 1; kartu.add(spMulai, c);
        y++;
        c.gridx = 0; c.gridy = y; kartu.add(ckKetuban, c);
        c.gridx = 1; kartu.add(spKetuban, c);
        y++;
        c.gridx = 0; c.gridy = y; kartu.add(ckMulas, c);
        c.gridx = 1; kartu.add(spMulas, c);
        y++;
        c.gridx = 0; c.gridy = y; kartu.add(bold("Keterangan tambahan"), c);
        c.gridx = 1; kartu.add(tfKet, c);
        y++;
        btnSimpanIdentitas.putClientProperty("JButton.buttonType", null);
        btnSimpanIdentitas.putClientProperty("FlatLaf.style", "background: #2E6FA0; foreground: #FFFFFF; font: bold; arc: 10");
        btnSimpanIdentitas.setPreferredSize(new Dimension(190, 30));
        c.gridx = 1; c.gridy = y++; c.insets = new Insets(12, 5, 5, 5); kartu.add(btnSimpanIdentitas, c);
        lblIdentitas.setForeground(PanelObservasiCepat.C_REDUP);
        c.gridx = 0; c.gridy = y; c.gridwidth = 2; c.insets = new Insets(8, 5, 0, 5); kartu.add(lblIdentitas, c);

        JPanel luar = new JPanel(new GridBagLayout());
        luar.setBackground(widget.TemaKhanza.ZEBRA);
        GridBagConstraints l = new GridBagConstraints();
        l.anchor = GridBagConstraints.NORTH;
        l.insets = new Insets(24, 0, 0, 0);
        l.weightx = 1; l.weighty = 1;
        luar.add(kartu, l);
        return luar;
    }

    private static JLabel bold(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Tahoma", Font.BOLD, 12));
        return l;
    }

    private JPanel buatTabObservasi() {
        // ----- riwayat semua observasi -----
        widget.ScrollPane st = new widget.ScrollPane();
        st.setViewportView(tabel);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabel.setRowHeight(24);
        tabel.setDefaultRenderer(Object.class, new RendererObservasi());
        int[] lebar = {110, 55, 40, 55, 50, 70, 45, 85, 40, 60, 45, 55, 45, 50, 60, 50, 90, 80, 140, 110, 0};
        for (int i = 0; i < lebar.length; i++) {
            if (lebar[i] == 0) {
                tabel.getColumnModel().getColumn(i).setMinWidth(0);
                tabel.getColumnModel().getColumn(i).setMaxWidth(0);
            } else {
                tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
            }
        }
        JPanel alat = new JPanel(new BorderLayout());
        alat.setBackground(Color.WHITE);
        alat.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 4));
        JLabel jr = new JLabel("Riwayat Observasi");
        jr.setFont(new Font("Tahoma", Font.BOLD, 12));
        jr.setForeground(widget.TemaKhanza.AKSEN);
        lblJumlah.setForeground(PanelObservasiCepat.C_REDUP);
        JPanel kiriAlat = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        kiriAlat.setOpaque(false);
        kiriAlat.add(jr);
        kiriAlat.add(lblJumlah);
        alat.add(kiriAlat, BorderLayout.WEST);
        JPanel kananAlat = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        kananAlat.setOpaque(false);
        widget.Button btnEdit = PanelParameterWeb.tombol("Edit Jam Ini", "/picture/inventaris.png");
        btnEdit.setMnemonic('G');
        btnEdit.setToolTipText("Muat semua parameter pada jam terpilih ke isian kiri (Alt+G, atau klik 2x baris)");
        btnEdit.addActionListener(e -> editTerpilih());
        widget.Button btnHapus = PanelParameterWeb.tombol("Hapus Jam Ini", "/picture/stop_f2.png");
        btnHapus.setMnemonic('H');
        btnHapus.setToolTipText("Hapus SEMUA parameter pada jam terpilih (Alt+H)");
        btnHapus.setForeground(PanelObservasiCepat.C_BAHAYA);
        btnHapus.addActionListener(e -> hapusTerpilih());
        kananAlat.add(btnEdit);
        kananAlat.add(btnHapus);
        alat.add(kananAlat, BorderLayout.EAST);
        JPanel riwayat = new JPanel(new BorderLayout());
        riwayat.add(alat, BorderLayout.NORTH);
        riwayat.add(st, BorderLayout.CENTER);

        // ----- grafik: dapat diperbesar & digulir -----
        JPanel pg = new JPanel(new BorderLayout());
        pg.setBackground(Color.WHITE);
        JPanel alatGrafik = new JPanel(new BorderLayout());
        alatGrafik.setBackground(Color.WHITE);
        alatGrafik.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(2, 8, 2, 4)));
        JLabel jg = new JLabel("Grafik Partograf WHO");
        jg.setFont(new Font("Tahoma", Font.BOLD, 12));
        jg.setForeground(widget.TemaKhanza.AKSEN);
        jg.setToolTipText("Klik = sorot di riwayat \u00B7 klik 2x = edit jam itu \u00B7 Ctrl+roda mouse = perbesar/perkecil");
        JPanel kiriG = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        kiriG.setOpaque(false);
        kiriG.add(jg);
        kiriG.add(javax.swing.Box.createHorizontalStrut(10));
        kiriG.add(btnLebarkan);
        alatGrafik.add(kiriG, BorderLayout.WEST);
        JPanel kananG = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        kananG.setOpaque(false);
        widget.Button bKecil = PanelParameterWeb.tombol(" - ", "/picture/zoom-out.png");
        bKecil.setToolTipText("Perkecil grafik (Ctrl+roda mouse)");
        bKecil.addActionListener(e -> panelGrafik.ubahZoom(1 / 1.2));
        lblZoom.setPreferredSize(new Dimension(48, 23));
        lblZoom.setHorizontalAlignment(JLabel.CENTER);
        lblZoom.setForeground(PanelObservasiCepat.C_REDUP);
        widget.Button bBesar = PanelParameterWeb.tombol(" + ", "/picture/zoom-in.png");
        bBesar.setToolTipText("Perbesar grafik (Ctrl+roda mouse)");
        bBesar.addActionListener(e -> panelGrafik.ubahZoom(1.2));
        widget.Button bLebar = PanelParameterWeb.tombol("Pas Lebar", "");
        bLebar.setToolTipText("Grafik selebar panel, gulir ke bawah untuk melihat semua bagian");
        bLebar.addActionListener(e -> panelGrafik.setMode(PanelGrafik.PAS_LEBAR));
        widget.Button bLayar = PanelParameterWeb.tombol("Pas Layar", "");
        bLayar.setToolTipText("Seluruh grafik muat dalam panel tanpa digulir");
        bLayar.addActionListener(e -> panelGrafik.setMode(PanelGrafik.PAS_LAYAR));
        btnLebarkan.setToolTipText("Sembunyikan / tampilkan isian observasi agar grafik lebih lebar");
        btnLebarkan.addActionListener(e -> lebarkanGrafik());
        // lebar tetap = teks terpanjang, supaya tidak terpotong saat teksnya berganti
        btnLebarkan.setText("Tampilkan Isian");
        int lb = btnLebarkan.getPreferredSize().width;
        btnLebarkan.setText("Lebarkan Grafik");
        Dimension ub = new Dimension(Math.max(lb, btnLebarkan.getPreferredSize().width) + 12, 23);
        btnLebarkan.setPreferredSize(ub);
        btnLebarkan.setMinimumSize(ub);
        kananG.add(bKecil);
        kananG.add(lblZoom);
        kananG.add(bBesar);
        kananG.add(bLebar);
        kananG.add(bLayar);
        alatGrafik.add(kananG, BorderLayout.EAST);
        pg.add(alatGrafik, BorderLayout.NORTH);
        scrollGrafik.setViewportView(panelGrafik);
        scrollGrafik.setBorder(BorderFactory.createEmptyBorder());
        scrollGrafik.getViewport().setBackground(Color.WHITE);
        scrollGrafik.getVerticalScrollBar().setUnitIncrement(24);
        scrollGrafik.getHorizontalScrollBar().setUnitIncrement(24);
        scrollGrafik.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { panelGrafik.revalidate(); panelGrafik.repaint(); panelGrafik.perbaruiLabel(); }
        });
        pg.add(scrollGrafik, BorderLayout.CENTER);

        JSplitPane kanan = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pg, riwayat);
        kanan.setResizeWeight(0.75);
        kanan.setDividerSize(6);
        kanan.setBorder(BorderFactory.createEmptyBorder());

        panelObs.setMinimumSize(new Dimension(0, 200));
        panelObs.setPreferredSize(new Dimension(470, 400));
        utama = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelObs, kanan);
        utama.setResizeWeight(0);
        utama.setDividerSize(8);
        utama.setOneTouchExpandable(true);
        utama.setBorder(BorderFactory.createEmptyBorder());
        utama.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY,
                e -> btnLebarkan.setText(utama.getDividerLocation() > 10 ? "Lebarkan Grafik" : "Tampilkan Isian"));
        panelGrafik.perbaruiLabel();
        JPanel p = new JPanel(new BorderLayout());
        p.add(utama, BorderLayout.CENTER);
        return p;
    }

    /** Pewarnaan sel: nilai tidak lazim merah, ketuban mekonium/darah jingga. */
    private final class RendererObservasi extends fungsi.WarnaTable {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, fokus, row, col);
            Color fg = sel ? t.getSelectionForeground() : widget.TemaKhanza.TEKS;
            boolean tebal = false;
            String s = v == null ? "" : v.toString().trim();
            if (!sel && !s.isEmpty()) {
                String klinis = null;
                try {
                    if (col == K_DJJ) klinis = PanelObservasiCepat.cekKlinis("djj", Double.parseDouble(s));
                    else if (col == K_NADI) klinis = PanelObservasiCepat.cekKlinis("nadi", Double.parseDouble(s));
                    else if (col == K_SUHU) klinis = PanelObservasiCepat.cekKlinis("suhu", Double.parseDouble(s.replace(',', '.')));
                    else if (col == K_TD) {
                        String[] p = s.split("/");
                        klinis = PanelObservasiCepat.cekKlinis("sis", Double.parseDouble(p[0]));
                        if (klinis == null && p.length > 1) klinis = PanelObservasiCepat.cekKlinis("dia", Double.parseDouble(p[1]));
                    }
                } catch (Exception e) {
                    klinis = null;
                }
                if (klinis != null) { fg = PanelObservasiCepat.C_BAHAYA; tebal = true; }
                if (col == K_KETUBAN && (s.equals("M") || s.equals("D"))) { fg = PanelObservasiCepat.C_WASPADA; tebal = true; }
            }
            c.setForeground(fg);
            c.setFont(c.getFont().deriveFont(tebal ? Font.BOLD : Font.PLAIN));
            if (c instanceof JLabel && col > 0 && col < 16) ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
            else if (c instanceof JLabel) ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
            return c;
        }
    }

    // ================= Panel grafik =================
    /** Sembunyikan / tampilkan panel isian kiri supaya grafik mendapat ruang penuh. */
    private void lebarkanGrafik() {
        if (utama == null) return;
        if (utama.getDividerLocation() > 10) {
            letakPembagi = utama.getDividerLocation();
            utama.setDividerLocation(0);
        } else {
            utama.setDividerLocation(Math.max(420, letakPembagi));
        }
    }

    /**
     * Grafik di dalam scroll. Mode: PAS_LEBAR (bawaan, selebar panel lalu digulir ke bawah),
     * PAS_LAYAR (seluruh grafik muat), MANUAL (zoom tetap, digulir dua arah).
     * Gambar selalu dilukis ulang dari data terbaru (dataGrafik) setiap muatSemua().
     */
    private final class PanelGrafik extends JPanel implements javax.swing.Scrollable {
        static final int PAS_LEBAR = 0, PAS_LAYAR = 1, MANUAL = 2;
        private int mode = PAS_LEBAR;
        private double zoom = 1.0;

        PanelGrafik() {
            setBackground(Color.WHITE);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    double s = skala();
                    String id = PartografWebGrafik.idPadaTitik(dataGrafik, (e.getX() - geserX()) / s, (e.getY() - 2) / s);
                    if (id == null) return;
                    pilihBarisId(id);
                    if (e.getClickCount() == 2) editTerpilih();
                }
            });
            addMouseWheelListener(e -> {
                if (e.isControlDown()) {
                    ubahZoom(e.getWheelRotation() < 0 ? 1.1 : 1 / 1.1);
                } else {
                    java.awt.Container sp = javax.swing.SwingUtilities.getAncestorOfClass(javax.swing.JScrollPane.class, this);
                    if (sp != null) sp.dispatchEvent(javax.swing.SwingUtilities.convertMouseEvent(this, e, sp));
                }
            });
        }

        private Dimension ruang() {
            java.awt.Container v = getParent();
            if (v instanceof javax.swing.JViewport) return ((javax.swing.JViewport) v).getExtentSize();
            return getSize();
        }

        double skala() {
            Dimension r = ruang();
            double sl = (r.width - 8) / (double) PartografWebGrafik.W;
            switch (mode) {
                case PAS_LAYAR: return Math.max(0.3, Math.min(sl, (r.height - 6) / (double) PartografWebGrafik.H));
                case MANUAL: return zoom;
                default: return Math.max(0.5, sl);
            }
        }

        void setMode(int m) {
            mode = m;
            perbaruiLabel();
            revalidate();
            repaint();
        }

        void ubahZoom(double faktor) {
            double lama = skala();
            zoom = Math.max(0.5, Math.min(4.0, lama * faktor));
            setMode(MANUAL);
        }

        void perbaruiLabel() {
            lblZoom.setText(Math.round(skala() * 100) + "%");
            lblZoom.setToolTipText(mode == PAS_LEBAR ? "Mode: pas lebar" : mode == PAS_LAYAR ? "Mode: pas layar" : "Mode: zoom manual");
        }

        double geserX() { return Math.max(4, (getWidth() - PartografWebGrafik.W * skala()) / 2); }

        @Override protected void paintComponent(java.awt.Graphics g0) {
            super.paintComponent(g0);
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(java.awt.RenderingHints.KEY_STROKE_CONTROL, java.awt.RenderingHints.VALUE_STROKE_PURE);
            double s = skala();
            g.translate(geserX(), 2);
            g.scale(s, s);
            PartografWebGrafik.lukis(g, dataGrafik, true, idSorot);
            g.dispose();
        }

        @Override public Dimension getPreferredSize() {
            double s = skala();
            Dimension r = ruang();
            int w = (int) Math.ceil(PartografWebGrafik.W * s) + 8, h = (int) Math.ceil(PartografWebGrafik.H * s) + 6;
            if (mode == PAS_LAYAR) return new Dimension(Math.max(1, r.width), Math.max(1, r.height));
            if (mode == PAS_LEBAR) return new Dimension(Math.max(1, r.width), h);
            return new Dimension(w, h);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return new Dimension(300, 420); }
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return o == javax.swing.SwingConstants.VERTICAL ? r.height - 40 : r.width - 40;
        }
        @Override public boolean getScrollableTracksViewportWidth() {
            return mode != MANUAL || (getParent() instanceof javax.swing.JViewport && getParent().getWidth() > getPreferredSize().width);
        }
        @Override public boolean getScrollableTracksViewportHeight() {
            return mode == PAS_LAYAR || (getParent() instanceof javax.swing.JViewport && getParent().getHeight() > getPreferredSize().height);
        }
    }

    // ================= Konteks untuk PanelObservasiCepat =================
    @Override public Connection koneksi() { return koneksi; }
    @Override public String noRawat() { return noRawat; }
    @Override public String nip() { return nip; }
    @Override public boolean bolehEdit() { return boleh && pemilikOk; }
    @Override public Date waktuMulai() { return PartografWebDao.waktuMulai(identitas, baris); }
    @Override public List<Map<String, Object>> baris() { return baris; }
    @Override public void segarkan() { muatSemua(); }

    // ================= Hak akses & muat =================
    /** Dipanggil menu sebelum setNoRm. */
    public void isCek() {
        boleh = akses.getpartograf();
        nip = akses.getkode();
        btnSimpanIdentitas.setEnabled(boleh);
    }

    public void emptTeks() { }

    public void setNoRm(String noRawat, Date tgl2) {
        this.noRawat = noRawat == null ? "" : noRawat.trim();
        muatSemua();
        panelCatatan.muat(this.noRawat, nip, boleh);   // Lembar 2 dimuat sekali saat form dibuka
        tab.setSelectedIndex(identitas != null || !baris.isEmpty() ? 0 : 1);
        jamDinding.start();
    }

    private void muatSemua() {
        try {
            PartografWebDao.Pasien p = PartografWebDao.pasien(koneksi, noRawat);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Pasien tidak ditemukan untuk No.Rawat " + noRawat);
                return;
            }
            String namaPetugas = PartografWebDao.namaPetugas(koneksi, nip);
            lblNama.setText(p.nama);
            lblInfo.setText("No.RM " + p.noRM + "   ·   No.Rawat " + noRawat + "   ·   " + p.umur + " th (lahir " + p.tglLahir + ")"
                    + "   ·   Petugas: " + (namaPetugas.isEmpty() ? nip : namaPetugas));
            identitas = PartografWebDao.identitas(koneksi, noRawat);
            baris = PartografWebDao.kala12(koneksi, noRawat);
            pemilikOk = PartografWebDao.bolehEdit(identitas, nip);
            terapkanStatus();
            isiIdentitas();
            isiTabel();
            hitungGrafik();
            panelObs.segarkan();
            perbaruiRingkasan();
        } catch (Exception e) {
            System.out.println("Notif Partograf Web : " + e);
            JOptionPane.showMessageDialog(this, "Gagal memuat data partograf : " + e.getMessage());
        }
    }

    private void terapkanStatus() {
        btnSimpanIdentitas.setEnabled(boleh && pemilikOk);
        if (!boleh) {
            pilAkses.set("Mode lihat: tanpa hak akses partograf", PanelObservasiCepat.C_BAHAYA, PanelObservasiCepat.BG_BAHAYA);
        } else if (!pemilikOk) {
            pilAkses.set("Mode lihat: milik " + PartografWebDao.namaPetugas(koneksi, identitas.nip), PanelObservasiCepat.C_BAHAYA,
                    PanelObservasiCepat.BG_BAHAYA);
            pilAkses.setToolTipText("Hanya " + identitas.nip + " yang dapat mengedit data partograf ini.");
        } else {
            pilAkses.set("", null, null);
        }
    }

    /** Ringkasan status di kepala form. */
    private void perbaruiRingkasan() {
        Date mulai = waktuMulai();
        if (mulai == null) {
            pilMulai.set("Belum mulai observasi", PanelObservasiCepat.C_WASPADA, PanelObservasiCepat.BG_WASPADA);
            panelCatatan.setSaranGarisWaspada(null);
            pilCekData.set("", null, null);
            pilKemajuan.set("", null, null);
            pilGaris.set("", null, null);
            pilDjj.set("", null, null);
            pilPengingat.set("", null, null);
            return;
        }
        perbaruiWaktuBerjalan();
        // pembukaan terakhir & posisi terhadap garis waspada / bertindak
        PartografWebGrafik.Obs akhir = null;
        boolean pernahWaspada = false;   // saran pertanyaan 9 Lembar 2: pernah di kanan garis waspada sebelum lengkap
        boolean pernahBertindak = false;
        PartografWebGrafik.Obs maks = null, janggal = null;   // pembukaan tidak mungkin mengecil: tanda salah tanggal/jam/pasien
        for (PartografWebGrafik.Obs o : dataGrafik.obs) {
            if (Double.isNaN(o.pembukaan)) continue;
            if (maks != null && o.pembukaan < maks.pembukaan && janggal == null) janggal = o;
            if (maks == null || o.pembukaan > maks.pembukaan) maks = o;
            akhir = o;
            if (o.pembukaan < 10 && o.pembukaan < 4 + o.jam) pernahWaspada = true;
            if (o.pembukaan < 10 && o.pembukaan < o.jam) pernahBertindak = true;
        }
        panelCatatan.setSaranGarisWaspada(akhir == null ? null : pernahWaspada);
        if (janggal != null) {
            pilCekData.set("Cek data: pembukaan turun " + fmt(maks.pembukaan) + " → " + fmt(janggal.pembukaan) + " cm ("
                    + fTampil.format(janggal.waktu) + ")", PanelObservasiCepat.C_BAHAYA, PanelObservasiCepat.BG_BAHAYA);
            pilCekData.setToolTipText("Pembukaan serviks tidak semestinya mengecil. Periksa tanggal/jam atau nilai baris itu (klik 2x baris di Riwayat untuk edit).");
        } else {
            pilCekData.set("", null, null);
        }
        if (akhir == null) {
            pilKemajuan.set("Belum ada periksa dalam", PanelObservasiCepat.C_REDUP, widget.TemaKhanza.ZEBRA);
            pilGaris.set("", null, null);
        } else {
            pilKemajuan.set("Pembukaan " + fmt(akhir.pembukaan) + " cm · turun " + fmt(akhir.penurunan) + "/5 · " + fJamSaja.format(akhir.waktu),
                    widget.TemaKhanza.AKSEN, Color.WHITE);
            if (akhir.pembukaan >= 10) {
                // riwayat garis tetap terlihat setelah lengkap (penting untuk Lembar 2 & telaah kasus)
                if (pernahBertindak) pilGaris.set("Lengkap · sempat lewat BERTINDAK", PanelObservasiCepat.C_BAHAYA, PanelObservasiCepat.BG_BAHAYA);
                else if (pernahWaspada) pilGaris.set("Lengkap · sempat lewat WASPADA", PanelObservasiCepat.C_WASPADA, PanelObservasiCepat.BG_WASPADA);
                else pilGaris.set("Pembukaan lengkap", PanelObservasiCepat.C_BAIK, PanelObservasiCepat.BG_BAIK);
            } else if (akhir.pembukaan < akhir.jam) {            // garis bertindak: 4 cm pada jam ke-4
                pilGaris.set("Melewati garis BERTINDAK", PanelObservasiCepat.C_BAHAYA, PanelObservasiCepat.BG_BAHAYA);
            } else if (akhir.pembukaan < 4 + akhir.jam) {        // garis waspada: 4 cm pada jam ke-0
                pilGaris.set("Melewati garis WASPADA", PanelObservasiCepat.C_WASPADA, PanelObservasiCepat.BG_WASPADA);
            } else {
                pilGaris.set("Kiri garis waspada", PanelObservasiCepat.C_BAIK, PanelObservasiCepat.BG_BAIK);
            }
            pilGaris.setToolTipText("Dinilai dari pembukaan terakhir (" + fTampil.format(akhir.waktu) + ", jam ke-"
                    + String.format("%.1f", akhir.jam) + " pada grafik)");
        }
        // DJJ terakhir
        PartografWebGrafik.Obs djj = null;
        for (PartografWebGrafik.Obs o : dataGrafik.obs) if (!Double.isNaN(o.djj)) djj = o;
        if (djj == null) {
            pilDjj.set("", null, null);
        } else {
            boolean abn = PanelObservasiCepat.cekKlinis("djj", djj.djj) != null;
            pilDjj.set("DJJ " + fmt(djj.djj) + " · " + fJamSaja.format(djj.waktu), abn ? PanelObservasiCepat.C_BAHAYA : widget.TemaKhanza.AKSEN,
                    abn ? PanelObservasiCepat.BG_BAHAYA : Color.WHITE);
        }
        perbaruiPengingatSaja(mulai);
    }

    /** Timer tiap menit: lama berjalan, pengingat di kartu & kepala (tanpa membaca ulang database). */
    private void detik() {
        if (waktuMulai() == null) return;
        perbaruiWaktuBerjalan();
        panelObs.segarkan();
        perbaruiPengingatSaja(waktuMulai());
    }

    private void perbaruiWaktuBerjalan() {
        Date mulai = waktuMulai();
        if (mulai == null) return;
        long menit = (System.currentTimeMillis() - mulai.getTime()) / 60000L;
        long akhir = mulai.getTime();
        for (Map<String, Object> r : baris) akhir = Math.max(akhir, ((Date) r.get("tgl_jam")).getTime());
        boolean berjalan = menit >= 0 && System.currentTimeMillis() - akhir <= 8L * 3600000L;
        pilMulai.set("Mulai " + fTampil.format(mulai) + (berjalan ? " · berjalan " + PanelObservasiCepat.durasi(menit) : ""),
                widget.TemaKhanza.TEKS, Color.WHITE);
    }

    private void perbaruiPengingatSaja(Date mulai) {
        List<String> lambat = new ArrayList<>(), segera = new ArrayList<>();
        for (PanelParameterWeb.Spec sp : semuaSpec) {
            Long s = PanelObservasiCepat.sisaMenit(sp, baris, mulai);
            if (s == null) continue;
            String nm = sp.judul.equals("Kemajuan Persalinan") ? "Periksa dalam" : sp.judul.equals("Tensi & Nadi") ? "Nadi" : sp.judul;
            if (s < 0) lambat.add(nm + " " + PanelObservasiCepat.durasi(-s));
            else if (s <= 10) segera.add(nm + " " + s + " mnt");
        }
        if (!lambat.isEmpty()) pilPengingat.set("Terlambat: " + String.join(", ", lambat), PanelObservasiCepat.C_BAHAYA, PanelObservasiCepat.BG_BAHAYA);
        else if (!segera.isEmpty()) pilPengingat.set("Segera: " + String.join(", ", segera), PanelObservasiCepat.C_WASPADA, PanelObservasiCepat.BG_WASPADA);
        else pilPengingat.set("", null, null);
        pilPengingat.setToolTipText("Jadwal: DJJ, nadi, kontraksi tiap 30 mnt · suhu tiap 2 jam · periksa dalam & urine tiap 4 jam");
    }

    private static String fmt(double d) { return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d); }

    private void isiIdentitas() throws Exception {
        if (identitas != null) {
            spMulai.setDate(Timestamp(identitas.waktuMulai()));
            setWaktu(spKetuban, ckKetuban, identitas.ketubanPecah);
            setWaktu(spMulas, ckMulas, identitas.mulesSejak);
            tfKet.setText(identitas.catatan);
            lblIdentitas.setText("Tersimpan: mulai " + fTampil.format(Timestamp(identitas.waktuMulai())) + " oleh "
                    + PartografWebDao.namaPetugas(koneksi, identitas.nip) + " (" + identitas.nip + ")");
        } else {
            // bawaan web: tanggal & jam registrasi pasien
            String reg = new fungsi.sekuel().cariIsi("select concat(tgl_registrasi,' ',jam_reg) from reg_periksa where no_rawat=?", noRawat);
            spMulai.setDate(reg != null && reg.length() >= 16 ? Timestamp(reg) : new Date());
            setWaktu(spKetuban, ckKetuban, "");
            setWaktu(spMulas, ckMulas, "");
            tfKet.setText("");
            lblIdentitas.setText("Belum tersimpan. Bawaan = tanggal & jam registrasi pasien.");
        }
    }

    private static Date Timestamp(String s) {
        try {
            return java.sql.Timestamp.valueOf(s.length() == 16 ? s + ":00" : s);
        } catch (Exception e) {
            return new Date();
        }
    }

    private void setWaktu(widget.Tanggal sp, JCheckBox ck, String v) {
        boolean ada = v != null && v.length() >= 16;
        ck.setSelected(ada);
        sp.setEnabled(ada);
        sp.setDate(ada ? Timestamp(v.replace('T', ' ')) : new Date());
    }

    private void hitungGrafik() {
        dataGrafik = PartografWebGrafik.bentuk(PartografWebDao.waktuMulai(identitas, baris), baris);
        panelGrafik.repaint();
    }

    private static String v(Map<String, Object> r, String k) {
        Object o = r.get(k);
        return o == null ? "" : o.toString();
    }

    private void isiTabel() {
        String sorot = idSorot;
        model.setRowCount(0);
        Date mulai = PartografWebDao.waktuMulai(identitas, baris);
        long[] ac = PartografWebGrafik.acuan(mulai, baris);
        for (Map<String, Object> r : baris) {
            Date w = (Date) r.get("tgl_jam");
            long menit = PartografWebGrafik.menit(ac, w);
            String freq = v(r, "kontraksi_freq");
            String pemb = v(r, "pembukaan_serviks");
            String td = v(r, "tensi");
            // sebelum titik nol (periksa dalam pertama) grafik menumpuk di awal sumbu: tandai jelas, bukan "1,0" yang menyesatkan
            String jamKe = ac != null && w.getTime() < ac[0] ? "sblm VT" : String.format("%.1f", menit / 60.0);
            model.addRow(new Object[]{fTampil.format(w), jamKe, v(r, "djj"), v(r, "air_ketuban"), v(r, "moulage"),
                pemb.isEmpty() ? "" : pemb + " cm", pemb.isEmpty() ? "" : v(r, "penurunan_kepala") + "/5",
                freq.isEmpty() ? "" : freq + "x · " + v(r, "kontraksi_durasi") + "dtk",
                v(r, "nadi").equals("0") ? "" : v(r, "nadi"), td.equals("0/0") ? "" : td, v(r, "suhu"), v(r, "oksitosin"), v(r, "oksitosin_tetes"),
                v(r, "protein_urin"), v(r, "aseton"), v(r, "volume_urin"), v(r, "obat_lain"), v(r, "cairan_iv"),
                v(r, "catatan_kala12"), v(r, "nama_petugas"), v(r, "id")});
        }
        double jamAkhir = 0;
        for (Map<String, Object> r : baris) jamAkhir = Math.max(jamAkhir, PartografWebGrafik.menit(ac, (Date) r.get("tgl_jam")) / 60.0);
        lblJumlah.setText(baris.isEmpty() ? "belum ada data" : baris.size() + " jam observasi"
                + (jamAkhir > 16 ? "  ·  ada data setelah jam ke-16 (tidak tergambar)" : ""));
        lblJumlah.setForeground(jamAkhir > 16 ? PanelObservasiCepat.C_WASPADA : PanelObservasiCepat.C_REDUP);
        if (sorot != null) pilihBarisId(sorot);
    }

    private void pilihBarisId(String id) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (id.equals(String.valueOf(model.getValueAt(i, model.getColumnCount() - 1)))) {
                int v = tabel.convertRowIndexToView(i);
                tabel.setRowSelectionInterval(v, v);
                tabel.scrollRectToVisible(tabel.getCellRect(v, 0, true));
                return;
            }
        }
    }

    private Map<String, Object> barisTerpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) return null;
        int m = tabel.convertRowIndexToModel(r);
        return m < baris.size() ? baris.get(m) : null;
    }

    private void editTerpilih() {
        Map<String, Object> b = barisTerpilih();
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu jam observasi pada tabel riwayat atau grafik.");
            return;
        }
        panelObs.mulaiEdit(b);
    }

    private void hapusTerpilih() {
        Map<String, Object> b = barisTerpilih();
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu jam observasi pada tabel riwayat.");
            return;
        }
        if (!bolehEdit()) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        List<String> isi = new ArrayList<>();
        for (PanelParameterWeb.Spec sp : semuaSpec) {
            if (PanelObservasiCepat.adaNyata(sp, b)) isi.add(sp.judul + ": " + PanelObservasiCepat.ringkas(sp, b));
        }
        Date w = (Date) b.get("tgl_jam");
        String pesan = "Hapus SEMUA data observasi pada " + fTampil.format(w) + "?\n• " + String.join("\n• ", isi);
        if (panelObs.pertamaKemajuan(b) && baris.size() > 1) {
            pesan += "\n\nPERHATIAN: jam ini memuat TITIK AWAL grafik (pembukaan pertama). Menghapusnya menggeser posisi SEMUA data.";
        }
        if (JOptionPane.showConfirmDialog(this, pesan, "Hapus observasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.YES_OPTION) return;
        try {
            PartografWebDao.hapusKala12(koneksi, noRawat, v(b, "tgl"), v(b, "jam"));
            panelObs.batalEditBila(b);
            idSorot = null;
            muatSemua();
            panelObs.pesan("Observasi " + fTampil.format(w) + " dihapus", true);
        } catch (Exception e) {
            System.out.println("Notif Hapus Observasi Partograf : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menghapus : " + e.getMessage());
        }
    }

    // ================= Simpan waktu mulai =================
    private void simpanIdentitas() {
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih...!");
            return;
        }
        if (!boleh || !pemilikOk) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        try {
            Date mulai = spMulai.getDate();
            String ket = ckKetuban.isSelected() ? fTglJam.format(spKetuban.getDate()) : null;
            String mul = ckMulas.isSelected() ? fTglJam.format(spMulas.getDate()) : null;
            PartografWebDao.upsertIdentitas(koneksi, noRawat, fTgl.format(mulai), fJam.format(mulai) + ":00", nip, mul, ket, tfKet.getText());
            muatSemua();
            panelObs.pesan("Waktu mulai observasi tersimpan. Silakan catat observasi.", true);
            tab.setSelectedIndex(0);
        } catch (Exception e) {
            System.out.println("Notif Simpan Identitas : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyimpan : " + e.getMessage());
        }
    }

    // ================= Cetak =================
    /** Pratinjau & cetak Lembar 1 + Lembar 2 (data tersimpan di database). */
    private void cetak() {
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih...!");
            return;
        }
        if (identitas == null && (baris == null || baris.isEmpty())) {
            JOptionPane.showMessageDialog(this, "Belum ada data partograf untuk dicetak...!");
            return;
        }
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            List<java.awt.image.BufferedImage> hal = PartografWebCetak.buat(koneksi, noRawat);
            new DlgCetakPartografWeb(null, noRawat, hal).setVisible(true);
        } catch (Exception e) {
            System.out.println("Notif Cetak Partograf Web : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyiapkan cetak : " + e.getMessage());
        } finally {
            setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }
}
