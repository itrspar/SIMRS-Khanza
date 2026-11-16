package bridging;

import fungsi.akses;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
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
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/**
 * Riwayat pelaporan nilai kritis laboratorium: lihat, cari, dan ubah/lengkapi
 * catatan yang tersimpan di pelaporan_nilai_kritis_lab.
 *
 * - Baris berstatus MENYUSUL ("Lapor Nanti") dilengkapi lewat tombol yang sama
 *   dengan mengubah; hasil dari LIS ikut dilaporkan ke GeuLIS (POST /result/{id}/report).
 * - Baris SELESAI bisa dikoreksi; tiap koreksi tercatat di riwayat_ubah
 *   (siapa, kapan, nilai lama -> baru). Salinan di GeuLIS tidak ikut berubah.
 */
public class DlgRiwayatKritisLab extends JDialog {

    private static final SimpleDateFormat FMT_TGL = new SimpleDateFormat("dd-MM-yyyy");
    private static final SimpleDateFormat FMT_TGL_DB = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat FMT_JAM = new SimpleDateFormat("dd-MM-yyyy HH:mm");

    private final DefaultTableModel model = new DefaultTableModel(new Object[]{
        "ID", "Dicatat", "No.Rawat", "No.RM", "Pasien", "Tes", "Nilai", "Status", "Dilaporkan ke", "Waktu Lapor", "Pelapor"
    }, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private final JTextArea detail = new JTextArea(8, 60);
    private final JSpinner spDari;
    private final JSpinner spSampai;
    private final JTextField tCari = new widget.TextBox(16);
    private final JCheckBox cMenyusul = new JCheckBox("Hanya yang menyusul");
    private final JLabel lblStatus = new JLabel(" ");
    private List<PelaporanKritisLab.Baris> data = new ArrayList<PelaporanKritisLab.Baris>();

    /**
     * @param kataAwal isi kotak cari awal (mis. no_rawat form yang sedang dibuka); kalau terisi, rentang tanggal dibuat lebar (1 tahun)
     */
    public DlgRiwayatKritisLab(java.awt.Frame parent, String kataAwal) {
        super(parent, "Riwayat Pelaporan Nilai Kritis Laboratorium", true);
        setSize(1000, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        boolean adaKata = kataAwal != null && !kataAwal.trim().equals("");
        Calendar c = Calendar.getInstance();
        Date sekarang = c.getTime();
        c.add(adaKata ? Calendar.DAY_OF_YEAR : Calendar.DAY_OF_YEAR, adaKata ? -365 : -30);
        spDari = new JSpinner(new SpinnerDateModel(c.getTime(), null, null, Calendar.DAY_OF_MONTH));
        spSampai = new JSpinner(new SpinnerDateModel(sekarang, null, null, Calendar.DAY_OF_MONTH));
        spDari.setEditor(new JSpinner.DateEditor(spDari, "dd-MM-yyyy"));
        spSampai.setEditor(new JSpinner.DateEditor(spSampai, "dd-MM-yyyy"));
        if (adaKata) tCari.setText(kataAwal.trim());

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Dicatat dari"));
        atas.add(spDari);
        atas.add(new JLabel("sampai"));
        atas.add(spSampai);
        atas.add(new JLabel("Cari (no.rawat / RM / pasien / tes / penerima):"));
        atas.add(tCari);
        atas.add(cMenyusul);
        JButton btnCari = new JButton("Cari");
        atas.add(btnCari);
        add(atas, BorderLayout.NORTH);

        tabel.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setMaxWidth(60);
        tabel.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) tampilkanDetail(); });
        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JSplitPane belah = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabel), new JScrollPane(detail));
        belah.setResizeWeight(0.7);
        add(belah, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblStatus, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnUbah = new JButton("Ubah / Lengkapi...");
        JButton btnTutup = new JButton("Tutup");
        tombol.add(btnUbah);
        tombol.add(btnTutup);
        bawah.add(tombol, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> muat());
        tCari.addActionListener(e -> muat());
        btnUbah.addActionListener(e -> ubahTerpilih());
        btnTutup.addActionListener(e -> dispose());
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) ubahTerpilih();
            }
        });
        muat();
    }

    private String tglDb(JSpinner sp) {
        return FMT_TGL_DB.format((Date) sp.getValue());
    }

    private static String teks(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private void muat() {
        data = PelaporanKritisLab.cari(tglDb(spDari), tglDb(spSampai), tCari.getText(), cMenyusul.isSelected());
        model.setRowCount(0);
        for (PelaporanKritisLab.Baris b : data) {
            model.addRow(new Object[]{
                b.id, b.waktuDicatat == null ? "" : FMT_JAM.format(b.waktuDicatat), teks(b.noRawat), teks(b.noRm), teks(b.pasien),
                teks(b.namaTes), teks(b.nilai) + (b.satuan == null ? "" : " " + b.satuan), teks(b.status), teks(b.dilaporkanKe),
                b.waktuLapor == null ? "" : FMT_JAM.format(b.waktuLapor), teks(b.petugas)
            });
        }
        int menyusul = 0;
        for (PelaporanKritisLab.Baris b : data) if (PelaporanKritisLab.MENYUSUL.equals(b.status)) menyusul++;
        lblStatus.setText("  " + data.size() + " catatan" + (data.size() >= 500 ? " (dibatasi 500 terbaru -- persempit pencarian)" : "")
            + ", " + menyusul + " masih menyusul.");
        detail.setText("");
    }

    private PelaporanKritisLab.Baris terpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0 || r >= data.size()) return null;
        return data.get(tabel.convertRowIndexToModel(r));
    }

    private void tampilkanDetail() {
        PelaporanKritisLab.Baris b = terpilih();
        if (b == null) { detail.setText(""); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("Pasien          : ").append(teks(b.pasien)).append(" (RM ").append(teks(b.noRm)).append(", ").append(teks(b.noRawat)).append(")\n");
        sb.append("Order           : ").append(teks(b.noorder).equals("") ? "(input manual)" : b.noorder)
          .append(b.resultIdLis == null || b.resultIdLis.equals("") ? "" : "   | hasil GeuLIS #" + b.resultIdLis).append("\n");
        sb.append("Hasil           : ").append(teks(b.namaTes)).append(" ").append(teks(b.nilai)).append(" ").append(teks(b.satuan))
          .append(b.waktuHasil == null ? "" : "   (hasil tersedia " + FMT_JAM.format(b.waktuHasil) + ")").append("\n");
        sb.append("Status          : ").append(teks(b.status)).append("\n");
        sb.append("Dilaporkan ke   : ").append(teks(b.dilaporkanKe)).append(teks(b.jabatan).equals("") ? "" : " (" + b.jabatan + ")").append("\n");
        sb.append("Waktu / cara    : ").append(b.waktuLapor == null ? "-" : FMT_JAM.format(b.waktuLapor))
          .append(teks(b.via).equals("") ? "" : ", via " + b.via).append("   | Read-back: ").append(b.readback ? "Ya" : "Tidak").append("\n");
        sb.append("Kronologi       : ").append(teks(b.kronologi)).append("\n");
        sb.append("Instruksi       : ").append(teks(b.instruksi)).append("\n");
        sb.append("Kondisi pasien  : ").append(teks(b.kondisi)).append("\n");
        sb.append("Pelapor         : ").append(teks(b.petugas)).append("\n");
        if (b.riwayatUbah != null && !b.riwayatUbah.trim().equals("")) {
            sb.append("\nRiwayat perubahan:\n").append(b.riwayatUbah.trim());
        }
        detail.setText(sb.toString());
        detail.setCaretPosition(0);
    }

    private void ubahTerpilih() {
        PelaporanKritisLab.Baris dipilih = terpilih();
        if (dipilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu satu catatan di tabel.");
            return;
        }
        PelaporanKritisLab.Baris b = PelaporanKritisLab.ambil(dipilih.id); // data terbaru, bukan salinan lama di tabel
        if (b == null) { muat(); return; }

        PelaporanKritisLab.Isian awal = new PelaporanKritisLab.Isian();
        awal.dilaporkanKe = teks(b.dilaporkanKe);
        awal.jabatanPenerima = teks(b.jabatan);
        awal.via = teks(b.via);
        awal.readback = b.readback;
        awal.kronologi = teks(b.kronologi);
        awal.instruksi = teks(b.instruksi);
        awal.kondisi = teks(b.kondisi);
        awal.catatan = teks(b.catatan);
        awal.waktuLapor = b.waktuLapor == null ? null : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(b.waktuLapor);

        String ringkasan = "<html><b>" + teks(b.namaTes) + ": " + teks(b.nilai) + " " + teks(b.satuan) + "</b> &mdash; "
            + teks(b.pasien) + " (" + teks(b.noRawat) + ")</html>";
        String petugas = PelaporanKritisLab.namaPetugasLogin(akses.getkode());
        boolean menyusul = PelaporanKritisLab.MENYUSUL.equals(b.status);
        // Mengubah catatan yang sudah selesai hanya boleh oleh pembuatnya;
        // melengkapi yang masih menyusul terbuka untuk siapa pun (mis. ganti shift),
        // dan orang yang melengkapi itulah yang tercatat sebagai pelapor/pembuat.
        if (!menyusul && !PelaporanKritisLab.bolehUbah(b)) {
            JOptionPane.showMessageDialog(this, "Catatan ini hanya bisa diubah oleh pembuatnya: " + teks(b.petugas) + ".\n"
                + "Anda login sebagai " + petugas + ".");
            return;
        }

        // Koreksi yang tersimpan lokal tapi belum sampai ke GeuLIS: tawarkan kirim ulang dulu.
        if (PelaporanKritisLab.perluSinkronUlang(b)) {
            Object[] opsi = {"Kirim Ulang ke GeuLIS", "Ubah Lagi", "Batal"};
            int p = JOptionPane.showOptionDialog(this, "Koreksi terakhir catatan ini sudah tersimpan di Khanza tetapi BELUM diterima GeuLIS.\n"
                + "Kirim ulang sekarang memakai isi catatan saat ini?", "Sinkron GeuLIS", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opsi, opsi[0]);
            if (p == 0) {
                String alasanKirim = JOptionPane.showInputDialog(this, "Alasan koreksi (dikirim ke GeuLIS):", "Koreksi dikirim ulang");
                if (alasanKirim != null && !alasanKirim.trim().equals("")) {
                    boolean ok = PelaporanKritisLab.sinkronUlang(b, alasanKirim.trim(), petugas);
                    if (ok) JOptionPane.showMessageDialog(this, "Koreksi diterima GeuLIS.");
                }
                muat();
                return;
            }
            if (p != 1) return;
        }

        PelaporanKritisLab.Isian baru = PelaporanKritisLab.mintaIsian(ringkasan, false, awal, menyusul ? "Lengkapi Pelaporan" : "Simpan Perubahan", !menyusul);
        if (baru == null) return;

        if (menyusul) {
            PelaporanKritisLab.Tertunda t = new PelaporanKritisLab.Tertunda();
            t.id = b.id;
            t.namaTes = b.namaTes;
            t.nilai = b.nilai;
            t.satuan = b.satuan;
            t.resultIdLis = b.resultIdLis;
            List<PelaporanKritisLab.Tertunda> satu = new ArrayList<PelaporanKritisLab.Tertunda>();
            satu.add(t);
            int ok = PelaporanKritisLab.lengkapi(satu, baru, petugas);
            JOptionPane.showMessageDialog(this, ok == 1 ? "Pelaporan dilengkapi." : "Gagal melengkapi pelaporan (lihat pesan sebelumnya / konsol).");
        } else {
            int hasil = PelaporanKritisLab.ubah(b.id, baru, petugas);
            if (hasil == 1) {
                JOptionPane.showMessageDialog(this, "Perubahan tersimpan dan tercatat di riwayat perubahan."
                    + (b.resultIdLis == null || b.resultIdLis.equals("") ? "" : "\nKoreksi juga sudah diterima GeuLIS."));
            } else if (hasil == 2) {
                JOptionPane.showMessageDialog(this, "Perubahan tersimpan di Khanza, tetapi BELUM diterima GeuLIS (lihat pesan sebelumnya).\n"
                    + "Catatan ditandai belum tersinkron; buka catatan ini lagi untuk mengirim ulang setelah masalahnya beres.");
            } else if (hasil == 0) {
                JOptionPane.showMessageDialog(this, "Tidak ada yang diubah.");
            } else if (hasil == -2) {
                JOptionPane.showMessageDialog(this, "Catatan ini hanya bisa diubah oleh pembuatnya.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan perubahan.");
            }
        }
        muat();
    }
}
