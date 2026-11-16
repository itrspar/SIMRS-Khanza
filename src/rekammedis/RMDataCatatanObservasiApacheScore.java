/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package rekammedis;

import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.event.WindowAdapter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import kepegawaian.DlgCariPetugas;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Base64;



/**
 *
 * @author perpustakaan
 */
public final class RMDataCatatanObservasiApacheScore extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;    
    private DlgCariPetugas petugas;   
    private String TANGGALMUNDUR="yes";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMDataCatatanObservasiApacheScore(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

       tabMode = new DefaultTableModel(null, new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir","Tgl.Obser","Jam Obser",
            "Suhu(°C)","MAP(mmHg)","HR(x/menit)","RR(x/menit)","FiO2(%)","PaO2(mmHg)","pH",
            "Natrium(mmol/L)","Kalium(mmol/L)","Kreatinin(mg/dL)","Hematokrit(%)","Leukosit(/mm3)","GCS","Chronic Health",
            "Skor Suhu","Skor MAP","Skor Nadi","Skor Respirasi","Skor Oksigenasi","Skor pH",
            "Skor Natrium","Skor Kalium","Skor Kreatinin","Skor Hematokrit","Skor Leukosit","Skor GCS",
            "Skor Umur","Skor Chronic Health","Total APS","Total APACHE","Estimasi Mortalitas","Kategori Risiko",
            "NIP","Nama Petugas"
        }){
            @Override 
            public boolean isCellEditable(int rowIndex, int colIndex){ 
                return false; 
            }
        };
        tbObat.setModel(tabMode);

        // Atur ukuran kolom sesuai kebutuhan
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < tbObat.getColumnCount(); i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){ column.setPreferredWidth(105); }
            else if(i==1){ column.setPreferredWidth(65); }
            else if(i==2){ column.setPreferredWidth(160); }
            else if(i==3){ column.setPreferredWidth(35); }
            else if(i==4){ column.setPreferredWidth(20); }
            else if(i==5){ column.setPreferredWidth(65); }
            else if(i==6){ column.setPreferredWidth(65); }
            else if(i==7){ column.setPreferredWidth(60); }
            else if(i==8){ column.setPreferredWidth(50); }
            else if(i==9){ column.setPreferredWidth(65); }
            else if(i==10){ column.setPreferredWidth(65); }
            else if(i==11){ column.setPreferredWidth(65); }
            else if(i==12){ column.setPreferredWidth(55); }
            else if(i==13){ column.setPreferredWidth(65); }
            else if(i==14){ column.setPreferredWidth(50); }
            else if(i==15){ column.setPreferredWidth(65); }
            else if(i==16){ column.setPreferredWidth(65); }
            else if(i==17){ column.setPreferredWidth(65); }
            else if(i==18){ column.setPreferredWidth(65); }
            else if(i==19){ column.setPreferredWidth(50); }
            else if(i==20){ column.setPreferredWidth(55); }
            else if(i==21){ column.setPreferredWidth(55); }
            else if(i==22){ column.setPreferredWidth(55); }
            else if(i==23){ column.setPreferredWidth(55); }
            else if(i==24){ column.setPreferredWidth(55); }
            else if(i==25){ column.setPreferredWidth(55); }
            else if(i==26){ column.setPreferredWidth(55); }
            else if(i==27){ column.setPreferredWidth(55); }
            else if(i==28){ column.setPreferredWidth(55); }
            else if(i==29){ column.setPreferredWidth(55); }
            else if(i==30){ column.setPreferredWidth(55); }
            else if(i==31){ column.setPreferredWidth(55); }
            else if(i==32){ column.setPreferredWidth(55); }
            else if(i==33){ column.setPreferredWidth(55); }
            else if(i==34){ column.setPreferredWidth(65); }
            else if(i==35){ column.setPreferredWidth(65); }
            else if(i==36){ column.setPreferredWidth(90); }
            else if(i==37){ column.setPreferredWidth(90); }
            else if(i==38){ column.setPreferredWidth(100); }
            else if(i==39){ column.setPreferredWidth(160); }   
            else if(i==40){ column.setPreferredWidth(160); } 
        }

        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        NIP.setDocument(new batasInput((byte)20).getKata(NIP));
        // Set input limitations for numeric fields
        txtSuhuTubuh.setDocument(new batasInput((byte) 5).getOnlyAngka(txtSuhuTubuh));
        txtMAP.setDocument(new batasInput((byte) 3).getOnlyAngka(txtMAP));
        txtNadi.setDocument(new batasInput((byte) 3).getOnlyAngka(txtNadi));
        txtRespirasi.setDocument(new batasInput((byte) 2).getOnlyAngka(txtRespirasi));
        txtFiO2.setDocument(new batasInput((byte) 3).getOnlyAngka(txtFiO2));
        txtPaO2.setDocument(new batasInput((byte) 5).getOnlyAngka(txtPaO2));
        txtpH.setDocument(new batasInput((byte) 4).getOnlyAngka(txtpH));
        txtNatrium.setDocument(new batasInput((byte) 3).getOnlyAngka(txtNatrium));
        txtKalium.setDocument(new batasInput((byte) 4).getOnlyAngka(txtKalium));
        txtKreatinin.setDocument(new batasInput((byte) 4).getOnlyAngka(txtKreatinin));
        txtHematokrit.setDocument(new batasInput((byte) 2).getOnlyAngka(txtHematokrit));
        txtLeukosit.setDocument(new batasInput((byte) 5).getOnlyAngka(txtLeukosit));
        txtGCS.setDocument(new batasInput((byte) 2).getOnlyAngka(txtGCS));              
             
        ChkInput.setSelected(false);
        isForm();
        jam();
        
        try {
            TANGGALMUNDUR=koneksiDB.TANGGALMUNDUR();
        } catch (Exception e) {
            TANGGALMUNDUR="yes";
        }
    }


    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnPengkajianApacheIIScore = new javax.swing.JMenuItem();
        JK = new widget.TextBox();
        Umur = new widget.TextBox();
        TanggalRegistrasi = new widget.TextBox();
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
        Tanggal = new widget.Tanggal();
        TNoRM = new widget.TextBox();
        jLabel16 = new widget.Label();
        Jam = new widget.ComboBox();
        Menit = new widget.ComboBox();
        Detik = new widget.ComboBox();
        ChkKejadian = new widget.CekBox();
        jLabel18 = new widget.Label();
        NIP = new widget.TextBox();
        NamaPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jLabel17 = new widget.Label();
        txtNadi = new widget.TextBox();
        jLabel20 = new widget.Label();
        jLabel22 = new widget.Label();
        txtSuhuTubuh = new widget.TextBox();
        txtMAP = new widget.TextBox();
        jLabel26 = new widget.Label();
        jLabel27 = new widget.Label();
        SkorSuhu = new widget.TextBox();
        jLabel28 = new widget.Label();
        jLabel42 = new widget.Label();
        cmbChronicHealth = new widget.ComboBox();
        jLabel31 = new widget.Label();
        jLabel14 = new widget.Label();
        jLabel15 = new widget.Label();
        jLabel45 = new widget.Label();
        SkorMAP = new widget.TextBox();
        jLabel46 = new widget.Label();
        SkorNadi = new widget.TextBox();
        txtPaO2 = new widget.TextBox();
        jLabel48 = new widget.Label();
        jLabel49 = new widget.Label();
        txtRespirasi = new widget.TextBox();
        txtFiO2 = new widget.TextBox();
        jLabel50 = new widget.Label();
        SkorRespirasi = new widget.TextBox();
        jLabel52 = new widget.Label();
        jLabel53 = new widget.Label();
        jLabel55 = new widget.Label();
        SkorOksigenasi = new widget.TextBox();
        jLabel54 = new widget.Label();
        txtpH = new widget.TextBox();
        txtNatrium = new widget.TextBox();
        SkorpH = new widget.TextBox();
        jLabel57 = new widget.Label();
        jLabel58 = new widget.Label();
        jLabel59 = new widget.Label();
        SkorNatrium = new widget.TextBox();
        jLabel25 = new widget.Label();
        txtKalium = new widget.TextBox();
        jLabel47 = new widget.Label();
        SkorKalium = new widget.TextBox();
        jLabel51 = new widget.Label();
        jLabel56 = new widget.Label();
        jLabel60 = new widget.Label();
        jLabel61 = new widget.Label();
        txtKreatinin = new widget.TextBox();
        txtHematokrit = new widget.TextBox();
        SkorKreatinin = new widget.TextBox();
        jLabel62 = new widget.Label();
        jLabel63 = new widget.Label();
        jLabel64 = new widget.Label();
        SkorHematokrit = new widget.TextBox();
        jLabel65 = new widget.Label();
        txtLeukosit = new widget.TextBox();
        jLabel66 = new widget.Label();
        SkorLeukosit = new widget.TextBox();
        jLabel67 = new widget.Label();
        jLabel68 = new widget.Label();
        jLabel70 = new widget.Label();
        txtGCS = new widget.TextBox();
        SkorUmur = new widget.TextBox();
        SkorGCS = new widget.TextBox();
        jLabel71 = new widget.Label();
        jLabel72 = new widget.Label();
        jLabel73 = new widget.Label();
        SkorChronicHealth = new widget.TextBox();
        jLabel75 = new widget.Label();
        TotalAPS = new widget.TextBox();
        EstimasiMortalitas = new widget.TextBox();
        TotalAPACHE = new widget.TextBox();
        jLabel76 = new widget.Label();
        jLabel77 = new widget.Label();
        jLabel78 = new widget.Label();
        jLabel79 = new widget.Label();
        KategoriRisiko = new widget.TextBox();
        jLabel80 = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPengkajianApacheIIScore.setBackground(new java.awt.Color(255, 255, 254));
        MnPengkajianApacheIIScore.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPengkajianApacheIIScore.setForeground(new java.awt.Color(50, 50, 50));
        MnPengkajianApacheIIScore.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPengkajianApacheIIScore.setText("Formulir Pengkajian Apache II Score");
        MnPengkajianApacheIIScore.setName("MnPengkajianApacheIIScore"); // NOI18N
        MnPengkajianApacheIIScore.setPreferredSize(new java.awt.Dimension(260, 26));
        MnPengkajianApacheIIScore.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPengkajianApacheIIScoreActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPengkajianApacheIIScore);

        JK.setHighlighter(null);
        JK.setName("JK"); // NOI18N

        Umur.setHighlighter(null);
        Umur.setName("Umur"); // NOI18N

        TanggalRegistrasi.setHighlighter(null);
        TanggalRegistrasi.setName("TanggalRegistrasi"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Apache II Score Calculator - Acute Physiology and Chronic Health Evalution II ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "30-08-2025" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "30-08-2025" }));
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
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 200));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 336));
        FormInput.setLayout(null);

        jLabel4.setText("No.Rawat :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 10, 80, 23);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(84, 10, 136, 23);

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

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "30-08-2025" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(84, 40, 90, 23);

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

        jLabel16.setText("Tanggal :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(0, 40, 80, 23);

        Jam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        Jam.setName("Jam"); // NOI18N
        Jam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamKeyPressed(evt);
            }
        });
        FormInput.add(Jam);
        Jam.setBounds(178, 40, 62, 23);

        Menit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Menit.setName("Menit"); // NOI18N
        Menit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenitKeyPressed(evt);
            }
        });
        FormInput.add(Menit);
        Menit.setBounds(243, 40, 62, 23);

        Detik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Detik.setName("Detik"); // NOI18N
        Detik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DetikKeyPressed(evt);
            }
        });
        FormInput.add(Detik);
        Detik.setBounds(308, 40, 62, 23);

        ChkKejadian.setBorder(null);
        ChkKejadian.setSelected(true);
        ChkKejadian.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkKejadian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setName("ChkKejadian"); // NOI18N
        FormInput.add(ChkKejadian);
        ChkKejadian.setBounds(373, 40, 23, 23);

        jLabel18.setText("Petugas :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(400, 40, 70, 23);

        NIP.setEditable(false);
        NIP.setHighlighter(null);
        NIP.setName("NIP"); // NOI18N
        NIP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NIPKeyPressed(evt);
            }
        });
        FormInput.add(NIP);
        NIP.setBounds(474, 40, 94, 23);

        NamaPetugas.setEditable(false);
        NamaPetugas.setName("NamaPetugas"); // NOI18N
        FormInput.add(NamaPetugas);
        NamaPetugas.setBounds(570, 40, 187, 23);

        btnPetugas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPetugas.setMnemonic('2');
        btnPetugas.setToolTipText("ALt+2");
        btnPetugas.setName("btnPetugas"); // NOI18N
        btnPetugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPetugasActionPerformed(evt);
            }
        });
        btnPetugas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnPetugasKeyPressed(evt);
            }
        });
        FormInput.add(btnPetugas);
        btnPetugas.setBounds(761, 40, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(625, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(689, 10, 100, 23);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel17.setText("/mnt");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(800, 120, 50, 23);

        txtNadi.setFocusTraversalPolicyProvider(true);
        txtNadi.setName("txtNadi"); // NOI18N
        txtNadi.setPreferredSize(new java.awt.Dimension(25, 26));
        txtNadi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNadiKeyReleased(evt);
            }
        });
        FormInput.add(txtNadi);
        txtNadi.setBounds(740, 120, 50, 23);

        jLabel20.setText("Nadi :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(690, 120, 40, 23);

        jLabel22.setText("Suhu :");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(60, 120, 40, 23);

        txtSuhuTubuh.setFocusTraversalPolicyProvider(true);
        txtSuhuTubuh.setName("txtSuhuTubuh"); // NOI18N
        txtSuhuTubuh.setPreferredSize(new java.awt.Dimension(25, 26));
        txtSuhuTubuh.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSuhuTubuhKeyReleased(evt);
            }
        });
        FormInput.add(txtSuhuTubuh);
        txtSuhuTubuh.setBounds(110, 120, 50, 23);

        txtMAP.setFocusTraversalPolicyProvider(true);
        txtMAP.setName("txtMAP"); // NOI18N
        txtMAP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMAPKeyReleased(evt);
            }
        });
        FormInput.add(txtMAP);
        txtMAP.setBounds(400, 120, 50, 23);

        jLabel26.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel26.setText("°C");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(170, 120, 30, 23);

        jLabel27.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel27.setText("mmHg");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(460, 120, 40, 23);

        SkorSuhu.setBackground(new java.awt.Color(255, 255, 51));
        SkorSuhu.setFocusTraversalPolicyProvider(true);
        SkorSuhu.setName("SkorSuhu"); // NOI18N
        SkorSuhu.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorSuhuKeyPressed(evt);
            }
        });
        FormInput.add(SkorSuhu);
        SkorSuhu.setBounds(260, 120, 40, 23);

        jLabel28.setText("Skor :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(210, 120, 40, 23);

        jLabel42.setText("Chronic Health :");
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(500, 240, 100, 23);

        cmbChronicHealth.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak ada", "Non-operatif atau post-operatif emergency", "Post-operatif elektif" }));
        cmbChronicHealth.setName("cmbChronicHealth"); // NOI18N
        cmbChronicHealth.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbChronicHealthItemStateChanged(evt);
            }
        });
        FormInput.add(cmbChronicHealth);
        cmbChronicHealth.setBounds(610, 240, 240, 23);

        jLabel31.setText("MAP :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(350, 120, 40, 23);

        jLabel14.setText("*Gunakan nilai terburuk dalam 24 jam pertama masuk ICU");
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(10, 90, 310, 23);

        jLabel15.setText("Apache II Score Calculator - Acute Physiology and Chronic Health Evaluation");
        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(0, 70, 440, 23);

        jLabel45.setText("Skor :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(560, 120, 40, 23);

        SkorMAP.setBackground(new java.awt.Color(255, 255, 0));
        SkorMAP.setFocusTraversalPolicyProvider(true);
        SkorMAP.setName("SkorMAP"); // NOI18N
        SkorMAP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorMAPKeyPressed(evt);
            }
        });
        FormInput.add(SkorMAP);
        SkorMAP.setBounds(610, 120, 40, 23);

        jLabel46.setText("Skor :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(850, 120, 40, 23);

        SkorNadi.setBackground(new java.awt.Color(255, 255, 0));
        SkorNadi.setFocusTraversalPolicyProvider(true);
        SkorNadi.setName("SkorNadi"); // NOI18N
        SkorNadi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorNadiKeyPressed(evt);
            }
        });
        FormInput.add(SkorNadi);
        SkorNadi.setBounds(900, 120, 40, 23);

        txtPaO2.setFocusTraversalPolicyProvider(true);
        txtPaO2.setName("txtPaO2"); // NOI18N
        txtPaO2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPaO2KeyReleased(evt);
            }
        });
        FormInput.add(txtPaO2);
        txtPaO2.setBounds(500, 150, 50, 23);

        jLabel48.setText("mEq/L");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(790, 180, 40, 23);

        jLabel49.setText("Respirasi :");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(20, 150, 80, 23);

        txtRespirasi.setFocusTraversalPolicyProvider(true);
        txtRespirasi.setName("txtRespirasi"); // NOI18N
        txtRespirasi.setPreferredSize(new java.awt.Dimension(25, 26));
        txtRespirasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtRespirasiKeyReleased(evt);
            }
        });
        FormInput.add(txtRespirasi);
        txtRespirasi.setBounds(110, 150, 50, 23);

        txtFiO2.setFocusTraversalPolicyProvider(true);
        txtFiO2.setName("txtFiO2"); // NOI18N
        txtFiO2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFiO2KeyReleased(evt);
            }
        });
        FormInput.add(txtFiO2);
        txtFiO2.setBounds(400, 150, 50, 23);

        jLabel50.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel50.setText("mg/dl");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(170, 210, 40, 23);

        SkorRespirasi.setBackground(new java.awt.Color(255, 255, 51));
        SkorRespirasi.setFocusTraversalPolicyProvider(true);
        SkorRespirasi.setName("SkorRespirasi"); // NOI18N
        SkorRespirasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorRespirasiKeyPressed(evt);
            }
        });
        FormInput.add(SkorRespirasi);
        SkorRespirasi.setBounds(260, 150, 40, 23);

        jLabel52.setText("Skor :");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(210, 150, 40, 23);

        jLabel53.setText("FiO2 :");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(350, 150, 40, 23);

        jLabel55.setText("Skor :");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(560, 150, 40, 23);

        SkorOksigenasi.setBackground(new java.awt.Color(255, 255, 0));
        SkorOksigenasi.setFocusTraversalPolicyProvider(true);
        SkorOksigenasi.setName("SkorOksigenasi"); // NOI18N
        SkorOksigenasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorOksigenasiKeyPressed(evt);
            }
        });
        FormInput.add(SkorOksigenasi);
        SkorOksigenasi.setBounds(610, 150, 40, 23);

        jLabel54.setText("pH Arteri :");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(20, 180, 80, 23);

        txtpH.setFocusTraversalPolicyProvider(true);
        txtpH.setName("txtpH"); // NOI18N
        txtpH.setPreferredSize(new java.awt.Dimension(25, 26));
        txtpH.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtpHKeyReleased(evt);
            }
        });
        FormInput.add(txtpH);
        txtpH.setBounds(110, 180, 50, 23);

        txtNatrium.setFocusTraversalPolicyProvider(true);
        txtNatrium.setName("txtNatrium"); // NOI18N
        txtNatrium.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNatriumKeyReleased(evt);
            }
        });
        FormInput.add(txtNatrium);
        txtNatrium.setBounds(400, 180, 50, 23);

        SkorpH.setBackground(new java.awt.Color(255, 255, 51));
        SkorpH.setFocusTraversalPolicyProvider(true);
        SkorpH.setName("SkorpH"); // NOI18N
        FormInput.add(SkorpH);
        SkorpH.setBounds(260, 180, 40, 23);

        jLabel57.setText("Skor :");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(210, 180, 40, 23);

        jLabel58.setText("Natrium :");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(320, 180, 70, 23);

        jLabel59.setText("Skor :");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(560, 180, 40, 23);

        SkorNatrium.setBackground(new java.awt.Color(255, 255, 0));
        SkorNatrium.setFocusTraversalPolicyProvider(true);
        SkorNatrium.setName("SkorNatrium"); // NOI18N
        SkorNatrium.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorNatriumKeyPressed(evt);
            }
        });
        FormInput.add(SkorNatrium);
        SkorNatrium.setBounds(610, 180, 40, 23);

        jLabel25.setText("Kalium :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(680, 180, 50, 23);

        txtKalium.setFocusTraversalPolicyProvider(true);
        txtKalium.setName("txtKalium"); // NOI18N
        txtKalium.setPreferredSize(new java.awt.Dimension(25, 26));
        txtKalium.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtKaliumKeyReleased(evt);
            }
        });
        FormInput.add(txtKalium);
        txtKalium.setBounds(740, 180, 50, 23);

        jLabel47.setText("Skor :");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(850, 180, 40, 23);

        SkorKalium.setBackground(new java.awt.Color(255, 255, 0));
        SkorKalium.setFocusTraversalPolicyProvider(true);
        SkorKalium.setName("SkorKalium"); // NOI18N
        SkorKalium.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorKaliumKeyPressed(evt);
            }
        });
        FormInput.add(SkorKalium);
        SkorKalium.setBounds(900, 180, 40, 23);

        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel51.setText("PaO2 :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(460, 150, 40, 23);

        jLabel56.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel56.setText("mEq/L");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(460, 180, 40, 23);

        jLabel60.setText("/mm³");
        jLabel60.setName("jLabel60"); // NOI18N
        FormInput.add(jLabel60);
        jLabel60.setBounds(790, 210, 40, 23);

        jLabel61.setText("Kreatinin :");
        jLabel61.setName("jLabel61"); // NOI18N
        FormInput.add(jLabel61);
        jLabel61.setBounds(20, 210, 80, 23);

        txtKreatinin.setFocusTraversalPolicyProvider(true);
        txtKreatinin.setName("txtKreatinin"); // NOI18N
        txtKreatinin.setPreferredSize(new java.awt.Dimension(25, 26));
        txtKreatinin.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtKreatininKeyReleased(evt);
            }
        });
        FormInput.add(txtKreatinin);
        txtKreatinin.setBounds(110, 210, 50, 23);

        txtHematokrit.setFocusTraversalPolicyProvider(true);
        txtHematokrit.setName("txtHematokrit"); // NOI18N
        txtHematokrit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtHematokritKeyReleased(evt);
            }
        });
        FormInput.add(txtHematokrit);
        txtHematokrit.setBounds(400, 210, 50, 23);

        SkorKreatinin.setBackground(new java.awt.Color(255, 255, 51));
        SkorKreatinin.setFocusTraversalPolicyProvider(true);
        SkorKreatinin.setName("SkorKreatinin"); // NOI18N
        SkorKreatinin.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorKreatininKeyPressed(evt);
            }
        });
        FormInput.add(SkorKreatinin);
        SkorKreatinin.setBounds(260, 210, 40, 23);

        jLabel62.setText("Skor :");
        jLabel62.setName("jLabel62"); // NOI18N
        FormInput.add(jLabel62);
        jLabel62.setBounds(210, 210, 40, 23);

        jLabel63.setText("Hematokrit :");
        jLabel63.setName("jLabel63"); // NOI18N
        FormInput.add(jLabel63);
        jLabel63.setBounds(320, 210, 70, 23);

        jLabel64.setText("Skor :");
        jLabel64.setName("jLabel64"); // NOI18N
        FormInput.add(jLabel64);
        jLabel64.setBounds(560, 210, 40, 23);

        SkorHematokrit.setBackground(new java.awt.Color(255, 255, 0));
        SkorHematokrit.setFocusTraversalPolicyProvider(true);
        SkorHematokrit.setName("SkorHematokrit"); // NOI18N
        SkorHematokrit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorHematokritKeyPressed(evt);
            }
        });
        FormInput.add(SkorHematokrit);
        SkorHematokrit.setBounds(610, 210, 40, 23);

        jLabel65.setText("Leukosit :");
        jLabel65.setName("jLabel65"); // NOI18N
        FormInput.add(jLabel65);
        jLabel65.setBounds(680, 210, 50, 23);

        txtLeukosit.setFocusTraversalPolicyProvider(true);
        txtLeukosit.setName("txtLeukosit"); // NOI18N
        txtLeukosit.setPreferredSize(new java.awt.Dimension(25, 26));
        txtLeukosit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtLeukositKeyReleased(evt);
            }
        });
        FormInput.add(txtLeukosit);
        txtLeukosit.setBounds(740, 210, 50, 23);

        jLabel66.setText("Skor :");
        jLabel66.setName("jLabel66"); // NOI18N
        FormInput.add(jLabel66);
        jLabel66.setBounds(850, 210, 40, 23);

        SkorLeukosit.setBackground(new java.awt.Color(255, 255, 0));
        SkorLeukosit.setFocusTraversalPolicyProvider(true);
        SkorLeukosit.setName("SkorLeukosit"); // NOI18N
        SkorLeukosit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorLeukositKeyPressed(evt);
            }
        });
        FormInput.add(SkorLeukosit);
        SkorLeukosit.setBounds(900, 210, 40, 23);

        jLabel67.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel67.setText("%");
        jLabel67.setName("jLabel67"); // NOI18N
        FormInput.add(jLabel67);
        jLabel67.setBounds(460, 210, 20, 23);

        jLabel68.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel68.setText("/mnt");
        jLabel68.setName("jLabel68"); // NOI18N
        FormInput.add(jLabel68);
        jLabel68.setBounds(170, 150, 30, 23);

        jLabel70.setText("GCS :");
        jLabel70.setName("jLabel70"); // NOI18N
        FormInput.add(jLabel70);
        jLabel70.setBounds(20, 240, 80, 23);

        txtGCS.setFocusTraversalPolicyProvider(true);
        txtGCS.setName("txtGCS"); // NOI18N
        txtGCS.setPreferredSize(new java.awt.Dimension(25, 26));
        txtGCS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtGCSKeyReleased(evt);
            }
        });
        FormInput.add(txtGCS);
        txtGCS.setBounds(110, 240, 50, 23);

        SkorUmur.setBackground(new java.awt.Color(255, 255, 0));
        SkorUmur.setFocusTraversalPolicyProvider(true);
        SkorUmur.setName("SkorUmur"); // NOI18N
        SkorUmur.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorUmurKeyPressed(evt);
            }
        });
        FormInput.add(SkorUmur);
        SkorUmur.setBounds(400, 240, 50, 23);

        SkorGCS.setBackground(new java.awt.Color(255, 255, 51));
        SkorGCS.setFocusTraversalPolicyProvider(true);
        SkorGCS.setName("SkorGCS"); // NOI18N
        SkorGCS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorGCSKeyPressed(evt);
            }
        });
        FormInput.add(SkorGCS);
        SkorGCS.setBounds(260, 240, 40, 23);

        jLabel71.setText("Skor :");
        jLabel71.setName("jLabel71"); // NOI18N
        FormInput.add(jLabel71);
        jLabel71.setBounds(210, 240, 40, 23);

        jLabel72.setText("Skor Umur :");
        jLabel72.setName("jLabel72"); // NOI18N
        FormInput.add(jLabel72);
        jLabel72.setBounds(320, 240, 70, 23);

        jLabel73.setText("Skor :");
        jLabel73.setName("jLabel73"); // NOI18N
        FormInput.add(jLabel73);
        jLabel73.setBounds(850, 240, 40, 23);

        SkorChronicHealth.setBackground(new java.awt.Color(255, 255, 0));
        SkorChronicHealth.setFocusTraversalPolicyProvider(true);
        SkorChronicHealth.setName("SkorChronicHealth"); // NOI18N
        SkorChronicHealth.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorChronicHealthKeyPressed(evt);
            }
        });
        FormInput.add(SkorChronicHealth);
        SkorChronicHealth.setBounds(900, 240, 40, 23);

        jLabel75.setText("Hasil :");
        jLabel75.setName("jLabel75"); // NOI18N
        FormInput.add(jLabel75);
        jLabel75.setBounds(20, 270, 80, 23);

        TotalAPS.setBackground(new java.awt.Color(255, 255, 0));
        TotalAPS.setFocusTraversalPolicyProvider(true);
        TotalAPS.setName("TotalAPS"); // NOI18N
        TotalAPS.setPreferredSize(new java.awt.Dimension(25, 26));
        TotalAPS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalAPSKeyPressed(evt);
            }
        });
        FormInput.add(TotalAPS);
        TotalAPS.setBounds(110, 300, 50, 23);

        EstimasiMortalitas.setBackground(new java.awt.Color(255, 255, 0));
        EstimasiMortalitas.setFocusTraversalPolicyProvider(true);
        EstimasiMortalitas.setName("EstimasiMortalitas"); // NOI18N
        EstimasiMortalitas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                EstimasiMortalitasKeyPressed(evt);
            }
        });
        FormInput.add(EstimasiMortalitas);
        EstimasiMortalitas.setBounds(420, 300, 50, 23);

        TotalAPACHE.setBackground(new java.awt.Color(255, 255, 0));
        TotalAPACHE.setFocusTraversalPolicyProvider(true);
        TotalAPACHE.setName("TotalAPACHE"); // NOI18N
        TotalAPACHE.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalAPACHEKeyPressed(evt);
            }
        });
        FormInput.add(TotalAPACHE);
        TotalAPACHE.setBounds(280, 300, 50, 23);

        jLabel76.setText("Total Apache II :");
        jLabel76.setName("jLabel76"); // NOI18N
        FormInput.add(jLabel76);
        jLabel76.setBounds(180, 300, 90, 23);

        jLabel77.setText("%");
        jLabel77.setName("jLabel77"); // NOI18N
        FormInput.add(jLabel77);
        jLabel77.setBounds(470, 300, 20, 23);

        jLabel78.setText("Mortalitas :");
        jLabel78.setName("jLabel78"); // NOI18N
        FormInput.add(jLabel78);
        jLabel78.setBounds(340, 300, 70, 23);

        jLabel79.setText("Kategori Risiko :");
        jLabel79.setName("jLabel79"); // NOI18N
        FormInput.add(jLabel79);
        jLabel79.setBounds(510, 300, 90, 23);

        KategoriRisiko.setBackground(new java.awt.Color(255, 255, 0));
        KategoriRisiko.setFocusTraversalPolicyProvider(true);
        KategoriRisiko.setName("KategoriRisiko"); // NOI18N
        KategoriRisiko.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KategoriRisikoKeyPressed(evt);
            }
        });
        FormInput.add(KategoriRisiko);
        KategoriRisiko.setBounds(610, 300, 330, 23);

        jLabel80.setText("Total APS :");
        jLabel80.setName("jLabel80"); // NOI18N
        FormInput.add(jLabel80);
        jLabel80.setBounds(20, 300, 80, 23);

        scrollInput.setViewportView(FormInput);

        PanelInput.add(scrollInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRwKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            isRawat();
        }else{            
            Valid.pindah(evt,TCari,Tanggal);
        }
}//GEN-LAST:event_TNoRwKeyPressed

    private void TPasienKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TPasienKeyPressed
        Valid.pindah(evt,TCari,BtnSimpan);
}//GEN-LAST:event_TPasienKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(NIP.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas");
        }else if(NamaPetugas.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NamaPetugas,"Petugas");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                calculateAPACHE();
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                    calculateAPACHE();
                    simpan();
                }
            } 
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,cmbChronicHealth,BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
        ChkInput.setSelected(true);
        isForm(); 
}//GEN-LAST:event_BtnBatalActionPerformed

    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBatalKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            emptTeks();
        }else{Valid.pindah(evt, BtnSimpan, BtnHapus);}
}//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        if(tbObat.getSelectedRow()>-1){
            if(akses.getkode().equals("Admin Utama")){
                hapus();
            }else{
                if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString())){
                    if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                        hapus();
                    }
                }else{
                    JOptionPane.showMessageDialog(null,"Hanya bisa dihapus oleh petugas yang bersangkutan..!!");
                }
            }
        }else{
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
        }   
}//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnHapusActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnBatal, BtnEdit);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(NIP.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas");
        }else if(NamaPetugas.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NamaPetugas,"Petugas");
        }else{ 
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    calculateAPACHE();
                    ganti();
                }else{
                    if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString())){
                        if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                                calculateAPACHE();
                                ganti();
                            }
                        }
                    }else{
                        JOptionPane.showMessageDialog(null,"Hanya bisa diganti oleh petugas yang bersangkutan..!!");
                    }
                }
            }else{
                JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
            }
        }
}//GEN-LAST:event_BtnEditActionPerformed

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnHapus, BtnPrint);
        }
}//GEN-LAST:event_BtnEditKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnKeluarActionPerformed(null);
        }else{Valid.pindah(evt,BtnEdit,TCari);}
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    
        if(tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        } else {
            try {
                // Generate HTML report
                String htmlContent = generateApacheScoreReport();

                // Create temporary HTML file
                File tempFile = File.createTempFile("apache_score_report", ".html");
                tempFile.deleteOnExit();

                try (FileWriter writer = new FileWriter(tempFile, StandardCharsets.UTF_8)) {
                    writer.write(htmlContent);
                }

                // Open in default browser for printing
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(tempFile.toURI());
                } else {
                    JOptionPane.showMessageDialog(null, "Tidak dapat membuka browser. File tersimpan di: " + tempFile.getAbsolutePath());
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error generating report: " + e.getMessage());
                e.printStackTrace();
            }
        }

        this.setCursor(Cursor.getDefaultCursor());
}//GEN-LAST:event_BtnPrintActionPerformed

    private String generateApacheScoreReport() {
    StringBuilder html = new StringBuilder();
    
    // Build the complete HTML document
    html.append("<!DOCTYPE html>\n")
        .append("<html>\n")
        .append("<head>\n")
        .append("    <meta charset='UTF-8'>\n")
        .append("    <title>Data Catatan Observasi Apache II Score</title>\n")
        .append("    <style>\n")
        .append(getReportCSS())
        .append("    </style>\n")
        .append("</head>\n")
        .append("<body>\n")
        .append("    <div class='report-container'>\n")
        .append(generateHeader())
        .append(generateDataTable())
        .append("    </div>\n")
        .append("    <script>\n")
        .append("        window.onload = function() {\n")
        .append("            setTimeout(function() {\n")
        .append("                window.print();\n")
        .append("            }, 1000);\n")
        .append("        };\n")
        .append("    </script>\n")
        .append("</body>\n")
        .append("</html>");
    
    return html.toString();
}

private String getReportCSS() {
    StringBuilder css = new StringBuilder();
    css.append("@page {\n")
       .append("    size: A4 landscape;\n")
       .append("    margin: 0.5in;\n")
       .append("}\n\n")
       .append("body {\n")
       .append("    font-family: Arial, sans-serif;\n")
       .append("    font-size: 8pt;\n")
       .append("    margin: 0;\n")
       .append("    padding: 0;\n")
       .append("    background: white;\n")
       .append("}\n\n")
       .append(".report-container {\n")
       .append("    width: 100%;\n")
       .append("    max-width: 1050px;\n")
       .append("    margin: 0 auto;\n")
       .append("}\n\n")
       .append(".header {\n")
       .append("    margin-bottom: 15px;\n")
       .append("    padding: 10px 0;\n")
       .append("}\n\n")
       .append(".header-top {\n")
       .append("    display: flex;\n")
       .append("    align-items: center;\n")
       .append("    justify-content: space-between;\n")
       .append("    gap: 15px;\n")
       .append("    margin-bottom: 10px;\n")
       .append("}\n\n")
       .append(".logo {\n")
       .append("    flex-shrink: 0;\n")
       .append("    width: 90px;\n")
       .append("    height: 90px;\n")
       .append("    object-fit: contain;\n")
       .append("}\n\n")
       .append(".company-name {\n")
       .append("    flex-grow: 1;\n")
       .append("    display: flex;\n")
       .append("    align-items: center;\n")
       .append("    justify-content: left;\n")
       .append("}\n\n")
       .append(".company-title {\n")
       .append("    font-size: 20px;\n")
       .append("    font-weight: bold;\n")
       .append("    color: #333;\n")
       .append("    text-transform: uppercase;\n")
       .append("    letter-spacing: 1px;\n")
       .append("    margin: 0;\n")
       .append("}\n\n")
       .append(".hospital-info {\n")
       .append("    flex-shrink: 0;\n")
       .append("    width: 190px;\n")
       .append("    font-size: 11px;\n")
       .append("    line-height: 1.4;\n")
       .append("    text-align: left;\n")
       .append("}\n\n")
       .append(".header-divider {\n")
       .append("    border: none;\n")
       .append("    border-top: 2px solid #000;\n")
       .append("    margin: 10px 0;\n")
       .append("}\n\n")
       .append(".report-title {\n")
       .append("    font-size: 14pt;\n")
       .append("    font-weight: bold;\n")
       .append("    margin: 15px 0 10px 0;\n")
       .append("    text-transform: uppercase;\n")
       .append("}\n\n")
       .append(".date-range {\n")
       .append("    font-size: 10pt;\n")
       .append("    margin-bottom: 15px;\n")
       .append("}\n\n")
       .append(".data-table {\n")
       .append("    width: 100%;\n")
       .append("    border-collapse: collapse;\n")
       .append("    font-size: 7pt;\n")
       .append("    margin-top: 10px;\n")
       .append("}\n\n")
       .append(".data-table th,\n")
       .append(".data-table td {\n")
       .append("    border: 1px solid #333;\n")
       .append("    padding: 3px;\n")
       .append("    text-align: center;\n")
       .append("    vertical-align: middle;\n")
       .append("}\n\n")
       .append(".data-table th {\n")
       .append("    background-color: #f0f0f0;\n")
       .append("    font-weight: bold;\n")
       .append("    font-size: 7pt;\n")
       .append("}\n\n")
       .append(".data-table td {\n")
       .append("    font-size: 6.5pt;\n")
       .append("}\n\n")
       .append(".text-left {\n")
       .append("    text-align: left !important;\n")
       .append("}\n\n")
       .append(".number-col { width: 25px; }\n")
       .append(".rawat-col { width: 80px; }\n")
       .append(".name-col { width: 100px; }\n")
       .append(".date-col { width: 65px; }\n")
       .append(".vital-col { width: 40px; }\n")
       .append(".score-col { width: 30px; }\n\n")
       .append("@media print {\n")
       .append("    body {\n")
       .append("        -webkit-print-color-adjust: exact !important;\n")
       .append("        color-adjust: exact !important;\n")
       .append("    }\n")
       .append("    .report-container {\n")
       .append("        max-width: none;\n")
       .append("        width: 100%;\n")
       .append("    }\n")
       .append("    .data-table {\n")
       .append("        page-break-inside: auto;\n")
       .append("    }\n")
       .append("    .data-table tr {\n")
       .append("        page-break-inside: avoid;\n")
       .append("        page-break-after: auto;\n")
       .append("    }\n")
       .append("}\n");
    
    return css.toString();
}

private String generateHeader() {
    StringBuilder header = new StringBuilder();
    
    header.append("<div class='header'>\n")
          .append("    <div class='header-top'>\n")
          .append("        <img src='data:image/png;base64,").append(getLogoBase64()).append("' class='logo' alt='Logo'>\n")
          .append("        <div class='company-name'>\n")
          .append("            <h1 class='company-title'>PT KALIMANTAN MEDIKA NUSANTARA</h1>\n")
          .append("        </div>\n")
          .append("        <div class='hospital-info'>\n")
          .append("            ").append(akses.getnamars()).append("<br>\n")
          .append("            ").append(akses.getalamatrs()).append("<br>\n")
          .append("            ").append(akses.getkabupatenrs()).append(", ").append(akses.getpropinsirs()).append("<br>\n")
          .append("            Email: ").append(akses.getemailrs()).append("<br>\n")
          .append("            Telp: ").append(akses.getkontakrs()).append("\n")
          .append("        </div>\n")
          .append("    </div>\n")
          .append("    <hr class='header-divider'>\n")
          .append("    <div class='report-title'>Data Catatan Observasi Apache II Score</div>\n")
          .append("    <div class='date-range'>Periode: ").append(DTPCari1.getSelectedItem()).append(" s.d ").append(DTPCari2.getSelectedItem()).append("</div>\n")
          .append("</div>\n");
    
    return header.toString();
}

private String generateDataTable() {
    StringBuilder table = new StringBuilder();
    
    // Get data from database
    String sql = buildQuery();
    
    table.append("<table class='data-table'>\n")
          .append("    <thead>\n")
          .append("        <tr>\n")
          .append("            <th rowspan='2' class='number-col'>No</th>\n")
          .append("            <th rowspan='2' class='rawat-col'>No. Rawat</th>\n")
          .append("            <th rowspan='2' class='rawat-col'>No. RM</th>\n")
          .append("            <th rowspan='2' class='name-col'>Nama Pasien</th>\n")
          .append("            <th rowspan='2' class='date-col'>Tanggal</th>\n")
          .append("            <th rowspan='2' class='date-col'>Jam</th>\n")
          .append("            <th colspan='7'>Parameter Vital</th>\n")
          .append("            <th colspan='5'>Lab Values</th>\n")
          .append("            <th colspan='2'>Neurologis & Chronic</th>\n")
          .append("            <th colspan='14'>Skor</th>\n")
          .append("            <th rowspan='2' class='score-col'>Total APS</th>\n")
          .append("            <th rowspan='2' class='score-col'>Apache II</th>\n")
          .append("            <th rowspan='2' class='vital-col'>Mortalitas</th>\n")
          .append("            <th rowspan='2' class='name-col'>Petugas</th>\n")
          .append("        </tr>\n")
          .append("        <tr>\n")
          // Parameter Vital columns
          .append("            <th class='vital-col'>Suhu</th>\n")
          .append("            <th class='vital-col'>MAP</th>\n")
          .append("            <th class='vital-col'>Nadi</th>\n")
          .append("            <th class='vital-col'>RR</th>\n")
          .append("            <th class='vital-col'>FiO2</th>\n")
          .append("            <th class='vital-col'>PaO2</th>\n")
          .append("            <th class='vital-col'>pH</th>\n")
          // Lab Values columns
          .append("            <th class='vital-col'>Na</th>\n")
          .append("            <th class='vital-col'>K</th>\n")
          .append("            <th class='vital-col'>Kreat</th>\n")
          .append("            <th class='vital-col'>Hct</th>\n")
          .append("            <th class='vital-col'>Leuko</th>\n")
          // Neurologis & Chronic columns
          .append("            <th class='vital-col'>GCS</th>\n")
          .append("            <th class='vital-col'>Chronic</th>\n")
          // Skor columns
          .append("            <th class='score-col'>S</th><th class='score-col'>M</th><th class='score-col'>N</th><th class='score-col'>R</th>\n")
          .append("            <th class='score-col'>O</th><th class='score-col'>P</th><th class='score-col'>Na</th><th class='score-col'>K</th>\n")
          .append("            <th class='score-col'>Kr</th><th class='score-col'>H</th><th class='score-col'>L</th><th class='score-col'>G</th>\n")
          .append("            <th class='score-col'>Um</th><th class='score-col'>CH</th>\n")
          .append("        </tr>\n")
          .append("    </thead>\n")
          .append("    <tbody>\n");
    
    // Add data rows
    try {
        PreparedStatement ps = koneksi.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        int no = 1;
        
        while (rs.next()) {
            table.append("        <tr>\n")
                  .append("            <td>").append(no++).append("</td>\n")
                  .append("            <td class='text-left'>").append(rs.getString("no_rawat")).append("</td>\n")
                  .append("            <td>").append(rs.getString("no_rkm_medis")).append("</td>\n")
                  .append("            <td class='text-left'>").append(rs.getString("nm_pasien")).append("</td>\n")
                  .append("            <td>").append(rs.getString("tanggal")).append("</td>\n")
                  .append("            <td>").append(rs.getString("jam")).append("</td>\n")
                  // Parameter vital
                  .append("            <td>").append(rs.getString("suhu_tubuh")).append("</td>\n")
                  .append("            <td>").append(rs.getString("map")).append("</td>\n")
                  .append("            <td>").append(rs.getString("nadi")).append("</td>\n")
                  .append("            <td>").append(rs.getString("respirasi")).append("</td>\n")
                  .append("            <td>").append(rs.getString("fio2")).append("</td>\n")
                  .append("            <td>").append(rs.getString("pao2")).append("</td>\n")
                  .append("            <td>").append(rs.getString("ph")).append("</td>\n")
                  // Lab values
                  .append("            <td>").append(rs.getString("natrium")).append("</td>\n")
                  .append("            <td>").append(rs.getString("kalium")).append("</td>\n")
                  .append("            <td>").append(rs.getString("kreatinin")).append("</td>\n")
                  .append("            <td>").append(rs.getString("hematokrit")).append("</td>\n")
                  .append("            <td>").append(rs.getString("leukosit")).append("</td>\n")
                  // Neurologis & Chronic
                  .append("            <td>").append(rs.getString("gcs")).append("</td>\n")
                  .append("            <td>").append(rs.getString("chronic")).append("</td>\n")
                  // Skor values
                  .append("            <td>").append(rs.getString("skor_suhu")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_map")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_nadi")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_respirasi")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_oksigenasi")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_ph")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_natrium")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_kalium")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_kreatinin")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_hematokrit")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_leukosit")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_gcs")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_umur")).append("</td>\n")
                  .append("            <td>").append(rs.getString("skor_chronic_health")).append("</td>\n")
                  // Totals
                  .append("            <td><strong>").append(rs.getString("total_aps")).append("</strong></td>\n")
                  .append("            <td><strong>").append(rs.getString("total_apache")).append("</strong></td>\n")
                  .append("            <td>").append(rs.getString("estimasi_mortalitas")).append("%</td>\n")
                  .append("            <td class='text-left'>").append(rs.getString("nama")).append("</td>\n")
                  .append("        </tr>\n");
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    table.append("    </tbody>\n")
          .append("</table>\n");
    
    return table.toString();
}

private String buildQuery() {
    String baseQuery = "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
        "reg_periksa.umurdaftar, reg_periksa.sttsumur, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
        "pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, " +
        "catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam, " +
        "catatan_observasi_apache_score.suhu_tubuh, catatan_observasi_apache_score.map, catatan_observasi_apache_score.nadi, catatan_observasi_apache_score.respirasi, " +
        "catatan_observasi_apache_score.fio2, catatan_observasi_apache_score.pao2, catatan_observasi_apache_score.ph, catatan_observasi_apache_score.natrium, catatan_observasi_apache_score.kalium, " +
        "catatan_observasi_apache_score.kreatinin, catatan_observasi_apache_score.hematokrit, catatan_observasi_apache_score.leukosit, catatan_observasi_apache_score.gcs, catatan_observasi_apache_score.chronic, " +
        "catatan_observasi_apache_score.skor_suhu, catatan_observasi_apache_score.skor_map, catatan_observasi_apache_score.skor_nadi, catatan_observasi_apache_score.skor_respirasi, " +
        "catatan_observasi_apache_score.skor_oksigenasi, catatan_observasi_apache_score.skor_ph, catatan_observasi_apache_score.skor_natrium, catatan_observasi_apache_score.skor_kalium, " +
        "catatan_observasi_apache_score.skor_kreatinin, catatan_observasi_apache_score.skor_hematokrit, catatan_observasi_apache_score.skor_leukosit, catatan_observasi_apache_score.skor_gcs, " +
        "catatan_observasi_apache_score.skor_umur, catatan_observasi_apache_score.skor_chronic_health, catatan_observasi_apache_score.total_aps, catatan_observasi_apache_score.total_apache, " +
        "catatan_observasi_apache_score.estimasi_mortalitas, catatan_observasi_apache_score.kategori_risiko, catatan_observasi_apache_score.nip, petugas.nama " +
        "from catatan_observasi_apache_score " +
        "inner join reg_periksa on catatan_observasi_apache_score.no_rawat=reg_periksa.no_rawat " +
        "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
        "inner join petugas on catatan_observasi_apache_score.nip=petugas.nip " +
        "where catatan_observasi_apache_score.tanggal between '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + "' and '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "'";
    
    if (!TCari.getText().trim().equals("")) {
        baseQuery += " and (reg_periksa.no_rawat like '%" + TCari.getText().trim() + "%' or " +
            "pasien.no_rkm_medis like '%" + TCari.getText().trim() + "%' or " +
            "pasien.nm_pasien like '%" + TCari.getText().trim() + "%' or " +
            "catatan_observasi_apache_score.nip like '%" + TCari.getText().trim() + "%' or " +
            "petugas.nama like '%" + TCari.getText().trim() + "%')";
    }
    
    baseQuery += " order by catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam";
    return baseQuery;
}

private String getLogoBase64() {
    try {
        // Get logo from database
        PreparedStatement ps = koneksi.prepareStatement("select setting.logo from setting");
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            byte[] logoBytes = rs.getBytes("logo");
            if (logoBytes != null) {
                return Base64.getEncoder().encodeToString(logoBytes);
            }
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    // Return default logo if not found
    return "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==";
}
    
    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnEdit, BtnKeluar);
        }
}//GEN-LAST:event_BtnPrintKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }
}//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){            
            TCari.setText("");
            runBackground(() ->tampil());
        }else{
            Valid.pindah(evt, BtnCari, TPasien);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void TanggalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalKeyPressed
        Valid.pindah(evt,TCari,Jam);
}//GEN-LAST:event_TanggalKeyPressed

    private void TNoRMKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRMKeyPressed
        // Valid.pindah(evt, TNm, BtnSimpan);
}//GEN-LAST:event_TNoRMKeyPressed

    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbObatMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbObatMouseClicked

    private void tbObatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbObatKeyPressed
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
}//GEN-LAST:event_tbObatKeyPressed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void JamKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JamKeyPressed
        Valid.pindah(evt,Tanggal,Menit);
    }//GEN-LAST:event_JamKeyPressed

    private void MenitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_MenitKeyPressed
        Valid.pindah(evt,Jam,Detik);
    }//GEN-LAST:event_MenitKeyPressed

    private void DetikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DetikKeyPressed
        Valid.pindah(evt,Menit,btnPetugas);
    }//GEN-LAST:event_DetikKeyPressed

    private void NIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NIPKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){            
            NamaPetugas.setText(Sequel.CariPetugas(NIP.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Detik.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            txtSuhuTubuh.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnPetugasActionPerformed(null);
        }
    }//GEN-LAST:event_NIPKeyPressed

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasActionPerformed
        if (petugas == null || !petugas.isDisplayable()) {
            petugas=new DlgCariPetugas(null,false);
            petugas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            petugas.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(petugas.getTable().getSelectedRow()!= -1){
                        NIP.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),0).toString());
                        NamaPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),1).toString());
                    }   
                    NIP.requestFocus(); 
                    petugas=null;
                }
            });

            petugas.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            petugas.setLocationRelativeTo(internalFrame1);
        }
            
        if (petugas == null) return;
        if (!petugas.isVisible()) {
            petugas.isCek();    
            petugas.emptTeks();
        }  
        if (petugas.isVisible()) {
            petugas.toFront();
            return;
        }    
        petugas.setVisible(true);
    }//GEN-LAST:event_btnPetugasActionPerformed

    private void btnPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugasKeyPressed
        Valid.pindah(evt,Detik,txtSuhuTubuh);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnPengkajianApacheIIScoreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnPengkajianApacheIIScoreActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());  
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            Valid.MyReportqry("rptFormulirCatatanObservasiApacheScore.jasper","report","::[ Formulir Catatan Observasi APACHE II Score ]::",
                    "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                    "reg_periksa.umurdaftar, reg_periksa.sttsumur, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
                    "pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, " +
                    "catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam, " +
                    "catatan_observasi_apache_score.suhu_tubuh, catatan_observasi_apache_score.map, catatan_observasi_apache_score.nadi, catatan_observasi_apache_score.respirasi, " +
                    "catatan_observasi_apache_score.fio2, catatan_observasi_apache_score.pao2, catatan_observasi_apache_score.ph, catatan_observasi_apache_score.natrium, catatan_observasi_apache_score.kalium, " +
                    "catatan_observasi_apache_score.kreatinin, catatan_observasi_apache_score.hematokrit, catatan_observasi_apache_score.leukosit, catatan_observasi_apache_score.gcs, catatan_observasi_apache_score.chronic, " +
                    "catatan_observasi_apache_score.skor_suhu, catatan_observasi_apache_score.skor_map, catatan_observasi_apache_score.skor_nadi, catatan_observasi_apache_score.skor_respirasi, " +
                    "catatan_observasi_apache_score.skor_oksigenasi, catatan_observasi_apache_score.skor_ph, catatan_observasi_apache_score.skor_natrium, catatan_observasi_apache_score.skor_kalium, " +
                    "catatan_observasi_apache_score.skor_kreatinin, catatan_observasi_apache_score.skor_hematokrit, catatan_observasi_apache_score.skor_leukosit, catatan_observasi_apache_score.skor_gcs, " +
                    "catatan_observasi_apache_score.skor_umur, catatan_observasi_apache_score.skor_chronic_health, catatan_observasi_apache_score.total_aps, catatan_observasi_apache_score.total_apache, " +
                    "catatan_observasi_apache_score.estimasi_mortalitas, catatan_observasi_apache_score.kategori_risiko, catatan_observasi_apache_score.nip, petugas.nama " +
                    "from catatan_observasi_apache_score " +
                    "inner join reg_periksa on catatan_observasi_apache_score.no_rawat=reg_periksa.no_rawat " +
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                    "inner join petugas on catatan_observasi_apache_score.nip=petugas.nip " +
                    "where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"' " +
                    "order by catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam",param);
            }
    }//GEN-LAST:event_MnPengkajianApacheIIScoreActionPerformed

    private void SkorSuhuKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorSuhuKeyPressed
        
    }//GEN-LAST:event_SkorSuhuKeyPressed

    private void SkorMAPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorMAPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorMAPKeyPressed

    private void SkorNadiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorNadiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorNadiKeyPressed

    private void SkorRespirasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorRespirasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorRespirasiKeyPressed

    private void SkorOksigenasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorOksigenasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorOksigenasiKeyPressed

    private void SkorNatriumKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorNatriumKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorNatriumKeyPressed

    private void SkorKaliumKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorKaliumKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorKaliumKeyPressed

    private void SkorKreatininKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorKreatininKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorKreatininKeyPressed

    private void SkorHematokritKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorHematokritKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorHematokritKeyPressed

    private void SkorLeukositKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorLeukositKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorLeukositKeyPressed

    private void SkorUmurKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorUmurKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorUmurKeyPressed

    private void SkorGCSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorGCSKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorGCSKeyPressed

    private void SkorChronicHealthKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorChronicHealthKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorChronicHealthKeyPressed

    private void TotalAPSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalAPSKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalAPSKeyPressed

    private void EstimasiMortalitasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_EstimasiMortalitasKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_EstimasiMortalitasKeyPressed

    private void TotalAPACHEKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalAPACHEKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalAPACHEKeyPressed

    private void KategoriRisikoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KategoriRisikoKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KategoriRisikoKeyPressed

    private void txtSuhuTubuhKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSuhuTubuhKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtSuhuTubuhKeyReleased

    private void txtRespirasiKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRespirasiKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtRespirasiKeyReleased

    private void txtFiO2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiO2KeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtFiO2KeyReleased

    private void txtPaO2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPaO2KeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtPaO2KeyReleased

    private void txtpHKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtpHKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtpHKeyReleased

    private void txtNatriumKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNatriumKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtNatriumKeyReleased

    private void txtKaliumKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtKaliumKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtKaliumKeyReleased

    private void txtKreatininKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtKreatininKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtKreatininKeyReleased

    private void txtHematokritKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtHematokritKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtHematokritKeyReleased

    private void txtLeukositKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtLeukositKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtLeukositKeyReleased

    private void txtGCSKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtGCSKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtGCSKeyReleased

    private void cmbChronicHealthItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbChronicHealthItemStateChanged
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_cmbChronicHealthItemStateChanged

    private void txtMAPKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMAPKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtMAPKeyReleased

    private void txtNadiKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNadiKeyReleased
        calculateAPACHE();// TODO add your handling code here:
    }//GEN-LAST:event_txtNadiKeyReleased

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
        }    
    }//GEN-LAST:event_formWindowOpened

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            RMDataCatatanObservasiApacheScore dialog = new RMDataCatatanObservasiApacheScore(new javax.swing.JFrame(), true);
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
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkKejadian;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Detik;
    private widget.TextBox EstimasiMortalitas;
    private widget.PanelBiasa FormInput;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.TextBox KategoriRisiko;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnPengkajianApacheIIScore;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.TextBox SkorChronicHealth;
    private widget.TextBox SkorGCS;
    private widget.TextBox SkorHematokrit;
    private widget.TextBox SkorKalium;
    private widget.TextBox SkorKreatinin;
    private widget.TextBox SkorLeukosit;
    private widget.TextBox SkorMAP;
    private widget.TextBox SkorNadi;
    private widget.TextBox SkorNatrium;
    private widget.TextBox SkorOksigenasi;
    private widget.TextBox SkorRespirasi;
    private widget.TextBox SkorSuhu;
    private widget.TextBox SkorUmur;
    private widget.TextBox SkorpH;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextBox TotalAPACHE;
    private widget.TextBox TotalAPS;
    private widget.TextBox Umur;
    private widget.Button btnPetugas;
    private widget.ComboBox cmbChronicHealth;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel22;
    private widget.Label jLabel25;
    private widget.Label jLabel26;
    private widget.Label jLabel27;
    private widget.Label jLabel28;
    private widget.Label jLabel31;
    private widget.Label jLabel4;
    private widget.Label jLabel42;
    private widget.Label jLabel45;
    private widget.Label jLabel46;
    private widget.Label jLabel47;
    private widget.Label jLabel48;
    private widget.Label jLabel49;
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
    private widget.Label jLabel60;
    private widget.Label jLabel61;
    private widget.Label jLabel62;
    private widget.Label jLabel63;
    private widget.Label jLabel64;
    private widget.Label jLabel65;
    private widget.Label jLabel66;
    private widget.Label jLabel67;
    private widget.Label jLabel68;
    private widget.Label jLabel7;
    private widget.Label jLabel70;
    private widget.Label jLabel71;
    private widget.Label jLabel72;
    private widget.Label jLabel73;
    private widget.Label jLabel75;
    private widget.Label jLabel76;
    private widget.Label jLabel77;
    private widget.Label jLabel78;
    private widget.Label jLabel79;
    private widget.Label jLabel8;
    private widget.Label jLabel80;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    private widget.TextBox txtFiO2;
    private widget.TextBox txtGCS;
    private widget.TextBox txtHematokrit;
    private widget.TextBox txtKalium;
    private widget.TextBox txtKreatinin;
    private widget.TextBox txtLeukosit;
    private widget.TextBox txtMAP;
    private widget.TextBox txtNadi;
    private widget.TextBox txtNatrium;
    private widget.TextBox txtPaO2;
    private widget.TextBox txtRespirasi;
    private widget.TextBox txtSuhuTubuh;
    private widget.TextBox txtpH;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
    Valid.tabelKosong(tabMode);
    try {
        if (TCari.getText().trim().equals("")) {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur," +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam, catatan_observasi_apache_score.suhu_tubuh, catatan_observasi_apache_score.map," +
                "catatan_observasi_apache_score.nadi, catatan_observasi_apache_score.respirasi, catatan_observasi_apache_score.fio2, catatan_observasi_apache_score.pao2, catatan_observasi_apache_score.ph, catatan_observasi_apache_score.natrium," +
                "catatan_observasi_apache_score.kalium, catatan_observasi_apache_score.kreatinin, catatan_observasi_apache_score.hematokrit, catatan_observasi_apache_score.leukosit, catatan_observasi_apache_score.gcs, catatan_observasi_apache_score.chronic," +
                "catatan_observasi_apache_score.skor_suhu, catatan_observasi_apache_score.skor_map, catatan_observasi_apache_score.skor_nadi, catatan_observasi_apache_score.skor_respirasi, catatan_observasi_apache_score.skor_oksigenasi," +
                "catatan_observasi_apache_score.skor_ph, catatan_observasi_apache_score.skor_natrium, catatan_observasi_apache_score.skor_kalium, catatan_observasi_apache_score.skor_kreatinin, catatan_observasi_apache_score.skor_hematokrit," +
                "catatan_observasi_apache_score.skor_leukosit, catatan_observasi_apache_score.skor_gcs, catatan_observasi_apache_score.skor_umur, catatan_observasi_apache_score.skor_chronic_health," +
                "catatan_observasi_apache_score.total_aps, catatan_observasi_apache_score.total_apache, catatan_observasi_apache_score.estimasi_mortalitas, catatan_observasi_apache_score.kategori_risiko," +
                "catatan_observasi_apache_score.nip, petugas.nama " +
                "FROM catatan_observasi_apache_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_apache_score.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN petugas ON catatan_observasi_apache_score.nip = petugas.nip " +                
                "WHERE catatan_observasi_apache_score.tanggal BETWEEN ? AND ? " +
                "ORDER BY catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam"
            );
        } else {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur," +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam, catatan_observasi_apache_score.suhu_tubuh, catatan_observasi_apache_score.map," +
                "catatan_observasi_apache_score.nadi, catatan_observasi_apache_score.respirasi, catatan_observasi_apache_score.fio2, catatan_observasi_apache_score.pao2, catatan_observasi_apache_score.ph, catatan_observasi_apache_score.natrium," +
                "catatan_observasi_apache_score.kalium, catatan_observasi_apache_score.kreatinin, catatan_observasi_apache_score.hematokrit, catatan_observasi_apache_score.leukosit, catatan_observasi_apache_score.gcs, catatan_observasi_apache_score.chronic," +
                "catatan_observasi_apache_score.skor_suhu, catatan_observasi_apache_score.skor_map, catatan_observasi_apache_score.skor_nadi, catatan_observasi_apache_score.skor_respirasi, catatan_observasi_apache_score.skor_oksigenasi," +
                "catatan_observasi_apache_score.skor_ph, catatan_observasi_apache_score.skor_natrium, catatan_observasi_apache_score.skor_kalium, catatan_observasi_apache_score.skor_kreatinin, catatan_observasi_apache_score.skor_hematokrit," +
                "catatan_observasi_apache_score.skor_leukosit, catatan_observasi_apache_score.skor_gcs, catatan_observasi_apache_score.skor_umur, catatan_observasi_apache_score.skor_chronic_health," +
                "catatan_observasi_apache_score.total_aps, catatan_observasi_apache_score.total_apache, catatan_observasi_apache_score.estimasi_mortalitas, catatan_observasi_apache_score.kategori_risiko," +
                "catatan_observasi_apache_score.nip, petugas.nama " +
                "FROM catatan_observasi_apache_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_apache_score.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN petugas ON catatan_observasi_apache_score.nip = petugas.nip " +                
                "WHERE catatan_observasi_apache_score.tanggal BETWEEN ? AND ? " +
                "AND (reg_periksa.no_rawat LIKE ? OR pasien.no_rkm_medis LIKE ? OR pasien.nm_pasien LIKE ? " +
                "OR catatan_observasi_apache_score.nip LIKE ? OR petugas.nama LIKE ?) " +
                "ORDER BY catatan_observasi_apache_score.tanggal, catatan_observasi_apache_score.jam"
            );
        }

        try {
            if (TCari.getText().trim().equals("")) {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem()+"") + " 00:00:00");
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem()+"") + " 23:59:59");
            } else {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem()+"") + " 00:00:00");
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem()+"") + " 23:59:59");
                ps.setString(3, "%" + TCari.getText() + "%");
                ps.setString(4, "%" + TCari.getText() + "%");
                ps.setString(5, "%" + TCari.getText() + "%");
                ps.setString(6, "%" + TCari.getText() + "%");
                ps.setString(7, "%" + TCari.getText() + "%");                
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                tabMode.addRow(new String[]{
                    rs.getString("no_rawat"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien"),
                    rs.getString("umurdaftar")+" "+rs.getString("sttsumur"), rs.getString("jk"), rs.getString("tgl_lahir"),
                    rs.getString("tanggal"), rs.getString("jam"),
                    rs.getString("suhu_tubuh"), rs.getString("map"), rs.getString("nadi"), rs.getString("respirasi"),
                    rs.getString("fio2"), rs.getString("pao2"), rs.getString("ph"), rs.getString("natrium"), rs.getString("kalium"),
                    rs.getString("kreatinin"), rs.getString("hematokrit"), rs.getString("leukosit"), rs.getString("gcs"), rs.getString("chronic"),
                    rs.getString("skor_suhu"), rs.getString("skor_map"), rs.getString("skor_nadi"), rs.getString("skor_respirasi"),
                    rs.getString("skor_oksigenasi"), rs.getString("skor_ph"), rs.getString("skor_natrium"), rs.getString("skor_kalium"),
                    rs.getString("skor_kreatinin"), rs.getString("skor_hematokrit"), rs.getString("skor_leukosit"), rs.getString("skor_gcs"),
                    rs.getString("skor_umur"), rs.getString("skor_chronic_health"),
                    rs.getString("total_aps"), rs.getString("total_apache"), rs.getString("estimasi_mortalitas"), rs.getString("kategori_risiko"),
                    rs.getString("nip"), rs.getString("nama")
                });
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
        System.out.println("Notifikasi : " + e);
    }
    LCount.setText("" + tabMode.getRowCount());
}

    
    public void emptTeks() {
        // Clear all physiological inputs
        txtSuhuTubuh.setText("");
        txtMAP.setText("");
        txtNadi.setText("");
        txtRespirasi.setText("");
        txtFiO2.setText("");
        txtPaO2.setText("");
        txtpH.setText("");
        txtNatrium.setText("");
        txtKalium.setText("");
        txtKreatinin.setText("");
        txtHematokrit.setText("");
        txtLeukosit.setText("");
        txtGCS.setText("");

        // Reset combo box
        cmbChronicHealth.setSelectedIndex(0);

        // Clear all scores
        SkorSuhu.setText("0");
        SkorMAP.setText("0");
        SkorNadi.setText("0");
        SkorRespirasi.setText("0");
        SkorOksigenasi.setText("0");
        SkorpH.setText("0");
        SkorNatrium.setText("0");
        SkorKalium.setText("0");
        SkorKreatinin.setText("0");
        SkorHematokrit.setText("0");
        SkorLeukosit.setText("0");
        SkorGCS.setText("0");
        SkorUmur.setText("0");
        SkorChronicHealth.setText("0");

        // Clear results
        TotalAPS.setText("0");
        TotalAPACHE.setText("0");
        EstimasiMortalitas.setText("");
        KategoriRisiko.setText("");

        Tanggal.setDate(new Date());
        
        TNoRw.requestFocus();
        
       
    } 
    
    private void calculateAPACHE() {
        try {
            // Calculate individual physiological scores
            int skorSuhu = calculateTemperatureScore();
            SkorSuhu.setText(String.valueOf(skorSuhu));

            int skorMAP = calculateMAPScore();
            SkorMAP.setText(String.valueOf(skorMAP));

            int skorNadi = calculateHeartRateScore();
            SkorNadi.setText(String.valueOf(skorNadi));

            int skorRespirasi = calculateRespiratoryRateScore();
            SkorRespirasi.setText(String.valueOf(skorRespirasi));

            int skorOksigenasi = calculateOxygenationScore();
            SkorOksigenasi.setText(String.valueOf(skorOksigenasi));

            int skorpH = calculatepHScore();
            SkorpH.setText(String.valueOf(skorpH));

            int skorNatrium = calculateSodiumScore();
            SkorNatrium.setText(String.valueOf(skorNatrium));

            int skorKalium = calculatePotassiumScore();
            SkorKalium.setText(String.valueOf(skorKalium));

            int skorKreatinin = calculateCreatinineScore();
            SkorKreatinin.setText(String.valueOf(skorKreatinin));

            int skorHematokrit = calculateHematocritScore();
            SkorHematokrit.setText(String.valueOf(skorHematokrit));

            int skorLeukosit = calculateWBCScore();
            SkorLeukosit.setText(String.valueOf(skorLeukosit));

            int skorGCS = calculateGCSScore();
            SkorGCS.setText(String.valueOf(skorGCS));

            // Calculate age score
            int skorUmur = calculateAgeScore();
            SkorUmur.setText(String.valueOf(skorUmur));

            // Calculate chronic health score
            int skorChronicHealth = calculateChronicHealthScore();
            SkorChronicHealth.setText(String.valueOf(skorChronicHealth));

            // Calculate total APS (Acute Physiology Score)
            int totalAPS = skorSuhu + skorMAP + skorNadi + skorRespirasi + skorOksigenasi
                    + skorpH + skorNatrium + skorKalium + skorKreatinin + skorHematokrit
                    + skorLeukosit + skorGCS;
            TotalAPS.setText(String.valueOf(totalAPS));

            // Calculate total APACHE II score
            int totalAPACHE = totalAPS + skorUmur + skorChronicHealth;
            TotalAPACHE.setText(String.valueOf(totalAPACHE));

            // Calculate mortality and risk category
            String[] mortalitasRisiko = getMortalityAndRisk(totalAPACHE);
            EstimasiMortalitas.setText(mortalitasRisiko[0]);
            KategoriRisiko.setText(mortalitasRisiko[1]);

        } catch (NumberFormatException e) {
            // Handle invalid input
        }
    }

    /**
     * Calculate Temperature Score (Rectal Temperature)
     */
    private int calculateTemperatureScore() {
        try {
            if (txtSuhuTubuh.getText().isEmpty()) {
                return 0;
            }

            double temp = Double.parseDouble(txtSuhuTubuh.getText());

            if (temp >= 41.0) {
                return 4;
            } else if (temp >= 39.0) {
                return 3;
            } else if (temp >= 38.5) {
                return 1;
            } else if (temp >= 36.0) {
                return 0;
            } else if (temp >= 34.0) {
                return 1;
            } else if (temp >= 32.0) {
                return 2;
            } else if (temp >= 30.0) {
                return 3;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Mean Arterial Pressure Score
     */
    private int calculateMAPScore() {
        try {
            if (txtMAP.getText().isEmpty()) {
                return 0;
            }

            int map = Integer.parseInt(txtMAP.getText());

            if (map >= 160) {
                return 4;
            } else if (map >= 130) {
                return 3;
            } else if (map >= 110) {
                return 2;
            } else if (map >= 70) {
                return 0;
            } else if (map >= 50) {
                return 2;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Heart Rate Score
     */
    private int calculateHeartRateScore() {
        try {
            if (txtNadi.getText().isEmpty()) {
                return 0;
            }

            int hr = Integer.parseInt(txtNadi.getText());

            if (hr >= 180) {
                return 4;
            } else if (hr >= 140) {
                return 3;
            } else if (hr >= 110) {
                return 2;
            } else if (hr >= 70) {
                return 0;
            } else if (hr >= 55) {
                return 2;
            } else if (hr >= 40) {
                return 3;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Respiratory Rate Score
     */
    private int calculateRespiratoryRateScore() {
        try {
            if (txtRespirasi.getText().isEmpty()) {
                return 0;
            }

            int rr = Integer.parseInt(txtRespirasi.getText());

            if (rr >= 50) {
                return 4;
            } else if (rr >= 35) {
                return 3;
            } else if (rr >= 25) {
                return 1;
            } else if (rr >= 12) {
                return 0;
            } else if (rr >= 10) {
                return 1;
            } else if (rr >= 6) {
                return 2;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Oxygenation Score (A-aDO2 or PaO2)
     */
    private int calculateOxygenationScore() {
        try {
            if (txtFiO2.getText().isEmpty() || txtPaO2.getText().isEmpty()) {
                return 0;
            }

            double fio2 = Double.parseDouble(txtFiO2.getText());
            double pao2 = Double.parseDouble(txtPaO2.getText());

            if (fio2 >= 50) {
                // Use A-aDO2 when FiO2 ≥ 0.5
                double aado2 = (fio2 * 713 - 40) - pao2; // Simplified A-aDO2 calculation

                if (aado2 >= 500) {
                    return 4;
                } else if (aado2 >= 350) {
                    return 3;
                } else if (aado2 >= 200) {
                    return 2;
                } else {
                    return 0;
                }
            } else {
                // Use PaO2 when FiO2 < 0.5
                if (pao2 >= 70) {
                    return 0;
                } else if (pao2 >= 61) {
                    return 1;
                } else if (pao2 >= 55) {
                    return 3;
                } else {
                    return 4;
                }
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Arterial pH Score
     */
    private int calculatepHScore() {
        try {
            if (txtpH.getText().isEmpty()) {
                return 0;
            }

            double ph = Double.parseDouble(txtpH.getText());

            if (ph >= 7.7) {
                return 4;
            } else if (ph >= 7.6) {
                return 3;
            } else if (ph >= 7.5) {
                return 1;
            } else if (ph >= 7.33) {
                return 0;
            } else if (ph >= 7.25) {
                return 2;
            } else if (ph >= 7.15) {
                return 3;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Serum Sodium Score
     */
    private int calculateSodiumScore() {
        try {
            if (txtNatrium.getText().isEmpty()) {
                return 0;
            }

            int sodium = Integer.parseInt(txtNatrium.getText());

            if (sodium >= 180) {
                return 4;
            } else if (sodium >= 160) {
                return 3;
            } else if (sodium >= 155) {
                return 2;
            } else if (sodium >= 150) {
                return 1;
            } else if (sodium >= 130) {
                return 0;
            } else if (sodium >= 120) {
                return 2;
            } else if (sodium >= 111) {
                return 3;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Serum Potassium Score
     */
    private int calculatePotassiumScore() {
        try {
            if (txtKalium.getText().isEmpty()) {
                return 0;
            }

            double potassium = Double.parseDouble(txtKalium.getText());

            if (potassium >= 7.0) {
                return 4;
            } else if (potassium >= 6.0) {
                return 3;
            } else if (potassium >= 5.5) {
                return 1;
            } else if (potassium >= 3.5) {
                return 0;
            } else if (potassium >= 3.0) {
                return 1;
            } else if (potassium >= 2.5) {
                return 2;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Serum Creatinine Score
     */
    private int calculateCreatinineScore() {
        try {
            if (txtKreatinin.getText().isEmpty()) {
                return 0;
            }

            double creatinine = Double.parseDouble(txtKreatinin.getText());

            if (creatinine >= 3.5) {
                return 4;
            } else if (creatinine >= 2.0) {
                return 3;
            } else if (creatinine >= 1.5) {
                return 2;
            } else if (creatinine >= 0.6) {
                return 0;
            } else {
                return 2;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Hematocrit Score
     */
    private int calculateHematocritScore() {
        try {
            if (txtHematokrit.getText().isEmpty()) {
                return 0;
            }

            double hematocrit = Double.parseDouble(txtHematokrit.getText());

            if (hematocrit >= 60) {
                return 4;
            } else if (hematocrit >= 50) {
                return 2;
            } else if (hematocrit >= 46) {
                return 1;
            } else if (hematocrit >= 30) {
                return 0;
            } else if (hematocrit >= 20) {
                return 2;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate White Blood Cell Count Score
     */
    private int calculateWBCScore() {
        try {
            if (txtLeukosit.getText().isEmpty()) {
                return 0;
            }

            double wbc = Double.parseDouble(txtLeukosit.getText());

            if (wbc >= 40.0) {
                return 4;
            } else if (wbc >= 20.0) {
                return 2;
            } else if (wbc >= 15.0) {
                return 1;
            } else if (wbc >= 3.0) {
                return 0;
            } else if (wbc >= 1.0) {
                return 2;
            } else {
                return 4;
            }

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Glasgow Coma Scale Score
     */
    private int calculateGCSScore() {
        try {
            if (txtGCS.getText().isEmpty()) {
                return 0;
            }

            int gcs = Integer.parseInt(txtGCS.getText());

            // APACHE II uses (15 - actual GCS)
            int score = 15 - gcs;
            if (score < 0) {
                score = 0;
            }
            if (score > 15) {
                score = 15;
            }

            return score;

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Calculate Age Score based on patient's age
     */
    private int calculateAgeScore() {
        try {
            // Calculate age from birth date
            if (TglLahir.getText().isEmpty()) {
                return 0;
            }

            String[] birthDate = TglLahir.getText().split("-");
            if (birthDate.length != 3) {
                return 0;
            }

            Calendar birth = Calendar.getInstance();
            birth.set(Integer.parseInt(birthDate[0]),
                    Integer.parseInt(birthDate[1]) - 1,
                    Integer.parseInt(birthDate[2]));

            Calendar now = Calendar.getInstance();
            int age = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR);

            if (now.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
                age--;
            }

            if (age >= 75) {
                return 6;
            } else if (age >= 65) {
                return 5;
            } else if (age >= 55) {
                return 3;
            } else if (age >= 45) {
                return 2;
            } else {
                return 0;
            }

        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Calculate Chronic Health Points
     */
    private int calculateChronicHealthScore() {
        int selectedIndex = cmbChronicHealth.getSelectedIndex();

        switch (selectedIndex) {
            case 0:
                return 0; // No chronic health problems
            case 1:
                return 5; // Non-operative or post emergency operative
            case 2:
                return 2; // Post elective operative
            default:
                return 0;
        }
    }

    /**
     * Get mortality percentage and risk category based on APACHE II score
     */
    private String[] getMortalityAndRisk(int apacheScore) {
        String mortality;
        String riskCategory;

        if (apacheScore <= 4) {
            mortality = "4%";
            riskCategory = "Risiko Sangat Rendah";
        } else if (apacheScore <= 9) {
            mortality = "8%";
            riskCategory = "Risiko Rendah";
        } else if (apacheScore <= 14) {
            mortality = "15%";
            riskCategory = "Risiko Sedang";
        } else if (apacheScore <= 19) {
            mortality = "25%";
            riskCategory = "Risiko Tinggi";
        } else if (apacheScore <= 24) {
            mortality = "40%";
            riskCategory = "Risiko Sangat Tinggi";
        } else if (apacheScore <= 29) {
            mortality = "55%";
            riskCategory = "Risiko Kritis";
        } else if (apacheScore <= 34) {
            mortality = "75%";
            riskCategory = "Risiko Sangat Kritis";
        } else {
            mortality = ">85%";
            riskCategory = "Risiko Ekstrem";
        }

        return new String[]{mortality, riskCategory};
    }

    private void getData() {
        if(tbObat.getSelectedRow() != -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            Umur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());

            // jam split
            String jam = tbObat.getValueAt(tbObat.getSelectedRow(),7).toString();
            if(jam.length() >= 8){
                Jam.setSelectedItem(jam.substring(0,2));
                Menit.setSelectedItem(jam.substring(3,5));
                Detik.setSelectedItem(jam.substring(6,8));
            }

            txtSuhuTubuh.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            txtMAP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            txtNadi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            txtRespirasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            txtFiO2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            txtPaO2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            txtpH.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            txtNatrium.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            txtKalium.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            txtKreatinin.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
            txtHematokrit.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            txtLeukosit.setText(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            txtGCS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());
            cmbChronicHealth.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());            

            SkorSuhu.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            SkorMAP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());
            SkorNadi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            SkorRespirasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            SkorOksigenasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
            SkorpH.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            SkorNatrium.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            SkorKalium.setText(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
            SkorKreatinin.setText(tbObat.getValueAt(tbObat.getSelectedRow(),30).toString());
            SkorHematokrit.setText(tbObat.getValueAt(tbObat.getSelectedRow(),31).toString());
            SkorLeukosit.setText(tbObat.getValueAt(tbObat.getSelectedRow(),32).toString());
            SkorGCS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),33).toString());
            SkorUmur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),34).toString());
            SkorChronicHealth.setText(tbObat.getValueAt(tbObat.getSelectedRow(),35).toString());

            TotalAPS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),36).toString());
            TotalAPACHE.setText(tbObat.getValueAt(tbObat.getSelectedRow(),37).toString());
            EstimasiMortalitas.setText(tbObat.getValueAt(tbObat.getSelectedRow(),38).toString());
            KategoriRisiko.setText(tbObat.getValueAt(tbObat.getSelectedRow(),39).toString());

            NIP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString());
            NamaPetugas.setText(tbObat.getValueAt(tbObat.getSelectedRow(),41).toString());  
            
            calculateAPACHE();
        }
    }

    
    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,reg_periksa.tgl_registrasi,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur,reg_periksa.jam_reg from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,TNoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                    TPasien.setText(rs.getString("nm_pasien"));
                    JK.setText(rs.getString("jk"));
                    Umur.setText(rs.getString("umurdaftar")+" "+rs.getString("sttsumur"));
                    TglLahir.setText(rs.getString("tgl_lahir"));
                    TanggalRegistrasi.setText(rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg"));                    
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif : "+e);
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
    
    private void isForm(){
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
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.getcatatan_observasi_icu());
        BtnHapus.setEnabled(akses.getcatatan_observasi_icu());
        BtnEdit.setEnabled(akses.getcatatan_observasi_icu());
        BtnPrint.setEnabled(akses.getcatatan_observasi_icu());        
        if(akses.getjml2()>=1){
            NIP.setEditable(false);
            btnPetugas.setEnabled(false);
            NIP.setText(akses.getkode());
            NamaPetugas.setText(Sequel.CariPetugas(NIP.getText()));
            if(NamaPetugas.getText().equals("")){
                NIP.setText("");
                JOptionPane.showMessageDialog(null,"User login bukan petugas...!!");
            }
        } 
        
        if(TANGGALMUNDUR.equals("no")){
            if(!akses.getkode().equals("Admin Utama")){
                Tanggal.setEditable(false);
                Tanggal.setEnabled(false);
                ChkKejadian.setEnabled(false);
                Jam.setEnabled(false);
                Menit.setEnabled(false);
                Detik.setEnabled(false);
            }
        }
    }

    private void jam(){
        ActionListener taskPerformer = new ActionListener(){
            private int nilai_jam;
            private int nilai_menit;
            private int nilai_detik;
            public void actionPerformed(ActionEvent e) {
                String nol_jam = "";
                String nol_menit = "";
                String nol_detik = "";
                
                Date now = Calendar.getInstance().getTime();

                // Mengambil nilaj JAM, MENIT, dan DETIK Sekarang
                if(ChkKejadian.isSelected()==true){
                    nilai_jam = now.getHours();
                    nilai_menit = now.getMinutes();
                    nilai_detik = now.getSeconds();
                }else if(ChkKejadian.isSelected()==false){
                    nilai_jam =Jam.getSelectedIndex();
                    nilai_menit =Menit.getSelectedIndex();
                    nilai_detik =Detik.getSelectedIndex();
                }

                // Jika nilai JAM lebih kecil dari 10 (hanya 1 digit)
                if (nilai_jam <= 9) {
                    // Tambahkan "0" didepannya
                    nol_jam = "0";
                }
                // Jika nilai MENIT lebih kecil dari 10 (hanya 1 digit)
                if (nilai_menit <= 9) {
                    // Tambahkan "0" didepannya
                    nol_menit = "0";
                }
                // Jika nilai DETIK lebih kecil dari 10 (hanya 1 digit)
                if (nilai_detik <= 9) {
                    // Tambahkan "0" didepannya
                    nol_detik = "0";
                }
                // Membuat String JAM, MENIT, DETIK
                String jam = nol_jam + Integer.toString(nilai_jam);
                String menit = nol_menit + Integer.toString(nilai_menit);
                String detik = nol_detik + Integer.toString(nilai_detik);
                // Menampilkan pada Layar
                //tampil_jam.setText("  " + jam + " : " + menit + " : " + detik + "  ");
                Jam.setSelectedItem(jam);
                Menit.setSelectedItem(menit);
                Detik.setSelectedItem(detik);
            }
        };
        // Timer
        new Timer(1000, taskPerformer).start();
    }

    private void ganti() {
       if (Sequel.mengedittf("catatan_observasi_apache_score", "no_rawat=? and tanggal=? and jam=?",
                    "no_rawat=?,tanggal=?,jam=?,suhu_tubuh=?,map=?,nadi=?,respirasi=?,fio2=?,pao2=?,ph=?,natrium=?,kalium=?,"
                    + "kreatinin=?,hematokrit=?,leukosit=?,gcs=?,chronic=?,skor_suhu=?,skor_map=?,skor_nadi=?,skor_respirasi=?,"
                    + "skor_oksigenasi=?,skor_ph=?,skor_natrium=?,skor_kalium=?,skor_kreatinin=?,skor_hematokrit=?,"
                    + "skor_leukosit=?,skor_gcs=?,skor_umur=?,skor_chronic_health=?,total_aps=?,total_apache=?,"
                    + "estimasi_mortalitas=?,kategori_risiko=?,nip=?", 39, new String[]{
                        TNoRw.getText(), 
                        Valid.SetTgl(Tanggal.getSelectedItem() + ""), 
                        Jam.getSelectedItem() + ":" + Menit.getSelectedItem() + ":" + Detik.getSelectedItem(),
                        txtSuhuTubuh.getText().trim().isEmpty() ? "0" : txtSuhuTubuh.getText(),
                        txtMAP.getText().trim().isEmpty() ? "0" : txtMAP.getText(),
                        txtNadi.getText().trim().isEmpty() ? "0" : txtNadi.getText(),
                        txtRespirasi.getText().trim().isEmpty() ? "0" : txtRespirasi.getText(),
                        txtFiO2.getText().trim().isEmpty() ? "0" : txtFiO2.getText(),
                        txtPaO2.getText().trim().isEmpty() ? "0" : txtPaO2.getText(),
                        txtpH.getText().trim().isEmpty() ? "0" : txtpH.getText(),
                        txtNatrium.getText().trim().isEmpty() ? "0" : txtNatrium.getText(),
                        txtKalium.getText().trim().isEmpty() ? "0" : txtKalium.getText(),
                        txtKreatinin.getText().trim().isEmpty() ? "0" : txtKreatinin.getText(),
                        txtHematokrit.getText().trim().isEmpty() ? "0" : txtHematokrit.getText(),
                        txtLeukosit.getText().trim().isEmpty() ? "0" : txtLeukosit.getText(),
                        txtGCS.getText().trim().isEmpty() ? "0" : txtGCS.getText(),
                        cmbChronicHealth.getSelectedItem().toString(),
                        SkorSuhu.getText(),
                        SkorMAP.getText(),
                        SkorNadi.getText(),
                        SkorRespirasi.getText(),
                        SkorOksigenasi.getText(),
                        SkorpH.getText(),
                        SkorNatrium.getText(),
                        SkorKalium.getText(),
                        SkorKreatinin.getText(),
                        SkorHematokrit.getText(),
                        SkorLeukosit.getText(),
                        SkorGCS.getText(),
                        SkorUmur.getText(),
                        SkorChronicHealth.getText(),
                        TotalAPS.getText(),
                        TotalAPACHE.getText(),
                        EstimasiMortalitas.getText(),
                        KategoriRisiko.getText(),
                        NIP.getText(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 7).toString(),
        }
        ) == true) {
            tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
            tbObat.setValueAt(Umur.getText(),tbObat.getSelectedRow(),3);
            tbObat.setValueAt(JK.getText(),tbObat.getSelectedRow(),4);
            tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),5);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+""),tbObat.getSelectedRow(),6);
            tbObat.setValueAt(Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),tbObat.getSelectedRow(),7);

            tbObat.setValueAt(txtSuhuTubuh.getText(),tbObat.getSelectedRow(),8);
            tbObat.setValueAt(txtMAP.getText(),tbObat.getSelectedRow(),9);
            tbObat.setValueAt(txtNadi.getText(),tbObat.getSelectedRow(),10);
            tbObat.setValueAt(txtRespirasi.getText(),tbObat.getSelectedRow(),11);
            tbObat.setValueAt(txtFiO2.getText(),tbObat.getSelectedRow(),12);
            tbObat.setValueAt(txtPaO2.getText(),tbObat.getSelectedRow(),13);
            tbObat.setValueAt(txtpH.getText(),tbObat.getSelectedRow(),14);
            tbObat.setValueAt(txtNatrium.getText(),tbObat.getSelectedRow(),15);
            tbObat.setValueAt(txtKalium.getText(),tbObat.getSelectedRow(),16);
            tbObat.setValueAt(txtKreatinin.getText(),tbObat.getSelectedRow(),17);
            tbObat.setValueAt(txtHematokrit.getText(),tbObat.getSelectedRow(),18);
            tbObat.setValueAt(txtLeukosit.getText(),tbObat.getSelectedRow(),19);
            tbObat.setValueAt(txtGCS.getText(),tbObat.getSelectedRow(),20);
            tbObat.setValueAt(cmbChronicHealth.getSelectedItem().toString(),tbObat.getSelectedRow(),21);

            tbObat.setValueAt(SkorSuhu.getText(),tbObat.getSelectedRow(),22);
            tbObat.setValueAt(SkorMAP.getText(),tbObat.getSelectedRow(),23);
            tbObat.setValueAt(SkorNadi.getText(),tbObat.getSelectedRow(),24);
            tbObat.setValueAt(SkorRespirasi.getText(),tbObat.getSelectedRow(),25);
            tbObat.setValueAt(SkorOksigenasi.getText(),tbObat.getSelectedRow(),26);
            tbObat.setValueAt(SkorpH.getText(),tbObat.getSelectedRow(),27);
            tbObat.setValueAt(SkorNatrium.getText(),tbObat.getSelectedRow(),28);
            tbObat.setValueAt(SkorKalium.getText(),tbObat.getSelectedRow(),29);
            tbObat.setValueAt(SkorKreatinin.getText(),tbObat.getSelectedRow(),30);
            tbObat.setValueAt(SkorHematokrit.getText(),tbObat.getSelectedRow(),31);
            tbObat.setValueAt(SkorLeukosit.getText(),tbObat.getSelectedRow(),32);
            tbObat.setValueAt(SkorGCS.getText(),tbObat.getSelectedRow(),33);
            tbObat.setValueAt(SkorUmur.getText(),tbObat.getSelectedRow(),34);
            tbObat.setValueAt(SkorChronicHealth.getText(),tbObat.getSelectedRow(),35);

            tbObat.setValueAt(TotalAPS.getText(),tbObat.getSelectedRow(),36);
            tbObat.setValueAt(TotalAPACHE.getText(),tbObat.getSelectedRow(),37);
            tbObat.setValueAt(EstimasiMortalitas.getText(),tbObat.getSelectedRow(),38);
            tbObat.setValueAt(KategoriRisiko.getText(),tbObat.getSelectedRow(),39);

            tbObat.setValueAt(NIP.getText(),tbObat.getSelectedRow(),40);
            tbObat.setValueAt(NamaPetugas.getText(),tbObat.getSelectedRow(),41);            
            emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from catatan_observasi_apache_score where no_rawat=? and tanggal=? and jam=?",3,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),7).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void simpan() {
        if (Sequel.menyimpantf("catatan_observasi_apache_score", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", "Data", 36, new String[]{
            TNoRw.getText(),
            Valid.SetTgl(Tanggal.getSelectedItem()+""),
            Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            txtSuhuTubuh.getText().trim().isEmpty() ? "0" : txtSuhuTubuh.getText(),
            txtMAP.getText().trim().isEmpty() ? "0" : txtMAP.getText(),
            txtNadi.getText().trim().isEmpty() ? "0" : txtNadi.getText(),
            txtRespirasi.getText().trim().isEmpty() ? "0" : txtRespirasi.getText(),
            txtFiO2.getText().trim().isEmpty() ? "0" : txtFiO2.getText(),
            txtPaO2.getText().trim().isEmpty() ? "0" : txtPaO2.getText(),
            txtpH.getText().trim().isEmpty() ? "0" : txtpH.getText(),
            txtNatrium.getText().trim().isEmpty() ? "0" : txtNatrium.getText(),
            txtKalium.getText().trim().isEmpty() ? "0" : txtKalium.getText(),
            txtKreatinin.getText().trim().isEmpty() ? "0" : txtKreatinin.getText(),
            txtHematokrit.getText().trim().isEmpty() ? "0" : txtHematokrit.getText(),
            txtLeukosit.getText().trim().isEmpty() ? "0" : txtLeukosit.getText(),
            txtGCS.getText().trim().isEmpty() ? "0" : txtGCS.getText(),
            cmbChronicHealth.getSelectedItem().toString(),
            SkorSuhu.getText(),
            SkorMAP.getText(),
            SkorNadi.getText(),
            SkorRespirasi.getText(),
            SkorOksigenasi.getText(),
            SkorpH.getText(),
            SkorNatrium.getText(),
            SkorKalium.getText(),
            SkorKreatinin.getText(),
            SkorHematokrit.getText(),
            SkorLeukosit.getText(),
            SkorGCS.getText(),
            SkorUmur.getText(),
            SkorChronicHealth.getText(),
            TotalAPS.getText(),
            TotalAPACHE.getText(),
            EstimasiMortalitas.getText(),
            KategoriRisiko.getText(),
            NIP.getText()
        })==true){
            tabMode.addRow(new String[]{
                TNoRw.getText(),
                TNoRM.getText(),
                TPasien.getText(),
                Umur.getText(),
                JK.getText(),
                TglLahir.getText(),
                Valid.SetTgl(Tanggal.getSelectedItem()+""),
                Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                txtSuhuTubuh.getText(),
                txtMAP.getText(),
                txtNadi.getText(),
                txtRespirasi.getText(),
                txtFiO2.getText(),
                txtPaO2.getText(),
                txtpH.getText(),
                txtNatrium.getText(),
                txtKalium.getText(),
                txtKreatinin.getText(),
                txtHematokrit.getText(),
                txtLeukosit.getText(),
                txtGCS.getText(),
                cmbChronicHealth.getSelectedItem().toString(),
                SkorSuhu.getText(),
                SkorMAP.getText(),
                SkorNadi.getText(),
                SkorRespirasi.getText(),
                SkorOksigenasi.getText(),
                SkorpH.getText(),
                SkorNatrium.getText(),
                SkorKalium.getText(),
                SkorKreatinin.getText(),
                SkorHematokrit.getText(),
                SkorLeukosit.getText(),
                SkorGCS.getText(),
                SkorUmur.getText(),
                SkorChronicHealth.getText(),
                TotalAPS.getText(),
                TotalAPACHE.getText(),
                EstimasiMortalitas.getText(),
                KategoriRisiko.getText(),
                NIP.getText(),
                NamaPetugas.getText(),                
            });
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        } 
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
