package rekammedis;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/**
 * Rekam tutorial Lembar Jadwal Pemberian Obat: adegan nyata (pasien contoh, DB lokal, TANPA simpan)
 * -> gambar + caption -> video AVI (MJPEG) + subtitle .srt + naskah .txt.
 * Argumen: folder keluaran, no_rawat uji.
 */
public class TutorialJadwalObat {
    static final int FPS = 2;
    static File keluar;
    static LembarJadwalObat l;
    static final List<BufferedImage> adeganGambar = new ArrayList<>();
    static final List<String> adeganTeks = new ArrayList<>();
    static final List<Integer> adeganDetik = new ArrayList<>();
    static int W, H;

    // ---------------- refleksi ----------------
    static Field fld(Class<?> c, String n) throws Exception {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(n);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // lanjut ke induk
            }
        }
        throw new NoSuchFieldException(n);
    }

    static Object get(Object o, String n) throws Exception {
        return fld(o.getClass(), n).get(o);
    }

    static void set(Object o, String n, Object v) throws Exception {
        fld(o.getClass(), n).set(o, v);
    }

    static Object panggil(Object o, String n, Object... arg) throws Exception {
        for (Method m : o.getClass().getDeclaredMethods()) {
            if (m.getName().equals(n) && m.getParameterCount() == arg.length) {
                m.setAccessible(true);
                return m.invoke(o, arg);
            }
        }
        throw new NoSuchMethodException(n);
    }

    interface Kerja {
        void jalan() throws Exception;
    }

    static void edt(Kerja k) throws Exception {
        Exception[] e = new Exception[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                k.jalan();
            } catch (Exception x) {
                e[0] = x;
            }
        });
        if (e[0] != null) {
            throw e[0];
        }
    }

    static void nanti(Kerja k) {
        SwingUtilities.invokeLater(() -> {
            try {
                k.jalan();
            } catch (Exception x) {
                x.printStackTrace();
            }
        });
    }

    static void tunggu(int ms) throws Exception {
        Thread.sleep(ms);
    }

    static List<?> daftar() throws Exception {
        return (List<?>) get(l, "daftar");
    }

    static Object baris(String awalNama) throws Exception {
        for (Object o : daftar()) {
            if (String.valueOf(get(o, "nama")).toLowerCase().startsWith(awalNama.toLowerCase())) {
                return o;
            }
        }
        throw new IllegalStateException("baris tidak ada: " + awalNama);
    }

    static JTable tabel() throws Exception {
        return (JTable) get(l, "tabel");
    }

    // ---------------- tangkapan ----------------
    /** Lukis lembar + semua dialog yang sedang tampil di atasnya (tidak bergantung jendela lain di layar). */
    static BufferedImage tangkap() throws Exception {
        BufferedImage[] img = new BufferedImage[1];
        edt(() -> {
            BufferedImage b = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = b.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, W, H);
            l.getRootPane().paint(g);
            Point asal = l.getLocationOnScreen();
            for (Window w : Window.getWindows()) {
                if (w != l && w.isShowing() && w instanceof JDialog) {
                    Point p = w.getLocationOnScreen();
                    Graphics2D g2 = (Graphics2D) g.create(p.x - asal.x, p.y - asal.y, w.getWidth(), w.getHeight());
                    g2.setColor(new Color(0xF0F0F0));
                    g2.fillRect(0, 0, w.getWidth(), w.getHeight());
                    ((JDialog) w).getRootPane().paint(g2);
                    g2.setColor(new Color(0x2F6F8F));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRect(0, 0, w.getWidth() - 1, w.getHeight() - 1);
                    g2.dispose();
                }
            }
            g.dispose();
            img[0] = b;
        });
        return img[0];
    }

    /** Titik penunjuk (lingkaran) pada posisi tertentu relatif terhadap lembar. */
    static void penunjuk(BufferedImage b, Rectangle r) {
        if (r == null) {
            return;
        }
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(230, 60, 40, 220));
        g.setStroke(new BasicStroke(4));
        g.drawRoundRect(r.x - 4, r.y - 4, r.width + 8, r.height + 8, 12, 12);
        g.dispose();
    }

    static Rectangle sel(int baris, int kolom) throws Exception {
        Rectangle[] r = new Rectangle[1];
        edt(() -> {
            JTable t = tabel();
            Rectangle c = t.getCellRect(baris, kolom, true);
            Point p = SwingUtilities.convertPoint(t, c.getLocation(), l.getRootPane());
            r[0] = new Rectangle(p.x, p.y, c.width, c.height);
        });
        return r[0];
    }

    static Rectangle komponen(Component c) throws Exception {
        Rectangle[] r = new Rectangle[1];
        edt(() -> {
            Point p = SwingUtilities.convertPoint(c.getParent(), c.getLocation(), l.getRootPane());
            r[0] = new Rectangle(p.x, p.y, c.getWidth(), c.getHeight());
        });
        return r[0];
    }

    /** Caption: pita gelap di bawah gambar, teks putih dibungkus otomatis. */
    static BufferedImage beriCaption(BufferedImage src, String judul, String teks) {
        int pita = 118;
        BufferedImage b = new BufferedImage(W, H + pita, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(src, 0, 0, null);
        g.setColor(new Color(0x173A4D));
        g.fillRect(0, H, W, pita);
        g.setColor(new Color(0x4FB3D9));
        g.fillRect(0, H, W, 5);
        g.setFont(new Font("Tahoma", Font.BOLD, 22));
        g.setColor(new Color(0xFFD866));
        g.drawString(judul, 28, H + 38);
        g.setFont(new Font("Tahoma", Font.PLAIN, 19));
        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        int y = H + 68;
        StringBuilder brs = new StringBuilder();
        for (String kata : teks.split(" ")) {
            if (fm.stringWidth(brs + " " + kata) > W - 56 && brs.length() > 0) {
                g.drawString(brs.toString(), 28, y);
                y += 26;
                brs.setLength(0);
            }
            brs.append(brs.length() == 0 ? "" : " ").append(kata);
        }
        g.drawString(brs.toString(), 28, y);
        g.dispose();
        return b;
    }

    static int nomor = 0;

    static void adegan(String judul, String teks, int detik, Rectangle... tunjuk) throws Exception {
        tunggu(500);
        BufferedImage b = tangkap();
        for (Rectangle r : tunjuk) {
            penunjuk(b, r);
        }
        nomor++;
        BufferedImage jadi = beriCaption(b, judul, teks);
        adeganGambar.add(jadi);
        adeganTeks.add(judul + " - " + teks);
        adeganDetik.add(detik);
        ImageIO.write(jadi, "png", new File(keluar, String.format("adegan_%02d.png", nomor)));
        System.out.println("adegan " + nomor + ": " + judul);
    }

    static BufferedImage kartu(String judul, String sub, String kecil) {
        BufferedImage b = new BufferedImage(W, H + 118, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x173A4D));
        g.fillRect(0, 0, b.getWidth(), b.getHeight());
        g.setColor(new Color(0x4FB3D9));
        g.fillRect(0, b.getHeight() / 2 + 40, b.getWidth(), 4);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Tahoma", Font.BOLD, 44));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(judul, (b.getWidth() - fm.stringWidth(judul)) / 2, b.getHeight() / 2 - 20);
        g.setFont(new Font("Tahoma", Font.PLAIN, 24));
        g.setColor(new Color(0xFFD866));
        fm = g.getFontMetrics();
        g.drawString(sub, (b.getWidth() - fm.stringWidth(sub)) / 2, b.getHeight() / 2 + 25);
        g.setFont(new Font("Tahoma", Font.PLAIN, 18));
        g.setColor(new Color(0xC9DCE6));
        fm = g.getFontMetrics();
        g.drawString(kecil, (b.getWidth() - fm.stringWidth(kecil)) / 2, b.getHeight() / 2 + 90);
        g.dispose();
        return b;
    }

    static void tutupDialog() throws Exception {
        edt(() -> {
            for (Window w : Window.getWindows()) {
                if (w != l && w.isShowing() && w instanceof JDialog) {
                    w.dispose();
                }
            }
        });
        tunggu(400);
    }

    static JDialog dialogTerbuka() throws Exception {
        JDialog[] d = new JDialog[1];
        edt(() -> {
            for (Window w : Window.getWindows()) {
                if (w != l && w.isShowing() && w instanceof JDialog) {
                    d[0] = (JDialog) w;
                }
            }
        });
        return d[0];
    }

    static <T extends Component> T cari(Container c, Class<T> jenis, String teks) {
        for (Component k : c.getComponents()) {
            if (jenis.isInstance(k) && (teks == null || (k instanceof JButton && teks.equals(((JButton) k).getText())))) {
                return jenis.cast(k);
            }
            if (k instanceof Container) {
                T t = cari((Container) k, jenis, teks);
                if (t != null) {
                    return t;
                }
            }
        }
        return null;
    }

    // ---------------- video ----------------
    static void tulisAvi(File f) throws Exception {
        List<byte[]> jpg = new ArrayList<>();
        List<Integer> ulang = new ArrayList<>();
        ImageWriter iw = ImageIO.getImageWritersByFormatName("jpeg").next();
        ImageWriteParam pr = iw.getDefaultWriteParam();
        pr.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        pr.setCompressionQuality(0.85f);
        for (int i = 0; i < adeganGambar.size(); i++) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            try (MemoryCacheImageOutputStream mo = new MemoryCacheImageOutputStream(bo)) {
                iw.setOutput(mo);
                iw.write(null, new IIOImage(adeganGambar.get(i), null, null), pr);
            }
            jpg.add(bo.toByteArray());
            ulang.add(adeganDetik.get(i) * FPS);
        }
        int w = adeganGambar.get(0).getWidth(), h = adeganGambar.get(0).getHeight();
        int total = 0, maks = 0;
        for (int i = 0; i < jpg.size(); i++) {
            total += ulang.get(i);
            maks = Math.max(maks, jpg.get(i).length);
        }
        try (RandomAccessFile o = new RandomAccessFile(f, "rw")) {
            o.setLength(0);
            fourcc(o, "RIFF");
            long posRiff = o.getFilePointer();
            le32(o, 0);
            fourcc(o, "AVI ");
            fourcc(o, "LIST");
            le32(o, 4 + (8 + 56) + (8 + 4 + (8 + 56) + (8 + 40)));   // 'hdrl' + avih + LIST strl
            fourcc(o, "hdrl");
            fourcc(o, "avih");
            le32(o, 56);
            le32(o, 1000000 / FPS);
            le32(o, maks * FPS);
            le32(o, 0);
            le32(o, 0x10);
            le32(o, total);
            le32(o, 0);
            le32(o, 1);
            le32(o, maks);
            le32(o, w);
            le32(o, h);
            for (int i = 0; i < 4; i++) {
                le32(o, 0);
            }
            fourcc(o, "LIST");
            le32(o, 4 + 8 + 56 + 8 + 40);
            fourcc(o, "strl");
            fourcc(o, "strh");
            le32(o, 56);
            fourcc(o, "vids");
            fourcc(o, "MJPG");
            le32(o, 0);
            le32(o, 0);
            le32(o, 0);
            le32(o, 1);
            le32(o, FPS);
            le32(o, 0);
            le32(o, total);
            le32(o, maks);
            le32(o, -1);
            le32(o, 0);
            le16(o, 0);
            le16(o, 0);
            le16(o, w);
            le16(o, h);
            fourcc(o, "strf");
            le32(o, 40);
            le32(o, 40);
            le32(o, w);
            le32(o, h);
            le16(o, 1);
            le16(o, 24);
            fourcc(o, "MJPG");
            le32(o, w * h * 3);
            le32(o, 0);
            le32(o, 0);
            le32(o, 0);
            le32(o, 0);
            fourcc(o, "LIST");
            long posMoviUkuran = o.getFilePointer();
            le32(o, 0);
            long posMovi = o.getFilePointer();
            fourcc(o, "movi");
            List<long[]> indeks = new ArrayList<>();
            for (int i = 0; i < jpg.size(); i++) {
                byte[] d = jpg.get(i);
                for (int u = 0; u < ulang.get(i); u++) {
                    long pos = o.getFilePointer();
                    fourcc(o, "00dc");
                    le32(o, d.length);
                    o.write(d);
                    if ((d.length & 1) == 1) {
                        o.write(0);
                    }
                    indeks.add(new long[]{pos - posMovi, d.length});
                }
            }
            long akhirMovi = o.getFilePointer();
            fourcc(o, "idx1");
            le32(o, indeks.size() * 16);
            for (long[] x : indeks) {
                fourcc(o, "00dc");
                le32(o, 0x10);
                le32(o, (int) x[0]);
                le32(o, (int) x[1]);
            }
            long akhir = o.getFilePointer();
            o.seek(posMoviUkuran);
            le32(o, (int) (akhirMovi - posMovi));
            o.seek(posRiff);
            le32(o, (int) (akhir - 8));
        }
    }

    static void fourcc(RandomAccessFile o, String s) throws Exception {
        o.write(s.getBytes(StandardCharsets.US_ASCII));
    }

    static void le32(RandomAccessFile o, int v) throws Exception {
        o.write(v & 0xFF);
        o.write((v >> 8) & 0xFF);
        o.write((v >> 16) & 0xFF);
        o.write((v >> 24) & 0xFF);
    }

    static void le16(RandomAccessFile o, int v) throws Exception {
        o.write(v & 0xFF);
        o.write((v >> 8) & 0xFF);
    }

    static String srtWaktu(int detik) {
        return String.format("%02d:%02d:%02d,000", detik / 3600, (detik / 60) % 60, detik % 60);
    }

    static void tulisSrtNaskah() throws Exception {
        int t = 0;
        try (PrintWriter srt = new PrintWriter(new OutputStreamWriter(new FileOutputStream(new File(keluar, "tutorial_jadwal_obat.srt")), StandardCharsets.UTF_8));
             PrintWriter nsk = new PrintWriter(new OutputStreamWriter(new FileOutputStream(new File(keluar, "naskah_tutorial_jadwal_obat.txt")), StandardCharsets.UTF_8))) {
            for (int i = 0; i < adeganTeks.size(); i++) {
                int d = adeganDetik.get(i);
                srt.println(i + 1);
                srt.println(srtWaktu(t) + " --> " + srtWaktu(t + d));
                srt.println(adeganTeks.get(i));
                srt.println();
                nsk.println("[" + srtWaktu(t).substring(3, 8) + "] " + adeganTeks.get(i));
                t += d;
            }
        }
        System.out.println("durasi total " + t + " detik");
    }

    // ---------------- skenario ----------------
    public static void main(String[] a) throws Exception {
        keluar = new File(a[0]);
        keluar.mkdirs();
        String nr = a[1];
        String nipPetugas = a.length > 2 ? a[2] : "";
        W = 1366;
        H = 720;
        Field fk = fld(fungsi.akses.class, "kode");
        if (!nipPetugas.isEmpty()) {
            fk.set(null, nipPetugas);   // anggap perawat ini yang login (petugas pelaksana otomatis)
        }
        LembarJadwalObat[] L = new LembarJadwalObat[1];
        SwingUtilities.invokeAndWait(() -> {
            L[0] = new LembarJadwalObat(null, false);
            L[0].setData(nr, "000000", "PASIEN CONTOH", "ranap", "BANGSAL CONTOH");
        });
        l = L[0];
        edt(() -> {
            l.setSize(W, H);
            l.setLocation(0, 0);
            l.setVisible(true);
            Date26();
        });
        tunggu(1500);

        adeganGambar.add(kartu("Lembar Jadwal Pemberian Obat", "Tutorial singkat untuk perawat", "SIMRS Khanza - RS Parindu"));
        adeganTeks.add("Lembar Jadwal Pemberian Obat - tutorial singkat untuk perawat");
        adeganDetik.add(4);

        adegan("1. Buka lembar", "Buka Jadwal Pemberian Obat dari menu pasien rawat inap. Pilih tanggal dan shift (Pagi, Sore, Malam). "
                + "Shift yang sedang berjalan terpilih otomatis.", 7, komponen((Component) get(l, "tglBeri")));

        // ---- Ambil Resep ----
        nanti(() -> panggil(l, "ambilResep"));
        tunggu(2500);
        JDialog dr = dialogTerbuka();
        adegan("2. Ambil Resep", "Klik Ambil Resep: obat dari resep dokter tampil, belum ada yang dicentang. "
                + "Satu obat: pilih dengan panah atas/bawah lalu tekan Spasi, obat langsung masuk ke lembar.", 8);
        JTable tr = cari(dr.getContentPane(), JTable.class, null);
        edt(() -> {
            for (int i = 0; i < tr.getRowCount(); i++) {
                tr.setValueAt(Boolean.TRUE, i, 0);
            }
            tr.setRowSelectionInterval(0, 0);
        });
        adegan("2. Ambil Resep (beberapa obat)", "Beberapa obat sekaligus: klik baris obatnya sampai tercentang, lalu tekan Enter "
                + "atau tombol Tambahkan ke Lembar.", 7);
        JButton bt = cari(dr.getContentPane(), JButton.class, "Tambahkan ke Lembar");
        nanti(bt::doClick);
        tunggu(2500);
        if (dialogTerbuka() != null) {
            adegan("2. Ambil Resep", "Bila aturan pakai di resep kosong, lembar mengingatkan untuk memilih frekuensi (kali per hari).", 6);
            tutupDialog();
        }
        edt(() -> {
            // obat diketik bebas (tanpa dosis & rute) untuk contoh isian kuning
            Object bb = panggil(l, "barisBaru", "-", "Vitamin C (obat bebas)", "");
            ((List<Object>) daftar()).add(bb);
            ((javax.swing.table.AbstractTableModel) get(l, "model")).fireTableDataChanged();
            panggil(l, "perbaruiInfo");
        });
        adegan("3. Obat masuk ke lembar", "Jml/hr (kali per hari) terisi otomatis dari aturan pakai. Titik di depan nama obat: "
                + "hijau = lengkap, kuning = perlu dilengkapi, merah = high alert belum dobel cek.", 9, sel(0, 4));

        // ---- chip ----
        Container panelCek = (Container) get(l, "panelCek");
        List<?> chip = (List<?>) panggil(l, "teksChip");
        adegan("4. Ringkasan kelengkapan", "Kotak di atas tabel merangkum isian yang belum lengkap (rute, dosis, frekuensi, petugas, dobel cek). "
                + "Klik kotaknya untuk langsung menuju isian tersebut.", 8, komponen(panelCek));
        int rVit = daftar().indexOf(baris("Vitamin C"));
        edt(() -> panggil(l, "lompat", rVit, 2, true));
        tunggu(800);
        adegan("4. Melengkapi isian", "Contoh: klik \"rute perlu dipilih\", daftar rute baku langsung terbuka (Oral, IV, IM, SC, Inhalasi, ...). "
                + "Rute ditulis seragam supaya siap dikirim ke SATUSEHAT.", 8, sel(rVit, 2));
        edt(() -> {
            if (tabel().isEditing()) {
                tabel().getCellEditor().stopCellEditing();
            }
            javax.swing.table.TableModel tm = (javax.swing.table.TableModel) get(l, "model");
            tm.setValueAt("Oral", rVit, 2);
            tm.setValueAt("500 mg", rVit, 1);
            tm.setValueAt("1x", rVit, 4);
            panggil(l, "perbaruiInfo");
        });

        // ---- beri jam ----
        Object para = baris("Paracetamol"), cef = baris("Ceftriaxone"), ome = baris("Omeprazole"), ond = baris("ONDANSETRON"), novo = baris("Novorapid");
        int rPara = daftar().indexOf(para), rCef = daftar().indexOf(cef);
        edt(() -> {
            panggil(l, "aksiSel", rPara, 8, false, null);   // jam 08
            panggil(l, "aksiSel", rCef, 8, false, null);
            panggil(l, "aksiSel", daftar().indexOf(ome), 7, false, null);   // jam 07
            panggil(l, "aksiSel", daftar().indexOf(ond), 8, false, null);
            panggil(l, "aksiSel", daftar().indexOf(novo), 7, false, null);
            panggil(l, "aksiSel", daftar().indexOf(baris("Inviclot")), 7, false, null);
            panggil(l, "aksiSel", daftar().indexOf(baris("Vitamin C")), 9, false, null);   // jam 09
            for (Object o : daftar()) {   // nama staf disamarkan untuk video
                if (!"-".equals(get(o, "nip1"))) {
                    set(o, "nm1", "Ani Contoh");
                }
            }
            String[] nm = (String[]) get(l, "nmPelaksana");
            for (int k = 0; k < nm.length; k++) {
                if (nm[k] != null && !nm[k].isEmpty()) {
                    nm[k] = "Ani Contoh";   // nama petugas disamarkan untuk video
                }
            }
            panggil(l, "perbaruiInfo");
            tabel().repaint();
        });
        adegan("5. Mencatat pemberian obat", "Obat diberikan: klik sel jam yang masih kosong. Jam tercatat (jam berjalan bila shift sedang berlangsung) "
                + "dan nama Anda otomatis menjadi petugas pelaksana jam itu.", 9, sel(rPara, 8), sel(rCef, 8));

        adegan("6. Sisa otomatis", "Sisa = Jml/hr dikurangi pemberian hari itu (semua baris dan shift). Merah = melebihi frekuensi, "
                + "oranye = kemungkinan dosis terlewat. Obat prn (bila perlu) tidak dihitung sisanya.", 8, sel(rPara, 5), sel(rCef, 5));

        // ---- dialog jam ----
        nanti(() -> panggil(l, "dialogJam", para, 1));
        tunggu(2000);
        adegan("7. Ubah jam atau keterangan", "Klik sel jam yang sudah terisi: ubah jam/menit, pilih keterangan, hapus jam, "
                + "atau klik Tidak Diberikan bila obat batal diberikan.", 9);
        tutupDialog();
        edt(() -> {
            panggil(l, "catatTidakDiberi", para, 4, "Pasien menolak");
            panggil(l, "perbaruiInfo");
            tabel().repaint();
        });
        adegan("7. Tidak diberikan", "Obat yang tidak jadi diberikan dicatat dengan alasannya (oranye). Tidak dihitung sebagai pemberian, "
                + "tetapi tetap tercatat untuk akreditasi dan SATUSEHAT.", 8, sel(rPara, 7 + 4));

        // ---- dobel cek ----
        int rNovo = daftar().indexOf(novo);
        int kolDobel = (int) panggil(l, "kolomDobel");
        nanti(() -> panggil(l, "dialogDobelCek", novo));
        tunggu(2000);
        adegan("8. Obat high alert", "Obat high alert (HA, merah) wajib dobel cek. Petugas 1 = Anda; petugas 2 memverifikasi "
                + "dengan ID dan kata sandinya sendiri. Dobel cek hanya untuk obat yang dicentang HA.", 9);
        tutupDialog();
        adegan("8. Obat high alert", "Kolom Dobel Cek merah selama petugas 2 belum memverifikasi.", 6, sel(rNovo, kolDobel), sel(rNovo, 6));

        // ---- petugas pelaksana ----
        JTable kaki = (JTable) get(l, "tabelKaki");
        adegan("9. Petugas pelaksana", "Baris Petugas Pelaksana selalu terlihat di bawah tabel. Jam yang ada obatnya wajib ada petugasnya "
                + "(\"isi\" oranye bila belum). Jam tanpa obat tidak boleh diisi petugas.", 8, komponen(kaki));

        // ---- simpan ----
        nanti(() -> panggil(l, "simpanSemua"));
        tunggu(2000);
        adegan("10. Simpan Semua", "Klik Simpan Semua. Bila ada yang belum lengkap (dobel cek, rute, dosis, petugas) muncul pengingat. "
                + "Ya = tetap simpan, Tidak = kembali melengkapi.", 9);
        tutupDialog();
        tunggu(800);
        tutupDialog();

        // ---- copy CPPT ----
        nanti(() -> panggil(l, "copyKeCppt"));
        tunggu(2000);
        adegan("11. Copy ke CPPT", "Copy ke CPPT menyalin catatan pemberian (jam, petugas, tidak diberikan). Buka CPPT, "
                + "klik kolom tujuan, lalu tekan Ctrl+V.", 9);
        tutupDialog();

        adegan("12. Cetak dan Mode Lengkap", "Cetak memakai laporan pemberian obat yang lama. Mode Lengkap membuka form lama bila diperlukan. "
                + "Keduanya memakai data yang sama.", 8, komponen((Component) get(l, "btnCetak")), komponen((Component) get(l, "btnLengkap")));

        adeganGambar.add(kartu("Selesai", "Klik jam = obat diberikan.  Kuning = lengkapi.  Merah = wajib.", "Pertanyaan: hubungi tim IT RS"));
        adeganTeks.add("Selesai - klik jam = obat diberikan, kuning = lengkapi, merah = wajib");
        adeganDetik.add(5);

        edt(() -> {
            // tidak ada yang disimpan: tandai bersih lalu tutup
            for (Object o : daftar()) {
                set(o, "berubah", false);
            }
            set(l, "pelaksanaBerubah", false);
            l.dispose();
        });
        File avi = new File(keluar, "tutorial_jadwal_obat.avi");
        tulisAvi(avi);
        tulisSrtNaskah();
        System.out.println("video " + avi + " " + (avi.length() / 1024) + " KB, " + adeganGambar.size() + " adegan");
        System.exit(0);
    }

    static void Date26() throws Exception {
        java.util.Date tgl = new SimpleDateFormat("yyyy-MM-dd").parse("2026-11-26");
        set(l, "tglAktif", tgl);
        set(l, "shiftAktif", "Pagi");
        set(l, "sedangMemuat", true);
        ((widget.Tanggal) get(l, "tglBeri")).setDate(tgl);
        set(l, "sedangMemuat", false);
        panggil(l, "pilihTombolShift", "Pagi");
        panggil(l, "muat");
    }
}
