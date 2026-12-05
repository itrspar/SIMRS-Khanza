/*
 * By Mas Elkhanza
 */


package rekammedis;

import bridging.ApiOrthanc;
import bridging.OrthancDICOM;
import com.fasterxml.jackson.databind.JsonNode;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.HyperlinkEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import kepegawaian.DlgCariDokter;
import kepegawaian.DlgCariPegawai;


/**
 *
 * @author perpustakaan
 */
public final class RMHasilPemeriksaanUSG extends javax.swing.JDialog {
    private final DefaultTableModel tabMode,tabModeDicom;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;
    private DlgCariDokter dokter;
    private DlgCariPegawai pegawai;
    private StringBuilder htmlContent;
    private String finger="";
    private JsonNode root;
    private String TANGGALMUNDUR="yes";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMHasilPemeriksaanUSG(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        
        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.RM","Nama Pasien","Tgl.Lahir","Kode Dokter","Nama Dokter","Tanggal","Kiriman Dari","Diagnosa Klinis",
            "HTA","Jenis Prestasi","GS","CRL","DBP","FL","AC","TBJ","Usia Kehamilan","Plasenta Berimplatansi","Derajat Maturitas","Air Ketuban","Janin",
            "Peluang Kelamin Janin 1","Peluang Kelamin Janin 2","Peluang Kelamin Janin 3","Indeks Cairan Ketuban (ICK)","Kelainan Kongenital Mayor","Kesimpulan","NIP","Nama"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        
        tbObat.setModel(tabMode);
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 28; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(70);
            }else if(i==2){
                column.setPreferredWidth(150);
            }else if(i==3){
                column.setPreferredWidth(65);
            }else if(i==4){
                column.setPreferredWidth(80);
            }else if(i==5){
                column.setPreferredWidth(150);
            }else if(i==6){
                column.setPreferredWidth(115);
            }else if(i==7){
                column.setPreferredWidth(150);
            }else if(i==8){
                column.setPreferredWidth(150);
            }else if(i==9){
                column.setPreferredWidth(130);
            }else if(i==10){
                column.setPreferredWidth(150);
            }else if(i==11){
                column.setPreferredWidth(40);
            }else if(i==12){
                column.setPreferredWidth(40);
            }else if(i==13){
                column.setPreferredWidth(40);
            }else if(i==14){
                column.setPreferredWidth(40);
            }else if(i==15){
                column.setPreferredWidth(40);
            }else if(i==16){
                column.setPreferredWidth(40);
            }else if(i==17){
                column.setPreferredWidth(85);
            }else if(i==18){
                column.setPreferredWidth(150);
            }else if(i==19){
                column.setPreferredWidth(94);
            }else if(i==20){
                column.setPreferredWidth(65);
            }else if(i==21){
                column.setPreferredWidth(69);
            }else if(i==22){
                column.setPreferredWidth(69);
            }else if(i==23){
                column.setPreferredWidth(69);
            }else if(i==24){
                column.setPreferredWidth(69);   
            }else if(i==25){
                column.setPreferredWidth(147);
            }else if(i==26){
                column.setPreferredWidth(160);
            }else if(i==27){
                column.setPreferredWidth(300);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        
        tabModeDicom=new DefaultTableModel(null,new Object[]{
            "UUID Pasien","ID Studies","ID Series"}){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbListDicom.setModel(tabModeDicom);
        tbListDicom.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbListDicom.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 3; i++) {
            TableColumn column = tbListDicom.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(100);
            }else if(i==1){
                column.setPreferredWidth(270);
            }else if(i==2){
                column.setPreferredWidth(270);
            }
        }
        tbListDicom.setDefaultRenderer(Object.class, new WarnaTable());
        
        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        KirimanDari.setDocument(new batasInput((int)50).getKata(KirimanDari));
        DiagnosaKlinis.setDocument(new batasInput((int)50).getKata(DiagnosaKlinis));
        HTA.setDocument(new batasInput((int)40).getKata(HTA));
        JenisPrestasi.setDocument(new batasInput((int)100).getKata(JenisPrestasi));
        UkuranKantong.setDocument(new batasInput((int)60).getKata(UkuranKantong));
        UkuranBokong.setDocument(new batasInput((int)60).getKata(UkuranBokong));
        DiameterBiparietal.setDocument(new batasInput((int)60).getKata(DiameterBiparietal));
        PanjangFemur.setDocument(new batasInput((int)60).getKata(PanjangFemur));
        LingkarAbdomen.setDocument(new batasInput((int)60).getKata(LingkarAbdomen));
        TafsiranBerat.setDocument(new batasInput((int)60).getKata(TafsiranBerat));
        UsiaKehamilan.setDocument(new batasInput((int)15).getKata(UsiaKehamilan));
        Plasenta.setDocument(new batasInput((int)50).getKata(Plasenta));
        IndexCairan.setDocument(new batasInput((int)40).getKata(IndexCairan));
        Kelainan.setDocument(new batasInput((int)60).getKata(Kelainan));
        Kesimpulan.setDocument(new batasInput((int)200).getKata(Kesimpulan));
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
             
        ChkAccor.setSelected(false);
        isPhoto();
        
        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        LoadHTML2.setEditable(false);
        LoadHTML2.addHyperlinkListener(e -> {
            if (HyperlinkEvent.EventType.ACTIVATED.equals(e.getEventType())) {
              Desktop desktop = Desktop.getDesktop();
              try {
                desktop.browse(e.getURL().toURI());
              } catch (Exception ex) {
                ex.printStackTrace();
              }
            }
        });
        LoadHTML2.setEditorKit(kit);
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
        LoadHTML.setDocument(kit.createDefaultDocument());
        LoadHTML2.setDocument(kit.createDefaultDocument());
        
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
        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnPenilaianMedis = new javax.swing.JMenuItem();
        TanggalRegistrasi = new widget.TextBox();
        internalFrame1 = new widget.InternalFrame();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnPrint = new widget.Button();
        BtnAll = new widget.Button();
        BtnKeluar = new widget.Button();
        TabRawat = new javax.swing.JTabbedPane();
        internalFrame2 = new widget.InternalFrame();
        scrollInput = new widget.ScrollPane();
        FormInput = new widget.PanelBiasa();
        TNoRw = new widget.TextBox();
        TPasien = new widget.TextBox();
        TNoRM = new widget.TextBox();
        label14 = new widget.Label();
        KdDokter = new widget.TextBox();
        NmDokter = new widget.TextBox();
        BtnDokter = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jLabel10 = new widget.Label();
        jSeparator1 = new javax.swing.JSeparator();
        label11 = new widget.Label();
        Tanggal = new widget.Tanggal();
        jLabel30 = new widget.Label();
        KirimanDari = new widget.TextBox();
        jLabel31 = new widget.Label();
        HTA = new widget.TextBox();
        jLabel32 = new widget.Label();
        DiagnosaKlinis = new widget.TextBox();
        jLabel34 = new widget.Label();
        JenisPrestasi = new widget.TextBox();
        jLabel35 = new widget.Label();
        jLabel36 = new widget.Label();
        jLabel37 = new widget.Label();
        jLabel38 = new widget.Label();
        jLabel39 = new widget.Label();
        jLabel40 = new widget.Label();
        UsiaKehamilan = new widget.TextBox();
        jLabel41 = new widget.Label();
        Plasenta = new widget.TextBox();
        jLabel125 = new widget.Label();
        DerajatMaturitas = new widget.ComboBox();
        JumlahAir = new widget.ComboBox();
        jLabel126 = new widget.Label();
        jLabel42 = new widget.Label();
        IndexCairan = new widget.TextBox();
        Kelainan = new widget.TextBox();
        jLabel43 = new widget.Label();
        jLabel127 = new widget.Label();
        PeluangSex = new widget.ComboBox();
        jLabel44 = new widget.Label();
        scrollPane17 = new widget.ScrollPane();
        Kesimpulan = new widget.TextArea();
        jLabel128 = new widget.Label();
        PeluangSex2 = new widget.ComboBox();
        jLabel129 = new widget.Label();
        PeluangSex3 = new widget.ComboBox();
        Janin = new widget.ComboBox();
        KdPeg = new widget.TextBox();
        label15 = new widget.Label();
        NmPeg = new widget.TextBox();
        BtnPeg = new widget.Button();
        jLabel132 = new widget.Label();
        jLabel133 = new widget.Label();
        jLabel137 = new widget.Label();
        jLabel45 = new widget.Label();
        scrollPane18 = new widget.ScrollPane();
        UkuranKantong = new widget.TextArea();
        jLabel139 = new widget.Label();
        scrollPane19 = new widget.ScrollPane();
        UkuranBokong = new widget.TextArea();
        jLabel140 = new widget.Label();
        scrollPane20 = new widget.ScrollPane();
        DiameterBiparietal = new widget.TextArea();
        jLabel138 = new widget.Label();
        scrollPane21 = new widget.ScrollPane();
        PanjangFemur = new widget.TextArea();
        jLabel141 = new widget.Label();
        scrollPane22 = new widget.ScrollPane();
        LingkarAbdomen = new widget.TextArea();
        scrollPane23 = new widget.ScrollPane();
        TafsiranBerat = new widget.TextArea();
        internalFrame3 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        panelGlass9 = new widget.panelisi();
        jLabel19 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel21 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        PanelAccor = new widget.PanelBiasa();
        ChkAccor = new widget.CekBox();
        TabData = new javax.swing.JTabbedPane();
        FormPhoto = new widget.PanelBiasa();
        FormPass3 = new widget.PanelBiasa();
        btnAmbil = new widget.Button();
        BtnRefreshPhoto1 = new widget.Button();
        BtnKirimOrthanc = new widget.Button();
        btnAmbilKamera = new widget.Button();
        Scroll5 = new widget.ScrollPane();
        LoadHTML2 = new widget.editorpane();
        FormOrthan = new widget.PanelBiasa();
        Scroll6 = new widget.ScrollPane();
        tbListDicom = new widget.Table();
        panelGlass7 = new widget.panelisi();
        btnDicom = new widget.Button();

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPenilaianMedis.setBackground(new java.awt.Color(255, 255, 254));
        MnPenilaianMedis.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPenilaianMedis.setForeground(new java.awt.Color(50, 50, 50));
        MnPenilaianMedis.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPenilaianMedis.setText("Formulir Hasil Pemeriksaan USG");
        MnPenilaianMedis.setName("MnPenilaianMedis"); // NOI18N
        MnPenilaianMedis.setPreferredSize(new java.awt.Dimension(220, 26));
        MnPenilaianMedis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPenilaianMedisActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPenilaianMedis);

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Hasil Pemeriksaan USG Kebidanan ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setPreferredSize(new java.awt.Dimension(467, 500));
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 54));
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

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(100, 30));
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
        panelGlass8.add(BtnAll);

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

        internalFrame1.add(panelGlass8, java.awt.BorderLayout.PAGE_END);

        TabRawat.setBackground(new java.awt.Color(254, 255, 254));
        TabRawat.setForeground(new java.awt.Color(50, 50, 50));
        TabRawat.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        TabRawat.setName("TabRawat"); // NOI18N
        TabRawat.setPreferredSize(new java.awt.Dimension(457, 480));

        internalFrame2.setBorder(null);
        internalFrame2.setName("internalFrame2"); // NOI18N
        internalFrame2.setPreferredSize(new java.awt.Dimension(102, 480));
        internalFrame2.setLayout(new java.awt.BorderLayout(1, 1));

        scrollInput.setName("scrollInput"); // NOI18N
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 557));

        FormInput.setBackground(new java.awt.Color(255, 255, 255));
        FormInput.setBorder(null);
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(750, 535));
        FormInput.setLayout(null);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(74, 10, 131, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        FormInput.add(TPasien);
        TPasien.setBounds(309, 10, 260, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        FormInput.add(TNoRM);
        TNoRM.setBounds(207, 10, 100, 23);

        label14.setText("Dokter :");
        label14.setName("label14"); // NOI18N
        label14.setPreferredSize(new java.awt.Dimension(70, 23));
        FormInput.add(label14);
        label14.setBounds(0, 40, 70, 23);

        KdDokter.setEditable(false);
        KdDokter.setName("KdDokter"); // NOI18N
        KdDokter.setPreferredSize(new java.awt.Dimension(80, 23));
        FormInput.add(KdDokter);
        KdDokter.setBounds(74, 40, 110, 23);

        NmDokter.setEditable(false);
        NmDokter.setName("NmDokter"); // NOI18N
        NmDokter.setPreferredSize(new java.awt.Dimension(207, 23));
        FormInput.add(NmDokter);
        NmDokter.setBounds(186, 40, 295, 23);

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
        BtnDokter.setBounds(484, 40, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(580, 10, 60, 23);

        TglLahir.setEditable(false);
        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(644, 10, 80, 23);

        jLabel10.setText("No.Rawat :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(0, 10, 70, 23);

        jSeparator1.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator1.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator1.setName("jSeparator1"); // NOI18N
        FormInput.add(jSeparator1);
        jSeparator1.setBounds(0, 110, 750, 1);

        label11.setText("Tanggal :");
        label11.setName("label11"); // NOI18N
        label11.setPreferredSize(new java.awt.Dimension(70, 23));
        FormInput.add(label11);
        label11.setBounds(538, 40, 52, 23);

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "02-03-2026 09:17:49" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy HH:mm:ss");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(594, 40, 130, 23);

        jLabel30.setText("Kiriman Dari :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(0, 120, 83, 23);

        KirimanDari.setFocusTraversalPolicyProvider(true);
        KirimanDari.setName("KirimanDari"); // NOI18N
        KirimanDari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KirimanDariKeyPressed(evt);
            }
        });
        FormInput.add(KirimanDari);
        KirimanDari.setBounds(90, 120, 270, 23);

        jLabel31.setText("HTA :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(0, 150, 83, 23);

        HTA.setFocusTraversalPolicyProvider(true);
        HTA.setName("HTA"); // NOI18N
        HTA.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HTAKeyPressed(evt);
            }
        });
        FormInput.add(HTA);
        HTA.setBounds(90, 150, 270, 23);

        jLabel32.setText("Diagnosa Klinis :");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(360, 120, 90, 23);

        DiagnosaKlinis.setFocusTraversalPolicyProvider(true);
        DiagnosaKlinis.setName("DiagnosaKlinis"); // NOI18N
        DiagnosaKlinis.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaKlinisKeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaKlinis);
        DiagnosaKlinis.setBounds(450, 120, 270, 23);

        jLabel34.setText("Ukuran Bokong - Kepala (CRL) :");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(360, 190, 180, 23);

        JenisPrestasi.setFocusTraversalPolicyProvider(true);
        JenisPrestasi.setName("JenisPrestasi"); // NOI18N
        JenisPrestasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JenisPrestasiKeyPressed(evt);
            }
        });
        FormInput.add(JenisPrestasi);
        JenisPrestasi.setBounds(450, 150, 270, 23);

        jLabel35.setText("Jenis Prestasi :");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(360, 150, 90, 23);

        jLabel36.setText("Diameter Biparietal (DBP) :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(730, 190, 150, 23);

        jLabel37.setText("Panjang Femur (FL) :");
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(0, 270, 165, 23);

        jLabel38.setText("Lingkar Abdomen (AC) :");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(360, 270, 180, 23);

        jLabel39.setText("Tafsiran berat Janin (TBJ) :");
        jLabel39.setName("jLabel39"); // NOI18N
        FormInput.add(jLabel39);
        jLabel39.setBounds(730, 270, 150, 23);

        jLabel40.setText("Usia Kehamilan Sesuai :");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(0, 350, 165, 23);

        UsiaKehamilan.setFocusTraversalPolicyProvider(true);
        UsiaKehamilan.setName("UsiaKehamilan"); // NOI18N
        UsiaKehamilan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                UsiaKehamilanKeyPressed(evt);
            }
        });
        FormInput.add(UsiaKehamilan);
        UsiaKehamilan.setBounds(170, 350, 130, 23);

        jLabel41.setText("Plasenta Berimplatansi Di :");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(300, 350, 150, 23);

        Plasenta.setFocusTraversalPolicyProvider(true);
        Plasenta.setName("Plasenta"); // NOI18N
        Plasenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PlasentaKeyPressed(evt);
            }
        });
        FormInput.add(Plasenta);
        Plasenta.setBounds(450, 350, 270, 23);

        jLabel125.setText("Derajat Maturitas Plasenta :");
        jLabel125.setName("jLabel125"); // NOI18N
        FormInput.add(jLabel125);
        jLabel125.setBounds(740, 350, 140, 23);

        DerajatMaturitas.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "0", "1", "2", "3" }));
        DerajatMaturitas.setName("DerajatMaturitas"); // NOI18N
        DerajatMaturitas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DerajatMaturitasKeyPressed(evt);
            }
        });
        FormInput.add(DerajatMaturitas);
        DerajatMaturitas.setBounds(890, 350, 60, 23);

        JumlahAir.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Cukup", "Oligohidramnion", "Polihidramnion" }));
        JumlahAir.setName("JumlahAir"); // NOI18N
        JumlahAir.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JumlahAirKeyPressed(evt);
            }
        });
        FormInput.add(JumlahAir);
        JumlahAir.setBounds(1080, 350, 100, 23);

        jLabel126.setText("Jumlah Air Ketuban :");
        jLabel126.setName("jLabel126"); // NOI18N
        FormInput.add(jLabel126);
        jLabel126.setBounds(950, 350, 120, 23);

        jLabel42.setText("Indeks Cairan Ketuban (ICK) :");
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(30, 410, 165, 23);

        IndexCairan.setFocusTraversalPolicyProvider(true);
        IndexCairan.setName("IndexCairan"); // NOI18N
        IndexCairan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                IndexCairanKeyPressed(evt);
            }
        });
        FormInput.add(IndexCairan);
        IndexCairan.setBounds(200, 410, 160, 23);

        Kelainan.setFocusTraversalPolicyProvider(true);
        Kelainan.setName("Kelainan"); // NOI18N
        Kelainan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KelainanKeyPressed(evt);
            }
        });
        FormInput.add(Kelainan);
        Kelainan.setBounds(520, 410, 240, 23);

        jLabel43.setText("Kelainan Kongenital Mayor :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(350, 410, 160, 23);

        jLabel127.setText("Peluang Kelamin Janin 1 :");
        jLabel127.setName("jLabel127"); // NOI18N
        FormInput.add(jLabel127);
        jLabel127.setBounds(220, 380, 130, 23);

        PeluangSex.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Laki-laki", "Perempuan", "-" }));
        PeluangSex.setName("PeluangSex"); // NOI18N
        PeluangSex.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PeluangSexKeyPressed(evt);
            }
        });
        FormInput.add(PeluangSex);
        PeluangSex.setBounds(350, 380, 105, 23);

        jLabel44.setText("Kesimpulan :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(30, 440, 165, 23);

        scrollPane17.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane17.setName("scrollPane17"); // NOI18N

        Kesimpulan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Kesimpulan.setColumns(20);
        Kesimpulan.setRows(5);
        Kesimpulan.setName("Kesimpulan"); // NOI18N
        Kesimpulan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KesimpulanKeyPressed(evt);
            }
        });
        scrollPane17.setViewportView(Kesimpulan);

        FormInput.add(scrollPane17);
        scrollPane17.setBounds(200, 440, 555, 63);

        jLabel128.setText("Peluang Kelamin Janin 2 :");
        jLabel128.setName("jLabel128"); // NOI18N
        FormInput.add(jLabel128);
        jLabel128.setBounds(470, 380, 130, 23);

        PeluangSex2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Laki-laki", "Perempuan", "-" }));
        PeluangSex2.setSelectedIndex(2);
        PeluangSex2.setName("PeluangSex2"); // NOI18N
        PeluangSex2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PeluangSex2KeyPressed(evt);
            }
        });
        FormInput.add(PeluangSex2);
        PeluangSex2.setBounds(600, 380, 105, 23);

        jLabel129.setText("Peluang Kelamin Janin 3 :");
        jLabel129.setName("jLabel129"); // NOI18N
        FormInput.add(jLabel129);
        jLabel129.setBounds(710, 380, 130, 23);

        PeluangSex3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Laki-laki", "Perempuan", "-" }));
        PeluangSex3.setSelectedIndex(2);
        PeluangSex3.setName("PeluangSex3"); // NOI18N
        PeluangSex3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PeluangSex3KeyPressed(evt);
            }
        });
        FormInput.add(PeluangSex3);
        PeluangSex3.setBounds(840, 380, 105, 23);

        Janin.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tunggal", "Gemelli", "Triplet" }));
        Janin.setName("Janin"); // NOI18N
        Janin.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JaninKeyPressed(evt);
            }
        });
        FormInput.add(Janin);
        Janin.setBounds(80, 380, 140, 23);

        KdPeg.setEditable(false);
        KdPeg.setName("KdPeg"); // NOI18N
        KdPeg.setPreferredSize(new java.awt.Dimension(80, 23));
        FormInput.add(KdPeg);
        KdPeg.setBounds(120, 70, 110, 23);

        label15.setText("Dokter / Petugas :");
        label15.setName("label15"); // NOI18N
        label15.setPreferredSize(new java.awt.Dimension(70, 23));
        FormInput.add(label15);
        label15.setBounds(20, 70, 100, 23);

        NmPeg.setEditable(false);
        NmPeg.setName("NmPeg"); // NOI18N
        NmPeg.setPreferredSize(new java.awt.Dimension(207, 23));
        FormInput.add(NmPeg);
        NmPeg.setBounds(240, 70, 295, 23);

        BtnPeg.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPeg.setMnemonic('2');
        BtnPeg.setToolTipText("Alt+2");
        BtnPeg.setName("BtnPeg"); // NOI18N
        BtnPeg.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnPeg.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPegActionPerformed(evt);
            }
        });
        BtnPeg.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnPegKeyPressed(evt);
            }
        });
        FormInput.add(BtnPeg);
        BtnPeg.setBounds(540, 70, 28, 23);

        jLabel132.setText("Janin :");
        jLabel132.setName("jLabel132"); // NOI18N
        FormInput.add(jLabel132);
        jLabel132.setBounds(20, 380, 60, 23);

        jLabel133.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel133.setText("mm");
        jLabel133.setName("jLabel133"); // NOI18N
        FormInput.add(jLabel133);
        jLabel133.setBounds(340, 190, 30, 23);

        jLabel137.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel137.setText("gr");
        jLabel137.setName("jLabel137"); // NOI18N
        FormInput.add(jLabel137);
        jLabel137.setBounds(1050, 270, 30, 23);

        jLabel45.setText("Ukuran Kantong Gestasi (GS) :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(0, 190, 165, 23);

        scrollPane18.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane18.setName("scrollPane18"); // NOI18N
        scrollPane18.setPreferredSize(new java.awt.Dimension(60, 60));

        UkuranKantong.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        UkuranKantong.setColumns(20);
        UkuranKantong.setRows(5);
        UkuranKantong.setName("UkuranKantong"); // NOI18N
        UkuranKantong.setPreferredSize(new java.awt.Dimension(120, 72));
        UkuranKantong.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                UkuranKantongKeyPressed(evt);
            }
        });
        scrollPane18.setViewportView(UkuranKantong);

        FormInput.add(scrollPane18);
        scrollPane18.setBounds(170, 190, 170, 63);

        jLabel139.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel139.setText("mm");
        jLabel139.setName("jLabel139"); // NOI18N
        FormInput.add(jLabel139);
        jLabel139.setBounds(710, 190, 30, 23);

        scrollPane19.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane19.setName("scrollPane19"); // NOI18N
        scrollPane19.setPreferredSize(new java.awt.Dimension(60, 60));

        UkuranBokong.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        UkuranBokong.setColumns(20);
        UkuranBokong.setRows(5);
        UkuranBokong.setName("UkuranBokong"); // NOI18N
        UkuranBokong.setPreferredSize(new java.awt.Dimension(120, 72));
        UkuranBokong.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                UkuranBokongKeyPressed(evt);
            }
        });
        scrollPane19.setViewportView(UkuranBokong);

        FormInput.add(scrollPane19);
        scrollPane19.setBounds(540, 190, 170, 63);

        jLabel140.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel140.setText("mm");
        jLabel140.setName("jLabel140"); // NOI18N
        FormInput.add(jLabel140);
        jLabel140.setBounds(1050, 190, 30, 23);

        scrollPane20.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane20.setName("scrollPane20"); // NOI18N
        scrollPane20.setPreferredSize(new java.awt.Dimension(60, 35));

        DiameterBiparietal.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        DiameterBiparietal.setColumns(20);
        DiameterBiparietal.setRows(5);
        DiameterBiparietal.setName("DiameterBiparietal"); // NOI18N
        DiameterBiparietal.setPreferredSize(new java.awt.Dimension(120, 72));
        DiameterBiparietal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiameterBiparietalKeyPressed(evt);
            }
        });
        scrollPane20.setViewportView(DiameterBiparietal);

        FormInput.add(scrollPane20);
        scrollPane20.setBounds(880, 190, 170, 63);

        jLabel138.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel138.setText("mm");
        jLabel138.setName("jLabel138"); // NOI18N
        FormInput.add(jLabel138);
        jLabel138.setBounds(340, 270, 30, 23);

        scrollPane21.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane21.setName("scrollPane21"); // NOI18N
        scrollPane21.setPreferredSize(new java.awt.Dimension(60, 35));

        PanjangFemur.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        PanjangFemur.setColumns(20);
        PanjangFemur.setRows(5);
        PanjangFemur.setName("PanjangFemur"); // NOI18N
        PanjangFemur.setPreferredSize(new java.awt.Dimension(120, 72));
        PanjangFemur.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PanjangFemurKeyPressed(evt);
            }
        });
        scrollPane21.setViewportView(PanjangFemur);

        FormInput.add(scrollPane21);
        scrollPane21.setBounds(170, 270, 170, 63);

        jLabel141.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel141.setText("mm");
        jLabel141.setName("jLabel141"); // NOI18N
        FormInput.add(jLabel141);
        jLabel141.setBounds(710, 270, 30, 23);

        scrollPane22.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane22.setName("scrollPane22"); // NOI18N
        scrollPane22.setPreferredSize(new java.awt.Dimension(60, 35));

        LingkarAbdomen.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        LingkarAbdomen.setColumns(20);
        LingkarAbdomen.setRows(5);
        LingkarAbdomen.setName("LingkarAbdomen"); // NOI18N
        LingkarAbdomen.setPreferredSize(new java.awt.Dimension(120, 72));
        LingkarAbdomen.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                LingkarAbdomenKeyPressed(evt);
            }
        });
        scrollPane22.setViewportView(LingkarAbdomen);

        FormInput.add(scrollPane22);
        scrollPane22.setBounds(540, 270, 170, 63);

        scrollPane23.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane23.setName("scrollPane23"); // NOI18N
        scrollPane23.setPreferredSize(new java.awt.Dimension(60, 35));

        TafsiranBerat.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        TafsiranBerat.setColumns(20);
        TafsiranBerat.setRows(5);
        TafsiranBerat.setName("TafsiranBerat"); // NOI18N
        TafsiranBerat.setPreferredSize(new java.awt.Dimension(120, 72));
        TafsiranBerat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TafsiranBeratKeyPressed(evt);
            }
        });
        scrollPane23.setViewportView(TafsiranBerat);

        FormInput.add(scrollPane23);
        scrollPane23.setBounds(880, 270, 170, 63);

        scrollInput.setViewportView(FormInput);

        internalFrame2.add(scrollInput, java.awt.BorderLayout.CENTER);

        TabRawat.addTab("Input Hasil Pemeriksaan USG", internalFrame2);

        internalFrame3.setBorder(null);
        internalFrame3.setName("internalFrame3"); // NOI18N
        internalFrame3.setLayout(new java.awt.BorderLayout(1, 1));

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

        internalFrame3.add(Scroll, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel19.setText("Tanggal :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "02-03-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel21);

        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "02-03-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(205, 23));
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

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(LCount);

        internalFrame3.add(panelGlass9, java.awt.BorderLayout.PAGE_END);

        PanelAccor.setBackground(new java.awt.Color(255, 255, 255));
        PanelAccor.setName("PanelAccor"); // NOI18N
        PanelAccor.setPreferredSize(new java.awt.Dimension(430, 43));
        PanelAccor.setLayout(new java.awt.BorderLayout(1, 1));

        ChkAccor.setBackground(new java.awt.Color(255, 250, 250));
        ChkAccor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/kiri.png"))); // NOI18N
        ChkAccor.setSelected(true);
        ChkAccor.setFocusable(false);
        ChkAccor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkAccor.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkAccor.setName("ChkAccor"); // NOI18N
        ChkAccor.setPreferredSize(new java.awt.Dimension(15, 20));
        ChkAccor.setRolloverIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/kiri.png"))); // NOI18N
        ChkAccor.setRolloverSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/kanan.png"))); // NOI18N
        ChkAccor.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/kanan.png"))); // NOI18N
        ChkAccor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkAccorActionPerformed(evt);
            }
        });
        PanelAccor.add(ChkAccor, java.awt.BorderLayout.WEST);

        TabData.setBackground(new java.awt.Color(254, 255, 254));
        TabData.setForeground(new java.awt.Color(50, 50, 50));
        TabData.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        TabData.setName("TabData"); // NOI18N
        TabData.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TabDataMouseClicked(evt);
            }
        });

        FormPhoto.setBackground(new java.awt.Color(255, 255, 255));
        FormPhoto.setBorder(null);
        FormPhoto.setName("FormPhoto"); // NOI18N
        FormPhoto.setPreferredSize(new java.awt.Dimension(115, 73));
        FormPhoto.setLayout(new java.awt.BorderLayout());

        FormPass3.setBackground(new java.awt.Color(255, 255, 255));
        FormPass3.setBorder(null);
        FormPass3.setName("FormPass3"); // NOI18N
        FormPass3.setPreferredSize(new java.awt.Dimension(115, 40));

        btnAmbil.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/plus_16.png"))); // NOI18N
        btnAmbil.setMnemonic('U');
        btnAmbil.setText("Ambil");
        btnAmbil.setToolTipText("Alt+U");
        btnAmbil.setName("btnAmbil"); // NOI18N
        btnAmbil.setPreferredSize(new java.awt.Dimension(100, 30));
        btnAmbil.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAmbilActionPerformed(evt);
            }
        });
        FormPass3.add(btnAmbil);

        BtnRefreshPhoto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/refresh.png"))); // NOI18N
        BtnRefreshPhoto1.setMnemonic('U');
        BtnRefreshPhoto1.setText("Refresh");
        BtnRefreshPhoto1.setToolTipText("Alt+U");
        BtnRefreshPhoto1.setName("BtnRefreshPhoto1"); // NOI18N
        BtnRefreshPhoto1.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnRefreshPhoto1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnRefreshPhoto1ActionPerformed(evt);
            }
        });
        FormPass3.add(BtnRefreshPhoto1);

        BtnKirimOrthanc.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/usg_15753097.png"))); // NOI18N
        BtnKirimOrthanc.setText("Kirim PACS");
        BtnKirimOrthanc.setToolTipText("");
        BtnKirimOrthanc.setName("BtnKirimOrthanc"); // NOI18N
        BtnKirimOrthanc.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnKirimOrthanc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimOrthancActionPerformed(evt);
            }
        });
        FormPass3.add(BtnKirimOrthanc);

        btnAmbilKamera.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/usg_15753097.png"))); // NOI18N
        btnAmbilKamera.setText("Ambil Kamera");
        btnAmbilKamera.setToolTipText("Ambil gambar langsung dari kamera/capture card");
        btnAmbilKamera.setName("btnAmbilKamera"); // NOI18N
        btnAmbilKamera.setPreferredSize(new java.awt.Dimension(130, 30));
        btnAmbilKamera.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAmbilKameraActionPerformed(evt);
            }
        });
        FormPass3.add(btnAmbilKamera);

        FormPhoto.add(FormPass3, java.awt.BorderLayout.PAGE_END);

        Scroll5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        Scroll5.setName("Scroll5"); // NOI18N
        Scroll5.setOpaque(true);
        Scroll5.setPreferredSize(new java.awt.Dimension(200, 200));

        LoadHTML2.setBorder(null);
        LoadHTML2.setName("LoadHTML2"); // NOI18N
        Scroll5.setViewportView(LoadHTML2);

        FormPhoto.add(Scroll5, java.awt.BorderLayout.CENTER);

        TabData.addTab("Gambar Pemeriksaan USG", FormPhoto);

        FormOrthan.setBackground(new java.awt.Color(255, 255, 255));
        FormOrthan.setBorder(null);
        FormOrthan.setName("FormOrthan"); // NOI18N
        FormOrthan.setPreferredSize(new java.awt.Dimension(115, 73));
        FormOrthan.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        Scroll6.setName("Scroll6"); // NOI18N
        Scroll6.setOpaque(true);

        tbListDicom.setName("tbListDicom"); // NOI18N
        Scroll6.setViewportView(tbListDicom);

        FormOrthan.add(Scroll6, java.awt.BorderLayout.CENTER);

        panelGlass7.setBorder(null);
        panelGlass7.setName("panelGlass7"); // NOI18N
        panelGlass7.setPreferredSize(new java.awt.Dimension(115, 40));

        btnDicom.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/item.png"))); // NOI18N
        btnDicom.setMnemonic('T');
        btnDicom.setText("Tampilkan DICOM");
        btnDicom.setToolTipText("Alt+T");
        btnDicom.setName("btnDicom"); // NOI18N
        btnDicom.setPreferredSize(new java.awt.Dimension(150, 30));
        btnDicom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDicomActionPerformed(evt);
            }
        });
        panelGlass7.add(btnDicom);

        FormOrthan.add(panelGlass7, java.awt.BorderLayout.PAGE_END);

        TabData.addTab("Integrasi Orthanc", FormOrthan);

        PanelAccor.add(TabData, java.awt.BorderLayout.CENTER);

        internalFrame3.add(PanelAccor, java.awt.BorderLayout.EAST);

        TabRawat.addTab("Data Hasil Pemeriksaan USG", internalFrame3);

        internalFrame1.add(TabRawat, java.awt.BorderLayout.CENTER);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRwKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            isRawat();
        }else{            
            Valid.pindah(evt,TCari,BtnDokter);
        }
}//GEN-LAST:event_TNoRwKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(TNoRM.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"Nama Pasien");
        }else if(NmPeg.getText().trim().equals("")){
            Valid.textKosong(BtnPeg,"Dokter / Petugas");
        }else if(NmDokter.getText().trim().equals("")){
            Valid.textKosong(BtnDokter,"Dokter");
        }else if(DiagnosaKlinis.getText().trim().equals("")){
            Valid.textKosong(DiagnosaKlinis,"Diagnosa Klinis");
        }else if(HTA.getText().trim().equals("")){
            Valid.textKosong(HTA,"HTA");
        }else if(Kesimpulan.getText().trim().equals("")){
            Valid.textKosong(Kesimpulan,"Kesimpulan");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Tanggal.getSelectedItem().toString().substring(11,19))==true){
                    simpan();
                }
            }
        }
    
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            //Valid.pindah(evt,TerapiPreOp,BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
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
                if(KdPeg.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString())){
                    if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),Sequel.ambiltanggalsekarang())==true){
                        hapus();
                    }
                }else{
                    JOptionPane.showMessageDialog(null,"Hanya bisa dihapus oleh dokter yang bersangkutan..!!");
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
        if(TNoRM.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"Nama Pasien");
        }else if(NmDokter.getText().trim().equals("")){
            Valid.textKosong(BtnDokter,"Dokter");
        }else if(NmPeg.getText().trim().equals("")){
            Valid.textKosong(BtnPeg,"Dokter / Petugas");
        }else if(DiagnosaKlinis.getText().trim().equals("")){
            Valid.textKosong(DiagnosaKlinis,"Diagnosa Klinis");
        }else if(HTA.getText().trim().equals("")){
            Valid.textKosong(HTA,"HTA");
        }else if(Kesimpulan.getText().trim().equals("")){
            Valid.textKosong(Kesimpulan,"Kesimpulan");
        }else{
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    ganti();
                }else{
                    if(KdPeg.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString())){
                        if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Tanggal.getSelectedItem().toString().substring(11,19))==true){
                                ganti();
                            }
                        }
                    }else{
                        JOptionPane.showMessageDialog(null,"Hanya bisa diganti oleh dokter / petugas yang bersangkutan..!!");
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

                String pilihan =(String) JOptionPane.showInputDialog(null,"Silahkan pilih laporan..!","Pilihan Cetak",JOptionPane.QUESTION_MESSAGE,null,new Object[]{"Laporan 1 (HTML)","Laporan 2 (WPS)","Laporan 3 (Excel)","Laporan 4 (CSV)"},"Laporan 1 (HTML)");
                if(pilihan==null){
                    pilihan="";
                }
                switch (pilihan) {
                    case "Laporan 1 (HTML)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "<tr class='isi'>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Lahir</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kiriman Dari</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Klinis</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>HTA</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jenis Prestasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>GS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>CRL</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>DBP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>FL</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>AC</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>TBJ</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Usia Kehamilan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Plasenta Berimplatansi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Derajat Maturitas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Air Ketuban</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Janin</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Indeks Cairan Ketuban (ICK)</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kelainan Kongenital Mayor</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesimpulan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>NIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama</b></td>"+
                            "</tr>"
                        );
                        for (i = 0; i < tabMode.getRowCount(); i++) {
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
                                   "<td valign='top'>"+tbObat.getValueAt(i,29).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='2100px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataHasilPemeriksaanUSG.html");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='2100px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA HASIL PEMERIKSAAN USG<br><br></font>"+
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Lahir</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kiriman Dari</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Klinis</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>HTA</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jenis Prestasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>GS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>CRL</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>DBP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>FL</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>AC</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>TBJ</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Usia Kehamilan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Plasenta Berimplatansi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Derajat Maturitas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Air Ketuban</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Janin</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Indeks Cairan Ketuban (ICK)</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kelainan Kongenital Mayor</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesimpulan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>NIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama</b></td>"+
                            "</tr>"
                        );
                        for (i = 0; i < tabMode.getRowCount(); i++) {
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
                                   "<td valign='top'>"+tbObat.getValueAt(i,29).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='2100px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataHasilPemeriksaanUSG.wps");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='2100px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA HASIL PEMERIKSAAN USG<br><br></font>"+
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Lahir</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kiriman Dari</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Klinis</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>HTA</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jenis Prestasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>GS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>CRL</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>DBP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>FL</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>AC</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>TBJ</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Usia Kehamilan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Plasenta Berimplatansi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Derajat Maturitas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Air Ketuban</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Janin</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peluang Kelamin Janin 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Indeks Cairan Ketuban (ICK)</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kelainan Kongenital Mayor</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesimpulan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>NIP</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama</b></td>"+
                            "</tr>"
                        );
                        for (i = 0; i < tabMode.getRowCount(); i++) {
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
                                   "<td valign='top'>"+tbObat.getValueAt(i,29).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='2100px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataHasilPemeriksaanUSG.xls");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='2100px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA HASIL PEMERIKSAAN USG<br><br></font>"+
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
                            "\"No.Rawat\";\"No.RM\";\"Nama Pasien\";\"Tgl.Lahir\";\"Kode Dokter\";\"Nama Dokter\";\"Tanggal\";\"Kiriman Dari\";\"Diagnosa Klinis\";\"HTA\";\"Jenis Prestasi\";\"GS\";\"CRL\";\"DBP\";\"FL\";\"AC\";\"TBJ\";\"Usia Kehamilan\";\"Plasenta Berimplatansi\";\"Derajat Maturitas\";\"Air Ketuban\";\"Janin\";\"Peluang Kelamin Janin 1\";\"Peluang Kelamin Janin 2\";\"Peluang Kelamin Janin 3\";\"Indeks Cairan Ketuban (ICK)\";\"Kelainan Kongenital Mayor\";\"Kesimpulan\";\"NIP\";\"Nama\"\n"
                        );
                        for (i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "\""+tbObat.getValueAt(i,0).toString()+"\";\""+tbObat.getValueAt(i,1).toString()+"\";\""+tbObat.getValueAt(i,2).toString()+"\";\""+tbObat.getValueAt(i,3).toString()+"\";\""+tbObat.getValueAt(i,4).toString()+"\";\""+tbObat.getValueAt(i,5).toString()+"\";\""+tbObat.getValueAt(i,6).toString()+"\";\""+tbObat.getValueAt(i,7).toString()+"\";\""+tbObat.getValueAt(i,8).toString()+"\";\""+tbObat.getValueAt(i,9).toString()+"\";\""+tbObat.getValueAt(i,10).toString()+"\";\""+tbObat.getValueAt(i,11).toString()+"\";\""+tbObat.getValueAt(i,12).toString()+"\";\""+tbObat.getValueAt(i,13).toString()+"\";\""+tbObat.getValueAt(i,14).toString()+"\";\""+tbObat.getValueAt(i,15).toString()+"\";\""+tbObat.getValueAt(i,16).toString()+"\";\""+tbObat.getValueAt(i,17).toString()+"\";\""+tbObat.getValueAt(i,18).toString()+"\";\""+tbObat.getValueAt(i,19).toString()+"\";\""+tbObat.getValueAt(i,20).toString()+"\";\""+tbObat.getValueAt(i,21).toString()+"\";\""+tbObat.getValueAt(i,22).toString()+"\";\""+tbObat.getValueAt(i,23).toString()+"\";\""+tbObat.getValueAt(i,24).toString()+"\";\""+tbObat.getValueAt(i,25).toString()+"\";\""+tbObat.getValueAt(i,26).toString()+"\";\""+tbObat.getValueAt(i,27).toString()+"\";\""+tbObat.getValueAt(i,28).toString()+"\";\""+tbObat.getValueAt(i,29).toString()+"\"\n");
                        }

                        f = new File("DataHasilPemeriksaanUSG.csv");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(htmlContent.toString());
                        bw.close();
                        htmlContent=null;
                        Valid.panggilUrl2(f.toString());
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

    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbObatMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                isPhoto();
                panggilPhoto();
                getData();
                tampilOrthanc();
            } catch (java.lang.NullPointerException e) {
            }
            if((evt.getClickCount()==2)&&(tbObat.getSelectedColumn()==0)){
                TabRawat.setSelectedIndex(0);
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
            }else if(evt.getKeyCode()==KeyEvent.VK_SPACE){
                try {
                    getData();
                    TabRawat.setSelectedIndex(0);
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
}//GEN-LAST:event_tbObatKeyPressed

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
        //Valid.pindah(evt,Edukasi,Hubungan);
    }//GEN-LAST:event_BtnDokterKeyPressed

    private void TanggalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalKeyPressed
        //Valid.pindah(evt,Edukasi,Anamnesis);
    }//GEN-LAST:event_TanggalKeyPressed

    private void MnPenilaianMedisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnPenilaianMedisActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());          
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),5).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),4).toString():finger)+"\n"+Valid.SetTgl3(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString())); 
            
            // 🔥 Tambahan: ambil foto USG
            String filePhoto = Sequel.cariIsi(
                "SELECT photo FROM hasil_pemeriksaan_usg_gambar WHERE no_rawat=?",
                tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
            );
            if(filePhoto!=null && !filePhoto.equals("") && !filePhoto.equals("-")) {
                param.put("photo", "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" 
                                   + koneksiDB.PORTWEB() + "/" 
                                   + koneksiDB.HYBRIDWEB() 
                                   + "/hasilpemeriksaanusg/" + filePhoto);
            } else {
                param.put("photo", null); // biar kosong kalau tidak ada
            }
            
            Valid.MyReportqry("rptCetakHasilPemeriksaanUSG.jasper","report","::[ Formulir Hasil Pemeriksaan USG ]::",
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
                "inner join pegawai on hasil_pemeriksaan_usg.nip = pegawai.nik " + // join pegawai on nip
                "where hasil_pemeriksaan_usg.no_rawat = '"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'", param);
            }
    }//GEN-LAST:event_MnPenilaianMedisActionPerformed

    private void KirimanDariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KirimanDariKeyPressed
       Valid.pindah(evt,BtnDokter,DiagnosaKlinis);
    }//GEN-LAST:event_KirimanDariKeyPressed

    private void HTAKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HTAKeyPressed
        Valid.pindah(evt,DiagnosaKlinis,JenisPrestasi);
    }//GEN-LAST:event_HTAKeyPressed

    private void DiagnosaKlinisKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaKlinisKeyPressed
        Valid.pindah(evt,KirimanDari,HTA);
    }//GEN-LAST:event_DiagnosaKlinisKeyPressed

    
    private void JenisPrestasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JenisPrestasiKeyPressed
        Valid.pindah(evt,HTA,UkuranKantong);
    }//GEN-LAST:event_JenisPrestasiKeyPressed

    
    

    private void UsiaKehamilanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_UsiaKehamilanKeyPressed
        Valid.pindah(evt,TafsiranBerat,Plasenta);
    }//GEN-LAST:event_UsiaKehamilanKeyPressed

    private void PlasentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PlasentaKeyPressed
        Valid.pindah(evt,UsiaKehamilan,DerajatMaturitas);
    }//GEN-LAST:event_PlasentaKeyPressed

    private void DerajatMaturitasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DerajatMaturitasKeyPressed
        Valid.pindah(evt,Plasenta,JumlahAir);
    }//GEN-LAST:event_DerajatMaturitasKeyPressed

    private void JumlahAirKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JumlahAirKeyPressed
        Valid.pindah(evt,DerajatMaturitas,Janin);
    }//GEN-LAST:event_JumlahAirKeyPressed

    private void IndexCairanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_IndexCairanKeyPressed
        Valid.pindah(evt,PeluangSex,Kelainan);
    }//GEN-LAST:event_IndexCairanKeyPressed

    private void KelainanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KelainanKeyPressed
        Valid.pindah(evt,IndexCairan,Kesimpulan);
    }//GEN-LAST:event_KelainanKeyPressed

    private void PeluangSexKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PeluangSexKeyPressed
        Valid.pindah(evt,Janin,PeluangSex2);
    }//GEN-LAST:event_PeluangSexKeyPressed

    private void KesimpulanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KesimpulanKeyPressed
        Valid.pindah2(evt,Kelainan,BtnSimpan);
    }//GEN-LAST:event_KesimpulanKeyPressed

    private void ChkAccorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkAccorActionPerformed
        if(tbObat.getSelectedRow()!= -1){
            isPhoto();
            panggilPhoto();
        }else{
            ChkAccor.setSelected(false);
            JOptionPane.showMessageDialog(null,"Silahkan pilih No.Rawat..!!!");
        }
    }//GEN-LAST:event_ChkAccorActionPerformed

    private void btnAmbilKameraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAmbilKameraActionPerformed
        if(TNoRw.getText().trim().equals("")){
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih No.Rawat terlebih dahulu..!!");
        }else{
            bukaDialogAmbilGambar(TNoRw.getText(),TNoRM.getText(),TPasien.getText());
        }
    }//GEN-LAST:event_btnAmbilKameraActionPerformed

    private void btnAmbilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAmbilActionPerformed
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis...!!!!");
            TCari.requestFocus();
        }else{
            if(tbObat.getSelectedRow()>-1){
                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                Valid.panggilUrl("hasilpemeriksaanusg/login.php?act=login&usere="+koneksiDB.USERHYBRIDWEB()+"&passwordte="+koneksiDB.PASHYBRIDWEB()+"&no_rawat="+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
                this.setCursor(Cursor.getDefaultCursor()); 
            }else{
                JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih No.Rawat terlebih dahulu..!!");
            }
        }
    }//GEN-LAST:event_btnAmbilActionPerformed

    private void BtnRefreshPhoto1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnRefreshPhoto1ActionPerformed
        if(tbObat.getSelectedRow()>-1){
            panggilPhoto();
        }else{
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih No.Rawat terlebih dahulu..!!");
        }
    }//GEN-LAST:event_BtnRefreshPhoto1ActionPerformed

    private void btnDicomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDicomActionPerformed
        if(tabModeDicom.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis...!!!!");
            TCari.requestFocus();
        }else {
            if(tbListDicom.getSelectedRow()!= -1){
                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                OrthancDICOM orthan=new OrthancDICOM(null,false);
                orthan.setJudul("::[ DICOM Orthanc Pasien "+tbObat.getValueAt(tbObat.getSelectedRow(),1).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),2).toString()+", Series "+tbListDicom.getValueAt(tbListDicom.getSelectedRow(),2).toString()+" ]::",tbObat.getValueAt(tbObat.getSelectedRow(),0).toString().replaceAll("/",""),tbListDicom.getValueAt(tbListDicom.getSelectedRow(),2).toString());
                try {
                    orthan.loadURL(koneksiDB.URLORTHANC()+":"+koneksiDB.PORTORTHANC()+"/web-viewer/app/viewer.html?series="+tbListDicom.getValueAt(tbListDicom.getSelectedRow(),2).toString());
                } catch (Exception ex) {
                    System.out.println("Notifikasi : "+ex);
                }
                orthan.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
                orthan.setLocationRelativeTo(internalFrame1);
                orthan.setVisible(true);
                this.setCursor(Cursor.getDefaultCursor());
            }else{
                JOptionPane.showMessageDialog(null,"Maaf, Silahkan pilih data..!!");
            }
        }
    }//GEN-LAST:event_btnDicomActionPerformed

    private void TabDataMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TabDataMouseClicked
        tampilOrthanc();
    }//GEN-LAST:event_TabDataMouseClicked

    private void PeluangSex2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PeluangSex2KeyPressed
         Valid.pindah(evt,PeluangSex,PeluangSex3);// TODO add your handling code here:
    }//GEN-LAST:event_PeluangSex2KeyPressed

    private void PeluangSex3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PeluangSex3KeyPressed
         Valid.pindah(evt,PeluangSex2,IndexCairan);// TODO add your handling code here:
    }//GEN-LAST:event_PeluangSex3KeyPressed

    private void JaninKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JaninKeyPressed
         Valid.pindah(evt,JumlahAir,PeluangSex);// TODO add your handling code here:
    }//GEN-LAST:event_JaninKeyPressed

    private void BtnPegActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPegActionPerformed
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
    }//GEN-LAST:event_BtnPegActionPerformed

    private void BtnPegKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPegKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_BtnPegKeyPressed

    private void UkuranKantongKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_UkuranKantongKeyPressed
         Valid.pindah2(evt,JenisPrestasi,UkuranBokong);// TODO add your handling code here:
    }//GEN-LAST:event_UkuranKantongKeyPressed

    private void UkuranBokongKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_UkuranBokongKeyPressed
         Valid.pindah2(evt,UkuranKantong,DiameterBiparietal);// TODO add your handling code here:
    }//GEN-LAST:event_UkuranBokongKeyPressed

    private void DiameterBiparietalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiameterBiparietalKeyPressed
        Valid.pindah2(evt,UkuranBokong,PanjangFemur);// TODO add your handling code here:
    }//GEN-LAST:event_DiameterBiparietalKeyPressed

    private void PanjangFemurKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PanjangFemurKeyPressed
        Valid.pindah2(evt,DiameterBiparietal,LingkarAbdomen);// TODO add your handling code here:
    }//GEN-LAST:event_PanjangFemurKeyPressed

    private void LingkarAbdomenKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_LingkarAbdomenKeyPressed
        Valid.pindah2(evt,PanjangFemur,TafsiranBerat);// TODO add your handling code here:
    }//GEN-LAST:event_LingkarAbdomenKeyPressed

    private void TafsiranBeratKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TafsiranBeratKeyPressed
        Valid.pindah2(evt,LingkarAbdomen,UsiaKehamilan);// TODO add your handling code here:
    }//GEN-LAST:event_TafsiranBeratKeyPressed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        terapkanSettingKameraUsg();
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

    private void BtnKirimOrthancActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKirimOrthancActionPerformed
        int row = tbObat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null,
                    "Silahkan pilih data pemeriksaan terlebih dahulu");
            return;
        }
        String noRawat = tabMode.getValueAt(row, 0) != null
                ? tabMode.getValueAt(row, 0).toString() : "";
        if (noRawat.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Data pasien tidak lengkap, silahkan pilih ulang.");
            return;
        }
        kirimKePacs(noRawat);
    }//GEN-LAST:event_BtnKirimOrthancActionPerformed

    /**
    * Kirim gambar USG (dari hasil_pemeriksaan_usg_gambar) sbg DICOM ke Orthanc PACS.
    * Diekstrak dari BtnKirimOrthancActionPerformed supaya bisa dipanggil juga
    * otomatis setelah upload dari DlgAmbilGambarUSG (tidak tergantung baris tabel terpilih).
    */
    private void kirimKePacs(String noRawat) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        try {
            ApiOrthanc orthanc = new ApiOrthanc();

            // 1. Ambil data pasien & dokter langsung dari DB (bukan dari tabMode)
            String noRkm    = "";
            String nmpasien = "";
            String tglLahir = "";
            String nmDokter = "";
            String jk       = "";
            String tanggalPemeriksaan = "";

            PreparedStatement psData = koneksi.prepareStatement(
                    "SELECT hasil_pemeriksaan_usg.tanggal,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,pasien.jk,dokter.nm_dokter "
                    + "FROM hasil_pemeriksaan_usg "
                    + "INNER JOIN reg_periksa ON reg_periksa.no_rawat=hasil_pemeriksaan_usg.no_rawat "
                    + "INNER JOIN pasien ON pasien.no_rkm_medis=reg_periksa.no_rkm_medis "
                    + "INNER JOIN dokter ON dokter.kd_dokter=hasil_pemeriksaan_usg.kd_dokter "
                    + "WHERE hasil_pemeriksaan_usg.no_rawat=?");
            try {
                psData.setString(1, noRawat);
                ResultSet rsData = psData.executeQuery();
                if (rsData.next()) {
                    tanggalPemeriksaan = rsData.getString("tanggal");
                    noRkm    = rsData.getString("no_rkm_medis");
                    nmpasien = rsData.getString("nm_pasien");
                    tglLahir = rsData.getString("tgl_lahir");
                    jk       = rsData.getString("jk");
                    nmDokter = rsData.getString("nm_dokter");
                }
            } finally {
                psData.close();
            }

            if (noRkm.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Data pemeriksaan USG untuk No.Rawat " + noRawat + " tidak ditemukan.");
                return;
            }

            // 2. Tag DICOM
            String studyDesc  = "Ultrasound scan - obstetric";
            String seriesDesc = "Ultrasound scan - obstetric";
            String modality   = "US";

            // 3. Hitung tgl_permintaan & jam_permintaan (tanggal periksa - 5 menit)
            String tglPeriksa           = "";
            String tglPermintaan        = "";
            String jamPermintaan        = "";
            String tglPeriksaForNoOrder = "";

            if (!tanggalPemeriksaan.isEmpty()) {
                java.text.SimpleDateFormat sdfInput =
                        new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                java.util.Date tglAsli = sdfInput.parse(tanggalPemeriksaan);

                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTime(tglAsli);
                cal.add(java.util.Calendar.MINUTE, -5);
                java.util.Date tglMinus5 = cal.getTime();

                tglPeriksa           = new java.text.SimpleDateFormat("yyyy-MM-dd").format(tglAsli);
                tglPermintaan        = new java.text.SimpleDateFormat("yyyy-MM-dd").format(tglMinus5);
                jamPermintaan        = new java.text.SimpleDateFormat("HH:mm:ss").format(tglMinus5);
                tglPeriksaForNoOrder = new java.text.SimpleDateFormat("ddMMyyyy").format(tglAsli);
            }

            // 5. Ambil kd_jenis_prw
            String kdJenisPrw = "";
            PreparedStatement psJenis = koneksi.prepareStatement(
                    "SELECT kd_jenis_prw FROM jns_perawatan_radiologi " +
                    "WHERE nm_perawatan = ? LIMIT 1");
            try {
                psJenis.setString(1, studyDesc);
                ResultSet rsJenis = psJenis.executeQuery();
                if (rsJenis.next()) kdJenisPrw = rsJenis.getString("kd_jenis_prw");
            } finally {
                psJenis.close();
            }

            // 6. Cek apakah sudah pernah dikirim berdasarkan
            //    no_rawat + tgl_permintaan + jam_permintaan
            String noOrder       = "";
            boolean sudahDikirim = false;

            PreparedStatement psCek = koneksi.prepareStatement(
                    "SELECT noorder FROM pengiriman_orthanc_usg " +
                    "WHERE no_rawat=? AND tgl_permintaan=? AND jam_permintaan=? LIMIT 1");
            try {
                psCek.setString(1, noRawat);
                psCek.setString(2, tglPermintaan);
                psCek.setString(3, jamPermintaan);
                ResultSet rsCek = psCek.executeQuery();
                if (rsCek.next()) {
                    noOrder      = rsCek.getString("noorder");
                    sudahDikirim = true;
                }
            } finally {
                psCek.close();
            }

            // 7. Jika sudah pernah dikirim → tanya user
            if (sudahDikirim) {
                this.setCursor(Cursor.getDefaultCursor());
                int konfirmasi = JOptionPane.showConfirmDialog(null,
                        "Data USG ini sudah pernah dikirim ke Orthanc.\n" +
                        "No. Order  : " + noOrder + "\n" +
                        "Tgl Kirim  : " + tglPermintaan + " " + jamPermintaan + "\n\n" +
                        "Apakah Anda ingin mengirim ulang dengan No. Order yang sama?",
                        "Data Sudah Pernah Dikirim",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (konfirmasi != JOptionPane.YES_OPTION) {
                    return; // User memilih tidak kirim ulang
                }
                // User pilih kirim ulang → lanjut dengan noorder yang sama
                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            } else {
                // Belum pernah dikirim → generate noorder baru
                noOrder = generateNoOrderUSG(tglPeriksaForNoOrder);
                System.out.println("NoOrder baru: " + noOrder);
            }

            // 8. Ambil gambar & kirim ke Orthanc
            int sukses = 0, urut = 0;
            PreparedStatement psGambar = koneksi.prepareStatement(
                    "SELECT photo FROM hasil_pemeriksaan_usg_gambar WHERE no_rawat=?");
            try {
                psGambar.setString(1, noRawat);
                ResultSet rsGambar = psGambar.executeQuery();
                while (rsGambar.next()) {
                    urut++;
                    String urlGambar = "http://"
                            + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB()
                            + "/" + koneksiDB.HYBRIDWEB()
                            + "/hasilpemeriksaanusg/" + rsGambar.getString("photo");

                    String instanceId = orthanc.KirimKeOrthanc(
                            noRawat, nmpasien, noRkm, tglLahir, jk,
                            noOrder, urlGambar, tglPeriksa,
                            studyDesc, seriesDesc, modality,
                            String.valueOf(urut), nmDokter
                    );
                    if (!instanceId.isEmpty()) sukses++;
                }
            } finally {
                psGambar.close();
            }

            // 9. Simpan / update log pengiriman_orthanc_usg
            if (sukses > 0) {
                String tanggalKirim = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .format(new java.util.Date());

                if (!sudahDikirim) {
                    // INSERT baru
                    PreparedStatement psLog = koneksi.prepareStatement(
                            "INSERT INTO pengiriman_orthanc_usg " +
                            "(no_rawat, noorder, tanggal, tgl_permintaan, jam_permintaan, kd_jenis_prw) " +
                            "VALUES (?,?,?,?,?,?)");
                    try {
                        psLog.setString(1, noRawat);
                        psLog.setString(2, noOrder);
                        psLog.setString(3, tanggalKirim);
                        psLog.setString(4, tglPermintaan);
                        psLog.setString(5, jamPermintaan);
                        psLog.setString(6, kdJenisPrw);
                        psLog.executeUpdate();
                    } finally {
                        psLog.close();
                    }
                } else {
                    // UPDATE tanggal kirim saja, noorder tetap sama
                    PreparedStatement psUpd = koneksi.prepareStatement(
                            "UPDATE pengiriman_orthanc_usg " +
                            "SET tanggal=? " +
                            "WHERE noorder=?");
                    try {
                        psUpd.setString(1, tanggalKirim);
                        psUpd.setString(2, noOrder);
                        psUpd.executeUpdate();
                    } finally {
                        psUpd.close();
                    }
                }
            }

            // 10. Tampilkan hasil
            if (urut == 0) {
                JOptionPane.showMessageDialog(null,
                        "Tidak ada gambar USG ditemukan untuk pasien ini.");
            } else if (sukses == urut) {
                JOptionPane.showMessageDialog(null,
                        "Berhasil mengirim " + sukses + " gambar USG ke Orthanc.\n"
                        + "No. Order      : " + noOrder + "\n"
                        + "Pemeriksaan    : " + studyDesc + "\n"
                        + "Tgl Permintaan : " + tglPermintaan + " " + jamPermintaan + "\n"
                        + "Operator       : " + nmDokter);
            } else {
                JOptionPane.showMessageDialog(null,
                        "Terkirim " + sukses + " dari " + urut + " gambar USG.\n"
                        + "No. Order : " + noOrder + "\n"
                        + "Cek log untuk detail error.");
            }

        } catch (Exception e) {
            System.out.println("Notifikasi Kirim Orthanc USG: " + e);
            JOptionPane.showMessageDialog(null, "Gagal mengirim ke Orthanc: " + e.getMessage());
        } finally {
            this.setCursor(Cursor.getDefaultCursor());
        }
    }

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            RMHasilPemeriksaanUSG dialog = new RMHasilPemeriksaanUSG(new javax.swing.JFrame(), true);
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
    private widget.Button BtnDokter;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirimOrthanc;
    private widget.Button BtnPeg;
    private widget.Button BtnPrint;
    private widget.Button BtnRefreshPhoto1;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkAccor;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox DerajatMaturitas;
    private widget.TextBox DiagnosaKlinis;
    private widget.TextArea DiameterBiparietal;
    private widget.PanelBiasa FormInput;
    private widget.PanelBiasa FormOrthan;
    private widget.PanelBiasa FormPass3;
    private widget.PanelBiasa FormPhoto;
    private widget.TextBox HTA;
    private widget.TextBox IndexCairan;
    private widget.ComboBox Janin;
    private widget.TextBox JenisPrestasi;
    private widget.ComboBox JumlahAir;
    private widget.TextBox KdDokter;
    private widget.TextBox KdPeg;
    private widget.TextBox Kelainan;
    private widget.TextArea Kesimpulan;
    private widget.TextBox KirimanDari;
    private widget.Label LCount;
    private widget.TextArea LingkarAbdomen;
    private widget.editorpane LoadHTML;
    private widget.editorpane LoadHTML2;
    private javax.swing.JMenuItem MnPenilaianMedis;
    private widget.TextBox NmDokter;
    private widget.TextBox NmPeg;
    private widget.PanelBiasa PanelAccor;
    private widget.TextArea PanjangFemur;
    private widget.ComboBox PeluangSex;
    private widget.ComboBox PeluangSex2;
    private widget.ComboBox PeluangSex3;
    private widget.TextBox Plasenta;
    private widget.ScrollPane Scroll;
    private widget.ScrollPane Scroll5;
    private widget.ScrollPane Scroll6;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private javax.swing.JTabbedPane TabData;
    private javax.swing.JTabbedPane TabRawat;
    private widget.TextArea TafsiranBerat;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextArea UkuranBokong;
    private widget.TextArea UkuranKantong;
    private widget.TextBox UsiaKehamilan;
    private widget.Button btnAmbil;
    private widget.Button btnAmbilKamera;
    private widget.Button btnDicom;
    private widget.InternalFrame internalFrame1;
    private widget.InternalFrame internalFrame2;
    private widget.InternalFrame internalFrame3;
    private widget.Label jLabel10;
    private widget.Label jLabel125;
    private widget.Label jLabel126;
    private widget.Label jLabel127;
    private widget.Label jLabel128;
    private widget.Label jLabel129;
    private widget.Label jLabel132;
    private widget.Label jLabel133;
    private widget.Label jLabel137;
    private widget.Label jLabel138;
    private widget.Label jLabel139;
    private widget.Label jLabel140;
    private widget.Label jLabel141;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel30;
    private widget.Label jLabel31;
    private widget.Label jLabel32;
    private widget.Label jLabel34;
    private widget.Label jLabel35;
    private widget.Label jLabel36;
    private widget.Label jLabel37;
    private widget.Label jLabel38;
    private widget.Label jLabel39;
    private widget.Label jLabel40;
    private widget.Label jLabel41;
    private widget.Label jLabel42;
    private widget.Label jLabel43;
    private widget.Label jLabel44;
    private widget.Label jLabel45;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JSeparator jSeparator1;
    private widget.Label label11;
    private widget.Label label14;
    private widget.Label label15;
    private widget.panelisi panelGlass7;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.ScrollPane scrollPane17;
    private widget.ScrollPane scrollPane18;
    private widget.ScrollPane scrollPane19;
    private widget.ScrollPane scrollPane20;
    private widget.ScrollPane scrollPane21;
    private widget.ScrollPane scrollPane22;
    private widget.ScrollPane scrollPane23;
    private widget.Table tbListDicom;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            if(TCari.getText().trim().equals("")){
                ps=koneksi.prepareStatement(
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,hasil_pemeriksaan_usg.tanggal,"+
                        "hasil_pemeriksaan_usg.kd_dokter,dokter.nm_dokter,hasil_pemeriksaan_usg.diagnosa_klinis,hasil_pemeriksaan_usg.kiriman_dari,"+
                        "hasil_pemeriksaan_usg.hta,hasil_pemeriksaan_usg.kantong_gestasi,hasil_pemeriksaan_usg.ukuran_bokongkepala,"+
                        "hasil_pemeriksaan_usg.jenis_prestasi,hasil_pemeriksaan_usg.diameter_biparietal,hasil_pemeriksaan_usg.panjang_femur,"+
                        "hasil_pemeriksaan_usg.lingkar_abdomen,hasil_pemeriksaan_usg.tafsiran_berat_janin,hasil_pemeriksaan_usg.usia_kehamilan,"+
                        "hasil_pemeriksaan_usg.plasenta_berimplatansi,hasil_pemeriksaan_usg.derajat_maturitas,hasil_pemeriksaan_usg.jumlah_air_ketuban,"+
                        "hasil_pemeriksaan_usg.indek_cairan_ketuban,hasil_pemeriksaan_usg.kelainan_kongenital,hasil_pemeriksaan_usg.janin,hasil_pemeriksaan_usg.peluang_sex,hasil_pemeriksaan_usg.peluang_sex2,hasil_pemeriksaan_usg.peluang_sex3,"+
                        "hasil_pemeriksaan_usg.kesimpulan,hasil_pemeriksaan_usg.nip,pegawai.nama from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                        "inner join hasil_pemeriksaan_usg on reg_periksa.no_rawat=hasil_pemeriksaan_usg.no_rawat "+
                        "inner join dokter on hasil_pemeriksaan_usg.kd_dokter=dokter.kd_dokter "+
                        "inner join pegawai on hasil_pemeriksaan_usg.nip = pegawai.nik where " +
                        "hasil_pemeriksaan_usg.tanggal between ? and ? order by hasil_pemeriksaan_usg.tanggal");
            }else{
                ps=koneksi.prepareStatement(
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,hasil_pemeriksaan_usg.tanggal,"+
                        "hasil_pemeriksaan_usg.kd_dokter,dokter.nm_dokter,hasil_pemeriksaan_usg.diagnosa_klinis,hasil_pemeriksaan_usg.kiriman_dari,"+
                        "hasil_pemeriksaan_usg.hta,hasil_pemeriksaan_usg.kantong_gestasi,hasil_pemeriksaan_usg.ukuran_bokongkepala,"+
                        "hasil_pemeriksaan_usg.jenis_prestasi,hasil_pemeriksaan_usg.diameter_biparietal,hasil_pemeriksaan_usg.panjang_femur,"+
                        "hasil_pemeriksaan_usg.lingkar_abdomen,hasil_pemeriksaan_usg.tafsiran_berat_janin,hasil_pemeriksaan_usg.usia_kehamilan,"+
                        "hasil_pemeriksaan_usg.plasenta_berimplatansi,hasil_pemeriksaan_usg.derajat_maturitas,hasil_pemeriksaan_usg.jumlah_air_ketuban,"+
                        "hasil_pemeriksaan_usg.indek_cairan_ketuban,hasil_pemeriksaan_usg.kelainan_kongenital,hasil_pemeriksaan_usg.janin,hasil_pemeriksaan_usg.peluang_sex,hasil_pemeriksaan_usg.peluang_sex2,hasil_pemeriksaan_usg.peluang_sex3,"+
                        "hasil_pemeriksaan_usg.kesimpulan,hasil_pemeriksaan_usg.nip,pegawai.nama from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                        "inner join hasil_pemeriksaan_usg on reg_periksa.no_rawat=hasil_pemeriksaan_usg.no_rawat "+
                        "inner join dokter on hasil_pemeriksaan_usg.kd_dokter=dokter.kd_dokter "+
                        "inner join pegawai on hasil_pemeriksaan_usg.nip = pegawai.nik where " +
                        "hasil_pemeriksaan_usg.tanggal between ? and ? and (reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? or pasien.nm_pasien like ? or "+
                        "hasil_pemeriksaan_usg.kd_dokter like ? or dokter.nm_dokter like ?) order by hasil_pemeriksaan_usg.tanggal");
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
                }   
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new String[]{
                        rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),rs.getString("tgl_lahir"),rs.getString("kd_dokter"),rs.getString("nm_dokter"),rs.getString("tanggal"),
                        rs.getString("kiriman_dari"),rs.getString("diagnosa_klinis"),rs.getString("hta"),rs.getString("jenis_prestasi"),rs.getString("kantong_gestasi"),rs.getString("ukuran_bokongkepala"),
                        rs.getString("diameter_biparietal"),rs.getString("panjang_femur"),rs.getString("lingkar_abdomen"),rs.getString("tafsiran_berat_janin"),rs.getString("usia_kehamilan"),
                        rs.getString("plasenta_berimplatansi"),rs.getString("derajat_maturitas"),rs.getString("jumlah_air_ketuban"),rs.getString("janin"),rs.getString("peluang_sex"),rs.getString("peluang_sex2"),rs.getString("peluang_sex3"),rs.getString("indek_cairan_ketuban"),
                        rs.getString("kelainan_kongenital"),rs.getString("kesimpulan"),rs.getString("nip"),rs.getString("nama")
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
        KirimanDari.setText("");
        DiagnosaKlinis.setText("");
        HTA.setText("");
        JenisPrestasi.setText("");
        UkuranKantong.setText("");
        UkuranBokong.setText("");
        DiameterBiparietal.setText("");
        PanjangFemur.setText("");
        LingkarAbdomen.setText("");
        TafsiranBerat.setText("");
        UsiaKehamilan.setText("");
        Plasenta.setText("");
        IndexCairan.setText("");
        Kelainan.setText("");
        Kesimpulan.setText("");
        DerajatMaturitas.setSelectedIndex(0);
        JumlahAir.setSelectedIndex(0);
        Janin.setSelectedIndex(0);
        PeluangSex.setSelectedIndex(0);
        PeluangSex2.setSelectedIndex(2);
        PeluangSex3.setSelectedIndex(2);
        Tanggal.setDate(new Date());
        TabRawat.setSelectedIndex(0);
        KirimanDari.requestFocus();
    } 

    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()); 
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            KirimanDari.setText(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString());
            DiagnosaKlinis.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            HTA.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            JenisPrestasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            UkuranKantong.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            UkuranBokong.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            DiameterBiparietal.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            PanjangFemur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            LingkarAbdomen.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            TafsiranBerat.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            UsiaKehamilan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
            Plasenta.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            DerajatMaturitas.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            JumlahAir.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());
            Janin.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());
            PeluangSex.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            PeluangSex2.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());
            PeluangSex3.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            IndexCairan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            Kelainan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
            Kesimpulan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            KdPeg.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            NmPeg.setText(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
            Valid.SetTgl2(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());
        }
    }

    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien, pasien.tgl_lahir,reg_periksa.tgl_registrasi,"+
                    "reg_periksa.jam_reg from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,TNoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                    TPasien.setText(rs.getString("nm_pasien"));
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
            // Second query to get the 'perujuk' from 'rujuk_masuk' table
            ps = koneksi.prepareStatement(
                "select perujuk from rujuk_masuk where no_rawat = ?"
            );
            try {
                ps.setString(1, TNoRw.getText());
                rs = ps.executeQuery();
                if (rs.next()) {
                    KirimanDari.setText(rs.getString("perujuk"));
                } else {
                    KirimanDari.setText(""); // Clear if no data found
                }
            } catch (Exception e) {
                System.out.println("Notif (Rujuk): " + e);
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

        // Ambil nilai kd_dokter berdasarkan TNoRw
        String kdDokter = "";
        String nmDokter = "";
        try {
            String sql = "SELECT kd_dokter FROM reg_periksa WHERE no_rawat = ?";
            PreparedStatement ps = koneksi.prepareStatement(sql);
            ps.setString(1, norwt);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                kdDokter = rs.getString("kd_dokter");
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }

        // Jika kd_dokter ditemukan, ambil nm_dokter
        if (!kdDokter.isEmpty()) {
            try {
                String sql = "SELECT nm_dokter FROM dokter WHERE kd_dokter = ?";
                PreparedStatement ps = koneksi.prepareStatement(sql);
                ps.setString(1, kdDokter);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    nmDokter = rs.getString("nm_dokter");
                }
                rs.close();
                ps.close();
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            }
        }

        // Set nilai ke textbox
        KdDokter.setText(kdDokter);
        NmDokter.setText(nmDokter);

        // Panggil fungsi tambahan jika perlu
        isRawat();
        runBackground(() ->tampil());
    }
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.gethasil_pemeriksaan_usg());
        BtnHapus.setEnabled(akses.gethasil_pemeriksaan_usg());
        BtnEdit.setEnabled(akses.gethasil_pemeriksaan_usg());
        BtnEdit.setEnabled(akses.gethasil_pemeriksaan_usg());
        if(akses.getjml2()>=1){
            KdPeg.setEditable(false);
            BtnPeg.setEnabled(false);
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
            }
        }
    }
    
    public void setTampil(){
       TabRawat.setSelectedIndex(1);
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from hasil_pemeriksaan_usg where no_rawat=?",1,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            TabRawat.setSelectedIndex(1);
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void ganti() {
        if(Sequel.mengedittf("hasil_pemeriksaan_usg","no_rawat=?","no_rawat=?,tanggal=?,kd_dokter=?,diagnosa_klinis=?,kiriman_dari=?,hta=?,kantong_gestasi=?,ukuran_bokongkepala=?,"+
                "jenis_prestasi=?,diameter_biparietal=?,panjang_femur=?,lingkar_abdomen=?,tafsiran_berat_janin=?,usia_kehamilan=?,plasenta_berimplatansi=?,derajat_maturitas=?,"+
                "jumlah_air_ketuban=?,indek_cairan_ketuban=?,kelainan_kongenital=?,janin=?,peluang_sex=?,peluang_sex2=?,peluang_sex3=?,kesimpulan=?,nip=?",26,new String[]{
                TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Tanggal.getSelectedItem().toString().substring(11,19),KdDokter.getText(),
                DiagnosaKlinis.getText(),KirimanDari.getText(),HTA.getText(),UkuranKantong.getText(),UkuranBokong.getText(),JenisPrestasi.getText(),
                DiameterBiparietal.getText(),PanjangFemur.getText(),LingkarAbdomen.getText(),TafsiranBerat.getText(),UsiaKehamilan.getText(),
                Plasenta.getText(),DerajatMaturitas.getSelectedItem().toString(),JumlahAir.getSelectedItem().toString(),IndexCairan.getText(),
                Kelainan.getText(),Janin.getSelectedItem().toString(),PeluangSex.getSelectedItem().toString(),PeluangSex2.getSelectedItem().toString(),PeluangSex3.getSelectedItem().toString(),
                Kesimpulan.getText(),KdPeg.getText(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
            })==true){
                tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
                tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
                tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
                tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),3);
                tbObat.setValueAt(KdDokter.getText(),tbObat.getSelectedRow(),4);
                tbObat.setValueAt(NmDokter.getText(),tbObat.getSelectedRow(),5);
                tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Tanggal.getSelectedItem().toString().substring(11,19),tbObat.getSelectedRow(),6);
                tbObat.setValueAt(KirimanDari.getText(),tbObat.getSelectedRow(),7);
                tbObat.setValueAt(DiagnosaKlinis.getText(),tbObat.getSelectedRow(),8);
                tbObat.setValueAt(HTA.getText(),tbObat.getSelectedRow(),9);
                tbObat.setValueAt(JenisPrestasi.getText(),tbObat.getSelectedRow(),10);
                tbObat.setValueAt(UkuranKantong.getText(),tbObat.getSelectedRow(),11);
                tbObat.setValueAt(UkuranBokong.getText(),tbObat.getSelectedRow(),12);
                tbObat.setValueAt(DiameterBiparietal.getText(),tbObat.getSelectedRow(),13);
                tbObat.setValueAt(PanjangFemur.getText(),tbObat.getSelectedRow(),14);
                tbObat.setValueAt(LingkarAbdomen.getText(),tbObat.getSelectedRow(),15);
                tbObat.setValueAt(TafsiranBerat.getText(),tbObat.getSelectedRow(),16);
                tbObat.setValueAt(UsiaKehamilan.getText(),tbObat.getSelectedRow(),17);
                tbObat.setValueAt(Plasenta.getText(),tbObat.getSelectedRow(),18);
                tbObat.setValueAt(DerajatMaturitas.getSelectedItem().toString(),tbObat.getSelectedRow(),19);
                tbObat.setValueAt(JumlahAir.getSelectedItem().toString(),tbObat.getSelectedRow(),20);
                tbObat.setValueAt(Janin.getSelectedItem().toString(),tbObat.getSelectedRow(),21);
                tbObat.setValueAt(PeluangSex.getSelectedItem().toString(),tbObat.getSelectedRow(),22);
                tbObat.setValueAt(PeluangSex2.getSelectedItem().toString(),tbObat.getSelectedRow(),23);
                tbObat.setValueAt(PeluangSex3.getSelectedItem().toString(),tbObat.getSelectedRow(),24);
                tbObat.setValueAt(IndexCairan.getText(),tbObat.getSelectedRow(),25);
                tbObat.setValueAt(Kelainan.getText(),tbObat.getSelectedRow(),26);
                tbObat.setValueAt(Kesimpulan.getText(),tbObat.getSelectedRow(),27);
                tbObat.setValueAt(KdPeg.getText(),tbObat.getSelectedRow(),28);
                tbObat.setValueAt(NmPeg.getText(),tbObat.getSelectedRow(),29);
                emptTeks();
                TabRawat.setSelectedIndex(1);
        }
    }
    
    private void isPhoto(){
        if(ChkAccor.isSelected()==true){
            ChkAccor.setVisible(false);
            PanelAccor.setPreferredSize(new Dimension(530,HEIGHT));
            TabData.setVisible(true);  
            ChkAccor.setVisible(true);
        }else if(ChkAccor.isSelected()==false){    
            ChkAccor.setVisible(false);
            PanelAccor.setPreferredSize(new Dimension(15,HEIGHT));
            TabData.setVisible(false);  
            ChkAccor.setVisible(true);
        }
    }

    private void panggilPhoto() {
        if(FormPhoto.isVisible()==true){
            try {
                ps=koneksi.prepareStatement("select hasil_pemeriksaan_usg_gambar.photo from hasil_pemeriksaan_usg_gambar where hasil_pemeriksaan_usg_gambar.no_rawat=?");
                try {
                    ps.setString(1,tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
                    rs=ps.executeQuery();
                    if(rs.next()){
                        if(rs.getString("photo").equals("")||rs.getString("photo").equals("-")){
                            LoadHTML2.setText("<html><body><center><br><br><font face='tahoma' size='2' color='#434343'>Kosong</font></center></body></html>");
                        }else{
                            LoadHTML2.setText("<html><body><center><a href='http://"+koneksiDB.HOSTHYBRIDWEB()+":"+koneksiDB.PORTWEB()+"/"+koneksiDB.HYBRIDWEB()+"/hasilpemeriksaanusg/"+rs.getString("photo")+"'><img src='http://"+koneksiDB.HOSTHYBRIDWEB()+":"+koneksiDB.PORTWEB()+"/"+koneksiDB.HYBRIDWEB()+"/hasilpemeriksaanusg/"+rs.getString("photo")+"' alt='photo' width='550' height='550'/></a></center></body></html>");
                        }  
                    }else{
                        LoadHTML2.setText("<html><body><center><br><br><font face='tahoma' size='2' color='#434343'>Kosong</font></center></body></html>");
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
    }
    
    private void tampilOrthancOri() {
        if(TabData.isVisible()==true){
            if(tbObat.getSelectedRow()!= -1){
                 if(TabData.getSelectedIndex()==1){
                     try {
                         Valid.tabelKosong(tabModeDicom);
                         ApiOrthanc orthanc=new ApiOrthanc();
                         root=orthanc.AmbilSeries(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString(),Valid.SetTgl(DTPCari1.getSelectedItem()+"").replaceAll("-",""),Valid.SetTgl(DTPCari2.getSelectedItem()+"").replaceAll("-",""));
                         for(JsonNode list:root){
                             for(JsonNode sublist:list.path("Series")){
                                  tabModeDicom.addRow(new Object[]{
                                       list.path("PatientMainDicomTags").path("PatientID").asText(),list.path("ID").asText(),sublist.asText()
                                  });   
                             }        
                         }
                     } catch (Exception e) {
                         System.out.println("Notif : "+e);
                     }
                 }
            }
        }
    }
    
    private void tampilOrthanc() {
        if (!TabData.isVisible()) return;
        if (tbObat.getSelectedRow() == -1) return;
        if (TabData.getSelectedIndex() != 1) return;

        try {
            Valid.tabelKosong(tabModeDicom);

            int row         = tbObat.getSelectedRow();
            String noRawat  = tbObat.getValueAt(row, 0).toString();
            String noRkm    = tbObat.getValueAt(row, 1).toString();
            String tglAwal  = Valid.SetTgl(DTPCari1.getSelectedItem() + "").replaceAll("-", "");
            String tglAkhir = Valid.SetTgl(DTPCari2.getSelectedItem() + "").replaceAll("-", "");

            // Ambil noorder milik no_rawat yang dipilih dari DB
            java.util.Set<String> daftarNoOrder = new java.util.HashSet<>();
            try (PreparedStatement psCek = koneksi.prepareStatement(
                    "SELECT noorder FROM pengiriman_orthanc_usg WHERE no_rawat = ?")) {
                psCek.setString(1, noRawat);
                try (ResultSet rsCek = psCek.executeQuery()) {
                    while (rsCek.next()) {
                        String noOrder = rsCek.getString("noorder");
                        if (noOrder != null && !noOrder.trim().isEmpty()) {
                            daftarNoOrder.add(noOrder.trim());
                        }
                    }
                }
            }

            System.out.println("NoRawat: " + noRawat + " | Daftar NoOrder DB: " + daftarNoOrder);

            // Jika tidak ada noorder, tidak perlu ambil ke Orthanc
            if (daftarNoOrder.isEmpty()) {
                System.out.println("  → Tidak ada noorder untuk no_rawat ini, tidak ada data ditampilkan.");
                return;
            }

            ApiOrthanc orthanc = new ApiOrthanc();
            root = orthanc.AmbilSeries(noRkm, tglAwal, tglAkhir);

            int totalDitampilkan = 0;

            for (JsonNode study : root) {
                String accessionNumber = study.path("MainDicomTags")
                                              .path("AccessionNumber").asText().trim();
                String patientId       = study.path("PatientMainDicomTags")
                                              .path("PatientID").asText().trim();

                System.out.println("Study Orthanc - AccessionNumber: "
                        + accessionNumber + " | PatientID: " + patientId);

                // Hanya tampilkan jika accessionNumber terdaftar di no_rawat yang dipilih
                if (!daftarNoOrder.contains(accessionNumber)) {
                    System.out.println("  → Skip: AccessionNumber tidak cocok");
                    continue;
                }

                for (JsonNode series : study.path("Series")) {
                    tabModeDicom.addRow(new Object[]{
                        patientId,
                        study.path("ID").asText(),
                        series.asText()
                    });
                    totalDitampilkan++;
                }
            }

            System.out.println("Total series ditampilkan: " + totalDitampilkan);

        } catch (Exception e) {
            System.out.println("Notif tampilOrthanc: " + e);
        }
    }

    private void simpan() {
        String noRawatSimpan=TNoRw.getText();
        String noRMSimpan=TNoRM.getText();
        String namaPasienSimpan=TPasien.getText();
        if(Sequel.menyimpantf("hasil_pemeriksaan_usg","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","No.Rawat",25,new String[]{
                TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Tanggal.getSelectedItem().toString().substring(11,19),KdDokter.getText(),
                DiagnosaKlinis.getText(),KirimanDari.getText(),HTA.getText(),UkuranKantong.getText(),UkuranBokong.getText(),JenisPrestasi.getText(),
                DiameterBiparietal.getText(),PanjangFemur.getText(),LingkarAbdomen.getText(),TafsiranBerat.getText(),UsiaKehamilan.getText(),
                Plasenta.getText(),DerajatMaturitas.getSelectedItem().toString(),JumlahAir.getSelectedItem().toString(),IndexCairan.getText(),
                Kelainan.getText(),Janin.getSelectedItem().toString(),PeluangSex.getSelectedItem().toString(),PeluangSex2.getSelectedItem().toString(),PeluangSex3.getSelectedItem().toString(),Kesimpulan.getText(),KdPeg.getText()
            })==true){
                tabMode.addRow(new String[]{
                    TNoRw.getText(),TNoRM.getText(),TPasien.getText(),TglLahir.getText(),KdDokter.getText(),NmDokter.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Tanggal.getSelectedItem().toString().substring(11,19),
                    KirimanDari.getText(),DiagnosaKlinis.getText(),HTA.getText(),JenisPrestasi.getText(),UkuranKantong.getText(),UkuranBokong.getText(),DiameterBiparietal.getText(),PanjangFemur.getText(),LingkarAbdomen.getText(),
                    TafsiranBerat.getText(),UsiaKehamilan.getText(),Plasenta.getText(),DerajatMaturitas.getSelectedItem().toString(),JumlahAir.getSelectedItem().toString(),
                    Janin.getSelectedItem().toString(),PeluangSex.getSelectedItem().toString(),PeluangSex2.getSelectedItem().toString(),PeluangSex3.getSelectedItem().toString(),IndexCairan.getText(),Kelainan.getText(),Kesimpulan.getText(),KdPeg.getText(),NmPeg.getText()
                });
                emptTeks();
                LCount.setText(""+tabMode.getRowCount());
                tanyaLanjutAmbilGambar(noRawatSimpan,noRMSimpan,namaPasienSimpan);
        }
    }

    /**
    * Dipanggil setelah expertise berhasil disimpan - tawarkan lanjut langsung
    * ambil gambar USG dari kamera tanpa user harus cari lagi No.Rawat-nya.
    * Dilewati kalau fitur kamera lagi dinonaktifkan (lihat btnSettingKamera).
    */
    private void tanyaLanjutAmbilGambar(String noRawat,String noRM,String namaPasien){
        if(!isKameraUsgAktif()){
            return;
        }
        int pilihan=JOptionPane.showConfirmDialog(this,
                "Data expertise berhasil disimpan.\nLanjut ambil gambar USG dari kamera sekarang?",
                "Simpan Berhasil",JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
        if(pilihan==JOptionPane.YES_OPTION){
            bukaDialogAmbilGambar(noRawat,noRM,namaPasien);
        }
    }

    private void bukaDialogAmbilGambar(String noRawat,String noRM,String namaPasien){
        DlgAmbilGambarUSG dlg=new DlgAmbilGambarUSG(this,noRawat,noRM,namaPasien,
                "hasilpemeriksaanusg","hasil_pemeriksaan_usg_gambar",
                noRawatTersimpan->kirimKePacs(noRawatTersimpan));
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
        if(dlg.isBerhasilSimpan()){
            panggilPhoto();
        }
    }

    /**
    * Setting on/off fitur "Ambil Kamera", disimpan di tabel pengaturan_kamera_usg
    * (lihat pengaturan_kamera_usg.sql) - dipisah dari tabel setting utama supaya
    * nol-risiko ke modul lain. Kalau tabel belum ada (migrasi belum jalan), default
    * dianggap AKTIF (fail-open, sama seperti perilaku sebelum setting ini ada).
    */
    private boolean isKameraUsgAktif(){
        String v=koneksiDB.AKTIFKANKAMERAUSG();
        if(v==null||v.trim().equals("")){
            return true;
        }
        return v.trim().equalsIgnoreCase("yes");
    }

    private void terapkanSettingKameraUsg(){
        btnAmbilKamera.setVisible(isKameraUsgAktif());
    }

    /**
    * Generate noorder USG dengan pola NNNUSGddMMyyyy
    * Contoh: 001USG28042026, 002USG28042026
    * Urutan di-reset per tanggal
    */
    private String generateNoOrderUSG(String tglSuffix) {
        // tglSuffix format ddMMyyyy, contoh: "28042026"
        String noOrder = "";
        try {
            // Hitung jumlah noorder yang sudah ada hari ini
            // dengan suffix tanggal yang sama
            PreparedStatement ps = koneksi.prepareStatement(
                    "SELECT COUNT(*) FROM pengiriman_orthanc_usg " +
                    "WHERE noorder LIKE ?");
            try {
                ps.setString(1, "%USG" + tglSuffix);
                ResultSet rs = ps.executeQuery();
                rs.next();
                int urutan = rs.getInt(1) + 1;
                // Format 3 digit: 001, 002, dst
                noOrder = String.format("%03dUSG%s", urutan, tglSuffix);
            } finally {
                ps.close();
            }
        } catch (Exception e) {
            // Fallback jika error: pakai timestamp
            noOrder = "001USG" + tglSuffix;
            System.out.println("Error generateNoOrderUSG: " + e);
        }
        return noOrder;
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
