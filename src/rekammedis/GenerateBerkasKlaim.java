/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package rekammedis;

import bridging.ApiINACBG;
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
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.WindowConstants;
import kepegawaian.DlgCariPetugas;
import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;

import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.json.JSONObject;


import java.util.List;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
 
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.InputStream;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import java.util.LinkedHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author perpustakaan
 */
public final class GenerateBerkasKlaim extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;    
    private DlgCariPetugas petugas;
    private String TANGGALMUNDUR="yes", finger="", lastGeneratedNoRawat = "";
    private String tempFolder = System.getProperty("java.io.tmpdir") + "reports_" + System.currentTimeMillis();    
    private boolean isGenerating = false;
    private List<String> generatedPdfFiles = new ArrayList<>();
    public  ApiINACBG inacbg = new ApiINACBG();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public GenerateBerkasKlaim(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir","Tgl.SEP","No. SEP","Jenis Pelayanan"
        }){
            @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);
        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // UBAH dari 10 menjadi 9
        for (i = 0; i < 9; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);  // No.Rawat
            }else if(i==1){
                column.setPreferredWidth(65);   // No.R.M.
            }else if(i==2){
                column.setPreferredWidth(160);  // Nama Pasien
            }else if(i==3){
                column.setPreferredWidth(50);   // Umur
            }else if(i==4){
                column.setPreferredWidth(20);   // JK
            }else if(i==5){
                column.setPreferredWidth(65);   // Tgl.Lahir
            }else if(i==6){
                column.setPreferredWidth(65);   // Tgl.SEP
            }else if(i==7){
                column.setPreferredWidth(150);  // No. SEP (diperbesar)
            }else if(i==8){
                column.setPreferredWidth(100);   // Jenis Pelayanan
            }            
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw)); 
        
        ChkInput.setSelected(false);
        isForm();
        jam();
        
        try {
            TANGGALMUNDUR=koneksiDB.TANGGALMUNDUR();
        } catch (Exception e) {
            TANGGALMUNDUR="yes";
        }
        
        // Initialize temp folder dengan timestamp untuk unique
        tempFolder = System.getProperty("java.io.tmpdir") + File.separator + 
                     "reports_" + System.currentTimeMillis();
        createTempFolder();
        
        generatedPdfFiles = new ArrayList<>();
        
    }


    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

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
        BtnAutoChecklist = new widget.Button();
        BtnAutoChecklistApol = new widget.Button();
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
        TNoSEP = new widget.TextBox();
        jLabel5 = new widget.Label();
        chkSOAPRanap = new widget.CekBox();
        chkResepRajal = new widget.CekBox();
        chkResepPulang = new widget.CekBox();
        jLabel9 = new widget.Label();
        TStatus = new widget.TextBox();
        chkSOAPRajal = new widget.CekBox();
        chkSJPRajal = new widget.CekBox();
        chkSEPRajal = new widget.CekBox();
        chkINACBGRajal = new widget.CekBox();
        chkSurkonRajal = new widget.CekBox();
        chkLabRajal = new widget.CekBox();
        chkRadRajal = new widget.CekBox();
        chkEKGRajal = new widget.CekBox();
        chkOpRajal = new widget.CekBox();
        chkAnsRajal = new widget.CekBox();
        chkInformConsentRajal = new widget.CekBox();
        chkTriaseRajal = new widget.CekBox();
        chkVentiRajal = new widget.CekBox();
        chkBiayaRajal = new widget.CekBox();
        jLabel17 = new widget.Label();
        jLabel24 = new widget.Label();
        chkUSGRajal = new widget.CekBox();
        chkUSGGynecologiRajal = new widget.CekBox();
        chkPenandaanArea = new widget.CekBox();
        chkINACBGRanap = new widget.CekBox();
        chkBiayaRanap = new widget.CekBox();
        chkSEPRanap = new widget.CekBox();
        chkSPRI = new widget.CekBox();
        chkPermintaanRanap = new widget.CekBox();
        chkSJPRanap = new widget.CekBox();
        chkResumeRanap = new widget.CekBox();
        chkTriaseRanap = new widget.CekBox();
        chkKonsulDPJP = new widget.CekBox();
        chkKematian = new widget.CekBox();
        btnCekKematian = new widget.Button();
        chkKematianRajal = new widget.CekBox();
        btnCekKematianRajal = new widget.Button();
        chkCURBRanap = new widget.CekBox();
        chkAdmisiTOLACRajal = new widget.CekBox();
        chkTOLACRajal = new widget.CekBox();
        chkVBACRajal = new widget.CekBox();
        chkAdmisiTOLACRanap = new widget.CekBox();
        chkTOLACRanap = new widget.CekBox();
        chkMonitoringTOLACRanap = new widget.CekBox();
        chkHasilTOLACRanap = new widget.CekBox();
        chkVBACRanap = new widget.CekBox();
        chkOpRanap = new widget.CekBox();
        chkPartograf = new widget.CekBox();
        chkSHK = new widget.CekBox();
        chkSBARRanap = new widget.CekBox();
        chkVentiRanap = new widget.CekBox();
        chkLabRanap = new widget.CekBox();
        chkRadRanap = new widget.CekBox();
        chkUSGRanap = new widget.CekBox();
        chkUSGGynecologiRanap = new widget.CekBox();
        chkEKGRanap = new widget.CekBox();
        chkReaksiTransfusi = new widget.CekBox();
        chkJadwalObat = new widget.CekBox();
        chkResepRanap = new widget.CekBox();
        chkSOAPRajal2 = new widget.CekBox();
        chkQSofaRanap = new widget.CekBox();
        chkInformConsentRanap = new widget.CekBox();
        chkPenandaanRanap = new widget.CekBox();
        chkGerdRanap = new widget.CekBox();
        chkPelod2Ranap = new widget.CekBox();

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
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Generate Berkas Klaim ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setPreferredSize(new java.awt.Dimension(452, 200));

        tbObat.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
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
        BtnSimpan.setText("Generate");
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

        BtnAutoChecklist.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/verify.png"))); // NOI18N
        BtnAutoChecklist.setMnemonic('T');
        BtnAutoChecklist.setText("Auto Checklist");
        BtnAutoChecklist.setToolTipText("Alt+T");
        BtnAutoChecklist.setName("BtnAutoChecklist"); // NOI18N
        BtnAutoChecklist.setPreferredSize(new java.awt.Dimension(130, 30));
        BtnAutoChecklist.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAutoChecklistActionPerformed(evt);
            }
        });
        BtnAutoChecklist.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAutoChecklistKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnAutoChecklist);

        BtnAutoChecklistApol.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/verify.png"))); // NOI18N
        BtnAutoChecklistApol.setMnemonic('T');
        BtnAutoChecklistApol.setText("Auto Checklist ApOl");
        BtnAutoChecklistApol.setToolTipText("Alt+T");
        BtnAutoChecklistApol.setName("BtnAutoChecklistApol"); // NOI18N
        BtnAutoChecklistApol.setPreferredSize(new java.awt.Dimension(150, 30));
        BtnAutoChecklistApol.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAutoChecklistApolActionPerformed(evt);
            }
        });
        BtnAutoChecklistApol.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAutoChecklistApolKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnAutoChecklistApol);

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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-10-2026" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-10-2026" }));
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
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 260));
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
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 350));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 527));
        FormInput.setLayout(null);

        jLabel4.setText("No SEP :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(800, 10, 70, 23);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(74, 10, 136, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        TPasien.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TPasienKeyPressed(evt);
            }
        });
        FormInput.add(TPasien);
        TPasien.setBounds(326, 10, 295, 23);

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "17-10-2026" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(80, 40, 90, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        FormInput.add(TNoRM);
        TNoRM.setBounds(212, 10, 112, 23);

        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel16.setText("List Berkas Rawat Inap");
        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(490, 70, 220, 23);

        Jam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        Jam.setName("Jam"); // NOI18N
        Jam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamKeyPressed(evt);
            }
        });
        FormInput.add(Jam);
        Jam.setBounds(170, 40, 62, 23);

        Menit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Menit.setName("Menit"); // NOI18N
        Menit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenitKeyPressed(evt);
            }
        });
        FormInput.add(Menit);
        Menit.setBounds(230, 40, 62, 23);

        Detik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Detik.setName("Detik"); // NOI18N
        Detik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DetikKeyPressed(evt);
            }
        });
        FormInput.add(Detik);
        Detik.setBounds(290, 40, 62, 23);

        ChkKejadian.setBorder(null);
        ChkKejadian.setSelected(true);
        ChkKejadian.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkKejadian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setName("ChkKejadian"); // NOI18N
        FormInput.add(ChkKejadian);
        ChkKejadian.setBounds(360, 40, 23, 23);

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
        NIP.setBounds(480, 40, 94, 23);

        NamaPetugas.setEditable(false);
        NamaPetugas.setName("NamaPetugas"); // NOI18N
        FormInput.add(NamaPetugas);
        NamaPetugas.setBounds(580, 40, 187, 23);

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
        btnPetugas.setBounds(770, 40, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(625, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(689, 10, 100, 23);

        TNoSEP.setName("TNoSEP"); // NOI18N
        FormInput.add(TNoSEP);
        TNoSEP.setBounds(880, 10, 230, 22);

        jLabel5.setText("No.Rawat :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(0, 10, 70, 23);

        chkSOAPRanap.setText("SOAP Ranap");
        chkSOAPRanap.setName("chkSOAPRanap"); // NOI18N
        FormInput.add(chkSOAPRanap);
        chkSOAPRanap.setBounds(490, 370, 210, 20);

        chkResepRajal.setText("Resep");
        chkResepRajal.setName("chkResepRajal"); // NOI18N
        FormInput.add(chkResepRajal);
        chkResepRajal.setBounds(250, 370, 210, 20);

        chkResepPulang.setText("Resep Pulang");
        chkResepPulang.setName("chkResepPulang"); // NOI18N
        FormInput.add(chkResepPulang);
        chkResepPulang.setBounds(950, 370, 210, 20);

        jLabel9.setText("Status :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(800, 40, 70, 23);

        TStatus.setName("TStatus"); // NOI18N
        FormInput.add(TStatus);
        TStatus.setBounds(880, 40, 230, 22);

        chkSOAPRajal.setText("SOAP Rajal");
        chkSOAPRajal.setName("chkSOAPRajal"); // NOI18N
        FormInput.add(chkSOAPRajal);
        chkSOAPRajal.setBounds(20, 220, 210, 20);

        chkSJPRajal.setText("SJP Rajal");
        chkSJPRajal.setName("chkSJPRajal"); // NOI18N
        FormInput.add(chkSJPRajal);
        chkSJPRajal.setBounds(20, 190, 210, 20);

        chkSEPRajal.setText("SEP");
        chkSEPRajal.setName("chkSEPRajal"); // NOI18N
        FormInput.add(chkSEPRajal);
        chkSEPRajal.setBounds(20, 160, 210, 20);

        chkINACBGRajal.setText("INACBG");
        chkINACBGRajal.setName("chkINACBGRajal"); // NOI18N
        FormInput.add(chkINACBGRajal);
        chkINACBGRajal.setBounds(20, 100, 210, 20);

        chkSurkonRajal.setText("Surat Kontrol BPJS");
        chkSurkonRajal.setName("chkSurkonRajal"); // NOI18N
        FormInput.add(chkSurkonRajal);
        chkSurkonRajal.setBounds(20, 130, 210, 20);

        chkLabRajal.setText("Hasil Laboratorium");
        chkLabRajal.setName("chkLabRajal"); // NOI18N
        FormInput.add(chkLabRajal);
        chkLabRajal.setBounds(20, 250, 210, 20);

        chkRadRajal.setText("Hasil Radiologi");
        chkRadRajal.setName("chkRadRajal"); // NOI18N
        FormInput.add(chkRadRajal);
        chkRadRajal.setBounds(20, 280, 210, 20);

        chkEKGRajal.setText("Hasil EKG");
        chkEKGRajal.setName("chkEKGRajal"); // NOI18N
        FormInput.add(chkEKGRajal);
        chkEKGRajal.setBounds(20, 370, 210, 20);

        chkOpRajal.setText("Laporan Operasi / Tindakan");
        chkOpRajal.setName("chkOpRajal"); // NOI18N
        FormInput.add(chkOpRajal);
        chkOpRajal.setBounds(250, 160, 210, 20);

        chkAnsRajal.setText("Pemantauan Anastesi");
        chkAnsRajal.setName("chkAnsRajal"); // NOI18N
        FormInput.add(chkAnsRajal);
        chkAnsRajal.setBounds(250, 190, 210, 20);

        chkInformConsentRajal.setBackground(new java.awt.Color(255, 153, 153));
        chkInformConsentRajal.setText("Informasi Persetujuan");
        chkInformConsentRajal.setName("chkInformConsentRajal"); // NOI18N
        FormInput.add(chkInformConsentRajal);
        chkInformConsentRajal.setBounds(250, 220, 210, 20);

        chkTriaseRajal.setText("Triase");
        chkTriaseRajal.setName("chkTriaseRajal"); // NOI18N
        FormInput.add(chkTriaseRajal);
        chkTriaseRajal.setBounds(250, 250, 210, 20);

        chkVentiRajal.setText("Observasi Ventilator");
        chkVentiRajal.setName("chkVentiRajal"); // NOI18N
        FormInput.add(chkVentiRajal);
        chkVentiRajal.setBounds(250, 280, 210, 20);

        chkBiayaRajal.setBackground(new java.awt.Color(255, 153, 153));
        chkBiayaRajal.setText("Rincian Biaya");
        chkBiayaRajal.setName("chkBiayaRajal"); // NOI18N
        FormInput.add(chkBiayaRajal);
        chkBiayaRajal.setBounds(250, 310, 210, 20);

        jLabel17.setText("Tanggal :");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel17);
        jLabel17.setBounds(0, 40, 70, 23);

        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel24.setText("List Berkas Rawat Jalan");
        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel24.setName("jLabel24"); // NOI18N
        jLabel24.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel24);
        jLabel24.setBounds(20, 70, 210, 23);

        chkUSGRajal.setText("Hasil USG Obstetri");
        chkUSGRajal.setName("chkUSGRajal"); // NOI18N
        FormInput.add(chkUSGRajal);
        chkUSGRajal.setBounds(20, 310, 210, 20);

        chkUSGGynecologiRajal.setText("Hasil USG Gynecologi");
        chkUSGGynecologiRajal.setName("chkUSGGynecologiRajal"); // NOI18N
        FormInput.add(chkUSGGynecologiRajal);
        chkUSGGynecologiRajal.setBounds(20, 340, 210, 20);

        chkPenandaanArea.setBackground(new java.awt.Color(255, 153, 153));
        chkPenandaanArea.setText("Penandaan Area");
        chkPenandaanArea.setName("chkPenandaanArea"); // NOI18N
        FormInput.add(chkPenandaanArea);
        chkPenandaanArea.setBounds(20, 400, 210, 20);

        chkINACBGRanap.setText("INACBG");
        chkINACBGRanap.setName("chkINACBGRanap"); // NOI18N
        FormInput.add(chkINACBGRanap);
        chkINACBGRanap.setBounds(490, 100, 210, 20);

        chkBiayaRanap.setBackground(new java.awt.Color(255, 153, 153));
        chkBiayaRanap.setText("Rincian Biaya");
        chkBiayaRanap.setName("chkBiayaRanap"); // NOI18N
        FormInput.add(chkBiayaRanap);
        chkBiayaRanap.setBounds(490, 250, 210, 20);

        chkSEPRanap.setText("SEP");
        chkSEPRanap.setName("chkSEPRanap"); // NOI18N
        FormInput.add(chkSEPRanap);
        chkSEPRanap.setBounds(490, 130, 210, 20);

        chkSPRI.setText("SPRI");
        chkSPRI.setName("chkSPRI"); // NOI18N
        FormInput.add(chkSPRI);
        chkSPRI.setBounds(490, 160, 210, 20);

        chkPermintaanRanap.setText("Form Permintaan Ranap");
        chkPermintaanRanap.setName("chkPermintaanRanap"); // NOI18N
        FormInput.add(chkPermintaanRanap);
        chkPermintaanRanap.setBounds(490, 190, 210, 20);

        chkSJPRanap.setText("SJP Ranap");
        chkSJPRanap.setName("chkSJPRanap"); // NOI18N
        FormInput.add(chkSJPRanap);
        chkSJPRanap.setBounds(490, 310, 210, 20);

        chkResumeRanap.setText("Resume");
        chkResumeRanap.setName("chkResumeRanap"); // NOI18N
        FormInput.add(chkResumeRanap);
        chkResumeRanap.setBounds(490, 400, 210, 20);

        chkTriaseRanap.setText("Triase");
        chkTriaseRanap.setName("chkTriaseRanap"); // NOI18N
        FormInput.add(chkTriaseRanap);
        chkTriaseRanap.setBounds(490, 430, 210, 20);

        chkKonsulDPJP.setText("Form Konsultasi DPJP");
        chkKonsulDPJP.setName("chkKonsulDPJP"); // NOI18N
        FormInput.add(chkKonsulDPJP);
        chkKonsulDPJP.setBounds(490, 490, 210, 20);

        chkKematian.setText("Surat Keterangan Kematian");
        chkKematian.setName("chkKematian"); // NOI18N
        FormInput.add(chkKematian);
        chkKematian.setBounds(490, 280, 175, 20);

        btnCekKematian.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        btnCekKematian.setToolTipText("Cek surat kematian pada rentang kunjungan ini");
        btnCekKematian.setName("btnCekKematian"); // NOI18N
        btnCekKematian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekKematianActionPerformed(evt);
            }
        });
        FormInput.add(btnCekKematian);
        btnCekKematian.setBounds(668, 280, 28, 18);

        chkKematianRajal.setText("Surat Keterangan Kematian");
        chkKematianRajal.setName("chkKematianRajal"); // NOI18N
        FormInput.add(chkKematianRajal);
        chkKematianRajal.setBounds(250, 340, 175, 20);

        btnCekKematianRajal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        btnCekKematianRajal.setToolTipText("Cek surat kematian pada rentang kunjungan ini");
        btnCekKematianRajal.setName("btnCekKematianRajal"); // NOI18N
        btnCekKematianRajal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekKematianActionPerformed(evt);
            }
        });
        FormInput.add(btnCekKematianRajal);
        btnCekKematianRajal.setBounds(430, 340, 28, 18);

        chkCURBRanap.setText("Curb");
        chkCURBRanap.setName("chkCURBRanap"); // NOI18N
        FormInput.add(chkCURBRanap);
        chkCURBRanap.setBounds(710, 250, 210, 20);

        chkAdmisiTOLACRajal.setText("Admisi & Skoring TOLAC");
        chkAdmisiTOLACRajal.setName("chkAdmisiTOLACRajal"); // NOI18N
        FormInput.add(chkAdmisiTOLACRajal);
        chkAdmisiTOLACRajal.setBounds(20, 430, 210, 18);

        chkTOLACRajal.setText("Skrining TOLAC");
        chkTOLACRajal.setName("chkTOLACRajal"); // NOI18N
        FormInput.add(chkTOLACRajal);
        chkTOLACRajal.setBounds(250, 100, 210, 18);

        chkVBACRajal.setText("Skoring VBAC");
        chkVBACRajal.setName("chkVBACRajal"); // NOI18N
        FormInput.add(chkVBACRajal);
        chkVBACRajal.setBounds(250, 130, 210, 18);

        chkAdmisiTOLACRanap.setText("Admisi & Skoring TOLAC");
        chkAdmisiTOLACRanap.setName("chkAdmisiTOLACRanap"); // NOI18N
        FormInput.add(chkAdmisiTOLACRanap);
        chkAdmisiTOLACRanap.setBounds(710, 100, 210, 20);

        chkTOLACRanap.setText("Skrining TOLAC");
        chkTOLACRanap.setName("chkTOLACRanap"); // NOI18N
        FormInput.add(chkTOLACRanap);
        chkTOLACRanap.setBounds(710, 130, 210, 20);

        chkMonitoringTOLACRanap.setText("Monitoring Selama TOLAC");
        chkMonitoringTOLACRanap.setName("chkMonitoringTOLACRanap"); // NOI18N
        FormInput.add(chkMonitoringTOLACRanap);
        chkMonitoringTOLACRanap.setBounds(710, 160, 210, 20);

        chkHasilTOLACRanap.setText("Resume Hasil Persalinan TOLAC");
        chkHasilTOLACRanap.setName("chkHasilTOLACRanap"); // NOI18N
        FormInput.add(chkHasilTOLACRanap);
        chkHasilTOLACRanap.setBounds(710, 190, 200, 20);

        chkVBACRanap.setText("Skoring VBAC Flamm-Geiger");
        chkVBACRanap.setName("chkVBACRanap"); // NOI18N
        FormInput.add(chkVBACRanap);
        chkVBACRanap.setBounds(710, 220, 210, 18);

        chkOpRanap.setText("Laporan Operasi");
        chkOpRanap.setName("chkOpRanap"); // NOI18N
        FormInput.add(chkOpRanap);
        chkOpRanap.setBounds(710, 400, 210, 20);

        chkPartograf.setText("Partograph");
        chkPartograf.setName("chkPartograf"); // NOI18N
        FormInput.add(chkPartograf);
        chkPartograf.setBounds(490, 460, 210, 20);

        chkSHK.setBackground(new java.awt.Color(255, 153, 153));
        chkSHK.setText("Pernyataan SHK Persalinan");
        chkSHK.setName("chkSHK"); // NOI18N
        FormInput.add(chkSHK);
        chkSHK.setBounds(710, 430, 210, 20);

        chkSBARRanap.setText("Form SBAR");
        chkSBARRanap.setName("chkSBARRanap"); // NOI18N
        FormInput.add(chkSBARRanap);
        chkSBARRanap.setBounds(710, 460, 210, 20);

        chkVentiRanap.setText("Observasi Ventilator");
        chkVentiRanap.setName("chkVentiRanap"); // NOI18N
        FormInput.add(chkVentiRanap);
        chkVentiRanap.setBounds(950, 100, 210, 20);

        chkLabRanap.setText("Hasil Laboratorium");
        chkLabRanap.setName("chkLabRanap"); // NOI18N
        FormInput.add(chkLabRanap);
        chkLabRanap.setBounds(950, 130, 210, 20);

        chkRadRanap.setText("Hasil Radiologi");
        chkRadRanap.setName("chkRadRanap"); // NOI18N
        FormInput.add(chkRadRanap);
        chkRadRanap.setBounds(950, 160, 210, 20);

        chkUSGRanap.setText("Hasil USG Obstetri");
        chkUSGRanap.setName("chkUSGRanap"); // NOI18N
        FormInput.add(chkUSGRanap);
        chkUSGRanap.setBounds(950, 190, 210, 20);

        chkUSGGynecologiRanap.setText("Hasil USG Gynecologi");
        chkUSGGynecologiRanap.setName("chkUSGGynecologiRanap"); // NOI18N
        FormInput.add(chkUSGGynecologiRanap);
        chkUSGGynecologiRanap.setBounds(950, 220, 210, 20);

        chkEKGRanap.setText("Hasil EKG");
        chkEKGRanap.setName("chkEKGRanap"); // NOI18N
        FormInput.add(chkEKGRanap);
        chkEKGRanap.setBounds(950, 250, 210, 20);

        chkReaksiTransfusi.setText("Monitoring Reaksi Transfusi");
        chkReaksiTransfusi.setName("chkReaksiTransfusi"); // NOI18N
        FormInput.add(chkReaksiTransfusi);
        chkReaksiTransfusi.setBounds(950, 280, 210, 20);

        chkJadwalObat.setText("Jadwal Pemberian Obat");
        chkJadwalObat.setName("chkJadwalObat"); // NOI18N
        FormInput.add(chkJadwalObat);
        chkJadwalObat.setBounds(950, 310, 210, 20);

        chkResepRanap.setText("Resep");
        chkResepRanap.setName("chkResepRanap"); // NOI18N
        FormInput.add(chkResepRanap);
        chkResepRanap.setBounds(950, 340, 210, 20);

        chkSOAPRajal2.setText("SOAP Rajal");
        chkSOAPRajal2.setName("chkSOAPRajal2"); // NOI18N
        FormInput.add(chkSOAPRajal2);
        chkSOAPRajal2.setBounds(490, 340, 210, 20);

        chkQSofaRanap.setText("QSofa");
        chkQSofaRanap.setName("chkQSofaRanap"); // NOI18N
        FormInput.add(chkQSofaRanap);
        chkQSofaRanap.setBounds(710, 280, 210, 20);

        chkInformConsentRanap.setBackground(new java.awt.Color(255, 153, 153));
        chkInformConsentRanap.setText("Informasi Persetujuan");
        chkInformConsentRanap.setName("chkInformConsentRanap"); // NOI18N
        FormInput.add(chkInformConsentRanap);
        chkInformConsentRanap.setBounds(490, 220, 210, 20);

        chkPenandaanRanap.setBackground(new java.awt.Color(255, 153, 153));
        chkPenandaanRanap.setText("Penandaan Area");
        chkPenandaanRanap.setName("chkPenandaanRanap"); // NOI18N
        FormInput.add(chkPenandaanRanap);
        chkPenandaanRanap.setBounds(710, 370, 210, 20);

        chkGerdRanap.setText("Gerd-Q");
        chkGerdRanap.setName("chkGerdRanap"); // NOI18N
        FormInput.add(chkGerdRanap);
        chkGerdRanap.setBounds(710, 340, 210, 20);

        chkPelod2Ranap.setText("Pelod 2");
        chkPelod2Ranap.setName("chkPelod2Ranap"); // NOI18N
        FormInput.add(chkPelod2Ranap);
        chkPelod2Ranap.setBounds(710, 310, 210, 20);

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
        // Validasi dasar
        if (TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")) {
            Valid.textKosong(TNoRw, "pasien");
            return;
        }

        // Jika Admin Utama → langsung generate
        if (akses.getkode().equals("Admin Utama")) {
            generate();
            return;
        }

        // Selain admin dianggap PETUGAS → wajib isi NIP
        if (NIP.getText().trim().equals("") || NamaPetugas.getText().trim().equals("")) {
            Valid.textKosong(NIP, "Petugas");
            return;
        }

        simpan();        
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,BtnAutoChecklist,BtnBatal);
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
        }else{Valid.pindah(evt, BtnSimpan, BtnAutoChecklist);}
}//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnKeluarActionPerformed(null);
        }else{Valid.pindah(evt,BtnAutoChecklist,TCari);}
}//GEN-LAST:event_BtnKeluarKeyPressed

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
            TNoSEP.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnPetugasActionPerformed(null);
        }
    }//GEN-LAST:event_NIPKeyPressed

    private void btnCekKematianActionPerformed(java.awt.event.ActionEvent evt) {
        String noRawat = TNoRw.getText().trim();
        if (noRawat.equals("")) {
            JOptionPane.showMessageDialog(null, "Pilih data pasien terlebih dahulu...!!!");
            return;
        }
        widget.CekBox target = (evt != null && evt.getSource() == btnCekKematianRajal) ? chkKematianRajal : chkKematian;
        if (checkHasilSuKetExists(noRawat)) {
            target.setSelected(true);
        } else {
            target.setSelected(false);
            JOptionPane.showMessageDialog(null, "Surat kematian tidak ditemukan pada rentang kunjungan ini...!!!");
        }
    }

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
        Valid.pindah(evt,Detik,TNoSEP);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        cleanupTempFiles();
    }//GEN-LAST:event_formWindowClosing

    private void BtnAutoChecklistKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAutoChecklistKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnAutoChecklistActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnAutoChecklistApol, BtnBatal);
        }
    }//GEN-LAST:event_BtnAutoChecklistKeyPressed

    private void BtnAutoChecklistActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAutoChecklistActionPerformed
        // Aktifkan wait cursor
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            String noRawat = TNoRw.getText().trim();
            String status = TStatus.getText().trim();

            // Validasi
            if (noRawat.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "No. Rawat harus diisi terlebih dahulu!", 
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validasi Status
            if (status.isEmpty() || status.equals("-")) {
                JOptionPane.showMessageDialog(null, 
                    "Status pelayanan belum terdeteksi!\n\n" +
                    "Silakan isi No. Rawat terlebih dahulu agar status terdeteksi otomatis.", 
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Reset semua checkbox
            emptTeks();         

            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║  AUTO CHECKLIST PROCESS            ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.println("No. Rawat: " + noRawat);
            System.out.println("Status: " + status);
            System.out.println("════════════════════════════════════");

            int foundCount = 0;

            // ===== LOGIC BERDASARKAN STATUS =====
            if ("Ralan".equalsIgnoreCase(status)) {
                // ===== PROSES UNTUK RAWAT JALAN (RALAN) =====
                System.out.println("\n► Mode: RAWAT JALAN (Ralan)\n");
                foundCount = processChecklistRalan(noRawat);

            } else if ("Ranap".equalsIgnoreCase(status)) {
                // ===== PROSES UNTUK RAWAT INAP (RANAP) =====
                System.out.println("\n► Mode: RAWAT INAP (Ranap)\n");
                foundCount = processChecklistRanap(noRawat);

            } else {
                System.out.println("⚠ Status tidak dikenali: " + status);
                JOptionPane.showMessageDialog(null, 
                    "Status pelayanan tidak dikenali: " + status, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // ========================================

            // Show result
            System.out.println("════════════════════════════════════");
            System.out.println("Total berkas ditemukan: " + foundCount);
            System.out.println("════════════════════════════════════\n");

            JOptionPane.showMessageDialog(null, 
                "✓ Auto Checklist Selesai!\n\n" +
                "Status: " + status + "\n" +
                "Total berkas ditemukan: " + foundCount + "\n\n" +
                "Checkbox yang tersedia sudah diisi otomatis.", 
                "Info", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error saat Auto Checklist: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        finally {
            // Kembalikan cursor ke normal
            setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_BtnAutoChecklistActionPerformed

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

    private void BtnAutoChecklistApolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAutoChecklistApolActionPerformed
        // Aktifkan wait cursor
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            String noRawat = TNoRw.getText().trim();
            String status = TStatus.getText().trim();

            // Validasi
            if (noRawat.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "No. Rawat harus diisi terlebih dahulu!", 
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validasi Status
            if (status.isEmpty() || status.equals("-")) {
                JOptionPane.showMessageDialog(null, 
                    "Status pelayanan belum terdeteksi!\n\n" +
                    "Silakan isi No. Rawat terlebih dahulu agar status terdeteksi otomatis.", 
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Reset semua checkbox
            emptTeks();         

            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║  AUTO CHECKLIST PROCESS            ║");
            System.out.println("╚════════════════════════════════════╝");
            System.out.println("No. Rawat: " + noRawat);
            System.out.println("Status: " + status);
            System.out.println("════════════════════════════════════");

            int foundCount = 0;

            // ===== LOGIC BERDASARKAN STATUS =====
            if ("Ralan".equalsIgnoreCase(status)) {
                // ===== PROSES UNTUK RAWAT JALAN (RALAN) =====
                System.out.println("\n► Mode: Apol RAWAT JALAN (Ralan)\n");
                foundCount = processChecklistApolRalan(noRawat);

            } else if ("Ranap".equalsIgnoreCase(status)) {
                // ===== PROSES UNTUK RAWAT INAP (RANAP) =====
                System.out.println("\n► Mode: Apol RAWAT INAP (Ranap)\n");
                foundCount = processChecklistApolRanap(noRawat);

            } else {
                System.out.println("⚠ Status tidak dikenali: " + status);
                JOptionPane.showMessageDialog(null, 
                    "Status pelayanan tidak dikenali: " + status, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // ========================================

            // Show result
            System.out.println("════════════════════════════════════");
            System.out.println("Total berkas ditemukan: " + foundCount);
            System.out.println("════════════════════════════════════\n");

            JOptionPane.showMessageDialog(null, 
                "✓ Auto Checklist Selesai!\n\n" +
                "Status: " + status + "\n" +
                "Total berkas ditemukan: " + foundCount + "\n\n" +
                "Checkbox yang tersedia sudah diisi otomatis.", 
                "Info", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error saat Auto Checklist: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        finally {
            // Kembalikan cursor ke normal
            setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_BtnAutoChecklistApolActionPerformed

    private void BtnAutoChecklistApolKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAutoChecklistApolKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnAutoChecklistApolActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnBatal, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAutoChecklistApolKeyPressed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            GenerateBerkasKlaim dialog = new GenerateBerkasKlaim(new javax.swing.JFrame(), true);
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
    private widget.Button BtnAutoChecklist;
    private widget.Button BtnAutoChecklistApol;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkKejadian;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Detik;
    private widget.PanelBiasa FormInput;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TNoSEP;
    private widget.TextBox TPasien;
    private widget.TextBox TStatus;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextBox Umur;
    private widget.Button btnCekKematian;
    private widget.Button btnCekKematianRajal;
    private widget.Button btnPetugas;
    private widget.CekBox chkAdmisiTOLACRajal;
    private widget.CekBox chkAdmisiTOLACRanap;
    private widget.CekBox chkAnsRajal;
    private widget.CekBox chkBiayaRajal;
    private widget.CekBox chkBiayaRanap;
    private widget.CekBox chkCURBRanap;
    private widget.CekBox chkEKGRajal;
    private widget.CekBox chkEKGRanap;
    private widget.CekBox chkGerdRanap;
    private widget.CekBox chkHasilTOLACRanap;
    private widget.CekBox chkINACBGRajal;
    private widget.CekBox chkINACBGRanap;
    private widget.CekBox chkInformConsentRajal;
    private widget.CekBox chkInformConsentRanap;
    private widget.CekBox chkJadwalObat;
    private widget.CekBox chkKematian;
    private widget.CekBox chkKematianRajal;
    private widget.CekBox chkKonsulDPJP;
    private widget.CekBox chkLabRajal;
    private widget.CekBox chkLabRanap;
    private widget.CekBox chkMonitoringTOLACRanap;
    private widget.CekBox chkOpRajal;
    private widget.CekBox chkOpRanap;
    private widget.CekBox chkPartograf;
    private widget.CekBox chkPelod2Ranap;
    private widget.CekBox chkPenandaanArea;
    private widget.CekBox chkPenandaanRanap;
    private widget.CekBox chkPermintaanRanap;
    private widget.CekBox chkQSofaRanap;
    private widget.CekBox chkRadRajal;
    private widget.CekBox chkRadRanap;
    private widget.CekBox chkReaksiTransfusi;
    private widget.CekBox chkResepPulang;
    private widget.CekBox chkResepRajal;
    private widget.CekBox chkResepRanap;
    private widget.CekBox chkResumeRanap;
    private widget.CekBox chkSBARRanap;
    private widget.CekBox chkSEPRajal;
    private widget.CekBox chkSurkonRajal;
    private widget.CekBox chkSEPRanap;
    private widget.CekBox chkSHK;
    private widget.CekBox chkSJPRajal;
    private widget.CekBox chkSJPRanap;
    private widget.CekBox chkSOAPRajal;
    private widget.CekBox chkSOAPRajal2;
    private widget.CekBox chkSOAPRanap;
    private widget.CekBox chkSPRI;
    private widget.CekBox chkTOLACRajal;
    private widget.CekBox chkTOLACRanap;
    private widget.CekBox chkTriaseRajal;
    private widget.CekBox chkTriaseRanap;
    private widget.CekBox chkUSGGynecologiRajal;
    private widget.CekBox chkUSGGynecologiRanap;
    private widget.CekBox chkUSGRajal;
    private widget.CekBox chkUSGRanap;
    private widget.CekBox chkVBACRajal;
    private widget.CekBox chkVBACRanap;
    private widget.CekBox chkVentiRajal;
    private widget.CekBox chkVentiRanap;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel24;
    private widget.Label jLabel4;
    private widget.Label jLabel5;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            if(TCari.getText().trim().equals("")){
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,bridging_sep.tglsep,inacbg_grouping_final.no_sep,bridging_sep.jnspelayanan "+      
                    "from inacbg_grouping_final inner join bridging_sep on inacbg_grouping_final.no_sep=bridging_sep.no_sep "+
                    "inner join reg_periksa on bridging_sep.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "where bridging_sep.tglsep between ? and ? order by bridging_sep.tglsep");
            }else{
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,bridging_sep.tglsep,inacbg_grouping_final.no_sep,bridging_sep.jnspelayanan "+      
                    "from inacbg_grouping_final inner join bridging_sep on inacbg_grouping_final.no_sep=bridging_sep.no_sep "+
                    "inner join reg_periksa on bridging_sep.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "where bridging_sep.tglsep between ? and ? and (reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? "+
                    "or pasien.nm_pasien like ? or inacbg_grouping_final.no_sep like ?) "+
                    "order by bridging_sep.tglsep");
            }

            try {
                if(TCari.getText().trim().equals("")){
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                }else{
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                    ps.setString(3,"%"+TCari.getText()+"%");
                    ps.setString(4,"%"+TCari.getText()+"%");
                    ps.setString(5,"%"+TCari.getText()+"%");
                    ps.setString(6,"%"+TCari.getText()+"%");
                }

                rs=ps.executeQuery();
                while(rs.next()){
                    String jnsPelayanan = rs.getString("jnspelayanan");
                    if(jnsPelayanan.equals("1")){
                        jnsPelayanan = "Ranap";
                    }else if(jnsPelayanan.equals("2")){
                        jnsPelayanan = "Ralan";
                    }

                    tabMode.addRow(new Object[]{
                        rs.getString("no_rawat"),
                        rs.getString("no_rkm_medis"),
                        rs.getString("nm_pasien"),
                        rs.getString("umurdaftar")+" "+rs.getString("sttsumur"),
                        rs.getString("jk"),
                        rs.getString("tgl_lahir"),
                        rs.getString("tglsep"),
                        rs.getString("no_sep"),
                        jnsPelayanan
                    });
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
        }catch(SQLException e){
            System.out.println("Notifikasi : "+e);
        }
        LCount.setText(""+tabMode.getRowCount());
    }
    
    public void emptTeks() {
            //Rajal
            chkINACBGRajal.setSelected(false);
            chkSEPRajal.setSelected(false);
            chkSurkonRajal.setSelected(false);
            chkSJPRajal.setSelected(false);
            chkSOAPRajal.setSelected(false);
                                    
            chkLabRajal.setSelected(false);
            chkRadRajal.setSelected(false);
            chkUSGRajal.setSelected(false);
            chkUSGGynecologiRajal.setSelected(false);
            
            chkEKGRajal.setSelected(false);
            chkPenandaanArea.setSelected(false);
            chkOpRajal.setSelected(false);
            chkAnsRajal.setSelected(false);
            
            chkInformConsentRajal.setSelected(false);            
            chkTriaseRajal.setSelected(false);
            chkVentiRajal.setSelected(false);
            chkBiayaRajal.setSelected(false);
            
            chkResepRajal.setSelected(false); 
            
            //Ranap
            chkINACBGRanap.setSelected(false);
            chkSEPRanap.setSelected(false);
            chkSPRI.setSelected(false);
            chkPermintaanRanap.setSelected(false);
            chkInformConsentRanap.setSelected(false);
            chkBiayaRanap.setSelected(false);
            chkSJPRanap.setSelected(false);
            
            chkSOAPRajal2.setSelected(false);
            chkSOAPRanap.setSelected(false);
            chkResumeRanap.setSelected(false);
            chkTriaseRanap.setSelected(false);
            chkPartograf.setSelected(false);
            
            chkKonsulDPJP.setSelected(false);
            chkKematian.setSelected(false);
            chkKematianRajal.setSelected(false);
            chkCURBRanap.setSelected(false);
            chkAdmisiTOLACRajal.setSelected(false);
            chkTOLACRajal.setSelected(false);
            chkVBACRajal.setSelected(false);
            chkTOLACRanap.setSelected(false);
            chkAdmisiTOLACRanap.setSelected(false);
            chkMonitoringTOLACRanap.setSelected(false);
            chkHasilTOLACRanap.setSelected(false);
            chkVBACRanap.setSelected(false);
            chkQSofaRanap.setSelected(false);
            chkPelod2Ranap.setSelected(false);
            chkGerdRanap.setSelected(false);
            chkPenandaanRanap.setSelected(false);
            chkOpRanap.setSelected(false);
            chkPartograf.setSelected(false);
            chkSHK.setSelected(false);            
            chkSBARRanap.setSelected(false);
            chkVentiRanap.setSelected(false);
            
            chkLabRanap.setSelected(false);
            chkRadRanap.setSelected(false);
            chkUSGRanap.setSelected(false);
            chkUSGGynecologiRanap.setSelected(false);
            
            chkEKGRanap.setSelected(false);
            chkReaksiTransfusi.setSelected(false);
            chkJadwalObat.setSelected(false);
            chkResepRanap.setSelected(false);
            chkResepPulang.setSelected(false);
            
            
            Tanggal.setDate(new Date());
        
    } 

    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            Umur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());

            // Kolom 6 = Tgl SEP
            Valid.SetTgl(Tanggal, tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());

            // Kolom 7 = No SEP
            TNoSEP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString());

            // Kolom 8 = Jenis Pelayanan (sudah dikonversi di tampil())
            TStatus.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());  
        }
    }
    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,reg_periksa.tgl_registrasi,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "reg_periksa.jam_reg from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis where reg_periksa.no_rawat=?");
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
    
    /**
    * Mengisi data SEP berdasarkan no_rawat
    */
    private void isDataSEP() {
        try {
            ps = koneksi.prepareStatement(
                "SELECT no_sep, jnspelayanan FROM bridging_sep WHERE no_rawat=?"
            );
            try {
                ps.setString(1, TNoRw.getText());
                rs = ps.executeQuery();

                if (rs.next()) {
                    // Isi textbox NoSEP
                    String noSep = rs.getString("no_sep");
                    TNoSEP.setText(noSep != null ? noSep : "-");

                    // Isi textbox Status berdasarkan jnspelayanan
                    String jnsPelayanan = rs.getString("jnspelayanan");
                    if (jnsPelayanan != null) {
                        if (jnsPelayanan.equals("1")) {
                            TStatus.setText("Ranap");
                        } else if (jnsPelayanan.equals("2")) {
                            TStatus.setText("Ralan");
                        } else {
                            TStatus.setText("-");
                        }
                    } else {
                        TStatus.setText("-");
                    }
                } else {
                    // Jika data tidak ditemukan
                    TNoSEP.setText("-");
                    TStatus.setText("-");
                }
            } catch (Exception e) {
                System.out.println("Notif isDataSEP : " + e);
                TNoSEP.setText("-");
                TStatus.setText("-");
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif isDataSEP : " + e);
        }
    }
    
    public void setNoRm(String norwt, Date tgl2) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari2.setDate(tgl2);
        isRawat();
        isDataSEP();
        ChkInput.setSelected(true);
        isForm();
        runBackground(() ->tampil());
    }
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,260));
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
        BtnSimpan.setEnabled(akses.getinacbg_klaim_baru_manual2()); 
        BtnBatal.setEnabled(akses.getinacbg_klaim_baru_manual2());
        BtnAutoChecklist.setEnabled(akses.getinacbg_klaim_baru_manual2()); 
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
    
    private void generate() {
        String noRawat = TNoRw.getText().trim();
        String status = TStatus.getText().trim();

        // Validasi
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No. Rawat harus diisi!", 
                "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi Status
        if (status.isEmpty() || status.equals("-")) {
            JOptionPane.showMessageDialog(null, 
                "Status pelayanan belum terdeteksi!\n\n" +
                "Silakan isi No. Rawat terlebih dahulu agar status terdeteksi otomatis.", 
                "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Konfirmasi jika beda pasien
        if (!lastGeneratedNoRawat.isEmpty() && !lastGeneratedNoRawat.equals(noRawat)) {
            int confirm = JOptionPane.showConfirmDialog(null, 
                "⚠ PDF untuk No. Rawat: " + lastGeneratedNoRawat + " mungkin masih terbuka.\n" +
                "Pastikan sudah disimpan jika diperlukan.\n\n" +
                "Generate untuk No. Rawat: " + noRawat + " (" + status + ")?", 
                "Konfirmasi", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            System.out.println("=== Cleaning old temp files before new generate ===");
            cleanupOldTempFiles();
        }

        if (isGenerating) {
            JOptionPane.showMessageDialog(null, 
                "Sedang memproses...", 
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        isGenerating = true;

        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // Reset list
        generatedPdfFiles.clear();

        try {
            // ===== LOGIC BERDASARKAN STATUS =====
            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║  GENERATE PDF BERKAS               ║");
            System.out.println("║  Status: " + String.format("%-23s", status) + "║");
            System.out.println("╚════════════════════════════════════╝");

            if ("Ralan".equalsIgnoreCase(status)) {
                // ===== PROSES UNTUK RAWAT JALAN (RALAN) =====
                System.out.println("\n► Mode: RAWAT JALAN (Ralan)\n");
                generateReportsRalan(noRawat);

            } else if ("Ranap".equalsIgnoreCase(status)) {
                // ===== PROSES UNTUK RAWAT INAP (RANAP) =====
                System.out.println("\n► Mode: RAWAT INAP (Ranap)\n");
                generateReportsRanap(noRawat);

            } else {
                System.out.println("⚠ Status tidak dikenali: " + status);
                JOptionPane.showMessageDialog(null, 
                    "Status pelayanan tidak dikenali: " + status, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // ========================================

            // Validasi: minimal 1 report harus dipilih
            if (generatedPdfFiles.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Pilih minimal satu jenis berkas atau tidak ada data!", 
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            System.out.println("\n[MERGE] Menggabungkan file PDF...");

            // Merge
            String timestamp = String.valueOf(System.currentTimeMillis());
            String finalPdfPath = tempFolder + File.separator + 
                                  "berkas_klaim_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            mergePdfFiles(generatedPdfFiles, finalPdfPath);
            System.out.println("  ✓ File berhasil digabungkan\n");

            System.out.println("[PREVIEW] Membuka preview PDF...");
            previewPdf(finalPdfPath);
            System.out.println("  ✓ Preview dibuka\n");

            lastGeneratedNoRawat = noRawat;

            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║  PROSES SELESAI ✓                  ║");
            System.out.println("║  Total Berkas: " + String.format("%-19d", generatedPdfFiles.size()) + "║");
            System.out.println("╚════════════════════════════════════╝\n");

            JOptionPane.showMessageDialog(null, 
                "✓ Berhasil generate berkas!\n\n" +
                "No. Rawat: " + noRawat + "\n" +
                "Status: " + status + "\n" +
                "Total Berkas: " + generatedPdfFiles.size() + "\n\n" +
                "Silakan simpan dari PDF viewer jika diperlukan.", 
                "Sukses", JOptionPane.INFORMATION_MESSAGE);

            emptTeks();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            isGenerating = false;
            this.setCursor(Cursor.getDefaultCursor());
        }
    }
    
    private void simpan() {
        if(TNoRM.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"Nama Pasien");
        }else if(NIP.getText().trim().equals("")){
            Valid.textKosong(btnPetugas,"Petugas");
        }else{
            if(Sequel.menyimpantf("generate_berkas_klaim","?,?,?,?","Data",4,new String[]{
                    TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+""),Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),NIP.getText()
                })==true){                    
                    generate();                    
            }
        }
    }    

    private void createTempFolder() {
        File dir = new File(tempFolder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    /**
     * Generate Report SOAP Rawat Inap
     * COPY PASTE dari form RMRawatInap atau form SOAP yang sudah ada
     */
    private String generateReportSOAPRanap(String noRawat) {
        try {            
            // Setup parameter (sama seperti di form asli)
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                                   
            // Query SQL (sama seperti di form asli)
            String sql = 
                            "select pemeriksaan_ranap.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.tgl_lahir, pasien.tmp_lahir, " +
                            "pemeriksaan_ranap.tgl_perawatan, pemeriksaan_ranap.jam_rawat, pemeriksaan_ranap.suhu_tubuh, pemeriksaan_ranap.tensi, " +
                            "pemeriksaan_ranap.nadi, pemeriksaan_ranap.respirasi, pemeriksaan_ranap.tinggi, pemeriksaan_ranap.berat, " +
                            "pemeriksaan_ranap.spo2, pemeriksaan_ranap.gcs, pemeriksaan_ranap.kesadaran, pemeriksaan_ranap.keluhan, " +
                            "pemeriksaan_ranap.pemeriksaan, pemeriksaan_ranap.alergi, pemeriksaan_ranap.penilaian, pemeriksaan_ranap.rtl, " +
                            "pemeriksaan_ranap.instruksi, pemeriksaan_ranap.evaluasi, pemeriksaan_ranap.nip, pegawai.nama, " +
                            "validasi_pemeriksaan_ranap.nik_validator, dokter.nm_dokter, dokter.no_ijn_praktek, " +
                            "validasi_pemeriksaan_ranap.tgl_validasi, validasi_pemeriksaan_ranap.jam_validasi, " +
                            "validasi_pemeriksaan_ranap.status_validasi " +
                            "from pasien " +
                            "inner join reg_periksa on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                            "inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat = reg_periksa.no_rawat " +
                            "inner join pegawai on pemeriksaan_ranap.nip = pegawai.nik " +                            
                            "left join validasi_pemeriksaan_ranap on validasi_pemeriksaan_ranap.no_rawat = pemeriksaan_ranap.no_rawat " +
                            "and validasi_pemeriksaan_ranap.tgl_perawatan = pemeriksaan_ranap.tgl_perawatan " +  
                            "and validasi_pemeriksaan_ranap.jam_rawat = pemeriksaan_ranap.jam_rawat " +
                            "left join dokter on validasi_pemeriksaan_ranap.nik_validator = dokter.kd_dokter " +
                            "where pemeriksaan_ranap.no_rawat='" + noRawat + "' " +
                            "order by pemeriksaan_ranap.tgl_perawatan, pemeriksaan_ranap.jam_rawat";
            
            // Generate PDF ke temp folder
            String outputPath = tempFolder + File.separator + "SOAPRanap_" + noRawat.replace("/", "_") + ".pdf";
            generatePdfToFile("report/rptInapPemeriksaan.jasper", sql, param, outputPath);
            
            return outputPath;
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate SOAPRanap: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    private String generateReportSOAPRajal(String noRawat) {
        try {            
            // Setup parameter (sama seperti di form asli)
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                                   
            // Query SQL (sama seperti di form asli)
            String sql =                   
                            "select pemeriksaan_ralan.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, "+
                            "pasien.no_ktp, pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, "+
                            "pasien.stts_nikah, pasien.agama, pasien.pekerjaan, pasien.no_tlp, pasien.umur, "+
                            "pasien.nm_ibu, concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) AS alamat, "+
                            "penjab.png_jawab, concat(pasien.alamatpj, ', ', pasien.kelurahanpj, ', ', pasien.kecamatanpj, ', ', pasien.kabupatenpj) AS alamatpj, "+
                            "pasien.pnd, pasien.keluarga, pasien.namakeluarga, pasien.pekerjaanpj, perusahaan_pasien.nama_perusahaan, "+   
                            "tambahanpasien.perusahaan_pj, tambahanpasien.golonganpegawaipasien, tambahanpasien.golonganpegawaipj, "+
                            "pemeriksaan_ralan.tgl_perawatan, pemeriksaan_ralan.jam_rawat, pemeriksaan_ralan.suhu_tubuh, pemeriksaan_ralan.tensi, "+
                            "pemeriksaan_ralan.nadi, pemeriksaan_ralan.respirasi, pemeriksaan_ralan.tinggi, pemeriksaan_ralan.berat, "+
                            "pemeriksaan_ralan.spo2, pemeriksaan_ralan.gcs, pemeriksaan_ralan.kesadaran, pemeriksaan_ralan.keluhan, "+
                            "pemeriksaan_ralan.pemeriksaan, pemeriksaan_ralan.alergi, pemeriksaan_ralan.lingkar_perut, "+
                            "pemeriksaan_ralan.rtl, pemeriksaan_ralan.penilaian, pemeriksaan_ralan.instruksi, pemeriksaan_ralan.evaluasi, "+
                            "pemeriksaan_ralan.nip, pegawai.nama, poliklinik.nm_poli "+
                            "from pasien "+
                            "inner join reg_periksa on reg_periksa.no_rkm_medis = pasien.no_rkm_medis "+
                            "inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat = reg_periksa.no_rawat "+
                            "inner join tambahanpasien ON tambahanpasien.no_mr = pasien.no_rkm_medis "+
                            "inner join perusahaan_pasien ON perusahaan_pasien.kode_perusahaan = pasien.perusahaan_pasien "+
                            "inner join pegawai on pemeriksaan_ralan.nip = pegawai.nik "+
                            "inner join kelurahan ON pasien.kd_kel = kelurahan.kd_kel "+
                            "inner join kecamatan ON pasien.kd_kec = kecamatan.kd_kec "+
                            "inner join kabupaten ON pasien.kd_kab = kabupaten.kd_kab "+
                            "inner join penjab ON reg_periksa.kd_pj = penjab.kd_pj "+
                            "inner join poliklinik ON poliklinik.kd_poli = reg_periksa.kd_poli "+
                            "where pemeriksaan_ralan.no_rawat='" + noRawat + "' " +
                            "order by pemeriksaan_ralan.tgl_perawatan, pemeriksaan_ralan.jam_rawat";
            
            // Generate PDF ke temp folder
            String outputPath = tempFolder + File.separator + "SOAPRajal_" + noRawat.replace("/", "_") + ".pdf";
            generatePdfToFile("report/rptJalanPemeriksaan.jasper", sql, param, outputPath);
            
            return outputPath;
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate SOAPRajal: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Generate Report Resume Rawat Inap
    */
    private String generateReportResumeRanap(String noRawat) {
        try {
            // Cek apakah ada data resume ranap untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select resume_pasien_ranap.no_rawat, resume_pasien_ranap.kd_dokter, " +
                "dokter.nm_dokter " +
                "from resume_pasien_ranap " +
                "inner join dokter on resume_pasien_ranap.kd_dokter = dokter.kd_dokter " +
                "where resume_pasien_ranap.no_rawat = ? " +
                "limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data resume rawat inap tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String kdDokter = rs.getString("kd_dokter");
            String nmDokter = rs.getString("nm_dokter");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
            param.put("norawat", noRawat);

            // Ambil data kamar inap (tanggal keluar, jam keluar, kode kamar, nama bangsal)
            PreparedStatement ps2 = null;
            ResultSet rs2 = null;
            String tglKeluar = "";
            String jamKeluar = "";
            String kdKamar = "";
            String nmBangsal = "";

            try {
                ps2 = koneksi.prepareStatement(
                    "select if(kamar_inap.tgl_keluar='0000-00-00',current_date(),kamar_inap.tgl_keluar) as tgl_keluar, " +
                    "if(kamar_inap.jam_keluar='00:00:00',current_time(),kamar_inap.jam_keluar) as jam_keluar, " +
                    "kamar_inap.kd_kamar, bangsal.nm_bangsal " +
                    "from kamar_inap " +
                    "inner join kamar on kamar_inap.kd_kamar = kamar.kd_kamar " +
                    "inner join bangsal on kamar.kd_bangsal = bangsal.kd_bangsal " +
                    "where kamar_inap.no_rawat=? " +
                    "order by kamar_inap.tgl_keluar desc, kamar_inap.jam_keluar desc limit 1"
                );
                ps2.setString(1, noRawat);
                rs2 = ps2.executeQuery();

                if (rs2.next()) {
                    tglKeluar = rs2.getString("tgl_keluar");
                    jamKeluar = rs2.getString("jam_keluar");
                    kdKamar = rs2.getString("kd_kamar");
                    nmBangsal = rs2.getString("nm_bangsal");
                }
            } catch (Exception e) {
                System.out.println("Notif (Kamar Inap): " + e);
            } finally {
                try {
                    if (rs2 != null) rs2.close();
                    if (ps2 != null) ps2.close();
                } catch (Exception ex) {}
            }

            // Get main doctor's information
            String finger = "";
            String noIjinPraktekDokter1 = "";

            try {
                finger = Sequel.cariIsi(
                    "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                    kdDokter
                );
                noIjinPraktekDokter1 = Sequel.cariIsi("select no_ijn_praktek from dokter where kd_dokter=?", kdDokter);

                String fingerText = "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + 
                                 "\nDitandatangani secara elektronik oleh " + nmDokter + 
                                 "\nID " + (finger == null || finger.isEmpty() ? kdDokter : finger) + 
                                 "\n" + (tglKeluar != null && !tglKeluar.isEmpty() ? Valid.SetTgl3(tglKeluar) : "");

                param.put("finger", fingerText); 
                param.put("noijndokter1", noIjinPraktekDokter1);
            } catch (Exception e) {
                System.out.println("Notif (Dokter Utama): " + e);
            }

            // Get additional doctors (DPJP)
            PreparedStatement psDPJP = null;
            ResultSet rsDPJP = null;

            try {
                psDPJP = koneksi.prepareStatement(
                    "SELECT dpjp_ranap.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek " +
                    "FROM dpjp_ranap INNER JOIN dokter ON dpjp_ranap.kd_dokter = dokter.kd_dokter " +
                    "WHERE dpjp_ranap.no_rawat = ?"
                );
                psDPJP.setString(1, noRawat);
                rsDPJP = psDPJP.executeQuery();

                int i = 2;
                while (rsDPJP.next()) {
                    String kdDPJP = rsDPJP.getString("kd_dokter");

                    // Skip if same as main doctor
                    if (kdDPJP.equals(kdDokter)) continue;

                    String dokterFinger = "";
                    try {
                        dokterFinger = Sequel.cariIsi(
                            "SELECT SHA1(sidikjari.sidikjari) FROM sidikjari " +
                            "INNER JOIN pegawai ON pegawai.id = sidikjari.id " +
                            "WHERE pegawai.nik = ?",
                            kdDPJP
                        );
                    } catch (Exception e) {
                        System.out.println("Notif (Finger Dokter): " + e);
                    }

                    String noIjinPraktek = rsDPJP.getString("no_ijn_praktek");
                    String namaDokter = rsDPJP.getString("nm_dokter");
                    String kodeDokter = rsDPJP.getString("kd_dokter");

                    // Handle null finger
                    String fingerID = (dokterFinger == null || dokterFinger.isEmpty()) ? kodeDokter : dokterFinger;
                    String ttdElektronik = "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + 
                                         "\nDitandatangani secara elektronik oleh " + namaDokter + 
                                         "\nID " + fingerID + 
                                         "\n" + (tglKeluar != null && !tglKeluar.isEmpty() ? Valid.SetTgl3(tglKeluar) : "");

                    if (i == 2) {
                        param.put("finger2", ttdElektronik);
                        param.put("namadokter2", namaDokter); 
                        param.put("noijndokter2", noIjinPraktek);
                    } else if (i == 3) {
                        param.put("finger3", ttdElektronik);
                        param.put("namadokter3", namaDokter);
                        param.put("noijndokter3", noIjinPraktek);
                    }

                    i++;
                    if (i > 3) break;
                }
            } catch (Exception e) {
                System.out.println("Notif (DPJP): " + e);
            } finally {
                try {
                    if (rsDPJP != null) rsDPJP.close();
                    if (psDPJP != null) psDPJP.close();
                } catch (Exception e) {
                    System.out.println("Notif : " + e);
                }
            }

            // Add room information
            param.put("ruang", (kdKamar != null ? kdKamar : "") + " " + (nmBangsal != null ? nmBangsal : ""));
            param.put("tanggalkeluar", tglKeluar != null && !tglKeluar.isEmpty() ? Valid.SetTgl3(tglKeluar) : "");
            param.put("jamkeluar", jamKeluar != null ? jamKeluar : "");

            // Generate PDF menggunakan generatePdfToFileWithConnection
            // Karena jasper file punya query internal yang ambil data berdasarkan parameter norawat
            String jasperFile = "report/rptLaporanResumeRanap.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "RESUMERANAP_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFileWithConnection(jasperFile, param, outputPath);

            System.out.println("✓ Resume Rawat Inap PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Resume Rawat Inap: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }

    /**
     * Generate Report SJP
     * COPY PASTE dari form SJP yang sudah ada
     */
    private String generateReportSJPRanap(String noRawat) {
        try {
            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
            
            // Ambil data untuk finger (digital signature)
            // Sesuaikan dengan cara ambil data di form Anda
            String nikDokter = Sequel.cariIsi("select nip from data_sjp where no_rawat=?", noRawat);
            String namaDokter = Sequel.cariIsi(
                "select p.nama from data_sjp dp inner join petugas p on dp.nip=p.nip where dp.no_rawat=?", noRawat);
            String tanggal = Sequel.cariIsi("select tanggal from data_sjp where no_rawat=?", noRawat);
            
            if (!nikDokter.isEmpty()) {
                String finger = Sequel.cariIsi(
                    "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                    nikDokter);
                
                param.put("finger", 
                    "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + 
                    "\nDitandatangani secara elektronik oleh " + namaDokter +
                    "\nID " + (finger.equals("") ? nikDokter : finger) + 
                    "\n" + Valid.SetTgl3(tanggal));
            }
            
            // Query SQL (copy dari form asli)
            String sql = 
                    "SELECT dp.no_rawat, rp.no_rkm_medis, rp.tgl_registrasi, rp.jam_reg, psn.nm_pasien, psn.jk, psn.no_ktp, psn.no_peserta, psn.tgl_lahir, dp.tanggal, " +
                    "concat(psn.alamat, ', ', kelurahan.nm_kel, ', ', kecamatan.nm_kec, ', ', kabupaten.nm_kab, ', ', propinsi.nm_prop) as alamat, " +
                    "dp.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek, dp.nip, petugas.nama, poliklinik.nm_poli, " +
                    "dp.penyebab,dp.pa,dp.jenis_operasi, " +
                    "dp.deskripsi_diagnosa_utama, dp.kd_diagnosa_utama, icd_utama.DESCRIPTION AS icd_utama_description, " +
                    "dp.deskripsi_diagnosa_sekunder1, dp.kd_diagnosa_sekunder1, icd_ds1.DESCRIPTION AS icd_ds1_description, " +
                    "dp.deskripsi_diagnosa_sekunder2, dp.kd_diagnosa_sekunder2, icd_ds2.DESCRIPTION AS icd_ds2_description, " +
                    "dp.deskripsi_diagnosa_sekunder3, dp.kd_diagnosa_sekunder3, icd_ds3.DESCRIPTION AS icd_ds3_description, " +
                    "dp.deskripsi_diagnosa_sekunder4, dp.kd_diagnosa_sekunder4, icd_ds4.DESCRIPTION AS icd_ds4_description, " +
                    "dp.deskripsi_diagnosa_sekunder5, dp.kd_diagnosa_sekunder5, icd_ds5.DESCRIPTION AS icd_ds5_description, " +
                    "dp.deskripsi_diagnosa_sekunder6, dp.kd_diagnosa_sekunder6, icd_ds6.DESCRIPTION AS icd_ds6_description, " +
                    "dp.deskripsi_diagnosa_sekunder7, dp.kd_diagnosa_sekunder7, icd_ds7.DESCRIPTION AS icd_ds7_description, " +
                    "dp.deskripsi_diagnosa_sekunder8, dp.kd_diagnosa_sekunder8, icd_ds8.DESCRIPTION AS icd_ds8_description, " +
                    "dp.deskripsi_diagnosa_sekunder9, dp.kd_diagnosa_sekunder9, icd_ds9.DESCRIPTION AS icd_ds9_description, " +
                    "dp.deskripsi_diagnosa_sekunder10, dp.kd_diagnosa_sekunder10, icd_ds10.DESCRIPTION AS icd_ds10_description, " +
                    "dp.deskripsi_prosedur_utama, dp.kd_prosedur_utama, icd_pu.DESCRIPTION AS icd_pu_description, " +
                    "dp.deskripsi_prosedur_sekunder1, dp.kd_prosedur_sekunder1, icd_ps1.DESCRIPTION AS icd_ps1_description, " +
                    "dp.deskripsi_prosedur_sekunder2, dp.kd_prosedur_sekunder2, icd_ps2.DESCRIPTION AS icd_ps2_description, " +
                    "dp.deskripsi_prosedur_sekunder3, dp.kd_prosedur_sekunder3, icd_ps3.DESCRIPTION AS icd_ps3_description, " +
                    "dp.deskripsi_prosedur_sekunder4, dp.kd_prosedur_sekunder4, icd_ps4.DESCRIPTION AS icd_ps4_description, " +
                    "dp.deskripsi_prosedur_sekunder5, dp.kd_prosedur_sekunder5, icd_ps5.DESCRIPTION AS icd_ps5_description, " +
                    "dp.deskripsi_prosedur_sekunder6, dp.kd_prosedur_sekunder6, icd_ps6.DESCRIPTION AS icd_ps6_description, " +
                    "dp.deskripsi_prosedur_sekunder7, dp.kd_prosedur_sekunder7, icd_ps7.DESCRIPTION AS icd_ps7_description, " +
                    "dp.deskripsi_prosedur_sekunder8, dp.kd_prosedur_sekunder8, icd_ps8.DESCRIPTION AS icd_ps8_description, " +
                    "dp.deskripsi_prosedur_sekunder9, dp.kd_prosedur_sekunder9, icd_ps9.DESCRIPTION AS icd_ps9_description, " +
                    "dp.deskripsi_prosedur_sekunder10, dp.kd_prosedur_sekunder10, icd_ps10.DESCRIPTION AS icd_ps10_description, " +
                    "dp.deskripsi_prosedur_sekunder11, dp.kd_prosedur_sekunder11, icd_ps11.DESCRIPTION AS icd_ps11_description, " +
                    "dp.deskripsi_prosedur_sekunder12, dp.kd_prosedur_sekunder12, icd_ps12.DESCRIPTION AS icd_ps12_description, " +
                    "dp.deskripsi_prosedur_sekunder13, dp.kd_prosedur_sekunder13, icd_ps13.DESCRIPTION AS icd_ps13_description, " +
                    "dp.deskripsi_prosedur_sekunder14, dp.kd_prosedur_sekunder14, icd_ps14.DESCRIPTION AS icd_ps14_description, " +
                    "dp.deskripsi_prosedur_sekunder15, dp.kd_prosedur_sekunder15, icd_ps15.DESCRIPTION AS icd_ps15_description, " +
                    "dp.deskripsi_prosedur_sekunder16, dp.kd_prosedur_sekunder16, icd_ps16.DESCRIPTION AS icd_ps16_description, " +
                    "dp.deskripsi_prosedur_sekunder17, dp.kd_prosedur_sekunder17, icd_ps17.DESCRIPTION AS icd_ps17_description, " +
                    "dp.deskripsi_prosedur_sekunder18, dp.kd_prosedur_sekunder18, icd_ps18.DESCRIPTION AS icd_ps18_description, " +
                    "dp.deskripsi_prosedur_sekunder19, dp.kd_prosedur_sekunder19, icd_ps19.DESCRIPTION AS icd_ps19_description, " +
                    "dp.deskripsi_prosedur_sekunder20, dp.kd_prosedur_sekunder20, icd_ps20.DESCRIPTION AS icd_ps20_description, " +
                    "bridging_sep.klsrawat, " +
                    "ki.kd_kamar, bangsal.nm_bangsal, ki.stts_pulang, ki.tgl_keluar, ki.jam_keluar, " +
                    "DATEDIFF(ki.tgl_keluar, rp.tgl_registrasi) AS lama_rawat " +
                    "FROM data_sjp dp " +
                    "INNER JOIN reg_periksa rp ON dp.no_rawat = rp.no_rawat " +
                    "INNER JOIN pasien psn ON rp.no_rkm_medis = psn.no_rkm_medis " +
                    "INNER JOIN dokter ON dp.kd_dokter = dokter.kd_dokter " +
                    "INNER JOIN petugas ON dp.nip = petugas.nip " +
                    "INNER JOIN poliklinik on rp.kd_poli = poliklinik.kd_poli " +
                    "inner join kelurahan on psn.kd_kel = kelurahan.kd_kel " +
                    "inner join kecamatan on psn.kd_kec = kecamatan.kd_kec " +
                    "inner join kabupaten on psn.kd_kab = kabupaten.kd_kab " +
                    "inner join propinsi on psn.kd_prop = propinsi.kd_prop " +
                    "LEFT JOIN bridging_sep on rp.no_rawat = bridging_sep.no_rawat " +
                    "LEFT JOIN ( " +
                    "    SELECT kamar_inap.no_rawat, kamar_inap.kd_kamar, kamar_inap.stts_pulang, " +
                    "           kamar_inap.tgl_keluar, kamar_inap.jam_keluar " +
                    "    FROM kamar_inap " +
                    "    WHERE (kamar_inap.no_rawat, kamar_inap.tgl_keluar, kamar_inap.jam_keluar) IN ( " +
                    "        SELECT no_rawat, MAX(tgl_keluar), MAX(jam_keluar) " +
                    "        FROM kamar_inap " +
                    "        GROUP BY no_rawat " +
                    "    ) " +
                    ") ki ON rp.no_rawat = ki.no_rawat " +
                    "LEFT JOIN kamar ON ki.kd_kamar = kamar.kd_kamar " +
                    "LEFT JOIN bangsal ON kamar.kd_bangsal = bangsal.kd_bangsal " +
                    "LEFT JOIN icd_idrg icd_utama ON dp.kd_diagnosa_utama = icd_utama.CODE " +
                    "LEFT JOIN icd_idrg icd_ds1 ON dp.kd_diagnosa_sekunder1 = icd_ds1.CODE " +
                    "LEFT JOIN icd_idrg icd_ds2 ON dp.kd_diagnosa_sekunder2 = icd_ds2.CODE " +
                    "LEFT JOIN icd_idrg icd_ds3 ON dp.kd_diagnosa_sekunder3 = icd_ds3.CODE " +
                    "LEFT JOIN icd_idrg icd_ds4 ON dp.kd_diagnosa_sekunder4 = icd_ds4.CODE " +
                    "LEFT JOIN icd_idrg icd_ds5 ON dp.kd_diagnosa_sekunder5 = icd_ds5.CODE " +
                    "LEFT JOIN icd_idrg icd_ds6 ON dp.kd_diagnosa_sekunder6 = icd_ds6.CODE " +
                    "LEFT JOIN icd_idrg icd_ds7 ON dp.kd_diagnosa_sekunder7 = icd_ds7.CODE " +
                    "LEFT JOIN icd_idrg icd_ds8 ON dp.kd_diagnosa_sekunder8 = icd_ds8.CODE " +
                    "LEFT JOIN icd_idrg icd_ds9 ON dp.kd_diagnosa_sekunder9 = icd_ds9.CODE " +
                    "LEFT JOIN icd_idrg icd_ds10 ON dp.kd_diagnosa_sekunder10 = icd_ds10.CODE " +
                    "LEFT JOIN icd_idrg icd_pu ON dp.kd_prosedur_utama = icd_pu.CODE " +
                    "LEFT JOIN icd_idrg icd_ps1 ON dp.kd_prosedur_sekunder1 = icd_ps1.CODE " +
                    "LEFT JOIN icd_idrg icd_ps2 ON dp.kd_prosedur_sekunder2 = icd_ps2.CODE " +
                    "LEFT JOIN icd_idrg icd_ps3 ON dp.kd_prosedur_sekunder3 = icd_ps3.CODE " +
                    "LEFT JOIN icd_idrg icd_ps4 ON dp.kd_prosedur_sekunder4 = icd_ps4.CODE " +
                    "LEFT JOIN icd_idrg icd_ps5 ON dp.kd_prosedur_sekunder5 = icd_ps5.CODE " +
                    "LEFT JOIN icd_idrg icd_ps6 ON dp.kd_prosedur_sekunder6 = icd_ps6.CODE " +
                    "LEFT JOIN icd_idrg icd_ps7 ON dp.kd_prosedur_sekunder7 = icd_ps7.CODE " +
                    "LEFT JOIN icd_idrg icd_ps8 ON dp.kd_prosedur_sekunder8 = icd_ps8.CODE " +
                    "LEFT JOIN icd_idrg icd_ps9 ON dp.kd_prosedur_sekunder9 = icd_ps9.CODE " +
                    "LEFT JOIN icd_idrg icd_ps10 ON dp.kd_prosedur_sekunder10 = icd_ps10.CODE " +
                    "LEFT JOIN icd_idrg icd_ps11 ON dp.kd_prosedur_sekunder11 = icd_ps11.CODE " +
                    "LEFT JOIN icd_idrg icd_ps12 ON dp.kd_prosedur_sekunder12 = icd_ps12.CODE " +
                    "LEFT JOIN icd_idrg icd_ps13 ON dp.kd_prosedur_sekunder13 = icd_ps13.CODE " +
                    "LEFT JOIN icd_idrg icd_ps14 ON dp.kd_prosedur_sekunder14 = icd_ps14.CODE " +
                    "LEFT JOIN icd_idrg icd_ps15 ON dp.kd_prosedur_sekunder15 = icd_ps15.CODE " +
                    "LEFT JOIN icd_idrg icd_ps16 ON dp.kd_prosedur_sekunder16 = icd_ps16.CODE " +
                    "LEFT JOIN icd_idrg icd_ps17 ON dp.kd_prosedur_sekunder17 = icd_ps17.CODE " +
                    "LEFT JOIN icd_idrg icd_ps18 ON dp.kd_prosedur_sekunder18 = icd_ps18.CODE " +
                    "LEFT JOIN icd_idrg icd_ps19 ON dp.kd_prosedur_sekunder19 = icd_ps19.CODE " +
                    "LEFT JOIN icd_idrg icd_ps20 ON dp.kd_prosedur_sekunder20 = icd_ps20.CODE " +
                    "where rp.no_rawat='" + noRawat + "'";
            
            // Generate PDF ke temp folder
            String outputPath = tempFolder + File.separator + "SJPRanap_" + noRawat.replace("/", "_") + ".pdf";
            generatePdfToFile("report/SuratJaminanPelayananRanap.jasper", sql, param, outputPath);
            
            return outputPath;
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate SJPRanap: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    private String generateReportSJPRajal(String noRawat) {
        try {
            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
            
            // Ambil data untuk finger (digital signature)
            // Sesuaikan dengan cara ambil data di form Anda
            String nikDokter = Sequel.cariIsi("select nip from data_sjp where no_rawat=?", noRawat);
            String namaDokter = Sequel.cariIsi(
                "select p.nama from data_sjp dp inner join petugas p on dp.nip=p.nip where dp.no_rawat=?", noRawat);
            String tanggal = Sequel.cariIsi("select tanggal from data_sjp where no_rawat=?", noRawat);
            
            if (!nikDokter.isEmpty()) {
                String finger = Sequel.cariIsi(
                    "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                    nikDokter);
                
                param.put("finger", 
                    "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + 
                    "\nDitandatangani secara elektronik oleh " + namaDokter +
                    "\nID " + (finger.equals("") ? nikDokter : finger) + 
                    "\n" + Valid.SetTgl3(tanggal));
            }
            
            // Query SQL (copy dari form asli)
            String sql = 
                    "SELECT dp.no_rawat, rp.no_rkm_medis, rp.tgl_registrasi, rp.jam_reg, psn.nm_pasien, psn.jk, psn.no_ktp, psn.no_peserta, psn.tgl_lahir, dp.tanggal, " +
                    "concat(psn.alamat, ', ', kelurahan.nm_kel, ', ', kecamatan.nm_kec, ', ', kabupaten.nm_kab, ', ', propinsi.nm_prop) as alamat, " +
                    "dp.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek, dp.nip, petugas.nama, poliklinik.nm_poli, " +
                    "dp.penyebab,dp.pa,dp.jenis_operasi, " +
                    "dp.deskripsi_diagnosa_utama, dp.kd_diagnosa_utama, icd_utama.DESCRIPTION AS icd_utama_description, " +
                    "dp.deskripsi_diagnosa_sekunder1, dp.kd_diagnosa_sekunder1, icd_ds1.DESCRIPTION AS icd_ds1_description, " +
                    "dp.deskripsi_diagnosa_sekunder2, dp.kd_diagnosa_sekunder2, icd_ds2.DESCRIPTION AS icd_ds2_description, " +
                    "dp.deskripsi_diagnosa_sekunder3, dp.kd_diagnosa_sekunder3, icd_ds3.DESCRIPTION AS icd_ds3_description, " +
                    "dp.deskripsi_diagnosa_sekunder4, dp.kd_diagnosa_sekunder4, icd_ds4.DESCRIPTION AS icd_ds4_description, " +                            
                    "dp.deskripsi_diagnosa_sekunder5, dp.kd_diagnosa_sekunder5, icd_ds5.DESCRIPTION AS icd_ds5_description, " +
                    "dp.deskripsi_diagnosa_sekunder6, dp.kd_diagnosa_sekunder6, icd_ds6.DESCRIPTION AS icd_ds6_description, " +
                    "dp.deskripsi_diagnosa_sekunder7, dp.kd_diagnosa_sekunder7, icd_ds7.DESCRIPTION AS icd_ds7_description, " +
                    "dp.deskripsi_diagnosa_sekunder8, dp.kd_diagnosa_sekunder8, icd_ds8.DESCRIPTION AS icd_ds8_description, " +
                    "dp.deskripsi_diagnosa_sekunder9, dp.kd_diagnosa_sekunder9, icd_ds9.DESCRIPTION AS icd_ds9_description, " +
                    "dp.deskripsi_diagnosa_sekunder10, dp.kd_diagnosa_sekunder10, icd_ds10.DESCRIPTION AS icd_ds10_description, " +  
                    "dp.deskripsi_prosedur_utama, dp.kd_prosedur_utama, icd_pu.DESCRIPTION AS icd_pu_description, " +
                    "dp.deskripsi_prosedur_sekunder1, dp.kd_prosedur_sekunder1, icd_ps1.DESCRIPTION AS icd_ps1_description, " +
                    "dp.deskripsi_prosedur_sekunder2, dp.kd_prosedur_sekunder2, icd_ps2.DESCRIPTION AS icd_ps2_description, " +
                    "dp.deskripsi_prosedur_sekunder3, dp.kd_prosedur_sekunder3, icd_ps3.DESCRIPTION AS icd_ps3_description, " +
                    "dp.deskripsi_prosedur_sekunder4, dp.kd_prosedur_sekunder4, icd_ps4.DESCRIPTION AS icd_ps4_description, " +
                    "dp.deskripsi_prosedur_sekunder5, dp.kd_prosedur_sekunder5, icd_ps5.DESCRIPTION AS icd_ps5_description, " +
                    "dp.deskripsi_prosedur_sekunder6, dp.kd_prosedur_sekunder6, icd_ps6.DESCRIPTION AS icd_ps6_description, " +
                    "dp.deskripsi_prosedur_sekunder7, dp.kd_prosedur_sekunder7, icd_ps7.DESCRIPTION AS icd_ps7_description, " +
                    "dp.deskripsi_prosedur_sekunder8, dp.kd_prosedur_sekunder8, icd_ps8.DESCRIPTION AS icd_ps8_description, " +
                    "dp.deskripsi_prosedur_sekunder9, dp.kd_prosedur_sekunder9, icd_ps9.DESCRIPTION AS icd_ps9_description, " +
                    "dp.deskripsi_prosedur_sekunder10, dp.kd_prosedur_sekunder10, icd_ps10.DESCRIPTION AS icd_ps10_description, " +
                    "dp.deskripsi_prosedur_sekunder11, dp.kd_prosedur_sekunder11, icd_ps11.DESCRIPTION AS icd_ps11_description, " +
                    "dp.deskripsi_prosedur_sekunder12, dp.kd_prosedur_sekunder12, icd_ps12.DESCRIPTION AS icd_ps12_description, " +
                    "dp.deskripsi_prosedur_sekunder13, dp.kd_prosedur_sekunder13, icd_ps13.DESCRIPTION AS icd_ps13_description, " +
                    "dp.deskripsi_prosedur_sekunder14, dp.kd_prosedur_sekunder14, icd_ps14.DESCRIPTION AS icd_ps14_description, " +
                    "dp.deskripsi_prosedur_sekunder15, dp.kd_prosedur_sekunder15, icd_ps15.DESCRIPTION AS icd_ps15_description, " +
                    "dp.deskripsi_prosedur_sekunder16, dp.kd_prosedur_sekunder16, icd_ps16.DESCRIPTION AS icd_ps16_description, " +
                    "dp.deskripsi_prosedur_sekunder17, dp.kd_prosedur_sekunder17, icd_ps17.DESCRIPTION AS icd_ps17_description, " +
                    "dp.deskripsi_prosedur_sekunder18, dp.kd_prosedur_sekunder18, icd_ps18.DESCRIPTION AS icd_ps18_description, " +
                    "dp.deskripsi_prosedur_sekunder19, dp.kd_prosedur_sekunder19, icd_ps19.DESCRIPTION AS icd_ps19_description, " +
                    "dp.deskripsi_prosedur_sekunder20, dp.kd_prosedur_sekunder20, icd_ps20.DESCRIPTION AS icd_ps20_description " +
                    "FROM data_sjp dp " +
                    "INNER JOIN reg_periksa rp ON dp.no_rawat = rp.no_rawat " +
                    "INNER JOIN pasien psn ON rp.no_rkm_medis = psn.no_rkm_medis " +
                    "INNER JOIN dokter ON dp.kd_dokter = dokter.kd_dokter " +
                    "INNER JOIN petugas ON dp.nip = petugas.nip " +
                    "INNER JOIN poliklinik on rp.kd_poli = poliklinik.kd_poli " +
                    "inner join kelurahan on psn.kd_kel = kelurahan.kd_kel " +
                    "inner join kecamatan on psn.kd_kec = kecamatan.kd_kec " +
                    "inner join kabupaten on psn.kd_kab = kabupaten.kd_kab " +
                    "inner join propinsi on psn.kd_prop = propinsi.kd_prop " +
                    "LEFT JOIN icd_idrg icd_utama ON dp.kd_diagnosa_utama = icd_utama.CODE " +
                    "LEFT JOIN icd_idrg icd_ds1 ON dp.kd_diagnosa_sekunder1 = icd_ds1.CODE " +
                    "LEFT JOIN icd_idrg icd_ds2 ON dp.kd_diagnosa_sekunder2 = icd_ds2.CODE " +
                    "LEFT JOIN icd_idrg icd_ds3 ON dp.kd_diagnosa_sekunder3 = icd_ds3.CODE " +
                    "LEFT JOIN icd_idrg icd_ds4 ON dp.kd_diagnosa_sekunder4 = icd_ds4.CODE " +  
                    "LEFT JOIN icd_idrg icd_ds5 ON dp.kd_diagnosa_sekunder5 = icd_ds5.CODE " +
                    "LEFT JOIN icd_idrg icd_ds6 ON dp.kd_diagnosa_sekunder6 = icd_ds6.CODE " +
                    "LEFT JOIN icd_idrg icd_ds7 ON dp.kd_diagnosa_sekunder7 = icd_ds7.CODE " +
                    "LEFT JOIN icd_idrg icd_ds8 ON dp.kd_diagnosa_sekunder8 = icd_ds8.CODE " +
                    "LEFT JOIN icd_idrg icd_ds9 ON dp.kd_diagnosa_sekunder9 = icd_ds9.CODE " +
                    "LEFT JOIN icd_idrg icd_ds10 ON dp.kd_diagnosa_sekunder10 = icd_ds10.CODE " +
                    "LEFT JOIN icd_idrg icd_pu ON dp.kd_prosedur_utama = icd_pu.CODE " +
                    "LEFT JOIN icd_idrg icd_ps1 ON dp.kd_prosedur_sekunder1 = icd_ps1.CODE " +
                    "LEFT JOIN icd_idrg icd_ps2 ON dp.kd_prosedur_sekunder2 = icd_ps2.CODE " +
                    "LEFT JOIN icd_idrg icd_ps3 ON dp.kd_prosedur_sekunder3 = icd_ps3.CODE " +
                    "LEFT JOIN icd_idrg icd_ps4 ON dp.kd_prosedur_sekunder4 = icd_ps4.CODE " +
                    "LEFT JOIN icd_idrg icd_ps5 ON dp.kd_prosedur_sekunder5 = icd_ps5.CODE " +
                    "LEFT JOIN icd_idrg icd_ps6 ON dp.kd_prosedur_sekunder6 = icd_ps6.CODE " +
                    "LEFT JOIN icd_idrg icd_ps7 ON dp.kd_prosedur_sekunder7 = icd_ps7.CODE " +
                    "LEFT JOIN icd_idrg icd_ps8 ON dp.kd_prosedur_sekunder8 = icd_ps8.CODE " +
                    "LEFT JOIN icd_idrg icd_ps9 ON dp.kd_prosedur_sekunder9 = icd_ps9.CODE " +
                    "LEFT JOIN icd_idrg icd_ps10 ON dp.kd_prosedur_sekunder10 = icd_ps10.CODE " +
                    "LEFT JOIN icd_idrg icd_ps11 ON dp.kd_prosedur_sekunder11 = icd_ps11.CODE " +
                    "LEFT JOIN icd_idrg icd_ps12 ON dp.kd_prosedur_sekunder12 = icd_ps12.CODE " +
                    "LEFT JOIN icd_idrg icd_ps13 ON dp.kd_prosedur_sekunder13 = icd_ps13.CODE " +
                    "LEFT JOIN icd_idrg icd_ps14 ON dp.kd_prosedur_sekunder14 = icd_ps14.CODE " +
                    "LEFT JOIN icd_idrg icd_ps15 ON dp.kd_prosedur_sekunder15 = icd_ps15.CODE " +
                    "LEFT JOIN icd_idrg icd_ps16 ON dp.kd_prosedur_sekunder16 = icd_ps16.CODE " +
                    "LEFT JOIN icd_idrg icd_ps17 ON dp.kd_prosedur_sekunder17 = icd_ps17.CODE " +
                    "LEFT JOIN icd_idrg icd_ps18 ON dp.kd_prosedur_sekunder18 = icd_ps18.CODE " +
                    "LEFT JOIN icd_idrg icd_ps19 ON dp.kd_prosedur_sekunder19 = icd_ps19.CODE " +
                    "LEFT JOIN icd_idrg icd_ps20 ON dp.kd_prosedur_sekunder20 = icd_ps20.CODE " +
                    "where rp.no_rawat='" + noRawat + "'";
            
            // Generate PDF ke temp folder
            String outputPath = tempFolder + File.separator + "SJPRajal_" + noRawat.replace("/", "_") + ".pdf";
            generatePdfToFile("report/SuratJaminanPelayananRajal.jasper", sql, param, outputPath);
            
            return outputPath;
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate SJPRajal: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Generate Report SEP (menggunakan cara form SEP normal)
    */
    private String generateReportSEP(String noRawat) {
        try {
            // Ambil data dari textbox
            String noSEP = TNoSEP.getText().trim();
            String status = TStatus.getText().trim();

            // Validasi No SEP
            if (noSEP == null || noSEP.isEmpty() || noSEP.equals("-")) {
                JOptionPane.showMessageDialog(null, 
                    "No SEP tidak tersedia untuk No. Rawat: " + noRawat + "\n" +
                    "Report SEP hanya untuk pasien dengan SEP BPJS.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            System.out.println("Generating SEP Report for: " + noSEP);

            // Setup parameter (sama seperti form SEP normal)
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("prb", Sequel.cariIsi("select bpjs_prb.prb from bpjs_prb where bpjs_prb.no_sep=?", noSEP));
            param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
            param.put("parameter", noSEP);  // Ini yang dipakai oleh jasper untuk WHERE clause

            // Tentukan jasper file berdasarkan status
            String jasperFile;
            if (status.equalsIgnoreCase("Ralan")) {
                jasperFile = "report/rptBridgingSEP2.jasper";  // Rawat Jalan
            } else {
                jasperFile = "report/rptBridgingSEP.jasper";   // Rawat Inap
            }

            // ===== PENTING: Generate PDF dengan koneksi database =====
            // Jasper report SEP butuh koneksi untuk query internal
            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "SEP_" + noSEP.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFileWithConnection(jasperFile, param, outputPath);
            // ==========================================================

            System.out.println("✓ SEP PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate SEP: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Generate Report Hasil SPRI (Surat Perintah Rawat Inap)
    */
    private String generateReportHasilSPRI(String noRawat) {
        try {
            // Cek apakah ada data SPRI untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select bridging_surat_pri_bpjs.no_rawat, bridging_surat_pri_bpjs.no_kartu, " +
                "bridging_surat_pri_bpjs.no_surat, bridging_surat_pri_bpjs.tgl_surat, " +
                "bridging_surat_pri_bpjs.kd_dokter_bpjs, bridging_surat_pri_bpjs.nm_dokter_bpjs, " +
                "bridging_surat_pri_bpjs.kd_poli_bpjs, bridging_surat_pri_bpjs.nm_poli_bpjs " +
                "from bridging_surat_pri_bpjs " +
                "where bridging_surat_pri_bpjs.no_rawat=? " +
                "order by bridging_surat_pri_bpjs.tgl_surat desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data hasil SPRI tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String noSurat = rs.getString("no_surat");
            String tglSurat = rs.getString("tgl_surat");
            String kdDokter = rs.getString("kd_dokter_bpjs");
            String nmDokter = rs.getString("nm_dokter_bpjs");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo",Sequel.cariGambar("select gambar.bpjs from gambar")); 
            param.put("parameter", noRawat);

            // Digital signature - Dokter
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokter
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokter +
                "\nID " + (finger.equals("") ? kdDokter : finger) +
                "\n" + Valid.SetTgl3(tglSurat)
            );

            // Query SQL untuk jasper report
            String sql = 
                "select bridging_surat_pri_bpjs.no_rawat, bridging_surat_pri_bpjs.no_kartu, " +
                "reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.tgl_lahir, pasien.tmp_lahir, " +
                "pasien.jk, bridging_surat_pri_bpjs.diagnosa, bridging_surat_pri_bpjs.tgl_surat, " +
                "bridging_surat_pri_bpjs.no_surat, bridging_surat_pri_bpjs.tgl_rencana, " +
                "bridging_surat_pri_bpjs.kd_dokter_bpjs, bridging_surat_pri_bpjs.nm_dokter_bpjs, " +
                "bridging_surat_pri_bpjs.kd_poli_bpjs, bridging_surat_pri_bpjs.nm_poli_bpjs " +
                "from reg_periksa " +
                "inner join bridging_surat_pri_bpjs on bridging_surat_pri_bpjs.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "where bridging_surat_pri_bpjs.no_rawat = '" + noRawat + "'";

            // Generate PDF dengan query SQL
            String jasperFile = "report/rptBridgingSuratPRI2.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "HASILSPRI_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Hasil SPRI PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Hasil SPRI: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }          
    
    /**
    * Generate Report Lembar E-Klaim dari INACBGs
    */
    private String generateReportLembarEklaim(String noRawat) {
        try {
            // ===== UBAH: Ambil No SEP dari textbox TNoSEP =====
            String noSEP = TNoSEP.getText().trim();
            // ==================================================

            // Validasi No SEP
            if (noSEP == null || noSEP.isEmpty() || noSEP.equals("-")) {
                JOptionPane.showMessageDialog(null, 
                    "No SEP tidak tersedia untuk No. Rawat: " + noRawat + "\n" +
                    "Pastikan data SEP sudah diisi.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Request ke API INACBGs
            String requestJson = "{\n"
                    + " \"metadata\": {\n"
                    + "   \"method\": \"claim_print\"\n"
                    + " },\n"
                    + " \"data\": {\n"
                    + "   \"nomor_sep\": \"" + noSEP + "\"\n"
                    + " }\n"
                    + "}";

            JSONObject response = inacbg.request(requestJson);

            // Validasi response
            if (!response.has("data")) {
                System.err.println("Response tidak memiliki field 'data': " + response);
                JOptionPane.showMessageDialog(null, 
                    "Gagal mendapatkan data E-Klaim dari server\n" +
                    "No. SEP: " + noSEP, 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            // Decode Base64 dan simpan ke temp folder
            String data = response.getString("data");
            byte[] decodedBytes = Base64.getDecoder().decode(data);

            // ===== UBAH: Gunakan timestamp untuk unique filename =====
            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "EKLAIM_" + noSEP.replace("/", "_") + "_" + timestamp + ".pdf";
            // =========================================================

            Path path = Paths.get(outputPath);

            // Hapus file lama jika ada (seharusnya tidak perlu karena unique timestamp)
            Files.deleteIfExists(path);

            // Tulis file baru
            Files.write(path, decodedBytes);

            System.out.println("✓ E-Klaim PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate E-Klaim: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Generate Report Hasil Surat Permintaan Rawat Inap
    */
    private String generateReportHasilSuratPermintaanRanap(String noRawat) {
        try {

            // Cek apakah ada data Surat Permintaan Rawat Inap untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select permintaan_ranap.no_rawat, permintaan_ranap.tanggal, " +
                "permintaan_ranap.diagnosa, permintaan_ranap.catatan, " +
                "reg_periksa.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek " +
                "from permintaan_ranap " +
                "inner join reg_periksa on permintaan_ranap.no_rawat = reg_periksa.no_rawat " +
                "inner join dokter on reg_periksa.kd_dokter = dokter.kd_dokter " +
                "where permintaan_ranap.no_rawat = ? " +
                "order by permintaan_ranap.tanggal desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data Surat Permintaan Rawat Inap tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String tanggal = rs.getString("tanggal");
            String kdDokter = rs.getString("kd_dokter");
            String nmDokter = rs.getString("nm_dokter");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature - Dokter
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokter
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokter +
                "\nID " + (finger.equals("") ? kdDokter : finger) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // Query SQL untuk jasper report
            String sql = 
                "select permintaan_ranap.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, " +
                "pasien.jk, reg_periksa.umurdaftar, reg_periksa.sttsumur, pasien.no_tlp, " +
                "penjab.png_jawab, poliklinik.nm_poli, dokter.nm_dokter, dokter.no_ijn_praktek, " +
                "permintaan_ranap.tanggal, permintaan_ranap.kd_kamar, kamar.kd_bangsal, " +
                "bangsal.nm_bangsal, kamar.trf_kamar, permintaan_ranap.diagnosa, " +
                "permintaan_ranap.catatan, reg_periksa.kd_dokter " +
                "from permintaan_ranap " +
                "inner join reg_periksa on permintaan_ranap.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join penjab on reg_periksa.kd_pj = penjab.kd_pj " +
                "inner join dokter on reg_periksa.kd_dokter = dokter.kd_dokter " +
                "inner join poliklinik on reg_periksa.kd_poli = poliklinik.kd_poli " +
                "inner join kamar on permintaan_ranap.kd_kamar = kamar.kd_kamar " +
                "inner join bangsal on kamar.kd_bangsal = bangsal.kd_bangsal " +
                "where reg_periksa.no_rawat = '" + noRawat + "'";

            // Generate PDF dengan query SQL
            String jasperFile = "report/rptSuratPermintaanRawatInap.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "SURATRANAP_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Surat Permintaan Rawat Inap PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Surat Permintaan Rawat Inap: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    /**
    * Generate Report Hasil Lab (Laboratorium PK)
    * Support multiple hasil lab per pasien
    */
    private List<String> generatedHasilLabFiles = new ArrayList<>(); // Class variable untuk menyimpan semua file

    private String generateReportHasilLab(String noRawat) {
        generatedHasilLabFiles.clear(); // Reset list
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            // Ambil semua hasil lab berdasarkan no_rawat (bisa lebih dari 1)
            ps = koneksi.prepareStatement(
                "select periksa_lab.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.umur, pasien.tmp_lahir, petugas.nama, " +
                "DATE_FORMAT(periksa_lab.tgl_periksa,'%d-%m-%Y') as tgl_periksa, periksa_lab.jam, periksa_lab.nip, " +
                "periksa_lab.dokter_perujuk, periksa_lab.kd_dokter, concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) as alamat, " +
                "dokter.nm_dokter, DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') as lahir, " +
                "periksa_lab.tgl_periksa as tgl_raw, periksa_lab.jam as jam_raw " +
                "from periksa_lab inner join reg_periksa inner join pasien inner join petugas inner join dokter inner join kelurahan inner join kecamatan inner join kabupaten " +
                "on periksa_lab.no_rawat=reg_periksa.no_rawat and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and periksa_lab.nip=petugas.nip and periksa_lab.kd_dokter=dokter.kd_dokter " +
                "and pasien.kd_kel=kelurahan.kd_kel and pasien.kd_kec=kecamatan.kd_kec and pasien.kd_kab=kabupaten.kd_kab " +
                "where periksa_lab.kategori='PK' and periksa_lab.no_rawat=? " +
                "group by concat(periksa_lab.no_rawat, periksa_lab.tgl_periksa, periksa_lab.jam) " +
                "order by periksa_lab.tgl_periksa desc, periksa_lab.jam desc"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            // Simpan semua data hasil lab dalam list
            List<Map<String, String>> hasilLabList = new ArrayList<>();
            while (rs.next()) {
                Map<String, String> data = new HashMap<>();
                data.put("no_rawat", rs.getString("no_rawat"));
                data.put("no_rkm_medis", rs.getString("no_rkm_medis"));
                data.put("nm_pasien", rs.getString("nm_pasien"));
                data.put("jk", rs.getString("jk"));
                data.put("umur", rs.getString("umur"));
                data.put("tmp_lahir", rs.getString("tmp_lahir"));
                data.put("nama_petugas", rs.getString("nama"));
                data.put("tgl_periksa", rs.getString("tgl_periksa"));
                data.put("jam", rs.getString("jam"));
                data.put("nip", rs.getString("nip"));
                data.put("dokter_perujuk", rs.getString("dokter_perujuk"));
                data.put("kd_dokter", rs.getString("kd_dokter"));
                data.put("alamat", rs.getString("alamat"));
                data.put("nm_dokter", rs.getString("nm_dokter"));
                data.put("lahir", rs.getString("lahir"));
                data.put("tgl_raw", rs.getString("tgl_raw"));
                data.put("jam_raw", rs.getString("jam_raw"));
                hasilLabList.add(data);
            }

            if (hasilLabList.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Data hasil laboratorium tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            System.out.println("\n=== GENERATE HASIL LABORATORIUM ===");
            System.out.println("No. Rawat: " + noRawat);
            System.out.println("Ditemukan " + hasilLabList.size() + " hasil laboratorium:");

            // Generate PDF untuk setiap hasil lab
            int counter = 1;
            int successCount = 0;

            for (Map<String, String> data : hasilLabList) {
                String tglPeriksa = data.get("tgl_periksa");
                String jam = data.get("jam");

                System.out.println("\n[" + counter + "/" + hasilLabList.size() + "] " +
                                 "Tanggal: " + tglPeriksa + ", Jam: " + jam);

                String pdfPath = generateSingleHasilLab(data);
                if (pdfPath != null) {
                    generatedHasilLabFiles.add(pdfPath);
                    successCount++;
                    System.out.println("  ✓ Berhasil: " + new File(pdfPath).getName());
                } else {
                    System.out.println("  ✗ Gagal generate");
                }
                counter++;
            }

            if (generatedHasilLabFiles.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Gagal generate semua hasil laboratorium", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            System.out.println("\n✓✓✓ SUMMARY ✓✓✓");
            System.out.println("Berhasil generate: " + successCount + "/" + hasilLabList.size() + " file");
            System.out.println("Total file: " + generatedHasilLabFiles.size());
            System.out.println("=====================================\n");

            // Return path pertama sebagai indikator sukses
            return generatedHasilLabFiles.get(0);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Hasil Lab: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    /**
     * Generate single hasil lab untuk 1 tanggal dan jam tertentu
     */
    private String generateSingleHasilLab(Map<String, String> data) {
        PreparedStatement ps2 = null;
        PreparedStatement ps3 = null;
        PreparedStatement ps5 = null;
        PreparedStatement pspermintaan = null;
        ResultSet rs2 = null;
        ResultSet rs3 = null;
        ResultSet rs5 = null;
        ResultSet rspermintaan = null;

        try {
            String noRawat = data.get("no_rawat");
            String tglRaw = data.get("tgl_raw");
            String jamRaw = data.get("jam_raw");

            // Cari data kamar/poli pada saat pemeriksaan lab dilakukan
            // Cek apakah pasien sedang rawat inap pada tanggal dan jam lab tersebut
            PreparedStatement psKamar = null;
            ResultSet rsKamar = null;
            String kamar = "";

            try {
                psKamar = koneksi.prepareStatement(
                    "select kamar_inap.kd_kamar " +
                    "from kamar_inap " +
                    "where kamar_inap.no_rawat=? " +
                    "and concat(kamar_inap.tgl_masuk, ' ', kamar_inap.jam_masuk) <= concat(?, ' ', ?) " +
                    "and (concat(kamar_inap.tgl_keluar, ' ', kamar_inap.jam_keluar) >= concat(?, ' ', ?) " +
                    "     or kamar_inap.tgl_keluar is null or kamar_inap.tgl_keluar = '0000-00-00') " +
                    "order by kamar_inap.tgl_masuk desc, kamar_inap.jam_masuk desc limit 1"
                );
                psKamar.setString(1, noRawat);
                psKamar.setString(2, tglRaw);
                psKamar.setString(3, jamRaw);
                psKamar.setString(4, tglRaw);
                psKamar.setString(5, jamRaw);
                rsKamar = psKamar.executeQuery();

                if (rsKamar.next()) {
                    kamar = rsKamar.getString("kd_kamar");
                }
            } finally {
                if (rsKamar != null) rsKamar.close();
                if (psKamar != null) psKamar.close();
            }

            String namakamar;
            String labelKamar;

            if (kamar != null && !kamar.isEmpty()) {
                // Pasien rawat inap pada saat lab dilakukan
                namakamar = kamar + ", " + Sequel.cariIsi(
                    "select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal " +
                    "where kamar.kd_kamar=?", kamar
                );
                labelKamar = "Kamar";
            } else {
                // Pasien rawat jalan pada saat lab dilakukan
                labelKamar = "Poli";
                namakamar = Sequel.cariIsi(
                    "select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli " +
                    "where reg_periksa.no_rawat=?", noRawat
                );
            }

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("noperiksa", noRawat);
            param.put("norm", data.get("no_rkm_medis"));
            param.put("namapasien", data.get("nm_pasien"));
            param.put("jkel", data.get("jk"));
            param.put("umur", data.get("umur"));
            param.put("tempat", data.get("tmp_lahir"));
            param.put("tgllahir", data.get("lahir"));
            param.put("sipd", Sequel.cariIsi("select dokter.no_ijn_praktek from dokter where dokter.nm_dokter=?", data.get("nm_dokter")));
            param.put("pengirim", Sequel.cariIsi("select dokter.nm_dokter from dokter where dokter.kd_dokter=?", data.get("dokter_perujuk")));
            param.put("tanggal", data.get("tgl_periksa"));
            param.put("penjab", data.get("nm_dokter"));
            param.put("petugas", data.get("nama_petugas"));
            param.put("jam", data.get("jam"));
            param.put("alamat", data.get("alamat"));
            param.put("kamar", labelKamar);
            param.put("namakamar", namakamar);

            // Digital signature - Dokter
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                data.get("kd_dokter")
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + data.get("nm_dokter") +
                "\nID " + (finger.equals("") ? data.get("kd_dokter") : finger) +
                "\n" + data.get("tgl_periksa")
            );

            // Digital signature - Petugas
            finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                data.get("nip")
            );
            param.put("finger2", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + data.get("nama_petugas") +
                "\nID " + (finger.equals("") ? data.get("nip") : finger) +
                "\n" + data.get("tgl_periksa")
            );

            // Ambil kesan dan saran
            String kesan = "";
            String saran = "";
            ps5 = koneksi.prepareStatement(
                "select saran, kesan from saran_kesan_lab where no_rawat=? and tgl_periksa=? and jam=?"
            );
            try {
                ps5.setString(1, noRawat);
                ps5.setString(2, tglRaw);
                ps5.setString(3, jamRaw);
                rs5 = ps5.executeQuery();
                if (rs5.next()) {
                    kesan = rs5.getString("kesan");
                    saran = rs5.getString("saran");
                }
            } finally {
                if (rs5 != null) rs5.close();
                if (ps5 != null) ps5.close();
            }

            param.put("kesan", kesan);
            param.put("saran", saran);
            param.put("kritis", bridging.PelaporanKritisLab.teksCetak(noRawat, tglRaw));

            // Clear dan isi temporary_lab
            Sequel.queryu("delete from temporary_lab");

            ps2 = koneksi.prepareStatement(
                "select jns_perawatan_lab.kd_jenis_prw, jns_perawatan_lab.nm_perawatan, periksa_lab.biaya " +
                "from periksa_lab inner join jns_perawatan_lab on periksa_lab.kd_jenis_prw=jns_perawatan_lab.kd_jenis_prw " +
                "where periksa_lab.kategori='PK' and periksa_lab.no_rawat=? and periksa_lab.tgl_periksa=? and periksa_lab.jam=?"
            );

            try {
                ps2.setString(1, noRawat);
                ps2.setString(2, tglRaw);
                ps2.setString(3, jamRaw);
                rs2 = ps2.executeQuery();

                int i = 0;
                while (rs2.next()) {
                    // Insert header pemeriksaan
                    Sequel.menyimpan("temporary_lab", 
                        "'" + i + "','" + rs2.getString("nm_perawatan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", 
                        "Data User"
                    );
                    i++;

                    // Insert detail pemeriksaan
                    ps3 = koneksi.prepareStatement(
                        "select template_laboratorium.Pemeriksaan, detail_periksa_lab.nilai, template_laboratorium.satuan, " +
                        "detail_periksa_lab.nilai_rujukan, detail_periksa_lab.biaya_item, detail_periksa_lab.keterangan, detail_periksa_lab.kd_jenis_prw " +
                        "from detail_periksa_lab inner join template_laboratorium on detail_periksa_lab.id_template=template_laboratorium.id_template " +
                        "where detail_periksa_lab.no_rawat=? and detail_periksa_lab.kd_jenis_prw=? and detail_periksa_lab.tgl_periksa=? and detail_periksa_lab.jam=? " +
                        "order by template_laboratorium.urut"
                    );

                    try {
                        ps3.setString(1, noRawat);
                        ps3.setString(2, rs2.getString("kd_jenis_prw"));
                        ps3.setString(3, tglRaw);
                        ps3.setString(4, jamRaw);
                        rs3 = ps3.executeQuery();

                        while (rs3.next()) {
                            Sequel.menyimpan("temporary_lab", 
                                "'" + i + "','  " + rs3.getString("Pemeriksaan") + "','" + 
                                rs3.getString("nilai").replaceAll("'", "`") + "','" + 
                                rs3.getString("satuan") + "','" + 
                                rs3.getString("nilai_rujukan") + "','" + 
                                rs3.getString("keterangan") + "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','',''", 
                                "Data User"
                            );
                            i++;
                        }
                    } finally {
                        if (rs3 != null) rs3.close();
                        if (ps3 != null) ps3.close();
                    }
                }
            } finally {
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
            }

            // Parameter RS
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Cek data permintaan lab (semua hasil lab pasti ada permintaannya)
            pspermintaan = koneksi.prepareStatement(
                "select noorder, DATE_FORMAT(tgl_permintaan,'%d-%m-%Y') as tgl_permintaan, jam_permintaan " +
                "from permintaan_lab where no_rawat=? and tgl_hasil=? and jam_hasil=?"
            );

            try {
                pspermintaan.setString(1, noRawat);
                pspermintaan.setString(2, tglRaw);
                pspermintaan.setString(3, jamRaw);
                rspermintaan = pspermintaan.executeQuery();

                if (rspermintaan.next()) {
                    param.put("nopermintaan", rspermintaan.getString("noorder"));
                    param.put("tanggalpermintaan", rspermintaan.getString("tgl_permintaan"));
                    param.put("jampermintaan", rspermintaan.getString("jam_permintaan"));
                } else {
                    // Jika tidak ada data permintaan, set nilai default
                    param.put("nopermintaan", "-");
                    param.put("tanggalpermintaan", "-");
                    param.put("jampermintaan", "-");
                }
            } finally {
                if (rspermintaan != null) rspermintaan.close();
                if (pspermintaan != null) pspermintaan.close();
            }

            // Selalu gunakan jasper dengan permintaan
            String jasperFile = "report/rptPeriksaLab9Permintaan.jasper";

            // Generate PDF dengan nama file unik per tanggal dan jam
            String timestamp = String.valueOf(System.currentTimeMillis());
            String tglFormat = tglRaw.replace("-", "");
            String jamFormat = jamRaw.replace(":", "");

            String outputPath = tempFolder + File.separator + 
                               "HASILLAB_" + noRawat.replace("/", "_") + 
                               "_" + tglFormat + "_" + jamFormat + "_" + timestamp + ".pdf";

            generatePdfToFileWithConnection(jasperFile, param, outputPath);

            return outputPath;

        } catch (Exception e) {
            System.err.println("Error generateSingleHasilLab: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Method untuk mendapatkan semua file hasil lab yang telah di-generate
     */
    public List<String> getGeneratedHasilLabFiles() {
        return new ArrayList<>(generatedHasilLabFiles);
    }

    /**
    * Generate Report Hasil Radiologi
    * Support multiple hasil radiologi per pasien
    */
    private List<String> generatedHasilRadiologiFiles = new ArrayList<>(); // Class variable untuk menyimpan semua file

    private String generateReportHasilRadiologi(String noRawat) {
        generatedHasilRadiologiFiles.clear(); // Reset list
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            // Ambil semua hasil radiologi berdasarkan no_rawat (bisa lebih dari 1)
            ps = koneksi.prepareStatement(
                "select periksa_radiologi.no_rawat, periksa_radiologi.tgl_periksa, periksa_radiologi.jam, " +
                "periksa_radiologi.kd_dokter, periksa_radiologi.nip, hasil_radiologi.hasil " +
                "from periksa_radiologi " +
                "left join hasil_radiologi on periksa_radiologi.no_rawat=hasil_radiologi.no_rawat " +
                "and periksa_radiologi.tgl_periksa=hasil_radiologi.tgl_periksa " +
                "and periksa_radiologi.jam=hasil_radiologi.jam " +
                "where periksa_radiologi.no_rawat=? " +
                "group by periksa_radiologi.tgl_periksa, periksa_radiologi.jam " +
                "order by periksa_radiologi.tgl_periksa desc, periksa_radiologi.jam desc"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            // Simpan semua data hasil radiologi dalam list
            List<Map<String, String>> hasilRadiologiList = new ArrayList<>();
            while (rs.next()) {
                Map<String, String> data = new HashMap<>();
                data.put("no_rawat", rs.getString("no_rawat"));
                data.put("tgl_periksa", rs.getString("tgl_periksa"));
                data.put("jam", rs.getString("jam"));
                data.put("kd_dokter", rs.getString("kd_dokter"));
                data.put("nip", rs.getString("nip"));
                data.put("hasil", rs.getString("hasil") != null ? rs.getString("hasil") : "");
                hasilRadiologiList.add(data);
            }

            if (hasilRadiologiList.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Data hasil radiologi tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            System.out.println("\n=== GENERATE HASIL RADIOLOGI ===");
            System.out.println("No. Rawat: " + noRawat);
            System.out.println("Ditemukan " + hasilRadiologiList.size() + " hasil radiologi:");

            // Generate PDF untuk setiap hasil radiologi
            int counter = 1;
            int successCount = 0;

            for (Map<String, String> data : hasilRadiologiList) {
                String tglPeriksa = data.get("tgl_periksa");
                String jam = data.get("jam");

                System.out.println("\n[" + counter + "/" + hasilRadiologiList.size() + "] " +
                                 "Tanggal: " + tglPeriksa + ", Jam: " + jam);

                String pdfPath = generateSingleHasilRadiologi(data);
                if (pdfPath != null) {
                    generatedHasilRadiologiFiles.add(pdfPath);
                    successCount++;
                    System.out.println("  ✓ Berhasil: " + new File(pdfPath).getName());
                } else {
                    System.out.println("  ✗ Gagal generate");
                }
                counter++;
            }

            if (generatedHasilRadiologiFiles.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Gagal generate semua hasil radiologi", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            System.out.println("\n✓✓✓ SUMMARY ✓✓✓");
            System.out.println("Berhasil generate: " + successCount + "/" + hasilRadiologiList.size() + " file");
            System.out.println("Total file: " + generatedHasilRadiologiFiles.size());
            System.out.println("=====================================\n");

            // Return path pertama sebagai indikator sukses
            return generatedHasilRadiologiFiles.get(0);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Hasil Radiologi: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }

    /**
     * Generate single hasil radiologi untuk 1 tanggal dan jam tertentu
     */
    private String generateSingleHasilRadiologi(Map<String, String> data) {
        PreparedStatement ps2 = null;
        PreparedStatement ps3 = null;
        ResultSet rs2 = null;
        ResultSet rs3 = null;

        try {
            String noRawat = data.get("no_rawat");
            String tglPeriksa = data.get("tgl_periksa");
            String jamPeriksa = data.get("jam");
            String kdDokter = data.get("kd_dokter");
            String nip = data.get("nip");
            String hasilPeriksa = data.get("hasil");

            // Ambil data pemeriksaan radiologi
            String pemeriksaan = "";
            ps2 = koneksi.prepareStatement(
                "select jns_perawatan_radiologi.kd_jenis_prw, jns_perawatan_radiologi.nm_perawatan, periksa_radiologi.biaya, " +
                "periksa_radiologi.kd_dokter, periksa_radiologi.nip, periksa_radiologi.proyeksi, periksa_radiologi.kV, " +
                "periksa_radiologi.mAS, periksa_radiologi.FFD, periksa_radiologi.BSF, periksa_radiologi.inak, " +
                "periksa_radiologi.jml_penyinaran, periksa_radiologi.dosis " +
                "from periksa_radiologi inner join jns_perawatan_radiologi " +
                "on periksa_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw " +
                "where periksa_radiologi.no_rawat=? and periksa_radiologi.tgl_periksa=? and periksa_radiologi.jam=?"
            );

            try {
                ps2.setString(1, noRawat);
                ps2.setString(2, tglPeriksa);
                ps2.setString(3, jamPeriksa);
                rs2 = ps2.executeQuery();

                while (rs2.next()) {
                    pemeriksaan = rs2.getString("nm_perawatan") + ", " + pemeriksaan;
                }
            } finally {
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
            }

            // Remove trailing comma and space
            if (pemeriksaan.endsWith(", ")) {
                pemeriksaan = pemeriksaan.substring(0, pemeriksaan.length() - 2);
            }

            // Ambil data pasien
            String noRM = Sequel.cariIsi("select reg_periksa.no_rkm_medis from reg_periksa where reg_periksa.no_rawat=?", noRawat);
            String jk = Sequel.cariIsi("select pasien.jk from pasien where pasien.no_rkm_medis=?", noRM);
            String umur = Sequel.cariIsi("select pasien.umur from pasien where pasien.no_rkm_medis=?", noRM);
            String alamat = Sequel.cariIsi(
                "select concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) as alamat " +
                "from pasien inner join kelurahan inner join kecamatan inner join kabupaten " +
                "on pasien.kd_kel=kelurahan.kd_kel and pasien.kd_kec=kecamatan.kd_kec and pasien.kd_kab=kabupaten.kd_kab " +
                "where no_rkm_medis=?", noRM
            );

            // Cari data kamar/poli pada saat pemeriksaan radiologi dilakukan
            // Cek apakah pasien sedang rawat inap pada tanggal dan jam radiologi tersebut
            PreparedStatement psKamar = null;
            ResultSet rsKamar = null;
            String kamar = "";

            try {
                psKamar = koneksi.prepareStatement(
                    "select kamar_inap.kd_kamar " +
                    "from kamar_inap " +
                    "where kamar_inap.no_rawat=? " +
                    "and concat(kamar_inap.tgl_masuk, ' ', kamar_inap.jam_masuk) <= concat(?, ' ', ?) " +
                    "and (concat(kamar_inap.tgl_keluar, ' ', kamar_inap.jam_keluar) >= concat(?, ' ', ?) " +
                    "     or kamar_inap.tgl_keluar is null or kamar_inap.tgl_keluar = '0000-00-00') " +
                    "order by kamar_inap.tgl_masuk desc, kamar_inap.jam_masuk desc limit 1"
                );
                psKamar.setString(1, noRawat);
                psKamar.setString(2, tglPeriksa);
                psKamar.setString(3, jamPeriksa);
                psKamar.setString(4, tglPeriksa);
                psKamar.setString(5, jamPeriksa);
                rsKamar = psKamar.executeQuery();

                if (rsKamar.next()) {
                    kamar = rsKamar.getString("kd_kamar");
                }
            } finally {
                if (rsKamar != null) rsKamar.close();
                if (psKamar != null) psKamar.close();
            }

            String namakamar;
            String labelKamar;

            if (kamar != null && !kamar.isEmpty()) {
                // Pasien rawat inap pada saat radiologi dilakukan
                namakamar = kamar + ", " + Sequel.cariIsi(
                    "select bangsal.nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal " +
                    "where kamar.kd_kamar=?", kamar
                );
                labelKamar = "Kamar";
            } else {
                // Pasien rawat jalan pada saat radiologi dilakukan
                labelKamar = "Poli";
                namakamar = Sequel.cariIsi(
                    "select poliklinik.nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli " +
                    "where reg_periksa.no_rawat=?", noRawat
                );
            }

            // Ambil data dokter dan petugas
            String namaDokter = Sequel.cariIsi("select dokter.nm_dokter from dokter where dokter.kd_dokter=?", kdDokter);
            String namaPetugas = Sequel.cariIsi("select petugas.nama from petugas where petugas.nip=?", nip);
            String dokterPengirim = Sequel.cariIsi(
                "select dokter.nm_dokter from reg_periksa inner join dokter on reg_periksa.kd_dokter=dokter.kd_dokter " +
                "where reg_periksa.no_rawat=?", noRawat
            );

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("noperiksa", noRawat);
            param.put("norm", noRM);
            param.put("namapasien", Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis=?", noRM));
            param.put("tempat", Sequel.cariIsi("select pasien.tmp_lahir from pasien where pasien.no_rkm_medis=?", noRM));
            param.put("tgllahir", Sequel.cariIsi("select pasien.tgl_lahir from pasien where pasien.no_rkm_medis=?", noRM));
            param.put("jkel", jk);
            param.put("umur", umur);
            param.put("lahir", Sequel.cariIsi("select DATE_FORMAT(pasien.tgl_lahir,'%d-%m-%Y') from pasien where pasien.no_rkm_medis=?", noRM));
            param.put("pengirim", dokterPengirim != null ? dokterPengirim : "-");
            param.put("tanggal", Valid.SetTgl3(tglPeriksa));
            param.put("penjab", namaDokter);
            param.put("petugas", namaPetugas);
            param.put("alamat", alamat);
            param.put("kamar", labelKamar);
            param.put("namakamar", namakamar);
            param.put("pemeriksaan", pemeriksaan);
            param.put("jam", jamPeriksa);
            param.put("hasil", hasilPeriksa);

            // Data permintaan radiologi
            String tanggalPermintaan = "";
            String jamPermintaan = "";
            String noPermintaan = "";

            ps3 = koneksi.prepareStatement(
                "select DATE_FORMAT(tgl_permintaan,'%d-%m-%Y') as tanggal, jam_permintaan, noorder " +
                "from permintaan_radiologi " +
                "where no_rawat=? and tgl_hasil=? and jam_hasil=?"
            );

            try {
                ps3.setString(1, noRawat);
                ps3.setString(2, tglPeriksa);
                ps3.setString(3, jamPeriksa);
                rs3 = ps3.executeQuery();

                if (rs3.next()) {
                    tanggalPermintaan = rs3.getString("tanggal") != null ? rs3.getString("tanggal") : "";
                    jamPermintaan = rs3.getString("jam_permintaan") != null ? rs3.getString("jam_permintaan") : "";
                    noPermintaan = rs3.getString("noorder") != null ? rs3.getString("noorder") : "";
                }
            } finally {
                if (rs3 != null) rs3.close();
                if (ps3 != null) ps3.close();
            }

            param.put("tanggalpermintaan", tanggalPermintaan);
            param.put("jampermintaan", jamPermintaan);
            param.put("nopermintaan", noPermintaan);
            param.put("sipd", Sequel.cariIsi("select dokter.no_ijn_praktek from dokter where dokter.nm_dokter=?", namaDokter));

            // Parameter RS
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature - Dokter
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokter
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaDokter +
                "\nID " + (finger.equals("") ? kdDokter : finger) +
                "\n" + Valid.SetTgl3(tglPeriksa)
            );

            // Digital signature - Petugas
            finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                nip
            );
            param.put("finger2", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaPetugas +
                "\nID " + (finger.equals("") ? nip : finger) +
                "\n" + Valid.SetTgl3(tglPeriksa)
            );

            // Generate PDF dengan nama file unik per tanggal dan jam
            String jasperFile = "report/rptPeriksaRadiologi.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String tglFormat = tglPeriksa.replace("-", "");
            String jamFormat = jamPeriksa.replace(":", "");

            String outputPath = tempFolder + File.separator + 
                               "HASILRADIOLOGI_" + noRawat.replace("/", "_") + 
                               "_" + tglFormat + "_" + jamFormat + "_" + timestamp + ".pdf";

            generatePdfToFileWithConnection(jasperFile, param, outputPath);

            return outputPath;

        } catch (Exception e) {
            System.err.println("Error generateSingleHasilRadiologi: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Method untuk mendapatkan semua file hasil radiologi yang telah di-generate
     */
    public List<String> getGeneratedHasilRadiologiFiles() {
        return new ArrayList<>(generatedHasilRadiologiFiles);
    }
    
    /**
    * Generate Report Hasil USG (Ultrasonografi)
    */
    private String generateReportHasilUSG(String noRawat) {
        try {
            // Cek apakah ada data USG untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select hasil_pemeriksaan_usg.no_rawat, hasil_pemeriksaan_usg.tanggal, " +
                "hasil_pemeriksaan_usg.kd_dokter, hasil_pemeriksaan_usg.nip, dokter.nm_dokter, pegawai.nama " +
                "from hasil_pemeriksaan_usg " +
                "inner join dokter on hasil_pemeriksaan_usg.kd_dokter = dokter.kd_dokter " +
                "inner join pegawai on hasil_pemeriksaan_usg.nip = pegawai.nik " +
                "where hasil_pemeriksaan_usg.no_rawat=? " +
                "order by hasil_pemeriksaan_usg.tanggal desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data hasil USG tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String tanggal = rs.getString("tanggal");
            String kdDokter = rs.getString("kd_dokter");
            String nip = rs.getString("nip");
            String namaDokter = rs.getString("nm_dokter");
            String namaPetugas = rs.getString("nama");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature - Dokter
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokter
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaDokter +
                "\nID " + (finger.equals("") ? kdDokter : finger) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // 🔥 Tambahan: ambil foto USG dari tabel hasil_pemeriksaan_usg_gambar
            String filePhoto = Sequel.cariIsi(
                "SELECT photo FROM hasil_pemeriksaan_usg_gambar WHERE no_rawat=?", 
                noRawat
            );

            if (filePhoto != null && !filePhoto.equals("") && !filePhoto.equals("-")) {
                String photoUrl = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" 
                                + koneksiDB.PORTWEB() + "/" 
                                + koneksiDB.HYBRIDWEB() 
                                + "/hasilpemeriksaanusg/" + filePhoto;
                param.put("photo", photoUrl);
                System.out.println("✓ USG Photo URL: " + photoUrl);
            } else {
                param.put("photo", null); // biar kosong kalau tidak ada
                System.out.println("⚠ No USG photo found");
            }

            // Query SQL untuk jasper report
            String sql = 
                "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, pasien.tgl_lahir, pasien.tmp_lahir, " +
                "hasil_pemeriksaan_usg.tanggal, hasil_pemeriksaan_usg.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek, " +
                "hasil_pemeriksaan_usg.diagnosa_klinis, hasil_pemeriksaan_usg.kiriman_dari, hasil_pemeriksaan_usg.hta, " +
                "hasil_pemeriksaan_usg.kantong_gestasi, hasil_pemeriksaan_usg.ukuran_bokongkepala, hasil_pemeriksaan_usg.jenis_prestasi, " +
                "hasil_pemeriksaan_usg.diameter_biparietal, hasil_pemeriksaan_usg.panjang_femur, hasil_pemeriksaan_usg.lingkar_abdomen, " +
                "hasil_pemeriksaan_usg.tafsiran_berat_janin, hasil_pemeriksaan_usg.usia_kehamilan, hasil_pemeriksaan_usg.plasenta_berimplatansi, " +
                "hasil_pemeriksaan_usg.derajat_maturitas, hasil_pemeriksaan_usg.jumlah_air_ketuban, hasil_pemeriksaan_usg.indek_cairan_ketuban, " +
                "hasil_pemeriksaan_usg.kelainan_kongenital, hasil_pemeriksaan_usg.janin, hasil_pemeriksaan_usg.peluang_sex, hasil_pemeriksaan_usg.peluang_sex2, " +
                "hasil_pemeriksaan_usg.peluang_sex3, hasil_pemeriksaan_usg.kesimpulan, hasil_pemeriksaan_usg.nip, pegawai.nama " +
                "from reg_periksa " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join hasil_pemeriksaan_usg on reg_periksa.no_rawat = hasil_pemeriksaan_usg.no_rawat " +
                "inner join dokter on hasil_pemeriksaan_usg.kd_dokter = dokter.kd_dokter " +
                "inner join pegawai on hasil_pemeriksaan_usg.nip = pegawai.nik " +
                "where hasil_pemeriksaan_usg.no_rawat = '" + noRawat + "'";

            // Generate PDF dengan query SQL
            String jasperFile = "report/rptCetakHasilPemeriksaanUSG.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "HASILUSG_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Hasil USG PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Hasil USG: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    
    private String generateReportHasilUSGGinekologi(String noRawat) {
        try {
            // Setup parameter (disesuaikan dengan query asli yang digunakan Valid.MyReportqry)
            Map<String, Object> param = new HashMap<>();

            // Ambil foto USG jika ada
            String filePhoto = Sequel.cariIsi(
                "select photo from hasil_pemeriksaan_usg_gynecologi_gambar where no_rawat=?", 
                noRawat
            );

            String photoUrl = null;
            if (filePhoto != null && !filePhoto.equals("") && !filePhoto.equals("-")) {
                photoUrl = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" 
                           + koneksiDB.PORTWEB() + "/" 
                           + koneksiDB.HYBRIDWEB() 
                           + "/hasilpemeriksaanusggynecologi/" + filePhoto;
            }
            param.put("photo", photoUrl);

            // Parameter RS
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Ambil kd_dokter dan nip untuk digital signature
            PreparedStatement psTemp = koneksi.prepareStatement(
                "select kd_dokter, nip from hasil_pemeriksaan_usg_gynecologi where no_rawat=?"
            );
            psTemp.setString(1, noRawat);
            ResultSet rsTemp = psTemp.executeQuery();

            String kdDokter = "";
            String nip = "";

            if (rsTemp.next()) {
                kdDokter = rsTemp.getString("kd_dokter");
                nip = rsTemp.getString("nip");
            }
            rsTemp.close();
            psTemp.close();

            // Ambil nama dokter dan petugas untuk signature
            String nmDokter = Sequel.cariIsi("select nm_dokter from dokter where kd_dokter=?", kdDokter);
            String namaPetugas = Sequel.cariIsi("select nama from pegawai where nik=?", nip);

            // Ambil tanggal untuk signature
            String tanggalPeriksa = Sequel.cariIsi(
                "select tanggal from hasil_pemeriksaan_usg_gynecologi where no_rawat=?", 
                noRawat
            );

            // Digital signature - Dokter
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokter
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokter +
                "\nID " + (finger.equals("") ? kdDokter : finger) +
                "\n" + Valid.SetTgl3(tanggalPeriksa)
            );

            // Digital signature - Petugas (jika diperlukan)
            String fingerPetugas = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                nip
            );
            param.put("finger2", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaPetugas +
                "\nID " + (fingerPetugas.equals("") ? nip : fingerPetugas) +
                "\n" + Valid.SetTgl3(tanggalPeriksa)
            );

            // Query SQL (sama seperti di form asli)
            String sql = 
                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tmp_lahir,pasien.tgl_lahir," +
                "hasil_pemeriksaan_usg_gynecologi.tanggal," +
                "hasil_pemeriksaan_usg_gynecologi.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek," +
                "hasil_pemeriksaan_usg_gynecologi.diagnosa_klinis,hasil_pemeriksaan_usg_gynecologi.kiriman_dari," +
                "hasil_pemeriksaan_usg_gynecologi.uterus,hasil_pemeriksaan_usg_gynecologi.parametrium," +
                "hasil_pemeriksaan_usg_gynecologi.ovarium," +
                "hasil_pemeriksaan_usg_gynecologi.doppler,hasil_pemeriksaan_usg_gynecologi.kesimpulan," +
                "hasil_pemeriksaan_usg_gynecologi.nip,pegawai.nama " +
                "from reg_periksa " +
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join hasil_pemeriksaan_usg_gynecologi on reg_periksa.no_rawat=hasil_pemeriksaan_usg_gynecologi.no_rawat " +
                "inner join dokter on hasil_pemeriksaan_usg_gynecologi.kd_dokter=dokter.kd_dokter " +
                "inner join pegawai on hasil_pemeriksaan_usg_gynecologi.nip=pegawai.nik " +
                "where hasil_pemeriksaan_usg_gynecologi.no_rawat='" + noRawat + "'";

            // Generate PDF ke temp folder
            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "HASILUSGGYNECOLOGI_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile("report/rptCetakHasilPemeriksaanUSGGynecologi.jasper", sql, param, outputPath);

            System.out.println("✓ Hasil USG Ginekologi PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Hasil USG Ginekologi: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Generate Report Hasil EKG
    * Support untuk file PDF dan Image (JPG, PNG, JPEG)
    */
    private String generateReportHasilEKG(String noRawat) {
        try {
            String lokasiFile = Sequel.cariIsi(
                "select lokasi_file from berkas_digital_perawatan where no_rawat=? and kode='007' limit 1", 
                noRawat
            );

            if (lokasiFile == null || lokasiFile.equals("") || lokasiFile.equals("-")) {
                JOptionPane.showMessageDialog(null, 
                    "Data hasil EKG tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "HASILEK_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            // ===== CEK APAKAH FILE SUDAH PDF =====
            String lokasiFileLower = lokasiFile.toLowerCase();

            if (lokasiFileLower.endsWith(".pdf")) {
                // File sudah PDF, langsung download dan copy
                System.out.println("✓ File EKG sudah PDF, langsung download: " + lokasiFile);
                String pdfUrl = buildImageUrl(lokasiFile);
                return downloadPdfFile(pdfUrl, outputPath);
            } else {
                // File masih gambar (JPG, PNG, JPEG), convert ke PDF
                System.out.println("✓ File EKG berupa gambar, convert ke PDF: " + lokasiFile);
                String imageUrl = buildImageUrl(lokasiFile);
                return convertImageToPdf(imageUrl, outputPath, noRawat, "HASIL PEMERIKSAAN EKG");
            }
            // =====================================

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Hasil EKG: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    private String generateReportTriase(String noRawat) {
        try {
            // Cek jenis skala triase berdasarkan data di database
            String skalaTriase = detectSkalaTriase(noRawat);

            if (skalaTriase == null) {
                JOptionPane.showMessageDialog(null, 
                    "Data triase tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Generate berdasarkan skala
            switch (skalaTriase) {
                case "1": return generateTriaseBySkala(noRawat, "1", true);
                case "2": return generateTriaseBySkala(noRawat, "2", true);
                case "3": return generateTriaseBySkala(noRawat, "3", false);
                case "4": return generateTriaseBySkala(noRawat, "4", false);
                case "5": return generateTriaseBySkala(noRawat, "5", false);
                default:
                    JOptionPane.showMessageDialog(null, 
                        "Skala triase tidak dikenali", 
                        "Warning", JOptionPane.WARNING_MESSAGE);
                    return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Triase: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    // Deteksi skala triase berdasarkan data di tabel detail
    private String detectSkalaTriase(String noRawat) {
        try {
            // Cek dari tabel detail mana yang ada datanya
            for (int i = 1; i <= 5; i++) {
                String count = Sequel.cariIsi(
                    "select count(*) from data_triase_igddetail_skala" + i + " where no_rawat=?", 
                    noRawat
                );
                if (!count.equals("0")) {
                    return String.valueOf(i);
                }
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ============================================================================
    // UNIFIED METHOD: Generate Triase untuk Semua Skala (1-5)
    // ============================================================================
    private String generateTriaseBySkala(String noRawat, String skala, boolean usePrimer) {
        PreparedStatement ps2 = null, ps3 = null;
        ResultSet rs2 = null, rs3 = null;

        try {
            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Query berbeda untuk primer (skala 1-2) vs sekunder (skala 3-5)
            String tabelTriase = usePrimer ? "data_triase_igdprimer" : "data_triase_igdsekunder";
            String fieldKeluhan = usePrimer ? "keluhan_utama" : "anamnesa_singkat";
            String fieldExtra = usePrimer ? ",data_triase_" + (usePrimer ? "igdprimer" : "igdsekunder") + ".kebutuhan_khusus" : "";

            String sql = 
                "select " + tabelTriase + "." + fieldKeluhan + 
                (usePrimer ? "," + tabelTriase + ".kebutuhan_khusus" : "") +
                "," + tabelTriase + ".catatan," +
                tabelTriase + ".plan," + tabelTriase + ".tanggaltriase," + tabelTriase + ".nik," +
                "data_triase_igd.tekanan_darah,data_triase_igd.nadi,data_triase_igd.pernapasan," +
                "data_triase_igd.suhu,data_triase_igd.saturasi_o2,data_triase_igd.nyeri," +
                "data_triase_igd.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk," +
                "pasien.tgl_lahir,pasien.tmp_lahir,pegawai.nama,data_triase_igd.tgl_kunjungan," +
                "data_triase_igd.cara_masuk,master_triase_macam_kasus.macam_kasus " +
                "from " + tabelTriase + " inner join data_triase_igd " +
                "inner join pasien inner join pegawai inner join reg_periksa inner join master_triase_macam_kasus on " +
                "data_triase_igd.no_rawat=" + tabelTriase + ".no_rawat and reg_periksa.no_rawat=data_triase_igd.no_rawat " +
                "and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and pegawai.nik=" + tabelTriase + ".nik " +
                "and master_triase_macam_kasus.kode_kasus=data_triase_igd.kode_kasus " +
                "where data_triase_igd.no_rawat=?";

            ps = koneksi.prepareStatement(sql);
            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data triase skala " + skala + " tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Set parameter umum
            param.put("norawat", rs.getString("no_rawat"));
            param.put("norm", rs.getString("no_rkm_medis"));
            param.put("namapasien", rs.getString("nm_pasien"));
            param.put("tanggallahir", rs.getDate("tgl_lahir"));
            param.put("tempatlahir", rs.getString("tmp_lahir"));
            param.put("jk", rs.getString("jk").replaceAll("L", "Laki-Laki").replaceAll("P", "Perempuan"));
            param.put("tanggalkunjungan", rs.getDate("tgl_kunjungan"));
            param.put("jamkunjungan", rs.getString("tgl_kunjungan").substring(11, 19));
            param.put("caradatang", rs.getString("cara_masuk"));
            param.put("macamkasus", rs.getString("macam_kasus"));
            param.put("keluhanutama", rs.getString(fieldKeluhan));

            // Kebutuhan khusus hanya untuk primer (skala 1-2)
            if (usePrimer) {
                param.put("kebutuhankhusus", rs.getString("kebutuhan_khusus"));
            }

            param.put("plan", rs.getString("plan"));
            param.put("tanggaltriase", rs.getDate("tanggaltriase"));
            param.put("jamtriase", rs.getString("tanggaltriase").substring(11, 19));
            param.put("pegawai", rs.getString("nama"));
            param.put("catatan", rs.getString("catatan"));
            param.put("tandavital", 
                "Suhu (C) : " + rs.getString("suhu") + ", Nyeri : " + rs.getString("nyeri") + 
                ", Tensi : " + rs.getString("tekanan_darah") + ", Nadi(/menit) : " + rs.getString("nadi") + 
                ", Saturasi O²(%) : " + rs.getString("saturasi_o2") + ", Respirasi(/menit) : " + rs.getString("pernapasan")
            );

            String nik = rs.getString("nik");
            String nama = rs.getString("nama");
            String tanggaltriase = rs.getString("tanggaltriase");

            // Digital signature
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                nik
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nama +
                "\nID " + (finger.equals("") ? nik : finger) +
                "\n" + Valid.SetTgl3(tanggaltriase)
            );

            // Ambil detail pemeriksaan berdasarkan skala
            ps2 = koneksi.prepareStatement(
                "select master_triase_pemeriksaan.kode_pemeriksaan,master_triase_pemeriksaan.nama_pemeriksaan " +
                "from master_triase_pemeriksaan inner join master_triase_skala" + skala + " inner join data_triase_igddetail_skala" + skala + " " +
                "on master_triase_pemeriksaan.kode_pemeriksaan=master_triase_skala" + skala + ".kode_pemeriksaan and " +
                "master_triase_skala" + skala + ".kode_skala" + skala + "=data_triase_igddetail_skala" + skala + ".kode_skala" + skala + " " +
                "where data_triase_igddetail_skala" + skala + ".no_rawat=? " +
                "group by master_triase_pemeriksaan.kode_pemeriksaan order by master_triase_pemeriksaan.kode_pemeriksaan"
            );

            // Bersihkan temporary table untuk IP ini
            Sequel.queryu("delete from temporary where temp37='" + akses.getalamatip() + "'");

            ps2.setString(1, noRawat);
            rs2 = ps2.executeQuery();

            int i = 0;
            while (rs2.next()) {
                String datatriase = "";

                ps3 = koneksi.prepareStatement(
                    "select master_triase_skala" + skala + ".pengkajian_skala" + skala + " " +
                    "from master_triase_skala" + skala + " inner join data_triase_igddetail_skala" + skala + " " +
                    "on master_triase_skala" + skala + ".kode_skala" + skala + "=data_triase_igddetail_skala" + skala + ".kode_skala" + skala + " " +
                    "where master_triase_skala" + skala + ".kode_pemeriksaan=? and data_triase_igddetail_skala" + skala + ".no_rawat=? " +
                    "order by data_triase_igddetail_skala" + skala + ".kode_skala" + skala
                );

                ps3.setString(1, rs2.getString("kode_pemeriksaan"));
                ps3.setString(2, noRawat);
                rs3 = ps3.executeQuery();

                while (rs3.next()) {
                    datatriase = rs3.getString("pengkajian_skala" + skala) + ", " + datatriase;
                }

                // Remove trailing comma
                if (datatriase.endsWith(", ")) {
                    datatriase = datatriase.substring(0, datatriase.length() - 2);
                }

                // Simpan ke temporary table
                Sequel.menyimpan2("temporary", 
                    "'" + i + "','" + rs2.getString("nama_pemeriksaan") + "','" + datatriase + 
                    "','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','" + 
                    akses.getalamatip() + "'", "Transaksi");
                i++;

                if (rs3 != null) rs3.close();
                if (ps3 != null) ps3.close();
            }

            // Generate PDF
            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "TRIASE_SKALA" + skala + "_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            String sqlTemp = "select * from temporary where temporary.temp37='" + akses.getalamatip() + "' order by temporary.no";
            generatePdfToFile("report/rptLembarTriaseSkala" + skala + ".jasper", sqlTemp, param, outputPath);

            System.out.println("✓ Triase Skala " + skala + " PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Triase Skala " + skala + ": " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs3 != null) rs3.close();
                if (ps3 != null) ps3.close();
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    /**
    * Generate Report Konsultasi Medik
    */
    private String generateReportKonsultasiMedik(String noRawat) {
        try {
            // Cek apakah ada data konsultasi medik untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select konsultasi_medik.no_permintaan, konsultasi_medik.no_rawat, " +
                "konsultasi_medik.tanggal, konsultasi_medik.kd_dokter, dokterkonsul.nm_dokter as nm_dokter_konsul, " +
                "konsultasi_medik.kd_dokter_dikonsuli, dokterdikonsuli.nm_dokter as nm_dokter_dikonsuli, " +
                "jawaban_konsultasi_medik.tanggal as tgl_jawaban " +
                "from konsultasi_medik " +
                "inner join dokter as dokterkonsul on konsultasi_medik.kd_dokter = dokterkonsul.kd_dokter " +
                "inner join dokter as dokterdikonsuli on konsultasi_medik.kd_dokter_dikonsuli = dokterdikonsuli.kd_dokter " +
                "inner join jawaban_konsultasi_medik on jawaban_konsultasi_medik.no_permintaan = konsultasi_medik.no_permintaan " +
                "where konsultasi_medik.no_rawat = ? " +
                "order by konsultasi_medik.tanggal desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data konsultasi medik tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String noPermintaan = rs.getString("no_permintaan");
            String tglKonsultasi = rs.getString("tanggal");
            String kdDokterKonsul = rs.getString("kd_dokter");
            String nmDokterKonsul = rs.getString("nm_dokter_konsul");
            String kdDokterDikonsuli = rs.getString("kd_dokter_dikonsuli");
            String nmDokterDikonsuli = rs.getString("nm_dokter_dikonsuli");
            String tglJawaban = rs.getString("tgl_jawaban");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature - Dokter yang berkonsultasi (Dokter Konsul)
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokterKonsul
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokterKonsul +
                "\nID " + (finger.equals("") ? kdDokterKonsul : finger) +
                "\n" + Valid.SetTgl3(tglKonsultasi)
            );

            // Digital signature - Dokter yang dikonsuli (Dokter Dikonsuli)
            String finger2 = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokterDikonsuli
            );
            param.put("finger2", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokterDikonsuli +
                "\nID " + (finger2.equals("") ? kdDokterDikonsuli : finger2) +
                "\n" + Valid.SetTgl3(tglJawaban)
            );

            // Query SQL untuk jasper report
            String sql = 
                "select konsultasi_medik.no_permintaan, konsultasi_medik.no_rawat, reg_periksa.no_rkm_medis, " +
                "pasien.nm_pasien, pasien.jk, reg_periksa.umurdaftar, reg_periksa.sttsumur, pasien.no_tlp, " +
                "penjab.png_jawab, konsultasi_medik.tanggal as tanggalkonsultasi, konsultasi_medik.jenis_permintaan, " +
                "pasien.tgl_lahir, pasien.tmp_lahir, konsultasi_medik.kd_dokter, dokterkonsul.nm_dokter as dokterkonsul, " +
                "dokterkonsul.no_ijn_praktek as no_ijn_konsul, konsultasi_medik.kd_dokter_dikonsuli, " +
                "dokterdikonsuli.nm_dokter as dokterdikonsuli, dokterdikonsuli.no_ijn_praktek as no_ijn_dikonsuli, " +
                "konsultasi_medik.diagnosa_kerja as diagnosakerjakonsul, konsultasi_medik.uraian_konsultasi, " +
                "jawaban_konsultasi_medik.tanggal as tanggaljawaban, jawaban_konsultasi_medik.diagnosa_kerja as diagnosakerjajawaban, " +
                "jawaban_konsultasi_medik.uraian_jawaban " +
                "from konsultasi_medik " +
                "inner join reg_periksa on konsultasi_medik.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join penjab on reg_periksa.kd_pj = penjab.kd_pj " +
                "inner join dokter as dokterkonsul on konsultasi_medik.kd_dokter = dokterkonsul.kd_dokter " +
                "inner join dokter as dokterdikonsuli on konsultasi_medik.kd_dokter_dikonsuli = dokterdikonsuli.kd_dokter " +
                "inner join jawaban_konsultasi_medik on jawaban_konsultasi_medik.no_permintaan = konsultasi_medik.no_permintaan " +
                "where konsultasi_medik.no_permintaan = '" + noPermintaan + "'";

            // Generate PDF dengan query SQL
            String jasperFile = "report/rptDokumentasiKonsultasiMedik.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "KONSULMEDIK_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Konsultasi Medik PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Konsultasi Medik: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }
    
    /**
    * Generate Report Surat Kematian
    */
    private String generateReportSuratKematian(String noRawat) {
        try {
            // Ambil no_rkm_medis dari no_rawat
            String noRkmMedis = Sequel.cariIsi(
                "select no_rkm_medis from reg_periksa where no_rawat=?", 
                noRawat
            );

            if (noRkmMedis == null || noRkmMedis.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Data pasien tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Cek apakah ada data kematian untuk no_rkm_medis ini
            ps = koneksi.prepareStatement(
                "select pasien_mati.no_rkm_medis, pasien_mati.tanggal, pasien_mati.jam, " +
                "pasien_mati.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek, " +
                "pasien_mati.temp_meninggal, pasien_mati.keterangan, pasien_mati.no_surat " +
                "from pasien_mati " +
                "inner join dokter on pasien_mati.kd_dokter = dokter.kd_dokter " +
                "where pasien_mati.no_rkm_medis = ? " +
                "order by pasien_mati.tanggal desc limit 1"
            );

            ps.setString(1, noRkmMedis);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data surat kematian tidak ditemukan untuk No. RM: " + noRkmMedis, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String tanggal = rs.getString("tanggal");
            String jam = rs.getString("jam");
            String kdDokter = rs.getString("kd_dokter");
            String nmDokter = rs.getString("nm_dokter");
            String noIjinPraktek = rs.getString("no_ijn_praktek");
            String noSurat = rs.getString("no_surat");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature - Dokter yang menandatangani surat kematian
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokter
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokter +
                "\nID " + (finger.equals("") ? kdDokter : finger) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // No Ijin Praktek Dokter
            param.put("noijinpraktek", noIjinPraktek);

            // No Surat diambil dari database pasien_mati
            param.put("nosurat", noSurat);

            // Query SQL untuk jasper report
            String sql = 
                "select date_format(pasien_mati.tanggal,'%d-%m-%Y') as tanggal, pasien_mati.jam, " +
                "pasien_mati.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, pasien.jk, " +
                "pasien.tmp_lahir, pasien.tgl_lahir, pasien.gol_darah, pasien.pekerjaan, " +
                "pasien.stts_nikah, pasien.umur, pasien.alamat, pasien.agama, pasien.no_tlp, " +
                "pasien_mati.keterangan, pasien_mati.temp_meninggal, pasien_mati.icd1, " +
                "pasien_mati.icd2, pasien_mati.icd3, pasien_mati.icd4, pasien_mati.keterangantambahan, " +
                "pasien_mati.kd_dokter, dokter.nm_dokter " +
                "from pasien_mati " +
                "inner join pasien on pasien_mati.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join dokter on pasien_mati.kd_dokter = dokter.kd_dokter " +
                "where pasien_mati.no_rkm_medis = '" + noRkmMedis + "'";

            // Generate PDF dengan query SQL
            String jasperFile = "report/rptSuratKematian.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "SURATKEMATIAN_" + noRkmMedis.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Surat Kematian PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Surat Kematian: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }
    
    /**
    * Generate Report CURB Score
    */
    private String generateReportCurb(String noRawat) {
        try {
            // Ambil no_rkm_medis dari no_rawat
            String noRkmMedis = Sequel.cariIsi(
                "select no_rkm_medis from reg_periksa where no_rawat=?", 
                noRawat
            );

            if (noRkmMedis == null || noRkmMedis.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Data pasien tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Cek apakah ada data pemantauan CURB untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select pemantauan_crub.no_rawat, pemantauan_crub.tanggal, " +
                "pemantauan_crub.nip, pegawai.nama " +
                "from pemantauan_crub " +
                "inner join pegawai on pemantauan_crub.nip = pegawai.nik " +
                "where pemantauan_crub.no_rawat = ? " +
                "order by pemantauan_crub.tanggal desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data pemantauan CURB tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String tanggal = rs.getString("tanggal");
            String nip = rs.getString("nip");
            String namaPetugas = rs.getString("nama");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Data tambahan dari pasien
            param.put("kelurahanpj", Sequel.cariIsi("select kelurahanpj from pasien where no_rkm_medis=?", noRkmMedis));
            param.put("kecamatanpj", Sequel.cariIsi("select kecamatanpj from pasien where no_rkm_medis=?", noRkmMedis));
            param.put("tgllahir", Sequel.cariIsi("select date_format(tgl_lahir,'%d/%m/%Y') from pasien where no_rkm_medis=?", noRkmMedis));
            param.put("tglperiksa", Sequel.cariIsi("select date_format(tgl_perawatan,'%d/%m/%Y') from pemeriksaan_ralan where no_rawat=?", noRawat));

            // Digital signature - Petugas yang melakukan pemantauan
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                nip
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaPetugas +
                "\nID " + (finger.equals("") ? nip : finger) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // Query SQL untuk jasper report
            String sql = 
                "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                "reg_periksa.umurdaftar, reg_periksa.sttsumur, pasien.jk, pasien.tmp_lahir, " +
                "pasien.tgl_lahir, pemantauan_crub.tanggal, pemantauan_crub.confusion, " +
                "pemantauan_crub.skor_confusion, pemantauan_crub.urea, pemantauan_crub.skor_urea, " +
                "pemantauan_crub.respiratory, pemantauan_crub.skor_respiratory, pemantauan_crub.blood, " +
                "pemantauan_crub.skor_blood, pemantauan_crub.age, pemantauan_crub.skor_age, " +
                "pemantauan_crub.skor_total, pemantauan_crub.parameter_total, " +
                "pemantauan_crub.confusion8, pemantauan_crub.skor_confusion8, pemantauan_crub.confusion9, " +
                "pemantauan_crub.skor_confusion9, pemantauan_crub.confusion10, pemantauan_crub.skor_confusion10, " +
                "pemantauan_crub.confusion11, pemantauan_crub.skor_confusion11, pemantauan_crub.confusion12, " +
                "pemantauan_crub.skor_confusion12, pemantauan_crub.confusion13, pemantauan_crub.skor_confusion13, " +
                "pemantauan_crub.confusion14, pemantauan_crub.skor_confusion14, pemantauan_crub.confusion15, " +
                "pemantauan_crub.skor_confusion15, pemantauan_crub.confusion16, pemantauan_crub.skor_confusion16, " +
                "pemantauan_crub.confusion17, pemantauan_crub.skor_confusion17, pemantauan_crub.total_skor2, " +
                "pemantauan_crub.nip, pegawai.nama, date_format(pasien.tgl_lahir,'%d-%m-%Y') as lahir " +
                "from pemantauan_crub " +
                "inner join reg_periksa on pemantauan_crub.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join pegawai on pemantauan_crub.nip = pegawai.nik " +
                "where reg_periksa.no_rawat = '" + noRawat + "'";

            // Generate PDF dengan query SQL
            String jasperFile = "report/rptFormulirCatatanObservasiCurbScore.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "CURB_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ CURB Score PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate CURB Score: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }
    
    /**
    * Generate Report Hasil QSOFA Score
    */
    private String generateReportHasilQsofa(String noRawat) {
        try {
            // Cek apakah ada data QSOFA untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select count(*) as jml from catatan_observasi_qsofa_score where no_rawat = ?"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (rs.next() && rs.getInt("jml") == 0) {
                JOptionPane.showMessageDialog(null, 
                    "Data catatan observasi QSOFA Score tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Query SQL untuk jasper report
            String sql = 
                "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                "reg_periksa.umurdaftar, reg_periksa.sttsumur, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
                "pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, " +
                "catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam, " +
                "catatan_observasi_qsofa_score.respirasi, catatan_observasi_qsofa_score.gcs, catatan_observasi_qsofa_score.sistole, " +
                "catatan_observasi_qsofa_score.skor_respirasi, catatan_observasi_qsofa_score.skor_gcs, catatan_observasi_qsofa_score.skor_sistole, " +
                "catatan_observasi_qsofa_score.total_qsofa, catatan_observasi_qsofa_score.kategori_risiko, " +
                "catatan_observasi_qsofa_score.nip, pegawai.nama " +
                "from catatan_observasi_qsofa_score " +
                "inner join reg_periksa on catatan_observasi_qsofa_score.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join pegawai on catatan_observasi_qsofa_score.nip = pegawai.nik " +
                "where reg_periksa.no_rawat = '" + noRawat + "' " +
                "order by catatan_observasi_qsofa_score.tanggal, catatan_observasi_qsofa_score.jam";

            // Generate PDF
            String jasperFile = "report/rptFormulirCatatanObservasiQSofaScore.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "QSOFA_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ QSOFA Score PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate QSOFA Score: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }
    
    /**
    * Generate Report Skrining GERD
    */
    private String generateReportGerd(String noRawat) {
        try {
            // Cek apakah ada data skrining GERD untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select skrining_gerd.no_rawat, skrining_gerd.tanggal, skrining_gerd.nip, " +
                "petugas.nama " +
                "from skrining_gerd " +
                "inner join petugas on skrining_gerd.nip = petugas.nip " +
                "where skrining_gerd.no_rawat = ? " +
                "order by skrining_gerd.tanggal desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data skrining GERD tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String tanggal = rs.getString("tanggal");
            String nip = rs.getString("nip");
            String namaPetugas = rs.getString("nama");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
            param.put("logo2", Sequel.cariGambar("select setting.logo2 from setting"));

            // Digital signature - Petugas
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                nip
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaPetugas +
                "\nID " + (finger.equals("") ? nip : finger) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // Query SQL untuk jasper report
            String sql = 
                "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, pasien.tgl_lahir, " +
                "pasien.tmp_lahir, reg_periksa.umurdaftar, reg_periksa.sttsumur, skrining_gerd.nip, " +
                "petugas.nama, skrining_gerd.tanggal, skrining_gerd.heartburn_frekuensi, skrining_gerd.nilai_heartburn, " +
                "skrining_gerd.regurgitasi_frekuensi, skrining_gerd.nilai_regurgitasi, skrining_gerd.nyeri_ulu_hati_frekuensi, " +
                "skrining_gerd.nilai_nyeri_ulu_hati, skrining_gerd.mual_frekuensi, skrining_gerd.nilai_mual, " +
                "skrining_gerd.heartburn2_frekuensi, skrining_gerd.nilai_heartburn2, skrining_gerd.heartburn_regurgitasi_frekuensi, " +
                "skrining_gerd.nilai_heartburn_regurgitasi, skrining_gerd.total_nilai, skrining_gerd.kesimpulan, " +
                "skrining_gerd.skala_motivasi " +
                "from skrining_gerd " +
                "inner join reg_periksa on skrining_gerd.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join petugas on skrining_gerd.nip = petugas.nip " +
                "where reg_periksa.no_rawat = '" + noRawat + "'";

            // Generate PDF
            String jasperFile = "report/rptFormulirSkriningGerd.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "GERD_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Skrining GERD PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Skrining GERD: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }

    /**
    * Generate Report Catatan Observasi Pelod 2 Score
    */
    private String generateReportPelod2(String noRawat) {
        try {
            // Cek apakah ada data Pelod 2 Score untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select catatan_observasi_pelod2_score.no_rawat, catatan_observasi_pelod2_score.tanggal, " +
                "catatan_observasi_pelod2_score.nip, petugas.nama " +
                "from catatan_observasi_pelod2_score " +
                "inner join petugas on catatan_observasi_pelod2_score.nip = petugas.nip " +
                "where catatan_observasi_pelod2_score.no_rawat = ? " +
                "order by catatan_observasi_pelod2_score.tanggal desc, catatan_observasi_pelod2_score.jam desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null,
                    "Data Pelod 2 Score tidak ditemukan untuk No. Rawat: " + noRawat,
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String tanggal = rs.getString("tanggal");
            String nip = rs.getString("nip");
            String namaPetugas = rs.getString("nama");

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature - Petugas
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",
                nip
            );
            param.put("finger",
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaPetugas +
                "\nID " + (finger.equals("") ? nip : finger) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // Query SQL untuk jasper report
            String sql =
                "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                "reg_periksa.umurdaftar, reg_periksa.sttsumur, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
                "pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, " +
                "catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam, " +
                "catatan_observasi_pelod2_score.age_group, catatan_observasi_pelod2_score.gcs, catatan_observasi_pelod2_score.pupil, " +
                "catatan_observasi_pelod2_score.skor_neuro, catatan_observasi_pelod2_score.laktat, catatan_observasi_pelod2_score.map, " +
                "catatan_observasi_pelod2_score.skor_kardio, catatan_observasi_pelod2_score.pao2fio2, catatan_observasi_pelod2_score.paco2, " +
                "catatan_observasi_pelod2_score.ventilasi, catatan_observasi_pelod2_score.skor_resp, catatan_observasi_pelod2_score.kreatinin, " +
                "catatan_observasi_pelod2_score.skor_renal, catatan_observasi_pelod2_score.wbc, catatan_observasi_pelod2_score.platelet, " +
                "catatan_observasi_pelod2_score.skor_hemato, catatan_observasi_pelod2_score.total_skor, catatan_observasi_pelod2_score.interpretasi, " +
                "petugas.nip, petugas.nama " +
                "from catatan_observasi_pelod2_score " +
                "inner join reg_periksa on catatan_observasi_pelod2_score.no_rawat=reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join petugas on catatan_observasi_pelod2_score.nip=petugas.nip " +
                "where reg_periksa.no_rawat = '" + noRawat + "' " +
                "order by catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam";

            // Generate PDF
            String jasperFile = "report/rptFormulirCatatanObservasiPelod2Score.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator +
                               "PELOD2_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Pelod 2 Score PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Pelod 2 Score: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }

    /**
    * Generate Report Monitoring Reaksi Transfusi
    */
    private String generateReportMonitoringTransfusi(String noRawat) {
        try {
            // Cek apakah ada data monitoring reaksi transfusi untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select count(*) as jml from monitoring_reaksi_tranfusi where no_rawat = ?"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (rs.next() && rs.getInt("jml") == 0) {
                JOptionPane.showMessageDialog(null, 
                    "Data monitoring reaksi transfusi tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Query SQL untuk jasper report
            String sql = 
                "select reg_periksa.no_rawat, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
                "pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur, " +
                "pasien.jk, pasien.tgl_lahir, pasien.tmp_lahir, monitoring_reaksi_tranfusi.tgl_perawatan, " +
                "monitoring_reaksi_tranfusi.jam_rawat, monitoring_reaksi_tranfusi.produk_darah, " +
                "monitoring_reaksi_tranfusi.goldar, monitoring_reaksi_tranfusi.no_kantong, " +
                "monitoring_reaksi_tranfusi.TED, monitoring_reaksi_tranfusi.lokasi_insersi, " +
                "monitoring_reaksi_tranfusi.td, monitoring_reaksi_tranfusi.hr, monitoring_reaksi_tranfusi.rr, " +
                "monitoring_reaksi_tranfusi.suhu, monitoring_reaksi_tranfusi.jenis_reaksi_alergi, " +
                "monitoring_reaksi_tranfusi.keterangan, monitoring_reaksi_tranfusi.nip, petugas.nama " +
                "from monitoring_reaksi_tranfusi " +
                "inner join reg_periksa on monitoring_reaksi_tranfusi.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join petugas on monitoring_reaksi_tranfusi.nip = petugas.nip " +
                "where reg_periksa.no_rawat = '" + noRawat + "'";

            // Generate PDF dengan query SQL
            String jasperFile = "report/rptFormulirMonitoringReaksiTranfusi.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "TRANSFUSI_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Monitoring Reaksi Transfusi PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Monitoring Reaksi Transfusi: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }
    
    private String generateReportObservasiVentilator(String noRawat) {
        try {            
            // Setup parameter (sama seperti di form asli)
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                                   
            // Query SQL (sama seperti di form asli)
            String sql =                   
                            "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,reg_periksa.tgl_registrasi,reg_periksa.jam_reg,"+
                            "pasien.jk,pasien.tgl_lahir,pasien.tmp_lahir,catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat,catatan_observasi_ventilator.mode,"+
                            "catatan_observasi_ventilator.vt,catatan_observasi_ventilator.pakar,catatan_observasi_ventilator.rr,catatan_observasi_ventilator.reefps,catatan_observasi_ventilator.ee,"+
                            "catatan_observasi_ventilator.peep,catatan_observasi_ventilator.fio,catatan_observasi_ventilator.pip,catatan_observasi_ventilator.tinsp,catatan_observasi_ventilator.slope,"+
                            "catatan_observasi_ventilator.trigger,catatan_observasi_ventilator.spo,catatan_observasi_ventilator.etco,catatan_observasi_ventilator.ve,catatan_observasi_ventilator.vte,catatan_observasi_ventilator.catatan,catatan_observasi_ventilator.nip,"+        
                            "petugas.nama,catatan_observasi_ventilator.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek from catatan_observasi_ventilator inner join reg_periksa on catatan_observasi_ventilator.no_rawat=reg_periksa.no_rawat "+
                            "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                            "inner join petugas on catatan_observasi_ventilator.nip=petugas.nip " +                  
                            "inner join dokter on catatan_observasi_ventilator.kd_dokter = dokter.kd_dokter " +
                            "where catatan_observasi_ventilator.no_rawat='" + noRawat + "' " +
                            "order by catatan_observasi_ventilator.tgl_perawatan, catatan_observasi_ventilator.jam_rawat";
            
            // Generate PDF ke temp folder
            String outputPath = tempFolder + File.separator + "ObsVentilator_" + noRawat.replace("/", "_") + ".pdf";
            generatePdfToFile("report/rptFormulirCatatanObservasiVentilator.jasper", sql, param, outputPath);
            
            return outputPath;
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate ObsVentilator : " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    private String generateReportSBAR(String noRawat) {
        try {            
            // Setup parameter (sama seperti di form asli)
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
                                   
            // Query SQL (sama seperti di form asli)
            String sql =     
                            "select pemeriksaan_ralan_sbar.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien,pasien.tmp_lahir,pasien.tgl_lahir, " +
                            "pemeriksaan_ralan_sbar.tgl_perawatan, pemeriksaan_ralan_sbar.jam_rawat, pemeriksaan_ralan_sbar.situation, " +
                            "pemeriksaan_ralan_sbar.background, pemeriksaan_ralan_sbar.assesment, pemeriksaan_ralan_sbar.recommendation, " +
                            "pemeriksaan_ralan_sbar.nip, pegawai.nama, pemeriksaan_ralan_sbar.tulis, pemeriksaan_ralan_sbar.baca, " +
                            "pemeriksaan_ralan_sbar.konfirmasi, validasi_pemeriksaan_sbar_ralan.nik_validator, dokter.nm_dokter, dokter.no_ijn_praktek, " +
                            "validasi_pemeriksaan_sbar_ralan.tgl_validasi, validasi_pemeriksaan_sbar_ralan.jam_validasi, " +
                            "validasi_pemeriksaan_sbar_ralan.status_validasi " +
                            "from pasien inner join reg_periksa on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                            "inner join pemeriksaan_ralan_sbar on pemeriksaan_ralan_sbar.no_rawat = reg_periksa.no_rawat " +
                            "inner join dokter on pemeriksaan_ralan_sbar.kd_dokter = dokter.kd_dokter " +
                            "inner join pegawai on pemeriksaan_ralan_sbar.nip = pegawai.nik " +
                            "left join validasi_pemeriksaan_sbar_ralan on validasi_pemeriksaan_sbar_ralan.no_rawat = pemeriksaan_ralan_sbar.no_rawat " +
                            "and validasi_pemeriksaan_sbar_ralan.tgl_perawatan = pemeriksaan_ralan_sbar.tgl_perawatan " +
                            "and validasi_pemeriksaan_sbar_ralan.jam_rawat = pemeriksaan_ralan_sbar.jam_rawat " +
                           //"left join dokter on validasi_pemeriksaan_sbar_ralan.nik_validator = dokter.kd_dokter " + // Tambahkan JOIN ke dokter
                            "where reg_periksa.no_rawat='" + noRawat + "' " +
                            "order by pemeriksaan_ralan_sbar.tgl_perawatan, pemeriksaan_ralan_sbar.jam_rawat";
            
            // Generate PDF ke temp folder
            String outputPath = tempFolder + File.separator + "SBAR_" + noRawat.replace("/", "_") + ".pdf";
            generatePdfToFile("report/rptSBARPemeriksaan2.jasper", sql, param, outputPath);
            
            return outputPath;
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate SBAR : " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Generate Report Resep/Telaah Farmasi
    * Diadaptasi dari ppResepTelaahActionPerformed
    */
    private String generateReportResep(String noRawat) {
        try {
            // Ambil data resep terbaru berdasarkan no_rawat
            ps = koneksi.prepareStatement(
                "select resep_obat.no_resep, resep_obat.tgl_perawatan, resep_obat.jam, " +
                "resep_obat.kd_dokter, dokter.nm_dokter " +
                "from resep_obat " +
                "inner join dokter on resep_obat.kd_dokter = dokter.kd_dokter " +
                "where resep_obat.no_rawat=? " +
                "order by resep_obat.tgl_perawatan desc, resep_obat.jam desc limit 1"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, 
                    "Data resep tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String noResep = rs.getString("no_resep");
            String tglPerawatan = rs.getString("tgl_perawatan");
            String jam = rs.getString("jam");
            String kdDokter = rs.getString("kd_dokter");
            String nmDokter = rs.getString("nm_dokter");

            // Ambil data pasien
            String noRM = Sequel.cariIsi("select reg_periksa.no_rkm_medis from reg_periksa where reg_periksa.no_rawat=?", noRawat);
            String nmPasien = Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis=?", noRM);

            // Clear dan isi temporary_resep
            Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");

            int i = 0;

            // Insert obat non-racikan
            PreparedStatement ps2 = koneksi.prepareStatement(
                "select databarang.nama_brng, aturan_pakai.aturan, detail_pemberian_obat.jml, kodesatuan.satuan " +
                "from resep_obat inner join reg_periksa inner join " +
                "aturan_pakai inner join databarang inner join detail_pemberian_obat " +
                "inner join kodesatuan on resep_obat.no_rawat=reg_periksa.no_rawat " +
                "and databarang.kode_brng=aturan_pakai.kode_brng and " +
                "detail_pemberian_obat.kode_brng=databarang.kode_brng " +
                "and resep_obat.no_rawat=aturan_pakai.no_rawat and " +
                "resep_obat.tgl_perawatan=aturan_pakai.tgl_perawatan and " +
                "resep_obat.jam=aturan_pakai.jam and resep_obat.no_rawat=detail_pemberian_obat.no_rawat " +
                "and resep_obat.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and " +
                "resep_obat.jam=detail_pemberian_obat.jam and kodesatuan.kode_sat=databarang.kode_sat " +
                "where resep_obat.no_resep=? and aturan_pakai.aturan<>''"
            );

            try {
                ps2.setString(1, noResep);
                ResultSet rs2 = ps2.executeQuery();

                while (rs2.next()) {
                    Sequel.menyimpan("temporary_resep", 
                        "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                        38, 
                        new String[]{
                            "" + i,
                            rs2.getString("nama_brng"),
                            rs2.getString("aturan"),
                            rs2.getString("jml"),
                            rs2.getString("satuan"),
                            "","","","","","","","","","","","","","","","","","","","","","","","","","","","","","","","",
                            akses.getalamatip()
                        }
                    );
                    i++;
                }
                rs2.close();
            } finally {
                ps2.close();
            }

            // Insert obat racikan
            PreparedStatement psracikan = koneksi.prepareStatement(
                "select obat_racikan.no_racik, obat_racikan.nama_racik, obat_racikan.tgl_perawatan, obat_racikan.jam, " +
                "obat_racikan.no_rawat, obat_racikan.aturan_pakai, obat_racikan.jml_dr, metode_racik.nm_racik " +
                "from resep_obat inner join reg_periksa inner join " +
                "obat_racikan inner join metode_racik on resep_obat.no_rawat=reg_periksa.no_rawat " +
                "and obat_racikan.kd_racik=metode_racik.kd_racik " +
                "and resep_obat.no_rawat=obat_racikan.no_rawat and " +
                "resep_obat.tgl_perawatan=obat_racikan.tgl_perawatan and " +
                "resep_obat.jam=obat_racikan.jam and resep_obat.no_rawat=obat_racikan.no_rawat " +
                "where resep_obat.no_resep=?"
            );

            try {
                psracikan.setString(1, noResep);
                ResultSet rsracikan = psracikan.executeQuery();

                while (rsracikan.next()) {
                    String rincianobat = "";

                    // Ambil detail racikan
                    PreparedStatement ps3 = koneksi.prepareStatement(
                        "select databarang.nama_brng, detail_pemberian_obat.jml from " +
                        "detail_pemberian_obat inner join databarang inner join detail_obat_racikan " +
                        "on detail_pemberian_obat.kode_brng=databarang.kode_brng and " +
                        "detail_pemberian_obat.kode_brng=detail_obat_racikan.kode_brng and " +
                        "detail_pemberian_obat.tgl_perawatan=detail_obat_racikan.tgl_perawatan and " +
                        "detail_pemberian_obat.jam=detail_obat_racikan.jam and " +
                        "detail_pemberian_obat.no_rawat=detail_obat_racikan.no_rawat " +
                        "where detail_pemberian_obat.tgl_perawatan=? and detail_pemberian_obat.jam=? and " +
                        "detail_pemberian_obat.no_rawat=? and detail_obat_racikan.no_racik=? order by databarang.kode_brng"
                    );

                    try {
                        ps3.setString(1, rsracikan.getString("tgl_perawatan"));
                        ps3.setString(2, rsracikan.getString("jam"));
                        ps3.setString(3, rsracikan.getString("no_rawat"));
                        ps3.setString(4, rsracikan.getString("no_racik"));
                        ResultSet rs3 = ps3.executeQuery();

                        while (rs3.next()) {
                            rincianobat = rs3.getString("nama_brng") + " " + rs3.getString("jml") + "," + rincianobat;
                        }
                        rs3.close();
                    } finally {
                        ps3.close();
                    }

                    // Remove trailing comma
                    if (rincianobat.endsWith(",")) {
                        rincianobat = rincianobat.substring(0, rincianobat.length() - 1);
                    }

                    Sequel.menyimpan("temporary_resep", 
                        "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                        38, 
                        new String[]{
                            "" + i,
                            rsracikan.getString("nama_racik") + " (" + rincianobat + ")",
                            rsracikan.getString("aturan_pakai"),
                            rsracikan.getString("jml_dr"),
                            rsracikan.getString("nm_racik"),
                            "","","","","","","","","","","","","","","","","","","","","","","","","","","","","","","","",
                            akses.getalamatip()
                        }
                    );
                    i++;
                }
                rsracikan.close();
            } finally {
                psracikan.close();
            }

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("emailrs", akses.getemailrs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Data pasien dan resep
            param.put("norawat", noRawat);
            param.put("pasien", nmPasien);
            param.put("norm", noRM);
            param.put("peresep", nmDokter);
            param.put("noresep", noResep);
            param.put("tanggal", Valid.SetTgl3(tglPerawatan));
            param.put("jam", jam);
            param.put("tanggallahir", Sequel.cariIsi("select DATE_FORMAT(tgl_lahir,'%d-%m-%Y') as tgl_lahir from pasien where no_rkm_medis=?", noRM));
            param.put("umur", Sequel.cariIsi("select umur from pasien where no_rkm_medis=?", noRM));

            // Jenis kelamin
            String tmpJk = Sequel.cariIsi("select jk from pasien where no_rkm_medis=?", noRM);
            if ("L".equals(tmpJk)) {
                tmpJk = "LAKI-LAKI";
            } else if ("P".equals(tmpJk)) {
                tmpJk = "PEREMPUAN";
            }
            param.put("Jk", tmpJk);

            // Data tambahan
            param.put("penanggung", Sequel.cariIsi(
                "select penjab.png_jawab from penjab where penjab.kd_pj=?",
                Sequel.cariIsi("select reg_periksa.kd_pj from reg_periksa where reg_periksa.no_rawat=?", noRawat)
            ));
            param.put("alamat", Sequel.cariIsi("select almt_pj from reg_periksa where no_rawat=?", noRawat));
            param.put("noijnpraktek", Sequel.cariIsi("select no_ijn_praktek from dokter where kd_dokter=?", kdDokter));
            param.put("berat", Sequel.cariIsi("SELECT berat FROM pemeriksaan_ralan WHERE no_rawat=?", noRawat));
            param.put("tinggi", Sequel.cariIsi("SELECT tinggi FROM pemeriksaan_ralan WHERE no_rawat=?", noRawat));
            param.put("alergi", Sequel.cariIsi("select alergi from pemeriksaan_ralan where no_rawat=?", noRawat));

            // Diagnosa
            String diagnosa = Sequel.cariIsi(
                "select concat(diagnosa_pasien.kd_penyakit,' ',penyakit.nm_penyakit) " +
                "from diagnosa_pasien " +
                "inner join reg_periksa on diagnosa_pasien.no_rawat=reg_periksa.no_rawat " +
                "inner join penyakit on diagnosa_pasien.kd_penyakit=penyakit.kd_penyakit " +
                "where diagnosa_pasien.no_rawat=? and diagnosa_pasien.prioritas='1'", 
                noRawat
            );

            if (diagnosa == null || diagnosa.isEmpty()) {
                diagnosa = Sequel.cariIsi("select diagnosa_awal from kamar_inap where no_rawat=?", noRawat);
            }
            param.put("diagnosa", diagnosa);

            // Data kamar/poli
            String kamar = Sequel.cariIsi(
                "select ifnull(kd_kamar,'') from kamar_inap where no_rawat=? order by tgl_masuk desc limit 1", noRawat
            );
            String namakamar;
            String labelKamar;

            if (!kamar.equals("")) {
                namakamar = kamar + ", " + Sequel.cariIsi(
                    "select nm_bangsal from bangsal inner join kamar on bangsal.kd_bangsal=kamar.kd_bangsal " +
                    "where kamar.kd_kamar=?", kamar
                );
                labelKamar = "Kamar";
            } else {
                labelKamar = "Poli";
                namakamar = Sequel.cariIsi(
                    "select nm_poli from poliklinik inner join reg_periksa on poliklinik.kd_poli=reg_periksa.kd_poli " +
                    "where reg_periksa.no_rawat=?", noRawat
                );
            }
            param.put("kamar", labelKamar);
            param.put("namakamar", namakamar);

            // Digital signature - Dokter
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                kdDokter
            );
            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokter +
                "\nID " + (finger.equals("") ? kdDokter : finger) +
                "\n" + Valid.SetTgl3(tglPerawatan)
            );

            // Digital signature - Petugas Farmasi
            String namaNIP = Sequel.cariIsi(
                "SELECT CONCAT(pegawai.nama, ', ', pegawai.nik) " +
                "FROM telaah_farmasi " +
                "INNER JOIN pegawai ON telaah_farmasi.nip = pegawai.nik " +
                "WHERE telaah_farmasi.no_resep=?", 
                noResep
            );
            param.put("finger2", 
                "Dikeluarkan di " + akses.getnamars() + 
                ", Kabupaten/Kota " + akses.getkabupatenrs() + "\n" +
                "Ditandatangani secara elektronik oleh\n" +
                "ID " + namaNIP + "\n" +
                Valid.SetTgl3(tglPerawatan)
            );
            param.put("nama_pegawai", Sequel.cariIsi(
                "SELECT pegawai.nama FROM telaah_farmasi " +
                "INNER JOIN pegawai ON telaah_farmasi.nip = pegawai.nik " +
                "WHERE telaah_farmasi.no_resep=?", 
                noResep
            ));
            param.put("no_ijn_praktek", Sequel.cariIsi(
                "SELECT petugas.no_ijn_praktek FROM telaah_farmasi " +
                "INNER JOIN petugas ON telaah_farmasi.nip = petugas.nip " +
                "WHERE telaah_farmasi.no_resep=?", 
                noResep
            ));

            // Data telaah farmasi
            param.put("resep_identifikasi_pasien", Sequel.cariIsi("select resep_identifikasi_pasien from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_identifikasi_pasien", Sequel.cariIsi("select resep_ket_identifikasi_pasien from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_tepat_obat", Sequel.cariIsi("select resep_tepat_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_tepat_obat", Sequel.cariIsi("select resep_ket_tepat_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_tepat_dosis", Sequel.cariIsi("select resep_tepat_dosis from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_tepat_dosis", Sequel.cariIsi("select resep_ket_tepat_dosis from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_tepat_cara_pemberian", Sequel.cariIsi("select resep_tepat_cara_pemberian from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_tepat_cara_pemberian", Sequel.cariIsi("select resep_ket_tepat_cara_pemberian from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_tepat_waktu_pemberian", Sequel.cariIsi("select resep_tepat_waktu_pemberian from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_tepat_waktu_pemberian", Sequel.cariIsi("select resep_ket_tepat_waktu_pemberian from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ada_tidak_duplikasi_obat", Sequel.cariIsi("select resep_ada_tidak_duplikasi_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_ada_tidak_duplikasi_obat", Sequel.cariIsi("select resep_ket_ada_tidak_duplikasi_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_interaksi_obat", Sequel.cariIsi("select resep_interaksi_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_interaksi_obat", Sequel.cariIsi("select resep_ket_interaksi_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_kontra_indikasi_obat", Sequel.cariIsi("select resep_kontra_indikasi_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("resep_ket_kontra_indikasi_obat", Sequel.cariIsi("select resep_ket_kontra_indikasi_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("obat_tepat_pasien", Sequel.cariIsi("select obat_tepat_pasien from telaah_farmasi where no_resep=?", noResep));
            param.put("obat_tepat_obat", Sequel.cariIsi("select obat_tepat_obat from telaah_farmasi where no_resep=?", noResep));
            param.put("obat_tepat_dosis", Sequel.cariIsi("select obat_tepat_dosis from telaah_farmasi where no_resep=?", noResep));
            param.put("obat_tepat_cara_pemberian", Sequel.cariIsi("select obat_tepat_cara_pemberian from telaah_farmasi where no_resep=?", noResep));
            param.put("obat_tepat_waktu_pemberian", Sequel.cariIsi("select obat_tepat_waktu_pemberian from telaah_farmasi where no_resep=?", noResep));

            // Query untuk jasper report (ambil dari temporary_resep)
            String sql = "select * from temporary_resep where temporary_resep.temp37='" + akses.getalamatip() + "' order by temporary_resep.no";

            // Generate PDF
            String jasperFile = "report/rptResepTelaah.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "RESEP_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            System.out.println("✓ Resep/Telaah Farmasi PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Resep: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
   /**
 * Generate Report Resep Rawat Jalan
 * Adaptasi dari form Resep Ralan dengan detail obat dan racikan
 */
private String generateReportResepRalan(String noRawat) {
    PreparedStatement ps = null;
    ResultSet rs = null;
    PreparedStatement ps2 = null;
    ResultSet rs2 = null;
    PreparedStatement ps3 = null;
    ResultSet rs3 = null;

    try {
        // Cek apakah ada data resep ralan untuk no_rawat ini
        ps = koneksi.prepareStatement(
            "select count(*) as jml from resep_obat where no_rawat = ? and status='ralan'"
        );

        ps.setString(1, noRawat);
        rs = ps.executeQuery();

        if (rs.next() && rs.getInt("jml") == 0) {
            JOptionPane.showMessageDialog(null, 
                "Data resep rawat jalan tidak ditemukan untuk No. Rawat: " + noRawat, 
                "Warning", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Hapus data temporary lama untuk IP ini
        Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");

        // Ambil data resep rawat jalan
        ps = koneksi.prepareStatement(
            "select resep_obat.no_resep, resep_obat.tgl_peresepan, resep_obat.jam_peresepan, " +
            "resep_obat.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
            "resep_obat.kd_dokter, dokter.nm_dokter, " +
            "if(resep_obat.tgl_perawatan='0000-00-00','Belum Terlayani','Sudah Terlayani') as status, " +
            "poliklinik.nm_poli, resep_obat.status as status_asal, penjab.png_jawab " +
            "from resep_obat " +
            "inner join reg_periksa on resep_obat.no_rawat = reg_periksa.no_rawat " +
            "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
            "inner join dokter on resep_obat.kd_dokter = dokter.kd_dokter " +
            "inner join poliklinik on reg_periksa.kd_poli = poliklinik.kd_poli " +
            "inner join penjab on reg_periksa.kd_pj = penjab.kd_pj " +
            "where resep_obat.no_rawat = ? and resep_obat.status='ralan' " +
            "order by resep_obat.tgl_peresepan desc, resep_obat.jam_peresepan desc"
        );

        ps.setString(1, noRawat);
        rs = ps.executeQuery();

        int counter = 0;
        boolean hasData = false;

        while (rs.next()) {
            hasData = true;
            String noResep = rs.getString("no_resep");
            String tglPeresepan = rs.getString("tgl_peresepan");
            String jamPeresepan = rs.getString("jam_peresepan");
            String nmPoli = rs.getString("nm_poli");
            String status = rs.getString("status");
            String noRkmMedis = rs.getString("no_rkm_medis");
            String nmPasien = rs.getString("nm_pasien");
            String pngJawab = rs.getString("png_jawab");
            String nmDokter = rs.getString("nm_dokter");

            // Insert header resep - 38 elemen (index 0-37)
            Sequel.menyimpan("temporary_resep",
                "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                38, new String[]{
                    String.valueOf(counter++),  // 0
                    noResep,                    // 1 - temp1
                    tglPeresepan + " " + jamPeresepan, // 2 - temp2
                    nmPoli,                     // 3 - temp3
                    status,                     // 4 - temp4
                    noRawat + " " + noRkmMedis + " " + nmPasien + " (" + pngJawab + ")", // 5 - temp5
                    nmDokter,                   // 6 - temp6
                    "", "", "", "", "",         // 7-11
                    "", "", "", "", "",         // 12-16
                    "", "", "", "", "",         // 17-21
                    "", "", "", "", "",         // 22-26
                    "", "", "", "", "",         // 27-31
                    "", "", "", "", "",         // 32-36
                    akses.getalamatip()         // 37 - temp37
                });

            // Insert sub-header
            Sequel.menyimpan("temporary_resep",
                "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                38, new String[]{
                    String.valueOf(counter++),  // 0
                    "",                         // 1 - temp1
                    "",                         // 2 - temp2
                    "Jumlah",                   // 3 - temp3
                    "Kode Obat",                // 4 - temp4
                    "Nama Obat",                // 5 - temp5
                    "Aturan Pakai",             // 6 - temp6
                    "", "", "", "", "",         // 7-11
                    "", "", "", "", "",         // 12-16
                    "", "", "", "", "",         // 17-21
                    "", "", "", "", "",         // 22-26
                    "", "", "", "", "",         // 27-31
                    "", "", "", "", "",         // 32-36
                    akses.getalamatip()         // 37 - temp37
                });

            // Ambil detail obat biasa (resep_dokter)
            ps2 = koneksi.prepareStatement(
                "select databarang.kode_brng, databarang.nama_brng, resep_dokter.jml, " +
                "databarang.kode_sat, resep_dokter.aturan_pakai " +
                "from resep_dokter " +
                "inner join databarang on resep_dokter.kode_brng = databarang.kode_brng " +
                "where resep_dokter.no_resep = ? " +
                "order by databarang.kode_brng"
            );

            try {
                ps2.setString(1, noResep);
                rs2 = ps2.executeQuery();

                while (rs2.next()) {
                    String jml = rs2.getString("jml") + " " + rs2.getString("kode_sat");
                    String kodeBrng = rs2.getString("kode_brng");
                    String namaBrng = rs2.getString("nama_brng");
                    String aturanPakai = rs2.getString("aturan_pakai");

                    Sequel.menyimpan("temporary_resep",
                        "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                        38, new String[]{
                            String.valueOf(counter++),  // 0
                            "",                         // 1 - temp1
                            "",                         // 2 - temp2
                            jml,                        // 3 - temp3
                            kodeBrng,                   // 4 - temp4
                            namaBrng,                   // 5 - temp5
                            aturanPakai,                // 6 - temp6
                            "", "", "", "", "",         // 7-11
                            "", "", "", "", "",         // 12-16
                            "", "", "", "", "",         // 17-21
                            "", "", "", "", "",         // 22-26
                            "", "", "", "", "",         // 27-31
                            "", "", "", "", "",         // 32-36
                            akses.getalamatip()         // 37 - temp37
                        });
                }
            } catch (Exception e) {
                System.out.println("Error detail obat: " + e);
            } finally {
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
            }

            // Ambil detail racikan (resep_dokter_racikan)
            ps2 = koneksi.prepareStatement(
                "select resep_dokter_racikan.no_racik, resep_dokter_racikan.nama_racik, " +
                "resep_dokter_racikan.kd_racik, metode_racik.nm_racik as metode, " +
                "resep_dokter_racikan.jml_dr, resep_dokter_racikan.aturan_pakai, " +
                "resep_dokter_racikan.keterangan " +
                "from resep_dokter_racikan " +
                "inner join metode_racik on resep_dokter_racikan.kd_racik = metode_racik.kd_racik " +
                "where resep_dokter_racikan.no_resep = ?"
            );

            try {
                ps2.setString(1, noResep);
                rs2 = ps2.executeQuery();

                while (rs2.next()) {
                    String noRacik = rs2.getString("no_racik");
                    String namaRacik = rs2.getString("nama_racik");
                    String jmlDr = rs2.getString("jml_dr") + " " + rs2.getString("metode");
                    String aturanPakai = rs2.getString("aturan_pakai");

                    // Insert header racikan
                    Sequel.menyimpan("temporary_resep",
                        "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                        38, new String[]{
                            String.valueOf(counter++),  // 0
                            "",                         // 1 - temp1
                            "",                         // 2 - temp2
                            jmlDr,                      // 3 - temp3
                            "No.Racik : " + noRacik,    // 4 - temp4
                            namaRacik,                  // 5 - temp5
                            aturanPakai,                // 6 - temp6
                            "", "", "", "", "",         // 7-11
                            "", "", "", "", "",         // 12-16
                            "", "", "", "", "",         // 17-21
                            "", "", "", "", "",         // 22-26
                            "", "", "", "", "",         // 27-31
                            "", "", "", "", "",         // 32-36
                            akses.getalamatip()         // 37 - temp37
                        });

                    // Ambil detail obat dalam racikan
                    ps3 = koneksi.prepareStatement(
                        "select databarang.kode_brng, databarang.nama_brng, " +
                        "resep_dokter_racikan_detail.jml, databarang.kode_sat " +
                        "from resep_dokter_racikan_detail " +
                        "inner join databarang on resep_dokter_racikan_detail.kode_brng = databarang.kode_brng " +
                        "where resep_dokter_racikan_detail.no_resep = ? " +
                        "and resep_dokter_racikan_detail.no_racik = ? " +
                        "order by databarang.kode_brng"
                    );

                    try {
                        ps3.setString(1, noResep);
                        ps3.setString(2, noRacik);
                        rs3 = ps3.executeQuery();

                        while (rs3.next()) {
                            String jml = "   " + rs3.getString("jml") + " " + rs3.getString("kode_sat");
                            String kodeBrng = "   " + rs3.getString("kode_brng");
                            String namaBrng = "   " + rs3.getString("nama_brng");

                            Sequel.menyimpan("temporary_resep",
                                "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                                38, new String[]{
                                    String.valueOf(counter++),  // 0
                                    "",                         // 1 - temp1
                                    "",                         // 2 - temp2
                                    jml,                        // 3 - temp3
                                    kodeBrng,                   // 4 - temp4
                                    namaBrng,                   // 5 - temp5
                                    "",                         // 6 - temp6
                                    "", "", "", "", "",         // 7-11
                                    "", "", "", "", "",         // 12-16
                                    "", "", "", "", "",         // 17-21
                                    "", "", "", "", "",         // 22-26
                                    "", "", "", "", "",         // 27-31
                                    "", "", "", "", "",         // 32-36
                                    akses.getalamatip()         // 37 - temp37
                                });
                        }
                    } catch (Exception e) {
                        System.out.println("Error detail racikan: " + e);
                    } finally {
                        if (rs3 != null) rs3.close();
                        if (ps3 != null) ps3.close();
                    }
                }
            } catch (Exception e) {
                System.out.println("Error racikan: " + e);
            } finally {
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
            }
        }

        if (!hasData) {
            JOptionPane.showMessageDialog(null, 
                "Tidak ada data resep rawat jalan yang berhasil diproses", 
                "Warning", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Setup parameter
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());
        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

        // Query untuk jasper report
        String sql = "select * from temporary_resep " +
                    "where temporary_resep.temp37='" + akses.getalamatip() + "' " +
                    "order by temporary_resep.no";

        // Generate PDF
        String jasperFile = "report/rptDaftarResep.jasper";

        String timestamp = String.valueOf(System.currentTimeMillis());
        String outputPath = tempFolder + File.separator + 
                           "RESEPRALAN_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

        generatePdfToFile(jasperFile, sql, param, outputPath);

        // Cleanup temporary table
        Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");

        System.out.println("✓ Resep Rawat Jalan PDF saved: " + outputPath);
        return outputPath;

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, 
            "Error generate Resep Rawat Jalan: " + e.getMessage(), 
            "Error", JOptionPane.ERROR_MESSAGE);

        // Cleanup on error
        try {
            Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");
        } catch (Exception ex) {}

        return null;
    } finally {
        try {
            if (rs3 != null) rs3.close();
            if (ps3 != null) ps3.close();
            if (rs2 != null) rs2.close();
            if (ps2 != null) ps2.close();
            if (rs != null) rs.close();
            if (ps != null) ps.close();
        } catch (Exception e) {
            System.err.println("Error closing resources: " + e);
        }
    }
}

    /**
    * Generate Report Resep Rawat Inap
    * Adaptasi dari form Permintaan Resep dengan detail obat dan racikan
    */
    private String generateReportResepRanap(String noRawat) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        PreparedStatement ps2 = null;
        ResultSet rs2 = null;
        PreparedStatement ps3 = null;
        ResultSet rs3 = null;

        try {
            // Cek apakah ada data resep untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select count(*) as jml from resep_obat where no_rawat = ? and status='ranap'"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (rs.next() && rs.getInt("jml") == 0) {
                JOptionPane.showMessageDialog(null, 
                    "Data resep rawat inap tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Hapus data temporary lama untuk IP ini
            Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");

            // Ambil data resep dengan detail kamar
            ps = koneksi.prepareStatement(
                "select resep_obat.no_resep, resep_obat.tgl_peresepan, resep_obat.jam_peresepan, " +
                "resep_obat.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                "resep_obat.kd_dokter, dokter.nm_dokter, " +
                "if(resep_obat.tgl_perawatan='0000-00-00','Belum Terlayani','Sudah Terlayani') as status, " +
                "bangsal.nm_bangsal, resep_obat.status as status_asal, penjab.png_jawab " +
                "from resep_obat " +
                "inner join reg_periksa on resep_obat.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join dokter on resep_obat.kd_dokter = dokter.kd_dokter " +
                "inner join penjab on reg_periksa.kd_pj = penjab.kd_pj " +
                "inner join kamar_inap on kamar_inap.no_rawat = resep_obat.no_rawat " +
                "  and concat(resep_obat.tgl_peresepan, ' ', resep_obat.jam_peresepan) >= concat(kamar_inap.tgl_masuk, ' ', kamar_inap.jam_masuk) " +
                "  and (concat(resep_obat.tgl_peresepan, ' ', resep_obat.jam_peresepan) <= concat(kamar_inap.tgl_keluar, ' ', kamar_inap.jam_keluar) " +
                "       or kamar_inap.tgl_keluar is null or kamar_inap.tgl_keluar = '') " +
                "inner join kamar on kamar_inap.kd_kamar = kamar.kd_kamar " +
                "inner join bangsal on kamar.kd_bangsal = bangsal.kd_bangsal " +
                "where resep_obat.no_rawat = ? and resep_obat.status='ranap' " +
                "group by resep_obat.no_resep " +
                "order by resep_obat.tgl_peresepan desc, resep_obat.jam_peresepan desc"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            int counter = 0;

            while (rs.next()) {
                String noResep = rs.getString("no_resep");
                String tglPeresepan = rs.getString("tgl_peresepan");
                String jamPeresepan = rs.getString("jam_peresepan");
                String nmBangsal = rs.getString("nm_bangsal");
                String status = rs.getString("status");
                String noRkmMedis = rs.getString("no_rkm_medis");
                String nmPasien = rs.getString("nm_pasien");
                String pngJawab = rs.getString("png_jawab");
                String nmDokter = rs.getString("nm_dokter");

                // Insert header resep - PERBAIKAN: 38 elemen (index 0-37)
                Sequel.menyimpan("temporary_resep",
                    "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                    38, new String[]{
                        String.valueOf(counter++),  // 0
                        noResep,                    // 1 - temp1
                        tglPeresepan + " " + jamPeresepan, // 2 - temp2
                        nmBangsal,                  // 3 - temp3
                        status,                     // 4 - temp4
                        noRawat + " " + noRkmMedis + " " + nmPasien + " (" + pngJawab + ")", // 5 - temp5
                        nmDokter,                   // 6 - temp6
                        "", "", "", "", "",         // 7-11
                        "", "", "", "", "",         // 12-16
                        "", "", "", "", "",         // 17-21
                        "", "", "", "", "",         // 22-26
                        "", "", "", "", "",         // 27-31
                        "", "", "", "", "",         // 32-36
                        akses.getalamatip()         // 37 - temp37
                    });

                // Insert sub-header
                Sequel.menyimpan("temporary_resep",
                    "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                    38, new String[]{
                        String.valueOf(counter++),  // 0
                        "",                         // 1 - temp1
                        "",                         // 2 - temp2
                        "Jumlah",                   // 3 - temp3
                        "Kode Obat",                // 4 - temp4
                        "Nama Obat",                // 5 - temp5
                        "Aturan Pakai",             // 6 - temp6
                        "", "", "", "", "",         // 7-11
                        "", "", "", "", "",         // 12-16
                        "", "", "", "", "",         // 17-21
                        "", "", "", "", "",         // 22-26
                        "", "", "", "", "",         // 27-31
                        "", "", "", "", "",         // 32-36
                        akses.getalamatip()         // 37 - temp37
                    });

                // Ambil detail obat biasa (resep_dokter)
                ps2 = koneksi.prepareStatement(
                    "select databarang.kode_brng, databarang.nama_brng, resep_dokter.jml, " +
                    "databarang.kode_sat, resep_dokter.aturan_pakai " +
                    "from resep_dokter " +
                    "inner join databarang on resep_dokter.kode_brng = databarang.kode_brng " +
                    "where resep_dokter.no_resep = ? " +
                    "order by databarang.kode_brng"
                );

                try {
                    ps2.setString(1, noResep);
                    rs2 = ps2.executeQuery();

                    while (rs2.next()) {
                        String jml = rs2.getString("jml") + " " + rs2.getString("kode_sat");
                        String kodeBrng = rs2.getString("kode_brng");
                        String namaBrng = rs2.getString("nama_brng");
                        String aturanPakai = rs2.getString("aturan_pakai");

                        Sequel.menyimpan("temporary_resep",
                            "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                            38, new String[]{
                                String.valueOf(counter++),  // 0
                                "",                         // 1 - temp1
                                "",                         // 2 - temp2
                                jml,                        // 3 - temp3
                                kodeBrng,                   // 4 - temp4
                                namaBrng,                   // 5 - temp5
                                aturanPakai,                // 6 - temp6
                                "", "", "", "", "",         // 7-11
                                "", "", "", "", "",         // 12-16
                                "", "", "", "", "",         // 17-21
                                "", "", "", "", "",         // 22-26
                                "", "", "", "", "",         // 27-31
                                "", "", "", "", "",         // 32-36
                                akses.getalamatip()         // 37 - temp37
                            });
                    }
                } catch (Exception e) {
                    System.out.println("Error detail obat: " + e);
                } finally {
                    if (rs2 != null) rs2.close();
                    if (ps2 != null) ps2.close();
                }

                // Ambil detail racikan (resep_dokter_racikan)
                ps2 = koneksi.prepareStatement(
                    "select resep_dokter_racikan.no_racik, resep_dokter_racikan.nama_racik, " +
                    "resep_dokter_racikan.kd_racik, metode_racik.nm_racik as metode, " +
                    "resep_dokter_racikan.jml_dr, resep_dokter_racikan.aturan_pakai, " +
                    "resep_dokter_racikan.keterangan " +
                    "from resep_dokter_racikan " +
                    "inner join metode_racik on resep_dokter_racikan.kd_racik = metode_racik.kd_racik " +
                    "where resep_dokter_racikan.no_resep = ?"
                );

                try {
                    ps2.setString(1, noResep);
                    rs2 = ps2.executeQuery();

                    while (rs2.next()) {
                        String noRacik = rs2.getString("no_racik");
                        String namaRacik = rs2.getString("nama_racik");
                        String jmlDr = rs2.getString("jml_dr") + " " + rs2.getString("metode");
                        String aturanPakai = rs2.getString("aturan_pakai");

                        // Insert header racikan
                        Sequel.menyimpan("temporary_resep",
                            "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                            38, new String[]{
                                String.valueOf(counter++),  // 0
                                "",                         // 1 - temp1
                                "",                         // 2 - temp2
                                jmlDr,                      // 3 - temp3
                                "No.Racik : " + noRacik,    // 4 - temp4
                                namaRacik,                  // 5 - temp5
                                aturanPakai,                // 6 - temp6
                                "", "", "", "", "",         // 7-11
                                "", "", "", "", "",         // 12-16
                                "", "", "", "", "",         // 17-21
                                "", "", "", "", "",         // 22-26
                                "", "", "", "", "",         // 27-31
                                "", "", "", "", "",         // 32-36
                                akses.getalamatip()         // 37 - temp37
                            });

                        // Ambil detail obat dalam racikan
                        ps3 = koneksi.prepareStatement(
                            "select databarang.kode_brng, databarang.nama_brng, " +
                            "resep_dokter_racikan_detail.jml, databarang.kode_sat " +
                            "from resep_dokter_racikan_detail " +
                            "inner join databarang on resep_dokter_racikan_detail.kode_brng = databarang.kode_brng " +
                            "where resep_dokter_racikan_detail.no_resep = ? " +
                            "and resep_dokter_racikan_detail.no_racik = ? " +
                            "order by databarang.kode_brng"
                        );

                        try {
                            ps3.setString(1, noResep);
                            ps3.setString(2, noRacik);
                            rs3 = ps3.executeQuery();

                            while (rs3.next()) {
                                String jml = "   " + rs3.getString("jml") + " " + rs3.getString("kode_sat");
                                String kodeBrng = "   " + rs3.getString("kode_brng");
                                String namaBrng = "   " + rs3.getString("nama_brng");

                                Sequel.menyimpan("temporary_resep",
                                    "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                                    38, new String[]{
                                        String.valueOf(counter++),  // 0
                                        "",                         // 1 - temp1
                                        "",                         // 2 - temp2
                                        jml,                        // 3 - temp3
                                        kodeBrng,                   // 4 - temp4
                                        namaBrng,                   // 5 - temp5
                                        "",                         // 6 - temp6
                                        "", "", "", "", "",         // 7-11
                                        "", "", "", "", "",         // 12-16
                                        "", "", "", "", "",         // 17-21
                                        "", "", "", "", "",         // 22-26
                                        "", "", "", "", "",         // 27-31
                                        "", "", "", "", "",         // 32-36
                                        akses.getalamatip()         // 37 - temp37
                                    });
                            }
                        } catch (Exception e) {
                            System.out.println("Error detail racikan: " + e);
                        } finally {
                            if (rs3 != null) rs3.close();
                            if (ps3 != null) ps3.close();
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Error racikan: " + e);
                } finally {
                    if (rs2 != null) rs2.close();
                    if (ps2 != null) ps2.close();
                }
            }

            if (counter == 0) {
                JOptionPane.showMessageDialog(null, 
                    "Tidak ada data resep rawat inap yang berhasil diproses", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Query untuk jasper report
            String sql = "select * from temporary_resep " +
                        "where temporary_resep.temp37='" + akses.getalamatip() + "' " +
                        "order by temporary_resep.no";

            // Generate PDF
            String jasperFile = "report/rptDaftarResep2.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "RESEPRANAP_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            // Cleanup temporary table
            Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");

            System.out.println("✓ Resep Rawat Inap PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Resep Rawat Inap: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);

            // Cleanup on error
            try {
                Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");
            } catch (Exception ex) {}

            return null;
        } finally {
            try {
                if (rs3 != null) rs3.close();
                if (ps3 != null) ps3.close();
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }
    
    /**
    * Generate Report Resep Pulang
    * Adaptasi dari form Permintaan Resep Pulang dengan detail obat
    */
    private String generateReportResepPulang(String noRawat) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        PreparedStatement ps2 = null;
        ResultSet rs2 = null;

        try {
            // Cek apakah ada data permintaan resep pulang untuk no_rawat ini
            ps = koneksi.prepareStatement(
                "select count(*) as jml from permintaan_resep_pulang where no_rawat = ?"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            if (rs.next() && rs.getInt("jml") == 0) {
                JOptionPane.showMessageDialog(null, 
                    "Data permintaan resep pulang tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Hapus data temporary lama untuk IP ini
            Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");

            // Ambil data permintaan resep pulang dengan detail kamar
            // Join mengikuti pola asli DlgDaftarPermintaanResepPulang: kamar_inap/kamar/bangsal
            // pakai LEFT JOIN (bukan INNER JOIN + syarat rentang tanggal), supaya data yang
            // kamar_inap-nya tidak match (mis. pasien ranap_gabung/pindah kamar) tetap ikut diproses.
            ps = koneksi.prepareStatement(
                "select permintaan_resep_pulang.no_permintaan, permintaan_resep_pulang.tgl_permintaan, " +
                "permintaan_resep_pulang.jam, permintaan_resep_pulang.no_rawat, pasien.no_rkm_medis, " +
                "pasien.nm_pasien, permintaan_resep_pulang.kd_dokter, dokter.nm_dokter, " +
                "if(permintaan_resep_pulang.status='Belum','Belum Terlayani','Sudah Terlayani') as status, " +
                "ifnull(bangsal.nm_bangsal,'Ranap Gabung') as nm_bangsal, permintaan_resep_pulang.status as status_asal, penjab.png_jawab " +
                "from permintaan_resep_pulang " +
                "inner join reg_periksa on permintaan_resep_pulang.no_rawat = reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "inner join dokter on permintaan_resep_pulang.kd_dokter = dokter.kd_dokter " +
                "left join kamar_inap on reg_periksa.no_rawat = kamar_inap.no_rawat " +
                "left join kamar on kamar_inap.kd_kamar = kamar.kd_kamar " +
                "left join bangsal on kamar.kd_bangsal = bangsal.kd_bangsal " +
                "inner join penjab on reg_periksa.kd_pj = penjab.kd_pj " +
                "where permintaan_resep_pulang.no_rawat = ? " +
                "group by permintaan_resep_pulang.no_permintaan " +
                "order by permintaan_resep_pulang.tgl_permintaan desc, permintaan_resep_pulang.jam desc"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            int counter = 0;
            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                String noPermintaan = rs.getString("no_permintaan");
                String tglPermintaan = rs.getString("tgl_permintaan");
                String jam = rs.getString("jam");
                String nmBangsal = rs.getString("nm_bangsal");
                String status = rs.getString("status");
                String noRkmMedis = rs.getString("no_rkm_medis");
                String nmPasien = rs.getString("nm_pasien");
                String pngJawab = rs.getString("png_jawab");
                String nmDokter = rs.getString("nm_dokter");

                // Insert header permintaan - PERBAIKAN: 38 elemen (index 0-37)
                Sequel.menyimpan("temporary_resep",
                    "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                    38, new String[]{
                        String.valueOf(counter++),  // 0
                        noPermintaan,               // 1 - temp1
                        tglPermintaan + " " + jam,  // 2 - temp2
                        nmBangsal,                  // 3 - temp3
                        status,                     // 4 - temp4
                        noRawat + " " + noRkmMedis + " " + nmPasien + " (" + pngJawab + ")", // 5 - temp5
                        nmDokter,                   // 6 - temp6
                        "", "", "", "", "",         // 7-11
                        "", "", "", "", "",         // 12-16
                        "", "", "", "", "",         // 17-21
                        "", "", "", "", "",         // 22-26
                        "", "", "", "", "",         // 27-31
                        "", "", "", "", "",         // 32-36
                        akses.getalamatip()         // 37 - temp37
                    });

                // Insert sub-header
                Sequel.menyimpan("temporary_resep",
                    "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                    38, new String[]{
                        String.valueOf(counter++),  // 0
                        "",                         // 1 - temp1
                        "",                         // 2 - temp2
                        "Jumlah",                   // 3 - temp3
                        "Kode Obat",                // 4 - temp4
                        "Nama Obat",                // 5 - temp5
                        "Aturan Pakai",             // 6 - temp6
                        "", "", "", "", "",         // 7-11
                        "", "", "", "", "",         // 12-16
                        "", "", "", "", "",         // 17-21
                        "", "", "", "", "",         // 22-26
                        "", "", "", "", "",         // 27-31
                        "", "", "", "", "",         // 32-36
                        akses.getalamatip()         // 37 - temp37
                    });

                // Ambil detail obat resep pulang
                ps2 = koneksi.prepareStatement(
                    "select databarang.kode_brng, databarang.nama_brng, " +
                    "detail_permintaan_resep_pulang.jml, databarang.kode_sat, " +
                    "detail_permintaan_resep_pulang.dosis " +
                    "from detail_permintaan_resep_pulang " +
                    "inner join databarang on detail_permintaan_resep_pulang.kode_brng = databarang.kode_brng " +
                    "where detail_permintaan_resep_pulang.no_permintaan = ? " +
                    "order by databarang.kode_brng"
                );

                try {
                    ps2.setString(1, noPermintaan);
                    rs2 = ps2.executeQuery();

                    while (rs2.next()) {
                        String jml = rs2.getString("jml") + " " + rs2.getString("kode_sat");
                        String kodeBrng = rs2.getString("kode_brng");
                        String namaBrng = rs2.getString("nama_brng");
                        String dosis = rs2.getString("dosis");

                        Sequel.menyimpan("temporary_resep",
                            "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
                            38, new String[]{
                                String.valueOf(counter++),  // 0
                                "",                         // 1 - temp1
                                "",                         // 2 - temp2
                                jml,                        // 3 - temp3
                                kodeBrng,                   // 4 - temp4
                                namaBrng,                   // 5 - temp5
                                dosis,                      // 6 - temp6
                                "", "", "", "", "",         // 7-11
                                "", "", "", "", "",         // 12-16
                                "", "", "", "", "",         // 17-21
                                "", "", "", "", "",         // 22-26
                                "", "", "", "", "",         // 27-31
                                "", "", "", "", "",         // 32-36
                                akses.getalamatip()         // 37 - temp37
                            });
                    }
                } catch (Exception e) {
                    System.out.println("Error detail resep pulang: " + e);
                } finally {
                    if (rs2 != null) rs2.close();
                    if (ps2 != null) ps2.close();
                }
            }

            if (!hasData) {
                JOptionPane.showMessageDialog(null, 
                    "Tidak ada data permintaan resep pulang yang berhasil diproses", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Query untuk jasper report
            String sql = "select * from temporary_resep " +
                        "where temporary_resep.temp37='" + akses.getalamatip() + "' " +
                        "order by temporary_resep.no";

            // Generate PDF
            String jasperFile = "report/rptDaftarResepPulang.jasper";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "RESEPPULANG_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, sql, param, outputPath);

            // Cleanup temporary table
            Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");

            System.out.println("✓ Resep Pulang PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Resep Pulang: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);

            // Cleanup on error
            try {
                Sequel.queryu("delete from temporary_resep where temp37='" + akses.getalamatip() + "'");
            } catch (Exception ex) {}

            return null;
        } finally {
            try {
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }
    
    /**
    * Generate Report Catatan Pemberian Obat
    * Print per tanggal dan per unit (multiple PDF files)
    */
    private List<String> generatedCatatanObatFiles = new ArrayList<>(); // Class variable untuk menyimpan semua file

    private String generateReportCatatanPemberianObat(String noRawat) {
        generatedCatatanObatFiles.clear(); // Reset list
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            // Ambil semua kombinasi tanggal dan unit untuk pasien ini
            ps = koneksi.prepareStatement(
                "SELECT DISTINCT tgl_pemberian, nm_unit " +
                "FROM pemberian_obat " +
                "WHERE no_rawat = ? " +
                "ORDER BY tgl_pemberian ASC, nm_unit ASC"
            );

            ps.setString(1, noRawat);
            rs = ps.executeQuery();

            List<Map<String, String>> dataList = new ArrayList<>();
            while (rs.next()) {
                Map<String, String> data = new HashMap<>();
                data.put("tanggal", rs.getString("tgl_pemberian"));
                data.put("unit", rs.getString("nm_unit"));
                dataList.add(data);
            }

            if (dataList.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Data pemberian obat tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            System.out.println("\n=== GENERATE CATATAN PEMBERIAN OBAT ===");
            System.out.println("No. Rawat: " + noRawat);
            System.out.println("Ditemukan " + dataList.size() + " lembar catatan pemberian obat:");

            // Generate PDF untuk setiap kombinasi tanggal + unit
            int counter = 1;
            int successCount = 0;

            for (Map<String, String> data : dataList) {
                String tglBeri = data.get("tanggal");
                String nmUnit = data.get("unit");

                System.out.println("\n[" + counter + "/" + dataList.size() + "] " +
                                 "Tanggal: " + tglBeri + ", Unit: " + nmUnit);

                String pdfPath = generateSingleReportCatatanObat(noRawat, tglBeri, nmUnit);
                if (pdfPath != null) {
                    generatedCatatanObatFiles.add(pdfPath);
                    successCount++;
                    System.out.println("  ✓ Berhasil: " + new File(pdfPath).getName());
                } else {
                    System.out.println("  ✗ Gagal generate");
                }
                counter++;
            }

            if (generatedCatatanObatFiles.isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "Gagal generate semua report pemberian obat", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            System.out.println("\n✓✓✓ SUMMARY ✓✓✓");
            System.out.println("Berhasil generate: " + successCount + "/" + dataList.size() + " file");
            System.out.println("Total file: " + generatedCatatanObatFiles.size());
            System.out.println("=====================================\n");

            // Return path pertama sebagai indikator sukses
            // Semua file bisa diakses melalui variabel generatedCatatanObatFiles
            return generatedCatatanObatFiles.get(0);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Catatan Pemberian Obat: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error closing resources: " + e);
            }
        }
    }

    /**
     * Method untuk mendapatkan semua file yang telah di-generate
     */
    public List<String> getGeneratedCatatanObatFiles() {
        return new ArrayList<>(generatedCatatanObatFiles);
    }

    /**
     * Generate single report untuk 1 tanggal dan 1 unit tertentu
     */
    private String generateSingleReportCatatanObat(String noRawat, String tglBeri, String nmUnit) {
        try {
            // Setup parameter dasar
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            param.put("ruangan", nmUnit);
            param.put("pemberian", "SEMUA JENIS PEMBERIAN OBAT");

            // Set parameter pelaksana per shift untuk tanggal dan unit ini
            String pelaksanaPagi = getPelaksanaByUnitAndShift(tglBeri, noRawat, nmUnit, "pagi");
            String pelaksanaSore = getPelaksanaByUnitAndShift(tglBeri, noRawat, nmUnit, "sore");
            String pelaksanaMalam = getPelaksanaByUnitAndShift(tglBeri, noRawat, nmUnit, "malam");
            String pelaksanaNonSift = getPelaksanaByUnitAndShift(tglBeri, noRawat, nmUnit, "-");

            param.put("pelaksana_pagi", pelaksanaPagi.isEmpty() ? "-" : nmUnit + " :\n" + pelaksanaPagi);
            param.put("pelaksana_sore", pelaksanaSore.isEmpty() ? "-" : nmUnit + " :\n" + pelaksanaSore);
            param.put("pelaksana_malam", pelaksanaMalam.isEmpty() ? "-" : nmUnit + " :\n" + pelaksanaMalam);
            param.put("pelaksana_nonsift", pelaksanaNonSift.isEmpty() ? "-" : nmUnit + " :\n" + pelaksanaNonSift);

            // Set parameter dobel cek
            setDobelCekParam(param, noRawat, tglBeri, nmUnit);

            // Generate Barcode untuk 10 Jam
            generateBarcodeParams(param, tglBeri, noRawat, nmUnit);

            // Build query untuk tanggal dan unit tertentu
            String query = buildReportQuery(noRawat, tglBeri, nmUnit);

            // Generate PDF dengan nama file yang unik per tanggal dan unit
            String jasperFile = "report/rptCatatanBeriObat.jasper";

            // Format tanggal untuk nama file (YYYYMMDD)
            String tglFormat = tglBeri.replace("-", "");

            // Format nama unit untuk nama file (hilangkan spasi dan karakter khusus)
            String unitFormat = nmUnit.replace(" ", "_")
                                      .replace("/", "_")
                                      .replace("\\", "_")
                                      .replace(":", "_")
                                      .replace(".", "_");

            String timestamp = String.valueOf(System.currentTimeMillis());

            // Format nama file: CATATANOBAT_[norawat]_[tanggal]_[unit]_[timestamp].pdf
            String outputPath = tempFolder + File.separator + 
                               "CATATANOBAT_" + noRawat.replace("/", "_") + 
                               "_" + tglFormat + 
                               "_" + unitFormat + 
                               "_" + timestamp + ".pdf";

            generatePdfToFile(jasperFile, query, param, outputPath);

            return outputPath;

        } catch (Exception e) {
            System.err.println("Error generateSingleReportCatatanObat: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Method untuk mendapatkan info pelaksana per unit dan shift tertentu
    private String getPelaksanaByUnitAndShift(String tglBeri, String noRawat, String nmUnit, String shift) {
        StringBuilder result = new StringBuilder();
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            String sql = "SELECT pp.sift, " +
                "pg1.nama as nama1, pg2.nama as nama2, pg3.nama as nama3, pg4.nama as nama4, " +
                "pg5.nama as nama5, pg6.nama as nama6, pg7.nama as nama7, pg8.nama as nama8, " +
                "pg9.nama as nama9, pg10.nama as nama10 " +
                "FROM pelaksana_pemberian_obat pp " +
                "LEFT JOIN pegawai pg1 ON pg1.nik=pp.nip_petugas_jam1 AND pp.nip_petugas_jam1<>'-' " +
                "LEFT JOIN pegawai pg2 ON pg2.nik=pp.nip_petugas_jam2 AND pp.nip_petugas_jam2<>'-' " +
                "LEFT JOIN pegawai pg3 ON pg3.nik=pp.nip_petugas_jam3 AND pp.nip_petugas_jam3<>'-' " +
                "LEFT JOIN pegawai pg4 ON pg4.nik=pp.nip_petugas_jam4 AND pp.nip_petugas_jam4<>'-' " +
                "LEFT JOIN pegawai pg5 ON pg5.nik=pp.nip_petugas_jam5 AND pp.nip_petugas_jam5<>'-' " +
                "LEFT JOIN pegawai pg6 ON pg6.nik=pp.nip_petugas_jam6 AND pp.nip_petugas_jam6<>'-' " +
                "LEFT JOIN pegawai pg7 ON pg7.nik=pp.nip_petugas_jam7 AND pp.nip_petugas_jam7<>'-' " +
                "LEFT JOIN pegawai pg8 ON pg8.nik=pp.nip_petugas_jam8 AND pp.nip_petugas_jam8<>'-' " +
                "LEFT JOIN pegawai pg9 ON pg9.nik=pp.nip_petugas_jam9 AND pp.nip_petugas_jam9<>'-' " +
                "LEFT JOIN pegawai pg10 ON pg10.nik=pp.nip_petugas_jam10 AND pp.nip_petugas_jam10<>'-' " +
                "WHERE pp.no_rawat=? AND pp.tgl_pemberian=? AND pp.nm_unit=? " +
                "AND (pp.sift=? OR (pp.sift IS NULL AND ?='-') OR (pp.sift='' AND ?='-')) " +
                "ORDER BY pp.waktu_simpan";

            ps = koneksi.prepareStatement(sql);
            ps.setString(1, noRawat);
            ps.setString(2, tglBeri);
            ps.setString(3, nmUnit);
            ps.setString(4, shift);
            ps.setString(5, shift);
            ps.setString(6, shift);

            rs = ps.executeQuery();

            while (rs.next()) {
                for (int i = 1; i <= 10; i++) {
                    String namaPetugas = rs.getString("nama" + i);
                    if (namaPetugas != null && !namaPetugas.trim().isEmpty()) {
                        result.append("Petugas (Jam ").append(i).append(") : ")
                              .append(namaPetugas).append("\n");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error getPelaksanaByUnitAndShift: " + e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception ex) {}
        }

        return result.toString();
    }

    // Method untuk set parameter dobel cek untuk tanggal dan unit tertentu
    private void setDobelCekParam(Map<String, Object> param, String noRawat, String tglBeri, String nmUnit) {
        String whereClause = "where no_rawat='" + noRawat + "' " +
                            "and tgl_pemberian='" + tglBeri + "' " +
                            "and nm_unit='" + nmUnit + "' " +
                            "and cek_dobel='ya'";

        if (Sequel.cariInteger("select count(-1) from pemberian_obat " + whereClause) == 0) {
            param.put("dobel_cek", "");
        } else {
            StringBuilder dobelCekData = new StringBuilder();
            PreparedStatement ps = null;
            ResultSet rs = null;

            try {
                ps = koneksi.prepareStatement(
                    "select distinct nama_obat, dosis, cara_pemberian " +
                    "from pemberian_obat " + whereClause + 
                    " order by nama_obat"
                );
                rs = ps.executeQuery();

                while (rs.next()) {
                    dobelCekData.append("- ").append(rs.getString("nama_obat"))
                               .append(" (").append(rs.getString("dosis")).append(") ")
                               .append(rs.getString("cara_pemberian")).append("\n");
                }
            } catch (Exception e) {
                System.out.println("Error setDobelCekParam: " + e);
            } finally {
                try {
                    if (rs != null) rs.close();
                    if (ps != null) ps.close();
                } catch (Exception ex) {}
            }

            param.put("dobel_cek", dobelCekData.toString());
        }
    }

    // Method untuk generate barcode parameters untuk tanggal dan unit tertentu
    private void generateBarcodeParams(Map<String, Object> param, String tglBeri, String noRawat, String nmUnit) {
        try {
            for (int jamKe = 1; jamKe <= 10; jamKe++) {
                String barcodeText = generateBarcodeText(tglBeri, noRawat, nmUnit, jamKe);
                param.put("barcode_jam" + jamKe, barcodeText);
            }
        } catch (Exception e) {
            System.out.println("Error generateBarcodeParams: " + e);
            for (int i = 1; i <= 10; i++) {
                param.put("barcode_jam" + i, "");
            }
        }
    }

    // Method untuk generate text barcode per jam
    private String generateBarcodeText(String tglBeri, String noRawat, String nmUnit, int jamKe) {
        StringBuilder barcodeText = new StringBuilder();
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            String sql = "SELECT pp.sift, pg.nama " +
                         "FROM pelaksana_pemberian_obat pp " +
                         "INNER JOIN pegawai pg ON pg.nik=pp.nip_petugas_jam" + jamKe + " " +
                         "WHERE pp.no_rawat=? AND pp.tgl_pemberian=? AND pp.nm_unit=? " +
                         "AND pp.nip_petugas_jam" + jamKe + "<>'-' " +
                         "ORDER BY pp.waktu_simpan";

            ps = koneksi.prepareStatement(sql);
            ps.setString(1, noRawat);
            ps.setString(2, tglBeri);
            ps.setString(3, nmUnit);

            rs = ps.executeQuery();

            Map<String, List<String>> pelaksanaPerShift = new LinkedHashMap<>();

            while (rs.next()) {
                String shift = rs.getString("sift");
                String nama = rs.getString("nama");

                if (shift == null || shift.equals("-") || shift.trim().isEmpty()) {
                    shift = "Non-Shift";
                }

                if (!pelaksanaPerShift.containsKey(shift)) {
                    pelaksanaPerShift.put(shift, new ArrayList<>());
                }

                if (!pelaksanaPerShift.get(shift).contains(nama)) {
                    pelaksanaPerShift.get(shift).add(nama);
                }
            }

            if (pelaksanaPerShift.isEmpty()) {
                return null;
            }

            java.text.SimpleDateFormat inputFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            java.text.SimpleDateFormat outputFormat = new java.text.SimpleDateFormat("dd-MM-yyyy");
            String tglFormatted = outputFormat.format(inputFormat.parse(tglBeri));

            barcodeText.append("Dikeluarkan di ").append(akses.getnamars())
                       .append(", ").append(akses.getkabupatenrs()).append("\n");
            barcodeText.append("Tanggal Pemberian: ").append(tglFormatted).append("\n");
            barcodeText.append("Ditandatangani secara elektronik oleh:\n");

            for (Map.Entry<String, List<String>> entry : pelaksanaPerShift.entrySet()) {
                String shiftInfo = entry.getKey();
                List<String> namaPetugas = entry.getValue();

                barcodeText.append("- ");
                for (int i = 0; i < namaPetugas.size(); i++) {
                    barcodeText.append(namaPetugas.get(i));
                    if (i < namaPetugas.size() - 1) {
                        barcodeText.append(", ");
                    }
                }
                barcodeText.append(" (Shift ").append(shiftInfo).append(")\n");
            }

        } catch (Exception e) {
            System.out.println("Error generateBarcodeText jam " + jamKe + ": " + e);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception ex) {}
        }

        return barcodeText.toString();
    }

    // Method untuk build query report untuk tanggal dan unit tertentu
    private String buildReportQuery(String noRawat, String tglBeri, String nmUnit) {
        StringBuilder query = new StringBuilder();

        query.append("SELECT p.no_rkm_medis, p.nm_pasien, p.tgl_lahir, p.tmp_lahir, ")
             .append("po.no_rawat, po.nm_unit, po.jenis_obat, po.nama_obat, po.dosis, po.cara_pemberian rute, ")
             .append("concat('TANGGAL : ',date_format(po.tgl_pemberian, '%d-%m-%Y' )) tglberi, ");

        // Tambahkan kolom jam 1-10
        for (int i = 1; i <= 10; i++) {
            query.append("if(po.cek_jam").append(i).append("='ya',")
                 .append("concat(time_format(po.jadwal_pemberian").append(i > 1 ? i : "").append(",'%H:%i'),")
                 .append("if(po.ket").append(i).append("<>'',concat('\\n',po.ket").append(i).append("),'')),'') jam").append(i).append(", ");
        }

        query.append("po.jlh_sisa_obat ")
             .append("FROM pemberian_obat po ")
             .append("INNER JOIN reg_periksa rp ON rp.no_rawat=po.no_rawat ")
             .append("INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis ")
             .append("WHERE po.no_rawat='").append(noRawat).append("' ")
             .append("AND po.tgl_pemberian='").append(tglBeri).append("' ")
             .append("AND po.nm_unit='").append(nmUnit).append("' ")
             .append("ORDER BY po.waktu_simpan, po.nama_obat");

        return query.toString();
    }
    
    private String generateReportLaporanOperasi(String noRawat) {
        try {
            // Cek apakah ada data laporan operasi untuk no_rawat ini
            String cekData = Sequel.cariIsi(
                "select count(*) from laporan_operasi_casemix where no_rawat=?", 
                noRawat
            );

            if (cekData.equals("0")) {
                JOptionPane.showMessageDialog(null, 
                    "Data laporan operasi tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Ambil data untuk digital signature
            PreparedStatement psTemp = koneksi.prepareStatement(
                "select kddokterbedah, tanggal from laporan_operasi_casemix where no_rawat=? limit 1"
            );
            psTemp.setString(1, noRawat);
            ResultSet rsTemp = psTemp.executeQuery();

            String nip = "";
            String tanggal = "";

            if (rsTemp.next()) {
                nip = rsTemp.getString("kddokterbedah");
                tanggal = rsTemp.getString("tanggal");
            }
            rsTemp.close();
            psTemp.close();

            // Ambil nama petugas
            String namaPetugas = Sequel.cariIsi("select nama from pegawai where nik=?", nip);

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature petugas
            String finger2 = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",
                nip
            );

            param.put("finger2", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaPetugas +
                "\nID " + (finger2.equals("") ? nip : finger2) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // Query SQL (sama seperti di form asli)
            String sql =
                "SELECT reg_periksa.no_rawat, laporan_operasi_casemix.tanggal, laporan_operasi_casemix.kddokterbedah, laporan_operasi_casemix.kddokteranestesi, " +
                "laporan_operasi_casemix.asistenbedah, laporan_operasi_casemix.asistenanestesi, laporan_operasi_casemix.jenisoperasi, laporan_operasi_casemix.jenisanestesi, laporan_operasi_casemix.jenistindakan, laporan_operasi_casemix.klasifikasi, " +
                "laporan_operasi_casemix.diagnosaprabedah, laporan_operasi_casemix.diagnosapascabedah, laporan_operasi_casemix.tindakan, laporan_operasi_casemix.jammulaioperasi, " +
                "laporan_operasi_casemix.jamselesaioperasi, laporan_operasi_casemix.lama, laporan_operasi_casemix.antibiotik, laporan_operasi_casemix.jamantibiotik, laporan_operasi_casemix.jenisantibiotik, laporan_operasi_casemix.posisi, " +
                "laporan_operasi_casemix.jammulaianestesi, laporan_operasi_casemix.jamselesaianestesi, laporan_operasi_casemix.lamaanestesi, laporan_operasi_casemix.jampindah, laporan_operasi_casemix.uraian, " +
                "laporan_operasi_casemix.namaimplan,laporan_operasi_casemix.noseriimplan,laporan_operasi_casemix.tahunimplan,laporan_operasi_casemix.produkimplan,laporan_operasi_casemix.ketimplan, " +
                "laporan_operasi_casemix.komplikasi, laporan_operasi_casemix.perdarahan, laporan_operasi_casemix.transfusi, laporan_operasi_casemix.dikirim, laporan_operasi_casemix.dikirimket, " +
                "laporan_operasi_casemix.asaljaringan, laporan_operasi_casemix.instruksipascaop,operasi.operator1, operasi.operator2, operasi.operator3, operasi.asisten_operator1," +
                "operasi.asisten_operator2,operasi.asisten_operator3, operasi.instrumen, operasi.dokter_anak, operasi.perawaat_resusitas, " +
                "operasi.dokter_anestesi, operasi.asisten_anestesi,operasi.asisten_anestesi2, operasi.bidan, operasi.bidan2, operasi.bidan3, operasi.perawat_luar, " +
                "operasi.omloop,operasi.omloop2,operasi.omloop3,operasi.omloop4,operasi.omloop5,operasi.dokter_pjanak,operasi.dokter_umum, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.tgl_lahir, pasien.tmp_lahir, " +
                "dokter1.nm_dokter as nm_dokter_bedah,dokter1.no_ijn_praktek as sip_dr_bedah, dokter2.nm_dokter as nm_dokter_anestesi, " +
                "petugas1.nama as nm_asisten_bedah, petugas2.nama as nm_asisten_anestesi, " +
                "op1.nama as nm_operator1, op2.nama as nm_operator2,op3.nama as nm_operator3,asop1.nama as nm_asisten_operator1,asop2.nama as nm_asisten_operator2,asop3.nama as nm_asisten_operator3," +
                "ins.nama as nm_instrumen,d_anak.nama as nm_dokter_anak,pr_resus.nama as nm_perawat_resusitas,d_anest.nama as nm_dokter_anestesi,as_anest1.nama as nm_asisten_anestesi,as_anest2.nama as nm_asisten_anestesi2," +
                "b1.nama as nm_bidan,b2.nama as nm_bidan2,b3.nama as nm_bidan3,pl.nama as nm_perawat_luar,om1.nama as nm_omloop,om2.nama as nm_omloop2,om3.nama as nm_omloop3,om4.nama as nm_omloop4,om5.nama as nm_omloop5,d_pjanak.nama as nm_dokter_pjanak,d_umum.nama as nm_dokter_umum " +
                "FROM laporan_operasi_casemix " +
                "INNER JOIN reg_periksa ON laporan_operasi_casemix.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "LEFT JOIN dokter as dokter1 ON laporan_operasi_casemix.kddokterbedah = dokter1.kd_dokter " +
                "LEFT JOIN dokter as dokter2 ON laporan_operasi_casemix.kddokteranestesi = dokter2.kd_dokter " +
                "LEFT JOIN petugas as petugas1 ON laporan_operasi_casemix.asistenbedah = petugas1.nip " +
                "LEFT JOIN petugas as petugas2 ON laporan_operasi_casemix.asistenanestesi = petugas2.nip " +
                "LEFT JOIN operasi ON laporan_operasi_casemix.no_rawat = operasi.no_rawat AND laporan_operasi_casemix.jammulaioperasi = operasi.tgl_operasi " +
                "LEFT JOIN pegawai as op1 ON operasi.operator1 = op1.nik " +
                "LEFT JOIN pegawai as op2 ON operasi.operator2 = op2.nik " +
                "LEFT JOIN pegawai as op3 ON operasi.operator3 = op3.nik " +
                "LEFT JOIN pegawai as asop1 ON operasi.asisten_operator1 = asop1.nik " +
                "LEFT JOIN pegawai as asop2 ON operasi.asisten_operator2 = asop2.nik " +
                "LEFT JOIN pegawai as asop3 ON operasi.asisten_operator3 = asop3.nik " +
                "LEFT JOIN pegawai as ins ON operasi.instrumen = ins.nik " +
                "LEFT JOIN pegawai as d_anak ON operasi.dokter_anak = d_anak.nik " +
                "LEFT JOIN pegawai as pr_resus ON operasi.perawaat_resusitas = pr_resus.nik " +
                "LEFT JOIN pegawai as d_anest ON operasi.dokter_anestesi = d_anest.nik " +
                "LEFT JOIN pegawai as as_anest1 ON operasi.asisten_anestesi = as_anest1.nik " +
                "LEFT JOIN pegawai as as_anest2 ON operasi.asisten_anestesi2 = as_anest2.nik " +
                "LEFT JOIN pegawai as b1 ON operasi.bidan = b1.nik " +
                "LEFT JOIN pegawai as b2 ON operasi.bidan2 = b2.nik " +
                "LEFT JOIN pegawai as b3 ON operasi.bidan3 = b3.nik " +
                "LEFT JOIN pegawai as pl ON operasi.perawat_luar = pl.nik " +
                "LEFT JOIN pegawai as om1 ON operasi.omloop = om1.nik " +
                "LEFT JOIN pegawai as om2 ON operasi.omloop2 = om2.nik " +
                "LEFT JOIN pegawai as om3 ON operasi.omloop3 = om3.nik " +
                "LEFT JOIN pegawai as om4 ON operasi.omloop4 = om4.nik " +
                "LEFT JOIN pegawai as om5 ON operasi.omloop5 = om5.nik " +
                "LEFT JOIN pegawai as d_pjanak ON operasi.dokter_pjanak = d_pjanak.nik " +
                "LEFT JOIN pegawai as d_umum ON operasi.dokter_umum = d_umum.nik " +
                "WHERE laporan_operasi_casemix.no_rawat = '" + noRawat + "'";

            // Generate PDF
            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "LAPORAN_OPERASI_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile("report/rptFormulirLaporanOperasi.jasper", sql, param, outputPath);

            System.out.println("✓ Laporan Operasi PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Laporan Operasi: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    private String generateReportPreInduksi(String noRawat) {
        try {
            // Cek apakah ada data penilaian pre induksi untuk no_rawat ini
            String cekData = Sequel.cariIsi(
                "select count(*) from penilaian_pre_induksi where no_rawat=?", 
                noRawat
            );

            if (cekData.equals("0")) {
                JOptionPane.showMessageDialog(null, 
                    "Data penilaian pre induksi tidak ditemukan untuk No. Rawat: " + noRawat, 
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            // Ambil data untuk digital signature (ambil data terbaru)
            PreparedStatement psTemp = koneksi.prepareStatement(
                "select nip, tanggal, kd_dokter from penilaian_pre_induksi where no_rawat=? order by tanggal desc limit 1"
            );
            psTemp.setString(1, noRawat);
            ResultSet rsTemp = psTemp.executeQuery();

            String nip = "";
            String tanggal = "";
            String kdDokter = "";

            if (rsTemp.next()) {
                nip = rsTemp.getString("nip");
                tanggal = rsTemp.getString("tanggal");
                kdDokter = rsTemp.getString("kd_dokter");
            }
            rsTemp.close();
            psTemp.close();

            // Ambil nama petugas untuk signature
            String namaPetugas = Sequel.cariIsi("select nama from petugas where nip=?", nip);

            // Setup parameter
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Digital signature petugas
            String finger = Sequel.cariIsi(
                "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",
                nip
            );

            param.put("finger", 
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + namaPetugas +
                "\nID " + (finger.equals("") ? nip : finger) +
                "\n" + Valid.SetTgl3(tanggal)
            );

            // Query SQL (sama seperti di form asli)
            String sql = 
                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,if(pasien.jk='L','Laki-Laki','Perempuan') as jk,pasien.tgl_lahir,pasien.tmp_lahir,penilaian_pre_induksi.tanggal," +
                "penilaian_pre_induksi.kd_dokter,penilaian_pre_induksi.tensi,penilaian_pre_induksi.nadi,penilaian_pre_induksi.rr,penilaian_pre_induksi.suhu,penilaian_pre_induksi.ekg," +
                "penilaian_pre_induksi.lain_lain,penilaian_pre_induksi.asesmen,penilaian_pre_induksi.tindakan,penilaian_pre_induksi.perencanaan,penilaian_pre_induksi.infus_perifier,penilaian_pre_induksi.cvc," +
                "penilaian_pre_induksi.posisi,penilaian_pre_induksi.premedikasi,penilaian_pre_induksi.premedikasi_keterangan,penilaian_pre_induksi.induksi,penilaian_pre_induksi.induksi_keterangan,penilaian_pre_induksi.induksi2,penilaian_pre_induksi.induksi_keterangan2," +
                "penilaian_pre_induksi.face_mask_no,penilaian_pre_induksi.nasopharing_no,penilaian_pre_induksi.ett_no,penilaian_pre_induksi.ett_jenis,penilaian_pre_induksi.ett_viksasi," +
                "penilaian_pre_induksi.lma_no,penilaian_pre_induksi.lma_jenis,penilaian_pre_induksi.tracheostomi,penilaian_pre_induksi.bronchoscopi_fiberoptik,penilaian_pre_induksi.glidescopi," +
                "penilaian_pre_induksi.lain_lain_tatalaksana,penilaian_pre_induksi.intubasi_sesudah_tidur,penilaian_pre_induksi.intubasi_oral,penilaian_pre_induksi.intubasi_tracheostomi," +
                "penilaian_pre_induksi.intubasi_keterangan,penilaian_pre_induksi.sulit_ventilasi,penilaian_pre_induksi.sulit_intubasi,penilaian_pre_induksi.ventilasi,penilaian_pre_induksi.teknik_regional_jenis," +
                "penilaian_pre_induksi.teknik_regional_lokasi,penilaian_pre_induksi.teknik_regional_jenis_jarum,penilaian_pre_induksi.teknik_regional_kateter,penilaian_pre_induksi.teknik_regional_kateter_viksasi," +
                "penilaian_pre_induksi.teknik_regional_obat_obatan,penilaian_pre_induksi.teknik_regional_komplikasi,penilaian_pre_induksi.teknik_regional_hasil,penilaian_pre_induksi.jalannafas, " +
                "penilaian_pre_induksi.ketjalannafas,penilaian_pre_induksi.ketobat,penilaian_pre_induksi.lokasi,penilaian_pre_induksi.adrenalin,penilaian_pre_induksi.ketadrenalin,penilaian_pre_induksi.populasi,penilaian_pre_induksi.nip,dokter.nm_dokter,dokter.no_ijn_praktek,petugas.nama " +
                "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join penilaian_pre_induksi on reg_periksa.no_rawat=penilaian_pre_induksi.no_rawat " +
                "inner join dokter on penilaian_pre_induksi.kd_dokter=dokter.kd_dokter " +
                "inner join petugas on penilaian_pre_induksi.nip=petugas.nip " +
                "where penilaian_pre_induksi.no_rawat='" + noRawat + "' " +
                "order by penilaian_pre_induksi.tanggal desc limit 1";

            // Generate PDF
            String timestamp = String.valueOf(System.currentTimeMillis());
            String outputPath = tempFolder + File.separator + 
                               "PRE_INDUKSI_" + noRawat.replace("/", "_") + "_" + timestamp + ".pdf";

            generatePdfToFile("report/rptCetakPenilaianPreInduksi.jasper", sql, param, outputPath);

            System.out.println("✓ Penilaian Pre Induksi PDF saved: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error generate Penilaian Pre Induksi: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /**
    * Cek apakah ada data E-Klaim (INACBGs) - Simple Version
    */
    private boolean checkLembarEklaimExists(String noRawat) {
        try {
            String noSEP = TNoSEP.getText().trim();
            
             String result = Sequel.cariIsi(
                "select count(*) as cnt from inacbg_grouping_final where no_sep=?", 
                noSEP
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check E-Klaim: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data SEP (Surat Eligibilitas Peserta)
     */
    private boolean checkSEPExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from bridging_sep where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check SEP: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah kunjungan ini (SEP no_rawat ini) memakai Surat Kontrol BPJS:
     * bridging_sep.noskdp cocok dengan bridging_surat_kontrol_bpjs.no_surat.
     * (Surat kontrol dipakai di kunjungan berikutnya, jadi dicari dari noskdp SEP saat ini.)
     */
    private boolean checkSurkonExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) from bridging_sep inner join bridging_surat_kontrol_bpjs " +
                "on bridging_sep.noskdp=bridging_surat_kontrol_bpjs.no_surat " +
                "where bridging_sep.no_rawat=? and bridging_sep.noskdp<>''",
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Surat Kontrol: " + e.getMessage());
            return false;
        }
    }

    /**
    * Generate Report Surat Kontrol BPJS yang dipakai SEP no_rawat ini
    * (bridging_sep.noskdp = bridging_surat_kontrol_bpjs.no_surat)
    */
    private String generateReportSurkon(String noRawat) {
        try {
            String noSurat = Sequel.cariIsi(
                "select bridging_surat_kontrol_bpjs.no_surat from bridging_sep " +
                "inner join bridging_surat_kontrol_bpjs on bridging_sep.noskdp=bridging_surat_kontrol_bpjs.no_surat " +
                "where bridging_sep.no_rawat=? and bridging_sep.noskdp<>'' limit 1",
                noRawat
            );
            if (noSurat == null || noSurat.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Surat Kontrol BPJS tidak ditemukan untuk No. Rawat: " + noRawat,
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            String nmDokter = Sequel.cariIsi("select nm_dokter_bpjs from bridging_surat_kontrol_bpjs where no_surat=?", noSurat);
            String kdDokter = Sequel.cariIsi("select kd_dokter_bpjs from bridging_surat_kontrol_bpjs where no_surat=?", noSurat);
            String tglSurat = Sequel.cariIsi("select tgl_surat from bridging_surat_kontrol_bpjs where no_surat=?", noSurat);

            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("logo", Sequel.cariGambar("select gambar.bpjs from gambar"));
            param.put("parameter", noSurat);
            param.put("finger",
                "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + nmDokter +
                "\nID " + kdDokter +
                "\n" + Valid.SetTgl3(tglSurat));

            String sql =
                "select bridging_sep.no_rawat,bridging_sep.no_sep,bridging_sep.no_kartu,bridging_sep.nomr,bridging_sep.nama_pasien,bridging_sep.tanggal_lahir," +
                "bridging_sep.jkel,bridging_sep.diagawal,bridging_sep.nmdiagnosaawal,bridging_surat_kontrol_bpjs.tgl_surat,bridging_surat_kontrol_bpjs.no_surat," +
                "bridging_surat_kontrol_bpjs.tgl_rencana,bridging_surat_kontrol_bpjs.kd_dokter_bpjs,bridging_surat_kontrol_bpjs.nm_dokter_bpjs," +
                "bridging_surat_kontrol_bpjs.kd_poli_bpjs,bridging_surat_kontrol_bpjs.nm_poli_bpjs from bridging_sep inner join bridging_surat_kontrol_bpjs " +
                "on bridging_surat_kontrol_bpjs.no_sep=bridging_sep.no_sep where bridging_surat_kontrol_bpjs.no_surat='" + noSurat.replace("'", "") + "'";

            String outputPath = tempFolder + File.separator +
                "SURKON_" + noRawat.replace("/", "_") + "_" + System.currentTimeMillis() + ".pdf";
            generatePdfToFile("report/rptBridgingSuratKontrol2.jasper", sql, param, outputPath);

            System.out.println("✓ Surat Kontrol PDF saved: " + outputPath);
            return outputPath;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Surat Kontrol: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /**
     * Cek apakah ada data SPRI (Surat PRI VClaim)
     */
    private boolean checkSPRIExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from bridging_surat_pri_bpjs where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check SPRI: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data SJP (Surat Jaminan Pelayanan)
     */
    private boolean checkSJPExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from data_sjp where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check SJP: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Surat Permintaan Rawat Inap
     */
    private boolean checkPermintaanRanapExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from permintaan_ranap where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Surat Permintaan Rawat Inap: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data SOAP Rawat Jalan
     */
    private boolean checkSOAPRajalExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from pemeriksaan_ralan where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check SOAP Rajal: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data SOAP Rawat inap
     */
    private boolean checkSOAPRanapExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from pemeriksaan_ranap where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check SOAP Ranap: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Resume Ranap
     */
    private boolean checkResumeRanapExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from resume_pasien_ranap where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Resume Ranap: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil Lab
     */
    private boolean checkHasilLabExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from periksa_lab where no_rawat=? and kategori='PK'", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Lab: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil Radiologi
     */
    private boolean checkHasilRadiologiExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from periksa_radiologi where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Radiologi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil USG Obstetri
     */
    private boolean checkHasilUSGObstetriExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from hasil_pemeriksaan_usg where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil USG Obstetri: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil USG Gynecologi
     */
    private boolean checkHasilUSGGynecologiExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from hasil_pemeriksaan_usg_gynecologi where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil USG Gynecologi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil EKG
     */
    private boolean checkHasilEKGExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from berkas_digital_perawatan " +
                "where no_rawat=? and kode='007'", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil EKG: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Hasil Monitoring Tranfusi
     */
    private boolean checkHasilMonitoringTranfusiExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from monitoring_reaksi_tranfusi where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Monitoring Tranfusi: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Hasil Operasi
     */
    private boolean checkHasilOperasiExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from laporan_operasi_casemix where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Operasi: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Hasil PreInduksi
     */
    private boolean checkHasilPreInduksiExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from penilaian_pre_induksi where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil PreInduksi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil Triase
     */
    private boolean checkHasilTriaseExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from data_triase_igd where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Triase: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Hasil Triase
     */
    private boolean checkHasilKonsulMedikExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from konsultasi_medik where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Konsul Medik: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Hasil Surat Keterangan Kematian
     */
    private boolean checkHasilSuKetExists(String noRawat) {
        try {
            // pasien_mati tidak punya no_rawat, dicocokkan lewat no_rkm_medis
            String result = Sequel.cariIsi(
                "select count(*) from pasien_mati " +
                "inner join reg_periksa on reg_periksa.no_rkm_medis=pasien_mati.no_rkm_medis " +
                "where reg_periksa.no_rawat=?",
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Surat Kematian: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Skrining TOLAC
     */
    private boolean checkSkriningTOLACExists(String noRawat) {
        try {
            String result = Sequel.cariIsi("select count(*) from skrining_tolac where no_rawat=?", noRawat);
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Skrining TOLAC: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Skoring VBAC Flamm-Geiger
     */
    private boolean checkSkoringVBACExists(String noRawat) {
        try {
            String result = Sequel.cariIsi("select count(*) from skoring_vbac_flamm_geiger where no_rawat=?", noRawat);
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Skoring VBAC: " + e.getMessage());
            return false;
        }
    }

    /**
     * Parameter umum untuk formulir TOLAC / VBAC (tanda tangan elektronik dokter)
     */
    private Map<String, Object> paramFormulirDokter(String kdDokter, String namaDokter, String tanggal) {
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("alamatrs", akses.getalamatrs());
        param.put("kotars", akses.getkabupatenrs());
        param.put("propinsirs", akses.getpropinsirs());
        param.put("kontakrs", akses.getkontakrs());
        param.put("emailrs", akses.getemailrs());
        param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
        param.put("namapt",Sequel.cariIsi("select setting.nama_pt from setting"));
        String finger = Sequel.cariIsi(
            "select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",
            kdDokter
        );
        param.put("finger",
            "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
            "\nDitandatangani secara elektronik oleh " + namaDokter +
            "\nID " + (finger.equals("") ? kdDokter : finger) +
            "\n" + tanggal
        );
        return param;
    }

    private boolean checkAdmisiSkoringTOLACExists(String noRawat) {
        try {
            String result = Sequel.cariIsi("select count(*) from admisi_skoring_tolac where no_rawat=?", noRawat);
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check admisi_skoring_tolac: " + e.getMessage());
            return false;
        }
    }

    private boolean checkMonitoringTOLACExists(String noRawat) {
        try {
            String result = Sequel.cariIsi("select count(*) from monitoring_tolac where no_rawat=?", noRawat);
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check monitoring_tolac: " + e.getMessage());
            return false;
        }
    }

    private boolean checkHasilPersalinanTOLACExists(String noRawat) {
        try {
            String result = Sequel.cariIsi("select count(*) from hasil_persalinan_tolac where no_rawat=?", noRawat);
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check hasil_persalinan_tolac: " + e.getMessage());
            return false;
        }
    }

    /**
     * Generate Report Admisi & Skoring TOLAC
     */
    private String generateReportAdmisiSkoringTOLAC(String noRawat) {
        try {
            ps = koneksi.prepareStatement(
                "select admisi_skoring_tolac.kd_dokter, dokter.nm_dokter, admisi_skoring_tolac.tanggal " +
                "from admisi_skoring_tolac inner join dokter on admisi_skoring_tolac.kd_dokter = dokter.kd_dokter " +
                "where admisi_skoring_tolac.no_rawat = ? order by admisi_skoring_tolac.tanggal desc limit 1"
            );
            ps.setString(1, noRawat);
            rs = ps.executeQuery();
            if (!rs.next()) {
                System.out.println("Data Admisi & Skoring TOLAC tidak ditemukan untuk No. Rawat: " + noRawat);
                return null;
            }
            Map<String, Object> param = paramFormulirDokter(rs.getString("kd_dokter"), rs.getString("nm_dokter"), rs.getString("tanggal"));
            param.put("nm_dokterrs", akses.getnamars());

            String sql =
                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,pasien.tmp_lahir,admisi_skoring_tolac.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek,admisi_skoring_tolac.tanggal," +
                "admisi_skoring_tolac.his_frekuensi,admisi_skoring_tolac.his_durasi_detik,admisi_skoring_tolac.djj,reg_periksa.umurdaftar,reg_periksa.sttsumur," +
                "admisi_skoring_tolac.pembukaan_cm,admisi_skoring_tolac.pendataran_persen,admisi_skoring_tolac.penurunan_kepala,admisi_skoring_tolac.pilihan_usia," +
                "admisi_skoring_tolac.skor_usia,admisi_skoring_tolac.pilihan_riwayat_pervaginam,admisi_skoring_tolac.skor_riwayat_pervaginam," +
                "admisi_skoring_tolac.pilihan_indikasi_sc,admisi_skoring_tolac.skor_indikasi_sc,admisi_skoring_tolac.pilihan_pendataran," +
                "admisi_skoring_tolac.skor_pendataran,admisi_skoring_tolac.pilihan_pembukaan,admisi_skoring_tolac.skor_pembukaan,admisi_skoring_tolac.total_skor," +
                "admisi_skoring_tolac.peluang_vbac,admisi_skoring_tolac.keputusan,admisi_skoring_tolac.keterangan from admisi_skoring_tolac " +
                "inner join reg_periksa on admisi_skoring_tolac.no_rawat=reg_periksa.no_rawat inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join dokter on admisi_skoring_tolac.kd_dokter=dokter.kd_dokter where reg_periksa.no_rawat='" + noRawat + "'";

            String outputPath = tempFolder + File.separator +
                               "AdmisiSkoringTOLAC_" + noRawat.replace("/", "_") + "_" + System.currentTimeMillis() + ".pdf";
            generatePdfToFile("report/rptFormulirAdmisiSkoringTOLAC.jasper", sql, param, outputPath);
            System.out.println("✓ Admisi & Skoring TOLAC PDF saved: " + outputPath);
            return outputPath;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Admisi & Skoring TOLAC: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error close: " + e.getMessage());
            }
        }
    }

    /**
     * Generate Report Monitoring Selama TOLAC (tanpa tanda tangan dokter, banyak baris per no rawat)
     */
    private String generateReportMonitoringTOLAC(String noRawat) {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
            param.put("namapt", Sequel.cariIsi("select setting.nama_pt from setting"));

            String sql =
                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,pasien.jk,pasien.tgl_lahir,pasien.tmp_lahir," +
                "monitoring_tolac.tgl_perawatan,monitoring_tolac.jam_rawat,monitoring_tolac.his_frekuensi,monitoring_tolac.his_durasi_detik,monitoring_tolac.djj," +
                "monitoring_tolac.nadi,monitoring_tolac.td,monitoring_tolac.pembukaan_cm,monitoring_tolac.tanda_bahaya,monitoring_tolac.keterangan," +
                "monitoring_tolac.nip,pegawai.nama from monitoring_tolac inner join reg_periksa on monitoring_tolac.no_rawat=reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on monitoring_tolac.nip=pegawai.nik " +
                "where reg_periksa.no_rawat='" + noRawat + "' " +
                "order by monitoring_tolac.tgl_perawatan,monitoring_tolac.jam_rawat";

            String outputPath = tempFolder + File.separator +
                               "MonitoringTOLAC_" + noRawat.replace("/", "_") + "_" + System.currentTimeMillis() + ".pdf";
            generatePdfToFile("report/rptFormulirMonitoringTOLAC.jasper", sql, param, outputPath);
            System.out.println("✓ Monitoring Selama TOLAC PDF saved: " + outputPath);
            return outputPath;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Monitoring Selama TOLAC: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /**
     * Generate Report Resume Hasil Persalinan TOLAC
     */
    private String generateReportHasilPersalinanTOLAC(String noRawat) {
        try {
            ps = koneksi.prepareStatement(
                "select hasil_persalinan_tolac.kd_dokter, dokter.nm_dokter, hasil_persalinan_tolac.tanggal " +
                "from hasil_persalinan_tolac inner join dokter on hasil_persalinan_tolac.kd_dokter = dokter.kd_dokter " +
                "where hasil_persalinan_tolac.no_rawat = ? order by hasil_persalinan_tolac.tanggal desc limit 1"
            );
            ps.setString(1, noRawat);
            rs = ps.executeQuery();
            if (!rs.next()) {
                System.out.println("Data Resume Hasil Persalinan TOLAC tidak ditemukan untuk No. Rawat: " + noRawat);
                return null;
            }
            Map<String, Object> param = paramFormulirDokter(rs.getString("kd_dokter"), rs.getString("nm_dokter"), rs.getString("tanggal"));
            param.put("nm_dokterrs", akses.getnamars());

            String sql =
                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,pasien.tmp_lahir,reg_periksa.umurdaftar,reg_periksa.sttsumur," +
                "hasil_persalinan_tolac.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek,hasil_persalinan_tolac.tanggal,hasil_persalinan_tolac.awitan_persalinan," +
                "hasil_persalinan_tolac.augmentasi,hasil_persalinan_tolac.ctg_kontinu,hasil_persalinan_tolac.cara_persalinan,hasil_persalinan_tolac.indikasi_gagal," +
                "hasil_persalinan_tolac.lama_kala2_menit,hasil_persalinan_tolac.ruptur_uteri,hasil_persalinan_tolac.jumlah_perdarahan_ml," +
                "hasil_persalinan_tolac.transfusi,hasil_persalinan_tolac.histerektomi,hasil_persalinan_tolac.komplikasi_lain,hasil_persalinan_tolac.luaran_perinatal," +
                "hasil_persalinan_tolac.bb_lahir_gram,hasil_persalinan_tolac.apgar_1,hasil_persalinan_tolac.apgar_5,hasil_persalinan_tolac.hie," +
                "hasil_persalinan_tolac.masuk_nicu,hasil_persalinan_tolac.keterangan from hasil_persalinan_tolac " +
                "inner join reg_periksa on hasil_persalinan_tolac.no_rawat=reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join dokter on hasil_persalinan_tolac.kd_dokter=dokter.kd_dokter " +
                "where reg_periksa.no_rawat='" + noRawat + "'";

            String outputPath = tempFolder + File.separator +
                               "HasilPersalinanTOLAC_" + noRawat.replace("/", "_") + "_" + System.currentTimeMillis() + ".pdf";
            generatePdfToFile("report/rptFormulirHasilPersalinanTOLAC.jasper", sql, param, outputPath);
            System.out.println("✓ Resume Hasil Persalinan TOLAC PDF saved: " + outputPath);
            return outputPath;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Resume Hasil Persalinan TOLAC: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error close: " + e.getMessage());
            }
        }
    }

    /**
     * Generate Report Skrining TOLAC
     */
    private String generateReportSkriningTOLAC(String noRawat) {
        try {
            ps = koneksi.prepareStatement(
                "select skrining_tolac.kd_dokter, dokter.nm_dokter, skrining_tolac.tanggal " +
                "from skrining_tolac inner join dokter on skrining_tolac.kd_dokter = dokter.kd_dokter " +
                "where skrining_tolac.no_rawat = ? order by skrining_tolac.tanggal desc limit 1"
            );
            ps.setString(1, noRawat);
            rs = ps.executeQuery();
            if (!rs.next()) {
                System.out.println("Data Skrining TOLAC tidak ditemukan untuk No. Rawat: " + noRawat);
                return null;
            }
            Map<String, Object> param = paramFormulirDokter(rs.getString("kd_dokter"), rs.getString("nm_dokter"), rs.getString("tanggal"));

            String sql =
                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,pasien.tmp_lahir,skrining_tolac.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek,skrining_tolac.tanggal," +
                "skrining_tolac.gpa,skrining_tolac.diagnosa,skrining_tolac.jumlah_sc,reg_periksa.umurdaftar,reg_periksa.sttsumur," +
                "skrining_tolac.tahun_sc,skrining_tolac.indikasi_sc,skrining_tolac.jenis_insisi,skrining_tolac.riwayat_pervaginam,skrining_tolac.tbj_gram," +
                "skrining_tolac.presentasi_janin,skrining_tolac.inklusi_riwayat_sc,skrining_tolac.inklusi_panggul_adekuat,skrining_tolac.inklusi_janin_tunggal_kepala," +
                "skrining_tolac.inklusi_tbj_sesuai,skrining_tolac.eksklusi_sc_klasik_ruptur,skrining_tolac.eksklusi_sc_2x,skrining_tolac.eksklusi_plasenta_previa," +
                "skrining_tolac.kesimpulan,skrining_tolac.edukasi_diberikan,skrining_tolac.keterangan from skrining_tolac " +
                "inner join reg_periksa on skrining_tolac.no_rawat=reg_periksa.no_rawat inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join dokter on skrining_tolac.kd_dokter=dokter.kd_dokter where reg_periksa.no_rawat='" + noRawat + "'";

            String outputPath = tempFolder + File.separator +
                               "SkriningTOLAC_" + noRawat.replace("/", "_") + "_" + System.currentTimeMillis() + ".pdf";
            generatePdfToFile("report/rptFormulirSkriningTOLAC.jasper", sql, param, outputPath);
            System.out.println("✓ Skrining TOLAC PDF saved: " + outputPath);
            return outputPath;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Skrining TOLAC: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error close: " + e.getMessage());
            }
        }
    }

    /**
     * Generate Report Skoring VBAC Flamm-Geiger
     */
    private String generateReportSkoringVBAC(String noRawat) {
        try {
            ps = koneksi.prepareStatement(
                "select s.kd_dokter, dokter.nm_dokter, s.tanggal " +
                "from skoring_vbac_flamm_geiger s inner join dokter on s.kd_dokter = dokter.kd_dokter " +
                "where s.no_rawat = ? order by s.tanggal desc limit 1"
            );
            ps.setString(1, noRawat);
            rs = ps.executeQuery();
            if (!rs.next()) {
                System.out.println("Data Skoring VBAC tidak ditemukan untuk No. Rawat: " + noRawat);
                return null;
            }
            Map<String, Object> param = paramFormulirDokter(rs.getString("kd_dokter"), rs.getString("nm_dokter"), rs.getString("tanggal"));

            String sql =
                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,pasien.tmp_lahir,pasien.jk,s.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek,s.tanggal," +
                "s.usia_kurang_40,s.riwayat_pervaginam,s.alasan_sc_bukan_cpd,s.pendataran_serviks,s.dilatasi_4cm,s.total_skor,s.perkiraan_keberhasilan,s.evaluasi,s.catatan " +
                "from skoring_vbac_flamm_geiger s inner join reg_periksa on s.no_rawat=reg_periksa.no_rawat inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join dokter on s.kd_dokter=dokter.kd_dokter where reg_periksa.no_rawat='" + noRawat + "'";

            String outputPath = tempFolder + File.separator +
                               "SkoringVBAC_" + noRawat.replace("/", "_") + "_" + System.currentTimeMillis() + ".pdf";
            generatePdfToFile("report/rptFormulirSkoringVBAC.jasper", sql, param, outputPath);
            System.out.println("✓ Skoring VBAC PDF saved: " + outputPath);
            return outputPath;
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Skoring VBAC: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.err.println("Error close: " + e.getMessage());
            }
        }
    }

    /**
     * Cek apakah ada data Hasil CURB
     */
    private boolean checkHasilCurbExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from pemantauan_crub where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Curb: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil 
     * 
     */
    private boolean checkHasilQSofaExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from catatan_observasi_qsofa_score where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil QSOfa: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Hasil Gerd-Q
     */
    private boolean checkHasilGerdQExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from skrining_gerd where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Gerd-Q: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Hasil Pelod 2 Score
     */
    private boolean checkHasilPelod2Exists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from catatan_observasi_pelod2_score where no_rawat=? ",
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Pelod 2 Score: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Hasil Ventilator
     */
    private boolean checkHasilVentilatorExists(String noRawat) {
       try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from catatan_observasi_ventilator where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil Ventilator: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data SBAR
     */
    private boolean checkHasilSBARExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from pemeriksaan_ralan_sbar where no_rawat=? ", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Hasil SBAR: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cek apakah ada data Resep
     */
    private boolean checkResepExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from resep_obat where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Resep: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Pemberian Obat
     */
    private boolean checkPemberianObatExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from pemberian_obat where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Pemberian Obat: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cek apakah ada data Permintaan Resep Pulang
     */
    private boolean checkPermintaanResepPulangExists(String noRawat) {
        try {
            String result = Sequel.cariIsi(
                "select count(*) as cnt from permintaan_resep_pulang where no_rawat=?", 
                noRawat
            );
            return result != null && !result.equals("0");
        } catch (Exception e) {
            System.err.println("Error check Permintaan Resep Pulang: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Generate Jasper Report ke PDF file
     * Core function untuk generate report
     */
    private void generatePdfToFile(String jasperPath, String sql, Map<String, Object> param, String outputPath) 
            throws Exception {
        
        // Load jasper report
        JasperReport jasperReport;
        if (jasperPath.endsWith(".jrxml")) {
            jasperReport = JasperCompileManager.compileReport(jasperPath);
        } else {
            jasperReport = (JasperReport) JRLoader.loadObject(new File(jasperPath));
        }

        // Eksekusi query SQL dan buat datasource
        PreparedStatement ps = koneksi.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        JRResultSetDataSource dataSource = new JRResultSetDataSource(rs);

        // Fill report dengan datasource dari query kita
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, fungsi.validasi.isiNamaPT(param), dataSource); // [juli] namapt otomatis

        // Tutup resources
        rs.close();
        ps.close();

        // Export ke PDF
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputPath));

        SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
        configuration.setMetadataAuthor("SIMRS");
        exporter.setConfiguration(configuration);

        exporter.exportReport();
    }
    
    /**
    * Generate PDF dengan koneksi database (untuk jasper yang punya query internal)
    * BERBEDA dengan generatePdfToFile yang pakai SQL dari Java
    */
    private void generatePdfToFileWithConnection(String jasperPath, Map<String, Object> param, String outputPath) 
            throws Exception {

        // Load jasper report
        JasperReport jasperReport;
        if (jasperPath.endsWith(".jrxml")) {
            jasperReport = JasperCompileManager.compileReport(jasperPath);
        } else {
            jasperReport = (JasperReport) JRLoader.loadObject(new File(jasperPath));
        }

        // ===== PENTING: Fill report dengan KONEKSI, bukan DataSource =====
        // Jasper akan execute query internal yang ada di .jasper file
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, fungsi.validasi.isiNamaPT(param), koneksi); // [juli] namapt otomatis
        // ==================================================================

        // Export ke PDF
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputPath));

        SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
        configuration.setMetadataAuthor("SIMRS");
        exporter.setConfiguration(configuration);

        exporter.exportReport();
    }
    
    /**
    * Gabungkan multiple PDF files menjadi satu
    */
    private void mergePdfFiles(List<String> pdfFiles, String outputPath) throws Exception {

        // Pastikan folder output exists
        File outputFile = new File(outputPath);
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        // [juli] 16 Nov 2026: iText 5 (CVE-2022-24196/24197) diganti iText 8 kernel (PdfMerger).
        try (com.itextpdf.kernel.pdf.PdfDocument tujuan = new com.itextpdf.kernel.pdf.PdfDocument(
                new com.itextpdf.kernel.pdf.PdfWriter(outputPath))) {
            com.itextpdf.kernel.utils.PdfMerger gabung = new com.itextpdf.kernel.utils.PdfMerger(tujuan);
            // Loop setiap PDF file, salin semua halaman
            for (String pdfFile : pdfFiles) {
                try (com.itextpdf.kernel.pdf.PdfDocument sumber = new com.itextpdf.kernel.pdf.PdfDocument(
                        new com.itextpdf.kernel.pdf.PdfReader(pdfFile))) {
                    gabung.merge(sumber, 1, sumber.getNumberOfPages());
                }
            }
        }
    }
    
    /**
     * Preview PDF hasil akhir
     */
    private void previewPdf(String pdfPath) {
        try {
            File pdfFile = new File(pdfPath);
            if (pdfFile.exists()) {
                // Buka dengan default PDF viewer
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(pdfFile);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error membuka preview: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Cleanup temporary files
     */
    private void cleanupTempFiles() {
         // ===== TAMBAHAN: Tunggu jika masih ada proses generate =====
        int maxWait = 10; // Maksimal 10 detik
        int waited = 0;
        while (isGenerating && waited < maxWait) {
            try {
                Thread.sleep(1000);
                waited++;
            } catch (InterruptedException e) {
                break;
            }
        }
        // ===========================================================

        try {
            // Delay untuk memastikan file tidak terkunci
            Thread.sleep(500);

            // Hapus semua file di temp folder
            File tempDir = new File(tempFolder);
            if (tempDir.exists() && tempDir.isDirectory()) {
                File[] files = tempDir.listFiles();

                if (files != null) {
                    int successCount = 0;
                    int failCount = 0;

                    for (File file : files) {
                        if (file.isFile()) {
                            if (deleteFileWithRetry(file.getAbsolutePath(), 3, 500)) {
                                successCount++;
                            } else {
                                failCount++;
                            }
                        }
                    }

                    System.out.println("✓ Cleanup: " + successCount + " deleted, " + failCount + " pending");
                }

                // Hapus folder jika kosong
                String[] remainingFiles = tempDir.list();
                if (remainingFiles != null && remainingFiles.length == 0) {
                    if (tempDir.delete()) {
                        System.out.println("✓ Temp folder deleted: " + tempFolder);
                    } else {
                        tempDir.deleteOnExit();
                    }
                } else {
                    // Jika masih ada file, mark folder untuk dihapus saat exit
                    tempDir.deleteOnExit();
                }
            }

        } catch (Exception e) {
            System.err.println("Warning cleanup: " + e.getMessage());
        }
    }
    
    /**
    * Delete file dengan retry mechanism
    */
   private boolean deleteFileWithRetry(String filePath, int maxRetries, long retryDelayMs) {
       File file = new File(filePath);

       if (!file.exists()) {
           return true;
       }

       for (int attempt = 1; attempt <= maxRetries; attempt++) {
           try {
               if (file.delete()) {
                   return true;
               }

               // Force dengan GC
               System.gc();
               Thread.sleep(retryDelayMs);

               if (file.delete()) {
                   return true;
               }

           } catch (Exception e) {
               // Silent catch
           }

           if (attempt < maxRetries) {
               try {
                   Thread.sleep(retryDelayMs);
               } catch (InterruptedException ie) {
                   Thread.currentThread().interrupt();
                   break;
               }
           }
       }

       // Fallback: delete on exit
       file.deleteOnExit();
       return false;
   }
   
    /**
     * Cleanup file lama (> 5 menit) - OPSIONAL
     * Berbeda dengan cleanupTempFiles() yang hapus semua file
     */
    private void cleanupOldTempFiles() {
        try {
            File tempDir = new File(tempFolder);
            if (!tempDir.exists() || !tempDir.isDirectory()) {
                return;
            }

            long currentTime = System.currentTimeMillis();
            long fiveMinutesAgo = currentTime - (5 * 60 * 1000);

            File[] files = tempDir.listFiles();
            if (files != null) {
                int deletedCount = 0;
                for (File file : files) {
                    if (file.isFile() && file.lastModified() < fiveMinutesAgo) {
                        if (deleteFileWithRetry(file.getAbsolutePath(), 2, 300)) {
                            deletedCount++;
                        }
                    }
                }

                if (deletedCount > 0) {
                    System.out.println("✓ Auto-cleanup: " + deletedCount + " old file(s) deleted");
                }
            }

        } catch (Exception e) {
            System.err.println("Warning cleanup old files: " + e.getMessage());
        }
    }
     
    /**
    * Build URL untuk gambar/file dari lokasi_file
    */
    // ============================================================================
    // PARTOGRAF — render lembar 1 (grafik Model 2 landscape) & lembar 2 ke PDF
    // via Chrome headless (canvas-based, tidak bisa di-generate Jasper).
    // ============================================================================
    private List<String> generatedPartografFiles = new ArrayList<>(); // Lembar 1 & 2

    public List<String> getGeneratedPartografFiles() {
        return new ArrayList<>(generatedPartografFiles);
    }

    private String generateReportPartograf(String noRawat) {
        generatedPartografFiles.clear();
        try {
            // Data partograf tersimpan di DB yang sama dengan koneksi SIMRS (sikgitfeb).
            boolean adaLembar1 = HelperPartograf.sudahAdaData(koneksi, noRawat);
            boolean adaLembar2 = HelperPartograf.sudahAdaCatatanPersalinan(koneksi, noRawat);

            if (!adaLembar1 && !adaLembar2) {
                JOptionPane.showMessageDialog(null,
                    "Data partograf tidak ditemukan untuk No. Rawat: " + noRawat,
                    "Warning", JOptionPane.WARNING_MESSAGE);
                return null;
            }

            String nip = akses.getkode();
            String safeNoRawat = noRawat.replace("/", "_");

            // ── Lembar 1: Grafik (Model 2 / Grid Sinkron, landscape) ──
            if (adaLembar1) {
                String url = HelperPartograf.getUrlCetakLembar1Model2Landscape(noRawat, nip);
                String out = tempFolder + File.separator + "PARTOGRAF_L1_" + safeNoRawat
                           + "_" + System.currentTimeMillis() + ".pdf";
                String hasil = renderUrlToPdfChrome(url, out, true);
                if (hasil != null) {
                    generatedPartografFiles.add(hasil);
                    System.out.println("  ✓ Partograf Lembar 1 (grafik): " + hasil);
                } else {
                    System.out.println("  ✗ Gagal render Partograf Lembar 1");
                }
            }

            // ── Lembar 2: Catatan Persalinan (portrait) ──
            if (adaLembar2) {
                String url = HelperPartograf.getUrlCetakLembar2(noRawat, nip);
                String out = tempFolder + File.separator + "PARTOGRAF_L2_" + safeNoRawat
                           + "_" + System.currentTimeMillis() + ".pdf";
                String hasil = renderUrlToPdfChrome(url, out, false);
                if (hasil != null) {
                    generatedPartografFiles.add(hasil);
                    System.out.println("  ✓ Partograf Lembar 2 (catatan persalinan): " + hasil);
                } else {
                    System.out.println("  ✗ Gagal render Partograf Lembar 2");
                }
            }

            if (generatedPartografFiles.isEmpty()) {
                return null;
            }
            return generatedPartografFiles.get(0);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error generate Partograf: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /**
     * Render sebuah URL (halaman web partograf) menjadi PDF memakai Chrome/Edge headless.
     * Diperlukan karena grafik partograf digambar via HTML5 canvas (client-side JS),
     * sehingga tidak bisa dihasilkan oleh JasperReports.
     */
    private String renderUrlToPdfChrome(String url, String outputPath, boolean landscape) {
        Process proc = null;
        try {
            String chrome = findChromeExecutable();
            if (chrome == null) {
                JOptionPane.showMessageDialog(null,
                    "Google Chrome / Microsoft Edge tidak ditemukan.\n" +
                    "Partograf membutuhkan salah satunya untuk mencetak grafik ke PDF.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            System.out.println("Render partograf via " + chrome + "\n  URL: " + url);

            List<String> cmd = new ArrayList<>();
            cmd.add(chrome);
            cmd.add("--headless=new");
            cmd.add("--disable-gpu");
            cmd.add("--no-sandbox");
            cmd.add("--disable-extensions");
            cmd.add("--run-all-compositor-stages-before-draw");
            cmd.add("--virtual-time-budget=12000"); // beri waktu fetch API + render canvas
            cmd.add("--no-pdf-header-footer");
            cmd.add("--enable-print-background");   // cetak background-color & background-image dari CSS
            cmd.add("--force-color-profile=srgb");  // warna lebih akurat di PDF
            if (landscape) cmd.add("--landscape");
            cmd.add("--print-to-pdf=" + outputPath);
            cmd.add(url);

            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            proc = pb.start();

            // Konsumsi output agar buffer tidak penuh & proses tidak menggantung
            try (InputStream is = proc.getInputStream()) {
                byte[] buf = new byte[4096];
                while (is.read(buf) != -1) { /* discard */ }
            } catch (Exception ignore) { }

            boolean selesai = proc.waitFor(60, TimeUnit.SECONDS);
            if (!selesai) {
                proc.destroyForcibly();
                System.err.println("✗ Render partograf timeout (60s)");
                return null;
            }

            File f = new File(outputPath);
            if (f.exists() && f.length() > 0) {
                return outputPath;
            }
            System.err.println("✗ File PDF partograf tidak terbentuk: " + outputPath);
            return null;

        } catch (Exception e) {
            if (proc != null) proc.destroyForcibly();
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Cari executable Chrome (atau Edge sebagai fallback, sama-sama Chromium).
     */
    private String findChromeExecutable() {
        String localAppData = System.getenv("LOCALAPPDATA");
        String[] kandidat = {
            "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
            "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
            (localAppData != null ? localAppData + "\\Google\\Chrome\\Application\\chrome.exe" : null),
            "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe",
            "C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe"
        };
        for (String k : kandidat) {
            if (k != null && new File(k).isFile()) {
                return k;
            }
        }
        return null;
    }

    private String buildImageUrl(String lokasiFile) {
        return "http://" + koneksiDB.HOSTHYBRIDWEB() + ":"
               + koneksiDB.PORTWEB() + "/" 
               + koneksiDB.HYBRIDWEB() 
               + "/berkasrawat/" + lokasiFile;
    }
    
    private String downloadPdfFile(String pdfUrl, String outputPath) {
        try {
            System.out.println("Downloading PDF from: " + pdfUrl);

            URL url = new URL(pdfUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000); // 10 seconds
            connection.setReadTimeout(10000);    // 10 seconds

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Download PDF
                InputStream inputStream = connection.getInputStream();
                FileOutputStream outputStream = new FileOutputStream(outputPath);

                byte[] buffer = new byte[4096];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                outputStream.close();
                inputStream.close();

                System.out.println("✓ PDF downloaded successfully: " + outputPath);
                return outputPath;

            } else {
                System.err.println("✗ Failed to download PDF. HTTP response code: " + responseCode);
                JOptionPane.showMessageDialog(null, 
                    "Gagal mengunduh file PDF.\nHTTP Response: " + responseCode, 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error download PDF: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Convert image to PDF dengan header
    */
    private String convertImageToPdf(String imageUrl, String outputPath, String noRawat, String title) {
        try {
            System.out.println("Converting image to PDF: " + imageUrl);

            // Download image terlebih dahulu
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                System.err.println("✗ Failed to download image. HTTP response code: " + responseCode);
                JOptionPane.showMessageDialog(null, 
                    "Gagal mengunduh gambar.\nHTTP Response: " + responseCode, 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            // Read image
            BufferedImage image = ImageIO.read(connection.getInputStream());
            connection.disconnect();

            if (image == null) {
                System.err.println("✗ Failed to read image from URL");
                JOptionPane.showMessageDialog(null, 
                    "Gagal membaca gambar dari URL", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }

            // Create PDF
            // Create PDF ([juli] 16 Nov 2026: iText 5 -> iText 8 layout)
            com.itextpdf.kernel.geom.PageSize a4 = com.itextpdf.kernel.geom.PageSize.A4;
            com.itextpdf.kernel.pdf.PdfDocument pdf = new com.itextpdf.kernel.pdf.PdfDocument(
                new com.itextpdf.kernel.pdf.PdfWriter(outputPath));
            com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdf, a4);

            // Add header
            com.itextpdf.kernel.font.PdfFont headerFont = com.itextpdf.kernel.font.PdfFontFactory.createFont(
                com.itextpdf.io.font.constants.StandardFonts.HELVETICA_BOLD);
            document.add(new com.itextpdf.layout.element.Paragraph(title).setFont(headerFont).setFontSize(14)
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));

            // Add No. Rawat
            com.itextpdf.kernel.font.PdfFont normalFont = com.itextpdf.kernel.font.PdfFontFactory.createFont(
                com.itextpdf.io.font.constants.StandardFonts.HELVETICA);
            document.add(new com.itextpdf.layout.element.Paragraph("No. Rawat: " + noRawat).setFont(normalFont).setFontSize(10)
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER).setMarginBottom(10));

            // Add image
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", baos);
            com.itextpdf.layout.element.Image pdfImage = new com.itextpdf.layout.element.Image(
                com.itextpdf.io.image.ImageDataFactory.create(baos.toByteArray()));

            // Scale image to fit page
            float pageWidth = a4.getWidth() - document.getLeftMargin() - document.getRightMargin();
            float pageHeight = a4.getHeight() - document.getTopMargin() - document.getBottomMargin() - 50;
            // paragraf iText 8 punya margin bawaan: pakai sisa ruang nyata agar gambar tetap di halaman 1
            pageHeight = Math.min(pageHeight, document.getRenderer().getCurrentArea().getBBox().getHeight() - 2);

            pdfImage.scaleToFit(pageWidth, pageHeight);
            pdfImage.setHorizontalAlignment(com.itextpdf.layout.properties.HorizontalAlignment.CENTER);

            document.add(pdfImage);
            document.close();

            System.out.println("✓ Image converted to PDF successfully: " + outputPath);
            return outputPath;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Error convert image to PDF: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    /**
    * Process Checklist untuk RAWAT JALAN (Ralan)
    */
    private int processChecklistRalan(String noRawat) {
        int foundCount = 0;
        int step = 0;               // auto-increment — tidak perlu diubah
        final int TOTAL = 18;       // UPDATE SATU ANGKA INI saat tambah/hapus langkah
        final int DELAY_MS = 50;

        // ===== CEK E-KLAIM =====
        if (checkLembarEklaimExists(noRawat)) {
            chkINACBGRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ E-Klaim ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ E-Klaim tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SURAT KONTROL BPJS =====
        if (checkSurkonExists(noRawat)) {
            chkSurkonRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Surat Kontrol ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Surat Kontrol tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SEP (Surat Eligibilitas Peserta) =====
        if (checkSEPExists(noRawat)) {
            chkSEPRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SEP ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SEP tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SJP (Surat Jaminan Pelayanan) =====
        if (checkSJPExists(noRawat)) {
            chkSJPRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SJP ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SJP tidak ditemukan");
        }
        sleep(DELAY_MS);        

        // ===== CEK SOAP (Pemeriksaan Rawat Jalan) =====
        if (checkSOAPRajalExists(noRawat)) {
            chkSOAPRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SOAP Ralan ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SOAP Ralan tidak ditemukan");
        } 
        sleep(DELAY_MS);

        // ===== CEK HASIL LAB =====
        if (checkHasilLabExists(noRawat)) {
            chkLabRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Lab ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Lab tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL RADIOLOGI =====
        if (checkHasilRadiologiExists(noRawat)) {
            chkRadRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Radiologi ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Radiologi tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL USG Obstetri =====
        if (checkHasilUSGObstetriExists(noRawat)) {
            chkUSGRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil USG Obstetri ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil USG Obstetri tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL USG Gynecologi =====
        if (checkHasilUSGGynecologiExists(noRawat)) {
            chkUSGGynecologiRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil USG Gynecologi ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil USG Gynecologi tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL EKG =====
        if (checkHasilEKGExists(noRawat)) {
            chkEKGRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil EKG ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil EKG tidak ditemukan");
        }
        sleep(DELAY_MS);
        
        // ===== CEK ADMISI & SKORING TOLAC =====
        if (checkAdmisiSkoringTOLACExists(noRawat)) {
            chkAdmisiTOLACRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Admisi & Skoring TOLAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Admisi & Skoring TOLAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SKRINING TOLAC =====
        if (checkSkriningTOLACExists(noRawat)) {
            chkTOLACRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SKRINING TOLAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SKRINING TOLAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SKORING VBAC =====
        if (checkSkoringVBACExists(noRawat)) {
            chkVBACRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SKORING VBAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SKORING VBAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Operasi =====
        if (checkHasilOperasiExists(noRawat)) {
            chkOpRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Operasi ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Operasi tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL PreInduksi =====
        if (checkHasilPreInduksiExists(noRawat)) {
            chkAnsRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil PreInduksi ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil PreInduksi tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Triase =====
        if (checkHasilTriaseExists(noRawat)) {
            chkTriaseRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Triase ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Triase tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Ventilator =====
        if (checkHasilVentilatorExists(noRawat)) {
            chkVentiRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Ventilator ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Ventilator tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK RESEP =====
        if (checkResepExists(noRawat)) {
            chkResepRajal.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Resep ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Resep tidak ditemukan");
        }
        sleep(DELAY_MS);

        return foundCount;
    }
    
    /**
    * Process Checklist untuk RAWAT INAP (Ranap)
    * PLACEHOLDER - Nanti akan ditambahkan sesuai kebutuhan
    */
    private int processChecklistRanap(String noRawat) {
        int foundCount = 0;
        int step = 0;               // auto-increment — tidak perlu diubah
        final int TOTAL = 31;      // UPDATE SATU ANGKA INI saat tambah/hapus langkah
        final int DELAY_MS = 50;

        // ===== CEK E-KLAIM =====
        if (checkLembarEklaimExists(noRawat)) {
            chkINACBGRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ E-Klaim ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ E-Klaim tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SEP (Surat Eligibilitas Peserta) =====
        if (checkSEPExists(noRawat)) {
            chkSEPRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SEP ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SEP tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SPRI (Surat PRI VClaim) =====
        if (checkSPRIExists(noRawat)) {
            chkSPRI.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SPRI ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SPRI tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK Surat Permintaan Rawat Inap =====
        if (checkPermintaanRanapExists(noRawat)) {
            chkPermintaanRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Surat Permintaan Rawat Inap ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Surat Permintaan Rawat Inap tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SJP (Surat Jaminan Pelayanan) =====
        if (checkSJPExists(noRawat)) {
            chkSJPRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SJP ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SJP tidak ditemukan");
        }
        sleep(DELAY_MS);
        
        // ===== CEK SOAP RALAN =====
        if (checkSOAPRajalExists(noRawat)) {
            chkSOAPRajal2.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SOAP Ralan ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SOAP Ralan tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SOAP RANAP =====
        if (checkSOAPRanapExists(noRawat)) {
            chkSOAPRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SOAP Ranap ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SOAP Ranap tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK Resume Inap =====
        if (checkResumeRanapExists(noRawat)) {
            chkResumeRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Resume Ranap ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Resume Ranap tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Triase =====
        if (checkHasilTriaseExists(noRawat)) {
            chkTriaseRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Triase ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Triase tidak ditemukan");
        }
        sleep(DELAY_MS);
        
        // ===== CEK Partograf =====
        if (HelperPartograf.sudahAdaData(koneksi, noRawat)
                || HelperPartograf.sudahAdaCatatanPersalinan(koneksi, noRawat)) {
            chkPartograf.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Partograf ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Partograf tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Konsul Medik =====
        if (checkHasilKonsulMedikExists(noRawat)) {
            chkKonsulDPJP.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Konsul Medik ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Konsul Medik tidak ditemukan");
        }
        sleep(DELAY_MS);
        
        // ===== CEK ADMISI & SKORING TOLAC =====
        if (checkAdmisiSkoringTOLACExists(noRawat)) {
            chkAdmisiTOLACRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Admisi & Skoring TOLAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Admisi & Skoring TOLAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SKRINING TOLAC =====
        if (checkSkriningTOLACExists(noRawat)) {
            chkTOLACRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SKRINING TOLAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SKRINING TOLAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK MONITORING SELAMA TOLAC =====
        if (checkMonitoringTOLACExists(noRawat)) {
            chkMonitoringTOLACRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Monitoring Selama TOLAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Monitoring Selama TOLAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK RESUME HASIL PERSALINAN TOLAC =====
        if (checkHasilPersalinanTOLACExists(noRawat)) {
            chkHasilTOLACRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Resume Hasil Persalinan TOLAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Resume Hasil Persalinan TOLAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK SKORING VBAC =====
        if (checkSkoringVBACExists(noRawat)) {
            chkVBACRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ SKORING VBAC ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ SKORING VBAC tidak ditemukan");
        }
        sleep(DELAY_MS);

        // Surat Kematian tidak dicek otomatis: user menekan tombol cek (btnCekKematian)

        // ===== CEK HASIL CURB =====
        if (checkHasilCurbExists(noRawat)) {
            chkCURBRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Curb ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Curb tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL QSofa =====
        if (checkHasilQSofaExists(noRawat)) {
            chkQSofaRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil QSofa ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil QSofa tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Pelod 2 Score =====
        if (checkHasilPelod2Exists(noRawat)) {
            chkPelod2Ranap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Pelod 2 Score ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Pelod 2 Score tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Gerd-Q =====
        if (checkHasilGerdQExists(noRawat)) {
            chkGerdRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Gerd-Q ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Gerd-Q tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Operasi =====
        if (checkHasilOperasiExists(noRawat)) {
            chkOpRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Laporan Operasi ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Laporan Operasi tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL SBAR =====
        if (checkHasilSBARExists(noRawat)) {
            chkSBARRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil SBAR ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil SBAR tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Ventilator =====
        if (checkHasilVentilatorExists(noRawat)) {
            chkVentiRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Ventilator ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Ventilator tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL LAB =====
        if (checkHasilLabExists(noRawat)) {
            chkLabRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Lab ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Lab tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL RADIOLOGI =====
        if (checkHasilRadiologiExists(noRawat)) {
            chkRadRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Radiologi ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Radiologi tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL USG Obstetri =====
        if (checkHasilUSGObstetriExists(noRawat)) {
            chkUSGRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil USG Obstetri ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil USG Obstetri tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL USG Gynecologi =====
        if (checkHasilUSGGynecologiExists(noRawat)) {
            chkUSGGynecologiRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil USG Gynecologi ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil USG Gynecologi tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL EKG =====
        if (checkHasilEKGExists(noRawat)) {
            chkEKGRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil EKG ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil EKG tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK HASIL Pemberian Obat =====
        if (checkPemberianObatExists(noRawat)) {
            chkJadwalObat.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Hasil Pemberian Obat ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Hasil Pemberian Obat tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK RESEP =====
        if (checkResepExists(noRawat)) {
            chkResepRanap.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Resep ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Resep tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== CEK Permintaan Resep Pulang =====
        if (checkPermintaanResepPulangExists(noRawat)) {
            chkResepPulang.setSelected(true);
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✓ Permintaan Resep Pulang ditemukan");
            foundCount++;
        } else {
            System.out.println("[" + (++step) + "/" + TOTAL + "] ✗ Permintaan Resep Pulang tidak ditemukan");
        }
        sleep(DELAY_MS);

        return foundCount;
    }

    /**
    * Generate reports untuk RAWAT JALAN (Ralan)
    */
    private void generateReportsRalan(String noRawat) {
        int stepNumber = 1;
        int totalSteps = countSelectedCheckboxesRalan();

        if (chkINACBGRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating E-Klaim (INACBGs)...");
            String pdfPath = generateReportLembarEklaim(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkSurkonRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Surat Kontrol BPJS...");
            String pdfPath = generateReportSurkon(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkSEPRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SEP...");
            String pdfPath = generateReportSEP(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkSJPRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SJP Rajal...");
            String pdfPath = generateReportSJPRajal(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }        

        if (chkSOAPRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SOAP Rajal...");
            String pdfPath = generateReportSOAPRajal(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkRadRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Radiologi...");
            String pdfPath = generateReportHasilRadiologi(noRawat);
            if (pdfPath != null) {
                // Tambahkan SEMUA file yang di-generate
                List<String> allRadFiles = getGeneratedHasilRadiologiFiles();
                generatedPdfFiles.addAll(allRadFiles);
                System.out.println("  ✓ Berhasil generate " + allRadFiles.size() + " lembar hasil radiologi\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkLabRajal.isSelected()) {
            String pdfPath = generateReportHasilLab(noRawat);
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Lab...");
            if (pdfPath != null) {
                // Tambahkan SEMUA file yang di-generate
                List<String> allLabFiles = getGeneratedHasilLabFiles();
                generatedPdfFiles.addAll(allLabFiles);
                System.out.println("  ✓ Berhasil generate " + allLabFiles.size() + " lembar hasil lab\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }   

        if (chkUSGRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil USG Obstetri...");
            String pdfPath = generateReportHasilUSG(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkUSGGynecologiRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil USG Ginekologi...");
            String pdfPath = generateReportHasilUSGGinekologi(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkEKGRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil EKG...");
            String pdfPath = generateReportHasilEKG(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkAdmisiTOLACRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Admisi & Skoring TOLAC...");
            String pdfPath = generateReportAdmisiSkoringTOLAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkTOLACRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Skrining TOLAC...");
            String pdfPath = generateReportSkriningTOLAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkVBACRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Skoring VBAC...");
            String pdfPath = generateReportSkoringVBAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkOpRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Laporan Operasi...");
            String pdfPath = generateReportLaporanOperasi(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkAnsRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Pre Induksi Anestesi...");
            String pdfPath = generateReportPreInduksi(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkTriaseRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Triase...");
            String pdfPath = generateReportTriase(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkVentiRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Observasi Ventilator...");
            String pdfPath = generateReportObservasiVentilator(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkKematianRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Surat Kematian...");
            String pdfPath = generateReportSuratKematian(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkResepRajal.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Resep / Telaah Farmasi...");
            String pdfPath = generateReportResep(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
    }

    /**
     * Generate reports untuk RAWAT INAP (Ranap)
     */
    private void generateReportsRanap(String noRawat) {
        int stepNumber = 1;
        int totalSteps = countSelectedCheckboxesRanap();
        
        if (chkINACBGRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating E-Klaim (INACBGs)...");
            String pdfPath = generateReportLembarEklaim(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkSEPRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SEP...");
            String pdfPath = generateReportSEP(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkSPRI.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SPRI...");
            String pdfPath = generateReportHasilSPRI(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkPermintaanRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Surat Permintaan Rawat Inap...");
            String pdfPath = generateReportHasilSuratPermintaanRanap(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkKematian.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Surat Kematian...");
            String pdfPath = generateReportSuratKematian(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkSJPRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SJP Rawat Inap...");
            String pdfPath = generateReportSJPRanap(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }               

        if (chkSOAPRajal2.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SOAP Rajal...");
            String pdfPath = generateReportSOAPRajal(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkSOAPRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SOAP Ranap...");
            String pdfPath = generateReportSOAPRanap(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkResumeRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Resume Ranap...");
            String pdfPath = generateReportResumeRanap(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkTriaseRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Triase...");
            String pdfPath = generateReportTriase(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkPartograf.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Partograf...");
            String pdfPath = generateReportPartograf(noRawat);
            if (pdfPath != null) {
                // Tambahkan SEMUA lembar partograf yang berhasil di-generate (Lembar 1 & 2)
                generatedPdfFiles.addAll(getGeneratedPartografFiles());
                System.out.println("  ✓ Berhasil generate " + getGeneratedPartografFiles().size() + " lembar partograf\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkKonsulDPJP.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Konsultasi Medik...");
            String pdfPath = generateReportKonsultasiMedik(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkAdmisiTOLACRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Admisi & Skoring TOLAC...");
            String pdfPath = generateReportAdmisiSkoringTOLAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkTOLACRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Skrining TOLAC...");
            String pdfPath = generateReportSkriningTOLAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkMonitoringTOLACRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Monitoring Selama TOLAC...");
            String pdfPath = generateReportMonitoringTOLAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkHasilTOLACRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Resume Hasil Persalinan TOLAC...");
            String pdfPath = generateReportHasilPersalinanTOLAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkVBACRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Skoring VBAC...");
            String pdfPath = generateReportSkoringVBAC(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }      
                
        if (chkCURBRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating CURB ...");
            String pdfPath = generateReportCurb(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkQSofaRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating QSofa ...");
            String pdfPath = generateReportHasilQsofa(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkPelod2Ranap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Pelod 2 Score ...");
            String pdfPath = generateReportPelod2(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkGerdRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Gerd-Q ...");
            String pdfPath = generateReportGerd(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkOpRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Laporan Operasi...");
            String pdfPath = generateReportLaporanOperasi(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkSBARRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating SBAR ...");
            String pdfPath = generateReportSBAR(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkVentiRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Observasi Ventilator...");
            String pdfPath = generateReportObservasiVentilator(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkLabRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Lab...");
            String pdfPath = generateReportHasilLab(noRawat);
            if (pdfPath != null) {
                // Tambahkan SEMUA file yang di-generate
                List<String> allLabFiles = getGeneratedHasilLabFiles();
                generatedPdfFiles.addAll(allLabFiles);
                System.out.println("  ✓ Berhasil generate " + allLabFiles.size() + " lembar hasil lab\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkRadRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Radiologi...");
            String pdfPath = generateReportHasilRadiologi(noRawat);
            if (pdfPath != null) {
                // Tambahkan SEMUA file yang di-generate
                List<String> allRadFiles = getGeneratedHasilRadiologiFiles();
                generatedPdfFiles.addAll(allRadFiles);
                System.out.println("  ✓ Berhasil generate " + allRadFiles.size() + " lembar hasil radiologi\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkUSGRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil USG Obstetri...");
            String pdfPath = generateReportHasilUSG(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkUSGGynecologiRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil USG Ginekologi...");
            String pdfPath = generateReportHasilUSGGinekologi(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        if (chkEKGRanap.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil EKG...");
            String pdfPath = generateReportHasilEKG(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkReaksiTransfusi.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Monitoring Reaksi Tranfusi...");
            String pdfPath = generateReportMonitoringTransfusi(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
                
        if (chkJadwalObat.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Catatan Pemberian Obat...");
            String pdfPath = generateReportCatatanPemberianObat(noRawat);
            if (pdfPath != null) {
                // Tambahkan SEMUA file yang di-generate, bukan hanya file pertama
                List<String> allCatatanObatFiles = getGeneratedCatatanObatFiles();
                generatedPdfFiles.addAll(allCatatanObatFiles);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkResepRanap.isSelected()) {
            // Generate Resep Ralan
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Resep Ralan...");
            String pdfPathRalan = generateReportResepRalan(noRawat);
            if (pdfPathRalan != null) {
                generatedPdfFiles.add(pdfPathRalan);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;

            // Generate Resep Ranap
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Resep Ranap...");
            String pdfPathRanap = generateReportResepRanap(noRawat);
            if (pdfPathRanap != null) {
                generatedPdfFiles.add(pdfPathRanap);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }
        
        if (chkResepPulang.isSelected()) {
            System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Hasil Resep Pulang...");
            String pdfPath = generateReportResepPulang(noRawat);
            if (pdfPath != null) {
                generatedPdfFiles.add(pdfPath);
                System.out.println("  ✓ Berhasil\n");
            } else {
                System.out.println("  ✗ Gagal\n");
            }
            stepNumber++;
        }

        // TODO: Tambahkan generate untuk Ranap lainnya di sini
        // if (chkDataRanap3.isSelected()) {
        //     System.out.println("[" + stepNumber + "/" + totalSteps + "] Generating Data Ranap 3...");
        //     String pdfPath = generateReportDataRanap3(noRawat);
        //     if (pdfPath != null) {
        //         generatedPdfFiles.add(pdfPath);
        //         System.out.println("  ✓ Berhasil\n");
        //     } else {
        //         System.out.println("  ✗ Gagal\n");
        //     }
        //     stepNumber++;
        // }
    }
    
    /**
    * Process Checklist untuk Apol RAWAT JALAN (Ralan)
    */
    private int processChecklistApolRalan(String noRawat) {
        int foundCount = 0;
        final int DELAY_MS = 50; // 50ms antar check
        
        // ===== 1. CEK SEP (Surat Eligibilitas Peserta) =====
        if (checkSEPExists(noRawat)) {
            chkSEPRajal.setSelected(true);
            System.out.println("[1/2] ✓ SEP ditemukan");
            foundCount++;
        } else {
            System.out.println("[1/2] ✗ SEP tidak ditemukan");
        }
        sleep(DELAY_MS);   

        // ===== 2. CEK RESEP =====
        if (checkResepExists(noRawat)) {
            chkResepRajal.setSelected(true);
            System.out.println("[2/2] ✓ Resep ditemukan");
            foundCount++;
        } else {
            System.out.println("[2/2] ✗ Resep tidak ditemukan");
        }
        sleep(DELAY_MS);

        return foundCount;
    }
    
    /**
    * Process Checklist untuk Apol RAWAT INAP (Ranap)
    * PLACEHOLDER - Nanti akan ditambahkan sesuai kebutuhan
    */
    private int processChecklistApolRanap(String noRawat) {
        int foundCount = 0;
        final int DELAY_MS = 50; // 50ms antar check
        
        // ===== 1. CEK SEP (Surat Eligibilitas Peserta) =====
        if (checkSEPExists(noRawat)) {
            chkSEPRanap.setSelected(true);
            System.out.println("[1/3] ✓ SEP ditemukan");
            foundCount++;
        } else {
            System.out.println("[1/3] ✗ SEP tidak ditemukan");
        }
        sleep(DELAY_MS);  

        // ===== 2. CEK RESEP =====
        if (checkResepExists(noRawat)) {
            chkResepRanap.setSelected(true);
            System.out.println("[2/3] ✓ Resep ditemukan");
            foundCount++;
        } else {
            System.out.println("[2/3] ✗ Resep tidak ditemukan");
        }
        sleep(DELAY_MS);

        // ===== 3. CEK Permintaan Resep Pulang =====
        if (checkPermintaanResepPulangExists(noRawat)) {
            chkResepPulang.setSelected(true);
            System.out.println("[3/3] ✓ Permintaan Resep Pulang ditemukan");
            foundCount++;
        } else {
            System.out.println("[3/3] ✗ Permintaan Resep Pulang tidak ditemukan");
        }
        sleep(DELAY_MS);
        
        return foundCount;
    }

    /**
     * Hitung jumlah checkbox yang dipilih untuk Ralan
     */
    private int countSelectedCheckboxesRalan() {
        int count = 0;
        if (chkINACBGRajal.isSelected()) count++;
        if (chkSurkonRajal.isSelected()) count++;
        if (chkSEPRajal.isSelected()) count++;
        if (chkSJPRajal.isSelected()) count++;
        if (chkSOAPRajal.isSelected()) count++;        
        if (chkRadRajal.isSelected()) count++;
        if (chkLabRajal.isSelected()) count++;
        if (chkUSGRajal.isSelected()) count++;
        if (chkUSGGynecologiRajal.isSelected()) count++;
        if (chkEKGRajal.isSelected()) count++;
        if (chkAdmisiTOLACRajal.isSelected()) count++;
        if (chkTOLACRajal.isSelected()) count++;
        if (chkVBACRajal.isSelected()) count++;
        if (chkOpRajal.isSelected()) count++;
        if (chkAnsRajal.isSelected()) count++;
        if (chkTriaseRajal.isSelected()) count++;
        if (chkVentiRajal.isSelected()) count++;
        if (chkKematianRajal.isSelected()) count++;
        if (chkResepRajal.isSelected()) count++;        
        return count;
    }

    /**
     * Hitung jumlah checkbox yang dipilih untuk Ranap
     */
    private int countSelectedCheckboxesRanap() {
        int count = 0;
        if (chkINACBGRanap.isSelected()) count++;
        if (chkSEPRanap.isSelected()) count++;
        if (chkSPRI.isSelected()) count++;
        if (chkPermintaanRanap.isSelected()) count++;
        if (chkKematian.isSelected()) count++;
        if (chkSJPRanap.isSelected()) count++;
        if (chkSOAPRajal2.isSelected()) count++;        
        if (chkSOAPRanap.isSelected()) count++;
        if (chkResumeRanap.isSelected()) count++;
        if (chkTriaseRanap.isSelected()) count++;
        if (chkKonsulDPJP.isSelected()) count++;
        if (chkAdmisiTOLACRanap.isSelected()) count++;
        if (chkTOLACRanap.isSelected()) count++;
        if (chkMonitoringTOLACRanap.isSelected()) count++;
        if (chkHasilTOLACRanap.isSelected()) count++;
        if (chkVBACRanap.isSelected()) count++;
        if (chkCURBRanap.isSelected()) count++;
        if (chkQSofaRanap.isSelected()) count++;
        if (chkGerdRanap.isSelected()) count++;
        if (chkPelod2Ranap.isSelected()) count++;
        if (chkOpRanap.isSelected()) count++;
        if (chkSBARRanap.isSelected()) count++;
        if (chkRadRanap.isSelected()) count++;
        if (chkLabRanap.isSelected()) count++;
        if (chkUSGRanap.isSelected()) count++;
        if (chkUSGGynecologiRanap.isSelected()) count++;
        if (chkEKGRanap.isSelected()) count++;
        if (chkReaksiTransfusi.isSelected()) count++;
        if (chkJadwalObat.isSelected()) count++;
        if (chkResepRanap.isSelected()) count++;
        if (chkResepPulang.isSelected()) count++;
        if (chkPartograf.isSelected()) count++;        

        // TODO: Tambahkan checkbox Ranap lainnya di sini
        // if (chkDataRanap3.isSelected()) count++;
        return count;
    }   
    
    // Helper untuk sleep
    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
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
