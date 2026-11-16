/*
  Cek Kelanjutan Episode Of Care Satu Sehat

  Kunci episode = PASIEN + TIPE (mis. satu kehamilan untuk ANC), sesuai
  playbook SATUSEHAT: episode dibuat sekali di kunjungan pertama, kunjungan
  berikutnya memakai episode "active" yang sama. Sebelumnya kuncinya
  no_kartu + no_rujukan BPJS - itu salah karena rujukan berganti tiap ~90
  hari (satu kehamilan jadi 2-3 episode) dan pasien umum selalu dibuatkan
  episode baru tiap kunjungan.

  Kelas ini cuma melihat data LOKAL (tanpa panggilan ke Satu Sehat) supaya
  aman dipanggil dari layar RawatJalan/Kasir. Pengecekan ke server Satu
  Sehat (episode milik faskes lain, episode sudah ditutup faskes lain)
  dilakukan di SatuSehatEpisodeOfCareService.
  By Khanza HMS
 */
package bridging;

import fungsi.koneksiDB;
import fungsi.sekuel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 *
 * @author khikiit
 */
public class SatuSehatCekKelanjutanEpisode {

    /** Batas maksimal kehamilan menurut playbook ANC: 44 minggu (308 hari) dari HPHT. */
    public static final int BATAS_HARI_KEHAMILAN = 308;

    public static class ContinuationInfo {
        public String noRawatAsal = "";
        public String kodeEpisode = "";
        public String idEpisodeOfCare = "";
    }

    private final Connection koneksi = koneksiDB.condb();
    private final sekuel Sequel = new sekuel();

    /**
     * Titik masuk dari RawatJalan/Kasir: kalau kunjungan ini kelanjutan
     * episode lokal yang masih aktif (pasien + tipe sama), langsung
     * ditautkan. Tidak ada dialog lagi - penutupan episode ditentukan dari
     * kejadian akhir (persalinan/abortus/hilang pemantauan) di form
     * SatuSehatKirimEpisodeOfCare, bukan ditebak per kunjungan.
     *
     * Return true kalau sudah tertaut ke episode yang ada.
     */
    public boolean prosesKelanjutan(String noRawatBaru) {
        if (!Sequel.cariIsi("select id_episodeofcare from satu_sehat_episodeofcare_v2 where no_rawat=? limit 1",
                noRawatBaru).isEmpty()) {
            return true;
        }
        ContinuationInfo info = cek(noRawatBaru);
        if (info == null) {
            return false;
        }
        simpanKelanjutan(noRawatBaru, info.kodeEpisode, info.idEpisodeOfCare);
        return true;
    }

    /**
     * Tentukan tipe episode kunjungan ini. Untuk sementara KHUSUS ANC:
     * diagnosa yang dimapping ke ANC (satu_sehat_mapping_diagnosa_episode),
     * atau kunjungan di poli ANC - apa pun diagnosanya. Kontrol hamil sering
     * berdiagnosa utama anemia/ISK/hipertensi (bukan bab O/Z3x) tapi tetap
     * kunjungan ANC yang harus masuk episode kehamilan yang sama.
     *
     * Tipe lain (HIV, TB, dll) belum dikirim: kode di
     * satu_sehat_ref_episodeofcare_type untuk tipe-tipe itu belum sesuai
     * terminologi Kemkes.
     *
     * Return "" kalau kunjungan ini tidak butuh EpisodeOfCare.
     */
    public String tentukanTipe(String noRawat) {
        String kode = Sequel.cariIsi(
                "select map.kode_episode from diagnosa_pasien dp " +
                "inner join satu_sehat_mapping_diagnosa_episode map on map.kd_penyakit=dp.kd_penyakit " +
                "where dp.no_rawat=? and map.kode_episode='ANC' limit 1",
                noRawat);
        if (!kode.isEmpty()) {
            return kode;
        }
        String namaPoli = Sequel.cariIsi(
                "select poliklinik.nm_poli from reg_periksa " +
                "inner join poliklinik on poliklinik.kd_poli=reg_periksa.kd_poli " +
                "where reg_periksa.no_rawat=?",
                noRawat);
        if (namaPoli.toLowerCase().contains("anc")) {
            return "ANC";
        }
        return "";
    }

    /**
     * HPHT kehamilan yang sedang berjalan pada kunjungan ini (yyyy-MM-dd),
     * return "" kalau tidak ada. Sumber, berurutan:
     *   1. asesmen keperawatan kebidanan (hpht terstruktur);
     *   2. HTA (hari taksiran aterm = HPL) di hasil USG kebidanan, HPHT =
     *      HPL - 280 hari. Di poli yang tidak memakai asesmen keperawatan
     *      kandungan, HTA satu-satunya data terstruktur-ish tentang
     *      kehamilan. Isinya teks bebas (lihat parseHPL), jadi bisa
     *      perkiraan kalau dokter hanya menulis bulan/tahun.
     */
    public String hpht(String noRawat) {
        String dariAsesmen = hphtDariAsesmen(noRawat);
        if (!dariAsesmen.isEmpty()) {
            return dariAsesmen;
        }
        return hphtDariUSG(noRawat);
    }

    /**
     * HPHT dari HTA USG kebidanan pasien yang sama. Dipakai USG paling awal
     * (taksiran paling akurat) yang hasilnya masuk akal untuk kunjungan ini:
     * HPHT tidak boleh setelah tanggal kunjungan dan tidak boleh lebih dari
     * 308 hari sebelumnya (kalau tidak, itu HPL kehamilan lain).
     * Urutan memakai tanggal registrasi kunjungan USG, bukan kolom
     * hasil_pemeriksaan_usg.tanggal (waktu input, bisa jauh setelah kunjungan).
     */
    public String hphtDariUSG(String noRawat) {
        String tglKunjungan = Sequel.cariIsi(
                "select date_format(tgl_registrasi,'%Y-%m-%d') from reg_periksa where no_rawat=?", noRawat);
        if (tglKunjungan.isEmpty()) {
            return "";
        }
        LocalDate kunjungan = LocalDate.parse(tglKunjungan);
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select u.hta, u.usia_kehamilan, date_format(rp.tgl_registrasi,'%Y-%m-%d') as tgl_usg " +
                "from hasil_pemeriksaan_usg u " +
                "inner join reg_periksa rp on rp.no_rawat=u.no_rawat " +
                "inner join reg_periksa ini on ini.no_rawat=? " +
                "where rp.no_rkm_medis=ini.no_rkm_medis and rp.tgl_registrasi<=ini.tgl_registrasi " +
                "order by rp.tgl_registrasi asc, rp.jam_reg asc")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Tiga kandidat per USG, dari yang paling tepat:
                    //  A. HTA berupa tanggal lengkap  -> HPHT = HPL - 280
                    //  B. usia kehamilan ("33 w 3 d") -> HPHT = tgl USG - usia
                    //  C. HTA hanya bulan/tahun       -> HPHT = HPL(tgl 15) - 280 (perkiraan)
                    // Usia kehamilan lebih diutamakan daripada HTA bulan-saja karena tanggal
                    // USG-nya pasti, sedangkan "april 2026" bisa meleset ~2 minggu.
                    LocalDate hphtA = null, hphtB = null, hphtC = null;
                    HPL hpl = bacaHPL(rs.getString("hta"));
                    if (hpl != null) {
                        if (hpl.pasti) {
                            hphtA = hpl.tanggal.minusDays(280);
                        } else {
                            hphtC = hpl.tanggal.minusDays(280);
                        }
                    }
                    int usiaHari = parseUsiaKehamilanHari(rs.getString("usia_kehamilan"));
                    if (usiaHari > 0 && rs.getString("tgl_usg") != null) {
                        hphtB = LocalDate.parse(rs.getString("tgl_usg")).minusDays(usiaHari);
                    }
                    if (hphtA != null && hphtB != null && Math.abs(ChronoUnit.DAYS.between(hphtA, hphtB)) > 14) {
                        System.out.println("Notif hphtDariUSG : HTA dan usia kehamilan selisih >14 hari (no_rawat " + noRawat + "), dipakai HTA");
                    }
                    for (LocalDate hpht : new LocalDate[]{hphtA, hphtB, hphtC}) {
                        if (hpht != null && !hpht.isAfter(kunjungan) && hpht.isAfter(kunjungan.minusDays(BATAS_HARI_KEHAMILAN))) {
                            return hpht.toString();
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif hphtDariUSG : " + e);
        }
        return "";
    }

    private static final java.util.Map<String, Integer> BULAN = new java.util.HashMap<>();
    static {
        String[][] b = {{"jan","1"},{"feb","2"},{"mar","3"},{"apr","4"},{"mei","5"},{"may","5"},{"jun","6"},
            {"jul","7"},{"agu","8"},{"agt","8"},{"aug","8"},{"sep","9"},{"okt","10"},{"oct","10"},
            {"nov","11"},{"des","12"},{"dec","12"}};
        for (String[] x : b) {
            BULAN.put(x[0], Integer.parseInt(x[1]));
        }
    }

    /**
     * Baca isian HTA (teks bebas) jadi tanggal HPL. Mengerti:
     *   "28 Juli 2026", "05 januari 2026" (tanggal pasti);
     *   "15-03-2027", "15/03/2027", "2027-03-15";
     *   "april 2026" (tanggal 15 - perkiraan);
     *   "awal/pertengahan/akhir november 2025" (tanggal 5/15/25 - perkiraan).
     * Return null kalau kosong/"-"/tidak terbaca (mis. tanpa tahun).
     */
    public static LocalDate parseHPL(String teks) {
        HPL h = bacaHPL(teks);
        return h == null ? null : h.tanggal;
    }

    /** Hasil baca HTA: tanggal HPL dan apakah isiannya tanggal lengkap (pasti) atau perkiraan. */
    public static class HPL {
        public final LocalDate tanggal;
        public final boolean pasti;
        HPL(LocalDate tanggal, boolean pasti) {
            this.tanggal = tanggal;
            this.pasti = pasti;
        }
    }

    /**
     * Usia kehamilan dalam hari dari isian teks USG: "33 w 3 d", "33w3d",
     * "33 minggu 3 hari", "33 mgg", "33+3". Return -1 kalau tidak terbaca
     * atau di luar 4-44 minggu.
     */
    public static int parseUsiaKehamilanHari(String teks) {
        if (teks == null) {
            return -1;
        }
        String t = teks.trim().toLowerCase();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "^(\\d{1,2})\\s*(?:w|wk|mgg|minggu|weeks?)\\s*(?:(\\d)\\s*(?:d|hr|hari|days?)?)?$").matcher(t);
        if (!m.matches()) {
            m = java.util.regex.Pattern.compile("^(\\d{1,2})\\s*\\+\\s*(\\d)$").matcher(t);
            if (!m.matches()) {
                return -1;
            }
        }
        int minggu = Integer.parseInt(m.group(1));
        int hari = m.group(2) == null ? 0 : Integer.parseInt(m.group(2));
        if (minggu < 4 || minggu > 44 || hari > 6) {
            return -1;
        }
        return minggu * 7 + hari;
    }

    private static HPL bacaHPL(String teks) {
        if (teks == null) {
            return null;
        }
        String t = teks.trim().toLowerCase();
        if (t.isEmpty() || t.equals("-")) {
            return null;
        }
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{4})$").matcher(t);
            if (m.matches()) {
                return new HPL(LocalDate.of(Integer.parseInt(m.group(3)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1))), true);
            }
            m = java.util.regex.Pattern.compile("^(\\d{4})-(\\d{1,2})-(\\d{1,2})$").matcher(t);
            if (m.matches()) {
                return new HPL(LocalDate.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))), true);
            }

            Integer bulan = null, tahun = null, hari = null;
            int hariModifier = 15;
            for (String kata : t.split("[^a-z0-9]+")) {
                if (kata.isEmpty()) {
                    continue;
                }
                if (kata.matches("\\d{4}")) {
                    tahun = Integer.parseInt(kata);
                } else if (kata.matches("\\d{1,2}")) {
                    hari = Integer.parseInt(kata);
                } else if (kata.equals("awal")) {
                    hariModifier = 5;
                } else if (kata.equals("akhir")) {
                    hariModifier = 25;
                } else if (kata.length() >= 3 && BULAN.containsKey(kata.substring(0, 3)) && bulan == null) {
                    bulan = BULAN.get(kata.substring(0, 3));
                }
            }
            if (bulan == null || tahun == null) {
                return null;
            }
            LocalDate awalBulan = LocalDate.of(tahun, bulan, 1);
            int hariFinal = hari != null ? hari : hariModifier;
            return new HPL(awalBulan.withDayOfMonth(Math.min(hariFinal, awalBulan.lengthOfMonth())), hari != null);
        } catch (Exception e) {
            return null;
        }
    }

    private String hphtDariAsesmen(String noRawat) {
        return Sequel.cariIsi(
                "select date_format(pak.hpht,'%Y-%m-%d') from penilaian_awal_keperawatan_kebidanan pak " +
                "inner join reg_periksa rp on rp.no_rawat=pak.no_rawat " +
                "inner join reg_periksa ini on ini.no_rawat=? " +
                "where rp.no_rkm_medis=ini.no_rkm_medis and rp.tgl_registrasi<=ini.tgl_registrasi " +
                "and pak.hpht is not null and pak.hpht<=ini.tgl_registrasi " +
                "and pak.hpht>date_sub(ini.tgl_registrasi, interval " + BATAS_HARI_KEHAMILAN + " day) " +
                "order by rp.tgl_registrasi desc, rp.jam_reg desc limit 1",
                noRawat);
    }

    /**
     * Cari episode lokal yang masih aktif untuk pasien + tipe yang sama.
     * "Aktif" = ada baris pointer berstatus 'active' (baris kunjungan
     * sebelumnya berstatus 'linked'; 'finished' = ditandai final tapi
     * belum ditutup di server, 'closed' = sudah ditutup).
     *
     * Khusus ANC, episode yang awalnya (HPHT, atau kunjungan pertamanya
     * kalau HPHT tidak ada) sudah lewat 308 hari dianggap kehamilan lama
     * yang belum ditutup - tidak ditautkan, supaya kehamilan berikutnya
     * tidak masuk ke episode kehamilan sebelumnya.
     */
    public ContinuationInfo cek(String noRawatBaru) {
        String kodeEpisode = tentukanTipe(noRawatBaru);
        if (kodeEpisode.isEmpty()) {
            return null;
        }

        ContinuationInfo info = new ContinuationInfo();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select eoc.no_rawat, eoc.id_episodeofcare, " +
                "(select min(e2.tgl_mulai) from satu_sehat_episodeofcare_v2 e2 where e2.id_episodeofcare=eoc.id_episodeofcare) as awal_episode, " +
                "datediff(baru.tgl_registrasi, " +
                "  (select min(e2.tgl_mulai) from satu_sehat_episodeofcare_v2 e2 where e2.id_episodeofcare=eoc.id_episodeofcare)) as umur_hari " +
                "from satu_sehat_episodeofcare_v2 eoc " +
                "inner join reg_periksa rp on rp.no_rawat=eoc.no_rawat " +
                "inner join reg_periksa baru on baru.no_rawat=? " +
                "where rp.no_rkm_medis=baru.no_rkm_medis and eoc.tipe=? and eoc.status='active' " +
                "and eoc.no_rawat<>baru.no_rawat " +
                "and eoc.id_episodeofcare is not null and eoc.id_episodeofcare<>'' " +
                "order by rp.tgl_registrasi desc, rp.jam_reg desc limit 1")) {
            ps.setString(1, noRawatBaru);
            ps.setString(2, kodeEpisode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (kodeEpisode.equals("ANC")) {
                        int umurHari = rs.getInt("umur_hari");
                        String hphtIni = hpht(noRawatBaru);
                        if (!hphtIni.isEmpty()) {
                            // HPHT kunjungan ini lebih baru dari awal episode lama -> kehamilan berbeda
                            String awal = rs.getString("awal_episode");
                            if (awal != null && hphtIni.compareTo(awal) > 0) {
                                return null;
                            }
                        }
                        if (umurHari > BATAS_HARI_KEHAMILAN) {
                            return null;
                        }
                    }
                    info.noRawatAsal = rs.getString("no_rawat");
                    info.idEpisodeOfCare = rs.getString("id_episodeofcare");
                }
            }
        } catch (Exception e) {
            System.out.println("Notif CekKelanjutanEpisode (episode aktif) : " + e);
        }

        if (info.idEpisodeOfCare.isEmpty()) {
            return null;
        }
        info.kodeEpisode = kodeEpisode;
        return info;
    }

    /**
     * Tautkan no_rawat ini ke id_episodeofcare yang sudah ada. Baris ini
     * jadi pointer 'active', pointer 'active' sebelumnya diturunkan jadi
     * 'linked' - jadi selalu cuma satu baris 'active' per episode.
     */
    public void simpanKelanjutan(String noRawatBaru, String kodeEpisode, String idEpisodeOfCare) {
        String tglMulai = Sequel.cariIsi(
                "select date_format(tgl_registrasi,'%Y-%m-%d') from reg_periksa where no_rawat=?",
                noRawatBaru);
        Sequel.menyimpan("satu_sehat_episodeofcare_v2", "?,?,?,?,?,?", "EpisodeOfCare", 6, new String[]{
            noRawatBaru, kodeEpisode, tglMulai, idEpisodeOfCare, "active", null
        });
        try (PreparedStatement ps = koneksi.prepareStatement(
                "update satu_sehat_episodeofcare_v2 set status='linked' " +
                "where id_episodeofcare=? and no_rawat<>? and status='active'")) {
            ps.setString(1, idEpisodeOfCare);
            ps.setString(2, noRawatBaru);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Notif simpanKelanjutan (turunkan pointer lama) : " + e);
        }
    }

    /**
     * Tandai seluruh baris lokal satu episode sebagai sudah ditutup
     * ('closed') - dipakai setelah PATCH berhasil, atau kalau ternyata
     * episode sudah ditutup faskes lain di Satu Sehat.
     */
    public void tandaiClosed(String idEpisodeOfCare, String tglAkhir) {
        try (PreparedStatement ps = koneksi.prepareStatement(
                "update satu_sehat_episodeofcare_v2 set status='closed', tgl_akhir=? " +
                "where id_episodeofcare=? and status in ('active','finished')")) {
            ps.setString(1, tglAkhir == null || tglAkhir.isEmpty() ? null : tglAkhir);
            ps.setString(2, idEpisodeOfCare);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Notif tandaiClosed : " + e);
        }
    }
}
