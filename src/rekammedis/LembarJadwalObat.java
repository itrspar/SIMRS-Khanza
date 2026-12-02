/*
 * [juli] Lembar Jadwal Pemberian Obat — isian cepat model kartu obat (MAR).
 *
 * Satu baris = satu obat untuk SATU shift; kolom jam = jam ke-1..10 di shift itu
 * (slot ke-N disimpan ke jadwal_pemberian[N]/cek_jam[N]/ket[N] persis seperti
 * DlgPemberianObatPasien, sehingga rptCatatanBeriObat dan data lama tetap cocok).
 * Baris "Pelaksana" di bawah tabel = tabel pelaksana_pemberian_obat (nip_petugas_jam1..10).
 *
 * Form lama (DlgPemberianObatPasien) tetap ada lewat tombol "Mode Lengkap"
 * (cetak, CPPT, salin dari pasien lain, dll).
 *
 * Kunci pemberian_obat hanya waktu_simpan (presisi detik). Agar simpan banyak obat
 * sekaligus tidak bentrok, waktu_simpan baris baru diambil dari detik-detik kosong
 * MUNDUR dari now() (form lama selalu memakai now(), jadi tidak akan berebut detik lampau).
 */
package rekammedis;

import fungsi.akses;
import fungsi.akses2;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPetugas;
import simrskhanza.DlgNotepad;
import widget.TemaKhanza;

public final class LembarJadwalObat extends JDialog {

    // ---------------- konstanta ----------------
    private static final String[] SHIFT = {"Pagi", "Sore", "Malam"};
    /** Pilihan cepat keterangan per jam (tetap bisa diketik bebas). */
    private static final String[] KETERANGAN_UMUM = {"", "Sesudah makan", "Sebelum makan", "Pasien menolak", "Pasien puasa",
        "Ditunda", "Obat belum tersedia", "Pasien muntah", "Diberikan sebagian", "Pasien tidak di ruangan", "Instruksi dokter: stop"};
    private static final String[] JENIS = {"-", "ORAL", "INJEKSI", "TETES", "OLES", "HISAP", "SEMPROT", "HIRUP"};
    private static final String[] RUTE = {"", "IV", "IM", "SC", "Drip", "Oral", "Sublingual", "Topikal",
        "Inhalasi", "Tetes mata", "Tetes telinga", "Intranasal", "Rektal", "Intravaginal"};
    /** Kata kunci obat high alert (huruf kecil, dicocokkan dengan "contains" pada nama obat). */
    private static final String[] HIGH_ALERT = {
        "insulin", "novorapid", "novomix", "lantus", "levemir", "apidra", "humalog", "sansulin", "ezelin",
        "kcl", "kalium klorida", "potassium chloride", "heparin", "enoxaparin", "lovenox", "fondaparinux",
        "arixtra", "warfarin", "morfin", "morphine", "fentanyl", "petidin", "pethidine", "midazolam",
        "ketamin", "propofol", "nacl 3", "natrium klorida 3", "mgso4", "magnesium sulfat", "dopamin",
        "dobutamin", "norepinefrin", "norepinephrine", "vascon", "epinefrin", "epinephrine", "adrenalin",
        "nicardipin", "perdipin", "amiodaron", "digoxin", "oksitosin", "oxytocin", "meylon",
        "natrium bikarbonat", "bicnat", "dextrose 40", "d40", "atracurium", "rocuronium", "vecuronium",
        "streptokinase", "alteplase"};
    private static final int C_OBAT = 0, C_DOSIS = 1, C_RUTE = 2, C_JENIS = 3, C_JML = 4, C_SISA = 5, C_HA = 6, C_JAM0 = 7;
    // warna dari palet TemaKhanza (tosca-biru); merah/hijau hanya untuk status
    private static final Color WARNA_JAM = TemaKhanza.TOMBOL_TEKAN;
    private static final Color WARNA_JAM_PILIH = new Color(0xA9D3DF);
    private static final Color WARNA_JAM_TEKS = new Color(0x1F4E73);
    private static final Color WARNA_PELAKSANA = TemaKhanza.BIRU_MUDA;
    private static final Color WARNA_GARIS_PELAKSANA = new Color(0x8FB3C8);
    private static final Color WARNA_SAMAR = new Color(0x9AA5AE);
    private static final Color WARNA_MERAH = new Color(0xC0392B);
    private static final Color WARNA_HIJAU = new Color(0x1E7B4A);

    // ---------------- koneksi ----------------
    private final Connection koneksi = koneksiDB.condb();
    private final sekuel Sequel = new sekuel();
    private final SimpleDateFormat fTgl = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat fJamVerif = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final SimpleDateFormat fTglTampil = new SimpleDateFormat("dd-MM-yyyy");
    private final SimpleDateFormat fWaktu = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // ---------------- state ----------------
    private String noRawat = "", noRM = "", nmPasien = "", status = "", nmUnit = "";
    private String shiftAktif = "Pagi";
    private Date tglAktif = new Date();
    private List<String> jamShift = new ArrayList<>();
    private int jumlahKolomJam = 7;
    private final List<Baris> daftar = new ArrayList<>();
    private final String[] nipPelaksana = new String[10];
    private final String[] nmPelaksana = new String[10];
    private String wsPelaksana = "";
    // [juli] petugas pelaksana unit lain pada shift yang sama (mis. IGD sebelum pasien naik ke rawat inap): hanya dibaca.
    // kunci = nm_unit persis seperti tersimpan; nilai = nama petugas per jam ("" = kosong)
    private final java.util.Map<String, String[]> pelaksanaUnitLain = new java.util.LinkedHashMap<>();
    private boolean pelaksanaBerubah = false;
    private boolean sedangMemuat = false;
    private long penunjukWaktu = 0;

    // ---------------- komponen ----------------
    private final widget.InternalFrame internalFrame = new widget.InternalFrame();
    private final widget.TextBox tNoRw = kotakBaca(125);
    private final widget.TextBox tNoRM = kotakBaca(75);
    private final widget.TextBox tNmPasien = kotakBaca(250);
    private final widget.TextBox tUnit = kotakBaca(220);
    private final JLabel lblJamShift = new JLabel(" ");
    private final widget.Tanggal tglBeri = new widget.Tanggal();
    private final JToggleButton[] tombolShift = new JToggleButton[SHIFT.length];
    private final LembarModel model = new LembarModel();
    private final JTable tabel = new TabelLembar(model);
    // kolom Nama Obat beku di kiri (row header) & baris Petugas Pelaksana selalu terlihat di bawah (tabel kaki);
    // semua memakai model yang sama, baris pelaksana dipisah dengan filter baris (indeks model tetap)
    private final JTable tabelNama = new TabelLembar(model);
    private final JTable tabelKaki = new TabelLembar(model);
    private final JTable tabelKakiNama = new TabelLembar(model);
    private final JLabel lblInfo = new JLabel(" ");
    private final widget.Button btnAmbilResep = tombol("Ambil Resep", "/picture/Vial-Pills.png");
    private final widget.Button btnTambahObat = tombol("+ Obat/BHP", "/picture/inventaris.png");
    private final widget.Button btnSalin = tombol("Salin dari Tanggal...", "/picture/paste.png");
    private final widget.Button btnHapus = tombol("Hapus Obat", "/picture/stop_f2.png");
    private final widget.Button btnSimpan = tombol("Simpan Semua", "/picture/save-16x16.png");
    private final widget.Button btnCppt = tombol("Copy ke CPPT", "/picture/paste.png");
    private final widget.Button btnNotepad = tombol("Notepad", "/picture/category.png");
    private final widget.Button btnCetak = tombol("Cetak", "/picture/b_print.png");
    private final widget.Button btnLengkap = tombol("Mode Lengkap", "/picture/form.png");
    private final widget.Button btnKeluar = tombol("Keluar", "/picture/exit.png");

    /** Satu obat untuk satu shift (= satu baris pemberian_obat). */
    private static final class Baris {
        String ws = "";                 // waktu_simpan; kosong = belum tersimpan
        String kode = "-", nama = "", dosis = "", rute = "", jenis = "-", jml = "", sisa = "", unit = "";
        boolean ha = false;
        String nip1 = "-", nm1 = "-", nip2 = "-", nm2 = "-";
        String verif1 = "", verif2 = "";
        // Jml = frekuensi/hari ("3x"/"prn"), Sisa = Jml - pemberian hari itu (lihat hitungSisa)
        boolean jmlOtomatis = false, sisaOtomatis = false, terlewat = false;
        String sumberJml = "", jmlLama = "", sisaLama = "", kunci = "";
        boolean ruteKurang = false, dosisKurang = false;   // isian yang perlu dilengkapi (lihat periksaKelengkapan)
        String ruteAsal = "";   // tulisan rute lama sebelum dirapikan ke rute baku
        String rincianStok = "";   // penjelasan Jml/Sisa untuk tooltip
        final String[] jam = new String[10];   // "HH:mm:ss" atau null = tidak diberikan
        final String[] ket = new String[10];
        boolean berubah = false;

        Baris() {
            for (int i = 0; i < 10; i++) {
                ket[i] = "";
            }
        }

        int jumlahJam() {
            int n = 0;
            for (String j : jam) {
                if (j != null) {
                    n++;
                }
            }
            return n;
        }

        boolean dobelLengkap() {
            return !"-".equals(nip1) && !"-".equals(nip2);
        }

        boolean adaDobel() {
            return !"-".equals(nip1) || !"-".equals(nip2);
        }
    }

    public LembarJadwalObat(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("Lembar Jadwal Pemberian Obat");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        bangunTampilan();
        aturShiftDefault();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });
    }

    // =====================================================================
    // API yang sama dengan DlgPemberianObatPasien (dipanggil dari menu)
    // =====================================================================
    public void emptTeks() {
        // tidak ada isian tunggal yang perlu dikosongkan; disediakan agar pemanggil lama tetap jalan
    }

    public void isCek() {
        boolean boleh = akses.getberi_obat();
        btnSimpan.setEnabled(boleh);
        btnHapus.setEnabled(boleh);
        btnAmbilResep.setEnabled(boleh);
        btnTambahObat.setEnabled(boleh);
        btnSalin.setEnabled(boleh);
    }

    public void setData(String norw, String norm, String nmpasien, String sttsrawat, String unit) {
        noRawat = norw == null ? "" : norw;
        noRM = norm == null ? "" : norm;
        nmPasien = nmpasien == null ? "" : nmpasien;
        status = sttsrawat == null ? "" : sttsrawat;
        nmUnit = unit == null ? "" : unit;
        tNoRw.setText(noRawat);
        tNoRM.setText(noRM);
        tNmPasien.setText(nmPasien);
        tUnit.setText(nmUnit);
        aturShiftDefault();
        sedangMemuat = true;
        tglBeri.setDate(tglAktif);
        sedangMemuat = false;
        muat();
    }

    // =====================================================================
    // Tampilan
    // =====================================================================
    private static widget.Button tombol(String teks, String ikon) {
        widget.Button b = new widget.Button();
        b.setText(teks);
        try {
            b.setIcon(new javax.swing.ImageIcon(LembarJadwalObat.class.getResource(ikon)));
        } catch (Exception e) {
            // ikon tidak wajib
        }
        return b;
    }

    private static widget.Label label(String teks, int lebar) {
        widget.Label l = new widget.Label();
        l.setText(teks);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        l.setPreferredSize(new Dimension(lebar, 23));
        return l;
    }

    private static widget.TextBox kotakBaca(int lebar) {
        widget.TextBox t = new widget.TextBox();
        t.setEditable(false);
        t.setFocusable(false);
        t.setPreferredSize(new Dimension(lebar, 23));
        return t;
    }

    /** Kotak kecil keterangan warna (legenda). */
    private static JLabel legenda(Color latar, Color teks, String isi) {
        JLabel l = new JLabel(" " + isi + " ");
        l.setOpaque(true);
        l.setBackground(latar);
        l.setForeground(teks);
        l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        return l;
    }

    private void bangunTampilan() {
        internalFrame.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0, 153, 255), 3),
                "::[ Jadwal Pemberian Resep Obat/BHP ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION, new Font("Tahoma", 1, 12)));
        internalFrame.setLayout(new BorderLayout(1, 1));

        // ---- atas: identitas pasien, tanggal & shift (pola FormInput Khanza) ----
        widget.PanelBiasa formInput = new widget.PanelBiasa();
        formInput.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 2, 2, 2);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = 0;
        formInput.add(label("No. Rawat :", 100), g);
        formInput.add(tNoRw, g);
        formInput.add(tNoRM, g);
        formInput.add(tNmPasien, g);
        formInput.add(label("Ruang/Unit :", 85), g);
        formInput.add(tUnit, g);
        g.weightx = 1;
        formInput.add(new JLabel(), g);
        g.weightx = 0;

        g.gridy = 1;
        g.insets = new Insets(2, 2, 5, 2);
        formInput.add(label("Tgl. Pemberian :", 100), g);
        tglBeri.setDisplayFormat("dd-MM-yyyy");
        tglBeri.setPreferredSize(new Dimension(100, 23));
        tglBeri.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && !sedangMemuat) {
                gantiTanggal();
            }
        });
        formInput.add(tglBeri, g);
        JPanel panelShift = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        panelShift.setOpaque(false);
        ButtonGroup grup = new ButtonGroup();
        for (int i = 0; i < SHIFT.length; i++) {
            final String s = SHIFT[i];
            JToggleButton t = new JToggleButton(s);
            t.setFocusable(false);
            t.setPreferredSize(new Dimension(72, 23));
            t.addActionListener(e -> {
                gantiShift(s);
                gayaShift();
            });
            grup.add(t);
            tombolShift[i] = t;
            panelShift.add(t);
        }
        lblJamShift.setForeground(TemaKhanza.AKSEN);
        panelShift.add(lblJamShift);
        g.gridwidth = 2;
        JPanel kiriShift = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiriShift.setOpaque(false);
        widget.Label lShift = label("Shift :", 45);
        kiriShift.add(lShift);
        kiriShift.add(panelShift);
        formInput.add(kiriShift, g);
        g.gridwidth = 1;

        // ---- toolbar obat + legenda ----
        widget.panelGlass toolbarObat = new widget.panelGlass();
        toolbarObat.setLayout(new BorderLayout());
        JPanel aksiObat = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2));
        aksiObat.setOpaque(false);
        btnAmbilResep.addActionListener(e -> ambilResep());
        btnTambahObat.addActionListener(e -> tambahObatManual());
        btnSalin.addActionListener(e -> salinDariTanggal());
        btnHapus.addActionListener(e -> hapusObatTerpilih());
        btnAmbilResep.setToolTipText("Ambil obat dari resep dokter (bisa banyak sekaligus)");
        btnTambahObat.setToolTipText("Tambah obat/BHP dari master barang atau teks bebas");
        btnSalin.setToolTipText("Salin jadwal shift yang sama dari tanggal lain (mis. kemarin)");
        btnHapus.setToolTipText("Hapus baris obat yang dipilih");
        aksiObat.add(btnAmbilResep);
        aksiObat.add(btnTambahObat);
        aksiObat.add(btnSalin);
        aksiObat.add(pemisah());
        aksiObat.add(btnHapus);
        toolbarObat.add(aksiObat, BorderLayout.WEST);
        JPanel leg = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 6));
        leg.setOpaque(false);
        leg.add(legenda(WARNA_JAM, WARNA_JAM_TEKS, "07:00  jam pemberian"));
        leg.add(legenda(WARNA_JAM, WARNA_JAM_TEKS, "08:00 *  ada keterangan"));
        leg.add(legenda(Color.WHITE, WARNA_MERAH, "Merah = high alert"));
        leg.add(legenda(WARNA_PELAKSANA, TemaKhanza.AKSEN, "Baris petugas pelaksana"));
        toolbarObat.add(leg, BorderLayout.EAST);
        // layar sempit (mis. 1024): legenda disembunyikan supaya tidak menumpuk tombol
        toolbarObat.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                leg.setVisible(toolbarObat.getWidth() >= aksiObat.getPreferredSize().width + leg.getPreferredSize().width + 16);
            }
        });

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(formInput, BorderLayout.NORTH);
        atas.add(toolbarObat, BorderLayout.SOUTH);
        internalFrame.add(atas, BorderLayout.NORTH);

        // ---- tengah: tabel ----
        tabel.setRowHeight(26);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabel.setDefaultRenderer(Object.class, new RendererLembar());
        tabel.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                klikTabel(e);
            }
        });
        siapkanTabelBeku();
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggleJam");
        tabel.getActionMap().put("toggleJam", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int r = tabel.getSelectedRow(), c = tabel.getSelectedColumn();
                if (r < 0 || c < 0) {
                    return;
                }
                if (c >= C_JAM0) {
                    aksiSel(r, c, false, null);   // spasi = klik sel jam / dobel cek
                } else if (tabel.isCellEditable(r, c)) {
                    tabel.editCellAt(r, c);
                }
            }
        });
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusJam");
        tabel.getActionMap().put("hapusJam", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int r = tabel.getSelectedRow(), c = tabel.getSelectedColumn();
                if (r < 0 || c < C_JAM0 || c >= C_JAM0 + jumlahKolomJam || barisPelaksana(r) || !btnSimpan.isEnabled()) {
                    return;
                }
                Baris b = daftar.get(r);
                if (dariUnitLain(b)) {
                    infoUnitLain(b);
                    return;
                }
                if (b.jam[c - C_JAM0] != null) {
                    hapusJam(b, c - C_JAM0);
                    model.fireTableRowsUpdated(r, r);
                    perbaruiInfo();
                }
            }
        });
        widget.ScrollPane scroll = new widget.ScrollPane();
        scroll.setViewportView(tabel);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setRowHeaderView(tabelNama);
        scroll.getRowHeader().setBackground(Color.WHITE);
        scroll.setCorner(JScrollPane.UPPER_LEFT_CORNER, tabelNama.getTableHeader());
        JScrollPane kaki = new JScrollPane(tabelKaki, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaki.setColumnHeaderView(null);
        kaki.setRowHeaderView(tabelKakiNama);
        kaki.getViewport().setBackground(WARNA_PELAKSANA);
        kaki.getRowHeader().setBackground(WARNA_PELAKSANA);
        kaki.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, TemaKhanza.GARIS_BIRU));
        kaki.setPreferredSize(new Dimension(100, tabel.getRowHeight() + 3));
        // pengisi selebar scrollbar tegak tabel utama: lebar area kaki = lebar area tabel, kolom tetap sejajar
        JPanel pengisiKaki = new JPanel();
        pengisiKaki.setBackground(WARNA_PELAKSANA);
        pengisiKaki.setPreferredSize(new Dimension(0, 1));
        JPanel panelKaki = new JPanel(new BorderLayout());
        panelKaki.setOpaque(false);
        panelKaki.add(kaki, BorderLayout.CENTER);
        panelKaki.add(pengisiKaki, BorderLayout.EAST);
        // baris pelaksana ikut bergeser mendatar bersama tabel utama
        scroll.getViewport().addChangeListener(e -> {
            int lebarBar = scroll.getVerticalScrollBar().isVisible() ? scroll.getVerticalScrollBar().getWidth() : 0;
            if (pengisiKaki.getPreferredSize().width != lebarBar) {
                pengisiKaki.setPreferredSize(new Dimension(lebarBar, 1));
                panelKaki.revalidate();
            }
            kaki.getViewport().setViewPosition(new java.awt.Point(scroll.getViewport().getViewPosition().x, 0));
        });
        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setOpaque(false);
        panelTabel.add(scroll, BorderLayout.CENTER);
        panelTabel.add(panelKaki, BorderLayout.SOUTH);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panelTabel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU),
                "[ Klik sel jam kosong = beri jam   |   Klik sel jam berisi = ubah menit, keterangan, hapus   |   Del = hapus jam   |   "
                + "Klik Dobel Cek = isi petugas   |   Klik baris Petugas Pelaksana = isi pelaksana per jam ]",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Tahoma", 0, 11), new Color(90, 100, 110)));
        // chip ringkasan kelengkapan di atas tabel (klik = lompat ke isian)
        panelCek.setOpaque(false);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.add(panelCek, BorderLayout.NORTH);
        tengah.add(panelTabel, BorderLayout.CENTER);
        internalFrame.add(tengah, BorderLayout.CENTER);

        // ---- bawah: bar status + tombol (pola panelGlass8 Khanza) ----
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        lblInfo.setOpaque(true);
        lblInfo.setBackground(TemaKhanza.BIRU_MUDA);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        bawah.add(lblInfo, BorderLayout.NORTH);
        widget.panelGlass panelTombol = new widget.panelGlass();
        panelTombol.setLayout(new BorderLayout());
        panelTombol.setPreferredSize(new Dimension(100, 46));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 9));
        kiri.setOpaque(false);
        btnSimpan.addActionListener(e -> simpanSemua());
        btnCppt.addActionListener(e -> copyKeCppt());
        btnNotepad.addActionListener(e -> bukaNotepad());
        btnCetak.addActionListener(e -> cetak());
        btnLengkap.addActionListener(e -> bukaModeLengkap());
        btnKeluar.addActionListener(e -> keluar());
        btnSimpan.setToolTipText("Simpan semua obat & petugas pelaksana shift ini (Alt+S)");
        btnSimpan.setMnemonic('S');
        btnKeluar.setMnemonic('K');
        btnCetak.setMnemonic('T');
        btnCetak.setToolTipText("Cetak catatan pemberian obat tanggal ini (laporan lama, semua shift) (Alt+T)");
        btnLengkap.setToolTipText("Buka form lama: lihat CPPT/pemeriksaan, salin dari pasien lain, cetak dengan filter");
        btnCppt.setToolTipText("Salin catatan pemberian obat shift ini (jam, petugas, tidak diberikan) ke clipboard, tempel di CPPT dengan Ctrl+V");
        kiri.add(btnSimpan);
        kiri.add(btnCetak);
        kiri.add(pemisah());
        kiri.add(btnCppt);
        kiri.add(btnNotepad);
        kiri.add(btnLengkap);
        panelTombol.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 9));
        kanan.setOpaque(false);
        kanan.add(btnKeluar);
        panelTombol.add(kanan, BorderLayout.EAST);
        bawah.add(panelTombol, BorderLayout.SOUTH);
        internalFrame.add(bawah, BorderLayout.SOUTH);

        getContentPane().add(internalFrame);
        setSize(1100, 600);
    }

    private static JComponent pemisah() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(1, 22));
        p.setBackground(TemaKhanza.GARIS_BIRU);
        return p;
    }

    /**
     * Shift & tanggal bawaan menurut jam komputer: 07:00-13:59 Pagi, 14:00-20:59 Sore, 21:00-23:59 Malam hari ini,
     * 00:00-06:59 Malam tanggal KEMARIN (lembar malam dimulai jam 21, kolomnya 21..06 di satu tanggal).
     */
    static Object[] shiftDefault(Calendar sekarang) {
        int jam = sekarang.get(Calendar.HOUR_OF_DAY);
        Calendar tgl = (Calendar) sekarang.clone();
        String s;
        if (jam >= 7 && jam <= 13) {
            s = "Pagi";
        } else if (jam >= 14 && jam <= 20) {
            s = "Sore";
        } else {
            s = "Malam";
            if (jam < 7) {
                tgl.add(Calendar.DAY_OF_MONTH, -1);
            }
        }
        return new Object[]{s, tgl.getTime()};
    }

    private void aturShiftDefault() {
        Object[] d = shiftDefault(Calendar.getInstance());
        shiftAktif = (String) d[0];
        tglAktif = (Date) d[1];
        pilihTombolShift(shiftAktif);
    }

    private void pilihTombolShift(String s) {
        for (int i = 0; i < SHIFT.length; i++) {
            tombolShift[i].setSelected(SHIFT[i].equals(s));
        }
        gayaShift();
    }

    /** Tema Khanza membuat tombol tanpa garis; tombol shift diberi gaya sendiri supaya jelas bisa diklik & mana yang aktif. */
    private void gayaShift() {
        for (JToggleButton t : tombolShift) {
            boolean aktif = t.isSelected();
            t.setBackground(aktif ? TemaKhanza.AKSEN : Color.WHITE);
            t.setForeground(aktif ? Color.WHITE : TemaKhanza.AKSEN);
            t.setFont(t.getFont().deriveFont(aktif ? Font.BOLD : Font.PLAIN));
            t.setBorder(BorderFactory.createLineBorder(aktif ? TemaKhanza.AKSEN : TemaKhanza.GARIS_BIRU));
        }
    }

    private void lebar(int kolom, int pref, int min, int maks) {
        TableColumn k = tabel.getColumnModel().getColumn(kolom);
        k.setMinWidth(min);
        k.setMaxWidth(maks);
        k.setPreferredWidth(pref);
    }

    private void aturLebarKolom() {
        // total lebar awal (10 kolom jam) +/- 1290 px: muat di layar 1366 tanpa gulir mendatar
        // header HA merah tebal (penanda high alert), renderer header tema tetap dipakai
        tabel.getColumnModel().getColumn(C_HA).setHeaderRenderer((t, v, sel, fokus, r, c) -> {
            java.awt.Component k = t.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(t, v, sel, fokus, r, c);
            k.setForeground(WARNA_MERAH);
            k.setFont(k.getFont().deriveFont(Font.BOLD));
            return k;
        });
        lebar(C_OBAT, 0, 0, 0);   // nama obat tampil di kolom beku (tabelNama)
        tabel.getColumnModel().getColumn(C_OBAT).setResizable(false);
        aturLebarKolomBeku(210);
        lebar(C_DOSIS, 110, 80, 400);
        lebar(C_RUTE, 70, 60, 160);
        lebar(C_JENIS, 74, 66, 110);
        lebar(C_JML, 50, 46, 70);
        lebar(C_SISA, 40, 36, 80);
        lebar(C_HA, 32, 30, 40);
        for (int k = 0; k < jumlahKolomJam; k++) {
            lebar(C_JAM0 + k, 54, 48, 72);
        }
        lebar(kolomDobel(), 170, 130, 420);

        TableColumn kJenis = tabel.getColumnModel().getColumn(C_JENIS);
        kJenis.setCellEditor(new DefaultCellEditor(new JComboBox<>(JENIS)));
        JComboBox<String> cbRute = new JComboBox<>(RUTE);   // rute baku saja (siap dipetakan ke kode rute SATUSEHAT)
        cbRute.setMaximumRowCount(RUTE.length);
        tabel.getColumnModel().getColumn(C_RUTE).setCellEditor(new DefaultCellEditor(cbRute));
        JComboBox<String> cbFrek = new JComboBox<>(FREKUENSI);
        cbFrek.setToolTipText("Kali pemberian per hari (prn = pro re nata, bila perlu)");
        tabel.getColumnModel().getColumn(C_JML).setCellEditor(new DefaultCellEditor(cbFrek));
    }

    private String rentangShift() {
        return jamShift.isEmpty() ? "" : jamShift.get(0) + ":00 - " + jamShift.get(jamShift.size() - 1) + ":59";
    }

    private int kolomDobel() {
        return C_JAM0 + jumlahKolomJam;
    }

    private boolean barisPelaksana(int r) {
        return r == daftar.size();
    }

    /**
     * Tim perawat dari nm_unit. Rawat inap mengirim "kd_kamar nm_bangsal" (mis. "B.7 Anggrek Kelas 1"), sehingga
     * pindah bed di bangsal yang sama tetap satu tim; IGD/poli dikirim apa adanya ("IGD").
     */
    static String timUnit(String unit) {
        String s = unit == null ? "" : unit.trim().replaceAll("\\s+", " ");
        int i = s.indexOf(' ');
        if (i > 0 && s.substring(0, i).matches(".*\\d.*")) {
            s = s.substring(i + 1);
        }
        return s.toUpperCase(Locale.ROOT);
    }

    /** @return true bila baris obat dicatat tim/unit lain (mis. IGD dilihat dari rawat inap): hanya dibaca. */
    boolean dariUnitLain(Baris b) {
        return b != null && !b.unit.trim().isEmpty() && !timUnit(b.unit).equals(timUnit(nmUnit));
    }

    /** Label singkat unit asal untuk tampilan, mis. "IGD" atau "L.2 ICU". */
    private static String labelUnit(String unit) {
        String s = unit == null ? "" : unit.trim();
        return s.length() > 24 ? s.substring(0, 24) + "…" : s;
    }

    /** Petugas pelaksana unit lain pada jam k: "Nama (IGD)", digabung bila lebih dari satu unit. */
    String pelaksanaLainDiJam(int k) {
        List<String> n = new ArrayList<>();
        for (java.util.Map.Entry<String, String[]> e : pelaksanaUnitLain.entrySet()) {
            String nm = k < 10 ? nz(e.getValue()[k], "") : "";
            if (!nm.isEmpty()) {
                n.add(nm + " (" + labelUnit(e.getKey()) + ")");
            }
        }
        return String.join(" / ", n);
    }

    /** @return true bila jam k sudah ada petugasnya di catatan unit lain dari tim yang sama (pindah bed satu bangsal). */
    private boolean pelaksanaTimSamaDiJam(int k) {
        for (java.util.Map.Entry<String, String[]> e : pelaksanaUnitLain.entrySet()) {
            if (k < 10 && !nz(e.getValue()[k], "").isEmpty() && timUnit(e.getKey()).equals(timUnit(nmUnit))) {
                return true;
            }
        }
        return false;
    }

    /** @return true bila jam k ada pemberian obat tim ini tetapi belum ada petugas pelaksananya. */
    boolean jamTanpaPetugas(int k) {
        return k < 10 && adaObatDiJam(k) && "-".equals(nz(nipPelaksana[k], "-")) && !pelaksanaTimSamaDiJam(k);
    }

    /** Petugas yang memberikan obat baris b pada jam k (untuk CPPT): tim sendiri dari baris pelaksana lembar ini. */
    private String petugasBaris(Baris b, int k) {
        if (k >= 10) {
            return "";
        }
        if (!dariUnitLain(b) && !"-".equals(nz(nipPelaksana[k], "-"))) {
            return nz(nmPelaksana[k], "");
        }
        String[] lain = pelaksanaUnitLain.get(b.unit);
        return lain == null ? "" : nz(lain[k], "");
    }

    private void infoUnitLain(Baris b) {
        JOptionPane.showMessageDialog(this, b.nama + "\n\nDicatat oleh unit " + labelUnit(b.unit) + " dan hanya dapat dilihat di sini.\n"
                + "Bila obat ini diberikan lagi oleh unit Anda, tambahkan sebagai baris obat sendiri\n"
                + "(Ambil Resep / + Obat/BHP) supaya petugas pemberinya tercatat atas nama unit Anda.",
                "Obat dari unit lain", JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================================
    // Jam shift (sama dengan SetJam di DlgPemberianObatPasien)
    // =====================================================================
    static List<String> hitungJamShift(String shift, Date tgl) {
        List<String> j = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.setTime(tgl);
        boolean jumat = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY;
        int[] jam;
        if ("Pagi".equals(shift)) {
            jam = new int[]{7, 8, 9, 10, 11, 12, 13};
        } else if ("Sore".equals(shift)) {
            jam = jumat ? new int[]{11, 12, 13, 14, 15, 16, 17, 18, 19, 20} : new int[]{14, 15, 16, 17, 18, 19, 20};
        } else {
            jam = new int[]{21, 22, 23, 0, 1, 2, 3, 4, 5, 6};
        }
        for (int h : jam) {
            j.add(String.format("%02d", h));
        }
        return j;
    }

    // =====================================================================
    // Muat data
    // =====================================================================
    private void muat() {
        daftar.clear();
        kosongkanCacheFrek();
        for (int i = 0; i < 10; i++) {
            nipPelaksana[i] = "-";
            nmPelaksana[i] = "";
        }
        wsPelaksana = "";
        pelaksanaUnitLain.clear();
        pelaksanaBerubah = false;
        jamShift = hitungJamShift(shiftAktif, tglAktif);
        int maksSlot = jamShift.size();

        if (!noRawat.isEmpty()) {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "select po.*, ifnull(pg1.nama,'-') nm1, ifnull(pg2.nama,'-') nm2 from pemberian_obat po "
                    + "left join pegawai pg1 on pg1.nik=po.nip_petugas1 left join pegawai pg2 on pg2.nik=po.nip_petugas2 "
                    + "where po.no_rawat=? and po.tgl_pemberian=? and po.sift=? order by po.waktu_simpan")) {
                ps.setString(1, noRawat);
                ps.setString(2, fTgl.format(tglAktif));
                ps.setString(3, shiftAktif);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Baris b = new Baris();
                        b.ws = rs.getString("waktu_simpan");
                        b.kode = nz(rs.getString("kode_brng"), "-");
                        b.nama = nz(rs.getString("nama_obat"), "");
                        b.dosis = nz(rs.getString("dosis"), "");
                        b.rute = nz(rs.getString("cara_pemberian"), "");
                        b.jenis = nz(rs.getString("jenis_obat"), "-");
                        b.jml = nz(rs.getString("jlh_obat"), "");
                        b.sumberJml = isFrekuensi(b.jml) ? "tersimpan" : "";
                        b.sisa = nz(rs.getString("jlh_sisa_obat"), "");
                        b.sisaLama = b.sisa;
                        b.unit = nz(rs.getString("nm_unit"), nmUnit);
                        b.nip1 = nz(rs.getString("nip_petugas1"), "-");
                        b.nip2 = nz(rs.getString("nip_petugas2"), "-");
                        b.nm1 = "-".equals(b.nip1) ? "-" : rs.getString("nm1");
                        b.nm2 = "-".equals(b.nip2) ? "-" : rs.getString("nm2");
                        for (int k = 1; k <= 10; k++) {
                            if ("ya".equals(rs.getString("cek_jam" + k))) {
                                String j = rs.getString(k == 1 ? "jadwal_pemberian" : "jadwal_pemberian" + k);
                                b.jam[k - 1] = j == null ? "00:00:00" : j;
                                if (k > maksSlot) {
                                    maksSlot = k;
                                }
                            }
                            b.ket[k - 1] = nz(rs.getString("ket" + k), "");
                        }
                        b.ha = "ya".equals(rs.getString("cek_dobel")) || isHighAlert(b.nama);
                        daftar.add(b);
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi LembarJadwalObat.muat : " + e);
                JOptionPane.showMessageDialog(this, "Gagal membaca jadwal pemberian obat:\n" + e.getMessage());
            }

            try (PreparedStatement ps = koneksi.prepareStatement(
                    "select * from pelaksana_pemberian_obat where no_rawat=? and tgl_pemberian=? and nm_unit=? and sift=? limit 1")) {
                ps.setString(1, noRawat);
                ps.setString(2, fTgl.format(tglAktif));
                ps.setString(3, nmUnit);
                ps.setString(4, shiftAktif);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        wsPelaksana = rs.getString("waktu_simpan");
                        for (int k = 1; k <= 10; k++) {
                            String nip = nz(rs.getString("nip_petugas_jam" + k), "-");
                            nipPelaksana[k - 1] = nip;
                            nmPelaksana[k - 1] = "-".equals(nip) ? "" : namaPetugas(nip);
                            if (!"-".equals(nip) && k > maksSlot) {
                                maksSlot = k;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi LembarJadwalObat.muat pelaksana : " + e);
            }

            // [juli] petugas pelaksana unit lain pada shift ini (hanya dibaca, tidak ikut disimpan dari lembar ini)
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "select * from pelaksana_pemberian_obat where no_rawat=? and tgl_pemberian=? and sift=? and nm_unit<>? order by waktu_simpan")) {
                ps.setString(1, noRawat);
                ps.setString(2, fTgl.format(tglAktif));
                ps.setString(3, shiftAktif);
                ps.setString(4, nmUnit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String[] nm = pelaksanaUnitLain.computeIfAbsent(nz(rs.getString("nm_unit"), "-"), u -> new String[10]);
                        for (int k = 1; k <= 10; k++) {
                            String nip = nz(rs.getString("nip_petugas_jam" + k), "-");
                            if (!"-".equals(nip) && nz(nm[k - 1], "").isEmpty()) {
                                nm[k - 1] = namaPetugas(nip);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi LembarJadwalObat.muat pelaksana unit lain : " + e);
            }
            setCursor(Cursor.getDefaultCursor());
        }
        jumlahKolomJam = Math.min(10, maksSlot);
        model.fireTableStructureChanged();
        aturLebarKolom();
        perbaruiInfo();
    }

    private String namaPetugas(String nip) {
        String n = Sequel.cariIsi("select nama from petugas where nip=?", nip);
        return n.isEmpty() ? nip : n;
    }

    private String namaPegawai(String nik) {
        String n = Sequel.cariIsi("select nama from pegawai where nik=?", nik);
        return n.isEmpty() ? nik : n;
    }

    /** Nama singkat untuk sel jam pelaksana (kata pertama, tanpa gelar depan). */
    static String namaPendek(String nama) {
        for (String k : nama.trim().split("[\\s,]+")) {
            String b = k.replace(".", "").toLowerCase(Locale.ROOT);
            if (!k.isEmpty() && !b.equals("dr") && !b.equals("ns") && !b.equals("bd") && !b.equals("apt") && !b.equals("hj") && !b.equals("h")) {
                String t = k.substring(0, 1).toUpperCase(Locale.ROOT) + k.substring(1).toLowerCase(Locale.ROOT);
                return t.length() > 9 ? t.substring(0, 9) : t;
            }
        }
        return nama.length() > 9 ? nama.substring(0, 9) : nama;
    }

    private static String nz(String s, String d) {
        return (s == null || s.trim().isEmpty()) ? d : s;
    }

    static boolean isHighAlert(String nama) {
        String n = nama == null ? "" : nama.toLowerCase(Locale.ROOT);
        for (String k : HIGH_ALERT) {
            if (n.contains(k)) {
                return true;
            }
        }
        return false;
    }

    static String tebakJenis(String nama, String satuan) {
        String n = (" " + nz(nama, "") + " " + nz(satuan, "") + " ").toUpperCase(Locale.ROOT);
        // bentuk khusus dicek dulu: nebul/tetes sering bersatuan AMP/VIAL
        if (has(n, "NEBU", "INHAL", "RESPULE", "ROTACAP", "TURBUHALER")) {
            return "HIRUP";
        }
        if (has(n, "SPRAY", "SEMPROT")) {
            return "SEMPROT";
        }
        if (has(n, "TETES", "EYE DROP", "EAR DROP", " TTS", " GTT", "MINIDOSE", "OPHT", "OTIC")) {
            return "TETES";
        }
        if (has(n, "SALEP", "CREAM", "KRIM", " GEL", "OINT", "LOTION", "OLES", "ZALF", " SUPP", "OVULA")) {
            return "OLES";
        }
        if (has(n, "HISAP", "LOZ", "TROCHE", "TABLET HISAP")) {
            return "HISAP";
        }
        if (has(n, "INJ", "VIAL", "AMP", "FLAKON", "PREFILL", " PEN ", "FLEXPEN", "INFUS", "NACL", "RINGER", " RL ", "D5", "DEXTROSE", " IV ",
                "INSULIN", "NOVORAPID", "NOVOMIX", "LANTUS", "LEVEMIR", "APIDRA", "HUMALOG", "HEPARIN", "LOVENOX", "ENOXAPARIN")) {
            return "INJEKSI";
        }
        if (has(n, "TAB", "KAPS", "CAPS", "KAPL", "SYR", "SIRUP", "SIRP", "SUSP", "PUYER", "PULV", "SACH", "DROPS", " BTL", "ELIX")) {
            return "ORAL";
        }
        return "-";
    }

    static String tebakRute(String jenis) {
        switch (jenis) {
            case "ORAL":
            case "HISAP":
                return "Oral";
            case "OLES":
                return "Topikal";
            case "HIRUP":
                return "Inhalasi";
            default:
                return "";
        }
    }

    private static boolean has(String s, String... kata) {
        for (String k : kata) {
            if (s.contains(k)) {
                return true;
            }
        }
        return false;
    }

    // =====================================================================
    // Interaksi tabel
    // =====================================================================
    /** Filter baris: tabel obat = semua baris obat, tabel kaki = baris petugas pelaksana saja. */
    private javax.swing.table.TableRowSorter<LembarModel> sorterBaris(boolean kaki) {
        javax.swing.table.TableRowSorter<LembarModel> s = new javax.swing.table.TableRowSorter<LembarModel>(model) {
            @Override
            public void toggleSortOrder(int kolom) {
                // urutan baris tetap (tidak bisa diurutkan lewat klik judul kolom)
            }
        };
        s.setRowFilter(new javax.swing.RowFilter<LembarModel, Integer>() {
            @Override
            public boolean include(Entry<? extends LembarModel, ? extends Integer> e) {
                return kaki == (e.getIdentifier() == daftar.size());
            }
        });
        return s;
    }

    private void siapkanTabelBeku() {
        tabel.setRowSorter(sorterBaris(false));
        // kolom nama obat beku: kolom model C_OBAT saja, seleksi baris bersama tabel utama
        tabelNama.setAutoCreateColumnsFromModel(false);
        javax.swing.table.DefaultTableColumnModel cmNama = new javax.swing.table.DefaultTableColumnModel();
        TableColumn kn = new TableColumn(C_OBAT, 210);
        kn.setHeaderValue("Nama Obat/BHP");
        cmNama.addColumn(kn);
        tabelNama.setColumnModel(cmNama);
        tabelNama.setRowSorter(sorterBaris(false));
        tabelNama.setSelectionModel(tabel.getSelectionModel());
        tabelKaki.setAutoCreateColumnsFromModel(false);
        tabelKaki.setColumnModel(tabel.getColumnModel());
        tabelKaki.setRowSorter(sorterBaris(true));
        tabelKaki.setTableHeader(null);
        tabelKakiNama.setAutoCreateColumnsFromModel(false);
        tabelKakiNama.setColumnModel(cmNama);
        tabelKakiNama.setRowSorter(sorterBaris(true));
        tabelKakiNama.setTableHeader(null);
        for (JTable t : new JTable[]{tabelNama, tabelKaki, tabelKakiNama}) {
            t.setRowHeight(tabel.getRowHeight());
            t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            t.setDefaultRenderer(Object.class, tabel.getDefaultRenderer(Object.class));
            t.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
            t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            t.setFocusable(t == tabelNama);
        }
        for (JTable t : new JTable[]{tabelKaki, tabelKakiNama}) {
            t.setShowGrid(true);
            t.setGridColor(WARNA_GARIS_PELAKSANA);
            t.setIntercellSpacing(new Dimension(1, 1));
        }
        tabelNama.getTableHeader().setReorderingAllowed(false);
        tabelNama.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tabelNama.rowAtPoint(e.getPoint());
                if (r >= 0 && SwingUtilities.isRightMouseButton(e)) {
                    r = tabelNama.convertRowIndexToModel(r);
                    tabelNama.changeSelection(r, 0, false, false);
                    aksiSel(r, C_OBAT, true, e);
                }
            }
        });
        MouseAdapter klikKaki = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JTable t = (JTable) e.getComponent();
                int c = t.columnAtPoint(e.getPoint());
                if (c >= 0) {
                    aksiSel(daftar.size(), t.convertColumnIndexToModel(c), SwingUtilities.isRightMouseButton(e), e);
                }
            }
        };
        tabelKaki.addMouseListener(klikKaki);
        tabelKakiNama.addMouseListener(klikKaki);
        // lebar kolom nama diseret -> lebar area beku ikut
        kn.addPropertyChangeListener(ev -> {
            if ("width".equals(ev.getPropertyName())) {
                aturLebarKolomBeku(kn.getWidth());
            }
        });
    }

    private void aturLebarKolomBeku(int lebarNama) {
        if (tabelNama.getColumnModel().getColumnCount() == 0) {
            return;
        }
        TableColumn kn = tabelNama.getColumnModel().getColumn(0);
        kn.setMinWidth(150);
        kn.setMaxWidth(600);
        if (kn.getWidth() != lebarNama) {
            kn.setPreferredWidth(lebarNama);
            kn.setWidth(lebarNama);
        }
        Dimension d = new Dimension(lebarNama, tabel.getRowHeight());
        if (!d.equals(tabelNama.getPreferredScrollableViewportSize())) {
            tabelNama.setPreferredScrollableViewportSize(d);
            tabelKakiNama.setPreferredScrollableViewportSize(d);
            tabelNama.revalidate();
            tabelKakiNama.revalidate();
        }
    }

    private void klikTabel(MouseEvent e) {
        int r = tabel.rowAtPoint(e.getPoint());
        int c = tabel.columnAtPoint(e.getPoint());
        if (r < 0 || c < 0) {
            return;
        }
        boolean kanan = SwingUtilities.isRightMouseButton(e);
        if (kanan) {
            tabel.changeSelection(r, c, false, false);
        }
        if (!kanan && e.getClickCount() != 1) {
            return;   // klik ganda tidak membatalkan klik pertama
        }
        aksiSel(r, c, kanan, e);
    }

    /**
     * Klik sel jam kosong = beri jam (:00) sekali klik. Klik sel jam yang sudah berisi (atau klik kanan) = buka
     * dialog ubah jam/menit/keterangan/hapus, sehingga isian tidak hilang karena salah klik.
     */
    private void aksiSel(int r, int c, boolean kanan, MouseEvent e) {
        boolean jamCol = c >= C_JAM0 && c < C_JAM0 + jumlahKolomJam;
        if (barisPelaksana(r)) {
            if (jamCol) {
                menuPelaksana(c - C_JAM0, e);
            }
            return;
        }
        Baris b = daftar.get(r);
        if (dariUnitLain(b)) {
            // [juli] obat dicatat unit lain (mis. IGD): hanya dibaca dari lembar unit ini
            if (jamCol || c == kolomDobel() || c == C_HA || kanan) {
                infoUnitLain(b);
            }
            return;
        }
        if (jamCol) {
            int k = c - C_JAM0;
            if (kanan || b.jam[k] != null || ALASAN_TIDAK_DIBERI.contains(b.ket[k])) {
                dialogJam(b, k);
            } else {
                beriJam(b, k);
                model.fireTableRowsUpdated(r, r);
                perbaruiInfo();
            }
        } else if (c == kolomDobel()) {
            // dobel cek hanya untuk obat yang ditandai high alert (kolom HA = "Double Check Obat" form lama)
            if (!b.ha) {
                if (!btnSimpan.isEnabled() || JOptionPane.showConfirmDialog(this, b.nama + "\ntidak ditandai high alert.\n\n"
                        + "Dobel cek hanya untuk obat high alert. Tandai obat ini sebagai high alert (wajib dobel cek)?",
                        "Dobel Cek", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) {
                    return;
                }
                b.ha = true;
                b.berubah = true;
                model.fireTableRowsUpdated(r, r);
            }
            dialogDobelCek(b);
            model.fireTableRowsUpdated(r, r);
            perbaruiInfo();
        } else if (kanan) {
            JPopupMenu m = new JPopupMenu();
            JMenuItem hapus = new JMenuItem("Hapus obat ini dari lembar");
            hapus.addActionListener(ev -> hapusObat(r));
            hapus.setEnabled(btnHapus.isEnabled());
            m.add(hapus);
            if (e != null) {
                m.show(e.getComponent(), e.getX(), e.getY());
            }
        }
    }

    /** Beri jam bawaan kolom k (HH:00); obat high alert: petugas 1 dobel cek otomatis = user login. */
    /**
     * Beri jam kolom k. Bila kolom itu adalah jam yang sedang berjalan (tanggal & jam shift = sekarang), dicatat jam
     * komputer sebenarnya (HH:mm:ss, seperti "jam berjalan" di form Khanza lain); selain itu jam bulat HH:00.
     * Obat high alert: petugas 1 dobel cek otomatis = user login.
     */
    private void beriJam(Baris b, int k) {
        String kini = jamSekarangUntukKolom(k);
        b.jam[k] = kini != null ? kini : (k < jamShift.size() ? jamShift.get(k) : "00") + ":00:00";
        if (b.ha && "-".equals(b.nip1) && !akses.getadmin()) {
            isiSayaDobel(b, 1, false);
        }
        b.berubah = true;
        isiPelaksanaOtomatis(k);
    }

    /** @return jam komputer "HH:mm:ss" bila kolom k = jam yang sedang berjalan pada shift & tanggal aktif, selain itu null. */
    String jamSekarangUntukKolom(int k) {
        return jamSekarangUntukKolom(k, Calendar.getInstance());
    }

    String jamSekarangUntukKolom(int k, Calendar sekarang) {
        if (k < 0 || k >= jamShift.size()) {
            return null;
        }
        String jj = jamShift.get(k);
        Calendar slot = Calendar.getInstance();
        slot.setTime(tglAktif);
        if ("Malam".equals(shiftAktif) && Integer.parseInt(jj) < 7) {
            slot.add(Calendar.DAY_OF_MONTH, 1);   // kolom 00..06 lembar Malam = dini hari tanggal berikutnya
        }
        boolean sama = slot.get(Calendar.YEAR) == sekarang.get(Calendar.YEAR)
                && slot.get(Calendar.DAY_OF_YEAR) == sekarang.get(Calendar.DAY_OF_YEAR)
                && Integer.parseInt(jj) == sekarang.get(Calendar.HOUR_OF_DAY);
        return sama ? new SimpleDateFormat("HH:mm:ss").format(sekarang.getTime()) : null;
    }

    /** @return true bila jam komputer sekarang termasuk salah satu kolom shift & tanggal aktif. */
    private boolean sekarangDalamShiftAktif() {
        for (int i = 0; i < jamShift.size(); i++) {
            if (jamSekarangUntukKolom(i) != null) {
                return true;
            }
        }
        return false;
    }

    /** Hapus jam kolom k beserta keterangannya. */
    private void hapusJam(Baris b, int k) {
        b.jam[k] = null;
        b.ket[k] = "";
        b.berubah = true;
        lepasPelaksanaTanpaObat();
    }

    // menuJam (klik kanan) diganti dialogJam: klik sel berisi / klik kanan langsung membuka dialog.

    /**
     * Atur jam slot k ke hh:mm. Jam harus termasuk shift aktif; bila jam itu milik kolom lain (mis. 08:30 diisi
     * dari kolom 07), dipindah ke kolom yang benar supaya posisi slot = jam ke-N shift tetap benar di cetakan.
     * Slot lama di luar jam shift (data lama) dibiarkan bebas.
     * @return null bila berhasil, atau pesan galat untuk user.
     */
    String aturJam(Baris b, int k, String hh, String mm, String ket) {
        return aturJam(b, k, hh, mm, "00", ket);
    }

    /** Sama dengan aturJam di atas, dengan detik (pola input Jam : Menit : Detik Khanza). */
    String aturJam(Baris b, int k, String hh, String mm, String ss, String ket) {
        int tujuan = k;
        if (k < jamShift.size()) {
            int idx = jamShift.indexOf(hh);
            if (idx < 0) {
                return "Jam " + hh + ":" + mm + " tidak termasuk shift " + shiftAktif + " (" + rentangShift() + ").\n"
                        + "Pilih shift yang sesuai terlebih dahulu.";
            }
            tujuan = idx;
            if (tujuan != k && b.jam[tujuan] != null) {
                return "Kolom jam " + jamShift.get(tujuan) + " untuk " + b.nama + " sudah terisi " + b.jam[tujuan].substring(0, 5) + ".";
            }
        }
        if (tujuan != k) {
            b.jam[k] = null;
            b.ket[k] = "";
        }
        boolean baru = b.jam[tujuan] == null;
        b.jam[tujuan] = hh + ":" + mm + ":" + (ss == null || ss.length() != 2 ? "00" : ss);
        b.ket[tujuan] = potong(ket, 100);
        b.berubah = true;
        if (tujuan != k) {
            lepasPelaksanaTanpaObat();
        }
        if (baru) {
            isiPelaksanaOtomatis(tujuan);
        }
        return null;
    }

    /**
     * Dialog ubah/isi jam satu sel: jam (hanya jam shift aktif), menit (+ tombol cepat :00/:15/:30/:45),
     * keterangan (pilihan umum atau ketik bebas), tombol Simpan / Hapus Jam / Batal.
     */
    /**
     * Dialog isi/ubah jam satu sel, pola input jam Khanza: Jam : Menit : Detik + centang "Jam Berjalan" (ikut jam
     * komputer tiap detik). Jam hanya jam shift aktif. Keterangan pilihan umum atau ketik bebas.
     * Tombol Simpan / Hapus Jam / Batal.
     */
    private void dialogJam(Baris b, int k) {
        boolean ada = b.jam[k] != null;
        String bawaan = k < jamShift.size() ? jamShift.get(k) : "00";
        String awal = ada ? b.jam[k] : bawaan + ":00:00";
        JComboBox<String> cbJam = new JComboBox<>();
        if (k < jamShift.size()) {
            for (String j : jamShift) {
                cbJam.addItem(j);
            }
        } else {
            for (int i = 0; i < 24; i++) {
                cbJam.addItem(String.format("%02d", i));
            }
        }
        JComboBox<String> cbMnt = new JComboBox<>();
        JComboBox<String> cbDtk = new JComboBox<>();
        for (int i = 0; i < 60; i++) {
            cbMnt.addItem(String.format("%02d", i));
            cbDtk.addItem(String.format("%02d", i));
        }
        cbMnt.setMaximumRowCount(12);
        cbDtk.setMaximumRowCount(12);
        java.util.function.Consumer<String> setJam = hms -> {
            if (((javax.swing.DefaultComboBoxModel<String>) cbJam.getModel()).getIndexOf(hms.substring(0, 2)) < 0) {
                cbJam.addItem(hms.substring(0, 2));   // data lama / jam di luar shift tetap terlihat
            }
            cbJam.setSelectedItem(hms.substring(0, 2));
            cbMnt.setSelectedItem(hms.substring(3, 5));
            cbDtk.setSelectedItem(hms.length() >= 8 ? hms.substring(6, 8) : "00");
        };
        setJam.accept(awal);
        JCheckBox chkBerjalan = new JCheckBox("Jam Berjalan");
        chkBerjalan.setToolTipText("Dicentang: jam, menit & detik mengikuti jam komputer (seperti form Khanza lain)");
        chkBerjalan.setOpaque(false);
        javax.swing.Timer detak = new javax.swing.Timer(1000, ev -> setJam.accept(new SimpleDateFormat("HH:mm:ss").format(new Date())));
        chkBerjalan.addActionListener(ev -> {
            boolean on = chkBerjalan.isSelected();
            cbJam.setEnabled(!on);
            cbMnt.setEnabled(!on);
            cbDtk.setEnabled(!on);
            if (on) {
                setJam.accept(new SimpleDateFormat("HH:mm:ss").format(new Date()));
                detak.start();
            } else {
                detak.stop();
            }
        });
        // isi baru pada shift yang sedang berjalan -> langsung ikut jam komputer
        if (!ada && sekarangDalamShiftAktif()) {
            chkBerjalan.doClick();
        }
        JComboBox<String> cbKet = new JComboBox<>(KETERANGAN_UMUM);
        cbKet.setEditable(true);
        cbKet.setSelectedItem(b.ket[k]);
        cbKet.setPreferredSize(new Dimension(300, 24));
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.gridwidth = 2;
        JLabel judul = new JLabel(b.nama + (b.dosis.isEmpty() ? "" : "  -  " + b.dosis));
        judul.setFont(new Font("Tahoma", 1, 12));
        p.add(judul, g);
        g.gridwidth = 1;
        g.gridy = 1;
        p.add(new JLabel("Jam pemberian :"), g);
        JPanel jm = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        jm.setOpaque(false);
        jm.add(cbJam);
        jm.add(new JLabel(":"));
        jm.add(cbMnt);
        jm.add(new JLabel(":"));
        jm.add(cbDtk);
        jm.add(Box.createHorizontalStrut(6));
        jm.add(chkBerjalan);
        g.gridx = 1;
        p.add(jm, g);
        g.gridx = 0;
        g.gridy = 2;
        p.add(new JLabel("Keterangan :"), g);
        g.gridx = 1;
        p.add(cbKet, g);
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        JLabel info = new JLabel("<html>Shift " + shiftAktif + " : " + rentangShift() + "   |   keterangan boleh dipilih atau diketik bebas (maks. 100 huruf)<br>"
                + "Obat tidak jadi diberikan (pasien menolak, puasa, ditunda, ...): klik <b>Tidak Diberikan</b> dan pilih alasannya.</html>");
        info.setForeground(new Color(90, 100, 110));
        p.add(info, g);
        boolean tidakDiberi = !ada && ALASAN_TIDAK_DIBERI.contains(b.ket[k]);
        Object[] pilihan = ada || tidakDiberi ? new Object[]{"Simpan", "Tidak Diberikan", "Hapus Jam", "Batal"}
                : new Object[]{"Simpan", "Tidak Diberikan", "Batal"};
        try {
            while (true) {
                int ok = JOptionPane.showOptionDialog(this, p, ada ? "Ubah Jam Pemberian" : "Isi Jam Pemberian",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, pilihan, pilihan[0]);
                if (ok < 0 || "Batal".equals(pilihan[ok])) {
                    return;
                }
                if ("Hapus Jam".equals(pilihan[ok])) {
                    hapusJam(b, k);
                    break;
                }
                Object ket = cbKet.getEditor().getItem();
                String teksKet = ket == null ? "" : ket.toString().trim();
                boolean catatTidak = "Tidak Diberikan".equals(pilihan[ok]);
                if (!catatTidak && ALASAN_TIDAK_DIBERI.contains(teksKet)) {
                    int jw = JOptionPane.showConfirmDialog(this, "Keterangan \"" + teksKet + "\" berarti obat TIDAK diberikan.\n"
                            + "Catat sebagai tidak diberikan (jam dikosongkan, alasan tersimpan)?", "Status Pemberian",
                            JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
                    if (jw == JOptionPane.CANCEL_OPTION || jw < 0) {
                        continue;
                    }
                    catatTidak = jw == JOptionPane.YES_OPTION;
                }
                if (catatTidak) {
                    String alasan = ALASAN_TIDAK_DIBERI.contains(teksKet) ? teksKet : pilihAlasanTidakDiberi();
                    if (alasan == null) {
                        continue;
                    }
                    catatTidakDiberi(b, k, alasan);
                    break;
                }
                String galat = aturJam(b, k, cbJam.getSelectedItem().toString(), cbMnt.getSelectedItem().toString(),
                        cbDtk.getSelectedItem().toString(), ket == null ? "" : ket.toString().trim());
                if (galat == null) {
                    if (!ada && b.ha && "-".equals(b.nip1) && !akses.getadmin()) {
                        isiSayaDobel(b, 1, false);
                    }
                    break;
                }
                JOptionPane.showMessageDialog(this, galat, "Jam tidak sesuai", JOptionPane.WARNING_MESSAGE);
            }
        } finally {
            detak.stop();
        }
        model.fireTableDataChanged();
        perbaruiInfo();
    }

    /** Pilih alasan obat tidak diberikan. @return null bila batal */
    private String pilihAlasanTidakDiberi() {
        Object[] a = ALASAN_TIDAK_DIBERI_URUT;
        Object v = JOptionPane.showInputDialog(this, "Alasan obat tidak diberikan :", "Tidak Diberikan",
                JOptionPane.QUESTION_MESSAGE, null, a, a[0]);
        return v == null ? null : v.toString();
    }

    /** Slot k dicatat TIDAK diberikan: jam kosong, alasan disimpan di keterangan (tidak dihitung sebagai pemberian). */
    void catatTidakDiberi(Baris b, int k, String alasan) {
        b.jam[k] = null;
        b.ket[k] = alasan;
        b.berubah = true;
        lepasPelaksanaTanpaObat();
    }

    private void menuPelaksana(int k, MouseEvent e) {
        JPopupMenu m = new JPopupMenu();
        String label = "jam ke-" + (k + 1) + (k < jamShift.size() ? " (" + jamShift.get(k) + ")" : "");
        boolean adaObat = adaObatDiJam(k);
        String lain = pelaksanaLainDiJam(k);
        if (!lain.isEmpty()) {
            JMenuItem info = new JMenuItem("Unit lain " + label + ": " + lain);
            info.setEnabled(false);   // [juli] hanya informasi: petugas unit lain tidak bisa diubah dari lembar ini
            m.add(info);
            m.addSeparator();
        }
        JMenuItem saya = new JMenuItem("Saya sendiri - " + label);
        saya.addActionListener(ev -> setPelaksanaSaya(k, true));
        JMenuItem pilih = new JMenuItem("Pilih petugas - " + label + "...");
        pilih.addActionListener(ev -> {
            String[] p = cariPetugas();
            if (p != null) {
                nipPelaksana[k] = p[0];
                nmPelaksana[k] = p[1];
                pelaksanaBerubah = true;
                model.fireTableDataChanged();
            }
        });
        JMenuItem kosong = new JMenuItem("Kosongkan " + label);
        kosong.addActionListener(ev -> {
            nipPelaksana[k] = "-";
            nmPelaksana[k] = "";
            pelaksanaBerubah = true;
            model.fireTableDataChanged();
        });
        if (!adaObat) {
            // petugas pelaksana = yang memberikan obat: jam tanpa pemberian obat tidak boleh ada petugasnya
            saya.setEnabled(false);
            pilih.setEnabled(false);
            saya.setToolTipText("Belum ada obat yang diberikan pada " + label);
            pilih.setToolTipText(saya.getToolTipText());
        }
        JMenuItem semua = new JMenuItem("Isi semua jam yang ada obatnya: saya sendiri");
        semua.addActionListener(ev -> {
            boolean ada = false;
            for (int i = 0; i < jumlahKolomJam; i++) {
                ada = ada || adaObatDiJam(i);
            }
            if (!ada) {
                JOptionPane.showMessageDialog(this, "Belum ada obat yang diberi jam pada shift ini.");
                return;
            }
            for (int i = 0; i < jumlahKolomJam; i++) {
                if (adaObatDiJam(i)) {
                    if (!setPelaksanaSaya(i, i == 0 || !adaObatSebelum(i))) {
                        break;
                    }
                }
            }
        });
        m.add(saya);
        m.add(pilih);
        m.add(kosong);
        m.addSeparator();
        m.add(semua);
        if (e != null) {
            m.show(e.getComponent(), e.getX(), e.getY());
        } else {
            java.awt.Rectangle rk = tabelKaki.getCellRect(0, C_JAM0 + k, true);
            m.show(tabelKaki, rk.x, rk.y);
        }
    }

    /** @return true bila jam k punya petugas pelaksana tetapi tidak ada obat yang diberikan pada jam itu. */
    boolean pelaksanaTanpaObat(int k) {
        return k < 10 && !"-".equals(nz(nipPelaksana[k], "-")) && !adaObatDiJam(k);
    }

    /** Kosongkan petugas pelaksana pada jam yang tidak ada pemberian obatnya. @return jumlah jam yang dikosongkan */
    int lepasPelaksanaTanpaObat() {
        int n = 0;
        for (int k = 0; k < 10; k++) {
            if (pelaksanaTanpaObat(k)) {
                nipPelaksana[k] = "-";
                nmPelaksana[k] = "";
                pelaksanaBerubah = true;
                n++;
            }
        }
        return n;
    }

    /** Jam k baru diberi obat: bila petugas pelaksana jam itu kosong, isi dengan user login (perawat yang memberi). */
    private void isiPelaksanaOtomatis(int k) {
        if (k >= 0 && k < 10 && "-".equals(nz(nipPelaksana[k], "-")) && !akses.getadmin()) {
            setPelaksanaSaya(k, false);
        }
    }

    private boolean adaObatSebelum(int k) {
        for (int i = 0; i < k; i++) {
            if (adaObatDiJam(i)) {
                return true;
            }
        }
        return false;
    }

    /** @return true bila ada obat dari tim/unit ini yang diberikan pada jam k (obat unit lain punya petugasnya sendiri). */
    private boolean adaObatDiJam(int k) {
        for (Baris b : daftar) {
            if (b.jam[k] != null && !dariUnitLain(b)) {   // [juli] pemberian IGD tidak meminta petugas rawat inap
                return true;
            }
        }
        return false;
    }

    /** @return false bila user login tidak terdaftar sebagai petugas. */
    private boolean setPelaksanaSaya(int k, boolean tampilkanPesan) {
        String nip = akses.getkode();
        String nm = akses.getadmin() ? "" : Sequel.cariIsi("select nama from petugas where nip=?", nip);
        if (nm.isEmpty()) {
            if (tampilkanPesan) {
                JOptionPane.showMessageDialog(this, "User login tidak terdaftar di data Petugas.\nSilakan pilih petugas lewat \"Pilih petugas\".");
            }
            return false;
        }
        nipPelaksana[k] = nip;
        nmPelaksana[k] = nm;
        pelaksanaBerubah = true;
        model.fireTableDataChanged();
        return true;
    }

    private String[] cariPetugas() {
        DlgCariPetugas d = new DlgCariPetugas(null, true);
        akses.setform("LembarJadwalObat");
        d.isCek();
        d.setSize(983, Math.max(400, getHeight() - 40));
        d.setLocationRelativeTo(this);
        d.setAlwaysOnTop(false);
        d.setVisible(true);   // modal: menunggu sampai dialog ditutup
        JTable t = d.getTable();
        if (t.getSelectedRow() != -1) {
            return new String[]{t.getValueAt(t.getSelectedRow(), 0).toString(), t.getValueAt(t.getSelectedRow(), 1).toString()};
        }
        return null;
    }

    private void isiSayaDobel(Baris b, int ke, boolean tampilkanPesan) {
        String nik = akses.getkode();
        String nm = akses.getadmin() ? "" : Sequel.cariIsi("select nama from pegawai where nik=?", nik);
        if (nm.isEmpty()) {
            if (tampilkanPesan) {
                JOptionPane.showMessageDialog(this, "User login tidak terdaftar di data Pegawai.");
            }
            return;
        }
        if (nik.equals(ke == 1 ? b.nip2 : b.nip1)) {
            return;   // sudah menjadi petugas dobel cek yang lain
        }
        if (ke == 1) {
            b.nip1 = nik;
            b.nm1 = nm;
            b.verif1 = "login sendiri " + fJamVerif.format(new Date());
        } else {
            b.nip2 = nik;
            b.nm2 = nm;
            b.verif2 = "login sendiri " + fJamVerif.format(new Date());
        }
        b.berubah = true;
    }

    /**
     * Dobel cek: setiap nama harus dibuktikan oleh orangnya sendiri, yaitu user yang sedang login ("Saya Sendiri")
     * atau petugas yang mengetik ID user + password Khanza miliknya ("Verifikasi"). Memilih nama orang lain dari
     * daftar tidak lagi bisa. Jejak verifikasi ditulis ke trackersql saat Simpan.
     */
    private void dialogDobelCek(Baris b) {
        final String[] nip = {b.nip1, b.nip2};
        final String[] nm = {b.nm1, b.nm2};
        final String[] verif = {"", ""};
        final JLabel[] lbl = {new JLabel(), new JLabel()};
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        JLabel judul = new JLabel(b.nama + (b.ha ? "   [HIGH ALERT]" : ""));
        judul.setFont(new Font("Tahoma", 1, 12));
        g.gridwidth = 5;
        p.add(judul, g);
        g.gridwidth = 1;
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            final int lain = 1 - i;
            lbl[i].setText(nm[i]);
            lbl[i].setPreferredSize(new Dimension(260, 22));
            lbl[i].setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            g.gridy = i + 1;
            g.gridx = 0;
            p.add(new JLabel("Petugas Dobel Cek " + (i + 1) + " :"), g);
            g.gridx = 1;
            p.add(lbl[i], g);
            JButton saya = new JButton("Saya Sendiri");
            saya.setToolTipText("Isi dengan user yang sedang login");
            saya.addActionListener(ev -> {
                String nik = akses.getkode();
                String n = akses.getadmin() ? "" : Sequel.cariIsi("select nama from pegawai where nik=?", nik);
                if (n.isEmpty()) {
                    JOptionPane.showMessageDialog(p, "User login tidak terdaftar di data Pegawai.");
                } else if (nik.equals(nip[lain])) {
                    JOptionPane.showMessageDialog(p, "Anda sudah tercatat sebagai Petugas Dobel Cek " + (lain + 1) + ".\n"
                            + "Petugas " + (idx + 1) + " harus orang lain: minta rekan Anda menekan \"Verifikasi\"\n"
                            + "dan mengetik ID user + password miliknya sendiri.");
                } else {
                    nip[idx] = nik;
                    nm[idx] = n;
                    verif[idx] = "login sendiri " + fJamVerif.format(new Date());
                    lbl[idx].setText(n);
                }
            });
            JButton cek = new JButton("Verifikasi...");
            cek.setToolTipText("Petugas mengetik ID user + password Khanza miliknya sendiri (tanpa logout)");
            cek.addActionListener(ev -> {
                String[] h = dialogVerifikasi(p, idx + 1, nip[lain]);
                if (h != null) {
                    nip[idx] = h[0];
                    nm[idx] = h[1];
                    verif[idx] = "password " + fJamVerif.format(new Date());
                    lbl[idx].setText(h[1]);
                }
            });
            JButton hapus = new JButton("Kosongkan");
            hapus.addActionListener(ev -> {
                nip[idx] = "-";
                nm[idx] = "-";
                verif[idx] = "";
                lbl[idx].setText("-");
            });
            g.gridx = 2;
            p.add(saya, g);
            g.gridx = 3;
            p.add(cek, g);
            g.gridx = 4;
            p.add(hapus, g);
        }
        JLabel catatan = new JLabel("<html>Nama hanya bisa diisi oleh orangnya sendiri: <b>Saya Sendiri</b> (user login) atau "
                + "<b>Verifikasi</b> (ketik ID user + password sendiri).</html>");
        catatan.setForeground(new Color(90, 100, 110));
        catatan.setPreferredSize(new Dimension(560, 32));
        g.gridy = 3;
        g.gridx = 0;
        g.gridwidth = 5;
        p.add(catatan, g);
        int ok = JOptionPane.showConfirmDialog(this, p, "Dobel Cek Obat High Alert", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) {
            terapkanDobel(b, nip, nm, verif, true);
        }
    }

    /** Terapkan hasil dialog dobel cek ke baris. @return null bila berhasil, atau pesan galat. */
    String terapkanDobel(Baris b, String[] nip, String[] nm, String[] verif, boolean ha) {
        if (!"-".equals(nip[0]) && nip[0].equals(nip[1])) {
            JOptionPane.showMessageDialog(this, "Petugas dobel cek 1 dan 2 tidak boleh orang yang sama.");
            return "sama";
        }
        if (!nip[0].equals(b.nip1)) {
            b.verif1 = verif[0];
        }
        if (!nip[1].equals(b.nip2)) {
            b.verif2 = verif[1];
        }
        b.nip1 = nip[0];
        b.nm1 = nm[0];
        b.nip2 = nip[1];
        b.nm2 = nm[1];
        b.ha = ha;
        b.berubah = true;
        return null;
    }

    /**
     * Dialog petugas mengetik ID user + password Khanza miliknya sendiri (3 kali percobaan).
     * @return {nik, nama} atau null bila batal/gagal.
     */
    private String[] dialogVerifikasi(java.awt.Component induk, int ke, String nikLain) {
        JTextField id = new JTextField(18);
        javax.swing.JPasswordField pw = new javax.swing.JPasswordField(18);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.gridwidth = 2;
        p.add(new JLabel("<html>Petugas Dobel Cek " + ke + ": ketik <b>ID user dan password Khanza Anda sendiri</b>.</html>"), g);
        g.gridwidth = 1;
        g.gridy = 1;
        p.add(new JLabel("ID User :"), g);
        g.gridx = 1;
        p.add(id, g);
        g.gridx = 0;
        g.gridy = 2;
        p.add(new JLabel("Password :"), g);
        g.gridx = 1;
        p.add(pw, g);
        id.addAncestorListener(new javax.swing.event.AncestorListener() {
            @Override
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                id.requestFocusInWindow();
            }

            @Override
            public void ancestorRemoved(javax.swing.event.AncestorEvent e) {
            }

            @Override
            public void ancestorMoved(javax.swing.event.AncestorEvent e) {
            }
        });
        for (int coba = 1; coba <= 3; coba++) {
            pw.setText("");
            int ok = JOptionPane.showConfirmDialog(induk, p, "Verifikasi Petugas Dobel Cek " + ke, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (ok != JOptionPane.OK_OPTION) {
                return null;
            }
            char[] rahasia = pw.getPassword();
            String[] h;
            try {
                h = cekPasswordPetugas(id.getText().trim(), rahasia);
            } finally {
                java.util.Arrays.fill(rahasia, '\0');
            }
            if (h == null) {
                JOptionPane.showMessageDialog(induk, "ID user atau password salah" + (coba < 3 ? ", silakan ulangi." : ".\nVerifikasi dibatalkan."),
                        "Verifikasi Gagal", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            if (h[1].isEmpty()) {
                JOptionPane.showMessageDialog(induk, "User " + h[0] + " tidak terdaftar di data Pegawai.", "Verifikasi Gagal",
                        JOptionPane.WARNING_MESSAGE);
                return null;
            }
            if (h[0].equals(nikLain)) {
                JOptionPane.showMessageDialog(induk, "Petugas dobel cek 1 dan 2 tidak boleh orang yang sama.", "Verifikasi Gagal",
                        JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return h;
        }
        return null;
    }

    /**
     * Cek ID user + password ke tabel user dengan cara yang sama seperti login (akses.java). Hanya membaca.
     * @return null bila salah; {nik, nama pegawai (kosong bila bukan pegawai)} bila benar.
     */
    String[] cekPasswordPetugas(String idUser, char[] password) {
        if (idUser.isEmpty() || password.length == 0) {
            return null;
        }
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select count(*) from user where user.id_user=AES_ENCRYPT(?,'nur') and user.password=AES_ENCRYPT(?,'windi')")) {
            ps.setString(1, idUser);
            ps.setString(2, new String(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    return null;
                }
            }
        } catch (SQLException e) {
            System.out.println("Notifikasi verifikasi dobel cek : " + e);
            return null;
        }
        return new String[]{idUser, Sequel.cariIsi("select nama from pegawai where nik=?", idUser)};
    }

    /** Jejak verifikasi dobel cek ke trackersql (dalam transaksi Simpan). */
    private void catatVerifikasi(Baris b) throws SQLException {
        for (int i = 0; i < 2; i++) {
            String v = i == 0 ? b.verif1 : b.verif2;
            String nik = i == 0 ? b.nip1 : b.nip2;
            if (v == null || v.isEmpty() || "-".equals(nik)) {
                continue;
            }
            try (PreparedStatement ps = koneksi.prepareStatement("insert into trackersql values(now(),?,?)")) {
                ps.setString(1, akses.getalamatip() + " DOBEL CEK OBAT petugas" + (i + 1) + "=" + nik + " (" + (i == 0 ? b.nm1 : b.nm2)
                        + ") verifikasi=" + v + " | no_rawat=" + noRawat + " waktu_simpan=" + b.ws + " tgl=" + fTgl.format(tglAktif)
                        + " sift=" + shiftAktif + " obat=" + b.nama);
                ps.setString(2, potong(akses.getkode(), 20));
                ps.executeUpdate();
            }
        }
    }

    // =====================================================================
    // Tambah obat
    // =====================================================================
    private Set<String> kunciTerpakai() {
        Set<String> s = new HashSet<>();
        for (Baris b : daftar) {
            if (!dariUnitLain(b)) {   // [juli] obat IGD tidak menghalangi rawat inap menambah barisnya sendiri
                s.add(kunci(b.kode, b.nama));
            }
        }
        return s;
    }

    private static String kunci(String kode, String nama) {
        return "-".equals(kode) || kode.isEmpty() ? "N:" + nama.trim().toLowerCase(Locale.ROOT) : "K:" + kode;
    }

    private void tambahBaris(Baris b) {
        daftar.add(b);
        model.fireTableDataChanged();
        perbaruiInfo();
    }

    private Baris barisBaru(String kode, String nama, String satuan) {
        Baris b = new Baris();
        b.kode = nz(kode, "-");
        b.nama = nama;
        b.jenis = tebakJenis(nama, satuan);
        b.rute = tebakRute(b.jenis);
        b.ha = isHighAlert(nama);
        b.unit = nmUnit;
        b.berubah = true;
        return b;
    }

    private void ambilResep() {
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih.");
            return;
        }
        final JDialog d = new JDialog(this, "Ambil dari Resep Dokter", true);
        final widget.Tanggal tglResep = new widget.Tanggal();
        tglResep.setDisplayFormat("dd-MM-yyyy");
        tglResep.setDate(tglAktif);
        tglResep.setPreferredSize(new Dimension(110, 23));
        final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Resep Ranap", "Resep Ralan/IGD"});
        cbJenis.setSelectedIndex("ranap".equals(status) ? 0 : 1);
        final JCheckBox chk7 = new JCheckBox("7 hari terakhir", "ranap".equals(status));
        final DefaultTableModel tm = new DefaultTableModel(null, new Object[]{"Pilih", "Nama Obat", "Aturan Pakai", "Jml", "Satuan",
            "Dokter", "Tgl/Jam Resep", "kode", "Keterangan"}) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 0;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 0 ? Boolean.class : Object.class;
            }
        };
        final JTable t = new JTable(tm);
        t.setRowHeight(24);
        t.getColumnModel().getColumn(0).setPreferredWidth(40);
        t.getColumnModel().getColumn(1).setPreferredWidth(260);
        t.getColumnModel().getColumn(2).setPreferredWidth(160);
        t.getColumnModel().getColumn(7).setMinWidth(0);
        t.getColumnModel().getColumn(7).setMaxWidth(0);
        final Runnable tampil = () -> {
            tm.setRowCount(0);
            for (Object[] r : bacaResep(tglResep.getDate(), chk7.isSelected(), cbJenis.getSelectedIndex() == 0)) {
                tm.addRow(r);
            }
        };
        JButton btnTampil = new JButton("Tampilkan");
        btnTampil.addActionListener(e -> tampil.run());
        cbJenis.addActionListener(e -> tampil.run());
        chk7.addActionListener(e -> tampil.run());
        JButton btnTambah = new JButton("Tambahkan ke Lembar");
        btnTambah.addActionListener(e -> {
            if (t.isEditing()) {
                t.getCellEditor().stopCellEditing();
            }
            List<Object[]> dipilih = new ArrayList<>();
            boolean adaPilihan = false;
            for (int i = 0; i < tm.getRowCount(); i++) {
                Object[] r = new Object[tm.getColumnCount()];
                for (int k = 0; k < r.length; k++) {
                    r[k] = tm.getValueAt(i, k);
                }
                adaPilihan |= Boolean.TRUE.equals(r[0]);
                dipilih.add(r);
            }
            if (!adaPilihan) {
                JOptionPane.showMessageDialog(d, "Belum ada obat yang dipilih.\nCentang obat yang akan diberikan (klik baris obatnya).");
                return;
            }
            int n = tambahDariResep(dipilih);
            d.dispose();
            if (n > 0) {
                int tanpaFrek = 0;
                for (Baris b : daftar) {
                    if (b.jml.isEmpty()) {
                        tanpaFrek++;
                    }
                }
                lblInfo.setText(lblInfo.getText() + "     |     " + n + " obat ditambahkan dari resep, isi jamnya lalu Simpan Semua.");
                if (tanpaFrek > 0) {
                    JOptionPane.showMessageDialog(this, tanpaFrek + " obat belum ada frekuensinya (aturan pakai resep kosong / tidak terbaca).\n"
                            + "Pilih kali per hari di kolom Jml yang berwarna kuning.", "Frekuensi Obat", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        JButton btnSemua = new JButton("Pilih Semua");
        btnSemua.setToolTipText("Centang semua obat yang belum ada di lembar");
        btnSemua.addActionListener(e -> {
            for (int i = 0; i < tm.getRowCount(); i++) {
                tm.setValueAt(!"sudah ada di lembar".equals(tm.getValueAt(i, 8)), i, 0);
            }
        });
        JButton btnKosong = new JButton("Kosongkan Pilihan");
        btnKosong.addActionListener(e -> {
            for (int i = 0; i < tm.getRowCount(); i++) {
                tm.setValueAt(Boolean.FALSE, i, 0);
            }
        });
        // klik di mana saja pada baris = centang/lepas (kolom Pilih tetap bisa diklik langsung)
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = t.rowAtPoint(e.getPoint()), c = t.columnAtPoint(e.getPoint());
                if (r >= 0 && c > 0 && SwingUtilities.isLeftMouseButton(e)) {
                    tm.setValueAt(!Boolean.TRUE.equals(tm.getValueAt(r, 0)), r, 0);
                }
            }
        });
        JButton btnBatal = new JButton("Batal");
        btnBatal.addActionListener(e -> d.dispose());
        // keyboard: Spasi = centang/lepas obat di baris terpilih, panah = pindah baris, Enter = tambahkan, Esc = batal
        t.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "centangResep");
        t.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "centangResep");
        t.getActionMap().put("centangResep", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Spasi = obat yang sedang disorot langsung masuk ke lembar (pilih satu obat dengan cepat)
                if (t.isEditing()) {
                    t.getCellEditor().stopCellEditing();
                }
                int r = t.getSelectedRow();
                if (r < 0) {
                    return;
                }
                if ("sudah ada di lembar".equals(tm.getValueAt(r, 8)) && JOptionPane.showConfirmDialog(d, tm.getValueAt(r, 1)
                        + " sudah ada di lembar.\nTambahkan satu baris lagi (mis. diberikan 2 kali dalam 1 jam)?", "Ambil Resep",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                for (int i = 0; i < tm.getRowCount(); i++) {
                    tm.setValueAt(i == r, i, 0);
                }
                btnTambah.doClick();
            }
        });
        t.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "tambahResep");
        t.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "tambahResep");
        t.getActionMap().put("tambahResep", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                btnTambah.doClick();
            }
        });
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Tgl. Resep :"));
        atas.add(tglResep);
        atas.add(chk7);
        atas.add(cbJenis);
        atas.add(btnTampil);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel petunjuk = new JLabel("<html><b>Satu obat:</b> pilih dengan panah atas/bawah, tekan <b>Spasi</b> = langsung masuk ke lembar.<br>"
                + "<b>Beberapa obat:</b> klik barisnya untuk mencentang, lalu <b>Enter</b> / Tambahkan ke Lembar.  <b>Esc</b> = Batal.</html>");
        petunjuk.setForeground(new Color(90, 100, 110));
        JPanel bawahKiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawahKiri.add(petunjuk);
        bawah.add(btnSemua);
        bawah.add(btnKosong);
        bawah.add(btnTambah);
        bawah.add(btnBatal);
        d.getContentPane().add(atas, BorderLayout.NORTH);
        d.getContentPane().add(new JScrollPane(t), BorderLayout.CENTER);
        JPanel kaki = new JPanel(new BorderLayout());
        // petunjuk di baris sendiri: di lebar 1000 px petunjuk 2 baris menutupi tombol Pilih Semua bila berdampingan
        kaki.add(bawahKiri, BorderLayout.NORTH);
        kaki.add(bawah, BorderLayout.SOUTH);
        d.getContentPane().add(kaki, BorderLayout.SOUTH);
        d.setSize(1000, 420);
        d.setLocationRelativeTo(this);
        tampil.run();
        if (tm.getRowCount() > 0) {
            t.setRowSelectionInterval(0, 0);   // langsung bisa pakai panah + Spasi
        }
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                t.requestFocusInWindow();
            }
        });
        d.setVisible(true);
    }

    /**
     * Baris resep dokter untuk dialog Ambil Resep: {pilih, nama, aturan pakai, jml, satuan, dokter, tgl/jam, kode, keterangan}.
     * Obat yang sama dari resep lebih lama dilewati. Semua awalnya TIDAK dicentang: user memilih sendiri obat yang
     * akan diberikan (obat yang sudah ada di lembar ditandai "sudah ada di lembar").
     */
    List<Object[]> bacaResep(Date tgl, boolean tujuhHari, boolean ranap) {
        List<Object[]> hasil = new ArrayList<>();
        Set<String> ada = kunciTerpakai();
        Set<String> sudah = new HashSet<>();
        Calendar c = Calendar.getInstance();
        c.setTime(tgl);
        String sampai = fTgl.format(c.getTime());
        if (tujuhHari) {
            c.add(Calendar.DAY_OF_MONTH, -6);
        }
        String dari = fTgl.format(c.getTime());
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select rd.kode_brng, db.nama_brng, db.kode_sat, rd.jml, rd.aturan_pakai, ro.tgl_peresepan, ro.jam_peresepan, d.nm_dokter "
                + "from resep_dokter rd inner join resep_obat ro on rd.no_resep=ro.no_resep "
                + "inner join databarang db on db.kode_brng=rd.kode_brng inner join dokter d on d.kd_dokter=ro.kd_dokter "
                + "where ro.no_rawat=? and ro.status=? and ro.tgl_peresepan between ? and ? "
                + "order by ro.tgl_peresepan desc, ro.jam_peresepan desc")) {
            ps.setString(1, noRawat);
            ps.setString(2, ranap ? "ranap" : "ralan");
            ps.setString(3, dari);
            ps.setString(4, sampai);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kode = rs.getString("kode_brng");
                    if (!sudah.add(kode)) {
                        continue;   // obat yang sama dari resep lebih lama dilewati
                    }
                    boolean dipakai = ada.contains(kunci(kode, ""));
                    String jml = rs.getString("jml");
                    if (jml != null && jml.endsWith(".0")) {
                        jml = jml.substring(0, jml.length() - 2);
                    }
                    hasil.add(new Object[]{Boolean.FALSE, rs.getString("nama_brng"), nz(rs.getString("aturan_pakai"), ""), nz(jml, ""),
                        nz(rs.getString("kode_sat"), ""), rs.getString("nm_dokter"),
                        fTglTampil.format(rs.getDate("tgl_peresepan")) + " " + rs.getString("jam_peresepan"), kode,
                        dipakai ? "sudah ada di lembar" : ""});
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi LembarJadwalObat.bacaResep : " + e);
            JOptionPane.showMessageDialog(this, "Gagal membaca resep:\n" + e.getMessage());
        }
        return hasil;
    }

    /** Tambahkan baris resep terpilih (format bacaResep) ke lembar. @return jumlah obat ditambahkan */
    int tambahDariResep(List<Object[]> baris) {
        int n = 0;
        for (Object[] r : baris) {
            if (Boolean.TRUE.equals(r[0])) {
                Baris b = barisBaru(r[7].toString(), r[1].toString(), r[4].toString());
                b.dosis = r[2].toString();
                // Jml = frekuensi/hari dari aturan pakai (dicari ulang di hitungSisa); jumlah resep bukan Jml
                daftar.add(b);
                n++;
            }
        }
        model.fireTableDataChanged();
        perbaruiInfo();
        return n;
    }

    private void tambahObatManual() {
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih.");
            return;
        }
        String cari = JOptionPane.showInputDialog(this, "Ketik nama/kode obat atau BHP :", "Tambah Obat/BHP", JOptionPane.QUESTION_MESSAGE);
        if (cari == null || cari.trim().isEmpty()) {
            return;
        }
        cari = cari.trim();
        DefaultListModel<String> lm = new DefaultListModel<>();
        List<String[]> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select kode_brng, nama_brng, kode_sat from databarang where (nama_brng like ? or kode_brng like ?) "
                + "and status='1' order by nama_brng limit 100")) {
            ps.setString(1, "%" + cari + "%");
            ps.setString(2, "%" + cari + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new String[]{rs.getString(1), rs.getString(2), nz(rs.getString(3), "")});
                    lm.addElement(rs.getString(2) + "   [" + rs.getString(1) + " / " + nz(rs.getString(3), "-") + "]");
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi LembarJadwalObat.tambahObatManual : " + e);
        }
        lm.addElement("(Pakai teks \"" + cari + "\" apa adanya, tanpa kode barang)");
        JList<String> list = new JList<>(lm);
        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        list.setSelectedIndex(0);
        list.setVisibleRowCount(14);
        JScrollPane sp = new JScrollPane(list);
        sp.setPreferredSize(new Dimension(520, 300));
        int ok = JOptionPane.showConfirmDialog(this, sp, "Pilih obat/BHP (boleh lebih dari satu, Ctrl+klik)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        for (int idx : list.getSelectedIndices()) {
            if (idx < hasil.size()) {
                String[] h = hasil.get(idx);
                daftar.add(barisBaru(h[0], h[1], h[2]));
            } else {
                daftar.add(barisBaru("-", potong(cari, 255), ""));
            }
        }
        model.fireTableDataChanged();
        perbaruiInfo();
    }

    private void salinDariTanggal() {
        if (noRawat.isEmpty()) {
            return;
        }
        widget.Tanggal tgl = new widget.Tanggal();
        tgl.setDisplayFormat("dd-MM-yyyy");
        Calendar c = Calendar.getInstance();
        c.setTime(tglAktif);
        c.add(Calendar.DAY_OF_MONTH, -1);
        tgl.setDate(c.getTime());
        tgl.setPreferredSize(new Dimension(100, 23));
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 3, 3, 3);
        g.anchor = GridBagConstraints.WEST;
        p.add(new JLabel("Salin jadwal shift " + shiftAktif + " dari tanggal :"), g);
        g.gridx = 1;
        p.add(tgl, g);
        g.gridx = 0;
        g.gridy = 1;
        g.gridwidth = 2;
        p.add(new JLabel("Petugas dobel cek tidak ikut disalin (harus diverifikasi ulang)."), g);
        g.gridy = 2;
        p.add(new JLabel("Hasil salinan belum tersimpan sampai Anda klik Simpan Semua."), g);
        if (JOptionPane.showConfirmDialog(this, p, "Salin Jadwal", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        int[] h = salinDari(tgl.getDate(), false);   // dobel cek wajib diverifikasi ulang, tidak disalin
        JOptionPane.showMessageDialog(this, h[0] == 0 && h[1] == 0
                ? "Tidak ada jadwal shift " + shiftAktif + " pada tanggal " + fTglTampil.format(tgl.getDate()) + "."
                : h[0] + " obat disalin" + (h[1] > 0 ? ", " + h[1] + " dilewati karena sudah ada" : "") + ".\nPeriksa lalu klik Simpan Semua.");
    }

    /** Salin baris shift aktif dari tanggal lain ke lembar (belum disimpan). @return {disalin, dilewati} */
    int[] salinDari(Date dari, boolean ikutPetugas) {
        Set<String> ada = kunciTerpakai();
        int n = 0, lewat = 0;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select po.*, ifnull(pg1.nama,'-') nm1, ifnull(pg2.nama,'-') nm2 from pemberian_obat po "
                + "left join pegawai pg1 on pg1.nik=po.nip_petugas1 left join pegawai pg2 on pg2.nik=po.nip_petugas2 "
                + "where po.no_rawat=? and po.tgl_pemberian=? and po.sift=? order by po.waktu_simpan")) {
            ps.setString(1, noRawat);
            ps.setString(2, fTgl.format(dari));
            ps.setString(3, shiftAktif);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kode = nz(rs.getString("kode_brng"), "-");
                    String nama = nz(rs.getString("nama_obat"), "");
                    if (!ada.add(kunci(kode, nama))) {
                        lewat++;
                        continue;
                    }
                    Baris b = new Baris();
                    b.kode = kode;
                    b.nama = nama;
                    b.dosis = nz(rs.getString("dosis"), "");
                    b.rute = nz(rs.getString("cara_pemberian"), "");
                    b.jenis = nz(rs.getString("jenis_obat"), "-");
                    b.jml = nz(rs.getString("jlh_obat"), "");
                    b.sumberJml = isFrekuensi(b.jml) ? "disalin dari tanggal lain" : "";
                    b.sisa = "";
                    b.unit = nmUnit;
                    for (int k = 1; k <= 10; k++) {
                        if ("ya".equals(rs.getString("cek_jam" + k))) {
                            String j = rs.getString(k == 1 ? "jadwal_pemberian" : "jadwal_pemberian" + k);
                            b.jam[k - 1] = j == null ? "00:00:00" : j;
                        }
                        b.ket[k - 1] = nz(rs.getString("ket" + k), "");
                    }
                    b.ha = "ya".equals(rs.getString("cek_dobel")) || isHighAlert(nama);
                    if (ikutPetugas) {
                        b.nip1 = nz(rs.getString("nip_petugas1"), "-");
                        b.nip2 = nz(rs.getString("nip_petugas2"), "-");
                        b.nm1 = "-".equals(b.nip1) ? "-" : rs.getString("nm1");
                        b.nm2 = "-".equals(b.nip2) ? "-" : rs.getString("nm2");
                    }
                    b.berubah = true;
                    daftar.add(b);
                    n++;
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi LembarJadwalObat.salin : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyalin:\n" + e.getMessage());
        }
        int maks = jumlahKolomJam;
        for (Baris b : daftar) {
            for (int k = 0; k < 10; k++) {
                if (b.jam[k] != null && k + 1 > maks) {
                    maks = k + 1;
                }
            }
        }
        if (maks != jumlahKolomJam) {
            jumlahKolomJam = maks;
            model.fireTableStructureChanged();
            aturLebarKolom();
        } else {
            model.fireTableDataChanged();
        }
        perbaruiInfo();
        return new int[]{n, lewat};
    }

    // =====================================================================
    // Hapus
    // =====================================================================
    private void hapusObatTerpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0 || barisPelaksana(r)) {
            JOptionPane.showMessageDialog(this, "Pilih dulu baris obat yang akan dihapus.");
            return;
        }
        hapusObat(r);
    }

    private void hapusObat(int r) {
        if (r < 0 || r >= daftar.size()) {
            return;
        }
        Baris b = daftar.get(r);
        if (dariUnitLain(b)) {
            infoUnitLain(b);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus " + b.nama + " dari jadwal shift " + shiftAktif + " tanggal "
                + fTglTampil.format(tglAktif) + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        if (!b.ws.isEmpty()) {
            try (PreparedStatement ps = koneksi.prepareStatement("delete from pemberian_obat where waktu_simpan=? and no_rawat=?")) {
                ps.setString(1, b.ws);
                ps.setString(2, noRawat);
                ps.executeUpdate();
                Sequel.SimpanTrack("delete from pemberian_obat where waktu_simpan='" + b.ws + "' and no_rawat='" + noRawat + "'");
            } catch (Exception e) {
                System.out.println("Notifikasi LembarJadwalObat.hapus : " + e);
                JOptionPane.showMessageDialog(this, "Gagal menghapus:\n" + e.getMessage());
                return;
            }
        }
        daftar.remove(r);
        lepasPelaksanaTanpaObat();
        model.fireTableDataChanged();
        perbaruiInfo();
    }

    // =====================================================================
    // Simpan
    // =====================================================================
    private boolean adaPerubahan() {
        if (pelaksanaBerubah) {
            return true;
        }
        for (Baris b : daftar) {
            if (b.berubah) {
                return true;
            }
        }
        return false;
    }

    private static String potong(String s, int maks) {
        s = s == null ? "" : s.trim();
        return s.length() > maks ? s.substring(0, maks) : s;
    }

    private LinkedHashMap<String, String> nilaiKolom(Baris b) {
        LinkedHashMap<String, String> m = new LinkedHashMap<>();
        m.put("nama_obat", potong(b.nama, 255));
        m.put("dosis", b.dosis == null ? "" : b.dosis.trim());
        m.put("cara_pemberian", potong(b.rute, 180));
        m.put("jlh_sisa_obat", potong(b.sisaOtomatis ? b.sisa : b.sisaLama, 20));
        m.put("status", "ranap".equals(status) ? "Ranap" : "Ralan");
        m.put("kode_brng", potong(nz(b.kode, "-"), 15));
        m.put("tgl_pemberian", fTgl.format(tglAktif));
        m.put("nm_unit", potong(nz(b.unit, nmUnit), 160));
        m.put("jlh_obat", potong(b.jml.isEmpty() ? b.jmlLama : b.jml, 10));
        m.put("jenis_obat", nz(b.jenis, "-"));
        for (int k = 1; k <= 10; k++) {
            m.put("cek_jam" + k, b.jam[k - 1] != null ? "ya" : "tidak");
        }
        for (int k = 1; k <= 10; k++) {
            m.put(k == 1 ? "jadwal_pemberian" : "jadwal_pemberian" + k, b.jam[k - 1] != null ? b.jam[k - 1] : "00:00:00");
        }
        for (int k = 1; k <= 10; k++) {
            // jam kosong + alasan = obat TIDAK diberikan (status & alasan tetap tercatat)
            m.put("ket" + k, b.jam[k - 1] != null || ALASAN_TIDAK_DIBERI.contains(b.ket[k - 1]) ? potong(b.ket[k - 1], 100) : "");
        }
        // kolom HA = centang "Double Check Obat" form lama: petugas dobel cek hanya ada untuk obat high alert
        m.put("cek_dobel", b.ha ? "ya" : "tidak");
        m.put("nip_petugas1", b.ha ? nz(b.nip1, "-") : "-");
        m.put("nip_petugas2", b.ha ? nz(b.nip2, "-") : "-");
        m.put("sift", shiftAktif);
        return m;
    }

    private boolean waktuSimpanTerpakai(String ws) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement("select count(*) from pemberian_obat where waktu_simpan=?")) {
            ps.setString(1, ws);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Detik kosong berikutnya, mundur dari penunjukWaktu. */
    private String waktuSimpanBebas(Set<String> dipakai) throws SQLException {
        for (int i = 0; i < 3600; i++) {
            String s = fWaktu.format(new Date(penunjukWaktu));
            penunjukWaktu -= 1000;
            if (!dipakai.contains(s) && !waktuSimpanTerpakai(s)) {
                dipakai.add(s);
                return s;
            }
        }
        throw new SQLException("Tidak menemukan waktu simpan yang kosong.");
    }

    private boolean simpanSemua() {
        if (tabel.isEditing()) {
            tabel.getCellEditor().stopCellEditing();
        }
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih.");
            return false;
        }
        lepasPelaksanaTanpaObat();   // petugas pelaksana hanya untuk jam yang ada pemberian obatnya
        if (!adaPerubahan()) {
            JOptionPane.showMessageDialog(this, "Tidak ada perubahan yang perlu disimpan.");
            return true;
        }
        // ---- validasi ----
        StringBuilder tanpaJam = new StringBuilder();
        StringBuilder dobelKurang = new StringBuilder();
        for (Baris b : daftar) {
            if (b.nama.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ada baris obat tanpa nama. Isi nama obat atau hapus barisnya.");
                return false;
            }
            if (!b.berubah) {
                continue;
            }
            if (b.jumlahJam() == 0) {
                tanpaJam.append("\n - ").append(b.nama);
            }
            if (b.ha && b.jumlahJam() > 0 && !b.dobelLengkap()) {
                dobelKurang.append("\n - ").append(b.nama);
            }
        }
        if (tanpaJam.length() > 0 && JOptionPane.showConfirmDialog(this, "Obat berikut belum diberi jam pemberian:" + tanpaJam
                + "\n\nTetap simpan?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return false;
        }
        if (dobelKurang.length() > 0 && JOptionPane.showConfirmDialog(this, "Obat HIGH ALERT berikut belum lengkap dobel ceknya (petugas 1 & 2):"
                + dobelKurang + "\n\nTetap simpan?", "Dobel Cek High Alert", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return false;
        }
        // peringatan lunak: rute/dosis/frekuensi/petugas pelaksana (perawat sibuk tetap bisa menyimpan)
        periksaKelengkapan();
        String kurang = daftarKurangLengkap();
        if (!kurang.isEmpty() && JOptionPane.showConfirmDialog(this, "Isian berikut belum lengkap (dianjurkan untuk akreditasi & SATUSEHAT):" + kurang
                + "\n\nSimpan sekarang?   (No / Tidak = lengkapi dulu)", "Kelengkapan Isian", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            isiChip();
            if (panelCek.getComponentCount() > 0) {
                java.awt.Component c0 = panelCek.getComponent(0);
                for (java.awt.event.MouseListener ml : c0.getMouseListeners()) {
                    ml.mouseClicked(new MouseEvent(c0, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 0, 0, 1, false));
                }
            }
            return false;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int baru = 0, ubah = 0;
        boolean autoLama = true;
        List<Baris> wsBaru = new ArrayList<>();
        try {
            autoLama = koneksi.getAutoCommit();
            koneksi.setAutoCommit(false);
            // waktu dasar dari server DB; baris baru memakai detik kosong mundur dari sini
            List<Baris> barisBaru = new ArrayList<>();
            for (Baris b : daftar) {
                if (b.berubah && b.ws.isEmpty()) {
                    barisBaru.add(b);
                }
            }
            if (!barisBaru.isEmpty()) {
                penunjukWaktu = fWaktu.parse(Sequel.cariIsi("select now()")).getTime();
                Set<String> dipakai = new HashSet<>();
                List<String> waktu = new ArrayList<>();
                for (int i = 0; i < barisBaru.size(); i++) {
                    waktu.add(waktuSimpanBebas(dipakai));
                }
                // waktu dibuat mundur; dibalik supaya urutan simpan = urutan di lembar
                for (int i = 0; i < barisBaru.size(); i++) {
                    Baris b = barisBaru.get(i);
                    String ws = waktu.get(waktu.size() - 1 - i);
                    LinkedHashMap<String, String> m = nilaiKolom(b);
                    StringBuilder kol = new StringBuilder("no_rawat,waktu_simpan");
                    StringBuilder tanya = new StringBuilder("?,?");
                    for (String k : m.keySet()) {
                        kol.append(',').append(k);
                        tanya.append(",?");
                    }
                    String sql = "insert into pemberian_obat (" + kol + ") values (" + tanya + ")";
                    for (int coba = 0; ; coba++) {
                        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                            int p = 1;
                            ps.setString(p++, noRawat);
                            ps.setString(p++, ws);
                            for (String v : m.values()) {
                                ps.setString(p++, v);
                            }
                            ps.executeUpdate();
                            break;
                        } catch (SQLException e) {
                            boolean duplikat = "23000".equals(e.getSQLState()) && e.getErrorCode() == 1062;
                            if (!duplikat || coba >= 20) {
                                throw e;
                            }
                            ws = waktuSimpanBebas(dipakai);   // detik direbut user lain, ambil detik kosong lain
                        }
                    }
                    Sequel.SimpanTrack(sql + " [" + noRawat + ", " + ws + ", " + b.nama + "]");
                    b.ws = ws;
                    catatVerifikasi(b);
                    wsBaru.add(b);
                    baru++;
                }
            }
            for (Baris b : daftar) {
                if (!b.berubah || barisBaru.contains(b)) {
                    continue;
                }
                LinkedHashMap<String, String> m = nilaiKolom(b);
                StringBuilder set = new StringBuilder();
                for (String k : m.keySet()) {
                    set.append(set.length() == 0 ? "" : ",").append(k).append("=?");
                }
                String sql = "update pemberian_obat set " + set + " where waktu_simpan=? and no_rawat=?";
                try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                    int p = 1;
                    for (String v : m.values()) {
                        ps.setString(p++, v);
                    }
                    ps.setString(p++, b.ws);
                    ps.setString(p, noRawat);
                    ps.executeUpdate();
                }
                Sequel.SimpanTrack(sql + " [" + b.ws + ", " + noRawat + ", " + b.nama + "]");
                catatVerifikasi(b);
                ubah++;
            }
            if (pelaksanaBerubah) {
                simpanPelaksana();
            }
            koneksi.commit();
        } catch (Exception e) {
            try {
                koneksi.rollback();
            } catch (Exception ex) {
                System.out.println("Notifikasi rollback : " + ex);
            }
            // transaksi dibatalkan: baris baru yang sempat diberi waktu_simpan belum ada di DB
            for (Baris b : wsBaru) {
                b.ws = "";
            }
            setCursor(Cursor.getDefaultCursor());
            System.out.println("Notifikasi LembarJadwalObat.simpan : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyimpan, tidak ada data yang tersimpan:\n" + e.getMessage(),
                    "Gagal", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            try {
                koneksi.setAutoCommit(autoLama);
            } catch (Exception ex) {
                System.out.println("Notifikasi autocommit : " + ex);
            }
        }
        setCursor(Cursor.getDefaultCursor());
        JOptionPane.showMessageDialog(this, "Tersimpan: " + baru + " obat baru, " + ubah + " obat diubah"
                + (pelaksanaBerubah ? ", petugas pelaksana diperbarui" : "") + ".");
        muat();
        return true;
    }

    private void simpanPelaksana() throws SQLException {
        String ws = wsPelaksana;
        if (ws.isEmpty()) {
            // mungkin sudah diisi user lain sejak dibuka
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "select waktu_simpan from pelaksana_pemberian_obat where no_rawat=? and tgl_pemberian=? and nm_unit=? and sift=? limit 1")) {
                ps.setString(1, noRawat);
                ps.setString(2, fTgl.format(tglAktif));
                ps.setString(3, nmUnit);
                ps.setString(4, shiftAktif);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        ws = rs.getString(1);
                    }
                }
            }
        }
        StringBuilder kol = new StringBuilder();
        for (int k = 1; k <= 10; k++) {
            kol.append(k == 1 ? "" : ",").append("nip_petugas_jam").append(k);
        }
        if (ws.isEmpty()) {
            // [juli] PK = (waktu_simpan, no_rawat): IGD & rawat inap bisa menyimpan petugas pasien yang sama pada detik
            // yang sama -> ambil detik kosong mundur dari now(), seperti waktu_simpan pemberian_obat
            String wsBaru = "";
            try (PreparedStatement pw = koneksi.prepareStatement(
                    "select date_format(now() - interval ? second,'%Y-%m-%d %H:%i:%s') w, "
                    + "(select count(*) from pelaksana_pemberian_obat where no_rawat=? and waktu_simpan=now() - interval ? second) n")) {
                for (int i = 0; i < 300 && wsBaru.isEmpty(); i++) {
                    pw.setInt(1, i);
                    pw.setString(2, noRawat);
                    pw.setInt(3, i);
                    try (ResultSet rs = pw.executeQuery()) {
                        if (rs.next() && rs.getInt("n") == 0) {
                            wsBaru = rs.getString("w");
                        }
                    }
                }
            }
            String sql = "insert into pelaksana_pemberian_obat (no_rawat,waktu_simpan,tgl_pemberian,sift," + kol
                    + ",nm_unit) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                int p = 1;
                ps.setString(p++, noRawat);
                ps.setString(p++, wsBaru.isEmpty() ? fWaktu.format(new Date()) : wsBaru);
                ps.setString(p++, fTgl.format(tglAktif));
                ps.setString(p++, shiftAktif);
                for (int k = 0; k < 10; k++) {
                    ps.setString(p++, nz(nipPelaksana[k], "-"));
                }
                ps.setString(p, nmUnit);
                ps.executeUpdate();
            }
            Sequel.SimpanTrack(sql + " [" + noRawat + ", " + shiftAktif + "]");
        } else {
            StringBuilder set = new StringBuilder();
            for (int k = 1; k <= 10; k++) {
                set.append(k == 1 ? "" : ",").append("nip_petugas_jam").append(k).append("=?");
            }
            String sql = "update pelaksana_pemberian_obat set " + set + " where waktu_simpan=? and no_rawat=?";
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                int p = 1;
                for (int k = 0; k < 10; k++) {
                    ps.setString(p++, nz(nipPelaksana[k], "-"));
                }
                ps.setString(p++, ws);
                ps.setString(p, noRawat);
                ps.executeUpdate();
            }
            Sequel.SimpanTrack(sql + " [" + ws + ", " + noRawat + "]");
        }
    }

    // =====================================================================
    // Pindah tanggal/shift, keluar
    // =====================================================================
    /** @return true bila boleh lanjut (tak ada perubahan, sudah disimpan, atau dibuang). */
    private boolean konfirmasiPerubahan() {
        if (tabel.isEditing()) {
            tabel.getCellEditor().stopCellEditing();
        }
        if (!adaPerubahan()) {
            return true;
        }
        int p = JOptionPane.showConfirmDialog(this, "Ada perubahan jadwal shift " + shiftAktif + " tanggal " + fTglTampil.format(tglAktif)
                + " yang belum disimpan.\nSimpan sekarang?", "Belum Disimpan", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (p == JOptionPane.YES_OPTION) {
            return simpanSemua();
        }
        return p == JOptionPane.NO_OPTION;
    }

    private void gantiShift(String s) {
        if (s.equals(shiftAktif)) {
            return;
        }
        if (!konfirmasiPerubahan()) {
            pilihTombolShift(shiftAktif);
            return;
        }
        shiftAktif = s;
        muat();
    }

    private void gantiTanggal() {
        Date baru = tglBeri.getDate();
        if (fTgl.format(baru).equals(fTgl.format(tglAktif))) {
            return;
        }
        if (!konfirmasiPerubahan()) {
            sedangMemuat = true;
            tglBeri.setDate(tglAktif);
            sedangMemuat = false;
            return;
        }
        tglAktif = baru;
        muat();
    }

    private void keluar() {
        if (konfirmasiPerubahan()) {
            dispose();
        }
    }

    /**
     * Teks catatan pemberian obat shift ini untuk CPPT: per obat dosis + rute, jam diberikan (+ keterangan, petugas
     * pelaksana) dan jam tidak diberikan + alasan. @return "" bila belum ada pemberian/tidak diberikan.
     */
    String teksCppt() {
        StringBuilder s = new StringBuilder();
        for (Baris b : daftar) {
            List<String> diberi = new ArrayList<>(), tidak = new ArrayList<>();
            for (int k = 0; k < 10; k++) {
                String jj = k < jamShift.size() ? jamShift.get(k) : String.format("%02d", k + 1);
                if (b.jam[k] != null) {
                    String petugas = namaPendek(petugasBaris(b, k));   // [juli] obat IGD -> petugas IGD
                    String ketJam = b.ket[k].trim();
                    diberi.add(b.jam[k].substring(0, 5) + (ketJam.isEmpty() ? "" : " " + ketJam) + (petugas.isEmpty() ? "" : " (" + petugas + ")"));
                } else if (ALASAN_TIDAK_DIBERI.contains(b.ket[k])) {
                    tidak.add(jj + " (" + b.ket[k].toLowerCase(Locale.ROOT) + ")");
                }
            }
            if (diberi.isEmpty() && tidak.isEmpty()) {
                continue;
            }
            StringBuilder o = new StringBuilder("- ").append(dariUnitLain(b) ? "[" + labelUnit(b.unit) + "] " : "").append(b.nama.trim());
            if (!b.dosis.trim().isEmpty()) {
                o.append(' ').append(b.dosis.trim());
            }
            if (!b.rute.trim().isEmpty() && !(" " + b.dosis.toLowerCase(Locale.ROOT) + " ").contains(" " + b.rute.toLowerCase(Locale.ROOT) + " ")) {
                o.append(' ').append(b.rute.trim());
            }
            if (b.ha) {
                o.append(" [high alert").append(b.dobelLengkap() ? ", dobel cek " + namaPendek(b.nm1) + " & " + namaPendek(b.nm2) : "").append(']');
            }
            if (!diberi.isEmpty()) {
                o.append(", jam ").append(String.join(", ", diberi));
            }
            if (!tidak.isEmpty()) {
                o.append(diberi.isEmpty() ? ", " : "; ").append("tidak diberikan jam ").append(String.join(", ", tidak));
            }
            s.append(s.length() == 0 ? "" : "\n").append(o);
        }
        return s.length() == 0 ? "" : "Obat diberikan shift " + shiftAktif + " " + fTglTampil.format(tglAktif) + ":\n" + s;
    }

    private void copyKeCppt() {
        if (tabel.isEditing()) {
            tabel.getCellEditor().stopCellEditing();
        }
        String s = teksCppt();
        if (s.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada obat yang diberikan (atau dicatat tidak diberikan) pada shift ini.");
            return;
        }
        akses2.setCopyData(s);   // tetap diisi seperti form lama
        try {
            // clipboard Windows: di CPPT cukup klik kolom tujuan lalu Ctrl+V
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(s), null);
        } catch (Exception e) {
            System.out.println("Notifikasi LembarJadwalObat.copyKeCppt : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyalin ke clipboard:\n" + e.getMessage());
            return;
        }
        javax.swing.JTextArea isi = new javax.swing.JTextArea(s, Math.min(12, s.split("\n").length + 1), 70);
        isi.setEditable(false);
        isi.setLineWrap(true);
        isi.setWrapStyleWord(true);
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.add(new JLabel("Sudah disalin ke clipboard. Buka CPPT, klik kolom tujuan (mis. Instruksi/Plan), lalu tekan Ctrl+V."), BorderLayout.NORTH);
        p.add(new JScrollPane(isi), BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, p, "Copy ke CPPT", JOptionPane.INFORMATION_MESSAGE);
    }

    private void bukaNotepad() {
        akses.setform("DlgPemberianObatPasien");
        DlgNotepad form = new DlgNotepad(null, false);
        form.setSize(Math.max(800, getWidth() - 40), Math.max(500, getHeight() - 40));
        form.setLocationRelativeTo(this);
        form.setData(akses.getkode());
        form.setVisible(true);
    }

    /** Cetak laporan lama (rptCatatanBeriObat) lewat jendela cetak form lama, tanggal = tanggal lembar. */
    private void cetak() {
        if (noRawat.isEmpty()) {
            return;
        }
        if (!konfirmasiPerubahan()) {
            return;
        }
        if (Sequel.cariInteger("select count(-1) from pemberian_obat where no_rawat=?", noRawat) == 0) {
            JOptionPane.showMessageDialog(this, "Data pemberian obat pasien ini belum tersimpan, belum ada yang bisa dicetak.");
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            DlgPemberianObatPasien f = new DlgPemberianObatPasien(null, false);
            f.emptTeks();
            f.isCek();
            f.setData(noRawat, noRM, nmPasien, status, nmUnit);
            f.bukaJendelaCetak(tglAktif, this);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void bukaModeLengkap() {
        if (noRawat.isEmpty()) {
            return;
        }
        if (!konfirmasiPerubahan()) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        DlgPemberianObatPasien f = new DlgPemberianObatPasien(null, false);
        f.emptTeks();
        f.isCek();
        f.setData(noRawat, noRM, nmPasien, status, nmUnit);
        f.setSize(getWidth(), getHeight());
        f.setLocationRelativeTo(this);
        f.setAlwaysOnTop(false);
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (!adaPerubahan()) {
                    muat();
                }
            }
        });
        setCursor(Cursor.getDefaultCursor());
        f.setVisible(true);
    }

    private void perbaruiInfo() {
        hitungSisa();
        periksaKelengkapan();
        int obat = daftar.size(), jam = 0, haKurang = 0, belum = 0, tidakDiberi = 0;
        for (Baris b : daftar) {
            jam += b.jumlahJam();
            for (int k = 0; k < 10; k++) {
                tidakDiberi += b.jam[k] == null && ALASAN_TIDAK_DIBERI.contains(b.ket[k]) ? 1 : 0;
            }
            if (b.ha && b.jumlahJam() > 0 && !b.dobelLengkap()) {
                haKurang++;
            }
            if (b.berubah) {
                belum++;
            }
        }
        lblJamShift.setText("  jam " + rentangShift());
        StringBuilder s = new StringBuilder("Shift " + shiftAktif + ", " + fTglTampil.format(tglAktif) + "  :  "
                + obat + " obat, " + jam + " jam pemberian");
        if (tidakDiberi > 0) {
            s.append("     |     ").append(tidakDiberi).append(" tidak diberikan");
        }
        if (belum > 0 || pelaksanaBerubah) {
            s.append("     |     ").append(belum).append(" obat").append(pelaksanaBerubah ? " + petugas pelaksana" : "")
                    .append(" belum disimpan");
        }
        lblInfo.setText(s.toString());
        lblInfo.setForeground(haKurang > 0 ? WARNA_MERAH : TemaKhanza.TEKS);
        isiChip();
    }

    // =====================================================================
    // Kelengkapan isian (prinsip 6 benar SKP 3 + kebutuhan MedicationAdministration SATUSEHAT):
    // rute baku, dosis, frekuensi, petugas pelaksana per jam, dobel cek high alert. Ringkasan berupa chip
    // di atas tabel; klik chip = lompat ke sel pertama yang perlu dilengkapi.
    // =====================================================================
    private static final Color CHIP_MERAH_BG = new Color(0xFCE4E2), CHIP_KUNING_BG = new Color(0xFFF1C9),
            CHIP_HIJAU_BG = new Color(0xDFF2E6), CHIP_ORANYE_BG = new Color(0xFDE7D2), CHIP_ABU_BG = new Color(0xEEF1F3);
    /** [juli] latar baris obat unit lain (hanya dibaca) */
    private static final Color WARNA_UNIT_LAIN = new Color(0xF1F3F5);
    private final JPanel panelCek = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
    private final List<String> teksChipTerakhir = new ArrayList<>();

    /**
     * Rute baku (nilai cara_pemberian seragam, siap dipetakan ke kode rute SATUSEHAT) dari teks bebas:
     * "PO"/"oral" -> Oral, "iv"/"intravena" -> IV, "nebu"/"uap"/"INH"/"hirup" -> Inhalasi, "subcutan" -> SC, ...
     * @return null bila tidak jelas (mis. "injeksi": perlu dipilih IV/IM/SC).
     */
    static String ruteBaku(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        String t = " " + teks.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim() + " ";
        if (has(t, " drip ", " infus ", " infusion ")) {
            return "Drip";
        }
        if (has(t, " tetes mata ", " eye ")) {
            return "Tetes mata";
        }
        if (has(t, " tetes telinga ", " ear ")) {
            return "Tetes telinga";
        }
        if (has(t, " sublingual ", " sl ")) {
            return "Sublingual";
        }
        if (has(t, " intranasal ", " nasal ", " hidung ")) {
            return "Intranasal";
        }
        if (has(t, " intravaginal ", " vaginal ", " pervaginam ")) {
            return "Intravaginal";
        }
        if (has(t, " rektal ", " rectal ", " per rektal ", " anal ")) {
            return "Rektal";
        }
        if (has(t, " im ", " i m ", " intramuskular ", " intramuscular ")) {
            return "IM";
        }
        if (has(t, " sc ", " s c ", " subcutan ", " subkutan ", " subcutaneous ", " sk ")) {
            return "SC";
        }
        if (has(t, " iv ", " i v ", " intravena ", " intravenous ", " bolus ")) {
            return "IV";
        }
        if (has(t, " inh ", " inhalasi ", " inhalation ", " nebu", " uap ", " hirup ", " inhaler ")) {
            return "Inhalasi";
        }
        if (has(t, " po ", " p o ", " oral ", " per oral ", " peroral ", " diminum ", " minum ")) {
            return "Oral";
        }
        if (has(t, " topikal ", " topical ", " oles ", " kulit ")) {
            return "Topikal";
        }
        return null;
    }

    /** @return true bila rute termasuk daftar rute baku lembar. */
    static boolean isRuteBaku(String r) {
        return r != null && !r.isEmpty() && java.util.Arrays.asList(RUTE).contains(r);
    }

    /** Rapikan rute ke nilai baku (dari isian, dosis, atau jenis) & tandai isian yang perlu dilengkapi. */
    private void periksaKelengkapan() {
        for (Baris b : daftar) {
            if (dariUnitLain(b)) {
                b.ruteKurang = false;   // [juli] obat unit lain ditampilkan apa adanya (tidak bisa diubah di sini)
                b.dosisKurang = false;
                continue;
            }
            if (!isRuteBaku(b.rute)) {
                String r = ruteBaku(b.rute);
                if (r == null) {
                    r = ruteBaku(b.dosis);   // "1 gr IV", "2 x 1 g IV"
                }
                if (r == null && b.rute.trim().isEmpty()) {
                    r = tebakRute(b.jenis);
                }
                if (r != null && !r.isEmpty()) {
                    if (b.ruteAsal.isEmpty() && !b.rute.trim().isEmpty()) {
                        b.ruteAsal = b.rute.trim();
                    }
                    b.rute = r;   // tersimpan saat baris disimpan (seperti kode barang dari nama)
                }
            }
            b.ruteKurang = !isRuteBaku(b.rute);
            b.dosisKurang = b.dosis == null || b.dosis.trim().isEmpty();
        }
    }

    /** @return 2 = wajib dilengkapi (merah), 1 = perlu dilengkapi (kuning), 0 = lengkap. */
    private static int levelStatus(Baris b) {
        if (b.ha && b.jumlahJam() > 0 && !b.dobelLengkap()) {
            return 2;
        }
        return b.ruteKurang || b.dosisKurang || b.jml.isEmpty() ? 1 : 0;
    }

    /** Teks chip ringkasan terakhir (untuk uji). */
    List<String> teksChip() {
        return new ArrayList<>(teksChipTerakhir);
    }

    private void isiChip() {
        panelCek.removeAll();
        teksChipTerakhir.clear();
        int ha = -1, rute = -1, dosis = -1, frek = -1, lebih = -1, lewat = -1;
        int nHa = 0, nRute = 0, nDosis = 0, nFrek = 0, nLebih = 0, nLewat = 0, nLengkap = 0, nMilik = 0, nUnitLain = 0;
        for (int i = 0; i < daftar.size(); i++) {
            Baris b = daftar.get(i);
            if (dariUnitLain(b)) {
                nUnitLain++;   // [juli] obat unit lain tidak dinilai kelengkapannya di lembar ini
                continue;
            }
            nMilik++;
            if (b.ha && b.jumlahJam() > 0 && !b.dobelLengkap()) {
                nHa++;
                ha = ha < 0 ? i : ha;
            }
            if (b.ruteKurang) {
                nRute++;
                rute = rute < 0 ? i : rute;
            }
            if (b.dosisKurang) {
                nDosis++;
                dosis = dosis < 0 ? i : dosis;
            }
            if (b.jml.isEmpty()) {
                nFrek++;
                frek = frek < 0 ? i : frek;
            }
            if (b.sisaOtomatis && b.sisa.startsWith("-") && !"-".equals(b.sisa)) {
                nLebih++;
                lebih = lebih < 0 ? i : lebih;
            }
            if (b.terlewat) {
                nLewat++;
                lewat = lewat < 0 ? i : lewat;
            }
            nLengkap += levelStatus(b) == 0 ? 1 : 0;
        }
        int nPetugas = 0, jamPetugas = -1;
        for (int k = 0; k < jumlahKolomJam && k < 10; k++) {
            if (jamTanpaPetugas(k)) {
                nPetugas++;
                jamPetugas = jamPetugas < 0 ? k : jamPetugas;
            }
        }
        final int fHa = ha, fRute = rute, fDosis = dosis, fFrek = frek, fLebih = lebih, fLewat = lewat, fJam = jamPetugas;
        if (nHa > 0) {
            chip(nHa + " high alert belum dobel cek", CHIP_MERAH_BG, WARNA_MERAH, () -> lompat(fHa, kolomDobel(), false));
        }
        if (nPetugas > 0) {
            chip(nPetugas + " jam belum ada petugas", CHIP_MERAH_BG, WARNA_MERAH, () -> {
                lompat(daftar.size(), C_JAM0 + fJam, false);
                menuPelaksana(fJam, null);
            });
        }
        if (nLebih > 0) {
            chip(nLebih + " melebihi frekuensi", CHIP_MERAH_BG, WARNA_MERAH, () -> lompat(fLebih, C_SISA, false));
        }
        if (nRute > 0) {
            chip(nRute + " rute perlu dipilih", CHIP_KUNING_BG, WARNA_ORANYE, () -> lompat(fRute, C_RUTE, true));
        }
        if (nDosis > 0) {
            chip(nDosis + " dosis kosong", CHIP_KUNING_BG, WARNA_ORANYE, () -> lompat(fDosis, C_DOSIS, true));
        }
        if (nFrek > 0) {
            chip(nFrek + " frekuensi belum dipilih", CHIP_KUNING_BG, WARNA_ORANYE, () -> lompat(fFrek, C_JML, true));
        }
        if (nLewat > 0) {
            chip(nLewat + " kemungkinan dosis terlewat", CHIP_ORANYE_BG, WARNA_ORANYE, () -> lompat(fLewat, C_SISA, false));
        }
        if (nLengkap > 0) {
            boolean semua = nLengkap == nMilik && nPetugas == 0 && nLebih == 0;
            chip(semua ? "Semua lengkap" : nLengkap + " obat lengkap", CHIP_HIJAU_BG, WARNA_HIJAU, null);
        }
        if (nUnitLain > 0) {
            chip(nUnitLain + " obat dari unit lain (hanya dilihat)", CHIP_ABU_BG, new Color(0x5F6B75), null);
        }
        panelCek.setVisible(!daftar.isEmpty());
        panelCek.revalidate();
        panelCek.repaint();
    }

    private void chip(String teks, Color bg, Color fg, Runnable aksi) {
        teksChipTerakhir.add(teks);
        JLabel c = new JLabel(teks);
        c.setOpaque(true);
        c.setBackground(bg);
        c.setForeground(fg);
        c.setFont(new Font("Tahoma", Font.BOLD, 11));
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(fg.brighter(), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        if (aksi != null) {
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            c.setToolTipText("Klik untuk menuju ke isian yang perlu dilengkapi");
            c.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    aksi.run();
                }
            });
        }
        panelCek.add(c);
    }

    /** Pilih sel (r, c), gulir ke sana, dan bila edit = true langsung buka isiannya (combo terbuka). */
    private void lompat(int r, int c, boolean edit) {
        if (r < 0 || r >= tabel.getRowCount() || c < 0 || c >= tabel.getColumnCount()) {
            return;
        }
        tabel.changeSelection(r, c, false, false);
        tabel.scrollRectToVisible(tabel.getCellRect(r, c, true));
        tabel.requestFocusInWindow();
        if (edit && btnSimpan.isEnabled() && tabel.editCellAt(r, c)) {
            Component ed = tabel.getEditorComponent();
            if (ed instanceof JComboBox) {
                ((JComboBox<?>) ed).showPopup();
            } else if (ed != null) {
                ed.requestFocusInWindow();
            }
        }
    }

    /** Daftar isian yang belum lengkap pada baris yang berubah + jam tanpa petugas (peringatan lunak saat simpan). */
    private String daftarKurangLengkap() {
        StringBuilder s = new StringBuilder();
        for (Baris b : daftar) {
            if (!b.berubah) {
                continue;
            }
            List<String> k = new ArrayList<>();
            if (b.ruteKurang) {
                k.add("rute belum dipilih");
            }
            if (b.dosisKurang) {
                k.add("dosis kosong");
            }
            if (b.jml.isEmpty()) {
                k.add("frekuensi belum dipilih");
            }
            if (!k.isEmpty()) {
                s.append("\n - ").append(potong(b.nama, 40)).append(": ").append(String.join(", ", k));
            }
        }
        for (int k = 0; k < jumlahKolomJam && k < 10; k++) {
            if (jamTanpaPetugas(k)) {
                s.append("\n - jam ").append(k < jamShift.size() ? jamShift.get(k) : String.valueOf(k + 1)).append(": belum ada petugas pelaksana");
            }
        }
        return s.toString();
    }

    /** Ikon titik status di depan nama obat. */
    private static final class TitikStatus implements javax.swing.Icon {
        private final Color warna;

        TitikStatus(Color warna) {
            this.warna = warna;
        }

        @Override
        public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x + 1, y + 1, 8, 8);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 10;
        }

        @Override
        public int getIconHeight() {
            return 10;
        }
    }

    private static final javax.swing.Icon IKON_LENGKAP = new TitikStatus(WARNA_HIJAU), IKON_KURANG = new TitikStatus(new Color(0xE0A100)),
            IKON_WAJIB = new TitikStatus(WARNA_MERAH);

    // =====================================================================
    // Jml = frekuensi per hari, Sisa = Jml - pemberian hari itu (kebiasaan perawat di data produksi:
    // Meropenem 3x -> Pagi 3|2, Sore 3|1, Malam 3|0). Hanya membaca resep & pemberian_obat.
    // Frekuensi disimpan di jlh_obat dengan format "3x" / "prn" supaya beda dengan isian lama yang maknanya campur.
    // =====================================================================
    /** Pilihan Jml (kali per hari); "prn" = pro re nata / bila perlu (Sisa tidak dihitung). */
    static final String[] FREKUENSI = {"", "1x", "2x", "3x", "4x", "5x", "6x", "8x", "12x", "24x", "prn"};
    private static final java.util.regex.Pattern POLA_KALI = java.util.regex.Pattern.compile("(\\d{1,2})\\s*[xX×*]\\s*(?:\\d|½)");
    private static final java.util.regex.Pattern POLA_RENTANG = java.util.regex.Pattern.compile("\\d{1,2}\\s*-\\s*\\d{1,2}\\s*[xX×*]");
    private static final java.util.regex.Pattern POLA_PER_JAM = java.util.regex.Pattern.compile(
            "(?:/|tiap|per|setiap)\\s*(\\d{1,2})\\s*jam", java.util.regex.Pattern.CASE_INSENSITIVE);
    private static final java.util.regex.Pattern POLA_KP = java.util.regex.Pattern.compile(
            "k\\s*/\\s*p|\\bp\\.?\\s*r\\.?\\s*n\\b|\\bs\\.\\s*o\\.\\s*s\\b|\\bsos\\b|bila perlu|jika perlu|kalau perlu|\\bextra\\b|\\bekstra\\b|\\bstat\\b", java.util.regex.Pattern.CASE_INSENSITIVE);
    /** Keterangan yang berarti obat TIDAK diberikan (status not-done + alasan, siap dipetakan ke FHIR). */
    private static final String[] ALASAN_TIDAK_DIBERI_URUT = {"Pasien menolak", "Pasien puasa", "Ditunda", "Obat belum tersedia",
        "Pasien tidak di ruangan", "Instruksi dokter: stop"};
    static final Set<String> ALASAN_TIDAK_DIBERI = new HashSet<>(java.util.Arrays.asList(ALASAN_TIDAK_DIBERI_URUT));
    private static final Color WARNA_ORANYE = new Color(0xC76A00);
    private static final Color WARNA_KUNING = new Color(0xFFF3C4);

    /**
     * Frekuensi per hari dari teks aturan pakai / dosis: "3 x 1" -> "3x", "1 gr / 8 jam" -> "3x", "/12 jam" -> "2x",
     * "4-6 x 1 cth" / "k/p" / "p.r.n." / "s.o.s." / "extra" -> "prn". @return null bila tidak terbaca.
     */
    static String frekuensiDari(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        if (POLA_KP.matcher(teks).find() || POLA_RENTANG.matcher(teks).find()) {
            return "prn";
        }
        java.util.regex.Matcher m = POLA_KALI.matcher(teks);
        if (m.find()) {
            int n = Integer.parseInt(m.group(1));
            return n >= 1 && n <= 24 ? n + "x" : null;
        }
        m = POLA_PER_JAM.matcher(teks);
        if (m.find()) {
            int h = Integer.parseInt(m.group(1));
            return h >= 1 && h <= 24 && 24 % h == 0 ? (24 / h) + "x" : null;
        }
        return null;
    }

    /** @return true bila s berformat frekuensi lembar ("3x" atau "prn"). */
    static boolean isFrekuensi(String s) {
        return s != null && (s.matches("\\d{1,2}x") || "prn".equals(s));
    }

    private static Integer kaliPerHari(String jml) {
        return jml != null && jml.matches("\\d{1,2}x") ? Integer.valueOf(jml.substring(0, jml.length() - 1)) : null;
    }

    /** Waktu sebenarnya satu slot: tanggal lembar + jam; lembar Malam jam 00-06 = dini hari tanggal berikutnya. */
    static Date waktuSlot(Date tgl, String sift, String hms) {
        Calendar c = Calendar.getInstance();
        c.setTime(tgl);
        int jj = Integer.parseInt(hms.substring(0, 2));
        c.set(Calendar.HOUR_OF_DAY, jj);
        c.set(Calendar.MINUTE, Integer.parseInt(hms.substring(3, 5)));
        c.set(Calendar.SECOND, hms.length() >= 8 ? Integer.parseInt(hms.substring(6, 8)) : 0);
        c.set(Calendar.MILLISECOND, 0);
        if ("Malam".equals(sift) && jj < 7) {
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        return c.getTime();
    }

    // cache per muat()
    private final Map<String, String> cacheKodeNama = new java.util.HashMap<>();   // nama (huruf kecil) -> kode / ""
    private final Map<String, String> cacheResep = new java.util.HashMap<>();      // kode -> frekuensi / ""
    private final Map<String, String> cacheApotek = new java.util.HashMap<>();     // kode -> info penyerahan apotek / ""
    private Map<String, String> riwayatFrek;      // kunci obat -> frekuensi terakhir (shift/hari sebelumnya)
    private Map<String, int[]> beriSebelum;       // kunci obat -> {kali diberikan di shift sebelumnya hari ini}

    private void kosongkanCacheFrek() {
        cacheKodeNama.clear();
        cacheResep.clear();
        cacheApotek.clear();
        riwayatFrek = null;
        beriSebelum = null;
    }

    /** Kode barang dari nama yang persis sama di master (obat yang diketik bebas di form lama). @return "" bila tidak ada */
    private String kodeDariNama(String nama) {
        String n = nz(nama, "").trim();
        if (n.isEmpty()) {
            return "";
        }
        return cacheKodeNama.computeIfAbsent(n.toLowerCase(Locale.ROOT), x -> {
            try (PreparedStatement ps = koneksi.prepareStatement("select kode_brng from databarang where nama_brng=? limit 1")) {
                ps.setString(1, n);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? nz(rs.getString(1), "") : "";
                }
            } catch (Exception e) {
                System.out.println("Notifikasi LembarJadwalObat.kodeDariNama : " + e);
                return "";
            }
        });
    }

    private static boolean adaKode(String kode) {
        return kode != null && !kode.isEmpty() && !"-".equals(kode);
    }

    /** Kunci obat untuk menjumlah pemberian: kode barang (atau kode dari nama), selain itu nama. */
    private String kunciObat(String kode, String nama) {
        if (adaKode(kode)) {
            return "K:" + kode;
        }
        String k = kodeDariNama(nama);
        return k.isEmpty() ? "N:" + nz(nama, "").trim().toLowerCase(Locale.ROOT) : "K:" + k;
    }

    /** Frekuensi dari aturan pakai resep terakhir (s.d. tanggal lembar) untuk kode ini. @return "" bila tidak ada */
    private String frekResep(String kode) {
        return cacheResep.computeIfAbsent(kode, x -> {
            try (PreparedStatement ps = koneksi.prepareStatement("select rd.aturan_pakai from resep_dokter rd "
                    + "inner join resep_obat ro on ro.no_resep=rd.no_resep where ro.no_rawat=? and rd.kode_brng=? and ro.tgl_peresepan<=? "
                    + "order by ro.tgl_peresepan desc, ro.jam_peresepan desc")) {
                ps.setString(1, noRawat);
                ps.setString(2, kode);
                ps.setString(3, fTgl.format(tglAktif));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String f = frekuensiDari(rs.getString(1));
                        if (f != null) {
                            return f;
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi LembarJadwalObat.frekResep : " + e);
            }
            return "";
        });
    }

    /** Info penyerahan apotek (diterima - retur) s.d. sekarang, hanya untuk tooltip. */
    private String infoApotek(String kode) {
        return cacheApotek.computeIfAbsent(kode, x -> {
            try (PreparedStatement ps = koneksi.prepareStatement("select (select ifnull(sum(jml),0) from detail_pemberian_obat where no_rawat=? and kode_brng=?), "
                    + "(select ifnull(sum(jml),0) from returpasien where no_rawat=? and kode_brng=?), (select kode_sat from databarang where kode_brng=?)")) {
                ps.setString(1, noRawat);
                ps.setString(2, kode);
                ps.setString(3, noRawat);
                ps.setString(4, kode);
                ps.setString(5, kode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && (rs.getDouble(1) > 0 || rs.getDouble(2) > 0)) {
                        double d = rs.getDouble(1) - rs.getDouble(2);
                        return "Info apotek: diterima pasien " + (d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d)) + " " + nz(rs.getString(3), "")
                                + (rs.getDouble(2) > 0 ? " (setelah retur)" : "");
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi LembarJadwalObat.infoApotek : " + e);
            }
            return "";
        });
    }

    /** Muat frekuensi terakhir & pemberian di shift sebelumnya hari ini (baris yang tidak ada di lembar ini). */
    private void muatRiwayatFrek() {
        riwayatFrek = new java.util.HashMap<>();
        beriSebelum = new java.util.HashMap<>();
        if (noRawat.isEmpty()) {
            return;
        }
        Set<String> wsLembar = new HashSet<>();
        for (Baris b : daftar) {
            if (!b.ws.isEmpty()) {
                wsLembar.add(b.ws);
            }
        }
        int iniShift = java.util.Arrays.asList(SHIFT).indexOf(shiftAktif);
        String hariIni = fTgl.format(tglAktif);
        Calendar c = Calendar.getInstance();
        c.setTime(tglAktif);
        c.add(Calendar.DAY_OF_MONTH, -14);
        StringBuilder kol = new StringBuilder("tgl_pemberian,sift,kode_brng,nama_obat,jlh_obat,waktu_simpan");
        for (int k = 1; k <= 10; k++) {
            kol.append(",cek_jam").append(k);
        }
        try (PreparedStatement ps = koneksi.prepareStatement("select " + kol + " from pemberian_obat where no_rawat=? and tgl_pemberian between ? and ? "
                + "order by tgl_pemberian desc, field(sift,'Malam','Sore','Pagi'), waktu_simpan desc")) {
            ps.setString(1, noRawat);
            ps.setString(2, fTgl.format(c.getTime()));
            ps.setString(3, hariIni);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (wsLembar.contains(rs.getString("waktu_simpan"))) {
                        continue;
                    }
                    String tgl = rs.getString("tgl_pemberian");
                    int sf = java.util.Arrays.asList(SHIFT).indexOf(rs.getString("sift"));
                    boolean sebelum = tgl.compareTo(hariIni) < 0 || (tgl.equals(hariIni) && sf < iniShift);
                    if (!sebelum) {
                        continue;   // shift berikutnya tidak memengaruhi lembar ini
                    }
                    String key = kunciObat(rs.getString("kode_brng"), rs.getString("nama_obat"));
                    String jml = rs.getString("jlh_obat");
                    if (isFrekuensi(jml)) {
                        riwayatFrek.putIfAbsent(key, jml);
                    }
                    if (tgl.equals(hariIni)) {
                        int n = 0;
                        for (int k = 1; k <= 10; k++) {
                            if ("ya".equals(rs.getString("cek_jam" + k))) {
                                n++;
                            }
                        }
                        beriSebelum.computeIfAbsent(key, x -> new int[1])[0] += n;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi LembarJadwalObat.muatRiwayatFrek : " + e);
        }
    }

    /** @return true bila shift Malam lembar ini sudah selesai (dosis yang belum diberikan dianggap terlewat). */
    private boolean hariSudahSelesai() {
        return "Malam".equals(shiftAktif) && !jamShift.isEmpty()
                && waktuSlot(tglAktif, shiftAktif, jamShift.get(jamShift.size() - 1) + ":59:59").before(new Date());
    }

    /**
     * Tentukan Jml (frekuensi/hari) & hitung Sisa semua baris. Sumber Jml bertingkat: pilihan perawat / tersimpan,
     * aturan pakai resep, kolom dosis, baris lain obat yang sama, shift/hari sebelumnya; bila tidak ada sel Jml kuning.
     * Sisa = Jml - kali diberikan hari itu (shift sebelumnya + semua baris obat yang sama di shift ini).
     */
    private void hitungSisa() {
        if (riwayatFrek == null) {
            muatRiwayatFrek();
        }
        Map<String, String> frekLembar = new java.util.HashMap<>();
        Map<String, Integer> beriLembar = new java.util.HashMap<>();
        for (Baris b : daftar) {
            if (!isFrekuensi(b.jml) && !b.jml.isEmpty()) {
                b.jmlLama = b.jml;   // isian lama/bebas: tidak dipakai menebak, tetap tersimpan bila frekuensi belum dipilih
                b.jml = "";
                b.jmlOtomatis = false;
            }
            b.kunci = kunciObat(b.kode, b.nama);
            if (!adaKode(b.kode) && b.kunci.startsWith("K:")) {
                b.kode = b.kunci.substring(2);   // kode barang dari nama master -> siap mapping KFA/SATUSEHAT
            }
            if (!b.jml.isEmpty() && !b.jmlOtomatis) {
                frekLembar.putIfAbsent(b.kunci, b.jml);
            }
            beriLembar.merge(b.kunci, b.jumlahJam(), Integer::sum);
        }
        boolean selesai = hariSudahSelesai();
        for (Baris b : daftar) {
            if (b.jml.isEmpty() || b.jmlOtomatis) {
                // pilihan perawat untuk obat yang sama di lembar ini didahulukan (instruksi bisa berubah dari resep)
                String f = frekLembar.get(b.kunci), sumber = "baris lain obat ini";
                if (f == null && adaKode(b.kode)) {
                    f = frekResep(b.kode);
                    sumber = "aturan pakai resep";
                }
                if (f == null || f.isEmpty()) {
                    f = frekuensiDari(b.dosis);
                    sumber = "kolom dosis";
                }
                if (f == null) {
                    f = riwayatFrek.get(b.kunci);
                    sumber = "shift/hari sebelumnya";
                }
                b.jml = f == null ? "" : f;
                b.jmlOtomatis = f != null;
                b.sumberJml = f == null ? "" : sumber;
                if (f != null) {
                    frekLembar.putIfAbsent(b.kunci, f);
                }
            }
            int[] sbl = beriSebelum.get(b.kunci);
            int sebelum = sbl == null ? 0 : sbl[0], ini = beriLembar.getOrDefault(b.kunci, 0), total = sebelum + ini;
            String diberi = "Diberikan hari ini " + total + " kali (shift sebelumnya " + sebelum + ", shift ini " + ini + ")";
            String apotek = adaKode(b.kode) ? infoApotek(b.kode) : "";
            String ekor = (apotek.isEmpty() ? "" : "   |   " + apotek) + (b.jmlLama.isEmpty() ? "" : "   |   Isian lama Jml: " + b.jmlLama);
            b.terlewat = false;
            Integer n = kaliPerHari(b.jml);
            if ("prn".equals(b.jml)) {
                b.sisaOtomatis = true;
                b.sisa = "-";
                b.rincianStok = "PRN (pro re nata / bila perlu): Sisa tidak dihitung, catat indikasi di keterangan jam.   |   " + diberi + ekor;
            } else if (n != null) {
                int sisa = n - total;
                b.sisaOtomatis = true;
                b.sisa = String.valueOf(sisa);
                b.terlewat = selesai && sisa > 0;
                b.rincianStok = "Frekuensi " + b.jml + "/hari (" + (b.jmlOtomatis ? "otomatis dari " + b.sumberJml : nz(b.sumberJml, "dipilih perawat")) + ")   |   "
                        + diberi + "   |   Sisa " + sisa
                        + (sisa < 0 ? "  (MELEBIHI frekuensi)" : b.terlewat ? "  (hari sudah selesai: kemungkinan dosis terlewat)" : "") + ekor;
            } else {
                b.sisaOtomatis = false;
                b.sisa = "";
                b.rincianStok = "Pilih frekuensi (kali per hari) di kolom Jml: tidak ada di aturan pakai resep maupun kolom dosis.   |   " + diberi + ekor;
            }
        }
        tabel.repaint();
    }

    // =====================================================================
    // Model & renderer tabel
    // =====================================================================
    private final class LembarModel extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return daftar.size() + 1;
        }

        @Override
        public int getColumnCount() {
            return C_JAM0 + jumlahKolomJam + 1;
        }

        @Override
        public String getColumnName(int c) {
            switch (c) {
                case C_OBAT:
                    return "Nama Obat/BHP";
                case C_DOSIS:
                    return "Dosis";
                case C_RUTE:
                    return "Rute";
                case C_JENIS:
                    return "Jenis";
                case C_JML:
                    return "Jml/hr";
                case C_SISA:
                    return "Sisa";
                case C_HA:
                    return "HA";
                default:
                    if (c == kolomDobel()) {
                        return "Dobel Cek";
                    }
                    int k = c - C_JAM0;
                    return k < jamShift.size() ? jamShift.get(k) : "Slot " + (k + 1);
            }
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == C_HA ? Boolean.class : Object.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            if (barisPelaksana(r) || r < 0 || r > daftar.size() || c > C_HA || !btnSimpan.isEnabled()) {
                return false;
            }
            if (dariUnitLain(daftar.get(r))) {
                return false;   // [juli] obat unit lain hanya dibaca
            }
            return c != C_SISA;   // Sisa selalu dihitung (Jml dipilih dari daftar frekuensi)
        }

        @Override
        public Object getValueAt(int r, int c) {
            if (barisPelaksana(r)) {
                if (c == C_OBAT) {
                    return "Petugas Pelaksana " + shiftAktif + " (klik jam)";
                }
                if (c >= C_JAM0 && c < kolomDobel()) {
                    String n = nmPelaksana[c - C_JAM0];
                    if (n == null || n.isEmpty()) {
                        // [juli] jam yang hanya diberi obat unit lain: tampilkan petugas unit itu (hanya dibaca)
                        String lain = pelaksanaLainDiJam(c - C_JAM0);
                        return lain.isEmpty() ? "+" : namaPendek(lain.substring(0, lain.indexOf(" (")));
                    }
                    return namaPendek(n);
                }
                return c == C_HA ? null : "";
            }
            if (r < 0 || r > daftar.size()) {
                return c == C_HA ? Boolean.FALSE : "";   // pengaman: tampilan berfilter belum diberi tahu perubahan daftar
            }
            Baris b = daftar.get(r);
            switch (c) {
                case C_OBAT:
                    return b.nama;
                case C_DOSIS:
                    return b.dosis;
                case C_RUTE:
                    return b.rute;
                case C_JENIS:
                    return b.jenis;
                case C_JML:
                    return b.jml;
                case C_SISA:
                    return b.sisa;
                case C_HA:
                    return b.ha;
                default:
                    if (c == kolomDobel()) {
                        if (!b.adaDobel()) {
                            return b.ha ? "! belum dobel cek" : "-";
                        }
                        return ("-".equals(b.nip1) ? "?" : namaPendek(b.nm1)) + " + " + ("-".equals(b.nip2) ? "?" : namaPendek(b.nm2));
                    }
                    int k = c - C_JAM0;
                    if (b.jam[k] == null) {
                        return ALASAN_TIDAK_DIBERI.contains(b.ket[k]) ? "× " + b.ket[k] : "";
                    }
                    return b.jam[k].substring(0, 5) + (b.ket[k].isEmpty() ? "" : " *");
            }
        }

        @Override
        public void setValueAt(Object v, int r, int c) {
            if (barisPelaksana(r)) {
                return;
            }
            Baris b = daftar.get(r);
            String s = v == null ? "" : v.toString();
            switch (c) {
                case C_OBAT:
                    if (!s.trim().equals(b.nama)) {
                        b.nama = potong(s, 255);
                        b.ha = b.ha || isHighAlert(b.nama);
                    }
                    break;
                case C_DOSIS:
                    b.dosis = s;
                    break;
                case C_RUTE:
                    b.rute = potong(s, 180);
                    break;
                case C_JENIS:
                    b.jenis = s.isEmpty() ? "-" : s;
                    break;
                case C_JML:
                    if (s.equals(b.jml) && !b.jmlOtomatis) {
                        return;
                    }
                    b.jml = isFrekuensi(s) ? s : "";
                    b.jmlOtomatis = false;
                    b.sumberJml = b.jml.isEmpty() ? "" : "dipilih perawat";
                    // obat yang sama di baris lain yang frekuensinya otomatis ikut pilihan ini
                    for (Baris lain : daftar) {
                        if (lain != b && lain.jmlOtomatis && lain.kunci.equals(b.kunci)) {
                            lain.jml = "";
                        }
                    }
                    break;
                case C_HA:
                    if (!Boolean.TRUE.equals(v) && b.adaDobel()) {
                        if (JOptionPane.showConfirmDialog(LembarJadwalObat.this, "Lepas tanda high alert " + b.nama + "?\n"
                                + "Petugas dobel cek (" + b.nm1 + " / " + b.nm2 + ") akan dikosongkan.", "Lepas High Alert",
                                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
                            return;
                        }
                        b.nip1 = "-";
                        b.nm1 = "-";
                        b.nip2 = "-";
                        b.nm2 = "-";
                        b.verif1 = "";
                        b.verif2 = "";
                    }
                    b.ha = Boolean.TRUE.equals(v);
                    break;
                default:
                    return;
            }
            b.berubah = true;
            fireTableRowsUpdated(r, r);
            perbaruiInfo();
        }
    }

    private final class TabelLembar extends JTable {

        private final DefaultTableCellRenderer polos = new RendererLembar();

        TabelLembar(AbstractTableModel m) {
            super(m);
        }

        @Override
        public TableCellRenderer getCellRenderer(int row, int column) {
            if (barisPelaksana(convertRowIndexToModel(row)) && convertColumnIndexToModel(column) == C_HA) {
                return polos;
            }
            return super.getCellRenderer(row, column);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            // isi selebar jendela bila muat; bila tidak, gulir mendatar
            return getParent() != null && getPreferredSize().width < getParent().getWidth();
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int r = rowAtPoint(e.getPoint()), c = columnAtPoint(e.getPoint());
            r = r < 0 ? r : convertRowIndexToModel(r);
            c = c < 0 ? c : convertColumnIndexToModel(c);
            if (r >= 0 && barisPelaksana(r) && c >= C_JAM0 && c < kolomDobel()) {
                String n = nmPelaksana[c - C_JAM0];
                int kp = c - C_JAM0;
                String lain = pelaksanaLainDiJam(kp);
                String tambahan = lain.isEmpty() ? "" : "   |   unit lain: " + lain + " (hanya dilihat)";
                if (pelaksanaTanpaObat(kp)) {
                    return n + " - tidak ada obat dari unit ini yang diberikan jam ini; petugas dikosongkan saat disimpan" + tambahan;
                }
                if (!adaObatDiJam(kp)) {
                    return lain.isEmpty() ? "Belum ada obat yang diberikan jam ini (petugas pelaksana = yang memberikan obat)"
                            : "Diberikan oleh " + lain + " - hanya dilihat dari lembar ini";
                }
                return (n == null || n.isEmpty() ? "Klik untuk mengisi petugas pelaksana (otomatis terisi saat Anda memberi jam)" : n) + tambahan;
            }
            if (r < 0 || c < 0 || barisPelaksana(r) || r >= daftar.size()) {
                return null;
            }
            Baris b = daftar.get(r);
            if (dariUnitLain(b)) {
                String jamInfo = "";
                if (c >= C_JAM0 && c < kolomDobel() && b.jam[c - C_JAM0] != null) {
                    String p = petugasBaris(b, c - C_JAM0);
                    jamInfo = "   |   " + b.jam[c - C_JAM0].substring(0, 5) + (b.ket[c - C_JAM0].isEmpty() ? "" : " - " + b.ket[c - C_JAM0])
                            + (p.isEmpty() ? "" : ", oleh " + p);
                }
                return b.nama + "   |   dicatat unit " + labelUnit(b.unit) + " - hanya dilihat" + jamInfo;
            }
            if (c == C_HA) {
                return "HA = obat high alert, wajib dobel cek (sama dengan centang \"Double Check Obat\" di form lama). Dobel cek hanya bisa diisi bila HA dicentang.";
            }
            if (c >= C_JAM0 && c < kolomDobel()) {
                int k = c - C_JAM0;
                if (b.jam[k] == null && ALASAN_TIDAK_DIBERI.contains(b.ket[k])) {
                    return "TIDAK diberikan: " + b.ket[k] + "   (klik untuk mengubah)";
                }
                return b.jam[k] == null ? "Klik untuk memberi jam (klik kanan: pilih menit & keterangan)"
                        : b.jam[k].substring(0, 5) + (b.ket[k].isEmpty() ? "" : " - " + b.ket[k]) + "   (klik untuk mengubah)";
            }
            if (c == C_OBAT) {
                List<String> k = new ArrayList<>();
                if (b.ha && b.jumlahJam() > 0 && !b.dobelLengkap()) {
                    k.add("high alert belum dobel cek");
                }
                if (b.ruteKurang) {
                    k.add("rute belum dipilih");
                }
                if (b.dosisKurang) {
                    k.add("dosis kosong");
                }
                if (b.jml.isEmpty()) {
                    k.add("frekuensi belum dipilih");
                }
                return b.nama + (b.ws.isEmpty() ? " (belum tersimpan)" : "") + "   |   "
                        + (k.isEmpty() ? "Lengkap" : "Perlu dilengkapi: " + String.join(", ", k))
                        + ("-".equals(b.kode) || b.kode.isEmpty() ? "   |   Tanpa kode barang (belum bisa dipetakan ke KFA/SATUSEHAT)" : "");
            }
            if (c == C_RUTE && b.ruteKurang) {
                return "Pilih rute baku (Oral, IV, IM, SC, Inhalasi, ...)" + (b.rute.trim().isEmpty() ? "" : "   |   tertulis: " + b.rute.trim());
            }
            if (c == C_RUTE && !b.ruteAsal.isEmpty()) {
                return b.rute + "   (dirapikan dari tulisan lama: " + b.ruteAsal + ")";
            }
            if (c == C_DOSIS && b.dosisKurang) {
                return "Isi dosis sekali pemberian, mis. 500 mg / 1 tab / 1 g";
            }
            if (c == C_JML || c == C_SISA) {
                return b.rincianStok.isEmpty() ? null : b.rincianStok;
            }
            if (c == kolomDobel()) {
                return "Petugas 1: " + b.nm1 + "   |   Petugas 2: " + b.nm2 + "   (klik untuk mengubah)";
            }
            return null;
        }
    }

    private final class RendererLembar extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int r, int c) {
            // DefaultTableCellRenderer.setBackground() mengingat warna untuk sel berikutnya;
            // dikosongkan dulu supaya baris belang & warna seleksi dari tema (FlatLaf) tetap dipakai.
            setBackground(null);
            setForeground(null);
            setIcon(null);   // ikon status hanya untuk kolom nama obat (renderer dipakai ulang antar sel)
            super.getTableCellRendererComponent(t, v, sel, fokus, r, c);
            r = t.convertRowIndexToModel(r);      // tabel kaki/beku memakai filter baris & kolom sendiri
            c = t.convertColumnIndexToModel(c);
            boolean jamCol = c >= C_JAM0 && c < kolomDobel();
            setHorizontalAlignment(jamCol ? SwingConstants.CENTER : SwingConstants.LEFT);
            setFont(t.getFont());
            if (barisPelaksana(r)) {
                // nama di sel jam: huruf tegak 10 pt supaya nama 9 huruf muat di kolom 54 px
                setFont(jamCol ? t.getFont().deriveFont(Font.PLAIN, 10f) : t.getFont().deriveFont(Font.ITALIC));
                if (!sel) {
                    setBackground(WARNA_PELAKSANA);
                    setForeground("+".equals(v) ? WARNA_SAMAR : TemaKhanza.AKSEN);
                }
                boolean milikLain = jamCol && nz(nmPelaksana[c - C_JAM0], "").isEmpty() && !"+".equals(v);
                if (jamCol && pelaksanaTanpaObat(c - C_JAM0)) {
                    setForeground(WARNA_SAMAR);   // petugas tanpa pemberian obat: akan dikosongkan saat disimpan
                    setFont(t.getFont().deriveFont(Font.ITALIC, 10f));
                } else if (milikLain) {
                    // [juli] petugas unit lain (mis. IGD): abu-abu miring, tidak bisa diubah dari lembar ini
                    setForeground(new Color(0x6B7780));
                    setFont(t.getFont().deriveFont(Font.ITALIC, 10f));
                    if (jamTanpaPetugas(c - C_JAM0)) {
                        setForeground(WARNA_ORANYE);   // unit ini juga memberi obat di jam itu tapi belum ada petugasnya
                        setText("isi");
                    }
                } else if (jamCol && "+".equals(v) && jamTanpaPetugas(c - C_JAM0)) {
                    setForeground(WARNA_ORANYE);  // ada obat diberikan tapi petugas belum diisi
                    setText("isi");
                } else if (jamCol && "+".equals(v)) {
                    setText("");
                }
                if (jamCol) {
                    // kotak jam petugas berlatar putih + garis tegas supaya tiap kotak jelas terlihat
                    if (!sel) {
                        setBackground(Color.WHITE);
                    }
                    setBorder(BorderFactory.createLineBorder(WARNA_GARIS_PELAKSANA));
                }
                return this;
            }
            Baris b = r < daftar.size() ? daftar.get(r) : null;
            if (b == null) {
                return this;
            }
            if (dariUnitLain(b)) {
                // [juli] obat dicatat unit lain (mis. IGD): latar abu, label unit, hanya dibaca
                if (!sel) {
                    setBackground(WARNA_UNIT_LAIN);
                }
                setForeground(new Color(0x5F6B75));
                if (c == C_OBAT) {
                    setText("[" + labelUnit(b.unit) + "] " + b.nama);
                    setFont(t.getFont().deriveFont(Font.ITALIC));
                } else if (jamCol && b.jam[c - C_JAM0] == null && v != null && !v.toString().isEmpty()) {
                    setFont(t.getFont().deriveFont(Font.BOLD, 10f));
                    setForeground(WARNA_ORANYE);
                } else if (jamCol && v != null && !v.toString().isEmpty()) {
                    setFont(t.getFont().deriveFont(Font.BOLD));
                    if (!sel) {
                        setBackground(new Color(0xDDE5EC));
                    }
                } else if (c == C_JML || c == C_SISA) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                }
                return this;
            }
            if (jamCol && b.jam[c - C_JAM0] == null && v != null && !v.toString().isEmpty()) {
                // obat tidak diberikan + alasan
                setFont(t.getFont().deriveFont(Font.BOLD, 10f));
                setForeground(WARNA_ORANYE);
            } else if (jamCol && v != null && !v.toString().isEmpty()) {
                setFont(t.getFont().deriveFont(Font.BOLD));
                setBackground(sel ? WARNA_JAM_PILIH : WARNA_JAM);
                setForeground(WARNA_JAM_TEKS);
            } else if (c == kolomDobel()) {
                if (b.ha && b.jumlahJam() > 0 && !b.dobelLengkap()) {
                    setForeground(WARNA_MERAH);
                    setFont(t.getFont().deriveFont(Font.BOLD));
                } else if (b.dobelLengkap()) {
                    setForeground(WARNA_HIJAU);
                }
            } else if (c == C_JML) {
                setHorizontalAlignment(SwingConstants.CENTER);
                if (b.jml.isEmpty()) {
                    setText("pilih");
                    setForeground(WARNA_ORANYE);
                    if (!sel) {
                        setBackground(WARNA_KUNING);
                    }
                } else {
                    setForeground(WARNA_JAM_TEKS);
                    if (b.jmlOtomatis) {
                        setFont(t.getFont().deriveFont(Font.ITALIC));
                    }
                }
            } else if (c == C_SISA) {
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(t.getFont().deriveFont(Font.BOLD));
                boolean minus = b.sisa.startsWith("-") && !"-".equals(b.sisa);
                setForeground(minus ? WARNA_MERAH : b.terlewat ? WARNA_ORANYE : WARNA_JAM_TEKS);
            } else if ((c == C_RUTE && b.ruteKurang) || (c == C_DOSIS && b.dosisKurang)) {
                setText(c == C_DOSIS ? "isi dosis" : b.rute.trim().isEmpty() ? "pilih rute" : b.rute.trim() + " ?");
                setForeground(WARNA_ORANYE);
                setFont(t.getFont().deriveFont(Font.ITALIC));
                if (!sel) {
                    setBackground(WARNA_KUNING);
                }
            } else if (c == C_OBAT) {
                int lv = levelStatus(b);
                setIcon(lv == 2 ? IKON_WAJIB : lv == 1 ? IKON_KURANG : IKON_LENGKAP);
                setIconTextGap(5);
                if (b.berubah) {
                    setFont(t.getFont().deriveFont(Font.BOLD));
                }
                if (b.ha) {
                    setForeground(WARNA_MERAH);
                }
            }
            return this;
        }
    }
}
