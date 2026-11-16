package grafikanalisa;

import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PageFormat;
import java.awt.print.PrinterJob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.CombinedDomainCategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * Grafik Monitoring Selama TOLAC: His, DJJ, Nadi, Tekanan Darah, Pembukaan.
 * Bisa dicetak (landscape) atau disimpan sebagai gambar lewat klik kanan grafik.
 */
public class grafikmonitoringtolac extends JDialog {
    private final ChartPanel chartPanel;

    public grafikmonitoringtolac(String title, String noRawat) {
        setTitle(title);
        chartPanel = new ChartPanel(createChart(title, noRawat));
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setPreferredSize(new Dimension(900, 700));

        JButton btnCetak = new JButton("Cetak");
        btnCetak.setIcon(new ImageIcon(getClass().getResource("/picture/b_print.png")));
        btnCetak.addActionListener(e -> cetak());
        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        bawah.add(btnCetak);
        bawah.add(btnTutup);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(chartPanel, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        setModal(true);
        setIconImage(new ImageIcon(getClass().getResource("/picture/addressbook-edit24.png")).getImage());
        pack();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void cetak() {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            PageFormat pf = job.defaultPage();
            pf.setOrientation(PageFormat.LANDSCAPE);
            job.setPrintable(chartPanel, pf);
            if (job.printDialog()) {
                job.print();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak grafik : " + ex.getMessage());
        }
    }

    private static Double angka(String s) {
        if (s == null) {
            return null;
        }
        s = s.replace(',', '.').trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static JFreeChart createChart(String title, String noRawat) {
        DefaultCategoryDataset his = new DefaultCategoryDataset();
        DefaultCategoryDataset djj = new DefaultCategoryDataset();
        DefaultCategoryDataset nadi = new DefaultCategoryDataset();
        DefaultCategoryDataset td = new DefaultCategoryDataset();
        DefaultCategoryDataset buka = new DefaultCategoryDataset();

        try {
            Connection koneksi = koneksiDB.condb();
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "select date_format(tgl_perawatan,'%d/%m')," +
                    "date_format(jam_rawat,'%H:%i:%s'),his_frekuensi,djj,nadi,td,pembukaan_cm " +
                    "from monitoring_tolac where no_rawat=? order by tgl_perawatan,jam_rawat")) {
                ps.setString(1, noRawat);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String kategori = rs.getString(1) + " " + rs.getString(2);
                        Double v = angka(rs.getString(3));
                        his.addValue(v, "His (x/10 mnt)", kategori);
                        djj.addValue(angka(rs.getString(4)), "DJJ", kategori);
                        nadi.addValue(angka(rs.getString(5)), "Nadi", kategori);
                        Double sis = null, dia = null;
                        String t = rs.getString(6);
                        if (t != null && t.contains("/")) {
                            sis = angka(t.substring(0, t.indexOf('/')));
                            dia = angka(t.substring(t.indexOf('/') + 1));
                        } else {
                            sis = angka(t); // tanpa "/" dianggap sistole saja
                        }
                        td.addValue(sis, "Sistole", kategori);
                        td.addValue(dia, "Diastole", kategori);
                        buka.addValue(angka(rs.getString(7)), "Pembukaan", kategori);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }

        CategoryPlot p1 = subplot(his, "His (x/10 mnt)", new Color(153, 0, 153), null, null);
        CategoryPlot p2 = subplot(djj, "DJJ (x/mnt)", Color.RED, null, null);
        CategoryPlot p3 = subplot(nadi, "Nadi (x/mnt)", new Color(255, 140, 0), null, null);
        CategoryPlot p4 = subplot(td, "TD (mmHg)", Color.RED, Color.BLUE, null);
        CategoryPlot p5 = subplot(buka, "Pembukaan (cm)", new Color(0, 128, 0), null, null);

        // batas normal DJJ 110-160
        p2.addRangeMarker(new org.jfree.chart.plot.IntervalMarker(110, 160, new Color(0, 160, 0, 40)),
                org.jfree.ui.Layer.BACKGROUND);

        CategoryAxis domainAxis = new CategoryAxis("Tanggal / Jam");
        domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        CombinedDomainCategoryPlot plot = new CombinedDomainCategoryPlot(domainAxis);
        plot.add(p1, 1);
        plot.add(p2, 1);
        plot.add(p3, 1);
        plot.add(p4, 1);
        plot.add(p5, 1);

        JFreeChart chart = new JFreeChart(title, new Font("Tahoma", Font.BOLD, 14), plot, true);
        chart.setBackgroundPaint(Color.WHITE);
        return chart;
    }

    private static CategoryPlot subplot(DefaultCategoryDataset ds, String label, Color c0, Color c1, Color c2) {
        NumberAxis axis = new NumberAxis(label);
        axis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        axis.setAutoRangeIncludesZero(false);
        LineAndShapeRenderer r = new LineAndShapeRenderer(true, true);
        r.setSeriesPaint(0, c0);
        if (c1 != null) {
            r.setSeriesPaint(1, c1);
        }
        r.setBaseItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        r.setBaseItemLabelsVisible(true);
        r.setBaseItemLabelFont(new Font("Tahoma", Font.PLAIN, 9));
        CategoryPlot plot = new CategoryPlot(ds, null, axis, r);
        plot.setDomainGridlinesVisible(true);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        return plot;
    }
}
