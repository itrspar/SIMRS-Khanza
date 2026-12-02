package rekammedis;

import fungsi.koneksiDB;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Uji skenario & waktu LembarJadwalObat ke DB lokal (dev), di bawah TemaKhanza. Data uji dihapus di akhir. */
public class UjiLembarSkenario {

    static int lulus = 0, gagal = 0;
    static final List<String> pesanDialog = new ArrayList<>();
    static final String UNIT = "UJI LEMBAR";
    static final String UNIT_IGD = "UJI IGD";            // S17: unit lain (seperti IGD)
    static final String UNIT_BED = "K.1 UJI LEMBAR";     // S17: pindah bed, bangsal sama dengan UNIT
    static final String SEMUA_UNIT = "('" + UNIT + "','" + UNIT_IGD + "','" + UNIT_BED + "')";
    static final SimpleDateFormat F = new SimpleDateFormat("yyyy-MM-dd");
    static final SimpleDateFormat FW = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    static String dir;
    static Connection k;
    static String nr;
    static String nikUji = "";
    static final String PW_UJI = "UjiLembar#2026";   // password akun uji sementara (DB lokal), dihapus di akhir
    static final String OBAT_VERIF = "Heparin UjiVerif 5000 iu";

    static void cek(String nama, boolean ok, Object info) {
        System.out.println((ok ? "  LULUS " : "  GAGAL ") + nama + (info == null ? "" : "  -> " + info));
        if (ok) lulus++; else gagal++;
    }

    static void judul(String s) { System.out.println("\n== " + s); }

    public static void main(String[] a) throws Exception {
        dir = a.length > 0 ? a[0] : ".";
        widget.TemaKhanza.pasang();   // seperti SIMRSKhanza.main
        javax.swing.Timer t = new javax.swing.Timer(120, e -> {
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

        // ================= S1: shift & tanggal bawaan menurut jam =================
        judul("S1 shift & tanggal bawaan menurut jam komputer");
        String[][] kasus = {
            {"2026-11-24 07:05", "Pagi", "2026-11-24"}, {"2026-11-24 07:00", "Pagi", "2026-11-24"},
            {"2026-11-24 13:59", "Pagi", "2026-11-24"}, {"2026-11-24 14:00", "Sore", "2026-11-24"},
            {"2026-11-24 20:59", "Sore", "2026-11-24"}, {"2026-11-24 21:00", "Malam", "2026-11-24"},
            {"2026-11-24 23:59", "Malam", "2026-11-24"}, {"2026-11-25 00:00", "Malam", "2026-11-24"},
            {"2026-11-25 02:30", "Malam", "2026-11-24"}, {"2026-11-25 06:59", "Malam", "2026-11-24"},
            {"2026-12-01 03:00", "Malam", "2026-11-30"}, {"2027-01-01 01:00", "Malam", "2026-12-31"},
            {"2026-11-27 11:30", "Pagi", "2026-11-27"}};
        for (String[] c : kasus) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(FW.parse(c[0]));
            Object[] d = LembarJadwalObat.shiftDefault(cal);
            boolean ok = c[1].equals(d[0]) && c[2].equals(F.format((Date) d[1]));
            cek("jam " + c[0].substring(11) + " (" + c[0].substring(0, 10) + ") -> " + c[1] + " " + c[2], ok, d[0] + " " + F.format((Date) d[1]));
        }

        k = koneksiDB.condb();
        nr = cari("select rp.no_rawat from reg_periksa rp order by rp.no_rawat desc limit 1");
        String norm = cari("select no_rkm_medis from reg_periksa where no_rawat='" + nr + "'");
        String nm = cari("select nm_pasien from pasien where no_rkm_medis='" + norm + "'");
        String nipPetugas = cari("select nip from petugas where nip<>'-' limit 1");
        String pg1 = cari("select nik from pegawai where nik<>'-' limit 1");
        String pg2 = cari("select nik from pegawai where nik<>'-' and nik<>'" + pg1 + "' limit 1");
        bersihkan();
        int awalLain = hitung("select count(*) from pemberian_obat where no_rawat='" + nr + "'");
        System.out.println("\nno_rawat uji=" + nr + ", pegawai '-' ada=" + hitung("select count(*) from pegawai where nik='-'")
                + ", petugas '-' ada=" + hitung("select count(*) from petugas where nip='-'"));

        final LembarJadwalObat[] L = new LembarJadwalObat[1];
        SwingUtilities.invokeAndWait(() -> {
            L[0] = new LembarJadwalObat(null, false);
            L[0].setData(nr, norm, nm, "ranap", UNIT);
        });
        LembarJadwalObat l = L[0];

        // ================= S2: aturan jam (Pagi, Senin 23 Nov) =================
        judul("S2 aturan jam: menit bebas, pindah kolom, jam di luar shift");
        buka(l, "2026-11-23", "Pagi");
        cek("Pagi punya 7 kolom jam", (int) get(l, "jumlahKolomJam") == 7, get(l, "jumlahKolomJam"));
        Object b = tambah(l, "-", "Amoxicillin 500 mg tab");
        cek("07:05 di kolom 07", aturJam(l, b, 0, "07", "05", "sesudah makan") == null && "07:05:00".equals(jam(b, 0)), jam(b, 0));
        cek("08:30 diisi dari kolom 09 -> pindah ke kolom 08", aturJam(l, b, 2, "08", "30", "") == null && "08:30:00".equals(jam(b, 1)) && jam(b, 2) == null, jam(b, 1));
        cek("13:59 (batas akhir Pagi) -> kolom 13", aturJam(l, b, 6, "13", "59", "") == null && "13:59:00".equals(jam(b, 6)), jam(b, 6));
        String gl = aturJam(l, b, 3, "15", "20", "");
        cek("15:20 di shift Pagi DITOLAK", gl != null && jam(b, 3) == null, gl == null ? null : gl.replace('\n', ' '));
        gl = aturJam(l, b, 0, "08", "10", "");
        cek("08:10 ke kolom 08 yang sudah terisi DITOLAK", gl != null && "07:05:00".equals(jam(b, 0)) && "08:30:00".equals(jam(b, 1)), gl);
        gl = aturJam(l, b, 0, "06", "59", "");
        cek("06:59 di shift Pagi DITOLAK (milik Malam)", gl != null, null);

        // ================= S3: simpan Pagi & cek DB / query laporan =================
        judul("S3 simpan Pagi 23 Nov: 07:05, 08:30, 13:59 + obat lain");
        Object b2 = tambah(l, "-", "Ceftriaxone 1 g inj");
        aksi(l, 1, 7 + 1);      // klik kolom 08 -> 08:00
        Object b3 = tambah(l, "-", "Insulin Novorapid 6 unit");   // high alert, dobel cek lengkap
        aksi(l, 2, 7 + 4);      // 11:00
        setF(b3, "nip1", pg1); setF(b3, "nm1", "uji1"); setF(b3, "nip2", pg2); setF(b3, "nm2", "uji2");
        Object b4 = tambah(l, "-", "X".repeat(300));    // teks bebas kepanjangan
        setF(b4, "jml", "123456789012345");
        aksi(l, 3, 7 + 6);      // 13:00
        ((String[]) get(l, "nipPelaksana"))[0] = nipPetugas;
        ((String[]) get(l, "nmPelaksana"))[0] = "uji";
        set(l, "pelaksanaBerubah", true);
        cek("simpan Pagi berhasil", simpan(l), ulangPesan());
        cek("4 baris Pagi", hitung("select count(*) from pemberian_obat where no_rawat='" + nr + "' and tgl_pemberian='2026-11-23' and sift='Pagi'") == 4, null);
        cek("07:05 tersimpan di slot 1 + keterangan", "ya|07:05:00|sesudah makan".equals(cari(q("concat(cek_jam1,'|',jadwal_pemberian,'|',ket1)", "Amoxicillin%", "2026-11-23"))), null);
        cek("08:30 slot 2, 13:59 slot 7", "08:30:00|13:59:00|tidak".equals(cari(q("concat(jadwal_pemberian2,'|',jadwal_pemberian7,'|',cek_jam3)", "Amoxicillin%", "2026-11-23"))), null);
        cek("query laporan menampilkan 07:05", cari("select if(po.cek_jam1='ya',concat(time_format(po.jadwal_pemberian,'%H:%i'),if(po.ket1<>'',concat('\\n',po.ket1),'')),'') "
                + "from pemberian_obat po where no_rawat='" + nr + "' and nama_obat like 'Amoxicillin%' and tgl_pemberian='2026-11-23'").startsWith("07:05"), null);
        cek("teks bebas dipotong 255, jml 10, kode '-'", "255|1234567890|-".equals(cari(q("concat(length(nama_obat),'|',jlh_obat,'|',kode_brng)", "XXXX%", "2026-11-23"))), null);
        cek("insulin dobel cek ya", ("ya|" + pg1 + "|" + pg2).equals(cari(q("concat(cek_dobel,'|',nip_petugas1,'|',nip_petugas2)", "Insulin%", "2026-11-23"))), null);
        cek("pelaksana Pagi jam1", nipPetugas.equals(cari("select nip_petugas_jam1 from pelaksana_pemberian_obat where no_rawat='" + nr + "' and tgl_pemberian='2026-11-23' and sift='Pagi'")), null);
        foto(l, "lembar_jadwal_obat_pagi.png");

        // ================= S4: Malam lewat tengah malam =================
        judul("S4 shift Malam 23 Nov: 21:00, 00:30, 06:45");
        buka(l, "2026-11-23", "Malam");
        cek("Malam punya 10 kolom jam", (int) get(l, "jumlahKolomJam") == 10, null);
        String[] jb = new String[4];
        jalan(() -> {
            Method mj = l.getClass().getDeclaredMethod("jamSekarangUntukKolom", int.class, Calendar.class);
            mj.setAccessible(true);
            jb[0] = (String) mj.invoke(l, 3, waktu("2026-11-24 00:12:34"));   // kolom 00 lembar Malam 23 Nov = dini hari 24 Nov
            jb[1] = (String) mj.invoke(l, 3, waktu("2026-11-23 00:12:34"));   // tanggal salah
            jb[2] = (String) mj.invoke(l, 0, waktu("2026-11-23 21:40:05"));   // kolom 21
            jb[3] = (String) mj.invoke(l, 1, waktu("2026-11-23 21:40:05"));   // kolom 22 bukan jam sekarang
        });
        cek("jam berjalan: Malam kolom 00 = dini hari tanggal berikutnya", "00:12:34".equals(jb[0]) && jb[1] == null, jb[0] + " / " + jb[1]);
        cek("jam berjalan: kolom 21 pukul 21:40:05 -> jam sebenarnya, kolom lain bulat", "21:40:05".equals(jb[2]) && jb[3] == null, jb[2]);
        Object md = tambah(l, "-", "Uji Detik 1 mg");
        cek("aturJam dengan detik (pola Jam:Menit:Detik)", panggil(l, "aturJam", md, 1, "22", "15", "30", "") == null && "22:15:30".equals(jam(md, 1)), jam(md, 1));
        hapusBarisTerakhir(l);
        Object m1 = tambah(l, "-", "Paracetamol 500 mg tab");
        aksi(l, 0, 7);                                   // 21:00
        cek("00:30 dari kolom 21 -> pindah ke kolom 00", aturJam(l, m1, 1, "00", "30", "") == null && "00:30:00".equals(jam(m1, 3)), jam(m1, 3));
        cek("06:45 -> kolom 06 (slot 10)", aturJam(l, m1, 9, "06", "45", "") == null && "06:45:00".equals(jam(m1, 9)), null);
        cek("14:00 di Malam DITOLAK", aturJam(l, m1, 5, "14", "00", "") != null, null);
        ((String[]) get(l, "nipPelaksana"))[3] = nipPetugas;
        ((String[]) get(l, "nmPelaksana"))[3] = "uji";
        set(l, "pelaksanaBerubah", true);
        cek("simpan Malam berhasil", simpan(l), ulangPesan());
        cek("Malam: slot1 21:00, slot4 00:30, slot10 06:45 di tgl 23", "21:00:00|00:30:00|06:45:00|Malam".equals(cari(q("concat(jadwal_pemberian,'|',jadwal_pemberian4,'|',jadwal_pemberian10,'|',sift)", "Paracetamol%", "2026-11-23"))), null);
        cek("pelaksana Malam jam4", nipPetugas.equals(cari("select nip_petugas_jam4 from pelaksana_pemberian_obat where no_rawat='" + nr + "' and tgl_pemberian='2026-11-23' and sift='Malam'")), null);
        cek("Pagi tgl sama tidak terganggu", hitung("select count(*) from pemberian_obat where no_rawat='" + nr + "' and tgl_pemberian='2026-11-23' and sift='Pagi'") == 4, null);
        foto(l, "lembar_jadwal_obat_malam.png");

        // ================= S5: Sore hari Jumat (11-20) =================
        judul("S5 shift Sore Jumat 27 Nov (jam 11-20)");
        buka(l, "2026-11-27", "Sore");
        cek("Sore Jumat punya 10 kolom", (int) get(l, "jumlahKolomJam") == 10, null);
        Object s1 = tambah(l, "-", "Ranitidine 50 mg inj");
        cek("11:15 -> kolom 11 (slot 1)", aturJam(l, s1, 0, "11", "15", "") == null && "11:15:00".equals(jam(s1, 0)), null);
        aksi(l, 0, 7 + 9);                               // 20:00
        cek("simpan Sore Jumat", simpan(l), ulangPesan());
        cek("Sore Jumat slot1 11:15, slot10 20:00", "11:15:00|20:00:00".equals(cari(q("concat(jadwal_pemberian,'|',jadwal_pemberian10)", "Ranitidine%", "2026-11-27"))), null);
        buka(l, "2026-11-23", "Sore");
        Object s2 = tambah(l, "-", "Ranitidine 50 mg inj");
        cek("Sore Senin: 11:15 DITOLAK", aturJam(l, s2, 0, "11", "15", "") != null, null);
        hapusBarisTerakhir(l);

        // ================= S6: pindah shift dengan perubahan belum disimpan =================
        judul("S6 pindah shift saat ada perubahan belum disimpan (jawab Ya = simpan dulu)");
        buka(l, "2026-11-23", "Pagi");
        aksi(l, 1, 7 + 5);                               // Ceftriaxone + 12:00
        pesanDialog.clear();
        jalan(() -> panggil(l, "gantiShift", "Sore"));
        cek("ditanya simpan & tersimpan", pesanDialog.toString().contains("belum disimpan") && "ya|12:00:00".equals(cari(q("concat(cek_jam6,'|',jadwal_pemberian6)", "Ceftriaxone%", "2026-11-23"))), ulangPesan());
        cek("sekarang di Sore", "Sore".equals(get(l, "shiftAktif")), null);

        // ================= S7: salin dari kemarin =================
        judul("S7 salin Pagi 23 Nov -> Pagi 24 Nov");
        buka(l, "2026-11-24", "Pagi");
        int[] h = (int[]) panggil(l, "salinDari", F.parse("2026-11-23"), false);
        cek("4 obat disalin", h[0] == 4 && h[1] == 0, h[0] + "/" + h[1]);
        h = (int[]) panggil(l, "salinDari", F.parse("2026-11-23"), false);
        cek("salin ulang: semua dilewati (sudah ada)", h[0] == 0 && h[1] == 4, h[0] + "/" + h[1]);
        cek("simpan hasil salin", simpan(l), ulangPesan());
        cek("24 Nov: 4 baris, jam ikut, dobel cek dikosongkan", "4|07:05:00|-".equals(cari("select concat(count(*),'|',max(if(nama_obat like 'Amox%',jadwal_pemberian,'')),'|',max(if(nama_obat like 'Insulin%',nip_petugas1,''))) from pemberian_obat where no_rawat='" + nr + "' and tgl_pemberian='2026-11-24' and sift='Pagi'")), null);

        // ================= S8: ambil resep =================
        judul("S8 ambil resep");
        String nrResep = cari("select ro.no_rawat from resep_obat ro inner join resep_dokter rd on rd.no_resep=ro.no_resep group by ro.no_rawat, ro.tgl_peresepan order by ro.tgl_peresepan desc limit 1");
        if (nrResep.isEmpty()) {
            System.out.println("  (lewati: DB lokal tidak punya resep_dokter)");
        } else {
            String tglR = cari("select max(tgl_peresepan) from resep_obat ro inner join resep_dokter rd on rd.no_resep=ro.no_resep where ro.no_rawat='" + nrResep + "'");
            String stR = cari("select status from resep_obat where no_rawat='" + nrResep + "' and tgl_peresepan='" + tglR + "' limit 1");
            int jmlObat = hitung("select count(distinct rd.kode_brng) from resep_obat ro inner join resep_dokter rd on rd.no_resep=ro.no_resep where ro.no_rawat='" + nrResep + "' and ro.tgl_peresepan='" + tglR + "' and ro.status='" + stR + "'");
            LembarJadwalObat[] L2 = new LembarJadwalObat[1];
            SwingUtilities.invokeAndWait(() -> { L2[0] = new LembarJadwalObat(null, false); L2[0].setData(nrResep, "", "", stR, UNIT); });
            buka(L2[0], tglR, "Pagi");
            List<Object[]> r = (List<Object[]>) panggil(L2[0], "bacaResep", F.parse(tglR), false, "ranap".equals(stR));
            cek("resep " + nrResep + " tgl " + tglR + " terbaca " + r.size() + " obat", r.size() == jmlObat && !r.isEmpty(), jmlObat);
            cek("ambil resep: semua awalnya TIDAK dicentang (user memilih)", r.stream().noneMatch(o -> Boolean.TRUE.equals(o[0])), null);
            cek("tanpa pilihan: tidak ada yang ditambahkan", (int) panggil(L2[0], "tambahDariResep", r) == 0, null);
            r.forEach(o -> o[0] = Boolean.TRUE);   // user mencentang semua
            int sebelum = ((List<?>) get(L2[0], "daftar")).size();   // lembar bisa sudah berisi data uji manual
            int n = (int) panggil(L2[0], "tambahDariResep", r);
            List<?> d2 = (List<?>) get(L2[0], "daftar");
            Object x = d2.get(sebelum);
            cek("ditambahkan " + n + " obat, dosis=aturan pakai, Jml=frekuensi dari aturan pakai", n == r.size() && getF(x, "dosis").equals(r.get(0)[2]) && java.util.Objects.equals(nzs(LembarJadwalObat.frekuensiDari((String) r.get(0)[2])), getF(x, "jml")),
                    getF(x, "nama") + " / " + getF(x, "dosis") + " / " + getF(x, "jenis") + " / " + getF(x, "rute"));
            List<Object[]> r2 = (List<Object[]>) panggil(L2[0], "bacaResep", F.parse(tglR), false, "ranap".equals(stR));
            cek("baca ulang: obat yang sudah di lembar ditandai", r2.stream().allMatch(o -> !Boolean.TRUE.equals(o[0]) && "sudah ada di lembar".equals(o[8])), null);
            jalan(() -> { set0(L2[0], "daftar"); L2[0].dispose(); });
        }

        // ================= S9: form lama tetap membaca =================
        judul("S9 form lama (Mode Lengkap) membaca data dari lembar");
        DlgPemberianObatPasien[] lama = new DlgPemberianObatPasien[1];
        SwingUtilities.invokeAndWait(() -> {
            lama[0] = new DlgPemberianObatPasien(null, false);
            lama[0].emptTeks();
            lama[0].setData(nr, norm, nm, "ranap", UNIT);
        });
        jalan(() -> {
            widget.Tanggal d1 = (widget.Tanggal) get(lama[0], "DTPCari1");
            widget.Tanggal d2 = (widget.Tanggal) get(lama[0], "DTPCari2");
            d1.setDate(F.parse("2026-11-23"));
            d2.setDate(F.parse("2026-11-27"));
            panggil(lama[0], "tampil");
        });
        DefaultTableModel tm = (DefaultTableModel) get(lama[0], "tabMode");
        int baris = 0;
        for (int i = 0; i < tm.getRowCount(); i++) {
            if (UNIT.equals(String.valueOf(tm.getValueAt(i, 5)))) baris++;
        }
        int diDb = hitung("select count(*) from pemberian_obat where no_rawat='" + nr + "' and nm_unit='" + UNIT + "' and tgl_pemberian between '2026-11-23' and '2026-11-27'");
        cek("form lama menampilkan " + baris + " baris lembar (DB " + diDb + ")", baris == diDb && baris > 0, null);
        SwingUtilities.invokeAndWait(() -> lama[0].dispose());

        // ================= S11: tombol Cetak (laporan lama) =================
        judul("S11 tombol Cetak di lembar -> jendela cetak form lama -> laporan");
        buka(l, "2026-11-23", "Pagi");
        jalan(() -> panggil(l, "cetak"));
        Thread.sleep(600);
        DlgPemberianObatPasien[] fc = new DlgPemberianObatPasien[1];
        JDialog[] wc = new JDialog[1];
        SwingUtilities.invokeAndWait(() -> {
            for (Window w : Window.getWindows()) {
                if (w instanceof DlgPemberianObatPasien && w.isDisplayable()) fc[0] = (DlgPemberianObatPasien) w;
            }
            try { if (fc[0] != null) wc[0] = (JDialog) get(fc[0], "WindowCetak"); } catch (Exception e) { }
        });
        cek("jendela cetak tampil, form lama tidak tampil", wc[0] != null && wc[0].isShowing() && !fc[0].isShowing(), ulangPesan());
        cek("tanggal cetak = tanggal lembar (23-11-2026)", "23-11-2026".equals(String.valueOf(((widget.Tanggal) get(fc[0], "tgl_beriCetak")).getSelectedItem())),
                ((widget.Tanggal) get(fc[0], "tgl_beriCetak")).getSelectedItem());
        cek("jenis obat = Semua", ((javax.swing.JComboBox<?>) get(fc[0], "cmbJnsObat1")).getSelectedIndex() == 0, null);
        cek("jenis rawat = R. Inap (status ranap)", ((javax.swing.JComboBox<?>) get(fc[0], "cmbJnsRawat")).getSelectedIndex() == 1, null);
        jalan(() -> ((widget.Button) get(fc[0], "BtnCetakLap")).doClick());
        Thread.sleep(1500);
        Window[] viewer = new Window[1];
        SwingUtilities.invokeAndWait(() -> {
            for (Window w : Window.getWindows()) {
                if (w instanceof java.awt.Frame && w.isShowing() && String.valueOf(((java.awt.Frame) w).getTitle()).contains("Pemberian Obat")) viewer[0] = w;
            }
        });
        cek("laporan rptCatatanBeriObat terbuka", viewer[0] != null, ulangPesan());
        Thread.sleep(500);
        cek("form lama tersembunyi di-dispose setelah cetak", !fc[0].isDisplayable() && !wc[0].isDisplayable(), null);
        if (viewer[0] != null) {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    viewer[0].setSize(1100, 760);
                    viewer[0].validate();
                    BufferedImage img = new BufferedImage(viewer[0].getWidth(), viewer[0].getHeight(), BufferedImage.TYPE_INT_RGB);
                    viewer[0].paint(img.getGraphics());
                    ImageIO.write(img, "png", new File(dir, "lembar_cetak_laporan.png"));
                } catch (Exception e) { e.printStackTrace(); }
                viewer[0].dispose();
            });
        }
        set(l, "noRawat", "");
        jalan(() -> panggil(l, "cetak"));
        cek("tanpa pasien: tombol Cetak diam", ulangPesan().equals("[]"), null);
        set(l, "noRawat", nr);

        // ================= S12: dobel cek wajib orangnya sendiri =================
        judul("S12 dobel cek: petugas 1 = user login, petugas 2 = ID + password sendiri, jejak trackersql");
        // user uji sementara (pegawai yang belum punya akun), dihapus di akhir
        nikUji = cari("select p.nik from pegawai p where p.nik<>'-' and p.nik<>'" + pg1 + "' and not exists "
                + "(select 1 from user u where u.id_user=AES_ENCRYPT(p.nik,'nur')) limit 1");
        k.createStatement().executeUpdate("insert into user (id_user,password) values (AES_ENCRYPT('" + nikUji + "','nur'),AES_ENCRYPT('" + PW_UJI + "','windi'))");
        Field fk = fld(fungsi.akses.class, "kode");
        Object kodeLama = fk.get(null);
        fk.set(null, pg1);   // anggap pg1 sedang login
        buka(l, "2026-11-25", "Pagi");
        Object h1 = tambah(l, "-", OBAT_VERIF);
        int rh = ((List<?>) get(l, "daftar")).size() - 1;
        aksi(l, rh, 7 + 1);   // klik jam 08 -> petugas 1 otomatis = user login
        cek("klik jam obat high alert: petugas 1 = user login", pg1.equals(getF(h1, "nip1")) && String.valueOf(getF(h1, "verif1")).startsWith("login sendiri"),
                getF(h1, "nip1") + " / " + getF(h1, "verif1"));
        jalan(() -> panggil(l, "isiSayaDobel", h1, 2, false));
        cek("user login yang sama tidak bisa jadi petugas 2", "-".equals(getF(h1, "nip2")), getF(h1, "nip2"));
        String[][] hp = new String[4][];
        jalan(() -> {
            hp[0] = (String[]) panggil(l, "cekPasswordPetugas", nikUji, PW_UJI.toCharArray());
            hp[1] = (String[]) panggil(l, "cekPasswordPetugas", nikUji, "salah".toCharArray());
            hp[2] = (String[]) panggil(l, "cekPasswordPetugas", nikUji, new char[0]);
            hp[3] = (String[]) panggil(l, "cekPasswordPetugas", "TIDAKADA-UJI", PW_UJI.toCharArray());
        });
        cek("ID + password benar -> diterima, nama dari pegawai", hp[0] != null && nikUji.equals(hp[0][0]) && !hp[0][1].isEmpty(), hp[0] == null ? null : hp[0][1]);
        cek("password salah / kosong / ID tak ada -> ditolak", hp[1] == null && hp[2] == null && hp[3] == null, null);
        Object[] hasil = new Object[2];
        jalan(() -> hasil[0] = panggil(l, "terapkanDobel", h1, new String[]{pg1, pg1}, new String[]{"a", "a"}, new String[]{"", "password x"}, true));
        cek("petugas 1 = petugas 2 ditolak", "sama".equals(hasil[0]) && "-".equals(getF(h1, "nip2")), ulangPesan());
        String nm1 = String.valueOf(getF(h1, "nm1"));
        jalan(() -> hasil[1] = panggil(l, "terapkanDobel", h1, new String[]{pg1, nikUji}, new String[]{nm1, hp[0][1]},
                new String[]{"", "password 2026-11-25 08:01:00"}, true));
        cek("petugas 2 terverifikasi password", hasil[1] == null && nikUji.equals(getF(h1, "nip2")) && String.valueOf(getF(h1, "verif1")).startsWith("login sendiri"),
                getF(h1, "verif2"));
        int trAwal = hitung("select count(*) from trackersql where sqle like '%DOBEL CEK OBAT%obat=" + OBAT_VERIF + "'");
        cek("simpan", simpan(l), ulangPesan());
        cek("tersimpan: dobel cek ya, petugas 1 & 2 benar", ("ya|" + pg1 + "|" + nikUji).equals(cari(q("concat(cek_dobel,'|',nip_petugas1,'|',nip_petugas2)", OBAT_VERIF, "2026-11-25"))), null);
        String jejak2 = cari("select sqle from trackersql where sqle like '%DOBEL CEK OBAT petugas2=" + nikUji + "%verifikasi=password%obat=" + OBAT_VERIF + "'");
        String jejak1 = cari("select sqle from trackersql where sqle like '%DOBEL CEK OBAT petugas1=" + pg1 + "%verifikasi=login sendiri%obat=" + OBAT_VERIF + "'");
        cek("jejak trackersql petugas 2 (password) & petugas 1 (login)", !jejak2.isEmpty() && !jejak1.isEmpty() && jejak2.contains("no_rawat=" + nr)
                && hitung("select count(*) from trackersql where sqle like '%DOBEL CEK OBAT%obat=" + OBAT_VERIF + "'") == trAwal + 2, jejak2);
        buka(l, "2026-11-25", "Pagi");
        Object h1b = ((List<?>) get(l, "daftar")).get(0);
        setF(h1b, "dosis", "5000 iu");
        setF(h1b, "berubah", true);
        simpan(l);
        ulangPesan();
        cek("simpan ulang tanpa ubah dobel cek -> tidak ada jejak baru",
                hitung("select count(*) from trackersql where sqle like '%DOBEL CEK OBAT%obat=" + OBAT_VERIF + "'") == trAwal + 2, null);
        buka(l, "2026-11-26", "Pagi");
        int[] sal = new int[2];
        jalan(() -> { int[] x = (int[]) panggil(l, "salinDari", F.parse("2026-11-25"), false); sal[0] = x[0]; });
        Object hs = ((List<?>) get(l, "daftar")).get(0);
        cek("salin dari tanggal: petugas dobel cek tidak ikut", sal[0] == 1 && "-".equals(getF(hs, "nip1")) && "-".equals(getF(hs, "nip2")), null);
        ((List<?>) get(l, "daftar")).clear();
        fk.set(null, kodeLama);
        // form lama: isian dobel cek hanya-baca
        DlgPemberianObatPasien[] fl = new DlgPemberianObatPasien[1];
        boolean[] kunci = new boolean[2];
        jalan(() -> {
            fl[0] = new DlgPemberianObatPasien(null, false);
            fl[0].emptTeks();
            fl[0].setData(nr, norm, nm, "ranap", UNIT);
            String[] nmK = {"chkDobel", "BtnPetugas1", "BtnPetugas2", "BtnHapusPtgs1", "BtnHapusPtgs2", "chkSaya1", "chkSaya2"};
            boolean semua = true;
            for (String n : nmK) semua &= !((java.awt.Component) get(fl[0], n)).isEnabled();
            kunci[0] = semua;
            ((javax.swing.AbstractButton) get(fl[0], "chkDobel")).setSelected(true);
            panggil(fl[0], "chkDobelActionPerformed", (Object) null);
            semua = true;
            for (String n : nmK) semua &= !((java.awt.Component) get(fl[0], n)).isEnabled();
            kunci[1] = semua;
            fl[0].dispose();
        });
        cek("form lama: dobel cek hanya-baca (awal & setelah centang)", kunci[0] && kunci[1], null);

        // ================= S13: centang HA = "Double Check Obat" form lama =================
        judul("S13 centang HA manual = cek_dobel 'ya' seperti form lama");
        buka(l, "2026-11-28", "Pagi");
        Object hm = tambah(l, "-", "Obat Uji Tanpa Kata Kunci");
        cek("obat tanpa kata kunci awalnya bukan HA", !(Boolean) getF(hm, "ha"), null);
        setF(hm, "ha", true);
        panggil(l, "aturJam", hm, 1, "08", "00", "");
        simpan(l);
        ulangPesan();
        cek("HA manual tanpa petugas -> cek_dobel ya, petugas '-'", "ya|-|-".equals(cari(q("concat(cek_dobel,'|',nip_petugas1,'|',nip_petugas2)", "Obat Uji Tanpa%", "2026-11-28"))), null);
        buka(l, "2026-11-28", "Pagi");
        Object hm2 = ((List<?>) get(l, "daftar")).get(0);
        cek("dibuka ulang: tanda HA manual tetap", (Boolean) getF(hm2, "ha"), null);
        setF(hm2, "ha", false);
        setF(hm2, "berubah", true);
        simpan(l);
        ulangPesan();
        cek("HA dilepas (tanpa petugas) -> cek_dobel tidak", "tidak".equals(cari(q("cek_dobel", "Obat Uji Tanpa%", "2026-11-28"))), null);
        // obat bukan HA: klik Dobel Cek -> ditanya "tandai high alert?" (dijawab Ya otomatis) -> HA tercentang
        buka(l, "2026-11-28", "Pagi");
        Object hn = ((List<?>) get(l, "daftar")).get(0);
        cek("obat bukan HA sebelum klik Dobel Cek", !(Boolean) getF(hn, "ha"), null);
        int kolDobel = (int) panggil(l, "kolomDobel");
        aksi(l, 0, kolDobel);
        cek("klik Dobel Cek obat bukan HA -> ditanya, lalu jadi HA", (Boolean) getF(hn, "ha") && ulangPesan().contains("tidak ditandai high alert"), null);
        // petugas terisi lalu HA dilepas -> petugas dikosongkan (konfirmasi dijawab Ya otomatis)
        setF(hn, "nip1", pg1); setF(hn, "nm1", "uji1"); setF(hn, "nip2", pg2); setF(hn, "nm2", "uji2");
        jalan(() -> ((javax.swing.table.TableModel) get(l, "model")).setValueAt(false, 0, 6));
        cek("lepas HA saat petugas terisi -> ditanya, petugas dikosongkan", !(Boolean) getF(hn, "ha") && "-".equals(getF(hn, "nip1")) && "-".equals(getF(hn, "nip2"))
                && ulangPesan().contains("Lepas tanda high alert"), null);
        // data tak konsisten (bukan HA tapi ada nip) tetap tersimpan tanpa petugas
        setF(hn, "nip1", pg1); setF(hn, "berubah", true);
        simpan(l);
        ulangPesan();
        cek("obat bukan HA tersimpan tanpa petugas dobel cek", "tidak|-|-".equals(cari(q("concat(cek_dobel,'|',nip_petugas1,'|',nip_petugas2)", "Obat Uji Tanpa%", "2026-11-28"))), null);

        // ================= S14: Jml = frekuensi/hari, Sisa = Jml - pemberian hari itu =================
        judul("S14 Jml = frekuensi/hari (resep/dosis/pilihan), Sisa = Jml - pemberian hari itu, status tidak diberikan");
        String[][] fr = {{"3 x 1 tab", "3x"}, {"3x10ml", "3x"}, {"1 gr / 8 jam", "3x"}, {"40 mg/24 jam", "1x"}, {"1gr/12jam", "2x"},
            {"tiap 6 jam", "4x"}, {"4-6 x 1 cth", "prn"}, {"k/p", "prn"}, {"p.r.n.", "prn"}, {"1 amp s.o.s. muntah", "prn"}, {"10u ekstra igd", "prn"}, {"20 mg", null}, {"simm", null}, {"", null}};
        StringBuilder frSalah = new StringBuilder();
        for (String[] f1 : fr) {
            String hF = LembarJadwalObat.frekuensiDari(f1[0]);
            if (!java.util.Objects.equals(hF, f1[1])) frSalah.append(f1[0]).append("=").append(hF).append("; ");
        }
        cek("frekuensi dari aturan pakai/dosis (14 kasus)", frSalah.length() == 0, frSalah);
        String kdPara = "B000000965";
        String nmMaster = cari("select nama_brng from databarang where kode_brng='" + kdPara + "'");
        javax.swing.table.TableModel tmL = (javax.swing.table.TableModel) get(l, "model");
        // Pagi 21 Nov: dosis "3 x 1 tab" -> Jml 3x otomatis, diberi 08 -> Sisa 2
        buka(l, "2026-11-21", "Pagi");
        Object p2 = tambah(l, kdPara, "Paracetamol 500 mg");
        setF(p2, "dosis", "3 x 1 tab");
        panggil(l, "aturJam", p2, 1, "08", "00", "");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("Pagi: Jml 3x otomatis, Sisa 2", "3x".equals(getF(p2, "jml")) && (Boolean) getF(p2, "jmlOtomatis") && "2".equals(getF(p2, "sisa")),
                getF(p2, "jml") + " / " + getF(p2, "sisa") + " | " + getF(p2, "rincianStok"));
        int rp = ((List<?>) get(l, "daftar")).indexOf(p2);
        cek("Jml dipilih (bisa diubah), Sisa tidak bisa diketik", tmL.isCellEditable(rp, 4) && !tmL.isCellEditable(rp, 5), null);
        cek("judul kolom Jml/hr", "Jml/hr".equals(tmL.getColumnName(4)), tmL.getColumnName(4));
        simpan(l); ulangPesan();
        cek("tersimpan jlh_obat=3x, jlh_sisa_obat=2", "3x|2".equals(cari("select concat(jlh_obat,'|',jlh_sisa_obat) from pemberian_obat where no_rawat='" + nr
                + "' and kode_brng='" + kdPara + "' and tgl_pemberian='2026-11-21' and sift='Pagi'")), null);
        // Sore 21 Nov: dosis kosong -> Jml dari shift sebelumnya, diberi 14 -> Sisa 1; 2 baris obat sama -> Sisa 0
        buka(l, "2026-11-21", "Sore");
        Object sF1 = tambah(l, kdPara, "Paracetamol 500 mg");
        panggil(l, "aturJam", sF1, 0, "14", "00", "");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("Sore: Jml 3x dari shift/resep sebelumnya, Sisa 1 (Pagi 1 + Sore 1)", "3x".equals(getF(sF1, "jml")) && "1".equals(getF(sF1, "sisa")),
                getF(sF1, "jml") + " / " + getF(sF1, "sisa") + " | " + getF(sF1, "rincianStok"));
        Object sF2 = tambah(l, kdPara, "Paracetamol 500 mg");
        panggil(l, "aturJam", sF2, 1, "15", "00", "");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("obat sama 2 baris: Sisa kedua baris 0", "0".equals(getF(sF1, "sisa")) && "0".equals(getF(sF2, "sisa")), getF(sF1, "sisa") + " / " + getF(sF2, "sisa"));
        hapusBarisTerakhir(l);
        // status tidak diberikan: tidak dihitung, alasan tersimpan
        panggil(l, "catatTidakDiberi", sF1, 2, "Pasien menolak");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("tidak diberikan tidak dihitung (Sisa tetap 1)", "1".equals(getF(sF1, "sisa")), getF(sF1, "sisa"));
        cek("sel tampil status tidak diberikan", String.valueOf(tmL.getValueAt(((List<?>) get(l, "daftar")).indexOf(sF1), 7 + 2)).contains("Pasien menolak"), null);
        simpan(l); ulangPesan();
        cek("tersimpan: cek_jam3=tidak, ket3=Pasien menolak", "tidak|Pasien menolak".equals(cari("select concat(cek_jam3,'|',ket3) from pemberian_obat where no_rawat='" + nr
                + "' and kode_brng='" + kdPara + "' and tgl_pemberian='2026-11-21' and sift='Sore'")), null);
        // Malam 21 Nov (sudah lewat): tanpa pemberian -> Sisa 1 terlewat; 3 pemberian -> Sisa -2 melebihi
        buka(l, "2026-11-21", "Malam");
        Object mF = tambah(l, kdPara, "Paracetamol 500 mg");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("Malam selesai tanpa pemberian: Sisa 1 & ditandai kemungkinan terlewat", "1".equals(getF(mF, "sisa")) && (Boolean) getF(mF, "terlewat"),
                getF(mF, "sisa") + " | " + getF(mF, "rincianStok"));
        panggil(l, "aturJam", mF, 0, "21", "00", "");
        panggil(l, "aturJam", mF, 1, "22", "00", "");
        panggil(l, "aturJam", mF, 2, "23", "00", "");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("Malam 3 pemberian: Sisa -2 (melebihi), info memberi tahu", "-2".equals(getF(mF, "sisa")) && String.valueOf(getF(mF, "rincianStok")).contains("MELEBIHI")
                && String.valueOf(panggil(l, "teksChip")).contains("melebihi"), getF(mF, "sisa"));
        hapusBarisTerakhir(l);
        // obat bebas tanpa frekuensi: Jml "pilih", isian lama tetap tersimpan; dipilih 2x -> Sisa dihitung
        Object x14 = tambah(l, "-", "Obat Bebas Tanpa Kode");
        setF(x14, "jml", "1");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("tanpa frekuensi: Jml kosong (sel kuning), isian lama disimpan terpisah, Sisa tidak dihitung", "".equals(getF(x14, "jml")) && "1".equals(getF(x14, "jmlLama"))
                && !(Boolean) getF(x14, "sisaOtomatis") && String.valueOf(panggil(l, "teksChip")).contains("frekuensi belum dipilih"), getF(x14, "rincianStok"));
        int rx = ((List<?>) get(l, "daftar")).indexOf(x14);
        jalan(() -> tmL.setValueAt("2x", rx, 4));
        panggil(l, "aturJam", x14, 0, "21", "00", "");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("frekuensi dipilih 2x -> Sisa 1, sumber dipilih perawat", "2x".equals(getF(x14, "jml")) && !(Boolean) getF(x14, "jmlOtomatis") && "1".equals(getF(x14, "sisa"))
                && "dipilih perawat".equals(getF(x14, "sumberJml")), getF(x14, "rincianStok"));
        hapusBarisTerakhir(l);
        // prn (bila perlu): Sisa tidak dihitung
        Object kp = tambah(l, "-", "Obat Bebas KP");
        setF(kp, "dosis", "1 tab k/p demam");
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("prn: Jml prn, Sisa '-'", "prn".equals(getF(kp, "jml")) && "-".equals(getF(kp, "sisa")), getF(kp, "jml") + " / " + getF(kp, "sisa"));
        hapusBarisTerakhir(l);
        // obat diketik bebas dengan nama persis master -> kode barang terisi (siap mapping KFA/SATUSEHAT)
        if (nmMaster != null) {
            Object nmF = tambah(l, "-", nmMaster);
            jalan(() -> panggil(l, "perbaruiInfo"));
            cek("kode barang dari nama master: " + nmMaster, kdPara.equals(getF(nmF, "kode")), getF(nmF, "kode"));
            hapusBarisTerakhir(l);
        }
        jalan(() -> panggil(l, "perbaruiInfo"));

        // ================= S15: petugas pelaksana = yang memberikan obat =================
        judul("S15 petugas pelaksana hanya di jam yang ada pemberian obat, terisi otomatis saat memberi jam");
        buka(l, "2026-11-22", "Pagi");
        Object pl1 = tambah(l, "-", "Obat Uji Pelaksana");
        int rpl = ((List<?>) get(l, "daftar")).indexOf(pl1);
        aksi(l, rpl, 7);   // jam 07 diberikan
        String[] nipPl = (String[]) get(l, "nipPelaksana"), nmPl = (String[]) get(l, "nmPelaksana");
        nipPl[0] = nipPetugas; nmPl[0] = "uji";
        nipPl[1] = nipPetugas; nmPl[1] = "uji";   // jam 08 tanpa obat (seperti kasus di lapangan)
        set(l, "pelaksanaBerubah", true);
        cek("jam 08 tanpa obat terdeteksi punya petugas", (Boolean) panggil(l, "pelaksanaTanpaObat", 1) && !(Boolean) panggil(l, "pelaksanaTanpaObat", 0), null);
        cek("simpan berhasil", simpan(l), ulangPesan());
        cek("tersimpan: jam1 = petugas, jam2 dikosongkan ('-')", (nipPetugas + "|-").equals(cari("select concat(nip_petugas_jam1,'|',nip_petugas_jam2) from pelaksana_pemberian_obat where no_rawat='"
                + nr + "' and tgl_pemberian='2026-11-22' and sift='Pagi'")), null);
        buka(l, "2026-11-22", "Pagi");
        Object pl2 = ((List<?>) get(l, "daftar")).get(((List<?>) get(l, "daftar")).size() - 1);
        jalan(() -> panggil(l, "hapusJam", pl2, 0));
        cek("jam 07 dihapus -> petugas jam 07 ikut dikosongkan", "-".equals(((String[]) get(l, "nipPelaksana"))[0]) && (Boolean) get(l, "pelaksanaBerubah"), null);
        Field fkp = fld(fungsi.akses.class, "kode");
        Object kodeAsal = fkp.get(null);
        fkp.set(null, nipPetugas);   // anggap petugas ini sedang login
        int rpl2 = ((List<?>) get(l, "daftar")).indexOf(pl2);
        aksi(l, rpl2, 7 + 2);   // beri jam 09
        cek("memberi jam -> petugas pelaksana jam itu otomatis = user login", nipPetugas.equals(((String[]) get(l, "nipPelaksana"))[2]), ((String[]) get(l, "nipPelaksana"))[2]);
        fkp.set(null, kodeAsal);
        cek("simpan berhasil (2)", simpan(l), ulangPesan());
        cek("tersimpan: jam1 '-', jam3 = petugas", ("-|" + nipPetugas).equals(cari("select concat(nip_petugas_jam1,'|',nip_petugas_jam3) from pelaksana_pemberian_obat where no_rawat='"
                + nr + "' and tgl_pemberian='2026-11-22' and sift='Pagi'")), null);

        // ================= S16: kelengkapan isian & rute baku =================
        judul("S16 rute baku, kelengkapan isian (chip), peringatan lunak saat simpan");
        String[][] rt = {{"PO", "Oral"}, {"oral", "Oral"}, {"iv ", "IV"}, {"Intravena", "IV"}, {"nebu", "Inhalasi"}, {"nebulizer", "Inhalasi"},
            {"uap", "Inhalasi"}, {"INH", "Inhalasi"}, {"Subcutan", "SC"}, {"IM ", "IM"}, {"1 gr IV", "IV"}, {"injeksi", null}, {"injk", null}, {"", null}};
        StringBuilder rtSalah = new StringBuilder();
        for (String[] r1 : rt) {
            String hR = LembarJadwalObat.ruteBaku(r1[0]);
            if (!java.util.Objects.equals(hR, r1[1])) rtSalah.append(r1[0]).append("=").append(hR).append("; ");
        }
        cek("rute bebas -> rute baku (14 kasus)", rtSalah.length() == 0, rtSalah);
        buka(l, "2026-11-22", "Sore");
        Object k1 = tambah(l, "-", "Obat Uji Lengkap");
        setF(k1, "dosis", "3 x 1 tab"); setF(k1, "rute", "PO");
        Object k2 = tambah(l, "-", "Obat Uji Injeksi");
        setF(k2, "dosis", "4 mg"); setF(k2, "rute", "injeksi"); setF(k2, "jml", "3x");
        Object k3 = tambah(l, "-", "Obat Uji Kosong");
        int rk1 = ((List<?>) get(l, "daftar")).indexOf(k1);
        aksi(l, rk1, 7);   // jam 14 diberikan
        jalan(() -> panggil(l, "perbaruiInfo"));
        cek("PO dirapikan jadi Oral, baris lengkap", "Oral".equals(getF(k1, "rute")) && !(Boolean) getF(k1, "ruteKurang") && "PO".equals(getF(k1, "ruteAsal")), getF(k1, "rute"));
        cek("'injeksi' tidak jelas -> perlu pilih rute", "injeksi".equals(getF(k2, "rute")) && (Boolean) getF(k2, "ruteKurang"), null);
        cek("dosis kosong & rute kosong ditandai", (Boolean) getF(k3, "dosisKurang") && (Boolean) getF(k3, "ruteKurang"), null);
        List<?> chipK = (List<?>) panggil(l, "teksChip");
        cek("chip: 2 rute, 1 dosis, 1 frekuensi, 1 obat lengkap", chipK.contains("2 rute perlu dipilih") && chipK.contains("1 dosis kosong")
                && chipK.contains("1 frekuensi belum dipilih") && chipK.contains("1 obat lengkap"), chipK);
        javax.swing.table.TableModel tmK = (javax.swing.table.TableModel) get(l, "model");
        int rk2 = ((List<?>) get(l, "daftar")).indexOf(k2);
        jalan(() -> tmK.setValueAt("IV", rk2, 2));
        cek("rute dipilih IV -> tidak lagi kurang", "IV".equals(getF(k2, "rute")) && !(Boolean) getF(k2, "ruteKurang"), null);
        cek("simpan dengan isian kurang: ditanya dulu (peringatan lunak)", simpan(l) && ulangPesan().contains("belum lengkap"), null);
        cek("rute baku tersimpan (Oral, IV)", "Oral".equals(cari(q("cara_pemberian", "Obat Uji Lengkap", "2026-11-22")))
                && "IV".equals(cari(q("cara_pemberian", "Obat Uji Injeksi", "2026-11-22"))), null);
        Object k1b = null;   // simpan memuat ulang baris -> ambil objek baru
        for (Object o : (List<?>) get(l, "daftar")) {
            if ("Obat Uji Lengkap".equals(getF(o, "nama"))) {
                k1b = o;
            }
        }
        panggil(l, "catatTidakDiberi", k1b, 3, "Pasien menolak");
        String cppt = (String) panggil(l, "teksCppt");
        cek("teks CPPT: judul shift, obat + dosis + rute, jam, tidak diberikan", cppt.startsWith("Obat diberikan shift Sore 22-11-2026:")
                && cppt.contains("- Obat Uji Lengkap 3 x 1 tab Oral, jam 14:") && cppt.contains("tidak diberikan jam 17 (pasien menolak)")
                && !cppt.contains("Obat Uji Kosong"), cppt);
        jalan(() -> panggil(l, "copyKeCppt"));
        ulangPesan();
        String papan = String.valueOf(java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().getData(java.awt.datatransfer.DataFlavor.stringFlavor));
        cek("Copy ke CPPT masuk clipboard Windows (bisa Ctrl+V)", papan.equals(cppt), papan);

        // ================= S17: obat & petugas IGD terlihat di rawat inap (hanya dibaca) =================
        judul("S17 IGD -> rawat inap: obat IGD terlihat, petugas IGD tetap atas nama IGD");
        cek("timUnit: kamar ranap -> bangsal, IGD/poli apa adanya", "ANGGREK KELAS 1".equals(LembarJadwalObat.timUnit("B.7 Anggrek Kelas 1"))
                && "ICU".equals(LembarJadwalObat.timUnit("L.2 ICU")) && "IGD".equals(LembarJadwalObat.timUnit("IGD"))
                && "POLI PENYAKIT DALAM".equals(LembarJadwalObat.timUnit("Poli Penyakit Dalam"))
                && LembarJadwalObat.timUnit("B.7 Anggrek Kelas 1").equals(LembarJadwalObat.timUnit("B.9  Anggrek Kelas 1")), null);
        String nipIgd = nipPetugas;
        String nipRanap = cari("select nip from petugas where nip<>'-' and nip<>'" + nipIgd + "' limit 1");
        String nmIgd = cari("select nama from petugas where nip='" + nipIgd + "'");
        String nmRanap = cari("select nama from petugas where nip='" + nipRanap + "'");
        Field fkIgd = fld(fungsi.akses.class, "kode");
        Object kodeAwal = fkIgd.get(null);
        final LembarJadwalObat[] LI = new LembarJadwalObat[1];
        SwingUtilities.invokeAndWait(() -> {
            LI[0] = new LembarJadwalObat(null, false);
            LI[0].setData(nr, norm, nm, "ralan", UNIT_IGD);
        });
        LembarJadwalObat li = LI[0];
        buka(li, "2026-11-20", "Malam");
        Object igd1 = tambah(li, "-", "Obat Uji IGD");
        setF(igd1, "dosis", "1 g IV"); setF(igd1, "jml", "3x");
        fkIgd.set(null, nipIgd);   // perawat IGD login
        aksi(li, ((List<?>) get(li, "daftar")).indexOf(igd1), 7);   // jam 21 diberikan di IGD
        fkIgd.set(null, kodeAwal);
        cek("IGD: petugas jam 21 = perawat IGD, tersimpan", nipIgd.equals(((String[]) get(li, "nipPelaksana"))[0]) && simpan(li), ulangPesan());

        fkIgd.set(null, nipRanap);   // perawat rawat inap login
        buka(l, "2026-11-20", "Malam");
        Object igdDiRanap = null;
        for (Object o : (List<?>) get(l, "daftar")) {
            if ("Obat Uji IGD".equals(getF(o, "nama"))) igdDiRanap = o;
        }
        final Object fIgd = igdDiRanap;
        cek("obat IGD terlihat di lembar rawat inap & ditandai unit lain", fIgd != null && (Boolean) panggil(l, "dariUnitLain", fIgd), null);
        cek("petugas IGD tampil di jam 21 (nama + unit)", ((String) panggil(l, "pelaksanaLainDiJam", 0)).contains(nmIgd + " (" + UNIT_IGD + ")"),
                panggil(l, "pelaksanaLainDiJam", 0));
        javax.swing.table.TableModel tmR = (javax.swing.table.TableModel) get(l, "model");
        int barisKaki = ((List<?>) get(l, "daftar")).size();
        cek("baris petugas jam 21 menampilkan petugas IGD (bukan '+')", !"+".equals(tmR.getValueAt(barisKaki, 7)), tmR.getValueAt(barisKaki, 7));
        cek("jam 21 TIDAK meminta petugas rawat inap (tidak ada 'isi')", !(Boolean) panggil(l, "jamTanpaPetugas", 0)
                && "-".equals(((String[]) get(l, "nipPelaksana"))[0]), null);
        int rIgd = ((List<?>) get(l, "daftar")).indexOf(fIgd);
        cek("baris IGD tidak bisa diubah (dosis, rute, Jml)", !tmR.isCellEditable(rIgd, 1) && !tmR.isCellEditable(rIgd, 2) && !tmR.isCellEditable(rIgd, 5), null);
        ulangPesan();
        aksi(l, rIgd, 7 + 1);   // klik jam 22 pada baris IGD
        cek("klik jam baris IGD: tidak menambah jam, muncul info unit lain", jam(fIgd, 1) == null && ulangPesan().contains("Dicatat oleh unit " + UNIT_IGD), null);
        jalan(() -> panggil(l, "hapusObat", rIgd));
        cek("hapus baris IGD dari rawat inap ditolak", ((List<?>) get(l, "daftar")).contains(fIgd) && ulangPesan().contains("Dicatat oleh unit"), null);
        cek("obat IGD tidak menghalangi rawat inap menambah obat yang sama", !((java.util.Set<?>) panggil(l, "kunciTerpakai")).contains("N:obat uji igd"), null);
        Object ranap1 = tambah(l, "-", "Obat Uji IGD");   // rawat inap memberi obat yang sama jam 22
        setF(ranap1, "dosis", "1 g IV"); setF(ranap1, "rute", "IV"); setF(ranap1, "jml", "3x");
        aksi(l, ((List<?>) get(l, "daftar")).indexOf(ranap1), 7 + 1);
        String[] nipR = (String[]) get(l, "nipPelaksana");
        cek("rawat inap memberi jam 22 -> petugas jam 22 = perawat rawat inap, jam 21 tetap kosong", nipRanap.equals(nipR[1]) && "-".equals(nipR[0]), nipR[0] + "|" + nipR[1]);
        cek("Sisa menghitung pemberian IGD + rawat inap (3x - 2 = 1)", "1".equals(getF(ranap1, "sisa")), getF(ranap1, "sisa"));
        String cpptR = (String) panggil(l, "teksCppt");
        cek("CPPT: obat IGD berlabel unit & petugas IGD, obat ranap petugas ranap", cpptR.contains("- [" + UNIT_IGD + "] Obat Uji IGD")
                && cpptR.contains("(" + panggil(l, "namaPendek", nmIgd) + ")") && cpptR.contains("(" + panggil(l, "namaPendek", nmRanap) + ")"), cpptR);
        cek("simpan rawat inap berhasil", simpan(l), ulangPesan());
        fkIgd.set(null, kodeAwal);
        cek("DB: petugas IGD jam1 tetap perawat IGD", nipIgd.equals(cari("select nip_petugas_jam1 from pelaksana_pemberian_obat where no_rawat='" + nr
                + "' and tgl_pemberian='2026-11-20' and sift='Malam' and nm_unit='" + UNIT_IGD + "'")), null);
        cek("DB: petugas rawat inap jam1 '-', jam2 perawat rawat inap", ("-|" + nipRanap).equals(cari("select concat(nip_petugas_jam1,'|',nip_petugas_jam2) from pelaksana_pemberian_obat where no_rawat='"
                + nr + "' and tgl_pemberian='2026-11-20' and sift='Malam' and nm_unit='" + UNIT + "'")), null);
        cek("DB: baris IGD tidak berubah (unit & jam 21 saja)", "1".equals(cari("select count(*) from pemberian_obat where no_rawat='" + nr
                + "' and tgl_pemberian='2026-11-20' and sift='Malam' and nm_unit='" + UNIT_IGD + "' and cek_jam1='ya' and ifnull(cek_jam2,'')<>'ya'")), null);
        // pindah bed di bangsal yang sama (K.1 UJI LEMBAR): tetap satu tim dengan UJI LEMBAR
        SwingUtilities.invokeAndWait(() -> l.setData(nr, norm, nm, "ranap", UNIT_BED));
        buka(l, "2026-11-20", "Malam");
        Object ranapLama = null;
        for (Object o : (List<?>) get(l, "daftar")) {
            if ("Obat Uji IGD".equals(getF(o, "nama")) && UNIT.equals(getF(o, "unit"))) ranapLama = o;
        }
        cek("pindah bed satu bangsal: baris rawat inap lama tetap bisa diubah, IGD tetap terkunci", ranapLama != null
                && !(Boolean) panggil(l, "dariUnitLain", ranapLama) && (Boolean) panggil(l, "dariUnitLain", fIgdBaru(l)), null);
        cek("pindah bed: jam 22 sudah ada petugas tim yang sama -> tidak minta isi", !(Boolean) panggil(l, "jamTanpaPetugas", 1), null);
        // dari sisi IGD: baris rawat inap ikut terlihat dan terkunci
        buka(li, "2026-11-20", "Malam");
        boolean ranapTerkunci = false;
        for (Object o : (List<?>) get(li, "daftar")) {
            if (UNIT.equals(getF(o, "unit"))) ranapTerkunci = (Boolean) panggil(li, "dariUnitLain", o);
        }
        cek("lembar IGD: obat rawat inap terlihat & hanya dibaca, petugas ranap tampil", ranapTerkunci
                && ((String) panggil(li, "pelaksanaLainDiJam", 1)).contains(nmRanap), null);
        jalan(() -> { setF(li, "pelaksanaBerubah", false); ((List<?>) get(li, "daftar")).forEach(o -> { try { setF(o, "berubah", false); } catch (Exception e) { } }); li.dispose(); });
        SwingUtilities.invokeAndWait(() -> l.setData(nr, norm, nm, "ranap", UNIT));

        // ================= S10: hapus & bersih =================
        judul("S10 hapus & bersih");
        buka(l, "2026-11-24", "Pagi");
        jalan(() -> panggil(l, "hapusObat", 0));
        cek("hapus 1 obat 24 Nov", hitung("select count(*) from pemberian_obat where no_rawat='" + nr + "' and tgl_pemberian='2026-11-24' and sift='Pagi'") == 3, null);
        SwingUtilities.invokeAndWait(() -> l.dispose());
        bersihkan();
        cek("data uji bersih, data lain utuh", hitung("select count(*) from pemberian_obat where no_rawat='" + nr + "'") == awalLain
                && hitung("select count(*) from pelaksana_pemberian_obat where nm_unit='" + UNIT + "'") == 0, null);

        cek("akun uji & jejak uji dihapus", hitung("select count(*) from user where id_user=AES_ENCRYPT('" + nikUji + "','nur')") == 0
                && hitung("select count(*) from trackersql where sqle like '%DOBEL CEK OBAT%obat=" + OBAT_VERIF + "'") == 0, null);

        System.out.println("\nTOTAL lulus=" + lulus + " gagal=" + gagal);
        System.exit(gagal == 0 ? 0 : 1);
    }

    // ---------------- util ----------------
    interface Kerja { void run() throws Exception; }

    static void jalan(Kerja r) throws Exception {
        Exception[] ex = new Exception[1];
        SwingUtilities.invokeAndWait(() -> { try { r.run(); } catch (Exception e) { ex[0] = e; } });
        if (ex[0] != null) throw ex[0];
        Thread.sleep(40);
    }

    static String ulangPesan() { String s = pesanDialog.toString(); pesanDialog.clear(); return s; }

    static void buka(LembarJadwalObat l, String tgl, String shift) throws Exception {
        jalan(() -> {
            set(l, "daftar", get(l, "daftar"));
            ((List<?>) get(l, "daftar")).forEach(o -> { try { setF(o, "berubah", false); } catch (Exception e) { } });
            set(l, "pelaksanaBerubah", false);
            set(l, "tglAktif", F.parse(tgl));
            set(l, "shiftAktif", shift);
            set(l, "sedangMemuat", true);
            ((widget.Tanggal) get(l, "tglBeri")).setDate(F.parse(tgl));
            set(l, "sedangMemuat", false);
            panggil(l, "pilihTombolShift", shift);
            panggil(l, "muat");
        });
    }

    static Object tambah(LembarJadwalObat l, String kode, String nama) throws Exception {
        Object[] o = new Object[1];
        jalan(() -> {
            Method m = l.getClass().getDeclaredMethod("barisBaru", String.class, String.class, String.class);
            m.setAccessible(true);
            o[0] = m.invoke(l, kode, nama, "");
            ((List<Object>) get(l, "daftar")).add(o[0]);
            ((javax.swing.table.AbstractTableModel) get(l, "model")).fireTableDataChanged();
        });
        return o[0];
    }

    static void hapusBarisTerakhir(LembarJadwalObat l) throws Exception {
        jalan(() -> { List<?> d = (List<?>) get(l, "daftar"); d.remove(d.size() - 1);
            ((javax.swing.table.AbstractTableModel) get(l, "model")).fireTableDataChanged(); });
    }

    static void set0(Object l, String n) throws Exception { ((List<?>) get(l, n)).clear(); }

    static String aturJam(LembarJadwalObat l, Object b, int k, String hh, String mm, String ket) throws Exception {
        Method m = l.getClass().getDeclaredMethod("aturJam", b.getClass(), int.class, String.class, String.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(l, b, k, hh, mm, ket);
    }

    static String jam(Object b, int k) throws Exception { return ((String[]) getF(b, "jam"))[k]; }

    /** Baris "Obat Uji IGD" milik unit IGD uji pada lembar l (dimuat ulang). */
    static Object fIgdBaru(LembarJadwalObat l) throws Exception {
        for (Object o : (List<?>) get(l, "daftar")) {
            if ("Obat Uji IGD".equals(getF(o, "nama")) && UNIT_IGD.equals(getF(o, "unit"))) return o;
        }
        return null;
    }

    static boolean simpan(LembarJadwalObat l) throws Exception {
        boolean[] h = new boolean[1];
        jalan(() -> h[0] = (Boolean) panggil(l, "simpanSemua"));
        return h[0];
    }

    static void aksi(Object l, int r, int c) throws Exception {
        jalan(() -> {
            Method m = l.getClass().getDeclaredMethod("aksiSel", int.class, int.class, boolean.class, java.awt.event.MouseEvent.class);
            m.setAccessible(true);
            m.invoke(l, r, c, false, null);
        });
    }

    static void foto(LembarJadwalObat l, String nama) throws Exception {
        SwingUtilities.invokeAndWait(() -> { l.setSize(1366, 560); l.setLocation(10, 10); l.setVisible(true); });
        Thread.sleep(900);
        SwingUtilities.invokeAndWait(() -> {
            try {
                BufferedImage img = new BufferedImage(l.getWidth(), l.getHeight(), BufferedImage.TYPE_INT_RGB);
                l.getRootPane().paint(img.getGraphics());
                ImageIO.write(img, "png", new File(dir, nama));
            } catch (Exception e) { e.printStackTrace(); }
        });
    }

    static Calendar waktu(String s) throws Exception {
        Calendar c = Calendar.getInstance();
        c.setTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(s));
        return c;
    }

    static String q(String kolom, String namaLike, String tgl) {
        return "select " + kolom + " from pemberian_obat where no_rawat='" + nr + "' and nm_unit='" + UNIT + "' and nama_obat like '" + namaLike + "' and tgl_pemberian='" + tgl + "'";
    }

    static JOptionPane cariPane(java.awt.Container c) {
        for (java.awt.Component x : c.getComponents()) {
            if (x instanceof JOptionPane) return (JOptionPane) x;
            if (x instanceof java.awt.Container) { JOptionPane p = cariPane((java.awt.Container) x); if (p != null) return p; }
        }
        return null;
    }

    static void bersihkan() throws Exception {
        k.createStatement().executeUpdate("delete from pemberian_obat where nm_unit in " + SEMUA_UNIT);
        k.createStatement().executeUpdate("delete from pelaksana_pemberian_obat where nm_unit in " + SEMUA_UNIT);
        k.createStatement().executeUpdate("delete from trackersql where sqle like '%DOBEL CEK OBAT%obat=" + OBAT_VERIF + "'");
        k.createStatement().executeUpdate("delete from detail_pemberian_obat where no_faktur='UJILEMBAR'");
        k.createStatement().executeUpdate("delete from returpasien where no_faktur='UJILEMBAR'");
        if (!nikUji.isEmpty()) {
            k.createStatement().executeUpdate("delete from user where id_user=AES_ENCRYPT('" + nikUji + "','nur')");
        }
    }

    static String cari(String sql) throws Exception {
        try (ResultSet rs = k.createStatement().executeQuery(sql)) { return rs.next() && rs.getString(1) != null ? rs.getString(1) : ""; }
    }

    static int hitung(String sql) throws Exception { return Integer.parseInt(cari(sql)); }

    static Field fld(Class<?> c, String n) throws Exception { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; }
    static Object get(Object o, String n) throws Exception { return fld(o.getClass(), n).get(o); }
    static void set(Object o, String n, Object v) throws Exception { fld(o.getClass(), n).set(o, v); }
    static String nzs(String v) { return v == null ? "" : v; }
    static Object getF(Object o, String n) throws Exception { return fld(o.getClass(), n).get(o); }
    static void setF(Object o, String n, Object v) throws Exception { fld(o.getClass(), n).set(o, v); }

    static Object panggil(Object o, String n, Object... arg) throws Exception {
        for (Method m : o.getClass().getDeclaredMethods()) {
            if (m.getName().equals(n) && m.getParameterCount() == arg.length) { m.setAccessible(true); return m.invoke(o, arg); }
        }
        throw new NoSuchMethodException(n);
    }
}
