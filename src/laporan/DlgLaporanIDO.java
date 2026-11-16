package laporan;

import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class DlgLaporanIDO extends javax.swing.JDialog {

    private boolean[] pilih; 
    private String[] bangsal;
    private DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;

    public DlgLaporanIDO(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        tabMode=new DefaultTableModel(null,new Object[]{"No.Rawat","No.R.M.","Nama Pasien","Tgl.Operasi","Tgl.Infeksi","Diagnosis","J.Operasi","Score.J","ASA","Score.A","T-Time","Score.T","Total","Antibiotik","Keterangan"}){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                return false;
             }
        };
        tbObat.setModel(tabMode);
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 15; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(70);
            }else if(i==2){
                column.setPreferredWidth(200);
            }else if(i==3){
                column.setPreferredWidth(75);
            }else if(i==4){
                column.setPreferredWidth(75);
            }else if(i==5){
                column.setPreferredWidth(150);
            }else if(i==6){
                column.setPreferredWidth(100);
            }else if(i==7){
                column.setPreferredWidth(50);
            }else if(i==8){
                column.setPreferredWidth(50);
            }else if(i==9){
                column.setPreferredWidth(50);
            }else if(i==10){
                column.setPreferredWidth(50);
            }else if(i==11){
                column.setPreferredWidth(50);
            }else if(i==12){
                column.setPreferredWidth(50);
            }else if(i==13){
                column.setPreferredWidth(150);
            }else if(i==14){
                column.setPreferredWidth(200);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        
        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        TAntibiotik.setDocument(new batasInput((int)100).getFilter(TAntibiotik));
        TKeterangan.setDocument(new batasInput((int)200).getFilter(TKeterangan));

        javax.swing.event.DocumentListener dl = new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { isHitung(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { isHitung(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { isHitung(); }
        };
        TScoreJenis.getDocument().addDocumentListener(dl);
        TScoreAsa.getDocument().addDocumentListener(dl);
        TScoreTTime.getDocument().addDocumentListener(dl);
    }
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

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
        TNoRM = new widget.TextBox();
        LblTglOp = new widget.Label();
        TglOperasi = new widget.Tanggal();
        LblTglInf = new widget.Label();
        TglInfeksi = new widget.Tanggal();
        LblDiag = new widget.Label();
        TDiagnosis = new widget.ComboBox();
        LblJenis = new widget.Label();
        CmbJenis = new widget.ComboBox();
        LblScoreJ = new widget.Label();
        TScoreJenis = new widget.TextBox();
        LblAsa = new widget.Label();
        CmbAsa = new widget.ComboBox();
        LblScoreA = new widget.Label();
        TScoreAsa = new widget.TextBox();
        LblTTime = new widget.Label();
        CmbTTime = new widget.ComboBox();
        LblScoreT = new widget.Label();
        TScoreTTime = new widget.TextBox();
        LblTotal = new widget.Label();
        TTotalScore = new widget.TextBox();
        LblAntibiotik = new widget.Label();
        TAntibiotik = new widget.TextBox();
        LblKet = new widget.Label();
        TKeterangan = new widget.TextBox();
        ChkInput = new widget.CekBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Laporan IDO (Infeksi Daerah Operasi) ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "03-07-2026" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "03-07-2026" }));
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

        PanelInput.setMinimumSize(new java.awt.Dimension(85, 30));
        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 200));
        PanelInput.setLayout(new java.awt.BorderLayout(1, 1));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 225));
        FormInput.setLayout(null);

        jLabel4.setText("No.Rawat :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 10, 70, 23);

        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(74, 10, 136, 23);

        TPasien.setEditable(false);
        TPasien.setName("TPasien"); // NOI18N
        FormInput.add(TPasien);
        TPasien.setBounds(326, 10, 295, 23);

        TNoRM.setEditable(false);
        TNoRM.setName("TNoRM"); // NOI18N
        FormInput.add(TNoRM);
        TNoRM.setBounds(212, 10, 112, 23);

        LblTglOp.setText("Tgl.Operasi :");
        LblTglOp.setName("LblTglOp"); // NOI18N
        FormInput.add(LblTglOp);
        LblTglOp.setBounds(0, 40, 70, 23);

        TglOperasi.setForeground(new java.awt.Color(50, 70, 50));
        TglOperasi.setDisplayFormat("dd-MM-yyyy");
        TglOperasi.setName("TglOperasi"); // NOI18N
        FormInput.add(TglOperasi);
        TglOperasi.setBounds(74, 40, 90, 23);

        LblTglInf.setText("Tgl.Infeksi :");
        LblTglInf.setName("LblTglInf"); // NOI18N
        FormInput.add(LblTglInf);
        LblTglInf.setBounds(170, 40, 70, 23);

        TglInfeksi.setForeground(new java.awt.Color(50, 70, 50));
        TglInfeksi.setDisplayFormat("dd-MM-yyyy");
        TglInfeksi.setName("TglInfeksi"); // NOI18N
        FormInput.add(TglInfeksi);
        TglInfeksi.setBounds(244, 40, 90, 23);

        LblDiag.setText("Diagnosis :");
        LblDiag.setName("LblDiag"); // NOI18N
        FormInput.add(LblDiag);
        LblDiag.setBounds(340, 40, 60, 23);

        TDiagnosis.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Operasi SC", "Operasi Laparatomi", "Operasi Apendektomi", "Operasi Tumor Jaringan Lunak", "Operasi Kolesistemtomi", "Operasi Prostat" }));
        TDiagnosis.setName("TDiagnosis"); // NOI18N
        TDiagnosis.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosisKeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosis);
        TDiagnosis.setBounds(404, 40, 217, 23);

        LblJenis.setText("J. Operasi :");
        LblJenis.setName("LblJenis"); // NOI18N
        FormInput.add(LblJenis);
        LblJenis.setBounds(0, 70, 70, 23);

        CmbJenis.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Bersih", "Bersih Tercemar", "Tercemar", "Kotor/Infeksi" }));
        CmbJenis.setName("CmbJenis"); // NOI18N
        CmbJenis.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CmbJenisItemStateChanged(evt);
            }
        });
        CmbJenis.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbJenisKeyPressed(evt);
            }
        });
        FormInput.add(CmbJenis);
        CmbJenis.setBounds(74, 70, 136, 23);

        LblScoreJ.setText("Score :");
        LblScoreJ.setName("LblScoreJ"); // NOI18N
        FormInput.add(LblScoreJ);
        LblScoreJ.setBounds(212, 70, 40, 23);

        TScoreJenis.setText("0");
        TScoreJenis.setName("TScoreJenis"); // NOI18N
        FormInput.add(TScoreJenis);
        TScoreJenis.setBounds(256, 70, 40, 23);

        LblAsa.setText("ASA :");
        LblAsa.setName("LblAsa"); // NOI18N
        FormInput.add(LblAsa);
        LblAsa.setBounds(310, 70, 30, 23);

        CmbAsa.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "1", "2", "3", "4", "5" }));
        CmbAsa.setName("CmbAsa"); // NOI18N
        CmbAsa.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CmbAsaItemStateChanged(evt);
            }
        });
        CmbAsa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbAsaKeyPressed(evt);
            }
        });
        FormInput.add(CmbAsa);
        CmbAsa.setBounds(344, 70, 50, 23);

        LblScoreA.setText("Score :");
        LblScoreA.setName("LblScoreA"); // NOI18N
        FormInput.add(LblScoreA);
        LblScoreA.setBounds(398, 70, 40, 23);

        TScoreAsa.setText("0");
        TScoreAsa.setName("TScoreAsa"); // NOI18N
        FormInput.add(TScoreAsa);
        TScoreAsa.setBounds(442, 70, 40, 23);

        LblTTime.setText("T-Time :");
        LblTTime.setName("LblTTime"); // NOI18N
        FormInput.add(LblTTime);
        LblTTime.setBounds(0, 100, 70, 23);

        CmbTTime.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "<", ">" }));
        CmbTTime.setName("CmbTTime"); // NOI18N
        CmbTTime.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CmbTTimeItemStateChanged(evt);
            }
        });
        CmbTTime.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbTTimeKeyPressed(evt);
            }
        });
        FormInput.add(CmbTTime);
        CmbTTime.setBounds(74, 100, 50, 23);

        LblScoreT.setText("Score :");
        LblScoreT.setName("LblScoreT"); // NOI18N
        FormInput.add(LblScoreT);
        LblScoreT.setBounds(130, 100, 40, 23);

        TScoreTTime.setText("0");
        TScoreTTime.setName("TScoreTTime"); // NOI18N
        FormInput.add(TScoreTTime);
        TScoreTTime.setBounds(174, 100, 40, 23);

        LblTotal.setText("Total Score :");
        LblTotal.setName("LblTotal"); // NOI18N
        FormInput.add(LblTotal);
        LblTotal.setBounds(220, 100, 76, 23);

        TTotalScore.setText("0");
        TTotalScore.setName("TTotalScore"); // NOI18N
        FormInput.add(TTotalScore);
        TTotalScore.setBounds(300, 100, 40, 23);

        LblAntibiotik.setText("Antibiotik :");
        LblAntibiotik.setName("LblAntibiotik"); // NOI18N
        FormInput.add(LblAntibiotik);
        LblAntibiotik.setBounds(350, 100, 60, 23);

        TAntibiotik.setName("TAntibiotik"); // NOI18N
        TAntibiotik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TAntibiotikKeyPressed(evt);
            }
        });
        FormInput.add(TAntibiotik);
        TAntibiotik.setBounds(414, 100, 207, 23);

        LblKet.setText("Keterangan :");
        LblKet.setName("LblKet"); // NOI18N
        FormInput.add(LblKet);
        LblKet.setBounds(0, 130, 70, 23);

        TKeterangan.setName("TKeterangan"); // NOI18N
        TKeterangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TKeteranganKeyPressed(evt);
            }
        });
        FormInput.add(TKeterangan);
        TKeterangan.setBounds(74, 130, 547, 23);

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

    public void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            ps = koneksi.prepareStatement(
                "SELECT l.no_rawat, p.no_rkm_medis, p.nm_pasien, l.tanggal_operasi, l.tanggal_infeksi, " +
                "l.diagnosis, l.jenis_operasi, l.jenis_operasi_score, l.asa_klasifikasi, l.asa_klasifikasi_score, " +
                "l.t_time, l.t_time_score, l.total_score, l.antibiotik, l.keterangan " +
                "FROM laporan_ido l INNER JOIN reg_periksa r ON l.no_rawat=r.no_rawat " +
                "INNER JOIN pasien p ON r.no_rkm_medis=p.no_rkm_medis " +
                "WHERE l.tanggal_operasi BETWEEN ? AND ? " +
                (TCari.getText().trim().isEmpty() ? "" : "AND (l.no_rawat LIKE ? OR p.nm_pasien LIKE ? OR l.diagnosis LIKE ?)") +
                " ORDER BY l.tanggal_operasi DESC"
            );
            try {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
                if (!TCari.getText().trim().isEmpty()) {
                    ps.setString(3, "%" + TCari.getText().trim() + "%");
                    ps.setString(4, "%" + TCari.getText().trim() + "%");
                    ps.setString(5, "%" + TCari.getText().trim() + "%");
                }
                rs = ps.executeQuery();
                while (rs.next()) {
                    tabMode.addRow(new String[]{
                        rs.getString("no_rawat"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien"),
                        rs.getString("tanggal_operasi"), rs.getString("tanggal_infeksi"), rs.getString("diagnosis"),
                        rs.getString("jenis_operasi"), rs.getString("jenis_operasi_score"),
                        rs.getString("asa_klasifikasi"), rs.getString("asa_klasifikasi_score"),
                        rs.getString("t_time"), rs.getString("t_time_score"), rs.getString("total_score"),
                        rs.getString("antibiotik"), rs.getString("keterangan")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }
        LCount.setText("" + tabMode.getRowCount());
    }

    public void emptTeks() {
        TglOperasi.setDate(new java.util.Date());
        TglInfeksi.setDate(new java.util.Date());
        TDiagnosis.setSelectedItem("");
        CmbJenis.setSelectedIndex(0);
        TScoreJenis.setText("0");
        CmbAsa.setSelectedIndex(0);
        TScoreAsa.setText("0");
        CmbTTime.setSelectedIndex(0);
        TScoreTTime.setText("0");
        TTotalScore.setText("0");
        TAntibiotik.setText("");
        TKeterangan.setText("");
        TDiagnosis.requestFocus();
    }

    private void getData() {
        if (tbObat.getSelectedRow() != -1) {
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 2).toString());
            Valid.SetTgl(TglOperasi, tbObat.getValueAt(tbObat.getSelectedRow(), 3).toString());
            if(tbObat.getValueAt(tbObat.getSelectedRow(), 4) != null && !tbObat.getValueAt(tbObat.getSelectedRow(), 4).toString().equals("")){
                Valid.SetTgl(TglInfeksi, tbObat.getValueAt(tbObat.getSelectedRow(), 4).toString());
            }
            TDiagnosis.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 5).toString());
            CmbJenis.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString());
            TScoreJenis.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 7).toString());
            CmbAsa.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 8).toString());
            TScoreAsa.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 9).toString());
            CmbTTime.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 10).toString());
            TScoreTTime.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 11).toString());
            TTotalScore.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 12).toString());
            TAntibiotik.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 13).toString());
            TKeterangan.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 14).toString());
        }
    }
    
    private void hitungTotal() {
        try {
            int j = Integer.parseInt(TScoreJenis.getText().trim());
            int a = Integer.parseInt(TScoreAsa.getText().trim());
            int t = Integer.parseInt(TScoreTTime.getText().trim());
            TTotalScore.setText(String.valueOf(j + a + t));
        } catch (Exception e) {}
    }
    
    private void isidata() {
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(TDiagnosis.getSelectedItem().toString().trim().equals("")){
            Valid.textKosong(TDiagnosis,"Diagnosis");
        }else{
            Sequel.menyimpan("laporan_ido","?,?,?,?,?,?,?,?,?,?,?,?,?","Data",13,new String[]{
                TNoRw.getText(),Valid.SetTgl(TglOperasi.getSelectedItem()+""),Valid.SetTgl(TglInfeksi.getSelectedItem()+""),
                TDiagnosis.getSelectedItem().toString(),CmbJenis.getSelectedItem().toString(),TScoreJenis.getText(),
                CmbAsa.getSelectedItem().toString(),TScoreAsa.getText(),CmbTTime.getSelectedItem().toString(),
                TScoreTTime.getText(),TTotalScore.getText(),TAntibiotik.getText(),TKeterangan.getText()
            });
            tampil();
            emptTeks();
        }
    }

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(TDiagnosis.getSelectedItem().toString().trim().equals("")){
            Valid.textKosong(TDiagnosis,"Diagnosis");
        }else{
            if(Sequel.menyimpantf("laporan_ido","?,?,?,?,?,?,?,?,?,?,?,?,?","Data",13,new String[]{
                TNoRw.getText(),Valid.SetTgl(TglOperasi.getSelectedItem()+""),
                (TglInfeksi.getSelectedItem().toString().equals("") ? "0000-00-00" : Valid.SetTgl(TglInfeksi.getSelectedItem()+"")),
                TDiagnosis.getSelectedItem().toString(),CmbJenis.getSelectedItem().toString(),TScoreJenis.getText(),
                CmbAsa.getSelectedItem().toString(),TScoreAsa.getText(),CmbTTime.getSelectedItem().toString(),
                TScoreTTime.getText(),TTotalScore.getText(),TAntibiotik.getText(),TKeterangan.getText()
            })==true){
                tampil();
                emptTeks();
            }
        }
    }

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(TDiagnosis.getSelectedItem().toString().trim().equals("")){
            Valid.textKosong(TDiagnosis,"Diagnosis");
        }else{
            if(tbObat.getSelectedRow()!= -1){
                Sequel.mengedit("laporan_ido","no_rawat=?","tanggal_operasi=?,tanggal_infeksi=?,diagnosis=?,jenis_operasi=?,jenis_operasi_score=?,asa_klasifikasi=?,asa_klasifikasi_score=?,t_time=?,t_time_score=?,total_score=?,antibiotik=?,keterangan=?",13,new String[]{
                    Valid.SetTgl(TglOperasi.getSelectedItem()+""),
                    (TglInfeksi.getSelectedItem().toString().equals("") ? "0000-00-00" : Valid.SetTgl(TglInfeksi.getSelectedItem()+"")),
                    TDiagnosis.getSelectedItem().toString(),CmbJenis.getSelectedItem().toString(),TScoreJenis.getText(),
                    CmbAsa.getSelectedItem().toString(),TScoreAsa.getText(),CmbTTime.getSelectedItem().toString(),
                    TScoreTTime.getText(),TTotalScore.getText(),TAntibiotik.getText(),TKeterangan.getText(),
                    TNoRw.getText()
                });
                tampil();
                emptTeks();
            }else{
                javax.swing.JOptionPane.showMessageDialog(null,"Maaf, Silahkan anda pilih terlebih dulu data yang mau anda ganti...\n Klik data pada table untuk memilih data...!!!!");
            }
        }
    }

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        if(tbObat.getSelectedRow()!= -1){
            if(Sequel.queryu2tf("delete from laporan_ido where no_rawat=?", 1, new String[]{
                tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
            })==true){
                tampil();
                emptTeks();
            }else{
                javax.swing.JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
            }
        }
    }
    
    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {
        emptTeks();
    }
    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            emptTeks();
        }
    }
    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }
    }
    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            BtnHapusActionPerformed(null);
        }
    }
    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }
    }
    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }
    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            dispose();
        }
    }
    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        if(tabMode.getRowCount()==0){
            javax.swing.JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        }else if(tabMode.getRowCount()!=0){
            java.util.Map<String, Object> param = new java.util.HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());
            param.put("logo",Sequel.cariGambar("select setting.logo from setting"));
            param.put("namapt",Sequel.cariIsi("select setting.nama_pt from setting"));
            String analisaText = "";
            try {
                java.sql.Connection koneksi = koneksiDB.condb();
                java.sql.Statement stat = koneksi.createStatement();
                java.sql.ResultSet rs = stat.executeQuery(
                    "SELECT diagnosis, IFNULL(ROUND((SUM(IF(tanggal_infeksi<>'0000-00-00', 1, 0)) / " +
                    "NULLIF((SELECT COUNT(bo.no_rawat) FROM booking_operasi bo INNER JOIN paket_operasi po ON bo.kode_paket=po.kode_paket WHERE po.nm_perawatan LIKE CONCAT('%', REPLACE(laporan_ido.diagnosis, 'Operasi ', ''), '%') AND bo.tanggal BETWEEN '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + "' AND '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "' AND bo.status='Selesai'), 0)) * 100, 2), 0) AS rate " +
                    "FROM laporan_ido WHERE tanggal_operasi BETWEEN '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + "' AND '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "' " +
                    "GROUP BY diagnosis ORDER BY rate DESC"
                );
                String maxDiag = "";
                String melebihi = "";
                if (rs.next()) {
                    maxDiag = rs.getString("diagnosis");
                    double r = rs.getDouble("rate");
                    if (r > 2.0) melebihi += maxDiag;
                }
                while(rs.next()) {
                    if (rs.getDouble("rate") > 2.0) {
                        melebihi += (melebihi.equals("") ? "" : ", ") + rs.getString("diagnosis");
                    }
                }
                
                analisaText = "IDO paling tinggi terjadi pada kasus operasi " + maxDiag + ".\n";
                if (!melebihi.equals("")) {
                    analisaText += "IDO " + melebihi + " melebihi standar.";
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            }
            param.put("analisa_text", analisaText);
            
            Valid.MyReportqry("rptRekapIDO.jasper","report","::[ Laporan Rekapitulasi IDO ]::",
                "SELECT diagnosis AS Operasi, " +
                "(SELECT COUNT(bo.no_rawat) FROM booking_operasi bo INNER JOIN paket_operasi po ON bo.kode_paket=po.kode_paket WHERE po.nm_perawatan LIKE CONCAT('%', REPLACE(laporan_ido.diagnosis, 'Operasi ', ''), '%') AND bo.tanggal BETWEEN '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + "' AND '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "' AND bo.status='Selesai') AS Jumlah_Operasi, " +
                "SUM(IF(tanggal_infeksi<>'0000-00-00', 1, 0)) AS Kasus_IDO, " +
                "IFNULL(ROUND((SUM(IF(tanggal_infeksi<>'0000-00-00', 1, 0)) / " +
                "NULLIF((SELECT COUNT(bo.no_rawat) FROM booking_operasi bo INNER JOIN paket_operasi po ON bo.kode_paket=po.kode_paket WHERE po.nm_perawatan LIKE CONCAT('%', REPLACE(laporan_ido.diagnosis, 'Operasi ', ''), '%') AND bo.tanggal BETWEEN '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + "' AND '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "' AND bo.status='Selesai'), 0)) * 100, 2), 0) AS Insiden_Rate, 2.0 AS Target " +
                "FROM laporan_ido WHERE tanggal_operasi BETWEEN '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + "' AND '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "' " +
                "GROUP BY diagnosis", param);
        }
        this.setCursor(java.awt.Cursor.getDefaultCursor());
    }
    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }
    }
    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {
        TCari.setText("");
        tampil();
    }
    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            BtnAllActionPerformed(null);
        }
    }
    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {
        tampil();
    }
    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }
    }
    
    private void CmbJenisItemStateChanged(java.awt.event.ItemEvent evt) {
        if(CmbJenis.getSelectedIndex()==3 || CmbJenis.getSelectedIndex()==4) { TScoreJenis.setText("1"); } else { TScoreJenis.setText("0"); }
        hitungTotal();
    }
    private void CmbJenisKeyPressed(java.awt.event.KeyEvent evt) {
        Valid.pindah(evt, TDiagnosis, CmbAsa);
    }
    private void CmbAsaItemStateChanged(java.awt.event.ItemEvent evt) {
        if(CmbAsa.getSelectedIndex()==3 || CmbAsa.getSelectedIndex()==4 || CmbAsa.getSelectedIndex()==5) { TScoreAsa.setText("1"); } else { TScoreAsa.setText("0"); }
        hitungTotal();
    }
    private void CmbAsaKeyPressed(java.awt.event.KeyEvent evt) {
        Valid.pindah(evt, CmbJenis, CmbTTime);
    }
    private void CmbTTimeItemStateChanged(java.awt.event.ItemEvent evt) {
        if(CmbTTime.getSelectedIndex()==2) { TScoreTTime.setText("1"); } else { TScoreTTime.setText("0"); }
        hitungTotal();
    }
    private void CmbTTimeKeyPressed(java.awt.event.KeyEvent evt) {
        Valid.pindah(evt, CmbAsa, TAntibiotik);
    }
    private void TDiagnosisKeyPressed(java.awt.event.KeyEvent evt) {
        Valid.pindah(evt, TglInfeksi, CmbJenis);
    }
    private void TAntibiotikKeyPressed(java.awt.event.KeyEvent evt) {
        Valid.pindah(evt, CmbTTime, TKeterangan);
    }
    private void TKeteranganKeyPressed(java.awt.event.KeyEvent evt) {
        Valid.pindah(evt, TAntibiotik, BtnSimpan);
    }
    private void isHitung() {
        try {
            int scoreJenis = Integer.parseInt(TScoreJenis.getText().trim().isEmpty() ? "0" : TScoreJenis.getText().trim());
            int scoreAsa = Integer.parseInt(TScoreAsa.getText().trim().isEmpty() ? "0" : TScoreAsa.getText().trim());
            int scoreTTime = Integer.parseInt(TScoreTTime.getText().trim().isEmpty() ? "0" : TScoreTTime.getText().trim());
            TTotalScore.setText(String.valueOf(scoreJenis + scoreAsa + scoreTTime));
        } catch (Exception e) {
            TTotalScore.setText("0");
        }
    }

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_PAGE_DOWN){
            isRawat();
        }else{
            Valid.pindah(evt,TCari,TglOperasi);
        }
    }
    private void TPasienKeyPressed(java.awt.event.KeyEvent evt) {
        Valid.pindah(evt,TCari,BtnSimpan);
    }
    private void TanggalKeyPressed(java.awt.event.KeyEvent evt) {}
    private void TNoRMKeyPressed(java.awt.event.KeyEvent evt) {}
    
    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (Exception e) {
            }
        }
    }
    private void tbObatKeyPressed(java.awt.event.KeyEvent evt) {
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==java.awt.event.KeyEvent.VK_ENTER)||(evt.getKeyCode()==java.awt.event.KeyEvent.VK_UP)||(evt.getKeyCode()==java.awt.event.KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (Exception e) {
                }
            }
        }
    }
    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }
    }
    private void MnCatatanCekGDSActionPerformed(java.awt.event.ActionEvent evt) {}
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH, 176));
            FormInput.setVisible(true);      
            ChkInput.setVisible(true);
        }else if(ChkInput.isSelected()==false){           
            ChkInput.setVisible(false);            
            PanelInput.setPreferredSize(new Dimension(WIDTH, 20));
            FormInput.setVisible(false);      
            ChkInput.setVisible(true);
        }
    }
    
    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {
        isForm();
    }
    
    private void isRawat() {
        try {
            ps=koneksi.prepareStatement("select reg_periksa.no_rkm_medis,pasien.nm_pasien "+
                        "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                        "where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,TNoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    TPasien.setText(rs.getString("nm_pasien"));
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
    public void isCek(){
        BtnSimpan.setEnabled(akses.getdata_HAIs());
        BtnHapus.setEnabled(akses.getdata_HAIs());
        BtnPrint.setEnabled(akses.getdata_HAIs());
    }

    public void setNoRm(String norwt,Date tgl1,Date tgl2) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari1.setDate(tgl1);
        DTPCari2.setDate(tgl2);
        isRawat();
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
    private widget.ComboBox CmbAsa;
    private widget.ComboBox CmbJenis;
    private widget.ComboBox CmbTTime;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.PanelBiasa FormInput;
    private widget.Label LCount;
    private widget.Label LblAntibiotik;
    private widget.Label LblAsa;
    private widget.Label LblDiag;
    private widget.Label LblJenis;
    private widget.Label LblKet;
    private widget.Label LblScoreA;
    private widget.Label LblScoreJ;
    private widget.Label LblScoreT;
    private widget.Label LblTTime;
    private widget.Label LblTglInf;
    private widget.Label LblTglOp;
    private widget.Label LblTotal;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.TextBox TAntibiotik;
    private widget.TextBox TCari;
    private widget.ComboBox TDiagnosis;
    private widget.TextBox TKeterangan;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.TextBox TScoreAsa;
    private widget.TextBox TScoreJenis;
    private widget.TextBox TScoreTTime;
    private widget.TextBox TTotalScore;
    private widget.Tanggal TglInfeksi;
    private widget.Tanggal TglOperasi;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel4;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
}
