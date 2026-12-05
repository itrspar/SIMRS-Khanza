/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/*
 * DlgJadwal.java
 *
 * Created on May 22, 2010, 10:25:16 PM
 */

package kepegawaian;
import bridging.BPJSCekReferensiPoliHFIS;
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
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;                          // ✅ sudah ada
import java.util.ArrayList;                         // ★ TAMBAH - List dataBaru & futures
import java.util.HashMap;
import java.util.HashSet;                           // ★ TAMBAH - deduplikasi Set<String>
import java.util.LinkedHashMap;                     // ✅ sudah ada
import java.util.List;                              // ★ TAMBAH - List<Future<...>>
import java.util.Map;
import java.util.Set;                               // ★ TAMBAH - Set<String> seen
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;                 // ★ TAMBAH - Future<List<Object[]>>
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;               // ★ TAMBAH - awaitTermination(30, SECONDS)
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;                  // ✅ sudah ada
import javax.swing.SwingWorker;                     // ★ TAMBAH - SwingWorker background task
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import simrskhanza.DlgCariPoli;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import bridging.ApiBPJS;
import org.springframework.http.ResponseEntity;

/**
 *
 * @author dosen
 */
public class DlgJadwal extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;    
    private String URL = "", link = "", utc = "";
    private ApiBPJS api = new ApiBPJS();
    private org.springframework.http.HttpHeaders headers;
    private org.springframework.http.HttpEntity requestEntity;
    private com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
    private com.fasterxml.jackson.databind.JsonNode root;
    private com.fasterxml.jackson.databind.JsonNode nameNode;
    private com.fasterxml.jackson.databind.JsonNode response;
    
    // ── Callback ke DlgReg saat user memilih jadwal dengan spasi ─────────────────
    public interface OnJadwalDipilih {
        void onDipilih(String kdDokter, String nmDokter, String nmPoli);
    }
    private OnJadwalDipilih callbackDipilih;

    public void setOnJadwalDipilih(OnJadwalDipilih callback) {
        this.callbackDipilih = callback;
    }

    /** Creates new form DlgJadwal
     * @param parent
     * @param modal */
    public DlgJadwal(java.awt.Frame parent, boolean modal) {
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

        Object[] row={"P","Kode Dokter","Nama Dokter","Hari Kerja","Jam Mulai","Jam Selesai","Status","Poliklinik","Kuota","Kd Poli BPJS"};
        tabMode=new DefaultTableModel(null,row){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){
                boolean a = false;
                if (colIndex==0) {
                    a=true;
                }
                return a;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class,
                 java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class,
                 java.lang.Double.class, java.lang.Object.class  // KdPoliBpjs index 9
             };
             @Override
             public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
             }
        };
        tbJadwal.setModel(tabMode);

        tbJadwal.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbJadwal.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 10; i++) {
            TableColumn column = tbJadwal.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(90);
            }else if(i==2){
                column.setPreferredWidth(200);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(70);
            }else if(i==5){
                column.setPreferredWidth(70);
            }else if(i==6){
                column.setPreferredWidth(150);
            }else if(i==7){
                column.setPreferredWidth(200);
            }else if(i==8){
                column.setPreferredWidth(50);
            }else if(i==9){
                column.setPreferredWidth(70);
            }
        }
        tbJadwal.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((byte)100).getKata(TCari));
        kddokter.setDocument(new batasInput((byte)20).getKata(kddokter));
        KdPoli.setDocument(new batasInput((byte)5).getKata(KdPoli));
        Kuota.setDocument(new batasInput((byte)4).getOnlyAngka(Kuota));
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
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJadwal = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        BtnSyncHfis = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        panelBiasa1 = new widget.PanelBiasa();
        jLabel3 = new widget.Label();
        nmdokter = new widget.TextBox();
        jLabel4 = new widget.Label();
        jLabel9 = new widget.Label();
        jLabel10 = new widget.Label();
        TPoli = new widget.TextBox();
        cmbHari = new widget.ComboBox();
        cmbJam1 = new widget.ComboBox();
        cmbMnt1 = new widget.ComboBox();
        cmbDtk1 = new widget.ComboBox();
        jLabel11 = new widget.Label();
        cmbJam2 = new widget.ComboBox();
        cmbMnt2 = new widget.ComboBox();
        cmbDtk2 = new widget.ComboBox();
        btnDokter = new widget.Button();
        kddokter = new widget.TextBox();
        KdPoli = new widget.TextBox();
        BtnPoli = new widget.Button();
        jLabel12 = new widget.Label();
        Kuota = new widget.TextBox();
        BtnCariPoliBpjs = new widget.Button();
        KdPoliBpjs = new widget.TextBox();
        jLabel19 = new widget.Label();
        jLabel20 = new widget.Label();
        jLabel21 = new widget.Label();
        cmbStatus = new widget.ComboBox();
        ckbHariIni = new widget.CekBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Jadwal Praktek ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbJadwal.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJadwal.setName("tbJadwal"); // NOI18N
        tbJadwal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbJadwalMouseClicked(evt);
            }
        });
        tbJadwal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbJadwalKeyPressed(evt);
            }
        });
        Scroll.setViewportView(tbJadwal);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(null);

        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan"); // NOI18N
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
        BtnSimpan.setBounds(6, 10, 100, 30);

        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png"))); // NOI18N
        BtnBatal.setMnemonic('B');
        BtnBatal.setText("Baru");
        BtnBatal.setToolTipText("Alt+B");
        BtnBatal.setName("BtnBatal"); // NOI18N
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
        BtnBatal.setBounds(108, 10, 100, 30);

        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus"); // NOI18N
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
        BtnHapus.setBounds(210, 10, 100, 30);

        BtnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png"))); // NOI18N
        BtnEdit.setMnemonic('G');
        BtnEdit.setText("Ganti");
        BtnEdit.setToolTipText("Alt+G");
        BtnEdit.setName("BtnEdit"); // NOI18N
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
        BtnEdit.setBounds(312, 10, 100, 30);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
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
        BtnPrint.setBounds(414, 10, 100, 30);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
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
        BtnKeluar.setBounds(670, 10, 100, 30);

        BtnSyncHfis.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/logo-bpjs-kesehatan.png"))); // NOI18N
        BtnSyncHfis.setMnemonic('Y');
        BtnSyncHfis.setText("Ambil Jadwal BPJS");
        BtnSyncHfis.setToolTipText("Alt+K");
        BtnSyncHfis.setName("BtnSyncHfis"); // NOI18N
        BtnSyncHfis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSyncHfisActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnSyncHfis);
        BtnSyncHfis.setBounds(520, 10, 150, 30);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(340, 23));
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
        BtnAll.setMnemonic('4');
        BtnAll.setToolTipText("Alt+4");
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

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        panelBiasa1.setName("panelBiasa1"); // NOI18N
        panelBiasa1.setPreferredSize(new java.awt.Dimension(1023, 107));
        panelBiasa1.setLayout(null);

        jLabel3.setText("Dokter :");
        jLabel3.setName("jLabel3"); // NOI18N
        panelBiasa1.add(jLabel3);
        jLabel3.setBounds(0, 12, 70, 23);

        nmdokter.setEditable(false);
        nmdokter.setHighlighter(null);
        nmdokter.setName("nmdokter"); // NOI18N
        nmdokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                nmdokterKeyPressed(evt);
            }
        });
        panelBiasa1.add(nmdokter);
        nmdokter.setBounds(191, 12, 397, 23);

        jLabel4.setText("Hari Kerja :");
        jLabel4.setName("jLabel4"); // NOI18N
        panelBiasa1.add(jLabel4);
        jLabel4.setBounds(0, 42, 70, 23);

        jLabel9.setText("Jam :");
        jLabel9.setName("jLabel9"); // NOI18N
        panelBiasa1.add(jLabel9);
        jLabel9.setBounds(165, 42, 36, 23);

        jLabel10.setText("Poliklinik :");
        jLabel10.setName("jLabel10"); // NOI18N
        panelBiasa1.add(jLabel10);
        jLabel10.setBounds(650, 10, 66, 23);

        TPoli.setEditable(false);
        TPoli.setHighlighter(null);
        TPoli.setName("TPoli"); // NOI18N
        TPoli.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TPoliKeyPressed(evt);
            }
        });
        panelBiasa1.add(TPoli);
        TPoli.setBounds(830, 10, 272, 23);

        cmbHari.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "SENIN", "SELASA", "RABU", "KAMIS", "JUMAT", "SABTU", "AKHAD" }));
        cmbHari.setName("cmbHari"); // NOI18N
        cmbHari.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbHariItemStateChanged(evt);
            }
        });
        cmbHari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbHariKeyPressed(evt);
            }
        });
        panelBiasa1.add(cmbHari);
        cmbHari.setBounds(74, 42, 90, 23);

        cmbJam1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        cmbJam1.setName("cmbJam1"); // NOI18N
        cmbJam1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbJam1KeyPressed(evt);
            }
        });
        panelBiasa1.add(cmbJam1);
        cmbJam1.setBounds(204, 42, 62, 23);

        cmbMnt1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        cmbMnt1.setName("cmbMnt1"); // NOI18N
        cmbMnt1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbMnt1KeyPressed(evt);
            }
        });
        panelBiasa1.add(cmbMnt1);
        cmbMnt1.setBounds(269, 42, 62, 23);

        cmbDtk1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        cmbDtk1.setName("cmbDtk1"); // NOI18N
        cmbDtk1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbDtk1KeyPressed(evt);
            }
        });
        panelBiasa1.add(cmbDtk1);
        cmbDtk1.setBounds(334, 42, 62, 23);

        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("s.d.");
        jLabel11.setName("jLabel11"); // NOI18N
        panelBiasa1.add(jLabel11);
        jLabel11.setBounds(399, 42, 25, 23);

        cmbJam2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        cmbJam2.setName("cmbJam2"); // NOI18N
        cmbJam2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbJam2KeyPressed(evt);
            }
        });
        panelBiasa1.add(cmbJam2);
        cmbJam2.setBounds(427, 42, 62, 23);

        cmbMnt2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        cmbMnt2.setName("cmbMnt2"); // NOI18N
        cmbMnt2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbMnt2KeyPressed(evt);
            }
        });
        panelBiasa1.add(cmbMnt2);
        cmbMnt2.setBounds(492, 42, 62, 23);

        cmbDtk2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        cmbDtk2.setName("cmbDtk2"); // NOI18N
        cmbDtk2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbDtk2KeyPressed(evt);
            }
        });
        panelBiasa1.add(cmbDtk2);
        cmbDtk2.setBounds(557, 42, 62, 23);

        btnDokter.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDokter.setMnemonic('1');
        btnDokter.setToolTipText("ALt+1");
        btnDokter.setName("btnDokter"); // NOI18N
        btnDokter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDokterActionPerformed(evt);
            }
        });
        panelBiasa1.add(btnDokter);
        btnDokter.setBounds(591, 12, 28, 23);

        kddokter.setEditable(false);
        kddokter.setHighlighter(null);
        kddokter.setName("kddokter"); // NOI18N
        kddokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                kddokterKeyPressed(evt);
            }
        });
        panelBiasa1.add(kddokter);
        kddokter.setBounds(74, 12, 115, 23);

        KdPoli.setEditable(false);
        KdPoli.setHighlighter(null);
        KdPoli.setName("KdPoli"); // NOI18N
        KdPoli.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdPoliKeyPressed(evt);
            }
        });
        panelBiasa1.add(KdPoli);
        KdPoli.setBounds(720, 10, 100, 23);

        BtnPoli.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPoli.setMnemonic('2');
        BtnPoli.setToolTipText("ALt+2");
        BtnPoli.setName("BtnPoli"); // NOI18N
        BtnPoli.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPoliActionPerformed(evt);
            }
        });
        panelBiasa1.add(BtnPoli);
        BtnPoli.setBounds(1100, 10, 28, 23);

        jLabel12.setText("Kuota :");
        jLabel12.setName("jLabel12"); // NOI18N
        panelBiasa1.add(jLabel12);
        jLabel12.setBounds(920, 40, 70, 23);

        Kuota.setHighlighter(null);
        Kuota.setName("Kuota"); // NOI18N
        Kuota.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KuotaKeyPressed(evt);
            }
        });
        panelBiasa1.add(Kuota);
        Kuota.setBounds(1000, 40, 100, 23);

        BtnCariPoliBpjs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnCariPoliBpjs.setMnemonic('3');
        BtnCariPoliBpjs.setToolTipText("ALt+3");
        BtnCariPoliBpjs.setName("BtnCariPoliBpjs"); // NOI18N
        BtnCariPoliBpjs.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCariPoliBpjs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariPoliBpjsActionPerformed(evt);
            }
        });
        panelBiasa1.add(BtnCariPoliBpjs);
        BtnCariPoliBpjs.setBounds(830, 40, 28, 23);

        KdPoliBpjs.setEditable(false);
        KdPoliBpjs.setHighlighter(null);
        KdPoliBpjs.setName("KdPoliBpjs"); // NOI18N
        KdPoliBpjs.setPreferredSize(new java.awt.Dimension(70, 23));
        panelBiasa1.add(KdPoliBpjs);
        KdPoliBpjs.setBounds(720, 40, 100, 23);

        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel19.setText("**Silahkan klik tombol Ambil Jadwal BPJS untuk update jadwal dokter sesuai data HFIS BPJS");
        jLabel19.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(37, 23));
        panelBiasa1.add(jLabel19);
        jLabel19.setBounds(10, 80, 600, 23);

        jLabel20.setText("Kode Poli BPJS :");
        jLabel20.setName("jLabel20"); // NOI18N
        jLabel20.setPreferredSize(new java.awt.Dimension(37, 23));
        panelBiasa1.add(jLabel20);
        jLabel20.setBounds(625, 40, 90, 23);

        jLabel21.setText("Status :");
        jLabel21.setName("jLabel21"); // NOI18N
        panelBiasa1.add(jLabel21);
        jLabel21.setBounds(620, 80, 55, 23);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "TERJADWAL", "HADIR", "TERLAMBAT", "TIDAK HADIR", "CUTI", "DIBATALKAN / DIGANTI DOKTER LAIN" }));
        cmbStatus.setName("cmbStatus"); // NOI18N
        panelBiasa1.add(cmbStatus);
        cmbStatus.setBounds(680, 80, 250, 23);

        ckbHariIni.setSelected(true);
        ckbHariIni.setText("Tampilkan jadwal hari ini");
        ckbHariIni.setName("ckbHariIni"); // NOI18N
        ckbHariIni.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ckbHariIniActionPerformed(evt);
            }
        });
        panelBiasa1.add(ckbHariIni);
        ckbHariIni.setBounds(950, 70, 160, 18);

        internalFrame1.add(panelBiasa1, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void nmdokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_nmdokterKeyPressed
        //Valid.pindah(evt,TKd,TSpek);
}//GEN-LAST:event_nmdokterKeyPressed

    private void TPoliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TPoliKeyPressed
        //Valid.pindah(evt,TJns,BtnSimpan);
}//GEN-LAST:event_TPoliKeyPressed

    private void cmbHariItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbHariItemStateChanged
        // TODO add your handling code here:
}//GEN-LAST:event_cmbHariItemStateChanged

    private void cmbHariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbHariKeyPressed
        Valid.pindah(evt,kddokter,cmbJam1);
}//GEN-LAST:event_cmbHariKeyPressed

    private void cmbJam1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbJam1KeyPressed
        Valid.pindah(evt,cmbHari,cmbMnt1);
}//GEN-LAST:event_cmbJam1KeyPressed

    private void cmbMnt1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbMnt1KeyPressed
        Valid.pindah(evt,cmbJam1,cmbDtk1);
}//GEN-LAST:event_cmbMnt1KeyPressed

    private void cmbDtk1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbDtk1KeyPressed
        Valid.pindah(evt,cmbMnt1,cmbJam2);
}//GEN-LAST:event_cmbDtk1KeyPressed

    private void cmbJam2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbJam2KeyPressed
        Valid.pindah(evt,cmbDtk1,cmbMnt2);
}//GEN-LAST:event_cmbJam2KeyPressed

    private void cmbMnt2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbMnt2KeyPressed
        Valid.pindah(evt,cmbJam2,cmbDtk2);
}//GEN-LAST:event_cmbMnt2KeyPressed

    private void cmbDtk2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbDtk2KeyPressed
        Valid.pindah(evt,cmbMnt2,Kuota);
}//GEN-LAST:event_cmbDtk2KeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(nmdokter.getText().trim().equals("")){
            Valid.textKosong(kddokter,"Dokter");
        }else if(TPoli.getText().trim().equals("")){
            Valid.textKosong(KdPoli,"Poliklinik");
        }else if(Kuota.getText().trim().equals("")){
            Valid.textKosong(Kuota,"Kuota");
        }else{
            if(Sequel.menyimpantf("jadwal","'"+kddokter.getText()+"','"+cmbHari.getSelectedItem()+"','"+
                cmbJam1.getSelectedItem()+":"+cmbMnt1.getSelectedItem()+":"+cmbDtk1.getSelectedItem()+"','"+
                cmbJam2.getSelectedItem()+":"+cmbMnt2.getSelectedItem()+":"+cmbDtk2.getSelectedItem()+"','"+
                cmbStatus.getSelectedItem()+"','"+
                KdPoli.getText()+"','"+Kuota.getText()+"','"+KdPoliBpjs.getText()+"'","Jadwal")==true){
                tabMode.addRow(new Object[]{
                    false,kddokter.getText(),nmdokter.getText(),cmbHari.getSelectedItem().toString(),
                    cmbJam1.getSelectedItem()+":"+cmbMnt1.getSelectedItem()+":"+cmbDtk1.getSelectedItem(),
                    cmbJam2.getSelectedItem()+":"+cmbMnt2.getSelectedItem()+":"+cmbDtk2.getSelectedItem(),
                    cmbStatus.getSelectedItem().toString(),
                    TPoli.getText(),Double.parseDouble(Kuota.getText()),KdPoliBpjs.getText()
                });
                emptTeks();
                LCount.setText(""+tabMode.getRowCount());
            }
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,KdPoli,BtnBatal);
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
        for(int i=0;i<tbJadwal.getRowCount();i++){ 
            if(tbJadwal.getValueAt(i,0).toString().equals("true")){
                if(Sequel.queryutf("delete from jadwal where kd_dokter='"+tbJadwal.getValueAt(i,1).toString()+"' and hari_kerja='"+tbJadwal.getValueAt(i,3).toString()+"' "+
                              "and jam_mulai='"+tbJadwal.getValueAt(i,4).toString()+"'")==true){
                    tabMode.removeRow(i);
                    i--;
                }
            }
        } 
        emptTeks();
}//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnHapusActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnBatal, BtnEdit);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        if(nmdokter.getText().trim().equals("")){
            Valid.textKosong(kddokter,"Dokter");
        }else if(TPoli.getText().trim().equals("")){
            Valid.textKosong(KdPoli,"Poliklinik");
        }else if(Kuota.getText().trim().equals("")){
            Valid.textKosong(Kuota,"Kuota");
        }else{
            if(tbJadwal.getSelectedRow()!= -1){
                if(Sequel.queryutf("update jadwal set jam_mulai='"+cmbJam1.getSelectedItem()+":"+cmbMnt1.getSelectedItem()+":"+cmbDtk1.getSelectedItem()+"',"+
                        "jam_selesai='"+cmbJam2.getSelectedItem()+":"+cmbMnt2.getSelectedItem()+":"+cmbDtk2.getSelectedItem()+"',"+
                        "status='"+cmbStatus.getSelectedItem()+"',"+
                        "kd_poli='"+KdPoli.getText()+"',kd_dokter='"+kddokter.getText()+"',hari_kerja='"+cmbHari.getSelectedItem()+"',"+
                        "kuota='"+Kuota.getText()+"',kd_poli_bpjs='"+KdPoliBpjs.getText()+"' where "+
                        "kd_dokter='"+tbJadwal.getValueAt(tbJadwal.getSelectedRow(),1).toString()+"' "+
                        "and hari_kerja='"+tbJadwal.getValueAt(tbJadwal.getSelectedRow(),3).toString()+"' "+
                        "and jam_mulai='"+tbJadwal.getValueAt(tbJadwal.getSelectedRow(),4).toString()+"' "+
                        "and jam_selesai='"+tbJadwal.getValueAt(tbJadwal.getSelectedRow(),5).toString()+"'")==true){
                    tbJadwal.setValueAt(false,tbJadwal.getSelectedRow(),0);
                    tbJadwal.setValueAt(kddokter.getText(),tbJadwal.getSelectedRow(),1);
                    tbJadwal.setValueAt(nmdokter.getText(),tbJadwal.getSelectedRow(),2);
                    tbJadwal.setValueAt(cmbHari.getSelectedItem().toString(),tbJadwal.getSelectedRow(),3);
                    tbJadwal.setValueAt(cmbJam1.getSelectedItem()+":"+cmbMnt1.getSelectedItem()+":"+cmbDtk1.getSelectedItem(),tbJadwal.getSelectedRow(),4);
                    tbJadwal.setValueAt(cmbJam2.getSelectedItem()+":"+cmbMnt2.getSelectedItem()+":"+cmbDtk2.getSelectedItem(),tbJadwal.getSelectedRow(),5);
                    tbJadwal.setValueAt(cmbStatus.getSelectedItem().toString(),tbJadwal.getSelectedRow(),6);
                    tbJadwal.setValueAt(TPoli.getText(),tbJadwal.getSelectedRow(),7);
                    tbJadwal.setValueAt(Double.parseDouble(Kuota.getText()),tbJadwal.getSelectedRow(),8);
                    tbJadwal.setValueAt(KdPoliBpjs.getText(),tbJadwal.getSelectedRow(),9);
                    emptTeks();
                }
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
            dispose();
        }else{Valid.pindah(evt,BtnPrint,TCari);}
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if(! TCari.getText().trim().equals("")){
            BtnCariActionPerformed(evt);
        }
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hari Kerja</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Mulai</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Selesai</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Status</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Poliklinik</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kuota</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kd Poli BPJS</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "<tr class='isi'>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,1).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,2).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,3).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,4).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,5).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,6).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,7).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,8).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,9).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='100%' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("JadwalPraktekDokter.html");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>JADWAL PRAKTEK DOKTER<br><br></font>"+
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hari Kerja</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Mulai</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Selesai</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Status</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Poliklinik</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kuota</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kd Poli BPJS</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "<tr class='isi'>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,1).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,2).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,3).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,4).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,5).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,6).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,7).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,8).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,9).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='100%' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("JadwalPraktekDokter.wps");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>JADWAL PRAKTEK DOKTER<br><br></font>"+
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hari Kerja</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Mulai</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Selesai</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Status</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Poliklinik</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kuota</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kd Poli BPJS</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "<tr class='isi'>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,1).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,2).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,3).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,4).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,5).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,6).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,7).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,8).toString()+"</td>"+
                                    "<td valign='top'>"+tbJadwal.getValueAt(i,9).toString()+"</td>"+
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='100%' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("JadwalPraktekDokter.xls");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>JADWAL PRAKTEK DOKTER<br><br></font>"+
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
                            "\"Kode Dokter\";\"Nama Dokter\";\"Hari Kerja\";\"Jam Mulai\";\"Jam Selesai\";\"Status\";\"Poliklinik\";\"Kuota\";\"Kd Poli BPJS\"\n"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "\""+tbJadwal.getValueAt(i,1).toString()+"\";\""+tbJadwal.getValueAt(i,2).toString()+"\";\""+tbJadwal.getValueAt(i,3).toString()+"\";\""+tbJadwal.getValueAt(i,4).toString()+"\";\""+tbJadwal.getValueAt(i,5).toString()+"\";\""+tbJadwal.getValueAt(i,6).toString()+"\";\""+tbJadwal.getValueAt(i,7).toString()+"\";\""+tbJadwal.getValueAt(i,8).toString()+"\";\""+tbJadwal.getValueAt(i,9).toString()+"\"\n"
                            );
                        }
                        f = new File("JadwalPraktekDokter.csv");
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
                            Valid.MyReportqry("rptJadwal.jasper","report","::[ Jadwal Praktek Dokter ]::",
                                    "select jadwal.kd_dokter,dokter.nm_dokter,jadwal.hari_kerja, "+
                                    "jadwal.jam_mulai,jadwal.jam_selesai,poliklinik.nm_poli,jadwal.kuota "+
                                    "from jadwal inner join poliklinik inner join dokter "+
                                    "on jadwal.kd_dokter=dokter.kd_dokter "+
                                    "and jadwal.kd_poli=poliklinik.kd_poli "+
                                    "where jadwal.kd_dokter like '%"+TCari.getText()+"%' or "+
                                    "dokter.nm_dokter like '%"+TCari.getText()+"%' or "+
                                    "jadwal.hari_kerja like '%"+TCari.getText()+"%' or "+
                                    "poliklinik.nm_poli like '%"+TCari.getText()+"%' "+
                                    "order by jadwal.kd_dokter",param);
            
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
            Valid.pindah(evt, BtnCari,kddokter);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void tbJadwalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbJadwalMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbJadwalMouseClicked

    private void tbJadwalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbJadwalKeyPressed
        if(tabMode.getRowCount() != 0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {}
            }
            // ── SPASI = pilih & tutup ─────────────────────────────────────────
            if(evt.getKeyCode() == KeyEvent.VK_SPACE) {
                int row = tbJadwal.getSelectedRow();
                if(row != -1 && callbackDipilih != null) {
                    String kdDokter = tabMode.getValueAt(row, 1) != null ? tabMode.getValueAt(row, 1).toString() : "";
                    String nmDokter = tabMode.getValueAt(row, 2) != null ? tabMode.getValueAt(row, 2).toString() : "";
                    String nmPoli   = tabMode.getValueAt(row, 6) != null ? tabMode.getValueAt(row, 6).toString() : "";
                    callbackDipilih.onDipilih(kdDokter, nmDokter, nmPoli);
                    dispose(); // tutup DlgJadwal
                }
            }
        }
}//GEN-LAST:event_tbJadwalKeyPressed

private void btnDokterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDokterActionPerformed
        DlgCariDokter dokter=new DlgCariDokter(null,false);
        dokter.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(dokter.getTable().getSelectedRow()!= -1){
                    kddokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),0).toString());
                    nmdokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),1).toString());
                } 
                kddokter.requestFocus();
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
        dokter.isCek();
        dokter.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        dokter.setLocationRelativeTo(internalFrame1);
        dokter.setVisible(true);
}//GEN-LAST:event_btnDokterActionPerformed

private void kddokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_kddokterKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            nmdokter.setText(Sequel.CariDokter(kddokter.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnDokterActionPerformed(null);
        }else{            
            Valid.pindah(evt,TCari,cmbHari);
        }
}//GEN-LAST:event_kddokterKeyPressed

private void KdPoliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdPoliKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_UP){
            BtnPoliActionPerformed(null);
        }else{            
            Valid.pindah(evt,Kuota,BtnSimpan);
        }
}//GEN-LAST:event_KdPoliKeyPressed

private void BtnPoliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPoliActionPerformed
    DlgCariPoli poli=new DlgCariPoli(null,false);
        poli.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(poli.getTable().getSelectedRow()!= -1){
                    KdPoli.setText(poli.getTable().getValueAt(poli.getTable().getSelectedRow(),0).toString());
                    TPoli.setText(poli.getTable().getValueAt(poli.getTable().getSelectedRow(),1).toString());
                } 
                KdPoli.requestFocus();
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
        poli.isCek();
        poli.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        poli.setLocationRelativeTo(internalFrame1);
        poli.setVisible(true);
}//GEN-LAST:event_BtnPoliActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        runBackground(() ->tampil());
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

    private void KuotaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KuotaKeyPressed
        Valid.pindah(evt,cmbDtk2,KdPoli);
    }//GEN-LAST:event_KuotaKeyPressed

    private void BtnCariPoliBpjsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariPoliBpjsActionPerformed
        BPJSCekReferensiPoliHFIS poli=new BPJSCekReferensiPoliHFIS(null,false);
        poli.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(poli.getTable().getSelectedRow()!= -1){
                    KdPoliBpjs.setText(poli.getTable().getValueAt(poli.getTable().getSelectedRow(),1).toString());                    
                    KdPoli.requestFocus();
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

        poli.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    poli.dispose();
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        poli.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        poli.setLocationRelativeTo(internalFrame1);
        poli.setVisible(true);
    }//GEN-LAST:event_BtnCariPoliBpjsActionPerformed

    private void BtnSyncHfisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSyncHfisActionPerformed
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        BtnSyncHfis.setEnabled(false);
        ckbHariIni.setSelected(false);

        final Map<String, String[]> HARDCODE_MAP = new LinkedHashMap<>();
        HARDCODE_MAP.put("UMU", new String[]{"IGDK", "IGD"});

        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {

            int syncCount  = 0;
            int errorCount = 0;
            List<String> liburList = new ArrayList<>();
            StringBuilder logSync  = new StringBuilder("=== LOG SYNC HFIS BPJS ===\n");

            // ── Helper: resolve kd_poli_rs + nm_poli ─────────────────────────────
            private String[] resolvePoliLokal(String kdPoliBpjs) {
                // Cek hardcode dulu
                if (HARDCODE_MAP.containsKey(kdPoliBpjs)) {
                    String kdPoliRs = HARDCODE_MAP.get(kdPoliBpjs)[0];
                    try (PreparedStatement ps = koneksi.prepareStatement(
                            "SELECT nm_poli FROM poliklinik WHERE kd_poli = ? LIMIT 1")) {
                        ps.setString(1, kdPoliRs);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next() && rs.getString("nm_poli") != null)
                                return new String[]{kdPoliRs, rs.getString("nm_poli")};
                        }
                    } catch (Exception ignored) {}
                    return new String[]{kdPoliRs, HARDCODE_MAP.get(kdPoliBpjs)[1]};
                }

                // Dari maping_poli_bpjs JOIN poliklinik via kd_poli_rs = kd_poli
                try (PreparedStatement ps = koneksi.prepareStatement(
                        "SELECT m.kd_poli_rs, p.nm_poli " +
                        "FROM maping_poli_bpjs m " +
                        "LEFT JOIN poliklinik p ON p.kd_poli = m.kd_poli_rs " +
                        "WHERE m.kd_poli_bpjs = ? LIMIT 1")) {
                    ps.setString(1, kdPoliBpjs);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String kdPoliRs = rs.getString("kd_poli_rs") != null
                                              ? rs.getString("kd_poli_rs") : "";
                            String nmPoli   = rs.getString("nm_poli")    != null
                                              ? rs.getString("nm_poli")   : kdPoliBpjs;
                            if (!kdPoliRs.isEmpty()) return new String[]{kdPoliRs, nmPoli};
                        }
                    }
                } catch (Exception ex) {
                    logSync.append("[ERROR-RESOLVE] kd_poli_bpjs=").append(kdPoliBpjs)
                           .append(" | ").append(ex.getMessage()).append("\n");
                }
                return null;
            }

            // ── Helper: sync jadwal per poli (7 hari, fallback hingga 3 minggu) ─
            private List<Object[]> syncOnePoli(
                    ExecutorService executor,
                    String kdPoliBpjs,
                    String kdPoliRs,
                    String nmPoli) {

                final LocalDate today = LocalDate.now();
                List<Future<List<Object[]>>> futures = new ArrayList<>();

                // 7 hari ke depan (0..6)
                for (int d = 0; d <= 6; d++) {
                    final int dayOffset = d;
                    futures.add(executor.submit(() -> {
                        // Coba minggu 1, 2, 3 secara berurutan
                        for (int week = 0; week < 3; week++) {
                            LocalDate tgl = today.plusDays(dayOffset + week * 7L);
                            List<Object[]> hasil = fetchJadwalHari(kdPoliBpjs, tgl);
                            if (!hasil.isEmpty()) {
                                if (week > 0) {
                                    logSync.append("[FALLBACK] Poli=").append(kdPoliBpjs)
                                           .append(" hari=").append(tgl.getDayOfWeek())
                                           .append(" minggu ke-").append(week + 1)
                                           .append(" (").append(tgl).append(") dapat jadwal.\n");
                                }
                                return hasil;
                            }
                        }
                        return new ArrayList<>();
                    }));
                }

                // Kumpulkan semua hasil
                List<Object[]> allData = new ArrayList<>();
                Set<String> seen = new HashSet<>();

                final String SQL_MAP_DOKTER =
                    "SELECT m.kd_dokter, d.nm_dokter " +
                    "FROM maping_dokter_dpjpvclaim m " +
                    "LEFT JOIN dokter d ON d.kd_dokter = m.kd_dokter " +
                    "WHERE m.kd_dokter_bpjs = ? LIMIT 1";

                try (PreparedStatement psMap = koneksi.prepareStatement(SQL_MAP_DOKTER)) {
                    for (Future<List<Object[]>> f : futures) {
                        List<Object[]> rows;
                        try { rows = f.get(); } catch (Exception e) { continue; }

                        for (Object[] row : rows) {
                            String kdDokterBpjs = row[0].toString();
                            String hari         = row[1].toString();
                            String jamMulai     = row[2].toString();
                            String jamSelesai   = row[3].toString();

                            String key = kdDokterBpjs + "|" + hari + "|" + jamMulai + "|" + jamSelesai;
                            if (seen.contains(key)) continue;
                            seen.add(key);

                            String kdDokterLokal = "", nmDokter = "";
                            psMap.setString(1, kdDokterBpjs);
                            try (ResultSet rsMap = psMap.executeQuery()) {
                                if (rsMap.next()) {
                                    kdDokterLokal = rsMap.getString("kd_dokter") != null
                                                    ? rsMap.getString("kd_dokter") : "";
                                    nmDokter      = rsMap.getString("nm_dokter") != null
                                                    ? rsMap.getString("nm_dokter") : "";
                                }
                            }
                            if (kdDokterLokal.isEmpty()) {
                                logSync.append("[SKIP-DOKTER] kd_dokter_bpjs=")
                                       .append(kdDokterBpjs).append("\n");
                                continue;
                            }
                            allData.add(new Object[]{
                                kdDokterLokal, hari, jamMulai, jamSelesai,
                                kdPoliRs, row[4].toString(), kdPoliBpjs,
                                nmDokter, nmPoli
                            });
                        }
                    }
                } catch (Exception ex) {
                    logSync.append("[ERROR-MAPDOKTER] poli=").append(kdPoliBpjs)
                           .append(" | ").append(ex.getMessage()).append("\n");
                }

                return allData;
            }

            // ── Helper: ambil jadwal untuk satu tanggal (dengan retry & jeda) ──
            private List<Object[]> fetchJadwalHari(String kdPoliBpjs, LocalDate tgl) {
                List<Object[]> hasil = new ArrayList<>();
                String tglStr = tgl.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                String namaHari;
                switch (tgl.getDayOfWeek()) {
                    case MONDAY:    namaHari = "Senin";  break;
                    case TUESDAY:   namaHari = "Selasa"; break;
                    case WEDNESDAY: namaHari = "Rabu";   break;
                    case THURSDAY:  namaHari = "Kamis";  break;
                    case FRIDAY:    namaHari = "Jumat";  break;
                    case SATURDAY:  namaHari = "Sabtu";  break;
                    case SUNDAY:    namaHari = "Akhad";  break;
                    default:        namaHari = "";       break;
                }

                String consId   = koneksiDB.CONSIDAPIMOBILEJKN();
                String utcLocal = String.valueOf(api.GetUTCdatetimeAsString());
                String signature = api.getHmac(utcLocal);
                String userKey  = koneksiDB.USERKEYAPIMOBILEJKN();
                String url      = link + "/jadwaldokter/kodepoli/" + kdPoliBpjs + "/tanggal/" + tglStr;

                System.out.println("========== REQUEST ==========");
                System.out.println("URL    : " + url);
                System.out.println("Method : GET");
                System.out.println("==============================");

                int maxRetries = 3;
                for (int attempt = 1; attempt <= maxRetries; attempt++) {
                    try {
                        Thread.sleep(500);

                        HttpHeaders hdr = new HttpHeaders();
                        hdr.setContentType(MediaType.APPLICATION_JSON);
                        hdr.add("x-cons-id",   consId);
                        hdr.add("x-timestamp", utcLocal);
                        hdr.add("x-signature", signature);
                        hdr.add("user_key",    userKey);

                        ResponseEntity<String> responseEntity = api.getRest().exchange(
                                url, HttpMethod.GET, new HttpEntity<>(hdr), String.class);
                        String rawBody = responseEntity.getBody();

                        System.out.println("========== RESPONSE RAW ==========");
                        System.out.println("Status : " + responseEntity.getStatusCode());
                        System.out.println("Body   : ");
                        System.out.println(rawBody);
                        System.out.println("===================================");

                        JsonNode root = mapper.readTree(rawBody);
                        JsonNode meta = root.path("metadata");
                        System.out.println("========== METADATA ==========");
                        System.out.println("Code    : " + meta.path("code").asText());
                        System.out.println("Message : " + meta.path("message").asText());
                        System.out.println("===============================");

                        if (meta.path("code").asText().equals("200")) {
                            String encrypted = root.path("response").asText();
                            String decrypted = api.Decrypt(encrypted, utcLocal);

                            JsonNode resp = mapper.readTree(decrypted);
                            if (resp.isArray()) {
                                for (JsonNode item : resp) {
                                    String hariBpjs = item.path("namahari").asText()
                                            .equalsIgnoreCase("Minggu") ? "Akhad"
                                            : item.path("namahari").asText();
                                    if (!hariBpjs.equalsIgnoreCase(namaHari)) continue;

                                    String jadwal = item.path("jadwal").asText();
                                    String jamMulai = "", jamSelesai = "";
                                    if (jadwal.contains("-")) {
                                        String[] sp = jadwal.split("-");
                                        jamMulai   = formatJamBpjs(sp[0].trim());
                                        jamSelesai = formatJamBpjs(sp[1].trim());
                                    }
                                    hasil.add(new Object[]{
                                        item.path("kodedokter").asText(),
                                        hariBpjs, jamMulai, jamSelesai,
                                        item.path("kapasitaspasien").asText()
                                    });
                                }
                            } else {
                                System.out.println("[WARN] Decrypted response bukan array. Isi: "
                                                   + resp.toString());
                            }
                        } else {
                            logSync.append("[WARN] API non-200 poli=").append(kdPoliBpjs)
                                   .append(" tgl=").append(tglStr)
                                   .append(" | ").append(meta.path("message").asText()).append("\n");
                        }
                        break;

                    } catch (org.springframework.web.client.ResourceAccessException ex) {
                        if (attempt < maxRetries) {
                            System.err.println("[RETRY " + attempt + "/" + maxRetries + "] "
                                               + ex.getMessage());
                            try {
                                Thread.sleep(2000 * attempt);
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                        } else {
                            errorCount++;
                            logSync.append("[ERROR-API] poli=").append(kdPoliBpjs)
                                   .append(" tgl=").append(tglStr)
                                   .append(" | ").append(ex.getMessage()).append("\n");
                            System.err.println("========== ERROR FINAL ==========");
                            System.err.println("Poli : " + kdPoliBpjs + ", Tanggal : " + tglStr);
                            ex.printStackTrace();
                            System.err.println("=================================");
                        }
                    } catch (Exception ex) {
                        errorCount++;
                        logSync.append("[ERROR-API] poli=").append(kdPoliBpjs)
                               .append(" tgl=").append(tglStr)
                               .append(" | ").append(ex.getMessage()).append("\n");
                        System.err.println("========== ERROR ==========");
                        System.err.println("Poli : " + kdPoliBpjs + ", Tanggal : " + tglStr);
                        ex.printStackTrace();
                        System.err.println("============================");
                        break;
                    }
                }
                return hasil;
            }

            @Override
            protected Void doInBackground() throws Exception {
                link = koneksiDB.URLAPIMOBILEJKN();

                // ── 1. Scan semua poli dari maping_poli_bpjs JOIN poliklinik ─────
                Map<String, String[]> poliMap = new LinkedHashMap<>();

                try (PreparedStatement psScan = koneksi.prepareStatement(
                        "SELECT m.kd_poli_bpjs, m.kd_poli_rs, p.nm_poli " +
                        "FROM maping_poli_bpjs m " +
                        "LEFT JOIN poliklinik p ON p.kd_poli = m.kd_poli_rs")) {

                    try (ResultSet rsScan = psScan.executeQuery()) {
                        while (rsScan.next()) {
                            String kdPoliBpjs = rsScan.getString("kd_poli_bpjs") != null
                                                ? rsScan.getString("kd_poli_bpjs").trim() : "";
                            String kdPoliRs   = rsScan.getString("kd_poli_rs")   != null
                                                ? rsScan.getString("kd_poli_rs").trim()   : "";
                            String nmPoli     = rsScan.getString("nm_poli")       != null
                                                ? rsScan.getString("nm_poli")             : kdPoliBpjs;

                            if (kdPoliBpjs.isEmpty() || kdPoliRs.isEmpty()) {
                                logSync.append("[SKIP-POLI] kd_poli_bpjs=").append(kdPoliBpjs)
                                       .append(" tidak punya kd_poli_rs atau nm_poli.\n");
                                continue;
                            }
                            poliMap.put(kdPoliBpjs, new String[]{kdPoliRs, nmPoli});
                            logSync.append("[SCAN] Poli ").append(kdPoliBpjs)
                                   .append(" -> ").append(kdPoliRs)
                                   .append(" (").append(nmPoli).append(")\n");
                        }
                    }
                } catch (Exception exScan) {
                    logSync.append("[ERROR-SCAN] Gagal membaca maping_poli_bpjs: ")
                           .append(exScan.getMessage()).append("\n");
                }

                // ── 2. Inject hardcode map ────────────────────────────────────────
                for (Map.Entry<String, String[]> hc : HARDCODE_MAP.entrySet()) {
                    if (!poliMap.containsKey(hc.getKey())) {
                        String[] poliLokal = resolvePoliLokal(hc.getKey());
                        if (poliLokal != null) {
                            poliMap.put(hc.getKey(), poliLokal);
                            logSync.append("[HARDCODE] Inject poli kd_poli_bpjs=").append(hc.getKey())
                                   .append(" -> kd_poli_rs=").append(poliLokal[0])
                                   .append(" (").append(poliLokal[1]).append(")\n");
                        } else {
                            logSync.append("[SKIP-HC] kd_poli_rs=").append(hc.getValue()[0])
                                   .append(" tidak ditemukan di poliklinik.\n");
                        }
                    }
                }

                if (poliMap.isEmpty()) {
                    publish("__EMPTY__");
                    return null;
                }

                // ── 3. Sync tiap poli dengan single thread ────────────────────────
                final ExecutorService executor = Executors.newSingleThreadExecutor();

                try {
                    for (Map.Entry<String, String[]> entry : poliMap.entrySet()) {
                        String kdPoliBpjs = entry.getKey();
                        String kdPoliRs   = entry.getValue()[0];
                        String nmPoli     = entry.getValue()[1];

                        // Hapus data lama — HANYA yang punya kd_poli_bpjs tidak kosong
                        Sequel.queryutf(
                            "DELETE FROM jadwal " +
                            "WHERE kd_poli_bpjs = '" + kdPoliBpjs + "' " +
                            "AND kd_poli_bpjs IS NOT NULL " +
                            "AND kd_poli_bpjs <> ''"
                        );

                        // Hapus dari tabMode — hanya baris yang kd_poli_bpjs cocok & tidak kosong
                        final String kdPoliBpjsFinal = kdPoliBpjs;
                        SwingUtilities.invokeLater(() -> {
                            for (int r = tabMode.getRowCount() - 1; r >= 0; r--) {
                                Object vPoli = tabMode.getValueAt(r, 8);
                                if (vPoli != null
                                    && !vPoli.toString().trim().isEmpty()
                                    && vPoli.toString().equalsIgnoreCase(kdPoliBpjsFinal)) {
                                    tabMode.removeRow(r);
                                }
                            }
                        });

                        // Ambil jadwal 7 hari dengan fallback hingga 3 minggu
                        List<Object[]> allJadwal = syncOnePoli(executor, kdPoliBpjs, kdPoliRs, nmPoli);

                        if (!allJadwal.isEmpty()) {
                            for (Object[] db : allJadwal) {
                                Sequel.menyimpantf("jadwal",
                                    "'" + db[0] + "','" + db[1] + "','" +
                                          db[2] + "','" + db[3] + "','TERJADWAL','" +
                                          db[4] + "','" + db[5] + "','" +
                                          db[6] + "'",
                                    "Jadwal");
                            }
                            final List<Object[]> df = new ArrayList<>(allJadwal);
                            SwingUtilities.invokeLater(() -> {
                                for (Object[] db : df) {
                                    tabMode.addRow(new Object[]{
                                        false, db[0], db[7], db[1],
                                        db[2], db[3], "TERJADWAL", db[8],
                                        Double.parseDouble(db[5].toString()), db[6]
                                    });
                                    syncCount++;
                                }
                                LCount.setText("" + tabMode.getRowCount());
                            });
                            logSync.append("[SYNC] Poli ").append(kdPoliBpjs)
                                   .append(" berhasil sinkron ").append(allJadwal.size())
                                   .append(" jadwal.\n");
                        } else {
                            logSync.append("[LIBUR] Poli ").append(kdPoliBpjs)
                                   .append(" tidak ada jadwal dalam 3 minggu ke depan.\n");
                            publish("[LIBUR]" + kdPoliBpjs + "|" + nmPoli);
                        }
                    }
                } finally {
                    executor.shutdown();
                    try {
                        if (!executor.awaitTermination(30, TimeUnit.SECONDS))
                            executor.shutdownNow();
                    } catch (InterruptedException ie) {
                        executor.shutdownNow();
                        Thread.currentThread().interrupt();
                    }
                }

                // ── 4. Validasi ulang poli yang masih kosong ─────────────────────
                try (PreparedStatement psVal = koneksi.prepareStatement(
                        "SELECT m.kd_poli_bpjs, p.nm_poli " +
                        "FROM maping_poli_bpjs m " +
                        "LEFT JOIN poliklinik p ON p.kd_poli = m.kd_poli_rs " +
                        "WHERE NOT EXISTS (" +
                        "  SELECT 1 FROM jadwal j " +
                        "  WHERE j.kd_poli_bpjs = m.kd_poli_bpjs" +
                        "  AND j.kd_poli_bpjs IS NOT NULL " +
                        "  AND j.kd_poli_bpjs <> ''" +
                        ")")) {

                    try (ResultSet rsVal = psVal.executeQuery()) {
                        while (rsVal.next()) {
                            String kdMissing = rsVal.getString("kd_poli_bpjs");
                            String nmMissing = rsVal.getString("nm_poli") != null
                                               ? rsVal.getString("nm_poli") : kdMissing;

                            if (HARDCODE_MAP.containsKey(kdMissing)) continue;

                            logSync.append("[VALIDASI-KOSONG] kd_poli_bpjs=").append(kdMissing)
                                   .append(" (").append(nmMissing).append(") tidak ada jadwal.\n");

                            String[] poliLokal = resolvePoliLokal(kdMissing);
                            if (poliLokal == null) {
                                logSync.append("[SKIP-REVAL] Tidak bisa resolve poli: ")
                                       .append(kdMissing).append("\n");
                                publish("[LIBUR]" + kdMissing + "|" + nmMissing);
                                continue;
                            }

                            final ExecutorService reExec = Executors.newSingleThreadExecutor();
                            List<Object[]> dataReval;
                            try {
                                dataReval = syncOnePoli(reExec, kdMissing, poliLokal[0], poliLokal[1]);
                            } finally {
                                reExec.shutdown();
                                try {
                                    if (!reExec.awaitTermination(30, TimeUnit.SECONDS))
                                        reExec.shutdownNow();
                                } catch (InterruptedException ie) {
                                    reExec.shutdownNow();
                                    Thread.currentThread().interrupt();
                                }
                            }

                            if (dataReval.isEmpty()) {
                                logSync.append("[LIBUR] Poli ").append(kdMissing)
                                       .append(" (").append(nmMissing)
                                       .append(") tetap tidak ada jadwal setelah re-check 3 minggu.\n");
                                publish("[LIBUR]" + kdMissing + "|" + nmMissing);
                            } else {
                                for (Object[] db : dataReval) {
                                    Sequel.menyimpantf("jadwal",
                                        "'" + db[0] + "','" + db[1] + "','" +
                                              db[2] + "','" + db[3] + "','TERJADWAL','" +
                                              db[4] + "','" + db[5] + "','" +
                                              db[6] + "'",
                                        "Jadwal");
                                }
                                final List<Object[]> dfReval = new ArrayList<>(dataReval);
                                SwingUtilities.invokeLater(() -> {
                                    for (Object[] db : dfReval) {
                                        tabMode.addRow(new Object[]{
                                            false, db[0], db[7], db[1],
                                            db[2], db[3], "TERJADWAL", db[8],
                                            Double.parseDouble(db[5].toString()), db[6]
                                        });
                                        syncCount++;
                                    }
                                    LCount.setText("" + tabMode.getRowCount());
                                });
                                logSync.append("[RECOVER] Poli ").append(kdMissing)
                                       .append(" berhasil di-recover: ")
                                       .append(dataReval.size()).append(" jadwal.\n");
                            }
                        }
                    }
                } catch (Exception exVal) {
                    logSync.append("[ERROR-VALIDASI] ").append(exVal.getMessage()).append("\n");
                }

                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) {
                    if (msg.equals("__EMPTY__")) {
                        JOptionPane.showMessageDialog(null,
                            "Tidak ada data poli di mapping untuk disync.",
                            "Info", JOptionPane.INFORMATION_MESSAGE);
                    } else if (msg.startsWith("[LIBUR]")) {
                        liburList.add(msg.substring(7));
                    }
                }
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                BtnSyncHfis.setEnabled(true);

                StringBuilder summary = new StringBuilder();
                summary.append("Sync selesai: ").append(syncCount)
                       .append(" jadwal tersync (7 hari)");
                if (errorCount > 0)
                    summary.append(", ").append(errorCount).append(" error");
                summary.append(".");

                if (!liburList.isEmpty()) {
                    summary.append("\n\nPoli tanpa jadwal aktif (libur / tidak ada jadwal 3 minggu ke depan):");
                    for (String p : liburList)
                        summary.append("\n  \u2022 ").append(p.replace("|", " \u2014 "));
                }

                JOptionPane.showMessageDialog(null,
                    summary.toString(),
                    liburList.isEmpty() ? "Sync Berhasil" : "Sync Selesai dengan Peringatan",
                    liburList.isEmpty()
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);
            }
        };

        worker.execute();
    }//GEN-LAST:event_BtnSyncHfisActionPerformed

    private void ckbHariIniActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ckbHariIniActionPerformed
        runBackground(() -> tampil());
    }//GEN-LAST:event_ckbHariIniActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgJadwal dialog = new DlgJadwal(new javax.swing.JFrame(), true);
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
    private widget.Button BtnCariPoliBpjs;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPoli;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.Button BtnSyncHfis;
    private widget.TextBox KdPoli;
    private widget.TextBox KdPoliBpjs;
    private widget.TextBox Kuota;
    private widget.Label LCount;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.TextBox TPoli;
    private widget.Button btnDokter;
    private widget.CekBox ckbHariIni;
    private widget.ComboBox cmbDtk1;
    private widget.ComboBox cmbDtk2;
    private widget.ComboBox cmbHari;
    private widget.ComboBox cmbJam1;
    private widget.ComboBox cmbJam2;
    private widget.ComboBox cmbMnt1;
    private widget.ComboBox cmbMnt2;
    private widget.ComboBox cmbStatus;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel3;
    private widget.Label jLabel4;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private widget.TextBox kddokter;
    private widget.TextBox nmdokter;
    private widget.PanelBiasa panelBiasa1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbJadwal;
    // End of variables declaration//GEN-END:variables

    // ── Getter untuk DlgReg mengambil data baris yang dipilih ────────────────────
    public JTable getTabJadwal() {
        return tbJadwal;
    }
    
    private void tampil() {
        Valid.tabelKosong(tabMode);

        // ── Tentukan filter hari ──────────────────────────────────────────────────
        String filterHari = "";
        if (ckbHariIni.isSelected()) {
            LocalDate today = LocalDate.now();
            switch (today.getDayOfWeek()) {
                case MONDAY:    filterHari = "SENIN";   break;
                case TUESDAY:   filterHari = "SELASA";  break;
                case WEDNESDAY: filterHari = "RABU";    break;
                case THURSDAY:  filterHari = "KAMIS";   break;
                case FRIDAY:    filterHari = "JUMAT";   break;
                case SATURDAY:  filterHari = "SABTU";   break;
                case SUNDAY:    filterHari = "AKHAD";   break;
                default:        filterHari = "";        break;
            }
        }

        try {
            String cari = "%" + TCari.getText().trim() + "%";
            String sql =
                "SELECT jadwal.kd_dokter, dokter.nm_dokter, jadwal.hari_kerja, " +
                "jadwal.jam_mulai, jadwal.jam_selesai, jadwal.status, poliklinik.nm_poli, " +
                "jadwal.kuota, jadwal.kd_poli_bpjs " +
                "FROM jadwal " +
                "INNER JOIN poliklinik ON jadwal.kd_poli = poliklinik.kd_poli " +
                "INNER JOIN dokter     ON jadwal.kd_dokter = dokter.kd_dokter " +
                "WHERE (jadwal.kd_dokter   LIKE ? " +
                "OR     dokter.nm_dokter   LIKE ? " +
                "OR     jadwal.hari_kerja  LIKE ? " +
                "OR     poliklinik.nm_poli LIKE ?) ";

            // ★ Tambah filter hari jika checkbox tercentang
            if (!filterHari.isEmpty()) {
                sql += "AND jadwal.hari_kerja = ? ";
            }
            sql += "ORDER BY jadwal.kd_dokter";

            ps = koneksi.prepareStatement(sql);
            ps.setString(1, cari);
            ps.setString(2, cari);
            ps.setString(3, cari);
            ps.setString(4, cari);
            if (!filterHari.isEmpty()) {
                ps.setString(5, filterHari);
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                tabMode.addRow(new Object[]{
                    false,
                    rs.getString("kd_dokter"),
                    rs.getString("nm_dokter"),
                    rs.getString("hari_kerja"),
                    rs.getString("jam_mulai"),
                    rs.getString("jam_selesai"),
                    rs.getString("status"),
                    rs.getString("nm_poli"),
                    rs.getDouble("kuota"),
                    rs.getString("kd_poli_bpjs")
                });
            }
        } catch (Exception e) {
            System.out.println("Notif tampil: " + e);
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (ps != null) ps.close(); } catch (Exception e) {}
        }

        SwingUtilities.invokeLater(() -> LCount.setText("" + tabMode.getRowCount()));
    }


    public void emptTeks() {
        kddokter.setText("");
        nmdokter.setText("");
        KdPoli.setText("");
        TPoli.setText("");
        KdPoliBpjs.setText("");        
        Kuota.setText("0");
        cmbHari.setSelectedItem("SENIN");
        cmbStatus.setSelectedItem("TERJADWAL");
        cmbJam1.setSelectedItem("00");
        cmbJam2.setSelectedItem("00");
        cmbMnt1.setSelectedItem("00");
        cmbMnt2.setSelectedItem("00");
        cmbDtk1.setSelectedItem("00");
        cmbDtk2.setSelectedItem("00");
        
        ckbHariIni.setSelected(true);

        kddokter.requestFocus();
    }

    private void getData() {
        int row=tbJadwal.getSelectedRow();
        if(row!= -1){
            kddokter.setText(tabMode.getValueAt(row,1).toString());
            nmdokter.setText(tabMode.getValueAt(row,2).toString());
            cmbHari.setSelectedItem(tabMode.getValueAt(row,3).toString());
            cmbJam1.setSelectedItem(tabMode.getValueAt(row,4).toString().substring(0,2));
            cmbMnt1.setSelectedItem(tabMode.getValueAt(row,4).toString().substring(3,5));
            cmbDtk1.setSelectedItem(tabMode.getValueAt(row,4).toString().substring(6,8));
            cmbJam2.setSelectedItem(tabMode.getValueAt(row,5).toString().substring(0,2));
            cmbMnt2.setSelectedItem(tabMode.getValueAt(row,5).toString().substring(3,5));
            cmbDtk2.setSelectedItem(tabMode.getValueAt(row,5).toString().substring(6,8));
            cmbStatus.setSelectedItem(tabMode.getValueAt(row,6) != null
                               ? tabMode.getValueAt(row,6).toString() : "TERJADWAL");
            TPoli.setText(tabMode.getValueAt(row,7).toString());
            Kuota.setText(Valid.SetAngka(Double.parseDouble(tabMode.getValueAt(row,8).toString())));
            KdPoliBpjs.setText(tabMode.getValueAt(row,9) != null
                               ? tabMode.getValueAt(row,9).toString() : "");
            Sequel.cariIsi("select poliklinik.kd_poli from poliklinik where poliklinik.nm_poli='"+tabMode.getValueAt(row,7).toString()+"'",KdPoli);
        }
    }
    
    // ── Helper: format jam BPJS "HH:mm" → "HH:mm:ss" ────────────────────────────
    private String formatJamBpjs(String jam) {
        if (jam == null || jam.isEmpty()) return "";
        String[] parts = jam.split(":");
        if (parts.length == 2) {
            return parts[0] + ":" + parts[1] + ":00";  // "14:00" → "14:00:00"
        } else if (parts.length == 3) {
            return jam;                                  // sudah "14:00:00"
        }
        return jam;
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
