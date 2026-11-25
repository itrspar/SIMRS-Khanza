/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package khanzahmsservicesatusehat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.ApiOrthanc;
import fungsi.ApiSatuSehat;
import fungsi.SatuSehatCekNIK;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 *
 * @author windiartonugroho
 */
public class frmUtama extends javax.swing.JFrame {
    private Connection koneksi=koneksiDB.condb();
    private sekuel Sequel=new sekuel();
    private String link="",nol_jam = "",nol_menit = "",nol_detik = "",jam="",menit="",detik="";
    // Variables below were formerly shared instance fields causing race conditions.
    // They are now declared as local variables inside each method that uses them.
    // private String json,idpraktisi,idpasien,sistole,diastole,signa1,signa2,idrequest;
    private ApiSatuSehat api=new ApiSatuSehat();
    private ObjectMapper mapper= new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    // headers, requestEntity, root, response, ps, rs, arrSplit declared locally per-method
    private SimpleDateFormat tanggalFormat = new SimpleDateFormat("yyyy-MM-dd");
    private Date date = new Date();  
    private SatuSehatCekNIK cekViaSatuSehat=new SatuSehatCekNIK();
    private boolean isSending = false;
    // === Tracking hasil pengiriman ===
    private int totalSukses = 0;
    private int totalGagal  = 0;
    private java.util.List<String> listError = new java.util.ArrayList<>();
    private String currentIdentifier = "";
    // =================================
    // === Mode pengiriman: HARI, MINGGU, BULAN ===
    private javax.swing.ButtonGroup modeGroup = new javax.swing.ButtonGroup();
    private javax.swing.JRadioButton rbHari  = new javax.swing.JRadioButton("1 Hari", true);
    private javax.swing.JRadioButton rbMinggu = new javax.swing.JRadioButton("1 Minggu");
    private javax.swing.JRadioButton rbBulan  = new javax.swing.JRadioButton("1 Bulan");
    // ===================================================
    // [juli] 18 Nov 2026: kirim SATUSEHAT TANPA menunggu kasir closing billing (status_bayar 'Sudah Bayar').
    // Diatur di setting/database.xml PC service (dibaca ulang tiap pengiriman, tanpa restart):
    //   <entry key="SATUSEHATTANPABILLING">aktif</entry>   aktif (atau kunci tidak ada) / nonaktif = perilaku asli
    //   <entry key="SATUSEHATTUNDAHARI">3</entry>          jeda hari (0-30, bawaan 3)
    // Ranap: dikirim H+n sesudah pasien PULANG; rawat jalan (poli & IGD pulang): H+n sesudah tanggal kunjungan.
    private final javax.swing.JLabel lblTanpaBilling = new javax.swing.JLabel();

    // [juli] Pengganti filter "reg_periksa.tgl_registrasi between ? and ?" di query kirim (selain encounter):
    // kunjungan terdaftar dalam rentang, ATAU kunjungan "tunda" (lihat daftarKunjunganTunda), sehingga data selama
    // dirawat / dilayani ikut terkirim walau terdaftar sebelum rentang (mode "1 Hari"). Daftar no_rawat dihitung di
    // Java supaya jumlah parameter ? tetap 2 dan index reg_periksa.tgl_registrasi tetap terpakai.
    // Nonaktif / daftar kosong = filter asli persis.
    private String filterTanggalRawat() {
        String dasar = "reg_periksa.tgl_registrasi between ? and ?";
        String daftar = daftarKunjunganTunda();
        return daftar.isEmpty() ? dasar : "(" + dasar + " or reg_periksa.no_rawat in (" + daftar + "))";
    }

    // [juli] Kunjungan yang boleh dikirim tanpa closing billing, sebagai daftar literal 'no_rawat',... (kosong bila
    // nonaktif / tidak ada). Satu tempat aturan, dipakai encounter() dan filterTanggalRawat(). n = SATUSEHATTUNDAHARI,
    // rentang mundur n hari (+7 hari ke belakang sebagai susulan bila service sempat mati):
    //  - ranap      : kamar berstatus pulang (bukan '-'/'Pindah Kamar'), tgl_keluar dalam rentang mundur, tak ada kamar '-'.
    //  - rawat jalan: stts Sudah/Dirujuk/Meninggal/Pulang Paksa (bukan Belum/Batal), tgl_registrasi dalam rentang mundur.
    //    IGD yang dirawat berstatus Ranap -> ikut aturan ranap.
    // Contoh n=3, mode 1 Hari tgl 20: ranap pulang tgl 10..17 dan rajal selesai tgl 10..17 yang belum terkirim.
    private String daftarKunjunganTunda() {
        boolean aktif = koneksiDB.SATUSEHATTANPABILLING();
        int tunda = koneksiDB.SATUSEHATTUNDAHARI();
        tampilStatusTanpaBilling(aktif, tunda);
        if (!aktif) {
            return "";
        }
        java.time.LocalDate t1, t2;
        try {
            t1 = java.time.LocalDate.parse(Tanggal1.getText().trim());
            t2 = java.time.LocalDate.parse(Tanggal2.getText().trim());
        } catch (Exception e) {
            System.out.println("Notif tanggal kunjungan tunda : " + e);
            return "";
        }
        String dari = t1.minusDays(tunda + 7).toString(), sampai = t2.minusDays(tunda).toString();
        StringBuilder daftar = new StringBuilder();
        tambahNoRawat(daftar,
                "select distinct ki.no_rawat from kamar_inap ki where ki.tgl_keluar between ? and ? "+
                "and ki.stts_pulang not in ('-','Pindah Kamar') "+
                "and not exists(select 1 from kamar_inap ka where ka.no_rawat=ki.no_rawat and ka.stts_pulang='-')",
                dari, sampai);
        tambahNoRawat(daftar,
                "select no_rawat from reg_periksa where status_lanjut='Ralan' "+
                "and stts in ('Sudah','Dirujuk','Meninggal','Pulang Paksa') and tgl_registrasi between ? and ?",
                dari, sampai);
        return daftar.toString();
    }

    // [juli] Tambahan WHERE encounter(): " or reg_periksa.no_rawat in (...)" — tanpa parameter ? baru.
    // Diletakkan sesudah "status_bayar=... and tgl_registrasi between ? and ?" (AND lebih kuat dari OR -> aman tanpa kurung).
    private String encounterKunjunganTunda() {
        String daftar = daftarKunjunganTunda();
        return daftar.isEmpty() ? "" : " or reg_periksa.no_rawat in (" + daftar + ")";
    }

    private void tambahNoRawat(StringBuilder daftar, String sql, String tgl1, String tgl2) {
        try (PreparedStatement p = koneksi.prepareStatement(sql)) {
            p.setString(1, tgl1);
            p.setString(2, tgl2);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    String nr = r.getString(1);
                    // no_rawat Khanza = YYYY/MM/DD/NNNNNN; selain karakter aman dilewati (literal SQL dirakit)
                    if (nr != null && nr.matches("[0-9A-Za-z/._-]+")) {
                        if (daftar.length() > 0) daftar.append(',');
                        daftar.append('\'').append(nr).append('\'');
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif daftar kunjungan tunda : " + e);
        }
    }

    private void tampilStatusTanpaBilling(boolean aktif, int tunda) {
        javax.swing.SwingUtilities.invokeLater(() -> lblTanpaBilling.setText(
                "  Tanpa tunggu billing: " + (aktif ? "AKTIF (ranap H+" + tunda + " sesudah pulang, rajal H+" + tunda + " sesudah kunjungan)" : "NONAKTIF")
                + "  [database.xml SATUSEHATTANPABILLING, SATUSEHATTUNDAHARI]"));
    }
    // === Token cache - auto refresh jika hampir expired ===
    private String cachedToken = "";
    private long tokenFetchedAt = 0;
    private static final long TOKEN_MARGIN_MS = 5 * 60 * 1000; // refresh 5 menit sebelum expired
    private static final long TOKEN_EXPIRY_MS  = 55 * 60 * 1000; // anggap token expired setelah 55 menit
    private String getToken() {
        long now = System.currentTimeMillis();
        if (cachedToken.isEmpty() || (now - tokenFetchedAt) >= (TOKEN_EXPIRY_MS - TOKEN_MARGIN_MS)) {
            System.out.println(">>> [Token] Mengambil token baru dari Satu Sehat...");
            cachedToken = api.TokenSatuSehat();
            tokenFetchedAt = System.currentTimeMillis();
            System.out.println(">>> [Token] Token baru berhasil diambil.");
        }
        return cachedToken;
    }
    // =========================================================
    // noorder yang ImagingStudy-nya sudah dicoba di-embed ke Observation/DiagnosticReport
    // selama service ini hidup. Cukup di memori (tanpa kolom DB): backlog embed itu
    // catch-up sekali; data baru sudah menautkan ImagingStudy langsung saat POST.
    private final java.util.Set<String> imagingStudySudahEmbed = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

    /**
     * Creates new form frmUtama
     */
    public frmUtama() {
        initComponents();
        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }

        // === Panel mode pengiriman (1 Hari / 1 Minggu / 1 Bulan) ===
        javax.swing.JPanel panelMode = new javax.swing.JPanel();
        panelMode.setBorder(javax.swing.BorderFactory.createTitledBorder("Mode Pengiriman"));
        modeGroup.add(rbHari);
        modeGroup.add(rbMinggu);
        modeGroup.add(rbBulan);
        panelMode.add(rbHari);
        panelMode.add(rbMinggu);
        panelMode.add(rbBulan);
        // [juli] status opsi kirim tanpa tunggu closing billing (setting/database.xml SATUSEHATTANPABILLING, SATUSEHATTUNDAHARI)
        lblTanpaBilling.setToolTipText("AKTIF: ranap dikirim H+n sesudah pulang, rawat jalan H+n sesudah kunjungan (yang sudah selesai dilayani), "
                + "tanpa menunggu kasir closing billing. NONAKTIF: hanya setelah billing ditutup (Sudah Bayar), seperti versi asli. Ubah di setting/database.xml.");
        panelMode.add(lblTanpaBilling);
        tampilStatusTanpaBilling(koneksiDB.SATUSEHATTANPABILLING(), koneksiDB.SATUSEHATTUNDAHARI());
        java.awt.event.ActionListener modeListener = evt -> updateTanggalByMode();
        rbHari.addActionListener(modeListener);
        rbMinggu.addActionListener(modeListener);
        rbBulan.addActionListener(modeListener);
        getContentPane().add(panelMode, java.awt.BorderLayout.PAGE_START);
        // =============================================================

        this.setSize(490,390);

        updateTanggalByMode();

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

        jScrollPane1 = new javax.swing.JScrollPane();
        TeksArea = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        Tanggal1 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        Tanggal2 = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        btnKirimSemua = new javax.swing.JButton();
        btnKirimDIcom = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIMKES Khanza Service Satu Sehat");

        TeksArea.setColumns(20);
        TeksArea.setRows(5);
        jScrollPane1.setViewportView(TeksArea);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel1.setText("Tanggal :");
        jLabel1.setPreferredSize(new java.awt.Dimension(70, 23));
        jPanel1.add(jLabel1);

        Tanggal1.setPreferredSize(new java.awt.Dimension(100, 23));
        jPanel1.add(Tanggal1);

        jLabel3.setText("s.d.");
        jLabel3.setPreferredSize(new java.awt.Dimension(28, 23));
        jPanel1.add(jLabel3);

        Tanggal2.setPreferredSize(new java.awt.Dimension(100, 23));
        jPanel1.add(Tanggal2);

        jLabel2.setPreferredSize(new java.awt.Dimension(30, 23));
        jPanel1.add(jLabel2);

        jButton1.setText("Keluar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1);

        btnKirimSemua.setText("Kirim Manual");
        btnKirimSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKirimSemuaActionPerformed(evt);
            }
        });
        jPanel1.add(btnKirimSemua);

        btnKirimDIcom.setText("Kirim Dicom");
        btnKirimDIcom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKirimDIcomActionPerformed(evt);
            }
        });
        jPanel1.add(btnKirimDIcom);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        System.exit(0);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnKirimSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKirimSemuaActionPerformed
        if (isSending) {
            JOptionPane.showMessageDialog(this, "Sedang dalam proses pengiriman, harap tunggu!");
            return;
        }

        isSending = true;
        btnKirimSemua.setEnabled(false);

        new Thread(new Runnable() {
            @Override
            public void run() {
                // === FIX: try-finally memastikan isSending & tombol selalu direset
                //          meski terjadi exception di tengah jalan ===
                cachedToken = ""; // reset cache agar token selalu fresh di awal kirim
                totalSukses = 0;
                totalGagal  = 0;
                listError.clear();
                System.out.println(">>> Memulai pengiriman semua data...");
                javax.swing.SwingUtilities.invokeLater(() -> TeksArea.setText("")); // bersihkan log sebelum kirim
                // Catatan: TeksArea akan dibatasi 50.000 karakter untuk mencegah OutOfMemory
                System.out.println("1. Mengirim medication...");
                try { medication(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] medication gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("2. Mengirim encounter...");
                try { encounter(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] encounter gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("3. Mengirim observationTTV...");
                try { observationTTV(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] observationTTV gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("4. Mengirim vaksin...");
                try { vaksin(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] vaksin gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("5. Mengirim prosedur...");
                try { prosedur(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] prosedur gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("6. Mengirim condition...");
                try { condition(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] condition gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("7. Mengirim clinicalimpression...");
                try { clinicalimpression(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] clinicalimpression gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("8. Mengirim dietgizi...");
                try { dietgizi(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] dietgizi gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("8b. Mengirim nutritionorder..."); // [juli]
                try { nutritionorder(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] nutritionorder gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("9. Mengirim medicationrequest...");
                try { medicationrequest(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] medicationrequest gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("10. Mengirim medicationdispense...");
                try { medicationdispense(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] medicationdispense gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("11. Mengirim medicationstatement...");
                try { medicationstatement(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] medicationstatement gagal: " + ex);
                    ex.printStackTrace();
                }
                // Rantai radiologi dipindah ke blok #26b-#26f (setelah encounter2) supaya urutannya benar:
                // ServiceRequest -> Specimen -> ImagingStudy (dicomrouter) -> Observation -> DiagnosticReport.
                System.out.println("15. Mengirim servicerequestlabpk...");
                try { servicerequestlabpk(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] servicerequestlabpk gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("16. Mengirim servicerequestlabmb...");
                try { servicerequestlabmb(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] servicerequestlabmb gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("17. Mengirim specimenlabpk...");
                try { specimenlabpk(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] specimenlabpk gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("18. Mengirim specimenlabmb...");
                try { specimenlabmb(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] specimenlabmb gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("19. Mengirim observationlabpk...");
                try { observationlabpk(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] observationlabpk gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("20. Mengirim observationlabmb...");
                try { observationlabmb(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] observationlabmb gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("21. Mengirim diagnosticreportlabpk...");
                try { diagnosticreportlabpk(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] diagnosticreportlabpk gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("22. Mengirim diagnosticreportlabmb...");
                try { diagnosticreportlabmb(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] diagnosticreportlabmb gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("23. Mengirim careplan...");
                try { careplan(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] careplan gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("24. Mengirim qrtelaahresep...");
                try { qrtelaahresep(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] qrtelaahresep gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("25. Mengirim alergi...");
                try { alergi(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] alergi gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("26. Mengirim encounter2...");
                try { encounter2(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] encounter2 gagal: " + ex);
                    ex.printStackTrace();
                }
                // ===== Rantai radiologi (urutan wajib: SR -> Specimen -> ImagingStudy -> Observation -> DiagnosticReport) =====
                System.out.println("27. Mengirim servicerequestradiologi...");
                try { servicerequestradiologi(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] servicerequestradiologi gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("28. Mengirim specimenradiologi...");
                try { specimenradiologi(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] specimenradiologi gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("29. Mengirim kirimdicomrouter (ImagingStudy)...");
                try { kirimdicomrouter(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] kirimdicomrouter gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("30. Mengirim observationradiologi...");
                try { observationradiologi(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] observationradiologi gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("31. Mengirim diagnosticreportradiologi...");
                try { diagnosticreportradiologi(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] diagnosticreportradiologi gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println("32. Embed ImagingStudy ke Observation/DiagnosticReport lama (backlog)...");
                try { embedImagingStudyBacklog(); } catch (Exception ex) {
                    System.out.println(">>> [SKIP] embedImagingStudyBacklog gagal: " + ex);
                    ex.printStackTrace();
                }
                System.out.println(">>> Semua method telah dijalankan.");
                final String ringkasan = buildRingkasan();
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        TeksArea.append(ringkasan);
                        isSending = false;
                        btnKirimSemua.setEnabled(true);
                        JOptionPane.showMessageDialog(frmUtama.this, ringkasan, "Hasil Pengiriman", JOptionPane.INFORMATION_MESSAGE);
                    }
                });
            }
        }).start();
    }//GEN-LAST:event_btnKirimSemuaActionPerformed

    private void btnKirimDIcomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKirimDIcomActionPerformed
        if (isSending) {
            JOptionPane.showMessageDialog(this, "Sedang dalam proses pengiriman, harap tunggu!");
            return;
        }

        isSending = true;
        btnKirimSemua.setEnabled(false);

        new Thread(new Runnable() {
            @Override
            public void run() {
                System.out.println(">>> Memulai pengiriman semua data...");                
                System.out.println("Mengirim kirimdicomrouter..."); kirimdicomrouter();
                System.out.println(">>> Semua data selesai dikirim!");

                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        isSending = false;
                        btnKirimSemua.setEnabled(true);
                        JOptionPane.showMessageDialog(null, "Semua data berhasil dikirim!");
                    }
                });
            }
        }).start();
    }//GEN-LAST:event_btnKirimDIcomActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(frmUtama.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(frmUtama.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(frmUtama.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(frmUtama.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new frmUtama().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField Tanggal1;
    private javax.swing.JTextField Tanggal2;
    private javax.swing.JTextArea TeksArea;
    private javax.swing.JButton btnKirimDIcom;
    private javax.swing.JButton btnKirimSemua;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
    private void jam(){
        ActionListener taskPerformer = new ActionListener(){
            private int nilai_jam;
            private int nilai_menit;
            private int nilai_detik;
            public void actionPerformed(ActionEvent e) {
                nol_jam = "";
                nol_menit = "";
                nol_detik = "";
                Date now = Calendar.getInstance().getTime();
                nilai_jam = now.getHours();
                nilai_menit = now.getMinutes();
                nilai_detik = now.getSeconds();
                if (nilai_jam <= 9) {
                    nol_jam = "0";
                }
                if (nilai_menit <= 9) {
                    nol_menit = "0";
                }
                if (nilai_detik <= 9) {
                    nol_detik = "0";
                }
                jam = nol_jam + Integer.toString(nilai_jam);
                menit = nol_menit + Integer.toString(nilai_menit);
                detik = nol_detik + Integer.toString(nilai_detik);
                if(jam.equals("00")&&menit.equals("00")&&detik.equals("01")){
                    TeksArea.setText("");
                    updateTanggalByMode();
                }
                
                if(detik.equals("01")&&(nilai_menit%4==0)){
                    // === FIX: jalankan di background thread agar EDT tidak freeze ===
                    if (!isSending) {
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    encounter2();
                                    servicerequestradiologi();
                                } catch (Exception ex) {
                                    System.out.println(">>> [Timer-4min] ERROR: " + ex);
                                }
                            }
                        }).start();
                    }
                }
                
                if((nilai_jam%4==0)&&(detik.equals("01")&&menit.equals("01"))){
                    // === FIX: jalankan di background thread agar EDT tidak freeze ===
                    if (!isSending) {
                        isSending = true;
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                System.out.println(">>> [Timer] Memulai pengiriman otomatis...");
                                try { medication(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] medication gagal: " + ex);
                                }
                                try { encounter(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] encounter gagal: " + ex);
                                }
                                try { observationTTV(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] observationTTV gagal: " + ex);
                                }
                                try { vaksin(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] vaksin gagal: " + ex);
                                }
                                try { prosedur(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] prosedur gagal: " + ex);
                                }
                                try { condition(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] condition gagal: " + ex);
                                }
                                try { clinicalimpression(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] clinicalimpression gagal: " + ex);
                                }
                                try { dietgizi(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] dietgizi gagal: " + ex);
                                }
                                try { nutritionorder(); } catch (Exception ex) { // [juli]
                                    System.out.println(">>> [Timer][SKIP] nutritionorder gagal: " + ex);
                                }
                                try { medicationrequest(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] medicationrequest gagal: " + ex);
                                }
                                try { medicationdispense(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] medicationdispense gagal: " + ex);
                                }
                                try { medicationstatement(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] medicationstatement gagal: " + ex);
                                }
                                // Urutan wajib radiologi: ServiceRequest (via timer 4-menit) -> Specimen ->
                                // ImagingStudy (dicomrouter) -> Observation -> DiagnosticReport, supaya
                                // Observation & DiagnosticReport bisa menautkan ImagingStudy.
                                try { servicerequestradiologi(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] servicerequestradiologi gagal: " + ex);
                                }
                                try { specimenradiologi(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] specimenradiologi gagal: " + ex);
                                }
                                try { kirimdicomrouter(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] kirimdicomrouter gagal: " + ex);
                                }
                                try { observationradiologi(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] observationradiologi gagal: " + ex);
                                }
                                try { diagnosticreportradiologi(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] diagnosticreportradiologi gagal: " + ex);
                                }
                                try { embedImagingStudyBacklog(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] embedImagingStudyBacklog gagal: " + ex);
                                }
                                try { servicerequestlabpk(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] servicerequestlabpk gagal: " + ex);
                                }
                                try { servicerequestlabmb(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] servicerequestlabmb gagal: " + ex);
                                }
                                try { specimenlabpk(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] specimenlabpk gagal: " + ex);
                                }
                                try { specimenlabmb(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] specimenlabmb gagal: " + ex);
                                }
                                try { observationlabpk(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] observationlabpk gagal: " + ex);
                                }
                                try { observationlabmb(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] observationlabmb gagal: " + ex);
                                }
                                try { diagnosticreportlabpk(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] diagnosticreportlabpk gagal: " + ex);
                                }
                                try { diagnosticreportlabmb(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] diagnosticreportlabmb gagal: " + ex);
                                }
                                try { careplan(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] careplan gagal: " + ex);
                                }
                                try { qrtelaahresep(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] qrtelaahresep gagal: " + ex);
                                }
                                try { alergi(); } catch (Exception ex) {
                                    System.out.println(">>> [Timer][SKIP] alergi gagal: " + ex);
                                }
                                System.out.println(">>> [Timer] Pengiriman otomatis selesai.");
                                isSending = false;
                            }
                        }).start();
                    }
                }
            }
        };
        new Timer(1000, taskPerformer).start();
    }

    private void updateTanggalByMode() {
        Calendar cal = Calendar.getInstance();
        String tanggal2 = tanggalFormat.format(cal.getTime());
        if (rbMinggu.isSelected()) {
            cal.add(Calendar.DAY_OF_MONTH, -7);
        } else if (rbBulan.isSelected()) {
            cal.add(Calendar.MONTH, -1);
        }
        String tanggal1 = tanggalFormat.format(cal.getTime());
        javax.swing.SwingUtilities.invokeLater(() -> {
            Tanggal1.setText(tanggal1);
            Tanggal2.setText(tanggal2);
        });
    }

    // [juli] Teks bebas (RTL, nama) bisa berisi " atau \ yang merusak JSON rakitan string -> ditolak SatuSehat.
    private static String jsonEscape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int idx = 0; idx < s.length(); idx++) {
            char c = s.charAt(idx);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c);
            }
        }
        return sb.toString();
    }

    private String extractNoRawat(String requestJson) {
        try {
            JsonNode req = mapper.readTree(requestJson);
            JsonNode identArr = req.path("identifier");
            if (identArr.isArray() && identArr.size() > 0) {
                String val = identArr.get(0).path("value").asText();
                if (!val.isEmpty()) return val;
            }
        } catch (Exception ignored) {}
        return "";
    }

    private void trackResult(JsonNode responseId, JsonNode root) {
        if (!responseId.asText().equals("")) {
            totalSukses++;
        } else {
            totalGagal++;
            String resourceType = root.path("resourceType").asText();
            if (resourceType.isEmpty()) resourceType = "Unknown";
            String errDetail = "";
            JsonNode issues = root.path("issue");
            if (issues.isArray() && issues.size() > 0) {
                JsonNode issue = issues.get(0);
                errDetail = issue.path("details").path("text").asText();
                if (errDetail.isEmpty()) errDetail = issue.path("diagnostics").asText();
                if (errDetail.isEmpty()) errDetail = issue.path("severity").asText() + "/" + issue.path("code").asText();
            }
            String idPart = currentIdentifier.isEmpty() ? "" : "No.Rawat: " + currentIdentifier + " | ";
            listError.add("[" + resourceType + "] " + idPart + (errDetail.isEmpty() ? "(no detail)" : errDetail));
        }
    }

    private String buildRingkasan() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== HASIL PENGIRIMAN ==========\n");
        sb.append("  Sukses : ").append(totalSukses).append("\n");
        sb.append("  Gagal  : ").append(totalGagal).append("\n");
        if (!listError.isEmpty()) {
            sb.append("\n--- DAFTAR ERROR ---\n");
            for (String err : listError) {
                sb.append("  ").append(err).append("\n");
            }
        }
        sb.append("======================================\n");
        return sb.toString();
    }

    private void encounterori() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktpdokter,poliklinik.nm_poli,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,"+
                   "reg_periksa.status_lanjut,concat(reg_periksa.tgl_registrasi,'T',reg_periksa.jam_reg,'+07:00') as pulang,ifnull(satu_sehat_encounter.id_encounter,'') as id_encounter "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli inner join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=poliklinik.kd_poli "+
                   "left join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "where reg_periksa.status_bayar='Sudah Bayar' and reg_periksa.tgl_registrasi between ? and ?");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_encounter").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Encounter\"," +
                                            "\"status\": \"arrived\"," +
                                            "\"class\": {" +
                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                                                "\"code\": \""+(rs.getString("status_lanjut").equals("Ralan")?"AMB":"IMP")+"\"," +
                                                "\"display\": \""+(rs.getString("status_lanjut").equals("Ralan")?"ambulatory":"inpatient encounter")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"participant\": [" +
                                                "{" +
                                                    "\"type\": [" +
                                                        "{" +
                                                            "\"coding\": [" +
                                                                "{" +
                                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ParticipationType\"," +
                                                                    "\"code\": \"ATND\"," +
                                                                    "\"display\": \"attender\"" +
                                                                "}" +
                                                            "]" +
                                                        "}" +
                                                    "]," +
                                                    "\"individual\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"period\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"" +
                                            "}," +
                                            "\"location\": [" +
                                                "{" +
                                                    "\"location\": {" +
                                                        "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"statusHistory\": [" +
                                                "{" +
                                                    "\"status\": \"arrived\"," +
                                                    "\"period\": {" +
                                                        "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"," +
                                                        "\"end\": \""+rs.getString("pulang")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"serviceProvider\": {" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/encounter/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("no_rawat")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Encounter\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Encounter", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_encounter","?,?","No.Rawat",2,new String[]{
                                        rs.getString("no_rawat"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }else{
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Encounter\"," +
                                            "\"id\": \""+rs.getString("id_encounter")+"\"," +
                                            "\"status\": \"finished\"," +
                                            "\"class\": {" +
                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                                                "\"code\": \""+(rs.getString("status_lanjut").equals("Ralan")?"AMB":"IMP")+"\"," +
                                                "\"display\": \""+(rs.getString("status_lanjut").equals("Ralan")?"ambulatory":"inpatient encounter")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"participant\": [" +
                                                "{" +
                                                    "\"type\": [" +
                                                        "{" +
                                                            "\"coding\": [" +
                                                                "{" +
                                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ParticipationType\"," +
                                                                    "\"code\": \"ATND\"," +
                                                                    "\"display\": \"attender\"" +
                                                                "}" +
                                                            "]" +
                                                        "}" +
                                                    "]," +
                                                    "\"individual\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"period\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"" +
                                            "}," +
                                            "\"location\": [" +
                                                "{" +
                                                    "\"location\": {" +
                                                        "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"statusHistory\": [" +
                                                "{" +
                                                    "\"status\": \"arrived\"," +
                                                    "\"period\": {" +
                                                        "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"," +
                                                        "\"end\": \""+rs.getString("pulang")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"serviceProvider\": {" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/encounter/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("no_rawat")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Encounter/"+rs.getString("id_encounter")+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Encounter/"+rs.getString("id_encounter"), HttpMethod.PUT, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_encounter","?,?","No.Rawat",2,new String[]{
                                        rs.getString("no_rawat"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ez){
            System.out.println("Notifikasi : "+ez);
        }
    }
    
    private void encounter() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktpdokter,poliklinik.nm_poli,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,"+
                   "reg_periksa.status_lanjut,concat(reg_periksa.tgl_registrasi,'T',reg_periksa.jam_reg,'+07:00') as pulang,ifnull(satu_sehat_encounter.id_encounter,'') as id_encounter,"+
                   "reg_periksa.kd_poli "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli inner join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=poliklinik.kd_poli "+
                   "left join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   // [juli] selain jalur asli (billing ditutup kasir), kunjungan "tunda" (ranap sudah pulang / rajal selesai H+n,
                   // lihat daftarKunjunganTunda) ikut dikirim tanpa tunggu closing billing. Dua opsi nonaktif = query asli persis.
                   "where reg_periksa.status_bayar='Sudah Bayar' and reg_periksa.tgl_registrasi between ? and ?"+
                   encounterKunjunganTunda());
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    // Logika IGD
                    String statusLanjut = rs.getString("status_lanjut");
                    String kdPoli       = rs.getString("kd_poli");
                    String nmPoli       = rs.getString("nm_poli");

                    boolean isIGD = statusLanjut.equalsIgnoreCase("Ralan") &&
                                    (kdPoli.equalsIgnoreCase("IGDK") || nmPoli.toUpperCase().contains("IGD"));

                    String classCode    = isIGD ? "EMER"
                                        : statusLanjut.equalsIgnoreCase("Ralan") ? "AMB"
                                        : "IMP";
                    String classDisplay = isIGD ? "Emergency"
                                        : statusLanjut.equalsIgnoreCase("Ralan") ? "ambulatory"
                                        : "inpatient encounter";

                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_encounter").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Encounter\"," +
                                            "\"status\": \"arrived\"," +
                                            "\"class\": {" +
                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                                                "\"code\": \""+classCode+"\"," +
                                                "\"display\": \""+classDisplay+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"participant\": [" +
                                                "{" +
                                                    "\"type\": [" +
                                                        "{" +
                                                            "\"coding\": [" +
                                                                "{" +
                                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ParticipationType\"," +
                                                                    "\"code\": \"ATND\"," +
                                                                    "\"display\": \"attender\"" +
                                                                "}" +
                                                            "]" +
                                                        "}" +
                                                    "]," +
                                                    "\"individual\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"period\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"" +
                                            "}," +
                                            "\"location\": [" +
                                                "{" +
                                                    "\"location\": {" +
                                                        "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"statusHistory\": [" +
                                                "{" +
                                                    "\"status\": \"arrived\"," +
                                                    "\"period\": {" +
                                                        "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"," +
                                                        "\"end\": \""+rs.getString("pulang")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"serviceProvider\": {" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/encounter/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("no_rawat")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Encounter\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Encounter", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_encounter","?,?","No.Rawat",2,new String[]{
                                        rs.getString("no_rawat"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }else{
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                String classHistory = classHistoryIGDKeRanap(rs.getString("no_rawat"), statusLanjut, kdPoli, nmPoli,
                                        rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00");
                                json = "{" +
                                            "\"resourceType\": \"Encounter\"," +
                                            "\"id\": \""+rs.getString("id_encounter")+"\"," +
                                            "\"status\": \"finished\"," +
                                            "\"class\": {" +
                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                                                "\"code\": \""+classCode+"\"," +
                                                "\"display\": \""+classDisplay+"\"" +
                                            "}," +
                                            classHistory +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"participant\": [" +
                                                "{" +
                                                    "\"type\": [" +
                                                        "{" +
                                                            "\"coding\": [" +
                                                                "{" +
                                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ParticipationType\"," +
                                                                    "\"code\": \"ATND\"," +
                                                                    "\"display\": \"attender\"" +
                                                                "}" +
                                                            "]" +
                                                        "}" +
                                                    "]," +
                                                    "\"individual\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"period\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"" +
                                            "}," +
                                            "\"location\": [" +
                                                "{" +
                                                    "\"location\": {" +
                                                        "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"statusHistory\": [" +
                                                "{" +
                                                    "\"status\": \"arrived\"," +
                                                    "\"period\": {" +
                                                        "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"," +
                                                        "\"end\": \""+rs.getString("pulang")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"serviceProvider\": {" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/encounter/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("no_rawat")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Encounter/"+rs.getString("id_encounter")+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Encounter/"+rs.getString("id_encounter"), HttpMethod.PUT, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_encounter","?,?","No.Rawat",2,new String[]{
                                        rs.getString("no_rawat"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ez){
            System.out.println("Notifikasi : "+ez);
        }
    }

    // Pasien IGD yang lanjut rawat inap: EMER (registrasi -> masuk kamar pertama), lalu IMP
    // (masuk kamar pertama -> keluar kamar terakhir). String kosong kalau bukan kasus itu.
    private String classHistoryIGDKeRanap(String noRawat, String statusLanjut, String kdPoli, String nmPoli, String mulaiIGD) {
        boolean dariIGD = statusLanjut.equalsIgnoreCase("Ranap") &&
                          (kdPoli.equalsIgnoreCase("IGDK") || nmPoli.toUpperCase().contains("IGD"));
        if (!dariIGD) {
            return "";
        }
        String masukRanap = Sequel.cariIsi(
                "select concat(tgl_masuk,'T',jam_masuk,'+07:00') from kamar_inap where no_rawat=? order by tgl_masuk,jam_masuk limit 1", noRawat);
        // SatuSehat menolak period dengan start > end, jadi data kamar yang janggal dilewati saja.
        if (masukRanap == null || masukRanap.equals("") || masukRanap.compareTo(mulaiIGD) < 0) {
            return "";
        }
        String keluarRanap = Sequel.cariIsi(
                "select if(tgl_keluar is null or tgl_keluar='0000-00-00','',concat(tgl_keluar,'T',jam_keluar,'+07:00')) "+
                "from kamar_inap where no_rawat=? order by tgl_masuk desc,jam_masuk desc limit 1", noRawat);
        if (keluarRanap != null && !keluarRanap.equals("") && keluarRanap.compareTo(masukRanap) < 0) {
            keluarRanap = "";
        }
        return "\"classHistory\": [" +
                    "{" +
                        "\"class\": {" +
                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                            "\"code\": \"EMER\"," +
                            "\"display\": \"Emergency\"" +
                        "}," +
                        "\"period\": {" +
                            "\"start\": \""+mulaiIGD+"\"," +
                            "\"end\": \""+masukRanap+"\"" +
                        "}" +
                    "}," +
                    "{" +
                        "\"class\": {" +
                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                            "\"code\": \"IMP\"," +
                            "\"display\": \"inpatient encounter\"" +
                        "}," +
                        "\"period\": {" +
                            "\"start\": \""+masukRanap+"\"" +
                            ((keluarRanap == null || keluarRanap.equals("")) ? "" : ",\"end\": \""+keluarRanap+"\"") +
                        "}" +
                    "}" +
                "],";
    }

    private void observationTTV(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        String[] arrSplit = null;
        String sistole = "0";
        String diastole = "0";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.suhu_tubuh,ifnull(satu_sehat_observationttvsuhu.id_observation,'') as satu_sehat_observationttvsuhu "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvsuhu on satu_sehat_observationttvsuhu.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvsuhu.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvsuhu.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvsuhu.status='Ralan' where pemeriksaan_ralan.suhu_tubuh<>'' and "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvsuhu").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"8310-5\"," +
                                                        "\"display\": \"Body temperature\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Suhu Badan di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("suhu_tubuh").replaceAll(",",".")+"," +
                                                "\"unit\": \"degree Celsius\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"Cel\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvsuhu","?,?,?,?,?","Observation Suhu",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ed) {
                            System.out.println("Notifikasi : "+ed);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.suhu_tubuh,ifnull(satu_sehat_observationttvsuhu.id_observation,'') as satu_sehat_observationttvsuhu "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvsuhu on satu_sehat_observationttvsuhu.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvsuhu.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvsuhu.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvsuhu.status='Ranap' where pemeriksaan_ranap.suhu_tubuh<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvsuhu").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"8310-5\"," +
                                                        "\"display\": \"Body temperature\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Suhu Badan di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("suhu_tubuh").replaceAll(",",".")+"," +
                                                "\"unit\": \"degree Celsius\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"Cel\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvsuhu","?,?,?,?,?","Observation Suhu",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ed) {
                            System.out.println("Notifikasi : "+ed);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ef){
            System.out.println("Notifikasi : "+ef);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.respirasi,ifnull(satu_sehat_observationttvrespirasi.id_observation,'') as satu_sehat_observationttvrespirasi "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvrespirasi on satu_sehat_observationttvrespirasi.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvrespirasi.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvrespirasi.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvrespirasi.status='Ralan' where pemeriksaan_ralan.respirasi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvrespirasi").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"9279-1\"," +
                                                        "\"display\": \"Respiratory rate\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Respirasi di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                             "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                             "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("respirasi")+"," +
                                                "\"unit\": \"breaths/minute\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"/min\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvrespirasi","?,?,?,?,?","Observation Respirasi",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception ef){
                                TeksArea.append("Notifikasi Bridging : "+ef);
                            }
                        } catch (Exception eg) {
                            System.out.println("Notifikasi : "+eg);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.respirasi,ifnull(satu_sehat_observationttvrespirasi.id_observation,'') as satu_sehat_observationttvrespirasi "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvrespirasi on satu_sehat_observationttvrespirasi.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvrespirasi.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvrespirasi.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvrespirasi.status='Ranap' where pemeriksaan_ranap.respirasi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvrespirasi").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"9279-1\"," +
                                                        "\"display\": \"Respiratory rate\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Respirasi di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                             "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                             "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("respirasi")+"," +
                                                "\"unit\": \"breaths/minute\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"/min\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvrespirasi","?,?,?,?,?","Observation Respirasi",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception ef){
                                TeksArea.append("Notifikasi Bridging : "+ef);
                            }
                        } catch (Exception eg) {
                            System.out.println("Notifikasi : "+eg);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ex){
            System.out.println("Notifikasi : "+ex);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.nadi,ifnull(satu_sehat_observationttvnadi.id_observation,'') as satu_sehat_observationttvnadi "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvnadi on satu_sehat_observationttvnadi.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvnadi.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvnadi.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvnadi.status='Ralan' where pemeriksaan_ralan.nadi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvnadi").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"8867-4\"," +
                                                        "\"display\": \"Heart rate\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Nadi di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("nadi")+"," +
                                                "\"unit\": \"breaths/minute\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"/min\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvnadi","?,?,?,?,?","Observation Nadi",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception es) {
                            System.out.println("Notifikasi : "+es);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.nadi,ifnull(satu_sehat_observationttvnadi.id_observation,'') as satu_sehat_observationttvnadi "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvnadi on satu_sehat_observationttvnadi.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvnadi.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvnadi.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvnadi.status='Ranap' where pemeriksaan_ranap.nadi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvnadi").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"8867-4\"," +
                                                        "\"display\": \"Heart rate\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Nadi di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("nadi")+"," +
                                                "\"unit\": \"breaths/minute\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"/min\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvnadi","?,?,?,?,?","Observation Nadi",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception es) {
                            System.out.println("Notifikasi : "+es);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ex){
            System.out.println("Notifikasi : "+ex);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.spo2,ifnull(satu_sehat_observationttvspo2.id_observation,'') as satu_sehat_observationttvspo2 "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvspo2 on satu_sehat_observationttvspo2.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvspo2.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvspo2.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvspo2.status='Ralan' where pemeriksaan_ralan.spo2<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvspo2").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"59408-5\"," +
                                                        "\"display\": \"Oxygen saturation\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik SpO2  di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("spo2")+"," +
                                                "\"unit\": \"percent saturation\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"%\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvspo2","?,?,?,?,?","Observation SpO2",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception ef){
                                TeksArea.append("Notifikasi Bridging : "+ef);
                            }
                        } catch (Exception ex) {
                            System.out.println("Notifikasi : "+ex);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.spo2,ifnull(satu_sehat_observationttvspo2.id_observation,'') as satu_sehat_observationttvspo2 "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvspo2 on satu_sehat_observationttvspo2.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvspo2.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvspo2.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvspo2.status='Ranap' where pemeriksaan_ranap.spo2<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvspo2").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"59408-5\"," +
                                                        "\"display\": \"Oxygen saturation\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik SpO2  di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("spo2")+"," +
                                                "\"unit\": \"percent saturation\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"%\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvspo2","?,?,?,?,?","Observation SpO2",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception ef){
                                TeksArea.append("Notifikasi Bridging : "+ef);
                            }
                        } catch (Exception ex) {
                            System.out.println("Notifikasi : "+ex);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ex){
            System.out.println("Notifikasi : "+ex);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.gcs,ifnull(satu_sehat_observationttvgcs.id_observation,'') as satu_sehat_observationttvgcs "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvgcs on satu_sehat_observationttvgcs.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvgcs.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvgcs.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvgcs.status='Ralan' where pemeriksaan_ralan.gcs<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvgcs").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"9269-2\"," +
                                                        "\"display\": \"Glasgow coma score total\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik GCS di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("gcs")+"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"{score}\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvgcs","?,?,?,?,?","Observation GCS",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception es){
                                TeksArea.append("Notifikasi Bridging : "+es);
                            }
                        } catch (Exception ea) {
                            System.out.println("Notifikasi : "+ea);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.gcs,ifnull(satu_sehat_observationttvgcs.id_observation,'') as satu_sehat_observationttvgcs "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvgcs on satu_sehat_observationttvgcs.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvgcs.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvgcs.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvgcs.status='Ranap' where pemeriksaan_ranap.gcs<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvgcs").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"9269-2\"," +
                                                        "\"display\": \"Glasgow coma score total\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik GCS di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("gcs")+"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"{score}\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvgcs","?,?,?,?,?","Observation GCS",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception es){
                                TeksArea.append("Notifikasi Bridging : "+es);
                            }
                        } catch (Exception ea) {
                            System.out.println("Notifikasi : "+ea);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ex){
            System.out.println("Notifikasi : "+ex);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.kesadaran,ifnull(satu_sehat_observationttvkesadaran.id_observation,'') as satu_sehat_observationttvkesadaran "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvkesadaran on satu_sehat_observationttvkesadaran.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvkesadaran.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvkesadaran.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvkesadaran.status='Ralan' where pemeriksaan_ralan.kesadaran<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvkesadaran").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"exam\"," +
                                                            "\"display\": \"Exam\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://snomed.info/sct\"," +
                                                        "\"code\": \"1104441000000107\"," +
                                                        "\"display\": \"ACVPU (Alert Confusion Voice Pain Unresponsive) scale score\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Kesadaran di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueCodeableConcept\": {" +
                                                "\"text\": \""+rs.getString("kesadaran").replaceAll("Compos Mentis","Alert").replaceAll("Somnolence","Voice").replaceAll("Sopor","Pain").replaceAll("Coma","Unresponsive")+"\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvkesadaran","?,?,?,?,?","Observation Kesadaran",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.kesadaran,ifnull(satu_sehat_observationttvkesadaran.id_observation,'') as satu_sehat_observationttvkesadaran "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvkesadaran on satu_sehat_observationttvkesadaran.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvkesadaran.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvkesadaran.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvkesadaran.status='Ranap' where pemeriksaan_ranap.kesadaran<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvkesadaran").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"exam\"," +
                                                            "\"display\": \"Exam\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://snomed.info/sct\"," +
                                                        "\"code\": \"1104441000000107\"," +
                                                        "\"display\": \"ACVPU (Alert Confusion Voice Pain Unresponsive) scale score\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Kesadaran di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueCodeableConcept\": {" +
                                                "\"text\": \""+rs.getString("kesadaran").replaceAll("Compos Mentis","Alert").replaceAll("Somnolence","Voice").replaceAll("Sopor","Pain").replaceAll("Coma","Unresponsive")+"\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvkesadaran","?,?,?,?,?","Observation Kesadaran",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ex){
            System.out.println("Notifikasi : "+ex);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.tensi,ifnull(satu_sehat_observationttvtensi.id_observation,'') as satu_sehat_observationttvtensi "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvtensi on satu_sehat_observationttvtensi.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvtensi.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvtensi.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvtensi.status='Ralan' where pemeriksaan_ralan.tensi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvtensi").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            arrSplit = rs.getString("tensi").split("/");
                            sistole="0";
                            try {
                                if(!arrSplit[0].equals("")){
                                    sistole=arrSplit[0];
                                }
                            } catch (Exception ef) {
                                sistole="0";
                            }
                            diastole="0";
                            try {
                                if(!arrSplit[1].equals("")){
                                    diastole=arrSplit[1];
                                }
                            } catch (Exception eg) {
                                diastole="0";
                            }
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"35094-2\"," +
                                                        "\"display\": \"Blood pressure panel\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\": \"Blood pressure systolic & diastolic\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Tensi di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"component\" : ["+
                                                "{" +
                                                    "\"code\" : {" +
                                                        "\"coding\" : ["+
                                                            "{" +
                                                                "\"system\" : \"http://loinc.org\"," +
                                                                "\"code\" : \"8480-6\"," +
                                                                "\"display\" : \"Systolic blood pressure\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"valueQuantity\" : {" +
                                                        "\"value\" : "+sistole+"," +
                                                        "\"unit\" : \"mmHg\"," +
                                                        "\"system\" : \"http://unitsofmeasure.org\"," +
                                                        "\"code\" : \"mm[Hg]\"" +
                                                    "}" +
                                                "}," +
                                                "{" +
                                                    "\"code\" : {" +
                                                        "\"coding\" : ["+
                                                            "{" +
                                                                "\"system\" : \"http://loinc.org\"," +
                                                                "\"code\" : \"8462-4\"," +
                                                                "\"display\" : \"Diastolic blood pressure\"" +
                                                            "}"+
                                                        "]" +
                                                    "}," +
                                                    "\"valueQuantity\" : {" +
                                                        "\"value\" : "+diastole+"," +
                                                        "\"unit\" : \"mmHg\"," +
                                                        "\"system\" : \"http://unitsofmeasure.org\"," +
                                                        "\"code\" : \"mm[Hg]\"" +
                                                    "}" +
                                                "}"+
                                            "]" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvtensi","?,?,?,?,?","Observation Tensi",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.tensi,ifnull(satu_sehat_observationttvtensi.id_observation,'') as satu_sehat_observationttvtensi "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvtensi on satu_sehat_observationttvtensi.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvtensi.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvtensi.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvtensi.status='Ranap' where pemeriksaan_ranap.tensi<>'' and "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvtensi").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            arrSplit = rs.getString("tensi").split("/");
                            sistole="0";
                            try {
                                if(!arrSplit[0].equals("")){
                                    sistole=arrSplit[0];
                                }
                            } catch (Exception ef) {
                                sistole="0";
                            }
                            diastole="0";
                            try {
                                if(!arrSplit[1].equals("")){
                                    diastole=arrSplit[1];
                                }
                            } catch (Exception eg) {
                                diastole="0";
                            }
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"35094-2\"," +
                                                        "\"display\": \"Blood pressure panel\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\": \"Blood pressure systolic & diastolic\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Tensi di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"component\" : ["+
                                                "{" +
                                                    "\"code\" : {" +
                                                        "\"coding\" : ["+
                                                            "{" +
                                                                "\"system\" : \"http://loinc.org\"," +
                                                                "\"code\" : \"8480-6\"," +
                                                                "\"display\" : \"Systolic blood pressure\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"valueQuantity\" : {" +
                                                        "\"value\" : "+sistole+"," +
                                                        "\"unit\" : \"mmHg\"," +
                                                        "\"system\" : \"http://unitsofmeasure.org\"," +
                                                        "\"code\" : \"mm[Hg]\"" +
                                                    "}" +
                                                "}," +
                                                "{" +
                                                    "\"code\" : {" +
                                                        "\"coding\" : ["+
                                                            "{" +
                                                                "\"system\" : \"http://loinc.org\"," +
                                                                "\"code\" : \"8462-4\"," +
                                                                "\"display\" : \"Diastolic blood pressure\"" +
                                                            "}"+
                                                        "]" +
                                                    "}," +
                                                    "\"valueQuantity\" : {" +
                                                        "\"value\" : "+diastole+"," +
                                                        "\"unit\" : \"mmHg\"," +
                                                        "\"system\" : \"http://unitsofmeasure.org\"," +
                                                        "\"code\" : \"mm[Hg]\"" +
                                                    "}" +
                                                "}"+
                                            "]" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvtensi","?,?,?,?,?","Observation Tensi",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ez) {
                System.out.println("Notif : "+ez);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ex){
            System.out.println("Notifikasi : "+ex);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.tinggi,ifnull(satu_sehat_observationttvtb.id_observation,'') as satu_sehat_observationttvtb "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvtb on satu_sehat_observationttvtb.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvtb.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvtb.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvtb.status='Ralan' where pemeriksaan_ralan.tinggi<>'' and "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvtb").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"8302-2\"," +
                                                        "\"display\": \"Body height\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Tinggi Badan di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("tinggi").replaceAll(",",".")+"," +
                                                "\"unit\": \"centimeter\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"cm\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvtb","?,?,?,?,?","Observation TB",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ef) {
                System.out.println("Notif : "+ef);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.tinggi,ifnull(satu_sehat_observationttvtb.id_observation,'') as satu_sehat_observationttvtb "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvtb on satu_sehat_observationttvtb.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvtb.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvtb.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvtb.status='Ranap' where pemeriksaan_ranap.tinggi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvtb").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"8302-2\"," +
                                                        "\"display\": \"Body height\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Tinggi Badan di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("tinggi").replaceAll(",",".")+"," +
                                                "\"unit\": \"centimeter\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"cm\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvtb","?,?,?,?,?","Observation TB",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception eg){
                                TeksArea.append("Notifikasi Bridging : "+eg);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ef) {
                System.out.println("Notif : "+ef);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ex){
            System.out.println("Notifikasi : "+ex);
        }

        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.berat,ifnull(satu_sehat_observationttvbb.id_observation,'') as satu_sehat_observationttvbb "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvbb on satu_sehat_observationttvbb.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvbb.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvbb.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvbb.status='Ralan' where pemeriksaan_ralan.berat<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvbb").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"29463-7\"," +
                                                        "\"display\": \"Body Weight\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Berat Badan di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("berat").replaceAll(",",".")+"," +
                                                "\"unit\": \"kilogram\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"kg\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvbb","?,?,?,?,?","Observation BB",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,"+
                   "pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.berat,ifnull(satu_sehat_observationttvbb.id_observation,'') as satu_sehat_observationttvbb "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik left join satu_sehat_observationttvbb on satu_sehat_observationttvbb.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_observationttvbb.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_observationttvbb.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_observationttvbb.status='Ranap' where pemeriksaan_ranap.berat<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvbb").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"29463-7\"," +
                                                        "\"display\": \"Body Weight\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Berat Badan di Rawat Inap, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("berat").replaceAll(",",".")+"," +
                                                "\"unit\": \"kilogram\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"kg\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvbb","?,?,?,?,?","Observation BB",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,"+
                   "pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.lingkar_perut,ifnull(satu_sehat_observationttvlp.id_observation,'') as satu_sehat_observationttvlp "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik left join satu_sehat_observationttvlp on satu_sehat_observationttvlp.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_observationttvlp.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_observationttvlp.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_observationttvlp.status='Ralan' where pemeriksaan_ralan.lingkar_perut<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_observationttvlp").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"vital-signs\"," +
                                                            "\"display\": \"Vital Signs\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://loinc.org\"," +
                                                        "\"code\": \"8280-0\"," +
                                                        "\"display\": \"Waist Circumference at umbilicus by Tape measure\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Pemeriksaan Fisik Lingkar Perut di Rawat Jalan/IGD, Pasien "+rs.getString("nm_pasien")+" Pada Tanggal "+rs.getString("tgl_perawatan")+" Jam "+rs.getString("jam_rawat")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"valueQuantity\": {" +
                                                "\"value\": "+rs.getString("lingkar_perut").replaceAll(",",".")+"," +
                                                "\"unit\": \"centimeter\"," +
                                                "\"system\": \"http://unitsofmeasure.org\"," +
                                                "\"code\": \"cm\"" +
                                            "}" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observationttvlp","?,?,?,?,?","Observation LP",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    public void clinicalimpression(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,"+
                   "pemeriksaan_ralan.tgl_perawatan,pemeriksaan_ralan.jam_rawat,pemeriksaan_ralan.penilaian,"+
                   "pemeriksaan_ralan.keluhan,pemeriksaan_ralan.pemeriksaan,satu_sehat_condition.kd_penyakit,"+
                   "penyakit.nm_penyakit,satu_sehat_condition.id_condition,"+
                   "ifnull(satu_sehat_clinicalimpression.id_clinicalimpression,'') as satu_sehat_clinicalimpression "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   ""+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join satu_sehat_condition on satu_sehat_condition.no_rawat=reg_periksa.no_rawat and satu_sehat_condition.status='Ralan' "+
                   "inner join penyakit on penyakit.kd_penyakit=satu_sehat_condition.kd_penyakit "+
                   "inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik "+
                   "left join satu_sehat_clinicalimpression on satu_sehat_clinicalimpression.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_clinicalimpression.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan "+
                   "and satu_sehat_clinicalimpression.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "and satu_sehat_clinicalimpression.status='Ralan' where pemeriksaan_ralan.penilaian<>'' "+
                   "and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_clinicalimpression").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"ClinicalImpression\"," +
                                            "\"status\": \"completed\"," +
                                            "\"description\" : \""+rs.getString("keluhan")+", "+rs.getString("pemeriksaan").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"," +
                                            "\"subject\" : {"+
                                                "\"reference\" : \"Patient/"+idpasien+"\""+
                                            "},"+
                                            "\"encounter\" : { " +
                                                "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\""+
                                            "},"+
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"date\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"assessor\" : {"+
                                                "\"reference\" : \"Practitioner/"+idpraktisi+"\""+
                                            "},"+
                                            "\"summary\" : \""+rs.getString("penilaian").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\","+
                                            "\"finding\": [" +
                                                "{" +
                                                    "\"itemCodeableConcept\": {"+
                                                        "\"coding\": ["+
                                                            "{"+
                                                                "\"system\": \"http://hl7.org/fhir/sid/icd-10\","+
                                                                "\"code\": \""+rs.getString("kd_penyakit")+"\","+
                                                                "\"display\": \""+rs.getString("nm_penyakit")+"\""+
                                                            "}"+
                                                        "]"+
                                                    "},"+
                                                    "\"itemReference\": {"+
                                                        "\"reference\": \"Condition/"+rs.getString("id_condition")+"\""+
                                                    "}"+
                                                "}"+
                                            "],"+
                                            "\"prognosisCodeableConcept\": ["+
                                                "{"+
                                                    "\"coding\": ["+
                                                        "{"+
                                                            "\"system\": \"http://terminology.kemkes.go.id/CodeSystem/clinical-term\","+
                                                            "\"code\": \"PR000001\","+
                                                            "\"display\": \"Prognosis\""+
                                                        "}"+
                                                    "]"+
                                                "}"+
                                            "]"+
                                       "}";
                                TeksArea.append("URL : "+link+"/ClinicalImpression"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/ClinicalImpression", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_clinicalimpression","?,?,?,?,?","Clinical Impression",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.no_ktp,satu_sehat_encounter.id_encounter,pegawai.no_ktp as ktppraktisi,"+
                   "pemeriksaan_ranap.tgl_perawatan,pemeriksaan_ranap.jam_rawat,pemeriksaan_ranap.penilaian,"+
                   "pemeriksaan_ranap.keluhan,pemeriksaan_ranap.pemeriksaan,satu_sehat_condition.kd_penyakit,"+
                   "penyakit.nm_penyakit,satu_sehat_condition.id_condition,"+
                   "ifnull(satu_sehat_clinicalimpression.id_clinicalimpression,'') as satu_sehat_clinicalimpression "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   ""+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join satu_sehat_condition on satu_sehat_condition.no_rawat=reg_periksa.no_rawat and satu_sehat_condition.status='Ranap' "+
                   "inner join penyakit on penyakit.kd_penyakit=satu_sehat_condition.kd_penyakit "+
                   "inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik "+
                   "left join satu_sehat_clinicalimpression on satu_sehat_clinicalimpression.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_clinicalimpression.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_clinicalimpression.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "and satu_sehat_clinicalimpression.status='Ranap' where pemeriksaan_ranap.penilaian<>'' and "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_clinicalimpression").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"ClinicalImpression\"," +
                                            "\"status\": \"completed\"," +
                                            "\"description\" : \""+rs.getString("keluhan")+", "+rs.getString("pemeriksaan").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"," +
                                            "\"subject\" : {"+
                                                "\"reference\" : \"Patient/"+idpasien+"\""+
                                            "},"+
                                            "\"encounter\" : { " +
                                                "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\""+
                                            "},"+
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"date\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"assessor\" : {"+
                                                "\"reference\" : \"Practitioner/"+idpraktisi+"\""+
                                            "},"+
                                            "\"summary\" : \""+rs.getString("penilaian").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\","+
                                            "\"finding\": [" +
                                                "{" +
                                                    "\"itemCodeableConcept\": {"+
                                                        "\"coding\": ["+
                                                            "{"+
                                                                "\"system\": \"http://hl7.org/fhir/sid/icd-10\","+
                                                                "\"code\": \""+rs.getString("kd_penyakit")+"\","+
                                                                "\"display\": \""+rs.getString("nm_penyakit")+"\""+
                                                            "}"+
                                                        "]"+
                                                    "},"+
                                                    "\"itemReference\": {"+
                                                        "\"reference\": \"Condition/"+rs.getString("id_condition")+"\""+
                                                    "}"+
                                                "}"+
                                            "],"+
                                            "\"prognosisCodeableConcept\": ["+
                                                "{"+
                                                    "\"coding\": ["+
                                                        "{"+
                                                            "\"system\": \"http://terminology.kemkes.go.id/CodeSystem/clinical-term\","+
                                                            "\"code\": \"PR000001\","+
                                                            "\"display\": \"Prognosis\""+
                                                        "}"+
                                                    "]"+
                                                "}"+
                                            "]"+
                                       "}";
                                TeksArea.append("URL : "+link+"/ClinicalImpression"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/ClinicalImpression", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_clinicalimpression","?,?,?,?,?","Clinical Impression",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void vaksin(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.no_ktp,satu_sehat_encounter.id_encounter,satu_sehat_mapping_vaksin.vaksin_code,satu_sehat_mapping_vaksin.vaksin_system,"+
                   "satu_sehat_mapping_vaksin.kode_brng,satu_sehat_mapping_vaksin.vaksin_display,satu_sehat_mapping_vaksin.route_code,satu_sehat_mapping_vaksin.route_system,"+
                   "satu_sehat_mapping_vaksin.route_display,satu_sehat_mapping_vaksin.dose_quantity_code,satu_sehat_mapping_vaksin.dose_quantity_system,"+
                   "satu_sehat_mapping_vaksin.dose_quantity_unit,detail_pemberian_obat.no_batch,detail_pemberian_obat.tgl_perawatan,detail_pemberian_obat.jam,"+
                   "detail_pemberian_obat.jml,aturan_pakai.aturan,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,poliklinik.nm_poli,pegawai.no_ktp as ktppraktisi,"+
                   "ifnull(satu_sehat_immunization.id_immunization,'') as id_immunization,detail_pemberian_obat.no_faktur from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join detail_pemberian_obat on detail_pemberian_obat.no_rawat=reg_periksa.no_rawat "+
                   "inner join satu_sehat_mapping_vaksin on satu_sehat_mapping_vaksin.kode_brng=detail_pemberian_obat.kode_brng "+
                   "inner join aturan_pakai on aturan_pakai.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and aturan_pakai.jam=detail_pemberian_obat.jam and "+
                   "aturan_pakai.no_rawat=detail_pemberian_obat.no_rawat and aturan_pakai.kode_brng=detail_pemberian_obat.kode_brng "+
                   "inner join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=reg_periksa.kd_poli "+
                   "inner join poliklinik on poliklinik.kd_poli=satu_sehat_mapping_lokasi_ralan.kd_poli "+
                   "inner join pegawai on reg_periksa.kd_dokter=pegawai.nik "+
                   ""+
                   "left join satu_sehat_immunization on satu_sehat_immunization.no_rawat=detail_pemberian_obat.no_rawat and satu_sehat_immunization.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and "+
                   "satu_sehat_immunization.jam=detail_pemberian_obat.jam and satu_sehat_immunization.kode_brng=detail_pemberian_obat.kode_brng and "+
                   "satu_sehat_immunization.no_batch=detail_pemberian_obat.no_batch and satu_sehat_immunization.no_faktur=detail_pemberian_obat.no_faktur "+
                   "where detail_pemberian_obat.no_batch<>'' and "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_immunization").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Immunization\"," +
                                            "\"status\": \"completed\"," +
                                            "\"vaccineCode\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("vaksin_system")+"\"," +
                                                        "\"code\": \""+rs.getString("vaksin_code")+"\"," +
                                                        "\"display\": \""+rs.getString("vaksin_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"patient\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"occurrenceDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"+07:00"+"\"," +
                                            "\"expirationDate\": \""+Sequel.cariIsi("SELECT data_batch.tgl_kadaluarsa FROM data_batch WHERE data_batch.no_batch='"+rs.getString("no_batch")+"' and data_batch.kode_brng='"+rs.getString("kode_brng")+"' and data_batch.no_faktur='"+rs.getString("no_faktur")+"'")+"\"," +
                                            "\"recorded\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"+07:00"+"\"," +
                                            "\"primarySource\": true," +
                                            "\"location\": {" +
                                                "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                            "}," +
                                            "\"lotNumber\": \""+rs.getString("no_batch")+"\"," +
                                            "\"route\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("route_system")+"\"," +
                                                        "\"code\": \""+rs.getString("route_code")+"\"," +
                                                        "\"display\": \""+rs.getString("route_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"doseQuantity\": {" +
                                                "\"value\": "+rs.getString("jml")+"," +
                                                "\"unit\": \""+rs.getString("dose_quantity_unit")+"\"," +
                                                "\"system\": \""+rs.getString("dose_quantity_system")+"\"," +
                                                "\"code\": \""+rs.getString("dose_quantity_code")+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"function\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0443\"," +
                                                                "\"code\": \"AP\"," +
                                                                "\"display\": \"Administering Provider\"" +
                                                            "}" +
                                                        "]" +
                                                    "},"+
                                                    "\"actor\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                    "}" +
                                                "}" +
                                            "],"+
                                            "\"reasonCode\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.kemkes.go.id/CodeSystem/immunization-reason\"," +
                                                            "\"code\": \"IM-Program\"," +
                                                            "\"display\" : \"Imunisasi Program\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"protocolApplied\" : ["+
                                                "{"+
                                                    "\"doseNumberPositiveInt\" : "+rs.getString("aturan").replaceAll("[^0-9.]", "")+
                                                "}"+
                                            "]"+
                                        "}";
                                TeksArea.append("URL : "+link+"/Immunization"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Immunization", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_immunization","?,?,?,?,?,?,?","Imunisasi/Vaksin",7,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam"),rs.getString("kode_brng"),rs.getString("no_batch"),rs.getString("no_faktur"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.no_ktp,satu_sehat_encounter.id_encounter,satu_sehat_mapping_vaksin.vaksin_code,satu_sehat_mapping_vaksin.vaksin_system,"+
                   "satu_sehat_mapping_vaksin.kode_brng,satu_sehat_mapping_vaksin.vaksin_display,satu_sehat_mapping_vaksin.route_code,satu_sehat_mapping_vaksin.route_system,"+
                   "satu_sehat_mapping_vaksin.route_display,satu_sehat_mapping_vaksin.dose_quantity_code,satu_sehat_mapping_vaksin.dose_quantity_system,"+
                   "satu_sehat_mapping_vaksin.dose_quantity_unit,detail_pemberian_obat.no_batch,detail_pemberian_obat.tgl_perawatan,detail_pemberian_obat.jam,"+
                   "detail_pemberian_obat.jml,aturan_pakai.aturan,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,poliklinik.nm_poli,pegawai.no_ktp as ktppraktisi,"+
                   "ifnull(satu_sehat_immunization.id_immunization,'') as id_immunization,detail_pemberian_obat.no_faktur from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join detail_pemberian_obat on detail_pemberian_obat.no_rawat=reg_periksa.no_rawat "+
                   "inner join satu_sehat_mapping_vaksin on satu_sehat_mapping_vaksin.kode_brng=detail_pemberian_obat.kode_brng "+
                   "inner join aturan_pakai on aturan_pakai.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and aturan_pakai.jam=detail_pemberian_obat.jam and "+
                   "aturan_pakai.no_rawat=detail_pemberian_obat.no_rawat and aturan_pakai.kode_brng=detail_pemberian_obat.kode_brng "+
                   "inner join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=reg_periksa.kd_poli "+
                   "inner join poliklinik on poliklinik.kd_poli=satu_sehat_mapping_lokasi_ralan.kd_poli "+
                   "inner join pegawai on reg_periksa.kd_dokter=pegawai.nik "+
                   ""+
                   "left join satu_sehat_immunization on satu_sehat_immunization.no_rawat=detail_pemberian_obat.no_rawat and satu_sehat_immunization.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and "+
                   "satu_sehat_immunization.jam=detail_pemberian_obat.jam and satu_sehat_immunization.kode_brng=detail_pemberian_obat.kode_brng and "+
                   "satu_sehat_immunization.no_batch=detail_pemberian_obat.no_batch and satu_sehat_immunization.no_faktur=detail_pemberian_obat.no_faktur "+
                   "where detail_pemberian_obat.no_batch<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_immunization").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Immunization\"," +
                                            "\"status\": \"completed\"," +
                                            "\"vaccineCode\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("vaksin_system")+"\"," +
                                                        "\"code\": \""+rs.getString("vaksin_code")+"\"," +
                                                        "\"display\": \""+rs.getString("vaksin_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"patient\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"occurrenceDateTime\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"+07:00"+"\"," +
                                            "\"expirationDate\": \""+Sequel.cariIsi("SELECT data_batch.tgl_kadaluarsa FROM data_batch WHERE data_batch.no_batch='"+rs.getString("no_batch")+"' and data_batch.kode_brng='"+rs.getString("kode_brng")+"' and data_batch.no_faktur='"+rs.getString("no_faktur")+"'")+"\"," +
                                            "\"recorded\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"+07:00"+"\"," +
                                            "\"primarySource\": true," +
                                            "\"location\": {" +
                                                "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                            "}," +
                                            "\"lotNumber\": \""+rs.getString("no_batch")+"\"," +
                                            "\"route\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("route_system")+"\"," +
                                                        "\"code\": \""+rs.getString("route_code")+"\"," +
                                                        "\"display\": \""+rs.getString("route_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"doseQuantity\": {" +
                                                "\"value\": "+rs.getString("jml")+"," +
                                                "\"unit\": \""+rs.getString("dose_quantity_unit")+"\"," +
                                                "\"system\": \""+rs.getString("dose_quantity_system")+"\"," +
                                                "\"code\": \""+rs.getString("dose_quantity_code")+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"function\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0443\"," +
                                                                "\"code\": \"AP\"," +
                                                                "\"display\": \"Administering Provider\"" +
                                                            "}" +
                                                        "]" +
                                                    "},"+
                                                    "\"actor\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                    "}" +
                                                "}" +
                                            "],"+
                                            "\"reasonCode\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.kemkes.go.id/CodeSystem/immunization-reason\"," +
                                                            "\"code\": \"IM-Program\"," +
                                                            "\"display\" : \"Imunisasi Program\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"protocolApplied\" : ["+
                                                "{"+
                                                    "\"doseNumberPositiveInt\" : "+rs.getString("aturan").replaceAll("[^0-9.]", "")+
                                                "}"+
                                            "]"+
                                        "}";
                                TeksArea.append("URL : "+link+"/Immunization"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Immunization", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_immunization","?,?,?,?,?,?,?","Imunisasi/Vaksin",7,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam"),rs.getString("kode_brng"),rs.getString("no_batch"),rs.getString("no_faktur"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    public void prosedur(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,reg_periksa.status_lanjut,"+
                   "concat(reg_periksa.tgl_registrasi,'T',reg_periksa.jam_reg,'+07:00') as pulang,satu_sehat_encounter.id_encounter,prosedur_pasien.kode,icd9.deskripsi_panjang,"+
                   "ifnull(satu_sehat_procedure.id_procedure,'') as id_procedure from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join prosedur_pasien on prosedur_pasien.no_rawat=reg_periksa.no_rawat inner join icd9 on prosedur_pasien.kode=icd9.kode "+
                   "left join satu_sehat_procedure on satu_sehat_procedure.no_rawat=prosedur_pasien.no_rawat and satu_sehat_procedure.kode=prosedur_pasien.kode "+
                   "and satu_sehat_procedure.status=prosedur_pasien.status where "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_procedure").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Procedure\"," +
                                            "\"status\": \"completed\","+
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://snomed.info/sct\"," +
                                                        "\"code\": \"103693007\"," +
                                                        "\"display\": \"Diagnostic procedure\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\":\"Diagnostic procedure\""+
                                            "}," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://hl7.org/fhir/sid/icd-9-cm\"," +
                                                        "\"code\": \""+rs.getString("kode")+"\"," +
                                                        "\"display\": \""+rs.getString("deskripsi_panjang")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Prosedur kepada "+rs.getString("nm_pasien")+" selama kunjungan/dirawat dari tanggal "+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+" sampai "+rs.getString("pulang")+"\"" +
                                            "}," +
                                            "\"performedPeriod\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\","+
                                                "\"end\": \""+rs.getString("pulang")+"\""+
                                            "}"+
                                        "}";
                                TeksArea.append("URL : "+link+"/Procedure"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Procedure", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_procedure","?,?,?,?","Prosedur",4,new String[]{
                                        rs.getString("no_rawat"),rs.getString("kode"),rs.getString("status_lanjut"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,reg_periksa.status_lanjut,"+
                   "concat(reg_periksa.tgl_registrasi,'T',reg_periksa.jam_reg,'+07:00') as pulang,satu_sehat_encounter.id_encounter,prosedur_pasien.kode,icd9.deskripsi_panjang,"+
                   "ifnull(satu_sehat_procedure.id_procedure,'') as id_procedure from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join prosedur_pasien on prosedur_pasien.no_rawat=reg_periksa.no_rawat inner join icd9 on prosedur_pasien.kode=icd9.kode "+
                   "left join satu_sehat_procedure on satu_sehat_procedure.no_rawat=prosedur_pasien.no_rawat and satu_sehat_procedure.kode=prosedur_pasien.kode "+
                   "and satu_sehat_procedure.status=prosedur_pasien.status where "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_procedure").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Procedure\"," +
                                            "\"status\": \"completed\","+
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://snomed.info/sct\"," +
                                                        "\"code\": \"103693007\"," +
                                                        "\"display\": \"Diagnostic procedure\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\":\"Diagnostic procedure\""+
                                            "}," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://hl7.org/fhir/sid/icd-9-cm\"," +
                                                        "\"code\": \""+rs.getString("kode")+"\"," +
                                                        "\"display\": \""+rs.getString("deskripsi_panjang")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Prosedur kepada "+rs.getString("nm_pasien")+" selama kunjungan/dirawat dari tanggal "+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+" sampai "+rs.getString("pulang")+"\"" +
                                            "}," +
                                            "\"performedPeriod\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\","+
                                                "\"end\": \""+rs.getString("pulang")+"\""+
                                            "}"+
                                        "}";
                                TeksArea.append("URL : "+link+"/Procedure"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Procedure", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_procedure","?,?,?,?","Prosedur",4,new String[]{
                                        rs.getString("no_rawat"),rs.getString("kode"),rs.getString("status_lanjut"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void condition(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,reg_periksa.status_lanjut,concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) as pulang,"+
                   "satu_sehat_encounter.id_encounter,diagnosa_pasien.kd_penyakit,penyakit.nm_penyakit,ifnull(satu_sehat_condition.id_condition,'') as id_condition "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join diagnosa_pasien on diagnosa_pasien.no_rawat=reg_periksa.no_rawat "+
                   "inner join penyakit on diagnosa_pasien.kd_penyakit=penyakit.kd_penyakit left join satu_sehat_condition on satu_sehat_condition.no_rawat=diagnosa_pasien.no_rawat "+
                   "and satu_sehat_condition.kd_penyakit=diagnosa_pasien.kd_penyakit and satu_sehat_condition.status=diagnosa_pasien.status "+
                   "where "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_condition").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Condition\"," +
                                            "\"clinicalStatus\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/CodeSystem/condition-clinical\"," +
                                                        "\"code\": \"active\"," +
                                                        "\"display\": \"Active\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/condition-category\"," +
                                                            "\"code\": \"encounter-diagnosis\"," +
                                                            "\"display\": \"Encounter Diagnosis\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://hl7.org/fhir/sid/icd-10\"," +
                                                        "\"code\": \""+rs.getString("kd_penyakit")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_penyakit")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Diagnosa pasien "+rs.getString("nm_pasien")+" selama kunjungan/dirawat dari tanggal "+rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg")+" sampai "+rs.getString("pulang")+"\"" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Condition"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Condition", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_condition","?,?,?,?","Diagnosa",4,new String[]{
                                        rs.getString("no_rawat"),rs.getString("kd_penyakit"),rs.getString("status_lanjut"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,reg_periksa.status_lanjut,concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg) as pulang,"+
                   "satu_sehat_encounter.id_encounter,diagnosa_pasien.kd_penyakit,penyakit.nm_penyakit,ifnull(satu_sehat_condition.id_condition,'') as id_condition "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join diagnosa_pasien on diagnosa_pasien.no_rawat=reg_periksa.no_rawat "+
                   "inner join penyakit on diagnosa_pasien.kd_penyakit=penyakit.kd_penyakit left join satu_sehat_condition on satu_sehat_condition.no_rawat=diagnosa_pasien.no_rawat "+
                   "and satu_sehat_condition.kd_penyakit=diagnosa_pasien.kd_penyakit and satu_sehat_condition.status=diagnosa_pasien.status "+
                   "where "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_condition").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Condition\"," +
                                            "\"clinicalStatus\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/CodeSystem/condition-clinical\"," +
                                                        "\"code\": \"active\"," +
                                                        "\"display\": \"Active\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/condition-category\"," +
                                                            "\"code\": \"encounter-diagnosis\"," +
                                                            "\"display\": \"Encounter Diagnosis\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://hl7.org/fhir/sid/icd-10\"," +
                                                        "\"code\": \""+rs.getString("kd_penyakit")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_penyakit")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Diagnosa pasien "+rs.getString("nm_pasien")+" selama kunjungan/dirawat dari tanggal "+rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg")+" sampai "+rs.getString("pulang")+"\"" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Condition"+"\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Condition", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_condition","?,?,?,?","Diagnosa",4,new String[]{
                                        rs.getString("no_rawat"),rs.getString("kd_penyakit"),rs.getString("status_lanjut"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void dietgizi(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,catatan_adime_gizi.instruksi,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,catatan_adime_gizi.tanggal,"+
                   "ifnull(satu_sehat_diet.id_diet,'') as satu_sehat_diet "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   ""+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join catatan_adime_gizi on catatan_adime_gizi.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on catatan_adime_gizi.nip=pegawai.nik "+
                   "left join satu_sehat_diet on satu_sehat_diet.no_rawat=catatan_adime_gizi.no_rawat "+
                   "and satu_sehat_diet.tanggal=catatan_adime_gizi.tanggal "+
                   "where catatan_adime_gizi.instruksi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText()+" ");
                ps.setString(2,Tanggal2.getText()+" ");
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_diet").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\" : \"Composition\"," +
                                            "\"identifier\" : {" +
                                                "\"system\" : \"http://sys-ids.kemkes.go.id/composition/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"value\" : \""+rs.getString("no_rawat")+"\"" +
                                            "}," +
                                            "\"status\" : \"final\"," +
                                            "\"type\" : {" +
                                                "\"coding\" : [" +
                                                    "{" +
                                                        "\"system\" : \"http://loinc.org\"," +
                                                        "\"code\" : \"18842-5\"," +
                                                        "\"display\" : \"Discharge summary\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"category\" : [" +
                                                "{" +
                                                    "\"coding\" : [" +
                                                        "{" +
                                                            "\"system\" : \"http://loinc.org\"," +
                                                            "\"code\" : \"LP173421-1\"," +
                                                            "\"display\" : \"Report\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"subject\" : {" +
                                                "\"reference\" : \"Patient/"+idpasien+"\"," +
                                                "\"display\" : \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\" : {" +
                                                "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\","+
                                                "\"display\" : \"Kunjungan "+rs.getString("nm_pasien")+" pada tanggal "+rs.getString("tgl_registrasi")+" dengan nomor kunjungan "+rs.getString("no_rawat")+"\""+
                                            "}," +
                                            "\"date\" : \""+rs.getString("tanggal").replaceAll(" ","T")+"01+07:00\" ," +
                                            "\"author\" : [" +
                                                "{" +
                                                    "\"reference\" : \"Practitioner/"+idpraktisi+"\"," +
                                                    "\"display\" : \""+rs.getString("nama")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"title\" : \"Modul Gizi\"," +
                                            "\"custodian\" : {" +
                                                "\"reference\" : \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"section\" : [" +
                                                "{" +
                                                    "\"code\" : {" +
                                                        "\"coding\" : [" +
                                                            "{" +
                                                                "\"system\" : \"http://loinc.org\"," +
                                                                "\"code\" : \"42344-2\" ," +
                                                                "\"display\" : \"Discharge diet (narrative)\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"text\" : {" +
                                                        "\"status\" : \"additional\"," +
                                                        "\"div\" : \""+rs.getString("instruksi").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Composition");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Composition", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diet","?,?,?","Diet/Gizi",3,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tanggal"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,catatan_adime_gizi.instruksi,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,catatan_adime_gizi.tanggal,"+
                   "ifnull(satu_sehat_diet.id_diet,'') as satu_sehat_diet "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   ""+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join catatan_adime_gizi on catatan_adime_gizi.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on catatan_adime_gizi.nip=pegawai.nik "+
                   "left join satu_sehat_diet on satu_sehat_diet.no_rawat=catatan_adime_gizi.no_rawat "+
                   "and satu_sehat_diet.tanggal=catatan_adime_gizi.tanggal "+
                   "where catatan_adime_gizi.instruksi<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText()+" ");
                ps.setString(2,Tanggal2.getText()+" ");
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_diet").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\" : \"Composition\" ," +
                                            "\"identifier\" : {" +
                                                "\"system\" : \"http://sys-ids.kemkes.go.id/composition/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"value\" : \""+rs.getString("no_rawat")+"\"" +
                                            "}," +
                                            "\"status\" : \"final\"," +
                                            "\"type\" : {" +
                                                "\"coding\" : [" +
                                                    "{" +
                                                        "\"system\" : \"http://loinc.org\" ," +
                                                        "\"code\" : \"18842-5\" ," +
                                                        "\"display\" : \"Discharge summary\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"category\" : [" +
                                                "{" +
                                                    "\"coding\" : [" +
                                                        "{" +
                                                            "\"system\" : \"http://loinc.org\" ," +
                                                            "\"code\" : \"LP173421-1\"," +
                                                            "\"display\" : \"Report\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"subject\" : {" +
                                                "\"reference\" : \"Patient/"+idpasien+"\" ," +
                                                "\"display\" : \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\" : {" +
                                                "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\","+
                                                "\"display\" : \"Kunjungan "+rs.getString("nm_pasien")+" pada tanggal "+rs.getString("tgl_registrasi")+" dengan nomor kunjungan "+rs.getString("no_rawat")+"\""+
                                            "}," +
                                            "\"date\" : \""+rs.getString("tanggal").replaceAll(" ","T")+"01+07:00\"," +
                                            "\"author\" : [" +
                                                "{" +
                                                    "\"reference\" : \"Practitioner/"+idpraktisi+"\"," +
                                                    "\"display\" : \""+rs.getString("nama")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"title\" : \"Modul Gizi\"," +
                                            "\"custodian\" : {" +
                                                "\"reference\" : \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"section\" : [" +
                                                "{" +
                                                    "\"code\" : {" +
                                                        "\"coding\" : [" +
                                                            "{" +
                                                                "\"system\" : \"http://loinc.org\"," +
                                                                "\"code\" : \"42344-2\" ," +
                                                                "\"display\" : \"Discharge diet (narrative)\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"text\" : {" +
                                                        "\"status\" : \"additional\" ," +
                                                        "\"div\" : \""+rs.getString("instruksi").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Composition");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Composition", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diet","?,?,?","Diet/Gizi",3,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tanggal"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    // [juli] NutritionOrder (17 Nov 2026) — port dari bridging.SatuSehatKirimNutritionOrder (app utama).
    // Satu NutritionOrder per pasien per TANGGAL DIET (detail_beri_diet). Filter memakai tanggal diet,
    // BUKAN tgl_registrasi: pasien ranap lama tidak akan pernah masuk rentang tgl_registrasi.
    // orderer = DPJP ranap (opsional, sama dengan app); tanggal kunci "yyyy-MM-dd 07:00:00" sama dengan app,
    // jadi app & service saling mengenali yang sudah terkirim (tabel satu_sehat_nutritionorder).
    private void nutritionorder(){
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,"+
                   "ifnull(pegawai.nama,ifnull(dokter.nm_dokter,'-')) as nama,ifnull(pegawai.no_ktp,'') as ktppraktisi,"+
                   "concat(dbd_dates.tanggal,' 07:00:00') as tanggal "+
                   "from (select distinct no_rawat,tanggal from detail_beri_diet where tanggal between ? and ?) dbd_dates "+
                   "inner join reg_periksa on reg_periksa.no_rawat=dbd_dates.no_rawat "+
                   "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "left join (select no_rawat,min(kd_dokter) as kd_dokter from dpjp_ranap group by no_rawat) dpjp on dpjp.no_rawat=reg_periksa.no_rawat "+
                   "left join dokter on dokter.kd_dokter=dpjp.kd_dokter "+
                   "left join pegawai on pegawai.nik=dpjp.kd_dokter "+
                   "left join satu_sehat_nutritionorder sno on sno.no_rawat=dbd_dates.no_rawat and date(sno.tanggal)=dbd_dates.tanggal "+
                   "where sno.id_nutritionorder is null "+
                   "order by dbd_dates.tanggal,reg_periksa.no_rawat");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    String noRawat = rs.getString("no_rawat");
                    String tanggalKey = rs.getString("tanggal");
                    if(rs.getString("no_ktp").trim().equals("")||rs.getString("id_encounter").trim().equals("")){
                        continue; // tanpa NIK / Encounter belum terkirim -> tunggu siklus berikutnya
                    }
                    try {
                        String ktpPraktisi = rs.getString("ktppraktisi").trim();
                        idpraktisi = (ktpPraktisi.equals("")||ktpPraktisi.equals("-")) ? "" : cekViaSatuSehat.tampilIDParktisi(ktpPraktisi);
                        idpasien = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),noRawat);
                        if(idpasien==null||idpasien.trim().equals("")){
                            TeksArea.append("NutritionOrder dilewati No.Rawat "+noRawat+" (pasien belum terdaftar SatuSehat)\n");
                            continue;
                        }
                        String oralDiet = nutritionOralDiet(noRawat, tanggalKey.substring(0,10));
                        if(oralDiet.equals("")){
                            // FHIR NutritionOrder wajib berisi oralDiet/supplement/enteralFormula
                            TeksArea.append("NutritionOrder dilewati No.Rawat "+noRawat+" tgl "+tanggalKey.substring(0,10)+" (diet belum dimapping, tanpa jam & instruksi ADIME)\n");
                            continue;
                        }
                        try{
                            headers = new HttpHeaders();
                            headers.setContentType(MediaType.APPLICATION_JSON);
                            headers.add("Authorization", "Bearer "+token);
                            String orderer = (idpraktisi==null||idpraktisi.equals("")) ? "" :
                                    ",\"orderer\":{\"reference\":\"Practitioner/"+idpraktisi+"\",\"display\":\""+jsonEscape(rs.getString("nama"))+"\"}";
                            json = "{"+
                                        "\"resourceType\":\"NutritionOrder\","+
                                        "\"status\":\"active\","+
                                        "\"intent\":\"order\","+
                                        "\"patient\":{\"reference\":\"Patient/"+idpasien+"\",\"display\":\""+jsonEscape(rs.getString("nm_pasien"))+"\"},"+
                                        "\"encounter\":{\"reference\":\"Encounter/"+rs.getString("id_encounter")+"\"},"+
                                        "\"dateTime\":\""+tanggalKey.replaceAll(" ","T")+"+07:00\""+
                                        orderer+
                                        ","+oralDiet+
                                   "}";
                            TeksArea.append("URL : "+link+"/NutritionOrder");
                            currentIdentifier = noRawat;
                            TeksArea.append("Request JSON : "+json);
                            requestEntity = new HttpEntity(json,headers);
                            json=api.getRest().exchange(link+"/NutritionOrder", HttpMethod.POST, requestEntity, String.class).getBody();
                            Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                            TeksArea.append("Result JSON : "+json);
                            root = mapper.readTree(json);
                            response = root.path("id");
                            trackResult(response, root);
                            if(!response.asText().equals("")){
                                Sequel.menyimpan2("satu_sehat_nutritionorder","?,?,?","NutritionOrder",3,new String[]{
                                    noRawat,tanggalKey,response.asText()
                                });
                            }
                        }catch(Exception e){
                            TeksArea.append("Notifikasi Bridging : "+e+(e instanceof org.springframework.web.client.HttpStatusCodeException?" "+((org.springframework.web.client.HttpStatusCodeException)e).getResponseBodyAsString():""));
                        }
                    } catch (Exception e) {
                        System.out.println("Notifikasi : "+e);
                    }
                }
            } catch (Exception e) {
                System.out.println("Notif NutritionOrder : "+e);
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
    }

    // [juli] Fragmen "oralDiet":{...} untuk NutritionOrder — sama dengan getOralDietBlock() app utama:
    // type/texture dari satu_sehat_mapping_diet, schedule dari jam_diet_pasien (HH:mm:ss),
    // instruction dari catatan_adime_gizi (ADIME terakhir sebelum/pada tanggal diet). "" bila semuanya kosong.
    private String nutritionOralDiet(String noRawat, String dateOnly) {
        String instruksi = "";
        try (PreparedStatement psA = koneksi.prepareStatement(
                "select instruksi from catatan_adime_gizi where no_rawat=? and ifnull(instruksi,'')<>'' "+
                "order by (date(tanggal)<=?) desc, abs(datediff(date(tanggal),?)) asc, tanggal desc limit 1")) {
            psA.setString(1, noRawat);
            psA.setString(2, dateOnly);
            psA.setString(3, dateOnly);
            try (ResultSet rsA = psA.executeQuery()) {
                if (rsA.next() && rsA.getString(1) != null) instruksi = rsA.getString(1).trim();
            }
        } catch (Exception e) {
            System.out.println("Notif instruksi ADIME : " + e);
        }
        StringBuilder types = new StringBuilder(), texture = new StringBuilder(), times = new StringBuilder();
        java.util.Set<String> sudahDiet = new java.util.HashSet<>(), sudahJam = new java.util.HashSet<>();
        try (PreparedStatement ps2 = koneksi.prepareStatement(
                "select distinct dbd.kd_diet,dbd.waktu,ifnull(m.snomed_code,'') as snomed_code,ifnull(m.snomed_display,'') as snomed_display,"+
                "ifnull(m.code_system,'http://snomed.info/sct') as code_system,ifnull(m.jenis,'type') as jenis,d.nama_diet,ifnull(jdp.jam,'') as jam "+
                "from detail_beri_diet dbd inner join diet d on d.kd_diet=dbd.kd_diet "+
                "left join satu_sehat_mapping_diet m on m.kd_diet=dbd.kd_diet "+
                "left join jam_diet_pasien jdp on jdp.waktu=dbd.waktu "+
                "where dbd.no_rawat=? and dbd.tanggal=? order by jdp.jam")) {
            ps2.setString(1, noRawat);
            ps2.setString(2, dateOnly);
            try (ResultSet rs2 = ps2.executeQuery()) {
                while (rs2.next()) {
                    String kode = rs2.getString("snomed_code");
                    if (!kode.equals("") && sudahDiet.add(rs2.getString("kd_diet"))) {
                        String cc = "{\"coding\":[{\"system\":\""+jsonEscape(rs2.getString("code_system"))+"\",\"code\":\""+jsonEscape(kode)+"\","+
                                "\"display\":\""+jsonEscape(rs2.getString("snomed_display"))+"\"}],\"text\":\""+jsonEscape(rs2.getString("nama_diet"))+"\"}";
                        if ("texture".equalsIgnoreCase(rs2.getString("jenis"))) {
                            if (texture.length() > 0) texture.append(",");
                            texture.append("{\"modifier\":").append(cc).append("}");
                        } else {
                            if (types.length() > 0) types.append(",");
                            types.append(cc);
                        }
                    }
                    String jamDiet = rs2.getString("jam");
                    if (!jamDiet.equals("")) {
                        // FHIR time wajib HH:mm:ss; jam_diet_pasien biasanya "HH:mm"
                        String j = jamDiet.length() == 5 ? jamDiet + ":00" : (jamDiet.length() == 4 ? "0" + jamDiet + ":00" : jamDiet);
                        if (sudahJam.add(j)) {
                            if (times.length() > 0) times.append(",");
                            times.append("\"").append(jsonEscape(j)).append("\"");
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif oralDiet NutritionOrder : " + e);
        }
        java.util.List<String> bagian = new java.util.ArrayList<>();
        if (types.length() > 0) bagian.add("\"type\":[" + types + "]");
        if (texture.length() > 0) bagian.add("\"texture\":[" + texture + "]");
        if (times.length() > 0) bagian.add("\"schedule\":[{\"repeat\":{\"timeOfDay\":[" + times + "]}}]");
        if (!instruksi.equals("")) bagian.add("\"instruction\":\"" + jsonEscape(instruksi) + "\"");
        return bagian.isEmpty() ? "" : "\"oralDiet\":{" + String.join(",", bagian) + "}";
    }

    private void medication(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,databarang.status,"+
                   "satu_sehat_mapping_obat.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,"+
                   "satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,ifnull(satu_sehat_medication.id_medication,'') as id_medication "+
                   "from satu_sehat_mapping_obat inner join databarang on satu_sehat_mapping_obat.kode_brng=databarang.kode_brng "+
                   "left join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "order by satu_sehat_mapping_obat.obat_display");
            try {
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if(!rs.getString("id_medication").equals("")){
                        try{
                            headers = new HttpHeaders();
                            headers.setContentType(MediaType.APPLICATION_JSON);
                            headers.add("Authorization", "Bearer "+token);
                            json = "{" +
                                        "\"resourceType\": \"Medication\"," +
                                        "\"id\": \""+rs.getString("id_medication")+"\"," +
                                        "\"meta\": {" +
                                            "\"profile\": [" +
                                                "\"https://fhir.kemkes.go.id/r4/StructureDefinition/Medication\"" +
                                            "]" +
                                        "}," +
                                        "\"identifier\": [" +
                                            "{" +
                                                "\"system\" : \"http://sys-ids.kemkes.go.id/medication/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"use\": \"official\"," +
                                                "\"value\" : \""+rs.getString("kode_brng")+"\"" +
                                            "}" +
                                        "]," +
                                        "\"code\": {" +
                                            "\"coding\": [" +
                                                "{" +
                                                    "\"system\": \""+rs.getString("obat_system")+"\"," +
                                                    "\"code\": \""+rs.getString("obat_code")+"\"," +
                                                    "\"display\": \""+rs.getString("obat_display")+"\"" +
                                                "}" +
                                            "]" +
                                        "}," +
                                        "\"status\": \""+rs.getString("status").replaceAll("0","inactive").replaceAll("1","active")+"\"," +
                                        "\"form\": {" +
                                            "\"coding\": [" +
                                                "{" +
                                                    "\"system\": \""+rs.getString("form_system")+"\"," +
                                                    "\"code\": \""+rs.getString("form_code")+"\"," +
                                                    "\"display\": \""+rs.getString("form_display")+"\"" +
                                                "}" +
                                            "]" +
                                        "}," +
                                        "\"extension\": [" +
                                            "{" +
                                                "\"url\": \"https://fhir.kemkes.go.id/r4/StructureDefinition/MedicationType\"," +
                                                    "\"valueCodeableConcept\": {" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.kemkes.go.id/CodeSystem/medication-type\"," +
                                                            "\"code\": \"NC\"," +
                                                            "\"display\": \"Non-compound\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "}" +
                                        "]" +
                                    "}";
                            TeksArea.append("URL : "+link+"/Medication/"+rs.getString("id_medication"));
                            currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                            requestEntity = new HttpEntity(json,headers);
                            json=api.getRest().exchange(link+"/Medication/"+rs.getString("id_medication"), HttpMethod.PUT, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                            TeksArea.append("Result JSON : "+json);
                        }catch(Exception e){
                            TeksArea.append("Notifikasi Bridging : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void medicationrequest(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        String[] arrSplit = null;
        String signa1 = "1";
        String signa2 = "1";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_peresepan,resep_obat.jam_peresepan,resep_dokter.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter.aturan_pakai,resep_dokter.no_resep,ifnull(satu_sehat_medicationrequest.id_medicationrequest,'') as id_medicationrequest "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join pegawai on resep_obat.kd_dokter=pegawai.nik "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter on resep_dokter.no_resep=resep_obat.no_resep "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationrequest on satu_sehat_medicationrequest.no_resep=resep_dokter.no_resep and satu_sehat_medicationrequest.kode_brng=resep_dokter.kode_brng "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_medicationrequest").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"\"" +
                                                "}," +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription-item/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("kode_brng")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/medicationrequest-category\"," +
                                                            "\"code\": \"outpatient\"," +
                                                            "\"display\": \"Outpatient\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"authoredOn\": \""+rs.getString("tgl_peresepan")+"T"+rs.getString("jam_peresepan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"dosageInstruction\": [" +
                                                "{" +
                                                    "\"sequence\": 1," +
                                                    "\"patientInstruction\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dispenseRequest\": {" +
                                                "\"quantity\": {" +
                                                    "\"value\": "+rs.getString("jml")+"," +
                                                    "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                    "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                    "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                "}," +
                                                "\"performer\": {" +
                                                    "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                                "}" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationrequest","?,?,?","Obat/Alkes",3,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_peresepan,resep_obat.jam_peresepan,resep_dokter.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter.aturan_pakai,resep_dokter.no_resep,ifnull(satu_sehat_medicationrequest.id_medicationrequest,'') as id_medicationrequest "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join pegawai on resep_obat.kd_dokter=pegawai.nik "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter on resep_dokter.no_resep=resep_obat.no_resep "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationrequest on satu_sehat_medicationrequest.no_resep=resep_dokter.no_resep and satu_sehat_medicationrequest.kode_brng=resep_dokter.kode_brng "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_medicationrequest").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"\"" +
                                                "}," +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription-item/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("kode_brng")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/medicationrequest-category\"," +
                                                            "\"code\": \"inpatient\"," +
                                                            "\"display\": \"Inpatient\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"authoredOn\": \""+rs.getString("tgl_peresepan")+"T"+rs.getString("jam_peresepan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"dosageInstruction\": [" +
                                                "{" +
                                                    "\"sequence\": 1," +
                                                    "\"patientInstruction\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dispenseRequest\": {" +
                                                "\"quantity\": {" +
                                                    "\"value\": "+rs.getString("jml")+"," +
                                                    "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                    "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                    "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                "}," +
                                                "\"performer\": {" +
                                                    "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                                "}" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationrequest","?,?,?","Obat/Alkes",3,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter_racikan_detail.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_peresepan,resep_obat.jam_peresepan,resep_dokter_racikan_detail.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter_racikan.aturan_pakai,resep_dokter_racikan.no_resep,ifnull(satu_sehat_medicationrequest_racikan.id_medicationrequest,'') as id_medicationrequest, "+
                   "resep_dokter_racikan_detail.no_racik from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join pegawai on resep_obat.kd_dokter=pegawai.nik "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter_racikan on resep_dokter_racikan.no_resep=resep_obat.no_resep "+
                   "inner join resep_dokter_racikan_detail on resep_dokter_racikan_detail.no_resep=resep_dokter_racikan.no_resep and resep_dokter_racikan_detail.no_racik=resep_dokter_racikan.no_racik "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter_racikan_detail.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationrequest_racikan on satu_sehat_medicationrequest_racikan.no_resep=resep_dokter_racikan_detail.no_resep and "+
                   "satu_sehat_medicationrequest_racikan.kode_brng=resep_dokter_racikan_detail.kode_brng and satu_sehat_medicationrequest_racikan.no_racik=resep_dokter_racikan_detail.no_racik "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_medicationrequest").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"\"" +
                                                "}," +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription-item/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("kode_brng")+"-"+rs.getString("no_racik")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/medicationrequest-category\"," +
                                                            "\"code\": \"outpatient\"," +
                                                            "\"display\": \"Outpatient\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"authoredOn\": \""+rs.getString("tgl_peresepan")+"T"+rs.getString("jam_peresepan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"dosageInstruction\": [" +
                                                "{" +
                                                    "\"sequence\": 1," +
                                                    "\"patientInstruction\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dispenseRequest\": {" +
                                                "\"quantity\": {" +
                                                    "\"value\": "+rs.getString("jml")+"," +
                                                    "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                    "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                    "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                "}," +
                                                "\"performer\": {" +
                                                    "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                                "}" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationrequest_racikan","?,?,?,?","Obat/Alkes",4,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),rs.getString("no_racik"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter_racikan_detail.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_peresepan,resep_obat.jam_peresepan,resep_dokter_racikan_detail.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter_racikan.aturan_pakai,resep_dokter_racikan.no_resep,ifnull(satu_sehat_medicationrequest_racikan.id_medicationrequest,'') as id_medicationrequest, "+
                   "resep_dokter_racikan_detail.no_racik from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join pegawai on resep_obat.kd_dokter=pegawai.nik "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter_racikan on resep_dokter_racikan.no_resep=resep_obat.no_resep "+
                   "inner join resep_dokter_racikan_detail on resep_dokter_racikan_detail.no_resep=resep_dokter_racikan.no_resep and resep_dokter_racikan_detail.no_racik=resep_dokter_racikan.no_racik "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter_racikan_detail.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationrequest_racikan on satu_sehat_medicationrequest_racikan.no_resep=resep_dokter_racikan_detail.no_resep and "+
                   "satu_sehat_medicationrequest_racikan.kode_brng=resep_dokter_racikan_detail.kode_brng and satu_sehat_medicationrequest_racikan.no_racik=resep_dokter_racikan_detail.no_racik "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_medicationrequest").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"\"" +
                                                "}," +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription-item/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("kode_brng")+"-"+rs.getString("no_racik")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/medicationrequest-category\"," +
                                                            "\"code\": \"inpatient\"," +
                                                            "\"display\": \"Inpatient\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"authoredOn\": \""+rs.getString("tgl_peresepan")+"T"+rs.getString("jam_peresepan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"dosageInstruction\": [" +
                                                "{" +
                                                    "\"sequence\": 1," +
                                                    "\"patientInstruction\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dispenseRequest\": {" +
                                                "\"quantity\": {" +
                                                    "\"value\": "+rs.getString("jml")+"," +
                                                    "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                    "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                    "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                "}," +
                                                "\"performer\": {" +
                                                    "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                                "}" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationrequest_racikan","?,?,?,?","Obat/Alkes",4,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),rs.getString("no_racik"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void medicationdispense(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        String[] arrSplit = null;
        String signa1 = "1";
        String signa2 = "1";
        String idrequest = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "detail_pemberian_obat.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_peresepan,resep_obat.jam_peresepan,detail_pemberian_obat.jml,satu_sehat_medication.id_medication,"+
                   "aturan_pakai.aturan,resep_obat.no_resep,ifnull(satu_sehat_medicationdispense.id_medicationdispanse,'') as id_medicationdispanse,detail_pemberian_obat.no_batch,"+
                   "detail_pemberian_obat.no_faktur,detail_pemberian_obat.tgl_perawatan,detail_pemberian_obat.jam,satu_sehat_mapping_lokasi_depo_farmasi.id_lokasi_satusehat,"+
                   "bangsal.nm_bangsal from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join pegawai on resep_obat.kd_dokter=pegawai.nik "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join detail_pemberian_obat on detail_pemberian_obat.no_rawat=resep_obat.no_rawat and "+
                   "detail_pemberian_obat.tgl_perawatan=resep_obat.tgl_perawatan and detail_pemberian_obat.jam=resep_obat.jam "+
                   "inner join aturan_pakai on detail_pemberian_obat.no_rawat=aturan_pakai.no_rawat and "+
                   "detail_pemberian_obat.tgl_perawatan=aturan_pakai.tgl_perawatan and detail_pemberian_obat.jam=aturan_pakai.jam and "+
                   "detail_pemberian_obat.kode_brng=aturan_pakai.kode_brng "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=detail_pemberian_obat.kode_brng "+
                   "inner join bangsal on bangsal.kd_bangsal=detail_pemberian_obat.kd_bangsal "+
                   "inner join satu_sehat_mapping_lokasi_depo_farmasi on satu_sehat_mapping_lokasi_depo_farmasi.kd_bangsal=bangsal.kd_bangsal "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationdispense on satu_sehat_medicationdispense.no_rawat=detail_pemberian_obat.no_rawat and "+
                   "satu_sehat_medicationdispense.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and "+
                   "satu_sehat_medicationdispense.jam=detail_pemberian_obat.jam and "+
                   "satu_sehat_medicationdispense.kode_brng=detail_pemberian_obat.kode_brng and "+
                   "satu_sehat_medicationdispense.no_batch=detail_pemberian_obat.no_batch and "+
                   "satu_sehat_medicationdispense.no_faktur=detail_pemberian_obat.no_faktur "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_medicationdispanse").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idrequest=Sequel.cariIsi("select satu_sehat_medicationrequest.id_medicationrequest from satu_sehat_medicationrequest where satu_sehat_medicationrequest.no_resep='"+rs.getString("no_resep")+"' and satu_sehat_medicationrequest.kode_brng='"+rs.getString("kode_brng")+"'");
                            arrSplit = rs.getString("aturan").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationDispense\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"\"" +
                                                "}," +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription-item/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("kode_brng")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/fhir/CodeSystem/medicationdispense-category\"," +
                                                        "\"code\": \"outpatient\"," +
                                                        "\"display\": \"Outpatient\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"context\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"actor\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "],"+
                                            "\"location\": {" +
                                                "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                "\"display\": \""+rs.getString("nm_bangsal")+"\"" +
                                            "},"+
                                            (idrequest.equals("")?"":
                                                "\"authorizingPrescription\": [{" +
                                                    "\"reference\": \"MedicationRequest/"+idrequest+"\"" +
                                                "}],"
                                            )+
                                            "\"quantity\": {" +
                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                "\"code\": \""+rs.getString("denominator_code")+"\"," +
                                                "\"value\": "+rs.getString("jml")+
                                            "}," +
                                            "\"whenPrepared\": \""+rs.getString("tgl_peresepan")+"T"+rs.getString("jam_peresepan")+"Z\"," +
                                            "\"whenHandedOver\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"Z\","+
                                            "\"dosageInstruction\": [" +
                                                "{" +
                                                    "\"sequence\": 1," +
                                                    "\"text\": \""+rs.getString("aturan")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationDispense");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationDispense", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                   Sequel.menyimpan2("satu_sehat_medicationdispense","?,?,?,?,?,?,?","Obat/Alkes",7,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam"),rs.getString("kode_brng"),rs.getString("no_batch"),rs.getString("no_faktur"),response.asText()
                                   });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "detail_pemberian_obat.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_peresepan,resep_obat.jam_peresepan,detail_pemberian_obat.jml,satu_sehat_medication.id_medication,"+
                   "aturan_pakai.aturan,resep_obat.no_resep,ifnull(satu_sehat_medicationdispense.id_medicationdispanse,'') as id_medicationdispanse,detail_pemberian_obat.no_batch,"+
                   "detail_pemberian_obat.no_faktur,detail_pemberian_obat.tgl_perawatan,detail_pemberian_obat.jam,satu_sehat_mapping_lokasi_depo_farmasi.id_lokasi_satusehat,"+
                   "bangsal.nm_bangsal from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join pegawai on resep_obat.kd_dokter=pegawai.nik "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join detail_pemberian_obat on detail_pemberian_obat.no_rawat=resep_obat.no_rawat and "+
                   "detail_pemberian_obat.tgl_perawatan=resep_obat.tgl_perawatan and detail_pemberian_obat.jam=resep_obat.jam "+
                   "inner join aturan_pakai on detail_pemberian_obat.no_rawat=aturan_pakai.no_rawat and "+
                   "detail_pemberian_obat.tgl_perawatan=aturan_pakai.tgl_perawatan and detail_pemberian_obat.jam=aturan_pakai.jam and "+
                   "detail_pemberian_obat.kode_brng=aturan_pakai.kode_brng "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=detail_pemberian_obat.kode_brng "+
                   "inner join bangsal on bangsal.kd_bangsal=detail_pemberian_obat.kd_bangsal "+
                   "inner join satu_sehat_mapping_lokasi_depo_farmasi on satu_sehat_mapping_lokasi_depo_farmasi.kd_bangsal=bangsal.kd_bangsal "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationdispense on satu_sehat_medicationdispense.no_rawat=detail_pemberian_obat.no_rawat and "+
                   "satu_sehat_medicationdispense.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and "+
                   "satu_sehat_medicationdispense.jam=detail_pemberian_obat.jam and "+
                   "satu_sehat_medicationdispense.kode_brng=detail_pemberian_obat.kode_brng and "+
                   "satu_sehat_medicationdispense.no_batch=detail_pemberian_obat.no_batch and "+
                   "satu_sehat_medicationdispense.no_faktur=detail_pemberian_obat.no_faktur "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+"");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_medicationdispanse").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idrequest=Sequel.cariIsi("select satu_sehat_medicationrequest.id_medicationrequest from satu_sehat_medicationrequest where satu_sehat_medicationrequest.no_resep='"+rs.getString("no_resep")+"' and satu_sehat_medicationrequest.kode_brng='"+rs.getString("kode_brng")+"'");
                            arrSplit = rs.getString("aturan").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationDispense\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"\"" +
                                                "}," +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/prescription-item/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("kode_brng")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/fhir/CodeSystem/medicationdispense-category\"," +
                                                        "\"code\": \"inpatient\"," +
                                                        "\"display\": \"Inpatient\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"context\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"actor\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "],"+
                                            "\"location\": {" +
                                                "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                "\"display\": \""+rs.getString("nm_bangsal")+"\"" +
                                            "},"+
                                            (idrequest.equals("")?"":
                                                "\"authorizingPrescription\": [{" +
                                                    "\"reference\": \"MedicationRequest/"+idrequest+"\"" +
                                                "}],"
                                            )+
                                            "\"quantity\": {" +
                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                "\"code\": \""+rs.getString("denominator_code")+"\"," +
                                                "\"value\": "+rs.getString("jml")+
                                            "}," +
                                            "\"whenPrepared\": \""+rs.getString("tgl_peresepan")+"T"+rs.getString("jam_peresepan")+"Z\"," +
                                            "\"whenHandedOver\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"Z\","+
                                            "\"dosageInstruction\": [" +
                                                "{" +
                                                    "\"sequence\": 1," +
                                                    "\"text\": \""+rs.getString("aturan")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationDispense");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationDispense", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                   Sequel.menyimpan2("satu_sehat_medicationdispense","?,?,?,?,?,?,?","Obat/Alkes",7,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam"),rs.getString("kode_brng"),rs.getString("no_batch"),rs.getString("no_faktur"),response.asText()
                                   });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void servicerequestradiologiori() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_radiologi.noorder,permintaan_radiologi.tgl_permintaan,permintaan_radiologi.jam_permintaan,permintaan_radiologi.diagnosa_klinis,"+
                   "jns_perawatan_radiologi.nm_perawatan,satu_sehat_mapping_radiologi.code,satu_sehat_mapping_radiologi.system,satu_sehat_mapping_radiologi.display,"+
                   "ifnull(satu_sehat_servicerequest_radiologi.id_servicerequest,'') as id_servicerequest,permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "+
                   "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   "left join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "where reg_periksa.tgl_registrasi between ? and ? ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_servicerequest").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"ServiceRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/acsn/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder").toString().replaceAll("PR","")+rs.getString("kd_jenis_prw")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"active\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://snomed.info/sct\"," +
                                                            "\"code\": \"363679005\"," +
                                                            "\"display\": \"Imaging\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "],"+
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\": \""+rs.getString("nm_perawatan")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Permintaan "+rs.getString("nm_perawatan")+" atas nama pasien "+rs.getString("nm_pasien")+" No.RM "+rs.getString("no_rkm_medis")+" No.Rawat "+rs.getString("no_rawat")+", pada tanggal "+rs.getString("tgl_permintaan")+" "+rs.getString("jam_permintaan")+"\"" +
                                            "}," +
                                            "\"authoredOn\" : \""+rs.getString("tgl_permintaan")+"T"+rs.getString("jam_permintaan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"display\": \"Ruang Radiologi/Petugas Radiologi\"" +
                                            "}]," +
                                            "\"reasonCode\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("diagnosa_klinis")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/ServiceRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/ServiceRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_servicerequest_radiologi","?,?,?","No.Rawat",3,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void servicerequestradiologi() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try {
            // ======= Query Radiologi =======
            String queryRadiologi =
                "SELECT reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, " +
                "reg_periksa.kd_dokter, pegawai.nama, pegawai.no_ktp AS ktpdokter, " +
                "satu_sehat_encounter.id_encounter, permintaan_radiologi.noorder, " +
                "permintaan_radiologi.tgl_permintaan, permintaan_radiologi.jam_permintaan, " +
                "permintaan_radiologi.diagnosa_klinis, jns_perawatan_radiologi.nm_perawatan, " +
                "satu_sehat_mapping_radiologi.code, satu_sehat_mapping_radiologi.system, " +
                "satu_sehat_mapping_radiologi.display, " +
                "IFNULL(satu_sehat_servicerequest_radiologi.id_servicerequest,'') AS id_servicerequest, " +
                "permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN pegawai ON pegawai.nik = reg_periksa.kd_dokter " +
                "INNER JOIN satu_sehat_encounter ON satu_sehat_encounter.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_servicerequest_radiologi ON satu_sehat_servicerequest_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "WHERE permintaan_radiologi.tgl_sampel != '0000-00-00' AND "+filterTanggalRawat()+"";

            // ======= Query USG Kandungan =======
            String queryUSGKandungan =
                "SELECT h.no_rawat, rp.no_rkm_medis, p.nm_pasien, p.no_ktp, " +
                "h.kd_dokter, peg.nama, peg.no_ktp AS ktpdokter, " +
                "sse.id_encounter, ou.noorder, " +
                "ou.tgl_permintaan, ou.jam_permintaan, " +
                "h.diagnosa_klinis, j.nm_perawatan, " +
                "smr.code, smr.system, smr.display, " +
                "IFNULL(ssr.id_servicerequest, '') AS id_servicerequest, " +
                "ou.kd_jenis_prw " +
                "FROM hasil_pemeriksaan_usg h " +
                "INNER JOIN reg_periksa rp ON rp.no_rawat = h.no_rawat " +
                "INNER JOIN pasien p ON p.no_rkm_medis = rp.no_rkm_medis " +
                "INNER JOIN pegawai peg ON peg.nik = h.kd_dokter " +
                "INNER JOIN satu_sehat_encounter sse ON sse.no_rawat = h.no_rawat " +
                "INNER JOIN pengiriman_orthanc_usg ou ON ou.no_rawat = h.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j ON j.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr ON smr.kd_jenis_prw = ou.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_servicerequest_usg ssr ON ssr.noorder = ou.noorder " +
                "AND ssr.kd_jenis_prw = ou.kd_jenis_prw " +
                "WHERE ou.tgl_permintaan BETWEEN ? AND ?";

            // ======= Query USG Gynecologi =======
            String queryUSGGynecologi =
                "SELECT g.no_rawat, rp2.no_rkm_medis, p2.nm_pasien, p2.no_ktp, " +
                "g.kd_dokter, peg2.nama, peg2.no_ktp AS ktpdokter, " +
                "sse2.id_encounter, ou2.noorder, " +
                "ou2.tgl_permintaan, ou2.jam_permintaan, " +
                "g.diagnosa_klinis, j2.nm_perawatan, " +
                "smr2.code, smr2.system, smr2.display, " +
                "IFNULL(ssr2.id_servicerequest, '') AS id_servicerequest, " +
                "ou2.kd_jenis_prw " +
                "FROM hasil_pemeriksaan_usg_gynecologi g " +
                "INNER JOIN reg_periksa rp2 ON rp2.no_rawat = g.no_rawat " +
                "INNER JOIN pasien p2 ON p2.no_rkm_medis = rp2.no_rkm_medis " +
                "INNER JOIN pegawai peg2 ON peg2.nik = g.kd_dokter " +
                "INNER JOIN satu_sehat_encounter sse2 ON sse2.no_rawat = g.no_rawat " +
                "INNER JOIN pengiriman_orthanc_usg ou2 ON ou2.no_rawat = g.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j2 ON j2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr2 ON smr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_servicerequest_usg ssr2 ON ssr2.noorder = ou2.noorder " +
                "AND ssr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "WHERE ou2.tgl_permintaan BETWEEN ? AND ?";

            String finalQuery = queryRadiologi +
                                " UNION ALL " + queryUSGKandungan +
                                " UNION ALL " + queryUSGGynecologi;

            ps = koneksi.prepareStatement(finalQuery);

            try {
                // Set parameter: Radiologi
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                // Set parameter: USG Kandungan
                ps.setString(3, Tanggal1.getText());
                ps.setString(4, Tanggal2.getText());
                // Set parameter: USG Gynecologi
                ps.setString(5, Tanggal1.getText());
                ps.setString(6, Tanggal2.getText());

                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktpdokter").equals("")) &&
                        rs.getString("id_servicerequest").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());

                                json = "{" +
                                            "\"resourceType\": \"ServiceRequest\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/acsn/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + rs.getString("noorder") + "\"" +
                                            "}]," +
                                            "\"status\": \"active\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://snomed.info/sct\"," +
                                                    "\"code\": \"363679005\"," +
                                                    "\"display\": \"Imaging\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("system") + "\"," +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"" +
                                                "}]," +
                                                "\"text\": \"" + rs.getString("nm_perawatan") + "\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"," +
                                                "\"display\": \"Permintaan " + rs.getString("nm_perawatan") +
                                                              " atas nama pasien " + rs.getString("nm_pasien") +
                                                              " No.RM " + rs.getString("no_rkm_medis") +
                                                              " No.Rawat " + rs.getString("no_rawat") +
                                                              ", pada tanggal " + rs.getString("tgl_permintaan") +
                                                              " " + rs.getString("jam_permintaan") + "\"" +
                                            "}," +
                                            "\"authoredOn\": \"" + rs.getString("tgl_permintaan") + "T" + rs.getString("jam_permintaan") + "+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"," +
                                                "\"display\": \"" + rs.getString("nama") + "\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Organization/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"display\": \"Ruang Radiologi/Petugas Radiologi\"" +
                                            "}]," +
                                            "\"reasonCode\": [{" +
                                                "\"text\": \"" + rs.getString("diagnosa_klinis") + "\"" +
                                            "}]" +
                                        "}";

                                TeksArea.append("URL : " + link + "/ServiceRequest\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/ServiceRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");

                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    // Tentukan tabel tujuan berdasarkan prefix noorder (sama seperti BtnKirim)
                                    String noorderCek  = rs.getString("noorder");
                                    String tabelTujuan = noorderCek.contains("USG")
                                            ? "satu_sehat_servicerequest_usg"
                                            : "satu_sehat_servicerequest_radiologi";

                                    Sequel.menyimpan2(tabelTujuan, "?,?,?", "No.Rawat", 3, new String[]{
                                        rs.getString("noorder"),
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
    }
    
    private void specimenradiologiori() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select pasien.nm_pasien,pasien.no_ktp,permintaan_radiologi.noorder,permintaan_radiologi.tgl_sampel,permintaan_radiologi.jam_sampel,"+
                   "satu_sehat_mapping_radiologi.sampel_code,satu_sehat_mapping_radiologi.sampel_system,satu_sehat_mapping_radiologi.sampel_display,satu_sehat_servicerequest_radiologi.id_servicerequest,"+
                   "permintaan_pemeriksaan_radiologi.kd_jenis_prw,ifnull(satu_sehat_specimen_radiologi.id_specimen,'') as id_specimen "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "+
                   "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "left join satu_sehat_specimen_radiologi on satu_sehat_servicerequest_radiologi.noorder=satu_sehat_specimen_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=satu_sehat_specimen_radiologi.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ralan' and reg_periksa.tgl_registrasi between ? and ? ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_specimen").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/specimen/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("kd_jenis_prw")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("sampel_system")+"\"," +
                                                        "\"code\": \""+rs.getString("sampel_code")+"\"," +
                                                        "\"display\": \""+rs.getString("sampel_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"request\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"receivedTime\": \""+rs.getString("tgl_sampel")+"T"+rs.getString("jam_sampel")+"+07:00\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Specimen");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_specimen_radiologi","?,?,?","No.Rawat",3,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select pasien.nm_pasien,pasien.no_ktp,permintaan_radiologi.noorder,permintaan_radiologi.tgl_sampel,permintaan_radiologi.jam_sampel,"+
                   "satu_sehat_mapping_radiologi.sampel_code,satu_sehat_mapping_radiologi.sampel_system,satu_sehat_mapping_radiologi.sampel_display,satu_sehat_servicerequest_radiologi.id_servicerequest,"+
                   "permintaan_pemeriksaan_radiologi.kd_jenis_prw,ifnull(satu_sehat_specimen_radiologi.id_specimen,'') as id_specimen "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "+
                   "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "left join satu_sehat_specimen_radiologi on satu_sehat_servicerequest_radiologi.noorder=satu_sehat_specimen_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=satu_sehat_specimen_radiologi.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ranap' and reg_periksa.tgl_registrasi between ? and ? ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_specimen").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/specimen/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("kd_jenis_prw")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("sampel_system")+"\"," +
                                                        "\"code\": \""+rs.getString("sampel_code")+"\"," +
                                                        "\"display\": \""+rs.getString("sampel_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"request\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"receivedTime\": \""+rs.getString("tgl_sampel")+"T"+rs.getString("jam_sampel")+"+07:00\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Specimen");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_specimen_radiologi","?,?,?","No.Rawat",3,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void specimenradiologi() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpasien = "";
        // =================================================================
        // ======= RADIOLOGI Ralan =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.nm_pasien, pasien.no_ktp, permintaan_radiologi.noorder, " + // [juli] no_rawat wajib (ihsPasienAtauBayi)
                "permintaan_radiologi.tgl_sampel, permintaan_radiologi.jam_sampel, " +
                "satu_sehat_mapping_radiologi.sampel_code, satu_sehat_mapping_radiologi.sampel_system, " +
                "satu_sehat_mapping_radiologi.sampel_display, satu_sehat_servicerequest_radiologi.id_servicerequest, " +
                "permintaan_pemeriksaan_radiologi.kd_jenis_prw, " +
                "IFNULL(satu_sehat_specimen_radiologi.id_specimen,'') AS id_specimen " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_radiologi ON satu_sehat_servicerequest_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_specimen_radiologi ON satu_sehat_servicerequest_radiologi.noorder = satu_sehat_specimen_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = satu_sehat_specimen_radiologi.kd_jenis_prw " +
                "WHERE reg_periksa.status_lanjut = 'Ralan' AND "+filterTanggalRawat()+"");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) && rs.getString("id_specimen").equals("")) {
                        try {
                            idpasien = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/specimen/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + rs.getString("noorder") + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("sampel_system") + "\"," +
                                                    "\"code\": \"" + rs.getString("sampel_code") + "\"," +
                                                    "\"display\": \"" + rs.getString("sampel_display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"," +
                                                "\"display\": \"" + rs.getString("nm_pasien") + "\"" +
                                            "}," +
                                            "\"request\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            "\"receivedTime\": \"" + rs.getString("tgl_sampel") + "T" + rs.getString("jam_sampel") + "+07:00\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Specimen\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_specimen_radiologi", "?,?,?", "No.Rawat", 3, new String[]{
                                        rs.getString("noorder"),
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif Radiologi Ralan : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Radiologi Ralan : " + e);
        }

        // ======= RADIOLOGI Ranap =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, pasien.nm_pasien, pasien.no_ktp, permintaan_radiologi.noorder, " + // [juli] no_rawat wajib (ihsPasienAtauBayi)
                "permintaan_radiologi.tgl_sampel, permintaan_radiologi.jam_sampel, " +
                "satu_sehat_mapping_radiologi.sampel_code, satu_sehat_mapping_radiologi.sampel_system, " +
                "satu_sehat_mapping_radiologi.sampel_display, satu_sehat_servicerequest_radiologi.id_servicerequest, " +
                "permintaan_pemeriksaan_radiologi.kd_jenis_prw, " +
                "IFNULL(satu_sehat_specimen_radiologi.id_specimen,'') AS id_specimen " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_radiologi ON satu_sehat_servicerequest_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_specimen_radiologi ON satu_sehat_servicerequest_radiologi.noorder = satu_sehat_specimen_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = satu_sehat_specimen_radiologi.kd_jenis_prw " +
                "WHERE reg_periksa.status_lanjut = 'Ranap' AND "+filterTanggalRawat()+"");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) && rs.getString("id_specimen").equals("")) {
                        try {
                            idpasien = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/specimen/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + rs.getString("noorder") + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("sampel_system") + "\"," +
                                                    "\"code\": \"" + rs.getString("sampel_code") + "\"," +
                                                    "\"display\": \"" + rs.getString("sampel_display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"," +
                                                "\"display\": \"" + rs.getString("nm_pasien") + "\"" +
                                            "}," +
                                            "\"request\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            "\"receivedTime\": \"" + rs.getString("tgl_sampel") + "T" + rs.getString("jam_sampel") + "+07:00\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Specimen\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_specimen_radiologi", "?,?,?", "No.Rawat", 3, new String[]{
                                        rs.getString("noorder"),
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif Radiologi Ranap : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Radiologi Ranap : " + e);
        }

        // ======= USG Kandungan =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT rp.no_rawat, p.nm_pasien, p.no_ktp, ou.noorder, " + // [juli] no_rawat wajib (ihsPasienAtauBayi)
                "DATE(DATE_ADD(CONCAT(ou.tgl_permintaan,' ',ou.jam_permintaan), INTERVAL 1 MINUTE)) AS tgl_sampel, " +
                "TIME(DATE_ADD(CONCAT(ou.tgl_permintaan,' ',ou.jam_permintaan), INTERVAL 1 MINUTE)) AS jam_sampel, " +
                "smr.sampel_code, smr.sampel_system, smr.sampel_display, " +
                "ssr.id_servicerequest, ou.kd_jenis_prw, " +
                "IFNULL(sp.id_specimen,'') AS id_specimen " +
                "FROM hasil_pemeriksaan_usg h " +
                "INNER JOIN reg_periksa rp ON rp.no_rawat = h.no_rawat " +
                "INNER JOIN pasien p ON p.no_rkm_medis = rp.no_rkm_medis " +
                "INNER JOIN pengiriman_orthanc_usg ou ON ou.no_rawat = h.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j ON j.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr ON smr.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_usg ssr " +
                "  ON ssr.noorder = ou.noorder AND ssr.kd_jenis_prw = ou.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_specimen_usg sp " +
                "  ON sp.noorder = ou.noorder AND sp.kd_jenis_prw = ou.kd_jenis_prw " +
                "WHERE ou.tgl_permintaan BETWEEN ? AND ?");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) && rs.getString("id_specimen").equals("")) {
                        try {
                            idpasien = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/specimen/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + rs.getString("noorder") + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("sampel_system") + "\"," +
                                                    "\"code\": \"" + rs.getString("sampel_code") + "\"," +
                                                    "\"display\": \"" + rs.getString("sampel_display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"," +
                                                "\"display\": \"" + rs.getString("nm_pasien") + "\"" +
                                            "}," +
                                            "\"request\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            "\"receivedTime\": \"" + rs.getString("tgl_sampel") + "T" + rs.getString("jam_sampel") + "+07:00\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Specimen\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_specimen_usg", "?,?,?", "No.Rawat", 3, new String[]{
                                        rs.getString("noorder"),
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif USG Kandungan : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi USG Kandungan : " + e);
        }

        // ======= USG Gynecologi =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT rp2.no_rawat, p2.nm_pasien, p2.no_ktp, ou2.noorder, " + // [juli] no_rawat wajib (ihsPasienAtauBayi)
                "DATE(DATE_ADD(CONCAT(ou2.tgl_permintaan,' ',ou2.jam_permintaan), INTERVAL 1 MINUTE)) AS tgl_sampel, " +
                "TIME(DATE_ADD(CONCAT(ou2.tgl_permintaan,' ',ou2.jam_permintaan), INTERVAL 1 MINUTE)) AS jam_sampel, " +
                "smr2.sampel_code, smr2.sampel_system, smr2.sampel_display, " +
                "ssr2.id_servicerequest, ou2.kd_jenis_prw, " +
                "IFNULL(sp2.id_specimen,'') AS id_specimen " +
                "FROM hasil_pemeriksaan_usg_gynecologi g " +
                "INNER JOIN reg_periksa rp2 ON rp2.no_rawat = g.no_rawat " +
                "INNER JOIN pasien p2 ON p2.no_rkm_medis = rp2.no_rkm_medis " +
                "INNER JOIN pengiriman_orthanc_usg ou2 ON ou2.no_rawat = g.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j2 ON j2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr2 ON smr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_usg ssr2 " +
                "  ON ssr2.noorder = ou2.noorder AND ssr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_specimen_usg sp2 " +
                "  ON sp2.noorder = ou2.noorder AND sp2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "WHERE ou2.tgl_permintaan BETWEEN ? AND ?");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) && rs.getString("id_specimen").equals("")) {
                        try {
                            idpasien = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/specimen/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + rs.getString("noorder") + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("sampel_system") + "\"," +
                                                    "\"code\": \"" + rs.getString("sampel_code") + "\"," +
                                                    "\"display\": \"" + rs.getString("sampel_display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"," +
                                                "\"display\": \"" + rs.getString("nm_pasien") + "\"" +
                                            "}," +
                                            "\"request\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            "\"receivedTime\": \"" + rs.getString("tgl_sampel") + "T" + rs.getString("jam_sampel") + "+07:00\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Specimen\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_specimen_usg", "?,?,?", "No.Rawat", 3, new String[]{
                                        rs.getString("noorder"),
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif USG Gynecologi : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi USG Gynecologi : " + e);
        }
    }
    
    private void observationradiologiori() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_radiologi.noorder,"+
                   "permintaan_radiologi.tgl_hasil,permintaan_radiologi.jam_hasil,jns_perawatan_radiologi.nm_perawatan,satu_sehat_mapping_radiologi.code,"+
                   "satu_sehat_mapping_radiologi.system,satu_sehat_mapping_radiologi.display,hasil_radiologi.hasil,permintaan_pemeriksaan_radiologi.kd_jenis_prw,"+
                   "satu_sehat_specimen_radiologi.id_specimen,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,"+
                   "ifnull(satu_sehat_observation_radiologi.id_observation,'') as id_observation "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "+
                   "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_radiologi on satu_sehat_specimen_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "+
                   "and satu_sehat_specimen_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join periksa_radiologi on periksa_radiologi.no_rawat=permintaan_radiologi.no_rawat and periksa_radiologi.tgl_periksa=permintaan_radiologi.tgl_hasil "+
                   "and periksa_radiologi.jam=permintaan_radiologi.jam_hasil and periksa_radiologi.dokter_perujuk=permintaan_radiologi.dokter_perujuk "+
                   "inner join hasil_radiologi on periksa_radiologi.no_rawat=hasil_radiologi.no_rawat and periksa_radiologi.tgl_periksa=hasil_radiologi.tgl_periksa "+
                   "and periksa_radiologi.jam=hasil_radiologi.jam "+
                   "left join satu_sehat_observation_radiologi on satu_sehat_specimen_radiologi.noorder=satu_sehat_observation_radiologi.noorder "+
                   "and satu_sehat_specimen_radiologi.kd_jenis_prw=satu_sehat_observation_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on periksa_radiologi.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ralan' and reg_periksa.tgl_registrasi between ? and ? ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_observation").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/observation/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("kd_jenis_prw")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"imaging\"," +
                                                            "\"display\": \"Imaging\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Hasil Pemeriksaan Radiologi "+rs.getString("nm_perawatan")+" No.Rawat "+rs.getString("no_rawat")+", Atas Nama Pasien "+rs.getString("nm_pasien")+", No.RM "+rs.getString("no_rkm_medis")+", Pada Tanggal "+rs.getString("tgl_hasil")+" "+rs.getString("jam_hasil")+"\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"valueString\": \""+rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observation_radiologi","?,?,?","No.Order",3,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_radiologi.noorder,"+
                   "permintaan_radiologi.tgl_hasil,permintaan_radiologi.jam_hasil,jns_perawatan_radiologi.nm_perawatan,satu_sehat_mapping_radiologi.code,"+
                   "satu_sehat_mapping_radiologi.system,satu_sehat_mapping_radiologi.display,hasil_radiologi.hasil,permintaan_pemeriksaan_radiologi.kd_jenis_prw,"+
                   "satu_sehat_specimen_radiologi.id_specimen,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,"+
                   "ifnull(satu_sehat_observation_radiologi.id_observation,'') as id_observation "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "+
                   "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_radiologi on satu_sehat_specimen_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "+
                   "and satu_sehat_specimen_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join periksa_radiologi on periksa_radiologi.no_rawat=permintaan_radiologi.no_rawat and periksa_radiologi.tgl_periksa=permintaan_radiologi.tgl_hasil "+
                   "and periksa_radiologi.jam=permintaan_radiologi.jam_hasil and periksa_radiologi.dokter_perujuk=permintaan_radiologi.dokter_perujuk "+
                   "inner join hasil_radiologi on periksa_radiologi.no_rawat=hasil_radiologi.no_rawat and periksa_radiologi.tgl_periksa=hasil_radiologi.tgl_periksa "+
                   "and periksa_radiologi.jam=hasil_radiologi.jam "+
                   "left join satu_sehat_observation_radiologi on satu_sehat_specimen_radiologi.noorder=satu_sehat_observation_radiologi.noorder "+
                   "and satu_sehat_specimen_radiologi.kd_jenis_prw=satu_sehat_observation_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on periksa_radiologi.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ranap' and reg_periksa.tgl_registrasi between ? and ? ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_observation").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/observation/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("kd_jenis_prw")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"imaging\"," +
                                                            "\"display\": \"Imaging\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Hasil Pemeriksaan Radiologi "+rs.getString("nm_perawatan")+" No.Rawat "+rs.getString("no_rawat")+", Atas Nama Pasien "+rs.getString("nm_pasien")+", No.RM "+rs.getString("no_rkm_medis")+", Pada Tanggal "+rs.getString("tgl_hasil")+" "+rs.getString("jam_hasil")+"\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"valueString\": \""+rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observation_radiologi","?,?,?","No.Order",3,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void observationradiologi() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================

        // ======= RADIOLOGI Ralan =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, " +
                "permintaan_radiologi.noorder, permintaan_radiologi.tgl_hasil, permintaan_radiologi.jam_hasil, " +
                "jns_perawatan_radiologi.nm_perawatan, satu_sehat_mapping_radiologi.code, " +
                "satu_sehat_mapping_radiologi.system, satu_sehat_mapping_radiologi.display, " +
                "hasil_radiologi.hasil, permintaan_pemeriksaan_radiologi.kd_jenis_prw, " +
                "satu_sehat_specimen_radiologi.id_specimen, pegawai.no_ktp AS ktppraktisi, " +
                "satu_sehat_encounter.id_encounter, " +
                "IFNULL(satu_sehat_observation_radiologi.id_observation,'') AS id_observation " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_radiologi ON satu_sehat_specimen_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_specimen_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN periksa_radiologi ON periksa_radiologi.no_rawat = permintaan_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = permintaan_radiologi.tgl_hasil " +
                "AND periksa_radiologi.jam = permintaan_radiologi.jam_hasil " +
                "AND periksa_radiologi.dokter_perujuk = permintaan_radiologi.dokter_perujuk " +
                "INNER JOIN hasil_radiologi ON periksa_radiologi.no_rawat = hasil_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = hasil_radiologi.tgl_periksa " +
                "AND periksa_radiologi.jam = hasil_radiologi.jam " +
                "LEFT JOIN satu_sehat_observation_radiologi ON satu_sehat_specimen_radiologi.noorder = satu_sehat_observation_radiologi.noorder " +
                "AND satu_sehat_specimen_radiologi.kd_jenis_prw = satu_sehat_observation_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_encounter ON satu_sehat_encounter.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pegawai ON periksa_radiologi.kd_dokter = pegawai.nik " +
                "WHERE reg_periksa.status_lanjut = 'Ralan' AND "+filterTanggalRawat()+"");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktppraktisi").equals("")) &&
                        rs.getString("id_observation").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderObs  = rs.getString("noorder");
                                String idImaging   = getImagingStudyID(noorderObs);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/observation/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + noorderObs + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                    "\"code\": \"imaging\"," +
                                                    "\"display\": \"Imaging\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("system") + "\"," +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"," +
                                                "\"display\": \"Hasil Pemeriksaan Radiologi " + rs.getString("nm_perawatan") +
                                                              " No.Rawat " + rs.getString("no_rawat") +
                                                              ", Atas Nama Pasien " + rs.getString("nm_pasien") +
                                                              ", No.RM " + rs.getString("no_rkm_medis") +
                                                              ", Pada Tanggal " + rs.getString("tgl_hasil") +
                                                              " " + rs.getString("jam_hasil") + "\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}," +
                                            (idImaging.equals("") ? "" : "\"derivedFrom\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"valueString\": \"" + rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ") + "\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Observation\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_observation_radiologi", "?,?,?", "No.Order", 3, new String[]{
                                        noorderObs,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif Radiologi Ralan : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Radiologi Ralan : " + e);
        }

        // ======= RADIOLOGI Ranap =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, " +
                "permintaan_radiologi.noorder, permintaan_radiologi.tgl_hasil, permintaan_radiologi.jam_hasil, " +
                "jns_perawatan_radiologi.nm_perawatan, satu_sehat_mapping_radiologi.code, " +
                "satu_sehat_mapping_radiologi.system, satu_sehat_mapping_radiologi.display, " +
                "hasil_radiologi.hasil, permintaan_pemeriksaan_radiologi.kd_jenis_prw, " +
                "satu_sehat_specimen_radiologi.id_specimen, pegawai.no_ktp AS ktppraktisi, " +
                "satu_sehat_encounter.id_encounter, " +
                "IFNULL(satu_sehat_observation_radiologi.id_observation,'') AS id_observation " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_radiologi ON satu_sehat_specimen_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_specimen_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN periksa_radiologi ON periksa_radiologi.no_rawat = permintaan_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = permintaan_radiologi.tgl_hasil " +
                "AND periksa_radiologi.jam = permintaan_radiologi.jam_hasil " +
                "AND periksa_radiologi.dokter_perujuk = permintaan_radiologi.dokter_perujuk " +
                "INNER JOIN hasil_radiologi ON periksa_radiologi.no_rawat = hasil_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = hasil_radiologi.tgl_periksa " +
                "AND periksa_radiologi.jam = hasil_radiologi.jam " +
                "LEFT JOIN satu_sehat_observation_radiologi ON satu_sehat_specimen_radiologi.noorder = satu_sehat_observation_radiologi.noorder " +
                "AND satu_sehat_specimen_radiologi.kd_jenis_prw = satu_sehat_observation_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_encounter ON satu_sehat_encounter.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN pegawai ON periksa_radiologi.kd_dokter = pegawai.nik " +
                "WHERE reg_periksa.status_lanjut = 'Ranap' AND "+filterTanggalRawat()+"");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktppraktisi").equals("")) &&
                        rs.getString("id_observation").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderObs = rs.getString("noorder");
                                String idImaging  = getImagingStudyID(noorderObs);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/observation/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + noorderObs + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                    "\"code\": \"imaging\"," +
                                                    "\"display\": \"Imaging\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("system") + "\"," +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"," +
                                                "\"display\": \"Hasil Pemeriksaan Radiologi " + rs.getString("nm_perawatan") +
                                                              " No.Rawat " + rs.getString("no_rawat") +
                                                              ", Atas Nama Pasien " + rs.getString("nm_pasien") +
                                                              ", No.RM " + rs.getString("no_rkm_medis") +
                                                              ", Pada Tanggal " + rs.getString("tgl_hasil") +
                                                              " " + rs.getString("jam_hasil") + "\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}," +
                                            (idImaging.equals("") ? "" : "\"derivedFrom\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"valueString\": \"" + rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ") + "\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Observation\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_observation_radiologi", "?,?,?", "No.Order", 3, new String[]{
                                        noorderObs,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif Radiologi Ranap : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Radiologi Ranap : " + e);
        }

        // ======= USG Kandungan =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT h.no_rawat, rp.no_rkm_medis, p.nm_pasien, p.no_ktp, " +
                "ou.noorder, DATE(h.tanggal) AS tgl_hasil, TIME(h.tanggal) AS jam_hasil, " +
                "j.nm_perawatan, smr.code, smr.system, smr.display, " +
                "h.kesimpulan AS hasil, ou.kd_jenis_prw, " +
                "IFNULL(sp.id_specimen,'') AS id_specimen, " +
                "peg.no_ktp AS ktppraktisi, sse.id_encounter, " +
                "IFNULL(sou.id_observation,'') AS id_observation " +
                "FROM hasil_pemeriksaan_usg h " +
                "INNER JOIN reg_periksa rp ON rp.no_rawat = h.no_rawat " +
                "INNER JOIN pasien p ON p.no_rkm_medis = rp.no_rkm_medis " +
                "INNER JOIN pegawai peg ON peg.nik = h.kd_dokter " +
                "INNER JOIN satu_sehat_encounter sse ON sse.no_rawat = h.no_rawat " +
                "INNER JOIN pengiriman_orthanc_usg ou ON ou.no_rawat = h.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j ON j.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr ON smr.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_usg sp " +
                "  ON sp.noorder = ou.noorder AND sp.kd_jenis_prw = ou.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_observation_usg sou " +
                "  ON sou.noorder = ou.noorder AND sou.kd_jenis_prw = ou.kd_jenis_prw " +
                "WHERE ou.tgl_permintaan BETWEEN ? AND ?");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktppraktisi").equals("")) &&
                        rs.getString("id_observation").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderObs = rs.getString("noorder");
                                String idImaging  = getImagingStudyID(noorderObs);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/observation/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + noorderObs + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                    "\"code\": \"imaging\"," +
                                                    "\"display\": \"Imaging\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("system") + "\"," +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"," +
                                                "\"display\": \"Hasil Pemeriksaan USG " + rs.getString("nm_perawatan") +
                                                              " No.Rawat " + rs.getString("no_rawat") +
                                                              ", Atas Nama Pasien " + rs.getString("nm_pasien") +
                                                              ", No.RM " + rs.getString("no_rkm_medis") +
                                                              ", Pada Tanggal " + rs.getString("tgl_hasil") +
                                                              " " + rs.getString("jam_hasil") + "\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}," +
                                            (idImaging.equals("") ? "" : "\"derivedFrom\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"valueString\": \"" + rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ") + "\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Observation\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_observation_usg", "?,?,?", "No.Order", 3, new String[]{
                                        noorderObs,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif USG Kandungan : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi USG Kandungan : " + e);
        }

        // ======= USG Gynecologi =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT g.no_rawat, rp2.no_rkm_medis, p2.nm_pasien, p2.no_ktp, " +
                "ou2.noorder, DATE(g.tanggal) AS tgl_hasil, TIME(g.tanggal) AS jam_hasil, " +
                "j2.nm_perawatan, smr2.code, smr2.system, smr2.display, " +
                "g.kesimpulan AS hasil, ou2.kd_jenis_prw, " +
                "IFNULL(sp2.id_specimen,'') AS id_specimen, " +
                "peg2.no_ktp AS ktppraktisi, sse2.id_encounter, " +
                "IFNULL(sou2.id_observation,'') AS id_observation " +
                "FROM hasil_pemeriksaan_usg_gynecologi g " +
                "INNER JOIN reg_periksa rp2 ON rp2.no_rawat = g.no_rawat " +
                "INNER JOIN pasien p2 ON p2.no_rkm_medis = rp2.no_rkm_medis " +
                "INNER JOIN pegawai peg2 ON peg2.nik = g.kd_dokter " +
                "INNER JOIN satu_sehat_encounter sse2 ON sse2.no_rawat = g.no_rawat " +
                "INNER JOIN pengiriman_orthanc_usg ou2 ON ou2.no_rawat = g.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j2 ON j2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr2 ON smr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_usg sp2 " +
                "  ON sp2.noorder = ou2.noorder AND sp2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_observation_usg sou2 " +
                "  ON sou2.noorder = ou2.noorder AND sou2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "WHERE ou2.tgl_permintaan BETWEEN ? AND ?");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktppraktisi").equals("")) &&
                        rs.getString("id_observation").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderObs = rs.getString("noorder");
                                String idImaging  = getImagingStudyID(noorderObs);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/observation/" + koneksiDB.IDSATUSEHAT() + "\"," +
                                                "\"value\": \"" + noorderObs + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                    "\"code\": \"imaging\"," +
                                                    "\"display\": \"Imaging\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"" + rs.getString("system") + "\"," +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"," +
                                                "\"display\": \"Hasil Pemeriksaan USG Gynecologi " + rs.getString("nm_perawatan") +
                                                              " No.Rawat " + rs.getString("no_rawat") +
                                                              ", Atas Nama Pasien " + rs.getString("nm_pasien") +
                                                              ", No.RM " + rs.getString("no_rkm_medis") +
                                                              ", Pada Tanggal " + rs.getString("tgl_hasil") +
                                                              " " + rs.getString("jam_hasil") + "\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}," +
                                            (idImaging.equals("") ? "" : "\"derivedFrom\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"valueString\": \"" + rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ") + "\"" +
                                        "}";
                                TeksArea.append("URL : " + link + "/Observation\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_observation_usg", "?,?,?", "No.Order", 3, new String[]{
                                        noorderObs,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + "\n");
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif USG Gynecologi : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi USG Gynecologi : " + e);
        }
    }

    private void diagnosticreportradiologiori() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,periksa_radiologi.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_radiologi.noorder,permintaan_radiologi.tgl_hasil,permintaan_radiologi.jam_hasil,permintaan_radiologi.diagnosa_klinis,"+
                   "jns_perawatan_radiologi.nm_perawatan,satu_sehat_mapping_radiologi.code,satu_sehat_mapping_radiologi.system,satu_sehat_mapping_radiologi.display,"+
                   "satu_sehat_servicerequest_radiologi.id_servicerequest,permintaan_pemeriksaan_radiologi.kd_jenis_prw,satu_sehat_specimen_radiologi.id_specimen,"+
                   "satu_sehat_observation_radiologi.id_observation,ifnull(satu_sehat_diagnosticreport_radiologi.id_diagnosticreport,'') as id_diagnosticreport,hasil_radiologi.hasil "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "+
                   "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_radiologi on satu_sehat_servicerequest_radiologi.noorder=satu_sehat_specimen_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=satu_sehat_specimen_radiologi.kd_jenis_prw "+
                   "inner join periksa_radiologi on periksa_radiologi.no_rawat=permintaan_radiologi.no_rawat and periksa_radiologi.tgl_periksa=permintaan_radiologi.tgl_hasil "+
                   "and periksa_radiologi.jam=permintaan_radiologi.jam_hasil and periksa_radiologi.dokter_perujuk=permintaan_radiologi.dokter_perujuk "+
                   "inner join hasil_radiologi on periksa_radiologi.no_rawat=hasil_radiologi.no_rawat and periksa_radiologi.tgl_periksa=hasil_radiologi.tgl_periksa "+
                   "and periksa_radiologi.jam=hasil_radiologi.jam "+
                   "inner join satu_sehat_observation_radiologi on satu_sehat_specimen_radiologi.noorder=satu_sehat_observation_radiologi.noorder "+
                   "and satu_sehat_specimen_radiologi.kd_jenis_prw=satu_sehat_observation_radiologi.kd_jenis_prw "+
                   "left join satu_sehat_diagnosticreport_radiologi on satu_sehat_servicerequest_radiologi.noorder=satu_sehat_diagnosticreport_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=satu_sehat_diagnosticreport_radiologi.kd_jenis_prw "+
                   "inner join pegawai on periksa_radiologi.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ralan' and reg_periksa.tgl_registrasi between ? and ? ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_diagnosticreport").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/"+koneksiDB.IDSATUSEHAT()+"/rad\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("kd_jenis_prw")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                            "\"code\": \"RAD\"," +
                                                            "\"display\": \"Radiology\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"," +
                                                        "\"system\": \""+rs.getString("system")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}]," +
                                            "\"result\": [" +
                                                "{" +
                                                    "\"reference\": \"Observation/"+rs.getString("id_observation")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"basedOn\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"conclusion\": \""+rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/DiagnosticReport");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_radiologi","?,?,?","No.Order",3,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,periksa_radiologi.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_radiologi.noorder,permintaan_radiologi.tgl_hasil,permintaan_radiologi.jam_hasil,permintaan_radiologi.diagnosa_klinis,"+
                   "jns_perawatan_radiologi.nm_perawatan,satu_sehat_mapping_radiologi.code,satu_sehat_mapping_radiologi.system,satu_sehat_mapping_radiologi.display,"+
                   "satu_sehat_servicerequest_radiologi.id_servicerequest,permintaan_pemeriksaan_radiologi.kd_jenis_prw,satu_sehat_specimen_radiologi.id_specimen,"+
                   "satu_sehat_observation_radiologi.id_observation,ifnull(satu_sehat_diagnosticreport_radiologi.id_diagnosticreport,'') as id_diagnosticreport,hasil_radiologi.hasil "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_pemeriksaan_radiologi on permintaan_pemeriksaan_radiologi.noorder=permintaan_radiologi.noorder "+
                   "inner join jns_perawatan_radiologi on jns_perawatan_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_mapping_radiologi on satu_sehat_mapping_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_servicerequest_radiologi on satu_sehat_servicerequest_radiologi.noorder=permintaan_pemeriksaan_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=permintaan_pemeriksaan_radiologi.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_radiologi on satu_sehat_servicerequest_radiologi.noorder=satu_sehat_specimen_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=satu_sehat_specimen_radiologi.kd_jenis_prw "+
                   "inner join periksa_radiologi on periksa_radiologi.no_rawat=permintaan_radiologi.no_rawat and periksa_radiologi.tgl_periksa=permintaan_radiologi.tgl_hasil "+
                   "and periksa_radiologi.jam=permintaan_radiologi.jam_hasil and periksa_radiologi.dokter_perujuk=permintaan_radiologi.dokter_perujuk "+
                   "inner join hasil_radiologi on periksa_radiologi.no_rawat=hasil_radiologi.no_rawat and periksa_radiologi.tgl_periksa=hasil_radiologi.tgl_periksa "+
                   "and periksa_radiologi.jam=hasil_radiologi.jam "+
                   "inner join satu_sehat_observation_radiologi on satu_sehat_specimen_radiologi.noorder=satu_sehat_observation_radiologi.noorder "+
                   "and satu_sehat_specimen_radiologi.kd_jenis_prw=satu_sehat_observation_radiologi.kd_jenis_prw "+
                   "left join satu_sehat_diagnosticreport_radiologi on satu_sehat_servicerequest_radiologi.noorder=satu_sehat_diagnosticreport_radiologi.noorder "+
                   "and satu_sehat_servicerequest_radiologi.kd_jenis_prw=satu_sehat_diagnosticreport_radiologi.kd_jenis_prw "+
                   "inner join pegawai on periksa_radiologi.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ranap' and reg_periksa.tgl_registrasi between ? and ? ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_diagnosticreport").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/"+koneksiDB.IDSATUSEHAT()+"/rad\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("kd_jenis_prw")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                            "\"code\": \"RAD\"," +
                                                            "\"display\": \"Radiology\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"," +
                                                        "\"system\": \""+rs.getString("system")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}]," +
                                            "\"result\": [" +
                                                "{" +
                                                    "\"reference\": \"Observation/"+rs.getString("id_observation")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"basedOn\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"conclusion\": \""+rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/DiagnosticReport");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_radiologi","?,?,?","No.Order",3,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void diagnosticreportradiologi() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================

        // ======= RADIOLOGI Ralan =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, " +
                "periksa_radiologi.kd_dokter, pegawai.nama, pegawai.no_ktp AS ktpdokter, " +
                "satu_sehat_encounter.id_encounter, permintaan_radiologi.noorder, " +
                "permintaan_radiologi.tgl_hasil, permintaan_radiologi.jam_hasil, " +
                "permintaan_radiologi.diagnosa_klinis, jns_perawatan_radiologi.nm_perawatan, " +
                "satu_sehat_mapping_radiologi.code, satu_sehat_mapping_radiologi.system, " +
                "satu_sehat_mapping_radiologi.display, " +
                "satu_sehat_servicerequest_radiologi.id_servicerequest, " +
                "permintaan_pemeriksaan_radiologi.kd_jenis_prw, " +
                "satu_sehat_specimen_radiologi.id_specimen, " +
                "satu_sehat_observation_radiologi.id_observation, " +
                "IFNULL(satu_sehat_diagnosticreport_radiologi.id_diagnosticreport,'') AS id_diagnosticreport, " +
                "hasil_radiologi.hasil " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN satu_sehat_encounter ON satu_sehat_encounter.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_radiologi ON satu_sehat_servicerequest_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_radiologi ON satu_sehat_servicerequest_radiologi.noorder = satu_sehat_specimen_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = satu_sehat_specimen_radiologi.kd_jenis_prw " +
                "INNER JOIN periksa_radiologi ON periksa_radiologi.no_rawat = permintaan_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = permintaan_radiologi.tgl_hasil " +
                "AND periksa_radiologi.jam = permintaan_radiologi.jam_hasil " +
                "AND periksa_radiologi.dokter_perujuk = permintaan_radiologi.dokter_perujuk " +
                "INNER JOIN hasil_radiologi ON periksa_radiologi.no_rawat = hasil_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = hasil_radiologi.tgl_periksa " +
                "AND periksa_radiologi.jam = hasil_radiologi.jam " +
                "INNER JOIN satu_sehat_observation_radiologi ON satu_sehat_specimen_radiologi.noorder = satu_sehat_observation_radiologi.noorder " +
                "AND satu_sehat_specimen_radiologi.kd_jenis_prw = satu_sehat_observation_radiologi.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_diagnosticreport_radiologi ON satu_sehat_servicerequest_radiologi.noorder = satu_sehat_diagnosticreport_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = satu_sehat_diagnosticreport_radiologi.kd_jenis_prw " +
                "INNER JOIN pegawai ON periksa_radiologi.kd_dokter = pegawai.nik " +
                "WHERE reg_periksa.status_lanjut = 'Ralan' AND "+filterTanggalRawat()+"");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktpdokter").equals("")) &&
                        rs.getString("id_diagnosticreport").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderDr = rs.getString("noorder");
                                String idImaging = getImagingStudyID(noorderDr);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/" + koneksiDB.IDSATUSEHAT() + "/rad\"," +
                                                "\"use\": \"official\"," +
                                                "\"value\": \"" + noorderDr + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                    "\"code\": \"RAD\"," +
                                                    "\"display\": \"Radiology\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"," +
                                                    "\"system\": \"" + rs.getString("system") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}]," +
                                            "\"result\": [{" +
                                                "\"reference\": \"Observation/" + rs.getString("id_observation") + "\"" +
                                            "}]," +
                                            "\"basedOn\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            (idImaging.equals("") ? "" : "\"imagingStudy\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"conclusion\": \"" + jsonEscape(rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ")) + "\"" + // [juli] escape
                                        "}";
                                TeksArea.append("URL : " + link + "/DiagnosticReport\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_radiologi", "?,?,?", "No.Order", 3, new String[]{
                                        noorderDr,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + (ea instanceof org.springframework.web.client.HttpStatusCodeException ? " " + ((org.springframework.web.client.HttpStatusCodeException) ea).getResponseBodyAsString() : "") + "\n"); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif Radiologi Ralan : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Radiologi Ralan : " + e);
        }

        // ======= RADIOLOGI Ranap =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp, " +
                "periksa_radiologi.kd_dokter, pegawai.nama, pegawai.no_ktp AS ktpdokter, " +
                "satu_sehat_encounter.id_encounter, permintaan_radiologi.noorder, " +
                "permintaan_radiologi.tgl_hasil, permintaan_radiologi.jam_hasil, " +
                "permintaan_radiologi.diagnosa_klinis, jns_perawatan_radiologi.nm_perawatan, " +
                "satu_sehat_mapping_radiologi.code, satu_sehat_mapping_radiologi.system, " +
                "satu_sehat_mapping_radiologi.display, " +
                "satu_sehat_servicerequest_radiologi.id_servicerequest, " +
                "permintaan_pemeriksaan_radiologi.kd_jenis_prw, " +
                "satu_sehat_specimen_radiologi.id_specimen, " +
                "satu_sehat_observation_radiologi.id_observation, " +
                "IFNULL(satu_sehat_diagnosticreport_radiologi.id_diagnosticreport,'') AS id_diagnosticreport, " +
                "hasil_radiologi.hasil " +
                "FROM reg_periksa " +
                "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis " +
                "INNER JOIN satu_sehat_encounter ON satu_sehat_encounter.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat " +
                "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder " +
                "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_radiologi ON satu_sehat_servicerequest_radiologi.noorder = permintaan_pemeriksaan_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_radiologi ON satu_sehat_servicerequest_radiologi.noorder = satu_sehat_specimen_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = satu_sehat_specimen_radiologi.kd_jenis_prw " +
                "INNER JOIN periksa_radiologi ON periksa_radiologi.no_rawat = permintaan_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = permintaan_radiologi.tgl_hasil " +
                "AND periksa_radiologi.jam = permintaan_radiologi.jam_hasil " +
                "AND periksa_radiologi.dokter_perujuk = permintaan_radiologi.dokter_perujuk " +
                "INNER JOIN hasil_radiologi ON periksa_radiologi.no_rawat = hasil_radiologi.no_rawat " +
                "AND periksa_radiologi.tgl_periksa = hasil_radiologi.tgl_periksa " +
                "AND periksa_radiologi.jam = hasil_radiologi.jam " +
                "INNER JOIN satu_sehat_observation_radiologi ON satu_sehat_specimen_radiologi.noorder = satu_sehat_observation_radiologi.noorder " +
                "AND satu_sehat_specimen_radiologi.kd_jenis_prw = satu_sehat_observation_radiologi.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_diagnosticreport_radiologi ON satu_sehat_servicerequest_radiologi.noorder = satu_sehat_diagnosticreport_radiologi.noorder " +
                "AND satu_sehat_servicerequest_radiologi.kd_jenis_prw = satu_sehat_diagnosticreport_radiologi.kd_jenis_prw " +
                "INNER JOIN pegawai ON periksa_radiologi.kd_dokter = pegawai.nik " +
                "WHERE reg_periksa.status_lanjut = 'Ranap' AND "+filterTanggalRawat()+"");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktpdokter").equals("")) &&
                        rs.getString("id_diagnosticreport").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderDr = rs.getString("noorder");
                                String idImaging = getImagingStudyID(noorderDr);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/" + koneksiDB.IDSATUSEHAT() + "/rad\"," +
                                                "\"use\": \"official\"," +
                                                "\"value\": \"" + noorderDr + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                    "\"code\": \"RAD\"," +
                                                    "\"display\": \"Radiology\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"," +
                                                    "\"system\": \"" + rs.getString("system") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}]," +
                                            "\"result\": [{" +
                                                "\"reference\": \"Observation/" + rs.getString("id_observation") + "\"" +
                                            "}]," +
                                            "\"basedOn\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            (idImaging.equals("") ? "" : "\"imagingStudy\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"conclusion\": \"" + jsonEscape(rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ")) + "\"" + // [juli] escape
                                        "}";
                                TeksArea.append("URL : " + link + "/DiagnosticReport\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_radiologi", "?,?,?", "No.Order", 3, new String[]{
                                        noorderDr,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + (ea instanceof org.springframework.web.client.HttpStatusCodeException ? " " + ((org.springframework.web.client.HttpStatusCodeException) ea).getResponseBodyAsString() : "") + "\n"); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif Radiologi Ranap : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Radiologi Ranap : " + e);
        }

        // ======= USG Kandungan =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT h.no_rawat, rp.no_rkm_medis, p.nm_pasien, p.no_ktp, " +
                "h.kd_dokter, peg.nama, peg.no_ktp AS ktpdokter, " +
                "sse.id_encounter, ou.noorder, " +
                "DATE(h.tanggal) AS tgl_hasil, TIME(h.tanggal) AS jam_hasil, " +
                "h.diagnosa_klinis, j.nm_perawatan, " +
                "smr.code, smr.system, smr.display, " +
                "ssr.id_servicerequest, ou.kd_jenis_prw, " +
                "sp.id_specimen, sou.id_observation, " +
                "IFNULL(sdr.id_diagnosticreport,'') AS id_diagnosticreport, " +
                "h.kesimpulan AS hasil " +
                "FROM hasil_pemeriksaan_usg h " +
                "INNER JOIN reg_periksa rp ON rp.no_rawat = h.no_rawat " +
                "INNER JOIN pasien p ON p.no_rkm_medis = rp.no_rkm_medis " +
                "INNER JOIN pegawai peg ON peg.nik = h.kd_dokter " +
                "INNER JOIN satu_sehat_encounter sse ON sse.no_rawat = h.no_rawat " +
                "INNER JOIN pengiriman_orthanc_usg ou ON ou.no_rawat = h.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j ON j.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr ON smr.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_usg ssr " +
                "  ON ssr.noorder = ou.noorder AND ssr.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_usg sp " +
                "  ON sp.noorder = ou.noorder AND sp.kd_jenis_prw = ou.kd_jenis_prw " +
                "INNER JOIN satu_sehat_observation_usg sou " +
                "  ON sou.noorder = ou.noorder AND sou.kd_jenis_prw = ou.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_diagnosticreport_usg sdr " +
                "  ON sdr.noorder = ou.noorder AND sdr.kd_jenis_prw = ou.kd_jenis_prw " +
                "WHERE ou.tgl_permintaan BETWEEN ? AND ?");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktpdokter").equals("")) &&
                        rs.getString("id_diagnosticreport").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderDr = rs.getString("noorder");
                                String idImaging = getImagingStudyID(noorderDr);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/" + koneksiDB.IDSATUSEHAT() + "/rad\"," +
                                                "\"use\": \"official\"," +
                                                "\"value\": \"" + noorderDr + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                    "\"code\": \"RAD\"," +
                                                    "\"display\": \"Radiology\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"," +
                                                    "\"system\": \"" + rs.getString("system") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}]," +
                                            "\"result\": [{" +
                                                "\"reference\": \"Observation/" + rs.getString("id_observation") + "\"" +
                                            "}]," +
                                            "\"basedOn\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            (idImaging.equals("") ? "" : "\"imagingStudy\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"conclusion\": \"" + jsonEscape(rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ")) + "\"" + // [juli] escape
                                        "}";
                                TeksArea.append("URL : " + link + "/DiagnosticReport\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_usg", "?,?,?", "No.Order", 3, new String[]{
                                        noorderDr,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + (ea instanceof org.springframework.web.client.HttpStatusCodeException ? " " + ((org.springframework.web.client.HttpStatusCodeException) ea).getResponseBodyAsString() : "") + "\n"); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif USG Kandungan : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi USG Kandungan : " + e);
        }

        // ======= USG Gynecologi =======
        try {
            ps = koneksi.prepareStatement(
                "SELECT g.no_rawat, rp2.no_rkm_medis, p2.nm_pasien, p2.no_ktp, " +
                "g.kd_dokter, peg2.nama, peg2.no_ktp AS ktpdokter, " +
                "sse2.id_encounter, ou2.noorder, " +
                "DATE(g.tanggal) AS tgl_hasil, TIME(g.tanggal) AS jam_hasil, " +
                "g.diagnosa_klinis, j2.nm_perawatan, " +
                "smr2.code, smr2.system, smr2.display, " +
                "ssr2.id_servicerequest, ou2.kd_jenis_prw, " +
                "sp2.id_specimen, sou2.id_observation, " +
                "IFNULL(sdr2.id_diagnosticreport,'') AS id_diagnosticreport, " +
                "g.kesimpulan AS hasil " +
                "FROM hasil_pemeriksaan_usg_gynecologi g " +
                "INNER JOIN reg_periksa rp2 ON rp2.no_rawat = g.no_rawat " +
                "INNER JOIN pasien p2 ON p2.no_rkm_medis = rp2.no_rkm_medis " +
                "INNER JOIN pegawai peg2 ON peg2.nik = g.kd_dokter " +
                "INNER JOIN satu_sehat_encounter sse2 ON sse2.no_rawat = g.no_rawat " +
                "INNER JOIN pengiriman_orthanc_usg ou2 ON ou2.no_rawat = g.no_rawat " +
                "INNER JOIN jns_perawatan_radiologi j2 ON j2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_mapping_radiologi smr2 ON smr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_servicerequest_usg ssr2 " +
                "  ON ssr2.noorder = ou2.noorder AND ssr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_specimen_usg sp2 " +
                "  ON sp2.noorder = ou2.noorder AND sp2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "INNER JOIN satu_sehat_observation_usg sou2 " +
                "  ON sou2.noorder = ou2.noorder AND sou2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "LEFT JOIN satu_sehat_diagnosticreport_usg sdr2 " +
                "  ON sdr2.noorder = ou2.noorder AND sdr2.kd_jenis_prw = ou2.kd_jenis_prw " +
                "WHERE ou2.tgl_permintaan BETWEEN ? AND ?");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                while (rs.next()) {
                    if ((!rs.getString("no_ktp").equals("")) &&
                        (!rs.getString("ktpdokter").equals("")) &&
                        rs.getString("id_diagnosticreport").equals("")) {
                        try {
                            idpraktisi = cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien   = cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"), rs.getString("no_rawat"));
                            try {
                                String noorderDr = rs.getString("noorder");
                                String idImaging = getImagingStudyID(noorderDr);

                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer " + getToken());
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [{" +
                                                "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/" + koneksiDB.IDSATUSEHAT() + "/rad\"," +
                                                "\"use\": \"official\"," +
                                                "\"value\": \"" + noorderDr + "." + rs.getString("kd_jenis_prw") + "\"" +
                                            "}]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [{" +
                                                "\"coding\": [{" +
                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                    "\"code\": \"RAD\"," +
                                                    "\"display\": \"Radiology\"" +
                                                "}]" +
                                            "}]," +
                                            "\"code\": {" +
                                                "\"coding\": [{" +
                                                    "\"code\": \"" + rs.getString("code") + "\"," +
                                                    "\"display\": \"" + rs.getString("display") + "\"," +
                                                    "\"system\": \"" + rs.getString("system") + "\"" +
                                                "}]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/" + idpasien + "\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/" + rs.getString("id_encounter") + "\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"issued\": \"" + rs.getString("tgl_hasil") + "T" + rs.getString("jam_hasil") + "+07:00\"," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Practitioner/" + idpraktisi + "\"" +
                                            "}]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/" + rs.getString("id_specimen") + "\"" +
                                            "}]," +
                                            "\"result\": [{" +
                                                "\"reference\": \"Observation/" + rs.getString("id_observation") + "\"" +
                                            "}]," +
                                            "\"basedOn\": [{" +
                                                "\"reference\": \"ServiceRequest/" + rs.getString("id_servicerequest") + "\"" +
                                            "}]," +
                                            (idImaging.equals("") ? "" : "\"imagingStudy\": [{\"reference\": \"ImagingStudy/" + idImaging + "\"}],") +
                                            "\"conclusion\": \"" + jsonEscape(rs.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>").replaceAll("\t", " ")) + "\"" + // [juli] escape
                                        "}";
                                TeksArea.append("URL : " + link + "/DiagnosticReport\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : " + json + "\n");
                                requestEntity = new HttpEntity(json, headers);
                                json = api.getRest().exchange(link + "/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                TeksArea.append("Result JSON : " + json + "\n");
                                root     = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if (!response.asText().equals("")) {
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_usg", "?,?,?", "No.Order", 3, new String[]{
                                        noorderDr,
                                        rs.getString("kd_jenis_prw"),
                                        response.asText()
                                    });
                                }
                            } catch (Exception ea) {
                                TeksArea.append("Notifikasi Bridging : " + ea + (ea instanceof org.springframework.web.client.HttpStatusCodeException ? " " + ((org.springframework.web.client.HttpStatusCodeException) ea).getResponseBodyAsString() : "") + "\n"); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : " + ef);
                        }
                    }
                    // Jeda antar baris supaya tidak menembak endpoint SatuSehat beruntun tanpa henti
                    try { Thread.sleep(400); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception e) {
                System.out.println("Notif USG Gynecologi : " + e);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception e) {
            System.out.println("Notifikasi USG Gynecologi : " + e);
        }
    }
    
    private String getImagingStudyID(String cari) {
        String idImaging = "";
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("Authorization", "Bearer " + getToken());
            HttpEntity reqEnt = new HttpEntity(h);
            String url = link + "/ImagingStudy?identifier=http://sys-ids.kemkes.go.id/acsn/" + koneksiDB.IDSATUSEHAT() + "|" + cari;
            System.out.println("URL GET ImagingStudy : " + url);
            String resJson = api.getRestDenganTimeout(30).exchange(url, HttpMethod.GET, reqEnt, String.class).getBody();
            JsonNode resRoot = mapper.readTree(resJson);
            for (JsonNode list : resRoot.path("entry")) {
                String id = list.path("resource").path("id").asText();
                if (id != null && !id.isEmpty()) { idImaging = id; break; }
            }
        } catch (Exception e) {
            idImaging = "";
            System.out.println("Notifikasi get ImagingStudy: " + e);
        }
        return idImaging;
    }

    /**
     * Sisipkan referensi ImagingStudy ke Observation (derivedFrom) & DiagnosticReport (imagingStudy)
     * yang sudah terkirim untuk noorder ini (GET -> ubah 1 field -> PUT). Untuk data lama yang
     * dikirim sebelum ImagingStudy ada.
     */
    private String embedImagingStudyService(String noorder, String jenis, String idImaging) {
        if (idImaging == null || idImaging.trim().isEmpty()) return "ID ImagingStudy kosong";
        boolean usg = "usg".equalsIgnoreCase(jenis);
        int[] o = embedSatu("Observation", usg ? "satu_sehat_observation_usg" : "satu_sehat_observation_radiologi",
                  "id_observation", "derivedFrom", noorder, idImaging);
        int[] d = embedSatu("DiagnosticReport", usg ? "satu_sehat_diagnosticreport_usg" : "satu_sehat_diagnosticreport_radiologi",
                  "id_diagnosticreport", "imagingStudy", noorder, idImaging);
        if (o[1] == 0 && d[1] == 0) return "Belum ada Observation/DiagnosticReport";
        return "Tertaut Obs " + o[0] + "/" + o[1] + ", DR " + d[0] + "/" + d[1];
    }

    // return: {jumlah tertaut, jumlah total baris resource untuk noorder ini}
    private int[] embedSatu(String resourceType, String tabel, String kolomId, String field, String noorder, String idImaging) {
        int total = 0, tertaut = 0;
        try (PreparedStatement ps = koneksi.prepareStatement("select " + kolomId + " from " + tabel + " where noorder=?")) {
            ps.setString(1, noorder);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString(kolomId);
                    if (id == null || id.trim().isEmpty()) continue;
                    total++;
                    try {
                        HttpHeaders h = new HttpHeaders();
                        h.setContentType(MediaType.APPLICATION_JSON);
                        h.add("Authorization", "Bearer " + getToken());
                        String body = api.getRestDenganTimeout(30).exchange(link + "/" + resourceType + "/" + id.trim(),
                                HttpMethod.GET, new HttpEntity(h), String.class).getBody();
                        JsonNode root = mapper.readTree(body);
                        if (!root.isObject()) continue;
                        com.fasterxml.jackson.databind.node.ObjectNode obj = (com.fasterxml.jackson.databind.node.ObjectNode) root;
                        obj.remove("meta");
                        obj.remove("text");
                        String refWanted = "ImagingStudy/" + idImaging;
                        com.fasterxml.jackson.databind.node.ArrayNode arr;
                        boolean sudah = false;
                        if (obj.has(field) && obj.get(field).isArray()) {
                            arr = (com.fasterxml.jackson.databind.node.ArrayNode) obj.get(field);
                            for (JsonNode n : arr) {
                                if (refWanted.equals(n.path("reference").asText())) { sudah = true; break; }
                            }
                        } else {
                            obj.remove(field);
                            arr = obj.putArray(field);
                        }
                        if (sudah) { tertaut++; continue; }
                        arr.addObject().put("reference", refWanted);
                        api.getRestDenganTimeout(30).exchange(link + "/" + resourceType + "/" + id.trim(),
                                HttpMethod.PUT, new HttpEntity(mapper.writeValueAsString(obj), h), String.class).getBody();
                        tertaut++;
                        System.out.println(">>> [EMBED] " + resourceType + "/" + id.trim() + " + " + refWanted);
                    } catch (Exception e) {
                        System.out.println("Notif embed " + resourceType + "/" + id + " : " + e);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif embedSatu " + tabel + " : " + e);
        }
        return new int[]{tertaut, total};
    }

    /**
     * Pass TERPISAH untuk menautkan ImagingStudy ke Observation/DiagnosticReport LAMA
     * (yang sudah terkirim sebelum ImagingStudy ada). Dijalankan di AKHIR siklus dengan
     * batas jumlah baris + anggaran waktu, supaya proses embed yang lambat TIDAK menahan
     * langkah lain di depannya (Observation/DiagnosticReport radiologi). Data BARU tidak
     * perlu lewat sini karena Observation/DiagnosticReport sudah menyertakan referensi
     * ImagingStudy langsung saat POST.
     */
    private void embedImagingStudyBacklog() {
        final long deadline = System.currentTimeMillis() + 3L * 60L * 1000L; // anggaran 3 menit / siklus
        java.util.List<String[]> antre = new java.util.ArrayList<>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // Tanpa kolom penanda di DB: ambil kandidat, saring pakai Set di memori.
            ps = koneksi.prepareStatement(
                "select noorder, jenis, id_imagingstudy from satu_sehat_imagingstudy "
              + "where id_imagingstudy is not null and id_imagingstudy<>'' "
              + "order by tgl_kirim desc limit 200");
            rs = ps.executeQuery();
            while (rs.next()) {
                String noorder = rs.getString("noorder");
                if (imagingStudySudahEmbed.contains(noorder)) continue;
                antre.add(new String[]{ noorder, rs.getString("jenis"), rs.getString("id_imagingstudy") });
            }
        } catch (Exception e) {
            System.out.println("Notif embedImagingStudyBacklog (query) : " + e);
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); } catch (Exception e) {}
        }

        int diproses = 0;
        for (String[] r : antre) {
            if (System.currentTimeMillis() > deadline) {
                System.out.println(">>> [EMBED] Anggaran waktu habis, sisa " + (antre.size() - diproses) + " baris ditunda ke siklus berikutnya");
                break;
            }
            try {
                String status = embedImagingStudyService(r[0], r[1], r[2]);
                // Berhasil diproses (apa pun hasilnya: tertaut / belum ada Obs-DR) -> jangan ulang lagi
                // selama service hidup. Kalau error, biarkan dicoba lagi siklus berikut.
                imagingStudySudahEmbed.add(r[0]);
                System.out.println(">>> [EMBED] " + r[1] + " " + r[0] + " : " + status);
            } catch (Exception e) {
                System.out.println("Notif embedImagingStudyBacklog (" + r[0] + ") : " + e);
            }
            diproses++;
            try { Thread.sleep(300); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        if (diproses > 0) System.out.println(">>> [EMBED] Backlog embed diproses: " + diproses + " baris");
    }
    
    private void servicerequestlabpk() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_lab.noorder,permintaan_lab.tgl_permintaan,permintaan_lab.jam_permintaan,permintaan_lab.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "ifnull(satu_sehat_servicerequest_lab.id_servicerequest,'') as id_servicerequest,permintaan_detail_permintaan_lab.id_template,permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "left join satu_sehat_servicerequest_lab on satu_sehat_servicerequest_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "where permintaan_lab.tgl_sampel != '0000-00-00' and reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_servicerequest").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"ServiceRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/servicerequest/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"active\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://snomed.info/sct\"," +
                                                            "\"code\": \"108252007\"," +
                                                            "\"display\": \"Laboratory procedure\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "],"+
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\": \""+rs.getString("Pemeriksaan")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Permintaan "+rs.getString("Pemeriksaan")+" atas nama pasien "+rs.getString("nm_pasien")+" No.RM "+rs.getString("no_rkm_medis")+" No.Rawat "+rs.getString("no_rawat")+", pada tanggal "+rs.getString("tgl_permintaan")+" "+rs.getString("jam_permintaan")+"\"" +
                                            "}," +
                                            "\"authoredOn\" : \""+rs.getString("tgl_permintaan")+"T"+rs.getString("jam_permintaan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"display\": \"Ruang Laborat/Petugas Laborat\"" +
                                            "}]," +
                                            "\"reasonCode\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("diagnosa_klinis")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/ServiceRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/ServiceRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_servicerequest_lab","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_lab.noorder,permintaan_lab.tgl_permintaan,permintaan_lab.jam_permintaan,permintaan_lab.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "ifnull(satu_sehat_servicerequest_lab.id_servicerequest,'') as id_servicerequest,permintaan_detail_permintaan_lab.id_template,permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "left join satu_sehat_servicerequest_lab on satu_sehat_servicerequest_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_servicerequest").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"ServiceRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/servicerequest/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"active\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://snomed.info/sct\"," +
                                                            "\"code\": \"108252007\"," +
                                                            "\"display\": \"Laboratory procedure\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "],"+
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\": \""+rs.getString("Pemeriksaan")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Permintaan "+rs.getString("Pemeriksaan")+" atas nama pasien "+rs.getString("nm_pasien")+" No.RM "+rs.getString("no_rkm_medis")+" No.Rawat "+rs.getString("no_rawat")+", pada tanggal "+rs.getString("tgl_permintaan")+" "+rs.getString("jam_permintaan")+"\"" +
                                            "}," +
                                            "\"authoredOn\" : \""+rs.getString("tgl_permintaan")+"T"+rs.getString("jam_permintaan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"display\": \"Ruang Laborat/Petugas Laborat\"" +
                                            "}]," +
                                            "\"reasonCode\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("diagnosa_klinis")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/ServiceRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/ServiceRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_servicerequest_lab","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void servicerequestlabmb() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_labmb.noorder,permintaan_labmb.tgl_permintaan,permintaan_labmb.jam_permintaan,permintaan_labmb.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "ifnull(satu_sehat_servicerequest_lab_mb.id_servicerequest,'') as id_servicerequest,permintaan_detail_permintaan_labmb.id_template,permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "left join satu_sehat_servicerequest_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_servicerequest").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"ServiceRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/servicerequest/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"active\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://snomed.info/sct\"," +
                                                            "\"code\": \"108252007\"," +
                                                            "\"display\": \"Laboratory procedure\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "],"+
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\": \""+rs.getString("Pemeriksaan")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Permintaan "+rs.getString("Pemeriksaan")+" atas nama pasien "+rs.getString("nm_pasien")+" No.RM "+rs.getString("no_rkm_medis")+" No.Rawat "+rs.getString("no_rawat")+", pada tanggal "+rs.getString("tgl_permintaan")+" "+rs.getString("jam_permintaan")+"\"" +
                                            "}," +
                                            "\"authoredOn\" : \""+rs.getString("tgl_permintaan")+"T"+rs.getString("jam_permintaan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"display\": \"Ruang Laborat/Petugas Laborat\"" +
                                            "}]," +
                                            "\"reasonCode\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("diagnosa_klinis")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/ServiceRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/ServiceRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_servicerequest_lab","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,reg_periksa.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_labmb.noorder,permintaan_labmb.tgl_permintaan,permintaan_labmb.jam_permintaan,permintaan_labmb.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "ifnull(satu_sehat_servicerequest_lab_mb.id_servicerequest,'') as id_servicerequest,permintaan_detail_permintaan_labmb.id_template,permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "left join satu_sehat_servicerequest_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_servicerequest").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"ServiceRequest\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/servicerequest/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"active\"," +
                                            "\"intent\": \"order\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://snomed.info/sct\"," +
                                                            "\"code\": \"108252007\"," +
                                                            "\"display\": \"Laboratory procedure\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "],"+
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]," +
                                                "\"text\": \""+rs.getString("Pemeriksaan")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Permintaan "+rs.getString("Pemeriksaan")+" atas nama pasien "+rs.getString("nm_pasien")+" No.RM "+rs.getString("no_rkm_medis")+" No.Rawat "+rs.getString("no_rawat")+", pada tanggal "+rs.getString("tgl_permintaan")+" "+rs.getString("jam_permintaan")+"\"" +
                                            "}," +
                                            "\"authoredOn\" : \""+rs.getString("tgl_permintaan")+"T"+rs.getString("jam_permintaan")+"+07:00\"," +
                                            "\"requester\": {" +
                                                "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\": \""+rs.getString("nama")+"\"" +
                                            "}," +
                                            "\"performer\": [{" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"display\": \"Ruang Laborat/Petugas Laborat\"" +
                                            "}]," +
                                            "\"reasonCode\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("diagnosa_klinis")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/ServiceRequest");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/ServiceRequest", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_servicerequest_lab","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void specimenlabpk() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_lab.noorder,"+
                   "permintaan_lab.tgl_sampel,permintaan_lab.jam_sampel,template_laboratorium.Pemeriksaan,"+
                   "satu_sehat_mapping_lab.sampel_code,satu_sehat_mapping_lab.sampel_system,satu_sehat_mapping_lab.sampel_display,satu_sehat_servicerequest_lab.id_servicerequest,"+
                   "permintaan_detail_permintaan_lab.id_template,ifnull(satu_sehat_specimen_lab.id_specimen,'') as id_specimen,permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab on satu_sehat_servicerequest_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "left join satu_sehat_specimen_lab on satu_sehat_servicerequest_lab.noorder=satu_sehat_specimen_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=satu_sehat_specimen_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=satu_sehat_specimen_lab.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_specimen").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/specimen/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("sampel_system")+"\"," +
                                                        "\"code\": \""+rs.getString("sampel_code")+"\"," +
                                                        "\"display\": \""+rs.getString("sampel_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"request\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"receivedTime\": \""+rs.getString("tgl_sampel")+"T"+rs.getString("jam_sampel")+"+07:00\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Specimen");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_specimen_lab","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_lab.noorder,"+
                   "permintaan_lab.tgl_sampel,permintaan_lab.jam_sampel,template_laboratorium.Pemeriksaan,"+
                   "satu_sehat_mapping_lab.sampel_code,satu_sehat_mapping_lab.sampel_system,satu_sehat_mapping_lab.sampel_display,satu_sehat_servicerequest_lab.id_servicerequest,"+
                   "permintaan_detail_permintaan_lab.id_template,ifnull(satu_sehat_specimen_lab.id_specimen,'') as id_specimen,permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab on satu_sehat_servicerequest_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "left join satu_sehat_specimen_lab on satu_sehat_servicerequest_lab.noorder=satu_sehat_specimen_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=satu_sehat_specimen_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=satu_sehat_specimen_lab.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_specimen").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/specimen/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("sampel_system")+"\"," +
                                                        "\"code\": \""+rs.getString("sampel_code")+"\"," +
                                                        "\"display\": \""+rs.getString("sampel_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"request\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"receivedTime\": \""+rs.getString("tgl_sampel")+"T"+rs.getString("jam_sampel")+"+07:00\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Specimen");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_specimen_lab","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void specimenlabmb() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_labmb.noorder,"+
                   "permintaan_labmb.tgl_sampel,permintaan_labmb.jam_sampel,template_laboratorium.Pemeriksaan,"+
                   "satu_sehat_mapping_lab.sampel_code,satu_sehat_mapping_lab.sampel_system,satu_sehat_mapping_lab.sampel_display,satu_sehat_servicerequest_lab_mb.id_servicerequest,"+
                   "permintaan_detail_permintaan_labmb.id_template,ifnull(satu_sehat_specimen_lab_mb.id_specimen,'') as id_specimen,permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "left join satu_sehat_specimen_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=satu_sehat_specimen_lab_mb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=satu_sehat_specimen_lab_mb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=satu_sehat_specimen_lab_mb.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_specimen").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/specimen/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("sampel_system")+"\"," +
                                                        "\"code\": \""+rs.getString("sampel_code")+"\"," +
                                                        "\"display\": \""+rs.getString("sampel_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"request\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"receivedTime\": \""+rs.getString("tgl_sampel")+"T"+rs.getString("jam_sampel")+"+07:00\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Specimen");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_specimen_lab_mb","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_labmb.noorder,"+
                   "permintaan_labmb.tgl_sampel,permintaan_labmb.jam_sampel,template_laboratorium.Pemeriksaan,"+
                   "satu_sehat_mapping_lab.sampel_code,satu_sehat_mapping_lab.sampel_system,satu_sehat_mapping_lab.sampel_display,satu_sehat_servicerequest_lab_mb.id_servicerequest,"+
                   "permintaan_detail_permintaan_labmb.id_template,ifnull(satu_sehat_specimen_lab_mb.id_specimen,'') as id_specimen,permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "left join satu_sehat_specimen_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=satu_sehat_specimen_lab_mb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=satu_sehat_specimen_lab_mb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=satu_sehat_specimen_lab_mb.kd_jenis_prw "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_specimen").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Specimen\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/specimen/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"available\"," +
                                            "\"type\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("sampel_system")+"\"," +
                                                        "\"code\": \""+rs.getString("sampel_code")+"\"," +
                                                        "\"display\": \""+rs.getString("sampel_display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"request\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"receivedTime\": \""+rs.getString("tgl_sampel")+"T"+rs.getString("jam_sampel")+"+07:00\"" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Specimen");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Specimen", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_specimen_lab_mb","?,?,?,?","No.Rawat",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void observationlabpk() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select distinct reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_lab.noorder,"+
                   "permintaan_lab.tgl_hasil,permintaan_lab.jam_hasil,template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,"+
                   "satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,detail_periksa_lab.nilai,detail_periksa_lab.nilai_rujukan,"+
                   "detail_periksa_lab.keterangan,permintaan_detail_permintaan_lab.id_template,satu_sehat_specimen_lab.id_specimen,"+
                   "periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,"+
                   "ifnull(satu_sehat_observation_lab.id_observation,'') as id_observation,detail_periksa_lab.kd_jenis_prw,template_laboratorium.satuan "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_specimen_lab on satu_sehat_specimen_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_specimen_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_specimen_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_lab.no_rawat and periksa_lab.tgl_periksa=permintaan_lab.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_lab.jam_hasil and periksa_lab.dokter_perujuk=permintaan_lab.dokter_perujuk "+
                   "and periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "inner join detail_periksa_lab on periksa_lab.no_rawat=detail_periksa_lab.no_rawat and periksa_lab.tgl_periksa=detail_periksa_lab.tgl_periksa "+
                   "and periksa_lab.jam=detail_periksa_lab.jam "+
                   "and detail_periksa_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and detail_periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "left join satu_sehat_observation_lab on satu_sehat_specimen_lab.noorder=satu_sehat_observation_lab.noorder "+
                   "and satu_sehat_specimen_lab.id_template=satu_sehat_observation_lab.id_template "+
                   "and satu_sehat_specimen_lab.kd_jenis_prw=satu_sehat_observation_lab.kd_jenis_prw "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_observation").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/observation/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"laboratory\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Hasil Pemeriksaan Lab "+rs.getString("Pemeriksaan")+" No.Rawat "+rs.getString("no_rawat")+", Atas Nama Pasien "+rs.getString("nm_pasien")+", No.RM "+rs.getString("no_rkm_medis")+", Pada Tanggal "+rs.getString("tgl_hasil")+" "+rs.getString("jam_hasil")+"\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"valueString\": \""+("Hasil Lab : "+rs.getString("nilai")+" "+rs.getString("satuan")+", Nilai Rujukan : "+rs.getString("nilai_rujukan")+(rs.getString("keterangan").equals("")?"":", Keterangan : "+rs.getString("keterangan"))).replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observation_lab","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select distinct reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_lab.noorder,"+
                   "permintaan_lab.tgl_hasil,permintaan_lab.jam_hasil,template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,"+
                   "satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,detail_periksa_lab.nilai,detail_periksa_lab.nilai_rujukan,"+
                   "detail_periksa_lab.keterangan,permintaan_detail_permintaan_lab.id_template,satu_sehat_specimen_lab.id_specimen,"+
                   "periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,"+
                   "ifnull(satu_sehat_observation_lab.id_observation,'') as id_observation,detail_periksa_lab.kd_jenis_prw,template_laboratorium.satuan "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_specimen_lab on satu_sehat_specimen_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_specimen_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_specimen_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_lab.no_rawat and periksa_lab.tgl_periksa=permintaan_lab.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_lab.jam_hasil and periksa_lab.dokter_perujuk=permintaan_lab.dokter_perujuk "+
                   "and periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "inner join detail_periksa_lab on periksa_lab.no_rawat=detail_periksa_lab.no_rawat and periksa_lab.tgl_periksa=detail_periksa_lab.tgl_periksa "+
                   "and periksa_lab.jam=detail_periksa_lab.jam "+
                   "and detail_periksa_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and detail_periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "left join satu_sehat_observation_lab on satu_sehat_specimen_lab.noorder=satu_sehat_observation_lab.noorder "+
                   "and satu_sehat_specimen_lab.id_template=satu_sehat_observation_lab.id_template "+
                   "and satu_sehat_specimen_lab.kd_jenis_prw=satu_sehat_observation_lab.kd_jenis_prw "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_observation").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/observation/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"laboratory\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Hasil Pemeriksaan Lab "+rs.getString("Pemeriksaan")+" No.Rawat "+rs.getString("no_rawat")+", Atas Nama Pasien "+rs.getString("nm_pasien")+", No.RM "+rs.getString("no_rkm_medis")+", Pada Tanggal "+rs.getString("tgl_hasil")+" "+rs.getString("jam_hasil")+"\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"valueString\": \""+("Hasil Lab : "+rs.getString("nilai")+" "+rs.getString("satuan")+", Nilai Rujukan : "+rs.getString("nilai_rujukan")+(rs.getString("keterangan").equals("")?"":", Keterangan : "+rs.getString("keterangan"))).replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observation_lab","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void observationlabmb() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select distinct reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_labmb.noorder,"+
                   "permintaan_labmb.tgl_hasil,permintaan_labmb.jam_hasil,template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,"+
                   "satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,detail_periksa_lab.nilai,detail_periksa_lab.nilai_rujukan,"+
                   "detail_periksa_lab.keterangan,permintaan_detail_permintaan_labmb.id_template,satu_sehat_specimen_lab_mb.id_specimen,"+
                   "periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,"+
                   "ifnull(satu_sehat_observation_lab_mb.id_observation,'') as id_observation,detail_periksa_lab.kd_jenis_prw,template_laboratorium.satuan "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_specimen_lab_mb on satu_sehat_specimen_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_specimen_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_specimen_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_labmb.no_rawat and periksa_lab.tgl_periksa=permintaan_labmb.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_labmb.jam_hasil and periksa_lab.dokter_perujuk=permintaan_labmb.dokter_perujuk "+
                   "and periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "inner join detail_periksa_lab on periksa_lab.no_rawat=detail_periksa_lab.no_rawat and periksa_lab.tgl_periksa=detail_periksa_lab.tgl_periksa "+
                   "and periksa_lab.jam=detail_periksa_lab.jam "+
                   "and detail_periksa_lab.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and detail_periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "left join satu_sehat_observation_lab_mb on satu_sehat_specimen_lab_mb.noorder=satu_sehat_observation_lab_mb.noorder "+
                   "and satu_sehat_specimen_lab_mb.id_template=satu_sehat_observation_lab_mb.id_template "+
                   "and satu_sehat_specimen_lab_mb.kd_jenis_prw=satu_sehat_observation_lab_mb.kd_jenis_prw "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_observation").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/observation/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"laboratory\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Hasil Pemeriksaan Lab "+rs.getString("Pemeriksaan")+" No.Rawat "+rs.getString("no_rawat")+", Atas Nama Pasien "+rs.getString("nm_pasien")+", No.RM "+rs.getString("no_rkm_medis")+", Pada Tanggal "+rs.getString("tgl_hasil")+" "+rs.getString("jam_hasil")+"\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"valueString\": \""+("Hasil Lab : "+rs.getString("nilai")+" "+rs.getString("satuan")+", Nilai Rujukan : "+rs.getString("nilai_rujukan")+(rs.getString("keterangan").equals("")?"":", Keterangan : "+rs.getString("keterangan"))).replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observation_lab_mb","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select distinct reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,permintaan_labmb.noorder,"+
                   "permintaan_labmb.tgl_hasil,permintaan_labmb.jam_hasil,template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,"+
                   "satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,detail_periksa_lab.nilai,detail_periksa_lab.nilai_rujukan,"+
                   "detail_periksa_lab.keterangan,permintaan_detail_permintaan_labmb.id_template,satu_sehat_specimen_lab_mb.id_specimen,"+
                   "periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,"+
                   "ifnull(satu_sehat_observation_lab_mb.id_observation,'') as id_observation,detail_periksa_lab.kd_jenis_prw,template_laboratorium.satuan "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_specimen_lab_mb on satu_sehat_specimen_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_specimen_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_specimen_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_labmb.no_rawat and periksa_lab.tgl_periksa=permintaan_labmb.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_labmb.jam_hasil and periksa_lab.dokter_perujuk=permintaan_labmb.dokter_perujuk "+
                   "and periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "inner join detail_periksa_lab on periksa_lab.no_rawat=detail_periksa_lab.no_rawat and periksa_lab.tgl_periksa=detail_periksa_lab.tgl_periksa "+
                   "and periksa_lab.jam=detail_periksa_lab.jam "+
                   "and detail_periksa_lab.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and detail_periksa_lab.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "left join satu_sehat_observation_lab_mb on satu_sehat_specimen_lab_mb.noorder=satu_sehat_observation_lab_mb.noorder "+
                   "and satu_sehat_specimen_lab_mb.id_template=satu_sehat_observation_lab_mb.id_template "+
                   "and satu_sehat_specimen_lab_mb.kd_jenis_prw=satu_sehat_observation_lab_mb.kd_jenis_prw "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_observation").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Observation\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/observation/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/observation-category\"," +
                                                            "\"code\": \"laboratory\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \""+rs.getString("system")+"\"," +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"," +
                                                "\"display\": \"Hasil Pemeriksaan Lab "+rs.getString("Pemeriksaan")+" No.Rawat "+rs.getString("no_rawat")+", Atas Nama Pasien "+rs.getString("nm_pasien")+", No.RM "+rs.getString("no_rkm_medis")+", Pada Tanggal "+rs.getString("tgl_hasil")+" "+rs.getString("jam_hasil")+"\"" +
                                            "}," +
                                            "\"specimen\": {" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"valueString\": \""+("Hasil Lab : "+rs.getString("nilai")+" "+rs.getString("satuan")+", Nilai Rujukan : "+rs.getString("nilai_rujukan")+(rs.getString("keterangan").equals("")?"":", Keterangan : "+rs.getString("keterangan"))).replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " ")+"\"" +
                                       "}";
                                TeksArea.append("URL : "+link+"/Observation");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Observation", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_observation_lab_mb","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void diagnosticreportlabpk() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_lab.noorder,permintaan_lab.tgl_hasil,permintaan_lab.jam_hasil,permintaan_lab.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "satu_sehat_servicerequest_lab.id_servicerequest,permintaan_detail_permintaan_lab.id_template,satu_sehat_specimen_lab.id_specimen,"+
                   "satu_sehat_observation_lab.id_observation,ifnull(satu_sehat_diagnosticreport_lab.id_diagnosticreport,'') as id_diagnosticreport,ifnull(saran_kesan_lab.kesan,'') as kesan,"+
                   "template_laboratorium.kd_jenis_prw from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab on satu_sehat_servicerequest_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_lab on satu_sehat_servicerequest_lab.noorder=satu_sehat_specimen_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=satu_sehat_specimen_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=satu_sehat_specimen_lab.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_lab.no_rawat and periksa_lab.tgl_periksa=permintaan_lab.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_lab.jam_hasil and periksa_lab.dokter_perujuk=permintaan_lab.dokter_perujuk "+
                   // [juli] LEFT: saran/kesan opsional (FHIR conclusion 0..1); hasil lab sendiri ada di Observation (result)
                   "left join saran_kesan_lab on periksa_lab.no_rawat=saran_kesan_lab.no_rawat and periksa_lab.tgl_periksa=saran_kesan_lab.tgl_periksa "+
                   "and periksa_lab.jam=saran_kesan_lab.jam "+
                   "inner join satu_sehat_observation_lab on satu_sehat_specimen_lab.noorder=satu_sehat_observation_lab.noorder "+
                   "and satu_sehat_specimen_lab.id_template=satu_sehat_observation_lab.id_template "+
                   "and satu_sehat_specimen_lab.kd_jenis_prw=satu_sehat_observation_lab.kd_jenis_prw "+
                   "left join satu_sehat_diagnosticreport_lab on satu_sehat_servicerequest_lab.noorder=satu_sehat_diagnosticreport_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=satu_sehat_diagnosticreport_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=satu_sehat_diagnosticreport_lab.kd_jenis_prw "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_diagnosticreport").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/"+koneksiDB.IDSATUSEHAT()+"/lab\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                            "\"code\": \"LAB\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"," +
                                                        "\"system\": \""+rs.getString("system")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}]," +
                                            "\"result\": [" +
                                                "{" +
                                                    "\"reference\": \"Observation/"+rs.getString("id_observation")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"basedOn\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]" +
                                            // [juli] conclusion hanya bila saran/kesan diisi, di-escape (kutip/backslash merusak JSON)
                                            (rs.getString("kesan").trim().isEmpty() ? "" :
                                                ",\"conclusion\": \""+jsonEscape(rs.getString("kesan").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " "))+"\"") +
                                        "}";
                                TeksArea.append("URL : "+link+"/DiagnosticReport");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_lab","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea+(ea instanceof org.springframework.web.client.HttpStatusCodeException?" "+((org.springframework.web.client.HttpStatusCodeException)ea).getResponseBodyAsString():"")); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_lab.noorder,permintaan_lab.tgl_hasil,permintaan_lab.jam_hasil,permintaan_lab.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "satu_sehat_servicerequest_lab.id_servicerequest,permintaan_detail_permintaan_lab.id_template,satu_sehat_specimen_lab.id_specimen,"+
                   "satu_sehat_observation_lab.id_observation,ifnull(satu_sehat_diagnosticreport_lab.id_diagnosticreport,'') as id_diagnosticreport,ifnull(saran_kesan_lab.kesan,'') as kesan,"+
                   "template_laboratorium.kd_jenis_prw from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_lab on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_lab on permintaan_detail_permintaan_lab.noorder=permintaan_lab.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab on satu_sehat_servicerequest_lab.noorder=permintaan_detail_permintaan_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=permintaan_detail_permintaan_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=permintaan_detail_permintaan_lab.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_lab on satu_sehat_servicerequest_lab.noorder=satu_sehat_specimen_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=satu_sehat_specimen_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=satu_sehat_specimen_lab.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_lab.no_rawat and periksa_lab.tgl_periksa=permintaan_lab.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_lab.jam_hasil and periksa_lab.dokter_perujuk=permintaan_lab.dokter_perujuk "+
                   // [juli] LEFT: saran/kesan opsional (FHIR conclusion 0..1); hasil lab sendiri ada di Observation (result)
                   "left join saran_kesan_lab on periksa_lab.no_rawat=saran_kesan_lab.no_rawat and periksa_lab.tgl_periksa=saran_kesan_lab.tgl_periksa "+
                   "and periksa_lab.jam=saran_kesan_lab.jam "+
                   "inner join satu_sehat_observation_lab on satu_sehat_specimen_lab.noorder=satu_sehat_observation_lab.noorder "+
                   "and satu_sehat_specimen_lab.id_template=satu_sehat_observation_lab.id_template "+
                   "and satu_sehat_specimen_lab.kd_jenis_prw=satu_sehat_observation_lab.kd_jenis_prw "+
                   "left join satu_sehat_diagnosticreport_lab on satu_sehat_servicerequest_lab.noorder=satu_sehat_diagnosticreport_lab.noorder "+
                   "and satu_sehat_servicerequest_lab.id_template=satu_sehat_diagnosticreport_lab.id_template "+
                   "and satu_sehat_servicerequest_lab.kd_jenis_prw=satu_sehat_diagnosticreport_lab.kd_jenis_prw "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_diagnosticreport").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/"+koneksiDB.IDSATUSEHAT()+"/lab\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                            "\"code\": \"LAB\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"," +
                                                        "\"system\": \""+rs.getString("system")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}]," +
                                            "\"result\": [" +
                                                "{" +
                                                    "\"reference\": \"Observation/"+rs.getString("id_observation")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"basedOn\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]" +
                                            // [juli] conclusion hanya bila saran/kesan diisi, di-escape (kutip/backslash merusak JSON)
                                            (rs.getString("kesan").trim().isEmpty() ? "" :
                                                ",\"conclusion\": \""+jsonEscape(rs.getString("kesan").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " "))+"\"") +
                                        "}";
                                TeksArea.append("URL : "+link+"/DiagnosticReport");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_lab","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea+(ea instanceof org.springframework.web.client.HttpStatusCodeException?" "+((org.springframework.web.client.HttpStatusCodeException)ea).getResponseBodyAsString():"")); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void diagnosticreportlabmb() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_labmb.noorder,permintaan_labmb.tgl_hasil,permintaan_labmb.jam_hasil,permintaan_labmb.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "satu_sehat_servicerequest_lab_mb.id_servicerequest,permintaan_detail_permintaan_labmb.id_template,satu_sehat_specimen_lab_mb.id_specimen,"+
                   "satu_sehat_observation_lab_mb.id_observation,ifnull(satu_sehat_diagnosticreport_lab_mb.id_diagnosticreport,'') as id_diagnosticreport,ifnull(saran_kesan_lab.kesan,'') as kesan,"+
                   "template_laboratorium.kd_jenis_prw from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=satu_sehat_specimen_lab_mb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=satu_sehat_specimen_lab_mb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=satu_sehat_specimen_lab_mb.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_labmb.no_rawat and periksa_lab.tgl_periksa=permintaan_labmb.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_labmb.jam_hasil and periksa_lab.dokter_perujuk=permintaan_labmb.dokter_perujuk "+
                   // [juli] LEFT: saran/kesan opsional (FHIR conclusion 0..1); hasil lab sendiri ada di Observation (result)
                   "left join saran_kesan_lab on periksa_lab.no_rawat=saran_kesan_lab.no_rawat and periksa_lab.tgl_periksa=saran_kesan_lab.tgl_periksa "+
                   "and periksa_lab.jam=saran_kesan_lab.jam "+
                   "inner join satu_sehat_observation_lab_mb on satu_sehat_specimen_lab_mb.noorder=satu_sehat_observation_lab_mb.noorder "+
                   "and satu_sehat_specimen_lab_mb.id_template=satu_sehat_observation_lab_mb.id_template "+
                   "and satu_sehat_specimen_lab_mb.kd_jenis_prw=satu_sehat_observation_lab_mb.kd_jenis_prw "+
                   "left join satu_sehat_diagnosticreport_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=satu_sehat_diagnosticreport_lab_mb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=satu_sehat_diagnosticreport_lab_mb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=satu_sehat_diagnosticreport_lab_mb.kd_jenis_prw "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ralan' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_diagnosticreport").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/"+koneksiDB.IDSATUSEHAT()+"/lab\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                            "\"code\": \"LAB\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"," +
                                                        "\"system\": \""+rs.getString("system")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}]," +
                                            "\"result\": [" +
                                                "{" +
                                                    "\"reference\": \"Observation/"+rs.getString("id_observation")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"basedOn\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]" +
                                            // [juli] conclusion hanya bila saran/kesan diisi, di-escape (kutip/backslash merusak JSON)
                                            (rs.getString("kesan").trim().isEmpty() ? "" :
                                                ",\"conclusion\": \""+jsonEscape(rs.getString("kesan").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " "))+"\"") +
                                        "}";
                                TeksArea.append("URL : "+link+"/DiagnosticReport");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_lab","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea+(ea instanceof org.springframework.web.client.HttpStatusCodeException?" "+((org.springframework.web.client.HttpStatusCodeException)ea).getResponseBodyAsString():"")); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,periksa_lab.kd_dokter,pegawai.nama,pegawai.no_ktp as ktpdokter,"+
                   "satu_sehat_encounter.id_encounter,permintaan_labmb.noorder,permintaan_labmb.tgl_hasil,permintaan_labmb.jam_hasil,permintaan_labmb.diagnosa_klinis,"+
                   "template_laboratorium.Pemeriksaan,satu_sehat_mapping_lab.code,satu_sehat_mapping_lab.system,satu_sehat_mapping_lab.display,"+
                   "satu_sehat_servicerequest_lab_mb.id_servicerequest,permintaan_detail_permintaan_labmb.id_template,satu_sehat_specimen_lab_mb.id_specimen,"+
                   "satu_sehat_observation_lab_mb.id_observation,ifnull(satu_sehat_diagnosticreport_lab_mb.id_diagnosticreport,'') as id_diagnosticreport,ifnull(saran_kesan_lab.kesan,'') as kesan,"+
                   "template_laboratorium.kd_jenis_prw from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat inner join permintaan_labmb on permintaan_labmb.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_detail_permintaan_labmb on permintaan_detail_permintaan_labmb.noorder=permintaan_labmb.noorder "+
                   "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "inner join satu_sehat_mapping_lab on satu_sehat_mapping_lab.id_template=template_laboratorium.id_template "+
                   "inner join satu_sehat_servicerequest_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=permintaan_detail_permintaan_labmb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=permintaan_detail_permintaan_labmb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=permintaan_detail_permintaan_labmb.kd_jenis_prw "+
                   "inner join satu_sehat_specimen_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=satu_sehat_specimen_lab_mb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=satu_sehat_specimen_lab_mb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=satu_sehat_specimen_lab_mb.kd_jenis_prw "+
                   "inner join periksa_lab on periksa_lab.no_rawat=permintaan_labmb.no_rawat and periksa_lab.tgl_periksa=permintaan_labmb.tgl_hasil "+
                   "and periksa_lab.jam=permintaan_labmb.jam_hasil and periksa_lab.dokter_perujuk=permintaan_labmb.dokter_perujuk "+
                   // [juli] LEFT: saran/kesan opsional (FHIR conclusion 0..1); hasil lab sendiri ada di Observation (result)
                   "left join saran_kesan_lab on periksa_lab.no_rawat=saran_kesan_lab.no_rawat and periksa_lab.tgl_periksa=saran_kesan_lab.tgl_periksa "+
                   "and periksa_lab.jam=saran_kesan_lab.jam "+
                   "inner join satu_sehat_observation_lab_mb on satu_sehat_specimen_lab_mb.noorder=satu_sehat_observation_lab_mb.noorder "+
                   "and satu_sehat_specimen_lab_mb.id_template=satu_sehat_observation_lab_mb.id_template "+
                   "and satu_sehat_specimen_lab_mb.kd_jenis_prw=satu_sehat_observation_lab_mb.kd_jenis_prw "+
                   "left join satu_sehat_diagnosticreport_lab_mb on satu_sehat_servicerequest_lab_mb.noorder=satu_sehat_diagnosticreport_lab_mb.noorder "+
                   "and satu_sehat_servicerequest_lab_mb.id_template=satu_sehat_diagnosticreport_lab_mb.id_template "+
                   "and satu_sehat_servicerequest_lab_mb.kd_jenis_prw=satu_sehat_diagnosticreport_lab_mb.kd_jenis_prw "+
                   "inner join pegawai on periksa_lab.kd_dokter=pegawai.nik "+
                   "where reg_periksa.status_lanjut='Ranap' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_diagnosticreport").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"DiagnosticReport\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/diagnostic/"+koneksiDB.IDSATUSEHAT()+"/lab\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("noorder")+"."+rs.getString("id_template")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"final\"," +
                                            "\"category\": [" +
                                                "{" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/v2-0074\"," +
                                                            "\"code\": \"LAB\"," +
                                                            "\"display\": \"Laboratory\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"code\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"code\": \""+rs.getString("code")+"\"," +
                                                        "\"display\": \""+rs.getString("display")+"\"," +
                                                        "\"system\": \""+rs.getString("system")+"\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"" +
                                            "}," +
                                            "\"encounter\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"effectiveDateTime\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"issued\": \""+rs.getString("tgl_hasil")+"T"+rs.getString("jam_hasil")+"+07:00\"," +
                                            "\"performer\": [" +
                                                "{" +
                                                    "\"reference\": \"Practitioner/"+idpraktisi+"\"" +
                                                "}" +
                                            "]," +
                                            "\"specimen\": [{" +
                                                "\"reference\": \"Specimen/"+rs.getString("id_specimen")+"\"" +
                                            "}]," +
                                            "\"result\": [" +
                                                "{" +
                                                    "\"reference\": \"Observation/"+rs.getString("id_observation")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"basedOn\": [" +
                                                "{" +
                                                    "\"reference\": \"ServiceRequest/"+rs.getString("id_servicerequest")+"\"" +
                                                "}" +
                                            "]" +
                                            // [juli] conclusion hanya bila saran/kesan diisi, di-escape (kutip/backslash merusak JSON)
                                            (rs.getString("kesan").trim().isEmpty() ? "" :
                                                ",\"conclusion\": \""+jsonEscape(rs.getString("kesan").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " "))+"\"") +
                                        "}";
                                TeksArea.append("URL : "+link+"/DiagnosticReport");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/DiagnosticReport", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_diagnosticreport_lab","?,?,?,?","No.Order",4,new String[]{
                                        rs.getString("noorder"),rs.getString("kd_jenis_prw"),rs.getString("id_template"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea+(ea instanceof org.springframework.web.client.HttpStatusCodeException?" "+((org.springframework.web.client.HttpStatusCodeException)ea).getResponseBodyAsString():"")); // [juli] alasan penolakan
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void careplan(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pemeriksaan_ralan.rtl,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,pemeriksaan_ralan.jam_rawat,"+
                   "ifnull(satu_sehat_careplan.id_careplan,'') as satu_sehat_careplan "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik "+
                   "left join satu_sehat_careplan on satu_sehat_careplan.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_careplan.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_careplan.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "where pemeriksaan_ralan.rtl<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText()+" ");
                ps.setString(2,Tanggal2.getText()+" ");
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_careplan").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            // [juli] Pasien/petugas belum terdaftar SatuSehat -> referensi kosong pasti ditolak 400: lewati & catat.
                            if(idpraktisi.trim().isEmpty()||idpasien.trim().isEmpty()){
                                TeksArea.append("CarePlan dilewati No.Rawat "+rs.getString("no_rawat")+" - "+rs.getString("nama")
                                    +(idpasien.trim().isEmpty()?" (pasien belum terdaftar SatuSehat)":" (petugas belum terdaftar Practitioner SatuSehat)")+"\n");
                                continue;
                            }
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\" : \"CarePlan\"," +
                                            "\"identifier\" : [{" + // [juli] FHIR CarePlan.identifier 0..* = array (objek ditolak)
                                                "\"system\" : \"http://sys-ids.kemkes.go.id/careplan/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"value\" : \""+rs.getString("no_rawat")+"\"" +
                                            "}]," +
                                            "\"title\" : \"Instruksi Medik dan Keperawatan Pasien\"," +
                                            "\"status\" : \"active\"," +
                                            "\"category\" : [" +
                                                "{" +
                                                    "\"coding\" : [" +
                                                        "{" +
                                                            "\"system\" : \"http://snomed.info/sct\"," +
                                                            "\"code\" : \"736271009\"," +
                                                            "\"display\" : \"Outpatient care plan\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"intent\" : \"plan\"," +
                                            "\"description\" : \""+jsonEscape(rs.getString("rtl").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " "))+"\"," + // [juli] escape
                                            "\"subject\" : {" +
                                                "\"reference\" : \"Patient/"+idpasien+"\"," +
                                                "\"display\" : \""+jsonEscape(rs.getString("nm_pasien"))+"\"" +
                                            "}," +
                                            "\"encounter\" : {" +
                                                "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\","+
                                                "\"display\" : \""+jsonEscape("Kunjungan "+rs.getString("nm_pasien")+" pada tanggal "+rs.getString("tgl_registrasi")+" dengan nomor kunjungan "+rs.getString("no_rawat"))+"\""+
                                            "}," +
                                            "\"created\" : \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"author\" : {" +
                                                "\"reference\" : \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\" : \""+jsonEscape(rs.getString("nama"))+"\"" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/CarePlan");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/CarePlan", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_careplan","?,?,?,?,?","Rencana Perawatan",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e+(e instanceof org.springframework.web.client.HttpStatusCodeException?" "+((org.springframework.web.client.HttpStatusCodeException)e).getResponseBodyAsString():"")); // [juli] alasan penolakan
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pemeriksaan_ranap.rtl,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,pemeriksaan_ranap.jam_rawat,"+
                   "ifnull(satu_sehat_careplan.id_careplan,'') as satu_sehat_careplan "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik "+
                   "left join satu_sehat_careplan on satu_sehat_careplan.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_careplan.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_careplan.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "where pemeriksaan_ranap.rtl<>'' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText()+" ");
                ps.setString(2,Tanggal2.getText()+" ");
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_careplan").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            // [juli] Pasien/petugas belum terdaftar SatuSehat -> referensi kosong pasti ditolak 400: lewati & catat.
                            if(idpraktisi.trim().isEmpty()||idpasien.trim().isEmpty()){
                                TeksArea.append("CarePlan dilewati No.Rawat "+rs.getString("no_rawat")+" - "+rs.getString("nama")
                                    +(idpasien.trim().isEmpty()?" (pasien belum terdaftar SatuSehat)":" (petugas belum terdaftar Practitioner SatuSehat)")+"\n");
                                continue;
                            }
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\" : \"CarePlan\"," +
                                            "\"identifier\" : [{" + // [juli] FHIR CarePlan.identifier 0..* = array (objek ditolak)
                                                "\"system\" : \"http://sys-ids.kemkes.go.id/careplan/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                "\"value\" : \""+rs.getString("no_rawat")+"\"" +
                                            "}]," +
                                            "\"title\" : \"Instruksi Medik dan Keperawatan Pasien\"," +
                                            "\"status\" : \"active\"," +
                                            "\"category\" : [" +
                                                "{" +
                                                    "\"coding\" : [" +
                                                        "{" +
                                                            "\"system\" : \"http://snomed.info/sct\"," +
                                                            "\"code\" : \"736353004\"," +
                                                            "\"display\" : \"Inpatient care plan\"" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"intent\" : \"plan\"," +
                                            "\"description\" : \""+jsonEscape(rs.getString("rtl").replaceAll("(\r\n|\r|\n|\n\r)","<br>").replaceAll("\t", " "))+"\"," + // [juli] escape
                                            "\"subject\" : {" +
                                                "\"reference\" : \"Patient/"+idpasien+"\"," +
                                                "\"display\" : \""+jsonEscape(rs.getString("nm_pasien"))+"\"" +
                                            "}," +
                                            "\"encounter\" : {" +
                                                "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\","+
                                                "\"display\" : \""+jsonEscape("Kunjungan "+rs.getString("nm_pasien")+" pada tanggal "+rs.getString("tgl_registrasi")+" dengan nomor kunjungan "+rs.getString("no_rawat"))+"\""+
                                            "}," +
                                            "\"created\" : \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                            "\"author\" : {" +
                                                "\"reference\" : \"Practitioner/"+idpraktisi+"\"," +
                                                "\"display\" : \""+jsonEscape(rs.getString("nama"))+"\"" +
                                            "}" +
                                        "}";
                                TeksArea.append("URL : "+link+"/CarePlan");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/CarePlan", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_careplan","?,?,?,?,?","Rencana Perawatan",5,new String[]{
                                        rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ranap",response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e+(e instanceof org.springframework.web.client.HttpStatusCodeException?" "+((org.springframework.web.client.HttpStatusCodeException)e).getResponseBodyAsString():"")); // [juli] alasan penolakan
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void medicationstatement(){
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpasien = "";
        String[] arrSplit = null;
        String signa1 = "1";
        String signa2 = "1";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_penyerahan,resep_obat.jam_penyerahan,resep_dokter.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter.aturan_pakai,resep_dokter.no_resep,ifnull(satu_sehat_medicationstatement.id_medicationstatement,'') as id_medicationstatement "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter on resep_dokter.no_resep=resep_obat.no_resep "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationstatement on satu_sehat_medicationstatement.no_resep=resep_dokter.no_resep and satu_sehat_medicationstatement.kode_brng=resep_dokter.kode_brng "+
                   "where reg_periksa.status_lanjut='Ralan' and resep_obat.tgl_penyerahan<>'0000-00-00' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_medicationstatement").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationStatement\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/medicationstatement/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"-"+rs.getString("kode_brng")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/CodeSystem/medication-statement-category\"," +
                                                        "\"code\": \"outpatient\"," +
                                                        "\"display\": \"Outpatient\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"dosage\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dateAsserted\": \""+rs.getString("tgl_penyerahan")+"T"+rs.getString("jam_penyerahan")+"+07:00\"," +
                                            "\"informationSource\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"context\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"note\": [{\"text\": \"Sudah dilakukan proses telaah obat oleh petugas dan obat sudah diserahkan ke pasien\"}]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationStatement");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationStatement", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationstatement","?,?,?","Obat/Alkes",3,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_penyerahan,resep_obat.jam_penyerahan,resep_dokter.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter.aturan_pakai,resep_dokter.no_resep,ifnull(satu_sehat_medicationstatement.id_medicationstatement,'') as id_medicationstatement "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter on resep_dokter.no_resep=resep_obat.no_resep "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationstatement on satu_sehat_medicationstatement.no_resep=resep_dokter.no_resep and satu_sehat_medicationstatement.kode_brng=resep_dokter.kode_brng "+
                   "where reg_periksa.status_lanjut='Ranap' and resep_obat.tgl_penyerahan<>'0000-00-00' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_medicationstatement").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationStatement\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/medicationstatement/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"-"+rs.getString("kode_brng")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/CodeSystem/medication-statement-category\"," +
                                                        "\"code\": \"inpatient\"," +
                                                        "\"display\": \"Inpatient\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"dosage\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dateAsserted\": \""+rs.getString("tgl_penyerahan")+"T"+rs.getString("jam_penyerahan")+"+07:00\"," +
                                            "\"informationSource\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"context\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"note\": [{\"text\": \"Sudah dilakukan proses telaah obat oleh petugas dan obat sudah diserahkan ke pasien\"}]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationStatement");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationStatement", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationstatement","?,?,?","Obat/Alkes",3,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter_racikan_detail.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_penyerahan,resep_obat.jam_penyerahan,resep_dokter_racikan_detail.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter_racikan.aturan_pakai,resep_dokter_racikan.no_resep,ifnull(satu_sehat_medicationstatement_racikan.id_medicationstatement,'') as id_medicationstatement, "+
                   "resep_dokter_racikan_detail.no_racik from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter_racikan on resep_dokter_racikan.no_resep=resep_obat.no_resep "+
                   "inner join resep_dokter_racikan_detail on resep_dokter_racikan_detail.no_resep=resep_dokter_racikan.no_resep and resep_dokter_racikan_detail.no_racik=resep_dokter_racikan.no_racik "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter_racikan_detail.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationstatement_racikan on satu_sehat_medicationstatement_racikan.no_resep=resep_dokter_racikan_detail.no_resep and "+
                   "satu_sehat_medicationstatement_racikan.kode_brng=resep_dokter_racikan_detail.kode_brng and satu_sehat_medicationstatement_racikan.no_racik=resep_dokter_racikan_detail.no_racik "+
                   "where reg_periksa.status_lanjut='Ralan' and resep_obat.tgl_penyerahan<>'0000-00-00' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_medicationstatement").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationStatement\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/medicationstatement/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"-"+rs.getString("kode_brng")+"-"+rs.getString("no_racik")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/CodeSystem/medication-statement-category\"," +
                                                        "\"code\": \"outpatient\"," +
                                                        "\"display\": \"Outpatient\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"dosage\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dateAsserted\": \""+rs.getString("tgl_penyerahan")+"T"+rs.getString("jam_penyerahan")+"+07:00\"," +
                                            "\"informationSource\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"context\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"note\": [{\"text\": \"Sudah dilakukan proses telaah obat oleh petugas dan obat sudah diserahkan ke pasien\"}]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationStatement");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationStatement", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationstatement_racikan","?,?,?,?","Obat/Alkes",4,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),rs.getString("no_racik"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "satu_sehat_encounter.id_encounter,satu_sehat_mapping_obat.obat_code,satu_sehat_mapping_obat.obat_system,"+
                   "resep_dokter_racikan_detail.kode_brng,satu_sehat_mapping_obat.obat_display,satu_sehat_mapping_obat.form_code,satu_sehat_mapping_obat.form_system,satu_sehat_mapping_obat.form_display,"+
                   "satu_sehat_mapping_obat.route_code,satu_sehat_mapping_obat.route_system,satu_sehat_mapping_obat.route_display,satu_sehat_mapping_obat.denominator_code,"+
                   "satu_sehat_mapping_obat.denominator_system,resep_obat.tgl_penyerahan,resep_obat.jam_penyerahan,resep_dokter_racikan_detail.jml,satu_sehat_medication.id_medication,"+
                   "resep_dokter_racikan.aturan_pakai,resep_dokter_racikan.no_resep,ifnull(satu_sehat_medicationstatement_racikan.id_medicationstatement,'') as id_medicationstatement, "+
                   "resep_dokter_racikan_detail.no_racik from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join resep_dokter_racikan on resep_dokter_racikan.no_resep=resep_obat.no_resep "+
                   "inner join resep_dokter_racikan_detail on resep_dokter_racikan_detail.no_resep=resep_dokter_racikan.no_resep and resep_dokter_racikan_detail.no_racik=resep_dokter_racikan.no_racik "+
                   "inner join satu_sehat_mapping_obat on satu_sehat_mapping_obat.kode_brng=resep_dokter_racikan_detail.kode_brng "+
                   "inner join satu_sehat_medication on satu_sehat_medication.kode_brng=satu_sehat_mapping_obat.kode_brng "+
                   "left join satu_sehat_medicationstatement_racikan on satu_sehat_medicationstatement_racikan.no_resep=resep_dokter_racikan_detail.no_resep and "+
                   "satu_sehat_medicationstatement_racikan.kode_brng=resep_dokter_racikan_detail.kode_brng and satu_sehat_medicationstatement_racikan.no_racik=resep_dokter_racikan_detail.no_racik "+
                   "where reg_periksa.status_lanjut='Ranap' and resep_obat.tgl_penyerahan<>'0000-00-00' and "+filterTanggalRawat()+" ");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&rs.getString("id_medicationstatement").equals("")){
                        try {
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            arrSplit = rs.getString("aturan_pakai").toLowerCase().split("x");
                            signa1="1";
                            try {
                                if(!arrSplit[0].replaceAll("[^0-9.]+", "").equals("")){
                                    signa1=arrSplit[0].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa1="1";
                            }
                            signa2="1";
                            try {
                                if(!arrSplit[1].replaceAll("[^0-9.]+", "").equals("")){
                                    signa2=arrSplit[1].replaceAll("[^0-9.]+", "");
                                }
                            } catch (Exception e) {
                                signa2="1";
                            } 
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"MedicationStatement\"," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/medicationstatement/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"use\": \"official\"," +
                                                    "\"value\": \""+rs.getString("no_resep")+"-"+rs.getString("kode_brng")+"-"+rs.getString("no_racik")+"\"" +
                                                "}" +
                                            "]," +
                                            "\"status\": \"completed\"," +
                                            "\"category\": {" +
                                                "\"coding\": [" +
                                                    "{" +
                                                        "\"system\": \"http://terminology.hl7.org/CodeSystem/medication-statement-category\"," +
                                                        "\"code\": \"inpatient\"," +
                                                        "\"display\": \"Inpatient\"" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "\"medicationReference\": {" +
                                                "\"reference\": \"Medication/"+rs.getString("id_medication")+"\"," +
                                                "\"display\": \""+rs.getString("obat_display")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"dosage\": [" +
                                                "{" +
                                                    "\"text\": \""+rs.getString("aturan_pakai")+"\"," +
                                                    "\"timing\": {" +
                                                        "\"repeat\": {" +
                                                            "\"frequency\": "+signa2+"," +
                                                            "\"period\": 1," +
                                                            "\"periodUnit\": \"d\"" +
                                                        "}" +
                                                    "}," +
                                                    "\"route\": {" +
                                                        "\"coding\": [" +
                                                            "{" +
                                                                "\"system\": \""+rs.getString("route_system")+"\"," +
                                                                "\"code\": \""+rs.getString("route_code")+"\"," +
                                                                "\"display\": \""+rs.getString("route_display")+"\"" +
                                                            "}" +
                                                        "]" +
                                                    "}," +
                                                    "\"doseAndRate\": [" +
                                                        "{" +
                                                            "\"doseQuantity\": {" +
                                                                "\"value\": "+signa1+"," +
                                                                "\"unit\": \""+rs.getString("denominator_code")+"\"," +
                                                                "\"system\": \""+rs.getString("denominator_system")+"\"," +
                                                                "\"code\": \""+rs.getString("denominator_code")+"\"" +
                                                            "}" +
                                                        "}" +
                                                    "]" +
                                                "}" +
                                            "]," +
                                            "\"dateAsserted\": \""+rs.getString("tgl_penyerahan")+"T"+rs.getString("jam_penyerahan")+"+07:00\"," +
                                            "\"informationSource\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"context\": {" +
                                                "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                            "}," +
                                            "\"note\": [{\"text\": \"Sudah dilakukan proses telaah obat oleh petugas dan obat sudah diserahkan ke pasien\"}]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/MedicationStatement");
                                currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/MedicationStatement", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json);
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_medicationstatement_racikan","?,?,?,?","Obat/Alkes",4,new String[]{
                                        rs.getString("no_resep"),rs.getString("kode_brng"),rs.getString("no_racik"),response.asText()
                                    });
                                }
                            }catch(Exception e){
                                TeksArea.append("Notifikasi Bridging : "+e);
                            }
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }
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
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
    }
    
    private void encounter2ori() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktpdokter,poliklinik.nm_poli,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,"+
                   "reg_periksa.status_lanjut,concat(reg_periksa.tgl_registrasi,'T',reg_periksa.jam_reg,'+07:00') as pulang,ifnull(satu_sehat_encounter.id_encounter,'') as id_encounter "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli inner join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=poliklinik.kd_poli "+
                   "left join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "where reg_periksa.tgl_registrasi between ? and ? group by reg_periksa.no_rawat");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_encounter").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Encounter\"," +
                                            "\"status\": \"arrived\"," +
                                            "\"class\": {" +
                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                                                "\"code\": \""+(rs.getString("status_lanjut").equals("Ralan")?"AMB":"IMP")+"\"," +
                                                "\"display\": \""+(rs.getString("status_lanjut").equals("Ralan")?"ambulatory":"inpatient encounter")+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"participant\": [" +
                                                "{" +
                                                    "\"type\": [" +
                                                        "{" +
                                                            "\"coding\": [" +
                                                                "{" +
                                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ParticipationType\"," +
                                                                    "\"code\": \"ATND\"," +
                                                                    "\"display\": \"attender\"" +
                                                                "}" +
                                                            "]" +
                                                        "}" +
                                                    "]," +
                                                    "\"individual\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"period\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"" +
                                            "}," +
                                            "\"location\": [" +
                                                "{" +
                                                    "\"location\": {" +
                                                        "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"statusHistory\": [" +
                                                "{" +
                                                    "\"status\": \"arrived\"," +
                                                    "\"period\": {" +
                                                        "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"," +
                                                        "\"end\": \""+rs.getString("pulang")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"serviceProvider\": {" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/encounter/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("no_rawat")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Encounter\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Encounter", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_encounter","?,?","No.Rawat",2,new String[]{
                                        rs.getString("no_rawat"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ez){
            System.out.println("Notifikasi : "+ez);
        }
    }
    
    private void encounter2() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktpdokter,poliklinik.nm_poli,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,"+
                   "reg_periksa.status_lanjut,concat(reg_periksa.tgl_registrasi,'T',reg_periksa.jam_reg,'+07:00') as pulang,ifnull(satu_sehat_encounter.id_encounter,'') as id_encounter,"+
                   "reg_periksa.kd_poli "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis inner join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli inner join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=poliklinik.kd_poli "+
                   "left join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join permintaan_radiologi on permintaan_radiologi.no_rawat=reg_periksa.no_rawat "+
                   "where "+filterTanggalRawat()+" group by reg_periksa.no_rawat");
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    // Logika IGD
                    String statusLanjut = rs.getString("status_lanjut");
                    String kdPoli       = rs.getString("kd_poli");
                    String nmPoli       = rs.getString("nm_poli");

                    boolean isIGD = statusLanjut.equalsIgnoreCase("Ralan") &&
                                    (kdPoli.equalsIgnoreCase("IGDK") || nmPoli.toUpperCase().contains("IGD"));

                    String classCode    = isIGD ? "EMER"
                                        : statusLanjut.equalsIgnoreCase("Ralan") ? "AMB"
                                        : "IMP";
                    String classDisplay = isIGD ? "Emergency"
                                        : statusLanjut.equalsIgnoreCase("Ralan") ? "ambulatory"
                                        : "inpatient encounter";

                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktpdokter").equals(""))&&rs.getString("id_encounter").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktpdokter"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{" +
                                            "\"resourceType\": \"Encounter\"," +
                                            "\"status\": \"arrived\"," +
                                            "\"class\": {" +
                                                "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ActCode\"," +
                                                "\"code\": \""+classCode+"\"," +
                                                "\"display\": \""+classDisplay+"\"" +
                                            "}," +
                                            "\"subject\": {" +
                                                "\"reference\": \"Patient/"+idpasien+"\"," +
                                                "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                            "}," +
                                            "\"participant\": [" +
                                                "{" +
                                                    "\"type\": [" +
                                                        "{" +
                                                            "\"coding\": [" +
                                                                "{" +
                                                                    "\"system\": \"http://terminology.hl7.org/CodeSystem/v3-ParticipationType\"," +
                                                                    "\"code\": \"ATND\"," +
                                                                    "\"display\": \"attender\"" +
                                                                "}" +
                                                            "]" +
                                                        "}" +
                                                    "]," +
                                                    "\"individual\": {" +
                                                        "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                                        "\"display\": \""+rs.getString("nama")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"period\": {" +
                                                "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"" +
                                            "}," +
                                            "\"location\": [" +
                                                "{" +
                                                    "\"location\": {" +
                                                        "\"reference\": \"Location/"+rs.getString("id_lokasi_satusehat")+"\"," +
                                                        "\"display\": \""+rs.getString("nm_poli")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"statusHistory\": [" +
                                                "{" +
                                                    "\"status\": \"arrived\"," +
                                                    "\"period\": {" +
                                                        "\"start\": \""+rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00"+"\"," +
                                                        "\"end\": \""+rs.getString("pulang")+"\"" +
                                                    "}" +
                                                "}" +
                                            "]," +
                                            "\"serviceProvider\": {" +
                                                "\"reference\": \"Organization/"+koneksiDB.IDSATUSEHAT()+"\"" +
                                            "}," +
                                            "\"identifier\": [" +
                                                "{" +
                                                    "\"system\": \"http://sys-ids.kemkes.go.id/encounter/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                    "\"value\": \""+rs.getString("no_rawat")+"\"" +
                                                "}" +
                                            "]" +
                                        "}";
                                TeksArea.append("URL : "+link+"/Encounter\n");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/Encounter", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_encounter","?,?","No.Rawat",2,new String[]{
                                        rs.getString("no_rawat"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ez){
            System.out.println("Notifikasi : "+ez);
        }
    }
    
    private void qrtelaahresep() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        //questionairesespon telaah resep
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,satu_sehat_encounter.id_encounter,resep_obat.tgl_peresepan,resep_obat.jam_peresepan,"+
                   "resep_obat.no_resep,ifnull(satu_sehat_questionresponse_telaah_farmasi.id_questionresponse,'') as id_questionresponse,telaah_farmasi.resep_identifikasi_pasien,"+
                   "telaah_farmasi.resep_ket_identifikasi_pasien,telaah_farmasi.resep_tepat_obat,telaah_farmasi.resep_ket_tepat_obat,telaah_farmasi.resep_tepat_dosis,"+
                   "telaah_farmasi.resep_ket_tepat_dosis,telaah_farmasi.resep_tepat_cara_pemberian,telaah_farmasi.resep_ket_tepat_cara_pemberian,"+
                   "telaah_farmasi.resep_tepat_waktu_pemberian,telaah_farmasi.resep_ket_tepat_waktu_pemberian,telaah_farmasi.resep_ada_tidak_duplikasi_obat,"+
                   "telaah_farmasi.resep_ket_ada_tidak_duplikasi_obat,telaah_farmasi.resep_interaksi_obat,telaah_farmasi.resep_ket_interaksi_obat,"+
                   "telaah_farmasi.resep_kontra_indikasi_obat,telaah_farmasi.resep_ket_kontra_indikasi_obat,telaah_farmasi.obat_tepat_pasien,telaah_farmasi.obat_tepat_obat,"+
                   "telaah_farmasi.obat_tepat_dosis,telaah_farmasi.obat_tepat_cara_pemberian,telaah_farmasi.obat_tepat_waktu_pemberian "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join resep_obat on reg_periksa.no_rawat=resep_obat.no_rawat "+
                   "inner join telaah_farmasi on telaah_farmasi.no_resep=resep_obat.no_resep "+
                   "inner join pegawai on telaah_farmasi.nip=pegawai.nik "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "left join satu_sehat_questionresponse_telaah_farmasi on satu_sehat_questionresponse_telaah_farmasi.no_resep=resep_obat.no_resep "+
                   "where resep_obat.tgl_peresepan between ? and ? "
            );
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("id_questionresponse").equals("")){
                        try {
                            idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                            idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                            try{
                                headers = new HttpHeaders();
                                headers.setContentType(MediaType.APPLICATION_JSON);
                                headers.add("Authorization", "Bearer "+token);
                                json = "{"+
                                        "\"resourceType\": \"QuestionnaireResponse\"," +
                                        "\"status\": \"completed\"," +
                                        "\"authored\": \""+rs.getString("tgl_peresepan")+"T"+rs.getString("jam_peresepan")+"+07:00\"," +
                                        "\"subject\": {" +
                                            "\"reference\": \"Patient/"+idpasien+"\"," +
                                            "\"display\": \""+rs.getString("nm_pasien")+"\"" +
                                        "}," +
                                        "\"source\": {" +
                                            "\"reference\": \"Patient/"+idpasien+"\"" +
                                        "}," +
                                        "\"encounter\": {" +
                                            "\"reference\": \"Encounter/"+rs.getString("id_encounter")+"\"" +
                                        "}," +
                                        "\"author\": {" +
                                            "\"reference\": \"Practitioner/"+idpraktisi+"\"," +
                                            "\"display\": \""+rs.getString("nama")+"\"" +
                                        "}," +
                                        "\"item\": [" +
                                            "{" +
                                                "\"linkId\": \"identitas\"," +
                                                "\"text\": \"Identitas\"," +
                                                "\"item\": [" +
                                                    "{" +
                                                        "\"linkId\": \"no-rawat\"," +
                                                        "\"text\": \"No. Rawat\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("no_rawat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"no-rm\"," +
                                                        "\"text\": \"No. RM\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("no_rkm_medis")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"no-resep\"," +
                                                        "\"text\": \"No. Resep\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("no_resep")+"\"}]" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "{" +
                                                "\"linkId\": \"telaah-resep\"," +
                                                "\"text\": \"Telaah Resep\"," +
                                                "\"item\": [" +
                                                    "{" +
                                                        "\"linkId\": \"tr-1-tepat-identifikasi-pasien\"," +
                                                        "\"text\": \"1. Tepat Identifikasi Pasien\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_identifikasi_pasien")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-1-tepat-identifikasi-pasien-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_identifikasi_pasien")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-2-tepat-obat\"," +
                                                        "\"text\": \"2. Tepat Obat\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_tepat_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-2-tepat-obat-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_tepat_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-3-tepat-dosis\"," +
                                                        "\"text\": \"3. Tepat Dosis\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_tepat_dosis")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-3-tepat-dosis-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_tepat_dosis")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-4-tepat-cara-pemberian\"," +
                                                        "\"text\": \"4. Tepat Cara Pemberian\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_tepat_cara_pemberian")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-4-tepat-cara-pemberian-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_tepat_cara_pemberian")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-5-tepat-waktu-pemberian\"," +
                                                        "\"text\": \"5. Tepat Waktu Pemberian\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_tepat_waktu_pemberian")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-5-tepat-waktu-pemberian-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_tepat_waktu_pemberian")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-6-duplikasi-obat\"," +
                                                        "\"text\": \"6. Ada Tidak Duplikasi Obat\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ada_tidak_duplikasi_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-6-duplikasi-obat-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_ada_tidak_duplikasi_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-7-interaksi-obat\"," +
                                                        "\"text\": \"7. Interaksi Obat\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_interaksi_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-7-interaksi-obat-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_interaksi_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-8-kontra-indikasi-obat\"," +
                                                        "\"text\": \"8. Kontra Indikasi Obat\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_kontra_indikasi_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"tr-8-kontra-indikasi-obat-ket\"," +
                                                        "\"text\": \"Keterangan\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("resep_ket_kontra_indikasi_obat")+"\"}]" +
                                                    "}" +
                                                "]" +
                                            "}," +
                                            "{" +
                                                "\"linkId\": \"telaah-obat\"," +
                                                "\"text\": \"Telaah Obat\"," +
                                                "\"item\": [" +
                                                    "{" +
                                                        "\"linkId\": \"to-1-tepat-pasien\"," +
                                                        "\"text\": \"1. Tepat Pasien\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("obat_tepat_pasien")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"to-2-tepat-obat\"," +
                                                        "\"text\": \"2. Tepat Obat\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("obat_tepat_obat")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"to-3-tepat-dosis\"," +
                                                        "\"text\": \"3. Tepat Dosis\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("obat_tepat_dosis")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"to-4-tepat-cara-pemberian\"," +
                                                        "\"text\": \"4. Tepat Cara Pemberian\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("obat_tepat_cara_pemberian")+"\"}]" +
                                                    "}," +
                                                    "{" +
                                                        "\"linkId\": \"to-5-tepat-waktu-pemberian\"," +
                                                        "\"text\": \"5. Tepat Waktu Pemberian\"," +
                                                        "\"answer\": [{\"valueString\": \""+rs.getString("obat_tepat_waktu_pemberian")+"\"}]" +
                                                    "}" +
                                                "]" +
                                            "}" +
                                        "]" +
                                    "}";
                                TeksArea.append("URL : "+link+"/QuestionnaireResponse");
                                currentIdentifier = extractNoRawat(json);
                                TeksArea.append("Request JSON : "+json+"\n");
                                requestEntity = new HttpEntity(json,headers);
                                json=api.getRest().exchange(link+"/QuestionnaireResponse", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                TeksArea.append("Result JSON : "+json+"\n");
                                root = mapper.readTree(json);
                                response = root.path("id");
                                trackResult(response, root);
                                if(!response.asText().equals("")){
                                    Sequel.menyimpan2("satu_sehat_questionresponse_telaah_farmasi","?,?","No.Resep",2,new String[]{
                                        rs.getString("no_resep"),response.asText()
                                    });
                                }
                            }catch(Exception ea){
                                TeksArea.append("Notifikasi Bridging : "+ea);
                            }
                        } catch (Exception ef) {
                            System.out.println("Notifikasi : "+ef);
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ez){
            System.out.println("Notifikasi : "+ez);
        }
    }
    
    private void alergi() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        String json = "";
        JsonNode root = null;
        JsonNode response = null;
        HttpHeaders headers = null;
        HttpEntity requestEntity = null;
        String idpraktisi = "";
        String idpasien = "";
        // =================================================================
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pemeriksaan_ralan.alergi,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ralan.tgl_perawatan,pemeriksaan_ralan.jam_rawat,"+
                   "ifnull(satu_sehat_allergy_intolerance.id_allergy_intolerance,'') as satu_sehat_allergy_intolerance "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pemeriksaan_ralan on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ralan.nip=pegawai.nik "+
                   "left join satu_sehat_allergy_intolerance on satu_sehat_allergy_intolerance.no_rawat=pemeriksaan_ralan.no_rawat "+
                   "and satu_sehat_allergy_intolerance.tgl_perawatan=pemeriksaan_ralan.tgl_perawatan and satu_sehat_allergy_intolerance.jam_rawat=pemeriksaan_ralan.jam_rawat "+
                   "where pemeriksaan_ralan.alergi<>'' and "+filterTanggalRawat()+" "
            );
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_allergy_intolerance").equals("")){
                        FileReader myObj=null;
                        try {
                            String dicari=rs.getString("alergi"),category="",coding_system="",coding_code="",coding_display="",text="";
                            myObj = new FileReader("./cache/alergisatusehat.iyem");
                            root = mapper.readTree(myObj);
                            response = root.path("alergi");
                            if(response.isArray()){
                                for(JsonNode list:response){
                                    if(dicari.contains(list.path("keyword").asText())){
                                        category=list.path("category").asText();
                                        coding_system=list.path("coding_system").asText();
                                        coding_code=list.path("coding_code").asText();
                                        coding_display=list.path("coding_display").asText();
                                        text=list.path("text").asText();
                                        break;
                                    }
                                }
                            }
                            if(!category.equals("")){
                                idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                                idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                                try{
                                    headers = new HttpHeaders();
                                    headers.setContentType(MediaType.APPLICATION_JSON);
                                    headers.add("Authorization", "Bearer "+token);
                                    json = "{" +
                                                "\"resourceType\": \"AllergyIntolerance\"," +
                                                "\"identifier\": [" +
                                                    "{" +
                                                        "\"system\": \"http://sys-ids.kemkes.go.id/allergy/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                        "\"value\" : \""+rs.getString("no_rawat")+"\"" +
                                                    "}" +
                                                "]," +
                                                "\"clinicalStatus\": {" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/allergyintolerance-clinical\"," +
                                                            "\"code\": \"active\"," +
                                                            "\"display\": \"Active\"" +
                                                        "}" +
                                                    "]" +
                                                "}," +
                                                "\"verificationStatus\": {" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/allergyintolerance-verification\"," +
                                                            "\"code\": \"confirmed\"," +
                                                            "\"display\": \"Confirmed\"" +
                                                        "}" +
                                                    "]" +
                                                "}," +
                                                "\"category\": [" +
                                                    "\""+category+"\"" +
                                                "]," +
                                                "\"code\": {" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \""+coding_system+"\"," +
                                                            "\"code\": \""+coding_code+"\"," +
                                                            "\"display\": \""+coding_display+"\"" +
                                                        "}" +
                                                    "]," +
                                                    "\"text\": \""+text+"\"" +
                                                "},"+
                                                "\"patient\": {" +
                                                    "\"reference\" : \"Patient/"+idpasien+"\"," +
                                                    "\"display\" : \""+rs.getString("nm_pasien")+"\"" +
                                                "}," +
                                                "\"encounter\" : {" +
                                                    "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\","+
                                                    "\"display\" : \"Kunjungan "+rs.getString("nm_pasien")+" pada tanggal "+rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg")+" dengan nomor kunjungan "+rs.getString("no_rawat")+"\""+
                                                "}," +
                                                "\"recordedDate\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                                "\"recorder\": {" +
                                                    "\"reference\" : \"Practitioner/"+idpraktisi+"\"," +
                                                    "\"display\" : \""+rs.getString("nama")+"\"" +
                                                "}" +
                                            "}";
                                    TeksArea.append("URL : "+link+"/AllergyIntolerance");
                                    currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                    requestEntity = new HttpEntity(json,headers);
                                    json=api.getRest().exchange(link+"/AllergyIntolerance", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                    TeksArea.append("Result JSON : "+json);
                                    root = mapper.readTree(json);
                                    response = root.path("id");
                                    trackResult(response, root);
                                    if(!response.asText().equals("")){
                                        Sequel.menyimpan2("satu_sehat_allergy_intolerance","?,?,?,?,?","Rencana Perawatan",5,new String[]{
                                            rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                        });
                                    }
                                }catch(Exception e){
                                    System.out.println("Notifikasi Bridging : "+e);
                                }
                            }
                            myObj.close();
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }finally {
                            if (myObj != null) try { myObj.close(); } catch (Exception e) {}
                            response = null;
                            root = null;
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,satu_sehat_encounter.id_encounter,pemeriksaan_ranap.alergi,"+
                   "pegawai.nama,pegawai.no_ktp as ktppraktisi,pemeriksaan_ranap.tgl_perawatan,pemeriksaan_ranap.jam_rawat,"+
                   "ifnull(satu_sehat_allergy_intolerance.id_allergy_intolerance,'') as satu_sehat_allergy_intolerance "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "inner join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join pemeriksaan_ranap on pemeriksaan_ranap.no_rawat=reg_periksa.no_rawat "+
                   "inner join pegawai on pemeriksaan_ranap.nip=pegawai.nik "+
                   "left join satu_sehat_allergy_intolerance on satu_sehat_allergy_intolerance.no_rawat=pemeriksaan_ranap.no_rawat "+
                   "and satu_sehat_allergy_intolerance.tgl_perawatan=pemeriksaan_ranap.tgl_perawatan and satu_sehat_allergy_intolerance.jam_rawat=pemeriksaan_ranap.jam_rawat "+
                   "where pemeriksaan_ranap.alergi<>'' and "+filterTanggalRawat()+" "
            );
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                String token = getToken(); // ambil/refresh token otomatis jika hampir expired
                while(rs.next()){
                    if((!rs.getString("no_ktp").equals(""))&&(!rs.getString("ktppraktisi").equals(""))&&rs.getString("satu_sehat_allergy_intolerance").equals("")){
                        FileReader myObj=null;
                        try {
                            String dicari=rs.getString("alergi"),category="",coding_system="",coding_code="",coding_display="",text="";
                            myObj = new FileReader("./cache/alergisatusehat.iyem");
                            root = mapper.readTree(myObj);
                            response = root.path("alergi");
                            if(response.isArray()){
                                for(JsonNode list:response){
                                    if(dicari.contains(list.path("keyword").asText())){
                                        category=list.path("category").asText();
                                        coding_system=list.path("coding_system").asText();
                                        coding_code=list.path("coding_code").asText();
                                        coding_display=list.path("coding_display").asText();
                                        text=list.path("text").asText();
                                        break;
                                    }
                                }
                            }
                            if(!category.equals("")){
                                idpraktisi=cekViaSatuSehat.tampilIDParktisi(rs.getString("ktppraktisi"));
                                idpasien=cekViaSatuSehat.ihsPasienAtauBayi(rs.getString("no_ktp"),rs.getString("no_rawat"));
                                try{
                                    headers = new HttpHeaders();
                                    headers.setContentType(MediaType.APPLICATION_JSON);
                                    headers.add("Authorization", "Bearer "+token);
                                    json = "{" +
                                                "\"resourceType\": \"AllergyIntolerance\"," +
                                                "\"identifier\": [" +
                                                    "{" +
                                                        "\"system\": \"http://sys-ids.kemkes.go.id/allergy/"+koneksiDB.IDSATUSEHAT()+"\"," +
                                                        "\"value\" : \""+rs.getString("no_rawat")+"\"" +
                                                    "}" +
                                                "]," +
                                                "\"clinicalStatus\": {" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/allergyintolerance-clinical\"," +
                                                            "\"code\": \"active\"," +
                                                            "\"display\": \"Active\"" +
                                                        "}" +
                                                    "]" +
                                                "}," +
                                                "\"verificationStatus\": {" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \"http://terminology.hl7.org/CodeSystem/allergyintolerance-verification\"," +
                                                            "\"code\": \"confirmed\"," +
                                                            "\"display\": \"Confirmed\"" +
                                                        "}" +
                                                    "]" +
                                                "}," +
                                                "\"category\": [" +
                                                    "\""+category+"\"" +
                                                "]," +
                                                "\"code\": {" +
                                                    "\"coding\": [" +
                                                        "{" +
                                                            "\"system\": \""+coding_system+"\"," +
                                                            "\"code\": \""+coding_code+"\"," +
                                                            "\"display\": \""+coding_display+"\"" +
                                                        "}" +
                                                    "]," +
                                                    "\"text\": \""+text+"\"" +
                                                "},"+
                                                "\"patient\": {" +
                                                    "\"reference\" : \"Patient/"+idpasien+"\"," +
                                                    "\"display\" : \""+rs.getString("nm_pasien")+"\"" +
                                                "}," +
                                                "\"encounter\" : {" +
                                                    "\"reference\" : \"Encounter/"+rs.getString("id_encounter")+"\","+
                                                    "\"display\" : \"Kunjungan "+rs.getString("nm_pasien")+" pada tanggal "+rs.getString("tgl_registrasi")+" "+rs.getString("jam_reg")+" dengan nomor kunjungan "+rs.getString("no_rawat")+"\""+
                                                "}," +
                                                "\"recordedDate\": \""+rs.getString("tgl_perawatan")+"T"+rs.getString("jam_rawat")+"+07:00\"," +
                                                "\"recorder\": {" +
                                                    "\"reference\" : \"Practitioner/"+idpraktisi+"\"," +
                                                    "\"display\" : \""+rs.getString("nama")+"\"" +
                                                "}" +
                                            "}";
                                    TeksArea.append("URL : "+link+"/AllergyIntolerance");
                                    currentIdentifier = extractNoRawat(json);
                                currentIdentifier = extractNoRawat(json);
                            TeksArea.append("Request JSON : "+json);
                                    requestEntity = new HttpEntity(json,headers);
                                    json=api.getRest().exchange(link+"/AllergyIntolerance", HttpMethod.POST, requestEntity, String.class).getBody();
                                Thread.sleep(200); // jeda 200ms agar tidak kena rate limit
                                    TeksArea.append("Result JSON : "+json);
                                    root = mapper.readTree(json);
                                    response = root.path("id");
                                    trackResult(response, root);
                                    if(!response.asText().equals("")){
                                        Sequel.menyimpan2("satu_sehat_allergy_intolerance","?,?,?,?,?","Rencana Perawatan",5,new String[]{
                                            rs.getString("no_rawat"),rs.getString("tgl_perawatan"),rs.getString("jam_rawat"),"Ralan",response.asText()
                                        });
                                    }
                                }catch(Exception e){
                                    System.out.println("Notifikasi Bridging : "+e);
                                }
                            }
                            myObj.close();
                        } catch (Exception e) {
                            System.out.println("Notifikasi : "+e);
                        }finally {
                            if (myObj != null) try { myObj.close(); } catch (Exception e) {}
                            response = null;
                            root = null;
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception ez){
            System.out.println("Notifikasi : "+ez);
        }
    }
    
    private void kirimdicomrouter() {
        // === Local variables (refactored from shared instance fields) ===
        PreparedStatement ps = null;
        ResultSet rs = null;
        JsonNode root = null;
        // =================================================================
        ApiOrthanc orthanc=new ApiOrthanc();
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.no_rawat,reg_periksa.no_rkm_medis from periksa_radiologi inner join reg_periksa on reg_periksa.no_rawat=periksa_radiologi.no_rawat where periksa_radiologi.tgl_periksa between ? and ? "
            );
            try {
                ps.setString(1,Tanggal1.getText());
                ps.setString(2,Tanggal2.getText());
                rs=ps.executeQuery();
                while(rs.next()){
                    String noRawat = rs.getString("no_rawat");
                    root=orthanc.AmbilSeries(rs.getString("no_rkm_medis"),Tanggal1.getText().replaceAll("-",""),Tanggal2.getText().replaceAll("-",""));
                    if(root==null){ // [juli] Orthanc gagal dijawab: lewati pasien ini, lanjut baris berikutnya
                        continue;
                    }
                    for(JsonNode list:root){
                        String studyId = list.path("ID").asText();
                        String noorder = list.path("MainDicomTags").path("AccessionNumber").asText();
                        if(noorder.equals("")){
                            System.out.println(">>> [SKIP] Study "+studyId+" tidak punya AccessionNumber, tidak bisa diverifikasi ke SatuSehat");
                            continue;
                        }
                        if(!sudahTerkirimImagingStudy(noorder)){
                            String responseKirim = orthanc.kirimKeModality(studyId);
                            simpanHasilKirimImagingStudy(noRawat, noorder, studyId, responseKirim);
                            // Jeda supaya server RIS/PACS (Orthanc) tidak kewalahan -- loop ini
                            // jalan otomatis tiap 4 jam tanpa ada yang mengawasi, dan bisa memuat
                            // banyak study radiologi sekaligus tanpa jeda sama sekali sebelumnya.
                            try {
                                Thread.sleep(500);
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif : "+ex);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
                root = null;
            }

            // ===== USG: ImagingStudy dari pengiriman_orthanc_usg (radiologi di atas tidak mencakup USG murni) =====
            ps = koneksi.prepareStatement(
                   "select ou.no_rawat, ou.noorder, rp.no_rkm_medis "
                 + "from pengiriman_orthanc_usg ou "
                 + "inner join reg_periksa rp on rp.no_rawat = ou.no_rawat "
                 + "where ou.tgl_permintaan between ? and ?");
            try {
                ps.setString(1, Tanggal1.getText());
                ps.setString(2, Tanggal2.getText());
                rs = ps.executeQuery();
                java.util.Map<String, JsonNode> cacheUsg = new java.util.HashMap<>();
                while (rs.next()) {
                    String noRawat = rs.getString("no_rawat");
                    String noorder = rs.getString("noorder");
                    String noRkm   = rs.getString("no_rkm_medis");
                    if (noorder == null || noorder.equals("") || sudahTerkirimImagingStudy(noorder)) {
                        continue;
                    }
                    JsonNode daftar = cacheUsg.get(noRkm);
                    if (daftar == null) {
                        daftar = orthanc.AmbilSeries(noRkm, Tanggal1.getText().replaceAll("-",""), Tanggal2.getText().replaceAll("-",""));
                        cacheUsg.put(noRkm, daftar);
                    }
                    String studyId = "";
                    if (daftar != null) {
                        for (JsonNode st : daftar) {
                            if (noorder.equals(st.path("MainDicomTags").path("AccessionNumber").asText())) {
                                studyId = st.path("ID").asText();
                                break;
                            }
                        }
                    }
                    if (studyId.equals("")) {
                        System.out.println(">>> [SKIP][USG] Study Orthanc untuk No.Order "+noorder+" tidak ditemukan");
                        continue;
                    }
                    String responseKirim = orthanc.kirimKeModality(studyId);
                    simpanHasilKirimImagingStudy(noRawat, noorder, studyId, responseKirim, "usg");
                    try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            } catch (Exception ex) {
                System.out.println("Notif [USG dicomrouter] : "+ex);
            } finally {
                if (rs != null) { rs.close(); }
                if (ps != null) { ps.close(); }
            }
        }catch(Exception ez){
            System.out.println("Notifikasi : "+ez);
        }
    }

    private boolean sudahTerkirimImagingStudy(String noorder) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean ada = false;
        try {
            ps = koneksi.prepareStatement("select noorder from satu_sehat_imagingstudy where noorder=? and id_imagingstudy is not null and id_imagingstudy<>''");
            ps.setString(1, noorder);
            rs = ps.executeQuery();
            ada = rs.next();
        } catch (Exception e) {
            System.out.println("Notifikasi cek satu_sehat_imagingstudy : " + e);
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); } catch (Exception e) {}
        }
        return ada;
    }

    private void simpanHasilKirimImagingStudy(String noRawat, String noorder, String studyId, String responseKirim) {
        simpanHasilKirimImagingStudy(noRawat, noorder, studyId, responseKirim, "radiologi");
    }

    private void simpanHasilKirimImagingStudy(String noRawat, String noorder, String studyId, String responseKirim, String jenis) {
        if (responseKirim == null) {
            return;
        }
        final String j = (jenis == null || jenis.trim().isEmpty()) ? "radiologi" : jenis.trim();
        try {
            JsonNode respRoot = mapper.readTree(responseKirim);
            int failedCount = respRoot.path("FailedInstancesCount").asInt(0);
            if (failedCount != 0) {
                System.out.println(">>> [GAGAL] Kirim study "+studyId+" ke SATUSEHAT, FailedInstancesCount="+failedCount);
                return;
            }
            String idImaging = getImagingStudyID(noorder);
            if (idImaging.equals("")) {
                System.out.println(">>> [BELUM TERVERIFIKASI] Study "+studyId+" (AccessionNumber "+noorder+") belum muncul sebagai ImagingStudy di SatuSehat, akan dicoba lagi di proses berikutnya");
                return;
            }
            boolean adaBaris = false;
            try (PreparedStatement pc = koneksi.prepareStatement("select noorder from satu_sehat_imagingstudy where noorder=?")) {
                pc.setString(1, noorder);
                try (ResultSet rc = pc.executeQuery()) { adaBaris = rc.next(); }
            } catch (Exception ex) { System.out.println("Notif cek satu_sehat_imagingstudy : "+ex); }
            if (adaBaris) {
                try (PreparedStatement pu = koneksi.prepareStatement(
                        "update satu_sehat_imagingstudy set no_rawat=?, jenis=?, studyid_orthanc=?, id_imagingstudy=?, response_kirim=?, tgl_kirim=now() where noorder=?")) {
                    pu.setString(1, noRawat); pu.setString(2, j); pu.setString(3, studyId); pu.setString(4, idImaging); pu.setString(5, responseKirim); pu.setString(6, noorder);
                    pu.executeUpdate();
                }
            } else {
                try (PreparedStatement pi = koneksi.prepareStatement(
                        "insert into satu_sehat_imagingstudy (noorder,no_rawat,jenis,studyid_orthanc,id_imagingstudy,response_kirim,tgl_kirim) "
                        + "values (?,?,?,?,?,?,now())")) {
                    pi.setString(1, noorder); pi.setString(2, noRawat); pi.setString(3, j);
                    pi.setString(4, studyId); pi.setString(5, idImaging); pi.setString(6, responseKirim);
                    pi.executeUpdate();
                }
            }
            System.out.println(">>> [BERHASIL] Study "+studyId+" (AccessionNumber "+noorder+") terverifikasi sebagai ImagingStudy/"+idImaging+" di SatuSehat");
            // Catatan: embed ke Observation/DiagnosticReport LAMA tidak dilakukan di sini
            // (menahan loop dicomrouter). Ditangani terpisah oleh embedImagingStudyBacklog()
            // di akhir siklus. Data BARU sudah menautkan ImagingStudy langsung saat POST.
        } catch (Exception e) {
            System.out.println("Notifikasi simpan satu_sehat_imagingstudy : " + e);
        }
    }
}
