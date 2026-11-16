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
import fungsi.validasi;
import fungsi.batasInput;
import fungsi.koneksiDB;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 * @author dosen
 */
public final class ICareRiwayatPerawatan extends javax.swing.JDialog {

    private validasi Valid = new validasi();
    private ApiICareBPJS api = new ApiICareBPJS();
    private String link = "", utc = "", requestJson = "";
    private HttpHeaders headers;
    private HttpEntity<String> requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private JsonNode root;
    private JsonNode nameNode;
    private JsonNode response;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    // Komponen UI yang dikelola manual (bukan GEN)
    private widget.TextBox NoKartu;
    private widget.TextBox KdDPJPLayanan;
    private widget.Button BtnCari;
    private widget.Button BtnKeluar;

    public ICareRiwayatPerawatan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        try {
            link = koneksiDB.URLAPIICARE();
        } catch (Exception e) {
            System.out.println("E : " + e);
        }

        buildUI();
        pack();
        setLocationRelativeTo(parent);
    }

    // Mencegah form induk memaksa ukuran besar via setSize()
    @Override
    public void setSize(int width, int height) {
        super.setSize(getPreferredSize().width, getPreferredSize().height);
    }

    private void buildUI() {
        // Warna tema
        Color bgForm    = new Color(245, 248, 242);
        Color bgHeader  = new Color(230, 238, 225);
        Color bgField   = new Color(255, 255, 255);
        Color borderClr = new Color(190, 210, 180);
        Color textLabel = new Color(60, 80, 55);
        Color textTitle = new Color(40, 60, 35);

        // === PANEL UTAMA ===
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(bgForm);
        mainPanel.setBorder(BorderFactory.createLineBorder(borderClr, 1));
        mainPanel.setPreferredSize(new Dimension(440, 160));

        GridBagConstraints gbc = new GridBagConstraints();

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        headerPanel.setBackground(bgHeader);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderClr));

        JLabel lblTitle = new JLabel("::[ Riwayat Perawatan ICare FKTL BPJS ]::");
        lblTitle.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lblTitle.setForeground(textTitle);
        headerPanel.add(lblTitle);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        mainPanel.add(headerPanel, gbc);

        // --- BARIS NIK/No.Kartu ---
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;

        JLabel lblNoKartu = new JLabel("NIK / No. Kartu :");
        lblNoKartu.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblNoKartu.setForeground(textLabel);
        lblNoKartu.setPreferredSize(new Dimension(115, 24));
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.insets = new Insets(16, 16, 4, 4);
        mainPanel.add(lblNoKartu, gbc);

        NoKartu = new widget.TextBox();
        NoKartu.setPreferredSize(new Dimension(220, 26));
        NoKartu.setBackground(bgField);
        NoKartu.setFont(new Font("Tahoma", Font.PLAIN, 12));
        NoKartu.setDocument(new batasInput(100).getKata(NoKartu));
        NoKartu.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                NoKartuKeyPressed(evt);
            }
        });
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(16, 0, 4, 16);
        mainPanel.add(NoKartu, gbc);

        // --- BARIS KODE DOKTER ---
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;

        JLabel lblDokter = new JLabel("Kode Dokter :");
        lblDokter.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblDokter.setForeground(textLabel);
        lblDokter.setPreferredSize(new Dimension(115, 24));
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.insets = new Insets(4, 16, 16, 4);
        mainPanel.add(lblDokter, gbc);

        KdDPJPLayanan = new widget.TextBox();
        KdDPJPLayanan.setPreferredSize(new Dimension(220, 26));
        KdDPJPLayanan.setBackground(new Color(240, 245, 235));
        KdDPJPLayanan.setFont(new Font("Tahoma", Font.PLAIN, 12));
        KdDPJPLayanan.setEditable(false);
        KdDPJPLayanan.setHighlighter(null);
        KdDPJPLayanan.setDocument(new batasInput(100).getKata(KdDPJPLayanan));
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 16, 16);
        mainPanel.add(KdDPJPLayanan, gbc);

        // --- FOOTER / TOMBOL ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        footerPanel.setBackground(bgHeader);
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, borderClr));

        BtnCari = new widget.Button();
        BtnCari.setIcon(new ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setText("Buka ICare");
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
        BtnCari.setPreferredSize(new Dimension(110, 28));
        BtnCari.addActionListener(evt -> BtnCariActionPerformed(evt));
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        footerPanel.add(BtnCari);

        BtnKeluar = new widget.Button();
        BtnKeluar.setIcon(new ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnKeluar.setText("Keluar");
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setPreferredSize(new Dimension(90, 28));
        BtnKeluar.addActionListener(evt -> dispose());
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        footerPanel.add(BtnKeluar);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        mainPanel.add(footerPanel, gbc);

        getContentPane().add(mainPanel);
    }

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        } else {
            Valid.pindah(evt, NoKartu, BtnKeluar);
        }
    }

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, NoKartu, BtnKeluar);
        }
    }

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if (NoKartu.getText().equals("")) {
            Valid.textKosong(NoKartu, "Parameter");
        } else if (KdDPJPLayanan.getText().equals("")) {
            Valid.textKosong(KdDPJPLayanan, "Dokter");
        } else {
            runBackground(() -> tampil());
        }
        this.setCursor(Cursor.getDefaultCursor());
    }

    private void NoKartuKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            ICareRiwayatPerawatan dialog = new ICareRiwayatPerawatan(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    private void tampil() {
        try {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Content-Type", "application/json");
            headers.add("x-cons-id", koneksiDB.CONSIDAPIICARE());
            utc = String.valueOf(api.GetUTCdatetimeAsString());
            headers.add("x-timestamp", utc);
            headers.add("x-signature", api.getHmac(utc));
            headers.add("user_key", koneksiDB.USERKEYAPIICARE());
            requestJson = "{"
                    + "\"param\": \"" + NoKartu.getText().trim() + "\"," 
                    + "\"kodedokter\": " + KdDPJPLayanan.getText().trim()
                    + "}";
            System.out.println("JSON : " + requestJson);
            requestEntity = new HttpEntity<>(requestJson, headers);
            requestJson = mapper.writeValueAsString(
                    api.getRest().exchange(link + "/validate", HttpMethod.POST, requestEntity, Object.class).getBody());
            System.out.println("URL:" + link + "/validate");
            System.out.println("JSON : " + requestJson);
            root = mapper.readTree(requestJson);
            nameNode = root.path("metaData");
            if (nameNode.path("code").asText().equals("200")) {
                response = mapper.readTree(api.Decrypt(root.path("response").asText(), utc));
                System.out.println("Response : " + response.path("url"));
                try {
                    loadURL(response.path("url").asText());
                } catch (Exception ex) {
                    System.out.println("Notifikasi : " + ex);
                }
            } else {
                JOptionPane.showMessageDialog(null, nameNode.path("message").asText());
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi : " + ex.getMessage());
            if (ex.toString().contains("UnknownHostException")) {
                JOptionPane.showMessageDialog(rootPane, "Koneksi ke server BPJS terputus...!");
            }
        }
    }

    public void setPasien(String param, String kodedokter) {
        NoKartu.setText(param);
        KdDPJPLayanan.setText(kodedokter);
    }

    public void loadURL(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new java.net.URI(url));
                System.out.println("Membuka browser: " + url);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Tidak dapat membuka browser.\nSalin URL berikut secara manual:\n" + url,
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            System.out.println("Gagal membuka browser: " + ex.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Gagal membuka browser:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void CloseScane() {
        // tidak diperlukan lagi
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
