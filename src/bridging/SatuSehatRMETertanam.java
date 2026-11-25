package bridging;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Base64;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import netscape.javascript.JSObject;

/**
 * [juli] Tab "RME Satu Sehat" di Riwayat Perawatan: RME Nasional tampil di dalam aplikasi (WebView JavaFX),
 * mengikuti pola Khanza asli. Perbedaan dari upstream yang disengaja:
 *  - tautan diminta lewat {@link SatuSehatSSRME} (hak akses per user, pembatasan dokter yang berhubungan
 *    dengan kunjungan, percobaan ulang, dan pencatatan ssrme_log tetap berlaku);
 *  - tautan dan token tidak dicetak ke console;
 *  - jembatan kripto hanya dipasang pada halaman https;
 *  - bila WebView gagal (JavaFX tidak ada/halaman gagal dimuat) tautan dibuka di browser terpisah
 *    (SatuSehatSSRME.bukaDiBrowser) -- browser hanya cadangan.
 * Fungsi kripto (ECDH/HMAC/AES-GCM) dipakai halaman RME Nasional karena WebView tidak punya WebCrypto;
 * JavaScript penggantinya ada di resource satusehat-kripto.js (disalin dari Khanza asli).
 */
public class SatuSehatRMETertanam extends JPanel {

    private static final Color OK = new Color(0x1E8E5A);
    private static final Color GALAT = new Color(0xC62828);
    private static final Color INFO = new Color(0x2E6FA0);
    private static final int JEDA_PERIKSA_MS = 5000;
    private static final int BATAS_PERIKSA = 120; // 10 menit menunggu persetujuan pasien

    private final JTextComponent tNoRw, tNoRm;
    private final JLabel status = new JLabel(" ");
    private final JPanel isi = new JPanel(new BorderLayout());
    private final Kripto kripto = new Kripto();
    private SatuSehatSSRME ssrme;
    private JFXPanel jfx;
    private volatile WebEngine engine;
    private volatile String noRmDimuat = "";
    private volatile String urlTerakhir = "";
    private volatile boolean sudahCadangan = false;
    private volatile int generasi = 0;
    private static String jsKripto;

    public SatuSehatRMETertanam(JTextComponent tNoRw, JTextComponent tNoRm) {
        super(new BorderLayout());
        this.tNoRw = tNoRw;
        this.tNoRm = tNoRm;
        setBackground(Color.WHITE);
        isi.setBackground(Color.WHITE);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        bar.setBackground(new Color(0xF3F7F8));
        JButton muat = new JButton("Muat ulang");
        muat.addActionListener(e -> mulai(true));
        JButton browser = new JButton("Buka di browser");
        browser.setToolTipText("Cadangan bila tampilan di dalam aplikasi bermasalah");
        browser.addActionListener(e -> mulai(false));
        status.setFont(new Font("Tahoma", Font.PLAIN, 11));
        bar.add(muat);
        bar.add(browser);
        bar.add(status);
        add(bar, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    /** Dipanggil saat tab dipilih. Memuat ulang hanya bila pasien berganti. */
    public void aktifkan() {
        String rm = tNoRm.getText().trim();
        if (rm.isEmpty()) {
            tampil("Pilih pasien terlebih dahulu.", INFO);
            return;
        }
        if (rm.equals(noRmDimuat)) {
            return;
        }
        mulai(true);
    }

    /** Muat tautan yang sudah diminta pemanggil (mis. dari SatuSehatSSRMEDialog). Harus dipanggil di EDT. */
    public void muat(String url) {
        noRmDimuat = tNoRm.getText().trim();
        sudahCadangan = false;
        tampilkan(++generasi, url, true);
    }

    /** Hentikan pemuatan/pemeriksaan dan kosongkan halaman (saat jendela ditutup). */
    public void lepas() {
        generasi++;
        noRmDimuat = "";
        final WebEngine we = engine;
        if (we != null) {
            Platform.runLater(() -> we.load("about:blank"));
        }
    }

    /**
     * Jendela terpisah (di dalam aplikasi) berisi RME Nasional, untuk form yang tidak punya tab sendiri
     * (Registrasi, Rawat Jalan, Rawat Inap, IGD). Kembalikan panelnya; jendela sudah tampil.
     */
    public static SatuSehatRMETertanam bukaJendela(java.awt.Window owner, String judul, String noRawat, String noRm) {
        final javax.swing.JDialog d = new javax.swing.JDialog(owner, judul, java.awt.Dialog.ModalityType.MODELESS);
        final SatuSehatRMETertanam p = new SatuSehatRMETertanam(new javax.swing.JTextField(noRawat), new javax.swing.JTextField(noRm));
        d.setContentPane(p);
        d.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                p.lepas();
            }
        });
        if (owner != null) {
            // Form asal ditutup/disembunyikan (banyak form Khanza hanya di-hide) -> jendela RME ikut ditutup & halaman dikosongkan,
            // jangan sampai RME pasien tetap terbuka/muncul lagi saat form dibuka untuk pasien lain.
            final java.awt.Window pemilik = owner;
            final java.awt.event.WindowAdapter tutupWin = new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    d.dispose();
                }

                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    d.dispose();
                }
            };
            final java.awt.event.ComponentAdapter tutupHide = new java.awt.event.ComponentAdapter() {
                @Override
                public void componentHidden(java.awt.event.ComponentEvent e) {
                    d.dispose();
                }
            };
            pemilik.addWindowListener(tutupWin);
            pemilik.addComponentListener(tutupHide);
            d.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    pemilik.removeWindowListener(tutupWin); // jangan menumpuk listener di form yang dipakai ulang
                    pemilik.removeComponentListener(tutupHide);
                }
            });
        }
        java.awt.Rectangle layar = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        // Selalu di tengah layar kerja (bukan relatif ke form asal, yang bisa lebih besar dari layar/berada di posisi lain)
        int w = Math.min(layar.width, Math.max(900, layar.width * 9 / 10));
        int h = Math.min(layar.height, Math.max(600, layar.height * 9 / 10));
        d.setBounds(layar.x + (layar.width - w) / 2, layar.y + (layar.height - h) / 2, w, h);
        d.setVisible(true);
        return p;
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void tampil(String pesan, Color warna) {
        SwingUtilities.invokeLater(() -> {
            status.setForeground(warna);
            status.setText("<html>" + esc(pesan) + "</html>");
        });
    }

    /** @param tertanam true = tampil di tab; false = langsung di browser terpisah. */
    private void mulai(boolean tertanam) {
        final String rm = tNoRm.getText().trim();
        final String rawat = tNoRw.getText().trim();
        if (rm.isEmpty()) {
            tampil("Pilih pasien terlebih dahulu.", INFO);
            return;
        }
        final int g = ++generasi;
        sudahCadangan = false;
        if (tertanam) {
            noRmDimuat = rm; // cegah pemuatan ganda saat tab diklik berulang
        }
        tampil("Meminta tautan RME Nasional ke SATUSEHAT...", INFO);
        Thread t = new Thread(() -> jalankan(g, rawat, rm, tertanam), "ssrme-tertanam");
        t.setDaemon(true);
        t.start();
    }

    private SatuSehatSSRME api() {
        if (ssrme == null) {
            ssrme = new SatuSehatSSRME();
        }
        return ssrme;
    }

    private void jalankan(int g, String rawat, String rm, boolean tertanam) {
        if (!SatuSehatSSRMEData.bolehBukaRme()) {
            noRmDimuat = "";
            tampil("Anda tidak punya hak membuka RME Nasional (hubungi Admin).", GALAT);
            return;
        }
        SatuSehatSSRME.Hasil h = api().bukaRme(rawat, rm);
        SatuSehatSSRMEData.catat(rawat, rm, SatuSehatSSRMEData.JENIS_BUKA, h.ok, h.kode, h.ok ? "" : h.pesan, h.requestId);
        if (h.ok) {
            tampilkan(g, h.url, tertanam);
            return;
        }
        if (!"CONSENT_REQUIRED".equals(h.kode)) {
            noRmDimuat = "";
            tampil(h.pesan, GALAT);
            return;
        }
        // Belum ada persetujuan pasien: minta tautan persetujuan, lalu tunggu sampai RME bisa dibuka.
        if (!SatuSehatSSRMEData.bolehMintaPersetujuan()) {
            noRmDimuat = "";
            tampil(h.pesan + " Anda tidak punya hak meminta persetujuan (hubungi Admin).", GALAT);
            return;
        }
        SatuSehatSSRME.Hasil c = api().mintaConsent(rawat, rm, false);
        SatuSehatSSRMEData.catat(rawat, rm, SatuSehatSSRMEData.JENIS_PERSETUJUAN, c.ok, c.kode, c.ok ? "" : c.pesan, c.requestId);
        if (!c.ok) {
            noRmDimuat = "";
            tampil(c.pesan, GALAT);
            return;
        }
        tampilkan(g, c.url, tertanam);
        tampil("Minta pasien membagikan Kode Akses dari SATUSEHAT Mobile, lalu masukkan di halaman persetujuan. "
                + "RME Nasional akan terbuka otomatis setelah kode diterima.", INFO);
        for (int i = 0; i < BATAS_PERIKSA; i++) {
            try {
                Thread.sleep(JEDA_PERIKSA_MS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            if (g != generasi || !isDisplayable()) {
                return;
            }
            SatuSehatSSRME.Hasil p = api().bukaRme(rawat, rm);
            if (p.ok) {
                SatuSehatSSRMEData.catat(rawat, rm, SatuSehatSSRMEData.JENIS_BUKA, true, "", "", p.requestId);
                sudahCadangan = false; // halaman RME boleh dibuka di browser bila WebView gagal
                tampilkan(g, p.url, tertanam);
                return;
            }
            if (!"CONSENT_REQUIRED".equals(p.kode) && !p.sementara) {
                noRmDimuat = "";
                SatuSehatSSRMEData.catat(rawat, rm, SatuSehatSSRMEData.JENIS_BUKA, false, p.kode, p.pesan, p.requestId);
                tampil(p.pesan, GALAT);
                return;
            }
        }
        noRmDimuat = "";
        tampil("Waktu menunggu persetujuan habis. Klik \"Muat ulang\" untuk mencoba lagi.", GALAT);
    }

    // ------------------------------------------------------------------ tampilan

    private void tampilkan(int g, String url, boolean tertanam) {
        if (g != generasi) {
            return;
        }
        urlTerakhir = url;
        if (!tertanam || !url.startsWith("https://")) {
            cadangan(url, tertanam ? "Tautan bukan https." : "");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                siapkanWeb();
                Platform.runLater(() -> {
                    try {
                        engine.load(url);
                        tampil("RME Nasional dimuat.", OK);
                    } catch (Throwable e) {
                        cadangan(url, "WebView gagal: " + e);
                    }
                });
            } catch (Throwable e) {
                cadangan(url, "WebView tidak tersedia: " + e);
            }
        });
    }

    /** Cadangan: buka di browser terpisah (sekali per tautan). */
    private void cadangan(String url, String sebab) {
        if (sudahCadangan) {
            return;
        }
        sudahCadangan = true;
        try {
            SatuSehatSSRME.bukaDiBrowser(url);
            tampil((sebab.isEmpty() ? "" : sebab + " ") + "Dibuka di browser terpisah.", INFO);
        } catch (Exception ex) {
            tampil((sebab.isEmpty() ? "" : sebab + " ") + "Browser gagal dibuka: " + ex.getMessage(), GALAT);
        }
    }

    /** Harus dipanggil di EDT. */
    private void siapkanWeb() {
        if (jfx != null) {
            return;
        }
        jfx = new JFXPanel();
        isi.add(jfx, BorderLayout.CENTER);
        isi.revalidate();
        Platform.setImplicitExit(false);
        Platform.runLater(() -> {
            WebView view = new WebView();
            WebEngine we = view.getEngine();
            we.setJavaScriptEnabled(true);
            we.setUserAgent("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Safari/605.1.15");
            we.setCreatePopupHandler(p -> we); // jendela baru dibuka di tampilan yang sama
            we.documentProperty().addListener((o, lama, baru) -> {
                if (baru != null) {
                    pasangKripto(we);
                }
            });
            we.getLoadWorker().stateProperty().addListener((o, lama, baru) -> {
                if (baru == Worker.State.FAILED) {
                    String lokasi = we.getLocation();
                    cadangan(urlTerakhir.isEmpty() ? lokasi : urlTerakhir, "Halaman gagal dimuat di dalam aplikasi.");
                }
            });
            engine = we;
            jfx.setScene(new Scene(view));
        });
    }

    private static synchronized String jsKripto() throws Exception {
        if (jsKripto == null) {
            try (InputStream in = SatuSehatRMETertanam.class.getResourceAsStream("/bridging/satusehat-kripto.js")) {
                if (in == null) {
                    throw new IllegalStateException("satusehat-kripto.js tidak ditemukan");
                }
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] b = new byte[4096];
                int n;
                while ((n = in.read(b)) > 0) {
                    out.write(b, 0, n);
                }
                jsKripto = new String(out.toByteArray(), "UTF-8");
            }
        }
        return jsKripto;
    }

    @SuppressWarnings("removal")
    private void pasangKripto(WebEngine we) {
        try {
            String lokasi = we.getLocation();
            if (lokasi == null || !lokasi.startsWith("https://")) {
                return; // jembatan kripto tidak diberikan ke halaman non-https
            }
            ((JSObject) we.executeScript("window")).setMember("kriptoJava", kripto);
            we.executeScript(jsKripto());
        } catch (Exception e) {
            System.out.println("SSRME kripto WebView: " + e);
        }
    }

    // ------------------------------------------------------------------ jembatan kripto (dari Khanza asli)

    public static class Kripto {
        private static java.security.spec.ECParameterSpec kurva(String nama) throws Exception {
            java.security.AlgorithmParameters ap = java.security.AlgorithmParameters.getInstance("EC");
            ap.init(new java.security.spec.ECGenParameterSpec(nama.equals("P-384") ? "secp384r1" : "secp256r1"));
            return ap.getParameterSpec(java.security.spec.ECParameterSpec.class);
        }

        private static byte[] tetap(java.math.BigInteger v, int n) {
            byte[] b = v.toByteArray(), h = new byte[n];
            if (b.length > n) {
                System.arraycopy(b, b.length - n, h, 0, n);
            } else {
                System.arraycopy(b, 0, h, n - b.length, b.length);
            }
            return h;
        }

        private static String enc(byte[] b) {
            return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        }

        private static byte[] dec(String s) {
            return Base64.getUrlDecoder().decode(s);
        }

        public String ecGenerate(String crv) throws Exception {
            java.security.spec.ECParameterSpec sp = kurva(crv);
            java.security.KeyPairGenerator kpg = java.security.KeyPairGenerator.getInstance("EC");
            kpg.initialize(sp);
            java.security.KeyPair kp = kpg.generateKeyPair();
            int n = (sp.getOrder().bitLength() + 7) / 8;
            java.security.spec.ECPoint w = ((java.security.interfaces.ECPublicKey) kp.getPublic()).getW();
            return enc(tetap(((java.security.interfaces.ECPrivateKey) kp.getPrivate()).getS(), n)) + "." + enc(tetap(w.getAffineX(), n)) + "." + enc(tetap(w.getAffineY(), n));
        }

        public String ecdh(String crv, String d, String x, String y) throws Exception {
            java.security.spec.ECParameterSpec sp = kurva(crv);
            java.security.KeyFactory kf = java.security.KeyFactory.getInstance("EC");
            javax.crypto.KeyAgreement ka = javax.crypto.KeyAgreement.getInstance("ECDH");
            ka.init(kf.generatePrivate(new java.security.spec.ECPrivateKeySpec(new java.math.BigInteger(1, dec(d)), sp)));
            ka.doPhase(kf.generatePublic(new java.security.spec.ECPublicKeySpec(new java.security.spec.ECPoint(new java.math.BigInteger(1, dec(x)), new java.math.BigInteger(1, dec(y))), sp)), true);
            return enc(ka.generateSecret());
        }

        public String hmac(String hash, String key, String data) throws Exception {
            javax.crypto.Mac m = javax.crypto.Mac.getInstance("Hmac" + hash.replace("-", ""));
            byte[] k = dec(key);
            m.init(new javax.crypto.spec.SecretKeySpec(k.length == 0 ? new byte[1] : k, m.getAlgorithm()));
            return enc(m.doFinal(dec(data)));
        }

        public String digest(String hash, String data) throws Exception {
            return enc(java.security.MessageDigest.getInstance(hash).digest(dec(data)));
        }

        public String gcm(boolean sandi, String key, String iv, String aad, String data) throws Exception {
            javax.crypto.Cipher c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
            c.init(sandi ? javax.crypto.Cipher.ENCRYPT_MODE : javax.crypto.Cipher.DECRYPT_MODE, new javax.crypto.spec.SecretKeySpec(dec(key), "AES"), new javax.crypto.spec.GCMParameterSpec(128, dec(iv)));
            byte[] a = dec(aad);
            if (a.length > 0) {
                c.updateAAD(a);
            }
            return enc(c.doFinal(dec(data)));
        }
    }
}
