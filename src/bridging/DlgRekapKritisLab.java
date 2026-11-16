package bridging;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Rekap pelaporan nilai kritis laboratorium (menu utama): ringkasan indikator
 * per periode, daftar lengkap tanpa batas 500 baris, ekspor ke Excel (CSV) dan cetak.
 *
 * Periode mengikuti tanggal catatan dibuat (waktu_dicatat), sama dengan layar
 * Riwayat. Jeda lapor = waktu_lapor - waktu_hasil, hanya dihitung untuk baris
 * SELESAI yang kedua waktunya terisi (baris input manual tanpa waktu hasil
 * tidak ikut dihitung).
 */
public class DlgRekapKritisLab extends JDialog {

    private static final SimpleDateFormat FMT_TGL_DB = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat FMT_TGL = new SimpleDateFormat("dd-MM-yyyy");
    private static final SimpleDateFormat FMT_JAM = new SimpleDateFormat("dd-MM-yyyy HH:mm");
    private static final String[] KOLOM = {
        "Dicatat", "Hasil Tersedia", "No.Rawat", "No.RM", "Pasien", "Tes", "Nilai", "Satuan", "Status",
        "Dilaporkan ke", "Jabatan", "Via", "Read-back", "Waktu Lapor", "Jeda (menit)", "Pelapor"
    };

    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
        @Override
        public Class<?> getColumnClass(int c) { return c == 14 ? Long.class : String.class; }
    };
    private final JTable tabel = new JTable(model);
    private final JEditorPane ringkasan = new JEditorPane("text/html", "");
    private final JTabbedPane tab = new JTabbedPane();
    private final JSpinner spDari;
    private final JSpinner spSampai;
    private final JSpinner spBatas = new JSpinner(new SpinnerNumberModel(30, 1, 1440, 5));
    private final JTextField tCari = new widget.TextBox(14);
    private final JCheckBox cMenyusul = new JCheckBox("Hanya yang menyusul");
    private final JLabel lblStatus = new JLabel(" ");
    private List<PelaporanKritisLab.Baris> data = new ArrayList<PelaporanKritisLab.Baris>();
    private final java.awt.Frame induk;

    public DlgRekapKritisLab(java.awt.Frame parent, boolean modal) {
        super(parent, "Rekap Pelaporan Nilai Kritis Laboratorium", modal);
        this.induk = parent;
        setSize(1150, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        Calendar c = Calendar.getInstance();
        Date sekarang = c.getTime();
        c.set(Calendar.DAY_OF_MONTH, 1);
        spDari = new JSpinner(new SpinnerDateModel(c.getTime(), null, null, Calendar.DAY_OF_MONTH));
        spSampai = new JSpinner(new SpinnerDateModel(sekarang, null, null, Calendar.DAY_OF_MONTH));
        spDari.setEditor(new JSpinner.DateEditor(spDari, "dd-MM-yyyy"));
        spSampai.setEditor(new JSpinner.DateEditor(spSampai, "dd-MM-yyyy"));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Dicatat dari"));
        atas.add(spDari);
        atas.add(new JLabel("sampai"));
        atas.add(spSampai);
        atas.add(new JLabel("Cari:"));
        atas.add(tCari);
        atas.add(cMenyusul);
        atas.add(new JLabel("Batas waktu lapor (menit):"));
        atas.add(spBatas);
        JButton btnTampil = new JButton("Tampilkan");
        atas.add(btnTampil);
        add(atas, BorderLayout.NORTH);

        ringkasan.setEditable(false);
        tabel.setAutoCreateRowSorter(true);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar = {110, 110, 120, 80, 150, 130, 70, 70, 80, 130, 100, 80, 70, 110, 80, 120};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        tab.addTab("Ringkasan", new JScrollPane(ringkasan));
        tab.addTab("Daftar Lengkap", new JScrollPane(tabel));
        add(tab, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblStatus, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBuka = new JButton("Buka / Ubah...");
        JButton btnExcel = new JButton("Ekspor Excel (CSV)...");
        JButton btnCetak = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");
        tombol.add(btnBuka);
        tombol.add(btnExcel);
        tombol.add(btnCetak);
        tombol.add(btnTutup);
        bawah.add(tombol, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> muat());
        tCari.addActionListener(e -> muat());
        btnBuka.addActionListener(e -> bukaTerpilih());
        btnExcel.addActionListener(e -> eksporCsv());
        btnCetak.addActionListener(e -> cetak());
        btnTutup.addActionListener(e -> dispose());
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) bukaTerpilih();
            }
        });
        muat();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String fmt(java.sql.Timestamp t, SimpleDateFormat f) {
        return t == null ? "" : f.format(t);
    }

    /** Jeda hasil->lapor dalam menit, atau null kalau tidak dapat dihitung. */
    private static Long jeda(PelaporanKritisLab.Baris b) {
        if (!PelaporanKritisLab.SELESAI.equals(b.status) || b.waktuHasil == null || b.waktuLapor == null) return null;
        long m = (b.waktuLapor.getTime() - b.waktuHasil.getTime()) / 60000L;
        return m < 0 ? null : Long.valueOf(m);
    }

    private static String persen(int bagian, int total) {
        if (total == 0) return "-";
        return String.format("%.1f%%", bagian * 100.0 / total);
    }

    private static String durasi(double menit) {
        if (menit < 60) return String.format("%.0f menit", menit);
        return String.format("%d jam %d menit", (long) menit / 60, (long) menit % 60);
    }

    private void muat() {
        java.awt.Cursor lama = getCursor();
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            data = PelaporanKritisLab.cari(FMT_TGL_DB.format((Date) spDari.getValue()),
                FMT_TGL_DB.format((Date) spSampai.getValue()), tCari.getText(), cMenyusul.isSelected(), 0);
            model.setRowCount(0);
            for (PelaporanKritisLab.Baris b : data) {
                Long j = jeda(b);
                model.addRow(new Object[]{
                    fmt(b.waktuDicatat, FMT_JAM), fmt(b.waktuHasil, FMT_JAM), b.noRawat, b.noRm, b.pasien, b.namaTes,
                    b.nilai, b.satuan, b.status, b.dilaporkanKe, b.jabatan, b.via, b.readback ? "Ya" : "Tidak",
                    fmt(b.waktuLapor, FMT_JAM), j, b.petugas
                });
            }
            ringkasan.setText(susunRingkasan());
            ringkasan.setCaretPosition(0);
            lblStatus.setText("  " + data.size() + " catatan");
        } finally {
            setCursor(lama);
        }
    }

    private String susunRingkasan() {
        int batas = ((Number) spBatas.getValue()).intValue();
        int total = data.size(), selesai = 0, menyusul = 0, readback = 0, readbackDasar = 0, dalamBatas = 0;
        List<Long> jedaList = new ArrayList<Long>();
        Map<String, int[]> perBulan = new LinkedHashMap<String, int[]>();   // total, selesai, menyusul, jumlah jeda, total menit
        Map<String, Integer> perTes = new LinkedHashMap<String, Integer>();
        Map<String, Integer> perVia = new LinkedHashMap<String, Integer>();
        SimpleDateFormat fBulan = new SimpleDateFormat("yyyy-MM");
        for (PelaporanKritisLab.Baris b : data) {
            boolean sdh = PelaporanKritisLab.SELESAI.equals(b.status);
            if (sdh) selesai++; else menyusul++;
            if (sdh) { readbackDasar++; if (b.readback) readback++; }
            String bln = b.waktuDicatat == null ? "-" : fBulan.format(b.waktuDicatat);
            int[] bar = perBulan.get(bln);
            if (bar == null) { bar = new int[5]; perBulan.put(bln, bar); }
            bar[0]++;
            if (sdh) bar[1]++; else bar[2]++;
            Long j = jeda(b);
            if (j != null) {
                jedaList.add(j);
                bar[3]++;
                bar[4] += j.intValue();
                if (j.longValue() <= batas) dalamBatas++;
            }
            String tes = b.namaTes == null || b.namaTes.trim().equals("") ? "(tanpa nama)" : b.namaTes.trim();
            perTes.put(tes, perTes.containsKey(tes) ? perTes.get(tes) + 1 : 1);
            if (sdh) {
                String via = b.via == null || b.via.trim().equals("") ? "(tidak dicatat)" : b.via.trim();
                perVia.put(via, perVia.containsKey(via) ? perVia.get(via) + 1 : 1);
            }
        }
        Collections.sort(jedaList);
        StringBuilder h = new StringBuilder("<html><body style='font-family:Tahoma,sans-serif;font-size:11px;margin:8px'>");
        h.append("<h3>Rekap Pelaporan Nilai Kritis Laboratorium</h3>");
        h.append("<p>Periode catatan: <b>").append(FMT_TGL.format((Date) spDari.getValue())).append("</b> s/d <b>")
            .append(FMT_TGL.format((Date) spSampai.getValue())).append("</b>");
        if (!tCari.getText().trim().equals("")) h.append(" &nbsp; | &nbsp; Kata kunci: <b>").append(esc(tCari.getText().trim())).append("</b>");
        if (cMenyusul.isSelected()) h.append(" &nbsp; | &nbsp; <b>hanya yang menyusul</b>");
        h.append("</p>");
        if (total == 0) return h.append("<p><i>Tidak ada catatan pada periode ini.</i></p></body></html>").toString();

        h.append("<table border='1' cellpadding='4' cellspacing='0'>");
        h.append("<tr><td>Jumlah nilai kritis dicatat</td><td align='right'><b>").append(total).append("</b></td></tr>");
        h.append("<tr><td>Sudah dilaporkan lengkap (SELESAI)</td><td align='right'><b>").append(selesai).append("</b> (")
            .append(persen(selesai, total)).append(")</td></tr>");
        h.append("<tr><td>Masih menyusul (Lapor Nanti)</td><td align='right'><b>").append(menyusul).append("</b> (")
            .append(persen(menyusul, total)).append(")</td></tr>");
        h.append("<tr><td>Dengan read-back (dari yang SELESAI)</td><td align='right'><b>").append(readback).append("</b> dari ")
            .append(readbackDasar).append(" (").append(persen(readback, readbackDasar)).append(")</td></tr>");
        if (jedaList.isEmpty()) {
            h.append("<tr><td>Jeda hasil tersedia &rarr; lapor</td><td align='right'><i>belum ada data waktu hasil</i></td></tr>");
        } else {
            long sum = 0;
            for (Long j : jedaList) sum += j;
            int n = jedaList.size();
            double median = n % 2 == 1 ? jedaList.get(n / 2) : (jedaList.get(n / 2 - 1) + jedaList.get(n / 2)) / 2.0;
            h.append("<tr><td>Jeda hasil &rarr; lapor: rata-rata</td><td align='right'><b>").append(durasi((double) sum / n)).append("</b></td></tr>");
            h.append("<tr><td>Jeda hasil &rarr; lapor: median</td><td align='right'><b>").append(durasi(median)).append("</b></td></tr>");
            h.append("<tr><td>Jeda hasil &rarr; lapor: terlama</td><td align='right'><b>").append(durasi(jedaList.get(n - 1))).append("</b></td></tr>");
            h.append("<tr><td>Dilaporkan dalam &le; ").append(batas).append(" menit</td><td align='right'><b>").append(dalamBatas)
                .append("</b> dari ").append(n).append(" (").append(persen(dalamBatas, n)).append(")</td></tr>");
        }
        h.append("</table>");
        h.append("<p style='color:#555'>Jeda hanya dihitung untuk catatan SELESAI yang waktu hasil dan waktu lapornya terisi; "
            + "catatan input manual tanpa waktu hasil tidak ikut.</p>");

        h.append("<h4>Per Bulan</h4><table border='1' cellpadding='4' cellspacing='0'><tr bgcolor='#E8E8E8'>"
            + "<th>Bulan</th><th>Total</th><th>Selesai</th><th>Menyusul</th><th>Rata-rata jeda</th></tr>");
        for (Map.Entry<String, int[]> e : perBulan.entrySet()) {
            int[] v = e.getValue();
            h.append("<tr><td>").append(e.getKey()).append("</td><td align='right'>").append(v[0])
                .append("</td><td align='right'>").append(v[1]).append("</td><td align='right'>").append(v[2])
                .append("</td><td align='right'>").append(v[3] == 0 ? "-" : durasi((double) v[4] / v[3])).append("</td></tr>");
        }
        h.append("</table>");

        h.append("<h4>Tes Terbanyak</h4><table border='1' cellpadding='4' cellspacing='0'><tr bgcolor='#E8E8E8'><th>Tes</th><th>Jumlah</th></tr>");
        List<Map.Entry<String, Integer>> urut = new ArrayList<Map.Entry<String, Integer>>(perTes.entrySet());
        Collections.sort(urut, (a, b) -> b.getValue().compareTo(a.getValue()));
        for (int i = 0; i < urut.size() && i < 10; i++) {
            h.append("<tr><td>").append(esc(urut.get(i).getKey())).append("</td><td align='right'>").append(urut.get(i).getValue()).append("</td></tr>");
        }
        h.append("</table>");

        if (!perVia.isEmpty()) {
            h.append("<h4>Cara Pelaporan (catatan SELESAI)</h4><table border='1' cellpadding='4' cellspacing='0'>"
                + "<tr bgcolor='#E8E8E8'><th>Via</th><th>Jumlah</th></tr>");
            for (Map.Entry<String, Integer> e : perVia.entrySet()) {
                h.append("<tr><td>").append(esc(e.getKey())).append("</td><td align='right'>").append(e.getValue()).append("</td></tr>");
            }
            h.append("</table>");
        }
        return h.append("</body></html>").toString();
    }

    private void bukaTerpilih() {
        int v = tabel.getSelectedRow();
        if (v < 0) {
            tab.setSelectedIndex(1);
            JOptionPane.showMessageDialog(this, "Pilih dulu satu baris di tab Daftar Lengkap.");
            return;
        }
        int r = tabel.convertRowIndexToModel(v);
        String noRawat = String.valueOf(model.getValueAt(r, 2));
        new DlgRiwayatKritisLab(induk, noRawat).setVisible(true);
        muat();
    }

    private static String csv(Object o) {
        String s = o == null ? "" : String.valueOf(o).replace("\r", " ").replace("\n", " ");
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private void eksporCsv() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("rekap_nilai_kritis_lab_" + FMT_TGL_DB.format(new Date()) + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getPath() + ".csv");
        if (f.exists() && JOptionPane.showConfirmDialog(this, f.getName() + " sudah ada. Timpa?", "Ekspor",
            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        // Pemisah titik koma + BOM UTF-8: dibuka Excel (pengaturan regional Indonesia) langsung berkolom.
        try (Writer w = new OutputStreamWriter(new java.io.FileOutputStream(f), "UTF-8")) {
            w.write('﻿');
            w.write("sep=;\r\n");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < KOLOM.length; i++) sb.append(i > 0 ? ";" : "").append(csv(KOLOM[i]));
            w.write(sb.append("\r\n").toString());
            for (int r = 0; r < model.getRowCount(); r++) {
                sb.setLength(0);
                for (int i = 0; i < KOLOM.length; i++) sb.append(i > 0 ? ";" : "").append(csv(model.getValueAt(r, i)));
                w.write(sb.append("\r\n").toString());
            }
            JOptionPane.showMessageDialog(this, model.getRowCount() + " baris diekspor ke:\n" + f.getPath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menulis file: " + ex.getMessage());
        }
    }

    private void cetak() {
        try {
            MessageFormat kepala = new MessageFormat("Rekap Pelaporan Nilai Kritis Laboratorium  "
                + FMT_TGL.format((Date) spDari.getValue()) + " s/d " + FMT_TGL.format((Date) spSampai.getValue()));
            MessageFormat kaki = new MessageFormat("Halaman {0}");
            if (tab.getSelectedIndex() == 0) ringkasan.print(kepala, kaki);
            else tabel.print(JTable.PrintMode.FIT_WIDTH, kepala, kaki);
        } catch (java.awt.print.PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage());
        }
    }
}
