package rekammedis;

import java.awt.BorderLayout;
import java.awt.Color;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel input SATU parameter partograf (DJJ, Ketuban, Molase, Suhu, Oksitosin, Urine, Obat & IV, Tensi & Nadi,
 * Kontraksi, Kemajuan Persalinan, Catatan), meniru alur tab web lembar1.php:
 * panduan singkat -> waktu & nilai -> Tambah -> tabel riwayat parameter itu dengan Edit / Hapus.
 * Data disimpan pada baris partograf_kala12 (kunci tanggal + jam), hanya kolom parameter ini yang disentuh.
 */
public final class PanelParameterWeb extends JPanel {

    /** Penghubung ke form induk. */
    public interface Konteks {
        Connection koneksi();
        String noRawat();
        String nip();
        boolean bolehEdit();
        Date waktuMulai();
        List<Map<String, Object>> baris();
        /** Muat ulang semua data & grafik setelah ada perubahan. */
        void segarkan();
    }

    public static final class Opsi {
        final String nilai, teks;
        public Opsi(String nilai, String teks) { this.nilai = nilai; this.teks = teks; }
        @Override public String toString() { return teks; }
    }

    public static final class Isian {
        final String kunci, label, satuan, petunjuk;
        final Opsi[] opsi;
        final boolean wajib, desimal, angka;
        final Double min, max;
        final int lebar;

        private Isian(String kunci, String label, String satuan, String petunjuk, Opsi[] opsi, boolean wajib, boolean angka,
                boolean desimal, Double min, Double max, int lebar) {
            this.kunci = kunci; this.label = label; this.satuan = satuan; this.petunjuk = petunjuk; this.opsi = opsi;
            this.wajib = wajib; this.angka = angka; this.desimal = desimal; this.min = min; this.max = max; this.lebar = lebar;
        }

        public static Isian angka(String kunci, String label, String satuan, String petunjuk, boolean wajib, boolean desimal, double min, double max) {
            return new Isian(kunci, label, satuan, petunjuk, null, wajib, true, desimal, min, max, 6);
        }

        public static Isian teks(String kunci, String label, String petunjuk, boolean wajib, int lebar) {
            return new Isian(kunci, label, "", petunjuk, null, wajib, false, false, null, null, lebar);
        }

        /** Isian teks panjang (beberapa baris), memakai widget.TextArea. */
        public static Isian area(String kunci, String label, String petunjuk, boolean wajib, int baris) {
            return new Isian(kunci, label, "", petunjuk, null, wajib, false, false, null, null, -baris);
        }

        public static Isian pilih(String kunci, String label, String petunjuk, boolean wajib, Opsi... opsi) {
            return new Isian(kunci, label, "", petunjuk, opsi, wajib, false, false, null, null, 0);
        }
    }

    /** Definisi satu parameter. Kunci isian = nama kolom, kecuali bila dioverride (mis. tensi). */
    public abstract static class Spec {
        public String judul = "", panduan = "";
        public Isian[] isian = new Isian[0];
        public String[] kolomAda = new String[0];     // baris tampil bila salah satu kolom ini terisi
        public String[] kolomHapus = new String[0];   // kolom yang dikosongkan saat Hapus
        public boolean tampilJamFase = false;

        public boolean ada(Map<String, Object> r) {
            for (String c : kolomAda) if (!s(r.get(c)).isEmpty()) return true;
            return false;
        }

        /** nilai isian (kunci -> teks) -> kolom database. */
        public Map<String, String> keKolom(Map<String, String> nilai) { return nilai; }

        /** baris database -> nilai isian (kunci -> teks). */
        public Map<String, String> dariBaris(Map<String, Object> r) {
            Map<String, String> m = new LinkedHashMap<>();
            for (Isian i : isian) m.put(i.kunci, s(r.get(i.kunci)));
            return m;
        }

        /** pesan kesalahan khusus parameter, atau null. */
        public String validasi(Map<String, String> nilai) { return null; }
    }

    static String s(Object o) { return o == null ? "" : o.toString().trim(); }

    /** Tombol standar Khanza (widget.Button, tanpa kotak) dengan ikon bawaan aplikasi. */
    static widget.Button tombol(String teks, String ikon) {
        widget.Button b = new widget.Button();
        b.setText(teks);
        try {
            java.net.URL u = PanelParameterWeb.class.getResource(ikon);
            if (u != null) b.setIcon(new javax.swing.ImageIcon(u));
        } catch (Exception e) {
            // ikon tidak ada: tombol tetap berteks
        }
        return b;
    }

    /** Label standar Khanza, rata kiri. */
    static widget.Label lbl(String teks) {
        widget.Label l = new widget.Label();
        l.setText(teks);
        l.setHorizontalAlignment(SwingConstants.LEFT);
        return l;
    }

    private final Konteks ctx;
    private final Spec spec;
    private final SimpleDateFormat fTgl = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat fJam = new SimpleDateFormat("HH:mm");
    private final SimpleDateFormat fTampil = new SimpleDateFormat("dd-MM-yyyy HH:mm");

    private final widget.Tanggal spWaktu = new widget.Tanggal();
    private final JLabel lblMenit = lbl(" ");
    private final JLabel lblBanner = lbl(" ");
    private final Map<String, JComponent> input = new LinkedHashMap<>();
    private final JButton btnSimpan = tombol("Tambah", "/picture/save-16x16.png"), btnBatal = tombol("Kosongkan", "/picture/Cancel-2-16x16.png");
    private final DefaultTableModel model;
    private final JTable tabel;
    private final List<Map<String, Object>> tampil = new ArrayList<>();
    private boolean modeEdit = false;

    public PanelParameterWeb(Konteks ctx, Spec spec) {
        this.ctx = ctx;
        this.spec = spec;
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        // ----- judul & panduan -----
        JPanel atas = new JPanel(new BorderLayout(0, 4));
        JLabel judul = lbl(spec.judul);
        judul.setFont(new Font("Tahoma", Font.BOLD, 14));
        judul.setForeground(widget.TemaKhanza.AKSEN);
        JLabel panduan = new JLabel("<html>" + spec.panduan + "</html>");
        panduan.setOpaque(true);
        panduan.setBackground(widget.TemaKhanza.BIRU_MUDA);
        panduan.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        lblBanner.setForeground(new Color(190, 30, 30));
        lblBanner.setFont(new Font("Tahoma", Font.BOLD, 11));
        JPanel kepala = new JPanel(new BorderLayout(0, 3));
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(panduan, BorderLayout.CENTER);
        kepala.add(lblBanner, BorderLayout.SOUTH);
        atas.add(kepala, BorderLayout.NORTH);

        // ----- form -----
        JPanel f = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        spWaktu.setDisplayFormat("dd-MM-yyyy HH:mm");
        spWaktu.setPreferredSize(new Dimension(150, 23));
        c.gridx = 0; c.gridy = y; f.add(bold("Tanggal & Jam"), c);
        JPanel pw = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pw.setOpaque(false);
        pw.add(spWaktu);
        lblMenit.setForeground(new Color(90, 90, 90));
        pw.add(lblMenit);
        c.gridx = 1; c.gridwidth = 2; f.add(pw, c);
        c.gridwidth = 1;
        y++;
        for (Isian i : spec.isian) {
            c.gridx = 0; c.gridy = y; c.gridwidth = 1;
            f.add(bold(i.label + (i.wajib ? " *" : "")), c);
            JComponent komp;
            if (i.opsi != null) {
                widget.ComboBox cb = new widget.ComboBox();
                cb.setModel(new javax.swing.DefaultComboBoxModel<Object>(i.opsi));
                cb.setPreferredSize(new Dimension(330, 23));
                komp = cb;
            } else if (i.lebar < 0) {
                widget.TextArea ta = new widget.TextArea(-i.lebar, 50);
                ta.setLineWrap(true);
                ta.setWrapStyleWord(true);
                komp = ta;
            } else {
                widget.TextBox t = new widget.TextBox(i.angka ? 7 : i.lebar);
                t.setPreferredSize(new Dimension(i.angka ? 80 : Math.max(120, i.lebar * 9), 23));
                komp = t;
            }
            input.put(i.kunci, komp);
            JPanel pi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            pi.setOpaque(false);
            if (i.lebar < 0) {
                widget.ScrollPane sa = new widget.ScrollPane();
                sa.setViewportView(komp);
                sa.setPreferredSize(new Dimension(520, -i.lebar * 17 + 8));
                pi.add(sa);
            } else {
                pi.add(komp);
            }
            if (!i.satuan.isEmpty()) pi.add(new JLabel(i.satuan));
            if (!i.petunjuk.isEmpty()) {
                JLabel h = new JLabel(i.petunjuk);
                h.setForeground(new Color(110, 110, 110));
                pi.add(h);
            }
            c.gridx = 1; c.gridwidth = 2; f.add(pi, c);
            y++;
        }
        JPanel tomb = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tomb.setOpaque(false);
        tomb.add(btnSimpan);
        tomb.add(btnBatal);
        c.gridx = 1; c.gridy = y; c.gridwidth = 2; c.insets = new Insets(8, 4, 3, 4); f.add(tomb, c);
        JPanel rata = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rata.add(f);
        atas.add(rata, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        // ----- tabel riwayat parameter ini -----
        List<String> kol = new ArrayList<>();
        kol.add("Waktu");
        kol.add("Menit ke-");
        if (spec.tampilJamFase) kol.add("Jam fase");
        for (Isian i : spec.isian) kol.add(i.label);
        kol.add("Petugas");
        model = new DefaultTableModel(kol.toArray(new String[0]), 0) {
            @Override public boolean isCellEditable(int r, int cc) { return false; }
        };
        widget.Table wt = new widget.Table();
        wt.setModel(model);
        tabel = wt;
        tabel.setRowHeight(22);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        widget.ScrollPane sp = new widget.ScrollPane();
        sp.setViewportView(tabel);
        sp.setBorder(BorderFactory.createTitledBorder("Data " + spec.judul + " yang sudah dicatat"));

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnEdit = tombol("Edit yang dipilih", "/picture/inventaris.png"), btnHapus = tombol("Hapus yang dipilih", "/picture/stop_f2.png");
        btnHapus.setForeground(new Color(170, 30, 30));
        bawah.add(btnEdit);
        bawah.add(btnHapus);
        JLabel tipe = new JLabel("Klik 2x pada baris untuk mengedit.");
        tipe.setForeground(new Color(110, 110, 110));
        bawah.add(tipe);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(sp, BorderLayout.CENTER);
        tengah.add(bawah, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> kosongForm());
        btnEdit.addActionListener(e -> editTerpilih());
        btnHapus.addActionListener(e -> hapusTerpilih());
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) editTerpilih(); }
        });
        spWaktu.addItemListener(e -> perbaruiMenit());
    }

    private static JLabel bold(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Tahoma", Font.BOLD, 12));
        return l;
    }

    // ================= tampilan =================
    /** Dipanggil induk setiap data dimuat ulang. */
    public void segarkan() {
        tampil.clear();
        model.setRowCount(0);
        Date mulai = ctx.waktuMulai();
        long[] ac = PartografWebGrafik.acuan(mulai, ctx.baris());
        for (Map<String, Object> r : ctx.baris()) {
            if (!spec.ada(r)) continue;
            tampil.add(r);
            Date w = (Date) r.get("tgl_jam");
            long menit = PartografWebGrafik.menit(ac, w);
            List<Object> sel = new ArrayList<>();
            sel.add(fTampil.format(w));
            sel.add(menit);
            if (spec.tampilJamFase) sel.add(String.format("%.1f", menit / 60.0) + (tampil.size() == 1 ? "  (titik awal)" : ""));
            Map<String, String> nilai = spec.dariBaris(r);
            for (Isian i : spec.isian) sel.add(nilai.get(i.kunci));
            sel.add(s(r.get("nama_petugas")));
            model.addRow(sel.toArray());
        }
        if (!waktuDiisi && mulai != null) {
            spWaktu.setDate(waktuBawaan(mulai));
            waktuDiisi = true;
        }
        boolean adaMulai = mulai != null;
        lblBanner.setText(adaMulai ? " " : "Isi dulu Tanggal & Jam Mulai Observasi di tab \"1. Data Observasi\" sebelum mencatat.");
        perbaruiMenit();
        boolean aktif = ctx.bolehEdit();
        btnSimpan.setEnabled(aktif);
        btnBatal.setEnabled(aktif);
    }

    private boolean waktuDiisi = false;

    /**
     * Waktu bawaan isian: sekarang bila masih dalam lembar 16 jam sejak waktu mulai (pencatatan langsung);
     * bila tidak (data lama), 30 menit setelah observasi terakhir (atau waktu mulai).
     */
    private Date waktuBawaan(Date mulai) {
        long sekarang = System.currentTimeMillis();
        long[] ac = PartografWebGrafik.acuan(mulai, ctx.baris());
        long awalLembar = ac[0] - ac[1] * 60000L;   // jam 0 lembar = titik nol - offset garis waspada
        if (sekarang >= awalLembar && sekarang <= awalLembar + 16L * 3600000L) return new Date(sekarang);
        long terakhir = mulai.getTime();
        for (Map<String, Object> r : ctx.baris()) terakhir = Math.max(terakhir, ((Date) r.get("tgl_jam")).getTime());
        return new Date(terakhir + 30L * 60000L);
    }

    private void perbaruiMenit() {
        Date mulai = ctx.waktuMulai();
        if (mulai == null) {
            lblMenit.setText("");
            return;
        }
        if (spec.tampilJamFase && tampil.isEmpty()) {
            lblMenit.setText("= entri pertama menjadi titik awal grafik (pembukaan 4 cm = jam 0 ... 10 cm = jam 6, mengikuti garis waspada)");
            return;
        }
        long menit = PartografWebGrafik.menit(PartografWebGrafik.acuan(mulai, ctx.baris()), spWaktu.getDate());
        lblMenit.setText("= menit ke-" + menit + "  (jam fase " + String.format("%.1f", menit / 60.0) + " pada grafik)");
    }

    // ================= nilai form =================
    private Map<String, String> nilaiForm() {
        Map<String, String> m = new LinkedHashMap<>();
        for (Isian i : spec.isian) {
            JComponent k = input.get(i.kunci);
            if (k instanceof JComboBox) {
                Object o = ((JComboBox<?>) k).getSelectedItem();
                m.put(i.kunci, o instanceof Opsi ? ((Opsi) o).nilai : "");
            } else {
                m.put(i.kunci, ((javax.swing.text.JTextComponent) k).getText().trim().replace(',', '.'));
            }
        }
        return m;
    }

    private void isiForm(Map<String, String> nilai) {
        for (Isian i : spec.isian) {
            JComponent k = input.get(i.kunci);
            String v = nilai.get(i.kunci) == null ? "" : nilai.get(i.kunci);
            if (k instanceof JComboBox) {
                JComboBox<?> cb = (JComboBox<?>) k;
                cb.setSelectedIndex(0);
                for (int x = 0; x < cb.getItemCount(); x++) {
                    if (((Opsi) cb.getItemAt(x)).nilai.equals(v)) { cb.setSelectedIndex(x); break; }
                }
            } else {
                ((javax.swing.text.JTextComponent) k).setText(v);
            }
        }
    }

    /** Nilai di luar rentang lazim (hanya peringatan, sama dengan web yang tidak memblokir). */
    private final List<String> rentang = new ArrayList<>();

    private String validasi(Map<String, String> n) {
        rentang.clear();
        for (Isian i : spec.isian) {
            String v = n.get(i.kunci);
            if (v == null || v.isEmpty()) {
                if (i.wajib) return i.label + " harus diisi.";
                continue;
            }
            if (i.angka) {
                double d;
                try {
                    d = Double.parseDouble(v);
                } catch (NumberFormatException e) {
                    return i.label + " harus berupa angka.";
                }
                if (!i.desimal && d != Math.rint(d)) return i.label + " harus bilangan bulat.";
                if ((i.min != null && d < i.min) || (i.max != null && d > i.max)) {
                    rentang.add(i.label + " = " + fmt(d) + " (lazimnya " + (i.min == null ? "" : fmt(i.min)) + " - " + (i.max == null ? "" : fmt(i.max)) + ")");
                }
            }
        }
        return spec.validasi(n);
    }

    private static String fmt(double d) { return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d); }

    // ================= aksi =================
    private void simpan() {
        if (!ctx.bolehEdit()) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        if (ctx.noRawat().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih...!");
            return;
        }
        Date mulai = ctx.waktuMulai();
        if (mulai == null) {
            JOptionPane.showMessageDialog(this, "Isi dulu Tanggal & Jam Mulai Observasi di tab \"1. Data Observasi\".");
            return;
        }
        Map<String, String> nilai = nilaiForm();
        String err = validasi(nilai);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Periksa isian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!rentang.isEmpty() && JOptionPane.showConfirmDialog(this, "Nilai berikut di luar rentang yang lazim:\n\u2022 "
                + String.join("\n\u2022 ", rentang) + "\n\nTetap simpan?", "Periksa nilai", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        Date w = spWaktu.getDate();
        String tgl = fTgl.format(w), jam = fJam.format(w) + ":00";
        Map<String, String> cols = spec.keKolom(nilai);
        try {
            Connection k = ctx.koneksi();
            if (modeEdit) {
                PartografWebDao.ubahKala12(k, ctx.noRawat(), tgl, jam, ctx.nip(), cols);
            } else {
                if (adaNilaiPadaWaktu(w) && JOptionPane.showConfirmDialog(this,
                        spec.judul + " pada " + fTampil.format(w) + " sudah ada.\nTimpa dengan nilai baru?", "Konfirmasi",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                PartografWebDao.simpanKala12(k, ctx.noRawat(), tgl, jam, ctx.nip(), cols);
            }
            boolean edit = modeEdit;
            kosongForm();
            if (!edit) spWaktu.setDate(new Date(w.getTime() + 30L * 60000L));   // siap catat 30 menit berikutnya
            ctx.segarkan();
        } catch (Exception e) {
            System.out.println("Notif Simpan " + spec.judul + " : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyimpan : " + e.getMessage());
        }
    }

    private boolean adaNilaiPadaWaktu(Date w) {
        String tgl = fTgl.format(w), jam = fJam.format(w) + ":00";
        for (Map<String, Object> r : tampil) {
            if (tgl.equals(s(r.get("tgl"))) && jam.equals(s(r.get("jam")))) return true;
        }
        return false;
    }

    private void kosongForm() {
        modeEdit = false;
        btnSimpan.setText("Tambah");
        btnBatal.setText("Kosongkan");
        spWaktu.setEnabled(true);
        for (Isian i : spec.isian) {
            JComponent k = input.get(i.kunci);
            if (k instanceof JComboBox) ((JComboBox<?>) k).setSelectedIndex(0);
            else ((javax.swing.text.JTextComponent) k).setText("");
        }
        tabel.clearSelection();
        perbaruiMenit();
    }

    private void editTerpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih dulu baris yang mau diedit pada tabel.");
            return;
        }
        if (!ctx.bolehEdit()) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        Map<String, Object> b = tampil.get(tabel.convertRowIndexToModel(r));
        isiForm(spec.dariBaris(b));
        spWaktu.setDate((Date) b.get("tgl_jam"));
        spWaktu.setEnabled(false);   // waktu tidak dapat diubah (seperti web); untuk waktu lain gunakan Tambah
        modeEdit = true;
        btnSimpan.setText("Simpan Perubahan");
        btnBatal.setText("Batal Edit");
    }

    private void hapusTerpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih dulu baris yang mau dihapus pada tabel.");
            return;
        }
        if (!ctx.bolehEdit()) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        Map<String, Object> b = tampil.get(tabel.convertRowIndexToModel(r));
        Date w = (Date) b.get("tgl_jam");
        String peringatan = "";
        if (spec.tampilJamFase && tabel.convertRowIndexToModel(r) == 0 && ctx.baris().size() > 1) {
            peringatan = "\n\nPERHATIAN: ini TITIK AWAL grafik (garis waspada). Menghapusnya menggeser posisi SEMUA data di grafik.";
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus data " + spec.judul + " pada " + fTampil.format(w)
                + "?\n(Parameter lain pada jam yang sama tidak ikut terhapus.)" + peringatan, "Hapus", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            PartografWebDao.kosongkanKolom(ctx.koneksi(), ctx.noRawat(), s(b.get("tgl")), s(b.get("jam")), spec.kolomHapus);
            kosongForm();
            ctx.segarkan();
        } catch (Exception e) {
            System.out.println("Notif Hapus " + spec.judul + " : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menghapus : " + e.getMessage());
        }
    }

    // ================= daftar parameter (sama dengan tab di lembar1.php) =================
    private static Spec spec(String judul, String panduan, String[] ada, String[] hapus, Isian... isian) {
        Spec sp = new Spec() { };
        sp.judul = judul;
        sp.panduan = panduan;
        sp.kolomAda = ada;
        sp.kolomHapus = hapus;
        sp.isian = isian;
        return sp;
    }

    /** Semua parameter, urutan sama dengan tab web. */
    public static List<Spec> daftarParameter() {
        List<Spec> d = new ArrayList<>();
        d.add(spec("DJJ", "Denyut Jantung Janin dicatat <b>tiap 30 menit</b>. Normal <b>120 - 160</b> x/menit.",
                new String[]{"djj"}, new String[]{"djj"},
                Isian.angka("djj", "DJJ", "x/menit", "(60 - 200)", true, false, 60, 200)));
        d.add(spec("Air Ketuban", "Catat kondisi air ketuban setiap periksa dalam. Pilih satu kode.",
                new String[]{"air_ketuban"}, new String[]{"air_ketuban"},
                Isian.pilih("air_ketuban", "Kondisi", "", true,
                        new Opsi("", "-- Pilih --"),
                        new Opsi("U", "U - Selaput ketuban masih utuh (belum pecah)"),
                        new Opsi("J", "J - Sudah pecah, cairan jernih"),
                        new Opsi("M", "M - Cairan bercampur mekonium (hijau/kecoklatan)"),
                        new Opsi("D", "D - Cairan bercampur darah"),
                        new Opsi("K", "K - Tidak ada cairan / sudah kering"))));
        d.add(spec("Molase", "Penyusupan tulang kepala janin, dinilai saat periksa dalam.",
                new String[]{"moulage"}, new String[]{"moulage"},
                Isian.pilih("moulage", "Tingkat", "", true,
                        new Opsi("", "-- Pilih --"),
                        new Opsi("0", "0 - Tulang kepala terpisah"),
                        new Opsi("1", "1 - Bersentuhan"),
                        new Opsi("2", "2 - Tumpang tindih"),
                        new Opsi("3", "3 - Tidak dapat dipisahkan"))));
        d.add(spec("Suhu", "Suhu tubuh ibu dicatat <b>tiap 2 jam</b>. Suhu 37,5 &deg;C atau lebih ditandai merah di grafik.",
                new String[]{"suhu"}, new String[]{"suhu"},
                Isian.angka("suhu", "Suhu", "°C", "(35 - 42)", true, true, 35, 42)));
        d.add(spec("Oksitosin", "Isi bila ibu mendapat infus oksitosin: dosis dalam <b>U/L</b> dan kecepatan <b>tetes/menit</b>.",
                new String[]{"oksitosin"}, new String[]{"oksitosin", "oksitosin_tetes"},
                Isian.angka("oksitosin", "Dosis", "U/L", "", true, true, 0, 1000),
                Isian.angka("oksitosin_tetes", "Tetes per menit", "tetes/menit", "", true, false, 0, 200)));
        d.add(new Spec() {
            {
                judul = "Urine";
                panduan = "Pemeriksaan urine tiap 2 - 4 jam. Isi <b>minimal satu</b> dari protein, aseton, atau volume. "
                        + "Protein dan aseton diisi <b>+ / ++ / +++</b> atau <b>-</b> bila negatif; yang dikosongkan tersimpan sebagai \"-\".";
                kolomAda = new String[]{"volume_urin"};
                kolomHapus = new String[]{"protein_urin", "aseton", "volume_urin"};
                isian = new Isian[]{
                    Isian.teks("protein_urin", "Protein", "contoh: +, ++, +++", false, 10),
                    Isian.teks("aseton", "Aseton", "contoh: +, ++, +++", false, 10),
                    Isian.angka("volume_urin", "Volume", "ml", "", false, false, 0, 5000)};
            }

            @Override public Map<String, String> keKolom(Map<String, String> n) {
                Map<String, String> m = new LinkedHashMap<>();
                for (Map.Entry<String, String> e : n.entrySet()) m.put(e.getKey(), e.getValue().isEmpty() ? "-" : e.getValue());
                return m;
            }

            @Override public Map<String, String> dariBaris(Map<String, Object> r) {
                Map<String, String> m = new LinkedHashMap<>();
                for (Isian i : isian) {
                    String v = s(r.get(i.kunci));
                    m.put(i.kunci, v.equals("-") ? "" : v);
                }
                return m;
            }

            @Override public String validasi(Map<String, String> n) {
                if (n.get("protein_urin").isEmpty() && n.get("aseton").isEmpty() && n.get("volume_urin").isEmpty()) {
                    return "Isi minimal satu data (protein, aseton, atau volume).";
                }
                return null;
            }
        });
        d.add(spec("Obat & Cairan IV", "Catat obat atau cairan infus yang diberikan, beserta dosis / jumlahnya.",
                new String[]{"obat_lain"}, new String[]{"obat_lain", "cairan_iv"},
                Isian.teks("obat_lain", "Nama obat / cairan", "contoh: RL, antibiotik", true, 28),
                Isian.teks("cairan_iv", "Dosis / jumlah", "contoh: 500 ml, 1 gr", true, 18)));
        d.add(new Spec() {
            {
                judul = "Tensi & Nadi";
                panduan = "Nadi dicatat <b>tiap 30 menit</b>, tekanan darah <b>tiap 4 jam</b>. "
                        + "Nadi boleh diisi tanpa tekanan darah; bila tekanan darah diisi, sistole dan diastole harus keduanya.";
                kolomAda = new String[]{"tensi"};
                kolomHapus = new String[]{"tensi", "nadi"};
                isian = new Isian[]{
                    Isian.angka("sis", "Sistole", "mmHg", "(60 - 200)", false, false, 60, 200),
                    Isian.angka("dia", "Diastole", "mmHg", "(40 - 120)", false, false, 40, 120),
                    Isian.angka("nadi", "Nadi", "x/menit", "(40 - 140)", false, false, 40, 140)};
            }

            @Override public Map<String, String> keKolom(Map<String, String> n) {
                Map<String, String> m = new LinkedHashMap<>();
                m.put("tensi", n.get("sis").isEmpty() ? "0/0" : n.get("sis") + "/" + n.get("dia"));
                m.put("nadi", n.get("nadi").isEmpty() ? "0" : n.get("nadi"));
                return m;
            }

            @Override public Map<String, String> dariBaris(Map<String, Object> r) {
                Map<String, String> m = new LinkedHashMap<>();
                String[] p = s(r.get("tensi")).split("/");
                boolean ada = p.length == 2 && !p[0].equals("0");
                m.put("sis", ada ? p[0] : "");
                m.put("dia", ada ? p[1] : "");
                String nadi = s(r.get("nadi"));
                m.put("nadi", nadi.equals("0") ? "" : nadi);
                return m;
            }

            @Override public String validasi(Map<String, String> n) {
                boolean s1 = !n.get("sis").isEmpty(), d1 = !n.get("dia").isEmpty();
                if (s1 != d1) return "Sistole dan diastole harus diisi bersama-sama.";
                if (!s1 && n.get("nadi").isEmpty()) return "Isi minimal nadi atau tekanan darah.";
                return null;
            }
        });
        d.add(spec("Kontraksi", "Kontraksi uterus dalam <b>10 menit</b>: jumlahnya dan lama tiap kontraksi. "
                        + "Di grafik: &lt; 20 detik = titik, 20 - 40 detik = arsir, &gt; 40 detik = blok penuh.",
                new String[]{"kontraksi_freq"}, new String[]{"kontraksi_freq", "kontraksi_durasi"},
                Isian.angka("kontraksi_freq", "Jumlah kontraksi", "kali / 10 menit", "(0 - 5)", true, false, 0, 5),
                Isian.angka("kontraksi_durasi", "Lama kontraksi", "detik", "(0 - 120)", true, false, 0, 120)));
        Spec kemajuan = spec("Kemajuan Persalinan", "Hasil periksa dalam: <b>pembukaan serviks</b> (tanda X di grafik) dan <b>penurunan kepala</b> "
                        + "(tanda O). <b>Titik awal mengikuti garis waspada</b>: entri pertama menentukan posisi semua grafik "
                        + "(pembukaan 4 cm = jam 0, 5 cm = jam 1, ... 10 cm = jam 6). Posisi selanjutnya dihitung otomatis dari jam yang diisi.",
                new String[]{"pembukaan_serviks"}, new String[]{"pembukaan_serviks", "penurunan_kepala"},
                Isian.angka("pembukaan_serviks", "Pembukaan serviks", "cm", "(0 - 10)", true, false, 0, 10),
                Isian.angka("penurunan_kepala", "Penurunan kepala", "/ 5", "(0 - 5)  5 = masih tinggi, 0 = sudah di dasar panggul", true, false, 0, 5));
        kemajuan.tampilJamFase = true;
        d.add(kemajuan);
        d.add(spec("Catatan", "Catatan tambahan selama persalinan: tindakan, kondisi khusus, atau keterangan lain.",
                new String[]{"catatan_kala12"}, new String[]{"catatan_kala12"},
                Isian.area("catatan_kala12", "Isi catatan", "", true, 4)));
        return d;
    }
}
