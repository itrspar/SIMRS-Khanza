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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPegawai;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.awt.Color;
import java.awt.event.KeyAdapter;


/**
 *
 * @author perpustakaan
 */
public final class RMDataCatatanObservasiQSofaScore extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;        
    private DlgCariPegawai pegawai;    
    private String TANGGALMUNDUR="yes";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMDataCatatanObservasiQSofaScore(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

       tabMode = new DefaultTableModel(null, new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir",
            "Tgl.Obser","Jam Obser",
            "Respiratory Rate","GCS","Systolic",
            "Skor Respirasi","Skor GCS","Skor Systolic",
            "Total QSOFA","Kategori Risiko",
            "NIP","Nama Petugas"
        }){
            @Override 
            public boolean isCellEditable(int rowIndex, int colIndex){ 
                return false; 
            }
        };
        tbObat.setModel(tabMode);

        // Atur ukuran kolom sesuai kebutuhan
        tbObat.setPreferredScrollableViewportSize(new Dimension(1200,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < tbObat.getColumnCount(); i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){ column.setPreferredWidth(105); }   // No.Rawat
            else if(i==1){ column.setPreferredWidth(65); }   // No.R.M.
            else if(i==2){ column.setPreferredWidth(160); }  // Nama Pasien
            else if(i==3){ column.setPreferredWidth(40); }   // Umur
            else if(i==4){ column.setPreferredWidth(30); }   // JK
            else if(i==5){ column.setPreferredWidth(90); }   // Tgl.Lahir
            else if(i==6){ column.setPreferredWidth(90); }   // Tgl.Obser
            else if(i==7){ column.setPreferredWidth(70); }   // Jam Obser
            else if(i==8){ column.setPreferredWidth(120); }  // Respiratory Rate
            else if(i==9){ column.setPreferredWidth(60); }   // GCS
            else if(i==10){ column.setPreferredWidth(80); }  // Systolic
            else if(i==11){ column.setPreferredWidth(100); } // Skor Respirasi
            else if(i==12){ column.setPreferredWidth(80); }  // Skor GCS
            else if(i==13){ column.setPreferredWidth(100); } // Skor Systolic
            else if(i==14){ column.setPreferredWidth(90); }  // Total QSOFA
            else if(i==15){ column.setPreferredWidth(120); } // Kategori Risiko
            else if(i==16){ column.setPreferredWidth(80); }  // NIP
            else if(i==17){ column.setPreferredWidth(160); } // Nama Petugas
        }


        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        KdPeg.setDocument(new batasInput((byte)20).getKata(KdPeg));
        // Set input limitations for numeric fields
        txtRespirasi.setDocument(new batasInput((byte) 5).getOnlyAngka(txtRespirasi));
        txtSistole.setDocument(new batasInput((byte) 5).getOnlyAngka(txtSistole));
        txtGCS.setDocument(new batasInput((byte) 5).getOnlyAngka(txtGCS));            
                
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
        MnPengkajianQSofaScore = new javax.swing.JMenuItem();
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
        KdPeg = new widget.TextBox();
        NmPeg = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        txtSistole = new widget.TextBox();
        jLabel15 = new widget.Label();
        jLabel45 = new widget.Label();
        SkorSistole = new widget.TextBox();
        txtRespirasi = new widget.TextBox();
        jLabel53 = new widget.Label();
        jLabel51 = new widget.Label();
        txtGCS = new widget.TextBox();
        SkorGCS = new widget.TextBox();
        jLabel71 = new widget.Label();
        jLabel75 = new widget.Label();
        TotalQSOFA = new widget.TextBox();
        KategoriRisiko = new widget.TextBox();
        jLabel80 = new widget.Label();
        jLabel74 = new widget.Label();
        SkorRespirasi = new widget.TextBox();
        jLabel24 = new widget.Label();
        jLabel29 = new widget.Label();
        jLabel30 = new widget.Label();
        jLabel54 = new widget.Label();
        jLabel55 = new widget.Label();
        jLabel52 = new widget.Label();
        jLabel85 = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPengkajianQSofaScore.setBackground(new java.awt.Color(255, 255, 254));
        MnPengkajianQSofaScore.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPengkajianQSofaScore.setForeground(new java.awt.Color(50, 50, 50));
        MnPengkajianQSofaScore.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPengkajianQSofaScore.setText("Formulir Pengkajian QSofa Score");
        MnPengkajianQSofaScore.setName("MnPengkajianQSofaScore"); // NOI18N
        MnPengkajianQSofaScore.setPreferredSize(new java.awt.Dimension(260, 26));
        MnPengkajianQSofaScore.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPengkajianQSofaScoreActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPengkajianQSofaScore);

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ QSOFA (Quick Sequential Organ Failure Assessment) Score ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "26-02-2026" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "26-02-2026" }));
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
        FormInput.setPreferredSize(new java.awt.Dimension(100, 300));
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
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "26-02-2026" }));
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

        jLabel18.setText("Petugas / Dokter :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(420, 40, 110, 23);

        KdPeg.setEditable(false);
        KdPeg.setHighlighter(null);
        KdPeg.setName("KdPeg"); // NOI18N
        KdPeg.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdPegKeyPressed(evt);
            }
        });
        FormInput.add(KdPeg);
        KdPeg.setBounds(540, 40, 94, 23);

        NmPeg.setEditable(false);
        NmPeg.setName("NmPeg"); // NOI18N
        FormInput.add(NmPeg);
        NmPeg.setBounds(640, 40, 187, 23);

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
        btnPetugas.setBounds(830, 40, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(625, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(689, 10, 160, 23);

        txtSistole.setFocusTraversalPolicyProvider(true);
        txtSistole.setName("txtSistole"); // NOI18N
        txtSistole.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSistoleKeyReleased(evt);
            }
        });
        FormInput.add(txtSistole);
        txtSistole.setBounds(360, 170, 50, 23);

        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel15.setText("Quick Sequential Organ Failure Assessment Score");
        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(20, 80, 330, 23);

        jLabel45.setText("Skor :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(500, 170, 40, 23);

        SkorSistole.setBackground(new java.awt.Color(255, 255, 0));
        SkorSistole.setFocusTraversalPolicyProvider(true);
        SkorSistole.setName("SkorSistole"); // NOI18N
        SkorSistole.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorSistoleKeyPressed(evt);
            }
        });
        FormInput.add(SkorSistole);
        SkorSistole.setBounds(550, 170, 40, 23);

        txtRespirasi.setFocusTraversalPolicyProvider(true);
        txtRespirasi.setName("txtRespirasi"); // NOI18N
        txtRespirasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtRespirasiKeyReleased(evt);
            }
        });
        FormInput.add(txtRespirasi);
        txtRespirasi.setBounds(360, 110, 50, 23);

        jLabel53.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel53.setText(":");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(350, 170, 20, 23);

        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel51.setText("mmHg");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(420, 170, 40, 23);

        txtGCS.setFocusTraversalPolicyProvider(true);
        txtGCS.setName("txtGCS"); // NOI18N
        txtGCS.setPreferredSize(new java.awt.Dimension(25, 26));
        txtGCS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtGCSKeyReleased(evt);
            }
        });
        FormInput.add(txtGCS);
        txtGCS.setBounds(360, 140, 50, 23);

        SkorGCS.setBackground(new java.awt.Color(255, 255, 51));
        SkorGCS.setFocusTraversalPolicyProvider(true);
        SkorGCS.setName("SkorGCS"); // NOI18N
        SkorGCS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorGCSKeyPressed(evt);
            }
        });
        FormInput.add(SkorGCS);
        SkorGCS.setBounds(550, 140, 40, 23);

        jLabel71.setText("Skor :");
        jLabel71.setName("jLabel71"); // NOI18N
        FormInput.add(jLabel71);
        jLabel71.setBounds(500, 140, 40, 23);

        jLabel75.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel75.setText("Hasil :");
        jLabel75.setName("jLabel75"); // NOI18N
        FormInput.add(jLabel75);
        jLabel75.setBounds(20, 200, 80, 23);

        TotalQSOFA.setBackground(new java.awt.Color(255, 255, 0));
        TotalQSOFA.setFocusTraversalPolicyProvider(true);
        TotalQSOFA.setName("TotalQSOFA"); // NOI18N
        TotalQSOFA.setPreferredSize(new java.awt.Dimension(25, 26));
        TotalQSOFA.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalQSOFAKeyPressed(evt);
            }
        });
        FormInput.add(TotalQSOFA);
        TotalQSOFA.setBounds(110, 230, 50, 23);

        KategoriRisiko.setBackground(new java.awt.Color(255, 255, 0));
        KategoriRisiko.setFocusTraversalPolicyProvider(true);
        KategoriRisiko.setName("KategoriRisiko"); // NOI18N
        KategoriRisiko.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KategoriRisikoKeyPressed(evt);
            }
        });
        FormInput.add(KategoriRisiko);
        KategoriRisiko.setBounds(270, 230, 330, 23);

        jLabel80.setText("Total QSOFA :");
        jLabel80.setName("jLabel80"); // NOI18N
        FormInput.add(jLabel80);
        jLabel80.setBounds(20, 230, 80, 23);

        jLabel74.setText("Skor :");
        jLabel74.setName("jLabel74"); // NOI18N
        FormInput.add(jLabel74);
        jLabel74.setBounds(500, 110, 40, 23);

        SkorRespirasi.setBackground(new java.awt.Color(255, 255, 0));
        SkorRespirasi.setFocusTraversalPolicyProvider(true);
        SkorRespirasi.setName("SkorRespirasi"); // NOI18N
        SkorRespirasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorRespirasiKeyPressed(evt);
            }
        });
        FormInput.add(SkorRespirasi);
        SkorRespirasi.setBounds(550, 110, 40, 23);

        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel24.setText("1. Respiratory rate | nilai abnormal ≥ 22 kali/menit");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(20, 110, 300, 23);

        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel29.setText("2. GCS | nilai abnormal GCS < 15");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(20, 140, 270, 23);

        jLabel30.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel30.setText("3. Tekanan Darah Sistolik | nilai abnormal ≤ 100 mmHg");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(20, 170, 300, 23);

        jLabel54.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel54.setText(":");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(350, 110, 20, 23);

        jLabel55.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel55.setText(":");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(350, 140, 20, 23);

        jLabel52.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel52.setText("/ menit");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(420, 110, 40, 23);

        jLabel85.setText("Kategori Risiko :");
        jLabel85.setName("jLabel85"); // NOI18N
        FormInput.add(jLabel85);
        jLabel85.setBounds(170, 230, 90, 23);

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
        }else if(KdPeg.getText().trim().equals("")||NmPeg.getText().trim().equals("")){
            Valid.textKosong(KdPeg,"Petugas / Dokter");
        }else if(NmPeg.getText().trim().equals("")||NmPeg.getText().trim().equals("")){
            Valid.textKosong(NmPeg,"Petugas / Dokter");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                // Jika Admin, langsung simpan
                calculateQSOFAScore();
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                    calculateQSOFAScore();
                    simpan();
                }
            } 
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,txtSistole,BtnBatal);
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
                if(KdPeg.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString())){
                    if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                        hapus();
                    }
                }else{
                    JOptionPane.showMessageDialog(null,"Hanya bisa dihapus oleh petugas / Dokter yang bersangkutan..!!");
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
        }else if(KdPeg.getText().trim().equals("")||NmPeg.getText().trim().equals("")){
            Valid.textKosong(KdPeg,"Petugas / Dokter");
        }else if(NmPeg.getText().trim().equals("")||NmPeg.getText().trim().equals("")){
            Valid.textKosong(NmPeg,"Petugas / Dokter");
        }else{ 
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    calculateQSOFAScore();
                    ganti();
                }else{
                    if(KdPeg.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString())){
                        if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                                calculateQSOFAScore();
                                ganti();
                            }
                        }
                    }else{
                        JOptionPane.showMessageDialog(null,"Hanya bisa diganti oleh petugas / dokter yang bersangkutan..!!");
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

        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, 
                "Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        } else {
            try {
                // Generate HTML report untuk qSOFA
                String htmlContent = generateQsofaScoreReport();

                // Create temporary HTML file
                File tempFile = File.createTempFile("qsofa_score_report", ".html");
                tempFile.deleteOnExit();

                try (FileWriter writer = new FileWriter(tempFile, StandardCharsets.UTF_8)) {
                    writer.write(htmlContent);
                }

                // Open in default browser for printing
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(tempFile.toURI());
                } else {
                    JOptionPane.showMessageDialog(null, 
                        "Tidak dapat membuka browser. File tersimpan di: " + tempFile.getAbsolutePath());
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error generating report: " + e.getMessage());
                e.printStackTrace();
            }
        }

        this.setCursor(Cursor.getDefaultCursor());
}//GEN-LAST:event_BtnPrintActionPerformed

    private String generateQsofaScoreReport() {
    StringBuilder html = new StringBuilder();
    html.append("<!DOCTYPE html>\n")
        .append("<html>\n")
        .append("<head>\n")
        .append("    <meta charset='UTF-8'>\n")
        .append("    <title>Data Catatan Observasi qSOFA Score</title>\n")
        .append("    <style>\n")
        .append(getReportCSS())
        .append("    </style>\n")
        .append("</head>\n")
        .append("<body>\n")
        .append("    <div class='report-container'>\n")
        .append(generateHeaderQsofa())
        .append(generateDataTableQsofa())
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

private String generateHeaderQsofa() {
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
          .append("    <div class='report-title'>Data Catatan Observasi qSOFA Score</div>\n")
          .append("    <div class='date-range'>Periode: ").append(DTPCari1.getSelectedItem())
          .append(" s.d ").append(DTPCari2.getSelectedItem()).append("</div>\n")
          .append("</div>\n");
    return header.toString();
}

private String generateDataTableQsofa() {
    StringBuilder table = new StringBuilder();
    String sql = buildQueryQsofa();

    table.append("<table class='data-table'>\n")
         .append("  <thead>\n")
         .append("    <tr>\n")
         .append("      <th>No</th><th>No. Rawat</th><th>No. RM</th><th>Nama Pasien</th>\n")
         .append("      <th>Umur</th><th>JK</th><th>Tgl. Lahir</th>\n")
         .append("      <th>Tanggal</th><th>Jam</th>\n")
         .append("      <th>Respirasi</th><th>GCS</th><th>Sistole</th>\n")
         .append("      <th>Skor Resp</th><th>Skor GCS</th><th>Skor Sistole</th>\n")
         .append("      <th><b>Total QSOFA</b></th><th>Kategori Risiko</th><th>Petugas</th>\n")
         .append("    </tr>\n")
         .append("  </thead>\n")
         .append("  <tbody>\n");

    try {
        PreparedStatement ps = koneksi.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        int no = 1;

        while (rs.next()) {
            table.append("    <tr>\n")
                 .append("      <td>").append(no++).append("</td>\n")
                 .append("      <td>").append(rs.getString("no_rawat")).append("</td>\n")
                 .append("      <td>").append(rs.getString("no_rkm_medis")).append("</td>\n")
                 .append("      <td>").append(rs.getString("nm_pasien")).append("</td>\n")
                 .append("      <td>").append(rs.getString("umurdaftar")).append(" ").append(rs.getString("sttsumur")).append("</td>\n")
                 .append("      <td>").append(rs.getString("jk")).append("</td>\n")
                 .append("      <td>").append(rs.getString("tgl_lahir")).append("</td>\n")
                 .append("      <td>").append(rs.getString("tanggal")).append("</td>\n")
                 .append("      <td>").append(rs.getString("jam")).append("</td>\n")
                 .append("      <td>").append(rs.getString("respirasi")).append("</td>\n")
                 .append("      <td>").append(rs.getString("gcs")).append("</td>\n")
                 .append("      <td>").append(rs.getString("sistole")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_respirasi")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_gcs")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_sistole")).append("</td>\n")
                 .append("      <td><strong>").append(rs.getString("total_qsofa")).append("</strong></td>\n")
                 .append("      <td>").append(rs.getString("kategori_risiko")).append("</td>\n")
                 .append("      <td>").append(rs.getString("nama")).append("</td>\n")
                 .append("    </tr>\n");
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        e.printStackTrace();
    }

    table.append("  </tbody>\n</table>\n");
    return table.toString();
}

private String buildQueryQsofa() {
    String baseQuery = "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
        "reg_periksa.umurdaftar, reg_periksa.sttsumur, pasien.jk, pasien.tgl_lahir, " +
        "catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam, " +
        "catatan_observasi_qsofa_score.respirasi, catatan_observasi_qsofa_score.gcs, catatan_observasi_qsofa_score.sistole, " +
        "catatan_observasi_qsofa_score.skor_respirasi, catatan_observasi_qsofa_score.skor_gcs, catatan_observasi_qsofa_score.skor_sistole, " +
        "catatan_observasi_qsofa_score.total_qsofa, catatan_observasi_qsofa_score.kategori_risiko, " +
        "catatan_observasi_qsofa_score.nip, pegawai.nama " +
        "FROM catatan_observasi_qsofa_score " +
        "INNER JOIN reg_periksa ON catatan_observasi_qsofa_score.no_rawat=reg_periksa.no_rawat " +
        "INNER JOIN pasien ON reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
        "INNER JOIN pegawai ON catatan_observasi_qsofa_score.nip=pegawai.nik " +
        "WHERE catatan_observasi_qsofa_score.tanggal BETWEEN '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") +
        "' AND '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "'";

    if (!TCari.getText().trim().equals("")) {
        baseQuery += " AND (reg_periksa.no_rawat LIKE '%" + TCari.getText().trim() + "%' OR " +
            "pasien.no_rkm_medis LIKE '%" + TCari.getText().trim() + "%' OR " +
            "pasien.nm_pasien LIKE '%" + TCari.getText().trim() + "%' OR " +
            "catatan_observasi_qsofa_score.nip LIKE '%" + TCari.getText().trim() + "%' OR " +
            "pegawai.nama LIKE '%" + TCari.getText().trim() + "%')";
    }

    baseQuery += " ORDER BY catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam";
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
            runBackground(() ->tampil());
            TCari.setText("");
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
        if(tabMode.getRowCount() != 0){
            try {
                // ✅ cek dulu kondisi ChkKejadian
                if (ChkKejadian.isSelected()) {
                    int jawab = JOptionPane.showConfirmDialog(
                        null,
                        "Matikan jam otomatis (ChkKejadian)?",
                        "Konfirmasi",
                        JOptionPane.YES_NO_OPTION
                    );

                    if (jawab == JOptionPane.YES_OPTION) {
                        ChkKejadian.setSelected(false);
                    }
                }

                // baru load data
                getData();
            } catch (java.lang.NullPointerException e) {
                // bisa diabaikan
            }
        }
}//GEN-LAST:event_tbObatMouseClicked

    private void tbObatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbObatKeyPressed
        if(tabMode.getRowCount() != 0){
            if ((evt.getKeyCode() == KeyEvent.VK_ENTER) || 
                (evt.getKeyCode() == KeyEvent.VK_UP) || 
                (evt.getKeyCode() == KeyEvent.VK_DOWN)) {
                try {
                    // ✅ cek kondisi ChkKejadian
                    if (ChkKejadian.isSelected()) {
                        int jawab = JOptionPane.showConfirmDialog(
                            null,
                            "Matikan jam otomatis (ChkKejadian)?",
                            "Konfirmasi",
                            JOptionPane.YES_NO_OPTION
                        );

                        if (jawab == JOptionPane.YES_OPTION) {
                            ChkKejadian.setSelected(false);
                        }
                    }

                    // baru load data
                    getData();
                } catch (java.lang.NullPointerException e) {
                    // bisa diabaikan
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

    private void KdPegKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdPegKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){            
            NmPeg.setText(Sequel.CariPegawai(KdPeg.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Detik.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            txtRespirasi.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnPetugasActionPerformed(null);
        }
    }//GEN-LAST:event_KdPegKeyPressed

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasActionPerformed
        if (pegawai == null || !pegawai.isDisplayable()) {
            pegawai=new DlgCariPegawai(null,false);
            pegawai.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            pegawai.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(pegawai.getTable().getSelectedRow()!= -1){                   
                        KdPeg.setText(pegawai.getTable().getValueAt(pegawai.getTable().getSelectedRow(),0).toString());
                        NmPeg.setText(pegawai.getTable().getValueAt(pegawai.getTable().getSelectedRow(),1).toString());
                    }  
                    KdPeg.requestFocus();
                    pegawai=null;
                }
            });
            
            pegawai.getTable().addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if(e.getKeyCode()==KeyEvent.VK_SPACE){
                        pegawai.dispose();
                    }
                }
            });

            pegawai.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            pegawai.setLocationRelativeTo(internalFrame1);
        }
        if (pegawai == null) return;
        if (!pegawai.isVisible()) {
            pegawai.emptTeks();
        }
        
        if (pegawai.isVisible()) {
            pegawai.toFront();
            return;
        }
        pegawai.setVisible(true);
    }//GEN-LAST:event_btnPetugasActionPerformed

    private void btnPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugasKeyPressed
        Valid.pindah(evt,Detik,txtRespirasi);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnPengkajianQSofaScoreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnPengkajianQSofaScoreActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());  
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
                Valid.MyReportqry("rptFormulirCatatanObservasiQSofaScore.jasper","report","::[ Formulir Catatan Observasi QSOFA Score ]::",
                    "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                    "reg_periksa.umurdaftar, reg_periksa.sttsumur, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
                    "pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, " +
                    "pasien.jk, pasien.tgl_lahir, catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam, " +
                    "catatan_observasi_qsofa_score.respirasi, catatan_observasi_qsofa_score.gcs, catatan_observasi_qsofa_score.sistole, " +
                    "catatan_observasi_qsofa_score.skor_respirasi, catatan_observasi_qsofa_score.skor_gcs, catatan_observasi_qsofa_score.skor_sistole, " +
                    "catatan_observasi_qsofa_score.total_qsofa, catatan_observasi_qsofa_score.kategori_risiko,  " +
                    "catatan_observasi_qsofa_score.nip, pegawai.nama " +
                    "from catatan_observasi_qsofa_score " +
                    "inner join reg_periksa on catatan_observasi_qsofa_score.no_rawat=reg_periksa.no_rawat " +
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                    "inner join pegawai on catatan_observasi_qsofa_score.nip=pegawai.nik " +
                    "where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"' " +
                    "order by catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam",param);
        }
    }//GEN-LAST:event_MnPengkajianQSofaScoreActionPerformed

    private void SkorSistoleKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorSistoleKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorSistoleKeyPressed

    private void SkorGCSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorGCSKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorGCSKeyPressed

    private void TotalQSOFAKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalQSOFAKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalQSOFAKeyPressed

    private void KategoriRisikoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KategoriRisikoKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KategoriRisikoKeyPressed

    private void txtRespirasiKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRespirasiKeyReleased
        // Small delay untuk menghindari kalkulasi berlebihan saat typing cepat
        Timer timer = new Timer(300, e -> calculateQSOFAScore());
        timer.setRepeats(false);
        timer.start();
    }//GEN-LAST:event_txtRespirasiKeyReleased

    private void txtGCSKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtGCSKeyReleased
        // Small delay untuk menghindari kalkulasi berlebihan saat typing cepat
        Timer timer = new Timer(300, e -> calculateQSOFAScore());
        timer.setRepeats(false);
        timer.start();
    }//GEN-LAST:event_txtGCSKeyReleased

    private void txtSistoleKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSistoleKeyReleased
        // Small delay untuk menghindari kalkulasi berlebihan saat typing cepat
        Timer timer = new Timer(300, e -> calculateQSOFAScore());
        timer.setRepeats(false);
        timer.start();
    }//GEN-LAST:event_txtSistoleKeyReleased

    private void SkorRespirasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorRespirasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorRespirasiKeyPressed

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
            RMDataCatatanObservasiQSofaScore dialog = new RMDataCatatanObservasiQSofaScore(new javax.swing.JFrame(), true);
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
    private widget.PanelBiasa FormInput;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.TextBox KategoriRisiko;
    private widget.TextBox KdPeg;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnPengkajianQSofaScore;
    private widget.TextBox NmPeg;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.TextBox SkorGCS;
    private widget.TextBox SkorRespirasi;
    private widget.TextBox SkorSistole;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextBox TotalQSOFA;
    private widget.TextBox Umur;
    private widget.Button btnPetugas;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel24;
    private widget.Label jLabel29;
    private widget.Label jLabel30;
    private widget.Label jLabel4;
    private widget.Label jLabel45;
    private widget.Label jLabel51;
    private widget.Label jLabel52;
    private widget.Label jLabel53;
    private widget.Label jLabel54;
    private widget.Label jLabel55;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel71;
    private widget.Label jLabel74;
    private widget.Label jLabel75;
    private widget.Label jLabel8;
    private widget.Label jLabel80;
    private widget.Label jLabel85;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    private widget.TextBox txtGCS;
    private widget.TextBox txtRespirasi;
    private widget.TextBox txtSistole;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
    Valid.tabelKosong(tabMode);
    try {
        if (TCari.getText().trim().equals("")) {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur, " +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam, " +
                "catatan_observasi_qsofa_score.respirasi, catatan_observasi_qsofa_score.gcs, catatan_observasi_qsofa_score.sistole, " +
                "catatan_observasi_qsofa_score.skor_respirasi, catatan_observasi_qsofa_score.skor_gcs, catatan_observasi_qsofa_score.skor_sistole, " +
                "catatan_observasi_qsofa_score.total_qsofa, catatan_observasi_qsofa_score.kategori_risiko,  " +
                "catatan_observasi_qsofa_score.nip, pegawai.nama " +
                "FROM catatan_observasi_qsofa_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_qsofa_score.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN pegawai ON catatan_observasi_qsofa_score.nip = pegawai.nik " +
                "WHERE catatan_observasi_qsofa_score.tanggal BETWEEN ? AND ? " +
                "ORDER BY catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam"
            );
        } else {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur, " +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam, " +
                "catatan_observasi_qsofa_score.respirasi, catatan_observasi_qsofa_score.gcs, catatan_observasi_qsofa_score.sistole, " +
                "catatan_observasi_qsofa_score.skor_respirasi, catatan_observasi_qsofa_score.skor_gcs, catatan_observasi_qsofa_score.skor_sistole, " +
                "catatan_observasi_qsofa_score.total_qsofa, catatan_observasi_qsofa_score.kategori_risiko,  " +
                "catatan_observasi_qsofa_score.nip, pegawai.nama " +
                "FROM catatan_observasi_qsofa_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_qsofa_score.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN pegawai ON catatan_observasi_qsofa_score.nip = pegawai.nik " +
                "WHERE catatan_observasi_qsofa_score.tanggal BETWEEN ? AND ? " +
                "AND (reg_periksa.no_rawat LIKE ? OR pasien.no_rkm_medis LIKE ? OR pasien.nm_pasien LIKE ? " +
                "OR catatan_observasi_qsofa_score.nip LIKE ? OR pegawai.nama LIKE ?) " +
                "ORDER BY catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam"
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
                    rs.getString("respirasi"), rs.getString("gcs"), rs.getString("sistole"),
                    rs.getString("skor_respirasi"), rs.getString("skor_gcs"), rs.getString("skor_sistole"),
                    rs.getString("total_qsofa"),rs.getString("kategori_risiko"), 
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
        txtRespirasi.setText("0");
        txtGCS.setText("0");
        txtSistole.setText("0");        
        SkorRespirasi.setText("0");
        SkorGCS.setText("0");
        SkorSistole.setText("0");        
        TotalQSOFA.setText("0");
        KategoriRisiko.setText("");        
        Tanggal.setDate(new Date());
        
        TNoRw.requestFocus();
    } 
    
    public void calculateQSOFAScore() {
    try {
        // Ambil nilai input dari text field
        String respirasiText = txtRespirasi.getText().trim();
        String gcsText = txtGCS.getText().trim();
        String sistoleText = txtSistole.getText().trim();
        
        // Validasi input tidak kosong - hanya clear hasil jika ada field kosong
        if (respirasiText.isEmpty() || gcsText.isEmpty() || sistoleText.isEmpty()) {
            // Clear semua hasil tanpa menampilkan warning
            SkorRespirasi.setText("");
            SkorGCS.setText("");
            SkorSistole.setText("");
            TotalQSOFA.setText("");
            KategoriRisiko.setText("");
            
            // Reset warna ke default
            TotalQSOFA.setBackground(Color.YELLOW);
            KategoriRisiko.setBackground(Color.YELLOW);
            return;
        }
        
        // Parse nilai input
        int respirasi = Integer.parseInt(respirasiText);
        int gcs = Integer.parseInt(gcsText);
        int sistole = Integer.parseInt(sistoleText);
        
        // Hitung skor untuk setiap parameter
        int skorRespirasi = (respirasi >= 22) ? 1 : 0;
        int skorGCS = (gcs <= 13) ? 1 : 0;
        int skorSistole = (sistole <= 100) ? 1 : 0;
        
        // Hitung total skor
        int totalQSOFA = skorRespirasi + skorGCS + skorSistole;
        
        // Tentukan kategori risiko
        String kategoriRisiko;
        if (totalQSOFA >= 2) {
            kategoriRisiko = "Suggestif Sepsis - Risiko Mortalitas Tinggi";
        } else {
            kategoriRisiko = "Tidak Suggestif Sepsis - Risiko Mortalitas Rendah";
        }
        
        // Tampilkan hasil di text field
        SkorRespirasi.setText(String.valueOf(skorRespirasi));
        SkorGCS.setText(String.valueOf(skorGCS));
        SkorSistole.setText(String.valueOf(skorSistole));
        TotalQSOFA.setText(String.valueOf(totalQSOFA));
        KategoriRisiko.setText(kategoriRisiko);
        
        // Set warna background berdasarkan total skor
        Color softRed = new Color(255, 230, 230); // Soft red color
        Color defaultColor = Color.YELLOW;
        
        if (totalQSOFA >= 2) {
            TotalQSOFA.setBackground(softRed);
            KategoriRisiko.setBackground(softRed);
        } else {
            TotalQSOFA.setBackground(defaultColor);
            KategoriRisiko.setBackground(defaultColor);
        }
        
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Input harus berupa angka yang valid!", "Error", JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Terjadi kesalahan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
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
            txtRespirasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());  
            txtGCS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString()); // ✅ diperbaiki 
            txtSistole.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString()); 
            SkorRespirasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            SkorGCS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            SkorSistole.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            TotalQSOFA.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());            
            KategoriRisiko.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());           
            KdPeg.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            NmPeg.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
           
            calculateQSOFAScore();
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
        BtnSimpan.setEnabled(akses.getcatatan_observasi_qsofa());
        BtnHapus.setEnabled(akses.getcatatan_observasi_qsofa());
        BtnEdit.setEnabled(akses.getcatatan_observasi_qsofa());
        BtnPrint.setEnabled(akses.getcatatan_observasi_qsofa()); 
        if(akses.getjml2()>=1){
            KdPeg.setEditable(false);
            btnPetugas.setEnabled(false);
            KdPeg.setText(akses.getkode());
            NmPeg.setText(Sequel.CariPegawai(KdPeg.getText()));
            if(NmPeg.getText().equals("")){
                KdPeg.setText("");
                JOptionPane.showMessageDialog(null,"User login cek kembali ...!!");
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
       if (Sequel.mengedittf("catatan_observasi_qsofa_score", "no_rawat=? and tanggal=? and jam=?",
                    "no_rawat=?,tanggal=?,jam=?,respirasi=?,gcs=?,sistole=?,"
                    + "skor_respirasi=?,skor_gcs=?,skor_sistole=?,"
                    + "total_qsofa=?,kategori_risiko=?,nip=?", 15, new String[]{                    
                        TNoRw.getText(),
                        Valid.SetTgl(Tanggal.getSelectedItem()+""),
                        Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                        txtRespirasi.getText().trim().isEmpty() ? "0" : txtRespirasi.getText(),
                        txtGCS.getText().trim().isEmpty() ? "0" : txtGCS.getText(),
                        txtSistole.getText().trim().isEmpty() ? "0" : txtSistole.getText(),
                        SkorRespirasi.getText(), 
                        SkorGCS.getText(),
                        SkorSistole.getText(),
                        TotalQSOFA.getText(),
                        KategoriRisiko.getText(),                                    
                        KdPeg.getText(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 7).toString(),
        }
        ) == true) {
            // update model di tabel sesuai perubahan
            tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
            tbObat.setValueAt(Umur.getText(),tbObat.getSelectedRow(),3);
            tbObat.setValueAt(JK.getText(),tbObat.getSelectedRow(),4);
            tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),5);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+""),tbObat.getSelectedRow(),6);
            tbObat.setValueAt(Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),tbObat.getSelectedRow(),7);
            tbObat.setValueAt(txtRespirasi.getText(),tbObat.getSelectedRow(),8);
            tbObat.setValueAt(txtGCS.getText(),tbObat.getSelectedRow(),9);
            tbObat.setValueAt(txtSistole.getText(),tbObat.getSelectedRow(),10);
            tbObat.setValueAt(SkorRespirasi.getText(),tbObat.getSelectedRow(),11);
            tbObat.setValueAt(SkorGCS.getText(),tbObat.getSelectedRow(),12);
            tbObat.setValueAt(SkorSistole.getText(),tbObat.getSelectedRow(),13);
            tbObat.setValueAt(TotalQSOFA.getText(),tbObat.getSelectedRow(),14);
            tbObat.setValueAt(KategoriRisiko.getText(),tbObat.getSelectedRow(),15);            
            tbObat.setValueAt(KdPeg.getText(),tbObat.getSelectedRow(),16);
            tbObat.setValueAt(NmPeg.getText(),tbObat.getSelectedRow(),17); 
            
            emptTeks();
            runBackground(() ->tampil());
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from catatan_observasi_qsofa_score where no_rawat=? and tanggal=? and jam=?",3,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),7).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());            
            emptTeks();
            runBackground(() ->tampil());
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void simpan() {
        if (Sequel.menyimpantf("catatan_observasi_qsofa_score", "?,?,?,?,?,?,?,?,?,?,?,?", "Data", 12, new String[]{
            TNoRw.getText(),
            Valid.SetTgl(Tanggal.getSelectedItem()+""),
            Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            txtRespirasi.getText().trim().isEmpty() ? "0" : txtRespirasi.getText(),
            txtGCS.getText().trim().isEmpty() ? "0" : txtGCS.getText(),
            txtSistole.getText().trim().isEmpty() ? "0" : txtSistole.getText(),
            SkorRespirasi.getText(), 
            SkorGCS.getText(),
            SkorSistole.getText(),             
            TotalQSOFA.getText(), 
            KategoriRisiko.getText(),                        
            KdPeg.getText()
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
                txtRespirasi.getText(),
                txtGCS.getText(),  
                txtSistole.getText(),  
                SkorRespirasi.getText(), 
                SkorGCS.getText(),
                SkorSistole.getText(),                                 
                TotalQSOFA.getText(),                  
                KategoriRisiko.getText(),
                KdPeg.getText(),
                NmPeg.getText(),                
            });
            LCount.setText(""+tabMode.getRowCount());
            
            emptTeks();
            runBackground(() ->tampil());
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
