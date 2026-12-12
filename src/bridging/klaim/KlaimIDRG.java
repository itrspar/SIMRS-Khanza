package bridging.klaim;

import fungsi.akses;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import widget.TemaKhanza;

/**
 * [juli] Form klaim iDRG/INACBG baru (RANCANGAN_FORM_KLAIM_IDRG.md). Kode-saja, tanpa .form.
 *
 * <p>Tahap B: kerangka (header, langkah 1–4, ringkasan kanan, Panel Respons) + Langkah 1 Data klaim
 * lengkap dengan saklar Otomatis/Aktif/Nonaktif per bagian. Langkah 2–4 (coding, grouping, final) dibangun
 * di Tahap C; sementara tersedia tombol "Buka form lama".</p>
 *
 * API sama dengan form lama: {@code new KlaimIDRG(frame,false)}, {@link #setDiagnosa(String, String, String)}.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class KlaimIDRG extends JDialog {

    private static final Color HIJAU = new Color(0x2E7D32);
    private static final Color ORANYE = new Color(0xB45F06);
    private static final Color ABU = new Color(0x6B6B6B);
    private static final Color MERAH = new Color(0xB00020);

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    /** true selama satu permintaan E-Klaim berjalan (cegah klik ganda → kirim ganda). */
    private volatile boolean sibuk = false;
    private Connection koneksi;
    private KlaimRepo repo;
    private KlaimSetting setting;
    private KlaimLayanan layanan;

    private KlaimData d = new KlaimData();
    private KlaimMuat.Hasil hasilMuat;
    private KlaimStatus status;
    private String noRawat = "", noRM = "", namaPasien = "";
    private boolean sedangIsi = false;

    // ---- kerangka ----
    private final widget.InternalFrame internalFrame = new widget.InternalFrame();
    private final JLabel lblPasien = new JLabel();
    private final JLabel lblIdentitas = new JLabel();
    private final JLabel lblChip = new JLabel();
    private final JLabel[] lblLangkah = new JLabel[4];
    private final widget.ScrollPane scr1 = new widget.ScrollPane();
    private final CardLayout kartuLangkah = new CardLayout();

    /** Panel isi Langkah 1: lebar mengikuti viewport (tanpa geser horizontal). */
    private static final class PanelLebarIkut extends JPanel implements javax.swing.Scrollable {
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int a) { return 16; }
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int a) { return r.height - 32; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
    private final JPanel panelLangkah = new JPanel(kartuLangkah);
    private final JLabel lblKunci = new JLabel();
    private int langkahAktif = 1;

    // ---- ringkasan kanan ----
    private final JLabel rTarif = nilai();
    private final JLabel rIdrg = nilai();
    private final JLabel rInacbg = nilai();
    private final JLabel rTarifIna = nilai();
    private final JLabel rTahap = nilai();
    private final JLabel rNaik = nilai();
    private final JLabel jNaik = new JLabel("Tambahan naik kelas");
    private final JLabel sKlaim = status();
    private final JLabel sSitb = status();
    private final JLabel sEncounter = status();
    private final JLabel sMigrasi = status();
    private final JLabel sDcKemkes = status();
    private final JLabel sBpjs = status();
    private final widget.TextArea taPeringatan = new widget.TextArea();

    // ---- panel respons ----
    private final widget.TextArea taRespons = new widget.TextArea();
    private final widget.ScrollPane scrRespons = new widget.ScrollPane();

    // ---- tombol ----
    private final widget.Button btnMuatUlang = tombol("Muat ulang dari SIMRS", "/picture/Search-16x16.png");
    private final widget.Button btnSimpan = tombol("Simpan data klaim", "/picture/save-16x16.png");
    private final widget.Button btnHapusKlaim = tombol("Hapus klaim", "/picture/stop_f2.png");
    private final widget.Button btnAnalisaBilling = tombol("Analisa dari Billing", "/picture/sync_16893370.png");
    private final widget.Button btnLainnya = tombol("Lainnya ▾", "/picture/inventaris.png");
    private final widget.Button btnRiwayat = tombol("Riwayat Perawatan", "/picture/Search-16x16.png");
    private final widget.Button btnBerkas = tombol("Berkas Klaim", "/picture/category.png");
    private final widget.Button btnRangkuman2 = tombol("Rangkuman & Analisa", "/picture/preview-16x16.png");
    private final widget.Button btnRangkuman3 = tombol("Rangkuman & Analisa", "/picture/preview-16x16.png");
    private KlaimDialogRangkuman dlgRangkuman;
    private javax.swing.JDialog dlgBerkas;
    private final widget.Button btnAmbilDokter = tombol("Ambil kode SJP", "/picture/add-file-16x16.png");
    private final widget.Button btnCepat2 = tombol("Proses cepat", "/picture/sync_16893370.png");
    private final widget.Button btnCepat3 = tombol("Proses cepat", "/picture/sync_16893370.png");
    /** satu jendela Riwayat Perawatan per form (non-modal, bisa dibuka berdampingan dengan koding). */
    private rekammedis.RMRiwayatPerawatan riwayat;
    private final widget.Button btnKeluar = tombol("Keluar", "/picture/exit.png");

    // ---- Langkah 2–4 (Tahap C) ----
    private KlaimAlur alur;
    private Keadaan keadaan;
    private final JPanel aksiLangkah = new JPanel(new CardLayout());
    private final KlaimPanelKoding pDxIdrg = new KlaimPanelKoding("Diagnosa iDRG (ICD-10 2010 IM)", new KlaimKoding(true, true));
    private final KlaimPanelKoding pPxIdrg = new KlaimPanelKoding("Prosedur iDRG (ICD-9-CM 2010 IM) — jumlah = multiplicity", new KlaimKoding(false, true));
    private final KlaimPanelKoding pDxIna = new KlaimPanelKoding("Diagnosa INACBG (ICD-10 2010)", new KlaimKoding(true, false));
    private final KlaimPanelKoding pPxIna = new KlaimPanelKoding("Prosedur INACBG (ICD-9-CM 2010)", new KlaimKoding(false, false));
    private final JLabel lblHasilIdrg = new JLabel();
    private final JLabel lblHasilIna = new JLabel();
    private final JLabel lblRingkasan4 = new JLabel();
    private final JLabel lblSitb2 = new JLabel();
    private final JLabel lblInfo2 = new JLabel();
    private final JLabel lblInfo3 = new JLabel();
    private final JPanel panelSitb2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    private final widget.TextBox tSitb2 = isian(170);
    private final widget.Button btnGroupIdrg = tombol("Grouping iDRG", "/picture/accept.png");
    private final widget.Button btnFinalIdrg = tombol("Final iDRG", "/picture/save-16x16.png");
    private final widget.Button btnEditIdrg = tombol("Edit ulang iDRG", "/picture/inventaris.png");
    private final widget.Button btnValidSitb = tombol("Validasi SITB", "/picture/accept.png");
    private final widget.Button btnBatalSitb = tombol("Batal SITB", "/picture/Cancel-2-16x16.png");
    private final widget.Button btnImport = tombol("Import dari iDRG", "/picture/Search-16x16.png");
    private final widget.Button btnGroupIna = tombol("Grouping INACBG", "/picture/accept.png");
    private final widget.Button btnCmg = tombol("Terapkan special CMG", "/picture/accept.png");
    private final widget.Button btnFinalIna = tombol("Final INACBG", "/picture/save-16x16.png");
    private final widget.Button btnEditIna = tombol("Edit ulang INACBG", "/picture/inventaris.png");
    private final widget.Button btnFinalKlaim = tombol("Final klaim", "/picture/save-16x16.png");
    private final widget.Button btnEditKlaim = tombol("Edit ulang klaim", "/picture/inventaris.png");
    private final widget.Button btnKirim = tombol("Kirim online", "/picture/accept.png");
    private final widget.Button btnStatusBpjs = tombol("Cek status BPJS", "/picture/Search-16x16.png");
    private final widget.Button btnCetak = tombol("Cetak klaim", "/picture/b_print.png");
    private final widget.Button btnSinkron = tombol("Sinkron E-Klaim", "/picture/inventaris.png");
    private final widget.Button btnEncounter = tombol("Kirim encounter SatuSehat", "/picture/accept.png");
    private static final String[] TIPE_CMG = {"Special Procedure", "Special Prosthesis", "Special Investigation", "Special Drug"};
    private final widget.ComboBox[] cmbCmg = new widget.ComboBox[4];
    private final widget.ComboBox cmbSelisih = combo(new String[]{"Peserta", "Pemberi Kerja", "Asuransi Tambahan"}, 160);
    private final JLabel lblSelisih = new JLabel("0");
    private double selisih = 0;

    /** Keadaan klaim dari tabel lokal (dibaca di latar). */
    private static final class Keadaan {
        KlaimStatus status;
        String[] grp = new String[8];
        boolean klaimAda, enc, migrasi, sitbOk;
        KlaimKoding dxIdrg = new KlaimKoding(true, true), pxIdrg = new KlaimKoding(false, true);
        KlaimKoding dxIna = new KlaimKoding(true, false), pxIna = new KlaimKoding(false, false);
        List<String[]> stage2 = new ArrayList<String[]>();
        String selisih = "";
        List<String> catatan = new ArrayList<String>();
        /** top-up iDRG {code, description, type, cost_weight}. */
        List<String[]> topup = new ArrayList<String[]>();
        /** dari arsip respons grouper terakhir ("" / 0 bila tidak ada). */
        String costWeight = "", drgCostWeight = "", totalCostWeight = "", nbr = "", totalKlaimIdrg = "";
        String debugIdrg = "", debugInacbg = "";
        boolean dcKemkesOk;
        String statusBpjs = "";
        double tambahanGrouping = 0;
    }

    // ---- Langkah 1: pelayanan ----
    private final widget.ComboBox cmbJaminan = combo(KlaimKode.JAMINAN, 240);
    private final widget.ComboBox cmbCob = combo(KlaimKode.COB, 240);
    private final widget.ComboBox cmbJenisRawat = combo(KlaimKode.JENIS_RAWAT, 140);
    private final widget.ComboBox cmbKelas = combo(KlaimKode.KELAS, 110);
    private final widget.ComboBox cmbCaraMasuk = combo(KlaimKode.CARA_MASUK, 200);
    private final widget.ComboBox cmbStatusPulang = combo(KlaimKode.STATUS_PULANG, 200);
    private final widget.TextBox tMasuk = isian(140);
    private final widget.TextBox tPulang = isian(140);
    private final JLabel lblLama = new JLabel();
    private final widget.TextBox tDokter = isian(360);
    private final widget.TextBox tSistole = isian(50);
    private final widget.TextBox tDiastole = isian(50);
    private final widget.TextBox tBeratLahir = isian(70);

    // ---- Langkah 1: tarif ----
    private final Map<String, widget.TextBox> tTarif = new LinkedHashMap<String, widget.TextBox>();
    private final JLabel lblTotalTarif = new JLabel();

    // ---- bagian kontekstual ----
    private final Map<String, Bagian> bagian = new LinkedHashMap<String, Bagian>();
    private final widget.TextBox tPoliEks = isian(100);
    private final widget.TextBox tIcuLos = isian(50);
    private final widget.CekBox chkVent = new widget.CekBox();
    private final widget.TextBox tVentMulai = isian(140);
    private final widget.TextBox tVentSelesai = isian(140);
    private final widget.TextBox tVentJam = isian(50);
    private final widget.ComboBox cmbDializer = combo(KlaimKode.DIALIZER, 130);
    private final widget.TextBox tKantong = isian(50);
    private final widget.TextBox[] tApgar1 = new widget.TextBox[5];
    private final widget.TextBox[] tApgar5 = new widget.TextBox[5];
    private final widget.TextBox tUsiaHamil = isian(50);
    private final widget.TextBox tGravida = isian(40);
    private final widget.TextBox tPartus = isian(40);
    private final widget.TextBox tAbortus = isian(40);
    private final widget.ComboBox cmbOnset = combo(KlaimKode.ONSET, 200);
    private final widget.TextArea taKelahiran = new widget.TextArea();
    private final widget.ComboBox cmbAlteplase = combo(KlaimKode.YA_TIDAK, 140);
    private final widget.ComboBox cmbBayi = combo(KlaimKode.BAYI_STATUS, 160);
    private final widget.ComboBox cmbKartuT = combo(KlaimKode.NOMOR_KARTU_T, 200);
    private final widget.TextBox tSitb = isian(160);
    private final JLabel lblTB = new JLabel();
    private final widget.ComboBox cmbNaik = combo(KlaimKode.NAIK_KELAS, 180);
    private final widget.TextBox tNaikLos = isian(40);
    private final widget.ComboBox cmbPembayar = combo(KlaimKode.PEMBAYAR, 170);
    private final widget.TextBox tPersenVip = isian(50);
    private final widget.TextBox tAdlSub = isian(40);
    private final widget.TextBox tAdlChronic = isian(40);

    private static final String[] SAKLAR = {"Otomatis", "Aktif (manual)", "Nonaktif (manual)"};

    /** Satu bagian kontekstual (§7a): judul + saklar + keterangan + isi. */
    private final class Bagian {
        final String kunci;
        final widget.ComboBox saklar = combo(SAKLAR, 140);
        final JLabel info = new JLabel();
        final JPanel isi = new JPanel();
        final JPanel panel = new JPanel(new BorderLayout());
        final String fitur; // kunci KlaimSetting yang harus aktif agar dikirim; null = selalu

        Bagian(String kunci, String judul, String fitur) {
            this.kunci = kunci;
            this.fitur = fitur;
            panel.setOpaque(false);
            isi.setOpaque(false);
            isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
            isi.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            JPanel kepala = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            kepala.setOpaque(false);
            JLabel j = new JLabel(judul);
            j.setFont(j.getFont().deriveFont(Font.BOLD));
            j.setPreferredSize(new Dimension(LEBAR_JUDUL_BAGIAN, 23));
            kepala.add(j);
            kepala.add(saklar);
            kepala.add(info);
            panel.add(kepala, BorderLayout.NORTH);
            panel.add(isi, BorderLayout.CENTER);
            panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TemaKhanza.GARIS_BIRU));
            saklar.addItemListener(e -> {
                if (e.getStateChange() != java.awt.event.ItemEvent.SELECTED || sedangIsi) return;
                int i = saklar.getSelectedIndex();
                if (i == 1) d.bagian.put(kunci, KlaimData.Saklar.AKTIF);
                else if (i == 2) d.bagian.put(kunci, KlaimData.Saklar.NONAKTIF);
                else d.bagian.remove(kunci);
                segarkan();
            });
        }

        boolean terdeteksi() {
            if (kunci.equals("bayi")) return "73".equals(KlaimKode.kode(cmbJaminan.getSelectedItem()));
            if (kunci.equals("identitas_khusus")) {
                String p = KlaimKode.kode(cmbJaminan.getSelectedItem());
                return p.equals("71") || p.equals("72") || p.equals("74") || p.equals("75");
            }
            if (kunci.equals("eksekutif")) return d.eksekutif && "2".equals(KlaimKode.kode(cmbJenisRawat.getSelectedItem()));
            return hasilMuat != null && hasilMuat.terdeteksi(kunci);
        }

        boolean aktif() {
            return d.bagianAktif(kunci, terdeteksi());
        }

        void segarkan() {
            KlaimData.Saklar s = d.saklar(kunci);
            sedangIsi = true;
            saklar.setSelectedIndex(s == KlaimData.Saklar.AKTIF ? 1 : s == KlaimData.Saklar.NONAKTIF ? 2 : 0);
            sedangIsi = false;
            String alasan = hasilMuat == null ? "" : hasilMuat.deteksi.get(kunci);
            if (alasan == null) alasan = "";
            if (kunci.equals("bayi")) alasan = terdeteksi() ? "jaminan 73" : "jaminan bukan 73";
            if (kunci.equals("identitas_khusus")) alasan = terdeteksi() ? "jaminan 71-75" : "jaminan bukan 71-75";
            String teks;
            Color warna;
            if (s == KlaimData.Saklar.AKTIF) { teks = "diaktifkan petugas"; warna = TemaKhanza.AKSEN; }
            else if (s == KlaimData.Saklar.NONAKTIF) { teks = "dinonaktifkan petugas — tidak dikirim"; warna = ORANYE; }
            else if (terdeteksi()) { teks = "otomatis: terdeteksi (" + alasan + ")"; warna = HIJAU; }
            else { teks = "otomatis: tidak terdeteksi (" + alasan + ")"; warna = ABU; }
            if (fitur != null && !setting.aktif(fitur) && aktif()) {
                teks += " — fitur belum diaktifkan di Pengaturan, tidak dikirim";
                warna = ORANYE;
            }
            info.setText(teks);
            info.setForeground(warna);
            isi.setVisible(aktif());
            panel.revalidate();
        }
    }

    public KlaimIDRG(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("Klaim iDRG / INACBG");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        bangunTampilan();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });
    }

    // =====================================================================
    // API sama dengan form lama
    // =====================================================================

    public void emptTeks() {
        // disediakan agar pemanggil lama tetap jalan
    }

    public void isCek() {
        // hak akses ditentukan oleh NIK coder (inacbg_coder_nik), sama dengan form lama
    }

    public void setDiagnosa(String norw, String norm, String pasien) {
        noRawat = norw == null ? "" : norw.trim();
        noRM = norm == null ? "" : norm.trim();
        namaPasien = pasien == null ? "" : pasien.trim();
        muat(false);
    }

    // =====================================================================
    // Tampilan
    // =====================================================================

    private static widget.Button tombol(String teks, String ikon) {
        widget.Button b = new widget.Button();
        b.setText(teks);
        try {
            b.setIcon(new javax.swing.ImageIcon(KlaimIDRG.class.getResource(ikon)));
        } catch (Exception e) {
            // ikon tidak wajib
        }
        return b;
    }

    private static widget.TextBox isian(int lebar) {
        widget.TextBox t = new widget.TextBox();
        t.setPreferredSize(new Dimension(lebar, 23));
        t.setMinimumSize(new Dimension(lebar, 23));
        return t;
    }

    private static widget.ComboBox combo(String[] isi, int lebar) {
        widget.ComboBox c = new widget.ComboBox();
        c.setModel(new DefaultComboBoxModel(isi));
        c.setPreferredSize(new Dimension(lebar, 23));
        c.setMinimumSize(new Dimension(lebar, 23));
        return c;
    }

    private static JLabel nilai() {
        JLabel l = new JLabel("-");
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        return l;
    }

    private static JLabel status() {
        return new JLabel("-");
    }

    private static JLabel label(String teks, int lebar) {
        JLabel l = new JLabel(teks);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        l.setPreferredSize(new Dimension(lebar, 23));
        return l;
    }

    private static JPanel kartu(String judul) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(Color.WHITE);
        p.putClientProperty("FlatLaf.style", "arc: 10");
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU), judul,
                        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Tahoma", Font.BOLD, 11), TemaKhanza.AKSEN),
                BorderFactory.createEmptyBorder(4, 8, 6, 8)));
        return p;
    }

    private static widget.Button gayaUtama(widget.Button b) {
        b.putClientProperty("JButton.buttonType", null);
        b.putClientProperty("FlatLaf.style",
                "arc: 8; background: #2E6FA0; foreground: #FFFFFF; hoverBackground: #245A85; pressedBackground: #1D496B; borderWidth: 0; font: bold");
        return b;
    }

    private static widget.Button gayaBahaya(widget.Button b) {
        b.putClientProperty("FlatLaf.style",
                "arc: 8; foreground: #B00020; hoverBackground: #FBE9EB; pressedBackground: #F4D6D6");
        return b;
    }

    /** Tambah satu baris (label + komponen...) ke kartu GridBag. */
    private static void baris(JPanel kartu, int y, Object... isi) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(2, 2, 2, 2);
        int x = 0;
        for (Object o : isi) {
            g.gridx = x++;
            JComponent c = o instanceof String ? label((String) o, ((String) o).isEmpty() ? 10 : 110) : (JComponent) o;
            kartu.add(c, g);
        }
        g.gridx = 20; // kolom pengisi tetap, agar tiap baris tidak melebarkan kolom yang berbeda
        g.weightx = 1;
        kartu.add(new JLabel(), g);
    }

    private static JPanel deret(JComponent... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        for (JComponent c : isi) p.add(c);
        return p;
    }

    /** Lebar judul bagian di Langkah 1 = lebar kolom label isian di bawahnya. */
    private static final int LEBAR_JUDUL_BAGIAN = 150;

    /** Teks keterangan abu-abu (bukan label kolom). */
    private static JLabel abu(JLabel l) {
        l.setForeground(ABU);
        l.putClientProperty("abu", Boolean.TRUE);
        return l;
    }

    private static JLabel teks(String s) {
        return new JLabel(s);
    }

    private static JPanel barAksi(JComponent... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 9));
        p.setOpaque(false);
        for (JComponent c : isi) p.add(c);
        return p;
    }

    /**
     * Ukuran baku Khanza: selebar/setinggi panel pemanggil (sama dengan form lama di Kasir Ralan / Kamar Inap),
     * dibatasi layar kerja, minimal 1000x560.
     */
    public void aturUkuran(java.awt.Component acuan) {
        java.awt.Rectangle layar = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = acuan != null && acuan.getWidth() > 0 ? acuan.getWidth() : layar.width - 20;
        int h = acuan != null && acuan.getHeight() > 0 ? acuan.getHeight() : layar.height - 20;
        setMinimumSize(new Dimension(1000, 560));
        setSize(Math.max(1000, Math.min(w, layar.width)), Math.max(560, Math.min(h, layar.height)));
        setLocationRelativeTo(acuan);
    }

    private void bangunTampilan() {
        internalFrame.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU, 1),
                "::[ Klaim iDRG / INACBG ]::", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                new Font("Tahoma", Font.BOLD, 12), TemaKhanza.AKSEN));
        internalFrame.setLayout(new BorderLayout(4, 4));

        // ---- atas: identitas + chip + langkah ----
        JPanel atas = new JPanel(new BorderLayout(4, 4));
        atas.setOpaque(false);
        JPanel identitas = new JPanel(new BorderLayout());
        identitas.setOpaque(false);
        lblPasien.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblPasien.setForeground(TemaKhanza.TEKS);
        lblIdentitas.setForeground(ABU);
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(lblPasien, BorderLayout.NORTH);
        kiri.add(lblIdentitas, BorderLayout.SOUTH);
        identitas.add(kiri, BorderLayout.CENTER);
        lblChip.setOpaque(true);
        lblChip.putClientProperty("FlatLaf.style", "arc: 999; font: bold");
        lblChip.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        JPanel kananAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        kananAtas.setOpaque(false);
        kananAtas.add(new KlaimIndikatorServer());
        kananAtas.add(lblChip);
        identitas.add(kananAtas, BorderLayout.EAST);
        identitas.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        atas.add(identitas, BorderLayout.NORTH);

        JPanel stepper = new JPanel(new GridBagLayout());
        stepper.setOpaque(false);
        String[] judul = {"1  Data klaim", "2  Coding iDRG", "3  Coding INACBG", "4  Final dan kirim"};
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(0, 3, 0, 3);
        for (int i = 0; i < 4; i++) {
            final int no = i + 1;
            JLabel l = new JLabel(judul[i], SwingConstants.CENTER);
            l.setOpaque(true);
            l.putClientProperty("FlatLaf.style", "arc: 8");
            l.setPreferredSize(new Dimension(150, 28));
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!langkahTerbuka(no)) {
                        JOptionPane.showMessageDialog(KlaimIDRG.this, no == 3
                                ? "Coding INACBG baru dapat dibuka setelah iDRG final (Langkah 2)."
                                : "Final klaim baru dapat dibuka setelah INACBG final (Langkah 3).", "Langkah terkunci", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    pilihLangkah(no);
                }
            });
            lblLangkah[i] = l;
            g.gridx = i;
            stepper.add(l, g);
        }
        stepper.setBorder(BorderFactory.createEmptyBorder(0, 3, 2, 3));
        atas.add(stepper, BorderLayout.CENTER);
        lblKunci.setForeground(ORANYE);
        lblKunci.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        atas.add(lblKunci, BorderLayout.SOUTH);
        internalFrame.add(atas, BorderLayout.NORTH);

        // ---- tengah: langkah ----
        panelLangkah.setOpaque(false);
        scr1.setViewportView(bangunLangkah1());
        scr1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scr1.getVerticalScrollBar().setUnitIncrement(16);
        panelLangkah.add(scr1, "1");
        panelLangkah.add(bangunLangkah2(), "2");
        panelLangkah.add(bangunLangkah3(), "3");
        panelLangkah.add(bangunLangkah4(), "4");

        JPanel tengah = new JPanel(new BorderLayout(4, 4));
        tengah.setOpaque(false);
        tengah.add(panelLangkah, BorderLayout.CENTER);
        tengah.add(gulirRingkasan(bangunRingkasan()), BorderLayout.EAST);
        taRespons.setEditable(false);
        taRespons.setLineWrap(true);
        taRespons.setFont(new Font("Monospaced", Font.PLAIN, 11));
        scrRespons.setViewportView(taRespons);
        scrRespons.setPreferredSize(new Dimension(100, 130));
        scrRespons.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU), "Respons E-Klaim terakhir"));
        scrRespons.setVisible(false);
        tengah.add(scrRespons, BorderLayout.SOUTH);
        internalFrame.add(tengah, BorderLayout.CENTER);

        // ---- bawah: tombol ----
        // tombol aksi mengikuti langkah yang dibuka (satu bar, hemat tinggi); tombol umum di kanan
        widget.panelisi bawah = new widget.panelisi();
        bawah.setLayout(new BorderLayout());
        bawah.setPreferredSize(new Dimension(100, 44));
        btnSimpan.setMnemonic('S');
        btnSimpan.setToolTipText("Alt+S / Ctrl+S — kirim data klaim ke E-Klaim (set_claim_data) dan simpan tarif");
        btnMuatUlang.setToolTipText("Muat ulang data dari SIMRS; saklar manual tetap");
        btnKeluar.setMnemonic('K');
        btnKeluar.setToolTipText("Alt+K");
        aksiLangkah.setOpaque(false);
        gayaUtama(btnSimpan);
        gayaBahaya(btnHapusKlaim);
        gayaUtama(btnGroupIdrg);
        gayaUtama(btnFinalIdrg);
        gayaUtama(btnGroupIna);
        gayaUtama(btnFinalIna);
        gayaUtama(btnFinalKlaim);
        gayaUtama(btnKirim);
        aksiLangkah.add(barAksi(btnSimpan, btnHapusKlaim), "1");
        aksiLangkah.add(barAksi(btnAmbilDokter, btnCepat2, btnGroupIdrg, btnFinalIdrg, btnEditIdrg, btnRangkuman2), "2");
        aksiLangkah.add(barAksi(btnCepat3, btnImport, btnGroupIna, btnFinalIna, btnEditIna, btnRangkuman3), "3");
        aksiLangkah.add(barAksi(btnFinalKlaim, btnEditKlaim, btnKirim, btnStatusBpjs, btnCetak, btnEncounter), "4");
        bawah.add(aksiLangkah, BorderLayout.CENTER);
        JPanel umum = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 9));
        umum.setOpaque(false);
        umum.add(btnRiwayat);
        umum.add(btnBerkas);
        umum.add(btnSinkron);
        umum.add(btnMuatUlang);
        umum.add(btnLainnya);
        umum.add(btnKeluar);
        bawah.add(umum, BorderLayout.EAST);
        internalFrame.add(bawah, BorderLayout.SOUTH);

        javax.swing.JPopupMenu menuLainnya = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem miLog = new javax.swing.JMenuItem("Log grouper (iDRG / INACBG)");
        javax.swing.JMenuItem miResp = new javax.swing.JMenuItem("Tampilkan / sembunyikan Respons JSON");
        javax.swing.JMenuItem miLama = new javax.swing.JMenuItem("Buka form klaim lama");
        miLog.addActionListener(e -> tampilkanLogGrouper());
        miResp.addActionListener(e -> {
            scrRespons.setVisible(!scrRespons.isVisible());
            internalFrame.revalidate();
        });
        miLama.addActionListener(e -> bukaFormLama());
        menuLainnya.add(miLog);
        menuLainnya.add(miResp);
        menuLainnya.addSeparator();
        menuLainnya.add(miLama);
        btnLainnya.setToolTipText("Menu tambahan: Log grouper, Respons JSON, Form klaim lama");
        btnLainnya.addActionListener(e -> menuLainnya.show(btnLainnya, 0, -menuLainnya.getPreferredSize().height));

        btnMuatUlang.addActionListener(e -> muat(true));
        btnSimpan.addActionListener(e -> simpanDataKlaim());
        btnHapusKlaim.setToolTipText("Hapus klaim di E-Klaim (delete_claim) & bersihkan data klaim lokal untuk SEP ini");
        btnHapusKlaim.addActionListener(e -> hapusKlaim());
        btnRiwayat.setToolTipText("Riwayat perawatan pasien (resume, diagnosa, tindakan, lab, radiologi, obat) untuk membantu koding");
        btnRiwayat.setEnabled(akses.getresume_pasien()); // hak akses sama dengan menu Riwayat Perawatan di Kasir/Kamar Inap
        btnRiwayat.addActionListener(e -> bukaRiwayat());
        btnBerkas.setToolTipText("Generate Berkas Klaim (SEP, resume, billing, hasil penunjang) untuk kunjungan ini");
        btnBerkas.addActionListener(e -> bukaBerkasKlaim());
        for (widget.Button b : new widget.Button[]{btnRangkuman2, btnRangkuman3}) {
            b.setToolTipText("Rangkuman pelayanan (CPPT, resume, tindakan, operasi, lab, radiologi, obat) + analisa koding, dokumen & mutu");
            b.setEnabled(akses.getresume_pasien()); // berisi data klinis: hak akses sama dengan Riwayat Perawatan
        }
        btnAmbilDokter.setToolTipText("Tambahkan sekaligus semua kode diagnosa & prosedur dari SJP dokter, diagnosa/prosedur SIMRS dan resume yang berlaku di iDRG");
        btnAmbilDokter.addActionListener(e -> ambilKodeDokter());
        for (widget.Button b : new widget.Button[]{btnCepat2, btnCepat3}) {
            b.setToolTipText("Grouping iDRG → Final iDRG → Import → Grouping INACBG sekaligus; berhenti sebelum Final INACBG atau bila perlu keputusan koder");
            b.addActionListener(e -> prosesCepat());
        }
        btnRangkuman2.addActionListener(e -> bukaRangkuman(true));
        btnRangkuman3.addActionListener(e -> bukaRangkuman(false));
        btnKeluar.addActionListener(e -> keluar());
        getRootPane().registerKeyboardAction(e -> simpanDataKlaim(),
                KeyStroke.getKeyStroke(KeyEvent.VK_S, java.awt.event.InputEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(internalFrame, BorderLayout.CENTER);
        aturUkuran(null); // pemanggil Khanza menimpa dengan aturUkuran(internalFrame1)
    }

    private JPanel bangunLangkah1() {
        JPanel isi = new PanelLebarIkut();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        // ---- pelayanan ----
        JPanel k1 = kartu("Jaminan dan pelayanan");
        baris(k1, 0, "Jaminan :", cmbJaminan, "COB :", cmbCob);
        baris(k1, 1, "Jenis rawat :", cmbJenisRawat, "Hak kelas :", cmbKelas);
        baris(k1, 2, "Masuk :", deret(tMasuk, teks("Pulang :"), tPulang, lblLama), "Cara masuk :", cmbCaraMasuk);
        baris(k1, 3, "DPJP :", tDokter, "Cara pulang :", cmbStatusPulang);
        baris(k1, 4, "Tekanan darah :", deret(tSistole, teks("/"), tDiastole, teks("mmHg"), teks("    Berat lahir :"), tBeratLahir, teks("gram")));
        tMasuk.setToolTipText("yyyy-MM-dd HH:mm:ss");
        tPulang.setToolTipText("yyyy-MM-dd HH:mm:ss");
        isi.add(k1);

        // ---- tarif ----
        JPanel k2 = kartu("Tarif rumah sakit (18 komponen manual E-Klaim)");
        String[] nama = {"Prosedur non bedah", "Prosedur bedah", "Konsultasi", "Tenaga ahli", "Keperawatan", "Penunjang",
                "Radiologi", "Laboratorium", "Pelayanan darah", "Rehabilitasi", "Kamar/akomodasi", "Rawat intensif",
                "Obat", "Obat kronis", "Obat kemoterapi", "Alkes", "BMHP", "Sewa alat"};
        String[] ketTarif = {
            "Total tarif untuk tindakan medik non-operatif dan non-invasif (tidak dilakukan di kamar operasi), mis. kateterisasi jantung.",
            "Total tarif untuk tindakan medik operatif maupun invasif yang dilakukan di kamar operasi.",
            "Total tarif untuk konsul, visite, atau pemeriksaan oleh dokter umum/spesialis/sub-spesialis dalam satu episode.",
            "Total tarif untuk konsul atau visite tenaga ahli dalam satu episode, mis. konsul nutrisionis atau fisioterapis.",
            "Total tarif untuk tindakan keperawatan seperti buka jahitan, perawatan luka, dan lainnya dalam satu episode.",
            "Total tarif untuk tindakan penunjang di luar laboratorium maupun radiologi, mis. Echo, EKG, Holter, dll.",
            "Total tarif untuk pemeriksaan radiologi dalam satu episode (X-Ray, USG, MRI, CT-Scan, Angiogram, dll.).",
            "Total tarif untuk pemeriksaan laboratorium dalam satu episode (Mikrobiologi, PA, PK, Hematologi, dll.).",
            "Total tarif pemakaian darah dalam satu episode.",
            "Total tarif untuk tindakan rehabilitasi (Fisioterapi, Terapi Okupasi, Rehabilitasi Psikososial, dll.).",
            "Total tarif kamar/akomodasi pasien dalam satu episode, termasuk recovery room & tarif administrasi.",
            "Total tarif kamar/akomodasi pasien di ruang intensif dalam satu episode (ICU, ICCU, NICU, PICU, HCU, dll.).",
            "Total tarif obat-obatan selama episode rawat inap atau rawat jalan (7 hari) di luar obat kemoterapi & obat kronis 23 hari.",
            "Total tarif obat-obatan yang diberikan kepada pasien rawat jalan untuk 23 hari.",
            "Total tarif obat-obatan kemoterapi rawat jalan maupun rawat inap dalam satu episode pelayanan.",
            "Total tarif alat kesehatan yang diberikan kepada pasien dalam satu episode, mis. Stent, Implan, dll.",
            "BMHP (Bahan Medis Habis Pakai) di luar paket perawatan, mis. oksigen, jelly, alkohol, dsb.",
            "Total tarif sewa alat medis yang digunakan dalam tindakan tertentu, mis. Ventilator, Nebulizer, Syringe Pump, dll."
        };
        DocumentListener hitung = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitungTotal(); }
            public void removeUpdate(DocumentEvent e) { hitungTotal(); }
            public void changedUpdate(DocumentEvent e) { hitungTotal(); }
        };
        for (int i = 0; i < KlaimData.KUNCI_TARIF.length; i++) {
            widget.TextBox t = isian(110);
            t.setHorizontalAlignment(JTextField.RIGHT);
            t.setToolTipText("<html><body style='width:280px'>" + ketTarif[i] + "</body></html>");
            t.getDocument().addDocumentListener(hitung);
            tTarif.put(KlaimData.KUNCI_TARIF[i], t);
        }
        for (int r = 0; r < 6; r++) {
            List<Object> sel = new ArrayList<Object>();
            for (int c = 0; c < 3; c++) {
                int i = r * 3 + c;
                JLabel lbl = label(nama[i] + " :", 110);
                lbl.setToolTipText("<html><body style='width:280px'>" + ketTarif[i] + "</body></html>");
                sel.add(lbl);
                sel.add(tTarif.get(KlaimData.KUNCI_TARIF[i]));
            }
            baris(k2, r, sel.toArray());
        }
        lblTotalTarif.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblTotalTarif.setForeground(TemaKhanza.AKSEN);
        lblTotalTarif.setToolTipText("<html><body style='width:280px'>Total nilai tertagih pada perawatan dalam satu episode, tidak termasuk item Tarif Non INA-CBG.</body></html>");
        btnAnalisaBilling.setToolTipText("Buka daftar item billing: tiap item diarahkan otomatis ke komponen tarif dan bisa diganti sebelum diterapkan ke 18 isian tarif");
        btnAnalisaBilling.addActionListener(e -> analisaBilling());
        baris(k2, 6, "Total :", deret(lblTotalTarif, teks("   "), btnAnalisaBilling));
        tPoliEks.setToolTipText("Nilai tagihan untuk poli eksekutif yang dibayar oleh pasien");
        tIcuLos.setToolTipText("Total jumlah hari rawat intensif");
        tVentJam.setToolTipText("Total jumlah jam pemakaian ventilator");
        tNaikLos.setToolTipText("Jumlah hari naik kelas rawat");
        isi.add(k2);

        // ---- bagian kontekstual ----
        JPanel k3 = new JPanel();
        k3.setOpaque(false);
        k3.setLayout(new BoxLayout(k3, BoxLayout.Y_AXIS));
        k3.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU),
                "Bagian khusus — otomatis dari data SIMRS, bisa diaktifkan/dinonaktifkan petugas",
                TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Tahoma", Font.BOLD, 11), TemaKhanza.AKSEN));

        // tiap baris: label kolom pertama rata kanan selebar judul bagian (isian sejajar combo saklar); null = baris baru
        tambahBagian(k3, "tb", "TB / SITB", null, teks("No. register SITB :"), tSitb, abu(lblTB));
        tambahBagian(k3, "eksekutif", "Poli eksekutif", KlaimSetting.FITUR_EKSEKUTIF, teks("Tarif poli eksekutif :"), tPoliEks);
        tambahBagian(k3, "icu", "ICU & ventilator", null, teks("Lama ICU (hari) :"), tIcuLos,
                null, teks("Ventilator :"), chkVent, teks("mulai :"), tVentMulai, teks("selesai :"), tVentSelesai, teks("lama (jam) :"), tVentJam);
        chkVent.setText("dipakai");
        chkVent.setOpaque(false);
        tambahBagian(k3, "hd", "Hemodialisa", null, teks("Dializer :"), cmbDializer);
        tambahBagian(k3, "darah", "Kantong darah", null, teks("Jumlah kantong :"), tKantong);
        String[] apHuruf = {"A", "P", "G", "A", "R"};
        String[] apNama = {"Appearance (warna kulit)", "Pulse (denyut jantung)", "Grimace (refleks)", "Activity (tonus otot)", "Respiration (napas)"};
        List<JComponent> ap = new ArrayList<JComponent>();
        ap.add(teks(""));
        for (int i = 0; i < 5; i++) {
            JLabel h = new JLabel(apHuruf[i], javax.swing.SwingConstants.CENTER);
            h.setPreferredSize(new Dimension(30, 16));
            h.setForeground(ABU);
            h.setToolTipText(apNama[i]);
            ap.add(h);
        }
        ap.add(null);
        ap.add(teks("Menit 1 :"));
        for (int i = 0; i < 5; i++) { tApgar1[i] = isian(30); tApgar1[i].setToolTipText(apNama[i]); tApgar1[i].setHorizontalAlignment(JTextField.CENTER); ap.add(tApgar1[i]); }
        ap.add(null);
        ap.add(teks("Menit 5 :"));
        for (int i = 0; i < 5; i++) { tApgar5[i] = isian(30); tApgar5[i].setToolTipText(apNama[i]); tApgar5[i].setHorizontalAlignment(JTextField.CENTER); ap.add(tApgar5[i]); }
        tambahBagian(k3, "apgar", "APGAR bayi", null, ap.toArray(new JComponent[0]));
        taKelahiran.setEditable(false);
        taKelahiran.setRows(2);
        taKelahiran.setColumns(60);
        taKelahiran.setOpaque(false);
        tambahBagian(k3, "persalinan", "Persalinan", null, teks("Usia kehamilan (mgg) :"), tUsiaHamil, teks("G"), tGravida, teks("P"), tPartus,
                teks("A"), tAbortus, null, teks("Onset kontraksi :"), cmbOnset, null, teks("Kelahiran :"), taKelahiran);
        tambahBagian(k3, "alteplase", "Alteplase (stroke)", KlaimSetting.FITUR_ALTEPLASE, teks("Pemberian alteplase :"), cmbAlteplase);
        tambahBagian(k3, "bayi", "Bayi baru lahir (73)", KlaimSetting.FITUR_BAYI_73, teks("Status bayi :"), cmbBayi,
                abu(teks("nomor kartu = kartu ibu (klaim_ibu)")));
        tambahBagian(k3, "identitas_khusus", "Identitas khusus", KlaimSetting.FITUR_IDENTITAS_KHUSUS, teks("Jenis nomor kartu :"), cmbKartuT);
        tambahBagian(k3, "naik_kelas", "Naik kelas", null, teks("Naik ke :"), cmbNaik, teks("Lama (hari) :"), tNaikLos,
                null, teks("Pembayar :"), cmbPembayar, teks("% tambahan VIP :"), tPersenVip);
        tambahBagian(k3, "adl", "ADL score", null, teks("Sub-acute :"), tAdlSub, teks("Chronic :"), tAdlChronic);
        isi.add(k3);

        cmbJaminan.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED && !sedangIsi) {
                segarkanBagian("bayi");
                segarkanBagian("identitas_khusus");
            }
        });
        cmbJenisRawat.addItemListener(e -> {
            if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED && !sedangIsi) segarkanBagian("eksekutif");
        });
        return isi;
    }

    private void tambahBagian(JPanel wadah, String kunci, String judul, String fitur, JComponent... isi) {
        Bagian b = new Bagian(kunci, judul, fitur);
        // null = pindah baris; tiap baris FlowLayout kiri. Label pertama tiap baris = kolom label
        // (lebar judul bagian, rata kanan) sehingga isian sejajar dengan combo saklar di kepala bagian.
        JPanel brs = null;
        boolean awalBaris = true;
        for (JComponent c : isi) {
            if (c == null) {
                awalBaris = true;
                continue;
            }
            if (awalBaris) {
                awalBaris = false;
                brs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
                brs.setOpaque(false);
                brs.setAlignmentX(0f);
                b.isi.add(brs);
                JLabel kolom = c instanceof JLabel && !(c.getClientProperty("abu") != null) ? (JLabel) c : new JLabel();
                kolom.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
                kolom.setPreferredSize(new Dimension(LEBAR_JUDUL_BAGIAN, kolom.getText().isEmpty() && c instanceof JLabel ? 16 : 23));
                brs.add(kolom);
                if (kolom == c) continue;
            }
            brs.add(c);
        }
        bagian.put(kunci, b);
        wadah.add(b.panel);
    }

    private void segarkanBagian(String kunci) {
        Bagian b = bagian.get(kunci);
        if (b != null) b.segarkan();
    }

    // ---- Langkah 2: coding & grouping iDRG ----
    private JPanel bangunLangkah2() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setOpaque(false);
        JPanel koding = new JPanel(new java.awt.GridLayout(2, 1, 0, 4));
        koding.setOpaque(false);
        koding.add(pDxIdrg);
        koding.add(pPxIdrg);
        p.add(koding, BorderLayout.CENTER);

        // satu baris: hasil iDRG di kiri, SITB (bila perlu) di kanan; catatan di bawahnya hanya bila ada
        JPanel bawah = new JPanel(new BorderLayout(6, 0));
        bawah.setOpaque(false);
        panelSitb2.setOpaque(false);
        panelSitb2.add(teks("No. SITB :"));
        panelSitb2.add(tSitb2);
        panelSitb2.add(btnValidSitb);
        panelSitb2.add(btnBatalSitb);
        panelSitb2.add(lblSitb2);
        lblHasilIdrg.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        bawah.add(lblHasilIdrg, BorderLayout.CENTER);
        bawah.add(panelSitb2, BorderLayout.EAST);
        lblInfo2.setForeground(ORANYE);
        lblInfo2.setBorder(BorderFactory.createEmptyBorder(0, 8, 2, 8));
        bawah.add(lblInfo2, BorderLayout.SOUTH);
        p.add(bawah, BorderLayout.SOUTH);

        btnGroupIdrg.setToolTipText("Kirim data klaim + coding iDRG lalu grouping (kriteria 5)");
        btnFinalIdrg.setToolTipText("Tampil hanya bila hasil grouping iDRG valid (kriteria 7–8)");
        btnEditIdrg.setToolTipText("Buka kembali iDRG; hasil INACBG ikut dihapus (kriteria 11)");
        btnGroupIdrg.addActionListener(e -> groupingIdrg());
        btnFinalIdrg.addActionListener(e -> finalIdrg());
        btnEditIdrg.addActionListener(e -> editUlangIdrg());
        btnValidSitb.addActionListener(e -> validasiSitb());
        btnBatalSitb.addActionListener(e -> batalSitb());
        pDxIdrg.setSaatBerubah(this::segarkanSitb2);
        return p;
    }

    // ---- Langkah 3: coding & grouping INACBG ----
    private JPanel bangunLangkah3() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setOpaque(false);
        lblInfo3.setForeground(ABU);
        lblInfo3.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        p.add(lblInfo3, BorderLayout.NORTH);
        JPanel koding = new JPanel(new java.awt.GridLayout(2, 1, 0, 4));
        koding.setOpaque(false);
        koding.add(pDxIna);
        koding.add(pPxIna);
        p.add(koding, BorderLayout.CENTER);

        // baris 1: hasil INACBG + tambahan biaya; baris 2: special CMG (label pendek di kiri tiap pilihan)
        JPanel bawah = new JPanel(new BorderLayout(6, 2));
        bawah.setOpaque(false);
        lblHasilIna.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        bawah.add(lblHasilIna, BorderLayout.CENTER);
        bawah.add(deret(teks("Tambahan naik kelas :"), lblSelisih, teks("  ditanggung :"), cmbSelisih), BorderLayout.EAST);
        JPanel cmg = new JPanel(new GridBagLayout());
        cmg.setOpaque(false);
        String[] judul = {"Procedure", "Prosthesis", "Investigation", "Drug"};
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(1, 3, 1, 3);
        gc.fill = GridBagConstraints.HORIZONTAL;
        JLabel jc = teks("Special CMG :");
        jc.setFont(jc.getFont().deriveFont(Font.BOLD));
        cmg.add(jc, gc);
        for (int i = 0; i < 4; i++) {
            cmbCmg[i] = combo(new String[]{"none : None"}, 150);
            cmbCmg[i].setToolTipText("Special " + judul[i].toLowerCase());
            gc.weightx = 0;
            cmg.add(teks(judul[i]), gc);
            gc.weightx = 1;
            cmg.add(cmbCmg[i], gc);
        }
        gc.weightx = 0;
        cmg.add(btnCmg, gc);
        cmg.setBorder(BorderFactory.createEmptyBorder(0, 5, 2, 0));
        bawah.add(cmg, BorderLayout.SOUTH);
        p.add(bawah, BorderLayout.SOUTH);

        lblSelisih.setFont(lblSelisih.getFont().deriveFont(Font.BOLD));
        btnImport.setToolTipText("Salin coding iDRG final ke INACBG (kriteria 13); kode IM tidak berlaku diberi peringatan (kriteria 14)");
        btnFinalIna.setToolTipText("Tampil hanya bila hasil grouping INACBG valid (kriteria 16–17)");
        btnImport.addActionListener(e -> importIdrg());
        btnGroupIna.addActionListener(e -> groupingInacbg());
        btnCmg.addActionListener(e -> terapkanCmg());
        btnFinalIna.addActionListener(e -> finalInacbg());
        btnEditIna.addActionListener(e -> editUlangInacbg());
        return p;
    }

    // ---- Langkah 4: final klaim, kirim, cetak, status ----
    private JPanel bangunLangkah4() {
        JPanel p = new JPanel(new BorderLayout(4, 8));
        p.setOpaque(false);
        lblRingkasan4.setVerticalAlignment(SwingConstants.TOP);
        lblRingkasan4.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        p.add(lblRingkasan4, BorderLayout.CENTER);
        btnKirim.setToolTipText("send_claim_individual — kirim klaim final ke data center Kemkes");
        btnStatusBpjs.setToolTipText("get_claim_status — cek status verifikasi klaim di BPJS Kesehatan");
        btnSinkron.setToolTipText("Bandingkan status lokal dengan E-Klaim; data lokal disesuaikan bila klaim di-edit ulang di E-Klaim");
        btnFinalKlaim.addActionListener(e -> finalKlaim());
        btnEditKlaim.addActionListener(e -> editUlangKlaim());
        btnKirim.addActionListener(e -> kirimOnline());
        btnStatusBpjs.addActionListener(e -> cekStatusBpjs());
        btnCetak.addActionListener(e -> cetakKlaim());
        btnSinkron.addActionListener(e -> sinkronStatus());
        btnEncounter.addActionListener(e -> kirimEncounter());
        return p;
    }

    /** Panel ringkasan dalam scroll vertikal: lebar tetap, isi panjang (top-up, special CMG) tidak terpotong. */
    private javax.swing.JScrollPane gulirRingkasan(JPanel isi) {
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(isi, javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU));
        sp.getViewport().setBackground(TemaKhanza.BIRU_MUDA);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setPreferredSize(new Dimension(300, 100));
        return sp;
    }

    private JPanel bangunRingkasan() {
        JPanel p = new PanelRingkasan(new GridBagLayout());
        p.setOpaque(true);
        p.setBackground(TemaKhanza.BIRU_MUDA);
        // lebar diatur gulirRingkasan (290 px); tinggi mengikuti isi
        p.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        rTarif.setFont(rTarif.getFont().deriveFont(Font.BOLD, 13f));
        rTarifIna.setFont(rTarifIna.getFont().deriveFont(Font.BOLD, 13f));
        rTarifIna.setForeground(TemaKhanza.AKSEN);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(1, 0, 1, 0);
        int y = 0;
        Object[][] isi = {
            {"Tarif RS", rTarif}, {"Hasil iDRG", rIdrg}, {"Hasil INACBG", rInacbg}, {"Tarif INACBG", rTarifIna},
            {jNaik, rNaik}, {"Tahap klaim", rTahap}
        };
        for (Object[] r : isi) {
            JLabel j = r[0] instanceof JLabel ? (JLabel) r[0] : new JLabel((String) r[0]);
            j.setForeground(ABU);
            g.gridy = y++;
            g.insets = new Insets(5, 0, 0, 0);
            p.add(j, g);
            g.gridy = y++;
            g.insets = new Insets(0, 0, 1, 0);
            p.add((JComponent) r[1], g);
        }
        g.gridy = y++;
        g.insets = new Insets(10, 0, 2, 0);
        JLabel st = new JLabel("Status");
        st.setForeground(ABU);
        p.add(st, g);
        g.insets = new Insets(1, 0, 1, 0);
        for (JLabel l : new JLabel[]{sKlaim, sDcKemkes, sBpjs, sSitb, sEncounter, sMigrasi}) {
            g.gridy = y++;
            p.add(l, g);
        }
        g.gridy = y++;
        g.insets = new Insets(10, 0, 0, 0);
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        taPeringatan.setEditable(false);
        taPeringatan.setLineWrap(true);
        taPeringatan.setWrapStyleWord(true);
        taPeringatan.setForeground(ORANYE);
        taPeringatan.setOpaque(false);
        taPeringatan.setFocusable(false);
        ((javax.swing.text.DefaultCaret) taPeringatan.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE); // jangan gulir panel ke bawah
        p.add(taPeringatan, g);
        return p;
    }

    // =====================================================================
    // Muat & tampilkan
    // =====================================================================

    private void siapkanLayanan() {
        if (koneksi == null) {
            koneksi = fungsi.koneksiDB.condb();
            repo = new KlaimRepo(koneksi);
            setting = KlaimSetting.muat(repo);
            layanan = new KlaimLayanan(KlaimLayanan.pengirimEklaim(), repo, setting);
            alur = new KlaimAlur(layanan, repo, setting);
            for (KlaimPanelKoding pk : new KlaimPanelKoding[]{pDxIdrg, pPxIdrg, pDxIna, pPxIna}) pk.setRepo(repo);
            pDxIdrg.setSumberSimrs(() -> kodingSimrs(true));
            pPxIdrg.setSumberSimrs(() -> kodingSimrs(false));
            final KlaimSaran saran = new KlaimSaran(koneksi, repo);
            pDxIdrg.setSumberSaran(() -> saran.saran(noRawat, noRM, true, true));
            pPxIdrg.setSumberSaran(() -> saran.saran(noRawat, noRM, false, true, d));
            pDxIna.setSumberSimrs(null);
            pPxIna.setSumberSimrs(null);
        }
    }

    /** Koding iDRG dari SJP (data_sjp) bila sudah diisi dokter, selain itu dari diagnosa_pasien/prosedur_pasien. Di latar. */
    private KlaimKoding kodingSimrs(boolean diagnosa) {
        List<String> tidakAda = new ArrayList<String>();
        String[] sumber = {""};
        KlaimKoding k = repo.kodingAwal(noRawat, diagnosa, tidakAda, sumber);
        if (!tidakAda.isEmpty()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "Diambil dari " + ("SJP".equals(sumber[0]) ? "Surat Jaminan Pelayanan (SJP)" : "diagnosa/prosedur SIMRS")
                    + ".\nKode berikut tidak diambil (tidak ada / tidak berlaku di master iDRG):\n" + String.join("\n", tidakAda)
                    + "\n\nPilih penggantinya dari daftar Saran.",
                    "Ambil dari SJP/SIMRS", JOptionPane.INFORMATION_MESSAGE));
        }
        return k;
    }

    /** Baca keadaan klaim (status, ringkasan, koding, CMG) dari tabel lokal. Dipanggil di latar. */
    private Keadaan bacaKeadaan(KlaimData data, boolean saranSimrs) {
        Keadaan k = new Keadaan();
        String sep = data.noSep;
        k.status = repo.status(sep);
        k.grp = repo.ringkasanGrouping(sep);
        k.klaimAda = repo.adaKlaimBaru(sep);
        k.enc = repo.adaEncounter(noRawat);
        k.migrasi = repo.migrasiTerpasang();
        k.sitbOk = repo.sitbTervalidasi(data.noRM, sep);
        repo.bacaKoding(k.dxIdrg, sep);
        repo.bacaKoding(k.pxIdrg, sep);
        repo.bacaKoding(k.dxIna, sep);
        repo.bacaKoding(k.pxIna, sep);
        k.stage2 = repo.bacaStage2(sep);
        k.selisih = repo.selisihBayar(sep);
        k.topup = repo.bacaTopup(sep);
        k.dcKemkesOk = "OK".equalsIgnoreCase(repo.logTerakhir(sep, KlaimAlur.AKSI_KIRIM_ONLINE));
        k.statusBpjs = repo.logTerakhir(sep, KlaimAlur.AKSI_STATUS_BPJS);
        org.json.JSONObject ri = repo.responsGrouperTerakhir(sep, "idrg", null);
        if (ri != null) {
            k.costWeight = ri.optString("cost_weight", "");
            k.drgCostWeight = ri.optString("drg_cost_weight", "");
            k.totalCostWeight = ri.optString("total_cost_weight", "");
            k.nbr = ri.optString("nbr", "");
            k.totalKlaimIdrg = ri.has("total_claim") ? ri.optString("total_claim", "")
                    : ri.has("total_tariff") ? ri.optString("total_tariff", "") : ri.optString("tariff", "");
            k.debugIdrg = ri.optString("debug", ri.optString("logic", ri.optString("trace", "")));
            if (k.debugIdrg.isEmpty()) k.debugIdrg = formatJson(ri);
        }
        org.json.JSONObject rn = repo.responsGrouperTerakhir(sep, "inacbg", null);
        if (rn != null) {
            k.tambahanGrouping = rn.optDouble("add_payment_amt", 0);
            k.debugInacbg = rn.optString("debug", "");
            if (k.debugInacbg.isEmpty()) k.debugInacbg = formatJson(rn);
        }
        if (saranSimrs && k.status.tahap == KlaimStatus.Tahap.S0_BELUM_GROUPING_IDRG && k.dxIdrg.daftar.isEmpty() && k.pxIdrg.daftar.isEmpty()) {
            List<String> tidakAda = new ArrayList<String>();
            String[] sDx = {""}, sPx = {""};
            k.dxIdrg = repo.kodingAwal(noRawat, true, tidakAda, sDx);
            k.pxIdrg = repo.kodingAwal(noRawat, false, tidakAda, sPx);
            if (!k.dxIdrg.daftar.isEmpty() || !k.pxIdrg.daftar.isEmpty()) {
                boolean sjp = "SJP".equals(sDx[0]) || "SJP".equals(sPx[0]);
                k.catatan.add("Coding iDRG diisi dari " + (sjp ? "Surat Jaminan Pelayanan (SJP) dokter" : "diagnosa/prosedur SIMRS")
                        + " — periksa sebelum grouping.");
                KlaimKoding.Kode u = k.dxIdrg.utama();
                KlaimRepo.Kontrol kt = u != null && u.kode.toUpperCase().startsWith("Z09") ? repo.kunjunganKontrol(noRawat) : null;
                if (kt != null) k.catatan.add(kt.uraian() + " → diagnosa utama " + u.kode + ", diagnosa dokter menjadi sekunder.");
            }
            if (!tidakAda.isEmpty()) {
                List<String> kode = new ArrayList<String>();
                for (String t : tidakAda) kode.add(t.contains(" (") ? t.substring(0, t.indexOf(" (")) : t);
                k.catatan.add("Tidak berlaku di iDRG: " + String.join(", ", kode) + " — pilih penggantinya dari daftar Saran.");
            }
        }
        return k;
    }

    /** @param pertahankanSaklar true = saklar manual yang sedang dipakai tetap (Muat ulang). */
    private void muat(boolean pertahankanSaklar) {
        final Map<String, KlaimData.Saklar> saklarLama = new LinkedHashMap<String, KlaimData.Saklar>(d.bagian);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        executor.submit(() -> {
            try {
                siapkanLayanan();
                boolean admin = "Admin Utama".equals(akses.getkode());
                KlaimMuat.Hasil h = new KlaimMuat(koneksi).muat(noRawat, noRM, namaPasien, akses.getkode(), admin);
                if (h.ditemukan) repo.bacaTambahan(h.data);
                if (pertahankanSaklar) {
                    h.data.bagian.clear();
                    h.data.bagian.putAll(saklarLama);
                }
                Keadaan k = h.ditemukan ? bacaKeadaan(h.data, true) : null;
                SwingUtilities.invokeLater(() -> {
                    hasilMuat = h;
                    d = h.data;
                    status = k == null ? null : k.status;
                    if (!pertahankanSaklar) {
                        langkahAktif = status == null || status.tahap == KlaimStatus.Tahap.S0_BELUM_GROUPING_IDRG ? 1 : status.tahap.langkah;
                    }
                    tampilkan();
                    terapkanKeadaan(k, true);
                    setCursor(Cursor.getDefaultCursor());
                    if (!h.ditemukan) {
                        JOptionPane.showMessageDialog(this, "Kunjungan ini tidak memiliki SEP; klaim tidak dapat dibuat.", "Klaim iDRG", JOptionPane.WARNING_MESSAGE);
                    }
                });
            } catch (Exception e) {
                System.out.println("Notif KlaimIDRG muat : " + e);
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    JOptionPane.showMessageDialog(this, "Gagal memuat data klaim: " + e.getMessage(), "Klaim iDRG", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
    }

    private static void pilih(widget.ComboBox c, String[] daftar, String kode) {
        int i = KlaimKode.cari(daftar, kode);
        if (i >= 0) c.setSelectedIndex(i);
    }

    /** KlaimData → isian. */
    private void tampilkan() {
        sedangIsi = true;
        lblPasien.setText(namaPasien + "   (" + noRM + ")");
        lblIdentitas.setText("No. Rawat " + noRawat + "   ·   SEP " + d.noSep + "   ·   Kartu " + d.noKartu
                + "   ·   " + ("1".equals(d.jenisRawat) ? "Rawat inap" : "Rawat jalan") + "   ·   Lahir " + d.tglLahir + " (" + d.jenisKelamin + ")");
        pilih(cmbJaminan, KlaimKode.JAMINAN, d.payorId);
        pilih(cmbCob, KlaimKode.COB, d.cobCd);
        pilih(cmbJenisRawat, KlaimKode.JENIS_RAWAT, KlaimJson.jenisRawat(d));
        pilih(cmbKelas, KlaimKode.KELAS, d.kelasRawat);
        pilih(cmbCaraMasuk, KlaimKode.CARA_MASUK, d.caraMasuk);
        pilih(cmbStatusPulang, KlaimKode.STATUS_PULANG, d.statusPulang);
        tMasuk.setText(d.tglMasuk);
        tPulang.setText(d.tglPulang);
        lblLama.setText("  " + KlaimMuat.lamaHari(d.tglMasuk, d.tglPulang) + " hari");
        tDokter.setText(d.namaDokter);
        tSistole.setText(d.sistole);
        tDiastole.setText(d.diastole);
        tBeratLahir.setText(d.beratLahir);
        for (Map.Entry<String, widget.TextBox> e : tTarif.entrySet()) {
            String v = d.tarif.get(e.getKey());
            e.getValue().setText(v == null ? "0" : v);
        }
        tPoliEks.setText(d.tarifPoliEks.isEmpty() ? "0" : d.tarifPoliEks);
        tIcuLos.setText(d.icuLos);
        chkVent.setSelected(d.ventilator);
        tVentMulai.setText(d.ventilatorMulai);
        tVentSelesai.setText(d.ventilatorSelesai);
        tVentJam.setText(d.ventilatorHour);
        pilih(cmbDializer, KlaimKode.DIALIZER, d.dializerSingleUse);
        tKantong.setText(d.kantongDarah);
        for (int i = 0; i < 5; i++) {
            tApgar1[i].setText(String.valueOf(d.apgarMenit1[i]));
            tApgar5[i].setText(String.valueOf(d.apgarMenit5[i]));
        }
        tUsiaHamil.setText(d.usiaKehamilan);
        tGravida.setText(d.gravida);
        tPartus.setText(d.partus);
        tAbortus.setText(d.abortus);
        pilih(cmbOnset, KlaimKode.ONSET, d.onsetKontraksi);
        StringBuilder kl = new StringBuilder();
        for (KlaimData.Kelahiran k : d.kelahiran) {
            kl.append("Kelahiran ").append(k.urutan).append(": ").append(k.cara).append(", ").append(k.waktu).append(", ")
              .append(k.letakJanin).append(", ").append(k.kondisi).append(", SHK ").append(k.shkAmbil.isEmpty() ? "-" : k.shkAmbil).append('\n');
        }
        taKelahiran.setText(kl.length() == 0 ? "Belum ada data kelahiran (catatan persalinan)." : kl.toString().trim()
                + (setting.aktif(KlaimSetting.FITUR_PERSALINAN) ? "" : "\n(rincian kelahiran dikirim bila fitur persalinan diaktifkan)"));
        pilih(cmbAlteplase, KlaimKode.YA_TIDAK, d.alteplaseInd);
        pilih(cmbBayi, KlaimKode.BAYI_STATUS, d.bayiLahirStatusCd);
        pilih(cmbKartuT, KlaimKode.NOMOR_KARTU_T, d.nomorKartuT);
        tSitb.setText(d.noSitb);
        lblTB.setText("Hasil akhir TB: " + (d.hasilAkhirTB.isEmpty() ? "-" : d.hasilAkhirTB) + "  · validasi nomor SITB di Langkah 2");
        pilih(cmbNaik, KlaimKode.NAIK_KELAS, d.naikKelasKelas);
        tNaikLos.setText(d.naikKelasLos);
        pilih(cmbPembayar, KlaimKode.PEMBAYAR, d.naikKelasPembayar);
        tPersenVip.setText(d.persenVip);
        tAdlSub.setText(d.adlSubAcute);
        tAdlChronic.setText(d.adlChronic);
        sedangIsi = false;
        for (Bagian b : bagian.values()) b.segarkan();
        hitungTotal();
        terapkanKunci();
        SwingUtilities.invokeLater(() -> scr1.getVerticalScrollBar().setValue(0));
    }

    /** Keadaan lokal → status, ringkasan, koding, tombol (kriteria 19–24). */
    private void terapkanKeadaan(Keadaan k, boolean isiKoding) {
        keadaan = k;
        if (k == null) {
            tampilkanRingkasan(new String[8], false, false, false);
            aturTombol();
            pilihLangkah(1);
            return;
        }
        status = k.status;
        if (isiKoding) {
            pDxIdrg.setKoding(k.dxIdrg);
            pPxIdrg.setKoding(k.pxIdrg);
            pDxIna.setKoding(k.dxIna);
            pPxIna.setKoding(k.pxIna);
            for (int i = 0; i < 4; i++) {
                cmbCmg[i].setModel(new DefaultComboBoxModel(new String[]{"none : None"}));
                for (String[] s : k.stage2) {
                    if (s[3].equalsIgnoreCase(TIPE_CMG[i]) || (i == 3 && s[3].toLowerCase().contains("drug"))) {
                        cmbCmg[i].addItem(s[1].isEmpty() ? s[0] : s[1]);
                        cmbCmg[i].setSelectedIndex(cmbCmg[i].getItemCount() - 1);
                    }
                }
            }
            selisih = KlaimMuat.angka(KlaimRepo.bersihAngka(k.selisih));
            if (selisih <= 0) selisih = k.tambahanGrouping; // belum final: dari respons grouping INACBG terakhir
            lblSelisih.setText(rupiah(selisih));
            tSitb2.setText(d.noSitb);
        }
        tampilkanRingkasan(k.grp, k.klaimAda, k.enc, k.migrasi);
        String[] g = k.grp;
        String cw = !k.drgCostWeight.isEmpty() ? k.drgCostWeight : k.costWeight;
        StringBuilder infoIdrg = new StringBuilder();
        if (g[0] == null || g[0].isEmpty()) {
            infoIdrg.append("<html><b>Hasil iDRG:</b> belum grouping</html>");
        } else {
            infoIdrg.append("<html><b>Hasil iDRG:</b> ").append(esc(g[2])).append(" — ").append(esc(g[3]))
                    .append("  <span style='color:#6b6b6b'>(MDC ").append(esc(g[0])).append(" ").append(esc(g[1])).append(")</span>");
            if (!cw.isEmpty()) infoIdrg.append("  · CW <b>").append(esc(cw)).append("</b>");
            if (!k.nbr.isEmpty()) infoIdrg.append("  · NBR <b>").append(esc(k.nbr)).append("</b>");
            double tkIdrg = KlaimMuat.angka(KlaimRepo.bersihAngka(k.totalKlaimIdrg));
            if (tkIdrg > 0) infoIdrg.append("  · <b>").append(rupiah(tkIdrg)).append("</b>");
            if (!status.idrgValid) infoIdrg.append("  <span style='color:#b00020'><b>tidak valid — perbaiki coding</b></span>");
            infoIdrg.append("</html>");
        }
        lblHasilIdrg.setText(infoIdrg.toString());
        double tarifIna = KlaimMuat.angka(g[6]) + KlaimMuat.angka(g[7]);
        lblHasilIna.setText(g[4] == null || g[4].isEmpty() ? "<html><b>Hasil INACBG:</b> belum grouping</html>"
                : "<html><b>Hasil INACBG:</b> " + esc(g[4]) + " — " + esc(g[5]) + "   <b>" + rupiah(tarifIna) + "</b>"
                + (status.inacbgValid ? "" : "  <span style='color:#b00020'><b>tidak valid</b></span>") + "</html>");
        lblInfo2.setText(String.join("  ", k.catatan));
        lblInfo2.setVisible(!k.catatan.isEmpty());
        boolean saranImport = k.dxIna.daftar.isEmpty() && status.langkahInacbgTerbuka();
        lblInfo3.setText(saranImport ? "Tekan Import dari iDRG (bawah) untuk menyalin coding iDRG final." : "");
        lblInfo3.setVisible(saranImport);
        segarkanSitb2();
        lblRingkasan4.setText(ringkasanLangkah4(k));
        aturTombol();
        terapkanKunci();
        pilihLangkah(Math.max(1, Math.min(langkahAktif, 4)));
    }

    private void segarkanSitb2() {
        boolean perlu = (bagian.get("tb") != null && bagian.get("tb").aktif()) || pDxIdrg.getKoding().adaTB();
        panelSitb2.setVisible(perlu);
        if (keadaan != null) {
            lblSitb2.setText(keadaan.sitbOk ? "✓ tervalidasi" : "! belum divalidasi");
            lblSitb2.setForeground(keadaan.sitbOk ? HIJAU : ORANYE);
        }
    }

    private String ringkasanLangkah4(Keadaan k) {
        String[] g = k.grp;
        StringBuilder s = new StringBuilder("<html><table cellpadding='3'>");
        s.append(baris4("Tahap klaim", "<b>" + esc(status.tahap.label) + "</b>"));
        s.append(baris4("iDRG", g[2] == null || g[2].isEmpty() ? "-" : esc(g[2]) + " — " + esc(g[3])));
        s.append(baris4("INACBG", g[4] == null || g[4].isEmpty() ? "-" : esc(g[4]) + " — " + esc(g[5])));
        s.append(baris4("Tarif INACBG", rupiah(KlaimMuat.angka(g[6]) + KlaimMuat.angka(g[7]))));
        s.append(baris4("Tarif RS", rTarif.getText()));
        if (selisih > 0) s.append(baris4("Tambahan biaya naik kelas", rupiah(selisih)));
        s.append(baris4("DC Kemkes", k.dcKemkesOk ? "<span style='color:#2e7d32'><b>terkirim</b></span>" : "belum dikirim"));
        s.append(baris4("Status BPJS", k.statusBpjs.isEmpty() ? "-" : esc(k.statusBpjs)));
        s.append(baris4("Encounter SatuSehat", k.enc ? "ada" : "<span style='color:#b45f06'>belum ada</span>"));
        s.append("</table><br><span style='color:#6b6b6b'>Final klaim mengunci klaim di E-Klaim; Kirim online mengirim klaim final ke data center.<br>"
                + "Edit ulang klaim membuka kembali klaim yang sudah final.</span></html>");
        return s.toString();
    }

    private static String baris4(String a, String b) {
        return "<tr><td style='color:#6b6b6b'>" + a + "</td><td>" + b + "</td></tr>";
    }

    /** Tombol tampil sesuai tahap (kriteria 19–24); tanpa NIK coder semua aksi mati. */
    private void aturTombol() {
        boolean coder = hasilMuat != null && hasilMuat.ditemukan && !d.coderNik.isEmpty();
        KlaimStatus s = status;
        boolean ada = s != null;
        tampil(btnGroupIdrg, ada && s.bolehGroupingIdrg(), coder);
        tampil(btnFinalIdrg, ada && s.bolehFinalIdrg(), coder);
        tampil(btnEditIdrg, ada && s.bolehEditUlangIdrg() && s.tahap != KlaimStatus.Tahap.S5_KLAIM_FINAL, coder);
        boolean klaimAda = keadaan != null && keadaan.klaimAda;
        tampil(btnHapusKlaim, ada && klaimAda && !s.dataKlaimTerkunci(), coder);
        tampil(btnValidSitb, ada && !s.dataKlaimTerkunci(), coder && klaimAda);
        tampil(btnBatalSitb, ada && !s.dataKlaimTerkunci() && keadaan != null && keadaan.sitbOk, coder);
        tampil(btnImport, ada && s.bolehImport(), coder);
        tampil(btnGroupIna, ada && s.bolehGroupingInacbg(), coder);
        tampil(btnCmg, ada && s.tahap == KlaimStatus.Tahap.S3_INACBG_GROUPING, coder);
        tampil(btnFinalIna, ada && s.bolehFinalInacbg(), coder);
        tampil(btnEditIna, ada && s.bolehEditUlangInacbg(), coder);
        tampil(btnFinalKlaim, ada && s.bolehFinalKlaim(), coder);
        tampil(btnEditKlaim, ada && s.bolehEditKlaim(), coder);
        tampil(btnKirim, ada && s.bolehKirim(), coder);
        tampil(btnStatusBpjs, ada && klaimAda, true);
        tampil(btnCetak, ada && s.bolehCetak(), true);
        tampil(btnSinkron, ada && klaimAda, true);
        tampil(btnEncounter, ada && klaimAda && !s.dataKlaimTerkunci(), coder);
        tampil(btnAmbilDokter, ada && !s.dataKlaimTerkunci(), coder);
        boolean cepat = ada && s.tahap.ordinal() < KlaimStatus.Tahap.S4_INACBG_FINAL.ordinal();
        tampil(btnCepat2, cepat && !s.dataKlaimTerkunci(), coder);
        tampil(btnCepat3, cepat && s.dataKlaimTerkunci(), coder);
        for (widget.ComboBox c : cmbCmg) c.setEnabled(coder && ada && s.tahap == KlaimStatus.Tahap.S3_INACBG_GROUPING);
        cmbSelisih.setEnabled(coder && selisih > 0 && ada && s.tahap == KlaimStatus.Tahap.S3_INACBG_GROUPING);
        tSitb2.setEditable(coder && ada && !s.dataKlaimTerkunci());
        pDxIdrg.setTerkunci(!coder || !ada || s.dataKlaimTerkunci());
        pPxIdrg.setTerkunci(!coder || !ada || s.dataKlaimTerkunci());
        boolean inaTerkunci = !coder || !ada || !s.langkahInacbgTerbuka() || s.codingInacbgTerkunci();
        pDxIna.setTerkunci(inaTerkunci);
        pPxIna.setTerkunci(inaTerkunci);
    }

    private static void tampil(widget.Button b, boolean terlihat, boolean aktif) {
        b.setVisible(terlihat);
        b.setEnabled(aktif);
    }

    private void tampilkanRingkasan(String[] g, boolean klaimAda, boolean enc, boolean migrasi) {
        Keadaan k = keadaan;
        String abu = "<span style='color:#6b6b6b;font-weight:normal'>";
        StringBuilder idrg = new StringBuilder();
        if (g[0] == null || g[0].isEmpty()) {
            idrg.append("Belum grouping");
        } else {
            idrg.append("<html>").append(esc(g[2])).append(" — ").append(esc(g[3]))
                .append("<br>").append(abu).append("MDC ").append(esc(g[0])).append(' ').append(esc(g[1])).append("</span>");
            String cw = k != null && !k.drgCostWeight.isEmpty() ? k.drgCostWeight : (k == null ? "" : k.costWeight);
            if (!cw.isEmpty()) idrg.append("<br>").append(abu).append("DRG Cost weight </span>").append(esc(cw));
            if (k != null && !k.nbr.isEmpty()) {
                double nbrAngka = KlaimMuat.angka(KlaimRepo.bersihAngka(k.nbr));
                idrg.append("<br>").append(abu).append("NBR </span>").append(nbrAngka > 0 ? rupiah(nbrAngka) : esc(k.nbr));
            }
            if (k != null && !k.totalCostWeight.isEmpty() && !k.totalCostWeight.equals(cw)) {
                idrg.append("<br>").append(abu).append("Total CW </span>").append(esc(k.totalCostWeight));
            }
            if (k != null && !k.totalKlaimIdrg.isEmpty()) {
                double tk = KlaimMuat.angka(KlaimRepo.bersihAngka(k.totalKlaimIdrg));
                if (tk > 0) idrg.append("<br>").append(abu).append("Total klaim iDRG </span><b>").append(rupiah(tk)).append("</b>");
            }
            if (k != null) {
                for (String[] t : k.topup) {
                    idrg.append("<br>").append(abu).append("Top-up ").append(esc(t[2])).append(": </span>").append(esc(t[0]))
                        .append(' ').append(abu).append(esc(t[1])).append(t[3].isEmpty() ? "" : " (CW " + esc(t[3]) + ")").append("</span>");
                }
            }
            idrg.append("</html>");
        }
        rIdrg.setText(idrg.toString());
        rInacbg.setText(g[4] == null || g[4].isEmpty() ? "Belum grouping" : "<html>" + esc(g[4]) + "<br>" + esc(g[5]) + "</html>");
        double dasar = KlaimMuat.angka(g[6]), cmg = KlaimMuat.angka(g[7]);
        StringBuilder ina = new StringBuilder(dasar + cmg > 0 ? "<html>" + rupiah(dasar + cmg) : "-");
        if (dasar + cmg > 0) {
            if (k != null && !k.stage2.isEmpty()) {
                ina.append("<br>").append(abu).append("Dasar ").append(rupiah(dasar)).append("</span>");
                for (String[] s : k.stage2) {
                    ina.append("<br>").append(abu).append(esc(s[3])).append(": </span>").append(esc(s[1].isEmpty() ? s[0] : s[1]))
                       .append(' ').append(abu).append(rupiah(KlaimMuat.angka(KlaimRepo.bersihAngka(s[2])))).append("</span>");
                }
            }
            ina.append("</html>");
        }
        rTarifIna.setText(ina.toString());
        boolean naik = selisih > 0;
        rNaik.setText(naik ? "<html>" + rupiah(selisih) + "<br>" + abu + (k != null && KlaimMuat.angka(KlaimRepo.bersihAngka(k.selisih)) > 0 ? "final INACBG" : "hasil grouping INACBG")
                + "</span></html>" : "-");
        rNaik.setVisible(naik);
        jNaik.setVisible(naik);
        rTahap.setText(status == null ? "-" : status.tahap.label);
        tanda(sKlaim, klaimAda, "Klaim terdaftar di E-Klaim", "Klaim belum dikirim ke E-Klaim");
        if (k != null && k.dcKemkesOk) {
            tanda(sDcKemkes, true, "DC Kemkes: terkirim", "");
        } else if (status != null && status.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL) {
            tanda(sDcKemkes, false, "", "DC Kemkes: belum dikirim");
        } else {
            sDcKemkes.setText("DC Kemkes: -");
            sDcKemkes.setForeground(ABU);
        }
        String stBpjs = k == null ? "" : k.statusBpjs;
        if (stBpjs.isEmpty()) {
            sBpjs.setText("Status BPJS: -");
            sBpjs.setForeground(ABU);
        } else {
            sBpjs.setText("BPJS: " + stBpjs);
            sBpjs.setForeground(stBpjs.toLowerCase().contains("terkirim") || stBpjs.toLowerCase().contains("verif")
                    || stBpjs.toLowerCase().contains("normal") || stBpjs.toLowerCase().contains("layak") ? HIJAU : ORANYE);
        }
        boolean tb = bagian.get("tb").aktif();
        if (!tb) { sSitb.setText("SITB: tidak diperlukan"); sSitb.setForeground(ABU); }
        else if (keadaan != null && keadaan.sitbOk) tanda(sSitb, true, "SITB: tervalidasi", "");
        else tanda(sSitb, false, "", d.noSitb.isEmpty() ? "SITB: nomor belum diisi" : "SITB: belum divalidasi (Langkah 2)");
        tanda(sEncounter, enc, "Encounter SatuSehat ada", "Encounter SatuSehat belum ada");
        if (migrasi) { sMigrasi.setText("Tabel tambahan terpasang"); sMigrasi.setForeground(HIJAU); }
        else { sMigrasi.setText("<html>Migrasi klaim baru belum dijalankan:<br>saklar manual tidak tersimpan</html>"); sMigrasi.setForeground(ORANYE); }
        StringBuilder p = new StringBuilder();
        if (hasilMuat != null) for (String s : hasilMuat.peringatan) p.append("• ").append(s).append('\n');
        taPeringatan.setText(p.toString().trim());

        String chip;
        Color latar, teks;
        if (status == null) { chip = "Tanpa SEP"; latar = new Color(0xF4D6D6); teks = MERAH; }
        else if (status.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL) { chip = "Klaim final"; latar = new Color(0xDCEFDC); teks = HIJAU; }
        else if (status.dataKlaimTerkunci()) { chip = "iDRG final"; latar = TemaKhanza.BIRU_MUDA; teks = TemaKhanza.AKSEN; }
        else { chip = "Belum final"; latar = new Color(0xFBEFD5); teks = ORANYE; }
        lblChip.setText(chip);
        lblChip.setBackground(latar);
        lblChip.setForeground(teks);
    }

    private static void tanda(JLabel l, boolean ok, String ya, String tidak) {
        l.setText((ok ? "✓ " : "! ") + (ok ? ya : tidak));
        l.setForeground(ok ? HIJAU : ORANYE);
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String rupiah(double v) {
        return "Rp " + String.format("%,.0f", v).replace(',', '.');
    }

    private void hitungTotal() {
        double total = 0;
        for (widget.TextBox t : tTarif.values()) total += KlaimMuat.angka(KlaimRepo.bersihAngka(t.getText()));
        lblTotalTarif.setText(rupiah(total));
        rTarif.setText(rupiah(total));
    }

    private void analisaBilling() {
        if (noRawat.isEmpty() || sibuk) return;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        final Map<String, String> sekarang = new LinkedHashMap<String, String>();
        for (Map.Entry<String, widget.TextBox> e : tTarif.entrySet()) sekarang.put(e.getKey(), e.getValue().getText());
        executor.submit(() -> {
            final List<KlaimDialogBilling.Item> item = KlaimDialogBilling.bacaItem(koneksi, noRawat);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (item.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tidak ada item billing bernilai untuk kunjungan ini.\n"
                            + "Pastikan billing sudah dibuat di Kasir (Billing/Pembayaran).", "Analisa dari Billing", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                // modal: petugas memeriksa/mengganti komponen tiap item, baru "Terapkan ke Tarif"
                KlaimDialogBilling dlg = new KlaimDialogBilling(SwingUtilities.getWindowAncestor(this), namaPasien, item, sekarang);
                dlg.setVisible(true);
                Map<String, String> hasil = dlg.hasil();
                if (hasil == null) return; // dibatalkan
                for (Map.Entry<String, widget.TextBox> e : tTarif.entrySet()) {
                    String v = hasil.get(e.getKey());
                    e.getValue().setText(v == null ? "0" : v);
                }
                hitungTotal();
                // belajar: koreksi/persetujuan koder diingat untuk kunjungan berikutnya (hanya petugas koder)
                if (d != null && d.coderNik != null && !d.coderNik.isEmpty()) {
                    final String petugas = akses.getkode();
                    executor.submit(() -> KlaimBelajarBilling.simpan(koneksi, item, petugas));
                }
            });
        });
    }

    /** Kriteria 10: setelah iDRG final seluruh data klaim hanya-baca. */
    private void terapkanKunci() {
        boolean kunci = status != null && status.dataKlaimTerkunci();
        boolean bolehKirim = hasilMuat != null && hasilMuat.ditemukan && !d.coderNik.isEmpty();
        for (JComponent c : semuaIsian()) {
            if (c instanceof JTextField) ((JTextField) c).setEditable(!kunci);
            else c.setEnabled(!kunci);
        }
        for (Bagian b : bagian.values()) b.saklar.setEnabled(!kunci);
        btnSimpan.setEnabled(!kunci && bolehKirim);
        btnAnalisaBilling.setEnabled(!kunci && !noRawat.isEmpty());
        if (kunci) {
            lblKunci.setText("iDRG sudah final — data klaim hanya-baca. Gunakan Edit ulang iDRG (Langkah 2) bila perlu diubah.");
        } else if (hasilMuat != null && hasilMuat.ditemukan && d.coderNik.isEmpty()) {
            lblKunci.setText("Anda belum terdaftar sebagai coder klaim — data hanya dapat dilihat.");
        } else {
            lblKunci.setText(" ");
        }
        lblKunci.setVisible(!lblKunci.getText().trim().isEmpty());
    }

    private List<JComponent> semuaIsian() {
        List<JComponent> l = new ArrayList<JComponent>();
        JComponent[] a = {cmbJaminan, cmbCob, cmbJenisRawat, cmbKelas, cmbCaraMasuk, cmbStatusPulang, tMasuk, tPulang, tDokter,
            tSistole, tDiastole, tBeratLahir, tPoliEks, tIcuLos, chkVent, tVentMulai, tVentSelesai, tVentJam, cmbDializer, tKantong,
            tUsiaHamil, tGravida, tPartus, tAbortus, cmbOnset, cmbAlteplase, cmbBayi, cmbKartuT, tSitb, cmbNaik, tNaikLos,
            cmbPembayar, tPersenVip, tAdlSub, tAdlChronic};
        for (JComponent c : a) l.add(c);
        l.addAll(tTarif.values());
        for (int i = 0; i < 5; i++) { l.add(tApgar1[i]); l.add(tApgar5[i]); }
        return l;
    }

    /** Kriteria 12 & 20: INACBG hanya setelah iDRG final; final klaim hanya setelah INACBG final. */
    private boolean langkahTerbuka(int n) {
        if (n <= 2) return true;
        if (status == null) return false;
        if (n == 3) return status.langkahInacbgTerbuka();
        return status.tahap.ordinal() >= KlaimStatus.Tahap.S4_INACBG_FINAL.ordinal();
    }

    private void pilihLangkah(int no) {
        if (!langkahTerbuka(no)) no = status != null && status.langkahInacbgTerbuka() ? 3 : no <= 2 ? no : 2;
        langkahAktif = no;
        kartuLangkah.show(panelLangkah, String.valueOf(no));
        ((CardLayout) aksiLangkah.getLayout()).show(aksiLangkah, String.valueOf(no));
        int aktifStatus = status == null ? 1 : status.tahap.langkah;
        for (int i = 0; i < 4; i++) {
            JLabel l = lblLangkah[i];
            int n = i + 1;
            boolean terbuka = langkahTerbuka(n);
            boolean selesai = status != null && n < aktifStatus && status.tahap != KlaimStatus.Tahap.S0_BELUM_GROUPING_IDRG;
            String dasar = l.getText().replaceAll("^[✓🔒▶ ]+", "");
            l.setText((selesai ? "✓ " : !terbuka ? "🔒 " : "") + dasar);
            l.setToolTipText(terbuka ? null : n == 3 ? "Finalkan iDRG terlebih dahulu (kriteria 5 & 12)" : "Finalkan INACBG terlebih dahulu (kriteria 20)");
            if (n == no) {
                l.setBackground(TemaKhanza.AKSEN);
                l.setForeground(Color.WHITE);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
                l.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            } else {
                l.setBackground(selesai ? new Color(0xDCEFDC) : TemaKhanza.BIRU_MUDA);
                l.setForeground(selesai ? HIJAU : terbuka ? TemaKhanza.TEKS : ABU);
                l.setFont(l.getFont().deriveFont(Font.PLAIN));
                l.setBorder(BorderFactory.createLineBorder(selesai ? new Color(0xB5DFB5) : TemaKhanza.GARIS_BIRU, 1));
            }
        }
    }

    // =====================================================================
    // Isian → KlaimData & simpan
    // =====================================================================

    private boolean aktif(String kunci) {
        Bagian b = bagian.get(kunci);
        return b != null && b.aktif();
    }

    private static int bulat(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    /** Isian → KlaimData, dengan saklar bagian diterapkan. */
    private void kumpulkan() {
        d.payorId = KlaimKode.kode(cmbJaminan.getSelectedItem());
        d.payorCd = KlaimKode.payorCd(d.payorId);
        d.cobCd = KlaimKode.kode(cmbCob.getSelectedItem());
        d.jenisRawat = KlaimKode.kode(cmbJenisRawat.getSelectedItem());
        d.kelasRawat = KlaimKode.kode(cmbKelas.getSelectedItem());
        d.caraMasuk = KlaimKode.kode(cmbCaraMasuk.getSelectedItem());
        d.statusPulang = KlaimKode.kode(cmbStatusPulang.getSelectedItem());
        d.tglMasuk = tMasuk.getText().trim();
        d.tglPulang = tPulang.getText().trim();
        d.namaDokter = tDokter.getText().trim();
        d.sistole = tSistole.getText().trim();
        d.diastole = tDiastole.getText().trim();
        d.beratLahir = tBeratLahir.getText().trim();
        for (Map.Entry<String, widget.TextBox> e : tTarif.entrySet()) d.tarif.put(e.getKey(), KlaimRepo.bersihAngka(e.getValue().getText()));

        d.tarifPoliEks = aktif("eksekutif") ? tPoliEks.getText().trim() : "";
        d.icu = aktif("icu");
        d.icuLos = tIcuLos.getText().trim();
        d.ventilator = chkVent.isSelected();
        d.ventilatorMulai = tVentMulai.getText().trim();
        d.ventilatorSelesai = tVentSelesai.getText().trim();
        d.ventilatorHour = tVentJam.getText().trim();
        d.hemodialisa = aktif("hd");
        d.dializerSingleUse = KlaimKode.kode(cmbDializer.getSelectedItem());
        d.kantongDarah = aktif("darah") ? tKantong.getText().trim() : "";
        d.apgar = aktif("apgar");
        for (int i = 0; i < 5; i++) {
            d.apgarMenit1[i] = bulat(tApgar1[i].getText());
            d.apgarMenit5[i] = bulat(tApgar5[i].getText());
        }
        d.persalinan = aktif("persalinan");
        d.usiaKehamilan = tUsiaHamil.getText().trim();
        d.gravida = tGravida.getText().trim();
        d.partus = tPartus.getText().trim();
        d.abortus = tAbortus.getText().trim();
        d.onsetKontraksi = KlaimKode.kode(cmbOnset.getSelectedItem());
        d.alteplaseInd = aktif("alteplase") ? KlaimKode.kode(cmbAlteplase.getSelectedItem()) : "";
        d.bayiLahirStatusCd = KlaimKode.kode(cmbBayi.getSelectedItem());
        d.nomorKartuT = KlaimKode.kode(cmbKartuT.getSelectedItem());
        d.noSitb = tSitb.getText().trim();
        d.naikKelas = aktif("naik_kelas");
        d.naikKelasKelas = KlaimKode.kode(cmbNaik.getSelectedItem());
        d.naikKelasLos = tNaikLos.getText().trim();
        d.naikKelasPembayar = KlaimKode.kode(cmbPembayar.getSelectedItem());
        d.persenVip = tPersenVip.getText().trim();
        boolean adl = aktif("adl");
        d.adlSubAcute = adl ? tAdlSub.getText().trim() : "";
        d.adlChronic = adl ? tAdlChronic.getText().trim() : "";
    }

    private void simpanDataKlaim() {
        if (!btnSimpan.isEnabled()) return;
        kumpulkan();
        List<String> galat = KlaimJson.validasi(d, setting);
        if (d.persalinan && d.onsetKontraksi.isEmpty()) galat.add("Onset kontraksi persalinan belum dipilih.");
        if (!galat.isEmpty()) {
            StringBuilder sb = new StringBuilder("Data klaim belum dapat dikirim:\n\n");
            for (String s : galat) sb.append("• ").append(s).append('\n');
            JOptionPane.showMessageDialog(this, sb.toString(), "Periksa data klaim", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final KlaimData kirim = d;
        btnSimpan.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        executor.submit(() -> {
            String pesan;
            boolean ok = false;
            try {
                KlaimLayanan.Hasil h = null;
                if (!repo.adaKlaimBaru(kirim.noSep)) {
                    h = layanan.newClaim(kirim);
                }
                if (h != null && !h.ok) {
                    pesan = "Klaim baru gagal dibuat di E-Klaim:\n\n" + h.pesanTampil();
                } else {
                    h = layanan.setClaimData(kirim);
                    if (h.ok) {
                        ok = true;
                        boolean tarif = repo.simpanTarif(kirim);
                        boolean tambahan = repo.simpanTambahan(kirim, akses.getkode());
                        repo.log(kirim.noSep, akses.getkode(), "simpan_data_klaim", "bagian=" + kirim.bagian);
                        pesan = "Data klaim tersimpan di E-Klaim." + (tarif ? "" : "\nCatatan: tarif lokal gagal disimpan.")
                                + (tambahan || !repo.adaTabel("idrg_klaim_tambahan") ? "" : "\nCatatan: saklar manual gagal disimpan.");
                    } else {
                        pesan = "E-Klaim menolak data klaim:\n\n" + h.pesanTampil();
                    }
                }
            } catch (Exception e) {
                System.out.println("Notif KlaimIDRG simpan : " + e);
                pesan = "Gagal mengirim data klaim: " + e.getMessage();
            }
            final String p = pesan;
            final boolean berhasil = ok;
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                taRespons.setText("REQUEST:\n" + layanan.permintaanTerakhir() + "\n\nRESPONSE:\n" + layanan.responsTerakhir());
                JOptionPane.showMessageDialog(this, p, "Simpan data klaim", berhasil ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
                muat(true);
            });
        });
    }

    // =====================================================================
    // Aksi Langkah 2–4 (Tahap C)
    // =====================================================================

    private interface Kerja {
        KlaimAlur.Hasil jalan() throws Exception;
    }

    private interface Sesudah {
        void lalu(KlaimAlur.Hasil r);
    }

    /**
     * Jalankan aksi E-Klaim di latar: konfirmasi (opsional) → kerja → baca ulang keadaan lokal → tampilkan pesan.
     * Kerja yang mengembalikan null = tidak ada yang dikirim.
     */
    private void aksi(String judul, String konfirmasi, boolean isiKoding, Kerja kerja, Sesudah sesudah) {
        if (sibuk) {
            // klik ganda / tombol lain saat permintaan sebelumnya belum selesai: jangan antre kirim ulang
            JOptionPane.showMessageDialog(this, "Permintaan sebelumnya ke E-Klaim masih diproses. Tunggu sampai selesai.", judul, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (konfirmasi != null && JOptionPane.showConfirmDialog(this, konfirmasi, judul, JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        sibuk = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        final KlaimData data = d;
        executor.submit(() -> {
            KlaimAlur.Hasil r = null;
            String galat = null;
            try {
                r = kerja.jalan();
            } catch (Exception e) {
                System.out.println("Notif KlaimIDRG " + judul + " : " + e);
                galat = (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage())
                        + "\n\nStatus klaim dibaca ulang dari database. Bila ragu apakah permintaan sudah diproses E-Klaim, tekan \"Sinkron E-Klaim\".";
            }
            Keadaan k = null;
            try {
                k = bacaKeadaan(data, false);
            } catch (Exception e) {
                System.out.println("Notif KlaimIDRG baca keadaan : " + e);
            }
            final Keadaan kk = k;
            try {
                if (r != null) repo.log(data.noSep, akses.getkode(), judul, r.ok() ? "OK" : "GAGAL " + (r.terakhir == null ? "" : r.terakhir.kode));
            } catch (Exception e) {
                System.out.println("Notif KlaimIDRG log : " + e);
            }
            final KlaimAlur.Hasil hasil = r;
            final String g = galat;
            SwingUtilities.invokeLater(() -> {
                sibuk = false;
                setCursor(Cursor.getDefaultCursor());
                if (layanan != null) taRespons.setText("REQUEST:\n" + layanan.permintaanTerakhir() + "\n\nRESPONSE:\n" + layanan.responsTerakhir());
                boolean perbaruiKoding = isiKoding || (hasil != null && hasil.dx != null);
                if (!isiKoding && kk != null) {
                    // pertahankan isian koding yang sedang dikerjakan, hanya status & ringkasan yang dibaca ulang
                    kk.dxIdrg = pDxIdrg.getKoding();
                    kk.pxIdrg = pPxIdrg.getKoding();
                    // hasil import (Proses cepat) sudah tersimpan lokal: pakai yang dibaca ulang
                    if (hasil == null || hasil.dx == null) {
                        kk.dxIna = pDxIna.getKoding();
                        kk.pxIna = pPxIna.getKoding();
                    }
                }
                terapkanKeadaan(kk, perbaruiKoding);
                if (g != null) {
                    JOptionPane.showMessageDialog(this, "Gagal: " + g, judul, JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (hasil == null) return;
                if (!hasil.ok()) {
                    JOptionPane.showMessageDialog(this, hasil.pesan(), judul, JOptionPane.WARNING_MESSAGE);
                } else if (!hasil.catatan.isEmpty()) {
                    JOptionPane.showMessageDialog(this, String.join("\n", hasil.catatan), judul, JOptionPane.INFORMATION_MESSAGE);
                }
                if (hasil.ok() && sesudah != null) sesudah.lalu(hasil);
            });
        });
    }

    /** Pemeriksaan Langkah 1 sebelum data klaim dikirim; kosong = lolos. */
    private List<String> periksaData() {
        kumpulkan();
        List<String> galat = KlaimJson.validasi(d, setting);
        if (d.persalinan && d.onsetKontraksi.isEmpty()) galat.add("Onset kontraksi persalinan belum dipilih (Langkah 1).");
        return galat;
    }

    private boolean tolakBila(List<String> galat, String judul) {
        if (galat.isEmpty()) return false;
        StringBuilder sb = new StringBuilder();
        for (String s : galat) sb.append("• ").append(s).append('\n');
        JOptionPane.showMessageDialog(this, sb.toString(), judul, JOptionPane.WARNING_MESSAGE);
        return true;
    }

    private void groupingIdrg() {
        if (tolakBila(periksaData(), "Data klaim (Langkah 1) belum lengkap")) return;
        KlaimKoding dx = pDxIdrg.getKoding(), px = pPxIdrg.getKoding();
        if (tolakBila(dx.periksa(), "Coding iDRG")) return;
        final KlaimData data = d;
        aksi("Grouping iDRG", null, false, () -> {
            KlaimAlur.Hasil r = alur.groupingIdrg(data, dx, px);
            if (r.ok()) repo.simpanTambahan(data, akses.getkode());
            return r;
        }, r -> {
            if (r.topupOpsi != null && r.topupOpsi.length() > 0) {
                String pilih = pilihTopup(r);
                final String kode = pilih == null ? "" : pilih;
                final String sep = d.noSep;
                aksi("Top-up iDRG", null, false, () -> kode.isEmpty() ? (repo.adaTopup(sep) ? alur.topupIdrg(sep, "#") : null) : alur.topupIdrg(sep, kode), null);
            } else if (!r.idrgValid) {
                JOptionPane.showMessageDialog(this, "Hasil grouping iDRG tidak valid:\n" + r.drgDesc + "\n\nPerbaiki coding lalu grouping ulang. Tombol Final iDRG hanya muncul bila hasil valid.",
                        "Grouping iDRG", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    /**
     * Ambil kode SJP: tambahkan sekaligus kode yang terdokumentasi — SJP (Surat Jaminan Pelayanan, kode IDRG dari
     * dokter) lebih dahulu, lalu diagnosa/prosedur dokter SIMRS dan resume — yang berlaku di iDRG. Diagnosa utama SJP
     * (atau utama dokter) menjadi utama bila daftar masih kosong. Kode tak berlaku tidak ditambahkan — penggantinya ada di
     * Saran. Daftar yang sudah ada tidak diganti (hanya ditambah).
     */
    private void ambilKodeDokter() {
        if (sibuk || pDxIdrg.getKoding() == null) return;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        final KlaimSaran saran = new KlaimSaran(koneksi, repo);
        final KlaimData data = d;
        executor.submit(() -> {
            List<KlaimKoding.Kode> sdx = new ArrayList<KlaimKoding.Kode>(), spx = new ArrayList<KlaimKoding.Kode>();
            try {
                sdx = saran.saran(noRawat, noRM, true, true, data);
                spx = saran.saran(noRawat, noRM, false, true, data);
            } catch (Exception e) {
                System.out.println("Notif KlaimIDRG ambil kode dokter : " + e);
            }
            final List<KlaimKoding.Kode> fdx = sdx, fpx = spx;
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                List<String> tidakBerlaku = new ArrayList<String>();
                int ndx = tambahTerdokumentasi(pDxIdrg, fdx, tidakBerlaku);
                int npx = tambahTerdokumentasi(pPxIdrg, fpx, tidakBerlaku);
                StringBuilder sb = new StringBuilder();
                if (ndx + npx == 0) sb.append("Tidak ada kode baru dari SJP / dokumentasi dokter untuk ditambahkan.");
                else sb.append("Ditambahkan dari SJP & dokumentasi dokter: ").append(ndx).append(" diagnosa, ").append(npx).append(" prosedur — periksa urutan & diagnosa utama.");
                if (!tidakBerlaku.isEmpty()) sb.append("  Tidak berlaku di iDRG: ").append(String.join(", ", tidakBerlaku)).append(" — pilih penggantinya dari Saran.");
                lblInfo2.setText(sb.toString());
                lblInfo2.setVisible(true);
                segarkanSitb2();
            });
        });
    }

    /** Sumber saran yang terdokumentasi dokter (bukan aturan/riwayat). */
    private static boolean terdokumentasi(String ket) {
        return ket.startsWith("SJP") || ket.startsWith("Dx utama dokter") || ket.startsWith("Dx dokter") || ket.startsWith("Px dokter")
                || ket.startsWith("Resume") || ket.startsWith("Kontrol");
    }

    private static boolean calonUtama(String ket) {
        // kunjungan kontrol (Z09.x) paling depan: pola koding RS menjadikannya diagnosa utama
        return ket.startsWith("Kontrol") || ket.startsWith("SJP (utama)") || ket.startsWith("Dx utama dokter") || ket.contains("(utama)");
    }

    private int tambahTerdokumentasi(KlaimPanelKoding panel, List<KlaimKoding.Kode> saran, List<String> tidakBerlaku) {
        KlaimKoding k = panel.getKoding();
        List<KlaimKoding.Kode> calon = new ArrayList<KlaimKoding.Kode>();
        for (KlaimKoding.Kode s : saran) {
            String ket = s.keterangan == null ? "" : s.keterangan;
            if (ket.startsWith("Ganti ")) {
                // "Ganti K01.1 (tak berlaku) · SJP" — catat kode aslinya sekali bila asalnya dokumentasi dokter
                int sp = ket.indexOf(' ', 6), titik = ket.indexOf(" · ");
                String asli = ket.substring(6, sp > 0 ? sp : ket.length());
                if (titik > 0 && terdokumentasi(ket.substring(titik + 3)) && !tidakBerlaku.contains(asli)) tidakBerlaku.add(asli);
                continue;
            }
            if (terdokumentasi(ket)) calon.add(s);
        }
        // utama SJP / utama dokter / utama resume didahulukan (urutan stabil: SJP lebih dulu) agar menjadi diagnosa
        // utama bila daftar masih kosong
        calon.sort((a, b) -> Boolean.compare(!calonUtama(a.keterangan), !calonUtama(b.keterangan)));
        int n = 0;
        for (KlaimKoding.Kode s : calon) {
            KlaimKoding.Kode baru = new KlaimKoding.Kode(s.kode, s.nama);
            baru.accpdx = s.accpdx;
            baru.asterisk = s.asterisk;
            baru.valid = s.valid;
            baru.jumlah = Math.max(1, s.jumlah);
            if (k.tambah(baru) == null) n++;
        }
        // kunjungan kontrol: Z09.x dijadikan diagnosa utama (diagnosa dokter tetap sebagai sekunder)
        boolean ubahUtama = false;
        KlaimKoding.Kode u = k.utama();
        for (KlaimKoding.Kode s : calon) {
            if (!k.diagnosa || !s.keterangan.startsWith("Kontrol") || (u != null && u.kode.toUpperCase().startsWith("Z09"))) continue;
            for (int i = 0; i < k.daftar.size(); i++) {
                if (k.daftar.get(i).kode.equalsIgnoreCase(s.kode) && k.jadikanUtama(i) == null) {
                    k.daftar.add(0, k.daftar.remove(i)); // ke baris paling atas, urutan lain tetap
                    ubahUtama = true;
                    break;
                }
            }
            break;
        }
        if (n > 0 || ubahUtama) panel.setKoding(k);
        return n;
    }

    /**
     * Proses cepat: satu konfirmasi lalu {@link KlaimAlur#prosesCepat}. Sebelum mulai, peringatan penting dari
     * Rangkuman & Analisa (kode/dokumen tertinggal) ditampilkan agar koder bisa membatalkan.
     */
    private void prosesCepat() {
        if (sibuk) return;
        boolean idrgTerbuka = status != null && !status.dataKlaimTerkunci();
        final KlaimKoding dx = pDxIdrg.getKoding(), px = pPxIdrg.getKoding();
        if (idrgTerbuka) {
            if (tolakBila(periksaData(), "Data klaim (Langkah 1) belum lengkap")) return;
            if (tolakBila(dx.periksa(), "Coding iDRG")) return;
        }
        List<String> penting = new ArrayList<String>();
        try {
            for (KlaimRangkuman.Peringatan p : new KlaimRangkuman(koneksi, repo).susun(noRawat, d, dx, px).peringatan) {
                if (p.penting && !"Mutu".equals(p.kategori)) penting.add("• " + p.teks);
            }
        } catch (Exception e) {
            System.out.println("Notif KlaimIDRG analisa proses cepat : " + e);
        }
        StringBuilder tanya = new StringBuilder("Proses cepat untuk " + namaPasien + ":\n");
        if (idrgTerbuka) tanya.append("  1. Simpan data & Grouping iDRG\n  2. Final iDRG (data & coding iDRG menjadi hanya-baca)\n");
        tanya.append("  ").append(idrgTerbuka ? "3" : "1").append(". Import ke INACBG & Grouping INACBG\n\nBerhenti sebelum Final INACBG, atau bila ada pilihan top-up / hasil tidak valid / galat.");
        if (!penting.isEmpty()) tanya.append("\n\nPERHATIAN — hasil analisa:\n").append(String.join("\n", penting));
        tanya.append("\n\nLanjutkan?");
        if (JOptionPane.showConfirmDialog(this, tanya.toString(), "Proses cepat", JOptionPane.YES_NO_OPTION,
                penting.isEmpty() ? JOptionPane.QUESTION_MESSAGE : JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        if (idrgTerbuka) kumpulkan();
        final KlaimData data = d;
        aksi("Proses cepat", null, false, () -> {
            KlaimAlur.Hasil r = alur.prosesCepat(data, dx, px, data.coderNik);
            if (r.langkahSelesai.size() > 0) repo.simpanTambahan(data, akses.getkode());
            return r;
        }, this::sesudahProsesCepat);
    }

    private void sesudahProsesCepat(KlaimAlur.Hasil r) {
        String selesai = r.langkahSelesai.isEmpty() ? "" : "Selesai:\n• " + String.join("\n• ", r.langkahSelesai) + "\n\n";
        switch (r.berhenti) {
            case KlaimAlur.BERHENTI_TOPUP:
                pilihLangkah(2);
                // pilih top-up lalu langsung lanjut (Final iDRG → Import → Grouping INACBG) tanpa grouping ulang
                String kode = pilihTopup(r);
                if (kode == null) {
                    JOptionPane.showMessageDialog(this, selesai + "Proses cepat dihentikan di pilihan top-up.\nPilih top-up lewat Grouping iDRG, atau tekan Proses cepat lagi.",
                            "Proses cepat", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                final String sep = d.noSep;
                final KlaimData data = d;
                final KlaimKoding dx = pDxIdrg.getKoding(), px = pPxIdrg.getKoding();
                aksi("Proses cepat", null, false, () -> {
                    KlaimAlur.Hasil t = kode.isEmpty() ? (repo.adaTopup(sep) ? alur.topupIdrg(sep, "#") : null) : alur.topupIdrg(sep, kode);
                    if (t != null && !t.ok()) return t;
                    KlaimAlur.Hasil lanjut = alur.prosesCepat(data, dx, px, data.coderNik, true);
                    lanjut.langkahSelesai.add(0, kode.isEmpty() ? "Top-up: tidak dipakai" : "Top-up: " + kode.replace("#", ", "));
                    return lanjut;
                }, this::sesudahProsesCepat);
                return;
            case KlaimAlur.BERHENTI_IDRG_TIDAK_VALID:
                pilihLangkah(2);
                JOptionPane.showMessageDialog(this, selesai + "Berhenti: hasil grouping iDRG tidak valid (" + r.drgDesc + ").\nPerbaiki coding iDRG lalu ulangi.",
                        "Proses cepat", JOptionPane.WARNING_MESSAGE);
                return;
            case KlaimAlur.BERHENTI_SITB:
                pilihLangkah(2);
                JOptionPane.showMessageDialog(this, selesai + "Berhenti: ada diagnosa TB tetapi nomor SITB belum divalidasi.\nValidasi SITB lalu tekan Proses cepat lagi.",
                        "Proses cepat", JOptionPane.WARNING_MESSAGE);
                return;
            case KlaimAlur.BERHENTI_IMPORT_KOSONG:
                pilihLangkah(3);
                JOptionPane.showMessageDialog(this, selesai + "Berhenti: import iDRG → INACBG tidak menghasilkan diagnosa. Isi coding INACBG manual lalu Grouping INACBG.",
                        "Proses cepat", JOptionPane.WARNING_MESSAGE);
                return;
            default:
                pilihLangkah(3);
                tampilkanHasilInacbg(r);
                String akhir = KlaimAlur.BERHENTI_INACBG_TIDAK_VALID.equals(r.berhenti)
                        ? "Berhenti: hasil grouping INACBG tidak valid (" + r.cbg + "). Perbaiki coding INACBG lalu grouping ulang."
                        : "Tarif INACBG " + rupiah(r.tarif) + ". Periksa hasil & special CMG, lalu tekan Final INACBG.";
                JOptionPane.showMessageDialog(this, selesai + akhir, "Proses cepat",
                        KlaimAlur.BERHENTI_INACBG_TIDAK_VALID.equals(r.berhenti) ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Dialog pilih top-up iDRG (port pilihTopupIDRG lama); "" = tidak pakai, null = dibatalkan. */
    private String pilihTopup(KlaimAlur.Hasil r) {
        Map<String, List<org.json.JSONObject>> perTipe = new LinkedHashMap<String, List<org.json.JSONObject>>();
        for (int i = 0; i < r.topupOpsi.length(); i++) {
            org.json.JSONObject o = r.topupOpsi.optJSONObject(i);
            if (o == null) continue;
            String tipe = o.optString("type", "-");
            if (!perTipe.containsKey(tipe)) perTipe.put(tipe, new ArrayList<org.json.JSONObject>());
            perTipe.get(tipe).add(o);
        }
        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        panel.add(new JLabel("<html>Kasus eligible top-up iDRG.<br>DRG: " + esc(r.drgDesc) + " (CW " + esc(r.costWeight) + ")<br>"
                + "Pilih maksimal satu top-up untuk setiap tipe.</html>"));
        List<widget.ComboBox> cb = new ArrayList<widget.ComboBox>();
        List<List<String>> kode = new ArrayList<List<String>>();
        for (Map.Entry<String, List<org.json.JSONObject>> e : perTipe.entrySet()) {
            widget.ComboBox c = new widget.ComboBox();
            List<String> k = new ArrayList<String>();
            c.addItem("(Tidak pakai)");
            k.add("");
            for (org.json.JSONObject o : e.getValue()) {
                String l = o.optString("description", "?") + " (" + o.optString("code", "?") + ") qty " + o.optString("qty", "1")
                        + ", CW " + o.optString("cost_weight", "?") + (o.has("tariff") ? ", " + rupiah(o.optDouble("tariff", 0)) : "");
                c.addItem(l);
                k.add(o.optString("code", ""));
            }
            panel.add(new JLabel("Top-up " + e.getKey() + " :"));
            panel.add(c);
            cb.add(c);
            kode.add(k);
        }
        if (JOptionPane.showConfirmDialog(this, panel, "Top-up iDRG", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cb.size(); i++) {
            String k = kode.get(i).get(cb.get(i).getSelectedIndex());
            if (k.isEmpty()) continue;
            if (sb.length() > 0) sb.append('#');
            sb.append(k);
        }
        return sb.toString();
    }

    private void finalIdrg() {
        KlaimKoding dx = pDxIdrg.getKoding(), px = pPxIdrg.getKoding();
        final KlaimData data = d;
        String sitb = keadaan != null && !keadaan.sitbOk && dx.adaTB()
                ? "\n\nPerhatian: ada diagnosa TB tetapi SITB belum divalidasi." : "";
        aksi("Final iDRG", "Finalkan iDRG pasien " + namaPasien + "?\nSetelah final, data klaim dan coding iDRG hanya-baca." + sitb, true,
                () -> alur.finalIdrg(data, dx, px, data.coderNik), r -> pilihLangkah(3));
    }

    private void editUlangIdrg() {
        final String sep = d.noSep;
        aksi("Edit ulang iDRG", "Buka kembali iDRG pasien " + namaPasien + "?\nHasil grouping & final INACBG lokal ikut dihapus.", true,
                () -> alur.editUlangIdrg(sep), r -> pilihLangkah(2));
    }

    private void validasiSitb() {
        final String no = tSitb2.getText().trim();
        final KlaimData data = d;
        aksi("Validasi SITB", "Validasi nomor SITB " + no + "?", false, () -> {
            KlaimAlur.Hasil r = alur.validasiSitb(data, no);
            if (r.ok()) data.noSitb = no;
            return r;
        }, r -> JOptionPane.showMessageDialog(this, "Nomor SITB VALID.", "Validasi SITB", JOptionPane.INFORMATION_MESSAGE));
    }

    private void batalSitb() {
        final KlaimData data = d;
        aksi("Batal SITB", "Batalkan validasi SITB pasien " + namaPasien + "?", false, () -> alur.batalSitb(data), null);
    }

    private void importIdrg() {
        if (!pDxIna.getKoding().daftar.isEmpty() && JOptionPane.showConfirmDialog(this,
                "Coding INACBG sekarang akan diganti dengan hasil import dari iDRG. Lanjutkan?", "Import dari iDRG",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        final String sep = d.noSep;
        aksi("Import dari iDRG", null, true, () -> alur.importIdrg(sep), null);
    }

    private void groupingInacbg() {
        KlaimKoding dx = pDxIna.getKoding(), px = pPxIna.getKoding();
        if (tolakBila(dx.periksa(), "Coding INACBG")) return;
        final String sep = d.noSep;
        aksi("Grouping INACBG", null, false, () -> alur.groupingInacbg(sep, dx, px), r -> {
            tampilkanHasilInacbg(r);
            if (!r.inacbgValid) {
                JOptionPane.showMessageDialog(this, "Hasil grouping INACBG tidak valid: " + r.cbg + " " + r.cbgDesc
                        + "\nPerbaiki coding INACBG lalu grouping ulang.", "Grouping INACBG", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    /** Selisih naik kelas, ringkasan, dan pilihan special CMG dari hasil grouping INACBG (tombol maupun Proses cepat). */
    private void tampilkanHasilInacbg(KlaimAlur.Hasil r) {
            selisih = r.tambahanBayar;
            lblSelisih.setText(rupiah(selisih));
            if (keadaan != null) tampilkanRingkasan(keadaan.grp, keadaan.klaimAda, keadaan.enc, keadaan.migrasi);
            for (int i = 0; i < 4; i++) cmbCmg[i].setModel(new DefaultComboBoxModel(new String[]{"none : None"}));
            List<String> tipe = new ArrayList<String>();
            for (int i = 0; r.specialCmgOpsi != null && i < r.specialCmgOpsi.length(); i++) {
                org.json.JSONObject o = r.specialCmgOpsi.optJSONObject(i);
                if (o == null) continue;
                String t = o.optString("type", "");
                for (int j = 0; j < 4; j++) {
                    if (t.equalsIgnoreCase(TIPE_CMG[j])) {
                        cmbCmg[j].addItem(o.optString("code", "") + " : " + o.optString("description", ""));
                        if (!tipe.contains(t)) tipe.add(t);
                    }
                }
            }
            aturTombol();
            if (!tipe.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pasien ini memiliki pilihan " + String.join(", ", tipe)
                        + ".\nPilih di bawah lalu tekan Terapkan special CMG.", "Special CMG", JOptionPane.INFORMATION_MESSAGE);
            }
    }

    private void terapkanCmg() {
        StringBuilder kode = new StringBuilder();
        final Map<String, String> desk = new LinkedHashMap<String, String>();
        for (widget.ComboBox c : cmbCmg) {
            String v = c.getSelectedItem() == null ? "" : c.getSelectedItem().toString();
            String k = KlaimJson.specialCmg(v);
            if (k.isEmpty()) continue;
            desk.put(k, v);
            if (kode.length() > 0) kode.append('#');
            kode.append(k);
        }
        final String sep = d.noSep, kd = kode.toString();
        aksi("Special CMG", null, false, () -> alur.specialCmg(sep, kd, desk),
                r -> JOptionPane.showMessageDialog(this, "Special CMG diterapkan. Tarif INACBG: " + rupiah(r.tarif), "Special CMG", JOptionPane.INFORMATION_MESSAGE));
    }

    private void finalInacbg() {
        KlaimKoding dx = pDxIna.getKoding(), px = pPxIna.getKoding(), pxIdrg = pPxIdrg.getKoding();
        final KlaimData data = d;
        final String pembayar = cmbSelisih.getSelectedItem() == null ? "" : cmbSelisih.getSelectedItem().toString();
        final String biaya = String.format("%.0f", selisih);
        String sinkron = setting.aktif(KlaimSetting.SINKRON_DIAGNOSA)
                ? "\nDiagnosa & prosedur SIMRS kunjungan ini akan diganti dengan coding INACBG (sama dengan form lama)." : "";
        aksi("Final INACBG", "Finalkan INACBG pasien " + namaPasien + "?" + sinkron, true,
                () -> alur.finalInacbg(data, dx, px, pxIdrg, pembayar, biaya, data.coderNik), r -> pilihLangkah(4));
    }

    private void editUlangInacbg() {
        final String sep = d.noSep;
        aksi("Edit ulang INACBG", "Buka kembali INACBG pasien " + namaPasien + "?", true, () -> alur.editUlangInacbg(sep), r -> pilihLangkah(3));
    }

    private void finalKlaim() {
        final KlaimData data = d;
        // sementara (11 Des 2026): peringatan encounter belum ada tidak ditampilkan di konfirmasi; status tetap di panel
        aksi("Final klaim", "Finalkan klaim pasien " + namaPasien + "?", false, () -> alur.finalKlaim(data, data.coderNik), null);
    }

    private void editUlangKlaim() {
        final String sep = d.noSep;
        aksi("Edit ulang klaim", "Buka kembali klaim final pasien " + namaPasien + "?", false, () -> alur.editUlangKlaim(sep), null);
    }

    private void kirimOnline() {
        final String sep = d.noSep;
        aksi("Kirim online", "Kirim klaim pasien " + namaPasien + " ke data center Kemkes sekarang?", false,
                () -> alur.kirimOnline(sep, akses.getkode()),
                r -> JOptionPane.showMessageDialog(this, "Klaim terkirim. " + r.pesan(), "Kirim online", JOptionPane.INFORMATION_MESSAGE));
    }

    private void cekStatusBpjs() {
        final String sep = d.noSep;
        aksi("Cek status BPJS", null, false, () -> alur.cekStatusBpjs(sep, akses.getkode()), r -> {
            JOptionPane.showMessageDialog(this, "Status klaim di BPJS Kesehatan:\n" + nol(r.statusBpjs),
                    "Status BPJS", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void hapusKlaim() {
        final String sep = d.noSep, coder = d.coderNik;
        aksi("Hapus klaim", "Hapus klaim pasien " + namaPasien + " (SEP " + sep + ") di E-Klaim?\n"
                + "Data coding dan grouping lokal untuk SEP ini juga akan dibersihkan.", true,
                () -> alur.hapusKlaim(sep, coder, akses.getkode()), r -> {
                    pilihLangkah(1);
                    JOptionPane.showMessageDialog(this, r.terakhir.pesan, "Hapus klaim", JOptionPane.INFORMATION_MESSAGE);
                });
    }

    private void tampilkanLogGrouper() {
        StringBuilder sb = new StringBuilder();
        if (keadaan == null || (keadaan.debugIdrg.isEmpty() && keadaan.debugInacbg.isEmpty())) {
            sb.append("Belum ada arsip log grouper untuk SEP ").append(d.noSep).append(".\n")
              .append("(Log tersimpan di idrg_klaim_arsip saat grouping dijalankan dan tabel migrasi terpasang.)");
        } else {
            if (!keadaan.debugIdrg.isEmpty()) {
                sb.append("=== LOG / RESPONS GROUPER iDRG ===\n").append(keadaan.debugIdrg).append("\n\n");
            }
            if (!keadaan.debugInacbg.isEmpty()) {
                sb.append("=== LOG / RESPONS GROUPER INACBG ===\n").append(keadaan.debugInacbg).append("\n");
            }
        }
        widget.TextArea ta = new widget.TextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 11));
        widget.ScrollPane sp = new widget.ScrollPane();
        sp.setViewportView(ta);
        sp.setPreferredSize(new Dimension(760, 440));
        JOptionPane.showMessageDialog(this, sp, "Log Grouper iDRG / INACBG — " + d.noSep, JOptionPane.PLAIN_MESSAGE);
    }

    private void cetakKlaim() {
        final String sep = d.noSep;
        aksi("Cetak klaim", null, false, () -> alur.cetak(sep), r -> {
            if (r.pdf == null || r.pdf.length == 0) {
                JOptionPane.showMessageDialog(this, "E-Klaim tidak mengirim berkas cetak.", "Cetak klaim", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                java.io.File f = java.io.File.createTempFile("klaim_" + sep.replaceAll("[^A-Za-z0-9]", "") + "_", ".pdf");
                f.deleteOnExit();
                java.nio.file.Files.write(f.toPath(), r.pdf);
                java.awt.Desktop.getDesktop().open(f);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Berkas klaim tidak dapat dibuka: " + e.getMessage(), "Cetak klaim", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void sinkronStatus() {
        final String sep = d.noSep;
        aksi("Sinkron E-Klaim", null, true, () -> alur.sinkronStatus(sep), r -> JOptionPane.showMessageDialog(this,
                "Status klaim : " + nol(r.statusKlaim) + "\nStatus iDRG : " + nol(r.statusIdrg) + "\nStatus INACBG : " + nol(r.statusInacbg)
                + "\nDC Kemkes : " + nol(r.dcKemkes) + "\nStatus BPJS : " + nol(r.statusBpjs),
                "Status di E-Klaim", JOptionPane.INFORMATION_MESSAGE));
    }

    private static String nol(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private static String formatJson(org.json.JSONObject o) {
        if (o == null) return "";
        try {
            return o.toString(2);
        } catch (org.json.JSONException e) {
            return o.toString();
        }
    }

    private void kirimEncounter() {
        final String sep = d.noSep, rawat = noRawat;
        aksi("Encounter SatuSehat", null, false, () -> {
            KlaimAlur.Hasil r = new KlaimAlur.Hasil();
            r.terakhir = new KlaimLayanan.Hasil("satusehat_encounter_set", true, "200", "", null);
            String ket = alur.encounter(rawat, sep);
            r.catatan.add(ket.isEmpty() ? "Encounter SatuSehat terkirim dan valid." : ket);
            return r;
        }, null);
    }

    private void bukaFormLama() {
        if (noRawat.isEmpty()) return;
        bridging.INACBGDataIDRG lama = new bridging.INACBGDataIDRG(null, false);
        lama.setSize(getWidth(), getHeight());
        lama.setLocationRelativeTo(this);
        lama.setDiagnosa(noRawat, noRM, namaPasien);
        lama.setVisible(true);
    }

    /** Buka (atau tampilkan ke depan) Riwayat Perawatan pasien ini — pola sama dengan DlgKasirRalan. */
    /** Generate Berkas Klaim untuk kunjungan ini (form rekammedis.GenerateBerkasKlaim, sama dengan menu Kasir/Kamar Inap). */
    private void bukaBerkasKlaim() {
        if (noRawat.isEmpty()) return;
        if (dlgBerkas != null && dlgBerkas.isDisplayable() && dlgBerkas.isVisible()) {
            dlgBerkas.toFront();
            return;
        }
        dlgBerkas = KlaimPembuka.bukaBerkasKlaim(this, internalFrame, noRawat);
    }

    private void bukaRiwayat() {
        if (noRM.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data pasien belum dimuat.", "Riwayat Perawatan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (riwayat != null && riwayat.isDisplayable() && riwayat.isVisible()) {
            riwayat.toFront();
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            if (riwayat == null || !riwayat.isDisplayable()) {
                riwayat = new rekammedis.RMRiwayatPerawatan(null, false);
                riwayat.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
                riwayat.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        riwayat = null;
                    }
                });
                riwayat.setSize(Math.max(800, getWidth() - 20), Math.max(500, getHeight() - 20));
                riwayat.setLocationRelativeTo(this);
            }
            riwayat.setNoRm(noRM, namaPasien);
            riwayat.setVisible(true);
        } catch (Exception e) {
            System.out.println("Notif KlaimIDRG riwayat : " + e);
            JOptionPane.showMessageDialog(this, "Riwayat Perawatan gagal dibuka: " + e.getMessage(), "Riwayat Perawatan", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    /**
     * Jendela Rangkuman & Analisa di sisi kanan form; analisa memakai koding yang sedang diisi
     * (iDRG di Langkah 2, INACBG di Langkah 3). Tombol Segarkan membaca koding terkini.
     */
    private void bukaRangkuman(boolean idrg) {
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data pasien belum dimuat.", "Rangkuman & Analisa", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (dlgRangkuman == null || !dlgRangkuman.isDisplayable()) {
            dlgRangkuman = new KlaimDialogRangkuman(this);
            int lebar = Math.min(560, Math.max(420, getWidth() / 2));
            dlgRangkuman.setSize(lebar, getHeight());
            java.awt.Rectangle layar = getGraphicsConfiguration().getBounds();
            int x = Math.min(getX() + getWidth() - lebar, layar.x + layar.width - lebar);
            dlgRangkuman.setLocation(Math.max(layar.x, x), getY());
        }
        final KlaimRangkuman rangkuman = new KlaimRangkuman(koneksi, repo);
        final KlaimPanelKoding pDx = idrg ? pDxIdrg : pDxIna, pPx = idrg ? pPxIdrg : pPxIna;
        dlgRangkuman.setTitle("Rangkuman & Analisa Koding " + (idrg ? "iDRG" : "INACBG"));
        dlgRangkuman.tampilkan(namaPasien + "  (" + noRM + ")  ·  " + noRawat,
                () -> rangkuman.susun(noRawat, d, pDx.getKoding(), pPx.getKoding()));
        dlgRangkuman.setVisible(true);
        dlgRangkuman.toFront();
    }

    private void keluar() {
        executor.shutdownNow();
        if (dlgRangkuman != null && dlgRangkuman.isDisplayable()) dlgRangkuman.dispose();
        if (riwayat != null && riwayat.isDisplayable()) riwayat.dispose();
        if (dlgBerkas != null && dlgBerkas.isDisplayable()) dlgBerkas.dispose();
        dispose();
    }

    /**
     * Panel isi scroll yang lebarnya mengikuti viewport; tinggi label HTML dihitung ulang untuk lebar itu
     * agar teks panjang membungkus (bukan terpotong) dan scroll muncul bila isi lebih tinggi dari jendela.
     */
    private static final class PanelRingkasan extends JPanel implements javax.swing.Scrollable {
        PanelRingkasan(java.awt.LayoutManager lm) { super(lm); }

        @Override
        public Dimension getPreferredSize() {
            if (getParent() instanceof javax.swing.JViewport) {
                Insets in = getInsets();
                int w = getParent().getWidth() - in.left - in.right;
                if (w > 50) {
                    for (java.awt.Component c : getComponents()) {
                        if (!(c instanceof JLabel)) continue;
                        JLabel l = (JLabel) c;
                        l.setPreferredSize(null);
                        Object v = l.getClientProperty(javax.swing.plaf.basic.BasicHTML.propertyKey);
                        if (v instanceof javax.swing.text.View) {
                            javax.swing.text.View view = (javax.swing.text.View) v;
                            view.setSize(w, 0);
                            int h = (int) Math.ceil(view.getPreferredSpan(javax.swing.text.View.Y_AXIS));
                            l.setPreferredSize(new Dimension(w, h));
                        }
                    }
                }
            }
            return super.getPreferredSize();
        }

        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return Math.max(16, r.height - 32); }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof javax.swing.JViewport && getParent().getHeight() > super.getPreferredSize().height;
        }
    }
}
