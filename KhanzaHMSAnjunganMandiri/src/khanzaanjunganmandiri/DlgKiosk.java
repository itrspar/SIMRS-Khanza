package khanzaanjunganmandiri;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Dasar semua layar layanan kiosk: layar penuh dengan pita judul, kembali ke
 * beranda bila tidak disentuh (IDLEDETIK), dan layar hasil bersama.
 */
public abstract class DlgKiosk extends JDialog {

    protected final CardLayout kartu = new CardLayout();
    protected final JPanel isi = new JPanel(kartu);

    private final Timer idle;
    private final AWTEventListener pendengar;
    private Timer tutupOtomatis;

    private final Tema.IkonStatus ikonHasil = new Tema.IkonStatus();
    private final JLabel hasilJudul = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel hasilIsi = new JLabel(" ", SwingConstants.CENTER);

    protected DlgKiosk(JFrame induk, String judul, String sub) {
        super(induk, true);
        setUndecorated(true);
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(layar);
        setLocation(0, 0);

        Tema.Latar akar = new Tema.Latar(new BorderLayout());
        akar.add(new Tema.Pita(judul, sub), BorderLayout.NORTH);
        isi.setOpaque(false);
        akar.add(isi, BorderLayout.CENTER);
        setContentPane(akar);

        isi.add(layarHasil(), "hasil");
        isi.add(layarTunggu(), "tunggu");

        idle = new Timer(Pengaturan.angka("IDLEDETIK", 60) * 1000, e -> dispose());
        idle.setRepeats(false);
        pendengar = ev -> idle.restart();
        Toolkit.getDefaultToolkit().addAWTEventListener(pendengar,
                AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);
        idle.start();
    }

    @Override
    public void dispose() {
        idle.stop();
        if (tutupOtomatis != null) {
            tutupOtomatis.stop();
        }
        Toolkit.getDefaultToolkit().removeAWTEventListener(pendengar);
        super.dispose();
    }

    protected void tampil(String nama) {
        kartu.show(isi, nama);
    }

    /** Menunda kembali ke beranda saat proses panjang berjalan di luar layar kiosk (mis. jendela Frista). */
    protected void jagaAktif() {
        idle.restart();
    }

    /** Halaman dengan jarak tepi standar. */
    protected JPanel halaman() {
        JPanel p = new JPanel(new BorderLayout(0, Tema.px(14)));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(Tema.px(20), Tema.px(40), Tema.px(22), Tema.px(40)));
        return p;
    }

    /** Baris tombol di bawah halaman. */
    protected JPanel barisTombol(Tema.Tombol... tombol) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, Tema.px(18), 0));
        p.setOpaque(false);
        for (Tema.Tombol t : tombol) {
            p.add(t);
        }
        return p;
    }

    protected Tema.Tombol tombolBatal(String teks) {
        Tema.Tombol b = new Tema.Tombol(teks, Tema.Gaya.NETRAL, 21);
        b.addActionListener(e -> dispose());
        return b;
    }

    /** Judul besar di tengah halaman, dengan baris kecil di bawahnya. */
    protected JPanel judulHalaman(String besar, String kecil) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel a = new JLabel(besar, SwingConstants.CENTER);
        a.setFont(Tema.font(Font.BOLD, 30));
        a.setForeground(Tema.TEKS);
        a.setAlignmentX(0.5f);
        p.add(a);
        if (kecil != null && !kecil.isEmpty()) {
            p.add(Box.createVerticalStrut(Tema.px(4)));
            JLabel b = new JLabel(kecil, SwingConstants.CENTER);
            b.setFont(Tema.font(Font.PLAIN, 19));
            b.setForeground(Tema.REDUP);
            b.setAlignmentX(0.5f);
            p.add(b);
        }
        return p;
    }

    // ---- layar tunggu dan hasil bersama ----

    private final JLabel tungguTeks = new JLabel("Mohon tunggu...", SwingConstants.CENTER);

    private JPanel layarTunggu() {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        tungguTeks.setFont(Tema.font(Font.BOLD, 34));
        tungguTeks.setForeground(Tema.UTAMA_GELAP);
        p.add(tungguTeks);
        return p;
    }

    /** Layar sementara selama proses ke database berjalan. */
    protected void tampilTunggu(String teks) {
        tungguTeks.setText(teks);
        tampil("tunggu");
    }

    private JPanel layarHasil() {
        JPanel p = halaman();
        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        ikonHasil.setAlignmentX(0.5f);
        hasilJudul.setFont(Tema.font(Font.BOLD, 38));
        hasilJudul.setAlignmentX(0.5f);
        hasilIsi.setFont(Tema.font(Font.PLAIN, 24));
        hasilIsi.setForeground(Tema.TEKS);
        hasilIsi.setAlignmentX(0.5f);
        tengah.add(Box.createVerticalGlue());
        tengah.add(ikonHasil);
        tengah.add(Box.createVerticalStrut(Tema.px(10)));
        tengah.add(hasilJudul);
        tengah.add(Box.createVerticalStrut(Tema.px(14)));
        tengah.add(hasilIsi);
        tengah.add(Box.createVerticalGlue());
        p.add(tengah, BorderLayout.CENTER);
        Tema.Tombol selesai = new Tema.Tombol("SELESAI", Tema.Gaya.UTAMA, 26);
        selesai.addActionListener(e -> dispose());
        tombolHasil = barisTombol(selesai);
        p.add(tombolHasil, BorderLayout.SOUTH);
        return p;
    }

    private JPanel tombolHasil;
    private Tema.Tombol tombolEkstra;

    /**
     * @param baik       true = centang hijau, false = silang merah
     * @param tutupDetik tutup otomatis setelah sekian detik (0 = tidak ditutup, mis. "Mohon tunggu")
     */
    protected void tampilHasil(boolean baik, String judul, String isiHtml, int tutupDetik) {
        tampilHasil(baik, judul, isiHtml, tutupDetik, null);
    }

    /** Seperti tampilHasil, dengan satu tombol tambahan di sebelah kiri SELESAI (mis. "Lanjut verifikasi wajah"). */
    protected void tampilHasil(boolean baik, String judul, String isiHtml, int tutupDetik, Tema.Tombol ekstra) {
        if (tombolEkstra != null) {
            tombolHasil.remove(tombolEkstra);
            tombolEkstra = null;
        }
        if (ekstra != null) {
            tombolHasil.add(ekstra, 0);
            tombolEkstra = ekstra;
        }
        tombolHasil.revalidate();
        tombolHasil.repaint();
        ikonHasil.set(baik);
        hasilJudul.setForeground(baik ? Tema.HIJAU : Tema.MERAH);
        hasilJudul.setText(judul);
        hasilIsi.setText("<html><div style='text-align:center'>" + isiHtml + "</div></html>");
        tampil("hasil");
        if (tutupOtomatis != null) {
            tutupOtomatis.stop();
        }
        if (tutupDetik > 0) {
            // HASILMINDETIK: layar hasil tidak ditutup lebih cepat dari ini (supaya pasien sempat membaca)
            int detik = Math.max(tutupDetik, Pengaturan.angka("HASILMINDETIK", 0));
            tutupOtomatis = new Timer(detik * 1000, e -> dispose());
            tutupOtomatis.setRepeats(false);
            tutupOtomatis.start();
            // timer "tanpa sentuhan" tidak boleh menutup layar hasil lebih dulu dari batas ini
            idle.setInitialDelay(Math.max(idle.getInitialDelay(), (detik + 5) * 1000));
            idle.restart();
        }
    }

    /** Layar hasil dengan ikon informasi oranye (arahan netral, bukan berhasil atau gagal). */
    protected void tampilInfo(String judul, String isiHtml, int tutupDetik, Tema.Tombol ekstra) {
        tampilHasil(true, judul, isiHtml, tutupDetik, ekstra);
        ikonHasil.setInfo();
    }

    protected void tampilInfo(String judul, String isiHtml, int tutupDetik) {
        tampilHasil(true, judul, isiHtml, tutupDetik);
        ikonHasil.setInfo();
        hasilJudul.setForeground(Tema.AMBER);
    }

    /**
     * Mengarahkan pasien ke loket pendaftaran: mencetak tiket antrian loket (nomor dari urutan
     * yang sama dengan Ambil Antrian) lalu menampilkan arahannya.
     */
    protected void alihkanKeLoket(String alasan) {
        tampilTunggu("Menyiapkan tiket loket...");
        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() {
                String nomor = Antrian.ambil();
                if (nomor == null) {
                    return new String[]{null, ""};
                }
                return new String[]{nomor, Antrian.cetak(nomor) ? "ok" : "printer"};
            }

            @Override
            protected void done() {
                String judul = "Silakan menuju loket pendaftaran";
                try {
                    String[] h = get();
                    if (h[0] == null) {
                        tampilInfo(judul, esc(alasan) + "<br><br><span style='color:#62768A'>Tiket antrian belum dapat dicetak. "
                                + "Silakan langsung menghubungi petugas loket.</span>", 20);
                    } else {
                        String catatan = h[1].equals("printer")
                                ? "Printer bermasalah, catat nomor ini dan sebutkan kepada petugas."
                                : "Berikan tiket ini kepada petugas loket pendaftaran.";
                        tampilInfo(judul, esc(alasan) + "<br><br>Nomor antrian loket Anda<br><span style='font-size:"
                                + Tema.px(72) + "px;color:#134F86'><b>" + esc(h[0]) + "</b></span><br><span style='color:#62768A'>"
                                + catatan + "</span>", 25);
                    }
                } catch (Exception e) {
                    tampilInfo(judul, esc(alasan), 20);
                }
            }
        }.execute();
    }

    /** Tombol kecil untuk pasien yang ingin langsung dilayani di loket pendaftaran. */
    protected Tema.Tombol tombolTiketLoket() {
        Tema.Tombol b = new Tema.Tombol("AMBIL TIKET LOKET", Tema.Gaya.UTAMA, 21);
        b.addActionListener(e -> alihkanKeLoket("Anda akan dibantu langsung oleh petugas di loket pendaftaran."));
        return b;
    }

    protected static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
