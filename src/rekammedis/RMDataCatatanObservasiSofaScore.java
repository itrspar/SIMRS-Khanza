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
import java.awt.event.WindowListener;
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
public final class RMDataCatatanObservasiSofaScore extends javax.swing.JDialog {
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
    public RMDataCatatanObservasiSofaScore(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

       tabMode = new DefaultTableModel(null, new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir","Tgl.Obser","Jam Obser",
            "PaO2(mmHg)","FiO2(%)","Ventilator","MAP","Vasopresor","GCS","Platelet",
            "Kreatinin(mg/dL)","Urin(ml/24h)","Bilirubin",
            "Skor Respirasi","Skor Kardiovaskular","Skor Neurologi","Skor Hematologi","Skor Renal","Skor Hepatik",
            "Total SOFA","Delta SOFA","Mortalitas","Kategori Risiko",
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
            if(i==0){ column.setPreferredWidth(105); }    // No.Rawat
            else if(i==1){ column.setPreferredWidth(65); } // No.R.M.
            else if(i==2){ column.setPreferredWidth(160); } // Nama Pasien
            else if(i==3){ column.setPreferredWidth(40); }  // Umur
            else if(i==4){ column.setPreferredWidth(30); }  // JK
            else if(i==5){ column.setPreferredWidth(90); }  // Tgl.Lahir
            else if(i==6){ column.setPreferredWidth(90); }  // Tgl.Obser
            else if(i==7){ column.setPreferredWidth(70); }  // Jam Obser
            else if(i==8){ column.setPreferredWidth(80); }  // PaO2(mmHg)
            else if(i==9){ column.setPreferredWidth(60); }  // FiO2(%)
            else if(i==10){ column.setPreferredWidth(80); } // Ventilator
            else if(i==11){ column.setPreferredWidth(60); } // MAP
            else if(i==12){ column.setPreferredWidth(80); } // Vasopresor
            else if(i==13){ column.setPreferredWidth(50); } // GCS
            else if(i==14){ column.setPreferredWidth(80); } // Platelet
            else if(i==15){ column.setPreferredWidth(100); } // Kreatinin
            else if(i==16){ column.setPreferredWidth(90); }  // Urin(ml/24h)
            else if(i==17){ column.setPreferredWidth(80); }  // Bilirubin
            else if(i==18){ column.setPreferredWidth(100); } // Skor Respirasi
            else if(i==19){ column.setPreferredWidth(120); } // Skor Kardiovaskular
            else if(i==20){ column.setPreferredWidth(100); } // Skor Neurologi
            else if(i==21){ column.setPreferredWidth(100); } // Skor Hematologi
            else if(i==22){ column.setPreferredWidth(80); }  // Skor Renal
            else if(i==23){ column.setPreferredWidth(80); }  // Skor Hepatik
            else if(i==24){ column.setPreferredWidth(90); }  // Total SOFA
            else if(i==25){ column.setPreferredWidth(90); }  // Delta SOFA
            else if(i==26){ column.setPreferredWidth(90); }  // Mortalitas
            else if(i==27){ column.setPreferredWidth(120); } // Kategori Risiko
            else if(i==28){ column.setPreferredWidth(80); }  // NIP
            else if(i==29){ column.setPreferredWidth(160); } // Nama Petugas
        }

        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        NIP.setDocument(new batasInput((byte)20).getKata(NIP));
        // Set input limitations for numeric fields
        txtPaO2.setDocument(new batasInput((byte) 5).getOnlyAngka(txtPaO2));
        txtFiO2.setDocument(new batasInput((byte) 3).getOnlyAngka(txtFiO2));
        txtMAP.setDocument(new batasInput((byte) 5).getOnlyAngka(txtMAP));
        txtGCS.setDocument(new batasInput((byte) 2).getOnlyAngka(txtGCS));
        txtPlatelet.setDocument(new batasInput((byte) 5).getOnlyAngka(txtPlatelet));
        txtKreatinin.setDocument(new batasInput((byte) 5).getOnlyAngka(txtKreatinin));
        txtUrinOutput.setDocument(new batasInput((byte) 5).getOnlyAngka(txtUrinOutput));
        txtBilirubin.setDocument(new batasInput((byte) 5).getOnlyAngka(txtBilirubin));
        txtSOFASebelum.setDocument(new batasInput((byte) 2).getOnlyAngka(txtSOFASebelum));
             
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
        MnPengkajianSofaScore = new javax.swing.JMenuItem();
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
        txtPlatelet = new widget.TextBox();
        jLabel20 = new widget.Label();
        txtMAP = new widget.TextBox();
        txtSOFASebelum = new widget.TextBox();
        jLabel28 = new widget.Label();
        jLabel31 = new widget.Label();
        jLabel14 = new widget.Label();
        jLabel15 = new widget.Label();
        jLabel45 = new widget.Label();
        SkorKardio = new widget.TextBox();
        jLabel46 = new widget.Label();
        SkorHemato = new widget.TextBox();
        txtPaO2 = new widget.TextBox();
        txtFiO2 = new widget.TextBox();
        jLabel53 = new widget.Label();
        jLabel51 = new widget.Label();
        jLabel65 = new widget.Label();
        txtBilirubin = new widget.TextBox();
        jLabel66 = new widget.Label();
        SkorHepatik = new widget.TextBox();
        jLabel70 = new widget.Label();
        txtGCS = new widget.TextBox();
        SkorNeuro = new widget.TextBox();
        jLabel71 = new widget.Label();
        jLabel75 = new widget.Label();
        TotalSOFA = new widget.TextBox();
        EstimasiMortalitas = new widget.TextBox();
        DeltaSOFA = new widget.TextBox();
        jLabel76 = new widget.Label();
        jLabel78 = new widget.Label();
        jLabel79 = new widget.Label();
        KategoriRisiko = new widget.TextBox();
        jLabel80 = new widget.Label();
        jLabel43 = new widget.Label();
        cmbVentilator = new widget.ComboBox();
        jLabel74 = new widget.Label();
        SkorRespirasi = new widget.TextBox();
        jLabel44 = new widget.Label();
        cmbVasopresor = new widget.ComboBox();
        jLabel24 = new widget.Label();
        jLabel29 = new widget.Label();
        jLabel30 = new widget.Label();
        jLabel32 = new widget.Label();
        jLabel69 = new widget.Label();
        txtKreatinin = new widget.TextBox();
        jLabel81 = new widget.Label();
        txtUrinOutput = new widget.TextBox();
        jLabel82 = new widget.Label();
        jLabel83 = new widget.Label();
        jLabel84 = new widget.Label();
        SkorRenal = new widget.TextBox();
        jLabel33 = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPengkajianSofaScore.setBackground(new java.awt.Color(255, 255, 254));
        MnPengkajianSofaScore.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPengkajianSofaScore.setForeground(new java.awt.Color(50, 50, 50));
        MnPengkajianSofaScore.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPengkajianSofaScore.setText("Formulir Pengkajian Sofa Score");
        MnPengkajianSofaScore.setName("MnPengkajianSofaScore"); // NOI18N
        MnPengkajianSofaScore.setPreferredSize(new java.awt.Dimension(260, 26));
        MnPengkajianSofaScore.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPengkajianSofaScoreActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPengkajianSofaScore);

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ SOFA Score Calculator - Sequential Organ Failure Assessment ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-09-2025" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-09-2025" }));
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
        FormInput.setPreferredSize(new java.awt.Dimension(100, 520));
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
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-09-2025" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                TanggalItemStateChanged(evt);
            }
        });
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
        Jam.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                JamItemStateChanged(evt);
            }
        });
        Jam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamKeyPressed(evt);
            }
        });
        FormInput.add(Jam);
        Jam.setBounds(178, 40, 62, 23);

        Menit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Menit.setName("Menit"); // NOI18N
        Menit.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                MenitItemStateChanged(evt);
            }
        });
        Menit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenitKeyPressed(evt);
            }
        });
        FormInput.add(Menit);
        Menit.setBounds(243, 40, 62, 23);

        Detik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Detik.setName("Detik"); // NOI18N
        Detik.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DetikItemStateChanged(evt);
            }
        });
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

        txtPlatelet.setFocusTraversalPolicyProvider(true);
        txtPlatelet.setName("txtPlatelet"); // NOI18N
        txtPlatelet.setPreferredSize(new java.awt.Dimension(25, 26));
        txtPlatelet.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPlateletKeyReleased(evt);
            }
        });
        FormInput.add(txtPlatelet);
        txtPlatelet.setBounds(120, 310, 50, 23);

        jLabel20.setText("Platelet :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(30, 310, 80, 23);

        txtMAP.setFocusTraversalPolicyProvider(true);
        txtMAP.setName("txtMAP"); // NOI18N
        txtMAP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMAPKeyReleased(evt);
            }
        });
        FormInput.add(txtMAP);
        txtMAP.setBounds(120, 210, 50, 23);

        txtSOFASebelum.setBackground(new java.awt.Color(255, 255, 51));
        txtSOFASebelum.setFocusTraversalPolicyProvider(true);
        txtSOFASebelum.setName("txtSOFASebelum"); // NOI18N
        txtSOFASebelum.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtSOFASebelumKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSOFASebelumKeyReleased(evt);
            }
        });
        FormInput.add(txtSOFASebelum);
        txtSOFASebelum.setBounds(160, 110, 40, 23);

        jLabel28.setText("Skor SOFA Sebelumnya :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(20, 110, 130, 23);

        jLabel31.setText("MAP :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(70, 210, 40, 23);

        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel14.setText("6. Hepatik");
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(20, 390, 100, 23);

        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel15.setText("SOFA Score Calculator - 6 Parameter Organ Dysfunction");
        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(20, 80, 330, 23);

        jLabel45.setText("Skor :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(710, 210, 40, 23);

        SkorKardio.setBackground(new java.awt.Color(255, 255, 0));
        SkorKardio.setFocusTraversalPolicyProvider(true);
        SkorKardio.setName("SkorKardio"); // NOI18N
        SkorKardio.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorKardioKeyPressed(evt);
            }
        });
        FormInput.add(SkorKardio);
        SkorKardio.setBounds(760, 210, 40, 23);

        jLabel46.setText("Skor :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(710, 310, 40, 23);

        SkorHemato.setBackground(new java.awt.Color(255, 255, 0));
        SkorHemato.setFocusTraversalPolicyProvider(true);
        SkorHemato.setName("SkorHemato"); // NOI18N
        SkorHemato.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorHematoKeyPressed(evt);
            }
        });
        FormInput.add(SkorHemato);
        SkorHemato.setBounds(760, 310, 40, 23);

        txtPaO2.setFocusTraversalPolicyProvider(true);
        txtPaO2.setName("txtPaO2"); // NOI18N
        txtPaO2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPaO2KeyReleased(evt);
            }
        });
        FormInput.add(txtPaO2);
        txtPaO2.setBounds(120, 160, 50, 23);

        txtFiO2.setFocusTraversalPolicyProvider(true);
        txtFiO2.setName("txtFiO2"); // NOI18N
        txtFiO2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFiO2KeyReleased(evt);
            }
        });
        FormInput.add(txtFiO2);
        txtFiO2.setBounds(250, 160, 50, 23);

        jLabel53.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel53.setText("%");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(310, 160, 60, 23);

        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel51.setText("PaO2 :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(80, 160, 40, 23);

        jLabel65.setText("Bilirubin :");
        jLabel65.setName("jLabel65"); // NOI18N
        FormInput.add(jLabel65);
        jLabel65.setBounds(60, 410, 50, 23);

        txtBilirubin.setFocusTraversalPolicyProvider(true);
        txtBilirubin.setName("txtBilirubin"); // NOI18N
        txtBilirubin.setPreferredSize(new java.awt.Dimension(25, 26));
        txtBilirubin.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBilirubinKeyReleased(evt);
            }
        });
        FormInput.add(txtBilirubin);
        txtBilirubin.setBounds(120, 410, 50, 23);

        jLabel66.setText("Skor :");
        jLabel66.setName("jLabel66"); // NOI18N
        FormInput.add(jLabel66);
        jLabel66.setBounds(710, 410, 40, 23);

        SkorHepatik.setBackground(new java.awt.Color(255, 255, 0));
        SkorHepatik.setFocusTraversalPolicyProvider(true);
        SkorHepatik.setName("SkorHepatik"); // NOI18N
        SkorHepatik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorHepatikKeyPressed(evt);
            }
        });
        FormInput.add(SkorHepatik);
        SkorHepatik.setBounds(760, 410, 40, 23);

        jLabel70.setText("GCS :");
        jLabel70.setName("jLabel70"); // NOI18N
        FormInput.add(jLabel70);
        jLabel70.setBounds(30, 260, 80, 23);

        txtGCS.setFocusTraversalPolicyProvider(true);
        txtGCS.setName("txtGCS"); // NOI18N
        txtGCS.setPreferredSize(new java.awt.Dimension(25, 26));
        txtGCS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtGCSKeyReleased(evt);
            }
        });
        FormInput.add(txtGCS);
        txtGCS.setBounds(120, 260, 50, 23);

        SkorNeuro.setBackground(new java.awt.Color(255, 255, 51));
        SkorNeuro.setFocusTraversalPolicyProvider(true);
        SkorNeuro.setName("SkorNeuro"); // NOI18N
        SkorNeuro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorNeuroKeyPressed(evt);
            }
        });
        FormInput.add(SkorNeuro);
        SkorNeuro.setBounds(760, 260, 40, 23);

        jLabel71.setText("Skor :");
        jLabel71.setName("jLabel71"); // NOI18N
        FormInput.add(jLabel71);
        jLabel71.setBounds(710, 260, 40, 23);

        jLabel75.setText("Hasil :");
        jLabel75.setName("jLabel75"); // NOI18N
        FormInput.add(jLabel75);
        jLabel75.setBounds(30, 440, 80, 23);

        TotalSOFA.setBackground(new java.awt.Color(255, 255, 0));
        TotalSOFA.setFocusTraversalPolicyProvider(true);
        TotalSOFA.setName("TotalSOFA"); // NOI18N
        TotalSOFA.setPreferredSize(new java.awt.Dimension(25, 26));
        TotalSOFA.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalSOFAKeyPressed(evt);
            }
        });
        FormInput.add(TotalSOFA);
        TotalSOFA.setBounds(120, 470, 50, 23);

        EstimasiMortalitas.setBackground(new java.awt.Color(255, 255, 0));
        EstimasiMortalitas.setFocusTraversalPolicyProvider(true);
        EstimasiMortalitas.setName("EstimasiMortalitas"); // NOI18N
        EstimasiMortalitas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                EstimasiMortalitasKeyPressed(evt);
            }
        });
        FormInput.add(EstimasiMortalitas);
        EstimasiMortalitas.setBounds(430, 470, 50, 23);

        DeltaSOFA.setBackground(new java.awt.Color(255, 255, 0));
        DeltaSOFA.setFocusTraversalPolicyProvider(true);
        DeltaSOFA.setName("DeltaSOFA"); // NOI18N
        DeltaSOFA.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DeltaSOFAKeyPressed(evt);
            }
        });
        FormInput.add(DeltaSOFA);
        DeltaSOFA.setBounds(290, 470, 50, 23);

        jLabel76.setText("Delta SOFA");
        jLabel76.setName("jLabel76"); // NOI18N
        FormInput.add(jLabel76);
        jLabel76.setBounds(190, 470, 90, 23);

        jLabel78.setText("Mortalitas :");
        jLabel78.setName("jLabel78"); // NOI18N
        FormInput.add(jLabel78);
        jLabel78.setBounds(350, 470, 70, 23);

        jLabel79.setText("Kategori Risiko :");
        jLabel79.setName("jLabel79"); // NOI18N
        FormInput.add(jLabel79);
        jLabel79.setBounds(520, 470, 90, 23);

        KategoriRisiko.setBackground(new java.awt.Color(255, 255, 0));
        KategoriRisiko.setFocusTraversalPolicyProvider(true);
        KategoriRisiko.setName("KategoriRisiko"); // NOI18N
        KategoriRisiko.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KategoriRisikoKeyPressed(evt);
            }
        });
        FormInput.add(KategoriRisiko);
        KategoriRisiko.setBounds(620, 470, 330, 23);

        jLabel80.setText("Total SOFA :");
        jLabel80.setName("jLabel80"); // NOI18N
        FormInput.add(jLabel80);
        jLabel80.setBounds(30, 470, 80, 23);

        jLabel43.setText("Ventilator :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(360, 160, 100, 23);

        cmbVentilator.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        cmbVentilator.setName("cmbVentilator"); // NOI18N
        cmbVentilator.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbVentilatorItemStateChanged(evt);
            }
        });
        FormInput.add(cmbVentilator);
        cmbVentilator.setBounds(470, 160, 240, 23);

        jLabel74.setText("Skor :");
        jLabel74.setName("jLabel74"); // NOI18N
        FormInput.add(jLabel74);
        jLabel74.setBounds(710, 160, 40, 23);

        SkorRespirasi.setBackground(new java.awt.Color(255, 255, 0));
        SkorRespirasi.setFocusTraversalPolicyProvider(true);
        SkorRespirasi.setName("SkorRespirasi"); // NOI18N
        SkorRespirasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorRespirasiKeyPressed(evt);
            }
        });
        FormInput.add(SkorRespirasi);
        SkorRespirasi.setBounds(760, 160, 40, 23);

        jLabel44.setText("Vasopresor :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(360, 210, 100, 23);

        cmbVasopresor.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak ada", "Dobutamin (any dose)", "Dopamin ≤ 5 μg/kg/min", "Dopamin > 5 μg/kg/min", "Dopamin > 15 μg/kg/min", "Epinefrin ≤ 0.1 μg/kg/min", "Epinefrin > 0.1 μg/kg/min", "Norepinefrin ≤ 0.1 μg/kg/min", "Norepinefrin > 0.1 μg/kg/min" }));
        cmbVasopresor.setName("cmbVasopresor"); // NOI18N
        cmbVasopresor.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbVasopresorItemStateChanged(evt);
            }
        });
        FormInput.add(cmbVasopresor);
        cmbVasopresor.setBounds(470, 210, 240, 23);

        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel24.setText("1. Respirasi");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(20, 140, 70, 23);

        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel29.setText("2. Kardiovaskular");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(20, 190, 100, 23);

        jLabel30.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel30.setText("3. Neurologi");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(20, 240, 100, 23);

        jLabel32.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel32.setText("4. Hematologi");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(20, 290, 100, 23);

        jLabel69.setText("Kreatinin :");
        jLabel69.setName("jLabel69"); // NOI18N
        FormInput.add(jLabel69);
        jLabel69.setBounds(30, 360, 80, 23);

        txtKreatinin.setFocusTraversalPolicyProvider(true);
        txtKreatinin.setName("txtKreatinin"); // NOI18N
        txtKreatinin.setPreferredSize(new java.awt.Dimension(25, 26));
        txtKreatinin.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtKreatininKeyReleased(evt);
            }
        });
        FormInput.add(txtKreatinin);
        txtKreatinin.setBounds(120, 360, 50, 23);

        jLabel81.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel81.setText("mL/24h");
        jLabel81.setName("jLabel81"); // NOI18N
        FormInput.add(jLabel81);
        jLabel81.setBounds(310, 360, 50, 23);

        txtUrinOutput.setFocusTraversalPolicyProvider(true);
        txtUrinOutput.setName("txtUrinOutput"); // NOI18N
        txtUrinOutput.setPreferredSize(new java.awt.Dimension(25, 26));
        txtUrinOutput.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtUrinOutputKeyReleased(evt);
            }
        });
        FormInput.add(txtUrinOutput);
        txtUrinOutput.setBounds(250, 360, 50, 23);

        jLabel82.setText("Urin :");
        jLabel82.setName("jLabel82"); // NOI18N
        FormInput.add(jLabel82);
        jLabel82.setBounds(170, 360, 70, 23);

        jLabel83.setText("FiO2 (%) :");
        jLabel83.setName("jLabel83"); // NOI18N
        FormInput.add(jLabel83);
        jLabel83.setBounds(170, 160, 70, 23);

        jLabel84.setText("Skor :");
        jLabel84.setName("jLabel84"); // NOI18N
        FormInput.add(jLabel84);
        jLabel84.setBounds(710, 360, 40, 23);

        SkorRenal.setBackground(new java.awt.Color(255, 255, 0));
        SkorRenal.setFocusTraversalPolicyProvider(true);
        SkorRenal.setName("SkorRenal"); // NOI18N
        SkorRenal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorRenalKeyPressed(evt);
            }
        });
        FormInput.add(SkorRenal);
        SkorRenal.setBounds(760, 360, 40, 23);

        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel33.setText("5. Renal");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(20, 340, 100, 23);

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
                // Jika Admin, langsung simpan
                calculateSOFA();
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                    calculateSOFA();
                    simpan();
                }
            } 
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,txtBilirubin,BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
    emptTeks();
    // ambil SOFA terakhir
    int sofaSebelum = getLastTotalSOFA(TNoRw.getText()); // ✅ Tambahkan .getText()
    txtSOFASebelum.setText(String.valueOf(sofaSebelum));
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
                if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString())){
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
                    calculateSOFA();
                    ganti();
                }else{
                    if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString())){
                        if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                                calculateSOFA();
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
                // Generate HTML report untuk SOFA
                String htmlContent = generateSofaScoreReport();

                // Create temporary HTML file
                File tempFile = File.createTempFile("sofa_score_report", ".html");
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

    private String generateSofaScoreReport() {
    StringBuilder html = new StringBuilder();
    html.append("<!DOCTYPE html>\n")
        .append("<html>\n")
        .append("<head>\n")
        .append("    <meta charset='UTF-8'>\n")
        .append("    <title>Data Catatan Observasi SOFA Score</title>\n")
        .append("    <style>\n")
        .append(getReportCSS())
        .append("    </style>\n")
        .append("</head>\n")
        .append("<body>\n")
        .append("    <div class='report-container'>\n")
        .append(generateHeaderSofa())
        .append(generateDataTableSofa())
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

private String generateHeaderSofa() {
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
          .append("    <div class='report-title'>Data Catatan Observasi SOFA Score</div>\n")
          .append("    <div class='date-range'>Periode: ").append(DTPCari1.getSelectedItem()).append(" s.d ").append(DTPCari2.getSelectedItem()).append("</div>\n")
          .append("</div>\n");
    return header.toString();
}

private String generateDataTableSofa() {
    StringBuilder table = new StringBuilder();
    String sql = buildQuerySofa();

    table.append("<table class='data-table'>\n")
         .append("  <thead>\n")
         .append("    <tr>\n")
         .append("      <th>No</th><th>No. Rawat</th><th>No. RM</th><th>Nama Pasien</th>\n")
         .append("      <th>Tanggal</th><th>Jam</th>\n")
         .append("      <th>PaO2</th><th>FiO2</th><th>Vent</th><th>MAP</th><th>Vasopresor</th>\n")
         .append("      <th>GCS</th><th>Plt</th><th>Kreatinin</th><th>Urin</th><th>Bilirubin</th>\n")
         .append("      <th>Resp</th><th>Kardio</th><th>Neuro</th><th>Hemato</th><th>Renal</th><th>Hepatik</th>\n")
         .append("      <th>Total</th><th>Delta</th><th>Mortalitas</th><th>Risiko</th><th>Petugas</th>\n")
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
                 .append("      <td>").append(rs.getString("tanggal")).append("</td>\n")
                 .append("      <td>").append(rs.getString("jam")).append("</td>\n")
                 .append("      <td>").append(rs.getString("pao2")).append("</td>\n")
                 .append("      <td>").append(rs.getString("fio2")).append("</td>\n")
                 .append("      <td>").append(rs.getString("ventilator")).append("</td>\n")
                 .append("      <td>").append(rs.getString("map")).append("</td>\n")
                 .append("      <td>").append(rs.getString("vasopresor")).append("</td>\n")
                 .append("      <td>").append(rs.getString("gcs")).append("</td>\n")
                 .append("      <td>").append(rs.getString("platelet")).append("</td>\n")
                 .append("      <td>").append(rs.getString("kreatinin")).append("</td>\n")
                 .append("      <td>").append(rs.getString("urin_output")).append("</td>\n")
                 .append("      <td>").append(rs.getString("bilirubin")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_respirasi")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_kardio")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_neuro")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_hemato")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_renal")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_hepatik")).append("</td>\n")
                 .append("      <td><strong>").append(rs.getString("total_sofa")).append("</strong></td>\n")
                 .append("      <td>").append(rs.getString("delta_sofa")).append("</td>\n")
                 .append("      <td>").append(rs.getString("estimasi_mortalitas")).append("</td>\n")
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

private String buildQuerySofa() {
    String baseQuery = "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
        "catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam, " +
        "catatan_observasi_sofa_score.pao2, catatan_observasi_sofa_score.fio2, catatan_observasi_sofa_score.ventilator, " +
        "catatan_observasi_sofa_score.map, catatan_observasi_sofa_score.vasopresor, catatan_observasi_sofa_score.gcs, " +
        "catatan_observasi_sofa_score.platelet, catatan_observasi_sofa_score.kreatinin, catatan_observasi_sofa_score.urin_output, catatan_observasi_sofa_score.bilirubin, " +
        "catatan_observasi_sofa_score.skor_respirasi, catatan_observasi_sofa_score.skor_kardio, catatan_observasi_sofa_score.skor_neuro, " +
        "catatan_observasi_sofa_score.skor_hemato, catatan_observasi_sofa_score.skor_renal, catatan_observasi_sofa_score.skor_hepatik, " +
        "catatan_observasi_sofa_score.total_sofa, catatan_observasi_sofa_score.delta_sofa, catatan_observasi_sofa_score.estimasi_mortalitas, " +
        "catatan_observasi_sofa_score.kategori_risiko, catatan_observasi_sofa_score.nip, petugas.nama " +
        "from catatan_observasi_sofa_score " +
        "inner join reg_periksa on catatan_observasi_sofa_score.no_rawat=reg_periksa.no_rawat " +
        "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
        "inner join petugas on catatan_observasi_sofa_score.nip=petugas.nip " +
        "where catatan_observasi_sofa_score.tanggal between '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + "' and '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "'";

    if (!TCari.getText().trim().equals("")) {
        baseQuery += " and (reg_periksa.no_rawat like '%" + TCari.getText().trim() + "%' or " +
            "pasien.no_rkm_medis like '%" + TCari.getText().trim() + "%' or " +
            "pasien.nm_pasien like '%" + TCari.getText().trim() + "%' or " +
            "catatan_observasi_sofa_score.nip like '%" + TCari.getText().trim() + "%' or " +
            "petugas.nama like '%" + TCari.getText().trim() + "%')";
    }

    baseQuery += " order by catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam";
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

    private void NIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NIPKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            NamaPetugas.setText(Sequel.CariPetugas(NIP.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Detik.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            txtPaO2.requestFocus();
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
        Valid.pindah(evt,Detik,txtPaO2);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnPengkajianSofaScoreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnPengkajianSofaScoreActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());  
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
                Valid.MyReportqry("rptFormulirCatatanObservasiSofaScore.jasper","report","::[ Formulir Catatan Observasi SOFA Score ]::",
                    "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                    "reg_periksa.umurdaftar, reg_periksa.sttsumur, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
                    "pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, " +
                    "catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam, " +
                    "catatan_observasi_sofa_score.pao2, catatan_observasi_sofa_score.fio2, catatan_observasi_sofa_score.ventilator, " +
                    "catatan_observasi_sofa_score.map, catatan_observasi_sofa_score.vasopresor, catatan_observasi_sofa_score.gcs, " +
                    "catatan_observasi_sofa_score.platelet, catatan_observasi_sofa_score.kreatinin, catatan_observasi_sofa_score.urin_output, catatan_observasi_sofa_score.bilirubin, " +
                    "catatan_observasi_sofa_score.skor_respirasi, catatan_observasi_sofa_score.skor_kardio, catatan_observasi_sofa_score.skor_neuro, " +
                    "catatan_observasi_sofa_score.skor_hemato, catatan_observasi_sofa_score.skor_renal, catatan_observasi_sofa_score.skor_hepatik, " +
                    "catatan_observasi_sofa_score.total_sofa, catatan_observasi_sofa_score.delta_sofa, catatan_observasi_sofa_score.estimasi_mortalitas, " +
                    "catatan_observasi_sofa_score.kategori_risiko, catatan_observasi_sofa_score.nip, petugas.nama " +
                    "from catatan_observasi_sofa_score " +
                    "inner join reg_periksa on catatan_observasi_sofa_score.no_rawat=reg_periksa.no_rawat " +
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                    "inner join petugas on catatan_observasi_sofa_score.nip=petugas.nip " +
                    "where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"' " +
                    "order by catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam",param);
        }
    }//GEN-LAST:event_MnPengkajianSofaScoreActionPerformed

    private void txtSOFASebelumKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSOFASebelumKeyPressed
        
    }//GEN-LAST:event_txtSOFASebelumKeyPressed

    private void SkorKardioKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorKardioKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorKardioKeyPressed

    private void SkorHematoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorHematoKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorHematoKeyPressed

    private void SkorHepatikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorHepatikKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorHepatikKeyPressed

    private void SkorNeuroKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorNeuroKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorNeuroKeyPressed

    private void TotalSOFAKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalSOFAKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalSOFAKeyPressed

    private void EstimasiMortalitasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_EstimasiMortalitasKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_EstimasiMortalitasKeyPressed

    private void DeltaSOFAKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DeltaSOFAKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DeltaSOFAKeyPressed

    private void KategoriRisikoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KategoriRisikoKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KategoriRisikoKeyPressed

    private void txtFiO2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiO2KeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtFiO2KeyReleased

    private void txtPaO2KeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPaO2KeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtPaO2KeyReleased

    private void txtBilirubinKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBilirubinKeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtBilirubinKeyReleased

    private void txtGCSKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtGCSKeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtGCSKeyReleased

    private void txtMAPKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMAPKeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtMAPKeyReleased

    private void txtPlateletKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPlateletKeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtPlateletKeyReleased

    private void cmbVentilatorItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbVentilatorItemStateChanged
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_cmbVentilatorItemStateChanged

    private void SkorRespirasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorRespirasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorRespirasiKeyPressed

    private void cmbVasopresorItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbVasopresorItemStateChanged
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_cmbVasopresorItemStateChanged

    private void txtKreatininKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtKreatininKeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtKreatininKeyReleased

    private void txtUrinOutputKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUrinOutputKeyReleased
        calculateSOFA();// TODO add your handling code here:
    }//GEN-LAST:event_txtUrinOutputKeyReleased

    private void SkorRenalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorRenalKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorRenalKeyPressed

    private void txtSOFASebelumKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtSOFASebelumKeyReleased
        
    }//GEN-LAST:event_txtSOFASebelumKeyReleased

    private void TanggalItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_TanggalItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousSOFA();
        }
    }//GEN-LAST:event_TanggalItemStateChanged

    private void JamItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_JamItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousSOFA();
        }
    }//GEN-LAST:event_JamItemStateChanged

    private void MenitItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_MenitItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousSOFA();
        }
    }//GEN-LAST:event_MenitItemStateChanged

    private void DetikItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DetikItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousSOFA();
        }
    }//GEN-LAST:event_DetikItemStateChanged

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
            RMDataCatatanObservasiSofaScore dialog = new RMDataCatatanObservasiSofaScore(new javax.swing.JFrame(), true);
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
    private widget.TextBox DeltaSOFA;
    private widget.ComboBox Detik;
    private widget.TextBox EstimasiMortalitas;
    private widget.PanelBiasa FormInput;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.TextBox KategoriRisiko;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnPengkajianSofaScore;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.TextBox SkorHemato;
    private widget.TextBox SkorHepatik;
    private widget.TextBox SkorKardio;
    private widget.TextBox SkorNeuro;
    private widget.TextBox SkorRenal;
    private widget.TextBox SkorRespirasi;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextBox TotalSOFA;
    private widget.TextBox Umur;
    private widget.Button btnPetugas;
    private widget.ComboBox cmbVasopresor;
    private widget.ComboBox cmbVentilator;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel24;
    private widget.Label jLabel28;
    private widget.Label jLabel29;
    private widget.Label jLabel30;
    private widget.Label jLabel31;
    private widget.Label jLabel32;
    private widget.Label jLabel33;
    private widget.Label jLabel4;
    private widget.Label jLabel43;
    private widget.Label jLabel44;
    private widget.Label jLabel45;
    private widget.Label jLabel46;
    private widget.Label jLabel51;
    private widget.Label jLabel53;
    private widget.Label jLabel6;
    private widget.Label jLabel65;
    private widget.Label jLabel66;
    private widget.Label jLabel69;
    private widget.Label jLabel7;
    private widget.Label jLabel70;
    private widget.Label jLabel71;
    private widget.Label jLabel74;
    private widget.Label jLabel75;
    private widget.Label jLabel76;
    private widget.Label jLabel78;
    private widget.Label jLabel79;
    private widget.Label jLabel8;
    private widget.Label jLabel80;
    private widget.Label jLabel81;
    private widget.Label jLabel82;
    private widget.Label jLabel83;
    private widget.Label jLabel84;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    private widget.TextBox txtBilirubin;
    private widget.TextBox txtFiO2;
    private widget.TextBox txtGCS;
    private widget.TextBox txtKreatinin;
    private widget.TextBox txtMAP;
    private widget.TextBox txtPaO2;
    private widget.TextBox txtPlatelet;
    private widget.TextBox txtSOFASebelum;
    private widget.TextBox txtUrinOutput;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
    Valid.tabelKosong(tabMode);
    try {
        if (TCari.getText().trim().equals("")) {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur, " +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam, " +
                "catatan_observasi_sofa_score.pao2, catatan_observasi_sofa_score.fio2, catatan_observasi_sofa_score.ventilator, " +
                "catatan_observasi_sofa_score.map, catatan_observasi_sofa_score.vasopresor, catatan_observasi_sofa_score.gcs, " +
                "catatan_observasi_sofa_score.platelet, catatan_observasi_sofa_score.kreatinin, catatan_observasi_sofa_score.urin_output, " +
                "catatan_observasi_sofa_score.bilirubin, " +
                "catatan_observasi_sofa_score.skor_respirasi, catatan_observasi_sofa_score.skor_kardio, catatan_observasi_sofa_score.skor_neuro, " +
                "catatan_observasi_sofa_score.skor_hemato, catatan_observasi_sofa_score.skor_renal, catatan_observasi_sofa_score.skor_hepatik, " +
                "catatan_observasi_sofa_score.total_sofa, catatan_observasi_sofa_score.delta_sofa, " +
                "catatan_observasi_sofa_score.estimasi_mortalitas, catatan_observasi_sofa_score.kategori_risiko, " +
                "catatan_observasi_sofa_score.nip, petugas.nama " +
                "FROM catatan_observasi_sofa_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_sofa_score.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN petugas ON catatan_observasi_sofa_score.nip = petugas.nip " +
                "WHERE catatan_observasi_sofa_score.tanggal BETWEEN ? AND ? " +
                "ORDER BY catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam"
            );
        } else {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur, " +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam, " +
                "catatan_observasi_sofa_score.pao2, catatan_observasi_sofa_score.fio2, catatan_observasi_sofa_score.ventilator, " +
                "catatan_observasi_sofa_score.map, catatan_observasi_sofa_score.vasopresor, catatan_observasi_sofa_score.gcs, " +
                "catatan_observasi_sofa_score.platelet, catatan_observasi_sofa_score.kreatinin, catatan_observasi_sofa_score.urin_output, " +
                "catatan_observasi_sofa_score.bilirubin, " +
                "catatan_observasi_sofa_score.skor_respirasi, catatan_observasi_sofa_score.skor_kardio, catatan_observasi_sofa_score.skor_neuro, " +
                "catatan_observasi_sofa_score.skor_hemato, catatan_observasi_sofa_score.skor_renal, catatan_observasi_sofa_score.skor_hepatik, " +
                "catatan_observasi_sofa_score.total_sofa, catatan_observasi_sofa_score.delta_sofa, " +
                "catatan_observasi_sofa_score.estimasi_mortalitas, catatan_observasi_sofa_score.kategori_risiko, " +
                "catatan_observasi_sofa_score.nip, petugas.nama " +
                "FROM catatan_observasi_sofa_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_sofa_score.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN petugas ON catatan_observasi_sofa_score.nip = petugas.nip " +
                "WHERE catatan_observasi_sofa_score.tanggal BETWEEN ? AND ? " +
                "AND (reg_periksa.no_rawat LIKE ? OR pasien.no_rkm_medis LIKE ? OR pasien.nm_pasien LIKE ? " +
                "OR catatan_observasi_sofa_score.nip LIKE ? OR petugas.nama LIKE ?) " +
                "ORDER BY catatan_observasi_sofa_score.tanggal, catatan_observasi_sofa_score.jam"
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
                    rs.getString("pao2"), rs.getString("fio2"), rs.getString("ventilator"), rs.getString("map"), rs.getString("vasopresor"),
                    rs.getString("gcs"), rs.getString("platelet"), rs.getString("kreatinin"), rs.getString("urin_output"), rs.getString("bilirubin"),
                    rs.getString("skor_respirasi"), rs.getString("skor_kardio"), rs.getString("skor_neuro"),
                    rs.getString("skor_hemato"), rs.getString("skor_renal"), rs.getString("skor_hepatik"),
                    rs.getString("total_sofa"), rs.getString("delta_sofa"), 
                    rs.getString("estimasi_mortalitas"),rs.getString("kategori_risiko"), 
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
        txtSOFASebelum.setText("0");
        txtPaO2.setText("");
        txtFiO2.setText("");
        cmbVentilator.setSelectedIndex(0);
        txtMAP.setText("");
        cmbVasopresor.setSelectedIndex(0);
        txtGCS.setText("");
        txtPlatelet.setText("");
        txtKreatinin.setText("");
        txtUrinOutput.setText("");
        txtBilirubin.setText("");

        SkorRespirasi.setText("0");
        SkorKardio.setText("0");
        SkorNeuro.setText("0");
        SkorHemato.setText("0");
        SkorRenal.setText("0");
        SkorHepatik.setText("0");
        TotalSOFA.setText("0");
        DeltaSOFA.setText("0");
        EstimasiMortalitas.setText("");
        KategoriRisiko.setText("");        
        Tanggal.setDate(new Date());
        
        TNoRw.requestFocus();
        
       
    } 
    
    /**
     * Method untuk menghitung SOFA Score berdasarkan parameter organ
     * dysfunction
     */
    private void calculateSOFA() {
        try {
            // 1. RESPIRASI SCORE
            int skorRespirasi = calculateRespirationScore();
            SkorRespirasi.setText(String.valueOf(skorRespirasi));

            // 2. KARDIOVASKULAR SCORE
            int skorKardio = calculateCardiovascularScore();
            SkorKardio.setText(String.valueOf(skorKardio));

            // 3. NEUROLOGI SCORE
            int skorNeuro = calculateNeurologyScore();
            SkorNeuro.setText(String.valueOf(skorNeuro));

            // 4. HEMATOLOGI SCORE
            int skorHemato = calculateHematologyScore();
            SkorHemato.setText(String.valueOf(skorHemato));

            // 5. RENAL SCORE
            int skorRenal = calculateRenalScore();
            SkorRenal.setText(String.valueOf(skorRenal));

            // 6. HEPATIK SCORE
            int skorHepatik = calculateHepaticScore();
            SkorHepatik.setText(String.valueOf(skorHepatik));

            // TOTAL SOFA SCORE
            int totalSOFA = skorRespirasi + skorKardio + skorNeuro + skorHemato + skorRenal + skorHepatik;
            TotalSOFA.setText(String.valueOf(totalSOFA));

            // DELTA SOFA SCORE
            int sofaSebelum = 0;
            if (!txtSOFASebelum.getText().isEmpty()) {
                sofaSebelum = Integer.parseInt(txtSOFASebelum.getText());
            }
            int deltaSOFA = totalSOFA - sofaSebelum;
            DeltaSOFA.setText(String.valueOf(deltaSOFA));

            // KATEGORI RISIKO dan ESTIMASI MORTALITAS
            String[] risikoMortalitas = getRiskCategoryAndMortality(totalSOFA, deltaSOFA);
            KategoriRisiko.setText(risikoMortalitas[0]);
            EstimasiMortalitas.setText(risikoMortalitas[1]);

        } catch (NumberFormatException e) {
            // Handle jika ada input yang tidak valid
        }
    }

    /**
     * Menghitung skor respirasi berdasarkan PaO2/FiO2 ratio dan penggunaan
     * ventilator
     */
    private int calculateRespirationScore() {
        try {
            if (txtPaO2.getText().isEmpty() || txtFiO2.getText().isEmpty()) {
                return 0;
            }

            double paO2 = Double.parseDouble(txtPaO2.getText());
            double fiO2 = Double.parseDouble(txtFiO2.getText()) / 100.0; // Convert percentage to decimal
            double ratio = paO2 / fiO2;

            boolean onVentilator = cmbVentilator.getSelectedItem().toString().equals("Ya");

            if (ratio >= 400) {
                return 0;
            } else if (ratio >= 300) {
                return 1;
            } else if (ratio >= 200) {
                return 2;
            } else if (ratio >= 100) {
                return onVentilator ? 3 : 2;
            } else {
                return 4;
            }
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Menghitung skor kardiovaskular berdasarkan MAP dan penggunaan vasopresor
     */
    private int calculateCardiovascularScore() {
        try {
            String vasopresor = cmbVasopresor.getSelectedItem().toString();

            if (vasopresor.equals("Tidak ada")) {
                if (txtMAP.getText().isEmpty()) {
                    return 0;
                }
                double map = Double.parseDouble(txtMAP.getText());
                if (map >= 70) {
                    return 0;
                } else {
                    return 1;
                }
            } else if (vasopresor.equals("Dobutamin (any dose)")) {
                return 2;
            } else if (vasopresor.equals("Dopamin ≤ 5 μg/kg/min")
                    || vasopresor.equals("Epinefrin ≤ 0.1 μg/kg/min")
                    || vasopresor.equals("Norepinefrin ≤ 0.1 μg/kg/min")) {
                return 3;
            } else if (vasopresor.equals("Dopamin > 5 μg/kg/min")
                    || vasopresor.equals("Epinefrin > 0.1 μg/kg/min")
                    || vasopresor.equals("Norepinefrin > 0.1 μg/kg/min")) {
                return 4;
            } else if (vasopresor.equals("Dopamin > 15 μg/kg/min")) {
                return 4;
            }
            return 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Menghitung skor neurologi berdasarkan Glasgow Coma Scale (GCS)
     */
    private int calculateNeurologyScore() {
        try {
            if (txtGCS.getText().isEmpty()) {
                return 0;
            }

            int gcs = Integer.parseInt(txtGCS.getText());

            if (gcs == 15) {
                return 0;
            } else if (gcs >= 13) {
                return 1;
            } else if (gcs >= 10) {
                return 2;
            } else if (gcs >= 6) {
                return 3;
            } else {
                return 4;
            }
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Menghitung skor hematologi berdasarkan platelet count
     */
    private int calculateHematologyScore() {
        try {
            if (txtPlatelet.getText().isEmpty()) {
                return 0;
            }

            double platelet = Double.parseDouble(txtPlatelet.getText());

            if (platelet >= 150) {
                return 0;
            } else if (platelet >= 100) {
                return 1;
            } else if (platelet >= 50) {
                return 2;
            } else if (platelet >= 20) {
                return 3;
            } else {
                return 4;
            }
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Menghitung skor renal berdasarkan kreatinin dan urin output
     */
    private int calculateRenalScore() {
        try {
            double kreatinin = 0;
            double urinOutput = 0;

            if (!txtKreatinin.getText().isEmpty()) {
                kreatinin = Double.parseDouble(txtKreatinin.getText());
            }
            if (!txtUrinOutput.getText().isEmpty()) {
                urinOutput = Double.parseDouble(txtUrinOutput.getText());
            }

            // Kreatinin dalam mg/dL
            if (kreatinin < 1.2 && urinOutput >= 500) {
                return 0;
            } else if (kreatinin >= 1.2 && kreatinin < 2.0) {
                return 1;
            } else if (kreatinin >= 2.0 && kreatinin < 3.5) {
                return 2;
            } else if (kreatinin >= 3.5 && kreatinin < 5.0 || urinOutput < 500) {
                return 3;
            } else if (kreatinin >= 5.0 || urinOutput < 200) {
                return 4;
            }
            return 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Menghitung skor hepatik berdasarkan bilirubin level
     */
    private int calculateHepaticScore() {
        try {
            if (txtBilirubin.getText().isEmpty()) {
                return 0;
            }

            double bilirubin = Double.parseDouble(txtBilirubin.getText());

            // Bilirubin dalam mg/dL
            if (bilirubin < 1.2) {
                return 0;
            } else if (bilirubin >= 1.2 && bilirubin < 2.0) {
                return 1;
            } else if (bilirubin >= 2.0 && bilirubin < 6.0) {
                return 2;
            } else if (bilirubin >= 6.0 && bilirubin < 12.0) {
                return 3;
            } else {
                return 4;
            }
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Menentukan kategori risiko dan estimasi mortalitas berdasarkan total dan
     * delta SOFA
     */
    private String[] getRiskCategoryAndMortality(int totalSOFA, int deltaSOFA) {
        String kategori;
        String mortalitas;

        // Berdasarkan total SOFA score
        if (totalSOFA <= 6) {
            kategori = "Risiko Rendah";
            mortalitas = "< 10%";
        } else if (totalSOFA <= 9) {
            kategori = "Risiko Sedang";
            mortalitas = "15-20%";
        } else if (totalSOFA <= 12) {
            kategori = "Risiko Tinggi";
            mortalitas = "40-50%";
        } else if (totalSOFA <= 14) {
            kategori = "Risiko Sangat Tinggi";
            mortalitas = "50-60%";
        } else {
            kategori = "Risiko Kritis";
            mortalitas = "> 80%";
        }

        // Modifikasi berdasarkan delta SOFA
        if (deltaSOFA >= 2) {
            if (kategori.equals("Risiko Rendah")) {
                kategori = "Risiko Sedang";
                mortalitas = "15-25%";
            } else if (kategori.equals("Risiko Sedang")) {
                kategori = "Risiko Tinggi";
                mortalitas = "30-40%";
            }
        }

        return new String[]{kategori, mortalitas};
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

            txtPaO2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            txtFiO2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            cmbVentilator.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            txtMAP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            cmbVasopresor.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            txtGCS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString()); // ✅ diperbaiki
            txtPlatelet.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            txtKreatinin.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            txtUrinOutput.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            txtBilirubin.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());

            SkorRespirasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            SkorKardio.setText(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            SkorNeuro.setText(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());
            SkorHemato.setText(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());
            SkorRenal.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            SkorHepatik.setText(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());

            TotalSOFA.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            DeltaSOFA.setText(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            KategoriRisiko.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
            EstimasiMortalitas.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());

            NIP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            NamaPetugas.setText(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
            
            // Ambil tanggal dan jam dari data yang sedang diedit
            String currentTanggal = tbObat.getValueAt(tbObat.getSelectedRow(),6).toString();
            String currentJam = tbObat.getValueAt(tbObat.getSelectedRow(),7).toString();

            // Ambil SOFA sebelum data yang sedang diedit (berdasarkan tanggal dan jam)
            int sofaSebelum = getPreviousTotalSOFA(TNoRw.getText(), currentTanggal, currentJam);
            txtSOFASebelum.setText(String.valueOf(sofaSebelum));

            calculateSOFA();
        }
    }

    // Fungsi reusable untuk ambil total_sofa terakhir
    private int getLastTotalSOFA(String noRawat) {
        return Sequel.cariInteger(
            "SELECT total_sofa FROM catatan_observasi_sofa_score " +
            "WHERE no_rawat=? " +
            "ORDER BY tanggal DESC, jam DESC LIMIT 1",
            noRawat
        );
    }
    
    /**
    * Method untuk mengambil Total SOFA sebelum tanggal dan jam tertentu (khusus untuk edit)
    * @param noRawat nomor rawat pasien
    * @param currentTanggal tanggal dari data yang sedang diedit
    * @param currentJam jam dari data yang sedang diedit
    * @return nilai SOFA sebelumnya, atau 0 jika tidak ada
    */
   private int getPreviousTotalSOFA(String noRawat, String currentTanggal, String currentJam) {
       int previousSOFA = 0;
       try {
           String sql = "SELECT total_sofa FROM catatan_observasi_sofa_score " +
                       "WHERE no_rawat = ? AND " +
                       "(tanggal < ? OR (tanggal = ? AND jam < ?)) " +
                       "ORDER BY tanggal DESC, jam DESC LIMIT 1";

           PreparedStatement ps = koneksi.prepareStatement(sql);
           ps.setString(1, noRawat);
           ps.setString(2, currentTanggal);
           ps.setString(3, currentTanggal);
           ps.setString(4, currentJam);

           ResultSet rs = ps.executeQuery();
           if(rs.next()) {
               previousSOFA = rs.getInt("total_sofa");
           }

           rs.close();
           ps.close();
       } catch (Exception e) {
           System.out.println("Error getPreviousTotalSOFA: " + e);
       }
       return previousSOFA;
   }
   
   // === Helper Method ===
    private void updatePreviousSOFA() {
        try {
            // Ambil tanggal dari widget Tanggal
            java.util.Date selectedDate = Tanggal.getDate();
            if (selectedDate == null) {
                txtSOFASebelum.setText("0");
                return; 
            }

            // Format ke yyyy-MM-dd
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            String currentTanggal = sdf.format(selectedDate);

            // Ambil jam, menit, detik dari combobox
            String jam   = Jam.getSelectedItem().toString();
            String menit = Menit.getSelectedItem().toString();
            String detik = Detik.getSelectedItem().toString();
            String currentJam = jam + ":" + menit + ":" + detik;

            // Ambil no_rawat dari field
            String noRawat = TNoRw.getText().trim();

            // Panggil fungsi untuk dapatkan SOFA sebelumnya
            int previousSOFA = getPreviousTotalSOFA(noRawat, currentTanggal, currentJam);

            // Tampilkan hasil ke txtSOFASebelum
            txtSOFASebelum.setText(String.valueOf(previousSOFA));

        } catch (Exception e) {
            System.out.println("Error di updatePreviousSOFA: " + e);
            txtSOFASebelum.setText("0");
        }
    }
    
    private void recalculateDeltaSOFA(String noRawat) {
    try {
        System.out.println("DEBUG: Mulai recalculate Delta SOFA untuk " + noRawat);
        
        // Step 1: Ambil SEMUA data untuk no_rawat ini, urutkan berdasarkan waktu
        String selectSql = "SELECT no_rawat, tanggal, jam, total_sofa " +
                          "FROM catatan_observasi_sofa_score " +
                          "WHERE no_rawat = ? " +
                          "ORDER BY tanggal ASC, jam ASC";
        
        PreparedStatement selectPs = koneksi.prepareStatement(selectSql);
        selectPs.setString(1, noRawat);
        ResultSet rs = selectPs.executeQuery();
        
        // Step 2: Hitung ulang semua delta dari awal
        int previousSOFA = 0; // Nilai SOFA sebelumnya, mulai dari 0
        String updateSql = "UPDATE catatan_observasi_sofa_score " +
                          "SET delta_sofa = ?, kategori_risiko = ?, estimasi_mortalitas = ? " +
                          "WHERE no_rawat = ? AND tanggal = ? AND jam = ?";
        
        PreparedStatement updatePs = koneksi.prepareStatement(updateSql);
        int recordCount = 0;
        boolean isFirstRecord = true;
        
        while (rs.next()) {
            String currentNoRawat = rs.getString("no_rawat");
            String currentTanggal = rs.getString("tanggal");
            String currentJam = rs.getString("jam");
            int totalSOFA = rs.getInt("total_sofa");
            
            // Hitung delta SOFA
            int deltaSOFA;
            if (isFirstRecord) {
                // Record pertama: delta = total_sofa (karena tidak ada data sebelumnya)
                deltaSOFA = totalSOFA;
                isFirstRecord = false;
            } else {
                // Record selanjutnya: delta = total_sofa sekarang - total_sofa sebelumnya
                deltaSOFA = totalSOFA - previousSOFA;
            }
            
            // Hitung kategori risiko dan estimasi mortalitas
            String[] risikoMortalitas = getRiskCategoryAndMortality(totalSOFA, deltaSOFA);
            String kategori = risikoMortalitas[0];
            String mortalitas = risikoMortalitas[1];
            
            // Update database
            updatePs.setInt(1, deltaSOFA);
            updatePs.setString(2, kategori);
            updatePs.setString(3, mortalitas);
            updatePs.setString(4, currentNoRawat);
            updatePs.setString(5, currentTanggal);
            updatePs.setString(6, currentJam);
            updatePs.executeUpdate();
            
            recordCount++;
            System.out.println("DEBUG Record " + recordCount + ": " + currentTanggal + " " + currentJam + 
                             " | Total SOFA: " + totalSOFA + " | Previous SOFA: " + previousSOFA + 
                             " | Delta: " + deltaSOFA + " | Kategori: " + kategori);
            
            // Update previousSOFA untuk perhitungan berikutnya
            previousSOFA = totalSOFA;
        }
        
        rs.close();
        selectPs.close();
        updatePs.close();
        
        System.out.println("DEBUG: Selesai update " + recordCount + " record Delta SOFA");
        
    } catch (Exception e) {
        System.out.println("ERROR dalam recalculateDeltaSOFA: " + e.getMessage());
        e.printStackTrace();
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
        // ambil SOFA terakhir
        int sofaSebelum = getLastTotalSOFA(norwt);
        txtSOFASebelum.setText(String.valueOf(sofaSebelum));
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
       if (Sequel.mengedittf("catatan_observasi_sofa_score", "no_rawat=? and tanggal=? and jam=?",
                    "no_rawat=?,tanggal=?,jam=?,pao2=?,fio2=?,ventilator=?,map=?,"
                    + "vasopresor=?,gcs=?,platelet=?,kreatinin=?,urin_output=?,bilirubin=?,"
                    + "skor_respirasi=?,skor_kardio=?,skor_neuro=?,skor_hemato=?,skor_renal=?,skor_hepatik=?,"
                    + "total_sofa=?,delta_sofa=?,estimasi_mortalitas=?,kategori_risiko=?,nip=?", 27, new String[]{                    
                        TNoRw.getText(),
                        Valid.SetTgl(Tanggal.getSelectedItem()+""),
                        Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                        txtPaO2.getText().trim().isEmpty() ? "0" : txtPaO2.getText(),
                        txtFiO2.getText().trim().isEmpty() ? "0" : txtFiO2.getText(),
                        cmbVentilator.getSelectedItem().toString(),
                        txtMAP.getText().trim().isEmpty() ? "0" : txtMAP.getText(),
                        cmbVasopresor.getSelectedItem().toString(),
                        txtGCS.getText().trim().isEmpty() ? "0" : txtGCS.getText(),
                        txtPlatelet.getText().trim().isEmpty() ? "0" : txtPlatelet.getText(),
                        txtKreatinin.getText().trim().isEmpty() ? "0" : txtKreatinin.getText(),
                        txtUrinOutput.getText().trim().isEmpty() ? "0" : txtUrinOutput.getText(),
                        txtBilirubin.getText().trim().isEmpty() ? "0" : txtBilirubin.getText(),
                        SkorRespirasi.getText(), 
                        SkorKardio.getText(), 
                        SkorNeuro.getText(),
                        SkorHemato.getText(), 
                        SkorRenal.getText(), 
                        SkorHepatik.getText(),
                        TotalSOFA.getText(), 
                        DeltaSOFA.getText(),
                        EstimasiMortalitas.getText(),
                        KategoriRisiko.getText(),                                    
                        NIP.getText(),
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
            tbObat.setValueAt(txtPaO2.getText(),tbObat.getSelectedRow(),8);
            tbObat.setValueAt(txtFiO2.getText(),tbObat.getSelectedRow(),9);
            tbObat.setValueAt(cmbVentilator.getSelectedItem().toString(),tbObat.getSelectedRow(),10);
            tbObat.setValueAt(txtMAP.getText(),tbObat.getSelectedRow(),11);
            tbObat.setValueAt(cmbVasopresor.getSelectedItem().toString(),tbObat.getSelectedRow(),12);
            tbObat.setValueAt(txtGCS.getText(),tbObat.getSelectedRow(),13);
            tbObat.setValueAt(txtPlatelet.getText(),tbObat.getSelectedRow(),14);
            tbObat.setValueAt(txtKreatinin.getText(),tbObat.getSelectedRow(),15);
            tbObat.setValueAt(txtUrinOutput.getText(),tbObat.getSelectedRow(),16);
            tbObat.setValueAt(txtBilirubin.getText(),tbObat.getSelectedRow(),17);
            tbObat.setValueAt(SkorRespirasi.getText(),tbObat.getSelectedRow(),18);
            tbObat.setValueAt(SkorKardio.getText(),tbObat.getSelectedRow(),19);
            tbObat.setValueAt(SkorNeuro.getText(),tbObat.getSelectedRow(),20);
            tbObat.setValueAt(SkorHemato.getText(),tbObat.getSelectedRow(),21);
            tbObat.setValueAt(SkorRenal.getText(),tbObat.getSelectedRow(),22);
            tbObat.setValueAt(SkorHepatik.getText(),tbObat.getSelectedRow(),23);
            tbObat.setValueAt(TotalSOFA.getText(),tbObat.getSelectedRow(),24);
            tbObat.setValueAt(DeltaSOFA.getText(),tbObat.getSelectedRow(),25);
            tbObat.setValueAt(EstimasiMortalitas.getText(),tbObat.getSelectedRow(),26);
            tbObat.setValueAt(KategoriRisiko.getText(),tbObat.getSelectedRow(),27);            
            tbObat.setValueAt(NIP.getText(),tbObat.getSelectedRow(),28);
            tbObat.setValueAt(NamaPetugas.getText(),tbObat.getSelectedRow(),29); 
            
            // 🔥 panggil recalculation setelah berhasil insert
            recalculateDeltaSOFA(TNoRw.getText());
            
            emptTeks();
            runBackground(() ->tampil());
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from catatan_observasi_sofa_score where no_rawat=? and tanggal=? and jam=?",3,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),7).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            recalculateDeltaSOFA(TNoRw.getText());
            emptTeks();
            runBackground(() ->tampil());
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void simpan() {
        if (Sequel.menyimpantf("catatan_observasi_sofa_score", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", "Data", 24, new String[]{
            TNoRw.getText(),
            Valid.SetTgl(Tanggal.getSelectedItem()+""),
            Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            txtPaO2.getText().trim().isEmpty() ? "0" : txtPaO2.getText(),
            txtFiO2.getText().trim().isEmpty() ? "0" : txtFiO2.getText(),
            cmbVentilator.getSelectedItem().toString(),
            txtMAP.getText().trim().isEmpty() ? "0" : txtMAP.getText(),
            cmbVasopresor.getSelectedItem().toString(),
            txtGCS.getText().trim().isEmpty() ? "0" : txtGCS.getText(),
            txtPlatelet.getText().trim().isEmpty() ? "0" : txtPlatelet.getText(),
            txtKreatinin.getText().trim().isEmpty() ? "0" : txtKreatinin.getText(),
            txtUrinOutput.getText().trim().isEmpty() ? "0" : txtUrinOutput.getText(),
            txtBilirubin.getText().trim().isEmpty() ? "0" : txtBilirubin.getText(),
            SkorRespirasi.getText(), 
            SkorKardio.getText(), 
            SkorNeuro.getText(),
            SkorHemato.getText(), 
            SkorRenal.getText(), 
            SkorHepatik.getText(),
            TotalSOFA.getText(), 
            DeltaSOFA.getText(), 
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
                txtPaO2.getText(),
                txtFiO2.getText(),
                cmbVentilator.getSelectedItem().toString(),                                
                txtMAP.getText(),
                cmbVasopresor.getSelectedItem().toString(), 
                txtGCS.getText(),
                txtPlatelet.getText(),
                txtKreatinin.getText(),              
                txtUrinOutput.getText(),
                txtBilirubin.getText(),
                SkorRespirasi.getText(), 
                SkorKardio.getText(), 
                SkorNeuro.getText(),
                SkorHemato.getText(), 
                SkorRenal.getText(), 
                SkorHepatik.getText(),
                TotalSOFA.getText(), 
                DeltaSOFA.getText(),                 
                EstimasiMortalitas.getText(), 
                KategoriRisiko.getText(),
                NIP.getText(),
                NamaPetugas.getText(),                
            });
            LCount.setText(""+tabMode.getRowCount());
            
            // 🔥 panggil recalculation setelah berhasil insert
            recalculateDeltaSOFA(TNoRw.getText());
            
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
