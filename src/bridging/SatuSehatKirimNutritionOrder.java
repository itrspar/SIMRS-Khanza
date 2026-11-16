/*
  By Mas Elkhanza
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

/**
 *
 * @author dosen
 */
public final class SatuSehatKirimNutritionOrder extends javax.swing.JDialog {

    private final DefaultTableModel tabMode, tabMode2, tabMode3;
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private Connection koneksi = koneksiDB.condb();
    private PreparedStatement ps, ps2, ps3;
    private ResultSet rs, rs2, rs3;
    private int i = 0;
    private String link = "", json = "", idpasien = "", idpraktisi = "", iddokter = "";
    private ApiSatuSehat api = new ApiSatuSehat();
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat = new SatuSehatCekNIK();
    private StringBuilder htmlContent;

    /**
     * Creates new form DlgKamar
     *
     * @param parent
     * @param modal
     */
    public SatuSehatKirimNutritionOrder(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10, 2);
        setSize(628, 674);

        tabMode = new DefaultTableModel(null, new String[]{
            "P", "Tanggal Registrasi", "No.Rawat", "No.RM", "Nama Pasien", "No.KTP Pasien", "ID Encounter",
            "Diet", "Instruksi Diet/Gizi", "Petugas/Praktisi", "No.KTP Praktisi", "Tanggal", "ID Diet"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                boolean a = false;
                if (colIndex == 0) {
                    a = true;
                }
                return a;
            }
            Class[] types = new Class[]{
                java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class
            };

            @Override
            public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }
        };
        tbObat.setModel(tabMode);

        //tbKamar.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        //                P  TglReg NoRawat NoRM Nama  KTP  Encounter Diet Instruksi Petugas KTP-P Tanggal IDDiet
        int[] lebarDiet = {20, 110, 105, 70, 150, 110, 215, 170, 250, 150, 120, 110, 220};
        for (i = 0; i < lebarDiet.length; i++) {
            tbObat.getColumnModel().getColumn(i).setPreferredWidth(lebarDiet[i]);
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        tabMode2 = new DefaultTableModel(null, new String[]{
            "P", "No.Rawat", "No.RM", "Nama Pasien", "No.KTP Pasien", "Kode Dokter", "Nama Dokter",
            "No.KTP Dokter", "Kode Poli", "Nama Poli/Unit", "ID Lokasi Unit", "Stts Rawat", "Stts Lanjut",
            "Tanggal Entry", "ID Encounter", "KATEGORI", "KODE", "SYSTEM", "DISPLAY", "NOTE", "ID ALLERGY"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                boolean a = false;
                if (colIndex == 0) {
                    a = true;
                }
                return a;
            }
            Class[] types = new Class[]{
                java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            @Override
            public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }
        };
        tbKamar.setModel(tabMode2);

        //tbKamar.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbKamar.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbKamar.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 21; i++) {
            TableColumn column = tbKamar.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(20);
            } else if (i == 1) {
                column.setPreferredWidth(150);
            } else if (i == 2) {
                column.setPreferredWidth(105);
            } else if (i == 3) {
                column.setPreferredWidth(70);
            } else if (i == 4) {
                column.setPreferredWidth(150);
            } else if (i == 5) {
                column.setPreferredWidth(110);
            } else if (i == 6) {
                column.setPreferredWidth(80);
            } else if (i == 7) {
                column.setPreferredWidth(150);
            } else if (i == 8) {
                column.setPreferredWidth(110);
            } else if (i == 9) {
                column.setPreferredWidth(80);
            } else if (i == 10) {
                column.setPreferredWidth(140);
            } else if (i == 11) {
                column.setPreferredWidth(210);
            } else if (i == 12) {
                column.setPreferredWidth(63);
            } else if (i == 13) {
                column.setPreferredWidth(63);
            } else if (i == 14) {
                column.setPreferredWidth(150);
            } else if (i == 15) {
                column.setPreferredWidth(215);
            } else {
                column.setPreferredWidth(150);
            }
        }
        tbKamar.setDefaultRenderer(Object.class, new WarnaTable());

        tabMode3 = new DefaultTableModel(null, new String[]{
            "P", "Tanggal Registrasi", "No.Rawat", "No.RM", "Nama Pasien", "No.KTP Pasien", "Stts Rawat", "Stts Lanjut",
            "ID Encounter", "Petugas/Dokter/Praktisi", "No.KTP Praktisi", "Tanggal", "Jam",
            "Resep Identifikasi Pasien", "Resep Tepat Obat", "Resep Tepat Dosis", "Resep Tepat Cara Pemberian", "Resep Tepat Waktu Pemberian", "Resep Ada Tidak Duplikasi Obat", "Resep Interaksi Obat", "resep kontra indikasi obat",
            "Obat Tepat Pasien", "Obat Tepat Obat", "Obat Tepat Dosis", "Obat Tepat Cara Pemberian", "Obat Tepat Waktu Pemberian",
            "ID Questinnaire Response"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                boolean a = false;
                if (colIndex == 0) {
                    a = true;
                }
                return a;
            }
            Class[] types = new Class[]{
                java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                java.lang.String.class, java.lang.String.class, java.lang.String.class,};

            @Override
            public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }
        };
        tbObat2.setModel(tabMode3);

        //tbKamar.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbObat2.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbObat2.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 27; i++) {
            TableColumn column = tbObat2.getColumnModel().getColumn(i);
            switch (i) {
                case 0:
                    column.setPreferredWidth(20);
                    break;
                case 1:
                    column.setPreferredWidth(150);
                    break;
                case 2:
                    column.setPreferredWidth(105);
                    break;
                case 3:
                    column.setPreferredWidth(70);
                    break;
                case 4:
                    column.setPreferredWidth(150);
                    break;
                case 5:
                    column.setPreferredWidth(110);
                    break;
                case 6:
                    column.setPreferredWidth(63);
                    break;
                case 7:
                    column.setPreferredWidth(63);
                    break;
                case 8:
                    column.setPreferredWidth(150);
                    break;
                case 9:
                    column.setPreferredWidth(215);
                    break;
                case 10:
                    column.setPreferredWidth(225);
                    break;
                case 11:
                    column.setPreferredWidth(100);
                    break;
                case 12:
                    column.setPreferredWidth(100);
                    break;
                case 26:
                    column.setPreferredWidth(215);
                    break;
                default:
                    column.setPreferredWidth(50);
                    break;
            }
        }
        tbObat2.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));

        if (koneksiDB.CARICEPAT().equals("aktif")) {
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }
            });
        }

        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }

        // Tabel pelacak khusus NutritionOrder — TERPISAH dari satu_sehat_diet
        // (yang dipakai modul "Kirim Diet" untuk resource Composition). Dibuat
        // otomatis supaya id NutritionOrder tidak tertukar dengan id Composition.
        try (java.sql.Statement st = koneksi.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS `satu_sehat_nutritionorder` ("
              + "`no_rawat` varchar(17) NOT NULL,"
              + "`tanggal` datetime NOT NULL,"
              + "`id_nutritionorder` varchar(64) DEFAULT NULL,"
              + "PRIMARY KEY (`no_rawat`,`tanggal`)"
              + ") ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci");
        } catch (Exception e) {
            System.out.println("Notif buat tabel satu_sehat_nutritionorder : " + e);
        }

        // satu_sehat_mapping_diet perlu 2 kolom tambahan:
        //   code_system : http://snomed.info/sct  ATAU  http://terminology.kemkes.go.id/CodeSystem/clinical-term
        //   jenis       : 'type' (kode diet terapeutik) ATAU 'texture' (bentuk makanan)
        // (MariaDB 10.x mendukung ADD COLUMN IF NOT EXISTS)
        try (java.sql.Statement st = koneksi.createStatement()) {
            st.executeUpdate("ALTER TABLE `satu_sehat_mapping_diet` "
              + "ADD COLUMN IF NOT EXISTS `code_system` varchar(100) NOT NULL DEFAULT 'http://snomed.info/sct', "
              + "ADD COLUMN IF NOT EXISTS `jenis` varchar(10) NOT NULL DEFAULT 'type'");
        } catch (Exception e) {
            System.out.println("Notif alter satu_sehat_mapping_diet : " + e);
        }

        // Sisa dari tab Alergi/Quisioner yang sudah dihilangkan.
        cmbStatus.setVisible(false);
        // ChkBelumTerkirim dipakai ulang: filter sembunyikan baris yang sudah terkirim.
        ChkBelumTerkirim.setText("Sembunyikan yang sudah terkirim");
        ChkBelumTerkirim.setVisible(true);

        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"
                + ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                + ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"
                + ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"
                + ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"
                + ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"
                + ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        ppPilihSemua = new javax.swing.JMenuItem();
        ppBersihkan = new javax.swing.JMenuItem();
        LoadHTML = new widget.editorpane();
        jPopupMenu2 = new javax.swing.JPopupMenu();
        ppPilihSemua1 = new javax.swing.JMenuItem();
        ppBersihkan1 = new javax.swing.JMenuItem();
        TabRawat = new javax.swing.JTabbedPane();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        internalFrame2 = new widget.InternalFrame();
        Scroll1 = new widget.ScrollPane();
        tbKamar = new widget.Table();
        internalFrame3 = new widget.InternalFrame();
        Scroll2 = new widget.ScrollPane();
        tbObat2 = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnAll = new widget.Button();
        BtnKirim = new widget.Button();
        BtnUpdate = new widget.Button();
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        jLabel12 = new widget.Label();
        cmbStatus = new widget.ComboBox();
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
        ppPilihSemua.setPreferredSize(new java.awt.Dimension(150, 26));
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
        ppBersihkan.setPreferredSize(new java.awt.Dimension(150, 26));
        ppBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBersihkan);

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

        jPopupMenu2.setName("jPopupMenu2"); // NOI18N

        ppPilihSemua1.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSemua1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppPilihSemua1.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSemua1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppPilihSemua1.setText("Pilih Semua");
        ppPilihSemua1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSemua1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSemua1.setName("ppPilihSemua1"); // NOI18N
        ppPilihSemua1.setPreferredSize(new java.awt.Dimension(150, 26));
        ppPilihSemua1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSemua1ActionPerformed(evt);
            }
        });
        jPopupMenu2.add(ppPilihSemua1);

        ppBersihkan1.setBackground(new java.awt.Color(255, 255, 254));
        ppBersihkan1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppBersihkan1.setForeground(new java.awt.Color(50, 50, 50));
        ppBersihkan1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppBersihkan1.setText("Hilangkan Pilihan");
        ppBersihkan1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBersihkan1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBersihkan1.setName("ppBersihkan1"); // NOI18N
        ppBersihkan1.setPreferredSize(new java.awt.Dimension(150, 26));
        ppBersihkan1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkan1ActionPerformed(evt);
            }
        });
        jPopupMenu2.add(ppBersihkan1);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);

        TabRawat.setBackground(new java.awt.Color(255, 255, 254));
        TabRawat.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(241, 246, 236)));
        TabRawat.setForeground(new java.awt.Color(50, 50, 50));
        TabRawat.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        TabRawat.setName("TabRawat"); // NOI18N
        TabRawat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TabRawatMouseClicked(evt);
            }
        });

        internalFrame1.setBorder(null);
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

        TabRawat.addTab("Pengiriman Nutrition Order Satu Sehat", internalFrame1);

        // Tab "Alergi" & "Quisioner" dihilangkan - form ini fokus NutritionOrder saja.

        getContentPane().add(TabRawat, java.awt.BorderLayout.CENTER);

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

        BtnUpdate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png"))); // NOI18N
        BtnUpdate.setMnemonic('U');
        BtnUpdate.setText("Update");
        BtnUpdate.setToolTipText("Alt+U");
        BtnUpdate.setName("BtnUpdate"); // NOI18N
        BtnUpdate.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnUpdateActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnUpdate);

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
        panelGlass8.add(BtnPrint);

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

        jLabel12.setText("Status Kirim :");
        jLabel12.setName("jLabel12"); // NOI18N
        jLabel12.setPreferredSize(new java.awt.Dimension(120, 23));
        panelGlass8.add(jLabel12);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Terkirim", "Belum Terkirim" }));
        cmbStatus.setName("cmbStatus"); // NOI18N
        cmbStatus.setPreferredSize(new java.awt.Dimension(150, 23));
        panelGlass8.add(cmbStatus);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Tgl.Registrasi :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "02-09-2024" }));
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

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "02-09-2024" }));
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
        ChkBelumTerkirim.setText("Data belum terkirim");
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
        ChkBelumTerkirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ChkBelumTerkirimActionPerformed(evt);
            }
        });
        panelGlass9.add(ChkBelumTerkirim);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(jPanel3, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        } else {
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            htmlContent = new StringBuilder();
            htmlContent.append(
                    "<tr class='isi'>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal Registrasi</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diet</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Instruksi Diet/Gizi</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Petugas/Praktisi</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Praktisi</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal</b></td>"
                    + "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Diet</b></td>"
                    + "</tr>"
            );
            for (i = 0; i < tabMode.getRowCount(); i++) {
                htmlContent.append(
                        "<tr class='isi'>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 1).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 2).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 3).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 4).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 5).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 6).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 7).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 8).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 9).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 10).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 11).toString() + "</td>"
                        + "<td valign='top'>" + tbObat.getValueAt(i, 12).toString() + "</td>"
                        + "</tr>");
            }
            LoadHTML.setText(
                    "<html>"
                    + "<table width='1500px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"
                    + htmlContent.toString()
                    + "</table>"
                    + "</html>"
            );

            File g = new File("file2.css");
            BufferedWriter bg = new BufferedWriter(new FileWriter(g));
            bg.write(
                    ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                    + ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"
                    + ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                    + ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"
                    + ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"
                    + ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"
                    + ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"
                    + ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"
                    + ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
            );
            bg.close();

            File f = new File("DataSatuSehatDiet.html");
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            bw.write(LoadHTML.getText().replaceAll("<head>", "<head>"
                    + "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"
                    + "<table width='1700px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"
                    + "<tr class='isi2'>"
                    + "<td valign='top' align='center'>"
                    + "<font size='4' face='Tahoma'>" + akses.getnamars() + "</font><br>"
                    + akses.getalamatrs() + ", " + akses.getkabupatenrs() + ", " + akses.getpropinsirs() + "<br>"
                    + akses.getkontakrs() + ", E-mail : " + akses.getemailrs() + "<br><br>"
                    + "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT DIET<br><br></font>"
                    + "</td>"
                    + "</tr>"
                    + "</table>")
            );
            bw.close();
            Desktop.getDesktop().browse(f.toURI());
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnPrintActionPerformed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_UP) {
            tbObat.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        tampil();
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnPrint);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKirimActionPerformed
        KirimDiet();
    }//GEN-LAST:event_BtnKirimActionPerformed

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppPilihSemuaActionPerformed
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(true, i, 0);
        }
    }//GEN-LAST:event_ppPilihSemuaActionPerformed

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppBersihkanActionPerformed
        for (i = 0; i < tbObat.getRowCount(); i++) {
            tbObat.setValueAt(false, i, 0);
        }
    }//GEN-LAST:event_ppBersihkanActionPerformed

    private void BtnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnUpdateActionPerformed
        {
            for (i = 0; i < tbObat.getRowCount(); i++) {
                if (tbObat.getValueAt(i, 0).toString().equals("true") && (!tbObat.getValueAt(i, 5).toString().equals("")) && (!tbObat.getValueAt(i, 6).toString().equals("")) && (!tbObat.getValueAt(i, 12).toString().equals(""))) {
                    try {
                        // Sama seperti KirimDiet: lewati lookup Practitioner kalau KTP tidak
                        // valid ("-" / kosong), supaya baris tidak gagal diam-diam.
                        String ktpPraktisiUpd = tbObat.getValueAt(i, 10).toString();
                        idpraktisi = (ktpPraktisiUpd.isEmpty() || ktpPraktisiUpd.equals("-"))
                                ? "" : cekViaSatuSehat.tampilIDParktisi(ktpPraktisiUpd);
                        idpasien = cekViaSatuSehat.tampilIDPasien(tbObat.getValueAt(i, 5).toString());
                        try {
                            headers = new HttpHeaders();
                            headers.setContentType(MediaType.APPLICATION_JSON);
                            headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
                            String noRawat = tbObat.getValueAt(i, 2).toString();
                            String tanggalRaw = tbObat.getValueAt(i, 11).toString();
                            String orderDT = tanggalRaw.replaceAll(" ", "T") + "+07:00";
                            String tanggalKey = tanggalRaw.length() >= 19 ? tanggalRaw.substring(0, 19) : tanggalRaw;
                            String instruksi = tbObat.getValueAt(i, 8).toString();
                            String oralDietBlock = getOralDietBlock(noRawat, tanggalRaw, instruksi);
                            String oralDietJson = oralDietBlock.isEmpty() ? "" : "," + oralDietBlock;
                            String idNutOrder = tbObat.getValueAt(i, 12).toString();
                            json = "{"
                                    + "\"resourceType\":\"NutritionOrder\","
                                    + "\"id\":\"" + idNutOrder + "\","
                                    + "\"status\":\"active\","
                                    + "\"intent\":\"order\","
                                    + "\"patient\":{"
                                        + "\"reference\":\"Patient/" + idpasien + "\","
                                        + "\"display\":\"" + jsonEscape(tbObat.getValueAt(i, 4).toString()) + "\""
                                    + "},"
                                    + "\"encounter\":{"
                                        + "\"reference\":\"Encounter/" + tbObat.getValueAt(i, 6).toString() + "\""
                                    + "},"
                                    + "\"dateTime\":\"" + orderDT + "\""
                                    + oralDietJson
                                    + "}";
                            System.out.println("URL : " + link + "/NutritionOrder/" + idNutOrder);
                            System.out.println("Request JSON : " + json);
                            requestEntity = new HttpEntity(json, headers);
                            json
                                    = api.getRest().exchange(link + "/NutritionOrder/" + idNutOrder, HttpMethod.PUT, requestEntity, String.class
                                    ).getBody();
                            System.out.println("Result JSON : " + json);
                            tbObat.setValueAt(false, i, 0);
                        } catch (Exception e) {
                            if (e instanceof org.springframework.web.client.HttpStatusCodeException) {
                                System.out.println("Notifikasi Bridging : " + e + " => " + ((org.springframework.web.client.HttpStatusCodeException) e).getResponseBodyAsString());
                            } else {
                                System.out.println("Notifikasi Bridging : " + e);
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Notifikasi : " + e);
                    }
                }
            }
        }

    }//GEN-LAST:event_BtnUpdateActionPerformed

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        tampil();
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            TCari.setText("");
            tampil();
        } else {
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void TabRawatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TabRawatMouseClicked
        tampil();
    }//GEN-LAST:event_TabRawatMouseClicked

    private void ChkBelumTerkirimItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_ChkBelumTerkirimItemStateChanged
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        tampil();
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_ChkBelumTerkirimItemStateChanged

    private void ChkBelumTerkirimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ChkBelumTerkirimActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ChkBelumTerkirimActionPerformed

    private void ppPilihSemua1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppPilihSemua1ActionPerformed
        for (i = 0; i < tbObat2.getRowCount(); i++) {
            tbObat2.setValueAt(true, i, 0);
        }
    }//GEN-LAST:event_ppPilihSemua1ActionPerformed

    private void ppBersihkan1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppBersihkan1ActionPerformed
        for (i = 0; i < tbObat2.getRowCount(); i++) {
            tbObat2.setValueAt(false, i, 0);
        }
    }//GEN-LAST:event_ppBersihkan1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimNutritionOrder dialog = new SatuSehatKirimNutritionOrder(new javax.swing.JFrame(), true);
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
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnPrint;
    private widget.Button BtnUpdate;
    private widget.CekBox ChkBelumTerkirim;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ScrollPane Scroll;
    private widget.ScrollPane Scroll1;
    private widget.ScrollPane Scroll2;
    private widget.TextBox TCari;
    private javax.swing.JTabbedPane TabRawat;
    private widget.ComboBox cmbStatus;
    private widget.InternalFrame internalFrame1;
    private widget.InternalFrame internalFrame2;
    private widget.InternalFrame internalFrame3;
    private widget.Label jLabel12;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JPopupMenu jPopupMenu2;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private javax.swing.JMenuItem ppBersihkan;
    private javax.swing.JMenuItem ppBersihkan1;
    private javax.swing.JMenuItem ppPilihSemua;
    private javax.swing.JMenuItem ppPilihSemua1;
    private widget.Table tbKamar;
    private widget.Table tbObat;
    private widget.Table tbObat2;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            // Sumber: detail_beri_diet (group by no_rawat+tanggal).
            // 1 row grid = 1 hari diet per pasien. JSON NutritionOrder dibangun
            // per row dengan oralDiet.type[] + schedule diaggregasi dari detail_beri_diet
            // di helper getOralDietBlock(). instruction diambil dari catatan_adime_gizi (menu Catatan ADIME Gizi).
            String filterCari = TCari.getText().equals("") ? "" :
                    "and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "
                  + "pasien.nm_pasien like ? or pasien.no_ktp like ?) ";
            // Filter tombol "Sembunyikan yang sudah terkirim".
            String filterTerkirim = ChkBelumTerkirim.isSelected() ? "and sno.id_nutritionorder is null " : "";

            String sqlBase =
                    "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"
                  + "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,"
                  // Daftar diet hari itu, sekadar ditampilkan di grid supaya petugas
                  // bisa memastikan isinya sebelum kirim. Yang dikirim ke SatuSehat
                  // tetap diambil ulang dari detail_beri_diet di getOralDietBlock().
                  + "ifnull((select group_concat(distinct concat(d2.nama_diet,' (',dbd3.waktu,')') separator ', ') "
                  + "from detail_beri_diet dbd3 inner join diet d2 on d2.kd_diet=dbd3.kd_diet "
                  + "where dbd3.no_rawat=dbd_dates.no_rawat and dbd3.tanggal=dbd_dates.tanggal),'') as diet,"
                  // Instruksi diet diambil dari menu "Catatan ADIME Gizi"
                  // (catatan_adime_gizi.instruksi). Ahli gizi TIDAK selalu asesmen
                  // ulang tiap hari (kondisi pasien sama), jadi instruksi ADIME
                  // TERAKHIR sebelum/pada tanggal diet dianggap masih berlaku.
                  // Kalau ADIME baru dibuat setelah diet mulai, dipakai yang paling
                  // dekat tanggalnya.
                  + "ifnull((select cag.instruksi from catatan_adime_gizi cag "
                  + "where cag.no_rawat=dbd_dates.no_rawat "
                  + "and ifnull(cag.instruksi,'')<>'' "
                  + "order by (date(cag.tanggal) <= dbd_dates.tanggal) desc, "
                  + "abs(datediff(date(cag.tanggal), dbd_dates.tanggal)) asc, cag.tanggal desc "
                  + "limit 1),'') as instruksi,"
                  + "ifnull(pegawai.nama,ifnull(dokter.nm_dokter,'-')) as nama,"
                  + "ifnull(pegawai.no_ktp,'') as ktppraktisi,"
                  + "concat(dbd_dates.tanggal,' 07:00:00') as tanggal,"
                  // Status terkirim dibaca dari satu_sehat_nutritionorder (BUKAN satu_sehat_diet
                  // yang dipakai modul Kirim Diet/Composition).
                  + "ifnull(sno.id_nutritionorder,'') as satu_sehat_diet "
                  + "from (select distinct no_rawat,tanggal from detail_beri_diet) dbd_dates "
                  + "inner join reg_periksa on reg_periksa.no_rawat=dbd_dates.no_rawat "
                  + "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                  + "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "
                  // DPJP ranap: ambil 1 dokter per pasien (MIN agar deterministik, hindari duplikat row)
                  + "left join (select no_rawat,min(kd_dokter) as kd_dokter from dpjp_ranap group by no_rawat) dpjp "
                  + "on dpjp.no_rawat=reg_periksa.no_rawat "
                  + "left join dokter on dokter.kd_dokter=dpjp.kd_dokter "
                  + "left join pegawai on pegawai.nik=dpjp.kd_dokter "
                  + "left join satu_sehat_nutritionorder sno on sno.no_rawat=dbd_dates.no_rawat "
                  + "and date(sno.tanggal)=dbd_dates.tanggal ";

            // Filter tanggal berbasis tanggal diet (dbd_dates.tanggal), BUKAN tanggal
            // nota_inap/nota_jalan: nota baru terbentuk saat billing/pembayaran
            // (untuk ranap sering jauh sesudah hari diet berlangsung, bahkan belum
            // ada sama sekali selama pasien masih dirawat), sehingga kalau dipakai
            // sebagai basis filter, pasien yang masih dalam masa rawat tidak akan
            // pernah muncul sampai dibilling.
            String sql = sqlBase
                  + "where dbd_dates.tanggal between ? and ? " + filterCari + filterTerkirim
                  + "order by tgl_registrasi,jam_reg,no_rawat,tanggal";
            ps = koneksi.prepareStatement(sql);
            try {
                int p = 1;
                ps.setString(p++, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
                ps.setString(p++, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
                if (!TCari.getText().equals("")) {
                    for (int k = 0; k < 4; k++) ps.setString(p++, "%" + TCari.getText() + "%");
                }
                rs = ps.executeQuery();
                while (rs.next()) {
                    tabMode.addRow(new Object[]{
                        false, rs.getString("tgl_registrasi") + " " + rs.getString("jam_reg"), rs.getString("no_rawat"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien"),
                        rs.getString("no_ktp"), rs.getString("id_encounter"), rs.getString("diet"), rs.getString("instruksi"), rs.getString("nama"), rs.getString("ktppraktisi"),
                        rs.getString("tanggal"), rs.getString("satu_sehat_diet")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        LCount.setText("" + tabMode.getRowCount());
    }

    public void isCek() {
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_diet());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_diet());
    }

    public JTable getTable() {
        return tbObat;
    }

    private void KirimDiet() {
        int dipilih = 0, terkirim = 0, gagal = 0, dilewati = 0;
        StringBuilder pesanGagal = new StringBuilder();
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        for (i = 0; i < tbObat.getRowCount(); i++) {
            boolean dicentang = "true".equalsIgnoreCase(tbObat.getValueAt(i, 0).toString());
            if (!dicentang) {
                continue;
            }
            dipilih++;
            String noKtp = tbObat.getValueAt(i, 5).toString().trim();
            String idEnc = tbObat.getValueAt(i, 6).toString().trim();
            String sudahKirim = tbObat.getValueAt(i, 12).toString().trim();
            if (sudahKirim.length() > 0) {
                dilewati++;
                pesanGagal.append("\n• ").append(tbObat.getValueAt(i, 4)).append(" (").append(tbObat.getValueAt(i, 11)).append(") : sudah pernah terkirim");
                continue;
            }
            if (noKtp.isEmpty() || noKtp.equals("-")) {
                gagal++;
                pesanGagal.append("\n• ").append(tbObat.getValueAt(i, 4)).append(" : No.KTP pasien kosong (mapping IHS gagal)");
                continue;
            }
            if (idEnc.isEmpty()) {
                gagal++;
                pesanGagal.append("\n• ").append(tbObat.getValueAt(i, 4)).append(" : ID Encounter kosong (Encounter ranap belum dikirim)");
                continue;
            }
            {
                try {
                    String ktpPraktisi = tbObat.getValueAt(i, 10).toString();
                    // Skip Practitioner lookup kalau ktp tidak valid (kosong / "-"). orderer optional.
                    idpraktisi = (ktpPraktisi.isEmpty() || ktpPraktisi.equals("-"))
                            ? "" : cekViaSatuSehat.tampilIDParktisi(ktpPraktisi);
                    idpasien = cekViaSatuSehat.tampilIDPasien(tbObat.getValueAt(i, 5).toString());
                    if (idpasien == null || idpasien.trim().isEmpty()) {
                        gagal++;
                        pesanGagal.append("\n• ").append(tbObat.getValueAt(i, 4))
                                .append(" : IHS pasien tidak ketemu (NIK ").append(noKtp).append(" belum ter-mapping SATUSEHAT)");
                        continue;
                    }
                    try {
                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
                        String noRawat = tbObat.getValueAt(i, 2).toString();
                        String tanggalRaw = tbObat.getValueAt(i, 11).toString();
                        String orderDT = tanggalRaw.replaceAll(" ", "T") + "+07:00";
                        String tanggalKey = tanggalRaw.length() >= 19 ? tanggalRaw.substring(0, 19) : tanggalRaw;
                        String instruksi = tbObat.getValueAt(i, 8).toString();
                        String oralDietBlock = getOralDietBlock(noRawat, tanggalRaw, instruksi);
                        String oralDietJson = oralDietBlock.isEmpty() ? "" : "," + oralDietBlock;
                        // Orderer optional — hanya kirim kalau resolve sukses
                        String ordererJson = (idpraktisi == null || idpraktisi.isEmpty()) ? "" :
                                ",\"orderer\":{\"reference\":\"Practitioner/" + idpraktisi
                                + "\",\"display\":\"" + jsonEscape(tbObat.getValueAt(i, 9).toString()) + "\"}";
                        json = "{"
                                + "\"resourceType\":\"NutritionOrder\","
                                + "\"status\":\"active\","
                                + "\"intent\":\"order\","
                                + "\"patient\":{"
                                    + "\"reference\":\"Patient/" + idpasien + "\","
                                    + "\"display\":\"" + jsonEscape(tbObat.getValueAt(i, 4).toString()) + "\""
                                + "},"
                                + "\"encounter\":{"
                                    + "\"reference\":\"Encounter/" + tbObat.getValueAt(i, 6).toString() + "\""
                                + "},"
                                + "\"dateTime\":\"" + orderDT + "\""
                                + ordererJson
                                + oralDietJson
                                + "}";
                        System.out.println("URL : " + link + "/NutritionOrder");
                        System.out.println("Request JSON : " + json);
                        requestEntity = new HttpEntity(json, headers);
                        json
                                = api.getRest().exchange(link + "/NutritionOrder", HttpMethod.POST, requestEntity, String.class
                                ).getBody();
                        System.out.println("Result JSON : " + json);
                        root = mapper.readTree(json);
                        response = root.path("id");
                        if (!response.asText().equals("")) {
                            if (Sequel.menyimpantf2("satu_sehat_nutritionorder", "?,?,?", "NutritionOrder", 3, new String[]{
                                noRawat, tanggalKey, response.asText()
                            }) == true) {
                                tbObat.setValueAt(response.asText(), i, 12);
                                tbObat.setValueAt(false, i, 0);
                            }
                            terkirim++;
                        } else {
                            gagal++;
                            pesanGagal.append("\n• ").append(tbObat.getValueAt(i, 4)).append(" : respons SATUSEHAT tanpa id -> ").append(json);
                        }
                    } catch (Exception e) {
                        gagal++;
                        String detail = (e instanceof org.springframework.web.client.HttpStatusCodeException)
                                ? ((org.springframework.web.client.HttpStatusCodeException) e).getResponseBodyAsString()
                                : e.toString();
                        System.out.println("Notifikasi Bridging : " + e + " => " + detail);
                        pesanGagal.append("\n• ").append(tbObat.getValueAt(i, 4)).append(" : ").append(detail);
                    }
                } catch (Exception e) {
                    gagal++;
                    System.out.println("Notifikasi : " + e);
                    pesanGagal.append("\n• ").append(tbObat.getValueAt(i, 4)).append(" : ").append(e);
                }
            }
        }
        this.setCursor(Cursor.getDefaultCursor());

        if (dipilih == 0) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada baris yang dicentang.\nCentang kolom pertama pada baris yang mau dikirim, "
                    + "atau klik kanan pada tabel lalu \"Pilih Semua\".",
                    "Kirim Nutrition Order", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ringkasan = "Terkirim : " + terkirim + " dari " + dipilih + " baris"
                + (dilewati > 0 ? "\nDilewati : " + dilewati + " (sudah pernah terkirim)" : "")
                + (gagal > 0 ? "\nGagal    : " + gagal : "");
        if (gagal > 0 || dilewati > 0) {
            ringkasan += "\n\nDetail:" + pesanGagal.toString();
        }
        JOptionPane.showMessageDialog(this, ringkasan, "Kirim Nutrition Order",
                gagal > 0 ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    /** Bangun JSON fragment lengkap untuk NutritionOrder.oralDiet.
     *  Sumber: detail_beri_diet (group by no_rawat + tanggal hari itu)
     *          JOIN satu_sehat_mapping_diet (untuk SNOMED) JOIN jam_diet_pasien (untuk timeOfDay).
     *  Hasil contoh:
     *    "\"oralDiet\":{\"type\":[{...},{...}],\"schedule\":{\"repeat\":{\"timeOfDay\":[\"07:00\",...]}},\"instruction\":\"...\"}"
     *  Kalau detail_beri_diet kosong untuk tanggal itu: return oralDiet hanya berisi instruction
     *  (kalau ada). Kalau dua-duanya kosong: return "" (oralDiet block di-skip total). */
    private String getOralDietBlock(String noRawat, String tanggalDate, String instruksi) {
        if (noRawat == null || noRawat.isEmpty() || tanggalDate == null || tanggalDate.length() < 10) {
            return buildOralDietInstructionOnly(instruksi);
        }
        String dateOnly = tanggalDate.substring(0, 10);

        // instruction: ambil ulang (fresh) dari catatan_adime_gizi supaya tetap
        // cocok dgn tanggal data nutrisi walau grid belum di-refresh. Kalau ada
        // >1 catatan ADIME di tanggal itu, pakai yang paling baru. Fallback ke
        // nilai dari grid kalau query gagal.
        String instr = fetchInstruksiAdime(noRawat, dateOnly);
        if (instr != null && !instr.isEmpty()) {
            instruksi = instr;
        }
        StringBuilder typesJson = new StringBuilder();
        StringBuilder textureJson = new StringBuilder();
        StringBuilder timesJson = new StringBuilder();
        java.util.Set<String> seenDiet = new java.util.HashSet<>();
        java.util.Set<String> seenTime = new java.util.HashSet<>();

        try (java.sql.PreparedStatement ps2 = koneksi.prepareStatement(
                "SELECT DISTINCT dbd.kd_diet, dbd.waktu, "
              + "ifnull(m.snomed_code,'') as snomed_code, ifnull(m.snomed_display,'') as snomed_display, "
              + "ifnull(m.code_system,'http://snomed.info/sct') as code_system, "
              + "ifnull(m.jenis,'type') as jenis, "
              + "d.nama_diet, ifnull(jdp.jam,'') as jam "
              + "FROM detail_beri_diet dbd "
              + "INNER JOIN diet d ON d.kd_diet = dbd.kd_diet "
              + "LEFT JOIN satu_sehat_mapping_diet m ON m.kd_diet = dbd.kd_diet "
              + "LEFT JOIN jam_diet_pasien jdp ON jdp.waktu = dbd.waktu "
              + "WHERE dbd.no_rawat = ? AND dbd.tanggal = ? "
              + "ORDER BY jdp.jam")) {
            ps2.setString(1, noRawat);
            ps2.setString(2, dateOnly);
            try (java.sql.ResultSet rs2 = ps2.executeQuery()) {
                while (rs2.next()) {
                    String kdDiet = rs2.getString("kd_diet");
                    String snCode = rs2.getString("snomed_code");
                    String snDisp = rs2.getString("snomed_display");
                    String sys    = rs2.getString("code_system");
                    String jenis  = rs2.getString("jenis");
                    String nama   = rs2.getString("nama_diet");
                    String jam    = rs2.getString("jam");
                    // dedupe by kd_diet, hanya kalau ada mapping. "texture" -> oralDiet.texture.modifier,
                    // selain itu -> oralDiet.type (kode diet terapeutik).
                    if (!snCode.isEmpty() && seenDiet.add(kdDiet)) {
                        String codingCC = "{\"coding\":[{\"system\":\"" + jsonEscape(sys) + "\","
                                + "\"code\":\"" + jsonEscape(snCode) + "\","
                                + "\"display\":\"" + jsonEscape(snDisp) + "\"}],"
                                + "\"text\":\"" + jsonEscape(nama) + "\"}";
                        if ("texture".equalsIgnoreCase(jenis)) {
                            if (textureJson.length() > 0) textureJson.append(",");
                            textureJson.append("{\"modifier\":").append(codingCC).append("}");
                        } else {
                            if (typesJson.length() > 0) typesJson.append(",");
                            typesJson.append(codingCC);
                        }
                    }
                    // timeOfDay: FHIR R4 time type WAJIB format HH:mm:ss (bukan HH:mm).
                    // jam_diet_pasien.jam di DB biasanya char(5) = "HH:mm" → padding ":00".
                    if (!jam.isEmpty()) {
                        String jamHHmmss = (jam.length() == 5) ? jam + ":00"
                                         : (jam.length() == 4 ? "0" + jam + ":00" : jam);
                        if (seenTime.add(jamHHmmss)) {
                            if (timesJson.length() > 0) timesJson.append(",");
                            timesJson.append("\"").append(jsonEscape(jamHHmmss)).append("\"");
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif getOralDietBlock: " + e);
        }

        boolean hasType = typesJson.length() > 0;
        boolean hasTexture = textureJson.length() > 0;
        boolean hasTime = timesJson.length() > 0;
        boolean hasInstr = instruksi != null && !instruksi.isEmpty();
        if (!hasType && !hasTexture && !hasTime && !hasInstr) return "";

        StringBuilder out = new StringBuilder("\"oralDiet\":{");
        boolean first = true;
        if (hasType) {
            out.append("\"type\":[").append(typesJson).append("]");
            first = false;
        }
        if (hasTexture) {
            if (!first) out.append(",");
            out.append("\"texture\":[").append(textureJson).append("]");
            first = false;
        }
        if (hasTime) {
            if (!first) out.append(",");
            // NOTE: FHIR R4 NutritionOrder.oralDiet.schedule cardinality 0..* → wajib array
            out.append("\"schedule\":[{\"repeat\":{\"timeOfDay\":[").append(timesJson).append("]}}]");
            first = false;
        }
        if (hasInstr) {
            if (!first) out.append(",");
            out.append("\"instruction\":\"").append(jsonEscape(instruksi)).append("\"");
        }
        out.append("}");
        return out.toString();
    }

    /** Ambil kolom instruksi dari catatan_adime_gizi (menu Catatan ADIME Gizi)
     *  untuk pasien pada tanggal diet tertentu. Ahli gizi tidak selalu asesmen
     *  ulang tiap hari, jadi instruksi ADIME TERAKHIR sebelum/pada tanggal diet
     *  dianggap masih berlaku; kalau ADIME baru dibuat setelah diet mulai,
     *  dipakai yang paling dekat tanggalnya. Return "" kalau tidak ada. */
    private String fetchInstruksiAdime(String noRawat, String dateOnly) {
        try (java.sql.PreparedStatement psA = koneksi.prepareStatement(
                "SELECT instruksi FROM catatan_adime_gizi "
              + "WHERE no_rawat = ? AND IFNULL(instruksi,'') <> '' "
              + "ORDER BY (DATE(tanggal) <= ?) DESC, "
              + "ABS(DATEDIFF(DATE(tanggal), ?)) ASC, tanggal DESC "
              + "LIMIT 1")) {
            psA.setString(1, noRawat);
            psA.setString(2, dateOnly);
            psA.setString(3, dateOnly);
            try (java.sql.ResultSet rsA = psA.executeQuery()) {
                if (rsA.next()) {
                    String v = rsA.getString(1);
                    return v == null ? "" : v.trim();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif fetchInstruksiAdime: " + e);
        }
        return "";
    }

    /** Fallback: oralDiet block dengan instruction saja (no type, no schedule). */
    private String buildOralDietInstructionOnly(String instruksi) {
        if (instruksi == null || instruksi.isEmpty()) return "";
        return "\"oralDiet\":{\"instruction\":\"" + jsonEscape(instruksi) + "\"}";
    }

    /** Escape JSON string value: " \ \b \f \n \r \t + non-printable.
     *  Fix Rule 20006 Invalid JSON kalau data DB ada TAB/newline. */
    private static String jsonEscape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int idx = 0; idx < s.length(); idx++) {
            char c = s.charAt(idx);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }
}
