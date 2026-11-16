package rekammedis;

import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPetugas;
import kepegawaian.DlgCariDokter;
import bridging.InacbgCariIDRG;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import widget.TextBox;
import java.util.Map;
import java.util.HashMap;
import javax.swing.WindowConstants;


/**
 *
 * @author dosen
 */
public class DlgDataSjp extends javax.swing.JDialog {

    private final DefaultTableModel tabMode;
    private Connection koneksi = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;
    //private String alarm = "", nol_detik, detik, sql = "", mode = "";
    //private boolean aktif = false;
    private String finger="";
    private DlgCariPetugas petugas;
    private DlgCariDokter dokter;    
    private StringBuilder htmlContent;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /**
     * Creates new form DlgPemberianInfus
     *
     * @param parent
     * @param modal
     */
    public DlgDataSjp(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setSize(1024, 674);
        setLocationRelativeTo(null); // Ini otomatis di tengah layar

        tabMode = new DefaultTableModel(null, new Object[]{
        "No.Rawat", "No.RM", "Nama Pasien", "Tanggal Lahir", "Tanggal Input",
        "Kode Dokter","Dokter Penanggung Jawab","NIP","Petugas",
        "Penyebab", "PA", "Jenis Operasi",
        "Diagnosa Utama","Deskripsi DX Utama","ICD10 Utama",
        "Diagnosa Sekunder 1","Deskripsi DX S1","ICD10 Sek 1",
        "Diagnosa Sekunder 2","Deskripsi DX S2","ICD10 Sek 2",
        "Diagnosa Sekunder 3","Deskripsi DX S3","ICD10 Sek 3",
        "Diagnosa Sekunder 4","Deskripsi DX S4","ICD10 Sek 4",
        "Diagnosa Sekunder 5","Deskripsi DX S5","ICD10 Sek 5",
        "Diagnosa Sekunder 6","Deskripsi DX S6","ICD10 Sek 6",
        "Diagnosa Sekunder 7","Deskripsi DX S7","ICD10 Sek 7",
        "Diagnosa Sekunder 8","Deskripsi DX S8","ICD10 Sek 8",
        "Diagnosa Sekunder 9","Deskripsi DX S9","ICD10 Sek 9",
        "Diagnosa Sekunder 10","Deskripsi DX S10","ICD10 Sek 10",
        "Prosedur Utama","Deskripsi PR Utama","ICD9 Utama",
        "Prosedur Sekunder 1","Deskripsi PR S1","ICD9 Sek1",
        "Prosedur Sekunder 2","Deskripsi PR S2","ICD9 Sek2",
        "Prosedur Sekunder 3","Deskripsi PR S3","ICD9 Sek3",
        "Prosedur Sekunder 4","Deskripsi PR S4","ICD9 Sek4",
        "Prosedur Sekunder 5","Deskripsi PR S5","ICD9 Sek5",
        "Prosedur Sekunder 6","Deskripsi PR S6","ICD9 Sek6",
        "Prosedur Sekunder 7","Deskripsi PR S7","ICD9 Sek7",
        "Prosedur Sekunder 8","Deskripsi PR S8","ICD9 Sek8",
        "Prosedur Sekunder 9","Deskripsi PR S9","ICD9 Sek9",
        "Prosedur Sekunder 10","Deskripsi PR S10","ICD9 Sek10",
        "Prosedur Sekunder 11","Deskripsi PR S11","ICD9 Sek11",
        "Prosedur Sekunder 12","Deskripsi PR S12","ICD9 Sek12",
        "Prosedur Sekunder 13","Deskripsi PR S13","ICD9 Sek13",
        "Prosedur Sekunder 14","Deskripsi PR S14","ICD9 Sek14",
        "Prosedur Sekunder 15","Deskripsi PR S15","ICD9 Sek15",
        "Prosedur Sekunder 16","Deskripsi PR S16","ICD9 Sek16",
        "Prosedur Sekunder 17","Deskripsi PR S17","ICD9 Sek17",
        "Prosedur Sekunder 18","Deskripsi PR S18","ICD9 Sek18",
        "Prosedur Sekunder 19","Deskripsi PR S19","ICD9 Sek19",
        "Prosedur Sekunder 20","Deskripsi PR S20","ICD9 Sek20"
    }) {
        @Override
        public boolean isCellEditable(int rowIndex, int colIndex) {
            return false;
        }
    };
    tbObat.setModel(tabMode);

    tbObat.setPreferredScrollableViewportSize(new Dimension(500, 500));
    tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

    for (i = 0; i < 108; i++) {
        TableColumn column = tbObat.getColumnModel().getColumn(i);
        if(i==0){
            column.setPreferredWidth(110); // No.Rawat
        }else if(i==1){
            column.setPreferredWidth(70); // No.RM
        }else if(i==2){
            column.setPreferredWidth(180); // Nama Pasien
        }else if(i==3){
            column.setPreferredWidth(90); // Tanggal Lahir
        }else if(i==4){
            column.setPreferredWidth(110); // Tanggal Input
        }else if(i==5){
            column.setPreferredWidth(80); // Kode Dokter
        }else if(i==6){
            column.setPreferredWidth(180); // Dokter Penanggung Jawab
        }else if(i==7){
            column.setPreferredWidth(130); // NIP
        }else if(i==8){
            column.setPreferredWidth(150); // Petugas
        }else if(i==9){
            column.setPreferredWidth(100); // Penyebab
        }else if(i==10){
            column.setPreferredWidth(50); // PA
        }else if(i==11){
            column.setPreferredWidth(100); // Jenis Operasi
        }else if(i==12){
            column.setPreferredWidth(90); // Diagnosa Utama
        }else if(i==13){
            column.setPreferredWidth(200); // Deskripsi DX Utama
        }else if(i==14){
            column.setPreferredWidth(80); // ICD10 Utama
        }else if(i==15){
            column.setPreferredWidth(90); // Diagnosa Sekunder 1
        }else if(i==16){
            column.setPreferredWidth(200); // Deskripsi DX S1
        }else if(i==17){
            column.setPreferredWidth(80); // ICD10 Sek 1
        }else if(i==18){
            column.setPreferredWidth(90); // Diagnosa Sekunder 2
        }else if(i==19){
            column.setPreferredWidth(200); // Deskripsi DX S2
        }else if(i==20){
            column.setPreferredWidth(80); // ICD10 Sek 2
        }else if(i==21){
            column.setPreferredWidth(90); // Diagnosa Sekunder 3
        }else if(i==22){
            column.setPreferredWidth(200); // Deskripsi DX S3
        }else if(i==23){
            column.setPreferredWidth(80); // ICD10 Sek 3
        }else if(i==24){
            column.setPreferredWidth(90); // Diagnosa Sekunder 4
        }else if(i==25){
            column.setPreferredWidth(200); // Deskripsi DX S4
        }else if(i==26){
            column.setPreferredWidth(80); // ICD10 Sek 4
        }else if(i==27){
            column.setPreferredWidth(90); // Diagnosa Sekunder 5
        }else if(i==28){
            column.setPreferredWidth(200); // Deskripsi DX S5
        }else if(i==29){
            column.setPreferredWidth(80); // ICD10 Sek 5
        }else if(i==30){
            column.setPreferredWidth(90); // Diagnosa Sekunder 6
        }else if(i==31){
            column.setPreferredWidth(200); // Deskripsi DX S6
        }else if(i==32){
            column.setPreferredWidth(80); // ICD10 Sek 6
        }else if(i==33){
            column.setPreferredWidth(90); // Diagnosa Sekunder 7
        }else if(i==34){
            column.setPreferredWidth(200); // Deskripsi DX S7
        }else if(i==35){
            column.setPreferredWidth(80); // ICD10 Sek 7
        }else if(i==36){
            column.setPreferredWidth(90); // Diagnosa Sekunder 8
        }else if(i==37){
            column.setPreferredWidth(200); // Deskripsi DX S8
        }else if(i==38){
            column.setPreferredWidth(80); // ICD10 Sek 8
        }else if(i==39){
            column.setPreferredWidth(90); // Diagnosa Sekunder 9
        }else if(i==40){
            column.setPreferredWidth(200); // Deskripsi DX S9
        }else if(i==41){
            column.setPreferredWidth(80); // ICD10 Sek 9
        }else if(i==42){
            column.setPreferredWidth(90); // Diagnosa Sekunder 10
        }else if(i==43){
            column.setPreferredWidth(200); // Deskripsi DX S10
        }else if(i==44){
            column.setPreferredWidth(80); // ICD10 Sek 10
        }else if(i==45){
            column.setPreferredWidth(90); // Prosedur Utama
        }else if(i==46){
            column.setPreferredWidth(200); // Deskripsi PR Utama
        }else if(i==47){
            column.setPreferredWidth(80); // ICD9 Utama
        }else if(i==48){
            column.setPreferredWidth(90); // Prosedur Sekunder 1
        }else if(i==49){
            column.setPreferredWidth(200); // Deskripsi PR S1
        }else if(i==50){
            column.setPreferredWidth(80); // ICD9 Sek1
        }else if(i==51){
            column.setPreferredWidth(90); // Prosedur Sekunder 2
        }else if(i==52){
            column.setPreferredWidth(200); // Deskripsi PR S2
        }else if(i==53){
            column.setPreferredWidth(80); // ICD9 Sek2
        }else if(i==54){
            column.setPreferredWidth(90); // Prosedur Sekunder 3
        }else if(i==55){
            column.setPreferredWidth(200); // Deskripsi PR S3
        }else if(i==56){
            column.setPreferredWidth(80); // ICD9 Sek3
        }else if(i==57){
            column.setPreferredWidth(90); // Prosedur Sekunder 4
        }else if(i==58){
            column.setPreferredWidth(200); // Deskripsi PR S4
        }else if(i==59){
            column.setPreferredWidth(80); // ICD9 Sek4
        }else if(i==60){
            column.setPreferredWidth(90); // Prosedur Sekunder 5
        }else if(i==61){
            column.setPreferredWidth(200); // Deskripsi PR S5
        }else if(i==62){
            column.setPreferredWidth(80); // ICD9 Sek5
        }else if(i==63){
            column.setPreferredWidth(90); // Prosedur Sekunder 6
        }else if(i==64){
            column.setPreferredWidth(200); // Deskripsi PR S6
        }else if(i==65){
            column.setPreferredWidth(80); // ICD9 Sek6
        }else if(i==66){
            column.setPreferredWidth(90); // Prosedur Sekunder 7
        }else if(i==67){
            column.setPreferredWidth(200); // Deskripsi PR S7
        }else if(i==68){
            column.setPreferredWidth(80); // ICD9 Sek7
        }else if(i==69){
            column.setPreferredWidth(90); // Prosedur Sekunder 8
        }else if(i==70){
            column.setPreferredWidth(200); // Deskripsi PR S8
        }else if(i==71){
            column.setPreferredWidth(80); // ICD9 Sek8
        }else if(i==72){
            column.setPreferredWidth(90); // Prosedur Sekunder 9
        }else if(i==73){
            column.setPreferredWidth(200); // Deskripsi PR S9
        }else if(i==74){
            column.setPreferredWidth(80); // ICD9 Sek9
        }else if(i==75){
            column.setPreferredWidth(90); // Prosedur Sekunder 10
        }else if(i==76){
            column.setPreferredWidth(200); // Deskripsi PR S10
        }else if(i==77){
            column.setPreferredWidth(80); // ICD9 Sek10
        }else if(i==78){
            column.setPreferredWidth(90); // Prosedur Sekunder 11
        }else if(i==79){
            column.setPreferredWidth(200); // Deskripsi PR S11
        }else if(i==80){
            column.setPreferredWidth(80); // ICD9 Sek11
        }else if(i==81){
            column.setPreferredWidth(90); // Prosedur Sekunder 12
        }else if(i==82){
            column.setPreferredWidth(200); // Deskripsi PR S12
        }else if(i==83){
            column.setPreferredWidth(80); // ICD9 Sek12
        }else if(i==84){
            column.setPreferredWidth(90); // Prosedur Sekunder 13
        }else if(i==85){
            column.setPreferredWidth(200); // Deskripsi PR S13
        }else if(i==86){
            column.setPreferredWidth(80); // ICD9 Sek13
        }else if(i==87){
            column.setPreferredWidth(90); // Prosedur Sekunder 14
        }else if(i==88){
            column.setPreferredWidth(200); // Deskripsi PR S14
        }else if(i==89){
            column.setPreferredWidth(80); // ICD9 Sek14
        }else if(i==90){
            column.setPreferredWidth(90); // Prosedur Sekunder 15
        }else if(i==91){
            column.setPreferredWidth(200); // Deskripsi PR S15
        }else if(i==92){
            column.setPreferredWidth(80); // ICD9 Sek15
        }else if(i==93){
            column.setPreferredWidth(90); // Prosedur Sekunder 16
        }else if(i==94){
            column.setPreferredWidth(200); // Deskripsi PR S16
        }else if(i==95){
            column.setPreferredWidth(80); // ICD9 Sek16
        }else if(i==96){
            column.setPreferredWidth(90); // Prosedur Sekunder 17
        }else if(i==97){
            column.setPreferredWidth(200); // Deskripsi PR S17
        }else if(i==98){
            column.setPreferredWidth(80); // ICD9 Sek17
        }else if(i==99){
            column.setPreferredWidth(90); // Prosedur Sekunder 18
        }else if(i==100){
            column.setPreferredWidth(200); // Deskripsi PR S18
        }else if(i==101){
            column.setPreferredWidth(80); // ICD9 Sek18
        }else if(i==102){
            column.setPreferredWidth(90); // Prosedur Sekunder 19
        }else if(i==103){
            column.setPreferredWidth(200); // Deskripsi PR S19
        }else if(i==104){
            column.setPreferredWidth(80); // ICD9 Sek19
        }else if(i==105){
            column.setPreferredWidth(90); // Prosedur Sekunder 20
        }else if(i==106){
            column.setPreferredWidth(200); // Deskripsi PR S20
        }else if(i==107){
            column.setPreferredWidth(80); // ICD9 Sek20
        }
    }
    
    tbObat.setDefaultRenderer(Object.class, new WarnaTable());

    NoRw.setDocument(new batasInput((byte) 17).getKata(NoRw));
    TCari.setDocument(new batasInput(100).getKata(TCari));
    
        ChkInput.setSelected(false);
        isForm();
        jam();
}
        

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        LoadHTML = new widget.editorpane();
        TanggalRegistrasi = new widget.TextBox();
        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnSJPRajal = new javax.swing.JMenuItem();
        MnSJPRanap = new javax.swing.JMenuItem();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnKeluar = new widget.Button();
        panelCari = new widget.panelisi();
        DTPCari1 = new widget.Tanggal();
        jLabel25 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        PanelInput = new javax.swing.JPanel();
        ChkInput = new widget.CekBox();
        scrollInput = new widget.ScrollPane();
        FormInput = new widget.PanelBiasa();
        NoRw = new widget.TextBox();
        NmPasien = new widget.TextBox();
        NoRM = new widget.TextBox();
        jLabel5 = new widget.Label();
        btnProsedurS2 = new widget.Button();
        label10 = new widget.Label();
        jLabel18 = new widget.Label();
        KdDokter = new widget.TextBox();
        NmDokter = new widget.TextBox();
        BtnDokter = new widget.Button();
        jLabel16 = new widget.Label();
        Tanggal = new widget.Tanggal();
        Jam = new widget.ComboBox();
        Menit = new widget.ComboBox();
        Detik = new widget.ComboBox();
        ChkKejadian = new widget.CekBox();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        label11 = new widget.Label();
        label12 = new widget.Label();
        ProsedurSekunder1 = new widget.TextBox();
        jLabel33 = new widget.Label();
        KodeProsedurSekunder1 = new widget.TextBox();
        jLabel34 = new widget.Label();
        ProsedurSekunder2 = new widget.TextBox();
        KodeProsedurSekunder2 = new widget.TextBox();
        KodeProsedurSekunder3 = new widget.TextBox();
        ProsedurSekunder3 = new widget.TextBox();
        jLabel35 = new widget.Label();
        ProsedurSekunder4 = new widget.TextBox();
        jLabel43 = new widget.Label();
        KodeProsedurSekunder4 = new widget.TextBox();
        jLabel44 = new widget.Label();
        ProsedurSekunder5 = new widget.TextBox();
        KodeProsedurSekunder5 = new widget.TextBox();
        KodeProsedurSekunder6 = new widget.TextBox();
        ProsedurSekunder6 = new widget.TextBox();
        jLabel45 = new widget.Label();
        ProsedurSekunder7 = new widget.TextBox();
        jLabel46 = new widget.Label();
        KodeProsedurSekunder7 = new widget.TextBox();
        jLabel47 = new widget.Label();
        ProsedurSekunder8 = new widget.TextBox();
        KodeProsedurSekunder8 = new widget.TextBox();
        KodeProsedurSekunder9 = new widget.TextBox();
        ProsedurSekunder9 = new widget.TextBox();
        jLabel48 = new widget.Label();
        ProsedurSekunder10 = new widget.TextBox();
        jLabel49 = new widget.Label();
        KodeProsedurSekunder10 = new widget.TextBox();
        jLabel50 = new widget.Label();
        ProsedurSekunder11 = new widget.TextBox();
        KodeProsedurSekunder11 = new widget.TextBox();
        KodeProsedurSekunder12 = new widget.TextBox();
        ProsedurSekunder12 = new widget.TextBox();
        jLabel51 = new widget.Label();
        ProsedurSekunder13 = new widget.TextBox();
        jLabel52 = new widget.Label();
        KodeProsedurSekunder13 = new widget.TextBox();
        jLabel53 = new widget.Label();
        ProsedurSekunder14 = new widget.TextBox();
        KodeProsedurSekunder14 = new widget.TextBox();
        KodeProsedurSekunder15 = new widget.TextBox();
        ProsedurSekunder15 = new widget.TextBox();
        jLabel54 = new widget.Label();
        jLabel26 = new widget.Label();
        DiagnosaSekunder2 = new widget.TextBox();
        jLabel27 = new widget.Label();
        DiagnosaUtama = new widget.TextBox();
        jLabel28 = new widget.Label();
        DiagnosaSekunder3 = new widget.TextBox();
        jLabel29 = new widget.Label();
        DiagnosaSekunder4 = new widget.TextBox();
        jLabel30 = new widget.Label();
        DiagnosaSekunder1 = new widget.TextBox();
        KodeDiagnosaUtama = new widget.TextBox();
        KodeDiagnosaSekunder1 = new widget.TextBox();
        KodeDiagnosaSekunder2 = new widget.TextBox();
        KodeDiagnosaSekunder3 = new widget.TextBox();
        KodeDiagnosaSekunder4 = new widget.TextBox();
        jLabel32 = new widget.Label();
        ProsedurUtama = new widget.TextBox();
        KodeProsedurUtama = new widget.TextBox();
        label13 = new widget.Label();
        label14 = new widget.Label();
        label15 = new widget.Label();
        PA = new widget.TextBox();
        Penyebab = new widget.TextBox();
        JenisOperasi = new widget.ComboBox();
        jLabel19 = new widget.Label();
        NIP = new widget.TextBox();
        NamaPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        Diagnosa = new widget.TextBox();
        DiagnosaS1 = new widget.TextBox();
        DiagnosaS2 = new widget.TextBox();
        DiagnosaS3 = new widget.TextBox();
        DiagnosaS4 = new widget.TextBox();
        Prosedur = new widget.TextBox();
        ProsedurS1 = new widget.TextBox();
        ProsedurS2 = new widget.TextBox();
        btnDiagnosaUtama = new widget.Button();
        btnDiagnosaSekunder1 = new widget.Button();
        btnDiagnosaSekunder2 = new widget.Button();
        btnDiagnosaSekunder3 = new widget.Button();
        btnDiagnosaSekunder4 = new widget.Button();
        btnProsedurUtama = new widget.Button();
        btnProsedurS1 = new widget.Button();
        btnProsedurS3 = new widget.Button();
        jLabel36 = new widget.Label();
        ProsedurSekunder21 = new widget.TextBox();
        ProsedurSekunder22 = new widget.TextBox();
        ProsedurS3 = new widget.TextBox();
        btnProsedurS4 = new widget.Button();
        ProsedurS4 = new widget.TextBox();
        ProsedurS5 = new widget.TextBox();
        btnProsedurS5 = new widget.Button();
        ProsedurS6 = new widget.TextBox();
        btnProsedurS6 = new widget.Button();
        ProsedurS7 = new widget.TextBox();
        btnProsedurS7 = new widget.Button();
        ProsedurS8 = new widget.TextBox();
        ProsedurS9 = new widget.TextBox();
        ProsedurS10 = new widget.TextBox();
        ProsedurS11 = new widget.TextBox();
        ProsedurS12 = new widget.TextBox();
        ProsedurS13 = new widget.TextBox();
        ProsedurS14 = new widget.TextBox();
        ProsedurS15 = new widget.TextBox();
        btnProsedurS8 = new widget.Button();
        btnProsedurS9 = new widget.Button();
        btnProsedurS10 = new widget.Button();
        btnProsedurS11 = new widget.Button();
        btnProsedurS12 = new widget.Button();
        btnProsedurS13 = new widget.Button();
        btnProsedurS14 = new widget.Button();
        btnProsedurS15 = new widget.Button();
        jLabel55 = new widget.Label();
        ProsedurSekunder16 = new widget.TextBox();
        KodeProsedurSekunder16 = new widget.TextBox();
        KodeProsedurSekunder17 = new widget.TextBox();
        ProsedurSekunder17 = new widget.TextBox();
        jLabel56 = new widget.Label();
        ProsedurSekunder18 = new widget.TextBox();
        jLabel57 = new widget.Label();
        KodeProsedurSekunder18 = new widget.TextBox();
        jLabel58 = new widget.Label();
        ProsedurSekunder19 = new widget.TextBox();
        KodeProsedurSekunder20 = new widget.TextBox();
        ProsedurSekunder20 = new widget.TextBox();
        jLabel59 = new widget.Label();
        ProsedurS16 = new widget.TextBox();
        ProsedurS17 = new widget.TextBox();
        ProsedurS18 = new widget.TextBox();
        ProsedurS19 = new widget.TextBox();
        ProsedurS20 = new widget.TextBox();
        btnProsedurS16 = new widget.Button();
        btnProsedurS17 = new widget.Button();
        btnProsedurS18 = new widget.Button();
        btnProsedurS19 = new widget.Button();
        btnProsedurS20 = new widget.Button();
        KodeProsedurSekunder19 = new widget.TextBox();
        jLabel31 = new widget.Label();
        DiagnosaSekunder5 = new widget.TextBox();
        jLabel37 = new widget.Label();
        DiagnosaSekunder6 = new widget.TextBox();
        jLabel38 = new widget.Label();
        DiagnosaSekunder7 = new widget.TextBox();
        jLabel39 = new widget.Label();
        DiagnosaSekunder8 = new widget.TextBox();
        KodeDiagnosaSekunder5 = new widget.TextBox();
        KodeDiagnosaSekunder6 = new widget.TextBox();
        KodeDiagnosaSekunder7 = new widget.TextBox();
        KodeDiagnosaSekunder8 = new widget.TextBox();
        DiagnosaS5 = new widget.TextBox();
        DiagnosaS6 = new widget.TextBox();
        DiagnosaS7 = new widget.TextBox();
        DiagnosaS8 = new widget.TextBox();
        btnDiagnosaSekunder5 = new widget.Button();
        btnDiagnosaSekunder6 = new widget.Button();
        btnDiagnosaSekunder7 = new widget.Button();
        btnDiagnosaSekunder8 = new widget.Button();
        jLabel40 = new widget.Label();
        jLabel41 = new widget.Label();
        DiagnosaSekunder9 = new widget.TextBox();
        DiagnosaSekunder10 = new widget.TextBox();
        KodeDiagnosaSekunder9 = new widget.TextBox();
        KodeDiagnosaSekunder10 = new widget.TextBox();
        DiagnosaS9 = new widget.TextBox();
        DiagnosaS10 = new widget.TextBox();
        btnDiagnosaSekunder9 = new widget.Button();
        btnDiagnosaSekunder10 = new widget.Button();

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

        TanggalRegistrasi.setHighlighter(null);
        TanggalRegistrasi.setName("TanggalRegistrasi"); // NOI18N

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnSJPRajal.setBackground(new java.awt.Color(255, 255, 254));
        MnSJPRajal.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnSJPRajal.setForeground(new java.awt.Color(50, 50, 50));
        MnSJPRajal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnSJPRajal.setText("Formulir SJP BPJS Rajal");
        MnSJPRajal.setName("MnSJPRajal"); // NOI18N
        MnSJPRajal.setPreferredSize(new java.awt.Dimension(230, 26));
        MnSJPRajal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnSJPRajalActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnSJPRajal);

        MnSJPRanap.setBackground(new java.awt.Color(255, 255, 254));
        MnSJPRanap.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnSJPRanap.setForeground(new java.awt.Color(50, 50, 50));
        MnSJPRanap.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnSJPRanap.setText("Formulir SJP BPJS Ranap");
        MnSJPRanap.setName("MnSJPRanap"); // NOI18N
        MnSJPRanap.setPreferredSize(new java.awt.Dimension(230, 26));
        MnSJPRanap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnSJPRanapActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnSJPRanap);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Surat Jaminan Pelayanan BPJS ]::", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 14), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setMinimumSize(new java.awt.Dimension(521, 179));
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setPreferredSize(new java.awt.Dimension(462, 623));
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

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
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 88));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(55, 55));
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
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.PAGE_END);

        panelCari.setName("panelCari"); // NOI18N
        panelCari.setPreferredSize(new java.awt.Dimension(44, 43));
        panelCari.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 2, 9));

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-04-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        panelCari.add(DTPCari1);

        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel25.setText("s.d");
        jLabel25.setName("jLabel25"); // NOI18N
        jLabel25.setPreferredSize(new java.awt.Dimension(30, 23));
        panelCari.add(jLabel25);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-04-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelCari.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(68, 23));
        panelCari.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(370, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelCari.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('2');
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
        panelCari.add(BtnCari);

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
        panelCari.add(BtnAll);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(60, 23));
        panelCari.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelCari.add(LCount);

        jPanel3.add(panelCari, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        PanelInput.setMinimumSize(new java.awt.Dimension(86, 24));
        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 190));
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
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 350));

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(150, 2125));
        FormInput.setLayout(null);

        NoRw.setEditable(false);
        NoRw.setHighlighter(null);
        NoRw.setName("NoRw"); // NOI18N
        NoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoRwKeyPressed(evt);
            }
        });
        FormInput.add(NoRw);
        NoRw.setBounds(80, 10, 130, 23);

        NmPasien.setEditable(false);
        NmPasien.setHighlighter(null);
        NmPasien.setName("NmPasien"); // NOI18N
        FormInput.add(NmPasien);
        NmPasien.setBounds(305, 10, 320, 23);

        NoRM.setEditable(false);
        NoRM.setHighlighter(null);
        NoRM.setName("NoRM"); // NOI18N
        FormInput.add(NoRM);
        NoRM.setBounds(215, 10, 86, 23);

        jLabel5.setText("No.Rawat :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(0, 10, 69, 23);

        btnProsedurS2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS2.setMnemonic('1');
        btnProsedurS2.setText("IDRG");
        btnProsedurS2.setToolTipText("Alt+1");
        btnProsedurS2.setName("btnProsedurS2"); // NOI18N
        btnProsedurS2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS2ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS2);
        btnProsedurS2.setBounds(800, 1000, 90, 23);

        label10.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        label10.setText("Penyebap Kekerasan / Keracunan / Kecelakaan");
        label10.setName("label10"); // NOI18N
        FormInput.add(label10);
        label10.setBounds(30, 100, 250, 16);

        jLabel18.setText("Dokter :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(420, 40, 50, 23);

        KdDokter.setEditable(false);
        KdDokter.setHighlighter(null);
        KdDokter.setName("KdDokter"); // NOI18N
        KdDokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdDokterKeyPressed(evt);
            }
        });
        FormInput.add(KdDokter);
        KdDokter.setBounds(480, 40, 110, 23);

        NmDokter.setEditable(false);
        NmDokter.setName("NmDokter"); // NOI18N
        FormInput.add(NmDokter);
        NmDokter.setBounds(597, 40, 210, 23);

        BtnDokter.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter.setMnemonic('2');
        BtnDokter.setToolTipText("ALt+2");
        BtnDokter.setName("BtnDokter"); // NOI18N
        BtnDokter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokterActionPerformed(evt);
            }
        });
        BtnDokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnDokterKeyPressed(evt);
            }
        });
        FormInput.add(BtnDokter);
        BtnDokter.setBounds(810, 40, 28, 23);

        jLabel16.setText("Tanggal :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setVerifyInputWhenFocusTarget(false);
        FormInput.add(jLabel16);
        jLabel16.setBounds(0, 40, 75, 23);

        Tanggal.setForeground(new java.awt.Color(50, 70, 50));
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-04-2026" }));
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

        jLabel8.setText("Tgl.Lahir :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(625, 10, 60, 23);

        TglLahir.setHighlighter(null);
        TglLahir.setName("TglLahir"); // NOI18N
        FormInput.add(TglLahir);
        TglLahir.setBounds(689, 10, 140, 23);

        label11.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        label11.setText("Morfologi neoplasma / PA");
        label11.setName("label11"); // NOI18N
        FormInput.add(label11);
        label11.setBounds(30, 130, 240, 16);

        label12.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        label12.setText(":");
        label12.setName("label12"); // NOI18N
        FormInput.add(label12);
        label12.setBounds(280, 160, 20, 16);

        ProsedurSekunder1.setHighlighter(null);
        ProsedurSekunder1.setName("ProsedurSekunder1"); // NOI18N
        ProsedurSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder1);
        ProsedurSekunder1.setBounds(160, 940, 520, 23);

        jLabel33.setText("Prosedur Sekunder 1 :");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(10, 910, 145, 23);

        KodeProsedurSekunder1.setHighlighter(null);
        KodeProsedurSekunder1.setName("KodeProsedurSekunder1"); // NOI18N
        KodeProsedurSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder1);
        KodeProsedurSekunder1.setBounds(720, 940, 75, 23);

        jLabel34.setText("Prosedur Sekunder 2 :");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(10, 970, 145, 23);

        ProsedurSekunder2.setHighlighter(null);
        ProsedurSekunder2.setName("ProsedurSekunder2"); // NOI18N
        ProsedurSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder2);
        ProsedurSekunder2.setBounds(160, 1000, 520, 23);

        KodeProsedurSekunder2.setHighlighter(null);
        KodeProsedurSekunder2.setName("KodeProsedurSekunder2"); // NOI18N
        KodeProsedurSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder2);
        KodeProsedurSekunder2.setBounds(720, 1000, 75, 23);

        KodeProsedurSekunder3.setHighlighter(null);
        KodeProsedurSekunder3.setName("KodeProsedurSekunder3"); // NOI18N
        KodeProsedurSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder3);
        KodeProsedurSekunder3.setBounds(720, 1060, 75, 23);

        ProsedurSekunder3.setHighlighter(null);
        ProsedurSekunder3.setName("ProsedurSekunder3"); // NOI18N
        ProsedurSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder3);
        ProsedurSekunder3.setBounds(160, 1060, 520, 23);

        jLabel35.setText("Prosedur Sekunder 3 :");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(10, 1030, 145, 23);

        ProsedurSekunder4.setHighlighter(null);
        ProsedurSekunder4.setName("ProsedurSekunder4"); // NOI18N
        ProsedurSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder4);
        ProsedurSekunder4.setBounds(160, 1120, 520, 23);

        jLabel43.setText("Prosedur Sekunder 4 :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(10, 1090, 145, 23);

        KodeProsedurSekunder4.setHighlighter(null);
        KodeProsedurSekunder4.setName("KodeProsedurSekunder4"); // NOI18N
        KodeProsedurSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder4);
        KodeProsedurSekunder4.setBounds(720, 1120, 75, 23);

        jLabel44.setText("Prosedur Sekunder 5 :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(10, 1150, 145, 23);

        ProsedurSekunder5.setHighlighter(null);
        ProsedurSekunder5.setName("ProsedurSekunder5"); // NOI18N
        ProsedurSekunder5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder5KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder5);
        ProsedurSekunder5.setBounds(160, 1180, 520, 23);

        KodeProsedurSekunder5.setHighlighter(null);
        KodeProsedurSekunder5.setName("KodeProsedurSekunder5"); // NOI18N
        KodeProsedurSekunder5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder5KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder5);
        KodeProsedurSekunder5.setBounds(720, 1180, 75, 23);

        KodeProsedurSekunder6.setHighlighter(null);
        KodeProsedurSekunder6.setName("KodeProsedurSekunder6"); // NOI18N
        KodeProsedurSekunder6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder6KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder6);
        KodeProsedurSekunder6.setBounds(720, 1240, 75, 23);

        ProsedurSekunder6.setHighlighter(null);
        ProsedurSekunder6.setName("ProsedurSekunder6"); // NOI18N
        ProsedurSekunder6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder6KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder6);
        ProsedurSekunder6.setBounds(160, 1240, 520, 23);

        jLabel45.setText("Prosedur Sekunder 6 :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(10, 1210, 145, 23);

        ProsedurSekunder7.setHighlighter(null);
        ProsedurSekunder7.setName("ProsedurSekunder7"); // NOI18N
        ProsedurSekunder7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder7KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder7);
        ProsedurSekunder7.setBounds(160, 1300, 520, 23);

        jLabel46.setText("Prosedur Sekunder 7 :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(10, 1270, 145, 23);

        KodeProsedurSekunder7.setHighlighter(null);
        KodeProsedurSekunder7.setName("KodeProsedurSekunder7"); // NOI18N
        KodeProsedurSekunder7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder7KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder7);
        KodeProsedurSekunder7.setBounds(720, 1300, 75, 23);

        jLabel47.setText("Prosedur Sekunder 8 :");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(10, 1340, 145, 23);

        ProsedurSekunder8.setHighlighter(null);
        ProsedurSekunder8.setName("ProsedurSekunder8"); // NOI18N
        ProsedurSekunder8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder8KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder8);
        ProsedurSekunder8.setBounds(160, 1370, 520, 23);

        KodeProsedurSekunder8.setHighlighter(null);
        KodeProsedurSekunder8.setName("KodeProsedurSekunder8"); // NOI18N
        KodeProsedurSekunder8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder8KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder8);
        KodeProsedurSekunder8.setBounds(720, 1370, 75, 23);

        KodeProsedurSekunder9.setHighlighter(null);
        KodeProsedurSekunder9.setName("KodeProsedurSekunder9"); // NOI18N
        KodeProsedurSekunder9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder9KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder9);
        KodeProsedurSekunder9.setBounds(720, 1430, 75, 23);

        ProsedurSekunder9.setHighlighter(null);
        ProsedurSekunder9.setName("ProsedurSekunder9"); // NOI18N
        ProsedurSekunder9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder9KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder9);
        ProsedurSekunder9.setBounds(160, 1430, 520, 23);

        jLabel48.setText("Prosedur Sekunder 9 :");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(10, 1400, 145, 23);

        ProsedurSekunder10.setHighlighter(null);
        ProsedurSekunder10.setName("ProsedurSekunder10"); // NOI18N
        ProsedurSekunder10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder10KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder10);
        ProsedurSekunder10.setBounds(160, 1490, 520, 23);

        jLabel49.setText("Prosedur Sekunder 10 :");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(10, 1460, 145, 23);

        KodeProsedurSekunder10.setHighlighter(null);
        KodeProsedurSekunder10.setName("KodeProsedurSekunder10"); // NOI18N
        KodeProsedurSekunder10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder10KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder10);
        KodeProsedurSekunder10.setBounds(720, 1490, 75, 23);

        jLabel50.setText("Prosedur Sekunder 11 :");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(10, 1520, 145, 23);

        ProsedurSekunder11.setHighlighter(null);
        ProsedurSekunder11.setName("ProsedurSekunder11"); // NOI18N
        ProsedurSekunder11.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder11KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder11);
        ProsedurSekunder11.setBounds(160, 1550, 520, 23);

        KodeProsedurSekunder11.setHighlighter(null);
        KodeProsedurSekunder11.setName("KodeProsedurSekunder11"); // NOI18N
        KodeProsedurSekunder11.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder11KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder11);
        KodeProsedurSekunder11.setBounds(720, 1550, 75, 23);

        KodeProsedurSekunder12.setHighlighter(null);
        KodeProsedurSekunder12.setName("KodeProsedurSekunder12"); // NOI18N
        KodeProsedurSekunder12.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder12KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder12);
        KodeProsedurSekunder12.setBounds(720, 1610, 75, 23);

        ProsedurSekunder12.setHighlighter(null);
        ProsedurSekunder12.setName("ProsedurSekunder12"); // NOI18N
        ProsedurSekunder12.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder12KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder12);
        ProsedurSekunder12.setBounds(160, 1610, 520, 23);

        jLabel51.setText("Prosedur Sekunder 12 :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(10, 1580, 145, 23);

        ProsedurSekunder13.setHighlighter(null);
        ProsedurSekunder13.setName("ProsedurSekunder13"); // NOI18N
        ProsedurSekunder13.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder13KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder13);
        ProsedurSekunder13.setBounds(160, 1670, 520, 23);

        jLabel52.setText("Prosedur Sekunder 13 :");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(10, 1640, 145, 23);

        KodeProsedurSekunder13.setHighlighter(null);
        KodeProsedurSekunder13.setName("KodeProsedurSekunder13"); // NOI18N
        KodeProsedurSekunder13.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder13KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder13);
        KodeProsedurSekunder13.setBounds(720, 1670, 75, 23);

        jLabel53.setText("Prosedur Sekunder 14 :");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(10, 1700, 145, 23);

        ProsedurSekunder14.setHighlighter(null);
        ProsedurSekunder14.setName("ProsedurSekunder14"); // NOI18N
        ProsedurSekunder14.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder14KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder14);
        ProsedurSekunder14.setBounds(160, 1730, 520, 23);

        KodeProsedurSekunder14.setHighlighter(null);
        KodeProsedurSekunder14.setName("KodeProsedurSekunder14"); // NOI18N
        KodeProsedurSekunder14.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder14KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder14);
        KodeProsedurSekunder14.setBounds(720, 1730, 75, 23);

        KodeProsedurSekunder15.setHighlighter(null);
        KodeProsedurSekunder15.setName("KodeProsedurSekunder15"); // NOI18N
        KodeProsedurSekunder15.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder15KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder15);
        KodeProsedurSekunder15.setBounds(720, 1790, 75, 23);

        ProsedurSekunder15.setHighlighter(null);
        ProsedurSekunder15.setName("ProsedurSekunder15"); // NOI18N
        ProsedurSekunder15.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder15KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder15);
        ProsedurSekunder15.setBounds(160, 1790, 520, 23);

        jLabel54.setText("Prosedur Sekunder 15 :");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(10, 1760, 145, 23);

        jLabel26.setText("Diagnosa Sekunder 2 :");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(10, 310, 145, 23);

        DiagnosaSekunder2.setHighlighter(null);
        DiagnosaSekunder2.setName("DiagnosaSekunder2"); // NOI18N
        DiagnosaSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder2);
        DiagnosaSekunder2.setBounds(160, 340, 520, 23);

        jLabel27.setText("Diagnosa Sekunder 3 :");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(10, 370, 145, 23);

        DiagnosaUtama.setHighlighter(null);
        DiagnosaUtama.setName("DiagnosaUtama"); // NOI18N
        DiagnosaUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaUtamaKeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaUtama);
        DiagnosaUtama.setBounds(160, 220, 520, 23);

        jLabel28.setText("Diagnosa Utama :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(10, 190, 145, 23);

        DiagnosaSekunder3.setHighlighter(null);
        DiagnosaSekunder3.setName("DiagnosaSekunder3"); // NOI18N
        DiagnosaSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder3);
        DiagnosaSekunder3.setBounds(160, 400, 520, 23);

        jLabel29.setText("Diagnosa Sekunder 4 :");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(10, 430, 145, 23);

        DiagnosaSekunder4.setHighlighter(null);
        DiagnosaSekunder4.setName("DiagnosaSekunder4"); // NOI18N
        DiagnosaSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder4);
        DiagnosaSekunder4.setBounds(160, 460, 520, 23);

        jLabel30.setText("Diagnosa Sekunder 1 :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(10, 250, 145, 23);

        DiagnosaSekunder1.setHighlighter(null);
        DiagnosaSekunder1.setName("DiagnosaSekunder1"); // NOI18N
        DiagnosaSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder1);
        DiagnosaSekunder1.setBounds(160, 280, 520, 23);

        KodeDiagnosaUtama.setHighlighter(null);
        KodeDiagnosaUtama.setName("KodeDiagnosaUtama"); // NOI18N
        KodeDiagnosaUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaUtamaKeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaUtama);
        KodeDiagnosaUtama.setBounds(720, 220, 75, 23);

        KodeDiagnosaSekunder1.setHighlighter(null);
        KodeDiagnosaSekunder1.setName("KodeDiagnosaSekunder1"); // NOI18N
        KodeDiagnosaSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder1);
        KodeDiagnosaSekunder1.setBounds(720, 280, 75, 23);

        KodeDiagnosaSekunder2.setHighlighter(null);
        KodeDiagnosaSekunder2.setName("KodeDiagnosaSekunder2"); // NOI18N
        KodeDiagnosaSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder2);
        KodeDiagnosaSekunder2.setBounds(720, 340, 75, 23);

        KodeDiagnosaSekunder3.setHighlighter(null);
        KodeDiagnosaSekunder3.setName("KodeDiagnosaSekunder3"); // NOI18N
        KodeDiagnosaSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder3);
        KodeDiagnosaSekunder3.setBounds(720, 400, 75, 23);

        KodeDiagnosaSekunder4.setHighlighter(null);
        KodeDiagnosaSekunder4.setName("KodeDiagnosaSekunder4"); // NOI18N
        KodeDiagnosaSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder4);
        KodeDiagnosaSekunder4.setBounds(720, 460, 75, 23);

        jLabel32.setText("Prosedur Utama :");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(10, 850, 145, 23);

        ProsedurUtama.setHighlighter(null);
        ProsedurUtama.setName("ProsedurUtama"); // NOI18N
        ProsedurUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurUtamaKeyPressed(evt);
            }
        });
        FormInput.add(ProsedurUtama);
        ProsedurUtama.setBounds(160, 880, 520, 23);

        KodeProsedurUtama.setHighlighter(null);
        KodeProsedurUtama.setName("KodeProsedurUtama"); // NOI18N
        KodeProsedurUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurUtamaKeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurUtama);
        KodeProsedurUtama.setBounds(720, 880, 75, 23);

        label13.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        label13.setText("Jenis Operasi");
        label13.setName("label13"); // NOI18N
        FormInput.add(label13);
        label13.setBounds(30, 160, 110, 16);

        label14.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        label14.setText(":");
        label14.setName("label14"); // NOI18N
        FormInput.add(label14);
        label14.setBounds(280, 100, 20, 16);

        label15.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        label15.setText(":");
        label15.setName("label15"); // NOI18N
        FormInput.add(label15);
        label15.setBounds(280, 130, 20, 16);

        PA.setHighlighter(null);
        PA.setName("PA"); // NOI18N
        PA.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PAKeyPressed(evt);
            }
        });
        FormInput.add(PA);
        PA.setBounds(300, 130, 510, 23);

        Penyebab.setHighlighter(null);
        Penyebab.setName("Penyebab"); // NOI18N
        Penyebab.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PenyebabKeyPressed(evt);
            }
        });
        FormInput.add(Penyebab);
        Penyebab.setBounds(300, 100, 510, 23);

        JenisOperasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kecil", "Sedang", "Besar", "Khusus", "Canggih" }));
        JenisOperasi.setName("JenisOperasi"); // NOI18N
        FormInput.add(JenisOperasi);
        JenisOperasi.setBounds(300, 160, 210, 22);

        jLabel19.setText("Petugas RM :");
        jLabel19.setName("jLabel19"); // NOI18N
        FormInput.add(jLabel19);
        jLabel19.setBounds(380, 70, 90, 23);

        NIP.setEditable(false);
        NIP.setHighlighter(null);
        NIP.setName("NIP"); // NOI18N
        NIP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NIPKeyPressed(evt);
            }
        });
        FormInput.add(NIP);
        NIP.setBounds(480, 70, 110, 23);

        NamaPetugas.setEditable(false);
        NamaPetugas.setName("NamaPetugas"); // NOI18N
        FormInput.add(NamaPetugas);
        NamaPetugas.setBounds(597, 70, 210, 23);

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
        btnPetugas.setBounds(810, 70, 28, 23);

        Diagnosa.setHighlighter(null);
        Diagnosa.setName("Diagnosa"); // NOI18N
        Diagnosa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaKeyPressed(evt);
            }
        });
        FormInput.add(Diagnosa);
        Diagnosa.setBounds(160, 190, 520, 23);

        DiagnosaS1.setHighlighter(null);
        DiagnosaS1.setName("DiagnosaS1"); // NOI18N
        DiagnosaS1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS1KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS1);
        DiagnosaS1.setBounds(160, 250, 520, 23);

        DiagnosaS2.setHighlighter(null);
        DiagnosaS2.setName("DiagnosaS2"); // NOI18N
        DiagnosaS2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS2KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS2);
        DiagnosaS2.setBounds(160, 310, 520, 23);

        DiagnosaS3.setHighlighter(null);
        DiagnosaS3.setName("DiagnosaS3"); // NOI18N
        DiagnosaS3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS3KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS3);
        DiagnosaS3.setBounds(160, 370, 520, 23);

        DiagnosaS4.setHighlighter(null);
        DiagnosaS4.setName("DiagnosaS4"); // NOI18N
        DiagnosaS4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS4KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS4);
        DiagnosaS4.setBounds(160, 430, 520, 23);

        Prosedur.setHighlighter(null);
        Prosedur.setName("Prosedur"); // NOI18N
        Prosedur.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurKeyPressed(evt);
            }
        });
        FormInput.add(Prosedur);
        Prosedur.setBounds(160, 850, 520, 23);

        ProsedurS1.setHighlighter(null);
        ProsedurS1.setName("ProsedurS1"); // NOI18N
        ProsedurS1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS1KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS1);
        ProsedurS1.setBounds(160, 910, 520, 23);

        ProsedurS2.setHighlighter(null);
        ProsedurS2.setName("ProsedurS2"); // NOI18N
        ProsedurS2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS2KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS2);
        ProsedurS2.setBounds(160, 970, 520, 23);

        btnDiagnosaUtama.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaUtama.setMnemonic('1');
        btnDiagnosaUtama.setText("IDRG");
        btnDiagnosaUtama.setToolTipText("Alt+1");
        btnDiagnosaUtama.setName("btnDiagnosaUtama"); // NOI18N
        btnDiagnosaUtama.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaUtamaActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaUtama);
        btnDiagnosaUtama.setBounds(800, 220, 90, 23);

        btnDiagnosaSekunder1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder1.setMnemonic('1');
        btnDiagnosaSekunder1.setText("IDRG");
        btnDiagnosaSekunder1.setToolTipText("Alt+1");
        btnDiagnosaSekunder1.setName("btnDiagnosaSekunder1"); // NOI18N
        btnDiagnosaSekunder1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder1ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder1);
        btnDiagnosaSekunder1.setBounds(800, 280, 90, 23);

        btnDiagnosaSekunder2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder2.setMnemonic('1');
        btnDiagnosaSekunder2.setText("IDRG");
        btnDiagnosaSekunder2.setToolTipText("Alt+1");
        btnDiagnosaSekunder2.setName("btnDiagnosaSekunder2"); // NOI18N
        btnDiagnosaSekunder2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder2ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder2);
        btnDiagnosaSekunder2.setBounds(800, 340, 90, 23);

        btnDiagnosaSekunder3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder3.setMnemonic('1');
        btnDiagnosaSekunder3.setText("IDRG");
        btnDiagnosaSekunder3.setToolTipText("Alt+1");
        btnDiagnosaSekunder3.setName("btnDiagnosaSekunder3"); // NOI18N
        btnDiagnosaSekunder3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder3ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder3);
        btnDiagnosaSekunder3.setBounds(800, 400, 90, 23);

        btnDiagnosaSekunder4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder4.setMnemonic('1');
        btnDiagnosaSekunder4.setText("IDRG");
        btnDiagnosaSekunder4.setToolTipText("Alt+1");
        btnDiagnosaSekunder4.setName("btnDiagnosaSekunder4"); // NOI18N
        btnDiagnosaSekunder4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder4ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder4);
        btnDiagnosaSekunder4.setBounds(800, 460, 90, 23);

        btnProsedurUtama.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurUtama.setMnemonic('1');
        btnProsedurUtama.setText("IDRG");
        btnProsedurUtama.setToolTipText("Alt+1");
        btnProsedurUtama.setName("btnProsedurUtama"); // NOI18N
        btnProsedurUtama.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurUtamaActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurUtama);
        btnProsedurUtama.setBounds(800, 880, 90, 23);

        btnProsedurS1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS1.setMnemonic('1');
        btnProsedurS1.setText("IDRG");
        btnProsedurS1.setToolTipText("Alt+1");
        btnProsedurS1.setName("btnProsedurS1"); // NOI18N
        btnProsedurS1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS1ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS1);
        btnProsedurS1.setBounds(800, 940, 90, 23);

        btnProsedurS3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS3.setMnemonic('1');
        btnProsedurS3.setText("IDRG");
        btnProsedurS3.setToolTipText("Alt+1");
        btnProsedurS3.setName("btnProsedurS3"); // NOI18N
        btnProsedurS3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS3ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS3);
        btnProsedurS3.setBounds(800, 1060, 90, 23);

        jLabel36.setText("Prosedur Sekunder 2 :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(10, 970, 145, 23);

        ProsedurSekunder21.setHighlighter(null);
        ProsedurSekunder21.setName("ProsedurSekunder21"); // NOI18N
        ProsedurSekunder21.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder21KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder21);
        ProsedurSekunder21.setBounds(160, 1000, 520, 23);

        ProsedurSekunder22.setHighlighter(null);
        ProsedurSekunder22.setName("ProsedurSekunder22"); // NOI18N
        ProsedurSekunder22.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder22KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder22);
        ProsedurSekunder22.setBounds(160, 970, 520, 23);

        ProsedurS3.setHighlighter(null);
        ProsedurS3.setName("ProsedurS3"); // NOI18N
        ProsedurS3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS3KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS3);
        ProsedurS3.setBounds(160, 1030, 520, 23);

        btnProsedurS4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS4.setMnemonic('1');
        btnProsedurS4.setText("IDRG");
        btnProsedurS4.setToolTipText("Alt+1");
        btnProsedurS4.setName("btnProsedurS4"); // NOI18N
        btnProsedurS4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS4ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS4);
        btnProsedurS4.setBounds(800, 1120, 90, 23);

        ProsedurS4.setHighlighter(null);
        ProsedurS4.setName("ProsedurS4"); // NOI18N
        ProsedurS4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS4KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS4);
        ProsedurS4.setBounds(160, 1090, 520, 23);

        ProsedurS5.setHighlighter(null);
        ProsedurS5.setName("ProsedurS5"); // NOI18N
        ProsedurS5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS5KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS5);
        ProsedurS5.setBounds(160, 1150, 520, 23);

        btnProsedurS5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS5.setMnemonic('1');
        btnProsedurS5.setText("IDRG");
        btnProsedurS5.setToolTipText("Alt+1");
        btnProsedurS5.setName("btnProsedurS5"); // NOI18N
        btnProsedurS5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS5ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS5);
        btnProsedurS5.setBounds(800, 1180, 90, 23);

        ProsedurS6.setHighlighter(null);
        ProsedurS6.setName("ProsedurS6"); // NOI18N
        ProsedurS6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS6KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS6);
        ProsedurS6.setBounds(160, 1210, 520, 23);

        btnProsedurS6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS6.setMnemonic('1');
        btnProsedurS6.setText("IDRG");
        btnProsedurS6.setToolTipText("Alt+1");
        btnProsedurS6.setName("btnProsedurS6"); // NOI18N
        btnProsedurS6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS6ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS6);
        btnProsedurS6.setBounds(800, 1240, 90, 23);

        ProsedurS7.setHighlighter(null);
        ProsedurS7.setName("ProsedurS7"); // NOI18N
        ProsedurS7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS7KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS7);
        ProsedurS7.setBounds(160, 1270, 520, 23);

        btnProsedurS7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS7.setMnemonic('1');
        btnProsedurS7.setText("IDRG");
        btnProsedurS7.setToolTipText("Alt+1");
        btnProsedurS7.setName("btnProsedurS7"); // NOI18N
        btnProsedurS7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS7ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS7);
        btnProsedurS7.setBounds(800, 1300, 90, 23);

        ProsedurS8.setHighlighter(null);
        ProsedurS8.setName("ProsedurS8"); // NOI18N
        ProsedurS8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS8KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS8);
        ProsedurS8.setBounds(160, 1340, 520, 23);

        ProsedurS9.setHighlighter(null);
        ProsedurS9.setName("ProsedurS9"); // NOI18N
        ProsedurS9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS9KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS9);
        ProsedurS9.setBounds(160, 1400, 520, 23);

        ProsedurS10.setHighlighter(null);
        ProsedurS10.setName("ProsedurS10"); // NOI18N
        ProsedurS10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS10KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS10);
        ProsedurS10.setBounds(160, 1460, 520, 23);

        ProsedurS11.setHighlighter(null);
        ProsedurS11.setName("ProsedurS11"); // NOI18N
        ProsedurS11.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS11KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS11);
        ProsedurS11.setBounds(160, 1520, 520, 23);

        ProsedurS12.setHighlighter(null);
        ProsedurS12.setName("ProsedurS12"); // NOI18N
        ProsedurS12.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS12KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS12);
        ProsedurS12.setBounds(160, 1580, 520, 23);

        ProsedurS13.setHighlighter(null);
        ProsedurS13.setName("ProsedurS13"); // NOI18N
        ProsedurS13.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS13KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS13);
        ProsedurS13.setBounds(160, 1640, 520, 23);

        ProsedurS14.setHighlighter(null);
        ProsedurS14.setName("ProsedurS14"); // NOI18N
        ProsedurS14.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS14KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS14);
        ProsedurS14.setBounds(160, 1700, 520, 23);

        ProsedurS15.setHighlighter(null);
        ProsedurS15.setName("ProsedurS15"); // NOI18N
        ProsedurS15.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS15KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS15);
        ProsedurS15.setBounds(160, 1760, 520, 23);

        btnProsedurS8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS8.setMnemonic('1');
        btnProsedurS8.setText("IDRG");
        btnProsedurS8.setToolTipText("Alt+1");
        btnProsedurS8.setName("btnProsedurS8"); // NOI18N
        btnProsedurS8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS8ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS8);
        btnProsedurS8.setBounds(800, 1370, 90, 23);

        btnProsedurS9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS9.setMnemonic('1');
        btnProsedurS9.setText("IDRG");
        btnProsedurS9.setToolTipText("Alt+1");
        btnProsedurS9.setName("btnProsedurS9"); // NOI18N
        btnProsedurS9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS9ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS9);
        btnProsedurS9.setBounds(800, 1430, 90, 23);

        btnProsedurS10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS10.setMnemonic('1');
        btnProsedurS10.setText("IDRG");
        btnProsedurS10.setToolTipText("Alt+1");
        btnProsedurS10.setName("btnProsedurS10"); // NOI18N
        btnProsedurS10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS10ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS10);
        btnProsedurS10.setBounds(800, 1490, 90, 23);

        btnProsedurS11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS11.setMnemonic('1');
        btnProsedurS11.setText("IDRG");
        btnProsedurS11.setToolTipText("Alt+1");
        btnProsedurS11.setName("btnProsedurS11"); // NOI18N
        btnProsedurS11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS11ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS11);
        btnProsedurS11.setBounds(800, 1550, 90, 23);

        btnProsedurS12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS12.setMnemonic('1');
        btnProsedurS12.setText("IDRG");
        btnProsedurS12.setToolTipText("Alt+1");
        btnProsedurS12.setName("btnProsedurS12"); // NOI18N
        btnProsedurS12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS12ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS12);
        btnProsedurS12.setBounds(800, 1610, 90, 23);

        btnProsedurS13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS13.setMnemonic('1');
        btnProsedurS13.setText("IDRG");
        btnProsedurS13.setToolTipText("Alt+1");
        btnProsedurS13.setName("btnProsedurS13"); // NOI18N
        btnProsedurS13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS13ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS13);
        btnProsedurS13.setBounds(800, 1670, 90, 23);

        btnProsedurS14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS14.setMnemonic('1');
        btnProsedurS14.setText("IDRG");
        btnProsedurS14.setToolTipText("Alt+1");
        btnProsedurS14.setName("btnProsedurS14"); // NOI18N
        btnProsedurS14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS14ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS14);
        btnProsedurS14.setBounds(800, 1730, 90, 23);

        btnProsedurS15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS15.setMnemonic('1');
        btnProsedurS15.setText("IDRG");
        btnProsedurS15.setToolTipText("Alt+1");
        btnProsedurS15.setName("btnProsedurS15"); // NOI18N
        btnProsedurS15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS15ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS15);
        btnProsedurS15.setBounds(800, 1790, 90, 23);

        jLabel55.setText("Prosedur Sekunder 16 :");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(10, 1820, 145, 23);

        ProsedurSekunder16.setHighlighter(null);
        ProsedurSekunder16.setName("ProsedurSekunder16"); // NOI18N
        ProsedurSekunder16.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder16KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder16);
        ProsedurSekunder16.setBounds(160, 1850, 520, 23);

        KodeProsedurSekunder16.setHighlighter(null);
        KodeProsedurSekunder16.setName("KodeProsedurSekunder16"); // NOI18N
        KodeProsedurSekunder16.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder16KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder16);
        KodeProsedurSekunder16.setBounds(720, 1850, 75, 23);

        KodeProsedurSekunder17.setHighlighter(null);
        KodeProsedurSekunder17.setName("KodeProsedurSekunder17"); // NOI18N
        KodeProsedurSekunder17.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder17KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder17);
        KodeProsedurSekunder17.setBounds(720, 1910, 75, 23);

        ProsedurSekunder17.setHighlighter(null);
        ProsedurSekunder17.setName("ProsedurSekunder17"); // NOI18N
        ProsedurSekunder17.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder17KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder17);
        ProsedurSekunder17.setBounds(160, 1910, 520, 23);

        jLabel56.setText("Prosedur Sekunder 17 :");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(10, 1880, 145, 23);

        ProsedurSekunder18.setHighlighter(null);
        ProsedurSekunder18.setName("ProsedurSekunder18"); // NOI18N
        ProsedurSekunder18.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder18KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder18);
        ProsedurSekunder18.setBounds(160, 1970, 520, 23);

        jLabel57.setText("Prosedur Sekunder 18 :");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(10, 1940, 145, 23);

        KodeProsedurSekunder18.setHighlighter(null);
        KodeProsedurSekunder18.setName("KodeProsedurSekunder18"); // NOI18N
        KodeProsedurSekunder18.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder18KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder18);
        KodeProsedurSekunder18.setBounds(720, 1970, 75, 23);

        jLabel58.setText("Prosedur Sekunder 19 :");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(10, 2000, 145, 23);

        ProsedurSekunder19.setHighlighter(null);
        ProsedurSekunder19.setName("ProsedurSekunder19"); // NOI18N
        ProsedurSekunder19.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder19KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder19);
        ProsedurSekunder19.setBounds(160, 2030, 520, 23);

        KodeProsedurSekunder20.setHighlighter(null);
        KodeProsedurSekunder20.setName("KodeProsedurSekunder20"); // NOI18N
        KodeProsedurSekunder20.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder20KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder20);
        KodeProsedurSekunder20.setBounds(720, 2090, 75, 23);

        ProsedurSekunder20.setHighlighter(null);
        ProsedurSekunder20.setName("ProsedurSekunder20"); // NOI18N
        ProsedurSekunder20.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder20KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder20);
        ProsedurSekunder20.setBounds(160, 2090, 520, 23);

        jLabel59.setText("Prosedur Sekunder 20 :");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(10, 2060, 145, 23);

        ProsedurS16.setHighlighter(null);
        ProsedurS16.setName("ProsedurS16"); // NOI18N
        ProsedurS16.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS16KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS16);
        ProsedurS16.setBounds(160, 1820, 520, 23);

        ProsedurS17.setHighlighter(null);
        ProsedurS17.setName("ProsedurS17"); // NOI18N
        ProsedurS17.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS17KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS17);
        ProsedurS17.setBounds(160, 1880, 520, 23);

        ProsedurS18.setHighlighter(null);
        ProsedurS18.setName("ProsedurS18"); // NOI18N
        ProsedurS18.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS18KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS18);
        ProsedurS18.setBounds(160, 1940, 520, 23);

        ProsedurS19.setHighlighter(null);
        ProsedurS19.setName("ProsedurS19"); // NOI18N
        ProsedurS19.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS19KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS19);
        ProsedurS19.setBounds(160, 2000, 520, 23);

        ProsedurS20.setHighlighter(null);
        ProsedurS20.setName("ProsedurS20"); // NOI18N
        ProsedurS20.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurS20KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurS20);
        ProsedurS20.setBounds(160, 2060, 520, 23);

        btnProsedurS16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS16.setMnemonic('1');
        btnProsedurS16.setText("IDRG");
        btnProsedurS16.setToolTipText("Alt+1");
        btnProsedurS16.setName("btnProsedurS16"); // NOI18N
        btnProsedurS16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS16ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS16);
        btnProsedurS16.setBounds(800, 1850, 90, 23);

        btnProsedurS17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS17.setMnemonic('1');
        btnProsedurS17.setText("IDRG");
        btnProsedurS17.setToolTipText("Alt+1");
        btnProsedurS17.setName("btnProsedurS17"); // NOI18N
        btnProsedurS17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS17ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS17);
        btnProsedurS17.setBounds(800, 1910, 90, 23);

        btnProsedurS18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS18.setMnemonic('1');
        btnProsedurS18.setText("IDRG");
        btnProsedurS18.setToolTipText("Alt+1");
        btnProsedurS18.setName("btnProsedurS18"); // NOI18N
        btnProsedurS18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS18ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS18);
        btnProsedurS18.setBounds(800, 1970, 90, 23);

        btnProsedurS19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS19.setMnemonic('1');
        btnProsedurS19.setText("IDRG");
        btnProsedurS19.setToolTipText("Alt+1");
        btnProsedurS19.setName("btnProsedurS19"); // NOI18N
        btnProsedurS19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS19ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS19);
        btnProsedurS19.setBounds(800, 2030, 90, 23);

        btnProsedurS20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnProsedurS20.setMnemonic('1');
        btnProsedurS20.setText("IDRG");
        btnProsedurS20.setToolTipText("Alt+1");
        btnProsedurS20.setName("btnProsedurS20"); // NOI18N
        btnProsedurS20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProsedurS20ActionPerformed(evt);
            }
        });
        FormInput.add(btnProsedurS20);
        btnProsedurS20.setBounds(800, 2090, 90, 23);

        KodeProsedurSekunder19.setHighlighter(null);
        KodeProsedurSekunder19.setName("KodeProsedurSekunder19"); // NOI18N
        KodeProsedurSekunder19.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder19KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder19);
        KodeProsedurSekunder19.setBounds(720, 2030, 75, 23);

        jLabel31.setText("Diagnosa Sekunder 6 :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(10, 550, 145, 23);

        DiagnosaSekunder5.setHighlighter(null);
        DiagnosaSekunder5.setName("DiagnosaSekunder5"); // NOI18N
        DiagnosaSekunder5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder5KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder5);
        DiagnosaSekunder5.setBounds(160, 520, 520, 23);

        jLabel37.setText("Diagnosa Sekunder 7 :");
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(10, 610, 145, 23);

        DiagnosaSekunder6.setHighlighter(null);
        DiagnosaSekunder6.setName("DiagnosaSekunder6"); // NOI18N
        DiagnosaSekunder6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder6KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder6);
        DiagnosaSekunder6.setBounds(160, 580, 520, 23);

        jLabel38.setText("Diagnosa Sekunder 8 :");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(10, 670, 145, 23);

        DiagnosaSekunder7.setHighlighter(null);
        DiagnosaSekunder7.setName("DiagnosaSekunder7"); // NOI18N
        DiagnosaSekunder7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder7KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder7);
        DiagnosaSekunder7.setBounds(160, 640, 520, 23);

        jLabel39.setText("Diagnosa Sekunder 5 :");
        jLabel39.setName("jLabel39"); // NOI18N
        FormInput.add(jLabel39);
        jLabel39.setBounds(10, 490, 145, 23);

        DiagnosaSekunder8.setHighlighter(null);
        DiagnosaSekunder8.setName("DiagnosaSekunder8"); // NOI18N
        DiagnosaSekunder8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder8KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder8);
        DiagnosaSekunder8.setBounds(160, 700, 520, 23);

        KodeDiagnosaSekunder5.setHighlighter(null);
        KodeDiagnosaSekunder5.setName("KodeDiagnosaSekunder5"); // NOI18N
        KodeDiagnosaSekunder5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder5KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder5);
        KodeDiagnosaSekunder5.setBounds(720, 520, 75, 23);

        KodeDiagnosaSekunder6.setHighlighter(null);
        KodeDiagnosaSekunder6.setName("KodeDiagnosaSekunder6"); // NOI18N
        KodeDiagnosaSekunder6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder6KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder6);
        KodeDiagnosaSekunder6.setBounds(720, 580, 75, 23);

        KodeDiagnosaSekunder7.setHighlighter(null);
        KodeDiagnosaSekunder7.setName("KodeDiagnosaSekunder7"); // NOI18N
        KodeDiagnosaSekunder7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder7KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder7);
        KodeDiagnosaSekunder7.setBounds(720, 640, 75, 23);

        KodeDiagnosaSekunder8.setHighlighter(null);
        KodeDiagnosaSekunder8.setName("KodeDiagnosaSekunder8"); // NOI18N
        KodeDiagnosaSekunder8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder8KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder8);
        KodeDiagnosaSekunder8.setBounds(720, 700, 75, 23);

        DiagnosaS5.setHighlighter(null);
        DiagnosaS5.setName("DiagnosaS5"); // NOI18N
        DiagnosaS5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS5KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS5);
        DiagnosaS5.setBounds(160, 490, 520, 23);

        DiagnosaS6.setHighlighter(null);
        DiagnosaS6.setName("DiagnosaS6"); // NOI18N
        DiagnosaS6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS6KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS6);
        DiagnosaS6.setBounds(160, 550, 520, 23);

        DiagnosaS7.setHighlighter(null);
        DiagnosaS7.setName("DiagnosaS7"); // NOI18N
        DiagnosaS7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS7KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS7);
        DiagnosaS7.setBounds(160, 610, 520, 23);

        DiagnosaS8.setHighlighter(null);
        DiagnosaS8.setName("DiagnosaS8"); // NOI18N
        DiagnosaS8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS8KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS8);
        DiagnosaS8.setBounds(160, 670, 520, 23);

        btnDiagnosaSekunder5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder5.setMnemonic('1');
        btnDiagnosaSekunder5.setText("IDRG");
        btnDiagnosaSekunder5.setToolTipText("Alt+1");
        btnDiagnosaSekunder5.setName("btnDiagnosaSekunder5"); // NOI18N
        btnDiagnosaSekunder5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder5ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder5);
        btnDiagnosaSekunder5.setBounds(800, 520, 90, 23);

        btnDiagnosaSekunder6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder6.setMnemonic('1');
        btnDiagnosaSekunder6.setText("IDRG");
        btnDiagnosaSekunder6.setToolTipText("Alt+1");
        btnDiagnosaSekunder6.setName("btnDiagnosaSekunder6"); // NOI18N
        btnDiagnosaSekunder6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder6ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder6);
        btnDiagnosaSekunder6.setBounds(800, 580, 90, 23);

        btnDiagnosaSekunder7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder7.setMnemonic('1');
        btnDiagnosaSekunder7.setText("IDRG");
        btnDiagnosaSekunder7.setToolTipText("Alt+1");
        btnDiagnosaSekunder7.setName("btnDiagnosaSekunder7"); // NOI18N
        btnDiagnosaSekunder7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder7ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder7);
        btnDiagnosaSekunder7.setBounds(800, 640, 90, 23);

        btnDiagnosaSekunder8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder8.setMnemonic('1');
        btnDiagnosaSekunder8.setText("IDRG");
        btnDiagnosaSekunder8.setToolTipText("Alt+1");
        btnDiagnosaSekunder8.setName("btnDiagnosaSekunder8"); // NOI18N
        btnDiagnosaSekunder8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder8ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder8);
        btnDiagnosaSekunder8.setBounds(800, 700, 90, 23);

        jLabel40.setText("Diagnosa Sekunder 9 :");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(10, 730, 145, 23);

        jLabel41.setText("Diagnosa Sekunder 10 :");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(10, 790, 145, 23);

        DiagnosaSekunder9.setHighlighter(null);
        DiagnosaSekunder9.setName("DiagnosaSekunder9"); // NOI18N
        DiagnosaSekunder9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder9KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder9);
        DiagnosaSekunder9.setBounds(160, 760, 520, 23);

        DiagnosaSekunder10.setHighlighter(null);
        DiagnosaSekunder10.setName("DiagnosaSekunder10"); // NOI18N
        DiagnosaSekunder10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder10KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder10);
        DiagnosaSekunder10.setBounds(160, 820, 520, 23);

        KodeDiagnosaSekunder9.setHighlighter(null);
        KodeDiagnosaSekunder9.setName("KodeDiagnosaSekunder9"); // NOI18N
        KodeDiagnosaSekunder9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder9KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder9);
        KodeDiagnosaSekunder9.setBounds(720, 760, 75, 23);

        KodeDiagnosaSekunder10.setHighlighter(null);
        KodeDiagnosaSekunder10.setName("KodeDiagnosaSekunder10"); // NOI18N
        KodeDiagnosaSekunder10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder10KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder10);
        KodeDiagnosaSekunder10.setBounds(720, 820, 75, 23);

        DiagnosaS9.setHighlighter(null);
        DiagnosaS9.setName("DiagnosaS9"); // NOI18N
        DiagnosaS9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS9KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS9);
        DiagnosaS9.setBounds(160, 730, 520, 23);

        DiagnosaS10.setHighlighter(null);
        DiagnosaS10.setName("DiagnosaS10"); // NOI18N
        DiagnosaS10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaS10KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaS10);
        DiagnosaS10.setBounds(160, 790, 520, 23);

        btnDiagnosaSekunder9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder9.setMnemonic('1');
        btnDiagnosaSekunder9.setText("IDRG");
        btnDiagnosaSekunder9.setToolTipText("Alt+1");
        btnDiagnosaSekunder9.setName("btnDiagnosaSekunder9"); // NOI18N
        btnDiagnosaSekunder9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder9ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder9);
        btnDiagnosaSekunder9.setBounds(800, 760, 90, 23);

        btnDiagnosaSekunder10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder10.setMnemonic('1');
        btnDiagnosaSekunder10.setText("IDRG");
        btnDiagnosaSekunder10.setToolTipText("Alt+1");
        btnDiagnosaSekunder10.setName("btnDiagnosaSekunder10"); // NOI18N
        btnDiagnosaSekunder10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder10ActionPerformed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder10);
        btnDiagnosaSekunder10.setBounds(800, 820, 90, 23);

        scrollInput.setViewportView(FormInput);

        PanelInput.add(scrollInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void NoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoRwKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            isRawat();
        }else{            
            Valid.pindah(evt,TCari,Tanggal);
        }
}//GEN-LAST:event_NoRwKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(NoRw.getText().trim().equals("")||NmPasien.getText().trim().equals("")){
            Valid.textKosong(NoRw,"pasien");
        }else if(KdDokter.getText().trim().equals("")||NmDokter.getText().trim().equals("")){
            Valid.textKosong(KdDokter,"Dokter");
        }else{
            if(Sequel.menyimpantf("data_sjp",
                "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?",
                "Data", 71, new String[]{
                    NoRw.getText(),
                    Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                    KdDokter.getText(), NIP.getText(), Penyebab.getText(), PA.getText(),
                    JenisOperasi.getSelectedItem().toString(),
                    // Diagnosa Utama
                    Diagnosa.getText(), KodeDiagnosaUtama.getText(),
                    // Diagnosa Sekunder 1-10
                    DiagnosaS1.getText(),  KodeDiagnosaSekunder1.getText(),
                    DiagnosaS2.getText(),  KodeDiagnosaSekunder2.getText(),
                    DiagnosaS3.getText(),  KodeDiagnosaSekunder3.getText(),
                    DiagnosaS4.getText(),  KodeDiagnosaSekunder4.getText(),
                    DiagnosaS5.getText(),  KodeDiagnosaSekunder5.getText(),
                    DiagnosaS6.getText(),  KodeDiagnosaSekunder6.getText(),
                    DiagnosaS7.getText(),  KodeDiagnosaSekunder7.getText(),
                    DiagnosaS8.getText(),  KodeDiagnosaSekunder8.getText(),
                    DiagnosaS9.getText(),  KodeDiagnosaSekunder9.getText(),
                    DiagnosaS10.getText(), KodeDiagnosaSekunder10.getText(),
                    // Prosedur Utama
                    Prosedur.getText(), KodeProsedurUtama.getText(),
                    // Prosedur Sekunder 1-20
                    ProsedurS1.getText(),  KodeProsedurSekunder1.getText(),
                    ProsedurS2.getText(),  KodeProsedurSekunder2.getText(),
                    ProsedurS3.getText(),  KodeProsedurSekunder3.getText(),
                    ProsedurS4.getText(),  KodeProsedurSekunder4.getText(),
                    ProsedurS5.getText(),  KodeProsedurSekunder5.getText(),
                    ProsedurS6.getText(),  KodeProsedurSekunder6.getText(),
                    ProsedurS7.getText(),  KodeProsedurSekunder7.getText(),
                    ProsedurS8.getText(),  KodeProsedurSekunder8.getText(),
                    ProsedurS9.getText(),  KodeProsedurSekunder9.getText(),
                    ProsedurS10.getText(), KodeProsedurSekunder10.getText(),
                    ProsedurS11.getText(), KodeProsedurSekunder11.getText(),
                    ProsedurS12.getText(), KodeProsedurSekunder12.getText(),
                    ProsedurS13.getText(), KodeProsedurSekunder13.getText(),
                    ProsedurS14.getText(), KodeProsedurSekunder14.getText(),
                    ProsedurS15.getText(), KodeProsedurSekunder15.getText(),
                    ProsedurS16.getText(), KodeProsedurSekunder16.getText(),
                    ProsedurS17.getText(), KodeProsedurSekunder17.getText(),
                    ProsedurS18.getText(), KodeProsedurSekunder18.getText(),
                    ProsedurS19.getText(), KodeProsedurSekunder19.getText(),
                    ProsedurS20.getText(), KodeProsedurSekunder20.getText(),
                })==true){
                tabMode.addRow(new String[]{
                    NoRw.getText(),NoRM.getText(),NmPasien.getText(),TglLahir.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                    KdDokter.getText(),NmDokter.getText(),NIP.getText(),NamaPetugas.getText(),Penyebab.getText(),PA.getText(),JenisOperasi.getSelectedItem().toString(),
                    Diagnosa.getText(),DiagnosaUtama.getText(),KodeDiagnosaUtama.getText(),
                    DiagnosaS1.getText(),DiagnosaSekunder1.getText(),KodeDiagnosaSekunder1.getText(),
                    DiagnosaS2.getText(),DiagnosaSekunder2.getText(),KodeDiagnosaSekunder2.getText(),
                    DiagnosaS3.getText(),DiagnosaSekunder3.getText(),KodeDiagnosaSekunder3.getText(),
                    DiagnosaS4.getText(),DiagnosaSekunder4.getText(),KodeDiagnosaSekunder4.getText(),                    
                    DiagnosaS5.getText(),DiagnosaSekunder5.getText(),KodeDiagnosaSekunder5.getText(),
                    DiagnosaS6.getText(),DiagnosaSekunder6.getText(),KodeDiagnosaSekunder6.getText(),
                    DiagnosaS7.getText(),DiagnosaSekunder7.getText(),KodeDiagnosaSekunder7.getText(),
                    DiagnosaS8.getText(),DiagnosaSekunder8.getText(),KodeDiagnosaSekunder8.getText(),
                    DiagnosaS9.getText(),DiagnosaSekunder9.getText(),KodeDiagnosaSekunder9.getText(),
                    DiagnosaS10.getText(),DiagnosaSekunder10.getText(),KodeDiagnosaSekunder10.getText(),                    
                    Prosedur.getText(),ProsedurUtama.getText(),KodeProsedurUtama.getText(),
                    ProsedurS1.getText(),ProsedurSekunder1.getText(),KodeProsedurSekunder1.getText(),
                    ProsedurS2.getText(),ProsedurSekunder2.getText(),KodeProsedurSekunder2.getText(),
                    ProsedurS3.getText(),ProsedurSekunder3.getText(),KodeProsedurSekunder3.getText(),
                    ProsedurS4.getText(),ProsedurSekunder4.getText(),KodeProsedurSekunder4.getText(),
                    ProsedurS5.getText(),ProsedurSekunder5.getText(),KodeProsedurSekunder5.getText(),
                    ProsedurS6.getText(),ProsedurSekunder6.getText(),KodeProsedurSekunder6.getText(),
                    ProsedurS7.getText(),ProsedurSekunder7.getText(),KodeProsedurSekunder7.getText(),
                    ProsedurS8.getText(),ProsedurSekunder8.getText(),KodeProsedurSekunder8.getText(),
                    ProsedurS9.getText(),ProsedurSekunder9.getText(),KodeProsedurSekunder9.getText(),
                    ProsedurS10.getText(),ProsedurSekunder10.getText(),KodeProsedurSekunder10.getText(),
                    ProsedurS11.getText(),ProsedurSekunder11.getText(),KodeProsedurSekunder11.getText(),
                    ProsedurS12.getText(),ProsedurSekunder12.getText(),KodeProsedurSekunder12.getText(),
                    ProsedurS13.getText(),ProsedurSekunder13.getText(),KodeProsedurSekunder13.getText(),
                    ProsedurS14.getText(),ProsedurSekunder14.getText(),KodeProsedurSekunder14.getText(),
                    ProsedurS15.getText(),ProsedurSekunder15.getText(),KodeProsedurSekunder15.getText(),
                    ProsedurS16.getText(),ProsedurSekunder16.getText(),KodeProsedurSekunder16.getText(),
                    ProsedurS17.getText(),ProsedurSekunder17.getText(),KodeProsedurSekunder17.getText(),
                    ProsedurS18.getText(),ProsedurSekunder18.getText(),KodeProsedurSekunder18.getText(),
                    ProsedurS19.getText(),ProsedurSekunder19.getText(),KodeProsedurSekunder19.getText(),
                    ProsedurS20.getText(),ProsedurSekunder20.getText(),KodeProsedurSekunder20.getText(),
                });
                emptTeks();
                LCount.setText(""+tabMode.getRowCount());
            }  
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnSimpanActionPerformed(null);
        } else {
            //Valid.pindah(evt,Catatan,BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
}//GEN-LAST:event_BtnBatalActionPerformed

    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBatalKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            emptTeks();
        } else {
            Valid.pindah(evt, BtnSimpan, BtnHapus);
        }
}//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        if (tbObat.getSelectedRow() > -1) {

            String kodeLogin   = akses.getkode();
            String namaDokter  = Sequel.CariDokter(kodeLogin);
            String namaPetugas = Sequel.CariPetugas(kodeLogin);

            if (kodeLogin.equals("Admin Utama")) {
                // ADMIN UTAMA - bisa hapus semua data
                hapus();

            } else if (namaDokter != null && !namaDokter.isEmpty()) {
                // ===== LOGIN SEBAGAI DOKTER =====
                Object valDokter  = tbObat.getValueAt(tbObat.getSelectedRow(), 5);
                Object valPetugas = tbObat.getValueAt(tbObat.getSelectedRow(), 7);

                String kodeDokterData = (valDokter  != null) ? valDokter.toString().trim()  : "";
                String kdPetugasData  = (valPetugas != null) ? valPetugas.toString().trim() : "";

                if (kodeLogin.equals(kodeDokterData)) {
                    if (kdPetugasData.equals("-") || kdPetugasData.isEmpty()) {
                        // Data BELUM dikoding - boleh dihapus
                        hapus();
                    } else {
                        // Data SUDAH dikoding - tidak boleh dihapus
                        JOptionPane.showMessageDialog(null,
                            "Data sudah dikoding oleh petugas!\n" +
                            "Data yang sudah dikoding tidak dapat dihapus.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Hanya bisa dihapus oleh dokter yang bersangkutan!",
                        "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
                }

            } else if (namaPetugas != null && !namaPetugas.isEmpty()) {
                // ===== LOGIN SEBAGAI PETUGAS =====
                JOptionPane.showMessageDialog(null,
                    "Petugas tidak memiliki hak akses untuk menghapus data!",
                    "Akses Ditolak", JOptionPane.ERROR_MESSAGE);

            } else {
                JOptionPane.showMessageDialog(null,
                    "User tidak memiliki akses untuk menghapus data!",
                    "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            JOptionPane.showMessageDialog(rootPane,
                "Silahkan pilih data terlebih dahulu!",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
        } 
}//GEN-LAST:event_BtnHapusActionPerformed

    private void hapus() {
        if(Sequel.queryu2tf("delete from data_sjp where no_rawat=?",1,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }
    
    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnHapusActionPerformed(null);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCari.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        }
}//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
       runBackground(() ->tampil());
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() ->tampil());
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            runBackground(() ->tampil());
            TCari.setText("");
        } else {
            Valid.pindah(evt, BtnCari, NmPasien);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbObatMouseClicked
        if (tabMode.getRowCount() != 0) {
            try {
                getData();
                isCek();
            } catch (java.lang.NullPointerException e) {

            }
        }
}//GEN-LAST:event_tbObatMouseClicked

    private void tbObatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbObatKeyPressed
        if (tabMode.getRowCount() != 0) {
            if ((evt.getKeyCode() == KeyEvent.VK_ENTER) || (evt.getKeyCode() == KeyEvent.VK_UP) || (evt.getKeyCode() == KeyEvent.VK_DOWN)) {
                try {
                    getData();
                    isCek();
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
}//GEN-LAST:event_tbObatKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        // Validasi input dasar
        if (NoRw.getText().trim().equals("") || NmPasien.getText().trim().equals("")) {
            Valid.textKosong(NoRw, "pasien");
        } else if (KdDokter.getText().trim().equals("") || NmDokter.getText().trim().equals("")) {
            Valid.textKosong(KdDokter, "Dokter");
        } else if (NIP.getText().trim().equals("") || NamaPetugas.getText().trim().equals("")) {
            Valid.textKosong(NIP, "Petugas");
        } else {
            if (tbObat.getSelectedRow() > -1) {

                String kodeLogin   = akses.getkode();
                String namaDokter  = Sequel.CariDokter(kodeLogin);
                String namaPetugas = Sequel.CariPetugas(kodeLogin);

                if (kodeLogin.equals("Admin Utama")) {
                    // ADMIN UTAMA - bisa edit semua data
                    ganti();

                } else if (namaDokter != null && !namaDokter.isEmpty()) {
                    // ===== LOGIN SEBAGAI DOKTER =====
                    Object valDokter  = tbObat.getValueAt(tbObat.getSelectedRow(), 5);
                    Object valPetugas = tbObat.getValueAt(tbObat.getSelectedRow(), 7);
                    Object valTanggal = tbObat.getValueAt(tbObat.getSelectedRow(), 4);

                    String kodeDokterData = (valDokter  != null) ? valDokter.toString().trim()  : "";
                    String kdPetugasData  = (valPetugas != null) ? valPetugas.toString().trim() : "";
                    String tanggalData    = (valTanggal != null) ? valTanggal.toString().trim() : "";

                    if (kodeLogin.equals(kodeDokterData)) {
                        // Cek batas waktu 48 jam
                        if (Sequel.cekTanggal48jam(tanggalData, Sequel.ambiltanggalsekarang())) {

                            // Validasi tanggal registrasi
                            if (TanggalRegistrasi.getText().equals("")) {
                                TanggalRegistrasi.setText(Sequel.cariIsi(
                                    "SELECT CONCAT(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) " +
                                    "FROM reg_periksa WHERE reg_periksa.no_rawat=?",
                                    NoRw.getText()));
                            }

                            String tanggalInput = Valid.SetTgl(Tanggal.getSelectedItem() + "") + " " +
                                                  Jam.getSelectedItem() + ":" +
                                                  Menit.getSelectedItem() + ":" +
                                                  Detik.getSelectedItem();

                            if (Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(), tanggalInput)) {
                                if (kdPetugasData.equals("-") || kdPetugasData.isEmpty()) {
                                    ganti();
                                } else {
                                    JOptionPane.showMessageDialog(null,
                                        "Data sudah dikoding oleh petugas!\n" +
                                        "Dokter hanya bisa mengubah data klinis.",
                                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
                                    ganti();
                                }
                            }

                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Data sudah melebihi batas waktu 48 jam!\nTidak dapat diubah.",
                                "Peringatan", JOptionPane.WARNING_MESSAGE);
                        }

                    } else {
                        JOptionPane.showMessageDialog(null,
                            "Hanya bisa diubah oleh dokter yang bersangkutan!",
                            "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
                    }

                } else if (namaPetugas != null && !namaPetugas.isEmpty()) {
                    // ===== LOGIN SEBAGAI PETUGAS =====
                    Object valDokter  = tbObat.getValueAt(tbObat.getSelectedRow(), 5);
                    Object valPetugas = tbObat.getValueAt(tbObat.getSelectedRow(), 7);

                    String kodeDokterData = (valDokter  != null) ? valDokter.toString().trim()  : "";
                    String kdPetugasData  = (valPetugas != null) ? valPetugas.toString().trim() : "";

                    if (kodeDokterData.isEmpty()) {
                        JOptionPane.showMessageDialog(null,
                            "Data belum diisi oleh dokter!\n" +
                            "Petugas hanya bisa mengisi data yang sudah diisi dokter.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                    } else {
                        if (kdPetugasData.equals("-") || kdPetugasData.isEmpty()) {
                            JOptionPane.showMessageDialog(null,
                                "Anda akan melakukan koding untuk pertama kali.\n" +
                                "Pastikan koding sudah benar.",
                                "Informasi", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                "Data sudah pernah dikoding.\nAnda akan merevisi koding.",
                                "Informasi", JOptionPane.INFORMATION_MESSAGE);
                        }
                        ganti();
                    }

                } else {
                    JOptionPane.showMessageDialog(null,
                        "User tidak memiliki akses untuk mengubah data!",
                        "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
                }

            } else {
                JOptionPane.showMessageDialog(rootPane,
                    "Silahkan pilih data terlebih dahulu!",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }//GEN-LAST:event_BtnEditActionPerformed

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnEditActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnHapus, BtnKeluar);
        }
    }//GEN-LAST:event_BtnEditKeyPressed

    private void btnProsedurS2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS2ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder2, ProsedurSekunder2);
    }//GEN-LAST:event_btnProsedurS2ActionPerformed

    private void KdDokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdDokterKeyPressed
        Valid.pindah(evt,TCari,Penyebab);
    }//GEN-LAST:event_KdDokterKeyPressed

    private void BtnDokterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokterActionPerformed
        if (dokter == null || !dokter.isDisplayable()) {
            dokter=new DlgCariDokter(null,false);
            dokter.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            dokter.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(dokter.getTable().getSelectedRow()!= -1){        
                         KdDokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),0).toString());
                         NmDokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),1).toString());
                    }  
                    BtnDokter.requestFocus();
                    dokter=null;
                }
            });
            dokter.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            dokter.setLocationRelativeTo(internalFrame1);
        }   
        if (dokter == null) return;
        dokter.isCek();
        if (dokter.isVisible()) {
            dokter.toFront();
            return;
        }
        dokter.setVisible(true);
    }//GEN-LAST:event_BtnDokterActionPerformed

    private void BtnDokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnDokterKeyPressed
        Valid.pindah(evt,TCari,Penyebab);
    }//GEN-LAST:event_BtnDokterKeyPressed

    private void TanggalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TanggalKeyPressed
        Valid.pindah(evt,TCari,Jam);
    }//GEN-LAST:event_TanggalKeyPressed

    private void JamKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JamKeyPressed
        Valid.pindah(evt,Tanggal,Menit);
    }//GEN-LAST:event_JamKeyPressed

    private void MenitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_MenitKeyPressed
        Valid.pindah(evt,Jam,Detik);
    }//GEN-LAST:event_MenitKeyPressed

    private void DetikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DetikKeyPressed
        Valid.pindah(evt,Menit,BtnDokter);
    }//GEN-LAST:event_DetikKeyPressed

    private void ProsedurSekunder1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder1KeyPressed
        Valid.pindah(evt,KodeProsedurUtama,KodeProsedurSekunder1);
    }//GEN-LAST:event_ProsedurSekunder1KeyPressed

    private void KodeProsedurSekunder1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder1KeyPressed
        Valid.pindah(evt,ProsedurSekunder1,ProsedurSekunder2);
    }//GEN-LAST:event_KodeProsedurSekunder1KeyPressed

    private void ProsedurSekunder2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder2KeyPressed
        Valid.pindah(evt,KodeProsedurSekunder1,KodeProsedurSekunder2);
    }//GEN-LAST:event_ProsedurSekunder2KeyPressed

    private void KodeProsedurSekunder2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder2KeyPressed
        Valid.pindah(evt,ProsedurSekunder2,ProsedurSekunder3);
    }//GEN-LAST:event_KodeProsedurSekunder2KeyPressed

    private void KodeProsedurSekunder3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder3KeyPressed
       Valid.pindah(evt,ProsedurSekunder3,ProsedurSekunder4);
    }//GEN-LAST:event_KodeProsedurSekunder3KeyPressed

    private void ProsedurSekunder3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder3KeyPressed
        Valid.pindah(evt,KodeProsedurSekunder2,KodeProsedurSekunder3);
    }//GEN-LAST:event_ProsedurSekunder3KeyPressed

    private void ProsedurSekunder4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder4KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder4KeyPressed

    private void KodeProsedurSekunder4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder4KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder4KeyPressed

    private void ProsedurSekunder5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder5KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder5KeyPressed

    private void KodeProsedurSekunder5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder5KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder5KeyPressed

    private void KodeProsedurSekunder6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder6KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder6KeyPressed

    private void ProsedurSekunder6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder6KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder6KeyPressed

    private void ProsedurSekunder7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder7KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder7KeyPressed

    private void KodeProsedurSekunder7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder7KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder7KeyPressed

    private void ProsedurSekunder8KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder8KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder8KeyPressed

    private void KodeProsedurSekunder8KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder8KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder8KeyPressed

    private void KodeProsedurSekunder9KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder9KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder9KeyPressed

    private void ProsedurSekunder9KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder9KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder9KeyPressed

    private void ProsedurSekunder10KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder10KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder10KeyPressed

    private void KodeProsedurSekunder10KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder10KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder10KeyPressed

    private void DiagnosaSekunder2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder2KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder1,KodeDiagnosaSekunder2);
    }//GEN-LAST:event_DiagnosaSekunder2KeyPressed

    private void DiagnosaUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaUtamaKeyPressed
       
    }//GEN-LAST:event_DiagnosaUtamaKeyPressed

    private void DiagnosaSekunder3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder3KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder2,KodeDiagnosaSekunder3);
    }//GEN-LAST:event_DiagnosaSekunder3KeyPressed

    private void DiagnosaSekunder4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder4KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder3,KodeDiagnosaSekunder4);
    }//GEN-LAST:event_DiagnosaSekunder4KeyPressed

    private void DiagnosaSekunder1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder1KeyPressed
        Valid.pindah(evt,KodeDiagnosaUtama,KodeDiagnosaSekunder1);
    }//GEN-LAST:event_DiagnosaSekunder1KeyPressed

    private void KodeDiagnosaUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaUtamaKeyPressed
        Valid.pindah(evt,DiagnosaUtama,DiagnosaSekunder1);
    }//GEN-LAST:event_KodeDiagnosaUtamaKeyPressed

    private void KodeDiagnosaSekunder1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder1KeyPressed
        Valid.pindah(evt,DiagnosaSekunder1,DiagnosaSekunder2);
    }//GEN-LAST:event_KodeDiagnosaSekunder1KeyPressed

    private void KodeDiagnosaSekunder2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder2KeyPressed
        Valid.pindah(evt,DiagnosaSekunder2,DiagnosaSekunder3);
    }//GEN-LAST:event_KodeDiagnosaSekunder2KeyPressed

    private void KodeDiagnosaSekunder3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder3KeyPressed
        Valid.pindah(evt,DiagnosaSekunder3,DiagnosaSekunder4);
    }//GEN-LAST:event_KodeDiagnosaSekunder3KeyPressed

    private void KodeDiagnosaSekunder4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder4KeyPressed
        Valid.pindah(evt,DiagnosaSekunder4,DiagnosaSekunder5);
    }//GEN-LAST:event_KodeDiagnosaSekunder4KeyPressed

    private void ProsedurUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurUtamaKeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder4,KodeProsedurUtama);
    }//GEN-LAST:event_ProsedurUtamaKeyPressed

    private void KodeProsedurUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurUtamaKeyPressed
        Valid.pindah(evt,ProsedurUtama,ProsedurSekunder1);
    }//GEN-LAST:event_KodeProsedurUtamaKeyPressed

    private void PAKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PAKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PAKeyPressed

    private void PenyebabKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PenyebabKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_PenyebabKeyPressed

    private void NIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NIPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NIPKeyPressed

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasActionPerformed
        petugas.emptTeks();
        petugas.isCek();
        petugas.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        petugas.setLocationRelativeTo(internalFrame1);
        petugas.setVisible(true);
    }//GEN-LAST:event_btnPetugasActionPerformed

    private void btnPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugasKeyPressed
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
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void DiagnosaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaKeyPressed

    private void DiagnosaS1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS1KeyPressed

    private void DiagnosaS2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS2KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS2KeyPressed

    private void DiagnosaS3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS3KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS3KeyPressed

    private void DiagnosaS4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS4KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS4KeyPressed

    private void ProsedurKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurKeyPressed

    private void ProsedurS1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS1KeyPressed

    private void ProsedurS2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS2KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS2KeyPressed

    private void btnDiagnosaUtamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaUtamaActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaUtama, DiagnosaUtama);
    }//GEN-LAST:event_btnDiagnosaUtamaActionPerformed

    private void btnDiagnosaSekunder1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder1ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder1, DiagnosaSekunder1);
    }//GEN-LAST:event_btnDiagnosaSekunder1ActionPerformed

    private void btnDiagnosaSekunder2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder2ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder2, DiagnosaSekunder2);
    }//GEN-LAST:event_btnDiagnosaSekunder2ActionPerformed

    private void btnDiagnosaSekunder3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder3ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder3, DiagnosaSekunder3);
    }//GEN-LAST:event_btnDiagnosaSekunder3ActionPerformed

    private void btnDiagnosaSekunder4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder4ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder4, DiagnosaSekunder4);
    }//GEN-LAST:event_btnDiagnosaSekunder4ActionPerformed

    private void btnProsedurUtamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurUtamaActionPerformed
        bukaDialogProsedur(KodeProsedurUtama, ProsedurUtama);
    }//GEN-LAST:event_btnProsedurUtamaActionPerformed

    private void btnProsedurS1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS1ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder1, ProsedurSekunder1);
    }//GEN-LAST:event_btnProsedurS1ActionPerformed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void btnProsedurS3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS3ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder3, ProsedurSekunder3);
    }//GEN-LAST:event_btnProsedurS3ActionPerformed

    private void ProsedurSekunder21KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder21KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder21KeyPressed

    private void ProsedurSekunder22KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder22KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder22KeyPressed

    private void ProsedurS3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS3KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS3KeyPressed

    private void btnProsedurS4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS4ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder4, ProsedurSekunder4);
    }//GEN-LAST:event_btnProsedurS4ActionPerformed

    private void ProsedurS4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS4KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS4KeyPressed

    private void ProsedurS5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS5KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS5KeyPressed

    private void btnProsedurS5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS5ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder5, ProsedurSekunder5);
    }//GEN-LAST:event_btnProsedurS5ActionPerformed

    private void ProsedurS6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS6KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS6KeyPressed

    private void btnProsedurS6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS6ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder6, ProsedurSekunder6);
    }//GEN-LAST:event_btnProsedurS6ActionPerformed

    private void ProsedurS7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS7KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS7KeyPressed

    private void btnProsedurS7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS7ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder7, ProsedurSekunder7);
    }//GEN-LAST:event_btnProsedurS7ActionPerformed

    private void ProsedurS8KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS8KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS8KeyPressed

    private void ProsedurS9KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS9KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS9KeyPressed

    private void ProsedurS10KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS10KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS10KeyPressed

    private void btnProsedurS8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS8ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder8, ProsedurSekunder8);
    }//GEN-LAST:event_btnProsedurS8ActionPerformed

    private void ProsedurS15KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS15KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS15KeyPressed

    private void ProsedurS14KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS14KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS14KeyPressed

    private void ProsedurS13KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS13KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS13KeyPressed

    private void ProsedurS12KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS12KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS12KeyPressed

    private void ProsedurS11KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS11KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS11KeyPressed

    private void ProsedurSekunder15KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder15KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder15KeyPressed

    private void KodeProsedurSekunder15KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder15KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder15KeyPressed

    private void KodeProsedurSekunder14KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder14KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder14KeyPressed

    private void ProsedurSekunder14KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder14KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder14KeyPressed

    private void KodeProsedurSekunder13KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder13KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder13KeyPressed

    private void ProsedurSekunder13KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder13KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder13KeyPressed

    private void ProsedurSekunder12KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder12KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder12KeyPressed

    private void KodeProsedurSekunder12KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder12KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder12KeyPressed

    private void KodeProsedurSekunder11KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder11KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder11KeyPressed

    private void ProsedurSekunder11KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder11KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder11KeyPressed

    private void btnProsedurS9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS9ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder9, ProsedurSekunder9);
    }//GEN-LAST:event_btnProsedurS9ActionPerformed

    private void btnProsedurS10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS10ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder10, ProsedurSekunder10);
    }//GEN-LAST:event_btnProsedurS10ActionPerformed

    private void btnProsedurS11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS11ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder11, ProsedurSekunder11);
    }//GEN-LAST:event_btnProsedurS11ActionPerformed

    private void btnProsedurS12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS12ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder12, ProsedurSekunder12);
    }//GEN-LAST:event_btnProsedurS12ActionPerformed

    private void btnProsedurS13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS13ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder13, ProsedurSekunder13);
    }//GEN-LAST:event_btnProsedurS13ActionPerformed

    private void btnProsedurS14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS14ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder14, ProsedurSekunder14);
    }//GEN-LAST:event_btnProsedurS14ActionPerformed

    private void btnProsedurS15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS15ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder15, ProsedurSekunder15);
    }//GEN-LAST:event_btnProsedurS15ActionPerformed

    private void ProsedurSekunder16KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder16KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder16KeyPressed

    private void KodeProsedurSekunder16KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder16KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder16KeyPressed

    private void KodeProsedurSekunder17KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder17KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder17KeyPressed

    private void ProsedurSekunder17KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder17KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder17KeyPressed

    private void ProsedurSekunder18KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder18KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder18KeyPressed

    private void KodeProsedurSekunder18KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder18KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder18KeyPressed

    private void ProsedurSekunder19KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder19KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder19KeyPressed

    private void KodeProsedurSekunder20KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder20KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder20KeyPressed

    private void ProsedurSekunder20KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder20KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder20KeyPressed

    private void ProsedurS16KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS16KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS16KeyPressed

    private void ProsedurS17KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS17KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS17KeyPressed

    private void ProsedurS18KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS18KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS18KeyPressed

    private void ProsedurS19KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS19KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS19KeyPressed

    private void ProsedurS20KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurS20KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurS20KeyPressed

    private void btnProsedurS16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS16ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder16, ProsedurSekunder16);
    }//GEN-LAST:event_btnProsedurS16ActionPerformed

    private void btnProsedurS17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS17ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder17, ProsedurSekunder17);
    }//GEN-LAST:event_btnProsedurS17ActionPerformed

    private void btnProsedurS18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS18ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder18, ProsedurSekunder18);
    }//GEN-LAST:event_btnProsedurS18ActionPerformed

    private void btnProsedurS19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS19ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder19, ProsedurSekunder19);
    }//GEN-LAST:event_btnProsedurS19ActionPerformed

    private void btnProsedurS20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProsedurS20ActionPerformed
        bukaDialogProsedur(KodeProsedurSekunder20, ProsedurSekunder20);
    }//GEN-LAST:event_btnProsedurS20ActionPerformed

    private void KodeProsedurSekunder19KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder19KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder19KeyPressed

    private void MnSJPRajalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnSJPRajalActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());
            param.put("logo",Sequel.cariGambar("select setting.logo from setting"));            
            
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),5).toString():finger)+"\n"+Valid.SetTgl3(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString())); 
           
            Valid.MyReportqry("SuratJaminanPelayananRajal.jasper","report","::[ Formulir SJP Rajal ]::",
                    "SELECT dp.no_rawat, rp.no_rkm_medis, rp.tgl_registrasi, rp.jam_reg, psn.nm_pasien, psn.jk, psn.no_ktp, psn.no_peserta, psn.tgl_lahir, dp.tanggal, " +
                    "concat(psn.alamat, ', ', kelurahan.nm_kel, ', ', kecamatan.nm_kec, ', ', kabupaten.nm_kab, ', ', propinsi.nm_prop) as alamat, " +
                    "dp.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek, dp.nip, petugas.nama, poliklinik.nm_poli, " +
                    "dp.penyebab,dp.pa,dp.jenis_operasi, " +
                    "dp.deskripsi_diagnosa_utama, dp.kd_diagnosa_utama, icd_utama.DESCRIPTION AS icd_utama_description, " +
                    "dp.deskripsi_diagnosa_sekunder1, dp.kd_diagnosa_sekunder1, icd_ds1.DESCRIPTION AS icd_ds1_description, " +
                    "dp.deskripsi_diagnosa_sekunder2, dp.kd_diagnosa_sekunder2, icd_ds2.DESCRIPTION AS icd_ds2_description, " +
                    "dp.deskripsi_diagnosa_sekunder3, dp.kd_diagnosa_sekunder3, icd_ds3.DESCRIPTION AS icd_ds3_description, " +
                    "dp.deskripsi_diagnosa_sekunder4, dp.kd_diagnosa_sekunder4, icd_ds4.DESCRIPTION AS icd_ds4_description, " +                            
                    "dp.deskripsi_diagnosa_sekunder5, dp.kd_diagnosa_sekunder5, icd_ds5.DESCRIPTION AS icd_ds5_description, " +
                    "dp.deskripsi_diagnosa_sekunder6, dp.kd_diagnosa_sekunder6, icd_ds6.DESCRIPTION AS icd_ds6_description, " +
                    "dp.deskripsi_diagnosa_sekunder7, dp.kd_diagnosa_sekunder7, icd_ds7.DESCRIPTION AS icd_ds7_description, " +
                    "dp.deskripsi_diagnosa_sekunder8, dp.kd_diagnosa_sekunder8, icd_ds8.DESCRIPTION AS icd_ds8_description, " +
                    "dp.deskripsi_diagnosa_sekunder9, dp.kd_diagnosa_sekunder9, icd_ds9.DESCRIPTION AS icd_ds9_description, " +
                    "dp.deskripsi_diagnosa_sekunder10, dp.kd_diagnosa_sekunder10, icd_ds10.DESCRIPTION AS icd_ds10_description, " +                            
                    "dp.deskripsi_prosedur_utama, dp.kd_prosedur_utama, icd_pu.DESCRIPTION AS icd_pu_description, " +
                    "dp.deskripsi_prosedur_sekunder1, dp.kd_prosedur_sekunder1, icd_ps1.DESCRIPTION AS icd_ps1_description, " +
                    "dp.deskripsi_prosedur_sekunder2, dp.kd_prosedur_sekunder2, icd_ps2.DESCRIPTION AS icd_ps2_description, " +
                    "dp.deskripsi_prosedur_sekunder3, dp.kd_prosedur_sekunder3, icd_ps3.DESCRIPTION AS icd_ps3_description, " +
                    "dp.deskripsi_prosedur_sekunder4, dp.kd_prosedur_sekunder4, icd_ps4.DESCRIPTION AS icd_ps4_description, " +
                    "dp.deskripsi_prosedur_sekunder5, dp.kd_prosedur_sekunder5, icd_ps5.DESCRIPTION AS icd_ps5_description, " +
                    "dp.deskripsi_prosedur_sekunder6, dp.kd_prosedur_sekunder6, icd_ps6.DESCRIPTION AS icd_ps6_description, " +
                    "dp.deskripsi_prosedur_sekunder7, dp.kd_prosedur_sekunder7, icd_ps7.DESCRIPTION AS icd_ps7_description, " +
                    "dp.deskripsi_prosedur_sekunder8, dp.kd_prosedur_sekunder8, icd_ps8.DESCRIPTION AS icd_ps8_description, " +
                    "dp.deskripsi_prosedur_sekunder9, dp.kd_prosedur_sekunder9, icd_ps9.DESCRIPTION AS icd_ps9_description, " +
                    "dp.deskripsi_prosedur_sekunder10, dp.kd_prosedur_sekunder10, icd_ps10.DESCRIPTION AS icd_ps10_description, " +
                    "dp.deskripsi_prosedur_sekunder11, dp.kd_prosedur_sekunder11, icd_ps11.DESCRIPTION AS icd_ps11_description, " +
                    "dp.deskripsi_prosedur_sekunder12, dp.kd_prosedur_sekunder12, icd_ps12.DESCRIPTION AS icd_ps12_description, " +
                    "dp.deskripsi_prosedur_sekunder13, dp.kd_prosedur_sekunder13, icd_ps13.DESCRIPTION AS icd_ps13_description, " +
                    "dp.deskripsi_prosedur_sekunder14, dp.kd_prosedur_sekunder14, icd_ps14.DESCRIPTION AS icd_ps14_description, " +
                    "dp.deskripsi_prosedur_sekunder15, dp.kd_prosedur_sekunder15, icd_ps15.DESCRIPTION AS icd_ps15_description, " +
                    "dp.deskripsi_prosedur_sekunder16, dp.kd_prosedur_sekunder16, icd_ps16.DESCRIPTION AS icd_ps16_description, " +
                    "dp.deskripsi_prosedur_sekunder17, dp.kd_prosedur_sekunder17, icd_ps17.DESCRIPTION AS icd_ps17_description, " +
                    "dp.deskripsi_prosedur_sekunder18, dp.kd_prosedur_sekunder18, icd_ps18.DESCRIPTION AS icd_ps18_description, " +
                    "dp.deskripsi_prosedur_sekunder19, dp.kd_prosedur_sekunder19, icd_ps19.DESCRIPTION AS icd_ps19_description, " +
                    "dp.deskripsi_prosedur_sekunder20, dp.kd_prosedur_sekunder20, icd_ps20.DESCRIPTION AS icd_ps20_description " +
                    "FROM data_sjp dp " +
                    "INNER JOIN reg_periksa rp ON dp.no_rawat = rp.no_rawat " +
                    "INNER JOIN pasien psn ON rp.no_rkm_medis = psn.no_rkm_medis " +
                    "INNER JOIN dokter ON dp.kd_dokter = dokter.kd_dokter " +
                    "INNER JOIN petugas ON dp.nip = petugas.nip " +
                    "INNER JOIN poliklinik on rp.kd_poli = poliklinik.kd_poli " +
                    "inner join kelurahan on psn.kd_kel = kelurahan.kd_kel " +
                    "inner join kecamatan on psn.kd_kec = kecamatan.kd_kec " +
                    "inner join kabupaten on psn.kd_kab = kabupaten.kd_kab " +
                    "inner join propinsi on psn.kd_prop = propinsi.kd_prop " +
                    "LEFT JOIN icd_idrg icd_utama ON dp.kd_diagnosa_utama = icd_utama.CODE " +
                    "LEFT JOIN icd_idrg icd_ds1 ON dp.kd_diagnosa_sekunder1 = icd_ds1.CODE " +
                    "LEFT JOIN icd_idrg icd_ds2 ON dp.kd_diagnosa_sekunder2 = icd_ds2.CODE " +
                    "LEFT JOIN icd_idrg icd_ds3 ON dp.kd_diagnosa_sekunder3 = icd_ds3.CODE " +
                    "LEFT JOIN icd_idrg icd_ds4 ON dp.kd_diagnosa_sekunder4 = icd_ds4.CODE " +  
                    "LEFT JOIN icd_idrg icd_ds5 ON dp.kd_diagnosa_sekunder5 = icd_ds5.CODE " +
                    "LEFT JOIN icd_idrg icd_ds6 ON dp.kd_diagnosa_sekunder6 = icd_ds6.CODE " +
                    "LEFT JOIN icd_idrg icd_ds7 ON dp.kd_diagnosa_sekunder7 = icd_ds7.CODE " +
                    "LEFT JOIN icd_idrg icd_ds8 ON dp.kd_diagnosa_sekunder8 = icd_ds8.CODE " +
                    "LEFT JOIN icd_idrg icd_ds9 ON dp.kd_diagnosa_sekunder9 = icd_ds9.CODE " +
                    "LEFT JOIN icd_idrg icd_ds10 ON dp.kd_diagnosa_sekunder10 = icd_ds10.CODE " + 
                    "LEFT JOIN icd_idrg icd_pu ON dp.kd_prosedur_utama = icd_pu.CODE " +
                    "LEFT JOIN icd_idrg icd_ps1 ON dp.kd_prosedur_sekunder1 = icd_ps1.CODE " +
                    "LEFT JOIN icd_idrg icd_ps2 ON dp.kd_prosedur_sekunder2 = icd_ps2.CODE " +
                    "LEFT JOIN icd_idrg icd_ps3 ON dp.kd_prosedur_sekunder3 = icd_ps3.CODE " +
                    "LEFT JOIN icd_idrg icd_ps4 ON dp.kd_prosedur_sekunder4 = icd_ps4.CODE " +
                    "LEFT JOIN icd_idrg icd_ps5 ON dp.kd_prosedur_sekunder5 = icd_ps5.CODE " +
                    "LEFT JOIN icd_idrg icd_ps6 ON dp.kd_prosedur_sekunder6 = icd_ps6.CODE " +
                    "LEFT JOIN icd_idrg icd_ps7 ON dp.kd_prosedur_sekunder7 = icd_ps7.CODE " +
                    "LEFT JOIN icd_idrg icd_ps8 ON dp.kd_prosedur_sekunder8 = icd_ps8.CODE " +
                    "LEFT JOIN icd_idrg icd_ps9 ON dp.kd_prosedur_sekunder9 = icd_ps9.CODE " +
                    "LEFT JOIN icd_idrg icd_ps10 ON dp.kd_prosedur_sekunder10 = icd_ps10.CODE " +
                    "LEFT JOIN icd_idrg icd_ps11 ON dp.kd_prosedur_sekunder11 = icd_ps11.CODE " +
                    "LEFT JOIN icd_idrg icd_ps12 ON dp.kd_prosedur_sekunder12 = icd_ps12.CODE " +
                    "LEFT JOIN icd_idrg icd_ps13 ON dp.kd_prosedur_sekunder13 = icd_ps13.CODE " +
                    "LEFT JOIN icd_idrg icd_ps14 ON dp.kd_prosedur_sekunder14 = icd_ps14.CODE " +
                    "LEFT JOIN icd_idrg icd_ps15 ON dp.kd_prosedur_sekunder15 = icd_ps15.CODE " +
                    "LEFT JOIN icd_idrg icd_ps16 ON dp.kd_prosedur_sekunder16 = icd_ps16.CODE " +
                    "LEFT JOIN icd_idrg icd_ps17 ON dp.kd_prosedur_sekunder17 = icd_ps17.CODE " +
                    "LEFT JOIN icd_idrg icd_ps18 ON dp.kd_prosedur_sekunder18 = icd_ps18.CODE " +
                    "LEFT JOIN icd_idrg icd_ps19 ON dp.kd_prosedur_sekunder19 = icd_ps19.CODE " +
                    "LEFT JOIN icd_idrg icd_ps20 ON dp.kd_prosedur_sekunder20 = icd_ps20.CODE " + 
                    "where rp.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnSJPRajalActionPerformed

    private void MnSJPRanapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnSJPRanapActionPerformed
         if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());
            param.put("logo",Sequel.cariGambar("select setting.logo from setting"));            
            
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),5).toString():finger)+"\n"+Valid.SetTgl3(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString())); 
           
            Valid.MyReportqry("SuratJaminanPelayananRanap.jasper","report","::[ Formulir SJP Rajal ]::",
                    "SELECT dp.no_rawat, rp.no_rkm_medis, rp.tgl_registrasi, rp.jam_reg, psn.nm_pasien, psn.jk, psn.no_ktp, psn.no_peserta, psn.tgl_lahir, dp.tanggal, " +
                    "concat(psn.alamat, ', ', kelurahan.nm_kel, ', ', kecamatan.nm_kec, ', ', kabupaten.nm_kab, ', ', propinsi.nm_prop) as alamat, " +
                    "dp.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek, dp.nip, petugas.nama, poliklinik.nm_poli, " +
                    "dp.penyebab,dp.pa,dp.jenis_operasi, " +
                    "dp.deskripsi_diagnosa_utama, dp.kd_diagnosa_utama, icd_utama.DESCRIPTION AS icd_utama_description, " +
                    "dp.deskripsi_diagnosa_sekunder1, dp.kd_diagnosa_sekunder1, icd_ds1.DESCRIPTION AS icd_ds1_description, " +
                    "dp.deskripsi_diagnosa_sekunder2, dp.kd_diagnosa_sekunder2, icd_ds2.DESCRIPTION AS icd_ds2_description, " +
                    "dp.deskripsi_diagnosa_sekunder3, dp.kd_diagnosa_sekunder3, icd_ds3.DESCRIPTION AS icd_ds3_description, " +
                    "dp.deskripsi_diagnosa_sekunder4, dp.kd_diagnosa_sekunder4, icd_ds4.DESCRIPTION AS icd_ds4_description, " +
                    "dp.deskripsi_diagnosa_sekunder5, dp.kd_diagnosa_sekunder5, icd_ds5.DESCRIPTION AS icd_ds5_description, " +
                    "dp.deskripsi_diagnosa_sekunder6, dp.kd_diagnosa_sekunder6, icd_ds6.DESCRIPTION AS icd_ds6_description, " +
                    "dp.deskripsi_diagnosa_sekunder7, dp.kd_diagnosa_sekunder7, icd_ds7.DESCRIPTION AS icd_ds7_description, " +
                    "dp.deskripsi_diagnosa_sekunder8, dp.kd_diagnosa_sekunder8, icd_ds8.DESCRIPTION AS icd_ds8_description, " +
                    "dp.deskripsi_diagnosa_sekunder9, dp.kd_diagnosa_sekunder9, icd_ds9.DESCRIPTION AS icd_ds9_description, " +
                    "dp.deskripsi_diagnosa_sekunder10, dp.kd_diagnosa_sekunder10, icd_ds10.DESCRIPTION AS icd_ds10_description, " +
                    "dp.deskripsi_prosedur_utama, dp.kd_prosedur_utama, icd_pu.DESCRIPTION AS icd_pu_description, " +
                    "dp.deskripsi_prosedur_sekunder1, dp.kd_prosedur_sekunder1, icd_ps1.DESCRIPTION AS icd_ps1_description, " +
                    "dp.deskripsi_prosedur_sekunder2, dp.kd_prosedur_sekunder2, icd_ps2.DESCRIPTION AS icd_ps2_description, " +
                    "dp.deskripsi_prosedur_sekunder3, dp.kd_prosedur_sekunder3, icd_ps3.DESCRIPTION AS icd_ps3_description, " +
                    "dp.deskripsi_prosedur_sekunder4, dp.kd_prosedur_sekunder4, icd_ps4.DESCRIPTION AS icd_ps4_description, " +
                    "dp.deskripsi_prosedur_sekunder5, dp.kd_prosedur_sekunder5, icd_ps5.DESCRIPTION AS icd_ps5_description, " +
                    "dp.deskripsi_prosedur_sekunder6, dp.kd_prosedur_sekunder6, icd_ps6.DESCRIPTION AS icd_ps6_description, " +
                    "dp.deskripsi_prosedur_sekunder7, dp.kd_prosedur_sekunder7, icd_ps7.DESCRIPTION AS icd_ps7_description, " +
                    "dp.deskripsi_prosedur_sekunder8, dp.kd_prosedur_sekunder8, icd_ps8.DESCRIPTION AS icd_ps8_description, " +
                    "dp.deskripsi_prosedur_sekunder9, dp.kd_prosedur_sekunder9, icd_ps9.DESCRIPTION AS icd_ps9_description, " +
                    "dp.deskripsi_prosedur_sekunder10, dp.kd_prosedur_sekunder10, icd_ps10.DESCRIPTION AS icd_ps10_description, " +
                    "dp.deskripsi_prosedur_sekunder11, dp.kd_prosedur_sekunder11, icd_ps11.DESCRIPTION AS icd_ps11_description, " +
                    "dp.deskripsi_prosedur_sekunder12, dp.kd_prosedur_sekunder12, icd_ps12.DESCRIPTION AS icd_ps12_description, " +
                    "dp.deskripsi_prosedur_sekunder13, dp.kd_prosedur_sekunder13, icd_ps13.DESCRIPTION AS icd_ps13_description, " +
                    "dp.deskripsi_prosedur_sekunder14, dp.kd_prosedur_sekunder14, icd_ps14.DESCRIPTION AS icd_ps14_description, " +
                    "dp.deskripsi_prosedur_sekunder15, dp.kd_prosedur_sekunder15, icd_ps15.DESCRIPTION AS icd_ps15_description, " +
                    "dp.deskripsi_prosedur_sekunder16, dp.kd_prosedur_sekunder16, icd_ps16.DESCRIPTION AS icd_ps16_description, " +
                    "dp.deskripsi_prosedur_sekunder17, dp.kd_prosedur_sekunder17, icd_ps17.DESCRIPTION AS icd_ps17_description, " +
                    "dp.deskripsi_prosedur_sekunder18, dp.kd_prosedur_sekunder18, icd_ps18.DESCRIPTION AS icd_ps18_description, " +
                    "dp.deskripsi_prosedur_sekunder19, dp.kd_prosedur_sekunder19, icd_ps19.DESCRIPTION AS icd_ps19_description, " +
                    "dp.deskripsi_prosedur_sekunder20, dp.kd_prosedur_sekunder20, icd_ps20.DESCRIPTION AS icd_ps20_description, " +
                    "bridging_sep.klsrawat, " +
                    "ki.kd_kamar, bangsal.nm_bangsal, ki.stts_pulang, ki.tgl_keluar, ki.jam_keluar, " +
                    "ki.lama AS lama_rawat " +
                    "FROM data_sjp dp " +
                    "INNER JOIN reg_periksa rp ON dp.no_rawat = rp.no_rawat " +
                    "INNER JOIN pasien psn ON rp.no_rkm_medis = psn.no_rkm_medis " +
                    "INNER JOIN dokter ON dp.kd_dokter = dokter.kd_dokter " +
                    "INNER JOIN petugas ON dp.nip = petugas.nip " +
                    "INNER JOIN poliklinik on rp.kd_poli = poliklinik.kd_poli " +
                    "inner join kelurahan on psn.kd_kel = kelurahan.kd_kel " +
                    "inner join kecamatan on psn.kd_kec = kecamatan.kd_kec " +
                    "inner join kabupaten on psn.kd_kab = kabupaten.kd_kab " +
                    "inner join propinsi on psn.kd_prop = propinsi.kd_prop " +
                    "LEFT JOIN bridging_sep on rp.no_rawat = bridging_sep.no_rawat " +
                    "LEFT JOIN ( " +
                    "    SELECT kamar_inap.no_rawat, kamar_inap.kd_kamar, kamar_inap.stts_pulang, " +
                    "           kamar_inap.tgl_keluar, kamar_inap.jam_keluar, kamar_inap.lama " +
                    "    FROM kamar_inap " +
                    "    WHERE (kamar_inap.no_rawat, kamar_inap.tgl_keluar, kamar_inap.jam_keluar) IN ( " +
                    "        SELECT no_rawat, MAX(tgl_keluar), MAX(jam_keluar) " +
                    "        FROM kamar_inap " +
                    "        GROUP BY no_rawat " +
                    "    ) " +
                    ") ki ON rp.no_rawat = ki.no_rawat " +
                    "LEFT JOIN kamar ON ki.kd_kamar = kamar.kd_kamar " +
                    "LEFT JOIN bangsal ON kamar.kd_bangsal = bangsal.kd_bangsal " +
                    "LEFT JOIN icd_idrg icd_utama ON dp.kd_diagnosa_utama = icd_utama.CODE " +
                    "LEFT JOIN icd_idrg icd_ds1 ON dp.kd_diagnosa_sekunder1 = icd_ds1.CODE " +
                    "LEFT JOIN icd_idrg icd_ds2 ON dp.kd_diagnosa_sekunder2 = icd_ds2.CODE " +
                    "LEFT JOIN icd_idrg icd_ds3 ON dp.kd_diagnosa_sekunder3 = icd_ds3.CODE " +
                    "LEFT JOIN icd_idrg icd_ds4 ON dp.kd_diagnosa_sekunder4 = icd_ds4.CODE " +
                    "LEFT JOIN icd_idrg icd_ds5 ON dp.kd_diagnosa_sekunder5 = icd_ds5.CODE " +
                    "LEFT JOIN icd_idrg icd_ds6 ON dp.kd_diagnosa_sekunder6 = icd_ds6.CODE " +
                    "LEFT JOIN icd_idrg icd_ds7 ON dp.kd_diagnosa_sekunder7 = icd_ds7.CODE " +
                    "LEFT JOIN icd_idrg icd_ds8 ON dp.kd_diagnosa_sekunder8 = icd_ds8.CODE " +
                    "LEFT JOIN icd_idrg icd_ds9 ON dp.kd_diagnosa_sekunder9 = icd_ds9.CODE " +
                    "LEFT JOIN icd_idrg icd_ds10 ON dp.kd_diagnosa_sekunder10 = icd_ds10.CODE " +
                    "LEFT JOIN icd_idrg icd_pu ON dp.kd_prosedur_utama = icd_pu.CODE " +
                    "LEFT JOIN icd_idrg icd_ps1 ON dp.kd_prosedur_sekunder1 = icd_ps1.CODE " +
                    "LEFT JOIN icd_idrg icd_ps2 ON dp.kd_prosedur_sekunder2 = icd_ps2.CODE " +
                    "LEFT JOIN icd_idrg icd_ps3 ON dp.kd_prosedur_sekunder3 = icd_ps3.CODE " +
                    "LEFT JOIN icd_idrg icd_ps4 ON dp.kd_prosedur_sekunder4 = icd_ps4.CODE " +
                    "LEFT JOIN icd_idrg icd_ps5 ON dp.kd_prosedur_sekunder5 = icd_ps5.CODE " +
                    "LEFT JOIN icd_idrg icd_ps6 ON dp.kd_prosedur_sekunder6 = icd_ps6.CODE " +
                    "LEFT JOIN icd_idrg icd_ps7 ON dp.kd_prosedur_sekunder7 = icd_ps7.CODE " +
                    "LEFT JOIN icd_idrg icd_ps8 ON dp.kd_prosedur_sekunder8 = icd_ps8.CODE " +
                    "LEFT JOIN icd_idrg icd_ps9 ON dp.kd_prosedur_sekunder9 = icd_ps9.CODE " +
                    "LEFT JOIN icd_idrg icd_ps10 ON dp.kd_prosedur_sekunder10 = icd_ps10.CODE " +
                    "LEFT JOIN icd_idrg icd_ps11 ON dp.kd_prosedur_sekunder11 = icd_ps11.CODE " +
                    "LEFT JOIN icd_idrg icd_ps12 ON dp.kd_prosedur_sekunder12 = icd_ps12.CODE " +
                    "LEFT JOIN icd_idrg icd_ps13 ON dp.kd_prosedur_sekunder13 = icd_ps13.CODE " +
                    "LEFT JOIN icd_idrg icd_ps14 ON dp.kd_prosedur_sekunder14 = icd_ps14.CODE " +
                    "LEFT JOIN icd_idrg icd_ps15 ON dp.kd_prosedur_sekunder15 = icd_ps15.CODE " +
                    "LEFT JOIN icd_idrg icd_ps16 ON dp.kd_prosedur_sekunder16 = icd_ps16.CODE " +
                    "LEFT JOIN icd_idrg icd_ps17 ON dp.kd_prosedur_sekunder17 = icd_ps17.CODE " +
                    "LEFT JOIN icd_idrg icd_ps18 ON dp.kd_prosedur_sekunder18 = icd_ps18.CODE " +
                    "LEFT JOIN icd_idrg icd_ps19 ON dp.kd_prosedur_sekunder19 = icd_ps19.CODE " +
                    "LEFT JOIN icd_idrg icd_ps20 ON dp.kd_prosedur_sekunder20 = icd_ps20.CODE " + 
                    "where rp.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"'",param);
        }
    }//GEN-LAST:event_MnSJPRanapActionPerformed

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

    private void DiagnosaSekunder5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder5KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder4,KodeDiagnosaSekunder5);
    }//GEN-LAST:event_DiagnosaSekunder5KeyPressed

    private void DiagnosaSekunder6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder6KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder5,KodeDiagnosaSekunder6);
    }//GEN-LAST:event_DiagnosaSekunder6KeyPressed

    private void DiagnosaSekunder7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder7KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder6,KodeDiagnosaSekunder7);
    }//GEN-LAST:event_DiagnosaSekunder7KeyPressed

    private void DiagnosaSekunder8KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder8KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder7,KodeDiagnosaSekunder8);
    }//GEN-LAST:event_DiagnosaSekunder8KeyPressed

    private void KodeDiagnosaSekunder5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder5KeyPressed
        Valid.pindah(evt,DiagnosaSekunder4,DiagnosaSekunder6);
    }//GEN-LAST:event_KodeDiagnosaSekunder5KeyPressed

    private void KodeDiagnosaSekunder6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder6KeyPressed
        Valid.pindah(evt,DiagnosaSekunder5,DiagnosaSekunder7);
    }//GEN-LAST:event_KodeDiagnosaSekunder6KeyPressed

    private void KodeDiagnosaSekunder7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder7KeyPressed
        Valid.pindah(evt,DiagnosaSekunder6,DiagnosaSekunder8);
    }//GEN-LAST:event_KodeDiagnosaSekunder7KeyPressed

    private void KodeDiagnosaSekunder8KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder8KeyPressed
        Valid.pindah(evt,DiagnosaSekunder7,DiagnosaSekunder9);
    }//GEN-LAST:event_KodeDiagnosaSekunder8KeyPressed

    private void DiagnosaS5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS5KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS5KeyPressed

    private void DiagnosaS6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS6KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS6KeyPressed

    private void DiagnosaS7KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS7KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS7KeyPressed

    private void DiagnosaS8KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS8KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS8KeyPressed

    private void btnDiagnosaSekunder5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder5ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder5, DiagnosaSekunder5);
    }//GEN-LAST:event_btnDiagnosaSekunder5ActionPerformed

    private void btnDiagnosaSekunder6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder6ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder6, DiagnosaSekunder6);
    }//GEN-LAST:event_btnDiagnosaSekunder6ActionPerformed

    private void btnDiagnosaSekunder7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder7ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder7, DiagnosaSekunder7);
    }//GEN-LAST:event_btnDiagnosaSekunder7ActionPerformed

    private void btnDiagnosaSekunder8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder8ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder8, DiagnosaSekunder8);
    }//GEN-LAST:event_btnDiagnosaSekunder8ActionPerformed

    private void DiagnosaSekunder9KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder9KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder8,KodeDiagnosaSekunder9);
    }//GEN-LAST:event_DiagnosaSekunder9KeyPressed

    private void DiagnosaSekunder10KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder10KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder9,KodeDiagnosaSekunder10);
    }//GEN-LAST:event_DiagnosaSekunder10KeyPressed

    private void KodeDiagnosaSekunder9KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder9KeyPressed
        Valid.pindah(evt,DiagnosaSekunder8,DiagnosaSekunder10);
    }//GEN-LAST:event_KodeDiagnosaSekunder9KeyPressed

    private void KodeDiagnosaSekunder10KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeDiagnosaSekunder10KeyPressed
        Valid.pindah(evt,DiagnosaSekunder9,ProsedurUtama);
    }//GEN-LAST:event_KodeDiagnosaSekunder10KeyPressed

    private void DiagnosaS9KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS9KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS9KeyPressed

    private void DiagnosaS10KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaS10KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_DiagnosaS10KeyPressed

    private void btnDiagnosaSekunder9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder9ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder9, DiagnosaSekunder9);
    }//GEN-LAST:event_btnDiagnosaSekunder9ActionPerformed

    private void btnDiagnosaSekunder10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder10ActionPerformed
        bukaDialogDiagnosa(KodeDiagnosaSekunder10, DiagnosaSekunder10);
    }//GEN-LAST:event_btnDiagnosaSekunder10ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgDataSjp dialog = new DlgDataSjp(new javax.swing.JFrame(), true);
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
    private widget.Button BtnDokter;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkKejadian;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Detik;
    private widget.TextBox Diagnosa;
    private widget.TextBox DiagnosaS1;
    private widget.TextBox DiagnosaS10;
    private widget.TextBox DiagnosaS2;
    private widget.TextBox DiagnosaS3;
    private widget.TextBox DiagnosaS4;
    private widget.TextBox DiagnosaS5;
    private widget.TextBox DiagnosaS6;
    private widget.TextBox DiagnosaS7;
    private widget.TextBox DiagnosaS8;
    private widget.TextBox DiagnosaS9;
    private widget.TextBox DiagnosaSekunder1;
    private widget.TextBox DiagnosaSekunder10;
    private widget.TextBox DiagnosaSekunder2;
    private widget.TextBox DiagnosaSekunder3;
    private widget.TextBox DiagnosaSekunder4;
    private widget.TextBox DiagnosaSekunder5;
    private widget.TextBox DiagnosaSekunder6;
    private widget.TextBox DiagnosaSekunder7;
    private widget.TextBox DiagnosaSekunder8;
    private widget.TextBox DiagnosaSekunder9;
    private widget.TextBox DiagnosaUtama;
    private widget.PanelBiasa FormInput;
    private widget.ComboBox Jam;
    private widget.ComboBox JenisOperasi;
    private widget.TextBox KdDokter;
    private widget.TextBox KodeDiagnosaSekunder1;
    private widget.TextBox KodeDiagnosaSekunder10;
    private widget.TextBox KodeDiagnosaSekunder2;
    private widget.TextBox KodeDiagnosaSekunder3;
    private widget.TextBox KodeDiagnosaSekunder4;
    private widget.TextBox KodeDiagnosaSekunder5;
    private widget.TextBox KodeDiagnosaSekunder6;
    private widget.TextBox KodeDiagnosaSekunder7;
    private widget.TextBox KodeDiagnosaSekunder8;
    private widget.TextBox KodeDiagnosaSekunder9;
    private widget.TextBox KodeDiagnosaUtama;
    private widget.TextBox KodeProsedurSekunder1;
    private widget.TextBox KodeProsedurSekunder10;
    private widget.TextBox KodeProsedurSekunder11;
    private widget.TextBox KodeProsedurSekunder12;
    private widget.TextBox KodeProsedurSekunder13;
    private widget.TextBox KodeProsedurSekunder14;
    private widget.TextBox KodeProsedurSekunder15;
    private widget.TextBox KodeProsedurSekunder16;
    private widget.TextBox KodeProsedurSekunder17;
    private widget.TextBox KodeProsedurSekunder18;
    private widget.TextBox KodeProsedurSekunder19;
    private widget.TextBox KodeProsedurSekunder2;
    private widget.TextBox KodeProsedurSekunder20;
    private widget.TextBox KodeProsedurSekunder3;
    private widget.TextBox KodeProsedurSekunder4;
    private widget.TextBox KodeProsedurSekunder5;
    private widget.TextBox KodeProsedurSekunder6;
    private widget.TextBox KodeProsedurSekunder7;
    private widget.TextBox KodeProsedurSekunder8;
    private widget.TextBox KodeProsedurSekunder9;
    private widget.TextBox KodeProsedurUtama;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnSJPRajal;
    private javax.swing.JMenuItem MnSJPRanap;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private widget.TextBox NmDokter;
    private widget.TextBox NmPasien;
    private widget.TextBox NoRM;
    private widget.TextBox NoRw;
    private widget.TextBox PA;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox Penyebab;
    private widget.TextBox Prosedur;
    private widget.TextBox ProsedurS1;
    private widget.TextBox ProsedurS10;
    private widget.TextBox ProsedurS11;
    private widget.TextBox ProsedurS12;
    private widget.TextBox ProsedurS13;
    private widget.TextBox ProsedurS14;
    private widget.TextBox ProsedurS15;
    private widget.TextBox ProsedurS16;
    private widget.TextBox ProsedurS17;
    private widget.TextBox ProsedurS18;
    private widget.TextBox ProsedurS19;
    private widget.TextBox ProsedurS2;
    private widget.TextBox ProsedurS20;
    private widget.TextBox ProsedurS3;
    private widget.TextBox ProsedurS4;
    private widget.TextBox ProsedurS5;
    private widget.TextBox ProsedurS6;
    private widget.TextBox ProsedurS7;
    private widget.TextBox ProsedurS8;
    private widget.TextBox ProsedurS9;
    private widget.TextBox ProsedurSekunder1;
    private widget.TextBox ProsedurSekunder10;
    private widget.TextBox ProsedurSekunder11;
    private widget.TextBox ProsedurSekunder12;
    private widget.TextBox ProsedurSekunder13;
    private widget.TextBox ProsedurSekunder14;
    private widget.TextBox ProsedurSekunder15;
    private widget.TextBox ProsedurSekunder16;
    private widget.TextBox ProsedurSekunder17;
    private widget.TextBox ProsedurSekunder18;
    private widget.TextBox ProsedurSekunder19;
    private widget.TextBox ProsedurSekunder2;
    private widget.TextBox ProsedurSekunder20;
    private widget.TextBox ProsedurSekunder21;
    private widget.TextBox ProsedurSekunder22;
    private widget.TextBox ProsedurSekunder3;
    private widget.TextBox ProsedurSekunder4;
    private widget.TextBox ProsedurSekunder5;
    private widget.TextBox ProsedurSekunder6;
    private widget.TextBox ProsedurSekunder7;
    private widget.TextBox ProsedurSekunder8;
    private widget.TextBox ProsedurSekunder9;
    private widget.TextBox ProsedurUtama;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.Button btnDiagnosaSekunder1;
    private widget.Button btnDiagnosaSekunder10;
    private widget.Button btnDiagnosaSekunder2;
    private widget.Button btnDiagnosaSekunder3;
    private widget.Button btnDiagnosaSekunder4;
    private widget.Button btnDiagnosaSekunder5;
    private widget.Button btnDiagnosaSekunder6;
    private widget.Button btnDiagnosaSekunder7;
    private widget.Button btnDiagnosaSekunder8;
    private widget.Button btnDiagnosaSekunder9;
    private widget.Button btnDiagnosaUtama;
    private widget.Button btnPetugas;
    private widget.Button btnProsedurS1;
    private widget.Button btnProsedurS10;
    private widget.Button btnProsedurS11;
    private widget.Button btnProsedurS12;
    private widget.Button btnProsedurS13;
    private widget.Button btnProsedurS14;
    private widget.Button btnProsedurS15;
    private widget.Button btnProsedurS16;
    private widget.Button btnProsedurS17;
    private widget.Button btnProsedurS18;
    private widget.Button btnProsedurS19;
    private widget.Button btnProsedurS2;
    private widget.Button btnProsedurS20;
    private widget.Button btnProsedurS3;
    private widget.Button btnProsedurS4;
    private widget.Button btnProsedurS5;
    private widget.Button btnProsedurS6;
    private widget.Button btnProsedurS7;
    private widget.Button btnProsedurS8;
    private widget.Button btnProsedurS9;
    private widget.Button btnProsedurUtama;
    private javax.swing.ButtonGroup buttonGroup1;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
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
    private widget.Label jLabel40;
    private widget.Label jLabel41;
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
    private widget.Label jLabel52;
    private widget.Label jLabel53;
    private widget.Label jLabel54;
    private widget.Label jLabel55;
    private widget.Label jLabel56;
    private widget.Label jLabel57;
    private widget.Label jLabel58;
    private widget.Label jLabel59;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.Label label10;
    private widget.Label label11;
    private widget.Label label12;
    private widget.Label label13;
    private widget.Label label14;
    private widget.Label label15;
    private widget.panelisi panelCari;
    private widget.panelisi panelGlass8;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT dp.no_rawat, rp.no_rkm_medis, psn.nm_pasien, psn.tgl_lahir, dp.tanggal, ")
               .append("dp.kd_dokter, dokter.nm_dokter, dp.nip, petugas.nama, ")
               .append("dp.penyebab, dp.pa, dp.jenis_operasi, ")
               .append("dp.deskripsi_diagnosa_utama, dp.kd_diagnosa_utama, ")
               .append("dp.deskripsi_diagnosa_sekunder1, dp.kd_diagnosa_sekunder1, ")
               .append("dp.deskripsi_diagnosa_sekunder2, dp.kd_diagnosa_sekunder2, ")
               .append("dp.deskripsi_diagnosa_sekunder3, dp.kd_diagnosa_sekunder3, ")
               .append("dp.deskripsi_diagnosa_sekunder4, dp.kd_diagnosa_sekunder4, ")
               .append("dp.deskripsi_diagnosa_sekunder5, dp.kd_diagnosa_sekunder5, ")
               .append("dp.deskripsi_diagnosa_sekunder6, dp.kd_diagnosa_sekunder6, ")
               .append("dp.deskripsi_diagnosa_sekunder7, dp.kd_diagnosa_sekunder7, ")
               .append("dp.deskripsi_diagnosa_sekunder8, dp.kd_diagnosa_sekunder8, ")
               .append("dp.deskripsi_diagnosa_sekunder9, dp.kd_diagnosa_sekunder9, ")
               .append("dp.deskripsi_diagnosa_sekunder10, dp.kd_diagnosa_sekunder10, ")
               .append("dp.deskripsi_prosedur_utama, dp.kd_prosedur_utama, ")
               .append("dp.deskripsi_prosedur_sekunder1, dp.kd_prosedur_sekunder1, ")
               .append("dp.deskripsi_prosedur_sekunder2, dp.kd_prosedur_sekunder2, ")
               .append("dp.deskripsi_prosedur_sekunder3, dp.kd_prosedur_sekunder3, ")
               .append("dp.deskripsi_prosedur_sekunder4, dp.kd_prosedur_sekunder4, ")
               .append("dp.deskripsi_prosedur_sekunder5, dp.kd_prosedur_sekunder5, ")
               .append("dp.deskripsi_prosedur_sekunder6, dp.kd_prosedur_sekunder6, ")
               .append("dp.deskripsi_prosedur_sekunder7, dp.kd_prosedur_sekunder7, ")
               .append("dp.deskripsi_prosedur_sekunder8, dp.kd_prosedur_sekunder8, ")
               .append("dp.deskripsi_prosedur_sekunder9, dp.kd_prosedur_sekunder9, ")
               .append("dp.deskripsi_prosedur_sekunder10, dp.kd_prosedur_sekunder10, ")
               .append("dp.deskripsi_prosedur_sekunder11, dp.kd_prosedur_sekunder11, ")
               .append("dp.deskripsi_prosedur_sekunder12, dp.kd_prosedur_sekunder12, ")
               .append("dp.deskripsi_prosedur_sekunder13, dp.kd_prosedur_sekunder13, ")
               .append("dp.deskripsi_prosedur_sekunder14, dp.kd_prosedur_sekunder14, ")
               .append("dp.deskripsi_prosedur_sekunder15, dp.kd_prosedur_sekunder15, ")
               .append("dp.deskripsi_prosedur_sekunder16, dp.kd_prosedur_sekunder16, ")
               .append("dp.deskripsi_prosedur_sekunder17, dp.kd_prosedur_sekunder17, ")
               .append("dp.deskripsi_prosedur_sekunder18, dp.kd_prosedur_sekunder18, ")
               .append("dp.deskripsi_prosedur_sekunder19, dp.kd_prosedur_sekunder19, ")
               .append("dp.deskripsi_prosedur_sekunder20, dp.kd_prosedur_sekunder20 ")
               .append("FROM data_sjp dp ")
               .append("INNER JOIN reg_periksa rp ON dp.no_rawat = rp.no_rawat ")
               .append("INNER JOIN pasien psn ON rp.no_rkm_medis = psn.no_rkm_medis ")
               .append("INNER JOIN dokter ON dp.kd_dokter = dokter.kd_dokter ")
               .append("INNER JOIN petugas ON dp.nip = petugas.nip ")
               .append("WHERE dp.tanggal BETWEEN ? AND ? ");

            String cari = TCari.getText().trim();
            if (!cari.equals("")) {
                sql.append("AND (dp.no_rawat LIKE ? OR rp.no_rkm_medis LIKE ? OR ")
                   .append("psn.nm_pasien LIKE ? OR dokter.nm_dokter LIKE ? OR petugas.nama LIKE ?) ");
            }
            sql.append("ORDER BY dp.tanggal");

            ps = koneksi.prepareStatement(sql.toString());
            ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + "") + " 00:00:00");
            ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + "") + " 23:59:59");

            if (!cari.equals("")) {
                String searchPattern = "%" + cari + "%";
                ps.setString(3, searchPattern);
                ps.setString(4, searchPattern);
                ps.setString(5, searchPattern);
                ps.setString(6, searchPattern);
                ps.setString(7, searchPattern);
            }

            // Cache untuk ICD descriptions - fetch sekali saja
            Map<String, String> icdCache = new HashMap<>();

            rs = ps.executeQuery();
            while (rs.next()) {
                // Ukuran: 12 (data utama) + 3 (diag utama) + 10*3 (diag sek) + 3 (pros utama) + 20*3 (pros sek)
                // = 12 + 3 + 30 + 3 + 60 = 108
                String[] rowData = new String[108];

                // Data utama [0-11]
                rowData[0]  = rs.getString("no_rawat");
                rowData[1]  = rs.getString("no_rkm_medis");
                rowData[2]  = rs.getString("nm_pasien");
                rowData[3]  = rs.getString("tgl_lahir");
                rowData[4]  = rs.getString("tanggal");
                rowData[5]  = rs.getString("kd_dokter");
                rowData[6]  = rs.getString("nm_dokter");
                rowData[7]  = rs.getString("nip");
                rowData[8]  = rs.getString("nama");
                rowData[9]  = rs.getString("penyebab");
                rowData[10] = rs.getString("pa");
                rowData[11] = rs.getString("jenis_operasi");

                // Diagnosa utama [12-14]
                rowData[12] = rs.getString("deskripsi_diagnosa_utama");
                String kdDiagUtama = rs.getString("kd_diagnosa_utama");
                rowData[13] = getICDDescription(kdDiagUtama, icdCache);
                rowData[14] = kdDiagUtama;

                // Diagnosa sekunder 1-10 [15-44], masing-masing 3 kolom: deskripsi, icd, kode
                int idx = 15;
                for (int i = 1; i <= 10; i++) {
                    rowData[idx++] = rs.getString("deskripsi_diagnosa_sekunder" + i);
                    String kode = rs.getString("kd_diagnosa_sekunder" + i);
                    rowData[idx++] = getICDDescription(kode, icdCache);
                    rowData[idx++] = kode;
                }
                // idx sekarang = 45

                // Prosedur utama [45-47]
                rowData[idx++] = rs.getString("deskripsi_prosedur_utama");
                String kdProsUtama = rs.getString("kd_prosedur_utama");
                rowData[idx++] = getICDDescription(kdProsUtama, icdCache);
                rowData[idx++] = kdProsUtama;
                // idx sekarang = 48

                // Prosedur sekunder 1-20 [48-107], masing-masing 3 kolom: deskripsi, icd, kode
                for (int i = 1; i <= 20; i++) {
                    rowData[idx++] = rs.getString("deskripsi_prosedur_sekunder" + i);
                    String kode = rs.getString("kd_prosedur_sekunder" + i);
                    rowData[idx++] = getICDDescription(kode, icdCache);
                    rowData[idx++] = kode;
                }
                // idx sekarang = 108

                tabMode.addRow(rowData);
            }

        } catch (SQLException e) {
            System.out.println("Notifikasi : " + e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e);
            }
        }
        LCount.setText("" + tabMode.getRowCount());
    }
    
    // Method helper untuk ambil ICD description dengan cache
    private String getICDDescription(String code, Map<String, String> cache) {
        if (code == null || code.trim().equals("")) {
            return "";
        }

        if (cache.containsKey(code)) {
            return cache.get(code);
        }

        String description = "";
        try {
            PreparedStatement psIcd = koneksi.prepareStatement(
                "SELECT DESCRIPTION FROM icd_idrg WHERE CODE = ? LIMIT 1"
            );
            psIcd.setString(1, code);
            ResultSet rsIcd = psIcd.executeQuery();
            if (rsIcd.next()) {
                description = rsIcd.getString("DESCRIPTION");
            }
            rsIcd.close();
            psIcd.close();
            cache.put(code, description);
        } catch (SQLException e) {
            System.out.println("Error fetching ICD: " + e);
        }

        return description;
    }

    public void emptTeks() {        
        // Data Operasi
        Penyebab.setText("");
        PA.setText("");
        JenisOperasi.setSelectedIndex(0);

        // Diagnosa Utama
        Diagnosa.setText("");
        DiagnosaUtama.setText("");
        KodeDiagnosaUtama.setText("");        

        // Diagnosa Sekunder
        clearDiagnosaSekunder();

        // Prosedur Utama
        Prosedur.setText("");
        ProsedurUtama.setText("");
        KodeProsedurUtama.setText("");
        
        // Prosedur Sekunder
        clearProsedurSekunder();
        
        // RESET field dokter dan petugas
        KdDokter.setText("");
        NmDokter.setText("");
        NIP.setText("");
        NamaPetugas.setText("");
        
        // PANGGIL isCek() untuk set default dokter/petugas sesuai login
        isCek();
        
        // Focus ke field pertama
        Penyebab.requestFocus();
    }
    
    private void clearDiagnosaSekunder() {
        // Diagnosa Sekunder 1-10
        DiagnosaS1.setText("");
        DiagnosaSekunder1.setText("");
        KodeDiagnosaSekunder1.setText("");
       
        DiagnosaS2.setText("");
        DiagnosaSekunder2.setText("");
        KodeDiagnosaSekunder2.setText("");

        DiagnosaS3.setText("");
        DiagnosaSekunder3.setText("");
        KodeDiagnosaSekunder3.setText("");

        DiagnosaS4.setText("");
        DiagnosaSekunder4.setText("");
        KodeDiagnosaSekunder4.setText("");
        
        DiagnosaS5.setText("");
        DiagnosaSekunder5.setText("");
        KodeDiagnosaSekunder5.setText("");
       
        DiagnosaS6.setText("");
        DiagnosaSekunder6.setText("");
        KodeDiagnosaSekunder6.setText("");

        DiagnosaS7.setText("");
        DiagnosaSekunder7.setText("");
        KodeDiagnosaSekunder7.setText("");

        DiagnosaS8.setText("");
        DiagnosaSekunder8.setText("");
        KodeDiagnosaSekunder8.setText("");
        
        DiagnosaS9.setText("");
        DiagnosaSekunder9.setText("");
        KodeDiagnosaSekunder9.setText("");

        DiagnosaS10.setText("");
        DiagnosaSekunder10.setText("");
        KodeDiagnosaSekunder10.setText("");
    }
    
    private void clearProsedurSekunder() {
        // Prosedur Sekunder 1-20
        ProsedurS1.setText(""); ProsedurSekunder1.setText(""); KodeProsedurSekunder1.setText("");
        ProsedurS2.setText(""); ProsedurSekunder2.setText(""); KodeProsedurSekunder2.setText("");
        ProsedurS3.setText(""); ProsedurSekunder3.setText(""); KodeProsedurSekunder3.setText("");
        ProsedurS4.setText(""); ProsedurSekunder4.setText(""); KodeProsedurSekunder4.setText("");
        ProsedurS5.setText(""); ProsedurSekunder5.setText(""); KodeProsedurSekunder5.setText("");
        ProsedurS6.setText(""); ProsedurSekunder6.setText(""); KodeProsedurSekunder6.setText("");
        ProsedurS7.setText(""); ProsedurSekunder7.setText(""); KodeProsedurSekunder7.setText("");
        ProsedurS8.setText(""); ProsedurSekunder8.setText(""); KodeProsedurSekunder8.setText("");
        ProsedurS9.setText(""); ProsedurSekunder9.setText(""); KodeProsedurSekunder9.setText("");
        ProsedurS10.setText(""); ProsedurSekunder10.setText(""); KodeProsedurSekunder10.setText("");
        ProsedurS11.setText(""); ProsedurSekunder11.setText(""); KodeProsedurSekunder11.setText("");
        ProsedurS12.setText(""); ProsedurSekunder12.setText(""); KodeProsedurSekunder12.setText("");
        ProsedurS13.setText(""); ProsedurSekunder13.setText(""); KodeProsedurSekunder13.setText("");
        ProsedurS14.setText(""); ProsedurSekunder14.setText(""); KodeProsedurSekunder14.setText("");
        ProsedurS15.setText(""); ProsedurSekunder15.setText(""); KodeProsedurSekunder15.setText("");
        ProsedurS16.setText(""); ProsedurSekunder16.setText(""); KodeProsedurSekunder16.setText("");
        ProsedurS17.setText(""); ProsedurSekunder17.setText(""); KodeProsedurSekunder17.setText("");
        ProsedurS18.setText(""); ProsedurSekunder18.setText(""); KodeProsedurSekunder18.setText("");
        ProsedurS19.setText(""); ProsedurSekunder19.setText(""); KodeProsedurSekunder19.setText("");
        ProsedurS20.setText(""); ProsedurSekunder20.setText(""); KodeProsedurSekunder20.setText("");
    }
    
    private void setComponentColorsByRole(String role) {
        Color warnaKuning = new Color(255, 255, 153); // Warna kuning
        Color warnaDefault = Color.WHITE; // Warna putih default

        if (role.equalsIgnoreCase("dokter")) {
            // Komponen yang KUNING untuk DOKTER
            JenisOperasi.setBackground(warnaKuning);
            Penyebab.setBackground(warnaKuning);
            PA.setBackground(warnaKuning);
            Diagnosa.setBackground(warnaKuning);

            // Diagnosa Sekunder 1-10
            DiagnosaS1.setBackground(warnaKuning);
            DiagnosaS2.setBackground(warnaKuning);
            DiagnosaS3.setBackground(warnaKuning);
            DiagnosaS4.setBackground(warnaKuning);
            DiagnosaS5.setBackground(warnaKuning);
            DiagnosaS6.setBackground(warnaKuning);
            DiagnosaS7.setBackground(warnaKuning);
            DiagnosaS8.setBackground(warnaKuning);
            DiagnosaS9.setBackground(warnaKuning);
            DiagnosaS10.setBackground(warnaKuning);
            
            Prosedur.setBackground(warnaKuning);

            // Prosedur Sekunder 1-20
            ProsedurS1.setBackground(warnaKuning);
            ProsedurS2.setBackground(warnaKuning);
            ProsedurS3.setBackground(warnaKuning);
            ProsedurS4.setBackground(warnaKuning);
            ProsedurS5.setBackground(warnaKuning);
            ProsedurS6.setBackground(warnaKuning);
            ProsedurS7.setBackground(warnaKuning);
            ProsedurS8.setBackground(warnaKuning);
            ProsedurS9.setBackground(warnaKuning);
            ProsedurS10.setBackground(warnaKuning);
            ProsedurS11.setBackground(warnaKuning);
            ProsedurS12.setBackground(warnaKuning);
            ProsedurS13.setBackground(warnaKuning);
            ProsedurS14.setBackground(warnaKuning);
            ProsedurS15.setBackground(warnaKuning);
            ProsedurS16.setBackground(warnaKuning);
            ProsedurS17.setBackground(warnaKuning);
            ProsedurS18.setBackground(warnaKuning);
            ProsedurS19.setBackground(warnaKuning);
            ProsedurS20.setBackground(warnaKuning);

            // Komponen lain tetap putih
            DiagnosaUtama.setBackground(warnaDefault);
            KodeDiagnosaUtama.setBackground(warnaDefault);

            DiagnosaSekunder1.setBackground(warnaDefault);
            KodeDiagnosaSekunder1.setBackground(warnaDefault);
            DiagnosaSekunder2.setBackground(warnaDefault);
            KodeDiagnosaSekunder2.setBackground(warnaDefault);
            DiagnosaSekunder3.setBackground(warnaDefault);
            KodeDiagnosaSekunder3.setBackground(warnaDefault);
            DiagnosaSekunder4.setBackground(warnaDefault);
            KodeDiagnosaSekunder4.setBackground(warnaDefault);
            DiagnosaSekunder5.setBackground(warnaDefault);
            KodeDiagnosaSekunder5.setBackground(warnaDefault);
            DiagnosaSekunder6.setBackground(warnaDefault);
            KodeDiagnosaSekunder6.setBackground(warnaDefault);
            DiagnosaSekunder7.setBackground(warnaDefault);
            KodeDiagnosaSekunder7.setBackground(warnaDefault);
            DiagnosaSekunder8.setBackground(warnaDefault);
            KodeDiagnosaSekunder8.setBackground(warnaDefault);
            DiagnosaSekunder9.setBackground(warnaDefault);
            KodeDiagnosaSekunder9.setBackground(warnaDefault);
            DiagnosaSekunder10.setBackground(warnaDefault);
            KodeDiagnosaSekunder10.setBackground(warnaDefault);
            
            ProsedurUtama.setBackground(warnaDefault);
            KodeProsedurUtama.setBackground(warnaDefault);

            ProsedurSekunder1.setBackground(warnaDefault);
            KodeProsedurSekunder1.setBackground(warnaDefault);
            ProsedurSekunder2.setBackground(warnaDefault);
            KodeProsedurSekunder2.setBackground(warnaDefault);
            ProsedurSekunder3.setBackground(warnaDefault);
            KodeProsedurSekunder3.setBackground(warnaDefault);
            ProsedurSekunder4.setBackground(warnaDefault);
            KodeProsedurSekunder4.setBackground(warnaDefault);
            ProsedurSekunder5.setBackground(warnaDefault);
            KodeProsedurSekunder5.setBackground(warnaDefault);
            ProsedurSekunder6.setBackground(warnaDefault);
            KodeProsedurSekunder6.setBackground(warnaDefault);
            ProsedurSekunder7.setBackground(warnaDefault);
            KodeProsedurSekunder7.setBackground(warnaDefault);
            ProsedurSekunder8.setBackground(warnaDefault);
            KodeProsedurSekunder8.setBackground(warnaDefault);
            ProsedurSekunder9.setBackground(warnaDefault);
            KodeProsedurSekunder9.setBackground(warnaDefault);
            ProsedurSekunder10.setBackground(warnaDefault);
            KodeProsedurSekunder10.setBackground(warnaDefault);
            ProsedurSekunder11.setBackground(warnaDefault);
            KodeProsedurSekunder11.setBackground(warnaDefault);
            ProsedurSekunder12.setBackground(warnaDefault);
            KodeProsedurSekunder12.setBackground(warnaDefault);
            ProsedurSekunder13.setBackground(warnaDefault);
            KodeProsedurSekunder13.setBackground(warnaDefault);
            ProsedurSekunder14.setBackground(warnaDefault);
            KodeProsedurSekunder14.setBackground(warnaDefault);
            ProsedurSekunder15.setBackground(warnaDefault);
            KodeProsedurSekunder15.setBackground(warnaDefault);
            ProsedurSekunder16.setBackground(warnaDefault);
            KodeProsedurSekunder16.setBackground(warnaDefault);
            ProsedurSekunder17.setBackground(warnaDefault);
            KodeProsedurSekunder17.setBackground(warnaDefault);
            ProsedurSekunder18.setBackground(warnaDefault);
            KodeProsedurSekunder18.setBackground(warnaDefault);
            ProsedurSekunder19.setBackground(warnaDefault);
            KodeProsedurSekunder19.setBackground(warnaDefault);
            ProsedurSekunder20.setBackground(warnaDefault);
            KodeProsedurSekunder20.setBackground(warnaDefault);

        } else if (role.equalsIgnoreCase("petugas")) {
            // Komponen yang PUTIH untuk PETUGAS (kebalikan dari dokter)
            JenisOperasi.setBackground(warnaDefault);
            Penyebab.setBackground(warnaDefault);
            PA.setBackground(warnaDefault);
            Diagnosa.setBackground(warnaDefault);

            DiagnosaS1.setBackground(warnaDefault);
            DiagnosaS2.setBackground(warnaDefault);
            DiagnosaS3.setBackground(warnaDefault);
            DiagnosaS4.setBackground(warnaDefault);
            DiagnosaS5.setBackground(warnaDefault);
            DiagnosaS6.setBackground(warnaDefault);
            DiagnosaS7.setBackground(warnaDefault);
            DiagnosaS8.setBackground(warnaDefault);
            DiagnosaS9.setBackground(warnaDefault);
            DiagnosaS10.setBackground(warnaDefault);
            
            Prosedur.setBackground(warnaDefault);

            ProsedurS1.setBackground(warnaDefault);
            ProsedurS2.setBackground(warnaDefault);
            ProsedurS3.setBackground(warnaDefault);
            ProsedurS4.setBackground(warnaDefault);
            ProsedurS5.setBackground(warnaDefault);
            ProsedurS6.setBackground(warnaDefault);
            ProsedurS7.setBackground(warnaDefault);
            ProsedurS8.setBackground(warnaDefault);
            ProsedurS9.setBackground(warnaDefault);
            ProsedurS10.setBackground(warnaDefault);
            ProsedurS11.setBackground(warnaDefault);
            ProsedurS12.setBackground(warnaDefault);
            ProsedurS13.setBackground(warnaDefault);
            ProsedurS14.setBackground(warnaDefault);
            ProsedurS15.setBackground(warnaDefault);
            ProsedurS16.setBackground(warnaDefault);
            ProsedurS17.setBackground(warnaDefault);
            ProsedurS18.setBackground(warnaDefault);
            ProsedurS19.setBackground(warnaDefault);
            ProsedurS20.setBackground(warnaDefault);

            // Komponen lain jadi KUNING
            DiagnosaUtama.setBackground(warnaKuning);
            KodeDiagnosaUtama.setBackground(warnaKuning);

            DiagnosaSekunder1.setBackground(warnaKuning);
            KodeDiagnosaSekunder1.setBackground(warnaKuning);
            DiagnosaSekunder2.setBackground(warnaKuning);
            KodeDiagnosaSekunder2.setBackground(warnaKuning);
            DiagnosaSekunder3.setBackground(warnaKuning);
            KodeDiagnosaSekunder3.setBackground(warnaKuning);
            DiagnosaSekunder4.setBackground(warnaKuning);
            KodeDiagnosaSekunder4.setBackground(warnaKuning);
            DiagnosaSekunder5.setBackground(warnaKuning);
            KodeDiagnosaSekunder5.setBackground(warnaKuning);
            DiagnosaSekunder6.setBackground(warnaKuning);
            KodeDiagnosaSekunder6.setBackground(warnaKuning);
            DiagnosaSekunder7.setBackground(warnaKuning);
            KodeDiagnosaSekunder7.setBackground(warnaKuning);
            DiagnosaSekunder8.setBackground(warnaKuning);
            KodeDiagnosaSekunder8.setBackground(warnaKuning);
            DiagnosaSekunder9.setBackground(warnaKuning);
            KodeDiagnosaSekunder9.setBackground(warnaKuning);
            DiagnosaSekunder10.setBackground(warnaKuning);
            KodeDiagnosaSekunder10.setBackground(warnaKuning);
            
            ProsedurUtama.setBackground(warnaKuning);
            KodeProsedurUtama.setBackground(warnaKuning);

            ProsedurSekunder1.setBackground(warnaKuning);
            KodeProsedurSekunder1.setBackground(warnaKuning);
            ProsedurSekunder2.setBackground(warnaKuning);
            KodeProsedurSekunder2.setBackground(warnaKuning);
            ProsedurSekunder3.setBackground(warnaKuning);
            KodeProsedurSekunder3.setBackground(warnaKuning);
            ProsedurSekunder4.setBackground(warnaKuning);
            KodeProsedurSekunder4.setBackground(warnaKuning);
            ProsedurSekunder5.setBackground(warnaKuning);
            KodeProsedurSekunder5.setBackground(warnaKuning);
            ProsedurSekunder6.setBackground(warnaKuning);
            KodeProsedurSekunder6.setBackground(warnaKuning);
            ProsedurSekunder7.setBackground(warnaKuning);
            KodeProsedurSekunder7.setBackground(warnaKuning);
            ProsedurSekunder8.setBackground(warnaKuning);
            KodeProsedurSekunder8.setBackground(warnaKuning);
            ProsedurSekunder9.setBackground(warnaKuning);
            KodeProsedurSekunder9.setBackground(warnaKuning);
            ProsedurSekunder10.setBackground(warnaKuning);
            KodeProsedurSekunder10.setBackground(warnaKuning);
            ProsedurSekunder11.setBackground(warnaKuning);
            KodeProsedurSekunder11.setBackground(warnaKuning);
            ProsedurSekunder12.setBackground(warnaKuning);
            KodeProsedurSekunder12.setBackground(warnaKuning);
            ProsedurSekunder13.setBackground(warnaKuning);
            KodeProsedurSekunder13.setBackground(warnaKuning);
            ProsedurSekunder14.setBackground(warnaKuning);
            KodeProsedurSekunder14.setBackground(warnaKuning);
            ProsedurSekunder15.setBackground(warnaKuning);
            KodeProsedurSekunder15.setBackground(warnaKuning);
            ProsedurSekunder16.setBackground(warnaKuning);
            KodeProsedurSekunder16.setBackground(warnaKuning);
            ProsedurSekunder17.setBackground(warnaKuning);
            KodeProsedurSekunder17.setBackground(warnaKuning);
            ProsedurSekunder18.setBackground(warnaKuning);
            KodeProsedurSekunder18.setBackground(warnaKuning);
            ProsedurSekunder19.setBackground(warnaKuning);
            KodeProsedurSekunder19.setBackground(warnaKuning);
            ProsedurSekunder20.setBackground(warnaKuning);
            KodeProsedurSekunder20.setBackground(warnaKuning);
        }
    }

    // Method untuk mengatur akses enable/disable komponen berdasarkan role
    private void setComponentAccessByRole(String role) {
        if (role.equalsIgnoreCase("dokter")) {
            // ==== FIELD YANG BISA DIEDIT DOKTER (Enabled) ====

            // Data Operasi
            JenisOperasi.setEnabled(true);
            Penyebab.setEnabled(true);
            Penyebab.setEditable(true);
            PA.setEnabled(true);
            PA.setEditable(true);

            // Diagnosa
            Diagnosa.setEnabled(true);
            Diagnosa.setEditable(true);

            // Diagnosa Sekunder 1-10 (field pencarian)
            DiagnosaS1.setEnabled(true);
            DiagnosaS1.setEditable(true);
            DiagnosaS2.setEnabled(true);
            DiagnosaS2.setEditable(true);
            DiagnosaS3.setEnabled(true);
            DiagnosaS3.setEditable(true);
            DiagnosaS4.setEnabled(true);
            DiagnosaS4.setEditable(true);
            DiagnosaS5.setEnabled(true);
            DiagnosaS5.setEditable(true);
            DiagnosaS6.setEnabled(true);
            DiagnosaS6.setEditable(true);
            DiagnosaS7.setEnabled(true);
            DiagnosaS7.setEditable(true);
            DiagnosaS8.setEnabled(true);
            DiagnosaS8.setEditable(true);
            DiagnosaS9.setEnabled(true);
            DiagnosaS9.setEditable(true);
            DiagnosaS10.setEnabled(true);
            DiagnosaS10.setEditable(true);

            // Prosedur (field pencarian)
            Prosedur.setEnabled(true);
            Prosedur.setEditable(true);

            // Prosedur Sekunder 1-20 (field pencarian)
            ProsedurS1.setEnabled(true);
            ProsedurS1.setEditable(true);
            ProsedurS2.setEnabled(true);
            ProsedurS2.setEditable(true);
            ProsedurS3.setEnabled(true);
            ProsedurS3.setEditable(true);
            ProsedurS4.setEnabled(true);
            ProsedurS4.setEditable(true);
            ProsedurS5.setEnabled(true);
            ProsedurS5.setEditable(true);
            ProsedurS6.setEnabled(true);
            ProsedurS6.setEditable(true);
            ProsedurS7.setEnabled(true);
            ProsedurS7.setEditable(true);
            ProsedurS8.setEnabled(true);
            ProsedurS8.setEditable(true);
            ProsedurS9.setEnabled(true);
            ProsedurS9.setEditable(true);
            ProsedurS10.setEnabled(true);
            ProsedurS10.setEditable(true);
            ProsedurS11.setEnabled(true);
            ProsedurS11.setEditable(true);
            ProsedurS12.setEnabled(true);
            ProsedurS12.setEditable(true);
            ProsedurS13.setEnabled(true);
            ProsedurS13.setEditable(true);
            ProsedurS14.setEnabled(true);
            ProsedurS14.setEditable(true);
            ProsedurS15.setEnabled(true);
            ProsedurS15.setEditable(true);
            ProsedurS16.setEnabled(true);
            ProsedurS16.setEditable(true);
            ProsedurS17.setEnabled(true);
            ProsedurS17.setEditable(true);
            ProsedurS18.setEnabled(true);
            ProsedurS18.setEditable(true);
            ProsedurS19.setEnabled(true);
            ProsedurS19.setEditable(true);
            ProsedurS20.setEnabled(true);
            ProsedurS20.setEditable(true);

            // ==== FIELD YANG TIDAK BISA DIEDIT DOKTER (Disabled) ====

            // Diagnosa Utama (hasil koding)
            DiagnosaUtama.setEnabled(false);
            DiagnosaUtama.setEditable(false);
            KodeDiagnosaUtama.setEnabled(false);
            KodeDiagnosaUtama.setEditable(false);

            // Diagnosa Sekunder (nama + kode hasil koding)
            DiagnosaSekunder1.setEnabled(false);
            DiagnosaSekunder1.setEditable(false);
            KodeDiagnosaSekunder1.setEnabled(false);
            KodeDiagnosaSekunder1.setEditable(false);

            DiagnosaSekunder2.setEnabled(false);
            DiagnosaSekunder2.setEditable(false);
            KodeDiagnosaSekunder2.setEnabled(false);
            KodeDiagnosaSekunder2.setEditable(false);

            DiagnosaSekunder3.setEnabled(false);
            DiagnosaSekunder3.setEditable(false);
            KodeDiagnosaSekunder3.setEnabled(false);
            KodeDiagnosaSekunder3.setEditable(false);

            DiagnosaSekunder4.setEnabled(false);
            DiagnosaSekunder4.setEditable(false);
            KodeDiagnosaSekunder4.setEnabled(false);
            KodeDiagnosaSekunder4.setEditable(false);
            
            DiagnosaSekunder5.setEnabled(false);
            DiagnosaSekunder5.setEditable(false);
            KodeDiagnosaSekunder5.setEnabled(false);
            KodeDiagnosaSekunder5.setEditable(false);

            DiagnosaSekunder6.setEnabled(false);
            DiagnosaSekunder6.setEditable(false);
            KodeDiagnosaSekunder6.setEnabled(false);
            KodeDiagnosaSekunder6.setEditable(false);

            DiagnosaSekunder7.setEnabled(false);
            DiagnosaSekunder7.setEditable(false);
            KodeDiagnosaSekunder7.setEnabled(false);
            KodeDiagnosaSekunder7.setEditable(false);

            DiagnosaSekunder8.setEnabled(false);
            DiagnosaSekunder8.setEditable(false);
            KodeDiagnosaSekunder8.setEnabled(false);
            KodeDiagnosaSekunder8.setEditable(false);
            
            DiagnosaSekunder9.setEnabled(false);
            DiagnosaSekunder9.setEditable(false);
            KodeDiagnosaSekunder9.setEnabled(false);
            KodeDiagnosaSekunder9.setEditable(false);

            DiagnosaSekunder10.setEnabled(false);
            DiagnosaSekunder10.setEditable(false);
            KodeDiagnosaSekunder10.setEnabled(false);
            KodeDiagnosaSekunder10.setEditable(false);
            
            // Prosedur Utama (hasil koding)
            ProsedurUtama.setEnabled(false);
            ProsedurUtama.setEditable(false);
            KodeProsedurUtama.setEnabled(false);
            KodeProsedurUtama.setEditable(false);

            // Prosedur Sekunder (nama + kode hasil koding)
            ProsedurSekunder1.setEnabled(false);
            ProsedurSekunder1.setEditable(false);
            KodeProsedurSekunder1.setEnabled(false);
            KodeProsedurSekunder1.setEditable(false);

            ProsedurSekunder2.setEnabled(false);
            ProsedurSekunder2.setEditable(false);
            KodeProsedurSekunder2.setEnabled(false);
            KodeProsedurSekunder2.setEditable(false);

            ProsedurSekunder3.setEnabled(false);
            ProsedurSekunder3.setEditable(false);
            KodeProsedurSekunder3.setEnabled(false);
            KodeProsedurSekunder3.setEditable(false);

            ProsedurSekunder4.setEnabled(false);
            ProsedurSekunder4.setEditable(false);
            KodeProsedurSekunder4.setEnabled(false);
            KodeProsedurSekunder4.setEditable(false);

            ProsedurSekunder5.setEnabled(false);
            ProsedurSekunder5.setEditable(false);
            KodeProsedurSekunder5.setEnabled(false);
            KodeProsedurSekunder5.setEditable(false);

            ProsedurSekunder6.setEnabled(false);
            ProsedurSekunder6.setEditable(false);
            KodeProsedurSekunder6.setEnabled(false);
            KodeProsedurSekunder6.setEditable(false);

            ProsedurSekunder7.setEnabled(false);
            ProsedurSekunder7.setEditable(false);
            KodeProsedurSekunder7.setEnabled(false);
            KodeProsedurSekunder7.setEditable(false);

            ProsedurSekunder8.setEnabled(false);
            ProsedurSekunder8.setEditable(false);
            KodeProsedurSekunder8.setEnabled(false);
            KodeProsedurSekunder8.setEditable(false);

            ProsedurSekunder9.setEnabled(false);
            ProsedurSekunder9.setEditable(false);
            KodeProsedurSekunder9.setEnabled(false);
            KodeProsedurSekunder9.setEditable(false);

            ProsedurSekunder10.setEnabled(false);
            ProsedurSekunder10.setEditable(false);
            KodeProsedurSekunder10.setEnabled(false);
            KodeProsedurSekunder10.setEditable(false);

            ProsedurSekunder11.setEnabled(false);
            ProsedurSekunder11.setEditable(false);
            KodeProsedurSekunder11.setEnabled(false);
            KodeProsedurSekunder11.setEditable(false);

            ProsedurSekunder12.setEnabled(false);
            ProsedurSekunder12.setEditable(false);
            KodeProsedurSekunder12.setEnabled(false);
            KodeProsedurSekunder12.setEditable(false);

            ProsedurSekunder13.setEnabled(false);
            ProsedurSekunder13.setEditable(false);
            KodeProsedurSekunder13.setEnabled(false);
            KodeProsedurSekunder13.setEditable(false);

            ProsedurSekunder14.setEnabled(false);
            ProsedurSekunder14.setEditable(false);
            KodeProsedurSekunder14.setEnabled(false);
            KodeProsedurSekunder14.setEditable(false);

            ProsedurSekunder15.setEnabled(false);
            ProsedurSekunder15.setEditable(false);
            KodeProsedurSekunder15.setEnabled(false);
            KodeProsedurSekunder15.setEditable(false);

            ProsedurSekunder16.setEnabled(false);
            ProsedurSekunder16.setEditable(false);
            KodeProsedurSekunder16.setEnabled(false);
            KodeProsedurSekunder16.setEditable(false);

            ProsedurSekunder17.setEnabled(false);
            ProsedurSekunder17.setEditable(false);
            KodeProsedurSekunder17.setEnabled(false);
            KodeProsedurSekunder17.setEditable(false);

            ProsedurSekunder18.setEnabled(false);
            ProsedurSekunder18.setEditable(false);
            KodeProsedurSekunder18.setEnabled(false);
            KodeProsedurSekunder18.setEditable(false);

            ProsedurSekunder19.setEnabled(false);
            ProsedurSekunder19.setEditable(false);
            KodeProsedurSekunder19.setEnabled(false);
            KodeProsedurSekunder19.setEditable(false);

            ProsedurSekunder20.setEnabled(false);
            ProsedurSekunder20.setEditable(false);
            KodeProsedurSekunder20.setEnabled(false);
            KodeProsedurSekunder20.setEditable(false);

        } else if (role.equalsIgnoreCase("petugas")) {
            // ==== FIELD YANG TIDAK BISA DIEDIT PETUGAS (Disabled) ====

            // Data Operasi (sudah diisi dokter)
            JenisOperasi.setEnabled(false);
            Penyebab.setEnabled(false);
            Penyebab.setEditable(false);
            PA.setEnabled(false);
            PA.setEditable(false);

            // Diagnosa (sudah diisi dokter)
            Diagnosa.setEnabled(false);
            Diagnosa.setEditable(false);

            // Diagnosa Sekunder 1-10 (sudah diisi dokter)
            DiagnosaS1.setEnabled(false);
            DiagnosaS1.setEditable(false);
            DiagnosaS2.setEnabled(false);
            DiagnosaS2.setEditable(false);
            DiagnosaS3.setEnabled(false);
            DiagnosaS3.setEditable(false);
            DiagnosaS4.setEnabled(false);
            DiagnosaS4.setEditable(false);
            DiagnosaS5.setEnabled(false);
            DiagnosaS5.setEditable(false);
            DiagnosaS6.setEnabled(false);
            DiagnosaS6.setEditable(false);
            DiagnosaS7.setEnabled(false);
            DiagnosaS7.setEditable(false);
            DiagnosaS8.setEnabled(false);
            DiagnosaS8.setEditable(false);
            DiagnosaS9.setEnabled(false);
            DiagnosaS9.setEditable(false);
            DiagnosaS10.setEnabled(false);
            DiagnosaS10.setEditable(false);

            // Prosedur (sudah diisi dokter)
            Prosedur.setEnabled(false);
            Prosedur.setEditable(false);

            // Prosedur Sekunder 1-20 (sudah diisi dokter)
            ProsedurS1.setEnabled(false);
            ProsedurS1.setEditable(false);
            ProsedurS2.setEnabled(false);
            ProsedurS2.setEditable(false);
            ProsedurS3.setEnabled(false);
            ProsedurS3.setEditable(false);
            ProsedurS4.setEnabled(false);
            ProsedurS4.setEditable(false);
            ProsedurS5.setEnabled(false);
            ProsedurS5.setEditable(false);
            ProsedurS6.setEnabled(false);
            ProsedurS6.setEditable(false);
            ProsedurS7.setEnabled(false);
            ProsedurS7.setEditable(false);
            ProsedurS8.setEnabled(false);
            ProsedurS8.setEditable(false);
            ProsedurS9.setEnabled(false);
            ProsedurS9.setEditable(false);
            ProsedurS10.setEnabled(false);
            ProsedurS10.setEditable(false);
            ProsedurS11.setEnabled(false);
            ProsedurS11.setEditable(false);
            ProsedurS12.setEnabled(false);
            ProsedurS12.setEditable(false);
            ProsedurS13.setEnabled(false);
            ProsedurS13.setEditable(false);
            ProsedurS14.setEnabled(false);
            ProsedurS14.setEditable(false);
            ProsedurS15.setEnabled(false);
            ProsedurS15.setEditable(false);
            ProsedurS16.setEnabled(false);
            ProsedurS16.setEditable(false);
            ProsedurS17.setEnabled(false);
            ProsedurS17.setEditable(false);
            ProsedurS18.setEnabled(false);
            ProsedurS18.setEditable(false);
            ProsedurS19.setEnabled(false);
            ProsedurS19.setEditable(false);
            ProsedurS20.setEnabled(false);
            ProsedurS20.setEditable(false);

            // ==== FIELD YANG BISA DIEDIT PETUGAS (Enabled) ====

            // Diagnosa Utama (untuk koding)
            DiagnosaUtama.setEnabled(true);
            DiagnosaUtama.setEditable(true);
            KodeDiagnosaUtama.setEnabled(true);
            KodeDiagnosaUtama.setEditable(true);

            // Diagnosa Sekunder (untuk koding)
            DiagnosaSekunder1.setEnabled(true);
            DiagnosaSekunder1.setEditable(true);
            KodeDiagnosaSekunder1.setEnabled(true);
            KodeDiagnosaSekunder1.setEditable(true);

            DiagnosaSekunder2.setEnabled(true);
            DiagnosaSekunder2.setEditable(true);
            KodeDiagnosaSekunder2.setEnabled(true);
            KodeDiagnosaSekunder2.setEditable(true);

            DiagnosaSekunder3.setEnabled(true);
            DiagnosaSekunder3.setEditable(true);
            KodeDiagnosaSekunder3.setEnabled(true);
            KodeDiagnosaSekunder3.setEditable(true);

            DiagnosaSekunder4.setEnabled(true);
            DiagnosaSekunder4.setEditable(true);
            KodeDiagnosaSekunder4.setEnabled(true);
            KodeDiagnosaSekunder4.setEditable(true);
            
            DiagnosaSekunder5.setEnabled(true);
            DiagnosaSekunder5.setEditable(true);
            KodeDiagnosaSekunder5.setEnabled(true);
            KodeDiagnosaSekunder5.setEditable(true);

            DiagnosaSekunder6.setEnabled(true);
            DiagnosaSekunder6.setEditable(true);
            KodeDiagnosaSekunder6.setEnabled(true);
            KodeDiagnosaSekunder6.setEditable(true);

            DiagnosaSekunder7.setEnabled(true);
            DiagnosaSekunder7.setEditable(true);
            KodeDiagnosaSekunder7.setEnabled(true);
            KodeDiagnosaSekunder7.setEditable(true);

            DiagnosaSekunder8.setEnabled(true);
            DiagnosaSekunder8.setEditable(true);
            KodeDiagnosaSekunder8.setEnabled(true);
            KodeDiagnosaSekunder8.setEditable(true);
            
            DiagnosaSekunder9.setEnabled(true);
            DiagnosaSekunder9.setEditable(true);
            KodeDiagnosaSekunder9.setEnabled(true);
            KodeDiagnosaSekunder9.setEditable(true);

            DiagnosaSekunder10.setEnabled(true);
            DiagnosaSekunder10.setEditable(true);
            KodeDiagnosaSekunder10.setEnabled(true);
            KodeDiagnosaSekunder10.setEditable(true);


            // Prosedur Utama (untuk koding)
            ProsedurUtama.setEnabled(true);
            ProsedurUtama.setEditable(true);
            KodeProsedurUtama.setEnabled(true);
            KodeProsedurUtama.setEditable(true);

            // Prosedur Sekunder (untuk koding)
            ProsedurSekunder1.setEnabled(true);
            ProsedurSekunder1.setEditable(true);
            KodeProsedurSekunder1.setEnabled(true);
            KodeProsedurSekunder1.setEditable(true);

            ProsedurSekunder2.setEnabled(true);
            ProsedurSekunder2.setEditable(true);
            KodeProsedurSekunder2.setEnabled(true);
            KodeProsedurSekunder2.setEditable(true);

            ProsedurSekunder3.setEnabled(true);
            ProsedurSekunder3.setEditable(true);
            KodeProsedurSekunder3.setEnabled(true);
            KodeProsedurSekunder3.setEditable(true);

            ProsedurSekunder4.setEnabled(true);
            ProsedurSekunder4.setEditable(true);
            KodeProsedurSekunder4.setEnabled(true);
            KodeProsedurSekunder4.setEditable(true);

            ProsedurSekunder5.setEnabled(true);
            ProsedurSekunder5.setEditable(true);
            KodeProsedurSekunder5.setEnabled(true);
            KodeProsedurSekunder5.setEditable(true);

            ProsedurSekunder6.setEnabled(true);
            ProsedurSekunder6.setEditable(true);
            KodeProsedurSekunder6.setEnabled(true);
            KodeProsedurSekunder6.setEditable(true);

            ProsedurSekunder7.setEnabled(true);
            ProsedurSekunder7.setEditable(true);
            KodeProsedurSekunder7.setEnabled(true);
            KodeProsedurSekunder7.setEditable(true);

            ProsedurSekunder8.setEnabled(true);
            ProsedurSekunder8.setEditable(true);
            KodeProsedurSekunder8.setEnabled(true);
            KodeProsedurSekunder8.setEditable(true);

            ProsedurSekunder9.setEnabled(true);
            ProsedurSekunder9.setEditable(true);
            KodeProsedurSekunder9.setEnabled(true);
            KodeProsedurSekunder9.setEditable(true);

            ProsedurSekunder10.setEnabled(true);
            ProsedurSekunder10.setEditable(true);
            KodeProsedurSekunder10.setEnabled(true);
            KodeProsedurSekunder10.setEditable(true);

            ProsedurSekunder11.setEnabled(true);
            ProsedurSekunder11.setEditable(true);
            KodeProsedurSekunder11.setEnabled(true);
            KodeProsedurSekunder11.setEditable(true);

            ProsedurSekunder12.setEnabled(true);
            ProsedurSekunder12.setEditable(true);
            KodeProsedurSekunder12.setEnabled(true);
            KodeProsedurSekunder12.setEditable(true);

            ProsedurSekunder13.setEnabled(true);
            ProsedurSekunder13.setEditable(true);
            KodeProsedurSekunder13.setEnabled(true);
            KodeProsedurSekunder13.setEditable(true);

            ProsedurSekunder14.setEnabled(true);
            ProsedurSekunder14.setEditable(true);
            KodeProsedurSekunder14.setEnabled(true);
            KodeProsedurSekunder14.setEditable(true);

            ProsedurSekunder15.setEnabled(true);
            ProsedurSekunder15.setEditable(true);
            KodeProsedurSekunder15.setEnabled(true);
            KodeProsedurSekunder15.setEditable(true);

            ProsedurSekunder16.setEnabled(true);
            ProsedurSekunder16.setEditable(true);
            KodeProsedurSekunder16.setEnabled(true);
            KodeProsedurSekunder16.setEditable(true);

            ProsedurSekunder17.setEnabled(true);
            ProsedurSekunder17.setEditable(true);
            KodeProsedurSekunder17.setEnabled(true);
            KodeProsedurSekunder17.setEditable(true);

            ProsedurSekunder18.setEnabled(true);
            ProsedurSekunder18.setEditable(true);
            KodeProsedurSekunder18.setEnabled(true);
            KodeProsedurSekunder18.setEditable(true);

            ProsedurSekunder19.setEnabled(true);
            ProsedurSekunder19.setEditable(true);
            KodeProsedurSekunder19.setEnabled(true);
            KodeProsedurSekunder19.setEditable(true);

            ProsedurSekunder20.setEnabled(true);
            ProsedurSekunder20.setEditable(true);
            KodeProsedurSekunder20.setEnabled(true);
            KodeProsedurSekunder20.setEditable(true);
        }
    }

    private void getData() {
        if (tbObat.getSelectedRow() != -1) {
            try {
                // Data utama [0-11]
                NoRw.setText(getSafe(tbObat, 0));
                NoRM.setText(getSafe(tbObat, 1));
                NmPasien.setText(getSafe(tbObat, 2));
                TglLahir.setText(getSafe(tbObat, 3));

                String tanggalInput = getSafe(tbObat, 4);
                if (tanggalInput != null && !tanggalInput.isEmpty() && tanggalInput.length() >= 19) {
                    Jam.setSelectedItem(tanggalInput.substring(11, 13));
                    Menit.setSelectedItem(tanggalInput.substring(14, 16));
                    Detik.setSelectedItem(tanggalInput.substring(17, 19));
                    Valid.SetTgl(Tanggal, tanggalInput);
                } else {
                    Jam.setSelectedItem("00");
                    Menit.setSelectedItem("00");
                    Detik.setSelectedItem("00");
                }

                KdDokter.setText(getSafe(tbObat, 5));
                NmDokter.setText(getSafe(tbObat, 6));
                NIP.setText(getSafe(tbObat, 7));
                NamaPetugas.setText(getSafe(tbObat, 8));
                Penyebab.setText(getSafe(tbObat, 9));
                PA.setText(getSafe(tbObat, 10));

                String jenisOp = getSafe(tbObat, 11);
                if (!jenisOp.isEmpty()) {
                    JenisOperasi.setSelectedItem(jenisOp);
                }

                // Diagnosa Utama [12-14]
                Diagnosa.setText(getSafe(tbObat, 12));
                DiagnosaUtama.setText(getSafe(tbObat, 13));
                KodeDiagnosaUtama.setText(getSafe(tbObat, 14));

                // Diagnosa Sekunder 1-10 [15-44], masing-masing 3 kolom
                DiagnosaS1.setText(getSafe(tbObat, 15));
                DiagnosaSekunder1.setText(getSafe(tbObat, 16));
                KodeDiagnosaSekunder1.setText(getSafe(tbObat, 17));

                DiagnosaS2.setText(getSafe(tbObat, 18));
                DiagnosaSekunder2.setText(getSafe(tbObat, 19));
                KodeDiagnosaSekunder2.setText(getSafe(tbObat, 20));

                DiagnosaS3.setText(getSafe(tbObat, 21));
                DiagnosaSekunder3.setText(getSafe(tbObat, 22));
                KodeDiagnosaSekunder3.setText(getSafe(tbObat, 23));

                DiagnosaS4.setText(getSafe(tbObat, 24));
                DiagnosaSekunder4.setText(getSafe(tbObat, 25));
                KodeDiagnosaSekunder4.setText(getSafe(tbObat, 26));

                DiagnosaS5.setText(getSafe(tbObat, 27));
                DiagnosaSekunder5.setText(getSafe(tbObat, 28));
                KodeDiagnosaSekunder5.setText(getSafe(tbObat, 29));

                DiagnosaS6.setText(getSafe(tbObat, 30));
                DiagnosaSekunder6.setText(getSafe(tbObat, 31));
                KodeDiagnosaSekunder6.setText(getSafe(tbObat, 32));

                DiagnosaS7.setText(getSafe(tbObat, 33));
                DiagnosaSekunder7.setText(getSafe(tbObat, 34));
                KodeDiagnosaSekunder7.setText(getSafe(tbObat, 35));

                DiagnosaS8.setText(getSafe(tbObat, 36));
                DiagnosaSekunder8.setText(getSafe(tbObat, 37));
                KodeDiagnosaSekunder8.setText(getSafe(tbObat, 38));

                DiagnosaS9.setText(getSafe(tbObat, 39));
                DiagnosaSekunder9.setText(getSafe(tbObat, 40)); // ← fix: was 39
                KodeDiagnosaSekunder9.setText(getSafe(tbObat, 41));

                DiagnosaS10.setText(getSafe(tbObat, 42));
                DiagnosaSekunder10.setText(getSafe(tbObat, 43));
                KodeDiagnosaSekunder10.setText(getSafe(tbObat, 44));

                // Prosedur Utama [45-47]
                Prosedur.setText(getSafe(tbObat, 45));
                ProsedurUtama.setText(getSafe(tbObat, 46));
                KodeProsedurUtama.setText(getSafe(tbObat, 47));

                // Prosedur Sekunder 1-20 [48-107], pakai TextBox[]
                TextBox[] fieldProsedur = {
                    ProsedurS1,  ProsedurS2,  ProsedurS3,  ProsedurS4,  ProsedurS5,
                    ProsedurS6,  ProsedurS7,  ProsedurS8,  ProsedurS9,  ProsedurS10,
                    ProsedurS11, ProsedurS12, ProsedurS13, ProsedurS14, ProsedurS15,
                    ProsedurS16, ProsedurS17, ProsedurS18, ProsedurS19, ProsedurS20
                };
                TextBox[] fieldDesk = {
                    ProsedurSekunder1,  ProsedurSekunder2,  ProsedurSekunder3,  ProsedurSekunder4,  ProsedurSekunder5,
                    ProsedurSekunder6,  ProsedurSekunder7,  ProsedurSekunder8,  ProsedurSekunder9,  ProsedurSekunder10,
                    ProsedurSekunder11, ProsedurSekunder12, ProsedurSekunder13, ProsedurSekunder14, ProsedurSekunder15,
                    ProsedurSekunder16, ProsedurSekunder17, ProsedurSekunder18, ProsedurSekunder19, ProsedurSekunder20
                };
                TextBox[] fieldKode = {
                    KodeProsedurSekunder1,  KodeProsedurSekunder2,  KodeProsedurSekunder3,  KodeProsedurSekunder4,
                    KodeProsedurSekunder5,  KodeProsedurSekunder6,  KodeProsedurSekunder7,  KodeProsedurSekunder8,
                    KodeProsedurSekunder9,  KodeProsedurSekunder10, KodeProsedurSekunder11, KodeProsedurSekunder12,
                    KodeProsedurSekunder13, KodeProsedurSekunder14, KodeProsedurSekunder15, KodeProsedurSekunder16,
                    KodeProsedurSekunder17, KodeProsedurSekunder18, KodeProsedurSekunder19, KodeProsedurSekunder20
                };

                int col = 48; // mulai dari index 48
                for (int i = 0; i < 20; i++) {
                    fieldProsedur[i].setText(getSafe(tbObat, col + (i * 3)));
                    fieldDesk[i].setText(getSafe(tbObat, col + (i * 3) + 1));
                    fieldKode[i].setText(getSafe(tbObat, col + (i * 3) + 2));
                }

            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
                e.printStackTrace();
            }
        }
    }

    private String getSafe(javax.swing.JTable table, int colIndex) {
        try {
            Object val = table.getValueAt(table.getSelectedRow(), colIndex);
            return val != null ? val.toString() : "";
        } catch (Exception ex) {
            return "";
        }
    }


    private void bukaDialogDiagnosa(TextBox kodeField, TextBox namaField) {
        InacbgCariIDRG penyakit = new InacbgCariIDRG(null, false);
        penyakit.isCek("Diagnosa");
        penyakit.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (penyakit.getTable().getSelectedRow() != -1) {
                    String kode = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 0).toString();
                    String nama = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 1).toString();

                    // ✅ Ambil data validasi dari tabel
                    String acc = "Y";
                    String asteriks = "0";
                    String valid = "1";

                    try {
                        if (penyakit.getTable().getColumnCount() >= 5) {
                            Object accObj = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 2); // ACCPDX
                            Object asteriksObj = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 3); // ASTERISK
                            Object validObj = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 4); // VALIDCODE

                            acc = (accObj != null) ? accObj.toString().trim() : "Y";
                            asteriks = (asteriksObj != null) ? asteriksObj.toString().trim() : "0";
                            valid = (validObj != null) ? validObj.toString().trim() : "1";
                        }
                    } catch (Exception ex) {
                        System.out.println("Error cek validitas diagnosa: " + ex);
                    }

                    // ✅ VALIDASI SESUAI RULE IDRG
                    boolean isValid = true;
                    String pesanError = "";

                    // Rule 1 & 2: Valid=0 dengan acc=Y atau acc=N (keduanya tidak valid)
                    if (valid.equals("0") && (acc.equals("Y") || acc.equals("N"))) {
                        isValid = false;
                        pesanError = "DIAGNOSA INI TIDAK VALID UNTUK IDRG";
                    }
                    // Rule 3: Valid=1, acc=N, asteriks=0 => tidak bisa jadi primary
                    else if (valid.equals("1") && acc.equals("N") && asteriks.equals("0")) {
                        // Cek apakah ini untuk diagnosa utama (primary)
                        if (kodeField == KodeDiagnosaUtama) {
                            isValid = false;
                            pesanError = "DIAGNOSA INI TIDAK BISA DI JADIKAN PRIMARY DI IDRG";
                        }
                    }
                    // Rule 4: Valid=1, acc=N, asteriks=1 => tidak bisa jadi primary
                    else if (valid.equals("1") && acc.equals("N") && asteriks.equals("1")) {
                        // Cek apakah ini untuk diagnosa utama (primary)
                        if (kodeField == KodeDiagnosaUtama) {
                            isValid = false;
                            pesanError = "DIAGNOSA INI TIDAK BISA DI JADIKAN PRIMARY DI IDRG";
                        }
                    }

                    // Tampilkan hasil validasi
                    if (!isValid) {
                        JOptionPane.showMessageDialog(null, pesanError, "Peringatan", JOptionPane.WARNING_MESSAGE);
                        kodeField.setText("");
                        namaField.setText("");
                    } else {
                        kodeField.setText(kode);
                        namaField.setText(nama);
                    }
                }
                kodeField.requestFocus();
            }
        });
        penyakit.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        penyakit.setLocationRelativeTo(internalFrame1);
        penyakit.setVisible(true);
    }

    private void bukaDialogProsedur(TextBox kodeField, TextBox namaField) {
        InacbgCariIDRG penyakit = new InacbgCariIDRG(null, false);
        penyakit.isCek("Prosedur");

        // Tambahkan listener untuk tombol pilih/OK di dialog
        penyakit.getTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // Double click
                    int row = penyakit.getTable().getSelectedRow();
                    if (row != -1) {
                        String valid = "1";
                        try {
                            if (penyakit.getTable().getColumnCount() >= 5) {
                                Object validObj = penyakit.getTable().getValueAt(row, 4);
                                valid = (validObj != null) ? validObj.toString().trim() : "1";
                            }
                        } catch (Exception ex) {
                            System.out.println("Error cek validitas: " + ex);
                        }

                        if (valid.equals("0")) {
                            JOptionPane.showMessageDialog(penyakit, 
                                "PROSEDUR INI TIDAK VALID UNTUK IDRG", 
                                "Peringatan", 
                                JOptionPane.WARNING_MESSAGE);
                            return; // Jangan tutup dialog
                        }
                    }
                }
            }
        });

        penyakit.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (penyakit.getTable().getSelectedRow() != -1) {
                    String kode = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 0).toString();
                    String nama = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 1).toString();

                    String valid = "1";
                    try {
                        if (penyakit.getTable().getColumnCount() >= 5) {
                            Object validObj = penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 4);
                            valid = (validObj != null) ? validObj.toString().trim() : "1";
                        }
                    } catch (Exception ex) {
                        System.out.println("Error cek validitas: " + ex);
                    }

                    if (valid.equals("0")) {
                        JOptionPane.showMessageDialog(null, 
                            "PROSEDUR INI TIDAK VALID UNTUK IDRG", 
                            "Peringatan", 
                            JOptionPane.WARNING_MESSAGE);
                        kodeField.setText("");
                        namaField.setText("");
                    } else {
                        kodeField.setText(kode);
                        namaField.setText(nama);
                    }
                }
                kodeField.requestFocus();
            }
        });

        penyakit.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        penyakit.setLocationRelativeTo(internalFrame1);
        penyakit.setVisible(true);
    }
    
    public void setNoRm(String norwt, Date tgl2) {
        NoRw.setText(norwt);
        DTPCari2.setDate(tgl2);
        isRawat();
        TCari.setText(norwt);
        ChkInput.setSelected(true);
        isForm();
        runBackground(() ->tampil());
        //aktif = false;
    }
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,300));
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
        BtnSimpan.setEnabled(akses.getresume_pasien());
        BtnHapus.setEnabled(akses.getresume_pasien());
        BtnEdit.setEnabled(akses.getresume_pasien());

        // Cek login aktif
        if (akses.getjml2() >= 1) {
            String kodeLogin = akses.getkode();
            String namaDokter = Sequel.CariDokter(kodeLogin);
            String namaPetugas = Sequel.CariPetugas(kodeLogin);           

            if (namaDokter != null && !namaDokter.isEmpty()) {
                // ==== LOGIN DOKTER ====
                // Field dokter SELALU diisi dengan data login dan tidak bisa diganti
                KdDokter.setEditable(false);
                BtnDokter.setEnabled(false);
                KdDokter.setText(kodeLogin);
                NmDokter.setText(namaDokter);

                String role = "dokter";
                setComponentColorsByRole(role);
                setComponentAccessByRole(role);

                // Field petugas: cek apakah sudah pernah dikoding
                String kdPetugasExisting = NIP.getText().trim();

                NIP.setEditable(false);
                btnPetugas.setEnabled(false);

                if (kdPetugasExisting.isEmpty() || kdPetugasExisting.equals("-")) {
                    // Data BELUM dikoding - set default "-"
                    NIP.setText("-");
                    NamaPetugas.setText("-");
                    System.out.println("Login sebagai Dokter - Data belum dikoding");
                } else {
                    // Data SUDAH dikoding - TETAP gunakan data petugas yang sudah ada
                    // JANGAN ubah KdPetugas dan NmPetugas
                    System.out.println("Login sebagai Dokter - Data sudah dikoding oleh: " + NamaPetugas.getText());
                }

            } else if (namaPetugas != null && !namaPetugas.isEmpty()) {
                // ==== LOGIN PETUGAS ====
                // Field petugas SELALU diisi dengan data login dan tidak bisa diganti
                NIP.setEditable(false);
                btnPetugas.setEnabled(false);
                NIP.setText(kodeLogin);
                NamaPetugas.setText(namaPetugas);

                String role = "petugas";
                setComponentColorsByRole(role);
                setComponentAccessByRole(role);

                // Field dokter tetap nonaktif (sudah diisi sebelumnya oleh dokter)
                KdDokter.setEditable(false);
                BtnDokter.setEnabled(false);

                System.out.println("Login sebagai Petugas - Koding oleh: " + namaPetugas);

            } else {
                // ==== BUKAN DOKTER ATAU PETUGAS ====
                KdDokter.setText("");
                NmDokter.setText("");
                JOptionPane.showMessageDialog(null, "User login bukan dokter atau petugas!");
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
    
    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,reg_periksa.tgl_registrasi,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur,reg_periksa.jam_reg from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,NoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    NoRM.setText(rs.getString("no_rkm_medis"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                    NmPasien.setText(rs.getString("nm_pasien"));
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

    private void ganti() {
        if (NoRw.getText().trim().equals("") || NmPasien.getText().trim().equals("")) {
            Valid.textKosong(NoRw, "pasien");
        } else if (KdDokter.getText().trim().equals("") || NmDokter.getText().trim().equals("")) {
            Valid.textKosong(KdDokter, "Dokter");
        } else {
            if (tbObat.getSelectedRow() != -1) {
                if (Sequel.mengedittf("data_sjp", 
                    "no_rawat=?", 
                    "no_rawat=?,tanggal=?,kd_dokter=?,nip=?,penyebab=?,pa=?,jenis_operasi=?," +
                    "deskripsi_diagnosa_utama=?,kd_diagnosa_utama=?," +
                    "deskripsi_diagnosa_sekunder1=?,kd_diagnosa_sekunder1=?," +
                    "deskripsi_diagnosa_sekunder2=?,kd_diagnosa_sekunder2=?," +
                    "deskripsi_diagnosa_sekunder3=?,kd_diagnosa_sekunder3=?," +
                    "deskripsi_diagnosa_sekunder4=?,kd_diagnosa_sekunder4=?," +
                    "deskripsi_diagnosa_sekunder5=?,kd_diagnosa_sekunder5=?," +
                    "deskripsi_diagnosa_sekunder6=?,kd_diagnosa_sekunder6=?," +
                    "deskripsi_diagnosa_sekunder7=?,kd_diagnosa_sekunder7=?," +
                    "deskripsi_diagnosa_sekunder8=?,kd_diagnosa_sekunder8=?," +
                    "deskripsi_diagnosa_sekunder9=?,kd_diagnosa_sekunder9=?," +
                    "deskripsi_diagnosa_sekunder10=?,kd_diagnosa_sekunder10=?," +
                    "deskripsi_prosedur_utama=?,kd_prosedur_utama=?," +
                    "deskripsi_prosedur_sekunder1=?,kd_prosedur_sekunder1=?," +
                    "deskripsi_prosedur_sekunder2=?,kd_prosedur_sekunder2=?," +
                    "deskripsi_prosedur_sekunder3=?,kd_prosedur_sekunder3=?," +
                    "deskripsi_prosedur_sekunder4=?,kd_prosedur_sekunder4=?," +
                    "deskripsi_prosedur_sekunder5=?,kd_prosedur_sekunder5=?," +
                    "deskripsi_prosedur_sekunder6=?,kd_prosedur_sekunder6=?," +
                    "deskripsi_prosedur_sekunder7=?,kd_prosedur_sekunder7=?," +
                    "deskripsi_prosedur_sekunder8=?,kd_prosedur_sekunder8=?," +
                    "deskripsi_prosedur_sekunder9=?,kd_prosedur_sekunder9=?," +
                    "deskripsi_prosedur_sekunder10=?,kd_prosedur_sekunder10=?," +
                    "deskripsi_prosedur_sekunder11=?,kd_prosedur_sekunder11=?," +
                    "deskripsi_prosedur_sekunder12=?,kd_prosedur_sekunder12=?," +
                    "deskripsi_prosedur_sekunder13=?,kd_prosedur_sekunder13=?," +
                    "deskripsi_prosedur_sekunder14=?,kd_prosedur_sekunder14=?," +
                    "deskripsi_prosedur_sekunder15=?,kd_prosedur_sekunder15=?," +
                    "deskripsi_prosedur_sekunder16=?,kd_prosedur_sekunder16=?," +
                    "deskripsi_prosedur_sekunder17=?,kd_prosedur_sekunder17=?," +
                    "deskripsi_prosedur_sekunder18=?,kd_prosedur_sekunder18=?," +
                    "deskripsi_prosedur_sekunder19=?,kd_prosedur_sekunder19=?," +
                    "deskripsi_prosedur_sekunder20=?,kd_prosedur_sekunder20=?", 
                    72, new String[]{
                        NoRw.getText(),
                        Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                        KdDokter.getText(), NIP.getText(), Penyebab.getText(), PA.getText(), JenisOperasi.getSelectedItem().toString(),
                        Diagnosa.getText(), KodeDiagnosaUtama.getText(),
                        DiagnosaS1.getText(), KodeDiagnosaSekunder1.getText(),
                        DiagnosaS2.getText(), KodeDiagnosaSekunder2.getText(),
                        DiagnosaS3.getText(), KodeDiagnosaSekunder3.getText(),
                        DiagnosaS4.getText(), KodeDiagnosaSekunder4.getText(),
                        DiagnosaS5.getText(), KodeDiagnosaSekunder5.getText(),
                        DiagnosaS6.getText(), KodeDiagnosaSekunder6.getText(),
                        DiagnosaS7.getText(), KodeDiagnosaSekunder7.getText(),
                        DiagnosaS8.getText(), KodeDiagnosaSekunder8.getText(),
                        DiagnosaS9.getText(), KodeDiagnosaSekunder9.getText(),
                        DiagnosaS10.getText(), KodeDiagnosaSekunder10.getText(),
                        Prosedur.getText(), KodeProsedurUtama.getText(),
                        ProsedurS1.getText(), KodeProsedurSekunder1.getText(),
                        ProsedurS2.getText(), KodeProsedurSekunder2.getText(),
                        ProsedurS3.getText(), KodeProsedurSekunder3.getText(),
                        ProsedurS4.getText(), KodeProsedurSekunder4.getText(),
                        ProsedurS5.getText(), KodeProsedurSekunder5.getText(),
                        ProsedurS6.getText(), KodeProsedurSekunder6.getText(),
                        ProsedurS7.getText(), KodeProsedurSekunder7.getText(),
                        ProsedurS8.getText(), KodeProsedurSekunder8.getText(),
                        ProsedurS9.getText(), KodeProsedurSekunder9.getText(),
                        ProsedurS10.getText(), KodeProsedurSekunder10.getText(),
                        ProsedurS11.getText(), KodeProsedurSekunder11.getText(),
                        ProsedurS12.getText(), KodeProsedurSekunder12.getText(),
                        ProsedurS13.getText(), KodeProsedurSekunder13.getText(),
                        ProsedurS14.getText(), KodeProsedurSekunder14.getText(),
                        ProsedurS15.getText(), KodeProsedurSekunder15.getText(),
                        ProsedurS16.getText(), KodeProsedurSekunder16.getText(),
                        ProsedurS17.getText(), KodeProsedurSekunder17.getText(),
                        ProsedurS18.getText(), KodeProsedurSekunder18.getText(),
                        ProsedurS19.getText(), KodeProsedurSekunder19.getText(),
                        ProsedurS20.getText(), KodeProsedurSekunder20.getText(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString()
                    }
                ) == true) {

                    int row = tbObat.getSelectedRow();

                    // Update tampilan tabel - PERBAIKAN MAPPING SESUAI STRUKTUR TABEL
                    tbObat.setValueAt(NoRw.getText(), row, 0);
                    tbObat.setValueAt(NoRM.getText(), row, 1);
                    tbObat.setValueAt(NmPasien.getText(), row, 2);
                    tbObat.setValueAt(TglLahir.getText(), row, 3);
                    tbObat.setValueAt(
                        Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                        row, 4
                    );
                    tbObat.setValueAt(KdDokter.getText(), row, 5);
                    tbObat.setValueAt(NmDokter.getText(), row, 6);
                    tbObat.setValueAt(NIP.getText(), row, 7);
                    tbObat.setValueAt(NamaPetugas.getText(), row, 8);
                    tbObat.setValueAt(Penyebab.getText(), row, 9);
                    tbObat.setValueAt(PA.getText(), row, 10);
                    tbObat.setValueAt(JenisOperasi.getSelectedItem().toString(), row, 11);

                    // Diagnosa Utama
                    tbObat.setValueAt(Diagnosa.getText(), row, 12);
                    tbObat.setValueAt(DiagnosaUtama.getText(), row, 13);
                    tbObat.setValueAt(KodeDiagnosaUtama.getText(), row, 14);

                    // Diagnosa Sekunder 1-4
                    tbObat.setValueAt(DiagnosaS1.getText(), row, 15);
                    tbObat.setValueAt(DiagnosaSekunder1.getText(), row, 16);
                    tbObat.setValueAt(KodeDiagnosaSekunder1.getText(), row, 17);

                    tbObat.setValueAt(DiagnosaS2.getText(), row, 18);
                    tbObat.setValueAt(DiagnosaSekunder2.getText(), row, 19);
                    tbObat.setValueAt(KodeDiagnosaSekunder2.getText(), row, 20);

                    tbObat.setValueAt(DiagnosaS3.getText(), row, 21);
                    tbObat.setValueAt(DiagnosaSekunder3.getText(), row, 22);
                    tbObat.setValueAt(KodeDiagnosaSekunder3.getText(), row, 23);

                    tbObat.setValueAt(DiagnosaS4.getText(), row, 24);
                    tbObat.setValueAt(DiagnosaSekunder4.getText(), row, 25);
                    tbObat.setValueAt(KodeDiagnosaSekunder4.getText(), row, 26);
                    
                    tbObat.setValueAt(DiagnosaS5.getText(), row, 27);
                    tbObat.setValueAt(DiagnosaSekunder5.getText(), row, 28);
                    tbObat.setValueAt(KodeDiagnosaSekunder5.getText(), row, 29);

                    tbObat.setValueAt(DiagnosaS6.getText(), row, 30);
                    tbObat.setValueAt(DiagnosaSekunder6.getText(), row, 31);
                    tbObat.setValueAt(KodeDiagnosaSekunder6.getText(), row, 32);

                    tbObat.setValueAt(DiagnosaS7.getText(), row, 33);
                    tbObat.setValueAt(DiagnosaSekunder7.getText(), row, 34);
                    tbObat.setValueAt(KodeDiagnosaSekunder7.getText(), row, 35);

                    tbObat.setValueAt(DiagnosaS8.getText(), row, 36);
                    tbObat.setValueAt(DiagnosaSekunder8.getText(), row, 37);
                    tbObat.setValueAt(KodeDiagnosaSekunder8.getText(), row, 38);
                    
                    tbObat.setValueAt(DiagnosaS9.getText(), row, 39);
                    tbObat.setValueAt(DiagnosaSekunder9.getText(), row, 40);
                    tbObat.setValueAt(KodeDiagnosaSekunder9.getText(), row, 41);

                    tbObat.setValueAt(DiagnosaS10.getText(), row, 42);
                    tbObat.setValueAt(DiagnosaSekunder10.getText(), row, 43);
                    tbObat.setValueAt(KodeDiagnosaSekunder10.getText(), row, 44);

                    // Prosedur Utama
                    tbObat.setValueAt(Prosedur.getText(), row, 45);
                    tbObat.setValueAt(ProsedurUtama.getText(), row, 46);
                    tbObat.setValueAt(KodeProsedurUtama.getText(), row, 47);

                    // Prosedur Sekunder 1-20 (kolom 48-107)
                    int col = 48;
                    JTextField[] fieldProsedur = {
                        ProsedurS1, ProsedurS2, ProsedurS3, ProsedurS4, ProsedurS5,
                        ProsedurS6, ProsedurS7, ProsedurS8, ProsedurS9, ProsedurS10,
                        ProsedurS11, ProsedurS12, ProsedurS13, ProsedurS14, ProsedurS15,
                        ProsedurS16, ProsedurS17, ProsedurS18, ProsedurS19, ProsedurS20
                    };
                    JTextField[] fieldDesk = {
                        ProsedurSekunder1, ProsedurSekunder2, ProsedurSekunder3, ProsedurSekunder4, ProsedurSekunder5,
                        ProsedurSekunder6, ProsedurSekunder7, ProsedurSekunder8, ProsedurSekunder9, ProsedurSekunder10,
                        ProsedurSekunder11, ProsedurSekunder12, ProsedurSekunder13, ProsedurSekunder14, ProsedurSekunder15,
                        ProsedurSekunder16, ProsedurSekunder17, ProsedurSekunder18, ProsedurSekunder19, ProsedurSekunder20
                    };
                    JTextField[] fieldKode = {
                        KodeProsedurSekunder1, KodeProsedurSekunder2, KodeProsedurSekunder3, KodeProsedurSekunder4,
                        KodeProsedurSekunder5, KodeProsedurSekunder6, KodeProsedurSekunder7, KodeProsedurSekunder8,
                        KodeProsedurSekunder9, KodeProsedurSekunder10, KodeProsedurSekunder11, KodeProsedurSekunder12,
                        KodeProsedurSekunder13, KodeProsedurSekunder14, KodeProsedurSekunder15, KodeProsedurSekunder16,
                        KodeProsedurSekunder17, KodeProsedurSekunder18, KodeProsedurSekunder19, KodeProsedurSekunder20
                    };

                    // Loop untuk 20 prosedur sekunder
                    for (int i = 0; i < 20; i++) {
                        int currentCol = col + (i * 3);
                        if (currentCol + 2 < tbObat.getColumnCount()) {
                            tbObat.setValueAt(fieldProsedur[i].getText(), row, currentCol);
                            tbObat.setValueAt(fieldDesk[i].getText(), row, currentCol + 1);
                            tbObat.setValueAt(fieldKode[i].getText(), row, currentCol + 2);
                        }
                    }

                    emptTeks();
                }
            }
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
