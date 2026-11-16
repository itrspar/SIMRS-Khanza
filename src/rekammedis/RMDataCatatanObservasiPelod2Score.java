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
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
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
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import kepegawaian.DlgCariPetugas;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.Base64;



/**
 *
 * @author perpustakaan
 */
public final class RMDataCatatanObservasiPelod2Score extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;    
    private DlgCariPetugas petugas;  
    private String TANGGALMUNDUR="yes";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;
    
    /** Creates new form DlgRujuk
     * @param parent
     * @param modal */
    public RMDataCatatanObservasiPelod2Score(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(8,1);
        setSize(628,674);

       tabMode = new DefaultTableModel(null, new Object[]{
            "No.Rawat","No.R.M.","Nama Pasien","Umur","JK","Tgl.Lahir","Tgl.Obser","Jam Obser",
            "Age Group", "GCS", "Pupil", "Skor Neuro", "Laktat", "MAP", "Skor Kardio",
            "PaO2/FiO2", "PaCO2", "Ventilasi", "Skor Resp", "Kreatinin", "Skor Renal",
            "WBC", "Platelet", "Skor Hemato", "Total Skor", "Interpretasi",
            "NIP","Nama Petugas"
        }){
            @Override 
            public boolean isCellEditable(int rowIndex, int colIndex){ 
                return false; 
            }
        };
        tbObat.setModel(tabMode);

        // Atur ukuran kolom sesuai kebutuhan
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < tbObat.getColumnCount(); i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){ column.setPreferredWidth(105); }    // No.Rawat
            else if(i==1){ column.setPreferredWidth(65); } // No.R.M.
            else if(i==2){ column.setPreferredWidth(160); } // Nama Pasien
            else if(i==3){ column.setPreferredWidth(40); }  // Umur
            else if(i==4){ column.setPreferredWidth(30); }  // JK
            else if(i==5){ column.setPreferredWidth(90); }  // Tgl.Lahir
            else if(i==6){ column.setPreferredWidth(90); }  // Tgl.Obser
            else if(i==7){ column.setPreferredWidth(70); }  // Jam Obser
            else if(i==8){ column.setPreferredWidth(70); }   // Age Group
            else if(i==9){ column.setPreferredWidth(50); }   // GCS
            else if(i==10){ column.setPreferredWidth(60); }  // Pupil
            else if(i==11){ column.setPreferredWidth(70); }  // Skor Neuro
            else if(i==12){ column.setPreferredWidth(55); }  // Laktat
            else if(i==13){ column.setPreferredWidth(55); }  // MAP
            else if(i==14){ column.setPreferredWidth(70); }  // Skor Kardio
            else if(i==15){ column.setPreferredWidth(70); }  // PaO2/FiO2
            else if(i==16){ column.setPreferredWidth(55); }  // PaCO2
            else if(i==17){ column.setPreferredWidth(75); }  // Ventilasi
            else if(i==18){ column.setPreferredWidth(70); }  // Skor Resp
            else if(i==19){ column.setPreferredWidth(65); }  // Kreatinin
            else if(i==20){ column.setPreferredWidth(70); }  // Skor Renal
            else if(i==21){ column.setPreferredWidth(60); }  // WBC
            else if(i==22){ column.setPreferredWidth(70); }  // Platelet
            else if(i==23){ column.setPreferredWidth(80); }  // Skor Hemato
            else if(i==24){ column.setPreferredWidth(70); }  // Total Skor
            else if(i==25){ column.setPreferredWidth(100); } // Interpretasi
            else if(i==26){ column.setPreferredWidth(80); }  // NIP
            else if(i==27){ column.setPreferredWidth(150); } // Nama Petugas
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TNoRw.setDocument(new batasInput((byte)17).getKata(TNoRw));
        NIP.setDocument(new batasInput((byte)20).getKata(NIP));
                   
        ChkInput.setSelected(false);
        isForm();
        jam();
        terapkanCatatanStandarPelod2();

        try {
            TANGGALMUNDUR=koneksiDB.TANGGALMUNDUR();
        } catch (Exception e) {
            TANGGALMUNDUR="yes";
        }
    }

    // Catatan pengukuran resmi PELOD-2 (footnote a-d, Table 6, Leteurtre 2013)
    // ditambahkan sebagai label satuan & tooltip agar entri data sesuai standar klinis.
    private void terapkanCatatanStandarPelod2() {
        cmbGCS.setToolTipText("Gunakan nilai GCS terendah. Jika pasien tersedasi, catat estimasi GCS sebelum sedasi.");
        cmbPupil.setToolTipText("Pupil nonreaktif harus berdiameter > 3mm. Jangan dinilai setelah dilatasi pupil iatrogenik (mis. obat tetes mata).");
        cmbLaktat.setToolTipText("Satuan laktat: mmol/L.");
        txtMAP.setToolTipText("Satuan MAP: mmHg. Jangan dinilai saat pasien menangis atau agitasi iatrogenik.");
        cmbPaO2FiO2.setToolTipText("Satuan PaO2: mmHg. Gunakan PaO2 dari sampel arteri saja. Rasio dianggap normal pada penyakit jantung sianotik.");
        cmbPaCO2.setToolTipText("Satuan PaCO2: mmHg. Dapat diukur dari sampel arteri, kapiler, atau vena.");
        cmbVentilasi.setToolTipText("Penggunaan ventilasi masker/noninvasif TIDAK dihitung sebagai ventilasi invasif.");
        txtKreatinin.setToolTipText("Satuan kreatinin: µmol/L (BUKAN mg/dL). Jika hasil lab dalam mg/dL, kalikan 88.4 untuk konversi ke µmol/L.");
        cmbWBC.setToolTipText("Satuan: ×10⁹/L (setara ribu/µL). Hasil lab leukosit (satuan /µL) dibagi 1000. Cth: lab 8.000/µL = 8, lab 1.500/µL = 1.5.");
        cmbPlatelet.setToolTipText("Satuan: ×10⁹/L (setara ribu/µL). Hasil lab trombosit (satuan /µL) dibagi 1000. Cth: lab 150.000/µL = 150, lab 60.000/µL = 60.");
        btncalcwbc.setToolTipText("Kalkulator konversi hasil lab leukosit (sel/µL) ke kategori WBC PELOD-2.");
        btncalcwbc.addActionListener(e -> bukaKalkulatorWBC());

        // Label kolom sempit (PaCO2, Ventilasi, Platelet) dipertahankan ringkas
        // agar tidak terpotong tata letak absolut form; satuannya ada di tooltip.
        jLabel47.setText("5. WBC Count (×10⁹/L)");
        jLabel50.setText("3. PaO2/FiO2 (mmHg)");
    }

    // Kalkulator bantu konversi hasil lab leukosit (sel/µL, satuan lab umum)
    // ke kategori WBC PELOD-2 (×10⁹/L, cutoff resmi Table 6 Leteurtre 2013).
    private void bukaKalkulatorWBC() {
        JDialog dlg = new JDialog(this, "Kalkulator WBC (PELOD-2)", true);
        dlg.setLayout(null);
        dlg.setSize(400, 210);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JLabel lblInfo = new JLabel("Masukkan hasil lab Leukosit (WBC):");
        lblInfo.setBounds(15, 15, 250, 20);
        dlg.add(lblInfo);

        JTextField txtInput = new widget.TextBox();
        txtInput.setBounds(15, 40, 150, 26);
        dlg.add(txtInput);

        JLabel lblSatuan = new JLabel("sel/µL (mis. 8000)");
        lblSatuan.setBounds(175, 40, 180, 26);
        dlg.add(lblSatuan);

        JLabel lblHasil = new JLabel("Hasil konversi: -");
        lblHasil.setBounds(15, 80, 360, 20);
        dlg.add(lblHasil);

        JLabel lblKategori = new JLabel("Kategori PELOD-2: -");
        lblKategori.setFont(lblKategori.getFont().deriveFont(Font.BOLD));
        lblKategori.setBounds(15, 102, 360, 20);
        dlg.add(lblKategori);

        Runnable hitung = () -> {
            try {
                double lab = Double.parseDouble(txtInput.getText().trim().replace(",", "."));
                double x10e9 = lab / 1000.0;
                lblHasil.setText(String.format("Hasil konversi: %.2f x10⁹/L", x10e9));
                if (x10e9 <= 2) {
                    lblKategori.setText("Kategori PELOD-2: <= 2 (Leukopenia berat, skor 2)");
                    lblKategori.setForeground(new Color(180, 0, 0));
                } else {
                    lblKategori.setText("Kategori PELOD-2: > 2 (Normal, skor 0)");
                    lblKategori.setForeground(new Color(0, 120, 0));
                }
            } catch (NumberFormatException ex) {
                lblHasil.setText("Hasil konversi: -");
                lblKategori.setText("Kategori PELOD-2: -");
                lblKategori.setForeground(Color.BLACK);
            }
        };
        txtInput.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { hitung.run(); }
            @Override public void removeUpdate(DocumentEvent e) { hitung.run(); }
            @Override public void changedUpdate(DocumentEvent e) { hitung.run(); }
        });

        JButton btnOk = new JButton("OK");
        btnOk.setBounds(140, 135, 100, 28);
        btnOk.addActionListener(e -> {
            try {
                double lab = Double.parseDouble(txtInput.getText().trim().replace(",", "."));
                double x10e9 = lab / 1000.0;
                cmbWBC.setSelectedIndex(x10e9 <= 2 ? 1 : 0);
                dlg.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Masukkan angka yang valid.");
            }
        });
        dlg.add(btnOk);

        JButton btnBatal = new JButton("Batal");
        btnBatal.setBounds(250, 135, 100, 28);
        btnBatal.addActionListener(e -> dlg.dispose());
        dlg.add(btnBatal);

        dlg.setVisible(true);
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
        MnPengkajianPelod2Score = new javax.swing.JMenuItem();
        JK = new widget.TextBox();
        Umur = new widget.TextBox();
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
        NIP = new widget.TextBox();
        NamaPetugas = new widget.TextBox();
        btnPetugas = new widget.Button();
        jLabel8 = new widget.Label();
        TglLahir = new widget.TextBox();
        jLabel15 = new widget.Label();
        jLabel45 = new widget.Label();
        SkorKardio = new widget.TextBox();
        jLabel46 = new widget.Label();
        SkorHemato = new widget.TextBox();
        txtKreatinin = new widget.TextBox();
        jLabel51 = new widget.Label();
        SkorNeuro = new widget.TextBox();
        jLabel71 = new widget.Label();
        TotalSkor = new widget.TextBox();
        jLabel78 = new widget.Label();
        ParameterSkor = new widget.TextBox();
        jLabel74 = new widget.Label();
        SkorResp = new widget.TextBox();
        jLabel84 = new widget.Label();
        SkorRenal = new widget.TextBox();
        jLabel47 = new widget.Label();
        cmbWBC = new widget.ComboBox();
        jLabel48 = new widget.Label();
        jLabel49 = new widget.Label();
        jLabel50 = new widget.Label();
        jLabel52 = new widget.Label();
        jLabel55 = new widget.Label();
        jLabel56 = new widget.Label();
        jLabel57 = new widget.Label();
        jLabel58 = new widget.Label();
        cmbGCS = new widget.ComboBox();
        cmbLaktat = new widget.ComboBox();
        cmbPaO2FiO2 = new widget.ComboBox();
        jLabel59 = new widget.Label();
        jLabel60 = new widget.Label();
        cmbPlatelet = new widget.ComboBox();
        jLabel62 = new widget.Label();
        jLabel63 = new widget.Label();
        jLabel64 = new widget.Label();
        jLabel67 = new widget.Label();
        jLabel68 = new widget.Label();
        jLabel72 = new widget.Label();
        jLabel73 = new widget.Label();
        jLabel77 = new widget.Label();
        jLabel85 = new widget.Label();
        cmbPupil = new widget.ComboBox();
        cmbVentilasi = new widget.ComboBox();
        cmbPaCO2 = new widget.ComboBox();
        txtMAP = new widget.TextBox();
        jLabel53 = new widget.Label();
        jLabel61 = new widget.Label();
        cmbAgeGroup = new widget.ComboBox();
        btncalcwbc = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnPengkajianPelod2Score.setBackground(new java.awt.Color(255, 255, 254));
        MnPengkajianPelod2Score.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnPengkajianPelod2Score.setForeground(new java.awt.Color(50, 50, 50));
        MnPengkajianPelod2Score.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnPengkajianPelod2Score.setText("Formulir Pengkajian Pelod 2 Score");
        MnPengkajianPelod2Score.setName("MnPengkajianPelod2Score"); // NOI18N
        MnPengkajianPelod2Score.setPreferredSize(new java.awt.Dimension(260, 26));
        MnPengkajianPelod2Score.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnPengkajianPelod2ScoreActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnPengkajianPelod2Score);

        JK.setHighlighter(null);
        JK.setName("JK"); // NOI18N

        Umur.setHighlighter(null);
        Umur.setName("Umur"); // NOI18N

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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ PELOD 2 SCORE ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "07-08-2026" }));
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
        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "07-08-2026" }));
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
        PanelInput.setPreferredSize(new java.awt.Dimension(192, 300));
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
        scrollInput.setPreferredSize(new java.awt.Dimension(102, 200));

        FormInput.setBackground(new java.awt.Color(250, 255, 245));
        FormInput.setName("FormInput"); // NOI18N
        FormInput.setPreferredSize(new java.awt.Dimension(100, 335));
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
        Tanggal.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "07-08-2026" }));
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

        NIP.setEditable(false);
        NIP.setHighlighter(null);
        NIP.setName("NIP"); // NOI18N
        NIP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NIPKeyPressed(evt);
            }
        });
        FormInput.add(NIP);
        NIP.setBounds(474, 40, 94, 23);

        NamaPetugas.setEditable(false);
        NamaPetugas.setName("NamaPetugas"); // NOI18N
        FormInput.add(NamaPetugas);
        NamaPetugas.setBounds(570, 40, 187, 23);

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

        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel15.setText("Parameter PELOD 2 :");
        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel15.setName("jLabel15"); // NOI18N
        FormInput.add(jLabel15);
        jLabel15.setBounds(20, 80, 330, 23);

        jLabel45.setText("Skor :");
        jLabel45.setName("jLabel45"); // NOI18N
        FormInput.add(jLabel45);
        jLabel45.setBounds(900, 160, 40, 23);

        SkorKardio.setBackground(new java.awt.Color(255, 255, 0));
        SkorKardio.setFocusTraversalPolicyProvider(true);
        SkorKardio.setName("SkorKardio"); // NOI18N
        SkorKardio.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorKardioKeyPressed(evt);
            }
        });
        FormInput.add(SkorKardio);
        SkorKardio.setBounds(950, 160, 40, 23);

        jLabel46.setText("Skor :");
        jLabel46.setName("jLabel46"); // NOI18N
        FormInput.add(jLabel46);
        jLabel46.setBounds(900, 220, 40, 23);

        SkorHemato.setBackground(new java.awt.Color(255, 255, 0));
        SkorHemato.setFocusTraversalPolicyProvider(true);
        SkorHemato.setName("SkorHemato"); // NOI18N
        SkorHemato.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorHematoKeyPressed(evt);
            }
        });
        FormInput.add(SkorHemato);
        SkorHemato.setBounds(950, 250, 40, 23);

        txtKreatinin.setFocusTraversalPolicyProvider(true);
        txtKreatinin.setName("txtKreatinin"); // NOI18N
        txtKreatinin.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtKreatininKeyReleased(evt);
            }
        });
        FormInput.add(txtKreatinin);
        txtKreatinin.setBounds(180, 220, 150, 23);

        jLabel51.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel51.setText(":");
        jLabel51.setName("jLabel51"); // NOI18N
        FormInput.add(jLabel51);
        jLabel51.setBounds(170, 250, 20, 23);

        SkorNeuro.setBackground(new java.awt.Color(255, 255, 51));
        SkorNeuro.setFocusTraversalPolicyProvider(true);
        SkorNeuro.setName("SkorNeuro"); // NOI18N
        SkorNeuro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorNeuroKeyPressed(evt);
            }
        });
        FormInput.add(SkorNeuro);
        SkorNeuro.setBounds(950, 130, 40, 23);

        jLabel71.setText("Skor :");
        jLabel71.setName("jLabel71"); // NOI18N
        FormInput.add(jLabel71);
        jLabel71.setBounds(900, 190, 40, 23);

        TotalSkor.setBackground(new java.awt.Color(255, 255, 0));
        TotalSkor.setFocusTraversalPolicyProvider(true);
        TotalSkor.setName("TotalSkor"); // NOI18N
        TotalSkor.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TotalSkorKeyPressed(evt);
            }
        });
        FormInput.add(TotalSkor);
        TotalSkor.setBounds(110, 290, 50, 23);

        jLabel78.setText("Total Skor :");
        jLabel78.setName("jLabel78"); // NOI18N
        FormInput.add(jLabel78);
        jLabel78.setBounds(30, 290, 70, 23);

        ParameterSkor.setBackground(new java.awt.Color(255, 255, 0));
        ParameterSkor.setFocusTraversalPolicyProvider(true);
        ParameterSkor.setName("ParameterSkor"); // NOI18N
        ParameterSkor.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ParameterSkorKeyPressed(evt);
            }
        });
        FormInput.add(ParameterSkor);
        ParameterSkor.setBounds(170, 290, 660, 23);

        jLabel74.setText("Skor :");
        jLabel74.setName("jLabel74"); // NOI18N
        FormInput.add(jLabel74);
        jLabel74.setBounds(900, 130, 40, 23);

        SkorResp.setBackground(new java.awt.Color(255, 255, 0));
        SkorResp.setFocusTraversalPolicyProvider(true);
        SkorResp.setName("SkorResp"); // NOI18N
        SkorResp.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorRespKeyPressed(evt);
            }
        });
        FormInput.add(SkorResp);
        SkorResp.setBounds(950, 190, 40, 23);

        jLabel84.setText("Skor :");
        jLabel84.setName("jLabel84"); // NOI18N
        FormInput.add(jLabel84);
        jLabel84.setBounds(900, 250, 40, 23);

        SkorRenal.setBackground(new java.awt.Color(255, 255, 0));
        SkorRenal.setFocusTraversalPolicyProvider(true);
        SkorRenal.setName("SkorRenal"); // NOI18N
        SkorRenal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SkorRenalKeyPressed(evt);
            }
        });
        FormInput.add(SkorRenal);
        SkorRenal.setBounds(950, 220, 40, 23);

        jLabel47.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel47.setText("5. WBC Count");
        jLabel47.setName("jLabel47"); // NOI18N
        FormInput.add(jLabel47);
        jLabel47.setBounds(40, 250, 130, 23);

        cmbWBC.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "> 2", "<= 2" }));
        cmbWBC.setName("cmbWBC"); // NOI18N
        cmbWBC.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbWBCItemStateChanged(evt);
            }
        });
        FormInput.add(cmbWBC);
        cmbWBC.setBounds(180, 250, 150, 23);

        jLabel48.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel48.setText("1. Glasgow Coma Scale");
        jLabel48.setName("jLabel48"); // NOI18N
        FormInput.add(jLabel48);
        jLabel48.setBounds(40, 130, 130, 23);

        jLabel49.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel49.setText("2. Laktatemia (mmol/L)");
        jLabel49.setName("jLabel49"); // NOI18N
        FormInput.add(jLabel49);
        jLabel49.setBounds(40, 160, 130, 23);

        jLabel50.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel50.setText("3. PaO2/FiO2 Ratio");
        jLabel50.setName("jLabel50"); // NOI18N
        FormInput.add(jLabel50);
        jLabel50.setBounds(40, 190, 130, 23);

        jLabel52.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel52.setText("4. Kreatinin (μmol/L)");
        jLabel52.setName("jLabel52"); // NOI18N
        FormInput.add(jLabel52);
        jLabel52.setBounds(40, 220, 130, 23);

        jLabel55.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel55.setText(":");
        jLabel55.setName("jLabel55"); // NOI18N
        FormInput.add(jLabel55);
        jLabel55.setBounds(170, 130, 20, 23);

        jLabel56.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel56.setText(":");
        jLabel56.setName("jLabel56"); // NOI18N
        FormInput.add(jLabel56);
        jLabel56.setBounds(170, 160, 20, 23);

        jLabel57.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel57.setText(":");
        jLabel57.setName("jLabel57"); // NOI18N
        FormInput.add(jLabel57);
        jLabel57.setBounds(170, 190, 20, 23);

        jLabel58.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel58.setText(":");
        jLabel58.setName("jLabel58"); // NOI18N
        FormInput.add(jLabel58);
        jLabel58.setBounds(170, 220, 20, 23);

        cmbGCS.setModel(new javax.swing.DefaultComboBoxModel(new String[] { ">= 11", "5-10", "3-4" }));
        cmbGCS.setName("cmbGCS"); // NOI18N
        cmbGCS.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbGCSItemStateChanged(evt);
            }
        });
        FormInput.add(cmbGCS);
        cmbGCS.setBounds(180, 130, 150, 23);

        cmbLaktat.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "< 5.0", "5.0-10.9", ">= 11.0" }));
        cmbLaktat.setName("cmbLaktat"); // NOI18N
        cmbLaktat.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbLaktatItemStateChanged(evt);
            }
        });
        FormInput.add(cmbLaktat);
        cmbLaktat.setBounds(180, 160, 150, 23);

        cmbPaO2FiO2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { ">= 61", "<= 60" }));
        cmbPaO2FiO2.setName("cmbPaO2FiO2"); // NOI18N
        cmbPaO2FiO2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbPaO2FiO2ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbPaO2FiO2);
        cmbPaO2FiO2.setBounds(180, 190, 150, 23);

        jLabel59.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel59.setText("Reaksi Pupil");
        jLabel59.setName("jLabel59"); // NOI18N
        FormInput.add(jLabel59);
        jLabel59.setBounds(390, 130, 80, 23);

        jLabel60.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel60.setText(":");
        jLabel60.setName("jLabel60"); // NOI18N
        FormInput.add(jLabel60);
        jLabel60.setBounds(470, 130, 20, 23);

        cmbPlatelet.setModel(new javax.swing.DefaultComboBoxModel(new String[] { ">= 142", "77-141", "<= 76" }));
        cmbPlatelet.setName("cmbPlatelet"); // NOI18N
        cmbPlatelet.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbPlateletItemStateChanged(evt);
            }
        });
        FormInput.add(cmbPlatelet);
        cmbPlatelet.setBounds(480, 250, 150, 23);

        jLabel62.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel62.setText(":");
        jLabel62.setName("jLabel62"); // NOI18N
        FormInput.add(jLabel62);
        jLabel62.setBounds(470, 130, 20, 23);

        jLabel63.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel63.setText("MAP (mmHg)");
        jLabel63.setName("jLabel63"); // NOI18N
        FormInput.add(jLabel63);
        jLabel63.setBounds(390, 160, 80, 23);

        jLabel64.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel64.setText(":");
        jLabel64.setName("jLabel64"); // NOI18N
        FormInput.add(jLabel64);
        jLabel64.setBounds(470, 160, 20, 23);

        jLabel67.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel67.setText("PaCO2");
        jLabel67.setName("jLabel67"); // NOI18N
        FormInput.add(jLabel67);
        jLabel67.setBounds(390, 190, 80, 23);

        jLabel68.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel68.setText(":");
        jLabel68.setName("jLabel68"); // NOI18N
        FormInput.add(jLabel68);
        jLabel68.setBounds(470, 190, 20, 23);

        jLabel72.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel72.setText("Ventilasi");
        jLabel72.setName("jLabel72"); // NOI18N
        FormInput.add(jLabel72);
        jLabel72.setBounds(650, 190, 60, 23);

        jLabel73.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel73.setText(":");
        jLabel73.setName("jLabel73"); // NOI18N
        FormInput.add(jLabel73);
        jLabel73.setBounds(710, 190, 20, 23);

        jLabel77.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel77.setText("Platelet");
        jLabel77.setName("jLabel77"); // NOI18N
        FormInput.add(jLabel77);
        jLabel77.setBounds(390, 250, 80, 23);

        jLabel85.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel85.setText(":");
        jLabel85.setName("jLabel85"); // NOI18N
        FormInput.add(jLabel85);
        jLabel85.setBounds(470, 250, 20, 23);

        cmbPupil.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Kedua reaktif", "Kedua fixed dan dilatasi" }));
        cmbPupil.setName("cmbPupil"); // NOI18N
        cmbPupil.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbPupilItemStateChanged(evt);
            }
        });
        FormInput.add(cmbPupil);
        cmbPupil.setBounds(480, 130, 150, 20);

        cmbVentilasi.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Tidak", "Ya" }));
        cmbVentilasi.setName("cmbVentilasi"); // NOI18N
        cmbVentilasi.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbVentilasiItemStateChanged(evt);
            }
        });
        FormInput.add(cmbVentilasi);
        cmbVentilasi.setBounds(720, 190, 150, 23);

        cmbPaCO2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "<= 58", "59-94", ">= 95" }));
        cmbPaCO2.setName("cmbPaCO2"); // NOI18N
        cmbPaCO2.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbPaCO2ItemStateChanged(evt);
            }
        });
        FormInput.add(cmbPaCO2);
        cmbPaCO2.setBounds(480, 190, 150, 23);

        txtMAP.setFocusTraversalPolicyProvider(true);
        txtMAP.setName("txtMAP"); // NOI18N
        txtMAP.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMAPKeyReleased(evt);
            }
        });
        FormInput.add(txtMAP);
        txtMAP.setBounds(480, 160, 150, 23);

        jLabel53.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel53.setText("Kelompok Usia");
        jLabel53.setName("jLabel53"); // NOI18N
        FormInput.add(jLabel53);
        jLabel53.setBounds(40, 100, 130, 23);

        jLabel61.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel61.setText(":");
        jLabel61.setName("jLabel61"); // NOI18N
        FormInput.add(jLabel61);
        jLabel61.setBounds(170, 100, 20, 23);

        cmbAgeGroup.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "0 - < 1 bulan", "1 - 11 bulan", "12 - 23 bulan", "24 - 59 bulan", "60 - 143 bulan", ">= 144 bulan" }));
        cmbAgeGroup.setName("cmbAgeGroup"); // NOI18N
        cmbAgeGroup.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbAgeGroupItemStateChanged(evt);
            }
        });
        FormInput.add(cmbAgeGroup);
        cmbAgeGroup.setBounds(180, 100, 150, 23);

        btncalcwbc.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Calculator48.png"))); // NOI18N
        btncalcwbc.setName("btncalcwbc"); // NOI18N
        FormInput.add(btncalcwbc);
        btncalcwbc.setBounds(340, 250, 30, 29);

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
        }else if(NIP.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas");
        }else if(NamaPetugas.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NamaPetugas,"Petugas");
        }else{
            if(akses.getkode().equals("Admin Utama")){
                calculateScore();
                simpan();
            }else{
                if(TanggalRegistrasi.getText().equals("")){
                    TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                }
                if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                    calculateScore();
                    simpan();
                }
            } 
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnSimpanActionPerformed(null);
        }else{
            Valid.pindah(evt,cmbPlatelet,BtnBatal);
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
                if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString())){
                    if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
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
        if(TNoRw.getText().trim().equals("")||TPasien.getText().trim().equals("")){
            Valid.textKosong(TNoRw,"pasien");
        }else if(NIP.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NIP,"Petugas");
        }else if(NamaPetugas.getText().trim().equals("")||NamaPetugas.getText().trim().equals("")){
            Valid.textKosong(NamaPetugas,"Petugas");
        }else{ 
            if(tbObat.getSelectedRow()>-1){
                if(akses.getkode().equals("Admin Utama")){
                    calculateScore();
                    ganti();
                }else{
                    if(NIP.getText().equals(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString())){
                        if(Sequel.cekTanggal48jam(tbObat.getValueAt(tbObat.getSelectedRow(),6).toString()+" "+tbObat.getValueAt(tbObat.getSelectedRow(),7).toString(),Sequel.ambiltanggalsekarang())==true){
                            if(TanggalRegistrasi.getText().equals("")){
                                TanggalRegistrasi.setText(Sequel.cariIsi("select concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) from reg_periksa where reg_periksa.no_rawat=?",TNoRw.getText()));
                            }
                            if(Sequel.cekTanggalRegistrasi(TanggalRegistrasi.getText(),Valid.SetTgl(Tanggal.getSelectedItem()+"")+" "+Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem())==true){
                                calculateScore();
                                ganti();
                            }
                        }
                    }else{
                        JOptionPane.showMessageDialog(null,"Hanya bisa diganti oleh petugas yang bersangkutan..!!");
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

        if(tabMode.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            BtnBatal.requestFocus();
        } else {
            try {
                // Generate HTML report untuk PELOD-2
                String htmlContent = generatePelod2ScoreReport();

                File tempFile = File.createTempFile("pelod2_score_report", ".html");
                tempFile.deleteOnExit();

                try (FileWriter writer = new FileWriter(tempFile, StandardCharsets.UTF_8)) {
                    writer.write(htmlContent);
                }

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(tempFile.toURI());
                } else {
                    JOptionPane.showMessageDialog(null, "Tidak dapat membuka browser. File tersimpan di: " + tempFile.getAbsolutePath());
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error generating report: " + e.getMessage());
                e.printStackTrace();
            }
        }

        this.setCursor(Cursor.getDefaultCursor());
}//GEN-LAST:event_BtnPrintActionPerformed

    private String generatePelod2ScoreReport() {
    StringBuilder html = new StringBuilder();
    html.append("<!DOCTYPE html>\n")
        .append("<html>\n<head>\n<meta charset='UTF-8'>\n")
        .append("<title>Data Catatan Observasi PELOD-2 Score</title>\n")
        .append("<style>\n").append(getReportCSS()).append("</style>\n")
        .append("</head>\n<body>\n<div class='report-container'>\n")
        .append(generateHeaderPelod2())
        .append(generateDataTablePelod2())
        .append("</div>\n<script>\nwindow.onload=function(){setTimeout(function(){window.print();},1000);};\n</script>\n")
        .append("</body>\n</html>");
    return html.toString();
}

private String generateHeaderPelod2() {
    StringBuilder header = new StringBuilder();
    header.append("<div class='header'>\n")
          .append("  <div class='header-top'>\n")
          .append("    <img src='data:image/png;base64,").append(getLogoBase64()).append("' class='logo' alt='Logo'>\n")
          .append("    <div class='company-name'><h1 class='company-title'>PT KALIMANTAN MEDIKA NUSANTARA</h1></div>\n")
          .append("    <div class='hospital-info'>")
          .append(akses.getnamars()).append("<br>")
          .append(akses.getalamatrs()).append("<br>")
          .append(akses.getkabupatenrs()).append(", ").append(akses.getpropinsirs()).append("<br>")
          .append("Email: ").append(akses.getemailrs()).append("<br>")
          .append("Telp: ").append(akses.getkontakrs()).append("</div>\n")
          .append("  </div>\n<hr class='header-divider'>\n")
          .append("  <div class='report-title'>Data Catatan Observasi PELOD-2 Score</div>\n")
          .append("  <div class='date-range'>Periode: ")
          .append(DTPCari1.getSelectedItem()).append(" s.d ").append(DTPCari2.getSelectedItem())
          .append("</div>\n</div>\n");
    return header.toString();
}

private String generateDataTablePelod2() {
    StringBuilder table = new StringBuilder();
    String sql = buildQueryPelod2();

    table.append("<table class='data-table'>\n<thead>\n<tr>\n")
         .append("<th>No</th><th>No.Rawat</th><th>No.RM</th><th>Nama Pasien</th>")
         .append("<th>Tgl</th><th>Jam</th><th>Age Group</th><th>GCS</th><th>Pupil</th><th>Skor Neuro</th>")
         .append("<th>Laktat</th><th>MAP</th><th>Skor Kardio</th><th>PaO2/FiO2</th><th>PaCO2</th><th>Ventilasi</th>")
         .append("<th>Skor Resp</th><th>Kreatinin</th><th>Skor Renal</th><th>WBC</th><th>Platelet</th>")
         .append("<th>Skor Hemato</th><th>Total Skor</th><th>Interpretasi</th><th>Petugas</th>")
         .append("</tr>\n</thead>\n<tbody>\n");

    try (PreparedStatement ps = koneksi.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
        int no = 1;
        while (rs.next()) {
            table.append("<tr>")
                 .append("<td>").append(no++).append("</td>")
                 .append("<td>").append(rs.getString("no_rawat")).append("</td>")
                 .append("<td>").append(rs.getString("no_rkm_medis")).append("</td>")
                 .append("<td>").append(rs.getString("nm_pasien")).append("</td>")
                 .append("<td>").append(rs.getString("tanggal")).append("</td>")
                 .append("<td>").append(rs.getString("jam")).append("</td>")
                 .append("<td>").append(rs.getString("age_group")).append("</td>")
                 .append("<td>").append(rs.getString("gcs")).append("</td>")
                 .append("<td>").append(rs.getString("pupil")).append("</td>")
                 .append("<td>").append(rs.getString("skor_neuro")).append("</td>")
                 .append("<td>").append(rs.getString("laktat")).append("</td>")
                 .append("<td>").append(rs.getString("map")).append("</td>")
                 .append("<td>").append(rs.getString("skor_kardio")).append("</td>")
                 .append("<td>").append(rs.getString("pao2fio2")).append("</td>")
                 .append("<td>").append(rs.getString("paco2")).append("</td>")
                 .append("<td>").append(rs.getString("ventilasi")).append("</td>")
                 .append("<td>").append(rs.getString("skor_resp")).append("</td>")
                 .append("<td>").append(rs.getString("kreatinin")).append("</td>")
                 .append("<td>").append(rs.getString("skor_renal")).append("</td>")
                 .append("<td>").append(rs.getString("wbc")).append("</td>")
                 .append("<td>").append(rs.getString("platelet")).append("</td>")
                 .append("<td>").append(rs.getString("skor_hemato")).append("</td>")
                 .append("<td><strong>").append(rs.getString("total_skor")).append("</strong></td>")
                 .append("<td>").append(rs.getString("interpretasi")).append("</td>")
                 .append("<td>").append(rs.getString("nama")).append("</td>")
                 .append("</tr>\n");
        }
    } catch (Exception e) {
        e.printStackTrace();
    }

    table.append("</tbody>\n</table>\n");
    return table.toString();
}

private String buildQueryPelod2() {
    String baseQuery = 
        "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
        "catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam, " +
        "catatan_observasi_pelod2_score.age_group, catatan_observasi_pelod2_score.gcs, catatan_observasi_pelod2_score.pupil, " +
        "catatan_observasi_pelod2_score.skor_neuro, catatan_observasi_pelod2_score.laktat, catatan_observasi_pelod2_score.map, " +
        "catatan_observasi_pelod2_score.skor_kardio, catatan_observasi_pelod2_score.pao2fio2, catatan_observasi_pelod2_score.paco2, " +
        "catatan_observasi_pelod2_score.ventilasi, catatan_observasi_pelod2_score.skor_resp, catatan_observasi_pelod2_score.kreatinin, " +
        "catatan_observasi_pelod2_score.skor_renal, catatan_observasi_pelod2_score.wbc, catatan_observasi_pelod2_score.platelet, " +
        "catatan_observasi_pelod2_score.skor_hemato, catatan_observasi_pelod2_score.total_skor, catatan_observasi_pelod2_score.interpretasi, " +
        "petugas.nama " +
        "from catatan_observasi_pelod2_score " +
        "inner join reg_periksa on catatan_observasi_pelod2_score.no_rawat=reg_periksa.no_rawat " +
        "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
        "inner join petugas on catatan_observasi_pelod2_score.nip=petugas.nip " +
        "where catatan_observasi_pelod2_score.tanggal between '" + Valid.SetTgl(DTPCari1.getSelectedItem()+"") + 
        "' and '" + Valid.SetTgl(DTPCari2.getSelectedItem()+"") + "'";

    if (!TCari.getText().trim().equals("")) {
        baseQuery += " and (reg_periksa.no_rawat like '%" + TCari.getText().trim() + "%' or " +
            "pasien.no_rkm_medis like '%" + TCari.getText().trim() + "%' or " +
            "pasien.nm_pasien like '%" + TCari.getText().trim() + "%' or " +
            "catatan_observasi_pelod2_score.nip like '%" + TCari.getText().trim() + "%' or " +
            "petugas.nama like '%" + TCari.getText().trim() + "%')";
    }

    baseQuery += " order by catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam";
    return baseQuery;
}
    
    private String getReportCSS() {
    StringBuilder css = new StringBuilder();
    css.append("@page {\n")
       .append("    size: A4 landscape;\n")
       .append("    margin: 0.5in;\n")
       .append("}\n\n")
       .append("body {\n")
       .append("    font-family: Arial, sans-serif;\n")
       .append("    font-size: 8pt;\n")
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
       .append("    margin-bottom: 15px;\n")
       .append("    padding: 10px 0;\n")
       .append("}\n\n")
       .append(".header-top {\n")
       .append("    display: flex;\n")
       .append("    align-items: center;\n")
       .append("    justify-content: space-between;\n")
       .append("    gap: 15px;\n")
       .append("    margin-bottom: 10px;\n")
       .append("}\n\n")
       .append(".logo {\n")
       .append("    flex-shrink: 0;\n")
       .append("    width: 90px;\n")
       .append("    height: 90px;\n")
       .append("    object-fit: contain;\n")
       .append("}\n\n")
       .append(".company-name {\n")
       .append("    flex-grow: 1;\n")
       .append("    display: flex;\n")
       .append("    align-items: center;\n")
       .append("    justify-content: left;\n")
       .append("}\n\n")
       .append(".company-title {\n")
       .append("    font-size: 20px;\n")
       .append("    font-weight: bold;\n")
       .append("    color: #333;\n")
       .append("    text-transform: uppercase;\n")
       .append("    letter-spacing: 1px;\n")
       .append("    margin: 0;\n")
       .append("}\n\n")
       .append(".hospital-info {\n")
       .append("    flex-shrink: 0;\n")
       .append("    width: 190px;\n")
       .append("    font-size: 11px;\n")
       .append("    line-height: 1.4;\n")
       .append("    text-align: left;\n")
       .append("}\n\n")
       .append(".header-divider {\n")
       .append("    border: none;\n")
       .append("    border-top: 2px solid #000;\n")
       .append("    margin: 10px 0;\n")
       .append("}\n\n")
       .append(".report-title {\n")
       .append("    font-size: 14pt;\n")
       .append("    font-weight: bold;\n")
       .append("    margin: 15px 0 10px 0;\n")
       .append("    text-transform: uppercase;\n")
       .append("}\n\n")
       .append(".date-range {\n")
       .append("    font-size: 10pt;\n")
       .append("    margin-bottom: 15px;\n")
       .append("}\n\n")
       .append(".data-table {\n")
       .append("    width: 100%;\n")
       .append("    border-collapse: collapse;\n")
       .append("    font-size: 7pt;\n")
       .append("    margin-top: 10px;\n")
       .append("}\n\n")
       .append(".data-table th,\n")
       .append(".data-table td {\n")
       .append("    border: 1px solid #333;\n")
       .append("    padding: 3px;\n")
       .append("    text-align: center;\n")
       .append("    vertical-align: middle;\n")
       .append("}\n\n")
       .append(".data-table th {\n")
       .append("    background-color: #f0f0f0;\n")
       .append("    font-weight: bold;\n")
       .append("    font-size: 7pt;\n")
       .append("}\n\n")
       .append(".data-table td {\n")
       .append("    font-size: 6.5pt;\n")
       .append("}\n\n")
       .append(".text-left {\n")
       .append("    text-align: left !important;\n")
       .append("}\n\n")
       .append(".number-col { width: 25px; }\n")
       .append(".rawat-col { width: 80px; }\n")
       .append(".name-col { width: 100px; }\n")
       .append(".date-col { width: 65px; }\n")
       .append(".vital-col { width: 40px; }\n")
       .append(".score-col { width: 30px; }\n\n")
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

    private void NIPKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NIPKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            NamaPetugas.setText(Sequel.CariPetugas(NIP.getText()));
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            Detik.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            cmbAgeGroup.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            btnPetugasActionPerformed(null);
        }
    }//GEN-LAST:event_NIPKeyPressed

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

    private void btnPetugasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnPetugasKeyPressed
        Valid.pindah(evt,Detik,cmbAgeGroup);
    }//GEN-LAST:event_btnPetugasKeyPressed

    private void MnPengkajianPelod2ScoreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnPengkajianPelod2ScoreActionPerformed
        if(tbObat.getSelectedRow()>-1){
            Map<String, Object> param = new HashMap<>();
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());  
            param.put("logo",Sequel.cariGambar("select setting.logo from setting")); 
                Valid.MyReportqry("rptFormulirCatatanObservasiPelod2Score.jasper","report","::[ Formulir Catatan Observasi Pelod 2 Score ]::",
                    "select reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, " +
                    "reg_periksa.umurdaftar, reg_periksa.sttsumur, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
                    "pasien.jk, pasien.tmp_lahir, pasien.tgl_lahir, " +
                    "catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam, " +
                    "catatan_observasi_pelod2_score.age_group, catatan_observasi_pelod2_score.gcs, catatan_observasi_pelod2_score.pupil, " +
                    "catatan_observasi_pelod2_score.skor_neuro, catatan_observasi_pelod2_score.laktat, catatan_observasi_pelod2_score.map, " +
                    "catatan_observasi_pelod2_score.skor_kardio, catatan_observasi_pelod2_score.pao2fio2, catatan_observasi_pelod2_score.paco2, " +
                    "catatan_observasi_pelod2_score.ventilasi, catatan_observasi_pelod2_score.skor_resp, catatan_observasi_pelod2_score.kreatinin, " +
                    "catatan_observasi_pelod2_score.skor_renal, catatan_observasi_pelod2_score.wbc, catatan_observasi_pelod2_score.platelet, " +
                    "catatan_observasi_pelod2_score.skor_hemato, catatan_observasi_pelod2_score.total_skor, catatan_observasi_pelod2_score.interpretasi, petugas.nip, petugas.nama " +
                    "from catatan_observasi_pelod2_score " +
                    "inner join reg_periksa on catatan_observasi_pelod2_score.no_rawat=reg_periksa.no_rawat " +
                    "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                    "inner join petugas on catatan_observasi_pelod2_score.nip=petugas.nip " +
                    "where reg_periksa.no_rawat='"+tbObat.getValueAt(tbObat.getSelectedRow(),0).toString()+"' " +
                    "order by catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam",param);
        }
    }//GEN-LAST:event_MnPengkajianPelod2ScoreActionPerformed

    private void SkorKardioKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorKardioKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorKardioKeyPressed

    private void SkorHematoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorHematoKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorHematoKeyPressed

    private void SkorNeuroKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorNeuroKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorNeuroKeyPressed

    private void TotalSkorKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TotalSkorKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_TotalSkorKeyPressed

    private void ParameterSkorKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ParameterSkorKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_ParameterSkorKeyPressed

    private void txtKreatininKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtKreatininKeyReleased
        calculateScore();
    }//GEN-LAST:event_txtKreatininKeyReleased

    private void SkorRespKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorRespKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorRespKeyPressed

    private void SkorRenalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SkorRenalKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SkorRenalKeyPressed

    private void cmbWBCItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbWBCItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbWBCItemStateChanged

    private void cmbGCSItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbGCSItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbGCSItemStateChanged

    private void cmbLaktatItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbLaktatItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbLaktatItemStateChanged

    private void cmbPaO2FiO2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbPaO2FiO2ItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbPaO2FiO2ItemStateChanged

    private void cmbPlateletItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbPlateletItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbPlateletItemStateChanged

    private void cmbPupilItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbPupilItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbPupilItemStateChanged

    private void cmbVentilasiItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbVentilasiItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbVentilasiItemStateChanged

    private void cmbPaCO2ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbPaCO2ItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbPaCO2ItemStateChanged

    private void txtMAPKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMAPKeyReleased
        calculateScore();
    }//GEN-LAST:event_txtMAPKeyReleased

    private void cmbAgeGroupItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbAgeGroupItemStateChanged
        calculateScore();
    }//GEN-LAST:event_cmbAgeGroupItemStateChanged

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
            RMDataCatatanObservasiPelod2Score dialog = new RMDataCatatanObservasiPelod2Score(new javax.swing.JFrame(), true);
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
    private widget.CekBox ChkKejadian;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.ComboBox Detik;
    private widget.PanelBiasa FormInput;
    private widget.TextBox JK;
    private widget.ComboBox Jam;
    private widget.Label LCount;
    private widget.ComboBox Menit;
    private javax.swing.JMenuItem MnPengkajianPelod2Score;
    private widget.TextBox NIP;
    private widget.TextBox NamaPetugas;
    private javax.swing.JPanel PanelInput;
    private widget.TextBox ParameterSkor;
    private widget.ScrollPane Scroll;
    private widget.TextBox SkorHemato;
    private widget.TextBox SkorKardio;
    private widget.TextBox SkorNeuro;
    private widget.TextBox SkorRenal;
    private widget.TextBox SkorResp;
    private widget.TextBox TCari;
    private widget.TextBox TNoRM;
    private widget.TextBox TNoRw;
    private widget.TextBox TPasien;
    private widget.Tanggal Tanggal;
    private widget.TextBox TanggalRegistrasi;
    private widget.TextBox TglLahir;
    private widget.TextBox TotalSkor;
    private widget.TextBox Umur;
    private widget.Button btnPetugas;
    private widget.Button btncalcwbc;
    private widget.ComboBox cmbAgeGroup;
    private widget.ComboBox cmbGCS;
    private widget.ComboBox cmbLaktat;
    private widget.ComboBox cmbPaCO2;
    private widget.ComboBox cmbPaO2FiO2;
    private widget.ComboBox cmbPlatelet;
    private widget.ComboBox cmbPupil;
    private widget.ComboBox cmbVentilasi;
    private widget.ComboBox cmbWBC;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel18;
    private widget.Label jLabel19;
    private widget.Label jLabel21;
    private widget.Label jLabel4;
    private widget.Label jLabel45;
    private widget.Label jLabel46;
    private widget.Label jLabel47;
    private widget.Label jLabel48;
    private widget.Label jLabel49;
    private widget.Label jLabel50;
    private widget.Label jLabel51;
    private widget.Label jLabel52;
    private widget.Label jLabel53;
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
    private widget.Label jLabel67;
    private widget.Label jLabel68;
    private widget.Label jLabel7;
    private widget.Label jLabel71;
    private widget.Label jLabel72;
    private widget.Label jLabel73;
    private widget.Label jLabel74;
    private widget.Label jLabel77;
    private widget.Label jLabel78;
    private widget.Label jLabel8;
    private widget.Label jLabel84;
    private widget.Label jLabel85;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.ScrollPane scrollInput;
    private widget.Table tbObat;
    private widget.TextBox txtKreatinin;
    private widget.TextBox txtMAP;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
    Valid.tabelKosong(tabMode);
    try {
        if (TCari.getText().trim().equals("")) {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur, " +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam, " +
                "catatan_observasi_pelod2_score.age_group, catatan_observasi_pelod2_score.gcs, catatan_observasi_pelod2_score.pupil, " +
                "catatan_observasi_pelod2_score.skor_neuro, catatan_observasi_pelod2_score.laktat, catatan_observasi_pelod2_score.map, " +
                "catatan_observasi_pelod2_score.skor_kardio, catatan_observasi_pelod2_score.pao2fio2, catatan_observasi_pelod2_score.paco2, " +
                "catatan_observasi_pelod2_score.ventilasi, catatan_observasi_pelod2_score.skor_resp, catatan_observasi_pelod2_score.kreatinin, " +
                "catatan_observasi_pelod2_score.skor_renal, catatan_observasi_pelod2_score.wbc, catatan_observasi_pelod2_score.platelet, " +
                "catatan_observasi_pelod2_score.skor_hemato, catatan_observasi_pelod2_score.total_skor, catatan_observasi_pelod2_score.interpretasi, " +
                "petugas.nip, petugas.nama " +
                "FROM catatan_observasi_pelod2_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_pelod2_score.no_rawat=reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "INNER JOIN petugas ON catatan_observasi_pelod2_score.nip=petugas.nip " +
                "WHERE catatan_observasi_pelod2_score.no_rawat LIKE ? OR pasien.no_rkm_medis LIKE ? OR pasien.nm_pasien LIKE ? " +
                "ORDER BY catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam"
            );
        } else {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.no_rkm_medis, pasien.nm_pasien, reg_periksa.umurdaftar, reg_periksa.sttsumur, " +
                "pasien.jk, pasien.tgl_lahir, catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam, " +
                "catatan_observasi_pelod2_score.age_group, catatan_observasi_pelod2_score.gcs, catatan_observasi_pelod2_score.pupil, " +
                "catatan_observasi_pelod2_score.skor_neuro, catatan_observasi_pelod2_score.laktat, catatan_observasi_pelod2_score.map, " +
                "catatan_observasi_pelod2_score.skor_kardio, catatan_observasi_pelod2_score.pao2fio2, catatan_observasi_pelod2_score.paco2, " +
                "catatan_observasi_pelod2_score.ventilasi, catatan_observasi_pelod2_score.skor_resp, catatan_observasi_pelod2_score.kreatinin, " +
                "catatan_observasi_pelod2_score.skor_renal, catatan_observasi_pelod2_score.wbc, catatan_observasi_pelod2_score.platelet, " +
                "catatan_observasi_pelod2_score.skor_hemato, catatan_observasi_pelod2_score.total_skor, catatan_observasi_pelod2_score.interpretasi, " +
                "petugas.nip, petugas.nama " +
                "FROM catatan_observasi_pelod2_score " +
                "INNER JOIN reg_periksa ON catatan_observasi_pelod2_score.no_rawat=reg_periksa.no_rawat " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "INNER JOIN petugas ON catatan_observasi_pelod2_score.nip=petugas.nip " +
                "WHERE catatan_observasi_pelod2_score.no_rawat LIKE ? OR pasien.no_rkm_medis LIKE ? OR pasien.nm_pasien LIKE ? " +
                "ORDER BY catatan_observasi_pelod2_score.tanggal, catatan_observasi_pelod2_score.jam"
            );
        }
        try {
            if(!TCari.getText().trim().equals("")){
                ps.setString(1,"%"+TCari.getText()+"%");
                ps.setString(2,"%"+TCari.getText()+"%");
                ps.setString(3,"%"+TCari.getText()+"%");
            }else{
                ps.setString(1,"%"+TCari.getText()+"%");
                ps.setString(2,"%"+TCari.getText()+"%");
                ps.setString(3,"%"+TCari.getText()+"%");
            }
            rs=ps.executeQuery();
            while(rs.next()){
                tabMode.addRow(new Object[]{
                    rs.getString("no_rawat"),
                    rs.getString("no_rkm_medis"),
                    rs.getString("nm_pasien"),
                    rs.getString("umurdaftar")+" "+rs.getString("sttsumur"),
                    rs.getString("jk"),
                    rs.getString("tgl_lahir"),
                    rs.getString("tanggal"),
                    rs.getString("jam"),
                    rs.getString("age_group"),
                    rs.getString("gcs"),
                    rs.getString("pupil"),
                    rs.getString("skor_neuro"),
                    rs.getString("laktat"),
                    rs.getString("map"),
                    rs.getString("skor_kardio"),
                    rs.getString("pao2fio2"),
                    rs.getString("paco2"),
                    rs.getString("ventilasi"),
                    rs.getString("skor_resp"),
                    rs.getString("kreatinin"),
                    rs.getString("skor_renal"),
                    rs.getString("wbc"),
                    rs.getString("platelet"),
                    rs.getString("skor_hemato"),
                    rs.getString("total_skor"),
                    rs.getString("interpretasi"),
                    rs.getString("nip"),
                    rs.getString("nama")
                });
            }
        } catch(Exception e){
            System.out.println("Notifikasi : "+e);
        } finally{
            if(rs != null){
                rs.close();
            }
            if(ps != null){
                ps.close();
            }
        }
    } catch(Exception e){
        System.out.println("Notifikasi : "+e);
    }
    
    LCount.setText("" + tabMode.getRowCount());
}
    
    public void emptTeks() {
        // Reset combo boxes to default
        cmbAgeGroup.setSelectedIndex(0);
        cmbGCS.setSelectedIndex(0);
        cmbPupil.setSelectedIndex(0);
        cmbLaktat.setSelectedIndex(0);
        cmbPaO2FiO2.setSelectedIndex(0);
        cmbPaCO2.setSelectedIndex(0);
        cmbVentilasi.setSelectedIndex(0);
        cmbWBC.setSelectedIndex(0);
        cmbPlatelet.setSelectedIndex(0);

        // Reset scores
        txtMAP.setText("0");
        txtKreatinin.setText("0");
        SkorNeuro.setText("0");
        SkorKardio.setText("0");
        SkorResp.setText("0");
        SkorRenal.setText("0");
        SkorHemato.setText("0");
        TotalSkor.setText("0");
        ParameterSkor.setText("");

        // Reset background colors
        SkorNeuro.setBackground(Color.WHITE);
        SkorKardio.setBackground(Color.WHITE);
        SkorResp.setBackground(Color.WHITE);
        SkorRenal.setBackground(Color.WHITE);
        SkorHemato.setBackground(Color.WHITE);
        TotalSkor.setBackground(Color.WHITE);
        ParameterSkor.setBackground(Color.WHITE);
        
        Tanggal.setDate(new Date());
        
        TNoRw.requestFocus();
        
       
    } 
    
    private void getData() {
        if(tbObat.getSelectedRow() != -1){
            TNoRw.setText(tbObat.getValueAt(tbObat.getSelectedRow(),0).toString());
            TNoRM.setText(tbObat.getValueAt(tbObat.getSelectedRow(),1).toString());
            TPasien.setText(tbObat.getValueAt(tbObat.getSelectedRow(),2).toString());
            Umur.setText(tbObat.getValueAt(tbObat.getSelectedRow(),3).toString());
            JK.setText(tbObat.getValueAt(tbObat.getSelectedRow(),4).toString());
            TglLahir.setText(tbObat.getValueAt(tbObat.getSelectedRow(),5).toString());
            Valid.SetTgl(Tanggal,tbObat.getValueAt(tbObat.getSelectedRow(),6).toString());

            // jam split
            String jam = tbObat.getValueAt(tbObat.getSelectedRow(),7).toString();
            if(jam.length() >= 8){
                Jam.setSelectedItem(jam.substring(0,2));
                Menit.setSelectedItem(jam.substring(3,5));
                Detik.setSelectedItem(jam.substring(6,8));
            }

                cmbAgeGroup.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 8).toString());
                cmbGCS.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 9).toString());
                cmbPupil.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 10).toString());
                SkorNeuro.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 11).toString());
                
                cmbLaktat.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 12).toString());
                txtMAP.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 13).toString());
                SkorKardio.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 14).toString());
                
                cmbPaO2FiO2.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 15).toString());
                cmbPaCO2.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 16).toString());
                cmbVentilasi.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 17).toString());
                SkorResp.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 18).toString());
                
                txtKreatinin.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 19).toString());
                SkorRenal.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 20).toString());
                
                cmbWBC.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 21).toString());
                cmbPlatelet.setSelectedItem(tbObat.getValueAt(tbObat.getSelectedRow(), 22).toString());
                SkorHemato.setText(tbObat.getValueAt(tbObat.getSelectedRow(), 23).toString());

                TotalSkor.setText(tbObat.getValueAt(tbObat.getSelectedRow(),24).toString());
                ParameterSkor.setText(tbObat.getValueAt(tbObat.getSelectedRow(),25).toString());
            
                NIP.setText(tbObat.getValueAt(tbObat.getSelectedRow(),26).toString());
                NamaPetugas.setText(tbObat.getValueAt(tbObat.getSelectedRow(),27).toString());
            
            
        }
    }

    // Menerima input desimal dengan koma (format Indonesia, mis. "41,6") atau
    // titik (mis. "41.6"), lalu dibulatkan ke bilangan bulat terdekat karena
    // seluruh ambang batas PELOD-2 (Table 6, Leteurtre 2013) dalam bilangan bulat.
    private int parseAngkaKlinis(String text) throws NumberFormatException {
        return (int) Math.round(Double.parseDouble(text.trim().replace(",", ".")));
    }

    // Calculate PELOD-2 Score
    private void calculateScore() {
        int totalScore = 0;

        // Neurological Score
        int neuroScore = 0;
        String gcs = cmbGCS.getSelectedItem().toString();
        if (gcs.equals(">= 11")) {
            neuroScore += 0;
        } else if (gcs.equals("5-10")) {
            neuroScore += 1;
        } else if (gcs.equals("3-4")) {
            neuroScore += 4;
        }

        if (cmbPupil.getSelectedIndex() == 1) {
            neuroScore += 5; // Kedua fixed
        }
        SkorNeuro.setText(String.valueOf(neuroScore));
        SkorNeuro.setBackground(getScoreColor(neuroScore));
        totalScore += neuroScore;

        // Cardiovascular Score
        int kardioScore = 0;
        String laktat = cmbLaktat.getSelectedItem().toString();
        if (laktat.equals("< 5.0")) {
            kardioScore += 0;
        } else if (laktat.equals("5.0-10.9")) {
            kardioScore += 1;
        } else if (laktat.equals(">= 11.0")) {
            kardioScore += 4;
        }

        // MAP scoring berdasarkan age group
        try {
            if (!txtMAP.getText().trim().isEmpty()) {
                int map = parseAngkaKlinis(txtMAP.getText());
                int ageGroup = cmbAgeGroup.getSelectedIndex();

                switch (ageGroup) {
                    case 0: // 0-<1 bulan
                        if (map <= 16) {
                            kardioScore += 6;
                        } else if (map <= 30) {
                            kardioScore += 3;
                        } else if (map <= 45) {
                            kardioScore += 2;
                        }
                        break;
                    case 1: // 1-11 bulan
                        if (map <= 24) {
                            kardioScore += 6;
                        } else if (map <= 38) {
                            kardioScore += 3;
                        } else if (map <= 54) {
                            kardioScore += 2;
                        }
                        break;
                    case 2: // 12-23 bulan
                        if (map <= 30) {
                            kardioScore += 6;
                        } else if (map <= 43) {
                            kardioScore += 3;
                        } else if (map <= 59) {
                            kardioScore += 2;
                        }
                        break;
                    case 3: // 24-59 bulan
                        if (map <= 31) {
                            kardioScore += 6;
                        } else if (map <= 44) {
                            kardioScore += 3;
                        } else if (map <= 61) {
                            kardioScore += 2;
                        }
                        break;
                    case 4: // 60-143 bulan
                        if (map <= 35) {
                            kardioScore += 6;
                        } else if (map <= 48) {
                            kardioScore += 3;
                        } else if (map <= 64) {
                            kardioScore += 2;
                        }
                        break;
                    case 5: // ≥144 bulan
                        if (map <= 37) {
                            kardioScore += 6;
                        } else if (map <= 51) {
                            kardioScore += 3;
                        } else if (map <= 66) {
                            kardioScore += 2;
                        }
                        break;
                }
            }
        } catch (NumberFormatException e) {
            // MAP tidak valid, skip
        }

        SkorKardio.setText(String.valueOf(kardioScore));
        SkorKardio.setBackground(getScoreColor(kardioScore));
        totalScore += kardioScore;

        // Respiratory Score
        int respScore = 0;
        if (cmbPaO2FiO2.getSelectedIndex() == 1) {
            respScore += 2; // <= 60
        }
        String paco2 = cmbPaCO2.getSelectedItem().toString();
        if (paco2.equals("<= 58")) {
            respScore += 0;
        } else if (paco2.equals("59-94")) {
            respScore += 1;
        } else if (paco2.equals(">= 95")) {
            respScore += 3;
        }

        if (cmbVentilasi.getSelectedIndex() == 1) {
            respScore += 3; // Ya
        }
        SkorResp.setText(String.valueOf(respScore));
        SkorResp.setBackground(getScoreColor(respScore));
        totalScore += respScore;

        // Renal Score
        int renalScore = 0;
        try {
            if (!txtKreatinin.getText().trim().isEmpty()) {
                int kreatinin = parseAngkaKlinis(txtKreatinin.getText());
                int ageGroup = cmbAgeGroup.getSelectedIndex();

                switch (ageGroup) {
                    case 0: // 0-<1 bulan
                        if (kreatinin >= 70) {
                            renalScore = 2;
                        }
                        break;
                    case 1: // 1-11 bulan
                        if (kreatinin >= 23) {
                            renalScore = 2;
                        }
                        break;
                    case 2: // 12-23 bulan
                        if (kreatinin >= 35) {
                            renalScore = 2;
                        }
                        break;
                    case 3: // 24-59 bulan
                        if (kreatinin >= 51) {
                            renalScore = 2;
                        }
                        break;
                    case 4: // 60-143 bulan
                        if (kreatinin >= 59) {
                            renalScore = 2;
                        }
                        break;
                    case 5: // ≥144 bulan
                        if (kreatinin >= 93) {
                            renalScore = 2;
                        }
                        break;
                }
            }
        } catch (NumberFormatException e) {
            // Kreatinin tidak valid, skip
        }

        SkorRenal.setText(String.valueOf(renalScore));
        SkorRenal.setBackground(getScoreColor(renalScore));
        totalScore += renalScore;

        // Hematologi Score
        int hematoScore = 0;
        if (cmbWBC.getSelectedIndex() == 1) {
            hematoScore += 2; // <= 2
        }
        String platelet = cmbPlatelet.getSelectedItem().toString();
        if (platelet.equals(">= 142")) {
            hematoScore += 0;
        } else if (platelet.equals("77-141")) {
            hematoScore += 1;
        } else if (platelet.equals("<= 76")) {
            hematoScore += 2;
        }

        SkorHemato.setText(String.valueOf(hematoScore));
        SkorHemato.setBackground(getScoreColor(hematoScore));
        totalScore += hematoScore;

        // Update Total Score
        TotalSkor.setText(String.valueOf(totalScore));
        TotalSkor.setBackground(getScoreColor(totalScore));

        // Interpretasi berdasarkan total score
        String interpretasi = getInterpretasi(totalScore);
        ParameterSkor.setText(interpretasi);
        ParameterSkor.setBackground(getInterpretationColor(totalScore));
    }

    private Color getScoreColor(int score) {
        if (score == 0) {
            return Color.WHITE;
        } else if (score <= 2) {
            return new Color(255, 255, 200); // Light yellow
        } else if (score <= 5) {
            return new Color(255, 220, 150); // Orange
        } else {
            return new Color(255, 180, 180); // Light red
        }
    }

    private Color getInterpretationColor(int totalScore) {
        if (totalScore == 0) {
            return new Color(200, 255, 200); // Light green
        } else if (totalScore <= 4) {
            return new Color(255, 255, 200); // Light yellow
        } else if (totalScore <= 10) {
            return new Color(255, 220, 150); // Orange
        } else {
            return new Color(255, 180, 180); // Light red
        }
    }

    // Logit(mortality) = -6.61 + 0.47 x skor PELOD-2; Probabilitas = 1/(1+exp(-logit))
    // Sumber: Leteurtre S, et al. PELOD-2. Crit Care Med 2013;41:1761-1773 (Table 6, footnote).
    private double hitungProbabilitasMortalitas(int totalScore) {
        double logit = -6.61 + (0.47 * totalScore);
        return 1.0 / (1.0 + Math.exp(-logit));
    }

    private String getInterpretasi(int totalScore) {
        String persen = String.format("%.1f", hitungProbabilitasMortalitas(totalScore) * 100);
        String kategori;
        String keterangan;
        if (totalScore == 0) {
            kategori = "Risiko Sangat Rendah";
            keterangan = "Tidak ada disfungsi organ yang terdeteksi.";
        } else if (totalScore <= 4) {
            kategori = "Risiko Rendah";
            keterangan = "1-2 disfungsi organ.";
        } else if (totalScore <= 10) {
            kategori = "Risiko Sedang";
            keterangan = "3 disfungsi organ. Diperlukan monitoring ketat.";
        } else if (totalScore <= 16) {
            kategori = "Risiko Tinggi";
            keterangan = "4 disfungsi organ. Diperlukan intervensi intensif.";
        } else {
            kategori = "Risiko Sangat Tinggi";
            keterangan = "5 atau lebih disfungsi organ. Kondisi kritis.";
        }
        return kategori + " - Probabilitas Mortalitas (formula PELOD-2): " + persen + "%. " + keterangan;
    }
    
    private void isRawat() {
        try {
            ps=koneksi.prepareStatement(
                    "select reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,reg_periksa.tgl_registrasi,reg_periksa.umurdaftar,"+
                    "reg_periksa.sttsumur,reg_periksa.jam_reg from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis where reg_periksa.no_rawat=?");
            try {
                ps.setString(1,TNoRw.getText());
                rs=ps.executeQuery();
                if(rs.next()){
                    TNoRM.setText(rs.getString("no_rkm_medis"));
                    DTPCari1.setDate(rs.getDate("tgl_registrasi"));
                    TPasien.setText(rs.getString("nm_pasien"));
                    JK.setText(rs.getString("jk"));
                    Umur.setText(rs.getString("umurdaftar")+" "+rs.getString("sttsumur"));
                    TglLahir.setText(rs.getString("tgl_lahir"));
                    TanggalRegistrasi.setText(rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg"));   
                    
                    // Auto-select age group based on age
                        int umur = rs.getInt("umurdaftar");
                        String satuan = rs.getString("sttsumur");
                        int bulan = 0;

                        if (satuan.equalsIgnoreCase("Hr")) {
                            bulan = 0; // umur hari -> anggap 0 bulan
                        } else if (satuan.equalsIgnoreCase("Bl")) {
                            bulan = umur; // umur bulan
                        } else if (satuan.equalsIgnoreCase("Th")) {
                            bulan = umur * 12; // umur tahun -> konversi ke bulan
                        }

                        // mapping ke cmbAgeGroup
                        if (bulan < 1) {
                            cmbAgeGroup.setSelectedIndex(0); // 0 - < 1 bulan
                        } else if (bulan <= 11) {
                            cmbAgeGroup.setSelectedIndex(1); // 1 - 11 bulan
                        } else if (bulan <= 23) {
                            cmbAgeGroup.setSelectedIndex(2); // 12 - 23 bulan
                        } else if (bulan <= 59) {
                            cmbAgeGroup.setSelectedIndex(3); // 24 - 59 bulan
                        } else if (bulan <= 143) {
                            cmbAgeGroup.setSelectedIndex(4); // 60 - 143 bulan
                        } else {
                            cmbAgeGroup.setSelectedIndex(5); // >= 144 bulan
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
    
    public void isCek(){
        BtnSimpan.setEnabled(akses.getcatatan_observasi_icu());
        BtnHapus.setEnabled(akses.getcatatan_observasi_icu());
        BtnEdit.setEnabled(akses.getcatatan_observasi_icu());
        BtnPrint.setEnabled(akses.getcatatan_observasi_icu()); 
        if(akses.getjml2()>=1){
            NIP.setEditable(false);
            btnPetugas.setEnabled(false);
            NIP.setText(akses.getkode());
            NamaPetugas.setText(Sequel.CariPetugas(NIP.getText()));
            if(NamaPetugas.getText().equals("")){
                NIP.setText("");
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
        new Timer(1000, taskPerformer).start();
    }

    private void ganti() {
       if (Sequel.mengedittf("catatan_observasi_pelod2_score", "no_rawat=? and tanggal=? and jam=?",
                    "no_rawat=?,tanggal=?,jam=?," +
                    "catatan_observasi_pelod2_score.age_group=?, catatan_observasi_pelod2_score.gcs=?, catatan_observasi_pelod2_score.pupil=?, " +
                    "catatan_observasi_pelod2_score.skor_neuro=?, catatan_observasi_pelod2_score.laktat=?, catatan_observasi_pelod2_score.map=?, " +
                    "catatan_observasi_pelod2_score.skor_kardio=?, catatan_observasi_pelod2_score.pao2fio2=?, catatan_observasi_pelod2_score.paco2=?, " +
                    "catatan_observasi_pelod2_score.ventilasi=?, catatan_observasi_pelod2_score.skor_resp=?, catatan_observasi_pelod2_score.kreatinin=?, " +
                    "catatan_observasi_pelod2_score.skor_renal=?, catatan_observasi_pelod2_score.wbc=?, catatan_observasi_pelod2_score.platelet=?, " +
                    "catatan_observasi_pelod2_score.skor_hemato=?, catatan_observasi_pelod2_score.total_skor=?, catatan_observasi_pelod2_score.interpretasi=?,nip=?", 25, new String[]{                                      
                        TNoRw.getText(),
                        Valid.SetTgl(Tanggal.getSelectedItem()+""),
                        Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                        cmbAgeGroup.getSelectedItem().toString(), cmbGCS.getSelectedItem().toString(), cmbPupil.getSelectedItem().toString(), SkorNeuro.getText(),
                        cmbLaktat.getSelectedItem().toString(), txtMAP.getText(), SkorKardio.getText(), cmbPaO2FiO2.getSelectedItem().toString(),
                        cmbPaCO2.getSelectedItem().toString(), cmbVentilasi.getSelectedItem().toString(), SkorResp.getText(), txtKreatinin.getText(),
                        SkorRenal.getText(), cmbWBC.getSelectedItem().toString(), cmbPlatelet.getSelectedItem().toString(), SkorHemato.getText(),
                        TotalSkor.getText(), ParameterSkor.getText(),                                    
                        NIP.getText(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 0).toString(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 6).toString(),
                        tbObat.getValueAt(tbObat.getSelectedRow(), 7).toString(),
        }
        ) == true) {
            // update model di tabel sesuai perubahan
            tbObat.setValueAt(TNoRw.getText(),tbObat.getSelectedRow(),0);
            tbObat.setValueAt(TNoRM.getText(),tbObat.getSelectedRow(),1);
            tbObat.setValueAt(TPasien.getText(),tbObat.getSelectedRow(),2);
            tbObat.setValueAt(Umur.getText(),tbObat.getSelectedRow(),3);
            tbObat.setValueAt(JK.getText(),tbObat.getSelectedRow(),4);
            tbObat.setValueAt(TglLahir.getText(),tbObat.getSelectedRow(),5);
            tbObat.setValueAt(Valid.SetTgl(Tanggal.getSelectedItem()+""),tbObat.getSelectedRow(),6);
            tbObat.setValueAt(Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),tbObat.getSelectedRow(),7);
            tbObat.setValueAt(cmbAgeGroup.getSelectedItem().toString(),tbObat.getSelectedRow(),8);
            tbObat.setValueAt(cmbGCS.getSelectedItem().toString(),tbObat.getSelectedRow(),9);
            tbObat.setValueAt(cmbPupil.getSelectedItem().toString(),tbObat.getSelectedRow(),10);
            tbObat.setValueAt(SkorNeuro.getText(),tbObat.getSelectedRow(),11);
            tbObat.setValueAt(cmbLaktat.getSelectedItem().toString(),tbObat.getSelectedRow(),12);
            tbObat.setValueAt(txtMAP.getText(),tbObat.getSelectedRow(),13);
            tbObat.setValueAt(SkorKardio.getText(),tbObat.getSelectedRow(),14);
            tbObat.setValueAt(cmbPaO2FiO2.getSelectedItem().toString(),tbObat.getSelectedRow(),15);
            tbObat.setValueAt(cmbPaCO2.getSelectedItem().toString(),tbObat.getSelectedRow(),16);
            tbObat.setValueAt(cmbVentilasi.getSelectedItem().toString(),tbObat.getSelectedRow(),17);
            tbObat.setValueAt(SkorResp.getText(),tbObat.getSelectedRow(),18);
            tbObat.setValueAt(txtKreatinin.getText(),tbObat.getSelectedRow(),19);
            tbObat.setValueAt(SkorRenal.getText(),tbObat.getSelectedRow(),20);
            tbObat.setValueAt(cmbWBC.getSelectedItem().toString(),tbObat.getSelectedRow(),21);
            tbObat.setValueAt(cmbPlatelet.getSelectedItem().toString(),tbObat.getSelectedRow(),22);
            tbObat.setValueAt(SkorHemato.getText(),tbObat.getSelectedRow(),23);
            tbObat.setValueAt(TotalSkor.getText(),tbObat.getSelectedRow(),24);
            tbObat.setValueAt(ParameterSkor.getText(),tbObat.getSelectedRow(),25);            
            tbObat.setValueAt(NIP.getText(),tbObat.getSelectedRow(),26);
            tbObat.setValueAt(NamaPetugas.getText(),tbObat.getSelectedRow(),27);
            emptTeks();
        }
    }

    private void hapus() {
        if(Sequel.queryu2tf("delete from catatan_observasi_pelod2_score where no_rawat=? and tanggal=? and jam=?",3,new String[]{
            tbObat.getValueAt(tbObat.getSelectedRow(),0).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),6).toString(),tbObat.getValueAt(tbObat.getSelectedRow(),7).toString()
        })==true){
            tabMode.removeRow(tbObat.getSelectedRow());
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
        }else{
            JOptionPane.showMessageDialog(null,"Gagal menghapus..!!");
        }
    }

    private void simpan() {
        if (Sequel.menyimpantf("catatan_observasi_pelod2_score", "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?", "Data", 22, new String[]{
            TNoRw.getText(),
            Valid.SetTgl(Tanggal.getSelectedItem()+""),
            Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
            cmbAgeGroup.getSelectedItem().toString(),
            cmbGCS.getSelectedItem().toString(),
            cmbPupil.getSelectedItem().toString(),
            SkorNeuro.getText(),
            cmbLaktat.getSelectedItem().toString(),
            txtMAP.getText(),
            SkorKardio.getText(),
            cmbPaO2FiO2.getSelectedItem().toString(),
            cmbPaCO2.getSelectedItem().toString(),
            cmbVentilasi.getSelectedItem().toString(),
            SkorResp.getText(),
            txtKreatinin.getText(),
            SkorRenal.getText(),
            cmbWBC.getSelectedItem().toString(),
            cmbPlatelet.getSelectedItem().toString(),
            SkorHemato.getText(),
            TotalSkor.getText(),
            ParameterSkor.getText(),
            NIP.getText()
        })==true){
            tabMode.addRow(new String[]{
                TNoRw.getText(),
                TNoRM.getText(),
                TPasien.getText(),
                Umur.getText(),
                JK.getText(),
                TglLahir.getText(),
                Valid.SetTgl(Tanggal.getSelectedItem()+""),
                Jam.getSelectedItem()+":"+Menit.getSelectedItem()+":"+Detik.getSelectedItem(),
                cmbAgeGroup.getSelectedItem().toString(),
                cmbGCS.getSelectedItem().toString(),
                cmbPupil.getSelectedItem().toString(),
                SkorNeuro.getText(),
                cmbLaktat.getSelectedItem().toString(),
                txtMAP.getText(),
                SkorKardio.getText(),
                cmbPaO2FiO2.getSelectedItem().toString(),
                cmbPaCO2.getSelectedItem().toString(),
                cmbVentilasi.getSelectedItem().toString(),
                SkorResp.getText(),
                txtKreatinin.getText(),
                SkorRenal.getText(),
                cmbWBC.getSelectedItem().toString(),
                cmbPlatelet.getSelectedItem().toString(),
                SkorHemato.getText(),
                TotalSkor.getText(),
                ParameterSkor.getText(),
                NIP.getText(),
                NamaPetugas.getText(),                
            });
            LCount.setText(""+tabMode.getRowCount());
            emptTeks();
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
