/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/*
 * Ikhsan.java
 *
 * Created on Augt 22, 2024, 10:25:16 PM
 */

package permintaan;

import fungsi.WarnaTable;
import fungsi.TabelPemeriksaanPMI;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi2;
import fungsi.akses;
import fungsi.validasi;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.SwingUtilities;
import kepegawaian.DlgCariPetugas;
import kepegawaian.DlgCariDokter;
import rekammedis.DlgCrossMatching;
import keuangan.DlgKamar;
import org.jdesktop.swingx.autocomplete.AutoCompleteDecorator;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.util.Calendar;
import javax.swing.JTextField;
import javax.swing.Timer;
import laporan.DlgCariPenyakit;
import rekammedis.RMDataMonitoringReaksiTranfusi;
import rekammedis.RMReaksiTransfusi;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.awt.Desktop;
import javax.swing.JOptionPane;
/**
 *
 * @author dosen
 */
public class DlgPermintaanDarah extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private validasi2 Valid2 = new validasi2();
    private validasi Valid = new validasi();
    private PreparedStatement ps;
    private ResultSet rs;    
    private String terlaksana = "", kdsps = "",kmr="",key="",finger="",bln_angka="", bln_romawi="";
    private int x = 0;    
    private DlgCariDokter dokter=new DlgCariDokter(null,false);
    private DlgCariPetugas petugas=new DlgCariPetugas(null,false);
    private String TANGGALMUNDUR="yes";

    /** Creates new form DlgJadwal
     * @param parent
     * @param modal */
    public DlgPermintaanDarah(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        MnLaporanReaksiTranfusi = new javax.swing.JMenuItem();
        MnLaporanReaksiTranfusi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        MnLaporanReaksiTranfusi.setText("Laporan Reaksi Tranfusi");
        MnLaporanReaksiTranfusi.setName("MnLaporanReaksiTranfusi");
        MnLaporanReaksiTranfusi.setEnabled(akses.getlaporan_reaksi_transfusi());
        MnLaporanReaksiTranfusi.addActionListener(this::MnLaporanReaksiTranfusiActionPerformed);
        jPopupMenu1.insert(MnLaporanReaksiTranfusi,jPopupMenu1.getComponentIndex(BtnMonitoringReaksiTranfusi)+1);
        this.setLocation(8,1);        

        Object[] row = {"No. Permintaan", "No. Rawat", "No. RM", "Nama Pasien", "Tgl. Permintaan","Jam","Jenis Bayar","No SEP", 
            "Diagnosa Utama","Diagnosa Sekunder 1","Diagnosa Sekunder 2","Diagnosa Sekunder 3","Diagnosa Sekunder 4",
            "Alasan Transfusi","HB","Keadaan","Kehamilan","Abortus","Penyakit Hemolitik",
            "Riwayat Transfusi","Kapan","Reaksi Transfusi","Tgl Pemeriksaan","Tempat","Hasil Coombs","Gol.Darah","Rhesus",
            "Jenis Darah 1","Jumlah 1","Satuan 1","Jenis Darah 2","Jumlah 2","Satuan 2","Jenis Darah 3","Jumlah 3","Satuan 3",
            "Jenis Darah 4","Jumlah 4","Satuan 4","Jenis Darah 5","Jumlah 5","Satuan 5","Jenis Darah 6","Jumlah 6","Satuan 6",
            "Kode Dokter","Dokter","Kode Petugas","Petugas", "Ruangan", "Status" ,"Label Kantong Darah","Tgl.Update"
        };
        
        tabMode=new DefaultTableModel(null,row){
             @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        
        tbJadwal.setModel(tabMode);
        tbJadwal.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbJadwal.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < tbJadwal.getColumnCount(); i++) {
            TableColumn column = tbJadwal.getColumnModel().getColumn(i);
            column.setResizable(true); 
            switch (i) {
                case 0:  column.setPreferredWidth(100); break; // No Booking
                case 1:  column.setPreferredWidth(110); break; // No Rawat
                case 2:  column.setPreferredWidth(65);  break; // No RM
                case 3:  column.setPreferredWidth(220); break; // Nama Pasien
                case 4:  column.setPreferredWidth(90);  break; // Tgl Permintaan
                case 5:  column.setPreferredWidth(60);  break; // Jam
                case 6:  column.setPreferredWidth(100); break; // Jenis Bayar
                case 7:  column.setPreferredWidth(100); break; // No SEP
                case 8:  column.setPreferredWidth(150); break; // Diagnosa Utama
                case 9:  column.setPreferredWidth(150); break; // Diagnosa Sekunder 1
                case 10: column.setPreferredWidth(150); break; // Diagnosa Sekunder 2
                case 11: column.setPreferredWidth(150); break; // Diagnosa Sekunder 3
                case 12:  column.setPreferredWidth(150); break; // Diagnosa Sekunder 4
                case 13: column.setPreferredWidth(120); break; // Alasan Transfusi
                case 14: column.setPreferredWidth(60);  break; // HB
                case 15: column.setPreferredWidth(100); break; // Keadaan
                case 16: column.setPreferredWidth(80);  break; // Kehamilan
                case 17: column.setPreferredWidth(80);  break; // Abortus
                case 18: column.setPreferredWidth(140); break; // Penyakit Hemolitik
                case 19: column.setPreferredWidth(120); break; // Riwayat Transfusi
                case 20: column.setPreferredWidth(80);  break; // Kapan
                case 21: column.setPreferredWidth(120); break; // Reaksi Transfusi
                case 22: column.setPreferredWidth(110); break; // Tgl Pemeriksaan
                case 23: column.setPreferredWidth(100); break; // Tempat
                case 24: column.setPreferredWidth(100); break; // Hasil Coombs
                case 25: column.setPreferredWidth(80);  break; // Gol Darah
                case 26: column.setPreferredWidth(80);  break; // Rhesus
                default: column.setPreferredWidth(100);  break; // Kolom lainnya (Jenis Darah, Jumlah, dll.)
            }
        }
        tbJadwal.setDefaultRenderer(Object.class, new TabelPemeriksaanPMI(tbJadwal));
        
        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));
        TRuangan.setDocument(new batasInput((int) 25).getKata(TRuangan));
        
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {tampil();}
                @Override
                public void removeUpdate(DocumentEvent e) {tampil();}
                @Override
                public void changedUpdate(DocumentEvent e) {tampil();}
            });
        }
        
        //untuk jalankan bisa pilih petugas
        petugas.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(petugas.getTable().getSelectedRow()!= -1){                   
                    NIP.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),0).toString());
                    NamaPetugas.setText(petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(),1).toString());
                }  
                NIP.requestFocus();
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
        
        dokter.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(dokter.getTable().getSelectedRow()!= -1){
                    KdDokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),0).toString());
                    NmDokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),1).toString());
                }
                KdDokter.requestFocus();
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

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPopupMenu1 = new javax.swing.JPopupMenu();
        MnHasilPemeriksaan = new javax.swing.JMenuItem();
        MnCetakPermintaanDarah = new javax.swing.JMenuItem();
        BtnMonitoringReaksiTranfusi = new javax.swing.JMenuItem();
        MnCetakSEP = new javax.swing.JMenuItem();
        TanggalRegistrasi = new widget.TextBox();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbJadwal = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnKeluar = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        jLabel39 = new widget.Label();
        cmbStatus = new widget.ComboBox();
        BtnPrint = new widget.Button();
        panelGlass9 = new widget.panelisi();
        R1 = new widget.RadioButton();
        R4 = new widget.RadioButton();
        R3 = new widget.RadioButton();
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
        scrollPane1 = new widget.ScrollPane();
        FormInput = new widget.PanelBiasa();
        jLabel3 = new widget.Label();
        Tpasien = new widget.TextBox();
        TNoRw = new widget.TextBox();
        TNoRm = new widget.TextBox();
        jLabel5 = new widget.Label();
        TNoPermintaan = new widget.TextBox();
        tglPermintaan = new widget.Tanggal();
        jLabel12 = new widget.Label();
        lblJenisBayar = new widget.Label();
        TRuangan = new widget.TextBox();
        jLabel10 = new widget.Label();
        jLabel14 = new widget.Label();
        Thb = new widget.TextBox();
        jLabel17 = new widget.Label();
        jLabel18 = new widget.Label();
        jLabel20 = new widget.Label();
        cmbTransfusi = new widget.ComboBox();
        jLabel22 = new widget.Label();
        jLabel26 = new widget.Label();
        TKapan = new widget.TextBox();
        TJml1 = new widget.TextBox();
        cmbCitoBiasa = new widget.ComboBox();
        cmbJenisDarah1 = new widget.ComboBox();
        cmbGolDarah = new widget.ComboBox();
        NamaPetugas = new widget.TextBox();
        jLabel37 = new widget.Label();
        cmbRhesus = new widget.ComboBox();
        jLabel15 = new widget.Label();
        jPanel1 = new javax.swing.JPanel();
        scrollPane8 = new widget.ScrollPane();
        TAlasan = new widget.TextArea();
        NIP = new widget.TextBox();
        lblTglLahir = new widget.Label();
        jLabel25 = new widget.Label();
        jLabel40 = new widget.Label();
        jLabel41 = new widget.Label();
        jLabel16 = new widget.Label();
        lblKelamin = new widget.Label();
        KdDokter = new widget.TextBox();
        NmDokter = new widget.TextBox();
        BtnDokter = new widget.Button();
        btnPetugas = new widget.Button();
        jLabel13 = new widget.Label();
        jLabel23 = new widget.Label();
        TReaksiTransfusi = new widget.TextBox();
        jLabel24 = new widget.Label();
        jLabel27 = new widget.Label();
        jLabel29 = new widget.Label();
        tglPemeriksaan = new widget.Tanggal();
        jLabel30 = new widget.Label();
        Ttempat = new widget.TextBox();
        jLabel31 = new widget.Label();
        THasilCoombs = new widget.TextBox();
        jLabel28 = new widget.Label();
        TKehamilan = new widget.TextBox();
        jLabel33 = new widget.Label();
        TAbortus = new widget.TextBox();
        jLabel34 = new widget.Label();
        THemolitik = new widget.TextBox();
        jLabel35 = new widget.Label();
        jLabel42 = new widget.Label();
        cmbJenisDarah2 = new widget.ComboBox();
        TJml2 = new widget.TextBox();
        jLabel44 = new widget.Label();
        cmbJenisDarah3 = new widget.ComboBox();
        TJml3 = new widget.TextBox();
        jLabel46 = new widget.Label();
        cmbJenisDarah4 = new widget.ComboBox();
        TJml4 = new widget.TextBox();
        jLabel48 = new widget.Label();
        cmbJenisDarah5 = new widget.ComboBox();
        TJml5 = new widget.TextBox();
        jLabel50 = new widget.Label();
        cmbJenisDarah6 = new widget.ComboBox();
        TJml6 = new widget.TextBox();
        jLabel36 = new widget.Label();
        jLabel57 = new widget.Label();
        jLabel58 = new widget.Label();
        jLabel59 = new widget.Label();
        jLabel60 = new widget.Label();
        jLabel61 = new widget.Label();
        jLabel62 = new widget.Label();
        lblNoSep = new widget.Label();
        jPanel2 = new javax.swing.JPanel();
        ckbDataSEP = new widget.CekBox();
        cmbSatuanJumlahDarah6 = new widget.ComboBox();
        cmbSatuanJumlahDarah1 = new widget.ComboBox();
        cmbSatuanJumlahDarah2 = new widget.ComboBox();
        cmbSatuanJumlahDarah3 = new widget.ComboBox();
        cmbSatuanJumlahDarah4 = new widget.ComboBox();
        cmbSatuanJumlahDarah5 = new widget.ComboBox();
        jLabel11 = new widget.Label();
        CmbJam = new widget.ComboBox();
        CmbMenit = new widget.ComboBox();
        CmbDetik = new widget.ComboBox();
        ChkJln = new widget.CekBox();
        TDiagnosaUtama = new widget.TextBox();
        jLabel9 = new widget.Label();
        btnDiagnosa = new widget.Button();
        TDiagnosaS1 = new widget.TextBox();
        btnDiagnosaSekunder1 = new widget.Button();
        jLabel43 = new widget.Label();
        TDiagnosaS3 = new widget.TextBox();
        btnDiagnosaSekunder3 = new widget.Button();
        jLabel45 = new widget.Label();
        jLabel47 = new widget.Label();
        TDiagnosaS2 = new widget.TextBox();
        jLabel49 = new widget.Label();
        TDiagnosaS4 = new widget.TextBox();
        jLabel51 = new widget.Label();
        btnDiagnosaSekunder2 = new widget.Button();
        btnDiagnosaSekunder4 = new widget.Button();
        scrollPane9 = new widget.ScrollPane();
        TLabelDarah = new widget.TextArea();
        jLabel32 = new widget.Label();
        jLabel38 = new widget.Label();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnHasilPemeriksaan.setBackground(new java.awt.Color(255, 255, 254));
        MnHasilPemeriksaan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnHasilPemeriksaan.setForeground(new java.awt.Color(50, 50, 50));
        MnHasilPemeriksaan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnHasilPemeriksaan.setText("Hasil Crossmatching");
        MnHasilPemeriksaan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnHasilPemeriksaan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnHasilPemeriksaan.setName("MnHasilPemeriksaan"); // NOI18N
        MnHasilPemeriksaan.setPreferredSize(new java.awt.Dimension(200, 26));
        MnHasilPemeriksaan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnHasilPemeriksaanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnHasilPemeriksaan);

        MnCetakPermintaanDarah.setBackground(new java.awt.Color(255, 255, 254));
        MnCetakPermintaanDarah.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCetakPermintaanDarah.setForeground(new java.awt.Color(50, 50, 50));
        MnCetakPermintaanDarah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCetakPermintaanDarah.setText("Cetak Permintaan Darah");
        MnCetakPermintaanDarah.setName("MnCetakPermintaanDarah"); // NOI18N
        MnCetakPermintaanDarah.setPreferredSize(new java.awt.Dimension(220, 26));
        MnCetakPermintaanDarah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCetakPermintaanDarahActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCetakPermintaanDarah);

        BtnMonitoringReaksiTranfusi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        BtnMonitoringReaksiTranfusi.setText("Monitoring Reaksi Tranfusi");
        BtnMonitoringReaksiTranfusi.setName("BtnMonitoringReaksiTranfusi"); // NOI18N
        BtnMonitoringReaksiTranfusi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnMonitoringReaksiTranfusiActionPerformed(evt);
            }
        });
        jPopupMenu1.add(BtnMonitoringReaksiTranfusi);

        MnCetakSEP.setBackground(new java.awt.Color(255, 255, 254));
        MnCetakSEP.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCetakSEP.setForeground(new java.awt.Color(50, 50, 50));
        MnCetakSEP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCetakSEP.setText("Cetak SEP BPJS");
        MnCetakSEP.setName("MnCetakSEP"); // NOI18N
        MnCetakSEP.setPreferredSize(new java.awt.Dimension(220, 26));
        MnCetakSEP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCetakSEPActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCetakSEP);

        TanggalRegistrasi.setHighlighter(null);
        TanggalRegistrasi.setName("TanggalRegistrasi"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 204, 204), 3), "::[ Permintaan Darah PMI ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);
        Scroll.setPreferredSize(new java.awt.Dimension(420, 402));

        tbJadwal.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbJadwal.setComponentPopupMenu(jPopupMenu1);
        tbJadwal.setName("tbJadwal"); // NOI18N
        tbJadwal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbJadwalMouseClicked(evt);
            }
        });
        tbJadwal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbJadwalKeyPressed(evt);
            }
        });
        Scroll.setViewportView(tbJadwal);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 9, 9));

        BtnSimpan.setForeground(new java.awt.Color(0, 0, 0));
        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan"); // NOI18N
        BtnSimpan.setPreferredSize(new java.awt.Dimension(90, 26));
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

        BtnBatal.setForeground(new java.awt.Color(0, 0, 0));
        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png"))); // NOI18N
        BtnBatal.setMnemonic('B');
        BtnBatal.setText("Baru");
        BtnBatal.setToolTipText("Alt+B");
        BtnBatal.setName("BtnBatal"); // NOI18N
        BtnBatal.setPreferredSize(new java.awt.Dimension(80, 26));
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

        BtnHapus.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus"); // NOI18N
        BtnHapus.setPreferredSize(new java.awt.Dimension(90, 26));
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

        BtnEdit.setForeground(new java.awt.Color(0, 0, 0));
        BtnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png"))); // NOI18N
        BtnEdit.setMnemonic('G');
        BtnEdit.setText("Ganti");
        BtnEdit.setToolTipText("Alt+G");
        BtnEdit.setName("BtnEdit"); // NOI18N
        BtnEdit.setPreferredSize(new java.awt.Dimension(90, 26));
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

        BtnKeluar.setForeground(new java.awt.Color(0, 0, 0));
        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(90, 26));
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

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass8.add(LCount);

        jLabel39.setText("Status Transfusi :");
        jLabel39.setName("jLabel39"); // NOI18N
        jLabel39.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass8.add(jLabel39);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Belum", "Proses", "Sudah" }));
        cmbStatus.setName("cmbStatus"); // NOI18N
        cmbStatus.setPreferredSize(new java.awt.Dimension(120, 23));
        panelGlass8.add(cmbStatus);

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

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        R1.setBackground(new java.awt.Color(255, 102, 102));
        R1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 102, 102)));
        buttonGroup1.add(R1);
        R1.setForeground(new java.awt.Color(0, 0, 0));
        R1.setSelected(true);
        R1.setText("Belum");
        R1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        R1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        R1.setName("R1"); // NOI18N
        R1.setPreferredSize(new java.awt.Dimension(75, 23));
        R1.setRequestFocusEnabled(false);
        R1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                R1ActionPerformed(evt);
            }
        });
        panelGlass9.add(R1);

        R4.setBackground(new java.awt.Color(255, 255, 0));
        R4.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.pink));
        buttonGroup1.add(R4);
        R4.setForeground(new java.awt.Color(0, 0, 0));
        R4.setText("Proses");
        R4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        R4.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        R4.setName("R4"); // NOI18N
        R4.setPreferredSize(new java.awt.Dimension(75, 23));
        R4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                R4ActionPerformed(evt);
            }
        });
        panelGlass9.add(R4);

        R3.setBackground(new java.awt.Color(0, 204, 102));
        R3.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.pink));
        buttonGroup1.add(R3);
        R3.setText("Sudah");
        R3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        R3.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        R3.setName("R3"); // NOI18N
        R3.setPreferredSize(new java.awt.Dimension(75, 23));
        R3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                R3ActionPerformed(evt);
            }
        });
        panelGlass9.add(R3);

        jLabel19.setText("Tgl. Order:");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "29-08-2025" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(90, 23));
        DTPCari1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPCari1ItemStateChanged(evt);
            }
        });
        DTPCari1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPCari1KeyPressed(evt);
            }
        });
        panelGlass9.add(DTPCari1);

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("s.d.");
        jLabel21.setName("jLabel21"); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(23, 23));
        panelGlass9.add(jLabel21);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "29-08-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        DTPCari2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPCari2ItemStateChanged(evt);
            }
        });
        DTPCari2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DTPCari2ActionPerformed(evt);
            }
        });
        DTPCari2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPCari2KeyPressed(evt);
            }
        });
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setForeground(new java.awt.Color(0, 0, 0));
        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(240, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setForeground(new java.awt.Color(0, 0, 0));
        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('3');
        BtnCari.setText("Tampilkan Data");
        BtnCari.setToolTipText("Alt+3");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(130, 23));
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

        BtnAll.setForeground(new java.awt.Color(0, 0, 0));
        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('4');
        BtnAll.setText("Semua Data");
        BtnAll.setToolTipText("Alt+4");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(120, 23));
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

        PanelInput.setFocusable(false);
        PanelInput.setName("PanelInput"); // NOI18N
        PanelInput.setOpaque(false);
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 310));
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
        scrollPane1.setPreferredSize(new java.awt.Dimension(100, 325));

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(1023, 799));
        FormInput.setLayout(null);

        jLabel3.setText("Pasien :");
        jLabel3.setName("jLabel3"); // NOI18N
        FormInput.add(jLabel3);
        jLabel3.setBounds(30, 10, 100, 23);

        Tpasien.setEditable(false);
        Tpasien.setForeground(new java.awt.Color(0, 0, 0));
        Tpasien.setName("Tpasien"); // NOI18N
        FormInput.add(Tpasien);
        Tpasien.setBounds(350, 10, 290, 23);

        TNoRw.setEditable(false);
        TNoRw.setForeground(new java.awt.Color(0, 0, 0));
        TNoRw.setName("TNoRw"); // NOI18N
        FormInput.add(TNoRw);
        TNoRw.setBounds(140, 10, 122, 23);

        TNoRm.setEditable(false);
        TNoRm.setForeground(new java.awt.Color(0, 0, 0));
        TNoRm.setName("TNoRm"); // NOI18N
        FormInput.add(TNoRm);
        TNoRm.setBounds(270, 10, 70, 23);

        jLabel5.setText("No. Permintaan :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(30, 40, 100, 23);

        TNoPermintaan.setEditable(false);
        TNoPermintaan.setForeground(new java.awt.Color(0, 0, 0));
        TNoPermintaan.setName("TNoPermintaan"); // NOI18N
        FormInput.add(TNoPermintaan);
        TNoPermintaan.setBounds(140, 40, 340, 23);

        tglPermintaan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "29-08-2025" }));
        tglPermintaan.setDisplayFormat("dd-MM-yyyy");
        tglPermintaan.setName("tglPermintaan"); // NOI18N
        tglPermintaan.setOpaque(false);
        tglPermintaan.setPreferredSize(new java.awt.Dimension(90, 23));
        tglPermintaan.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                tglPermintaanItemStateChanged(evt);
            }
        });
        FormInput.add(tglPermintaan);
        tglPermintaan.setBounds(600, 40, 110, 23);

        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel12.setText("g/dL");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(710, 250, 40, 23);

        lblJenisBayar.setForeground(new java.awt.Color(255, 0, 51));
        lblJenisBayar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblJenisBayar.setText("-");
        lblJenisBayar.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        lblJenisBayar.setName("lblJenisBayar"); // NOI18N
        FormInput.add(lblJenisBayar);
        lblJenisBayar.setBounds(800, 90, 160, 30);

        TRuangan.setForeground(new java.awt.Color(0, 0, 0));
        TRuangan.setName("TRuangan"); // NOI18N
        FormInput.add(TRuangan);
        TRuangan.setBounds(140, 70, 620, 23);

        jLabel10.setText("Tgl. Permintaan :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(490, 40, 100, 23);

        jLabel14.setText("Kapan :");
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(410, 410, 50, 23);

        Thb.setName("Thb"); // NOI18N
        Thb.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ThbKeyPressed(evt);
            }
        });
        FormInput.add(Thb);
        Thb.setBounds(640, 250, 60, 23);

        jLabel17.setText("HB :");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(590, 250, 40, 23);

        jLabel18.setText("Keadaan :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(540, 280, 90, 23);

        jLabel20.setText("Petugas RS :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(60, 750, 70, 23);

        cmbTransfusi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Ya", "Tidak" }));
        cmbTransfusi.setSelectedIndex(1);
        cmbTransfusi.setToolTipText("");
        cmbTransfusi.setName("cmbTransfusi"); // NOI18N
        FormInput.add(cmbTransfusi);
        cmbTransfusi.setBounds(320, 410, 65, 23);

        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel22.setText("Pernah Transfusi Sebelumnya :");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(140, 410, 170, 23);

        jLabel26.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel26.setText("Golongan Darah ");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(140, 560, 110, 23);

        TKapan.setName("TKapan"); // NOI18N
        TKapan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TKapanKeyPressed(evt);
            }
        });
        FormInput.add(TKapan);
        TKapan.setBounds(470, 410, 290, 23);

        TJml1.setName("TJml1"); // NOI18N
        TJml1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TJml1KeyPressed(evt);
            }
        });
        FormInput.add(TJml1);
        TJml1.setBounds(400, 600, 70, 23);

        cmbCitoBiasa.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "CITO", "NORMAL" }));
        cmbCitoBiasa.setName("cmbCitoBiasa"); // NOI18N
        FormInput.add(cmbCitoBiasa);
        cmbCitoBiasa.setBounds(640, 280, 110, 23);

        cmbJenisDarah1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Whole Blood (WB)", "WB-Baru Max (2-7 Hari)", "WB-Segar (48 Jam)", "Packed Red Cell (PRC)", "Wash Eritrosit (WE)", "Liquid Plasma (LP)", "Fresh Frozen Plasma (FFP)", "Trombosit Biasa (TC)", "Trombosit Aferesis", "Cryoprecipitate (Cryo)", "Lain - lain" }));
        cmbJenisDarah1.setName("cmbJenisDarah1"); // NOI18N
        FormInput.add(cmbJenisDarah1);
        cmbJenisDarah1.setBounds(230, 600, 160, 23);

        cmbGolDarah.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "A", "B", "AB", "O" }));
        cmbGolDarah.setName("cmbGolDarah"); // NOI18N
        FormInput.add(cmbGolDarah);
        cmbGolDarah.setBounds(260, 560, 90, 23);

        NamaPetugas.setName("NamaPetugas"); // NOI18N
        NamaPetugas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaPetugasKeyPressed(evt);
            }
        });
        FormInput.add(NamaPetugas);
        NamaPetugas.setBounds(240, 750, 340, 23);

        jLabel37.setForeground(new java.awt.Color(255, 0, 51));
        jLabel37.setText("Rhesus :");
        jLabel37.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(400, 560, 70, 23);

        cmbRhesus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "(+)", "(-)" }));
        cmbRhesus.setName("cmbRhesus"); // NOI18N
        FormInput.add(cmbRhesus);
        cmbRhesus.setBounds(480, 560, 90, 23);

        jLabel15.setText("Tgl. Lahir :");
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(660, 10, 60, 23);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 204, 204), 2), "::Jenis Bayar::", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Tahoma", 0, 11))); // NOI18N
        jPanel1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jPanel1.setName("jPanel1"); // NOI18N
        FormInput.add(jPanel1);
        jPanel1.setBounds(780, 70, 200, 70);

        scrollPane8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane8.setName("scrollPane8"); // NOI18N

        TAlasan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        TAlasan.setColumns(20);
        TAlasan.setRows(5);
        TAlasan.setName("TAlasan"); // NOI18N
        TAlasan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TAlasanKeyPressed(evt);
            }
        });
        scrollPane8.setViewportView(TAlasan);

        FormInput.add(scrollPane8);
        scrollPane8.setBounds(140, 250, 410, 50);

        NIP.setName("NIP"); // NOI18N
        NIP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NIPKeyPressed(evt);
            }
        });
        FormInput.add(NIP);
        NIP.setBounds(140, 750, 90, 23);

        lblTglLahir.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTglLahir.setText("-");
        lblTglLahir.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblTglLahir.setName("lblTglLahir"); // NOI18N
        FormInput.add(lblTglLahir);
        lblTglLahir.setBounds(730, 10, 80, 23);

        jLabel25.setText("Ruangan :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(70, 70, 60, 23);

        jLabel40.setText("Dokter :");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(40, 720, 90, 23);

        jLabel41.setText("Jenis Darah 1 :");
        jLabel41.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(130, 600, 90, 23);

        jLabel16.setText("Jenis Kelamin :");
        jLabel16.setName("jLabel16"); // NOI18N
        FormInput.add(jLabel16);
        jLabel16.setBounds(820, 10, 90, 23);

        lblKelamin.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblKelamin.setText("-");
        lblKelamin.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblKelamin.setName("lblKelamin"); // NOI18N
        FormInput.add(lblKelamin);
        lblKelamin.setBounds(920, 10, 80, 23);

        KdDokter.setEditable(false);
        KdDokter.setName("KdDokter"); // NOI18N
        KdDokter.setPreferredSize(new java.awt.Dimension(80, 23));
        KdDokter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdDokterKeyPressed(evt);
            }
        });
        FormInput.add(KdDokter);
        KdDokter.setBounds(140, 720, 90, 23);

        NmDokter.setEditable(false);
        NmDokter.setName("NmDokter"); // NOI18N
        NmDokter.setPreferredSize(new java.awt.Dimension(207, 23));
        FormInput.add(NmDokter);
        NmDokter.setBounds(240, 720, 340, 23);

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
        BtnDokter.setBounds(580, 720, 28, 23);

        btnPetugas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPetugas.setMnemonic('2');
        btnPetugas.setToolTipText("ALt+2");
        btnPetugas.setName("btnPetugas"); // NOI18N
        btnPetugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPetugasActionPerformed(evt);
            }
        });
        FormInput.add(btnPetugas);
        btnPetugas.setBounds(580, 750, 28, 23);

        jLabel13.setText("Alasan Transfusi :");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(30, 260, 100, 23);

        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel23.setText("Reaksi Transfusi :");
        jLabel23.setName("jLabel23"); // NOI18N
        FormInput.add(jLabel23);
        jLabel23.setBounds(140, 440, 100, 23);

        TReaksiTransfusi.setName("TReaksiTransfusi"); // NOI18N
        TReaksiTransfusi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TReaksiTransfusiKeyPressed(evt);
            }
        });
        FormInput.add(TReaksiTransfusi);
        TReaksiTransfusi.setBounds(250, 440, 510, 23);

        jLabel24.setText("Khusus Pasien Wanita :");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(0, 310, 130, 23);

        jLabel27.setText("Kebutuhan Darah :");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(20, 600, 110, 23);

        jLabel29.setText(":");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(240, 560, 10, 23);

        tglPemeriksaan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "29-08-2025" }));
        tglPemeriksaan.setDisplayFormat("dd-MM-yyyy");
        tglPemeriksaan.setName("tglPemeriksaan"); // NOI18N
        tglPemeriksaan.setOpaque(false);
        tglPemeriksaan.setPreferredSize(new java.awt.Dimension(90, 23));
        FormInput.add(tglPemeriksaan);
        tglPemeriksaan.setBounds(260, 500, 110, 23);

        jLabel30.setText("Tempat :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(420, 500, 50, 23);

        Ttempat.setName("Ttempat"); // NOI18N
        Ttempat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TtempatKeyPressed(evt);
            }
        });
        FormInput.add(Ttempat);
        Ttempat.setBounds(480, 500, 280, 23);

        jLabel31.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel31.setText("Hasil Coombs test ");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(140, 530, 110, 23);

        THasilCoombs.setName("THasilCoombs"); // NOI18N
        THasilCoombs.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                THasilCoombsKeyPressed(evt);
            }
        });
        FormInput.add(THasilCoombs);
        THasilCoombs.setBounds(260, 530, 500, 23);

        jLabel28.setText(" Riwayat Transfusi :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(30, 410, 100, 23);

        TKehamilan.setName("TKehamilan"); // NOI18N
        TKehamilan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TKehamilanKeyPressed(evt);
            }
        });
        FormInput.add(TKehamilan);
        TKehamilan.setBounds(260, 310, 500, 23);

        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel33.setText("Riwayat Abortus ");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(140, 340, 110, 23);

        TAbortus.setName("TAbortus"); // NOI18N
        TAbortus.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TAbortusKeyPressed(evt);
            }
        });
        FormInput.add(TAbortus);
        TAbortus.setBounds(260, 340, 500, 23);

        jLabel34.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel34.setText("Riwayat Penyakit hemolitik pada bayi ( HDN ) ");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(140, 370, 250, 23);

        THemolitik.setName("THemolitik"); // NOI18N
        THemolitik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                THemolitikKeyPressed(evt);
            }
        });
        FormInput.add(THemolitik);
        THemolitik.setBounds(400, 370, 360, 23);

        jLabel35.setText(" Riwayat Periksa Serologi Golongan Darah :");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(30, 470, 225, 23);

        jLabel42.setText("Jenis Darah 2 :");
        jLabel42.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(130, 630, 90, 23);

        cmbJenisDarah2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Whole Blood (WB)", "WB-Baru Max (2-7 Hari)", "WB-Segar (48 Jam)", "Packed Red Cell (PRC)", "Wash Eritrosit (WE)", "Liquid Plasma (LP)", "Fresh Frozen Plasma (FFP)", "Trombosit Biasa (TC)", "Trombosit Aferesis", "Cryoprecipitate (Cryo)", "Lain - lain" }));
        cmbJenisDarah2.setName("cmbJenisDarah2"); // NOI18N
        FormInput.add(cmbJenisDarah2);
        cmbJenisDarah2.setBounds(230, 630, 160, 23);

        TJml2.setName("TJml2"); // NOI18N
        TJml2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TJml2KeyPressed(evt);
            }
        });
        FormInput.add(TJml2);
        TJml2.setBounds(400, 630, 70, 23);

        jLabel44.setText("Jenis Darah 3 :");
        jLabel44.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(130, 660, 90, 23);

        cmbJenisDarah3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Whole Blood (WB)", "WB-Baru Max (2-7 Hari)", "WB-Segar (48 Jam)", "Packed Red Cell (PRC)", "Wash Eritrosit (WE)", "Liquid Plasma (LP)", "Fresh Frozen Plasma (FFP)", "Trombosit Biasa (TC)", "Trombosit Aferesis", "Cryoprecipitate (Cryo)", "Lain - lain" }));
        cmbJenisDarah3.setName("cmbJenisDarah3"); // NOI18N
        FormInput.add(cmbJenisDarah3);
        cmbJenisDarah3.setBounds(230, 660, 160, 23);

        TJml3.setName("TJml3"); // NOI18N
        TJml3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TJml3KeyPressed(evt);
            }
        });
        FormInput.add(TJml3);
        TJml3.setBounds(400, 660, 70, 23);

        jLabel46.setText("Jenis Darah 4 :");
        jLabel46.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(580, 600, 110, 23);

        cmbJenisDarah4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Whole Blood (WB)", "WB-Baru Max (2-7 Hari)", "WB-Segar (48 Jam)", "Packed Red Cell (PRC)", "Wash Eritrosit (WE)", "Liquid Plasma (LP)", "Fresh Frozen Plasma (FFP)", "Trombosit Biasa (TC)", "Trombosit Aferesis", "Cryoprecipitate (Cryo)", "Lain - lain" }));
        cmbJenisDarah4.setName("cmbJenisDarah4"); // NOI18N
        FormInput.add(cmbJenisDarah4);
        cmbJenisDarah4.setBounds(700, 600, 160, 23);

        TJml4.setName("TJml4"); // NOI18N
        TJml4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TJml4KeyPressed(evt);
            }
        });
        FormInput.add(TJml4);
        TJml4.setBounds(870, 600, 70, 23);

        jLabel48.setText("Jenis Darah 5 :");
        jLabel48.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(580, 630, 110, 23);

        cmbJenisDarah5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Whole Blood (WB)", "WB-Baru Max (2-7 Hari)", "WB-Segar (48 Jam)", "Packed Red Cell (PRC)", "Wash Eritrosit (WE)", "Liquid Plasma (LP)", "Fresh Frozen Plasma (FFP)", "Trombosit Biasa (TC)", "Trombosit Aferesis", "Cryoprecipitate (Cryo)", "Lain - lain" }));
        cmbJenisDarah5.setName("cmbJenisDarah5"); // NOI18N
        FormInput.add(cmbJenisDarah5);
        cmbJenisDarah5.setBounds(700, 630, 160, 23);

        TJml5.setName("TJml5"); // NOI18N
        TJml5.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TJml5KeyPressed(evt);
            }
        });
        FormInput.add(TJml5);
        TJml5.setBounds(870, 630, 70, 23);

        jLabel50.setText("Jenis Darah 6 :");
        jLabel50.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(580, 660, 110, 23);

        cmbJenisDarah6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Whole Blood (WB)", "WB-Baru Max (2-7 Hari)", "WB-Segar (48 Jam)", "Packed Red Cell (PRC)", "Wash Eritrosit (WE)", "Liquid Plasma (LP)", "Fresh Frozen Plasma (FFP)", "Trombosit Biasa (TC)", "Trombosit Aferesis", "Cryoprecipitate (Cryo)", "Lain - lain" }));
        cmbJenisDarah6.setName("cmbJenisDarah6"); // NOI18N
        FormInput.add(cmbJenisDarah6);
        cmbJenisDarah6.setBounds(700, 660, 160, 23);

        TJml6.setName("TJml6"); // NOI18N
        TJml6.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TJml6KeyPressed(evt);
            }
        });
        FormInput.add(TJml6);
        TJml6.setBounds(870, 660, 70, 23);

        jLabel36.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel36.setText("Riwayat Kehamilan ");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(140, 310, 110, 23);

        jLabel57.setText(":");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(230, 310, 20, 23);

        jLabel58.setText(":");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(230, 340, 20, 23);

        jLabel59.setText(":");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(370, 370, 20, 23);

        jLabel60.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel60.setText("Tgl. Pemeriksaan ");
        jLabel60.setName("jLabel60"); // NOI18N
        FormInput.add(jLabel60);
        jLabel60.setBounds(140, 500, 110, 23);

        jLabel61.setText(":");
        jLabel61.setName("jLabel61"); // NOI18N
        FormInput.add(jLabel61);
        jLabel61.setBounds(240, 530, 10, 23);

        jLabel62.setText(":");
        jLabel62.setName("jLabel62"); // NOI18N
        FormInput.add(jLabel62);
        jLabel62.setBounds(240, 500, 10, 23);

        lblNoSep.setForeground(new java.awt.Color(255, 0, 51));
        lblNoSep.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNoSep.setText("-");
        lblNoSep.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblNoSep.setName("lblNoSep"); // NOI18N
        FormInput.add(lblNoSep);
        lblNoSep.setBounds(800, 170, 160, 30);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 204, 204), 2), "::No SEP BPJS::", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Tahoma", 0, 11))); // NOI18N
        jPanel2.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        jPanel2.setName("jPanel2"); // NOI18N
        FormInput.add(jPanel2);
        jPanel2.setBounds(780, 150, 200, 70);

        ckbDataSEP.setText("Ambil No. SEP BPJS");
        ckbDataSEP.setName("ckbDataSEP"); // NOI18N
        ckbDataSEP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ckbDataSEPActionPerformed(evt);
            }
        });
        FormInput.add(ckbDataSEP);
        ckbDataSEP.setBounds(780, 230, 200, 18);

        cmbSatuanJumlahDarah6.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kantong", "cc" }));
        cmbSatuanJumlahDarah6.setName("cmbSatuanJumlahDarah6"); // NOI18N
        FormInput.add(cmbSatuanJumlahDarah6);
        cmbSatuanJumlahDarah6.setBounds(950, 660, 90, 23);

        cmbSatuanJumlahDarah1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Kantong", "cc" }));
        cmbSatuanJumlahDarah1.setName("cmbSatuanJumlahDarah1"); // NOI18N
        FormInput.add(cmbSatuanJumlahDarah1);
        cmbSatuanJumlahDarah1.setBounds(480, 600, 90, 23);

        cmbSatuanJumlahDarah2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kantong", "cc" }));
        cmbSatuanJumlahDarah2.setName("cmbSatuanJumlahDarah2"); // NOI18N
        FormInput.add(cmbSatuanJumlahDarah2);
        cmbSatuanJumlahDarah2.setBounds(480, 630, 90, 23);

        cmbSatuanJumlahDarah3.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kantong", "cc" }));
        cmbSatuanJumlahDarah3.setName("cmbSatuanJumlahDarah3"); // NOI18N
        FormInput.add(cmbSatuanJumlahDarah3);
        cmbSatuanJumlahDarah3.setBounds(480, 660, 90, 23);

        cmbSatuanJumlahDarah4.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kantong", "cc" }));
        cmbSatuanJumlahDarah4.setName("cmbSatuanJumlahDarah4"); // NOI18N
        FormInput.add(cmbSatuanJumlahDarah4);
        cmbSatuanJumlahDarah4.setBounds(950, 600, 90, 23);

        cmbSatuanJumlahDarah5.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Kantong", "cc" }));
        cmbSatuanJumlahDarah5.setName("cmbSatuanJumlahDarah5"); // NOI18N
        FormInput.add(cmbSatuanJumlahDarah5);
        cmbSatuanJumlahDarah5.setBounds(950, 630, 90, 23);

        jLabel11.setText("Jam :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(720, 40, 40, 23);

        CmbJam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        CmbJam.setName("CmbJam"); // NOI18N
        CmbJam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbJamKeyPressed(evt);
            }
        });
        FormInput.add(CmbJam);
        CmbJam.setBounds(770, 40, 62, 23);

        CmbMenit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        CmbMenit.setName("CmbMenit"); // NOI18N
        CmbMenit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbMenitKeyPressed(evt);
            }
        });
        FormInput.add(CmbMenit);
        CmbMenit.setBounds(830, 40, 62, 23);

        CmbDetik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        CmbDetik.setName("CmbDetik"); // NOI18N
        CmbDetik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbDetikKeyPressed(evt);
            }
        });
        FormInput.add(CmbDetik);
        CmbDetik.setBounds(890, 40, 62, 23);

        ChkJln.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 215, 195)));
        ChkJln.setSelected(true);
        ChkJln.setBorderPainted(true);
        ChkJln.setBorderPaintedFlat(true);
        ChkJln.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkJln.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkJln.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkJln.setName("ChkJln"); // NOI18N
        FormInput.add(ChkJln);
        ChkJln.setBounds(950, 40, 23, 23);

        TDiagnosaUtama.setHighlighter(null);
        TDiagnosaUtama.setName("TDiagnosaUtama"); // NOI18N
        TDiagnosaUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaUtamaKeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaUtama);
        TDiagnosaUtama.setBounds(140, 100, 580, 23);

        jLabel9.setText("Diagnosa Utama :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(10, 100, 120, 23);

        btnDiagnosa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosa.setMnemonic('3');
        btnDiagnosa.setToolTipText("Alt+3");
        btnDiagnosa.setName("btnDiagnosa"); // NOI18N
        btnDiagnosa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaActionPerformed(evt);
            }
        });
        btnDiagnosa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnDiagnosaKeyPressed(evt);
            }
        });
        FormInput.add(btnDiagnosa);
        btnDiagnosa.setBounds(730, 100, 28, 23);

        TDiagnosaS1.setHighlighter(null);
        TDiagnosaS1.setName("TDiagnosaS1"); // NOI18N
        TDiagnosaS1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS1KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS1);
        TDiagnosaS1.setBounds(140, 130, 580, 23);

        btnDiagnosaSekunder1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder1.setMnemonic('3');
        btnDiagnosaSekunder1.setToolTipText("Alt+3");
        btnDiagnosaSekunder1.setName("btnDiagnosaSekunder1"); // NOI18N
        btnDiagnosaSekunder1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder1ActionPerformed(evt);
            }
        });
        btnDiagnosaSekunder1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnDiagnosaSekunder1KeyPressed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder1);
        btnDiagnosaSekunder1.setBounds(730, 130, 28, 23);

        jLabel43.setText("Diagnosa Sekunder 1 :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(10, 130, 120, 23);

        TDiagnosaS3.setHighlighter(null);
        TDiagnosaS3.setName("TDiagnosaS3"); // NOI18N
        TDiagnosaS3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS3KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS3);
        TDiagnosaS3.setBounds(140, 190, 580, 23);

        btnDiagnosaSekunder3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder3.setMnemonic('3');
        btnDiagnosaSekunder3.setToolTipText("Alt+3");
        btnDiagnosaSekunder3.setName("btnDiagnosaSekunder3"); // NOI18N
        btnDiagnosaSekunder3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder3ActionPerformed(evt);
            }
        });
        btnDiagnosaSekunder3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnDiagnosaSekunder3KeyPressed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder3);
        btnDiagnosaSekunder3.setBounds(730, 190, 28, 23);

        jLabel45.setText("Diagnosa Sekunder 3 :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(10, 190, 120, 23);

        jLabel47.setText("Diagnosa Sekunder 1 :");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(10, 130, 120, 23);

        TDiagnosaS2.setHighlighter(null);
        TDiagnosaS2.setName("TDiagnosaS2"); // NOI18N
        TDiagnosaS2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS2KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS2);
        TDiagnosaS2.setBounds(140, 160, 580, 23);

        jLabel49.setText("Diagnosa Sekunder 2 :");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(10, 160, 120, 23);

        TDiagnosaS4.setHighlighter(null);
        TDiagnosaS4.setName("TDiagnosaS4"); // NOI18N
        TDiagnosaS4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS4KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS4);
        TDiagnosaS4.setBounds(140, 220, 580, 23);

        jLabel51.setText("Diagnosa Sekunder 4 :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(10, 220, 120, 23);

        btnDiagnosaSekunder2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder2.setMnemonic('3');
        btnDiagnosaSekunder2.setToolTipText("Alt+3");
        btnDiagnosaSekunder2.setName("btnDiagnosaSekunder2"); // NOI18N
        btnDiagnosaSekunder2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder2ActionPerformed(evt);
            }
        });
        btnDiagnosaSekunder2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnDiagnosaSekunder2KeyPressed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder2);
        btnDiagnosaSekunder2.setBounds(730, 160, 28, 23);

        btnDiagnosaSekunder4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDiagnosaSekunder4.setMnemonic('3');
        btnDiagnosaSekunder4.setToolTipText("Alt+3");
        btnDiagnosaSekunder4.setName("btnDiagnosaSekunder4"); // NOI18N
        btnDiagnosaSekunder4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiagnosaSekunder4ActionPerformed(evt);
            }
        });
        btnDiagnosaSekunder4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnDiagnosaSekunder4KeyPressed(evt);
            }
        });
        FormInput.add(btnDiagnosaSekunder4);
        btnDiagnosaSekunder4.setBounds(730, 220, 28, 23);

        scrollPane9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane9.setName("scrollPane9"); // NOI18N

        TLabelDarah.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        TLabelDarah.setColumns(20);
        TLabelDarah.setRows(5);
        TLabelDarah.setName("TLabelDarah"); // NOI18N
        TLabelDarah.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TLabelDarahKeyPressed(evt);
            }
        });
        scrollPane9.setViewportView(TLabelDarah);

        FormInput.add(scrollPane9);
        scrollPane9.setBounds(630, 720, 410, 50);

        jLabel32.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel32.setText("* Pastikan sesuai dengan data pada label kantong darah yang didapatkan");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(630, 770, 410, 23);

        jLabel38.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel38.setText("Keterangan Pada Kantong Darah :");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(630, 690, 180, 23);

        scrollPane1.setViewportView(FormInput);

        PanelInput.add(scrollPane1, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if (TNoRw.getText().trim().equals("")) {
            Valid.textKosong(TNoRw, "Pasien");
        } else if (TNoRm.getText().trim().equals("")) {
            Valid.textKosong(TNoRm, "Pasien");
        } else if (TDiagnosaUtama.getText().trim().equals("")) {
            Valid.textKosong(TDiagnosaUtama, "Diagnosa Utama");
        } else if (TAlasan.getText().trim().equals("")) {
            Valid.textKosong(TAlasan, "Alasan Tranfusi");
        } else if (Thb.getText().trim().equals("")) {
            Valid.textKosong(Thb, "Nilai HB");
        } else if (NmDokter.getText().trim().equals("")) {
            Valid.textKosong(NmDokter, "Dokter DPJP");
        } else if (NamaPetugas.getText().trim().equals("")) {
            Valid.textKosong(NamaPetugas, "Petugas");
        } else if (Ttempat.getText().trim().equals("")) {
            Valid.textKosong(Ttempat, "Tempat periksa tes serologi golongan darah");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(tglPermintaan.getSelectedItem()+"")+" "+CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem())==true){
                    simpan();
                }
            }
        } 
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnSimpanActionPerformed(null);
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
        if(tbJadwal.getSelectedRow() > -1){
        try {
            // Ambil no_permintaan dari tabel yang dipilih
            String noPermintaan = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 0).toString();
            
            // Validasi data tidak kosong
            if (noPermintaan == null || noPermintaan.trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Data yang dipilih tidak valid!");
                return;
            }
            
            // Konfirmasi sebelum menghapus
            int konfirmasi = JOptionPane.showConfirmDialog(
                null, 
                "Apakah Anda yakin ingin menghapus data permintaan darah dengan nomor:\n" + noPermintaan + " ?", 
                "Konfirmasi Hapus", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (konfirmasi == JOptionPane.YES_OPTION) {
                // Lakukan penghapusan langsung
                boolean berhasil = Sequel.queryu2tf(
                    "delete from permintaan_darah_pmi where no_permintaan=?", 
                    1, 
                    new String[]{noPermintaan}
                );
                
                if (berhasil) {
                    JOptionPane.showMessageDialog(null, "Data berhasil dihapus!");
                    tampil();
                    emptTeks();
                } else {
                    JOptionPane.showMessageDialog(null, "Gagal menghapus data!\nPastikan data tidak sedang digunakan di modul lain.");
                }
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error saat menghapus data: " + e.getMessage());
            e.printStackTrace();
        }
        
    } else {
        JOptionPane.showMessageDialog(null, "Silahkan pilih data terlebih dahulu dari tabel!");
        tbJadwal.requestFocus();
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
        if(TNoRw.getText().trim().equals("")||Tpasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(NIP.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas");
        }else if (Ttempat.getText().trim().equals("")) {
            Valid.textKosong(Ttempat, "Tempat periksa tes serologi golongan darah");
        }else{ 
            if(tbJadwal.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    ganti();
                }else{
                        if(Sequel.cekTanggal48jam(tbJadwal.getValueAt(tbJadwal.getSelectedRow(),4).toString()+" "+tbJadwal.getValueAt(tbJadwal.getSelectedRow(),5).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(tglPermintaan.getSelectedItem()+"")+" "+CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem())==true){
                                ganti();
                            }
                        }
                }
            }else{
                JOptionPane.showMessageDialog(rootPane,"Silahkan anda pilih data terlebih dahulu..!!");
            }
        }
}//GEN-LAST:event_BtnEditActionPerformed

    private void simpan() {
        
            // 🔍 Cek apakah No.permintaan sudah ada di database
            if(Sequel.cariInteger("SELECT COUNT(no_permintaan) FROM permintaan_darah_pmi WHERE no_permintaan=?", TNoPermintaan.getText()) > 0){
                // Jika sudah ada, generate ulang otomatis
                autoNomorPermintaan();
            }
            
            String terlaksana = "";
            
            if (cmbStatus.getSelectedIndex() == 0) {
                terlaksana = "Belum";
            } else if (cmbStatus.getSelectedIndex() == 1) {
                terlaksana = "Sudah";
            } else if (cmbStatus.getSelectedIndex() == 2) {
                terlaksana = "Proses";
            }

            // Helper function to convert empty strings to "0" for integer fields

            // Pastikan jumlah placeholder sesuai dengan kolom tabel (49 kolom)
            String placeholders = "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?";

            // Verifikasi jumlah placeholder (hitung manual)
            int placeholderCount = placeholders.split(",").length;
            // System.out.println("Jumlah placeholder: " + placeholderCount);

            String[] params = new String[] {
                /* 1 */ TNoPermintaan.getText(),
                /* 2 */ TNoRw.getText(),
                /* 3 */ Valid.SetTgl(tglPermintaan.getSelectedItem() + ""),
                /* 4 */ CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem(),
                /* 5 */ lblJenisBayar.getText(),
                /* 6 */ lblNoSep.getText(),
                /* 7 */ TDiagnosaUtama.getText(),
                /* 8 */ TDiagnosaS1.getText(),
                /* 9 */ TDiagnosaS2.getText(),
                /*10 */ TDiagnosaS3.getText(),
                /*11 */ TDiagnosaS4.getText(),
                /*12 */ TAlasan.getText(),
                /*13 */ Thb.getText(), 
                /*14 */ cmbCitoBiasa.getSelectedItem().toString(), // keadaan
                /*15 */ TKehamilan.getText(), 
                /*16 */ TAbortus.getText(), 
                /*17 */ THemolitik.getText(), 
                /*18 */ cmbTransfusi.getSelectedItem().toString(), // riwayat_transfusi
                /*19 */ TKapan.getText(),
                /*20 */ TReaksiTransfusi.getText(),
                /*21 */ Valid.SetTgl(tglPemeriksaan.getSelectedItem() + ""),
                /*22 */ Ttempat.getText(),
                /*23 */ THasilCoombs.getText(),
                /*24 */ cmbGolDarah.getSelectedItem().toString(),
                /*25 */ cmbRhesus.getSelectedItem().toString(),
                /*26 */ cmbJenisDarah1.getSelectedItem().toString(),
                /*27 */ TJml1.getText(), 
                /*28 */ cmbSatuanJumlahDarah1.getSelectedItem().toString(),
                /*29 */ cmbJenisDarah2.getSelectedItem().toString(),
                /*30 */ TJml2.getText(), 
                /*31 */ cmbSatuanJumlahDarah2.getSelectedItem().toString(),
                /*32 */ cmbJenisDarah3.getSelectedItem().toString(),
                /*33 */ TJml3.getText(), 
                /*34 */ cmbSatuanJumlahDarah3.getSelectedItem().toString(),
                /*35 */ cmbJenisDarah4.getSelectedItem().toString(),
                /*36 */ TJml4.getText(),
                /*37 */ cmbSatuanJumlahDarah4.getSelectedItem().toString(),
                /*38 */ cmbJenisDarah5.getSelectedItem().toString(),
                /*39 */ TJml5.getText(), 
                /*40 */ cmbSatuanJumlahDarah5.getSelectedItem().toString(),
                /*41 */ cmbJenisDarah6.getSelectedItem().toString(),
                /*42 */ TJml6.getText(), 
                /*43 */ cmbSatuanJumlahDarah6.getSelectedItem().toString(),
                /*44 */ KdDokter.getText(),   // kd_dokter (kode)
                /*45 */ NIP.getText(),       // kd_petugas (nip / kode petugas)
                /*46 */ TRuangan.getText(),
                /*47 */ terlaksana,
                /*48 */ TLabelDarah.getText(),
                /*49 */ Sequel.cariIsi("select now()")
            };

            // Verifikasi jumlah parameter
            // System.out.println("Jumlah parameter: " + params.length);

            // Pastikan jumlah parameter sesuai dengan placeholder dan kolom tabel
            if (params.length != 49) {
                System.err.println("ERROR: Jumlah parameter (" + params.length + ") tidak sesuai dengan jumlah kolom tabel (49)");
                JOptionPane.showMessageDialog(null, "Error: Jumlah parameter tidak sesuai dengan struktur tabel!");
                return;
            }

            // Simpan data ke database
            if (Sequel.menyimpantf("permintaan_darah_pmi", placeholders, "No.Rawat", 49, params) == true) {
                // tambah baris ke tabel UI (tabMode) — tampilkan juga nama dokter dan petugas untuk kenyamanan user
                tabMode.addRow(new Object[]{
                    TNoPermintaan.getText(),
                    TNoRw.getText(),
                    TNoRm.getText(),                     // No. RM (tampil, walau tidak disimpan di tabel ini)
                    Tpasien.getText(),                   // Nama pasien (tampil)
                    Valid.SetTgl(tglPermintaan.getSelectedItem() + ""),
                    CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem(),
                    lblJenisBayar.getText(),
                    lblNoSep.getText(),
                    TDiagnosaUtama.getText(),
                    TDiagnosaS1.getText(),
                    TDiagnosaS2.getText(),
                    TDiagnosaS3.getText(),
                    TDiagnosaS4.getText(),
                    TAlasan.getText(),
                    (Thb.getText().trim().equals("") ? "0" : Thb.getText()),
                    cmbCitoBiasa.getSelectedItem().toString(),
                    (TKehamilan.getText().trim().equals("") ? "0" : TKehamilan.getText()),
                    (TAbortus.getText().trim().equals("") ? "0" : TAbortus.getText()),
                    (THemolitik.getText().trim().equals("") ? "0" : THemolitik.getText()),
                    cmbTransfusi.getSelectedItem().toString(),
                    TKapan.getText(),
                    TReaksiTransfusi.getText(),
                    Valid.SetTgl(tglPemeriksaan.getSelectedItem() + ""),
                    Ttempat.getText(),
                    THasilCoombs.getText(),
                    cmbGolDarah.getSelectedItem().toString(),
                    cmbRhesus.getSelectedItem().toString(),
                    cmbJenisDarah1.getSelectedItem().toString(), (TJml1.getText().trim().equals("") ? "0" : TJml1.getText()), cmbSatuanJumlahDarah1.getSelectedItem().toString(),
                    cmbJenisDarah2.getSelectedItem().toString(), (TJml2.getText().trim().equals("") ? "0" : TJml2.getText()), cmbSatuanJumlahDarah2.getSelectedItem().toString(),
                    cmbJenisDarah3.getSelectedItem().toString(), (TJml3.getText().trim().equals("") ? "0" : TJml3.getText()), cmbSatuanJumlahDarah3.getSelectedItem().toString(),
                    cmbJenisDarah4.getSelectedItem().toString(), (TJml4.getText().trim().equals("") ? "0" : TJml4.getText()), cmbSatuanJumlahDarah4.getSelectedItem().toString(),
                    cmbJenisDarah5.getSelectedItem().toString(), (TJml5.getText().trim().equals("") ? "0" : TJml5.getText()), cmbSatuanJumlahDarah5.getSelectedItem().toString(),
                    cmbJenisDarah6.getSelectedItem().toString(), (TJml6.getText().trim().equals("") ? "0" : TJml6.getText()), cmbSatuanJumlahDarah6.getSelectedItem().toString(),
                    KdDokter.getText(),
                    NmDokter.getText(),    // tampilkan nama dokter di UI meski tidak disimpan di kolom terpisah
                    NIP.getText(),
                    NamaPetugas.getText(), // tampilkan nama petugas di UI
                    TRuangan.getText(),
                    terlaksana,
                    TLabelDarah.getText(),
                    Sequel.cariIsi("select now()")
                });

                LCount.setText("" + tabMode.getRowCount());
                emptTeks();
                JOptionPane.showMessageDialog(null, "Data Permintaan Darah berhasil disimpan!");
            } else {
                JOptionPane.showMessageDialog(null, "Gagal menyimpan data permintaan darah !");
            }
        
    }
    
    
    private void ganti() {
    if(Sequel.mengedittf("permintaan_darah_pmi","no_permintaan=?","no_rawat=?,tanggal_permintaan=?,jam_permintaan=?,jenis_bayar=?,no_sep=?," +
        "diagnosa_utama=?,diagnosa_sk1=?,diagnosa_sk2=?,diagnosa_sk3=?,diagnosa_sk4=?," +
        "alasan_transfusi=?,hb=?,keadaan=?,kehamilan=?,abortus=?,penyakit_hemolitik=?,riwayat_transfusi=?," +
        "kapan=?,reaksi_transfusi=?,tgl_pemeriksaan=?,tempat=?,hasil_coombs=?,gol_darah=?,rhesus=?," +
        "jenis_darah1=?,jumlah1=?,satuan1=?,jenis_darah2=?,jumlah2=?,satuan2=?,jenis_darah3=?,jumlah3=?,satuan3=?," +
        "jenis_darah4=?,jumlah4=?,satuan4=?,jenis_darah5=?,jumlah5=?,satuan5=?,jenis_darah6=?,jumlah6=?,satuan6=?," +
        "kd_dokter=?,kd_petugas=?,ruangan=?,status=?,labeldarah=?,tgl_update=?",49,new String[]{
        // Parameters untuk SET clause (45 parameters)
        TNoRw.getText(),                                // 1. no_rawat
        Valid.SetTgl(tglPermintaan.getSelectedItem() + ""),  // 2. tanggal_permintaan
        CmbJam.getSelectedItem() + ":" + CmbMenit.getSelectedItem() + ":" + CmbDetik.getSelectedItem(), // 3. jam_permintaan
        lblJenisBayar.getText(),                        // 4. jenis_bayar
        lblNoSep.getText(),                             // 5. no_sep

        // Diagnosa (5 fields)
        TDiagnosaUtama.getText(),                       // 6. diagnosa_utama
        TDiagnosaS1.getText(),                          // 7. diagnosa_sk1
        TDiagnosaS2.getText(),                          // 8. diagnosa_sk2
        TDiagnosaS3.getText(),                          // 9. diagnosa_sk3
        TDiagnosaS4.getText(),                          // 10. diagnosa_sk4

        // Alasan/HB/keadaan/kehamilan/abortus/penyakit hemolitik (6 fields)
        TAlasan.getText(),                              // 11. alasan_transfusi
        Thb.getText(),                                  // 12. hb
        cmbCitoBiasa.getSelectedItem().toString(),      // 13. keadaan
        TKehamilan.getText(),                           // 14. kehamilan
        TAbortus.getText(),                             // 15. abortus
        THemolitik.getText(),                           // 16. penyakit_hemolitik

        // Riwayat transfusi (3 fields)
        cmbTransfusi.getSelectedItem().toString(),      // 17. riwayat_transfusi
        TKapan.getText(),                               // 18. kapan
        TReaksiTransfusi.getText(),                     // 19. reaksi_transfusi

        // Pemeriksaan (3 fields)
        Valid.SetTgl(tglPemeriksaan.getSelectedItem() + ""), // 20. tgl_pemeriksaan
        Ttempat.getText(),                              // 21. tempat
        THasilCoombs.getText(),                         // 22. hasil_coombs

        // Golongan darah (2 fields)
        cmbGolDarah.getSelectedItem().toString(),       // 23. gol_darah
        cmbRhesus.getSelectedItem().toString(),         // 24. rhesus

        // Jenis darah 1-6 (18 fields: 6 x 3 fields each)
        cmbJenisDarah1.getSelectedItem().toString(), TJml1.getText(), cmbSatuanJumlahDarah1.getSelectedItem().toString(), // 25-27
        cmbJenisDarah2.getSelectedItem().toString(), TJml2.getText(), cmbSatuanJumlahDarah2.getSelectedItem().toString(), // 28-30
        cmbJenisDarah3.getSelectedItem().toString(), TJml3.getText(), cmbSatuanJumlahDarah3.getSelectedItem().toString(), // 31-33
        cmbJenisDarah4.getSelectedItem().toString(), TJml4.getText(), cmbSatuanJumlahDarah4.getSelectedItem().toString(), // 34-36
        cmbJenisDarah5.getSelectedItem().toString(), TJml5.getText(), cmbSatuanJumlahDarah5.getSelectedItem().toString(), // 37-39
        cmbJenisDarah6.getSelectedItem().toString(), TJml6.getText(), cmbSatuanJumlahDarah6.getSelectedItem().toString(), // 40-42

        // Dokter, petugas, ruangan, status, tgl_update (5 fields)
        KdDokter.getText(),                             // 43. kd_dokter                
        NIP.getText(),                                  // 44. kd_petugas               
        TRuangan.getText(),                             // 45. ruangan
        cmbStatus.getSelectedItem().toString(),         // 46. status
        TLabelDarah.getText(),                          // 47. label darah
        Sequel.cariIsi("select now()"),                 // 48. tgl_update

        // WHERE clause parameter (1 parameter)
        TNoPermintaan.getText()                         // 49. WHERE no_permintaan = ?
    })==true){
        // Update table values sesuai dengan header yang lengkap (51 kolom)
        tbJadwal.setValueAt(TNoPermintaan.getText(),tbJadwal.getSelectedRow(),0);                    // No. Permintaan
        tbJadwal.setValueAt(TNoRw.getText(),tbJadwal.getSelectedRow(),1);                           // No. Rawat
        tbJadwal.setValueAt(TNoRm.getText(),tbJadwal.getSelectedRow(),2);                           // No. RM
        tbJadwal.setValueAt(Tpasien.getText(),tbJadwal.getSelectedRow(),3);                         // Nama Pasien
        tbJadwal.setValueAt(Valid.SetTgl(tglPermintaan.getSelectedItem()+""),tbJadwal.getSelectedRow(),4); // Tgl. Permintaan
        tbJadwal.setValueAt(CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem(),tbJadwal.getSelectedRow(),5); // Jam
        tbJadwal.setValueAt(lblJenisBayar.getText(),tbJadwal.getSelectedRow(),6);                   // Jenis Bayar
        tbJadwal.setValueAt(lblNoSep.getText(),tbJadwal.getSelectedRow(),7);                        // No SEP
        tbJadwal.setValueAt(TDiagnosaUtama.getText(),tbJadwal.getSelectedRow(),8);                  // Diagnosa Utama
        tbJadwal.setValueAt(TDiagnosaS1.getText(),tbJadwal.getSelectedRow(),9);                     // Diagnosa Sekunder 1
        tbJadwal.setValueAt(TDiagnosaS2.getText(),tbJadwal.getSelectedRow(),10);                    // Diagnosa Sekunder 2
        tbJadwal.setValueAt(TDiagnosaS3.getText(),tbJadwal.getSelectedRow(),11);                    // Diagnosa Sekunder 3
        tbJadwal.setValueAt(TDiagnosaS4.getText(),tbJadwal.getSelectedRow(),12);                    // Diagnosa Sekunder 4
        tbJadwal.setValueAt(TAlasan.getText(),tbJadwal.getSelectedRow(),13);                        // Alasan Transfusi
        tbJadwal.setValueAt(Thb.getText(),tbJadwal.getSelectedRow(),14);                            // HB
        tbJadwal.setValueAt(cmbCitoBiasa.getSelectedItem().toString(),tbJadwal.getSelectedRow(),15); // Keadaan
        tbJadwal.setValueAt(TKehamilan.getText(),tbJadwal.getSelectedRow(),16);                     // Kehamilan
        tbJadwal.setValueAt(TAbortus.getText(),tbJadwal.getSelectedRow(),17);                       // Abortus
        tbJadwal.setValueAt(THemolitik.getText(),tbJadwal.getSelectedRow(),18);                     // Penyakit Hemolitik
        tbJadwal.setValueAt(cmbTransfusi.getSelectedItem().toString(),tbJadwal.getSelectedRow(),19); // Riwayat Transfusi
        tbJadwal.setValueAt(TKapan.getText(),tbJadwal.getSelectedRow(),20);                         // Kapan
        tbJadwal.setValueAt(TReaksiTransfusi.getText(),tbJadwal.getSelectedRow(),21);               // Reaksi Transfusi
        tbJadwal.setValueAt(Valid.SetTgl(tglPemeriksaan.getSelectedItem()+""),tbJadwal.getSelectedRow(),22); // Tgl Pemeriksaan
        tbJadwal.setValueAt(Ttempat.getText(),tbJadwal.getSelectedRow(),23);                        // Tempat
        tbJadwal.setValueAt(THasilCoombs.getText(),tbJadwal.getSelectedRow(),24);                   // Hasil Coombs
        tbJadwal.setValueAt(cmbGolDarah.getSelectedItem().toString(),tbJadwal.getSelectedRow(),25); // Gol.Darah
        tbJadwal.setValueAt(cmbRhesus.getSelectedItem().toString(),tbJadwal.getSelectedRow(),26);   // Rhesus
        tbJadwal.setValueAt(cmbJenisDarah1.getSelectedItem().toString(),tbJadwal.getSelectedRow(),27); // Jenis Darah 1
        tbJadwal.setValueAt(TJml1.getText(),tbJadwal.getSelectedRow(),28);                          // Jumlah 1
        tbJadwal.setValueAt(cmbSatuanJumlahDarah1.getSelectedItem().toString(),tbJadwal.getSelectedRow(),29); // Satuan 1
        tbJadwal.setValueAt(cmbJenisDarah2.getSelectedItem().toString(),tbJadwal.getSelectedRow(),30); // Jenis Darah 2
        tbJadwal.setValueAt(TJml2.getText(),tbJadwal.getSelectedRow(),31);                          // Jumlah 2
        tbJadwal.setValueAt(cmbSatuanJumlahDarah2.getSelectedItem().toString(),tbJadwal.getSelectedRow(),32); // Satuan 2
        tbJadwal.setValueAt(cmbJenisDarah3.getSelectedItem().toString(),tbJadwal.getSelectedRow(),33); // Jenis Darah 3
        tbJadwal.setValueAt(TJml3.getText(),tbJadwal.getSelectedRow(),34);                          // Jumlah 3
        tbJadwal.setValueAt(cmbSatuanJumlahDarah3.getSelectedItem().toString(),tbJadwal.getSelectedRow(),35); // Satuan 3
        tbJadwal.setValueAt(cmbJenisDarah4.getSelectedItem().toString(),tbJadwal.getSelectedRow(),36); // Jenis Darah 4
        tbJadwal.setValueAt(TJml4.getText(),tbJadwal.getSelectedRow(),37);                          // Jumlah 4
        tbJadwal.setValueAt(cmbSatuanJumlahDarah4.getSelectedItem().toString(),tbJadwal.getSelectedRow(),38); // Satuan 4
        tbJadwal.setValueAt(cmbJenisDarah5.getSelectedItem().toString(),tbJadwal.getSelectedRow(),39); // Jenis Darah 5
        tbJadwal.setValueAt(TJml5.getText(),tbJadwal.getSelectedRow(),40);                          // Jumlah 5
        tbJadwal.setValueAt(cmbSatuanJumlahDarah5.getSelectedItem().toString(),tbJadwal.getSelectedRow(),41); // Satuan 5
        tbJadwal.setValueAt(cmbJenisDarah6.getSelectedItem().toString(),tbJadwal.getSelectedRow(),42); // Jenis Darah 6
        tbJadwal.setValueAt(TJml6.getText(),tbJadwal.getSelectedRow(),43);                          // Jumlah 6
        tbJadwal.setValueAt(cmbSatuanJumlahDarah6.getSelectedItem().toString(),tbJadwal.getSelectedRow(),44); // Satuan 6
        tbJadwal.setValueAt(KdDokter.getText(),tbJadwal.getSelectedRow(),45);                       // Kode Dokter
        tbJadwal.setValueAt(NmDokter.getText(),tbJadwal.getSelectedRow(),46);                     // Dokter
        tbJadwal.setValueAt(NIP.getText(),tbJadwal.getSelectedRow(),47);                            // Kode Petugas
        tbJadwal.setValueAt(NamaPetugas.getText(),tbJadwal.getSelectedRow(),48);                    // Petugas
        tbJadwal.setValueAt(TRuangan.getText(),tbJadwal.getSelectedRow(),49);                       // Ruangan
        tbJadwal.setValueAt(cmbStatus.getSelectedItem().toString(),tbJadwal.getSelectedRow(),50);   // Status
        tbJadwal.setValueAt(TLabelDarah.getText(),tbJadwal.getSelectedRow(),51);                    // Label darah
        tbJadwal.setValueAt(Sequel.cariIsi("select now()"),tbJadwal.getSelectedRow(),52);           // Tgl.Update
        emptTeks();
    }
}
    
    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }
}//GEN-LAST:event_BtnEditKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }
}//GEN-LAST:event_BtnKeluarKeyPressed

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
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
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
            Valid.pindah(evt, BtnCari,TNoRw);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void MnHasilPemeriksaanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnHasilPemeriksaanActionPerformed
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, tabel masih kosong...!!!!");
            TCari.requestFocus();
        } else if (TNoRw.getText().trim().equals("")) {
            JOptionPane.showMessageDialog(null, "Silahkan pilih salah satu data pasiennya pada tabel...!!!!");
            tbJadwal.requestFocus();
        } else {
            DlgCrossMatching pcross = new DlgCrossMatching(null, false);
            pcross.setSize(internalFrame1.getWidth() - 40, internalFrame1.getHeight() - 40);
            pcross.setLocationRelativeTo(internalFrame1);
            pcross.emptTeks();
            pcross.isCek();
            pcross.setData(TNoRm.getText(), TNoRw.getText());
            pcross.setVisible(true);
            BtnCariActionPerformed(null);
        }
    }//GEN-LAST:event_MnHasilPemeriksaanActionPerformed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        if (!TCari.getText().trim().equals("")) {
            BtnCariActionPerformed(evt);
        }

        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
            return;
        }

        Connection conn = null;
        PreparedStatement newPs = null;
        ResultSet newRs = null;

        // Simpan ps/rs field lama supaya tidak terganggu
        PreparedStatement oldPs = this.ps;
        ResultSet oldRs = this.rs;

        try {
            // Tentukan filter berdasarkan radio button
            String statusFilter;
            String statusText = "Semua Status";
            if (R1.isSelected()) {
                statusFilter = " pd.status='Belum' ";
                statusText = "Status: Belum Terpenuhi";
            } else if (R3.isSelected()) {
                statusFilter = " pd.status='Sudah' ";
                statusText = "Status: Sudah Terpenuhi";
            } else {
                statusFilter = " 1=1 ";
            }

            // Build WHERE clause
            String whereClause = statusFilter;
            String searchText = "";
            if (!TCari.getText().trim().equals("")) {
                searchText = TCari.getText().trim();
                whereClause += " and (pd.no_rawat like '%" + searchText + "%' or " +
                        "rp.no_rkm_medis like '%" + searchText + "%' or " +
                        "pas.nm_pasien like '%" + searchText + "%' or " +
                        "concat(pas.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) like '%" + searchText + "%' or " +
                        "pd.no_permintaan like '%" + searchText + "%' or " +
                        "pd.diagnosa_utama like '%" + searchText + "%' or " +
                        "pd.alasan_transfusi like '%" + searchText + "%' or " +
                        "pd.tanggal_permintaan like '%" + searchText + "%' or " +
                        "dokter.nm_dokter like '%" + searchText + "%' or " +
                        "petugas.nama like '%" + searchText + "%' or " +
                        "penjab.png_jawab like '%" + searchText + "%' or " +
                        "pd.gol_darah like '%" + searchText + "%')";
            }

            // SQL
            String sql =
                    "SELECT " +
                            " pd.no_permintaan, " +
                            " pd.no_rawat, " +
                            " rp.no_rkm_medis, " +
                            " pas.nm_pasien, " +
                            " CASE pas.jk WHEN 'L' THEN 'L' WHEN 'P' THEN 'P' ELSE pas.jk END as jk, " +
                            " CONCAT(rp.umurdaftar, ' ', rp.sttsumur) as umur, " +
                            " DATE_FORMAT(pd.tanggal_permintaan, '%d-%m-%Y') as tanggal_permintaan, " +
                            " pd.jam_permintaan, " +
                            " pd.diagnosa_utama, " +
                            " pd.alasan_transfusi, " +
                            " CONCAT(pd.gol_darah, pd.rhesus) as gol_darah, " +
                            " CONCAT( " +
                            "   CASE WHEN pd.jenis_darah1 != '' THEN CONCAT(pd.jenis_darah1, ': ', pd.jumlah1, ' ', pd.satuan1) ELSE '' END, " +
                            "   CASE WHEN pd.jenis_darah2 != '' THEN CONCAT(', ', pd.jenis_darah2, ': ', pd.jumlah2, ' ', pd.satuan2) ELSE '' END, " +
                            "   CASE WHEN pd.jenis_darah3 != '' THEN CONCAT(', ', pd.jenis_darah3, ': ', pd.jumlah2, ' ', pd.satuan3) ELSE '' END, " +
                            "   CASE WHEN pd.jenis_darah4 != '' THEN CONCAT(', ', pd.jenis_darah4, ': ', pd.jumlah2, ' ', pd.satuan4) ELSE '' END, " +
                            "   CASE WHEN pd.jenis_darah5 != '' THEN CONCAT(', ', pd.jenis_darah5, ': ', pd.jumlah2, ' ', pd.satuan5) ELSE '' END, " +
                            "   CASE WHEN pd.jenis_darah6 != '' THEN CONCAT(', ', pd.jenis_darah6, ': ', pd.jumlah3, ' ', pd.satuan6) ELSE '' END" +
                            " ) as jenis_darah, " +
                            " dokter.nm_dokter, " +
                            " petugas.nama as nm_petugas, " +
                            " penjab.png_jawab, " +
                            " pd.ruangan, " +
                            " pd.status, " +
                            " DATE_FORMAT(pd.tgl_update, '%d-%m-%Y %H:%i') as tgl_update " +
                            "FROM permintaan_darah_pmi pd " +
                            "INNER JOIN reg_periksa rp ON pd.no_rawat = rp.no_rawat " +
                            "INNER JOIN pasien pas ON rp.no_rkm_medis = pas.no_rkm_medis " +
                            "LEFT JOIN kelurahan ON pas.kd_kel = kelurahan.kd_kel " +
                            "LEFT JOIN kecamatan ON pas.kd_kec = kecamatan.kd_kec " +
                            "LEFT JOIN kabupaten ON pas.kd_kab = kabupaten.kd_kab " +
                            "LEFT JOIN penjab ON rp.kd_pj = penjab.kd_pj " +
                            "LEFT JOIN petugas ON pd.kd_petugas = petugas.nip " +
                            "LEFT JOIN dokter ON pd.kd_dokter = dokter.kd_dokter " +
                            "WHERE " + whereClause + " " +
                            "ORDER BY pd.tanggal_permintaan DESC, pd.jam_permintaan DESC";

            // Build HTML
            StringBuilder htmlContent = new StringBuilder();
            htmlContent.append(generateHTMLHeader());

            // Eksekusi query menggunakan connection global tetapi gunakan newPs/newRs lokal
            int rowCount = 0;
            StringBuilder tableRows = new StringBuilder();

            try {
                conn = koneksiDB.condb();

                // buat PreparedStatement/resultset baru khusus untuk printing
                newPs = conn.prepareStatement(sql);
                newRs = newPs.executeQuery();

                // Assign ke field sementara (jika bagian lain membaca this.ps/this.rs selama eksekusi)
                this.ps = newPs;
                this.rs = newRs;

                while (newRs.next()) {
                    rowCount++;
                    String status = newRs.getString("status") != null ? newRs.getString("status") : "";
                    String statusClass = status.equalsIgnoreCase("Belum") ? "status-belum" : "status-sudah";
                    String rowClass = (rowCount % 2 == 0) ? "row-even" : "";

                    tableRows.append("<tr class='").append(rowClass).append("'>")
                            .append("<td class='text-center'>").append(rowCount).append("</td>")
                            .append("<td>").append(newRs.getString("no_permintaan") != null ? newRs.getString("no_permintaan") : "").append("</td>")
                            .append("<td class='small-text'>").append(newRs.getString("no_rawat") != null ? newRs.getString("no_rawat") : "").append("</td>")
                            .append("<td>").append(newRs.getString("no_rkm_medis") != null ? newRs.getString("no_rkm_medis") : "").append("</td>")
                            .append("<td>").append(newRs.getString("nm_pasien") != null ? newRs.getString("nm_pasien") : "").append("</td>")
                            .append("<td class='text-center'>").append(newRs.getString("jk") != null ? newRs.getString("jk") : "").append("</td>")
                            .append("<td class='text-center'>").append(newRs.getString("umur") != null ? newRs.getString("umur") : "").append("</td>")
                            .append("<td class='text-center'>").append(newRs.getString("tanggal_permintaan") != null ? newRs.getString("tanggal_permintaan") : "").append("</td>")
                            .append("<td class='small-text'>").append(newRs.getString("diagnosa_utama") != null ? newRs.getString("diagnosa_utama") : "").append("</td>")
                            .append("<td class='small-text'>").append(newRs.getString("alasan_transfusi") != null ? newRs.getString("alasan_transfusi") : "").append("</td>")
                            .append("<td class='text-center'>").append(newRs.getString("gol_darah") != null ? newRs.getString("gol_darah") : "").append("</td>")
                            .append("<td class='small-text'>").append(newRs.getString("jenis_darah") != null ? newRs.getString("jenis_darah") : "").append("</td>")
                            .append("<td class='small-text'>").append(newRs.getString("nm_dokter") != null ? newRs.getString("nm_dokter") : "").append("</td>")
                            .append("<td class='small-text'>").append(newRs.getString("nm_petugas") != null ? newRs.getString("nm_petugas") : "").append("</td>")
                            .append("<td class='text-center ").append(statusClass).append("'>").append(status).append("</td>")
                            .append("<td class='small-text'>").append(newRs.getString("ruangan") != null ? newRs.getString("ruangan") : "").append("</td>")
                            .append("</tr>");
                }
            } finally {
                // Tutup hanya newRs & newPs — jangan tutup conn global
                try {
                    if (newRs != null && !newRs.isClosed()) newRs.close();
                } catch (Exception ignore) {}
                try {
                    if (newPs != null && !newPs.isClosed()) newPs.close();
                } catch (Exception ignore) {}

                // Restore field ps/rs ke nilai lama (oldPs/oldRs)
                this.ps = oldPs;
                this.rs = oldRs;
            }

            // Build filter info & finish HTML
            String filterInfo = statusText;
            if (!searchText.equals("")) {
                filterInfo += " | Pencarian: \"" + searchText + "\"";
            }
            htmlContent.append(generateHTMLBody(tableRows.toString(), rowCount, filterInfo));
            htmlContent.append(generateHTMLFooter());

            // Simpan file HTML (UTF-8) dan buka browser
            String fileName = "laporan_permintaan_darah_" + System.currentTimeMillis() + ".html";
            String tempDir = System.getProperty("java.io.tmpdir");
            String filePath = tempDir + File.separator + fileName;

            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(filePath), java.nio.charset.StandardCharsets.UTF_8))) {
                writer.write(htmlContent.toString());
            }

            boolean opened = false;
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop desktop = Desktop.getDesktop();
                    File f = new File(filePath);
                    if (desktop.isSupported(Desktop.Action.BROWSE)) {
                        desktop.browse(f.toURI());
                        opened = true;
                    } else if (desktop.isSupported(Desktop.Action.OPEN)) {
                        desktop.open(f);
                        opened = true;
                    }
                }
            } catch (Exception ignore) {}

            if (opened) {
                JOptionPane.showMessageDialog(null,
                        "Laporan berhasil dibuka di browser.\nTotal data: " + rowCount + " record\nSilakan tekan Ctrl+P untuk print.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                        "File laporan berhasil dibuat.\nTotal data: " + rowCount + " record\nLokasi file: " + filePath + "\nSilakan buka file tersebut di browser untuk print.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception ex) {
            System.out.println("Notifikasi : " + ex);
            JOptionPane.showMessageDialog(null, "Gagal membuat laporan : " + ex.getMessage());
        }
    }//GEN-LAST:event_BtnPrintActionPerformed

    /* ------------------------------------------------------------------
   Helper HTML generators (sesuai yang Anda kirim)
   ------------------------------------------------------------------ */
// Method untuk mengambil logo
private String getLogoBase64() {
    try {
        java.io.InputStream logoStream = Sequel.cariGambar("select setting.logo from setting");
        if (logoStream != null) {
            byte[] logoBytes = logoStream.readAllBytes(); // Java 9+
            if (logoBytes.length > 0) {
                return "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(logoBytes);
            }
        }
    } catch (Exception e) {
        System.out.println("Error loading logo: " + e.getMessage());
    }
    return "";
}


// Updated generateHTMLHeader dengan CSS untuk letterhead
private String generateHTMLHeader() {
    return "<!DOCTYPE html>" +
           "<html lang='id'>" +
           "<head>" +
           "<meta charset='UTF-8'>" +
           "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
           "<title>Laporan Data Permintaan Darah</title>" +
           "<style>" +
           "@media print { @page { size: A4 landscape; margin: 0.8cm; } body { margin: 0; padding: 0; } .no-print { display: none !important; } }" +
           "* { margin: 0; padding: 0; box-sizing: border-box; }" +
           "body { font-family: 'Arial', sans-serif; font-size: 11px; line-height: 1.3; color: #333; background: white; }" +
           ".container { max-width: 29.7cm; margin: 0 auto; padding: 0.4cm; }" +

           /* Letterhead */
           ".letterhead { margin-bottom: 15px; padding: 10px 0; }" +
           ".letterhead-content { display: flex; align-items: center; justify-content: space-between; gap: 15px; }" +
           ".logo-section { flex-shrink: 0; width: 90px; height: 90px; }" +
           ".logo-img { width: 100%; height: 100%; object-fit: contain; }" +
           ".company-name { flex-grow: 1; display: flex; align-items: center; justify-content: left; }" +
           ".company-title { font-size: 20px; font-weight: bold; color: #333; text-transform: uppercase; letter-spacing: 1px; }" +
           ".hospital-info { flex-shrink: 0; width: 160px; font-size: 11px; line-height: 1.4; text-align: left; }" +
           ".letterhead-divider { border: none; border-top: 2px solid #000; margin: 10px 0; }" +
           ".report-title { text-align: center; margin: 10px 0; }" +
           ".report-title h2 { font-size: 16px; font-weight: bold; text-decoration: underline; margin: 0; }" +

           /* Info laporan dan tabel */
           ".report-info { display: flex; justify-content: space-between; margin-bottom: 8px; font-size: 10px; }" +
           ".filter-info { background: #f5f5f5; padding: 4px; border: 1px solid #ddd; margin-bottom: 8px; font-size: 10px; }" +
           "table { width: 100%; border-collapse: collapse; font-size: 9px; margin-bottom: 12px; }" +
           "th, td { border: 1px solid #333; padding: 4px 3px; text-align: left; vertical-align: top; word-wrap: break-word; }" +
           "th { background-color: #e8e8e8; font-weight: bold; text-align: center; }" +
           ".col-no { width: 2.5%; } .col-permintaan { width: 6%; } .col-rawat { width: 7%; } .col-rm { width: 5%; }" +
           ".col-nama { width: 10%; } .col-jk { width: 2%; } .col-umur { width: 4%; } .col-tgl { width: 6%; }" +
           ".col-diagnosa { width: 14%; } .col-alasan { width: 12%; } .col-gol-darah { width: 4%; } .col-jenis-darah { width: 12%; }" +
           ".col-dokter { width: 8%; } .col-petugas { width: 7%; } .col-status { width: 4%; } .col-ruangan { width: 6%; }" +
           ".print-button { background: #2196F3; color: white; border: none; padding: 8px 16px; font-size: 11px; cursor: pointer; border-radius: 4px; margin-bottom: 10px; }" +
           ".print-button:hover { background: #1976D2; }" +
           "</style>" +
           "<script>" +
           "function printReport() { window.print(); }" +
           "window.onload = function() { document.getElementById('currentDate').innerHTML = new Date().toLocaleDateString('id-ID', {weekday:'long', year:'numeric', month:'long', day:'numeric', hour:'2-digit', minute:'2-digit'}); };" +
           "</script>" +
           "</head><body>";
}

private String generateHTMLBody(String tableRows, int totalRows, String filterInfo) {
    String logoBase64 = getLogoBase64();
    return "<div class='container'>" +
           "<button class='print-button no-print' onclick='printReport()'>🖨️ Print Laporan</button>" +

           // Letterhead
           "<div class='letterhead'>" +
             "<div class='letterhead-content'>" +
               "<div class='logo-section'>" +
                 (logoBase64.isEmpty() ? "<div>LOGO</div>" : "<img src='" + logoBase64 + "' alt='Logo' class='logo-img'>") +
               "</div>" +
               "<div class='company-name'>" +
                 "<h1 class='company-title'>PT KALIMANTAN MEDIKA NUSANTARA</h1>" +
               "</div>" +
               "<div class='hospital-info'>" +
                 akses.getnamars() + "<br>" +
                 akses.getalamatrs() + "<br>" +
                 (akses.getkabupatenrs() != null ? akses.getkabupatenrs() + "<br>" : "") +
                 (akses.getpropinsirs() != null ? akses.getpropinsirs() + "<br>" : "") +
                 "Email: " + akses.getemailrs() + "<br>" +
                 "Telp: " + akses.getkontakrs() +
               "</div>" +
             "</div>" +
             "<hr class='letterhead-divider'>" +
           "</div>" +

           "<div class='report-title'><h2>LAPORAN DATA PERMINTAAN DARAH</h2></div>" +

           "<div class='report-info'>" +
             "<div><strong>Tanggal Cetak:</strong> <span id='currentDate'></span><br>" +
             "<strong>Dicetak Oleh:</strong> " + akses.getnamauser() + "</div>" +
             "<div><strong>Total Data:</strong> " + totalRows + " record</div>" +
           "</div>" +

           "<div class='filter-info'><strong>Filter:</strong> " + filterInfo + "</div>" +

           "<div class='table-container'>" +
             "<table>" +
               "<thead><tr>" +
                 "<th class='col-no'>No</th>" +
                 "<th class='col-permintaan'>No. Permintaan</th>" +
                 "<th class='col-rawat'>No. Rawat</th>" +
                 "<th class='col-rm'>No. RM</th>" +
                 "<th class='col-nama'>Nama Pasien</th>" +
                 "<th class='col-jk'>JK</th>" +
                 "<th class='col-umur'>Umur</th>" +
                 "<th class='col-tgl'>Tgl Permintaan</th>" +
                 "<th class='col-diagnosa'>Diagnosa Utama</th>" +
                 "<th class='col-alasan'>Alasan Transfusi</th>" +
                 "<th class='col-gol-darah'>Gol. Darah</th>" +
                 "<th class='col-jenis-darah'>Jenis Darah</th>" +
                 "<th class='col-dokter'>Dokter</th>" +
                 "<th class='col-petugas'>Petugas</th>" +
                 "<th class='col-status'>Status</th>" +
                 "<th class='col-ruangan'>Ruangan</th>" +
               "</tr></thead>" +
               "<tbody>" + tableRows + "</tbody>" +
             "</table>" +
           "</div>" +
           "</div>";
}

private String generateHTMLFooter() {
    return "<div class='footer'>" +
           "<div><div class='small-text'>" +
           "* Status: Belum = Tindakan Transfusi Belum Dilakukan, Sudah = Tindakan Transfusi Sudah Selesai Dilakukan<br>" +
           "* Laporan ini digenerate otomatis oleh sistem" +
           "</div></div>" +
           "<div class='printed-by'>" +
           "<br><em>Dicetak oleh:</em><br>" +
           "<strong>" + akses.getnamauser() + "</strong><br>" +
           "NIP. " + akses.getkode() +
           "</div></div></body></html>";
}
    
    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnPrintActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnAll, BtnKeluar);
        }
    }//GEN-LAST:event_BtnPrintKeyPressed

    private void R1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_R1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_R1ActionPerformed

    private void DTPCari1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPCari1ItemStateChanged
        R1.setSelected(true);
    }//GEN-LAST:event_DTPCari1ItemStateChanged

    private void DTPCari2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPCari2ItemStateChanged
        R3.setSelected(true);
    }//GEN-LAST:event_DTPCari2ItemStateChanged

    private void DTPCari1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPCari1KeyPressed
        Valid.pindah(evt,TCari,DTPCari2);
    }//GEN-LAST:event_DTPCari1KeyPressed

    private void DTPCari2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPCari2KeyPressed
        Valid.pindah(evt,TCari,DTPCari1);
    }//GEN-LAST:event_DTPCari2KeyPressed

    private void R3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_R3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_R3ActionPerformed

    private void DTPCari2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DTPCari2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DTPCari2ActionPerformed

    private void R4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_R4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_R4ActionPerformed

    private void MnCetakPermintaanDarahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCetakPermintaanDarahActionPerformed
        if (tbJadwal.getSelectedRow() > -1) {
            try {
                // Ambil no_permintaan dari kolom yang sesuai (bukan No. Rawat)
                String noPermintaan = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 0).toString(); // Sesuaikan dengan kolom no_permintaan

                // Ambil data petugas dari JTable
                String nipPetugas = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 46).toString(); // Kode Petugas
                String namaPetugas = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 47).toString(); // Petugas

                // Ambil data dokter dari JTable
                String kdDokter = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 44).toString(); // Kode Dokter
                String namaDokter = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 45).toString(); // Dokter

                String tglPermintaan = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 4).toString();   // Tgl.Permintaan (kolom ke-4)

                Map<String, Object> param = new HashMap<>();
                param.put("namars", akses.getnamars());
                param.put("alamatrs", akses.getalamatrs());
                param.put("kotars", akses.getkabupatenrs());
                param.put("propinsirs", akses.getpropinsirs());
                param.put("kontakrs", akses.getkontakrs());
                param.put("emailrs", akses.getemailrs());
                param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

                // png_jawab ambil langsung dari pd.jenis_bayar
                String jenisBayar = tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 6).toString(); // Jenis Bayar dari kolom ke-6
                param.put("png_jawab", jenisBayar);

                // Ambil fingerprint PETUGAS berdasarkan NIP (pegawai.nik)
                String fingerPetugas = Sequel.cariIsi(
                    "select sha1(sidikjari.sidikjari) from sidikjari " +
                    "inner join pegawai on pegawai.id = sidikjari.id where pegawai.nik = ?",
                    nipPetugas
                );

                // Ambil fingerprint DOKTER berdasarkan kode dokter
                // Asumsi: dokter.kd_dokter = pegawai.nik atau ada relasi lain
                String fingerDokter = Sequel.cariIsi(
                    "select sha1(sidikjari.sidikjari) from sidikjari " +
                    "inner join pegawai on pegawai.id = sidikjari.id " +
                    "inner join dokter on dokter.kd_dokter = pegawai.nik " +
                    "where dokter.kd_dokter = ?",
                    kdDokter
                );

                // Jika struktur tabel berbeda, gunakan alternatif ini:
                // String fingerDokter = Sequel.cariIsi(
                //     "select sha1(sidikjari.sidikjari) from sidikjari " +
                //     "inner join pegawai on pegawai.id = sidikjari.id where pegawai.nik = ?",
                //     kdDokter
                // );

                // Parameter fingerprint untuk petugas
                param.put("finger_petugas",
                    "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                    "\nDitandatangani secara elektronik oleh " + namaPetugas + " (Petugas)" +
                    "\nID " + (fingerPetugas == null || fingerPetugas.equals("") ? nipPetugas : fingerPetugas) +
                    "\n" + Valid.SetTgl3(tglPermintaan)
                );

                // Parameter fingerprint untuk dokter
                param.put("finger_dokter",
                    "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                    "\nDitandatangani secara elektronik oleh " + namaDokter + " (Dokter)" +
                    "\nID " + (fingerDokter == null || fingerDokter.equals("") ? kdDokter : fingerDokter) +
                    "\n" + Valid.SetTgl3(tglPermintaan)
                );

                // Parameter gabungan (jika ingin ditampilkan bersamaan)
                param.put("finger",
                    "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() +
                    "\n\nDitandatangani secara elektronik oleh:" +
                    "\nDokter: " + namaDokter +
                    "\nID " + (fingerDokter == null || fingerDokter.equals("") ? kdDokter : fingerDokter) +
                    "\n\nPetugas: " + namaPetugas +
                    "\nID " + (fingerPetugas == null || fingerPetugas.equals("") ? nipPetugas : fingerPetugas) +
                    "\n\n" + Valid.SetTgl3(tglPermintaan)
                );

                // SQL laporan — WHERE clause diperbaiki menggunakan no_permintaan
                String sql =
                    "SELECT rp.no_rawat, pas.no_rkm_medis, pas.nm_pasien, rp.umurdaftar, rp.sttsumur, " +
                    "       CASE pas.jk WHEN 'L' THEN 'Laki-laki' WHEN 'P' THEN 'Perempuan' ELSE pas.jk END as jk, pas.tmp_lahir, pas.tgl_lahir, concat(pas.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab,', ',propinsi.nm_prop) as alamat, pas.namakeluarga, " +
                    "       pd.no_permintaan, pd.tanggal_permintaan, pd.jam_permintaan, pd.jenis_bayar, pd.no_sep, " +
                    "       pd.diagnosa_utama, pd.diagnosa_sk1, pd.diagnosa_sk2, pd.diagnosa_sk3, pd.diagnosa_sk4, " +
                    "       pd.alasan_transfusi, pd.hb, pd.keadaan, pd.kehamilan, pd.abortus, pd.penyakit_hemolitik, " +
                    "       pd.riwayat_transfusi, pd.kapan, pd.reaksi_transfusi, pd.tgl_pemeriksaan, pd.tempat, pd.hasil_coombs, " +
                    "       pd.gol_darah, pd.rhesus, " +
                    "       pd.jenis_darah1, pd.jumlah1, pd.satuan1, " +
                    "       pd.jenis_darah2, pd.jumlah2, pd.satuan2, " +
                    "       pd.jenis_darah3, pd.jumlah3, pd.satuan3, " +
                    "       pd.jenis_darah4, pd.jumlah4, pd.satuan4, " +
                    "       pd.jenis_darah5, pd.jumlah5, pd.satuan5, " +
                    "       pd.jenis_darah6, pd.jumlah6, pd.satuan6, " +
                    "       pd.kd_dokter, dokter.nm_dokter, dokter.no_ijn_praktek, pd.kd_petugas, petugas.nama, " +
                    "       pd.ruangan, pd.status, pd.tgl_update, penjab.png_jawab, petugas.nama AS petugas_nama " +
                    "FROM permintaan_darah_pmi pd " +
                    "INNER JOIN reg_periksa rp ON pd.no_rawat = rp.no_rawat " +
                    "INNER JOIN pasien pas ON rp.no_rkm_medis = pas.no_rkm_medis " +
                    "LEFT JOIN kelurahan ON pas.kd_kel = kelurahan.kd_kel " +
                    "LEFT JOIN kecamatan ON pas.kd_kec = kecamatan.kd_kec " +
                    "LEFT JOIN kabupaten ON pas.kd_kab = kabupaten.kd_kab " +
                    "LEFT JOIN propinsi ON pas.kd_prop = propinsi.kd_prop " +
                    "LEFT JOIN penjab ON rp.kd_pj = penjab.kd_pj " +
                    "LEFT JOIN petugas ON pd.kd_petugas = petugas.nip " +
                    "LEFT JOIN dokter ON pd.kd_dokter = dokter.kd_dokter " +
                    "WHERE pd.no_permintaan = '" + noPermintaan + "'";

                Valid.MyReportqry(
                    "rptCetakPermintaanDarah.jasper",
                    "report",
                    "::[ FORMULIR PERMINTAAN DARAH ]::",
                    sql,
                    param
                );
            } catch (Exception ex) {
                System.out.println("Notifikasi : " + ex);
                JOptionPane.showMessageDialog(null, "Gagal mencetak : " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(null, "Silahkan pilih data terlebih dahulu..!!");
        }
    }//GEN-LAST:event_MnCetakPermintaanDarahActionPerformed

    private void NIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NIPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NIPKeyPressed

    private void TAlasanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TAlasanKeyPressed
        //        Valid.pindah2(evt,T,BtnSimpan);
    }//GEN-LAST:event_TAlasanKeyPressed

    private void NamaPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaPetugasKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NamaPetugasKeyPressed

    private void TJml1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TJml1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TJml1KeyPressed

    private void TKapanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TKapanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TKapanKeyPressed

    private void ThbKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ThbKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ThbKeyPressed

    private void KdDokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdDokterKeyPressed

    }//GEN-LAST:event_KdDokterKeyPressed

    private void BtnDokterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokterActionPerformed
        dokter.isCek();
        dokter.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        dokter.setLocationRelativeTo(internalFrame1);
        dokter.setAlwaysOnTop(false);
        dokter.setVisible(true);
    }//GEN-LAST:event_BtnDokterActionPerformed

    private void BtnDokterKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnDokterKeyPressed
        //Valid.pindah(evt,Monitoring,BtnSimpan);
    }//GEN-LAST:event_BtnDokterKeyPressed

    private void btnPetugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPetugasActionPerformed
        petugas.emptTeks();
        petugas.isCek();
        petugas.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        petugas.setLocationRelativeTo(internalFrame1);
        petugas.setVisible(true);
    }//GEN-LAST:event_btnPetugasActionPerformed

    private void TReaksiTransfusiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TReaksiTransfusiKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TReaksiTransfusiKeyPressed

    private void TtempatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TtempatKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TtempatKeyPressed

    private void THasilCoombsKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_THasilCoombsKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_THasilCoombsKeyPressed

    private void TKehamilanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TKehamilanKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TKehamilanKeyPressed

    private void TAbortusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TAbortusKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TAbortusKeyPressed

    private void THemolitikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_THemolitikKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_THemolitikKeyPressed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void TJml2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TJml2KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TJml2KeyPressed

    private void TJml3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TJml3KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TJml3KeyPressed

    private void TJml4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TJml4KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TJml4KeyPressed

    private void TJml5KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TJml5KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TJml5KeyPressed

    private void TJml6KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TJml6KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TJml6KeyPressed

    private void ckbDataSEPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ckbDataSEPActionPerformed
        if (ckbDataSEP.isSelected()) {
            try {
                 // Validasi input
                 if (TNoRw.getText().trim().isEmpty()) {
                     JOptionPane.showMessageDialog(null, 
                         "Nomor Rawat tidak boleh kosong!", 
                         "Peringatan", JOptionPane.WARNING_MESSAGE);
                     ckbDataSEP.setSelected(false);
                     return;
                 }

                 String noSep = "";
                 PreparedStatement ps = null;
                 ResultSet rs = null;

                 try {
                     // Ambil no_sep dari tabel bridging_sep
                     ps = koneksi.prepareStatement(
                         "SELECT no_sep FROM bridging_sep WHERE no_rawat = ?"
                     );
                     ps.setString(1, TNoRw.getText().trim());
                     rs = ps.executeQuery();

                     if (rs.next()) {
                         noSep = rs.getString("no_sep");
                         lblNoSep.setText(noSep != null ? noSep : "-");

                         JOptionPane.showMessageDialog(null, 
                             "No. SEP berhasil diambil: " + noSep, 
                             "Sukses", JOptionPane.INFORMATION_MESSAGE);
                     } else {
                         JOptionPane.showMessageDialog(null, 
                             "Data SEP tidak ditemukan untuk No. Rawat: " + TNoRw.getText(), 
                             "Informasi", JOptionPane.INFORMATION_MESSAGE);
                         lblNoSep.setText("-");
                         ckbDataSEP.setSelected(false);
                     }

                 } catch (Exception e) {
                     System.out.println("Error saat ambil no_sep: " + e);
                     JOptionPane.showMessageDialog(null, 
                         "Gagal mengambil data SEP: " + e.getMessage(), 
                         "Error", JOptionPane.ERROR_MESSAGE);
                     lblNoSep.setText("-");
                     ckbDataSEP.setSelected(false);
                 } finally {
                     if (rs != null) try { rs.close(); } catch (Exception ex) {}
                     if (ps != null) try { ps.close(); } catch (Exception ex) {}
                 }

             } catch (Exception e) {
                 System.out.println("Error umum di ckbDataSEP: " + e);
                 JOptionPane.showMessageDialog(null, 
                     "Terjadi kesalahan: " + e.getMessage(), 
                     "Error", JOptionPane.ERROR_MESSAGE);
                 lblNoSep.setText("-");
                 ckbDataSEP.setSelected(false);
             }

        } else {
             // Jika tidak dicentang, reset label
             lblNoSep.setText("-");
             JOptionPane.showMessageDialog(null, 
                 "Label No. SEP telah dibersihkan!", 
                 "Informasi", JOptionPane.INFORMATION_MESSAGE);
        } 
    }//GEN-LAST:event_ckbDataSEPActionPerformed

    private void tglPermintaanItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_tglPermintaanItemStateChanged
        try{
        autoNomorPermintaan();
        } catch (Exception e) {
        }
    }//GEN-LAST:event_tglPermintaanItemStateChanged

    private void CmbJamKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CmbJamKeyPressed
        Valid.pindah(evt,tglPermintaan,CmbMenit);
    }//GEN-LAST:event_CmbJamKeyPressed

    private void CmbMenitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CmbMenitKeyPressed
        Valid.pindah(evt,CmbJam,CmbDetik);
    }//GEN-LAST:event_CmbMenitKeyPressed

    private void CmbDetikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CmbDetikKeyPressed
        Valid.pindah(evt,CmbMenit,TRuangan);
    }//GEN-LAST:event_CmbDetikKeyPressed

    private void TDiagnosaUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TDiagnosaUtamaKeyPressed
        Valid.pindah(evt,TRuangan,TDiagnosaS1);
    }//GEN-LAST:event_TDiagnosaUtamaKeyPressed

    private void btnDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaActionPerformed
        bukaDialogDiagnosa(TDiagnosaUtama);
    }//GEN-LAST:event_btnDiagnosaActionPerformed

    private void btnDiagnosaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaKeyPressed
        Valid.pindah(evt,TDiagnosaUtama,TDiagnosaS1);
    }//GEN-LAST:event_btnDiagnosaKeyPressed

    private void TDiagnosaS1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TDiagnosaS1KeyPressed
        Valid.pindah(evt,TDiagnosaUtama,TDiagnosaS2);// TODO add your handling code here:
    }//GEN-LAST:event_TDiagnosaS1KeyPressed

    private void btnDiagnosaSekunder1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder1ActionPerformed
        bukaDialogDiagnosa(TDiagnosaS1);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder1ActionPerformed

    private void btnDiagnosaSekunder1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder1KeyPressed
        Valid.pindah(evt,btnDiagnosa,btnDiagnosaSekunder2);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder1KeyPressed

    private void TDiagnosaS3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TDiagnosaS3KeyPressed
        Valid.pindah(evt,TDiagnosaS2,TDiagnosaS4);// TODO add your handling code here:
    }//GEN-LAST:event_TDiagnosaS3KeyPressed

    private void btnDiagnosaSekunder3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder3ActionPerformed
        bukaDialogDiagnosa(TDiagnosaS3);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder3ActionPerformed

    private void btnDiagnosaSekunder3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder3KeyPressed
        Valid.pindah(evt,btnDiagnosaSekunder2,btnDiagnosaSekunder4);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder3KeyPressed

    private void TDiagnosaS2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TDiagnosaS2KeyPressed
        Valid.pindah(evt,TDiagnosaS1,TDiagnosaS3);// TODO add your handling code here:
    }//GEN-LAST:event_TDiagnosaS2KeyPressed

    private void TDiagnosaS4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TDiagnosaS4KeyPressed
        Valid.pindah(evt,TDiagnosaS3,TAlasan);// TODO add your handling code here:
    }//GEN-LAST:event_TDiagnosaS4KeyPressed

    private void btnDiagnosaSekunder2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder2ActionPerformed
        bukaDialogDiagnosa(TDiagnosaS2);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder2ActionPerformed

    private void btnDiagnosaSekunder2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder2KeyPressed
        Valid.pindah(evt,btnDiagnosaSekunder1,btnDiagnosaSekunder3);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder2KeyPressed

    private void btnDiagnosaSekunder4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder4ActionPerformed
        bukaDialogDiagnosa(TDiagnosaS4);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder4ActionPerformed

    private void btnDiagnosaSekunder4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder4KeyPressed
        Valid.pindah(evt,btnDiagnosaSekunder3,TAlasan);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder4KeyPressed

    private void tbJadwalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbJadwalMouseClicked
        if(tabMode.getRowCount() != 0){
            if(evt.getClickCount() == 2){  // hanya jalan kalau klik 2x
                try {
                    getData();
                } catch (Exception e) {
                    System.err.println("Error getData() : " + e.getMessage());
                }
            }
        }
    }//GEN-LAST:event_tbJadwalMouseClicked

    private void tbJadwalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbJadwalKeyPressed
        if(tabMode.getRowCount() != 0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                // Untuk keyboard, gunakan invokeLater juga
                javax.swing.SwingUtilities.invokeLater(() -> {
                    try {
                        getData();
                    } catch (java.lang.NullPointerException e) {
                        System.err.println("NullPointerException in getData(): " + e.getMessage());
                    }
                });
            } else if(evt.getKeyCode()==KeyEvent.VK_SPACE){
                javax.swing.SwingUtilities.invokeLater(() -> {
                    try {
                        ChkInput.setSelected(true);
                        isForm(); 
                        getData();
                    } catch (java.lang.NullPointerException e) {
                        System.err.println("NullPointerException in getData(): " + e.getMessage());
                    }
                });
            }
        }
    }//GEN-LAST:event_tbJadwalKeyPressed

    private void TLabelDarahKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TLabelDarahKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TLabelDarahKeyPressed

    private void BtnMonitoringReaksiTranfusiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnMonitoringReaksiTranfusiActionPerformed
        if(Tpasien.getText().trim().equals("")||TNoRw.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null,"Maaf, Silahkan anda pilih dulu dengan menklik data pada table...!!!");
            TCari.requestFocus();
        }else{
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            RMDataMonitoringReaksiTranfusi form=new RMDataMonitoringReaksiTranfusi(null,false);
            form.isCek();
            form.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            form.setLocationRelativeTo(internalFrame1);
            form.setVisible(true);
            form.emptTeks();
            form.setNoRm(TNoRw.getText(),DTPCari2.getDate());
            this.setCursor(Cursor.getDefaultCursor());
        }// TODO add your handling code here:
    }//GEN-LAST:event_BtnMonitoringReaksiTranfusiActionPerformed

    private javax.swing.JMenuItem MnLaporanReaksiTranfusi;

    private void MnLaporanReaksiTranfusiActionPerformed(java.awt.event.ActionEvent evt) {
        if(Tpasien.getText().trim().equals("")||TNoRw.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null,"Maaf, Silahkan anda pilih dulu dengan menklik data pada table...!!!");
            TCari.requestFocus();
        }else{
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            RMReaksiTransfusi form=new RMReaksiTransfusi(null,false);
            form.isCek();
            form.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            form.setLocationRelativeTo(internalFrame1);
            form.setVisible(true);
            form.emptTeks();
            form.setNoRm(TNoRw.getText(),DTPCari2.getDate());
            this.setCursor(Cursor.getDefaultCursor());
        }
    }

    private void MnCetakSEPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCetakSEPActionPerformed
        // TODO add your handling code here:
        if(TNoRw.getText().trim().equals("")){
            JOptionPane.showMessageDialog(null,"Maaf, silahkan pilih data pasien terlebih dahulu...!!!!");
            TNoRw.requestFocus();
            return;
        }

        try {
            // Ambil no_sep dan jnspelayanan dari database berdasarkan no_rawat
            String noSep = "";
            String jnsPelayanan = "";

            PreparedStatement ps = koneksi.prepareStatement(
                "SELECT no_sep, jnspelayanan FROM bridging_sep WHERE no_rawat=?"
            );
            ps.setString(1, TNoRw.getText());
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                noSep = rs.getString("no_sep");
                jnsPelayanan = rs.getString("jnspelayanan");
            } else {
                JOptionPane.showMessageDialog(null, "Data SEP tidak ditemukan untuk No. Rawat: " + TNoRw.getText());
                return;
            }
            rs.close();
            ps.close();

            // Set parameter untuk report
            Map<String, Object> param = new HashMap<>();
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("prb", Sequel.cariIsi("SELECT bpjs_prb.prb FROM bpjs_prb WHERE bpjs_prb.no_sep=?", noSep));
            param.put("logo", Sequel.cariGambar("SELECT gambar.bpjs FROM gambar")); 
            param.put("parameter", noSep);

            // Cetak report berdasarkan jenis pelayanan
            if(jnsPelayanan.equals("1")){
                Valid.MyReport("rptBridgingSEP.jasper", "report", "::[ Cetak SEP ]::", param);
            } else if(jnsPelayanan.equals("2")){
                Valid.MyReport("rptBridgingSEP2.jasper", "report", "::[ Cetak SEP ]::", param);
            } else {
                JOptionPane.showMessageDialog(null, "Jenis pelayanan tidak valid!");
            }

        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
            JOptionPane.showMessageDialog(null, "Maaf, gagal mencetak SEP. " + e);
        }
    }//GEN-LAST:event_MnCetakSEPActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgPermintaanDarah dialog = new DlgPermintaanDarah(new javax.swing.JFrame(), true);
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
    private javax.swing.JMenuItem BtnMonitoringReaksiTranfusi;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkJln;
    private widget.ComboBox CmbDetik;
    private widget.ComboBox CmbJam;
    private widget.ComboBox CmbMenit;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.PanelBiasa FormInput;
    private widget.TextBox KdDokter;
    private widget.Label LCount;
    private javax.swing.JMenuItem MnCetakPermintaanDarah;
    private javax.swing.JMenuItem MnCetakSEP;
    private javax.swing.JMenuItem MnHasilPemeriksaan;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private widget.TextBox NmDokter;
    private javax.swing.JPanel PanelInput;
    private widget.RadioButton R1;
    private widget.RadioButton R3;
    private widget.RadioButton R4;
    private widget.ScrollPane Scroll;
    private widget.TextBox TAbortus;
    private widget.TextArea TAlasan;
    public widget.TextBox TCari;
    private widget.TextBox TDiagnosaS1;
    private widget.TextBox TDiagnosaS2;
    private widget.TextBox TDiagnosaS3;
    private widget.TextBox TDiagnosaS4;
    private widget.TextBox TDiagnosaUtama;
    private widget.TextBox THasilCoombs;
    private widget.TextBox THemolitik;
    private widget.TextBox TJml1;
    private widget.TextBox TJml2;
    private widget.TextBox TJml3;
    private widget.TextBox TJml4;
    private widget.TextBox TJml5;
    private widget.TextBox TJml6;
    private widget.TextBox TKapan;
    private widget.TextBox TKehamilan;
    private widget.TextArea TLabelDarah;
    private widget.TextBox TNoPermintaan;
    private widget.TextBox TNoRm;
    private widget.TextBox TNoRw;
    private widget.TextBox TReaksiTransfusi;
    private widget.TextBox TRuangan;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox Thb;
    private widget.TextBox Tpasien;
    private widget.TextBox Ttempat;
    private widget.Button btnDiagnosa;
    private widget.Button btnDiagnosaSekunder1;
    private widget.Button btnDiagnosaSekunder2;
    private widget.Button btnDiagnosaSekunder3;
    private widget.Button btnDiagnosaSekunder4;
    private widget.Button btnPetugas;
    private javax.swing.ButtonGroup buttonGroup1;
    private widget.CekBox ckbDataSEP;
    private widget.ComboBox cmbCitoBiasa;
    private widget.ComboBox cmbGolDarah;
    private widget.ComboBox cmbJenisDarah1;
    private widget.ComboBox cmbJenisDarah2;
    private widget.ComboBox cmbJenisDarah3;
    private widget.ComboBox cmbJenisDarah4;
    private widget.ComboBox cmbJenisDarah5;
    private widget.ComboBox cmbJenisDarah6;
    private widget.ComboBox cmbRhesus;
    private widget.ComboBox cmbSatuanJumlahDarah1;
    private widget.ComboBox cmbSatuanJumlahDarah2;
    private widget.ComboBox cmbSatuanJumlahDarah3;
    private widget.ComboBox cmbSatuanJumlahDarah4;
    private widget.ComboBox cmbSatuanJumlahDarah5;
    private widget.ComboBox cmbSatuanJumlahDarah6;
    private widget.ComboBox cmbStatus;
    private widget.ComboBox cmbTransfusi;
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
    private widget.Label jLabel26;
    private widget.Label jLabel27;
    private widget.Label jLabel28;
    private widget.Label jLabel29;
    private widget.Label jLabel3;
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
    private widget.Label jLabel42;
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
    private widget.Label jLabel57;
    private widget.Label jLabel58;
    private widget.Label jLabel59;
    private widget.Label jLabel6;
    private widget.Label jLabel60;
    private widget.Label jLabel61;
    private widget.Label jLabel62;
    private widget.Label jLabel7;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.Label lblJenisBayar;
    private widget.Label lblKelamin;
    private widget.Label lblNoSep;
    private widget.Label lblTglLahir;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollPane1;
    private widget.ScrollPane scrollPane8;
    private widget.ScrollPane scrollPane9;
    private widget.Table tbJadwal;
    private widget.Tanggal tglPemeriksaan;
    private widget.Tanggal tglPermintaan;
    // End of variables declaration//GEN-END:variables

public void tampil() {
    StringBuilder whereClause = new StringBuilder();

    if (R1.isSelected()) {
        whereClause.append("pd.status='Belum'");
    } else if (R3.isSelected()) {
        whereClause.append("pd.status='Sudah'");
    } else if (R4.isSelected()) {
        whereClause.append("pd.status='Proses'");
    }

    if (R3.isSelected() && DTPCari1.getDate() != null && DTPCari2.getDate() != null) {
        if (whereClause.length() > 0) whereClause.append(" AND ");
        whereClause.append("pd.tanggal_permintaan BETWEEN ? AND ?");
    }

    if (!TCari.getText().trim().isEmpty()) {
        if (whereClause.length() > 0) whereClause.append(" AND ");
        whereClause.append("(pd.no_rawat LIKE ? " +
                           "OR pas.no_rkm_medis LIKE ? " +
                           "OR pd.no_permintaan LIKE ? " +
                           "OR pas.nm_pasien LIKE ? " +
                           "OR d.nm_dokter LIKE ? " +
                           "OR pgt.nama LIKE ?)");
    }

    String query =
        "SELECT pd.no_permintaan, pd.no_rawat, pas.no_rkm_medis, pas.nm_pasien AS nama, " +
        "pd.tanggal_permintaan AS tgl_permintaan, pd.jam_permintaan AS jam, " +
        "pd.jenis_bayar, pd.no_sep, " +
        "pd.diagnosa_utama, pd.diagnosa_sk1 AS diagnosa_sek1, pd.diagnosa_sk2 AS diagnosa_sek2, pd.diagnosa_sk3 AS diagnosa_sek3, pd.diagnosa_sk4 AS diagnosa_sek4, " +
        "pd.alasan_transfusi AS alasan, pd.hb, pd.keadaan AS kondisi, pd.kehamilan, pd.abortus, pd.penyakit_hemolitik AS hemolitik, " +
        "pd.riwayat_transfusi AS transfusi_sebelumnya, pd.kapan, pd.reaksi_transfusi, " +
        "pd.tgl_pemeriksaan, pd.tempat AS tempat_pemeriksaan, pd.hasil_coombs, " +
        "pd.gol_darah, pd.rhesus, " +
        "pd.jenis_darah1, pd.jumlah1 AS jml1, pd.satuan1, " +
        "pd.jenis_darah2, pd.jumlah2 AS jml2, pd.satuan2, " +
        "pd.jenis_darah3, pd.jumlah3 AS jml3, pd.satuan3, " +
        "pd.jenis_darah4, pd.jumlah4 AS jml4, pd.satuan4, " +
        "pd.jenis_darah5, pd.jumlah5 AS jml5, pd.satuan5, " +
        "pd.jenis_darah6, pd.jumlah6 AS jml6, pd.satuan6, " +
        "pd.kd_dokter AS kd_dokter, d.nm_dokter AS dokter, pd.kd_petugas AS kd_petugas, pgt.nama AS petugas, " +
        "pd.ruangan, pd.status, pd.labeldarah, pd.tgl_update " +
        "FROM permintaan_darah_pmi pd " +
        "INNER JOIN reg_periksa rp ON pd.no_rawat = rp.no_rawat " +
        "INNER JOIN pasien pas ON rp.no_rkm_medis = pas.no_rkm_medis " +
        "LEFT JOIN dokter d ON pd.kd_dokter = d.kd_dokter " +
        "LEFT JOIN petugas pgt ON pd.kd_petugas = pgt.nip";

    if (whereClause.length() > 0) {
        query += " WHERE " + whereClause.toString();
    }

    Valid.tabelKosong(tabMode);
    try (PreparedStatement ps = koneksi.prepareStatement(query)) {
        int paramIndex = 1;
        if (R3.isSelected() && DTPCari1.getDate() != null && DTPCari2.getDate() != null) {
            ps.setString(paramIndex++, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
            ps.setString(paramIndex++, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
        }
        if (!TCari.getText().trim().isEmpty()) {
            String searchParam = "%" + TCari.getText().trim() + "%";
            for (int i = 0; i < 6; i++) {
                ps.setString(paramIndex++, searchParam);
            }
        }

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tabMode.addRow(new Object[]{
                    rs.getString("no_permintaan"),
                    rs.getString("no_rawat"),
                    rs.getString("no_rkm_medis"),
                    rs.getString("nama"),
                    rs.getString("tgl_permintaan"),
                    rs.getString("jam"),
                    rs.getString("jenis_bayar"),
                    rs.getString("no_sep"),
                    rs.getString("diagnosa_utama"),
                    rs.getString("diagnosa_sek1"),
                    rs.getString("diagnosa_sek2"),
                    rs.getString("diagnosa_sek3"),
                    rs.getString("diagnosa_sek4"),
                    rs.getString("alasan"),
                    rs.getString("hb"),
                    rs.getString("kondisi"),
                    rs.getString("kehamilan"),
                    rs.getString("abortus"),
                    rs.getString("hemolitik"),
                    rs.getString("transfusi_sebelumnya"),
                    rs.getString("kapan"),
                    rs.getString("reaksi_transfusi"),
                    rs.getString("tgl_pemeriksaan"),
                    rs.getString("tempat_pemeriksaan"),
                    rs.getString("hasil_coombs"),
                    rs.getString("gol_darah"),
                    rs.getString("rhesus"),
                    rs.getString("jenis_darah1"), rs.getString("jml1"), rs.getString("satuan1"),
                    rs.getString("jenis_darah2"), rs.getString("jml2"), rs.getString("satuan2"),
                    rs.getString("jenis_darah3"), rs.getString("jml3"), rs.getString("satuan3"),
                    rs.getString("jenis_darah4"), rs.getString("jml4"), rs.getString("satuan4"),
                    rs.getString("jenis_darah5"), rs.getString("jml5"), rs.getString("satuan5"),
                    rs.getString("jenis_darah6"), rs.getString("jml6"), rs.getString("satuan6"),
                    rs.getString("kd_dokter"),
                    rs.getString("dokter"),
                    rs.getString("kd_petugas"),
                    rs.getString("petugas"),
                    rs.getString("ruangan"),
                    rs.getString("status"),
                    rs.getString("labeldarah"),
                    rs.getString("tgl_update")
                });
            }
        }
    } catch (Exception e) {
        System.out.println("Notifikasi : " + e);
    }

    LCount.setText(String.valueOf(tabMode.getRowCount()));
}


    public void emptTeks() {
        TRuangan.setText("");
        tglPermintaan.setDate(new Date());
        DTPCari1.setDate(new Date());        
        TCari.setText("");

        // edit        
        TNoRw.setText("");
        TNoRm.setText("");
        Tpasien.setText("");
        TanggalRegistrasi.setText("");
        lblKelamin.setText(""); // tambahan untuk JK

        Valid.SetTgl(DTPCari2, Sequel.cariIsi("select DATE_ADD(now(),interval 60 day)"));
        TDiagnosaUtama.setText("");
        TDiagnosaS1.setText("");
        TDiagnosaS2.setText("");
        TDiagnosaS3.setText("");
        TDiagnosaS4.setText("");

        TAlasan.setText("");
        Thb.setText("");
        cmbCitoBiasa.setSelectedIndex(0);
        TKehamilan.setText("");
        TAbortus.setText("");
        THemolitik.setText("");
        cmbTransfusi.setSelectedIndex(0);
        TKapan.setText("");        
        TReaksiTransfusi.setText("");
        tglPemeriksaan.setDate(new Date());
        Ttempat.setText("");
        THasilCoombs.setText("");
        cmbGolDarah.setSelectedIndex(0);
        cmbRhesus.setSelectedIndex(0);      
        
        cmbJenisDarah1.setSelectedIndex(0);
        TJml1.setText("");
        cmbSatuanJumlahDarah1.setSelectedIndex(0);

        cmbJenisDarah2.setSelectedIndex(0);
        TJml2.setText("");
        cmbSatuanJumlahDarah2.setSelectedIndex(0);

        cmbJenisDarah3.setSelectedIndex(0);
        TJml3.setText("");
        cmbSatuanJumlahDarah3.setSelectedIndex(0);

        cmbJenisDarah4.setSelectedIndex(0);
        TJml4.setText("");
        cmbSatuanJumlahDarah4.setSelectedIndex(0);

        cmbJenisDarah5.setSelectedIndex(0);
        TJml5.setText("");
        cmbSatuanJumlahDarah5.setSelectedIndex(0);

        cmbJenisDarah6.setSelectedIndex(0);
        TJml6.setText("");
        cmbSatuanJumlahDarah6.setSelectedIndex(0);

        KdDokter.setText("");
        NmDokter.setText("");
        //NIP.setText("");
        //NamaPetugas.setText("");
        
        lblJenisBayar.setText("");
        lblNoSep.setText("");

        TLabelDarah.setText("");
        cmbStatus.setSelectedIndex(0);        

        autoNomorPermintaan();
    }


    private void getData() {
        terlaksana = "";
        kdsps = "";

        if (tbJadwal.getSelectedRow() != -1) {
            // Identitas utama
            //TNoPermintaan.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 0).toString());
            TNoRw.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 1).toString());
            TNoRm.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 2).toString());
            Tpasien.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 3).toString());

            // Tanggal & jam permintaan
            Valid.SetTgl(tglPermintaan, tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 4).toString());
            CmbJam.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(),5).toString().substring(0,2));
            CmbMenit.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(),5).toString().substring(3,5));
            CmbDetik.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(),5).toString().substring(6,8));
            

            // Jenis bayar & SEP
            lblJenisBayar.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 6).toString());
            lblNoSep.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 7).toString());

            // Diagnosa
            TDiagnosaUtama.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 8).toString());
            TDiagnosaS1.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 9).toString());
            TDiagnosaS2.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 10).toString());
            TDiagnosaS3.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 11).toString());
            TDiagnosaS4.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 12).toString());

            // Keterangan medis
            TAlasan.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 13).toString());
            Thb.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 14).toString());
            cmbCitoBiasa.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 15).toString());
            TKehamilan.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 16).toString());
            TAbortus.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 17).toString());
            THemolitik.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 18).toString());
            cmbTransfusi.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 19).toString());
            TKapan.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 20).toString());
            TReaksiTransfusi.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 21).toString());

            // Pemeriksaan & hasil lab
            Valid.SetTgl(tglPemeriksaan, tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 22).toString());
            Ttempat.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 23).toString());
            THasilCoombs.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 24).toString());
            cmbGolDarah.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 25).toString());
            cmbRhesus.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 26).toString());

            // Permintaan darah 1-6
            cmbJenisDarah1.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 27).toString());
            TJml1.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 28).toString());
            cmbSatuanJumlahDarah1.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 29).toString());

            cmbJenisDarah2.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 30).toString());
            TJml2.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 31).toString());
            cmbSatuanJumlahDarah2.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 32).toString());

            cmbJenisDarah3.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 33).toString());
            TJml3.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 34).toString());
            cmbSatuanJumlahDarah3.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 35).toString());

            cmbJenisDarah4.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 36).toString());
            TJml4.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 37).toString());
            cmbSatuanJumlahDarah4.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 38).toString());

            cmbJenisDarah5.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 39).toString());
            TJml5.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 40).toString());
            cmbSatuanJumlahDarah5.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 41).toString());

            cmbJenisDarah6.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 42).toString());
            TJml6.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 43).toString());
            cmbSatuanJumlahDarah6.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 44).toString());

            // Dokter & Petugas
            KdDokter.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 45).toString());
            NmDokter.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 46).toString());
            NIP.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 47).toString());
            NamaPetugas.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 48).toString());

            // Ruangan, status, update
            TRuangan.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 49).toString());
            cmbStatus.setSelectedItem(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 50).toString());
            TLabelDarah.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 51).toString());
            TNoPermintaan.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 0).toString());
            // Tanggal update bisa ditampilkan kalau perlu:
            // lblUpdate.setText(tbJadwal.getValueAt(tbJadwal.getSelectedRow(), 52).toString());
            
            // Ambil tgl_lahir + jenis kelamin dalam satu query
            try {
                ps = koneksi.prepareStatement(
                    "SELECT tgl_lahir, CASE jk " +
                    "   WHEN 'P' THEN 'Perempuan' " +
                    "   WHEN 'L' THEN 'Laki-laki' " +
                    "END as kelamin " +
                    "FROM pasien WHERE no_rkm_medis=?"
                );
                ps.setString(1, TNoRm.getText());
                rs = ps.executeQuery();
                if(rs.next()){
                    lblTglLahir.setText(rs.getString("tgl_lahir"));
                    lblKelamin.setText(rs.getString("kelamin"));
                }
            } catch(Exception e){
                System.out.println("Notifikasi getData (pasien): " + e);
            } finally {
                if (rs != null) {
                    try { rs.close(); } catch (Exception e) { }
                }
                if (ps != null) {
                    try { ps.close(); } catch (Exception e) { }
                }
            }

            // Ambil tgl_registrasi + jam_reg dari reg_periksa
            try {
                ps = koneksi.prepareStatement(
                    "SELECT tgl_registrasi, jam_reg FROM reg_periksa WHERE no_rawat=?"
                );
                ps.setString(1, TNoRw.getText());
                rs = ps.executeQuery();
                if(rs.next()){
                    TanggalRegistrasi.setText(
                        rs.getString("tgl_registrasi") + " " + rs.getString("jam_reg")
                    );
                }
            } catch(Exception e){
                System.out.println("Notifikasi getData (reg_periksa): " + e);
            } finally {
                if (rs != null) {
                    try { rs.close(); } catch (Exception e) { }
                }
                if (ps != null) {
                    try { ps.close(); } catch (Exception e) { }
                }
            }
        }
    }
    
    private void autoNomorPermintaan() { 
        bln_angka = "";
        bln_romawi = "";
        bln_angka = tglPermintaan.getSelectedItem().toString().substring(3,5);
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
        
        Valid.autoNomerSuratKhusus("select ifnull(MAX(CONVERT(LEFT(no_permintaan,3),signed)),0), MONTH(tanggal_permintaan) bln from permintaan_darah_pmi where "
                + "tanggal_permintaan like '%" + Valid.SetTgl(tglPermintaan.getSelectedItem() + "") + "%' ", "/RSPAR/SPDP" + "/" + bln_romawi + "/" + tglPermintaan.getSelectedItem().toString().substring(0,2) + "/" + tglPermintaan.getSelectedItem().toString().substring(6,10), 3, TNoPermintaan);
        bln_angka = Sequel.cariIsi("SELECT MONTH(tanggal_permintaan) bln FROM permintaan_darah_pmi WHERE tanggal_permintaan like '%" + Valid.SetTgl(tglPermintaan.getSelectedItem() + "").substring(0, 7) + "%'");
                
    }
    
    private void bukaDialogDiagnosa(JTextField targetField) {
        DlgCariPenyakit penyakit = new DlgCariPenyakit(null, false);
        penyakit.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (penyakit.getTable().getSelectedRow() != -1) {
                    targetField.setText(
                        penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 0).toString() +
                        " - " +
                        penyakit.getTable().getValueAt(penyakit.getTable().getSelectedRow(), 1).toString()
                    );
                }
                targetField.requestFocus();
            }
        });
        penyakit.isCek();
        penyakit.emptTeks();
        penyakit.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        penyakit.setLocationRelativeTo(internalFrame1);
        penyakit.setVisible(true);
    }
    
    private void isRawat() {
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            ps = koneksi.prepareStatement(
                "SELECT rp.no_rkm_medis, p.nm_pasien, " +
                "       CASE p.jk " +
                "            WHEN 'P' THEN 'Perempuan' " +
                "            WHEN 'L' THEN 'Laki-laki' " +
                "            ELSE '-' END AS jk, " +
                "       p.tgl_lahir, rp.tgl_registrasi, rp.jam_reg, " +
                "       pj.png_jawab AS jenis_bayar, " +
                "       CASE rp.status_lanjut " +
                "            WHEN 'Ralan' THEN pol.nm_poli " +
                "            WHEN 'Ranap' THEN CONCAT(b.nm_bangsal, ' - ', k.kd_kamar) " +
                "            ELSE '-' END AS ruangan, " +
                "       CASE rp.status_lanjut " +
                "            WHEN 'Ralan' THEN rp.kd_dokter " +
                "            WHEN 'Ranap' THEN dr.kd_dokter " +
                "            ELSE NULL END AS kd_dokter, " +
                "       CASE rp.status_lanjut " +
                "            WHEN 'Ralan' THEN dok.nm_dokter " +
                "            WHEN 'Ranap' THEN d.nm_dokter " +
                "            ELSE '-' END AS dpjp " +
                "FROM reg_periksa rp " +
                "INNER JOIN pasien p ON rp.no_rkm_medis = p.no_rkm_medis " +
                "LEFT JOIN penjab pj ON rp.kd_pj = pj.kd_pj " +
                "LEFT JOIN kamar_inap ki ON rp.no_rawat = ki.no_rawat " +
                "LEFT JOIN kamar k ON ki.kd_kamar = k.kd_kamar " +
                "LEFT JOIN bangsal b ON k.kd_bangsal = b.kd_bangsal " +
                "LEFT JOIN dpjp_ranap dr ON rp.no_rawat = dr.no_rawat " +
                "LEFT JOIN dokter d ON dr.kd_dokter = d.kd_dokter " +
                "LEFT JOIN poliklinik pol ON rp.kd_poli = pol.kd_poli " +
                "LEFT JOIN dokter dok ON rp.kd_dokter = dok.kd_dokter " + // dokter untuk Ralan
                "WHERE rp.no_rawat = ?"
            );

            ps.setString(1, TNoRw.getText());
            rs = ps.executeQuery();

            if (rs.next()) {
                TNoRm.setText(rs.getString("no_rkm_medis"));
                DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                Tpasien.setText(rs.getString("nm_pasien"));
                lblKelamin.setText(rs.getString("jk"));
                lblTglLahir.setText(rs.getString("tgl_lahir"));
                lblJenisBayar.setText(rs.getString("jenis_bayar"));
                TRuangan.setText(rs.getString("ruangan")); 
                KdDokter.setText(rs.getString("kd_dokter"));
                NmDokter.setText(rs.getString("dpjp"));
                TanggalRegistrasi.setText(rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg"));
            }

        } catch (Exception e) {
            System.out.println("Notif : " + e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.out.println("Notif (close) : " + e);
            }
        }
    }
    
    public void setNoRm(String norwt,Date tgl2) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari2.setDate(tgl2);
        isRawat();
        autoNomorPermintaan();
        ChkInput.setSelected(true);
        isForm();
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
    
    public void isCek() {
        BtnSimpan.setEnabled(akses.getpermintaan_darah_pmi());
        BtnHapus.setEnabled(akses.getpermintaan_darah_pmi());
        BtnEdit.setEnabled(akses.getpermintaan_darah_pmi());
        BtnPrint.setEnabled(akses.getpermintaan_darah_pmi()); 
        if(akses.getjml2()>=1){
            NIP.setEditable(false);
            btnPetugas.setEnabled(false);
            NIP.setText(akses.getkode());
            NamaPetugas.setText(petugas.tampil3(NIP.getText()));
            if(NIP.getText().equals("")){
                NamaPetugas.setText("");
                JOptionPane.showMessageDialog(null,"User login bukan petugas...!!");
            }
        }    

        if(TANGGALMUNDUR.equals("no")){
            if(!akses.getkode().equals("Admin Utama")){
                tglPermintaan.setEditable(false);
                tglPermintaan.setEnabled(false);
                ChkJln.setEnabled(false);
                CmbJam.setEnabled(false);
                CmbMenit.setEnabled(false);
                CmbDetik.setEnabled(false);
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
                if(ChkJln.isSelected()==true){
                    nilai_jam = now.getHours();
                    nilai_menit = now.getMinutes();
                    nilai_detik = now.getSeconds();
                }else if(ChkJln.isSelected()==false){
                    nilai_jam =CmbJam.getSelectedIndex();
                    nilai_menit =CmbMenit.getSelectedIndex();
                    nilai_detik =CmbDetik.getSelectedIndex();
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
                CmbJam.setSelectedItem(jam);
                CmbMenit.setSelectedItem(menit);
                CmbDetik.setSelectedItem(detik);
            }
        };
        // Timer
        new Timer(1000, taskPerformer).start();
    }
}

