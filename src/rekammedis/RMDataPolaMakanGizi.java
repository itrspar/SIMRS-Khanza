/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/*
 * DlgRujuk.java
 *
 * Created on 31 Mei 10, 20:19:56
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
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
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
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPetugas;


/**
 *
 * @author perpustakaan
 */
public final class RMDataPolaMakanGizi extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0,umur=0;    
    private String finger="";
    private DlgCariPetugas petugas;
    private String alergi_telur, alergi_susu_sapi, alergi_kacang, alergi_gluten, alergi_udang, alergi_ikan, alergi_hazelnut,sttsumur="";
    private String TANGGALMUNDUR="yes";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMDataPolaMakanGizi(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        
        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat", "No.RM", "Nama Pasien", "J.K.", "Tgl.Lahir", "Tgl.Asuhan", "BB(Kg)", "TB(Cm)", "IMT(Kg/m2)", 
            "Status Gizi","Aktivitas","Diagnosis Gizi","Pengobatan","Hasil Lab","Diet",
            "Telur", "Susu Sapi", "Kacang", "Gluten", "Udang", "Ikan", "Hazelnut","Keterangan",
            "Beras", "Jagung", "Mie", "Roti", "Biskuit", "Kentang", "Singkong", "Ubi", "Tempe", "Tahu", "Oncom", "Kacang Kering", 
            "Ayam", "Daging", "Daging Diawet", "Hati", "Telur", "Ikan Basah", "Ikan Kering", "Udang Basah", "Sayuran Hijau", "Sayuran Kacang",
            "Tomat", "Sayuran Lain", "Pisang", "Pepaya", "Jeruk", "Buah Segar", "Buah Diawet", "Susu Segar", "Susu Manis", "Susu Tak Manis", 
            "Susu Whole", "Susu Skim", "Keju", "Minyak", "Kelapa", "Margarin", "Teh", "Kopi", "Sirup", "Minuman Botol", "Minuman Alkohol", 
            "NIP","Nama Petugas"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

       for (int i = 0; i < 68; i++) { // Perbaiki jumlah kolom menjadi 68
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(105); // No.Rawat
            } else if (i == 1) {
                column.setPreferredWidth(65); // No.RM
            } else if (i == 2) {
                column.setPreferredWidth(150); // Nama Pasien
            } else if (i == 3) {
                column.setPreferredWidth(25); // J.K.
            } else if (i == 4) {
                column.setPreferredWidth(65); // Tgl.Lahir
            } else if (i == 5) {
                column.setPreferredWidth(65); // Tgl.Asuhan
            } else if (i == 6) {
                column.setPreferredWidth(41); // BB(Kg)
            } else if (i == 7) {
                column.setPreferredWidth(44); // TB(Cm)
            } else if (i == 8) {
                column.setPreferredWidth(65); // IMT(Kg/m2)
            } else if (i == 9) {
                column.setPreferredWidth(80); // Status Gizi
            } else if (i == 10) {
                column.setPreferredWidth(80); // Aktivitas
            } else if (i == 11) {
                column.setPreferredWidth(150); // Diagnosis Gizi
            } else if (i == 12) {
                column.setPreferredWidth(150); // Pengobatan
            } else if (i == 13) {
                column.setPreferredWidth(100); // Hasil Lab
            } else if (i == 14) {
                column.setPreferredWidth(100); // Diet
            } else if (i >= 15 && i <= 22) {
                column.setPreferredWidth(50); // Telur - Hazelnut
            } else if (i == 23) {
                column.setPreferredWidth(200); // Keterangan
            } else if (i >= 24 && i <= 45) {
                column.setPreferredWidth(60); // Pola makan (Beras - Udang Basah)
            } else if (i >= 46 && i <= 67) { // Pola makan hingga kolom terakhir (Sayuran Hijau - Nama Petugas)
                column.setPreferredWidth(70); 
            }
        }


        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        BB.setDocument(new batasInput((byte)5).getOnlyAngka(BB));
        TB.setDocument(new batasInput((byte)5).getOnlyAngka(TB));
        IMT.setDocument(new batasInput((byte)5).getKata(IMT));
        
        Aktivitas.setDocument(new batasInput((int)1000).getKata(Aktivitas));
        Pengobatan.setDocument(new batasInput((int)1000).getKata(Pengobatan));
        Diet.setDocument(new batasInput((int)150).getKata(Diet));
        StatusGizi.setDocument(new batasInput((int)150).getKata(StatusGizi));
        DiagnosisGizi.setDocument(new batasInput((int)1000).getKata(DiagnosisGizi));
        HasilLab.setDocument(new batasInput((int)1000).getKata(HasilLab));
        Keterangan.setDocument(new batasInput((int)1000).getKata(Keterangan));
        
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
        
        BB.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            @Override
            public void insertUpdate(DocumentEvent e) {
                isBMI();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                isBMI();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                isBMI();
            }
        });
        
        TB.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            @Override
            public void insertUpdate(DocumentEvent e) {
                isBMI();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                isBMI();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                isBMI();
            }
        });
        
        ChkInput.setSelected(false);
        isForm();
      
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
        MnAsuhanGizi = new javax.swing.JMenuItem();
        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        buttonGroup3 = new javax.swing.ButtonGroup();
        buttonGroup4 = new javax.swing.ButtonGroup();
        buttonGroup5 = new javax.swing.ButtonGroup();
        buttonGroup6 = new javax.swing.ButtonGroup();
        buttonGroup7 = new javax.swing.ButtonGroup();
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
        TNoRw = new widget.TextBox();
        TPasien = new widget.TextBox();
        TNoRM = new widget.TextBox();
        jLabel5 = new widget.Label();
        label14 = new widget.Label();
        NIP = new widget.TextBox();
        NamaPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jLabel9 = new widget.Label();
        Jk = new widget.TextBox();
        jLabel10 = new widget.Label();
        DiagnosaMasukRanap = new widget.TextBox();
        label11 = new widget.Label();
        TglAsuhan = new widget.Tanggal();
        jLabel11 = new widget.Label();
        jLabel12 = new widget.Label();
        BB = new widget.TextBox();
        jLabel13 = new widget.Label();
        TB = new widget.TextBox();
        jLabel15 = new widget.Label();
        jLabel16 = new widget.Label();
        IMT = new widget.TextBox();
        jLabel17 = new widget.Label();
        jLabel24 = new widget.Label();
        jLabel36 = new widget.Label();
        jLabel37 = new widget.Label();
        StatusGizi = new widget.TextBox();
        jLabel38 = new widget.Label();
        jLabel40 = new widget.Label();
        jLabel41 = new widget.Label();
        jLabel42 = new widget.Label();
        jLabel39 = new widget.Label();
        jLabel43 = new widget.Label();
        jLabel44 = new widget.Label();
        TelurYa = new widget.RadioButton();
        TelurTidak = new widget.RadioButton();
        SusuTidak = new widget.RadioButton();
        SusuYa = new widget.RadioButton();
        jLabel45 = new widget.Label();
        jLabel46 = new widget.Label();
        KacangYa = new widget.RadioButton();
        KacangTidak = new widget.RadioButton();
        jLabel47 = new widget.Label();
        GlutenYa = new widget.RadioButton();
        GlutenTidak = new widget.RadioButton();
        jLabel48 = new widget.Label();
        UdangYa = new widget.RadioButton();
        UdangTidak = new widget.RadioButton();
        jLabel49 = new widget.Label();
        IkanYa = new widget.RadioButton();
        IkanTidak = new widget.RadioButton();
        HazelnutYa = new widget.RadioButton();
        HazelnutTidak = new widget.RadioButton();
        jLabel51 = new widget.Label();
        jLabel50 = new widget.Label();
        Diet = new widget.TextBox();
        scrollPane1 = new widget.ScrollPane();
        Pengobatan = new widget.TextArea();
        scrollPane2 = new widget.ScrollPane();
        Aktivitas = new widget.TextArea();
        scrollPane3 = new widget.ScrollPane();
        Keterangan = new widget.TextArea();
        scrollPane4 = new widget.ScrollPane();
        HasilLab = new widget.TextArea();
        scrollPane5 = new widget.ScrollPane();
        DiagnosisGizi = new widget.TextArea();
        SayuranKacang = new widget.ComboBox();
        label1 = new widget.Label();
        label2 = new widget.Label();
        label3 = new widget.Label();
        label4 = new widget.Label();
        label5 = new widget.Label();
        label6 = new widget.Label();
        label7 = new widget.Label();
        label8 = new widget.Label();
        label9 = new widget.Label();
        label10 = new widget.Label();
        label12 = new widget.Label();
        label13 = new widget.Label();
        label15 = new widget.Label();
        label16 = new widget.Label();
        label17 = new widget.Label();
        label18 = new widget.Label();
        label19 = new widget.Label();
        label20 = new widget.Label();
        label21 = new widget.Label();
        label22 = new widget.Label();
        label23 = new widget.Label();
        label24 = new widget.Label();
        label25 = new widget.Label();
        Beras = new widget.ComboBox();
        Jagung = new widget.ComboBox();
        Mie = new widget.ComboBox();
        Roti = new widget.ComboBox();
        Biskuit = new widget.ComboBox();
        Kentang = new widget.ComboBox();
        Singkong = new widget.ComboBox();
        Ubi = new widget.ComboBox();
        Tempe = new widget.ComboBox();
        Tahu = new widget.ComboBox();
        Oncom = new widget.ComboBox();
        KacangKering = new widget.ComboBox();
        Ayam = new widget.ComboBox();
        Daging = new widget.ComboBox();
        DagingDiawet = new widget.ComboBox();
        Hati = new widget.ComboBox();
        Telur = new widget.ComboBox();
        IkanBasah = new widget.ComboBox();
        IkanKering = new widget.ComboBox();
        UdangBasah = new widget.ComboBox();
        SayuranHijau = new widget.ComboBox();
        label27 = new widget.Label();
        label28 = new widget.Label();
        label29 = new widget.Label();
        label30 = new widget.Label();
        label31 = new widget.Label();
        label32 = new widget.Label();
        label33 = new widget.Label();
        label34 = new widget.Label();
        label35 = new widget.Label();
        label36 = new widget.Label();
        label37 = new widget.Label();
        label38 = new widget.Label();
        label39 = new widget.Label();
        label40 = new widget.Label();
        label41 = new widget.Label();
        label42 = new widget.Label();
        label43 = new widget.Label();
        label44 = new widget.Label();
        label45 = new widget.Label();
        label46 = new widget.Label();
        label47 = new widget.Label();
        Tomat = new widget.ComboBox();
        SayuranLain = new widget.ComboBox();
        Pisang = new widget.ComboBox();
        Pepaya = new widget.ComboBox();
        Jeruk = new widget.ComboBox();
        BuahSegar = new widget.ComboBox();
        BuahDiawet = new widget.ComboBox();
        SusuSegar = new widget.ComboBox();
        SusuManis = new widget.ComboBox();
        SusuTakManis = new widget.ComboBox();
        SusuWhole = new widget.ComboBox();
        SusuSkim = new widget.ComboBox();
        Keju = new widget.ComboBox();
        Minyak = new widget.ComboBox();
        Kelapa = new widget.ComboBox();
        Margarin = new widget.ComboBox();
        Teh = new widget.ComboBox();
        Kopi = new widget.ComboBox();
        Sirup = new widget.ComboBox();
        MinumanBotol = new widget.ComboBox();
        MinumanAlkohol = new widget.ComboBox();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnAsuhanGizi.setBackground(new java.awt.Color(255, 255, 254));
        MnAsuhanGizi.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnAsuhanGizi.setForeground(new java.awt.Color(50, 50, 50));
        MnAsuhanGizi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnAsuhanGizi.setText("Laporan Asuhan Gizi Pasien");
        MnAsuhanGizi.setName("MnAsuhanGizi"); // NOI18N
        MnAsuhanGizi.setPreferredSize(new java.awt.Dimension(220, 26));
        MnAsuhanGizi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnAsuhanGiziActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnAsuhanGizi);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Data Asuhan Gizi Pasien ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(452, 200));

        tbObat.setAutoCreateRowSorter(true);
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

        jLabel19.setText("Tgl.Rawat :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(67, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "24-12-2024" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "24-12-2024" }));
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
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 448));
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
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 1000));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setBorder(null);
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 1417));
        FormInput.setLayout(null);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(74, 10, 141, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        FormInput.add(TPasien);
        TPasien.setBounds(331, 10, 280, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        FormInput.add(TNoRM);
        TNoRM.setBounds(217, 10, 112, 23);

        jLabel5.setText("Diagnosa :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(200, 40, 70, 23);

        label14.setText("Petugas :");
        label14.setName("label14"); // NOI18N
        label14.setPreferredSize(new java.awt.Dimension(70, 23));
        FormInput.add(label14);
        label14.setBounds(-10, 1390, 130, 23);

        NIP.setEditable(false);
        NIP.setName("NIP"); // NOI18N
        NIP.setPreferredSize(new java.awt.Dimension(80, 23));
        NIP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NIPKeyPressed(evt);
            }
        });
        FormInput.add(NIP);
        NIP.setBounds(120, 1390, 130, 23);

        NamaPetugas.setEditable(false);
        NamaPetugas.setName("NamaPetugas"); // NOI18N
        NamaPetugas.setPreferredSize(new java.awt.Dimension(207, 23));
        FormInput.add(NamaPetugas);
        NamaPetugas.setBounds(250, 1390, 300, 23);

        btnPetugas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPetugas.setMnemonic('2');
        btnPetugas.setToolTipText("Alt+2");
        btnPetugas.setName("btnPetugas"); // NOI18N
        btnPetugas.setPreferredSize(new java.awt.Dimension(28, 23));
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
        btnPetugas.setBounds(560, 1390, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(625, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(689, 10, 90, 23);

        jLabel9.setText("Aktivitas :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(0, 130, 130, 23);

        Jk.setHighlighter(null);
        Jk.setName("Jk"); // NOI18N
        FormInput.add(Jk);
        Jk.setBounds(74, 40, 100, 23);

        jLabel10.setText("No.Rawat :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(0, 10, 70, 23);

        DiagnosaMasukRanap.setHighlighter(null);
        DiagnosaMasukRanap.setName("DiagnosaMasukRanap"); // NOI18N
        FormInput.add(DiagnosaMasukRanap);
        DiagnosaMasukRanap.setBounds(274, 40, 337, 23);

        label11.setText("Tanggal :");
        label11.setName("label11"); // NOI18N
        label11.setPreferredSize(new java.awt.Dimension(70, 23));
        FormInput.add(label11);
        label11.setBounds(625, 40, 60, 23);

        TglAsuhan.setDisplayFormat("dd-MM-yyyy");
        TglAsuhan.setName("TglAsuhan"); // NOI18N
        TglAsuhan.setPreferredSize(new java.awt.Dimension(95, 23));
        TglAsuhan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TglAsuhanKeyPressed(evt);
            }
        });
        FormInput.add(TglAsuhan);
        TglAsuhan.setBounds(689, 40, 90, 23);

        jLabel11.setText("J.K. :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(0, 40, 70, 23);

        jLabel12.setText("BB :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(0, 90, 160, 23);

        BB.setFocusTraversalPolicyProvider(true);
        BB.setName("BB"); // NOI18N
        BB.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BBKeyPressed(evt);
            }
        });
        FormInput.add(BB);
        BB.setBounds(164, 90, 60, 23);

        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel13.setText("Kg");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(227, 90, 30, 23);

        TB.setFocusTraversalPolicyProvider(true);
        TB.setName("TB"); // NOI18N
        TB.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TBKeyPressed(evt);
            }
        });
        FormInput.add(TB);
        TB.setBounds(290, 90, 60, 23);

        jLabel15.setText("TB :");
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(240, 90, 50, 23);

        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel16.setText("Kg/Cm");
        jLabel16.setName("jLabel16"); // NOI18N
        FormInput.add(jLabel16);
        jLabel16.setBounds(510, 90, 50, 23);

        IMT.setFocusTraversalPolicyProvider(true);
        IMT.setName("IMT"); // NOI18N
        IMT.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                IMTKeyPressed(evt);
            }
        });
        FormInput.add(IMT);
        IMT.setBounds(440, 90, 60, 23);

        jLabel17.setText("IMT :");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(380, 90, 60, 23);

        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel24.setText("Cm");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(360, 90, 30, 23);

        jLabel36.setText("Antropometri :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(0, 70, 130, 23);

        jLabel37.setText("Pengobatan Penting :");
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(0, 290, 130, 23);

        StatusGizi.setFocusTraversalPolicyProvider(true);
        StatusGizi.setName("StatusGizi"); // NOI18N
        StatusGizi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                StatusGiziKeyPressed(evt);
            }
        });
        FormInput.add(StatusGizi);
        StatusGizi.setBounds(640, 90, 220, 23);

        jLabel38.setText("Diet :");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(0, 450, 130, 23);

        jLabel40.setText("Diagnosis Gizi :");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(0, 210, 130, 23);

        jLabel41.setText("Pemeriksaan Lab Penting :");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(0, 370, 130, 23);

        jLabel42.setText("Keterangan Lain :");
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(10, 620, 130, 23);

        jLabel39.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel39.setText("Telur");
        jLabel39.setName("jLabel39"); // NOI18N
        FormInput.add(jLabel39);
        jLabel39.setBounds(160, 520, 170, 23);

        jLabel43.setText("Riwayat Gizi :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(0, 480, 130, 23);

        jLabel44.setText("Status Gizi :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(570, 90, 70, 23);

        buttonGroup1.add(TelurYa);
        TelurYa.setText("Ya");
        TelurYa.setName("TelurYa"); // NOI18N
        TelurYa.setPreferredSize(new java.awt.Dimension(40, 20));
        FormInput.add(TelurYa);
        TelurYa.setBounds(340, 520, 45, 23);

        buttonGroup1.add(TelurTidak);
        TelurTidak.setSelected(true);
        TelurTidak.setText("Tidak");
        TelurTidak.setName("TelurTidak"); // NOI18N
        FormInput.add(TelurTidak);
        TelurTidak.setBounds(390, 520, 60, 23);

        buttonGroup2.add(SusuTidak);
        SusuTidak.setSelected(true);
        SusuTidak.setText("Tidak");
        SusuTidak.setName("SusuTidak"); // NOI18N
        FormInput.add(SusuTidak);
        SusuTidak.setBounds(390, 540, 60, 23);

        buttonGroup2.add(SusuYa);
        SusuYa.setText("Ya");
        SusuYa.setName("SusuYa"); // NOI18N
        SusuYa.setPreferredSize(new java.awt.Dimension(40, 20));
        FormInput.add(SusuYa);
        SusuYa.setBounds(340, 540, 45, 23);

        jLabel45.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel45.setText("Susu sapi dan produk olahannya");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(160, 540, 170, 23);

        jLabel46.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel46.setText("Kacang kedelai / tanah");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(160, 560, 170, 23);

        buttonGroup3.add(KacangYa);
        KacangYa.setText("Ya");
        KacangYa.setName("KacangYa"); // NOI18N
        KacangYa.setPreferredSize(new java.awt.Dimension(40, 20));
        FormInput.add(KacangYa);
        KacangYa.setBounds(340, 560, 45, 23);

        buttonGroup3.add(KacangTidak);
        KacangTidak.setSelected(true);
        KacangTidak.setText("Tidak");
        KacangTidak.setName("KacangTidak"); // NOI18N
        FormInput.add(KacangTidak);
        KacangTidak.setBounds(390, 560, 60, 23);

        jLabel47.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel47.setText("Gluten / gandum");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(160, 580, 170, 23);

        buttonGroup4.add(GlutenYa);
        GlutenYa.setText("Ya");
        GlutenYa.setName("GlutenYa"); // NOI18N
        GlutenYa.setPreferredSize(new java.awt.Dimension(40, 20));
        FormInput.add(GlutenYa);
        GlutenYa.setBounds(340, 580, 45, 23);

        buttonGroup4.add(GlutenTidak);
        GlutenTidak.setSelected(true);
        GlutenTidak.setText("Tidak");
        GlutenTidak.setName("GlutenTidak"); // NOI18N
        FormInput.add(GlutenTidak);
        GlutenTidak.setBounds(390, 580, 60, 23);

        jLabel48.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel48.setText("Udang");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(540, 520, 100, 23);

        buttonGroup5.add(UdangYa);
        UdangYa.setText("Ya");
        UdangYa.setName("UdangYa"); // NOI18N
        UdangYa.setPreferredSize(new java.awt.Dimension(40, 20));
        FormInput.add(UdangYa);
        UdangYa.setBounds(650, 520, 45, 23);

        buttonGroup5.add(UdangTidak);
        UdangTidak.setSelected(true);
        UdangTidak.setText("Tidak");
        UdangTidak.setName("UdangTidak"); // NOI18N
        FormInput.add(UdangTidak);
        UdangTidak.setBounds(700, 520, 60, 23);

        jLabel49.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel49.setText("Ikan");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(540, 540, 100, 23);

        buttonGroup6.add(IkanYa);
        IkanYa.setText("Ya");
        IkanYa.setName("IkanYa"); // NOI18N
        IkanYa.setPreferredSize(new java.awt.Dimension(40, 20));
        FormInput.add(IkanYa);
        IkanYa.setBounds(650, 540, 45, 23);

        buttonGroup6.add(IkanTidak);
        IkanTidak.setSelected(true);
        IkanTidak.setText("Tidak");
        IkanTidak.setName("IkanTidak"); // NOI18N
        FormInput.add(IkanTidak);
        IkanTidak.setBounds(700, 540, 60, 23);

        buttonGroup7.add(HazelnutYa);
        HazelnutYa.setText("Ya");
        HazelnutYa.setName("HazelnutYa"); // NOI18N
        HazelnutYa.setPreferredSize(new java.awt.Dimension(40, 20));
        FormInput.add(HazelnutYa);
        HazelnutYa.setBounds(650, 560, 45, 23);

        buttonGroup7.add(HazelnutTidak);
        HazelnutTidak.setSelected(true);
        HazelnutTidak.setText("Tidak");
        HazelnutTidak.setName("HazelnutTidak"); // NOI18N
        FormInput.add(HazelnutTidak);
        HazelnutTidak.setBounds(700, 560, 60, 23);

        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel51.setText("Hazelnut / almont");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(540, 560, 100, 23);

        jLabel50.setText("Alergi Makanan :");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(0, 500, 160, 23);

        Diet.setFocusTraversalPolicyProvider(true);
        Diet.setName("Diet"); // NOI18N
        Diet.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DietKeyPressed(evt);
            }
        });
        FormInput.add(Diet);
        Diet.setBounds(130, 450, 645, 23);

        scrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane1.setName("scrollPane1"); // NOI18N

        Pengobatan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Pengobatan.setColumns(20);
        Pengobatan.setRows(5);
        Pengobatan.setName("Pengobatan"); // NOI18N
        Pengobatan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PengobatanKeyPressed(evt);
            }
        });
        scrollPane1.setViewportView(Pengobatan);

        FormInput.add(scrollPane1);
        scrollPane1.setBounds(130, 290, 645, 63);

        scrollPane2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane2.setName("scrollPane2"); // NOI18N

        Aktivitas.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Aktivitas.setColumns(20);
        Aktivitas.setRows(5);
        Aktivitas.setName("Aktivitas"); // NOI18N
        Aktivitas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AktivitasKeyPressed(evt);
            }
        });
        scrollPane2.setViewportView(Aktivitas);

        FormInput.add(scrollPane2);
        scrollPane2.setBounds(130, 130, 645, 63);

        scrollPane3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane3.setName("scrollPane3"); // NOI18N

        Keterangan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Keterangan.setColumns(20);
        Keterangan.setRows(5);
        Keterangan.setName("Keterangan"); // NOI18N
        Keterangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganKeyPressed(evt);
            }
        });
        scrollPane3.setViewportView(Keterangan);

        FormInput.add(scrollPane3);
        scrollPane3.setBounds(140, 620, 645, 63);

        scrollPane4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane4.setName("scrollPane4"); // NOI18N

        HasilLab.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        HasilLab.setColumns(20);
        HasilLab.setRows(5);
        HasilLab.setName("HasilLab"); // NOI18N
        HasilLab.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HasilLabKeyPressed(evt);
            }
        });
        scrollPane4.setViewportView(HasilLab);

        FormInput.add(scrollPane4);
        scrollPane4.setBounds(130, 370, 645, 63);

        scrollPane5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane5.setName("scrollPane5"); // NOI18N

        DiagnosisGizi.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        DiagnosisGizi.setColumns(20);
        DiagnosisGizi.setRows(5);
        DiagnosisGizi.setName("DiagnosisGizi"); // NOI18N
        DiagnosisGizi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosisGiziKeyPressed(evt);
            }
        });
        scrollPane5.setViewportView(DiagnosisGizi);

        FormInput.add(scrollPane5);
        scrollPane5.setBounds(130, 210, 645, 63);

        SayuranKacang.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SayuranKacang.setName("SayuranKacang"); // NOI18N
        FormInput.add(SayuranKacang);
        SayuranKacang.setBounds(230, 1350, 220, 22);

        label1.setText("Sayuran Kacang - Kacangan :");
        label1.setName("label1"); // NOI18N
        FormInput.add(label1);
        label1.setBounds(10, 1350, 210, 16);

        label2.setText("POLA MAKAN :");
        label2.setName("label2"); // NOI18N
        FormInput.add(label2);
        label2.setBounds(20, 700, 120, 16);

        label3.setText("Beras :");
        label3.setName("label3"); // NOI18N
        FormInput.add(label3);
        label3.setBounds(90, 720, 130, 16);

        label4.setText("Jagung :");
        label4.setName("label4"); // NOI18N
        FormInput.add(label4);
        label4.setBounds(90, 750, 130, 16);

        label5.setText("Mie :");
        label5.setName("label5"); // NOI18N
        FormInput.add(label5);
        label5.setBounds(90, 780, 130, 16);

        label6.setText("Roti :");
        label6.setName("label6"); // NOI18N
        FormInput.add(label6);
        label6.setBounds(90, 810, 130, 16);

        label7.setText("Biskuit / Kue :");
        label7.setName("label7"); // NOI18N
        FormInput.add(label7);
        label7.setBounds(90, 840, 130, 16);

        label8.setText("Kentang :");
        label8.setName("label8"); // NOI18N
        FormInput.add(label8);
        label8.setBounds(90, 870, 130, 16);

        label9.setText("Singkong :");
        label9.setName("label9"); // NOI18N
        FormInput.add(label9);
        label9.setBounds(90, 900, 130, 16);

        label10.setText("Ubi Rambat :");
        label10.setName("label10"); // NOI18N
        FormInput.add(label10);
        label10.setBounds(90, 930, 130, 16);

        label12.setText("Tempe :");
        label12.setName("label12"); // NOI18N
        FormInput.add(label12);
        label12.setBounds(90, 960, 130, 16);

        label13.setText("Tahu :");
        label13.setName("label13"); // NOI18N
        FormInput.add(label13);
        label13.setBounds(90, 990, 130, 16);

        label15.setText("Oncom :");
        label15.setName("label15"); // NOI18N
        FormInput.add(label15);
        label15.setBounds(90, 1020, 130, 16);

        label16.setText("Kacang Kering :");
        label16.setName("label16"); // NOI18N
        FormInput.add(label16);
        label16.setBounds(90, 1050, 130, 16);

        label17.setText("Ayam :");
        label17.setName("label17"); // NOI18N
        FormInput.add(label17);
        label17.setBounds(90, 1080, 130, 16);

        label18.setText("Daging :");
        label18.setName("label18"); // NOI18N
        FormInput.add(label18);
        label18.setBounds(90, 1110, 130, 16);

        label19.setText("Daging Diawet :");
        label19.setName("label19"); // NOI18N
        FormInput.add(label19);
        label19.setBounds(90, 1140, 130, 16);

        label20.setText("Hati / Limpa / Otak / Usus / Paru - Paru :");
        label20.setName("label20"); // NOI18N
        FormInput.add(label20);
        label20.setBounds(10, 1170, 210, 16);

        label21.setText("Telur Ayam / Bebek :");
        label21.setName("label21"); // NOI18N
        FormInput.add(label21);
        label21.setBounds(10, 1200, 210, 16);

        label22.setText("Ikan Basah :");
        label22.setName("label22"); // NOI18N
        FormInput.add(label22);
        label22.setBounds(10, 1230, 210, 16);

        label23.setText("Ikan Kering :");
        label23.setName("label23"); // NOI18N
        FormInput.add(label23);
        label23.setBounds(10, 1260, 210, 16);

        label24.setText("Udang Basah :");
        label24.setName("label24"); // NOI18N
        FormInput.add(label24);
        label24.setBounds(10, 1290, 210, 16);

        label25.setText("Sayuran Hijau Daun :");
        label25.setName("label25"); // NOI18N
        FormInput.add(label25);
        label25.setBounds(10, 1320, 210, 16);

        Beras.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Beras.setName("Beras"); // NOI18N
        FormInput.add(Beras);
        Beras.setBounds(230, 720, 220, 22);

        Jagung.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Jagung.setName("Jagung"); // NOI18N
        FormInput.add(Jagung);
        Jagung.setBounds(230, 750, 220, 22);

        Mie.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Mie.setName("Mie"); // NOI18N
        FormInput.add(Mie);
        Mie.setBounds(230, 780, 220, 22);

        Roti.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Roti.setName("Roti"); // NOI18N
        FormInput.add(Roti);
        Roti.setBounds(230, 810, 220, 22);

        Biskuit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Biskuit.setName("Biskuit"); // NOI18N
        FormInput.add(Biskuit);
        Biskuit.setBounds(230, 840, 220, 22);

        Kentang.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Kentang.setName("Kentang"); // NOI18N
        FormInput.add(Kentang);
        Kentang.setBounds(230, 870, 220, 22);

        Singkong.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Singkong.setName("Singkong"); // NOI18N
        FormInput.add(Singkong);
        Singkong.setBounds(230, 900, 220, 22);

        Ubi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Ubi.setName("Ubi"); // NOI18N
        FormInput.add(Ubi);
        Ubi.setBounds(230, 930, 220, 22);

        Tempe.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Tempe.setName("Tempe"); // NOI18N
        FormInput.add(Tempe);
        Tempe.setBounds(230, 960, 220, 22);

        Tahu.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Tahu.setName("Tahu"); // NOI18N
        FormInput.add(Tahu);
        Tahu.setBounds(230, 990, 220, 22);

        Oncom.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Oncom.setName("Oncom"); // NOI18N
        FormInput.add(Oncom);
        Oncom.setBounds(230, 1020, 220, 22);

        KacangKering.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        KacangKering.setName("KacangKering"); // NOI18N
        FormInput.add(KacangKering);
        KacangKering.setBounds(230, 1050, 220, 22);

        Ayam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Ayam.setName("Ayam"); // NOI18N
        FormInput.add(Ayam);
        Ayam.setBounds(230, 1080, 220, 22);

        Daging.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Daging.setName("Daging"); // NOI18N
        FormInput.add(Daging);
        Daging.setBounds(230, 1110, 220, 22);

        DagingDiawet.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        DagingDiawet.setName("DagingDiawet"); // NOI18N
        FormInput.add(DagingDiawet);
        DagingDiawet.setBounds(230, 1140, 220, 22);

        Hati.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Hati.setName("Hati"); // NOI18N
        FormInput.add(Hati);
        Hati.setBounds(230, 1170, 220, 22);

        Telur.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Telur.setName("Telur"); // NOI18N
        FormInput.add(Telur);
        Telur.setBounds(230, 1200, 220, 22);

        IkanBasah.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        IkanBasah.setName("IkanBasah"); // NOI18N
        FormInput.add(IkanBasah);
        IkanBasah.setBounds(230, 1230, 220, 22);

        IkanKering.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        IkanKering.setName("IkanKering"); // NOI18N
        FormInput.add(IkanKering);
        IkanKering.setBounds(230, 1260, 220, 22);

        UdangBasah.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        UdangBasah.setName("UdangBasah"); // NOI18N
        FormInput.add(UdangBasah);
        UdangBasah.setBounds(230, 1290, 220, 22);

        SayuranHijau.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SayuranHijau.setName("SayuranHijau"); // NOI18N
        FormInput.add(SayuranHijau);
        SayuranHijau.setBounds(230, 1320, 220, 22);

        label27.setText("Sayuran / Tomat / Wortel :");
        label27.setName("label27"); // NOI18N
        FormInput.add(label27);
        label27.setBounds(540, 720, 130, 16);

        label28.setText("Sayuran Lain :");
        label28.setName("label28"); // NOI18N
        FormInput.add(label28);
        label28.setBounds(540, 750, 130, 16);

        label29.setText("Pisang :");
        label29.setName("label29"); // NOI18N
        FormInput.add(label29);
        label29.setBounds(540, 780, 130, 16);

        label30.setText("Pepaya :");
        label30.setName("label30"); // NOI18N
        FormInput.add(label30);
        label30.setBounds(540, 810, 130, 16);

        label31.setText("Jeruk :");
        label31.setName("label31"); // NOI18N
        FormInput.add(label31);
        label31.setBounds(540, 840, 130, 16);

        label32.setText("Buah Segar Lain :");
        label32.setName("label32"); // NOI18N
        FormInput.add(label32);
        label32.setBounds(540, 870, 130, 16);

        label33.setText("Buah Diawet :");
        label33.setName("label33"); // NOI18N
        FormInput.add(label33);
        label33.setBounds(540, 900, 130, 16);

        label34.setText("Susu Segar :");
        label34.setName("label34"); // NOI18N
        FormInput.add(label34);
        label34.setBounds(540, 930, 130, 16);

        label35.setText("Susu Kental Manis :");
        label35.setName("label35"); // NOI18N
        FormInput.add(label35);
        label35.setBounds(540, 960, 130, 16);

        label36.setText("Susu Kental Tak Manis :");
        label36.setName("label36"); // NOI18N
        FormInput.add(label36);
        label36.setBounds(540, 990, 130, 16);

        label37.setText("Susu Tepung Whole :");
        label37.setName("label37"); // NOI18N
        FormInput.add(label37);
        label37.setBounds(540, 1020, 130, 16);

        label38.setText("Susu Tepung Skim :");
        label38.setName("label38"); // NOI18N
        FormInput.add(label38);
        label38.setBounds(540, 1050, 130, 16);

        label39.setText("Keju :");
        label39.setName("label39"); // NOI18N
        FormInput.add(label39);
        label39.setBounds(540, 1080, 130, 16);

        label40.setText("Minyak / Goreng-gorengan :");
        label40.setName("label40"); // NOI18N
        FormInput.add(label40);
        label40.setBounds(520, 1110, 150, 16);

        label41.setText("Kelapa / Santan :");
        label41.setName("label41"); // NOI18N
        FormInput.add(label41);
        label41.setBounds(540, 1140, 130, 16);

        label42.setText("Margarin / Mentega :");
        label42.setName("label42"); // NOI18N
        FormInput.add(label42);
        label42.setBounds(460, 1170, 210, 16);

        label43.setText("Teh Manis :");
        label43.setName("label43"); // NOI18N
        FormInput.add(label43);
        label43.setBounds(460, 1200, 210, 16);

        label44.setText("Kopi Manis :");
        label44.setName("label44"); // NOI18N
        FormInput.add(label44);
        label44.setBounds(460, 1230, 210, 16);

        label45.setText("Sirup :");
        label45.setName("label45"); // NOI18N
        FormInput.add(label45);
        label45.setBounds(460, 1260, 210, 16);

        label46.setText("Minuman Botol Ringan :");
        label46.setName("label46"); // NOI18N
        FormInput.add(label46);
        label46.setBounds(460, 1290, 210, 16);

        label47.setText("Minuman Alkohol :");
        label47.setName("label47"); // NOI18N
        FormInput.add(label47);
        label47.setBounds(460, 1320, 210, 16);

        Tomat.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Tomat.setName("Tomat"); // NOI18N
        FormInput.add(Tomat);
        Tomat.setBounds(680, 720, 220, 22);

        SayuranLain.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SayuranLain.setName("SayuranLain"); // NOI18N
        FormInput.add(SayuranLain);
        SayuranLain.setBounds(680, 750, 220, 22);

        Pisang.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Pisang.setName("Pisang"); // NOI18N
        FormInput.add(Pisang);
        Pisang.setBounds(680, 780, 220, 22);

        Pepaya.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Pepaya.setName("Pepaya"); // NOI18N
        FormInput.add(Pepaya);
        Pepaya.setBounds(680, 810, 220, 22);

        Jeruk.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Jeruk.setName("Jeruk"); // NOI18N
        FormInput.add(Jeruk);
        Jeruk.setBounds(680, 840, 220, 22);

        BuahSegar.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        BuahSegar.setName("BuahSegar"); // NOI18N
        FormInput.add(BuahSegar);
        BuahSegar.setBounds(680, 870, 220, 22);

        BuahDiawet.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        BuahDiawet.setName("BuahDiawet"); // NOI18N
        FormInput.add(BuahDiawet);
        BuahDiawet.setBounds(680, 900, 220, 22);

        SusuSegar.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SusuSegar.setName("SusuSegar"); // NOI18N
        FormInput.add(SusuSegar);
        SusuSegar.setBounds(680, 930, 220, 22);

        SusuManis.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SusuManis.setName("SusuManis"); // NOI18N
        FormInput.add(SusuManis);
        SusuManis.setBounds(680, 960, 220, 22);

        SusuTakManis.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SusuTakManis.setName("SusuTakManis"); // NOI18N
        FormInput.add(SusuTakManis);
        SusuTakManis.setBounds(680, 990, 220, 22);

        SusuWhole.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SusuWhole.setName("SusuWhole"); // NOI18N
        FormInput.add(SusuWhole);
        SusuWhole.setBounds(680, 1020, 220, 22);

        SusuSkim.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        SusuSkim.setName("SusuSkim"); // NOI18N
        FormInput.add(SusuSkim);
        SusuSkim.setBounds(680, 1050, 220, 22);

        Keju.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Keju.setName("Keju"); // NOI18N
        FormInput.add(Keju);
        Keju.setBounds(680, 1080, 220, 22);

        Minyak.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Minyak.setName("Minyak"); // NOI18N
        FormInput.add(Minyak);
        Minyak.setBounds(680, 1110, 220, 22);

        Kelapa.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Kelapa.setName("Kelapa"); // NOI18N
        FormInput.add(Kelapa);
        Kelapa.setBounds(680, 1140, 220, 22);

        Margarin.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Margarin.setName("Margarin"); // NOI18N
        FormInput.add(Margarin);
        Margarin.setBounds(680, 1170, 220, 22);

        Teh.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Teh.setName("Teh"); // NOI18N
        FormInput.add(Teh);
        Teh.setBounds(680, 1200, 220, 22);

        Kopi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Kopi.setName("Kopi"); // NOI18N
        FormInput.add(Kopi);
        Kopi.setBounds(680, 1230, 220, 22);

        Sirup.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        Sirup.setName("Sirup"); // NOI18N
        FormInput.add(Sirup);
        Sirup.setBounds(680, 1260, 220, 22);

        MinumanBotol.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        MinumanBotol.setName("MinumanBotol"); // NOI18N
        FormInput.add(MinumanBotol);
        MinumanBotol.setBounds(680, 1290, 220, 22);

        MinumanAlkohol.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Lebih 1 x sehari", "1 x sehari", "3 - 6 x seminggu", "1 - 2 x seminggu", "Kurang 1 x", "Tak Pernah" }));
        MinumanAlkohol.setName("MinumanAlkohol"); // NOI18N
        FormInput.add(MinumanAlkohol);
        MinumanAlkohol.setBounds(680, 1320, 220, 22);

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
            Valid.pindah(evt,TCari,DiagnosaMasukRanap);
        }
}//GEN-LAST:event_TNoRwKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(TNoRM.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"Pasien");
        }else if(BB.getText().trim().equals("")){
            Valid.textKosong(BB,"Berat Badan");
        }else if(TB.getText().trim().equals("")){
            Valid.textKosong(TB,"Tinggi Badan");
        }else if(IMT.getText().trim().equals("")){
            Valid.textKosong(IMT,"Indeks Masa Tubuh");
        }else if(Aktivitas.getText().trim().equals("")){
            Valid.textKosong(Aktivitas,"Aktivitas");
        }else if(Pengobatan.getText().trim().equals("")){
            Valid.textKosong(Pengobatan,"Pengobatan");
        }else if(StatusGizi.getText().trim().equals("")){
            Valid.textKosong(StatusGizi,"Status Gizi");
        }else if(Diet.getText().trim().equals("")){
            Valid.textKosong(Diet,"Diet");
        }else if(DiagnosisGizi.getText().trim().equals("")){
            Valid.textKosong(DiagnosisGizi,"Diagnosis Gizi");
        }else if(HasilLab.getText().trim().equals("")){
            Valid.textKosong(HasilLab,"Hasil Lab");
        }else if(Keterangan.getText().trim().equals("")){
            Valid.textKosong(Keterangan,"Keterangan Lain");
        }else if(NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(btnPetugas,"Petugas");
        }else{
            alergi_telur="Tidak"; 
            alergi_susu_sapi="Tidak";
            alergi_kacang="Tidak";
            alergi_gluten="Tidak";
            alergi_udang="Tidak";
            alergi_ikan="Tidak";
            alergi_hazelnut="Tidak";
            if(TelurYa.isSelected()==true){
                alergi_telur="Ya";
            }
            if(SusuYa.isSelected()==true){
                alergi_susu_sapi="Ya";
            }
            if(KacangYa.isSelected()==true){
                alergi_kacang="Ya";
            }
            if(TelurYa.isSelected()==true){
                alergi_telur="Ya";
            }
            if(GlutenYa.isSelected()==true){
                alergi_gluten="Ya";
            }
            if(UdangYa.isSelected()==true){
                alergi_udang="Ya";
            }
            if(IkanYa.isSelected()==true){
                alergi_ikan="Ya";
            }
            if(HazelnutYa.isSelected()==true){
                alergi_hazelnut="Ya";
            }
            
            if(Sequel.menyimpantf("pola_makan","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","No.Rawat",63,new String[]{
                    TNoRw.getText(),Valid.SetTgl(TglAsuhan.getSelectedItem()+""),BB.getText(),TB.getText(),IMT.getText(), 
                    StatusGizi.getText(),Aktivitas.getText(),DiagnosisGizi.getText(),Pengobatan.getText(),HasilLab.getText(),Diet.getText(),
                    alergi_telur, alergi_susu_sapi, alergi_kacang, alergi_gluten, alergi_udang, alergi_ikan, alergi_hazelnut,
                    Keterangan.getText(),Beras.getSelectedItem().toString(),Jagung.getSelectedItem().toString(),Mie.getSelectedItem().toString(),
                    Roti.getSelectedItem().toString(),Biskuit.getSelectedItem().toString(),Kentang.getSelectedItem().toString(),Singkong.getSelectedItem().toString(),
                    Ubi.getSelectedItem().toString(),Tempe.getSelectedItem().toString(),Tahu.getSelectedItem().toString(),Oncom.getSelectedItem().toString(),
                    KacangKering.getSelectedItem().toString(),Ayam.getSelectedItem().toString(),Daging.getSelectedItem().toString(),DagingDiawet.getSelectedItem().toString(),
                    Hati.getSelectedItem().toString(),Telur.getSelectedItem().toString(),IkanBasah.getSelectedItem().toString(),IkanKering.getSelectedItem().toString(),
                    UdangBasah.getSelectedItem().toString(),SayuranHijau.getSelectedItem().toString(),SayuranKacang.getSelectedItem().toString(),Tomat.getSelectedItem().toString(),
                    SayuranLain.getSelectedItem().toString(),Pisang.getSelectedItem().toString(),Pepaya.getSelectedItem().toString(),Jeruk.getSelectedItem().toString(),
                    BuahSegar.getSelectedItem().toString(),BuahDiawet.getSelectedItem().toString(),SusuSegar.getSelectedItem().toString(),SusuManis.getSelectedItem().toString(),
                    SusuTakManis.getSelectedItem().toString(),SusuWhole.getSelectedItem().toString(),SusuSkim.getSelectedItem().toString(),Keju.getSelectedItem().toString(),
                    Minyak.getSelectedItem().toString(),Kelapa.getSelectedItem().toString(),Margarin.getSelectedItem().toString(),Teh.getSelectedItem().toString(),
                    Kopi.getSelectedItem().toString(),Sirup.getSelectedItem().toString(),MinumanBotol.getSelectedItem().toString(),MinumanAlkohol.getSelectedItem().toString(),
                    NIP.getText()
                })==true){
                    tabMode.addRow(new String[]{
                        TNoRw.getText(),TNoRM.getText(),TPasien.getText(),Jk.getText().substring(0,1),TglLahir.getText(),Valid.SetTgl(TglAsuhan.getSelectedItem()+""),
                        BB.getText(),TB.getText(),IMT.getText(),
                        StatusGizi.getText(),Aktivitas.getText(),DiagnosisGizi.getText(),Pengobatan.getText(),HasilLab.getText(),Diet.getText(),
                        alergi_telur, alergi_susu_sapi, alergi_kacang, alergi_gluten, alergi_udang, alergi_ikan, alergi_hazelnut, 
                        Keterangan.getText(),Beras.getSelectedItem().toString(),Jagung.getSelectedItem().toString(),Mie.getSelectedItem().toString(),
                        Roti.getSelectedItem().toString(),Biskuit.getSelectedItem().toString(),Kentang.getSelectedItem().toString(),Singkong.getSelectedItem().toString(),
                        Ubi.getSelectedItem().toString(),Tempe.getSelectedItem().toString(),Tahu.getSelectedItem().toString(),Oncom.getSelectedItem().toString(),
                        KacangKering.getSelectedItem().toString(),Ayam.getSelectedItem().toString(),Daging.getSelectedItem().toString(),DagingDiawet.getSelectedItem().toString(),
                        Hati.getSelectedItem().toString(),Telur.getSelectedItem().toString(),IkanBasah.getSelectedItem().toString(),IkanKering.getSelectedItem().toString(),
                        UdangBasah.getSelectedItem().toString(),SayuranHijau.getSelectedItem().toString(),SayuranKacang.getSelectedItem().toString(),Tomat.getSelectedItem().toString(),
                        SayuranLain.getSelectedItem().toString(),Pisang.getSelectedItem().toString(),Pepaya.getSelectedItem().toString(),Jeruk.getSelectedItem().toString(),
                        BuahSegar.getSelectedItem().toString(),BuahDiawet.getSelectedItem().toString(),SusuSegar.getSelectedItem().toString(),SusuManis.getSelectedItem().toString(),
                        SusuTakManis.getSelectedItem().toString(),SusuWhole.getSelectedItem().toString(),SusuSkim.getSelectedItem().toString(),Keju.getSelectedItem().toString(),
                        Minyak.getSelectedItem().toString(),Kelapa.getSelectedItem().toString(),Margarin.getSelectedItem().toString(),Teh.getSelectedItem().toString(),
                        Kopi.getSelectedItem().toString(),Sirup.getSelectedItem().toString(),MinumanBotol.getSelectedItem().toString(),MinumanAlkohol.getSelectedItem().toString(),
                        NIP.getText(),NamaPetugas.getText()
                    });
                    LCount.setText(""+tabMode.getRowCount());
                    emptTeks();
            }
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,Keterangan,BtnBatal);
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
                if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),66).toString())){
                    hapus();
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
        if(TNoRM.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"Pasien");
        }else if(BB.getText().trim().equals("")){
            Valid.textKosong(BB,"Berat Badan");
        }else if(TB.getText().trim().equals("")){
            Valid.textKosong(TB,"Tinggi Badan");
        }else if(IMT.getText().trim().equals("")){
            Valid.textKosong(IMT,"Indeks Masa Tubuh");
        }else if(Aktivitas.getText().trim().equals("")){
            Valid.textKosong(Aktivitas,"Biokimia");
        }else if(Pengobatan.getText().trim().equals("")){
            Valid.textKosong(Pengobatan,"Fisik/Klinis");
        }else if(StatusGizi.getText().trim().equals("")){
            Valid.textKosong(StatusGizi,"Pola Makan");
        }else if(Diet.getText().trim().equals("")){
            Valid.textKosong(Diet,"Riwayat Personal");
        }else if(DiagnosisGizi.getText().trim().equals("")){
            Valid.textKosong(DiagnosisGizi,"Diagnosis Gizi");
        }else if(HasilLab.getText().trim().equals("")){
            Valid.textKosong(HasilLab,"Intervensi Gizi");
        }else if(Keterangan.getText().trim().equals("")){
            Valid.textKosong(Keterangan,"Monitoring & Evaluasi");
        }else if(NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(btnPetugas,"Petugas");
        }else{
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    ganti();
                }else{
                    if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),66).toString())){
                        ganti();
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
            Map<String, Object> param = new HashMap<>(); 
                param.put("namars",akses.getnamars());
                param.put("alamatrs",akses.getalamatrs());
                param.put("kotars",akses.getkabupatenrs());
                param.put("propinsirs",akses.getpropinsirs());
                param.put("kontakrs",akses.getkontakrs());
                param.put("emailrs",akses.getemailrs());   
                param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
                if(TCari.getText().equals("")){
                    Valid.MyReportqry("rptDataAsuhanGiziPasien.jasper","report","::[ Data Asuhan Gizi Pasien ]::",
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,asuhan_gizi.tanggal,"+
                        "asuhan_gizi.antropometri_bb,asuhan_gizi.antropometri_tb,asuhan_gizi.antropometri_imt,asuhan_gizi.antropometri_lla,"+
                        "asuhan_gizi.antropometri_tl,asuhan_gizi.antropometri_ulna,asuhan_gizi.antropometri_bbideal,asuhan_gizi.antropometri_bbperu,"+
                        "asuhan_gizi.antropometri_tbperu,asuhan_gizi.antropometri_bbpertb,asuhan_gizi.antropometri_llaperu,asuhan_gizi.biokimia,"+
                        "asuhan_gizi.fisik_klinis,asuhan_gizi.alergi_telur,asuhan_gizi.alergi_susu_sapi,asuhan_gizi.alergi_kacang,asuhan_gizi.alergi_gluten,"+
                        "asuhan_gizi.alergi_udang,asuhan_gizi.alergi_ikan,asuhan_gizi.alergi_hazelnut,asuhan_gizi.pola_makan,asuhan_gizi.riwayat_personal,"+
                        "asuhan_gizi.diagnosis,asuhan_gizi.intervensi_gizi,asuhan_gizi.monitoring_evaluasi,asuhan_gizi.nip,petugas.nama "+
                        "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                        "inner join asuhan_gizi on reg_periksa.no_rawat=asuhan_gizi.no_rawat "+
                        "inner join petugas on asuhan_gizi.nip=petugas.nip where "+
                        "asuhan_gizi.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' order by asuhan_gizi.tanggal",param);
                }else{
                    Valid.MyReportqry("rptDataAsuhanGiziPasien.jasper","report","::[ Data Asuhan Gizi Pasien ]::",
                        "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,asuhan_gizi.tanggal,"+
                        "asuhan_gizi.antropometri_bb,asuhan_gizi.antropometri_tb,asuhan_gizi.antropometri_imt,asuhan_gizi.antropometri_lla,"+
                        "asuhan_gizi.antropometri_tl,asuhan_gizi.antropometri_ulna,asuhan_gizi.antropometri_bbideal,asuhan_gizi.antropometri_bbperu,"+
                        "asuhan_gizi.antropometri_tbperu,asuhan_gizi.antropometri_bbpertb,asuhan_gizi.antropometri_llaperu,asuhan_gizi.biokimia,"+
                        "asuhan_gizi.fisik_klinis,asuhan_gizi.alergi_telur,asuhan_gizi.alergi_susu_sapi,asuhan_gizi.alergi_kacang,asuhan_gizi.alergi_gluten,"+
                        "asuhan_gizi.alergi_udang,asuhan_gizi.alergi_ikan,asuhan_gizi.alergi_hazelnut,asuhan_gizi.pola_makan,asuhan_gizi.riwayat_personal,"+
                        "asuhan_gizi.diagnosis,asuhan_gizi.intervensi_gizi,asuhan_gizi.monitoring_evaluasi,asuhan_gizi.nip,petugas.nama "+
                        "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                        "inner join asuhan_gizi on reg_periksa.no_rawat=asuhan_gizi.no_rawat "+
                        "inner join petugas on asuhan_gizi.nip=petugas.nip where "+
                        "asuhan_gizi.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and reg_periksa.no_rawat like '%"+TCari.getText().trim()+"%' or "+
                        "asuhan_gizi.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and pasien.no_rkm_medis like '%"+TCari.getText().trim()+"%' or "+
                        "asuhan_gizi.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and pasien.nm_pasien like '%"+TCari.getText().trim()+"%' or "+
                        "asuhan_gizi.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and asuhan_gizi.nip like '%"+TCari.getText().trim()+"%' or "+
                        "asuhan_gizi.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and asuhan_gizi.diagnosis like '%"+TCari.getText().trim()+"%' or "+
                        "asuhan_gizi.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and petugas.nama like '%"+TCari.getText().trim()+"%' order by asuhan_gizi.tanggal",param);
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
            }else if(evt.getKeyCode()==KeyEvent.VK_SPACE){
                try {
                    ChkInput.setSelected(true);
                    isForm(); 
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
}//GEN-LAST:event_tbObatKeyPressed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void NIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NIPKeyPressed
        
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
        Valid.pindah(evt,Keterangan,BtnSimpan);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnAsuhanGiziActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnAsuhanGiziActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();    
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("diagnosa",DiagnosaMasukRanap.getText());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),66).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),67).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),66).toString():finger)+"\n"+TglAsuhan.getSelectedItem());
            Valid.MyReportqry("rptCetakPolaMakan.jasper","report","::[ Laporan Pola Makan Pasien ]::",
                        "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.tgl_lahir, pasien.tmp_lahir, pola_makan.tanggal, " +
                        "pola_makan.antropometri_bb, pola_makan.antropometri_tb, pola_makan.antropometri_imt, pola_makan.status, pola_makan.aktivitas, " +
                        "pola_makan.diagnosis, pola_makan.pengobatan, pola_makan.hasil_lab, pola_makan.diet, pola_makan.alergi_telur, " +
                        "pola_makan.alergi_susu_sapi, pola_makan.alergi_kacang, pola_makan.alergi_gluten, pola_makan.alergi_udang, pola_makan.alergi_ikan, " +
                        "pola_makan.alergi_hazelnut, pola_makan.keterangan, pola_makan.beras, pola_makan.jagung, pola_makan.mie, pola_makan.roti, " +
                        "pola_makan.biskuit, pola_makan.kentang, pola_makan.singkong, pola_makan.ubi, pola_makan.tempe, pola_makan.tahu, " +
                        "pola_makan.oncom, pola_makan.kacang_kering, pola_makan.ayam, pola_makan.daging, pola_makan.daging_diawet, pola_makan.hati, " +
                        "pola_makan.telur, pola_makan.ikan_basah, pola_makan.ikan_kering, pola_makan.udang_basah, pola_makan.sayuran_hijau, pola_makan.sayuran_kacang, pola_makan.tomat, " +
                        "pola_makan.sayuran_lain, pola_makan.pisang, pola_makan.pepaya, pola_makan.jeruk, pola_makan.buah_segar, pola_makan.buah_diawet, " +
                        "pola_makan.susu_segar, pola_makan.susu_manis, pola_makan.susu_tak_manis, pola_makan.susu_whole, pola_makan.susu_skim, pola_makan.keju, " +
                        "pola_makan.minyak, pola_makan.kelapa, pola_makan.margarin, pola_makan.teh, pola_makan.kopi, pola_makan.sirup, pola_makan.minuman_botol, " +
                        "pola_makan.minuman_alkohol, pola_makan.nip, petugas.nama, reg_periksa.umurdaftar,"+
                        "reg_periksa.sttsumur,penjab.png_jawab from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                        "inner join pola_makan on reg_periksa.no_rawat=pola_makan.no_rawat inner join penjab on reg_periksa.kd_pj=penjab.kd_pj "+
                        "inner join petugas on pola_makan.nip=petugas.nip where pola_makan.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnAsuhanGiziActionPerformed

    private void BBKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BBKeyPressed
        Valid.pindah(evt,TglAsuhan,TB);
    }//GEN-LAST:event_BBKeyPressed

    private void TglAsuhanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TglAsuhanKeyPressed
        Valid.pindah(evt,TCari,BB);
    }//GEN-LAST:event_TglAsuhanKeyPressed

    private void TBKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TBKeyPressed
        Valid.pindah(evt,BB,IMT);
    }//GEN-LAST:event_TBKeyPressed

    private void IMTKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_IMTKeyPressed
        Valid.pindah(evt,TB,StatusGizi);
    }//GEN-LAST:event_IMTKeyPressed

    private void StatusGiziKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_StatusGiziKeyPressed
        Valid.pindah(evt,Pengobatan,Diet);
    }//GEN-LAST:event_StatusGiziKeyPressed

    private void DietKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DietKeyPressed
        Valid.pindah(evt,StatusGizi,DiagnosisGizi);
    }//GEN-LAST:event_DietKeyPressed

    private void PengobatanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PengobatanKeyPressed
        Valid.pindah2(evt,Aktivitas,StatusGizi);
    }//GEN-LAST:event_PengobatanKeyPressed

    private void AktivitasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AktivitasKeyPressed
        Valid.pindah2(evt,StatusGizi,DiagnosisGizi);
    }//GEN-LAST:event_AktivitasKeyPressed

    private void KeteranganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganKeyPressed
        Valid.pindah2(evt,HasilLab,btnPetugas);
    }//GEN-LAST:event_KeteranganKeyPressed

    private void HasilLabKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HasilLabKeyPressed
        Valid.pindah2(evt,DiagnosisGizi,Keterangan);
    }//GEN-LAST:event_HasilLabKeyPressed

    private void DiagnosisGiziKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosisGiziKeyPressed
        Valid.pindah2(evt,Diet,HasilLab);
    }//GEN-LAST:event_DiagnosisGiziKeyPressed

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
            RMDataPolaMakanGizi dialog = new RMDataPolaMakanGizi(new javax.swing.JFrame(), true);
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
    private widget.TextArea Aktivitas;
    private widget.ComboBox Ayam;
    private widget.TextBox BB;
    private widget.ComboBox Beras;
    private widget.ComboBox Biskuit;
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.ComboBox BuahDiawet;
    private widget.ComboBox BuahSegar;
    private widget.CekBox ChkInput;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Daging;
    private widget.ComboBox DagingDiawet;
    private widget.TextBox DiagnosaMasukRanap;
    private widget.TextArea DiagnosisGizi;
    private widget.TextBox Diet;
    private widget.PanelBiasa FormInput;
    private widget.RadioButton GlutenTidak;
    private widget.RadioButton GlutenYa;
    private widget.TextArea HasilLab;
    private widget.ComboBox Hati;
    private widget.RadioButton HazelnutTidak;
    private widget.RadioButton HazelnutYa;
    private widget.TextBox IMT;
    private widget.ComboBox IkanBasah;
    private widget.ComboBox IkanKering;
    private widget.RadioButton IkanTidak;
    private widget.RadioButton IkanYa;
    private widget.ComboBox Jagung;
    private widget.ComboBox Jeruk;
    private widget.TextBox Jk;
    private widget.ComboBox KacangKering;
    private widget.RadioButton KacangTidak;
    private widget.RadioButton KacangYa;
    private widget.ComboBox Keju;
    private widget.ComboBox Kelapa;
    private widget.ComboBox Kentang;
    private widget.TextArea Keterangan;
    private widget.ComboBox Kopi;
    private widget.Label LCount;
    private widget.ComboBox Margarin;
    private widget.ComboBox Mie;
    private widget.ComboBox MinumanAlkohol;
    private widget.ComboBox MinumanBotol;
    private widget.ComboBox Minyak;
    private javax.swing.JMenuItem MnAsuhanGizi;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private widget.ComboBox Oncom;
    private javax.swing.JPanel PanelInput;
    private widget.TextArea Pengobatan;
    private widget.ComboBox Pepaya;
    private widget.ComboBox Pisang;
    private widget.ComboBox Roti;
    private widget.ComboBox SayuranHijau;
    private widget.ComboBox SayuranKacang;
    private widget.ComboBox SayuranLain;
    private widget.ScrollPane Scroll;
    private widget.ComboBox Singkong;
    private widget.ComboBox Sirup;
    private widget.TextBox StatusGizi;
    private widget.ComboBox SusuManis;
    private widget.ComboBox SusuSegar;
    private widget.ComboBox SusuSkim;
    private widget.ComboBox SusuTakManis;
    private widget.RadioButton SusuTidak;
    private widget.ComboBox SusuWhole;
    private widget.RadioButton SusuYa;
    private widget.TextBox TB;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.ComboBox Tahu;
    private widget.ComboBox Teh;
    private widget.ComboBox Telur;
    private widget.RadioButton TelurTidak;
    private widget.RadioButton TelurYa;
    private widget.ComboBox Tempe;
    private widget.Tanggal TglAsuhan;
    private widget.TextBox TglLahir;
    private widget.ComboBox Tomat;
    private widget.ComboBox Ubi;
    private widget.ComboBox UdangBasah;
    private widget.RadioButton UdangTidak;
    private widget.RadioButton UdangYa;
    private widget.Button btnPetugas;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.ButtonGroup buttonGroup3;
    private javax.swing.ButtonGroup buttonGroup4;
    private javax.swing.ButtonGroup buttonGroup5;
    private javax.swing.ButtonGroup buttonGroup6;
    private javax.swing.ButtonGroup buttonGroup7;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel24;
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
    private widget.Label jLabel46;
    private widget.Label jLabel47;
    private widget.Label jLabel48;
    private widget.Label jLabel49;
    private widget.Label jLabel5;
    private widget.Label jLabel50;
    private widget.Label jLabel51;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.Label label1;
    private widget.Label label10;
    private widget.Label label11;
    private widget.Label label12;
    private widget.Label label13;
    private widget.Label label14;
    private widget.Label label15;
    private widget.Label label16;
    private widget.Label label17;
    private widget.Label label18;
    private widget.Label label19;
    private widget.Label label2;
    private widget.Label label20;
    private widget.Label label21;
    private widget.Label label22;
    private widget.Label label23;
    private widget.Label label24;
    private widget.Label label25;
    private widget.Label label27;
    private widget.Label label28;
    private widget.Label label29;
    private widget.Label label3;
    private widget.Label label30;
    private widget.Label label31;
    private widget.Label label32;
    private widget.Label label33;
    private widget.Label label34;
    private widget.Label label35;
    private widget.Label label36;
    private widget.Label label37;
    private widget.Label label38;
    private widget.Label label39;
    private widget.Label label4;
    private widget.Label label40;
    private widget.Label label41;
    private widget.Label label42;
    private widget.Label label43;
    private widget.Label label44;
    private widget.Label label45;
    private widget.Label label46;
    private widget.Label label47;
    private widget.Label label5;
    private widget.Label label6;
    private widget.Label label7;
    private widget.Label label8;
    private widget.Label label9;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.ScrollPane scrollPane1;
    private widget.ScrollPane scrollPane2;
    private widget.ScrollPane scrollPane3;
    private widget.ScrollPane scrollPane4;
    private widget.ScrollPane scrollPane5;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
    Valid.tabelKosong(tabMode);
    try {
        if (TCari.getText().equals("")) {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.tgl_lahir, pola_makan.tanggal, " +
                "pola_makan.antropometri_bb, pola_makan.antropometri_tb, pola_makan.antropometri_imt, pola_makan.status, pola_makan.aktivitas, " +
                "pola_makan.diagnosis, pola_makan.pengobatan, pola_makan.hasil_lab, pola_makan.diet, pola_makan.alergi_telur, " +
                "pola_makan.alergi_susu_sapi, pola_makan.alergi_kacang, pola_makan.alergi_gluten, pola_makan.alergi_udang, pola_makan.alergi_ikan, " +
                "pola_makan.alergi_hazelnut, pola_makan.keterangan, pola_makan.beras, pola_makan.jagung, pola_makan.mie, pola_makan.roti, " +
                "pola_makan.biskuit, pola_makan.kentang, pola_makan.singkong, pola_makan.ubi, pola_makan.tempe, pola_makan.tahu, " +
                "pola_makan.oncom, pola_makan.kacang_kering, pola_makan.ayam, pola_makan.daging, pola_makan.daging_diawet, pola_makan.hati, " +
                "pola_makan.telur, pola_makan.ikan_basah, pola_makan.ikan_kering, pola_makan.udang_basah, pola_makan.sayuran_hijau, pola_makan.sayuran_kacang, pola_makan.tomat, " +
                "pola_makan.sayuran_lain, pola_makan.pisang, pola_makan.pepaya, pola_makan.jeruk, pola_makan.buah_segar, pola_makan.buah_diawet, " +
                "pola_makan.susu_segar, pola_makan.susu_manis, pola_makan.susu_tak_manis, pola_makan.susu_whole, pola_makan.susu_skim, pola_makan.keju, " +
                "pola_makan.minyak, pola_makan.kelapa, pola_makan.margarin, pola_makan.teh, pola_makan.kopi, pola_makan.sirup, pola_makan.minuman_botol, " +
                "pola_makan.minuman_alkohol, pola_makan.nip, petugas.nama " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN pola_makan ON reg_periksa.no_rawat = pola_makan.no_rawat " +
                "INNER JOIN petugas ON pola_makan.nip = petugas.nip " +
                "WHERE pola_makan.tanggal BETWEEN ? AND ? " +
                "ORDER BY pola_makan.tanggal");
        } else {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, pasien.jk, pasien.tgl_lahir, pola_makan.tanggal, " +
                "pola_makan.antropometri_bb, pola_makan.antropometri_tb, pola_makan.antropometri_imt, pola_makan.status, pola_makan.aktivitas, " +
                "pola_makan.diagnosis, pola_makan.pengobatan, pola_makan.hasil_lab, pola_makan.diet, pola_makan.alergi_telur, " +
                "pola_makan.alergi_susu_sapi, pola_makan.alergi_kacang, pola_makan.alergi_gluten, pola_makan.alergi_udang, pola_makan.alergi_ikan, " +
                "pola_makan.alergi_hazelnut, pola_makan.keterangan, pola_makan.beras, pola_makan.jagung, pola_makan.mie, pola_makan.roti, " +
                "pola_makan.biskuit, pola_makan.kentang, pola_makan.singkong, pola_makan.ubi, pola_makan.tempe, pola_makan.tahu, " +
                "pola_makan.oncom, pola_makan.kacang_kering, pola_makan.ayam, pola_makan.daging, pola_makan.daging_diawet, pola_makan.hati, " +
                "pola_makan.telur, pola_makan.ikan_basah, pola_makan.ikan_kering, pola_makan.udang_basah, pola_makan.sayuran_hijau, pola_makan.sayuran_kacang, pola_makan.tomat, " +
                "pola_makan.sayuran_lain, pola_makan.pisang, pola_makan.pepaya, pola_makan.jeruk, pola_makan.buah_segar, pola_makan.buah_diawet, " +
                "pola_makan.susu_segar, pola_makan.susu_manis, pola_makan.susu_tak_manis, pola_makan.susu_whole, pola_makan.susu_skim, pola_makan.keju, " +
                "pola_makan.minyak, pola_makan.kelapa, pola_makan.margarin, pola_makan.teh, pola_makan.kopi, pola_makan.sirup, pola_makan.minuman_botol, " +
                "pola_makan.minuman_alkohol, pola_makan.nip, petugas.nama " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN pola_makan ON reg_periksa.no_rawat = pola_makan.no_rawat " +
                "INNER JOIN petugas ON pola_makan.nip = petugas.nip " +
                "WHERE pola_makan.tanggal BETWEEN ? AND ? AND (reg_periksa.no_rawat LIKE ? OR pasien.no_rkm_medis LIKE ? OR pasien.nm_pasien LIKE ? " +
                "OR pola_makan.nip LIKE ? OR pola_makan.diagnosis LIKE ? OR petugas.nama LIKE ?) " +
                "ORDER BY pola_makan.tanggal");
        }

        try {
            if (TCari.getText().equals("")) {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
            } else {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
                ps.setString(3, "%" + TCari.getText() + "%");
                ps.setString(4, "%" + TCari.getText() + "%");
                ps.setString(5, "%" + TCari.getText() + "%");
                ps.setString(6, "%" + TCari.getText() + "%");
                ps.setString(7, "%" + TCari.getText() + "%");
                ps.setString(8, "%" + TCari.getText() + "%");
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                tabMode.addRow(new String[]{
                    rs.getString("no_rawat"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien"), rs.getString("jk"), rs.getString("tgl_lahir"),
                    rs.getString("tanggal"), rs.getString("antropometri_bb"), rs.getString("antropometri_tb"), rs.getString("antropometri_imt"),
                    rs.getString("status"), rs.getString("aktivitas"), rs.getString("diagnosis"), rs.getString("pengobatan"), rs.getString("hasil_lab"),
                    rs.getString("diet"), rs.getString("alergi_telur"), rs.getString("alergi_susu_sapi"), rs.getString("alergi_kacang"),
                    rs.getString("alergi_gluten"), rs.getString("alergi_udang"), rs.getString("alergi_ikan"), rs.getString("alergi_hazelnut"),
                    rs.getString("keterangan"), rs.getString("beras"), rs.getString("jagung"), rs.getString("mie"), rs.getString("roti"),
                    rs.getString("biskuit"), rs.getString("kentang"), rs.getString("singkong"), rs.getString("ubi"), rs.getString("tempe"),
                    rs.getString("tahu"), rs.getString("oncom"), rs.getString("kacang_kering"), rs.getString("ayam"), rs.getString("daging"),
                    rs.getString("daging_diawet"), rs.getString("hati"), rs.getString("telur"), rs.getString("ikan_basah"), rs.getString("ikan_kering"),
                    rs.getString("udang_basah"), rs.getString("sayuran_hijau"), rs.getString("sayuran_kacang"), rs.getString("tomat"), rs.getString("sayuran_lain"), rs.getString("pisang"),
                    rs.getString("pepaya"), rs.getString("jeruk"), rs.getString("buah_segar"), rs.getString("buah_diawet"), rs.getString("susu_segar"),
                    rs.getString("susu_manis"), rs.getString("susu_tak_manis"), rs.getString("susu_whole"), rs.getString("susu_skim"), rs.getString("keju"),
                    rs.getString("minyak"), rs.getString("kelapa"), rs.getString("margarin"), rs.getString("teh"), rs.getString("kopi"),
                    rs.getString("sirup"), rs.getString("minuman_botol"), rs.getString("minuman_alkohol"), rs.getString("nip"), rs.getString("nama")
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
        BB.setText("");
        TB.setText("");
        IMT.setText("");
        StatusGizi.setText("");
        Aktivitas.setText("");
        DiagnosisGizi.setText("");
        Pengobatan.setText("");
        HasilLab.setText("");
        Diet.setText("");
        Keterangan.setText("");
        TelurTidak.setSelected(true);
        SusuTidak.setSelected(true);
        KacangTidak.setSelected(true);
        GlutenTidak.setSelected(true);
        UdangTidak.setSelected(true);
        IkanTidak.setSelected(true);
        HazelnutTidak.setSelected(true);
        Beras.setSelectedIndex(0);
        Jagung.setSelectedIndex(0);
        Mie.setSelectedIndex(0);
        Roti.setSelectedIndex(0);
        Biskuit.setSelectedIndex(0);
        Kentang.setSelectedIndex(0);
        Singkong.setSelectedIndex(0);
        Ubi.setSelectedIndex(0);
        Tempe.setSelectedIndex(0);
        Tahu.setSelectedIndex(0);
        Oncom.setSelectedIndex(0);
        KacangKering.setSelectedIndex(0);
        Ayam.setSelectedIndex(0);
        Daging.setSelectedIndex(0);
        DagingDiawet.setSelectedIndex(0);
        Hati.setSelectedIndex(0);
        Telur.setSelectedIndex(0);
        IkanBasah.setSelectedIndex(0);
        IkanKering.setSelectedIndex(0);
        UdangBasah.setSelectedIndex(0);
        SayuranHijau.setSelectedIndex(0);
        SayuranKacang.setSelectedIndex(0);
        Tomat.setSelectedIndex(0);
        SayuranLain.setSelectedIndex(0);
        Pisang.setSelectedIndex(0);
        Pepaya.setSelectedIndex(0);
        Jeruk.setSelectedIndex(0);
        BuahSegar.setSelectedIndex(0);
        BuahDiawet.setSelectedIndex(0);
        SusuSegar.setSelectedIndex(0);
        SusuManis.setSelectedIndex(0);
        SusuTakManis.setSelectedIndex(0);
        SusuWhole.setSelectedIndex(0);
        SusuSkim.setSelectedIndex(0);
        Keju.setSelectedIndex(0);
        Minyak.setSelectedIndex(0);
        Kelapa.setSelectedIndex(0);
        Margarin.setSelectedIndex(0);
        Teh.setSelectedIndex(0);
        Kopi.setSelectedIndex(0);
        Sirup.setSelectedIndex(0);
        MinumanBotol.setSelectedIndex(0);
        MinumanAlkohol.setSelectedIndex(0);
        BB.requestFocus();
    } 

    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());  
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());  
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            Jk.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());    
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            Valid.SetTgl(TglAsuhan,tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            BB.setText(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());    
            TB.setText(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString());  
            IMT.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());  
            StatusGizi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            Aktivitas.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString()); 
            DiagnosisGizi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            Pengobatan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());  
            HasilLab.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            Diet.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            if(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString().equals("Ya")){
                TelurYa.setSelected(true);
            }else{
                TelurTidak.setSelected(true);
            }
            if(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString().equals("Ya")){
                SusuYa.setSelected(true);
            }else{
                SusuTidak.setSelected(true);
            }
            if(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString().equals("Ya")){
                KacangYa.setSelected(true);
            }else{
                KacangTidak.setSelected(true);
            }
            if(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString().equals("Ya")){
                GlutenYa.setSelected(true);
            }else{
                GlutenTidak.setSelected(true);
            }
            if(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString().equals("Ya")){
                UdangYa.setSelected(true);
            }else{
                UdangTidak.setSelected(true);
            }
            if(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString().equals("Ya")){
                IkanYa.setSelected(true);
            }else{
                IkanTidak.setSelected(true);
            }
            if(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString().equals("Ya")){
                HazelnutYa.setSelected(true);
            }else{
                HazelnutTidak.setSelected(true);
            }  
            Keterangan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            Beras.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 23).toString());
            Jagung.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 24).toString());
            Mie.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 25).toString());
            Roti.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 26).toString());
            Biskuit.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 27).toString());
            Kentang.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 28).toString());
            Singkong.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 29).toString());
            Ubi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 30).toString());
            Tempe.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 31).toString());
            Tahu.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 32).toString());
            Oncom.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 33).toString());
            KacangKering.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 34).toString());
            Ayam.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 35).toString());
            Daging.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 36).toString());
            DagingDiawet.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 37).toString());
            Hati.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 38).toString());
            Telur.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 39).toString());
            IkanBasah.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 40).toString());
            IkanKering.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 41).toString());
            UdangBasah.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 42).toString());
            SayuranHijau.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 43).toString());
            SayuranKacang.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 44).toString());
            Tomat.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 45).toString());
            SayuranLain.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 46).toString());
            Pisang.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 47).toString());
            Pepaya.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 48).toString());
            Jeruk.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 49).toString());
            BuahSegar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 50).toString());
            BuahDiawet.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 51).toString());
            SusuSegar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 52).toString());
            SusuManis.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 53).toString());
            SusuTakManis.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 54).toString());
            SusuWhole.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 55).toString());
            SusuSkim.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 56).toString());
            Keju.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 57).toString());
            Minyak.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 58).toString());
            Kelapa.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 59).toString());
            Margarin.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 60).toString());
            Teh.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 61).toString());
            Kopi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 62).toString());
            Sirup.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 63).toString());
            MinumanBotol.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 64).toString());
            MinumanAlkohol.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 65).toString());

            
        }
    }

    private void isRawat() {
    try {
        ps = koneksi.prepareStatement(
                "select reg_periksa.no_rkm_medis, pasien.nm_pasien, if(jk='L','Laki-Laki','Perempuan') as jk, pasien.tgl_lahir, reg_periksa.tgl_registrasi," +
                "reg_periksa.umurdaftar, reg_periksa.sttsumur from reg_periksa " +
                "inner join pasien on reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "where reg_periksa.no_rawat = ?");
        try {
            ps.setString(1, TNoRw.getText());
            rs = ps.executeQuery();
            if (rs.next()) {
                TNoRM.setText(rs.getString("no_rkm_medis"));
                DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                TPasien.setText(rs.getString("nm_pasien"));
                Jk.setText(rs.getString("jk"));
                TglLahir.setText(rs.getString("tgl_lahir"));
                umur = rs.getInt("umurdaftar");
                sttsumur = rs.getString("sttsumur");
                DiagnosaMasukRanap.setText(Sequel.cariIsi(
                        "select kamar_inap.diagnosa_awal from kamar_inap " +
                        "where kamar_inap.no_rawat = '" + TNoRw.getText() + "' order by kamar_inap.tgl_masuk asc, kamar_inap.jam_masuk asc limit 1"));

                // Mengecek terlebih dahulu apakah no_rawat ada di tabel asuhan_gizi
                PreparedStatement checkGizi = koneksi.prepareStatement(
                        "select count(*) as jumlah from asuhan_gizi where no_rawat = ?");
                checkGizi.setString(1, TNoRw.getText());
                ResultSet rsCheck = checkGizi.executeQuery();

                if (rsCheck.next() && rsCheck.getInt("jumlah") > 0) {
                    // Jika ditemukan, ambil data terakhir
                    PreparedStatement psGizi = koneksi.prepareStatement(
                            "select antropometri_bb, antropometri_tb, alergi_telur, alergi_susu_sapi, alergi_kacang, alergi_gluten, alergi_udang, alergi_ikan," +
                            "alergi_hazelnut, diagnosis " +
                            "from asuhan_gizi where no_rawat = ? " +
                            "order by tanggal desc limit 1");
                    psGizi.setString(1, TNoRw.getText());
                    ResultSet rsGizi = psGizi.executeQuery();

                    if (rsGizi.next()) {
                        BB.setText(rsGizi.getString("antropometri_bb"));
                        TB.setText(rsGizi.getString("antropometri_tb"));

                        // Atur RadioButton untuk alergi_telur
                        TelurYa.setSelected("Ya".equalsIgnoreCase(rsGizi.getString("alergi_telur")));
                        TelurTidak.setSelected(!"Ya".equalsIgnoreCase(rsGizi.getString("alergi_telur")));

                        // Atur RadioButton untuk alergi_susu_sapi
                        SusuYa.setSelected("Ya".equalsIgnoreCase(rsGizi.getString("alergi_susu_sapi")));
                        SusuTidak.setSelected(!"Ya".equalsIgnoreCase(rsGizi.getString("alergi_susu_sapi")));

                        // Atur RadioButton untuk alergi_kacang
                        KacangYa.setSelected("Ya".equalsIgnoreCase(rsGizi.getString("alergi_kacang")));
                        KacangTidak.setSelected(!"Ya".equalsIgnoreCase(rsGizi.getString("alergi_kacang")));

                        // Atur RadioButton untuk alergi_gluten
                        GlutenYa.setSelected("Ya".equalsIgnoreCase(rsGizi.getString("alergi_gluten")));
                        GlutenTidak.setSelected(!"Ya".equalsIgnoreCase(rsGizi.getString("alergi_gluten")));

                        // Atur RadioButton untuk alergi_udang
                        UdangYa.setSelected("Ya".equalsIgnoreCase(rsGizi.getString("alergi_udang")));
                        UdangTidak.setSelected(!"Ya".equalsIgnoreCase(rsGizi.getString("alergi_udang")));

                        // Atur RadioButton untuk alergi_ikan
                        IkanYa.setSelected("Ya".equalsIgnoreCase(rsGizi.getString("alergi_ikan")));
                        IkanTidak.setSelected(!"Ya".equalsIgnoreCase(rsGizi.getString("alergi_ikan")));

                        // Atur RadioButton untuk alergi_hazelnut
                        HazelnutYa.setSelected("Ya".equalsIgnoreCase(rsGizi.getString("alergi_hazelnut")));
                        HazelnutTidak.setSelected(!"Ya".equalsIgnoreCase(rsGizi.getString("alergi_hazelnut")));

                        DiagnosisGizi.setText(rsGizi.getString("diagnosis"));
                    }

                    if (rsGizi != null) {
                        rsGizi.close();
                    }
                    if (psGizi != null) {
                        psGizi.close();
                    }
                }
                if (rsCheck != null) {
                    rsCheck.close();
                }
                if (checkGizi != null) {
                    checkGizi.close();
                }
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
        isRawat();
        DTPCari2.setDate(tgl2);              
        ChkInput.setSelected(true);
        isForm();
        runBackground(() ->tampil());
    }
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,this.getHeight()-122));
            scrollInput.setVisible(true);      
            ChkInput.setVisible(true);
        }else if(ChkInput.isSelected()==false){           
            ChkInput.setVisible(false);            
            PanelInput.setPreferredSize(new Dimension(WIDTH,20));
            scrollInput.setVisible(false);      
            ChkInput.setVisible(true);
        }
    }
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.getpola_makan());
        BtnHapus.setEnabled(akses.getpola_makan());
        BtnEdit.setEnabled(akses.getpola_makan());
        //BtnPrint.setEnabled(akses.getpola_makan());   
        BtnPrint.setEnabled(false); // Menonaktifkan tombol BtnPrint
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
                TglAsuhan.setEditable(false);
                TglAsuhan.setEnabled(false);
            }
        }
    }
    
    private void isBMI(){
        if((!TB.getText().equals(""))&&(!BB.getText().equals(""))){
            try {
                IMT.setText(Valid.SetAngka8(Valid.SetAngka(BB.getText())/((Valid.SetAngka(TB.getText())/100)*(Valid.SetAngka(TB.getText())/100)),1)+"");
            } catch (Exception e) {
                IMT.setText("");
            }
        }
    }

    private void ganti() {
        alergi_telur="Tidak"; 
        alergi_susu_sapi="Tidak";
        alergi_kacang="Tidak";
        alergi_gluten="Tidak";
        alergi_udang="Tidak";
        alergi_ikan="Tidak";
        alergi_hazelnut="Tidak";
        if(TelurYa.isSelected()==true){
            alergi_telur="Ya";
        }
        if(SusuYa.isSelected()==true){
            alergi_susu_sapi="Ya";
        }
        if(KacangYa.isSelected()==true){
            alergi_kacang="Ya";
        }
        if(TelurYa.isSelected()==true){
            alergi_telur="Ya";
        }
        if(GlutenYa.isSelected()==true){
            alergi_gluten="Ya";
        }
        if(UdangYa.isSelected()==true){
            alergi_udang="Ya";
        }
        if(IkanYa.isSelected()==true){
            alergi_ikan="Ya";
        }
        if(HazelnutYa.isSelected()==true){
            alergi_hazelnut="Ya";
        }

        if(Sequel.mengedittf("pola_makan","no_rawat=? and tanggal=?","no_rawat=?,tanggal=?,antropometri_bb=?,antropometri_tb=?,antropometri_imt=?,"
                + "status=?,aktivitas=?,diagnosis=?,pengobatan=?,hasil_lab=?,diet=?,"
                + "alergi_telur=?,alergi_susu_sapi=?,alergi_kacang=?,alergi_gluten=?,alergi_udang=?,alergi_ikan=?,alergi_hazelnut=?,"
                + "keterangan=?,beras=?,jagung=?,mie=?,roti=?,biskuit=?,kentang=?,singkong=?,ubi=?,tempe=?,tahu=?,oncom=?,kacang_kering=?,"
                + "ayam=?,daging=?,daging_diawet=?,hati=?,telur=?,ikan_basah=?,ikan_kering=?,udang_basah=?,sayuran_hijau=?,sayuran_kacang=?,tomat=?,sayuran_lain=?,"
                + "pisang=?,pepaya=?,jeruk=?,buah_segar=?,buah_diawet=?,susu_segar=?,susu_manis=?,susu_tak_manis=?,susu_whole=?,susu_skim=?,"
                + "keju=?,minyak=?,kelapa=?,margarin=?,teh=?,kopi=?,sirup=?,minuman_botol=?,minuman_alkohol=?,nip=?",65,new String[]{
                TNoRw.getText(),Valid.SetTgl(TglAsuhan.getSelectedItem()+""),BB.getText(),TB.getText(),IMT.getText(), 
                StatusGizi.getText(),Aktivitas.getText(),DiagnosisGizi.getText(),Pengobatan.getText(),HasilLab.getText(),Diet.getText(),
                alergi_telur, alergi_susu_sapi, alergi_kacang, alergi_gluten, alergi_udang, alergi_ikan, alergi_hazelnut, 
                Keterangan.getText(),Beras.getSelectedItem().toString(),Jagung.getSelectedItem().toString(),Mie.getSelectedItem().toString(),
                Roti.getSelectedItem().toString(),Biskuit.getSelectedItem().toString(),Kentang.getSelectedItem().toString(),Singkong.getSelectedItem().toString(),
                Ubi.getSelectedItem().toString(),Tempe.getSelectedItem().toString(),Tahu.getSelectedItem().toString(),Oncom.getSelectedItem().toString(),
                KacangKering.getSelectedItem().toString(),Ayam.getSelectedItem().toString(),Daging.getSelectedItem().toString(),DagingDiawet.getSelectedItem().toString(),
                Hati.getSelectedItem().toString(),Telur.getSelectedItem().toString(),IkanBasah.getSelectedItem().toString(),IkanKering.getSelectedItem().toString(),
                UdangBasah.getSelectedItem().toString(),SayuranHijau.getSelectedItem().toString(),SayuranKacang.getSelectedItem().toString(),Tomat.getSelectedItem().toString(),
                SayuranLain.getSelectedItem().toString(),Pisang.getSelectedItem().toString(),Pepaya.getSelectedItem().toString(),Jeruk.getSelectedItem().toString(),
                BuahSegar.getSelectedItem().toString(),BuahDiawet.getSelectedItem().toString(),SusuSegar.getSelectedItem().toString(),SusuManis.getSelectedItem().toString(),
                SusuTakManis.getSelectedItem().toString(),SusuWhole.getSelectedItem().toString(),SusuSkim.getSelectedItem().toString(),Keju.getSelectedItem().toString(),
                Minyak.getSelectedItem().toString(),Kelapa.getSelectedItem().toString(),Margarin.getSelectedItem().toString(),Teh.getSelectedItem().toString(),
                Kopi.getSelectedItem().toString(),Sirup.getSelectedItem().toString(),MinumanBotol.getSelectedItem().toString(),MinumanAlkohol.getSelectedItem().toString(),
                NIP.getText(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),5).toString()
            })==true){
                tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
                tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
                tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
                tbObat.setValueAt(Jk.getText().substring(0,1),tbObat.getSelectedRow(),3);
                tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),4);
                tbObat.setValueAt(Valid.SetTgl(TglAsuhan.getSelectedItem()+""),tbObat.getSelectedRow(),5);
                tbObat.setValueAt(BB.getText(),tbObat.getSelectedRow(),6);
                tbObat.setValueAt(TB.getText(),tbObat.getSelectedRow(),7);
                tbObat.setValueAt(IMT.getText(),tbObat.getSelectedRow(),8);
                tbObat.setValueAt(StatusGizi.getText(),tbObat.getSelectedRow(),9);
                tbObat.setValueAt(Aktivitas.getText(),tbObat.getSelectedRow(),10);
                tbObat.setValueAt(DiagnosisGizi.getText(),tbObat.getSelectedRow(),11);
                tbObat.setValueAt(Pengobatan.getText(),tbObat.getSelectedRow(),12);
                tbObat.setValueAt(HasilLab.getText(),tbObat.getSelectedRow(),13);
                tbObat.setValueAt(Diet.getText(),tbObat.getSelectedRow(),14);
                tbObat.setValueAt(alergi_telur,tbObat.getSelectedRow(),15);
                tbObat.setValueAt(alergi_susu_sapi,tbObat.getSelectedRow(),16);
                tbObat.setValueAt(alergi_kacang,tbObat.getSelectedRow(),17);
                tbObat.setValueAt(alergi_gluten,tbObat.getSelectedRow(),18);
                tbObat.setValueAt(alergi_udang,tbObat.getSelectedRow(),19);
                tbObat.setValueAt(alergi_ikan,tbObat.getSelectedRow(),20);
                tbObat.setValueAt(alergi_hazelnut,tbObat.getSelectedRow(),21);
                tbObat.setValueAt(Keterangan.getText(),tbObat.getSelectedRow(),22);
                Beras.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());
                Jagung.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
                Mie.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
                Roti.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
                Biskuit.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
                Kentang.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
                Singkong.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
                Ubi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),30).toString());
                Tempe.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),31).toString());
                Tahu.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),32).toString());
                Oncom.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),33).toString());
                KacangKering.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),34).toString());
                Ayam.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),35).toString());
                Daging.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),36).toString());
                DagingDiawet.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),37).toString());
                Hati.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),38).toString());
                Telur.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),39).toString());
                IkanBasah.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString());
                IkanKering.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),41).toString());
                UdangBasah.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),42).toString());
                SayuranHijau.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),43).toString());
                SayuranKacang.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),44).toString());
                Tomat.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),45).toString());
                SayuranLain.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),46).toString());
                Pisang.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),47).toString());
                Pepaya.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),48).toString());
                Jeruk.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),49).toString());
                BuahSegar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),50).toString());
                BuahDiawet.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),51).toString());
                SusuSegar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),52).toString());
                SusuManis.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),53).toString());
                SusuTakManis.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),54).toString());
                SusuWhole.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),55).toString());
                SusuSkim.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),56).toString());
                Keju.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),57).toString());
                Minyak.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),58).toString());
                Kelapa.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),59).toString());
                Margarin.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),60).toString());
                Teh.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),61).toString());
                Kopi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),62).toString());
                Sirup.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),63).toString());
                MinumanBotol.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),64).toString());
                MinumanAlkohol.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),65).toString());
                tbObat.setValueAt(NIP.getText(),tbObat.getSelectedRow(),66);
                tbObat.setValueAt(NamaPetugas.getText(),tbObat.getSelectedRow(),67);
                emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from pola_makan where no_rawat=? and tanggal=?",2,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),5).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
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
