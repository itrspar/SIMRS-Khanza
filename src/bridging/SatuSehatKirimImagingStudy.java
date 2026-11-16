/*
  by Mas Elkhanza
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import java.awt.Dimension;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 *
 * @author dosen
 */
public final class SatuSehatKirimImagingStudy extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;
    private String link="";
    private ApiSatuSehat api=new ApiSatuSehat();
    private ApiOrthanc orthanc=new ApiOrthanc();
    private SatuSehatServiceRequestRadiologiSender srSender=new SatuSehatServiceRequestRadiologiSender();
    private SatuSehatEmbedImagingStudy embedder=new SatuSehatEmbedImagingStudy();
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    private final java.util.Map<String,List<String[]>> cachePacs = new java.util.HashMap<>();

    /** Creates new form SatuSehatKirimImagingStudy
     * @param parent
     * @param modal */
    public SatuSehatKirimImagingStudy(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10,2);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","No.Rawat","No.RM","Nama Pasien","No.Order","Jenis","Tgl & Jam Permintaan","Nama Pemeriksaan",
                "ID Service Request","Study ID Orthanc","ID ImagingStudy","Tgl Kirim","Keterangan","ID Encounter","Status Embed"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                boolean a = false;
                if (colIndex==0) {
                    a=true;
                }
                return a;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class
             };
             @Override
             public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
             }
        };
        tbObat.setModel(tabMode);

        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tbObat.setToolTipText("Warna baris: merah=tidak ada di PACS, oranye=perlu tindakan, kuning=menunggu verifikasi, hijau=siap/terkirim. Klik kanan → Keterangan Warna Baris.");

        for (i = 0; i < 15; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(105);
            }else if(i==2){
                column.setPreferredWidth(70);
            }else if(i==3){
                column.setPreferredWidth(150);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(65);
            }else if(i==6){
                column.setPreferredWidth(120);
            }else if(i==7){
                column.setPreferredWidth(150);
            }else if(i==8){
                column.setPreferredWidth(210);
            }else if(i==9){
                column.setPreferredWidth(210);
            }else if(i==10){
                column.setPreferredWidth(210);
            }else if(i==11){
                column.setPreferredWidth(130);
            }else if(i==12){
                column.setPreferredWidth(220);
            }else if(i==13){
                column.setPreferredWidth(210);
            }else if(i==14){
                column.setPreferredWidth(180);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable(){
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                try {
                    Object kv = table.getValueAt(row, 12);
                    Object ev = table.getValueAt(row, 14);
                    String ket = kv==null ? "" : kv.toString().toLowerCase();
                    String emb = ev==null ? "" : ev.toString().toLowerCase();
                    if(!isSelected){
                        if(ket.contains("tidak ada di pacs") || ket.contains("tidak dipilih")){
                            c.setBackground(new java.awt.Color(255,205,205));          // merah muda: tidak ada di PACS
                        }else if(ket.contains("acsn beda") || ket.contains("encounter belum") || ket.contains("gagal")
                                 || emb.contains("sebagian") || emb.contains("gagal")){
                            c.setBackground(new java.awt.Color(255,229,180));          // oranye: perlu tindakan (termasuk embed belum lengkap)
                        }else if(ket.contains("menunggu verifikasi")){
                            c.setBackground(new java.awt.Color(255,247,214));          // kuning: terkirim, nunggu verifikasi
                        }else if(ket.contains("sudah terkirim") || ket.contains("ada di pacs (acsn cocok")){
                            c.setBackground(new java.awt.Color(216,240,216));          // hijau: siap / sudah terkirim
                        }
                    }
                } catch (Exception e) {}
                return c;
            }
        });

        TCari.setDocument(new batasInput((byte)100).getKata(TCari));

        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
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
        ppPilihSemua = new javax.swing.JMenuItem();
        ppBersihkan = new javax.swing.JMenuItem();
        ppCekPacs = new javax.swing.JMenuItem();
        ppEmbed = new javax.swing.JMenuItem();
        ppCekEmbed = new javax.swing.JMenuItem();
        ppLegenda = new javax.swing.JMenuItem();
        ppLewatiPacs = new javax.swing.JCheckBoxMenuItem();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnAll = new widget.Button();
        BtnKirim = new widget.Button();
        BtnCekStatus = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel16 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        ChkBelumTerkirim = new widget.CekBox();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        ppPilihSemua.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSemua.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppPilihSemua.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppPilihSemua.setText("Pilih Semua");
        ppPilihSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSemua.setName("ppPilihSemua"); // NOI18N
        ppPilihSemua.setPreferredSize(new java.awt.Dimension(265, 26));
        ppPilihSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihSemua);

        ppBersihkan.setBackground(new java.awt.Color(255, 255, 254));
        ppBersihkan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppBersihkan.setForeground(new java.awt.Color(50, 50, 50));
        ppBersihkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppBersihkan.setText("Hilangkan Pilihan");
        ppBersihkan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBersihkan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBersihkan.setName("ppBersihkan"); // NOI18N
        ppBersihkan.setPreferredSize(new java.awt.Dimension(265, 26));
        ppBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBersihkan);

        ppCekPacs.setBackground(new java.awt.Color(255, 255, 254));
        ppCekPacs.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppCekPacs.setForeground(new java.awt.Color(50, 50, 50));
        ppCekPacs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        ppCekPacs.setText("Cek Ketersediaan di PACS");
        ppCekPacs.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppCekPacs.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppCekPacs.setName("ppCekPacs"); // NOI18N
        ppCekPacs.setPreferredSize(new java.awt.Dimension(265, 26));
        ppCekPacs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppCekPacsActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppCekPacs);

        ppEmbed.setBackground(new java.awt.Color(255, 255, 254));
        ppEmbed.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppEmbed.setForeground(new java.awt.Color(50, 50, 50));
        ppEmbed.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppEmbed.setText("Embed ke Observation & Diagnostic");
        ppEmbed.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppEmbed.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppEmbed.setName("ppEmbed"); // NOI18N
        ppEmbed.setPreferredSize(new java.awt.Dimension(265, 26));
        ppEmbed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppEmbedActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppEmbed);

        ppCekEmbed.setBackground(new java.awt.Color(255, 255, 254));
        ppCekEmbed.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppCekEmbed.setForeground(new java.awt.Color(50, 50, 50));
        ppCekEmbed.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png"))); // NOI18N
        ppCekEmbed.setText("Cek Embed (verifikasi tautan)");
        ppCekEmbed.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppCekEmbed.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppCekEmbed.setName("ppCekEmbed"); // NOI18N
        ppCekEmbed.setPreferredSize(new java.awt.Dimension(265, 26));
        ppCekEmbed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppCekEmbedActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppCekEmbed);

        ppLegenda.setBackground(new java.awt.Color(255, 255, 254));
        ppLegenda.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppLegenda.setForeground(new java.awt.Color(50, 50, 50));
        ppLegenda.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppLegenda.setText("Keterangan Warna Baris");
        ppLegenda.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppLegenda.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppLegenda.setName("ppLegenda"); // NOI18N
        ppLegenda.setPreferredSize(new java.awt.Dimension(265, 26));
        ppLegenda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppLegendaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppLegenda);

        ppLewatiPacs.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppLewatiPacs.setForeground(new java.awt.Color(50, 50, 50));
        ppLewatiPacs.setText("Lewati study yang tidak ada di PACS (kirim massal)");
        ppLewatiPacs.setName("ppLewatiPacs"); // NOI18N
        ppLewatiPacs.setPreferredSize(new java.awt.Dimension(265, 26));
        jPopupMenu1.add(ppLewatiPacs);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pengiriman Data Imaging Study (DICOM) Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setComponentPopupMenu(jPopupMenu1);
        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat"); // NOI18N
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(53, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass8.add(LCount);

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

        BtnKirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/34.png"))); // NOI18N
        BtnKirim.setMnemonic('K');
        BtnKirim.setText("Kirim");
        BtnKirim.setToolTipText("Alt+K");
        BtnKirim.setName("BtnKirim"); // NOI18N
        BtnKirim.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnKirim);

        BtnCekStatus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png"))); // NOI18N
        BtnCekStatus.setMnemonic('C');
        BtnCekStatus.setText("Cek Status");
        BtnCekStatus.setToolTipText("Alt+C");
        BtnCekStatus.setName("BtnCekStatus"); // NOI18N
        BtnCekStatus.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnCekStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCekStatusActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnCekStatus);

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

        jLabel15.setText("Tgl.Periksa :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-07-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d.");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(24, 23));
        panelGlass9.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-07-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel16.setText("Key Word :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel16);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(210, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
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

        ChkBelumTerkirim.setBorder(null);
        ChkBelumTerkirim.setText(" Belum Terkirim");
        ChkBelumTerkirim.setBorderPainted(true);
        ChkBelumTerkirim.setBorderPaintedFlat(true);
        ChkBelumTerkirim.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkBelumTerkirim.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkBelumTerkirim.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ChkBelumTerkirim.setIconTextGap(2);
        ChkBelumTerkirim.setName("ChkBelumTerkirim"); // NOI18N
        ChkBelumTerkirim.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                ChkBelumTerkirimItemStateChanged(evt);
            }
        });
        panelGlass9.add(ChkBelumTerkirim);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnCekStatus,BtnKeluar);}
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            tbObat.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        runBackground(() -> tampil());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt,TCari,BtnCekStatus);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKirimActionPerformed
        runBackground(() -> {
            String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem()+"").replaceAll("-","");
            String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem()+"").replaceAll("-","");
            for(int baris=0; baris<tbObat.getRowCount(); baris++){
                if(!tbObat.getValueAt(baris,0).toString().equals("true")) continue;
                if(!tbObat.getValueAt(baris,10).toString().equals("")) continue; // sudah ada ID ImagingStudy

                String noRawat  = tbObat.getValueAt(baris,1).toString();
                String noRkm    = tbObat.getValueAt(baris,2).toString();
                String nmPasien = tbObat.getValueAt(baris,3).toString();
                String noorder  = tbObat.getValueAt(baris,4).toString();
                String jenis    = tbObat.getValueAt(baris,5).toString();
                final int barisF = baris;

                try{
                    // 1. Pastikan ServiceRequest sudah terkirim untuk semua pemeriksaan order ini
                    setSel(barisF,12,"Memeriksa ServiceRequest...");
                    StringBuilder pesanSr = new StringBuilder();
                    String idSr = "";
                    boolean srOk = true;
                    List<String> daftarKd = ambilKdJenisPrw(noorder, jenis);
                    if(daftarKd.isEmpty()){
                        srOk = false;
                        pesanSr.append("Kode pemeriksaan tidak ditemukan");
                    }
                    for(String kd : daftarKd){
                        StringBuilder p2 = new StringBuilder();
                        String id = srSender.pastikanServiceRequest(noorder, kd, jenis, p2);
                        if(id.equals("")){
                            srOk = false;
                            pesanSr.append(p2);
                            break;
                        }
                        idSr = id;
                    }
                    if(!srOk){
                        setSel(barisF,8,"-");
                        setSel(barisF,12,pesanSr.toString());
                        continue;
                    }
                    setSel(barisF,8,idSr);

                    // 2. Cari study DICOM di Orthanc
                    setSel(barisF,12,"Mencari study di Orthanc...");
                    List<String[]> studies = orthanc.AmbilDaftarStudy(noRkm, tgl1, tgl2);
                    String studyId = "";
                    for(String[] s : studies){
                        if(s[1].equals(noorder)){ studyId = s[0]; break; }
                    }
                    if(studyId.equals("")){
                        if(ppLewatiPacs.isSelected()){
                            setSel(barisF,12, studies.isEmpty()
                                    ? "Dilewati — tidak ada di PACS"
                                    : "Dilewati — ACSN beda di PACS");
                            continue;
                        }
                        studyId = pilihStudyManual(noorder, noRawat, noRkm, nmPasien, studies);
                        if(studyId.equals("")){
                            setSel(barisF,12,"Study Orthanc tidak dipilih / tidak ada");
                            continue;
                        }
                        // Sesuaikan AccessionNumber supaya cocok dgn ServiceRequest di Satu Sehat
                        orthanc.UbahAccession(studyId, noorder);
                    }
                    setSel(barisF,9,studyId);

                    // 3. Push DICOM ke modality SATUSEHAT
                    setSel(barisF,12,"Mengirim DICOM ke Satu Sehat...");
                    String responseKirim = orthanc.kirimKeSatuSehat(studyId);
                    if(responseKirim == null){
                        setSel(barisF,12,"Gagal push DICOM ke SATUSEHAT (lihat log)");
                        continue;
                    }
                    int failed = 0;
                    try { failed = mapper.readTree(responseKirim).path("FailedInstancesCount").asInt(0); } catch(Exception ex){}
                    if(failed != 0){
                        setSel(barisF,12,"Gagal kirim DICOM (Failed="+failed+")");
                        continue;
                    }

                    // 4. Simpan status "terkirim ke Orthanc" ke DB (ID Service Request & Study ID Orthanc
                    //    tersimpan walau ImagingStudy belum terverifikasi). Baris tetap muncul di filter
                    //    "Belum Terkirim" sampai ID ImagingStudy didapat lewat Cek Status.
                    simpanPushOrthanc(noorder, noRawat, jenis, studyId, responseKirim);

                    // 5. Ambil ID ImagingStudy hasil bentukan plugin Orthanc Kemkes
                    String idImaging = getImagingStudyID(noorder);
                    if(idImaging.equals("")){
                        setSel(barisF,12,"Terkirim ke Orthanc, menunggu verifikasi Satu Sehat (klik Cek Status)");
                        continue;
                    }
                    updateImagingStudyId(noorder, studyId, idImaging, responseKirim, barisF);
                }catch(Exception e){
                    System.out.println("Notifikasi Bridging : "+e);
                    if (e instanceof org.springframework.web.client.HttpClientErrorException) System.out.println(bridging.SatuSehatError.ringkas(((org.springframework.web.client.HttpClientErrorException) e).getResponseBodyAsString()));
                    setSel(barisF,12,"Error: "+e.getMessage());
                }
                jedaAntarStudy();
            }
        });
    }//GEN-LAST:event_BtnKirimActionPerformed

    /** Set nilai sel tabel dari thread background. */
    private void setSel(int baris, int kolom, String nilai){
        SwingUtilities.invokeLater(() -> {
            if(baris < tbObat.getRowCount()) tbObat.setValueAt(nilai, baris, kolom);
        });
    }

    /**
     * Cek ketersediaan study DICOM di PACS (Orthanc) untuk baris yang belum punya ID ImagingStudy
     * dan belum pernah di-push. Mengisi kolom Keterangan supaya baris diwarnai oleh renderer:
     *  - "Study ADA di PACS (ACSN cocok)"   -> hijau, siap dikirim
     *  - "Study ADA di PACS, tapi ACSN beda" -> oranye, perlu pilih study manual saat Kirim
     *  - "TIDAK ADA di PACS"                 -> merah muda
     */
    private void cekPacsSemua(){
        int total = tbObat.getRowCount();
        if(total == 0) return;
        if(total > 400){
            setSel(0,12,"Terlalu banyak baris untuk cek PACS, persempit tanggal/keyword");
            return;
        }
        String tgl1 = Valid.SetTgl(DTPCari1.getSelectedItem()+"").replaceAll("-","");
        String tgl2 = Valid.SetTgl(DTPCari2.getSelectedItem()+"").replaceAll("-","");
        cachePacs.clear();
        for(int b=0; b<tbObat.getRowCount(); b++){
            if(!tbObat.getValueAt(b,10).toString().equals("")) continue;                       // sudah ada ID ImagingStudy
            if(tbObat.getValueAt(b,12).toString().toLowerCase().contains("menunggu verifikasi")) continue; // sudah di-push
            String noRkm   = tbObat.getValueAt(b,2).toString();
            String noorder = tbObat.getValueAt(b,4).toString();
            List<String[]> studies = cachePacs.get(noRkm);
            if(studies == null){
                studies = orthanc.AmbilDaftarStudy(noRkm, tgl1, tgl2);
                cachePacs.put(noRkm, studies);
            }
            boolean adaExact=false, adaBeda=false;
            for(String[] s : studies){
                if(noorder.equals(s[1])){ adaExact=true; break; }
                if(s[1]!=null && !s[1].isEmpty()) adaBeda=true;
            }
            if(adaExact)      setSel(b,12,"Study ADA di PACS (ACSN cocok)");
            else if(adaBeda)  setSel(b,12,"Study ADA di PACS, tapi ACSN beda");
            else              setSel(b,12,"TIDAK ADA di PACS");
        }
        SwingUtilities.invokeLater(() -> tbObat.repaint());
    }

    /** Daftar kd_jenis_prw untuk sebuah order (radiologi bisa lebih dari satu, USG satu). */
    private List<String> ambilKdJenisPrw(String noorder, String jenis){
        List<String> hasil = new ArrayList<>();
        String sql = "usg".equalsIgnoreCase(jenis)
                ? "select kd_jenis_prw from pengiriman_orthanc_usg where noorder=?"
                : "select kd_jenis_prw from permintaan_pemeriksaan_radiologi where noorder=?";
        try (PreparedStatement psK = koneksi.prepareStatement(sql)) {
            psK.setString(1, noorder);
            try (ResultSet rsK = psK.executeQuery()) {
                while(rsK.next()){
                    String kd = rsK.getString("kd_jenis_prw");
                    if(kd != null && !kd.trim().isEmpty()) hasil.add(kd.trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Notif ambilKdJenisPrw : "+e);
        }
        return hasil;
    }

    /** Dialog pemilihan study Orthanc bila AccessionNumber tidak cocok otomatis. */
    private String pilihStudyManual(String noorder, String noRawat, String noRm, String nmPasien, List<String[]> studies){
        final String[] hasil = {""};
        String identitas = "Pasien : " + nmPasien + "\n"
                + "No.RM  : " + noRm + "     No.Rawat : " + noRawat + "\n"
                + "No.Order : " + noorder + "\n\n";
        try {
            SwingUtilities.invokeAndWait(() -> {
                if(studies != null && !studies.isEmpty()){
                    List<String> opsi = new ArrayList<>();
                    for(String[] s : studies){
                        opsi.add(s[0] + "  |  ACSN=" + s[1] + "  |  " + s[2] + "  |  " + s[3]);
                    }
                    Object sel = JOptionPane.showInputDialog(this,
                            identitas
                            + "Study DICOM untuk No.Order di atas tidak ketemu otomatis.\n"
                            + "Pilih study Orthanc yang benar (Accession Number akan disesuaikan):",
                            "Pilih Study Orthanc", JOptionPane.QUESTION_MESSAGE, null,
                            opsi.toArray(), opsi.get(0));
                    if(sel != null){
                        int idx = opsi.indexOf(sel.toString());
                        if(idx >= 0) hasil[0] = studies.get(idx)[0];
                    }
                } else {
                    String manual = JOptionPane.showInputDialog(this,
                            identitas
                            + "Tidak ada study di Orthanc untuk pasien ini pada rentang tanggal.\n"
                            + "Masukkan Study ID Orthanc manual (kosongkan untuk batal):",
                            "Input Study Orthanc", JOptionPane.QUESTION_MESSAGE);
                    if(manual != null) hasil[0] = manual.trim();
                }
            });
        } catch (Exception e) {
            System.out.println("Notif pilihStudyManual : "+e);
        }
        return hasil[0];
    }

    /**
     * Jeda antar pengiriman ImagingStudy supaya server RIS/PACS (Orthanc) tidak kewalahan.
     * Tiap baris di loop Kirim melakukan DUA panggilan ke Orthanc (AmbilSeries lalu
     * kirimKeSatuSehat) — untuk daftar study yang panjang, keduanya bisa menembak beruntun
     * tanpa jeda sama sekali. Dijalankan di thread milik runBackground (single-thread executor),
     * jadi tidak memblokir UI.
     */
    private void jedaAntarStudy() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private void BtnCekStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCekStatusActionPerformed
        runBackground(() -> {
            for(int baris=0; baris<tbObat.getRowCount(); baris++){
                if(tbObat.getValueAt(baris,0).toString().equals("true") && tbObat.getValueAt(baris,10).toString().equals("")){
                    String noorder = tbObat.getValueAt(baris,4).toString();
                    String idImaging = getImagingStudyID(noorder);
                    if(!idImaging.equals("")){
                        String studyId = tbObat.getValueAt(baris,9).toString();
                        updateImagingStudyId(noorder, studyId, idImaging, "", baris);
                    }else{
                        setSel(baris,12,"Belum muncul sebagai ImagingStudy di Satu Sehat");
                    }
                }
            }
        });
    }//GEN-LAST:event_BtnCekStatusActionPerformed

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppPilihSemuaActionPerformed
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(true,i,0);
        }
    }//GEN-LAST:event_ppPilihSemuaActionPerformed

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppBersihkanActionPerformed
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(false,i,0);
        }
    }//GEN-LAST:event_ppBersihkanActionPerformed

    private void ppCekPacsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppCekPacsActionPerformed
        runBackground(() -> cekPacsSemua());
    }//GEN-LAST:event_ppCekPacsActionPerformed

    /**
     * Baris yang akan diproses embed/cek-embed. Kalau ada yang dicentang → itu saja.
     * Kalau tidak ada centang → tawarkan proses SEMUA baris yang sudah punya ID ImagingStudy.
     */
    private List<Integer> barisTargetEmbed(String judul){
        List<Integer> dicentang = new ArrayList<>();
        for(int b=0; b<tbObat.getRowCount(); b++){
            if(tbObat.getValueAt(b,0).toString().equals("true")) dicentang.add(b);
        }
        if(!dicentang.isEmpty()) return dicentang;

        List<Integer> semua = new ArrayList<>();
        for(int b=0; b<tbObat.getRowCount(); b++){
            if(!tbObat.getValueAt(b,10).toString().equals("")) semua.add(b);
        }
        if(semua.isEmpty()){
            JOptionPane.showMessageDialog(this,"Tidak ada baris dicentang, dan tidak ada baris yang punya ID ImagingStudy.");
            return semua;
        }
        int c = JOptionPane.showConfirmDialog(this,
                "Tidak ada baris dicentang.\nProses SEMUA "+semua.size()+" baris yang sudah punya ID ImagingStudy?",
                judul, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return c == JOptionPane.YES_OPTION ? semua : new ArrayList<>();
    }

    private void ppEmbedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppEmbedActionPerformed
        if(!akses.getsatu_sehat_kirim_servicerequest_radiologi()){
            JOptionPane.showMessageDialog(this,"Anda tidak punya akses untuk mengirim data radiologi Satu Sehat.");
            return;
        }
        final List<Integer> target = barisTargetEmbed("Embed Semua");
        if(target.isEmpty()) return;
        runBackground(() -> {
            for(int b : target){
                if(b >= tbObat.getRowCount()) continue;
                String idImg = tbObat.getValueAt(b,10).toString();
                if(idImg.equals("")){
                    setSel(b,14,"Belum ada ID ImagingStudy — kirim dulu");
                    continue;
                }
                String noorder = tbObat.getValueAt(b,4).toString();
                String jenis   = tbObat.getValueAt(b,5).toString();
                setSel(b,14,"Meng-embed...");
                String r = embedder.embed(noorder, jenis, idImg);
                simpanEmbedStatus(noorder, r, b);
                final int bb=b;
                SwingUtilities.invokeLater(() -> { if(bb<tbObat.getRowCount()) tbObat.setValueAt(false,bb,0); });
                jedaAntarStudy();
            }
            System.out.println(">>> [EMBED] selesai memproses "+target.size()+" baris");
        });
    }//GEN-LAST:event_ppEmbedActionPerformed

    private void ppLegendaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppLegendaActionPerformed
        tampilLegenda();
    }//GEN-LAST:event_ppLegendaActionPerformed

    private void tampilLegenda() {
        String html =
            "<html><body style='font-family:Tahoma;font-size:11px;width:430px'>"+
            "<b>Keterangan warna baris</b><br><br>"+
            "<table cellpadding='5' cellspacing='0'>"+
            "<tr><td bgcolor='#FFCDCD' style='border:1px solid #999'>&nbsp;&nbsp;&nbsp;&nbsp;</td>"+
                "<td>&nbsp;<b>Merah</b> &mdash; study DICOM <b>tidak ada di PACS</b> / belum dipilih. Cek modality atau upload gambar dulu.</td></tr>"+
            "<tr><td bgcolor='#FFE5B4' style='border:1px solid #999'>&nbsp;</td>"+
                "<td>&nbsp;<b>Oranye</b> &mdash; perlu tindakan: Accession Number beda, Encounter belum terkirim, gagal kirim, atau embed ke Observation/DiagnosticReport belum lengkap.</td></tr>"+
            "<tr><td bgcolor='#FFF7D6' style='border:1px solid #999'>&nbsp;</td>"+
                "<td>&nbsp;<b>Kuning</b> &mdash; DICOM sudah dikirim ke Orthanc, <b>menunggu verifikasi Satu Sehat</b>. Klik <i>Cek Status</i> beberapa saat kemudian.</td></tr>"+
            "<tr><td bgcolor='#D8F0D8' style='border:1px solid #999'>&nbsp;</td>"+
                "<td>&nbsp;<b>Hijau</b> &mdash; siap dikirim (study cocok di PACS) atau <b>sudah terkirim</b> sebagai ImagingStudy.</td></tr>"+
            "<tr><td bgcolor='#FFFFFF' style='border:1px solid #999'>&nbsp;</td>"+
                "<td>&nbsp;<b>Putih</b> &mdash; belum diproses / belum dicek.</td></tr>"+
            "</table><br>"+
            "Klik kanan tabel: <i>Cek Ketersediaan di PACS</i>, <i>Embed ImagingStudy ke Observation &amp; Diagnostic</i>, <i>Cek Embed</i>."+
            "</body></html>";
        JOptionPane.showMessageDialog(this, new javax.swing.JLabel(html), "Keterangan Warna", JOptionPane.INFORMATION_MESSAGE);
    }

    private void ppCekEmbedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppCekEmbedActionPerformed
        final List<Integer> target = barisTargetEmbed("Cek Embed Semua");
        if(target.isEmpty()) return;
        runBackground(() -> {
            for(int b : target){
                if(b >= tbObat.getRowCount()) continue;
                String idImg = tbObat.getValueAt(b,10).toString();
                if(idImg.equals("")){ setSel(b,14,""); continue; }
                String noorder = tbObat.getValueAt(b,4).toString();
                String jenis   = tbObat.getValueAt(b,5).toString();
                setSel(b,14,"Mengecek tautan...");
                String r = embedder.cekEmbed(noorder, jenis, idImg);
                simpanEmbedStatus(noorder, r, b);
                final int bb=b;
                SwingUtilities.invokeLater(() -> { if(bb<tbObat.getRowCount()) tbObat.setValueAt(false,bb,0); });
            }
            System.out.println(">>> [CEK EMBED] selesai memproses "+target.size()+" baris");
        });
    }//GEN-LAST:event_ppCekEmbedActionPerformed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        ChkBelumTerkirim.setSelected(false);
        runBackground(() -> tampil());
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            runBackground(() -> tampil());
        }else{
            Valid.pindah(evt, BtnCekStatus, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void ChkBelumTerkirimItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_ChkBelumTerkirimItemStateChanged
        runBackground(() -> tampil());
    }//GEN-LAST:event_ChkBelumTerkirimItemStateChanged

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() -> tampil());
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() -> tampil());
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() -> tampil());
                    }
                }
            });
        }
        runBackground(() -> tampil());
    }//GEN-LAST:event_formWindowOpened

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimImagingStudy dialog = new SatuSehatKirimImagingStudy(new javax.swing.JFrame(), true);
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
    private widget.Button BtnCari;
    private widget.Button BtnCekStatus;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.CekBox ChkBelumTerkirim;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private javax.swing.JMenuItem ppBersihkan;
    private javax.swing.JMenuItem ppCekEmbed;
    private javax.swing.JMenuItem ppCekPacs;
    private javax.swing.JMenuItem ppEmbed;
    private javax.swing.JMenuItem ppLegenda;
    private javax.swing.JCheckBoxMenuItem ppLewatiPacs;
    private javax.swing.JMenuItem ppPilihSemua;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        boolean adaCari = !TCari.getText().equals("");
        String cariRad = adaCari
                ? "and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or pasien.nm_pasien like ? or permintaan_radiologi.noorder like ?) "
                : "";
        String cariUsg = adaCari
                ? "and (ou.no_rawat like ? or rp.no_rkm_medis like ? or p.nm_pasien like ? or ou.noorder like ?) "
                : "";
        // "Belum Terkirim" = belum ada ID ImagingStudy (baris pending / studyid saja tetap dianggap belum)
        String belumRad = ChkBelumTerkirim.isSelected()
                ? " and not exists (select 1 from satu_sehat_imagingstudy s where s.noorder=permintaan_radiologi.noorder and s.id_imagingstudy is not null and s.id_imagingstudy<>'') "
                : "";
        String belumUsg = ChkBelumTerkirim.isSelected()
                ? " and not exists (select 1 from satu_sehat_imagingstudy s where s.noorder=ou.noorder and s.id_imagingstudy is not null and s.id_imagingstudy<>'') "
                : "";

        String qRad =
            "select distinct reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,permintaan_radiologi.noorder,"+
            "'radiologi' as jenis,permintaan_radiologi.tgl_permintaan as tgl,permintaan_radiologi.jam_permintaan as jam,"+
            "ifnull(ssi.studyid_orthanc,'') as studyid_orthanc,ifnull(ssi.id_imagingstudy,'') as id_imagingstudy,"+
            "ifnull(ssi.tgl_kirim,'') as tgl_kirim,"+
            "ifnull((select group_concat(distinct sr.id_servicerequest separator ', ') from satu_sehat_servicerequest_radiologi sr where sr.noorder=permintaan_radiologi.noorder),'') as id_servicerequest,"+
            "ifnull(sse.id_encounter,'') as id_encounter,ifnull(ssi.embed_status,'') as embed_status "+
            "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
            "inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
            "inner join periksa_radiologi on periksa_radiologi.no_rawat=permintaan_radiologi.no_rawat and periksa_radiologi.tgl_periksa=permintaan_radiologi.tgl_hasil "+
            "left join satu_sehat_imagingstudy ssi on ssi.noorder=permintaan_radiologi.noorder "+
            "left join satu_sehat_encounter sse on sse.no_rawat=reg_periksa.no_rawat "+
            "where periksa_radiologi.tgl_periksa between ? and ? "+
            // hanya tampilkan yang hasil radiologi-nya sudah diinput (siap dikirim)
            "and exists (select 1 from hasil_radiologi hr where hr.no_rawat=periksa_radiologi.no_rawat "+
            "and hr.tgl_periksa=periksa_radiologi.tgl_periksa and hr.jam=periksa_radiologi.jam "+
            "and hr.hasil is not null and hr.hasil<>'') "+
            belumRad + cariRad;

        String qUsg =
            "select distinct ou.no_rawat,rp.no_rkm_medis,p.nm_pasien,ou.noorder,"+
            "'usg' as jenis,ou.tgl_permintaan as tgl,ou.jam_permintaan as jam,"+
            "ifnull(ssi.studyid_orthanc,'') as studyid_orthanc,ifnull(ssi.id_imagingstudy,'') as id_imagingstudy,"+
            "ifnull(ssi.tgl_kirim,'') as tgl_kirim,"+
            "ifnull((select group_concat(distinct sr.id_servicerequest separator ', ') from satu_sehat_servicerequest_usg sr where sr.noorder=ou.noorder),'') as id_servicerequest,"+
            "ifnull(sse.id_encounter,'') as id_encounter,ifnull(ssi.embed_status,'') as embed_status "+
            "from pengiriman_orthanc_usg ou inner join reg_periksa rp on rp.no_rawat=ou.no_rawat "+
            "inner join pasien p on p.no_rkm_medis=rp.no_rkm_medis "+
            "left join satu_sehat_imagingstudy ssi on ssi.noorder=ou.noorder "+
            "left join satu_sehat_encounter sse on sse.no_rawat=ou.no_rawat "+
            "where ou.tgl_permintaan between ? and ? "+
            // hanya tampilkan yang hasil USG-nya sudah diinput (siap dikirim)
            "and (exists (select 1 from hasil_pemeriksaan_usg h where h.no_rawat=ou.no_rawat) "+
            "or exists (select 1 from hasil_pemeriksaan_usg_gynecologi g where g.no_rawat=ou.no_rawat)) "+
            belumUsg + cariUsg;

        try{
            ps=koneksi.prepareStatement(qRad + " union all " + qUsg + " order by tgl, noorder");
            try {
                int idx=1;
                ps.setString(idx++,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(idx++,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                if(adaCari){ for(int k=0;k<4;k++) ps.setString(idx++,"%"+TCari.getText()+"%"); }
                ps.setString(idx++,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(idx++,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                if(adaCari){ for(int k=0;k<4;k++) ps.setString(idx++,"%"+TCari.getText()+"%"); }
                rs=ps.executeQuery();
                while(rs.next()){
                    String idImg = rs.getString("id_imagingstudy");
                    String studyOrthanc = rs.getString("studyid_orthanc");
                    String ket;
                    if(!idImg.equals("")) ket = "Sudah terkirim";
                    else if(!studyOrthanc.equals("")) ket = "Terkirim ke Orthanc, menunggu verifikasi Satu Sehat (klik Cek Status)";
                    else ket = "";
                    tabMode.addRow(new Object[]{
                        false,rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),rs.getString("noorder"),
                        rs.getString("jenis"),
                        rs.getString("tgl")+" "+rs.getString("jam"),
                        namaPemeriksaan(rs.getString("noorder"),rs.getString("jenis")),
                        rs.getString("id_servicerequest"),
                        studyOrthanc,idImg,rs.getString("tgl_kirim"),
                        ket,
                        rs.getString("id_encounter"),
                        rs.getString("embed_status")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){ rs.close(); }
                if(ps!=null){ ps.close(); }
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        LCount.setText(""+tabMode.getRowCount());
    }

    private String namaPemeriksaan(String noorder, String jenis) {
        String hasil = "";
        PreparedStatement psN = null;
        ResultSet rsN = null;
        String sql = "usg".equalsIgnoreCase(jenis)
            ? "select group_concat(distinct jns_perawatan_radiologi.nm_perawatan separator ', ') as nm_perawatan "+
              "from pengiriman_orthanc_usg "+
              "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=pengiriman_orthanc_usg.kd_jenis_prw "+
              "where pengiriman_orthanc_usg.noorder=?"
            : "select group_concat(distinct jns_perawatan_radiologi.nm_perawatan separator ', ') as nm_perawatan "+
              "from permintaan_pemeriksaan_radiologi "+
              "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
              "where permintaan_pemeriksaan_radiologi.noorder=?";
        try {
            psN = koneksi.prepareStatement(sql);
            psN.setString(1, noorder);
            rsN = psN.executeQuery();
            if(rsN.next()){
                hasil = rsN.getString("nm_perawatan")==null?"":rsN.getString("nm_perawatan");
            }
        } catch (Exception e) {
            System.out.println("Notif namaPemeriksaan : "+e);
        } finally {
            try { if(rsN!=null) rsN.close(); if(psN!=null) psN.close(); } catch (Exception e) {}
        }
        return hasil;
    }

    private String getImagingStudyID(String noorder) {
        String idImaging = "";
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("Authorization", "Bearer " + api.TokenSatuSehat());
            HttpEntity reqEnt = new HttpEntity(h);
            String url = link + "/ImagingStudy?identifier=http://sys-ids.kemkes.go.id/acsn/" + koneksiDB.IDSATUSEHAT() + "|" + noorder;
            System.out.println("URL GET ImagingStudy : " + url);
            String resJson = api.getRestDenganTimeout(30).exchange(url, HttpMethod.GET, reqEnt, String.class).getBody();
            JsonNode resRoot = mapper.readTree(resJson);
            for (JsonNode list : resRoot.path("entry")) {
                String id = list.path("resource").path("id").asText();
                if (id != null && !id.isEmpty()) { idImaging = id; break; }
            }
        } catch (Exception e) {
            idImaging = "";
            System.out.println("Notifikasi get ImagingStudy: " + e);
        }
        return idImaging;
    }

    private static String potong(String s){
        String r = s==null ? "" : s;
        return r.length()>3000 ? r.substring(0,3000) : r;
    }

    private boolean adaBarisImagingStudy(String noorder){
        try (PreparedStatement p = koneksi.prepareStatement("select noorder from satu_sehat_imagingstudy where noorder=?")) {
            p.setString(1, noorder);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        } catch (Exception e) {
            System.out.println("Notif cek satu_sehat_imagingstudy : "+e);
            return false;
        }
    }

    /**
     * Simpan / perbarui baris setelah DICOM sukses di-push ke Orthanc, walau ImagingStudy
     * belum terverifikasi di Satu Sehat. Study ID Orthanc & response tersimpan supaya
     * user tinggal jalankan Cek Status nanti untuk mengisi ID ImagingStudy.
     */
    private void simpanPushOrthanc(String noorder, String noRawat, String jenis, String studyId, String responseKirim){
        String j = (jenis==null||jenis.isEmpty()) ? "radiologi" : jenis;
        String resp = potong(responseKirim);
        try {
            if (adaBarisImagingStudy(noorder)) {
                try (PreparedStatement p = koneksi.prepareStatement(
                        "update satu_sehat_imagingstudy set no_rawat=?, jenis=?, studyid_orthanc=?, response_kirim=? where noorder=?")) {
                    p.setString(1,noRawat); p.setString(2,j); p.setString(3,studyId); p.setString(4,resp); p.setString(5,noorder);
                    p.executeUpdate();
                }
            } else {
                try (PreparedStatement p = koneksi.prepareStatement(
                        "insert into satu_sehat_imagingstudy (noorder,no_rawat,jenis,studyid_orthanc,id_imagingstudy,response_kirim) values (?,?,?,?,'',?)")) {
                    p.setString(1,noorder); p.setString(2,noRawat); p.setString(3,j); p.setString(4,studyId); p.setString(5,resp);
                    p.executeUpdate();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif simpanPushOrthanc : "+e);
        }
    }

    /** Isi ID ImagingStudy + tgl kirim (dipanggil dari Kirim bila langsung dapat, atau dari Cek Status). */
    private void updateImagingStudyId(String noorder, String studyId, String idImaging, String responseKirim, int baris){
        String resp = potong(responseKirim);
        boolean ok = false;
        try {
            if (adaBarisImagingStudy(noorder)) {
                String sql = (studyId==null||studyId.isEmpty())
                        ? "update satu_sehat_imagingstudy set id_imagingstudy=?, response_kirim=if(?='',response_kirim,?), tgl_kirim=now() where noorder=?"
                        : "update satu_sehat_imagingstudy set id_imagingstudy=?, studyid_orthanc=?, response_kirim=if(?='',response_kirim,?), tgl_kirim=now() where noorder=?";
                try (PreparedStatement p = koneksi.prepareStatement(sql)) {
                    int k=1;
                    p.setString(k++, idImaging);
                    if (!(studyId==null||studyId.isEmpty())) p.setString(k++, studyId);
                    p.setString(k++, resp); p.setString(k++, resp);
                    p.setString(k++, noorder);
                    ok = p.executeUpdate() > 0;
                }
            } else {
                try (PreparedStatement p = koneksi.prepareStatement(
                        "insert into satu_sehat_imagingstudy (noorder,no_rawat,jenis,studyid_orthanc,id_imagingstudy,response_kirim,tgl_kirim) "
                        + "values (?,?,?,?,?,?,now())")) {
                    p.setString(1,noorder);
                    p.setString(2, baris<tbObat.getRowCount()? tbObat.getValueAt(baris,1).toString() : "");
                    p.setString(3, baris<tbObat.getRowCount()? tbObat.getValueAt(baris,5).toString() : "radiologi");
                    p.setString(4, studyId==null?"":studyId);
                    p.setString(5, idImaging);
                    p.setString(6, resp);
                    ok = p.executeUpdate() > 0;
                }
            }
        } catch (Exception e) {
            System.out.println("Notif updateImagingStudyId : "+e);
        }
        if (ok) {
            SwingUtilities.invokeLater(() -> {
                if(baris < tbObat.getRowCount()){
                    if(studyId!=null && !studyId.isEmpty()) tbObat.setValueAt(studyId, baris, 9);
                    tbObat.setValueAt(idImaging, baris, 10);
                    tbObat.setValueAt(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()), baris, 11);
                    tbObat.setValueAt("Sudah terkirim", baris, 12);
                    tbObat.setValueAt(false, baris, 0);
                }
            });
            System.out.println(">>> [BERHASIL] No.Order "+noorder+" terverifikasi sebagai ImagingStudy/"+idImaging);

            // Bila Observation / DiagnosticReport untuk order ini sudah terkirim lebih dulu,
            // sisipkan tautan ImagingStudy ke resource tersebut.
            String jenis = baris<tbObat.getRowCount() ? tbObat.getValueAt(baris,5).toString() : "radiologi";
            String hasilEmbed = embedder.embed(noorder, jenis, idImaging);
            simpanEmbedStatus(noorder, hasilEmbed, baris);
        } else {
            setSel(baris,12,"Gagal simpan ID ImagingStudy (cek log)");
        }
    }

    /** Simpan ringkasan status embed ke DB + tampilkan di kolom "Status Embed". */
    private void simpanEmbedStatus(String noorder, String status, int baris){
        if(status == null) status = "";
        try (PreparedStatement p = koneksi.prepareStatement(
                "update satu_sehat_imagingstudy set embed_status=? where noorder=?")) {
            p.setString(1, status.length()>150 ? status.substring(0,150) : status);
            p.setString(2, noorder);
            p.executeUpdate();
        } catch (Exception e) {
            System.out.println("Notif simpanEmbedStatus : "+e);
        }
        final String s = status;
        SwingUtilities.invokeLater(() -> { if(baris < tbObat.getRowCount()) tbObat.setValueAt(s, baris, 14); });
    }

    public void isCek(){
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_servicerequest_radiologi());
        BtnCekStatus.setEnabled(akses.getsatu_sehat_kirim_servicerequest_radiologi());
    }

    public JTable getTable(){
        return tbObat;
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
