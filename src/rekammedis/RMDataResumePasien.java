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
import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import kepegawaian.DlgCariDokter;
import laporan.DlgBerkasRawat;
import laporan.DlgDiagnosaPenyakit;


/**
 *
 * @author perpustakaan
 */
public final class RMDataResumePasien extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;    
    private DlgCariDokter dokter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    private String tanggal="",finger="",variabel="";
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMDataResumePasien(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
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
        
        tabMode=new DefaultTableModel(null,new Object[]{
            "Tgl.Rawat","No.Rawat","No.RM","Nama Pasien","Kode Dokter","Dokter Penanggung Jawab","Pulang","Keluhan utama riwayat penyakit yang postif",
            "Jalannya penyakit selama perawatan","Pemeriksaan penunjang yang positif","Hasil laboratorium yang positif","Diagnosa Utama","ICD10 Utama","Diagnosa Sekunder 1",
            "ICD10 Sek 1","Diagnosa Sekunder 2","ICD10 Sek 2","Diagnosa Sekunder 3","ICD10 Sek 3","Diagnosa Sekunder 4","ICD10 Sek 4","Prosedur Utama","ICD9 Utama",
            "Prosedur Sekunder 1","ICD9 Sek1","Prosedur Sekunder 2","ICD9 Sek2","Prosedur Sekunder 3","ICD9 Sek3",
            "Prosedur Sekunder 4","ICD9 Sek4","Prosedur Sekunder 5","ICD9 Sek5",
            "Prosedur Sekunder 6","ICD9 Sek6","Prosedur Sekunder 7","ICD9 Sek7","Prosedur Sekunder 8","ICD9 Sek8","Prosedur Sekunder 9","ICD9 Sek9",
            "Prosedur Sekunder 10","ICD9 Sek10","Prosedur Sekunder 11","ICD9 Sek11","Prosedur Sekunder 12","ICD9 Sek12","Prosedur Sekunder 13","ICD9 Sek13",
            "Prosedur Sekunder 14","ICD9 Sek14","Prosedur Sekunder 15","ICD9 Sek15","Prosedur Sekunder 16","ICD9 Sek16","Prosedur Sekunder 17","ICD9 Sek17",
            "Prosedur Sekunder 18","ICD9 Sek18",       
            "Obat-obatan waktu pulang/nasihat"
        }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 60; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(65);
            }else if(i==1){
                column.setPreferredWidth(105);
            }else if(i==2){
                column.setPreferredWidth(65);
            }else if(i==3){
                column.setPreferredWidth(150);
            }else if(i==4){
                column.setPreferredWidth(90);
            }else if(i==5){
                column.setPreferredWidth(150);
            }else if(i==6){
                column.setPreferredWidth(60);
            }else if(i==7){
                column.setPreferredWidth(250);
            }else if(i==8){
                column.setPreferredWidth(250);
            }else if(i==9){
                column.setPreferredWidth(250);
            }else if(i==10){
                column.setPreferredWidth(250);
            }else if(i==11){
                column.setPreferredWidth(170);
            }else if(i==12){
                column.setPreferredWidth(75);
            }else if(i==13){
                column.setPreferredWidth(170);
            }else if(i==14){
                column.setPreferredWidth(75);
            }else if(i==15){
                column.setPreferredWidth(170);
            }else if(i==16){
                column.setPreferredWidth(75);
            }else if(i==17){
                column.setPreferredWidth(170);
            }else if(i==18){
                column.setPreferredWidth(75);
            }else if(i==19){
                column.setPreferredWidth(170);
            }else if(i==20){
                column.setPreferredWidth(75);
            }else if(i==21){
                column.setPreferredWidth(170);
            }else if(i==22){
                column.setPreferredWidth(75);
            }else if(i==23){
                column.setPreferredWidth(170);
            }else if(i==24){
                column.setPreferredWidth(75);
            }else if(i==25){
                column.setPreferredWidth(170);
            }else if(i==26){
                column.setPreferredWidth(75);
            }else if(i==27){
                column.setPreferredWidth(170);
            }else if(i==28){
                column.setPreferredWidth(75);
            }else if(i==29){
                column.setPreferredWidth(170);
            }else if(i==30){
                column.setPreferredWidth(75);
            }else if(i==31){
                column.setPreferredWidth(170);
            }else if(i==32){
                column.setPreferredWidth(75);
            }else if(i==33){
                column.setPreferredWidth(170);
            }else if(i==34){
                column.setPreferredWidth(75);
            }else if(i==35){
                column.setPreferredWidth(170);
            }else if(i==36){
                column.setPreferredWidth(75);
            }else if(i==37){
                column.setPreferredWidth(170);
            }else if(i==38){
                column.setPreferredWidth(75);
            }else if(i==39){
                column.setPreferredWidth(170);
            }else if(i==40){
                column.setPreferredWidth(75);
            }else if(i==41){
                column.setPreferredWidth(170);
            }else if(i==42){
                column.setPreferredWidth(75);
            }else if(i==43){
                column.setPreferredWidth(170);
            }else if(i==44){
                column.setPreferredWidth(75);
            }else if(i==45){
                column.setPreferredWidth(170);
            }else if(i==46){
                column.setPreferredWidth(75);
            }else if(i==47){
                column.setPreferredWidth(170);
            }else if(i==48){
                column.setPreferredWidth(75);
            }else if(i==49){
                column.setPreferredWidth(170);
            }else if(i==50){
                column.setPreferredWidth(75);
            }else if(i==51){
                column.setPreferredWidth(170);
            }else if(i==52){
                column.setPreferredWidth(75);
            }else if(i==53){
                column.setPreferredWidth(170);
            }else if(i==54){
                column.setPreferredWidth(75);
            }else if(i==55){
                column.setPreferredWidth(170);
            }else if(i==56){
                column.setPreferredWidth(75);
            }else if(i==57){
                column.setPreferredWidth(170);
            }else if(i==58){
                column.setPreferredWidth(75);
            }else if(i==59){
                column.setPreferredWidth(250);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        Keluhan.setDocument(new batasInput((int)2000).getKata(Keluhan));
        JalannyaPenyakit.setDocument(new batasInput((int)2000).getKata(JalannyaPenyakit));
        PemeriksaanPenunjang.setDocument(new batasInput((int)2000).getKata(PemeriksaanPenunjang));
        HasilLaborat.setDocument(new batasInput((int)2000).getKata(HasilLaborat));
        Obat2an.setDocument(new batasInput((int)2000).getKata(Obat2an));
        DiagnosaUtama.setDocument(new batasInput((int)80).getKata(DiagnosaUtama));
        DiagnosaSekunder1.setDocument(new batasInput((int)250).getKata(DiagnosaSekunder1));
        DiagnosaSekunder2.setDocument(new batasInput((int)250).getKata(DiagnosaSekunder2));
        DiagnosaSekunder3.setDocument(new batasInput((int)250).getKata(DiagnosaSekunder3));
        DiagnosaSekunder4.setDocument(new batasInput((int)250).getKata(DiagnosaSekunder4));
        ProsedurUtama.setDocument(new batasInput((int)250).getKata(ProsedurUtama));
        ProsedurSekunder1.setDocument(new batasInput((int)250).getKata(ProsedurSekunder1));
        ProsedurSekunder2.setDocument(new batasInput((int)250).getKata(ProsedurSekunder2));
        ProsedurSekunder3.setDocument(new batasInput((int)250).getKata(ProsedurSekunder3));
        ProsedurSekunder4.setDocument(new batasInput((int)240).getKata(ProsedurSekunder4));
        ProsedurSekunder5.setDocument(new batasInput((int)240).getKata(ProsedurSekunder5));
        ProsedurSekunder6.setDocument(new batasInput((int)240).getKata(ProsedurSekunder6));
        ProsedurSekunder7.setDocument(new batasInput((int)240).getKata(ProsedurSekunder7));
        ProsedurSekunder8.setDocument(new batasInput((int)240).getKata(ProsedurSekunder8));
        ProsedurSekunder9.setDocument(new batasInput((int)240).getKata(ProsedurSekunder9));
        ProsedurSekunder10.setDocument(new batasInput((int)240).getKata(ProsedurSekunder10));
        ProsedurSekunder11.setDocument(new batasInput((int)240).getKata(ProsedurSekunder11));
        ProsedurSekunder12.setDocument(new batasInput((int)240).getKata(ProsedurSekunder12));
        ProsedurSekunder13.setDocument(new batasInput((int)240).getKata(ProsedurSekunder13));
        ProsedurSekunder14.setDocument(new batasInput((int)240).getKata(ProsedurSekunder14));
        ProsedurSekunder15.setDocument(new batasInput((int)240).getKata(ProsedurSekunder15));
        ProsedurSekunder16.setDocument(new batasInput((int)240).getKata(ProsedurSekunder16));
        ProsedurSekunder17.setDocument(new batasInput((int)240).getKata(ProsedurSekunder17));
        ProsedurSekunder18.setDocument(new batasInput((int)240).getKata(ProsedurSekunder18));
        KodeDiagnosaUtama.setDocument(new batasInput((int)10).getKata(KodeDiagnosaUtama));
        KodeDiagnosaSekunder1.setDocument(new batasInput((int)10).getKata(KodeDiagnosaSekunder1));
        KodeDiagnosaSekunder2.setDocument(new batasInput((int)10).getKata(KodeDiagnosaSekunder2));
        KodeDiagnosaSekunder3.setDocument(new batasInput((int)10).getKata(KodeDiagnosaSekunder3));
        KodeDiagnosaSekunder4.setDocument(new batasInput((int)10).getKata(KodeDiagnosaSekunder4));
        KodeProsedurUtama.setDocument(new batasInput((int)8).getKata(KodeProsedurUtama));
        KodeProsedurSekunder1.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder1));
        KodeProsedurSekunder2.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder2));
        KodeProsedurSekunder3.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder3));
        KodeProsedurSekunder4.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder4));
        KodeProsedurSekunder5.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder5));
        KodeProsedurSekunder6.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder6));
        KodeProsedurSekunder7.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder7));
        KodeProsedurSekunder8.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder8));
        KodeProsedurSekunder9.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder9));
        KodeProsedurSekunder10.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder10));
        KodeProsedurSekunder11.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder11));
        KodeProsedurSekunder12.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder12));
        KodeProsedurSekunder13.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder13));
        KodeProsedurSekunder14.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder14));
        KodeProsedurSekunder15.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder15));
        KodeProsedurSekunder16.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder16));
        KodeProsedurSekunder17.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder17));
        KodeProsedurSekunder18.setDocument(new batasInput((int)8).getKata(KodeProsedurSekunder18));
        TCari.setDocument(new batasInput((int)100).getKata(TCari));
        
        ChkInput.setSelected(false);
        isForm();
      
    }


    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        LoadHTML = new widget.editorpane();
        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N
        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnLaporanResume = new javax.swing.JMenuItem();
        MnInputDiagnosa = new javax.swing.JMenuItem();
        ppBerkasDigital = new javax.swing.JMenuItem();
        MnSPBK = new javax.swing.JMenuItem();
        MnSPBK2 = new javax.swing.JMenuItem();
        Tanggal = new widget.TextBox();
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
        TNoRM = new widget.TextBox();
        jLabel25 = new widget.Label();
        DiagnosaSekunder2 = new widget.TextBox();
        jLabel26 = new widget.Label();
        DiagnosaUtama = new widget.TextBox();
        jLabel27 = new widget.Label();
        DiagnosaSekunder3 = new widget.TextBox();
        jLabel28 = new widget.Label();
        DiagnosaSekunder4 = new widget.TextBox();
        scrollPane2 = new widget.ScrollPane();
        Keluhan = new widget.TextArea();
        jLabel5 = new widget.Label();
        jLabel8 = new widget.Label();
        scrollPane3 = new widget.ScrollPane();
        JalannyaPenyakit = new widget.TextArea();
        jLabel9 = new widget.Label();
        scrollPane4 = new widget.ScrollPane();
        PemeriksaanPenunjang = new widget.TextArea();
        jLabel10 = new widget.Label();
        scrollPane5 = new widget.ScrollPane();
        HasilLaborat = new widget.TextArea();
        jLabel11 = new widget.Label();
        scrollPane6 = new widget.ScrollPane();
        Obat2an = new widget.TextArea();
        jLabel29 = new widget.Label();
        jLabel30 = new widget.Label();
        DiagnosaSekunder1 = new widget.TextBox();
        jLabel31 = new widget.Label();
        KodeDiagnosaUtama = new widget.TextBox();
        KodeDiagnosaSekunder1 = new widget.TextBox();
        KodeDiagnosaSekunder2 = new widget.TextBox();
        KodeDiagnosaSekunder3 = new widget.TextBox();
        KodeDiagnosaSekunder4 = new widget.TextBox();
        jLabel32 = new widget.Label();
        ProsedurUtama = new widget.TextBox();
        KodeProsedurUtama = new widget.TextBox();
        ProsedurSekunder1 = new widget.TextBox();
        jLabel33 = new widget.Label();
        KodeProsedurSekunder1 = new widget.TextBox();
        jLabel34 = new widget.Label();
        ProsedurSekunder2 = new widget.TextBox();
        KodeProsedurSekunder2 = new widget.TextBox();
        KodeProsedurSekunder3 = new widget.TextBox();
        ProsedurSekunder3 = new widget.TextBox();
        jLabel35 = new widget.Label();
        label14 = new widget.Label();
        KdDokter = new widget.TextBox();
        NmDokter = new widget.TextBox();
        BtnDokter = new widget.Button();
        Kondisi = new widget.ComboBox();
        jLabel12 = new widget.Label();
        BtnDokter1 = new widget.Button();
        BtnDokter2 = new widget.Button();
        BtnDokter3 = new widget.Button();
        BtnDokter4 = new widget.Button();
        BtnDokter5 = new widget.Button();
        BtnDokter6 = new widget.Button();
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
        ProsedurSekunder16 = new widget.TextBox();
        jLabel55 = new widget.Label();
        KodeProsedurSekunder16 = new widget.TextBox();
        jLabel56 = new widget.Label();
        ProsedurSekunder17 = new widget.TextBox();
        KodeProsedurSekunder17 = new widget.TextBox();
        KodeProsedurSekunder18 = new widget.TextBox();
        ProsedurSekunder18 = new widget.TextBox();
        jLabel57 = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnLaporanResume.setBackground(new java.awt.Color(255, 255, 254));
        MnLaporanResume.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnLaporanResume.setForeground(new java.awt.Color(50, 50, 50));
        MnLaporanResume.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnLaporanResume.setText("Laporan Resume Pasien");
        MnLaporanResume.setName("MnLaporanResume"); // NOI18N
        MnLaporanResume.setPreferredSize(new java.awt.Dimension(250, 26));
        MnLaporanResume.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnLaporanResumeActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnLaporanResume);

        MnInputDiagnosa.setBackground(new java.awt.Color(255, 255, 254));
        MnInputDiagnosa.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnInputDiagnosa.setForeground(new java.awt.Color(50, 50, 50));
        MnInputDiagnosa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnInputDiagnosa.setText("Input Diagnosa Pasien");
        MnInputDiagnosa.setName("MnInputDiagnosa"); // NOI18N
        MnInputDiagnosa.setPreferredSize(new java.awt.Dimension(250, 26));
        MnInputDiagnosa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnInputDiagnosaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnInputDiagnosa);

        ppBerkasDigital.setBackground(new java.awt.Color(255, 255, 254));
        ppBerkasDigital.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppBerkasDigital.setForeground(new java.awt.Color(50, 50, 50));
        ppBerkasDigital.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppBerkasDigital.setText("Berkas Digital Perawatan");
        ppBerkasDigital.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBerkasDigital.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBerkasDigital.setName("ppBerkasDigital"); // NOI18N
        ppBerkasDigital.setPreferredSize(new java.awt.Dimension(250, 26));
        ppBerkasDigital.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBerkasDigitalBtnPrintActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBerkasDigital);

        MnSPBK.setBackground(new java.awt.Color(255, 255, 254));
        MnSPBK.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnSPBK.setForeground(new java.awt.Color(50, 50, 50));
        MnSPBK.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnSPBK.setText("Surat Bukti Pelayanan Kesehatan (SBPK)");
        MnSPBK.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnSPBK.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnSPBK.setName("MnSPBK"); // NOI18N
        MnSPBK.setPreferredSize(new java.awt.Dimension(250, 26));
        MnSPBK.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnSPBKActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnSPBK);

        MnSPBK2.setBackground(new java.awt.Color(255, 255, 254));
        MnSPBK2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnSPBK2.setForeground(new java.awt.Color(50, 50, 50));
        MnSPBK2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnSPBK2.setText("Surat Bukti Pelayanan Kesehatan (SBPK) 2");
        MnSPBK2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnSPBK2.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnSPBK2.setName("MnSPBK2"); // NOI18N
        MnSPBK2.setPreferredSize(new java.awt.Dimension(250, 26));
        MnSPBK2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnSPBK2ActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnSPBK2);

        Tanggal.setHighlighter(null);
        Tanggal.setName("Tanggal"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Data Resume Medis Pasien Rawat Jalan ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 2, 12)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(452, 200));

        tbObat.setAutoCreateRowSorter(false);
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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "14-12-2024" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "14-12-2024" }));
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

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setBorder(null);
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 1125));
        FormInput.setLayout(null);

        jLabel4.setText("Keluhan Utama Riwayat Penyakit Yang Positif :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(0, 70, 240, 23);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(104, 10, 141, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        TPasien.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TPasienKeyPressed(evt);
            }
        });
        FormInput.add(TPasien);
        TPasien.setBounds(361, 10, 424, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        TNoRM.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRMKeyPressed(evt);
            }
        });
        FormInput.add(TNoRM);
        TNoRM.setBounds(247, 10, 112, 23);

        jLabel25.setText("Diagnosa Sekunder 2 :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(0, 380, 145, 23);

        DiagnosaSekunder2.setHighlighter(null);
        DiagnosaSekunder2.setName("DiagnosaSekunder2"); // NOI18N
        DiagnosaSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder2);
        DiagnosaSekunder2.setBounds(149, 380, 520, 23);

        jLabel26.setText("Diagnosa Sekunder 3 :");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(0, 410, 145, 23);

        DiagnosaUtama.setHighlighter(null);
        DiagnosaUtama.setName("DiagnosaUtama"); // NOI18N
        DiagnosaUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaUtamaKeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaUtama);
        DiagnosaUtama.setBounds(149, 320, 520, 23);

        jLabel27.setText("Diagnosa Utama :");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(0, 320, 145, 23);

        DiagnosaSekunder3.setHighlighter(null);
        DiagnosaSekunder3.setName("DiagnosaSekunder3"); // NOI18N
        DiagnosaSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder3);
        DiagnosaSekunder3.setBounds(149, 410, 520, 23);

        jLabel28.setText("Diagnosa Sekunder 4 :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(0, 440, 145, 23);

        DiagnosaSekunder4.setHighlighter(null);
        DiagnosaSekunder4.setName("DiagnosaSekunder4"); // NOI18N
        DiagnosaSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder4);
        DiagnosaSekunder4.setBounds(149, 440, 520, 23);

        scrollPane2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane2.setName("scrollPane2"); // NOI18N

        Keluhan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Keluhan.setColumns(20);
        Keluhan.setRows(5);
        Keluhan.setName("Keluhan"); // NOI18N
        Keluhan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeluhanKeyPressed(evt);
            }
        });
        scrollPane2.setViewportView(Keluhan);

        FormInput.add(scrollPane2);
        scrollPane2.setBounds(244, 70, 541, 50);

        jLabel5.setText("No.Rawat :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(0, 10, 100, 23);

        jLabel8.setText("Jalannya Penyakit Selama Perawatan :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(0, 127, 240, 23);

        scrollPane3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane3.setName("scrollPane3"); // NOI18N

        JalannyaPenyakit.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        JalannyaPenyakit.setColumns(20);
        JalannyaPenyakit.setRows(5);
        JalannyaPenyakit.setName("JalannyaPenyakit"); // NOI18N
        JalannyaPenyakit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JalannyaPenyakitKeyPressed(evt);
            }
        });
        scrollPane3.setViewportView(JalannyaPenyakit);

        FormInput.add(scrollPane3);
        scrollPane3.setBounds(244, 127, 541, 50);

        jLabel9.setText("Pemeriksaan Penunjang Yang Positif :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(0, 184, 240, 23);

        scrollPane4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane4.setName("scrollPane4"); // NOI18N

        PemeriksaanPenunjang.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        PemeriksaanPenunjang.setColumns(20);
        PemeriksaanPenunjang.setRows(5);
        PemeriksaanPenunjang.setName("PemeriksaanPenunjang"); // NOI18N
        PemeriksaanPenunjang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PemeriksaanPenunjangKeyPressed(evt);
            }
        });
        scrollPane4.setViewportView(PemeriksaanPenunjang);

        FormInput.add(scrollPane4);
        scrollPane4.setBounds(244, 184, 541, 50);

        jLabel10.setText("Hasil Laboratorium Yang Positif :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(0, 241, 240, 23);

        scrollPane5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane5.setName("scrollPane5"); // NOI18N

        HasilLaborat.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        HasilLaborat.setColumns(20);
        HasilLaborat.setRows(5);
        HasilLaborat.setName("HasilLaborat"); // NOI18N
        HasilLaborat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HasilLaboratKeyPressed(evt);
            }
        });
        scrollPane5.setViewportView(HasilLaborat);

        FormInput.add(scrollPane5);
        scrollPane5.setBounds(244, 241, 541, 50);

        jLabel11.setText("Obat-obatan Waktu Pulang/Nasihat :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(10, 1050, 240, 23);

        scrollPane6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane6.setName("scrollPane6"); // NOI18N

        Obat2an.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        Obat2an.setColumns(20);
        Obat2an.setRows(5);
        Obat2an.setName("Obat2an"); // NOI18N
        Obat2an.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                Obat2anKeyPressed(evt);
            }
        });
        scrollPane6.setViewportView(Obat2an);

        FormInput.add(scrollPane6);
        scrollPane6.setBounds(250, 1050, 541, 50);

        jLabel29.setText("Diagnosa Akhir :");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(0, 297, 97, 23);

        jLabel30.setText("Diagnosa Sekunder 1 :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(0, 350, 145, 23);

        DiagnosaSekunder1.setHighlighter(null);
        DiagnosaSekunder1.setName("DiagnosaSekunder1"); // NOI18N
        DiagnosaSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DiagnosaSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(DiagnosaSekunder1);
        DiagnosaSekunder1.setBounds(149, 350, 520, 23);

        jLabel31.setText("Kode ICD :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(530, 297, 210, 23);

        KodeDiagnosaUtama.setHighlighter(null);
        KodeDiagnosaUtama.setName("KodeDiagnosaUtama"); // NOI18N
        KodeDiagnosaUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaUtamaKeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaUtama);
        KodeDiagnosaUtama.setBounds(710, 320, 75, 23);

        KodeDiagnosaSekunder1.setHighlighter(null);
        KodeDiagnosaSekunder1.setName("KodeDiagnosaSekunder1"); // NOI18N
        KodeDiagnosaSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder1);
        KodeDiagnosaSekunder1.setBounds(710, 350, 75, 23);

        KodeDiagnosaSekunder2.setHighlighter(null);
        KodeDiagnosaSekunder2.setName("KodeDiagnosaSekunder2"); // NOI18N
        KodeDiagnosaSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder2);
        KodeDiagnosaSekunder2.setBounds(710, 380, 75, 23);

        KodeDiagnosaSekunder3.setHighlighter(null);
        KodeDiagnosaSekunder3.setName("KodeDiagnosaSekunder3"); // NOI18N
        KodeDiagnosaSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder3);
        KodeDiagnosaSekunder3.setBounds(710, 410, 75, 23);

        KodeDiagnosaSekunder4.setHighlighter(null);
        KodeDiagnosaSekunder4.setName("KodeDiagnosaSekunder4"); // NOI18N
        KodeDiagnosaSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeDiagnosaSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(KodeDiagnosaSekunder4);
        KodeDiagnosaSekunder4.setBounds(710, 440, 75, 23);

        jLabel32.setText("Prosedur Utama :");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(0, 470, 145, 23);

        ProsedurUtama.setHighlighter(null);
        ProsedurUtama.setName("ProsedurUtama"); // NOI18N
        ProsedurUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurUtamaKeyPressed(evt);
            }
        });
        FormInput.add(ProsedurUtama);
        ProsedurUtama.setBounds(149, 470, 520, 23);

        KodeProsedurUtama.setHighlighter(null);
        KodeProsedurUtama.setName("KodeProsedurUtama"); // NOI18N
        KodeProsedurUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurUtamaKeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurUtama);
        KodeProsedurUtama.setBounds(710, 470, 75, 23);

        ProsedurSekunder1.setHighlighter(null);
        ProsedurSekunder1.setName("ProsedurSekunder1"); // NOI18N
        ProsedurSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder1);
        ProsedurSekunder1.setBounds(149, 500, 520, 23);

        jLabel33.setText("Prosedur Sekunder 1 :");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(0, 500, 145, 23);

        KodeProsedurSekunder1.setHighlighter(null);
        KodeProsedurSekunder1.setName("KodeProsedurSekunder1"); // NOI18N
        KodeProsedurSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder1);
        KodeProsedurSekunder1.setBounds(710, 500, 75, 23);

        jLabel34.setText("Prosedur Sekunder 2 :");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(0, 530, 145, 23);

        ProsedurSekunder2.setHighlighter(null);
        ProsedurSekunder2.setName("ProsedurSekunder2"); // NOI18N
        ProsedurSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder2);
        ProsedurSekunder2.setBounds(149, 530, 520, 23);

        KodeProsedurSekunder2.setHighlighter(null);
        KodeProsedurSekunder2.setName("KodeProsedurSekunder2"); // NOI18N
        KodeProsedurSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder2);
        KodeProsedurSekunder2.setBounds(710, 530, 75, 23);

        KodeProsedurSekunder3.setHighlighter(null);
        KodeProsedurSekunder3.setName("KodeProsedurSekunder3"); // NOI18N
        KodeProsedurSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder3);
        KodeProsedurSekunder3.setBounds(710, 560, 75, 23);

        ProsedurSekunder3.setHighlighter(null);
        ProsedurSekunder3.setName("ProsedurSekunder3"); // NOI18N
        ProsedurSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder3);
        ProsedurSekunder3.setBounds(149, 560, 520, 23);

        jLabel35.setText("Prosedur Sekunder 3 :");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(0, 560, 145, 23);

        label14.setText("Dokter P.J. :");
        label14.setName("label14"); // NOI18N
        label14.setPreferredSize(new java.awt.Dimension(70, 23));
        FormInput.add(label14);
        label14.setBounds(0, 40, 100, 23);

        KdDokter.setEditable(false);
        KdDokter.setName("KdDokter"); // NOI18N
        KdDokter.setPreferredSize(new java.awt.Dimension(80, 23));
        KdDokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdDokterKeyPressed(evt);
            }
        });
        FormInput.add(KdDokter);
        KdDokter.setBounds(104, 40, 141, 23);

        NmDokter.setEditable(false);
        NmDokter.setName("NmDokter"); // NOI18N
        NmDokter.setPreferredSize(new java.awt.Dimension(207, 23));
        FormInput.add(NmDokter);
        NmDokter.setBounds(247, 40, 270, 23);

        BtnDokter.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter.setMnemonic('2');
        BtnDokter.setToolTipText("Alt+2");
        BtnDokter.setName("BtnDokter"); // NOI18N
        BtnDokter.setPreferredSize(new java.awt.Dimension(28, 23));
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
        BtnDokter.setBounds(519, 40, 28, 23);

        Kondisi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Hidup", "Meninggal" }));
        Kondisi.setName("Kondisi"); // NOI18N
        Kondisi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KondisiKeyPressed(evt);
            }
        });
        FormInput.add(Kondisi);
        Kondisi.setBounds(685, 40, 100, 23);

        jLabel12.setText("Kondisi Pasien Pulang :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(551, 40, 130, 23);

        BtnDokter1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter1.setMnemonic('2');
        BtnDokter1.setToolTipText("Alt+2");
        BtnDokter1.setName("BtnDokter1"); // NOI18N
        BtnDokter1.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter1ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter1);
        BtnDokter1.setBounds(180, 96, 28, 23);

        BtnDokter2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter2.setMnemonic('2');
        BtnDokter2.setToolTipText("Alt+2");
        BtnDokter2.setName("BtnDokter2"); // NOI18N
        BtnDokter2.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter2ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter2);
        BtnDokter2.setBounds(212, 210, 28, 23);

        BtnDokter3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter3.setMnemonic('2');
        BtnDokter3.setToolTipText("Alt+2");
        BtnDokter3.setName("BtnDokter3"); // NOI18N
        BtnDokter3.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter3ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter3);
        BtnDokter3.setBounds(212, 267, 28, 23);

        BtnDokter4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter4.setMnemonic('2');
        BtnDokter4.setToolTipText("Alt+2");
        BtnDokter4.setName("BtnDokter4"); // NOI18N
        BtnDokter4.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter4ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter4);
        BtnDokter4.setBounds(220, 1080, 28, 23);

        BtnDokter5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter5.setMnemonic('2');
        BtnDokter5.setToolTipText("Alt+2");
        BtnDokter5.setName("BtnDokter5"); // NOI18N
        BtnDokter5.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter5ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter5);
        BtnDokter5.setBounds(212, 96, 28, 23);

        BtnDokter6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter6.setMnemonic('2');
        BtnDokter6.setToolTipText("Alt+2");
        BtnDokter6.setName("BtnDokter6"); // NOI18N
        BtnDokter6.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter6ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter6);
        BtnDokter6.setBounds(212, 153, 28, 23);

        ProsedurSekunder4.setHighlighter(null);
        ProsedurSekunder4.setName("ProsedurSekunder4"); // NOI18N
        ProsedurSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder4);
        ProsedurSekunder4.setBounds(150, 590, 520, 23);

        jLabel43.setText("Prosedur Sekunder 4 :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(0, 590, 145, 23);

        KodeProsedurSekunder4.setHighlighter(null);
        KodeProsedurSekunder4.setName("KodeProsedurSekunder4"); // NOI18N
        KodeProsedurSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder4);
        KodeProsedurSekunder4.setBounds(710, 590, 75, 23);

        jLabel44.setText("Prosedur Sekunder 5 :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(0, 620, 145, 23);

        ProsedurSekunder5.setHighlighter(null);
        ProsedurSekunder5.setName("ProsedurSekunder5"); // NOI18N
        ProsedurSekunder5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder5KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder5);
        ProsedurSekunder5.setBounds(150, 620, 520, 23);

        KodeProsedurSekunder5.setHighlighter(null);
        KodeProsedurSekunder5.setName("KodeProsedurSekunder5"); // NOI18N
        KodeProsedurSekunder5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder5KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder5);
        KodeProsedurSekunder5.setBounds(710, 620, 75, 23);

        KodeProsedurSekunder6.setHighlighter(null);
        KodeProsedurSekunder6.setName("KodeProsedurSekunder6"); // NOI18N
        KodeProsedurSekunder6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder6KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder6);
        KodeProsedurSekunder6.setBounds(710, 650, 75, 23);

        ProsedurSekunder6.setHighlighter(null);
        ProsedurSekunder6.setName("ProsedurSekunder6"); // NOI18N
        ProsedurSekunder6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder6KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder6);
        ProsedurSekunder6.setBounds(150, 650, 520, 23);

        jLabel45.setText("Prosedur Sekunder 6 :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(0, 650, 145, 23);

        ProsedurSekunder7.setHighlighter(null);
        ProsedurSekunder7.setName("ProsedurSekunder7"); // NOI18N
        ProsedurSekunder7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder7KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder7);
        ProsedurSekunder7.setBounds(150, 680, 520, 23);

        jLabel46.setText("Prosedur Sekunder 7 :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(0, 680, 145, 23);

        KodeProsedurSekunder7.setHighlighter(null);
        KodeProsedurSekunder7.setName("KodeProsedurSekunder7"); // NOI18N
        KodeProsedurSekunder7.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder7KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder7);
        KodeProsedurSekunder7.setBounds(710, 680, 75, 23);

        jLabel47.setText("Prosedur Sekunder 8 :");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(0, 710, 145, 23);

        ProsedurSekunder8.setHighlighter(null);
        ProsedurSekunder8.setName("ProsedurSekunder8"); // NOI18N
        ProsedurSekunder8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder8KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder8);
        ProsedurSekunder8.setBounds(150, 710, 520, 23);

        KodeProsedurSekunder8.setHighlighter(null);
        KodeProsedurSekunder8.setName("KodeProsedurSekunder8"); // NOI18N
        KodeProsedurSekunder8.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder8KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder8);
        KodeProsedurSekunder8.setBounds(710, 710, 75, 23);

        KodeProsedurSekunder9.setHighlighter(null);
        KodeProsedurSekunder9.setName("KodeProsedurSekunder9"); // NOI18N
        KodeProsedurSekunder9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder9KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder9);
        KodeProsedurSekunder9.setBounds(710, 740, 75, 23);

        ProsedurSekunder9.setHighlighter(null);
        ProsedurSekunder9.setName("ProsedurSekunder9"); // NOI18N
        ProsedurSekunder9.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder9KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder9);
        ProsedurSekunder9.setBounds(150, 740, 520, 23);

        jLabel48.setText("Prosedur Sekunder 9 :");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(0, 740, 145, 23);

        ProsedurSekunder10.setHighlighter(null);
        ProsedurSekunder10.setName("ProsedurSekunder10"); // NOI18N
        ProsedurSekunder10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder10KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder10);
        ProsedurSekunder10.setBounds(150, 770, 520, 23);

        jLabel49.setText("Prosedur Sekunder 10 :");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(0, 770, 145, 23);

        KodeProsedurSekunder10.setHighlighter(null);
        KodeProsedurSekunder10.setName("KodeProsedurSekunder10"); // NOI18N
        KodeProsedurSekunder10.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder10KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder10);
        KodeProsedurSekunder10.setBounds(710, 770, 75, 23);

        jLabel50.setText("Prosedur Sekunder 11 :");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(0, 800, 145, 23);

        ProsedurSekunder11.setHighlighter(null);
        ProsedurSekunder11.setName("ProsedurSekunder11"); // NOI18N
        ProsedurSekunder11.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder11KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder11);
        ProsedurSekunder11.setBounds(150, 800, 520, 23);

        KodeProsedurSekunder11.setHighlighter(null);
        KodeProsedurSekunder11.setName("KodeProsedurSekunder11"); // NOI18N
        KodeProsedurSekunder11.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder11KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder11);
        KodeProsedurSekunder11.setBounds(710, 800, 75, 23);

        KodeProsedurSekunder12.setHighlighter(null);
        KodeProsedurSekunder12.setName("KodeProsedurSekunder12"); // NOI18N
        KodeProsedurSekunder12.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder12KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder12);
        KodeProsedurSekunder12.setBounds(710, 830, 75, 23);

        ProsedurSekunder12.setHighlighter(null);
        ProsedurSekunder12.setName("ProsedurSekunder12"); // NOI18N
        ProsedurSekunder12.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder12KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder12);
        ProsedurSekunder12.setBounds(150, 830, 520, 23);

        jLabel51.setText("Prosedur Sekunder 12 :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(0, 830, 145, 23);

        ProsedurSekunder13.setHighlighter(null);
        ProsedurSekunder13.setName("ProsedurSekunder13"); // NOI18N
        ProsedurSekunder13.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder13KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder13);
        ProsedurSekunder13.setBounds(150, 860, 520, 23);

        jLabel52.setText("Prosedur Sekunder 13 :");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(0, 860, 145, 23);

        KodeProsedurSekunder13.setHighlighter(null);
        KodeProsedurSekunder13.setName("KodeProsedurSekunder13"); // NOI18N
        KodeProsedurSekunder13.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder13KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder13);
        KodeProsedurSekunder13.setBounds(710, 860, 75, 23);

        jLabel53.setText("Prosedur Sekunder 14 :");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(0, 890, 145, 23);

        ProsedurSekunder14.setHighlighter(null);
        ProsedurSekunder14.setName("ProsedurSekunder14"); // NOI18N
        ProsedurSekunder14.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder14KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder14);
        ProsedurSekunder14.setBounds(150, 890, 520, 23);

        KodeProsedurSekunder14.setHighlighter(null);
        KodeProsedurSekunder14.setName("KodeProsedurSekunder14"); // NOI18N
        KodeProsedurSekunder14.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder14KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder14);
        KodeProsedurSekunder14.setBounds(710, 890, 75, 23);

        KodeProsedurSekunder15.setHighlighter(null);
        KodeProsedurSekunder15.setName("KodeProsedurSekunder15"); // NOI18N
        KodeProsedurSekunder15.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder15KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder15);
        KodeProsedurSekunder15.setBounds(710, 920, 75, 23);

        ProsedurSekunder15.setHighlighter(null);
        ProsedurSekunder15.setName("ProsedurSekunder15"); // NOI18N
        ProsedurSekunder15.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder15KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder15);
        ProsedurSekunder15.setBounds(150, 920, 520, 23);

        jLabel54.setText("Prosedur Sekunder 15 :");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(0, 920, 145, 23);

        ProsedurSekunder16.setHighlighter(null);
        ProsedurSekunder16.setName("ProsedurSekunder16"); // NOI18N
        ProsedurSekunder16.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder16KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder16);
        ProsedurSekunder16.setBounds(150, 950, 520, 23);

        jLabel55.setText("Prosedur Sekunder 16 :");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(0, 950, 145, 23);

        KodeProsedurSekunder16.setHighlighter(null);
        KodeProsedurSekunder16.setName("KodeProsedurSekunder16"); // NOI18N
        KodeProsedurSekunder16.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder16KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder16);
        KodeProsedurSekunder16.setBounds(710, 950, 75, 23);

        jLabel56.setText("Prosedur Sekunder 17 :");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(0, 980, 145, 23);

        ProsedurSekunder17.setHighlighter(null);
        ProsedurSekunder17.setName("ProsedurSekunder17"); // NOI18N
        ProsedurSekunder17.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder17KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder17);
        ProsedurSekunder17.setBounds(150, 980, 520, 23);

        KodeProsedurSekunder17.setHighlighter(null);
        KodeProsedurSekunder17.setName("KodeProsedurSekunder17"); // NOI18N
        KodeProsedurSekunder17.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder17KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder17);
        KodeProsedurSekunder17.setBounds(710, 980, 75, 23);

        KodeProsedurSekunder18.setHighlighter(null);
        KodeProsedurSekunder18.setName("KodeProsedurSekunder18"); // NOI18N
        KodeProsedurSekunder18.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KodeProsedurSekunder18KeyPressed(evt);
            }
        });
        FormInput.add(KodeProsedurSekunder18);
        KodeProsedurSekunder18.setBounds(710, 1010, 75, 23);

        ProsedurSekunder18.setHighlighter(null);
        ProsedurSekunder18.setName("ProsedurSekunder18"); // NOI18N
        ProsedurSekunder18.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ProsedurSekunder18KeyPressed(evt);
            }
        });
        FormInput.add(ProsedurSekunder18);
        ProsedurSekunder18.setBounds(150, 1010, 520, 23);

        jLabel57.setText("Prosedur Sekunder 18 :");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(0, 1010, 145, 23);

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
            Valid.pindah(evt,TCari,BtnDokter);
        }
}//GEN-LAST:event_TNoRwKeyPressed

    private void TPasienKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TPasienKeyPressed
        Valid.pindah(evt,TCari,BtnSimpan);
}//GEN-LAST:event_TPasienKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(TNoRw.getText().equals("")||TNoRM.getText().equals("")||TPasien.getText().equals("")){
            Valid.textKosong(TNoRw,"Pasien");
        }else if(KdDokter.getText().equals("")||NmDokter.getText().equals("")){
            Valid.textKosong(BtnDokter,"Dokter Penanggung Jawab");
        }else if(Keluhan.getText().equals("")){
            Valid.textKosong(Keluhan,"Keluhan utama riwayat penyakit yang postif");
        }else if(JalannyaPenyakit.getText().equals("")){
            Valid.textKosong(JalannyaPenyakit,"Jalannya penyakit selama perawatan");
        }else if(DiagnosaUtama.getText().equals("")){
            Valid.textKosong(DiagnosaUtama,"Diagnosa Utama");
        }else{
            if(Sequel.menyimpantf("resume_pasien","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","No.Rawat",56,new String[]{
                    TNoRw.getText(),KdDokter.getText(),Keluhan.getText(),JalannyaPenyakit.getText(),PemeriksaanPenunjang.getText(),HasilLaborat.getText(), 
                    DiagnosaUtama.getText(),KodeDiagnosaUtama.getText(),DiagnosaSekunder1.getText(),KodeDiagnosaSekunder1.getText(),DiagnosaSekunder2.getText(), 
                    KodeDiagnosaSekunder2.getText(),DiagnosaSekunder3.getText(),KodeDiagnosaSekunder3.getText(),DiagnosaSekunder4.getText(),KodeDiagnosaSekunder4.getText(), 
                    ProsedurUtama.getText(),KodeProsedurUtama.getText(),ProsedurSekunder1.getText(),KodeProsedurSekunder1.getText(),ProsedurSekunder2.getText(), 
                    KodeProsedurSekunder2.getText(),ProsedurSekunder3.getText(),KodeProsedurSekunder3.getText(),
                    ProsedurSekunder4.getText(),KodeProsedurSekunder4.getText(),ProsedurSekunder5.getText(),KodeProsedurSekunder5.getText(),
                    ProsedurSekunder6.getText(),KodeProsedurSekunder6.getText(),ProsedurSekunder7.getText(),KodeProsedurSekunder7.getText(),ProsedurSekunder8.getText(),KodeProsedurSekunder8.getText(),
                    ProsedurSekunder9.getText(),KodeProsedurSekunder9.getText(),ProsedurSekunder10.getText(),KodeProsedurSekunder10.getText(),ProsedurSekunder11.getText(),KodeProsedurSekunder11.getText(),
                    ProsedurSekunder12.getText(),KodeProsedurSekunder12.getText(),ProsedurSekunder13.getText(),KodeProsedurSekunder13.getText(),ProsedurSekunder14.getText(),KodeProsedurSekunder14.getText(),
                    ProsedurSekunder15.getText(),KodeProsedurSekunder15.getText(),ProsedurSekunder16.getText(),KodeProsedurSekunder16.getText(),
                    ProsedurSekunder17.getText(),KodeProsedurSekunder17.getText(),ProsedurSekunder18.getText(),KodeProsedurSekunder18.getText(),
                    Kondisi.getSelectedItem().toString(),Obat2an.getText()
                })==true){
                tabMode.addRow(new Object[]{
                    Tanggal.getText(),TNoRw.getText(),TNoRM.getText(),TPasien.getText(),KdDokter.getText(),NmDokter.getText(),Kondisi.getSelectedItem().toString(),
                    Keluhan.getText(),JalannyaPenyakit.getText(),PemeriksaanPenunjang.getText(),HasilLaborat.getText(),DiagnosaUtama.getText(),KodeDiagnosaUtama.getText(),
                    DiagnosaSekunder1.getText(),KodeDiagnosaSekunder1.getText(),DiagnosaSekunder2.getText(),KodeDiagnosaSekunder2.getText(),DiagnosaSekunder3.getText(),
                    KodeDiagnosaSekunder3.getText(),DiagnosaSekunder4.getText(),KodeDiagnosaSekunder4.getText(),ProsedurUtama.getText(),KodeProsedurUtama.getText(),
                    ProsedurSekunder1.getText(),KodeProsedurSekunder1.getText(),ProsedurSekunder2.getText(),KodeProsedurSekunder2.getText(),ProsedurSekunder3.getText(),
                    KodeProsedurSekunder3.getText(),ProsedurSekunder4.getText(),KodeProsedurSekunder4.getText(),ProsedurSekunder5.getText(),KodeProsedurSekunder5.getText(),
                    ProsedurSekunder6.getText(),KodeProsedurSekunder6.getText(),ProsedurSekunder7.getText(),KodeProsedurSekunder7.getText(),ProsedurSekunder8.getText(),KodeProsedurSekunder8.getText(),
                    ProsedurSekunder9.getText(),KodeProsedurSekunder9.getText(),ProsedurSekunder10.getText(),KodeProsedurSekunder10.getText(),ProsedurSekunder11.getText(),KodeProsedurSekunder11.getText(),
                    ProsedurSekunder12.getText(),KodeProsedurSekunder12.getText(),ProsedurSekunder13.getText(),KodeProsedurSekunder13.getText(),ProsedurSekunder14.getText(),KodeProsedurSekunder14.getText(),
                    ProsedurSekunder15.getText(),KodeProsedurSekunder15.getText(),ProsedurSekunder16.getText(),KodeProsedurSekunder16.getText(),
                    ProsedurSekunder17.getText(),KodeProsedurSekunder17.getText(),ProsedurSekunder18.getText(),KodeProsedurSekunder18.getText(),Obat2an.getText()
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
            Valid.pindah(evt,Obat2an,BtnBatal);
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
                if(KdDokter.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString())){
                    hapus();
                }else{
                    JOptionPane.showMessageDialog(null,"Hanya bisa dihapus oleh dokter yang bersangkutan..!!");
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
        if(TNoRw.getText().equals("")||TNoRM.getText().equals("")||TPasien.getText().equals("")){
            Valid.textKosong(TNoRw,"Pasien");
        }else if(KdDokter.getText().equals("")||NmDokter.getText().equals("")){
            Valid.textKosong(BtnDokter,"Dokter Penanggung Jawab");
        }else if(Keluhan.getText().equals("")){
            Valid.textKosong(Keluhan,"Keluhan utama riwayat penyakit yang postif");
        }else if(JalannyaPenyakit.getText().equals("")){
            Valid.textKosong(JalannyaPenyakit,"Jalannya penyakit selama perawatan");
        }else if(DiagnosaUtama.getText().equals("")){
            Valid.textKosong(DiagnosaUtama,"Diagnosa Utama");
        }else{
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    ganti();
                }else{
                    if(KdDokter.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString())){
                        ganti();
                    }else{
                        JOptionPane.showMessageDialog(null,"Hanya bisa diganti oleh dokter yang bersangkutan..!!");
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
        if(! TCari.getText().trim().equals("")){
            BtnCariActionPerformed(evt);
        }
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        }else if(tabMode.getRowCount()!=0){
            try{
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

                File f;
                BufferedWriter bw;
                StringBuilder htmlContent;

                String pilihan =(String) JOptionPane.showInputDialog(null,"Silahkan pilih laporan..!","Pilihan Cetak",JOptionPane.QUESTION_MESSAGE,null,new Object[]{"Laporan 1 (HTML)","Laporan 2 (WPS)","Laporan 3 (Excel)","Laporan 4 (CSV)","Laporan 5 (Jasper)"},"Laporan 1 (HTML)");
                if(pilihan==null){
                    pilihan="";
                }
                switch (pilihan) {
                    case "Laporan 1 (HTML)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "<tr class='isi'>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Penanggung Jawab</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pulang</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keluhan utama riwayat penyakit yang postif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jalannya penyakit selama perawatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pemeriksaan penunjang yang positif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil laboratorium yang positif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 5</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek5</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 6</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek6</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 7</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek7</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 8</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek8</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 9</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek9</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 10</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek10</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 11</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek11</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 12</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek12</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 13</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek13</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 14</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek14</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 15</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek15</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 16</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek16</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 17</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek17</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 18</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek18</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Obat-obatan waktu pulang/nasihat</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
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
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='3300px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataResumePasien.html");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='3300px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA RESUME PASIEN<br><br></font>"+
                                            "</td>"+
                                       "</tr>"+
                                    "</table>")
                        );
                        bw.close();
                        LoadHTML.setText("");
                        Desktop.getDesktop().browse(f.toURI());
                        break;
                    case "Laporan 2 (WPS)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "<tr class='isi'>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Penanggung Jawab</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pulang</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keluhan utama riwayat penyakit yang postif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jalannya penyakit selama perawatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pemeriksaan penunjang yang positif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil laboratorium yang positif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 5</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek5</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 6</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek6</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 7</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek7</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 8</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek8</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 9</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek9</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 10</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek10</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 11</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek11</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 12</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek12</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 13</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek13</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 14</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek14</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 15</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek15</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 16</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek16</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 17</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek17</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 18</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek18</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Obat-obatan waktu pulang/nasihat</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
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
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='3300px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataResumePasien.wps");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='3300px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA RESUME PASIEN<br><br></font>"+
                                            "</td>"+
                                       "</tr>"+
                                    "</table>")
                        );
                        bw.close();
                        LoadHTML.setText("");
                        Valid.panggilUrl2(f.toString());
                        break;
                    case "Laporan 3 (Excel)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "<tr class='isi'>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Penanggung Jawab</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pulang</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keluhan utama riwayat penyakit yang postif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jalannya penyakit selama perawatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pemeriksaan penunjang yang positif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil laboratorium yang positif</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD10 Sek 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 5</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek5</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 6</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek6</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 7</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek7</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 8</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek8</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 9</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek9</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 10</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek10</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 11</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek11</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 12</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek12</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 13</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek13</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 14</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek14</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 15</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek15</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 16</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek16</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 17</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek17</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Prosedur Sekunder 18</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ICD9 Sek18</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Obat-obatan waktu pulang/nasihat</b></td>"+
                            "</tr>"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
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
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='3300px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataResumePasien.xls");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='3300px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA RESUME PASIEN<br><br></font>"+
                                            "</td>"+
                                       "</tr>"+
                                    "</table>")
                        );
                        bw.close();
                        LoadHTML.setText("");
                        Valid.panggilUrl2(f.toString());
                        break;
                    case "Laporan 4 (CSV)":
                        htmlContent = new StringBuilder();
                        htmlContent.append(
                            "\"Tgl.Rawat\";\"No.Rawat\";\"No.RM\";\"Nama Pasien\";\"Kode Dokter\";\"Dokter Penanggung Jawab\";\"Pulang\";\"Keluhan utama riwayat penyakit yang postif\";\"Jalannya penyakit selama perawatan\";\"Pemeriksaan penunjang yang positif\";\"Hasil laboratorium yang positif\";\"Diagnosa Utama\";\"ICD10 Utama\";\"Diagnosa Sekunder 1\";\"ICD10 Sek 1\";\"Diagnosa Sekunder 2\";\"ICD10 Sek 2\";\"Diagnosa Sekunder 3\";\"ICD10 Sek 3\";\"Diagnosa Sekunder 4\";\"ICD10 Sek 4\";\"Prosedur Utama\";\"ICD9 Utama\";\"Prosedur Sekunder 1\";\"ICD9 Sek1\";\"Prosedur Sekunder 2\";\"ICD9 Sek2\";\"Prosedur Sekunder 3\";\"ICD9 Sek3\";\"Prosedur Sekunder 4\";\"ICD9 Sek4\";\"Prosedur Sekunder 5\";\"ICD9 Sek5\";\"Prosedur Sekunder 6\";\"ICD9 Sek6\";\"Prosedur Sekunder 7\";\"ICD9 Sek7\";\"Prosedur Sekunder 8\";\"ICD9 Sek8\";\"Prosedur Sekunder 9\";\"ICD9 Sek9\";\"Prosedur Sekunder 10\";\"ICD9 Sek10\";\"Prosedur Sekunder 11\";\"ICD9 Sek11\";\"Prosedur Sekunder 12\";\"ICD9 Sek12\";\"Prosedur Sekunder 13\";\"ICD9 Sek13\";\"Prosedur Sekunder 14\";\"ICD9 Sek14\";\"Prosedur Sekunder 15\";\"ICD9 Sek15\";\"Prosedur Sekunder 16\";\"ICD9 Sek16\";\"Prosedur Sekunder 17\";\"ICD9 Sek17\";\"Prosedur Sekunder 18\";\"ICD9 Sek18\";\"Obat-obatan waktu pulang/nasihat\"\n"
                        );
                        for (int i = 0; i < tabMode.getRowCount(); i++) {
                            htmlContent.append(
                                "\""+tbObat.getValueAt(i,0).toString()+"\";\""+tbObat.getValueAt(i,1).toString()+"\";\""+tbObat.getValueAt(i,2).toString()+"\";\""+tbObat.getValueAt(i,3).toString()+"\";\""+tbObat.getValueAt(i,4).toString()+"\";\""+tbObat.getValueAt(i,5).toString()+"\";\""+tbObat.getValueAt(i,6).toString()+"\";\""+tbObat.getValueAt(i,7).toString()+"\";\""+tbObat.getValueAt(i,8).toString()+"\";\""+tbObat.getValueAt(i,9).toString()+"\";\""+tbObat.getValueAt(i,10).toString()+"\";\""+tbObat.getValueAt(i,11).toString()+"\";\""+tbObat.getValueAt(i,12).toString()+"\";\""+tbObat.getValueAt(i,13).toString()+"\";\""+tbObat.getValueAt(i,14).toString()+"\";\""+tbObat.getValueAt(i,15).toString()+"\";\""+tbObat.getValueAt(i,16).toString()+"\";\""+tbObat.getValueAt(i,17).toString()+"\";\""+tbObat.getValueAt(i,18).toString()+"\";\""+tbObat.getValueAt(i,19).toString()+"\";\""+tbObat.getValueAt(i,20).toString()+"\";\""+tbObat.getValueAt(i,21).toString()+"\";\""+tbObat.getValueAt(i,22).toString()+"\";\""+tbObat.getValueAt(i,23).toString()+"\";\""+tbObat.getValueAt(i,24).toString()+"\";\""+tbObat.getValueAt(i,25).toString()+"\";\""+tbObat.getValueAt(i,26).toString()+"\";\""+tbObat.getValueAt(i,27).toString()+"\";\""+tbObat.getValueAt(i,28).toString()+"\";\""+tbObat.getValueAt(i,29).toString()+"\";\""+tbObat.getValueAt(i,30).toString()+"\";\""+tbObat.getValueAt(i,31).toString()+"\";\""+tbObat.getValueAt(i,32).toString()+"\";\""+tbObat.getValueAt(i,33).toString()+"\";\""+tbObat.getValueAt(i,34).toString()+"\";\""+tbObat.getValueAt(i,35).toString()+"\";\""+tbObat.getValueAt(i,36).toString()+"\";\""+tbObat.getValueAt(i,37).toString()+"\";\""+tbObat.getValueAt(i,38).toString()+"\";\""+tbObat.getValueAt(i,39).toString()+"\";\""+tbObat.getValueAt(i,40).toString()+"\";\""+tbObat.getValueAt(i,41).toString()+"\";\""+tbObat.getValueAt(i,42).toString()+"\";\""+tbObat.getValueAt(i,43).toString()+"\";\""+tbObat.getValueAt(i,44).toString()+"\";\""+tbObat.getValueAt(i,45).toString()+"\";\""+tbObat.getValueAt(i,46).toString()+"\";\""+tbObat.getValueAt(i,47).toString()+"\";\""+tbObat.getValueAt(i,48).toString()+"\";\""+tbObat.getValueAt(i,49).toString()+"\";\""+tbObat.getValueAt(i,50).toString()+"\";\""+tbObat.getValueAt(i,51).toString()+"\";\""+tbObat.getValueAt(i,52).toString()+"\";\""+tbObat.getValueAt(i,53).toString()+"\";\""+tbObat.getValueAt(i,54).toString()+"\";\""+tbObat.getValueAt(i,55).toString()+"\";\""+tbObat.getValueAt(i,56).toString()+"\";\""+tbObat.getValueAt(i,57).toString()+"\";\""+tbObat.getValueAt(i,58).toString()+"\";\""+tbObat.getValueAt(i,59).toString()+"\"\n"
                            );
                        }
                        f = new File("DataResumePasien.csv");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(htmlContent.toString());
                        bw.close();
                        htmlContent=null;
                        Valid.panggilUrl2(f.toString());
                        break;
                    case "Laporan 5 (Jasper)":
                        Map<String, Object> param = new HashMap<>();
                            param.put("namars",akses.getnamars());
                            param.put("alamatrs",akses.getalamatrs());
                            param.put("kotars",akses.getkabupatenrs());
                            param.put("propinsirs",akses.getpropinsirs());
                            param.put("kontakrs",akses.getkontakrs());
                            param.put("emailrs",akses.getemailrs());
                            param.put("logo",Sequel.cariGambar("select setting.logo from setting"));
                            if(TCari.getText().equals("")){
                                Valid.MyReportqry("rptDataResumePasien.jasper","report","::[ Data Resume Pasien ]::",
                                    "select reg_periksa.tgl_registrasi,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien, "+
                                    "resume_pasien.kd_dokter,dokter.nm_dokter,resume_pasien.kondisi_pulang,resume_pasien.keluhan_utama,resume_pasien.jalannya_penyakit, "+
                                    "resume_pasien.pemeriksaan_penunjang,resume_pasien.hasil_laborat,resume_pasien.diagnosa_utama,resume_pasien.kd_diagnosa_utama, "+
                                    "resume_pasien.diagnosa_sekunder,resume_pasien.kd_diagnosa_sekunder,resume_pasien.diagnosa_sekunder2,resume_pasien.kd_diagnosa_sekunder2, "+
                                    "resume_pasien.diagnosa_sekunder3,resume_pasien.kd_diagnosa_sekunder3,resume_pasien.diagnosa_sekunder4,resume_pasien.kd_diagnosa_sekunder4, "+
                                    "resume_pasien.prosedur_utama,resume_pasien.kd_prosedur_utama,resume_pasien.prosedur_sekunder,resume_pasien.kd_prosedur_sekunder, "+
                                    "resume_pasien.prosedur_sekunder2,resume_pasien.kd_prosedur_sekunder2,resume_pasien.prosedur_sekunder3,resume_pasien.kd_prosedur_sekunder3, "+
                                    "resume_pasien.prosedur_sekunder4,resume_pasien.kd_prosedur_sekunder4,resume_pasien.prosedur_sekunder5,resume_pasien.kd_prosedur_sekunder5,"+
                                    "resume_pasien.prosedur_sekunder6,resume_pasien.kd_prosedur_sekunder6,resume_pasien.prosedur_sekunder7,resume_pasien.kd_prosedur_sekunder7,"+
                                    "resume_pasien.prosedur_sekunder8,resume_pasien.kd_prosedur_sekunder8,resume_pasien.prosedur_sekunder9,resume_pasien.kd_prosedur_sekunder9,"+
                                    "resume_pasien.prosedur_sekunder10,resume_pasien.kd_prosedur_sekunder10,resume_pasien.prosedur_sekunder11,resume_pasien.kd_prosedur_sekunder11,"+
                                    "resume_pasien.prosedur_sekunder12,resume_pasien.kd_prosedur_sekunder12,resume_pasien.prosedur_sekunder13,resume_pasien.kd_prosedur_sekunder13,"+
                                    "resume_pasien.prosedur_sekunder14,resume_pasien.kd_prosedur_sekunder14,resume_pasien.prosedur_sekunder15,resume_pasien.kd_prosedur_sekunder15,"+
                                    "resume_pasien.prosedur_sekunder16,resume_pasien.kd_prosedur_sekunder16,resume_pasien.prosedur_sekunder17,resume_pasien.kd_prosedur_sekunder17,"+
                                    "resume_pasien.prosedur_sekunder18,resume_pasien.kd_prosedur_sekunder18,"+
                                    "resume_pasien.obat_pulang from resume_pasien inner join reg_periksa on resume_pasien.no_rawat=reg_periksa.no_rawat  "+
                                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join dokter on resume_pasien.kd_dokter=dokter.kd_dokter "+
                                    "where reg_periksa.tgl_registrasi between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' "+
                                    "order by reg_periksa.tgl_registrasi",param);
                            }else{
                                Valid.MyReportqry("rptDataResumePasien.jasper","report","::[ Data Resume Pasien ]::",
                                    "select reg_periksa.tgl_registrasi,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien, "+
                                    "resume_pasien.kd_dokter,dokter.nm_dokter,resume_pasien.kondisi_pulang,resume_pasien.keluhan_utama,resume_pasien.jalannya_penyakit, "+
                                    "resume_pasien.pemeriksaan_penunjang,resume_pasien.hasil_laborat,resume_pasien.diagnosa_utama,resume_pasien.kd_diagnosa_utama, "+
                                    "resume_pasien.diagnosa_sekunder,resume_pasien.kd_diagnosa_sekunder,resume_pasien.diagnosa_sekunder2,resume_pasien.kd_diagnosa_sekunder2, "+
                                    "resume_pasien.diagnosa_sekunder3,resume_pasien.kd_diagnosa_sekunder3,resume_pasien.diagnosa_sekunder4,resume_pasien.kd_diagnosa_sekunder4, "+
                                    "resume_pasien.prosedur_utama,resume_pasien.kd_prosedur_utama,resume_pasien.prosedur_sekunder,resume_pasien.kd_prosedur_sekunder, "+
                                    "resume_pasien.prosedur_sekunder2,resume_pasien.kd_prosedur_sekunder2,resume_pasien.prosedur_sekunder3,resume_pasien.kd_prosedur_sekunder3, "+
                                    "resume_pasien.prosedur_sekunder4,resume_pasien.kd_prosedur_sekunder4,resume_pasien.prosedur_sekunder5,resume_pasien.kd_prosedur_sekunder5,"+
                                    "resume_pasien.prosedur_sekunder6,resume_pasien.kd_prosedur_sekunder6,resume_pasien.prosedur_sekunder7,resume_pasien.kd_prosedur_sekunder7,"+
                                    "resume_pasien.prosedur_sekunder8,resume_pasien.kd_prosedur_sekunder8,resume_pasien.prosedur_sekunder9,resume_pasien.kd_prosedur_sekunder9,"+
                                    "resume_pasien.prosedur_sekunder10,resume_pasien.kd_prosedur_sekunder10,resume_pasien.prosedur_sekunder11,resume_pasien.kd_prosedur_sekunder11,"+
                                    "resume_pasien.prosedur_sekunder12,resume_pasien.kd_prosedur_sekunder12,resume_pasien.prosedur_sekunder13,resume_pasien.kd_prosedur_sekunder13,"+
                                    "resume_pasien.prosedur_sekunder14,resume_pasien.kd_prosedur_sekunder14,resume_pasien.prosedur_sekunder15,resume_pasien.kd_prosedur_sekunder15,"+
                                    "resume_pasien.prosedur_sekunder16,resume_pasien.kd_prosedur_sekunder16,resume_pasien.prosedur_sekunder17,resume_pasien.kd_prosedur_sekunder17,"+
                                    "resume_pasien.prosedur_sekunder18,resume_pasien.kd_prosedur_sekunder18,"+
                                    "resume_pasien.obat_pulang from resume_pasien inner join reg_periksa on resume_pasien.no_rawat=reg_periksa.no_rawat  "+
                                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join dokter on resume_pasien.kd_dokter=dokter.kd_dokter "+
                                    "where reg_periksa.tgl_registrasi between '"+Valid.SetTgl(DTPCari1.getSelectedItem()+"")+"' and '"+Valid.SetTgl(DTPCari2.getSelectedItem()+"")+"' and "+
                                    "(reg_periksa.no_rkm_medis like '%"+TCari.getText().trim()+"%' or pasien.nm_pasien like '%"+TCari.getText().trim()+"%' or "+
                                    "resume_pasien.kd_dokter like '%"+TCari.getText().trim()+"%' or dokter.nm_dokter like '%"+TCari.getText().trim()+"%' or "+
                                    "resume_pasien.kondisi_pulang like '%"+TCari.getText().trim()+"%' or resume_pasien.kd_diagnosa_utama like '%"+TCari.getText().trim()+"%' or "+
                                    "resume_pasien.diagnosa_utama like '%"+TCari.getText().trim()+"%' or resume_pasien.prosedur_utama like '%"+TCari.getText().trim()+"%' or "+
                                    "reg_periksa.no_rawat like '%"+TCari.getText().trim()+"%' or resume_pasien.kd_prosedur_utama like '%"+TCari.getText().trim()+"%') "+
                                    "order by reg_periksa.tgl_registrasi",param);
                            }

                        break;
                }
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
            runBackground(() ->tampil());
            TCari.setText("");
        }else{
            Valid.pindah(evt, BtnCari, TPasien);
        }
}//GEN-LAST:event_BtnAllKeyPressed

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

    private void DiagnosaSekunder2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaSekunder2KeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder1,KodeDiagnosaSekunder2);
    }//GEN-LAST:event_DiagnosaSekunder2KeyPressed

    private void DiagnosaUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DiagnosaUtamaKeyPressed
       Valid.pindah(evt,HasilLaborat,KodeDiagnosaUtama);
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
        Valid.pindah(evt,DiagnosaSekunder4,ProsedurUtama);
    }//GEN-LAST:event_KodeDiagnosaSekunder4KeyPressed

    private void ProsedurUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurUtamaKeyPressed
        Valid.pindah(evt,KodeDiagnosaSekunder4,KodeProsedurUtama);
    }//GEN-LAST:event_ProsedurUtamaKeyPressed

    private void KodeProsedurUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurUtamaKeyPressed
        Valid.pindah(evt,ProsedurUtama,ProsedurSekunder1);
    }//GEN-LAST:event_KodeProsedurUtamaKeyPressed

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
        Valid.pindah(evt,ProsedurSekunder3,Obat2an);
    }//GEN-LAST:event_KodeProsedurSekunder3KeyPressed

    private void ProsedurSekunder3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder3KeyPressed
        Valid.pindah(evt,KodeProsedurSekunder2,KodeProsedurSekunder3);
    }//GEN-LAST:event_ProsedurSekunder3KeyPressed

    private void KdDokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdDokterKeyPressed
        Valid.pindah(evt,TCari,Kondisi);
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
       Valid.pindah(evt,TCari,Kondisi);
    }//GEN-LAST:event_BtnDokterKeyPressed

    private void KondisiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KondisiKeyPressed
        Valid.pindah(evt, KdDokter, Keluhan);
    }//GEN-LAST:event_KondisiKeyPressed

    private void KeluhanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeluhanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            if(evt.isShiftDown()){
                JalannyaPenyakit.requestFocus();
            }
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Kondisi.requestFocus();
        }
    }//GEN-LAST:event_KeluhanKeyPressed

    private void JalannyaPenyakitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JalannyaPenyakitKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            if(evt.isShiftDown()){
                PemeriksaanPenunjang.requestFocus();
            }
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Keluhan.requestFocus();
        }
    }//GEN-LAST:event_JalannyaPenyakitKeyPressed

    private void PemeriksaanPenunjangKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PemeriksaanPenunjangKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            if(evt.isShiftDown()){
                HasilLaborat.requestFocus();
            }
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            JalannyaPenyakit.requestFocus();
        }
    }//GEN-LAST:event_PemeriksaanPenunjangKeyPressed

    private void HasilLaboratKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HasilLaboratKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            if(evt.isShiftDown()){
                DiagnosaUtama.requestFocus();
            }
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            PemeriksaanPenunjang.requestFocus();
        }
    }//GEN-LAST:event_HasilLaboratKeyPressed

    private void Obat2anKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Obat2anKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            if(evt.isShiftDown()){
                BtnSimpan.requestFocus();
            }
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            KodeProsedurSekunder3.requestFocus();
        }
    }//GEN-LAST:event_Obat2anKeyPressed

    private void MnLaporanResumeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnLaporanResumeActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();    
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            param.put("norawat",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            tanggal="";
            if(Sequel.cariIsi("select reg_periksa.status_lanjut from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()).equals("Ralan")){
                param.put("ruang",Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on reg_periksa.kd_poli=poliklinik.kd_poli where reg_periksa.no_rawat=?",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString()));
                tanggal=Sequel.cariIsi("select DATE_FORMAT(tgl_registrasi, '%d-%m-%Y') from reg_periksa where no_rawat=?",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
                param.put("tanggalkeluar",tanggal);
            }else{
                param.put("ruang",Sequel.cariIsi("select nm_bangsal from bangsal inner join kamar inner join kamar_inap on bangsal.kd_bangsal=kamar.kd_bangsal and kamar_inap.kd_kamar=kamar.kd_kamar where no_rawat=? order by tgl_masuk desc limit 1 ",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString()));
                tanggal=Sequel.cariIsi("select DATE_FORMAT(tgl_keluar, '%d-%m-%Y') from kamar_inap where no_rawat=? order by tgl_keluar desc limit 1 ",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
                param.put("tanggalkeluar",tanggal);
            }
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),5).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),4).toString():finger)+"\n"+tanggal); 
            
            Valid.MyReport("rptLaporanResume.jasper","report","::[ Laporan Resume Pasien ]::",param);
        }
    }//GEN-LAST:event_MnLaporanResumeActionPerformed

    private void BtnDokter1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter1ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            RMCariKeluhan carikeluhan=new RMCariKeluhan(null,false);
            carikeluhan.addWindowListener(new WindowListener() {
                @Override
                public void windowOpened(WindowEvent e) {}
                @Override
                public void windowClosing(WindowEvent e) {}
                @Override
                public void windowClosed(WindowEvent e) {
                    if(carikeluhan.getTable().getSelectedRow()!= -1){
                        Keluhan.append(carikeluhan.getTable().getValueAt(carikeluhan.getTable().getSelectedRow(),2).toString()+", ");
                        Keluhan.requestFocus();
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
            carikeluhan.setNoRawat(TNoRw.getText());
            carikeluhan.tampil();
            carikeluhan.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            carikeluhan.setLocationRelativeTo(internalFrame1);
            carikeluhan.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter1ActionPerformed

    private void BtnDokter2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter2ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            RMCariHasilRadiologi cariradiologi=new RMCariHasilRadiologi(null,false);
            cariradiologi.addWindowListener(new WindowListener() {
                @Override
                public void windowOpened(WindowEvent e) {}
                @Override
                public void windowClosing(WindowEvent e) {}
                @Override
                public void windowClosed(WindowEvent e) {
                    if(cariradiologi.getTable().getSelectedRow()!= -1){
                        PemeriksaanPenunjang.append(cariradiologi.getTable().getValueAt(cariradiologi.getTable().getSelectedRow(),2).toString()+", ");
                        PemeriksaanPenunjang.requestFocus();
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
            cariradiologi.setNoRawat(TNoRw.getText());
            cariradiologi.tampil();
            cariradiologi.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            cariradiologi.setLocationRelativeTo(internalFrame1);
            cariradiologi.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter2ActionPerformed

    private void BtnDokter3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter3ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            RMCariHasilLaborat carilaborat=new RMCariHasilLaborat(null,false);
            carilaborat.getTable().addKeyListener(new KeyListener() {
                @Override
                public void keyTyped(KeyEvent e) {}
                @Override
                public void keyPressed(KeyEvent e) {
                    if(e.getKeyCode()==KeyEvent.VK_SPACE){
                        if(carilaborat.getTable().getSelectedRow()!= -1){
                            HasilLaborat.append(carilaborat.getTable().getValueAt(carilaborat.getTable().getSelectedRow(),3).toString()+", ");
                            HasilLaborat.requestFocus();
                        }
                    }
                }
                @Override
                public void keyReleased(KeyEvent e) {}
            }); 

            carilaborat.BtnKeluar.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e) {
                    for (i= 0; i < carilaborat.getTable().getRowCount(); i++) {
                        if(carilaborat.getTable().getValueAt(i,0).toString().equals("true")){
                            HasilLaborat.append(carilaborat.getTable().getValueAt(i,3).toString()+", ");
                        }
                    }
                    HasilLaborat.requestFocus();
                }
            });
            carilaborat.setNoRawat(TNoRw.getText());
            carilaborat.tampil();
            carilaborat.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            carilaborat.setLocationRelativeTo(internalFrame1);
            carilaborat.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter3ActionPerformed

    private void MnInputDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnInputDiagnosaActionPerformed
        if(TNoRw.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null,"Maaf, Silahkan anda pilih dulu pasien...!!!");
            TCari.requestFocus();
        }else{
            DlgDiagnosaPenyakit penyakit=new DlgDiagnosaPenyakit(null,false);
                penyakit.addWindowListener(new WindowListener() {
                @Override
                public void windowOpened(WindowEvent e) {}
                @Override
                public void windowClosing(WindowEvent e) {}
                @Override
                public void windowClosed(WindowEvent e) {
                    runBackground(() ->tampil());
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
            penyakit.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            penyakit.setLocationRelativeTo(internalFrame1);
            penyakit.isCek();
            penyakit.setNoRm(TNoRw.getText(),DTPCari1.getDate(),DTPCari2.getDate(),Sequel.cariIsi("select reg_periksa.status_lanjut from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
            penyakit.setVisible(true);
        }
    }//GEN-LAST:event_MnInputDiagnosaActionPerformed

    private void BtnDokter4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter4ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            RMCariJumlahObat cariobat=new RMCariJumlahObat(null,false);
            cariobat.getTable().addKeyListener(new KeyListener() {
                @Override
                public void keyTyped(KeyEvent e) {}
                @Override
                public void keyPressed(KeyEvent e) {
                    if(e.getKeyCode()==KeyEvent.VK_SPACE){
                        if(cariobat.getTable().getSelectedRow()!= -1){
                            Obat2an.append(cariobat.getTable().getValueAt(cariobat.getTable().getSelectedRow(),3).toString()+", ");
                            Obat2an.requestFocus();
                        }
                    }
                }
                @Override
                public void keyReleased(KeyEvent e) {}
            }); 

            cariobat.BtnKeluar.addActionListener(new ActionListener(){
                @Override
                public void actionPerformed(ActionEvent e) {
                    for (i= 0; i < cariobat.getTable().getRowCount(); i++) {
                        if(cariobat.getTable().getValueAt(i,0).toString().equals("true")){
                            Obat2an.append(cariobat.getTable().getValueAt(i,3).toString()+", ");
                        }
                    }
                    Obat2an.requestFocus();
                }
            });
            cariobat.setNoRawat(TNoRw.getText());
            cariobat.tampil();
            cariobat.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            cariobat.setLocationRelativeTo(internalFrame1);
            cariobat.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter4ActionPerformed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void ppBerkasDigitalBtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppBerkasDigitalBtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis...!!!!");
            TCari.requestFocus();
        }else{
            if(tbObat.getSelectedRow()>-1){
                if(!tbObat.getValueAt(tbObat.getSelectedRow(),1).toString().equals("")){
                    this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                    DlgBerkasRawat berkas=new DlgBerkasRawat(null,true);
                    berkas.setJudul("::[ Berkas Digital Perawatan ]::","berkasrawat/pages");
                    try {
                        if(akses.gethapus_berkas_digital_perawatan()==true){
                            berkas.loadURL("http://"+koneksiDB.HOSTHYBRIDWEB()+":"+koneksiDB.PORTWEB()+"/"+koneksiDB.HYBRIDWEB()+"/"+"berkasrawat/login2.php?act=login&usere="+koneksiDB.USERHYBRIDWEB()+"&passwordte="+koneksiDB.PASHYBRIDWEB()+"&no_rawat="+tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
                        }else{
                            berkas.loadURL("http://"+koneksiDB.HOSTHYBRIDWEB()+":"+koneksiDB.PORTWEB()+"/"+koneksiDB.HYBRIDWEB()+"/"+"berkasrawat/login2nonhapus.php?act=login&usere="+koneksiDB.USERHYBRIDWEB()+"&passwordte="+koneksiDB.PASHYBRIDWEB()+"&no_rawat="+tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
                        }   
                    } catch (Exception ex) {
                        System.out.println("Notifikasi : "+ex);
                    }

                    berkas.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
                    berkas.setLocationRelativeTo(internalFrame1);
                    berkas.setVisible(true);
                    this.setCursor(Cursor.getDefaultCursor());
                }
            }
        }
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_ppBerkasDigitalBtnPrintActionPerformed

    private void MnSPBKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnSPBKActionPerformed
        if(TPasien.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null,"Maaf, Silahkan anda pilih dulu pasien...!!!");
        }else{
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());
            variabel="Atas Persetujuan Dokter";
            if(Sequel.cariInteger("select count(kamar_inap.no_rawat) from kamar_inap where kamar_inap.no_rawat=?",TNoRw.getText())>0){
                variabel="MRS";
            }
            if(Sequel.cariInteger("select count(rujuk.no_rawat) from rujuk where rujuk.no_rawat=?",TNoRw.getText())>0){
                variabel="Dirujuk";
            }
            param.put("carapulang",variabel);
            variabel=Sequel.cariIsi("select bridging_sep.tujuankunjungan from bridging_sep where bridging_sep.no_rawat=?",TNoRw.getText());
            param.put("tujuankunjungan","- "+(variabel.equals("0")?"Konsultasi dokter(pertama)":"Kunjungan Kontrol(ulangan)"));
            variabel=Sequel.cariIsi("select bridging_sep.flagprosedur from bridging_sep where bridging_sep.no_rawat=?",TNoRw.getText());
            param.put("flagprosedur",variabel.replaceAll("0","- Prosedur Tidak Berkelanjutan").replaceAll("1","- Prosedur dan Terapi Berkelanjutan"));
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),5).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),4).toString():finger)+"\n"+Valid.SetTgl3(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()));
            param.put("fingerpasien",Sequel.cariIsi("select sha1(sidikjaripasien.sidikjari) from sidikjaripasien where sidikjaripasien.no_rkm_medis=?",TNoRM.getText()));

            try {
                ps=koneksi.prepareStatement(
                    "select resume_pasien.keluhan_utama,resume_pasien.diagnosa_utama,resume_pasien.kd_diagnosa_utama,resume_pasien.diagnosa_sekunder,resume_pasien.kd_diagnosa_sekunder,"+
                    "resume_pasien.diagnosa_sekunder2,resume_pasien.kd_diagnosa_sekunder2,resume_pasien.diagnosa_sekunder3,resume_pasien.kd_diagnosa_sekunder3,resume_pasien.diagnosa_sekunder4,"+
                    "resume_pasien.kd_diagnosa_sekunder4,resume_pasien.prosedur_utama,resume_pasien.kd_prosedur_utama,resume_pasien.prosedur_sekunder,resume_pasien.kd_prosedur_sekunder "+
                    "from resume_pasien where resume_pasien.no_rawat=?");
                try {
                    ps.setString(1,TNoRw.getText());
                    rs=ps.executeQuery();
                    if(rs.next()){
                        param.put("anamnesa",rs.getString("keluhan_utama"));
                        param.put("diagnosa1",rs.getString("diagnosa_utama"));
                        param.put("icdx1",rs.getString("kd_diagnosa_utama"));
                        param.put("diagnosa2",rs.getString("diagnosa_sekunder"));
                        param.put("icdx2",rs.getString("kd_diagnosa_sekunder"));
                        param.put("diagnosa3",rs.getString("diagnosa_sekunder2"));
                        param.put("icdx3",rs.getString("kd_diagnosa_sekunder2"));
                        param.put("diagnosa4",rs.getString("diagnosa_sekunder3"));
                        param.put("icdx4",rs.getString("kd_diagnosa_sekunder3"));
                        param.put("prosedur1",rs.getString("prosedur_utama"));
                        param.put("icd91",rs.getString("kd_prosedur_utama"));
                        param.put("prosedur2",rs.getString("prosedur_sekunder"));
                        param.put("icd92",rs.getString("kd_prosedur_sekunder"));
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

            param.put("logo",Sequel.cariGambar("select setting.logo from setting"));
            Valid.MyReportqry("rptSBPK.jasper","report","::[ Surat Bukti Pelayanan Kesehatan ]::",
                "select reg_periksa.no_reg,reg_periksa.no_rawat,reg_periksa.tgl_registrasi,"+
                "reg_periksa.jam_reg, reg_periksa.kd_dokter,dokter.nm_dokter,dokter.no_ijn_praktek,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,concat(reg_periksa.umurdaftar,' ',reg_periksa.sttsumur)as umur,poliklinik.nm_poli," +
                "reg_periksa.p_jawab,reg_periksa.almt_pj,reg_periksa.hubunganpj,reg_periksa.biaya_reg," +
                "reg_periksa.stts_daftar,penjab.png_jawab,pasien.no_peserta,pasien.tgl_lahir,pasien.tmp_lahir " +
                "from reg_periksa inner join dokter inner join pasien inner join poliklinik inner join penjab " +
                "on reg_periksa.kd_dokter=dokter.kd_dokter and reg_periksa.no_rkm_medis=pasien.no_rkm_medis and reg_periksa.kd_pj=penjab.kd_pj and reg_periksa.kd_poli=poliklinik.kd_poli "+
                "where reg_periksa.no_rawat='"+TNoRw.getText()+"' ",param);
            this.setCursor(Cursor.getDefaultCursor());
        }
    }//GEN-LAST:event_MnSPBKActionPerformed

    private void MnSPBK2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnSPBK2ActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();    
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());   
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
            param.put("norawat",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            variabel="Atas Persetujuan Dokter";
            if(Sequel.cariInteger("select count(kamar_inap.no_rawat) from kamar_inap where kamar_inap.no_rawat=?",TNoRw.getText())>0){
                variabel="MRS";
            }
            if(Sequel.cariInteger("select count(rujuk.no_rawat) from rujuk where rujuk.no_rawat=?",TNoRw.getText())>0){
                variabel="Dirujuk";
            }
            param.put("carapulang",variabel);
            variabel=Sequel.cariIsi("select bridging_sep.tujuankunjungan from bridging_sep where bridging_sep.no_rawat=?",TNoRw.getText());
            param.put("tujuankunjungan","- "+(variabel.equals("0")?"Konsultasi dokter(pertama)":"Kunjungan Kontrol(ulangan)"));
            variabel=Sequel.cariIsi("select bridging_sep.flagprosedur from bridging_sep where bridging_sep.no_rawat=?",TNoRw.getText());
            param.put("flagprosedur",variabel.replaceAll("0","- Prosedur Tidak Berkelanjutan").replaceAll("1","- Prosedur dan Terapi Berkelanjutan"));
            
            tanggal="";
            if(Sequel.cariIsi("select reg_periksa.status_lanjut from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()).equals("Ralan")){
                param.put("ruang",Sequel.cariIsi("select poliklinik.nm_poli from poliklinik inner join reg_periksa on reg_periksa.kd_poli=poliklinik.kd_poli where reg_periksa.no_rawat=?",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString()));
                tanggal=Sequel.cariIsi("select DATE_FORMAT(tgl_registrasi, '%d-%m-%Y') from reg_periksa where no_rawat=?",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
                param.put("tanggalkeluar",tanggal);
            }else{
                param.put("ruang",Sequel.cariIsi("select nm_bangsal from bangsal inner join kamar inner join kamar_inap on bangsal.kd_bangsal=kamar.kd_bangsal and kamar_inap.kd_kamar=kamar.kd_kamar where no_rawat=? order by tgl_masuk desc limit 1 ",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString()));
                tanggal=Sequel.cariIsi("select DATE_FORMAT(tgl_keluar, '%d-%m-%Y') from kamar_inap where no_rawat=? order by tgl_keluar desc limit 1 ",tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
                param.put("tanggalkeluar",tanggal);
            }
            finger=Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?",tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            param.put("finger","Dikeluarkan di "+akses.getnamars()+", Kabupaten/Kota "+akses.getkabupatenrs()+"\nDitandatangani secara elektronik oleh "+tbObat.getValueAt(tbObat.getSelectedRow(),5).toString()+"\nID "+(finger.equals("")?tbObat.getValueAt(tbObat.getSelectedRow(),4).toString():finger)+"\n"+tanggal); 
            param.put("fingerpasien",Sequel.cariIsi("select sha1(sidikjaripasien.sidikjari) from sidikjaripasien where sidikjaripasien.no_rkm_medis=?",TNoRM.getText()));

            Valid.MyReport("rptSBPK3.jasper","report","::[ Surat Bukti Pelayanan Kesehatan ]::",param);
        }
    }//GEN-LAST:event_MnSPBK2ActionPerformed

    private void BtnDokter5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter5ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            RMCariPemeriksaan caripemeriksaan=new RMCariPemeriksaan(null,false);
            caripemeriksaan.addWindowListener(new WindowListener() {
                @Override
                public void windowOpened(WindowEvent e) {}
                @Override
                public void windowClosing(WindowEvent e) {}
                @Override
                public void windowClosed(WindowEvent e) {
                    if(caripemeriksaan.getTable().getSelectedRow()!= -1){
                        Keluhan.append(caripemeriksaan.getTable().getValueAt(caripemeriksaan.getTable().getSelectedRow(),2).toString()+", ");
                        Keluhan.requestFocus();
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
            caripemeriksaan.setNoRawat(TNoRw.getText());
            caripemeriksaan.tampil();
            caripemeriksaan.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            caripemeriksaan.setLocationRelativeTo(internalFrame1);
            caripemeriksaan.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter5ActionPerformed

    private void BtnDokter6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter6ActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        RMRiwayatPerawatan resume=new RMRiwayatPerawatan(null,true);
        resume.setNoRm(TNoRM.getText(),TPasien.getText());
        resume.setSize(internalFrame1.getWidth(),internalFrame1.getHeight());
        resume.setLocationRelativeTo(internalFrame1);
        resume.setVisible(true);
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnDokter6ActionPerformed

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

    private void ProsedurSekunder11KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder11KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder11KeyPressed

    private void KodeProsedurSekunder11KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder11KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder11KeyPressed

    private void KodeProsedurSekunder12KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder12KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder12KeyPressed

    private void ProsedurSekunder12KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder12KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder12KeyPressed

    private void ProsedurSekunder13KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder13KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder13KeyPressed

    private void KodeProsedurSekunder13KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder13KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder13KeyPressed

    private void ProsedurSekunder14KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder14KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder14KeyPressed

    private void KodeProsedurSekunder14KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder14KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder14KeyPressed

    private void KodeProsedurSekunder15KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder15KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder15KeyPressed

    private void ProsedurSekunder15KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder15KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder15KeyPressed

    private void ProsedurSekunder16KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder16KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder16KeyPressed

    private void KodeProsedurSekunder16KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder16KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder16KeyPressed

    private void ProsedurSekunder17KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder17KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder17KeyPressed

    private void KodeProsedurSekunder17KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder17KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder17KeyPressed

    private void KodeProsedurSekunder18KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KodeProsedurSekunder18KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_KodeProsedurSekunder18KeyPressed

    private void ProsedurSekunder18KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ProsedurSekunder18KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ProsedurSekunder18KeyPressed
	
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
            RMDataResumePasien dialog = new RMDataResumePasien(new javax.swing.JFrame(), true);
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
    private widget.editorpane LoadHTML;
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnDokter;
    private widget.Button BtnDokter1;
    private widget.Button BtnDokter2;
    private widget.Button BtnDokter3;
    private widget.Button BtnDokter4;
    private widget.Button BtnDokter5;
    private widget.Button BtnDokter6;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.TextBox DiagnosaSekunder1;
    private widget.TextBox DiagnosaSekunder2;
    private widget.TextBox DiagnosaSekunder3;
    private widget.TextBox DiagnosaSekunder4;
    private widget.TextBox DiagnosaUtama;
    private widget.PanelBiasa FormInput;
    private widget.TextArea HasilLaborat;
    private widget.TextArea JalannyaPenyakit;
    private widget.TextArea Keluhan;
    private widget.TextBox KodeDiagnosaSekunder1;
    private widget.TextBox KodeDiagnosaSekunder2;
    private widget.TextBox KodeDiagnosaSekunder3;
    private widget.TextBox KodeDiagnosaSekunder4;
    private widget.TextBox KodeDiagnosaUtama;
    private widget.TextBox KdDokter;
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
    private widget.TextBox KodeProsedurSekunder2;
    private widget.TextBox KodeProsedurSekunder3;
    private widget.TextBox KodeProsedurSekunder4;
    private widget.TextBox KodeProsedurSekunder5;
    private widget.TextBox KodeProsedurSekunder6;
    private widget.TextBox KodeProsedurSekunder7;
    private widget.TextBox KodeProsedurSekunder8;
    private widget.TextBox KodeProsedurSekunder9;
    private widget.TextBox KodeProsedurUtama;
    private widget.ComboBox Kondisi;
    private widget.Label LCount;
    private javax.swing.JMenuItem MnInputDiagnosa;
    private javax.swing.JMenuItem MnLaporanResume;
    private javax.swing.JMenuItem MnSPBK;
    private javax.swing.JMenuItem MnSPBK2;
    private widget.TextBox NmDokter;
    private widget.TextArea Obat2an;
    private javax.swing.JPanel PanelInput;
    private widget.TextArea PemeriksaanPenunjang;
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
    private widget.TextBox ProsedurSekunder2;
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
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.TextBox Tanggal;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel10;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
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
    private widget.Label jLabel4;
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
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.Label label14;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private javax.swing.JMenuItem ppBerkasDigital;
    private widget.ScrollPane scrollInput;
    private widget.ScrollPane scrollPane2;
    private widget.ScrollPane scrollPane3;
    private widget.ScrollPane scrollPane4;
    private widget.ScrollPane scrollPane5;
    private widget.ScrollPane scrollPane6;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try{
            if(TCari.getText().equals("")){
                ps=koneksi.prepareStatement(
                    "select reg_periksa.tgl_registrasi,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien, "+
                    "resume_pasien.kd_dokter,dokter.nm_dokter,resume_pasien.kondisi_pulang,resume_pasien.keluhan_utama,resume_pasien.jalannya_penyakit, "+
                    "resume_pasien.pemeriksaan_penunjang,resume_pasien.hasil_laborat,resume_pasien.diagnosa_utama,resume_pasien.kd_diagnosa_utama, "+
                    "resume_pasien.diagnosa_sekunder,resume_pasien.kd_diagnosa_sekunder,resume_pasien.diagnosa_sekunder2,resume_pasien.kd_diagnosa_sekunder2, "+
                    "resume_pasien.diagnosa_sekunder3,resume_pasien.kd_diagnosa_sekunder3,resume_pasien.diagnosa_sekunder4,resume_pasien.kd_diagnosa_sekunder4, "+
                    "resume_pasien.prosedur_utama,resume_pasien.kd_prosedur_utama,resume_pasien.prosedur_sekunder,resume_pasien.kd_prosedur_sekunder, "+
                    "resume_pasien.prosedur_sekunder2,resume_pasien.kd_prosedur_sekunder2,resume_pasien.prosedur_sekunder3,resume_pasien.kd_prosedur_sekunder3, "+
                    "resume_pasien.prosedur_sekunder4,resume_pasien.kd_prosedur_sekunder4,resume_pasien.prosedur_sekunder5,resume_pasien.kd_prosedur_sekunder5,"+
                    "resume_pasien.prosedur_sekunder6,resume_pasien.kd_prosedur_sekunder6,resume_pasien.prosedur_sekunder7,resume_pasien.kd_prosedur_sekunder7,"+
                    "resume_pasien.prosedur_sekunder8,resume_pasien.kd_prosedur_sekunder8,resume_pasien.prosedur_sekunder9,resume_pasien.kd_prosedur_sekunder9,"+
                    "resume_pasien.prosedur_sekunder10,resume_pasien.kd_prosedur_sekunder10,resume_pasien.prosedur_sekunder11,resume_pasien.kd_prosedur_sekunder11,"+
                    "resume_pasien.prosedur_sekunder12,resume_pasien.kd_prosedur_sekunder12,resume_pasien.prosedur_sekunder13,resume_pasien.kd_prosedur_sekunder13,"+
                    "resume_pasien.prosedur_sekunder14,resume_pasien.kd_prosedur_sekunder14,resume_pasien.prosedur_sekunder15,resume_pasien.kd_prosedur_sekunder15,"+
                    "resume_pasien.prosedur_sekunder16,resume_pasien.kd_prosedur_sekunder16,resume_pasien.prosedur_sekunder17,resume_pasien.kd_prosedur_sekunder17,"+
                    "resume_pasien.prosedur_sekunder18,resume_pasien.kd_prosedur_sekunder18,"+
                    "resume_pasien.obat_pulang from resume_pasien inner join reg_periksa on resume_pasien.no_rawat=reg_periksa.no_rawat  "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join dokter on resume_pasien.kd_dokter=dokter.kd_dokter "+
                    "where reg_periksa.tgl_registrasi between ? and ? order by reg_periksa.tgl_registrasi");
            }else{
                ps=koneksi.prepareStatement(
                    "select reg_periksa.tgl_registrasi,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien, "+
                    "resume_pasien.kd_dokter,dokter.nm_dokter,resume_pasien.kondisi_pulang,resume_pasien.keluhan_utama,resume_pasien.jalannya_penyakit, "+
                    "resume_pasien.pemeriksaan_penunjang,resume_pasien.hasil_laborat,resume_pasien.diagnosa_utama,resume_pasien.kd_diagnosa_utama, "+
                    "resume_pasien.diagnosa_sekunder,resume_pasien.kd_diagnosa_sekunder,resume_pasien.diagnosa_sekunder2,resume_pasien.kd_diagnosa_sekunder2, "+
                    "resume_pasien.diagnosa_sekunder3,resume_pasien.kd_diagnosa_sekunder3,resume_pasien.diagnosa_sekunder4,resume_pasien.kd_diagnosa_sekunder4, "+
                    "resume_pasien.prosedur_utama,resume_pasien.kd_prosedur_utama,resume_pasien.prosedur_sekunder,resume_pasien.kd_prosedur_sekunder, "+
                    "resume_pasien.prosedur_sekunder2,resume_pasien.kd_prosedur_sekunder2,resume_pasien.prosedur_sekunder3,resume_pasien.kd_prosedur_sekunder3,"+
                    "resume_pasien.prosedur_sekunder4,resume_pasien.kd_prosedur_sekunder4,resume_pasien.prosedur_sekunder5,resume_pasien.kd_prosedur_sekunder5,"+
                    "resume_pasien.prosedur_sekunder6,resume_pasien.kd_prosedur_sekunder6,resume_pasien.prosedur_sekunder7,resume_pasien.kd_prosedur_sekunder7,"+
                    "resume_pasien.prosedur_sekunder8,resume_pasien.kd_prosedur_sekunder8,resume_pasien.prosedur_sekunder9,resume_pasien.kd_prosedur_sekunder9,"+
                    "resume_pasien.prosedur_sekunder10,resume_pasien.kd_prosedur_sekunder10,resume_pasien.prosedur_sekunder11,resume_pasien.kd_prosedur_sekunder11,"+
                    "resume_pasien.prosedur_sekunder12,resume_pasien.kd_prosedur_sekunder12,resume_pasien.prosedur_sekunder13,resume_pasien.kd_prosedur_sekunder13,"+
                    "resume_pasien.prosedur_sekunder14,resume_pasien.kd_prosedur_sekunder14,resume_pasien.prosedur_sekunder15,resume_pasien.kd_prosedur_sekunder15,"+
                    "resume_pasien.prosedur_sekunder16,resume_pasien.kd_prosedur_sekunder16,resume_pasien.prosedur_sekunder17,resume_pasien.kd_prosedur_sekunder17,"+
                    "resume_pasien.prosedur_sekunder18,resume_pasien.kd_prosedur_sekunder18,"+
                    "resume_pasien.obat_pulang from resume_pasien inner join reg_periksa on resume_pasien.no_rawat=reg_periksa.no_rawat  "+
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join dokter on resume_pasien.kd_dokter=dokter.kd_dokter "+
                    "where reg_periksa.tgl_registrasi between ? and ? and "+
                    "(reg_periksa.no_rkm_medis like ? or pasien.nm_pasien like ? or resume_pasien.kd_dokter like ? or "+
                    "dokter.nm_dokter like ? or resume_pasien.kondisi_pulang like ? or resume_pasien.kd_diagnosa_utama like ? or "+
                    "resume_pasien.diagnosa_utama like ? or resume_pasien.prosedur_utama like ? or reg_periksa.no_rawat like ? or "+
                    "resume_pasien.kd_prosedur_utama like ?) order by reg_periksa.tgl_registrasi");
            }
            try {
                if(TCari.getText().equals("")){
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
                }   
                rs=ps.executeQuery();
                while(rs.next()){
                    tabMode.addRow(new Object[]{
                        rs.getString("tgl_registrasi"),rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("kd_dokter"),rs.getString("nm_dokter"),rs.getString("kondisi_pulang"),rs.getString("keluhan_utama"),
                        rs.getString("jalannya_penyakit"),rs.getString("pemeriksaan_penunjang"),rs.getString("hasil_laborat"),rs.getString("diagnosa_utama"),
                        rs.getString("kd_diagnosa_utama"),rs.getString("diagnosa_sekunder"),rs.getString("kd_diagnosa_sekunder"),rs.getString("diagnosa_sekunder2"),
                        rs.getString("kd_diagnosa_sekunder2"),rs.getString("diagnosa_sekunder3"),rs.getString("kd_diagnosa_sekunder3"),rs.getString("diagnosa_sekunder4"),
                        rs.getString("kd_diagnosa_sekunder4"),rs.getString("prosedur_utama"),rs.getString("kd_prosedur_utama"),rs.getString("prosedur_sekunder"),
                        rs.getString("kd_prosedur_sekunder"),rs.getString("prosedur_sekunder2"),rs.getString("kd_prosedur_sekunder2"),rs.getString("prosedur_sekunder3"),
                        rs.getString("kd_prosedur_sekunder3"),rs.getString("prosedur_sekunder4"),rs.getString("kd_prosedur_sekunder4"),rs.getString("prosedur_sekunder5"),rs.getString("kd_prosedur_sekunder5"),
                        rs.getString("prosedur_sekunder6"),rs.getString("kd_prosedur_sekunder6"),rs.getString("prosedur_sekunder7"),rs.getString("kd_prosedur_sekunder7"),
                        rs.getString("prosedur_sekunder8"),rs.getString("kd_prosedur_sekunder8"),rs.getString("prosedur_sekunder9"),rs.getString("kd_prosedur_sekunder9"),
                        rs.getString("prosedur_sekunder10"),rs.getString("kd_prosedur_sekunder10"),rs.getString("prosedur_sekunder11"),rs.getString("kd_prosedur_sekunder11"),
                        rs.getString("prosedur_sekunder12"),rs.getString("kd_prosedur_sekunder12"),rs.getString("prosedur_sekunder13"),rs.getString("kd_prosedur_sekunder13"),
                        rs.getString("prosedur_sekunder14"),rs.getString("kd_prosedur_sekunder14"),rs.getString("prosedur_sekunder15"),rs.getString("kd_prosedur_sekunder15"),
                        rs.getString("prosedur_sekunder16"),rs.getString("kd_prosedur_sekunder16"),rs.getString("prosedur_sekunder17"),rs.getString("kd_prosedur_sekunder17"),
                        rs.getString("prosedur_sekunder18"),rs.getString("kd_prosedur_sekunder18"),rs.getString("obat_pulang") 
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

    public void emptTeks() {
        Keluhan.setText("");
        JalannyaPenyakit.setText("");
        PemeriksaanPenunjang.setText("");
        HasilLaborat.setText("");
        Obat2an.setText("");
        DiagnosaUtama.setText("");
        DiagnosaSekunder1.setText("");
        DiagnosaSekunder2.setText("");
        DiagnosaSekunder3.setText("");
        DiagnosaSekunder4.setText("");
        ProsedurUtama.setText("");
        ProsedurSekunder1.setText("");
        ProsedurSekunder2.setText("");
        ProsedurSekunder3.setText("");
        ProsedurSekunder4.setText("");
        ProsedurSekunder5.setText("");
        ProsedurSekunder6.setText("");
        ProsedurSekunder7.setText("");
        ProsedurSekunder8.setText("");
        ProsedurSekunder9.setText("");
        ProsedurSekunder10.setText("");
        ProsedurSekunder11.setText("");
        ProsedurSekunder12.setText("");
        ProsedurSekunder13.setText("");
        ProsedurSekunder14.setText("");
        ProsedurSekunder15.setText("");
        ProsedurSekunder16.setText("");
        ProsedurSekunder17.setText("");
        ProsedurSekunder18.setText("");
        KodeDiagnosaUtama.setText("");
        KodeDiagnosaSekunder1.setText("");
        KodeDiagnosaSekunder2.setText("");
        KodeDiagnosaSekunder3.setText("");
        KodeDiagnosaSekunder4.setText("");
        KodeProsedurUtama.setText("");
        KodeProsedurSekunder1.setText("");
        KodeProsedurSekunder2.setText("");
        KodeProsedurSekunder3.setText("");
        KodeProsedurSekunder4.setText("");
        KodeProsedurSekunder5.setText("");
        KodeProsedurSekunder6.setText("");
        KodeProsedurSekunder7.setText("");
        KodeProsedurSekunder8.setText("");
        KodeProsedurSekunder9.setText("");
        KodeProsedurSekunder10.setText("");
        KodeProsedurSekunder11.setText("");
        KodeProsedurSekunder12.setText("");
        KodeProsedurSekunder13.setText("");
        KodeProsedurSekunder14.setText("");
        KodeProsedurSekunder15.setText("");
        KodeProsedurSekunder16.setText("");
        KodeProsedurSekunder17.setText("");
        KodeProsedurSekunder18.setText("");
        Kondisi.requestFocus();
    } 

    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            Tanggal.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());  
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());  
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());  
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());  
            Kondisi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());  
            Keluhan.setText(tbObat.getValueAt(tbObat.getSelectedRow(),7).toString()); 
            JalannyaPenyakit.setText(tbObat.getValueAt(tbObat.getSelectedRow(),8).toString());   
            PemeriksaanPenunjang.setText(tbObat.getValueAt(tbObat.getSelectedRow(),9).toString());  
            HasilLaborat.setText(tbObat.getValueAt(tbObat.getSelectedRow(),10).toString());  
            DiagnosaUtama.setText(tbObat.getValueAt(tbObat.getSelectedRow(),11).toString());  
            KodeDiagnosaUtama.setText(tbObat.getValueAt(tbObat.getSelectedRow(),12).toString());
            DiagnosaSekunder1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),13).toString());  
            KodeDiagnosaSekunder1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),14).toString());    
            DiagnosaSekunder2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),15).toString());  
            KodeDiagnosaSekunder2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),16).toString());    
            DiagnosaSekunder3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),17).toString());  
            KodeDiagnosaSekunder3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),18).toString());    
            DiagnosaSekunder4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),19).toString());  
            KodeDiagnosaSekunder4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),20).toString());    
            ProsedurUtama.setText(tbObat.getValueAt(tbObat.getSelectedRow(),21).toString());  
            KodeProsedurUtama.setText(tbObat.getValueAt(tbObat.getSelectedRow(),22).toString());     
            ProsedurSekunder1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),23).toString());  
            KodeProsedurSekunder1.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString()); 
            ProsedurSekunder2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());  
            KodeProsedurSekunder2.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString()); 
            ProsedurSekunder3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());  
            KodeProsedurSekunder3.setText(tbObat.getValueAt(tbObat.getSelectedRow(),28).toString()); 
            ProsedurSekunder4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),29).toString());  
            KodeProsedurSekunder4.setText(tbObat.getValueAt(tbObat.getSelectedRow(),30).toString()); 
            ProsedurSekunder5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),31).toString());  
            KodeProsedurSekunder5.setText(tbObat.getValueAt(tbObat.getSelectedRow(),32).toString());  
            ProsedurSekunder6.setText(tbObat.getValueAt(tbObat.getSelectedRow(),33).toString());  
            KodeProsedurSekunder6.setText(tbObat.getValueAt(tbObat.getSelectedRow(),34).toString());  
            ProsedurSekunder7.setText(tbObat.getValueAt(tbObat.getSelectedRow(),35).toString());  
            KodeProsedurSekunder7.setText(tbObat.getValueAt(tbObat.getSelectedRow(),36).toString());  
            ProsedurSekunder8.setText(tbObat.getValueAt(tbObat.getSelectedRow(),37).toString());  
            KodeProsedurSekunder8.setText(tbObat.getValueAt(tbObat.getSelectedRow(),38).toString());  
            ProsedurSekunder9.setText(tbObat.getValueAt(tbObat.getSelectedRow(),39).toString());  
            KodeProsedurSekunder9.setText(tbObat.getValueAt(tbObat.getSelectedRow(),40).toString());  
            ProsedurSekunder10.setText(tbObat.getValueAt(tbObat.getSelectedRow(),41).toString());  
            KodeProsedurSekunder10.setText(tbObat.getValueAt(tbObat.getSelectedRow(),42).toString());  
            ProsedurSekunder11.setText(tbObat.getValueAt(tbObat.getSelectedRow(),43).toString());  
            KodeProsedurSekunder11.setText(tbObat.getValueAt(tbObat.getSelectedRow(),44).toString());  
            ProsedurSekunder12.setText(tbObat.getValueAt(tbObat.getSelectedRow(),45).toString());  
            KodeProsedurSekunder13.setText(tbObat.getValueAt(tbObat.getSelectedRow(),46).toString());  
            ProsedurSekunder14.setText(tbObat.getValueAt(tbObat.getSelectedRow(),47).toString());  
            KodeProsedurSekunder14.setText(tbObat.getValueAt(tbObat.getSelectedRow(),48).toString()); 
            ProsedurSekunder15.setText(tbObat.getValueAt(tbObat.getSelectedRow(),49).toString());  
            KodeProsedurSekunder15.setText(tbObat.getValueAt(tbObat.getSelectedRow(),50).toString());  
            ProsedurSekunder16.setText(tbObat.getValueAt(tbObat.getSelectedRow(),51).toString());  
            KodeProsedurSekunder16.setText(tbObat.getValueAt(tbObat.getSelectedRow(),52).toString());  
            ProsedurSekunder17.setText(tbObat.getValueAt(tbObat.getSelectedRow(),53).toString());  
            KodeProsedurSekunder17.setText(tbObat.getValueAt(tbObat.getSelectedRow(),54).toString()); 
            ProsedurSekunder18.setText(tbObat.getValueAt(tbObat.getSelectedRow(),55).toString());  
            KodeProsedurSekunder18.setText(tbObat.getValueAt(tbObat.getSelectedRow(),56).toString());
            Obat2an.setText(tbObat.getValueAt(tbObat.getSelectedRow(),57).toString());     
        }
    }

    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,concat(pasien.nm_pasien,' (',reg_periksa.umurdaftar,' ',reg_periksa.sttsumur,')') as pasien,reg_periksa.tgl_registrasi from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,TNoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    TPasien.setText(rs.getString("pasien"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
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
        isRawat();
        Tanggal.setText(Valid.SetTgl(DTPCari1.getSelectedItem()+""));
        DTPCari2.setDate(tgl2);    
        ChkInput.setSelected(true);
        isForm();
        Kondisi.requestFocus();
        try {
            ps=koneksi.prepareStatement(
                    "select diagnosa_pasien.kd_penyakit,penyakit.nm_penyakit,diagnosa_pasien.prioritas "+
                    "from diagnosa_pasien inner join penyakit on diagnosa_pasien.kd_penyakit=penyakit.kd_penyakit "+
                    "where diagnosa_pasien.no_rawat=? and diagnosa_pasien.status='Ralan' order by diagnosa_pasien.prioritas ");
            try {
                ps.setString(1,norwt);
                rs=ps.executeQuery();
                while(rs.next()){
                    if(rs.getInt("prioritas")==1){
                        KodeDiagnosaUtama.setText(rs.getString("kd_penyakit"));
                        DiagnosaUtama.setText(rs.getString("nm_penyakit"));
                    }
                    
                    if(rs.getInt("prioritas")==2){
                        KodeDiagnosaSekunder1.setText(rs.getString("kd_penyakit"));
                        DiagnosaSekunder1.setText(rs.getString("nm_penyakit"));
                    }
                    
                    if(rs.getInt("prioritas")==3){
                        KodeDiagnosaSekunder2.setText(rs.getString("kd_penyakit"));
                        DiagnosaSekunder2.setText(rs.getString("nm_penyakit"));
                    }
                    
                    if(rs.getInt("prioritas")==4){
                        KodeDiagnosaSekunder3.setText(rs.getString("kd_penyakit"));
                        DiagnosaSekunder3.setText(rs.getString("nm_penyakit"));
                    }
                    
                    if(rs.getInt("prioritas")==5){
                        KodeDiagnosaSekunder4.setText(rs.getString("kd_penyakit"));
                        DiagnosaSekunder4.setText(rs.getString("nm_penyakit"));
                    }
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
        
        try {
            ps=koneksi.prepareStatement(
                    "select prosedur_pasien.kode,icd9.deskripsi_panjang, prosedur_pasien.prioritas "+
                    "from prosedur_pasien inner join icd9 on prosedur_pasien.kode=icd9.kode "+
                    "where prosedur_pasien.no_rawat=? order by prosedur_pasien.prioritas ");
            try {
                ps.setString(1,norwt);
                rs=ps.executeQuery();
                while(rs.next()){
                    if(rs.getInt("prioritas")==1){
                        KodeProsedurUtama.setText(rs.getString("kode"));
                        ProsedurUtama.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==2){
                        KodeProsedurSekunder1.setText(rs.getString("kode"));
                        ProsedurSekunder1.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==3){
                        KodeProsedurSekunder2.setText(rs.getString("kode"));
                        ProsedurSekunder2.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==4){
                        KodeProsedurSekunder3.setText(rs.getString("kode"));
                        ProsedurSekunder3.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==5){
                        KodeProsedurSekunder4.setText(rs.getString("kode"));
                        ProsedurSekunder4.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==6){
                        KodeProsedurSekunder5.setText(rs.getString("kode"));
                        ProsedurSekunder5.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==7){
                        KodeProsedurSekunder6.setText(rs.getString("kode"));
                        ProsedurSekunder6.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==8){
                        KodeProsedurSekunder7.setText(rs.getString("kode"));
                        ProsedurSekunder7.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==9){
                        KodeProsedurSekunder8.setText(rs.getString("kode"));
                        ProsedurSekunder8.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==10){
                        KodeProsedurSekunder9.setText(rs.getString("kode"));
                        ProsedurSekunder9.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==11){
                        KodeProsedurSekunder10.setText(rs.getString("kode"));
                        ProsedurSekunder10.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==12){
                        KodeProsedurSekunder11.setText(rs.getString("kode"));
                        ProsedurSekunder11.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==13){
                        KodeProsedurSekunder12.setText(rs.getString("kode"));
                        ProsedurSekunder12.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==14){
                        KodeProsedurSekunder13.setText(rs.getString("kode"));
                        ProsedurSekunder13.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==15){
                        KodeProsedurSekunder14.setText(rs.getString("kode"));
                        ProsedurSekunder14.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==16){
                        KodeProsedurSekunder15.setText(rs.getString("kode"));
                        ProsedurSekunder15.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==17){
                        KodeProsedurSekunder16.setText(rs.getString("kode"));
                        ProsedurSekunder16.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==18){
                        KodeProsedurSekunder17.setText(rs.getString("kode"));
                        ProsedurSekunder17.setText(rs.getString("deskripsi_panjang"));
                    }
                    
                    if(rs.getInt("prioritas")==19){
                        KodeProsedurSekunder18.setText(rs.getString("kode"));
                        ProsedurSekunder18.setText(rs.getString("deskripsi_panjang"));
                    }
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
        
        runBackground(() ->tampil());
    }
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,this.getHeight()-175));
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
        BtnSimpan.setEnabled(akses.getdata_resume_pasien());
        BtnHapus.setEnabled(akses.getdata_resume_pasien());
        BtnEdit.setEnabled(akses.getdata_resume_pasien());
        BtnPrint.setEnabled(akses.getdata_resume_pasien()); 
        MnInputDiagnosa.setEnabled(akses.getdiagnosa_pasien());   
        ppBerkasDigital.setEnabled(akses.getberkas_digital_perawatan());    
        if(akses.getjml2()>=1){
            KdDokter.setEditable(false);
            BtnDokter.setEnabled(false);
            KdDokter.setText(akses.getkode());
            NmDokter.setText(Sequel.CariDokter(KdDokter.getText()));
            if(NmDokter.getText().equals("")){
                KdDokter.setText("");
                JOptionPane.showMessageDialog(null,"User login bukan dokter...!!");
            }
        }            
    }

    private void ganti() {
        if(Sequel.mengedittf("resume_pasien","no_rawat=?","no_rawat=?,kd_dokter=?,keluhan_utama=?,jalannya_penyakit=?,pemeriksaan_penunjang=?,hasil_laborat=?,diagnosa_utama=?,kd_diagnosa_utama=?,"+
                "diagnosa_sekunder=?,kd_diagnosa_sekunder=?,diagnosa_sekunder2=?,kd_diagnosa_sekunder2=?,diagnosa_sekunder3=?,kd_diagnosa_sekunder3=?,diagnosa_sekunder4=?,kd_diagnosa_sekunder4=?,"+
                "prosedur_utama=?,kd_prosedur_utama=?,prosedur_sekunder=?,kd_prosedur_sekunder=?,prosedur_sekunder2=?,kd_prosedur_sekunder2=?,prosedur_sekunder3=?,kd_prosedur_sekunder3=?,"
                + "prosedur_sekunder4=?,kd_prosedur_sekunder4=?,prosedur_sekunder5=?,kd_prosedur_sekunder5=?,prosedur_sekunder6=?,kd_prosedur_sekunder6=?,prosedur_sekunder7=?,kd_prosedur_sekunder7=?,"
                + "prosedur_sekunder8=?,kd_prosedur_sekunder8=?,prosedur_sekunder9=?,kd_prosedur_sekunder9=?,prosedur_sekunder10=?,kd_prosedur_sekunder10=?,prosedur_sekunder11=?,kd_prosedur_sekunder11=?,"
                + "prosedur_sekunder12=?,kd_prosedur_sekunder12=?,prosedur_sekunder13=?,kd_prosedur_sekunder13=?,prosedur_sekunder14=?,kd_prosedur_sekunder14=?,prosedur_sekunder15=?,kd_prosedur_sekunder15=?,"
                + "prosedur_sekunder16=?,kd_prosedur_sekunder16=?,prosedur_sekunder17=?,kd_prosedur_sekunder17=?,prosedur_sekunder18=?,kd_prosedur_sekunder18=?,"+
                "kondisi_pulang=?,obat_pulang=?",57,new String[]{
                TNoRw.getText(),KdDokter.getText(),Keluhan.getText(),JalannyaPenyakit.getText(),PemeriksaanPenunjang.getText(),HasilLaborat.getText(), 
                DiagnosaUtama.getText(),KodeDiagnosaUtama.getText(),DiagnosaSekunder1.getText(),KodeDiagnosaSekunder1.getText(),DiagnosaSekunder2.getText(), 
                KodeDiagnosaSekunder2.getText(),DiagnosaSekunder3.getText(),KodeDiagnosaSekunder3.getText(),DiagnosaSekunder4.getText(),KodeDiagnosaSekunder4.getText(), 
                ProsedurUtama.getText(),KodeProsedurUtama.getText(),ProsedurSekunder1.getText(),KodeProsedurSekunder1.getText(),ProsedurSekunder2.getText(), 
                KodeProsedurSekunder2.getText(),ProsedurSekunder3.getText(),KodeProsedurSekunder3.getText(),
                ProsedurSekunder4.getText(),KodeProsedurSekunder4.getText(),ProsedurSekunder5.getText(),KodeProsedurSekunder5.getText(),
                ProsedurSekunder6.getText(),KodeProsedurSekunder6.getText(),ProsedurSekunder7.getText(),KodeProsedurSekunder7.getText(),ProsedurSekunder8.getText(),KodeProsedurSekunder8.getText(),
                ProsedurSekunder9.getText(),KodeProsedurSekunder9.getText(),ProsedurSekunder10.getText(),KodeProsedurSekunder10.getText(),
                ProsedurSekunder11.getText(),KodeProsedurSekunder11.getText(),ProsedurSekunder12.getText(),KodeProsedurSekunder12.getText(),
                ProsedurSekunder13.getText(),KodeProsedurSekunder13.getText(),ProsedurSekunder14.getText(),KodeProsedurSekunder14.getText(),
                ProsedurSekunder15.getText(),KodeProsedurSekunder15.getText(),ProsedurSekunder16.getText(),KodeProsedurSekunder16.getText(),
                ProsedurSekunder17.getText(),KodeProsedurSekunder17.getText(),ProsedurSekunder18.getText(),KodeProsedurSekunder18.getText(),
                Kondisi.getSelectedItem().toString(),Obat2an.getText(),
                tbObat.getValueAt(tbObat.getSelectedRow(),1).toString()
            })==true){
                    tbObat.setValueAt(Tanggal.getText(),tbObat.getSelectedRow(),0);
                    tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),1);
                    tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),2);
                    tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),3);
		            tbObat.setValueAt(KdDokter.getText(),tbObat.getSelectedRow(),4);
		            tbObat.setValueAt(NmDokter.getText(),tbObat.getSelectedRow(),5);
                    tbObat.setValueAt(Kondisi.getSelectedItem().toString(),tbObat.getSelectedRow(),6);
                    tbObat.setValueAt(Keluhan.getText(),tbObat.getSelectedRow(),7);
                    tbObat.setValueAt(JalannyaPenyakit.getText(),tbObat.getSelectedRow(),8);
                    tbObat.setValueAt(PemeriksaanPenunjang.getText(),tbObat.getSelectedRow(),9);
                    tbObat.setValueAt(HasilLaborat.getText(),tbObat.getSelectedRow(),10);
                    tbObat.setValueAt(DiagnosaUtama.getText(),tbObat.getSelectedRow(),11);
                    tbObat.setValueAt(KodeDiagnosaUtama.getText(),tbObat.getSelectedRow(),12);
                    tbObat.setValueAt(DiagnosaSekunder1.getText(),tbObat.getSelectedRow(),13);
                    tbObat.setValueAt(KodeDiagnosaSekunder1.getText(),tbObat.getSelectedRow(),14);
                    tbObat.setValueAt(DiagnosaSekunder2.getText(),tbObat.getSelectedRow(),15);
                    tbObat.setValueAt(KodeDiagnosaSekunder2.getText(),tbObat.getSelectedRow(),16);
                    tbObat.setValueAt(DiagnosaSekunder3.getText(),tbObat.getSelectedRow(),17);
                    tbObat.setValueAt(KodeDiagnosaSekunder3.getText(),tbObat.getSelectedRow(),18);
                    tbObat.setValueAt(DiagnosaSekunder4.getText(),tbObat.getSelectedRow(),19);
                    tbObat.setValueAt(KodeDiagnosaSekunder4.getText(),tbObat.getSelectedRow(),20);
                    tbObat.setValueAt(ProsedurUtama.getText(),tbObat.getSelectedRow(),21);
                    tbObat.setValueAt(KodeProsedurUtama.getText(),tbObat.getSelectedRow(),22);
                    tbObat.setValueAt(ProsedurSekunder1.getText(),tbObat.getSelectedRow(),23);
                    tbObat.setValueAt(KodeProsedurSekunder1.getText(),tbObat.getSelectedRow(),24);
                    tbObat.setValueAt(ProsedurSekunder2.getText(),tbObat.getSelectedRow(),25);
                    tbObat.setValueAt(KodeProsedurSekunder2.getText(),tbObat.getSelectedRow(),26);
                    tbObat.setValueAt(ProsedurSekunder3.getText(),tbObat.getSelectedRow(),27);
                    tbObat.setValueAt(KodeProsedurSekunder3.getText(),tbObat.getSelectedRow(),28);
                    tbObat.setValueAt(ProsedurSekunder4.getText(),tbObat.getSelectedRow(),29);
                    tbObat.setValueAt(KodeProsedurSekunder4.getText(),tbObat.getSelectedRow(),30);
                    tbObat.setValueAt(ProsedurSekunder5.getText(),tbObat.getSelectedRow(),31);
                    tbObat.setValueAt(KodeProsedurSekunder5.getText(),tbObat.getSelectedRow(),32);
                    tbObat.setValueAt(ProsedurSekunder6.getText(),tbObat.getSelectedRow(),33);
                    tbObat.setValueAt(KodeProsedurSekunder6.getText(),tbObat.getSelectedRow(),34);
                    tbObat.setValueAt(ProsedurSekunder7.getText(),tbObat.getSelectedRow(),35);
                    tbObat.setValueAt(KodeProsedurSekunder7.getText(),tbObat.getSelectedRow(),36);
                    tbObat.setValueAt(ProsedurSekunder8.getText(),tbObat.getSelectedRow(),37);
                    tbObat.setValueAt(KodeProsedurSekunder8.getText(),tbObat.getSelectedRow(),38);
                    tbObat.setValueAt(ProsedurSekunder9.getText(),tbObat.getSelectedRow(),39);
                    tbObat.setValueAt(KodeProsedurSekunder9.getText(),tbObat.getSelectedRow(),40);
                    tbObat.setValueAt(ProsedurSekunder10.getText(),tbObat.getSelectedRow(),41);
                    tbObat.setValueAt(KodeProsedurSekunder10.getText(),tbObat.getSelectedRow(),42);
                    tbObat.setValueAt(ProsedurSekunder11.getText(),tbObat.getSelectedRow(),43);
                    tbObat.setValueAt(KodeProsedurSekunder11.getText(),tbObat.getSelectedRow(),44);
                    tbObat.setValueAt(ProsedurSekunder12.getText(),tbObat.getSelectedRow(),45);
                    tbObat.setValueAt(KodeProsedurSekunder12.getText(),tbObat.getSelectedRow(),46);
                    tbObat.setValueAt(ProsedurSekunder13.getText(),tbObat.getSelectedRow(),47);
                    tbObat.setValueAt(KodeProsedurSekunder13.getText(),tbObat.getSelectedRow(),48);
                    tbObat.setValueAt(ProsedurSekunder14.getText(),tbObat.getSelectedRow(),49);
                    tbObat.setValueAt(KodeProsedurSekunder14.getText(),tbObat.getSelectedRow(),50);
                    tbObat.setValueAt(ProsedurSekunder15.getText(),tbObat.getSelectedRow(),51);
                    tbObat.setValueAt(KodeProsedurSekunder15.getText(),tbObat.getSelectedRow(),52);
                    tbObat.setValueAt(ProsedurSekunder16.getText(),tbObat.getSelectedRow(),53);
                    tbObat.setValueAt(KodeProsedurSekunder16.getText(),tbObat.getSelectedRow(),54);
                    tbObat.setValueAt(ProsedurSekunder17.getText(),tbObat.getSelectedRow(),55);
                    tbObat.setValueAt(KodeProsedurSekunder17.getText(),tbObat.getSelectedRow(),56);
                    tbObat.setValueAt(ProsedurSekunder18.getText(),tbObat.getSelectedRow(),57);
                    tbObat.setValueAt(KodeProsedurSekunder18.getText(),tbObat.getSelectedRow(),58);
                    tbObat.setValueAt(Obat2an.getText(),tbObat.getSelectedRow(),59);
            emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from resume_pasien where no_rawat=?",1,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),1).toString()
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
