/*
  Registrasi Pasien BAYI BARU LAHIR ke SATUSEHAT MPI (POST Patient memakai NIK ibu).

  Bayi belum punya NIK sendiri, jadi didaftarkan dengan identifier system "nik-ibu" berisi NIK
  ibunya untuk mendapatkan IHS number MILIK BAYI SENDIRI (bukan menumpang IHS ibu). IHS hasil
  pendaftaran disimpan di satu_sehat_bayi_baru_lahir (key no_rawat) dan dipakai otomatis oleh
  SatuSehatCekNIK.ihsPasienAtauBayi() saat mengirim Encounter untuk kunjungan bayi tersebut.

  Sumber data: penilaian_bayi_baru_lahir (link ke ibu lewat no_rkm_medis_ibu) + pasien (identitas
  bayi & NIK ibu). Alamat memakai kode wilayah RS dari konfigurasi, karena bayi baru lahir belum
  punya alamat administratif sendiri.
 */
package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.akses;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.Cursor;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public final class SatuSehatKirimBayiBaruLahir extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i=0;
    private String link="",json="";
    private ApiSatuSehat api=new ApiSatuSehat();
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private JsonNode root;
    private JsonNode response;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    // Indeks kolom tabel:
    // 0=P, 1=No.Rawat, 2=No.RM Bayi, 3=Nama Bayi, 4=JK, 5=Tgl Lahir, 6=NIK Ibu, 7=Nama Ibu,
    // 8=BB(g), 9=PB(cm), 10=LK(cm), 11=APGAR(1/5/10), 12=IHS Bayi, 13=Sumber Data Ibu,
    // 14=Tempat Lahir, 15=Urutan Lahir (nilai multipleBirthInteger: 0=tunggal, 1/2/dst=kembar)
    public SatuSehatKirimBayiBaruLahir(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocation(10,2);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","No.Rawat","No.RM Bayi","Nama Bayi","JK","Tgl Lahir","NIK Ibu","Nama Ibu",
                "BB (g)","PB (cm)","LK (cm)","APGAR 1/5/10","IHS Bayi","Sumber Data Ibu",
                "Tempat Lahir","Urutan Lahir"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                return colIndex==0;
              }
              Class[] types = new Class[]{
                 java.lang.Boolean.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class, java.lang.String.class
              };
              @Override public Class getColumnClass(int columnIndex){
                return types[columnIndex];
              }
        };
        tbObat.setModel(tabMode);
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] lebar={20,105,80,150,30,90,120,150,55,55,55,90,200,130,130,80};
        for(i=0;i<lebar.length;i++){
            tbObat.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());

        TCari.setDocument(new batasInput((byte)100).getKata(TCari));
        CmbStatus.addActionListener(e -> runBackground(() -> tampil()));

        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jPopupMenu1 = new javax.swing.JPopupMenu();
        ppPilihSemua = new javax.swing.JMenuItem();
        ppBersihkan = new javax.swing.JMenuItem();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnAll = new widget.Button();
        BtnKirim = new widget.Button();
        BtnLihatJson = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel16 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel18 = new widget.Label();
        CmbStatus = new widget.ComboBox();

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
                for(i=0;i<tbObat.getRowCount();i++){
                    tbObat.setValueAt(true,i,0);
                }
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
                for(i=0;i<tbObat.getRowCount();i++){
                    tbObat.setValueAt(false,i,0);
                }
            }
        });
        jPopupMenu1.add(ppBersihkan);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Registrasi Bayi Baru Lahir (Patient) Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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
                TCari.setText("");
                runBackground(() -> tampil());
            }
        });
        panelGlass8.add(BtnAll);

        BtnKirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/34.png"))); // NOI18N
        BtnKirim.setMnemonic('K');
        BtnKirim.setText("Daftar IHS");
        BtnKirim.setToolTipText("Alt+K");
        BtnKirim.setName("BtnKirim"); // NOI18N
        BtnKirim.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnKirim);

        BtnLihatJson.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnLihatJson.setMnemonic('J');
        BtnLihatJson.setText("Lihat JSON");
        BtnLihatJson.setToolTipText("Pratinjau payload yang akan dikirim, tanpa mengirim (Alt+J)");
        BtnLihatJson.setName("BtnLihatJson"); // NOI18N
        BtnLihatJson.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnLihatJson.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnLihatJsonActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnLihatJson);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                dispose();
            }
        });
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel15.setText("Tgl.Penilaian :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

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
        TCari.setPreferredSize(new java.awt.Dimension(190, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if(evt.getKeyCode()==java.awt.event.KeyEvent.VK_ENTER){
                    runBackground(() -> tampil());
                }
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
                runBackground(() -> tampil());
            }
        });
        panelGlass9.add(BtnCari);

        jLabel18.setText("Status :");
        jLabel18.setName("jLabel18"); // NOI18N
        jLabel18.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(jLabel18);

        CmbStatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Belum daftar", "Sudah daftar" }));
        CmbStatus.setName("CmbStatus"); // NOI18N
        CmbStatus.setPreferredSize(new java.awt.Dimension(110, 23));
        panelGlass9.add(CmbStatus);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }

    /**
     * Rakit resource Patient untuk bayi baru lahir.
     *
     * Bedanya dengan pendaftaran pasien biasa (SatuSehatCekNIK.bodyPatient): identifier memakai
     * system "nik-ibu" berisi NIK IBU — inilah cara resmi SATUSEHAT menerbitkan IHS untuk bayi
     * yang belum punya NIK sendiri. Alamat memakai kode wilayah RS dari konfigurasi karena bayi
     * baru lahir belum punya alamat administratif sendiri di Dukcapil.
     */
    private String buildPatientJson(int row) {
        String nikIbu = tbObat.getValueAt(row,6).toString().trim();
        String jk = tbObat.getValueAt(row,4).toString().equalsIgnoreCase("P") ? "female" : "male";
        String tglLahir = tbObat.getValueAt(row,5).toString().trim();
        String tmpLahir = tbObat.getValueAt(row,14).toString().trim();

        // Nama bayi dikirim APA ADANYA dari rekam medis, bukan dirakit ulang jadi
        // "By Ny <nama ibu>". Dokumentasi SATUSEHAT membolehkan dua-duanya ("Nama lengkap
        // diberikan oleh keluarga" atau "Penamaan generik dari fasyankes, contoh Bayi Ny. [Nama
        // ibu]"), dan nama di SIMRS sudah mengikuti pola generik itu SEKALIGUS membawa pembeda
        // kembar ("BAYI NY. HARTATI BUTAR BUTAR 1" / "... 2"). Merakit ulang dari nama ibu justru
        // MEMBUANG pembeda itu dan membuat kedua kembar terkirim dengan nama identik.
        String nmBayi = tbObat.getValueAt(row,3).toString().trim();
        if (nmBayi.equals("")) {
            // Jaring pengaman: kalau nama bayi belum terisi, pakai pola generik dari nama ibu.
            // bersihkanGelar() dipakai karena Khanza menaruh sapaan di BELAKANG dipisah koma
            // ("FATIMATUZ ZAHRO,NY"), sehingga regex prefiks biasa tidak mengenalinya.
            nmBayi = "Bayi Ny. " + SatuSehatCekNIK.bersihkanGelar(tbObat.getValueAt(row,7).toString());
        }

        // 0 = tunggal, 1/2/dst = urutan pada kelahiran kembar (aturan SATUSEHAT). Sudah dihitung
        // saat tampil(); di sini tinggal dipakai.
        String urutanLahir = tbObat.getValueAt(row,15).toString().trim();
        if (!urutanLahir.matches("\\d+")) {
            urutanLahir = "0";
        }

        StringBuilder sb=new StringBuilder();
        sb.append("{\"resourceType\":\"Patient\",");
        sb.append("\"meta\":{\"profile\":[\"https://fhir.kemkes.go.id/r4/StructureDefinition/Patient\"]},");
        sb.append("\"identifier\":[{\"use\":\"official\",\"system\":\"https://fhir.kemkes.go.id/id/nik-ibu\",\"value\":\"").append(esc(nikIbu)).append("\"}],");
        sb.append("\"name\":[{\"use\":\"official\",\"text\":\"").append(esc(nmBayi)).append("\"}],");
        sb.append("\"gender\":\"").append(jk).append("\",");
        sb.append("\"birthDate\":\"").append(esc(tglLahir)).append("\",");
        // birthPlace SENGAJA TIDAK dikirim. Di FHIR R4 baku, birthPlace bukan field biasa pada
        // Patient melainkan sebuah extension (patient-birthPlace dengan valueAddress), sedangkan
        // contoh pada dokumentasi SATUSEHAT menampilkannya sebagai string polos — dua bentuk yang
        // tidak mungkin dua-duanya benar, dan belum bisa dipastikan mana yang diterima server.
        // Payload versi RS lain yang sudah jalan di production juga tidak mengirimnya. Menambah
        // field yang formatnya belum pasti berisiko membuat SELURUH pendaftaran ditolak, jadi
        // ditahan dulu sampai bisa diuji ke sandbox. Nilainya tetap ditampilkan di kolom tabel
        // sebagai informasi untuk petugas.
        sb.append("\"multipleBirthInteger\":").append(urutanLahir).append(",");
        sb.append("\"address\":[{\"use\":\"home\",\"line\":[\"-\"],\"city\":\"").append(esc(koneksiDB.KABUPATENSATUSEHAT())).append("\",")
          .append("\"postalCode\":\"").append(esc(koneksiDB.KODEPOSSATUSEHAT())).append("\",\"country\":\"ID\",")
          .append("\"extension\":[{\"url\":\"https://fhir.kemkes.go.id/r4/StructureDefinition/administrativeCode\",\"extension\":[")
          .append("{\"url\":\"province\",\"valueCode\":\"").append(esc(koneksiDB.PROPINSISATUSEHAT())).append("\"},")
          .append("{\"url\":\"city\",\"valueCode\":\"").append(esc(koneksiDB.KABUPATENSATUSEHAT())).append("\"},")
          .append("{\"url\":\"district\",\"valueCode\":\"").append(esc(koneksiDB.KECAMATANSATUSEHAT())).append("\"},")
          .append("{\"url\":\"village\",\"valueCode\":\"").append(esc(koneksiDB.KELURAHANSATUSEHAT())).append("\"}")
          .append("]}]}]}");
        return sb.toString();
    }

    /** Escape minimal untuk nilai yang ditaruh di dalam string JSON yang dirakit manual. */
    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", " ").replace("\n", " ").replace("\t", " ");
    }

    /** Umur bayi dalam hari dari kolom tanggal lahir tabel (format yyyy-MM-dd). */
    private long umurHari(String tglLahir) {
        try {
            java.time.LocalDate lahir = java.time.LocalDate.parse(tglLahir.trim().substring(0, 10));
            return java.time.temporal.ChronoUnit.DAYS.between(lahir, java.time.LocalDate.now());
        } catch (Exception e) {
            return 0; // tidak bisa dibaca -> jangan halangi, biarkan server yang menilai
        }
    }

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {
        // Baris yang ibunya DISIMPULKAN dari NIK pendaftaran (bukan dipilih petugas di form
        // Penilaian) dikonfirmasi ulang satu per satu di depan. Pengaman di query sudah menyaring
        // ketat, tapi keputusan akhir "ini memang ibunya" tetap harus di tangan orang yang
        // mengenal datanya — Patient yang terlanjur terbit tidak bisa dihapus dari sisi RS.
        StringBuilder perluKonfirmasi = new StringBuilder();
        int jmlPerluKonfirmasi = 0;
        for(int b=0;b<tbObat.getRowCount();b++){
            if(tbObat.getValueAt(b,0).toString().equals("true")
               && tbObat.getValueAt(b,12).toString().equals("")
               && SUMBER_NIK_PENDAFTARAN.equals(tbObat.getValueAt(b,13))){
                jmlPerluKonfirmasi++;
                perluKonfirmasi.append("\n- ").append(tbObat.getValueAt(b,3))
                        .append("  (lahir ").append(tbObat.getValueAt(b,5)).append(")")
                        .append("\n    ibu : ").append(tbObat.getValueAt(b,7))
                        .append("  NIK ").append(tbObat.getValueAt(b,6));
            }
        }
        if(jmlPerluKonfirmasi > 0){
            javax.swing.JTextArea areaKonfirm = new javax.swing.JTextArea(
                    jmlPerluKonfirmasi+" bayi berikut ibunya TIDAK dipilih lewat form Penilaian Bayi\n"+
                    "Baru Lahir, melainkan disimpulkan dari NIK yang diisi petugas\n"+
                    "pendaftaran pada data bayi.\n\n"+
                    "Mohon pastikan pasangan bayi-ibu di bawah ini memang benar. IHS\n"+
                    "yang terlanjur terbit di SATUSEHAT tidak dapat dihapus dari sini.\n"+
                    perluKonfirmasi+"\n\nLanjutkan pendaftaran?");
            areaKonfirm.setEditable(false);
            areaKonfirm.setRows(16);
            areaKonfirm.setColumns(58);
            int jawab = JOptionPane.showConfirmDialog(this, new javax.swing.JScrollPane(areaKonfirm),
                    "Konfirmasi Bayi dengan Ibu Hasil Kesimpulan",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if(jawab != JOptionPane.YES_OPTION){
                return;
            }
        }

        int lewatUmur = 0, berhasil = 0;
        StringBuilder gagal = new StringBuilder();
        for(i=0;i<tbObat.getRowCount();i++){
            // Syarat: baris dicentang, NIK ibu ada & 16 digit, dan bayi belum punya IHS.
            if(tbObat.getValueAt(i,0).toString().equals("true")
               && tbObat.getValueAt(i,6).toString().trim().matches("\\d{16}")
               && tbObat.getValueAt(i,12).toString().equals("")){

                // Rule 10397: MPI menolak pendaftaran bayi via NIK ibu bila selisih birthDate
                // lebih dari 60 hari. Disaring di sini supaya tidak menembak API dengan data
                // yang sudah pasti ditolak.
                long umur = umurHari(tbObat.getValueAt(i,5).toString());
                if(umur > 60){
                    System.out.println("Lewati "+tbObat.getValueAt(i,3)+" : umur "+umur
                            +" hari (>60), tidak memenuhi Rule 10397 pendaftaran bayi baru lahir");
                    lewatUmur++;
                    continue;
                }

                try{
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
                    json = buildPatientJson(i);
                    System.out.println("URL : "+link+"/Patient");
                    System.out.println("Request JSON : "+json);
                    requestEntity = new HttpEntity(json,headers);
                    json=api.getRest().exchange(link+"/Patient", HttpMethod.POST, requestEntity, String.class).getBody();
                    System.out.println("Result JSON : "+json);
                    root = mapper.readTree(json);
                    response = root.path("id");
                    if(!response.asText().equals("")){
                        boolean tersimpan = Sequel.queryu2tf(
                            "replace into satu_sehat_bayi_baru_lahir (no_rawat,ihs_bayi,tgl_kirim) values (?,?,now())",
                            2, new String[]{ tbObat.getValueAt(i,1).toString(), response.asText() });
                        tbObat.setValueAt(response.asText(),i,12);
                        tbObat.setValueAt(false,i,0);
                        berhasil++;
                        if(!tersimpan){
                            // IHS sudah terbit di SATUSEHAT tapi gagal dicatat lokal — harus
                            // terlihat, karena tanpa catatan itu Encounter bayi tidak akan
                            // menemukan IHS-nya dan pendaftaran ulang bisa membuat data ganda.
                            System.out.println("PENTING: IHS bayi "+response.asText()+" sudah terbit untuk No.Rawat "
                                    +tbObat.getValueAt(i,1)+" tetapi GAGAL disimpan lokal.");
                            gagal.append("\n- ").append(tbObat.getValueAt(i,1))
                                 .append(" : IHS ").append(response.asText())
                                 .append(" terbit tapi gagal disimpan lokal, catat manual.");
                        }
                    }else{
                        gagal.append("\n- ").append(tbObat.getValueAt(i,3))
                             .append(" : SATUSEHAT tidak mengembalikan IHS.");
                    }
                }catch(org.springframework.web.client.HttpStatusCodeException e){
                    System.out.println("Notifikasi Bridging : "+e+" => "+e.getResponseBodyAsString());
                    // pesanPenolakan(), BUKAN rincianPenolakan(): yang pertama menerjemahkan
                    // penolakan yang sudah dikenali ("nik-ibu is not female", "Citizen Not Exists",
                    // dst) jadi keterangan berbahasa Indonesia yang bisa ditindaklanjuti petugas,
                    // dan baru menampilkan keterangan mentah server bila polanya belum dikenali.
                    gagal.append("\n- ").append(tbObat.getValueAt(i,3)).append(" :\n  ")
                         .append(SatuSehatCekNIK.pesanPenolakan(e.getResponseBodyAsString(),
                                 e.getStatusCode().value()).replace("\n", "\n  "));
                }catch(Exception e){
                    System.out.println("Notifikasi Bridging : "+e);
                    gagal.append("\n- ").append(tbObat.getValueAt(i,3)).append(" : ")
                         .append(SatuSehatCekNIK.ringkasError(e));
                }
            }
        }

        StringBuilder pesan = new StringBuilder();
        pesan.append("Pendaftaran IHS bayi baru lahir selesai.\n\nBerhasil : ").append(berhasil).append(" bayi.");
        if (lewatUmur > 0) {
            pesan.append("\n\n").append(lewatUmur).append(" bayi dilewati karena umurnya lebih dari 60 hari.\n")
                 .append("SATUSEHAT MPI menolak pendaftaran lewat NIK ibu bila selisih tanggal\n")
                 .append("lahir lebih dari 60 hari (Rule 10397). Bayi selewat masa itu harus\n")
                 .append("didaftarkan memakai NIK bayi sendiri setelah akta/KK terbit.");
        }
        if (gagal.length() > 0) {
            pesan.append("\n\nYang gagal :").append(gagal);
        }
        final String isiPesan = pesan.toString();
        SwingUtilities.invokeLater(() -> {
            javax.swing.JTextArea area = new javax.swing.JTextArea(isiPesan);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setRows(14);
            area.setColumns(60);
            JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area),
                    "Hasil Pendaftaran IHS Bayi Baru Lahir", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    /**
     * Pratinjau payload tanpa mengirim apa pun — TIDAK ada panggilan ke SATUSEHAT sama sekali.
     *
     * Dipakai untuk memeriksa isi kiriman (terutama multipleBirthInteger dan nama bayi pada kasus
     * kembar) sebelum benar-benar didaftarkan, karena Patient yang terlanjur terbit di registri
     * nasional tidak bisa dihapus dari sisi RS.
     */
    private void BtnLihatJsonActionPerformed(java.awt.event.ActionEvent evt) {
        int row = tbObat.getSelectedRow();
        if(row < 0){
            JOptionPane.showMessageDialog(this,
                    "Pilih dulu satu baris bayi di tabel untuk dilihat payload-nya.",
                    "Pratinjau JSON", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String urutan = tbObat.getValueAt(row,15).toString().trim();
        String penjelasanUrutan = urutan.equals("0")
                ? "0  (bayi tunggal)"
                : urutan + "  (bayi kembar, urutan lahir ke-" + urutan + ")";

        String keterangan =
                "PRATINJAU — tidak ada data yang dikirim ke SATUSEHAT.\n\n"+
                "Bayi            : "+tbObat.getValueAt(row,3)+"\n"+
                "No.Rawat        : "+tbObat.getValueAt(row,1)+"\n"+
                "Ibu             : "+tbObat.getValueAt(row,7)+"  (NIK "+tbObat.getValueAt(row,6)+")\n"+
                "Sumber data ibu : "+tbObat.getValueAt(row,13)+"\n"+
                "multipleBirth   : "+penjelasanUrutan+"\n"+
                "----------------------------------------------------------\n\n";

        String isi;
        try {
            isi = keterangan + rapikanJson(buildPatientJson(row));
        } catch (Exception e) {
            isi = keterangan + "Gagal menyusun payload : " + SatuSehatCekNIK.ringkasError(e);
        }

        javax.swing.JTextArea area = new javax.swing.JTextArea(isi);
        area.setEditable(false);
        area.setFont(new java.awt.Font("Monospaced", 0, 11));
        area.setRows(24);
        area.setColumns(72);
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new javax.swing.JScrollPane(area),
                "Pratinjau JSON Patient — Bayi Baru Lahir", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Cetak-cantik JSON supaya mudah dibaca petugas; kalau gagal, tampilkan apa adanya. */
    private String rapikanJson(String json) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(mapper.readTree(json));
        } catch (Exception e) {
            return json;
        }
    }

    private void formWindowOpened(java.awt.event.WindowEvent evt) {
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override public void insertUpdate(DocumentEvent e){ if(TCari.getText().length()>2){ runBackground(() -> tampil()); } }
                @Override public void removeUpdate(DocumentEvent e){ if(TCari.getText().length()>2){ runBackground(() -> tampil()); } }
                @Override public void changedUpdate(DocumentEvent e){ if(TCari.getText().length()>2){ runBackground(() -> tampil()); } }
            });
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimBayiBaruLahir dialog = new SatuSehatKirimBayiBaruLahir(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosing(java.awt.event.WindowEvent e) { System.exit(0); }
            });
            dialog.setVisible(true);
        });
    }

    private widget.Button BtnAll;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnLihatJson;
    private widget.ComboBox CmbStatus;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel18;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private javax.swing.JMenuItem ppBersihkan;
    private javax.swing.JMenuItem ppPilihSemua;
    private widget.Table tbObat;

    /** Nilai kolom "Sumber Data Ibu" untuk baris yang ibunya DISIMPULKAN dari NIK pendaftaran. */
    static final String SUMBER_NIK_PENDAFTARAN = "NIK Pendaftaran";

    /**
     * Daftar bayi yang bisa didaftarkan, dari DUA sumber:
     *
     * A. "Form Penilaian" — bayi yang form Penilaian Bayi Baru Lahir-nya sudah diisi dan ibunya
     *    DIPILIH EKSPLISIT oleh petugas lewat no_rkm_medis_ibu. Ini sumber yang paling bisa
     *    dipercaya: ada manusia yang sengaja menunjuk record ibunya.
     *
     * B. "NIK Pendaftaran" — bayi yang formnya BELUM diisi, ibunya DISIMPULKAN dari jejak yang
     *    ditinggalkan DlgIKBBayi (menu pendaftaran bayi lahir di RS). Di sana petugas mengetik
     *    No.RM ibu, lalu cariDataIbu() menyalin no_ktp, nm_pasien, agama, no_tlp, dan kode wilayah
     *    ibu ke record pasien bayi — tetapi No.RM ibunya SENDIRI tidak ikut disimpan, sehingga
     *    tautannya harus disusun ulang dari salinan data itu. Karena ini kesimpulan (bukan
     *    pilihan sadar petugas saat itu juga), dipasang pengaman berlapis — sekali Patient terbit
     *    di registri nasional, RS tidak bisa menghapusnya:
     *      1. Ada record di pasien_bayi  — bukti pasien ini memang bayi yang LAHIR DI RS INI
     *                                      (diisi lewat DlgIKBBayi), bukan pasien biasa.
     *      2. nm_ibu bayi PERSIS sama dengan nm_pasien calon ibu — bukti perempuan itu memang
     *         ibunya, bukan sekadar pemilik NIK yang sama. Inilah yang menolak skenario NIK milik
     *         nenek/bibi pengantar yang kebetulan juga terdaftar sebagai pasien.
     *      3. Umur bayi <= 60 hari  — batas Rule 10397, sekaligus memastikan ini bayi baru lahir.
     *      4. no_ktp bayi 16 digit  — bayi lewat jalur lama DlgIKBBayi diisi "-" dan memang tidak
     *         bisa didaftarkan lewat sini; harus lewat form Penilaian (sumber A).
     *      5. Calon ibu (jk='P', lahir >10 tahun lalu, nama cocok) harus TEPAT SATU. Syarat umur
     *         >10 tahun juga mencegah bayi kembar dikira ibunya sendiri.
     *      6. Hanya kunjungan PERTAMA bayi (min no_rawat) yang ditampilkan, dan bayi yang sudah
     *         punya IHS dari kunjungan lain dikecualikan. Tanpa ini, bayi yang 3x berobat dalam
     *         60 hari bisa terdaftar 3x dengan 3 IHS berbeda.
     *      7. Baris sumber B masih harus dikonfirmasi petugas sebelum dikirim.
     *
     * Kolom "Sumber Data Ibu" menampilkan asal tiap baris, dan baris sumber B masih harus
     * dikonfirmasi lagi oleh petugas sebelum dikirim (lihat BtnKirimActionPerformed).
     */
    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            String filterStatus = "";
            if(CmbStatus.getSelectedItem().toString().equals("Belum daftar")){
                filterStatus = "and (sbl.ihs_bayi is null or sbl.ihs_bayi='') ";
            }else if(CmbStatus.getSelectedItem().toString().equals("Sudah daftar")){
                filterStatus = "and sbl.ihs_bayi is not null and sbl.ihs_bayi!='' ";
            }
            String filterCari = TCari.getText().equals("") ? ""
                    : "and (src.no_rawat like ? or src.nm_bayi like ? or src.nm_ibu like ? or src.nik_ibu like ?) ";

            ps=koneksi.prepareStatement(
                   "select src.no_rawat,src.no_rkm_medis,src.nm_bayi,src.jk,src.tgl_lahir,src.nik_ibu,src.nm_ibu,"+
                   "src.bblahir,src.pb,src.lk,src.apgar,src.sumber,src.tmp_lahir,src.nm_ibu_bayi,"+
                   "ifnull(sbl.ihs_bayi,'') as ihs_bayi,"+
                   // Kelahiran kembar dikenali dari bayi lain (punya record pasien_bayi) yang
                   // NAMA IBU, NIK pada record bayi, dan TANGGAL LAHIR-nya sama persis.
                   //
                   // NIK ikut dibandingkan setelah uji ke data nyata (20 Agt 2026) menunjukkan
                   // pencocokan nama+tanggal saja menghasilkan FALSE POSITIVE: tiga bayi dengan
                   // nm_ibu 'NURLAILA' dan tanggal lahir sama ternyata ber-NIK ibu berbeda-beda
                   // ('-', 1234.., 9876..) alias bukan kembar, tapi terbaca sebagai kembar tiga.
                   // Di RS sungguhan nama ibu yang lazim (SITI, NURHAYATI) sangat mungkin
                   // bertabrakan pada tanggal yang sama, dan salah memberi urutan kembar berarti
                   // mengirim data keliru ke registri nasional.
                   //
                   // Urutannya dari no_rkm_medis: Khanza memberi RM berurutan saat pendaftaran,
                   // dan kembar didaftarkan berurutan sesuai kelahiran (terbukti pada data nyata,
                   // mis. RM ...71 = "...BUTAR 1" dan RM ...72 = "...BUTAR 2").
                   "(select count(*) from pasien sx inner join pasien_bayi pbx "+
                   "   on pbx.no_rkm_medis=sx.no_rkm_medis "+
                   " where upper(trim(sx.nm_ibu))=upper(trim(src.nm_ibu_bayi)) "+
                   "   and ifnull(sx.no_ktp,'')=ifnull(src.ktp_bayi,'') "+
                   "   and sx.tgl_lahir=src.tgl_lahir) as jml_sekelahiran,"+
                   "(select count(*) from pasien sy inner join pasien_bayi pby "+
                   "   on pby.no_rkm_medis=sy.no_rkm_medis "+
                   " where upper(trim(sy.nm_ibu))=upper(trim(src.nm_ibu_bayi)) "+
                   "   and ifnull(sy.no_ktp,'')=ifnull(src.ktp_bayi,'') "+
                   "   and sy.tgl_lahir=src.tgl_lahir "+
                   "   and sy.no_rkm_medis<=src.no_rkm_medis) as urutan_sekelahiran "+
                   "from ( "+
                   // ---------- A. ibu dipilih eksplisit di form Penilaian Bayi Baru Lahir ----------
                   "  select bbl.no_rawat,rp.no_rkm_medis,byp.nm_pasien as nm_bayi,byp.jk,byp.tgl_lahir,"+
                   "         ifnull(ibu.no_ktp,'') as nik_ibu,ibu.nm_pasien as nm_ibu,"+
                   "         ifnull(bbl.bblahir,'') as bblahir,ifnull(bbl.panjang_badan,'') as pb,"+
                   "         ifnull(bbl.lingkar_kepala,'') as lk,"+
                   "         concat(ifnull(bbl.n1,'-'),'/',ifnull(bbl.n5,'-'),'/',ifnull(bbl.n10,'-')) as apgar,"+
                   "         'Form Penilaian' as sumber,ifnull(byp.tmp_lahir,'') as tmp_lahir,"+
                   "         ifnull(byp.nm_ibu,'') as nm_ibu_bayi,ifnull(byp.no_ktp,'') as ktp_bayi,"+
                   "         bbl.tanggal as tgl_urut "+
                   "  from penilaian_bayi_baru_lahir bbl "+
                   "  inner join reg_periksa rp on rp.no_rawat=bbl.no_rawat "+
                   "  inner join pasien byp on byp.no_rkm_medis=rp.no_rkm_medis "+
                   "  inner join pasien ibu on ibu.no_rkm_medis=bbl.no_rkm_medis_ibu "+
                   "  where bbl.no_rkm_medis_ibu is not null and bbl.tanggal between ? and ? "+
                   "  union all "+
                   // ---------- B. ibu disimpulkan dari data pendaftaran bayi (pengaman 1-7) ----------
                   "  select rp.no_rawat,rp.no_rkm_medis,byp.nm_pasien,byp.jk,byp.tgl_lahir,"+
                   "         byp.no_ktp,ibu.nm_pasien,"+
                   "         ifnull(pb.berat_badan,''),ifnull(pb.panjang_badan,''),ifnull(pb.lingkar_kepala,''),"+
                   "         concat(ifnull(pb.n1,'-'),'/',ifnull(pb.n5,'-'),'/',ifnull(pb.n10,'-')),"+
                   "         '"+SUMBER_NIK_PENDAFTARAN+"',ifnull(byp.tmp_lahir,''),"+
                   "         ifnull(byp.nm_ibu,''),ifnull(byp.no_ktp,''),rp.tgl_registrasi "+
                   "  from reg_periksa rp "+
                   "  inner join pasien byp on byp.no_rkm_medis=rp.no_rkm_medis "+
                   // Bukti 1: ada record pasien_bayi -> pasien ini memang BAYI yang lahir di RS ini
                   // (diisi lewat DlgIKBBayi), bukan pasien biasa yang kebetulan cocok kriteria.
                   "  inner join pasien_bayi pb on pb.no_rkm_medis=byp.no_rkm_medis "+
                   // Bukti 2: nm_ibu pada record bayi PERSIS sama dengan nm_pasien calon ibu.
                   // DlgIKBBayi.cariDataIbu() menyalin nm_pasien ibu ke kolom Nama Ibu bayi, jadi
                   // untuk bayi yang benar keduanya identik. Ini yang menolak skenario NIK milik
                   // perempuan dewasa lain (nenek/bibi pengantar) yang ikut terdaftar sebagai pasien.
                   "  inner join pasien ibu on ibu.no_ktp=byp.no_ktp and ibu.no_rkm_medis<>byp.no_rkm_medis "+
                   "       and ibu.jk='P' and ibu.tgl_lahir < date_sub(curdate(), interval 10 year) "+
                   "       and upper(trim(byp.nm_ibu))=upper(trim(ibu.nm_pasien)) "+
                   "  where rp.tgl_registrasi between ? and ? "+
                   "    and byp.no_ktp regexp '^[0-9]{16}$' "+
                   "    and byp.tgl_lahir >= date_sub(curdate(), interval 60 day) "+
                   "    and (select count(*) from pasien m2 where m2.no_ktp=byp.no_ktp "+
                   "         and m2.no_rkm_medis<>byp.no_rkm_medis and m2.jk='P' "+
                   "         and m2.tgl_lahir < date_sub(curdate(), interval 10 year) "+
                   "         and upper(trim(byp.nm_ibu))=upper(trim(m2.nm_pasien)))=1 "+
                   "    and rp.no_rawat=(select min(r2.no_rawat) from reg_periksa r2 "+
                   "                     where r2.no_rkm_medis=byp.no_rkm_medis) "+
                   "    and not exists (select 1 from penilaian_bayi_baru_lahir b2 "+
                   "                    where b2.no_rawat=rp.no_rawat and b2.no_rkm_medis_ibu is not null) "+
                   "    and not exists (select 1 from satu_sehat_bayi_baru_lahir s2 "+
                   "                    inner join reg_periksa r3 on r3.no_rawat=s2.no_rawat "+
                   "                    where r3.no_rkm_medis=byp.no_rkm_medis and ifnull(s2.ihs_bayi,'')<>'' "+
                   "                    and s2.no_rawat<>rp.no_rawat) "+
                   ") src "+
                   "left join satu_sehat_bayi_baru_lahir sbl on sbl.no_rawat=src.no_rawat "+
                   "where 1=1 "+ filterStatus + filterCari +
                   "order by src.tgl_urut desc");
            try {
                ps.setString(1,Valid.SetTgl(DTPCari1.getSelectedItem()+"")+" 00:00:00");
                ps.setString(2,Valid.SetTgl(DTPCari2.getSelectedItem()+"")+" 23:59:59");
                ps.setString(3,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                ps.setString(4,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                if(!TCari.getText().equals("")){
                    ps.setString(5,"%"+TCari.getText()+"%");
                    ps.setString(6,"%"+TCari.getText()+"%");
                    ps.setString(7,"%"+TCari.getText()+"%");
                    ps.setString(8,"%"+TCari.getText()+"%");
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    // multipleBirthInteger per aturan SATUSEHAT: 0 untuk bayi tunggal, 1/2/dst
                    // untuk kembar sesuai urutan lahir. Bila nm_ibu bayi kosong atau "-",
                    // pengelompokan sekelahiran tidak bisa dipercaya (banyak bayi bisa sama-sama
                    // "-"), jadi diperlakukan sebagai tunggal — memilih salah "tunggal" jauh lebih
                    // aman daripada memberi urutan kembar yang mengada-ada.
                    String nmIbuBayi = rs.getString("nm_ibu_bayi");
                    nmIbuBayi = (nmIbuBayi==null) ? "" : nmIbuBayi.trim();
                    int jmlSekelahiran = rs.getInt("jml_sekelahiran");
                    int urutan = rs.getInt("urutan_sekelahiran");
                    int multipleBirth = 0;
                    if(!nmIbuBayi.equals("") && !nmIbuBayi.equals("-") && jmlSekelahiran>1){
                        multipleBirth = urutan;
                    }
                    tabMode.addRow(new Object[]{
                        false,rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_bayi"),
                        rs.getString("jk"),rs.getString("tgl_lahir"),rs.getString("nik_ibu"),rs.getString("nm_ibu"),
                        rs.getString("bblahir"),rs.getString("pb"),rs.getString("lk"),rs.getString("apgar"),
                        rs.getString("ihs_bayi"),rs.getString("sumber"),rs.getString("tmp_lahir"),
                        String.valueOf(multipleBirth)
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
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_encounter());
    }

    public JTable getTable(){
        return tbObat;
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
