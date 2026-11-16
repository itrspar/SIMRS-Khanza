/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */


package permintaan;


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
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import java.text.SimpleDateFormat;
import kepegawaian.DlgCariPetugas;
import laporan.DlgBerkasRawat;


/**
 * 
 * @author windiartohugroho
 */
public final class SuratPermintaanPenitipanBarang extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;
    private DlgCariPetugas petugas=new DlgCariPetugas(null,false);
    private String finger="",lokasifilepenitipan="",lokasifilepengembalian="",bln_angka="", bln_romawi="";
    
    public SuratPermintaanPenitipanBarang(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);
        
        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Permintaan","No.Rawat","No.R.M.","Nama Pasien","Umur","J.K.","Tgl.Lahir","Tanggal",
            "Nama Penitip","Nomor KTP Penitip","Tempat Lahir Penitip","Tgl.Lahir Penitip","J.K. Penitip","Alamat Penitip","Hubungan Penitip","Nomor Telp/HP Penitip",
            "Nama Saksi Penitip","Nomor KTP S.P","Tempat Lahir S.P","Tgl.Lahir S.P","J.K. S.P","Alamat S.P","Hubungan S.P","Nomor Telp/HP S.P",
            "Nama Barang","Tgl.Titip","Jml Titip","Kondis Dititip","Lokasi Penitipan","Keterangan","Tgl.Kembali","Jml Kembali","Kondisi Kembali",
            "Nama Penerima Kembali","Nomor KTP P.K","Tempat Lahir P.K","Tgl.Lahir P.K","J.K. P.K","Alamat P.K","Hubungan P.K","Nomor Telp/HP P.K",
            "Nama Saksi Kembali","Nomor KTP S.K","Tempat Lahir S.K","Tgl.Lahir S.K","J.K. S.K","Alamat S.K","Hubungan S.K","Nomor Telp/HP S.K",            
            "NIP Penerima","Nama Petugas Penerima","NIP Penyerahan","Nama Petugas Penyerahan","Status"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 54; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(105);
            }else if(i==2){
                column.setPreferredWidth(70);
            }else if(i==3){
                column.setPreferredWidth(150);
            }else if(i==4){
                column.setPreferredWidth(45);
            }else if(i==5){
                column.setPreferredWidth(25);
            }else if(i==6){
                column.setPreferredWidth(65);
            }else if(i==7){
                column.setPreferredWidth(65);
            }else if(i==8){
                column.setPreferredWidth(150);
            }else if(i==9){
                column.setPreferredWidth(100);
            }else if(i==10){
                column.setPreferredWidth(70);
            }else if(i==11){
                column.setPreferredWidth(60);
            }else if(i==12){
                column.setPreferredWidth(45);
            }else if(i==13){
                column.setPreferredWidth(100);
            }else if(i==14){
                column.setPreferredWidth(100);
            }else if(i==15){
                column.setPreferredWidth(150);
            }else if(i==16){
                column.setPreferredWidth(80);
            }else if(i==17){
                column.setPreferredWidth(150);
            }else if(i==18){
                column.setPreferredWidth(105);
            }else if(i==19){
                column.setPreferredWidth(70);
            }else if(i==20){
                column.setPreferredWidth(150);
            }else if(i==21){
                column.setPreferredWidth(45);
            }else if(i==22){
                column.setPreferredWidth(25);
            }else if(i==23){
                column.setPreferredWidth(65);
            }else if(i==24){
                column.setPreferredWidth(65);
            }else if(i==25){
                column.setPreferredWidth(150);
            }else if(i==26){
                column.setPreferredWidth(100);
            }else if(i==27){
                column.setPreferredWidth(70);
            }else if(i==28){
                column.setPreferredWidth(105);
            }else if(i==29){
                column.setPreferredWidth(70);
            }else if(i==30){
                column.setPreferredWidth(150);
            }else if(i==31){
                column.setPreferredWidth(45);
            }else if(i==32){
                column.setPreferredWidth(25);
            }else if(i==33){
                column.setPreferredWidth(65);
            }else if(i==34){
                column.setPreferredWidth(65);
            }else if(i==35){
                column.setPreferredWidth(150);
            }else if(i==36){
                column.setPreferredWidth(100);
            }else if(i==37){
                column.setPreferredWidth(70);
            }else if(i==38){
                column.setPreferredWidth(105);
            }else if(i==39){
                column.setPreferredWidth(70);
            }else if(i==40){
                column.setPreferredWidth(150);
            }else if(i==41){
                column.setPreferredWidth(45);
            }else if(i==42){
                column.setPreferredWidth(25);
            }else if(i==43){
                column.setPreferredWidth(65);
            }else if(i==44){
                column.setPreferredWidth(65);
            }else if(i==45){
                column.setPreferredWidth(150);
            }else if(i==46){
                column.setPreferredWidth(100);
            }else if(i==47){
                column.setPreferredWidth(70);
            }else if(i==48){
                column.setPreferredWidth(105);
            }else if(i==49){
                column.setPreferredWidth(70);
            }else if(i==50){
                column.setPreferredWidth(150);
            }else if(i==51){
                column.setPreferredWidth(45);
            }else if(i==52){
                column.setPreferredWidth(25);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        
        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));    
        NIPPenerima.setDocument(new batasInput((byte)20).getKata(NIPPenerima));  
        NoSurat.setDocument(new batasInput((byte)29).getKata(NoSurat));
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
        NamaTitip.setDocument(new batasInput((byte)50).getKata(NamaTitip));
        NoKTPTitip.setDocument(new batasInput((byte)16).getKata(NoKTPTitip));
        AlamatTitip.setDocument(new batasInput((int)150).getKata(AlamatTitip));  
        TempatLahirTitip.setDocument(new batasInput((byte)25).getKata(TempatLahirTitip));  
        NoTelpTitip.setDocument(new batasInput((byte)30).getKata(NoTelpTitip)); 
        NamaSaksiTitip.setDocument(new batasInput((byte)50).getKata(NamaTitip));
        NoKTPSaksiTitip.setDocument(new batasInput((byte)16).getKata(NoKTPTitip));
        AlamatSaksiTitip.setDocument(new batasInput((int)150).getKata(AlamatTitip));  
        TempatLahirSaksiTitip.setDocument(new batasInput((byte)25).getKata(TempatLahirTitip));  
        NoTelpSaksiTitip.setDocument(new batasInput((byte)30).getKata(NoTelpTitip)); 
        NamaKembali.setDocument(new batasInput((byte)50).getKata(NamaTitip));
        NoKTPKembali.setDocument(new batasInput((byte)16).getKata(NoKTPTitip));
        AlamatKembali.setDocument(new batasInput((int)150).getKata(AlamatTitip));  
        TempatLahirKembali.setDocument(new batasInput((byte)25).getKata(TempatLahirTitip));  
        NoTelpKembali.setDocument(new batasInput((byte)30).getKata(NoTelpTitip)); 
        NamaSaksiKembali.setDocument(new batasInput((byte)50).getKata(NamaTitip));
        NoKTPSaksiKembali.setDocument(new batasInput((byte)16).getKata(NoKTPTitip));
        AlamatSaksiKembali.setDocument(new batasInput((int)150).getKata(AlamatTitip));  
        TempatLahirSaksiKembali.setDocument(new batasInput((byte)25).getKata(TempatLahirTitip));  
        NoTelpSaksiKembali.setDocument(new batasInput((byte)30).getKata(NoTelpTitip)); 
        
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
        
        petugas.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if (petugas.getTable().getSelectedRow() != -1) {  
                    String status = Status.getSelectedItem().toString(); // Ambil status dari ComboBox
                    if (status.equals("Penitipan")) {
                        // Jika status Penitipan, isi NIPPenerima & NamaPetugasTerima
                        NIPPenerima.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 0).toString());
                        NamaPetugasTerima.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 1).toString());
                        NIPPenerima.requestFocus();
                    } else if (status.equals("Pengembalian")) {
                        // Jika status Pengembalian, isi NIPPenyerahan & NamaPetugasSerah
                        NIPPenyerahan.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 0).toString());
                        NamaPetugasSerah.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 1).toString());
                        NIPPenyerahan.requestFocus();
                    }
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
        
        ChkInput.setSelected(false);
        isForm();
        
        ChkAccor.setSelected(false);
        isPhoto();
        
        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML2.setEditable(true);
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
        Document doc = kit.createDefaultDocument();
        LoadHTML2.setDocument(doc);
    }
    
    
    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        JK = new widget.TextBox();
        Umur = new widget.TextBox();
        jScrollPane1 = new javax.swing.JScrollPane();
        textArea1 = new widget.TextArea();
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
        BtnAll = new widget.Button();
        BtnKeluar = new widget.Button();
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
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        scrollPane1 = new widget.ScrollPane();
        FormInput = new widget.PanelBiasa();
        jLabel4 = new widget.Label();
        TNoRw = new widget.TextBox();
        TPasien = new widget.TextBox();
        TNoRM = new widget.TextBox();
        jLabel8 = new widget.Label();
        NamaTitip = new widget.TextBox();
        jLabel9 = new widget.Label();
        JKTitip = new widget.ComboBox();
        jLabel10 = new widget.Label();
        jLabel11 = new widget.Label();
        AlamatTitip = new widget.TextBox();
        jLabel17 = new widget.Label();
        LahirPasien = new widget.TextBox();
        jLabel18 = new widget.Label();
        NIPPenerima = new widget.TextBox();
        NamaPetugasTerima = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel16 = new widget.Label();
        TglLahirTitip = new widget.Tanggal();
        jLabel44 = new widget.Label();
        TempatLahirTitip = new widget.TextBox();
        Tanggal = new widget.Tanggal();
        jLabel14 = new widget.Label();
        jLabel3 = new widget.Label();
        NoSurat = new widget.TextBox();
        jLabel15 = new widget.Label();
        NoKTPTitip = new widget.TextBox();
        NoTelpTitip = new widget.TextBox();
        jLabel20 = new widget.Label();
        TglTitip = new widget.Tanggal();
        jLabel45 = new widget.Label();
        jLabel23 = new widget.Label();
        NmBarang = new widget.TextBox();
        jLabel25 = new widget.Label();
        jLabel28 = new widget.Label();
        JmlTitip = new widget.TextBox();
        scrollPane8 = new widget.ScrollPane();
        KondisiDititip = new widget.TextArea();
        TglKembali = new widget.Tanggal();
        jLabel48 = new widget.Label();
        jLabel30 = new widget.Label();
        scrollPane9 = new widget.ScrollPane();
        KondisiKembali = new widget.TextArea();
        jLabel31 = new widget.Label();
        JmlKembali = new widget.TextBox();
        Lokasi = new widget.TextBox();
        jLabel24 = new widget.Label();
        jLabel12 = new widget.Label();
        NamaKembali = new widget.TextBox();
        jLabel13 = new widget.Label();
        JKKembali = new widget.ComboBox();
        jLabel41 = new widget.Label();
        jLabel42 = new widget.Label();
        HubunganKembali = new widget.ComboBox();
        AlamatKembali = new widget.TextBox();
        TglLahirKembali = new widget.Tanggal();
        jLabel51 = new widget.Label();
        TempatLahirKembali = new widget.TextBox();
        jLabel43 = new widget.Label();
        NoKTPKembali = new widget.TextBox();
        NoTelpKembali = new widget.TextBox();
        jLabel52 = new widget.Label();
        jLabel53 = new widget.Label();
        jLabel54 = new widget.Label();
        jLabel55 = new widget.Label();
        NamaSaksiTitip = new widget.TextBox();
        jLabel56 = new widget.Label();
        JKSaksiTitip = new widget.ComboBox();
        jLabel57 = new widget.Label();
        jLabel58 = new widget.Label();
        HubunganSaksiTitip = new widget.ComboBox();
        AlamatSaksiTitip = new widget.TextBox();
        TglLahirSaksiTitip = new widget.Tanggal();
        jLabel59 = new widget.Label();
        TempatLahirSaksiTitip = new widget.TextBox();
        jLabel60 = new widget.Label();
        NoTelpSaksiTitip = new widget.TextBox();
        jLabel61 = new widget.Label();
        jLabel62 = new widget.Label();
        jLabel63 = new widget.Label();
        NamaSaksiKembali = new widget.TextBox();
        jLabel64 = new widget.Label();
        JKSaksiKembali = new widget.ComboBox();
        jLabel65 = new widget.Label();
        jLabel66 = new widget.Label();
        HubunganSaksiKembali = new widget.ComboBox();
        AlamatSaksiKembali = new widget.TextBox();
        TglLahirSaksiKembali = new widget.Tanggal();
        jLabel67 = new widget.Label();
        TempatLahirSaksiKembali = new widget.TextBox();
        jLabel68 = new widget.Label();
        NoKTPSaksiKembali = new widget.TextBox();
        NoTelpSaksiKembali = new widget.TextBox();
        jLabel69 = new widget.Label();
        jLabel70 = new widget.Label();
        jLabel71 = new widget.Label();
        Status = new widget.ComboBox();
        jLabel72 = new widget.Label();
        Keterangan = new widget.TextBox();
        jLabel22 = new widget.Label();
        NIPPenyerahan = new widget.TextBox();
        NamaPetugasSerah = new widget.TextBox();
        btnPetugas1 = new widget.Button();
        berkasdigital = new widget.Button();
        ambildata = new javax.swing.JCheckBox();
        ambildata1 = new javax.swing.JCheckBox();
        NoKTPSaksiTitip = new widget.TextBox();
        Hubungan = new widget.ComboBox();
        PanelAccor = new widget.PanelBiasa();
        ChkAccor = new widget.CekBox();
        FormPhoto = new widget.PanelBiasa();
        FormPass3 = new widget.PanelBiasa();
        BtnRefreshPhotoPenitipan = new widget.Button();
        BtnRefreshPhotoPengembalian = new widget.Button();
        BtnPrint1 = new widget.Button();
        Scroll5 = new widget.ScrollPane();
        LoadHTML2 = new widget.editorpane();

        JK.setHighlighter(null);
        JK.setName("JK"); // NOI18N

        Umur.setHighlighter(null);
        Umur.setName("Umur"); // NOI18N

        jScrollPane1.setName("jScrollPane1"); // NOI18N

        textArea1.setColumns(20);
        textArea1.setRows(5);
        textArea1.setName("textArea1"); // NOI18N
        jScrollPane1.setViewportView(textArea1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Surat Permintaan Penitipan Barang ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(452, 200));

        tbObat.setAutoCreateRowSorter(true);
        tbObat.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbObat.setName("tbObat"); // NOI18N
        tbObat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbObatMouseClicked(evt);
            }
        });
        tbObat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbObatKeyReleased(evt);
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

        jLabel19.setText("Tgl. Surat :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(67, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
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
        jLabel7.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass9.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 350));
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

        scrollPane1.setName("scrollPane1"); // NOI18N
        scrollPane1.setPreferredSize(new java.awt.Dimension(900, 310));

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(978, 680));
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
        TPasien.setBounds(325, 10, 255, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        TNoRM.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRMKeyPressed(evt);
            }
        });
        FormInput.add(TNoRM);
        TNoRM.setBounds(212, 10, 111, 23);

        jLabel8.setText("Hubungan :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(0, 100, 100, 23);

        NamaTitip.setName("NamaTitip"); // NOI18N
        NamaTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaTitipKeyPressed(evt);
            }
        });
        FormInput.add(NamaTitip);
        NamaTitip.setBounds(320, 100, 260, 23);

        jLabel9.setText("Jenis Kelamin :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(20, 130, 80, 23);

        JKTitip.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Laki-laki", "Perempuan" }));
        JKTitip.setName("JKTitip"); // NOI18N
        JKTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JKTitipKeyPressed(evt);
            }
        });
        FormInput.add(JKTitip);
        JKTitip.setBounds(100, 130, 110, 23);

        jLabel10.setText("Nama :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(220, 100, 100, 23);

        jLabel11.setText("Alamat :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(590, 130, 55, 23);

        AlamatTitip.setName("AlamatTitip"); // NOI18N
        AlamatTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlamatTitipKeyPressed(evt);
            }
        });
        FormInput.add(AlamatTitip);
        AlamatTitip.setBounds(650, 130, 640, 23);

        jLabel17.setText("Tgl.Lahir :");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(584, 10, 60, 23);

        LahirPasien.setHighlighter(null);
        LahirPasien.setName("LahirPasien"); // NOI18N
        FormInput.add(LahirPasien);
        LahirPasien.setBounds(648, 10, 85, 23);

        jLabel18.setText("Petugas Penerima:");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(10, 40, 90, 23);

        NIPPenerima.setEditable(false);
        NIPPenerima.setHighlighter(null);
        NIPPenerima.setName("NIPPenerima"); // NOI18N
        FormInput.add(NIPPenerima);
        NIPPenerima.setBounds(110, 40, 100, 23);

        NamaPetugasTerima.setEditable(false);
        NamaPetugasTerima.setName("NamaPetugasTerima"); // NOI18N
        FormInput.add(NamaPetugasTerima);
        NamaPetugasTerima.setBounds(210, 40, 157, 23);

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
        btnPetugas.setBounds(370, 40, 28, 23);

        jLabel16.setText("Tanggal :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(740, 10, 70, 23);

        TglLahirTitip.setForeground(new java.awt.Color(50, 70, 50));
        TglLahirTitip.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
        TglLahirTitip.setDisplayFormat("dd-MM-yyyy");
        TglLahirTitip.setName("TglLahirTitip"); // NOI18N
        TglLahirTitip.setOpaque(false);
        TglLahirTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TglLahirTitipKeyPressed(evt);
            }
        });
        FormInput.add(TglLahirTitip);
        TglLahirTitip.setBounds(860, 100, 90, 23);

        jLabel44.setText("Tempat/Tanggal Lahir :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(590, 100, 120, 23);

        TempatLahirTitip.setName("TempatLahirTitip"); // NOI18N
        TempatLahirTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TempatLahirTitipKeyPressed(evt);
            }
        });
        FormInput.add(TempatLahirTitip);
        TempatLahirTitip.setBounds(710, 100, 140, 23);

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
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
        Tanggal.setBounds(820, 10, 90, 23);

        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel14.setText("Barang Yang Dititipkan   :");
        jLabel14.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(10, 250, 150, 23);

        jLabel3.setText("No. Permintaan :");
        jLabel3.setName("jLabel3"); // NOI18N
        FormInput.add(jLabel3);
        jLabel3.setBounds(930, 10, 90, 23);

        NoSurat.setHighlighter(null);
        NoSurat.setName("NoSurat"); // NOI18N
        NoSurat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoSuratKeyPressed(evt);
            }
        });
        FormInput.add(NoSurat);
        NoSurat.setBounds(1020, 10, 270, 23);

        jLabel15.setText("Nomor KTP :");
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(950, 100, 100, 23);

        NoKTPTitip.setName("NoKTPTitip"); // NOI18N
        NoKTPTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoKTPTitipKeyPressed(evt);
            }
        });
        FormInput.add(NoKTPTitip);
        NoKTPTitip.setBounds(1050, 100, 240, 23);

        NoTelpTitip.setName("NoTelpTitip"); // NOI18N
        NoTelpTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoTelpTitipKeyPressed(evt);
            }
        });
        FormInput.add(NoTelpTitip);
        NoTelpTitip.setBounds(350, 130, 230, 23);

        jLabel20.setText("Nomor Telp/Nomor HP :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(210, 130, 140, 23);

        TglTitip.setForeground(new java.awt.Color(50, 70, 50));
        TglTitip.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
        TglTitip.setDisplayFormat("dd-MM-yyyy");
        TglTitip.setName("TglTitip"); // NOI18N
        TglTitip.setOpaque(false);
        TglTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TglTitipKeyPressed(evt);
            }
        });
        FormInput.add(TglTitip);
        TglTitip.setBounds(260, 300, 90, 23);

        jLabel45.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel45.setText("Tanggal Dititipkan :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(160, 300, 120, 30);

        jLabel23.setText("Nama barang :");
        jLabel23.setName("jLabel23"); // NOI18N
        FormInput.add(jLabel23);
        jLabel23.setBounds(50, 270, 100, 23);

        NmBarang.setName("NmBarang"); // NOI18N
        NmBarang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NmBarangKeyPressed(evt);
            }
        });
        FormInput.add(NmBarang);
        NmBarang.setBounds(160, 270, 750, 23);

        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel25.setText("Kondisi Barang Ketika Dititipkan :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(160, 330, 180, 23);

        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel28.setText("Jumlah saat dititipkan :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(370, 300, 130, 23);

        JmlTitip.setName("JmlTitip"); // NOI18N
        JmlTitip.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JmlTitipActionPerformed(evt);
            }
        });
        JmlTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JmlTitipKeyPressed(evt);
            }
        });
        FormInput.add(JmlTitip);
        JmlTitip.setBounds(490, 300, 150, 23);

        scrollPane8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        scrollPane8.setName("scrollPane8"); // NOI18N
        scrollPane8.setPreferredSize(new java.awt.Dimension(174, 100));

        KondisiDititip.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        KondisiDititip.setColumns(20);
        KondisiDititip.setRows(5);
        KondisiDititip.setName("KondisiDititip"); // NOI18N
        KondisiDititip.setPreferredSize(new java.awt.Dimension(162, 150));
        KondisiDititip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KondisiDititipKeyPressed(evt);
            }
        });
        scrollPane8.setViewportView(KondisiDititip);

        FormInput.add(scrollPane8);
        scrollPane8.setBounds(160, 360, 360, 60);

        TglKembali.setForeground(new java.awt.Color(50, 70, 50));
        TglKembali.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
        TglKembali.setDisplayFormat("dd-MM-yyyy");
        TglKembali.setName("TglKembali"); // NOI18N
        TglKembali.setOpaque(false);
        TglKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TglKembaliKeyPressed(evt);
            }
        });
        FormInput.add(TglKembali);
        TglKembali.setBounds(830, 300, 90, 23);

        jLabel48.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel48.setText("Tanggal Diserahkan Kembali :");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(680, 300, 150, 30);

        jLabel30.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel30.setText("Kondisi Barang Ketika Diserahkan Kembali :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(680, 330, 210, 23);

        scrollPane9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        scrollPane9.setName("scrollPane9"); // NOI18N
        scrollPane9.setPreferredSize(new java.awt.Dimension(174, 100));

        KondisiKembali.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        KondisiKembali.setColumns(20);
        KondisiKembali.setRows(5);
        KondisiKembali.setName("KondisiKembali"); // NOI18N
        KondisiKembali.setPreferredSize(new java.awt.Dimension(162, 150));
        KondisiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KondisiKembaliKeyPressed(evt);
            }
        });
        scrollPane9.setViewportView(KondisiKembali);

        FormInput.add(scrollPane9);
        scrollPane9.setBounds(680, 360, 360, 60);

        jLabel31.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel31.setText("Jumlah Ketika Diserahkan Kembali :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(930, 300, 180, 23);

        JmlKembali.setName("JmlKembali"); // NOI18N
        JmlKembali.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                JmlKembaliActionPerformed(evt);
            }
        });
        JmlKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JmlKembaliKeyPressed(evt);
            }
        });
        FormInput.add(JmlKembali);
        JmlKembali.setBounds(1100, 300, 190, 23);

        Lokasi.setName("Lokasi"); // NOI18N
        Lokasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                LokasiKeyPressed(evt);
            }
        });
        FormInput.add(Lokasi);
        Lokasi.setBounds(340, 430, 580, 23);

        jLabel24.setText("Lokasi Penyimpanan Barang :");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(160, 430, 170, 23);

        jLabel12.setText("Hubungan :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(20, 530, 70, 23);

        NamaKembali.setName("NamaKembali"); // NOI18N
        NamaKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaKembaliKeyPressed(evt);
            }
        });
        FormInput.add(NamaKembali);
        NamaKembali.setBounds(310, 530, 260, 23);

        jLabel13.setText("Jenis Kelamin :");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(10, 560, 80, 23);

        JKKembali.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Laki-laki", "Perempuan" }));
        JKKembali.setName("JKKembali"); // NOI18N
        JKKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JKKembaliKeyPressed(evt);
            }
        });
        FormInput.add(JKKembali);
        JKKembali.setBounds(90, 560, 110, 23);

        jLabel41.setText("Nama :");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(210, 530, 100, 23);

        jLabel42.setText("Alamat :");
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(570, 560, 55, 23);

        HubunganKembali.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Suami", "Istri", "Anak", "Ayah", "Ibu", "Saudara", "Keponakan", "Diri Sendiri", "Lain-lain" }));
        HubunganKembali.setName("HubunganKembali"); // NOI18N
        HubunganKembali.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                HubunganKembaliItemStateChanged(evt);
            }
        });
        HubunganKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HubunganKembaliKeyPressed(evt);
            }
        });
        FormInput.add(HubunganKembali);
        HubunganKembali.setBounds(90, 530, 110, 23);

        AlamatKembali.setName("AlamatKembali"); // NOI18N
        AlamatKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlamatKembaliKeyPressed(evt);
            }
        });
        FormInput.add(AlamatKembali);
        AlamatKembali.setBounds(630, 560, 650, 23);

        TglLahirKembali.setForeground(new java.awt.Color(50, 70, 50));
        TglLahirKembali.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
        TglLahirKembali.setDisplayFormat("dd-MM-yyyy");
        TglLahirKembali.setName("TglLahirKembali"); // NOI18N
        TglLahirKembali.setOpaque(false);
        TglLahirKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TglLahirKembaliKeyPressed(evt);
            }
        });
        FormInput.add(TglLahirKembali);
        TglLahirKembali.setBounds(850, 530, 90, 23);

        jLabel51.setText("Tempat/Tanggal Lahir :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(580, 530, 120, 23);

        TempatLahirKembali.setName("TempatLahirKembali"); // NOI18N
        TempatLahirKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TempatLahirKembaliKeyPressed(evt);
            }
        });
        FormInput.add(TempatLahirKembali);
        TempatLahirKembali.setBounds(700, 530, 140, 23);

        jLabel43.setText("Nomor KTP :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(940, 530, 100, 23);

        NoKTPKembali.setName("NoKTPKembali"); // NOI18N
        NoKTPKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoKTPKembaliKeyPressed(evt);
            }
        });
        FormInput.add(NoKTPKembali);
        NoKTPKembali.setBounds(1040, 530, 240, 23);

        NoTelpKembali.setName("NoTelpKembali"); // NOI18N
        NoTelpKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoTelpKembaliKeyPressed(evt);
            }
        });
        FormInput.add(NoTelpKembali);
        NoTelpKembali.setBounds(340, 560, 230, 23);

        jLabel52.setText("Nomor Telp/Nomor HP :");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(200, 560, 140, 23);

        jLabel53.setText("Pasien atau Keluarga yang menerima kembali barang yang dititipkan :");
        jLabel53.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(10, 500, 400, 23);

        jLabel54.setText("Pasien atau Keluarga yang menitipkan barang :");
        jLabel54.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(0, 70, 280, 23);

        jLabel55.setText("Hubungan :");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(0, 190, 100, 23);

        NamaSaksiTitip.setName("NamaSaksiTitip"); // NOI18N
        NamaSaksiTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaSaksiTitipKeyPressed(evt);
            }
        });
        FormInput.add(NamaSaksiTitip);
        NamaSaksiTitip.setBounds(320, 190, 260, 23);

        jLabel56.setText("Jenis Kelamin :");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(20, 220, 80, 23);

        JKSaksiTitip.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Laki-laki", "Perempuan" }));
        JKSaksiTitip.setName("JKSaksiTitip"); // NOI18N
        JKSaksiTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JKSaksiTitipKeyPressed(evt);
            }
        });
        FormInput.add(JKSaksiTitip);
        JKSaksiTitip.setBounds(100, 220, 110, 23);

        jLabel57.setText("Nama :");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(220, 190, 100, 23);

        jLabel58.setText("Alamat :");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(590, 220, 55, 23);

        HubunganSaksiTitip.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Suami", "Istri", "Anak", "Ayah", "Ibu", "Saudara", "Keponakan", "Diri Sendiri", "Lain-lain" }));
        HubunganSaksiTitip.setName("HubunganSaksiTitip"); // NOI18N
        HubunganSaksiTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HubunganSaksiTitipKeyPressed(evt);
            }
        });
        FormInput.add(HubunganSaksiTitip);
        HubunganSaksiTitip.setBounds(100, 190, 110, 23);

        AlamatSaksiTitip.setName("AlamatSaksiTitip"); // NOI18N
        AlamatSaksiTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlamatSaksiTitipKeyPressed(evt);
            }
        });
        FormInput.add(AlamatSaksiTitip);
        AlamatSaksiTitip.setBounds(650, 220, 640, 23);

        TglLahirSaksiTitip.setForeground(new java.awt.Color(50, 70, 50));
        TglLahirSaksiTitip.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
        TglLahirSaksiTitip.setDisplayFormat("dd-MM-yyyy");
        TglLahirSaksiTitip.setName("TglLahirSaksiTitip"); // NOI18N
        TglLahirSaksiTitip.setOpaque(false);
        TglLahirSaksiTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TglLahirSaksiTitipKeyPressed(evt);
            }
        });
        FormInput.add(TglLahirSaksiTitip);
        TglLahirSaksiTitip.setBounds(860, 190, 90, 23);

        jLabel59.setText("Tempat/Tanggal Lahir :");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(590, 190, 120, 23);

        TempatLahirSaksiTitip.setName("TempatLahirSaksiTitip"); // NOI18N
        TempatLahirSaksiTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TempatLahirSaksiTitipKeyPressed(evt);
            }
        });
        FormInput.add(TempatLahirSaksiTitip);
        TempatLahirSaksiTitip.setBounds(710, 190, 140, 23);

        jLabel60.setText("Nomor KTP :");
        jLabel60.setName("jLabel60"); // NOI18N
        FormInput.add(jLabel60);
        jLabel60.setBounds(950, 190, 100, 23);

        NoTelpSaksiTitip.setName("NoTelpSaksiTitip"); // NOI18N
        NoTelpSaksiTitip.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoTelpSaksiTitipKeyPressed(evt);
            }
        });
        FormInput.add(NoTelpSaksiTitip);
        NoTelpSaksiTitip.setBounds(350, 220, 230, 23);

        jLabel61.setText("Nomor Telp/Nomor HP :");
        jLabel61.setName("jLabel61"); // NOI18N
        FormInput.add(jLabel61);
        jLabel61.setBounds(210, 220, 140, 23);

        jLabel62.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel62.setText("Saksi saat penitipan barang :");
        jLabel62.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel62.setName("jLabel62"); // NOI18N
        FormInput.add(jLabel62);
        jLabel62.setBounds(10, 160, 280, 23);

        jLabel63.setText("Hubungan :");
        jLabel63.setName("jLabel63"); // NOI18N
        FormInput.add(jLabel63);
        jLabel63.setBounds(30, 620, 70, 23);

        NamaSaksiKembali.setName("NamaSaksiKembali"); // NOI18N
        NamaSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(NamaSaksiKembali);
        NamaSaksiKembali.setBounds(320, 620, 260, 23);

        jLabel64.setText("Jenis Kelamin :");
        jLabel64.setName("jLabel64"); // NOI18N
        FormInput.add(jLabel64);
        jLabel64.setBounds(20, 650, 80, 23);

        JKSaksiKembali.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Laki-laki", "Perempuan" }));
        JKSaksiKembali.setName("JKSaksiKembali"); // NOI18N
        JKSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JKSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(JKSaksiKembali);
        JKSaksiKembali.setBounds(100, 650, 110, 23);

        jLabel65.setText("Nama :");
        jLabel65.setName("jLabel65"); // NOI18N
        FormInput.add(jLabel65);
        jLabel65.setBounds(220, 620, 100, 23);

        jLabel66.setText("Alamat :");
        jLabel66.setName("jLabel66"); // NOI18N
        FormInput.add(jLabel66);
        jLabel66.setBounds(580, 650, 55, 23);

        HubunganSaksiKembali.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Suami", "Istri", "Anak", "Ayah", "Ibu", "Saudara", "Keponakan", "Diri Sendiri", "Lain-lain" }));
        HubunganSaksiKembali.setName("HubunganSaksiKembali"); // NOI18N
        HubunganSaksiKembali.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                HubunganSaksiKembaliItemStateChanged(evt);
            }
        });
        HubunganSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HubunganSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(HubunganSaksiKembali);
        HubunganSaksiKembali.setBounds(100, 620, 110, 23);

        AlamatSaksiKembali.setName("AlamatSaksiKembali"); // NOI18N
        AlamatSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlamatSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(AlamatSaksiKembali);
        AlamatSaksiKembali.setBounds(640, 650, 640, 23);

        TglLahirSaksiKembali.setForeground(new java.awt.Color(50, 70, 50));
        TglLahirSaksiKembali.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-03-2025" }));
        TglLahirSaksiKembali.setDisplayFormat("dd-MM-yyyy");
        TglLahirSaksiKembali.setName("TglLahirSaksiKembali"); // NOI18N
        TglLahirSaksiKembali.setOpaque(false);
        TglLahirSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TglLahirSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(TglLahirSaksiKembali);
        TglLahirSaksiKembali.setBounds(860, 620, 90, 23);

        jLabel67.setText("Tempat/Tanggal Lahir :");
        jLabel67.setName("jLabel67"); // NOI18N
        FormInput.add(jLabel67);
        jLabel67.setBounds(590, 620, 120, 23);

        TempatLahirSaksiKembali.setName("TempatLahirSaksiKembali"); // NOI18N
        TempatLahirSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TempatLahirSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(TempatLahirSaksiKembali);
        TempatLahirSaksiKembali.setBounds(710, 620, 140, 23);

        jLabel68.setText("Nomor KTP :");
        jLabel68.setName("jLabel68"); // NOI18N
        FormInput.add(jLabel68);
        jLabel68.setBounds(950, 620, 90, 23);

        NoKTPSaksiKembali.setName("NoKTPSaksiKembali"); // NOI18N
        NoKTPSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoKTPSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(NoKTPSaksiKembali);
        NoKTPSaksiKembali.setBounds(1040, 620, 240, 23);

        NoTelpSaksiKembali.setName("NoTelpSaksiKembali"); // NOI18N
        NoTelpSaksiKembali.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoTelpSaksiKembaliKeyPressed(evt);
            }
        });
        FormInput.add(NoTelpSaksiKembali);
        NoTelpSaksiKembali.setBounds(350, 650, 230, 23);

        jLabel69.setText("Nomor Telp/Nomor HP :");
        jLabel69.setName("jLabel69"); // NOI18N
        FormInput.add(jLabel69);
        jLabel69.setBounds(210, 650, 140, 23);

        jLabel70.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel70.setText("Saksi saat menerima kembali barang yang dititipkan :");
        jLabel70.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel70.setName("jLabel70"); // NOI18N
        FormInput.add(jLabel70);
        jLabel70.setBounds(10, 590, 410, 23);

        jLabel71.setText("Status :");
        jLabel71.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel71.setName("jLabel71"); // NOI18N
        FormInput.add(jLabel71);
        jLabel71.setBounds(400, 40, 80, 23);

        Status.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Penitipan", "Pengembalian" }));
        Status.setName("Status"); // NOI18N
        Status.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                StatusItemStateChanged(evt);
            }
        });
        Status.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                StatusKeyPressed(evt);
            }
        });
        FormInput.add(Status);
        Status.setBounds(480, 40, 110, 23);

        jLabel72.setText("Keterangan tambahan :");
        jLabel72.setName("jLabel72"); // NOI18N
        FormInput.add(jLabel72);
        jLabel72.setBounds(160, 460, 170, 23);

        Keterangan.setName("Keterangan"); // NOI18N
        Keterangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganKeyPressed(evt);
            }
        });
        FormInput.add(Keterangan);
        Keterangan.setBounds(340, 460, 580, 23);

        jLabel22.setText("Petugas Penyerahan:");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(620, 40, 120, 23);

        NIPPenyerahan.setEditable(false);
        NIPPenyerahan.setHighlighter(null);
        NIPPenyerahan.setName("NIPPenyerahan"); // NOI18N
        FormInput.add(NIPPenyerahan);
        NIPPenyerahan.setBounds(750, 40, 100, 23);

        NamaPetugasSerah.setEditable(false);
        NamaPetugasSerah.setName("NamaPetugasSerah"); // NOI18N
        FormInput.add(NamaPetugasSerah);
        NamaPetugasSerah.setBounds(850, 40, 157, 23);

        btnPetugas1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPetugas1.setMnemonic('2');
        btnPetugas1.setToolTipText("ALt+2");
        btnPetugas1.setName("btnPetugas1"); // NOI18N
        btnPetugas1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPetugas1ActionPerformed(evt);
            }
        });
        btnPetugas1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnPetugas1KeyPressed(evt);
            }
        });
        FormInput.add(btnPetugas1);
        btnPetugas1.setBounds(1010, 40, 28, 23);

        berkasdigital.setIcon(new javax.swing.ImageIcon(getClass().getResource("/48x48/photoupload.png"))); // NOI18N
        berkasdigital.setText("Upload Foto");
        berkasdigital.setName("berkasdigital"); // NOI18N
        berkasdigital.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                berkasdigitalActionPerformed(evt);
            }
        });
        FormInput.add(berkasdigital);
        berkasdigital.setBounds(1070, 360, 140, 60);

        ambildata.setText("Identitas penerima sama dengan penitipan");
        ambildata.setName("ambildata"); // NOI18N
        ambildata.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                ambildataItemStateChanged(evt);
            }
        });
        FormInput.add(ambildata);
        ambildata.setBounds(420, 500, 300, 20);

        ambildata1.setText("Identitas saksi penerima sama dengan saksi penitipan");
        ambildata1.setName("ambildata1"); // NOI18N
        ambildata1.setPreferredSize(new java.awt.Dimension(248, 30));
        ambildata1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                ambildata1ItemStateChanged(evt);
            }
        });
        FormInput.add(ambildata1);
        ambildata1.setBounds(330, 590, 380, 20);

        NoKTPSaksiTitip.setName("NoKTPSaksiTitip"); // NOI18N
        FormInput.add(NoKTPSaksiTitip);
        NoKTPSaksiTitip.setBounds(1050, 190, 240, 24);

        Hubungan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Suami", "Istri", "Anak", "Ayah", "Ibu", "Saudara", "Keponakan", "Diri Sendiri", "Lain-lain" }));
        Hubungan.setName("Hubungan"); // NOI18N
        Hubungan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HubunganKeyPressed(evt);
            }
        });
        FormInput.add(Hubungan);
        Hubungan.setBounds(100, 100, 110, 23);

        scrollPane1.setViewportView(FormInput);

        PanelInput.add(scrollPane1, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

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

        FormPhoto.setBackground(new java.awt.Color(255, 255, 255));
        FormPhoto.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1), "Foto Barang Yang Dititipkan : ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        FormPhoto.setName("FormPhoto"); // NOI18N
        FormPhoto.setPreferredSize(new java.awt.Dimension(115, 73));
        FormPhoto.setLayout(new java.awt.BorderLayout());

        FormPass3.setBackground(new java.awt.Color(255, 255, 255));
        FormPass3.setBorder(null);
        FormPass3.setName("FormPass3"); // NOI18N
        FormPass3.setPreferredSize(new java.awt.Dimension(115, 40));

        BtnRefreshPhotoPenitipan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/receiver.png"))); // NOI18N
        BtnRefreshPhotoPenitipan.setMnemonic('U');
        BtnRefreshPhotoPenitipan.setText("Penyerahan");
        BtnRefreshPhotoPenitipan.setToolTipText("Alt+U");
        BtnRefreshPhotoPenitipan.setName("BtnRefreshPhotoPenitipan"); // NOI18N
        BtnRefreshPhotoPenitipan.setPreferredSize(new java.awt.Dimension(140, 30));
        BtnRefreshPhotoPenitipan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnRefreshPhotoPenitipanActionPerformed(evt);
            }
        });
        FormPass3.add(BtnRefreshPhotoPenitipan);

        BtnRefreshPhotoPengembalian.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exchange.png"))); // NOI18N
        BtnRefreshPhotoPengembalian.setMnemonic('U');
        BtnRefreshPhotoPengembalian.setText("Pengembalian");
        BtnRefreshPhotoPengembalian.setToolTipText("Alt+U");
        BtnRefreshPhotoPengembalian.setName("BtnRefreshPhotoPengembalian"); // NOI18N
        BtnRefreshPhotoPengembalian.setPreferredSize(new java.awt.Dimension(130, 30));
        BtnRefreshPhotoPengembalian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnRefreshPhotoPengembalianActionPerformed(evt);
            }
        });
        FormPass3.add(BtnRefreshPhotoPengembalian);

        BtnPrint1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/item (copy).png"))); // NOI18N
        BtnPrint1.setMnemonic('T');
        BtnPrint1.setText("Surat");
        BtnPrint1.setToolTipText("Alt+T");
        BtnPrint1.setName("BtnPrint1"); // NOI18N
        BtnPrint1.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrint1ActionPerformed(evt);
            }
        });
        FormPass3.add(BtnPrint1);

        FormPhoto.add(FormPass3, java.awt.BorderLayout.PAGE_END);

        Scroll5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        Scroll5.setName("Scroll5"); // NOI18N
        Scroll5.setOpaque(true);
        Scroll5.setPreferredSize(new java.awt.Dimension(200, 200));

        LoadHTML2.setBorder(null);
        LoadHTML2.setName("LoadHTML2"); // NOI18N
        Scroll5.setViewportView(LoadHTML2);

        FormPhoto.add(Scroll5, java.awt.BorderLayout.CENTER);

        PanelAccor.add(FormPhoto, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelAccor, java.awt.BorderLayout.EAST);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);
        internalFrame1.getAccessibleContext().setAccessibleDescription("");

        pack();
    }// </editor-fold>//GEN-END:initComponents
    
    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw, "Pasien");
        } else if(NamaTitip.getText().trim().equals("")){
            Valid.textKosong(NamaTitip, "Nama Penanggung Jawab");
        } else if(AlamatTitip.getText().trim().equals("")){
            Valid.textKosong(AlamatTitip, "Alamat Penanggung Jawab");
        } else if(TempatLahirTitip.getText().trim().equals("")){
            Valid.textKosong(TempatLahirTitip, "Tempat Lahir");
        } else if(NoTelpTitip.getText().trim().equals("")){
            Valid.textKosong(NoTelpTitip, "Nomor Telp");
        } else if(NoKTPTitip.getText().trim().equals("")){
            Valid.textKosong(NoKTPTitip, "Nomor KTP");
        } else if(NamaPetugasTerima.getText().trim().equals("")){
            Valid.textKosong(NamaPetugasTerima, "Petugas");
        } else if(NoSurat.getText().trim().equals("")){
            Valid.textKosong(NoSurat, "No.Pernyataan");
        } else if(NamaSaksiTitip.getText().trim().equals("")){
            Valid.textKosong(NamaSaksiTitip, "Nama Saksi Penitipan");
        } else if(AlamatSaksiTitip.getText().trim().equals("")){
            Valid.textKosong(AlamatSaksiTitip, "Alamat Saksi Penitipan");
        } else if(TempatLahirSaksiTitip.getText().trim().equals("")){
            Valid.textKosong(TempatLahirSaksiTitip, "Tempat Lahir");
        } else if(NoTelpSaksiTitip.getText().trim().equals("")){
            Valid.textKosong(NoTelpSaksiTitip, "Nomor Telp");
        } else if(NoKTPSaksiTitip.getText().trim().equals("")){
            Valid.textKosong(NoKTPSaksiTitip, "Nomor KTP");
        } else {
            String status = Status.getSelectedItem().toString();

            // Jika Status adalah Penitipan
            if(status.equals("Penitipan")){
                NIPPenyerahan.setText("");
                NamaPetugasSerah.setText("");
                TglKembali.setDate(new Date());
                TglLahirKembali.setDate(new Date());
                TglLahirSaksiKembali.setDate(new Date());

                NamaKembali.setText("-");
                NoKTPKembali.setText("-");
                TempatLahirKembali.setText("-");
                JKKembali.setSelectedItem("-");
                AlamatKembali.setText("-");
                HubunganKembali.setSelectedItem("-");
                NoTelpKembali.setText("-");

                NamaSaksiKembali.setText("-");
                NoKTPSaksiKembali.setText("-");
                TempatLahirSaksiKembali.setText("-");
                JKSaksiKembali.setSelectedItem("-");
                AlamatSaksiKembali.setText("-");
                HubunganSaksiKembali.setSelectedItem("-");
                NoTelpSaksiKembali.setText("-");
            }

            // Jika Status adalah Pengembalian
            else if(status.equals("Pengembalian")){
                

                if(NamaKembali.getText().trim().equals("")){
                    Valid.textKosong(NamaKembali, "Nama Penerima");
                } else if(AlamatKembali.getText().trim().equals("")){
                    Valid.textKosong(AlamatKembali, "Alamat Penerima");
                } else if(TempatLahirKembali.getText().trim().equals("")){
                    Valid.textKosong(TempatLahirKembali, "Tempat Lahir Penerima");
                } else if(NoTelpKembali.getText().trim().equals("")){
                    Valid.textKosong(NoTelpKembali, "Nomor Telp Penerima");
                } else if(NoKTPKembali.getText().trim().equals("")){
                    Valid.textKosong(NoKTPKembali, "Nomor KTP Penerima");
                } else if(NamaPetugasSerah.getText().trim().equals("")){
                    Valid.textKosong(NamaPetugasSerah, "Petugas");
                } else if(NoSurat.getText().trim().equals("")){
                    Valid.textKosong(NoSurat, "No.Pernyataan");
                } else if(NamaSaksiKembali.getText().trim().equals("")){
                    Valid.textKosong(NamaSaksiKembali, "Nama Saksi Pengembalian");
                } else if(AlamatSaksiKembali.getText().trim().equals("")){
                    Valid.textKosong(AlamatSaksiKembali, "Alamat Saksi Pengembalian");
                } else if(TempatLahirSaksiKembali.getText().trim().equals("")){
                    Valid.textKosong(TempatLahirSaksiKembali, "Tempat Lahir Saksi");
                } else if(NoTelpSaksiKembali.getText().trim().equals("")){
                    Valid.textKosong(NoTelpSaksiKembali, "Nomor Telp Saksi Pengembalian");
                } else if(NoKTPSaksiKembali.getText().trim().equals("")){
                    Valid.textKosong(NoKTPSaksiKembali, "Nomor KTP Saksi Pengembalian");
                }
    }

        // Simpan Data ke Database
       if(Sequel.menyimpantf("penitipan_barang", 
        "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", 
        "Data", 47, new String[]{
            NoSurat.getText(), TNoRw.getText(), Valid.SetTgl(Tanggal.getSelectedItem()+""),
            NamaTitip.getText(), NoKTPTitip.getText(), TempatLahirTitip.getText(), 
            Valid.SetTgl(TglLahirTitip.getSelectedItem()+""), JKTitip.getSelectedItem().toString().substring(0,1),
            AlamatTitip.getText(), Hubungan.getSelectedItem().toString(), NoTelpTitip.getText(),

            NamaSaksiTitip.getText(), NoKTPSaksiTitip.getText(), TempatLahirSaksiTitip.getText(), 
            Valid.SetTgl(TglLahirSaksiTitip.getSelectedItem()+""), JKSaksiTitip.getSelectedItem().toString().substring(0,1),
            AlamatSaksiTitip.getText(), HubunganSaksiTitip.getSelectedItem().toString(), NoTelpSaksiTitip.getText(),                    

            NmBarang.getText(), Valid.SetTgl(TglTitip.getSelectedItem()+""), JmlTitip.getText(), 
            KondisiDititip.getText(), Lokasi.getText(), Keterangan.getText(),

            Valid.SetTgl(TglKembali.getSelectedItem()+""), JmlKembali.getText(), KondisiKembali.getText(),

            NamaKembali.getText(), NoKTPKembali.getText(), TempatLahirKembali.getText(), 
            Valid.SetTgl(TglLahirKembali.getSelectedItem()+""), JKKembali.getSelectedItem().toString().substring(0,1),
            AlamatKembali.getText(), HubunganKembali.getSelectedItem().toString(), NoTelpKembali.getText(),

            NamaSaksiKembali.getText(), NoKTPSaksiKembali.getText(), TempatLahirSaksiKembali.getText(), 
            Valid.SetTgl(TglLahirSaksiKembali.getSelectedItem()+""), JKSaksiKembali.getSelectedItem().toString().substring(0,1),
            AlamatSaksiKembali.getText(), HubunganSaksiKembali.getSelectedItem().toString(), NoTelpSaksiKembali.getText(),

            NIPPenerima.getText(), NIPPenyerahan.getText(), Status.getSelectedItem().toString()
            
        }) == true){

            tabMode.addRow(new String[]{
                NoSurat.getText(), TNoRw.getText(), TNoRM.getText(), TPasien.getText(), Umur.getText(), 
                JK.getText(), LahirPasien.getText(), Valid.SetTgl(Tanggal.getSelectedItem()+""), 
                NamaTitip.getText(), NoKTPTitip.getText(), TempatLahirTitip.getText(), 
                Valid.SetTgl(TglLahirTitip.getSelectedItem()+""), JKTitip.getSelectedItem().toString().substring(0,1),
                AlamatTitip.getText(), Hubungan.getSelectedItem().toString(), NoTelpTitip.getText(),

                NamaSaksiTitip.getText(), NoKTPSaksiTitip.getText(), TempatLahirSaksiTitip.getText(), 
                Valid.SetTgl(TglLahirSaksiTitip.getSelectedItem()+""), JKSaksiTitip.getSelectedItem().toString().substring(0,1),
                AlamatSaksiTitip.getText(), HubunganSaksiTitip.getSelectedItem().toString(), NoTelpSaksiTitip.getText(),                    

                NmBarang.getText(), Valid.SetTgl(TglTitip.getSelectedItem()+""), JmlTitip.getText(), 
                KondisiDititip.getText(), Lokasi.getText(), Keterangan.getText(),

                Valid.SetTgl(TglKembali.getSelectedItem()+""), JmlKembali.getText(), KondisiKembali.getText(),

                NamaKembali.getText(), NoKTPKembali.getText(), TempatLahirKembali.getText(), 
                Valid.SetTgl(TglLahirKembali.getSelectedItem()+""), JKKembali.getSelectedItem().toString().substring(0,1),
                AlamatKembali.getText(), HubunganKembali.getSelectedItem().toString(), NoTelpKembali.getText(),

                NamaSaksiKembali.getText(), NoKTPSaksiKembali.getText(), TempatLahirSaksiKembali.getText(), 
                Valid.SetTgl(TglLahirSaksiKembali.getSelectedItem()+""), JKSaksiKembali.getSelectedItem().toString().substring(0,1),
                AlamatSaksiKembali.getText(), HubunganSaksiKembali.getSelectedItem().toString(), NoTelpSaksiKembali.getText(),

                NIPPenerima.getText(), NamaPetugasTerima.getText(), NIPPenyerahan.getText(), 
                NamaPetugasSerah.getText(), Status.getSelectedItem().toString()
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
            Valid.pindah(evt,AlamatTitip,BtnBatal);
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
                if(NIPPenerima.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),49).toString())){
                    hapus();
                }else{
                    JOptionPane.showMessageDialog(null,"Hanya bisa dihapus oleh petugas penerima yang bersangkutan..!!");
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
        if (TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")) {
            Valid.textKosong(TNoRw, "Pasien");
        } else if (Status.getSelectedItem().toString().equals("Penitipan")) { 
            // Jika status PENITIPAN, cek data yang harus diisi
            if (NamaTitip.getText().trim().equals("")) {
                Valid.textKosong(NamaTitip, "Nama Penanggung Jawab");
            } else if (AlamatTitip.getText().trim().equals("")) {
                Valid.textKosong(AlamatTitip, "Alamat Penanggung Jawab");
            } else if (TempatLahirTitip.getText().trim().equals("")) {
                Valid.textKosong(TempatLahirTitip, "Tempat Lahir");
            } else if (NoTelpTitip.getText().trim().equals("")) {
                Valid.textKosong(NoTelpTitip, "Nomor Telp");
            } else if (NoKTPTitip.getText().trim().equals("")) {
                Valid.textKosong(NoKTPTitip, "Nomor KTP");
            } else if (NamaPetugasTerima.getText().trim().equals("")) {
                Valid.textKosong(NamaPetugasTerima, "Petugas");
            } else if (NoSurat.getText().trim().equals("")) {
                Valid.textKosong(NoSurat, "No.Pernyataan");
            } else if (NamaSaksiTitip.getText().trim().equals("")) {
                Valid.textKosong(NamaSaksiTitip, "Nama Saksi Penitipan");
            } else if (AlamatSaksiTitip.getText().trim().equals("")) {
                Valid.textKosong(AlamatSaksiTitip, "Alamat Saksi Penitipan");
            } else if (TempatLahirSaksiTitip.getText().trim().equals("")) {
                Valid.textKosong(TempatLahirSaksiTitip, "Tempat Lahir");
            } else if (NoTelpSaksiTitip.getText().trim().equals("")) {
                Valid.textKosong(NoTelpSaksiTitip, "Nomor Telp");
            } else if (NoKTPSaksiTitip.getText().trim().equals("")) {
                Valid.textKosong(NoKTPSaksiTitip, "Nomor KTP");
            } else {
                cekHakAkses();
            }
        }else if (Status.getSelectedItem().toString().equals("Pengembalian")) { 
                // Jika status PENGEMBALIAN, cek data yang harus diisi
                if (NamaKembali.getText().trim().equals("")) {
                    Valid.textKosong(NamaKembali, "Nama Penerima");
                } else if (AlamatKembali.getText().trim().equals("")) {
                    Valid.textKosong(AlamatKembali, "Alamat Penerima");
                } else if (TempatLahirKembali.getText().trim().equals("")) {
                    Valid.textKosong(TempatLahirKembali, "Tempat Lahir Penerima");
                } else if (NoTelpKembali.getText().trim().equals("")) {
                    Valid.textKosong(NoTelpKembali, "Nomor Telp Penerima");
                } else if (NoKTPKembali.getText().trim().equals("")) {
                    Valid.textKosong(NoKTPKembali, "Nomor KTP Penerima");
                } else if (NamaPetugasSerah.getText().trim().equals("")) {
                    Valid.textKosong(NamaPetugasSerah, "Petugas");
                } else if (NoSurat.getText().trim().equals("")) {
                    Valid.textKosong(NoSurat, "No.Pernyataan");
                } else if (NamaSaksiKembali.getText().trim().equals("")) {
                    Valid.textKosong(NamaSaksiKembali, "Nama Saksi Pengembalian");
                } else if (AlamatSaksiKembali.getText().trim().equals("")) {
                    Valid.textKosong(AlamatSaksiKembali, "Alamat Saksi Pengembalian");
                } else if (TempatLahirSaksiKembali.getText().trim().equals("")) {
                    Valid.textKosong(TempatLahirSaksiKembali, "Tempat Lahir Saksi");
                } else if (NoTelpSaksiKembali.getText().trim().equals("")) {
                    Valid.textKosong(NoTelpSaksiKembali, "Nomor Telp Saksi Pengembalian");
                } else if (NoKTPSaksiKembali.getText().trim().equals("")) {
                    Valid.textKosong(NoKTPSaksiKembali, "Nomor KTP Saksi Pengembalian");
                } else {
                    cekHakAkses();
                }
            }
}//GEN-LAST:event_BtnEditActionPerformed

    // Fungsi untuk memeriksa hak akses dan NIP petugas
private void cekHakAkses() {
    if (tbObat.getSelectedRow() > -1) {
        if (akses.getkode().equals("Admin Utama")) {
            ganti(); // Admin bisa mengganti tanpa batasan
        } else {
            String status = Status.getSelectedItem().toString(); // Ambil status dari ComboBox
            int indexNIP = -1;

            // Tentukan kolom berdasarkan status
            if (status.equals("Penitipan")) {
                indexNIP = 49; // Kolom NIPPenerima
            } else if (status.equals("Pengembalian")) {
                indexNIP = 51; // Kolom NIPPenyerahan
            }

            // Jika index kolom valid, lakukan pengecekan
            if (indexNIP != -1) {
                String nipTextbox = NIPPenerima.getText().trim(); // Ambil nilai dari JTextField
                String nipTabel = tbObat.getValueAt(tbObat.getSelectedRow(), indexNIP).toString().trim(); // Ambil nilai dari tabel

                if (nipTextbox.equals(nipTabel)) {
                    ganti(); // Jika cocok, lakukan perubahan
                } else {
                    JOptionPane.showMessageDialog(null, "Hanya bisa diganti oleh petugas yang bersangkutan..!!");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Silahkan anda pilih data terlebih dahulu..!!");
            }
        }
    }
}
    
    
    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnHapus, BtnPrint);
        }
}//GEN-LAST:event_BtnEditKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        petugas.dispose();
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
                Valid.MyReportqry("rptDataFormulirPernyataanPasienUmum.jasper","report","::[ Data Formulir Pernyataan Pasien Umum ]::",
                    "select surat_pernyataan_pasien_umum.no_surat,reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur,pasien.jk,pasien.tgl_lahir,surat_pernyataan_pasien_umum.tanggal,surat_pernyataan_pasien_umum.nama_pj,"+
                    "surat_pernyataan_pasien_umum.no_ktppj,surat_pernyataan_pasien_umum.tempat_lahirpj,surat_pernyataan_pasien_umum.lahirpj,"+
                    "surat_pernyataan_pasien_umum.jkpj,surat_pernyataan_pasien_umum.alamatpj,surat_pernyataan_pasien_umum.hubungan,"+
                    "surat_pernyataan_pasien_umum.no_telp,surat_pernyataan_pasien_umum.nip,petugas.nama from surat_pernyataan_pasien_umum "+
                    "inner join reg_periksa on surat_pernyataan_pasien_umum.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on surat_pernyataan_pasien_umum.nip=petugas.nip where "+
                    "surat_pernyataan_pasien_umum.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' order by surat_pernyataan_pasien_umum.tanggal",param);
            }else{
                Valid.MyReportqry("rptDataFormulirPernyataanPasienUmum.jasper","report","::[ Data Formulir Pernyataan Pasien Umum ]::",
                    "select surat_pernyataan_pasien_umum.no_surat,reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur,pasien.jk,pasien.tgl_lahir,surat_pernyataan_pasien_umum.tanggal,surat_pernyataan_pasien_umum.nama_pj,"+
                    "surat_pernyataan_pasien_umum.no_ktppj,surat_pernyataan_pasien_umum.tempat_lahirpj,surat_pernyataan_pasien_umum.lahirpj,"+
                    "surat_pernyataan_pasien_umum.jkpj,surat_pernyataan_pasien_umum.alamatpj,surat_pernyataan_pasien_umum.hubungan,"+
                    "surat_pernyataan_pasien_umum.no_telp,surat_pernyataan_pasien_umum.nip,petugas.nama from surat_pernyataan_pasien_umum "+
                    "inner join reg_periksa on surat_pernyataan_pasien_umum.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join petugas on surat_pernyataan_pasien_umum.nip=petugas.nip where "+
                    "surat_pernyataan_pasien_umum.tanggal between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and "+
                    "(reg_periksa.no_rawat like '%"+TCari.getText().trim()+"%' or pasien.no_rkm_medis like '%"+TCari.getText().trim()+"%' or pasien.nm_pasien like '%"+TCari.getText().trim()+"%' or "+
                    "surat_pernyataan_pasien_umum.alamatpj like '%"+TCari.getText().trim()+"%' or surat_pernyataan_pasien_umum.nama_pj like '%"+TCari.getText().trim()+"%' or "+
                    "surat_pernyataan_pasien_umum.nip like '%"+TCari.getText().trim()+"%' or petugas.nama like '%"+TCari.getText().trim()+"%') "+
                    "order by surat_pernyataan_pasien_umum.tanggal",param);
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
            tampil();
            TCari.setText("");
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
            try {
                isPhoto();
                panggilPhotoPenitipan();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbObatMouseClicked

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
       isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void tbObatKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbObatKeyReleased
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbObatKeyReleased

    private void btnPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugasKeyPressed
        Valid.pindah(evt,Tanggal,NamaTitip);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasActionPerformed
        petugas.emptTeks();
        petugas.isCek();
        petugas.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        petugas.setLocationRelativeTo(internalFrame1);
        petugas.setVisible(true);
    }//GEN-LAST:event_btnPetugasActionPerformed

    private void AlamatTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlamatTitipKeyPressed
        Valid.pindah(evt,NoKTPTitip,BtnSimpan);
    }//GEN-LAST:event_AlamatTitipKeyPressed

    private void JKTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JKTitipKeyPressed
        Valid.pindah(evt,Hubungan,NoTelpTitip);
    }//GEN-LAST:event_JKTitipKeyPressed

    private void NamaTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaTitipKeyPressed
        Valid.pindah(evt,NoSurat,TempatLahirTitip);
    }//GEN-LAST:event_NamaTitipKeyPressed

    private void TNoRMKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRMKeyPressed
    // Valid.pindah(evt, TNm, BtnSimpan);
    }//GEN-LAST:event_TNoRMKeyPressed

    private void TPasienKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TPasienKeyPressed
        Valid.pindah(evt,TCari,BtnSimpan);
    }//GEN-LAST:event_TPasienKeyPressed

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRwKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            isRawat();
        }else{
            Valid.pindah(evt,TCari,Tanggal);
        }
    }//GEN-LAST:event_TNoRwKeyPressed

    private void TglLahirTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TglLahirTitipKeyPressed
        Valid.pindah2(evt,TempatLahirTitip,Hubungan);
    }//GEN-LAST:event_TglLahirTitipKeyPressed

    private void TanggalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalKeyPressed
        //Valid.pindah(evt,TCari,Jam);
    }//GEN-LAST:event_TanggalKeyPressed

    private void NoSuratKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoSuratKeyPressed
        Valid.pindah(evt,btnPetugas,NamaTitip);
    }//GEN-LAST:event_NoSuratKeyPressed

    private void NoKTPTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoKTPTitipKeyPressed
        
    }//GEN-LAST:event_NoKTPTitipKeyPressed

    private void TempatLahirTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TempatLahirTitipKeyPressed
        Valid.pindah(evt,NamaTitip,TglLahirTitip);
    }//GEN-LAST:event_TempatLahirTitipKeyPressed

    private void NoTelpTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoTelpTitipKeyPressed
        Valid.pindah(evt,JKTitip,NoKTPTitip);
    }//GEN-LAST:event_NoTelpTitipKeyPressed

    private void ChkAccorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkAccorActionPerformed
        if(tbObat.getSelectedRow()!= -1){
            isPhoto();
            panggilPhotoPenitipan();
        }else{
            ChkAccor.setSelected(false);
            JOptionPane.showMessageDialog(null,"Silahkan pilih No.Pernyataan..!!!");
        }
    }//GEN-LAST:event_ChkAccorActionPerformed

    private void BtnRefreshPhotoPenitipanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnRefreshPhotoPenitipanActionPerformed
        if(tbObat.getSelectedRow()>-1){
            panggilPhotoPenitipan();
        }else{
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data penitipan barang terlebih dahulu..!!");
        }
    }//GEN-LAST:event_BtnRefreshPhotoPenitipanActionPerformed

    private void BtnRefreshPhotoPengembalianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnRefreshPhotoPengembalianActionPerformed
        if(tbObat.getSelectedRow()>-1){
            panggilPhotoPengembalian();
        }else{
            JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data penitipan barang terlebih dahulu..!!");
        }
    }//GEN-LAST:event_BtnRefreshPhotoPengembalianActionPerformed

    private void BtnPrint1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrint1ActionPerformed
        if (tbObat.getSelectedRow() > -1) {
            // Menampilkan pilihan ke pengguna
            Object[] options = {"Surat Penitipan", "Surat Pengembalian", "Batal"};
            int choice = JOptionPane.showOptionDialog(null, 
                "Pilih jenis laporan yang ingin dicetak:", 
                "Cetak Laporan", 
                JOptionPane.YES_NO_CANCEL_OPTION, 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                options, 
                options[0]);

            // Menentukan jenis laporan berdasarkan pilihan pengguna
            String reportFile = "";
            String lokasiFile = "";
            String fingerKey = "";
            String signedByKey = "";
            String dateKey = "";

            if (choice == JOptionPane.YES_OPTION) { // Pilihan: Surat Penitipan
                reportFile = "rptSuratPenitipanBarang.jasper";
                lokasiFile = lokasifilepenitipan;
                fingerKey = "49"; // Kolom NIK untuk sidik jari
                signedByKey = "50"; // Kolom nama petugas
                dateKey = "25"; // Kolom tanggal
            } else if (choice == JOptionPane.NO_OPTION) { // Pilihan: Surat Pengembalian
                reportFile = "rptSuratPengembalianBarang.jasper";
                lokasiFile = lokasifilepengembalian;
                fingerKey = "51"; // Kolom NIK untuk sidik jari pengembalian
                signedByKey = "52"; // Kolom nama petugas pengembalian
                dateKey = "30"; // Kolom tanggal pengembalian
            } else {
                return; // Jika user memilih "Batal", tidak melakukan apa-apa
            }

            // Cek apakah file bukti telah diupload
            if (lokasiFile.equals("")) {
                JOptionPane.showMessageDialog(null, "Maaf, Silahkan upload photo bukti barang terlebih dahulu..!!!!");
                return;
            }

            // Parameter untuk laporan
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));
            param.put("photo", "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" + koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + "/berkasrawat/" + lokasiFile);

            // Ambil sidik jari petugas yang sesuai
            finger = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                tbObat.getValueAt(tbObat.getSelectedRow(), Integer.parseInt(fingerKey)).toString());

            // Menambahkan informasi tanda tangan elektronik
            param.put("finger", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                "\nDitandatangani secara elektronik oleh " + tbObat.getValueAt(tbObat.getSelectedRow(), Integer.parseInt(signedByKey)).toString() +
                "\nID " + (finger.equals("") ? tbObat.getValueAt(tbObat.getSelectedRow(), Integer.parseInt(fingerKey)).toString() : finger) +
                "\n" + Valid.SetTgl3(tbObat.getValueAt(tbObat.getSelectedRow(), Integer.parseInt(dateKey)).toString()));

            // Cetak laporan berdasarkan pilihan pengguna
            Valid.MyReportqry(reportFile, "report", "::[ Surat Penitipan/Pengembalian Barang ]::",
                "select penitipan_barang.no_surat,reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar," +
                "reg_periksa.sttsumur,pasien.jk,pasien.tgl_lahir,penitipan_barang.tanggal," +
                "penitipan_barang.nama_titip,penitipan_barang.no_ktp_titip,penitipan_barang.tempat_lahir_titip,penitipan_barang.lahir_titip," +
                "penitipan_barang.jk_titip,penitipan_barang.alamat_titip,penitipan_barang.hubungan_titip,penitipan_barang.no_telp_titip," +
                "penitipan_barang.nama_saksi_titip,penitipan_barang.no_ktp_saksi_titip,penitipan_barang.tempat_lahir_saksi_titip,penitipan_barang.lahir_saksi_titip," +
                "penitipan_barang.jk_saksi_titip,penitipan_barang.alamat_saksi_titip,penitipan_barang.hubungan_saksi_titip,penitipan_barang.no_telp_saksi_titip," +
                "penitipan_barang.nm_barang,penitipan_barang.tgl_titip,penitipan_barang.jml_titip,penitipan_barang.kondisi_titip,penitipan_barang.lokasi," +
                "penitipan_barang.keterangan,penitipan_barang.tgl_kembali,penitipan_barang.jml_kembali,penitipan_barang.kondisi_kembali," +
                "penitipan_barang.nama_kembali,penitipan_barang.no_ktp_kembali,penitipan_barang.tempat_lahir_kembali,penitipan_barang.lahir_kembali," +
                "penitipan_barang.jk_kembali,penitipan_barang.alamat_kembali,penitipan_barang.hubungan_kembali,penitipan_barang.no_telp_kembali," +
                "penitipan_barang.nama_saksi_kembali,penitipan_barang.no_ktp_saksi_kembali,penitipan_barang.tempat_lahir_saksi_kembali,penitipan_barang.lahir_saksi_kembali," +
                "penitipan_barang.jk_saksi_kembali,penitipan_barang.alamat_saksi_kembali,penitipan_barang.hubungan_saksi_kembali,penitipan_barang.no_telp_saksi_kembali," +
                "penitipan_barang.nip_penerima,p1.nama AS petugaspenerima,penitipan_barang.nip_penyerahan,p2.nama AS petugasserah,penitipan_barang.status from penitipan_barang " +
                "inner join reg_periksa on penitipan_barang.no_rawat=reg_periksa.no_rawat " +
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "left join petugas p1 on penitipan_barang.nip_penerima=p1.nip " +
                "left join petugas p2 on penitipan_barang.nip_penyerahan=p2.nip " +
                "where penitipan_barang.no_surat='" + tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString() + "'", param);
        } else {
            JOptionPane.showMessageDialog(null, "Maaf, silahkan pilih data terlebih dahulu..!!!!");
        }
    }//GEN-LAST:event_BtnPrint1ActionPerformed

    private void TanggalItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_TanggalItemStateChanged
        try{
        autoNomor();
        } catch (Exception e) {
        }// TODO add your handling code here:
    }//GEN-LAST:event_TanggalItemStateChanged

    private void TglTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TglTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TglTitipKeyPressed

    private void NmBarangKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NmBarangKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NmBarangKeyPressed

    private void JmlTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JmlTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JmlTitipKeyPressed

    private void JmlTitipActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JmlTitipActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_JmlTitipActionPerformed

    private void KondisiDititipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KondisiDititipKeyPressed
        
    }//GEN-LAST:event_KondisiDititipKeyPressed

    private void TglKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TglKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TglKembaliKeyPressed

    private void KondisiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KondisiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KondisiKembaliKeyPressed

    private void JmlKembaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_JmlKembaliActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_JmlKembaliActionPerformed

    private void JmlKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JmlKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JmlKembaliKeyPressed

    private void LokasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_LokasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_LokasiKeyPressed

    private void NamaKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NamaKembaliKeyPressed

    private void JKKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JKKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JKKembaliKeyPressed

    private void HubunganKembaliItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_HubunganKembaliItemStateChanged
        
    }//GEN-LAST:event_HubunganKembaliItemStateChanged

    private void HubunganKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HubunganKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_HubunganKembaliKeyPressed

    private void AlamatKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlamatKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AlamatKembaliKeyPressed

    private void TglLahirKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TglLahirKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TglLahirKembaliKeyPressed

    private void TempatLahirKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TempatLahirKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TempatLahirKembaliKeyPressed

    private void NoKTPKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoKTPKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NoKTPKembaliKeyPressed

    private void NoTelpKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoTelpKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NoTelpKembaliKeyPressed

    private void NamaSaksiTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaSaksiTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NamaSaksiTitipKeyPressed

    private void JKSaksiTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JKSaksiTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JKSaksiTitipKeyPressed

    private void HubunganSaksiTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HubunganSaksiTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_HubunganSaksiTitipKeyPressed

    private void AlamatSaksiTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlamatSaksiTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AlamatSaksiTitipKeyPressed

    private void TglLahirSaksiTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TglLahirSaksiTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TglLahirSaksiTitipKeyPressed

    private void TempatLahirSaksiTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TempatLahirSaksiTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TempatLahirSaksiTitipKeyPressed

    private void NoTelpSaksiTitipKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoTelpSaksiTitipKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NoTelpSaksiTitipKeyPressed

    private void NamaSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NamaSaksiKembaliKeyPressed

    private void JKSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JKSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JKSaksiKembaliKeyPressed

    private void HubunganSaksiKembaliItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_HubunganSaksiKembaliItemStateChanged
        
    }//GEN-LAST:event_HubunganSaksiKembaliItemStateChanged

    private void HubunganSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HubunganSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_HubunganSaksiKembaliKeyPressed

    private void AlamatSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlamatSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AlamatSaksiKembaliKeyPressed

    private void TglLahirSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TglLahirSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TglLahirSaksiKembaliKeyPressed

    private void TempatLahirSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TempatLahirSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TempatLahirSaksiKembaliKeyPressed

    private void NoKTPSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoKTPSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NoKTPSaksiKembaliKeyPressed

    private void NoTelpSaksiKembaliKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoTelpSaksiKembaliKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NoTelpSaksiKembaliKeyPressed

    private void StatusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_StatusKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_StatusKeyPressed

    private void StatusItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_StatusItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_StatusItemStateChanged

    private void KeteranganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KeteranganKeyPressed

    private void btnPetugas1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugas1ActionPerformed
        petugas.emptTeks();
        petugas.isCek();
        petugas.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        petugas.setLocationRelativeTo(internalFrame1);
        petugas.setVisible(true);// TODO add your handling code here:
    }//GEN-LAST:event_btnPetugas1ActionPerformed

    private void btnPetugas1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugas1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPetugas1KeyPressed

    private void berkasdigitalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_berkasdigitalActionPerformed
            if(TNoRw.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null, "Maaf, Silahkan anda pilih dulu dengan mengklik data pada tabel...!!!");
            TCari.requestFocus();
        } else {
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            DlgBerkasRawat berkas = new DlgBerkasRawat(null, true);
            berkas.setJudul("::[ Berkas Digital Perawatan ]::", "berkasrawat/pages");

            try {
                String urlFormat = "http://%s:%s/%s/berkasrawat/%s?act=login&usere=%s&passwordte=%s&no_rawat=%s";
                String url = String.format(urlFormat,
                    koneksiDB.HOSTHYBRIDWEB(),
                    koneksiDB.PORTWEB(),
                    koneksiDB.HYBRIDWEB(),
                    akses.gethapus_berkas_digital_perawatan() ? "login2.php" : "login2nonhapus.php",
                    koneksiDB.USERHYBRIDWEB(),
                    koneksiDB.PASHYBRIDWEB(),
                    TNoRw.getText()
                );
                berkas.loadURL(url);
            } catch (Exception ex) {
                System.err.println("Terjadi kesalahan saat membuka berkas digital: " + ex.getMessage());
                ex.printStackTrace();
            }

            berkas.setSize(internalFrame1.getWidth(), internalFrame1.getHeight());
            berkas.setLocationRelativeTo(internalFrame1);
            berkas.setVisible(true);
            this.setCursor(Cursor.getDefaultCursor());
        }// TODO add your handling code here:
    }//GEN-LAST:event_berkasdigitalActionPerformed

    private void ambildataItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_ambildataItemStateChanged
        if (ambildata.isSelected()) {
            // Ambil data dari database
            try {
                String sql = "SELECT * FROM penitipan_barang WHERE no_surat = ?";
                PreparedStatement ps = koneksi.prepareStatement(sql);
                ps.setString(1, NoSurat.getText()); // Ambil nomor rawat dari textbox
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Ambil data dari hasil query
                    HubunganKembali.setSelectedItem(rs.getString("hubungan_titip"));
                    NamaKembali.setText(rs.getString("nama_titip"));
                    NoKTPKembali.setText(rs.getString("no_ktp_titip"));
                    TempatLahirKembali.setText(rs.getString("tempat_lahir_titip"));
                    JKKembali.setSelectedItem(rs.getString("jk_titip").equals("L") ? "Laki-laki" : "Perempuan");
                    NoTelpKembali.setText(rs.getString("no_telp_titip")); 
                    AlamatKembali.setText(rs.getString("alamat_titip")); 
                    // Format Tanggal yyyy-MM-dd → dd-MM-yyyy menggunakan substring
                    String tanggal = rs.getString("lahir_titip");
                    if (tanggal != null && tanggal.length() == 10) {
                        TglLahirKembali.setSelectedItem(tanggal.substring(8, 10) + "-" + tanggal.substring(5, 7) + "-" + tanggal.substring(0, 4));
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan!");
                    ambildata.setSelected(false);
                }

                rs.close();
                ps.close();
            } catch(Exception e){
                System.out.println("Notifikasi : "+e);
            }
        } else {
            NamaKembali.setText("");
            AlamatKembali.setText("");
            TempatLahirKembali.setText("");
            TglLahirKembali.setDate(new Date());
            NoTelpKembali.setText("");
            JKKembali.setSelectedIndex(0);
            HubunganKembali.setSelectedIndex(0);
            NoKTPKembali.setText("");
        }// TODO add your handling code here:
    }//GEN-LAST:event_ambildataItemStateChanged

    private void ambildata1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_ambildata1ItemStateChanged
        if (ambildata1.isSelected()) {
            // Ambil data dari database
            try {
                String sql = "SELECT * FROM penitipan_barang WHERE no_surat = ?";
                PreparedStatement ps = koneksi.prepareStatement(sql);
                ps.setString(1, NoSurat.getText()); // Ambil nomor rawat dari textbox
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Ambil data dari hasil query
                    HubunganSaksiKembali.setSelectedItem(rs.getString("hubungan_saksi_titip"));
                    NamaSaksiKembali.setText(rs.getString("nama_saksi_titip"));
                    NoKTPSaksiKembali.setText(rs.getString("no_ktp_saksi_titip"));
                    TempatLahirSaksiKembali.setText(rs.getString("tempat_lahir_saksi_titip"));
                    JKSaksiKembali.setSelectedItem(rs.getString("jk_saksi_titip").equals("L") ? "Laki-laki" : "Perempuan");
                    NoTelpSaksiKembali.setText(rs.getString("no_telp_saksi_titip")); 
                    AlamatSaksiKembali.setText(rs.getString("alamat_saksi_titip")); 
                    // Format Tanggal yyyy-MM-dd → dd-MM-yyyy menggunakan substring
                    String tanggal = rs.getString("lahir_saksi_titip");
                    if (tanggal != null && tanggal.length() == 10) {
                        TglLahirSaksiKembali.setSelectedItem(tanggal.substring(8, 10) + "-" + tanggal.substring(5, 7) + "-" + tanggal.substring(0, 4));
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan!");
                    ambildata1.setSelected(false);
                }

                rs.close();
                ps.close();
            } catch(Exception e){
                System.out.println("Notifikasi : "+e);
            }
        } else {
            NamaSaksiKembali.setText("");
            TempatLahirSaksiKembali.setText("");
            TglLahirSaksiKembali.setDate(new Date());
            HubunganSaksiKembali.setSelectedIndex(0);
            JKSaksiKembali.setSelectedIndex(0);
            NoTelpSaksiKembali.setText("");
            NoKTPSaksiKembali.setText("");
            AlamatSaksiKembali.setText("");
        }// TODO add your handling code here:
    }//GEN-LAST:event_ambildata1ItemStateChanged

    private void HubunganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HubunganKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_HubunganKeyPressed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SuratPermintaanPenitipanBarang dialog = new SuratPermintaanPenitipanBarang(new javax.swing.JFrame(), true);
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
    private widget.TextBox AlamatKembali;
    private widget.TextBox AlamatSaksiKembali;
    private widget.TextBox AlamatSaksiTitip;
    private widget.TextBox AlamatTitip;
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnPrint1;
    private widget.Button BtnRefreshPhotoPengembalian;
    private widget.Button BtnRefreshPhotoPenitipan;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkAccor;
    private widget.CekBox ChkInput;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.PanelBiasa FormInput;
    private widget.PanelBiasa FormPass3;
    private widget.PanelBiasa FormPhoto;
    private widget.ComboBox Hubungan;
    private widget.ComboBox HubunganKembali;
    private widget.ComboBox HubunganSaksiKembali;
    private widget.ComboBox HubunganSaksiTitip;
    private widget.TextBox JK;
    private widget.ComboBox JKKembali;
    private widget.ComboBox JKSaksiKembali;
    private widget.ComboBox JKSaksiTitip;
    private widget.ComboBox JKTitip;
    private widget.TextBox JmlKembali;
    private widget.TextBox JmlTitip;
    private widget.TextBox Keterangan;
    private widget.TextArea KondisiDititip;
    private widget.TextArea KondisiKembali;
    private widget.Label LCount;
    private widget.TextBox LahirPasien;
    private widget.editorpane LoadHTML2;
    private widget.TextBox Lokasi;
    private widget.TextBox NIPPenerima;
    private widget.TextBox NIPPenyerahan;
    private widget.TextBox NamaKembali;
    private widget.TextBox NamaPetugasSerah;
    private widget.TextBox NamaPetugasTerima;
    private widget.TextBox NamaSaksiKembali;
    private widget.TextBox NamaSaksiTitip;
    private widget.TextBox NamaTitip;
    private widget.TextBox NmBarang;
    private widget.TextBox NoKTPKembali;
    private widget.TextBox NoKTPSaksiKembali;
    private widget.TextBox NoKTPSaksiTitip;
    private widget.TextBox NoKTPTitip;
    private widget.TextBox NoSurat;
    private widget.TextBox NoTelpKembali;
    private widget.TextBox NoTelpSaksiKembali;
    private widget.TextBox NoTelpSaksiTitip;
    private widget.TextBox NoTelpTitip;
    private widget.PanelBiasa PanelAccor;
    private javax.swing.JPanel PanelInput;
    private widget.ScrollPane Scroll;
    private widget.ScrollPane Scroll5;
    private widget.ComboBox Status;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TempatLahirKembali;
    private widget.TextBox TempatLahirSaksiKembali;
    private widget.TextBox TempatLahirSaksiTitip;
    private widget.TextBox TempatLahirTitip;
    private widget.Tanggal TglKembali;
    private widget.Tanggal TglLahirKembali;
    private widget.Tanggal TglLahirSaksiKembali;
    private widget.Tanggal TglLahirSaksiTitip;
    private widget.Tanggal TglLahirTitip;
    private widget.Tanggal TglTitip;
    private widget.TextBox Umur;
    private javax.swing.JCheckBox ambildata;
    private javax.swing.JCheckBox ambildata1;
    private widget.Button berkasdigital;
    private widget.Button btnPetugas;
    private widget.Button btnPetugas1;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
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
    private widget.Label jLabel23;
    private widget.Label jLabel24;
    private widget.Label jLabel25;
    private widget.Label jLabel28;
    private widget.Label jLabel3;
    private widget.Label jLabel30;
    private widget.Label jLabel31;
    private widget.Label jLabel4;
    private widget.Label jLabel41;
    private widget.Label jLabel42;
    private widget.Label jLabel43;
    private widget.Label jLabel44;
    private widget.Label jLabel45;
    private widget.Label jLabel48;
    private widget.Label jLabel51;
    private widget.Label jLabel52;
    private widget.Label jLabel53;
    private widget.Label jLabel54;
    private widget.Label jLabel55;
    private widget.Label jLabel56;
    private widget.Label jLabel57;
    private widget.Label jLabel58;
    private widget.Label jLabel59;
    private widget.Label jLabel6;
    private widget.Label jLabel60;
    private widget.Label jLabel61;
    private widget.Label jLabel62;
    private widget.Label jLabel63;
    private widget.Label jLabel64;
    private widget.Label jLabel65;
    private widget.Label jLabel66;
    private widget.Label jLabel67;
    private widget.Label jLabel68;
    private widget.Label jLabel69;
    private widget.Label jLabel7;
    private widget.Label jLabel70;
    private widget.Label jLabel71;
    private widget.Label jLabel72;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollPane1;
    private widget.ScrollPane scrollPane8;
    private widget.ScrollPane scrollPane9;
    private widget.Table tbObat;
    private widget.TextArea textArea1;
    // End of variables declaration//GEN-END:variables

    public void tampil() {
        Valid.tabelKosong(tabMode);
        try {
        
            if(TCari.getText().trim().equals("")){
                ps=koneksi.prepareStatement(
                    "select penitipan_barang.no_surat,reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur,pasien.jk,pasien.tgl_lahir,penitipan_barang.tanggal,"+
                    "penitipan_barang.nama_titip,penitipan_barang.no_ktp_titip,penitipan_barang.tempat_lahir_titip,penitipan_barang.lahir_titip,"+
                    "penitipan_barang.jk_titip,penitipan_barang.alamat_titip,penitipan_barang.hubungan_titip,penitipan_barang.no_telp_titip,"+
                    "penitipan_barang.nama_saksi_titip,penitipan_barang.no_ktp_saksi_titip,penitipan_barang.tempat_lahir_saksi_titip,penitipan_barang.lahir_saksi_titip,"+
                    "penitipan_barang.jk_saksi_titip,penitipan_barang.alamat_saksi_titip,penitipan_barang.hubungan_saksi_titip,penitipan_barang.no_telp_saksi_titip,"+
                    "penitipan_barang.nm_barang,penitipan_barang.tgl_titip,penitipan_barang.jml_titip,penitipan_barang.kondisi_titip,penitipan_barang.lokasi,"+
                    "penitipan_barang.keterangan,penitipan_barang.tgl_kembali,penitipan_barang.jml_kembali,penitipan_barang.kondisi_kembali,"+
                    "penitipan_barang.nama_kembali,penitipan_barang.no_ktp_kembali,penitipan_barang.tempat_lahir_kembali,penitipan_barang.lahir_kembali,"+
                    "penitipan_barang.jk_kembali,penitipan_barang.alamat_kembali,penitipan_barang.hubungan_kembali,penitipan_barang.no_telp_kembali,"+
                    "penitipan_barang.nama_saksi_kembali,penitipan_barang.no_ktp_saksi_kembali,penitipan_barang.tempat_lahir_saksi_kembali,penitipan_barang.lahir_saksi_kembali,"+
                    "penitipan_barang.jk_saksi_kembali,penitipan_barang.alamat_saksi_kembali,penitipan_barang.hubungan_saksi_kembali,penitipan_barang.no_telp_saksi_kembali,"+
                    "penitipan_barang.nip_penerima,p1.nama AS petugaspenerima,penitipan_barang.nip_penyerahan,p2.nama AS petugasserah,penitipan_barang.status from penitipan_barang "+
                    "inner join reg_periksa on penitipan_barang.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "left join petugas p1 on penitipan_barang.nip_penerima=p1.nip "+
                    "left join petugas p2 on penitipan_barang.nip_penyerahan=p2.nip "+
                    "where penitipan_barang.tanggal between ? and ? order by penitipan_barang.tanggal");
            }else{
                ps=koneksi.prepareStatement(
                    "select penitipan_barang.no_surat,reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur,pasien.jk,pasien.tgl_lahir,penitipan_barang.tanggal,"+
                    "penitipan_barang.nama_titip,penitipan_barang.no_ktp_titip,penitipan_barang.tempat_lahir_titip,penitipan_barang.lahir_titip,"+
                    "penitipan_barang.jk_titip,penitipan_barang.alamat_titip,penitipan_barang.hubungan_titip,penitipan_barang.no_telp_titip,"+
                    "penitipan_barang.nama_saksi_titip,penitipan_barang.no_ktp_saksi_titip,penitipan_barang.tempat_lahir_saksi_titip,penitipan_barang.lahir_saksi_titip,"+
                    "penitipan_barang.jk_saksi_titip,penitipan_barang.alamat_saksi_titip,penitipan_barang.hubungan_saksi_titip,penitipan_barang.no_telp_saksi_titip,"+
                    "penitipan_barang.nm_barang,penitipan_barang.tgl_titip,penitipan_barang.jml_titip,penitipan_barang.kondisi_titip,penitipan_barang.lokasi,"+
                    "penitipan_barang.keterangan,penitipan_barang.tgl_kembali,penitipan_barang.jml_kembali,penitipan_barang.kondisi_kembali,"+
                    "penitipan_barang.nama_kembali,penitipan_barang.no_ktp_kembali,penitipan_barang.tempat_lahir_kembali,penitipan_barang.lahir_kembali,"+
                    "penitipan_barang.jk_kembali,penitipan_barang.alamat_kembali,penitipan_barang.hubungan_kembali,penitipan_barang.no_telp_kembali,"+
                    "penitipan_barang.nama_saksi_kembali,penitipan_barang.no_ktp_saksi_kembali,penitipan_barang.tempat_lahir_saksi_kembali,penitipan_barang.lahir_saksi_kembali,"+
                    "penitipan_barang.jk_saksi_kembali,penitipan_barang.alamat_saksi_kembali,penitipan_barang.hubungan_saksi_kembali,penitipan_barang.no_telp_saksi_kembali,"+
                    "penitipan_barang.nip_penerima,p1.nama AS petugaspenerima,penitipan_barang.nip_penyerahan,p2.nama AS petugasserah,penitipan_barang.status from penitipan_barang "+
                    "inner join reg_periksa on penitipan_barang.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "left join petugas p1 on penitipan_barang.nip_penerima=p1.nip "+
                    "left join petugas p2 on penitipan_barang.nip_penyerahan=p2.nip "+
                    "where penitipan_barang.tanggal between ? and ? and "+
                    "(reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? or pasien.nm_pasien like ? or "+
                    "penitipan_barang.alamat_titip like ? or penitipan_barang.nama_titip like ? or penitipan_barang.nm_barang like ? or penitipan_barang.status like ? or "+
                    "penitipan_barang.nip_penerima like ? or p1.nama like ? or penitipan_barang.nip_penyerahan like ? or p2.nama like ?) "+
                    "order by penitipan_barang.tanggal");
            }
                
            try {
                if(TCari.getText().toString().trim().equals("")){
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                }else{
                    ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                    ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                    ps.setString(3,"%"+TCari.getText()+"%");
                    ps.setString(4,"%"+TCari.getText()+"%");
                    ps.setString(5,"%"+TCari.getText()+"%");
                    ps.setString(6,"%"+TCari.getText()+"%");
                    ps.setString(7,"%"+TCari.getText()+"%");
                    ps.setString(8,"%"+TCari.getText()+"%");
                    ps.setString(9,"%"+TCari.getText()+"%");
                    ps.setString(10,"%"+TCari.getText()+"%");
                    ps.setString(11,"%"+TCari.getText()+"%");
                    ps.setString(12,"%"+TCari.getText()+"%");
                    ps.setString(13, "%" + TCari.getText() + "%");
                }
                  
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new String[]{
                        rs.getString("no_surat"), 
                        rs.getString("no_rawat"), 
                        rs.getString("no_rkm_medis"), 
                        rs.getString("nm_pasien"), 
                        rs.getString("umurdaftar") + " " + rs.getString("sttsumur"), 
                        rs.getString("jk"), 
                        rs.getString("tgl_lahir"), 
                        rs.getString("tanggal"), 
                        
                        rs.getString("nama_titip"), 
                        rs.getString("no_ktp_titip"),
                        rs.getString("tempat_lahir_titip"), 
                        rs.getString("lahir_titip"),
                        rs.getString("jk_titip"),
                        rs.getString("alamat_titip"),
                        rs.getString("hubungan_titip"),
                        rs.getString("no_telp_titip"), 
                        
                        rs.getString("nama_saksi_titip"), 
                        rs.getString("no_ktp_saksi_titip"), 
                        rs.getString("tempat_lahir_saksi_titip"), 
                        rs.getString("lahir_saksi_titip"), 
                        rs.getString("jk_saksi_titip"), 
                        rs.getString("alamat_saksi_titip"), 
                        rs.getString("hubungan_saksi_titip"), 
                        rs.getString("no_telp_saksi_titip"), 
                        
                        rs.getString("nm_barang"), 
                        rs.getString("tgl_titip"), 
                        rs.getString("jml_titip"), 
                        rs.getString("kondisi_titip"), 
                        rs.getString("lokasi"), 
                        rs.getString("keterangan"), 
                        rs.getString("tgl_kembali"), 
                        rs.getString("jml_kembali"), 
                        rs.getString("kondisi_kembali"), 
                        
                        rs.getString("nama_kembali"), 
                        rs.getString("no_ktp_kembali"), 
                        rs.getString("tempat_lahir_kembali"), 
                        rs.getString("lahir_kembali"), 
                        rs.getString("jk_kembali"), 
                        rs.getString("alamat_kembali"), 
                        rs.getString("hubungan_kembali"), 
                        rs.getString("no_telp_kembali"),
                        
                        rs.getString("nama_saksi_kembali"), 
                        rs.getString("no_ktp_saksi_kembali"), 
                        rs.getString("tempat_lahir_saksi_kembali"), 
                        rs.getString("lahir_saksi_kembali"), 
                        rs.getString("jk_saksi_kembali"), 
                        rs.getString("alamat_saksi_kembali"), 
                        rs.getString("hubungan_saksi_kembali"), 
                        rs.getString("no_telp_saksi_kembali"),
                        
                        rs.getString("nip_penerima"), 
                        rs.getString("petugaspenerima"), 
                        rs.getString("nip_penyerahan"), 
                        rs.getString("petugasserah"),
                        rs.getString("status")    
                            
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

    private boolean cekNoRawat(String noRawat) {
        try {
            String sql = "SELECT no_rawat FROM penitipan_barang WHERE no_rawat = ?";
            PreparedStatement ps = koneksi.prepareStatement(sql);
            ps.setString(1, noRawat);
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();
            rs.close();
            ps.close();
            return exists;
        } catch (Exception e) {
            System.out.println("Error cekNoRawat: " + e);
            return false;
        }
    }
    
    public void emptTeks() {
        //keluarga/pasien saat titip
        NamaTitip.setText("");
        TempatLahirTitip.setText("");
        TglLahirTitip.setDate(new Date());
        Hubungan.setSelectedIndex(0);
        JKTitip.setSelectedIndex(0);
        NoTelpTitip.setText("");
        NoKTPTitip.setText("");
        AlamatTitip.setText("");
        
        //saksi saat titip
        NamaSaksiTitip.setText("");
        TempatLahirSaksiTitip.setText("");
        TglLahirSaksiTitip.setDate(new Date());
        HubunganSaksiTitip.setSelectedIndex(0);
        JKSaksiTitip.setSelectedIndex(0);
        NoTelpSaksiTitip.setText("");
        NoKTPSaksiTitip.setText("");
        AlamatSaksiTitip.setText("");
        
        //nama barang 1
        NmBarang.setText("");
        TglTitip.setDate(new Date());
        JmlTitip.setText("");
        KondisiDititip.setText("");
        Lokasi.setText("");
        TglKembali.setDate(new Date());
        JmlKembali.setText("");
        KondisiKembali.setText("");
        Keterangan.setText("");
        
        //keluarga/pasien saat pengembalian
        NamaKembali.setText("");
        TempatLahirKembali.setText("");
        TglLahirKembali.setDate(new Date());
        HubunganKembali.setSelectedIndex(0);
        JKKembali.setSelectedIndex(0);
        NoTelpKembali.setText("");
        NoKTPKembali.setText("");
        AlamatKembali.setText("");
        
        //saksi saat pengembalian
        NamaSaksiKembali.setText("");
        TempatLahirSaksiKembali.setText("");
        TglLahirSaksiKembali.setDate(new Date());
        HubunganSaksiKembali.setSelectedIndex(0);
        JKSaksiKembali.setSelectedIndex(0);
        NoTelpSaksiKembali.setText("");
        NoKTPSaksiKembali.setText("");
        AlamatSaksiKembali.setText("");
        
        BtnPrint.setEnabled(false);
        Status.setSelectedIndex(0);
        autoNomor();
        NamaTitip.requestFocus();
    }
    
    private void autoNomor() { 
        bln_angka = "";
        bln_romawi = "";
        bln_angka = Tanggal.getSelectedItem().toString().substring(3,5);
        if (bln_angka.equals("01")) {
            bln_romawi = "I";
        } else if (bln_angka.equals("02")) {
            bln_romawi = "II";
        } else if (bln_angka.equals("03")) {
            bln_romawi = "III";
        } else if (bln_angka.equals("04")) {
            bln_romawi = "IV";
        } else if (bln_angka.equals("05")) {
            bln_romawi = "V";
        } else if (bln_angka.equals("06")) {
            bln_romawi = "VI";
        } else if (bln_angka.equals("07")) {
            bln_romawi = "VII";
        } else if (bln_angka.equals("08")) {
            bln_romawi = "VIII";
        } else if (bln_angka.equals("09")) {
            bln_romawi = "IX";
        } else if (bln_angka.equals("10")) {
            bln_romawi = "X";
        } else if (bln_angka.equals("11")) {
            bln_romawi = "XI";
        } else if (bln_angka.equals("12")) {
            bln_romawi = "XII";
        }
        
        Valid.autoNomerSuratKhusus("select ifnull(MAX(CONVERT(LEFT(no_surat,3),signed)),0), MONTH(tanggal) bln from penitipan_barang where "
                + "tanggal like '%" + Valid.SetTgl(Tanggal.getSelectedItem() + "") + "%' ", "/RSPAR/SPPB" + "/" + bln_romawi + "/" + Tanggal.getSelectedItem().toString().substring(0,2) + "/" + Tanggal.getSelectedItem().toString().substring(6,10), 3, NoSurat);
        bln_angka = Sequel.cariIsi("SELECT MONTH(tanggal) bln FROM penitipan_barang WHERE tanggal like '%" + Valid.SetTgl(Tanggal.getSelectedItem() + "").substring(0, 7) + "%'");
                
    }

 
    private void getData() {
         if(tbObat.getSelectedRow()!= -1){
            NoSurat.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            Umur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            LahirPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),7).toString());            
            
            NamaTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            NoKTPTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString()); 
            TempatLahirTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            Valid.SetTgl(TglLahirTitip,tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            JKTitip.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString().replaceAll("L","Laki-laki").replaceAll("P","Perempuan"));
            AlamatTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());             
            Hubungan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString()); 
            NoTelpTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString()); 
            
            NamaSaksiTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            NoKTPSaksiTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString()); 
            TempatLahirSaksiTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            Valid.SetTgl(TglLahirSaksiTitip,tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            JKSaksiTitip.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString().replaceAll("L","Laki-laki").replaceAll("P","Perempuan"));
            AlamatSaksiTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());             
            HubunganSaksiTitip.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString()); 
            NoTelpSaksiTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString()); 
            
            NmBarang.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            Valid.SetTgl(TglTitip,tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            JmlTitip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
            KondisiDititip.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            Lokasi.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            Keterangan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
            
            Valid.SetTgl(TglKembali,tbObat.getValueAt(tbObat.getSelectedRow(),30).toString());
            JmlKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),31).toString());
            KondisiKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),32).toString());
            
            NamaKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),33).toString());
            NoKTPKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),34).toString()); 
            TempatLahirKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),35).toString());
            Valid.SetTgl(TglLahirKembali,tbObat.getValueAt(tbObat.getSelectedRow(),36).toString());
            JKKembali.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),37).toString().replaceAll("L","Laki-laki").replaceAll("P","Perempuan"));
            AlamatKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),38).toString());             
            HubunganKembali.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),39).toString()); 
            NoTelpKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString()); 
            
            NamaSaksiKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),41).toString());
            NoKTPSaksiKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),42).toString()); 
            TempatLahirSaksiKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),43).toString());
            Valid.SetTgl(TglLahirSaksiKembali,tbObat.getValueAt(tbObat.getSelectedRow(),44).toString());
            JKSaksiKembali.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),45).toString().replaceAll("L","Laki-laki").replaceAll("P","Perempuan"));
            AlamatSaksiKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),46).toString());             
            HubunganSaksiKembali.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),47).toString()); 
            NoTelpSaksiKembali.setText(tbObat.getValueAt(tbObat.getSelectedRow(),48).toString()); 
            
            //NIPPenerima.setText(tbObat.getValueAt(tbObat.getSelectedRow(),49).toString());
            //NamaPetugasTerima.setText(tbObat.getValueAt(tbObat.getSelectedRow(),50).toString());
            //NIPPenyerahan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),51).toString());
            //NamaPetugasSerah.setText(tbObat.getValueAt(tbObat.getSelectedRow(),52).toString());
            Status.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),53).toString()); 
        }
    }

    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,reg_periksa.tgl_registrasi,"+
                    "reg_periksa.umurdaftar,reg_periksa.sttsumur from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,TNoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                    TPasien.setText(rs.getString("nm_pasien"));
                    JK.setText(rs.getString("jk"));
                    LahirPasien.setText(rs.getString("tgl_lahir"));
                    Umur.setText(rs.getString("umurdaftar")+" "+rs.getString("sttsumur"));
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
    
    public void setNoRm(String norwt,Date tgl2) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari2.setDate(tgl2);
        isRawat();
        ChkInput.setSelected(true);
        isForm();
    }
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,350));
            FormInput.setVisible(true);      
            ChkInput.setVisible(true);
        }else if(ChkInput.isSelected()==false){           
            ChkInput.setVisible(false);            
            PanelInput.setPreferredSize(new Dimension(WIDTH,20));
            FormInput.setVisible(false);      
            ChkInput.setVisible(true);
        }
    }
       
    
    public void isCek() {
        BtnSimpan.setEnabled(akses.getsurat_sakit());
        BtnHapus.setEnabled(akses.getsurat_sakit());
        BtnEdit.setEnabled(akses.getsurat_sakit());
        BtnPrint.setEnabled(akses.getsurat_sakit());
        
        // Jika user adalah Admin Utama, beri akses penuh
        if (akses.getkode().equals("Admin Utama")) {
            NIPPenerima.setEditable(true);
            btnPetugas.setEnabled(true);
            NIPPenyerahan.setEditable(true);
            btnPetugas1.setEnabled(true);            
            return; // Keluar agar tidak lanjut ke pengecekan lainnya
        }
        
        if (akses.getjml2() < 1) {
            NIPPenerima.setEditable(false);
            btnPetugas.setEnabled(false);
            NIPPenerima.setText("");
            NamaPetugasTerima.setText("");

            NIPPenyerahan.setEditable(false);
            btnPetugas1.setEnabled(false);
            NIPPenyerahan.setText("");
            NamaPetugasSerah.setText("");
            
            JOptionPane.showMessageDialog(null, "Anda tidak memiliki akses!");
            return; // Hentikan proses lebih awal
        }

        // Cek apakah no_rawat sudah ada di database
        boolean rawatAda = false;
        try {
            PreparedStatement ps = koneksi.prepareStatement(
                "SELECT COUNT(*) FROM penitipan_barang WHERE no_rawat = ?"
            );
            ps.setString(1, TNoRw.getText()); // Ambil no_rawat dari form
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                rawatAda = true;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
                System.out.println("Notif : " + e);
        }

        if (rawatAda) {
            // Jika no_rawat ditemukan, isi NIPPenyerahan dan kosongkan NIPPenerima
            NIPPenerima.setText(""); 
            NIPPenerima.setEditable(false);
            btnPetugas.setEnabled(false);
            BtnSimpan.setEnabled(false);

            NIPPenyerahan.setEditable(false);
            btnPetugas1.setEnabled(false);
            NIPPenyerahan.setText(akses.getkode()); // User login jadi penyerah barang

            // Pastikan NamaPetugasSerah mendapatkan data
            String namaPetugasSerah = petugas.tampil3(NIPPenyerahan.getText());
            NamaPetugasSerah.setText(namaPetugasSerah);
        } else {
            // Jika tidak ditemukan, isi NIPPenerima dan kosongkan NIPPenyerahan
            NIPPenerima.setEditable(false);
            btnPetugas.setEnabled(false);
            NIPPenerima.setText(akses.getkode());

            NamaPetugasTerima.setText(petugas.tampil3(NIPPenerima.getText()));

            if (NamaPetugasTerima.getText().isEmpty()) {
                NIPPenerima.setText(""); // Reset jika bukan petugas
                JOptionPane.showMessageDialog(null, "User login bukan petugas!");
            }

            // Kosongkan NIP Penyerahan
            NIPPenyerahan.setEditable(false);
            btnPetugas1.setEnabled(false);
            NIPPenyerahan.setText("");
            NamaPetugasSerah.setText("");
        }
    }


    private void ganti() {
            if(Sequel.mengedittf("penitipan_barang", "no_surat=?", 
            "no_surat=?, no_rawat=?, tanggal=?, nama_titip=?, no_ktp_titip=?, tempat_lahir_titip=?, lahir_titip=?, jk_titip=?, alamat_titip=?, hubungan_titip=?, no_telp_titip=?, " +
            "nama_saksi_titip=?, no_ktp_saksi_titip=?, tempat_lahir_saksi_titip=?, lahir_saksi_titip=?, jk_saksi_titip=?, alamat_saksi_titip=?, hubungan_saksi_titip=?, no_telp_saksi_titip=?, " +
            "nm_barang=?, tgl_titip=?, jml_titip=?, kondisi_titip=?, lokasi=?, keterangan=?, " +
            "tgl_kembali=?, jml_kembali=?, kondisi_kembali=?, " +
            "nama_kembali=?, no_ktp_kembali=?, tempat_lahir_kembali=?, lahir_kembali=?, jk_kembali=?, alamat_kembali=?, hubungan_kembali=?, no_telp_kembali=?, " +
            "nama_saksi_kembali=?, no_ktp_saksi_kembali=?, tempat_lahir_saksi_kembali=?, lahir_saksi_kembali=?, jk_saksi_kembali=?, alamat_saksi_kembali=?, hubungan_saksi_kembali=?, no_telp_saksi_kembali=?, " +
            "nip_penerima=?, nip_penyerahan=?, status=?", 
            48, new String[]{
                NoSurat.getText(), TNoRw.getText(), Valid.SetTgl(Tanggal.getSelectedItem()+""),
                NamaTitip.getText(), NoKTPTitip.getText(), TempatLahirTitip.getText(), 
                Valid.SetTgl(TglLahirTitip.getSelectedItem()+""), JKTitip.getSelectedItem().toString().substring(0,1),
                AlamatTitip.getText(), Hubungan.getSelectedItem().toString(), NoTelpTitip.getText(),

                NamaSaksiTitip.getText(), NoKTPSaksiTitip.getText(), TempatLahirSaksiTitip.getText(), 
                Valid.SetTgl(TglLahirSaksiTitip.getSelectedItem()+""), JKSaksiTitip.getSelectedItem().toString().substring(0,1),
                AlamatSaksiTitip.getText(), HubunganSaksiTitip.getSelectedItem().toString(), NoTelpSaksiTitip.getText(),

                NmBarang.getText(), Valid.SetTgl(TglTitip.getSelectedItem()+""), JmlTitip.getText(), 
                KondisiDititip.getText(), Lokasi.getText(), Keterangan.getText(),

                Valid.SetTgl(TglKembali.getSelectedItem()+""), JmlKembali.getText(), KondisiKembali.getText(),

                NamaKembali.getText(), NoKTPKembali.getText(), TempatLahirKembali.getText(), 
                Valid.SetTgl(TglLahirKembali.getSelectedItem()+""), JKKembali.getSelectedItem().toString().substring(0,1),
                AlamatKembali.getText(), HubunganKembali.getSelectedItem().toString(), NoTelpKembali.getText(),

                NamaSaksiKembali.getText(), NoKTPSaksiKembali.getText(), TempatLahirSaksiKembali.getText(), 
                Valid.SetTgl(TglLahirSaksiKembali.getSelectedItem()+""), JKSaksiKembali.getSelectedItem().toString().substring(0,1),
                AlamatSaksiKembali.getText(), HubunganSaksiKembali.getSelectedItem().toString(), NoTelpSaksiKembali.getText(),

                NIPPenerima.getText(), NIPPenyerahan.getText(), 
                Status.getSelectedItem().toString(),
                tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString()
        }) == true) {
            tbObat.setValueAt(NoSurat.getText(), tbObat.getSelectedRow(), 0);
            tbObat.setValueAt(TNoRw.getText(), tbObat.getSelectedRow(), 1);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(), 2);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(), 3);
            tbObat.setValueAt(Umur.getText(),tbObat.getSelectedRow(), 4);
            tbObat.setValueAt(JK.getText(),tbObat.getSelectedRow(), 5);
            tbObat.setValueAt(LahirPasien.getText(),tbObat.getSelectedRow(), 6);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+""), tbObat.getSelectedRow(), 7);

            tbObat.setValueAt(NamaTitip.getText(), tbObat.getSelectedRow(), 8);
            tbObat.setValueAt(NoKTPTitip.getText(), tbObat.getSelectedRow(), 9);
            tbObat.setValueAt(TempatLahirTitip.getText(), tbObat.getSelectedRow(), 10);
            tbObat.setValueAt(Valid.SetTgl(TglLahirTitip.getSelectedItem()+""), tbObat.getSelectedRow(), 11);
            tbObat.setValueAt(JKTitip.getSelectedItem().toString().substring(0,1), tbObat.getSelectedRow(), 12);
            tbObat.setValueAt(AlamatTitip.getText(), tbObat.getSelectedRow(), 13);
            tbObat.setValueAt(Hubungan.getSelectedItem().toString(), tbObat.getSelectedRow(), 14);
            tbObat.setValueAt(NoTelpTitip.getText(), tbObat.getSelectedRow(), 15);
            
            tbObat.setValueAt(NamaSaksiTitip.getText(), tbObat.getSelectedRow(), 16);
            tbObat.setValueAt(NoKTPSaksiTitip.getText(), tbObat.getSelectedRow(), 17);
            tbObat.setValueAt(TempatLahirSaksiTitip.getText(), tbObat.getSelectedRow(), 18);
            tbObat.setValueAt(Valid.SetTgl(TglLahirSaksiTitip.getSelectedItem()+""), tbObat.getSelectedRow(), 19);
            tbObat.setValueAt(JKSaksiTitip.getSelectedItem().toString().substring(0,1), tbObat.getSelectedRow(), 20);
            tbObat.setValueAt(AlamatSaksiTitip.getText(), tbObat.getSelectedRow(), 21);
            tbObat.setValueAt(HubunganSaksiTitip.getSelectedItem().toString(), tbObat.getSelectedRow(), 22);
            tbObat.setValueAt(NoTelpSaksiTitip.getText(), tbObat.getSelectedRow(), 23);

            tbObat.setValueAt(NmBarang.getText(), tbObat.getSelectedRow(), 24);
            tbObat.setValueAt(Valid.SetTgl(TglTitip.getSelectedItem()+""), tbObat.getSelectedRow(), 25);
            tbObat.setValueAt(JmlTitip.getText(), tbObat.getSelectedRow(), 26);
            tbObat.setValueAt(KondisiDititip.getText(), tbObat.getSelectedRow(), 27);
            tbObat.setValueAt(Lokasi.getText(), tbObat.getSelectedRow(), 28);
            tbObat.setValueAt(Keterangan.getText(), tbObat.getSelectedRow(), 29);

            tbObat.setValueAt(Valid.SetTgl(TglKembali.getSelectedItem()+""), tbObat.getSelectedRow(), 30);
            tbObat.setValueAt(JmlKembali.getText(), tbObat.getSelectedRow(), 31);
            tbObat.setValueAt(KondisiKembali.getText(), tbObat.getSelectedRow(), 32);
            
            tbObat.setValueAt(NamaKembali.getText(), tbObat.getSelectedRow(), 33);
            tbObat.setValueAt(NoKTPKembali.getText(), tbObat.getSelectedRow(), 34);
            tbObat.setValueAt(TempatLahirKembali.getText(), tbObat.getSelectedRow(), 35);
            tbObat.setValueAt(Valid.SetTgl(TglLahirKembali.getSelectedItem()+""), tbObat.getSelectedRow(), 36);
            tbObat.setValueAt(JKKembali.getSelectedItem().toString().substring(0,1), tbObat.getSelectedRow(), 37);
            tbObat.setValueAt(AlamatKembali.getText(), tbObat.getSelectedRow(), 38);
            tbObat.setValueAt(HubunganKembali.getSelectedItem().toString(), tbObat.getSelectedRow(), 39);
            tbObat.setValueAt(NoTelpKembali.getText(), tbObat.getSelectedRow(), 40);
            
            tbObat.setValueAt(NamaSaksiKembali.getText(), tbObat.getSelectedRow(), 41);
            tbObat.setValueAt(NoKTPSaksiKembali.getText(), tbObat.getSelectedRow(), 42);
            tbObat.setValueAt(TempatLahirSaksiKembali.getText(), tbObat.getSelectedRow(), 43);
            tbObat.setValueAt(Valid.SetTgl(TglLahirSaksiKembali.getSelectedItem()+""), tbObat.getSelectedRow(), 44);
            tbObat.setValueAt(JKSaksiKembali.getSelectedItem().toString().substring(0,1), tbObat.getSelectedRow(), 45);
            tbObat.setValueAt(AlamatSaksiKembali.getText(), tbObat.getSelectedRow(), 46);
            tbObat.setValueAt(HubunganSaksiKembali.getSelectedItem().toString(), tbObat.getSelectedRow(), 47);
            tbObat.setValueAt(NoTelpSaksiKembali.getText(), tbObat.getSelectedRow(), 48);

            tbObat.setValueAt(NIPPenerima.getText(), tbObat.getSelectedRow(), 49);
            tbObat.setValueAt(NamaPetugasTerima.getText(), tbObat.getSelectedRow(), 50);
            tbObat.setValueAt(NIPPenyerahan.getText(), tbObat.getSelectedRow(), 51);
            tbObat.setValueAt(NamaPetugasSerah.getText(), tbObat.getSelectedRow(), 52);
            tbObat.setValueAt(Status.getSelectedItem().toString(), tbObat.getSelectedRow(), 53);

            emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from penitipan_barang where no_surat=?",1,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }
    
    private void isPhoto(){
        if(ChkAccor.isSelected()==true){
            ChkAccor.setVisible(false);
            PanelAccor.setPreferredSize(new Dimension(480,HEIGHT));
            FormPhoto.setVisible(true);  
            ChkAccor.setVisible(true);
        }else if(ChkAccor.isSelected()==false){    
            ChkAccor.setVisible(false);
            PanelAccor.setPreferredSize(new Dimension(15,HEIGHT));
            FormPhoto.setVisible(false);  
            ChkAccor.setVisible(true);
        }
    }

    private void panggilPhotoPengembalian() {
        if (FormPhoto.isVisible() == true) {
            lokasifilepengembalian = "";
            String kode = "";

            try {
                // 1. Cari kode dari master_berkas_digital berdasarkan nama yang mengandung "pengembalian"
                PreparedStatement psKode = koneksi.prepareStatement(
                    "SELECT kode FROM master_berkas_digital WHERE nama LIKE ?");
                psKode.setString(1, "%pengembalian%");

                ResultSet rsKode = psKode.executeQuery();
                if (rsKode.next()) {
                    kode = rsKode.getString("kode");
                }
                rsKode.close();
                psKode.close();

                // 2. Jika kode tidak ditemukan, tampilkan pesan dan hentikan eksekusi
                if (kode.isEmpty()) {
                    LoadHTML2.setText("<html><body><center><br><br>" +
                                      "<font face='tahoma' size='2' color='#434343'>Foto pengembalian tidak ditemukan</font>" +
                                      "</center></body></html>");
                    return;
                }

                // 3. Cari lokasi file dari tabel berkas_digital_perawatan berdasarkan no_rawat dan kode
                PreparedStatement psFile = koneksi.prepareStatement(
                    "SELECT lokasi_file FROM berkas_digital_perawatan " +
                    "WHERE no_rawat = ? AND kode = ?");
                psFile.setString(1, TNoRw.getText().trim());
                psFile.setString(2, kode);

                ResultSet rsFile = psFile.executeQuery();
                if (rsFile.next()) {
                    lokasifilepengembalian = rsFile.getString("lokasi_file");

                    // 4. Jika file kosong atau tidak ada, tampilkan pesan "Kosong"
                    if (lokasifilepengembalian == null || lokasifilepengembalian.equals("") || lokasifilepengembalian.equals("-")) {
                        lokasifilepengembalian = "";
                        LoadHTML2.setText("<html><body><center><br><br>" +
                                          "<font face='tahoma' size='2' color='#434343'>Kosong</font>" +
                                          "</center></body></html>");
                    } else {
                        // 🔥 5. Perbaiki path URL agar sesuai dengan struktur folder "berkasrawat/"
                        String imageUrl = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" +
                                          koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + 
                                          "/berkasrawat/" + lokasifilepengembalian;

                        LoadHTML2.setText("<html><body><center>" +
                            "<img src='" + imageUrl + "' alt='photo' width='500' height='500'/>" +
                            "</center></body></html>");

                        // Debugging: Cetak URL gambar ke console untuk memastikan path benar
                        //System.out.println("URL Gambar: " + imageUrl);
                    }
                } else {
                    // Jika tidak ada file ditemukan
                    lokasifilepengembalian = "";
                    LoadHTML2.setText("<html><body><center><br><br>" +
                                      "<font face='tahoma' size='2' color='#434343'>Kosong</font>" +
                                      "</center></body></html>");
                }

                // Tutup koneksi
                rsFile.close();
                psFile.close();
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            }
        }
    }
        
        private void panggilPhotoPenitipan() {
        if (FormPhoto.isVisible() == true) {
            lokasifilepenitipan = "";
            String kode = "";

            try {
                // 1. Cari kode dari master_berkas_digital berdasarkan nama yang mengandung "penitipan"
                PreparedStatement psKode = koneksi.prepareStatement(
                    "SELECT kode FROM master_berkas_digital WHERE nama LIKE ?");
                psKode.setString(1, "%penitipan%");

                ResultSet rsKode = psKode.executeQuery();
                if (rsKode.next()) {
                    kode = rsKode.getString("kode");
                }
                rsKode.close();
                psKode.close();

                // 2. Jika kode tidak ditemukan, tampilkan pesan dan hentikan eksekusi
                if (kode.isEmpty()) {
                    LoadHTML2.setText("<html><body><center><br><br>" +
                                      "<font face='tahoma' size='2' color='#434343'>Berkas tidak ditemukan</font>" +
                                      "</center></body></html>");
                    return;
                }

                // 3. Cari lokasi file dari tabel berkas_digital_perawatan berdasarkan no_rawat dan kode
                PreparedStatement psFile = koneksi.prepareStatement(
                    "SELECT lokasi_file FROM berkas_digital_perawatan " +
                    "WHERE no_rawat = ? AND kode = ?");
                psFile.setString(1, TNoRw.getText().trim());
                psFile.setString(2, kode);

                ResultSet rsFile = psFile.executeQuery();
                if (rsFile.next()) {
                    lokasifilepenitipan = rsFile.getString("lokasi_file");

                    // 4. Jika file kosong atau tidak ada, tampilkan pesan "Kosong"
                    if (lokasifilepenitipan == null || lokasifilepenitipan.equals("") || lokasifilepenitipan.equals("-")) {
                        lokasifilepenitipan = "";
                        LoadHTML2.setText("<html><body><center><br><br>" +
                                          "<font face='tahoma' size='2' color='#434343'>Kosong</font>" +
                                          "</center></body></html>");
                    } else {
                        // 🔥 5. Perbaiki path URL agar sesuai dengan struktur folder "berkasrawat/"
                        String imageUrl = "http://" + koneksiDB.HOSTHYBRIDWEB() + ":" +
                                          koneksiDB.PORTWEB() + "/" + koneksiDB.HYBRIDWEB() + 
                                          "/berkasrawat/" + lokasifilepenitipan;

                        LoadHTML2.setText("<html><body><center>" +
                            "<img src='" + imageUrl + "' alt='photo' width='500' height='500'/>" +
                            "</center></body></html>");

                        // Debugging: Cetak URL gambar ke console untuk memastikan path benar
                        //System.out.println("URL Gambar: " + imageUrl);
                    }
                } else {
                    // Jika tidak ada file ditemukan
                    lokasifilepenitipan = "";
                    LoadHTML2.setText("<html><body><center><br><br>" +
                                      "<font face='tahoma' size='2' color='#434343'>Kosong</font>" +
                                      "</center></body></html>");
                }

                // Tutup koneksi
                rsFile.close();
                psFile.close();
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            }
        }
    }



}



