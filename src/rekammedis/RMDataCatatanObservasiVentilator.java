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
import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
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
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPetugas;
import kepegawaian.DlgCariDokter;


/**
 *
 * @author perpustakaan
 */
public final class RMDataCatatanObservasiVentilator extends javax.swing.JDialog {
    private Timer timerJam;
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;    
    private DlgCariPetugas petugas;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    private DlgCariDokter dokter;
    private String dpjp="";
    private String TANGGALMUNDUR="yes";
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMDataCatatanObservasiVentilator(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir","Tgl.Obser","Jam Obser","Mode",
            "VT","Pakar","RR","REF/PS","EE","PEEP","FiO₂","PIP","Tinsp","Slope","Trigger","SpO₂","EtCO₂","MV","VTE","Catatan","NIP","Nama Petugas","Kode Dokter","Nama Dokter"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 29; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(65);
            }else if(i==2){
                column.setPreferredWidth(160);
            }else if(i==3){
                column.setPreferredWidth(35);
            }else if(i==4){
                column.setPreferredWidth(20);
            }else if(i==5){
                column.setPreferredWidth(65);
            }else if(i==6){
                column.setPreferredWidth(65);
            }else if(i==7){
                column.setPreferredWidth(60);
            }else if(i==8){
                column.setPreferredWidth(120);
            }else if(i==9){
                column.setPreferredWidth(65);
            }else if(i==10){
                column.setPreferredWidth(120);
            }else if(i==11){
                column.setPreferredWidth(65);
            }else if(i==12){
                column.setPreferredWidth(50);
            }else if(i==13){
                column.setPreferredWidth(55);
            }else if(i==14){
                column.setPreferredWidth(90);
            }else if(i==15){
                column.setPreferredWidth(90);
            }else if(i==16){
                column.setPreferredWidth(90);
            }else if(i==17){
                column.setPreferredWidth(90);
            }else if(i==18){
                column.setPreferredWidth(90);
            }else if(i==19){
                column.setPreferredWidth(90);
            }else if(i==20){
                column.setPreferredWidth(90);
            }else if(i==21){
                column.setPreferredWidth(90);
            }else if(i==22){
                column.setPreferredWidth(90);
            }else if(i==23){
                column.setPreferredWidth(90);
            }else if(i==24){
                column.setPreferredWidth(90);
            }else if(i==25){
                column.setPreferredWidth(90);
            }else if(i==26){
                column.setPreferredWidth(120);    
            }else if(i==25){
                column.setPreferredWidth(90);
            }else if(i==26){
                column.setPreferredWidth(120);    
            }else if(i==27){
                column.setPreferredWidth(90);
            }else if(i==28){
                column.setPreferredWidth(120);    
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        KdPetugas.setDocument(new batasInput((byte)20).getKata(KdPetugas));
        VT.setDocument(new batasInput((byte)5).getKata(VT));
        Pakar.setDocument(new batasInput((byte)30).getKata(Pakar));
        RR.setDocument(new batasInput((byte)5).getKata(RR));
        REEFPS.setDocument(new batasInput((byte)5).getKata(REEFPS));
        EE.setDocument(new batasInput((byte)5).getKata(EE));
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
        CATATAN.setDocument(new batasInput((int)100).getKata(TCari));               
        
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

        LoadHTML = new widget.editorpane();
        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N
        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnCatatanObservasiVentilator = new javax.swing.JMenuItem();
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
        KdPetugas = new widget.TextBox();
        NmPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jLabel12 = new widget.Label();
        Pakar = new widget.TextBox();
        jLabel20 = new widget.Label();
        jLabel22 = new widget.Label();
        REEFPS = new widget.TextBox();
        jLabel23 = new widget.Label();
        VT = new widget.TextBox();
        RR = new widget.TextBox();
        jLabel28 = new widget.Label();
        jLabel29 = new widget.Label();
        EE = new widget.TextBox();
        Mode = new widget.ComboBox();
        SLOPE = new widget.TextBox();
        jLabel24 = new widget.Label();
        PEEP = new widget.TextBox();
        jLabel25 = new widget.Label();
        VE = new widget.TextBox();
        jLabel26 = new widget.Label();
        FIO = new widget.TextBox();
        jLabel27 = new widget.Label();
        PIP = new widget.TextBox();
        jLabel30 = new widget.Label();
        jLabel31 = new widget.Label();
        SPO = new widget.TextBox();
        jLabel32 = new widget.Label();
        ETCO = new widget.TextBox();
        jLabel33 = new widget.Label();
        CATATAN = new widget.TextBox();
        jLabel34 = new widget.Label();
        TINSP = new widget.TextBox();
        jLabel36 = new widget.Label();
        TRIGGER = new widget.ComboBox();
        jLabel35 = new widget.Label();
        VTE = new widget.TextBox();
        label14 = new widget.Label();
        KdDokter = new widget.TextBox();
        NmDokter = new widget.TextBox();
        BtnDokter = new widget.Button();
        ChkInput = new widget.CekBox();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnCatatanObservasiVentilator.setBackground(new java.awt.Color(255, 255, 254));
        MnCatatanObservasiVentilator.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCatatanObservasiVentilator.setForeground(new java.awt.Color(50, 50, 50));
        MnCatatanObservasiVentilator.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCatatanObservasiVentilator.setText("Formulir Catatan Observasi Ventilator");
        MnCatatanObservasiVentilator.setName("MnCatatanObservasiVentilator"); // NOI18N
        MnCatatanObservasiVentilator.setPreferredSize(new java.awt.Dimension(250, 26));
        MnCatatanObservasiVentilator.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCatatanObservasiVentilatorActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCatatanObservasiVentilator);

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Catatan Observasi & Pemasangan Ventilator Instalasi Intensif Terpadu ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "20-11-2024" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "20-11-2024" }));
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

        PanelInput.setFocusable(false);
        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 215));
        PanelInput.setLayout(new java.awt.BorderLayout(1, 1));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 225));
        FormInput.setLayout(null);

        jLabel4.setText("No.Rawat :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 10, 70, 23);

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
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "20-11-2024" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(74, 40, 90, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        TNoRM.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRMKeyPressed(evt);
            }
        });
        FormInput.add(TNoRM);
        TNoRM.setBounds(212, 10, 112, 23);

        jLabel16.setText("Tanggal :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(0, 40, 70, 23);

        Jam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        Jam.setName("Jam"); // NOI18N
        Jam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamKeyPressed(evt);
            }
        });
        FormInput.add(Jam);
        Jam.setBounds(168, 40, 62, 23);

        Menit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Menit.setName("Menit"); // NOI18N
        Menit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenitKeyPressed(evt);
            }
        });
        FormInput.add(Menit);
        Menit.setBounds(233, 40, 62, 23);

        Detik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Detik.setName("Detik"); // NOI18N
        Detik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DetikKeyPressed(evt);
            }
        });
        FormInput.add(Detik);
        Detik.setBounds(298, 40, 62, 23);

        ChkKejadian.setBorder(null);
        ChkKejadian.setSelected(true);
        ChkKejadian.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkKejadian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setName("ChkKejadian"); // NOI18N
        FormInput.add(ChkKejadian);
        ChkKejadian.setBounds(363, 40, 23, 23);

        jLabel18.setText("Petugas :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(400, 40, 70, 23);

        KdPetugas.setEditable(false);
        KdPetugas.setHighlighter(null);
        KdPetugas.setName("KdPetugas"); // NOI18N
        KdPetugas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdPetugasKeyPressed(evt);
            }
        });
        FormInput.add(KdPetugas);
        KdPetugas.setBounds(474, 40, 94, 23);

        NmPetugas.setEditable(false);
        NmPetugas.setName("NmPetugas"); // NOI18N
        FormInput.add(NmPetugas);
        NmPetugas.setBounds(570, 40, 187, 23);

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

        jLabel12.setText("Mode :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(0, 70, 70, 23);

        Pakar.setFocusTraversalPolicyProvider(true);
        Pakar.setName("Pakar"); // NOI18N
        Pakar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PakarKeyPressed(evt);
            }
        });
        FormInput.add(Pakar);
        Pakar.setBounds(410, 70, 131, 23);

        jLabel20.setText("Pakar :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(360, 70, 40, 23);

        jLabel22.setText("REEF/PS :");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(670, 70, 70, 23);

        REEFPS.setFocusTraversalPolicyProvider(true);
        REEFPS.setName("REEFPS"); // NOI18N
        REEFPS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                REEFPSKeyPressed(evt);
            }
        });
        FormInput.add(REEFPS);
        REEFPS.setBounds(750, 70, 40, 23);

        jLabel23.setText("VT (ml) :");
        jLabel23.setName("jLabel23"); // NOI18N
        FormInput.add(jLabel23);
        jLabel23.setBounds(250, 70, 40, 23);

        VT.setFocusTraversalPolicyProvider(true);
        VT.setName("VT"); // NOI18N
        VT.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VTKeyPressed(evt);
            }
        });
        FormInput.add(VT);
        VT.setBounds(300, 70, 40, 23);

        RR.setFocusTraversalPolicyProvider(true);
        RR.setName("RR"); // NOI18N
        RR.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RRKeyPressed(evt);
            }
        });
        FormInput.add(RR);
        RR.setBounds(620, 70, 40, 23);

        jLabel28.setText("RR (bpm) :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(540, 70, 70, 23);

        jLabel29.setText("EE :");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(810, 70, 40, 23);

        EE.setFocusTraversalPolicyProvider(true);
        EE.setName("EE"); // NOI18N
        EE.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                EEKeyPressed(evt);
            }
        });
        FormInput.add(EE);
        EE.setBounds(860, 70, 40, 23);

        Mode.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "CPAP", "Nasal IMV", "IMV", "SIMV", "A/C Atau SIPPV", "PSV", "Volume Guarantee", "VCV", "PCV", "PRVC", "BIVENT", "HFO", "HFO + IMV" }));
        Mode.setName("Mode"); // NOI18N
        Mode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ModeKeyPressed(evt);
            }
        });
        FormInput.add(Mode);
        Mode.setBounds(80, 70, 148, 23);

        SLOPE.setFocusTraversalPolicyProvider(true);
        SLOPE.setName("SLOPE"); // NOI18N
        SLOPE.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SLOPEKeyPressed(evt);
            }
        });
        FormInput.add(SLOPE);
        SLOPE.setBounds(760, 100, 40, 23);

        jLabel24.setText("Slope :");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(710, 100, 40, 23);

        PEEP.setFocusTraversalPolicyProvider(true);
        PEEP.setName("PEEP"); // NOI18N
        PEEP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PEEPKeyPressed(evt);
            }
        });
        FormInput.add(PEEP);
        PEEP.setBounds(300, 100, 40, 23);

        jLabel25.setText("PEEP :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(250, 100, 40, 23);

        VE.setFocusTraversalPolicyProvider(true);
        VE.setName("VE"); // NOI18N
        VE.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VEKeyPressed(evt);
            }
        });
        FormInput.add(VE);
        VE.setBounds(600, 130, 40, 23);

        jLabel26.setText("MV (L/min) :");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(510, 130, 80, 23);

        FIO.setFocusTraversalPolicyProvider(true);
        FIO.setName("FIO"); // NOI18N
        FIO.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                FIOKeyPressed(evt);
            }
        });
        FormInput.add(FIO);
        FIO.setBounds(430, 100, 40, 23);

        jLabel27.setText("FiO₂ (%) :");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(360, 100, 60, 23);

        PIP.setFocusTraversalPolicyProvider(true);
        PIP.setName("PIP"); // NOI18N
        PIP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PIPKeyPressed(evt);
            }
        });
        FormInput.add(PIP);
        PIP.setBounds(530, 100, 40, 23);

        jLabel30.setText("PIP :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(480, 100, 40, 23);

        jLabel31.setText("Trigger :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(820, 100, 50, 23);

        SPO.setFocusTraversalPolicyProvider(true);
        SPO.setName("SPO"); // NOI18N
        SPO.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SPOKeyPressed(evt);
            }
        });
        FormInput.add(SPO);
        SPO.setBounds(300, 130, 40, 23);

        jLabel32.setText("SpO₂ (%) :");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(230, 130, 60, 23);

        ETCO.setFocusTraversalPolicyProvider(true);
        ETCO.setName("ETCO"); // NOI18N
        ETCO.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ETCOKeyPressed(evt);
            }
        });
        FormInput.add(ETCO);
        ETCO.setBounds(450, 130, 40, 23);

        jLabel33.setText("EtCO₂ (mmHg) :");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(330, 130, 110, 23);

        CATATAN.setFocusTraversalPolicyProvider(true);
        CATATAN.setName("CATATAN"); // NOI18N
        CATATAN.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CATATANKeyPressed(evt);
            }
        });
        FormInput.add(CATATAN);
        CATATAN.setBounds(300, 160, 620, 23);

        jLabel34.setText("Catatan :");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(230, 160, 60, 23);

        TINSP.setFocusTraversalPolicyProvider(true);
        TINSP.setName("TINSP"); // NOI18N
        TINSP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TINSPKeyPressed(evt);
            }
        });
        FormInput.add(TINSP);
        TINSP.setBounds(650, 100, 40, 23);

        jLabel36.setText("Tinsp (s) :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(580, 100, 60, 23);

        TRIGGER.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Flow", "Pressure" }));
        TRIGGER.setName("TRIGGER"); // NOI18N
        TRIGGER.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TRIGGERKeyPressed(evt);
            }
        });
        FormInput.add(TRIGGER);
        TRIGGER.setBounds(880, 100, 130, 23);

        jLabel35.setText("VTE (mL) :");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(660, 130, 80, 23);

        VTE.setFocusTraversalPolicyProvider(true);
        VTE.setName("VTE"); // NOI18N
        VTE.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                VTEKeyPressed(evt);
            }
        });
        FormInput.add(VTE);
        VTE.setBounds(750, 130, 40, 23);

        label14.setText("Dokter :");
        label14.setName("label14"); // NOI18N
        label14.setPreferredSize(new java.awt.Dimension(70, 23));
        FormInput.add(label14);
        label14.setBounds(780, 40, 70, 23);

        KdDokter.setEditable(false);
        KdDokter.setName("KdDokter"); // NOI18N
        KdDokter.setPreferredSize(new java.awt.Dimension(80, 23));
        KdDokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdDokterKeyPressed(evt);
            }
        });
        FormInput.add(KdDokter);
        KdDokter.setBounds(850, 40, 90, 23);

        NmDokter.setEditable(false);
        NmDokter.setName("NmDokter"); // NOI18N
        NmDokter.setPreferredSize(new java.awt.Dimension(207, 23));
        FormInput.add(NmDokter);
        NmDokter.setBounds(940, 40, 180, 23);

        BtnDokter.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter.setMnemonic('2');
        BtnDokter.setToolTipText("Alt+2");
        BtnDokter.setName("BtnDokter"); // NOI18N
        BtnDokter.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokterActionPerformed(evt);
            }
        });
        BtnDokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnDokterKeyPressed(evt);
            }
        });
        FormInput.add(BtnDokter);
        BtnDokter.setBounds(1120, 40, 28, 23);

        PanelInput.add(FormInput, java.awt.BorderLayout.CENTER);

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
        }else if(KdPetugas.getText().trim().equals("")||NmPetugas.getText().trim().equals("")){
            Valid.textKosong(KdPetugas,"Petugas");
        }else if(KdDokter.getText().trim().equals("")||NmDokter.getText().trim().equals("")){
            Valid.textKosong(KdDokter,"Dokter");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                    simpan();
                }
            } 
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,EE,BtnBatal);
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
                if(KdPetugas.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString())){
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
        }else if(KdPetugas.getText().trim().equals("")||NmPetugas.getText().trim().equals("")){
            Valid.textKosong(KdPetugas,"Petugas");
        }else if(KdDokter.getText().trim().equals("")||NmDokter.getText().trim().equals("")){
            Valid.textKosong(KdDokter,"Dokter");
        }else{ 
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    ganti();
                }else{
                    if(KdPetugas.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString())){
                        if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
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
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        }else if(tabMode.getRowCount()!=0){
            try{
                File g = new File("file2.css");
                BufferedWriter bg = new BufferedWriter(new FileWriter(g));
                bg.write(
                    ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                    ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                    ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                    ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                    ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                    ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                    ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                    ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                    ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
                );
                bg.close();

                File f;
                BufferedWriter bw;
                StringBuilder htmlContent;

                String pilihan =(String) JOptionPane.showInputDialog(null,"Silahkan pilih laporan..!","Pilihan Cetak",JOptionPane.QUESTION_MESSAGE,null,new Object[]{"Laporan 1 (HTML)","Laporan 2 (WPS)","Laporan 3 (Excel)","Laporan 4 (CSV)","Laporan 5 (Jasper)"},"Laporan 1 (HTML)");
                if(pilihan==null){
                    pilihan="";
                }
                switch (pilihan) {
                    case "Laporan 1 (HTML)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "<tr class='isi'>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.R.M.</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Umur</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>JK</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Lahir</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Obser</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Obser</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Mode</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>VT</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pakar</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>RR</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>REF/PS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>EE</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>PEEP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>FiO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>PIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tinsp</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Slope</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Trigger</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>SpO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>EtCO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>MV</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>VTE</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Catatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>NIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Petugas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "<tr class='isi'>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,0).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,1).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,2).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,3).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,4).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,5).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,6).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,7).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,8).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,9).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,10).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,11).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,12).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,13).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,14).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,15).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,16).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,17).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,18).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,19).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,20).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,21).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,22).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,23).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,24).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,25).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,26).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,27).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,28).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='1870px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataCatatanObservasiVentilator.html");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='1870px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA CATATAN OBSERVASI VENTILATOR<br><br></font>"+
                                            "</td>"+
                                       "</tr>"+
                                    "</table>")
                        );
                        bw.close();
                        LoadHTML.setText("");
                        Desktop.getDesktop().browse(f.toURI());
                        break;
                    case "Laporan 2 (WPS)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "<tr class='isi'>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.R.M.</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Umur</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>JK</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Lahir</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Obser</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Obser</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Mode</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>VT</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pakar</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>RR</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>REF/PS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>EE</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>PEEP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>FiO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>PIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tinsp</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Slope</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Trigger</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>SpO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>EtCO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>MV</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>VTE</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Catatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>NIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Petugas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "<tr class='isi'>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,0).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,1).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,2).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,3).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,4).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,5).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,6).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,7).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,8).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,9).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,10).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,11).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,12).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,13).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,14).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,15).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,16).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,17).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,18).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,19).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,20).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,21).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,22).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,23).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,24).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,25).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,26).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,27).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,28).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='1870px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataCatatanObservasiVentilator.wps");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='1870px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA CATATAN OBSERVASI VENTILATOR<br><br></font>"+
                                            "</td>"+
                                       "</tr>"+
                                    "</table>")
                        );
                        bw.close();
                        LoadHTML.setText("");
                        Valid.panggilUrl2(f.toString());
                        break;
                    case "Laporan 3 (Excel)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "<tr class='isi'>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.R.M.</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Umur</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>JK</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Lahir</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Obser</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Obser</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Mode</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>VT</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pakar</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>RR</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>REF/PS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>EE</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>PEEP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>FiO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>PIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tinsp</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Slope</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Trigger</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>SpO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>EtCO₂</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>MV</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>VTE</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Catatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>NIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Petugas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "<tr class='isi'>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,0).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,1).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,2).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,3).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,4).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,5).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,6).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,7).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,8).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,9).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,10).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,11).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,12).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,13).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,14).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,15).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,16).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,17).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,18).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,19).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,20).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,21).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,22).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,23).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,24).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,25).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,26).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,27).toString()+"</td>"+
                                    "<td valign='top'>"+tbObat.getValueAt(i,28).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='1870px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataCatatanObservasiVentilator.xls");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='1870px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA CATATAN OBSERVASI VENTILATOR<br><br></font>"+
                                            "</td>"+
                                       "</tr>"+
                                    "</table>")
                        );
                        bw.close();
                        LoadHTML.setText("");
                        Valid.panggilUrl2(f.toString());
                        break;
                    case "Laporan 4 (CSV)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "\"No.Rawat\";\"No.R.M.\";\"Nama Pasien\";\"Umur\";\"JK\";\"Tgl.Lahir\";\"Tgl.Obser\";\"Jam Obser\";\"Mode\";\"VT\";\"Pakar\";\"RR\";\"REF/PS\";\"EE\";\"PEEP\";\"FiO₂\";\"PIP\";\"Tinsp\";\"Slope\";\"Trigger\";\"SpO₂\";\"EtCO₂\";\"MV\";\"VTE\";\"Catatan\";\"NIP\";\"Nama Petugas\";\"Kode Dokter\";\"Nama Dokter\"\n"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "\""+tbObat.getValueAt(i,0).toString()+"\";\""+tbObat.getValueAt(i,1).toString()+"\";\""+tbObat.getValueAt(i,2).toString()+"\";\""+tbObat.getValueAt(i,3).toString()+"\";\""+tbObat.getValueAt(i,4).toString()+"\";\""+tbObat.getValueAt(i,5).toString()+"\";\""+tbObat.getValueAt(i,6).toString()+"\";\""+tbObat.getValueAt(i,7).toString()+"\";\""+tbObat.getValueAt(i,8).toString()+"\";\""+tbObat.getValueAt(i,9).toString()+"\";\""+tbObat.getValueAt(i,10).toString()+"\";\""+tbObat.getValueAt(i,11).toString()+"\";\""+tbObat.getValueAt(i,12).toString()+"\";\""+tbObat.getValueAt(i,13).toString()+"\";\""+tbObat.getValueAt(i,14).toString()+"\";\""+tbObat.getValueAt(i,15).toString()+"\";\""+tbObat.getValueAt(i,16).toString()+"\";\""+tbObat.getValueAt(i,17).toString()+"\";\""+tbObat.getValueAt(i,18).toString()+"\";\""+tbObat.getValueAt(i,19).toString()+"\";\""+tbObat.getValueAt(i,20).toString()+"\";\""+tbObat.getValueAt(i,21).toString()+"\";\""+tbObat.getValueAt(i,22).toString()+"\";\""+tbObat.getValueAt(i,23).toString()+"\";\""+tbObat.getValueAt(i,24).toString()+"\";\""+tbObat.getValueAt(i,25).toString()+"\";\""+tbObat.getValueAt(i,26).toString()+"\";\""+tbObat.getValueAt(i,27).toString()+"\";\""+tbObat.getValueAt(i,28).toString()+"\"\n"
                            );
                        }
                        f = new File("DataCatatanObservasiVentilator.csv");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(htmlContent.toString());
                        bw.close();
                        htmlContent=null;
                        Valid.panggilUrl2(f.toString());
                        break;
                    case "Laporan 5 (Jasper)":
                        Map<String, Object> param = new HashMap<>();
                        param.put("namars",akses.getnamars());
                        param.put("alamatrs",akses.getalamatrs());
                        param.put("kotars",akses.getkabupatenrs());
                        param.put("propinsirs",akses.getpropinsirs());
                        param.put("kontakrs",akses.getkontakrs());
                        param.put("emailrs",akses.getemailrs());
                        param.put("logo",Sequel.cariGambar("select setting.logo from setting"));

                        if(TCari.getText().trim().equals("")){
                            Valid.MyReportqry("rptDataCatatanObservasiVentilator.jasper","report","::[ Data Catatan Observasi Ventilator ]::",
                                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                                "pasien.jk,pasien.tgl_lahir,pasien.tmp_lahir,catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat,catatan_observasi_ventilator.mode,"+
                                "catatan_observasi_ventilator.vt,catatan_observasi_ventilator.pakar,catatan_observasi_ventilator.rr,catatan_observasi_ventilator.reefps,catatan_observasi_ventilator.ee,"+
                                "catatan_observasi_ventilator.peep,catatan_observasi_ventilator.fio,catatan_observasi_ventilator.pip,catatan_observasi_ventilator.tinsp,catatan_observasi_ventilator.slope,"+
                                "catatan_observasi_ventilator.trigger,catatan_observasi_ventilator.spo,catatan_observasi_ventilator.etco,catatan_observasi_ventilator.ve,catatan_observasi_ventilator.vte,catatan_observasi_ventilator.catatan,"+                          
                                "catatan_observasi_ventilator.nip,petugas.nama,catatan_observasi_ventilator.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek from catatan_observasi_ventilator inner join reg_periksa on catatan_observasi_ventilator.no_rawat=reg_periksa.no_rawat "+
                                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                                "inner join petugas on catatan_observasi_ventilator.nip=petugas.nip "+
                                "inner join dokter on catatan_observasi_ventilator.kd_dokter = dokter.kd_dokter where "+
                                "catatan_observasi_ventilator.tgl_perawatan between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' order by catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat",param);
                        }else{
                            Valid.MyReportqry("rptDataCatatanObservasiVentilator.jasper","report","::[ Data Catatan Observasi Ventilator ]::",
                                "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                                "pasien.jk,pasien.tgl_lahir,pasien.tmp_lahir,catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat,catatan_observasi_ventilator.mode,"+
                                "catatan_observasi_ventilator.vt,catatan_observasi_ventilator.pakar,catatan_observasi_ventilator.rr,catatan_observasi_ventilator.reefps,catatan_observasi_ventilator.ee,"+
                                "catatan_observasi_ventilator.peep,catatan_observasi_ventilator.fio,catatan_observasi_ventilator.pip,catatan_observasi_ventilator.tinsp,catatan_observasi_ventilator.slope,"+
                                "catatan_observasi_ventilator.trigger,catatan_observasi_ventilator.spo,catatan_observasi_ventilator.etco,catatan_observasi_ventilator.ve,catatan_observasi_ventilator.vte,catatan_observasi_ventilator.catatan,"+                         
                                "catatan_observasi_ventilator.nip,petugas.nama,catatan_observasi_ventilator.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek from catatan_observasi_ventilator inner join reg_periksa on catatan_observasi_ventilator.no_rawat=reg_periksa.no_rawat "+
                                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                                "inner join petugas on catatan_observasi_ventilator.nip=petugas.nip "+
                                "inner join dokter on catatan_observasi_ventilator.kd_dokter = dokter.kd_dokter where "+
                                "catatan_observasi_ventilator.tgl_perawatan between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and "+
                                "(reg_periksa.no_rawat like '%"+TCari.getText().trim()+"%' or pasien.no_rkm_medis like '%"+TCari.getText().trim()+"%' or "+
                                "pasien.nm_pasien like '%"+TCari.getText().trim()+"%' or catatan_observasi_ventilator.nip like '%"+TCari.getText().trim()+"%' or petugas.nama like '%"+TCari.getText().trim()+"%'or catatan_observasi_ventilator.kd_dokter like '%"+TCari.getText().trim()+"%' or dokter.nm_dokter like '%"+TCari.getText().trim()+"%') "+
                                "order by catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat ",param);
                        }
                        break;
                }
            }catch(Exception e){
                System.out.println("Notifikasi : "+e);
            }
        }
        this.setCursor(Cursor.getDefaultCursor());
}//GEN-LAST:event_BtnPrintActionPerformed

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

    private void KdPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdPetugasKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            NmPetugas.setText(Sequel.CariPetugas(KdPetugas.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Detik.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            Mode.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnPetugasActionPerformed(null);
        }
    }//GEN-LAST:event_KdPetugasKeyPressed

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasActionPerformed
        if (petugas == null || !petugas.isDisplayable()) {
            petugas=new DlgCariPetugas(null,false);
            petugas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            petugas.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(petugas.getTable().getSelectedRow()!= -1){
                        KdPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),0).toString());
                        NmPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),1).toString());
                    }   
                    KdPetugas.requestFocus(); 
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
        Valid.pindah(evt,Detik,Mode);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnCatatanObservasiVentilatorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCatatanObservasiVentilatorActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            Valid.MyReportqry("rptFormulirCatatanObservasiVentilator.jasper","report","::[ Formulir Catatan Observasi Ventilator ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,reg_periksa.tgl_registrasi,reg_periksa.jam_reg,"+
                    "pasien.jk,pasien.tgl_lahir,pasien.tmp_lahir,catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat,catatan_observasi_ventilator.mode,"+
                    "catatan_observasi_ventilator.vt,catatan_observasi_ventilator.pakar,catatan_observasi_ventilator.rr,catatan_observasi_ventilator.reefps,catatan_observasi_ventilator.ee,"+
                    "catatan_observasi_ventilator.peep,catatan_observasi_ventilator.fio,catatan_observasi_ventilator.pip,catatan_observasi_ventilator.tinsp,catatan_observasi_ventilator.slope,"+
                    "catatan_observasi_ventilator.trigger,catatan_observasi_ventilator.spo,catatan_observasi_ventilator.etco,catatan_observasi_ventilator.ve,catatan_observasi_ventilator.vte,catatan_observasi_ventilator.catatan,catatan_observasi_ventilator.nip,"+        
                    "petugas.nama,catatan_observasi_ventilator.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek from catatan_observasi_ventilator inner join reg_periksa on catatan_observasi_ventilator.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_observasi_ventilator.nip=petugas.nip "
                    + "inner join dokter on catatan_observasi_ventilator.kd_dokter = dokter.kd_dokter where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"' "+
                    "order by catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat",param);
        }
    }//GEN-LAST:event_MnCatatanObservasiVentilatorActionPerformed

    private void PakarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PakarKeyPressed
        Valid.pindah(evt,VT,RR);
    }//GEN-LAST:event_PakarKeyPressed

    private void REEFPSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_REEFPSKeyPressed
        Valid.pindah(evt,RR,EE);
    }//GEN-LAST:event_REEFPSKeyPressed

    private void VTKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VTKeyPressed
        Valid.pindah(evt,Mode,Pakar);
    }//GEN-LAST:event_VTKeyPressed

    private void RRKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RRKeyPressed
        Valid.pindah(evt,Pakar,REEFPS);
    }//GEN-LAST:event_RRKeyPressed

    private void EEKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_EEKeyPressed
        Valid.pindah(evt,REEFPS,BtnSimpan);
    }//GEN-LAST:event_EEKeyPressed

    private void ModeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ModeKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ModeKeyPressed

    private void SLOPEKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SLOPEKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SLOPEKeyPressed

    private void PEEPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PEEPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PEEPKeyPressed

    private void VEKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VEKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_VEKeyPressed

    private void FIOKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_FIOKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_FIOKeyPressed

    private void PIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PIPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PIPKeyPressed

    private void SPOKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SPOKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SPOKeyPressed

    private void ETCOKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ETCOKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ETCOKeyPressed

    private void CATATANKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CATATANKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CATATANKeyPressed

    private void TINSPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TINSPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TINSPKeyPressed

    private void TRIGGERKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TRIGGERKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TRIGGERKeyPressed

    private void VTEKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_VTEKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_VTEKeyPressed

    private void KdDokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdDokterKeyPressed

    }//GEN-LAST:event_KdDokterKeyPressed

    private void BtnDokterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokterActionPerformed
        if (dokter == null || !dokter.isDisplayable()) {
            dokter=new DlgCariDokter(null,false);
            dokter.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            dokter.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(dokter.getTable().getSelectedRow()!= -1){        
                         KdDokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),0).toString());
                         NmDokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),1).toString());
                    }  
                    BtnDokter.requestFocus();
                    dokter=null;
                }
            });
            dokter.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            dokter.setLocationRelativeTo(internalFrame1);
        }   
        if (dokter == null) return;
        dokter.isCek();
        if (dokter.isVisible()) {
            dokter.toFront();
            return;
        }
        dokter.setVisible(true);
    }//GEN-LAST:event_BtnDokterActionPerformed

    private void BtnDokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnDokterKeyPressed
        //Valid.pindah(evt,Monitoring,BtnSimpan);
    }//GEN-LAST:event_BtnDokterKeyPressed
	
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
            RMDataCatatanObservasiVentilator dialog = new RMDataCatatanObservasiVentilator(new javax.swing.JFrame(), true);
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
    private widget.editorpane LoadHTML;
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnDokter;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.TextBox CATATAN;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkKejadian;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Detik;
    private widget.TextBox EE;
    private widget.TextBox ETCO;
    private widget.TextBox FIO;
    private widget.PanelBiasa FormInput;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.TextBox KdDokter;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnCatatanObservasiVentilator;
    private widget.ComboBox Mode;
    private widget.TextBox KdPetugas;
    private widget.TextBox NmPetugas;
    private widget.TextBox NmDokter;
    private widget.TextBox PEEP;
    private widget.TextBox PIP;
    private widget.TextBox Pakar;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox REEFPS;
    private widget.TextBox RR;
    private widget.TextBox SLOPE;
    private widget.TextBox SPO;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.TextBox TINSP;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.ComboBox TRIGGER;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextBox Umur;
    private widget.TextBox VE;
    private widget.TextBox VT;
    private widget.TextBox VTE;
    private widget.Button btnPetugas;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel12;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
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
    private widget.Label jLabel4;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.Label label14;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            if(TCari.getText().trim().equals("")){
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat,catatan_observasi_ventilator.mode,"+
                    "catatan_observasi_ventilator.vt,catatan_observasi_ventilator.pakar,catatan_observasi_ventilator.rr,catatan_observasi_ventilator.reefps,catatan_observasi_ventilator.ee,"+
                    "catatan_observasi_ventilator.peep,catatan_observasi_ventilator.fio,catatan_observasi_ventilator.pip,catatan_observasi_ventilator.tinsp,catatan_observasi_ventilator.slope,"+
                    "catatan_observasi_ventilator.trigger,catatan_observasi_ventilator.spo,catatan_observasi_ventilator.etco,catatan_observasi_ventilator.ve,catatan_observasi_ventilator.vte,catatan_observasi_ventilator.catatan,"+        
                    "catatan_observasi_ventilator.nip,petugas.nama,catatan_observasi_ventilator.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek from catatan_observasi_ventilator inner join reg_periksa on catatan_observasi_ventilator.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_observasi_ventilator.nip=petugas.nip "+
                    "inner join dokter on catatan_observasi_ventilator.kd_dokter = dokter.kd_dokter where "+        
                    "catatan_observasi_ventilator.tgl_perawatan between ? and ? order by catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat");
            }else{
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat,catatan_observasi_ventilator.mode,"+
                    "catatan_observasi_ventilator.vt,catatan_observasi_ventilator.pakar,catatan_observasi_ventilator.rr,catatan_observasi_ventilator.reefps,catatan_observasi_ventilator.ee,"+
                    "catatan_observasi_ventilator.peep,catatan_observasi_ventilator.fio,catatan_observasi_ventilator.pip,catatan_observasi_ventilator.tinsp,catatan_observasi_ventilator.slope,"+
                    "catatan_observasi_ventilator.trigger,catatan_observasi_ventilator.spo,catatan_observasi_ventilator.etco,catatan_observasi_ventilator.ve,catatan_observasi_ventilator.vte,catatan_observasi_ventilator.catatan,"+        
                    "catatan_observasi_ventilator.nip,petugas.nama,catatan_observasi_ventilator.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek from catatan_observasi_ventilator inner join reg_periksa on catatan_observasi_ventilator.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_observasi_ventilator.nip=petugas.nip "+
                    "inner join dokter on catatan_observasi_ventilator.kd_dokter = dokter.kd_dokter where "+
                    "catatan_observasi_ventilator.tgl_perawatan between ? and ? and (reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? or pasien.nm_pasien like ? or catatan_observasi_ventilator.nip like ? or petugas.nama like ? or catatan_observasi_ventilator.kd_dokter like ? or dokter.nm_dokter like ?) "+
                    "order by catatan_observasi_ventilator.tgl_perawatan,catatan_observasi_ventilator.jam_rawat ");
            }
                
            try {
                if(TCari.getText().trim().equals("")){
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00");
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59");
                }else{
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00");
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59");
                    ps.setString(3,"%"+TCari.getText()+"%");
                    ps.setString(4,"%"+TCari.getText()+"%");
                    ps.setString(5,"%"+TCari.getText()+"%");
                    ps.setString(6,"%"+TCari.getText()+"%");
                    ps.setString(7,"%"+TCari.getText()+"%");
                    ps.setString(8,"%"+TCari.getText()+"%");
                    ps.setString(9,"%"+TCari.getText()+"%");
                }
                    
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("umurdaftar")+" "+rs.getString("sttsumur"),rs.getString("jk"),rs.getDate("tgl_lahir"),
                        rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),rs.getString("mode"),rs.getString("vt"),
                        rs.getString("pakar"),rs.getString("rr"),rs.getString("reefps"),rs.getString("ee"),
                        rs.getString("peep"),rs.getString("fio"),rs.getString("pip"),rs.getString("tinsp"),rs.getString("slope"),
                        rs.getString("trigger"),rs.getString("spo"),rs.getString("etco"),rs.getString("ve"),rs.getString("vte"),rs.getString("catatan"),                        
                        rs.getString("nip"),rs.getString("nama"),rs.getString("kd_dokter"),rs.getString("nm_dokter")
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        LCount.setText(""+tabMode.getRowCount());
    }
    
    public void emptTeks() {
        Mode.setSelectedIndex(0);
        VT.setText("");
        Pakar.setText("");
        RR.setText("");
        REEFPS.setText("");
        EE.setText("");
        PEEP.setText("");
        FIO.setText("");
        PIP.setText("");
        TINSP.setText("");
        SLOPE.setText("");
        TRIGGER.setSelectedIndex(0);
        SPO.setText("");
        ETCO.setText("");
        VE.setText("");
        VTE.setText("");
        CATATAN.setText("");
        KdDokter.setText("");
        NmDokter.setText("");
        Tanggal.setDate(new Date());
        Mode.requestFocus();
    } 

    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            Umur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            Jam.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString().substring(0,2));
            Menit.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString().substring(3,5));
            Detik.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString().substring(6,8));
            Mode.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            VT.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            Pakar.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            RR.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            REEFPS.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            EE.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            PEEP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            FIO.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            PIP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            TINSP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
            SLOPE.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            TRIGGER.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            SPO.setText(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());            
            ETCO.setText(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());
            VE.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            VTE.setText(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());
            CATATAN.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            KdDokter.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            NmDokter.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());  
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
                    TanggalRegistrasi.setText(rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg"));
                    TglLahir.setText(rs.getString("tgl_lahir"));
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
            PanelInput.setPreferredSize(new Dimension(WIDTH,215));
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
        BtnSimpan.setEnabled(akses.getcatatan_observasi_ventilator());
        BtnHapus.setEnabled(akses.getcatatan_observasi_ventilator());
        BtnEdit.setEnabled(akses.getcatatan_observasi_ventilator());
        BtnPrint.setEnabled(akses.getcatatan_observasi_ventilator()); 
        if(akses.getjml2()>=1){
            KdPetugas.setEditable(false);
            btnPetugas.setEnabled(false);
            KdPetugas.setText(akses.getkode());
            NmPetugas.setText(Sequel.CariPetugas(KdPetugas.getText()));
            if(NmPetugas.getText().equals("")){
                KdPetugas.setText("");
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
        timerJam = new javax.swing.Timer(1000, taskPerformer);
        timerJam.start();
    }

    private void ganti() {
        if(Sequel.mengedittf("catatan_observasi_ventilator","tgl_perawatan=? and jam_rawat=? and no_rawat=?","no_rawat=?,tgl_perawatan=?,jam_rawat=?,mode=?,vt=?,pakar=?,rr=?,reefps=?,ee=?,"
            + "peep=?,fio=?,pip=?,tinsp=?,slope=?,`trigger`=?,spo=?,etco=?,ve=?,vte=?,catatan=?,nip=?,kd_dokter=?",25,new String[]{
            TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+""),Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            Mode.getSelectedItem().toString(),VT.getText(),Pakar.getText(),RR.getText(),REEFPS.getText(),EE.getText(),
            PEEP.getText(),FIO.getText(),PIP.getText(),TINSP.getText(),SLOPE.getText(),TRIGGER.getSelectedItem().toString(),
            SPO.getText(),ETCO.getText(),VE.getText(),VTE.getText(),CATATAN.getText(),
            KdPetugas.getText(),KdDokter.getText(),tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),
            tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
            tbObat.setValueAt(Umur.getText(),tbObat.getSelectedRow(),3);
            tbObat.setValueAt(JK.getText(),tbObat.getSelectedRow(),4);
            tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),5);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+""),tbObat.getSelectedRow(),6);
            tbObat.setValueAt(Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),tbObat.getSelectedRow(),7);
            tbObat.setValueAt(Mode.getSelectedItem().toString(),tbObat.getSelectedRow(),8);
            tbObat.setValueAt(VT.getText(),tbObat.getSelectedRow(),9);
            tbObat.setValueAt(Pakar.getText(),tbObat.getSelectedRow(),10);
            tbObat.setValueAt(RR.getText(),tbObat.getSelectedRow(),11);
            tbObat.setValueAt(REEFPS.getText(),tbObat.getSelectedRow(),12);
            tbObat.setValueAt(EE.getText(),tbObat.getSelectedRow(),13);
            tbObat.setValueAt(PEEP.getText(),tbObat.getSelectedRow(),14);
            tbObat.setValueAt(FIO.getText(),tbObat.getSelectedRow(),15);
            tbObat.setValueAt(PIP.getText(),tbObat.getSelectedRow(),16);
            tbObat.setValueAt(TINSP.getText(),tbObat.getSelectedRow(),17);
            tbObat.setValueAt(SLOPE.getText(),tbObat.getSelectedRow(),18);
            tbObat.setValueAt(TRIGGER.getSelectedItem().toString(),tbObat.getSelectedRow(),19);
            tbObat.setValueAt(SPO.getText(),tbObat.getSelectedRow(),20);
            tbObat.setValueAt(ETCO.getText(),tbObat.getSelectedRow(),21);
            tbObat.setValueAt(VE.getText(),tbObat.getSelectedRow(),22);
            tbObat.setValueAt(VTE.getText(),tbObat.getSelectedRow(),23);
            tbObat.setValueAt(CATATAN.getText(),tbObat.getSelectedRow(),24);
            tbObat.setValueAt(KdPetugas.getText(),tbObat.getSelectedRow(),25);
            tbObat.setValueAt(NmPetugas.getText(),tbObat.getSelectedRow(),26);
            tbObat.setValueAt(KdDokter.getText(),tbObat.getSelectedRow(),27);            
            tbObat.setValueAt(NmDokter.getText(),tbObat.getSelectedRow(),28);
            emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from catatan_observasi_ventilator where tgl_perawatan=? and jam_rawat=? and no_rawat=?",3,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void simpan() {
        if(Sequel.menyimpantf("catatan_observasi_ventilator","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","Data",22,new String[]{
            TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+""),Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            Mode.getSelectedItem().toString(),VT.getText(),Pakar.getText(),RR.getText(),REEFPS.getText(),EE.getText(),
            PEEP.getText(),FIO.getText(),PIP.getText(),TINSP.getText(),SLOPE.getText(),TRIGGER.getSelectedItem().toString(),
            SPO.getText(),ETCO.getText(),VE.getText(),VTE.getText(),CATATAN.getText(),
            KdPetugas.getText(),KdDokter.getText()
        })==true){
            tabMode.addRow(new Object[]{
                TNoRw.getText(),TNoRM.getText(),TPasien.getText(),Umur.getText(),JK.getText(),TglLahir.getText(),
                Valid.SetTgl(Tanggal.getSelectedItem()+""),Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                Mode.getSelectedItem().toString(),VT.getText(),Pakar.getText(),RR.getText(),REEFPS.getText(),EE.getText(),
                PEEP.getText(),FIO.getText(),PIP.getText(),TINSP.getText(),SLOPE.getText(),TRIGGER.getSelectedItem().toString(),
                SPO.getText(),ETCO.getText(),VE.getText(),VTE.getText(),CATATAN.getText(),
                KdPetugas.getText(),NmPetugas.getText(),KdDokter.getText(),NmDokter.getText()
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
        if (timerJam != null) {
            timerJam.stop();
        }
        executor.shutdownNow();
        super.dispose();
    }
    
    @Override
    public void addNotify() {
        super.addNotify();
        if (timerJam != null && !timerJam.isRunning()) {
            timerJam.start();
        }
    }
}
