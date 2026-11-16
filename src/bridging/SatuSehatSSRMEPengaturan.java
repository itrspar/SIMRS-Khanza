package bridging;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * [juli] Pengaturan SSRME khusus Admin Utama: hak akses per user (meminta persetujuan / membuka RME
 * Nasional) dan log permintaan + penghapusan log lama.
 */
public class SatuSehatSSRMEPengaturan extends JDialog {

    private final DefaultTableModel modelHak = new DefaultTableModel(
            new Object[]{"User", "Nama", "Minta persetujuan", "Buka RME Nasional"}, 0) {
        @Override
        public Class<?> getColumnClass(int c) {
            return c >= 2 ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c >= 2;
        }
    };
    private final DefaultTableModel modelLog = new DefaultTableModel(
            new Object[]{"Waktu", "No. Rawat", "No. RM", "Jenis", "Petugas", "Hasil", "Keterangan", "ID permintaan"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JLabel infoLog = new JLabel(" ");
    private final JTable tabelHak = new JTable(modelHak);
    private final javax.swing.table.TableRowSorter<DefaultTableModel> sorterHak = new javax.swing.table.TableRowSorter<DefaultTableModel>(modelHak);
    private final javax.swing.JTextField cariHak = new widget.TextBox(22);

    public SatuSehatSSRMEPengaturan(Window owner) {
        super(owner, "Pengaturan SATUSEHAT Rekam Medis", ModalityType.APPLICATION_MODAL);
        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Hak akses", panelHak());
        tab.addTab("Log permintaan", panelLog());
        getContentPane().add(tab);
        setSize(860, 520);
        setLocationRelativeTo(owner);
        muatHak();
        muatLog();
    }

    private JPanel panelHak() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel ket = new JLabel("<html>Centang hak tiap user. <b>Minta persetujuan</b>: admisi/perawat/poli. "
                + "<b>Buka RME Nasional</b>: dokter. Tanpa centang = tidak berhak. Admin Utama selalu berhak.</html>");
        JTable t = tabelHak;
        t.setRowHeight(24);
        t.setRowSorter(sorterHak);
        t.getColumnModel().getColumn(0).setPreferredWidth(110);
        t.getColumnModel().getColumn(1).setPreferredWidth(300);

        // Pencarian: kata kunci dicocokkan ke kode user dan nama (tanpa peduli huruf besar/kecil)
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        baris.add(new JLabel("Cari user/nama:"));
        baris.add(cariHak);
        JButton hapusCari = new JButton("Bersihkan");
        hapusCari.addActionListener(e -> cariHak.setText(""));
        baris.add(hapusCari);
        cariHak.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { saring(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { saring(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { saring(); }
        });
        JPanel atas = new JPanel(new BorderLayout(0, 6));
        atas.add(ket, BorderLayout.NORTH);
        atas.add(baris, BorderLayout.SOUTH);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton semuaMinta = new JButton("Yang tampil: boleh minta persetujuan");
        JButton semuaBuka = new JButton("Yang tampil: boleh buka RME");
        JButton kosong = new JButton("Yang tampil: kosongkan");
        JButton simpan = new JButton("Simpan");
        semuaMinta.addActionListener(e -> isiKolom(2, true));
        semuaBuka.addActionListener(e -> isiKolom(3, true));
        kosong.addActionListener(e -> {
            isiKolom(2, false);
            isiKolom(3, false);
        });
        simpan.addActionListener(e -> simpanHak());
        aksi.add(semuaMinta);
        aksi.add(semuaBuka);
        aksi.add(kosong);
        aksi.add(simpan);
        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(aksi, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelLog() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTable t = new JTable(modelLog);
        t.setRowHeight(22);
        int[] lebar = {130, 120, 80, 130, 80, 70, 280, 150};
        for (int i = 0; i < lebar.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton muat = new JButton("Muat ulang");
        JSpinner hari = new JSpinner(new SpinnerNumberModel(SatuSehatSSRMEData.lamaSimpanHari(), 7, 3650, 1));
        JButton hapus = new JButton("Hapus log lebih tua dari (hari):");
        muat.addActionListener(e -> muatLog());
        hapus.addActionListener(e -> {
            int n = (Integer) hari.getValue();
            if (JOptionPane.showConfirmDialog(this, "Hapus semua log SSRME yang lebih tua dari " + n + " hari?",
                    "Hapus log lama", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                int terhapus = SatuSehatSSRMEData.bersihkan(n);
                infoLog.setText(terhapus < 0 ? "Gagal menghapus log." : terhapus + " baris log dihapus.");
                muatLog();
            }
        });
        aksi.add(muat);
        aksi.add(hapus);
        aksi.add(hari);
        infoLog.setFont(new Font("Tahoma", Font.PLAIN, 11));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(aksi, BorderLayout.NORTH);
        bawah.add(infoLog, BorderLayout.SOUTH);
        JLabel ket = new JLabel("<html>200 log terbaru. Log dihapus otomatis sesudah " + SatuSehatSSRMEData.lamaSimpanHari()
                + " hari (property SSRMELOGHARI di setting/database.xml). Log tidak menyimpan token maupun tautan.</html>");
        p.add(ket, BorderLayout.NORTH);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private void saring() {
        String k = cariHak.getText().trim();
        sorterHak.setRowFilter(k.isEmpty() ? null
                : javax.swing.RowFilter.<DefaultTableModel, Integer>regexFilter("(?i)" + java.util.regex.Pattern.quote(k), 0, 1));
    }

    /** Hanya baris yang tampil (hasil pencarian) yang diubah, agar bisa dipakai per kelompok user. */
    private void isiKolom(int kolom, boolean nilai) {
        for (int i = 0; i < tabelHak.getRowCount(); i++) {
            modelHak.setValueAt(nilai, tabelHak.convertRowIndexToModel(i), kolom);
        }
    }

    private void muatHak() {
        modelHak.setRowCount(0);
        for (SatuSehatSSRMEData.HakUser u : SatuSehatSSRMEData.daftarHak()) {
            modelHak.addRow(new Object[]{u.kode, u.nama, u.minta, u.buka});
        }
    }

    private void simpanHak() {
        List<SatuSehatSSRMEData.HakUser> daftar = new java.util.ArrayList<SatuSehatSSRMEData.HakUser>();
        for (int i = 0; i < modelHak.getRowCount(); i++) {
            SatuSehatSSRMEData.HakUser u = new SatuSehatSSRMEData.HakUser();
            u.kode = String.valueOf(modelHak.getValueAt(i, 0));
            u.nama = String.valueOf(modelHak.getValueAt(i, 1));
            u.minta = Boolean.TRUE.equals(modelHak.getValueAt(i, 2));
            u.buka = Boolean.TRUE.equals(modelHak.getValueAt(i, 3));
            daftar.add(u);
        }
        boolean ok = SatuSehatSSRMEData.simpanHak(daftar);
        JOptionPane.showMessageDialog(this, ok ? "Hak akses SSRME tersimpan." : "Gagal menyimpan hak akses.",
                "Pengaturan SSRME", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void muatLog() {
        modelLog.setRowCount(0);
        for (SatuSehatSSRMEData.BarisLog b : SatuSehatSSRMEData.logTerbaru(200)) {
            modelLog.addRow(new Object[]{b.waktu, b.noRawat, b.noRm, b.jenis, b.petugas, b.hasil, b.pesan, b.requestId});
        }
    }
}
