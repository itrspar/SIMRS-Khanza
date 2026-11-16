    /*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/*
 * DlgSpesialis.java
 *
 * Created on May 23, 2010, 1:25:13 AM
 */

package rekammedis;

import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.validasi2;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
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
import kepegawaian.DlgCariPetugas;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.awt.Color;
import java.awt.event.WindowAdapter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import widget.TextBox; 

/**
 *
 * @author dosen
 */
public class DlgPelaksanaPemberiObat extends javax.swing.JDialog {
    private final DefaultTableModel tabMode, tabMode1;
    private Connection koneksi = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private validasi2 Valid2 = new validasi2();
    private PreparedStatement ps, ps1, ps2;
    private ResultSet rs, rs1, rs2;
    private int x = 0, pilihan = 0;    
    private DlgCariPetugas petugas=new DlgCariPetugas(null,false);
    private String nipPetugas1 = "", nipPetugas2 = "", nipPetugas3 = "", nipPetugas4 = "", nipPetugas5 = "", nipPetugas6 = "", nipPetugas7 = "",
            nipPetugas8 = "", nipPetugas9 = "", nipPetugas10 = "", wktSimpan = "", dataDobelCek = "";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    /** Creates new form DlgSpesialis
     * @param parent
     * @param modal */
    public DlgPelaksanaPemberiObat(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        Object[] row = {"No. Rawat", "No. RM", "Nama Pasien", "Rg. Rawat/Poli/Inst.", "Tgl. Pemberian", 
            "Petugas Pelaksana (Jam 1)", "Petugas Pelaksana (Jam 2)", "Petugas Pelaksana (Jam 3)", "Petugas Pelaksana (Jam 4)",
            "Petugas Pelaksana (Jam 5)", "Petugas Pelaksana (Jam 6)", "Petugas Pelaksana (Jam 7)", "Petugas Pelaksana (Jam 8)",
            "Petugas Pelaksana (Jam 9)", "Petugas Pelaksana (Jam 10)",
            "nip1", "nip2", "nip3", "nip4", "nip5", "nip6", "nip7", "nip8", "nip9", "nip10", "tgl_pemberian", "nm_unit", "waktuSimpan","shift"
        };
        
        tabMode=new DefaultTableModel(null,row){
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };

        tbPelaksana.setModel(tabMode);
        tbPelaksana.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbPelaksana.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 29; i++) {
            TableColumn column = tbPelaksana.getColumnModel().getColumn(i);
            if (i == 0) { // No. Rawat
                column.setPreferredWidth(105);
            } else if (i == 1) { // No. RM
                column.setPreferredWidth(65);
            } else if (i == 2) { // Nama Pasien
                column.setPreferredWidth(220);
            } else if (i == 3) { // Rg. Rawat/Poli/Inst.
                column.setPreferredWidth(220);
            } else if (i == 4) { // Tgl. Pemberian
                column.setPreferredWidth(100);
            } else if (i >= 5 && i <= 14) { 
                // Petugas Pelaksana Jam 1–10
                column.setPreferredWidth(220);
            } else if (i >= 15 && i <= 24) {
                // nip1–nip10 (disembunyikan)
                column.setMinWidth(0);
                column.setMaxWidth(0);
            } else if (i == 25) { // tgl_pemberian
                column.setMinWidth(0);
                column.setMaxWidth(0);
            } else if (i == 26) { // nm_unit
                column.setPreferredWidth(150);
            } else if (i == 27) { // waktuSimpan
                column.setMinWidth(0);
                column.setMaxWidth(0);
            } else if (i == 28) { // shift
                column.setPreferredWidth(65);
            }
        }

        tbPelaksana.setDefaultRenderer(Object.class, new WarnaTable());
        
        tabMode1 = new DefaultTableModel(null, new Object[]{
            "Nama Obat", "Jns. Obat", "Dosis", "Cara Pemberian/Rute", "Tgl. Beri",
            "Jam 1", "Ket. 1", "Jam 2", "Ket. 2", "Jam 3", "Ket. 3", "Jam 4", "Ket. 4", 
            "Jam 5", "Ket. 5", "Jam 6", "Ket. 6", "Jam 7", "Ket. 7", "Jam 8", "Ket. 8",
            "Jam 9", "Ket. 9", "Jam 10", "Ket. 10","shift"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbObat.setModel(tabMode1);
        tbObat.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < 26; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(250);
            } else if (i == 1) {
                column.setPreferredWidth(60);
            } else if (i == 2) {
                column.setPreferredWidth(100);
            } else if (i == 3) {
                column.setPreferredWidth(130);
            } else if (i == 4) {
                column.setPreferredWidth(75);
            } else if (i == 5) {
                column.setPreferredWidth(50);
            } else if (i == 6) {
                column.setPreferredWidth(80);
            } else if (i == 7) {
                column.setPreferredWidth(50);
            } else if (i == 8) {
                column.setPreferredWidth(80);
            } else if (i == 9) {
                column.setPreferredWidth(50);
            } else if (i == 10) {
                column.setPreferredWidth(80);
            } else if (i == 11) {
                column.setPreferredWidth(50);
            } else if (i == 12) {
                column.setPreferredWidth(80);
            } else if (i == 13) {
                column.setPreferredWidth(50);
            } else if (i == 14) {
                column.setPreferredWidth(80);
            } else if (i == 15) {
                column.setPreferredWidth(50);
            } else if (i == 16) {
                column.setPreferredWidth(80);
            } else if (i == 17) {
                column.setPreferredWidth(50);
            } else if (i == 18) {
                column.setPreferredWidth(80);
            } else if (i == 19) {
                column.setPreferredWidth(50);
            } else if (i == 20) {
                column.setPreferredWidth(80);
            } else if (i == 21) {
                column.setPreferredWidth(50);
            } else if (i == 22) {
                column.setPreferredWidth(80);
            } else if (i == 23) {
                column.setPreferredWidth(50);
            } else if (i == 24) {
                column.setPreferredWidth(80);
            } else if (i == 25) {
                column.setPreferredWidth(80);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((int)100).getKata(TCari));
                
        // SESUDAH - WindowAdapter baru (hanya 1 method override)
        petugas.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (petugas.getTable().getSelectedRow() != -1) {
                    String nip  = petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 0).toString();
                    String nama = petugas.getTable().getValueAt(petugas.getTable().getSelectedRow(), 1).toString();
                    switch (pilihan) {
                        case 1:  nipPetugas1  = nip; Tpetugas1.setText(nama);  chkSaya1.setSelected(false);  BtnPetugas1.requestFocus();  break;
                        case 2:  nipPetugas2  = nip; Tpetugas2.setText(nama);  chkSaya2.setSelected(false);  BtnPetugas2.requestFocus();  break;
                        case 3:  nipPetugas3  = nip; Tpetugas3.setText(nama);  chkSaya3.setSelected(false);  BtnPetugas3.requestFocus();  break;
                        case 4:  nipPetugas4  = nip; Tpetugas4.setText(nama);  chkSaya4.setSelected(false);  BtnPetugas4.requestFocus();  break;
                        case 5:  nipPetugas5  = nip; Tpetugas5.setText(nama);  chkSaya5.setSelected(false);  BtnPetugas5.requestFocus();  break;
                        case 6:  nipPetugas6  = nip; Tpetugas6.setText(nama);  chkSaya6.setSelected(false);  BtnPetugas6.requestFocus();  break;
                        case 7:  nipPetugas7  = nip; Tpetugas7.setText(nama);  chkSaya7.setSelected(false);  BtnPetugas7.requestFocus();  break;
                        case 8:  nipPetugas8  = nip; Tpetugas8.setText(nama);  chkSaya8.setSelected(false);  BtnPetugas8.requestFocus();  break;
                        case 9:  nipPetugas9  = nip; Tpetugas9.setText(nama);  chkSaya9.setSelected(false);  BtnPetugas9.requestFocus();  break;
                        case 10: nipPetugas10 = nip; Tpetugas10.setText(nama); chkSaya10.setSelected(false); BtnPetugas10.requestFocus(); break;
                    }
                }
            }
        });
        
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        WindowCetak = new javax.swing.JDialog();
        internalFrame5 = new widget.InternalFrame();
        BtnCloseIn4 = new widget.Button();
        BtnCetakLap = new widget.Button();
        jLabel18 = new widget.Label();
        cmbJnsRawat = new widget.ComboBox();
        jLabel20 = new widget.Label();
        cmbJnsObat1 = new widget.ComboBox();
        jLabel29 = new widget.Label();
        tgl_beriCetak = new widget.Tanggal();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbPelaksana = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnEdit = new widget.Button();
        BtnPrint = new widget.Button();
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
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        panelGlass10 = new widget.panelisi();
        scrollPane5 = new widget.ScrollPane();
        panelGlass7 = new widget.panelisi();
        jLabel5 = new widget.Label();
        TNoRW = new widget.TextBox();
        TNoRM = new widget.TextBox();
        TNmPasien = new widget.TextBox();
        jLabel16 = new widget.Label();
        Tpetugas1 = new widget.TextBox();
        BtnPetugas1 = new widget.Button();
        BtnHapus1 = new widget.Button();
        chkSaya1 = new widget.CekBox();
        jLabel22 = new widget.Label();
        Tpetugas2 = new widget.TextBox();
        BtnPetugas2 = new widget.Button();
        BtnHapus2 = new widget.Button();
        chkSaya2 = new widget.CekBox();
        jLabel23 = new widget.Label();
        Tpetugas3 = new widget.TextBox();
        BtnPetugas3 = new widget.Button();
        BtnHapus3 = new widget.Button();
        chkSaya3 = new widget.CekBox();
        jLabel24 = new widget.Label();
        Tpetugas4 = new widget.TextBox();
        BtnPetugas4 = new widget.Button();
        BtnHapus4 = new widget.Button();
        chkSaya4 = new widget.CekBox();
        jLabel25 = new widget.Label();
        Tpetugas5 = new widget.TextBox();
        BtnPetugas5 = new widget.Button();
        BtnHapus5 = new widget.Button();
        chkSaya5 = new widget.CekBox();
        jLabel26 = new widget.Label();
        Tpetugas6 = new widget.TextBox();
        BtnPetugas6 = new widget.Button();
        BtnHapus6 = new widget.Button();
        chkSaya6 = new widget.CekBox();
        jLabel27 = new widget.Label();
        Tpetugas7 = new widget.TextBox();
        BtnPetugas7 = new widget.Button();
        BtnHapus7 = new widget.Button();
        chkSaya7 = new widget.CekBox();
        jLabel28 = new widget.Label();
        Tpetugas8 = new widget.TextBox();
        BtnPetugas8 = new widget.Button();
        BtnHapus8 = new widget.Button();
        chkSaya8 = new widget.CekBox();
        jLabel13 = new widget.Label();
        nmUnit = new widget.TextBox();
        jLabel12 = new widget.Label();
        tgl_beri = new widget.Tanggal();
        jLabel30 = new widget.Label();
        Tpetugas9 = new widget.TextBox();
        BtnPetugas9 = new widget.Button();
        BtnHapus9 = new widget.Button();
        chkSaya9 = new widget.CekBox();
        jLabel31 = new widget.Label();
        Tpetugas10 = new widget.TextBox();
        BtnPetugas10 = new widget.Button();
        BtnHapus10 = new widget.Button();
        chkSaya10 = new widget.CekBox();
        jLabel32 = new widget.Label();
        cmbSift = new widget.ComboBox();
        panelGlass11 = new widget.panelisi();
        Scroll1 = new widget.ScrollPane();
        tbObat = new widget.Table();
        panelGlass12 = new widget.panelisi();
        BtnObat = new widget.Button();
        jLabel8 = new widget.Label();
        LCount1 = new widget.Label();

        WindowCetak.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        WindowCetak.setName("WindowCetak"); // NOI18N
        WindowCetak.setUndecorated(true);
        WindowCetak.setResizable(false);

        internalFrame5.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 153, 255), 3), "::[ Cetak Catatan Laporan Pemberian Obat Pasien ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 12))); // NOI18N
        internalFrame5.setName("internalFrame5"); // NOI18N
        internalFrame5.setWarnaBawah(new java.awt.Color(240, 245, 235));
        internalFrame5.setLayout(null);

        BtnCloseIn4.setForeground(new java.awt.Color(0, 0, 0));
        BtnCloseIn4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/cross.png"))); // NOI18N
        BtnCloseIn4.setMnemonic('U');
        BtnCloseIn4.setText("Tutup");
        BtnCloseIn4.setToolTipText("Alt+U");
        BtnCloseIn4.setName("BtnCloseIn4"); // NOI18N
        BtnCloseIn4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCloseIn4ActionPerformed(evt);
            }
        });
        internalFrame5.add(BtnCloseIn4);
        BtnCloseIn4.setBounds(475, 60, 100, 26);

        BtnCetakLap.setForeground(new java.awt.Color(0, 0, 0));
        BtnCetakLap.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/PrinterSettings.png"))); // NOI18N
        BtnCetakLap.setMnemonic('S');
        BtnCetakLap.setText("Cetak Laporan");
        BtnCetakLap.setToolTipText("Alt+S");
        BtnCetakLap.setName("BtnCetakLap"); // NOI18N
        BtnCetakLap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCetakLapActionPerformed(evt);
            }
        });
        internalFrame5.add(BtnCetakLap);
        BtnCetakLap.setBounds(320, 60, 140, 26);

        jLabel18.setText("Jenis Rawat : ");
        jLabel18.setName("jLabel18"); // NOI18N
        internalFrame5.add(jLabel18);
        jLabel18.setBounds(0, 25, 100, 23);

        cmbJnsRawat.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "R. Jalan", "R. Inap", "Semua" }));
        cmbJnsRawat.setName("cmbJnsRawat"); // NOI18N
        cmbJnsRawat.setPreferredSize(new java.awt.Dimension(76, 23));
        internalFrame5.add(cmbJnsRawat);
        cmbJnsRawat.setBounds(103, 25, 76, 23);

        jLabel20.setText("Jns. Pemberian Obat :");
        jLabel20.setName("jLabel20"); // NOI18N
        jLabel20.setPreferredSize(new java.awt.Dimension(120, 23));
        internalFrame5.add(jLabel20);
        jLabel20.setBounds(375, 25, 120, 23);

        cmbJnsObat1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "-", "ORAL", "INJEKSI" }));
        cmbJnsObat1.setName("cmbJnsObat1"); // NOI18N
        cmbJnsObat1.setPreferredSize(new java.awt.Dimension(76, 23));
        internalFrame5.add(cmbJnsObat1);
        cmbJnsObat1.setBounds(500, 25, 76, 23);

        jLabel29.setText("Tgl. Pemberian : ");
        jLabel29.setName("jLabel29"); // NOI18N
        internalFrame5.add(jLabel29);
        jLabel29.setBounds(180, 25, 90, 23);

        tgl_beriCetak.setEditable(false);
        tgl_beriCetak.setDisplayFormat("dd-MM-yyyy");
        tgl_beriCetak.setName("tgl_beriCetak"); // NOI18N
        internalFrame5.add(tgl_beriCetak);
        tgl_beriCetak.setBounds(273, 25, 100, 23);

        WindowCetak.getContentPane().add(internalFrame5, java.awt.BorderLayout.CENTER);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 153, 255), 3), "::[ Petugas Pelaksana Pemberian Obat Pasien ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 1, 12))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbPelaksana.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbPelaksana.setName("tbPelaksana"); // NOI18N
        tbPelaksana.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbPelaksanaMouseClicked(evt);
            }
        });
        tbPelaksana.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbPelaksanaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbPelaksanaKeyReleased(evt);
            }
        });
        Scroll.setViewportView(tbPelaksana);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        BtnSimpan.setForeground(new java.awt.Color(0, 0, 0));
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

        BtnBatal.setForeground(new java.awt.Color(0, 0, 0));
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

        BtnHapus.setForeground(new java.awt.Color(0, 0, 0));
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

        BtnEdit.setForeground(new java.awt.Color(0, 0, 0));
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

        BtnPrint.setForeground(new java.awt.Color(0, 0, 0));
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

        BtnKeluar.setForeground(new java.awt.Color(0, 0, 0));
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
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 3, 9));

        jLabel19.setText("Tgl. Pemberian :");
        jLabel19.setName("jLabel19"); // NOI18N
        jLabel19.setPreferredSize(new java.awt.Dimension(100, 23));
        panelGlass9.add(jLabel19);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-10-2025" }));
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

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "06-10-2025" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(90, 23));
        panelGlass9.add(DTPCari2);

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setForeground(new java.awt.Color(0, 0, 0));
        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(250, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setForeground(new java.awt.Color(0, 0, 0));
        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('1');
        BtnCari.setText("Tampilkan Data");
        BtnCari.setToolTipText("Alt+1");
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
            public void keyReleased(java.awt.event.KeyEvent evt) {
                BtnCariKeyReleased(evt);
            }
        });
        panelGlass9.add(BtnCari);

        BtnAll.setForeground(new java.awt.Color(0, 0, 0));
        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('2');
        BtnAll.setText("Semua Data");
        BtnAll.setToolTipText("Alt+2");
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

        panelGlass10.setName("panelGlass10"); // NOI18N
        panelGlass10.setPreferredSize(new java.awt.Dimension(44, 300));
        panelGlass10.setLayout(new java.awt.GridLayout(1, 2));

        scrollPane5.setToolTipText("");
        scrollPane5.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane5.setName("scrollPane5"); // NOI18N
        scrollPane5.setPreferredSize(new java.awt.Dimension(150, 300));

        panelGlass7.setName("panelGlass7"); // NOI18N
        panelGlass7.setPreferredSize(new java.awt.Dimension(659, 419));
        panelGlass7.setLayout(null);

        jLabel5.setText("Pasien :");
        jLabel5.setName("jLabel5"); // NOI18N
        panelGlass7.add(jLabel5);
        jLabel5.setBounds(0, 10, 120, 23);

        TNoRW.setEditable(false);
        TNoRW.setForeground(new java.awt.Color(0, 0, 0));
        TNoRW.setName("TNoRW"); // NOI18N
        panelGlass7.add(TNoRW);
        TNoRW.setBounds(130, 10, 122, 23);

        TNoRM.setEditable(false);
        TNoRM.setForeground(new java.awt.Color(0, 0, 0));
        TNoRM.setName("TNoRM"); // NOI18N
        panelGlass7.add(TNoRM);
        TNoRM.setBounds(260, 10, 70, 23);

        TNmPasien.setEditable(false);
        TNmPasien.setForeground(new java.awt.Color(0, 0, 0));
        TNmPasien.setName("TNmPasien"); // NOI18N
        panelGlass7.add(TNmPasien);
        TNmPasien.setBounds(340, 10, 300, 23);

        jLabel16.setText("Petugas (Jam 1) :");
        jLabel16.setName("jLabel16"); // NOI18N
        panelGlass7.add(jLabel16);
        jLabel16.setBounds(0, 100, 120, 23);

        Tpetugas1.setEditable(false);
        Tpetugas1.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas1.setName("Tpetugas1"); // NOI18N
        panelGlass7.add(Tpetugas1);
        Tpetugas1.setBounds(130, 100, 300, 23);

        BtnPetugas1.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas1.setMnemonic('1');
        BtnPetugas1.setToolTipText("Alt+1");
        BtnPetugas1.setName("BtnPetugas1"); // NOI18N
        BtnPetugas1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas1ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas1);
        BtnPetugas1.setBounds(440, 100, 28, 23);

        BtnHapus1.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus1.setMnemonic('1');
        BtnHapus1.setToolTipText("Alt+1");
        BtnHapus1.setName("BtnHapus1"); // NOI18N
        BtnHapus1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus1ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus1);
        BtnHapus1.setBounds(470, 100, 28, 23);

        chkSaya1.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya1.setText("Saya Sendiri");
        chkSaya1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya1.setName("chkSaya1"); // NOI18N
        chkSaya1.setOpaque(false);
        chkSaya1.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya1ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya1);
        chkSaya1.setBounds(510, 100, 100, 23);

        jLabel22.setText("Petugas (Jam 2) :");
        jLabel22.setName("jLabel22"); // NOI18N
        panelGlass7.add(jLabel22);
        jLabel22.setBounds(0, 130, 120, 23);

        Tpetugas2.setEditable(false);
        Tpetugas2.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas2.setName("Tpetugas2"); // NOI18N
        panelGlass7.add(Tpetugas2);
        Tpetugas2.setBounds(130, 130, 300, 23);

        BtnPetugas2.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas2.setMnemonic('1');
        BtnPetugas2.setToolTipText("Alt+1");
        BtnPetugas2.setName("BtnPetugas2"); // NOI18N
        BtnPetugas2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas2ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas2);
        BtnPetugas2.setBounds(440, 130, 28, 23);

        BtnHapus2.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus2.setMnemonic('1');
        BtnHapus2.setToolTipText("Alt+1");
        BtnHapus2.setName("BtnHapus2"); // NOI18N
        BtnHapus2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus2ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus2);
        BtnHapus2.setBounds(470, 130, 28, 23);

        chkSaya2.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya2.setText("Saya Sendiri");
        chkSaya2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya2.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya2.setName("chkSaya2"); // NOI18N
        chkSaya2.setOpaque(false);
        chkSaya2.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya2ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya2);
        chkSaya2.setBounds(510, 130, 100, 23);

        jLabel23.setText("Petugas (Jam 3) :");
        jLabel23.setName("jLabel23"); // NOI18N
        panelGlass7.add(jLabel23);
        jLabel23.setBounds(0, 160, 120, 23);

        Tpetugas3.setEditable(false);
        Tpetugas3.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas3.setName("Tpetugas3"); // NOI18N
        panelGlass7.add(Tpetugas3);
        Tpetugas3.setBounds(130, 160, 300, 23);

        BtnPetugas3.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas3.setMnemonic('1');
        BtnPetugas3.setToolTipText("Alt+1");
        BtnPetugas3.setName("BtnPetugas3"); // NOI18N
        BtnPetugas3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas3ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas3);
        BtnPetugas3.setBounds(440, 160, 28, 23);

        BtnHapus3.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus3.setMnemonic('1');
        BtnHapus3.setToolTipText("Alt+1");
        BtnHapus3.setName("BtnHapus3"); // NOI18N
        BtnHapus3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus3ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus3);
        BtnHapus3.setBounds(470, 160, 28, 23);

        chkSaya3.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya3.setText("Saya Sendiri");
        chkSaya3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya3.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya3.setName("chkSaya3"); // NOI18N
        chkSaya3.setOpaque(false);
        chkSaya3.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya3ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya3);
        chkSaya3.setBounds(510, 160, 100, 23);

        jLabel24.setText("Petugas (Jam 4) :");
        jLabel24.setName("jLabel24"); // NOI18N
        panelGlass7.add(jLabel24);
        jLabel24.setBounds(0, 190, 120, 23);

        Tpetugas4.setEditable(false);
        Tpetugas4.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas4.setName("Tpetugas4"); // NOI18N
        panelGlass7.add(Tpetugas4);
        Tpetugas4.setBounds(130, 190, 300, 23);

        BtnPetugas4.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas4.setMnemonic('1');
        BtnPetugas4.setToolTipText("Alt+1");
        BtnPetugas4.setName("BtnPetugas4"); // NOI18N
        BtnPetugas4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas4ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas4);
        BtnPetugas4.setBounds(440, 190, 28, 23);

        BtnHapus4.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus4.setMnemonic('1');
        BtnHapus4.setToolTipText("Alt+1");
        BtnHapus4.setName("BtnHapus4"); // NOI18N
        BtnHapus4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus4ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus4);
        BtnHapus4.setBounds(470, 190, 28, 23);

        chkSaya4.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya4.setText("Saya Sendiri");
        chkSaya4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya4.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya4.setName("chkSaya4"); // NOI18N
        chkSaya4.setOpaque(false);
        chkSaya4.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya4ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya4);
        chkSaya4.setBounds(510, 190, 100, 23);

        jLabel25.setText("Petugas (Jam 5) :");
        jLabel25.setName("jLabel25"); // NOI18N
        panelGlass7.add(jLabel25);
        jLabel25.setBounds(0, 220, 120, 23);

        Tpetugas5.setEditable(false);
        Tpetugas5.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas5.setName("Tpetugas5"); // NOI18N
        panelGlass7.add(Tpetugas5);
        Tpetugas5.setBounds(130, 220, 300, 23);

        BtnPetugas5.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas5.setMnemonic('1');
        BtnPetugas5.setToolTipText("Alt+1");
        BtnPetugas5.setName("BtnPetugas5"); // NOI18N
        BtnPetugas5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas5ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas5);
        BtnPetugas5.setBounds(440, 220, 28, 23);

        BtnHapus5.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus5.setMnemonic('1');
        BtnHapus5.setToolTipText("Alt+1");
        BtnHapus5.setName("BtnHapus5"); // NOI18N
        BtnHapus5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus5ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus5);
        BtnHapus5.setBounds(470, 220, 28, 23);

        chkSaya5.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya5.setText("Saya Sendiri");
        chkSaya5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya5.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya5.setName("chkSaya5"); // NOI18N
        chkSaya5.setOpaque(false);
        chkSaya5.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya5ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya5);
        chkSaya5.setBounds(510, 220, 100, 23);

        jLabel26.setText("Petugas (Jam 6) :");
        jLabel26.setName("jLabel26"); // NOI18N
        panelGlass7.add(jLabel26);
        jLabel26.setBounds(0, 250, 120, 23);

        Tpetugas6.setEditable(false);
        Tpetugas6.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas6.setName("Tpetugas6"); // NOI18N
        panelGlass7.add(Tpetugas6);
        Tpetugas6.setBounds(130, 250, 300, 23);

        BtnPetugas6.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas6.setMnemonic('1');
        BtnPetugas6.setToolTipText("Alt+1");
        BtnPetugas6.setName("BtnPetugas6"); // NOI18N
        BtnPetugas6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas6ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas6);
        BtnPetugas6.setBounds(440, 250, 28, 23);

        BtnHapus6.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus6.setMnemonic('1');
        BtnHapus6.setToolTipText("Alt+1");
        BtnHapus6.setName("BtnHapus6"); // NOI18N
        BtnHapus6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus6ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus6);
        BtnHapus6.setBounds(470, 250, 28, 23);

        chkSaya6.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya6.setText("Saya Sendiri");
        chkSaya6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya6.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya6.setName("chkSaya6"); // NOI18N
        chkSaya6.setOpaque(false);
        chkSaya6.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya6ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya6);
        chkSaya6.setBounds(510, 250, 100, 23);

        jLabel27.setText("Petugas (Jam 7) :");
        jLabel27.setName("jLabel27"); // NOI18N
        panelGlass7.add(jLabel27);
        jLabel27.setBounds(0, 280, 120, 23);

        Tpetugas7.setEditable(false);
        Tpetugas7.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas7.setName("Tpetugas7"); // NOI18N
        panelGlass7.add(Tpetugas7);
        Tpetugas7.setBounds(130, 280, 300, 23);

        BtnPetugas7.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas7.setMnemonic('1');
        BtnPetugas7.setToolTipText("Alt+1");
        BtnPetugas7.setName("BtnPetugas7"); // NOI18N
        BtnPetugas7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas7ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas7);
        BtnPetugas7.setBounds(440, 280, 28, 23);

        BtnHapus7.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus7.setMnemonic('1');
        BtnHapus7.setToolTipText("Alt+1");
        BtnHapus7.setName("BtnHapus7"); // NOI18N
        BtnHapus7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus7ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus7);
        BtnHapus7.setBounds(470, 280, 28, 23);

        chkSaya7.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya7.setText("Saya Sendiri");
        chkSaya7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya7.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya7.setName("chkSaya7"); // NOI18N
        chkSaya7.setOpaque(false);
        chkSaya7.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya7ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya7);
        chkSaya7.setBounds(510, 280, 100, 23);

        jLabel28.setText("Petugas (Jam 8) :");
        jLabel28.setName("jLabel28"); // NOI18N
        panelGlass7.add(jLabel28);
        jLabel28.setBounds(0, 310, 120, 23);

        Tpetugas8.setEditable(false);
        Tpetugas8.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas8.setName("Tpetugas8"); // NOI18N
        panelGlass7.add(Tpetugas8);
        Tpetugas8.setBounds(130, 310, 300, 23);

        BtnPetugas8.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas8.setMnemonic('1');
        BtnPetugas8.setToolTipText("Alt+1");
        BtnPetugas8.setName("BtnPetugas8"); // NOI18N
        BtnPetugas8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas8ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas8);
        BtnPetugas8.setBounds(440, 310, 28, 23);

        BtnHapus8.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus8.setMnemonic('1');
        BtnHapus8.setToolTipText("Alt+1");
        BtnHapus8.setName("BtnHapus8"); // NOI18N
        BtnHapus8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus8ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus8);
        BtnHapus8.setBounds(470, 310, 28, 23);

        chkSaya8.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya8.setText("Saya Sendiri");
        chkSaya8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya8.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya8.setName("chkSaya8"); // NOI18N
        chkSaya8.setOpaque(false);
        chkSaya8.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya8ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya8);
        chkSaya8.setBounds(510, 310, 100, 23);

        jLabel13.setText("Rg. Rawat/Poli/Inst :");
        jLabel13.setName("jLabel13"); // NOI18N
        panelGlass7.add(jLabel13);
        jLabel13.setBounds(0, 70, 120, 23);

        nmUnit.setEditable(false);
        nmUnit.setForeground(new java.awt.Color(0, 0, 0));
        nmUnit.setName("nmUnit"); // NOI18N
        panelGlass7.add(nmUnit);
        nmUnit.setBounds(130, 70, 300, 23);

        jLabel12.setText("Tgl. Pemberian :");
        jLabel12.setName("jLabel12"); // NOI18N
        panelGlass7.add(jLabel12);
        jLabel12.setBounds(30, 40, 90, 23);

        tgl_beri.setEditable(false);
        tgl_beri.setDisplayFormat("dd-MM-yyyy");
        tgl_beri.setName("tgl_beri"); // NOI18N
        panelGlass7.add(tgl_beri);
        tgl_beri.setBounds(130, 40, 100, 23);

        jLabel30.setText("Petugas (Jam 9) :");
        jLabel30.setName("jLabel30"); // NOI18N
        panelGlass7.add(jLabel30);
        jLabel30.setBounds(0, 340, 120, 23);

        Tpetugas9.setEditable(false);
        Tpetugas9.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas9.setName("Tpetugas9"); // NOI18N
        panelGlass7.add(Tpetugas9);
        Tpetugas9.setBounds(130, 340, 300, 23);

        BtnPetugas9.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas9.setMnemonic('1');
        BtnPetugas9.setToolTipText("Alt+1");
        BtnPetugas9.setName("BtnPetugas9"); // NOI18N
        BtnPetugas9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas9ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas9);
        BtnPetugas9.setBounds(440, 340, 28, 23);

        BtnHapus9.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus9.setMnemonic('1');
        BtnHapus9.setToolTipText("Alt+1");
        BtnHapus9.setName("BtnHapus9"); // NOI18N
        BtnHapus9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus9ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus9);
        BtnHapus9.setBounds(470, 340, 28, 23);

        chkSaya9.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya9.setText("Saya Sendiri");
        chkSaya9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya9.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya9.setName("chkSaya9"); // NOI18N
        chkSaya9.setOpaque(false);
        chkSaya9.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya9ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya9);
        chkSaya9.setBounds(510, 340, 100, 23);

        jLabel31.setText("Petugas (Jam 10) :");
        jLabel31.setName("jLabel31"); // NOI18N
        panelGlass7.add(jLabel31);
        jLabel31.setBounds(0, 370, 120, 23);

        Tpetugas10.setEditable(false);
        Tpetugas10.setForeground(new java.awt.Color(0, 0, 0));
        Tpetugas10.setName("Tpetugas10"); // NOI18N
        panelGlass7.add(Tpetugas10);
        Tpetugas10.setBounds(130, 370, 300, 23);

        BtnPetugas10.setForeground(new java.awt.Color(0, 0, 0));
        BtnPetugas10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png"))); // NOI18N
        BtnPetugas10.setMnemonic('1');
        BtnPetugas10.setToolTipText("Alt+1");
        BtnPetugas10.setName("BtnPetugas10"); // NOI18N
        BtnPetugas10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPetugas10ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnPetugas10);
        BtnPetugas10.setBounds(440, 370, 28, 23);

        BtnHapus10.setForeground(new java.awt.Color(0, 0, 0));
        BtnHapus10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnHapus10.setMnemonic('1');
        BtnHapus10.setToolTipText("Alt+1");
        BtnHapus10.setName("BtnHapus10"); // NOI18N
        BtnHapus10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapus10ActionPerformed(evt);
            }
        });
        panelGlass7.add(BtnHapus10);
        BtnHapus10.setBounds(470, 370, 28, 23);

        chkSaya10.setBackground(new java.awt.Color(242, 242, 242));
        chkSaya10.setText("Saya Sendiri");
        chkSaya10.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        chkSaya10.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        chkSaya10.setName("chkSaya10"); // NOI18N
        chkSaya10.setOpaque(false);
        chkSaya10.setPreferredSize(new java.awt.Dimension(220, 23));
        chkSaya10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkSaya10ActionPerformed(evt);
            }
        });
        panelGlass7.add(chkSaya10);
        chkSaya10.setBounds(510, 370, 100, 23);

        jLabel32.setText("Sift : ");
        jLabel32.setName("jLabel32"); // NOI18N
        panelGlass7.add(jLabel32);
        jLabel32.setBounds(230, 40, 40, 23);

        cmbSift.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "-", "Pagi", "Sore", "Malam" }));
        cmbSift.setName("cmbSift"); // NOI18N
        panelGlass7.add(cmbSift);
        cmbSift.setBounds(270, 40, 90, 23);

        scrollPane5.setViewportView(panelGlass7);

        panelGlass10.add(scrollPane5);

        panelGlass11.setName("panelGlass11"); // NOI18N
        panelGlass11.setPreferredSize(new java.awt.Dimension(44, 300));
        panelGlass11.setLayout(new java.awt.BorderLayout());

        Scroll1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "[ Daftar Item Obat Terjadwal Sesuai Tgl. Pemberian ]", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 12))); // NOI18N
        Scroll1.setName("Scroll1"); // NOI18N
        Scroll1.setOpaque(true);

        tbObat.setToolTipText("");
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
        Scroll1.setViewportView(tbObat);

        panelGlass11.add(Scroll1, java.awt.BorderLayout.CENTER);

        panelGlass12.setName("panelGlass12"); // NOI18N
        panelGlass12.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass12.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 9, 9));

        BtnObat.setForeground(new java.awt.Color(0, 0, 0));
        BtnObat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Vial-Pills.png"))); // NOI18N
        BtnObat.setMnemonic('L');
        BtnObat.setText("Lihat Obat");
        BtnObat.setToolTipText("Tampilkan Data Obat Pada Tabel Disebelah Ini");
        BtnObat.setGlassColor(new java.awt.Color(0, 153, 0));
        BtnObat.setName("BtnObat"); // NOI18N
        BtnObat.setPreferredSize(new java.awt.Dimension(140, 26));
        BtnObat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnObatActionPerformed(evt);
            }
        });
        panelGlass12.add(BtnObat);

        jLabel8.setText("Record :");
        jLabel8.setName("jLabel8"); // NOI18N
        jLabel8.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass12.add(jLabel8);

        LCount1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount1.setText("0");
        LCount1.setName("LCount1"); // NOI18N
        LCount1.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass12.add(LCount1);

        panelGlass11.add(panelGlass12, java.awt.BorderLayout.PAGE_END);

        panelGlass10.add(panelGlass11);

        internalFrame1.add(panelGlass10, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if (TNoRW.getText().trim().equals("")) {
            Valid.textKosong(TNoRW, "Pasien");
        } else if (nmUnit.getText().equals("")) {
            Valid.textKosong(nmUnit, "Rg. Rawat/Poli/Inst.");        
        } else if (
                (Tpetugas1.getText().trim().equals("") || nipPetugas1.equals("-")) &&
                (Tpetugas2.getText().trim().equals("") || nipPetugas2.equals("-")) &&
                (Tpetugas3.getText().trim().equals("") || nipPetugas3.equals("-")) &&
                (Tpetugas4.getText().trim().equals("") || nipPetugas4.equals("-")) &&
                (Tpetugas5.getText().trim().equals("") || nipPetugas5.equals("-")) &&
                (Tpetugas6.getText().trim().equals("") || nipPetugas6.equals("-")) &&
                (Tpetugas7.getText().trim().equals("") || nipPetugas7.equals("-")) &&
                (Tpetugas8.getText().trim().equals("") || nipPetugas8.equals("-")) &&
                (Tpetugas9.getText().trim().equals("") || nipPetugas9.equals("-")) &&
                (Tpetugas10.getText().trim().equals("") || nipPetugas10.equals("-"))
            ) {
                JOptionPane.showMessageDialog(null, "Silahkan isi minimal satu Nama Petugas Pelaksana (Jam 1 - Jam 10)..!!");
                Tpetugas1.requestFocus();
        } else {
            // ✅ cek duplikat pakai tanggal + shift + unit
            if (Sequel.cariInteger(
                    "select count(-1) from pelaksana_pemberian_obat " +
                    "where no_rawat='" + TNoRW.getText() + "' " +
                    "and tgl_pemberian='" + Valid.SetTgl(tgl_beri.getSelectedItem() + "") + "' " +
                    "and nm_unit='" + nmUnit.getText() + "' " +
                    "and sift='" + cmbSift.getSelectedItem().toString() + "'") > 0) {

                // Data sudah ada, tawarkan untuk update
                int pilihan = JOptionPane.showConfirmDialog(rootPane, 
                    "Petugas pelaksana pemberian obat untuk:\n" +
                    "Tanggal: " + tgl_beri.getSelectedItem() + "\n" +
                    "Shift: " + cmbSift.getSelectedItem().toString() + "\n" +
                    "Pasien: " + TNmPasien.getText() + "\n" +
                    "Ruangan: " + nmUnit.getText() + "\n\n" +
                    "Sudah tersimpan. Apakah Anda ingin mengupdate data yang sudah ada?",
                    "Data Sudah Ada",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

                if (pilihan == JOptionPane.YES_OPTION) {
                    // User memilih YES, lakukan update
                    try {
                        // Ambil waktu_simpan dari data yang sudah ada
                        String wktSimpanExisting = Sequel.cariIsi(
                            "select waktu_simpan from pelaksana_pemberian_obat " +
                            "where no_rawat='" + TNoRW.getText() + "' " +
                            "and tgl_pemberian='" + Valid.SetTgl(tgl_beri.getSelectedItem() + "") + "' " +
                            "and nm_unit='" + nmUnit.getText() + "' " +
                            "and sift='" + cmbSift.getSelectedItem().toString() + "' " +
                            "limit 1"
                        );

                        if (!wktSimpanExisting.isEmpty()) {
                            // Update data
                            Sequel.mengedit("pelaksana_pemberian_obat", 
                                "waktu_simpan=?", 
                                "tgl_pemberian=?, sift=?, nip_petugas_jam1=?, nip_petugas_jam2=?, nip_petugas_jam3=?, nip_petugas_jam4=?, "
                                + "nip_petugas_jam5=?, nip_petugas_jam6=?, nip_petugas_jam7=?, nip_petugas_jam8=?, nip_petugas_jam9=?, nip_petugas_jam10=?, nm_unit=?", 
                                14, new String[]{
                                    Valid.SetTgl(tgl_beri.getSelectedItem() + ""), 
                                    cmbSift.getSelectedItem().toString(),
                                    nipPetugas1, nipPetugas2, nipPetugas3, nipPetugas4, 
                                    nipPetugas5, nipPetugas6, nipPetugas7, nipPetugas8, 
                                    nipPetugas9, nipPetugas10, 
                                    nmUnit.getText(),
                                    wktSimpanExisting
                                }
                            );

                            JOptionPane.showMessageDialog(null, "Data berhasil diupdate..!!");
                            Valid.SetTgl(DTPCari1, Valid.SetTgl(tgl_beri.getSelectedItem() + ""));
                            emptTeks();
                           runBackground(() ->tampil());
                        }
                    } catch (Exception e) {
                        System.out.println("Error update data: " + e);
                        JOptionPane.showMessageDialog(null, "Gagal mengupdate data: " + e.getMessage());
                    }
                }
                // Jika pilihan NO, tidak melakukan apa-apa (stop)

            } else {
                // Data belum ada, simpan baru
                Sequel.menyimpan(
                    "pelaksana_pemberian_obat",
                    "'" + TNoRW.getText() + "',"
                  + "'" + Sequel.cariIsi("select now()") + "',"
                  + "'" + Valid.SetTgl(tgl_beri.getSelectedItem() + "") + "',"
                  + "'" + cmbSift.getSelectedItem().toString() + "',"
                  + "'" + nipPetugas1 + "',"
                  + "'" + nipPetugas2 + "',"
                  + "'" + nipPetugas3 + "',"
                  + "'" + nipPetugas4 + "',"
                  + "'" + nipPetugas5 + "',"
                  + "'" + nipPetugas6 + "',"
                  + "'" + nipPetugas7 + "',"
                  + "'" + nipPetugas8 + "',"
                  + "'" + nipPetugas9 + "',"
                  + "'" + nipPetugas10 + "',"
                  + "'" + nmUnit.getText() + "'",
                    "no_rawat,waktu_simpan,tgl_pemberian,sift,"
                  + "nip_petugas_jam1,nip_petugas_jam2,nip_petugas_jam3,nip_petugas_jam4,"
                  + "nip_petugas_jam5,nip_petugas_jam6,nip_petugas_jam7,nip_petugas_jam8,"
                  + "nip_petugas_jam9,nip_petugas_jam10,nm_unit"
                );

                JOptionPane.showMessageDialog(null, "Data berhasil disimpan..!!");
                Valid.SetTgl(DTPCari1, Valid.SetTgl(tgl_beri.getSelectedItem() + ""));
                emptTeks();
               runBackground(() ->tampil());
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
        if (wktSimpan.equals("")) {
            JOptionPane.showMessageDialog(null, "Silahkan pilih dulu salah satu datanya pada tabel..!!");
            tbPelaksana.requestFocus();
        } else {
            x = JOptionPane.showConfirmDialog(rootPane, "Yakin data mau dihapus..??", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (x == JOptionPane.YES_OPTION) {
                if (Sequel.queryu2tf("delete from pelaksana_pemberian_obat where waktu_simpan=?", 1, new String[]{
                    wktSimpan
                }) == true) {
                   runBackground(() ->tampil());
                    emptTeks();
                } else {
                    JOptionPane.showMessageDialog(null, "Gagal menghapus..!!");
                }
            }
        }
}//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnHapusActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnBatal, BtnEdit);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEditActionPerformed
        if (TNoRW.getText().trim().equals("")) {
            Valid.textKosong(TNoRW, "Pasien");
        } else if (
                (Tpetugas1.getText().trim().equals("") || nipPetugas1.equals("-")) &&
                (Tpetugas2.getText().trim().equals("") || nipPetugas2.equals("-")) &&
                (Tpetugas3.getText().trim().equals("") || nipPetugas3.equals("-")) &&
                (Tpetugas4.getText().trim().equals("") || nipPetugas4.equals("-")) &&
                (Tpetugas5.getText().trim().equals("") || nipPetugas5.equals("-")) &&
                (Tpetugas6.getText().trim().equals("") || nipPetugas6.equals("-")) &&
                (Tpetugas7.getText().trim().equals("") || nipPetugas7.equals("-")) &&
                (Tpetugas8.getText().trim().equals("") || nipPetugas8.equals("-")) &&
                (Tpetugas9.getText().trim().equals("") || nipPetugas9.equals("-")) &&
                (Tpetugas10.getText().trim().equals("") || nipPetugas10.equals("-"))
            ) {
                JOptionPane.showMessageDialog(null, "Silahkan isi minimal satu Nama Petugas Pelaksana (Jam 1 - Jam 10)..!!");
                Tpetugas1.requestFocus();
        } else if (wktSimpan.equals("")) {
            JOptionPane.showMessageDialog(null, "Silahkan pilih dulu salah satu datanya pada tabel..!!");
            tbPelaksana.requestFocus();
        } else {
            Sequel.mengedit("pelaksana_pemberian_obat", 
                "waktu_simpan=?", 
                "tgl_pemberian=?, sift=?, nip_petugas_jam1=?, nip_petugas_jam2=?, nip_petugas_jam3=?, nip_petugas_jam4=?, "
                + "nip_petugas_jam5=?, nip_petugas_jam6=?, nip_petugas_jam7=?, nip_petugas_jam8=?, nip_petugas_jam9=?, nip_petugas_jam10=?, nm_unit=?", 
                14, new String[]{
                    Valid.SetTgl(tgl_beri.getSelectedItem() + ""), 
                    cmbSift.getSelectedItem().toString(),
                    nipPetugas1, nipPetugas2, nipPetugas3, nipPetugas4, 
                    nipPetugas5, nipPetugas6, nipPetugas7, nipPetugas8, 
                    nipPetugas9, nipPetugas10, 
                    nmUnit.getText(),
                    wktSimpan
                }
            );
            
            JOptionPane.showMessageDialog(null, "Data berhasil diubah..!!");
            Valid.SetTgl(DTPCari1, Valid.SetTgl(tgl_beri.getSelectedItem() + ""));
            emptTeks();
           runBackground(() ->tampil());            
        }
}//GEN-LAST:event_BtnEditActionPerformed

    private void BtnEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnEditKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnEditActionPerformed(null);
        }else{
            Valid.pindah(evt, BtnHapus, BtnKeluar);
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

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCari.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            tbPelaksana.requestFocus();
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

    private void BtnCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyReleased
        // TODO add your handling code here:
}//GEN-LAST:event_BtnCariKeyReleased

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
       TCari.setText("");
      runBackground(() ->tampil());
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnAllActionPerformed(null);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void tbPelaksanaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbPelaksanaMouseClicked
        if(tabMode.getRowCount()!=0){
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbPelaksanaMouseClicked

    private void tbPelaksanaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbPelaksanaKeyPressed
        if(tabMode.getRowCount()!=0){
            if(evt.getKeyCode()==KeyEvent.VK_SHIFT){
                TCari.setText("");
                TCari.requestFocus();
            }           
        }
}//GEN-LAST:event_tbPelaksanaKeyPressed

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

    private void tbPelaksanaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbPelaksanaKeyReleased
        if(tabMode.getRowCount()!=0){
            if((evt.getKeyCode()==KeyEvent.VK_ENTER)||(evt.getKeyCode()==KeyEvent.VK_UP)||(evt.getKeyCode()==KeyEvent.VK_DOWN)){
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            }          
        }
    }//GEN-LAST:event_tbPelaksanaKeyReleased

    private void BtnPetugas1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas1ActionPerformed
        openCariPetugas(1);
    }//GEN-LAST:event_BtnPetugas1ActionPerformed

    private void BtnHapus1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus1ActionPerformed
        nipPetugas1 = "-";
        Tpetugas1.setText("-");
        chkSaya1.setSelected(false);
    }//GEN-LAST:event_BtnHapus1ActionPerformed

    private void chkSaya1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya1ActionPerformed
        if (chkSaya1.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas1 = "-";
                Tpetugas1.setText("-");
            } else {
                nipPetugas1 = akses.getkode();
                Tpetugas1.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas1 + "'"));
            }
        } else {
            nipPetugas1 = "-";
            Tpetugas1.setText("-");
        }
    }//GEN-LAST:event_chkSaya1ActionPerformed

    private void BtnPetugas2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas2ActionPerformed
        openCariPetugas(2);
    }//GEN-LAST:event_BtnPetugas2ActionPerformed

    private void BtnHapus2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus2ActionPerformed
        nipPetugas2 = "-";
        Tpetugas2.setText("-");
        chkSaya2.setSelected(false);
    }//GEN-LAST:event_BtnHapus2ActionPerformed

    private void chkSaya2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya2ActionPerformed
        if (chkSaya2.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas2 = "-";
                Tpetugas2.setText("-");
            } else {
                nipPetugas2 = akses.getkode();
                Tpetugas2.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas2 + "'"));
            }
        } else {
            nipPetugas2 = "-";
            Tpetugas2.setText("-");
        }
    }//GEN-LAST:event_chkSaya2ActionPerformed

    private void BtnPetugas3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas3ActionPerformed
        openCariPetugas(3);
    }//GEN-LAST:event_BtnPetugas3ActionPerformed

    private void BtnHapus3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus3ActionPerformed
        nipPetugas3 = "-";
        Tpetugas3.setText("-");
        chkSaya3.setSelected(false);
    }//GEN-LAST:event_BtnHapus3ActionPerformed

    private void chkSaya3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya3ActionPerformed
        if (chkSaya3.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas3 = "-";
                Tpetugas3.setText("-");
            } else {
                nipPetugas3 = akses.getkode();
                Tpetugas3.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas3 + "'"));
            }
        } else {
            nipPetugas3 = "-";
            Tpetugas3.setText("-");
        }
    }//GEN-LAST:event_chkSaya3ActionPerformed

    private void BtnPetugas4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas4ActionPerformed
        openCariPetugas(4);
    }//GEN-LAST:event_BtnPetugas4ActionPerformed

    private void BtnHapus4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus4ActionPerformed
        nipPetugas4 = "-";
        Tpetugas4.setText("-");
        chkSaya4.setSelected(false);
    }//GEN-LAST:event_BtnHapus4ActionPerformed

    private void chkSaya4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya4ActionPerformed
        if (chkSaya4.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas4 = "-";
                Tpetugas4.setText("-");
            } else {
                nipPetugas4 = akses.getkode();
                Tpetugas4.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas4 + "'"));
            }
        } else {
            nipPetugas4 = "-";
            Tpetugas4.setText("-");
        }
    }//GEN-LAST:event_chkSaya4ActionPerformed

    private void BtnPetugas5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas5ActionPerformed
        openCariPetugas(5);
    }//GEN-LAST:event_BtnPetugas5ActionPerformed

    private void BtnHapus5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus5ActionPerformed
        nipPetugas5 = "-";
        Tpetugas5.setText("-");
        chkSaya5.setSelected(false);
    }//GEN-LAST:event_BtnHapus5ActionPerformed

    private void chkSaya5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya5ActionPerformed
        if (chkSaya5.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas5 = "-";
                Tpetugas5.setText("-");
            } else {
                nipPetugas5 = akses.getkode();
                Tpetugas5.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas5 + "'"));
            }
        } else {
            nipPetugas5 = "-";
            Tpetugas5.setText("-");
        }
    }//GEN-LAST:event_chkSaya5ActionPerformed

    private void BtnPetugas6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas6ActionPerformed
        openCariPetugas(6);
    }//GEN-LAST:event_BtnPetugas6ActionPerformed

    private void BtnHapus6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus6ActionPerformed
        nipPetugas6 = "-";
        Tpetugas6.setText("-");
        chkSaya6.setSelected(false);
    }//GEN-LAST:event_BtnHapus6ActionPerformed

    private void chkSaya6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya6ActionPerformed
        if (chkSaya6.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas6 = "-";
                Tpetugas6.setText("-");
            } else {
                nipPetugas6 = akses.getkode();
                Tpetugas6.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas6 + "'"));
            }
        } else {
            nipPetugas6 = "-";
            Tpetugas6.setText("-");
        }
    }//GEN-LAST:event_chkSaya6ActionPerformed

    private void BtnPetugas7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas7ActionPerformed
        openCariPetugas(7);
    }//GEN-LAST:event_BtnPetugas7ActionPerformed

    private void BtnHapus7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus7ActionPerformed
        nipPetugas7 = "-";
        Tpetugas7.setText("-");
        chkSaya7.setSelected(false);
    }//GEN-LAST:event_BtnHapus7ActionPerformed

    private void chkSaya7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya7ActionPerformed
        if (chkSaya7.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas7 = "-";
                Tpetugas7.setText("-");
            } else {
                nipPetugas7 = akses.getkode();
                Tpetugas7.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas7 + "'"));
            }
        } else {
            nipPetugas7 = "-";
            Tpetugas7.setText("-");
        }
    }//GEN-LAST:event_chkSaya7ActionPerformed

    private void BtnPetugas8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas8ActionPerformed
        openCariPetugas(8);
    }//GEN-LAST:event_BtnPetugas8ActionPerformed

    private void BtnHapus8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus8ActionPerformed
        nipPetugas8 = "-";
        Tpetugas8.setText("-");
        chkSaya8.setSelected(false);
    }//GEN-LAST:event_BtnHapus8ActionPerformed

    private void chkSaya8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya8ActionPerformed
        if (chkSaya8.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas8 = "-";
                Tpetugas8.setText("-");
            } else {
                nipPetugas8 = akses.getkode();
                Tpetugas8.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas8 + "'"));
            }
        } else {
            nipPetugas8 = "-";
            Tpetugas8.setText("-");
        }
    }//GEN-LAST:event_chkSaya8ActionPerformed

    private void BtnObatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnObatActionPerformed
        tampilObat();        
        updatePetugasDisplay(false);
        //nmUnit.setText(Sequel.cariIsi("select nm_unit from pemberian_obat where no_rawat='" + TNoRW.getText() + "' and "
                //+ "tgl_pemberian='" + Valid.SetTgl(tgl_beri.getSelectedItem() + "") + "' order by waktu_simpan desc limit 1"));
    }//GEN-LAST:event_BtnObatActionPerformed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

    if (tabMode.getRowCount() == 0) {
        JOptionPane.showMessageDialog(null, 
            "Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
        BtnBatal.requestFocus();
    } else {
        try {
            // Generate HTML report untuk Petugas Pelaksana Pemberian Obat
            String htmlContent = generatePetugasObatReport();

            // Create temporary HTML file
            File tempFile = File.createTempFile("petugas_obat_report", ".html");
            tempFile.deleteOnExit();

            try (FileWriter writer = new FileWriter(tempFile, StandardCharsets.UTF_8)) {
                writer.write(htmlContent);
            }

            // Open in default browser for printing
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(tempFile.toURI());
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Tidak dapat membuka browser. File tersimpan di: " + tempFile.getAbsolutePath());
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error generating report: " + e.getMessage());
            e.printStackTrace();
        }
    }

    this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnPrintActionPerformed

    private String generatePetugasObatReport() {
    StringBuilder html = new StringBuilder();
    html.append("<!DOCTYPE html>\n")
        .append("<html>\n")
        .append("<head>\n")
        .append("    <meta charset='UTF-8'>\n")
        .append("    <title>Data Petugas Pelaksana Pemberian Obat</title>\n")
        .append("    <style>\n")
        .append(getPetugasObatCSS())
        .append("    </style>\n")
        .append("</head>\n")
        .append("<body>\n")
        .append("    <div class='report-container'>\n")
        .append(generateHeaderPetugasObat())
        .append(generateDataTablePetugasObat())
        .append("    </div>\n")
        .append("    <script>\n")
        .append("        window.onload = function() {\n")
        .append("            setTimeout(function() {\n")
        .append("                window.print();\n")
        .append("            }, 1000);\n")
        .append("        };\n")
        .append("    </script>\n")
        .append("</body>\n")
        .append("</html>");
    return html.toString();
}

private String getPetugasObatCSS() {
    StringBuilder css = new StringBuilder();
    css.append("@page {\n")
       .append("    size: A4 landscape;\n")
       .append("    margin: 0.3in;\n")
       .append("}\n\n")
       .append("body {\n")
       .append("    font-family: Arial, sans-serif;\n")
       .append("    font-size: 7pt;\n")
       .append("    margin: 0;\n")
       .append("    padding: 0;\n")
       .append("    background: white;\n")
       .append("}\n\n")
       .append(".report-container {\n")
       .append("    width: 100%;\n")
       .append("    max-width: 1050px;\n")
       .append("    margin: 0 auto;\n")
       .append("}\n\n")
       .append(".header {\n")
       .append("    margin-bottom: 10px;\n")
       .append("    padding: 5px 0;\n")
       .append("}\n\n")
       .append(".header-top {\n")
       .append("    display: flex;\n")
       .append("    align-items: center;\n")
       .append("    justify-content: space-between;\n")
       .append("    gap: 10px;\n")
       .append("    margin-bottom: 5px;\n")
       .append("}\n\n")
       .append(".logo {\n")
       .append("    flex-shrink: 0;\n")
       .append("    width: 70px;\n")
       .append("    height: 70px;\n")
       .append("    object-fit: contain;\n")
       .append("}\n\n")
       .append(".company-name {\n")
       .append("    flex-grow: 1;\n")
       .append("    display: flex;\n")
       .append("    align-items: center;\n")
       .append("    justify-content: left;\n")
       .append("}\n\n")
       .append(".company-title {\n")
       .append("    font-size: 16px;\n")
       .append("    font-weight: bold;\n")
       .append("    color: #333;\n")
       .append("    text-transform: uppercase;\n")
       .append("    letter-spacing: 1px;\n")
       .append("    margin: 0;\n")
       .append("}\n\n")
       .append(".hospital-info {\n")
       .append("    flex-shrink: 0;\n")
       .append("    width: 160px;\n")
       .append("    font-size: 9px;\n")
       .append("    line-height: 1.3;\n")
       .append("    text-align: left;\n")
       .append("}\n\n")
       .append(".header-divider {\n")
       .append("    border: none;\n")
       .append("    border-top: 2px solid #000;\n")
       .append("    margin: 5px 0;\n")
       .append("}\n\n")
       .append(".report-title {\n")
       .append("    font-size: 12pt;\n")
       .append("    font-weight: bold;\n")
       .append("    margin: 10px 0 5px 0;\n")
       .append("    text-transform: uppercase;\n")
       .append("}\n\n")
       .append(".date-range {\n")
       .append("    font-size: 9pt;\n")
       .append("    margin-bottom: 10px;\n")
       .append("}\n\n")
       .append(".data-table {\n")
       .append("    width: 100%;\n")
       .append("    border-collapse: collapse;\n")
       .append("    font-size: 6pt;\n")
       .append("    margin-top: 5px;\n")
       .append("}\n\n")
       .append(".data-table th,\n")
       .append(".data-table td {\n")
       .append("    border: 1px solid #333;\n")
       .append("    padding: 2px;\n")
       .append("    text-align: center;\n")
       .append("    vertical-align: middle;\n")
       .append("}\n\n")
       .append(".data-table th {\n")
       .append("    background-color: #f0f0f0;\n")
       .append("    font-weight: bold;\n")
       .append("    font-size: 6pt;\n")
       .append("}\n\n")
       .append(".data-table td {\n")
       .append("    font-size: 6pt;\n")
       .append("}\n\n")
       .append(".text-left {\n")
       .append("    text-align: left !important;\n")
       .append("}\n\n")
       .append(".nowrap {\n")
       .append("    white-space: nowrap;\n")
       .append("}\n\n")
       .append("@media print {\n")
       .append("    body {\n")
       .append("        -webkit-print-color-adjust: exact !important;\n")
       .append("        color-adjust: exact !important;\n")
       .append("    }\n")
       .append("    .report-container {\n")
       .append("        max-width: none;\n")
       .append("        width: 100%;\n")
       .append("    }\n")
       .append("    .data-table {\n")
       .append("        page-break-inside: auto;\n")
       .append("    }\n")
       .append("    .data-table tr {\n")
       .append("        page-break-inside: avoid;\n")
       .append("        page-break-after: auto;\n")
       .append("    }\n")
       .append("}\n");
    
    return css.toString();
}

private String generateHeaderPetugasObat() {
    StringBuilder header = new StringBuilder();
    header.append("<div class='header'>\n")
          .append("    <div class='header-top'>\n")
          .append("        <img src='data:image/png;base64,").append(getLogoBase64()).append("' class='logo' alt='Logo'>\n")
          .append("        <div class='company-name'>\n")
          .append("            <h1 class='company-title'>PT KALIMANTAN MEDIKA NUSANTARA</h1>\n")
          .append("        </div>\n")
          .append("        <div class='hospital-info'>\n")
          .append("            ").append(akses.getnamars()).append("<br>\n")
          .append("            ").append(akses.getalamatrs()).append("<br>\n")
          .append("            ").append(akses.getkabupatenrs()).append(", ").append(akses.getpropinsirs()).append("<br>\n")
          .append("            Email: ").append(akses.getemailrs()).append("<br>\n")
          .append("            Telp: ").append(akses.getkontakrs()).append("\n")
          .append("        </div>\n")
          .append("    </div>\n")
          .append("    <hr class='header-divider'>\n")
          .append("    <div class='report-title'>Data Petugas Pelaksana Pemberian Obat</div>\n")
          .append("    <div class='date-range'>Periode: ").append(DTPCari1.getSelectedItem())
          .append(" s.d ").append(DTPCari2.getSelectedItem()).append("</div>\n")
          .append("</div>\n");
    return header.toString();
}

private String generateDataTablePetugasObat() {
    StringBuilder table = new StringBuilder();
    String sql = buildQueryPetugasObat();

    table.append("<table class='data-table'>\n")
         .append("  <thead>\n")
         .append("    <tr>\n")
         .append("      <th rowspan='2'>No</th>\n")
         .append("      <th rowspan='2'>No. Rawat</th>\n")
         .append("      <th rowspan='2'>No. RM</th>\n")
         .append("      <th rowspan='2'>Nama Pasien</th>\n")
         .append("      <th rowspan='2'>Unit</th>\n")
         .append("      <th rowspan='2'>Tanggal</th>\n")
         .append("      <th rowspan='2'>Shift</th>\n")
         .append("      <th colspan='10'>Petugas Pemberian Obat</th>\n")
         .append("    </tr>\n")
         .append("    <tr>\n")
         .append("      <th>Jam 1</th>\n")
         .append("      <th>Jam 2</th>\n")
         .append("      <th>Jam 3</th>\n")
         .append("      <th>Jam 4</th>\n")
         .append("      <th>Jam 5</th>\n")
         .append("      <th>Jam 6</th>\n")
         .append("      <th>Jam 7</th>\n")
         .append("      <th>Jam 8</th>\n")
         .append("      <th>Jam 9</th>\n")
         .append("      <th>Jam 10</th>\n")
         .append("    </tr>\n")
         .append("  </thead>\n")
         .append("  <tbody>\n");

    try {
        PreparedStatement ps = koneksi.prepareStatement(sql);
        
        // set parameter pencarian untuk print
        for (int i = 1; i <= 39; i += 3) {
            ps.setString(i, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
            ps.setString(i + 1, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
            ps.setString(i + 2, "%" + TCari.getText().trim() + "%");
        }
        
        ResultSet rs = ps.executeQuery();
        int no = 1;

        while (rs.next()) {
            table.append("    <tr>\n")
                 .append("      <td>").append(no++).append("</td>\n")
                 .append("      <td class='nowrap'>").append(rs.getString("no_rawat")).append("</td>\n")
                 .append("      <td>").append(rs.getString("no_rkm_medis")).append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("nm_pasien")).append("</td>\n")
                 .append("      <td>").append(rs.getString("nm_unit")).append("</td>\n")
                 .append("      <td class='nowrap'>").append(rs.getString("tglberi")).append("</td>\n")
                 .append("      <td>").append(rs.getString("sift")).append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg1") != null ? rs.getString("ptg1") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg2") != null ? rs.getString("ptg2") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg3") != null ? rs.getString("ptg3") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg4") != null ? rs.getString("ptg4") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg5") != null ? rs.getString("ptg5") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg6") != null ? rs.getString("ptg6") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg7") != null ? rs.getString("ptg7") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg8") != null ? rs.getString("ptg8") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg9") != null ? rs.getString("ptg9") : "").append("</td>\n")
                 .append("      <td class='text-left'>").append(rs.getString("ptg10") != null ? rs.getString("ptg10") : "").append("</td>\n")
                 .append("    </tr>\n");
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        e.printStackTrace();
    }

    table.append("  </tbody>\n</table>\n");
    return table.toString();
}

private String buildQueryPetugasObat() {
    return "select pp.no_rawat, p.no_rkm_medis, p.nm_pasien, date_format(pp.tgl_pemberian,'%d-%m-%Y') tglberi, "
        + "pp.sift, pp.nm_unit, "
        + "pg1.nama ptg1, pg2.nama ptg2, pg3.nama ptg3, pg4.nama ptg4, pg5.nama ptg5, "
        + "pg6.nama ptg6, pg7.nama ptg7, pg8.nama ptg8, pg9.nama ptg9, pg10.nama ptg10 "
        + "from pelaksana_pemberian_obat pp "
        + "inner join reg_periksa rp on rp.no_rawat=pp.no_rawat "
        + "inner join pasien p on p.no_rkm_medis=rp.no_rkm_medis "
        + "left join pegawai pg1 on pg1.nik=pp.nip_petugas_jam1 "
        + "left join pegawai pg2 on pg2.nik=pp.nip_petugas_jam2 "
        + "left join pegawai pg3 on pg3.nik=pp.nip_petugas_jam3 "
        + "left join pegawai pg4 on pg4.nik=pp.nip_petugas_jam4 "
        + "left join pegawai pg5 on pg5.nik=pp.nip_petugas_jam5 "
        + "left join pegawai pg6 on pg6.nik=pp.nip_petugas_jam6 "
        + "left join pegawai pg7 on pg7.nik=pp.nip_petugas_jam7 "
        + "left join pegawai pg8 on pg8.nik=pp.nip_petugas_jam8 "
        + "left join pegawai pg9 on pg9.nik=pp.nip_petugas_jam9 "
        + "left join pegawai pg10 on pg10.nik=pp.nip_petugas_jam10 "
        + "where "
        + "(pp.tgl_pemberian between ? and ? and pp.no_rawat like ?) or "
        + "(pp.tgl_pemberian between ? and ? and p.no_rkm_medis like ?) or "
        + "(pp.tgl_pemberian between ? and ? and p.nm_pasien like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg1.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg2.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg3.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg4.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg5.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg6.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg7.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg8.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg9.nama like ?) or "
        + "(pp.tgl_pemberian between ? and ? and pg10.nama like ?) "
        + "order by pp.tgl_pemberian desc, pp.sift";
}

private String getLogoBase64() {
    try {
        // Get logo from database
        PreparedStatement ps = koneksi.prepareStatement("select setting.logo from setting");
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            byte[] logoBytes = rs.getBytes("logo");
            if (logoBytes != null) {
                return Base64.getEncoder().encodeToString(logoBytes);
            }
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    // Return default logo if not found
    return "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==";
}
  
    private void BtnPrintKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnPrintKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnPrintActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnHapus, BtnAll);
        }
    }//GEN-LAST:event_BtnPrintKeyPressed

    private void BtnCloseIn4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCloseIn4ActionPerformed
        WindowCetak.dispose();
       runBackground(() ->tampil());
        emptTeks();
    }//GEN-LAST:event_BtnCloseIn4ActionPerformed

    private void BtnCetakLapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCetakLapActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        Map<String, Object> param = new HashMap<>();
        param.put("namars", akses.getnamars());
        param.put("logo", Sequel.cariGambar("select logo from setting"));
        
        //semua rawat
        if (cmbJnsRawat.getSelectedIndex() == 2) {
            param.put("ruangan", "Semua");
            param.put("pelaksana", "Keterangan : -");

            if (cmbJnsObat1.getSelectedIndex() == 0) {
                if (Sequel.cariInteger("select count(-1) from pemberian_obat where tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                        + "and no_rawat='" + TNoRW.getText() + "'") == 0) {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan, silahkan ulangi lagi...!!!!");
                } else {
                    param.put("pemberian", "SEMUA JENIS PEMBERIAN OBAT");
                    if (Sequel.cariInteger("select count(-1) from pemberian_obat where cek_dobel='ya' and tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                            + "and no_rawat='" + TNoRW.getText() + "'") == 0) {
                        param.put("dobel_cek", "");
                    } else {
                        DobelCekObat(" like '%%'", Valid.SetTgl(tgl_beriCetak.getSelectedItem() + ""), "");
                        param.put("dobel_cek", dataDobelCek);
                    }
                    
                    Valid2.MyReport("rptCatatanBeriObat.jasper", "report", "::[ Catatan Laporan Pemberian Obat Pasien ]::",
                            "SELECT p.no_rkm_medis, concat(p.nm_pasien,' (',p.jk,')') nmpasien, concat(rp.umurdaftar,' ',rp.sttsumur,', ',date_format(p.tgl_lahir,'%d/%m/%Y')) umur, "
                            + "po.jenis_obat, po.nama_obat, po.dosis, po.cara_pemberian rute, concat('TANGGAL : ',date_format(po.tgl_pemberian, '%d-%m-%Y' )) tglberi, "
                            + "if(po.cek_jam1='ya',concat(time_format(po.jadwal_pemberian,'%H:%i'),if(po.ket1<>'',concat('\n',po.ket1),'')),'') jam1, "
                            + "if(po.cek_jam2='ya',concat(time_format(po.jadwal_pemberian2,'%H:%i'),if(po.ket2<>'',concat('\n',po.ket2),'')),'') jam2, "
                            + "if(po.cek_jam3='ya',concat(time_format(po.jadwal_pemberian3,'%H:%i'),if(po.ket3<>'',concat('\n',po.ket3),'')),'') jam3, "
                            + "if(po.cek_jam4='ya',concat(time_format(po.jadwal_pemberian4,'%H:%i'),if(po.ket4<>'',concat('\n',po.ket4),'')),'') jam4, "
                            + "if(po.cek_jam5='ya',concat(time_format(po.jadwal_pemberian5,'%H:%i'),if(po.ket5<>'',concat('\n',po.ket5),'')),'') jam5, "
                            + "if(po.cek_jam6='ya',concat(time_format(po.jadwal_pemberian6,'%H:%i'),if(po.ket6<>'',concat('\n',po.ket6),'')),'') jam6, "
                            + "if(po.cek_jam7='ya',concat(time_format(po.jadwal_pemberian7,'%H:%i'),if(po.ket7<>'',concat('\n',po.ket7),'')),'') jam7, "
                            + "if(po.cek_jam8='ya',concat(time_format(po.jadwal_pemberian8,'%H:%i'),if(po.ket8<>'',concat('\n',po.ket8),'')),'') jam8, "
                            + "if(po.cek_jam9='ya',concat(time_format(po.jadwal_pemberian9,'%H:%i'),if(po.ket9<>'',concat('\n',po.ket9),'')),'') jam9, "
                            + "if(po.cek_jam10='ya',concat(time_format(po.jadwal_pemberian10,'%H:%i'),if(po.ket10<>'',concat('\n',po.ket10),'')),'') jam10, po.jlh_sisa_obat "
                            + "FROM pemberian_obat po INNER JOIN reg_periksa rp ON rp.no_rawat=po.no_rawat INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis WHERE "
                            + "po.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and po.no_rawat='" + TNoRW.getText() + "' "
                            + "order by po.tgl_pemberian, po.waktu_simpan, po.nama_obat", param);
                   runBackground(() ->tampil());
                    emptTeks();
                    WindowCetak.dispose();
                }
            } else {
                if (Sequel.cariInteger("select count(-1) from pemberian_obat where tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                        + "and jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' and no_rawat='" + TNoRW.getText() + "'") == 0) {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan, silahkan ulangi lagi...!!!!");
                } else {
                    param.put("pemberian", "PEMBERIAN OBAT " + cmbJnsObat1.getSelectedItem());
                    if (Sequel.cariInteger("select count(-1) from pemberian_obat where cek_dobel='ya' and tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                            + "and jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' and no_rawat='" + TNoRW.getText() + "'") == 0) {
                        param.put("dobel_cek", "");
                    } else {
                        DobelCekObat(" like '%%'", Valid.SetTgl(tgl_beriCetak.getSelectedItem() + ""), cmbJnsObat1.getSelectedItem().toString());
                        param.put("dobel_cek", dataDobelCek);
                    }
                    
                    Valid2.MyReport("rptCatatanBeriObat.jasper", "report", "::[ Catatan Laporan Pemberian Obat Pasien ]::",
                            "SELECT p.no_rkm_medis, concat(p.nm_pasien,' (',p.jk,')') nmpasien, concat(rp.umurdaftar,' ',rp.sttsumur,', ',date_format(p.tgl_lahir,'%d/%m/%Y')) umur, "
                            + "po.jenis_obat, po.nama_obat, po.dosis, po.cara_pemberian rute, concat('TANGGAL : ',date_format(po.tgl_pemberian, '%d-%m-%Y' )) tglberi, "
                            + "if(po.cek_jam1='ya',concat(time_format(po.jadwal_pemberian,'%H:%i'),if(po.ket1<>'',concat('\n',po.ket1),'')),'') jam1, "
                            + "if(po.cek_jam2='ya',concat(time_format(po.jadwal_pemberian2,'%H:%i'),if(po.ket2<>'',concat('\n',po.ket2),'')),'') jam2, "
                            + "if(po.cek_jam3='ya',concat(time_format(po.jadwal_pemberian3,'%H:%i'),if(po.ket3<>'',concat('\n',po.ket3),'')),'') jam3, "
                            + "if(po.cek_jam4='ya',concat(time_format(po.jadwal_pemberian4,'%H:%i'),if(po.ket4<>'',concat('\n',po.ket4),'')),'') jam4, "
                            + "if(po.cek_jam5='ya',concat(time_format(po.jadwal_pemberian5,'%H:%i'),if(po.ket5<>'',concat('\n',po.ket5),'')),'') jam5, "
                            + "if(po.cek_jam6='ya',concat(time_format(po.jadwal_pemberian6,'%H:%i'),if(po.ket6<>'',concat('\n',po.ket6),'')),'') jam6, "
                            + "if(po.cek_jam7='ya',concat(time_format(po.jadwal_pemberian7,'%H:%i'),if(po.ket7<>'',concat('\n',po.ket7),'')),'') jam7, "
                            + "if(po.cek_jam8='ya',concat(time_format(po.jadwal_pemberian8,'%H:%i'),if(po.ket8<>'',concat('\n',po.ket8),'')),'') jam8, "
                            + "if(po.cek_jam9='ya',concat(time_format(po.jadwal_pemberian9,'%H:%i'),if(po.ket9<>'',concat('\n',po.ket9),'')),'') jam9, "
                            + "if(po.cek_jam10='ya',concat(time_format(po.jadwal_pemberian10,'%H:%i'),if(po.ket10<>'',concat('\n',po.ket10),'')),'') jam10, po.jlh_sisa_obat "
                            + "FROM pemberian_obat po INNER JOIN reg_periksa rp ON rp.no_rawat=po.no_rawat INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis WHERE "
                            + "po.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and po.jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' "
                            + "and po.no_rawat='" + TNoRW.getText() + "' order by po.tgl_pemberian, po.waktu_simpan, po.nama_obat", param);
                   runBackground(() ->tampil());
                    emptTeks();
                    WindowCetak.dispose();
                }
            }

            //rawat jalan
        } else if (cmbJnsRawat.getSelectedIndex() == 0) {
            param.put("ruangan", Sequel.cariIsi("select nm_unit from pemberian_obat where tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                    + "and no_rawat='" + TNoRW.getText() + "' and nm_unit='IGD' order by waktu_simpan desc limit 1"));
            param.put("pelaksana", Sequel.cariIsi("SELECT concat('Keterangan : \n',"
                    + "if(nip_petugas_jam1='-','',concat(' - Petugas Pelaksana (Jam 1) : ',pg1.nama)),'\n',"
                    + "if(nip_petugas_jam2='-','',concat(' - Petugas Pelaksana (Jam 2) : ',pg2.nama)),'\n',"
                    + "if(nip_petugas_jam3='-','',concat(' - Petugas Pelaksana (Jam 3) : ',pg3.nama)),'\n',"
                    + "if(nip_petugas_jam4='-','',concat(' - Petugas Pelaksana (Jam 4) : ',pg4.nama)),'\n',"
                    + "if(nip_petugas_jam5='-','',concat(' - Petugas Pelaksana (Jam 5) : ',pg5.nama)),'\n',"
                    + "if(nip_petugas_jam6='-','',concat(' - Petugas Pelaksana (Jam 6) : ',pg6.nama)),'\n',"
                    + "if(nip_petugas_jam7='-','',concat(' - Petugas Pelaksana (Jam 7) : ',pg7.nama)),'\n',"
                    + "if(nip_petugas_jam8='-','',concat(' - Petugas Pelaksana (Jam 8) : ',pg8.nama)),'\n',"
                    + "if(nip_petugas_jam9='-','',concat(' - Petugas Pelaksana (Jam 9) : ',pg9.nama)),'\n',"
                    + "if(nip_petugas_jam10='-','',concat(' - Petugas Pelaksana (Jam 10) : ',pg10.nama))) petugas "
                    + "FROM pelaksana_pemberian_obat pp inner join pegawai pg1 on pg1.nik=pp.nip_petugas_jam1 "
                    + "inner join pegawai pg2 on pg2.nik=pp.nip_petugas_jam2 inner join pegawai pg3 on pg3.nik=pp.nip_petugas_jam3 "
                    + "inner join pegawai pg4 on pg4.nik=pp.nip_petugas_jam4 inner join pegawai pg5 on pg5.nik=pp.nip_petugas_jam5 "
                    + "inner join pegawai pg6 on pg6.nik=pp.nip_petugas_jam6 inner join pegawai pg7 on pg7.nik=pp.nip_petugas_jam7 "
                    + "inner join pegawai pg8 on pg8.nik=pp.nip_petugas_jam8 inner join pegawai pg9 on pg9.nik=pp.nip_petugas_jam9 "
                    + "inner join pegawai pg10 on pg10.nik=pp.nip_petugas_jam10 WHERE pp.no_rawat='" + TNoRW.getText() + "' "
                    + "and pp.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and pp.nm_unit='" + nmUnit.getText() + "' order by pp.waktu_simpan desc"));

            if (cmbJnsObat1.getSelectedIndex() == 0) {
                if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit='IGD' and tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                        + "and no_rawat='" + TNoRW.getText() + "'") == 0) {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan, silahkan ulangi lagi...!!!!");
                } else {
                    param.put("pemberian", "SEMUA JENIS PEMBERIAN OBAT");
                    if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit='IGD' and cek_dobel='ya' and "
                            + "tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and no_rawat='" + TNoRW.getText() + "'") == 0) {
                        param.put("dobel_cek", "");
                    } else {
                        DobelCekObat("='IGD'", Valid.SetTgl(tgl_beriCetak.getSelectedItem() + ""), "");
                        param.put("dobel_cek", dataDobelCek);
                    }
                    
                    Valid2.MyReport("rptCatatanBeriObat.jasper", "report", "::[ Catatan Laporan Pemberian Obat Pasien ]::",
                            "SELECT p.no_rkm_medis, concat(p.nm_pasien,' (',p.jk,')') nmpasien, concat(rp.umurdaftar,' ',rp.sttsumur,', ',date_format(p.tgl_lahir,'%d/%m/%Y')) umur, "
                            + "po.jenis_obat, po.nama_obat, po.dosis, po.cara_pemberian rute, concat('TANGGAL : ',date_format(po.tgl_pemberian, '%d-%m-%Y' )) tglberi, "
                            + "if(po.cek_jam1='ya',concat(time_format(po.jadwal_pemberian,'%H:%i'),if(po.ket1<>'',concat('\n',po.ket1),'')),'') jam1, "
                            + "if(po.cek_jam2='ya',concat(time_format(po.jadwal_pemberian2,'%H:%i'),if(po.ket2<>'',concat('\n',po.ket2),'')),'') jam2, "
                            + "if(po.cek_jam3='ya',concat(time_format(po.jadwal_pemberian3,'%H:%i'),if(po.ket3<>'',concat('\n',po.ket3),'')),'') jam3, "
                            + "if(po.cek_jam4='ya',concat(time_format(po.jadwal_pemberian4,'%H:%i'),if(po.ket4<>'',concat('\n',po.ket4),'')),'') jam4, "
                            + "if(po.cek_jam5='ya',concat(time_format(po.jadwal_pemberian5,'%H:%i'),if(po.ket5<>'',concat('\n',po.ket5),'')),'') jam5, "
                            + "if(po.cek_jam6='ya',concat(time_format(po.jadwal_pemberian6,'%H:%i'),if(po.ket6<>'',concat('\n',po.ket6),'')),'') jam6, "
                            + "if(po.cek_jam7='ya',concat(time_format(po.jadwal_pemberian7,'%H:%i'),if(po.ket7<>'',concat('\n',po.ket7),'')),'') jam7, "
                            + "if(po.cek_jam8='ya',concat(time_format(po.jadwal_pemberian8,'%H:%i'),if(po.ket8<>'',concat('\n',po.ket8),'')),'') jam8, "
                            + "if(po.cek_jam9='ya',concat(time_format(po.jadwal_pemberian9,'%H:%i'),if(po.ket9<>'',concat('\n',po.ket9),'')),'') jam9, "
                            + "if(po.cek_jam10='ya',concat(time_format(po.jadwal_pemberian10,'%H:%i'),if(po.ket10<>'',concat('\n',po.ket10),'')),'') jam10, po.jlh_sisa_obat "
                            + "FROM pemberian_obat po INNER JOIN reg_periksa rp ON rp.no_rawat=po.no_rawat INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis WHERE "
                            + "po.nm_unit='IGD' and po.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and po.no_rawat='" + TNoRW.getText() + "' "
                            + "order by po.tgl_pemberian, po.waktu_simpan, po.nama_obat", param);
                   runBackground(() ->tampil());
                    emptTeks();
                    WindowCetak.dispose();
                }
            } else {
                if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit='IGD' and tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                        + "and jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' and no_rawat='" + TNoRW.getText() + "'") == 0) {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan, silahkan ulangi lagi...!!!!");
                } else {
                    param.put("pemberian", "PEMBERIAN OBAT " + cmbJnsObat1.getSelectedItem());
                    if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit='IGD' and cek_dobel='ya' and "
                            + "tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and "
                            + "jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' and no_rawat='" + TNoRW.getText() + "'") == 0) {
                        param.put("dobel_cek", "");
                    } else {
                        DobelCekObat("='IGD'", Valid.SetTgl(tgl_beriCetak.getSelectedItem() + ""), cmbJnsObat1.getSelectedItem().toString());
                        param.put("dobel_cek", dataDobelCek);
                    }
                    
                    Valid2.MyReport("rptCatatanBeriObat.jasper", "report", "::[ Catatan Laporan Pemberian Obat Pasien ]::",
                            "SELECT p.no_rkm_medis, concat(p.nm_pasien,' (',p.jk,')') nmpasien, concat(rp.umurdaftar,' ',rp.sttsumur,', ',date_format(p.tgl_lahir,'%d/%m/%Y')) umur, "
                            + "po.jenis_obat, po.nama_obat, po.dosis, po.cara_pemberian rute, concat('TANGGAL : ',date_format(po.tgl_pemberian, '%d-%m-%Y' )) tglberi, "
                            + "if(po.cek_jam1='ya',concat(time_format(po.jadwal_pemberian,'%H:%i'),if(po.ket1<>'',concat('\n',po.ket1),'')),'') jam1, "
                            + "if(po.cek_jam2='ya',concat(time_format(po.jadwal_pemberian2,'%H:%i'),if(po.ket2<>'',concat('\n',po.ket2),'')),'') jam2, "
                            + "if(po.cek_jam3='ya',concat(time_format(po.jadwal_pemberian3,'%H:%i'),if(po.ket3<>'',concat('\n',po.ket3),'')),'') jam3, "
                            + "if(po.cek_jam4='ya',concat(time_format(po.jadwal_pemberian4,'%H:%i'),if(po.ket4<>'',concat('\n',po.ket4),'')),'') jam4, "
                            + "if(po.cek_jam5='ya',concat(time_format(po.jadwal_pemberian5,'%H:%i'),if(po.ket5<>'',concat('\n',po.ket5),'')),'') jam5, "
                            + "if(po.cek_jam6='ya',concat(time_format(po.jadwal_pemberian6,'%H:%i'),if(po.ket6<>'',concat('\n',po.ket6),'')),'') jam6, "
                            + "if(po.cek_jam7='ya',concat(time_format(po.jadwal_pemberian7,'%H:%i'),if(po.ket7<>'',concat('\n',po.ket7),'')),'') jam7, "
                            + "if(po.cek_jam8='ya',concat(time_format(po.jadwal_pemberian8,'%H:%i'),if(po.ket8<>'',concat('\n',po.ket8),'')),'') jam8, "
                            + "if(po.cek_jam9='ya',concat(time_format(po.jadwal_pemberian9,'%H:%i'),if(po.ket9<>'',concat('\n',po.ket9),'')),'') jam9, "
                            + "if(po.cek_jam10='ya',concat(time_format(po.jadwal_pemberian10,'%H:%i'),if(po.ket10<>'',concat('\n',po.ket10),'')),'') jam10, po.jlh_sisa_obat "
                            + "FROM pemberian_obat po INNER JOIN reg_periksa rp ON rp.no_rawat=po.no_rawat INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis WHERE "
                            + "po.nm_unit='IGD' and po.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                            + "and po.jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' and po.no_rawat='" + TNoRW.getText() + "' "
                            + "order by po.tgl_pemberian, po.waktu_simpan, po.nama_obat", param);
                   runBackground(() ->tampil());
                    emptTeks();
                    WindowCetak.dispose();
                }
            }

            //rawat inap
        } else if (cmbJnsRawat.getSelectedIndex() == 1) {
            param.put("ruangan", Sequel.cariIsi("select nm_unit from pemberian_obat where tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                    + "and no_rawat='" + TNoRW.getText() + "' and nm_unit<>'IGD' order by waktu_simpan desc limit 1"));
            param.put("pelaksana", Sequel.cariIsi("SELECT concat('Keterangan : \n',"
                    + "if(nip_petugas_jam1='-','',concat(' - Petugas Pelaksana (Jam 1) : ',pg1.nama)),'\n',"
                    + "if(nip_petugas_jam2='-','',concat(' - Petugas Pelaksana (Jam 2) : ',pg2.nama)),'\n',"
                    + "if(nip_petugas_jam3='-','',concat(' - Petugas Pelaksana (Jam 3) : ',pg3.nama)),'\n',"
                    + "if(nip_petugas_jam4='-','',concat(' - Petugas Pelaksana (Jam 4) : ',pg4.nama)),'\n',"
                    + "if(nip_petugas_jam5='-','',concat(' - Petugas Pelaksana (Jam 5) : ',pg5.nama)),'\n',"
                    + "if(nip_petugas_jam6='-','',concat(' - Petugas Pelaksana (Jam 6) : ',pg6.nama)),'\n',"
                    + "if(nip_petugas_jam7='-','',concat(' - Petugas Pelaksana (Jam 7) : ',pg7.nama)),'\n',"
                    + "if(nip_petugas_jam8='-','',concat(' - Petugas Pelaksana (Jam 8) : ',pg8.nama)),'\n',"
                    + "if(nip_petugas_jam9='-','',concat(' - Petugas Pelaksana (Jam 9) : ',pg9.nama)),'\n',"
                    + "if(nip_petugas_jam10='-','',concat(' - Petugas Pelaksana (Jam 10) : ',pg10.nama))) petugas "
                    + "FROM pelaksana_pemberian_obat pp inner join pegawai pg1 on pg1.nik=pp.nip_petugas_jam1 "
                    + "inner join pegawai pg2 on pg2.nik=pp.nip_petugas_jam2 inner join pegawai pg3 on pg3.nik=pp.nip_petugas_jam3 "
                    + "inner join pegawai pg4 on pg4.nik=pp.nip_petugas_jam4 inner join pegawai pg5 on pg5.nik=pp.nip_petugas_jam5 "
                    + "inner join pegawai pg6 on pg6.nik=pp.nip_petugas_jam6 inner join pegawai pg7 on pg7.nik=pp.nip_petugas_jam7 "
                    + "inner join pegawai pg8 on pg8.nik=pp.nip_petugas_jam8 inner join pegawai pg9 on pg9.nik=pp.nip_petugas_jam9 "
                    + "inner join pegawai pg10 on pg10.nik=pp.nip_petugas_jam10 WHERE pp.no_rawat='" + TNoRW.getText() + "' "
                    + "and pp.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and pp.nm_unit='" + nmUnit.getText() + "' order by pp.waktu_simpan desc"));
            
            if (cmbJnsObat1.getSelectedIndex() == 0) {
                if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit<>'IGD' and tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                        + "and no_rawat='" + TNoRW.getText() + "'") == 0) {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan, silahkan ulangi lagi...!!!!");
                } else {
                    param.put("pemberian", "SEMUA JENIS PEMBERIAN OBAT");
                    if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit<>'IGD' and cek_dobel='ya' and "
                            + "tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and no_rawat='" + TNoRW.getText() + "'") == 0) {
                        param.put("dobel_cek", "");
                    } else {
                        DobelCekObat("<>'IGD'", Valid.SetTgl(tgl_beriCetak.getSelectedItem() + ""), "");
                        param.put("dobel_cek", dataDobelCek);
                    }
                    
                    Valid2.MyReport("rptCatatanBeriObat.jasper", "report", "::[ Catatan Laporan Pemberian Obat Pasien ]::",
                            "SELECT p.no_rkm_medis, concat(p.nm_pasien,' (',p.jk,')') nmpasien, concat(rp.umurdaftar,' ',rp.sttsumur,', ',date_format(p.tgl_lahir,'%d/%m/%Y')) umur, "
                            + "po.jenis_obat, po.nama_obat, po.dosis, po.cara_pemberian rute, concat('TANGGAL : ',date_format(po.tgl_pemberian, '%d-%m-%Y' )) tglberi, "
                            + "if(po.cek_jam1='ya',concat(time_format(po.jadwal_pemberian,'%H:%i'),if(po.ket1<>'',concat('\n',po.ket1),'')),'') jam1, "
                            + "if(po.cek_jam2='ya',concat(time_format(po.jadwal_pemberian2,'%H:%i'),if(po.ket2<>'',concat('\n',po.ket2),'')),'') jam2, "
                            + "if(po.cek_jam3='ya',concat(time_format(po.jadwal_pemberian3,'%H:%i'),if(po.ket3<>'',concat('\n',po.ket3),'')),'') jam3, "
                            + "if(po.cek_jam4='ya',concat(time_format(po.jadwal_pemberian4,'%H:%i'),if(po.ket4<>'',concat('\n',po.ket4),'')),'') jam4, "
                            + "if(po.cek_jam5='ya',concat(time_format(po.jadwal_pemberian5,'%H:%i'),if(po.ket5<>'',concat('\n',po.ket5),'')),'') jam5, "
                            + "if(po.cek_jam6='ya',concat(time_format(po.jadwal_pemberian6,'%H:%i'),if(po.ket6<>'',concat('\n',po.ket6),'')),'') jam6, "
                            + "if(po.cek_jam7='ya',concat(time_format(po.jadwal_pemberian7,'%H:%i'),if(po.ket7<>'',concat('\n',po.ket7),'')),'') jam7, "
                            + "if(po.cek_jam8='ya',concat(time_format(po.jadwal_pemberian8,'%H:%i'),if(po.ket8<>'',concat('\n',po.ket8),'')),'') jam8, "
                            + "if(po.cek_jam9='ya',concat(time_format(po.jadwal_pemberian9,'%H:%i'),if(po.ket9<>'',concat('\n',po.ket9),'')),'') jam9, "
                            + "if(po.cek_jam10='ya',concat(time_format(po.jadwal_pemberian10,'%H:%i'),if(po.ket10<>'',concat('\n',po.ket10),'')),'') jam10, po.jlh_sisa_obat "
                            + "FROM pemberian_obat po INNER JOIN reg_periksa rp ON rp.no_rawat=po.no_rawat INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis WHERE "
                            + "po.nm_unit<>'IGD' and po.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and po.no_rawat='" + TNoRW.getText() + "' "
                            + "order by po.tgl_pemberian, po.waktu_simpan, po.nama_obat", param);
                   runBackground(() ->tampil());
                    emptTeks();
                    WindowCetak.dispose();
                }
            } else {
                if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit<>'IGD' and tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' "
                        + "and jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' and no_rawat='" + TNoRW.getText() + "'") == 0) {
                    JOptionPane.showMessageDialog(null, "Data tidak ditemukan, silahkan ulangi lagi...!!!!");
                } else {
                    param.put("pemberian", "PEMBERIAN OBAT " + cmbJnsObat1.getSelectedItem());
                    if (Sequel.cariInteger("select count(-1) from pemberian_obat where nm_unit<>'IGD' and cek_dobel='ya' and "
                            + "tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and no_rawat='" + TNoRW.getText() + "' "
                            + "and jenis_obat='" + cmbJnsObat1.getSelectedItem() + "'") == 0) {
                        param.put("dobel_cek", "");
                    } else {
                        DobelCekObat("<>'IGD'", Valid.SetTgl(tgl_beriCetak.getSelectedItem() + ""), cmbJnsObat1.getSelectedItem().toString());
                        param.put("dobel_cek", dataDobelCek);
                    }
                    
                    Valid2.MyReport("rptCatatanBeriObat.jasper", "report", "::[ Catatan Laporan Pemberian Obat Pasien ]::",
                            "SELECT p.no_rkm_medis, concat(p.nm_pasien,' (',p.jk,')') nmpasien, concat(rp.umurdaftar,' ',rp.sttsumur,', ',date_format(p.tgl_lahir,'%d/%m/%Y')) umur, "
                            + "po.jenis_obat, po.nama_obat, po.dosis, po.cara_pemberian rute, concat('TANGGAL : ',date_format(po.tgl_pemberian, '%d-%m-%Y' )) tglberi, "
                            + "if(po.cek_jam1='ya',concat(time_format(po.jadwal_pemberian,'%H:%i'),if(po.ket1<>'',concat('\n',po.ket1),'')),'') jam1, "
                            + "if(po.cek_jam2='ya',concat(time_format(po.jadwal_pemberian2,'%H:%i'),if(po.ket2<>'',concat('\n',po.ket2),'')),'') jam2, "
                            + "if(po.cek_jam3='ya',concat(time_format(po.jadwal_pemberian3,'%H:%i'),if(po.ket3<>'',concat('\n',po.ket3),'')),'') jam3, "
                            + "if(po.cek_jam4='ya',concat(time_format(po.jadwal_pemberian4,'%H:%i'),if(po.ket4<>'',concat('\n',po.ket4),'')),'') jam4, "
                            + "if(po.cek_jam5='ya',concat(time_format(po.jadwal_pemberian5,'%H:%i'),if(po.ket5<>'',concat('\n',po.ket5),'')),'') jam5, "
                            + "if(po.cek_jam6='ya',concat(time_format(po.jadwal_pemberian6,'%H:%i'),if(po.ket6<>'',concat('\n',po.ket6),'')),'') jam6, "
                            + "if(po.cek_jam7='ya',concat(time_format(po.jadwal_pemberian7,'%H:%i'),if(po.ket7<>'',concat('\n',po.ket7),'')),'') jam7, "
                            + "if(po.cek_jam8='ya',concat(time_format(po.jadwal_pemberian8,'%H:%i'),if(po.ket8<>'',concat('\n',po.ket8),'')),'') jam8, "
                            + "if(po.cek_jam9='ya',concat(time_format(po.jadwal_pemberian9,'%H:%i'),if(po.ket9<>'',concat('\n',po.ket9),'')),'') jam9, "
                            + "if(po.cek_jam10='ya',concat(time_format(po.jadwal_pemberian10,'%H:%i'),if(po.ket10<>'',concat('\n',po.ket10),'')),'') jam10, po.jlh_sisa_obat "
                            + "FROM pemberian_obat po INNER JOIN reg_periksa rp ON rp.no_rawat=po.no_rawat INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis WHERE "
                            + "po.nm_unit<>'IGD' and po.tgl_pemberian='" + Valid.SetTgl(tgl_beriCetak.getSelectedItem() + "") + "' and po.jenis_obat='" + cmbJnsObat1.getSelectedItem() + "' "
                            + "and po.no_rawat='" + TNoRW.getText() + "' order by po.tgl_pemberian, po.waktu_simpan, po.nama_obat", param);
                   runBackground(() ->tampil());
                    emptTeks();
                    WindowCetak.dispose();
                }
            }
        }
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnCetakLapActionPerformed

    private void BtnPetugas9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas9ActionPerformed
        openCariPetugas(9);
    }//GEN-LAST:event_BtnPetugas9ActionPerformed

    private void BtnHapus9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus9ActionPerformed
        nipPetugas9 = "-";
        Tpetugas9.setText("-");
        chkSaya9.setSelected(false);
    }//GEN-LAST:event_BtnHapus9ActionPerformed

    private void chkSaya9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya9ActionPerformed
        if (chkSaya9.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas9 = "-";
                Tpetugas9.setText("-");
            } else {
                nipPetugas9 = akses.getkode();
                Tpetugas9.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas9 + "'"));
            }
        } else {
            nipPetugas9 = "-";
            Tpetugas9.setText("-");
        }
    }//GEN-LAST:event_chkSaya9ActionPerformed

    private void BtnPetugas10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPetugas10ActionPerformed
        openCariPetugas(10);
    }//GEN-LAST:event_BtnPetugas10ActionPerformed

    private void BtnHapus10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapus10ActionPerformed
        nipPetugas10 = "-";
        Tpetugas10.setText("-");
        chkSaya10.setSelected(false);
    }//GEN-LAST:event_BtnHapus10ActionPerformed

    private void chkSaya10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSaya10ActionPerformed
        if (chkSaya10.isSelected() == true) {
            if (akses.getadmin() == true) {
                nipPetugas10 = "-";
                Tpetugas10.setText("-");
            } else {
                nipPetugas10 = akses.getkode();
                Tpetugas10.setText(Sequel.cariIsi("select nama from pegawai where nik='" + nipPetugas10 + "'"));
            }
        } else {
            nipPetugas10 = "-";
            Tpetugas10.setText("-");
        }
    }//GEN-LAST:event_chkSaya10ActionPerformed

    private void tbObatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbObatMouseClicked
        updatePetugasDisplay(true);
    }//GEN-LAST:event_tbObatMouseClicked

    private void tbObatKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbObatKeyReleased
        if(tabMode1.getRowCount() != 0) {
            if((evt.getKeyCode() == KeyEvent.VK_ENTER) || 
               (evt.getKeyCode() == KeyEvent.VK_UP) || 
               (evt.getKeyCode() == KeyEvent.VK_DOWN)) {
                try {
                    updatePetugasDisplay(true);
                } catch (java.lang.NullPointerException e) {
                }
            }
        }
    }//GEN-LAST:event_tbObatKeyReleased

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgPelaksanaPemberiObat dialog = new DlgPelaksanaPemberiObat(new javax.swing.JFrame(), true);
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
    private widget.Button BtnCetakLap;
    private widget.Button BtnCloseIn4;
    private widget.Button BtnEdit;
    private widget.Button BtnHapus;
    private widget.Button BtnHapus1;
    private widget.Button BtnHapus10;
    private widget.Button BtnHapus2;
    private widget.Button BtnHapus3;
    private widget.Button BtnHapus4;
    private widget.Button BtnHapus5;
    private widget.Button BtnHapus6;
    private widget.Button BtnHapus7;
    private widget.Button BtnHapus8;
    private widget.Button BtnHapus9;
    private widget.Button BtnKeluar;
    private widget.Button BtnObat;
    private widget.Button BtnPetugas1;
    private widget.Button BtnPetugas10;
    private widget.Button BtnPetugas2;
    private widget.Button BtnPetugas3;
    private widget.Button BtnPetugas4;
    private widget.Button BtnPetugas5;
    private widget.Button BtnPetugas6;
    private widget.Button BtnPetugas7;
    private widget.Button BtnPetugas8;
    private widget.Button BtnPetugas9;
    private widget.Button BtnPrint;
    private widget.Button BtnSimpan;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.Label LCount1;
    private widget.ScrollPane Scroll;
    private widget.ScrollPane Scroll1;
    private widget.TextBox TCari;
    private widget.TextBox TNmPasien;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRW;
    private widget.TextBox Tpetugas1;
    private widget.TextBox Tpetugas10;
    private widget.TextBox Tpetugas2;
    private widget.TextBox Tpetugas3;
    private widget.TextBox Tpetugas4;
    private widget.TextBox Tpetugas5;
    private widget.TextBox Tpetugas6;
    private widget.TextBox Tpetugas7;
    private widget.TextBox Tpetugas8;
    private widget.TextBox Tpetugas9;
    private javax.swing.JDialog WindowCetak;
    private widget.CekBox chkSaya1;
    private widget.CekBox chkSaya10;
    private widget.CekBox chkSaya2;
    private widget.CekBox chkSaya3;
    private widget.CekBox chkSaya4;
    private widget.CekBox chkSaya5;
    private widget.CekBox chkSaya6;
    private widget.CekBox chkSaya7;
    private widget.CekBox chkSaya8;
    private widget.CekBox chkSaya9;
    private widget.ComboBox cmbJnsObat1;
    private widget.ComboBox cmbJnsRawat;
    private widget.ComboBox cmbSift;
    private widget.InternalFrame internalFrame1;
    private widget.InternalFrame internalFrame5;
    private widget.Label jLabel12;
    private widget.Label jLabel13;
    private widget.Label jLabel16;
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
    private widget.Label jLabel30;
    private widget.Label jLabel31;
    private widget.Label jLabel32;
    private widget.Label jLabel5;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private widget.Label jLabel8;
    private javax.swing.JPanel jPanel3;
    private widget.TextBox nmUnit;
    private widget.panelisi panelGlass10;
    private widget.panelisi panelGlass11;
    private widget.panelisi panelGlass12;
    private widget.panelisi panelGlass7;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollPane5;
    private widget.Table tbObat;
    private widget.Table tbPelaksana;
    private widget.Tanggal tgl_beri;
    private widget.Tanggal tgl_beriCetak;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
    Valid.tabelKosong(tabMode);
    
    try {
        // Query dengan LEFT JOIN untuk handle petugas yang bisa null
        String sql = "SELECT pp.no_rawat, p.no_rkm_medis, p.nm_pasien, " +
                     "date_format(pp.tgl_pemberian,'%d-%m-%Y') tglberi, " +
                     "pg1.nama ptg1, pg2.nama ptg2, pg3.nama ptg3, pg4.nama ptg4, pg5.nama ptg5, " +
                     "pg6.nama ptg6, pg7.nama ptg7, pg8.nama ptg8, pg9.nama ptg9, pg10.nama ptg10, " +
                     "pp.nip_petugas_jam1, pp.nip_petugas_jam2, pp.nip_petugas_jam3, pp.nip_petugas_jam4, pp.nip_petugas_jam5, " +
                     "pp.nip_petugas_jam6, pp.nip_petugas_jam7, pp.nip_petugas_jam8, pp.nip_petugas_jam9, pp.nip_petugas_jam10, " +
                     "pp.tgl_pemberian, pp.sift, pp.nm_unit, pp.waktu_simpan " +
                     "FROM pelaksana_pemberian_obat pp " +
                     "INNER JOIN reg_periksa rp ON rp.no_rawat=pp.no_rawat " +
                     "INNER JOIN pasien p ON p.no_rkm_medis=rp.no_rkm_medis " +
                     "LEFT JOIN pegawai pg1 ON pg1.nik=pp.nip_petugas_jam1 " +
                     "LEFT JOIN pegawai pg2 ON pg2.nik=pp.nip_petugas_jam2 " +
                     "LEFT JOIN pegawai pg3 ON pg3.nik=pp.nip_petugas_jam3 " +
                     "LEFT JOIN pegawai pg4 ON pg4.nik=pp.nip_petugas_jam4 " +
                     "LEFT JOIN pegawai pg5 ON pg5.nik=pp.nip_petugas_jam5 " +
                     "LEFT JOIN pegawai pg6 ON pg6.nik=pp.nip_petugas_jam6 " +
                     "LEFT JOIN pegawai pg7 ON pg7.nik=pp.nip_petugas_jam7 " +
                     "LEFT JOIN pegawai pg8 ON pg8.nik=pp.nip_petugas_jam8 " +
                     "LEFT JOIN pegawai pg9 ON pg9.nik=pp.nip_petugas_jam9 " +
                     "LEFT JOIN pegawai pg10 ON pg10.nik=pp.nip_petugas_jam10 " +
                     "WHERE pp.tgl_pemberian BETWEEN ? AND ? " +
                     "AND (pp.no_rawat LIKE ? OR p.no_rkm_medis LIKE ? OR p.nm_pasien LIKE ? " +
                     "OR pg1.nama LIKE ? OR pg2.nama LIKE ? OR pg3.nama LIKE ? OR pg4.nama LIKE ? OR pg5.nama LIKE ? " +
                     "OR pg6.nama LIKE ? OR pg7.nama LIKE ? OR pg8.nama LIKE ? OR pg9.nama LIKE ? OR pg10.nama LIKE ?) ";
        
        // Filter shift - SELALU filter berdasarkan nilai shift yang dipilih
        String shift = cmbSift.getSelectedItem().toString();
        sql += "AND pp.sift = ? "; // Selalu filter, termasuk untuk "-"
        
        // Filter unit jika ada (opsional, tergantung kebutuhan)
        // sql += "AND pp.nm_unit = ? ";
        
        sql += "ORDER BY pp.tgl_pemberian DESC, pp.sift";
        
        ps = koneksi.prepareStatement(sql);
        
        // Set parameter tanggal dan search
        String searchKeyword = "%" + TCari.getText().trim() + "%";
        ps.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
        ps.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
        
        // Set search keyword untuk semua field (13 kali)
        for (int i = 3; i <= 15; i++) {
            ps.setString(i, searchKeyword);
        }
        
        // Set shift - SELALU diset (termasuk "-")
        ps.setString(16, shift);
        
        try {
            rs = ps.executeQuery();
            while (rs.next()) {
                // Ambil nm_unit dari tabel pemberian_obat
                String nmUnit = Sequel.cariIsi(
                    "SELECT nm_unit FROM pemberian_obat " +
                    "WHERE no_rawat='" + rs.getString("no_rawat") + "' " +
                    "AND tgl_pemberian='" + rs.getString("tgl_pemberian") + "' " +
                    "AND nm_unit='" + rs.getString("nm_unit") + "' LIMIT 1"
                );
                
                tabMode.addRow(new Object[]{
                    rs.getString("no_rawat"),           // 0
                    rs.getString("no_rkm_medis"),       // 1
                    rs.getString("nm_pasien"),          // 2
                    nmUnit,                              // 3
                    rs.getString("tglberi"),            // 4
                    rs.getString("ptg1"),               // 5
                    rs.getString("ptg2"),               // 6
                    rs.getString("ptg3"),               // 7
                    rs.getString("ptg4"),               // 8
                    rs.getString("ptg5"),               // 9
                    rs.getString("ptg6"),               // 10
                    rs.getString("ptg7"),               // 11
                    rs.getString("ptg8"),               // 12
                    rs.getString("ptg9"),               // 13
                    rs.getString("ptg10"),              // 14
                    rs.getString("nip_petugas_jam1"),   // 15
                    rs.getString("nip_petugas_jam2"),   // 16
                    rs.getString("nip_petugas_jam3"),   // 17
                    rs.getString("nip_petugas_jam4"),   // 18
                    rs.getString("nip_petugas_jam5"),   // 19
                    rs.getString("nip_petugas_jam6"),   // 20
                    rs.getString("nip_petugas_jam7"),   // 21
                    rs.getString("nip_petugas_jam8"),   // 22
                    rs.getString("nip_petugas_jam9"),   // 23
                    rs.getString("nip_petugas_jam10"),  // 24
                    rs.getString("tgl_pemberian"),      // 25
                    rs.getString("nm_unit"),            // 26
                    rs.getString("waktu_simpan"),       // 27
                    rs.getString("sift")                // 28
                });
            }
        } catch (Exception e) {
            System.out.println("Notif tampil (inner): " + e);
        } finally {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
        }
        
    } catch (Exception e) {
        System.out.println("Notifikasi tampil: " + e);
        e.printStackTrace();
    }
    
    LCount.setText("" + tabMode.getRowCount());
}
    
/**
 * Pilih baris yang sesuai di tabel pelaksana berdasarkan waktu simpan
 */
private void selectMatchingRowInPelaksana() {
    if (wktSimpan == null || wktSimpan.isEmpty()) {
        return;
    }
    
    // waktu_simpan ada di kolom index 27
    int wktSimpanColIndex = 27;
    
    for (int i = 0; i < tbPelaksana.getRowCount(); i++) {
        Object cellValue = tbPelaksana.getValueAt(i, wktSimpanColIndex);
        if (cellValue != null) {
            String wktSimpanTable = cellValue.toString();
            if (wktSimpanTable.equals(wktSimpan)) {
                tbPelaksana.setRowSelectionInterval(i, i);
                tbPelaksana.scrollRectToVisible(tbPelaksana.getCellRect(i, 0, true));
                break;
            }
        }
    }
}


    public void emptTeks() {
        wktSimpan = "";
        tgl_beri.setDate(new Date());
        cmbSift.setSelectedIndex(0);
        
        chkSaya1.setSelected(false);
        chkSaya2.setSelected(false);
        chkSaya3.setSelected(false);
        chkSaya4.setSelected(false);
        chkSaya5.setSelected(false);
        chkSaya6.setSelected(false);
        chkSaya7.setSelected(false);
        chkSaya8.setSelected(false);
        chkSaya9.setSelected(false);
        chkSaya10.setSelected(false);
        
        nipPetugas1 = "-";
        nipPetugas2 = "-";
        nipPetugas3 = "-";
        nipPetugas4 = "-";
        nipPetugas5 = "-";
        nipPetugas6 = "-";
        nipPetugas7 = "-";
        nipPetugas8 = "-";
        nipPetugas9 = "-";
        nipPetugas10 = "-";
        
        Tpetugas1.setText("-");
        Tpetugas2.setText("-");
        Tpetugas3.setText("-");
        Tpetugas4.setText("-");
        Tpetugas5.setText("-");
        Tpetugas6.setText("-");
        Tpetugas7.setText("-");
        Tpetugas8.setText("-");
        Tpetugas9.setText("-");
        Tpetugas10.setText("-");
        Valid.SetTgl(DTPCari2, Sequel.cariIsi("select DATE_ADD(now(),interval 30 day)"));
    }        
    
    private void getData() {
        nipPetugas1 = "";
        nipPetugas2 = "";
        nipPetugas3 = "";
        nipPetugas4 = "";
        nipPetugas5 = "";
        nipPetugas6 = "";
        nipPetugas7 = "";
        nipPetugas8 = "";
        nipPetugas9 = "";
        nipPetugas10 = "";
        wktSimpan = "";        
        
        if (tbPelaksana.getSelectedRow() != -1) {
            TNoRW.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 0).toString());
            TNoRM.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 1).toString());
            TNmPasien.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 2).toString());
            nmUnit.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 3).toString());
            Valid.SetTgl(tgl_beri, tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 25).toString());

            Tpetugas1.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 5).toString());
            Tpetugas2.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 6).toString());
            Tpetugas3.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 7).toString());
            Tpetugas4.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 8).toString());
            Tpetugas5.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 9).toString());
            Tpetugas6.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 10).toString());
            Tpetugas7.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 11).toString());
            Tpetugas8.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 12).toString());
            Tpetugas9.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 13).toString());
            Tpetugas10.setText(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 14).toString());

            nipPetugas1 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 15).toString();
            nipPetugas2 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 16).toString();
            nipPetugas3 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 17).toString();
            nipPetugas4 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 18).toString();
            nipPetugas5 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 19).toString();
            nipPetugas6 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 20).toString();
            nipPetugas7 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 21).toString();
            nipPetugas8 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 22).toString();
            nipPetugas9 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 23).toString();
            nipPetugas10 = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 24).toString();

            // index 25 = tgl_pemberian (sudah diambil di index 4)
            // index 26 = nm_unit (sudah diambil di index 3)
            wktSimpan = tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 27).toString();
            
            // index 28 = shift
            cmbSift.setSelectedItem(tbPelaksana.getValueAt(tbPelaksana.getSelectedRow(), 28).toString());


            dataCek();
            tampilObat();
        }
    }
    
    public void isCek(){
       BtnSimpan.setEnabled(akses.getberi_obat());
       BtnHapus.setEnabled(akses.getberi_obat());
       BtnEdit.setEnabled(akses.getberi_obat());
    }
    
    private void dataCek() {
        if (nipPetugas1.equals(akses.getkode())) {
            chkSaya1.setSelected(true);
        } else {
            chkSaya1.setSelected(false);
        }

        if (nipPetugas2.equals(akses.getkode())) {
            chkSaya2.setSelected(true);
        } else {
            chkSaya2.setSelected(false);
        }

        if (nipPetugas3.equals(akses.getkode())) {
            chkSaya3.setSelected(true);
        } else {
            chkSaya3.setSelected(false);
        }

        if (nipPetugas4.equals(akses.getkode())) {
            chkSaya4.setSelected(true);
        } else {
            chkSaya4.setSelected(false);
        }

        if (nipPetugas5.equals(akses.getkode())) {
            chkSaya5.setSelected(true);
        } else {
            chkSaya5.setSelected(false);
        }

        if (nipPetugas6.equals(akses.getkode())) {
            chkSaya6.setSelected(true);
        } else {
            chkSaya6.setSelected(false);
        }

        if (nipPetugas7.equals(akses.getkode())) {
            chkSaya7.setSelected(true);
        } else {
            chkSaya7.setSelected(false);
        }

        if (nipPetugas8.equals(akses.getkode())) {
            chkSaya8.setSelected(true);
        } else {
            chkSaya8.setSelected(false);
        }
        
        if (nipPetugas9.equals(akses.getkode())) {
            chkSaya9.setSelected(true);
        } else {
            chkSaya9.setSelected(false);
        }
        
        if (nipPetugas10.equals(akses.getkode())) {
            chkSaya10.setSelected(true);
        } else {
            chkSaya10.setSelected(false);
        }
    }
    
    public void setData(String norw, String norm, String nmpasien, Date tglPemberian, String sttsrwt, String unit) {
        TNoRW.setText(norw);
        TNoRM.setText(norm);
        TNmPasien.setText(nmpasien);        
        tgl_beri.setDate(tglPemberian);
        DTPCari1.setDate(tglPemberian);
        TCari.setText(norw);
        // Gunakan parameter unit yang dikirim dari form pemanggil
        if (unit != null && !unit.trim().isEmpty()) {
            nmUnit.setText(unit);
        } else {
            // Fallback: query ke database jika unit kosong
            nmUnit.setText(Sequel.cariIsi("select nm_unit from pemberian_obat where no_rawat='" + norw + "' and "
                    + "tgl_pemberian='" + Valid.SetTgl(tgl_beri.getSelectedItem() + "") + "' and status like '%" + sttsrwt + "%' "
                    + "order by waktu_simpan desc limit 1"));
        }
            //tampilObat();
    }
    
    private void tampilObat() {
    Valid.tabelKosong(tabMode1);
    
    try {
        // Build query dengan kondisi shift
        String query = "SELECT *, nama_obat, jenis_obat, dosis, cara_pemberian, " +
                       "date_format(tgl_pemberian,'%d-%m-%Y') tgl_beri, " +
                       "if(cek_jam1='ya',time_format(jadwal_pemberian,'%H:%i'),'') jam1, " +
                       "if(cek_jam2='ya',time_format(jadwal_pemberian2,'%H:%i'),'') jam2, " +
                       "if(cek_jam3='ya',time_format(jadwal_pemberian3,'%H:%i'),'') jam3, " +
                       "if(cek_jam4='ya',time_format(jadwal_pemberian4,'%H:%i'),'') jam4, " +
                       "if(cek_jam5='ya',time_format(jadwal_pemberian5,'%H:%i'),'') jam5, " +
                       "if(cek_jam6='ya',time_format(jadwal_pemberian6,'%H:%i'),'') jam6, " +
                       "if(cek_jam7='ya',time_format(jadwal_pemberian7,'%H:%i'),'') jam7, " +
                       "if(cek_jam8='ya',time_format(jadwal_pemberian8,'%H:%i'),'') jam8, " +
                       "if(cek_jam9='ya',time_format(jadwal_pemberian9,'%H:%i'),'') jam9, " +
                       "if(cek_jam10='ya',time_format(jadwal_pemberian10,'%H:%i'),'') jam10, " +
                       "sift FROM pemberian_obat WHERE " +
                       "tgl_pemberian = ? AND no_rawat = ? ";

        // Filter berdasarkan shift yang dipilih
        String selectedSift = cmbSift.getSelectedItem().toString();
        query += "AND sift = ? ORDER BY waktu_simpan";

        ps1 = koneksi.prepareStatement(query);
        ps1.setString(1, Valid.SetTgl(tgl_beri.getSelectedItem() + ""));
        ps1.setString(2, TNoRW.getText());
        ps1.setString(3, selectedSift);

        try {
            rs1 = ps1.executeQuery();
            while (rs1.next()) {
                tabMode1.addRow(new Object[]{
                    rs1.getString("nama_obat"),
                    rs1.getString("jenis_obat"),
                    rs1.getString("dosis"),
                    rs1.getString("cara_pemberian"),
                    rs1.getString("tgl_beri"),
                    rs1.getString("jam1"),
                    rs1.getString("ket1"),
                    rs1.getString("jam2"),
                    rs1.getString("ket2"),
                    rs1.getString("jam3"),
                    rs1.getString("ket3"),
                    rs1.getString("jam4"),
                    rs1.getString("ket4"),
                    rs1.getString("jam5"),
                    rs1.getString("ket5"),
                    rs1.getString("jam6"),
                    rs1.getString("ket6"),
                    rs1.getString("jam7"),
                    rs1.getString("ket7"),
                    rs1.getString("jam8"),
                    rs1.getString("ket8"),
                    rs1.getString("jam9"),
                    rs1.getString("ket9"),
                    rs1.getString("jam10"),
                    rs1.getString("ket10"),
                    rs1.getString("sift")
                });
            }
        } catch (Exception e) {
            System.out.println("Notifikasi tampilObat (inner): " + e);
        } finally {
            if (rs1 != null) rs1.close();
            if (ps1 != null) ps1.close();
        }
        
    } catch (Exception e) {
        System.out.println("Notifikasi tampilObat: " + e);
    }
    
    LCount1.setText("" + tabMode1.getRowCount());
}

  
private void updatePetugasDisplay(boolean fromTableSelection) {
    resetPetugasFields();
    
    String tglPemberian, shift;
    int selectedRow = -1;
    
    // Tentukan sumber data
    if (fromTableSelection && tbObat.getSelectedRow() != -1) {
        selectedRow = tbObat.getSelectedRow();
        tglPemberian = Valid.SetTgl(tbObat.getValueAt(selectedRow, 4).toString());
        shift = tbObat.getValueAt(selectedRow, 25).toString();
        
        // Sinkronisasi UI
        cmbSift.setSelectedItem(shift);
        Valid.SetTgl(DTPCari1, Valid.SetTgl(tbObat.getValueAt(selectedRow, 4).toString()));
    } else {
        tglPemberian = Valid.SetTgl(tgl_beri.getSelectedItem() + "");
        shift = cmbSift.getSelectedItem().toString();
    }
    
    try {
        // 1. Load data petugas dari database
        loadPetugasData(tglPemberian, shift);
        
        // 2. Set warna background berdasarkan kondisi
        if (fromTableSelection && selectedRow != -1) {
            // Jika dari klik tabel: warna berdasarkan jam yang terisi di baris spesifik
            highlightBasedOnSelectedRow(selectedRow);
        } else {
            // Jika dari button: warna berdasarkan jam aktif secara umum
            highlightBasedOnActiveSchedule(tglPemberian, shift);
        }
        
        // 3. Update tabel pelaksana jika dari table selection
        if (fromTableSelection) {
           runBackground(() ->tampil());
            selectMatchingRowInPelaksana();
        }
        
    } catch (Exception e) {
        System.out.println("Error updatePetugasDisplay: " + e);
        e.printStackTrace();
    }
}

// ==================== DATABASE QUERY FUNCTIONS ====================

/**
 * Load data petugas dari tabel pelaksana_pemberian_obat
 */
private void loadPetugasData(String tglPemberian, String shift) throws SQLException {
    TextBox[] fields = {
        Tpetugas1, Tpetugas2, Tpetugas3, Tpetugas4, Tpetugas5,
        Tpetugas6, Tpetugas7, Tpetugas8, Tpetugas9, Tpetugas10
    };
    
    String sql = "SELECT nip_petugas_jam1, nip_petugas_jam2, nip_petugas_jam3, nip_petugas_jam4, nip_petugas_jam5, " +
                 "nip_petugas_jam6, nip_petugas_jam7, nip_petugas_jam8, nip_petugas_jam9, nip_petugas_jam10, waktu_simpan " +
                 "FROM pelaksana_pemberian_obat WHERE no_rawat=? AND tgl_pemberian=? ";
    
    if (shift.equals("-")) {
        sql += "AND sift='-' AND nm_unit=? ";
    } else {
        sql += "AND sift=? AND nm_unit=? ";
    }
    sql += "ORDER BY waktu_simpan DESC LIMIT 1";
    
    PreparedStatement ps = koneksi.prepareStatement(sql);
    ps.setString(1, TNoRW.getText());
    ps.setString(2, tglPemberian);
    
    if (shift.equals("-")) {
        ps.setString(3, nmUnit.getText());
    } else {
        ps.setString(3, shift);
        ps.setString(4, nmUnit.getText());
    }
    
    ResultSet rs = ps.executeQuery();
    
    if (rs.next()) {
        // Data petugas ditemukan
        for (int i = 0; i < 10; i++) {
            String nip = rs.getString("nip_petugas_jam" + (i + 1));
            
            // Set variabel global NIP
            setNipPetugasGlobal(i, nip);
            
            // Ambil dan tampilkan nama
            String nama = getNamaPetugas(nip);
            fields[i].setText(nama.isEmpty() ? "-" : nama);
        }
        
        // Simpan waktu simpan
        wktSimpan = rs.getString("waktu_simpan");
        if (wktSimpan == null) wktSimpan = "";
    }
    
    rs.close();
    ps.close();
}

/**
 * Ambil nama petugas dari database berdasarkan NIP
 */
private String getNamaPetugas(String nip) {
    if (nip == null || nip.trim().isEmpty() || nip.equals("-")) {
        return "";
    }
    
    try {
        String nama = Sequel.cariIsi("SELECT nama FROM petugas WHERE nip = '" + nip + "'");
        return nama != null ? nama : "";
    } catch (Exception e) {
        System.out.println("Error getNamaPetugas: " + e);
        return "";
    }
}

// ==================== HIGHLIGHT FUNCTIONS ====================

/**
 * Highlight berdasarkan baris spesifik yang diklik di tbObat
 * Warna KUNING jika jam ada isinya, ABU-ABU jika kosong
 */
private void highlightBasedOnSelectedRow(int row) {
    TextBox[] fields = {
        Tpetugas1, Tpetugas2, Tpetugas3, Tpetugas4, Tpetugas5,
        Tpetugas6, Tpetugas7, Tpetugas8, Tpetugas9, Tpetugas10
    };
    
    // Index kolom jam di tabel tbObat (Jam1=5, Jam2=7, Jam3=9, dst)
    int[] jamColumns = {5, 7, 9, 11, 13, 15, 17, 19, 21, 23};
    
    Color highlightColor = Color.YELLOW;
    Color defaultColor = new Color(230, 230, 230);
    
    for (int i = 0; i < 10; i++) {
        Object jamValue = tbObat.getValueAt(row, jamColumns[i]);
        
        // Cek apakah jam terisi (tidak null dan tidak kosong)
        if (jamValue != null && !jamValue.toString().trim().isEmpty()) {
            fields[i].setBackground(highlightColor); // KUNING
        } else {
            fields[i].setBackground(defaultColor); // ABU-ABU
        }
    }
}

/**
 * Highlight berdasarkan jadwal aktif secara umum (untuk mode button)
 * Mengecek cek_jam1-10 dari tabel pemberian_obat
 */
private void highlightBasedOnActiveSchedule(String tglPemberian, String shift) throws SQLException {
    TextBox[] fields = {
        Tpetugas1, Tpetugas2, Tpetugas3, Tpetugas4, Tpetugas5,
        Tpetugas6, Tpetugas7, Tpetugas8, Tpetugas9, Tpetugas10
    };
    
    // Ambil status jam aktif
    boolean[] jamAktif = getJamAktifStatus(tglPemberian, shift);
    
    Color highlightColor = Color.YELLOW;
    Color defaultColor = new Color(230, 230, 230);
    
    for (int i = 0; i < 10; i++) {
        if (jamAktif[i]) {
            fields[i].setBackground(highlightColor); // KUNING
        } else {
            fields[i].setBackground(defaultColor); // ABU-ABU
        }
    }
}

/**
 * Ambil status jam aktif dari tabel pemberian_obat
 * Mengecek apakah cek_jam1-10 bernilai "ya"
 */
private boolean[] getJamAktifStatus(String tglPemberian, String shift) throws SQLException {
    boolean[] jamAktif = new boolean[10];
    
    String sql = "SELECT cek_jam1, cek_jam2, cek_jam3, cek_jam4, cek_jam5, " +
                 "cek_jam6, cek_jam7, cek_jam8, cek_jam9, cek_jam10 " +
                 "FROM pemberian_obat WHERE no_rawat=? AND tgl_pemberian=? ";
    
    if (shift.equals("-")) {
        sql += "AND sift='-'";
    } else {
        sql += "AND sift=?";
    }
    
    PreparedStatement ps = koneksi.prepareStatement(sql);
    ps.setString(1, TNoRW.getText());
    ps.setString(2, tglPemberian);
    if (!shift.equals("-")) {
        ps.setString(3, shift);
    }
    
    ResultSet rs = ps.executeQuery();
    while (rs.next()) {
        for (int i = 0; i < 10; i++) {
            String cekJam = rs.getString("cek_jam" + (i + 1));
            if ("ya".equalsIgnoreCase(cekJam)) {
                jamAktif[i] = true;
            }
        }
    }
    rs.close();
    ps.close();
    
    return jamAktif;
}

// ==================== UTILITY FUNCTIONS ====================

/**
 * Reset semua field petugas ke kondisi default
 */
private void resetPetugasFields() {
    TextBox[] fields = {
        Tpetugas1, Tpetugas2, Tpetugas3, Tpetugas4, Tpetugas5,
        Tpetugas6, Tpetugas7, Tpetugas8, Tpetugas9, Tpetugas10
    };
    
    Color defaultColor = new Color(230, 230, 230);
    
    for (TextBox field : fields) {
        field.setText("-");
        field.setBackground(defaultColor);
    }
    
    // Reset variabel NIP global
    nipPetugas1 = nipPetugas2 = nipPetugas3 = nipPetugas4 = nipPetugas5 = 
    nipPetugas6 = nipPetugas7 = nipPetugas8 = nipPetugas9 = nipPetugas10 = "-";
    
    wktSimpan = "";
}

/**
 * Set nilai NIP ke variabel global (workaround karena tidak bisa pakai array)
 */
private void setNipPetugasGlobal(int index, String nip) {
    String value = (nip != null) ? nip : "-";
    
    switch (index) {
        case 0: nipPetugas1 = value; break;
        case 1: nipPetugas2 = value; break;
        case 2: nipPetugas3 = value; break;
        case 3: nipPetugas4 = value; break;
        case 4: nipPetugas5 = value; break;
        case 5: nipPetugas6 = value; break;
        case 6: nipPetugas7 = value; break;
        case 7: nipPetugas8 = value; break;
        case 8: nipPetugas9 = value; break;
        case 9: nipPetugas10 = value; break;
    }
}

    
    private void DobelCekObat(String unit, String tgl, String jnsObat) {
        dataDobelCek = "";
        try {
            ps2 = koneksi.prepareStatement("select *, pg1.nama ptgs1, pg2.nama ptgs2 from pemberian_obat po "
                    + "inner join pegawai pg1 on pg1.nik=po.nip_petugas1 inner join pegawai pg2 on pg2.nik=po.nip_petugas2 where "
                    + "po.nm_unit" + unit + " and po.cek_dobel='ya' and po.tgl_pemberian='" + tgl + "' "
                    + "and po.no_rawat='" + TNoRW.getText() + "' and po.jenis_obat like '%" + jnsObat + "%' order by po.waktu_simpan");
            try {
                rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    if (dataDobelCek.equals("")) {
                        dataDobelCek = rs2.getString("jenis_obat") + " - " + rs2.getString("nama_obat") + "\n"
                                + "Petugas 1 : " + rs2.getString("ptgs1") + ", Paraf : ............\n\n"
                                + "Petugas 2 : " + rs2.getString("ptgs2") + ", Paraf : ............\n"
                                + "__________________________________________________________________";
                    } else {
                        dataDobelCek = dataDobelCek + "\n\n" + rs2.getString("jenis_obat") + " - " + rs2.getString("nama_obat") + "\n"
                                + "Petugas 1 : " + rs2.getString("ptgs1") + ", Paraf : ............\n\n"
                                + "Petugas 2 : " + rs2.getString("ptgs2") + ", Paraf : ............\n"
                                + "__________________________________________________________________";
                    }
                }
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            } finally {
                if (rs2 != null) {
                    rs2.close();
                }
                if (ps2 != null) {
                    ps2.close();
                }
            }
        } catch (SQLException e) {
            System.out.println("Notifikasi : " + e);
        }
    }  
    
    private void openCariPetugas(int pilihan) {
        this.pilihan = pilihan;  // <-- this.pilihan merujuk ke field class
        akses.setform("DlgPelaksanaPemberiObat");
        petugas.isCek();
        petugas.setSize(983, internalFrame1.getHeight() - 40);
        petugas.setLocationRelativeTo(internalFrame1);
        petugas.setAlwaysOnTop(false);
        petugas.setVisible(true);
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
