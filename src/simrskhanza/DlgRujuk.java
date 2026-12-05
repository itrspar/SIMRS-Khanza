/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/*
 * DlgRujuk.java
 *
 * Created on 31 Mei 10, 20:19:56
 */

package simrskhanza;

import bridging.BPJSCekReferensiFaskes;
import kepegawaian.DlgCariDokter;
import kepegawaian.DlgCariPetugas;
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
import java.util.Calendar;
import java.util.Date;
import javax.swing.Timer;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import laporan.DlgCariPenyakit;
import rekammedis.RMCariKeluhan;
import rekammedis.RMCariPemeriksaan;
import rekammedis.RMCariHasilRadiologi;
import rekammedis.RMCariHasilLaborat;
import rekammedis.RMCariTindakan;
import rekammedis.RMCariJumlahObat;
import rekammedis.RMRiwayatPerawatan;
import simrskhanza.DlgCariCaraBayar;
import bridging.BPJSCekReferensiSpesialistikRujukan;
import bridging.BPJSCekReferensiSaranaRujukan;
import bridging.BPJSCekReferensiFaskes;


/**
 *
 * @author perpustakaan
 */
public final class DlgRujuk extends javax.swing.JDialog {
    private Timer timerJam;
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private String diagnosa="",diagnosa2="",tgl="",sql="", bln_angka="", bln_romawi="";
    private PreparedStatement psobat,ps;
    private ResultSet rs;
    private DlgCariDokter dokter;
    private DlgCariPetugas petugas;
    private RMCariKeluhan carikeluhan=new RMCariKeluhan(null,false);
    private RMCariPemeriksaan caripemeriksaan=new RMCariPemeriksaan(null,false);
    private RMCariHasilRadiologi cariradiologi=new RMCariHasilRadiologi(null,false);
    private RMCariHasilLaborat carilaborat=new RMCariHasilLaborat(null,false);
    private RMCariTindakan caritindakan=new RMCariTindakan(null,false);
    private RMCariJumlahObat cariobat=new RMCariJumlahObat(null,false); 
    public  DlgCariCaraBayar penjab=new DlgCariCaraBayar(null,false);
    private BPJSCekReferensiFaskes faskes=new BPJSCekReferensiFaskes(null,false);
    private BPJSCekReferensiSpesialistikRujukan poli=new BPJSCekReferensiSpesialistikRujukan(null,false);
    private BPJSCekReferensiSaranaRujukan sarana = new BPJSCekReferensiSaranaRujukan(null, false);
    private int i=0,pilihan=1;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public DlgRujuk(java.awt.Frame parent, boolean modal) {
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
        this.setLocation(8,1);
        setSize(628,674);
        WindowRujukan.setSize(703,233);

        Object[] row={
            "No.Rujuk","No.Rawat","No.R.M.","Nama Pasien","Tgl.Rujuk","Jam Rujuk","Tempat Rujuk","Jenis Bayar","Alasan Rujuk","Kategori Rujuk","Keterangan","Transportasi","Keterangan Transportasi",
            "Diagnosa Utama","Diagnosa Sekunder 1","Diagnosa Sekunder 2","Diagnosa Sekunder 3","Diagnosa Sekunder 4","Suhu","Tensi","BB","TB","RR","Nadi","SpO2","GCS","Kesadaran",
            "Alergi","Status Nyeri","Keluhan Utama","Pemeriksaan Fisik","Jalannya Penyakit","Hasil Radiologi","Hasil Lab","Hasil EKG","Tindakan/Operasi","Obat-obatan","Peralatan",
            "Kondisi/Terapi/Tindakan Selama Rujuk","Nama Pendamping","Alamat Pendamping","No.Telp Pendamping","Nama Petugas RS Rujukan","Ruang/Poli","Keterangan Konfirmasi",
            "Kode Dokter","Dokter Perujuk","Kode Petugas","Petugas Perujuk","No SEP Rujukan"
        };
        tabMode=new DefaultTableModel(null,row){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){return false;}
        };
        tbObat.setModel(tabMode);

        //tbObat.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbObat.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < row.length; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if (i == 0 || i == 1 || i == 2) {
                column.setPreferredWidth(90); // No.Rujuk, No.Rawat, No.R.M.
            } else if (i == 3) {
                column.setPreferredWidth(160); // Nama Pasien
            } else if (i == 4) {
                column.setPreferredWidth(100); // Tgl.Rujuk
            } else if (i == 5) {
                column.setPreferredWidth(80); // Jam Rujuk
            } else if (i == 6 || i == 7 || i == 8 || i == 9) {
                column.setPreferredWidth(130); // Tempat Rujuk, Jenis Bayar, Alasan, Kategori
            } else if (i == 10) {
                column.setPreferredWidth(150); // Keterangan
            } else if (i == 11) {
                column.setPreferredWidth(120); // Transportasi
            } else if (i == 12) {
                column.setPreferredWidth(150); // Keterangan Transportasi
            } else if (i >= 13 && i <= 17) {
                column.setPreferredWidth(160); // Diagnosa Utama & Sekunder
            } else if (i >= 18 && i <= 24) {
                column.setPreferredWidth(60); // Suhu, Tensi, BB, TB, RR, Nadi, SpO2
            } else if (i == 25) {
                column.setPreferredWidth(70); // GCS
            } else if (i == 26) {
                column.setPreferredWidth(100); // Kesadaran
            } else if (i == 27 || i == 28) {
                column.setPreferredWidth(100); // Alergi, Status Nyeri
            } else if (i == 29 || i == 30 || i == 31) {
                column.setPreferredWidth(180); // Keluhan Utama, Pemeriksaan, Jalannya Penyakit
            } else if (i == 32 || i == 33 || i == 34) {
                column.setPreferredWidth(150); // Radiologi, Lab, EKG
            } else if (i == 35 || i == 36 || i == 37) {
                column.setPreferredWidth(150); // Tindakan, Obat, Peralatan
            } else if (i == 38) {
                column.setPreferredWidth(200); // Kondisi selama rujuk
            } else if (i == 39) {
                column.setPreferredWidth(140); // Nama Pendamping
            } else if (i == 40) {
                column.setPreferredWidth(180); // Alamat Pendamping
            } else if (i == 41) {
                column.setPreferredWidth(120); // Telp Pendamping
            } else if (i == 42) {
                column.setPreferredWidth(160); // Nama Petugas RS Rujukan
            } else if (i == 43) {
                column.setPreferredWidth(120); // Ruang/Poli
            } else if (i == 44) {
                column.setPreferredWidth(140); // Keterangan Konfirmasi
            } else if (i == 45 || i == 47) {
                column.setPreferredWidth(80); // Kode Dokter / Petugas
            } else if (i == 46 || i == 48 || i == 49) {
                column.setPreferredWidth(150); // Dokter / Petugas Perujuk / No. SEP Rujukan
            } else {
                column.setPreferredWidth(100); // Default
            }
        }

        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRj.setDocument(new batasInput((byte)29).getKata(TNoRj));        
        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        TDiagnosaUtama.setDocument(new batasInput((int)5000).getKata(TDiagnosaUtama));
        JenisBayar.setDocument(new batasInput((int)5000).getKata(JenisBayar));
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));
        KdDok.setDocument(new batasInput((byte)20).getKata(KdDok));
        
        jam();
        
        penjab.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                    if(penjab.getTable().getSelectedRow()!= -1){                        
                        JenisBayar.setText(penjab.getTable().getValueAt(penjab.getTable().getSelectedRow(),2).toString());
                        JenisBayar.requestFocus();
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
        
        carikeluhan.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(carikeluhan.getTable().getSelectedRow()!= -1){
                    KeluhanUtama.append(carikeluhan.getTable().getValueAt(carikeluhan.getTable().getSelectedRow(),2).toString()+", ");
                    KeluhanUtama.requestFocus();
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
        
        caripemeriksaan.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(caripemeriksaan.getTable().getSelectedRow()!= -1){
                    PemeriksaanFisik.append(caripemeriksaan.getTable().getValueAt(caripemeriksaan.getTable().getSelectedRow(),2).toString()+", ");
                    PemeriksaanFisik.requestFocus();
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
        
        cariradiologi.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(cariradiologi.getTable().getSelectedRow()!= -1){
                    PemeriksaanRad.append(cariradiologi.getTable().getValueAt(cariradiologi.getTable().getSelectedRow(),2).toString()+", ");
                    PemeriksaanRad.requestFocus();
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
        
        caritindakan.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(caritindakan.getTable().getSelectedRow()!= -1){
                    TindakanSelamaDiRS.append(caritindakan.getTable().getValueAt(caritindakan.getTable().getSelectedRow(),2).toString()+", ");
                    TindakanSelamaDiRS.requestFocus();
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
        
        cariobat.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    if(cariobat.getTable().getSelectedRow()!= -1){
                        ObatSelamaDiRS.append(cariobat.getTable().getValueAt(cariobat.getTable().getSelectedRow(),3).toString()+", ");
                        ObatSelamaDiRS.requestFocus();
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
                        ObatSelamaDiRS.append(cariobat.getTable().getValueAt(i,3).toString()+", ");
                    }
                }
                ObatSelamaDiRS.requestFocus();
            }
        });
        
        faskes.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}
            @Override
            public void windowClosing(WindowEvent e) {}
            @Override
            public void windowClosed(WindowEvent e) {
                if(faskes.getTable().getSelectedRow()!= -1){  
                    if(pilihan==1){
                        KdPpkRujukan1.setText(faskes.getTable().getValueAt(faskes.getTable().getSelectedRow(),1).toString());
                        NmPpkRujukan1.setText(faskes.getTable().getValueAt(faskes.getTable().getSelectedRow(),2).toString());
                        KdPpkRujukan1.requestFocus();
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
        
        faskes.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.VK_SPACE){
                    faskes.dispose();
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });  
        
        poli.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}

            @Override
            public void windowClosing(WindowEvent e) {}

            @Override
            public void windowClosed(WindowEvent e) {
                int row = poli.getTable().getSelectedRow();
                if (row != -1) {
                    KdPoli.setText(poli.getTable().getValueAt(row, 1).toString());
                    NmPoli.setText(poli.getTable().getValueAt(row, 2).toString());
                    KdPoli.requestFocus();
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

        poli.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    poli.dispose();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
        sarana.addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {}

            @Override
            public void windowClosing(WindowEvent e) {}

            @Override
            public void windowClosed(WindowEvent e) {
                int row = sarana.getTable().getSelectedRow();
                if (row != -1) {
                    KdSarana.setText(sarana.getTable().getValueAt(row, 1).toString());
                    NmSarana.setText(sarana.getTable().getValueAt(row, 2).toString());
                    KdSarana.requestFocus();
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

        sarana.getTable().addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    sarana.dispose();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {}
        });
        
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
        MnSuratRujukan = new javax.swing.JMenuItem();
        MnCetakSEP = new javax.swing.JMenuItem();
        WindowRujukan = new javax.swing.JDialog();
        internalFrame6 = new widget.InternalFrame();
        jLabel60 = new widget.Label();
        TanggalRujukKeluar = new widget.Tanggal();
        jLabel15 = new widget.Label();
        KdPpkRujukan1 = new widget.TextBox();
        NmPpkRujukan1 = new widget.TextBox();
        btnPPKRujukan1 = new widget.Button();
        BtnSarana = new widget.Button();
        BtnSpesialis = new widget.Button();
        BtnCloseIn5 = new widget.Button();
        jLabel61 = new widget.Label();
        KdPoli = new widget.TextBox();
        NmPoli = new widget.TextBox();
        BtnCopy = new widget.Button();
        jLabel62 = new widget.Label();
        jLabel63 = new widget.Label();
        KdSarana = new widget.TextBox();
        NmSarana = new widget.TextBox();
        BtnClean = new widget.Button();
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
        scrollInput = new widget.ScrollPane();
        FormInput = new widget.PanelBiasa();
        jLabel3 = new widget.Label();
        TNoRj = new widget.TextBox();
        jLabel8 = new widget.Label();
        TTmpRujuk = new widget.TextBox();
        jLabel4 = new widget.Label();
        TNoRw = new widget.TextBox();
        TDiagnosaUtama = new widget.TextBox();
        jLabel9 = new widget.Label();
        TPasien = new widget.TextBox();
        DTPRujuk = new widget.Tanggal();
        jLabel12 = new widget.Label();
        TNoRM = new widget.TextBox();
        jLabel5 = new widget.Label();
        KdDok = new widget.TextBox();
        btnDokter = new widget.Button();
        TDokter = new widget.TextBox();
        jLabel13 = new widget.Label();
        jLabel14 = new widget.Label();
        JenisBayar = new widget.TextBox();
        jLabel11 = new widget.Label();
        CmbJam = new widget.ComboBox();
        CmbMenit = new widget.ComboBox();
        Transportasi = new widget.ComboBox();
        ChkJln = new widget.CekBox();
        CmbDetik = new widget.ComboBox();
        ktrujuk = new widget.ComboBox();
        btnDiagnosa = new widget.Button();
        jLabel10 = new widget.Label();
        scrollPane2 = new widget.ScrollPane();
        KeluhanUtama = new widget.TextArea();
        jLabel16 = new widget.Label();
        scrollPane3 = new widget.ScrollPane();
        PemeriksaanFisik = new widget.TextArea();
        BtnDokter1 = new widget.Button();
        BtnDokter5 = new widget.Button();
        jLabel17 = new widget.Label();
        scrollPane6 = new widget.ScrollPane();
        JalannyaPenyakit = new widget.TextArea();
        BtnDokter6 = new widget.Button();
        jLabel18 = new widget.Label();
        scrollPane4 = new widget.ScrollPane();
        PemeriksaanRad = new widget.TextArea();
        jLabel20 = new widget.Label();
        scrollPane5 = new widget.ScrollPane();
        HasilLaborat = new widget.TextArea();
        BtnDokter2 = new widget.Button();
        BtnDokter3 = new widget.Button();
        jLabel22 = new widget.Label();
        BtnDokter16 = new widget.Button();
        scrollPane7 = new widget.ScrollPane();
        TindakanSelamaDiRS = new widget.TextArea();
        BtnDokter20 = new widget.Button();
        scrollPane12 = new widget.ScrollPane();
        ObatSelamaDiRS = new widget.TextArea();
        jLabel23 = new widget.Label();
        jLabel24 = new widget.Label();
        jLabel25 = new widget.Label();
        jLabel26 = new widget.Label();
        jLabel27 = new widget.Label();
        jLabel28 = new widget.Label();
        jLabel29 = new widget.Label();
        jLabel30 = new widget.Label();
        TSuhu = new widget.TextBox();
        TTensi = new widget.TextBox();
        TTinggi = new widget.TextBox();
        TRespirasi = new widget.TextBox();
        TBerat = new widget.TextBox();
        TNadi = new widget.TextBox();
        TGCS = new widget.TextBox();
        jLabel31 = new widget.Label();
        cmbKesadaran = new widget.ComboBox();
        jLabel54 = new widget.Label();
        SpO2 = new widget.TextBox();
        jLabel32 = new widget.Label();
        Alasan = new widget.ComboBox();
        jLabel33 = new widget.Label();
        NIP = new widget.TextBox();
        NamaPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        KetAlasan = new widget.TextBox();
        KetTransportasi = new widget.TextBox();
        jLabel35 = new widget.Label();
        jLabel36 = new widget.Label();
        jLabel37 = new widget.Label();
        TDiagnosaS1 = new widget.TextBox();
        btnDiagnosaSekunder1 = new widget.Button();
        jLabel39 = new widget.Label();
        TDiagnosaS3 = new widget.TextBox();
        btnDiagnosaSekunder3 = new widget.Button();
        jLabel40 = new widget.Label();
        jLabel41 = new widget.Label();
        TDiagnosaS2 = new widget.TextBox();
        btnDiagnosaSekunder2 = new widget.Button();
        jLabel42 = new widget.Label();
        TDiagnosaS4 = new widget.TextBox();
        btnDiagnosaSekunder4 = new widget.Button();
        jLabel43 = new widget.Label();
        scrollPane13 = new widget.ScrollPane();
        HasilEKG = new widget.TextArea();
        jLabel44 = new widget.Label();
        jLabel45 = new widget.Label();
        Alergi = new widget.TextBox();
        jLabel34 = new widget.Label();
        PetugasRSTujuan = new widget.TextBox();
        RuangRSRujukan = new widget.TextBox();
        jLabel47 = new widget.Label();
        jLabel48 = new widget.Label();
        scrollPane14 = new widget.ScrollPane();
        KetRSRujukan = new widget.TextArea();
        jLabel46 = new widget.Label();
        NamaPJ = new widget.TextBox();
        jLabel51 = new widget.Label();
        AlamatPj = new widget.TextBox();
        NoTelp = new widget.TextBox();
        jLabel53 = new widget.Label();
        jLabel56 = new widget.Label();
        jLabel57 = new widget.Label();
        scrollPane15 = new widget.ScrollPane();
        PeralatanTerpasang = new widget.TextArea();
        jLabel49 = new widget.Label();
        ambildata = new javax.swing.JCheckBox();
        jLabel38 = new widget.Label();
        Nyeri = new widget.TextBox();
        scrollPane16 = new widget.ScrollPane();
        CatatanPerjalanan = new widget.TextArea();
        jLabel50 = new widget.Label();
        jLabel52 = new widget.Label();
        ambildata1 = new javax.swing.JCheckBox();
        btnPenjab = new widget.Button();
        NoSEP = new widget.TextBox();
        jLabel55 = new widget.Label();
        jLabel58 = new widget.Label();
        ambildata2 = new javax.swing.JCheckBox();
        jLabel59 = new widget.Label();
        button1 = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnSuratRujukan.setBackground(new java.awt.Color(255, 255, 254));
        MnSuratRujukan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnSuratRujukan.setForeground(new java.awt.Color(50, 50, 50));
        MnSuratRujukan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnSuratRujukan.setText("Surat Rujukan");
        MnSuratRujukan.setName("MnSuratRujukan"); // NOI18N
        MnSuratRujukan.setPreferredSize(new java.awt.Dimension(250, 26));
        MnSuratRujukan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnSuratRujukanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnSuratRujukan);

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

        WindowRujukan.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        WindowRujukan.setName("WindowRujukan"); // NOI18N
        WindowRujukan.setUndecorated(true);
        WindowRujukan.setResizable(false);

        internalFrame6.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Cek Jadwal Poli dan Fasilitas Faskes Rujukan Keluar VClaim ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame6.setName("internalFrame6"); // NOI18N
        internalFrame6.setLayout(null);

        jLabel60.setText("Sumber Data Online BPJS Kesehatan");
        jLabel60.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        jLabel60.setName("jLabel60"); // NOI18N
        internalFrame6.add(jLabel60);
        jLabel60.setBounds(250, 30, 400, 23);

        TanggalRujukKeluar.setForeground(new java.awt.Color(50, 70, 50));
        TanggalRujukKeluar.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "21-02-2026" }));
        TanggalRujukKeluar.setDisplayFormat("dd-MM-yyyy");
        TanggalRujukKeluar.setName("TanggalRujukKeluar"); // NOI18N
        TanggalRujukKeluar.setOpaque(false);
        TanggalRujukKeluar.setPreferredSize(new java.awt.Dimension(95, 23));
        internalFrame6.add(TanggalRujukKeluar);
        TanggalRujukKeluar.setBounds(130, 30, 90, 23);

        jLabel15.setText("PPK Rujukan :");
        jLabel15.setName("jLabel15"); // NOI18N
        internalFrame6.add(jLabel15);
        jLabel15.setBounds(20, 60, 102, 23);

        KdPpkRujukan1.setEditable(false);
        KdPpkRujukan1.setBackground(new java.awt.Color(245, 250, 240));
        KdPpkRujukan1.setHighlighter(null);
        KdPpkRujukan1.setName("KdPpkRujukan1"); // NOI18N
        internalFrame6.add(KdPpkRujukan1);
        KdPpkRujukan1.setBounds(130, 60, 75, 23);

        NmPpkRujukan1.setEditable(false);
        NmPpkRujukan1.setBackground(new java.awt.Color(245, 250, 240));
        NmPpkRujukan1.setHighlighter(null);
        NmPpkRujukan1.setName("NmPpkRujukan1"); // NOI18N
        internalFrame6.add(NmPpkRujukan1);
        NmPpkRujukan1.setBounds(210, 60, 200, 23);

        btnPPKRujukan1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPPKRujukan1.setMnemonic('X');
        btnPPKRujukan1.setToolTipText("Alt+X");
        btnPPKRujukan1.setName("btnPPKRujukan1"); // NOI18N
        btnPPKRujukan1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPPKRujukan1ActionPerformed(evt);
            }
        });
        btnPPKRujukan1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnPPKRujukan1KeyPressed(evt);
            }
        });
        internalFrame6.add(btnPPKRujukan1);
        btnPPKRujukan1.setBounds(410, 60, 28, 23);

        BtnSarana.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/hospital_6743577.png"))); // NOI18N
        BtnSarana.setText("Cek Sarana Rujukan Online");
        BtnSarana.setName("BtnSarana"); // NOI18N
        BtnSarana.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSaranaActionPerformed(evt);
            }
        });
        internalFrame6.add(BtnSarana);
        BtnSarana.setBounds(450, 90, 190, 24);

        BtnSpesialis.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/doctor_921059.png"))); // NOI18N
        BtnSpesialis.setText("Cek Spesialistik Rujukan Online");
        BtnSpesialis.setName("BtnSpesialis"); // NOI18N
        BtnSpesialis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSpesialisActionPerformed(evt);
            }
        });
        internalFrame6.add(BtnSpesialis);
        BtnSpesialis.setBounds(450, 60, 210, 24);

        BtnCloseIn5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/cross.png"))); // NOI18N
        BtnCloseIn5.setMnemonic('U');
        BtnCloseIn5.setText("Tutup");
        BtnCloseIn5.setToolTipText("Alt+U");
        BtnCloseIn5.setName("BtnCloseIn5"); // NOI18N
        BtnCloseIn5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCloseIn5ActionPerformed(evt);
            }
        });
        internalFrame6.add(BtnCloseIn5);
        BtnCloseIn5.setBounds(600, 160, 80, 30);

        jLabel61.setText("Poli yang dipilih :");
        jLabel61.setName("jLabel61"); // NOI18N
        internalFrame6.add(jLabel61);
        jLabel61.setBounds(20, 90, 102, 23);

        KdPoli.setEditable(false);
        KdPoli.setBackground(new java.awt.Color(245, 250, 240));
        KdPoli.setHighlighter(null);
        KdPoli.setName("KdPoli"); // NOI18N
        internalFrame6.add(KdPoli);
        KdPoli.setBounds(130, 90, 75, 23);

        NmPoli.setEditable(false);
        NmPoli.setBackground(new java.awt.Color(245, 250, 240));
        NmPoli.setHighlighter(null);
        NmPoli.setName("NmPoli"); // NOI18N
        internalFrame6.add(NmPoli);
        NmPoli.setBounds(210, 90, 200, 23);

        BtnCopy.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/8725882_file_copy_alt_icon.png"))); // NOI18N
        BtnCopy.setMnemonic('U');
        BtnCopy.setText("Copy Data");
        BtnCopy.setToolTipText("");
        BtnCopy.setName("BtnCopy"); // NOI18N
        BtnCopy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCopyActionPerformed(evt);
            }
        });
        internalFrame6.add(BtnCopy);
        BtnCopy.setBounds(20, 160, 120, 30);

        jLabel62.setText("Tanggal Rujukan :");
        jLabel62.setName("jLabel62"); // NOI18N
        internalFrame6.add(jLabel62);
        jLabel62.setBounds(10, 30, 110, 23);

        jLabel63.setText("Sarana yang dipilih :");
        jLabel63.setName("jLabel63"); // NOI18N
        internalFrame6.add(jLabel63);
        jLabel63.setBounds(2, 120, 120, 23);

        KdSarana.setEditable(false);
        KdSarana.setBackground(new java.awt.Color(245, 250, 240));
        KdSarana.setHighlighter(null);
        KdSarana.setName("KdSarana"); // NOI18N
        internalFrame6.add(KdSarana);
        KdSarana.setBounds(130, 120, 75, 23);

        NmSarana.setEditable(false);
        NmSarana.setBackground(new java.awt.Color(245, 250, 240));
        NmSarana.setHighlighter(null);
        NmSarana.setName("NmSarana"); // NOI18N
        internalFrame6.add(NmSarana);
        NmSarana.setBounds(210, 120, 200, 23);

        BtnClean.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png"))); // NOI18N
        BtnClean.setMnemonic('B');
        BtnClean.setText("Baru");
        BtnClean.setToolTipText("Alt+B");
        BtnClean.setName("BtnClean"); // NOI18N
        BtnClean.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnClean.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCleanActionPerformed(evt);
            }
        });
        internalFrame6.add(BtnClean);
        BtnClean.setBounds(460, 160, 100, 30);

        WindowRujukan.getContentPane().add(internalFrame6, java.awt.BorderLayout.CENTER);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Data Rujukan Keluar ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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

        jLabel19.setText("Tgl.Rujuk :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(67, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setForeground(new java.awt.Color(50, 70, 50));
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "21-02-2026" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "21-02-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(200, 23));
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
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 280));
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

        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 1234));
        FormInput.setLayout(null);

        jLabel3.setText("No.Rujuk :");
        jLabel3.setName("jLabel3"); // NOI18N
        FormInput.add(jLabel3);
        jLabel3.setBounds(10, 40, 72, 23);

        TNoRj.setHighlighter(null);
        TNoRj.setName("TNoRj"); // NOI18N
        TNoRj.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRjKeyPressed(evt);
            }
        });
        FormInput.add(TNoRj);
        TNoRj.setBounds(90, 40, 290, 23);

        jLabel8.setText("Tanggal :");
        jLabel8.setName("jLabel8"); // NOI18N
        FormInput.add(jLabel8);
        jLabel8.setBounds(390, 40, 60, 23);

        TTmpRujuk.setHighlighter(null);
        TTmpRujuk.setName("TTmpRujuk"); // NOI18N
        TTmpRujuk.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TTmpRujukKeyPressed(evt);
            }
        });
        FormInput.add(TTmpRujuk);
        TTmpRujuk.setBounds(150, 100, 390, 23);

        jLabel4.setText("No.Rawat :");
        jLabel4.setName("jLabel4"); // NOI18N
        FormInput.add(jLabel4);
        jLabel4.setBounds(10, 10, 72, 23);

        TNoRw.setHighlighter(null);
        TNoRw.setName("TNoRw"); // NOI18N
        TNoRw.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNoRwKeyPressed(evt);
            }
        });
        FormInput.add(TNoRw);
        TNoRw.setBounds(90, 10, 141, 23);

        TDiagnosaUtama.setHighlighter(null);
        TDiagnosaUtama.setName("TDiagnosaUtama"); // NOI18N
        TDiagnosaUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaUtamaKeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaUtama);
        TDiagnosaUtama.setBounds(150, 190, 560, 23);

        jLabel9.setText("Diagnosa Utama :");
        jLabel9.setName("jLabel9"); // NOI18N
        FormInput.add(jLabel9);
        jLabel9.setBounds(10, 190, 120, 23);

        TPasien.setEditable(false);
        TPasien.setHighlighter(null);
        TPasien.setName("TPasien"); // NOI18N
        TPasien.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TPasienKeyPressed(evt);
            }
        });
        FormInput.add(TPasien);
        TPasien.setBounds(370, 10, 340, 23);

        DTPRujuk.setForeground(new java.awt.Color(50, 70, 50));
        DTPRujuk.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "21-02-2026" }));
        DTPRujuk.setDisplayFormat("dd-MM-yyyy");
        DTPRujuk.setName("DTPRujuk"); // NOI18N
        DTPRujuk.setOpaque(false);
        DTPRujuk.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPRujukItemStateChanged(evt);
            }
        });
        DTPRujuk.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPRujukKeyPressed(evt);
            }
        });
        FormInput.add(DTPRujuk);
        DTPRujuk.setBounds(460, 40, 100, 23);

        jLabel12.setText("Rujuk Ke :");
        jLabel12.setName("jLabel12"); // NOI18N
        FormInput.add(jLabel12);
        jLabel12.setBounds(70, 100, 60, 23);

        TNoRM.setEditable(false);
        TNoRM.setHighlighter(null);
        TNoRM.setName("TNoRM"); // NOI18N
        FormInput.add(TNoRM);
        TNoRM.setBounds(240, 10, 120, 23);

        jLabel5.setText("Dokter DPJP :");
        jLabel5.setName("jLabel5"); // NOI18N
        FormInput.add(jLabel5);
        jLabel5.setBounds(10, 70, 72, 23);

        KdDok.setEditable(false);
        KdDok.setHighlighter(null);
        KdDok.setName("KdDok"); // NOI18N
        KdDok.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KdDokKeyPressed(evt);
            }
        });
        FormInput.add(KdDok);
        KdDok.setBounds(90, 70, 100, 23);

        btnDokter.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnDokter.setMnemonic('2');
        btnDokter.setToolTipText("Alt+2");
        btnDokter.setName("btnDokter"); // NOI18N
        btnDokter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDokterActionPerformed(evt);
            }
        });
        FormInput.add(btnDokter);
        btnDokter.setBounds(380, 70, 28, 23);

        TDokter.setEditable(false);
        TDokter.setHighlighter(null);
        TDokter.setName("TDokter"); // NOI18N
        FormInput.add(TDokter);
        TDokter.setBounds(200, 70, 180, 23);

        jLabel13.setText(" Kategori Rujuk :");
        jLabel13.setName("jLabel13"); // NOI18N
        FormInput.add(jLabel13);
        jLabel13.setBounds(440, 130, 90, 23);

        jLabel14.setText(" Transportasi :");
        jLabel14.setName("jLabel14"); // NOI18N
        FormInput.add(jLabel14);
        jLabel14.setBounds(40, 160, 90, 23);

        JenisBayar.setHighlighter(null);
        JenisBayar.setName("JenisBayar"); // NOI18N
        JenisBayar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JenisBayarKeyPressed(evt);
            }
        });
        FormInput.add(JenisBayar);
        JenisBayar.setBounds(700, 100, 390, 23);

        jLabel11.setText("Jam :");
        jLabel11.setName("jLabel11"); // NOI18N
        FormInput.add(jLabel11);
        jLabel11.setBounds(570, 40, 40, 23);

        CmbJam.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        CmbJam.setName("CmbJam"); // NOI18N
        CmbJam.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbJamKeyPressed(evt);
            }
        });
        FormInput.add(CmbJam);
        CmbJam.setBounds(620, 40, 62, 23);

        CmbMenit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        CmbMenit.setName("CmbMenit"); // NOI18N
        CmbMenit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbMenitKeyPressed(evt);
            }
        });
        FormInput.add(CmbMenit);
        CmbMenit.setBounds(680, 40, 62, 23);

        Transportasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Ambulance RS", "Ambulance Luar", "Kendaraan Pribadi" }));
        Transportasi.setSelectedIndex(1);
        Transportasi.setName("Transportasi"); // NOI18N
        Transportasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TransportasiKeyPressed(evt);
            }
        });
        FormInput.add(Transportasi);
        Transportasi.setBounds(150, 160, 200, 23);

        ChkJln.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(195, 215, 195)));
        ChkJln.setSelected(true);
        ChkJln.setBorderPainted(true);
        ChkJln.setBorderPaintedFlat(true);
        ChkJln.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        ChkJln.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ChkJln.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        ChkJln.setName("ChkJln"); // NOI18N
        FormInput.add(ChkJln);
        ChkJln.setBounds(800, 40, 23, 23);

        CmbDetik.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        CmbDetik.setName("CmbDetik"); // NOI18N
        CmbDetik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CmbDetikKeyPressed(evt);
            }
        });
        FormInput.add(CmbDetik);
        CmbDetik.setBounds(740, 40, 62, 23);

        ktrujuk.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Bedah", "Non Bedah", "Kebidanan", "Anak" }));
        ktrujuk.setSelectedIndex(2);
        ktrujuk.setName("ktrujuk"); // NOI18N
        ktrujuk.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ktrujukKeyPressed(evt);
            }
        });
        FormInput.add(ktrujuk);
        ktrujuk.setBounds(540, 130, 170, 23);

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
        btnDiagnosa.setBounds(720, 190, 28, 23);

        jLabel10.setText("Pemeriksaan TTV :");
        jLabel10.setName("jLabel10"); // NOI18N
        FormInput.add(jLabel10);
        jLabel10.setBounds(0, 280, 220, 23);

        scrollPane2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane2.setName("scrollPane2"); // NOI18N

        KeluhanUtama.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        KeluhanUtama.setColumns(20);
        KeluhanUtama.setRows(5);
        KeluhanUtama.setName("KeluhanUtama"); // NOI18N
        KeluhanUtama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeluhanUtamaKeyPressed(evt);
            }
        });
        scrollPane2.setViewportView(KeluhanUtama);

        FormInput.add(scrollPane2);
        scrollPane2.setBounds(230, 400, 561, 50);

        jLabel16.setText("Pemeriksaan Fisik :");
        jLabel16.setName("jLabel16"); // NOI18N
        FormInput.add(jLabel16);
        jLabel16.setBounds(0, 460, 220, 23);

        scrollPane3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane3.setName("scrollPane3"); // NOI18N

        PemeriksaanFisik.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        PemeriksaanFisik.setColumns(20);
        PemeriksaanFisik.setRows(5);
        PemeriksaanFisik.setName("PemeriksaanFisik"); // NOI18N
        PemeriksaanFisik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PemeriksaanFisikKeyPressed(evt);
            }
        });
        scrollPane3.setViewportView(PemeriksaanFisik);

        FormInput.add(scrollPane3);
        scrollPane3.setBounds(230, 460, 561, 50);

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
        BtnDokter1.setBounds(190, 430, 28, 23);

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
        BtnDokter5.setBounds(190, 490, 28, 23);

        jLabel17.setText("Jalannya Penyakit Selama Perawatan :");
        jLabel17.setName("jLabel17"); // NOI18N
        FormInput.add(jLabel17);
        jLabel17.setBounds(0, 520, 220, 23);

        scrollPane6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane6.setName("scrollPane6"); // NOI18N

        JalannyaPenyakit.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        JalannyaPenyakit.setColumns(20);
        JalannyaPenyakit.setRows(5);
        JalannyaPenyakit.setName("JalannyaPenyakit"); // NOI18N
        JalannyaPenyakit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                JalannyaPenyakitKeyPressed(evt);
            }
        });
        scrollPane6.setViewportView(JalannyaPenyakit);

        FormInput.add(scrollPane6);
        scrollPane6.setBounds(230, 520, 561, 50);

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
        BtnDokter6.setBounds(190, 540, 28, 23);

        jLabel18.setText("Pemeriksaan Penunjang Rad Terpenting :");
        jLabel18.setName("jLabel18"); // NOI18N
        FormInput.add(jLabel18);
        jLabel18.setBounds(0, 580, 220, 23);

        scrollPane4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane4.setName("scrollPane4"); // NOI18N

        PemeriksaanRad.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        PemeriksaanRad.setColumns(20);
        PemeriksaanRad.setRows(5);
        PemeriksaanRad.setName("PemeriksaanRad"); // NOI18N
        PemeriksaanRad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PemeriksaanRadKeyPressed(evt);
            }
        });
        scrollPane4.setViewportView(PemeriksaanRad);

        FormInput.add(scrollPane4);
        scrollPane4.setBounds(230, 580, 561, 50);

        jLabel20.setText("Pemeriksaan Penunjang Lab Terpenting :");
        jLabel20.setName("jLabel20"); // NOI18N
        FormInput.add(jLabel20);
        jLabel20.setBounds(0, 640, 220, 23);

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
        scrollPane5.setBounds(230, 640, 561, 50);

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
        BtnDokter2.setBounds(190, 610, 28, 23);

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
        BtnDokter3.setBounds(190, 670, 28, 23);

        jLabel22.setText("Tindakan/Operasi Selama Perawatan :");
        jLabel22.setName("jLabel22"); // NOI18N
        FormInput.add(jLabel22);
        jLabel22.setBounds(0, 760, 220, 23);

        BtnDokter16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter16.setMnemonic('2');
        BtnDokter16.setToolTipText("Alt+2");
        BtnDokter16.setName("BtnDokter16"); // NOI18N
        BtnDokter16.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter16ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter16);
        BtnDokter16.setBounds(190, 780, 28, 23);

        scrollPane7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane7.setName("scrollPane7"); // NOI18N

        TindakanSelamaDiRS.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        TindakanSelamaDiRS.setColumns(20);
        TindakanSelamaDiRS.setRows(5);
        TindakanSelamaDiRS.setName("TindakanSelamaDiRS"); // NOI18N
        TindakanSelamaDiRS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TindakanSelamaDiRSKeyPressed(evt);
            }
        });
        scrollPane7.setViewportView(TindakanSelamaDiRS);

        FormInput.add(scrollPane7);
        scrollPane7.setBounds(230, 760, 561, 50);

        BtnDokter20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnDokter20.setMnemonic('2');
        BtnDokter20.setToolTipText("Alt+2");
        BtnDokter20.setName("BtnDokter20"); // NOI18N
        BtnDokter20.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnDokter20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnDokter20ActionPerformed(evt);
            }
        });
        FormInput.add(BtnDokter20);
        BtnDokter20.setBounds(190, 840, 28, 23);

        scrollPane12.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane12.setName("scrollPane12"); // NOI18N

        ObatSelamaDiRS.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        ObatSelamaDiRS.setColumns(20);
        ObatSelamaDiRS.setRows(5);
        ObatSelamaDiRS.setName("ObatSelamaDiRS"); // NOI18N
        ObatSelamaDiRS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ObatSelamaDiRSKeyPressed(evt);
            }
        });
        scrollPane12.setViewportView(ObatSelamaDiRS);

        FormInput.add(scrollPane12);
        scrollPane12.setBounds(230, 820, 561, 50);

        jLabel23.setText("Obat-obatan Selama Perawatan :");
        jLabel23.setName("jLabel23"); // NOI18N
        FormInput.add(jLabel23);
        jLabel23.setBounds(0, 820, 220, 23);

        jLabel24.setText("Suhu (°C) :");
        jLabel24.setName("jLabel24"); // NOI18N
        FormInput.add(jLabel24);
        jLabel24.setBounds(220, 310, 70, 23);

        jLabel25.setText("Tensi (mmHg) :");
        jLabel25.setName("jLabel25"); // NOI18N
        FormInput.add(jLabel25);
        jLabel25.setBounds(360, 310, 90, 23);

        jLabel26.setText("Berat (Kg) :");
        jLabel26.setName("jLabel26"); // NOI18N
        FormInput.add(jLabel26);
        jLabel26.setBounds(530, 310, 79, 23);

        jLabel27.setText("Nadi (/menit) :");
        jLabel27.setName("jLabel27"); // NOI18N
        FormInput.add(jLabel27);
        jLabel27.setBounds(210, 340, 79, 23);

        jLabel28.setText("TB (Cm) :");
        jLabel28.setName("jLabel28"); // NOI18N
        FormInput.add(jLabel28);
        jLabel28.setBounds(680, 310, 70, 23);

        jLabel29.setText("RR (/menit) :");
        jLabel29.setName("jLabel29"); // NOI18N
        FormInput.add(jLabel29);
        jLabel29.setBounds(830, 310, 90, 23);

        jLabel30.setText("GCS (E,V,M) :");
        jLabel30.setName("jLabel30"); // NOI18N
        FormInput.add(jLabel30);
        jLabel30.setBounds(540, 340, 70, 23);

        TSuhu.setFocusTraversalPolicyProvider(true);
        TSuhu.setName("TSuhu"); // NOI18N
        TSuhu.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TSuhuKeyPressed(evt);
            }
        });
        FormInput.add(TSuhu);
        TSuhu.setBounds(300, 310, 55, 23);

        TTensi.setHighlighter(null);
        TTensi.setName("TTensi"); // NOI18N
        TTensi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TTensiKeyPressed(evt);
            }
        });
        FormInput.add(TTensi);
        TTensi.setBounds(460, 310, 74, 23);

        TTinggi.setFocusTraversalPolicyProvider(true);
        TTinggi.setName("TTinggi"); // NOI18N
        TTinggi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TTinggiKeyPressed(evt);
            }
        });
        FormInput.add(TTinggi);
        TTinggi.setBounds(760, 310, 55, 23);

        TRespirasi.setHighlighter(null);
        TRespirasi.setName("TRespirasi"); // NOI18N
        TRespirasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TRespirasiKeyPressed(evt);
            }
        });
        FormInput.add(TRespirasi);
        TRespirasi.setBounds(930, 310, 55, 23);

        TBerat.setHighlighter(null);
        TBerat.setName("TBerat"); // NOI18N
        TBerat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TBeratKeyPressed(evt);
            }
        });
        FormInput.add(TBerat);
        TBerat.setBounds(620, 310, 55, 23);

        TNadi.setFocusTraversalPolicyProvider(true);
        TNadi.setName("TNadi"); // NOI18N
        TNadi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNadiKeyPressed(evt);
            }
        });
        FormInput.add(TNadi);
        TNadi.setBounds(300, 340, 55, 23);

        TGCS.setFocusTraversalPolicyProvider(true);
        TGCS.setName("TGCS"); // NOI18N
        TGCS.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TGCSKeyPressed(evt);
            }
        });
        FormInput.add(TGCS);
        TGCS.setBounds(620, 340, 42, 23);

        jLabel31.setText("Kesadaran :");
        jLabel31.setName("jLabel31"); // NOI18N
        FormInput.add(jLabel31);
        jLabel31.setBounds(680, 340, 70, 23);

        cmbKesadaran.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Compos Mentis", "Somnolence", "Sopor", "Coma" }));
        cmbKesadaran.setName("cmbKesadaran"); // NOI18N
        cmbKesadaran.setPreferredSize(new java.awt.Dimension(62, 28));
        cmbKesadaran.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cmbKesadaranKeyPressed(evt);
            }
        });
        FormInput.add(cmbKesadaran);
        cmbKesadaran.setBounds(760, 340, 126, 23);

        jLabel54.setText("SpO2 (%) :");
        jLabel54.setName("jLabel54"); // NOI18N
        FormInput.add(jLabel54);
        jLabel54.setBounds(380, 340, 70, 23);

        SpO2.setFocusTraversalPolicyProvider(true);
        SpO2.setName("SpO2"); // NOI18N
        SpO2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SpO2KeyPressed(evt);
            }
        });
        FormInput.add(SpO2);
        SpO2.setBounds(460, 340, 60, 23);

        jLabel32.setText("Alasan Rujuk  :   ");
        jLabel32.setName("jLabel32"); // NOI18N
        FormInput.add(jLabel32);
        jLabel32.setBounds(50, 130, 90, 23);

        Alasan.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Klinikal", "Non Klinikal", "SDM Tidak Tersedia", "Fasilitas Tidak Tersedia", "Ruang Rawat Penuh", "Permintaan Keluaraga", "Lain-lain" }));
        Alasan.setName("Alasan"); // NOI18N
        Alasan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlasanKeyPressed(evt);
            }
        });
        FormInput.add(Alasan);
        Alasan.setBounds(150, 130, 280, 23);

        jLabel33.setText("Petugas :");
        jLabel33.setName("jLabel33"); // NOI18N
        FormInput.add(jLabel33);
        jLabel33.setBounds(410, 70, 60, 23);

        NIP.setEditable(false);
        NIP.setHighlighter(null);
        NIP.setName("NIP"); // NOI18N
        NIP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NIPKeyPressed(evt);
            }
        });
        FormInput.add(NIP);
        NIP.setBounds(480, 70, 100, 23);

        NamaPetugas.setEditable(false);
        NamaPetugas.setHighlighter(null);
        NamaPetugas.setName("NamaPetugas"); // NOI18N
        NamaPetugas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaPetugasKeyPressed(evt);
            }
        });
        FormInput.add(NamaPetugas);
        NamaPetugas.setBounds(590, 70, 180, 23);

        btnPetugas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPetugas.setMnemonic('2');
        btnPetugas.setToolTipText("Alt+2");
        btnPetugas.setName("btnPetugas"); // NOI18N
        btnPetugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPetugasActionPerformed(evt);
            }
        });
        FormInput.add(btnPetugas);
        btnPetugas.setBounds(770, 70, 28, 23);

        KetAlasan.setHighlighter(null);
        KetAlasan.setName("KetAlasan"); // NOI18N
        KetAlasan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KetAlasanKeyPressed(evt);
            }
        });
        FormInput.add(KetAlasan);
        KetAlasan.setBounds(810, 130, 320, 23);

        KetTransportasi.setHighlighter(null);
        KetTransportasi.setName("KetTransportasi"); // NOI18N
        KetTransportasi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KetTransportasiKeyPressed(evt);
            }
        });
        FormInput.add(KetTransportasi);
        KetTransportasi.setBounds(540, 160, 590, 23);

        jLabel35.setText(" Keterangan Transportasi :");
        jLabel35.setName("jLabel35"); // NOI18N
        FormInput.add(jLabel35);
        jLabel35.setBounds(340, 160, 190, 23);

        jLabel36.setText(" Jenis Bayar Rujukan :");
        jLabel36.setName("jLabel36"); // NOI18N
        FormInput.add(jLabel36);
        jLabel36.setBounds(550, 100, 140, 23);

        jLabel37.setText("Keluhan Utama Riwayat Penyakit :");
        jLabel37.setName("jLabel37"); // NOI18N
        FormInput.add(jLabel37);
        jLabel37.setBounds(0, 400, 220, 23);

        TDiagnosaS1.setHighlighter(null);
        TDiagnosaS1.setName("TDiagnosaS1"); // NOI18N
        TDiagnosaS1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS1KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS1);
        TDiagnosaS1.setBounds(150, 220, 360, 23);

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
        btnDiagnosaSekunder1.setBounds(520, 220, 28, 23);

        jLabel39.setText("Diagnosa Sekunder 1 :");
        jLabel39.setName("jLabel39"); // NOI18N
        FormInput.add(jLabel39);
        jLabel39.setBounds(10, 220, 120, 23);

        TDiagnosaS3.setHighlighter(null);
        TDiagnosaS3.setName("TDiagnosaS3"); // NOI18N
        TDiagnosaS3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS3KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS3);
        TDiagnosaS3.setBounds(150, 250, 360, 23);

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
        btnDiagnosaSekunder3.setBounds(520, 250, 28, 23);

        jLabel40.setText("Diagnosa Sekunder 3 :");
        jLabel40.setName("jLabel40"); // NOI18N
        FormInput.add(jLabel40);
        jLabel40.setBounds(10, 250, 120, 23);

        jLabel41.setText("Diagnosa Sekunder 1 :");
        jLabel41.setName("jLabel41"); // NOI18N
        FormInput.add(jLabel41);
        jLabel41.setBounds(10, 220, 120, 23);

        TDiagnosaS2.setHighlighter(null);
        TDiagnosaS2.setName("TDiagnosaS2"); // NOI18N
        TDiagnosaS2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS2KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS2);
        TDiagnosaS2.setBounds(730, 220, 360, 23);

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
        btnDiagnosaSekunder2.setBounds(1100, 220, 28, 23);

        jLabel42.setText("Diagnosa Sekunder 2 :");
        jLabel42.setName("jLabel42"); // NOI18N
        FormInput.add(jLabel42);
        jLabel42.setBounds(590, 220, 120, 23);

        TDiagnosaS4.setHighlighter(null);
        TDiagnosaS4.setName("TDiagnosaS4"); // NOI18N
        TDiagnosaS4.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TDiagnosaS4KeyPressed(evt);
            }
        });
        FormInput.add(TDiagnosaS4);
        TDiagnosaS4.setBounds(730, 250, 360, 23);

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
        btnDiagnosaSekunder4.setBounds(1100, 250, 28, 23);

        jLabel43.setText("Diagnosa Sekunder 4 :");
        jLabel43.setName("jLabel43"); // NOI18N
        FormInput.add(jLabel43);
        jLabel43.setBounds(590, 250, 120, 23);

        scrollPane13.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane13.setName("scrollPane13"); // NOI18N

        HasilEKG.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        HasilEKG.setColumns(20);
        HasilEKG.setRows(5);
        HasilEKG.setName("HasilEKG"); // NOI18N
        HasilEKG.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                HasilEKGKeyPressed(evt);
            }
        });
        scrollPane13.setViewportView(HasilEKG);

        FormInput.add(scrollPane13);
        scrollPane13.setBounds(230, 700, 561, 50);

        jLabel44.setText("Pemeriksaan EKG :");
        jLabel44.setName("jLabel44"); // NOI18N
        FormInput.add(jLabel44);
        jLabel44.setBounds(0, 700, 220, 23);

        jLabel45.setText(" Alergi :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(130, 370, 90, 23);

        Alergi.setHighlighter(null);
        Alergi.setName("Alergi"); // NOI18N
        Alergi.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlergiKeyPressed(evt);
            }
        });
        FormInput.add(Alergi);
        Alergi.setBounds(230, 370, 440, 23);

        jLabel34.setText("Identitas Keluarga Pendamping Rujuk :");
        jLabel34.setName("jLabel34"); // NOI18N
        FormInput.add(jLabel34);
        jLabel34.setBounds(10, 1010, 210, 23);

        PetugasRSTujuan.setHighlighter(null);
        PetugasRSTujuan.setName("PetugasRSTujuan"); // NOI18N
        PetugasRSTujuan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PetugasRSTujuanKeyPressed(evt);
            }
        });
        FormInput.add(PetugasRSTujuan);
        PetugasRSTujuan.setBounds(430, 1100, 190, 23);

        RuangRSRujukan.setHighlighter(null);
        RuangRSRujukan.setName("RuangRSRujukan"); // NOI18N
        RuangRSRujukan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                RuangRSRujukanKeyPressed(evt);
            }
        });
        FormInput.add(RuangRSRujukan);
        RuangRSRujukan.setBounds(710, 1100, 190, 23);

        jLabel47.setText(" Ruang / Poli :  ");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(620, 1100, 90, 23);

        jLabel48.setText("Nama Petugas yang dihubungi / Menyetujui  :");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(170, 1100, 250, 23);

        scrollPane14.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane14.setName("scrollPane14"); // NOI18N

        KetRSRujukan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        KetRSRujukan.setColumns(20);
        KetRSRujukan.setRows(5);
        KetRSRujukan.setName("KetRSRujukan"); // NOI18N
        scrollPane14.setViewportView(KetRSRujukan);

        FormInput.add(scrollPane14);
        scrollPane14.setBounds(310, 1130, 590, 50);

        jLabel46.setText("Keterangan Konfirmasi :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(160, 1130, 140, 23);

        NamaPJ.setName("NamaPJ"); // NOI18N
        NamaPJ.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NamaPJKeyPressed(evt);
            }
        });
        FormInput.add(NamaPJ);
        NamaPJ.setBounds(230, 1040, 670, 23);

        jLabel51.setText("Alamat :");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(160, 1070, 60, 23);

        AlamatPj.setName("AlamatPj"); // NOI18N
        AlamatPj.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                AlamatPjKeyPressed(evt);
            }
        });
        FormInput.add(AlamatPj);
        AlamatPj.setBounds(230, 1070, 390, 23);

        NoTelp.setName("NoTelp"); // NOI18N
        NoTelp.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoTelpKeyPressed(evt);
            }
        });
        FormInput.add(NoTelp);
        NoTelp.setBounds(710, 1070, 190, 23);

        jLabel53.setText("No.Telp :");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(630, 1070, 70, 23);

        jLabel56.setText("Nama :");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(160, 1040, 60, 23);

        jLabel57.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel57.setText("Rujukan");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(17, 1120, 150, 23);

        scrollPane15.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane15.setName("scrollPane15"); // NOI18N

        PeralatanTerpasang.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        PeralatanTerpasang.setColumns(20);
        PeralatanTerpasang.setRows(5);
        PeralatanTerpasang.setName("PeralatanTerpasang"); // NOI18N
        PeralatanTerpasang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                PeralatanTerpasangKeyPressed(evt);
            }
        });
        scrollPane15.setViewportView(PeralatanTerpasang);

        FormInput.add(scrollPane15);
        scrollPane15.setBounds(230, 880, 561, 50);

        jLabel49.setText("Peralatan Terpasang Selama Rujuk :   ");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(10, 880, 220, 23);

        ambildata.setText("Ambil data dari SOAP Terakhir");
        ambildata.setName("ambildata"); // NOI18N
        ambildata.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ambildataActionPerformed(evt);
            }
        });
        FormInput.add(ambildata);
        ambildata.setBounds(230, 280, 190, 25);

        jLabel38.setText("Status Nyeri :");
        jLabel38.setName("jLabel38"); // NOI18N
        FormInput.add(jLabel38);
        jLabel38.setBounds(680, 370, 70, 23);

        Nyeri.setFocusTraversalPolicyProvider(true);
        Nyeri.setName("Nyeri"); // NOI18N
        Nyeri.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NyeriKeyPressed(evt);
            }
        });
        FormInput.add(Nyeri);
        Nyeri.setBounds(760, 370, 220, 23);

        scrollPane16.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        scrollPane16.setName("scrollPane16"); // NOI18N

        CatatanPerjalanan.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        CatatanPerjalanan.setColumns(20);
        CatatanPerjalanan.setRows(5);
        CatatanPerjalanan.setName("CatatanPerjalanan"); // NOI18N
        CatatanPerjalanan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                CatatanPerjalananKeyPressed(evt);
            }
        });
        scrollPane16.setViewportView(CatatanPerjalanan);

        FormInput.add(scrollPane16);
        scrollPane16.setBounds(230, 940, 561, 50);

        jLabel50.setText("Tindakan Selama Perjalanan Rujuk :  ");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(10, 960, 220, 23);

        jLabel52.setText("Catatan Kondisi Pasien, Terapi dan  ");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(10, 940, 210, 23);

        ambildata1.setText("Ambil data dari persetujuan rawat inap");
        ambildata1.setName("ambildata1"); // NOI18N
        ambildata1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ambildata1ActionPerformed(evt);
            }
        });
        FormInput.add(ambildata1);
        ambildata1.setBounds(230, 1010, 230, 25);

        btnPenjab.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        btnPenjab.setMnemonic('2');
        btnPenjab.setToolTipText("ALt+2");
        btnPenjab.setName("btnPenjab"); // NOI18N
        btnPenjab.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPenjabActionPerformed(evt);
            }
        });
        FormInput.add(btnPenjab);
        btnPenjab.setBounds(1100, 100, 28, 23);

        NoSEP.setToolTipText("Akan terisi setelah SEP Rujukan Tercetak");
        NoSEP.setEnabled(false);
        NoSEP.setHighlighter(null);
        NoSEP.setName("NoSEP"); // NOI18N
        NoSEP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoSEPKeyPressed(evt);
            }
        });
        FormInput.add(NoSEP);
        NoSEP.setBounds(910, 70, 220, 23);

        jLabel55.setText(" Keterangan :");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(710, 130, 90, 23);

        jLabel58.setText("No. SEP Rujukan :");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(790, 70, 110, 23);

        ambildata2.setText("Ambil No. SEP Rujukan dan Diagnosa");
        ambildata2.setName("ambildata2"); // NOI18N
        ambildata2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ambildata2ActionPerformed(evt);
            }
        });
        FormInput.add(ambildata2);
        ambildata2.setBounds(900, 40, 230, 25);

        jLabel59.setText("Konfirmasi Faskes Penerima :");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(10, 1100, 160, 23);

        button1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/hospital_5106252.png"))); // NOI18N
        button1.setText("Cek Jadwal & Fasilitas Faskes");
        button1.setName("button1"); // NOI18N
        button1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                button1ActionPerformed(evt);
            }
        });
        FormInput.add(button1);
        button1.setBounds(900, 10, 230, 32);

        scrollInput.setViewportView(FormInput);

        PanelInput.add(scrollInput, java.awt.BorderLayout.CENTER);

        internalFrame1.add(PanelInput, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TNoRjKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRjKeyPressed
        Valid.pindah(evt,TCari,DTPRujuk);
}//GEN-LAST:event_TNoRjKeyPressed

    private void TTmpRujukKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TTmpRujukKeyPressed
        Valid.pindah(evt,CmbDetik,JenisBayar);
}//GEN-LAST:event_TTmpRujukKeyPressed

    private void TNoRwKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNoRwKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            isRawat();
            isPsien();
        }else{            
            Valid.pindah(evt,TTmpRujuk,TDiagnosaUtama);
        }
}//GEN-LAST:event_TNoRwKeyPressed

    private void TDiagnosaUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TDiagnosaUtamaKeyPressed
        Valid.pindah(evt,JenisBayar,ktrujuk);
}//GEN-LAST:event_TDiagnosaUtamaKeyPressed

    private void TPasienKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TPasienKeyPressed
        Valid.pindah(evt,TDokter,BtnSimpan);
}//GEN-LAST:event_TPasienKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if(TNoRj.getText().trim().equals("")){
            Valid.textKosong(TNoRj,"No.Rujuk");
        }else if(TTmpRujuk.getText().trim().equals("")){
            Valid.textKosong(TTmpRujuk,"tempat rujuk");
        }else if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(JenisBayar.getText().trim().equals("") || JenisBayar.getText().trim().equals("-")){
            Valid.textKosong(JenisBayar,"Jenis Bayar");
        }else if(TDiagnosaUtama.getText().trim().equals("") || TDiagnosaUtama.getText().trim().equals("-")){
            Valid.textKosong(TDiagnosaUtama,"Diagnosa Utama");
        }else if(TDokter.getText().trim().equals("")){
            Valid.textKosong(KdDok,"dokter yang bertugas");
        }else if(NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas yang bertugas / mendampingi");
        }else{
            // 🔍 Cek apakah No.Rujuk sudah ada di database
            if(Sequel.cariInteger("SELECT COUNT(no_surat_rujuk) FROM rujuk WHERE no_surat_rujuk=?", TNoRj.getText()) > 0){
                // Jika sudah ada, generate ulang otomatis
                autoNomor();
            }
                        
            if(Sequel.menyimpantf("rujuk","?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?","Data",46,new String[]{
                    TNoRj.getText(),
                    TNoRw.getText(),                    
                    Valid.SetTgl(DTPRujuk.getSelectedItem()+""),
                    CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem(),
                    TTmpRujuk.getText(),
                    JenisBayar.getText(),
                    Alasan.getSelectedItem().toString(),
                    ktrujuk.getSelectedItem().toString(),
                    KetAlasan.getText(),
                    Transportasi.getSelectedItem().toString(),
                    KetTransportasi.getText(),
                    TDiagnosaUtama.getText(),
                    TDiagnosaS1.getText(),
                    TDiagnosaS2.getText(),
                    TDiagnosaS3.getText(),
                    TDiagnosaS4.getText(),
                    TSuhu.getText(),
                    TTensi.getText(),
                    TBerat.getText(),
                    TTinggi.getText(),
                    TRespirasi.getText(),
                    TNadi.getText(),
                    SpO2.getText(),
                    TGCS.getText(),
                    cmbKesadaran.getSelectedItem().toString(),
                    Alergi.getText(),
                    Nyeri.getText(),
                    KeluhanUtama.getText(),
                    PemeriksaanFisik.getText(),
                    JalannyaPenyakit.getText(),
                    PemeriksaanRad.getText(),
                    HasilLaborat.getText(),
                    HasilEKG.getText(),
                    TindakanSelamaDiRS.getText(),
                    ObatSelamaDiRS.getText(),
                    PeralatanTerpasang.getText(),
                    CatatanPerjalanan.getText(),
                    NamaPJ.getText(),
                    AlamatPj.getText(),
                    NoTelp.getText(),
                    PetugasRSTujuan.getText(),
                    RuangRSRujukan.getText(),
                    KetRSRujukan.getText(),
                    KdDok.getText(),
                    NIP.getText(),
                    NoSEP.getText()
                    
                })==true){
                // Menambahkan baris ke tabel sesuai urutan header tabel
                tabMode.addRow(new Object[]{
                    TNoRj.getText(),                    // No.Rujuk
                    TNoRw.getText(),                    // No.Rawat
                    TNoRM.getText(),                    // No.R.M.
                    TPasien.getText(),                  // Nama Pasien
                    Valid.SetTgl(DTPRujuk.getSelectedItem()+""), // Tgl.Rujuk
                    CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem(), // Jam Rujuk
                    TTmpRujuk.getText(),                // Tempat Rujuk
                    JenisBayar.getText(),               // Jenis Bayar
                    Alasan.getSelectedItem().toString(), // Alasan Rujuk
                    ktrujuk.getSelectedItem().toString(), // Kategori Rujuk
                    KetAlasan.getText(),                // Keterangan
                    Transportasi.getSelectedItem().toString(), // Transportasi
                    KetTransportasi.getText(),          // Keterangan Transportasi
                    TDiagnosaUtama.getText(),           // Diagnosa Utama
                    TDiagnosaS1.getText(),              // Diagnosa Sekunder 1
                    TDiagnosaS2.getText(),              // Diagnosa Sekunder 2
                    TDiagnosaS3.getText(),              // Diagnosa Sekunder 3
                    TDiagnosaS4.getText(),              // Diagnosa Sekunder 4
                    TSuhu.getText(),                    // Suhu
                    TTensi.getText(),                   // Tensi
                    TBerat.getText(),                   // BB
                    TTinggi.getText(),                  // TB
                    TRespirasi.getText(),               // RR
                    TNadi.getText(),                    // Nadi
                    SpO2.getText(),                     // SpO2
                    TGCS.getText(),                     // GCS
                    cmbKesadaran.getSelectedItem().toString(), // Kesadaran
                    Alergi.getText(),                   // Alergi
                    Nyeri.getText(),                    // Status Nyeri
                    KeluhanUtama.getText(),             // Keluhan Utama
                    PemeriksaanFisik.getText(),         // Pemeriksaan Fisik
                    JalannyaPenyakit.getText(),         // Jalannya Penyakit
                    PemeriksaanRad.getText(),           // Hasil Radiologi
                    HasilLaborat.getText(),             // Hasil Lab
                    HasilEKG.getText(),                 // Hasil EKG
                    TindakanSelamaDiRS.getText(),       // Tindakan/Operasi
                    ObatSelamaDiRS.getText(),           // Obat-obatan
                    PeralatanTerpasang.getText(),       // Peralatan
                    CatatanPerjalanan.getText(),        // Kondisi/Terapi/Tindakan Selama Rujuk
                    NamaPJ.getText(),                   // Nama Pendamping
                    AlamatPj.getText(),                 // Alamat Pendamping
                    NoTelp.getText(),                   // No.Telp Pendamping
                    PetugasRSTujuan.getText(),          // Nama Petugas RS Rujukan
                    RuangRSRujukan.getText(),           // Ruang/Poli
                    KetRSRujukan.getText(),             // Keterangan Konfirmasi
                    KdDok.getText(),                    // Kode Dokter
                    TDokter.getText(),                  // Dokter Perujuk
                    NIP.getText(),                      // Kode Petugas
                    NamaPetugas.getText(),              // Petugas Perujuk
                    NoSEP.getText()                     // No SEP Rujukan
                });
            
                // Update counter dan kosongkan form
                LCount.setText(""+tabMode.getRowCount());
                emptTeks();

                // Tampilkan pesan sukses
                JOptionPane.showMessageDialog(null,"Data rujuk berhasil disimpan!");
            }else{
                // Tampilkan pesan error jika gagal menyimpan
                JOptionPane.showMessageDialog(null,"Gagal menyimpan data rujuk!");
            } 
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,Transportasi,BtnBatal);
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
        if(Valid.hapusTabletf(tabMode,TNoRj,"rujuk","no_surat_rujuk")==true){
            if(tbObat.getSelectedRow()!= -1){
                tabMode.removeRow(tbObat.getSelectedRow());
                LCount.setText(""+tabMode.getRowCount());
                emptTeks();
            }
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
        if(tbObat.getSelectedRow() == -1){
            JOptionPane.showMessageDialog(null,"Pilih data yang akan diedit terlebih dahulu!");
            return;
        }

        // Validasi input
        if(TNoRj.getText().trim().equals("")){
            Valid.textKosong(TNoRj,"No.Rujuk");
        }else if(TTmpRujuk.getText().trim().equals("")){
            Valid.textKosong(TTmpRujuk,"tempat rujuk");
        }else if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(TDokter.getText().trim().equals("")){
            Valid.textKosong(KdDok,"dokter yang bertugas");
        }else if(NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas yang bertugas / mendampingi");
        }else{
            // Update data rujuk dengan 45 parameter + 1 parameter untuk WHERE clause
            if(Sequel.mengedittf("rujuk","no_surat_rujuk=?","no_surat_rujuk=?,no_rawat=?,tgl_rujuk=?,jam=?,rujuk_ke=?,jenis_bayar=?,alasan_rujuk=?,kat_rujuk=?,keterangan=?,ambulance=?,keterangan_transportasi=?,keterangan_diagnosa=?,diagnosa_sekunder1=?,diagnosa_sekunder2=?,diagnosa_sekunder3=?,diagnosa_sekunder4=?,suhu=?,tensi=?,bb=?,tb=?,rr=?,nadi=?,spo2=?,gcs=?,kesadaran=?,alergi=?,status_nyeri=?,keluhan_utama=?,pemeriksaan_fisik=?,jalannya_penyakit=?,hasil_radiologi=?,hasil_lab=?,hasil_ekg=?,tindakan_operasi=?,obat_obatan=?,peralatan=?,kondisi_selama_rujuk=?,nama_pendamping=?,alamat_pendamping=?,notelp_pendamping=?,nama_petugas_rs_rujukan=?,ruang_poli=?,keterangan_konfirmasi=?,kd_dokter=?,kd_petugas=?,no_rujuk=?",47,new String[]{
                    TNoRj.getText(),                                                    // no_surat_rujuk
                    TNoRw.getText(),                                                    // no_rawat
                    Valid.SetTgl(DTPRujuk.getSelectedItem()+""),                       // tgl_rujuk
                    CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem(), // jam
                    TTmpRujuk.getText(),                                               // rujuk_ke
                    JenisBayar.getText(),                                              // jenis_bayar
                    Alasan.getSelectedItem().toString(),                               // alasan_rujuk
                    ktrujuk.getSelectedItem().toString(),                              // kat_rujuk
                    KetAlasan.getText(),                                               // keterangan
                    Transportasi.getSelectedItem().toString(),                         // ambulance
                    KetTransportasi.getText(),                                         // keterangan_transportasi
                    TDiagnosaUtama.getText(),                                          // keterangan_diagnosa
                    TDiagnosaS1.getText(),                                             // diagnosa_sekunder1
                    TDiagnosaS2.getText(),                                             // diagnosa_sekunder2
                    TDiagnosaS3.getText(),                                             // diagnosa_sekunder3
                    TDiagnosaS4.getText(),                                             // diagnosa_sekunder4
                    TSuhu.getText(),                                                   // suhu
                    TTensi.getText(),                                                  // tensi
                    TBerat.getText(),                                                  // bb
                    TTinggi.getText(),                                                 // tb
                    TRespirasi.getText(),                                              // rr
                    TNadi.getText(),                                                   // nadi
                    SpO2.getText(),                                                    // spo2
                    TGCS.getText(),                                                    // gcs
                    cmbKesadaran.getSelectedItem().toString(),                         // kesadaran
                    Alergi.getText(),                                                  // alergi
                    Nyeri.getText(),                                                   // status_nyeri
                    KeluhanUtama.getText(),                                            // keluhan_utama
                    PemeriksaanFisik.getText(),                                        // pemeriksaan_fisik
                    JalannyaPenyakit.getText(),                                        // jalannya_penyakit
                    PemeriksaanRad.getText(),                                          // hasil_radiologi
                    HasilLaborat.getText(),                                            // hasil_lab
                    HasilEKG.getText(),                                                // hasil_ekg
                    TindakanSelamaDiRS.getText(),                                      // tindakan_operasi
                    ObatSelamaDiRS.getText(),                                          // obat_obatan
                    PeralatanTerpasang.getText(),                                      // peralatan
                    CatatanPerjalanan.getText(),                                       // kondisi_selama_rujuk
                    NamaPJ.getText(),                                                  // nama_pendamping
                    AlamatPj.getText(),                                                // alamat_pendamping
                    NoTelp.getText(),                                                  // notelp_pendamping
                    PetugasRSTujuan.getText(),                                         // nama_petugas_rs_rujukan
                    RuangRSRujukan.getText(),                                          // ruang_poli
                    KetRSRujukan.getText(),                                            // keterangan_konfirmasi
                    KdDok.getText(),                                                   // kd_dokter
                    NIP.getText(),                                                     // kd_petugas
                    NoSEP.getText(),                                                   // no_rujuk
                    tabMode.getValueAt(tbObat.getSelectedRow(),0).toString()          // no_surat_rujuk untuk WHERE clause
            })==true){
                // Update nilai di tabel sesuai urutan header kolom
                int selectedRow = tbObat.getSelectedRow();
                tabMode.setValueAt(TNoRj.getText(), selectedRow, 0);                   // No.Rujuk
                tabMode.setValueAt(TNoRw.getText(), selectedRow, 1);                   // No.Rawat
                tabMode.setValueAt(TNoRM.getText(), selectedRow, 2);                   // No.R.M.
                tabMode.setValueAt(TPasien.getText(), selectedRow, 3);                 // Nama Pasien
                tabMode.setValueAt(Valid.SetTgl(DTPRujuk.getSelectedItem()+""), selectedRow, 4); // Tgl.Rujuk
                tabMode.setValueAt(CmbJam.getSelectedItem()+":"+CmbMenit.getSelectedItem()+":"+CmbDetik.getSelectedItem(), selectedRow, 5); // Jam Rujuk
                tabMode.setValueAt(TTmpRujuk.getText(), selectedRow, 6);               // Tempat Rujuk
                tabMode.setValueAt(JenisBayar.getText(), selectedRow, 7);              // Jenis Bayar
                tabMode.setValueAt(Alasan.getSelectedItem().toString(), selectedRow, 8); // Alasan Rujuk
                tabMode.setValueAt(ktrujuk.getSelectedItem().toString(), selectedRow, 9); // Kategori Rujuk
                tabMode.setValueAt(KetAlasan.getText(), selectedRow, 10);              // Keterangan
                tabMode.setValueAt(Transportasi.getSelectedItem().toString(), selectedRow, 11); // Transportasi
                tabMode.setValueAt(KetTransportasi.getText(), selectedRow, 12);        // Keterangan Transportasi
                tabMode.setValueAt(TDiagnosaUtama.getText(), selectedRow, 13);         // Diagnosa Utama
                tabMode.setValueAt(TDiagnosaS1.getText(), selectedRow, 14);            // Diagnosa Sekunder 1
                tabMode.setValueAt(TDiagnosaS2.getText(), selectedRow, 15);            // Diagnosa Sekunder 2
                tabMode.setValueAt(TDiagnosaS3.getText(), selectedRow, 16);            // Diagnosa Sekunder 3
                tabMode.setValueAt(TDiagnosaS4.getText(), selectedRow, 17);            // Diagnosa Sekunder 4
                tabMode.setValueAt(TSuhu.getText(), selectedRow, 18);                  // Suhu
                tabMode.setValueAt(TTensi.getText(), selectedRow, 19);                 // Tensi
                tabMode.setValueAt(TBerat.getText(), selectedRow, 20);                 // BB
                tabMode.setValueAt(TTinggi.getText(), selectedRow, 21);                // TB
                tabMode.setValueAt(TRespirasi.getText(), selectedRow, 22);             // RR
                tabMode.setValueAt(TNadi.getText(), selectedRow, 23);                  // Nadi
                tabMode.setValueAt(SpO2.getText(), selectedRow, 24);                   // SpO2
                tabMode.setValueAt(TGCS.getText(), selectedRow, 25);                   // GCS
                tabMode.setValueAt(cmbKesadaran.getSelectedItem().toString(), selectedRow, 26); // Kesadaran
                tabMode.setValueAt(Alergi.getText(), selectedRow, 27);                 // Alergi
                tabMode.setValueAt(Nyeri.getText(), selectedRow, 28);                  // Status Nyeri
                tabMode.setValueAt(KeluhanUtama.getText(), selectedRow, 29);           // Keluhan Utama
                tabMode.setValueAt(PemeriksaanFisik.getText(), selectedRow, 30);       // Pemeriksaan Fisik
                tabMode.setValueAt(JalannyaPenyakit.getText(), selectedRow, 31);       // Jalannya Penyakit
                tabMode.setValueAt(PemeriksaanRad.getText(), selectedRow, 32);         // Hasil Radiologi
                tabMode.setValueAt(HasilLaborat.getText(), selectedRow, 33);           // Hasil Lab
                tabMode.setValueAt(HasilEKG.getText(), selectedRow, 34);               // Hasil EKG
                tabMode.setValueAt(TindakanSelamaDiRS.getText(), selectedRow, 35);     // Tindakan/Operasi
                tabMode.setValueAt(ObatSelamaDiRS.getText(), selectedRow, 36);         // Obat-obatan
                tabMode.setValueAt(PeralatanTerpasang.getText(), selectedRow, 37);     // Peralatan
                tabMode.setValueAt(CatatanPerjalanan.getText(), selectedRow, 38);      // Kondisi/Terapi/Tindakan Selama Rujuk
                tabMode.setValueAt(NamaPJ.getText(), selectedRow, 39);                 // Nama Pendamping
                tabMode.setValueAt(AlamatPj.getText(), selectedRow, 40);               // Alamat Pendamping
                tabMode.setValueAt(NoTelp.getText(), selectedRow, 41);                 // No.Telp Pendamping
                tabMode.setValueAt(PetugasRSTujuan.getText(), selectedRow, 42);        // Nama Petugas RS Rujukan
                tabMode.setValueAt(RuangRSRujukan.getText(), selectedRow, 43);         // Ruang/Poli
                tabMode.setValueAt(KetRSRujukan.getText(), selectedRow, 44);           // Keterangan Konfirmasi
                tabMode.setValueAt(KdDok.getText(), selectedRow, 45);                  // Kode Dokter
                tabMode.setValueAt(TDokter.getText(), selectedRow, 46);                // Dokter Perujuk
                tabMode.setValueAt(NIP.getText(), selectedRow, 47);                    // Kode Petugas
                tabMode.setValueAt(NamaPetugas.getText(), selectedRow, 48);            // Petugas Perujuk
                tabMode.setValueAt(NoSEP.getText(), selectedRow, 49);                  // No SEP Rujuk

                // Update counter dan kosongkan form
                LCount.setText(""+tabMode.getRowCount());
                emptTeks();

                // Tampilkan pesan sukses
                JOptionPane.showMessageDialog(null,"Data rujuk berhasil diubah!");
            }else{
                // Tampilkan pesan error jika gagal mengubah
                JOptionPane.showMessageDialog(null,"Gagal mengubah data rujuk!");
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.R.M.</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tempat Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jenis Bayar</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alasan Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kategori Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Transportasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Transportasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Suhu</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tensi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>BB</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>TB</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>RR</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nadi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>SpO2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>GCS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesadaran</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alergi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Status Nyeri</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keluhan Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pemeriksaan Fisik</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jalannya Penyakit</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil Radiologi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil Lab</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil EKG</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tindakan/Operasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Obat-obatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peralatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kondisi/Terapi/Tindakan Selama Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alamat Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Telp Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Petugas RS Rujukan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Ruang/Poli</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Konfirmasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Perujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Petugas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Petugas Perujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No SEP Rujukan</b></td>"+
                            "</tr>"
                        );
                        for(i=0;i<tabMode.getRowCount();i++){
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
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='1430px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataRujukPasien.html");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='1430px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA RUJUK PASIEN<br><br></font>"+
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.R.M.</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tempat Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jenis Bayar</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alasan Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kategori Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Transportasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Transportasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Suhu</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tensi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>BB</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>TB</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>RR</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nadi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>SpO2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>GCS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesadaran</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alergi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Status Nyeri</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keluhan Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pemeriksaan Fisik</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jalannya Penyakit</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil Radiologi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil Lab</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil EKG</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tindakan/Operasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Obat-obatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peralatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kondisi/Terapi/Tindakan Selama Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alamat Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Telp Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Petugas RS Rujukan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Ruang/Poli</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Konfirmasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Perujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Petugas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Petugas Perujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No SEP Rujukan</b></td>"+
                            "</tr>"
                        );
                        for(i=0;i<tabMode.getRowCount();i++){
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
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='1430px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataRujukPasien.wps");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='1430px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA RUJUK PASIEN<br><br></font>"+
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
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.R.M.</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tgl.Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jam Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tempat Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jenis Bayar</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alasan Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kategori Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Transportasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Transportasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 1</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 3</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosa Sekunder 4</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Suhu</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tensi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>BB</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>TB</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>RR</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nadi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>SpO2</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>GCS</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kesadaran</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alergi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Status Nyeri</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keluhan Utama</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Pemeriksaan Fisik</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jalannya Penyakit</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil Radiologi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil Lab</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Hasil EKG</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tindakan/Operasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Obat-obatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Peralatan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kondisi/Terapi/Tindakan Selama Rujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Alamat Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Telp Pendamping</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Petugas RS Rujukan</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Ruang/Poli</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Keterangan Konfirmasi</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Dokter</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Perujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Petugas</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Petugas Perujuk</b></td>"+
                                "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No SEP Rujukan</b></td>"+
                            "</tr>"
                        );
                        for(i=0;i<tabMode.getRowCount();i++){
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
                                "</tr>");
                        }
                        LoadHTML.setText(
                            "<html>"+
                              "<table width='1430px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                               htmlContent.toString()+
                              "</table>"+
                            "</html>"
                        );
                        htmlContent=null;

                        f = new File("DataRujukPasien.xls");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                                    "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                                    "<table width='1430px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                        "<tr class='isi2'>"+
                                            "<td valign='top' align='center'>"+
                                                "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                                akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                                akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                                "<font size='2' face='Tahoma'>DATA RUJUK PASIEN<br><br></font>"+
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
                            "\"No.Rujuk\";\"No.Rawat\";\"No.R.M.\";\"Nama Pasien\";\"Tgl.Rujuk\";\"Jam Rujuk\";\"Tempat Rujuk\";\"Jenis Bayar\";\"Alasan Rujuk\";\"Kategori Rujuk\";\"Keterangan\";\"Transportasi\";\"Keterangan Transportasi\";\"Diagnosa Utama\";\"Diagnosa Sekunder 1\";\"Diagnosa Sekunder 2\";\"Diagnosa Sekunder 3\";\"Diagnosa Sekunder 4\";\"Suhu\";\"Tensi\";\"BB\";\"TB\";\"RR\";\"Nadi\";\"SpO2\";\"GCS\";\"Kesadaran\";\"Alergi\";\"Status Nyeri\";\"Keluhan Utama\";\"Pemeriksaan Fisik\";\"Jalannya Penyakit\";\"Hasil Radiologi\";\"Hasil Lab\";\"Hasil EKG\";\"Tindakan/Operasi\";\"Obat-obatan\";\"Peralatan\";\"Kondisi/Terapi/Tindakan Selama Rujuk\";\"Nama Pendamping\";\"Alamat Pendamping\";\"No.Telp Pendamping\";\"Nama Petugas RS Rujukan\";\"Ruang/Poli\";\"Keterangan Konfirmasi\";\"Kode Dokter\";\"Dokter Perujuk\";\"Kode Petugas\";\"Petugas Perujuk\";\"No SEP Rujukan\"\n"
                        );
                        for(i=0;i<tabMode.getRowCount();i++){
                            htmlContent.append(
                                "\""+tbObat.getValueAt(i,0).toString()+"\";\""+tbObat.getValueAt(i,1).toString()+"\";\""+tbObat.getValueAt(i,2).toString()+"\";\""+tbObat.getValueAt(i,3).toString()+"\";\""+tbObat.getValueAt(i,4).toString()+"\";\""+tbObat.getValueAt(i,5).toString()+"\";\""+tbObat.getValueAt(i,6).toString()+"\";\""+tbObat.getValueAt(i,7).toString()+"\";\""+tbObat.getValueAt(i,8).toString()+"\";\""+tbObat.getValueAt(i,9).toString()+"\";\""+tbObat.getValueAt(i,10).toString()+"\";\""+tbObat.getValueAt(i,11).toString()+"\";\""+tbObat.getValueAt(i,12).toString()+"\";\""+tbObat.getValueAt(i,13).toString()+"\";\""+tbObat.getValueAt(i,14).toString()+"\";\""+tbObat.getValueAt(i,15).toString()+"\";\""+tbObat.getValueAt(i,16).toString()+"\";\""+tbObat.getValueAt(i,17).toString()+"\";\""+tbObat.getValueAt(i,18).toString()+"\";\""+tbObat.getValueAt(i,19).toString()+"\";\""+tbObat.getValueAt(i,20).toString()+"\";\""+tbObat.getValueAt(i,21).toString()+"\";\""+tbObat.getValueAt(i,22).toString()+"\";\""+tbObat.getValueAt(i,23).toString()+"\";\""+tbObat.getValueAt(i,24).toString()+"\";\""+tbObat.getValueAt(i,25).toString()+"\";\""+tbObat.getValueAt(i,26).toString()+"\";\""+tbObat.getValueAt(i,27).toString()+"\";\""+tbObat.getValueAt(i,28).toString()+"\";\""+tbObat.getValueAt(i,29).toString()+"\";\""+tbObat.getValueAt(i,30).toString()+"\";\""+tbObat.getValueAt(i,31).toString()+"\";\""+tbObat.getValueAt(i,32).toString()+"\";\""+tbObat.getValueAt(i,33).toString()+"\";\""+tbObat.getValueAt(i,34).toString()+"\";\""+tbObat.getValueAt(i,35).toString()+"\";\""+tbObat.getValueAt(i,36).toString()+"\";\""+tbObat.getValueAt(i,37).toString()+"\";\""+tbObat.getValueAt(i,38).toString()+"\";\""+tbObat.getValueAt(i,39).toString()+"\";\""+tbObat.getValueAt(i,40).toString()+"\";\""+tbObat.getValueAt(i,41).toString()+"\";\""+tbObat.getValueAt(i,42).toString()+"\";\""+tbObat.getValueAt(i,43).toString()+"\";\""+tbObat.getValueAt(i,44).toString()+"\";\""+tbObat.getValueAt(i,45).toString()+"\";\""+tbObat.getValueAt(i,46).toString()+"\";\""+tbObat.getValueAt(i,47).toString()+"\";\""+tbObat.getValueAt(i,48).toString()+"\";\""+tbObat.getValueAt(i,49).toString()+"\"\n"
                            );
                        }
                        f = new File("DataRujukPasien.csv");
                        bw = new BufferedWriter(new FileWriter(f));
                        bw.write(htmlContent.toString());
                        bw.close();
                        htmlContent=null;
                        Valid.panggilUrl2(f.toString());
                        break;
                    case "Laporan 5 (Jasper)":
                        try {
                            // Generate HTML report
                            StringBuilder html = new StringBuilder();

                            // Get logo from database
                            String logoBase64 = "";
                            try {
                                java.io.ByteArrayInputStream logoStream = Sequel.cariGambar("select setting.logo from setting");
                                if (logoStream != null) {
                                    byte[] logoBytes = logoStream.readAllBytes();
                                    logoBase64 = java.util.Base64.getEncoder().encodeToString(logoBytes);
                                }
                            } catch (Exception e) {
                                System.out.println("Logo tidak ditemukan: " + e);
                            }

                            // HTML Header
                            html.append("<!DOCTYPE html><html><head>");
                            html.append("<meta charset='UTF-8'>");
                            html.append("<title>Laporan Data Rujukan Pasien</title>");
                            html.append("<style>");
                            html.append("@page { size: A4; margin: 15mm; }");
                            html.append("body { font-family: 'Times New Roman', serif; font-size: 10px; margin: 0; }");
                
                            // Header styles
                            html.append(".header { display: flex; align-items: center; margin-bottom: 15px; border-bottom: 2px solid #000; padding-bottom: 10px; }");
                            html.append(".logo-section { width: 80px; margin-right: 15px; flex-shrink: 0; }");
                            html.append(".logo-section img { width: 70px; height: 70px; object-fit: contain; }");
                            html.append(".hospital-info { flex: 1; text-align: left; margin-right: 15px; display: flex; align-items: center; height: 70px; }");
                            html.append(".hospital-info h1 { font-size: 18px; font-weight: bold; margin: 0; color: #000; line-height: 1; }");
                            html.append(".hospital-info h2 { font-size: 14px; margin: 1px 0; }");
                            html.append(".hospital-info p { font-size: 10px; margin: 1px 0; }");
                            html.append(".rs-info { width: 200px; text-align: left; font-size: 9px; flex-shrink: 0; }");
                            html.append(".rs-info h1 { font-size: 11px; margin: 2px 0; font-weight: bold; }");
                            html.append(".rs-info h2 { font-size: 10px; margin: 1px 0; }");
                            html.append(".rs-info p { margin: 1px 0; word-wrap: break-word; }");
                
                            html.append(".report-info { margin: 10px 0; font-size: 11px; }");
                            html.append(".report-info h3 { font-size: 12px; text-align: center; text-decoration: underline; }");
                            html.append("table { width: 100%; border-collapse: collapse; font-size: 8px; margin-top: 10px; }");
                            html.append("th, td { border: 1px solid #000; padding: 2px 3px; vertical-align: top; }");
                            html.append("th { background-color: #f0f0f0; font-weight: bold; text-align: center; }");
                            html.append(".no-col { width: 20px; text-align: center; }");
                            html.append(".date-col { width: 60px; }");
                            html.append(".name-col { width: 80px; }");
                            html.append("@media print { body { margin: 0; } .no-print { display: none; } }");
                            html.append("</style>");
                            html.append("</head><body>");

                            // Header with Logo
                            html.append("<div class='header'>");
                
                            // Logo section
                            html.append("<div class='logo-section'>");
                            if(!logoBase64.isEmpty()) {
                                html.append("<img src='data:image/png;base64,").append(logoBase64).append("' alt='Logo'>");
                            }
                            html.append("</div>");
                
                            // Hospital info section
                            html.append("<div class='hospital-info'>");
                            html.append("<h1>PT KALIMANTAN MEDIKA NUSANTARA</h1>");
                            html.append("</div>");
                
                            // RS Info section (sesuai contoh header)
                            html.append("<div class='rs-info'>");
                            html.append("<h1>").append(akses.getnamars()).append("</h1>");
                            html.append("<h2>").append(akses.getalamatrs()).append("</h2>");
                            html.append("<p>Telp: ").append(akses.getkontakrs()).append("</p>");
                            html.append("<p>Email: ").append(akses.getemailrs()).append("</p>");
                            html.append("<p>").append(akses.getkabupatenrs()).append(", ").append(akses.getpropinsirs()).append("</p>");
                            html.append("</div>");
                
                            html.append("</div>");

                            // Info Report
                            html.append("<div class='report-info'>");
                            html.append("<h3>LAPORAN DATA RUJUKAN PASIEN</h3>");
                            html.append("<p>Periode: ").append(DTPCari1.getSelectedItem()).append(" s/d ").append(DTPCari2.getSelectedItem()).append("</p>");
                            html.append("<p>Dicetak: ").append(new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date())).append("</p>");
                            html.append("<p>Total Data: ").append(tabMode.getRowCount()).append(" record</p>");
                            if(!TCari.getText().trim().isEmpty()) {
                                html.append("<p>Filter: ").append(TCari.getText().trim()).append("</p>");
                            }
                            html.append("</div>");

                            // Table
                            html.append("<table>");
                            html.append("<thead><tr>");
                            html.append("<th class='no-col'>No</th>");
                            html.append("<th>No. Rujuk</th>");
                            html.append("<th>No. Rawat</th>");
                            html.append("<th>No. RM</th>");
                            html.append("<th class='name-col'>Nama Pasien</th>");
                            html.append("<th class='date-col'>Tgl Rujuk</th>");
                            html.append("<th>Jam</th>");
                            html.append("<th>Tempat Rujuk</th>");
                            html.append("<th>Jenis Bayar</th>");
                            html.append("<th>Transportasi</th>");
                            html.append("<th>Diagnosa Utama</th>");
                            html.append("<th class='name-col'>Dokter</th>");
                            html.append("<th class='name-col'>Petugas</th>");
                            html.append("</tr></thead><tbody>");

                            // Data rows
                            for(int i = 0; i < tabMode.getRowCount(); i++) {
                                html.append("<tr>");
                                html.append("<td class='no-col'>").append(i + 1).append("</td>");
                                html.append("<td>").append(tabMode.getValueAt(i, 0) != null ? tabMode.getValueAt(i, 0).toString() : "").append("</td>"); // no_surat_rujuk
                                html.append("<td>").append(tabMode.getValueAt(i, 1) != null ? tabMode.getValueAt(i, 1).toString() : "").append("</td>"); // no_rawat
                                html.append("<td>").append(tabMode.getValueAt(i, 2) != null ? tabMode.getValueAt(i, 2).toString() : "").append("</td>"); // no_rkm_medis
                                html.append("<td>").append(tabMode.getValueAt(i, 3) != null ? tabMode.getValueAt(i, 3).toString() : "").append("</td>"); // nm_pasien
                                html.append("<td>").append(tabMode.getValueAt(i, 4) != null ? tabMode.getValueAt(i, 4).toString() : "").append("</td>"); // tgl_rujuk
                                html.append("<td>").append(tabMode.getValueAt(i, 5) != null ? tabMode.getValueAt(i, 5).toString() : "").append("</td>"); // jam
                                html.append("<td>").append(tabMode.getValueAt(i, 6) != null ? tabMode.getValueAt(i, 6).toString() : "").append("</td>"); // rujuk_ke
                                html.append("<td>").append(tabMode.getValueAt(i, 7) != null ? tabMode.getValueAt(i, 7).toString() : "").append("</td>"); // jenis_bayar
                                html.append("<td>").append(tabMode.getValueAt(i, 11) != null ? tabMode.getValueAt(i, 11).toString() : "").append("</td>"); // ambulance
                                html.append("<td>").append(tabMode.getValueAt(i, 13) != null ? tabMode.getValueAt(i, 13).toString() : "").append("</td>"); // keterangan_diagnosa
                                html.append("<td>").append(tabMode.getValueAt(i, 46) != null ? tabMode.getValueAt(i, 46).toString() : "").append("</td>"); // nm_dokter
                                html.append("<td>").append(tabMode.getValueAt(i, 48) != null ? tabMode.getValueAt(i, 48).toString() : "").append("</td>"); // nama_petugas
                                html.append("</tr>");
                            }

                            html.append("</tbody></table>");
                            html.append("</body></html>");

                            // Write HTML to temp file
                            String fileName = System.getProperty("java.io.tmpdir") + "laporan_rujukan_" + System.currentTimeMillis() + ".html";
                            java.nio.file.Files.write(java.nio.file.Paths.get(fileName), html.toString().getBytes("UTF-8"));

                            // Open in browser
                            java.awt.Desktop.getDesktop().browse(java.net.URI.create("file:///" + fileName.replace("\\", "/")));

                        } catch (Exception e) {
                            System.out.println("Error generating HTML report: " + e);
                            JOptionPane.showMessageDialog(null, "Error saat membuat laporan: " + e.getMessage());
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

    private void DTPRujukKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPRujukKeyPressed
        Valid.pindah(evt,TNoRj,CmbJam);
}//GEN-LAST:event_DTPRujukKeyPressed

    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbObatMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbObatMouseClicked

private void KdDokKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KdDokKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnDokterActionPerformed(null);
        }else{            
            Valid.pindah(evt,ktrujuk,Transportasi);
        }
}//GEN-LAST:event_KdDokKeyPressed

private void btnDokterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDokterActionPerformed
        if (dokter == null || !dokter.isDisplayable()) {
            dokter=new DlgCariDokter(null,false);
            dokter.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            dokter.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if(dokter.getTable().getSelectedRow()!= -1){        
                         KdDok.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),0).toString());
                         TDokter.setText(dokter.getTable().getValueAt(dokter.getTable().getSelectedRow(),1).toString());
                    }  
                    btnDokter.requestFocus();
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
}//GEN-LAST:event_btnDokterActionPerformed

    private void MnSuratRujukanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnSuratRujukanActionPerformed
        if (tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, data sudah habis...!!!");
            TCari.requestFocus();
        } else if (tbObat.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(null, "Maaf, Silahkan pilih data rujukan terlebih dahulu...!!!");
            tbObat.requestFocus();
        } else {
            Map<String, Object> param = new HashMap<>();

            // Parameter rumah sakit
            param.put("namars", akses.getnamars());
            param.put("alamatrs", akses.getalamatrs());
            param.put("kotars", akses.getkabupatenrs());
            param.put("propinsirs", akses.getpropinsirs());
            param.put("kontakrs", akses.getkontakrs());
            param.put("emailrs", akses.getemailrs());
            param.put("logo", Sequel.cariGambar("select setting.logo from setting"));

            // Parameter data rujukan dari tabel yang dipilih
            int selectedRow = tbObat.getSelectedRow();
            param.put("no_surat_rujuk", tbObat.getValueAt(selectedRow, 0).toString());
            param.put("no_rawat", tbObat.getValueAt(selectedRow, 1).toString());
            param.put("no_rkm_medis", tbObat.getValueAt(selectedRow, 2).toString());
            param.put("nm_pasien", tbObat.getValueAt(selectedRow, 3).toString());
            //param.put("tgl_rujuk", tbObat.getValueAt(selectedRow, 4).toString());
            param.put("jam", tbObat.getValueAt(selectedRow, 5).toString());
            param.put("rujuk_ke", tbObat.getValueAt(selectedRow, 6).toString());
            param.put("jenis_bayar", tbObat.getValueAt(selectedRow, 7).toString());
            param.put("alasan_rujuk", tbObat.getValueAt(selectedRow, 8).toString());
            param.put("kat_rujuk", tbObat.getValueAt(selectedRow, 9).toString());
            param.put("keterangan", tbObat.getValueAt(selectedRow, 10).toString());
            param.put("ambulance", tbObat.getValueAt(selectedRow, 11).toString());
            param.put("keterangan_transportasi", tbObat.getValueAt(selectedRow, 12).toString());
            param.put("diagnosa", tbObat.getValueAt(selectedRow, 13).toString()); // keterangan_diagnosa
            param.put("diagnosa_sekunder1", tbObat.getValueAt(selectedRow, 14).toString());
            param.put("diagnosa_sekunder2", tbObat.getValueAt(selectedRow, 15).toString());
            param.put("diagnosa_sekunder3", tbObat.getValueAt(selectedRow, 16).toString());
            param.put("diagnosa_sekunder4", tbObat.getValueAt(selectedRow, 17).toString());

            // Parameter vital sign
            param.put("suhu", tbObat.getValueAt(selectedRow, 18).toString());
            param.put("tensi", tbObat.getValueAt(selectedRow, 19).toString());
            param.put("bb", tbObat.getValueAt(selectedRow, 20).toString());
            param.put("tb", tbObat.getValueAt(selectedRow, 21).toString());
            param.put("rr", tbObat.getValueAt(selectedRow, 22).toString());
            param.put("nadi", tbObat.getValueAt(selectedRow, 23).toString());
            param.put("spo2", tbObat.getValueAt(selectedRow, 24).toString());
            param.put("gcs", tbObat.getValueAt(selectedRow, 25).toString());
            param.put("kesadaran", tbObat.getValueAt(selectedRow, 26).toString());
            param.put("alergi", tbObat.getValueAt(selectedRow, 27).toString());
            param.put("status_nyeri", tbObat.getValueAt(selectedRow, 28).toString());

            // Parameter pemeriksaan
            param.put("keluhan_utama", tbObat.getValueAt(selectedRow, 29).toString());
            param.put("pemeriksaan_fisik", tbObat.getValueAt(selectedRow, 30).toString());
            param.put("jalannya_penyakit", tbObat.getValueAt(selectedRow, 31).toString());
            param.put("hasil_radiologi", tbObat.getValueAt(selectedRow, 32).toString());
            param.put("hasil_lab", tbObat.getValueAt(selectedRow, 33).toString());
            param.put("hasil_ekg", tbObat.getValueAt(selectedRow, 34).toString());
            param.put("tindakan_operasi", tbObat.getValueAt(selectedRow, 35).toString());
            param.put("obat_obatan", tbObat.getValueAt(selectedRow, 36).toString());
            param.put("peralatan", tbObat.getValueAt(selectedRow, 37).toString());
            param.put("kondisi_selama_rujuk", tbObat.getValueAt(selectedRow, 38).toString());

            // Parameter pendamping
            param.put("nama_pendamping", tbObat.getValueAt(selectedRow, 39).toString());
            param.put("alamat_pendamping", tbObat.getValueAt(selectedRow, 40).toString());
            param.put("notelp_pendamping", tbObat.getValueAt(selectedRow, 41).toString());

            // Parameter rumah sakit rujukan
            param.put("nama_petugas_rs_rujukan", tbObat.getValueAt(selectedRow, 42).toString());
            param.put("ruang_poli", tbObat.getValueAt(selectedRow, 43).toString());
            param.put("keterangan_konfirmasi", tbObat.getValueAt(selectedRow, 44).toString());

            // Parameter dokter dan petugas
            param.put("kd_dokter", tbObat.getValueAt(selectedRow, 45).toString());
            param.put("nm_dokter", tbObat.getValueAt(selectedRow, 46).toString());
            param.put("kd_petugas", tbObat.getValueAt(selectedRow, 47).toString());
            param.put("nama_petugas", tbObat.getValueAt(selectedRow, 48).toString());
            param.put("no_rujuk", tbObat.getValueAt(selectedRow, 49).toString());

            // Parameter tanda tangan elektronik dokter
            String fingerDokter = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                                                 tbObat.getValueAt(selectedRow, 45).toString()); // menggunakan kd_dokter

            param.put("finger_dokter", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + 
                                      "\nDitandatangani secara elektronik oleh " + tbObat.getValueAt(selectedRow, 46).toString() + 
                                      "\nID " + (fingerDokter.equals("") ? tbObat.getValueAt(selectedRow, 45).toString() : fingerDokter) + 
                                      "\n" + tbObat.getValueAt(selectedRow, 4).toString()); // tanggal rujuk

            // Parameter tanda tangan elektronik petugas
            String fingerPetugas = Sequel.cariIsi("select sha1(sidikjari.sidikjari) from sidikjari inner join pegawai on pegawai.id=sidikjari.id where pegawai.nik=?", 
                                                  tbObat.getValueAt(selectedRow, 47).toString()); // menggunakan kd_petugas

            param.put("finger_petugas", "Dikeluarkan di " + akses.getnamars() + ", Kabupaten/Kota " + akses.getkabupatenrs() + 
                                       "\nDitandatangani secara elektronik oleh " + tbObat.getValueAt(selectedRow, 48).toString() + 
                                       "\nID " + (fingerPetugas.equals("") ? tbObat.getValueAt(selectedRow, 47).toString() : fingerPetugas) + 
                                       "\n" + tbObat.getValueAt(selectedRow, 4).toString()); // tanggal rujuk

            // Parameter backward compatibility (jika masih ada yang menggunakan parameter lama)
            param.put("finger", param.get("finger_dokter"));

            // Generate laporan
            Valid.MyReportqry("rptSuratRujukan.jasper", "report", "::[ Surat Rujukan ]::", 
                            "select rujuk.*, " +
                            "rujuk.tgl_rujuk as tgl_rujuk, " +
                            "reg_periksa.tgl_registrasi as tgl_masuk, " +
                            "reg_periksa.jam_reg as jam_masuk, " +
                            "pasien.*, " +
                            "pasien.tmp_lahir as tempat_lahir, " +
                            "pasien.tgl_lahir as tanggal_lahir, " +
                            "CASE pasien.jk WHEN 'L' THEN 'Laki-laki' WHEN 'P' THEN 'Perempuan' ELSE pasien.jk END as JenisKelamin, " +
                            "dokter.*, " +
                            "dokter.no_ijn_praktek AS no_ijin_praktek, " +
                            "petugas.* " +
                            "from rujuk " +
                            "inner join reg_periksa on rujuk.no_rawat=reg_periksa.no_rawat " +
                            "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                            "inner join dokter on rujuk.kd_dokter=dokter.kd_dokter " +
                            "inner join petugas on rujuk.kd_petugas=petugas.nip " +
                            "where rujuk.no_surat_rujuk='" + tbObat.getValueAt(selectedRow, 0).toString() + "'",
                            param);
        }
    }//GEN-LAST:event_MnSuratRujukanActionPerformed

    private void CmbJamKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CmbJamKeyPressed
        Valid.pindah(evt,DTPRujuk,CmbMenit);
    }//GEN-LAST:event_CmbJamKeyPressed

    private void CmbMenitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CmbMenitKeyPressed
        Valid.pindah(evt,CmbJam,CmbDetik);
    }//GEN-LAST:event_CmbMenitKeyPressed

    private void TransportasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TransportasiKeyPressed
        Valid.pindah(evt,KdDok,BtnSimpan);
    }//GEN-LAST:event_TransportasiKeyPressed

    private void ChkInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkInputActionPerformed
        isForm();
    }//GEN-LAST:event_ChkInputActionPerformed

    private void CmbDetikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CmbDetikKeyPressed
        Valid.pindah(evt,CmbMenit,TTmpRujuk);
    }//GEN-LAST:event_CmbDetikKeyPressed

    private void ktrujukKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ktrujukKeyPressed
        Valid.pindah(evt,TDiagnosaUtama,KdDok);
    }//GEN-LAST:event_ktrujukKeyPressed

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

    
    private void btnDiagnosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaActionPerformed
        bukaDialogDiagnosa(TDiagnosaUtama);
    }//GEN-LAST:event_btnDiagnosaActionPerformed

    private void btnDiagnosaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaKeyPressed
        Valid.pindah(evt,JenisBayar,ktrujuk);
    }//GEN-LAST:event_btnDiagnosaKeyPressed

    private void KeluhanUtamaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KeluhanUtamaKeyPressed
        Valid.pindah(evt,Nyeri,PemeriksaanFisik);
    }//GEN-LAST:event_KeluhanUtamaKeyPressed

    private void PemeriksaanFisikKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PemeriksaanFisikKeyPressed
        Valid.pindah(evt,KeluhanUtama,JalannyaPenyakit);
    }//GEN-LAST:event_PemeriksaanFisikKeyPressed

    private void BtnDokter1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter1ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            carikeluhan.setNoRawat(TNoRw.getText());
            carikeluhan.tampil();
            carikeluhan.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            carikeluhan.setLocationRelativeTo(internalFrame1);
            carikeluhan.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter1ActionPerformed

    private void BtnDokter5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter5ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            caripemeriksaan.setNoRawat(TNoRw.getText());
            caripemeriksaan.tampil();
            caripemeriksaan.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            caripemeriksaan.setLocationRelativeTo(internalFrame1);
            caripemeriksaan.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter5ActionPerformed

    private void JalannyaPenyakitKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JalannyaPenyakitKeyPressed
        Valid.pindah2(evt,PemeriksaanFisik,PemeriksaanRad);
    }//GEN-LAST:event_JalannyaPenyakitKeyPressed

    private void BtnDokter6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter6ActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        RMRiwayatPerawatan resume=new RMRiwayatPerawatan(null,true);
        resume.setNoRm(TNoRM.getText(),TPasien.getText());
        resume.setSize(internalFrame1.getWidth(),internalFrame1.getHeight());
        resume.setLocationRelativeTo(internalFrame1);
        resume.setVisible(true);
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnDokter6ActionPerformed

    private void PemeriksaanRadKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PemeriksaanRadKeyPressed
        Valid.pindah2(evt,JalannyaPenyakit,HasilLaborat);
    }//GEN-LAST:event_PemeriksaanRadKeyPressed

    private void HasilLaboratKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HasilLaboratKeyPressed
        Valid.pindah2(evt,PemeriksaanRad,TindakanSelamaDiRS);
    }//GEN-LAST:event_HasilLaboratKeyPressed

    private void BtnDokter2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter2ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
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
            carilaborat.setNoRawat(TNoRw.getText());
            carilaborat.tampil();
            carilaborat.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            carilaborat.setLocationRelativeTo(internalFrame1);
            carilaborat.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter3ActionPerformed

    private void BtnDokter16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter16ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            caritindakan.setNoRawat(TNoRw.getText());
            caritindakan.tampil();
            caritindakan.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            caritindakan.setLocationRelativeTo(internalFrame1);
            caritindakan.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter16ActionPerformed

    private void TindakanSelamaDiRSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TindakanSelamaDiRSKeyPressed
        Valid.pindah2(evt,HasilLaborat,ObatSelamaDiRS);
    }//GEN-LAST:event_TindakanSelamaDiRSKeyPressed

    private void BtnDokter20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnDokter20ActionPerformed
        if(TNoRw.getText().equals("")&&TNoRM.getText().equals("")){
            JOptionPane.showMessageDialog(null,"Pasien masih kosong...!!!");
        }else{
            cariobat.setNoRawat(TNoRw.getText());
            cariobat.tampil();
            cariobat.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
            cariobat.setLocationRelativeTo(internalFrame1);
            cariobat.setVisible(true);
        }
    }//GEN-LAST:event_BtnDokter20ActionPerformed

    private void ObatSelamaDiRSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ObatSelamaDiRSKeyPressed
        Valid.pindah(evt, TindakanSelamaDiRS, PeralatanTerpasang);
    }//GEN-LAST:event_ObatSelamaDiRSKeyPressed

    private void TSuhuKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TSuhuKeyPressed
        Valid.pindah(evt, TDiagnosaS4, TTensi);
    }//GEN-LAST:event_TSuhuKeyPressed

    private void TTensiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TTensiKeyPressed
        Valid.pindah(evt, TSuhu, TBerat);
    }//GEN-LAST:event_TTensiKeyPressed

    private void TTinggiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TTinggiKeyPressed
        Valid.pindah(evt, TBerat, TRespirasi);
    }//GEN-LAST:event_TTinggiKeyPressed

    private void TRespirasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TRespirasiKeyPressed
        Valid.pindah(evt, TTinggi, TNadi);
    }//GEN-LAST:event_TRespirasiKeyPressed

    private void TBeratKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TBeratKeyPressed
        Valid.pindah(evt, TTensi, TTinggi);
    }//GEN-LAST:event_TBeratKeyPressed

    private void TNadiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNadiKeyPressed
        Valid.pindah(evt, TRespirasi, SpO2);
    }//GEN-LAST:event_TNadiKeyPressed

    private void TGCSKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TGCSKeyPressed
        Valid.pindah(evt, TNadi, cmbKesadaran);
    }//GEN-LAST:event_TGCSKeyPressed

    private void cmbKesadaranKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cmbKesadaranKeyPressed
        Valid.pindah(evt, TGCS, Alergi);
    }//GEN-LAST:event_cmbKesadaranKeyPressed

    private void SpO2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SpO2KeyPressed
        Valid.pindah(evt, TNadi, TGCS);
    }//GEN-LAST:event_SpO2KeyPressed

    private void AlasanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlasanKeyPressed
        Valid.pindah(evt, JenisBayar, ktrujuk);// TODO add your handling code here:
    }//GEN-LAST:event_AlasanKeyPressed

    private void NIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NIPKeyPressed
        Valid.pindah(evt, btnDokter, btnPetugas);// TODO add your handling code here:
    }//GEN-LAST:event_NIPKeyPressed

    private void NamaPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaPetugasKeyPressed
        Valid.pindah(evt, TDokter, TTmpRujuk);// TODO add your handling code here:
    }//GEN-LAST:event_NamaPetugasKeyPressed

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

    private void KetAlasanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KetAlasanKeyPressed
        Valid.pindah(evt,ktrujuk,Transportasi);// TODO add your handling code here:
    }//GEN-LAST:event_KetAlasanKeyPressed

    private void KetTransportasiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KetTransportasiKeyPressed
        Valid.pindah(evt,Transportasi,TDiagnosaUtama);// TODO add your handling code here:
    }//GEN-LAST:event_KetTransportasiKeyPressed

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

    private void btnDiagnosaSekunder2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder2ActionPerformed
        bukaDialogDiagnosa(TDiagnosaS2);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder2ActionPerformed

    private void btnDiagnosaSekunder2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder2KeyPressed
        Valid.pindah(evt,btnDiagnosaSekunder1,btnDiagnosaSekunder3);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder2KeyPressed

    private void TDiagnosaS4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TDiagnosaS4KeyPressed
        Valid.pindah(evt,TDiagnosaS3,TSuhu);// TODO add your handling code here:
    }//GEN-LAST:event_TDiagnosaS4KeyPressed

    private void btnDiagnosaSekunder4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder4ActionPerformed
        bukaDialogDiagnosa(TDiagnosaS4);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder4ActionPerformed

    private void btnDiagnosaSekunder4KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnDiagnosaSekunder4KeyPressed
        Valid.pindah(evt,btnDiagnosaSekunder3,ambildata);// TODO add your handling code here:
    }//GEN-LAST:event_btnDiagnosaSekunder4KeyPressed

    private void HasilEKGKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_HasilEKGKeyPressed
        Valid.pindah(evt,HasilLaborat,TindakanSelamaDiRS);// TODO add your handling code here:
    }//GEN-LAST:event_HasilEKGKeyPressed

    private void AlergiKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlergiKeyPressed
         Valid.pindah(evt,cmbKesadaran,Nyeri);// TODO add your handling code here:
    }//GEN-LAST:event_AlergiKeyPressed

    private void PetugasRSTujuanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PetugasRSTujuanKeyPressed
        Valid.pindah(evt,NoTelp,RuangRSRujukan);// TODO add your handling code here:
    }//GEN-LAST:event_PetugasRSTujuanKeyPressed

    private void RuangRSRujukanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_RuangRSRujukanKeyPressed
        Valid.pindah(evt,PetugasRSTujuan,KetRSRujukan);// TODO add your handling code here:
    }//GEN-LAST:event_RuangRSRujukanKeyPressed

    private void NamaPJKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NamaPJKeyPressed
        Valid.pindah(evt,CatatanPerjalanan,AlamatPj);
    }//GEN-LAST:event_NamaPJKeyPressed

    private void AlamatPjKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_AlamatPjKeyPressed
        Valid.pindah(evt,NamaPJ,NoTelp);
    }//GEN-LAST:event_AlamatPjKeyPressed

    private void NoTelpKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoTelpKeyPressed
        Valid.pindah(evt,AlamatPj,PetugasRSTujuan);
    }//GEN-LAST:event_NoTelpKeyPressed

    private void PeralatanTerpasangKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_PeralatanTerpasangKeyPressed
        Valid.pindah(evt,ObatSelamaDiRS,PetugasRSTujuan);// TODO add your handling code here:
    }//GEN-LAST:event_PeralatanTerpasangKeyPressed

    private void ambildataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ambildataActionPerformed
        if (ambildata.isSelected()) {
        // Ambil data dari database sesuai status_lanjut
            try {
                String noRawat = TNoRw.getText();
                String statusLanjut = Sequel.cariIsi("SELECT status_lanjut FROM reg_periksa WHERE no_rawat = ?", noRawat);
                String sumberTabel = "";

                if (statusLanjut.equalsIgnoreCase("Ranap")) {
                    sumberTabel = "pemeriksaan_ranap";
                } else if (statusLanjut.equalsIgnoreCase("Ralan")) {
                    sumberTabel = "pemeriksaan_ralan";
                } else {
                    JOptionPane.showMessageDialog(null, "Status perawatan tidak dikenali untuk no. rawat ini.");
                    ambildata.setSelected(false);
                    return;
                }

                String sql = "SELECT * FROM " + sumberTabel + " WHERE no_rawat = ? ORDER BY tgl_perawatan DESC, jam_rawat DESC LIMIT 1";
                PreparedStatement ps = koneksi.prepareStatement(sql);
                ps.setString(1, noRawat);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    TSuhu.setText(rs.getString("suhu_tubuh"));
                    TTensi.setText(rs.getString("tensi"));
                    TNadi.setText(rs.getString("nadi"));
                    TRespirasi.setText(rs.getString("respirasi"));
                    TTinggi.setText(rs.getString("tinggi"));
                    TBerat.setText(rs.getString("berat"));
                    SpO2.setText(rs.getString("spo2"));
                    TGCS.setText(rs.getString("gcs"));
                    cmbKesadaran.setSelectedItem(rs.getString("kesadaran"));
                    Alergi.setText(rs.getString("Alergi"));
                    
                } else {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan di tabel " + sumberTabel + "!");
                    ambildata.setSelected(false);
                }

                rs.close();
                ps.close();
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            }
        } else {
            // Bersihkan data jika checkbox tidak dicentang
            TSuhu.setText("");
            TTensi.setText("");
            TNadi.setText("");
            TRespirasi.setText("");
            TTinggi.setText("");
            TBerat.setText("");
            SpO2.setText("");
            TGCS.setText("");
            cmbKesadaran.setSelectedIndex(0);
            Alergi.setText("");
        }
    }//GEN-LAST:event_ambildataActionPerformed

    private void NyeriKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NyeriKeyPressed
        Valid.pindah(evt,Alergi,KeluhanUtama);// TODO add your handling code here:
    }//GEN-LAST:event_NyeriKeyPressed

    private void CatatanPerjalananKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_CatatanPerjalananKeyPressed
        Valid.pindah(evt,PeralatanTerpasang,NamaPJ);// TODO add your handling code here:
    }//GEN-LAST:event_CatatanPerjalananKeyPressed

    private void ambildata1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ambildata1ActionPerformed
        if (ambildata1.isSelected()) {
            // Ambil data dari database
            try {
                String sql = "SELECT * FROM surat_persetujuan_rawat_inap WHERE no_rawat = ?";
                PreparedStatement ps = koneksi.prepareStatement(sql);
                ps.setString(1, TNoRw.getText()); // Ambil nomor rawat dari textbox
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Ambil data dari hasil query                    
                    NamaPJ.setText(rs.getString("nama_pj"));
                    AlamatPj.setText(rs.getString("alamatpj"));
                    NoTelp.setText(rs.getString("no_telppj"));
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
            AlamatPj.setText("");
            NoTelp.setText("");            
        }
    }//GEN-LAST:event_ambildata1ActionPerformed

    private void btnPenjabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPenjabActionPerformed
        //penjab.onCari();
        penjab.isCek();
        penjab.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        penjab.setLocationRelativeTo(internalFrame1);
        penjab.setVisible(true);
    }//GEN-LAST:event_btnPenjabActionPerformed

    private void JenisBayarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_JenisBayarKeyPressed
        Valid.pindah(evt,TTmpRujuk,TDiagnosaUtama);
    }//GEN-LAST:event_JenisBayarKeyPressed

    private void DTPRujukItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPRujukItemStateChanged
        try{
        autoNomor();
        } catch (Exception e) {
        }// TODO add your handling code here:
    }//GEN-LAST:event_DTPRujukItemStateChanged

    private void NoSEPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NoSEPKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_NoSEPKeyPressed

    private void ambildata2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ambildata2ActionPerformed
        // Cek apakah checkbox dicentang atau tidak
        if (ambildata2.isSelected()) {
            // Jika dicentang, ambil data
            try {
                // Validasi input
                if (TNoRw.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Nomor Rawat tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    ambildata2.setSelected(false); // Uncheck checkbox jika validasi gagal
                    return;
                }

                // Step 1: Ambil no_sep dari tabel bridging_sep berdasarkan no_rawat
                String noSep = "";
                try {
                    ps = koneksi.prepareStatement("SELECT no_sep FROM bridging_sep WHERE no_rawat = ?");
                    ps.setString(1, TNoRw.getText().trim());
                    rs = ps.executeQuery();

                    if (rs.next()) {
                        noSep = rs.getString("no_sep");
                    } else {
                        JOptionPane.showMessageDialog(null, "Data SEP tidak ditemukan untuk No. Rawat: " + TNoRw.getText(), 
                            "Informasi", JOptionPane.INFORMATION_MESSAGE);
                        ambildata2.setSelected(false); // Uncheck checkbox jika data tidak ditemukan
                        return;
                    }
                } catch (Exception e) {
                    System.out.println("Error saat mengambil no_sep: " + e);
                    JOptionPane.showMessageDialog(null, "Gagal mengambil data SEP: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ambildata2.setSelected(false); // Uncheck checkbox jika error
                    return;
                } finally {
                    if (rs != null) rs.close();
                    if (ps != null) ps.close();
                }

                // Step 2: Ambil no_rujukan dan nama_diagRujukan dari tabel bridging_rujukan_bpjs berdasarkan no_sep
                if (!noSep.isEmpty()) {
                    try {
                        ps = koneksi.prepareStatement("SELECT no_rujukan, nama_diagRujukan FROM bridging_rujukan_bpjs WHERE no_sep = ?");
                        ps.setString(1, noSep);
                        rs = ps.executeQuery();

                        if (rs.next()) {
                            // Mengisi textbox dengan data yang ditemukan
                            NoSEP.setText(rs.getString("no_rujukan") != null ? rs.getString("no_rujukan") : "");
                            TDiagnosaUtama.setText(rs.getString("nama_diagRujukan") != null ? rs.getString("nama_diagRujukan") : "");

                            JOptionPane.showMessageDialog(null, "Data berhasil diambil!", 
                                "Sukses", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null, "Data rujukan BPJS tidak ditemukan untuk No. SEP: " + noSep, 
                                "Informasi", JOptionPane.INFORMATION_MESSAGE);

                            // Reset textbox jika data tidak ditemukan
                            NoSEP.setText("");
                            TDiagnosaUtama.setText("");
                            ambildata2.setSelected(false); // Uncheck checkbox jika data tidak ditemukan
                        }

                    } catch (Exception e) {
                        System.out.println("Error saat mengambil data rujukan: " + e);
                        JOptionPane.showMessageDialog(null, "Gagal mengambil data rujukan: " + e.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                        ambildata2.setSelected(false); // Uncheck checkbox jika error
                    } finally {
                        if (rs != null) rs.close();
                        if (ps != null) ps.close();
                    }
                }

            } catch (Exception e) {
                System.out.println("Error umum pada ambildata2: " + e);
                JOptionPane.showMessageDialog(null, "Terjadi kesalahan: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                ambildata2.setSelected(false); // Uncheck checkbox jika error
            }

        } else {
            // Jika tidak dicentang, bersihkan textbox
            NoSEP.setText("");
            TDiagnosaUtama.setText("");

            JOptionPane.showMessageDialog(null, "Data textbox telah dibersihkan!", 
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_ambildata2ActionPerformed

    private void btnPPKRujukan1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPPKRujukan1ActionPerformed
        pilihan=1;
        faskes.setSize(internalFrame1.getWidth()-20,internalFrame1.getHeight()-20);
        faskes.setLocationRelativeTo(internalFrame1);
        faskes.setVisible(true);
    }//GEN-LAST:event_btnPPKRujukan1ActionPerformed

    private void btnPPKRujukan1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPPKRujukan1KeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPPKRujukan1KeyPressed

    private void BtnSaranaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSaranaActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // Ambil data dari field yang tersedia
        String kodeFaskes = KdPpkRujukan1.getText();
        String namaFaskes = NmPpkRujukan1.getText();

        // Validasi sederhana jika perlu
        if (kodeFaskes.trim().isEmpty() || namaFaskes.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Pastikan Kode PPK dan Nama PPK Rujukan telah diisi.",
                "Validasi", JOptionPane.WARNING_MESSAGE);
            this.setCursor(Cursor.getDefaultCursor());
            return;
        }

        // Panggil form dan set parameter awal        
        sarana.setFaskes(kodeFaskes, namaFaskes);
        sarana.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        sarana.setLocationRelativeTo(internalFrame1);
        sarana.setVisible(true);

        this.setCursor(Cursor.getDefaultCursor());// TODO add your handling code here:
    }//GEN-LAST:event_BtnSaranaActionPerformed

    private void BtnSpesialisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSpesialisActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        // Ambil data dari field yang tersedia
        String kodeFaskes = KdPpkRujukan1.getText();
        String namaFaskes = NmPpkRujukan1.getText();
        Date tglRujukan = TanggalRujukKeluar.getDate();

        // Validasi sederhana jika perlu
        if (kodeFaskes.trim().isEmpty() || namaFaskes.trim().isEmpty() || tglRujukan == null) {
            JOptionPane.showMessageDialog(null,
                "Pastikan Kode PPK, Nama PPK, dan Tanggal telah diisi.",
                "Validasi", JOptionPane.WARNING_MESSAGE);
            this.setCursor(Cursor.getDefaultCursor());
            return;
        }

        // Gunakan instance poli yang sudah ada
        poli.setFaskes(kodeFaskes, namaFaskes, tglRujukan);
        poli.setSize(internalFrame1.getWidth() - 20, internalFrame1.getHeight() - 20);
        poli.setLocationRelativeTo(internalFrame1);
        poli.setVisible(true);

        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnSpesialisActionPerformed

    private void button1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_button1ActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)); 
        WindowRujukan.setLocationRelativeTo(internalFrame1);
        WindowRujukan.setVisible(true);
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_button1ActionPerformed

    private void BtnCopyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCopyActionPerformed
        String poli       = NmPoli.getText().trim();
        String ppk        = NmPpkRujukan1.getText().trim();
        String fasilitas  = NmSarana.getText().trim(); // ambil dari NmSarana

        // Kalau dua-duanya kosong → tampilkan pesan dan keluar
        if (poli.isEmpty() && ppk.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Tidak ada data yang dicopy.",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (!poli.isEmpty() && ppk.isEmpty()) {
            // Hanya poli
            TTmpRujuk.setText(poli);
        } else if (poli.isEmpty() && !ppk.isEmpty()) {
            // Hanya ppk
            TTmpRujuk.setText(ppk);
        } else {
            // Dua-duanya ada
            TTmpRujuk.setText("POLI " + poli + " di " + ppk);
        }

        // Set fasilitas ke KetAlasan
        if (!fasilitas.isEmpty()) {
            KetAlasan.setText(fasilitas);
        }
    }//GEN-LAST:event_BtnCopyActionPerformed

    private void BtnCleanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCleanActionPerformed
        emptTeksRujukan();
    }//GEN-LAST:event_BtnCleanActionPerformed

    private void BtnCloseIn5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCloseIn5ActionPerformed
        emptTeksRujukan();
        WindowRujukan.dispose();
    }//GEN-LAST:event_BtnCloseIn5ActionPerformed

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
            DlgRujuk dialog = new DlgRujuk(new javax.swing.JFrame(), true);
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
    private widget.TextBox AlamatPj;
    private widget.ComboBox Alasan;
    private widget.TextBox Alergi;
    private widget.editorpane LoadHTML;
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnClean;
    private widget.Button BtnCloseIn5;
    private widget.Button BtnCopy;
    private widget.Button BtnDokter1;
    private widget.Button BtnDokter16;
    private widget.Button BtnDokter2;
    private widget.Button BtnDokter20;
    private widget.Button BtnDokter3;
    private widget.Button BtnDokter5;
    private widget.Button BtnDokter6;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Button BtnSarana;
    private widget.Button BtnSimpan;
    private widget.Button BtnSpesialis;
    private widget.TextArea CatatanPerjalanan;
    private widget.CekBox ChkInput;
    private widget.CekBox ChkJln;
    private widget.ComboBox CmbDetik;
    private widget.ComboBox CmbJam;
    private widget.ComboBox CmbMenit;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Tanggal DTPRujuk;
    private widget.PanelBiasa FormInput;
    private widget.TextArea HasilEKG;
    private widget.TextArea HasilLaborat;
    private widget.TextArea JalannyaPenyakit;
    private widget.TextBox JenisBayar;
    private widget.TextBox KdDok;
    private widget.TextBox KdPoli;
    private widget.TextBox KdPpkRujukan1;
    private widget.TextBox KdSarana;
    private widget.TextArea KeluhanUtama;
    private widget.TextBox KetAlasan;
    private widget.TextArea KetRSRujukan;
    private widget.TextBox KetTransportasi;
    private widget.Label LCount;
    private javax.swing.JMenuItem MnCetakSEP;
    private javax.swing.JMenuItem MnSuratRujukan;
    private widget.TextBox NIP;
    private widget.TextBox NamaPJ;
    private widget.TextBox NamaPetugas;
    private widget.TextBox NmPoli;
    private widget.TextBox NmPpkRujukan1;
    private widget.TextBox NmSarana;
    private widget.TextBox NoSEP;
    private widget.TextBox NoTelp;
    private widget.TextBox Nyeri;
    private widget.TextArea ObatSelamaDiRS;
    private javax.swing.JPanel PanelInput;
    private widget.TextArea PemeriksaanFisik;
    private widget.TextArea PemeriksaanRad;
    private widget.TextArea PeralatanTerpasang;
    private widget.TextBox PetugasRSTujuan;
    private widget.TextBox RuangRSRujukan;
    private widget.ScrollPane Scroll;
    private widget.TextBox SpO2;
    private widget.TextBox TBerat;
    private widget.TextBox TCari;
    private widget.TextBox TDiagnosaS1;
    private widget.TextBox TDiagnosaS2;
    private widget.TextBox TDiagnosaS3;
    private widget.TextBox TDiagnosaS4;
    private widget.TextBox TDiagnosaUtama;
    private widget.TextBox TDokter;
    private widget.TextBox TGCS;
    private widget.TextBox TNadi;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRj;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.TextBox TRespirasi;
    private widget.TextBox TSuhu;
    private widget.TextBox TTensi;
    private widget.TextBox TTinggi;
    private widget.TextBox TTmpRujuk;
    private widget.Tanggal TanggalRujukKeluar;
    private widget.TextArea TindakanSelamaDiRS;
    private widget.ComboBox Transportasi;
    private javax.swing.JDialog WindowRujukan;
    private javax.swing.JCheckBox ambildata;
    private javax.swing.JCheckBox ambildata1;
    private javax.swing.JCheckBox ambildata2;
    private widget.Button btnDiagnosa;
    private widget.Button btnDiagnosaSekunder1;
    private widget.Button btnDiagnosaSekunder2;
    private widget.Button btnDiagnosaSekunder3;
    private widget.Button btnDiagnosaSekunder4;
    private widget.Button btnDokter;
    private widget.Button btnPPKRujukan1;
    private widget.Button btnPenjab;
    private widget.Button btnPetugas;
    private widget.Button button1;
    private widget.ComboBox cmbKesadaran;
    private widget.InternalFrame internalFrame1;
    private widget.InternalFrame internalFrame6;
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
    private widget.Label jLabel60;
    private widget.Label jLabel61;
    private widget.Label jLabel62;
    private widget.Label jLabel63;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private widget.Label jLabel9;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.ComboBox ktrujuk;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.ScrollPane scrollPane12;
    private widget.ScrollPane scrollPane13;
    private widget.ScrollPane scrollPane14;
    private widget.ScrollPane scrollPane15;
    private widget.ScrollPane scrollPane16;
    private widget.ScrollPane scrollPane2;
    private widget.ScrollPane scrollPane3;
    private widget.ScrollPane scrollPane4;
    private widget.ScrollPane scrollPane5;
    private widget.ScrollPane scrollPane6;
    private widget.ScrollPane scrollPane7;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            tgl = "rujuk.tgl_rujuk between '" + Valid.SetTgl(DTPCari1.getSelectedItem() + "") + "' and '" + Valid.SetTgl(DTPCari2.getSelectedItem() + "") + "'";
            sql = "SELECT rujuk.*, reg_periksa.no_rkm_medis, pasien.nm_pasien, " +
                  "dokter.nm_dokter, petugas.nama AS nama_petugas " +
                  "FROM rujuk " +
                  "INNER JOIN reg_periksa ON rujuk.no_rawat = reg_periksa.no_rawat " +
                  "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                  "INNER JOIN dokter ON rujuk.kd_dokter = dokter.kd_dokter " +
                  "INNER JOIN petugas ON rujuk.kd_petugas = petugas.nip " +
                  "WHERE " + tgl + " AND (" +
                    "rujuk.no_surat_rujuk LIKE ? OR " +
                    "rujuk.no_rawat LIKE ? OR " +
                    "reg_periksa.no_rkm_medis LIKE ? OR " +
                    "pasien.nm_pasien LIKE ? OR " +
                    "rujuk.rujuk_ke LIKE ? OR " +
                    "rujuk.keterangan_diagnosa LIKE ? OR " +
                    "dokter.nm_dokter LIKE ? OR " +
                    "petugas.nama LIKE ? OR " +
                    "rujuk.ambulance LIKE ?) " +
                    "ORDER BY rujuk.tgl_rujuk, rujuk.no_surat_rujuk";

            ps = koneksi.prepareStatement(sql);
            String keyword = "%" + TCari.getText().trim() + "%";
            for (int i = 1; i <= 9; i++) {
                ps.setString(i, keyword);
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                tabMode.addRow(new Object[]{
                    rs.getString("no_surat_rujuk"),
                    rs.getString("no_rawat"),
                    rs.getString("no_rkm_medis"),
                    rs.getString("nm_pasien"),
                    rs.getString("tgl_rujuk"),
                    rs.getString("jam"),
                    rs.getString("rujuk_ke"),
                    rs.getString("jenis_bayar"),
                    rs.getString("alasan_rujuk"),
                    rs.getString("kat_rujuk"),
                    rs.getString("keterangan"),
                    rs.getString("ambulance"),
                    rs.getString("keterangan_transportasi"),
                    rs.getString("keterangan_diagnosa"),
                    rs.getString("diagnosa_sekunder1"),
                    rs.getString("diagnosa_sekunder2"),
                    rs.getString("diagnosa_sekunder3"),
                    rs.getString("diagnosa_sekunder4"),
                    rs.getString("suhu"),
                    rs.getString("tensi"),
                    rs.getString("bb"),
                    rs.getString("tb"),
                    rs.getString("rr"),
                    rs.getString("nadi"),
                    rs.getString("spo2"),
                    rs.getString("gcs"),
                    rs.getString("kesadaran"),
                    rs.getString("alergi"),
                    rs.getString("status_nyeri"),
                    rs.getString("keluhan_utama"),
                    rs.getString("pemeriksaan_fisik"),
                    rs.getString("jalannya_penyakit"),
                    rs.getString("hasil_radiologi"),
                    rs.getString("hasil_lab"),
                    rs.getString("hasil_ekg"),
                    rs.getString("tindakan_operasi"),
                    rs.getString("obat_obatan"),
                    rs.getString("peralatan"),
                    rs.getString("kondisi_selama_rujuk"),
                    rs.getString("nama_pendamping"),
                    rs.getString("alamat_pendamping"),
                    rs.getString("notelp_pendamping"),
                    rs.getString("nama_petugas_rs_rujukan"),
                    rs.getString("ruang_poli"),
                    rs.getString("keterangan_konfirmasi"),
                    rs.getString("kd_dokter"),
                    rs.getString("nm_dokter"),
                    rs.getString("kd_petugas"),
                    rs.getString("nama_petugas"),
                    rs.getString("no_rujuk")
                });
            }
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            } catch (Exception e) {
                System.out.println("Notifikasi Close : " + e);
            }
        }
        LCount.setText("" + tabMode.getRowCount());
    }
    
     public void emptTeksRujukan() {
        // Bersihkan semua text field
        KdPoli.setText("");
        NmPoli.setText("");
        KdPpkRujukan1.setText("");
        NmPpkRujukan1.setText("");
        KdSarana.setText("");
        NmSarana.setText("");
        
        // Bersihkan juga komponen tanggal (kalau mau direset)
        TanggalRujukKeluar.setDate(new Date());        

        // Arahkan fokus ke field pertama
        KdPoli.requestFocus();
     }


    public void emptTeks() {
        TNoRj.setText("");
        TTmpRujuk.setText("");
        TDiagnosaUtama.setText("");
        TDiagnosaS1.setText("");
        TDiagnosaS2.setText("");
        TDiagnosaS3.setText("");
        TDiagnosaS4.setText("");
        TSuhu.setText("");
        TTensi.setText("");
        TBerat.setText("");
        TTinggi.setText("");
        TRespirasi.setText("");
        TNadi.setText("");
        SpO2.setText("");
        TGCS.setText("");
        cmbKesadaran.setSelectedIndex(0);
        Alergi.setText("");
        Nyeri.setText("");
        KeluhanUtama.setText("");
        PemeriksaanFisik.setText("");
        JalannyaPenyakit.setText("");
        PemeriksaanRad.setText("");
        HasilLaborat.setText("");
        HasilEKG.setText("");
        TindakanSelamaDiRS.setText("");
        ObatSelamaDiRS.setText("");
        PeralatanTerpasang.setText("");
        CatatanPerjalanan.setText("");
        NamaPJ.setText("");
        AlamatPj.setText("");
        NoTelp.setText("");
        PetugasRSTujuan.setText("");
        RuangRSRujukan.setText("");
        KetRSRujukan.setText("");
        Alasan.setSelectedIndex(0);
        ktrujuk.setSelectedIndex(0);
        KetAlasan.setText("");
        Transportasi.setSelectedIndex(0);
        KetTransportasi.setText("");
        JenisBayar.setText("");
        NoSEP.setText("");

        DTPRujuk.setDate(new Date());
        autoNomor();
        TNoRj.requestFocus();
    }
    
    private void autoNomor() { 
        bln_angka = "";
        bln_romawi = "";
        bln_angka = DTPRujuk.getSelectedItem().toString().substring(3,5);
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
        
       
        Valid.autoNomerSuratKhusus("select ifnull(MAX(CONVERT(LEFT(no_surat_rujuk,3),signed)),0), MONTH(tgl_rujuk) bln from rujuk where "
                + "tgl_rujuk like '%" + Valid.SetTgl(DTPRujuk.getSelectedItem() + "") + "%' ", "/RSPAR/SRKP" + "/" + bln_romawi + "/" + DTPRujuk.getSelectedItem().toString().substring(0,2) + "/" + DTPRujuk.getSelectedItem().toString().substring(6,10), 3, TNoRj);
        bln_angka = Sequel.cariIsi("SELECT MONTH(tgl_rujuk) bln FROM  rujuk WHERE tgl_rujuk like '%" + Valid.SetTgl(DTPRujuk.getSelectedItem() + "").substring(0, 7) + "%'");
                
    }

    public void load(String param) {
        if(! param.equals("")){
            KdDok.setText(param);   
            KdDok.setEditable(false);
            btnDokter.setEnabled(false);            
            TDokter.setText(Sequel.CariDokter(KdDok.getText()));
        }else if(param.equals("")){
            KdDok.setText("");   
            KdDok.setEditable(true);
            btnDokter.setEnabled(true);
        }
    }
    
    private void getData() {
        if(tbObat.getSelectedRow()!= -1){
            int row = tbObat.getSelectedRow();
            TNoRj.setText(tbObat.getValueAt(row, 0).toString());
            TNoRw.setText(tbObat.getValueAt(row, 1).toString());
            TNoRM.setText(tbObat.getValueAt(row, 2).toString());
            TPasien.setText(tbObat.getValueAt(row, 3).toString());
            Valid.SetTgl(DTPRujuk, tbObat.getValueAt(row, 4).toString());

            String jamRujuk = tbObat.getValueAt(row, 5).toString();
            if (jamRujuk.length() >= 8) {
                CmbJam.setSelectedItem(jamRujuk.substring(0, 2));
                CmbMenit.setSelectedItem(jamRujuk.substring(3, 5));
                CmbDetik.setSelectedItem(jamRujuk.substring(6, 8));
            }

            TTmpRujuk.setText(tbObat.getValueAt(row, 6).toString());
            JenisBayar.setText(tbObat.getValueAt(row, 7).toString());
            Alasan.setSelectedItem(tbObat.getValueAt(row, 8).toString());
            ktrujuk.setSelectedItem(tbObat.getValueAt(row, 9).toString());
            KetAlasan.setText(tbObat.getValueAt(row, 10).toString());
            Transportasi.setSelectedItem(tbObat.getValueAt(row, 11).toString());
            KetTransportasi.setText(tbObat.getValueAt(row, 12).toString());
            TDiagnosaUtama.setText(tbObat.getValueAt(row, 13).toString());
            TDiagnosaS1.setText(tbObat.getValueAt(row, 14).toString());
            TDiagnosaS2.setText(tbObat.getValueAt(row, 15).toString());
            TDiagnosaS3.setText(tbObat.getValueAt(row, 16).toString());
            TDiagnosaS4.setText(tbObat.getValueAt(row, 17).toString());
            TSuhu.setText(tbObat.getValueAt(row, 18).toString());
            TTensi.setText(tbObat.getValueAt(row, 19).toString());
            TBerat.setText(tbObat.getValueAt(row, 20).toString());
            TTinggi.setText(tbObat.getValueAt(row, 21).toString());
            TRespirasi.setText(tbObat.getValueAt(row, 22).toString());
            TNadi.setText(tbObat.getValueAt(row, 23).toString());
            SpO2.setText(tbObat.getValueAt(row, 24).toString());
            TGCS.setText(tbObat.getValueAt(row, 25).toString());
            cmbKesadaran.setSelectedItem(tbObat.getValueAt(row, 26).toString());
            Alergi.setText(tbObat.getValueAt(row, 27).toString());
            Nyeri.setText(tbObat.getValueAt(row, 28).toString());
            KeluhanUtama.setText(tbObat.getValueAt(row, 29).toString());
            PemeriksaanFisik.setText(tbObat.getValueAt(row, 30).toString());
            JalannyaPenyakit.setText(tbObat.getValueAt(row, 31).toString());
            PemeriksaanRad.setText(tbObat.getValueAt(row, 32).toString());
            HasilLaborat.setText(tbObat.getValueAt(row, 33).toString());
            HasilEKG.setText(tbObat.getValueAt(row, 34).toString());
            TindakanSelamaDiRS.setText(tbObat.getValueAt(row, 35).toString());
            ObatSelamaDiRS.setText(tbObat.getValueAt(row, 36).toString());
            PeralatanTerpasang.setText(tbObat.getValueAt(row, 37).toString());
            CatatanPerjalanan.setText(tbObat.getValueAt(row, 38).toString());
            NamaPJ.setText(tbObat.getValueAt(row, 39).toString());
            AlamatPj.setText(tbObat.getValueAt(row, 40).toString());
            NoTelp.setText(tbObat.getValueAt(row, 41).toString());
            PetugasRSTujuan.setText(tbObat.getValueAt(row, 42).toString());
            RuangRSRujukan.setText(tbObat.getValueAt(row, 43).toString());
            KetRSRujukan.setText(tbObat.getValueAt(row, 44).toString());
            KdDok.setText(tbObat.getValueAt(row, 45).toString());
            TDokter.setText(tbObat.getValueAt(row, 46).toString());
            NIP.setText(tbObat.getValueAt(row, 47).toString());
            NamaPetugas.setText(tbObat.getValueAt(row, 48).toString());
            NoSEP.setText(tbObat.getValueAt(row, 49).toString());
        }
    }

    private void isRawat() {
         Sequel.cariIsi("select reg_periksa.no_rkm_medis from reg_periksa where reg_periksa.no_rawat='"+TNoRw.getText()+"' ",TNoRM);
    }

    private void isPsien() {
        Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis='"+TNoRM.getText()+"' ",TPasien);
    }
    
    public void setNoRm(String norwt, Date tgl1, Date tgl2) {
        TNoRw.setText(norwt);
        TCari.setText(norwt);
        DTPCari1.setDate(tgl1);
        DTPCari2.setDate(tgl2);
        isRawat();
        isPsien();              
        //KdDok.setText(Sequel.cariIsi("select reg_periksa.kd_dokter from reg_periksa where reg_periksa.no_rawat='"+norwt+"'"));
        //TDokter.setText(dokter.tampil3(KdDok.getText()));
        Sequel.cariIsi("select penyakit.nm_penyakit from penyakit inner join diagnosa_pasien on diagnosa_pasien.kd_penyakit=penyakit.kd_penyakit where diagnosa_pasien.no_rawat=?",norwt);
        ChkInput.setSelected(true);
        isForm();
        runBackground(() ->tampil());
    }
    
    private void isForm(){
        if(ChkInput.isSelected()==true){
            ChkInput.setVisible(false);
            PanelInput.setPreferredSize(new Dimension(WIDTH,280));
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
        
        BtnSimpan.setEnabled(akses.getrujukan_keluar());
        BtnHapus.setEnabled(akses.getrujukan_keluar());
        BtnEdit.setEnabled(akses.getrujukan_keluar());
        if(akses.getjml2()>=1){
            KdDok.setEditable(false);
            btnDokter.setEnabled(false);
            KdDok.setText(akses.getkode());
            TDokter.setText(Sequel.CariDokter(KdDok.getText()));
            if(TDokter.getText().equals("")){
                KdDok.setText("");
                JOptionPane.showMessageDialog(null,"User login bukan Dokter...!!");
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
        timerJam = new javax.swing.Timer(1000, taskPerformer);
        timerJam.start();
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
