package rekammedis;

import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/**
 * Catatan Persalinan (Lembar 2) versi Java yang memakai TABEL WEB:
 * partograf_catatan_persalinan (satu baris per no_rawat) + partograf_observasi_kala4.
 * Format nilai sama dengan lembar2.php: centang ganda dipisah ", ", daftar tindakan a/b/c dipisah "|".
 */
public final class PanelCatatanPersalinanWeb extends JPanel {

    private final Connection koneksi = koneksiDB.condb();
    private final SimpleDateFormat fTgl = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat fJam = new SimpleDateFormat("HH:mm:ss");

    private String noRawat = "", nip = "";
    private boolean boleh = true, pemilikOk = true;
    private Map<String, String> ada;   // catatan yang tersimpan (null bila belum ada)

    // registri komponen -> kolom
    private final Map<String, javax.swing.text.JTextComponent> tf = new LinkedHashMap<>();
    private final Map<String, Pilihan> cb = new LinkedHashMap<>();
    // [juli 28 Nov 2026] kelengkapan per sub-tab: kunci pertanyaan utama tiap tab (isian lanjutan tidak dihitung)
    private final Map<Component, String> kunciKomp = new java.util.HashMap<>();
    private final List<List<String>> kunciTab = new ArrayList<>();
    private final List<String> namaTab = new ArrayList<>();
    private boolean memuat = false, berubah = false;
    private final JLabel lblSaranGaris = new JLabel(" ");
    private final JButton btnPakaiGaris = PanelParameterWeb.tombol("Pakai jawaban ini", "");
    private String saranGaris = null;
    private final Map<String, JCheckBox[]> ck = new LinkedHashMap<>();
    // nilai centang di luar daftar (data web lama / ketikan lain) ditampilkan sebagai centang tambahan agar tidak hilang saat disimpan
    private final Map<String, JPanel> ckPanel = new LinkedHashMap<>();
    private final Map<String, JCheckBox[]> ckBawaan = new LinkedHashMap<>();
    private final Map<String, JTextField[]> ls = new LinkedHashMap<>();

    private final widget.Tanggal spTanggal = new widget.Tanggal();
    private final JTextField tfNamaIbu = new widget.TextBox(22), tfUmur = new widget.TextBox(4), tfBidan = new widget.TextBox(22), tfReg = new widget.TextBox(16);
    private final JLabel lblStatus = new JLabel(" ");
    private final JButton btnSimpan = PanelParameterWeb.tombol("Simpan Data", "/picture/save-16x16.png"),
            btnHapus = PanelParameterWeb.tombol("Hapus Data", "/picture/stop_f2.png"),
            btnMuat = PanelParameterWeb.tombol("Muat Ulang", "/picture/accept.png");

    // kala IV
    private final DefaultTableModel mdK4 = new DefaultTableModel(new String[]{"Jam ke-", "Waktu", "TD", "Nadi", "Suhu", "TFU",
        "Kontraksi", "Kandung Kemih", "Perdarahan"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbK4 = buatTabel(mdK4);
    private final List<Map<String, String>> barisK4 = new ArrayList<>();
    private final JTextField k4Waktu = new widget.TextBox(5), k4Td = new widget.TextBox(7), k4Nadi = new widget.TextBox(4), k4Suhu = new widget.TextBox(4),
            k4Tfu = new widget.TextBox(10), k4Kontraksi = new widget.TextBox(9), k4Kandung = new widget.TextBox(9), k4Darah = new widget.TextBox(9);

    private final JTabbedPane sub = new widget.TabPane();

    private static JTable buatTabel(DefaultTableModel m) {
        widget.Table t = new widget.Table();
        t.setModel(m);
        return t;
    }

    private static final String[] YT = {"", "Ya", "Tidak"};

    // baris isian bersyarat (label + isian), disembunyikan bila jawaban induknya tidak sesuai
    private JPanel rIndikasiEpi, rTindGawat, rTindDistosia, rWaktuOks, rAlasanOks, rAlasanOksUlang, rAlasanPenegang, rAlasanMasase,
            rTindPlasenta, rTindPlasenta30, rLokasi, rTindAtonia, rBayiNormal, rBayiAsfiksia, rAsfiksiaLain, rWaktuAsi, rAlasanAsi;

    private static void tampil(JPanel baris, boolean v) {
        if (baris == null) return;
        baris.setVisible(v);
        Object l = baris.getClientProperty("label");
        if (l instanceof Component) ((Component) l).setVisible(v);
    }

    private String pil(String kolom) {
        Pilihan c = cb.get(kolom);
        return c == null ? "" : c.nilai();
    }

    /**
     * Pilihan singkat berupa tombol bersambung (pengganti combo box): klik = pilih, klik lagi = kosongkan.
     * Nilai tersimpan tetap sama dengan web; nilai lama di luar daftar tetap ditampilkan sebagai tombol tambahan.
     */
    private final class Pilihan extends JPanel {
        private final javax.swing.ButtonGroup grup = new javax.swing.ButtonGroup();
        private final Map<String, javax.swing.JToggleButton> tombol = new LinkedHashMap<>();
        private javax.swing.JToggleButton sebelum;

        Pilihan(String[] opsi, String[] teks) {
            super(new FlowLayout(FlowLayout.LEFT, 4, 0));
            setOpaque(false);
            for (int i = 0; i < opsi.length; i++) {
                if (opsi[i].isEmpty()) continue;
                tambah(opsi[i], teks == null ? opsi[i] : teks[i]);
            }
        }

        private javax.swing.JToggleButton tambah(String nilai, String teks) {
            javax.swing.JToggleButton b = new javax.swing.JToggleButton(teks);
            b.putClientProperty("nilai", nilai);
            b.setMargin(new Insets(2, 10, 2, 10));
            b.putClientProperty("FlatLaf.style", "arc: 8; borderWidth: 1; borderColor: #9BCDDA; background: #E9F4F7; hoverBackground: #DCF9F4; "
                    + "selectedBackground: #2E6FA0; selectedForeground: #FFFFFF; font: bold");
            b.setPreferredSize(new Dimension(Math.max(44, b.getPreferredSize().width), 25));
            b.setToolTipText("Klik lagi untuk mengosongkan pilihan");
            b.addActionListener(e -> {
                if (sebelum == b) {
                    grup.clearSelection();
                    sebelum = null;
                } else {
                    sebelum = b;
                }
                terapkanAturan();
                tandaiBerubah();
            });
            grup.add(b);
            tombol.put(nilai, b);
            add(b);
            revalidate();
            return b;
        }

        String nilai() {
            for (Map.Entry<String, javax.swing.JToggleButton> e : tombol.entrySet()) if (e.getValue().isSelected()) return e.getKey();
            return "";
        }

        void setNilai(String v) {
            grup.clearSelection();
            sebelum = null;
            if (v != null && !v.isEmpty()) {
                javax.swing.JToggleButton b = tombol.get(v);
                if (b == null) b = tambah(v, v + " (nilai lama)");
                b.setSelected(true);
                sebelum = b;
            }
            terapkanAturan();
        }

        @Override public void setEnabled(boolean en) {
            super.setEnabled(en);
            for (javax.swing.JToggleButton b : tombol.values()) b.setEnabled(en);
        }
    }

    // ================= kelengkapan & tanda perubahan =================
    private String tglMuat = "";

    private void tandaiBerubah() {
        if (memuat || noRawat.isEmpty()) return;   // belum ada pasien dimuat: tidak ada yang bisa disimpan
        if (!berubah) {
            berubah = true;
            terapkanStatus();
        }
        perbaruiKelengkapan();
    }

    /** true bila ada isian yang diubah sejak terakhir dimuat / disimpan. */
    public boolean adaPerubahan() { return berubah; }

    private boolean terisi(String k) {
        if (tf.containsKey(k)) return !tf.get(k).getText().trim().isEmpty();
        if (cb.containsKey(k)) return !cb.get(k).nilai().isEmpty();
        if (ck.containsKey(k)) { for (JCheckBox c : ck.get(k)) if (c.isSelected()) return true; return false; }
        if (ls.containsKey(k)) { for (JTextField t : ls.get(k)) if (!t.getText().trim().isEmpty()) return true; return false; }
        return false;
    }

    /** Isian yang boleh kosong pada persalinan tanpa masalah: masalah/penatalaksanaan/hasil, cacat, hipotermi, data rujukan bila tidak dirujuk. */
    private boolean opsional(String k) {
        if (k.startsWith("masalah_") || k.startsWith("penatalaksanaan_") || k.startsWith("hasil_") || k.startsWith("hasilnya_")
                || k.equals("cacat_bawaan") || k.equals("hipotermi_tindakan")) return true;
        if (k.equals("alasan_merujuk") || k.equals("tempat_merujuk") || k.equals("pendamping_saat_merujuk"))
            return pil("catatan_rujukan_kala").equals("Tidak Dirujuk");
        return false;
    }

    /** Judul sub-tab diberi hitungan isian utama yang sudah terisi, hijau bila lengkap. */
    private void perbaruiKelengkapan() {
        for (int i = 0; i < namaTab.size() && i < sub.getTabCount(); i++) {
            List<String> l = kunciTab.get(i);
            int total = 0, isi = 0;
            for (String k : l) {
                boolean ya = terisi(k);
                if (!ya && opsional(k)) continue;   // isian opsional hanya dihitung bila diisi
                total++;
                if (ya) isi++;
            }
            if (i == namaTab.size() - 1) {   // Kala IV: tiap baris pemantauan (maks 6) ikut dihitung
                total += 6;
                isi += Math.min(6, barisK4.size());
            }
            sub.setTitleAt(i, namaTab.get(i) + "  (" + isi + "/" + total + ")");
            sub.setForegroundAt(i, isi >= total ? PanelObservasiCepat.C_BAIK : null);
        }
    }

    /** Saran dari grafik Lembar 1 untuk pertanyaan 9 (null = belum ada data pembukaan). */
    public void setSaranGarisWaspada(Boolean melewati) {
        saranGaris = melewati == null ? null : (melewati ? "Ya" : "Tidak");
        perbaruiSaranGaris();
    }

    private void perbaruiSaranGaris() {
        if (saranGaris == null) {
            lblSaranGaris.setText("Belum ada data pembukaan di Lembar 1");
            lblSaranGaris.setForeground(PanelObservasiCepat.C_REDUP);
            btnPakaiGaris.setVisible(false);
            return;
        }
        String kini = pil("garis_waspada");
        boolean beda = !kini.isEmpty() && !kini.equals(saranGaris);
        lblSaranGaris.setText("Menurut grafik Lembar 1: " + saranGaris + (beda ? " (berbeda dengan isian)" : ""));
        lblSaranGaris.setForeground(beda ? PanelObservasiCepat.C_WASPADA : PanelObservasiCepat.C_REDUP);
        btnPakaiGaris.setVisible(!kini.equals(saranGaris) && btnSimpan.isEnabled());
    }

    /** Aturan tampil sama dengan setupConditionalFields() + onchange di lembar2.php. */
    private void terapkanAturan() {
        tampil(rIndikasiEpi, pil("episiotomi").equals("Ya"));
        tampil(rTindGawat, pil("gawat_janin").equals("Ya"));
        tampil(rTindDistosia, pil("distosia_bahu").equals("Ya"));
        tampil(rWaktuOks, pil("oksitosin_100").equals("Ya"));
        tampil(rAlasanOks, pil("oksitosin_100").equals("Tidak"));
        tampil(rAlasanOksUlang, pil("oksitosin_lain").equals("Ya"));
        tampil(rAlasanPenegang, pil("penegang_tali").equals("Tidak"));
        tampil(rAlasanMasase, pil("masase_fundus").equals("Tidak"));
        tampil(rTindPlasenta, pil("plasenta_lengkap").equals("Tidak"));
        tampil(rTindPlasenta30, pil("plasenta_tidak_lahir_30").equals("Ya"));
        tampil(rLokasi, pil("laserasi").equals("Ya"));
        tampil(rTindAtonia, pil("atonia_uteri").equals("Ya"));
        String bl = pil("bayi_lahir");
        tampil(rBayiNormal, bl.equals("Normal"));
        tampil(rBayiAsfiksia, bl.equals("Asfiksia"));
        tampil(rAsfiksiaLain, bl.equals("Asfiksia"));
        tampil(rWaktuAsi, pil("pemberian_asi").equals("Ya"));
        tampil(rAlasanAsi, pil("pemberian_asi").equals("Tidak"));
        perbaruiSaranGaris();
    }
    private static final int LBL = 260;   // lebar kolom label (semua baris sejajar)

    public PanelCatatanPersalinanWeb() {
        setLayout(new BorderLayout());
        bangun();
        add(sub, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        bawah.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, widget.TemaKhanza.GARIS_BIRU));
        btnHapus.setForeground(new Color(170, 30, 30));
        btnSimpan.setText("Simpan Data (Ctrl+S)");
        btnSimpan.setFont(btnSimpan.getFont().deriveFont(Font.BOLD));
        lblStatus.setFont(new Font("Tahoma", Font.BOLD, 11));
        bawah.add(btnSimpan);
        bawah.add(btnHapus);
        // Muat Ulang Lembar 2 cukup lewat tombol Muat Ulang form (memuat ulang semua tab), supaya tidak ada dua tombol sama
        bawah.add(Box.createHorizontalStrut(8));
        bawah.add(lblStatus);
        add(bawah, BorderLayout.SOUTH);
        btnSimpan.addActionListener(e -> simpan());
        btnHapus.addActionListener(e -> hapus());
        btnMuat.addActionListener(e -> {
            if (berubah && JOptionPane.showConfirmDialog(this, "Ada perubahan yang belum disimpan. Buang perubahan dan muat ulang?",
                    "Muat Ulang", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            muat(noRawat, nip, boleh);
        });
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(javax.swing.KeyStroke.getKeyStroke("control S"), "simpanCatatan");
        getActionMap().put("simpanCatatan", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { if (btnSimpan.isEnabled()) simpan(); }
        });
        btnPakaiGaris.setToolTipText("Isi pertanyaan 9 sesuai grafik partograf Lembar 1");
        btnPakaiGaris.addActionListener(e -> { if (saranGaris != null) { cb.get("garis_waspada").setNilai(saranGaris); tandaiBerubah(); } });
        // tanda perubahan untuk semua isian teks & centang
        javax.swing.event.DocumentListener dl = new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { tandaiBerubah(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { tandaiBerubah(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { }
        };
        for (javax.swing.text.JTextComponent t : tf.values()) t.getDocument().addDocumentListener(dl);
        for (JTextField[] a : ls.values()) for (JTextField t : a) t.getDocument().addDocumentListener(dl);
        for (JCheckBox[] a : ck.values()) for (JCheckBox c : a) c.addActionListener(e -> tandaiBerubah());
        spTanggal.addItemListener(e -> {   // widget.Tanggal juga memicu event saat ditata ulang: hanya bila tanggal benar-benar berubah
            if (!fTgl.format(spTanggal.getDate()).equals(tglMuat)) tandaiBerubah();
        });
        perbaruiKelengkapan();
        terapkanStatus();
        tbK4.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) ambilBarisK4(); });
        spTanggal.setDisplayFormat("dd-MM-yyyy");
        spTanggal.setPreferredSize(new Dimension(120, 23));
    }

    // ================= pembangun UI =================
    /** Satu halaman form: kolom label berlebar tetap + kolom isian, supaya semua baris sejajar rapi. */
    private final class Form {
        final JPanel p = new JPanel(new GridBagLayout());
        int y = 0;

        Form() { p.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16)); }

        void judul(String t) {
            JLabel l = new JLabel(t);
            l.setFont(new Font("Tahoma", Font.BOLD, 13));
            l.setForeground(widget.TemaKhanza.AKSEN);
            l.setOpaque(true);
            l.setBackground(widget.TemaKhanza.BIRU_MUDA);
            l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, widget.TemaKhanza.AKSEN),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
            GridBagConstraints c = new GridBagConstraints();
            int baris = y++;
            c.gridx = 0; c.gridy = baris; c.gridwidth = 2; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(baris == 0 ? 0 : 16, 0, 6, 0);
            p.add(l, c);
        }

        void info(String html) {
            JLabel l = new JLabel("<html><body style='width:760px'>" + html + "</body></html>");
            l.setOpaque(true);
            l.setBackground(widget.TemaKhanza.BIRU_MUDA);
            l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(widget.TemaKhanza.GARIS_BIRU),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = y++; c.gridwidth = 2; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(0, 0, 8, 0);
            p.add(l, c);
        }

        /** Pertanyaan utama. */
        JPanel baris(String label, Component... kom) { return tambah(label, 0, kom); }

        /** Isian lanjutan di bawah pertanyaan (menjorok). */
        JPanel anak(String label, Component... kom) {
            // isian lanjutan (muncul bersyarat) tidak dihitung dalam kelengkapan tab
            for (Component k : kom) {
                String kunci = kunciKomp.get(k);
                if (kunci != null && !kunciTab.isEmpty()) kunciTab.get(kunciTab.size() - 1).remove(kunci);
            }
            return tambah(label, 26, kom);
        }

        private JPanel tambah(String label, int indent, Component... kom) {
            JLabel l = new JLabel(label);
            l.setBorder(BorderFactory.createEmptyBorder(0, indent, 0, 0));
            if (indent > 0) l.setForeground(new Color(95, 95, 95));
            l.setPreferredSize(new Dimension(LBL, 23));
            int baris = y++;
            GridBagConstraints c0 = new GridBagConstraints();
            c0.gridx = 0; c0.gridy = baris; c0.anchor = GridBagConstraints.NORTHWEST; c0.insets = new Insets(3, 0, 3, 8);
            p.add(l, c0);
            JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            f.setOpaque(false);
            f.putClientProperty("label", l);
            for (Component k : kom) f.add(k);
            GridBagConstraints c1 = new GridBagConstraints();
            c1.gridx = 1; c1.gridy = baris; c1.weightx = 1; c1.fill = GridBagConstraints.HORIZONTAL; c1.anchor = GridBagConstraints.WEST;
            c1.insets = new Insets(3, 0, 3, 0);
            p.add(f, c1);
            return f;
        }

        JScrollPane selesai() {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0; c.gridy = y; c.weighty = 1; c.gridwidth = 2;
            p.add(new JPanel(), c);
            widget.ScrollPane sp = new widget.ScrollPane();
            sp.setViewportView(p);
            sp.getVerticalScrollBar().setUnitIncrement(24);
            sp.setBorder(null);
            return sp;
        }
    }

    private void daftar(String kolom, Component k) {
        kunciKomp.put(k, kolom);
        if (!kunciTab.isEmpty()) kunciTab.get(kunciTab.size() - 1).add(kolom);
    }

    private void mulaiTab(String nama) {
        namaTab.add(nama);
        kunciTab.add(new ArrayList<>());
    }

    private void tutupTab(Component isi) {
        sub.addTab(namaTab.get(namaTab.size() - 1), isi);
    }

    private JTextField teks(String kolom, int lebar) {
        JTextField t = new widget.TextBox(lebar);
        t.setPreferredSize(new Dimension(Math.max(46, lebar * 9 + 8), 23));
        tf.put(kolom, t);
        daftar(kolom, t);
        return t;
    }

    private JTextField teks(String kolom, int lebar, String contoh) {
        JTextField t = teks(kolom, lebar);
        t.putClientProperty("JTextField.placeholderText", contoh);
        int lebarContoh = t.getFontMetrics(t.getFont()).stringWidth(contoh) + 24;   // contoh harus terbaca utuh
        t.setPreferredSize(new Dimension(Math.max(t.getPreferredSize().width, lebarContoh), 23));
        return t;
    }

    /** Isian teks panjang (satu baris penuh). */
    private JTextField panjang(String kolom) { return teks(kolom, 62); }

    /** Isian teks panjang beberapa baris (widget.TextArea), untuk kolom yang di web berupa textarea. */
    private widget.ScrollPane area(String kolom, int baris) {
        widget.TextArea a = new widget.TextArea(baris, 60);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        tf.put(kolom, a);
        widget.ScrollPane sp = new widget.ScrollPane();
        sp.setViewportView(a);
        sp.setPreferredSize(new Dimension(560, baris * 17 + 8));
        daftar(kolom, sp);
        return sp;
    }

    private Pilihan pilih(String kolom, String... opsi) { return pilihTeks(kolom, opsi, null); }

    /** Pilihan dengan teks tampilan berbeda dari nilai tersimpan (mis. L -> Laki-laki). */
    private Pilihan pilihTeks(String kolom, String[] opsi, String[] teks) {
        Pilihan c = new Pilihan(opsi, teks);
        cb.put(kolom, c);
        daftar(kolom, c);
        return c;
    }

    /** Kotak centang berderet dalam grid (cols kolom). */
    private JPanel kotak(String kolom, int cols, String... opsi) {
        JCheckBox[] arr = new JCheckBox[opsi.length];
        JPanel g = new JPanel(new GridLayout(0, cols, 14, 2));
        g.setOpaque(false);
        for (int i = 0; i < opsi.length; i++) {
            arr[i] = new JCheckBox(opsi[i]);
            arr[i].setOpaque(false);
            g.add(arr[i]);
        }
        ck.put(kolom, arr);
        ckPanel.put(kolom, g);
        ckBawaan.put(kolom, arr);
        daftar(kolom, g);
        return g;
    }

    /** Daftar tindakan a, b, c (tersimpan dipisah "|"). */
    private JPanel tindakan(String kolom, int n) {
        JTextField[] arr = new JTextField[n];
        JPanel g = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        g.setOpaque(false);
        for (int i = 0; i < n; i++) {
            arr[i] = new widget.TextBox(20);
            arr[i].setPreferredSize(new Dimension(190, 23));
            g.add(new JLabel((char) ('a' + i) + "."));
            g.add(arr[i]);
            g.add(Box.createHorizontalStrut(6));
        }
        ls.put(kolom, arr);
        daftar(kolom, g);
        return g;
    }

    /** Panel di dalam scroll: lebar ikut layar, tinggi ikut layar bila cukup, bila tidak muncul gulir vertikal. */
    private static final class PanelLebar extends JPanel implements javax.swing.Scrollable {
        PanelLebar(java.awt.LayoutManager l) { super(l); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return r.height - 40; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof javax.swing.JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    /** Deret tombol kecil di bawah isian Kala IV: klik = isi teks, lalu fokus ke isian berikutnya. */
    private static JPanel pilihanCepat(JTextField f, JTextField berikut, String... nilai) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 2));
        p.setOpaque(false);
        for (String v : nilai) {
            JButton b = new JButton(v);
            b.setFocusable(false);
            b.setMargin(new Insets(0, 4, 0, 4));
            b.putClientProperty("FlatLaf.style", "arc: 8; borderWidth: 1; borderColor: #9BCDDA; background: #E9F4F7; hoverBackground: #DCF9F4; font: -1");
            b.setPreferredSize(new Dimension(f.getPreferredSize().width, 19));
            b.setToolTipText("Isi \"" + v + "\"");
            b.addActionListener(e -> {
                f.setText(v);
                if (berikut != null) berikut.requestFocus();
            });
            p.add(b);
        }
        return p;
    }

    private static JLabel hint(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(new Color(110, 110, 110));
        return l;
    }

    private static JPanel pembungkus(Component k) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(k);
        return p;
    }

    private void bangun() {
        // gaya diatur sebelum dipasang supaya ukuran tombol/label dihitung dengan huruf akhirnya
        btnPakaiGaris.setForeground(widget.TemaKhanza.AKSEN);
        btnPakaiGaris.setFont(btnPakaiGaris.getFont().deriveFont(Font.BOLD));
        btnPakaiGaris.setPreferredSize(new Dimension(btnPakaiGaris.getPreferredSize().width + 20, 23));   // ruang lebih untuk huruf tebal
        lblSaranGaris.setFont(new Font("Tahoma", Font.ITALIC, 11));
        lblSaranGaris.setPreferredSize(new Dimension(300, 23));   // teksnya berganti: lebar tetap agar tidak terpotong
        tfNamaIbu.setEditable(false);
        tfUmur.setEditable(false);
        tfBidan.setEditable(false);
        tfReg.setEditable(false);

        // ---------- 1. Data umum ----------
        mulaiTab("1. Data Umum");
        Form f = new Form();
        f.judul("Identitas persalinan");
        f.baris("1. Tanggal persalinan *", spTanggal);
        f.baris("2. Nama bidan penanggung jawab", tfBidan);
        f.baris("Nama ibu", tfNamaIbu, new JLabel("Umur"), tfUmur, new JLabel("tahun"));
        f.baris("No. Register", tfReg);
        f.judul("Riwayat kehamilan");
        f.baris("Gravida / Para / Abortus", new JLabel("G"), teks("gravida", 4, "0"), new JLabel("P"), teks("para", 4, "0"), new JLabel("A"), teks("abortus", 4, "0"));
        f.judul("Tempat persalinan");
        f.baris("3. Tempat persalinan", pilih("tempat_persalinan", "", "Rumah Ibu", "Puskesmas", "Rumah Sakit", "Klinik Swasta", "Polides", "Lainnya"));
        f.baris("4. Alamat tempat bersalin", area("alamat_tempat_bersalin", 2));
        f.judul("Catatan rujukan");
        f.baris("5. Catatan rujukan kala", pilih("catatan_rujukan_kala", "", "I", "II", "III", "IV", "Tidak Dirujuk"), hint("kala saat dirujuk"));
        f.baris("6. Alasan merujuk", area("alasan_merujuk", 2));
        f.baris("7. Tempat rujukan", panjang("tempat_merujuk"));
        f.baris("8. Pendamping saat merujuk", kotak("pendamping_saat_merujuk", 6, "Bidan", "Suami", "Keluarga", "Dukun", "Teman", "Tidak Ada"));
        tutupTab(f.selesai());

        // ---------- 2. Kala I ----------
        mulaiTab("2. Kala I");
        f = new Form();
        f.judul("Kala I");
        f.baris("9. Partograf melewati garis waspada?", pilih("garis_waspada", YT));
        f.anak("", lblSaranGaris, btnPakaiGaris);
        f.baris("10. Masalah lain yang ditemukan", area("masalah_kala1", 3));
        f.baris("11. Penatalaksanaan masalah tersebut", area("penatalaksanaan_kala1", 3));
        f.baris("12. Hasilnya", area("hasil_kala1", 2));
        tutupTab(f.selesai());

        // ---------- 3. Kala II ----------
        mulaiTab("3. Kala II");
        f = new Form();
        f.judul("Kala II");
        f.baris("13. Episiotomi dilakukan?", pilih("episiotomi", YT));
        rIndikasiEpi = f.anak("Indikasi episiotomi", panjang("indikasi_episiotomi"));
        f.baris("14. Pendamping saat persalinan", kotak("pendamping", 4, "Suami", "Keluarga", "Teman", "Tidak Ada"));
        f.baris("15. Gawat janin", pilih("gawat_janin", YT));
        rTindGawat = f.anak("Tindakan yang dilakukan", tindakan("tindakan_gawat_janin", 3));
        f.baris("16. Distosia bahu", pilih("distosia_bahu", YT));
        rTindDistosia = f.anak("Tindakan yang dilakukan", tindakan("tindakan_distosia", 3));
        f.baris("17. Masalah lain, sebutkan", panjang("masalah_kala2"));
        f.baris("18. Penatalaksanaan masalah tersebut", area("penatalaksanaan_kala2", 2));
        f.baris("19. Hasilnya", panjang("hasil_kala2"));
        tutupTab(f.selesai());

        // ---------- 4. Kala III ----------
        mulaiTab("4. Kala III");
        f = new Form();
        f.judul("Kala III");
        f.baris("20. Lama Kala III *", teks("lama_kala3", 5, "0–120"), new JLabel("menit"));
        f.baris("21. Pemberian oksitosin 10 IU", pilih("oksitosin_100", YT));
        rWaktuOks = f.anak("Waktu pemberian", teks("waktu_oksitosin_100", 5), new JLabel("menit setelah persalinan"));
        rAlasanOks = f.anak("Alasan bila tidak diberikan", panjang("alasan_tidak_oksitosin_100"));
        f.baris("22. Pemberian ulang oksitosin (2x)", pilih("oksitosin_lain", YT));
        rAlasanOksUlang = f.anak("Alasan", panjang("alasan_tidak_oksitosin_lain"));
        f.baris("23. Penegangan tali pusat terkendali", pilih("penegang_tali", YT));
        rAlasanPenegang = f.anak("Alasan bila tidak dilakukan", panjang("alasan_tidak_penegang"));
        f.baris("24. Masase fundus uteri", pilih("masase_fundus", YT));
        rAlasanMasase = f.anak("Alasan bila tidak dilakukan", panjang("alasan_tidak_masase"));
        f.baris("25. Plasenta lahir lengkap?", pilih("plasenta_lengkap", YT));
        rTindPlasenta = f.anak("Tindakan bila tidak lengkap", tindakan("tindakan_plasenta_tidak_lengkap", 2));
        f.baris("26. Plasenta tidak lahir > 30 menit?", pilih("plasenta_tidak_lahir_30", YT));
        rTindPlasenta30 = f.anak("Tindakan yang dilakukan", tindakan("tindakan_plasenta_tidak_lahir", 3));
        f.baris("27. Laserasi", pilih("laserasi", YT));
        rLokasi = f.anak("Di mana", panjang("lokasi_laserasi"));
        f.baris("28. Derajat laserasi perineum", pilih("derajat_laserasi", "", "1", "2", "3", "4"));
        f.baris("29. Atonia uteri", pilih("atonia_uteri", YT));
        rTindAtonia = f.anak("Tindakan yang dilakukan", tindakan("tindakan_atonia", 3));
        f.baris("30. Jumlah perdarahan", teks("jumlah_perdarahan", 6), new JLabel("ml"));
        f.baris("31. Masalah lainnya, sebutkan", panjang("masalah_kala3"));
        f.baris("32. Penatalaksanaan masalah tersebut", area("penatalaksanaan_kala3", 2));
        f.baris("33. Hasilnya", panjang("hasil_kala3"));
        tutupTab(f.selesai());

        // ---------- 5. Bayi baru lahir ----------
        mulaiTab("5. Bayi Baru Lahir");
        f = new Form();
        f.judul("Data bayi");
        f.baris("34. Berat badan *", teks("berat_badan_bayi", 6, "500–6000"), new JLabel("gram"));
        f.baris("35. Panjang badan", teks("panjang_badan_bayi", 6, "20–60"), new JLabel("cm"));
        f.baris("Lingkar kepala", teks("lingkar_kepala", 6, "20–50"), new JLabel("cm"));
        f.baris("36. Jenis kelamin", pilihTeks("jenis_kelamin_bayi", new String[]{"L", "P"}, new String[]{"Laki-laki", "Perempuan"}));
        f.baris("37. Penilaian bayi baru lahir", pilih("penilaian_bayi", "", "Baik", "Ada penyulit"));
        f.judul("38. Bayi lahir");
        f.baris("Kondisi bayi", pilih("bayi_lahir", "", "Normal", "Asfiksia"));
        rBayiNormal = f.anak("Bila Normal, tindakan", kotak("tindakan_bayi", 2, "Mengeringkan", "Menghangatkan", "Rangsangan taktil",
                "Bungkus bayi dan tempatkan di sisi ibu", "Tindakan pencegahan infeksi mata"));
        rBayiAsfiksia = f.anak("Bila Asfiksia, tindakan", kotak("tindakan_asfiksia", 2, "Mengeringkan", "Menghangatkan", "Rangsangan taktil",
                "Bebaskan jalan napas", "Bungkus bayi dan tempatkan di sisi ibu", "Lain-lain"));
        rAsfiksiaLain = f.anak("Lain-lain, sebutkan", panjang("tindakan_asfiksia_lain"));
        f.baris("Cacat bawaan, sebutkan", panjang("cacat_bawaan"));
        f.baris("Hipotermi, tindakan", tindakan("hipotermi_tindakan", 3));
        f.judul("39. Pemberian ASI");
        f.baris("Pemberian ASI", pilih("pemberian_asi", YT));
        rWaktuAsi = f.anak("Waktu pemberian", teks("waktu_pemberian_asi", 5), new JLabel("jam setelah bayi lahir"));
        rAlasanAsi = f.anak("Alasan bila tidak diberikan", panjang("alasan_tidak_asi"));
        f.judul("Masalah lain");
        f.baris("40. Masalah lain, sebutkan", panjang("masalah_lain_bayi"));
        f.baris("Hasilnya", panjang("hasilnya_bayi"));
        tutupTab(f.selesai());

        // ---------- 6. Pemantauan Kala IV ----------
        mulaiTab("6. Pemantauan Kala IV");   // kelengkapan = 6 baris pemantauan + isian akhir, lihat perbaruiKelengkapan
        JPanel k4 = new PanelLebar(new BorderLayout(0, 8));
        k4.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JPanel atas = new JPanel(new BorderLayout(0, 6));
        JLabel info = new JLabel("<html><body style='width:640px'>Pemantauan ibu 2 jam setelah plasenta lahir: <b>jam ke-1 = 4 baris (tiap 15 menit)</b>, "
                + "<b>jam ke-2 = 2 baris (tiap 30 menit)</b>. Maksimal 6 baris. Isi satu baris lalu klik <b>Tambah Baris</b> "
                + "(pukul boleh diketik 1430 atau 14.30, atau klik <b>Sekarang</b>); perubahan tabel tersimpan saat klik <b>Simpan Data</b>.</body></html>");
        info.setOpaque(true);
        info.setBackground(widget.TemaKhanza.BIRU_MUDA);
        info.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        atas.add(info, BorderLayout.NORTH);
        k4Waktu.setToolTipText("jam:menit, boleh diketik 1430 / 14.30 / 930 (otomatis jadi 14:30 / 09:30)");
        k4Waktu.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                String n = rapikanJam(k4Waktu.getText());
                if (n != null && !n.equals(k4Waktu.getText())) k4Waktu.setText(n);
            }
        });
        JPanel isian = new JPanel(new GridBagLayout());
        String[] jud = {"Pukul (jj:mm)", "Tekanan darah", "Nadi (x/mnt)", "Suhu (°C)", "Tinggi fundus uteri", "Kontraksi uterus", "Kandung kemih", "Perdarahan"};
        JTextField[] fld = {k4Waktu, k4Td, k4Nadi, k4Suhu, k4Tfu, k4Kontraksi, k4Kandung, k4Darah};
        int[] lbr = {80, 100, 80, 70, 160, 120, 110, 110};
        for (int i = 0; i < fld.length; i++) {
            GridBagConstraints g1 = new GridBagConstraints();
            g1.gridx = i; g1.gridy = 0; g1.anchor = GridBagConstraints.WEST; g1.insets = new Insets(0, 0, 2, 8);
            JLabel jl = new JLabel(jud[i]);
            jl.setFont(new Font("Tahoma", Font.BOLD, 11));
            isian.add(jl, g1);
            GridBagConstraints g2 = new GridBagConstraints();
            g2.gridx = i; g2.gridy = 1; g2.anchor = GridBagConstraints.WEST; g2.insets = new Insets(0, 0, 0, 8);
            fld[i].setPreferredSize(new Dimension(lbr[i], 23));
            if (i == 0) {   // Pukul + tombol Sekarang
                JPanel pk = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
                pk.setOpaque(false);
                pk.add(k4Waktu);
                JButton sekarang = PanelParameterWeb.tombol("Sekarang", "");
                sekarang.setPreferredSize(new Dimension(sekarang.getPreferredSize().width + 10, 23));
                sekarang.setToolTipText("Isi pukul dengan jam saat ini");
                sekarang.addActionListener(e -> {
                    k4Waktu.setText(new SimpleDateFormat("HH:mm").format(new Date()));
                    k4Td.requestFocus();
                });
                pk.add(sekarang);
                isian.add(pk, g2);
            } else {
                isian.add(fld[i], g2);
            }
        }
        // pilihan cepat sesuai kebiasaan isian di produksi (huruf kecil, sama dengan data web)
        String[][] cepat = {{}, {}, {}, {}, {"tepat pusat", "1 jari bawah pusat", "2 jari bawah pusat"}, {"baik", "keras", "lembek"},
            {"kosong", "penuh"}, {"dbn", "sedikit", "banyak"}};
        for (int i = 0; i < fld.length; i++) {
            if (cepat[i].length == 0) continue;
            GridBagConstraints g3 = new GridBagConstraints();
            g3.gridx = i; g3.gridy = 2; g3.anchor = GridBagConstraints.NORTHWEST; g3.fill = GridBagConstraints.HORIZONTAL;
            g3.insets = new Insets(2, 0, 0, 8);
            isian.add(pilihanCepat(fld[i], i + 1 < fld.length ? fld[i + 1] : null, cepat[i]), g3);
        }
        JPanel tomb = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton tambah = PanelParameterWeb.tombol("Tambah Baris", "/picture/save-16x16.png"), ganti = PanelParameterWeb.tombol("Ganti Baris", "/picture/inventaris.png"),
                hapusB = PanelParameterWeb.tombol("Hapus Baris", "/picture/stop_f2.png"), kosong = PanelParameterWeb.tombol("Kosongkan", "/picture/Cancel-2-16x16.png");
        hapusB.setForeground(new Color(170, 30, 30));
        tomb.add(tambah);
        tomb.add(ganti);
        tomb.add(hapusB);
        tomb.add(kosong);
        JButton salin = PanelParameterWeb.tombol("Salin TFU s/d Perdarahan dari baris terakhir", "");
        salin.setPreferredSize(new Dimension(salin.getPreferredSize().width + 16, 23));
        salin.setToolTipText("Isi TFU, kontraksi, kandung kemih, perdarahan sama dengan baris terakhir di tabel (lalu ubah bila berbeda)");
        salin.addActionListener(e -> {
            if (barisK4.isEmpty()) return;
            Map<String, String> b = barisK4.get(barisK4.size() - 1);
            k4Tfu.setText(b.get("tfu"));
            k4Kontraksi.setText(b.get("kontraksi_uterus"));
            k4Kandung.setText(b.get("kandung_kemih"));
            k4Darah.setText(b.get("perdarahan"));
            k4Td.requestFocus();
        });
        tomb.add(Box.createHorizontalStrut(12));
        tomb.add(salin);
        tambah.addActionListener(e -> aksiK4(0));
        ganti.addActionListener(e -> aksiK4(1));
        hapusB.addActionListener(e -> aksiK4(2));
        kosong.addActionListener(e -> kosongBarisK4());
        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.add(pembungkus(isian), BorderLayout.NORTH);
        form.add(tomb, BorderLayout.SOUTH);
        atas.add(form, BorderLayout.CENTER);
        k4.add(atas, BorderLayout.NORTH);
        widget.ScrollPane st = new widget.ScrollPane();
        st.setViewportView(tbK4);
        st.setPreferredSize(new Dimension(820, 162));   // 6 baris x 22 + judul: semua baris Kala IV terlihat
        st.setMinimumSize(new Dimension(300, 162));
        tbK4.setRowHeight(22);
        // TD / nadi / suhu tidak lazim merah tebal (aturan sama dengan riwayat observasi Lembar 1)
        tbK4.setDefaultRenderer(Object.class, new fungsi.WarnaTable() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, fokus, row, col);
                String s = v == null ? "" : v.toString().trim();
                String klinis = null;
                if (!sel && !s.isEmpty()) {
                    try {
                        if (col == 2) {
                            String[] p = s.split("/");
                            klinis = PanelObservasiCepat.cekKlinis("sis", Double.parseDouble(p[0].trim()));
                            if (klinis == null && p.length > 1) klinis = PanelObservasiCepat.cekKlinis("dia", Double.parseDouble(p[1].trim()));
                        } else if (col == 3) {
                            klinis = PanelObservasiCepat.cekKlinis("nadi", Double.parseDouble(s));
                        } else if (col == 4) {
                            klinis = PanelObservasiCepat.cekKlinis("suhu", Double.parseDouble(s.replace(',', '.')));
                        }
                    } catch (Exception e) {
                        klinis = null;
                    }
                }
                c.setForeground(klinis != null ? PanelObservasiCepat.C_BAHAYA : (sel ? t.getSelectionForeground() : widget.TemaKhanza.TEKS));
                c.setFont(c.getFont().deriveFont(klinis != null ? Font.BOLD : Font.PLAIN));
                if (c instanceof javax.swing.JComponent) ((javax.swing.JComponent) c).setToolTipText(klinis);
                return c;
            }
        });
        k4.add(st, BorderLayout.CENTER);
        Form akhir = new Form();
        akhir.baris("Masalah yang ditemukan", area("masalah_kala4", 2));   // 2 baris: tabel 6 baris tetap muat tanpa digulir
        akhir.baris("Tindakan yang dilakukan", area("penatalaksanaan_kala4", 2));
        akhir.baris("Hasil akhir Kala IV", area("hasilnya_kala4", 2));
        akhir.p.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        k4.add(akhir.p, BorderLayout.SOUTH);
        // layar pendek (1366x768): isi Kala IV digulir, bukan tabel yang dijepit sampai tak terlihat
        widget.ScrollPane gulungK4 = new widget.ScrollPane();
        gulungK4.setViewportView(k4);
        gulungK4.setBorder(null);
        gulungK4.getVerticalScrollBar().setUnitIncrement(24);
        tutupTab(gulungK4);
        // contoh isian & tanda nilai tidak lazim pada baris Kala IV
        String[] contoh = {"14:15", "120/80", "80", "36.8", "tepat pusat", "baik", "kosong", "dbn"};
        for (int i = 0; i < fld.length; i++) fld[i].putClientProperty("JTextField.placeholderText", contoh[i]);
        javax.swing.event.DocumentListener cekK4 = new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { cekBarisK4(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { cekBarisK4(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { }
        };
        k4Td.getDocument().addDocumentListener(cekK4);
        k4Nadi.getDocument().addDocumentListener(cekK4);
        k4Suhu.getDocument().addDocumentListener(cekK4);
        terapkanAturan();
    }

    // ================= muat =================
    public void muat(String noRawat, String nip, boolean boleh) {
        this.noRawat = noRawat == null ? "" : noRawat.trim();
        this.nip = nip == null ? "" : nip;
        this.boleh = boleh;
        if (this.noRawat.isEmpty()) return;
        memuat = true;
        try {
            PartografWebDao.Pasien p = PartografWebDao.pasien(koneksi, this.noRawat);
            tfNamaIbu.setText(p == null ? "" : p.nama);
            tfUmur.setText(p == null ? "" : p.umur);
            tfReg.setText(this.noRawat);
            ada = PartografWebDao.catatan(koneksi, this.noRawat);
            kosongkan();
            if (ada != null) {
                isiDariDb();
                tfBidan.setText(ada.get("nama_petugas"));
                PartografWebDao.Identitas pemilik = new PartografWebDao.Identitas();
                pemilik.nip = ada.get("nip");
                pemilikOk = PartografWebDao.bolehEdit(pemilik, this.nip);
            } else {
                pemilikOk = true;
                tfBidan.setText(PartografWebDao.namaPetugas(koneksi, this.nip));
                bawaanBaru();
            }
            muatKala4();
            berubah = false;
            terapkanStatus();
        } catch (Exception e) {
            System.out.println("Notif Catatan Persalinan Web : " + e);
            JOptionPane.showMessageDialog(this, "Gagal memuat catatan persalinan : " + e.getMessage());
        } finally {
            tglMuat = fTgl.format(spTanggal.getDate());
            memuat = false;
            k4Waktu.setText(waktuBerikutK4());
            perbaruiKelengkapan();
            perbaruiSaranGaris();
        }
    }

    private void terapkanStatus() {
        boolean aktif = boleh && pemilikOk;
        btnSimpan.setEnabled(aktif);
        btnHapus.setEnabled(aktif && ada != null);
        Color warna = PanelObservasiCepat.C_REDUP;
        if (!boleh) lblStatus.setText("Tidak memiliki hak akses partograf. Mode lihat saja.");
        else if (!pemilikOk) lblStatus.setText("Hanya " + ada.get("nama_petugas") + " (" + ada.get("nip") + ") yang dapat mengedit data ini. Mode lihat saja.");
        else if (berubah) {
            lblStatus.setText("Ada perubahan yang belum disimpan");
            warna = PanelObservasiCepat.C_WASPADA;
        } else if (ada == null) lblStatus.setText("Belum ada catatan persalinan untuk pasien ini.");
        else {
            String oleh = ada.get("nama_petugas") == null ? "" : ada.get("nama_petugas").trim();
            lblStatus.setText(oleh.isEmpty() ? "Tersimpan" : "Tersimpan - " + oleh);
            warna = PanelObservasiCepat.C_BAIK;
        }
        lblStatus.setForeground(warna);
        perbaruiSaranGaris();
    }

    /** Bawaan web untuk catatan baru: tanggal registrasi, tempat = Rumah Sakit, alamat = nama + alamat instansi. */
    private void bawaanBaru() {
        try {
            sekuel sq = new sekuel();
            // [juli] tanggal persalinan: hari pembukaan lengkap di Lembar 1, lalu hari observasi terakhir, baru tanggal registrasi
            // (pasien ranap lama: tanggal registrasi bisa jauh sebelum persalinan)
            String tgl = sq.cariIsi("select date_format(max(tgl_perawatan),'%Y-%m-%d') from partograf_kala12 where no_rawat=? and pembukaan_serviks='10'", noRawat);
            if (tgl == null || tgl.length() < 10)
                tgl = sq.cariIsi("select date_format(max(tgl_perawatan),'%Y-%m-%d') from partograf_kala12 where no_rawat=?", noRawat);
            if (tgl == null || tgl.length() < 10) tgl = sq.cariIsi("select tgl_registrasi from reg_periksa where no_rawat=?", noRawat);
            if (tgl != null && tgl.length() >= 10) spTanggal.setDate(java.sql.Date.valueOf(tgl.substring(0, 10)));
            cb.get("tempat_persalinan").setNilai("Rumah Sakit");
            String alamat = sq.cariIsi("select concat_ws(', ',nullif(nama_instansi,''),nullif(alamat_instansi,'')) from setting limit 1");
            if (alamat != null) tf.get("alamat_tempat_bersalin").setText(alamat);
        } catch (Exception e) {
            System.out.println("Notif bawaan catatan : " + e);
        }
    }

    private void kosongkan() {
        for (javax.swing.text.JTextComponent t : tf.values()) t.setText("");
        for (Pilihan c : cb.values()) c.setNilai("");
        for (Map.Entry<String, JCheckBox[]> e : ckBawaan.entrySet()) {   // buang centang tambahan pasien sebelumnya
            JCheckBox[] kini = ck.get(e.getKey());
            for (int i = e.getValue().length; i < kini.length; i++) ckPanel.get(e.getKey()).remove(kini[i]);
            ck.put(e.getKey(), e.getValue());
            ckPanel.get(e.getKey()).revalidate();
        }
        for (JCheckBox[] a : ck.values()) for (JCheckBox c : a) c.setSelected(false);
        for (JTextField[] a : ls.values()) for (JTextField t : a) t.setText("");
        spTanggal.setDate(new Date());
        barisK4.clear();
        mdK4.setRowCount(0);
        kosongBarisK4();
    }

    private void isiDariDb() {
        try {
            spTanggal.setDate(java.sql.Date.valueOf(ada.get("tgl")));
        } catch (Exception e) {
            spTanggal.setDate(new Date());
        }
        for (Map.Entry<String, javax.swing.text.JTextComponent> e : tf.entrySet()) {
            String v = ada.get(e.getKey());
            if (e.getKey().equals("lingkar_kepala") && v != null && !v.isEmpty()) {
                try { v = String.valueOf(Double.parseDouble(v)).replaceAll("\\.0$", ""); } catch (Exception ex) { }
            }
            e.getValue().setText(v == null ? "" : v);
        }
        for (Map.Entry<String, Pilihan> e : cb.entrySet()) {
            String v = ada.get(e.getKey());
            e.getValue().setNilai(v == null ? "" : v.trim());
        }
        for (Map.Entry<String, JCheckBox[]> e : ck.entrySet()) {
            List<String> pilihan = new ArrayList<>();
            String v = ada.get(e.getKey());
            if (v != null) for (String x : v.split(",")) if (!x.trim().isEmpty()) pilihan.add(x.trim());
            List<JCheckBox> semua = new ArrayList<>(java.util.Arrays.asList(e.getValue()));
            for (String x : pilihan) {
                boolean ada = false;
                for (JCheckBox c : semua) if (c.getText().equals(x)) ada = true;
                if (ada) continue;
                JCheckBox tambahan = new JCheckBox(x);
                tambahan.setOpaque(false);
                tambahan.setToolTipText("Nilai tersimpan di luar daftar pilihan (dipertahankan)");
                tambahan.addActionListener(ev -> tandaiBerubah());
                ckPanel.get(e.getKey()).add(tambahan);
                ckPanel.get(e.getKey()).revalidate();
                semua.add(tambahan);
            }
            e.setValue(semua.toArray(new JCheckBox[0]));
            for (JCheckBox c : e.getValue()) c.setSelected(pilihan.contains(c.getText()));
        }
        for (Map.Entry<String, JTextField[]> e : ls.entrySet()) {
            String[] bagian = (ada.get(e.getKey()) == null ? "" : ada.get(e.getKey())).split("\\|", -1);
            JTextField[] a = e.getValue();
            for (int i = 0; i < a.length; i++) a[i].setText(i < bagian.length ? bagian[i] : "");
        }
    }

    // ================= simpan / hapus =================
    private Map<String, String> kumpul() {
        Map<String, String> m = new LinkedHashMap<>();
        for (String kol : PartografWebDao.KOLOM_CATATAN) {
            if (tf.containsKey(kol)) m.put(kol, tf.get(kol).getText().trim());
            else if (cb.containsKey(kol)) m.put(kol, cb.get(kol).nilai().trim());
            else if (ck.containsKey(kol)) {
                StringBuilder sb = new StringBuilder();
                for (JCheckBox c : ck.get(kol)) if (c.isSelected()) { if (sb.length() > 0) sb.append(", "); sb.append(c.getText()); }
                m.put(kol, sb.toString());
            } else if (ls.containsKey(kol)) {
                StringBuilder sb = new StringBuilder();
                for (JTextField t : ls.get(kol)) {
                    String x = t.getText().trim();
                    if (!x.isEmpty()) { if (sb.length() > 0) sb.append('|'); sb.append(x); }
                }
                m.put(kol, sb.toString());
            }
        }
        return m;
    }

    private boolean bolehAksi() {
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih...!");
            return false;
        }
        if (!boleh || !pemilikOk) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return false;
        }
        return true;
    }

    private void simpan() {
        if (!bolehAksi()) return;
        Map<String, String> cols = kumpul();
        // kolom angka: {kolom, label, min, max}; rentang hanya peringatan (web tidak memblokir)
        String[][] angka = {{"gravida", "Gravida", "0", ""}, {"para", "Para", "0", ""}, {"abortus", "Abortus", "0", ""},
            {"lama_kala3", "Lama Kala III (menit)", "0", "120"}, {"waktu_oksitosin_100", "Waktu pemberian oksitosin (menit)", "0", ""},
            {"jumlah_perdarahan", "Jumlah perdarahan (ml)", "0", ""}, {"berat_badan_bayi", "Berat badan bayi (gram)", "500", "6000"},
            {"panjang_badan_bayi", "Panjang badan bayi (cm)", "20", "60"}, {"lingkar_kepala", "Lingkar kepala (cm)", "20", "50"},
            {"waktu_pemberian_asi", "Waktu pemberian ASI (jam)", "0", ""}};
        List<String> catatan = new ArrayList<>();
        for (String[] a : angka) {
            String v = cols.get(a[0]);
            if (v == null || v.isEmpty()) continue;
            double d;
            try {
                d = Double.parseDouble(v.replace(',', '.'));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, a[1] + " harus berupa angka.");
                if (tf.get(a[0]) != null) tf.get(a[0]).requestFocus();
                return;
            }
            boolean luar = (!a[2].isEmpty() && d < Double.parseDouble(a[2])) || (!a[3].isEmpty() && d > Double.parseDouble(a[3]));
            if (luar) catatan.add(a[1] + " = " + v + " (lazimnya " + a[2] + " - " + (a[3].isEmpty() ? "..." : a[3]) + ")");
        }
        if (cols.get("lama_kala3").isEmpty()) catatan.add("Lama Kala III belum diisi (wajib)");
        if (cols.get("berat_badan_bayi").isEmpty()) catatan.add("Berat badan bayi belum diisi (wajib)");
        if (!catatan.isEmpty() && JOptionPane.showConfirmDialog(this, "Periksa isian berikut:\n• " + String.join("\n• ", catatan)
                + "\n\nTetap simpan?", "Periksa isian", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            Date tgl = spTanggal.getDate();
            String jam = ada != null ? ada.get("jam_s") : fJam.format(new Date());
            PartografWebDao.simpanCatatan(koneksi, noRawat, ada == null ? null : ada.get("id"), fTgl.format(tgl), jam, nip, cols);
            PartografWebDao.simpanKala4(koneksi, noRawat, fTgl.format(tgl), jam, nip, barisK4);
            muat(noRawat, nip, boleh);
            lblStatus.setText("Data berhasil disimpan.");
        } catch (Exception e) {
            System.out.println("Notif Simpan Catatan Web : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyimpan : " + e.getMessage());
        }
    }

    private void hapus() {
        if (!bolehAksi() || ada == null) return;
        if (JOptionPane.showConfirmDialog(this, "Hapus semua data catatan persalinan untuk pasien ini?\n"
                + "(termasuk pemantauan Kala IV). Tindakan ini tidak dapat dibatalkan.", "Hapus",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            PartografWebDao.hapusCatatan(koneksi, noRawat);
            muat(noRawat, nip, boleh);
            lblStatus.setText("Data berhasil dihapus.");
        } catch (Exception e) {
            System.out.println("Notif Hapus Catatan Web : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menghapus : " + e.getMessage());
        }
    }

    // ================= Kala IV (baris disimpan saat Simpan Data, seperti web) =================
    private void muatKala4() throws Exception {
        barisK4.clear();
        barisK4.addAll(PartografWebDao.kala4(koneksi, noRawat));
        segarkanK4();
    }

    private void segarkanK4() {
        mdK4.setRowCount(0);
        int n = 1;
        for (Map<String, String> r : barisK4) {
            String jamKe = n <= 4 ? "1" : (n <= 6 ? "2" : "-");   // jam ke-1 = baris 1-4, jam ke-2 = baris 5-6 (seperti web)
            n++;
            mdK4.addRow(new Object[]{jamKe, r.get("waktu"), r.get("tekanan_darah"), r.get("nadi"), r.get("suhu"), r.get("tfu"),
                r.get("kontraksi_uterus"), r.get("kandung_kemih"), r.get("perdarahan")});
        }
    }

    private void kosongBarisK4() {
        for (JTextField t : new JTextField[]{k4Waktu, k4Td, k4Nadi, k4Suhu, k4Tfu, k4Kontraksi, k4Kandung, k4Darah}) t.setText("");
        tbK4.clearSelection();
    }

    private Map<String, String> bacaBarisK4() {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("waktu", k4Waktu.getText().trim());
        r.put("tekanan_darah", k4Td.getText().trim());
        r.put("nadi", k4Nadi.getText().trim());
        r.put("suhu", k4Suhu.getText().trim());
        r.put("tfu", k4Tfu.getText().trim());
        r.put("kontraksi_uterus", k4Kontraksi.getText().trim());
        r.put("kandung_kemih", k4Kandung.getText().trim());
        r.put("perdarahan", k4Darah.getText().trim());
        return r;
    }

    private void ambilBarisK4() {
        int r = tbK4.getSelectedRow();
        if (r < 0 || r >= barisK4.size()) return;
        Map<String, String> b = barisK4.get(r);
        k4Waktu.setText(b.get("waktu"));
        k4Td.setText(b.get("tekanan_darah"));
        k4Nadi.setText(b.get("nadi"));
        k4Suhu.setText(b.get("suhu"));
        k4Tfu.setText(b.get("tfu"));
        k4Kontraksi.setText(b.get("kontraksi_uterus"));
        k4Kandung.setText(b.get("kandung_kemih"));
        k4Darah.setText(b.get("perdarahan"));
    }

    /**
     * Ketikan jam dirapikan jadi HH:mm: "1430" / "14.30" / "14,30" / "14 30" / "14:30" -> "14:30", "930" / "9.30" -> "09:30".
     * Hasil null bila kosong atau bukan jam yang sah (jam 0-23, menit 0-59) supaya validasi biasa yang memberi pesan.
     */
    static String rapikanJam(String t) {
        if (t == null) return null;
        String s = t.trim();
        if (s.isEmpty()) return null;
        int j, m;
        java.util.regex.Matcher pisah = java.util.regex.Pattern.compile("^(\\d{1,2})\\s*[:.,\\s]\\s*(\\d{1,2})$").matcher(s);
        if (pisah.matches()) {
            if (pisah.group(2).length() != 2) return null;   // "14:3" ambigu: biarkan ditolak
            j = Integer.parseInt(pisah.group(1));
            m = Integer.parseInt(pisah.group(2));
        } else if (s.matches("^\\d{3,4}$")) {
            j = Integer.parseInt(s.substring(0, s.length() - 2));
            m = Integer.parseInt(s.substring(s.length() - 2));
        } else {
            return null;
        }
        if (j > 23 || m > 59) return null;
        return String.format("%02d:%02d", j, m);
    }

    /** 0 = tambah, 1 = ganti baris terpilih, 2 = hapus baris terpilih. Perubahan tersimpan saat Simpan Data. */
    private void aksiK4(int aksi) {
        if (!boleh || !pemilikOk) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        int sel = tbK4.getSelectedRow();
        if (aksi == 0 || aksi == 1) {
            Map<String, String> r = bacaBarisK4();
            String w = r.get("waktu");
            String wRapi = rapikanJam(w);
            if (wRapi != null) {
                w = wRapi;
                r.put("waktu", w);
                k4Waktu.setText(w);
            }
            if (w.isEmpty() && r.get("tekanan_darah").isEmpty()) {
                JOptionPane.showMessageDialog(this, "Isi waktu atau tekanan darah terlebih dahulu.");
                return;
            }
            if (!w.isEmpty() && !w.matches("([01]?\\d|2[0-3]):[0-5]\\d")) {
                JOptionPane.showMessageDialog(this, "Waktu Kala IV diisi jam:menit, contoh 14:15");
                k4Waktu.requestFocus();
                return;
            }
            if (!w.isEmpty() && w.length() == 4) r.put("waktu", "0" + w);
            if (aksi == 1) {
                if (sel < 0) { JOptionPane.showMessageDialog(this, "Pilih baris yang mau diganti pada tabel."); return; }
                barisK4.set(sel, r);
            } else {
                if (barisK4.size() >= 6) {
                    JOptionPane.showMessageDialog(this, "Pemantauan Kala IV maksimal 6 baris (jam ke-1: 4 baris, jam ke-2: 2 baris).");
                    return;
                }
                barisK4.add(r);
            }
        } else {
            if (sel < 0) { JOptionPane.showMessageDialog(this, "Pilih baris yang mau dihapus pada tabel."); return; }
            if (JOptionPane.showConfirmDialog(this, "Hapus baris ini?", "Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            barisK4.remove(sel);
        }
        segarkanK4();
        kosongBarisK4();
        if (aksi == 0) k4Waktu.setText(waktuBerikutK4());
        tandaiBerubah();
        perbaruiKelengkapan();
    }

    /** Saran pukul baris berikut: jam ke-1 tiap 15 menit (baris 1-4), jam ke-2 tiap 30 menit (baris 5-6). */
    private String waktuBerikutK4() {
        int n = barisK4.size();
        if (n == 0 || n >= 6) return "";
        String w = barisK4.get(n - 1).get("waktu");
        if (w == null || !w.matches("\\d{2}:\\d{2}")) return "";
        int m = Integer.parseInt(w.substring(0, 2)) * 60 + Integer.parseInt(w.substring(3)) + (n < 4 ? 15 : 30);
        m %= 24 * 60;
        return String.format("%02d:%02d", m / 60, m % 60);
    }

    /** Garis luar kuning/merah pada TD, nadi, suhu Kala IV yang tidak lazim (sama dengan aturan Lembar 1). */
    private void cekBarisK4() {
        String td = k4Td.getText().trim();
        String tdPesan = null;
        java.util.regex.Matcher mt = java.util.regex.Pattern.compile("^(\\d{2,3})\\s*/\\s*(\\d{2,3})$").matcher(td);
        if (mt.matches()) {
            tdPesan = PanelObservasiCepat.cekKlinis("sis", Double.parseDouble(mt.group(1)));
            if (tdPesan == null) tdPesan = PanelObservasiCepat.cekKlinis("dia", Double.parseDouble(mt.group(2)));
        }
        tandaK4(k4Td, tdPesan, "sistole/diastole, contoh 120/80");
        tandaK4(k4Nadi, angkaK4(k4Nadi, "nadi"), "x/menit");
        tandaK4(k4Suhu, angkaK4(k4Suhu, "suhu"), "derajat Celcius");
    }

    private static String angkaK4(JTextField t, String kunci) {
        try {
            String v = t.getText().trim().replace(',', '.');
            return v.isEmpty() ? null : PanelObservasiCepat.cekKlinis(kunci, Double.parseDouble(v));
        } catch (NumberFormatException e) {
            return "bukan angka";
        }
    }

    private static void tandaK4(JTextField t, String pesan, String bawaan) {
        t.putClientProperty("JComponent.outline", pesan == null ? null : "warning");
        t.setToolTipText(pesan == null ? bawaan : "Perhatian: " + pesan);
    }
}
