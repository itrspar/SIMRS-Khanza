/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package rekammedis;

import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit; 
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import kepegawaian.DlgCariDokter;
import kepegawaian.DlgCariPetugas;
import java.awt.event.ItemEvent;
import rekammedis.MasterCariTemplateLaporanOperasi;

/**
 *
 * @author perpustakaan
 */
public final class RMLaporanOperasiMata extends javax.swing.JDialog {

    private final DefaultTableModel tabMode;
    private Connection koneksi = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private PreparedStatement ps,psoperasi,pspegawai;
    private ResultSet rs;
    private int i = 0, pilihan = 0;
    private DlgCariPetugas petugas = new DlgCariPetugas(null, false);
    private DlgCariDokter dokter = new DlgCariDokter(null, false);
    private String finger = "", finger2 = "";
    private StringBuilder htmlContent;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    /**
     * Creates new form DlgRujuk
     *
     * @param parent
     * @param modal
     */
    public RMLaporanOperasiMata(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8, 1);
        setSize(628, 674);

        // Inisialisasi model tabel
        tabMode = new DefaultTableModel(null, new Object[]{
            "No.Rawat", "No.RM", "Nama Pasien", "Tgl.Lahir", "J.K.", "Tanggal",
            "Kode Dokter Bedah", "Dokter Bedah", "Kode Dokter Anestesi", "Dokter Anestesi",
            "Kode Asisten Bedah", "Asisten Bedah", "Kode Asisten Anestesi", "Nama Asisten",
            "Jenis Operasi", "Jenis Anestesi","Jenis Tindakan","Klasifikasi","Diagnosa Pra Bedah", "Diagnosa Pasca Bedah","VOD","VOS",
            "Tindakan", "Metode Operatif", "Corneal Disease", "Hing Myopia", "Lens Included Glaucoma", "Posterior Synconia", "PXE",
            "Retinal Pathology", "Shallow AC", "Subluxated Lens", "Jam Mulai Operasi", "Jam Selesai Operasi", "Lama Pembedahan","Antibiotik","Jam Pemberian Antibiotik","Jenis Antibiotik",
            "Posisi Pasien", "Jam Mulai Anestesi", "Jam Selesai Anestesi", "Lama Anestesi",
            "Jam Pindah", "Uraian Pembedahan","Nama Implan", "Nomor Seri Implan","Tahun Produksi","Produk Parbik","Keterangan Implan",
            "Komplikasi", "Perdaraan", "Transfusi" , "Dikirim",
            "Jenis Pemeriksaan", "Asal Jaringan", "Keratometri & Biometri", "Intruksi Pasca Operasi", "Catatan"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };

// Mengatur model ke tabel
        tbObat.setModel(tabMode);
        
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Atur lebar kolom
        int[] columnWidths = {
            100,  // No.Rawat
            70,   // No.RM
            180,  // Nama Pasien
            80,   // Tgl.Lahir
            40,   // J.K.
            90,   // Tanggal
            100,  // Kode Dokter Bedah
            150,  // Dokter Bedah
            110,  // Kode Dokter Anestesi
            150,  // Dokter Anestesi
            110,  // Kode Asisten Bedah
            150,  // Asisten Bedah
            110,  // Kode Asisten Anestesi
            150,  // Nama Asisten
            120,  // Jenis Operasi
            100,  // Jenis Anestesi
            120,  // Jenis Tindakan
            100,  // Klasifikasi
            150,  // Diagnosa Pra Bedah
            150,  // Diagnosa Pasca Bedah
            60,   // VOD
            60,   // VOS
            150,  // Tindakan
            150,  // Metode Operatif
            100,  // Corneal Disease
            100,  // Hing Myopia
            130,  // Lens Included Glaucoma
            130,  // Posterior Synconia
            80,   // PXE
            120,  // Retinal Pathology
            100,  // Shallow AC
            120,  // Subluxated Lens
            120,  // Jam Mulai Operasi
            120,  // Jam Selesai Operasi
            100,  // Lama Pembedahan
            80,   // Antibiotik
            120,  // Jam Pemberian Antibiotik
            120,  // Jenis Antibiotik
            100,  // Posisi Pasien
            120,  // Jam Mulai Anestesi
            120,  // Jam Selesai Anestesi
            100,  // Lama Anestesi
            100,  // Jam Pindah
            200,  // Uraian Pembedahan
            150,  // Nama Implan
            120,  // Nomor Seri Implan
            100,  // Tahun Produksi
            120,  // Produk Parbik
            150,  // Keterangan Implan
            100,  // Komplikasi
            80,   // Perdaraan
            80,   // Transfusi
            80,   // Dikirim
            150,  // Jenis Pemeriksaan
            120,  // Asal Jaringan
            180,  // Keratometri & Biometri
            200,  // Intruksi Pasca Operasi
            250   // Catatan
                };

        for (int i = 0; i < columnWidths.length && i < tbObat.getColumnModel().getColumnCount(); i++) {
            tbObat.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

// Menambahkan renderer untuk pewarnaan
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte) 17).getKata(TNoRw));
        Komplikasi.setDocument(new batasInput((byte) 100).getKata(Komplikasi));
        Tindakan.setDocument(new batasInput((byte) 100).getKata(Tindakan));
        TCari.setDocument(new batasInput((int) 100).getKata(TCari));

        // WindowAdapter untuk petugas
        petugas.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (petugas.getTable().getSelectedRow() != -1) {
                    String kd  = petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 0).toString();
                    String nm  = petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 1).toString();
                    switch (pilihan) {
                        case 1:
                            KdAsistenBedah.setText(kd);
                            NmPetugasRuangan.setText(nm);
                            btnPetugasRuangan.requestFocus();
                            break;
                        case 2:
                            KdPenataAnestesi.setText(kd);
                            NmPetugasOK.setText(nm);
                            btnPetugasOK.requestFocus();
                            break;
                    }
                }
            }
        });

        // WindowAdapter untuk dokter
        dokter.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (dokter.getTable().getSelectedRow() != -1) {
                    String kd  = dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(), 0).toString();
                    String nm  = dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(), 1).toString();
                    switch (pilihan) {
                        case 1:
                            KodeDokterBedah.setText(kd);
                            NamaDokterBedah.setText(nm);
                            btnDokterBedah.requestFocus();
                            break;
                        case 2:
                            KodeDokterAnestesi.setText(kd);
                            NamaDokterAnestesi.setText(nm);
                            btnDokterAnestesi.requestFocus();
                            break;
                    }
                }
            }
        });
               
        ChkInput.setSelected(false);
        isForm();
        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"
                + ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"
                + ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"
                + ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"
                + ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"
                + ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnLaporanOperasi = new javax.swing.JMenuItem();
        LoadHTML = new widget.editorpane();
        JK = new widget.TextBox();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnPrint = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel19 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel21 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        scrollInput = new widget.ScrollPane();
        FormInput = new widget.PanelBiasa();
        jLabel4 = new widget.Label();
        TNoRw = new widget.TextBox();
        TPasien = new widget.TextBox();
        TNoRM = new widget.TextBox();
        jLabel16 = new widget.Label();
        jLabel18 = new widget.Label();
        KdAsistenBedah = new widget.TextBox();
        NmPetugasRuangan = new widget.TextBox();
        btnPetugasRuangan = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        Tanggal = new widget.Tanggal();
        Komplikasi = new widget.TextBox();
        jLabel22 = new widget.Label();
        jLabel23 = new widget.Label();
        KodeDokterBedah = new widget.TextBox();
        NamaDokterBedah = new widget.TextBox();
        btnDokterBedah = new widget.Button();
        btnDokterAnestesi = new widget.Button();
        NamaDokterAnestesi = new widget.TextBox();
        KodeDokterAnestesi = new widget.TextBox();
        jLabel24 = new widget.Label();
        jLabel25 = new widget.Label();
        Tindakan = new widget.TextBox();
        jLabel26 = new widget.Label();
        KdPenataAnestesi = new widget.TextBox();
        NmPetugasOK = new widget.TextBox();
        btnPetugasOK = new widget.Button();
        jLabel5 = new widget.Label();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel27 = new widget.Label();
        jLabel53 = new widget.Label();
        JenisOperasi = new widget.ComboBox();
        jLabel66 = new widget.Label();
        DiagnosaPrabedah = new widget.TextBox();
        jLabel67 = new widget.Label();
        jLabel68 = new widget.Label();
        DiagnosaPascabedah = new widget.TextBox();
        jLabel28 = new widget.Label();
        JenisAntibiotik = new widget.TextBox();
        jLabel69 = new widget.Label();
        KetJaringan = new widget.ComboBox();
        Jaringan = new widget.ComboBox();
        jLabel32 = new widget.Label();
        jLabel33 = new widget.Label();
        JumlahPerdarahan = new widget.TextBox();
        jLabel35 = new widget.Label();
        jLabel36 = new widget.Label();
        scrollPane17 = new widget.ScrollPane();
        LaporanOperasi = new widget.TextArea();
        jLabel50 = new widget.Label();
        jLabel37 = new widget.Label();
        jLabel38 = new widget.Label();
        jLabel39 = new widget.Label();
        jLabel40 = new widget.Label();
        PosisiPasien = new widget.TextBox();
        jLabel43 = new widget.Label();
        AsalJaringan = new widget.TextBox();
        TanggalJamSelesaiAnestesi = new widget.Tanggal();
        TanggalJamMulaiAnestesi = new widget.Tanggal();
        TanggalJamPindah = new widget.Tanggal();
        TanggalJamMulaiOperasi = new widget.Tanggal();
        TanggalJamSelesaiOperasi = new widget.Tanggal();
        LamaPembedahan = new widget.TextBox();
        label1 = new widget.Label();
        jLabel34 = new widget.Label();
        JumlahTranfusi = new widget.TextBox();
        jLabel41 = new widget.Label();
        scrollPane18 = new widget.ScrollPane();
        PerawatanPascaOperasi = new widget.TextArea();
        jLabel51 = new widget.Label();
        label2 = new widget.Label();
        DurasiAnastesi = new widget.TextBox();
        scrollPane19 = new widget.ScrollPane();
        KetImplan = new widget.TextArea();
        jLabel52 = new widget.Label();
        jLabel70 = new widget.Label();
        Antibiotik = new widget.ComboBox();
        jLabel44 = new widget.Label();
        TanggalJamAntibiotik = new widget.Tanggal();
        jLabel29 = new widget.Label();
        NmImplan = new widget.TextBox();
        jLabel30 = new widget.Label();
        jLabel31 = new widget.Label();
        SeriImplan = new widget.TextBox();
        jLabel42 = new widget.Label();
        ParbikImplan = new widget.TextBox();
        jLabel45 = new widget.Label();
        ThnImplan = new widget.TextBox();
        JenisAnastesi = new widget.TextBox();
        jLabel54 = new widget.Label();
        JenisTindakan = new widget.ComboBox();
        jLabel55 = new widget.Label();
        Klasifikasi = new widget.ComboBox();
        scrollPane20 = new widget.ScrollPane();
        MetodeOperatif = new widget.TextArea();
        jLabel56 = new widget.Label();
        btnTemplate = new widget.Button();
        jLabel46 = new widget.Label();
        VOD = new widget.TextBox();
        VOS = new widget.TextBox();
        jLabel47 = new widget.Label();
        Subluxated = new widget.CekBox();
        jLabel57 = new widget.Label();
        Corneal = new widget.CekBox();
        Myopia = new widget.CekBox();
        PXE = new widget.CekBox();
        Retinal = new widget.CekBox();
        Glaucoma = new widget.CekBox();
        Synconia = new widget.CekBox();
        Shallow = new widget.CekBox();
        scrollPane21 = new widget.ScrollPane();
        Keratometri = new widget.TextArea();
        jLabel58 = new widget.Label();
        scrollPane22 = new widget.ScrollPane();
        Catatan = new widget.TextArea();
        jLabel59 = new widget.Label();
        jLabel17 = new widget.Label();
        ckbtemplate = new widget.CekBox();
        chkSync = new widget.CekBox();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnLaporanOperasi.setBackground(new java.awt.Color(255, 255, 254));
        MnLaporanOperasi.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnLaporanOperasi.setForeground(new java.awt.Color(50, 50, 50));
        MnLaporanOperasi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnLaporanOperasi.setText("Formulir Laporan Operasi");
        MnLaporanOperasi.setName("MnLaporanOperasi"); // NOI18N
        MnLaporanOperasi.setPreferredSize(new java.awt.Dimension(260, 26));
        MnLaporanOperasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnLaporanOperasiActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnLaporanOperasi);

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

        JK.setHighlighter(null);
        JK.setName("JK"); // NOI18N
        JK.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JKKeyPressed(evt);
            }
        });

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Laporan Operasi Mata ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setPreferredSize(new java.awt.Dimension(462, 643));
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        Scroll.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(452, 200));

        tbObat.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat"); // NOI18N
        tbObat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbObatMouseClicked(evt);
            }
        });
        tbObat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbObatKeyPressed(evt);
            }
        });
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan"); // NOI18N
        BtnSimpan.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSimpanActionPerformed(evt);
            }
        });
        BtnSimpan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnSimpanKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnSimpan);

        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png"))); // NOI18N
        BtnBatal.setMnemonic('B');
        BtnBatal.setText("Baru");
        BtnBatal.setToolTipText("Alt+B");
        BtnBatal.setName("BtnBatal"); // NOI18N
        BtnBatal.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBatalActionPerformed(evt);
            }
        });
        BtnBatal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnBatalKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnBatal);

        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus"); // NOI18N
        BtnHapus.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapusActionPerformed(evt);
            }
        });
        BtnHapus.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnHapusKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnHapus);

        BtnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png"))); // NOI18N
        BtnEdit.setMnemonic('G');
        BtnEdit.setText("Ganti");
        BtnEdit.setToolTipText("Alt+G");
        BtnEdit.setName("BtnEdit"); // NOI18N
        BtnEdit.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnEditActionPerformed(evt);
            }
        });
        BtnEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnEditKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnEdit);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        BtnPrint.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPrintKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass8.add(LCount);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluarActionPerformed(evt);
            }
        });
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel19.setText("Tanggal :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel21);

        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(310, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('3');
        BtnCari.setToolTipText("Alt+3");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnCari);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAllActionPerformed(evt);
            }
        });
        BtnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAllKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnAll);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 300));
        PanelInput.setLayout(new java.awt.BorderLayout(1, 1));

        ChkInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setMnemonic('I');
        ChkInput.setText(".: Input Data");
        ChkInput.setToolTipText("Alt+I");
        ChkInput.setBorderPainted(true);
        ChkInput.setBorderPaintedFlat(true);
        ChkInput.setFocusable(false);
        ChkInput.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ChkInput.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkInput.setName("ChkInput"); // NOI18N
        ChkInput.setPreferredSize(new java.awt.Dimension(192, 20));
        ChkInput.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/143.png"))); // NOI18N
        ChkInput.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/145.png"))); // NOI18N
        ChkInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkInputActionPerformed(evt);
            }
        });
        PanelInput.add(ChkInput, java.awt.BorderLayout.PAGE_END);

        scrollInput.setName("scrollInput"); // NOI18N
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 557));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setBorder(null);
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(10, 1471));
        FormInput.setLayout(null);

        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel4.setText("No.Rawat");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(21, 10, 75, 23);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(79, 10, 141, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        TPasien.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TPasienKeyPressed(evt);
            }
        });
        FormInput.add(TPasien);
        TPasien.setBounds(336, 10, 285, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        TNoRM.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRMKeyPressed(evt);
            }
        });
        FormInput.add(TNoRM);
        TNoRM.setBounds(222, 10, 112, 23);

        jLabel16.setText("Template Laporan Operasi :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(250, 40, 150, 23);

        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel18.setText("Asisten Operator ");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(20, 110, 110, 23);

        KdAsistenBedah.setEditable(false);
        KdAsistenBedah.setHighlighter(null);
        KdAsistenBedah.setName("KdAsistenBedah"); // NOI18N
        FormInput.add(KdAsistenBedah);
        KdAsistenBedah.setBounds(130, 110, 95, 23);

        NmPetugasRuangan.setEditable(false);
        NmPetugasRuangan.setName("NmPetugasRuangan"); // NOI18N
        FormInput.add(NmPetugasRuangan);
        NmPetugasRuangan.setBounds(230, 110, 165, 23);

        btnPetugasRuangan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPetugasRuangan.setMnemonic('2');
        btnPetugasRuangan.setToolTipText("ALt+2");
        btnPetugasRuangan.setName("btnPetugasRuangan"); // NOI18N
        btnPetugasRuangan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPetugasRuanganActionPerformed(evt);
            }
        });
        btnPetugasRuangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnPetugasRuanganKeyPressed(evt);
            }
        });
        FormInput.add(btnPetugasRuangan);
        btnPetugasRuangan.setBounds(400, 110, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(625, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(689, 10, 100, 23);

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025 09:02:01" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(79, 40, 140, 23);

        Komplikasi.setHighlighter(null);
        Komplikasi.setName("Komplikasi"); // NOI18N
        Komplikasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KomplikasiKeyPressed(evt);
            }
        });
        FormInput.add(Komplikasi);
        Komplikasi.setBounds(150, 1110, 630, 23);

        jLabel22.setText("Komplikasi:");
        jLabel22.setName("jLabel22"); // NOI18N
        jLabel22.setPreferredSize(new java.awt.Dimension(42, 30));
        FormInput.add(jLabel22);
        jLabel22.setBounds(40, 1110, 100, 23);

        jLabel23.setText("Dokter Bedah :");
        jLabel23.setName("jLabel23"); // NOI18N
        FormInput.add(jLabel23);
        jLabel23.setBounds(10, 70, 91, 23);

        KodeDokterBedah.setEditable(false);
        KodeDokterBedah.setHighlighter(null);
        KodeDokterBedah.setName("KodeDokterBedah"); // NOI18N
        FormInput.add(KodeDokterBedah);
        KodeDokterBedah.setBounds(110, 70, 97, 23);

        NamaDokterBedah.setEditable(false);
        NamaDokterBedah.setName("NamaDokterBedah"); // NOI18N
        FormInput.add(NamaDokterBedah);
        NamaDokterBedah.setBounds(210, 70, 175, 23);

        btnDokterBedah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDokterBedah.setMnemonic('2');
        btnDokterBedah.setToolTipText("ALt+2");
        btnDokterBedah.setName("btnDokterBedah"); // NOI18N
        btnDokterBedah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDokterBedahActionPerformed(evt);
            }
        });
        btnDokterBedah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnDokterBedahKeyPressed(evt);
            }
        });
        FormInput.add(btnDokterBedah);
        btnDokterBedah.setBounds(390, 70, 28, 23);

        btnDokterAnestesi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDokterAnestesi.setMnemonic('2');
        btnDokterAnestesi.setToolTipText("ALt+2");
        btnDokterAnestesi.setName("btnDokterAnestesi"); // NOI18N
        btnDokterAnestesi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDokterAnestesiActionPerformed(evt);
            }
        });
        btnDokterAnestesi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnDokterAnestesiKeyPressed(evt);
            }
        });
        FormInput.add(btnDokterAnestesi);
        btnDokterAnestesi.setBounds(800, 70, 28, 23);

        NamaDokterAnestesi.setEditable(false);
        NamaDokterAnestesi.setName("NamaDokterAnestesi"); // NOI18N
        FormInput.add(NamaDokterAnestesi);
        NamaDokterAnestesi.setBounds(620, 70, 175, 23);

        KodeDokterAnestesi.setEditable(false);
        KodeDokterAnestesi.setHighlighter(null);
        KodeDokterAnestesi.setName("KodeDokterAnestesi"); // NOI18N
        FormInput.add(KodeDokterAnestesi);
        KodeDokterAnestesi.setBounds(520, 70, 90, 23);

        jLabel24.setText("Dokter Anestesi :");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(420, 70, 91, 23);

        jLabel25.setText("Tindakan :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(70, 320, 70, 23);

        Tindakan.setHighlighter(null);
        Tindakan.setName("Tindakan"); // NOI18N
        Tindakan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TindakanKeyPressed(evt);
            }
        });
        FormInput.add(Tindakan);
        Tindakan.setBounds(150, 320, 630, 23);

        jLabel26.setText("Penata Anastesi :");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(430, 110, 90, 23);

        KdPenataAnestesi.setEditable(false);
        KdPenataAnestesi.setHighlighter(null);
        KdPenataAnestesi.setName("KdPenataAnestesi"); // NOI18N
        FormInput.add(KdPenataAnestesi);
        KdPenataAnestesi.setBounds(530, 110, 95, 23);

        NmPetugasOK.setEditable(false);
        NmPetugasOK.setName("NmPetugasOK"); // NOI18N
        FormInput.add(NmPetugasOK);
        NmPetugasOK.setBounds(630, 110, 165, 23);

        btnPetugasOK.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPetugasOK.setMnemonic('2');
        btnPetugasOK.setToolTipText("ALt+2");
        btnPetugasOK.setName("btnPetugasOK"); // NOI18N
        btnPetugasOK.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPetugasOKActionPerformed(evt);
            }
        });
        btnPetugasOK.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnPetugasOKKeyPressed(evt);
            }
        });
        FormInput.add(btnPetugasOK);
        btnPetugasOK.setBounds(800, 110, 28, 23);

        jLabel5.setText(":");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(0, 10, 75, 23);

        jSeparator1.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator1.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator1.setName("jSeparator1"); // NOI18N
        FormInput.add(jSeparator1);
        jSeparator1.setBounds(20, 100, 810, 1);

        jSeparator2.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator2.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator2.setName("jSeparator2"); // NOI18N
        FormInput.add(jSeparator2);
        jSeparator2.setBounds(20, 100, 810, 1);

        jLabel27.setText(":");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(20, 110, 100, 23);

        jLabel53.setText("Jenis Operasi :");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(0, 140, 140, 23);

        JenisOperasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kecil", "Sedang", "Besar", "Khusus", "Bersih", "Bersih tercemar", "Tercemar", "Kotor", "Elektive", "Emergency" }));
        JenisOperasi.setName("JenisOperasi"); // NOI18N
        JenisOperasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JenisOperasiKeyPressed(evt);
            }
        });
        FormInput.add(JenisOperasi);
        JenisOperasi.setBounds(150, 140, 170, 23);

        jLabel66.setText("Diagnosa Pra Bedah :");
        jLabel66.setName("jLabel66"); // NOI18N
        FormInput.add(jLabel66);
        jLabel66.setBounds(0, 200, 140, 23);

        DiagnosaPrabedah.setHighlighter(null);
        DiagnosaPrabedah.setName("DiagnosaPrabedah"); // NOI18N
        DiagnosaPrabedah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaPrabedahKeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaPrabedah);
        DiagnosaPrabedah.setBounds(150, 200, 630, 23);

        jLabel67.setText("Jenis Anastesi :");
        jLabel67.setName("jLabel67"); // NOI18N
        FormInput.add(jLabel67);
        jLabel67.setBounds(330, 140, 90, 23);

        jLabel68.setText("Diagnosa Pasca Bedah :");
        jLabel68.setName("jLabel68"); // NOI18N
        FormInput.add(jLabel68);
        jLabel68.setBounds(0, 230, 140, 23);

        DiagnosaPascabedah.setHighlighter(null);
        DiagnosaPascabedah.setName("DiagnosaPascabedah"); // NOI18N
        DiagnosaPascabedah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaPascabedahKeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaPascabedah);
        DiagnosaPascabedah.setBounds(150, 230, 630, 23);

        jLabel28.setText("Jenis :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(150, 550, 40, 23);

        JenisAntibiotik.setHighlighter(null);
        JenisAntibiotik.setName("JenisAntibiotik"); // NOI18N
        JenisAntibiotik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JenisAntibiotikKeyPressed(evt);
            }
        });
        FormInput.add(JenisAntibiotik);
        JenisAntibiotik.setBounds(200, 550, 580, 23);

        jLabel69.setText("Jaringan DiKirim :");
        jLabel69.setName("jLabel69"); // NOI18N
        FormInput.add(jLabel69);
        jLabel69.setBounds(0, 1170, 140, 23);

        KetJaringan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Ya", "Tidak" }));
        KetJaringan.setName("KetJaringan"); // NOI18N
        KetJaringan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KetJaringanKeyPressed(evt);
            }
        });
        FormInput.add(KetJaringan);
        KetJaringan.setBounds(150, 1170, 130, 23);

        Jaringan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "PA", "Kultur" }));
        Jaringan.setName("Jaringan"); // NOI18N
        Jaringan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JaringanKeyPressed(evt);
            }
        });
        FormInput.add(Jaringan);
        Jaringan.setBounds(290, 1170, 130, 23);

        jLabel32.setText("ml");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(220, 1140, 14, 23);

        jLabel33.setText("Perdarahan :");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(60, 1140, 80, 23);

        JumlahPerdarahan.setHighlighter(null);
        JumlahPerdarahan.setName("JumlahPerdarahan"); // NOI18N
        JumlahPerdarahan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JumlahPerdarahanKeyPressed(evt);
            }
        });
        FormInput.add(JumlahPerdarahan);
        JumlahPerdarahan.setBounds(150, 1140, 60, 23);

        jLabel35.setText("Jam Mulai Operasi :");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(40, 490, 110, 23);

        jLabel36.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel36.setText("Jam Selesai Operasi :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(310, 490, 120, 23);

        scrollPane17.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane17.setName("scrollPane17"); // NOI18N

        LaporanOperasi.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        LaporanOperasi.setColumns(20);
        LaporanOperasi.setRows(5);
        LaporanOperasi.setName("LaporanOperasi"); // NOI18N
        LaporanOperasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                LaporanOperasiKeyPressed(evt);
            }
        });
        scrollPane17.setViewportView(LaporanOperasi);

        FormInput.add(scrollPane17);
        scrollPane17.setBounds(150, 670, 630, 230);

        jLabel50.setText("Uraian Pembedahan :");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(0, 670, 140, 23);

        jLabel37.setText("Jam Mulai Anastesi :");
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(30, 610, 110, 23);

        jLabel38.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel38.setText("Jam Selesai Anastesi :");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(300, 610, 120, 23);

        jLabel39.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel39.setText("Jam Pindah : ");
        jLabel39.setName("jLabel39"); // NOI18N
        FormInput.add(jLabel39);
        jLabel39.setBounds(50, 640, 120, 23);

        jLabel40.setText("Posisi Pasien:");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(20, 580, 120, 23);

        PosisiPasien.setHighlighter(null);
        PosisiPasien.setName("PosisiPasien"); // NOI18N
        PosisiPasien.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PosisiPasienKeyPressed(evt);
            }
        });
        FormInput.add(PosisiPasien);
        PosisiPasien.setBounds(150, 580, 630, 23);

        jLabel43.setText("Asal Jaringan:");
        jLabel43.setName("jLabel43"); // NOI18N
        jLabel43.setPreferredSize(new java.awt.Dimension(42, 30));
        FormInput.add(jLabel43);
        jLabel43.setBounds(430, 1170, 100, 23);

        AsalJaringan.setHighlighter(null);
        AsalJaringan.setName("AsalJaringan"); // NOI18N
        AsalJaringan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AsalJaringanKeyPressed(evt);
            }
        });
        FormInput.add(AsalJaringan);
        AsalJaringan.setBounds(540, 1170, 240, 23);

        TanggalJamSelesaiAnestesi.setForeground(new java.awt.Color(50, 70, 50));
        TanggalJamSelesaiAnestesi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025 09:02:03" }));
        TanggalJamSelesaiAnestesi.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        TanggalJamSelesaiAnestesi.setName("TanggalJamSelesaiAnestesi"); // NOI18N
        TanggalJamSelesaiAnestesi.setOpaque(false);
        TanggalJamSelesaiAnestesi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalJamSelesaiAnestesiKeyPressed(evt);
            }
        });
        FormInput.add(TanggalJamSelesaiAnestesi);
        TanggalJamSelesaiAnestesi.setBounds(420, 610, 140, 23);
        TanggalJamSelesaiAnestesi.addPropertyChangeListener(evt -> {
            hitungDurasiAnestesi();
        });

        TanggalJamMulaiAnestesi.setForeground(new java.awt.Color(50, 70, 50));
        TanggalJamMulaiAnestesi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025 09:02:03" }));
        TanggalJamMulaiAnestesi.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        TanggalJamMulaiAnestesi.setName("TanggalJamMulaiAnestesi"); // NOI18N
        TanggalJamMulaiAnestesi.setOpaque(false);
        TanggalJamMulaiAnestesi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalJamMulaiAnestesiKeyPressed(evt);
            }
        });
        FormInput.add(TanggalJamMulaiAnestesi);
        TanggalJamMulaiAnestesi.setBounds(150, 610, 140, 23);
        TanggalJamMulaiAnestesi.addPropertyChangeListener(evt -> {
            hitungDurasiAnestesi();
        });

        TanggalJamPindah.setForeground(new java.awt.Color(50, 70, 50));
        TanggalJamPindah.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025 09:02:03" }));
        TanggalJamPindah.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        TanggalJamPindah.setName("TanggalJamPindah"); // NOI18N
        TanggalJamPindah.setOpaque(false);
        TanggalJamPindah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalJamPindahKeyPressed(evt);
            }
        });
        FormInput.add(TanggalJamPindah);
        TanggalJamPindah.setBounds(150, 640, 140, 23);

        TanggalJamMulaiOperasi.setForeground(new java.awt.Color(50, 70, 50));
        TanggalJamMulaiOperasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025 09:02:04" }));
        TanggalJamMulaiOperasi.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        TanggalJamMulaiOperasi.setName("TanggalJamMulaiOperasi"); // NOI18N
        TanggalJamMulaiOperasi.setOpaque(false);
        TanggalJamMulaiOperasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalJamMulaiOperasiKeyPressed(evt);
            }
        });
        FormInput.add(TanggalJamMulaiOperasi);
        TanggalJamMulaiOperasi.setBounds(160, 490, 140, 23);
        TanggalJamMulaiOperasi.addPropertyChangeListener(evt -> {
            hitungDurasiOperasi();
        });

        TanggalJamSelesaiOperasi.setForeground(new java.awt.Color(50, 70, 50));
        TanggalJamSelesaiOperasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025 09:02:04" }));
        TanggalJamSelesaiOperasi.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        TanggalJamSelesaiOperasi.setName("TanggalJamSelesaiOperasi"); // NOI18N
        TanggalJamSelesaiOperasi.setOpaque(false);
        TanggalJamSelesaiOperasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalJamSelesaiOperasiKeyPressed(evt);
            }
        });
        FormInput.add(TanggalJamSelesaiOperasi);
        TanggalJamSelesaiOperasi.setBounds(430, 490, 140, 23);
        TanggalJamSelesaiOperasi.addPropertyChangeListener(evt -> {
            hitungDurasiOperasi();
        });

        LamaPembedahan.setName("LamaPembedahan"); // NOI18N
        LamaPembedahan.setEditable(false);
        FormInput.add(LamaPembedahan);
        LamaPembedahan.setBounds(670, 490, 110, 23);

        label1.setText("Lama Operasi :");
        label1.setName("label1"); // NOI18N
        FormInput.add(label1);
        label1.setBounds(560, 490, 100, 16);

        jLabel34.setText("Transfusi :");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(290, 1140, 80, 23);

        JumlahTranfusi.setHighlighter(null);
        JumlahTranfusi.setName("JumlahTranfusi"); // NOI18N
        JumlahTranfusi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JumlahTranfusiKeyPressed(evt);
            }
        });
        FormInput.add(JumlahTranfusi);
        JumlahTranfusi.setBounds(380, 1140, 60, 23);

        jLabel41.setText("ml");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(450, 1140, 14, 23);

        scrollPane18.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane18.setName("scrollPane18"); // NOI18N

        PerawatanPascaOperasi.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        PerawatanPascaOperasi.setColumns(20);
        PerawatanPascaOperasi.setRows(5);
        PerawatanPascaOperasi.setName("PerawatanPascaOperasi"); // NOI18N
        PerawatanPascaOperasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PerawatanPascaOperasiKeyPressed(evt);
            }
        });
        scrollPane18.setViewportView(PerawatanPascaOperasi);

        FormInput.add(scrollPane18);
        scrollPane18.setBounds(150, 1290, 630, 80);

        jLabel51.setText("Instruksi Pasca Operasi :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(0, 1290, 140, 16);

        label2.setText("Lama Anastesi :");
        label2.setName("label2"); // NOI18N
        FormInput.add(label2);
        label2.setBounds(560, 610, 100, 16);

        DurasiAnastesi.setName("DurasiAnastesi"); // NOI18N
        LamaPembedahan.setEditable(false);
        FormInput.add(DurasiAnastesi);
        DurasiAnastesi.setBounds(670, 610, 110, 23);

        scrollPane19.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane19.setName("scrollPane19"); // NOI18N

        KetImplan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        KetImplan.setColumns(20);
        KetImplan.setRows(5);
        KetImplan.setName("KetImplan"); // NOI18N
        KetImplan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KetImplanKeyPressed(evt);
            }
        });
        scrollPane19.setViewportView(KetImplan);

        FormInput.add(scrollPane19);
        scrollPane19.setBounds(240, 1020, 540, 80);

        jLabel52.setText(" Keterangan Implan :");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(100, 1020, 130, 16);

        jLabel70.setText("Antibiotik Pra Operasi :");
        jLabel70.setName("jLabel70"); // NOI18N
        FormInput.add(jLabel70);
        jLabel70.setBounds(10, 520, 140, 23);

        Antibiotik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Ya", "Tidak" }));
        Antibiotik.setName("Antibiotik"); // NOI18N
        Antibiotik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AntibiotikKeyPressed(evt);
            }
        });
        FormInput.add(Antibiotik);
        Antibiotik.setBounds(160, 520, 130, 23);

        jLabel44.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel44.setText("Jam Pemberian :");
        jLabel44.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(330, 520, 100, 23);

        TanggalJamAntibiotik.setForeground(new java.awt.Color(50, 70, 50));
        TanggalJamAntibiotik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-12-2025 09:02:04" }));
        TanggalJamAntibiotik.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        TanggalJamAntibiotik.setName("TanggalJamAntibiotik"); // NOI18N
        TanggalJamAntibiotik.setOpaque(false);
        TanggalJamAntibiotik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalJamAntibiotikKeyPressed(evt);
            }
        });
        FormInput.add(TanggalJamAntibiotik);
        TanggalJamAntibiotik.setBounds(430, 520, 140, 23);

        jLabel29.setText("Nama Implan :");
        jLabel29.setName("jLabel29"); // NOI18N
        jLabel29.setPreferredSize(new java.awt.Dimension(42, 30));
        FormInput.add(jLabel29);
        jLabel29.setBounds(130, 930, 100, 23);

        NmImplan.setHighlighter(null);
        NmImplan.setName("NmImplan"); // NOI18N
        NmImplan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NmImplanKeyPressed(evt);
            }
        });
        FormInput.add(NmImplan);
        NmImplan.setBounds(240, 930, 540, 23);

        jLabel30.setText("Implan :");
        jLabel30.setName("jLabel30"); // NOI18N
        jLabel30.setPreferredSize(new java.awt.Dimension(42, 30));
        FormInput.add(jLabel30);
        jLabel30.setBounds(40, 930, 100, 23);

        jLabel31.setText("Nomor seri :");
        jLabel31.setName("jLabel31"); // NOI18N
        jLabel31.setPreferredSize(new java.awt.Dimension(42, 30));
        FormInput.add(jLabel31);
        jLabel31.setBounds(130, 960, 100, 23);

        SeriImplan.setHighlighter(null);
        SeriImplan.setName("SeriImplan"); // NOI18N
        SeriImplan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SeriImplanKeyPressed(evt);
            }
        });
        FormInput.add(SeriImplan);
        SeriImplan.setBounds(240, 960, 220, 23);

        jLabel42.setText("Produk Parbik :");
        jLabel42.setName("jLabel42"); // NOI18N
        jLabel42.setPreferredSize(new java.awt.Dimension(42, 30));
        FormInput.add(jLabel42);
        jLabel42.setBounds(130, 990, 100, 23);

        ParbikImplan.setHighlighter(null);
        ParbikImplan.setName("ParbikImplan"); // NOI18N
        ParbikImplan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ParbikImplanKeyPressed(evt);
            }
        });
        FormInput.add(ParbikImplan);
        ParbikImplan.setBounds(240, 990, 540, 23);

        jLabel45.setText("Tahun Produksi :");
        jLabel45.setName("jLabel45"); // NOI18N
        jLabel45.setPreferredSize(new java.awt.Dimension(42, 30));
        FormInput.add(jLabel45);
        jLabel45.setBounds(460, 960, 100, 23);

        ThnImplan.setHighlighter(null);
        ThnImplan.setName("ThnImplan"); // NOI18N
        ThnImplan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ThnImplanKeyPressed(evt);
            }
        });
        FormInput.add(ThnImplan);
        ThnImplan.setBounds(570, 960, 210, 23);

        JenisAnastesi.setName("JenisAnastesi"); // NOI18N
        FormInput.add(JenisAnastesi);
        JenisAnastesi.setBounds(430, 140, 350, 26);

        jLabel54.setText("Jenis Tindakan :");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(0, 170, 140, 23);

        JenisTindakan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Cito", "Emergency", "Elektive", "Poliklinik", "ODC", " " }));
        JenisTindakan.setName("JenisTindakan"); // NOI18N
        JenisTindakan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JenisTindakanKeyPressed(evt);
            }
        });
        FormInput.add(JenisTindakan);
        JenisTindakan.setBounds(150, 170, 170, 23);

        jLabel55.setText("Klasifikasi :");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(330, 170, 90, 23);

        Klasifikasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kecil", "Sedang", "Besar", "Khusus", "Canggih" }));
        Klasifikasi.setName("Klasifikasi"); // NOI18N
        Klasifikasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KlasifikasiKeyPressed(evt);
            }
        });
        FormInput.add(Klasifikasi);
        Klasifikasi.setBounds(430, 170, 170, 23);

        scrollPane20.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane20.setName("scrollPane20"); // NOI18N

        MetodeOperatif.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        MetodeOperatif.setColumns(20);
        MetodeOperatif.setRows(5);
        MetodeOperatif.setName("MetodeOperatif"); // NOI18N
        MetodeOperatif.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MetodeOperatifKeyPressed(evt);
            }
        });
        scrollPane20.setViewportView(MetodeOperatif);

        FormInput.add(scrollPane20);
        scrollPane20.setBounds(150, 350, 630, 80);

        jLabel56.setText("Kondisi Mata :");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(0, 440, 140, 16);

        btnTemplate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnTemplate.setMnemonic('2');
        btnTemplate.setToolTipText("Alt+2");
        btnTemplate.setName("btnTemplate"); // NOI18N
        btnTemplate.setPreferredSize(new java.awt.Dimension(28, 23));
        btnTemplate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTemplateActionPerformed(evt);
            }
        });
        FormInput.add(btnTemplate);
        btnTemplate.setBounds(400, 40, 28, 23);

        jLabel46.setText("VOD :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(70, 260, 70, 23);

        VOD.setHighlighter(null);
        VOD.setName("VOD"); // NOI18N
        VOD.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VODKeyPressed(evt);
            }
        });
        FormInput.add(VOD);
        VOD.setBounds(150, 260, 630, 23);

        VOS.setHighlighter(null);
        VOS.setName("VOS"); // NOI18N
        VOS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VOSKeyPressed(evt);
            }
        });
        FormInput.add(VOS);
        VOS.setBounds(150, 290, 630, 23);

        jLabel47.setText("VOS :");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(70, 290, 70, 23);

        Subluxated.setText("Subluxated Lens");
        Subluxated.setName("Subluxated"); // NOI18N
        Subluxated.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SubluxatedActionPerformed(evt);
            }
        });
        FormInput.add(Subluxated);
        Subluxated.setBounds(630, 460, 150, 18);

        jLabel57.setText("Metode Operatif :");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(0, 350, 140, 16);

        Corneal.setText("Corneal Disease");
        Corneal.setName("Corneal"); // NOI18N
        Corneal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CornealActionPerformed(evt);
            }
        });
        FormInput.add(Corneal);
        Corneal.setBounds(150, 440, 150, 18);

        Myopia.setText("Hing Myopia");
        Myopia.setName("Myopia"); // NOI18N
        Myopia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MyopiaActionPerformed(evt);
            }
        });
        FormInput.add(Myopia);
        Myopia.setBounds(150, 460, 150, 18);

        PXE.setText("PXE");
        PXE.setName("PXE"); // NOI18N
        PXE.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PXEActionPerformed(evt);
            }
        });
        FormInput.add(PXE);
        PXE.setBounds(470, 440, 150, 18);

        Retinal.setText("Retinal pathology");
        Retinal.setName("Retinal"); // NOI18N
        Retinal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RetinalActionPerformed(evt);
            }
        });
        FormInput.add(Retinal);
        Retinal.setBounds(470, 460, 150, 18);

        Glaucoma.setText("Lens included glaucoma");
        Glaucoma.setName("Glaucoma"); // NOI18N
        Glaucoma.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                GlaucomaActionPerformed(evt);
            }
        });
        FormInput.add(Glaucoma);
        Glaucoma.setBounds(310, 440, 150, 18);

        Synconia.setText("Posterior Synconia");
        Synconia.setName("Synconia"); // NOI18N
        Synconia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SynconiaActionPerformed(evt);
            }
        });
        FormInput.add(Synconia);
        Synconia.setBounds(310, 460, 150, 18);

        Shallow.setText("Shallow AC");
        Shallow.setName("Shallow"); // NOI18N
        Shallow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ShallowActionPerformed(evt);
            }
        });
        FormInput.add(Shallow);
        Shallow.setBounds(630, 440, 150, 18);

        scrollPane21.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane21.setName("scrollPane21"); // NOI18N

        Keratometri.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Keratometri.setColumns(20);
        Keratometri.setRows(5);
        Keratometri.setName("Keratometri"); // NOI18N
        Keratometri.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeratometriKeyPressed(evt);
            }
        });
        scrollPane21.setViewportView(Keratometri);

        FormInput.add(scrollPane21);
        scrollPane21.setBounds(150, 1200, 630, 80);

        jLabel58.setText("Keratometri & Biometri :");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(0, 1200, 140, 16);

        scrollPane22.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane22.setName("scrollPane22"); // NOI18N

        Catatan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Catatan.setColumns(20);
        Catatan.setRows(5);
        Catatan.setName("Catatan"); // NOI18N
        Catatan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CatatanKeyPressed(evt);
            }
        });
        scrollPane22.setViewportView(Catatan);

        FormInput.add(scrollPane22);
        scrollPane22.setBounds(150, 1380, 630, 80);

        jLabel59.setText("Catatan :");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(0, 1380, 140, 16);

        jLabel17.setText("Tanggal :");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel17);
        jLabel17.setBounds(0, 40, 75, 23);

        ckbtemplate.setText("Simpan sebagai template laporan operasi");
        ckbtemplate.setName("ckbtemplate"); // NOI18N
        FormInput.add(ckbtemplate);
        ckbtemplate.setBounds(150, 900, 260, 18);

        chkSync.setText("Sycn Jam dan tanggal");
        chkSync.setName("chkSync"); // NOI18N
        chkSync.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSyncActionPerformed(evt);
            }
        });
        FormInput.add(chkSync);
        chkSync.setBounds(790, 490, 134, 18);

        scrollInput.setViewportView(FormInput);

        PanelInput.add(scrollInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents
   
    private void hitungDurasiOperasi() {
        Date mulai = TanggalJamMulaiOperasi.getDate();
        Date selesai = TanggalJamSelesaiOperasi.getDate();

        if (mulai != null && selesai != null && !selesai.before(mulai)) {
            long durasiMillis = selesai.getTime() - mulai.getTime();
            LamaPembedahan.setText(formatDurasi(durasiMillis));
        } else {
            LamaPembedahan.setText("");
        }
    }

    private void hitungDurasiAnestesi() {
        Date mulai = TanggalJamMulaiAnestesi.getDate();
        Date selesai = TanggalJamSelesaiAnestesi.getDate();

        if (mulai != null && selesai != null && !selesai.before(mulai)) {
            long durasiMillis = selesai.getTime() - mulai.getTime();
            DurasiAnastesi.setText(formatDurasi(durasiMillis));
        } else {
            DurasiAnastesi.setText("");
        }
    }

    private String formatDurasi(long millis) {
        long totalSeconds = millis / 1000;
        long jam = totalSeconds / 3600;
        long menit = (totalSeconds % 3600) / 60;
        long detik = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", jam, menit, detik);
    }

    
    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if (TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")) {
            Valid.textKosong(TNoRw, "pasien");
        } else if (KodeDokterBedah.getText().trim().equals("") || NamaDokterBedah.getText().trim().equals("")) {
            Valid.textKosong(btnDokterBedah, "Dokter Bedah");
        } else if (KodeDokterAnestesi.getText().trim().equals("") || NamaDokterAnestesi.getText().trim().equals("")) {
            Valid.textKosong(KodeDokterAnestesi, "Dokter Anestesi");
        } else if (KdAsistenBedah.getText().trim().equals("") || NmPetugasRuangan.getText().trim().equals("")) {
            Valid.textKosong(KodeDokterAnestesi, "Asisten Bedah");
        } else if (KdPenataAnestesi.getText().trim().equals("") || NmPetugasOK.getText().trim().equals("")) {
            Valid.textKosong(KodeDokterAnestesi, "Penata Anestesi");
        } else {
            if (Sequel.menyimpantf("laporan_operasi_mata_casemix", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", "Data", 50, new String[]{
                TNoRw.getText(), Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Tanggal.getSelectedItem().toString().substring(11, 19), KodeDokterBedah.getText(),
                KodeDokterAnestesi.getText(), KdAsistenBedah.getText(), KdPenataAnestesi.getText(), JenisOperasi.getSelectedItem().toString(), JenisAnastesi.getText(), JenisTindakan.getSelectedItem().toString(), Klasifikasi.getSelectedItem().toString(),
                DiagnosaPrabedah.getText(), DiagnosaPascabedah.getText(), VOD.getText(), VOS.getText(), Tindakan.getText(), MetodeOperatif.getText(), Corneal.isSelected() ? "1" : "0", Myopia.isSelected() ? "1" : "0", Glaucoma.isSelected() ? "1" : "0",
                Synconia.isSelected() ? "1" : "0", PXE.isSelected() ? "1" : "0", Retinal.isSelected() ? "1" : "0", Shallow.isSelected() ? "1" : "0", Subluxated.isSelected() ? "1" : "0",
                Valid.SetTgl(TanggalJamMulaiOperasi.getSelectedItem() + "") + " " + TanggalJamMulaiOperasi.getSelectedItem().toString().substring(11, 19),
                Valid.SetTgl(TanggalJamSelesaiOperasi.getSelectedItem() + "") + " " + TanggalJamSelesaiOperasi.getSelectedItem().toString().substring(11, 19),
                LamaPembedahan.getText(), Antibiotik.getSelectedItem().toString(),Valid.SetTgl(TanggalJamAntibiotik.getSelectedItem() + "") + " " + TanggalJamAntibiotik.getSelectedItem().toString().substring(11, 19),
                JenisAntibiotik.getText(), PosisiPasien.getText(), Valid.SetTgl(TanggalJamMulaiAnestesi.getSelectedItem() + "") + " " + TanggalJamMulaiAnestesi.getSelectedItem().toString().substring(11, 19),
                Valid.SetTgl(TanggalJamSelesaiAnestesi.getSelectedItem() + "") + " " + TanggalJamSelesaiAnestesi.getSelectedItem().toString().substring(11, 19), DurasiAnastesi.getText(),
                Valid.SetTgl(TanggalJamPindah.getSelectedItem() + "") + " " + TanggalJamPindah.getSelectedItem().toString().substring(11, 19),
                LaporanOperasi.getText(), NmImplan.getText(), SeriImplan.getText(), ThnImplan.getText(), ParbikImplan.getText(), KetImplan.getText(),
                Komplikasi.getText(), JumlahPerdarahan.getText(), JumlahTranfusi.getText(),
                KetJaringan.getSelectedItem().toString(), Jaringan.getSelectedItem().toString(), AsalJaringan.getText(), Keratometri.getText(), PerawatanPascaOperasi.getText(),Catatan.getText()
            }) == true) {
                tabMode.addRow(new String[]{
                    TNoRw.getText(), TNoRM.getText(), TPasien.getText(), TglLahir.getText(), JK.getText(), Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Tanggal.getSelectedItem().toString().substring(11, 19), KodeDokterBedah.getText(), NamaDokterBedah.getText(),
                    KodeDokterAnestesi.getText(), NamaDokterAnestesi.getText(), KdAsistenBedah.getText(), NmPetugasRuangan.getText(), KdPenataAnestesi.getText(), NmPetugasOK.getText(), JenisOperasi.getSelectedItem().toString(), JenisAnastesi.getText(), JenisTindakan.getSelectedItem().toString(), Klasifikasi.getSelectedItem().toString(),
                    DiagnosaPrabedah.getText(), DiagnosaPascabedah.getText(), VOD.getText(), VOS.getText(), Tindakan.getText(), MetodeOperatif.getText(), Corneal.isSelected() ? "Ya" : "Tidak", Myopia.isSelected() ? "Ya" : "Tidak", Glaucoma.isSelected() ? "Ya" : "Tidak",
                    Synconia.isSelected() ? "Ya" : "Tidak", PXE.isSelected() ? "Ya" : "Tidak", Retinal.isSelected() ? "Ya" : "Tidak", Shallow.isSelected() ? "Ya" : "Tidak", Subluxated.isSelected() ? "Ya" : "Tidak",
                    Valid.SetTgl(TanggalJamMulaiOperasi.getSelectedItem() + "") + " " + TanggalJamMulaiOperasi.getSelectedItem().toString().substring(11, 19),
                    Valid.SetTgl(TanggalJamSelesaiOperasi.getSelectedItem() + "") + " " + TanggalJamSelesaiOperasi.getSelectedItem().toString().substring(11, 19),
                    LamaPembedahan.getText(), Antibiotik.getSelectedItem().toString(),Valid.SetTgl(TanggalJamAntibiotik.getSelectedItem() + "") + " " + TanggalJamAntibiotik.getSelectedItem().toString().substring(11, 19),
                    JenisAntibiotik.getText(), PosisiPasien.getText(), Valid.SetTgl(TanggalJamMulaiAnestesi.getSelectedItem() + "") + " " + TanggalJamMulaiAnestesi.getSelectedItem().toString().substring(11, 19),
                    Valid.SetTgl(TanggalJamSelesaiAnestesi.getSelectedItem() + "") + " " + TanggalJamSelesaiAnestesi.getSelectedItem().toString().substring(11, 19), DurasiAnastesi.getText(),
                    Valid.SetTgl(TanggalJamPindah.getSelectedItem() + "") + " " + TanggalJamPindah.getSelectedItem().toString().substring(11, 19),
                    LaporanOperasi.getText(), NmImplan.getText(), SeriImplan.getText(), ThnImplan.getText(), ParbikImplan.getText(), KetImplan.getText(),
                    Komplikasi.getText(), JumlahPerdarahan.getText(), JumlahTranfusi.getText(),
                    KetJaringan.getSelectedItem().toString(), Jaringan.getSelectedItem().toString(), AsalJaringan.getText(), Keratometri.getText(), PerawatanPascaOperasi.getText(),Catatan.getText()
                });
                JOptionPane.showMessageDialog(null, "Laporan Berhasil DiSimpan..!!");
                LCount.setText("" + tabMode.getRowCount());
                if (ckbtemplate.isSelected()) {
                    simpanSebagaiTemplate();
                }
                emptTeks();
                runBackground(() ->tampil());
            }
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void simpanSebagaiTemplate() {
        try {
            // Ambil nilai 
            String dxpra = DiagnosaPrabedah.getText(); 
            String dxpasca = DiagnosaPascabedah.getText();         
            String asal = AsalJaringan.getText(); 
            String ket = KetJaringan.getSelectedItem().toString(); 
            String materi = LaporanOperasi.getText(); 

            // Validasi input tidak boleh kosong
            if(dxpra.trim().isEmpty() || dxpasca.trim().isEmpty() || asal.trim().isEmpty() || 
               ket.trim().isEmpty() || materi.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Semua field harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Minta nama operasi untuk template
            String namaTemplate = JOptionPane.showInputDialog(null, "Masukkan nama operasi untuk template:", "Nama Template", JOptionPane.QUESTION_MESSAGE);
            if(namaTemplate == null || namaTemplate.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Nama template operasi harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Generate kode baru untuk template (format O0001)
            String lastKode = Sequel.cariString("SELECT no_template FROM template_laporan_operasi WHERE no_template LIKE 'O%' ORDER BY LENGTH(no_template), no_template DESC LIMIT 1");
            int angka = 1;
            if (lastKode != null && !lastKode.isEmpty()) {
                try {
                    angka = Integer.parseInt(lastKode.substring(1)) + 1; // Ambil angka setelah 'O'
                } catch (NumberFormatException ex) {
                    angka = 1; // fallback jika parsing gagal
                }
            }
            String newKode = "O" + String.format("%04d", angka); // Format O0001

            // Simpan ke database
            boolean isSaved = Sequel.menyimpantf("template_laporan_operasi","?,?,?,?,?,?,?","No.Template",7,new String[]{
                newKode,
                namaTemplate,
                dxpra,
                dxpasca,
                asal,
                ket,
                materi
            });

            if(isSaved) {
                JOptionPane.showMessageDialog(null, "Template berhasil disimpan dengan kode: " + newKode, "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Gagal menyimpan template!", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch(Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal menyimpan template: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnSimpanActionPerformed(null);
        } else {
            Valid.pindah(evt, btnPetugasOK, BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        ChkInput.setSelected(true);
        isForm();
        emptTeks();
}//GEN-LAST:event_BtnBatalActionPerformed

    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBatalKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            emptTeks();
        } else {
            Valid.pindah(evt, BtnSimpan, BtnHapus);
        }
}//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        if (tbObat.getSelectedRow() > -1) {
            if (akses.getkode().equals("Admin Utama")) {
                hapus();
            } else {
                if (akses.getkode().equals(tbObat.getValueAt(tbObat.getSelectedRow(), 31).toString()) || akses.getkode().equals(tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString())) {
                    hapus();
                } else {
                    JOptionPane.showMessageDialog(null, "Harus salah satu petugas sesuai user login..!!");
                }
            }
        } else {
            JOptionPane.showMessageDialog(rootPane, "Silahkan anda pilih data terlebih dahulu..!!");
        }
}//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnHapusActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnBatal, BtnEdit);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        if (TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")) {
            Valid.textKosong(TNoRw, "pasien");
        } else if (KodeDokterBedah.getText().trim().equals("") || NamaDokterBedah.getText().trim().equals("")) {
            Valid.textKosong(btnDokterBedah, "Dokter Bedah");
        } else if (KodeDokterAnestesi.getText().trim().equals("") || NamaDokterAnestesi.getText().trim().equals("")) {
            Valid.textKosong(KodeDokterAnestesi, "Dokter Anestesi");
        } else {
            if (tbObat.getSelectedRow() > -1) {
                if (akses.getkode().equals("Admin Utama")) {
                    ganti();
                } else {
                    if (akses.getkode().equals(tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString()) || akses.getkode().equals(tbObat.getValueAt(tbObat.getSelectedRow(), 33).toString())) {
                        ganti();
                    } else {
                        JOptionPane.showMessageDialog(null, "Harus salah satu petugas sesuai user login..!!");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(rootPane, "Silahkan anda pilih data terlebih dahulu..!!");
            }
        }
}//GEN-LAST:event_BtnEditActionPerformed

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnEditActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnHapus, BtnPrint);
        }
}//GEN-LAST:event_BtnEditKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        petugas.dispose();
        dokter.dispose();
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnKeluarActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnEdit, TCari);
        }
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        
}//GEN-LAST:event_BtnPrintActionPerformed

    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnPrintActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnEdit, BtnKeluar);
        }
}//GEN-LAST:event_BtnPrintKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCari.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        }
}//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            runBackground(() ->tampil());
            TCari.setText("");
        } else {
            Valid.pindah(evt, BtnCari, TPasien);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbObatMouseClicked
        if (tabMode.getRowCount() != 0) {
            try {
                chkSync.setSelected(false);
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbObatMouseClicked

    private void tbObatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbObatKeyPressed
        if (tabMode.getRowCount() != 0) {
            if ((evt.getKeyCode() == KeyEvent.VK_ENTER) || (evt.getKeyCode() == KeyEvent.VK_UP) || (evt.getKeyCode() == KeyEvent.VK_DOWN)) {
                try {
                    chkSync.setSelected(false);
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
}//GEN-LAST:event_tbObatKeyPressed

    private void MnLaporanOperasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnLaporanOperasiActionPerformed
        if (tbObat.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(null, "Maaf, silakan pilih data terlebih dahulu..!!!!");
            return;
        }

        int row = tbObat.getSelectedRow();
        String noRawat = tbObat.getValueAt(row, 0).toString();
        String nik = tbObat.getValueAt(row, 6).toString();
        String namaPetugas = tbObat.getValueAt(row, 7).toString();
        String tanggal = Tanggal.getSelectedItem().toString();

        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());
        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

        String finger2 = Sequel.cariIsi(
            "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",
            nik
        );

        param.put("finger2", String.format(
            "Dikeluarkan di %s, Kabupaten/Kota %s\nDitandatangani secara elektronik oleh %s\nID %s\n%s",
            akses.getnamars(),
            akses.getkabupatenrs(),
            namaPetugas,
            finger2.isEmpty() ? nik : finger2,
            tanggal
        ));

        String query =
            "SELECT reg_periksa.no_rawat, laporan_operasi_mata_casemix.tanggal, laporan_operasi_mata_casemix.kddokterbedah, laporan_operasi_mata_casemix.kddokteranestesi, "
            + "laporan_operasi_mata_casemix.asistenbedah, laporan_operasi_mata_casemix.asistenanestesi, laporan_operasi_mata_casemix.jenisoperasi, laporan_operasi_mata_casemix.jenisanestesi, laporan_operasi_mata_casemix.jenistindakan, laporan_operasi_mata_casemix.klasifikasi, "
            + "laporan_operasi_mata_casemix.diagnosaprabedah, laporan_operasi_mata_casemix.diagnosapascabedah, laporan_operasi_mata_casemix.vod, laporan_operasi_mata_casemix.vos, laporan_operasi_mata_casemix.tindakan, laporan_operasi_mata_casemix.metode, "
            + "laporan_operasi_mata_casemix.corneal, laporan_operasi_mata_casemix.myopia, laporan_operasi_mata_casemix.glaucoma, laporan_operasi_mata_casemix.synconia, laporan_operasi_mata_casemix.pxe, laporan_operasi_mata_casemix.retinal, laporan_operasi_mata_casemix.shallow, laporan_operasi_mata_casemix.subluxated, "     
            + "laporan_operasi_mata_casemix.jammulaioperasi, laporan_operasi_mata_casemix.jamselesaioperasi, laporan_operasi_mata_casemix.lama, laporan_operasi_mata_casemix.antibiotik, laporan_operasi_mata_casemix.jamantibiotik, laporan_operasi_mata_casemix.jenisantibiotik, laporan_operasi_mata_casemix.posisi, "
            + "laporan_operasi_mata_casemix.jammulaianestesi, laporan_operasi_mata_casemix.jamselesaianestesi, laporan_operasi_mata_casemix.lamaanestesi, laporan_operasi_mata_casemix.jampindah, laporan_operasi_mata_casemix.uraian, "
            + "laporan_operasi_mata_casemix.namaimplan,laporan_operasi_mata_casemix.noseriimplan,laporan_operasi_mata_casemix.tahunimplan,laporan_operasi_mata_casemix.produkimplan,laporan_operasi_mata_casemix.ketimplan, "       
            + "laporan_operasi_mata_casemix.komplikasi, laporan_operasi_mata_casemix.perdarahan, laporan_operasi_mata_casemix.transfusi, laporan_operasi_mata_casemix.dikirim, laporan_operasi_mata_casemix.dikirimket, "
            + "laporan_operasi_mata_casemix.asaljaringan, laporan_operasi_mata_casemix.keratometri, laporan_operasi_mata_casemix.instruksipascaop, laporan_operasi_mata_casemix.catatan, operasi.operator1, operasi.operator2, operasi.operator3, operasi.asisten_operator1,"
            + "operasi.asisten_operator2,operasi.asisten_operator3, operasi.instrumen, operasi.dokter_anak, operasi.perawaat_resusitas, "
            + "operasi.dokter_anestesi, operasi.asisten_anestesi,operasi.asisten_anestesi2, operasi.bidan, operasi.bidan2, operasi.bidan3, operasi.perawat_luar, "
            + "operasi.omloop,operasi.omloop2,operasi.omloop3,operasi.omloop4,operasi.omloop5,operasi.dokter_pjanak,operasi.dokter_umum, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.tgl_lahir, pasien.tmp_lahir, "
            + "dokter1.nm_dokter as nm_dokter_bedah,dokter1.no_ijn_praktek as sip_dr_bedah, dokter2.nm_dokter as nm_dokter_anestesi, "
            + "petugas1.nama as nm_asisten_bedah, petugas2.nama as nm_asisten_anestesi, "
            + "op1.nama as nm_operator1, op2.nama as nm_operator2,op3.nama as nm_operator3,asop1.nama as nm_asisten_operator1,asop2.nama as nm_asisten_operator2,asop3.nama as nm_asisten_operator3,"
            + "ins.nama as nm_instrumen,d_anak.nama as nm_dokter_anak,pr_resus.nama as nm_perawat_resusitas,d_anest.nama as nm_dokter_anestesi,as_anest1.nama as nm_asisten_anestesi,as_anest2.nama as nm_asisten_anestesi2,"
            + "b1.nama as nm_bidan,b2.nama as nm_bidan2,b3.nama as nm_bidan3,pl.nama as nm_perawat_luar,om1.nama as nm_omloop,om2.nama as nm_omloop2,om3.nama as nm_omloop3,om4.nama as nm_omloop4,om5.nama as nm_omloop5,d_pjanak.nama as nm_dokter_pjanak,d_umum.nama as nm_dokter_umum "
            + "FROM laporan_operasi_mata_casemix "
            + "INNER JOIN reg_periksa ON laporan_operasi_mata_casemix.no_rawat = reg_periksa.no_rawat "
            + "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis "
            + "LEFT JOIN dokter as dokter1 ON laporan_operasi_mata_casemix.kddokterbedah = dokter1.kd_dokter "
            + "LEFT JOIN dokter as dokter2 ON laporan_operasi_mata_casemix.kddokteranestesi = dokter2.kd_dokter "
            + "LEFT JOIN petugas as petugas1 ON laporan_operasi_mata_casemix.asistenbedah = petugas1.nip "
            + "LEFT JOIN petugas as petugas2 ON laporan_operasi_mata_casemix.asistenanestesi = petugas2.nip "
            + "LEFT JOIN operasi ON laporan_operasi_mata_casemix.no_rawat = operasi.no_rawat AND laporan_operasi_mata_casemix.jammulaioperasi = operasi.tgl_operasi "
            + "LEFT JOIN pegawai as op1 ON operasi.operator1 = op1.nik "
            + "LEFT JOIN pegawai as op2 ON operasi.operator2 = op2.nik "
            + "LEFT JOIN pegawai as op3 ON operasi.operator3 = op3.nik "
            + "LEFT JOIN pegawai as asop1 ON operasi.asisten_operator1 = asop1.nik "
            + "LEFT JOIN pegawai as asop2 ON operasi.asisten_operator2 = asop2.nik "
            + "LEFT JOIN pegawai as asop3 ON operasi.asisten_operator3 = asop3.nik "
            + "LEFT JOIN pegawai as ins ON operasi.instrumen = ins.nik "
            + "LEFT JOIN pegawai as d_anak ON operasi.dokter_anak = d_anak.nik "
            + "LEFT JOIN pegawai as pr_resus ON operasi.perawaat_resusitas = pr_resus.nik "
            + "LEFT JOIN pegawai as d_anest ON operasi.dokter_anestesi = d_anest.nik "
            + "LEFT JOIN pegawai as as_anest1 ON operasi.asisten_anestesi = as_anest1.nik "
            + "LEFT JOIN pegawai as as_anest2 ON operasi.asisten_anestesi2 = as_anest2.nik "
            + "LEFT JOIN pegawai as b1 ON operasi.bidan = b1.nik "
            + "LEFT JOIN pegawai as b2 ON operasi.bidan2 = b2.nik "
            + "LEFT JOIN pegawai as b3 ON operasi.bidan3 = b3.nik "
            + "LEFT JOIN pegawai as pl ON operasi.perawat_luar = pl.nik "
            + "LEFT JOIN pegawai as om1 ON operasi.omloop = om1.nik "
            + "LEFT JOIN pegawai as om2 ON operasi.omloop2 = om2.nik "
            + "LEFT JOIN pegawai as om3 ON operasi.omloop3 = om3.nik "
            + "LEFT JOIN pegawai as om4 ON operasi.omloop4 = om4.nik "
            + "LEFT JOIN pegawai as om5 ON operasi.omloop5 = om5.nik "
            + "LEFT JOIN pegawai as d_pjanak ON operasi.dokter_pjanak = d_pjanak.nik "
            + "LEFT JOIN pegawai as d_umum ON operasi.dokter_umum = d_umum.nik "
            + "WHERE laporan_operasi_mata_casemix.no_rawat = '" + tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString() + "' "
            + "AND laporan_operasi_mata_casemix.tanggal = '" + tbObat.getValueAt(tbObat.getSelectedRow(), 5).toString() + "'";


        Valid.MyReportqry("rptFormulirLaporanOperasiMata.jasper", "report", "::[ Formulir Laporan Operasi ]::", query, param);

    }//GEN-LAST:event_MnLaporanOperasiActionPerformed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void JKKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JKKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JKKeyPressed

    private void JenisOperasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JenisOperasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JenisOperasiKeyPressed

    private void btnPetugasOKKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugasOKKeyPressed
        Valid.pindah(evt, btnPetugasRuangan, BtnSimpan);
    }//GEN-LAST:event_btnPetugasOKKeyPressed

    private void btnPetugasOKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasOKActionPerformed
        openCariPetugas(2);
    }//GEN-LAST:event_btnPetugasOKActionPerformed

    private void TindakanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TindakanKeyPressed
        Valid.pindah(evt, Komplikasi, btnDokterBedah);
    }//GEN-LAST:event_TindakanKeyPressed

    private void btnDokterAnestesiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDokterAnestesiKeyPressed
//        Valid.pindah(evt,btnDokterBedah,Identitas);
    }//GEN-LAST:event_btnDokterAnestesiKeyPressed

    private void btnDokterAnestesiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDokterAnestesiActionPerformed
        openCariDokter(2);
    }//GEN-LAST:event_btnDokterAnestesiActionPerformed

    private void btnDokterBedahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDokterBedahKeyPressed
        Valid.pindah(evt, Tindakan, btnDokterAnestesi);
    }//GEN-LAST:event_btnDokterBedahKeyPressed

    private void btnDokterBedahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDokterBedahActionPerformed
        openCariDokter(1);
    }//GEN-LAST:event_btnDokterBedahActionPerformed

    private void KomplikasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KomplikasiKeyPressed
        Valid.pindah(evt, Tanggal, Tindakan);
    }//GEN-LAST:event_KomplikasiKeyPressed

    private void TanggalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalKeyPressed
        // Valid.pindah(evt,Rencana,Informasi);
    }//GEN-LAST:event_TanggalKeyPressed

    private void btnPetugasRuanganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugasRuanganKeyPressed
//        Valid.pindah(evt,KeteranganMRI,btnPetugasOK);
    }//GEN-LAST:event_btnPetugasRuanganKeyPressed

    private void btnPetugasRuanganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasRuanganActionPerformed
        openCariPetugas(1);
    }//GEN-LAST:event_btnPetugasRuanganActionPerformed

    private void TNoRMKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRMKeyPressed
        // Valid.pindah(evt, TNm, BtnSimpan);
    }//GEN-LAST:event_TNoRMKeyPressed

    private void TPasienKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TPasienKeyPressed
        Valid.pindah(evt, TCari, BtnSimpan);
    }//GEN-LAST:event_TPasienKeyPressed

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRwKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            isRawat();
        } else {
            Valid.pindah(evt, TCari, Tanggal);
        }
    }//GEN-LAST:event_TNoRwKeyPressed

    private void DiagnosaPrabedahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaPrabedahKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaPrabedahKeyPressed

    private void DiagnosaPascabedahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaPascabedahKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaPascabedahKeyPressed

    private void JenisAntibiotikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JenisAntibiotikKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JenisAntibiotikKeyPressed

    private void KetJaringanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KetJaringanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KetJaringanKeyPressed

    private void JaringanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JaringanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JaringanKeyPressed

    private void JumlahPerdarahanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JumlahPerdarahanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JumlahPerdarahanKeyPressed

    private void LaporanOperasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_LaporanOperasiKeyPressed
//        Valid.pindah2(evt,Kista,BtnSimpan);
    }//GEN-LAST:event_LaporanOperasiKeyPressed

    private void PosisiPasienKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PosisiPasienKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PosisiPasienKeyPressed

    private void AsalJaringanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AsalJaringanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AsalJaringanKeyPressed

    private void TanggalJamSelesaiAnestesiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalJamSelesaiAnestesiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TanggalJamSelesaiAnestesiKeyPressed

    private void TanggalJamMulaiAnestesiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalJamMulaiAnestesiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TanggalJamMulaiAnestesiKeyPressed

    private void TanggalJamPindahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalJamPindahKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TanggalJamPindahKeyPressed

    private void TanggalJamMulaiOperasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalJamMulaiOperasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TanggalJamMulaiOperasiKeyPressed

    private void TanggalJamSelesaiOperasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalJamSelesaiOperasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TanggalJamSelesaiOperasiKeyPressed

    private void JumlahTranfusiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JumlahTranfusiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JumlahTranfusiKeyPressed

    private void PerawatanPascaOperasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PerawatanPascaOperasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PerawatanPascaOperasiKeyPressed

    private void KetImplanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KetImplanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KetImplanKeyPressed

    private void AntibiotikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AntibiotikKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AntibiotikKeyPressed

    private void TanggalJamAntibiotikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalJamAntibiotikKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TanggalJamAntibiotikKeyPressed

    private void NmImplanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NmImplanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NmImplanKeyPressed

    private void SeriImplanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SeriImplanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SeriImplanKeyPressed

    private void ParbikImplanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ParbikImplanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ParbikImplanKeyPressed

    private void ThnImplanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ThnImplanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ThnImplanKeyPressed

    private void JenisTindakanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JenisTindakanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JenisTindakanKeyPressed

    private void KlasifikasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KlasifikasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KlasifikasiKeyPressed

    private void MetodeOperatifKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_MetodeOperatifKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_MetodeOperatifKeyPressed

    private void btnTemplateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTemplateActionPerformed
        MasterCariTemplateLaporanOperasi template=new MasterCariTemplateLaporanOperasi(null,false);
        template.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(template.getTable().getSelectedRow()!= -1){
                    DiagnosaPrabedah.setText(template.getTable().getValueAt(template.getTable().getSelectedRow(),2).toString());
                    DiagnosaPascabedah.setText(template.getTable().getValueAt(template.getTable().getSelectedRow(),3).toString());
                    AsalJaringan.setText(template.getTable().getValueAt(template.getTable().getSelectedRow(),4).toString());
                    KetJaringan.setSelectedItem(template.getTable().getValueAt(template.getTable().getSelectedRow(),5).toString());
                    LaporanOperasi.setText(template.getTable().getValueAt(template.getTable().getSelectedRow(),6).toString());
                    LaporanOperasi.requestFocus();
                }
            }
            @Override
            public void windowIconified(WindowEvent e) {}
            @Override
            public void windowDeiconified(WindowEvent e) {}
            @Override
            public void windowActivated(WindowEvent e) {}
            @Override
            public void windowDeactivated(WindowEvent e) {}
        });
        template.emptTeks();
        template.isCek();
        template.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        template.setLocationRelativeTo(internalFrame1);
        template.setVisible(true);
    }//GEN-LAST:event_btnTemplateActionPerformed

    private void VODKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VODKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_VODKeyPressed

    private void VOSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VOSKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_VOSKeyPressed

    private void SubluxatedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SubluxatedActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SubluxatedActionPerformed

    private void CornealActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CornealActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CornealActionPerformed

    private void MyopiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MyopiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MyopiaActionPerformed

    private void PXEActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_PXEActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_PXEActionPerformed

    private void RetinalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RetinalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_RetinalActionPerformed

    private void GlaucomaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_GlaucomaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_GlaucomaActionPerformed

    private void SynconiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SynconiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SynconiaActionPerformed

    private void ShallowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ShallowActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ShallowActionPerformed

    private void KeratometriKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeratometriKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KeratometriKeyPressed

    private void CatatanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CatatanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CatatanKeyPressed

    private void chkSyncActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSyncActionPerformed
        if(chkSync.isSelected()){
            if(!TNoRw.getText().trim().equals("")){
                // Ambil data dari booking_operasi berdasarkan no_rawat
                try {
                    ps = koneksi.prepareStatement(
                        "select booking_operasi.tanggal, booking_operasi.jam_mulai, booking_operasi.jam_selesai " +
                        "from booking_operasi where booking_operasi.no_rawat=? " +
                        "order by booking_operasi.tanggal desc, booking_operasi.jam_mulai desc limit 1"
                    );
                    ps.setString(1, TNoRw.getText());
                    rs = ps.executeQuery();
                    if(rs.next()){
                        // Ambil data tanggal dan jam dari booking
                        String tanggalBooking = rs.getString("tanggal");
                        String jamMulai = rs.getString("jam_mulai");
                        String jamSelesai = rs.getString("jam_selesai");

                        // Gabungkan tanggal + jam menjadi format DateTime
                        String datetimeMulai = tanggalBooking + " " + jamMulai;
                        String datetimeSelesai = tanggalBooking + " " + jamSelesai;

                        // Parse ke Date object
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        Date tglMulai = sdf.parse(datetimeMulai);
                        Date tglSelesai = sdf.parse(datetimeSelesai);

                        // Set ke komponen tanggal
                        TanggalJamMulaiOperasi.setDate(tglMulai);
                        TanggalJamSelesaiOperasi.setDate(tglSelesai);

                        // Enable komponen jika sebelumnya disabled
                        TanggalJamMulaiOperasi.setEnabled(true);
                        TanggalJamSelesaiOperasi.setEnabled(true);

                        JOptionPane.showMessageDialog(null, "Data berhasil disinkronkan dengan jadwal operasi!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Data booking operasi tidak ditemukan!");
                        chkSync.setSelected(false);
                    }
                } catch (Exception e) {
                    System.out.println("Notifikasi : " + e);
                    JOptionPane.showMessageDialog(null, "Gagal mengambil data: " + e);
                    chkSync.setSelected(false);
                } finally {
                    try {
                        if(rs != null){
                            rs.close();
                        }
                        if(ps != null){
                            ps.close();
                        }
                    } catch (Exception e) {
                        System.out.println("Notifikasi : " + e);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Silakan pilih pasien terlebih dahulu!");
                chkSync.setSelected(false);
            }
        }
    }//GEN-LAST:event_chkSyncActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
            });
        }// TODO add your handling code here:
    }//GEN-LAST:event_formWindowOpened

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            RMLaporanOperasiMata dialog = new RMLaporanOperasiMata(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.ComboBox Antibiotik;
    private widget.TextBox AsalJaringan;
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.TextArea Catatan;
    private widget.CekBox ChkInput;
    private widget.CekBox Corneal;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.TextBox DiagnosaPascabedah;
    private widget.TextBox DiagnosaPrabedah;
    private widget.TextBox DurasiAnastesi;
    private widget.PanelBiasa FormInput;
    private widget.CekBox Glaucoma;
    private widget.TextBox JK;
    private widget.ComboBox Jaringan;
    private widget.TextBox JenisAnastesi;
    private widget.TextBox JenisAntibiotik;
    private widget.ComboBox JenisOperasi;
    private widget.ComboBox JenisTindakan;
    private widget.TextBox JumlahPerdarahan;
    private widget.TextBox JumlahTranfusi;
    private widget.TextBox KdAsistenBedah;
    private widget.TextBox KdPenataAnestesi;
    private widget.TextArea Keratometri;
    private widget.TextArea KetImplan;
    private widget.ComboBox KetJaringan;
    private widget.ComboBox Klasifikasi;
    private widget.TextBox KodeDokterAnestesi;
    private widget.TextBox KodeDokterBedah;
    private widget.TextBox Komplikasi;
    private widget.Label LCount;
    private widget.TextBox LamaPembedahan;
    private widget.TextArea LaporanOperasi;
    private widget.editorpane LoadHTML;
    private widget.TextArea MetodeOperatif;
    private javax.swing.JMenuItem MnLaporanOperasi;
    private widget.CekBox Myopia;
    private widget.TextBox NamaDokterAnestesi;
    private widget.TextBox NamaDokterBedah;
    private widget.TextBox NmImplan;
    private widget.TextBox NmPetugasOK;
    private widget.TextBox NmPetugasRuangan;
    private widget.CekBox PXE;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox ParbikImplan;
    private widget.TextArea PerawatanPascaOperasi;
    private widget.TextBox PosisiPasien;
    private widget.CekBox Retinal;
    private widget.ScrollPane Scroll;
    private widget.TextBox SeriImplan;
    private widget.CekBox Shallow;
    private widget.CekBox Subluxated;
    private widget.CekBox Synconia;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.Tanggal TanggalJamAntibiotik;
    private widget.Tanggal TanggalJamMulaiAnestesi;
    private widget.Tanggal TanggalJamMulaiOperasi;
    private widget.Tanggal TanggalJamPindah;
    private widget.Tanggal TanggalJamSelesaiAnestesi;
    private widget.Tanggal TanggalJamSelesaiOperasi;
    private widget.TextBox TglLahir;
    private widget.TextBox ThnImplan;
    private widget.TextBox Tindakan;
    private widget.TextBox VOD;
    private widget.TextBox VOS;
    private widget.Button btnDokterAnestesi;
    private widget.Button btnDokterBedah;
    private widget.Button btnPetugasOK;
    private widget.Button btnPetugasRuangan;
    private widget.Button btnTemplate;
    private widget.CekBox chkSync;
    private widget.CekBox ckbtemplate;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel22;
    private widget.Label jLabel23;
    private widget.Label jLabel24;
    private widget.Label jLabel25;
    private widget.Label jLabel26;
    private widget.Label jLabel27;
    private widget.Label jLabel28;
    private widget.Label jLabel29;
    private widget.Label jLabel30;
    private widget.Label jLabel31;
    private widget.Label jLabel32;
    private widget.Label jLabel33;
    private widget.Label jLabel34;
    private widget.Label jLabel35;
    private widget.Label jLabel36;
    private widget.Label jLabel37;
    private widget.Label jLabel38;
    private widget.Label jLabel39;
    private widget.Label jLabel4;
    private widget.Label jLabel40;
    private widget.Label jLabel41;
    private widget.Label jLabel42;
    private widget.Label jLabel43;
    private widget.Label jLabel44;
    private widget.Label jLabel45;
    private widget.Label jLabel46;
    private widget.Label jLabel47;
    private widget.Label jLabel5;
    private widget.Label jLabel50;
    private widget.Label jLabel51;
    private widget.Label jLabel52;
    private widget.Label jLabel53;
    private widget.Label jLabel54;
    private widget.Label jLabel55;
    private widget.Label jLabel56;
    private widget.Label jLabel57;
    private widget.Label jLabel58;
    private widget.Label jLabel59;
    private widget.Label jLabel6;
    private widget.Label jLabel66;
    private widget.Label jLabel67;
    private widget.Label jLabel68;
    private widget.Label jLabel69;
    private widget.Label jLabel7;
    private widget.Label jLabel70;
    private widget.Label jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private widget.Label label1;
    private widget.Label label2;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.ScrollPane scrollPane17;
    private widget.ScrollPane scrollPane18;
    private widget.ScrollPane scrollPane19;
    private widget.ScrollPane scrollPane20;
    private widget.ScrollPane scrollPane21;
    private widget.ScrollPane scrollPane22;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            if (TCari.getText().trim().equals("")) {
                ps = koneksi.prepareStatement(
                        "SELECT reg_periksa.no_rawat, laporan_operasi_mata_casemix.tanggal, laporan_operasi_mata_casemix.kddokterbedah, laporan_operasi_mata_casemix.kddokteranestesi, "
                        + "laporan_operasi_mata_casemix.asistenbedah, laporan_operasi_mata_casemix.asistenanestesi, laporan_operasi_mata_casemix.jenisoperasi, laporan_operasi_mata_casemix.jenisanestesi, laporan_operasi_mata_casemix.jenistindakan, laporan_operasi_mata_casemix.klasifikasi, "
                        + "laporan_operasi_mata_casemix.diagnosaprabedah, laporan_operasi_mata_casemix.diagnosapascabedah, laporan_operasi_mata_casemix.vod, laporan_operasi_mata_casemix.vos, laporan_operasi_mata_casemix.tindakan, laporan_operasi_mata_casemix.metode, "
                        + "laporan_operasi_mata_casemix.corneal, laporan_operasi_mata_casemix.myopia, laporan_operasi_mata_casemix.glaucoma, laporan_operasi_mata_casemix.synconia, laporan_operasi_mata_casemix.pxe, laporan_operasi_mata_casemix.retinal, laporan_operasi_mata_casemix.shallow, laporan_operasi_mata_casemix.subluxated, "                        
                        + "laporan_operasi_mata_casemix.jammulaioperasi, laporan_operasi_mata_casemix.jamselesaioperasi, laporan_operasi_mata_casemix.lama, laporan_operasi_mata_casemix.antibiotik, laporan_operasi_mata_casemix.jamantibiotik, laporan_operasi_mata_casemix.jenisantibiotik, laporan_operasi_mata_casemix.posisi, "
                        + "laporan_operasi_mata_casemix.jammulaianestesi, laporan_operasi_mata_casemix.jamselesaianestesi, laporan_operasi_mata_casemix.lamaanestesi, laporan_operasi_mata_casemix.jampindah, laporan_operasi_mata_casemix.uraian, "
                        + "laporan_operasi_mata_casemix.namaimplan,laporan_operasi_mata_casemix.noseriimplan,laporan_operasi_mata_casemix.tahunimplan,laporan_operasi_mata_casemix.produkimplan,laporan_operasi_mata_casemix.ketimplan, "       
                        + "laporan_operasi_mata_casemix.komplikasi, laporan_operasi_mata_casemix.perdarahan, laporan_operasi_mata_casemix.transfusi, laporan_operasi_mata_casemix.dikirim, laporan_operasi_mata_casemix.dikirimket, "
                        + "laporan_operasi_mata_casemix.asaljaringan, laporan_operasi_mata_casemix.keratometri, laporan_operasi_mata_casemix.instruksipascaop, laporan_operasi_mata_casemix.catatan, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.tgl_lahir, "
                        + "dokter1.nm_dokter as nm_dokter_bedah, dokter2.nm_dokter as nm_dokter_anestesi, "
                        + "petugas1.nama as nm_asisten_bedah, petugas2.nama as nm_asisten_anestesi "
                        + "FROM laporan_operasi_mata_casemix "
                        + "INNER JOIN reg_periksa ON laporan_operasi_mata_casemix.no_rawat = reg_periksa.no_rawat "
                        + "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis "
                        + "LEFT JOIN dokter as dokter1 ON laporan_operasi_mata_casemix.kddokterbedah = dokter1.kd_dokter "
                        + "LEFT JOIN dokter as dokter2 ON laporan_operasi_mata_casemix.kddokteranestesi = dokter2.kd_dokter "
                        + "LEFT JOIN petugas as petugas1 ON laporan_operasi_mata_casemix.asistenbedah = petugas1.nip "
                        + "LEFT JOIN petugas as petugas2 ON laporan_operasi_mata_casemix.asistenanestesi = petugas2.nip "
                        + "WHERE laporan_operasi_mata_casemix.tanggal BETWEEN ? AND ? "
                        + "ORDER BY laporan_operasi_mata_casemix.tanggal");
            } else {
                ps = koneksi.prepareStatement(
                        "SELECT reg_periksa.no_rawat, laporan_operasi_mata_casemix.tanggal, laporan_operasi_mata_casemix.kddokterbedah, laporan_operasi_mata_casemix.kddokteranestesi, "
                        + "laporan_operasi_mata_casemix.asistenbedah, laporan_operasi_mata_casemix.asistenanestesi, laporan_operasi_mata_casemix.jenisoperasi, laporan_operasi_mata_casemix.jenisanestesi, laporan_operasi_mata_casemix.jenistindakan, laporan_operasi_mata_casemix.klasifikasi, "
                        + "laporan_operasi_mata_casemix.diagnosaprabedah, laporan_operasi_mata_casemix.diagnosapascabedah, laporan_operasi_mata_casemix.vod, laporan_operasi_mata_casemix.vos, laporan_operasi_mata_casemix.tindakan, laporan_operasi_mata_casemix.metode, "
                        + "laporan_operasi_mata_casemix.corneal, laporan_operasi_mata_casemix.myopia, laporan_operasi_mata_casemix.glaucoma, laporan_operasi_mata_casemix.synconia, laporan_operasi_mata_casemix.pxe, laporan_operasi_mata_casemix.retinal, laporan_operasi_mata_casemix.shallow, laporan_operasi_mata_casemix.subluxated, "                        
                        + "laporan_operasi_mata_casemix.jammulaioperasi, laporan_operasi_mata_casemix.jamselesaioperasi, laporan_operasi_mata_casemix.lama, laporan_operasi_mata_casemix.antibiotik, laporan_operasi_mata_casemix.jamantibiotik, laporan_operasi_mata_casemix.jenisantibiotik, laporan_operasi_mata_casemix.posisi, "
                        + "laporan_operasi_mata_casemix.jammulaianestesi, laporan_operasi_mata_casemix.jamselesaianestesi, laporan_operasi_mata_casemix.lamaanestesi, laporan_operasi_mata_casemix.jampindah, laporan_operasi_mata_casemix.uraian, "
                        + "laporan_operasi_mata_casemix.namaimplan,laporan_operasi_mata_casemix.noseriimplan,laporan_operasi_mata_casemix.tahunimplan,laporan_operasi_mata_casemix.produkimplan,laporan_operasi_mata_casemix.ketimplan, "       
                        + "laporan_operasi_mata_casemix.komplikasi, laporan_operasi_mata_casemix.perdarahan, laporan_operasi_mata_casemix.transfusi, laporan_operasi_mata_casemix.dikirim, laporan_operasi_mata_casemix.dikirimket, "
                        + "laporan_operasi_mata_casemix.asaljaringan, laporan_operasi_mata_casemix.keratometri, laporan_operasi_mata_casemix.instruksipascaop, laporan_operasi_mata_casemix.catatan, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.tgl_lahir, "
                        + "dokter1.nm_dokter as nm_dokter_bedah, dokter2.nm_dokter as nm_dokter_anestesi, "
                        + "petugas1.nama as nm_asisten_bedah, petugas2.nama as nm_asisten_anestesi "
                        + "FROM laporan_operasi_mata_casemix "
                        + "INNER JOIN reg_periksa ON laporan_operasi_mata_casemix.no_rawat = reg_periksa.no_rawat "
                        + "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis "
                        + "LEFT JOIN dokter as dokter1 ON laporan_operasi_mata_casemix.kddokterbedah = dokter1.kd_dokter "
                        + "LEFT JOIN dokter as dokter2 ON laporan_operasi_mata_casemix.kddokteranestesi = dokter2.kd_dokter "
                        + "LEFT JOIN petugas as petugas1 ON laporan_operasi_mata_casemix.asistenbedah = petugas1.nip "
                        + "LEFT JOIN petugas as petugas2 ON laporan_operasi_mata_casemix.asistenanestesi = petugas2.nip "
                        + "WHERE laporan_operasi_mata_casemix.tanggal BETWEEN ? AND ? "
                        + "AND (reg_periksa.no_rawat LIKE ? OR pasien.no_rkm_medis LIKE ? OR "
                        + "pasien.nm_pasien LIKE ? OR dokter1.nm_dokter LIKE ? OR dokter2.nm_dokter LIKE ? OR "
                        + "petugas1.nama LIKE ? OR petugas2.nama LIKE ? OR "
                        + "laporan_operasi_mata_casemix.jenisoperasi LIKE ? OR laporan_operasi_mata_casemix.jenisanestesi LIKE ? OR laporan_operasi_mata_casemix.jenistindakan LIKE ? OR laporan_operasi_mata_casemix.klasifikasi LIKE ?) "
                        + "ORDER BY laporan_operasi_mata_casemix.tanggal");
            }

            try {
                if (TCari.getText().trim().equals("")) {
                    ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + "") + " 00:00:00");
                    ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + "") + " 23:59:59");
                } else {
                    ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + "") + " 00:00:00");
                    ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + "") + " 23:59:59");
                    String cari = "%" + TCari.getText() + "%";
                    ps.setString(3, cari);
                    ps.setString(4, cari);
                    ps.setString(5, cari);
                    ps.setString(6, cari);
                    ps.setString(7, cari);
                    ps.setString(8, cari);
                    ps.setString(9, cari);
                    ps.setString(10, cari); // jenisoperasi (NEW)
                    ps.setString(11, cari); // jenistindakan (NEW)
                    ps.setString(12, cari); // klasifikasi (NEW)
                    ps.setString(13, cari);
                }

                rs = ps.executeQuery();
                while (rs.next()) {
                    tabMode.addRow(new String[]{
                        rs.getString("no_rawat"), 
                        rs.getString("no_rkm_medis"), 
                        rs.getString("nm_pasien"), 
                        rs.getString("tgl_lahir"),
                        rs.getString("jk"), 
                        rs.getString("tanggal"), 
                        rs.getString("kddokterbedah"), 
                        rs.getString("nm_dokter_bedah"),
                        rs.getString("kddokteranestesi"), 
                        rs.getString("nm_dokter_anestesi"), 
                        rs.getString("asistenbedah"), 
                        rs.getString("nm_asisten_bedah"),
                        rs.getString("asistenanestesi"), 
                        rs.getString("nm_asisten_anestesi"), 
                        rs.getString("jenisoperasi"),
                        rs.getString("jenisanestesi"),
                        rs.getString("jenistindakan"),
                        rs.getString("klasifikasi"),                        
                        rs.getString("diagnosaprabedah"),
                        rs.getString("diagnosapascabedah"),
                        rs.getString("vod"),
                        rs.getString("vos"),
                        rs.getString("tindakan"),
                        rs.getString("metode"),
                        rs.getString("corneal").equals("1") ? "Ya" : "Tidak",
                        rs.getString("myopia").equals("1") ? "Ya" : "Tidak",
                        rs.getString("glaucoma").equals("1") ? "Ya" : "Tidak",
                        rs.getString("synconia").equals("1") ? "Ya" : "Tidak",
                        rs.getString("pxe").equals("1") ? "Ya" : "Tidak",
                        rs.getString("retinal").equals("1") ? "Ya" : "Tidak",
                        rs.getString("shallow").equals("1") ? "Ya" : "Tidak",
                        rs.getString("subluxated").equals("1") ? "Ya" : "Tidak",
                        rs.getString("jammulaioperasi"),
                        rs.getString("jamselesaioperasi"),
                        rs.getString("lama"),
                        rs.getString("antibiotik"),
                        rs.getString("jamantibiotik"),                        
                        rs.getString("jenisantibiotik"),
                        rs.getString("posisi"),
                        rs.getString("jammulaianestesi"),
                        rs.getString("jamselesaianestesi"),
                        rs.getString("lamaanestesi"),
                        rs.getString("jampindah"),
                        rs.getString("uraian"),
                        rs.getString("namaimplan"),
                        rs.getString("noseriimplan"),
                        rs.getString("tahunimplan"),
                        rs.getString("produkimplan"),
                        rs.getString("ketimplan"),
                        rs.getString("komplikasi"),
                        rs.getString("perdarahan"),
                        rs.getString("transfusi"),
                        rs.getString("dikirim"),
                        rs.getString("dikirimket"),
                        rs.getString("asaljaringan"),
                        rs.getString("keratometri"),
                        rs.getString("instruksipascaop"),
                        rs.getString("catatan")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : " + e);
                e.printStackTrace(); // Tambahkan ini untuk melihat stack trace lengkap
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
            e.printStackTrace(); // Tambahkan ini untuk melihat stack trace lengkap
        }
        LCount.setText("" + tabMode.getRowCount());
    }

    public void emptTeks() {
        TNoRw.setText("");
        TNoRM.setText("");
        TPasien.setText("");
        TglLahir.setText("");
        //KodeDokterBedah.setText("");
        //NamaDokterBedah.setText("");
        KodeDokterAnestesi.setText("");
        NamaDokterAnestesi.setText("");
        KdAsistenBedah.setText("");
        NmPetugasRuangan.setText("");
        KdPenataAnestesi.setText("");
        NmPetugasOK.setText("");
        JenisOperasi.setSelectedIndex(0);
        JenisAnastesi.setText("");
        JenisTindakan.setSelectedIndex(0);
        Klasifikasi.setSelectedIndex(0);
        DiagnosaPrabedah.setText("");
        DiagnosaPascabedah.setText(""); 
        VOD.setText(""); 
        VOS.setText(""); 
        Tindakan.setText("");  
        MetodeOperatif.setText(""); 
        
        // Kondisi mata (checkbox)
        Corneal.setSelected(false);
        Myopia.setSelected(false);
        Glaucoma.setSelected(false);
        Synconia.setSelected(false);
        PXE.setSelected(false);
        Retinal.setSelected(false);
        Shallow.setSelected(false);
        Subluxated.setSelected(false);
        
        Antibiotik.setSelectedIndex(0);      
        JenisAntibiotik.setText("");
        PosisiPasien.setText("");
        LaporanOperasi.setText("");
        NmImplan.setText("");
        SeriImplan.setText("");
        ThnImplan.setText("");
        ParbikImplan.setText("");
        KetImplan.setText("");
        Komplikasi.setText("");
        JumlahPerdarahan.setText("");
        JumlahTranfusi.setText("");
        AsalJaringan.setText("");
        Keratometri.setText("");        
        PerawatanPascaOperasi.setText("");
        Catatan.setText("");  
        chkSync.setSelected(false);
    }

    private void getData() {
       if (tbObat.getSelectedRow() != -1) {
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 2).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 4).toString());
            Valid.SetTgl2(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            
            KodeDokterBedah.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString());
            NamaDokterBedah.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 7).toString());
            KodeDokterAnestesi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 8).toString());
            NamaDokterAnestesi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 9).toString());

            KdAsistenBedah.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 10).toString());
            NmPetugasRuangan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 11).toString());
            KdPenataAnestesi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 12).toString());
            NmPetugasOK.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 13).toString());

            JenisOperasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 14).toString());
            JenisAnastesi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 15).toString());
            JenisTindakan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 16).toString());
            Klasifikasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 17).toString());

            DiagnosaPrabedah.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 18).toString());
            DiagnosaPascabedah.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 19).toString());
            VOD.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 20).toString());
            VOS.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 21).toString());
            Tindakan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 22).toString());
            MetodeOperatif.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 23).toString());
            
            // Kondisi mata (checkbox)
            Corneal.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 24).toString().equals("Ya"));
            Myopia.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 25).toString().equals("Ya"));
            Glaucoma.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 26).toString().equals("Ya"));
            Synconia.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 27).toString().equals("Ya"));
            PXE.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 28).toString().equals("Ya"));
            Retinal.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 29).toString().equals("Ya"));
            Shallow.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 30).toString().equals("Ya"));
            Subluxated.setSelected(tbObat.getValueAt(tbObat.getSelectedRow(), 31).toString().equals("Ya"));

            // Waktu operasi
            Valid.SetTgl2(TanggalJamMulaiOperasi, tbObat.getValueAt(tbObat.getSelectedRow(), 32).toString());
            Valid.SetTgl2(TanggalJamSelesaiOperasi, tbObat.getValueAt(tbObat.getSelectedRow(), 33).toString());
            LamaPembedahan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 34).toString());

            // Antibiotik
            Antibiotik.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 35).toString());
            Valid.SetTgl2(TanggalJamAntibiotik, tbObat.getValueAt(tbObat.getSelectedRow(), 36).toString());
            JenisAntibiotik.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 37).toString());

            // Anestesi
            PosisiPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 38).toString());
            Valid.SetTgl2(TanggalJamMulaiAnestesi, tbObat.getValueAt(tbObat.getSelectedRow(), 39).toString());
            Valid.SetTgl2(TanggalJamSelesaiAnestesi, tbObat.getValueAt(tbObat.getSelectedRow(), 40).toString());
            DurasiAnastesi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 41).toString());

            // Data lainnya
            Valid.SetTgl2(TanggalJamPindah, tbObat.getValueAt(tbObat.getSelectedRow(), 42).toString());
            LaporanOperasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 43).toString());
            NmImplan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 44).toString());
            SeriImplan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 45).toString());
            ThnImplan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 46).toString());
            ParbikImplan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 47).toString());
            KetImplan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 48).toString());

            // Komplikasi
            Komplikasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 49).toString());
            JumlahPerdarahan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 50).toString());
            JumlahTranfusi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 51).toString());

            // Data jaringan
            KetJaringan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 52).toString());
            Jaringan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 53).toString());
            AsalJaringan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 54).toString());
            Keratometri.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 55).toString());
            PerawatanPascaOperasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 56).toString());
            Catatan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 57).toString());
        } 
    }

    private void isRawat() {
        try {
            ps = koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,reg_periksa.tgl_registrasi "
                    + "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                    + "where reg_periksa.no_rawat=?");
            try {
                ps.setString(1, TNoRw.getText());
                rs = ps.executeQuery();
                if (rs.next()) {
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                    TPasien.setText(rs.getString("nm_pasien"));
                    JK.setText(rs.getString("jk"));
                    TglLahir.setText(rs.getString("tgl_lahir"));
                }
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }
    }

    public void setNoRm(String norwt, Date tgl2) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari2.setDate(tgl2);
        isRawat();
        ChkInput.setSelected(true);
        isForm();
        runBackground(() ->tampil());
    }

    public void setNoRm(String norwt, Date tgl2, String KodeDokter, String NamaDokter, String Operasi) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari2.setDate(tgl2);
        isRawat();
        ChkInput.setSelected(true);
        isForm();
        KodeDokterBedah.setText(KodeDokter);
        NamaDokterBedah.setText(NamaDokter);
        Tindakan.setText(Operasi);
    }
    
    public void setNoRmDanAmbilData(String norwt, Date tgl2, Date tgl3, String prabedah, String pascabedah) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari2.setDate(tgl2);
        //Tanggal.setDate(tgl2);
        TanggalJamMulaiOperasi.setDate(tgl2);
        TanggalJamSelesaiOperasi.setDate(tgl3);
        DiagnosaPrabedah.setText(prabedah);
        DiagnosaPascabedah.setText(pascabedah);     
        btnDokterAnestesi.setEnabled(false);
        btnPetugasRuangan.setEnabled(false);
        btnPetugasOK.setEnabled(false);
        TanggalJamMulaiOperasi.setEnabled(false);
        TanggalJamSelesaiOperasi.setEnabled(false);
        isRawat();
        ChkInput.setSelected(true);
        isForm();
        ambilData();
    }

    private void isForm() {
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,300));
            FormInput.setVisible(true);      
            ChkInput.setVisible(true);
        }else if(ChkInput.isSelected()==false){           
            ChkInput.setVisible(false);            
            PanelInput.setPreferredSize(new Dimension(WIDTH,20));
            FormInput.setVisible(false);      
            ChkInput.setVisible(true);
        }
    }

    public void isCek() {
        BtnSimpan.setEnabled(akses.getpenilaian_awal_medis_ralan_mata());
        BtnHapus.setEnabled(akses.getpenilaian_awal_medis_ralan_mata());
        BtnEdit.setEnabled(akses.getpenilaian_awal_medis_ralan_mata());
        BtnPrint.setEnabled(akses.getpenilaian_awal_medis_ralan_mata());
        if(akses.getjml2()>=1){
            KodeDokterBedah.setEditable(false);
            btnDokterBedah.setEnabled(false);
            KodeDokterBedah.setText(akses.getkode());
            NamaDokterBedah.setText(dokter.tampil3(KodeDokterBedah.getText()));
            if(NamaDokterBedah.getText().equals("")){
                KodeDokterBedah.setText("");
                JOptionPane.showMessageDialog(null,"User login bukan Dokter...!!");
            }
        } 
    }
    
    public boolean cekKesesuaianDokterBedah() {
        boolean isSesuai = true;
        
        // Jika yang login adalah admin utama, langsung return true tanpa pengecekan
        if(akses.getjml1()>=1) { // Asumsi 0 adalah role untuk admin utama
            return true;
        }


        try {
            if (TanggalJamMulaiOperasi.getDate() != null && !TNoRw.getText().trim().isEmpty()) {
                String tglFormatted = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(TanggalJamMulaiOperasi.getDate());
                String sql = "SELECT operator1 FROM operasi WHERE no_rawat=? AND tgl_operasi=?";
                PreparedStatement ps = koneksi.prepareStatement(sql);
                ps.setString(1, TNoRw.getText().trim());
                ps.setString(2, tglFormatted);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String operator1 = rs.getString("operator1");
                    if (!KodeDokterBedah.getText().equals(operator1)) {
                        JOptionPane.showMessageDialog(null, 
                            "Peringatan: Dokter yang login (" + NamaDokterBedah.getText() + 
                            ") tidak sesuai dengan data operator1 di data operasi!");
                        isSesuai = false;

                        // Nonaktifkan tombol-tombol
                        BtnSimpan.setEnabled(false);
                        BtnHapus.setEnabled(false);
                        BtnEdit.setEnabled(false);
                    }
                }

                rs.close();
                ps.close();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error saat memeriksa data operator1: " + e.getMessage());
            isSesuai = false;
        }

        return isSesuai;
    }

    private void ganti() {
        if(Sequel.mengedittf("laporan_operasi_mata_casemix","tanggal=? and no_rawat=?","no_rawat=?,tanggal=?,"+
                   "kddokterbedah=?,kddokteranestesi=?,asistenbedah=?,asistenanestesi=?,jenisoperasi=?, jenisanestesi=?, jenistindakan=?, klasifikasi=?,"+
                   "diagnosaprabedah=?,diagnosapascabedah=?,vod=?,vos=?,tindakan=?,metode=?,"+
                   "corneal=?,myopia=?,glaucoma=?,synconia=?,pxe=?,retinal=?,shallow=?,subluxated=?,"+
                   "jammulaioperasi=?,jamselesaioperasi=?,lama=?,antibiotik=?,jamantibiotik=?,jenisantibiotik=?,posisi=?,"+
                   "jammulaianestesi=?,jamselesaianestesi=?,lamaanestesi=?,jampindah=?,uraian=?,"+
                   "namaimplan=?,noseriimplan=?,tahunimplan=?,produkimplan=?,ketimplan=?,"+
                   "komplikasi=?,perdarahan=?,transfusi=?,dikirim=?,dikirimket=?,asaljaringan=?,keratometri=?,instruksipascaop=?,catatan=?",52,new String[]{ 
                TNoRw.getText(), Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Tanggal.getSelectedItem().toString().substring(11, 19), KodeDokterBedah.getText(),
                KodeDokterAnestesi.getText(), KdAsistenBedah.getText(), KdPenataAnestesi.getText(), JenisOperasi.getSelectedItem().toString(), JenisAnastesi.getText(), JenisTindakan.getSelectedItem().toString(), Klasifikasi.getSelectedItem().toString(),
                DiagnosaPrabedah.getText(), DiagnosaPascabedah.getText(), VOD.getText(), VOS.getText(), Tindakan.getText(), MetodeOperatif.getText(), Corneal.isSelected() ? "1" : "0", Myopia.isSelected() ? "1" : "0", Glaucoma.isSelected() ? "1" : "0",
                Synconia.isSelected() ? "1" : "0", PXE.isSelected() ? "1" : "0", Retinal.isSelected() ? "1" : "0", Shallow.isSelected() ? "1" : "0", Subluxated.isSelected() ? "1" : "0",
                Valid.SetTgl(TanggalJamMulaiOperasi.getSelectedItem() + "") + " " + TanggalJamMulaiOperasi.getSelectedItem().toString().substring(11, 19),
                Valid.SetTgl(TanggalJamSelesaiOperasi.getSelectedItem() + "") + " " + TanggalJamSelesaiOperasi.getSelectedItem().toString().substring(11, 19),
                LamaPembedahan.getText(), Antibiotik.getSelectedItem().toString(),Valid.SetTgl(TanggalJamAntibiotik.getSelectedItem() + "") + " " + TanggalJamAntibiotik.getSelectedItem().toString().substring(11, 19),
                JenisAntibiotik.getText(), PosisiPasien.getText(), Valid.SetTgl(TanggalJamMulaiAnestesi.getSelectedItem() + "") + " " + TanggalJamMulaiAnestesi.getSelectedItem().toString().substring(11, 19),
                Valid.SetTgl(TanggalJamSelesaiAnestesi.getSelectedItem() + "") + " " + TanggalJamSelesaiAnestesi.getSelectedItem().toString().substring(11, 19), DurasiAnastesi.getText(),
                Valid.SetTgl(TanggalJamPindah.getSelectedItem() + "") + " " + TanggalJamPindah.getSelectedItem().toString().substring(11, 19),
                LaporanOperasi.getText(), NmImplan.getText(), SeriImplan.getText(), ThnImplan.getText(), ParbikImplan.getText(), KetImplan.getText(),
                Komplikasi.getText(), JumlahPerdarahan.getText(), JumlahTranfusi.getText(),
                KetJaringan.getSelectedItem().toString(), Jaringan.getSelectedItem().toString(), AsalJaringan.getText(), Keratometri.getText(), PerawatanPascaOperasi.getText(), Catatan.getText(),
                tbObat.getValueAt(tbObat.getSelectedRow(),5).toString(), tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
            })==true){
            JOptionPane.showMessageDialog(null,"Laporan Berhasil DiGanti..!!");
            tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
            tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),3);
            tbObat.setValueAt(JK.getText(),tbObat.getSelectedRow(),4);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " + Tanggal.getSelectedItem().toString().substring(11, 19), tbObat.getSelectedRow(), 5);
            tbObat.setValueAt(KodeDokterBedah.getText(), tbObat.getSelectedRow(), 6);
            tbObat.setValueAt(NamaDokterBedah.getText(), tbObat.getSelectedRow(), 7);
            tbObat.setValueAt(KodeDokterAnestesi.getText(), tbObat.getSelectedRow(), 8);
            tbObat.setValueAt(NamaDokterAnestesi.getText(), tbObat.getSelectedRow(), 9);
            tbObat.setValueAt(KdAsistenBedah.getText(), tbObat.getSelectedRow(), 10);
            tbObat.setValueAt(NmPetugasRuangan.getText(), tbObat.getSelectedRow(), 11);
            tbObat.setValueAt(KdPenataAnestesi.getText(), tbObat.getSelectedRow(), 12);
            tbObat.setValueAt(NmPetugasOK.getText(), tbObat.getSelectedRow(), 13);
            tbObat.setValueAt(JenisOperasi.getSelectedItem().toString(), tbObat.getSelectedRow(), 14);
            tbObat.setValueAt(JenisAnastesi.getText(), tbObat.getSelectedRow(), 15);
            tbObat.setValueAt(JenisTindakan.getSelectedItem().toString(), tbObat.getSelectedRow(), 16);
            tbObat.setValueAt(Klasifikasi.getSelectedItem().toString(), tbObat.getSelectedRow(), 17);
            tbObat.setValueAt(DiagnosaPrabedah.getText(), tbObat.getSelectedRow(), 18);
            tbObat.setValueAt(DiagnosaPascabedah.getText(), tbObat.getSelectedRow(), 19);
            tbObat.setValueAt(VOD.getText(), tbObat.getSelectedRow(), 20);
            tbObat.setValueAt(VOS.getText(), tbObat.getSelectedRow(), 21);
            tbObat.setValueAt(Tindakan.getText(), tbObat.getSelectedRow(), 22);
            tbObat.setValueAt(MetodeOperatif.getText(), tbObat.getSelectedRow(), 23);
            tbObat.setValueAt(Corneal.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 24);
            tbObat.setValueAt(Myopia.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 25);
            tbObat.setValueAt(Glaucoma.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 26);
            tbObat.setValueAt(Synconia.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 27);
            tbObat.setValueAt(PXE.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 28);
            tbObat.setValueAt(Retinal.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 29);
            tbObat.setValueAt(Shallow.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 30);
            tbObat.setValueAt(Subluxated.isSelected() ? "Ya" : "Tidak", tbObat.getSelectedRow(), 31);
            
            // Update waktu operasi dan lainnya
            tbObat.setValueAt(Valid.SetTgl(TanggalJamMulaiOperasi.getSelectedItem() + "") + " " + 
                             TanggalJamMulaiOperasi.getSelectedItem().toString().substring(11, 19), 
                             tbObat.getSelectedRow(), 32);
            tbObat.setValueAt(Valid.SetTgl(TanggalJamSelesaiOperasi.getSelectedItem() + "") + " " + 
                             TanggalJamSelesaiOperasi.getSelectedItem().toString().substring(11, 19), 
                             tbObat.getSelectedRow(), 33);
            tbObat.setValueAt(LamaPembedahan.getText(), tbObat.getSelectedRow(), 34);

            // Update data antibiotik
            tbObat.setValueAt(Antibiotik.getSelectedItem().toString(), tbObat.getSelectedRow(), 35);
            tbObat.setValueAt(Valid.SetTgl(TanggalJamAntibiotik.getSelectedItem() + "") + " " + 
                             TanggalJamAntibiotik.getSelectedItem().toString().substring(11, 19), 
                             tbObat.getSelectedRow(), 36);
            tbObat.setValueAt(JenisAntibiotik.getText(), tbObat.getSelectedRow(), 37);

            // Update data anestesi
            tbObat.setValueAt(PosisiPasien.getText(), tbObat.getSelectedRow(), 38);
            tbObat.setValueAt(Valid.SetTgl(TanggalJamMulaiAnestesi.getSelectedItem() + "") + " " + 
                             TanggalJamMulaiAnestesi.getSelectedItem().toString().substring(11, 19), 
                             tbObat.getSelectedRow(), 39);
            tbObat.setValueAt(Valid.SetTgl(TanggalJamSelesaiAnestesi.getSelectedItem() + "") + " " + 
                             TanggalJamSelesaiAnestesi.getSelectedItem().toString().substring(11, 19), 
                             tbObat.getSelectedRow(), 40);
            tbObat.setValueAt(DurasiAnastesi.getText(), tbObat.getSelectedRow(), 41);

            // Update data lainnya
            tbObat.setValueAt(Valid.SetTgl(TanggalJamPindah.getSelectedItem() + "") + " " + 
                             TanggalJamPindah.getSelectedItem().toString().substring(11, 19), 
                             tbObat.getSelectedRow(), 42);
            tbObat.setValueAt(LaporanOperasi.getText(), tbObat.getSelectedRow(), 43);
            tbObat.setValueAt(NmImplan.getText(), tbObat.getSelectedRow(), 44);
            tbObat.setValueAt(SeriImplan.getText(), tbObat.getSelectedRow(), 45);
            tbObat.setValueAt(ThnImplan.getText(), tbObat.getSelectedRow(), 46);
            tbObat.setValueAt(ParbikImplan.getText(), tbObat.getSelectedRow(), 47);
            tbObat.setValueAt(KetImplan.getText(), tbObat.getSelectedRow(), 48);

            // Update komplikasi
            tbObat.setValueAt(Komplikasi.getText(), tbObat.getSelectedRow(), 49);
            tbObat.setValueAt(JumlahPerdarahan.getText(), tbObat.getSelectedRow(), 50);
            tbObat.setValueAt(JumlahTranfusi.getText(), tbObat.getSelectedRow(), 51);

            // Update data jaringan dan lainnya
            tbObat.setValueAt(KetJaringan.getSelectedItem().toString(), tbObat.getSelectedRow(), 52);
            tbObat.setValueAt(Jaringan.getSelectedItem().toString(), tbObat.getSelectedRow(), 53);
            tbObat.setValueAt(AsalJaringan.getText(), tbObat.getSelectedRow(), 54);
            tbObat.setValueAt(Keratometri.getText(), tbObat.getSelectedRow(), 55);
            tbObat.setValueAt(PerawatanPascaOperasi.getText(), tbObat.getSelectedRow(), 56);
            tbObat.setValueAt(Catatan.getText(), tbObat.getSelectedRow(), 57);
            if (ckbtemplate.isSelected()) {
                    simpanSebagaiTemplate();
                }
            emptTeks();
        } else {
            JOptionPane.showMessageDialog(null, "Gagal mengganti laporan. Silakan coba lagi.");
        }
    }
    
    private void hapus() {
        if (Sequel.queryu2tf("delete from laporan_operasi_mata_casemix where no_rawat=? and tanggal=?", 2, new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString(), tbObat.getValueAt(tbObat.getSelectedRow(), 5).toString()
        }) == true) {
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText("" + tabMode.getRowCount());
            emptTeks();
        } else {
            JOptionPane.showMessageDialog(null, "Gagal menghapus..!!");
        }
    }
    
    public void ambilData() {
        try {
            if (TanggalJamMulaiOperasi.getDate() == null || TNoRw.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data tanggal atau No.Rawat kosong!");
                return;
            }

            String tglFormatted = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(TanggalJamMulaiOperasi.getDate());
            String sql = "SELECT * FROM operasi WHERE no_rawat=? AND tgl_operasi=?";
            PreparedStatement ps = koneksi.prepareStatement(sql);
            ps.setString(1, TNoRw.getText().trim());
            ps.setString(2, tglFormatted);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                //String operator = rs.getString("operator1");
                String anestesi = rs.getString("dokter_anestesi");
                String asisten = rs.getString("asisten_operator1");
                String asistenanestesi = rs.getString("asisten_anestesi");
                String kategori = rs.getString("kategori");
                String jenis = rs.getString("jenis_anasthesi");

                //KodeDokterBedah.setText(operator);
                KodeDokterAnestesi.setText(anestesi);
                KdAsistenBedah.setText(asisten);
                KdPenataAnestesi.setText(asistenanestesi);
                JenisOperasi.setSelectedItem(kategori);
                JenisAnastesi.setText(jenis);

                //NamaDokterBedah.setText(getNamaPegawai(operator));
                NamaDokterAnestesi.setText(getNamaPegawai(anestesi));
                NmPetugasRuangan.setText(getNamaPegawai(asisten));
                NmPetugasOK.setText(getNamaPegawai(asistenanestesi));
                
            } else {
                JOptionPane.showMessageDialog(null, "Data operasi tidak ditemukan.");
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    private String getNamaPegawai(String nik) {
        try {
            PreparedStatement ps = koneksi.prepareStatement("SELECT nama FROM pegawai WHERE nik=?");
            ps.setString(1, nik);
            ResultSet rs = ps.executeQuery();
            String nama = rs.next() ? rs.getString("nama") : "-";
            rs.close();
            ps.close();
            return nama;
        } catch (Exception e) {
            return "-";
        }
    }
    
    private void openCariPetugas(int pilihan) {
        this.pilihan = pilihan;
        akses.setform("RMLaporanOperasiMata");
        petugas.isCek();
        petugas.setSize(983, internalFrame1.getHeight() - 40);
        petugas.setLocationRelativeTo(internalFrame1);
        petugas.setAlwaysOnTop(false);
        petugas.setVisible(true);
    }

    private void openCariDokter(int pilihan) {
        this.pilihan = pilihan;
        akses.setform("RMLaporanOperasiMata");
        dokter.isCek();
        dokter.setSize(983, internalFrame1.getHeight() - 40);
        dokter.setLocationRelativeTo(internalFrame1);
        dokter.setAlwaysOnTop(false);
        dokter.setVisible(true);
    }
    
    private void runBackground(Runnable task) {
        if (ceksukses) return;
        if (executor.isShutdown() || executor.isTerminated()) return;
        if (!isDisplayable()) return;

        ceksukses = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        try {
            executor.submit(() -> {
                try {
                    task.run();
                } finally {
                    ceksukses = false;
                    SwingUtilities.invokeLater(() -> {
                        if (isDisplayable()) {
                            setCursor(Cursor.getDefaultCursor());
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ex) {
            ceksukses = false;
        }
    }
    
    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }

    
}
