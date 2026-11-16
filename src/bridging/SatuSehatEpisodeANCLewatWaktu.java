/*
  Daftar episode ANC yang masih terbuka (lokal 'active'/'finished') padahal
  usia kehamilannya sudah >= 42 minggu - kemungkinan besar ibu sudah
  bersalin (di RS ini atau di tempat lain) tapi episodenya belum ditutup.

  Dari sini petugas bisa:
    - cek status di Satu Sehat (kalau faskes tempat persalinan sudah menutup
      episodenya, baris lokal otomatis disinkronkan jadi 'closed');
    - menutup episode sebagai "hilang dari pemantauan" dengan period.end =
      HPHT + 308 hari (playbook ANC), hanya kalau 308 hari itu sudah lewat.
  Kalau tanggal persalinan diketahui, tutup lewat form Kirim EpisodeOfCare
  (Tandai Final -> Kirim) supaya tanggalnya bisa diisi.

  By Khanza HMS
 */
package bridging;

import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class SatuSehatEpisodeANCLewatWaktu extends JDialog {

    /** 42 minggu - batas persalinan lewat waktu, mulai perlu ditinjau. */
    private static final int HARI_TINJAU = 42 * 7;

    private static final int KOL_PILIH = 0, KOL_ID = 3, KOL_ACUAN = 8, KOL_KET = 11;

    private final Connection koneksi = koneksiDB.condb();
    private final SatuSehatCekKelanjutanEpisode cekLanjut = new SatuSehatCekKelanjutanEpisode();
    private final DefaultTableModel model;
    private final JCheckBox chkSemua = new JCheckBox("Tampilkan semua episode ANC terbuka (bukan hanya >= 42 minggu)");
    private final JLabel lblJumlah = new JLabel();

    public SatuSehatEpisodeANCLewatWaktu(java.awt.Window parent) {
        super(parent, "Episode ANC Terbuka Lewat Waktu", ModalityType.APPLICATION_MODAL);

        model = new DefaultTableModel(null, new Object[]{
            "P", "No.RM", "Nama Pasien", "ID EpisodeOfCare", "No.Rawat Terakhir", "Kunjungan Pertama",
            "Kunjungan Terakhir", "HPHT", "Acuan Usia", "Usia (minggu)", "Batas 308 Hari", "Keterangan"
        }) {
            @Override public boolean isCellEditable(int r, int c) { return c == KOL_PILIH; }
            @Override public Class<?> getColumnClass(int c) { return c == KOL_PILIH ? Boolean.class : String.class; }
        };
        JTable tabel = new JTable(model);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar = {25, 70, 170, 230, 130, 105, 105, 80, 80, 85, 95, 330};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        JButton btnCek = new JButton("Cek Status di Satu Sehat");
        btnCek.addActionListener(e -> cekStatusTerpilih());
        JButton btnTutup = new JButton("Tutup: Hilang dari Pemantauan");
        btnTutup.addActionListener(e -> tutupHilangPemantauan());
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> tampil());
        JButton btnKeluar = new JButton("Keluar");
        btnKeluar.addActionListener(e -> dispose());
        chkSemua.addActionListener(e -> tampil());

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(new JLabel("<html>Episode ANC yang masih terbuka dengan usia kehamilan &gt;= 42 minggu " +
            "(dari HPHT; kalau HPHT tidak ada, dari kunjungan pertama).<br>" +
            "Kalau tanggal persalinan diketahui, tutup lewat form Kirim EpisodeOfCare " +
            "(Tandai Final lalu Kirim) supaya tanggalnya bisa diisi.</html>"), BorderLayout.CENTER);
        atas.add(chkSemua, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(btnCek);
        bawah.add(btnTutup);
        bawah.add(btnRefresh);
        bawah.add(btnKeluar);
        bawah.add(lblJumlah);

        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        setSize(new Dimension(1050, 520));
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        tampil();
    }

    private void tampil() {
        model.setRowCount(0);
        LocalDate hariIni = LocalDate.now();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select eoc.id_episodeofcare, eoc.no_rawat, rp.no_rkm_medis, pasien.nm_pasien, " +
                "date_format(rp.tgl_registrasi,'%Y-%m-%d') as terakhir, " +
                "date_format((select min(e2.tgl_mulai) from satu_sehat_episodeofcare_v2 e2 " +
                "  where e2.id_episodeofcare=eoc.id_episodeofcare),'%Y-%m-%d') as pertama " +
                "from satu_sehat_episodeofcare_v2 eoc " +
                "inner join reg_periksa rp on rp.no_rawat=eoc.no_rawat " +
                "inner join pasien on pasien.no_rkm_medis=rp.no_rkm_medis " +
                "where eoc.tipe='ANC' and eoc.status in ('active','finished') " +
                "order by pertama asc")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String noRawat = rs.getString("no_rawat");
                    String hpht = cekLanjut.hpht(noRawat);
                    String acuan = hpht.isEmpty() ? rs.getString("pertama") : hpht;
                    long usiaHari = ChronoUnit.DAYS.between(LocalDate.parse(acuan), hariIni);
                    if (!chkSemua.isSelected() && usiaHari < HARI_TINJAU) {
                        continue;
                    }
                    LocalDate batas = LocalDate.parse(acuan).plusDays(SatuSehatCekKelanjutanEpisode.BATAS_HARI_KEHAMILAN);
                    model.addRow(new Object[]{
                        false,
                        rs.getString("no_rkm_medis"),
                        rs.getString("nm_pasien"),
                        rs.getString("id_episodeofcare"),
                        noRawat,
                        rs.getString("pertama"),
                        rs.getString("terakhir"),
                        hpht,
                        hpht.isEmpty() ? "Kunj. pertama" : "HPHT",
                        String.valueOf(usiaHari / 7),
                        batas.toString(),
                        batas.isAfter(hariIni) ? "" : "Sudah lewat 308 hari"
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Notif SatuSehatEpisodeANCLewatWaktu : " + e);
            JOptionPane.showMessageDialog(this, "Gagal mengambil data: " + e.getMessage());
        }
        lblJumlah.setText("   " + model.getRowCount() + " episode");
    }

    private void cekStatusTerpilih() {
        if (!adaYangDipilih()) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SatuSehatEpisodeOfCareService service = new SatuSehatEpisodeOfCareService();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, KOL_PILIH))) {
                try {
                    model.setValueAt(service.sinkronStatus(model.getValueAt(i, KOL_ID).toString()), i, KOL_KET);
                } catch (Exception e) {
                    model.setValueAt("GAGAL: " + e.getMessage(), i, KOL_KET);
                }
                model.setValueAt(false, i, KOL_PILIH);
            }
        }
        setCursor(Cursor.getDefaultCursor());
    }

    private void tutupHilangPemantauan() {
        if (!adaYangDipilih()) {
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Tutup episode terpilih sebagai \"hilang dari pemantauan\"?\n" +
                "period.end = HPHT (atau kunjungan pertama) + 308 hari. Status di Satu Sehat dicek dulu -\n" +
                "episode yang sudah ditutup faskes lain tidak akan di-PATCH ulang.",
                "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SatuSehatEpisodeOfCareService service = new SatuSehatEpisodeOfCareService();
        LocalDate hariIni = LocalDate.now();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (!Boolean.TRUE.equals(model.getValueAt(i, KOL_PILIH))) {
                continue;
            }
            model.setValueAt(false, i, KOL_PILIH);
            LocalDate batas = LocalDate.parse(model.getValueAt(i, 10).toString());
            if (batas.isAfter(hariIni)) {
                model.setValueAt("Dilewati: belum lewat 308 hari dari " + model.getValueAt(i, KOL_ACUAN), i, KOL_KET);
                continue;
            }
            try {
                model.setValueAt(service.tutupEpisode(model.getValueAt(i, KOL_ID).toString(), batas.toString()), i, KOL_KET);
            } catch (Exception e) {
                model.setValueAt("GAGAL: " + e.getMessage(), i, KOL_KET);
            }
        }
        setCursor(Cursor.getDefaultCursor());
    }

    private boolean adaYangDipilih() {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, KOL_PILIH))) {
                return true;
            }
        }
        JOptionPane.showMessageDialog(this, "Centang dulu episode yang akan diproses.");
        return false;
    }
}
