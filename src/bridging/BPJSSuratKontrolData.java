/*
  Dilarang keras menggandakan/mengcopy/menyebarkan/membajak/mendecompile 
  Software ini dalam bentuk apapun tanpa seijin pembuat software
  (Khanza.Soft Media). Bagi yang sengaja membajak softaware ini ta
  npa ijin, kami sumpahi sial 1000 turunan, miskin sampai 500 turu
  nan. Selalu mendapat kecelakaan sampai 400 turunan. Anak pertama
  nya cacat tidak punya kaki sampai 300 turunan. Susah cari jodoh
  sampai umur 50 tahun sampai 200 turunan. Ya Alloh maafkan kami 
  karena telah berdoa buruk, semua ini kami lakukan karena kami ti
  dak pernah rela karya kami dibajak tanpa ijin.
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.net.ssl.SSLContext;
import javax.net.ssl.X509TrustManager;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
/**
 *
 * @author dosen
 */
public final class BPJSSuratKontrolData extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private validasi Valid=new validasi();
    private sekuel Sequel=new sekuel();
    private int i=0;
    private ApiBPJSAplicare api=new ApiBPJSAplicare();
    private String URL="",utc="",user="",requestJson = "";
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode nameNode;
    private JsonNode response;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

public static class HttpEntityEnclosingDeleteRequest extends HttpEntityEnclosingRequestBase {
        public HttpEntityEnclosingDeleteRequest(final URI uri) {
            super();
            setURI(uri);
        }

        @Override
        public String getMethod() {
            return "DELETE";
        }
    }    
    
    
    /** Creates new form DlgKamar
     * @param parent
     * @param modal */
    public BPJSSuratKontrolData(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

tabMode = new DefaultTableModel(null, new Object[]{
            "No.", "No. Surat Kontrol", "Jns. Pelayanan", "Jns. Kontrol",
            "Tgl. Rencana", "Tgl. Terbit", "No. SEP Asal", "Poli Asal",
            "Poli Tujuan", "Tgl. SEP", "Kode Dokter", "Nama Dokter",
            "No. Kartu", "Nama Pasien"
        }) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbKamar.setModel(tabMode);
        tbKamar.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbKamar.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (i = 0; i < 14; i++) {
            TableColumn column = tbKamar.getColumnModel().getColumn(i);
            if (i == 0) column.setPreferredWidth(35);         // No.
            else if (i == 1) column.setPreferredWidth(145);  // No. Surat Kontrol
            else if (i == 2) column.setPreferredWidth(95);   // Jns. Pelayanan
            else if (i == 3) column.setPreferredWidth(100);  // Jns. Kontrol
            else if (i == 4) column.setPreferredWidth(85);   // Tgl. Rencana
            else if (i == 5) column.setPreferredWidth(85);   // Tgl. Terbit
            else if (i == 6) column.setPreferredWidth(145);  // No. SEP Asal
            else if (i == 7) column.setPreferredWidth(120);  // Poli Asal
            else if (i == 8) column.setPreferredWidth(120);  // Poli Tujuan
            else if (i == 9) column.setPreferredWidth(85);   // Tgl. SEP
            else if (i == 10) column.setPreferredWidth(80);  // Kode Dokter
            else if (i == 11) column.setPreferredWidth(160); // Nama Dokter
            else if (i == 12) column.setPreferredWidth(100); // No. Kartu
            else if (i == 13) column.setPreferredWidth(160); // Nama Pasien
        }
        tbKamar.setDefaultRenderer(Object.class, new WarnaTable());

        Kelas.setDocument(new batasInput((byte) 100).getKata(Kelas));

        if (koneksiDB.CARICEPAT().equals("aktif")) {
            Kelas.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (Kelas.getText().length() > 2) {
                        tampil();
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (Kelas.getText().length() > 2) {
                        tampil();
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (Kelas.getText().length() > 2) {
                        tampil();
                    }
                }
            });
        }

        try {
            user = akses.getkode().replace(" ", "").substring(0, 9);
        } catch (Exception e) {
            user = akses.getkode();
        }
        BtnHapus.setEnabled(akses.getbpjs_surat_kontrol());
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
        MnCopyNoSurkon = new javax.swing.JMenuItem();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbKamar = new widget.Table();
        panelGlass6 = new widget.panelisi();
        jLabel16 = new widget.Label();
        DTPTanggalSurat1 = new widget.Tanggal();
        jLabel22 = new widget.Label();
        DTPTanggalSurat2 = new widget.Tanggal();
        Kelas = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel17 = new widget.Label();
        BtnPrint = new widget.Button();
        BtnHapus = new widget.Button();
        BtnKeluar = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        MnCopyNoSurkon.setBackground(new java.awt.Color(255, 255, 254));
        MnCopyNoSurkon.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        MnCopyNoSurkon.setForeground(new java.awt.Color(50, 50, 50));
        MnCopyNoSurkon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        MnCopyNoSurkon.setText("Copy No Surat Kontrol");
        MnCopyNoSurkon.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        MnCopyNoSurkon.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        MnCopyNoSurkon.setName("MnCopyNoSurkon"); // NOI18N
        MnCopyNoSurkon.setPreferredSize(new java.awt.Dimension(160, 26));
        MnCopyNoSurkon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                MnCopyNoSurkonActionPerformed(evt);
            }
        });
        jPopupMenu1.add(MnCopyNoSurkon);

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pencarian Data Surat Kontrol SPRI Online BPJS ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbKamar.setAutoCreateRowSorter(true);
        tbKamar.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbKamar.setComponentPopupMenu(jPopupMenu1);
        tbKamar.setName("tbKamar"); // NOI18N
        Scroll.setViewportView(tbKamar);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        panelGlass6.setName("panelGlass6"); // NOI18N
        panelGlass6.setPreferredSize(new java.awt.Dimension(44, 54));
        panelGlass6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel16.setText("Cari :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(100, 23));
        panelGlass6.add(jLabel16);

        DTPTanggalSurat1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "05-10-2026" }));
        DTPTanggalSurat1.setDisplayFormat("dd-MM-yyyy");
        DTPTanggalSurat1.setName("DTPTanggalSurat1"); // NOI18N
        DTPTanggalSurat1.setOpaque(false);
        DTPTanggalSurat1.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPTanggalSurat1.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                DTPTanggalSurat1ItemStateChanged(evt);
            }
        });
        DTPTanggalSurat1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DTPTanggalSurat1ActionPerformed(evt);
            }
        });
        DTPTanggalSurat1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPTanggalSurat1KeyPressed(evt);
            }
        });
        panelGlass6.add(DTPTanggalSurat1);

        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("s.d");
        jLabel22.setName("jLabel22"); // NOI18N
        jLabel22.setPreferredSize(new java.awt.Dimension(25, 23));
        panelGlass6.add(jLabel22);

        DTPTanggalSurat2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "05-10-2026" }));
        DTPTanggalSurat2.setDisplayFormat("dd-MM-yyyy");
        DTPTanggalSurat2.setName("DTPTanggalSurat2"); // NOI18N
        DTPTanggalSurat2.setOpaque(false);
        DTPTanggalSurat2.setPreferredSize(new java.awt.Dimension(95, 23));
        DTPTanggalSurat2.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                DTPTanggalSurat2KeyPressed(evt);
            }
        });
        panelGlass6.add(DTPTanggalSurat2);

        Kelas.setName("Kelas"); // NOI18N
        Kelas.setPreferredSize(new java.awt.Dimension(250, 23));
        Kelas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KelasKeyPressed(evt);
            }
        });
        panelGlass6.add(Kelas);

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
        panelGlass6.add(BtnCari);

        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(30, 23));
        panelGlass6.add(jLabel17);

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
        panelGlass6.add(BtnPrint);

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
        panelGlass6.add(BtnHapus);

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
        panelGlass6.add(BtnKeluar);

        internalFrame1.add(panelGlass6, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnPrint,BtnKeluar);}
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            //TCari.requestFocus();
        }else if(tabMode.getRowCount()!=0){
            this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            Sequel.queryu("delete from temporary where temp37='"+akses.getalamatip()+"'");
            int row=tbKamar.getRowCount();
            String[] isi=new String[38];
            StringBuilder tanda=new StringBuilder("?");
            for(int c=1;c<38;c++){
                tanda.append(",?");
            }
            for(int r=0;r<row;r++){
                // ikuti urutan tampilan tabel (bisa sudah diurutkan user)
                int m=tbKamar.convertRowIndexToModel(r);
                java.util.Arrays.fill(isi,"");
                isi[0]=String.valueOf(r);
                for(int c=0;c<14;c++){
                    isi[c+1]=String.valueOf(tabMode.getValueAt(m,c));
                }
                isi[37]=akses.getalamatip();
                Sequel.menyimpan("temporary",tanda.toString(),38,isi);
            }
            Map<String, Object> param = new HashMap<>();                 
            param.put("namars",akses.getnamars());
            param.put("alamatrs",akses.getalamatrs());
            param.put("kotars",akses.getkabupatenrs());
            param.put("propinsirs",akses.getpropinsirs());
            param.put("kontakrs",akses.getkontakrs());
            param.put("emailrs",akses.getemailrs());
            param.put("logo",Sequel.cariGambar("select setting.logo from setting"));
            Valid.MyReportqry("rptBridgingSuratKontrolData.jasper","report","::[ Data Surat Kontrol VClaim ]::","select * from temporary where temporary.temp37='"+akses.getalamatip()+"' order by temporary.no",param);
            this.setCursor(Cursor.getDefaultCursor());
        }        
    }//GEN-LAST:event_BtnPrintActionPerformed

    private void KelasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_KelasKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            tampil();
            BtnPrint.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            tampil();
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            BtnCariActionPerformed(null);
        }
    }//GEN-LAST:event_KelasKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        tampil();
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt,Kelas,BtnPrint);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        int v = tbKamar.getSelectedRow(); 
            if (v == -1) {
                JOptionPane.showMessageDialog(null, "Silahkan pilih data Surat Kontrol yang ingin dihapus terlebih dahulu!");
                return;
            }

            int r = tbKamar.convertRowIndexToModel(v);
            String noSuratKontrol = String.valueOf(tabMode.getValueAt(r, 1));

            int confirm = JOptionPane.showConfirmDialog(rootPane,
                    "Apakah Anda yakin menghapus Surat Kontrol No. " + noSuratKontrol + " di Server BPJS?",
                    "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                try {
                    bodyWithDeleteRequest(noSuratKontrol, r);
                } catch (Exception ex) {
                    System.out.println("Error Hapus Surat Kontrol: " + ex);
                    if (ex.toString().contains("UnknownHostException")) {
                        JOptionPane.showMessageDialog(rootPane, "Koneksi ke server BPJS terputus...!");
                    }
                } finally {
                    this.setCursor(Cursor.getDefaultCursor());
                }
            }
    }//GEN-LAST:event_BtnHapusActionPerformed

private void bodyWithDeleteRequest(String noSuratKontrol, int rowModel) throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        SSLContext sslContext = SSLContext.getInstance("SSL");
        javax.net.ssl.TrustManager[] trustManagers = {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return null; }
                public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {}
                public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {}
            }
        };
        sslContext.init(null, trustManagers, new SecureRandom());
        SSLSocketFactory sslFactory = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        Scheme scheme = new Scheme("https", 443, sslFactory);

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setHttpClient(fungsi.KlienHttp.percayaSemua(sslContext));
        restTemplate.setRequestFactory(factory);

        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.add("X-Cons-ID", koneksiDB.CONSIDAPIBPJS());
        utc = String.valueOf(api.GetUTCdatetimeAsString());
        headers.add("X-Timestamp", utc);
        headers.add("X-Signature", api.getHmac(utc));
        headers.add("user_key", koneksiDB.USERKEYAPIBPJS());

        URL = koneksiDB.URLAPIBPJS() + "/RencanaKontrol/Delete";
        requestJson = "{\"request\":{\"t_suratkontrol\":{\"noSuratKontrol\":\"" + noSuratKontrol + "\",\"user\":\"" + user + "\"}}}";

        requestEntity = new HttpEntity<>(requestJson, headers);
        root = mapper.readTree(restTemplate.exchange(URL, HttpMethod.DELETE, requestEntity, String.class).getBody());
        nameNode = root.path("metaData");

        System.out.println("code : " + nameNode.path("code").asText());
        System.out.println("message : " + nameNode.path("message").asText());

        if ("200".equals(nameNode.path("code").asText())) {
            Sequel.meghapus("bridging_surat_kontrol_bpjs", "no_surat", noSuratKontrol);
            tabMode.removeRow(rowModel);
            JOptionPane.showMessageDialog(null, "Surat Kontrol " + noSuratKontrol + " berhasil dihapus.");
        } else {
            JOptionPane.showMessageDialog(null, nameNode.path("message").asText());
        }
    }    
    
    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnHapusActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnKeluar, BtnPrint);
        }
    }//GEN-LAST:event_BtnHapusKeyPressed

    private void DTPTanggalSurat1ItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_DTPTanggalSurat1ItemStateChanged
    }//GEN-LAST:event_DTPTanggalSurat1ItemStateChanged

    private void DTPTanggalSurat1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPTanggalSurat1KeyPressed

    }//GEN-LAST:event_DTPTanggalSurat1KeyPressed

    private void DTPTanggalSurat2KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_DTPTanggalSurat2KeyPressed
    }//GEN-LAST:event_DTPTanggalSurat2KeyPressed

    private void DTPTanggalSurat1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DTPTanggalSurat1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_DTPTanggalSurat1ActionPerformed

    private void MnCopyNoSurkonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnCopyNoSurkonActionPerformed
        if (tbKamar.getSelectedRow() != -1) {
                    int row = tbKamar.convertRowIndexToModel(tbKamar.getSelectedRow());
                    String noSurkon = tabMode.getValueAt(row, 1).toString();

                    if (!noSurkon.trim().isEmpty()) {
                        StringSelection stringSelection = new StringSelection(noSurkon);
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
                        JOptionPane.showMessageDialog(null, "No. Surat Kontrol (" + noSurkon + ") berhasil disalin!");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Silahkan pilih baris data Surat Kontrol pada tabel terlebih dahulu!");
                }
    }//GEN-LAST:event_MnCopyNoSurkonActionPerformed

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            BPJSSuratKontrolData dialog = new BPJSSuratKontrolData(new javax.swing.JFrame(), true);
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
    private widget.Button BtnCari;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnPrint;
    private widget.Tanggal DTPTanggalSurat1;
    private widget.Tanggal DTPTanggalSurat2;
    private widget.TextBox Kelas;
    private javax.swing.JMenuItem MnCopyNoSurkon;
    private widget.ScrollPane Scroll;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel22;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass6;
    private widget.Table tbKamar;
    // End of variables declaration//GEN-END:variables

public void tampil() {
        final String tglAwal = Valid.SetTgl(DTPTanggalSurat1.getSelectedItem() + "");
        final String tglAkhir = Valid.SetTgl(DTPTanggalSurat2.getSelectedItem() + "");
        final String kw = Kelas.getText().trim().toLowerCase();
        runBackground(() -> ambilData(tglAwal, tglAkhir, kw));
    }

    private void ambilData(String tglAwal, String tglAkhir, String kw) {
        final List<Object[]> hasil = new ArrayList<>();
        String pesan = null;
        try {
            HttpHeaders hdr = new HttpHeaders();
            hdr.setContentType(MediaType.APPLICATION_JSON);
            hdr.add("X-Cons-ID", koneksiDB.CONSIDAPIBPJS());
            String ts = String.valueOf(api.GetUTCdatetimeAsString());
            hdr.add("X-Timestamp", ts);
            hdr.add("X-Signature", api.getHmac(ts));
            hdr.add("user_key", koneksiDB.USERKEYAPIBPJS());

            // filter 2 = Tanggal Rencana Kontrol
            String link = koneksiDB.URLAPIBPJS() + "/RencanaKontrol/ListRencanaKontrol/tglAwal/" + tglAwal + "/tglAkhir/" + tglAkhir + "/filter/2";
            JsonNode rt = mapper.readTree(api.getRest().exchange(link, HttpMethod.GET, new HttpEntity<>(hdr), String.class).getBody());
            JsonNode meta = rt.path("metaData");

            if ("200".equals(meta.path("code").asText())) {
                JsonNode resp = mapper.readTree(api.Decrypt(rt.path("response").asText(), ts));
                if (resp.path("list").isArray()) {
                    int no = 1;
                    for (JsonNode list : resp.path("list")) {
                        if (kw.isEmpty() ||
                            list.path("noSuratKontrol").asText().toLowerCase().contains(kw) ||
                            list.path("noKartu").asText().toLowerCase().contains(kw) ||
                            list.path("nama").asText().toLowerCase().contains(kw) ||
                            list.path("namaDokter").asText().toLowerCase().contains(kw) ||
                            list.path("namaPoliTujuan").asText().toLowerCase().contains(kw) ||
                            list.path("noSepAsalKontrol").asText().toLowerCase().contains(kw)) {
                            hasil.add(new Object[]{
                                no + ".",
                                list.path("noSuratKontrol").asText(),
                                list.path("jnsPelayanan").asText(),
                                list.path("namaJnsKontrol").asText(),
                                list.path("tglRencanaKontrol").asText(),
                                list.path("tglTerbitKontrol").asText(),
                                list.path("noSepAsalKontrol").asText(),
                                list.path("namaPoliAsal").asText(),
                                list.path("namaPoliTujuan").asText(),
                                list.path("tglSEP").asText(),
                                list.path("kodeDokter").asText(),
                                list.path("namaDokter").asText(),
                                list.path("noKartu").asText(),
                                list.path("nama").asText()
                            });
                            no++;
                        }
                    }
                }
            } else {
                pesan = meta.path("message").asText();
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi BPJS: " + ex);
            if (ex.toString().contains("UnknownHostException")) {
                pesan = "Koneksi ke server BPJS terputus...!";
            }
        }
        final String info = pesan;
        SwingUtilities.invokeLater(() -> {
            Valid.tabelKosong(tabMode);
            for (Object[] row : hasil) {
                tabMode.addRow(row);
            }
            if (info != null) {
                JOptionPane.showMessageDialog(rootPane, info);
            }
        });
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
            setCursor(Cursor.getDefaultCursor());
        }
    }

    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }

    public JTable getTable(){
        return tbKamar;
    }
}