package rekammedis;

import fungsi.koneksiDB;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Uji LembarJadwalObat ke DB lokal (dev). Semua data uji dihapus di akhir. */
public class UjiLembarJadwalObat {

    static int lulus = 0, gagal = 0;
    static final List<String> pesanDialog = new ArrayList<>();

    static void cek(String nama, boolean ok, Object info) {
        System.out.println((ok ? "LULUS " : "GAGAL ") + nama + (info == null ? "" : "  -> " + info));
        if (ok) lulus++; else gagal++;
    }

    public static void main(String[] a) throws Exception {
        // klik otomatis semua JOptionPane: pilih YES/OK
        javax.swing.Timer t = new javax.swing.Timer(150, e -> {
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && w.isShowing()) {
                    JOptionPane p = cariPane(((JDialog) w).getContentPane());
                    if (p != null) {
                        pesanDialog.add(String.valueOf(p.getMessage()).replace('\n', ' '));
                        p.setValue(p.getOptionType() == JOptionPane.DEFAULT_OPTION ? JOptionPane.OK_OPTION : JOptionPane.YES_OPTION);
                        w.dispose();
                    }
                }
            }
        });
        t.start();

        // ---- fungsi statis ----
        cek("tebakJenis inj", "INJEKSI".equals(LembarJadwalObat.tebakJenis("CEFTRIAXONE 1 GR INJ", "VIAL")), null);
        cek("tebakJenis tab", "ORAL".equals(LembarJadwalObat.tebakJenis("PARACETAMOL 500 MG", "TAB")), null);
        cek("tebakJenis salep", "OLES".equals(LembarJadwalObat.tebakJenis("GENTAMICIN SALEP 5 G", "TUBE")), null);
        cek("tebakJenis nebul", "HIRUP".equals(LembarJadwalObat.tebakJenis("VENTOLIN NEBULES", "AMP")), LembarJadwalObat.tebakJenis("VENTOLIN NEBULES", "AMP"));
        cek("highAlert KCl", LembarJadwalObat.isHighAlert("KCL 7,46% 25 ML"), null);
        cek("highAlert insulin", LembarJadwalObat.isHighAlert("Novorapid Flexpen"), null);
        cek("namaPendek", "Anjasmara".equals(LembarJadwalObat.namaPendek("ANJASMARA, S.Kep")) && "Merry".equals(LembarJadwalObat.namaPendek("dr. Merry Beatrix")), LembarJadwalObat.namaPendek("dr. Merry Beatrix"));
        cek("bukan highAlert", !LembarJadwalObat.isHighAlert("Paracetamol 500 mg"), null);
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
        cek("jam Pagi", LembarJadwalObat.hitungJamShift("Pagi", f.parse("2026-11-24")).toString().equals("[07, 08, 09, 10, 11, 12, 13]"), null);
        cek("jam Sore Jumat", LembarJadwalObat.hitungJamShift("Sore", f.parse("2026-11-27")).size() == 10, null);
        cek("jam Malam", LembarJadwalObat.hitungJamShift("Malam", f.parse("2026-11-24")).get(3).equals("00"), null);

        Connection k = koneksiDB.condb();
        String norawat, norm, nm, unit = "UJI LEMBAR";
        try (ResultSet rs = k.createStatement().executeQuery(
                "select rp.no_rawat, rp.no_rkm_medis, p.nm_pasien from reg_periksa rp inner join pasien p on p.no_rkm_medis=rp.no_rkm_medis order by rp.no_rawat desc limit 1")) {
            rs.next();
            norawat = rs.getString(1); norm = rs.getString(2); nm = rs.getString(3);
        }
        String nipPetugas = cari(k, "select nip from petugas where nip<>'-' limit 1");
        String nikPegawai1 = cari(k, "select nik from pegawai where nik<>'-' and nik in (select nip from petugas) limit 1");
        String nikPegawai2 = cari(k, "select nik from pegawai where nik<>'-' and nik<>'" + nikPegawai1 + "' limit 1");
        String tglUji = "2026-11-23";  // senin
        System.out.println("no_rawat uji=" + norawat + " petugas=" + nipPetugas + " pg1=" + nikPegawai1 + " pg2=" + nikPegawai2);
        bersihkan(k, norawat, tglUji, unit);
        int awalLain = hitung(k, "select count(*) from pemberian_obat where no_rawat='" + norawat + "'");

        final LembarJadwalObat[] L = new LembarJadwalObat[1];
        SwingUtilities.invokeAndWait(() -> {
            L[0] = new LembarJadwalObat(null, false);
            L[0].setData(norawat, norm, nm, "ranap", unit);
        });
        LembarJadwalObat l = L[0];
        jalan(() -> set(l, "tglAktif", tgl(tglUji)));
        jalan(() -> set(l, "shiftAktif", "Pagi"));
        jalan(() -> panggil(l, "muat"));
        final List<Object> daftarL = (List<Object>) get(l, "daftar"); List<?> daftar = daftarL;
        cek("lembar awal kosong", daftar.isEmpty(), daftar.size());

        // ---- tambah 3 obat ----
        jalan(() -> {
            Object b1 = baris(l, "-", "Paracetamol 500 mg", "ORAL");
            setF(b1, "dosis", "3 x 500 mg"); setF(b1, "rute", "Oral"); setF(b1, "jml", "3");
            Object b2 = baris(l, "-", "Ceftriaxone 1 g inj", "INJEKSI");
            setF(b2, "dosis", "1 g / 12 jam"); setF(b2, "rute", "IV");
            Object b3 = baris(l, "-", "KCl 7,46% 25 ml it's", "INJEKSI");   // apostrof sengaja
            setF(b3, "ha", true);
            daftarL.add(b1); daftarL.add(b2); daftarL.add(b3);
            ((javax.swing.table.AbstractTableModel) get(l, "model")).fireTableDataChanged();
            // klik sel jam: b1 jam 07 (kolom 7), b2 jam 08 (kolom 8), b3 jam 10 (kolom 10)
            aksi(l, 0, 7); aksi(l, 1, 8); aksi(l, 2, 10);
            ((String[]) getF(b2, "ket"))[1] = "skin test (-)";
            setF(b3, "nip1", nikPegawai1); setF(b3, "nm1", "uji1");
            setF(b3, "nip2", nikPegawai2); setF(b3, "nm2", "uji2");
            ((String[]) get(l, "nipPelaksana"))[0] = nipPetugas;
            set(l, "pelaksanaBerubah", true);
        });
        // sumbat detik sekarang dan 1 detik sebelumnya dengan baris palsu supaya alokasi waktu harus melompat
        String now = cari(k, "select now()");
        String now1 = cari(k, "select now() - interval 1 second");
        k.createStatement().executeUpdate("insert ignore into pemberian_obat (no_rawat,waktu_simpan,nama_obat,tgl_pemberian,sift,nip_petugas1,nip_petugas2,kode_brng) values ('"
                + norawat + "','" + now + "','SUMBAT UJI','" + tglUji + "','-','-','-','-'),('" + norawat + "','" + now1 + "','SUMBAT UJI','" + tglUji + "','-','-','-','-')");

        boolean[] hasil = new boolean[1];
        jalan(() -> hasil[0] = (Boolean) panggil(l, "simpanSemua"));
        cek("simpan semua berhasil", hasil[0], pesanDialog);
        int n = hitung(k, "select count(*) from pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='" + tglUji + "' and sift='Pagi'");
        cek("3 baris tersimpan", n == 3, n);
        cek("tidak menimpa sumbat", hitung(k, "select count(*) from pemberian_obat where nama_obat='SUMBAT UJI' and no_rawat='" + norawat + "'") == 2, null);
        cek("slot benar paracetamol", "ya|07:00:00|tidak".equals(cari(k, "select concat(cek_jam1,'|',jadwal_pemberian,'|',cek_jam2) from pemberian_obat where no_rawat='" + norawat + "' and nama_obat='Paracetamol 500 mg' and tgl_pemberian='" + tglUji + "'")), null);
        cek("slot 2 + ket ceftriaxone", "ya|08:00:00|skin test (-)".equals(cari(k, "select concat(cek_jam2,'|',jadwal_pemberian2,'|',ket2) from pemberian_obat where no_rawat='" + norawat + "' and nama_obat='Ceftriaxone 1 g inj' and tgl_pemberian='" + tglUji + "'")), null);
        cek("apostrof + dobel cek KCl", ("ya|10:00:00|ya|" + nikPegawai1 + "|" + nikPegawai2).equals(cari(k, "select concat(cek_jam4,'|',jadwal_pemberian4,'|',cek_dobel,'|',nip_petugas1,'|',nip_petugas2) from pemberian_obat where no_rawat='" + norawat + "' and nama_obat like 'KCl%it''s' and tgl_pemberian='" + tglUji + "'")), null);
        cek("status/unit/sift", "Ranap|UJI LEMBAR|Pagi".equals(cari(k, "select concat(status,'|',nm_unit,'|',sift) from pemberian_obat where no_rawat='" + norawat + "' and nama_obat='Paracetamol 500 mg' and tgl_pemberian='" + tglUji + "'")), null);
        cek("waktu_simpan unik & urut", hitung(k, "select count(distinct waktu_simpan) from pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='" + tglUji + "' and sift='Pagi'") == 3
                && "Paracetamol 500 mg".equals(cari(k, "select nama_obat from pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='" + tglUji + "' and sift='Pagi' order by waktu_simpan limit 1")), null);
        cek("pelaksana tersimpan", (nipPetugas + "|-").equals(cari(k, "select concat(nip_petugas_jam1,'|',nip_petugas_jam2) from pelaksana_pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='" + tglUji + "' and sift='Pagi' and nm_unit='" + unit + "'")), null);
        // query laporan lama (rptCatatanBeriObat) tetap membaca
        cek("terbaca query laporan", hitung(k, "select count(*) from pemberian_obat po inner join reg_periksa rp on rp.no_rawat=po.no_rawat where po.no_rawat='" + norawat + "' and po.tgl_pemberian='" + tglUji + "' and po.cek_jam1 in ('ya','tidak')") == 3, null);

        // ---- muat ulang & ubah ----
        daftar = (List<?>) get(l, "daftar");
        cek("muat ulang 3 obat", daftar.size() == 3, daftar.size());
        cek("muat ulang jam", "07:00:00".equals(((String[]) getF(daftar.get(0), "jam"))[0]), null);
        cek("muat ulang ha KCl", (Boolean) getF(daftar.get(2), "ha"), null);
        jalan(() -> aksi(l, 0, 9));   // paracetamol: tambah 09 (sel kosong = beri jam)
        jalan(() -> aksi(l, 0, 7));   // klik sel berisi 07 -> dialog ubah (otomatis ditutup), jam TIDAK hilang
        cek("klik sel berisi tidak menghapus jam", "07:00:00".equals(((String[]) getF(daftar.get(0), "jam"))[0]), null);
        final Object para = daftar.get(0);
        jalan(() -> panggil(l, "hapusJam", para, 0));   // tombol Hapus Jam / tombol Del
        jalan(() -> hasil[0] = (Boolean) panggil(l, "simpanSemua"));
        cek("ubah tersimpan", hasil[0] && "tidak|ya|09:00:00".equals(cari(k, "select concat(cek_jam1,'|',cek_jam3,'|',jadwal_pemberian3) from pemberian_obat where no_rawat='" + norawat + "' and nama_obat='Paracetamol 500 mg' and tgl_pemberian='" + tglUji + "'")), null);
        cek("tetap 3 baris", hitung(k, "select count(*) from pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='" + tglUji + "' and sift='Pagi'") == 3, null);
        cek("pelaksana tetap 1 baris", hitung(k, "select count(*) from pelaksana_pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='" + tglUji + "'") == 1, null);

        // ---- salin ke hari berikut (Sore? tidak: shift sama, tanggal +1) ----
        jalan(() -> set(l, "tglAktif", tgl("2026-11-24")));
        jalan(() -> panggil(l, "muat"));
        cek("tgl lain kosong", ((List<?>) get(l, "daftar")).size() == hitung(k, "select count(*) from pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='2026-11-24' and sift='Pagi'"), null);

        // ---- screenshot ----
        jalan(() -> { set(l, "tglAktif", tgl(tglUji)); set(l, "sedangMemuat", true); ((widget.Tanggal) get(l, "tglBeri")).setDate(tgl(tglUji)); set(l, "sedangMemuat", false); });
        jalan(() -> panggil(l, "muat"));
        SwingUtilities.invokeAndWait(() -> { l.setSize(1500, 420); l.setLocation(20, 20); l.setVisible(true); });
        Thread.sleep(1200);
        SwingUtilities.invokeAndWait(() -> {
            try {
                BufferedImage img = new BufferedImage(l.getWidth(), l.getHeight(), BufferedImage.TYPE_INT_RGB);
                l.getRootPane().paint(img.getGraphics());
                ImageIO.write(img, "png", new File(System.getProperty("uji.png", "lembar.png")));
            } catch (Exception e) { e.printStackTrace(); }
        });

        // ---- hapus satu obat ----
        jalan(() -> panggil(l, "hapusObat", 1));
        cek("hapus obat", hitung(k, "select count(*) from pemberian_obat where no_rawat='" + norawat + "' and tgl_pemberian='" + tglUji + "' and sift='Pagi'") == 2, null);

        bersihkan(k, norawat, tglUji, unit);
        k.createStatement().executeUpdate("delete from pemberian_obat where nama_obat='SUMBAT UJI' and no_rawat='" + norawat + "'");
        cek("bersih, data lain utuh", hitung(k, "select count(*) from pemberian_obat where no_rawat='" + norawat + "'") == awalLain, null);
        System.out.println("Pesan dialog: " + pesanDialog);
        System.out.println("TOTAL lulus=" + lulus + " gagal=" + gagal);
        System.exit(gagal == 0 ? 0 : 1);
    }

    // ---------------- util ----------------
    interface Kerja { void run() throws Exception; }

    static void jalan(Kerja r) throws Exception {
        Exception[] ex = new Exception[1];
        SwingUtilities.invokeAndWait(() -> { try { r.run(); } catch (Exception e) { ex[0] = e; } });
        if (ex[0] != null) throw ex[0];
        Thread.sleep(50);
    }

    static JOptionPane cariPane(java.awt.Container c) {
        for (java.awt.Component x : c.getComponents()) {
            if (x instanceof JOptionPane) return (JOptionPane) x;
            if (x instanceof java.awt.Container) { JOptionPane p = cariPane((java.awt.Container) x); if (p != null) return p; }
        }
        return null;
    }

    static void bersihkan(Connection k, String nr, String tgl, String unit) throws Exception {
        k.createStatement().executeUpdate("delete from pemberian_obat where no_rawat='" + nr + "' and nm_unit='" + unit + "'");
        k.createStatement().executeUpdate("delete from pelaksana_pemberian_obat where no_rawat='" + nr + "' and nm_unit='" + unit + "'");
    }

    static String cari(Connection k, String sql) throws Exception {
        try (ResultSet rs = k.createStatement().executeQuery(sql)) { return rs.next() ? rs.getString(1) : ""; }
    }

    static int hitung(Connection k, String sql) throws Exception { return Integer.parseInt(cari(k, sql)); }

    static Date tgl(String s) throws Exception { return new SimpleDateFormat("yyyy-MM-dd").parse(s); }

    static Field fld(Class<?> c, String n) throws Exception { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; }
    static Object get(Object o, String n) throws Exception { return fld(o.getClass(), n).get(o); }
    static void set(Object o, String n, Object v) throws Exception { fld(o.getClass(), n).set(o, v); }
    static Object getF(Object o, String n) throws Exception { return fld(o.getClass(), n).get(o); }
    static void setF(Object o, String n, Object v) throws Exception { fld(o.getClass(), n).set(o, v); }

    static Object panggil(Object o, String n, Object... arg) throws Exception {
        for (Method m : o.getClass().getDeclaredMethods()) {
            if (m.getName().equals(n) && m.getParameterCount() == arg.length) { m.setAccessible(true); return m.invoke(o, arg); }
        }
        throw new NoSuchMethodException(n);
    }

    static void aksi(Object l, int r, int c) throws Exception {
        Method m = l.getClass().getDeclaredMethod("aksiSel", int.class, int.class, boolean.class, java.awt.event.MouseEvent.class);
        m.setAccessible(true);
        m.invoke(l, r, c, false, null);
    }

    static Object baris(Object l, String kode, String nama, String jenis) throws Exception {
        Method m = l.getClass().getDeclaredMethod("barisBaru", String.class, String.class, String.class);
        m.setAccessible(true);
        Object b = m.invoke(l, kode, nama, "");
        setF(b, "jenis", jenis);
        return b;
    }
}
