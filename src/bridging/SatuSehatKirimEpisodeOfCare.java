/*
  Kirim Episode Of Care ke Satu Sehat
  By Khanza HMS
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.awt.Desktop;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

/**
 *
 * @author khikiit
 */
public final class SatuSehatKirimEpisodeOfCare extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;   
    private int i=0;
    private String link="",json="",idpasien="",iddokter="";
    private ApiSatuSehat api=new ApiSatuSehat();
    private HttpHeaders headers ;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat=new SatuSehatCekNIK();    
    private StringBuilder htmlContent; 
    
    /** Creates new form SatuSehatKirimEpisodeOfCare
     * @param parent
     * @param modal */
    public SatuSehatKirimEpisodeOfCare(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        javax.swing.JMenuItem ppEpisodeLewatWaktu = new javax.swing.JMenuItem("Episode ANC Lewat Waktu");
        ppEpisodeLewatWaktu.setBackground(new java.awt.Color(255, 255, 254));
        ppEpisodeLewatWaktu.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppEpisodeLewatWaktu.setForeground(new java.awt.Color(50, 50, 50));
        ppEpisodeLewatWaktu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppEpisodeLewatWaktu.setPreferredSize(new java.awt.Dimension(170, 26));
        ppEpisodeLewatWaktu.addActionListener(e -> {
            new SatuSehatEpisodeANCLewatWaktu(this).setVisible(true);
            tampil();
        });
        jPopupMenu1.add(ppEpisodeLewatWaktu);

        this.setLocation(10,2);
        setSize(910,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","Tgl.Registrasi","No.Rawat","No.RM","Nama Pasien","No.KTP Pasien","KTP Dokter",
                "Nama Dokter","Kode Episode","System URL","Display Episode","Tgl.Mulai",
                "ID Condition","ID EpisodeOfCare","Status","Status Episode","No.Rujukan"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                boolean a = false;
                if (colIndex==0) {
                    a=true;
                }
                return a;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class
             };
             @Override
             public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
             }
        };
        tbObat.setModel(tabMode);

        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 17; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(110);
            }else if(i==2){
                column.setPreferredWidth(105);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(110);
            }else if(i==6){
                column.setPreferredWidth(110);
            }else if(i==7){
                column.setPreferredWidth(150);
            }else if(i==8){
                column.setPreferredWidth(70);
            }else if(i==9){
                column.setPreferredWidth(200);
            }else if(i==10){
                column.setPreferredWidth(150);
            }else if(i==11){
                column.setPreferredWidth(85);
            }else if(i==12){
                column.setPreferredWidth(215);
            }else if(i==13){
                column.setPreferredWidth(215);
            }else if(i==14){
                column.setPreferredWidth(90);
            }else if(i==15){
                column.setPreferredWidth(100);
            }else if(i==16){
                column.setPreferredWidth(150);
            }
        }
        // Warnai selang-seling per KELOMPOK no_rujukan (bukan per baris) - supaya kunjungan
        // pasien yang sama (rujukan BPJS sama) langsung kelihatan sekelompok warna yang sama.
        // Baris tanpa rujukan (bukan BPJS) tetap pakai warna zebra biasa.
        tbObat.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer(){
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
                java.awt.Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String rujukanBaris = table.getModel().getValueAt(row, 16).toString();
                if(rujukanBaris.isEmpty()){
                    comp.setBackground(row % 2 == 1 ? widget.TemaKhanza.ZEBRA : table.getBackground());
                }else{
                    int grup = 0;
                    String rujukanSebelumnya = null;
                    for(int r = 0; r <= row; r++){
                        String rj = table.getModel().getValueAt(r, 16).toString();
                        if(r > 0 && !rj.equals(rujukanSebelumnya)){
                            grup++;
                        }
                        rujukanSebelumnya = rj;
                    }
                    comp.setBackground(grup % 2 == 0 ? new java.awt.Color(214,235,255) : new java.awt.Color(214,255,222));
                }
                if(isSelected){
                    comp.setBackground(table.getSelectionBackground());
                }
                return comp;
            }
        });
        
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
        
        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }  
        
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
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        ppPilihSemua = new javax.swing.JMenuItem();
        ppBersihkan = new javax.swing.JMenuItem();
        ppPilihBelumDikirim = new javax.swing.JMenuItem();
        ppRiwayatRujukan = new javax.swing.JMenuItem();
        ppTandaiFinal = new javax.swing.JMenuItem();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnKirim = new widget.Button();
        BtnPrint = new widget.Button();
        BtnAll = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel16 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        ScrollPane1 = new widget.ScrollPane();
        LoadHTML = new widget.editorpane();

        ppPilihSemua.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSemua.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppPilihSemua.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppPilihSemua.setText("Pilih Semua");
        ppPilihSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSemua.setName("ppPilihSemua");
        ppPilihSemua.setPreferredSize(new java.awt.Dimension(170, 26));
        ppPilihSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihSemua);

        ppBersihkan.setBackground(new java.awt.Color(255, 255, 254));
        ppBersihkan.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppBersihkan.setForeground(new java.awt.Color(50, 50, 50));
        ppBersihkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppBersihkan.setText("Bersihkan Pilihan");
        ppBersihkan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBersihkan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBersihkan.setName("ppBersihkan");
        ppBersihkan.setPreferredSize(new java.awt.Dimension(170, 26));
        ppBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBersihkan);

        ppPilihBelumDikirim.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihBelumDikirim.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppPilihBelumDikirim.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihBelumDikirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppPilihBelumDikirim.setText("Pilih Belum Dikirim");
        ppPilihBelumDikirim.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihBelumDikirim.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihBelumDikirim.setName("ppPilihBelumDikirim");
        ppPilihBelumDikirim.setPreferredSize(new java.awt.Dimension(170, 26));
        ppPilihBelumDikirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihBelumDikirimActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihBelumDikirim);

        ppRiwayatRujukan.setBackground(new java.awt.Color(255, 255, 254));
        ppRiwayatRujukan.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppRiwayatRujukan.setForeground(new java.awt.Color(50, 50, 50));
        ppRiwayatRujukan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppRiwayatRujukan.setText("Lihat Riwayat Rujukan");
        ppRiwayatRujukan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppRiwayatRujukan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppRiwayatRujukan.setName("ppRiwayatRujukan");
        ppRiwayatRujukan.setPreferredSize(new java.awt.Dimension(170, 26));
        ppRiwayatRujukan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppRiwayatRujukanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppRiwayatRujukan);

        ppTandaiFinal.setBackground(new java.awt.Color(255, 255, 254));
        ppTandaiFinal.setFont(new java.awt.Font("Tahoma", 0, 11));
        ppTandaiFinal.setForeground(new java.awt.Color(50, 50, 50));
        ppTandaiFinal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        ppTandaiFinal.setText("Tandai Final (Koreksi)");
        ppTandaiFinal.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppTandaiFinal.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppTandaiFinal.setName("ppTandaiFinal");
        ppTandaiFinal.setPreferredSize(new java.awt.Dimension(170, 26));
        ppTandaiFinal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppTandaiFinalActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppTandaiFinal);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Kirim Episode Of Care Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50)));
        internalFrame1.setName("internalFrame1");
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setComponentPopupMenu(jPopupMenu1);
        Scroll.setName("Scroll");
        Scroll.setOpaque(true);

        tbObat.setToolTipText("Silahkan klik untuk memilih data yang mau dikirim");
        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat");
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3");
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 130));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8");
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        BtnKirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnKirim.setMnemonic('K');
        BtnKirim.setText("Kirim");
        BtnKirim.setToolTipText("Alt+K");
        BtnKirim.setName("BtnKirim");
        BtnKirim.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimActionPerformed(evt);
            }
        });
        BtnKirim.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKirimKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnKirim);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png")));
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint");
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png")));
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll");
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

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar");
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

        jPanel3.add(panelGlass8, java.awt.BorderLayout.PAGE_START);

        panelGlass9.setName("panelGlass9");
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Tgl.Registrasi :");
        jLabel15.setName("jLabel15");
        jLabel15.setPreferredSize(new java.awt.Dimension(75, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setEditable(false);
        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1");
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari1);

        jLabel16.setText("s.d.");
        jLabel16.setName("jLabel16");
        jLabel16.setPreferredSize(new java.awt.Dimension(25, 23));
        panelGlass9.add(jLabel16);

        DTPCari2.setEditable(false);
        DTPCari2.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2");
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari2);

        jLabel17.setText("Key Word :");
        jLabel17.setName("jLabel17");
        jLabel17.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass9.add(jLabel17);

        TCari.setName("TCari");
        TCari.setPreferredSize(new java.awt.Dimension(200, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setMnemonic('C');
        BtnCari.setToolTipText("Alt+C");
        BtnCari.setName("BtnCari");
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
        jLabel7.setName("jLabel7");
        jLabel7.setPreferredSize(new java.awt.Dimension(55, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount");
        LCount.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.CENTER);

        ScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 220, 220)));
        ScrollPane1.setName("ScrollPane1");
        ScrollPane1.setPreferredSize(new java.awt.Dimension(200, 44));

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML");
        ScrollPane1.setViewportView(LoadHTML);

        jPanel3.add(ScrollPane1, java.awt.BorderLayout.PAGE_END);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {
        tampil();
    }

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            tampil();
        }else{
            Valid.pindah(evt, TCari, BtnKeluar);
        }
    }

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            tampil();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }
    }

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{
            Valid.pindah(evt, BtnAll, TCari);
        }
    }

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try{
            htmlContent = new StringBuilder();
            htmlContent.append(                             
                "<tr class='isi'>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='100'><b>Tgl.Registrasi</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='100'><b>No.Rawat</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='60'><b>No.RM</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='120'><b>Nama Pasien</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='120'><b>Nama Dokter</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='60'><b>Kode Episode</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='120'><b>Display Episode</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='80'><b>Tgl.Mulai</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center' width='200'><b>ID EpisodeOfCare</b></td>"+
                "</tr>"
            );
            for (i = 0; i < tabMode.getRowCount(); i++) {
                htmlContent.append(
                    "<tr class='isi'>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,1).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,2).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,3).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,4).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,7).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,8).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,10).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,11).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,13).toString()+"</td>"+
                    "</tr>");
            }
            LoadHTML.setText(
                "<html>"+
                  "<table width='100%' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                   htmlContent.toString()+
                  "</table>"+
                "</html>"
            );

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

            File f = new File("DataSatuSehatEpisodeOfCare.html");            
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));            
            bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                        "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                        "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                            "<tr class='isi2'>"+
                                "<td valign='top' align='center'>"+
                                    "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                    akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                    akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                    "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT EPISODE OF CARE<br><br></font>"+        
                                "</td>"+
                           "</tr>"+
                        "</table>")
            );
            bw.close();                         
            Desktop.getDesktop().browse(f.toURI());
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int jml=0;
        for(i=0;i<tbObat.getRowCount();i++){
            if(tbObat.getValueAt(i,0).toString().equals("true")){
                jml++;
            }
        }
        
        if(jml==0){
            JOptionPane.showMessageDialog(null,"Maaf, data yang dipilih kosong..!!");
        }else{
            htmlContent = new StringBuilder();
            htmlContent.append(
                "<html><head><style>body{font: 10px tahoma;}table{border-collapse: collapse;width: 100%;}" +
                "td{border: 1px solid #e2e7dd;padding: 4px;font: 10px tahoma;}" +
                ".success{color: green;}.error{color: red;}</style></head><body>"
            );
            htmlContent.append("<h3>Hasil Pengiriman EpisodeOfCare ke Satu Sehat</h3>");
            htmlContent.append("<table><tr><td><b>No</b></td><td><b>No.Rawat</b></td><td><b>Pasien</b></td><td><b>Tipe Episode</b></td><td><b>Status</b></td><td><b>Response</b></td></tr>");
            
            int no = 0;
            for(i=0;i<tbObat.getRowCount();i++){
                String idEpisodeExisting = tbObat.getValueAt(i,13).toString();
                String statusEpisodeLokal = tbObat.getValueAt(i,15).toString();
                boolean kandidatBaru = idEpisodeExisting.equals("");
                boolean kandidatTutup = !idEpisodeExisting.equals("") && statusEpisodeLokal.equals("finished");
                if(tbObat.getValueAt(i,0).toString().equals("true") && (kandidatBaru || kandidatTutup)){
                    no++;
                    try {
                        if(kandidatTutup){
                            // ===== Tutup Episode =====
                            // Lewat service: status di Satu Sehat dicek dulu (kalau sudah ditutup faskes
                            // tempat persalinan, tidak di-PATCH ulang), lalu PATCH status + period.end +
                            // statusHistory sesuai playbook ANC v2.5.
                            try{
                                String tglAkhir = mintaTanggalAkhir(i);
                                if(tglAkhir == null){
                                    no--;
                                    continue;
                                }
                                String keterangan = new SatuSehatEpisodeOfCareService().tutupEpisode(idEpisodeExisting, tglAkhir);
                                tbObat.setValueAt("closed",i,15);
                                tbObat.setValueAt(false,i,0);

                                htmlContent.append("<tr><td>").append(no).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,2).toString()).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,4).toString()).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,10).toString()).append("</td>");
                                htmlContent.append("<td class='success'>DITUTUP</td>");
                                htmlContent.append("<td>").append(idEpisodeExisting).append(" - ").append(keterangan).append("</td></tr>");
                            }catch(Exception e){
                                System.out.println("Notifikasi Bridging : "+e);
                                htmlContent.append("<tr><td>").append(no).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,2).toString()).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,4).toString()).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,10).toString()).append("</td>");
                                htmlContent.append("<td class='error'>GAGAL</td>");
                                htmlContent.append("<td>").append(String.valueOf(e.getMessage()).replace("\"","'")).append("</td></tr>");
                            }
                        }else{
                            // ===== Kirim / tautkan episode =====
                            // Satu jalur dengan SatuSehatKirimEncounter: episode lokal aktif pasien yang
                            // sama -> episode aktif di Satu Sehat (bisa milik faskes lain) -> baru buat.
                            String noRawatKirim = tbObat.getValueAt(i,2).toString();
                            try{
                                SatuSehatEpisodeOfCareService episodeService = new SatuSehatEpisodeOfCareService();
                                String idHasil = episodeService.pastikanEpisodeOfCare(noRawatKirim);
                                htmlContent.append("<tr><td>").append(no).append("</td>");
                                htmlContent.append("<td>").append(noRawatKirim).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,4).toString()).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,10).toString()).append("</td>");
                                if(idHasil.isEmpty()){
                                    htmlContent.append("<td class='error'>DILEWATI</td>");
                                    htmlContent.append("<td>Kunjungan ini tidak butuh EpisodeOfCare</td></tr>");
                                }else{
                                    tbObat.setValueAt(idHasil, i, 13);
                                    tbObat.setValueAt(false, i, 0);
                                    htmlContent.append("<td class='success'>").append(episodeService.getAksiTerakhir()).append("</td>");
                                    htmlContent.append("<td>").append(idHasil).append("</td></tr>");
                                }
                            }catch(Exception e){
                                System.out.println("Notifikasi Bridging : "+e);
                                htmlContent.append("<tr><td>").append(no).append("</td>");
                                htmlContent.append("<td>").append(noRawatKirim).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,4).toString()).append("</td>");
                                htmlContent.append("<td>").append(tbObat.getValueAt(i,10).toString()).append("</td>");
                                htmlContent.append("<td class='error'>GAGAL</td>");
                                htmlContent.append("<td>").append(String.valueOf(e.getMessage()).replace("\"","'")).append("</td></tr>");
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Notifikasi : "+e);
                    }
                }
            }
            htmlContent.append("</table></body></html>");
            LoadHTML.setText(htmlContent.toString());
            // Refresh grid dari database - beberapa baris lain bisa ikut berubah status
            // (mis. baris lama diturunkan jadi "linked" saat baris baru tertaut ke episode
            // yang sama) tanpa kita update sel-nya satu-satu di sini.
            tampil();
        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void BtnKirimKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnKirimActionPerformed(null);
        }else{
            Valid.pindah(evt, TCari, BtnPrint);
        }
    }

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {
        TCari.setText("");
        tampil();
    }

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            tampil();
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(true, i, 0);
        }
    }

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(false, i, 0);
        }
    }

    private void ppPilihBelumDikirimActionPerformed(java.awt.event.ActionEvent evt) {
        for (i = 0; i < tbObat.getRowCount(); i++) {
            if (tbObat.getValueAt(i, 13).toString().equals("")
                    || tbObat.getValueAt(i, 15).toString().equals("finished")) {
                tbObat.setValueAt(true, i, 0);
            }
        }
    }

    private void ppRiwayatRujukanActionPerformed(java.awt.event.ActionEvent evt) {
        if (tbObat.getSelectedRow() > -1) {
            tampilRiwayatRujukan(tbObat.getValueAt(tbObat.getSelectedRow(), 2).toString());
        } else {
            JOptionPane.showMessageDialog(null, "Pilih salah satu baris kunjungan dulu untuk melihat riwayat rujukannya.");
        }
    }

    /**
     * Tanya tanggal berakhirnya episode sebelum ditutup. Playbook ANC:
     * period.end = tanggal berakhirnya kehamilan (persalinan/abortus/kuret),
     * atau maksimal 44 minggu (308 hari) dari HPHT kalau ibu hilang dari
     * pemantauan (mis. bersalin di tempat lain dan tidak kembali).
     * Return null kalau dibatalkan.
     */
    private String mintaTanggalAkhir(int row) {
        String noRawatBaris = tbObat.getValueAt(row, 2).toString();
        String idEpisode = tbObat.getValueAt(row, 13).toString();
        String pasien = tbObat.getValueAt(row, 4).toString();
        String hari = java.time.LocalDate.now().toString();

        Object[] pilihan = {"Persalinan / abortus / kuret", "Hilang dari pemantauan (HPHT + 308 hari)", "Lewati"};
        int pilih = JOptionPane.showOptionDialog(this,
            "Penutupan episode " + tbObat.getValueAt(row, 10) + " pasien " + pasien + " (No.Rawat " + noRawatBaris + ").\n" +
            "Apa yang mengakhiri episode ini?\n\n" +
            "Kalau ibu bersalin di faskes lain dan faskes itu sudah menutup episodenya di Satu Sehat,\n" +
            "tidak akan di-PATCH ulang - status lokal cukup disinkronkan.",
            "Tutup EpisodeOfCare", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[0]);

        if (pilih == 0) {
            String tgl = (String) JOptionPane.showInputDialog(this,
                "Tanggal persalinan / abortus / kuret (yyyy-MM-dd), lihat buku KIA bila bersalin di tempat lain:",
                "Tanggal Berakhir", JOptionPane.QUESTION_MESSAGE, null, null, hari);
            if (tgl == null) {
                return null;
            }
            tgl = tgl.trim();
            try {
                java.time.LocalDate t = java.time.LocalDate.parse(tgl);
                if (t.isAfter(java.time.LocalDate.now())) {
                    JOptionPane.showMessageDialog(this, "Tanggal berakhir tidak boleh di masa depan.");
                    return null;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Format tanggal salah, gunakan yyyy-MM-dd.");
                return null;
            }
            return tgl;
        }

        if (pilih == 1) {
            String awal = new SatuSehatCekKelanjutanEpisode().hpht(noRawatBaris);
            if (awal.isEmpty()) {
                try {
                    awal = new SatuSehatEpisodeOfCareService().tanggalMulaiDiSatuSehat(idEpisode);
                } catch (Exception e) {
                    System.out.println("Notif mintaTanggalAkhir : " + e);
                }
            }
            if (awal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "HPHT / tanggal awal episode tidak diketahui - isi tanggal berakhir secara manual.");
                return null;
            }
            java.time.LocalDate batas = java.time.LocalDate.parse(awal).plusDays(SatuSehatCekKelanjutanEpisode.BATAS_HARI_KEHAMILAN);
            if (batas.isAfter(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                    "Belum lewat 308 hari dari HPHT/awal episode (" + awal + "), batasnya " + batas + ".\n" +
                    "Episode belum boleh ditutup sebagai hilang dari pemantauan.");
                return null;
            }
            return batas.toString();
        }
        return null;
    }

    /**
     * Koreksi manual: tandai baris terpilih sebagai final ("finished") tanpa
     * lewat dialog "akan dilanjutkan?" - dipakai kalau petugas salah pencet
     * Yes/No di dialog itu. Cuma boleh dijalankan pada baris yang statusnya
     * "active" (pointer aktif episode saat ini) supaya tidak merusak baris
     * "linked"/"finished"/"closed" yang bukan pointer aktif.
     */
    private void ppTandaiFinalActionPerformed(java.awt.event.ActionEvent evt) {
        if (tbObat.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(null, "Pilih salah satu baris kunjungan dulu.");
            return;
        }
        int row = tbObat.getSelectedRow();
        String noRawatBaris = tbObat.getValueAt(row, 2).toString();
        String idEpisodeBaris = tbObat.getValueAt(row, 13).toString();
        String statusBaris = tbObat.getValueAt(row, 15).toString();

        if (idEpisodeBaris.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Kunjungan ini belum terkirim/tertaut ke episode Satu Sehat manapun, tidak ada yang perlu ditandai final.");
            return;
        }
        if (statusBaris.equals("finished")) {
            JOptionPane.showMessageDialog(null, "Kunjungan ini sudah ditandai final sebelumnya (menunggu ditutup/dikirim).");
            return;
        }
        if (statusBaris.equals("closed")) {
            JOptionPane.showMessageDialog(null, "Episode kunjungan ini sudah resmi ditutup di Satu Sehat.");
            return;
        }
        if (!statusBaris.equals("active")) {
            JOptionPane.showMessageDialog(null,
                "Baris ini bukan kunjungan terakhir/pointer aktif dari episode-nya (sudah digantikan kunjungan berikutnya).\n" +
                "Untuk menandai final, pilih kunjungan TERAKHIR yang masih berstatus \"active\".");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(null,
            "Tandai kunjungan No.Rawat " + noRawatBaris + " sebagai FINAL (koreksi manual)?\n" +
            "Episode ini akan ditandai selesai secara lokal - belum dikirim ke Satu Sehat,\n" +
            "masih perlu dikirim lagi (centang + Kirim) untuk benar-benar menutupnya di server.",
            "Konfirmasi Koreksi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        if (Sequel.queryu2tf(
                "update satu_sehat_episodeofcare_v2 set status='finished', tgl_akhir=curdate() " +
                "where no_rawat=? and id_episodeofcare=? and status='active'", 2,
                new String[]{noRawatBaris, idEpisodeBaris})) {
            tbObat.setValueAt("finished", row, 15);
            JOptionPane.showMessageDialog(null,
                "Berhasil ditandai final. Centang baris ini lagi lalu klik Kirim untuk menutupnya di Satu Sehat.");
        } else {
            JOptionPane.showMessageDialog(null, "Gagal menandai final - silakan coba lagi.");
        }
    }

    /**
     * Tampilkan seluruh riwayat kunjungan pasien untuk no_rujukan BPJS yang
     * sama dengan noRawat ini, berurutan kronologis - termasuk kunjungan
     * yang diagnosanya belum termapping ke tipe episode, supaya kelihatan
     * kalau ada perubahan diagnosa di tengah rangkaian rujukan yang sama.
     * Baris dengan diagnosa belum termapping ditandai merah muda; baris
     * yang diagnosa utamanya beda dari baris sebelumnya (dalam rujukan yang
     * sama) ditandai kuning.
     */
    private void tampilRiwayatRujukan(String noRawat) {
        String noKartu = "", noRujukan = "", namaPasien = "";
        try (PreparedStatement psSep = koneksi.prepareStatement(
                "select sep.no_kartu, sep.no_rujukan, pasien.nm_pasien " +
                "from bridging_sep sep " +
                "inner join reg_periksa rp on rp.no_rawat=sep.no_rawat " +
                "inner join pasien on pasien.no_rkm_medis=rp.no_rkm_medis " +
                "where sep.no_rawat=? and sep.no_kartu is not null and sep.no_kartu<>'' " +
                "and sep.no_rujukan is not null and sep.no_rujukan<>''")) {
            psSep.setString(1, noRawat);
            try (ResultSet rs = psSep.executeQuery()) {
                if (rs.next()) {
                    noKartu = rs.getString("no_kartu");
                    noRujukan = rs.getString("no_rujukan");
                    namaPasien = rs.getString("nm_pasien");
                }
            }
        } catch (Exception e) {
            System.out.println("Notif tampilRiwayatRujukan (SEP) : " + e);
        }

        if (noKartu.isEmpty() || noRujukan.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Kunjungan ini bukan pasien BPJS / tidak ada data rujukan.");
            return;
        }

        DefaultTableModel modelRiwayat = new DefaultTableModel(null, new Object[]{
                "Tgl.Registrasi", "No.Rawat", "Diagnosa Utama", "Kode Episode", "ID EpisodeOfCare"
            }) {
             @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select rp.no_rawat, rp.tgl_registrasi, " +
                "concat(ifnull(dpu.kd_penyakit,''),' - ',ifnull(pu.nm_penyakit,'(belum ada diagnosa)')) as diagnosa_utama, " +
                "(select map.kode_episode from diagnosa_pasien dp2 " +
                " inner join satu_sehat_mapping_diagnosa_episode map on map.kd_penyakit=dp2.kd_penyakit " +
                " where dp2.no_rawat=rp.no_rawat order by dp2.prioritas asc limit 1) as kode_episode, " +
                "ifnull(eoc.id_episodeofcare,'') as id_episodeofcare " +
                "from bridging_sep sep " +
                "inner join reg_periksa rp on rp.no_rawat=sep.no_rawat " +
                "left join diagnosa_pasien dpu on dpu.no_rawat=rp.no_rawat and dpu.prioritas=1 " +
                "left join penyakit pu on pu.kd_penyakit=dpu.kd_penyakit " +
                "left join satu_sehat_episodeofcare_v2 eoc on eoc.no_rawat=rp.no_rawat " +
                "where sep.no_kartu=? and sep.no_rujukan=? " +
                "order by rp.tgl_registrasi asc, rp.jam_reg asc")) {
            ps.setString(1, noKartu);
            ps.setString(2, noRujukan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kodeEpisodeBaris = rs.getString("kode_episode");
                    modelRiwayat.addRow(new Object[]{
                        rs.getString("tgl_registrasi"),
                        rs.getString("no_rawat"),
                        rs.getString("diagnosa_utama"),
                        kodeEpisodeBaris == null ? "" : kodeEpisodeBaris,
                        rs.getString("id_episodeofcare")
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Notif tampilRiwayatRujukan (riwayat) : " + e);
            JOptionPane.showMessageDialog(null, "Gagal mengambil riwayat rujukan: " + e.getMessage());
            return;
        }

        JTable tabelRiwayat = new JTable(modelRiwayat);
        tabelRiwayat.setPreferredScrollableViewportSize(new Dimension(650, Math.min(300, modelRiwayat.getRowCount()*22+22)));
        tabelRiwayat.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer(){
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
                java.awt.Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String kodeEpisodeBaris = table.getModel().getValueAt(row, 3).toString();
                String diagnosaBaris = table.getModel().getValueAt(row, 2).toString();
                if (kodeEpisodeBaris.isEmpty()) {
                    comp.setBackground(new java.awt.Color(255, 214, 214)); // merah muda - belum termapping
                } else if (row > 0 && !diagnosaBaris.equals(table.getModel().getValueAt(row-1, 2).toString())) {
                    comp.setBackground(new java.awt.Color(255, 247, 168)); // kuning - diagnosa berubah dari baris sebelumnya
                } else {
                    comp.setBackground(java.awt.Color.WHITE);
                }
                return comp;
            }
        });
        javax.swing.JScrollPane scrollRiwayat = new javax.swing.JScrollPane(tabelRiwayat);

        javax.swing.JPanel panelRiwayat = new javax.swing.JPanel(new java.awt.BorderLayout(0,8));
        panelRiwayat.add(new javax.swing.JLabel(
            "<html>Riwayat rujukan pasien <b>" + namaPasien + "</b> - No.Rujukan: " + noRujukan +
            " (" + modelRiwayat.getRowCount() + " kunjungan)<br>" +
            "<font color='#AA0000'>Merah</font> = diagnosa belum termapping ke tipe episode. " +
            "<font color='#AA8800'>Kuning</font> = diagnosa berubah dari kunjungan sebelumnya.</html>"),
            java.awt.BorderLayout.NORTH);
        panelRiwayat.add(scrollRiwayat, java.awt.BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panelRiwayat, "Riwayat Rujukan Pasien", JOptionPane.PLAIN_MESSAGE);
    }

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimEpisodeOfCare dialog = new SatuSehatKirimEpisodeOfCare(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify
    private widget.Button BtnAll;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnPrint;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ScrollPane Scroll;
    private widget.ScrollPane ScrollPane1;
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
    private javax.swing.JMenuItem ppPilihBelumDikirim;
    private javax.swing.JMenuItem ppPilihSemua;
    private javax.swing.JMenuItem ppRiwayatRujukan;
    private javax.swing.JMenuItem ppTandaiFinal;
    private widget.Table tbObat;
    // End of variables declaration
    
    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp as ktp_pasien,pegawai.no_ktp as ktp_dokter,pegawai.nama as nm_dokter,"+
                   "ref.kode as kode_episode,ref.system_url,ref.display as display_episode,"+
                   "DATE_FORMAT(reg_periksa.tgl_registrasi,'%Y-%m-%d') as tgl_mulai,"+
                   "ifnull(satu_sehat_condition.id_condition,'') as id_condition,"+
                   "ifnull(eoc.id_episodeofcare,'') as id_episodeofcare,"+ // ✅ Alias untuk tabel baru
                   "ifnull(eoc.status,'') as status_episode,"+
                   "ifnull(sep.no_rujukan,'') as no_rujukan,"+
                   "reg_periksa.stts "+
                   "from reg_periksa "+
                   "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join diagnosa_pasien on diagnosa_pasien.no_rawat=reg_periksa.no_rawat "+
                   "inner join satu_sehat_mapping_diagnosa_episode map on map.kd_penyakit=diagnosa_pasien.kd_penyakit "+
                   "inner join satu_sehat_ref_episodeofcare_type ref on map.kode_episode=ref.kode "+
                   "left join satu_sehat_condition on satu_sehat_condition.no_rawat=diagnosa_pasien.no_rawat "+
                   "and satu_sehat_condition.kd_penyakit=diagnosa_pasien.kd_penyakit "+
                   "left join satu_sehat_episodeofcare_v2 eoc on eoc.no_rawat=reg_periksa.no_rawat "+ // ✅ Ganti ke tabel baru
                   "and eoc.tipe=ref.kode "+ // ✅ Join dengan tipe
                   "left join bridging_sep sep on sep.no_rawat=reg_periksa.no_rawat "+ // penanda no rujukan BPJS
                   "where reg_periksa.tgl_registrasi between ? and ? "+
                   (TCari.getText().equals("")?"":"and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "+
                   "pasien.nm_pasien like ? or pasien.no_ktp like ? or ref.kode like ? or ref.display like ?)")+
                   " group by reg_periksa.no_rawat,ref.kode "+
                   " order by reg_periksa.no_rkm_medis,ref.kode,reg_periksa.tgl_registrasi,reg_periksa.jam_reg");
            try {
                ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                if(!TCari.getText().equals("")){
                    ps.setString(3, "%"+TCari.getText()+"%");
                    ps.setString(4, "%"+TCari.getText()+"%");
                    ps.setString(5, "%"+TCari.getText()+"%");
                    ps.setString(6, "%"+TCari.getText()+"%");
                    ps.setString(7, "%"+TCari.getText()+"%");
                    ps.setString(8, "%"+TCari.getText()+"%");
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        false,                              // 0 - Checkbox
                        rs.getString("tgl_registrasi"),     // 1 - Tanggal
                        rs.getString("no_rawat"),           // 2 - No Rawat
                        rs.getString("no_rkm_medis"),       // 3 - No RM
                        rs.getString("nm_pasien"),          // 4 - Nama Pasien
                        rs.getString("ktp_pasien"),         // 5 - NIK Pasien
                        rs.getString("ktp_dokter"),         // 6 - NIK Dokter
                        rs.getString("nm_dokter"),          // 7 - Nama Dokter
                        rs.getString("kode_episode"),       // 8 - Kode Episode
                        rs.getString("system_url"),         // 9 - System URL
                        rs.getString("display_episode"),    // 10 - Display Episode
                        rs.getString("tgl_mulai"),          // 11 - Tanggal Mulai
                        rs.getString("id_condition"),       // 12 - ID Condition
                        rs.getString("id_episodeofcare"),   // 13 - ID EpisodeOfCare
                        rs.getString("stts"),               // 14 - Status
                        rs.getString("status_episode"),     // 15 - Status Episode (active/finished/linked/closed)
                        rs.getString("no_rujukan")           // 16 - No.Rujukan BPJS (penanda kelompok episode)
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

    public void isCek(){
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_careplan());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_careplan());
    }
    
    public JTable getTable(){
        return tbObat;
    }
}
