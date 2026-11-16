package rekammedis;

import fungsi.akses;
import fungsi.koneksiDB;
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
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/**
 * Partograf WHO versi Java yang memakai TABEL WEB (partograf_identitas, partograf_kala12,
 * partograf_catatan_persalinan, partograf_observasi_kala4) tanpa perubahan database.
 * Dipakai untuk uji lewat menu terpisah "Partograf Java (Uji)".
 *
 * Alur mengikuti web: 1) isi Waktu Mulai, 2) catat observasi per parameter (DJJ, Ketuban, ...) lalu lihat grafik,
 * 3) Catatan Persalinan (Lembar 2). Aturan data = webapps/partograf/lembar1.php + partograf_api.php.
 */
public final class RMPartografWeb extends JDialog implements PanelParameterWeb.Konteks {

    private final Connection koneksi = koneksiDB.condb();
    private final SimpleDateFormat fTgl = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat fJam = new SimpleDateFormat("HH:mm");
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

    private final JLabel lblPasien = new JLabel(" ");
    private final JLabel lblStatus = new JLabel(" ");
    private final JTabbedPane tab = new widget.TabPane();
    private final JTabbedPane tabParameter = new widget.TabPane();
    private final List<PanelParameterWeb> panelParameter = new ArrayList<>();
    private final PanelCatatanPersalinanWeb panelCatatan = new PanelCatatanPersalinanWeb();

    // tab 1: identitas / waktu mulai
    private final widget.Tanggal spMulai = spinner();
    private final JCheckBox ckKetuban = cek("Ketuban pecah sejak");
    private final widget.Tanggal spKetuban = spinner();
    private final JCheckBox ckMulas = cek("Mulas sejak");
    private final widget.Tanggal spMulas = spinner();
    private final JTextField tfKet = new widget.TextBox(34);
    private final JButton btnSimpanIdentitas = PanelParameterWeb.tombol("Simpan Waktu Mulai", "/picture/save-16x16.png");

    // ringkasan semua data
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Waktu", "Menit", "DJJ", "Ketuban", "Molase",
        "Pembukaan", "Turun", "Kontraksi", "Nadi", "TD", "Suhu", "Oks U/L", "Tetes", "U.Prot", "U.Aseton", "U.Vol", "Obat", "Dosis/IV",
        "Catatan", "Petugas", "ID"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = buatTabel(model);
    private final PanelGrafik panelGrafik = new PanelGrafik();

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
        internalFrame1.setLayout(new BorderLayout(4, 4));
        getContentPane().add(internalFrame1, BorderLayout.CENTER);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(widget.TemaKhanza.BIRU_MUDA);
        lblPasien.setForeground(widget.TemaKhanza.TEKS);
        lblPasien.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblPasien.setBorder(BorderFactory.createEmptyBorder(6, 10, 2, 10));
        lblStatus.setForeground(widget.TemaKhanza.AKSEN);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(0, 10, 6, 10));
        atas.add(lblPasien, BorderLayout.NORTH);
        atas.add(lblStatus, BorderLayout.SOUTH);
        internalFrame1.add(atas, BorderLayout.PAGE_START);

        tab.addTab("1. Waktu Mulai Observasi", buatTabIdentitas());
        tab.addTab("2. Catat Observasi & Grafik", buatTabObservasi());
        tab.addTab("3. Catatan Persalinan (Lembar 2)", panelCatatan);
        internalFrame1.add(tab, BorderLayout.CENTER);

        widget.panelisi bawah = new widget.panelisi();
        bawah.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton btnCetak = PanelParameterWeb.tombol("Cetak", "/picture/b_print.png");
        btnCetak.addActionListener(e -> cetak());
        JButton keluar = PanelParameterWeb.tombol("Keluar", "/picture/exit.png");
        keluar.addActionListener(e -> dispose());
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
        setSize(1180, 720);
    }

    // ================= UI =================
    private static JLabel bold(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Tahoma", Font.BOLD, 12));
        return l;
    }

    private JPanel buatTabIdentitas() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 5, 6, 5);
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        JLabel panduan = new JLabel("<html><b>Langkah pertama.</b> Isi waktu pasien mulai diobservasi (fase aktif, pembukaan &ge; 4 cm), "
                + "lalu klik <b>Simpan Waktu Mulai</b>. Waktu ini menjadi <b>titik 0</b> pada grafik; setelah itu catat observasi di tab 2.</html>");
        panduan.setOpaque(true);
        panduan.setBackground(widget.TemaKhanza.BIRU_MUDA);
        panduan.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        c.gridx = 0; c.gridy = y++; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL; p.add(panduan, c);
        c.fill = GridBagConstraints.NONE; c.gridwidth = 1;
        c.gridx = 0; c.gridy = y; p.add(bold("Tanggal & jam mulai observasi *"), c);
        c.gridx = 1; p.add(spMulai, c);
        y++;
        c.gridx = 0; c.gridy = y; p.add(ckKetuban, c);
        c.gridx = 1; p.add(spKetuban, c);
        y++;
        c.gridx = 0; c.gridy = y; p.add(ckMulas, c);
        c.gridx = 1; p.add(spMulas, c);
        y++;
        c.gridx = 0; c.gridy = y; p.add(bold("Keterangan tambahan"), c);
        c.gridx = 1; p.add(tfKet, c);
        y++;
        c.gridx = 1; c.gridy = y; p.add(btnSimpanIdentitas, c);
        y++;
        JLabel info = new JLabel("<html>Centang <i>Ketuban pecah</i> / <i>Mulas</i> hanya bila diketahui. "
                + "Data disimpan pada partograf_identitas (satu baris per No.Rawat), sama dengan web.</html>");
        info.setForeground(new Color(110, 110, 110));
        c.gridx = 0; c.gridy = y; c.gridwidth = 2; p.add(info, c);
        c.gridy = y + 1; c.weighty = 1; c.fill = GridBagConstraints.VERTICAL; p.add(new JPanel(), c);
        return p;
    }

    private JPanel buatTabObservasi() {
        for (PanelParameterWeb.Spec sp : PanelParameterWeb.daftarParameter()) {
            PanelParameterWeb pp = new PanelParameterWeb(this, sp);
            panelParameter.add(pp);
            tabParameter.addTab(sp.judul.replace("Kemajuan Persalinan", "Kemajuan").replace("Obat & Cairan IV", "Obat & IV"), pp);
        }
        // tab terakhir: grafik & ringkasan semua data
        widget.ScrollPane st = new widget.ScrollPane();
        st.setViewportView(tabel);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar = {105, 45, 40, 50, 45, 65, 45, 65, 40, 60, 40, 55, 45, 50, 60, 50, 90, 80, 120, 110, 0};
        for (int i = 0; i < lebar.length; i++) {
            if (lebar[i] == 0) {
                tabel.getColumnModel().getColumn(i).setMinWidth(0);
                tabel.getColumnModel().getColumn(i).setMaxWidth(0);
            } else {
                tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
            }
        }
        JSplitPane gr = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelGrafik, st);
        gr.setResizeWeight(0.8);
        gr.setDividerSize(6);
        JLabel tip = new JLabel("  Klik kolom waktu pada grafik atau baris tabel untuk menandai observasi.");
        tip.setForeground(new Color(110, 110, 110));
        JPanel pg = new JPanel(new BorderLayout());
        pg.add(tip, BorderLayout.NORTH);
        pg.add(gr, BorderLayout.CENTER);
        tabParameter.addTab("Grafik & Ringkasan", pg);

        JPanel p = new JPanel(new BorderLayout());
        p.add(tabParameter, BorderLayout.CENTER);
        return p;
    }

    // ================= Panel grafik =================
    private final class PanelGrafik extends JPanel {
        PanelGrafik() {
            setBackground(Color.WHITE);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    double s = skala();
                    String id = PartografWebGrafik.idPadaTitik(dataGrafik, (e.getX() - geserX()) / s, e.getY() / s);
                    if (id != null) pilihBarisId(id);
                }
            });
        }

        double skala() {
            return Math.max(0.3, Math.min((getWidth() - 4) / (double) PartografWebGrafik.W, (getHeight() - 4) / (double) PartografWebGrafik.H));
        }

        double geserX() { return Math.max(0, (getWidth() - PartografWebGrafik.W * skala()) / 2); }

        @Override protected void paintComponent(java.awt.Graphics g0) {
            super.paintComponent(g0);
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            double s = skala();
            g.translate(geserX(), 2);
            g.scale(s, s);
            PartografWebGrafik.lukis(g, dataGrafik, true, idSorot);
            g.dispose();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(300, 420); }
    }

    // ================= Konteks untuk PanelParameterWeb =================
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
        tab.setSelectedIndex(identitas != null || !baris.isEmpty() ? 1 : 0);
    }

    private void muatSemua() {
        try {
            PartografWebDao.Pasien p = PartografWebDao.pasien(koneksi, noRawat);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Pasien tidak ditemukan untuk No.Rawat " + noRawat);
                return;
            }
            String namaPetugas = PartografWebDao.namaPetugas(koneksi, nip);
            lblPasien.setText("No.Rawat: " + noRawat + "   Pasien: " + p.nama + "   Umur: " + p.umur + " th   Tgl.Lahir: " + p.tglLahir
                    + "   Petugas: " + nip + (namaPetugas.isEmpty() ? "" : " - " + namaPetugas));
            identitas = PartografWebDao.identitas(koneksi, noRawat);
            baris = PartografWebDao.kala12(koneksi, noRawat);
            pemilikOk = PartografWebDao.bolehEdit(identitas, nip);
            terapkanStatus();
            isiIdentitas();
            isiTabel();
            hitungGrafik();
            for (PanelParameterWeb pp : panelParameter) pp.segarkan();
        } catch (Exception e) {
            System.out.println("Notif Partograf Web : " + e);
            JOptionPane.showMessageDialog(this, "Gagal memuat data partograf : " + e.getMessage());
        }
    }

    private void terapkanStatus() {
        btnSimpanIdentitas.setEnabled(boleh && pemilikOk);
        if (!boleh) lblStatus.setText("Anda tidak memiliki hak akses partograf. Mode lihat saja.");
        else if (!pemilikOk) lblStatus.setText("Hanya " + PartografWebDao.namaPetugas(koneksi, identitas.nip) + " (" + identitas.nip
                + ") yang dapat mengedit data ini. Mode lihat saja.");
        else lblStatus.setText(baris.isEmpty() ? " " : baris.size() + " waktu observasi dimuat dari database");
    }

    private void isiIdentitas() throws Exception {
        if (identitas != null) {
            spMulai.setDate(Timestamp(identitas.waktuMulai()));
            setWaktu(spKetuban, ckKetuban, identitas.ketubanPecah);
            setWaktu(spMulas, ckMulas, identitas.mulesSejak);
            tfKet.setText(identitas.catatan);
        } else {
            // bawaan web: tanggal & jam registrasi pasien
            String reg = new fungsi.sekuel().cariIsi("select concat(tgl_registrasi,' ',jam_reg) from reg_periksa where no_rawat=?", noRawat);
            spMulai.setDate(reg != null && reg.length() >= 16 ? Timestamp(reg) : new Date());
            setWaktu(spKetuban, ckKetuban, "");
            setWaktu(spMulas, ckMulas, "");
            tfKet.setText("");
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
        if (dataGrafik.jamTerakhir() > 16) {
            lblStatus.setText(lblStatus.getText() + "   | Ada observasi setelah jam ke-16 (tidak tergambar pada grafik).");
        }
    }

    private static String v(Map<String, Object> r, String k) {
        Object o = r.get(k);
        return o == null ? "" : o.toString();
    }

    private void isiTabel() {
        model.setRowCount(0);
        Date mulai = PartografWebDao.waktuMulai(identitas, baris);
        for (Map<String, Object> r : baris) {
            Date w = (Date) r.get("tgl_jam");
            long menit = PartografWebGrafik.menit(PartografWebGrafik.acuan(mulai, baris), w);
            String freq = v(r, "kontraksi_freq");
            String pemb = v(r, "pembukaan_serviks");
            String td = v(r, "tensi");
            model.addRow(new Object[]{fTampil.format(w), menit, v(r, "djj"), v(r, "air_ketuban"), v(r, "moulage"),
                pemb, pemb.isEmpty() ? "" : v(r, "penurunan_kepala"),
                freq.isEmpty() ? "" : freq + "x" + v(r, "kontraksi_durasi") + "dtk",
                v(r, "nadi").equals("0") ? "" : v(r, "nadi"), td.equals("0/0") ? "" : td, v(r, "suhu"), v(r, "oksitosin"), v(r, "oksitosin_tetes"),
                v(r, "protein_urin"), v(r, "aseton"), v(r, "volume_urin"), v(r, "obat_lain"), v(r, "cairan_iv"),
                v(r, "catatan_kala12"), v(r, "nama_petugas"), v(r, "id")});
        }
    }

    private void pilihBarisId(String id) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (id.equals(String.valueOf(model.getValueAt(i, model.getColumnCount() - 1)))) {
                tabel.setRowSelectionInterval(i, i);
                tabel.scrollRectToVisible(tabel.getCellRect(i, 0, true));
                return;
            }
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
            lblStatus.setText("Waktu mulai observasi tersimpan. Lanjut catat observasi di tab 2.");
            tab.setSelectedIndex(1);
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
