package rekammedis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Akses data Partograf versi WEB (tabel partograf_identitas, partograf_kala12) dari Java.
 * Tidak mengubah struktur database; aturan mengikuti webapps/partograf/partograf_api.php dan lembar1.php:
 *  - identitas: satu baris per no_rawat (upsert), waktu mulai = tanggal + jam identitas;
 *  - kala12: kunci (no_rawat, tgl_perawatan, jam_rawat); simpan = INSERT bila belum ada, bila sudah ada
 *    hanya kolom yang terisi yang diubah (kolom kosong tidak menimpa nilai lama);
 *  - penurunan_kepala bawaan '0' saat baris baru dibuat.
 */
public final class PartografWebDao {

    private PartografWebDao() {}

    /** Kolom observasi partograf_kala12 yang dikelola form (di luar kunci waktu & nip). */
    public static final String[] KOLOM_KALA12 = {
        "pembukaan_serviks", "penurunan_kepala", "djj", "air_ketuban", "moulage", "kontraksi_freq", "kontraksi_durasi",
        "tensi", "nadi", "suhu", "protein_urin", "aseton", "volume_urin", "oksitosin", "oksitosin_tetes",
        "obat_lain", "cairan_iv", "catatan_kala12"
    };

    public static class Pasien {
        public String noRM = "", nama = "", tglLahir = "", umur = "";
    }

    public static class Identitas {
        public String id = "", tanggal = "", jam = "", nip = "", mulesSejak = "", ketubanPecah = "", catatan = "";
        /** waktu mulai (yyyy-MM-dd HH:mm:ss) atau "" */
        public String waktuMulai() { return tanggal.isEmpty() ? "" : tanggal + " " + (jam.isEmpty() ? "00:00:00" : jam); }
    }

    private static String s(String v) { return v == null ? "" : v; }

    public static Pasien pasien(Connection k, String noRawat) throws Exception {
        try (PreparedStatement ps = k.prepareStatement(
                "select p.no_rkm_medis,p.nm_pasien,date_format(p.tgl_lahir,'%d-%m-%Y'),timestampdiff(year,p.tgl_lahir,curdate()) " +
                "from reg_periksa rp inner join pasien p on rp.no_rkm_medis=p.no_rkm_medis where rp.no_rawat=? limit 1")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Pasien p = new Pasien();
                p.noRM = s(rs.getString(1));
                p.nama = s(rs.getString(2));
                p.tglLahir = s(rs.getString(3));
                p.umur = s(rs.getString(4));
                return p;
            }
        }
    }

    public static String namaPetugas(Connection k, String nip) {
        if (nip == null || nip.trim().isEmpty()) return "";
        try (PreparedStatement ps = k.prepareStatement("select nama from petugas where nip=? limit 1")) {
            ps.setString(1, nip.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? s(rs.getString(1)) : "";
            }
        } catch (Exception e) {
            return "";
        }
    }

    /** Identitas terbaru (sama dengan web: order tanggal desc, jam desc). null bila belum ada. */
    public static Identitas identitas(Connection k, String noRawat) throws Exception {
        try (PreparedStatement ps = k.prepareStatement(
                "select id,date_format(tanggal,'%Y-%m-%d'),time_format(jam,'%H:%i:%s'),nip,mules_sejak,pecah_ketuban_sejak,catatan " +
                "from partograf_identitas where no_rawat=? order by tanggal desc,jam desc limit 1")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Identitas i = new Identitas();
                i.id = s(rs.getString(1));
                i.tanggal = s(rs.getString(2));
                i.jam = s(rs.getString(3));
                i.nip = s(rs.getString(4));
                i.mulesSejak = s(rs.getString(5));
                i.ketubanPecah = s(rs.getString(6));
                i.catatan = s(rs.getString(7));
                return i;
            }
        }
    }

    /**
     * Semua baris kala12 (urut tanggal, jam). Tiap baris: kolom tabel sebagai String + "tgl_jam" (java.util.Date),
     * "tgl" (yyyy-MM-dd), "jam" (HH:mm:ss), "nama_petugas".
     */
    public static List<Map<String, Object>> kala12(Connection k, String noRawat) throws Exception {
        List<Map<String, Object>> hasil = new ArrayList<>();
        try (PreparedStatement ps = k.prepareStatement(
                "select pk.*,date_format(pk.tgl_perawatan,'%Y-%m-%d') as tgl_s,time_format(pk.jam_rawat,'%H:%i:%s') as jam_s," +
                "ifnull(pt.nama,pk.nip) as nama_petugas from partograf_kala12 pk left join petugas pt on pk.nip=pt.nip " +
                "where pk.no_rawat=? order by pk.tgl_perawatan,pk.jam_rawat")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> r = new LinkedHashMap<>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        String nama = md.getColumnLabel(i);
                        if (nama.equals("tgl_perawatan") || nama.equals("jam_rawat")) continue;
                        r.put(nama, s(rs.getString(i)));
                    }
                    String tgl = (String) r.get("tgl_s"), jam = (String) r.get("jam_s");
                    r.put("tgl", tgl);
                    r.put("jam", jam);
                    r.put("tgl_jam", Timestamp.valueOf(tgl + " " + jam));
                    hasil.add(r);
                }
            }
        }
        return hasil;
    }

    /** Waktu mulai grafik: identitas bila ada, bila tidak baris kala12 pertama (aturan lembar1.php). */
    public static java.util.Date waktuMulai(Identitas i, List<Map<String, Object>> baris) {
        if (i != null && !i.tanggal.isEmpty()) return Timestamp.valueOf(i.waktuMulai());
        if (!baris.isEmpty()) return (java.util.Date) baris.get(0).get("tgl_jam");
        return null;
    }

    /** true bila nip boleh mengedit: belum ada pemilik, atau nip = pemilik identitas. */
    public static boolean bolehEdit(Identitas i, String nip) {
        if (i == null || i.nip.isEmpty()) return true;
        if (nip == null || nip.trim().isEmpty()) return true;   // sama dengan web: !empty($nip) && beda => tolak
        return i.nip.equals(nip.trim());
    }

    private static String nullKosong(String v) { return v == null || v.trim().isEmpty() ? null : v.trim(); }

    /** upsert_identitas: bila ada, hapus duplikat lain lalu ubah; bila belum, sisipkan. */
    public static void upsertIdentitas(Connection k, String noRawat, String tanggal, String jam, String nip,
            String mules, String ketuban, String catatan) throws Exception {
        String idAda = null;
        try (PreparedStatement ps = k.prepareStatement(
                "select id from partograf_identitas where no_rawat=? order by tanggal desc,jam desc limit 1")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) idAda = rs.getString(1);
            }
        }
        if (idAda != null) {
            try (PreparedStatement ps = k.prepareStatement("delete from partograf_identitas where no_rawat=? and id<>?")) {
                ps.setString(1, noRawat);
                ps.setString(2, idAda);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = k.prepareStatement(
                    "update partograf_identitas set tanggal=?,jam=?,nip=?,mules_sejak=?,pecah_ketuban_sejak=?,catatan=? where id=?")) {
                ps.setString(1, tanggal);
                ps.setString(2, jam);
                ps.setString(3, nip);
                ps.setString(4, nullKosong(mules));
                ps.setString(5, nullKosong(ketuban));
                ps.setString(6, s(catatan));
                ps.setString(7, idAda);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = k.prepareStatement(
                    "insert into partograf_identitas (no_rawat,tanggal,jam,nip,mules_sejak,pecah_ketuban_sejak,catatan) values (?,?,?,?,?,?,?)")) {
                ps.setString(1, noRawat);
                ps.setString(2, tanggal);
                ps.setString(3, jam);
                ps.setString(4, nip);
                ps.setString(5, nullKosong(mules));
                ps.setString(6, nullKosong(ketuban));
                ps.setString(7, s(catatan));
                ps.executeUpdate();
            }
        }
    }

    /**
     * simpan_kala12. cols = kolom => nilai (kolom yang tidak dikirim / kosong tidak mengubah baris yang sudah ada).
     * @return true bila baris baru dibuat, false bila baris lama diubah.
     */
    public static boolean simpanKala12(Connection k, String noRawat, String tgl, String jam, String nip,
            Map<String, String> cols) throws Exception {
        boolean ada;
        try (PreparedStatement ps = k.prepareStatement(
                "select id from partograf_kala12 where no_rawat=? and tgl_perawatan=? and jam_rawat=?")) {
            ps.setString(1, noRawat);
            ps.setString(2, tgl);
            ps.setString(3, jam);
            try (ResultSet rs = ps.executeQuery()) {
                ada = rs.next();
            }
        }
        if (ada) {
            StringBuilder set = new StringBuilder();
            List<String> nilai = new ArrayList<>();
            for (String c : KOLOM_KALA12) {
                String v = cols.get(c);
                if (v != null && !v.trim().isEmpty()) {
                    if (set.length() > 0) set.append(',');
                    set.append(c).append("=?");
                    nilai.add(v.trim());
                }
            }
            if (set.length() == 0) throw new Exception("Tidak ada data yang akan diupdate");
            set.append(",nip=?");
            nilai.add(nip);
            try (PreparedStatement ps = k.prepareStatement("update partograf_kala12 set " + set
                    + " where no_rawat=? and tgl_perawatan=? and jam_rawat=?")) {
                int i = 1;
                for (String v : nilai) ps.setString(i++, v);
                ps.setString(i++, noRawat);
                ps.setString(i++, tgl);
                ps.setString(i, jam);
                ps.executeUpdate();
            }
            return false;
        }
        StringBuilder kol = new StringBuilder("no_rawat,tgl_perawatan,jam_rawat"), tanya = new StringBuilder("?,?,?");
        List<String> nilai = new ArrayList<>();
        nilai.add(noRawat);
        nilai.add(tgl);
        nilai.add(jam);
        for (String c : KOLOM_KALA12) {
            String v = cols.get(c);
            kol.append(',').append(c);
            tanya.append(",?");
            nilai.add(v == null || v.trim().isEmpty() ? (c.equals("penurunan_kepala") ? "0" : "") : v.trim());
        }
        kol.append(",nip");
        tanya.append(",?");
        nilai.add(nip);
        try (PreparedStatement ps = k.prepareStatement("insert into partograf_kala12 (" + kol + ") values (" + tanya + ")")) {
            int i = 1;
            for (String v : nilai) ps.setString(i++, v);
            ps.executeUpdate();
        }
        return true;
    }

    /**
     * Ubah baris kala12 yang sudah ada: kolom di cols diisi TEGAS (termasuk '' untuk mengosongkan isian opsional).
     * Dipakai tombol Edit per parameter; baris harus sudah ada.
     */
    public static void ubahKala12(Connection k, String noRawat, String tgl, String jam, String nip,
            Map<String, String> cols) throws Exception {
        StringBuilder set = new StringBuilder();
        List<String> nilai = new ArrayList<>();
        for (Map.Entry<String, String> e : cols.entrySet()) {
            if (set.length() > 0) set.append(',');
            set.append(e.getKey()).append("=?");
            nilai.add(e.getValue() == null ? "" : e.getValue().trim());
        }
        if (set.length() == 0) throw new Exception("Tidak ada data yang akan diupdate");
        set.append(",nip=?");
        nilai.add(nip);
        try (PreparedStatement ps = k.prepareStatement("update partograf_kala12 set " + set
                + " where no_rawat=? and tgl_perawatan=? and jam_rawat=?")) {
            int i = 1;
            for (String v : nilai) ps.setString(i++, v);
            ps.setString(i++, noRawat);
            ps.setString(i++, tgl);
            ps.setString(i, jam);
            if (ps.executeUpdate() == 0) throw new Exception("data pada waktu tersebut tidak ditemukan, muat ulang data");
        }
    }

    /**
     * Kosongkan hanya kolom milik satu parameter pada satu waktu (parameter lain di jam yang sama tetap).
     * Bila setelah itu seluruh kolom data kosong, baris dihapus (aturan hapus_catatan_kala12 di web).
     * @return true bila barisnya ikut terhapus.
     */
    public static boolean kosongkanKolom(Connection k, String noRawat, String tgl, String jam, String[] kolom) throws Exception {
        StringBuilder set = new StringBuilder();
        for (String c : kolom) {
            if (set.length() > 0) set.append(',');
            set.append(c).append("=NULL");   // sama dengan hapus_data_kala12 (produksi)
        }
        try (PreparedStatement ps = k.prepareStatement("update partograf_kala12 set " + set
                + " where no_rawat=? and tgl_perawatan=? and jam_rawat=?")) {
            ps.setString(1, noRawat);
            ps.setString(2, tgl);
            ps.setString(3, jam);
            ps.executeUpdate();
        }
        boolean semuaKosong = true;
        try (PreparedStatement ps = k.prepareStatement("select * from partograf_kala12 where no_rawat=? and tgl_perawatan=? and jam_rawat=?")) {
            ps.setString(1, noRawat);
            ps.setString(2, tgl);
            ps.setString(3, jam);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return true;
                for (String c : KOLOM_KALA12) {
                    String v = s(rs.getString(c)).trim();
                    boolean kosong = v.isEmpty() || (c.equals("penurunan_kepala") && v.equals("0"))
                            || (c.equals("tensi") && v.equals("0/0")) || (c.equals("nadi") && v.equals("0"));
                    if (!kosong) { semuaKosong = false; break; }
                }
            }
        }
        if (semuaKosong) {
            hapusKala12(k, noRawat, tgl, jam);
            return true;
        }
        return false;
    }

    // ================= Lembar 2: catatan persalinan & kala IV =================

    /** Kolom partograf_catatan_persalinan yang diisi form (urutan = buildCatatanParams di partograf_api.php, tanpa nip). */
    public static final String[] KOLOM_CATATAN = {
        "gravida", "para", "abortus", "garis_waspada", "masalah_kala1", "penatalaksanaan_kala1", "hasil_kala1",
        "episiotomi", "indikasi_episiotomi", "pendamping", "gawat_janin", "tindakan_gawat_janin", "distosia_bahu",
        "tindakan_distosia", "masalah_kala2", "penatalaksanaan_kala2", "hasil_kala2", "lama_kala3", "oksitosin_100",
        "waktu_oksitosin_100", "alasan_tidak_oksitosin_100", "oksitosin_lain", "alasan_tidak_oksitosin_lain",
        "penegang_tali", "alasan_tidak_penegang", "masase_fundus", "alasan_tidak_masase", "plasenta_lengkap",
        "tindakan_plasenta_tidak_lengkap", "plasenta_tidak_lahir_30", "tindakan_plasenta_tidak_lahir", "laserasi",
        "lokasi_laserasi", "derajat_laserasi", "atonia_uteri", "tindakan_atonia", "jumlah_perdarahan", "masalah_kala3",
        "penatalaksanaan_kala3", "hasil_kala3", "berat_badan_bayi", "panjang_badan_bayi", "jenis_kelamin_bayi",
        "penilaian_bayi", "bayi_lahir", "tindakan_bayi", "tindakan_asfiksia", "tindakan_asfiksia_lain", "cacat_bawaan",
        "hipotermi_tindakan", "pemberian_asi", "waktu_pemberian_asi", "alasan_tidak_asi", "masalah_lain_bayi",
        "hasilnya_bayi", "masalah_kala4", "penatalaksanaan_kala4", "hasilnya_kala4", "catatan_rujukan_kala",
        "alasan_merujuk", "tempat_merujuk", "pendamping_saat_merujuk", "tempat_persalinan", "alamat_tempat_bersalin",
        "lingkar_kepala"
    };

    /** Kolom partograf_observasi_kala4 per baris. */
    public static final String[] KOLOM_KALA4 = {
        "tekanan_darah", "nadi", "suhu", "tfu", "kontraksi_uterus", "kandung_kemih", "perdarahan"
    };

    /**
     * Catatan persalinan terbaru (order tanggal desc, jam desc) sebagai kolom => nilai String, ditambah
     * "id", "tgl" (yyyy-MM-dd), "jam_s" (HH:mm:ss), "nama_petugas". null bila belum ada.
     */
    public static Map<String, String> catatan(Connection k, String noRawat) throws Exception {
        try (PreparedStatement ps = k.prepareStatement(
                "select cp.*,date_format(cp.tanggal,'%Y-%m-%d') as tgl_s,time_format(cp.jam,'%H:%i:%s') as jam_s," +
                "coalesce(pt.nama,cp.nip,'') as nama_petugas from partograf_catatan_persalinan cp " +
                "left join petugas pt on cp.nip=pt.nip where cp.no_rawat=? order by cp.tanggal desc,cp.jam desc limit 1")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Map<String, String> r = new LinkedHashMap<>();
                ResultSetMetaData md = rs.getMetaData();
                for (int i = 1; i <= md.getColumnCount(); i++) r.put(md.getColumnLabel(i), s(rs.getString(i)));
                r.put("tgl", r.get("tgl_s"));
                return r;
            }
        }
    }

    /**
     * Simpan catatan persalinan. idLama == null -> INSERT; selain itu UPDATE baris tersebut (tanggal ikut diubah).
     * gravida/para/abortus/lingkar_kepala kosong disimpan NULL, kolom lain disimpan apa adanya (kosong = '').
     */
    public static void simpanCatatan(Connection k, String noRawat, String idLama, String tanggal, String jam, String nip,
            Map<String, String> cols) throws Exception {
        if (idLama == null) {
            StringBuilder kol = new StringBuilder("no_rawat,tanggal,jam,nip"), tanya = new StringBuilder("?,?,?,?");
            for (String c : KOLOM_CATATAN) { kol.append(',').append(c); tanya.append(",?"); }
            try (PreparedStatement ps = k.prepareStatement("insert into partograf_catatan_persalinan (" + kol + ") values (" + tanya + ")")) {
                int i = 1;
                ps.setString(i++, noRawat);
                ps.setString(i++, tanggal);
                ps.setString(i++, jam);
                ps.setString(i++, nip);
                for (String c : KOLOM_CATATAN) isiParam(ps, i++, c, cols.get(c));
                ps.executeUpdate();
            }
        } else {
            StringBuilder set = new StringBuilder("tanggal=?,jam=?,nip=?");
            for (String c : KOLOM_CATATAN) set.append(',').append(c).append("=?");
            try (PreparedStatement ps = k.prepareStatement("update partograf_catatan_persalinan set " + set + " where id=? and no_rawat=?")) {
                int i = 1;
                ps.setString(i++, tanggal);
                ps.setString(i++, jam);
                ps.setString(i++, nip);
                for (String c : KOLOM_CATATAN) isiParam(ps, i++, c, cols.get(c));
                ps.setString(i++, idLama);
                ps.setString(i, noRawat);
                ps.executeUpdate();
            }
        }
    }

    private static void isiParam(PreparedStatement ps, int i, String kolom, String v) throws Exception {
        String t = v == null ? "" : v.trim();
        boolean angka = kolom.equals("gravida") || kolom.equals("para") || kolom.equals("abortus") || kolom.equals("lingkar_kepala");
        if (angka) {
            if (t.isEmpty()) { ps.setObject(i, null); return; }
            if (kolom.equals("lingkar_kepala")) ps.setDouble(i, Double.parseDouble(t.replace(',', '.')));
            else ps.setInt(i, (int) Double.parseDouble(t.replace(',', '.')));
        } else {
            ps.setString(i, t);
        }
    }

    /** Hapus seluruh catatan persalinan + pemantauan kala IV pasien (sama dengan hapus_catatan_persalinan). */
    public static void hapusCatatan(Connection k, String noRawat) throws Exception {
        try (PreparedStatement ps = k.prepareStatement("delete from partograf_catatan_persalinan where no_rawat=?")) {
            ps.setString(1, noRawat);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = k.prepareStatement("delete from partograf_observasi_kala4 where no_rawat=?")) {
            ps.setString(1, noRawat);
            ps.executeUpdate();
        }
    }

    /** Baris pemantauan kala IV (urut tanggal, jam, jam_ke): kolom KOLOM_KALA4 + "waktu" (HH:mm). */
    public static List<Map<String, String>> kala4(Connection k, String noRawat) throws Exception {
        List<Map<String, String>> hasil = new ArrayList<>();
        try (PreparedStatement ps = k.prepareStatement(
                "select time_format(jam,'%H:%i') as waktu,tekanan_darah,nadi,suhu,tfu,kontraksi_uterus,kandung_kemih,perdarahan " +
                // urut jam_ke lalu id (urutan isian), bukan jam: pemantauan yang melewati tengah malam (23:50 -> 00:05) tetap berurutan
                "from partograf_observasi_kala4 where no_rawat=? order by cast(jam_ke as unsigned),id")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> r = new LinkedHashMap<>();
                    r.put("waktu", s(rs.getString("waktu")));
                    for (String c : KOLOM_KALA4) r.put(c, s(rs.getString(c)));
                    hasil.add(r);
                }
            }
        }
        return hasil;
    }

    /**
     * Simpan seluruh baris kala IV (jam_ke = urutan 1..n, tanggal = tanggal persalinan, jam = waktu baris atau jamBawaan).
     * Dalam satu transaksi: baris lama pasien dihapus lalu disisipkan ulang, sehingga tidak ada baris sisa
     * saat baris dihapus/diurut ulang.
     */
    public static void simpanKala4(Connection k, String noRawat, String tanggal, String jamBawaan, String nip,
            List<Map<String, String>> baris) throws Exception {
        boolean autoLama = k.getAutoCommit();
        k.setAutoCommit(false);
        try {
            try (PreparedStatement ps = k.prepareStatement("delete from partograf_observasi_kala4 where no_rawat=?")) {
                ps.setString(1, noRawat);
                ps.executeUpdate();
            }
            int n = 1;
            java.time.LocalDate tglBaris = java.time.LocalDate.parse(tanggal);
            String wSebelum = "";
            try (PreparedStatement ps = k.prepareStatement(
                    "insert into partograf_observasi_kala4 (no_rawat,tanggal,jam,jam_ke,tekanan_darah,nadi,suhu,tfu,kontraksi_uterus," +
                    "kandung_kemih,perdarahan,nip) values (?,?,?,?,?,?,?,?,?,?,?,?)")) {
                for (Map<String, String> r : baris) {
                    String w = s(r.get("waktu")).trim();
                    // [juli] jam mundur dari baris sebelumnya (mis. 23:50 -> 00:05) = sudah lewat tengah malam: tanggal +1
                    if (w.length() >= 5 && wSebelum.length() >= 5 && w.substring(0, 5).compareTo(wSebelum.substring(0, 5)) < 0) tglBaris = tglBaris.plusDays(1);
                    if (!w.isEmpty()) wSebelum = w;
                    ps.setString(1, noRawat);
                    ps.setString(2, tglBaris.toString());
                    ps.setString(3, w.isEmpty() ? jamBawaan : (w.length() == 5 ? w + ":00" : w));
                    ps.setString(4, String.valueOf(n++));
                    int c = 5;
                    for (String kol : KOLOM_KALA4) ps.setString(c++, s(r.get(kol)).trim());
                    ps.setString(c, nip);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            k.commit();
        } catch (Exception e) {
            try { k.rollback(); } catch (Exception ex) { }
            throw e;
        } finally {
            try { k.setAutoCommit(autoLama); } catch (Exception ex) { }
        }
    }

    /** Hapus satu baris waktu (semua parameter pada jam itu). */
    public static void hapusKala12(Connection k, String noRawat, String tgl, String jam) throws Exception {
        try (PreparedStatement ps = k.prepareStatement(
                "delete from partograf_kala12 where no_rawat=? and tgl_perawatan=? and jam_rawat=?")) {
            ps.setString(1, noRawat);
            ps.setString(2, tgl);
            ps.setString(3, jam);
            ps.executeUpdate();
        }
    }
}
