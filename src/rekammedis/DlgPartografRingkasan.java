package rekammedis;

import fungsi.akses;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Dialog ringkasan Partograf, dibuka dari menu utama (frmUtama).
 * Saat dibuka, langsung menampilkan daftar pasien yang sudah diinput
 * partografnya pada rentang tanggal terpilih (default hari ini s.d hari
 * ini). Rentang tanggal bisa diganti untuk melihat riwayat hari lain
 * (sama seperti filter tanggal di form-form lain), atau cari langsung
 * per No. Rawat / No. RM / Nama pasien (lintas tanggal).
 * Data lengkap/entri tetap dilakukan di Web Partograf (lembar1.php /
 * lembar2.php) via HelperPartograf.
 */
public class DlgPartografRingkasan extends JDialog {

    private final Connection koneksi = koneksiDB.condb();
    private static final SimpleDateFormat DB_FMT = new SimpleDateFormat("yyyy-MM-dd");

    private widget.Tanggal DTPCari1, DTPCari2;
    private JButton btnTampilkan;
    private JTextField txtCari;
    private JButton btnCari, btnLembar1, btnLembar2, btnTutup;
    private JTable tblHasil;
    private DefaultTableModel modelHasil;
    private JLabel lblStatus;
    private JLabel lblTanggal, lblJam, lblPembukaan, lblDjj, lblTensi, lblPetugas, lblJumlahObservasi, lblCatatanPersalinan;
    private String noRawatTerpilih = "";

    public DlgPartografRingkasan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("Partograf - Daftar & Ringkasan Data");
        initComponents();
        setSize(860, 520);
        setLocationRelativeTo(parent);
        tampilkanRentang(DTPCari1.getDate(), DTPCari2.getDate());
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        JPanel panelAtas = new JPanel();
        panelAtas.setLayout(new javax.swing.BoxLayout(panelAtas, javax.swing.BoxLayout.Y_AXIS));
        panelAtas.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        baris1.add(new JLabel("Tanggal :"));
        DTPCari1 = new widget.Tanggal();
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setDate(new Date());
        DTPCari1.setPreferredSize(new java.awt.Dimension(110, 23));
        baris1.add(DTPCari1);
        baris1.add(new JLabel("s.d"));
        DTPCari2 = new widget.Tanggal();
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setDate(new Date());
        DTPCari2.setPreferredSize(new java.awt.Dimension(110, 23));
        baris1.add(DTPCari2);
        btnTampilkan = new JButton("Tampilkan");
        baris1.add(btnTampilkan);
        lblStatus = new JLabel(" ");
        baris1.add(javax.swing.Box.createHorizontalStrut(15));
        baris1.add(lblStatus);
        panelAtas.add(baris1);

        JPanel baris2 = new JPanel(new BorderLayout(5, 2));
        baris2.add(new JLabel("Cari (semua tanggal) No. Rawat / No. RM / Nama Pasien :"), BorderLayout.WEST);
        txtCari = new widget.TextBox();
        baris2.add(txtCari, BorderLayout.CENTER);
        btnCari = new JButton("Cari");
        baris2.add(btnCari, BorderLayout.EAST);
        panelAtas.add(baris2);

        add(panelAtas, BorderLayout.NORTH);

        modelHasil = new DefaultTableModel(new Object[]{"No. Rawat", "No. RM", "Nama Pasien", "Jam", "Pembukaan", "DJJ", "Tensi", "Petugas", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblHasil = new JTable(modelHasil);
        tblHasil.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tblHasil);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Pasien"));

        JPanel panelRingkasan = new JPanel(new GridLayout(0, 2, 4, 4));
        panelRingkasan.setBorder(BorderFactory.createTitledBorder("Ringkasan Partograf Terbaru (Keseluruhan)"));
        lblTanggal = new JLabel("-");
        lblJam = new JLabel("-");
        lblPembukaan = new JLabel("-");
        lblDjj = new JLabel("-");
        lblTensi = new JLabel("-");
        lblPetugas = new JLabel("-");
        lblJumlahObservasi = new JLabel("-");
        lblCatatanPersalinan = new JLabel("-");
        panelRingkasan.add(new JLabel("Tanggal"));
        panelRingkasan.add(lblTanggal);
        panelRingkasan.add(new JLabel("Jam"));
        panelRingkasan.add(lblJam);
        panelRingkasan.add(new JLabel("Pembukaan Serviks"));
        panelRingkasan.add(lblPembukaan);
        panelRingkasan.add(new JLabel("DJJ"));
        panelRingkasan.add(lblDjj);
        panelRingkasan.add(new JLabel("Tensi"));
        panelRingkasan.add(lblTensi);
        panelRingkasan.add(new JLabel("Petugas"));
        panelRingkasan.add(lblPetugas);
        panelRingkasan.add(new JLabel("Jumlah Observasi"));
        panelRingkasan.add(lblJumlahObservasi);
        panelRingkasan.add(new JLabel("Catatan Persalinan (Lembar 2)"));
        panelRingkasan.add(lblCatatanPersalinan);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll, panelRingkasan);
        split.setResizeWeight(0.65);
        add(split, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnLembar1 = new JButton("Buka Lembar 1 (Grafik)");
        btnLembar2 = new JButton("Buka Lembar 2 (Catatan Persalinan)");
        btnTutup = new JButton("Tutup");
        btnLembar1.setEnabled(false);
        btnLembar2.setEnabled(false);
        panelTombol.add(btnLembar1);
        panelTombol.add(btnLembar2);
        panelTombol.add(btnTutup);
        add(panelTombol, BorderLayout.SOUTH);

        btnTampilkan.addActionListener(e -> tampilkanRentang(DTPCari1.getDate(), DTPCari2.getDate()));
        btnCari.addActionListener(e -> cariPasien());
        txtCari.addActionListener(e -> cariPasien());
        tblHasil.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHasil.getSelectedRow() >= 0) {
                tampilkanRingkasan();
            }
        });
        btnLembar1.addActionListener(e -> {
            if (!noRawatTerpilih.isEmpty()) {
                HelperPartograf.bukaLembar1(noRawatTerpilih, akses.getkode());
            }
        });
        btnLembar2.addActionListener(e -> {
            if (!noRawatTerpilih.isEmpty()) {
                HelperPartograf.bukaLembar2(noRawatTerpilih, akses.getkode());
            }
        });
        btnTutup.addActionListener(e -> dispose());
    }

    /**
     * Tampilkan daftar pasien yang sudah punya data partograf (identitas
     * dan/atau observasi kala I-II) pada rentang tanggal tertentu. Untuk
     * setiap pasien, ambil observasi paling akhir DI DALAM rentang itu.
     */
    private void tampilkanRentang(Date awal, Date akhir) {
        if (awal == null || akhir == null) {
            JOptionPane.showMessageDialog(this, "Tanggal tidak valid.");
            return;
        }
        if (awal.after(akhir)) {
            Date tmp = awal;
            awal = akhir;
            akhir = tmp;
        }
        String awalDb = DB_FMT.format(awal);
        String akhirDb = DB_FMT.format(akhir);

        modelHasil.setColumnIdentifiers(new Object[]{"No. Rawat", "No. RM", "Nama Pasien", "Tanggal", "Jam", "Pembukaan", "DJJ", "Tensi", "Petugas", "Status"});
        modelHasil.setRowCount(0);
        btnLembar1.setEnabled(false);
        btnLembar2.setEnabled(false);
        noRawatTerpilih = "";
        kosongkanRingkasan();
        try {
            String sqlPasien =
                "SELECT DISTINCT x.no_rawat, r.no_rkm_medis, p.nm_pasien "
                + "FROM ("
                + "    SELECT no_rawat FROM partograf_identitas WHERE tanggal BETWEEN ? AND ? "
                + "    UNION "
                + "    SELECT no_rawat FROM partograf_kala12 WHERE tgl_perawatan BETWEEN ? AND ? "
                + ") x "
                + "INNER JOIN reg_periksa r ON x.no_rawat = r.no_rawat "
                + "INNER JOIN pasien p ON r.no_rkm_medis = p.no_rkm_medis";
            PreparedStatement psPasien = koneksi.prepareStatement(sqlPasien);
            psPasien.setString(1, awalDb);
            psPasien.setString(2, akhirDb);
            psPasien.setString(3, awalDb);
            psPasien.setString(4, akhirDb);
            ResultSet rsPasien = psPasien.executeQuery();
            while (rsPasien.next()) {
                String noRawat = rsPasien.getString("no_rawat");
                Object[] baris = ambilObservasiTerakhirDalamRentang(noRawat, awalDb, akhirDb);
                modelHasil.addRow(new Object[]{
                    noRawat,
                    rsPasien.getString("no_rkm_medis"),
                    rsPasien.getString("nm_pasien"),
                    baris[0], baris[1], baris[2], baris[3], baris[4], baris[5], baris[6]
                });
            }
            rsPasien.close();
            psPasien.close();
            lblStatus.setText(modelHasil.getRowCount() + " pasien pada " + HelperPartograf.formatTglTampil(awal) + " s.d " + HelperPartograf.formatTglTampil(akhir));
        } catch (Exception e) {
            lblStatus.setText(" ");
            JOptionPane.showMessageDialog(this, "Gagal mengambil data rentang tanggal ini:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Ambil satu baris observasi kala I-II paling akhir milik satu pasien
     * di dalam rentang tanggal; jika belum ada observasi, jatuh ke data
     * identitas (lembar 1) paling akhir di rentang yang sama.
     * @return Object[]{tanggal, jam, pembukaan, djj, tensi, petugas, status}
     */
    private Object[] ambilObservasiTerakhirDalamRentang(String noRawat, String awalDb, String akhirDb) {
        try {
            PreparedStatement ps = koneksi.prepareStatement(
                "SELECT pk.tgl_perawatan, pk.jam_rawat, pk.pembukaan_serviks, pk.djj, pk.tensi, "
                + "COALESCE(pt.nama, pk.nip) AS nama_petugas "
                + "FROM partograf_kala12 pk "
                + "LEFT JOIN petugas pt ON pk.nip = pt.nip "
                + "WHERE pk.no_rawat = ? AND pk.tgl_perawatan BETWEEN ? AND ? "
                + "ORDER BY pk.tgl_perawatan DESC, pk.jam_rawat DESC LIMIT 1");
            ps.setString(1, noRawat);
            ps.setString(2, awalDb);
            ps.setString(3, akhirDb);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Object[] hasil = new Object[]{
                    HelperPartograf.dbTglKeTampil(rs.getString("tgl_perawatan")),
                    HelperPartograf.safe(rs.getString("jam_rawat")),
                    HelperPartograf.safe(rs.getString("pembukaan_serviks")) + " cm",
                    HelperPartograf.safe(rs.getString("djj")) + " bpm",
                    HelperPartograf.safe(rs.getString("tensi")),
                    HelperPartograf.safe(rs.getString("nama_petugas")),
                    "Observasi"
                };
                rs.close();
                ps.close();
                return hasil;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.out.println("ambilObservasiTerakhirDalamRentang(kala12): " + e.getMessage());
        }

        try {
            PreparedStatement ps = koneksi.prepareStatement(
                "SELECT pi.tanggal, pi.jam, COALESCE(pt.nama, pi.nip) AS nama_petugas "
                + "FROM partograf_identitas pi "
                + "LEFT JOIN petugas pt ON pi.nip = pt.nip "
                + "WHERE pi.no_rawat = ? AND pi.tanggal BETWEEN ? AND ? "
                + "ORDER BY pi.tanggal DESC, pi.jam DESC LIMIT 1");
            ps.setString(1, noRawat);
            ps.setString(2, awalDb);
            ps.setString(3, akhirDb);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Object[] hasil = new Object[]{
                    HelperPartograf.dbTglKeTampil(rs.getString("tanggal")),
                    HelperPartograf.safe(rs.getString("jam")),
                    "-", "-", "-",
                    HelperPartograf.safe(rs.getString("nama_petugas")),
                    "Identitas saja"
                };
                rs.close();
                ps.close();
                return hasil;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.out.println("ambilObservasiTerakhirDalamRentang(identitas): " + e.getMessage());
        }
        return new Object[]{"-", "-", "-", "-", "-", "-", "-"};
    }

    /**
     * Cari pasien lintas tanggal berdasarkan No. Rawat / No. RM / Nama.
     * Berguna saat pasien tidak ditemukan pada tanggal yang sedang dilihat.
     */
    private void cariPasien() {
        String kata = txtCari.getText().trim();
        if (kata.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan No. Rawat, No. RM, atau Nama Pasien terlebih dahulu.");
            return;
        }
        modelHasil.setColumnIdentifiers(new Object[]{"No. Rawat", "No. RM", "Nama Pasien", "Tgl Registrasi", "Status Partograf"});
        modelHasil.setRowCount(0);
        btnLembar1.setEnabled(false);
        btnLembar2.setEnabled(false);
        noRawatTerpilih = "";
        kosongkanRingkasan();
        try {
            String sql = "SELECT r.no_rawat, r.no_rkm_medis, p.nm_pasien, r.tgl_registrasi "
                    + "FROM reg_periksa r "
                    + "INNER JOIN pasien p ON r.no_rkm_medis = p.no_rkm_medis "
                    + "WHERE r.no_rawat LIKE ? OR r.no_rkm_medis LIKE ? OR p.nm_pasien LIKE ? "
                    + "ORDER BY r.tgl_registrasi DESC LIMIT 50";
            PreparedStatement ps = koneksi.prepareStatement(sql);
            String like = "%" + kata + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String noRawat = rs.getString("no_rawat");
                boolean adaData = HelperPartograf.sudahAdaData(koneksi, noRawat) || HelperPartograf.jumlahObservasi(koneksi, noRawat) > 0;
                modelHasil.addRow(new Object[]{
                    noRawat,
                    rs.getString("no_rkm_medis"),
                    rs.getString("nm_pasien"),
                    rs.getString("tgl_registrasi"),
                    adaData ? "Ada data partograf" : "Belum ada data"
                });
            }
            rs.close();
            ps.close();
            lblStatus.setText(modelHasil.getRowCount() + " hasil pencarian \"" + kata + "\"");
            if (modelHasil.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Pasien tidak ditemukan untuk kata kunci tersebut.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari data:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanRingkasan() {
        int row = tblHasil.getSelectedRow();
        if (row < 0) {
            return;
        }
        noRawatTerpilih = modelHasil.getValueAt(row, 0).toString();
        btnLembar1.setEnabled(true);
        btnLembar2.setEnabled(true);

        String[] ringkasan = HelperPartograf.getRingkasanTerakhir(koneksi, noRawatTerpilih);
        if (ringkasan != null) {
            lblTanggal.setText(HelperPartograf.dbTglKeTampil(ringkasan[0]));
            lblJam.setText(HelperPartograf.safe(ringkasan[1]));
            lblPembukaan.setText(HelperPartograf.safe(ringkasan[2]) + " cm");
            lblDjj.setText(HelperPartograf.safe(ringkasan[3]) + " bpm");
            lblTensi.setText(HelperPartograf.safe(ringkasan[4]));
            lblPetugas.setText(HelperPartograf.safe(ringkasan[5]));
        } else {
            lblTanggal.setText("-");
            lblJam.setText("-");
            lblPembukaan.setText("-");
            lblDjj.setText("-");
            lblTensi.setText("-");
            lblPetugas.setText("Belum ada data observasi");
        }
        int jumlah = HelperPartograf.jumlahObservasi(koneksi, noRawatTerpilih);
        lblJumlahObservasi.setText(jumlah + " observasi tersimpan");
        boolean adaCatatan = HelperPartograf.sudahAdaCatatanPersalinan(koneksi, noRawatTerpilih);
        lblCatatanPersalinan.setText(adaCatatan ? "Sudah diisi" : "Belum diisi");
    }

    private void kosongkanRingkasan() {
        lblTanggal.setText("-");
        lblJam.setText("-");
        lblPembukaan.setText("-");
        lblDjj.setText("-");
        lblTensi.setText("-");
        lblPetugas.setText("-");
        lblJumlahObservasi.setText("-");
        lblCatatanPersalinan.setText("-");
    }
}
