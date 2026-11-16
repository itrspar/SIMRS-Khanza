package grafikanalisa;

import static javax.swing.WindowConstants.DISPOSE_ON_CLOSE;
import fungsi.koneksiDB;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JPanel;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryToolTipGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;

import java.sql.ResultSet;
import java.sql.Statement;

public class grafiksqlgds extends JDialog {

    // Method untuk membuat dataset
    private static CategoryDataset createDataset(String query, String column) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try {
            Statement stat = koneksiDB.condb().createStatement();
            ResultSet rs = stat.executeQuery(query);

            while (rs.next()) {
                String waktu = rs.getString("tgl_perawatan") + " " + rs.getString("jam_rawat");
                dataset.addValue(rs.getDouble(column), column, waktu);
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }

        return dataset;
    }

    // Method untuk membuat grafik
    private static JFreeChart createChart(CategoryDataset dataset, String title, Color lineColor) {
        // Sumbu Y
        NumberAxis rangeAxis = new NumberAxis("Nilai GDS");
        rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        // Renderer
        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        renderer.setSeriesPaint(0, lineColor);
        renderer.setBaseShapesVisible(true);
        renderer.setBaseToolTipGenerator(new StandardCategoryToolTipGenerator());

        // Plot
        CategoryPlot plot = new CategoryPlot(dataset, new CategoryAxis("Waktu"), rangeAxis, renderer);
        plot.setDomainGridlinesVisible(true);

        // Rotasi label sumbu X
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);

        // Membuat grafik
        return new JFreeChart(
            title,
            new Font("Tahoma", Font.BOLD, 14),
            plot,
            true
        );
    }

    // Method untuk membuat panel dengan 3 grafik
    public static JPanel createPanel(String query) {
        JPanel panel = new JPanel(new GridLayout(3, 1));

        // Grafik 1: GDS
        CategoryDataset dataset1 = createDataset(query, "gdp");
        JFreeChart chart1 = createChart(dataset1, "Grafik GDS", Color.BLUE);
        panel.add(new ChartPanel(chart1));

        // Grafik 2: GDP
        CategoryDataset dataset2 = createDataset(query, "gdp1");
        JFreeChart chart2 = createChart(dataset2, "Grafik GDP", Color.RED);
        panel.add(new ChartPanel(chart2));

        // Grafik 3: GD2PP
        CategoryDataset dataset3 = createDataset(query, "gd2pp");
        JFreeChart chart3 = createChart(dataset3, "Grafik GD2PP", Color.GREEN);
        panel.add(new ChartPanel(chart3));

        return panel;
    }

    // Konstruktor untuk menampilkan grafik
    public grafiksqlgds(String title, String query) {
        setTitle(title);

        JPanel mainPanel = createPanel(query);
        setContentPane(mainPanel);

        setModal(true);
        setIconImage(new ImageIcon(super.getClass().getResource("/picture/addressbook-edit24.png")).getImage());
        pack();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}
