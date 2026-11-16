package rekammedis;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Pratinjau & cetak halaman Partograf (hasil PartografWebCetak). Cetak ke printer atau "Microsoft Print to PDF". */
public final class DlgCetakPartografWeb extends JDialog implements Printable {

    private final List<BufferedImage> halaman;
    private final JPanel daftar = new JPanel();
    private final JComboBox<String> cbZoom = new JComboBox<>(new String[]{"70%", "100%", "130%"});
    private final String noRawat;

    public DlgCetakPartografWeb(java.awt.Frame parent, String noRawat, List<BufferedImage> halaman) {
        super(parent, "Cetak Partograf - " + noRawat, false);
        this.halaman = halaman;
        this.noRawat = noRawat;
        setLayout(new BorderLayout());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton cetak = PanelParameterWeb.tombol("Cetak", "/picture/b_print.png");
        JButton simpan = PanelParameterWeb.tombol("Simpan Gambar (PNG)", "/picture/save-16x16.png");
        JButton tutup = PanelParameterWeb.tombol("Tutup", "/picture/exit.png");
        cetak.addActionListener(e -> cetak());
        simpan.addActionListener(e -> simpanPng());
        tutup.addActionListener(e -> dispose());
        cbZoom.setSelectedIndex(1);
        cbZoom.addActionListener(e -> susun());
        bar.add(cetak);
        bar.add(simpan);
        bar.add(new JLabel("Zoom :"));
        bar.add(cbZoom);
        bar.add(new JLabel(halaman.size() + " halaman (A4)"));
        bar.add(tutup);
        add(bar, BorderLayout.NORTH);

        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        daftar.setBackground(new Color(90, 90, 90));
        widget.ScrollPane sp = new widget.ScrollPane();
        sp.setViewportView(daftar);
        sp.getVerticalScrollBar().setUnitIncrement(30);
        add(sp, BorderLayout.CENTER);
        susun();
        setSize(900, 780);
        setLocationRelativeTo(parent);
    }

    private double zoom() {
        return Double.parseDouble(String.valueOf(cbZoom.getSelectedItem()).replace("%", "")) / 100.0 * 1.0;
    }

    private void susun() {
        daftar.removeAll();
        int lebar = (int) (700 * zoom());
        for (BufferedImage img : halaman) {
            int tinggi = (int) Math.round(lebar * (double) img.getHeight() / img.getWidth());
            JPanel p = new JPanel() {
                @Override protected void paintComponent(Graphics g0) {
                    super.paintComponent(g0);
                    Graphics2D g = (Graphics2D) g0;
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g.drawImage(img, 0, 0, getWidth(), getHeight(), null);
                }
            };
            p.setPreferredSize(new Dimension(lebar, tinggi));
            p.setMaximumSize(new Dimension(lebar, tinggi));
            p.setAlignmentX(0.5f);
            daftar.add(Box.createVerticalStrut(8));
            daftar.add(p);
        }
        daftar.add(Box.createVerticalStrut(8));
        daftar.revalidate();
        daftar.repaint();
    }

    private void cetak() {
        PrinterJob pj = PrinterJob.getPrinterJob();
        PageFormat pf = pj.defaultPage();
        pf.setOrientation(PageFormat.PORTRAIT);
        pj.setPrintable(this, pf);
        pj.setJobName("Partograf " + noRawat);
        if (pj.printDialog()) {
            try {
                pj.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Gagal cetak: " + ex.getMessage());
            }
        }
    }

    @Override
    public int print(Graphics g0, PageFormat pf, int index) throws PrinterException {
        if (index >= halaman.size()) return NO_SUCH_PAGE;
        Graphics2D g = (Graphics2D) g0;
        g.translate(pf.getImageableX(), pf.getImageableY());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        BufferedImage img = halaman.get(index);
        double s = Math.min(pf.getImageableWidth() / img.getWidth(), pf.getImageableHeight() / img.getHeight());
        g.drawImage(img, 0, 0, (int) (img.getWidth() * s), (int) (img.getHeight() * s), null);
        return PAGE_EXISTS;
    }

    private void simpanPng() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih folder tujuan");
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String dasar = "partograf_" + noRawat.replaceAll("[^A-Za-z0-9]", "");
            for (int i = 0; i < halaman.size(); i++) {
                javax.imageio.ImageIO.write(halaman.get(i), "png", new java.io.File(fc.getSelectedFile(), dasar + "_hal" + (i + 1) + ".png"));
            }
            JOptionPane.showMessageDialog(this, halaman.size() + " gambar tersimpan di " + fc.getSelectedFile());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan : " + e.getMessage());
        }
    }
}
