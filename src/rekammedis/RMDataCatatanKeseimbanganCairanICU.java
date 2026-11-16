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
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPetugas;
import grafikanalisa.grafiksqlcairan;
import java.awt.event.WindowAdapter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;


/**
 *
 * @author perpustakaan
 */
public final class RMDataCatatanKeseimbanganCairanICU extends javax.swing.JDialog {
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
    public RMDataCatatanKeseimbanganCairanICU(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir","Tanggal","Jam","Ket Input 1","Nilai Input 1",
            "Ket Input 2","Nilai Input 2","Ket Input 3","Nilai Input 3","Ket Input 4","Nilai Input 4","Ket Input 5","Nilai Input 5",
            "Ket Input Enteral","Nilai Enteral","Total Input","NGT","Urine","Feses","Drain","IWL","Total Output","Keseimbangan Cairan",
            "Total Keseimbangan Cairan","Keterangan","NIP","Nama Petugas"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 32; i++) {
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
                column.setPreferredWidth(50);
            }else if(i==9){
                column.setPreferredWidth(50);
            }else if(i==10){
                column.setPreferredWidth(50);
            }else if(i==11){
                column.setPreferredWidth(70);
            }else if(i==12){
                column.setPreferredWidth(50);
            }else if(i==13){
                column.setPreferredWidth(55);
            }else if(i==14){
                column.setPreferredWidth(50);
            }else if(i==15){
                column.setPreferredWidth(55);
            }else if(i==16){
                column.setPreferredWidth(50);
            }else if(i==17){
                column.setPreferredWidth(55);
            }else if(i==18){
                column.setPreferredWidth(50);
            }else if(i==19){
                column.setPreferredWidth(55);
            }else if(i==20){
                column.setPreferredWidth(50);
            }else if(i==21){
                column.setPreferredWidth(55);
            }else if(i==22){
                column.setPreferredWidth(50);
            }else if(i==23){
                column.setPreferredWidth(55);
            }else if(i==24){
                column.setPreferredWidth(50);
            }else if(i==25){
                column.setPreferredWidth(55);
            }else if(i==26){
                column.setPreferredWidth(50);      
            }else if(i==27){
                column.setPreferredWidth(120);
            }else if(i==28){
                column.setPreferredWidth(120);
            }else if(i==29){
                column.setPreferredWidth(200);
            }else if(i==30){
                column.setPreferredWidth(90);
            }else if(i==31){
                column.setPreferredWidth(150);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        In1.setDocument(new batasInput((int)150).getKata(In1));
        In2.setDocument(new batasInput((int)150).getKata(In2));
        In3.setDocument(new batasInput((int)150).getKata(In3));
        In4.setDocument(new batasInput((int)150).getKata(In4));
        In5.setDocument(new batasInput((int)150).getKata(In5));
        Ent.setDocument(new batasInput((int)150).getKata(Ent));
        NIP.setDocument(new batasInput((byte)20).getKata(NIP));
        Ni1.setDocument(new batasInput((byte)6).getOnlyAngka(Ni1));
        Ni2.setDocument(new batasInput((byte)6).getOnlyAngka(Ni2));
        Ni3.setDocument(new batasInput((byte)6).getOnlyAngka(Ni3));
        Ni4.setDocument(new batasInput((byte)6).getOnlyAngka(Ni4));
        Ni5.setDocument(new batasInput((byte)6).getOnlyAngka(Ni5));
        NiE.setDocument(new batasInput((byte)6).getOnlyAngka(NiE));
        TotalIn.setDocument(new batasInput((byte)7).getOnlyAngkaNegatif(TotalIn));
        Feses.setDocument(new batasInput((byte)6).getOnlyAngka(Feses));        
        Urine.setDocument(new batasInput((byte)6).getOnlyAngka(Urine));
        Drain.setDocument(new batasInput((byte)6).getOnlyAngka(Drain));
        NGT.setDocument(new batasInput((byte)6).getOnlyAngka(NGT));
        IWL.setDocument(new batasInput((byte)7).getOnlyAngka(IWL));
        TotalOut.setDocument(new batasInput((byte)7).getOnlyAngkaNegatif(TotalOut));
        Keseimbangan.setDocument(new batasInput((byte)7).getOnlyAngkaNegatif(Keseimbangan));
        TotalKeseimbangan.setDocument(new batasInput((byte)7).getOnlyAngkaNegatif(TotalKeseimbangan));
        TotalKeseimbanganSebelum.setDocument(new batasInput((byte)7).getOnlyAngkaNegatif(TotalKeseimbanganSebelum));
        Keterangan.setDocument(new batasInput((int)200).getKata(Keterangan)); 
        
        Ni1.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
        Ni2.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
        Ni3.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
        Ni4.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
        Ni5.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
        NiE.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
            
            Feses.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
            Urine.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
            Drain.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
            NGT.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
            IWL.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    isjml();
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    isjml();
                }
            });
        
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
        MnCatatanKeseimbanganCairan = new javax.swing.JMenuItem();
        ppGrafik = new javax.swing.JMenuItem();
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
        NIP = new widget.TextBox();
        NamaPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jLabel12 = new widget.Label();
        Ni1 = new widget.TextBox();
        jLabel17 = new widget.Label();
        jLabel22 = new widget.Label();
        NGT = new widget.TextBox();
        Drain = new widget.TextBox();
        jLabel24 = new widget.Label();
        Urine = new widget.TextBox();
        jLabel13 = new widget.Label();
        jLabel25 = new widget.Label();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel26 = new widget.Label();
        IWL = new widget.TextBox();
        jLabel28 = new widget.Label();
        Keseimbangan = new widget.TextBox();
        jLabel27 = new widget.Label();
        jLabel14 = new widget.Label();
        In1 = new widget.TextBox();
        jLabel15 = new widget.Label();
        jLabel30 = new widget.Label();
        jLabel31 = new widget.Label();
        In2 = new widget.TextBox();
        jLabel32 = new widget.Label();
        Ni2 = new widget.TextBox();
        jLabel33 = new widget.Label();
        jLabel34 = new widget.Label();
        In3 = new widget.TextBox();
        jLabel35 = new widget.Label();
        Ni3 = new widget.TextBox();
        jLabel36 = new widget.Label();
        jLabel37 = new widget.Label();
        In4 = new widget.TextBox();
        jLabel38 = new widget.Label();
        Ni4 = new widget.TextBox();
        jLabel39 = new widget.Label();
        jLabel40 = new widget.Label();
        In5 = new widget.TextBox();
        jLabel41 = new widget.Label();
        Ni5 = new widget.TextBox();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel42 = new widget.Label();
        jLabel43 = new widget.Label();
        Ent = new widget.TextBox();
        jLabel44 = new widget.Label();
        NiE = new widget.TextBox();
        jLabel20 = new widget.Label();
        Feses = new widget.TextBox();
        jLabel45 = new widget.Label();
        TotalIn = new widget.TextBox();
        jLabel46 = new widget.Label();
        TotalOut = new widget.TextBox();
        jLabel47 = new widget.Label();
        TotalKeseimbangan = new widget.TextBox();
        jLabel48 = new widget.Label();
        jSeparator4 = new javax.swing.JSeparator();
        scrollPane4 = new widget.ScrollPane();
        Keterangan = new widget.TextArea();
        jLabel49 = new widget.Label();
        jLabel50 = new widget.Label();
        TotalKeseimbanganSebelum = new widget.TextBox();
        jLabel51 = new widget.Label();
        ChkInput = new widget.CekBox();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnCatatanKeseimbanganCairan.setBackground(new java.awt.Color(255, 255, 254));
        MnCatatanKeseimbanganCairan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCatatanKeseimbanganCairan.setForeground(new java.awt.Color(50, 50, 50));
        MnCatatanKeseimbanganCairan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCatatanKeseimbanganCairan.setText("Formulir Catatan Keseimbangan Cairan");
        MnCatatanKeseimbanganCairan.setName("MnCatatanKeseimbanganCairan"); // NOI18N
        MnCatatanKeseimbanganCairan.setPreferredSize(new java.awt.Dimension(230, 26));
        MnCatatanKeseimbanganCairan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCatatanKeseimbanganCairanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCatatanKeseimbanganCairan);

        ppGrafik.setText("GrafikBalanceCairan");
        ppGrafik.setName("ppGrafik"); // NOI18N
        ppGrafik.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppGrafikActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppGrafik);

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Keseimbangan Cairan ICU ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 320));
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
        Tanggal.setBounds(74, 40, 90, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        FormInput.add(TNoRM);
        TNoRM.setBounds(212, 10, 112, 23);

        jLabel16.setText("Tanggal :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(0, 40, 70, 23);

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
        Jam.setBounds(168, 40, 62, 23);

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
        Menit.setBounds(233, 40, 62, 23);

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
        Detik.setBounds(298, 40, 62, 23);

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

        jLabel12.setText("Nilai  Input 1:");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(400, 90, 70, 23);

        Ni1.setFocusTraversalPolicyProvider(true);
        Ni1.setName("Ni1"); // NOI18N
        Ni1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Ni1KeyPressed(evt);
            }
        });
        FormInput.add(Ni1);
        Ni1.setBounds(480, 90, 80, 23);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel17.setText("Input :");
        jLabel17.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel17);
        jLabel17.setBounds(14, 70, 70, 23);

        jLabel22.setText("NGT :");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(590, 90, 60, 23);

        NGT.setFocusTraversalPolicyProvider(true);
        NGT.setName("NGT"); // NOI18N
        NGT.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NGTKeyPressed(evt);
            }
        });
        FormInput.add(NGT);
        NGT.setBounds(660, 90, 80, 23);

        Drain.setFocusTraversalPolicyProvider(true);
        Drain.setName("Drain"); // NOI18N
        Drain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DrainKeyPressed(evt);
            }
        });
        FormInput.add(Drain);
        Drain.setBounds(660, 180, 80, 23);

        jLabel24.setText("Drain :");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(610, 180, 40, 23);

        Urine.setFocusTraversalPolicyProvider(true);
        Urine.setName("Urine"); // NOI18N
        Urine.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                UrineKeyPressed(evt);
            }
        });
        FormInput.add(Urine);
        Urine.setBounds(660, 120, 80, 23);

        jLabel13.setText("Urine :");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(560, 120, 90, 23);

        jLabel25.setText("Output :");
        jLabel25.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel25.setName("jLabel25"); // NOI18N
        jLabel25.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel25);
        jLabel25.setBounds(580, 70, 50, 23);

        jSeparator2.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator2.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator2.setOrientation(javax.swing.SwingConstants.VERTICAL);
        jSeparator2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator2.setName("jSeparator2"); // NOI18N
        FormInput.add(jSeparator2);
        jSeparator2.setBounds(760, 70, 2, 240);

        jLabel26.setText("IWL :");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(610, 210, 40, 23);

        IWL.setFocusTraversalPolicyProvider(true);
        IWL.setName("IWL"); // NOI18N
        IWL.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                IWLKeyPressed(evt);
            }
        });
        FormInput.add(IWL);
        IWL.setBounds(660, 210, 80, 23);

        jLabel28.setText(":");
        jLabel28.setName("jLabel28"); // NOI18N
        jLabel28.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel28);
        jLabel28.setBounds(1000, 80, 20, 23);

        Keseimbangan.setFocusTraversalPolicyProvider(true);
        Keseimbangan.setName("Keseimbangan"); // NOI18N
        Keseimbangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeseimbanganKeyPressed(evt);
            }
        });
        FormInput.add(Keseimbangan);
        Keseimbangan.setBounds(1030, 80, 100, 23);

        jLabel27.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel27.setText("Keseimbangan Cairan");
        jLabel27.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel27.setName("jLabel27"); // NOI18N
        jLabel27.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel27);
        jLabel27.setBounds(770, 80, 140, 23);

        jLabel14.setText("Line 1 :");
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(0, 90, 62, 23);

        In1.setFocusTraversalPolicyProvider(true);
        In1.setName("In1"); // NOI18N
        In1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                In1KeyPressed(evt);
            }
        });
        FormInput.add(In1);
        In1.setBounds(140, 90, 240, 23);

        jLabel15.setText("Ket Input 1:");
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(60, 90, 70, 23);

        jLabel30.setText("Line 2 :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(0, 120, 62, 23);

        jLabel31.setText("Ket Input 2:");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(60, 120, 70, 23);

        In2.setFocusTraversalPolicyProvider(true);
        In2.setName("In2"); // NOI18N
        In2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                In2KeyPressed(evt);
            }
        });
        FormInput.add(In2);
        In2.setBounds(140, 120, 240, 23);

        jLabel32.setText("Nilai  Input 2:");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(400, 120, 70, 23);

        Ni2.setFocusTraversalPolicyProvider(true);
        Ni2.setName("Ni2"); // NOI18N
        Ni2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Ni2KeyPressed(evt);
            }
        });
        FormInput.add(Ni2);
        Ni2.setBounds(480, 120, 80, 23);

        jLabel33.setText("Line 3 :");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(0, 150, 62, 23);

        jLabel34.setText("Ket Input 3:");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(60, 150, 70, 23);

        In3.setFocusTraversalPolicyProvider(true);
        In3.setName("In3"); // NOI18N
        In3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                In3KeyPressed(evt);
            }
        });
        FormInput.add(In3);
        In3.setBounds(140, 150, 240, 23);

        jLabel35.setText("Nilai  Input 3:");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(400, 150, 70, 23);

        Ni3.setFocusTraversalPolicyProvider(true);
        Ni3.setName("Ni3"); // NOI18N
        Ni3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Ni3KeyPressed(evt);
            }
        });
        FormInput.add(Ni3);
        Ni3.setBounds(480, 150, 80, 23);

        jLabel36.setText("Line 4 :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(0, 180, 62, 23);

        jLabel37.setText("Ket Input 4:");
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(60, 180, 70, 23);

        In4.setFocusTraversalPolicyProvider(true);
        In4.setName("In4"); // NOI18N
        In4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                In4KeyPressed(evt);
            }
        });
        FormInput.add(In4);
        In4.setBounds(140, 180, 240, 23);

        jLabel38.setText("Nilai  Input 4:");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(400, 180, 70, 23);

        Ni4.setFocusTraversalPolicyProvider(true);
        Ni4.setName("Ni4"); // NOI18N
        Ni4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Ni4KeyPressed(evt);
            }
        });
        FormInput.add(Ni4);
        Ni4.setBounds(480, 180, 80, 23);

        jLabel39.setText("Line 5 :");
        jLabel39.setName("jLabel39"); // NOI18N
        FormInput.add(jLabel39);
        jLabel39.setBounds(0, 210, 62, 23);

        jLabel40.setText("Ket Input 5:");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(60, 210, 70, 23);

        In5.setFocusTraversalPolicyProvider(true);
        In5.setName("In5"); // NOI18N
        In5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                In5KeyPressed(evt);
            }
        });
        FormInput.add(In5);
        In5.setBounds(140, 210, 240, 23);

        jLabel41.setText("Nilai  Input 5:");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(400, 210, 70, 23);

        Ni5.setFocusTraversalPolicyProvider(true);
        Ni5.setName("Ni5"); // NOI18N
        Ni5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Ni5KeyPressed(evt);
            }
        });
        FormInput.add(Ni5);
        Ni5.setBounds(480, 210, 80, 23);

        jSeparator3.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator3.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator3.setName("jSeparator3"); // NOI18N
        FormInput.add(jSeparator3);
        jSeparator3.setBounds(0, 68, 1190, 2);

        jLabel42.setText("Enteral :");
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(0, 240, 62, 23);

        jLabel43.setText("Ket Enteral:");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(60, 240, 70, 23);

        Ent.setFocusTraversalPolicyProvider(true);
        Ent.setName("Ent"); // NOI18N
        Ent.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                EntKeyPressed(evt);
            }
        });
        FormInput.add(Ent);
        Ent.setBounds(140, 240, 240, 23);

        jLabel44.setText("Nilai  Enteral:");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(400, 240, 70, 23);

        NiE.setFocusTraversalPolicyProvider(true);
        NiE.setName("NiE"); // NOI18N
        NiE.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NiEKeyPressed(evt);
            }
        });
        FormInput.add(NiE);
        NiE.setBounds(480, 240, 80, 23);

        jLabel20.setText("Feses :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(560, 150, 90, 23);

        Feses.setFocusTraversalPolicyProvider(true);
        Feses.setName("Feses"); // NOI18N
        Feses.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                FesesKeyPressed(evt);
            }
        });
        FormInput.add(Feses);
        Feses.setBounds(660, 150, 80, 23);

        jLabel45.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel45.setText("Total Input :");
        jLabel45.setName("jLabel45"); // NOI18N
        jLabel45.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel45);
        jLabel45.setBounds(410, 270, 70, 23);

        TotalIn.setFocusTraversalPolicyProvider(true);
        TotalIn.setName("TotalIn"); // NOI18N
        TotalIn.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalInKeyPressed(evt);
            }
        });
        FormInput.add(TotalIn);
        TotalIn.setBounds(480, 270, 80, 23);

        jLabel46.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel46.setText("Total Output :");
        jLabel46.setName("jLabel46"); // NOI18N
        jLabel46.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel46);
        jLabel46.setBounds(580, 240, 70, 23);

        TotalOut.setFocusTraversalPolicyProvider(true);
        TotalOut.setName("TotalOut"); // NOI18N
        TotalOut.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalOutKeyPressed(evt);
            }
        });
        FormInput.add(TotalOut);
        TotalOut.setBounds(660, 240, 80, 23);

        jLabel47.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel47.setText("Total Keseimbangan Cairan");
        jLabel47.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel47.setName("jLabel47"); // NOI18N
        jLabel47.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel47);
        jLabel47.setBounds(770, 140, 160, 23);

        TotalKeseimbangan.setFocusTraversalPolicyProvider(true);
        TotalKeseimbangan.setName("TotalKeseimbangan"); // NOI18N
        TotalKeseimbangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalKeseimbanganKeyPressed(evt);
            }
        });
        FormInput.add(TotalKeseimbangan);
        TotalKeseimbangan.setBounds(1030, 140, 100, 23);

        jLabel48.setText(":");
        jLabel48.setName("jLabel48"); // NOI18N
        jLabel48.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel48);
        jLabel48.setBounds(1000, 110, 20, 23);

        jSeparator4.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator4.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator4.setOrientation(javax.swing.SwingConstants.VERTICAL);
        jSeparator4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator4.setName("jSeparator4"); // NOI18N
        FormInput.add(jSeparator4);
        jSeparator4.setBounds(570, 70, 2, 240);

        scrollPane4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane4.setName("scrollPane4"); // NOI18N

        Keterangan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Keterangan.setColumns(20);
        Keterangan.setRows(5);
        Keterangan.setName("Keterangan"); // NOI18N
        Keterangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganKeyPressed(evt);
            }
        });
        scrollPane4.setViewportView(Keterangan);

        FormInput.add(scrollPane4);
        scrollPane4.setBounds(770, 190, 410, 73);

        jLabel49.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel49.setText("Keterangan :");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(770, 170, 370, 23);

        jLabel50.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel50.setText("Total Keseimbangan Cairan Sebelumnya");
        jLabel50.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel50.setName("jLabel50"); // NOI18N
        jLabel50.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel50);
        jLabel50.setBounds(770, 110, 240, 23);

        TotalKeseimbanganSebelum.setFocusTraversalPolicyProvider(true);
        TotalKeseimbanganSebelum.setName("TotalKeseimbanganSebelum"); // NOI18N
        TotalKeseimbanganSebelum.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalKeseimbanganSebelumKeyPressed(evt);
            }
        });
        FormInput.add(TotalKeseimbanganSebelum);
        TotalKeseimbanganSebelum.setBounds(1030, 110, 100, 23);

        jLabel51.setText(":");
        jLabel51.setName("jLabel51"); // NOI18N
        jLabel51.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel51);
        jLabel51.setBounds(1000, 140, 20, 23);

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
        }else if(NIP.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas");
        }else if(Ni1.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 1");
        }else if(Ni2.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 2");
        }else if(Ni3.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 3");
        }else if(Ni4.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 4");
        }else if(Ni5.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 5");
        }else if(NiE.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Enteral");
        }else if(TotalIn.getText().trim().equals("")){
            Valid.textKosong(TotalIn,"Total In");
        }else if(Feses.getText().trim().equals("")){
            Valid.textKosong(Feses,"Feses");
        }else if(Urine.getText().trim().equals("")){
            Valid.textKosong(Urine,"Urine");
        }else if(Drain.getText().trim().equals("")){
            Valid.textKosong(Drain,"Drain");
        }else if(NGT.getText().trim().equals("")){
            Valid.textKosong(NGT,"NGT/Oral");
        }else if(IWL.getText().trim().equals("")){
            Valid.textKosong(IWL,"IWL");
        }else if(TotalOut.getText().trim().equals("")){
            Valid.textKosong(TotalOut,"Total Out");
        }else if(Keseimbangan.getText().trim().equals("")){
            Valid.textKosong(Keseimbangan,"Keseimbangan Cairan");
        }else if(TotalKeseimbangan.getText().trim().equals("")){
            Valid.textKosong(TotalKeseimbangan,"Total Keseimbangan Cairan");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                isjml();
                simpan();
            }else{
               if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                    isjml();
                    simpan();
                }
            } 
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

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
            
            if(TCari.getText().trim().equals("")){
                Valid.MyReportqry("rptDataCatatanKeseimbanganCairanICU.jasper","report","::[ Data Catatan Keseimbangan Cairan ICU ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,reg_periksa.tgl_registrasi,reg_periksa.jam_reg,"+
                    "pasien.jk,pasien.tmp_lahir,pasien.tgl_lahir,catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat,"+
                    "catatan_keseimbangan_cairan_icu.ki1,catatan_keseimbangan_cairan_icu.ni1,catatan_keseimbangan_cairan_icu.ki2,catatan_keseimbangan_cairan_icu.ni2,"+
                    "catatan_keseimbangan_cairan_icu.ki3,catatan_keseimbangan_cairan_icu.ni3,catatan_keseimbangan_cairan_icu.ki4,catatan_keseimbangan_cairan_icu.ni4,"+
                    "catatan_keseimbangan_cairan_icu.ki5,catatan_keseimbangan_cairan_icu.ni5,catatan_keseimbangan_cairan_icu.ken,catatan_keseimbangan_cairan_icu.nen,catatan_keseimbangan_cairan_icu.ti,"+
                    "catatan_keseimbangan_cairan_icu.ngt,catatan_keseimbangan_cairan_icu.urine,catatan_keseimbangan_cairan_icu.feses,catatan_keseimbangan_cairan_icu.drain,catatan_keseimbangan_cairan_icu.iwl,"+
                    "catatan_keseimbangan_cairan_icu.to,catatan_keseimbangan_cairan_icu.keseimbangan,catatan_keseimbangan_cairan_icu.tokes,catatan_keseimbangan_cairan_icu.keterangan,"+
                    "catatan_keseimbangan_cairan_icu.nip,petugas.nama "+
                    "from catatan_keseimbangan_cairan_icu inner join reg_periksa on catatan_keseimbangan_cairan_icu.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_keseimbangan_cairan_icu.nip=petugas.nip where "+
                    "catatan_keseimbangan_cairan_icu.tgl_perawatan between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' order by catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat",param);
            }else{
                Valid.MyReportqry("rptDataCatatanKeseimbanganCairanICU.jasper","report","::[ Data Catatan Keseimbangan Cairan ICU ]::",
                   "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,reg_periksa.tgl_registrasi,reg_periksa.jam_reg,"+
                    "pasien.jk,pasien.tmp_lahir,pasien.tgl_lahir,catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat,"+
                    "catatan_keseimbangan_cairan_icu.ki1,catatan_keseimbangan_cairan_icu.ni1,catatan_keseimbangan_cairan_icu.ki2,catatan_keseimbangan_cairan_icu.ni2,"+
                    "catatan_keseimbangan_cairan_icu.ki3,catatan_keseimbangan_cairan_icu.ni3,catatan_keseimbangan_cairan_icu.ki4,catatan_keseimbangan_cairan_icu.ni4,"+
                    "catatan_keseimbangan_cairan_icu.ki5,catatan_keseimbangan_cairan_icu.ni5,catatan_keseimbangan_cairan_icu.ken,catatan_keseimbangan_cairan_icu.nen,catatan_keseimbangan_cairan_icu.ti,"+
                    "catatan_keseimbangan_cairan_icu.ngt,catatan_keseimbangan_cairan_icu.urine,catatan_keseimbangan_cairan_icu.feses,catatan_keseimbangan_cairan_icu.drain,catatan_keseimbangan_cairan_icu.iwl,"+
                    "catatan_keseimbangan_cairan_icu.to,catatan_keseimbangan_cairan_icu.keseimbangan,catatan_keseimbangan_cairan_icu.tokes,catatan_keseimbangan_cairan_icu.keterangan,"+
                    "catatan_keseimbangan_cairan_icu.nip,petugas.nama "+
                    "from catatan_keseimbangan_cairan_icu inner join reg_periksa on catatan_keseimbangan_cairan_icu.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_keseimbangan_cairan_icu.nip=petugas.nip where "+
                    "catatan_keseimbangan_cairan_icu.tgl_perawatan between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and "+
                    "(reg_periksa.no_rawat like '%"+TCari.getText().trim()+"%' or pasien.no_rkm_medis like '%"+TCari.getText().trim()+"%' or "+
                    "pasien.nm_pasien like '%"+TCari.getText().trim()+"%' or catatan_keseimbangan_cairan_icu.nip like '%"+TCari.getText().trim()+"%' or petugas.nama like '%"+TCari.getText().trim()+"%') "+
                    "order by catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat ",param);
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
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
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
            In1.requestFocus();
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
        Valid.pindah(evt,Detik,Ni1);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnCatatanKeseimbanganCairanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCatatanKeseimbanganCairanActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            Valid.MyReportqry("rptFormulirCatatanKeseimbanganCairanICU.jasper","report","::[ Formulir Catatan Keseimbangan Cairan ICU ]::",
                   "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,reg_periksa.tgl_registrasi,reg_periksa.jam_reg,"+
                    "pasien.jk,pasien.tmp_lahir,pasien.tgl_lahir,catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat,"+
                    "catatan_keseimbangan_cairan_icu.ki1,catatan_keseimbangan_cairan_icu.ni1,catatan_keseimbangan_cairan_icu.ki2,catatan_keseimbangan_cairan_icu.ni2,"+
                    "catatan_keseimbangan_cairan_icu.ki3,catatan_keseimbangan_cairan_icu.ni3,catatan_keseimbangan_cairan_icu.ki4,catatan_keseimbangan_cairan_icu.ni4,"+
                    "catatan_keseimbangan_cairan_icu.ki5,catatan_keseimbangan_cairan_icu.ni5,catatan_keseimbangan_cairan_icu.ken,catatan_keseimbangan_cairan_icu.nen,catatan_keseimbangan_cairan_icu.ti,"+
                    "catatan_keseimbangan_cairan_icu.ngt,catatan_keseimbangan_cairan_icu.urine,catatan_keseimbangan_cairan_icu.feses,catatan_keseimbangan_cairan_icu.drain,catatan_keseimbangan_cairan_icu.iwl,"+
                    "catatan_keseimbangan_cairan_icu.to,catatan_keseimbangan_cairan_icu.keseimbangan,catatan_keseimbangan_cairan_icu.tokes,catatan_keseimbangan_cairan_icu.keterangan,"+
                    "catatan_keseimbangan_cairan_icu.nip,petugas.nama "+
                    "from catatan_keseimbangan_cairan_icu inner join reg_periksa on catatan_keseimbangan_cairan_icu.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_keseimbangan_cairan_icu.nip=petugas.nip where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"' order by catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat",param);
        }
    }//GEN-LAST:event_MnCatatanKeseimbanganCairanActionPerformed

    private void Ni1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Ni1KeyPressed
         Valid.pindah(evt,In1,In2);// TODO add your handling code here:
    }//GEN-LAST:event_Ni1KeyPressed

    private void NGTKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NGTKeyPressed
        Valid.pindah(evt,TotalIn,Urine);
    }//GEN-LAST:event_NGTKeyPressed

    private void DrainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DrainKeyPressed
        Valid.pindah(evt,Feses,IWL);
    }//GEN-LAST:event_DrainKeyPressed

    private void UrineKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_UrineKeyPressed
         Valid.pindah(evt,NGT,Feses);// TODO add your handling code here:
    }//GEN-LAST:event_UrineKeyPressed

    private void IWLKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_IWLKeyPressed
        Valid.pindah(evt,Drain,TotalOut);
    }//GEN-LAST:event_IWLKeyPressed

    private void KeseimbanganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeseimbanganKeyPressed
        Valid.pindah(evt,TotalOut,TotalKeseimbangan);
    }//GEN-LAST:event_KeseimbanganKeyPressed

    private void In1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_In1KeyPressed
        Valid.pindah(evt,btnPetugas,Ni1);// TODO add your handling code here:
    }//GEN-LAST:event_In1KeyPressed

    private void In2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_In2KeyPressed
        Valid.pindah(evt,Ni2,Ni3);// TODO add your handling code here:
    }//GEN-LAST:event_In2KeyPressed

    private void Ni2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Ni2KeyPressed
        Valid.pindah(evt,In2,In3);// TODO add your handling code here:
    }//GEN-LAST:event_Ni2KeyPressed

    private void In3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_In3KeyPressed
         Valid.pindah(evt,Ni2,Ni3);// TODO add your handling code here:
    }//GEN-LAST:event_In3KeyPressed

    private void Ni3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Ni3KeyPressed
        Valid.pindah(evt,In3,In4);// TODO add your handling code here:
    }//GEN-LAST:event_Ni3KeyPressed

    private void In4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_In4KeyPressed
        Valid.pindah(evt,Ni3,Ni4);// TODO add your handling code here:
    }//GEN-LAST:event_In4KeyPressed

    private void Ni4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Ni4KeyPressed
        Valid.pindah(evt,In4,In5);// TODO add your handling code here:
    }//GEN-LAST:event_Ni4KeyPressed

    private void In5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_In5KeyPressed
         Valid.pindah(evt,Ni4,Ni5);// TODO add your handling code here:
    }//GEN-LAST:event_In5KeyPressed

    private void Ni5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Ni5KeyPressed
        Valid.pindah(evt,In5,Ent);// TODO add your handling code here:
    }//GEN-LAST:event_Ni5KeyPressed

    private void EntKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_EntKeyPressed
         Valid.pindah(evt,Ni5,NiE);// TODO add your handling code here:
    }//GEN-LAST:event_EntKeyPressed

    private void NiEKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NiEKeyPressed
        Valid.pindah(evt,Ent,TotalIn);// TODO add your handling code here:
    }//GEN-LAST:event_NiEKeyPressed

    private void FesesKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_FesesKeyPressed
        Valid.pindah(evt,Urine,Drain);// TODO add your handling code here:
    }//GEN-LAST:event_FesesKeyPressed

    private void TotalInKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalInKeyPressed
        Valid.pindah(evt,NiE,NGT);// TODO add your handling code here:
    }//GEN-LAST:event_TotalInKeyPressed

    private void TotalOutKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalOutKeyPressed
        Valid.pindah(evt,IWL,Keseimbangan);// TODO add your handling code here:
    }//GEN-LAST:event_TotalOutKeyPressed

    private void TotalKeseimbanganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalKeseimbanganKeyPressed
        Valid.pindah(evt,Keseimbangan,Keterangan);// TODO add your handling code here:
    }//GEN-LAST:event_TotalKeseimbanganKeyPressed

    private void KeteranganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganKeyPressed
        Valid.pindah(evt,TotalKeseimbangan,BtnSimpan);// TODO add your handling code here:
    }//GEN-LAST:event_KeteranganKeyPressed

    private void ppGrafikActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppGrafikActionPerformed
       String query = "SELECT DATE_FORMAT(catatan_keseimbangan_cairan_icu.tgl_perawatan, '%d/%m/%Y') AS tgl, " +
                   "catatan_keseimbangan_cairan_icu.jam_rawat, " +
                   "catatan_keseimbangan_cairan_icu.ti AS total_input, " +
                   "catatan_keseimbangan_cairan_icu.to AS total_output, " +
                   "catatan_keseimbangan_cairan_icu.keseimbangan " +
                   "FROM catatan_keseimbangan_cairan_icu " +
                   "WHERE catatan_keseimbangan_cairan_icu.no_rawat = '" + TNoRw.getText() + "' " +
                   "ORDER BY catatan_keseimbangan_cairan_icu.tgl_perawatan, catatan_keseimbangan_cairan_icu.jam_rawat";

        grafiksqlcairan kas = new grafiksqlcairan(
            "Grafik Keseimbangan Cairan Pasien " + TPasien.getText(),
            query
        );

        kas.setSize(this.getWidth(), this.getHeight());
        kas.setLocationRelativeTo(this);
        kas.setVisible(true);

    }//GEN-LAST:event_ppGrafikActionPerformed

    private void TotalKeseimbanganSebelumKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalKeseimbanganSebelumKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalKeseimbanganSebelumKeyPressed

    private void TanggalItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_TanggalItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousKeseimbangan();
        }
    }//GEN-LAST:event_TanggalItemStateChanged

    private void JamItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_JamItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousKeseimbangan();
        }
    }//GEN-LAST:event_JamItemStateChanged

    private void MenitItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_MenitItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousKeseimbangan();
        }
    }//GEN-LAST:event_MenitItemStateChanged

    private void DetikItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DetikItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            updatePreviousKeseimbangan();
        }
    }//GEN-LAST:event_DetikItemStateChanged

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,Keterangan,BtnBatal);
        }
    }//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
        // ambil tokes terakhir
        double TokesSebelum = getLastTotalCairan(TNoRw.getText()); // ✅ Tambahkan .getText()
        TotalKeseimbanganSebelum.setText(String.valueOf(TokesSebelum));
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
                if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),30).toString())){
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
        }else if(Ni1.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 1");
        }else if(Ni2.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 2");
        }else if(Ni3.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 3");
        }else if(Ni4.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 4");
        }else if(Ni5.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Input 5");
        }else if(NiE.getText().trim().equals("")){
            Valid.textKosong(Ni1,"Nilai Enteral");
        }else if(TotalIn.getText().trim().equals("")){
            Valid.textKosong(TotalIn,"Total In");
        }else if(Feses.getText().trim().equals("")){
            Valid.textKosong(Feses,"Feses");
        }else if(Urine.getText().trim().equals("")){
            Valid.textKosong(Urine,"Urine");
        }else if(Drain.getText().trim().equals("")){
            Valid.textKosong(Drain,"Drain");
        }else if(NGT.getText().trim().equals("")){
            Valid.textKosong(NGT,"NGT/Oral");
        }else if(IWL.getText().trim().equals("")){
            Valid.textKosong(IWL,"IWL");
        }else if(TotalOut.getText().trim().equals("")){
            Valid.textKosong(TotalOut,"Total Out");
        }else if(Keseimbangan.getText().trim().equals("")){
            Valid.textKosong(Keseimbangan,"Keseimbangan Cairan");
        }else if(TotalKeseimbangan.getText().trim().equals("")){
            Valid.textKosong(TotalKeseimbangan,"Total Keseimbangan Cairan");
        }else{
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    isjml();
                    ganti();
                }else{
                    if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),30).toString())){
                        if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                                isjml();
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
            RMDataCatatanKeseimbanganCairanICU dialog = new RMDataCatatanKeseimbanganCairanICU(new javax.swing.JFrame(), true);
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
    private widget.TextBox Drain;
    private widget.TextBox Ent;
    private widget.TextBox Feses;
    private widget.PanelBiasa FormInput;
    private widget.TextBox IWL;
    private widget.TextBox In1;
    private widget.TextBox In2;
    private widget.TextBox In3;
    private widget.TextBox In4;
    private widget.TextBox In5;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.TextBox Keseimbangan;
    private widget.TextArea Keterangan;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnCatatanKeseimbanganCairan;
    private widget.TextBox NGT;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private widget.TextBox Ni1;
    private widget.TextBox Ni2;
    private widget.TextBox Ni3;
    private widget.TextBox Ni4;
    private widget.TextBox Ni5;
    private widget.TextBox NiE;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextBox TotalIn;
    private widget.TextBox TotalKeseimbangan;
    private widget.TextBox TotalKeseimbanganSebelum;
    private widget.TextBox TotalOut;
    private widget.TextBox Umur;
    private widget.TextBox Urine;
    private widget.Button btnPetugas;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel22;
    private widget.Label jLabel24;
    private widget.Label jLabel25;
    private widget.Label jLabel26;
    private widget.Label jLabel27;
    private widget.Label jLabel28;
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
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private javax.swing.JMenuItem ppGrafik;
    private widget.ScrollPane scrollPane4;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            if(TCari.getText().toString().trim().equals("")){
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat,"+
                    "catatan_keseimbangan_cairan_icu.ki1,catatan_keseimbangan_cairan_icu.ni1,catatan_keseimbangan_cairan_icu.ki2,catatan_keseimbangan_cairan_icu.ni2,"+
                    "catatan_keseimbangan_cairan_icu.ki3,catatan_keseimbangan_cairan_icu.ni3,catatan_keseimbangan_cairan_icu.ki4,catatan_keseimbangan_cairan_icu.ni4,"+
                    "catatan_keseimbangan_cairan_icu.ki5,catatan_keseimbangan_cairan_icu.ni5,catatan_keseimbangan_cairan_icu.ken,catatan_keseimbangan_cairan_icu.nen,catatan_keseimbangan_cairan_icu.ti,"+
                    "catatan_keseimbangan_cairan_icu.ngt,catatan_keseimbangan_cairan_icu.urine,catatan_keseimbangan_cairan_icu.feses,catatan_keseimbangan_cairan_icu.drain,catatan_keseimbangan_cairan_icu.iwl,"+
                    "catatan_keseimbangan_cairan_icu.to,catatan_keseimbangan_cairan_icu.keseimbangan,catatan_keseimbangan_cairan_icu.tokes,catatan_keseimbangan_cairan_icu.keterangan,"+
                    "catatan_keseimbangan_cairan_icu.nip,petugas.nama "+
                    "from catatan_keseimbangan_cairan_icu inner join reg_periksa on catatan_keseimbangan_cairan_icu.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_keseimbangan_cairan_icu.nip=petugas.nip where "+
                    "catatan_keseimbangan_cairan_icu.tgl_perawatan between ? and ? order by catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat");
            }else{
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,reg_periksa.sttsumur,"+
                    "pasien.jk,pasien.tgl_lahir,catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat,"+
                    "catatan_keseimbangan_cairan_icu.ki1,catatan_keseimbangan_cairan_icu.ni1,catatan_keseimbangan_cairan_icu.ki2,catatan_keseimbangan_cairan_icu.ni2,"+
                    "catatan_keseimbangan_cairan_icu.ki3,catatan_keseimbangan_cairan_icu.ni3,catatan_keseimbangan_cairan_icu.ki4,catatan_keseimbangan_cairan_icu.ni4,"+
                    "catatan_keseimbangan_cairan_icu.ki5,catatan_keseimbangan_cairan_icu.ni5,catatan_keseimbangan_cairan_icu.ken,catatan_keseimbangan_cairan_icu.nen,catatan_keseimbangan_cairan_icu.ti,"+
                    "catatan_keseimbangan_cairan_icu.ngt,catatan_keseimbangan_cairan_icu.urine,catatan_keseimbangan_cairan_icu.feses,catatan_keseimbangan_cairan_icu.drain,catatan_keseimbangan_cairan_icu.iwl,"+
                    "catatan_keseimbangan_cairan_icu.to,catatan_keseimbangan_cairan_icu.keseimbangan,catatan_keseimbangan_cairan_icu.tokes,catatan_keseimbangan_cairan_icu.keterangan,"+
                    "catatan_keseimbangan_cairan_icu.nip,petugas.nama "+
                    "from catatan_keseimbangan_cairan_icu inner join reg_periksa on catatan_keseimbangan_cairan_icu.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on catatan_keseimbangan_cairan_icu.nip=petugas.nip where "+
                    "catatan_keseimbangan_cairan_icu.tgl_perawatan between ? and ? and (reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? "+
                    "or pasien.nm_pasien like ? or catatan_keseimbangan_cairan_icu.nip like ? or petugas.nama like ?) "+
                    "order by catatan_keseimbangan_cairan_icu.tgl_perawatan,catatan_keseimbangan_cairan_icu.jam_rawat ");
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
                        rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),
                        rs.getString("ki1"),rs.getString("ni1"),rs.getString("ki2"),rs.getString("ni2"),rs.getString("ki3"),rs.getString("ni3"),
                        rs.getString("ki4"),rs.getString("ni4"),rs.getString("ki5"),rs.getString("ni5"),rs.getString("ken"),rs.getString("nen"),rs.getString("ti"),
                        rs.getString("ngt"),rs.getString("urine"),rs.getString("feses"),rs.getString("drain"),rs.getString("iwl"),rs.getString("to"),
                        rs.getString("keseimbangan"),rs.getString("tokes"),rs.getString("keterangan"),rs.getString("nip"),rs.getString("nama")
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
    
    
    
    private void isjml() {         
    try {
        if (!Ni1.getText().equals("") && !Ni2.getText().equals("") && !Ni3.getText().equals("") && !Ni4.getText().equals("") && 
            !Ni5.getText().equals("") && !NiE.getText().equals("") && !Feses.getText().equals("") && 
            !Urine.getText().equals("") && !Drain.getText().equals("") && !NGT.getText().equals("") && 
            !IWL.getText().equals("")) {

            double line1Value   = Double.parseDouble(Ni1.getText().trim());
            double line2Value   = Double.parseDouble(Ni2.getText().trim());
            double line3Value   = Double.parseDouble(Ni3.getText().trim());
            double line4Value   = Double.parseDouble(Ni4.getText().trim());
            double line5Value   = Double.parseDouble(Ni5.getText().trim());
            double enteralValue = Double.parseDouble(NiE.getText().trim());
            double fesesValue   = Double.parseDouble(Feses.getText().trim());
            double urineValue   = Double.parseDouble(Urine.getText().trim());
            double drainValue   = Double.parseDouble(Drain.getText().trim());
            double ngtValue     = Double.parseDouble(NGT.getText().trim());
            double iwlValue     = Double.parseDouble(IWL.getText().trim());

            double totalInput  = line1Value + line2Value + line3Value + line4Value + line5Value + enteralValue;
            double totalOutput = fesesValue + urineValue + drainValue + ngtValue + iwlValue;
            double keseimbangan = totalInput - totalOutput;

            // Ambil nilai dari textbox TotalKeseimbanganSebelum
            double previousTokes = 0.0;
            try {
                previousTokes = Double.parseDouble(TotalKeseimbanganSebelum.getText().trim());
            } catch (NumberFormatException e) {
                previousTokes = 0.0;
            }

            // Hitung total kumulatif (tokes)
            double totalKeseimbangan = keseimbangan + previousTokes;
            
            // Set hasil ke TextField dengan format 2 desimal
            Keseimbangan.setText(String.format("%.2f", keseimbangan));
            TotalIn.setText(String.format("%.2f", totalInput));
            TotalOut.setText(String.format("%.2f", totalOutput));
            TotalKeseimbangan.setText(String.format("%.2f", totalKeseimbangan));
        } else {
            // Kosongkan jika ada field yang belum diisi
            Keseimbangan.setText("");
            TotalIn.setText("");
            TotalOut.setText("");
            TotalKeseimbangan.setText("");
        }
    } catch (NumberFormatException e) {
        // Tangani jika input bukan angka
        Keseimbangan.setText("Input tidak valid");            
        TotalIn.setText("");
        TotalOut.setText("");
        TotalKeseimbangan.setText("");
    }    
}
        
    public void emptTeks() {
        In1.setText("");
        In2.setText("");
        In3.setText("");
        In4.setText("");
        In5.setText("");
        Ent.setText("");
        Ni1.setText("0");
        Ni2.setText("0");
        Ni3.setText("0");
        Ni4.setText("0");
        Ni5.setText("0");
        NiE.setText("0");
        Feses.setText("0");
        Urine.setText("0");
        Drain.setText("0");
        NGT.setText("0");
        IWL.setText("0");
        Keterangan.setText("");
        TotalKeseimbangan.setText("");
        TotalKeseimbanganSebelum.setText("");
        Tanggal.setDate(new Date());
        Ni1.requestFocus();        
    } 
    
    // Fungsi reusable untuk ambil total keseimbangan cairan sebelumnya
    private int getLastTotalCairan(String noRawat) {
        return Sequel.cariInteger(
            "SELECT tokes FROM catatan_keseimbangan_cairan_icu " +
            "WHERE no_rawat=? " +
            "ORDER BY tgl_perawatan DESC, jam_rawat DESC LIMIT 1",
            noRawat
        );
    }
    
    /**
    * Method untuk mengambil Total Keseimbangan Cairan sebelum tanggal & jam tertentu (khusus untuk edit)
    * @param noRawat nomor rawat pasien
    * @param currentTanggal tanggal dari data yang sedang diedit
    * @param currentJam jam dari data yang sedang diedit
    * @return nilai keseimbangan sebelumnya (tokes), atau 0 jika tidak ada
    */
   private int getPreviousTotalKeseimbangan(String noRawat, String currentTanggal, String currentJam) {
       int previousTokes = 0;
       try {
           String sql = "SELECT tokes FROM catatan_keseimbangan_cairan_icu " +
                        "WHERE no_rawat = ? AND " +
                        "(tgl_perawatan < ? OR (tgl_perawatan = ? AND jam_rawat < ?)) " +
                        "ORDER BY tgl_perawatan DESC, jam_rawat DESC LIMIT 1";

           PreparedStatement ps = koneksi.prepareStatement(sql);
           ps.setString(1, noRawat);
           ps.setString(2, currentTanggal);
           ps.setString(3, currentTanggal);
           ps.setString(4, currentJam);

           ResultSet rs = ps.executeQuery();
           if(rs.next()) {
               previousTokes = rs.getInt("tokes");
           }

           rs.close();
           ps.close();
       } catch (Exception e) {
           System.out.println("Error getPreviousTotalKeseimbangan: " + e);
       }
       return previousTokes;
   }

    /**
     * Helper Method untuk update nilai keseimbangan sebelum (ke textbox TotalKeseimbanganSebelum)
     */
    private void updatePreviousKeseimbangan() {
        try {
            // Ambil tanggal dari widget Tanggal
            java.util.Date selectedDate = Tanggal.getDate();
            if (selectedDate == null) {
                TotalKeseimbanganSebelum.setText("0");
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

            // Panggil fungsi untuk dapatkan Keseimbangan sebelumnya
            int previousTokes = getPreviousTotalKeseimbangan(noRawat, currentTanggal, currentJam);

            // Tampilkan hasil ke textbox
            TotalKeseimbanganSebelum.setText(String.valueOf(previousTokes));

        } catch (Exception e) {
            System.out.println("Error di updatePreviousKeseimbangan: " + e);
            TotalKeseimbanganSebelum.setText("0");
        }
    }
    
    /**
    * Recalculate ulang Total Keseimbangan Cairan ICU
    * menggunakan field keseimbangan yang sudah ada di tabel
    */
    private void recalculateTotalKeseimbangan(String noRawat, String tanggal, String jam) {
    try {
        System.out.println("DEBUG: Mulai recalculate untuk " + noRawat + " dari " + tanggal + " " + jam);
        
        // Step 1: Ambil SEMUA data untuk no_rawat ini, urutkan berdasarkan waktu
        String selectSql = "SELECT no_rawat, tgl_perawatan, jam_rawat, keseimbangan " +
                          "FROM catatan_keseimbangan_cairan_icu " +
                          "WHERE no_rawat = ? " +
                          "ORDER BY tgl_perawatan ASC, jam_rawat ASC";
        
        PreparedStatement selectPs = koneksi.prepareStatement(selectSql);
        selectPs.setString(1, noRawat);
        ResultSet rs = selectPs.executeQuery();
        
        // Step 2: Hitung ulang semua tokes dari awal
        double runningTokes = 0.0;
        String updateSql = "UPDATE catatan_keseimbangan_cairan_icu " +
                          "SET tokes = ? " +
                          "WHERE no_rawat = ? AND tgl_perawatan = ? AND jam_rawat = ?";
        
        PreparedStatement updatePs = koneksi.prepareStatement(updateSql);
        int recordCount = 0;
        
        while (rs.next()) {
            String currentNoRawat = rs.getString("no_rawat");
            String currentTanggal = rs.getString("tgl_perawatan");
            String currentJam = rs.getString("jam_rawat");
            double keseimbangan = rs.getDouble("keseimbangan");
            
            // Tambahkan keseimbangan ke running total
            runningTokes += keseimbangan;
            
            // Update tokes untuk record ini
            updatePs.setDouble(1, Math.round(runningTokes * 100.0) / 100.0); // Round ke 2 desimal
            updatePs.setString(2, currentNoRawat);
            updatePs.setString(3, currentTanggal);
            updatePs.setString(4, currentJam);
            updatePs.executeUpdate();
            
            recordCount++;
            System.out.println("DEBUG Record " + recordCount + ": " + currentTanggal + " " + currentJam + 
                             " | Keseimbangan: " + keseimbangan + " | Tokes: " + runningTokes);
        }
        
        rs.close();
        selectPs.close();
        updatePs.close();
        
        System.out.println("DEBUG: Selesai update " + recordCount + " record");
        
    } catch (Exception e) {
        System.out.println("ERROR dalam recalculateTotalKeseimbangan: " + e.getMessage());
        e.printStackTrace();
    }
}
    
    private double getPreviousTokes(String noRawat, String tanggal, String jam) {
        try {
            String sql = "SELECT tokes FROM catatan_keseimbangan_cairan_icu " +
                        "WHERE no_rawat = ? AND " +
                        "(tgl_perawatan < ? OR (tgl_perawatan = ? AND jam_rawat < ?)) " +
                        "ORDER BY tgl_perawatan DESC, jam_rawat DESC " +
                        "LIMIT 1";

            PreparedStatement ps = koneksi.prepareStatement(sql);
            ps.setString(1, noRawat);
            ps.setString(2, tanggal);
            ps.setString(3, tanggal);
            ps.setString(4, jam);

            ResultSet rs = ps.executeQuery();

            double previousTokes = 0.0;
            if (rs.next()) {
                previousTokes = rs.getDouble("tokes");
            }

            rs.close();
            ps.close();

            return previousTokes;

        } catch (Exception e) {
            System.out.println("Error dalam getPreviousTokes: " + e.getMessage());
            return 0.0;
        }
    }

    // Inner class untuk menyimpan data update
    private class UpdateData {
        String noRawat;
        String tanggal;
        String jam;
        double tokes;

        public UpdateData(String noRawat, String tanggal, String jam, double tokes) {
            this.noRawat = noRawat;
            this.tanggal = tanggal;
            this.jam = jam;
            this.tokes = tokes;
        }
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
            In1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            Ni1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            In2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            Ni2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            In3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            Ni3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            In4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            Ni4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            In5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            Ni5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
            Ent.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            NiE.setText(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            TotalIn.setText(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());
            NGT.setText(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());
            Urine.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            Feses.setText(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());
            Drain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            IWL.setText(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            TotalOut.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
            Keseimbangan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            TotalKeseimbangan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            Keterangan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()); 
            
            // Ambil tanggal dan jam dari data yang sedang diedit
            String currentTanggal = tbObat.getValueAt(tbObat.getSelectedRow(),6).toString();
            String currentJam = tbObat.getValueAt(tbObat.getSelectedRow(),7).toString();

            // Ambil SOFA sebelum data yang sedang diedit (berdasarkan tanggal dan jam)
            double TokesSebelum = getPreviousTotalKeseimbangan(TNoRw.getText(), currentTanggal, currentJam);
            TotalKeseimbanganSebelum.setText(String.valueOf(TokesSebelum));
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
        double TokesSebelum = getLastTotalCairan(norwt);
        TotalKeseimbanganSebelum.setText(String.valueOf(TokesSebelum));        
    }
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,320));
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
        BtnSimpan.setEnabled(akses.getbalance_cairan_icu());
        BtnHapus.setEnabled(akses.getbalance_cairan_icu());
        BtnEdit.setEnabled(akses.getbalance_cairan_icu());
        BtnPrint.setEnabled(akses.getbalance_cairan_icu()); 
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
        if (Sequel.mengedittf("catatan_keseimbangan_cairan_icu", 
            "tgl_perawatan=? and jam_rawat=? and no_rawat=?", 
            "no_rawat=?,tgl_perawatan=?,jam_rawat=?," +
            "ki1=?,ni1=?,ki2=?,ni2=?,ki3=?,ni3=?,ki4=?,ni4=?,ki5=?,ni5=?,ken=?,nen=?,ti=?," +
            "ngt=?,urine=?,feses=?,drain=?,iwl=?,`to`=?,keseimbangan=?,tokes=?,keterangan=?,nip=?", 
            29, 
            new String[]{
                TNoRw.getText(),
                Valid.SetTgl(Tanggal.getSelectedItem() + ""),
                Jam.getSelectedItem() + ":" + Menit.getSelectedItem() + ":" + Detik.getSelectedItem(),
                In1.getText(), Ni1.getText(), In2.getText(), Ni2.getText(),
                In3.getText(), Ni3.getText(), In4.getText(), Ni4.getText(),
                In5.getText(), Ni5.getText(), Ent.getText(), NiE.getText(), TotalIn.getText(),
                NGT.getText(), Urine.getText(), Feses.getText(), Drain.getText(),
                IWL.getText(), TotalOut.getText(), Keseimbangan.getText(),
                TotalKeseimbangan.getText(), Keterangan.getText(), NIP.getText(),
                tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString(),
                tbObat.getValueAt(tbObat.getSelectedRow(), 7).toString(),
                tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString()
            }) == true) {

            tbObat.setValueAt(TNoRw.getText(), tbObat.getSelectedRow(), 0);
            tbObat.setValueAt(TNoRM.getText(), tbObat.getSelectedRow(), 1);
            tbObat.setValueAt(TPasien.getText(), tbObat.getSelectedRow(), 2);
            tbObat.setValueAt(Umur.getText(), tbObat.getSelectedRow(), 3);
            tbObat.setValueAt(JK.getText(), tbObat.getSelectedRow(), 4);
            tbObat.setValueAt(TglLahir.getText(), tbObat.getSelectedRow(), 5);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem() + ""), tbObat.getSelectedRow(), 6);
            tbObat.setValueAt(Jam.getSelectedItem() + ":" + Menit.getSelectedItem() + ":" + Detik.getSelectedItem(), tbObat.getSelectedRow(), 7);
            tbObat.setValueAt(In1.getText(), tbObat.getSelectedRow(), 8);            
            tbObat.setValueAt(Ni1.getText(), tbObat.getSelectedRow(), 9);
            tbObat.setValueAt(In2.getText(), tbObat.getSelectedRow(), 10);            
            tbObat.setValueAt(Ni2.getText(), tbObat.getSelectedRow(), 11);
            tbObat.setValueAt(In3.getText(), tbObat.getSelectedRow(), 12);            
            tbObat.setValueAt(Ni3.getText(), tbObat.getSelectedRow(), 13);
            tbObat.setValueAt(In4.getText(), tbObat.getSelectedRow(), 14);            
            tbObat.setValueAt(Ni4.getText(), tbObat.getSelectedRow(), 15);
            tbObat.setValueAt(In5.getText(), tbObat.getSelectedRow(), 16);            
            tbObat.setValueAt(Ni5.getText(), tbObat.getSelectedRow(), 17);
            tbObat.setValueAt(Ent.getText(), tbObat.getSelectedRow(), 18);            
            tbObat.setValueAt(NiE.getText(), tbObat.getSelectedRow(), 19);
            tbObat.setValueAt(TotalIn.getText(), tbObat.getSelectedRow(), 20); 
            tbObat.setValueAt(NGT.getText(), tbObat.getSelectedRow(), 21);
            tbObat.setValueAt(Urine.getText(), tbObat.getSelectedRow(), 22);
            tbObat.setValueAt(Feses.getText(), tbObat.getSelectedRow(), 23);
            tbObat.setValueAt(Drain.getText(), tbObat.getSelectedRow(), 24);
            tbObat.setValueAt(IWL.getText(), tbObat.getSelectedRow(), 25);
            tbObat.setValueAt(TotalOut.getText(), tbObat.getSelectedRow(), 26);
            tbObat.setValueAt(Keseimbangan.getText(), tbObat.getSelectedRow(), 27);
            tbObat.setValueAt(TotalKeseimbangan.getText(), tbObat.getSelectedRow(), 28);
            tbObat.setValueAt(Keterangan.getText(), tbObat.getSelectedRow(), 29);
            tbObat.setValueAt(NIP.getText(), tbObat.getSelectedRow(), 30);
            tbObat.setValueAt(NamaPetugas.getText(), tbObat.getSelectedRow(), 31);
            
            
            // 🔥 panggil recalculation setelah berhasil insert
            recalculateTotalKeseimbangan(TNoRw.getText(), "", "");
            emptTeks();
            tampil();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from catatan_keseimbangan_cairan_icu where tgl_perawatan=? and jam_rawat=? and no_rawat=?",3,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            // 🔥 panggil recalculation setelah berhasil hapus
            recalculateTotalKeseimbangan(TNoRw.getText(), "", "");
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void simpan() {
        if(Sequel.menyimpantf("catatan_keseimbangan_cairan_icu","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","Data",26,new String[]{
            TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+""),Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            In1.getText(),Ni1.getText(),In2.getText(),Ni2.getText(),In3.getText(),Ni3.getText(),In4.getText(),Ni4.getText(),In5.getText(),Ni5.getText(),Ent.getText(),NiE.getText(),TotalIn.getText(),
            NGT.getText(),Urine.getText(),Feses.getText(),Drain.getText(),IWL.getText(),TotalOut.getText(),Keseimbangan.getText(),TotalKeseimbangan.getText(),
            Keterangan.getText(),NIP.getText()
        })==true){
            tabMode.addRow(new String[]{
            TNoRw.getText(),TNoRM.getText(),TPasien.getText(),Umur.getText(),JK.getText(),TglLahir.getText(),
            Valid.SetTgl(Tanggal.getSelectedItem()+""),Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            In1.getText(),Ni1.getText(),In2.getText(),Ni2.getText(),In3.getText(),Ni3.getText(),In4.getText(),Ni4.getText(),In5.getText(),Ni5.getText(),Ent.getText(),NiE.getText(),TotalIn.getText(),
            NGT.getText(),Urine.getText(),Feses.getText(),Drain.getText(),IWL.getText(),TotalOut.getText(),Keseimbangan.getText(),TotalKeseimbangan.getText(),
            Keterangan.getText(),NIP.getText(),NamaPetugas.getText()
            });
            LCount.setText(""+tabMode.getRowCount());
            
            // 🔥 panggil recalculation setelah berhasil insert
            recalculateTotalKeseimbangan(TNoRw.getText(), "", "");
            
            emptTeks();
            tampil();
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
