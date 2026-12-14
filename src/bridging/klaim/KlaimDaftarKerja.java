package bridging.klaim;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import widget.TemaKhanza;

/**
 * [juli] Daftar kerja klaim iDRG/INACBG: kunjungan ber-SEP pada rentang tanggal + status klaim lokal, kelengkapan SJP,
 * dan catatan analisa (kode/dokumen yang mungkin tertinggal). Klik ganda / Enter membuka form klaim; setelah form
 * ditutup baris diperbarui dan pilihan pindah ke baris berikutnya. Hanya membaca database (tanpa migrasi baru).
 */
public final class KlaimDaftarKerja extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final Color HIJAU = new Color(0x2E7D32);
    private static final Color ORANYE = new Color(0xB45F06);
    private static final Color MERAH = new Color(0xB00020);
    private static final Color ABU = new Color(0x6B6B6B);

    private static final String[] STATUS = {"Semua", "Belum selesai", "Belum grouping iDRG", "iDRG grouping", "iDRG final",
            "INACBG grouping", "INACBG final", "Klaim final", "Klaim final, belum terkirim", "Hasil tidak valid", "Ada catatan penting"};

    /** Satu kunjungan ber-SEP. */
    static final class Baris {
        String noSep = "", tglMasuk = "", tglSep = "", tglPulang = "", noRawat = "", noRM = "", noKartu = "", nama = "", jenis = "", unit = "";
        String sjp = "";
        KlaimStatus status;
        boolean terkirim;
        /** Dicentang untuk Kirim terpilih (hanya berlaku bila siap kirim). */
        boolean dipilih;
        /** Sumber tanda meninggal; null = tidak meninggal. */
        String meninggal;
        /** null = belum dianalisa. */
        List<String> catatan;
        int penting;
    }

    private final widget.InternalFrame internalFrame = new widget.InternalFrame();
    private final widget.Tanggal tgl1 = new widget.Tanggal(), tgl2 = new widget.Tanggal();
    private final widget.ComboBox cmbDasar = combo(new String[]{"Tanggal SEP", "Tanggal pulang", "Tanggal masuk"}, 115);
    private final widget.ComboBox cmbRawat = combo(new String[]{"Semua", "Rawat Inap", "Rawat Jalan"}, 100);
    private final widget.ComboBox cmbStatus = combo(STATUS, 185);
    private final widget.TextBox tCari = new widget.TextBox();
    private final widget.Button btnTampil = tombol("Tampilkan", "/picture/accept.png");
    private final widget.Button btnBuka = tombol("Buka klaim", "/picture/inventaris.png");
    private final widget.Button btnSjp = tombol("Buka SJP", "/picture/category.png");
    private final widget.Button btnKirimPilih = tombol("Kirim terpilih", "/picture/accept.png");
    private final widget.Button btnKirimKolektif = tombol("Kirim kolektif", "/picture/sync_16893370.png");
    private final widget.Button btnKeluar = tombol("Keluar", "/picture/exit.png");
    private final JLabel lblRingkas = new JLabel(" ");
    private final widget.CekBox chkSemua = new widget.CekBox();
    private final ModelDaftar model = new ModelDaftar();
    private final widget.Table tabel = new widget.Table();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Connection koneksi;
    private KlaimRepo repo;
    private boolean tabelLog, tabelArsip, tabelSjp;
    /** Semua baris hasil query (sebelum saring status). */
    private List<Baris> semua = new ArrayList<Baris>();
    /** Penanda muat: hasil/analisa muat lama dibuang bila sudah ada muat baru. */
    private volatile int urutan = 0;
    private KlaimIDRG formTerbuka;
    /** Kirim online dari daftar (dibuat saat konstruksi; null bila koneksi gagal). */
    private KlaimAlur alur;
    private String coderNik = "";
    private volatile boolean mengirim = false;

    public KlaimDaftarKerja(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("Daftar Kerja Klaim iDRG / INACBG");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });
        bangunTampilan();
        try {
            koneksi = fungsi.koneksiDB.condb();
            repo = new KlaimRepo(koneksi);
            tabelLog = repo.adaTabel("idrg_klaim_log");
            tabelArsip = repo.adaTabel("idrg_klaim_arsip");
            tabelSjp = repo.adaTabel("data_sjp");
            KlaimSetting setting = KlaimSetting.muat(repo);
            alur = new KlaimAlur(new KlaimLayanan(KlaimLayanan.pengirimEklaim(), repo, setting), repo, setting);
            coderNik = repo.coderNik(fungsi.akses.getkode(), "Admin Utama".equals(fungsi.akses.getkode()));
        } catch (Exception e) {
            System.out.println("Notif KlaimDaftarKerja : " + e);
        }
        // kirim online hanya untuk user yang terdaftar sebagai coder (sama dengan tombol Kirim online di form klaim)
        boolean bolehKirim = alur != null && !coderNik.isEmpty();
        for (widget.Button b : new widget.Button[]{btnKirimPilih, btnKirimKolektif}) {
            b.setEnabled(bolehKirim);
            if (!bolehKirim) b.setToolTipText("Hanya untuk user yang terdaftar sebagai coder klaim (NIK coder)");
        }
    }

    public void aturUkuran(Component acuan) {
        java.awt.Rectangle layar = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = acuan != null && acuan.getWidth() > 0 ? acuan.getWidth() : layar.width - 20;
        int h = acuan != null && acuan.getHeight() > 0 ? acuan.getHeight() : layar.height - 20;
        setMinimumSize(new Dimension(900, 450));
        setSize(Math.max(900, Math.min(w, layar.width)), Math.max(450, Math.min(h, layar.height)));
        setLocationRelativeTo(acuan);
    }

    /** Muat daftar untuk rentang tanggal saat ini (dipanggil pembuka setelah tampil). */
    public void tampil() {
        muat(null);
    }

    // ================================================================== tampilan

    private void bangunTampilan() {
        internalFrame.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0, 153, 255), 3),
                "::[ Daftar Kerja Klaim iDRG / INACBG ]::", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                new Font("Tahoma", Font.BOLD, 12)));
        internalFrame.setLayout(new BorderLayout(4, 4));

        JPanel saring = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 6));
        saring.setOpaque(false);
        for (widget.Tanggal t : new widget.Tanggal[]{tgl1, tgl2}) {
            t.setDisplayFormat("dd-MM-yyyy");
            t.setPreferredSize(new Dimension(100, 23));
            t.setDate(new Date());
        }
        tCari.setPreferredSize(new Dimension(200, 23));
        tCari.setToolTipText("No. SEP / No. Rawat / No. RM / No. Kartu BPJS / nama pasien; Enter = tampilkan");
        saring.add(cmbDasar);
        saring.add(tgl1);
        saring.add(new JLabel("s.d."));
        saring.add(tgl2);
        saring.add(new JLabel("  Rawat :"));
        saring.add(cmbRawat);
        saring.add(new JLabel("  Status :"));
        saring.add(cmbStatus);
        saring.add(new JLabel("  Cari :"));
        saring.add(tCari);
        saring.add(btnTampil);
        internalFrame.add(saring, BorderLayout.NORTH);

        tabel.setModel(model);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        // kolom pertama = centang untuk Kirim terpilih (hanya baris siap kirim); klik baris = pilih untuk Buka klaim
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] lebar = {42, 75, 75, 75, 150, 125, 60, 110, 180, 75, 150, 65, 210, 600};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        tabel.setDefaultRenderer(Object.class, new Penampil());
        tabel.getColumnModel().getColumn(0).setCellRenderer(new PenampilCentang());
        model.addTableModelListener(e -> perbaruiJumlahCentang());
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.getSelectedRow() >= 0 && tabel.columnAtPoint(e.getPoint()) != 0) buka();
            }

            @Override public void mousePressed(MouseEvent e) { menuKlikKanan(e); }
            @Override public void mouseReleased(MouseEvent e) { menuKlikKanan(e); }
        });
        tabel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "bukaKlaim");
        tabel.getActionMap().put("bukaKlaim", new javax.swing.AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                buka();
            }
        });
        widget.ScrollPane gulir = new widget.ScrollPane();
        gulir.setViewportView(tabel);
        internalFrame.add(gulir, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        lblRingkas.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        bawah.add(lblRingkas, BorderLayout.CENTER);
        KlaimIndikatorServer indikator = new KlaimIndikatorServer();
        indikator.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
        bawah.add(indikator, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 6));
        tombol.setOpaque(false);
        btnBuka.setToolTipText("Buka form klaim pasien terpilih (klik ganda / Enter)");
        btnKirimPilih.setToolTipText("Kirim online (send_claim_individual) baris yang dicentang");
        chkSemua.setText("Centang semua yang siap kirim");
        chkSemua.setOpaque(false);
        chkSemua.setEnabled(false);
        chkSemua.setToolTipText("Centang / hapus centang semua baris tampil berstatus \"Klaim final · belum terkirim\"");
        chkSemua.addActionListener(e -> centangSemua(chkSemua.isSelected()));
        tombol.add(chkSemua);
        btnKirimKolektif.setToolTipText("send_claim: kirim SEMUA klaim final di E-Klaim pada rentang tanggal (termasuk dari form lama / aplikasi E-Klaim)");
        tombol.add(btnKirimPilih);
        tombol.add(btnKirimKolektif);
        btnSjp.setToolTipText("Buka / isi Surat Jaminan Pelayanan (SJP) pasien terpilih. Setelah ditutup, kolom SJP diperbarui.");
        tombol.add(btnSjp);
        tombol.add(btnBuka);
        tombol.add(btnKeluar);
        bawah.add(tombol, BorderLayout.EAST);
        internalFrame.add(bawah, BorderLayout.SOUTH);
        getContentPane().add(internalFrame);

        btnTampil.addActionListener(e -> muat(null));
        tCari.addActionListener(e -> muat(null));
        cmbStatus.addActionListener(e -> saring(null));
        btnBuka.addActionListener(e -> buka());
        btnSjp.addActionListener(e -> bukaSjp());
        btnKirimPilih.addActionListener(e -> kirimTerpilih());
        btnKirimKolektif.addActionListener(e -> kirimKolektif());
        btnKeluar.addActionListener(e -> keluar());
    }

    private static widget.Button tombol(String teks, String ikon) {
        widget.Button b = new widget.Button();
        b.setText(teks);
        try {
            b.setIcon(new javax.swing.ImageIcon(KlaimDaftarKerja.class.getResource(ikon)));
        } catch (Exception e) {
            // ikon tidak wajib
        }
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 6, 23));
        return b;
    }

    private static widget.ComboBox combo(String[] isi, int lebar) {
        widget.ComboBox c = new widget.ComboBox();
        c.setModel(new DefaultComboBoxModel(isi));
        c.setPreferredSize(new Dimension(lebar, 23));
        return c;
    }

    // ================================================================== data

    /** @param pilihSep SEP yang dipilih kembali setelah muat (boleh null). */
    private void muat(String pilihSep) {
        if (repo == null) {
            JOptionPane.showMessageDialog(this, "Koneksi database tidak tersedia.", "Daftar kerja klaim", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final int u = ++urutan;
        final SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
        final String dari = f.format(tgl1.getDate()), sampai = f.format(tgl2.getDate());
        final int dasar = cmbDasar.getSelectedIndex(); // 0 = tgl SEP, 1 = tgl pulang, 2 = tgl masuk
        final String rawat = cmbRawat.getSelectedIndex() == 1 ? "1" : cmbRawat.getSelectedIndex() == 2 ? "2" : "";
        final String cari = tCari.getText().trim();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        lblRingkas.setText("Memuat daftar…");
        executor.submit(() -> {
            List<Baris> hasil = new ArrayList<Baris>();
            String galat = null;
            try {
                hasil = baca(dari, sampai, dasar, rawat, cari);
            } catch (Exception e) {
                System.out.println("Notif KlaimDaftarKerja muat : " + e);
                galat = e.getMessage();
            }
            final List<Baris> h = hasil;
            final String g = galat;
            SwingUtilities.invokeLater(() -> {
                if (u != urutan) return;
                setCursor(Cursor.getDefaultCursor());
                if (g != null) {
                    lblRingkas.setText(" ");
                    JOptionPane.showMessageDialog(this, "Gagal memuat daftar: " + g, "Daftar kerja klaim", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                semua = h;
                saring(pilihSep);
            });
            if (g == null) analisa(h, u);
        });
    }

    /** Query daftar SEP + status lokal dalam satu kali baca (subquery per tabel status, semua berindeks no_sep). */
    List<Baris> baca(String dari, String sampai, boolean pulang, String rawat, String cari) throws Exception {
        return baca(dari, sampai, pulang ? 1 : 0, rawat, cari);
    }

    /** @param dasar 0 = tanggal SEP, 1 = tanggal pulang SEP, 2 = tanggal masuk (reg_periksa.tgl_registrasi, sama dengan tgl_masuk klaim) */
    List<Baris> baca(String dari, String sampai, int dasar, String rawat, String cari) throws Exception {
        StringBuilder sql = new StringBuilder("select s.no_sep,s.tglsep,s.tglpulang,s.no_rawat,s.nomr,s.nama_pasien,s.jnspelayanan,s.nmpolitujuan,"
                + "(select count(*) from idrg_grouper x where x.no_sep=s.no_sep),"
                + "(select count(*) from inacbg_idrg_final x where x.no_sep=s.no_sep),"
                + "(select count(*) from inacbg_grouping_stage1 x where x.no_sep=s.no_sep),"
                + "(select count(*) from inacbg_final x where x.no_sep=s.no_sep),"
                + "(select count(*) from inacbg_grouping_final x where x.no_sep=s.no_sep),"
                + "(select x.mdc_desc from idrg_grouper x where x.no_sep=s.no_sep limit 1),"
                + "(select x.deskripsi from inacbg_grouping_stage1 x where x.no_sep=s.no_sep limit 1),");
        sql.append(tabelSjp ? "(select x.kd_diagnosa_utama from data_sjp x where x.no_rawat=s.no_rawat limit 1)," : "null,");
        // terkirim: jejak aksi form baru atau arsip respons sukses send_claim_individual
        String kirim = "0";
        if (tabelLog) kirim = "exists(select 1 from idrg_klaim_log x where x.no_sep=s.no_sep and x.aksi='Kirim online' and x.rincian='OK')";
        if (tabelArsip) kirim += " or exists(select 1 from idrg_klaim_arsip x where x.no_sep=s.no_sep and x.metode='send_claim_individual' and x.kode_respons='200')";
        sql.append("(").append(kirim).append("),");
        // pasien meninggal (seperti tanda di Kasir Ralan): status registrasi, cara pulang ranap, atau data Pasien Meninggal
        // yang tanggalnya jatuh di rentang kunjungan ini (kematian di kunjungan lain tidak ikut ditandai)
        sql.append("(case when exists(select 1 from reg_periksa x where x.no_rawat=s.no_rawat and x.stts='Meninggal') then 'status registrasi Meninggal'"
                + " when exists(select 1 from kamar_inap x where x.no_rawat=s.no_rawat and x.stts_pulang='Meninggal') then 'cara pulang rawat inap Meninggal'"
                + " when exists(select 1 from pasien_mati x where x.no_rkm_medis=s.nomr and x.tanggal>=date(s.tglsep)"
                // batas atas: tgl pulang SEP; bila kosong: rawat jalan = tgl SEP, rawat inap (masih dirawat) = hari ini
                + " and x.tanggal<=(case when s.tglpulang>='1900-01-01' then date(s.tglpulang) when s.jnspelayanan='2' then date(s.tglsep) else curdate() end))"
                + " then 'tercatat di data Pasien Meninggal'"
                + " else null end),r.tgl_registrasi,s.no_kartu from bridging_sep s left join reg_periksa r on r.no_rawat=s.no_rawat where ");
        sql.append(dasar == 1 ? "date(s.tglpulang) between ? and ?" : dasar == 2 ? "r.tgl_registrasi between ? and ?" : "s.tglsep between ? and ?");
        List<String> p = new ArrayList<String>();
        p.add(dari);
        p.add(sampai);
        if (!rawat.isEmpty()) {
            sql.append(" and s.jnspelayanan=?");
            p.add(rawat);
        }
        if (!cari.isEmpty()) {
            sql.append(" and (s.no_sep like ? or s.no_rawat like ? or s.nomr like ? or s.nama_pasien like ? or s.no_kartu like ?)");
            for (int i = 0; i < 5; i++) p.add("%" + cari + "%");
        }
        sql.append(dasar == 1 ? " order by s.tglpulang,s.no_sep" : dasar == 2 ? " order by r.tgl_registrasi,r.jam_reg,s.no_sep" : " order by s.tglsep,s.no_sep").append(" limit 2000");
        List<Baris> hasil = new ArrayList<Baris>();
        try (PreparedStatement ps = koneksi.prepareStatement(sql.toString())) {
            for (int i = 0; i < p.size(); i++) ps.setString(i + 1, p.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Baris b = new Baris();
                    b.noSep = n(rs.getString(1));
                    b.tglSep = n(rs.getString(2));
                    b.tglPulang = tanggal(rs.getString(3));
                    b.noRawat = n(rs.getString(4));
                    b.noRM = n(rs.getString(5));
                    b.nama = n(rs.getString(6));
                    b.jenis = "1".equals(rs.getString(7)) ? "Rawat Inap" : "Rawat Jalan";
                    b.unit = n(rs.getString(8));
                    b.status = new KlaimStatus(rs.getInt(9) > 0, rs.getInt(10) > 0, rs.getInt(11) > 0, rs.getInt(12) > 0,
                            rs.getInt(13) > 0, rs.getString(14), rs.getString(15));
                    String sjp = rs.getString(16);
                    b.sjp = !tabelSjp ? "-" : sjp == null ? "Belum" : sjp.trim().isEmpty() ? "Tanpa dx" : sjp.trim();
                    b.terkirim = rs.getBoolean(17);
                    b.meninggal = rs.getString(18);
                    b.tglMasuk = tanggal(rs.getString(19));
                    b.noKartu = n(rs.getString(20));
                    hasil.add(b);
                }
            }
        }
        return hasil;
    }

    /** Analisa rangkuman (di latar) untuk baris yang belum klaim final; hasil diisi bertahap ke kolom Catatan. */
    private void analisa(List<Baris> daftar, int u) {
        KlaimRangkuman rk;
        try {
            rk = new KlaimRangkuman(koneksi, repo);
        } catch (Exception e) {
            System.out.println("Notif KlaimDaftarKerja analisa : " + e);
            return;
        }
        int n = 0;
        for (Baris b : daftar) {
            if (u != urutan || Thread.currentThread().isInterrupted()) return;
            analisaSatu(rk, b);
            if (++n % 10 == 0 || n == daftar.size()) SwingUtilities.invokeLater(() -> {
                if (u == urutan) model.fireTableRowsUpdated(0, Math.max(0, model.getRowCount() - 1));
            });
        }
        SwingUtilities.invokeLater(() -> {
            if (u == urutan) perbaruiRingkas();
        });
    }

    private void analisaSatu(KlaimRangkuman rk, Baris b) {
        List<String> c = new ArrayList<String>();
        int penting = 0;
        if (b.status.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL) {
            b.catatan = c;
            b.penting = 0;
            return;
        }
        try {
            KlaimData d = new KlaimData();
            d.noRawat = b.noRawat;
            d.noSep = b.noSep;
            d.jenisRawat = "Rawat Inap".equals(b.jenis) ? "1" : "2";
            KlaimKoding dx = new KlaimKoding(true, true), px = new KlaimKoding(false, true);
            repo.bacaKoding(dx, b.noSep);
            repo.bacaKoding(px, b.noSep);
            for (KlaimRangkuman.Peringatan p : rk.susun(b.noRawat, d, dx, px).peringatan) {
                if (!p.penting || "Mutu".equals(p.kategori)) continue;
                // sebelum coding iDRG dimulai, peringatan "kode belum ada" belum berarti — tampilkan dokumen saja
                if ("Koding".equals(p.kategori) && dx.daftar.isEmpty()) continue;
                c.add(p.kategori + ": " + p.teks);
                penting++;
            }
        } catch (Exception e) {
            System.out.println("Notif KlaimDaftarKerja analisa " + b.noSep + " : " + e);
        }
        b.catatan = c;
        b.penting = penting;
    }

    private void saring(String pilihSep) {
        int s = cmbStatus.getSelectedIndex();
        List<Baris> tampil = new ArrayList<Baris>();
        for (Baris b : semua) if (cocok(b, s)) tampil.add(b);
        model.baris = tampil;
        model.fireTableDataChanged();
        if (pilihSep != null) {
            for (int i = 0; i < tampil.size(); i++) {
                if (tampil.get(i).noSep.equals(pilihSep)) {
                    tabel.setRowSelectionInterval(i, i);
                    tabel.scrollRectToVisible(tabel.getCellRect(i, 0, true));
                    break;
                }
            }
        }
        perbaruiRingkas();
    }

    static boolean cocok(Baris b, int s) {
        KlaimStatus.Tahap t = b.status.tahap;
        switch (s) {
            case 1: return t != KlaimStatus.Tahap.S5_KLAIM_FINAL;
            case 2: return t == KlaimStatus.Tahap.S0_BELUM_GROUPING_IDRG;
            case 3: return t == KlaimStatus.Tahap.S1_IDRG_GROUPING;
            case 4: return t == KlaimStatus.Tahap.S2_IDRG_FINAL;
            case 5: return t == KlaimStatus.Tahap.S3_INACBG_GROUPING;
            case 6: return t == KlaimStatus.Tahap.S4_INACBG_FINAL;
            case 7: return t == KlaimStatus.Tahap.S5_KLAIM_FINAL;
            case 8: return t == KlaimStatus.Tahap.S5_KLAIM_FINAL && !b.terkirim;
            case 9: return tidakValid(b);
            case 10: return b.penting > 0;
            default: return true;
        }
    }

    static boolean tidakValid(Baris b) {
        KlaimStatus.Tahap t = b.status.tahap;
        return (t == KlaimStatus.Tahap.S1_IDRG_GROUPING && !b.status.idrgValid)
                || (t == KlaimStatus.Tahap.S3_INACBG_GROUPING && !b.status.inacbgValid);
    }

    static String teksStatus(Baris b) {
        if (b.status.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL) return b.terkirim ? "Klaim final · terkirim" : "Klaim final · belum terkirim";
        return b.status.tahap.label + (tidakValid(b) ? " · TIDAK VALID" : "");
    }

    private void perbaruiRingkas() {
        int[] n = new int[KlaimStatus.Tahap.values().length];
        int kirim = 0, penting = 0, belumSjp = 0, mati = 0;
        for (Baris b : semua) {
            if (b.meninggal != null) mati++;
            n[b.status.tahap.ordinal()]++;
            if (b.terkirim) kirim++;
            if (b.penting > 0) penting++;
            if ("Belum".equals(b.sjp)) belumSjp++;
        }
        lblRingkas.setText("<html>Tampil " + model.getRowCount() + " dari " + semua.size() + " SEP &nbsp;·&nbsp; Belum grouping " + n[0]
                + " · Proses iDRG/INACBG " + (n[1] + n[2] + n[3]) + " · INACBG final " + n[4] + " · Klaim final " + n[5]
                + " (terkirim " + kirim + ")" + (belumSjp > 0 && tabelSjp ? " &nbsp;·&nbsp; <font color='#B45F06'>SJP belum " + belumSjp + "</font>" : "")
                + (penting > 0 ? " &nbsp;·&nbsp; <font color='#B00020'>Ada catatan " + penting + "</font>" : "")
                + (mati > 0 ? " &nbsp;·&nbsp; <b><font color='#6B6B6B'>Meninggal " + mati + "</font></b>" : "") + "</html>");
    }

    // ================================================================== buka form klaim

    /** Menu klik kanan pada baris: Buka klaim, Generate Berkas Klaim. Baris di bawah kursor ikut dipilih. */
    private void menuKlikKanan(MouseEvent e) {
        if (!e.isPopupTrigger()) return;
        int r = tabel.rowAtPoint(e.getPoint());
        if (r < 0) return;
        tabel.setRowSelectionInterval(r, r);
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem miBuka = new javax.swing.JMenuItem("Buka klaim", new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png")));
        javax.swing.JMenuItem miBerkas = new javax.swing.JMenuItem("Generate Berkas Klaim", new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        miBuka.addActionListener(a -> buka());
        javax.swing.JMenuItem miSjp = new javax.swing.JMenuItem("Buka SJP (isi / ubah)", new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        miBerkas.addActionListener(a -> bukaBerkasKlaim());
        miSjp.addActionListener(a -> bukaSjp());
        menu.add(miBuka);
        menu.add(miSjp);
        menu.add(miBerkas);
        menu.show(tabel, e.getX(), e.getY());
    }

    private void bukaBerkasKlaim() {
        int i = tabel.getSelectedRow();
        if (i < 0 || i >= model.baris.size()) {
            JOptionPane.showMessageDialog(this, "Pilih pasien di daftar lebih dahulu.", "Generate Berkas Klaim", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        KlaimPembuka.bukaBerkasKlaim(this, getContentPane(), model.baris.get(i).noRawat);
    }

    /**
     * Buka form SJP (rekammedis.DlgDataSjp) untuk kunjungan terpilih agar SJP bisa diisi/diubah langsung dari daftar
     * kerja. Hak simpan/ubah tetap diatur form SJP sendiri (isCek). Setelah ditutup, status baris dibaca ulang.
     */
    private void bukaSjp() {
        int i = tabel.getSelectedRow();
        if (i < 0 || i >= model.baris.size()) {
            JOptionPane.showMessageDialog(this, "Pilih pasien di daftar lebih dahulu.", "Buka SJP", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        final Baris b = model.baris.get(i);
        if (b.noRawat == null || b.noRawat.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No. rawat pasien ini tidak ditemukan di SIMRS, SJP tidak bisa dibuka.", "Buka SJP", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            rekammedis.DlgDataSjp f = new rekammedis.DlgDataSjp(null, false);
            f.isCek();
            f.setNoRm(b.noRawat, new Date());
            f.setSize(internalFrame.getWidth() - 20, internalFrame.getHeight() - 20);
            f.setLocationRelativeTo(internalFrame);
            f.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    sesudahTutup(b);
                }
            });
            f.setVisible(true);
        } catch (Exception e) {
            System.out.println("Notif KlaimDaftarKerja buka SJP : " + e);
            JOptionPane.showMessageDialog(this, "Form SJP gagal dibuka: " + e.getMessage(), "Buka SJP", JOptionPane.WARNING_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void buka() {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pasien di daftar lebih dahulu.", "Daftar kerja klaim", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (formTerbuka != null && formTerbuka.isDisplayable()) {
            formTerbuka.toFront();
            JOptionPane.showMessageDialog(formTerbuka, "Form klaim pasien lain masih terbuka. Tutup dulu sebelum membuka yang berikutnya.",
                    "Daftar kerja klaim", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        final Baris b = model.baris.get(i);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            KlaimIDRG f = new KlaimIDRG(null, false);
            f.aturUkuran(internalFrame);
            f.setDiagnosa(b.noRawat, b.noRM, b.nama);
            f.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    formTerbuka = null;
                    sesudahTutup(b);
                }
            });
            formTerbuka = f;
            f.setVisible(true);
        } catch (Exception e) {
            System.out.println("Notif KlaimDaftarKerja buka : " + e);
            JOptionPane.showMessageDialog(this, "Form klaim gagal dibuka: " + e.getMessage(), "Daftar kerja klaim", JOptionPane.WARNING_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    /** Baca ulang status satu SEP, lalu pilih baris berikutnya yang belum klaim final. */
    private void sesudahTutup(Baris b) {
        final int u = urutan;
        executor.submit(() -> {
            try {
                List<Baris> baru = baca("0000-01-01", "9999-12-31", false, "", b.noSep);
                for (Baris x : baru) {
                    if (!x.noSep.equals(b.noSep)) continue;
                    b.status = x.status;
                    b.terkirim = x.terkirim;
                    b.sjp = x.sjp;
                }
                analisaSatu(new KlaimRangkuman(koneksi, repo), b);
            } catch (Exception e) {
                System.out.println("Notif KlaimDaftarKerja segarkan : " + e);
            }
            SwingUtilities.invokeLater(() -> {
                if (u != urutan) return;
                int lama = model.baris.indexOf(b);
                saring(null);
                // baris berikutnya (dari posisi lama) yang belum klaim final
                int mulai = lama < 0 ? 0 : model.baris.indexOf(b) >= 0 ? model.baris.indexOf(b) + 1 : lama;
                for (int i = mulai; i < model.baris.size(); i++) {
                    if (model.baris.get(i).status.tahap != KlaimStatus.Tahap.S5_KLAIM_FINAL) {
                        tabel.setRowSelectionInterval(i, i);
                        tabel.scrollRectToVisible(tabel.getCellRect(i, 0, true));
                        break;
                    }
                }
                toFront();
                tabel.requestFocusInWindow();
            });
        });
    }

    // ================================================================== kirim online dari daftar

    private boolean siapKirim() {
        if (alur == null || coderNik.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Anda belum terdaftar sebagai coder klaim (NIK coder kosong).", "Kirim online", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (mengirim) {
            JOptionPane.showMessageDialog(this, "Pengiriman sebelumnya masih berjalan.", "Kirim online", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    private void aturSibuk(boolean sibuk) {
        mengirim = sibuk;
        btnKirimPilih.setEnabled(!sibuk);
        btnKirimKolektif.setEnabled(!sibuk);
        btnTampil.setEnabled(!sibuk);
        setCursor(sibuk ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    /** Galat yang membuat pengiriman berikutnya pasti gagal juga → hentikan perulangan. */
    private static boolean galatBerhenti(KlaimLayanan.Hasil h) {
        return h != null && ("KONEKSI".equals(h.kode) || "TIMEOUT".equals(h.kode) || "KUNCI".equals(h.kode) || "HTTP".equals(h.kode));
    }

    /** send_claim_individual satu per satu untuk baris terpilih yang berstatus klaim final dan belum terkirim. */
    private void kirimTerpilih() {
        if (!siapKirim()) return;
        final List<Baris> kirim = new ArrayList<Baris>();
        for (Baris b : model.baris) if (b.dipilih && siapKirim(b)) kirim.add(b);
        if (kirim.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada yang dicentang.\n\nCentang kotak di depan baris berstatus \"Klaim final · belum terkirim\",\n"
                    + "atau pakai \"Centang semua yang siap kirim\".", "Kirim terpilih", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Kirim online " + kirim.size() + " klaim yang dicentang ke data center?",
                "Kirim terpilih", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.YES_OPTION) return;
        aturSibuk(true);
        final String petugas = fungsi.akses.getkode();
        new Thread(() -> {
            int ok = 0;
            List<String> gagal = new ArrayList<String>();
            String berhenti = null;
            for (int i = 0; i < kirim.size(); i++) {
                final Baris b = kirim.get(i);
                final int ke = i + 1;
                SwingUtilities.invokeLater(() -> lblRingkas.setText("Mengirim " + ke + "/" + kirim.size() + " : " + b.noSep + " …"));
                KlaimAlur.Hasil r;
                try {
                    r = alur.kirimOnline(b.noSep);
                } catch (Exception e) {
                    System.out.println("Notif KlaimDaftarKerja kirim " + b.noSep + " : " + e);
                    r = null;
                }
                boolean sukses = r != null && r.ok();
                repo.log(b.noSep, petugas, KlaimAlur.AKSI_KIRIM_ONLINE, sukses ? "OK" : "GAGAL " + (r == null || r.terakhir == null ? "" : r.terakhir.kode));
                if (sukses) {
                    ok++;
                    b.terkirim = true;
                } else {
                    gagal.add(b.noSep + " (" + b.nama + "): " + (r == null || r.terakhir == null ? "galat" : r.terakhir.pesanTampil()));
                    if (r != null && galatBerhenti(r.terakhir)) {
                        berhenti = r.terakhir.pesanTampil();
                        break;
                    }
                }
            }
            final int jmlOk = ok;
            final String stop = berhenti;
            SwingUtilities.invokeLater(() -> {
                aturSibuk(false);
                StringBuilder s = new StringBuilder(jmlOk + " dari " + kirim.size() + " klaim terkirim.");
                if (!gagal.isEmpty()) s.append("\n\nGagal:\n• ").append(String.join("\n• ", gagal.subList(0, Math.min(15, gagal.size()))))
                        .append(gagal.size() > 15 ? "\n… " + (gagal.size() - 15) + " lainnya" : "");
                if (stop != null) s.append("\n\nPengiriman dihentikan: ").append(stop);
                JOptionPane.showMessageDialog(this, s.toString(), "Kirim terpilih",
                        gagal.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
                muat(null);
            });
        }, "kirim-terpilih-klaim").start();
    }

    /** send_claim kolektif per rentang tanggal; hasil sent/unsent per SEP ditampilkan & dicatat. */
    private void kirimKolektif() {
        if (!siapKirim()) return;
        widget.Tanggal d1 = new widget.Tanggal(), d2 = new widget.Tanggal();
        for (widget.Tanggal t : new widget.Tanggal[]{d1, d2}) {
            t.setDisplayFormat("dd-MM-yyyy");
            t.setPreferredSize(new Dimension(100, 23));
        }
        d1.setDate(tgl1.getDate());
        d2.setDate(tgl2.getDate());
        widget.ComboBox cRawat = combo(new String[]{"Rawat Inap & Rawat Jalan", "Rawat Inap", "Rawat Jalan"}, 190);
        cRawat.setSelectedIndex(cmbRawat.getSelectedIndex());
        widget.ComboBox cTgl = combo(new String[]{"Tanggal pulang", "Tanggal grouping"}, 190);
        JPanel p = new JPanel(new java.awt.GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Dari tanggal :"));
        p.add(d1);
        p.add(new JLabel("Sampai tanggal :"));
        p.add(d2);
        p.add(new JLabel("Jenis rawat :"));
        p.add(cRawat);
        p.add(new JLabel("Berdasarkan :"));
        p.add(cTgl);
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.add(new JLabel("<html><b>PERHATIAN:</b> E-Klaim mengirim <b>SEMUA klaim yang sudah final</b> di server pada rentang ini,<br>"
                + "termasuk yang difinalkan dari form lama atau langsung di aplikasi E-Klaim.<br>"
                + "Manual E-Klaim menyebut fitur ini kirim kolektif <b>per hari</b>.</html>"), BorderLayout.NORTH);
        isi.add(p, BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, isi, "Kirim online kolektif", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.OK_OPTION) return;
        final SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
        final String dari = f.format(d1.getDate()), sampai = f.format(d2.getDate());
        if (dari.compareTo(sampai) > 0) {
            JOptionPane.showMessageDialog(this, "Tanggal awal lebih besar dari tanggal akhir.", "Kirim online kolektif", JOptionPane.WARNING_MESSAGE);
            return;
        }
        long hari = (d2.getDate().getTime() - d1.getDate().getTime()) / 86400000L + 1;
        if (hari > 31) {
            JOptionPane.showMessageDialog(this, "Rentang maksimal 31 hari (dipilih " + hari + " hari).", "Kirim online kolektif", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final String rawat = cRawat.getSelectedIndex() == 1 ? "1" : cRawat.getSelectedIndex() == 2 ? "2" : "3";
        final String dasar = cTgl.getSelectedIndex() == 1 ? "2" : "1";
        final String ringkas = d1.getSelectedItem() + " s.d. " + d2.getSelectedItem() + ", " + cRawat.getSelectedItem() + ", " + cTgl.getSelectedItem();
        aturSibuk(true);
        lblRingkas.setText("Mengirim kolektif " + ringkas + " …");
        final String petugas = fungsi.akses.getkode();
        new Thread(() -> {
            KlaimAlur.HasilKolektif r;
            try {
                r = alur.kirimKolektif(dari, sampai, rawat, dasar, petugas);
            } catch (Exception e) {
                System.out.println("Notif KlaimDaftarKerja kirim kolektif : " + e);
                r = null;
            }
            final KlaimAlur.HasilKolektif h = r;
            SwingUtilities.invokeLater(() -> {
                aturSibuk(false);
                if (h == null || !h.ok()) {
                    JOptionPane.showMessageDialog(this, "Kirim kolektif gagal.\n\n" + (h == null || h.terakhir == null ? "galat" : h.terakhir.pesanTampil()),
                            "Kirim online kolektif", JOptionPane.WARNING_MESSAGE);
                    perbaruiRingkas();
                    return;
                }
                tampilkanHasilKolektif(h, ringkas);
                muat(null);
            });
        }, "kirim-kolektif-klaim").start();
    }

    private void tampilkanHasilKolektif(KlaimAlur.HasilKolektif h, String ringkas) {
        if (h.baris.isEmpty()) {
            JOptionPane.showMessageDialog(this, "E-Klaim tidak mengembalikan klaim untuk " + ringkas + ".\n(Tidak ada klaim final pada rentang itu.)",
                    "Kirim online kolektif", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        javax.swing.table.DefaultTableModel m = new javax.swing.table.DefaultTableModel(
                new Object[]{"No. SEP", "Tgl pulang", "Kemkes", "BPJS"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (String[] b : h.baris) m.addRow(b);
        widget.Table t = new widget.Table();
        t.setModel(m);
        widget.ScrollPane s = new widget.ScrollPane();
        s.setViewportView(t);
        s.setPreferredSize(new Dimension(560, Math.min(360, 60 + 22 * h.baris.size())));
        JPanel isi = new JPanel(new BorderLayout(0, 6));
        isi.add(new JLabel(h.baris.size() + " klaim diproses (" + ringkas + "), terkirim ke Kemkes: " + h.terkirim
                + (h.terkirim < h.baris.size() ? ", belum: " + (h.baris.size() - h.terkirim) : "") + "."), BorderLayout.NORTH);
        isi.add(s, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, isi, "Hasil kirim online kolektif",
                h.terkirim < h.baris.size() ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    private void keluar() {
        if (mengirim && JOptionPane.showConfirmDialog(this, "Pengiriman masih berjalan. Tutup daftar kerja? (pengiriman yang sedang berlangsung tetap selesai)",
                "Daftar kerja klaim", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        urutan++;
        executor.shutdownNow();
        if (formTerbuka != null && formTerbuka.isDisplayable()) formTerbuka.toFront();
        dispose();
    }

    private static String n(String s) {
        return s == null ? "" : s;
    }

    private static String tanggal(String s) {
        if (s == null || s.startsWith("0000")) return "";
        return s.length() > 10 ? s.substring(0, 10) : s;
    }

    // ================================================================== model & penampil

    /** Boleh dicentang untuk Kirim terpilih: klaim final yang belum terkirim. */
    static boolean siapKirim(Baris b) {
        return b.status.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL && !b.terkirim;
    }

    private void centangSemua(boolean ya) {
        for (Baris b : model.baris) b.dipilih = ya && siapKirim(b);
        model.fireTableRowsUpdated(0, Math.max(0, model.getRowCount() - 1));
    }

    /** Jumlah centang di tombol + aktif/nonaktif "Centang semua". */
    private void perbaruiJumlahCentang() {
        int n = 0, siap = 0;
        for (Baris b : model.baris) {
            if (!siapKirim(b)) continue;
            siap++;
            if (b.dipilih) n++;
        }
        String teks = n > 0 ? "Kirim terpilih (" + n + ")" : "Kirim terpilih";
        if (!teks.equals(btnKirimPilih.getText())) {
            btnKirimPilih.setText(teks);
            btnKirimPilih.setPreferredSize(null); // lebar ikut teks baru
            btnKirimPilih.setPreferredSize(new Dimension(btnKirimPilih.getPreferredSize().width + 6, 23));
            if (btnKirimPilih.getParent() != null) btnKirimPilih.getParent().revalidate();
        }
        chkSemua.setEnabled(siap > 0);
        chkSemua.setSelected(siap > 0 && n == siap);
    }

    static final String[] KOLOM = {"Kirim", "Tgl Masuk", "Tgl SEP", "Tgl Pulang", "No. SEP", "No. Rawat", "No. RM", "No. Kartu", "Nama Pasien", "Rawat",
            "Poli / Unit", "SJP (dx)", "Status Klaim", "Catatan analisa"};

    static final class ModelDaftar extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        transient List<Baris> baris = new ArrayList<Baris>();

        @Override public int getRowCount() { return baris.size(); }
        @Override public int getColumnCount() { return KOLOM.length; }
        @Override public String getColumnName(int c) { return KOLOM[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : Object.class; }
        @Override public boolean isCellEditable(int r, int c) { return c == 0 && r < baris.size() && siapKirim(baris.get(r)); }

        @Override
        public void setValueAt(Object v, int r, int c) {
            if (c != 0 || r >= baris.size()) return;
            baris.get(r).dipilih = Boolean.TRUE.equals(v) && siapKirim(baris.get(r));
            fireTableRowsUpdated(r, r);
        }

        @Override
        public Object getValueAt(int r, int c) {
            Baris b = baris.get(r);
            switch (c) {
                case 0: return b.dipilih && siapKirim(b);
                case 1: return b.tglMasuk;
                case 2: return b.tglSep;
                case 3: return b.tglPulang;
                case 4: return b.noSep;
                case 5: return b.noRawat;
                case 6: return b.noRM;
                case 7: return b.noKartu;
                case 8: return b.nama;
                case 9: return b.jenis;
                case 10: return b.unit;
                case 11: return b.sjp;
                case 12: return teksStatus(b);
                default:
                    if (b.catatan == null) return "menganalisa…";
                    if (b.catatan.isEmpty()) return b.status.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL ? "" : "-";
                    return b.penting + " catatan: " + b.catatan.get(0) + (b.catatan.size() > 1 ? " …" : "");
            }
        }
    }

    private final class Penampil extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, pilih, fokus, r, c);
            l.setToolTipText(null);
            if (!pilih) {
                l.setBackground(r % 2 == 0 ? Color.WHITE : TemaKhanza.ZEBRA);
                l.setForeground(TemaKhanza.TEKS);
            }
            l.setFont(t.getFont());
            if (r >= model.baris.size()) return l;
            Baris b = model.baris.get(r);
            if (b.meninggal != null && c != 12 && c != 13) {
                // sama dengan Kasir Ralan: abu-abu + tebal; baris terpilih tetap abu-abu dengan garis pilih
                fungsi.WarnaKhanza.tandaiMeninggal(l);
                if (pilih) fungsi.WarnaKhanza.tandaiPilih(l, true);
                l.setToolTipText("Pasien meninggal (" + b.meninggal + ") — pastikan cara pulang klaim = Meninggal");
                return l;
            }
            if (c == 12) {
                l.setFont(t.getFont().deriveFont(Font.BOLD));
                if (!pilih) {
                    if (tidakValid(b)) l.setForeground(MERAH);
                    else if (b.status.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL) l.setForeground(b.terkirim ? HIJAU : ORANYE);
                    else if (b.status.tahap == KlaimStatus.Tahap.S0_BELUM_GROUPING_IDRG) l.setForeground(ABU);
                    else l.setForeground(TemaKhanza.AKSEN);
                }
            } else if (c == 11 && !pilih && ("Belum".equals(b.sjp) || "Tanpa dx".equals(b.sjp))) {
                l.setForeground(ORANYE);
            } else if (c == 13 && b.catatan != null && !b.catatan.isEmpty()) {
                if (!pilih) l.setForeground(MERAH);
                StringBuilder sb = new StringBuilder("<html>");
                for (String s : b.catatan) sb.append("• ").append(esc(s)).append("<br>");
                l.setToolTipText(sb.append("</html>").toString());
            }
            return l;
        }
    }

    /** Kotak centang: hanya tampil untuk baris siap kirim; baris lain kosong (tidak bisa dicentang). */
    private final class PenampilCentang extends javax.swing.JCheckBox implements javax.swing.table.TableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final JLabel kosong = new JLabel();

        PenampilCentang() {
            setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            kosong.setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int c) {
            Color latar = pilih ? t.getSelectionBackground() : r % 2 == 0 ? Color.WHITE : TemaKhanza.ZEBRA;
            if (r >= KlaimDaftarKerja.this.model.baris.size() || !siapKirim(KlaimDaftarKerja.this.model.baris.get(r))) {
                kosong.setBackground(latar);
                kosong.setToolTipText(null);
                return kosong;
            }
            setSelected(Boolean.TRUE.equals(v));
            setBackground(latar);
            setOpaque(true);
            setToolTipText("Centang untuk dikirim online");
            return this;
        }
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
