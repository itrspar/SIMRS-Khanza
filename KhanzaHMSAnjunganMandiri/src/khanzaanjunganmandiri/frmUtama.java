package khanzaanjunganmandiri;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Layar utama kiosk: layar penuh, kartu menu besar untuk sentuhan.
 * Menu: Ambil Antrian, Daftar Pasien Lama, Check-In Mobile JKN.
 */
public class frmUtama extends JFrame {

    private final Tema.Pil pesan = new Tema.Pil();
    private final JLabel namaRS = new JLabel("Anjungan Pasien Mandiri");
    private final JLabel tanggal = new JLabel(" ", SwingConstants.RIGHT);
    private final JLabel jam = new JLabel(" ", SwingConstants.RIGHT);
    private final SimpleDateFormat fTanggal = new SimpleDateFormat("EEEE, d MMMM yyyy", new Locale("id", "ID"));
    private final SimpleDateFormat fJam = new SimpleDateFormat("HH:mm:ss");
    private Timer hapusPesan;

    public frmUtama() {
        setTitle("Anjungan Mandiri");
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(layar);
        setLocation(0, 0);

        Tema.Latar isi = new Tema.Latar(new BorderLayout());
        setContentPane(isi);
        isi.add(kepala(), BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(1, 3, Tema.px(8), 0));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(Tema.px(20), Tema.px(30), 0, Tema.px(30)));
        menu.add(kartu("AMBIL ANTRIAN", "Nomor antrian untuk loket pendaftaran", Tema.Ikon.TIKET, new Color(0x1E6FB8),
                e -> ambilAntrian()));
        menu.add(kartu("DAFTAR PASIEN LAMA", "Sudah punya nomor rekam medis, cara bayar umum", Tema.Ikon.PASIEN,
                new Color(0x1E9E6A), e -> new DlgPasienLama(this).setVisible(true)));
        menu.add(kartu("CHECK-IN MOBILE JKN", "Khusus pasien lama yang sudah mendaftar lewat Mobile JKN. Pasien baru silakan ke loket", Tema.Ikon.PONSEL,
                new Color(0xE0802B), e -> new DlgCheckinMJKN(this).setVisible(true)));
        isi.add(menu, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createEmptyBorder(Tema.px(8), 0, Tema.px(22), 0));
        bawah.setPreferredSize(new Dimension(10, Tema.px(88)));
        bawah.add(pesan);
        // Ikon kecil uji Frista untuk petugas IT: hanya tampil bila Frista aktif dan PIN petugas (FRISTAPINUJI) diisi
        JPanel dasar = new JPanel(new BorderLayout());
        dasar.setOpaque(false);
        dasar.add(bawah, BorderLayout.CENTER);
        if (Frista.aktif() && !Pengaturan.get("FRISTAPINUJI", "").isEmpty()) {
            JPanel pojok = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, Tema.px(18), Tema.px(10)));
            pojok.setOpaque(false);
            ikonUji.addActionListener(e -> new DlgUjiFrista(this).setVisible(true));
            pojok.add(ikonUji);
            dasar.add(pojok, BorderLayout.EAST);
        }
        // Spanduk hasil verifikasi wajah untuk satpam/petugas (tinggi tetap supaya tata letak tidak bergeser)
        notifPanel.setOpaque(false);
        notifPanel.setPreferredSize(new Dimension(10, Tema.px(56)));
        notifTeks.setFont(Tema.font(Font.BOLD, 24));
        notifTeks.setForeground(Color.WHITE);
        notifPanel.add(notifTeks, BorderLayout.CENTER);
        JPanel notifPembungkus = new JPanel(new BorderLayout());
        notifPembungkus.setOpaque(false);
        notifPembungkus.setBorder(BorderFactory.createEmptyBorder(Tema.px(4), Tema.px(30), 0, Tema.px(30)));
        notifPembungkus.add(notifPanel, BorderLayout.CENTER);
        dasar.add(notifPembungkus, BorderLayout.NORTH);
        isi.add(dasar, BorderLayout.SOUTH);

        // jam berjalan
        Timer jamBerjalan = new Timer(1000, e -> perbaruiJam());
        jamBerjalan.setInitialDelay(0);
        jamBerjalan.start();
        muatNamaRS();

        // Keluar untuk petugas: Ctrl+Shift+Q dari keyboard (kiosk tidak memiliki keyboard)
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK), "keluar");
        getRootPane().getActionMap().put("keluar", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private JPanel kepala() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.UTAMA_GELAP, getWidth(), 0, Tema.UTAMA));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(Tema.px(20), Tema.px(36), Tema.px(20), Tema.px(36)));

        JPanel kiri = new JPanel(new GridLayout(2, 1));
        kiri.setOpaque(false);
        namaRS.setFont(Tema.font(Font.BOLD, 34));
        namaRS.setForeground(Color.WHITE);
        JLabel sub = new JLabel("ANJUNGAN PASIEN MANDIRI  |  Silakan pilih layanan");
        sub.setFont(Tema.font(Font.PLAIN, 18));
        sub.setForeground(new Color(0xD6E8F8));
        kiri.add(namaRS);
        kiri.add(sub);
        p.add(kiri, BorderLayout.CENTER);

        JPanel kanan = new JPanel(new GridLayout(2, 1));
        kanan.setOpaque(false);
        jam.setFont(Tema.font(Font.BOLD, 30));
        jam.setForeground(Color.WHITE);
        tanggal.setFont(Tema.font(Font.PLAIN, 17));
        tanggal.setForeground(new Color(0xD6E8F8));
        kanan.add(jam);
        kanan.add(tanggal);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    private Tema.KartuMenu kartu(String judul, String ket, Tema.Ikon ikon, Color warna, java.awt.event.ActionListener aksi) {
        Tema.KartuMenu k = new Tema.KartuMenu(judul, ket, ikon, warna);
        k.addActionListener(aksi);
        return k;
    }

    private final IkonUji ikonUji = new IkonUji();

    private boolean notifAda = false, notifBaik = true;
    private final JLabel notifTeks = new JLabel(" ", SwingConstants.CENTER);
    private final JPanel notifPanel = new JPanel(new BorderLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            if (!notifAda) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.aa(g2);
            g2.setColor(notifBaik ? new Color(0x1E9E6A) : new Color(0xE0802B));
            g2.fill(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), Tema.px(24), Tema.px(24)));
            g2.dispose();
        }
    };

    /** Menampilkan kabar verifikasi wajah terbaru (selama FRISTANOTIFDETIK) di spanduk layar utama. */
    private void perbaruiNotif() {
        Notifikasi.Kabar k = Notifikasi.aktif();
        boolean ada = k != null;
        String teks = ada ? k.teks + "   (" + fJam.format(new Date(k.waktu)) + ")" : " ";
        if (ada != notifAda || (ada && (k.baik != notifBaik || !teks.equals(notifTeks.getText())))) {
            notifAda = ada;
            notifBaik = ada && k.baik;
            notifTeks.setText(teks);
            notifPanel.repaint();
        }
    }

    /** Tombol bulat kecil bergambar wajah; warna = kesehatan Frista menurut kejadian terakhir (abu, hijau, merah). */
    private static class IkonUji extends javax.swing.JButton {
        IkonUji() {
            setPreferredSize(new Dimension(Tema.px(46), Tema.px(46)));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.aa(g2);
            int k = Frista.kesehatan();
            Color warna = k == 1 ? Tema.HIJAU : (k == 2 ? Tema.MERAH : new Color(0x9AABBC));
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), getModel().isPressed() ? 255 : 215));
            g2.fillOval(1, 1, w - 2, h - 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new java.awt.BasicStroke(Tema.px(2f)));
            int d = (int) (w * 0.5);
            g2.drawOval((w - d) / 2, (int) (h * 0.2), d, d);
            g2.fillOval((int) (w * 0.38), (int) (h * 0.37), Tema.px(4), Tema.px(4));
            g2.fillOval((int) (w * 0.58), (int) (h * 0.37), Tema.px(4), Tema.px(4));
            g2.drawArc((int) (w * 0.38), (int) (h * 0.38), (int) (w * 0.24), (int) (h * 0.18), 200, 140);
            g2.drawArc((int) (w * 0.2), (int) (h * 0.66), (int) (w * 0.6), (int) (h * 0.5), 20, 140);
            g2.dispose();
        }
    }

    private void perbaruiJam() {
        ikonUji.repaint();
        perbaruiNotif();
        Date sekarang = new Date();
        jam.setText(fJam.format(sekarang));
        tanggal.setText(fTanggal.format(sekarang));
    }

    /** Nama instansi dari tabel setting, dimuat di latar agar layar langsung tampil. */
    private void muatNamaRS() {
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return Identitas.nama();
            }

            @Override
            protected void done() {
                try {
                    String nama = get();
                    if (nama != null && !nama.trim().isEmpty()) {
                        namaRS.setText(nama);
                    }
                } catch (Exception e) {
                    // nama bawaan tetap dipakai
                }
            }
        }.execute();
    }

    private void tampilPesan(String teks) {
        pesan.pesan(teks);
        if (hapusPesan != null) {
            hapusPesan.stop();
        }
        hapusPesan = new Timer(8000, e -> pesan.pesan(" "));
        hapusPesan.setRepeats(false);
        hapusPesan.start();
    }

    private void ambilAntrian() {
        tampilPesan("Mohon tunggu...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                String nomor = Antrian.ambil();
                if (nomor == null) {
                    return null;
                }
                return Antrian.cetak(nomor) ? nomor : "!" + nomor;
            }

            @Override
            protected void done() {
                try {
                    String hasil = get();
                    if (hasil == null) {
                        tampilPesan("Maaf, nomor antrian gagal diambil. Silakan menuju loket.");
                    } else if (hasil.startsWith("!")) {
                        tampilPesan("Nomor antrian Anda " + hasil.substring(1) + ". Printer bermasalah, catat nomor ini.");
                    } else {
                        tampilPesan("Nomor antrian Anda " + hasil + ". Silakan ambil struk Anda.");
                    }
                } catch (Exception e) {
                    System.out.println("frmUtama.ambilAntrian : " + e);
                    e.printStackTrace();
                    tampilPesan("Maaf, terjadi gangguan. Silakan menuju loket.");
                }
            }
        }.execute();
    }
}
