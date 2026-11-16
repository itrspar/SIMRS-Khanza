/*
 * Kontribusi RS Mitra Mulia Husada Lampung
 */


package rekammedis;
import java.awt.Color;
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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.WindowConstants;
import kepegawaian.DlgCariPegawai;
import java.awt.Desktop;
import java.awt.event.KeyAdapter;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import widget.ComboBox;
import widget.TextBox;

/**
 *
 * @author perpustakaan
 */
public final class RMPenilaianCURB extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private String finger="";
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;   
    private DlgCariPegawai pegawai;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMPenilaianCURB(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir","Tanggal",
            "Confusion","Skor Confusion","Urea","Skor Urea","Respiratory Rate","Skor Respiratory Rate",
            "Blood Presure","Skor Blood Presure","Age","Skor Age","Total Skor","Rekomendasi",
            "Confusion 1","Skor Confusion 1","Confusion 2","Skor Confusion 2","Confusion 3","Skor Confusion 3",
            "Confusion 4","Skor Confusion 4","Confusion 5","Skor Confusion 5","Confusion 6","Skor Confusion 6",
            "Confusion 7","Skor Confusion 7","Confusion 8","Skor Confusion 8","Confusion 9","Skor Confusion 9",
            "Confusion 10","Skor Confusion 10","Total Skor Confusion","NIP","Nama"
        }){
            @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable;
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 42; i++) { // Diubah dari 43 menjadi 42
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(105); // No.Rawat
            } else if (i == 1) {
                column.setPreferredWidth(65);  // No.R.M.
            } else if (i == 2) {
                column.setPreferredWidth(160); // Nama Pasien
            } else if (i == 3) {
                column.setPreferredWidth(35);  // Umur
            } else if (i == 4) {
                column.setPreferredWidth(20);  // JK
            } else if (i == 5) {
                column.setPreferredWidth(90);  // Tgl.Lahir
            } else if (i == 6) {
                column.setPreferredWidth(90);  // Tanggal
            } else if (i == 7) {
                column.setPreferredWidth(100); // Confusion
            } else if (i == 8) {
                column.setPreferredWidth(80);  // Skor Confusion
            } else if (i == 9) {
                column.setPreferredWidth(60);  // Urea
            } else if (i == 10) {
                column.setPreferredWidth(80);  // Skor Urea
            } else if (i == 11) {
                column.setPreferredWidth(120); // Respiratory Rate
            } else if (i == 12) {
                column.setPreferredWidth(80);  // Skor Respiratory Rate
            } else if (i == 13) {
                column.setPreferredWidth(100); // Blood Pressure
            } else if (i == 14) {
                column.setPreferredWidth(80);  // Skor Blood Pressure
            } else if (i == 15) {
                column.setPreferredWidth(40);  // Age
            } else if (i == 16) {
                column.setPreferredWidth(60);  // Skor Age
            } else if (i == 17) {
                column.setPreferredWidth(80);  // Total Skor
            } else if (i == 18) {
                column.setPreferredWidth(120); // Rekomendasi
            } else if (i == 19) {
                column.setPreferredWidth(100); // Confusion8
            } else if (i == 20) {
                column.setPreferredWidth(80);  // Skor Confusion8
            } else if (i == 21) {
                column.setPreferredWidth(100); // Confusion9
            } else if (i == 22) {
                column.setPreferredWidth(80);  // Skor Confusion9
            } else if (i == 23) {
                column.setPreferredWidth(100); // Confusion10
            } else if (i == 24) {
                column.setPreferredWidth(80);  // Skor Confusion10
            } else if (i == 25) {
                column.setPreferredWidth(100); // Confusion11
            } else if (i == 26) {
                column.setPreferredWidth(80);  // Skor Confusion11
            } else if (i == 27) {
                column.setPreferredWidth(100); // Confusion12
            } else if (i == 28) {
                column.setPreferredWidth(80);  // Skor Confusion12
            } else if (i == 29) {
                column.setPreferredWidth(100); // Confusion13
            } else if (i == 30) {
                column.setPreferredWidth(80);  // Skor Confusion13
            } else if (i == 31) {
                column.setPreferredWidth(100); // Confusion14
            } else if (i == 32) {
                column.setPreferredWidth(80);  // Skor Confusion14
            } else if (i == 33) {
                column.setPreferredWidth(100); // Confusion15
            } else if (i == 34) {
                column.setPreferredWidth(80);  // Skor Confusion15
            } else if (i == 35) {
                column.setPreferredWidth(100); // Confusion16
            } else if (i == 36) {
                column.setPreferredWidth(80);  // Skor Confusion16
            } else if (i == 37) {
                column.setPreferredWidth(100); // Confusion17
            } else if (i == 38) {
                column.setPreferredWidth(80);  // Skor Confusion17
            } else if (i == 39) {
                column.setPreferredWidth(80);  // Total Skor2
            } else if (i == 40) {
                column.setPreferredWidth(80);  // NIP
            } else if (i == 41) {
                column.setPreferredWidth(160); // Nama (petugas)
            } else {
                column.setPreferredWidth(75);  // fallback
            }
        }
        
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        
        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        KdPeg.setDocument(new batasInput((byte)20).getKata(KdPeg));
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
        
        ChkInput.setSelected(false);
        isForm();
        jam();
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
        MnPemantauanCurb = new javax.swing.JMenuItem();
        JK = new widget.TextBox();
        Umur = new widget.TextBox();
        Skor6 = new widget.TextBox();
        Skor7 = new widget.TextBox();
        cmbSkor7 = new widget.ComboBox();
        cmbSkor6 = new widget.ComboBox();
        jLabel33 = new widget.Label();
        jLabel23 = new widget.Label();
        jLabel34 = new widget.Label();
        jLabel26 = new widget.Label();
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
        NmPeg = new widget.TextBox();
        KdPeg = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        cmbSkor1 = new widget.ComboBox();
        jLabel17 = new widget.Label();
        cmbSkor2 = new widget.ComboBox();
        Skor1 = new widget.TextBox();
        jLabel20 = new widget.Label();
        jLabel22 = new widget.Label();
        Skor2 = new widget.TextBox();
        cmbSkor3 = new widget.ComboBox();
        Skor3 = new widget.TextBox();
        jLabel27 = new widget.Label();
        TotalSkor = new widget.TextBox();
        ParameterSkor = new widget.TextBox();
        jLabel28 = new widget.Label();
        cmbSkor4 = new widget.ComboBox();
        jLabel24 = new widget.Label();
        cmbSkor5 = new widget.ComboBox();
        jLabel25 = new widget.Label();
        jLabel29 = new widget.Label();
        jLabel30 = new widget.Label();
        jLabel31 = new widget.Label();
        jLabel32 = new widget.Label();
        Skor4 = new widget.TextBox();
        Skor5 = new widget.TextBox();
        jLabel35 = new widget.Label();
        jLabel36 = new widget.Label();
        jLabel37 = new widget.Label();
        jLabel38 = new widget.Label();
        jLabel39 = new widget.Label();
        jLabel40 = new widget.Label();
        jLabel41 = new widget.Label();
        jLabel42 = new widget.Label();
        cmbSkor8 = new widget.ComboBox();
        cmbSkor9 = new widget.ComboBox();
        Skor8 = new widget.TextBox();
        jLabel43 = new widget.Label();
        jLabel44 = new widget.Label();
        Skor9 = new widget.TextBox();
        cmbSkor10 = new widget.ComboBox();
        Skor10 = new widget.TextBox();
        cmbSkor11 = new widget.ComboBox();
        cmbSkor12 = new widget.ComboBox();
        jLabel45 = new widget.Label();
        jLabel46 = new widget.Label();
        jLabel47 = new widget.Label();
        Skor11 = new widget.TextBox();
        Skor12 = new widget.TextBox();
        jLabel48 = new widget.Label();
        jLabel49 = new widget.Label();
        jLabel50 = new widget.Label();
        jLabel51 = new widget.Label();
        jLabel52 = new widget.Label();
        cmbSkor13 = new widget.ComboBox();
        cmbSkor14 = new widget.ComboBox();
        Skor13 = new widget.TextBox();
        jLabel53 = new widget.Label();
        jLabel54 = new widget.Label();
        Skor14 = new widget.TextBox();
        cmbSkor15 = new widget.ComboBox();
        Skor15 = new widget.TextBox();
        cmbSkor16 = new widget.ComboBox();
        cmbSkor17 = new widget.ComboBox();
        jLabel55 = new widget.Label();
        jLabel56 = new widget.Label();
        jLabel57 = new widget.Label();
        Skor16 = new widget.TextBox();
        Skor17 = new widget.TextBox();
        jLabel58 = new widget.Label();
        TotalSkor1 = new widget.TextBox();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPemantauanCurb.setBackground(new java.awt.Color(255, 255, 254));
        MnPemantauanCurb.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPemantauanCurb.setForeground(new java.awt.Color(50, 50, 50));
        MnPemantauanCurb.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPemantauanCurb.setText("Lembar Skor CURB");
        MnPemantauanCurb.setName("MnPemantauanCurb"); // NOI18N
        MnPemantauanCurb.setPreferredSize(new java.awt.Dimension(200, 26));
        MnPemantauanCurb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPemantauanCurbActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPemantauanCurb);

        JK.setHighlighter(null);
        JK.setName("JK"); // NOI18N

        Umur.setHighlighter(null);
        Umur.setName("Umur"); // NOI18N

        Skor6.setEditable(false);
        Skor6.setText("0");
        Skor6.setFocusTraversalPolicyProvider(true);
        Skor6.setName("Skor6"); // NOI18N
        Skor6.setOpaque(true);

        Skor7.setEditable(false);
        Skor7.setText("0");
        Skor7.setFocusTraversalPolicyProvider(true);
        Skor7.setName("Skor7"); // NOI18N
        Skor7.setOpaque(true);

        cmbSkor7.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "<= 35", "35.1 - 36", "36.1 - 38", "38.1 - 39", ">= 39" }));
        cmbSkor7.setSelectedIndex(2);
        cmbSkor7.setName("cmbSkor7"); // NOI18N
        cmbSkor7.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor7ItemStateChanged(evt);
            }
        });
        cmbSkor7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbSkor7KeyPressed(evt);
            }
        });

        cmbSkor6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Sadar", "Nyeri/Verbal", "Unrespon" }));
        cmbSkor6.setName("cmbSkor6"); // NOI18N
        cmbSkor6.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor6ItemStateChanged(evt);
            }
        });
        cmbSkor6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbSkor6KeyPressed(evt);
            }
        });

        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel33.setText("6. Kesadaran");
        jLabel33.setName("jLabel33"); // NOI18N

        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel23.setText("7. Temperatur");
        jLabel23.setName("jLabel23"); // NOI18N

        jLabel34.setText("Skor :");
        jLabel34.setName("jLabel34"); // NOI18N

        jLabel26.setText("Skor :");
        jLabel26.setName("jLabel26"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Data CURB ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setPreferredSize(new java.awt.Dimension(559, 334));
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(300, 200));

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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "28-10-2025" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "28-10-2025" }));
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
        TCari.setPreferredSize(new java.awt.Dimension(315, 23));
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
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 265));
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
        FormInput.setPreferredSize(new java.awt.Dimension(870, 646));
        FormInput.setLayout(null);

        jLabel4.setText("No.Rawat :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 10, 75, 23);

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

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "28-10-2025" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(79, 40, 90, 23);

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
        jLabel16.setBounds(0, 40, 75, 23);

        Jam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        Jam.setName("Jam"); // NOI18N
        Jam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamKeyPressed(evt);
            }
        });
        FormInput.add(Jam);
        Jam.setBounds(173, 40, 62, 23);

        Menit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Menit.setName("Menit"); // NOI18N
        Menit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenitKeyPressed(evt);
            }
        });
        FormInput.add(Menit);
        Menit.setBounds(238, 40, 62, 23);

        Detik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Detik.setName("Detik"); // NOI18N
        Detik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DetikKeyPressed(evt);
            }
        });
        FormInput.add(Detik);
        Detik.setBounds(303, 40, 62, 23);

        ChkKejadian.setBorder(null);
        ChkKejadian.setSelected(true);
        ChkKejadian.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkKejadian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setName("ChkKejadian"); // NOI18N
        FormInput.add(ChkKejadian);
        ChkKejadian.setBounds(368, 40, 23, 23);

        jLabel18.setText("Petugas / Dokter :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(420, 40, 110, 23);

        NmPeg.setEditable(false);
        NmPeg.setName("NmPeg"); // NOI18N
        FormInput.add(NmPeg);
        NmPeg.setBounds(620, 40, 187, 23);

        KdPeg.setEditable(false);
        KdPeg.setHighlighter(null);
        KdPeg.setName("KdPeg"); // NOI18N
        KdPeg.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdPegKeyPressed(evt);
            }
        });
        FormInput.add(KdPeg);
        KdPeg.setBounds(540, 40, 70, 23);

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
        btnPetugas.setBounds(810, 40, 28, 23);

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(625, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(689, 10, 140, 23);

        cmbSkor1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        cmbSkor1.setName("cmbSkor1"); // NOI18N
        cmbSkor1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor1ItemStateChanged(evt);
            }
        });
        cmbSkor1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbSkor1KeyPressed(evt);
            }
        });
        FormInput.add(cmbSkor1);
        cmbSkor1.setBounds(600, 440, 115, 23);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel17.setText("2. Urea | Kadar urea darah >7 mmol/L (setara dengan BUN ≥20 mg/dL atau Ureum ≥40 mg/dL)");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(40, 470, 550, 23);

        cmbSkor2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        cmbSkor2.setName("cmbSkor2"); // NOI18N
        cmbSkor2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor2ItemStateChanged(evt);
            }
        });
        cmbSkor2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbSkor2KeyPressed(evt);
            }
        });
        FormInput.add(cmbSkor2);
        cmbSkor2.setBounds(600, 470, 115, 23);

        Skor1.setEditable(false);
        Skor1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor1.setText("0");
        Skor1.setFocusTraversalPolicyProvider(true);
        Skor1.setName("Skor1"); // NOI18N
        Skor1.setOpaque(true);
        FormInput.add(Skor1);
        Skor1.setBounds(790, 440, 44, 23);

        jLabel20.setText("Skor :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(730, 440, 50, 23);

        jLabel22.setText("Skor :");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(730, 470, 50, 23);

        Skor2.setEditable(false);
        Skor2.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor2.setText("0");
        Skor2.setFocusTraversalPolicyProvider(true);
        Skor2.setName("Skor2"); // NOI18N
        Skor2.setOpaque(true);
        FormInput.add(Skor2);
        Skor2.setBounds(790, 470, 44, 23);

        cmbSkor3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        cmbSkor3.setName("cmbSkor3"); // NOI18N
        cmbSkor3.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor3ItemStateChanged(evt);
            }
        });
        cmbSkor3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbSkor3KeyPressed(evt);
            }
        });
        FormInput.add(cmbSkor3);
        cmbSkor3.setBounds(600, 500, 115, 23);

        Skor3.setEditable(false);
        Skor3.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor3.setText("0");
        Skor3.setFocusTraversalPolicyProvider(true);
        Skor3.setName("Skor3"); // NOI18N
        Skor3.setOpaque(true);
        FormInput.add(Skor3);
        Skor3.setBounds(790, 500, 44, 23);

        jLabel27.setText("Rekomendasi :");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(220, 590, 100, 23);

        TotalSkor.setEditable(false);
        TotalSkor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TotalSkor.setText("0");
        TotalSkor.setFocusTraversalPolicyProvider(true);
        TotalSkor.setName("TotalSkor"); // NOI18N
        FormInput.add(TotalSkor);
        TotalSkor.setBounds(100, 590, 110, 23);

        ParameterSkor.setEditable(false);
        ParameterSkor.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        ParameterSkor.setFocusTraversalPolicyProvider(true);
        ParameterSkor.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ParameterSkor.setName("ParameterSkor"); // NOI18N
        FormInput.add(ParameterSkor);
        ParameterSkor.setBounds(330, 590, 500, 23);

        jLabel28.setText("Uji mental  berdasarkan Tata Laksana Pneumonia Pada Dewasa :  ");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(0, 80, 350, 23);

        cmbSkor4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        cmbSkor4.setName("cmbSkor4"); // NOI18N
        cmbSkor4.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor4ItemStateChanged(evt);
            }
        });
        cmbSkor4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbSkor4KeyPressed(evt);
            }
        });
        FormInput.add(cmbSkor4);
        cmbSkor4.setBounds(600, 530, 115, 23);

        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel24.setText("3. Respiratory Rate > 30/Minutes");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(40, 500, 540, 23);

        cmbSkor5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        cmbSkor5.setName("cmbSkor5"); // NOI18N
        cmbSkor5.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor5ItemStateChanged(evt);
            }
        });
        cmbSkor5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbSkor5KeyPressed(evt);
            }
        });
        FormInput.add(cmbSkor5);
        cmbSkor5.setBounds(600, 560, 115, 23);

        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel25.setText("4. Blood Presure | Tekanan sistolik <90 mmHg atau tekanan diastolik ≤60 mmHg");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(40, 530, 540, 23);

        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel29.setText("5. Age ≥65 tahun");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(40, 560, 490, 23);

        jLabel30.setText("Skor :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(730, 500, 50, 23);

        jLabel31.setText("Skor :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(730, 530, 50, 23);

        jLabel32.setText("Skor :");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(730, 560, 50, 23);

        Skor4.setEditable(false);
        Skor4.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor4.setText("0");
        Skor4.setFocusTraversalPolicyProvider(true);
        Skor4.setName("Skor4"); // NOI18N
        Skor4.setOpaque(true);
        FormInput.add(Skor4);
        Skor4.setBounds(790, 530, 44, 23);

        Skor5.setEditable(false);
        Skor5.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor5.setText("0");
        Skor5.setFocusTraversalPolicyProvider(true);
        Skor5.setName("Skor5"); // NOI18N
        Skor5.setOpaque(true);
        FormInput.add(Skor5);
        Skor5.setBounds(790, 560, 44, 23);

        jLabel35.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel35.setText("1. Confusion | Adanya gangguan kesadaran baru (misalnya GCS ≤14 atau Abbreviated Mental Test <8)");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(40, 440, 550, 23);

        jLabel36.setText("Total Skor :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(20, 590, 75, 23);

        jLabel37.setText("Parameter :");
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(0, 420, 75, 23);

        jLabel38.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel38.setText("1. Umur");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(40, 100, 550, 23);

        jLabel39.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel39.setText("2. Tanggal Lahir");
        jLabel39.setName("jLabel39"); // NOI18N
        FormInput.add(jLabel39);
        jLabel39.setBounds(40, 130, 550, 23);

        jLabel40.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel40.setText("3. Waktu ( Untuk jam terdekat )");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(40, 160, 540, 23);

        jLabel41.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel41.setText("4. Tahun Sekarang");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(40, 190, 540, 23);

        jLabel42.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel42.setText("5. Nama Rumah Sakit");
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(40, 220, 490, 23);

        cmbSkor8.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor8.setName("cmbSkor8"); // NOI18N
        cmbSkor8.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor8ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor8);
        cmbSkor8.setBounds(600, 100, 115, 23);

        cmbSkor9.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor9.setName("cmbSkor9"); // NOI18N
        cmbSkor9.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor9ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor9);
        cmbSkor9.setBounds(600, 130, 115, 23);

        Skor8.setEditable(false);
        Skor8.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor8.setText("0");
        Skor8.setFocusTraversalPolicyProvider(true);
        Skor8.setName("Skor8"); // NOI18N
        Skor8.setOpaque(true);
        FormInput.add(Skor8);
        Skor8.setBounds(790, 100, 44, 23);

        jLabel43.setText("Skor :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(730, 100, 50, 23);

        jLabel44.setText("Skor :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(730, 130, 50, 23);

        Skor9.setEditable(false);
        Skor9.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor9.setText("0");
        Skor9.setFocusTraversalPolicyProvider(true);
        Skor9.setName("Skor9"); // NOI18N
        Skor9.setOpaque(true);
        FormInput.add(Skor9);
        Skor9.setBounds(790, 130, 44, 23);

        cmbSkor10.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor10.setName("cmbSkor10"); // NOI18N
        cmbSkor10.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor10ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor10);
        cmbSkor10.setBounds(600, 160, 115, 23);

        Skor10.setEditable(false);
        Skor10.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor10.setText("0");
        Skor10.setFocusTraversalPolicyProvider(true);
        Skor10.setName("Skor10"); // NOI18N
        Skor10.setOpaque(true);
        FormInput.add(Skor10);
        Skor10.setBounds(790, 160, 44, 23);

        cmbSkor11.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor11.setName("cmbSkor11"); // NOI18N
        cmbSkor11.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor11ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor11);
        cmbSkor11.setBounds(600, 190, 115, 23);

        cmbSkor12.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor12.setName("cmbSkor12"); // NOI18N
        cmbSkor12.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor12ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor12);
        cmbSkor12.setBounds(600, 220, 115, 23);

        jLabel45.setText("Skor :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(730, 160, 50, 23);

        jLabel46.setText("Skor :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(730, 190, 50, 23);

        jLabel47.setText("Skor :");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(730, 220, 50, 23);

        Skor11.setEditable(false);
        Skor11.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor11.setText("0");
        Skor11.setFocusTraversalPolicyProvider(true);
        Skor11.setName("Skor11"); // NOI18N
        Skor11.setOpaque(true);
        FormInput.add(Skor11);
        Skor11.setBounds(790, 190, 44, 23);

        Skor12.setEditable(false);
        Skor12.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor12.setText("0");
        Skor12.setFocusTraversalPolicyProvider(true);
        Skor12.setName("Skor12"); // NOI18N
        Skor12.setOpaque(true);
        FormInput.add(Skor12);
        Skor12.setBounds(790, 220, 44, 23);

        jLabel48.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel48.setText("6. Dapat mengidentifikasi dua orang (misalnya  dokter, perawat)");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(40, 250, 550, 23);

        jLabel49.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel49.setText("7. Alamat rumah ");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(40, 280, 550, 23);

        jLabel50.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel50.setText("8. Tanggal kemerdekaan ");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(40, 310, 540, 23);

        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel51.setText("9. Nama raja/ presiden");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(40, 340, 540, 23);

        jLabel52.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel52.setText("10. Hitung mundur (mulai dari 20 kebelakang) ");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(40, 370, 490, 23);

        cmbSkor13.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor13.setName("cmbSkor13"); // NOI18N
        cmbSkor13.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor13ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor13);
        cmbSkor13.setBounds(600, 250, 115, 23);

        cmbSkor14.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor14.setName("cmbSkor14"); // NOI18N
        cmbSkor14.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor14ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor14);
        cmbSkor14.setBounds(600, 280, 115, 23);

        Skor13.setEditable(false);
        Skor13.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor13.setText("0");
        Skor13.setFocusTraversalPolicyProvider(true);
        Skor13.setName("Skor13"); // NOI18N
        Skor13.setOpaque(true);
        FormInput.add(Skor13);
        Skor13.setBounds(790, 250, 44, 23);

        jLabel53.setText("Skor :");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(730, 250, 50, 23);

        jLabel54.setText("Skor :");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(730, 280, 50, 23);

        Skor14.setEditable(false);
        Skor14.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor14.setText("0");
        Skor14.setFocusTraversalPolicyProvider(true);
        Skor14.setName("Skor14"); // NOI18N
        Skor14.setOpaque(true);
        FormInput.add(Skor14);
        Skor14.setBounds(790, 280, 44, 23);

        cmbSkor15.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor15.setName("cmbSkor15"); // NOI18N
        cmbSkor15.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor15ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor15);
        cmbSkor15.setBounds(600, 310, 115, 23);

        Skor15.setEditable(false);
        Skor15.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor15.setText("0");
        Skor15.setFocusTraversalPolicyProvider(true);
        Skor15.setName("Skor15"); // NOI18N
        Skor15.setOpaque(true);
        FormInput.add(Skor15);
        Skor15.setBounds(790, 310, 44, 23);

        cmbSkor16.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor16.setName("cmbSkor16"); // NOI18N
        cmbSkor16.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor16ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor16);
        cmbSkor16.setBounds(600, 340, 115, 23);

        cmbSkor17.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Salah", "Benar" }));
        cmbSkor17.setName("cmbSkor17"); // NOI18N
        cmbSkor17.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbSkor17ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbSkor17);
        cmbSkor17.setBounds(600, 370, 115, 23);

        jLabel55.setText("Skor :");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(730, 310, 50, 23);

        jLabel56.setText("Skor :");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(730, 340, 50, 23);

        jLabel57.setText("Skor :");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(730, 370, 50, 23);

        Skor16.setEditable(false);
        Skor16.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor16.setText("0");
        Skor16.setFocusTraversalPolicyProvider(true);
        Skor16.setName("Skor16"); // NOI18N
        Skor16.setOpaque(true);
        FormInput.add(Skor16);
        Skor16.setBounds(790, 340, 44, 23);

        Skor17.setEditable(false);
        Skor17.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        Skor17.setText("0");
        Skor17.setFocusTraversalPolicyProvider(true);
        Skor17.setName("Skor17"); // NOI18N
        Skor17.setOpaque(true);
        FormInput.add(Skor17);
        Skor17.setBounds(790, 370, 44, 23);

        jLabel58.setText("Total Skor :");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(705, 400, 75, 23);

        TotalSkor1.setEditable(false);
        TotalSkor1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TotalSkor1.setText("0");
        TotalSkor1.setFocusTraversalPolicyProvider(true);
        TotalSkor1.setName("TotalSkor1"); // NOI18N
        FormInput.add(TotalSkor1);
        TotalSkor1.setBounds(790, 400, 44, 23);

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
        try {
            // 1. Validasi pasien
            if(TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")){
                Valid.textKosong(TNoRw,"pasien");
                return;
            }

            // 2. Validasi petugas
            if(KdPeg.getText().trim().equals("") || NmPeg.getText().trim().equals("")){
                Valid.textKosong(KdPeg,"Petugas / Dokter");
                return;
            }

            // 3. Array skor untuk validasi
            TextBox[] skorFields = {Skor1, Skor2, Skor3, Skor4, Skor5,
                                    Skor8, Skor9, Skor10, Skor11, Skor12,
                                    Skor13, Skor14, Skor15, Skor16, Skor17};

            // Loop validasi semua skor
            for(int i=0; i<skorFields.length; i++){
                if(skorFields[i].getText().trim().equals("")){
                    Valid.textKosong(skorFields[i], "Skor " + (i < 5 ? (i+1) : (i+4)));
                    return;
                }
            }
            
            if(Sequel.menyimpantf("pemantauan_crub","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","Data",36,new String[]{
                TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                cmbSkor1.getSelectedItem().toString(),Skor1.getText(),cmbSkor2.getSelectedItem().toString(),Skor2.getText(),
                cmbSkor3.getSelectedItem().toString(),Skor3.getText(),cmbSkor4.getSelectedItem().toString(),Skor4.getText(),
                cmbSkor5.getSelectedItem().toString(),Skor5.getText(),TotalSkor.getText(),ParameterSkor.getText(),
                cmbSkor8.getSelectedItem().toString(), Skor8.getText(),
                cmbSkor9.getSelectedItem().toString(), Skor9.getText(),
                cmbSkor10.getSelectedItem().toString(), Skor10.getText(),
                cmbSkor11.getSelectedItem().toString(), Skor11.getText(),
                cmbSkor12.getSelectedItem().toString(), Skor12.getText(),
                cmbSkor13.getSelectedItem().toString(), Skor13.getText(),
                cmbSkor14.getSelectedItem().toString(), Skor14.getText(),
                cmbSkor15.getSelectedItem().toString(), Skor15.getText(),
                cmbSkor16.getSelectedItem().toString(), Skor16.getText(),
                cmbSkor17.getSelectedItem().toString(), Skor17.getText(),TotalSkor1.getText(),
                KdPeg.getText()
            })==true){
                tabMode.addRow(new String[]{
                    TNoRw.getText(),TNoRM.getText(),TPasien.getText(),Umur.getText(),JK.getText(),TglLahir.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                    cmbSkor1.getSelectedItem().toString(),Skor1.getText(),cmbSkor2.getSelectedItem().toString(),Skor2.getText(),cmbSkor3.getSelectedItem().toString(),Skor3.getText(),cmbSkor4.getSelectedItem().toString(),Skor4.getText(),
                    cmbSkor5.getSelectedItem().toString(),Skor5.getText(),TotalSkor.getText(),ParameterSkor.getText(),
                    cmbSkor8.getSelectedItem().toString(), Skor8.getText(),
                    cmbSkor9.getSelectedItem().toString(), Skor9.getText(),
                    cmbSkor10.getSelectedItem().toString(), Skor10.getText(),
                    cmbSkor11.getSelectedItem().toString(), Skor11.getText(),
                    cmbSkor12.getSelectedItem().toString(), Skor12.getText(),
                    cmbSkor13.getSelectedItem().toString(), Skor13.getText(),
                    cmbSkor14.getSelectedItem().toString(), Skor14.getText(),
                    cmbSkor15.getSelectedItem().toString(), Skor15.getText(),
                    cmbSkor16.getSelectedItem().toString(), Skor16.getText(),
                    cmbSkor17.getSelectedItem().toString(), Skor17.getText(),TotalSkor1.getText(),
                    KdPeg.getText(),NmPeg.getText()
                });
                LCount.setText(""+tabMode.getRowCount());
                emptTeks();
            }   
        } catch(Exception e){
        System.out.println("Error BtnSimpan: "+e);
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,cmbSkor6,BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        ChkInput.setSelected(true);
        isForm(); 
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
                if(KdPeg.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString())){
                    hapus();
                }else{
                    JOptionPane.showMessageDialog(null,"Hanya bisa dihapus oleh petugas / dokter yang bersangkutan..!!");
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
            // Generate HTML report untuk CRUB65
            String htmlContent = generateCurb65Report();

            // Buat file sementara
            File tempFile = File.createTempFile("crub65_report", ".html");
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

    private String generateCurb65Report() {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n")
            .append("<html>\n")
            .append("<head>\n")
            .append("    <meta charset='UTF-8'>\n")
            .append("    <title>Data Pemantauan CURB-65</title>\n")
            .append("    <style>\n")
            .append(getReportCSS()) // gunakan CSS yang sama seperti Ramsay (method sudah ada)
            .append("    </style>\n")
            .append("</head>\n")
            .append("<body>\n")
            .append("    <div class='report-container'>\n")
            .append(generateHeaderCurb65())
            .append(generateDataTableCurb65())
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

    private String generateHeaderCurb65() {
        StringBuilder header = new StringBuilder();
        header.append("<div class='header'>\n")
              .append("    <div class='header-top'>\n")
              .append("        <img src='data:image/png;base64,").append(getLogoBase64()).append("' class='logo' alt='Logo'>\n")
              .append("        <div class='company-name'>\n")
              .append("            <h1 class='company-title'>").append(akses.getnamars()).append("</h1>\n")
              .append("        </div>\n")
              .append("        <div class='hospital-info'>\n")
              .append("            ").append(akses.getalamatrs()).append("<br>\n")
              .append("            ").append(akses.getkabupatenrs()).append(", ").append(akses.getpropinsirs()).append("<br>\n")
              .append("            Email: ").append(akses.getemailrs()).append("<br>\n")
              .append("            Telp: ").append(akses.getkontakrs()).append("\n")
              .append("        </div>\n")
              .append("    </div>\n")
              .append("    <hr class='header-divider'>\n")
              .append("    <div class='report-title'>Data Pemantauan CURB-65</div>\n")
              .append("    <div class='date-range'>Periode: ").append(DTPCari1.getSelectedItem()).append(" s.d ").append(DTPCari2.getSelectedItem()).append("</div>\n")
              .append("</div>\n");
        return header.toString();
    }

    private String generateDataTableCurb65() {
    StringBuilder table = new StringBuilder();
    String sql = buildQueryCurb65();

    table.append("<table class='data-table'>\n")
         .append("  <thead>\n")
         .append("    <tr>\n")
         .append("      <th>No</th><th>No. Rawat</th><th>No. RM</th><th>Nama Pasien</th><th>Umur</th><th>JK</th><th>Tgl.Lahir</th>\n")
         .append("      <th>Tanggal</th><th>Confusion</th><th>Skor Confusion</th>\n")
         .append("      <th>Urea</th><th>Skor Urea</th>\n")
         .append("      <th>Respiratory Rate</th><th>Skor RR</th>\n")
         .append("      <th>Blood Pressure</th><th>Skor BP</th>\n")
         .append("      <th>Age</th><th>Skor Age</th>\n")
         .append("      <th>Total Skor</th><th>Rekomendasi</th>\n")
         .append("      <th>Petugas</th>\n")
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
                 .append("      <td>").append(rs.getString("confusion")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_confusion")).append("</td>\n")
                 .append("      <td>").append(rs.getString("urea")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_urea")).append("</td>\n")
                 .append("      <td>").append(rs.getString("respiratory")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_respiratory")).append("</td>\n")
                 .append("      <td>").append(rs.getString("blood")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_blood")).append("</td>\n")
                 .append("      <td>").append(rs.getString("age")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_age")).append("</td>\n")
                 .append("      <td>").append(rs.getString("skor_total")).append("</td>\n")
                 .append("      <td>").append(rs.getString("parameter_total")).append("</td>\n")                 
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
    
    // Method untuk mengkonversi format tanggal
private String convertDateFormat(String dateFromDTP) {
    try {
        // Parsing dari format DD-MM-YYYY ke YYYY-MM-DD
        SimpleDateFormat inputFormat = new SimpleDateFormat("dd-MM-yyyy");
        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = inputFormat.parse(dateFromDTP);
        return outputFormat.format(date);
    } catch (ParseException e) {
        System.out.println("Error parsing date: " + dateFromDTP);
        e.printStackTrace();
        return dateFromDTP; // Return original jika error
    }
}


    // Method buildQueryCurb65 yang sudah diperbaiki
private String buildQueryCurb65() {
    // Konversi format tanggal
    String startDate = convertDateFormat(DTPCari1.getSelectedItem().toString());
    String endDate = convertDateFormat(DTPCari2.getSelectedItem().toString());
    
    // Debug print
    //System.out.println("DEBUG - Original Start Date: " + DTPCari1.getSelectedItem());
    //System.out.println("DEBUG - Converted Start Date: " + startDate);
    //System.out.println("DEBUG - Original End Date: " + DTPCari2.getSelectedItem());
    //System.out.println("DEBUG - Converted End Date: " + endDate);
    
    String baseQuery = "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
        "reg_periksa.umurdaftar, reg_periksa.sttsumur, pasien.jk, pasien.tgl_lahir, " +
        "pemantauan_crub.tanggal, " +
        "pemantauan_crub.confusion, pemantauan_crub.skor_confusion, " +
        "pemantauan_crub.urea, pemantauan_crub.skor_urea, " +
        "pemantauan_crub.respiratory, pemantauan_crub.skor_respiratory, " +
        "pemantauan_crub.blood, pemantauan_crub.skor_blood, " +
        "pemantauan_crub.age, pemantauan_crub.skor_age, " +
        "pemantauan_crub.skor_total, pemantauan_crub.parameter_total, " +
        "pemantauan_crub.nip, pegawai.nama " +
        "FROM pemantauan_crub " +
        "INNER JOIN reg_periksa ON pemantauan_crub.no_rawat = reg_periksa.no_rawat " +
        "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
        "INNER JOIN pegawai ON pemantauan_crub.nip = pegawai.nik " +
        "WHERE DATE(pemantauan_crub.tanggal) BETWEEN '" + startDate + "' AND '" + endDate + "'";

    if (!TCari.getText().trim().equals("")) {
        baseQuery += " AND (reg_periksa.no_rawat LIKE '%" + TCari.getText().trim() + "%' OR " +
            "pasien.no_rkm_medis LIKE '%" + TCari.getText().trim() + "%' OR " +
            "pasien.nm_pasien LIKE '%" + TCari.getText().trim() + "%' OR " +
            "pemantauan_crub.nip LIKE '%" + TCari.getText().trim() + "%' OR " +
            "pegawai.nama LIKE '%" + TCari.getText().trim() + "%')";
    }

    baseQuery += " ORDER BY pemantauan_crub.tanggal";
    
    //System.out.println("DEBUG - Final Query: " + baseQuery);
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

    private void KdPegKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdPegKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            NmPeg.setText(Sequel.CariPegawai(KdPeg.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Detik.requestFocus();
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
        Valid.pindah(evt,Detik,cmbSkor1);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnPemantauanCurbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnPemantauanCurbActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kelurahanpj",Sequel.cariIsi("select kelurahanpj from pasien where no_rkm_medis=?",TNoRM.getText()));
            param.put("kecamatanpj",Sequel.cariIsi("select kecamatanpj from pasien where no_rkm_medis=?",TNoRM.getText()));
            param.put("tgllahir",Sequel.cariIsi("select date_format(tgl_lahir,'%d/%m/%Y') from pasien where no_rkm_medis=?",TNoRM.getText()));
            param.put("tglperiksa",Sequel.cariIsi("select date_format(tgl_perawatan,'%d/%m/%Y') from pemeriksaan_ralan where no_rawat=?",TNoRw.getText()));
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+NmPeg.getText()+"\nID "+(finger.equals("")?KdPeg.getText():finger)+"\n"+Tanggal.getSelectedItem());  
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
                    Valid.MyReportqry("rptFormulirCatatanObservasiCurbScore.jasper","report","::[ Formulir CURB ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tmp_lahir,pasien.tgl_lahir,pemantauan_crub.tanggal,pemantauan_crub.confusion,pemantauan_crub.skor_confusion,pemantauan_crub.urea,"+
                    "pemantauan_crub.skor_urea,pemantauan_crub.respiratory,pemantauan_crub.skor_respiratory,pemantauan_crub.blood,"+
                    "pemantauan_crub.skor_blood,pemantauan_crub.age,pemantauan_crub.skor_age,"+
                    "pemantauan_crub.skor_total,pemantauan_crub.parameter_total,"+
                    "pemantauan_crub.confusion8,pemantauan_crub.skor_confusion8,pemantauan_crub.confusion9,pemantauan_crub.skor_confusion9,"+
                    "pemantauan_crub.confusion10,pemantauan_crub.skor_confusion10,pemantauan_crub.confusion11,pemantauan_crub.skor_confusion11,"+
                    "pemantauan_crub.confusion12,pemantauan_crub.skor_confusion12,pemantauan_crub.confusion13,pemantauan_crub.skor_confusion13,"+
                    "pemantauan_crub.confusion14,pemantauan_crub.skor_confusion14,pemantauan_crub.confusion15,pemantauan_crub.skor_confusion15,"+
                    "pemantauan_crub.confusion16,pemantauan_crub.skor_confusion16,pemantauan_crub.confusion17,pemantauan_crub.skor_confusion17,"+
                    "pemantauan_crub.total_skor2,pemantauan_crub.nip,"+
                    "pegawai.nama,date_format(pasien.tgl_lahir,'%d-%m-%Y') as lahir "+
                    "from pemantauan_crub inner join reg_periksa on pemantauan_crub.no_rawat=reg_periksa.no_rawat inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join pegawai on pemantauan_crub.nip=pegawai.nik where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnPemantauanCurbActionPerformed

    private void cmbSkor1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbSkor1KeyPressed
        Valid.pindah(evt,btnPetugas,cmbSkor2);
    }//GEN-LAST:event_cmbSkor1KeyPressed

    private void cmbSkor2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbSkor2KeyPressed
        Valid.pindah(evt, cmbSkor1, cmbSkor3);
    }//GEN-LAST:event_cmbSkor2KeyPressed

    private void cmbSkor3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbSkor3KeyPressed
        Valid.pindah(evt, cmbSkor2,cmbSkor4);
    }//GEN-LAST:event_cmbSkor3KeyPressed

    private void cmbSkor1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor1ItemStateChanged
        setSkor(cmbSkor1, Skor1);
        isjml();
        isHitung();
    }//GEN-LAST:event_cmbSkor1ItemStateChanged

    private void cmbSkor2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor2ItemStateChanged
        setSkor(cmbSkor2, Skor2);
        isjml();
        isHitung();
    }//GEN-LAST:event_cmbSkor2ItemStateChanged

    private void cmbSkor3ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor3ItemStateChanged
        setSkor(cmbSkor3, Skor3);
        isjml();
        isHitung();
    }//GEN-LAST:event_cmbSkor3ItemStateChanged

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnHapus, BtnPrint);
        }
    }//GEN-LAST:event_BtnEditKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        // Cek TNoRw & TPasien
        if(TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw, "pasien");
            return;
        }

        // Cek KdPetugas & NmPetugas
        if(KdPeg.getText().trim().equals("") || NmPeg.getText().trim().equals("")){
            Valid.textKosong(KdPeg, "Petugas / Dokter");
            return;
        }

        // Array skor 1–5 dan 8–17
        TextBox[] skorFields = {Skor1, Skor2, Skor3, Skor4, Skor5, 
                                Skor8, Skor9, Skor10, Skor11, Skor12, 
                                Skor13, Skor14, Skor15, Skor16, Skor17};

        // Loop untuk cek semua skor
        for (int i = 0; i < skorFields.length; i++) {
            if (skorFields[i].getText().trim().equals("")) {
                Valid.textKosong(skorFields[i], "Skor " + (i < 5 ? (i+1) : (i+4)));
                return;
            }
        }

        // Proses ganti / edit
        if(tbObat.getSelectedRow() > -1){
            if(akses.getkode().equals("Admin Utama")){
                ganti();
            } else {
                if(KdPeg.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString())){
                    ganti();
                } else {
                    JOptionPane.showMessageDialog(null,"Hanya bisa diganti oleh petugas / dokter yang bersangkutan..!!");
                }
            }
        } else {
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
        } 
    }//GEN-LAST:event_BtnEditActionPerformed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            tbObat.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void cmbSkor4ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor4ItemStateChanged
        setSkor(cmbSkor4, Skor4);
        isjml();
        isHitung();    
    }//GEN-LAST:event_cmbSkor4ItemStateChanged

    private void cmbSkor4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbSkor4KeyPressed
        Valid.pindah(evt, cmbSkor3,cmbSkor5);    // TODO add your handling code here:
    }//GEN-LAST:event_cmbSkor4KeyPressed

    private void cmbSkor5ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor5ItemStateChanged
        setSkor(cmbSkor5, Skor5);
        isjml();
        isHitung();    
    }//GEN-LAST:event_cmbSkor5ItemStateChanged

    private void cmbSkor5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbSkor5KeyPressed
        Valid.pindah(evt, cmbSkor4,cmbSkor6);   
    }//GEN-LAST:event_cmbSkor5KeyPressed

    private void cmbSkor6ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor6ItemStateChanged
        isjml();
        isHitung();
    }//GEN-LAST:event_cmbSkor6ItemStateChanged

    private void cmbSkor6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbSkor6KeyPressed
        Valid.pindah(evt, cmbSkor5,cmbSkor7);
    }//GEN-LAST:event_cmbSkor6KeyPressed

    private void cmbSkor7ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor7ItemStateChanged
        isjml();
        isHitung();
    }//GEN-LAST:event_cmbSkor7ItemStateChanged

    private void cmbSkor7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbSkor7KeyPressed
        Valid.pindah(evt, cmbSkor6,BtnSimpan);
    }//GEN-LAST:event_cmbSkor7KeyPressed

    private void cmbSkor8ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor8ItemStateChanged
        setSkor(cmbSkor8, Skor8);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor8ItemStateChanged

    private void cmbSkor12ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor12ItemStateChanged
        setSkor(cmbSkor12, Skor12);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor12ItemStateChanged

    private void cmbSkor11ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor11ItemStateChanged
        setSkor(cmbSkor11, Skor11);
        hitungTotalSkor2();// TODO add your handling code here:
    }//GEN-LAST:event_cmbSkor11ItemStateChanged

    private void cmbSkor10ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor10ItemStateChanged
        setSkor(cmbSkor10, Skor10);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor10ItemStateChanged

    private void cmbSkor9ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor9ItemStateChanged
        setSkor(cmbSkor9, Skor9);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor9ItemStateChanged

    private void cmbSkor13ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor13ItemStateChanged
        setSkor(cmbSkor13, Skor13);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor13ItemStateChanged

    private void cmbSkor14ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor14ItemStateChanged
        setSkor(cmbSkor14, Skor14);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor14ItemStateChanged

    private void cmbSkor15ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor15ItemStateChanged
        setSkor(cmbSkor15, Skor15);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor15ItemStateChanged

    private void cmbSkor16ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor16ItemStateChanged
        setSkor(cmbSkor16, Skor16);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor16ItemStateChanged

    private void cmbSkor17ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbSkor17ItemStateChanged
        setSkor(cmbSkor17, Skor17);
        hitungTotalSkor2();
    }//GEN-LAST:event_cmbSkor17ItemStateChanged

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
            RMPenilaianCURB dialog = new RMPenilaianCURB(new javax.swing.JFrame(), true);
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
    private widget.TextBox KdPeg;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnPemantauanCurb;
    private widget.TextBox NmPeg;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox ParameterSkor;
    private widget.ScrollPane Scroll;
    private widget.TextBox Skor1;
    private widget.TextBox Skor10;
    private widget.TextBox Skor11;
    private widget.TextBox Skor12;
    private widget.TextBox Skor13;
    private widget.TextBox Skor14;
    private widget.TextBox Skor15;
    private widget.TextBox Skor16;
    private widget.TextBox Skor17;
    private widget.TextBox Skor2;
    private widget.TextBox Skor3;
    private widget.TextBox Skor4;
    private widget.TextBox Skor5;
    private widget.TextBox Skor6;
    private widget.TextBox Skor7;
    private widget.TextBox Skor8;
    private widget.TextBox Skor9;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TglLahir;
    private widget.TextBox TotalSkor;
    private widget.TextBox TotalSkor1;
    private widget.TextBox Umur;
    private widget.Button btnPetugas;
    private widget.ComboBox cmbSkor1;
    private widget.ComboBox cmbSkor10;
    private widget.ComboBox cmbSkor11;
    private widget.ComboBox cmbSkor12;
    private widget.ComboBox cmbSkor13;
    private widget.ComboBox cmbSkor14;
    private widget.ComboBox cmbSkor15;
    private widget.ComboBox cmbSkor16;
    private widget.ComboBox cmbSkor17;
    private widget.ComboBox cmbSkor2;
    private widget.ComboBox cmbSkor3;
    private widget.ComboBox cmbSkor4;
    private widget.ComboBox cmbSkor5;
    private widget.ComboBox cmbSkor6;
    private widget.ComboBox cmbSkor7;
    private widget.ComboBox cmbSkor8;
    private widget.ComboBox cmbSkor9;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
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
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            if(TCari.getText().toString().trim().equals("")){
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,pemantauan_crub.tanggal,pemantauan_crub.confusion,pemantauan_crub.skor_confusion,pemantauan_crub.urea,"+
                    "pemantauan_crub.skor_urea,pemantauan_crub.respiratory,pemantauan_crub.skor_respiratory,pemantauan_crub.blood,"+
                    "pemantauan_crub.skor_blood,pemantauan_crub.age,pemantauan_crub.skor_age,"+
                    "pemantauan_crub.skor_total,pemantauan_crub.parameter_total,"+
                    "pemantauan_crub.confusion8,pemantauan_crub.skor_confusion8,pemantauan_crub.confusion9,pemantauan_crub.skor_confusion9,"+
                    "pemantauan_crub.confusion10,pemantauan_crub.skor_confusion10,pemantauan_crub.confusion11,pemantauan_crub.skor_confusion11,"+
                    "pemantauan_crub.confusion12,pemantauan_crub.skor_confusion12,pemantauan_crub.confusion13,pemantauan_crub.skor_confusion13,"+
                    "pemantauan_crub.confusion14,pemantauan_crub.skor_confusion14,pemantauan_crub.confusion15,pemantauan_crub.skor_confusion15,"+
                    "pemantauan_crub.confusion16,pemantauan_crub.skor_confusion16,pemantauan_crub.confusion17,pemantauan_crub.skor_confusion17,"+
                    "pemantauan_crub.total_skor2,pemantauan_crub.nip,pegawai.nama,date_format(pasien.tgl_lahir,'%d-%m-%Y') as lahir "+
                    "from pemantauan_crub inner join reg_periksa on pemantauan_crub.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join pegawai on pemantauan_crub.nip=pegawai.nik where "+
                    "pemantauan_crub.tanggal between ? and ? order by pemantauan_crub.tanggal ");
            }else{
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,pemantauan_crub.tanggal,pemantauan_crub.confusion,pemantauan_crub.skor_confusion,pemantauan_crub.urea,"+
                    "pemantauan_crub.skor_urea,pemantauan_crub.respiratory,pemantauan_crub.skor_respiratory,pemantauan_crub.blood,"+
                    "pemantauan_crub.skor_blood,pemantauan_crub.age,pemantauan_crub.skor_age,"+
                    "pemantauan_crub.skor_total,pemantauan_crub.parameter_total,"+
                    "pemantauan_crub.confusion8,pemantauan_crub.skor_confusion8,pemantauan_crub.confusion9,pemantauan_crub.skor_confusion9,"+
                    "pemantauan_crub.confusion10,pemantauan_crub.skor_confusion10,pemantauan_crub.confusion11,pemantauan_crub.skor_confusion11,"+
                    "pemantauan_crub.confusion12,pemantauan_crub.skor_confusion12,pemantauan_crub.confusion13,pemantauan_crub.skor_confusion13,"+
                    "pemantauan_crub.confusion14,pemantauan_crub.skor_confusion14,pemantauan_crub.confusion15,pemantauan_crub.skor_confusion15,"+
                    "pemantauan_crub.confusion16,pemantauan_crub.skor_confusion16,pemantauan_crub.confusion17,pemantauan_crub.skor_confusion17,"+
                    "pemantauan_crub.total_skor2,pemantauan_crub.nip,pegawai.nama,date_format(pasien.tgl_lahir,'%d-%m-%Y') as lahir "+
                    "from pemantauan_crub inner join reg_periksa on pemantauan_crub.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join pegawai on pemantauan_crub.nip=pegawai.nik "+
                    "where pemantauan_crub.tanggal between ? and ? and "+
                    "(reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? or pasien.nm_pasien like ? or pemantauan_crub.nip like ? or pegawai.nama like ?) "+
                    "order by pemantauan_crub.tanggal ");
            }

            try {
                if(TCari.getText().toString().trim().equals("")){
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
                        rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("umurdaftar")+" "+rs.getString("sttsumur"),rs.getString("jk"),rs.getString("tgl_lahir"),
                        rs.getString("tanggal"),rs.getString("confusion"),rs.getString("skor_confusion"),
                        rs.getString("urea"),rs.getString("skor_urea"),rs.getString("respiratory"),
                        rs.getString("skor_respiratory"),rs.getString("blood"),rs.getString("skor_blood"),
                        rs.getString("age"),rs.getString("skor_age"),rs.getString("skor_total"),rs.getString("parameter_total"),
                        rs.getString("confusion8"),rs.getString("skor_confusion8"),rs.getString("confusion9"),rs.getString("skor_confusion9"),
                        rs.getString("confusion10"),rs.getString("skor_confusion10"),rs.getString("confusion11"),rs.getString("skor_confusion11"),
                        rs.getString("confusion12"),rs.getString("skor_confusion12"),rs.getString("confusion13"),rs.getString("skor_confusion13"),
                        rs.getString("confusion14"),rs.getString("skor_confusion14"),rs.getString("confusion15"),rs.getString("skor_confusion15"),
                        rs.getString("confusion16"),rs.getString("skor_confusion16"),rs.getString("confusion17"),rs.getString("skor_confusion17"),
                        rs.getString("total_skor2"),rs.getString("nip"),rs.getString("nama")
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
    
    private void setSkor(ComboBox combo, TextBox field) {
        Object selected = combo.getSelectedItem();
        if (selected == null) return;

        field.setBackground(Color.WHITE);
        field.setForeground(new Color(50, 50, 50));

        String val = selected.toString();

        // Logika penentuan skor
        if (val.equalsIgnoreCase("Ya") || val.equalsIgnoreCase("Benar")) {
            field.setText("1");
        } else if (val.equalsIgnoreCase("Tidak") || val.equalsIgnoreCase("Salah")) {
            field.setText("0");
        } else {
            field.setText("");
        }
    }
    
    private void isjml(){
        if((!Skor1.getText().equals(""))&&(!Skor2.getText().equals(""))&&(!Skor3.getText().equals(""))&&(!Skor4.getText().equals(""))&&(!Skor5.getText().equals(""))){
            TotalSkor.setText(Valid.SetAngka2(
                    Double.parseDouble(Skor1.getText().trim())+
                    Double.parseDouble(Skor2.getText().trim())+
                    Double.parseDouble(Skor3.getText().trim())+
                    Double.parseDouble(Skor4.getText().trim())+
                    Double.parseDouble(Skor5.getText().trim())
            ));
        }
    }
    
    private void isHitung(){
        i=0;
        if(cmbSkor1.getSelectedItem().equals("<= 5")||cmbSkor1.getSelectedItem().equals(">= 35")){
            i++;
        }
        if(cmbSkor4.getSelectedItem().equals("<= 70")){
            i++;
        }
        if(cmbSkor5.getSelectedItem().equals(">= 140")||cmbSkor5.getSelectedItem().equals("<= 40")){
            i++;
        }

        int totalSkor = Integer.parseInt(TotalSkor.getText());

        if(totalSkor >= 4 && totalSkor <= 5){
            ParameterSkor.setText("Harus dipertimbangkan perawatan intensif");
        }else if(totalSkor >= 3){
            ParameterSkor.setText("Risiko kematian tinggi, tata laksana sebagai pneumonia berat");
        }else if(totalSkor == 2){
            ParameterSkor.setText("Risiko kematian sedang, pertimbangkan untuk dirawat");
        }else if(totalSkor >= 0 && totalSkor <= 1){
            ParameterSkor.setText("Risiko kematian rendah, dapat berobat jalan");
        }
    }
    
    private void hitungTotalSkor2() {
        try {
            int total = 0;

            // Ambil semua nilai dari Skor8 sampai Skor14
            total += Integer.parseInt(Skor8.getText().trim().isEmpty() ? "0" : Skor8.getText().trim());
            total += Integer.parseInt(Skor9.getText().trim().isEmpty() ? "0" : Skor9.getText().trim());
            total += Integer.parseInt(Skor10.getText().trim().isEmpty() ? "0" : Skor10.getText().trim());
            total += Integer.parseInt(Skor11.getText().trim().isEmpty() ? "0" : Skor11.getText().trim());
            total += Integer.parseInt(Skor12.getText().trim().isEmpty() ? "0" : Skor12.getText().trim());
            total += Integer.parseInt(Skor13.getText().trim().isEmpty() ? "0" : Skor13.getText().trim());
            total += Integer.parseInt(Skor14.getText().trim().isEmpty() ? "0" : Skor14.getText().trim());
            total += Integer.parseInt(Skor15.getText().trim().isEmpty() ? "0" : Skor15.getText().trim());
            total += Integer.parseInt(Skor16.getText().trim().isEmpty() ? "0" : Skor16.getText().trim());
            total += Integer.parseInt(Skor17.getText().trim().isEmpty() ? "0" : Skor17.getText().trim());

            TotalSkor1.setText(String.valueOf(total));

            // Logika otomatis ubah combo & skor1
            if (total > 8) {
                cmbSkor1.setSelectedIndex(0); // Tidak
                Skor1.setText("0");
            } else {
                cmbSkor1.setSelectedIndex(1); // Ya
                Skor1.setText("1");
            }

        } catch (NumberFormatException e) {
            System.err.println("Kesalahan format angka: " + e.getMessage());
        }
    }
    
    public void emptTeks() {
        // Set tanggal ke hari ini
        Tanggal.setDate(new Date());

        // Array untuk combo dan skor
        ComboBox[] combos = {cmbSkor1, cmbSkor2, cmbSkor3, cmbSkor4, cmbSkor5, 
                             cmbSkor8, cmbSkor9, cmbSkor10, 
                             cmbSkor11, cmbSkor12, cmbSkor13, cmbSkor14, cmbSkor15, 
                             cmbSkor16, cmbSkor17};

        TextBox[] skorFields = {Skor1, Skor2, Skor3, Skor4, Skor5, 
                                Skor8, Skor9, Skor10, 
                                Skor11, Skor12, Skor13, Skor14, Skor15, 
                                Skor16, Skor17};

        // Loop untuk reset semua combo & skor
        for (int i = 0; i < combos.length; i++) {
            combos[i].setSelectedIndex(0);  // set ke default (Tidak / Salah)
            skorFields[i].setText("0");     // set nilai skor 0
            skorFields[i].setBackground(Color.WHITE);
            skorFields[i].setForeground(new Color(50,50,50));
        }

        // Reset total dan parameter
        TotalSkor.setText("0");
        TotalSkor1.setText("0");
        ParameterSkor.setText("Rawat Jalan");

        // Fokus ke combo pertama
        cmbSkor8.requestFocus();
    }


    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            int row = tbObat.getSelectedRow(); // <-- pastikan ini ada
            
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            Umur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            
            cmbSkor1.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString());
            Skor1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());  
            cmbSkor2.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            Skor2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());  
            cmbSkor3.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            Skor3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            cmbSkor4.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            Skor4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            cmbSkor5.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            Skor5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            TotalSkor.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
            ParameterSkor.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());  
            
            // Skor 8–17
            TextBox[] skorFields = {Skor8, Skor9, Skor10, Skor11, Skor12, Skor13, Skor14, Skor15, Skor16, Skor17};
            ComboBox[] cmbFields = {cmbSkor8, cmbSkor9, cmbSkor10, cmbSkor11, cmbSkor12, cmbSkor13, cmbSkor14, cmbSkor15, cmbSkor16, cmbSkor17};

            for(int i=0; i<skorFields.length; i++){
                int colCmb = 19 + i*2;
                int colSkor = 20 + i*2;
                cmbFields[i].setSelectedItem(tbObat.getValueAt(row, colCmb) != null ? tbObat.getValueAt(row, colCmb).toString() : "Tidak");
                skorFields[i].setText(tbObat.getValueAt(row, colSkor) != null ? tbObat.getValueAt(row, colSkor).toString() : "0");
            }

            TotalSkor1.setText(tbObat.getValueAt(row,39) != null ? tbObat.getValueAt(row,39).toString() : "0");

            
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());  
            Jam.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString().substring(11,13));
            Menit.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString().substring(14,16));
            Detik.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString().substring(17,19));
        }
    }
    
    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,reg_periksa.tgl_registrasi,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis where reg_periksa.no_rawat=?");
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
            PanelInput.setPreferredSize(new Dimension(WIDTH,265));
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
        BtnSimpan.setEnabled(akses.getpemantauan_crub());
        BtnHapus.setEnabled(akses.getpemantauan_crub());
        BtnEdit.setEnabled(akses.getpemantauan_crub());
        BtnPrint.setEnabled(akses.getpemantauan_crub()); 
        if(akses.getjml2()>=1){
            KdPeg.setEditable(false);
            btnPetugas.setEnabled(false);
            KdPeg.setText(akses.getkode());;
            NmPeg.setText(Sequel.CariPegawai(KdPeg.getText()));
            if(NmPeg.getText().equals("")){
                KdPeg.setText("");
                JOptionPane.showMessageDialog(null,"User login cek kembali ...!!");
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
        if(Sequel.mengedittf("pemantauan_crub","tanggal=? and no_rawat=?","no_rawat=?,tanggal=?,confusion=?,skor_confusion=?,urea=?,"+
                "skor_urea=?,respiratory=?,skor_respiratory=?,blood=?,skor_blood=?,"+
                "age=?,skor_age=?,skor_total=?,"+
                "parameter_total=?,confusion8=?,skor_confusion8=?,confusion9=?,skor_confusion9=?,"+
                "confusion10=?,skor_confusion10=?,confusion11=?,skor_confusion11=?,confusion12=?,skor_confusion12=?,"+
                "confusion13=?,skor_confusion13=?,confusion14=?,skor_confusion14=?,confusion15=?,skor_confusion15=?,"+
                "confusion16=?,skor_confusion16=?,confusion17=?,skor_confusion17=?,total_skor2=?,nip=?",38,new String[]{
            TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            cmbSkor1.getSelectedItem().toString(),Skor1.getText(),cmbSkor2.getSelectedItem().toString(),Skor2.getText(),
            cmbSkor3.getSelectedItem().toString(),Skor3.getText(),cmbSkor4.getSelectedItem().toString(),Skor4.getText(),
            cmbSkor5.getSelectedItem().toString(),Skor5.getText(),TotalSkor.getText(),ParameterSkor.getText(),
            cmbSkor8.getSelectedItem().toString(),Skor8.getText(),cmbSkor9.getSelectedItem().toString(),Skor9.getText(),
            cmbSkor10.getSelectedItem().toString(),Skor10.getText(),cmbSkor11.getSelectedItem().toString(),Skor11.getText(),
            cmbSkor12.getSelectedItem().toString(),Skor12.getText(),cmbSkor13.getSelectedItem().toString(),Skor13.getText(),
            cmbSkor14.getSelectedItem().toString(),Skor14.getText(),cmbSkor15.getSelectedItem().toString(),Skor15.getText(),
            cmbSkor16.getSelectedItem().toString(),Skor16.getText(),cmbSkor17.getSelectedItem().toString(),Skor17.getText(),
            TotalSkor1.getText(),KdPeg.getText(),
            tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
            tbObat.setValueAt(Umur.getText(),tbObat.getSelectedRow(),3);
            tbObat.setValueAt(JK.getText(),tbObat.getSelectedRow(),4);
            tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),5);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),tbObat.getSelectedRow(),6);

            tbObat.setValueAt(cmbSkor1.getSelectedItem().toString(),tbObat.getSelectedRow(),7);
            tbObat.setValueAt(Skor1.getText(),tbObat.getSelectedRow(),8);
            tbObat.setValueAt(cmbSkor2.getSelectedItem().toString(),tbObat.getSelectedRow(),9);
            tbObat.setValueAt(Skor2.getText(),tbObat.getSelectedRow(),10);
            tbObat.setValueAt(cmbSkor3.getSelectedItem().toString(),tbObat.getSelectedRow(),11);
            tbObat.setValueAt(Skor3.getText(),tbObat.getSelectedRow(),12);
            tbObat.setValueAt(cmbSkor4.getSelectedItem().toString(),tbObat.getSelectedRow(),13);
            tbObat.setValueAt(Skor4.getText(),tbObat.getSelectedRow(),14);
            tbObat.setValueAt(cmbSkor5.getSelectedItem().toString(),tbObat.getSelectedRow(),15);
            tbObat.setValueAt(Skor5.getText(),tbObat.getSelectedRow(),16);
            tbObat.setValueAt(TotalSkor.getText(),tbObat.getSelectedRow(),17);            
            tbObat.setValueAt(ParameterSkor.getText(),tbObat.getSelectedRow(),18);

            tbObat.setValueAt(cmbSkor8.getSelectedItem().toString(),tbObat.getSelectedRow(),19);
            tbObat.setValueAt(Skor8.getText(),tbObat.getSelectedRow(),20);
            tbObat.setValueAt(cmbSkor9.getSelectedItem().toString(),tbObat.getSelectedRow(),21);
            tbObat.setValueAt(Skor9.getText(),tbObat.getSelectedRow(),22);
            tbObat.setValueAt(cmbSkor10.getSelectedItem().toString(),tbObat.getSelectedRow(),23);
            tbObat.setValueAt(Skor10.getText(),tbObat.getSelectedRow(),24);
            tbObat.setValueAt(cmbSkor11.getSelectedItem().toString(),tbObat.getSelectedRow(),25);
            tbObat.setValueAt(Skor11.getText(),tbObat.getSelectedRow(),26);
            tbObat.setValueAt(cmbSkor12.getSelectedItem().toString(),tbObat.getSelectedRow(),27);
            tbObat.setValueAt(Skor12.getText(),tbObat.getSelectedRow(),28);
            tbObat.setValueAt(cmbSkor13.getSelectedItem().toString(),tbObat.getSelectedRow(),29);
            tbObat.setValueAt(Skor13.getText(),tbObat.getSelectedRow(),30);
            tbObat.setValueAt(cmbSkor14.getSelectedItem().toString(),tbObat.getSelectedRow(),31);
            tbObat.setValueAt(Skor14.getText(),tbObat.getSelectedRow(),32);
            tbObat.setValueAt(cmbSkor15.getSelectedItem().toString(),tbObat.getSelectedRow(),33);
            tbObat.setValueAt(Skor15.getText(),tbObat.getSelectedRow(),34);
            tbObat.setValueAt(cmbSkor16.getSelectedItem().toString(),tbObat.getSelectedRow(),35);
            tbObat.setValueAt(Skor16.getText(),tbObat.getSelectedRow(),36);
            tbObat.setValueAt(cmbSkor17.getSelectedItem().toString(),tbObat.getSelectedRow(),37);
            tbObat.setValueAt(Skor17.getText(),tbObat.getSelectedRow(),38);
            tbObat.setValueAt(TotalSkor1.getText(),tbObat.getSelectedRow(),39);

            tbObat.setValueAt(KdPeg.getText(),tbObat.getSelectedRow(),40);
            tbObat.setValueAt(NmPeg.getText(),tbObat.getSelectedRow(),41);            
            emptTeks();
        }
    }
    
    private void hapus() {
        if(Sequel.queryu2tf("delete from pemantauan_crub where tanggal=? and no_rawat=?",2,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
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

