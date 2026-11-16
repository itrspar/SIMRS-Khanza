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
    private final Map<String, JComboBox<String>> cb = new LinkedHashMap<>();
    private final Map<String, JCheckBox[]> ck = new LinkedHashMap<>();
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
        JComboBox<String> c = cb.get(kolom);
        Object o = c == null ? null : c.getSelectedItem();
        return o == null ? "" : o.toString();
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
    }
    private static final int LBL = 260;   // lebar kolom label (semua baris sejajar)

    public PanelCatatanPersalinanWeb() {
        setLayout(new BorderLayout());
        bangun();
        add(sub, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        btnHapus.setForeground(new Color(170, 30, 30));
        bawah.add(btnSimpan);
        bawah.add(btnHapus);
        bawah.add(btnMuat);
        bawah.add(lblStatus);
        add(bawah, BorderLayout.SOUTH);
        btnSimpan.addActionListener(e -> simpan());
        btnHapus.addActionListener(e -> hapus());
        btnMuat.addActionListener(e -> muat(noRawat, nip, boleh));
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
            l.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, widget.TemaKhanza.GARIS_BIRU));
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
        JPanel anak(String label, Component... kom) { return tambah(label, 26, kom); }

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

    private JTextField teks(String kolom, int lebar) {
        JTextField t = new widget.TextBox(lebar);
        t.setPreferredSize(new Dimension(Math.max(46, lebar * 9 + 8), 23));
        tf.put(kolom, t);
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
        return sp;
    }

    private JComboBox<String> pilih(String kolom, String... opsi) {
        @SuppressWarnings("unchecked") JComboBox<String> c = new widget.ComboBox();
        c.setModel(new javax.swing.DefaultComboBoxModel<>(opsi));
        c.setPreferredSize(new Dimension(150, 23));
        c.addItemListener(e -> terapkanAturan());
        cb.put(kolom, c);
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
        return g;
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
        tfNamaIbu.setEditable(false);
        tfUmur.setEditable(false);
        tfBidan.setEditable(false);
        tfReg.setEditable(false);

        // ---------- 1. Data umum ----------
        Form f = new Form();
        f.judul("Identitas persalinan");
        f.baris("1. Tanggal persalinan *", spTanggal);
        f.baris("2. Nama bidan penanggung jawab", tfBidan);
        f.baris("Nama ibu", tfNamaIbu, new JLabel("Umur"), tfUmur, new JLabel("tahun"));
        f.baris("No. Register", tfReg);
        f.judul("Riwayat kehamilan");
        f.baris("Gravida / Para / Abortus", new JLabel("G"), teks("gravida", 4), new JLabel("P"), teks("para", 4), new JLabel("A"), teks("abortus", 4));
        f.judul("Tempat persalinan");
        f.baris("3. Tempat persalinan", pilih("tempat_persalinan", "", "Rumah Ibu", "Puskesmas", "Rumah Sakit", "Klinik Swasta", "Polides", "Lainnya"));
        f.baris("4. Alamat tempat bersalin", area("alamat_tempat_bersalin", 2));
        f.judul("Catatan rujukan");
        f.baris("5. Catatan rujukan kala", pilih("catatan_rujukan_kala", "", "I", "II", "III", "IV", "Tidak Dirujuk"), hint("kala saat dirujuk"));
        f.baris("6. Alasan merujuk", area("alasan_merujuk", 2));
        f.baris("7. Tempat rujukan", panjang("tempat_merujuk"));
        f.baris("8. Pendamping saat merujuk", kotak("pendamping_saat_merujuk", 6, "Bidan", "Suami", "Keluarga", "Dukun", "Teman", "Tidak Ada"));
        sub.addTab("1. Data Umum", f.selesai());

        // ---------- 2. Kala I ----------
        f = new Form();
        f.judul("Kala I");
        f.baris("9. Partograf melewati garis waspada?", pilih("garis_waspada", YT));
        f.baris("10. Masalah lain yang ditemukan", area("masalah_kala1", 3));
        f.baris("11. Penatalaksanaan masalah tersebut", area("penatalaksanaan_kala1", 3));
        f.baris("12. Hasilnya", area("hasil_kala1", 2));
        sub.addTab("2. Kala I", f.selesai());

        // ---------- 3. Kala II ----------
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
        sub.addTab("3. Kala II", f.selesai());

        // ---------- 4. Kala III ----------
        f = new Form();
        f.judul("Kala III");
        f.baris("20. Lama Kala III *", teks("lama_kala3", 5), new JLabel("menit"));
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
        sub.addTab("4. Kala III", f.selesai());

        // ---------- 5. Bayi baru lahir ----------
        f = new Form();
        f.judul("Data bayi");
        f.baris("34. Berat badan *", teks("berat_badan_bayi", 6), new JLabel("gram"));
        f.baris("35. Panjang badan", teks("panjang_badan_bayi", 6), new JLabel("cm"));
        f.baris("Lingkar kepala", teks("lingkar_kepala", 6), new JLabel("cm"));
        JComboBox<String> jk = pilih("jenis_kelamin_bayi", "", "L", "P");
        jk.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean fo) {
                String t = "L".equals(v) ? "L - Laki-laki" : "P".equals(v) ? "P - Perempuan" : (v == null ? "" : v.toString());
                return super.getListCellRendererComponent(l, t, i, s, fo);
            }
        });
        f.baris("36. Jenis kelamin", jk);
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
        sub.addTab("5. Bayi Baru Lahir", f.selesai());

        // ---------- 6. Pemantauan Kala IV ----------
        JPanel k4 = new JPanel(new BorderLayout(0, 8));
        k4.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JPanel atas = new JPanel(new BorderLayout(0, 6));
        JLabel info = new JLabel("<html><body style='width:760px'>Pemantauan ibu 2 jam setelah plasenta lahir: <b>jam ke-1 = 4 baris (tiap 15 menit)</b>, "
                + "<b>jam ke-2 = 2 baris (tiap 30 menit)</b>. Maksimal 6 baris. Isi satu baris lalu klik <b>Tambah Baris</b>; "
                + "perubahan tabel tersimpan saat klik <b>Simpan Data</b>.</body></html>");
        info.setOpaque(true);
        info.setBackground(widget.TemaKhanza.BIRU_MUDA);
        info.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        atas.add(info, BorderLayout.NORTH);
        k4Waktu.setToolTipText("jam:menit, contoh 14:15");
        JPanel isian = new JPanel(new GridBagLayout());
        String[] jud = {"Pukul (jj:mm)", "Tekanan darah", "Nadi (x/mnt)", "Suhu (°C)", "Tinggi fundus uteri", "Kontraksi uterus", "Kandung kemih", "Perdarahan"};
        JTextField[] fld = {k4Waktu, k4Td, k4Nadi, k4Suhu, k4Tfu, k4Kontraksi, k4Kandung, k4Darah};
        int[] lbr = {80, 100, 80, 70, 150, 120, 110, 110};
        for (int i = 0; i < fld.length; i++) {
            GridBagConstraints g1 = new GridBagConstraints();
            g1.gridx = i; g1.gridy = 0; g1.anchor = GridBagConstraints.WEST; g1.insets = new Insets(0, 0, 2, 8);
            JLabel jl = new JLabel(jud[i]);
            jl.setFont(new Font("Tahoma", Font.BOLD, 11));
            isian.add(jl, g1);
            GridBagConstraints g2 = new GridBagConstraints();
            g2.gridx = i; g2.gridy = 1; g2.anchor = GridBagConstraints.WEST; g2.insets = new Insets(0, 0, 0, 8);
            fld[i].setPreferredSize(new Dimension(lbr[i], 23));
            isian.add(fld[i], g2);
        }
        JPanel tomb = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton tambah = PanelParameterWeb.tombol("Tambah Baris", "/picture/save-16x16.png"), ganti = PanelParameterWeb.tombol("Ganti Baris", "/picture/inventaris.png"),
                hapusB = PanelParameterWeb.tombol("Hapus Baris", "/picture/stop_f2.png"), kosong = PanelParameterWeb.tombol("Kosongkan", "/picture/Cancel-2-16x16.png");
        hapusB.setForeground(new Color(170, 30, 30));
        tomb.add(tambah);
        tomb.add(ganti);
        tomb.add(hapusB);
        tomb.add(kosong);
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
        st.setPreferredSize(new Dimension(820, 150));
        tbK4.setRowHeight(22);
        k4.add(st, BorderLayout.CENTER);
        Form akhir = new Form();
        akhir.baris("Masalah yang ditemukan", area("masalah_kala4", 3));
        akhir.baris("Tindakan yang dilakukan", area("penatalaksanaan_kala4", 3));
        akhir.baris("Hasil akhir Kala IV", area("hasilnya_kala4", 2));
        akhir.p.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        k4.add(akhir.p, BorderLayout.SOUTH);
        sub.addTab("6. Pemantauan Kala IV", k4);
        terapkanAturan();
    }

    // ================= muat =================
    public void muat(String noRawat, String nip, boolean boleh) {
        this.noRawat = noRawat == null ? "" : noRawat.trim();
        this.nip = nip == null ? "" : nip;
        this.boleh = boleh;
        if (this.noRawat.isEmpty()) return;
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
            terapkanStatus();
        } catch (Exception e) {
            System.out.println("Notif Catatan Persalinan Web : " + e);
            JOptionPane.showMessageDialog(this, "Gagal memuat catatan persalinan : " + e.getMessage());
        }
    }

    private void terapkanStatus() {
        boolean aktif = boleh && pemilikOk;
        btnSimpan.setEnabled(aktif);
        btnHapus.setEnabled(aktif && ada != null);
        if (!boleh) lblStatus.setText("Tidak memiliki hak akses partograf. Mode lihat saja.");
        else if (!pemilikOk) lblStatus.setText("Hanya " + ada.get("nama_petugas") + " (" + ada.get("nip") + ") yang dapat mengedit data ini. Mode lihat saja.");
        else lblStatus.setText(ada == null ? "Belum ada catatan persalinan." : "Data persalinan dimuat - mode edit");
    }

    /** Bawaan web untuk catatan baru: tanggal registrasi, tempat = Rumah Sakit, alamat = nama + alamat instansi. */
    private void bawaanBaru() {
        try {
            sekuel sq = new sekuel();
            String reg = sq.cariIsi("select tgl_registrasi from reg_periksa where no_rawat=?", noRawat);
            if (reg != null && reg.length() >= 10) spTanggal.setDate(java.sql.Date.valueOf(reg.substring(0, 10)));
            cb.get("tempat_persalinan").setSelectedItem("Rumah Sakit");
            String alamat = sq.cariIsi("select concat_ws(', ',nullif(nama_instansi,''),nullif(alamat_instansi,'')) from setting limit 1");
            if (alamat != null) tf.get("alamat_tempat_bersalin").setText(alamat);
        } catch (Exception e) {
            System.out.println("Notif bawaan catatan : " + e);
        }
    }

    private void kosongkan() {
        for (javax.swing.text.JTextComponent t : tf.values()) t.setText("");
        for (JComboBox<String> c : cb.values()) c.setSelectedIndex(0);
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
        for (Map.Entry<String, JComboBox<String>> e : cb.entrySet()) {
            String v = ada.get(e.getKey());
            if (v == null) v = "";
            JComboBox<String> c = e.getValue();
            boolean ketemu = false;
            for (int i = 0; i < c.getItemCount(); i++) if (c.getItemAt(i).equals(v)) ketemu = true;
            if (!ketemu) c.addItem(v);
            c.setSelectedItem(v);
        }
        for (Map.Entry<String, JCheckBox[]> e : ck.entrySet()) {
            List<String> pilihan = new ArrayList<>();
            String v = ada.get(e.getKey());
            if (v != null) for (String x : v.split(",")) pilihan.add(x.trim());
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
            else if (cb.containsKey(kol)) m.put(kol, String.valueOf(cb.get(kol).getSelectedItem()).trim());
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
        lblStatus.setText("Perubahan tabel Kala IV akan tersimpan saat klik Simpan Data.");
    }
}
