package setting;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

/**
 * [juli] Cari / sorot kolom hak akses pada tabel centang (Setup User).
 *
 * Pemasangan cukup satu baris di form, setelah tabel & model terpasang:
 * <pre>CariKolomHakAkses.pasang(tbUser, panelGlass7, 4); // [juli]</pre>
 *
 * Kelas ini sengaja berdiri sendiri (tidak memakai variabel internal form) supaya
 * tidak tersentuh sinkron upstream; bila DlgUser diganti, cukup pasang baris di atas lagi.
 *
 * Catatan penting: kolom TIDAK dihapus dari tabel; kolom yang disembunyikan hanya
 * dibuat lebar 0, karena DlgUser (tombol Ganti) membaca tbUser.getValueAt(i,N) per
 * indeks tampilan. Untuk alasan yang sama, geser urutan kolom (drag header) dimatikan.
 */
public final class CariKolomHakAkses {
    private static final Color WARNA_SOROT = new Color(255, 236, 150);

    private final JTable tabel;
    private final int kolomTetap;
    private final widget.TextBox TCariAkses = new widget.TextBox();
    private final widget.CekBox ChkHanyaCocok = new widget.CekBox();
    private final widget.Label LCocokAkses = new widget.Label();
    private final Set<Integer> kolomCocok = new HashSet<>();
    private final SorotCheckBoxRenderer rendererSorot = new SorotCheckBoxRenderer();
    private final int[] lebarAsliKolom;

    /**
     * @param tabel      tabel hak akses (model sudah terpasang, lebar kolom sudah diatur)
     * @param panel      panel tempat isian pencarian ditambahkan (mis. bar Key Word)
     * @param kolomTetap jumlah kolom awal yang bukan hak akses (selalu tampil, tidak dicari)
     */
    public static CariKolomHakAkses pasang(JTable tabel, JPanel panel, int kolomTetap) {
        return new CariKolomHakAkses(tabel, panel, kolomTetap);
    }

    private CariKolomHakAkses(JTable tabel, JPanel panel, int kolomTetap) {
        this.tabel = tabel;
        this.kolomTetap = kolomTetap;
        tabel.getTableHeader().setReorderingAllowed(false);

        TableColumnModel cm = tabel.getColumnModel();
        lebarAsliKolom = new int[cm.getColumnCount()];
        for (int k = 0; k < lebarAsliKolom.length; k++) {
            lebarAsliKolom[cm.getColumn(k).getModelIndex()] = cm.getColumn(k).getPreferredWidth();
        }

        // Header kolom yang cocok: latar kuning & tebal
        final TableCellRenderer headerAsli = tabel.getTableHeader().getDefaultRenderer();
        tabel.getTableHeader().setDefaultRenderer((t, nilai, dipilih, fokus, baris, kolom) -> {
            Component c = headerAsli.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);
            if (kolomCocok.contains(t.convertColumnIndexToModel(kolom))) {
                c.setBackground(WARNA_SOROT);
                c.setForeground(Color.BLACK);
                c.setFont(c.getFont().deriveFont(Font.BOLD));
                if (c instanceof JComponent) ((JComponent) c).setOpaque(true);
            } else {
                c.setFont(t.getTableHeader().getFont());
            }
            return c;
        });

        widget.Label judul = new widget.Label();
        judul.setText("Hak Akses :");
        judul.setPreferredSize(new Dimension(70, 23));
        TCariAkses.setPreferredSize(new Dimension(200, 23));
        TCariAkses.setToolTipText("Ketik nama menu, mis. \"[A]Rawat Inap\" atau \"rawat inap\". Pisahkan dengan koma untuk beberapa menu sekaligus. Esc = kosongkan.");
        ChkHanyaCocok.setText("Yang cocok saja");
        ChkHanyaCocok.setOpaque(false);
        ChkHanyaCocok.setToolTipText("Sembunyikan kolom hak akses lain");
        LCocokAkses.setPreferredSize(new Dimension(90, 23));

        panel.add(judul);
        panel.add(TCariAkses);
        panel.add(ChkHanyaCocok);
        panel.add(LCocokAkses);
        panel.revalidate();

        final Timer jeda = new Timer(250, e -> terapkan(true));
        jeda.setRepeats(false);
        TCariAkses.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { jeda.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { jeda.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { jeda.restart(); }
        });
        TCariAkses.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    jeda.stop();
                    terapkan(true);
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    TCariAkses.setText("");
                }
            }
        });
        ChkHanyaCocok.addActionListener(e -> terapkan(false));
    }

    /** Isi kata kunci dari luar (mis. untuk uji). */
    public void cari(String teks, boolean hanyaCocok) {
        TCariAkses.setText(teks);
        ChkHanyaCocok.setSelected(hanyaCocok);
        terapkan(true);
    }

    /** Jumlah kolom yang cocok dengan pencarian terakhir. */
    public int jumlahCocok() {
        return kolomCocok.size();
    }

    private void terapkan(boolean gulirKeHasil) {
        String teks = TCariAkses.getText().trim().toLowerCase();
        TableModel model = tabel.getModel();
        kolomCocok.clear();
        if (!teks.isEmpty()) {
            String[] kataKunci = teks.split(",");
            for (int k = kolomTetap; k < model.getColumnCount(); k++) {
                String nama = model.getColumnName(k).toLowerCase();
                for (String kunci : kataKunci) {
                    kunci = kunci.trim();
                    if (kunci.isEmpty()) continue;
                    boolean semuaKata = true;
                    for (String kata : kunci.split("\\s+")) {
                        if (!nama.contains(kata)) { semuaKata = false; break; }
                    }
                    if (semuaKata) { kolomCocok.add(k); break; }
                }
            }
        }

        boolean sembunyikan = ChkHanyaCocok.isSelected() && !teks.isEmpty();
        TableColumnModel cm = tabel.getColumnModel();
        FontMetrics fmTebal = tabel.getTableHeader().getFontMetrics(
                tabel.getTableHeader().getFont().deriveFont(Font.BOLD));
        for (int v = 0; v < cm.getColumnCount(); v++) {
            TableColumn kol = cm.getColumn(v);
            int m = kol.getModelIndex();
            if (m < kolomTetap) continue;
            int lebarAsli = m < lebarAsliKolom.length ? lebarAsliKolom[m] : 75;
            boolean cocok = kolomCocok.contains(m);
            kol.setCellRenderer(cocok ? rendererSorot : null);
            if (sembunyikan && !cocok) {
                kol.setMinWidth(0);
                kol.setMaxWidth(0);
                kol.setPreferredWidth(0);
            } else {
                kol.setMaxWidth(Integer.MAX_VALUE);
                kol.setMinWidth(15);
                // kolom yang cocok dilebarkan supaya judulnya terbaca utuh
                kol.setPreferredWidth(cocok
                        ? Math.max(lebarAsli, fmTebal.stringWidth(String.valueOf(kol.getHeaderValue())) + 16)
                        : lebarAsli);
            }
        }

        LCocokAkses.setText(teks.isEmpty() ? "" : kolomCocok.size() + " kolom");
        tabel.getTableHeader().repaint();
        tabel.repaint();

        if (gulirKeHasil && !kolomCocok.isEmpty()) {
            for (int v = 0; v < cm.getColumnCount(); v++) {
                if (kolomCocok.contains(cm.getColumn(v).getModelIndex())) {
                    final int vk = v;
                    SwingUtilities.invokeLater(() -> {
                        Rectangle r = tabel.getCellRect(0, vk, true);
                        r.height = 1;
                        tabel.scrollRectToVisible(r);
                    });
                    break;
                }
            }
        }
    }

    /** Renderer checkbox tersendiri berlatar kuning (tidak memakai renderer bawaan
     *  supaya warnanya tidak merembes ke kolom lain). */
    private static final class SorotCheckBoxRenderer extends JCheckBox implements TableCellRenderer {
        SorotCheckBoxRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorderPainted(false);
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
            setSelected(Boolean.TRUE.equals(nilai));
            setBackground(dipilih ? t.getSelectionBackground() : WARNA_SOROT);
            setForeground(dipilih ? t.getSelectionForeground() : t.getForeground());
            return this;
        }
    }
}
