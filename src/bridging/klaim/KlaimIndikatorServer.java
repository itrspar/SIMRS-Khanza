package bridging.klaim;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * [juli] Tanda koneksi ke server E-Klaim: bulatan hijau (terhubung), merah (tidak terjangkau), abu (memeriksa).
 * Cek = buka soket TCP ke host:port {@code WSEKLAIM} lewat {@link bridging.ApiINACBG#isServerReachable()} — tidak ada
 * data/kunci yang dikirim. Diulang tiap 30 detik selama komponen tampil; klik = periksa sekarang.
 */
public final class KlaimIndikatorServer extends JLabel {

    private static final long serialVersionUID = 1L;
    private static final Color HIJAU = new Color(0x2E7D32), MERAH = new Color(0xC62828), ABU = new Color(0x9E9E9E);
    private static final int JEDA_MS = 30000;

    private volatile boolean aktif;
    private volatile boolean memeriksa;
    private volatile Boolean terakhir;
    private Thread pemeriksa;
    private final Object kunci = new Object();

    public KlaimIndikatorServer() {
        setText("E-Klaim");
        setIcon(new Bulat(ABU));
        setIconTextGap(5);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Memeriksa koneksi server E-Klaim…");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                periksaSekarang();
            }
        });
    }

    /** true bila pemeriksaan terakhir terhubung; null bila belum pernah diperiksa. */
    public Boolean terhubung() {
        return terakhir;
    }

    public void periksaSekarang() {
        synchronized (kunci) {
            kunci.notifyAll();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (aktif) return;
        aktif = true;
        pemeriksa = new Thread(this::putar, "indikator-eklaim");
        pemeriksa.setDaemon(true);
        pemeriksa.start();
    }

    @Override
    public void removeNotify() {
        aktif = false;
        periksaSekarang();
        super.removeNotify();
    }

    private void putar() {
        while (aktif) {
            if (!memeriksa) periksa();
            synchronized (kunci) {
                try {
                    kunci.wait(JEDA_MS);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    private void periksa() {
        memeriksa = true;
        SwingUtilities.invokeLater(() -> {
            setIcon(new Bulat(ABU));
            setToolTipText("Memeriksa koneksi server E-Klaim…");
        });
        String alamat = alamat();
        long mulai = System.currentTimeMillis();
        boolean ok;
        try {
            ok = bridging.ApiINACBG.isServerReachable();
        } catch (Throwable t) {
            ok = false;
        }
        long ms = System.currentTimeMillis() - mulai;
        terakhir = ok;
        memeriksa = false;
        final boolean hasil = ok;
        final String jam = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        SwingUtilities.invokeLater(() -> {
            setIcon(new Bulat(hasil ? HIJAU : MERAH));
            setText(hasil ? "E-Klaim terhubung" : "E-Klaim tidak terhubung");
            setForeground(hasil ? HIJAU : MERAH);
            setToolTipText("<html>Server E-Klaim " + alamat + "<br>" + (hasil ? "Terhubung (" + ms + " ms)" : "Tidak dapat dijangkau")
                    + "<br>Diperiksa " + jam + " · klik untuk periksa ulang</html>");
        });
    }

    /** host:port saja (tanpa path) untuk tooltip. */
    private static String alamat() {
        try {
            java.net.URL u = new java.net.URL(bridging.ApiINACBG.getUrlWS());
            return u.getHost() + (u.getPort() > 0 ? ":" + u.getPort() : "");
        } catch (Exception e) {
            return "(alamat belum diatur)";
        }
    }

    /** Bulatan berwarna 10 px. */
    private static final class Bulat implements Icon {
        private final Color warna;

        Bulat(Color warna) {
            this.warna = warna;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, 10, 10);
            g2.setColor(warna.darker());
            g2.drawOval(x, y, 10, 10);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 11; }
        @Override public int getIconHeight() { return 11; }
    }
}
