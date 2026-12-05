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
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import kepegawaian.DlgCariPetugas;


/**
 *
 * @author perpustakaan
 */
public final class RMEdukasiPasienKeluargaRawatJalan extends javax.swing.JDialog {
    private Timer timerJam;
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;    
    private DlgCariPetugas petugas;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    private String finger="";
    private StringBuilder htmlContent;
    private String TANGGALMUNDUR="yes",pilihan="";
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMEdukasiPasienKeluargaRawatJalan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Tgl.Lahir","JK","Tanggal","Bicara","Keterangan Bicara","Bahasa Sehari-hari","Keterangan Bahasa Sehari-hari",
            "Perlu Penerjemah","Keterangan Penerjemah","Bahasa Isyarat","Cara Belajar","Hambatan Belajar","Keterangan Hambatan Belajar","Kemampuan Belajar", 
            "Keterangan Kemampuan Belajar","Pendidikan Pasien","Penyakitnya Merupakan","Keterangan Penyakitnya Merupakan","Keputusan Memilih Layanan", 
            "Keterangan Keputusan Memilih Layanan","Keyakinan Terhadap Terapi","Keterangan Keyakinan Terhadap Terapi","Aspek Keyakinan Dipertimbangkan", 
            "Keterangan Aspek Keyakinan Dipertimbangkan","Kesediaan Menerima Informasi",
            "Penjelasan Penyakit","Hasil Pemeriksaan","Tindakan Medis","Perkiraan Hari Rawat","Penjelasan Komplikasi","Medis Lain",
            "Nama Obat","Aturan Pakai","Jumlah Obat","Cara Penyimpanan","Efek Samping","Kontraindikasi","Interaksi Obat dan Makanan","Pengobatan Lain",
            "Farmakologi","Non-Farmakologi","Nyeri Lain",
            "Fisioterapi","Rehabilitasi Lain",
            "Informasi Hak dan Kewajiban","Perawatan Luka","Penggunaan Alat Medis","Keamanan Lingkungan Bermain","Penanganan Lanjutan","Keamanan Lingkungan dirumah","Peralatan dirumah","Cuci Tangan","Kesehatan Ibu dan Anak","Keperawatan Lain",
            "Bimbingan Rohani","Konseling Rohani","Rohaniawan Lain",
            "Diet","Diet Lain",
            "Diskusi","Demonstrasi","Praktek","Observasi","Ceramah","Media","Waktu",
            "Nama PJ","Umur","No KTP","JK","No Telp","Hubungan",
            "NIP","Petugas"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 77; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(105);
            }else if(i==1){
                column.setPreferredWidth(65);
            }else if(i==2){
                column.setPreferredWidth(160);
            }else if(i==3){
                column.setPreferredWidth(65);
            }else if(i==4){
                column.setPreferredWidth(25);
            }else if(i==5){
                column.setPreferredWidth(122);
            }else if(i==6){
                column.setPreferredWidth(90);
            }else if(i==7){
                column.setPreferredWidth(150);
            }else if(i==8){
                column.setPreferredWidth(100);
            }else if(i==9){
                column.setPreferredWidth(160);
            }else if(i==10){
                column.setPreferredWidth(96);
            }else if(i==11){
                column.setPreferredWidth(150);
            }else if(i==12){
                column.setPreferredWidth(80);
            }else if(i==13){
                column.setPreferredWidth(110);
            }else if(i==14){
                column.setPreferredWidth(104);
            }else if(i==15){
                column.setPreferredWidth(156);
            }else if(i==16){
                column.setPreferredWidth(170);
            }else if(i==17){
                column.setPreferredWidth(170);
            }else if(i==18){
                column.setPreferredWidth(98);
            }else if(i==19){
                column.setPreferredWidth(122);
            }else if(i==20){
                column.setPreferredWidth(182);
            }else if(i==21){
                column.setPreferredWidth(143);
            }else if(i==22){
                column.setPreferredWidth(204);
            }else if(i==23){
                column.setPreferredWidth(197);
            }else if(i==24){
                column.setPreferredWidth(198);
            }else if(i==25){
                column.setPreferredWidth(175);
            }else if(i==26){
                column.setPreferredWidth(235);
            }else if(i==27){
                column.setPreferredWidth(160);
            }else if(i==28){
                column.setPreferredWidth(160);
            }else if(i==29){
                column.setPreferredWidth(200);
            }else if(i==30){
                column.setPreferredWidth(236);
            }else if(i==31){
                column.setPreferredWidth(155);
            }else if(i==32){
                column.setPreferredWidth(90);
            }else if(i==33){
                column.setPreferredWidth(150);
            }else if(i==34){
                column.setPreferredWidth(125);
            }else if(i==35){
                column.setPreferredWidth(100);
            }else if(i==36){
                column.setPreferredWidth(140);
            }else if(i==37){
                column.setPreferredWidth(120);
            }else if(i==38){
                column.setPreferredWidth(130);
            }else if(i==39){
                column.setPreferredWidth(105);
            }else if(i==40){
                column.setPreferredWidth(90);
            }else if(i==41){
                column.setPreferredWidth(110);
            }else if(i==42){
                column.setPreferredWidth(80);
            }else if(i==43){
                column.setPreferredWidth(100);
            }else if(i==44){
                column.setPreferredWidth(160);
            }else if(i==45){
                column.setPreferredWidth(140);
            }else if(i==46){
                column.setPreferredWidth(120);
            }else if(i==47){
                column.setPreferredWidth(100);
            }else if(i==48){
                column.setPreferredWidth(150);
            }else if(i==49){
                column.setPreferredWidth(130);
            }else if(i==50){
                column.setPreferredWidth(125);
            }else if(i==51){
                column.setPreferredWidth(140);
            }else if(i==52){
                column.setPreferredWidth(135);
            }else if(i==53){
                column.setPreferredWidth(95);
            }else if(i==54){
                column.setPreferredWidth(85);
            }else if(i==55){
                column.setPreferredWidth(105);
            }else if(i==56){
                column.setPreferredWidth(100);
            }else if(i==57){
                column.setPreferredWidth(160);
            }else if(i==58){
                column.setPreferredWidth(150);
            }else if(i==59){
                column.setPreferredWidth(140);
            }else if(i==60){
                column.setPreferredWidth(135);
            }else if(i==61){
                column.setPreferredWidth(110);
            }else if(i==62){
                column.setPreferredWidth(120);
            }else if(i==63){
                column.setPreferredWidth(125);
            }else if(i==64){
                column.setPreferredWidth(155);
            }else if(i==65){
                column.setPreferredWidth(145);
            }else if(i==66){
                column.setPreferredWidth(150);
            }else if(i==67){
                column.setPreferredWidth(130);
            }else if(i==68){
                column.setPreferredWidth(120);
            }else if(i==69){
                column.setPreferredWidth(160);
            }else if(i==70){
                column.setPreferredWidth(145);
            }else if(i==71){
                column.setPreferredWidth(135);
            }else if(i==72){
                column.setPreferredWidth(140);
            }else if(i==73){
                column.setPreferredWidth(135);
            }else if(i==74){
                column.setPreferredWidth(100);
            }else if(i==75){
                column.setPreferredWidth(100);
            }else if(i==76){
                column.setPreferredWidth(100);
            }
            
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        KdPetugas.setDocument(new batasInput((byte)20).getKata(KdPetugas));
        KeteranganBicara.setDocument(new batasInput((byte)50).getKata(KeteranganBicara));
        KeteranganPenerjemah.setDocument(new batasInput((byte)50).getKata(KeteranganPenerjemah));
        KeteranganBahasa.setDocument(new batasInput((byte)50).getKata(KeteranganBahasa));
        KeteranganHambatanBelajar.setDocument(new batasInput((byte)50).getKata(KeteranganHambatanBelajar));
        KeteranganKemampuanBelajar.setDocument(new batasInput((byte)50).getKata(KeteranganKemampuanBelajar));
        KeteranganPenyakitnyaMerupakan.setDocument(new batasInput((byte)50).getKata(KeteranganPenyakitnyaMerupakan));
        KeteranganKeputusanMemilihLayanan.setDocument(new batasInput((byte)50).getKata(KeteranganKeputusanMemilihLayanan));
        KeteranganKeyakinanTerhadapHasil.setDocument(new batasInput((byte)50).getKata(KeteranganKeyakinanTerhadapHasil));
        KeteranganAspekKeyakinan.setDocument(new batasInput((byte)50).getKata(KeteranganAspekKeyakinan));
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
        MedisLain.setDocument(new batasInput((int)100).getKata(MedisLain));
        ObatLain.setDocument(new batasInput((int)100).getKata(ObatLain));
        NyeriLain.setDocument(new batasInput((int)100).getKata(NyeriLain));
        RehabLain.setDocument(new batasInput((int)100).getKata(RehabLain));
        KeperawatanLain.setDocument(new batasInput((int)100).getKata(KeperawatanLain));
        RohaniLain.setDocument(new batasInput((int)100).getKata(RohaniLain));
        DietLain.setDocument(new batasInput((int)100).getKata(MedisLain));
        Waktu.setDocument(new batasInput((int)3).getKata(Waktu));
        NamaPJ.setDocument(new batasInput((byte)50).getKata(NamaPJ));
        NoKTP.setDocument(new batasInput((byte)20).getKata(NoKTP)); 
        UmurPJ.setDocument(new batasInput((byte)3).getKata(UmurPJ));  
        NoTelp.setDocument(new batasInput((byte)30).getKata(NoTelp));            
                
        ChkInput.setSelected(false);
        isForm();
        jam();
        
        try {
            TANGGALMUNDUR=koneksiDB.TANGGALMUNDUR();
        } catch (Exception e) {
            TANGGALMUNDUR="yes";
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
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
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
        MnEdukasiPasienKeluarga = new javax.swing.JMenuItem();
        LoadHTML = new widget.editorpane();
        JK = new widget.TextBox();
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
        KdPetugas = new widget.TextBox();
        NmPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jSeparator2 = new javax.swing.JSeparator();
        Bicara = new widget.ComboBox();
        KeteranganBicara = new widget.TextBox();
        jLabel45 = new widget.Label();
        jLabel99 = new widget.Label();
        jLabel46 = new widget.Label();
        KeteranganBahasa = new widget.TextBox();
        Bahasa = new widget.TextBox();
        jLabel47 = new widget.Label();
        Penerjemah = new widget.ComboBox();
        KeteranganPenerjemah = new widget.TextBox();
        jLabel48 = new widget.Label();
        BahasaIsyarat = new widget.ComboBox();
        jLabel49 = new widget.Label();
        CaraBelajar = new widget.ComboBox();
        jLabel50 = new widget.Label();
        HambatanBelajar = new widget.ComboBox();
        KeteranganHambatanBelajar = new widget.TextBox();
        jLabel51 = new widget.Label();
        KemampuanBelajar = new widget.ComboBox();
        KeteranganKemampuanBelajar = new widget.TextBox();
        jLabel52 = new widget.Label();
        jLabel53 = new widget.Label();
        jLabel54 = new widget.Label();
        jLabel55 = new widget.Label();
        jLabel56 = new widget.Label();
        jLabel57 = new widget.Label();
        PenyakitnyaMerupakan = new widget.ComboBox();
        KeteranganPenyakitnyaMerupakan = new widget.TextBox();
        jLabel58 = new widget.Label();
        KeputusanMemilihLayanan = new widget.ComboBox();
        KeteranganKeputusanMemilihLayanan = new widget.TextBox();
        KeteranganKeyakinanTerhadapHasil = new widget.TextBox();
        KeyakinanTerhadapHasil = new widget.ComboBox();
        jLabel59 = new widget.Label();
        jLabel60 = new widget.Label();
        AspekKeyakinan = new widget.ComboBox();
        KeteranganAspekKeyakinan = new widget.TextBox();
        jLabel61 = new widget.Label();
        jLabel62 = new widget.Label();
        jLabel63 = new widget.Label();
        jLabel64 = new widget.Label();
        Pendidikan = new widget.TextBox();
        jLabel9 = new widget.Label();
        jLabel65 = new widget.Label();
        KesediaanInformasi = new widget.ComboBox();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel100 = new widget.Label();
        jLabel67 = new widget.Label();
        jLabel66 = new widget.Label();
        jLabel68 = new widget.Label();
        Diet = new widget.ComboBox();
        jLabel74 = new widget.Label();
        jLabel75 = new widget.Label();
        jLabel76 = new widget.Label();
        jLabel77 = new widget.Label();
        jLabel78 = new widget.Label();
        jLabel79 = new widget.Label();
        jLabel80 = new widget.Label();
        jLabel81 = new widget.Label();
        jLabel82 = new widget.Label();
        MedisLain = new widget.TextBox();
        jLabel72 = new widget.Label();
        jLabel84 = new widget.Label();
        jLabel85 = new widget.Label();
        jLabel86 = new widget.Label();
        Komplikasi = new widget.ComboBox();
        Prognosa = new widget.ComboBox();
        Hasil = new widget.ComboBox();
        Tindakan = new widget.ComboBox();
        Hari = new widget.ComboBox();
        jLabel87 = new widget.Label();
        Farmakologi = new widget.ComboBox();
        jLabel88 = new widget.Label();
        Nonfarma = new widget.ComboBox();
        jLabel89 = new widget.Label();
        DietLain = new widget.TextBox();
        jLabel90 = new widget.Label();
        NamaObat = new widget.ComboBox();
        jLabel91 = new widget.Label();
        Aturan = new widget.ComboBox();
        jLabel92 = new widget.Label();
        Jumlah = new widget.ComboBox();
        jLabel93 = new widget.Label();
        Penyimpanan = new widget.ComboBox();
        jLabel94 = new widget.Label();
        Efek = new widget.ComboBox();
        jLabel95 = new widget.Label();
        Kontraindikasi = new widget.ComboBox();
        jLabel96 = new widget.Label();
        ObatLain = new widget.TextBox();
        jLabel83 = new widget.Label();
        NyeriLain = new widget.TextBox();
        jLabel97 = new widget.Label();
        Fisio = new widget.ComboBox();
        jLabel98 = new widget.Label();
        Bimbingan = new widget.ComboBox();
        jLabel101 = new widget.Label();
        Konseling = new widget.ComboBox();
        jLabel102 = new widget.Label();
        RohaniLain = new widget.TextBox();
        jLabel103 = new widget.Label();
        RehabLain = new widget.TextBox();
        jLabel104 = new widget.Label();
        jLabel105 = new widget.Label();
        HakKewajiban = new widget.ComboBox();
        jLabel106 = new widget.Label();
        jLabel107 = new widget.Label();
        Luka = new widget.ComboBox();
        jLabel108 = new widget.Label();
        AlatMedis = new widget.ComboBox();
        jLabel109 = new widget.Label();
        Bermain = new widget.ComboBox();
        jLabel110 = new widget.Label();
        Penanganan = new widget.ComboBox();
        jLabel111 = new widget.Label();
        Keamanan = new widget.ComboBox();
        jLabel112 = new widget.Label();
        Alat = new widget.ComboBox();
        jLabel113 = new widget.Label();
        CuciTangan = new widget.ComboBox();
        jLabel114 = new widget.Label();
        KeperawatanLain = new widget.TextBox();
        jSeparator4 = new javax.swing.JSeparator();
        jLabel115 = new widget.Label();
        jLabel116 = new widget.Label();
        Diskusi = new widget.ComboBox();
        jLabel117 = new widget.Label();
        Waktu = new widget.TextBox();
        jLabel118 = new widget.Label();
        Demonstrasi = new widget.ComboBox();
        jLabel119 = new widget.Label();
        Praktek = new widget.ComboBox();
        jLabel120 = new widget.Label();
        Observasi = new widget.ComboBox();
        jLabel121 = new widget.Label();
        jLabel14 = new widget.Label();
        jLabel10 = new widget.Label();
        NamaPJ = new widget.TextBox();
        jLabel11 = new widget.Label();
        JKPJ = new widget.ComboBox();
        NoTelp = new widget.TextBox();
        jLabel20 = new widget.Label();
        jLabel44 = new widget.Label();
        UmurPJ = new widget.TextBox();
        jLabel15 = new widget.Label();
        NoKTP = new widget.TextBox();
        jLabel13 = new widget.Label();
        BertindakAtas = new widget.ComboBox();
        jSeparator5 = new javax.swing.JSeparator();
        ambildata = new javax.swing.JCheckBox();
        jLabel122 = new widget.Label();
        Media = new widget.ComboBox();
        jLabel123 = new widget.Label();
        KIA = new widget.ComboBox();
        jLabel124 = new widget.Label();
        jLabel125 = new widget.Label();
        jLabel126 = new widget.Label();
        jLabel127 = new widget.Label();
        jLabel128 = new widget.Label();
        jLabel129 = new widget.Label();
        Interaksi = new widget.ComboBox();
        jLabel130 = new widget.Label();
        Ceramah = new widget.ComboBox();
        jLabel131 = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnEdukasiPasienKeluarga.setBackground(new java.awt.Color(255, 255, 254));
        MnEdukasiPasienKeluarga.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnEdukasiPasienKeluarga.setForeground(new java.awt.Color(50, 50, 50));
        MnEdukasiPasienKeluarga.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnEdukasiPasienKeluarga.setText("Formulir Edukasi Pasien & Keluarga Terintegrasi");
        MnEdukasiPasienKeluarga.setName("MnEdukasiPasienKeluarga"); // NOI18N
        MnEdukasiPasienKeluarga.setPreferredSize(new java.awt.Dimension(300, 26));
        MnEdukasiPasienKeluarga.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnEdukasiPasienKeluargaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnEdukasiPasienKeluarga);

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

        JK.setHighlighter(null);
        JK.setName("JK"); // NOI18N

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Edukasi Pasien & Keluarga Terintegrasi ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "15-03-2025" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "15-03-2025" }));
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

        scrollInput.setName("scrollInput"); // NOI18N
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 557));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setBorder(null);
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(850, 1500));
        FormInput.setLayout(null);

        jLabel4.setText("No.Rawat :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 10, 80, 23);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(84, 10, 136, 23);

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
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "15-03-2025" }));
        Tanggal.setDisplayFormat("dd-MM-yyyy");
        Tanggal.setName("Tanggal"); // NOI18N
        Tanggal.setOpaque(false);
        Tanggal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TanggalKeyPressed(evt);
            }
        });
        FormInput.add(Tanggal);
        Tanggal.setBounds(84, 40, 90, 23);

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
        jLabel16.setBounds(0, 40, 80, 23);

        Jam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        Jam.setName("Jam"); // NOI18N
        Jam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JamKeyPressed(evt);
            }
        });
        FormInput.add(Jam);
        Jam.setBounds(178, 40, 62, 23);

        Menit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Menit.setName("Menit"); // NOI18N
        Menit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MenitKeyPressed(evt);
            }
        });
        FormInput.add(Menit);
        Menit.setBounds(243, 40, 62, 23);

        Detik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        Detik.setName("Detik"); // NOI18N
        Detik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DetikKeyPressed(evt);
            }
        });
        FormInput.add(Detik);
        Detik.setBounds(308, 40, 62, 23);

        ChkKejadian.setBorder(null);
        ChkKejadian.setSelected(true);
        ChkKejadian.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkKejadian.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkKejadian.setName("ChkKejadian"); // NOI18N
        FormInput.add(ChkKejadian);
        ChkKejadian.setBounds(373, 40, 23, 23);

        jLabel18.setText("Petugas :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(400, 40, 70, 23);

        KdPetugas.setEditable(false);
        KdPetugas.setHighlighter(null);
        KdPetugas.setName("KdPetugas"); // NOI18N
        KdPetugas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdPetugasKeyPressed(evt);
            }
        });
        FormInput.add(KdPetugas);
        KdPetugas.setBounds(474, 40, 94, 23);

        NmPetugas.setEditable(false);
        NmPetugas.setName("NmPetugas"); // NOI18N
        FormInput.add(NmPetugas);
        NmPetugas.setBounds(570, 40, 187, 23);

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

        jSeparator2.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator2.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator2.setName("jSeparator2"); // NOI18N
        FormInput.add(jSeparator2);
        jSeparator2.setBounds(0, 70, 810, 1);

        Bicara.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Normal", "Gangguan Bicara" }));
        Bicara.setName("Bicara"); // NOI18N
        Bicara.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BicaraKeyPressed(evt);
            }
        });
        FormInput.add(Bicara);
        Bicara.setBounds(84, 90, 135, 23);

        KeteranganBicara.setFocusTraversalPolicyProvider(true);
        KeteranganBicara.setName("KeteranganBicara"); // NOI18N
        KeteranganBicara.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganBicaraKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganBicara);
        KeteranganBicara.setBounds(222, 90, 180, 23);

        jLabel45.setText(":");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(0, 90, 80, 23);

        jLabel99.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel99.setText("A. PENGKAJIAN KEBUTUHAN EDUKASI");
        jLabel99.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel99.setName("jLabel99"); // NOI18N
        FormInput.add(jLabel99);
        jLabel99.setBounds(10, 70, 290, 23);

        jLabel46.setText("Bahasa Sehari-hari :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(210, 120, 120, 23);

        KeteranganBahasa.setFocusTraversalPolicyProvider(true);
        KeteranganBahasa.setName("KeteranganBahasa"); // NOI18N
        KeteranganBahasa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganBahasaKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganBahasa);
        KeteranganBahasa.setBounds(499, 120, 290, 23);

        Bahasa.setEditable(false);
        Bahasa.setFocusTraversalPolicyProvider(true);
        Bahasa.setName("Bahasa"); // NOI18N
        Bahasa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BahasaKeyPressed(evt);
            }
        });
        FormInput.add(Bahasa);
        Bahasa.setBounds(334, 120, 162, 23);

        jLabel47.setText("Perlu Penerjemah :");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(402, 90, 120, 23);

        Penerjemah.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        Penerjemah.setName("Penerjemah"); // NOI18N
        Penerjemah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PenerjemahKeyPressed(evt);
            }
        });
        FormInput.add(Penerjemah);
        Penerjemah.setBounds(526, 90, 80, 23);

        KeteranganPenerjemah.setFocusTraversalPolicyProvider(true);
        KeteranganPenerjemah.setName("KeteranganPenerjemah"); // NOI18N
        KeteranganPenerjemah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganPenerjemahKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganPenerjemah);
        KeteranganPenerjemah.setBounds(609, 90, 180, 23);

        jLabel48.setText(":");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(0, 120, 122, 23);

        BahasaIsyarat.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        BahasaIsyarat.setName("BahasaIsyarat"); // NOI18N
        BahasaIsyarat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BahasaIsyaratKeyPressed(evt);
            }
        });
        FormInput.add(BahasaIsyarat);
        BahasaIsyarat.setBounds(126, 120, 80, 23);

        jLabel49.setText(":");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(0, 150, 175, 23);

        CaraBelajar.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Menulis", "Audio-Visual/Gambar", "Diskusi", "Simulasi" }));
        CaraBelajar.setName("CaraBelajar"); // NOI18N
        CaraBelajar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CaraBelajarKeyPressed(evt);
            }
        });
        FormInput.add(CaraBelajar);
        CaraBelajar.setBounds(179, 150, 158, 23);

        jLabel50.setText("Hambatan Belajar :");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(342, 150, 110, 23);

        HambatanBelajar.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak Ada", "Takut/Gelisah", "Tidak Tertarik", "Nyeri Tidak Nyaman", "Buta Huruf", "Gangguan Kognitif", "Lain-lain" }));
        HambatanBelajar.setName("HambatanBelajar"); // NOI18N
        HambatanBelajar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HambatanBelajarKeyPressed(evt);
            }
        });
        FormInput.add(HambatanBelajar);
        HambatanBelajar.setBounds(456, 150, 150, 23);

        KeteranganHambatanBelajar.setFocusTraversalPolicyProvider(true);
        KeteranganHambatanBelajar.setName("KeteranganHambatanBelajar"); // NOI18N
        KeteranganHambatanBelajar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganHambatanBelajarKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganHambatanBelajar);
        KeteranganHambatanBelajar.setBounds(609, 150, 180, 23);

        jLabel51.setText(":");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(0, 180, 147, 23);

        KemampuanBelajar.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Mampu Menerima Informasi", "Tidak Mampu Menerima Informasi" }));
        KemampuanBelajar.setName("KemampuanBelajar"); // NOI18N
        KemampuanBelajar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KemampuanBelajarKeyPressed(evt);
            }
        });
        FormInput.add(KemampuanBelajar);
        KemampuanBelajar.setBounds(151, 180, 220, 23);

        KeteranganKemampuanBelajar.setFocusTraversalPolicyProvider(true);
        KeteranganKemampuanBelajar.setName("KeteranganKemampuanBelajar"); // NOI18N
        KeteranganKemampuanBelajar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganKemampuanBelajarKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganKemampuanBelajar);
        KeteranganKemampuanBelajar.setBounds(374, 180, 205, 23);

        jLabel52.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel52.setText("Bicara");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(43, 90, 40, 23);

        jLabel53.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel53.setText("Bahasa Isyarat");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(43, 120, 90, 23);

        jLabel54.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel54.setText("Cara Belajar Yang Disukai");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(43, 150, 140, 23);

        jLabel55.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel55.setText("Kemampuan Belajar");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(43, 180, 110, 23);

        jLabel56.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel56.setText("Nilai Dan Keyakinan :");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(43, 210, 160, 23);

        jLabel57.setText(":");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(0, 230, 200, 23);

        PenyakitnyaMerupakan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Ujian/Cobaan", "Kutukan", "Lain-lain" }));
        PenyakitnyaMerupakan.setName("PenyakitnyaMerupakan"); // NOI18N
        PenyakitnyaMerupakan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PenyakitnyaMerupakanKeyPressed(evt);
            }
        });
        FormInput.add(PenyakitnyaMerupakan);
        PenyakitnyaMerupakan.setBounds(204, 230, 120, 23);

        KeteranganPenyakitnyaMerupakan.setFocusTraversalPolicyProvider(true);
        KeteranganPenyakitnyaMerupakan.setName("KeteranganPenyakitnyaMerupakan"); // NOI18N
        KeteranganPenyakitnyaMerupakan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganPenyakitnyaMerupakanKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganPenyakitnyaMerupakan);
        KeteranganPenyakitnyaMerupakan.setBounds(327, 230, 462, 23);

        jLabel58.setText(":");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(225, 260, 50, 23);

        KeputusanMemilihLayanan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Sendiri", "Keluarga", "Lain-lain" }));
        KeputusanMemilihLayanan.setName("KeputusanMemilihLayanan"); // NOI18N
        KeputusanMemilihLayanan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeputusanMemilihLayananKeyPressed(evt);
            }
        });
        FormInput.add(KeputusanMemilihLayanan);
        KeputusanMemilihLayanan.setBounds(279, 260, 95, 23);

        KeteranganKeputusanMemilihLayanan.setFocusTraversalPolicyProvider(true);
        KeteranganKeputusanMemilihLayanan.setName("KeteranganKeputusanMemilihLayanan"); // NOI18N
        KeteranganKeputusanMemilihLayanan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganKeputusanMemilihLayananKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganKeputusanMemilihLayanan);
        KeteranganKeputusanMemilihLayanan.setBounds(377, 260, 412, 23);

        KeteranganKeyakinanTerhadapHasil.setFocusTraversalPolicyProvider(true);
        KeteranganKeyakinanTerhadapHasil.setName("KeteranganKeyakinanTerhadapHasil"); // NOI18N
        KeteranganKeyakinanTerhadapHasil.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganKeyakinanTerhadapHasilKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganKeyakinanTerhadapHasil);
        KeteranganKeyakinanTerhadapHasil.setBounds(497, 290, 292, 23);

        KeyakinanTerhadapHasil.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Pasrah", "Yakin Sembuh Jika Kontrol Teratur", "Yakin Sembuh Jika Minum Obat Teratur", "Lain-lain" }));
        KeyakinanTerhadapHasil.setName("KeyakinanTerhadapHasil"); // NOI18N
        KeyakinanTerhadapHasil.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeyakinanTerhadapHasilKeyPressed(evt);
            }
        });
        FormInput.add(KeyakinanTerhadapHasil);
        KeyakinanTerhadapHasil.setBounds(249, 290, 245, 23);

        jLabel59.setText(":");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(0, 290, 245, 23);

        jLabel60.setText(":");
        jLabel60.setName("jLabel60"); // NOI18N
        FormInput.add(jLabel60);
        jLabel60.setBounds(0, 320, 430, 23);

        AspekKeyakinan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Ada", "Tidak" }));
        AspekKeyakinan.setName("AspekKeyakinan"); // NOI18N
        AspekKeyakinan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AspekKeyakinanKeyPressed(evt);
            }
        });
        FormInput.add(AspekKeyakinan);
        AspekKeyakinan.setBounds(434, 320, 80, 23);

        KeteranganAspekKeyakinan.setFocusTraversalPolicyProvider(true);
        KeteranganAspekKeyakinan.setName("KeteranganAspekKeyakinan"); // NOI18N
        KeteranganAspekKeyakinan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeteranganAspekKeyakinanKeyPressed(evt);
            }
        });
        FormInput.add(KeteranganAspekKeyakinan);
        KeteranganAspekKeyakinan.setBounds(520, 320, 272, 23);

        jLabel61.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel61.setText("Penyakitnya Merupakan");
        jLabel61.setName("jLabel61"); // NOI18N
        FormInput.add(jLabel61);
        jLabel61.setBounds(79, 230, 130, 23);

        jLabel62.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel62.setText("Keputusan Memilih Layanan Kesehatan");
        jLabel62.setName("jLabel62"); // NOI18N
        FormInput.add(jLabel62);
        jLabel62.setBounds(79, 260, 200, 23);

        jLabel63.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel63.setText("Keyakinan Terhadap Hasil Terapi");
        jLabel63.setName("jLabel63"); // NOI18N
        FormInput.add(jLabel63);
        jLabel63.setBounds(79, 290, 170, 23);

        jLabel64.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel64.setText("Aspek Keyakinan Yang Perlu Dipertimbangkan Selama Masa Perawatan");
        jLabel64.setName("jLabel64"); // NOI18N
        FormInput.add(jLabel64);
        jLabel64.setBounds(79, 320, 360, 23);

        Pendidikan.setEditable(false);
        Pendidikan.setFocusTraversalPolicyProvider(true);
        Pendidikan.setName("Pendidikan"); // NOI18N
        Pendidikan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PendidikanKeyPressed(evt);
            }
        });
        FormInput.add(Pendidikan);
        Pendidikan.setBounds(669, 180, 120, 23);

        jLabel9.setText("Pendidikan :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(575, 180, 90, 23);

        jLabel65.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel65.setText("Kesediaan Menerima Informasi");
        jLabel65.setName("jLabel65"); // NOI18N
        FormInput.add(jLabel65);
        jLabel65.setBounds(43, 350, 170, 23);

        KesediaanInformasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Ya", "Tidak" }));
        KesediaanInformasi.setName("KesediaanInformasi"); // NOI18N
        KesediaanInformasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KesediaanInformasiKeyPressed(evt);
            }
        });
        FormInput.add(KesediaanInformasi);
        KesediaanInformasi.setBounds(205, 350, 80, 23);

        jSeparator3.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator3.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator3.setName("jSeparator3"); // NOI18N
        FormInput.add(jSeparator3);
        jSeparator3.setBounds(0, 380, 810, 1);

        jLabel100.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel100.setText("B. PERENCANAAN KEBUTUHAN DAN PELAKSANAAN EDUKASI");
        jLabel100.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel100.setName("jLabel100"); // NOI18N
        FormInput.add(jLabel100);
        jLabel100.setBounds(10, 380, 330, 23);

        jLabel67.setText(":");
        jLabel67.setName("jLabel67"); // NOI18N
        FormInput.add(jLabel67);
        jLabel67.setBounds(1, 350, 200, 23);

        jLabel66.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel66.setText("Topik Edukasi Yang Harus Diberikan Kepada Pasien Dan Keluarga Antara Lain :");
        jLabel66.setName("jLabel66"); // NOI18N
        FormInput.add(jLabel66);
        jLabel66.setBounds(43, 400, 410, 23);

        jLabel68.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel68.setText("f.Lain-lain");
        jLabel68.setName("jLabel68"); // NOI18N
        FormInput.add(jLabel68);
        jLabel68.setBounds(50, 590, 50, 23);

        Diet.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Diet.setName("Diet"); // NOI18N
        Diet.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DietKeyPressed(evt);
            }
        });
        FormInput.add(Diet);
        Diet.setBounds(550, 950, 80, 23);

        jLabel74.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel74.setText("Lain - lain");
        jLabel74.setName("jLabel74"); // NOI18N
        FormInput.add(jLabel74);
        jLabel74.setBounds(470, 980, 110, 23);

        jLabel75.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel75.setText("Medis :");
        jLabel75.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel75.setName("jLabel75"); // NOI18N
        FormInput.add(jLabel75);
        jLabel75.setBounds(50, 420, 40, 23);

        jLabel76.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel76.setText("Pengobatan :");
        jLabel76.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel76.setName("jLabel76"); // NOI18N
        FormInput.add(jLabel76);
        jLabel76.setBounds(470, 420, 110, 23);

        jLabel77.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel77.setText("Manajemen Nyeri :");
        jLabel77.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel77.setName("jLabel77"); // NOI18N
        FormInput.add(jLabel77);
        jLabel77.setBounds(50, 640, 110, 23);

        jLabel78.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel78.setText("Rehabilitasi Medis :");
        jLabel78.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel78.setName("jLabel78"); // NOI18N
        FormInput.add(jLabel78);
        jLabel78.setBounds(470, 700, 110, 23);

        jLabel79.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel79.setText("Keperawatan :");
        jLabel79.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel79.setName("jLabel79"); // NOI18N
        FormInput.add(jLabel79);
        jLabel79.setBounds(50, 770, 110, 23);

        jLabel80.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel80.setText("Rohaniawan Care :");
        jLabel80.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel80.setName("jLabel80"); // NOI18N
        FormInput.add(jLabel80);
        jLabel80.setBounds(470, 800, 110, 23);

        jLabel81.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel81.setText("a.Informasi tentang :");
        jLabel81.setName("jLabel81"); // NOI18N
        FormInput.add(jLabel81);
        jLabel81.setBounds(50, 800, 110, 23);

        jLabel82.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel82.setText("Diet dan Nutrisi");
        jLabel82.setName("jLabel82"); // NOI18N
        FormInput.add(jLabel82);
        jLabel82.setBounds(470, 950, 110, 23);

        MedisLain.setFocusTraversalPolicyProvider(true);
        MedisLain.setName("MedisLain"); // NOI18N
        MedisLain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MedisLainKeyPressed(evt);
            }
        });
        FormInput.add(MedisLain);
        MedisLain.setBounds(110, 590, 330, 23);

        jLabel72.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel72.setText("a.Penjelasan penyakit, penyebab, tanda dan gejala, prognosa");
        jLabel72.setName("jLabel72"); // NOI18N
        FormInput.add(jLabel72);
        jLabel72.setBounds(50, 440, 320, 23);

        jLabel84.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel84.setText("b.Hasil pemeriksaan");
        jLabel84.setName("jLabel84"); // NOI18N
        FormInput.add(jLabel84);
        jLabel84.setBounds(50, 470, 320, 23);

        jLabel85.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel85.setText("c.Tindakan  medis");
        jLabel85.setName("jLabel85"); // NOI18N
        FormInput.add(jLabel85);
        jLabel85.setBounds(50, 500, 320, 23);

        jLabel86.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel86.setText("d.Perkiraan hari rawat");
        jLabel86.setName("jLabel86"); // NOI18N
        FormInput.add(jLabel86);
        jLabel86.setBounds(50, 530, 320, 23);

        Komplikasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Komplikasi.setName("Komplikasi"); // NOI18N
        Komplikasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KomplikasiKeyPressed(evt);
            }
        });
        FormInput.add(Komplikasi);
        Komplikasi.setBounds(360, 560, 80, 23);

        Prognosa.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Prognosa.setName("Prognosa"); // NOI18N
        Prognosa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PrognosaKeyPressed(evt);
            }
        });
        FormInput.add(Prognosa);
        Prognosa.setBounds(360, 440, 80, 23);

        Hasil.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Hasil.setName("Hasil"); // NOI18N
        Hasil.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HasilKeyPressed(evt);
            }
        });
        FormInput.add(Hasil);
        Hasil.setBounds(360, 470, 80, 23);

        Tindakan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Tindakan.setName("Tindakan"); // NOI18N
        Tindakan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TindakanKeyPressed(evt);
            }
        });
        FormInput.add(Tindakan);
        Tindakan.setBounds(360, 500, 80, 23);

        Hari.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Hari.setName("Hari"); // NOI18N
        Hari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HariKeyPressed(evt);
            }
        });
        FormInput.add(Hari);
        Hari.setBounds(360, 530, 80, 23);

        jLabel87.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel87.setText("a.Farmakologi");
        jLabel87.setName("jLabel87"); // NOI18N
        FormInput.add(jLabel87);
        jLabel87.setBounds(50, 670, 320, 23);

        Farmakologi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Farmakologi.setName("Farmakologi"); // NOI18N
        Farmakologi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                FarmakologiKeyPressed(evt);
            }
        });
        FormInput.add(Farmakologi);
        Farmakologi.setBounds(360, 670, 80, 23);

        jLabel88.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel88.setText("b.Non-farmakologi");
        jLabel88.setName("jLabel88"); // NOI18N
        FormInput.add(jLabel88);
        jLabel88.setBounds(50, 700, 320, 23);

        Nonfarma.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Nonfarma.setName("Nonfarma"); // NOI18N
        Nonfarma.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NonfarmaKeyPressed(evt);
            }
        });
        FormInput.add(Nonfarma);
        Nonfarma.setBounds(360, 700, 80, 23);

        jLabel89.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel89.setText("e.Penjelasan komplikasi yang mungkin terjadi");
        jLabel89.setName("jLabel89"); // NOI18N
        FormInput.add(jLabel89);
        jLabel89.setBounds(50, 560, 320, 23);

        DietLain.setFocusTraversalPolicyProvider(true);
        DietLain.setName("DietLain"); // NOI18N
        DietLain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DietLainKeyPressed(evt);
            }
        });
        FormInput.add(DietLain);
        DietLain.setBounds(550, 980, 272, 23);

        jLabel90.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel90.setText("a.Nama Obat dan kegunaannya");
        jLabel90.setName("jLabel90"); // NOI18N
        FormInput.add(jLabel90);
        jLabel90.setBounds(470, 440, 320, 23);

        NamaObat.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        NamaObat.setName("NamaObat"); // NOI18N
        NamaObat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaObatKeyPressed(evt);
            }
        });
        FormInput.add(NamaObat);
        NamaObat.setBounds(780, 440, 80, 23);

        jLabel91.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel91.setText("b.Aturan pemakaian dan dosis obat");
        jLabel91.setName("jLabel91"); // NOI18N
        FormInput.add(jLabel91);
        jLabel91.setBounds(470, 470, 320, 23);

        Aturan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Aturan.setName("Aturan"); // NOI18N
        Aturan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AturanKeyPressed(evt);
            }
        });
        FormInput.add(Aturan);
        Aturan.setBounds(780, 470, 80, 23);

        jLabel92.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel92.setText("c.Jumlah obat yang diberikan");
        jLabel92.setName("jLabel92"); // NOI18N
        FormInput.add(jLabel92);
        jLabel92.setBounds(470, 500, 320, 23);

        Jumlah.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Jumlah.setName("Jumlah"); // NOI18N
        Jumlah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JumlahKeyPressed(evt);
            }
        });
        FormInput.add(Jumlah);
        Jumlah.setBounds(780, 500, 80, 23);

        jLabel93.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel93.setText("d.Cara penyimpanan obat");
        jLabel93.setName("jLabel93"); // NOI18N
        FormInput.add(jLabel93);
        jLabel93.setBounds(470, 530, 320, 23);

        Penyimpanan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Penyimpanan.setName("Penyimpanan"); // NOI18N
        Penyimpanan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PenyimpananKeyPressed(evt);
            }
        });
        FormInput.add(Penyimpanan);
        Penyimpanan.setBounds(780, 530, 80, 23);

        jLabel94.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel94.setText("e.Efek samping obat");
        jLabel94.setName("jLabel94"); // NOI18N
        FormInput.add(jLabel94);
        jLabel94.setBounds(470, 560, 320, 23);

        Efek.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Efek.setName("Efek"); // NOI18N
        Efek.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                EfekKeyPressed(evt);
            }
        });
        FormInput.add(Efek);
        Efek.setBounds(780, 560, 80, 23);

        jLabel95.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel95.setText("f.Kontraindikasi obat");
        jLabel95.setName("jLabel95"); // NOI18N
        FormInput.add(jLabel95);
        jLabel95.setBounds(470, 590, 320, 23);

        Kontraindikasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Kontraindikasi.setName("Kontraindikasi"); // NOI18N
        Kontraindikasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KontraindikasiKeyPressed(evt);
            }
        });
        FormInput.add(Kontraindikasi);
        Kontraindikasi.setBounds(780, 590, 80, 23);

        jLabel96.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel96.setText("h.Lain-lain");
        jLabel96.setName("jLabel96"); // NOI18N
        FormInput.add(jLabel96);
        jLabel96.setBounds(470, 660, 50, 23);

        ObatLain.setFocusTraversalPolicyProvider(true);
        ObatLain.setName("ObatLain"); // NOI18N
        ObatLain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ObatLainKeyPressed(evt);
            }
        });
        FormInput.add(ObatLain);
        ObatLain.setBounds(530, 660, 330, 23);

        jLabel83.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel83.setText("c.Lain-lain");
        jLabel83.setName("jLabel83"); // NOI18N
        FormInput.add(jLabel83);
        jLabel83.setBounds(50, 730, 50, 23);

        NyeriLain.setFocusTraversalPolicyProvider(true);
        NyeriLain.setName("NyeriLain"); // NOI18N
        NyeriLain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NyeriLainKeyPressed(evt);
            }
        });
        FormInput.add(NyeriLain);
        NyeriLain.setBounds(110, 730, 330, 23);

        jLabel97.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel97.setText("a.FT (Fisioterapi)");
        jLabel97.setName("jLabel97"); // NOI18N
        FormInput.add(jLabel97);
        jLabel97.setBounds(470, 730, 320, 23);

        Fisio.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Fisio.setName("Fisio"); // NOI18N
        Fisio.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                FisioKeyPressed(evt);
            }
        });
        FormInput.add(Fisio);
        Fisio.setBounds(780, 730, 80, 23);

        jLabel98.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel98.setText("a.Bimbingan Rohani");
        jLabel98.setName("jLabel98"); // NOI18N
        FormInput.add(jLabel98);
        jLabel98.setBounds(470, 830, 320, 23);

        Bimbingan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Bimbingan.setName("Bimbingan"); // NOI18N
        Bimbingan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BimbinganKeyPressed(evt);
            }
        });
        FormInput.add(Bimbingan);
        Bimbingan.setBounds(780, 830, 80, 23);

        jLabel101.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel101.setText("b.Konseling Rohani");
        jLabel101.setName("jLabel101"); // NOI18N
        FormInput.add(jLabel101);
        jLabel101.setBounds(470, 860, 320, 23);

        Konseling.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Konseling.setName("Konseling"); // NOI18N
        Konseling.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KonselingKeyPressed(evt);
            }
        });
        FormInput.add(Konseling);
        Konseling.setBounds(780, 860, 80, 23);

        jLabel102.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel102.setText("c.Lain-lain");
        jLabel102.setName("jLabel102"); // NOI18N
        FormInput.add(jLabel102);
        jLabel102.setBounds(470, 890, 50, 23);

        RohaniLain.setFocusTraversalPolicyProvider(true);
        RohaniLain.setName("RohaniLain"); // NOI18N
        RohaniLain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RohaniLainKeyPressed(evt);
            }
        });
        FormInput.add(RohaniLain);
        RohaniLain.setBounds(530, 890, 330, 23);

        jLabel103.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel103.setText("b.Lain-lain");
        jLabel103.setName("jLabel103"); // NOI18N
        FormInput.add(jLabel103);
        jLabel103.setBounds(470, 760, 50, 23);

        RehabLain.setFocusTraversalPolicyProvider(true);
        RehabLain.setName("RehabLain"); // NOI18N
        RehabLain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RehabLainKeyPressed(evt);
            }
        });
        FormInput.add(RehabLain);
        RehabLain.setBounds(530, 760, 330, 23);

        jLabel104.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel104.setText("Diet dan Nutrisi :");
        jLabel104.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel104.setName("jLabel104"); // NOI18N
        FormInput.add(jLabel104);
        jLabel104.setBounds(470, 930, 110, 23);

        jLabel105.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel105.setText("- Hak dan Kewajiban");
        jLabel105.setName("jLabel105"); // NOI18N
        FormInput.add(jLabel105);
        jLabel105.setBounds(60, 820, 320, 23);

        HakKewajiban.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        HakKewajiban.setName("HakKewajiban"); // NOI18N
        HakKewajiban.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HakKewajibanKeyPressed(evt);
            }
        });
        FormInput.add(HakKewajiban);
        HakKewajiban.setBounds(360, 800, 80, 23);

        jLabel106.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel106.setText("- Biaya Ruangan");
        jLabel106.setName("jLabel106"); // NOI18N
        FormInput.add(jLabel106);
        jLabel106.setBounds(60, 880, 320, 23);

        jLabel107.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel107.setText("b.Perawatan  luka");
        jLabel107.setName("jLabel107"); // NOI18N
        FormInput.add(jLabel107);
        jLabel107.setBounds(50, 900, 320, 23);

        Luka.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Luka.setName("Luka"); // NOI18N
        Luka.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                LukaKeyPressed(evt);
            }
        });
        FormInput.add(Luka);
        Luka.setBounds(360, 900, 80, 23);

        jLabel108.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel108.setText("c.Penggunaan alat-alat medis secara efektif dan aman");
        jLabel108.setName("jLabel108"); // NOI18N
        FormInput.add(jLabel108);
        jLabel108.setBounds(50, 930, 320, 23);

        AlatMedis.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        AlatMedis.setName("AlatMedis"); // NOI18N
        AlatMedis.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlatMedisKeyPressed(evt);
            }
        });
        FormInput.add(AlatMedis);
        AlatMedis.setBounds(360, 930, 80, 23);

        jLabel109.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel109.setText("d.Keamanan lingkungan bermain");
        jLabel109.setName("jLabel109"); // NOI18N
        FormInput.add(jLabel109);
        jLabel109.setBounds(50, 960, 320, 23);

        Bermain.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Bermain.setName("Bermain"); // NOI18N
        Bermain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BermainKeyPressed(evt);
            }
        });
        FormInput.add(Bermain);
        Bermain.setBounds(360, 960, 80, 23);

        jLabel110.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel110.setText("e.Penanganan & cara perawatan lanjutan di rumah");
        jLabel110.setName("jLabel110"); // NOI18N
        FormInput.add(jLabel110);
        jLabel110.setBounds(50, 990, 320, 23);

        Penanganan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Penanganan.setName("Penanganan"); // NOI18N
        Penanganan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PenangananKeyPressed(evt);
            }
        });
        FormInput.add(Penanganan);
        Penanganan.setBounds(360, 990, 80, 23);

        jLabel111.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel111.setText("f.Keamanan lingkungan perawatan di rumah");
        jLabel111.setName("jLabel111"); // NOI18N
        FormInput.add(jLabel111);
        jLabel111.setBounds(50, 1020, 320, 23);

        Keamanan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Keamanan.setName("Keamanan"); // NOI18N
        Keamanan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeamananKeyPressed(evt);
            }
        });
        FormInput.add(Keamanan);
        Keamanan.setBounds(360, 1020, 80, 23);

        jLabel112.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel112.setText("g.Alat-alat yang perlu disiapkan di rumah");
        jLabel112.setName("jLabel112"); // NOI18N
        FormInput.add(jLabel112);
        jLabel112.setBounds(50, 1050, 320, 23);

        Alat.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Alat.setName("Alat"); // NOI18N
        Alat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlatKeyPressed(evt);
            }
        });
        FormInput.add(Alat);
        Alat.setBounds(360, 1050, 80, 23);

        jLabel113.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel113.setText("h.Cuci Tangan");
        jLabel113.setName("jLabel113"); // NOI18N
        FormInput.add(jLabel113);
        jLabel113.setBounds(50, 1080, 320, 23);

        CuciTangan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        CuciTangan.setName("CuciTangan"); // NOI18N
        CuciTangan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CuciTanganKeyPressed(evt);
            }
        });
        FormInput.add(CuciTangan);
        CuciTangan.setBounds(360, 1080, 80, 23);

        jLabel114.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel114.setText("j.Lain-lain");
        jLabel114.setName("jLabel114"); // NOI18N
        FormInput.add(jLabel114);
        jLabel114.setBounds(40, 1200, 50, 23);

        KeperawatanLain.setFocusTraversalPolicyProvider(true);
        KeperawatanLain.setName("KeperawatanLain"); // NOI18N
        KeperawatanLain.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeperawatanLainKeyPressed(evt);
            }
        });
        FormInput.add(KeperawatanLain);
        KeperawatanLain.setBounds(100, 1200, 330, 23);

        jSeparator4.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator4.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator4.setName("jSeparator4"); // NOI18N
        FormInput.add(jSeparator4);
        jSeparator4.setBounds(0, 1250, 880, 3);

        jLabel115.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel115.setText("Rencana Metode Edukasi :");
        jLabel115.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel115.setName("jLabel115"); // NOI18N
        FormInput.add(jLabel115);
        jLabel115.setBounds(40, 1260, 170, 23);

        jLabel116.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel116.setText("Diskusi");
        jLabel116.setName("jLabel116"); // NOI18N
        FormInput.add(jLabel116);
        jLabel116.setBounds(40, 1280, 110, 23);

        Diskusi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Diskusi.setName("Diskusi"); // NOI18N
        Diskusi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiskusiKeyPressed(evt);
            }
        });
        FormInput.add(Diskusi);
        Diskusi.setBounds(120, 1280, 80, 23);

        jLabel117.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel117.setText("Total Waktu");
        jLabel117.setName("jLabel117"); // NOI18N
        FormInput.add(jLabel117);
        jLabel117.setBounds(640, 1280, 70, 23);

        Waktu.setFocusTraversalPolicyProvider(true);
        Waktu.setName("Waktu"); // NOI18N
        Waktu.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                WaktuKeyPressed(evt);
            }
        });
        FormInput.add(Waktu);
        Waktu.setBounds(710, 1280, 70, 23);

        jLabel118.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel118.setText("Demonstrasi");
        jLabel118.setName("jLabel118"); // NOI18N
        FormInput.add(jLabel118);
        jLabel118.setBounds(40, 1310, 110, 23);

        Demonstrasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Demonstrasi.setName("Demonstrasi"); // NOI18N
        Demonstrasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DemonstrasiKeyPressed(evt);
            }
        });
        FormInput.add(Demonstrasi);
        Demonstrasi.setBounds(120, 1310, 80, 23);

        jLabel119.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel119.setText("Praktek Langsung");
        jLabel119.setName("jLabel119"); // NOI18N
        FormInput.add(jLabel119);
        jLabel119.setBounds(260, 1280, 110, 23);

        Praktek.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Praktek.setName("Praktek"); // NOI18N
        Praktek.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PraktekKeyPressed(evt);
            }
        });
        FormInput.add(Praktek);
        Praktek.setBounds(350, 1280, 80, 23);

        jLabel120.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel120.setText("Observasi");
        jLabel120.setName("jLabel120"); // NOI18N
        FormInput.add(jLabel120);
        jLabel120.setBounds(260, 1310, 110, 23);

        Observasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Observasi.setName("Observasi"); // NOI18N
        Observasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ObservasiKeyPressed(evt);
            }
        });
        FormInput.add(Observasi);
        Observasi.setBounds(350, 1310, 80, 23);

        jLabel121.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel121.setText("Rencana Waktu Edukasi :");
        jLabel121.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel121.setName("jLabel121"); // NOI18N
        FormInput.add(jLabel121);
        jLabel121.setBounds(640, 1260, 160, 23);

        jLabel14.setText("Penanggung Jawab Pasien :");
        jLabel14.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(30, 1360, 170, 23);

        jLabel10.setText("Nama :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(30, 1380, 85, 23);

        NamaPJ.setName("NamaPJ"); // NOI18N
        NamaPJ.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaPJKeyPressed(evt);
            }
        });
        FormInput.add(NamaPJ);
        NamaPJ.setBounds(120, 1380, 260, 23);

        jLabel11.setText("J.K. :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(30, 1410, 85, 23);

        JKPJ.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Laki-laki", "Perempuan" }));
        JKPJ.setName("JKPJ"); // NOI18N
        JKPJ.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JKPJKeyPressed(evt);
            }
        });
        FormInput.add(JKPJ);
        JKPJ.setBounds(120, 1410, 110, 23);

        NoTelp.setName("NoTelp"); // NOI18N
        NoTelp.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoTelpKeyPressed(evt);
            }
        });
        FormInput.add(NoTelp);
        NoTelp.setBounds(330, 1410, 160, 23);

        jLabel20.setText("Nomor Telp/HP :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(230, 1410, 96, 23);

        jLabel44.setText("Umur (Tahun) :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(380, 1380, 90, 23);

        UmurPJ.setName("UmurPJ"); // NOI18N
        UmurPJ.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                UmurPJKeyPressed(evt);
            }
        });
        FormInput.add(UmurPJ);
        UmurPJ.setBounds(480, 1380, 47, 23);

        jLabel15.setText("Nomor KTP :");
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(540, 1380, 70, 23);

        NoKTP.setName("NoKTP"); // NOI18N
        NoKTP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoKTPKeyPressed(evt);
            }
        });
        FormInput.add(NoKTP);
        NoKTP.setBounds(610, 1380, 150, 23);

        jLabel13.setText("Hubungan dengan pasien :");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(490, 1410, 160, 23);

        BertindakAtas.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Suami", "Istri", "Anak", "Ayah", "Ibu", "Saudara", "Keponakan", "Cucu", "Kakek", "Nenek", "Kakak", "Adik", "Diri Saya" }));
        BertindakAtas.setName("BertindakAtas"); // NOI18N
        BertindakAtas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BertindakAtasKeyPressed(evt);
            }
        });
        FormInput.add(BertindakAtas);
        BertindakAtas.setBounds(650, 1410, 110, 23);

        jSeparator5.setBackground(new java.awt.Color(239, 244, 234));
        jSeparator5.setForeground(new java.awt.Color(239, 244, 234));
        jSeparator5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(239, 244, 234)));
        jSeparator5.setName("jSeparator5"); // NOI18N
        FormInput.add(jSeparator5);
        jSeparator5.setBounds(0, 1350, 870, 3);

        ambildata.setText("Ambil data dari persetujuan umum");
        ambildata.setName("ambildata"); // NOI18N
        ambildata.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ambildataActionPerformed(evt);
            }
        });
        FormInput.add(ambildata);
        ambildata.setBounds(40, 1450, 300, 20);

        jLabel122.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel122.setText("Media");
        jLabel122.setName("jLabel122"); // NOI18N
        FormInput.add(jLabel122);
        jLabel122.setBounds(460, 1310, 40, 23);

        Media.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Leaflet", "Lembar Balik", "Audio Visual" }));
        Media.setName("Media"); // NOI18N
        Media.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MediaActionPerformed(evt);
            }
        });
        Media.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                MediaKeyPressed(evt);
            }
        });
        FormInput.add(Media);
        Media.setBounds(510, 1310, 80, 23);

        jLabel123.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel123.setText("i. Kesehatan Ibu dan Anak");
        jLabel123.setName("jLabel123"); // NOI18N
        FormInput.add(jLabel123);
        jLabel123.setBounds(50, 1110, 320, 23);

        KIA.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        KIA.setName("KIA"); // NOI18N
        KIA.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KIAKeyPressed(evt);
            }
        });
        FormInput.add(KIA);
        KIA.setBounds(360, 1110, 80, 23);

        jLabel124.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel124.setText("- IMD ( Inisiasi menyusui dini )");
        jLabel124.setName("jLabel124"); // NOI18N
        FormInput.add(jLabel124);
        jLabel124.setBounds(60, 1130, 320, 23);

        jLabel125.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel125.setText("- Perawatan Metode Kangguru");
        jLabel125.setName("jLabel125"); // NOI18N
        FormInput.add(jLabel125);
        jLabel125.setBounds(60, 1170, 320, 20);

        jLabel126.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel126.setText("- ASI Ekslusif");
        jLabel126.setName("jLabel126"); // NOI18N
        FormInput.add(jLabel126);
        jLabel126.setBounds(60, 1150, 320, 20);

        jLabel127.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel127.setText("- Tata tertib berkunjung");
        jLabel127.setName("jLabel127"); // NOI18N
        FormInput.add(jLabel127);
        jLabel127.setBounds(60, 840, 320, 23);

        jLabel128.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel128.setText("- Orientasi Ruangan");
        jLabel128.setName("jLabel128"); // NOI18N
        FormInput.add(jLabel128);
        jLabel128.setBounds(60, 860, 320, 23);

        jLabel129.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel129.setText("g.Interaksi obat dan makanan");
        jLabel129.setName("jLabel129"); // NOI18N
        FormInput.add(jLabel129);
        jLabel129.setBounds(470, 620, 320, 23);

        Interaksi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Interaksi.setName("Interaksi"); // NOI18N
        Interaksi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                InteraksiKeyPressed(evt);
            }
        });
        FormInput.add(Interaksi);
        Interaksi.setBounds(780, 620, 80, 23);

        jLabel130.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel130.setText("Ceramah");
        jLabel130.setName("jLabel130"); // NOI18N
        FormInput.add(jLabel130);
        jLabel130.setBounds(460, 1280, 50, 23);

        Ceramah.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ya", "Tidak" }));
        Ceramah.setName("Ceramah"); // NOI18N
        Ceramah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CeramahKeyPressed(evt);
            }
        });
        FormInput.add(Ceramah);
        Ceramah.setBounds(510, 1280, 80, 23);

        jLabel131.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel131.setText("Menit");
        jLabel131.setName("jLabel131"); // NOI18N
        FormInput.add(jLabel131);
        jLabel131.setBounds(790, 1280, 40, 23);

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
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(KdPetugas.getText().trim().equals("")||NmPetugas.getText().trim().equals("")){
            Valid.textKosong(KdPetugas,"Petugas");
        }else if(JKPJ.getSelectedItem() == null || JKPJ.getSelectedItem().toString().trim().equals("-")) {
                Valid.textKosong(JKPJ, "Jenis Kelamin");
        }else if(BertindakAtas.getSelectedItem() == null || BertindakAtas.getSelectedItem().toString().trim().equals("-")) {
                Valid.textKosong(BertindakAtas, "Memberikan Persetujuan Terhadap");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                    simpan();
                }
            }
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,Waktu,BtnBatal);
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
                if(KdPetugas.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),75).toString())){
                    if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString(),Sequel.ambiltanggalsekarang())==true){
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
        if (TNoRw.getText().trim().equals("") || TPasien.getText().trim().equals("")) {
            Valid.textKosong(TNoRw, "pasien");
        }else if(KdPetugas.getText().trim().equals("")||NmPetugas.getText().trim().equals("")){
            Valid.textKosong(KdPetugas,"Petugas");
        } else {
            if (tbObat.getSelectedRow() > -1) {
                ganti();
            } else {
                JOptionPane.showMessageDialog(rootPane, "Silahkan pilih data terlebih dahulu..!!");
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
                htmlContent = new StringBuilder();
                htmlContent.append(                             
                    "<tr class='isi'>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.R.M.</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Lahir</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>JK</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Bicara</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Bicara</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Bahasa Sehari-hari</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Bahasa Sehari-hari</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Perlu Penerjemah</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Penerjemah</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Bahasa Isyarat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Cara Belajar</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hambatan Belajar</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Hambatan Belajar</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kemampuan Belajar</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Kemampuan Belajar</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pendidikan Pasien</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Penyakitnya Merupakan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Penyakitnya Merupakan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keputusan Memilih Layanan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Keputusan Memilih Layanan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keyakinan Terhadap Terapi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Keyakinan Terhadap Terapi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Aspek Keyakinan Dipertimbangkan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Aspek Keyakinan Dipertimbangkan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesediaan Menerima Informasi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Penjelasan Penyakit</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil Pemeriksaan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tindakan Medis</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Perkiraan Hari Rawat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Penjelasan Komplikasi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Medis Lain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Obat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Aturan Pakai</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jumlah Obat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Cara Penyimpanan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Efek Samping</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kontraindikasi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Interaksi Obat dan Makanan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pengobatan Lain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Farmakologi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Non-Farmakologi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nyeri Lain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Fisioterapi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Rehabilitasi Lain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Informasi Hak dan Kewajiban</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Perawatan Luka</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Penggunaan Alat Medis</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keamanan Lingkungan Bermain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Penanganan Lanjutan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keamanan Lingkungan dirumah</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peralatan dirumah</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Cuci Tangan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesehatan Ibu dan Anak</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keperawatan Lain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Bimbingan Rohani</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Konseling Rohani</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Rohaniawan Lain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diet</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diet Lain</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diskusi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Demonstrasi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Praktek</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Observasi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Ceramah</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Media</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Waktu</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama PJ</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Umur</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No KTP</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>JK</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No Telp</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hubungan</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>NIP</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Petugas</b></td>"+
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
                            "<td valign='top'>"+tbObat.getValueAt(i,30).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,31).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,32).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,33).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,34).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,35).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,36).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,37).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,38).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,39).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,40).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,41).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,42).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,43).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,44).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,45).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,46).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,47).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,48).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,49).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,50).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,51).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,52).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,53).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,54).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,55).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,56).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,57).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,58).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,59).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,60).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,61).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,62).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,63).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,64).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,65).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,66).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,67).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,68).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,69).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,70).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,71).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,72).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,73).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,74).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,75).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,76).toString()+"</td>"+
                        "</tr>");
                }
                LoadHTML.setText(
                    "<html>"+
                      "<table width='4200px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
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

                File f = new File("DataEdukasiPasienKeluargaRawatJalan.html");            
                BufferedWriter bw = new BufferedWriter(new FileWriter(f));            
                bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                            "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                            "<table width='4200px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                "<tr class='isi2'>"+
                                    "<td valign='top' align='center'>"+
                                        "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                        akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                        akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                        "<font size='2' face='Tahoma'>DATA EDUKASI PASIEN DAN KELUARGA TERINTEGRASI RAWAT JALAN<br><br></font>"+        
                                    "</td>"+
                               "</tr>"+
                            "</table>")
                );
                bw.close();                         
                Valid.panggilUrl2(f.toString());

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

    private void KdPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdPetugasKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            NmPetugas.setText(Sequel.CariPetugas(KdPetugas.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Detik.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            //GCS.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnPetugasActionPerformed(null);
        }
    }//GEN-LAST:event_KdPetugasKeyPressed

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasActionPerformed
        if (petugas == null || !petugas.isDisplayable()) {
            petugas=new DlgCariPetugas(null,false);
            petugas.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            petugas.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(petugas.getTable().getSelectedRow()!= -1){
                        KdPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),0).toString());
                        NmPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),1).toString());
                    }   
                    KdPetugas.requestFocus(); 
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
        //Valid.pindah(evt,Detik,RPS);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnEdukasiPasienKeluargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnEdukasiPasienKeluargaActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),32).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),33).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),32).toString():finger)+"\n"+Tanggal.getSelectedItem());
            Valid.MyReportqry("rptFormulirEdukasiPasienRJ.jasper","report","::[ Formulir Edukasi Pasien & Keluarga Terintegrasi Rawat Jalan ]::",
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.tgl_lahir,pasien.tmp_lahir,concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab,', ',propinsi.nm_prop) as alamat,edukasi_pasien_keluarga_rj.tanggal,"+
                    "edukasi_pasien_keluarga_rj.bicara,edukasi_pasien_keluarga_rj.keterangan_bicara,bahasa_pasien.nama_bahasa,edukasi_pasien_keluarga_rj.bahasa_sehari,"+
                    "edukasi_pasien_keluarga_rj.perlu_penerjemah,edukasi_pasien_keluarga_rj.keterangan_penerjemah,edukasi_pasien_keluarga_rj.bahasa_isyarat,"+
                    "edukasi_pasien_keluarga_rj.cara_belajar,edukasi_pasien_keluarga_rj.hambatan_belajar,edukasi_pasien_keluarga_rj.keterangan_hambatan_belajar,"+
                    "edukasi_pasien_keluarga_rj.kemampuan_belajar,edukasi_pasien_keluarga_rj.keterangan_kemampuan_belajar,pasien.pnd,"+
                    "edukasi_pasien_keluarga_rj.penyakitnya_merupakan,edukasi_pasien_keluarga_rj.keterangan_penyakitnya_merupakan,edukasi_pasien_keluarga_rj.keputusan_memilih_layanan,"+
                    "edukasi_pasien_keluarga_rj.keterangan_keputusan_memilih_layanan,edukasi_pasien_keluarga_rj.keyakinan_terhadap_terapi,"+
                    "edukasi_pasien_keluarga_rj.keterangan_keyakinan_terhadap_terapi,edukasi_pasien_keluarga_rj.aspek_keyakinan_dipertimbangkan,"+
                    "edukasi_pasien_keluarga_rj.keterangan_aspek_keyakinan_dipertimbangkan,edukasi_pasien_keluarga_rj.kesediaan_menerima_informasi,"+
                    "edukasi_pasien_keluarga_rj.penjelasan_penyakit, " +
                    "edukasi_pasien_keluarga_rj.hasil_pemeriksaan, edukasi_pasien_keluarga_rj.tindakan_medis, edukasi_pasien_keluarga_rj.perkiraan_hari_rawat, " +
                    "edukasi_pasien_keluarga_rj.penjelasan_komplikasi, edukasi_pasien_keluarga_rj.medis_lain, edukasi_pasien_keluarga_rj.nama_obat, " +
                    "edukasi_pasien_keluarga_rj.aturan_pakai, edukasi_pasien_keluarga_rj.jumlah_obat, edukasi_pasien_keluarga_rj.cara_penyimpanan, " +
                    "edukasi_pasien_keluarga_rj.efek_samping, edukasi_pasien_keluarga_rj.kontraindikasi, edukasi_pasien_keluarga_rj.interaksi, edukasi_pasien_keluarga_rj.pengobatan_lain, " +
                    "edukasi_pasien_keluarga_rj.farmakologi, edukasi_pasien_keluarga_rj.non_farmakologi, edukasi_pasien_keluarga_rj.nyeri_lain, " +
                    "edukasi_pasien_keluarga_rj.fisioterapi, edukasi_pasien_keluarga_rj.rehabilitasi_lain, edukasi_pasien_keluarga_rj.informasi_hak_kewajiban, " +
                    "edukasi_pasien_keluarga_rj.perawatan_luka, edukasi_pasien_keluarga_rj.penggunaan_alat_medis, edukasi_pasien_keluarga_rj.keamanan_lingkungan_bermain, " +
                    "edukasi_pasien_keluarga_rj.penanganan_lanjutan, edukasi_pasien_keluarga_rj.keamanan_lingkungan_dirumah, edukasi_pasien_keluarga_rj.peralatan_dirumah, " +
                    "edukasi_pasien_keluarga_rj.cuci_tangan, edukasi_pasien_keluarga_rj.keperawatan_lain, edukasi_pasien_keluarga_rj.bimbingan_rohani, " +
                    "edukasi_pasien_keluarga_rj.konseling_rohani, edukasi_pasien_keluarga_rj.rohaniawan_lain, edukasi_pasien_keluarga_rj.diet, " +
                    "edukasi_pasien_keluarga_rj.diet_lain, edukasi_pasien_keluarga_rj.diskusi, edukasi_pasien_keluarga_rj.demonstrasi, edukasi_pasien_keluarga_rj.praktek, " +
                    "edukasi_pasien_keluarga_rj.observasi, edukasi_pasien_keluarga_rj.ceramah, edukasi_pasien_keluarga_rj.waktu, edukasi_pasien_keluarga_rj.nama_pj, edukasi_pasien_keluarga_rj.umur, " +
                    "edukasi_pasien_keluarga_rj.no_ktp, edukasi_pasien_keluarga_rj.jk, edukasi_pasien_keluarga_rj.no_telp, edukasi_pasien_keluarga_rj.hubungan,edukasi_pasien_keluarga_rj.kia, " +
                    "edukasi_pasien_keluarga_rj.media,edukasi_pasien_keluarga_rj.nip,petugas.nama "+
                    "from edukasi_pasien_keluarga_rj inner join reg_periksa on edukasi_pasien_keluarga_rj.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join bahasa_pasien on bahasa_pasien.id=pasien.bahasa_pasien "+
                    "inner join kelurahan on pasien.kd_kel=kelurahan.kd_kel inner join kecamatan on pasien.kd_kec=kecamatan.kd_kec inner join kabupaten on pasien.kd_kab=kabupaten.kd_kab inner join propinsi on pasien.kd_prop=propinsi.kd_prop "+
                    "inner join petugas on edukasi_pasien_keluarga_rj.nip=petugas.nip where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnEdukasiPasienKeluargaActionPerformed

    private void BicaraKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BicaraKeyPressed
       Valid.pindah(evt,btnPetugas,KeteranganBicara);
    }//GEN-LAST:event_BicaraKeyPressed

    private void KeteranganBicaraKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganBicaraKeyPressed
        Valid.pindah(evt,Bicara,Penerjemah);
    }//GEN-LAST:event_KeteranganBicaraKeyPressed

    private void KeteranganBahasaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganBahasaKeyPressed
        Valid.pindah(evt,BahasaIsyarat,CaraBelajar);
    }//GEN-LAST:event_KeteranganBahasaKeyPressed

    private void BahasaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BahasaKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_BahasaKeyPressed

    private void PenerjemahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PenerjemahKeyPressed
        Valid.pindah(evt,KeteranganBicara,KeteranganPenerjemah);
    }//GEN-LAST:event_PenerjemahKeyPressed

    private void KeteranganPenerjemahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganPenerjemahKeyPressed
        Valid.pindah(evt,Penerjemah,BahasaIsyarat);
    }//GEN-LAST:event_KeteranganPenerjemahKeyPressed

    private void BahasaIsyaratKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BahasaIsyaratKeyPressed
        Valid.pindah(evt,KeteranganPenerjemah,KeteranganBahasa);
    }//GEN-LAST:event_BahasaIsyaratKeyPressed

    private void CaraBelajarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CaraBelajarKeyPressed
        Valid.pindah(evt,KeteranganBahasa,HambatanBelajar);
    }//GEN-LAST:event_CaraBelajarKeyPressed

    private void HambatanBelajarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HambatanBelajarKeyPressed
        Valid.pindah(evt,CaraBelajar,KeteranganHambatanBelajar);
    }//GEN-LAST:event_HambatanBelajarKeyPressed

    private void KeteranganHambatanBelajarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganHambatanBelajarKeyPressed
        Valid.pindah(evt,HambatanBelajar,KemampuanBelajar);
    }//GEN-LAST:event_KeteranganHambatanBelajarKeyPressed

    private void KemampuanBelajarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KemampuanBelajarKeyPressed
        Valid.pindah(evt,KeteranganHambatanBelajar,KeteranganKemampuanBelajar);
    }//GEN-LAST:event_KemampuanBelajarKeyPressed

    private void KeteranganKemampuanBelajarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganKemampuanBelajarKeyPressed
        Valid.pindah(evt,KemampuanBelajar,PenyakitnyaMerupakan);
    }//GEN-LAST:event_KeteranganKemampuanBelajarKeyPressed

    private void PenyakitnyaMerupakanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PenyakitnyaMerupakanKeyPressed
        Valid.pindah(evt,KeteranganKemampuanBelajar,KeteranganPenyakitnyaMerupakan);
    }//GEN-LAST:event_PenyakitnyaMerupakanKeyPressed

    private void KeteranganPenyakitnyaMerupakanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganPenyakitnyaMerupakanKeyPressed
        Valid.pindah(evt,PenyakitnyaMerupakan,KeputusanMemilihLayanan);
    }//GEN-LAST:event_KeteranganPenyakitnyaMerupakanKeyPressed

    private void KeputusanMemilihLayananKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeputusanMemilihLayananKeyPressed
        Valid.pindah(evt,KeteranganPenyakitnyaMerupakan,KeteranganKeputusanMemilihLayanan);
    }//GEN-LAST:event_KeputusanMemilihLayananKeyPressed

    private void KeteranganKeputusanMemilihLayananKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganKeputusanMemilihLayananKeyPressed
        Valid.pindah(evt,KeputusanMemilihLayanan,KeyakinanTerhadapHasil);
    }//GEN-LAST:event_KeteranganKeputusanMemilihLayananKeyPressed

    private void KeteranganKeyakinanTerhadapHasilKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganKeyakinanTerhadapHasilKeyPressed
        Valid.pindah(evt,KeyakinanTerhadapHasil,AspekKeyakinan);
    }//GEN-LAST:event_KeteranganKeyakinanTerhadapHasilKeyPressed

    private void KeyakinanTerhadapHasilKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeyakinanTerhadapHasilKeyPressed
        Valid.pindah(evt,KeteranganKeputusanMemilihLayanan,KeteranganKeyakinanTerhadapHasil);
    }//GEN-LAST:event_KeyakinanTerhadapHasilKeyPressed

    private void AspekKeyakinanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AspekKeyakinanKeyPressed
        Valid.pindah(evt,KeteranganKeyakinanTerhadapHasil,KeteranganAspekKeyakinan);
    }//GEN-LAST:event_AspekKeyakinanKeyPressed

    private void KeteranganAspekKeyakinanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeteranganAspekKeyakinanKeyPressed
        Valid.pindah(evt,AspekKeyakinan,KesediaanInformasi);
    }//GEN-LAST:event_KeteranganAspekKeyakinanKeyPressed

    private void PendidikanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PendidikanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PendidikanKeyPressed

    private void KesediaanInformasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KesediaanInformasiKeyPressed
        Valid.pindah(evt,KeteranganAspekKeyakinan,Diet);
    }//GEN-LAST:event_KesediaanInformasiKeyPressed

    private void DietKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DietKeyPressed
        Valid.pindah(evt,KesediaanInformasi,Prognosa);
    }//GEN-LAST:event_DietKeyPressed

    private void MedisLainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_MedisLainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_MedisLainKeyPressed

    private void KomplikasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KomplikasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KomplikasiKeyPressed

    private void PrognosaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PrognosaKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PrognosaKeyPressed

    private void HasilKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HasilKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_HasilKeyPressed

    private void TindakanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TindakanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TindakanKeyPressed

    private void HariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HariKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_HariKeyPressed

    private void FarmakologiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_FarmakologiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_FarmakologiKeyPressed

    private void NonfarmaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NonfarmaKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NonfarmaKeyPressed

    private void DietLainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DietLainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DietLainKeyPressed

    private void NamaObatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaObatKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NamaObatKeyPressed

    private void AturanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AturanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AturanKeyPressed

    private void JumlahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JumlahKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_JumlahKeyPressed

    private void PenyimpananKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PenyimpananKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PenyimpananKeyPressed

    private void EfekKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_EfekKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_EfekKeyPressed

    private void KontraindikasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KontraindikasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KontraindikasiKeyPressed

    private void ObatLainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ObatLainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ObatLainKeyPressed

    private void NyeriLainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NyeriLainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NyeriLainKeyPressed

    private void FisioKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_FisioKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_FisioKeyPressed

    private void BimbinganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BimbinganKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_BimbinganKeyPressed

    private void KonselingKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KonselingKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KonselingKeyPressed

    private void RohaniLainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RohaniLainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_RohaniLainKeyPressed

    private void RehabLainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RehabLainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_RehabLainKeyPressed

    private void HakKewajibanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HakKewajibanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_HakKewajibanKeyPressed

    private void LukaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_LukaKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_LukaKeyPressed

    private void AlatMedisKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlatMedisKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AlatMedisKeyPressed

    private void BermainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BermainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_BermainKeyPressed

    private void PenangananKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PenangananKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PenangananKeyPressed

    private void KeamananKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeamananKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KeamananKeyPressed

    private void AlatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlatKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_AlatKeyPressed

    private void CuciTanganKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CuciTanganKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CuciTanganKeyPressed

    private void KeperawatanLainKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeperawatanLainKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KeperawatanLainKeyPressed

    private void DiskusiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiskusiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiskusiKeyPressed

    private void WaktuKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_WaktuKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_WaktuKeyPressed

    private void DemonstrasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DemonstrasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DemonstrasiKeyPressed

    private void PraktekKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PraktekKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PraktekKeyPressed

    private void ObservasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ObservasiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ObservasiKeyPressed

    private void NamaPJKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaPJKeyPressed
        Valid.pindah(evt,Waktu,UmurPJ);
    }//GEN-LAST:event_NamaPJKeyPressed

    private void JKPJKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JKPJKeyPressed
        Valid.pindah(evt,NoKTP,NoTelp);
    }//GEN-LAST:event_JKPJKeyPressed

    private void NoTelpKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoTelpKeyPressed
        Valid.pindah(evt,JKPJ,BertindakAtas);
    }//GEN-LAST:event_NoTelpKeyPressed

    private void UmurPJKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_UmurPJKeyPressed
        Valid.pindah(evt,NamaPJ,NoKTP);
    }//GEN-LAST:event_UmurPJKeyPressed

    private void NoKTPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoKTPKeyPressed
        Valid.pindah(evt,UmurPJ,JKPJ);
    }//GEN-LAST:event_NoKTPKeyPressed

    private void BertindakAtasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BertindakAtasKeyPressed
        Valid.pindah(evt,NoTelp,BtnSimpan);
    }//GEN-LAST:event_BertindakAtasKeyPressed

    private void ambildataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ambildataActionPerformed
        if (ambildata.isSelected()) {
            // Ambil data dari database
            try {
                String sql = "SELECT * FROM surat_persetujuan_umum WHERE no_rawat = ?";
                PreparedStatement ps = koneksi.prepareStatement(sql);
                ps.setString(1, TNoRw.getText()); // Ambil nomor rawat dari textbox
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Ambil data dari hasil query
                    BertindakAtas.setSelectedItem(rs.getString("pengobatan_kepada"));
                    NamaPJ.setText(rs.getString("nama_pj"));
                    UmurPJ.setText(rs.getString("umur_pj"));
                    NoKTP.setText(rs.getString("no_ktppj"));
                    JKPJ.setSelectedItem(rs.getString("jkpj").replaceAll("L","Laki-laki").replaceAll("P","Perempuan"));
                    NoTelp.setText(rs.getString("no_telp"));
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
            // Bersihkan data jika checkbox tidak dicentang
            NamaPJ.setText("");
            NoKTP.setText("");
            NoTelp.setText("");
            BertindakAtas.setSelectedIndex(0);
            BertindakAtas.setSelectedIndex(0);
            JKPJ.setSelectedIndex(0);
        }
    }//GEN-LAST:event_ambildataActionPerformed

    private void MediaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_MediaKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_MediaKeyPressed

    private void MediaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MediaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MediaActionPerformed

    private void KIAKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KIAKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KIAKeyPressed

    private void InteraksiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_InteraksiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_InteraksiKeyPressed

    private void CeramahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CeramahKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_CeramahKeyPressed
	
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
            RMEdukasiPasienKeluargaRawatJalan dialog = new RMEdukasiPasienKeluargaRawatJalan(new javax.swing.JFrame(), true);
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
    private widget.ComboBox Alat;
    private widget.ComboBox AlatMedis;
    private widget.ComboBox AspekKeyakinan;
    private widget.ComboBox Aturan;
    private widget.TextBox Bahasa;
    private widget.ComboBox BahasaIsyarat;
    private widget.ComboBox Bermain;
    private widget.ComboBox BertindakAtas;
    private widget.ComboBox Bicara;
    private widget.ComboBox Bimbingan;
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.ComboBox CaraBelajar;
    private widget.ComboBox Ceramah;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkKejadian;
    private widget.ComboBox CuciTangan;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Demonstrasi;
    private widget.ComboBox Detik;
    private widget.ComboBox Diet;
    private widget.TextBox DietLain;
    private widget.ComboBox Diskusi;
    private widget.ComboBox Efek;
    private widget.ComboBox Farmakologi;
    private widget.ComboBox Fisio;
    private widget.PanelBiasa FormInput;
    private widget.ComboBox HakKewajiban;
    private widget.ComboBox HambatanBelajar;
    private widget.ComboBox Hari;
    private widget.ComboBox Hasil;
    private widget.ComboBox Interaksi;
    private widget.TextBox JK;
    private widget.ComboBox JKPJ;
    private widget.ComboBox Jam;
    private widget.ComboBox Jumlah;
    private widget.ComboBox KIA;
    private widget.ComboBox Keamanan;
    private widget.ComboBox KemampuanBelajar;
    private widget.TextBox KeperawatanLain;
    private widget.ComboBox KeputusanMemilihLayanan;
    private widget.ComboBox KesediaanInformasi;
    private widget.TextBox KeteranganAspekKeyakinan;
    private widget.TextBox KeteranganBahasa;
    private widget.TextBox KeteranganBicara;
    private widget.TextBox KeteranganHambatanBelajar;
    private widget.TextBox KeteranganKemampuanBelajar;
    private widget.TextBox KeteranganKeputusanMemilihLayanan;
    private widget.TextBox KeteranganKeyakinanTerhadapHasil;
    private widget.TextBox KeteranganPenerjemah;
    private widget.TextBox KeteranganPenyakitnyaMerupakan;
    private widget.ComboBox KeyakinanTerhadapHasil;
    private widget.ComboBox Komplikasi;
    private widget.ComboBox Konseling;
    private widget.ComboBox Kontraindikasi;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ComboBox Luka;
    private widget.ComboBox Media;
    private widget.TextBox MedisLain;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnEdukasiPasienKeluarga;
    private widget.TextBox KdPetugas;
    private widget.ComboBox NamaObat;
    private widget.TextBox NamaPJ;
    private widget.TextBox NmPetugas;
    private widget.TextBox NoKTP;
    private widget.TextBox NoTelp;
    private widget.ComboBox Nonfarma;
    private widget.TextBox NyeriLain;
    private widget.TextBox ObatLain;
    private widget.ComboBox Observasi;
    private javax.swing.JPanel PanelInput;
    private widget.ComboBox Penanganan;
    private widget.TextBox Pendidikan;
    private widget.ComboBox Penerjemah;
    private widget.ComboBox PenyakitnyaMerupakan;
    private widget.ComboBox Penyimpanan;
    private widget.ComboBox Praktek;
    private widget.ComboBox Prognosa;
    private widget.TextBox RehabLain;
    private widget.TextBox RohaniLain;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.ComboBox Tindakan;
    private widget.TextBox UmurPJ;
    private widget.TextBox Waktu;
    private javax.swing.JCheckBox ambildata;
    private widget.Button btnPetugas;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel100;
    private widget.Label jLabel101;
    private widget.Label jLabel102;
    private widget.Label jLabel103;
    private widget.Label jLabel104;
    private widget.Label jLabel105;
    private widget.Label jLabel106;
    private widget.Label jLabel107;
    private widget.Label jLabel108;
    private widget.Label jLabel109;
    private widget.Label jLabel11;
    private widget.Label jLabel110;
    private widget.Label jLabel111;
    private widget.Label jLabel112;
    private widget.Label jLabel113;
    private widget.Label jLabel114;
    private widget.Label jLabel115;
    private widget.Label jLabel116;
    private widget.Label jLabel117;
    private widget.Label jLabel118;
    private widget.Label jLabel119;
    private widget.Label jLabel120;
    private widget.Label jLabel121;
    private widget.Label jLabel122;
    private widget.Label jLabel123;
    private widget.Label jLabel124;
    private widget.Label jLabel125;
    private widget.Label jLabel126;
    private widget.Label jLabel127;
    private widget.Label jLabel128;
    private widget.Label jLabel129;
    private widget.Label jLabel13;
    private widget.Label jLabel130;
    private widget.Label jLabel131;
    private widget.Label jLabel14;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel20;
    private widget.Label jLabel21;
    private widget.Label jLabel4;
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
    private widget.Label jLabel7;
    private widget.Label jLabel72;
    private widget.Label jLabel74;
    private widget.Label jLabel75;
    private widget.Label jLabel76;
    private widget.Label jLabel77;
    private widget.Label jLabel78;
    private widget.Label jLabel79;
    private widget.Label jLabel8;
    private widget.Label jLabel80;
    private widget.Label jLabel81;
    private widget.Label jLabel82;
    private widget.Label jLabel83;
    private widget.Label jLabel84;
    private widget.Label jLabel85;
    private widget.Label jLabel86;
    private widget.Label jLabel87;
    private widget.Label jLabel88;
    private widget.Label jLabel89;
    private widget.Label jLabel9;
    private widget.Label jLabel90;
    private widget.Label jLabel91;
    private widget.Label jLabel92;
    private widget.Label jLabel93;
    private widget.Label jLabel94;
    private widget.Label jLabel95;
    private widget.Label jLabel96;
    private widget.Label jLabel97;
    private widget.Label jLabel98;
    private widget.Label jLabel99;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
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
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,edukasi_pasien_keluarga_rj.tanggal,"+
                    "edukasi_pasien_keluarga_rj.bicara,edukasi_pasien_keluarga_rj.keterangan_bicara,bahasa_pasien.nama_bahasa,edukasi_pasien_keluarga_rj.bahasa_sehari,"+
                    "edukasi_pasien_keluarga_rj.perlu_penerjemah,edukasi_pasien_keluarga_rj.keterangan_penerjemah,edukasi_pasien_keluarga_rj.bahasa_isyarat,"+
                    "edukasi_pasien_keluarga_rj.cara_belajar,edukasi_pasien_keluarga_rj.hambatan_belajar,edukasi_pasien_keluarga_rj.keterangan_hambatan_belajar,"+
                    "edukasi_pasien_keluarga_rj.kemampuan_belajar,edukasi_pasien_keluarga_rj.keterangan_kemampuan_belajar,pasien.pnd,"+
                    "edukasi_pasien_keluarga_rj.penyakitnya_merupakan,edukasi_pasien_keluarga_rj.keterangan_penyakitnya_merupakan,edukasi_pasien_keluarga_rj.keputusan_memilih_layanan,"+
                    "edukasi_pasien_keluarga_rj.keterangan_keputusan_memilih_layanan,edukasi_pasien_keluarga_rj.keyakinan_terhadap_terapi,"+
                    "edukasi_pasien_keluarga_rj.keterangan_keyakinan_terhadap_terapi,edukasi_pasien_keluarga_rj.aspek_keyakinan_dipertimbangkan,"+
                    "edukasi_pasien_keluarga_rj.keterangan_aspek_keyakinan_dipertimbangkan,edukasi_pasien_keluarga_rj.kesediaan_menerima_informasi,"+
                    "edukasi_pasien_keluarga_rj.penjelasan_penyakit, " +
                    "edukasi_pasien_keluarga_rj.hasil_pemeriksaan, edukasi_pasien_keluarga_rj.tindakan_medis, edukasi_pasien_keluarga_rj.perkiraan_hari_rawat, " +
                    "edukasi_pasien_keluarga_rj.penjelasan_komplikasi, edukasi_pasien_keluarga_rj.medis_lain, edukasi_pasien_keluarga_rj.nama_obat, " +
                    "edukasi_pasien_keluarga_rj.aturan_pakai, edukasi_pasien_keluarga_rj.jumlah_obat, edukasi_pasien_keluarga_rj.cara_penyimpanan, " +
                    "edukasi_pasien_keluarga_rj.efek_samping, edukasi_pasien_keluarga_rj.kontraindikasi, edukasi_pasien_keluarga_rj.interaksi, edukasi_pasien_keluarga_rj.pengobatan_lain, " +
                    "edukasi_pasien_keluarga_rj.farmakologi, edukasi_pasien_keluarga_rj.non_farmakologi, edukasi_pasien_keluarga_rj.nyeri_lain, " +
                    "edukasi_pasien_keluarga_rj.fisioterapi, edukasi_pasien_keluarga_rj.rehabilitasi_lain, edukasi_pasien_keluarga_rj.informasi_hak_kewajiban, " +
                    "edukasi_pasien_keluarga_rj.perawatan_luka, edukasi_pasien_keluarga_rj.penggunaan_alat_medis, edukasi_pasien_keluarga_rj.keamanan_lingkungan_bermain, " +
                    "edukasi_pasien_keluarga_rj.penanganan_lanjutan, edukasi_pasien_keluarga_rj.keamanan_lingkungan_dirumah, edukasi_pasien_keluarga_rj.peralatan_dirumah, " +
                    "edukasi_pasien_keluarga_rj.cuci_tangan, edukasi_pasien_keluarga_rj.keperawatan_lain, edukasi_pasien_keluarga_rj.bimbingan_rohani, " +
                    "edukasi_pasien_keluarga_rj.konseling_rohani, edukasi_pasien_keluarga_rj.rohaniawan_lain, edukasi_pasien_keluarga_rj.diet, " +
                    "edukasi_pasien_keluarga_rj.diet_lain, edukasi_pasien_keluarga_rj.diskusi, edukasi_pasien_keluarga_rj.demonstrasi, edukasi_pasien_keluarga_rj.praktek, " +
                    "edukasi_pasien_keluarga_rj.observasi, edukasi_pasien_keluarga_rj.ceramah, edukasi_pasien_keluarga_rj.waktu, edukasi_pasien_keluarga_rj.nama_pj, edukasi_pasien_keluarga_rj.umur, " +
                    "edukasi_pasien_keluarga_rj.no_ktp, edukasi_pasien_keluarga_rj.jk, edukasi_pasien_keluarga_rj.no_telp, edukasi_pasien_keluarga_rj.hubungan, edukasi_pasien_keluarga_rj.kia, " +
                    "edukasi_pasien_keluarga_rj.media,edukasi_pasien_keluarga_rj.nip,petugas.nama "+ 
                    "from edukasi_pasien_keluarga_rj inner join reg_periksa on edukasi_pasien_keluarga_rj.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join bahasa_pasien on bahasa_pasien.id=pasien.bahasa_pasien "+
                    "inner join petugas on edukasi_pasien_keluarga_rj.nip=petugas.nip where "+
                    "edukasi_pasien_keluarga_rj.tanggal between ? and ? order by edukasi_pasien_keluarga_rj.tanggal");
            }else{
                ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rawat,pasien.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,edukasi_pasien_keluarga_rj.tanggal,"+
                    "edukasi_pasien_keluarga_rj.bicara,edukasi_pasien_keluarga_rj.keterangan_bicara,bahasa_pasien.nama_bahasa,edukasi_pasien_keluarga_rj.bahasa_sehari,"+
                    "edukasi_pasien_keluarga_rj.perlu_penerjemah,edukasi_pasien_keluarga_rj.keterangan_penerjemah,edukasi_pasien_keluarga_rj.bahasa_isyarat,"+
                    "edukasi_pasien_keluarga_rj.cara_belajar,edukasi_pasien_keluarga_rj.hambatan_belajar,edukasi_pasien_keluarga_rj.keterangan_hambatan_belajar,"+
                    "edukasi_pasien_keluarga_rj.kemampuan_belajar,edukasi_pasien_keluarga_rj.keterangan_kemampuan_belajar,pasien.pnd,"+
                    "edukasi_pasien_keluarga_rj.penyakitnya_merupakan,edukasi_pasien_keluarga_rj.keterangan_penyakitnya_merupakan,edukasi_pasien_keluarga_rj.keputusan_memilih_layanan,"+
                    "edukasi_pasien_keluarga_rj.keterangan_keputusan_memilih_layanan,edukasi_pasien_keluarga_rj.keyakinan_terhadap_terapi,"+
                    "edukasi_pasien_keluarga_rj.keterangan_keyakinan_terhadap_terapi,edukasi_pasien_keluarga_rj.aspek_keyakinan_dipertimbangkan,"+
                    "edukasi_pasien_keluarga_rj.keterangan_aspek_keyakinan_dipertimbangkan,edukasi_pasien_keluarga_rj.kesediaan_menerima_informasi,"+
                    "edukasi_pasien_keluarga_rj.penjelasan_penyakit, " +
                    "edukasi_pasien_keluarga_rj.hasil_pemeriksaan, edukasi_pasien_keluarga_rj.tindakan_medis, edukasi_pasien_keluarga_rj.perkiraan_hari_rawat, " +
                    "edukasi_pasien_keluarga_rj.penjelasan_komplikasi, edukasi_pasien_keluarga_rj.medis_lain, edukasi_pasien_keluarga_rj.nama_obat, " +
                    "edukasi_pasien_keluarga_rj.aturan_pakai, edukasi_pasien_keluarga_rj.jumlah_obat, edukasi_pasien_keluarga_rj.cara_penyimpanan, " +
                    "edukasi_pasien_keluarga_rj.efek_samping, edukasi_pasien_keluarga_rj.kontraindikasi, edukasi_pasien_keluarga_rj.interaksi, edukasi_pasien_keluarga_rj.pengobatan_lain, " +
                    "edukasi_pasien_keluarga_rj.farmakologi, edukasi_pasien_keluarga_rj.non_farmakologi, edukasi_pasien_keluarga_rj.nyeri_lain, " +
                    "edukasi_pasien_keluarga_rj.fisioterapi, edukasi_pasien_keluarga_rj.rehabilitasi_lain, edukasi_pasien_keluarga_rj.informasi_hak_kewajiban, " +
                    "edukasi_pasien_keluarga_rj.perawatan_luka, edukasi_pasien_keluarga_rj.penggunaan_alat_medis, edukasi_pasien_keluarga_rj.keamanan_lingkungan_bermain, " +
                    "edukasi_pasien_keluarga_rj.penanganan_lanjutan, edukasi_pasien_keluarga_rj.keamanan_lingkungan_dirumah, edukasi_pasien_keluarga_rj.peralatan_dirumah, " +
                    "edukasi_pasien_keluarga_rj.cuci_tangan, edukasi_pasien_keluarga_rj.keperawatan_lain, edukasi_pasien_keluarga_rj.bimbingan_rohani, " +
                    "edukasi_pasien_keluarga_rj.konseling_rohani, edukasi_pasien_keluarga_rj.rohaniawan_lain, edukasi_pasien_keluarga_rj.diet, " +
                    "edukasi_pasien_keluarga_rj.diet_lain, edukasi_pasien_keluarga_rj.diskusi, edukasi_pasien_keluarga_rj.demonstrasi, edukasi_pasien_keluarga_rj.praktek, " +
                    "edukasi_pasien_keluarga_rj.observasi, edukasi_pasien_keluarga_rj.ceramah, edukasi_pasien_keluarga_rj.waktu, edukasi_pasien_keluarga_rj.nama_pj, edukasi_pasien_keluarga_rj.umur, " +
                    "edukasi_pasien_keluarga_rj.no_ktp, edukasi_pasien_keluarga_rj.jk, edukasi_pasien_keluarga_rj.no_telp, edukasi_pasien_keluarga_rj.hubungan, edukasi_pasien_keluarga_rj.kia, " +
                    "edukasi_pasien_keluarga_rj.media,edukasi_pasien_keluarga_rj.nip,petugas.nama "+      
                    "from edukasi_pasien_keluarga_rj inner join reg_periksa on edukasi_pasien_keluarga_rj.no_rawat=reg_periksa.no_rawat "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join bahasa_pasien on bahasa_pasien.id=pasien.bahasa_pasien "+
                    "inner join petugas on edukasi_pasien_keluarga_rj.nip=petugas.nip where "+
                    "edukasi_pasien_keluarga_rj.tanggal between ? and ? and (reg_periksa.no_rawat like ? or pasien.no_rkm_medis like ? or pasien.nm_pasien like ? or edukasi_pasien_keluarga_rj.nip like ? or petugas.nama like ?) "+
                    "order by edukasi_pasien_keluarga_rj.tanggal ");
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
                        rs.getString("no_rawat"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien"), rs.getString("tgl_lahir"), 
                        rs.getString("jk"), rs.getString("tanggal"), rs.getString("bicara"), rs.getString("keterangan_bicara"), 
                        rs.getString("nama_bahasa"), rs.getString("bahasa_sehari"), rs.getString("perlu_penerjemah"), 
                        rs.getString("keterangan_penerjemah"), rs.getString("bahasa_isyarat"), rs.getString("cara_belajar"), 
                        rs.getString("hambatan_belajar"), rs.getString("keterangan_hambatan_belajar"), rs.getString("kemampuan_belajar"), 
                        rs.getString("keterangan_kemampuan_belajar"), rs.getString("pnd"), rs.getString("penyakitnya_merupakan"), 
                        rs.getString("keterangan_penyakitnya_merupakan"), rs.getString("keputusan_memilih_layanan"), 
                        rs.getString("keterangan_keputusan_memilih_layanan"), rs.getString("keyakinan_terhadap_terapi"), 
                        rs.getString("keterangan_keyakinan_terhadap_terapi"), rs.getString("aspek_keyakinan_dipertimbangkan"), 
                        rs.getString("keterangan_aspek_keyakinan_dipertimbangkan"), rs.getString("kesediaan_menerima_informasi"), 
                        rs.getString("penjelasan_penyakit"), rs.getString("hasil_pemeriksaan"), rs.getString("tindakan_medis"), 
                        rs.getString("perkiraan_hari_rawat"), rs.getString("penjelasan_komplikasi"), rs.getString("medis_lain"), 
                        rs.getString("nama_obat"), rs.getString("aturan_pakai"), rs.getString("jumlah_obat"), rs.getString("cara_penyimpanan"), 
                        rs.getString("efek_samping"), rs.getString("kontraindikasi"), rs.getString("interaksi"), rs.getString("pengobatan_lain"), 
                        rs.getString("farmakologi"), rs.getString("non_farmakologi"), rs.getString("nyeri_lain"), rs.getString("fisioterapi"), 
                        rs.getString("rehabilitasi_lain"), rs.getString("informasi_hak_kewajiban"), rs.getString("perawatan_luka"), 
                        rs.getString("penggunaan_alat_medis"), rs.getString("keamanan_lingkungan_bermain"), rs.getString("penanganan_lanjutan"), 
                        rs.getString("keamanan_lingkungan_dirumah"), rs.getString("peralatan_dirumah"), rs.getString("cuci_tangan"), rs.getString("kia"),
                        rs.getString("keperawatan_lain"), rs.getString("bimbingan_rohani"), rs.getString("konseling_rohani"), 
                        rs.getString("rohaniawan_lain"), rs.getString("diet"), rs.getString("diet_lain"), rs.getString("diskusi"), 
                        rs.getString("demonstrasi"), rs.getString("praktek"), rs.getString("observasi"), rs.getString("ceramah"), rs.getString("media"), rs.getString("waktu"), 
                        rs.getString("nama_pj"), rs.getString("umur"), rs.getString("no_ktp"), rs.getString("jk"), rs.getString("no_telp"), 
                        rs.getString("hubungan"),rs.getString("nip"),rs.getString("nama")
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
        Tanggal.setDate(new Date());  // Set tanggal ke hari ini
        Bicara.setSelectedIndex(0);  // Set pilihan Bicara ke item pertama
        KeteranganBicara.setText("");  // Kosongkan Keterangan Bicara
        Penerjemah.setSelectedIndex(0);  // Set pilihan Penerjemah ke item pertama
        KeteranganPenerjemah.setText("");  // Kosongkan Keterangan Penerjemah
        BahasaIsyarat.setSelectedIndex(0);  // Set pilihan Bahasa Isyarat ke item pertama
        KeteranganBahasa.setText("");  // Kosongkan Keterangan Bahasa
        CaraBelajar.setSelectedIndex(0);  // Set pilihan Cara Belajar ke item pertama
        HambatanBelajar.setSelectedIndex(0);  // Set pilihan Hambatan Belajar ke item pertama
        KeteranganHambatanBelajar.setText("");  // Kosongkan Keterangan Hambatan Belajar
        KemampuanBelajar.setSelectedIndex(0);  // Set pilihan Kemampuan Belajar ke item pertama
        KeteranganKemampuanBelajar.setText("");  // Kosongkan Keterangan Kemampuan Belajar
        Pendidikan.setText("");  // Kosongkan Pendidikan
        PenyakitnyaMerupakan.setSelectedIndex(0);  // Set pilihan Penyakitnya Merupakan ke item pertama
        KeteranganPenyakitnyaMerupakan.setText("");  // Kosongkan Keterangan Penyakitnya Merupakan
        KeputusanMemilihLayanan.setSelectedIndex(0);  // Set pilihan Keputusan Memilih Layanan ke item pertama
        KeteranganKeputusanMemilihLayanan.setText("");  // Kosongkan Keterangan Keputusan Memilih Layanan
        KeyakinanTerhadapHasil.setSelectedIndex(0);  // Set pilihan Keyakinan Terhadap Hasil ke item pertama
        KeteranganKeyakinanTerhadapHasil.setText("");  // Kosongkan Keterangan Keyakinan Terhadap Hasil
        AspekKeyakinan.setSelectedIndex(0);  // Set pilihan Aspek Keyakinan ke item pertama
        KeteranganAspekKeyakinan.setText("");  // Kosongkan Keterangan Aspek Keyakinan
        KesediaanInformasi.setSelectedIndex(0);  // Set pilihan Kesediaan Informasi ke item pertama
        Diet.setSelectedIndex(0);  // Set pilihan Diet ke item pertama
        DietLain.setText("");  // Kosongkan Diet Lain
        Diskusi.setSelectedIndex(0);  // Set pilihan Diskusi ke item pertama
        Demonstrasi.setSelectedIndex(0);  // Set pilihan Demonstrasi ke item pertama
        Praktek.setSelectedIndex(0);  // Set pilihan Praktek ke item pertama
        Observasi.setSelectedIndex(0);  // Set pilihan Observasi ke item pertama
        Ceramah.setSelectedIndex(0);
        Media.setSelectedIndex(0);
        Waktu.setText("");  // Kosongkan Waktu
        NamaPJ.setText("");  // Kosongkan Nama PJ
        UmurPJ.setText("");  // Kosongkan Umur PJ
        NoKTP.setText("");  // Kosongkan No KTP
        JKPJ.setSelectedIndex(0);  // Set pilihan JKPJ ke item pertama
        NoTelp.setText("");  // Kosongkan No Telp
        BertindakAtas.setSelectedIndex(0);  // Set Bertindak Atas ke item pertama
       

        // Reset kolom lainnya yang tidak disebutkan sebelumnya, seperti:
        NamaObat.setSelectedIndex(0);  // Kosongkan Nama Obat
        Aturan.setSelectedIndex(0);  // Kosongkan Aturan
        Jumlah.setSelectedIndex(0);  // Kosongkan Jumlah
        Penyimpanan.setSelectedIndex(0);  // Kosongkan Penyimpanan
        Efek.setSelectedIndex(0);  // Kosongkan Efek
        Kontraindikasi.setSelectedIndex(0);  // Kosongkan Kontraindikasi
        Interaksi.setSelectedIndex(0);
        ObatLain.setText("");  // Kosongkan Obat Lain
        Farmakologi.setSelectedIndex(0);  // Kosongkan Farmakologi
        Nonfarma.setSelectedIndex(0);  // Kosongkan Nonfarmakologi
        NyeriLain.setText("");  // Kosongkan Nyeri Lain
        Fisio.setSelectedIndex(0);  // Kosongkan Fisioterapi
        RehabLain.setText("");  // Kosongkan Rehabilitasi Lain

        // Kosongkan Bimbingan, Konseling, dan Rohani
        Bimbingan.setSelectedIndex(0);  // Kosongkan Bimbingan
        Konseling.setSelectedIndex(0);  // Kosongkan Konseling
        RohaniLain.setText("");  // Kosongkan Rohani Lain
        AlatMedis.setSelectedIndex(0);  // Kosongkan Alat Medis
        Keamanan.setSelectedIndex(0);  // Kosongkan Keamanan Lingkungan
        Alat.setSelectedIndex(0);  // Kosongkan Alat
        CuciTangan.setSelectedIndex(0);  // Kosongkan Cuci Tangan
        KIA.setSelectedIndex(0);
        KeperawatanLain.setText("");  // Kosongkan Keperawatan Lain

        // Kosongkan hak dan kewajiban
        HakKewajiban.setSelectedIndex(0);  // Kosongkan Hak & Kewajiban
        Luka.setSelectedIndex(0);  // Kosongkan Perawatan Luka

        // Jika Anda perlu reset lebih lanjut untuk komponen lain yang terhubung, Anda bisa melanjutkan dengan cara yang sama
        Bicara.requestFocus();  // Fokuskan ke Bicara jika diperlukan
    }



    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()); 
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            Bicara.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());
            KeteranganBicara.setText(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString());
            Bahasa.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());
            KeteranganBahasa.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());
            Penerjemah.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());
            KeteranganPenerjemah.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());
            BahasaIsyarat.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            CaraBelajar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());
            HambatanBelajar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());
            KeteranganHambatanBelajar.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());
            KemampuanBelajar.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());
            KeteranganKemampuanBelajar.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());
            Pendidikan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());
            PenyakitnyaMerupakan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());
            KeteranganPenyakitnyaMerupakan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());
            KeputusanMemilihLayanan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());
            KeteranganKeputusanMemilihLayanan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());
            KeyakinanTerhadapHasil.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());
            KeteranganKeyakinanTerhadapHasil.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
            AspekKeyakinan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            KeteranganAspekKeyakinan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
            KesediaanInformasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            
            Prognosa.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString());
            Hasil.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());
            Tindakan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),30).toString());
            Hari.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),31).toString());
            Komplikasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),32).toString());
            MedisLain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),33).toString());

            NamaObat.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),34).toString());
            Aturan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),35).toString());
            Jumlah.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),36).toString());
            Penyimpanan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),37).toString());
            Efek.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),38).toString());
            Kontraindikasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),39).toString());
            Interaksi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString());
            ObatLain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),41).toString());

            Farmakologi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),42).toString());
            Nonfarma.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),43).toString());
            NyeriLain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),44).toString());

            Fisio.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),45).toString());
            RehabLain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),46).toString());

            HakKewajiban.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),47).toString());
            Luka.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),48).toString());
            AlatMedis.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),49).toString());
            Bermain.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),50).toString());
            Penanganan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),51).toString());
            Keamanan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),52).toString());
            Alat.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),53).toString());
            CuciTangan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),54).toString());
            KIA.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),55).toString());
            KeperawatanLain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),56).toString());

            Bimbingan.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),57).toString());
            Konseling.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),58).toString());
            RohaniLain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),59).toString());

            Diet.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),60).toString());
            DietLain.setText(tbObat.getValueAt(tbObat.getSelectedRow(),61).toString());

            Diskusi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),62).toString());
            Demonstrasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),63).toString());
            Praktek.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),64).toString());
            Observasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),65).toString());
            Ceramah.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),66).toString());
            Media.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),67).toString());
            Waktu.setText(tbObat.getValueAt(tbObat.getSelectedRow(),68).toString());

            NamaPJ.setText(tbObat.getValueAt(tbObat.getSelectedRow(),69).toString());
            UmurPJ.setText(tbObat.getValueAt(tbObat.getSelectedRow(),70).toString());
            NoKTP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),71).toString());
            JKPJ.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),72).toString().replaceAll("L","Laki-laki").replaceAll("P","Perempuan")); 
            NoTelp.setText(tbObat.getValueAt(tbObat.getSelectedRow(),73).toString());
            BertindakAtas.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),74).toString());

            //NIP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),75).toString());
            //NamaPetugas.setText(tbObat.getValueAt(tbObat.getSelectedRow(),76).toString());
            Jam.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString().substring(11,13));
            Menit.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString().substring(14,16));
            Detik.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString().substring(17,19));
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
        }
    }
    
    private void isRawat() {
         try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,"+
                    "bahasa_pasien.nama_bahasa,pasien.pnd,reg_periksa.tgl_registrasi,reg_periksa.jam_reg "+
                    "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                    "inner join bahasa_pasien on bahasa_pasien.id=pasien.bahasa_pasien "+
                    "where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,TNoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    TPasien.setText(rs.getString("nm_pasien"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                    TglLahir.setText(rs.getString("tgl_lahir"));
                    Pendidikan.setText(rs.getString("pnd"));
                    JK.setText(rs.getString("jk"));
                    Bahasa.setText(rs.getString("nama_bahasa"));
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
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.getedukasi_pasien_keluarga_rj());
        BtnHapus.setEnabled(akses.getedukasi_pasien_keluarga_rj());
        BtnEdit.setEnabled(akses.getedukasi_pasien_keluarga_rj());
        BtnPrint.setEnabled(akses.getedukasi_pasien_keluarga_rj()); 
        if(akses.getjml2()>=1){
            KdPetugas.setEditable(false);
            btnPetugas.setEnabled(false);
            KdPetugas.setText(akses.getkode());
            NmPetugas.setText(Sequel.CariPetugas(KdPetugas.getText()));
            if(NmPetugas.getText().equals("")){
                KdPetugas.setText("");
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
        timerJam = new javax.swing.Timer(1240, taskPerformer);
        timerJam.start();
    }

    private void ganti() {
        if(Sequel.mengedittf("edukasi_pasien_keluarga_rj","no_rawat=?","no_rawat=?,tanggal=?,nip=?,bicara=?,keterangan_bicara=?,bahasa_sehari=?,perlu_penerjemah=?,"+
            "keterangan_penerjemah=?,bahasa_isyarat=?,cara_belajar=?,hambatan_belajar=?,keterangan_hambatan_belajar=?,"+
            "kemampuan_belajar=?,keterangan_kemampuan_belajar=?,penyakitnya_merupakan=?,keterangan_penyakitnya_merupakan=?,"+
            "keputusan_memilih_layanan=?,keterangan_keputusan_memilih_layanan=?,keyakinan_terhadap_terapi=?,"+
            "keterangan_keyakinan_terhadap_terapi=?,aspek_keyakinan_dipertimbangkan=?,keterangan_aspek_keyakinan_dipertimbangkan=?,"+
            "kesediaan_menerima_informasi=?,penjelasan_penyakit=?,hasil_pemeriksaan=?,tindakan_medis=?,perkiraan_hari_rawat=?,"+
            "penjelasan_komplikasi=?,medis_lain=?,nama_obat=?,aturan_pakai=?,jumlah_obat=?,cara_penyimpanan=?,efek_samping=?,"+
            "kontraindikasi=?,interaksi=?,pengobatan_lain=?,farmakologi=?,non_farmakologi=?,nyeri_lain=?,fisioterapi=?,rehabilitasi_lain=?,"+
            "informasi_hak_kewajiban=?,perawatan_luka=?,penggunaan_alat_medis=?,keamanan_lingkungan_bermain=?,penanganan_lanjutan=?,"+
            "keamanan_lingkungan_dirumah=?,peralatan_dirumah=?,cuci_tangan=?,keperawatan_lain=?,bimbingan_rohani=?,"+
            "konseling_rohani=?,rohaniawan_lain=?,diet=?,diet_lain=?,diskusi=?,demonstrasi=?,praktek=?,observasi=?,"+
            "waktu=?,nama_pj=?,umur=?,no_ktp=?,jk=?,no_telp=?,hubungan=?,kia=?,media=?,ceramah=?",71,new String[]{ // total number of parameter
                
            TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            KdPetugas.getText(),Bicara.getSelectedItem().toString(),KeteranganBicara.getText(),KeteranganBahasa.getText(),Penerjemah.getSelectedItem().toString(),
            KeteranganPenerjemah.getText(),BahasaIsyarat.getSelectedItem().toString(),CaraBelajar.getSelectedItem().toString(),HambatanBelajar.getSelectedItem().toString(),
            KeteranganHambatanBelajar.getText(),KemampuanBelajar.getSelectedItem().toString(),KeteranganKemampuanBelajar.getText(),
            PenyakitnyaMerupakan.getSelectedItem().toString(),KeteranganPenyakitnyaMerupakan.getText(),KeputusanMemilihLayanan.getSelectedItem().toString(),
            KeteranganKeputusanMemilihLayanan.getText(),KeyakinanTerhadapHasil.getSelectedItem().toString(),KeteranganKeyakinanTerhadapHasil.getText(),
            AspekKeyakinan.getSelectedItem().toString(),KeteranganAspekKeyakinan.getText(),KesediaanInformasi.getSelectedItem().toString(),
            Prognosa.getSelectedItem().toString(),Hasil.getSelectedItem().toString(),Tindakan.getSelectedItem().toString(),Hari.getSelectedItem().toString(),
            Komplikasi.getSelectedItem().toString(),MedisLain.getText(),
            NamaObat.getSelectedItem().toString(),Aturan.getSelectedItem().toString(),Jumlah.getSelectedItem().toString(),Penyimpanan.getSelectedItem().toString(),
            Efek.getSelectedItem().toString(),Kontraindikasi.getSelectedItem().toString(),Interaksi.getSelectedItem().toString(),ObatLain.getText(),
            Farmakologi.getSelectedItem().toString(),Nonfarma.getSelectedItem().toString(),NyeriLain.getText(),
            Fisio.getSelectedItem().toString(),RehabLain.getText(),
            HakKewajiban.getSelectedItem().toString(),Luka.getSelectedItem().toString(),AlatMedis.getSelectedItem().toString(),Bermain.getSelectedItem().toString(),
            Penanganan.getSelectedItem().toString(),Keamanan.getSelectedItem().toString(),Alat.getSelectedItem().toString(),CuciTangan.getSelectedItem().toString(),
            KeperawatanLain.getText(),
            Bimbingan.getSelectedItem().toString(),Konseling.getSelectedItem().toString(),RohaniLain.getText(),
            Diet.getSelectedItem().toString(),DietLain.getText(),
            Diskusi.getSelectedItem().toString(),Demonstrasi.getSelectedItem().toString(),Praktek.getSelectedItem().toString(),Observasi.getSelectedItem().toString(),
            Waktu.getText(),
            NamaPJ.getText(),UmurPJ.getText(),NoKTP.getText(),
            JKPJ.getSelectedItem().toString().substring(0,1),NoTelp.getText(),BertindakAtas.getSelectedItem().toString(),KIA.getSelectedItem().toString(),Media.getSelectedItem().toString(),Ceramah.getSelectedItem().toString(),
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
            
        })==true){
            tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
            tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),3);
            tbObat.setValueAt(JK.getText().substring(0,1),tbObat.getSelectedRow(),4);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),tbObat.getSelectedRow(),5);
            tbObat.setValueAt(Bicara.getSelectedItem().toString(),tbObat.getSelectedRow(),6);
            tbObat.setValueAt(KeteranganBicara.getText(),tbObat.getSelectedRow(),7);
            tbObat.setValueAt(Bahasa.getText(),tbObat.getSelectedRow(),8);
            tbObat.setValueAt(KeteranganBahasa.getText(),tbObat.getSelectedRow(),9);
            tbObat.setValueAt(Penerjemah.getSelectedItem().toString(),tbObat.getSelectedRow(),10);
            tbObat.setValueAt(KeteranganPenerjemah.getText(),tbObat.getSelectedRow(),11);
            tbObat.setValueAt(BahasaIsyarat.getSelectedItem().toString(),tbObat.getSelectedRow(),12);
            tbObat.setValueAt(CaraBelajar.getSelectedItem().toString(),tbObat.getSelectedRow(),13);
            tbObat.setValueAt(HambatanBelajar.getSelectedItem().toString(),tbObat.getSelectedRow(),14);
            tbObat.setValueAt(KeteranganHambatanBelajar.getText(),tbObat.getSelectedRow(),15);
            tbObat.setValueAt(KemampuanBelajar.getSelectedItem().toString(),tbObat.getSelectedRow(),16);
            tbObat.setValueAt(KeteranganKemampuanBelajar.getText(),tbObat.getSelectedRow(),17);
            tbObat.setValueAt(Pendidikan.getText(),tbObat.getSelectedRow(),18);
            tbObat.setValueAt(PenyakitnyaMerupakan.getSelectedItem().toString(),tbObat.getSelectedRow(),19);
            tbObat.setValueAt(KeteranganPenyakitnyaMerupakan.getText(),tbObat.getSelectedRow(),20);
            tbObat.setValueAt(KeputusanMemilihLayanan.getSelectedItem().toString(),tbObat.getSelectedRow(),21);
            tbObat.setValueAt(KeteranganKeputusanMemilihLayanan.getText(),tbObat.getSelectedRow(),22);
            tbObat.setValueAt(KeyakinanTerhadapHasil.getSelectedItem().toString(),tbObat.getSelectedRow(),23);
            tbObat.setValueAt(KeteranganKeyakinanTerhadapHasil.getText(),tbObat.getSelectedRow(),24);
            tbObat.setValueAt(AspekKeyakinan.getSelectedItem().toString(),tbObat.getSelectedRow(),25);
            tbObat.setValueAt(KeteranganAspekKeyakinan.getText(),tbObat.getSelectedRow(),26);
            tbObat.setValueAt(KesediaanInformasi.getSelectedItem().toString(),tbObat.getSelectedRow(),27);
            
            tbObat.setValueAt(Prognosa.getSelectedItem().toString(),tbObat.getSelectedRow(),28);
            tbObat.setValueAt(Hasil.getSelectedItem().toString(),tbObat.getSelectedRow(),29);
            tbObat.setValueAt(Tindakan.getSelectedItem().toString(),tbObat.getSelectedRow(),30);
            tbObat.setValueAt(Hari.getSelectedItem().toString(),tbObat.getSelectedRow(),31);
            tbObat.setValueAt(Komplikasi.getSelectedItem().toString(),tbObat.getSelectedRow(),32);
            tbObat.setValueAt(MedisLain.getText(),tbObat.getSelectedRow(),33);
            
            tbObat.setValueAt(NamaObat.getSelectedItem().toString(),tbObat.getSelectedRow(),34);
            tbObat.setValueAt(Aturan.getSelectedItem().toString(),tbObat.getSelectedRow(),35);
            tbObat.setValueAt(Jumlah.getSelectedItem().toString(),tbObat.getSelectedRow(),36);
            tbObat.setValueAt(Penyimpanan.getSelectedItem().toString(),tbObat.getSelectedRow(),37);
            tbObat.setValueAt(Efek.getSelectedItem().toString(),tbObat.getSelectedRow(),38);
            tbObat.setValueAt(Kontraindikasi.getSelectedItem().toString(),tbObat.getSelectedRow(),39);
            tbObat.setValueAt(Interaksi.getSelectedItem().toString(),tbObat.getSelectedRow(),40);
            tbObat.setValueAt(ObatLain.getText(),tbObat.getSelectedRow(),41);
            
            tbObat.setValueAt(Farmakologi.getSelectedItem().toString(),tbObat.getSelectedRow(),42);
            tbObat.setValueAt(Nonfarma.getSelectedItem().toString(),tbObat.getSelectedRow(),43);
            tbObat.setValueAt(NyeriLain.getText(),tbObat.getSelectedRow(),44);
            
            tbObat.setValueAt(Fisio.getSelectedItem().toString(),tbObat.getSelectedRow(),45);
            tbObat.setValueAt(RehabLain.getText(),tbObat.getSelectedRow(),46);
            
            tbObat.setValueAt(HakKewajiban.getSelectedItem().toString(),tbObat.getSelectedRow(),47);
            tbObat.setValueAt(Luka.getSelectedItem().toString(),tbObat.getSelectedRow(),48);
            tbObat.setValueAt(AlatMedis.getSelectedItem().toString(),tbObat.getSelectedRow(),49);
            tbObat.setValueAt(Bermain.getSelectedItem().toString(),tbObat.getSelectedRow(),50);
            tbObat.setValueAt(Penanganan.getSelectedItem().toString(),tbObat.getSelectedRow(),51);
            tbObat.setValueAt(Keamanan.getSelectedItem().toString(),tbObat.getSelectedRow(),52);
            tbObat.setValueAt(Alat.getSelectedItem().toString(),tbObat.getSelectedRow(),53);
            tbObat.setValueAt(CuciTangan.getSelectedItem().toString(),tbObat.getSelectedRow(),54);
            tbObat.setValueAt(KIA.getSelectedItem().toString(),tbObat.getSelectedRow(),55);
            tbObat.setValueAt(KeperawatanLain.getText(),tbObat.getSelectedRow(),56);
            
            tbObat.setValueAt(Bimbingan.getSelectedItem().toString(),tbObat.getSelectedRow(),57);
            tbObat.setValueAt(Konseling.getSelectedItem().toString(),tbObat.getSelectedRow(),58);
            tbObat.setValueAt(RohaniLain.getText(),tbObat.getSelectedRow(),59);
            
            tbObat.setValueAt(Diet.getSelectedItem().toString(),tbObat.getSelectedRow(),60);
            tbObat.setValueAt(DietLain.getText(),tbObat.getSelectedRow(),61);
            
            tbObat.setValueAt(Diskusi.getSelectedItem().toString(),tbObat.getSelectedRow(),62);
            tbObat.setValueAt(Demonstrasi.getSelectedItem().toString(),tbObat.getSelectedRow(),63);
            tbObat.setValueAt(Praktek.getSelectedItem().toString(),tbObat.getSelectedRow(),64);
            tbObat.setValueAt(Observasi.getSelectedItem().toString(),tbObat.getSelectedRow(),65);
            tbObat.setValueAt(Ceramah.getSelectedItem().toString(),tbObat.getSelectedRow(),66);
            tbObat.setValueAt(Media.getSelectedItem().toString(),tbObat.getSelectedRow(),67);
            tbObat.setValueAt(Waktu.getText(),tbObat.getSelectedRow(),68);
            
            tbObat.setValueAt(NamaPJ.getText(),tbObat.getSelectedRow(),69);
            tbObat.setValueAt(UmurPJ.getText(),tbObat.getSelectedRow(),70);
            tbObat.setValueAt(NoKTP.getText(),tbObat.getSelectedRow(),71);
            tbObat.setValueAt(JKPJ.getSelectedItem().toString().substring(0,1),tbObat.getSelectedRow(),72);
            tbObat.setValueAt(NoTelp.getText(),tbObat.getSelectedRow(),73);
            tbObat.setValueAt(BertindakAtas.getSelectedItem().toString(),tbObat.getSelectedRow(),74);
            
            tbObat.setValueAt(KdPetugas.getText(),tbObat.getSelectedRow(),75);
            tbObat.setValueAt(NmPetugas.getText(),tbObat.getSelectedRow(),76);
            
            emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from edukasi_pasien_keluarga_rj where no_rawat=?",1,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void simpan() {
        if (Sequel.menyimpantf("edukasi_pasien_keluarga_rj","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","Data", 70, new String[]{
            TNoRw.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            KdPetugas.getText(),Bicara.getSelectedItem().toString(),KeteranganBicara.getText(),KeteranganBahasa.getText(),Penerjemah.getSelectedItem().toString(),
            KeteranganPenerjemah.getText(),BahasaIsyarat.getSelectedItem().toString(),CaraBelajar.getSelectedItem().toString(),HambatanBelajar.getSelectedItem().toString(),
            KeteranganHambatanBelajar.getText(),KemampuanBelajar.getSelectedItem().toString(),KeteranganKemampuanBelajar.getText(),
            PenyakitnyaMerupakan.getSelectedItem().toString(),KeteranganPenyakitnyaMerupakan.getText(),KeputusanMemilihLayanan.getSelectedItem().toString(),
            KeteranganKeputusanMemilihLayanan.getText(),KeyakinanTerhadapHasil.getSelectedItem().toString(),KeteranganKeyakinanTerhadapHasil.getText(),
            AspekKeyakinan.getSelectedItem().toString(),KeteranganAspekKeyakinan.getText(),KesediaanInformasi.getSelectedItem().toString(),
            Prognosa.getSelectedItem().toString(),Hasil.getSelectedItem().toString(),Tindakan.getSelectedItem().toString(),Hari.getSelectedItem().toString(),
            Komplikasi.getSelectedItem().toString(),MedisLain.getText(),
            NamaObat.getSelectedItem().toString(),Aturan.getSelectedItem().toString(),Jumlah.getSelectedItem().toString(),Penyimpanan.getSelectedItem().toString(),
            Efek.getSelectedItem().toString(),Kontraindikasi.getSelectedItem().toString(),Interaksi.getSelectedItem().toString(),ObatLain.getText(),
            Farmakologi.getSelectedItem().toString(),Nonfarma.getSelectedItem().toString(),NyeriLain.getText(),
            Fisio.getSelectedItem().toString(),RehabLain.getText(),
            HakKewajiban.getSelectedItem().toString(),Luka.getSelectedItem().toString(),AlatMedis.getSelectedItem().toString(),Bermain.getSelectedItem().toString(),
            Penanganan.getSelectedItem().toString(),Keamanan.getSelectedItem().toString(),Alat.getSelectedItem().toString(),CuciTangan.getSelectedItem().toString(),
            KeperawatanLain.getText(),
            Bimbingan.getSelectedItem().toString(),Konseling.getSelectedItem().toString(),RohaniLain.getText(),
            Diet.getSelectedItem().toString(),DietLain.getText(),
            Diskusi.getSelectedItem().toString(),Demonstrasi.getSelectedItem().toString(),Praktek.getSelectedItem().toString(),Observasi.getSelectedItem().toString(),
            Waktu.getText(),
            NamaPJ.getText(),UmurPJ.getText(),NoKTP.getText(),
            JKPJ.getSelectedItem().toString().substring(0,1),NoTelp.getText(),BertindakAtas.getSelectedItem().toString(),KIA.getSelectedItem().toString(),Media.getSelectedItem().toString(),Ceramah.getSelectedItem().toString() 
        })==true){
            tabMode.addRow(new String[]{
                TNoRw.getText(),TNoRM.getText(),TPasien.getText(),TglLahir.getText(),JK.getText().substring(0,1),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                Bicara.getSelectedItem().toString(),KeteranganBicara.getText(),Bahasa.getText(),KeteranganBahasa.getText(),Penerjemah.getSelectedItem().toString(),KeteranganPenerjemah.getText(),BahasaIsyarat.getSelectedItem().toString(),
                CaraBelajar.getSelectedItem().toString(),HambatanBelajar.getSelectedItem().toString(),KeteranganHambatanBelajar.getText(),KemampuanBelajar.getSelectedItem().toString(),KeteranganKemampuanBelajar.getText(),
                Pendidikan.getText(),PenyakitnyaMerupakan.getSelectedItem().toString(),KeteranganPenyakitnyaMerupakan.getText(),KeputusanMemilihLayanan.getSelectedItem().toString(),KeteranganKeputusanMemilihLayanan.getText(),
                KeyakinanTerhadapHasil.getSelectedItem().toString(),KeteranganKeyakinanTerhadapHasil.getText(),AspekKeyakinan.getSelectedItem().toString(),KeteranganAspekKeyakinan.getText(),KesediaanInformasi.getSelectedItem().toString(),
                Prognosa.getSelectedItem().toString(),Hasil.getSelectedItem().toString(),Tindakan.getSelectedItem().toString(),Hari.getSelectedItem().toString(),
                Komplikasi.getSelectedItem().toString(),MedisLain.getText(),
                NamaObat.getSelectedItem().toString(),Aturan.getSelectedItem().toString(),Jumlah.getSelectedItem().toString(),Penyimpanan.getSelectedItem().toString(),
                Efek.getSelectedItem().toString(),Kontraindikasi.getSelectedItem().toString(),Interaksi.getSelectedItem().toString(),ObatLain.getText(),
                Farmakologi.getSelectedItem().toString(),Nonfarma.getSelectedItem().toString(),NyeriLain.getText(),
                Fisio.getSelectedItem().toString(),RehabLain.getText(),
                HakKewajiban.getSelectedItem().toString(),Luka.getSelectedItem().toString(),AlatMedis.getSelectedItem().toString(),Bermain.getSelectedItem().toString(),
                Penanganan.getSelectedItem().toString(),Keamanan.getSelectedItem().toString(),Alat.getSelectedItem().toString(),CuciTangan.getSelectedItem().toString(),
                KIA.getSelectedItem().toString(),KeperawatanLain.getText(),
                Bimbingan.getSelectedItem().toString(),Konseling.getSelectedItem().toString(),RohaniLain.getText(),
                Diet.getSelectedItem().toString(),DietLain.getText(),
                Diskusi.getSelectedItem().toString(),Demonstrasi.getSelectedItem().toString(),Praktek.getSelectedItem().toString(),Observasi.getSelectedItem().toString(),Ceramah.getSelectedItem().toString(),
                Media.getSelectedItem().toString(),Waktu.getText(),
                NamaPJ.getText(),UmurPJ.getText(),NoKTP.getText(),
                JKPJ.getSelectedItem().toString().substring(0,1),NoTelp.getText(),BertindakAtas.getSelectedItem().toString(),
                KdPetugas.getText(),NmPetugas.getText()
            });
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        } 
    }
    
    public void cekDanUpdateMetodeEdukasi(String noRawat) {
        if (noRawat == null || noRawat.isEmpty()) {
            System.out.println("No Rawat kosong, update dibatalkan.");
            return;
        }

        System.out.println("Memulai cekDanUpdateMetodeEdukasi untuk No Rawat: " + noRawat);

        // Default nilai jika tidak ditemukan
        String ceramah = "-";
        String diskusi = "-";
        String demonstrasi = "-";
        String praktek = "-";
        String observasi = "-";
        String mediaTerbanyak = "-";
        int totalWaktu = 0;

        // Query untuk mendapatkan metode edukasi, lama edukasi, dan media
        String metodeQuery = "SELECT metode_edukasi, lama_edukasi, media FROM pelaksanaan_informasi_edukasi WHERE no_rawat=?";

        try (PreparedStatement ps = koneksi.prepareStatement(metodeQuery)) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                // HashMap untuk menghitung media terbanyak
                Map<String, Integer> mediaCounter = new HashMap<>();

                while (rs.next()) {
                    String metode = rs.getString("metode_edukasi");
                    int lamaEdukasi = rs.getInt("lama_edukasi");
                    String media = rs.getString("media");

                    System.out.println("Metode: " + metode + ", Lama Edukasi: " + lamaEdukasi + ", Media: " + media);

                    if (metode != null) {
                        if (metode.toLowerCase().contains("ceramah")) ceramah = "Ya";
                        if (metode.toLowerCase().contains("diskusi")) diskusi = "Ya";
                        if (metode.toLowerCase().contains("demonstrasi")) demonstrasi = "Ya";
                        if (metode.toLowerCase().contains("praktek")) praktek = "Ya";
                        if (metode.toLowerCase().contains("observasi")) observasi = "Ya";
                    }

                    // Menjumlahkan total waktu edukasi
                    totalWaktu += lamaEdukasi;

                    // Menghitung jumlah kemunculan media edukasi
                    if (media != null) {
                        mediaCounter.put(media, mediaCounter.getOrDefault(media, 0) + 1);
                    }
                }

                // Menentukan media yang paling sering muncul
                mediaTerbanyak = mediaCounter.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("-");

                System.out.println("Total Waktu Edukasi: " + totalWaktu);
                System.out.println("Media Terbanyak: " + mediaTerbanyak);
            }
        } catch (Exception e) {
            System.out.println("Error saat mengambil data metode edukasi: " + e);
        }

        // Query UPDATE ke tabel edukasi_pasien_keluarga_rj
        String updateQuery = "UPDATE edukasi_pasien_keluarga_rj SET ceramah=?, diskusi=?, demonstrasi=?, praktek=?, observasi=?, media=?, waktu=? WHERE no_rawat=?";

        try (PreparedStatement ps = koneksi.prepareStatement(updateQuery)) {
            ps.setString(1, ceramah);
            ps.setString(2, diskusi);
            ps.setString(3, demonstrasi);
            ps.setString(4, praktek);
            ps.setString(5, observasi);
            ps.setString(6, mediaTerbanyak);
            ps.setInt(7, totalWaktu);
            ps.setString(8, noRawat);

            int rowsUpdated = ps.executeUpdate();
            System.out.println("Update sukses untuk No Rawat: " + noRawat + ", Baris diperbarui: " + rowsUpdated);
        } catch (Exception e) {
            System.out.println("Error saat update edukasi: " + e);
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
        if (timerJam != null) {
            timerJam.stop();
        }
        executor.shutdownNow();
        super.dispose();
    }
    
    @Override
    public void addNotify() {
        super.addNotify();
        if (timerJam != null && !timerJam.isRunning()) {
            timerJam.start();
        }
    }
}
