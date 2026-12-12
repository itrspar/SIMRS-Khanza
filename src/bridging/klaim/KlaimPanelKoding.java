package bridging.klaim;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import widget.TemaKhanza;

/**
 * [juli] Panel koding satu jenis (diagnosa/prosedur, iDRG/INACBG): kiri cari kode di master E-Klaim, kanan
 * daftar terpilih (utama, urutan, multiplicity). Pengganti 20 slot kd_diag/kd_psdr form lama.
 * Enter/klik ganda pada hasil cari = tambah; Delete pada daftar = hapus.
 */
public class KlaimPanelKoding extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int[] LEBAR_CARI = {65, 220, 170};

    private transient KlaimKoding koding;
    private transient KlaimRepo repo;
    private transient Supplier<KlaimKoding> sumberSimrs;
    private transient Supplier<List<KlaimKoding.Kode>> sumberSaran;
    private transient Runnable saatBerubah;
    private boolean terkunci = false;

    private final widget.TextBox tCari = new widget.TextBox();
    private final javax.swing.Timer jedaCari = new javax.swing.Timer(300, e -> cari(false));
    private int urutanCari = 0;
    private final widget.Button btnCari = tombol("Cari", "/picture/accept.png");
    private final widget.Button btnSaran = tombol("Saran", "/picture/Search-16x16.png");
    private final widget.Button btnSimrs = tombol("Ambil dari SJP", "/picture/Search-16x16.png");
    private final widget.Button btnUtama = tombol("Jadikan utama", null);
    private final widget.Button btnNaik = tombol("▲", null);
    private final widget.Button btnTurun = tombol("▼", null);
    private final widget.Button btnHapus = tombol("Hapus", "/picture/stop_f2.png");
    private final JLabel lblJumlah = new JLabel();

    private final ModelCari modelCari = new ModelCari();
    private final ModelDaftar modelDaftar = new ModelDaftar();
    /** Tabel cari/saran: melebar mengikuti isi; bila lebih lebar dari panel muncul scroll ke samping. */
    private final widget.Table tbCari = new widget.Table() {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return !(getParent() instanceof javax.swing.JViewport) || getPreferredSize().width <= getParent().getWidth();
        }
    };
    private final widget.Table tbDaftar = new widget.Table();

    public KlaimPanelKoding(String judul, KlaimKoding awal) {
        super(new BorderLayout(4, 2));
        this.koding = awal;
        setOpaque(false);
        setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU), judul,
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Tahoma", Font.BOLD, 11), TemaKhanza.AKSEN));

        // ---- kiri: cari ----
        JPanel kiri = new JPanel(new BorderLayout(2, 2));
        kiri.setOpaque(false);
        JPanel atasKiri = new JPanel(new BorderLayout(3, 0));
        atasKiri.setOpaque(false);
        tCari.setPreferredSize(new Dimension(150, 23));
        tCari.putClientProperty("JTextField.placeholderText", "Ketik kode ICD / nama (min. 2 huruf)...");
        tCari.putClientProperty("JTextField.showClearButton", true);
        tCari.setToolTipText("Ketik kode atau nama lalu Enter; kosongkan untuk kembali ke saran");
        atasKiri.add(new JLabel("Cari : "), BorderLayout.WEST);
        atasKiri.add(tCari, BorderLayout.CENTER);
        JPanel tombolCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        tombolCari.setOpaque(false);
        tombolCari.add(btnCari);
        tombolCari.add(btnSaran);
        atasKiri.add(tombolCari, BorderLayout.EAST);
        kiri.add(atasKiri, BorderLayout.NORTH);
        tbCari.setModel(modelCari);
        aturTabel(tbCari, LEBAR_CARI);
        lebarIkutIsi(tbCari);
        tbCari.setToolTipText("Klik ganda / Enter untuk menambahkan");
        tbCari.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
                Component k = super.getTableCellRendererComponent(t, v, pilih, fokus, r, c);
                String s = v == null ? "" : v.toString();
                setToolTipText(s.isEmpty() ? "Klik ganda / Enter untuk menambahkan" : s); // teks panjang tetap terbaca
                int m = t.convertRowIndexToModel(r);
                if (modelCari.modeSaran && m >= 0 && m < modelCari.baris.size()) {
                    String ket = modelCari.baris.get(m).keterangan;
                    setToolTipText(KlaimSaran.penjelasan(ket));
                    // pengganti kode tak berlaku: oranye, supaya koder tahu harus memilih salah satu
                    if (!pilih) k.setForeground(ket != null && ket.startsWith("Ganti ") ? new Color(0xB45F06) : TemaKhanza.TEKS);
                } else if (!pilih) {
                    k.setForeground(TemaKhanza.TEKS);
                }
                return k;
            }
        });
        btnSaran.setToolTipText("Saran dari diagnosa/prosedur dokter, resume medis, dan riwayat klaim pasien");
        btnSaran.setVisible(false);
        widget.ScrollPane sc = new widget.ScrollPane();
        sc.setViewportView(tbCari);
        kiri.add(sc, BorderLayout.CENTER);

        // ---- kanan: daftar ----
        JPanel kanan = new JPanel(new BorderLayout(2, 2));
        kanan.setOpaque(false);
        JPanel tombolKanan = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        tombolKanan.setOpaque(false);
        tombolKanan.add(btnSimrs);
        if (awal.diagnosa) tombolKanan.add(btnUtama);
        tombolKanan.add(btnNaik);
        tombolKanan.add(btnTurun);
        tombolKanan.add(btnHapus);
        tombolKanan.add(lblJumlah);
        kanan.add(tombolKanan, BorderLayout.NORTH);
        tbDaftar.setModel(modelDaftar);
        int[] lebar = awal.diagnosa ? new int[]{55, 70, 330} : awal.idrg ? new int[]{70, 330, 55} : new int[]{70, 380};
        aturTabel(tbDaftar, lebar);
        tbDaftar.setDefaultRenderer(Object.class, new RendererDaftar());
        widget.ScrollPane sd = new widget.ScrollPane();
        sd.setViewportView(tbDaftar);
        kanan.add(sd, BorderLayout.CENTER);

        JPanel isi = new JPanel(new GridLayout(1, 2, 6, 0));
        isi.setOpaque(false);
        isi.add(kiri);
        isi.add(kanan);
        add(isi, BorderLayout.CENTER);

        btnCari.addActionListener(e -> cari());
        btnSaran.addActionListener(e -> {
            tCari.setText("");
            muatSaran();
        });
        // cari otomatis 300 ms setelah ketikan terakhir (tanpa menekan tombol)
        jedaCari.setRepeats(false);
        tCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { jedaCari.restart(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { jedaCari.restart(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { }
        });
        tCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    jedaCari.stop();
                    cari();
                }
                else if (e.getKeyCode() == KeyEvent.VK_DOWN && tbCari.getRowCount() > 0) {
                    tbCari.requestFocus();
                    tbCari.setRowSelectionInterval(0, 0);
                }
            }
        });
        tbCari.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) tambahTerpilih();
            }
        });
        tbCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.consume();
                    tambahTerpilih();
                }
            }
        });
        tbDaftar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (terkunci) return;
                int i = tbDaftar.getSelectedRow();
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    hapus();
                } else if (e.isAltDown() && e.getKeyCode() == KeyEvent.VK_UP) {
                    e.consume();
                    geser(-1);
                } else if (e.isAltDown() && e.getKeyCode() == KeyEvent.VK_DOWN) {
                    e.consume();
                    geser(1);
                } else if (koding.diagnosa && (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_U) && i >= 0) {
                    e.consume();
                    String alasan = koding.jadikanUtama(i);
                    if (alasan != null) JOptionPane.showMessageDialog(KlaimPanelKoding.this, alasan, "Diagnosa utama", JOptionPane.WARNING_MESSAGE);
                    berubah(i);
                } else if (!koding.diagnosa && koding.idrg && i >= 0) {
                    char ch = e.getKeyChar();
                    if (ch == '+' || ch == '=' || e.getKeyCode() == KeyEvent.VK_ADD) {
                        e.consume();
                        KlaimKoding.Kode k = koding.daftar.get(i);
                        k.jumlah = Math.min(99, k.jumlah + 1);
                        berubah(i);
                    } else if (ch == '-' || e.getKeyCode() == KeyEvent.VK_SUBTRACT) {
                        e.consume();
                        KlaimKoding.Kode k = koding.daftar.get(i);
                        k.jumlah = Math.max(1, k.jumlah - 1);
                        berubah(i);
                    }
                }
            }
        });
        btnHapus.addActionListener(e -> hapus());
        btnNaik.addActionListener(e -> geser(-1));
        btnTurun.addActionListener(e -> geser(1));
        btnUtama.addActionListener(e -> {
            int i = tbDaftar.getSelectedRow();
            if (i < 0) return;
            String alasan = koding.jadikanUtama(i);
            if (alasan != null) JOptionPane.showMessageDialog(this, alasan, "Diagnosa utama", JOptionPane.WARNING_MESSAGE);
            berubah(i);
        });
        btnSimrs.addActionListener(e -> ambilSimrs());
        btnNaik.setToolTipText("Naikkan urutan (Alt+Panah Atas)");
        btnTurun.setToolTipText("Turunkan urutan (Alt+Panah Bawah)");
        btnHapus.setToolTipText("Hapus kode terpilih (Delete)");
        tbDaftar.setToolTipText(awal.diagnosa
                ? "Alt+Atas/Bawah: geser urutan · Spasi/U: jadikan utama · Delete: hapus"
                : awal.idrg
                ? "Alt+Atas/Bawah: geser urutan · +/- atau klik ganda Jumlah: ubah jumlah · Delete: hapus"
                : "Alt+Atas/Bawah: geser urutan · Delete: hapus");
        perbaruiLabel();
    }

    private static widget.Button tombol(String teks, String ikon) {
        widget.Button b = new widget.Button();
        b.setText(teks);
        if (ikon != null) {
            try {
                b.setIcon(new javax.swing.ImageIcon(KlaimPanelKoding.class.getResource(ikon)));
            } catch (Exception e) {
                // ikon tidak wajib
            }
        }
        b.setPreferredSize(new Dimension(b.getPreferredSize().width, 23));
        return b;
    }

    /** Lebar kolom = teks terpanjang (minimal lebar bawaan), agar Sumber/Deskripsi panjang bisa digeser, bukan terpotong. */
    private static void lebarIkutIsi(JTable t) {
        for (int c = 0; c < t.getColumnCount(); c++) {
            javax.swing.table.TableColumn k = t.getColumnModel().getColumn(c);
            int w = k.getPreferredWidth();
            for (int r = 0; r < Math.min(t.getRowCount(), 200); r++) {
                Component x = t.prepareRenderer(t.getCellRenderer(r, c), r, c);
                w = Math.max(w, x.getPreferredSize().width + 12);
            }
            if (w > k.getMaxWidth()) continue; // kolom pendek (Kode) tetap
            k.setPreferredWidth(w);
        }
    }

    private static void aturTabel(JTable t, int[] lebar) {
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // sisa lebar ke kolom tanpa batas (Deskripsi)
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        for (int i = 0; i < lebar.length && i < t.getColumnCount(); i++) {
            javax.swing.table.TableColumn k = t.getColumnModel().getColumn(i);
            k.setPreferredWidth(lebar[i]);
            if (lebar[i] <= 80) k.setMaxWidth(lebar[i] + 15); // kolom pendek tetap pendek; Deskripsi yang melebar
        }
    }

    // ------------------------------------------------------------------ API

    public void setRepo(KlaimRepo repo) {
        this.repo = repo;
    }

    /** Sumber "Ambil dari SIMRS" (dijalankan di latar); null = tombol disembunyikan. */
    public void setSumberSimrs(Supplier<KlaimKoding> sumber) {
        this.sumberSimrs = sumber;
        btnSimrs.setVisible(sumber != null);
    }

    /** Sumber saran (dijalankan di latar); null = tanpa saran. Saran tampil di tabel kiri saat kotak cari kosong. */
    public void setSumberSaran(Supplier<List<KlaimKoding.Kode>> sumber) {
        this.sumberSaran = sumber;
        btnSaran.setVisible(sumber != null);
    }

    /** Muat ulang saran (mis. setelah data kunjungan dimuat). */
    public void muatSaran() {
        if (sumberSaran == null) return;
        final Supplier<List<KlaimKoding.Kode>> s = sumberSaran;
        new Thread(() -> {
            List<KlaimKoding.Kode> hasil;
            try {
                hasil = s.get();
            } catch (Exception e) {
                System.out.println("Notif KlaimPanelKoding.saran : " + e);
                hasil = new ArrayList<KlaimKoding.Kode>();
            }
            final List<KlaimKoding.Kode> h = hasil;
            SwingUtilities.invokeLater(() -> {
                if (!tCari.getText().trim().isEmpty()) return; // petugas sudah mulai mencari
                modelCari.isi(saring(h), true);
                aturTabel(tbCari, LEBAR_CARI);
                lebarIkutIsi(tbCari);
            });
        }, "klaim-saran-icd").start();
    }

    /** Buang saran yang sudah ada di daftar koding. */
    private List<KlaimKoding.Kode> saring(List<KlaimKoding.Kode> l) {
        List<KlaimKoding.Kode> h = new ArrayList<KlaimKoding.Kode>();
        for (KlaimKoding.Kode k : l) if (!koding.ada(k.kode)) h.add(k);
        return h;
    }

    public void setSaatBerubah(Runnable r) {
        this.saatBerubah = r;
    }

    public void setKoding(KlaimKoding k) {
        this.koding = k;
        modelDaftar.fireTableStructureChanged();
        int[] lebar = k.diagnosa ? new int[]{55, 70, 330} : k.idrg ? new int[]{70, 330, 55} : new int[]{70, 380};
        aturTabel(tbDaftar, lebar);
        perbaruiLabel();
        if (sumberSaran != null && tCari.getText().trim().isEmpty()) muatSaran();
    }

    public KlaimKoding getKoding() {
        if (tbDaftar.isEditing()) tbDaftar.getCellEditor().stopCellEditing();
        return koding;
    }

    public void setTerkunci(boolean kunci) {
        terkunci = kunci;
        for (Component c : new Component[]{tCari, btnCari, btnSaran, btnSimrs, btnUtama, btnNaik, btnTurun, btnHapus, tbCari}) c.setEnabled(!kunci);
        modelDaftar.fireTableDataChanged();
    }

    // ------------------------------------------------------------------ aksi

    private void cari() {
        cari(true);
    }

    /**
     * @param dariEnter true = Enter/tombol Cari: fokus pindah ke hasil, hasil tunggal langsung ditambahkan.
     *                  false = saat mengetik: hanya menampilkan hasil, fokus tetap di kotak cari.
     */
    private void cari(final boolean dariEnter) {
        if (repo == null || terkunci) return;
        final String kata = tCari.getText().trim();
        if (kata.isEmpty() && sumberSaran != null) {
            muatSaran();
            return;
        }
        if (!dariEnter && kata.length() < 2) return;
        final String sistem = koding.sistem();
        final int urutan = ++urutanCari;
        new Thread(() -> {
            List<KlaimKoding.Kode> hasil = repo.cariIcd(sistem, kata, 50);
            SwingUtilities.invokeLater(() -> {
                if (urutan != urutanCari) return; // sudah ada ketikan yang lebih baru
                modelCari.isi(hasil, false);
                aturTabel(tbCari, LEBAR_CARI);
                lebarIkutIsi(tbCari);
                if (!dariEnter) {
                    if (!hasil.isEmpty()) tbCari.setRowSelectionInterval(0, 0);
                } else if (hasil.size() == 1) {
                    tbCari.setRowSelectionInterval(0, 0);
                    tambahTerpilih();
                } else if (!hasil.isEmpty()) {
                    tbCari.requestFocus();
                    tbCari.setRowSelectionInterval(0, 0);
                }
            });
        }, "klaim-cari-icd").start();
    }

    private void tambahTerpilih() {
        int i = tbCari.getSelectedRow();
        if (i < 0 || terkunci) return;
        KlaimKoding.Kode m = modelCari.baris.get(tbCari.convertRowIndexToModel(i));
        KlaimKoding.Kode k = new KlaimKoding.Kode(m.kode, m.nama);
        k.accpdx = m.accpdx;
        k.valid = m.valid;
        k.asterisk = m.asterisk;
        if (modelCari.modeSaran && !koding.diagnosa) k.jumlah = Math.max(1, m.jumlah);
        String alasan = koding.tambah(k);
        if (alasan != null) {
            JOptionPane.showMessageDialog(this, alasan, "Tambah kode", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (modelCari.modeSaran) {
            modelCari.baris.remove(m);
            modelCari.fireTableDataChanged();
            if (tbCari.getRowCount() > 0) {
                int j = Math.min(i, tbCari.getRowCount() - 1);
                tbCari.setRowSelectionInterval(j, j);
            }
        }
        berubah(koding.daftar.size() - 1);
        tCari.requestFocus();
        tCari.selectAll();
    }

    private void hapus() {
        int i = tbDaftar.getSelectedRow();
        if (i < 0 || terkunci) return;
        koding.hapus(i);
        berubah(Math.min(i, koding.daftar.size() - 1));
    }

    private void geser(int arah) {
        int i = tbDaftar.getSelectedRow();
        if (i < 0 || terkunci) return;
        koding.geser(i, arah);
        berubah(Math.max(0, Math.min(koding.daftar.size() - 1, i + arah)));
    }

    private void ambilSimrs() {
        if (sumberSimrs == null || terkunci) return;
        if (!koding.daftar.isEmpty() && JOptionPane.showConfirmDialog(this,
                "Daftar sekarang akan diganti dengan " + (koding.diagnosa ? "diagnosa" : "prosedur") + " dari SJP dokter (bila kosong: dari SIMRS). Lanjutkan?",
                "Ambil dari SJP", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        new Thread(() -> {
            KlaimKoding k = sumberSimrs.get();
            SwingUtilities.invokeLater(() -> {
                if (k == null) return;
                setKoding(k);
                berubah(-1);
            });
        }, "klaim-ambil-simrs").start();
    }

    private void berubah(int pilih) {
        modelDaftar.fireTableDataChanged();
        if (pilih >= 0 && pilih < tbDaftar.getRowCount()) tbDaftar.setRowSelectionInterval(pilih, pilih);
        perbaruiLabel();
        if (saatBerubah != null) saatBerubah.run();
    }

    private void perbaruiLabel() {
        lblJumlah.setText("  " + koding.daftar.size() + " kode");
    }

    // ------------------------------------------------------------------ model

    private static final class ModelCari extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        transient List<KlaimKoding.Kode> baris = new ArrayList<KlaimKoding.Kode>();
        boolean modeSaran = false;

        void isi(List<KlaimKoding.Kode> b, boolean saran) {
            baris = b;
            boolean ganti = saran != modeSaran;
            modeSaran = saran;
            if (ganti) fireTableStructureChanged();
            else fireTableDataChanged();
        }

        public int getRowCount() { return baris.size(); }
        public int getColumnCount() { return 3; }

        @Override
        public String getColumnName(int c) {
            return c == 0 ? (modeSaran ? "Saran" : "Kode") : c == 1 ? "Deskripsi" : modeSaran ? "Alasan disarankan" : "Keterangan";
        }

        public Object getValueAt(int r, int c) {
            KlaimKoding.Kode k = baris.get(r);
            if (c == 0) return k.kode + (!modeSaran || k.jumlah <= 1 ? "" : " x" + k.jumlah);
            if (c == 1) return k.nama;
            if (modeSaran) return KlaimSaran.labelMudah(k.keterangan);
            if ("0".equals(k.valid)) return "tidak berlaku";
            return "N".equalsIgnoreCase(k.accpdx) ? "tidak boleh utama" : "";
        }
    }

    private final class ModelDaftar extends AbstractTableModel {
        private static final long serialVersionUID = 1L;

        public int getRowCount() { return koding == null ? 0 : koding.daftar.size(); }

        public int getColumnCount() {
            return koding.diagnosa ? 3 : koding.idrg ? 3 : 2;
        }

        @Override
        public String getColumnName(int c) {
            if (koding.diagnosa) return c == 0 ? "Utama" : c == 1 ? "Kode" : "Deskripsi";
            return c == 0 ? "Kode" : c == 1 ? "Deskripsi" : "Jumlah";
        }

        @Override
        public Class<?> getColumnClass(int c) {
            if (koding.diagnosa && c == 0) return Boolean.class;
            if (!koding.diagnosa && koding.idrg && c == 2) return Integer.class;
            return String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            if (terkunci) return false;
            return (koding.diagnosa && c == 0) || (!koding.diagnosa && koding.idrg && c == 2);
        }

        public Object getValueAt(int r, int c) {
            KlaimKoding.Kode k = koding.daftar.get(r);
            if (koding.diagnosa) return c == 0 ? (Object) k.utama : c == 1 ? k.kode : k.nama;
            return c == 0 ? k.kode : c == 1 ? (Object) k.nama : (Object) k.jumlah;
        }

        @Override
        public void setValueAt(Object v, int r, int c) {
            if (koding.diagnosa && c == 0) {
                if (Boolean.TRUE.equals(v)) {
                    String alasan = koding.jadikanUtama(r);
                    if (alasan != null) JOptionPane.showMessageDialog(KlaimPanelKoding.this, alasan, "Diagnosa utama", JOptionPane.WARNING_MESSAGE);
                }
                berubah(r);
            } else if (c == 2) {
                int n = v instanceof Integer ? (Integer) v : 1;
                koding.daftar.get(r).jumlah = Math.max(1, Math.min(99, n));
                berubah(r);
            }
        }
    }

    /** Diagnosa utama tebal; kode tidak berlaku merah. */
    private final class RendererDaftar extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            Component k = super.getTableCellRendererComponent(t, v, pilih, fokus, r, c);
            if (r < koding.daftar.size()) {
                KlaimKoding.Kode x = koding.daftar.get(r);
                k.setFont(k.getFont().deriveFont(x.utama ? Font.BOLD : Font.PLAIN));
                if (!pilih) {
                    k.setForeground("0".equals(x.valid) ? new Color(0xB00020) : TemaKhanza.TEKS);
                    k.setBackground(x.utama ? new Color(0xEAF4FA) : (r % 2 == 1 ? TemaKhanza.ZEBRA : Color.WHITE));
                }
            }
            return k;
        }
    }
}
