/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package bridging;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import keuangan.DlgJnsPerawatanRadiologi;
import simrskhanza.DlgCariLoinc;
import simrskhanza.DlgCariSnomed;

/**
 *
 * @author dosen
 */
public final class SatuSehatMapingRadiologiCustom extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private DlgCariSnomed snomed=new DlgCariSnomed(null,false);
    private DlgCariLoinc loinc=new DlgCariLoinc(null,false);
    private PreparedStatement ps;
    private ResultSet rs;    
    private int i=0;
    private DlgJnsPerawatanRadiologi pemeriksaan=new DlgJnsPerawatanRadiologi(null,false);

    /** Creates new form DlgJnsPerawatanRalan
     * @param parent
     * @param modal */
    public SatuSehatMapingRadiologiCustom(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
                "Periksa Code","Pemeriksaan System","Kode Periksa","Nama Pemeriksaan","Pemeriksaan Display",
                "Sampel Code","Sampel System","Sampel Display"
            }){
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbJnsPerawatan.setModel(tabMode);

        tbJnsPerawatan.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbJnsPerawatan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 8; i++) {
            TableColumn column = tbJnsPerawatan.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(80);
            }else if(i==1){
                column.setPreferredWidth(200);
            }else if(i==2){
                column.setPreferredWidth(85);
            }else if(i==3){
                column.setPreferredWidth(200);
            }else if(i==4){
                column.setPreferredWidth(200);
            }else if(i==5){
                column.setPreferredWidth(85);
            }else if(i==6){
                column.setPreferredWidth(200);
            }else if(i==7){
                column.setPreferredWidth(200);
            }
        }
        tbJnsPerawatan.setDefaultRenderer(Object.class, new WarnaTable());

        KodePemeriksaan.setDocument(new batasInput((byte)15).getKata(KodePemeriksaan)); 
        Code.setDocument(new batasInput((byte)15).getKata(Code)); 
        RadiologiSystem.setDocument(new batasInput((byte)100).getKata(RadiologiSystem)); 
        Display.setDocument(new batasInput((byte)80).getKata(Display)); 
        SampelCode.setDocument(new batasInput((byte)15).getKata(SampelCode)); 
        SampelRadiologiSystem.setDocument(new batasInput((byte)100).getKata(SampelRadiologiSystem)); 
        SampelDisplay.setDocument(new batasInput((byte)80).getKata(SampelDisplay)); 
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));                  
        
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        tampil();
                    }
                }
            });
        }  
        
        pemeriksaan.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(pemeriksaan.getTable().getSelectedRow()!= -1){                    
                    KodePemeriksaan.setText(pemeriksaan.getTable().getValueAt(pemeriksaan.getTable().getSelectedRow(),1).toString());
                    NamaPemeriksaan.setText(pemeriksaan.getTable().getValueAt(pemeriksaan.getTable().getSelectedRow(),2).toString());
                }
                btnBarang.requestFocus();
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
        
        pemeriksaan.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    pemeriksaan.dispose();
                }  
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
        loinc.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(loinc.getTable().getSelectedRow()!= -1){                    
                    Code.setText(loinc.getTable().getValueAt(loinc.getTable().getSelectedRow(),0).toString());
                    Display.setText(loinc.getTable().getValueAt(loinc.getTable().getSelectedRow(),1).toString());
                    RadiologiSystem.setText(loinc.getTable().getValueAt(loinc.getTable().getSelectedRow(),2).toString());
                                        
                }
                loinc.requestFocus();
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
        
        loinc.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    loinc.dispose();
                }  
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
        snomed.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(snomed.getTable().getSelectedRow()!= -1){                    
                    SampelRadiologiSystem.setText(snomed.getTable().getValueAt(snomed.getTable().getSelectedRow(),0).toString());
                    SampelCode.setText(snomed.getTable().getValueAt(snomed.getTable().getSelectedRow(),1).toString());
                    SampelDisplay.setText(snomed.getTable().getValueAt(snomed.getTable().getSelectedRow(),2).toString());
                                        
                }
                snomed.requestFocus();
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
        
        snomed.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    snomed.dispose();
                }  
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
        ChkInput.setSelected(false);
        isForm();

        BtnAutoMap = new widget.Button();
        java.net.URL iconAutoMap = getClass().getResource("/picture/system-software-update.png");
        if (iconAutoMap != null) BtnAutoMap.setIcon(new javax.swing.ImageIcon(iconAutoMap));
        BtnAutoMap.setText("Auto Map");
        BtnAutoMap.setToolTipText("Auto mapping LOINC untuk tindakan radiologi yang belum dimapping (cari otomatis ke cache/loinc.iyem - referensi resmi SATUSEHAT)");
        BtnAutoMap.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnAutoMap.addActionListener(e -> btnAutoMapActionPerformed());
        panelGlass8.add(BtnAutoMap);

        BtnMapOnline = new widget.Button();
        java.net.URL iconMapOnline = getClass().getResource("/picture/network.png");
        if (iconMapOnline == null) iconMapOnline = getClass().getResource("/picture/system-software-update.png");
        if (iconMapOnline != null) BtnMapOnline.setIcon(new javax.swing.ImageIcon(iconMapOnline));
        BtnMapOnline.setText("Map Online");
        BtnMapOnline.setToolTipText("Cari LOINC (referensi resmi cache/loinc.iyem + NLM) & SNOMED sampel (online) untuk semua tindakan yang belum dimapping");
        BtnMapOnline.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnMapOnline.addActionListener(e -> btnMapOnlineActionPerformed());
        panelGlass8.add(BtnMapOnline);

        BtnUpdateOnline = new widget.Button();
        java.net.URL iconUpdateOnline = getClass().getResource("/picture/edit_f2.png");
        if (iconUpdateOnline != null) BtnUpdateOnline.setIcon(new javax.swing.ImageIcon(iconUpdateOnline));
        BtnUpdateOnline.setText("Update");
        BtnUpdateOnline.setToolTipText("Cari ulang & pilih kandidat LOINC/SNOMED untuk baris mapping yang dipilih");
        BtnUpdateOnline.setPreferredSize(new java.awt.Dimension(90, 30));
        BtnUpdateOnline.addActionListener(e -> btnUpdateOnlineActionPerformed());
        panelGlass8.add(BtnUpdateOnline);
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        NamaPemeriksaan = new widget.TextBox();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJnsPerawatan = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnPrint = new widget.Button();
        BtnAll = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        FormInput = new widget.PanelBiasa();
        jLabel4 = new widget.Label();
        KodePemeriksaan = new widget.TextBox();
        btnBarang = new widget.Button();
        Code = new widget.TextBox();
        jLabel9 = new widget.Label();
        jLabel10 = new widget.Label();
        Display = new widget.TextBox();
        RadiologiSystem = new widget.TextBox();
        jLabel11 = new widget.Label();
        jLabel12 = new widget.Label();
        SampelCode = new widget.TextBox();
        SampelDisplay = new widget.TextBox();
        jLabel5 = new widget.Label();
        SampelRadiologiSystem = new widget.TextBox();
        btnSnomed = new widget.Button();
        btnLoinc = new widget.Button();

        NamaPemeriksaan.setEditable(false);
        NamaPemeriksaan.setHighlighter(null);
        NamaPemeriksaan.setName("NamaPemeriksaan"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Data Mapping Tindakan Radiologi Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbJnsPerawatan.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJnsPerawatan.setName("tbJnsPerawatan"); // NOI18N
        tbJnsPerawatan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbJnsPerawatanMouseClicked(evt);
            }
        });
        tbJnsPerawatan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbJnsPerawatanKeyReleased(evt);
            }
        });
        Scroll.setViewportView(tbJnsPerawatan);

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

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(450, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('2');
        BtnCari.setToolTipText("Alt+2");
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
        jLabel7.setPreferredSize(new java.awt.Dimension(75, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(660, 155));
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

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 104));
        FormInput.setLayout(null);

        jLabel4.setText("Periksa System :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(365, 10, 100, 23);

        KodePemeriksaan.setEditable(false);
        KodePemeriksaan.setHighlighter(null);
        KodePemeriksaan.setName("KodePemeriksaan"); // NOI18N
        FormInput.add(KodePemeriksaan);
        KodePemeriksaan.setBounds(240, 10, 110, 23);

        btnBarang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnBarang.setMnemonic('1');
        btnBarang.setToolTipText("Alt+1");
        btnBarang.setName("btnBarang"); // NOI18N
        btnBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBarangActionPerformed(evt);
            }
        });
        btnBarang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnBarangKeyPressed(evt);
            }
        });
        FormInput.add(btnBarang);
        btnBarang.setBounds(350, 10, 28, 23);

        Code.setHighlighter(null);
        Code.setName("Code"); // NOI18N
        Code.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CodeKeyPressed(evt);
            }
        });
        FormInput.add(Code);
        Code.setBounds(99, 10, 110, 23);

        jLabel9.setText("Periksa Code :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(0, 10, 95, 23);

        jLabel10.setText("Periksa Display :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(0, 40, 95, 23);

        Display.setHighlighter(null);
        Display.setName("Display"); // NOI18N
        Display.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DisplayKeyPressed(evt);
            }
        });
        FormInput.add(Display);
        Display.setBounds(99, 40, 625, 23);

        RadiologiSystem.setHighlighter(null);
        RadiologiSystem.setName("RadiologiSystem"); // NOI18N
        RadiologiSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RadiologiSystemKeyPressed(evt);
            }
        });
        FormInput.add(RadiologiSystem);
        RadiologiSystem.setBounds(469, 10, 255, 23);

        jLabel11.setText("Sampel Code :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(0, 70, 95, 23);

        jLabel12.setText("Sampel Display :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(0, 100, 95, 23);

        SampelCode.setHighlighter(null);
        SampelCode.setName("SampelCode"); // NOI18N
        SampelCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SampelCodeKeyPressed(evt);
            }
        });
        FormInput.add(SampelCode);
        SampelCode.setBounds(99, 70, 160, 23);

        SampelDisplay.setHighlighter(null);
        SampelDisplay.setName("SampelDisplay"); // NOI18N
        SampelDisplay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SampelDisplayKeyPressed(evt);
            }
        });
        FormInput.add(SampelDisplay);
        SampelDisplay.setBounds(99, 100, 625, 23);

        jLabel5.setText("Sampel System :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(305, 70, 100, 23);

        SampelRadiologiSystem.setHighlighter(null);
        SampelRadiologiSystem.setName("SampelRadiologiSystem"); // NOI18N
        SampelRadiologiSystem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SampelRadiologiSystemKeyPressed(evt);
            }
        });
        FormInput.add(SampelRadiologiSystem);
        SampelRadiologiSystem.setBounds(409, 70, 315, 23);

        btnSnomed.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnSnomed.setMnemonic('1');
        btnSnomed.setToolTipText("Alt+1");
        btnSnomed.setName("btnSnomed"); // NOI18N
        btnSnomed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSnomedActionPerformed(evt);
            }
        });
        btnSnomed.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnSnomedKeyPressed(evt);
            }
        });
        FormInput.add(btnSnomed);
        btnSnomed.setBounds(260, 70, 28, 23);

        btnLoinc.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnLoinc.setMnemonic('1');
        btnLoinc.setToolTipText("Alt+1");
        btnLoinc.setName("btnLoinc"); // NOI18N
        btnLoinc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoincActionPerformed(evt);
            }
        });
        btnLoinc.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnLoincKeyPressed(evt);
            }
        });
        FormInput.add(btnLoinc);
        btnLoinc.setBounds(210, 10, 28, 23);

        PanelInput.add(FormInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBarangActionPerformed
        pemeriksaan.isCek();
        pemeriksaan.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        pemeriksaan.setLocationRelativeTo(internalFrame1);
        pemeriksaan.setVisible(true);
}//GEN-LAST:event_btnBarangActionPerformed

    private void btnBarangKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnBarangKeyPressed
        Valid.pindah(evt, RadiologiSystem, Display);
}//GEN-LAST:event_btnBarangKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(Code.getText().trim().equals("")){
            Valid.textKosong(Code,"Periksa Code");
        }else if(RadiologiSystem.getText().trim().equals("")){
            Valid.textKosong(RadiologiSystem,"Pemeriksaan System");
        }else if(NamaPemeriksaan.getText().trim().equals("")){
            Valid.textKosong(NamaPemeriksaan,"Nama Pemeriksaan");
        }else if(Display.getText().trim().equals("")){
            Valid.textKosong(Display,"Pemeriksaan Display");
        }else if(SampelCode.getText().trim().equals("")){
            Valid.textKosong(SampelCode,"Sampel Code");
        }else if(SampelRadiologiSystem.getText().trim().equals("")){
            Valid.textKosong(SampelRadiologiSystem,"Sampel System");
        }else if(SampelDisplay.getText().trim().equals("")){
            Valid.textKosong(SampelDisplay,"Sampel Display");
        }else{
            if(!lolosCekLoinc()) return;
            if(Sequel.menyimpantf("satu_sehat_mapping_radiologi","?,?,?,?,?,?,?","Mapping Tindakan Radiologi",7,new String[]{
                KodePemeriksaan.getText(),Code.getText(),RadiologiSystem.getText(),Display.getText(),SampelCode.getText(),SampelRadiologiSystem.getText(),SampelDisplay.getText()
            })==true){
                tabMode.addRow(new String[]{
                    Code.getText(),RadiologiSystem.getText(),KodePemeriksaan.getText(),NamaPemeriksaan.getText(),Display.getText(),SampelCode.getText(),SampelRadiologiSystem.getText(),SampelDisplay.getText()
                });
                emptTeks();
                LCount.setText(""+tabMode.getRowCount());
            }                
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{Valid.pindah(evt,SampelDisplay, BtnBatal);}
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
        if(Valid.hapusTabletf(tabMode,KodePemeriksaan,"satu_sehat_mapping_radiologi","kd_jenis_prw")==true){
            tabMode.removeRow(tbJnsPerawatan.getSelectedRow());
            emptTeks();
            LCount.setText(""+tabMode.getRowCount());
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
        if(Code.getText().trim().equals("")){
            Valid.textKosong(Code,"Periksa Code");
        }else if(RadiologiSystem.getText().trim().equals("")){
            Valid.textKosong(RadiologiSystem,"Pemeriksaan System");
        }else if(NamaPemeriksaan.getText().trim().equals("")){
            Valid.textKosong(NamaPemeriksaan,"Nama Pemeriksaan");
        }else if(Display.getText().trim().equals("")){
            Valid.textKosong(Display,"Pemeriksaan Display");
        }else if(SampelCode.getText().trim().equals("")){
            Valid.textKosong(SampelCode,"Sampel Code");
        }else if(SampelRadiologiSystem.getText().trim().equals("")){
            Valid.textKosong(SampelRadiologiSystem,"Sampel System");
        }else if(SampelDisplay.getText().trim().equals("")){
            Valid.textKosong(SampelDisplay,"Sampel Display");
        }else{
            if(!lolosCekLoinc()) return;
            if(tbJnsPerawatan.getSelectedRow()>-1){
                if(Sequel.mengedittf("satu_sehat_mapping_radiologi","kd_jenis_prw=?","kd_jenis_prw=?,code=?,system=?,display=?,sampel_code=?,sampel_system=?,sampel_display=?",8,new String[]{
                        KodePemeriksaan.getText(),Code.getText(),RadiologiSystem.getText(),Display.getText(),SampelCode.getText(),SampelRadiologiSystem.getText(),SampelDisplay.getText(),tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),2).toString()
                    })==true){
                    tabMode.setValueAt(Code.getText(),tbJnsPerawatan.getSelectedRow(),0);
                    tabMode.setValueAt(RadiologiSystem.getText(),tbJnsPerawatan.getSelectedRow(),1);
                    tabMode.setValueAt(KodePemeriksaan.getText(),tbJnsPerawatan.getSelectedRow(),2);
                    tabMode.setValueAt(NamaPemeriksaan.getText(),tbJnsPerawatan.getSelectedRow(),3);
                    tabMode.setValueAt(Display.getText(),tbJnsPerawatan.getSelectedRow(),4);
                    tabMode.setValueAt(SampelCode.getText(),tbJnsPerawatan.getSelectedRow(),5);
                    tabMode.setValueAt(SampelRadiologiSystem.getText(),tbJnsPerawatan.getSelectedRow(),6);
                    tabMode.setValueAt(SampelDisplay.getText(),tbJnsPerawatan.getSelectedRow(),7);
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
                param.put("parameter","%"+TCari.getText().trim()+"%");
                Valid.MyReport("rptMapingPemeriksaanRadiologiSatuSehat.jasper","report","::[ Mapping Pemeriksaan Radiologi Satu Sehat Kemenkes ]::",param);            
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
        tampil();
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
        tampil();
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            tampil();
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void tbJnsPerawatanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbJnsPerawatanMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbJnsPerawatanMouseClicked

    private void tbJnsPerawatanKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbJnsPerawatanKeyReleased
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbJnsPerawatanKeyReleased

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void CodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CodeKeyPressed
        Valid.pindah(evt, TCari, RadiologiSystem);
    }//GEN-LAST:event_CodeKeyPressed

    private void RadiologiSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RadiologiSystemKeyPressed
        Valid.pindah(evt, btnBarang, Display);
    }//GEN-LAST:event_RadiologiSystemKeyPressed

    private void DisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DisplayKeyPressed
        Valid.pindah(evt, RadiologiSystem, SampelCode);
    }//GEN-LAST:event_DisplayKeyPressed

    private void SampelCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SampelCodeKeyPressed
        Valid.pindah(evt, Display, SampelRadiologiSystem);
    }//GEN-LAST:event_SampelCodeKeyPressed

    private void SampelDisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SampelDisplayKeyPressed
        Valid.pindah(evt, SampelRadiologiSystem, BtnSimpan);
    }//GEN-LAST:event_SampelDisplayKeyPressed

    private void SampelRadiologiSystemKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SampelRadiologiSystemKeyPressed
        Valid.pindah(evt, SampelCode, SampelDisplay);
    }//GEN-LAST:event_SampelRadiologiSystemKeyPressed

    private void btnSnomedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSnomedActionPerformed
        snomed.isCek();
        snomed.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        snomed.setLocationRelativeTo(internalFrame1);
        snomed.setVisible(true);
    }//GEN-LAST:event_btnSnomedActionPerformed

    private void btnSnomedKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnSnomedKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSnomedKeyPressed

    private void btnLoincActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoincActionPerformed
        loinc.isCek();
        loinc.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        loinc.setLocationRelativeTo(internalFrame1);
        loinc.setVisible(true);        // TODO add your handling code here:
    }//GEN-LAST:event_btnLoincActionPerformed

    private void btnLoincKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnLoincKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLoincKeyPressed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatMapingRadiologiCustom dialog = new SatuSehatMapingRadiologiCustom(new javax.swing.JFrame(), true);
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
    private widget.TextBox Code;
    private widget.TextBox Display;
    private widget.PanelBiasa FormInput;
    private widget.TextBox KodePemeriksaan;
    private widget.Label LCount;
    private widget.TextBox NamaPemeriksaan;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox RadiologiSystem;
    private widget.TextBox SampelCode;
    private widget.TextBox SampelDisplay;
    private widget.TextBox SampelRadiologiSystem;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.Button btnBarang;
    private widget.Button btnLoinc;
    private widget.Button btnSnomed;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel4;
    private widget.Label jLabel5;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbJnsPerawatan;
    // End of variables declaration//GEN-END:variables
    private widget.Button BtnAutoMap;
    private widget.Button BtnMapOnline;
    private widget.Button BtnUpdateOnline;

    /** {keywords, loincCode, loincDisplay, snomed_code, snomed_display} */
    private String[][] getRadiologiMappings() {
        return new String[][] {
            // ============ X-RAY THORAX ============
            {"THORAX|FOTO THORAX|COR ANALISA|CHEST X|RONTGEN THORAX", "36643-5", "XR Chest 2 views", "302551006", "Entire Thorax"},
            // ============ X-RAY VERTEBRA ============
            {"V CERVICAL|VERTEBRA CERVICAL|CERV SPINE|CERVICAL SPINE", "36004-9", "XR Cervical spine AP and Lateral", "122494008", "Cervical spine structure"},
            {"V THORACAL|VERTEBRA THORACAL|THORACIC SPINE", "36089-0", "XR Thoracic spine AP and Lateral", "122495009", "Thoracic spine structure"},
            {"V LUMBOSACRAL|VERTEBRA LUMBO|LUMBAL|LUMBAR", "36022-1", "XR Lumbar spine AP and Lateral", "122496005", "Lumbosacral spine structure"},
            {"OS COCCYGEUS|COCCYX|SACRUM|SACROCOCCYGEAL", "36090-8", "XR Sacrum and Coccyx", "64688005", "Coccyx structure"},
            // ============ X-RAY KEPALA ============
            {"CRANIUM|SKULL|SCHEDEL|KEPALA|SCHEDEL", "36645-0", "XR Skull AP", "421060004", "Structure of skull"},
            {"SINUS PARANASAL|SINUS PNS|WATERS|SINUSES", "36019-7", "XR Sinuses", "54066008", "Paranasal sinus structure"},
            {"MASTOID|MASTOIDEUS", "36017-1", "XR Mastoids", "59066005", "Mastoid structure"},
            {"TMJ|TEMPOROMANDIBULAR", "36023-9", "XR Temporomandibular joint", "53620006", "Temporomandibular joint structure"},
            {"Os Nasal|NASAL BONE|OS NASAL", "36016-3", "XR Nasal bones", "74996004", "Nasal bone structure"},
            {"Soft Tissue Leher|JARINGAN LUNAK LEHER|SOFT TISSUE NECK", "36016-3", "XR Soft tissue Neck", "45048000", "Neck structure"},
            // ============ X-RAY EKSTREMITAS ATAS ============
            {"SHOULDER JOINT|SENDI BAHU|ART HUMERI", "36020-5", "XR Shoulder", "16982005", "Shoulder region structure"},
            {"CLAVICULA|CLAVICLE", "24618-1", "XR Clavicle", "51299004", "Clavicle structure"},
            {"HUMERUS", "36009-8", "XR Humerus", "85050009", "Humerus structure"},
            {"ART CUBITI|ELBOW|SIKU", "36005-6", "XR Elbow", "127949000", "Elbow joint structure"},
            {"ANTEBRACHI|FOREARM|LENGAN BAWAH", "36003-1", "XR Forearm", "14975008", "Forearm structure"},
            {"WRIST|PERGELANGAN TANGAN|ART RADIOCARPALIA", "36054-4", "XR Wrist", "74670003", "Wrist joint structure"},
            {"MANUS|TANGAN|HAND", "36007-2", "XR Hand", "85151006", "Hand structure"},
            {"EKTREMITAS ATAS|EXTREMITAS ATAS|UPPER EXTREMITY", "36026-2", "XR Upper extremity", "53120007", "Upper limb structure"},
            // ============ X-RAY EKSTREMITAS BAWAH ============
            {"PELVIS|PANGGUL", "36014-8", "XR Pelvis", "816094009", "Pelvis structure"},
            {"FEMUR|PAHA", "36006-4", "XR Femur", "71341001", "Femur structure"},
            {"ART GENU|GENU|LUTUT|KNEE", "36011-4", "XR Knee", "57171008", "Knee joint structure"},
            {"CRURIS|TIBIA|FIBULA|BETIS", "36012-2", "XR Tibia and fibula", "48979004", "Tibiofibular joint structure"},
            {"ANKEL|ANKLE|PERGELANGAN KAKI", "36002-3", "XR Ankle", "70258002", "Ankle joint structure"},
            {"PEDIS|KAKI|FOOT", "36008-0", "XR Foot", "56459004", "Foot structure"},
            {"EKTREMITAS BAWAH|EXTREMITAS BAWAH|LOWER EXTREMITY", "36013-0", "XR Lower extremity", "61685007", "Lower limb structure"},
            // ============ X-RAY ABDOMEN ============
            {"BNO|ABDOMEN|FOTO POLOS ABDOMEN", "36293-9", "XR Abdomen 3 Views", "818983003", "Abdomen"},
            {"APPENDICOGRAM|APPENDIX|APENDIKS", "36293-9", "XR Abdomen AP", "818983003", "Abdomen"},
            {"COLON IN LOOP|COLON LOOP|BARIUM ENEMA", "24581-1", "XR Colon double contrast Barium enema", "71854001", "Colon structure"},
            {"OESOFAGUS MAAG|OMD|UPPER GI|BARIUM MEAL", "24570-4", "XR Upper GI tract", "21719001", "Stomach structure"},
            {"FOLLOW THROUGH|SMALL BOWEL|USUS HALUS", "24573-8", "XR Small bowel", "30315005", "Small intestine structure"},
            {"CYSTOGRAM|VESIKA URINARIA|BLADDER", "24596-9", "XR Bladder", "89837001", "Urinary bladder structure"},
            {"URETHRO CYSTOGRAM|UCG|URETHRA", "24597-7", "XR Urethra", "13648007", "Urethra structure"},
            {"BNO-IVP|IVP|PYELOGRAM", "24600-9", "XR Kidney", "64033007", "Kidney structure"},
            {"FISTULOGRAFI|FISTULA", "24593-6", "XR Fistula", "818983003", "Abdomen"},
            {"HSG|HYSTEROSALPINGO|TUBA|UTERUS", "24605-8", "XR Uterus and fallopian tube", "35039007", "Uterus structure"},
            {"ERCP", "24604-1", "XR Bile duct and pancreatic duct", "28273000", "Bile duct structure"},
            // ============ X-RAY KHUSUS ============
            {"MAMMOGRAFI|MAMMOGRAPHY|MAMMO", "24606-6", "MG Breast Screening", "76752008", "Breast structure"},
            {"BONE AGE|UMUR TULANG", "24647-0", "XR Hand for bone age", "85151006", "Hand structure"},
            {"BONE SURVEY|SURVEY TULANG", "24648-8", "XR Skeleton Survey", "113192009", "Bone structure"},
            {"SCOLIOSIS|SKOLIOSIS|WHOLE SPINE", "36642-7", "XR Spine scoliosis", "421060004", "Structure of skull"},
            {"DENTAL ALVEOLAR|PERIAPICAL|GIGI|DENTAL", "26452-9", "XR Dental panoramic", "38988000", "Dental structure"},
            {"PANORAMIC|PANORAMIK|OPG", "26452-9", "XR Dental panoramic", "38988000", "Dental structure"},
            {"GUIDE FLUOROSKOPI|FLUOROSKOPI|FLUOROSCOPY", "24600-9", "XR Guidance for procedure", "818983003", "Abdomen"},
            // ============ CT SCAN ============
            {"CT KEPALA|CT BRAIN|CT HEAD|CT CEREBRUM", "24725-4", "CT Head", "12738006", "Brain structure"},
            {"CT NASOPHARING|CT NASOPHARYNX", "24735-3", "CT Nasopharynx and Neck", "71836000", "Nasopharyngeal structure"},
            {"CT SINUS|CT PARANASAL", "24736-1", "CT Sinuses", "54066008", "Paranasal sinus structure"},
            {"CT ORBITA|CT ORBIT", "24734-6", "CT Orbit", "81745001", "Orbit structure"},
            {"CT LEHER|CT NECK|CT THYROID", "24740-3", "CT Neck", "45048000", "Neck structure"},
            {"CT THORAX|CT CHEST|CT PARU", "24627-2", "CT Chest", "51185008", "Chest structure"},
            {"CT ABDOMEN", "24600-9", "CT Abdomen", "818983003", "Abdomen"},
            {"CT PELVIS", "24609-1", "CT Pelvis", "816094009", "Pelvis structure"},
            {"CT SHOULDER|CT BAHU", "24775-9", "CT Shoulder", "16982005", "Shoulder region structure"},
            {"CT VERTEBRAE|CT VERTEBRAL|CT LUMBAL|CT THORACAL", "24769-2", "CT Spine", "421060004", "Structure of skull"},
            {"CT MYELOCERVICAL|CT MYELOTHORACAL|CT MYELOGRAFI|MYELOGRAPHY", "24728-8", "CT Spine Myelography", "421060004", "Structure of skull"},
            {"CT COLONOGRAFI|CT COLON|CT COLONOSCOPY|COLONOGRAFI", "79065-1", "CT Colon", "71854001", "Colon structure"},
            {"CT ANGIOGRAFI|CT ANGIOGRAPHY|CTA", "24610-9", "CT Angiogram", "59820001", "Blood vessel structure"},
            {"CT CARDIAC|CT JANTUNG|CT HEART|CT CORONARY", "79065-1", "CT Heart", "80891009", "Heart structure"},
            {"CT BRAIN PERFUSI|BRAIN PERFUSION|PERFUSI OTAK", "24725-4", "CT Head Perfusion", "12738006", "Brain structure"},
            // ============ USG ============
            {"USG ABDOMEN ATAS|USG HEPAR|USG LIVER|USG UPPER ABDOMEN", "24558-9", "US Abdomen", "818983003", "Abdomen"},
            {"USG ABDOMEN BAWAH|USG LOWER ABDOMEN|USG PELVIS", "76700-5", "US Pelvis", "816094009", "Pelvis structure"},
            {"USG THYROID|USG TIROID", "24660-5", "US Thyroid", "69748006", "Thyroid structure"},
            {"USG LEHER|USG NECK", "24660-5", "US Neck", "45048000", "Neck structure"},
            {"USG CRANIAL BAYI|USG KEPALA BAYI|CRANIAL USG", "24584-5", "US Head", "12738006", "Brain structure"},
            {"USG SCROTUM|USG TESTIS|SCROTAL USG", "24656-3", "US Scrotum", "20233005", "Scrotal structure"},
            {"USG MUSKULO|USG MUSKULOSKELETAL|MUSCULOSKELETAL USG", "24697-7", "US Musculoskeletal", "53120007", "Upper limb structure"},
            {"USG DOPPLER|DOPPLER USG|VASCULAR USG", "24701-7", "US Doppler", "59820001", "Blood vessel structure"},
            {"USG GUIDE|USG GUIDED|GUIDE USG|BIOPSI|PUNGSI", "24558-9", "US Guidance for procedure", "818983003", "Abdomen"},
        };
    }

    private boolean kwMatch(String name, String keywords) {
        String n = name.toUpperCase();
        for (String kw : keywords.split("\\|")) {
            if (n.contains(kw.toUpperCase())) return true;
        }
        return false;
    }

    /**
     * Kumpulkan kandidat auto-mapping untuk tindakan radiologi yang BELUM
     * dimapping — TIDAK langsung menyimpan. Untuk tiap tindakan:
     *   - Kode LOINC dicari OTOMATIS ke cache/loinc.iyem (daftar resmi SATUSEHAT;
     *     fallback NLM) lewat {@link #cariLoincLokalKeyword}, diambil kandidat
     *     ber-skor tertinggi -> DIJAMIN kode aktif.
     *   - Kode sampel (SNOMED bodySite) memakai kamus kata kunci lokal
     *     {@link #getRadiologiMappings()} sebagai perkiraan awal (kolom m[1]/m[2]
     *     kamus = kode LOINC lama, TIDAK dipakai lagi).
     * Setiap baris: {kd_jenis_prw, nama_pemeriksaan, code, system, display,
     * sampel_code, sampel_system, sampel_display}.
     */
    private java.util.List<String[]> kumpulkanAutoMap() {
        java.util.List<String[]> hasil = new java.util.ArrayList<>();
        String[][] kamus = getRadiologiMappings();
        try {
            PreparedStatement psSelect = koneksi.prepareStatement(
                "SELECT j.kd_jenis_prw, j.nm_perawatan FROM jns_perawatan_radiologi j " +
                "WHERE NOT EXISTS (SELECT 1 FROM satu_sehat_mapping_radiologi m WHERE m.kd_jenis_prw = j.kd_jenis_prw) " +
                "ORDER BY j.nm_perawatan");
            ResultSet rsSelect = psSelect.executeQuery();
            while (rsSelect.next()) {
                String kd = rsSelect.getString("kd_jenis_prw");
                String nama = rsSelect.getString("nm_perawatan");
                if (nama == null || nama.trim().isEmpty()) continue;

                // --- LOINC otomatis dari cache/loinc.iyem (kd sering istilah Inggris; fallback nama) ---
                java.util.List<String[]> kandidat = cariLoincLokalKeyword(kd, kd);
                if (kandidat.isEmpty()) kandidat = cariLoincLokalKeyword(nama, nama);
                if (kandidat.isEmpty()) continue;            // kode utama LOINC wajib
                // pilih kandidat ber-skor terbaik terhadap kd (Inggris) ATAU nama
                String[] best = kandidat.get(0);
                int bestScore = Integer.MIN_VALUE;
                for (String[] c : kandidat) {
                    int sc = Math.max(scoreMatchRad(kd, c[2]).score, scoreMatchRad(nama, c[2]).score);
                    if (sc > bestScore) { bestScore = sc; best = c; }
                }
                String lDisp = best[2].length() > 80 ? best[2].substring(0, 80) : best[2];

                // --- SNOMED bodySite dari kamus kata kunci lokal (perkiraan, user review) ---
                String sCode = "", sSys = "http://snomed.info/sct", sDisp = "";
                for (String[] m : kamus) {
                    if (kwMatch(nama, m[0])) {
                        sCode = m[3];
                        sDisp = m[4].length() > 80 ? m[4].substring(0, 80) : m[4];
                        break;
                    }
                }

                hasil.add(new String[]{ kd, nama, best[0], best[1], lDisp, sCode, sSys, sDisp });
            }
            rsSelect.close(); psSelect.close();
        } catch (Exception e) {
            System.out.println("kumpulkanAutoMap error: " + e);
        }
        return hasil;
    }

    /**
     * Tombol "Auto Map": cari kandidat LOINC OTOMATIS ke cache/loinc.iyem
     * (referensi resmi SATUSEHAT) untuk semua tindakan yang belum dimapping,
     * lalu tampilkan preview dengan checkbox — user pilih sendiri baris yang
     * mau disimpan (tidak langsung commit).
     */
    private void btnAutoMapActionPerformed() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        java.util.List<String[]> hasil = kumpulkanAutoMap();
        setCursor(Cursor.getDefaultCursor());

        if (hasil.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Tidak ada kandidat ditemukan.\n" +
                "(Semua sudah termapping, atau nama tindakan tidak cocok dengan\n" +
                "istilah di cache/loinc.iyem — coba mapping manual + tombol LOINC.)",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        showPreviewAutoMap(hasil);
    }

    /** Preview hasil Auto Map dengan checkbox; hanya baris tercentang yang disimpan saat "Simpan Dipilih". */
    private void showPreviewAutoMap(java.util.List<String[]> rows) {
        String[] cols = {"Pilih","Kode Jenis","Nama Pemeriksaan","Kode LOINC","Display LOINC","Kode Sampel (SNOMED)"};
        DefaultTableModel mdl = new DefaultTableModel(null, cols) {
            @Override public boolean isCellEditable(int r, int c) { return c == 0; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        };
        for (String[] r : rows) mdl.addRow(new Object[]{Boolean.FALSE, r[0], r[1], r[2], r[4], r[5]});

        JTable tbl = new JTable(mdl);
        tbl.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tbl.setRowHeight(28);
        int[] lebar = {40, 90, 220, 90, 260, 130};
        for (int c = 0; c < lebar.length; c++) tbl.getColumnModel().getColumn(c).setPreferredWidth(lebar[c]);

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setPreferredSize(new Dimension(1000, 420));

        javax.swing.JLabel lblInfo = new javax.swing.JLabel(
            "<html><b>Periksa dulu sebelum menyimpan.</b><br>" +
            "Ditemukan " + rows.size() + " kandidat — kode LOINC dicari otomatis ke " +
            "<b>cache/loinc.iyem</b> (referensi resmi SATUSEHAT), kode sampel SNOMED dari kamus lokal. " +
            "Semua <b>tidak tercentang</b> secara default — centang hanya baris yang sudah dipastikan sesuai, " +
            "lalu klik <b>Simpan Dipilih</b>.</html>");
        lblInfo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(255, 160, 0)),
            BorderFactory.createEmptyBorder(6, 8, 6, 6)));

        JPanel pnl = new JPanel(new BorderLayout(5,5));
        pnl.add(lblInfo, BorderLayout.NORTH);
        pnl.add(scroll, BorderLayout.CENTER);

        JDialog dlg = new JDialog((java.awt.Frame) SwingUtilities.getWindowAncestor(this), true);
        dlg.setTitle("Preview Auto Map - " + rows.size() + " kandidat");

        JButton btnSimpan = new JButton("Simpan Dipilih");
        JButton btnPilihSemua = new JButton("Pilih Semua");
        JButton btnBatal = new JButton("Batal");
        btnSimpan.setEnabled(false);

        Runnable updateLabel = () -> {
            int terpilih = 0;
            for (int i2 = 0; i2 < mdl.getRowCount(); i2++) if (Boolean.TRUE.equals(mdl.getValueAt(i2, 0))) terpilih++;
            btnSimpan.setText(terpilih == 0 ? "Simpan Dipilih" : "Simpan Dipilih (" + terpilih + ")");
            btnSimpan.setEnabled(terpilih > 0);
        };
        mdl.addTableModelListener(e -> updateLabel.run());

        btnPilihSemua.addActionListener(e -> {
            boolean semuaCentang = true;
            for (int i2 = 0; i2 < mdl.getRowCount(); i2++) if (!Boolean.TRUE.equals(mdl.getValueAt(i2, 0))) { semuaCentang = false; break; }
            boolean nilaiBaru = !semuaCentang;
            for (int i2 = 0; i2 < mdl.getRowCount(); i2++) mdl.setValueAt(nilaiBaru, i2, 0);
            btnPilihSemua.setText(nilaiBaru ? "Hapus Semua" : "Pilih Semua");
        });

        btnSimpan.addActionListener(e -> {
            int disimpan = 0;
            try {
                PreparedStatement psInsert = koneksi.prepareStatement(
                    "INSERT INTO satu_sehat_mapping_radiologi (kd_jenis_prw, code, system, display, sampel_code, sampel_system, sampel_display) " +
                    "VALUES (?,?,?,?,?,?,?)");
                for (int i2 = 0; i2 < mdl.getRowCount(); i2++) {
                    if (Boolean.TRUE.equals(mdl.getValueAt(i2, 0))) {
                        String[] r = rows.get(i2);
                        psInsert.setString(1, r[0]); psInsert.setString(2, r[2]); psInsert.setString(3, r[3]);
                        psInsert.setString(4, r[4]); psInsert.setString(5, r[5]); psInsert.setString(6, r[6]);
                        psInsert.setString(7, r[7]);
                        psInsert.executeUpdate();
                        disimpan++;
                    }
                }
                psInsert.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            JOptionPane.showMessageDialog(dlg, "Berhasil menyimpan " + disimpan + " mapping.", "Selesai", JOptionPane.INFORMATION_MESSAGE);
            dlg.dispose();
            tampil();
        });
        btnBatal.addActionListener(e -> dlg.dispose());

        JPanel pnlBtn = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        pnlBtn.add(btnPilihSemua); pnlBtn.add(btnSimpan); pnlBtn.add(btnBatal);
        pnl.add(pnlBtn, BorderLayout.SOUTH);

        dlg.getContentPane().add(pnl);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
           ps=koneksi.prepareStatement(
                   "select satu_sehat_mapping_radiologi.kd_jenis_prw,jns_perawatan_radiologi.nm_perawatan,satu_sehat_mapping_radiologi.code,satu_sehat_mapping_radiologi.system,"+
                   "satu_sehat_mapping_radiologi.display,satu_sehat_mapping_radiologi.sampel_code,satu_sehat_mapping_radiologi.sampel_system,satu_sehat_mapping_radiologi.sampel_display "+
                   "from satu_sehat_mapping_radiologi inner join jns_perawatan_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   (TCari.getText().equals("")?"":"where satu_sehat_mapping_radiologi.kd_jenis_prw like ? or jns_perawatan_radiologi.nm_perawatan like ? or "+
                   "satu_sehat_mapping_radiologi.code like ? or satu_sehat_mapping_radiologi.display like ? ")+
                   " order by satu_sehat_mapping_radiologi.code");
            try {
                if(!TCari.getText().equals("")){
                    ps.setString(1,"%"+TCari.getText()+"%");
                    ps.setString(2,"%"+TCari.getText()+"%");
                    ps.setString(3,"%"+TCari.getText()+"%");
                    ps.setString(4,"%"+TCari.getText()+"%");
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        rs.getString("code"),rs.getString("system"),rs.getString("kd_jenis_prw"),rs.getString("nm_perawatan"),rs.getString("display"),rs.getString("sampel_code"),rs.getString("sampel_system"),rs.getString("sampel_display")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif Ketersediaan : "+e);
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
        Code.setText("");
        RadiologiSystem.setText("");
        KodePemeriksaan.setText("");
        NamaPemeriksaan.setText("");
        Display.setText("");
        SampelCode.setText("");
        SampelRadiologiSystem.setText("");
        SampelDisplay.setText("");
        ChkInput.setSelected(true);
        isForm();
        Code.requestFocus();
    }

    /**
     * Validasi kode LOINC (kolom "Periksa Code") DAN kode SNOMED sampel
     * (kolom "Sampel Code") sebelum Simpan/Ganti. Return {@code true} bila
     * boleh lanjut menyimpan.
     *
     * Sumber kebenaran, berurutan:
     *   1. cache/loinc.iyem  = daftar LOINC resmi SATUSEHAT (bundel update Khanza)
     *   2. NLM Clinical Table Search Service (ApiLOINC) - bila iyem tidak ada
     * Kode SNOMED sampel dicek ke cache/snomed.iyem.
     *
     * - Kode ada tapi display beda   -> tawarkan pakai display resmi.
     * - Kode tidak ada di referensi   -> SATUSEHAT tolak 400 (LOINC rule 10060,
     *                                    SNOMED Specimen.type rule 10070); minta konfirmasi.
     * - Referensi tidak bisa dicek    -> minta konfirmasi simpan tanpa verifikasi.
     */
    private boolean lolosCekLoinc() {
        rapikanFieldMapping();
        return cekKodeLoinc() && cekKodeSnomedSampel();
    }

    /**
     * Bersihkan whitespace di field mapping:
     *   - kode/system: buang SEMUA whitespace (spasi, tab, CR, LF, nbsp) —
     *     spasi ekor di kode bikin SATUSEHAT nolak ("Code not found: '24336-0 '").
     *   - display: rapatkan spasi ganda + trim.
     */
    private void rapikanFieldMapping() {
        Code.setText(bersihKode(Code.getText()));
        RadiologiSystem.setText(bersihKode(RadiologiSystem.getText()));
        SampelCode.setText(bersihKode(SampelCode.getText()));
        SampelRadiologiSystem.setText(bersihKode(SampelRadiologiSystem.getText()));
        Display.setText(bersihDisplay(Display.getText()));
        SampelDisplay.setText(bersihDisplay(SampelDisplay.getText()));
    }


    /** buang semua whitespace termasuk non-breaking space (U+00A0). */
    private static final java.util.regex.Pattern WS =
        java.util.regex.Pattern.compile("[\\s\\u00A0]+");

    private static String bersihKode(String s) {
        return s == null ? "" : WS.matcher(s).replaceAll("");
    }

    private static String bersihDisplay(String s) {
        return s == null ? "" : WS.matcher(s).replaceAll(" ").trim();
    }

    private boolean cekKodeLoinc() {
        String sys = RadiologiSystem.getText().trim().toLowerCase();
        if (!sys.contains("loinc")) return true;
        String code = Code.getText().trim();
        if (code.isEmpty()) return true;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            // 1) cache/loinc.iyem - referensi resmi SATUSEHAT
            ReferensiIyem ref = ReferensiIyem.loinc();
            if (ref.tersedia()) {
                String[] hit = ref.lookup(code);
                if (hit != null) {
                    return tawarkanDisplayResmi("LOINC", code, hit[2], Display);
                }
                return JOptionPane.showConfirmDialog(this,
                    "Kode LOINC '" + code + "' TIDAK ada di referensi resmi SATUSEHAT\n" +
                    "(cache/loinc.iyem). Kode retired / keliru akan DITOLAK 400\n" +
                    "(\"Code not found ... KPTLCodes,LOINCLab\", rule 10060).\n\n" +
                    "Tetap simpan?",
                    "Kode LOINC Tidak Valid", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
            }
            // 2) fallback: NLM
            ApiLOINC.CekResult r = new ApiLOINC().cek(code);
            switch (r.status) {
                case AKTIF:
                    return tawarkanDisplayResmi("LOINC", code, r.displayResmi, Display);
                case TIDAK_DITEMUKAN:
                    return JOptionPane.showConfirmDialog(this,
                        "Kode LOINC '" + code + "' TIDAK ditemukan di daftar LOINC aktif (NLM).\n" +
                        "Kode retired / keliru akan DITOLAK SATUSEHAT (400, rule 10060).\n\n" +
                        "Tetap simpan?",
                        "Kode LOINC Tidak Valid", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
                default:
                    return JOptionPane.showConfirmDialog(this,
                        "Tidak bisa memverifikasi kode LOINC (cache/loinc.iyem tidak ada &\n" +
                        "NLM gagal/timeout). Lanjut simpan tanpa verifikasi?",
                        "Verifikasi LOINC Gagal", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
            }
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private boolean cekKodeSnomedSampel() {
        String sys = SampelRadiologiSystem.getText().trim().toLowerCase();
        if (!sys.contains("snomed")) return true;
        String code = SampelCode.getText().trim();
        if (code.isEmpty()) return true;
        if (!ReferensiIyem.snomedTersedia()) return true; // tak bisa cek -> lewati diam-diam

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        String[] hit;
        try {
            hit = ReferensiIyem.cekSnomed(code);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
        if (hit != null) {
            return tawarkanDisplayResmi("SNOMED sampel", code, hit[2], SampelDisplay);
        }
        return JOptionPane.showConfirmDialog(this,
            "Kode SNOMED sampel '" + code + "' TIDAK ada di referensi resmi SATUSEHAT\n" +
            "(cache/snomed.iyem). Akan DITOLAK 400 pada Specimen.type\n" +
            "(\"Code not found ... http://snomed.info/sct\", rule 10070).\n\n" +
            "Tetap simpan?",
            "Kode SNOMED Tidak Valid", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Bila displayResmi terisi &amp; beda dari isi field, tawarkan menyamakan. Return false hanya bila user Batal. */
    private boolean tawarkanDisplayResmi(String label, String code, String displayResmi, widget.TextBox field) {
        if (displayResmi == null || displayResmi.trim().isEmpty()
                || displayResmi.equalsIgnoreCase(field.getText().trim())) {
            return true;
        }
        int p = JOptionPane.showConfirmDialog(this,
            "Display resmi " + label + " untuk " + code + " :\n    " + displayResmi +
            "\n\nDisplay yang Anda isi berbeda:\n    " + field.getText().trim() +
            "\n\nPakai display resmi?",
            "Samakan Display " + label, JOptionPane.YES_NO_CANCEL_OPTION);
        if (p == JOptionPane.CANCEL_OPTION || p == JOptionPane.CLOSED_OPTION) return false;
        if (p == JOptionPane.YES_OPTION) {
            field.setText(displayResmi.length() > 80 ? displayResmi.substring(0, 80) : displayResmi);
        }
        return true;
    }

    private void getData() {
       if(tbJnsPerawatan.getSelectedRow()!= -1){
           Code.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),0).toString());
           RadiologiSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),1).toString());
           KodePemeriksaan.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),2).toString());
           NamaPemeriksaan.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),3).toString());
           Display.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),4).toString());
           SampelCode.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),5).toString());
           SampelRadiologiSystem.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),6).toString());
           SampelDisplay.setText(tbJnsPerawatan.getValueAt(tbJnsPerawatan.getSelectedRow(),7).toString());
        }
    }
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.getsatu_sehat_mapping_radiologi());
        BtnHapus.setEnabled(akses.getsatu_sehat_mapping_radiologi());
        BtnEdit.setEnabled(akses.getsatu_sehat_mapping_radiologi());
        BtnPrint.setEnabled(akses.getsatu_sehat_mapping_radiologi());
    }
    
    public JTable getTable(){
        return tbJnsPerawatan;
    }

    /**
     * Mencari &amp; menampilkan mapping untuk keyword tertentu (mis. kode
     * jenis pemeriksaan) segera setelah dialog dibuka. Dipakai oleh
     * dashboard evaluasi mapping supaya operator langsung diarahkan ke
     * baris yang bermasalah tanpa perlu mengetik ulang.
     */
    public void cariDanTampilkan(String keyword) {
        TCari.setText(keyword == null ? "" : keyword);
        tampil();
    }

    // =========================================================
    // PENCARIAN & PENCOCOKAN OTOMATIS
    // Dipakai oleh tombol "Map Online"/"Update" dan preview Auto Map.
    // Kode utama radiologi (LOINC), berurutan:
    //   1. cache/loinc.iyem  -> daftar LOINC RESMI SATUSEHAT (bundel update
    //      Khanza; sama dengan yang dibrowse menu SatuSehatReferensiLOINC).
    //      Kandidat dari sini DIJAMIN diterima (kode retired ditolak 400,
    //      rule 10060).
    //   2. ApiLOINC (NLM Clinical Table Search Service) -> bila (1) nihil;
    //      hasilnya di-cache ke tabel `loinc` lokal.
    //   3. tabel `loinc` lokal -> pelengkap terakhir.
    // Kode sampel/spesimen (SNOMED): pencarian tetap via ApiSNOMED (Snowstorm);
    // validasi 1 kode saat simpan via cache/snomed.iyem (rule 10070).
    // =========================================================

    private static final java.util.Set<String> STOPWORD_RADIOLOGI = new java.util.HashSet<>(java.util.Arrays.asList(
        "xr","usg","ct","mri","mg","ap","pa","lateral","kiri","kanan","bilateral","dextra","sinistra",
        "dan","dengan","atau","proyeksi","posisi","satu","dua","tiga","view","views","polos","scan",
        "non","kontras","tanpa","dgn","foto","rontgen","pemeriksaan"
    ));

    private java.util.List<String> kataBermaknaRad(String nama) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (nama == null) return out;
        String s = nama.toLowerCase().replaceAll("[^a-z0-9]", " ").replaceAll("\\s+", " ").trim();
        for (String w : s.split("\\s+")) {
            if (w.length() >= 4 && !STOPWORD_RADIOLOGI.contains(w)) out.add(w);
        }
        return out;
    }

    /** Hasil penilaian kecocokan: skor + alasan singkat untuk ditampilkan ke user. */
    private static class MatchScoreRad {
        final int score; final String reason;
        MatchScoreRad(int score, String reason) { this.score = score; this.reason = reason; }
    }

    /** Skor kecocokan nama pemeriksaan lokal terhadap display LOINC/SNOMED, berbasis irisan kata bermakna. */
    private MatchScoreRad scoreMatchRad(String namaLokal, String displayAsing) {
        java.util.List<String> localWords  = kataBermaknaRad(namaLokal);
        java.util.List<String> asingWords   = kataBermaknaRad(displayAsing);
        if (localWords.isEmpty() || asingWords.isEmpty()) return new MatchScoreRad(-100, "tidak ada kata bermakna");

        int score = 0, exact = 0, prefix = 0;
        for (String lw : localWords) {
            boolean cocok = false;
            for (String kw : asingWords) { if (lw.equals(kw)) { score += 3; exact++; cocok = true; break; } }
            if (cocok) continue;
            for (String kw : asingWords) {
                if (lw.length() >= 6 && kw.length() >= 6 && lw.substring(0,6).equals(kw.substring(0,6))) { score += 2; prefix++; cocok = true; break; }
                if (lw.length() >= 4 && kw.length() >= 4 && lw.substring(0,4).equals(kw.substring(0,4))) { score += 1; prefix++; cocok = true; break; }
            }
        }
        StringBuilder why = new StringBuilder();
        if (exact == localWords.size()) { why.append("nama cocok penuh"); score += 4; }
        else if (exact > 0)             why.append(exact).append(" kata cocok");
        else if (prefix > 0)            why.append(prefix).append(" kata mirip");
        if (exact == 0 && prefix == 0)  { score -= 6; why.append("nama tidak cocok"); }
        return new MatchScoreRad(score, why.length() == 0 ? "lemah" : why.toString());
    }

    private String labelSkorRad(int score) {
        if (score >= 9) return "TINGGI";
        if (score >= 5) return "SEDANG";
        if (score >= 1) return "RENDAH";
        return "RAGU";
    }

    /** Susun kandidat kata kunci pencarian dari nama pemeriksaan: frasa 2 kata terpanjang dulu, lalu kata tunggal. */
    private java.util.List<String> buildSearchCandidatesRad(String namaLokal) {
        java.util.List<String> words = kataBermaknaRad(namaLokal);
        words.sort((a, b) -> b.length() - a.length());
        java.util.List<String> candidates = new java.util.ArrayList<>();
        if (words.size() >= 2) candidates.add(words.get(0) + " " + words.get(1));
        candidates.addAll(words);
        return candidates;
    }

    /** Cari kandidat kode pemeriksaan LOINC dari tabel lokal 'loinc' (kategori RAD), diurutkan dari paling cocok. */
    private java.util.List<String[]> cariLoincLokal(String namaPemeriksaan) {
        java.util.Map<String,String[]> byKode = new java.util.LinkedHashMap<>();
        java.util.Map<String,Integer> skorByKode = new java.util.HashMap<>();
        try {
            for (String kw : buildSearchCandidatesRad(namaPemeriksaan)) {
                PreparedStatement psL = koneksi.prepareStatement(
                    "SELECT code, code_system, COALESCE(NULLIF(display,''), nama_pemeriksaan) as display " +
                    "FROM loinc WHERE kategori='RAD' AND (display LIKE ? OR nama_pemeriksaan LIKE ?) LIMIT 20");
                psL.setString(1, "%" + kw + "%");
                psL.setString(2, "%" + kw + "%");
                ResultSet rsL = psL.executeQuery();
                while (rsL.next()) {
                    String kode = rsL.getString("code");
                    if (kode == null || kode.isEmpty() || byKode.containsKey(kode)) continue;
                    String display = rsL.getString("display");
                    byKode.put(kode, new String[]{kode, rsL.getString("code_system"), display});
                    skorByKode.put(kode, scoreMatchRad(namaPemeriksaan, display).score);
                }
                rsL.close(); psL.close();
                if (byKode.size() >= 15) break;
            }
        } catch (Exception e) {
            System.out.println("cariLoincLokal error: " + e);
        }

        // Gabung: kandidat ONLINE (NLM, dijamin kode LOINC aktif) di depan, lalu lokal.
        java.util.LinkedHashMap<String,String[]> gab = new java.util.LinkedHashMap<>();
        for (String[] o : cariLoincOnline(namaPemeriksaan)) gab.put(o[0], o);
        for (String[] l : byKode.values()) gab.putIfAbsent(l[0], l);

        java.util.List<String[]> hasil = new java.util.ArrayList<>(gab.values());
        hasil.sort((a, b) -> Integer.compare(
            scoreMatchRad(namaPemeriksaan, b[2]).score, scoreMatchRad(namaPemeriksaan, a[2]).score));
        return hasil.size() > 10 ? hasil.subList(0, 10) : hasil;
    }

    /**
     * Cari kandidat kode LOINC. Prioritas:
     *   1. cache/loinc.iyem  = daftar LOINC resmi SATUSEHAT (bundel update Khanza)
     *   2. NLM Clinical Table Search Service ({@link ApiLOINC}) - bila (1) nihil
     * Paling efektif bila nama/kode jenis pemeriksaan memakai istilah Inggris
     * (mis. "XR Knee - bilateral Views"); untuk nama Indonesia hasilnya bisa
     * sedikit - pakai "Cari Lagi..." dengan kata kunci Inggris. Hasil NLM
     * di-cache ke tabel {@code loinc}.
     */
    private java.util.List<String[]> cariLoincOnline(String namaPemeriksaan) {
        java.util.LinkedHashMap<String,String[]> byKode = new java.util.LinkedHashMap<>();
        if (namaPemeriksaan == null || namaPemeriksaan.trim().isEmpty()) return new java.util.ArrayList<>();

        // 1) cache/loinc.iyem - referensi resmi
        try {
            for (String[] r : ReferensiIyem.loinc().cari(namaPemeriksaan.trim(), 15)) {
                if (!byKode.containsKey(r[0])) byKode.put(r[0], new String[]{r[0], r[1], r[2]});
            }
        } catch (Exception e) {
            System.out.println("cariLoincOnline (iyem) error: " + e);
        }

        // 2) NLM - hanya bila iyem tidak memberi hasil
        if (byKode.isEmpty()) {
            try {
                ApiLOINC apiL = new ApiLOINC();
                for (ApiLOINC.Hit h : apiL.search(namaPemeriksaan.trim(), 15)) {
                    if (h.code != null && !h.code.isEmpty() && !byKode.containsKey(h.code)) {
                        byKode.put(h.code, new String[]{h.code, ApiLOINC.LOINC_SYSTEM, h.display});
                    }
                }
                if (!byKode.isEmpty()) apiL.cache(byKode.values(), koneksi);
            } catch (Exception e) {
                System.out.println("cariLoincOnline (nlm) error: " + e);
            }
        }

        java.util.List<String[]> out = new java.util.ArrayList<>(byKode.values());
        out.sort((a, b) -> Integer.compare(
            scoreMatchRad(namaPemeriksaan, b[2]).score, scoreMatchRad(namaPemeriksaan, a[2]).score));
        return out;
    }

    /** Cari kandidat kode sampel SNOMED secara online lewat ApiSNOMED (Snowstorm), diurutkan dari paling cocok. */
    /**
     * Cari SNOMED lewat Browser API dulu; kalau gagal/kosong (mis. server demo
     * publik sedang berubah/menolak endpoint tertentu — pernah terjadi 405 Not
     * Allowed), coba lagi lewat FHIR ValueSet/$expand sebagai fallback.
     */
    private ApiSNOMED.SnomedSearchResult searchSnomedWithFallback(ApiSNOMED api, String keyword, int limit) {
        ApiSNOMED.SnomedSearchResult hasil = api.searchBrowser(keyword, limit, 0);
        if (!hasil.isSuccess() || hasil.getTotalResults() == 0) {
            hasil = api.searchFhir(keyword, limit, 0);
        }
        return hasil;
    }

    private java.util.List<String[]> cariSnomedOnlineRad(String namaPemeriksaan) {
        java.util.Map<String,String[]> byKode = new java.util.LinkedHashMap<>();
        try {
            ApiSNOMED api = new ApiSNOMED();
            if (!api.isConfigured()) return new java.util.ArrayList<>();
            for (String kw : buildSearchCandidatesRad(namaPemeriksaan)) {
                ApiSNOMED.SnomedSearchResult hasilCari = searchSnomedWithFallback(api, kw, 10);
                if (hasilCari.isSuccess()) {
                    for (com.fasterxml.jackson.databind.JsonNode c : hasilCari.getConcepts()) {
                        String kode = c.path("code").asText();
                        if (kode.isEmpty() || byKode.containsKey(kode)) continue;
                        byKode.put(kode, new String[]{kode, c.path("system").asText(), c.path("display").asText()});
                    }
                }
                if (byKode.size() >= 15) break;
            }
        } catch (Exception e) {
            System.out.println("cariSnomedOnlineRad error: " + e);
        }
        java.util.List<String[]> hasil = new java.util.ArrayList<>(byKode.values());
        hasil.sort((a, b) -> Integer.compare(
            scoreMatchRad(namaPemeriksaan, b[2]).score, scoreMatchRad(namaPemeriksaan, a[2]).score));
        return hasil.size() > 8 ? hasil.subList(0, 8) : hasil;
    }

    /**
     * Variasi cariLoincLokal() dengan kata kunci bebas (dipakai tombol
     * "Cari Lagi..." dan Auto Map). Urutan sumber:
     *   1. cache/loinc.iyem  = daftar LOINC resmi SATUSEHAT (offline, cepat)
     *   2. NLM (ApiLOINC)    = HANYA bila (1) memberi &lt; 3 kandidat -- supaya
     *      Auto Map bulk tidak memanggil HTTP puluhan kali
     *   3. tabel `loinc` lokal = pelengkap terakhir, bila masih kurang
     */
    private java.util.List<String[]> cariLoincLokalKeyword(String namaPemeriksaan, String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) return new java.util.ArrayList<>();
        java.util.LinkedHashMap<String,String[]> gab = new java.util.LinkedHashMap<>();

        // 1) cache/loinc.iyem - referensi resmi SATUSEHAT
        try {
            for (String[] r : ReferensiIyem.loinc().cari(kataKunci.trim(), 25)) {
                gab.putIfAbsent(r[0], new String[]{r[0], r[1], r[2]});
            }
        } catch (Exception e) {
            System.out.println("cariLoincLokalKeyword (iyem) error: " + e);
        }

        // 2) NLM Clinical Table Search Service - hanya bila iyem tipis
        if (gab.size() < 3) {
            try {
                ApiLOINC apiL = new ApiLOINC();
                for (ApiLOINC.Hit h : apiL.search(kataKunci.trim(), 20)) {
                    if (h.code != null && !h.code.isEmpty()) {
                        gab.putIfAbsent(h.code, new String[]{h.code, ApiLOINC.LOINC_SYSTEM, h.display});
                    }
                }
                if (!gab.isEmpty()) apiL.cache(gab.values(), koneksi);
            } catch (Exception e) {
                System.out.println("cariLoincLokalKeyword (nlm) error: " + e);
            }
        }

        // 3) LOKAL - tabel loinc, hanya bila masih kurang
        if (gab.size() < 3) try {
            PreparedStatement psL = koneksi.prepareStatement(
                "SELECT code, code_system, COALESCE(NULLIF(display,''), nama_pemeriksaan) as display " +
                "FROM loinc WHERE kategori='RAD' AND (display LIKE ? OR nama_pemeriksaan LIKE ?) LIMIT 20");
            psL.setString(1, "%" + kataKunci.trim() + "%");
            psL.setString(2, "%" + kataKunci.trim() + "%");
            ResultSet rsL = psL.executeQuery();
            while (rsL.next()) {
                String kode = rsL.getString("code");
                if (kode != null && !kode.isEmpty()) {
                    gab.putIfAbsent(kode, new String[]{kode, rsL.getString("code_system"), rsL.getString("display")});
                }
            }
            rsL.close(); psL.close();
        } catch (Exception e) {
            System.out.println("cariLoincLokalKeyword error: " + e);
        }

        java.util.List<String[]> hasil = new java.util.ArrayList<>(gab.values());
        hasil.sort((a, b) -> Integer.compare(
            scoreMatchRad(namaPemeriksaan, b[2]).score, scoreMatchRad(namaPemeriksaan, a[2]).score));
        return hasil;
    }

    /** Variasi cariSnomedOnlineRad() dengan kata kunci bebas dari user (dipakai tombol "Cari Lagi..."). */
    private java.util.List<String[]> cariSnomedOnlineKeywordRad(String namaPemeriksaan, String kataKunci) {
        java.util.List<String[]> hasil = new java.util.ArrayList<>();
        if (kataKunci == null || kataKunci.trim().isEmpty()) return hasil;
        try {
            ApiSNOMED api = new ApiSNOMED();
            if (!api.isConfigured()) return hasil;
            ApiSNOMED.SnomedSearchResult r = searchSnomedWithFallback(api, kataKunci.trim(), 20);
            if (r.isSuccess()) {
                for (com.fasterxml.jackson.databind.JsonNode c : r.getConcepts()) {
                    String kode = c.path("code").asText();
                    if (kode.isEmpty()) continue;
                    hasil.add(new String[]{kode, c.path("system").asText(), c.path("display").asText()});
                }
            }
        } catch (Exception e) {
            System.out.println("cariSnomedOnlineKeywordRad error: " + e);
        }
        hasil.sort((a, b) -> Integer.compare(
            scoreMatchRad(namaPemeriksaan, b[2]).score, scoreMatchRad(namaPemeriksaan, a[2]).score));
        return hasil;
    }

    /**
     * Kumpulkan kandidat "Map Online" untuk SEMUA tindakan yang belum dimapping:
     * kode pemeriksaan dari LOINC lokal (di-scoring, bukan sekadar kamus kata
     * kunci statis seperti Auto Map) + kode sampel dari SNOMED online. Item
     * tanpa kandidat LOINC sama sekali dilewati (kode utama wajib ada).
     */
    private java.util.List<String[]> kumpulkanMapOnline() {
        java.util.List<String[]> hasil = new java.util.ArrayList<>();
        try {
            PreparedStatement psSelect = koneksi.prepareStatement(
                "SELECT j.kd_jenis_prw, j.nm_perawatan FROM jns_perawatan_radiologi j " +
                "WHERE NOT EXISTS (SELECT 1 FROM satu_sehat_mapping_radiologi m WHERE m.kd_jenis_prw = j.kd_jenis_prw) " +
                "ORDER BY j.nm_perawatan");
            ResultSet rsSelect = psSelect.executeQuery();
            while (rsSelect.next()) {
                String kd = rsSelect.getString("kd_jenis_prw");
                String nama = rsSelect.getString("nm_perawatan");
                if (nama == null || nama.trim().isEmpty()) continue;

                java.util.List<String[]> kandidatLoinc = cariLoincLokal(nama);
                if (kandidatLoinc.isEmpty()) continue;
                java.util.List<String[]> kandidatSnomed = cariSnomedOnlineRad(nama);

                String[] l = kandidatLoinc.get(0);
                String loincMutu = labelSkorRad(scoreMatchRad(nama, l[2]).score);
                String snomedCode = "", snomedSystem = "", snomedDisplay = "", snomedMutu = "-";
                if (!kandidatSnomed.isEmpty()) {
                    String[] s = kandidatSnomed.get(0);
                    snomedCode = s[0]; snomedSystem = s[1]; snomedDisplay = s[2];
                    snomedMutu = labelSkorRad(scoreMatchRad(nama, snomedDisplay).score);
                }

                hasil.add(new String[]{
                    kd, nama, l[0], l[1], l[2], loincMutu,
                    snomedCode, snomedSystem, snomedDisplay, snomedMutu
                });
            }
            rsSelect.close(); psSelect.close();
        } catch (Exception e) {
            System.out.println("kumpulkanMapOnline error: " + e);
        }
        return hasil;
    }

    /**
     * Tombol "Map Online": scan seluruh tindakan yang belum dimapping (LOINC
     * lokal dengan scoring + SNOMED sampel online), lalu tampilkan preview
     * checkbox — user pilih sendiri baris yang mau disimpan, sama seperti
     * "Map Online" di modul Mapping KFA Custom.
     */
    private void btnMapOnlineActionPerformed() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Cari kandidat LOINC (NLM online) & SNOMED sampel (online) untuk\n" +
            "seluruh tindakan radiologi yang belum dimapping?\n" +
            "Hanya yang belum termapping yang akan diproses.",
            "Konfirmasi Map Online", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        java.util.List<String[]> hasil = kumpulkanMapOnline();
        setCursor(Cursor.getDefaultCursor());

        if (hasil.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Tidak ada kandidat ditemukan.\n(Semua sudah termapping, atau tidak ada kandidat LOINC yang cocok.)",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        showPreviewMapOnline(hasil);
    }

    /** Preview hasil Map Online dengan checkbox; hanya baris tercentang yang disimpan. */
    private void showPreviewMapOnline(java.util.List<String[]> rows) {
        String[] cols = {"Pilih","Kode Jenis","Nama Pemeriksaan","Kode LOINC","Display LOINC","Mutu LOINC","Kode Sampel SNOMED","Mutu Sampel"};
        DefaultTableModel mdl = new DefaultTableModel(null, cols) {
            @Override public boolean isCellEditable(int r, int c) { return c == 0; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        };
        for (String[] r : rows) mdl.addRow(new Object[]{Boolean.FALSE, r[0], r[1], r[2], r[4], r[5], r[6], r[9]});

        JTable tbl = new JTable(mdl);
        tbl.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tbl.setRowHeight(28);
        int[] lebar = {40, 90, 200, 90, 240, 80, 130, 80};
        for (int c = 0; c < lebar.length; c++) tbl.getColumnModel().getColumn(c).setPreferredWidth(lebar[c]);

        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setPreferredSize(new Dimension(1050, 420));

        javax.swing.JLabel lblInfo = new javax.swing.JLabel(
            "<html><b>Periksa dulu sebelum menyimpan.</b><br>" +
            "Ditemukan " + rows.size() + " kandidat (LOINC dari NLM online + tabel lokal, sampel SNOMED dari pencarian online). " +
            "Semua <b>tidak tercentang</b> secara default — centang hanya baris yang sudah dipastikan sesuai, " +
            "lalu klik <b>Simpan Dipilih</b>.</html>");
        lblInfo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(255, 160, 0)),
            BorderFactory.createEmptyBorder(6, 8, 6, 6)));

        JPanel pnl = new JPanel(new BorderLayout(5,5));
        pnl.add(lblInfo, BorderLayout.NORTH);
        pnl.add(scroll, BorderLayout.CENTER);

        JDialog dlg = new JDialog((java.awt.Frame) SwingUtilities.getWindowAncestor(this), true);
        dlg.setTitle("Preview Map Online - " + rows.size() + " kandidat");

        JButton btnSimpan = new JButton("Simpan Dipilih");
        JButton btnPilihSemua = new JButton("Pilih Semua");
        JButton btnBatal = new JButton("Batal");
        btnSimpan.setEnabled(false);

        Runnable updateLabel = () -> {
            int terpilih = 0;
            for (int i2 = 0; i2 < mdl.getRowCount(); i2++) if (Boolean.TRUE.equals(mdl.getValueAt(i2, 0))) terpilih++;
            btnSimpan.setText(terpilih == 0 ? "Simpan Dipilih" : "Simpan Dipilih (" + terpilih + ")");
            btnSimpan.setEnabled(terpilih > 0);
        };
        mdl.addTableModelListener(e -> updateLabel.run());

        btnPilihSemua.addActionListener(e -> {
            boolean semuaCentang = true;
            for (int i2 = 0; i2 < mdl.getRowCount(); i2++) if (!Boolean.TRUE.equals(mdl.getValueAt(i2, 0))) { semuaCentang = false; break; }
            boolean nilaiBaru = !semuaCentang;
            for (int i2 = 0; i2 < mdl.getRowCount(); i2++) mdl.setValueAt(nilaiBaru, i2, 0);
            btnPilihSemua.setText(nilaiBaru ? "Hapus Semua" : "Pilih Semua");
        });

        btnSimpan.addActionListener(e -> {
            int disimpan = 0;
            try {
                PreparedStatement psInsert = koneksi.prepareStatement(
                    "INSERT INTO satu_sehat_mapping_radiologi (kd_jenis_prw, code, system, display, sampel_code, sampel_system, sampel_display) " +
                    "VALUES (?,?,?,?,?,?,?)");
                for (int i2 = 0; i2 < mdl.getRowCount(); i2++) {
                    if (Boolean.TRUE.equals(mdl.getValueAt(i2, 0))) {
                        String[] r = rows.get(i2);
                        psInsert.setString(1, r[0]); psInsert.setString(2, r[2]); psInsert.setString(3, r[3]);
                        psInsert.setString(4, r[4]); psInsert.setString(5, r[6]); psInsert.setString(6, r[7]);
                        psInsert.setString(7, r[8]);
                        psInsert.executeUpdate();
                        disimpan++;
                    }
                }
                psInsert.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            JOptionPane.showMessageDialog(dlg, "Berhasil menyimpan " + disimpan + " mapping.", "Selesai", JOptionPane.INFORMATION_MESSAGE);
            dlg.dispose();
            tampil();
        });
        btnBatal.addActionListener(e -> dlg.dispose());

        JPanel pnlBtn = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        pnlBtn.add(btnPilihSemua); pnlBtn.add(btnSimpan); pnlBtn.add(btnBatal);
        pnl.add(pnlBtn, BorderLayout.SOUTH);

        dlg.getContentPane().add(pnl);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    /**
     * Tombol "Update": untuk baris mapping yang SUDAH ADA dan sedang dipilih di
     * tabel, cari ulang kandidat LOINC (lokal) & SNOMED sampel (online), lalu
     * biarkan user menjelajah/pilih kandidat mana yang dipakai sebelum
     * benar-benar disimpan (wizard, sama seperti "Update" di Mapping KFA Custom).
     */
    private void btnUpdateOnlineActionPerformed() {
        int selRow = tbJnsPerawatan.getSelectedRow();
        if (selRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu data mapping terlebih dahulu.",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String kdJenisPrw = tabMode.getValueAt(selRow, 2).toString();
        String namaPemeriksaan = tabMode.getValueAt(selRow, 3).toString();

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        java.util.List<String[]> kandidatLoinc = cariLoincLokal(namaPemeriksaan);
        java.util.List<String[]> kandidatSnomed = cariSnomedOnlineRad(namaPemeriksaan);
        setCursor(Cursor.getDefaultCursor());

        if (kandidatLoinc.isEmpty() && kandidatSnomed.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Tidak ditemukan kandidat LOINC lokal maupun SNOMED online untuk:\n" + namaPemeriksaan +
                "\n\nGunakan tombol Cari Lagi di dalam wizard untuk mencari manual.",
                "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
        }
        showPreviewUpdateOnline(kdJenisPrw, namaPemeriksaan, kandidatLoinc, kandidatSnomed);
    }

    /** Wizard Update: dua panel kandidat (LOINC & SNOMED) yang bisa dijelajah/cari ulang secara independen. */
    private void showPreviewUpdateOnline(String kdJenisPrw, String namaPemeriksaan,
                                          java.util.List<String[]> kandidatLoincAwal,
                                          java.util.List<String[]> kandidatSnomedAwal) {
        final java.util.List<String[]> daftarLoinc  = new java.util.ArrayList<>(kandidatLoincAwal);
        final java.util.List<String[]> daftarSnomed = new java.util.ArrayList<>(kandidatSnomedAwal);
        final int[] idxLoinc  = {0};
        final int[] idxSnomed = {0};

        JDialog dlg = new JDialog((java.awt.Frame) SwingUtilities.getWindowAncestor(this),
                "Update Mapping - " + namaPemeriksaan, true);
        dlg.getContentPane().setLayout(new BorderLayout(8,8));

        javax.swing.JLabel lblLoincInfo = new javax.swing.JLabel();
        lblLoincInfo.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        JButton btnLoincPrev = new JButton("< Sebelumnya");
        JButton btnLoincNext = new JButton("Berikutnya >");
        JButton btnLoincCari = new JButton("Cari Lagi...");

        Runnable renderLoinc = () -> {
            if (daftarLoinc.isEmpty()) {
                lblLoincInfo.setText("<html><i>Tidak ada kandidat LOINC. Gunakan Cari Lagi untuk mencari manual.</i></html>");
                btnLoincPrev.setEnabled(false); btnLoincNext.setEnabled(false);
                return;
            }
            String[] h = daftarLoinc.get(idxLoinc[0]);
            lblLoincInfo.setText("<html><b>Kandidat " + (idxLoinc[0]+1) + " dari " + daftarLoinc.size() + "</b><br><br>" +
                "<b>Kode:</b> " + h[0] + "<br><b>System:</b> " + h[1] + "<br><b>Display:</b> " + h[2] + "</html>");
            btnLoincPrev.setEnabled(idxLoinc[0] > 0);
            btnLoincNext.setEnabled(idxLoinc[0] < daftarLoinc.size() - 1);
        };
        renderLoinc.run();
        btnLoincPrev.addActionListener(e -> { if (idxLoinc[0] > 0) { idxLoinc[0]--; renderLoinc.run(); } });
        btnLoincNext.addActionListener(e -> { if (idxLoinc[0] < daftarLoinc.size()-1) { idxLoinc[0]++; renderLoinc.run(); } });
        btnLoincCari.addActionListener(e -> {
            String kw = JOptionPane.showInputDialog(dlg,
                "Kata kunci pencarian LOINC (NLM online, pakai istilah Inggris,\n" +
                "mis. \"XR Knee bilateral\", \"US Pelvis\", \"XR Abdomen AP\"):", namaPemeriksaan);
            if (kw != null && !kw.trim().isEmpty()) {
                java.util.List<String[]> baru = cariLoincLokalKeyword(namaPemeriksaan, kw);
                if (baru.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Tidak ada hasil untuk: " + kw, "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                } else {
                    daftarLoinc.clear(); daftarLoinc.addAll(baru); idxLoinc[0] = 0; renderLoinc.run();
                }
            }
        });

        JPanel pnlLoincNav = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER));
        pnlLoincNav.add(btnLoincPrev); pnlLoincNav.add(btnLoincNext); pnlLoincNav.add(btnLoincCari);
        JPanel pnlLoinc = new JPanel(new BorderLayout(4,4));
        pnlLoinc.setBorder(BorderFactory.createTitledBorder("Kode Pemeriksaan (LOINC, NLM online + lokal)"));
        pnlLoinc.add(new JScrollPane(lblLoincInfo), BorderLayout.CENTER);
        pnlLoinc.add(pnlLoincNav, BorderLayout.SOUTH);

        javax.swing.JLabel lblSnomedInfo = new javax.swing.JLabel();
        lblSnomedInfo.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        JButton btnSnomedPrev = new JButton("< Sebelumnya");
        JButton btnSnomedNext = new JButton("Berikutnya >");
        JButton btnSnomedCari = new JButton("Cari Lagi...");

        Runnable renderSnomed = () -> {
            if (daftarSnomed.isEmpty()) {
                lblSnomedInfo.setText("<html><i>Tidak ada kandidat SNOMED. Gunakan Cari Lagi untuk mencari manual.</i></html>");
                btnSnomedPrev.setEnabled(false); btnSnomedNext.setEnabled(false);
                return;
            }
            String[] h = daftarSnomed.get(idxSnomed[0]);
            lblSnomedInfo.setText("<html><b>Kandidat " + (idxSnomed[0]+1) + " dari " + daftarSnomed.size() + "</b><br><br>" +
                "<b>Kode:</b> " + h[0] + "<br><b>System:</b> " + h[1] + "<br><b>Display:</b> " + h[2] + "</html>");
            btnSnomedPrev.setEnabled(idxSnomed[0] > 0);
            btnSnomedNext.setEnabled(idxSnomed[0] < daftarSnomed.size() - 1);
        };
        renderSnomed.run();
        btnSnomedPrev.addActionListener(e -> { if (idxSnomed[0] > 0) { idxSnomed[0]--; renderSnomed.run(); } });
        btnSnomedNext.addActionListener(e -> { if (idxSnomed[0] < daftarSnomed.size()-1) { idxSnomed[0]++; renderSnomed.run(); } });
        btnSnomedCari.addActionListener(e -> {
            String kw = JOptionPane.showInputDialog(dlg, "Kata kunci pencarian SNOMED online:", namaPemeriksaan);
            if (kw != null && !kw.trim().isEmpty()) {
                dlg.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                java.util.List<String[]> baru = cariSnomedOnlineKeywordRad(namaPemeriksaan, kw);
                dlg.setCursor(Cursor.getDefaultCursor());
                if (baru.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Tidak ada hasil untuk: " + kw, "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                } else {
                    daftarSnomed.clear(); daftarSnomed.addAll(baru); idxSnomed[0] = 0; renderSnomed.run();
                }
            }
        });

        JPanel pnlSnomedNav = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER));
        pnlSnomedNav.add(btnSnomedPrev); pnlSnomedNav.add(btnSnomedNext); pnlSnomedNav.add(btnSnomedCari);
        JPanel pnlSnomed = new JPanel(new BorderLayout(4,4));
        pnlSnomed.setBorder(BorderFactory.createTitledBorder("Kode Sampel (SNOMED, pencarian online)"));
        pnlSnomed.add(new JScrollPane(lblSnomedInfo), BorderLayout.CENTER);
        pnlSnomed.add(pnlSnomedNav, BorderLayout.SOUTH);

        JPanel pnlTengah = new JPanel(new GridLayout(1, 2, 8, 0));
        pnlTengah.add(pnlLoinc);
        pnlTengah.add(pnlSnomed);

        JButton btnYa = new JButton("Ya, Simpan");
        JButton btnTidak = new JButton("Batal");
        btnYa.addActionListener(e -> {
            if (daftarLoinc.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Kode Pemeriksaan (LOINC) tidak boleh kosong.", "Tidak Bisa Simpan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String[] l = daftarLoinc.get(idxLoinc[0]);
            String sampelCode = "", sampelSystem = "", sampelDisplay = "";
            if (!daftarSnomed.isEmpty()) {
                String[] s = daftarSnomed.get(idxSnomed[0]);
                sampelCode = s[0]; sampelSystem = s[1]; sampelDisplay = s[2];
            }
            try {
                PreparedStatement psUp = koneksi.prepareStatement(
                    "UPDATE satu_sehat_mapping_radiologi SET code=?, system=?, display=?, sampel_code=?, sampel_system=?, sampel_display=? WHERE kd_jenis_prw=?");
                psUp.setString(1, l[0]); psUp.setString(2, l[1]); psUp.setString(3, l[2]);
                psUp.setString(4, sampelCode); psUp.setString(5, sampelSystem); psUp.setString(6, sampelDisplay);
                psUp.setString(7, kdJenisPrw);
                psUp.executeUpdate();
                psUp.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error menyimpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(dlg, "Mapping berhasil diperbarui.", "Selesai", JOptionPane.INFORMATION_MESSAGE);
            dlg.dispose();
            tampil();
        });
        btnTidak.addActionListener(e -> dlg.dispose());

        JPanel pnlBawah = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        pnlBawah.add(btnYa); pnlBawah.add(btnTidak);

        dlg.getContentPane().add(pnlTengah, BorderLayout.CENTER);
        dlg.getContentPane().add(pnlBawah, BorderLayout.SOUTH);
        dlg.setSize(820, 380);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void isForm() {
        if (ChkInput.isSelected() == true) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH, 155));
            FormInput.setVisible(true);
            ChkInput.setVisible(true);
        } else if (ChkInput.isSelected() == false) {
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH, 20));
            FormInput.setVisible(false);
            ChkInput.setVisible(true);
        }
    }
}
