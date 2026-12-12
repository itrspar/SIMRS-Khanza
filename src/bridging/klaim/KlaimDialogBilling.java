package bridging.klaim;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import widget.TemaKhanza;

/**
 * [juli] "Analisa dari Billing" interaktif: item billing satu kunjungan, tiap item diarahkan otomatis ke salah satu
 * dari 18 komponen tarif E-Klaim ({@link KlaimMuat#klasifikasiItemBilling}). Petugas memeriksa tebakan, mengganti
 * komponen dengan sekali klik pada pil warna, lalu "Terapkan ke Tarif" (baru tersimpan setelah Simpan data klaim).
 * Hanya membaca tabel billing; tidak menulis apa pun.
 */
public class KlaimDialogBilling extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final Color ORANYE = new Color(0xB4, 0x5F, 0x06), ABU = new Color(0x6B, 0x6B, 0x6B),
            HIJAU = new Color(0x2E, 0x7D, 0x32), MERAH = new Color(0xB0, 0x00, 0x20), DIINGAT = new Color(0x00, 0x79, 0x6B);

    /** Nama komponen sesuai urutan {@link KlaimData#KUNCI_TARIF}. */
    static final String[] NAMA_KOMPONEN = {"Prosedur non bedah", "Prosedur bedah", "Konsultasi", "Tenaga ahli", "Keperawatan",
        "Penunjang", "Radiologi", "Laboratorium", "Pelayanan darah", "Rehabilitasi", "Kamar/akomodasi", "Rawat intensif",
        "Obat", "Obat kronis", "Obat kemoterapi", "Alkes", "BMHP", "Sewa alat"};
    private static final String ABAIKAN = "Abaikan (bukan tarif RS)";

    /** Warna pil per komponen: latar pastel, teks gelap dengan rona sama. */
    private static final Color[] LATAR = new Color[18], TEKS = new Color[18];
    static {
        for (int i = 0; i < 18; i++) {
            float h = (i * 0.0555f + 0.02f) % 1f;
            LATAR[i] = Color.getHSBColor(h, 0.22f, 0.98f);
            TEKS[i] = Color.getHSBColor(h, 0.85f, 0.38f);
        }
    }

    /** Satu baris billing. {@code otomatis}/{@code pilih} = kunci komponen, null = diabaikan. */
    static final class Item {
        String nama = "", status = "";
        double biaya;
        String otomatis, pilih;
        boolean pasti;
        /** Tebakan perkiraan yang sudah diperiksa/disetujui petugas. */
        boolean dicek;
        /** >0 = komponen diambil dari ingatan koreksi petugas (jumlah koreksi); {@code aturan} = tebakan aturan bawaan. */
        int diingat;
        String aturan, ingatTerakhir = "";
    }

    private final List<Item> semua;
    private final List<Item> tampil = new ArrayList<Item>();
    private final Map<String, String> sekarang;
    private final ModelItem modelItem = new ModelItem();
    private final widget.Table tbItem = new widget.Table();
    private final widget.TextBox tCari = new widget.TextBox();
    private final JToggleButton fSemua = new JToggleButton(), fCek = new JToggleButton(), fUbah = new JToggleButton();
    private final JLabel lblDipilih = new JLabel(" ");
    private final JLabel lblTotal = new JLabel(" ");
    private final widget.Button btnPindah = tombol("Pindahkan ke…", "/picture/inventaris.png");
    private final widget.Button btnSetuju = tombol("Setujui semua tebakan", "/picture/accept.png");
    private Map<String, String> hasil; // null = dibatalkan

    // ------------------------------------------------------------------ baca billing

    /** Baca item billing satu kunjungan (hanya baris bernilai) beserta klasifikasi otomatisnya. */
    static List<Item> bacaItem(Connection conn, String noRawat) {
        return bacaItem(conn, noRawat, KlaimBelajarBilling.baca(conn));
    }

    /** @param ingatan hasil {@link KlaimBelajarBilling#baca}: koreksi petugas sebelumnya mengalahkan aturan bawaan */
    static List<Item> bacaItem(Connection conn, String noRawat, Map<String, KlaimBelajarBilling.Ingatan> ingatan) {
        List<Item> l = new ArrayList<Item>();
        if (conn == null || noRawat == null || noRawat.trim().isEmpty()) return l;
        try (PreparedStatement ps = conn.prepareStatement(
                "select nm_perawatan, status, totalbiaya from billing where no_rawat=? order by noindex")) {
            ps.setString(1, noRawat.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Item it = new Item();
                    it.nama = rs.getString(1) == null ? "" : rs.getString(1).trim();
                    it.status = rs.getString(2) == null ? "" : rs.getString(2).trim();
                    it.biaya = rs.getDouble(3);
                    if (it.biaya == 0 || it.nama.isEmpty()) continue; // sama dengan analisaTarifBilling
                    it.otomatis = KlaimMuat.klasifikasiItemBilling(it.nama, it.status);
                    it.pilih = it.otomatis;
                    it.pasti = pasti(it.nama, it.status);
                    terapkanIngatan(it, ingatan);
                    l.add(it);
                }
            }
        } catch (Exception e) {
            System.out.println("Notif KlaimDialogBilling baca : " + e);
        }
        return l;
    }


    /** Pakai koreksi petugas sebelumnya (bila ada) sebagai tebakan otomatis; dianggap pasti (tidak perlu dicek lagi). */
    static void terapkanIngatan(Item it, Map<String, KlaimBelajarBilling.Ingatan> ingatan) {
        it.aturan = it.otomatis;
        KlaimBelajarBilling.Ingatan ig = ingatan == null ? null : ingatan.get(KlaimBelajarBilling.kunci(it.nama, it.status));
        if (ig == null || ig.jumlah <= 0) return;
        it.otomatis = ig.komponen;
        it.pilih = ig.komponen;
        it.diingat = ig.jumlah;
        it.ingatTerakhir = ig.terakhir == null ? "" : ig.terakhir;
        it.pasti = true;
    }

    /** Tebakan "pasti": tag eksplisit atau jenis billing yang jelas; selebihnya hanya perkiraan dari kata kunci. */
    static boolean pasti(String nama, String status) {
        String n = nama.toLowerCase(Locale.ROOT), s = status.toLowerCase(Locale.ROOT);
        for (String tag : new String[]{"(pnb)", "(ksl)", "(tdp)", "(psb)", "(png)", "(drh)", "(bmhp)", "(alm)", "(hrp)", "(alkes)", "(kronis)", "(kemo)"}) {
            if (n.contains(tag)) return true;
        }
        switch (s) {
            case "operasi": case "radiologi": case "laborat": case "obat": case "retur obat": case "resep pulang":
            case "kamar": case "harian": // registrasi/administrasi/service: rajal tak punya komponen kamar → perlu dicek
                return true;
            default:
                return false;
        }
    }

    // ------------------------------------------------------------------ dialog

    /** @param sekarang isi 18 isian tarif di form saat ini (kunci → teks angka), untuk perbandingan */
    public KlaimDialogBilling(java.awt.Window pemilik, String pasien, List<Item> items, Map<String, String> sekarang) {
        super(pemilik, "Analisa dari Billing", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.semua = items;
        this.sekarang = sekarang;

        widget.InternalFrame bingkai = new widget.InternalFrame();
        bingkai.setLayout(new BorderLayout());
        bingkai.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU),
                "::[ Analisa Billing → Tarif iDRG" + (pasien == null || pasien.isEmpty() ? "" : " — " + pasien) + " ]::",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Tahoma", 0, 11), new Color(50, 50, 50)));

        bingkai.add(buatAtas(), BorderLayout.NORTH);

        // ---- kiri: daftar item
        tbItem.setModel(modelItem);
        tbItem.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tbItem.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN); // kolom Alasan mengisi sisa lebar
        tbItem.setRowHeight(36);
        int[] lebarItem = {78, 215, 78, 170, 215};
        for (int i = 0; i < lebarItem.length; i++) {
            tbItem.getColumnModel().getColumn(i).setPreferredWidth(lebarItem[i]);
            if (i < lebarItem.length - 1) tbItem.getColumnModel().getColumn(i).setMinWidth(lebarItem[i]); // hanya Alasan yang melebar
        }
        tbItem.setDefaultRenderer(Object.class, new PenampilItem());
        tbItem.getColumnModel().getColumn(0).setCellRenderer(new PenampilStatus());
        tbItem.getColumnModel().getColumn(3).setCellRenderer(new PenampilPil());
        tbItem.getSelectionModel().addListSelectionListener(e -> perbaruiAksi());
        tbItem.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { klikKanan(e); }
            @Override public void mouseReleased(MouseEvent e) { klikKanan(e); }
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1 || e.isPopupTrigger()) return;
                int r = tbItem.rowAtPoint(e.getPoint()), c = tbItem.columnAtPoint(e.getPoint());
                // klik pada pil komponen (tanpa Ctrl/Shift) atau klik ganda di baris mana pun → menu pilihan
                boolean pengubah = e.isControlDown() || e.isShiftDown();
                if (r >= 0 && !pengubah && (c == 3 || e.getClickCount() == 2)) menuPindah(tbItem, e.getX(), e.getY(), itemTerkait(r));
            }
        });
        tbItem.getInputMap(javax.swing.JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ENTER, 0), "pindah");
        tbItem.getActionMap().put("pindah", new javax.swing.AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int r = tbItem.getSelectedRow();
                if (r < 0) return;
                java.awt.Rectangle rc = tbItem.getCellRect(r, 3, true);
                menuPindah(tbItem, rc.x, rc.y + rc.height, terpilih());
            }
        });
        widget.ScrollPane gulirItem = new widget.ScrollPane();
        gulirItem.setViewportView(tbItem);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(buatFilter(), BorderLayout.NORTH);
        kiri.add(gulirItem, BorderLayout.CENTER);
        kiri.add(buatAksi(), BorderLayout.SOUTH);

        // [12 Des] panel "Perubahan isian tarif" dibuang atas permintaan user; total tarif tetap di bar bawah
        bingkai.add(kiri, BorderLayout.CENTER);

        // ---- bawah: total tarif (kiri) + tombol (kanan)
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        lblTotal.setFont(new Font("Tahoma", 0, 11));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        bawah.add(lblTotal, BorderLayout.CENTER);
        JPanel tombolBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 9));
        tombolBawah.setOpaque(false);
        bawah.add(tombolBawah, BorderLayout.EAST);
        widget.Button btnReset = tombol("Kembalikan ke otomatis", "/picture/inventaris.png");
        widget.Button btnTerapkan = tombol("Terapkan ke Tarif", "/picture/accept.png");
        widget.Button btnBatal = tombol("Batal", "/picture/exit.png");
        btnTerapkan.setFont(btnTerapkan.getFont().deriveFont(Font.BOLD));
        btnReset.setToolTipText("Batalkan semua perubahan dan persetujuan; kembali ke tebakan otomatis");
        btnTerapkan.setToolTipText("Isi 18 komponen tarif di form (belum tersimpan sebelum Simpan data klaim)");
        btnReset.addActionListener(e -> {
            for (Item it : semua) { it.pilih = it.otomatis; it.dicek = false; }
            segarkan();
        });
        btnTerapkan.addActionListener(e -> terapkan());
        btnBatal.addActionListener(e -> dispose());
        tombolBawah.add(btnReset);
        tombolBawah.add(btnTerapkan);
        tombolBawah.add(btnBatal);
        bingkai.add(bawah, BorderLayout.SOUTH);
        getContentPane().add(bingkai);

        segarkan();
        setSize(1080, 640);
        setLocationRelativeTo(pemilik);
    }

    private final JLabel lblPanduan = new JLabel();

    /** Panduan 3 langkah + pengingat item yang belum dicek. */
    private JPanel buatAtas() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        lblPanduan.setFont(new Font("Tahoma", 0, 11));
        lblPanduan.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));
        p.add(lblPanduan, BorderLayout.CENTER);
        return p;
    }

    private void perbaruiPanduan() {
        int n = perluDicek().size();
        lblPanduan.setText("<html><b>1.</b> Periksa kolom <b>Masuk ke komponen</b> — klik bila kurang tepat &nbsp;&nbsp; "
                + "<b>2.</b> Tekan <b>Terapkan ke Tarif</b> &nbsp;&nbsp; <font color='#00796B'>Koreksi Anda diingat untuk kunjungan berikutnya</font>"
                + (n > 0 ? " &nbsp;&nbsp;<font color='#B45F06'><b>· " + n + " item berlabel CEK belum diperiksa</b></font>"
                        : " &nbsp;&nbsp;<font color='#2E7D32'><b>· semua item sudah diperiksa</b></font>") + "</html>");
    }

    /** Alasan tebakan otomatis, dalam kalimat untuk petugas. */
    static String alasan(Item it) {
        String s = it.status.toLowerCase(Locale.ROOT), n = it.nama.toLowerCase(Locale.ROOT);
        if (it.diingat > 0) {
            return "Diingat dari koreksi petugas (" + it.diingat + "x" + (it.ingatTerakhir.length() >= 10 ? ", terakhir " + it.ingatTerakhir.substring(0, 10) : "") + ")";
        }
        if (it.otomatis == null) return "Bukan tarif RS (baris judul/potongan/selisih)";
        if (n.matches(".*\\((pnb|ksl|tdp|psb|png|drh|bmhp|alm|hrp|alkes|kronis|kemo)\\).*")) return "Tag pada nama tarif";
        if (it.pasti) return "Jenis billing \"" + it.status + "\"";
        if (s.equals("registrasi") || s.equals("administrasi") || s.equals("service")) {
            return "Biaya " + it.status.toLowerCase(Locale.ROOT) + ": rawat jalan tidak punya komponen kamar — tentukan sendiri";
        }
        if (s.contains("dokter") && "konsultasi".equals(it.otomatis)) return "Jasa dokter → biasanya Konsultasi (pola koder RS)";
        if (s.contains("paramedis") && "keperawatan".equals(it.otomatis)) return "Tindakan perawat/bidan → biasanya Keperawatan";
        return "Dari kata pada nama tindakan";
    }

    private JPanel buatFilter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        p.setOpaque(false);
        ButtonGroup g = new ButtonGroup();
        for (JToggleButton b : new JToggleButton[]{fSemua, fCek, fUbah}) {
            b.setFont(new Font("Tahoma", 0, 11));
            b.setFocusPainted(false);
            b.addActionListener(e -> segarkan());
            g.add(b);
            p.add(b);
        }
        fSemua.setSelected(true);
        fCek.setToolTipText("Tebakan dari kata kunci yang belum Anda periksa");
        fUbah.setToolTipText("Item yang komponennya Anda ganti");
        JLabel cari = new JLabel("  Cari :");
        cari.setFont(new Font("Tahoma", 0, 11));
        p.add(cari);
        tCari.setPreferredSize(new Dimension(170, 23));
        tCari.setToolTipText("Cari nama item atau jenis billing");
        tCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { segarkan(); }
            public void removeUpdate(DocumentEvent e) { segarkan(); }
            public void changedUpdate(DocumentEvent e) { segarkan(); }
        });
        p.add(tCari);
        return p;
    }

    private JPanel buatAksi() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        p.setOpaque(false);
        lblDipilih.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnPindah.setToolTipText("Pindahkan semua item yang dipilih ke satu komponen (Ctrl/Shift + klik untuk memilih banyak baris)");
        btnPindah.addActionListener(e -> menuPindah(btnPindah, 0, btnPindah.getHeight(), terpilih()));
        btnSetuju.setToolTipText("Tandai tebakan perkiraan sebagai sudah diperiksa: pada baris terpilih, atau semua yang perlu dicek bila tidak ada baris terpilih");
        btnSetuju.addActionListener(e -> {
            List<Item> t = terpilih();
            if (t.isEmpty()) t = perluDicek();
            for (Item it : t) it.dicek = true;
            segarkan();
        });
        p.add(lblDipilih);
        p.add(btnPindah);
        p.add(btnSetuju);
        return p;
    }

    /** Hasil bila "Terapkan ke Tarif" ditekan (kunci → angka bulat sebagai teks); null bila dibatalkan. */
    public Map<String, String> hasil() {
        return hasil;
    }

    private void terapkan() {
        int n = perluDicek().size();
        if (n > 0 && JOptionPane.showConfirmDialog(this,
                n + " item masih berupa tebakan perkiraan (berwarna oranye) dan belum Anda periksa.\n"
                + "Terapkan ke tarif sekarang?", "Analisa dari Billing", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            fCek.setSelected(true);
            segarkan();
            return;
        }
        hasil = hitung();
        dispose();
    }

    private static widget.Button tombol(String teks, String ikon) {
        widget.Button b = new widget.Button();
        b.setText(teks);
        b.setIcon(new javax.swing.ImageIcon(KlaimDialogBilling.class.getResource(ikon)));
        b.setPreferredSize(new Dimension(Math.max(100, teks.length() * 7 + 44), 28));
        return b;
    }

    // ------------------------------------------------------------------ logika

    /** Jumlah per komponen dari pilihan petugas saat ini. */
    Map<String, String> hitung() {
        Map<String, Double> sum = new LinkedHashMap<String, Double>();
        for (String k : KlaimData.KUNCI_TARIF) sum.put(k, 0.0);
        for (Item it : semua) {
            if (it.pilih != null && sum.containsKey(it.pilih)) sum.put(it.pilih, sum.get(it.pilih) + it.biaya);
        }
        Map<String, String> h = new LinkedHashMap<String, String>();
        for (Map.Entry<String, Double> e : sum.entrySet()) h.put(e.getKey(), String.valueOf(Math.max(0L, Math.round(e.getValue()))));
        return h;
    }

    private boolean diubah(Item it) {
        return it.pilih == null ? it.otomatis != null : !it.pilih.equals(it.otomatis);
    }

    /** Tebakan perkiraan yang belum diperiksa petugas. */
    private boolean perlu(Item it) {
        return !it.pasti && it.otomatis != null && !diubah(it) && !it.dicek;
    }

    private List<Item> perluDicek() {
        List<Item> l = new ArrayList<Item>();
        for (Item it : semua) if (perlu(it)) l.add(it);
        return l;
    }

    private List<Item> terpilih() {
        List<Item> l = new ArrayList<Item>();
        for (int r : tbItem.getSelectedRows()) if (r < tampil.size()) l.add(tampil.get(r));
        return l;
    }

    /** Item yang terkena aksi di baris r: seluruh pilihan bila baris itu termasuk pilihan, selain itu hanya baris itu. */
    private List<Item> itemTerkait(int r) {
        if (!tbItem.isRowSelected(r)) tbItem.setRowSelectionInterval(r, r);
        return terpilih();
    }

    private static String rupiah(double v) {
        NumberFormat f = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        return f.format(Math.round(v));
    }

    private static int indeks(String kunci) {
        for (int i = 0; i < KlaimData.KUNCI_TARIF.length; i++) if (KlaimData.KUNCI_TARIF[i].equals(kunci)) return i;
        return -1;
    }

    private static String namaKomponen(String kunci) {
        int i = indeks(kunci);
        return i < 0 ? ABAIKAN : NAMA_KOMPONEN[i];
    }

    private void klikKanan(MouseEvent e) {
        if (!e.isPopupTrigger()) return;
        int r = tbItem.rowAtPoint(e.getPoint());
        if (r >= 0) menuPindah(tbItem, e.getX(), e.getY(), itemTerkait(r));
    }

    /** Menu pilihan komponen (titik berwarna) untuk sekelompok item. */
    private void menuPindah(Component inv, int x, int y, List<Item> target) {
        if (target.isEmpty()) return;
        JPopupMenu m = new JPopupMenu();
        JMenuItem judul = new JMenuItem(target.size() == 1 ? "Masukkan item ini ke:" : "Masukkan " + target.size() + " item ke:");
        judul.setEnabled(false);
        m.add(judul);
        m.addSeparator();
        for (int i = 0; i < KlaimData.KUNCI_TARIF.length; i++) {
            final String kunci = KlaimData.KUNCI_TARIF[i];
            JMenuItem mi = new JMenuItem(NAMA_KOMPONEN[i], new TitikIkon(TEKS[i], 12));
            mi.setFont(new Font("Tahoma", 0, 11));
            mi.addActionListener(a -> terapkanPilihan(target, kunci));
            m.add(mi);
        }
        m.addSeparator();
        JMenuItem ab = new JMenuItem(ABAIKAN, new TitikIkon(Color.LIGHT_GRAY, 12));
        ab.setFont(new Font("Tahoma", 0, 11));
        ab.addActionListener(a -> terapkanPilihan(target, null));
        m.add(ab);
        m.show(inv, x, y);
    }

    private void terapkanPilihan(List<Item> target, String kunci) {
        for (Item it : target) {
            it.pilih = kunci;
            it.dicek = true;
        }
        segarkan();
    }

    private void segarkan() {
        Set<Item> pilih = new HashSet<Item>(terpilih());
        String kata = tCari.getText().trim().toLowerCase(Locale.ROOT);
        int nCek = perluDicek().size(), nUbah = 0;
        for (Item it : semua) if (diubah(it)) nUbah++;
        fSemua.setText("Semua (" + semua.size() + ")");
        fCek.setText("Perlu dicek (" + nCek + ")");
        fUbah.setText("Diubah (" + nUbah + ")");
        fCek.setForeground(nCek > 0 ? ORANYE : TemaKhanza.TEKS);
        tampil.clear();
        for (Item it : semua) {
            if (fCek.isSelected() && !perlu(it)) continue;
            if (fUbah.isSelected() && !diubah(it)) continue;
            if (!kata.isEmpty() && !(it.nama + " " + it.status).toLowerCase(Locale.ROOT).contains(kata)) continue;
            tampil.add(it);
        }
        modelItem.fireTableDataChanged();
        for (int i = 0; i < tampil.size(); i++) if (pilih.contains(tampil.get(i))) tbItem.addRowSelectionInterval(i, i);
        segarkanRingkas();
        perbaruiAksi();
        perbaruiPanduan();
    }

    private void perbaruiAksi() {
        int n = tbItem.getSelectedRowCount();
        lblDipilih.setText(n == 0 ? "Pilih baris untuk memindahkan:" : n + " baris dipilih:");
        btnPindah.setEnabled(n > 0);
        btnSetuju.setText(n > 0 ? "Setujui tebakan" : "Setujui semua tebakan");
        btnSetuju.setEnabled(n > 0 || !perluDicek().isEmpty());
    }

    private void segarkanRingkas() {
        Map<String, String> h = hitung();
        double ta = 0, tb = 0, abaiAng = 0;
        int nAbai = 0;
        for (String k : KlaimData.KUNCI_TARIF) { ta += Long.parseLong(h.get(k)); tb += saatIni(k); }
        for (Item it : semua) if (it.pilih == null) { abaiAng += it.biaya; nAbai++; }
        double sel = ta - tb;
        lblTotal.setText("<html><span style='font-size:12pt'>Total tarif: <b>Rp " + rupiah(ta) + "</b></span>"
                + " &nbsp; <font color='#6B6B6B'>(di form sekarang Rp " + rupiah(tb) + ")</font> &nbsp; "
                + (Math.round(sel) == 0 ? "<font color='#2E7D32'><b>sama</b></font>"
                        : "<font color='#B00020'><b>" + (sel > 0 ? "naik" : "turun") + " Rp " + rupiah(Math.abs(sel)) + "</b></font>")
                + (nAbai > 0 ? "<br><font color='#6B6B6B'>" + nAbai + " item diabaikan (Rp " + rupiah(abaiAng) + ") tidak dihitung</font>" : "")
                + "</html>");
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private double saatIni(String kunci) {
        return sekarang == null ? 0 : KlaimMuat.angka(KlaimRepo.bersihAngka(sekarang.get(kunci)));
    }

    // ------------------------------------------------------------------ model

    private final class ModelItem extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] kolom = {"Status", "Item billing", "Biaya (Rp)", "Masuk ke komponen ▾", "Alasan tebakan"};

        @Override public int getRowCount() { return tampil.size(); }
        @Override public int getColumnCount() { return kolom.length; }
        @Override public String getColumnName(int c) { return kolom[c]; }

        @Override
        public Object getValueAt(int r, int c) {
            Item it = tampil.get(r);
            switch (c) {
                case 1: return "<html>" + esc(it.nama) + "<br><font color='#6B6B6B'>" + esc(it.status) + "</font></html>";
                case 2: return rupiah(it.biaya);
                case 4: return alasan(it);
                default: return it;
            }
        }
    }


    // ------------------------------------------------------------------ gambar & renderer

    /** Titik berwarna kecil (penanda status / legenda / menu). */
    private static final class TitikIkon implements Icon {
        private final Color warna;
        private final int ukuran;

        TitikIkon(Color warna, int ukuran) { this.warna = warna; this.ukuran = ukuran; }

        @Override public int getIconWidth() { return ukuran; }
        @Override public int getIconHeight() { return ukuran; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, ukuran - 1, ukuran - 1);
            g2.dispose();
        }
    }

    private Color latarBaris(JTable t, boolean pilih, int r) {
        return pilih ? t.getSelectionBackground() : r % 2 == 0 ? Color.WHITE : TemaKhanza.ZEBRA;
    }

    private final class PenampilItem extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, pilih, false, r, c);
            l.setHorizontalAlignment(c == 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            l.setFont(t.getFont());
            l.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            if (!pilih) {
                l.setBackground(latarBaris(t, false, r));
                l.setForeground(c == 4 ? ABU : TemaKhanza.TEKS);
            }
            if (r < tampil.size()) {
                Item it = tampil.get(r);
                l.setToolTipText(c == 1 ? it.nama + " — " + it.status : c == 4 ? alasan(it) : null);
                if (it.pilih == null && !pilih) l.setForeground(ABU);
            }
            return l;
        }
    }

    /** Kolom status: label kata — PASTI (hijau) / CEK (oranye) / DIUBAH, DISETUJUI (biru) / ABAIKAN (abu). */
    private final class PenampilStatus extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private Color warna = HIJAU;
        private String label = "";

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            super.getTableCellRendererComponent(t, "", pilih, false, r, c);
            setBackground(latarBaris(t, pilih, r));
            Item it = r < tampil.size() ? tampil.get(r) : null;
            String tip = "";
            warna = HIJAU;
            label = "PASTI";
            if (it != null) {
                if (it.pilih == null) { warna = ABU; label = "ABAIKAN"; tip = "Diabaikan — tidak dihitung sebagai tarif RS"; }
                else if (diubah(it)) { warna = TemaKhanza.AKSEN; label = "DIUBAH"; tip = "Anda ubah dari tebakan otomatis (" + namaKomponen(it.otomatis) + ")"; }
                else if (perlu(it)) { warna = ORANYE; label = "CEK"; tip = "Tebakan perkiraan — mohon diperiksa, klik komponennya bila salah"; }
                else if (it.dicek && !it.pasti) { warna = TemaKhanza.AKSEN; label = "DISETUJUI"; tip = "Tebakan sudah Anda periksa"; }
                else if (it.diingat > 0) { warna = DIINGAT; label = "DIINGAT"; tip = "Dari koreksi petugas sebelumnya (" + it.diingat + "x) — tebakan aturan: " + namaKomponen(it.aturan); }
                else tip = "Pasti: dari jenis billing / tag pada nama tarif";
            }
            setToolTipText(tip);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(new Font("Tahoma", Font.BOLD, 10));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(label) + 14, h = 18, x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
            g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 38));
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(warna);
            g2.drawRoundRect(x, y, w - 1, h - 1, h, h);
            g2.drawString(label, x + 7, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Pil berwarna berisi nama komponen; tanda ▾ menunjukkan bisa diklik. */
    private final class PenampilPil extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private Color latarPil = Color.LIGHT_GRAY, teksPil = ABU, latarSel = Color.WHITE;
        private String teks = "";
        private boolean tebal;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            super.getTableCellRendererComponent(t, "", pilih, false, r, c);
            latarSel = latarBaris(t, pilih, r);
            setBackground(latarSel);
            Item it = r < tampil.size() ? tampil.get(r) : null;
            int i = it == null ? -1 : indeks(it.pilih);
            latarPil = i < 0 ? new Color(0xE4, 0xE4, 0xE4) : LATAR[i];
            teksPil = i < 0 ? ABU : TEKS[i];
            teks = (it == null ? "" : namaKomponen(it.pilih)) + "  ▾";
            tebal = it != null && diubah(it);
            setToolTipText("Klik untuk mengganti komponen");
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(latarSel);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int x = 6, y = 3, w = getWidth() - 12, h = getHeight() - 6;
            g2.setColor(latarPil);
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(teksPil);
            g2.setFont(getFont().deriveFont(tebal ? Font.BOLD : Font.PLAIN));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, x + 10, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }


}
