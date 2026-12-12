package bridging.klaim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [juli] Akses tabel lokal klaim iDRG/INACBG. Semua query berparameter (PreparedStatement).
 *
 * Tahap A: status klaim, catatan klaim baru, data terkirim, coder, encounter, dan tabel baru
 * (setting/arsip/log) yang otomatis dilewati bila migrasi belum dijalankan.
 * Penyimpanan hasil grouping/final (idrg_*, inacbg_*) dipindahkan di Tahap C bersama handler-nya,
 * dengan format baris yang sama persis dengan form lama.
 */
public class KlaimRepo {

    private final Connection koneksi;
    private final Map<String, Boolean> cacheTabel = new HashMap<String, Boolean>();

    public KlaimRepo(Connection koneksi) {
        this.koneksi = koneksi;
    }

    /** Memakai koneksi bersama aplikasi. */
    public static KlaimRepo bawaan() {
        return new KlaimRepo(fungsi.koneksiDB.condb());
    }

    // ------------------------------------------------------------------ umum

    public boolean adaTabel(String nama) {
        Boolean v = cacheTabel.get(nama);
        if (v != null) return v;
        boolean ada = false;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select count(*) from information_schema.tables where table_schema=database() and table_name=?")) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                ada = rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.adaTabel : " + e);
        }
        cacheTabel.put(nama, ada);
        return ada;
    }

    /** Tabel migrasi_klaim_idrg_baru sudah ada semua. */
    public boolean migrasiTerpasang() {
        return adaTabel("idrg_klaim_tambahan") && adaTabel("idrg_klaim_persalinan")
                && adaTabel("inacbg_validasi_sitb") && adaTabel("idrg_klaim_log")
                && adaTabel("idrg_klaim_arsip") && adaTabel("idrg_klaim_setting");
    }

    private int hitung(String sql, String p1) {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, p1);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.hitung : " + e);
            return 0;
        }
    }

    private String isi(String sql, String p1) {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, p1);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String v = rs.getString(1);
                    return v == null ? "" : v;
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.isi : " + e);
        }
        return "";
    }

    private int ubah(String sql, String... p) {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setString(i + 1, p[i]);
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.ubah : " + e);
            return -1;
        }
    }

    // ------------------------------------------------------------------ status (§5)

    /** Status klaim dari 5 tabel lokal yang sama dengan tombolinacbg() form lama. */
    public KlaimStatus status(String noSep) {
        String sep = noSep == null ? "" : noSep.trim();
        boolean grouperIdrg = hitung("select count(*) from idrg_grouper where no_sep=?", sep) > 0;
        boolean finalIdrg = hitung("select count(*) from inacbg_idrg_final where no_sep=?", sep) > 0;
        boolean stage1 = hitung("select count(*) from inacbg_grouping_stage1 where no_sep=?", sep) > 0;
        boolean finalIna = hitung("select count(*) from inacbg_final where no_sep=?", sep) > 0;
        boolean finalKlaim = hitung("select count(*) from inacbg_grouping_final where no_sep=?", sep) > 0;
        String descIdrg = isi("select mdc_desc from idrg_grouper where no_sep=?", sep);
        String descIna = isi("select deskripsi from inacbg_grouping_stage1 where no_sep=?", sep);
        return new KlaimStatus(grouperIdrg, finalIdrg, stage1, finalIna, finalKlaim, descIdrg, descIna);
    }

    // ------------------------------------------------------------------ klaim baru & data terkirim

    public boolean adaKlaimBaru(String noSep) {
        return hitung("select count(*) from inacbg_klaim_baru where no_sep=?", noSep.trim()) > 0;
    }

    /** Simpan/perbarui id E-Klaim hasil new_claim (sama dengan klaimbaru() lama). */
    public boolean catatKlaimBaru(String noSep, String patientId, String admissionId, String hospitalAdmissionId) {
        String sep = noSep.trim();
        if (adaKlaimBaru(sep)) {
            return ubah("update inacbg_klaim_baru set patient_id=?,admission_id=?,hospital_admission_id=? where no_sep=?",
                    patientId, admissionId, hospitalAdmissionId, sep) >= 0;
        }
        return ubah("insert into inacbg_klaim_baru(no_sep,patient_id,admission_id,hospital_admission_id) values(?,?,?,?)",
                sep, patientId, admissionId, hospitalAdmissionId) > 0;
    }

    /** Hapus catatan klaim lokal satu SEP (kasus E2004) — panggil hanya setelah konfirmasi petugas. */
    public boolean hapusKlaimBaru(String noSep) {
        return ubah("delete from inacbg_klaim_baru where no_sep=?", noSep.trim()) >= 0;
    }

    /** Hapus seluruh data klaim lokal satu SEP (coding, grouping, final, encounter, klaim_baru) setelah delete_claim. */
    public void hapusSemuaLokalKlaim(String noSep) {
        String sep = noSep == null ? "" : noSep.trim();
        if (sep.isEmpty()) return;
        String[] tabel = {
            "inacbg_grouping_final", "inacbg_final", "inacbg_selisihbayar",
            "inacbg_grouping_stage2", "inacbg_grouping_stage1",
            "inacbg_diagnosa", "inacbg_prosedur", "inacbg_idrg_final",
            "idrg_topup", "idrg_grouper", "idrg_prosedur", "idrg_diagnosa",
            "inacbg_satusehat_encounter", "inacbg_data_terkirim", "inacbg_klaim_baru"
        };
        for (String t : tabel) {
            ubah("delete from " + t + " where no_sep=?", sep);
        }
    }

    /** Sama dengan setdataklaim() lama: ganti baris inacbg_data_terkirim untuk SEP ini. */
    public boolean catatDataTerkirim(String noSep, String coderNik) {
        String sep = noSep.trim();
        ubah("delete from inacbg_data_terkirim where no_sep=?", sep);
        return ubah("insert into inacbg_data_terkirim(no_sep,nik) values(?,?)", sep, coderNik) > 0;
    }

    // ------------------------------------------------------------------ coder & encounter

    /** NIK coder (no_ik) untuk user; Admin Utama memakai coder pertama — sama dengan menu IDRG lama. */
    public String coderNik(String kodeUser, boolean adminUtama) {
        if (adminUtama) {
            try (PreparedStatement ps = koneksi.prepareStatement("select no_ik from inacbg_coder_nik limit 1");
                 ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString(1) != null ? rs.getString(1) : "";
            } catch (SQLException e) {
                System.out.println("Notif KlaimRepo.coderNik : " + e);
                return "";
            }
        }
        return isi("select no_ik from inacbg_coder_nik where nik=?", kodeUser == null ? "" : kodeUser);
    }

    /** id_encounter SatuSehat kunjungan ini (untuk satusehat_encounter_set). */
    public List<String> encounters(String noRawat) {
        List<String> hasil = new ArrayList<String>();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select id_encounter from satu_sehat_encounter where no_rawat=? and ifnull(id_encounter,'')<>''")) {
            ps.setString(1, noRawat == null ? "" : noRawat.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(rs.getString(1));
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.encounters : " + e);
        }
        return hasil;
    }

    // ------------------------------------------------------------------ tarif_data (sama dengan saveTarifData lama)

    /** Simpan 18 komponen tarif ke tarif_data (insert/update per no_rawat), angka dibersihkan seperti cleanNumeric lama. */
    public boolean simpanTarif(KlaimData d) {
        String r = d.noRawat.trim();
        if (r.isEmpty()) return false;
        String[] v = new String[KlaimData.KUNCI_TARIF.length];
        for (int i = 0; i < v.length; i++) v[i] = bersihAngka(d.tarif.get(KlaimData.KUNCI_TARIF[i]));
        boolean ada = hitung("select count(*) from tarif_data where no_rawat=?", r) > 0;
        StringBuilder sql = new StringBuilder();
        String[] p = new String[v.length + 1];
        if (ada) {
            sql.append("update tarif_data set ");
            for (int i = 0; i < v.length; i++) sql.append(KlaimData.KUNCI_TARIF[i]).append("=?,");
            sql.append("updated_at=now() where no_rawat=?");
            System.arraycopy(v, 0, p, 0, v.length);
            p[v.length] = r;
        } else {
            sql.append("insert into tarif_data(no_rawat");
            for (String k : KlaimData.KUNCI_TARIF) sql.append(',').append(k);
            sql.append(") values(?");
            for (int i = 0; i < v.length; i++) sql.append(",?");
            sql.append(')');
            p[0] = r;
            System.arraycopy(v, 0, p, 1, v.length);
        }
        return ubah(sql.toString(), p) > 0;
    }

    static String bersihAngka(String v) {
        if (v == null || v.trim().isEmpty()) return "0";
        String c = v.trim().replaceAll("[^0-9.]", "");
        return c.isEmpty() ? "0" : c;
    }

    // ------------------------------------------------------------------ tabel baru (§8) — dilewati bila belum migrasi

    /**
     * Saklar & nilai tambahan per SEP dari idrg_klaim_tambahan. Tidak mengubah apa pun bila tabel belum ada.
     * @return true bila ada baris tersimpan
     */
    public boolean bacaTambahan(KlaimData d) {
        if (!adaTabel("idrg_klaim_tambahan")) return false;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select alteplase_ind,nomor_kartu_t,bayi_lahir_status_cd,bagian_manual from idrg_klaim_tambahan where no_sep=?")) {
            ps.setString(1, d.noSep.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                if (rs.getString(1) != null) d.alteplaseInd = rs.getString(1);
                if (rs.getString(2) != null) d.nomorKartuT = rs.getString(2);
                if (rs.getString(3) != null) d.bayiLahirStatusCd = rs.getString(3);
                String bm = rs.getString(4);
                if (bm != null && !bm.trim().isEmpty()) {
                    org.json.JSONObject o = new org.json.JSONObject(bm);
                    for (String b : KlaimData.BAGIAN) {
                        String s = o.optString(b, "");
                        if (s.equals("on")) d.bagian.put(b, KlaimData.Saklar.AKTIF);
                        else if (s.equals("off")) d.bagian.put(b, KlaimData.Saklar.NONAKTIF);
                    }
                }
                return true;
            }
        } catch (Exception e) {
            System.out.println("Notif KlaimRepo.bacaTambahan : " + e);
            return false;
        }
    }

    /** Simpan saklar manual & parameter baru per SEP. false bila tabel belum ada (migrasi belum dijalankan). */
    public boolean simpanTambahan(KlaimData d, String petugas) {
        if (!adaTabel("idrg_klaim_tambahan")) return false;
        org.json.JSONObject o = new org.json.JSONObject();
        try {
            for (Map.Entry<String, KlaimData.Saklar> e : d.bagian.entrySet()) {
                if (e.getValue() == KlaimData.Saklar.AKTIF) o.put(e.getKey(), "on");
                else if (e.getValue() == KlaimData.Saklar.NONAKTIF) o.put(e.getKey(), "off");
            }
        } catch (org.json.JSONException e) {
            return false;
        }
        String alte = d.alteplaseInd.trim().isEmpty() ? null : d.alteplaseInd.trim();
        String kt = d.nomorKartuT.trim().isEmpty() ? null : d.nomorKartuT.trim();
        String bayi = d.bayiLahirStatusCd.trim().isEmpty() ? null : d.bayiLahirStatusCd.trim();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "insert into idrg_klaim_tambahan(no_sep,kelas_eksekutif,alteplase_ind,nomor_kartu_t,bayi_lahir_status_cd,bagian_manual,diperbarui,diperbarui_oleh) "
                + "values(?,?,?,?,?,?,now(),?) on duplicate key update kelas_eksekutif=values(kelas_eksekutif),alteplase_ind=values(alteplase_ind),"
                + "nomor_kartu_t=values(nomor_kartu_t),bayi_lahir_status_cd=values(bayi_lahir_status_cd),bagian_manual=values(bagian_manual),"
                + "diperbarui=now(),diperbarui_oleh=values(diperbarui_oleh)")) {
            ps.setString(1, d.noSep.trim());
            ps.setString(2, d.eksekutif ? "1" : "0");
            ps.setString(3, alte);
            ps.setString(4, kt);
            ps.setString(5, bayi);
            ps.setString(6, o.length() == 0 ? null : o.toString());
            ps.setString(7, petugas);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.simpanTambahan : " + e);
            return false;
        }
    }

    /** Ringkasan hasil grouping lokal untuk panel kanan: {mdc, mdc_desc, drg, drg_desc, cbg, deskripsi, tarif_stage1, tarif_stage2}. */
    public String[] ringkasanGrouping(String noSep) {
        String sep = noSep.trim();
        String[] r = new String[8];
        try (PreparedStatement ps = koneksi.prepareStatement("select mdc,mdc_desc,drg,drg_desc from idrg_grouper where no_sep=?")) {
            ps.setString(1, sep);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) for (int i = 0; i < 4; i++) r[i] = rs.getString(i + 1);
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.ringkasanGrouping : " + e);
        }
        try (PreparedStatement ps = koneksi.prepareStatement("select code_cbg,deskripsi,tarif from inacbg_grouping_stage1 where no_sep=?")) {
            ps.setString(1, sep);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) for (int i = 0; i < 3; i++) r[4 + i] = rs.getString(i + 1);
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.ringkasanGrouping : " + e);
        }
        r[7] = isi("select ifnull(sum(tarif),0) from inacbg_grouping_stage2 where no_sep=?", sep);
        for (int i = 0; i < r.length; i++) if (r[i] == null) r[i] = "";
        return r;
    }

    public boolean adaEncounter(String noRawat) {
        return !encounters(noRawat).isEmpty();
    }

    public void catatEncounter(String noSep, List<String> encounters) {
        String sep = noSep.trim();
        ubah("delete from inacbg_satusehat_encounter where no_sep=?", sep);
        for (String e : encounters) ubah("insert into inacbg_satusehat_encounter(no_sep,id_encounter) values(?,?)", sep, e);
    }

    // ------------------------------------------------------------------ master ICD (Tahap C)

    /** Cari kode di master E-Klaim (icd_idrg untuk sistem *_IM, icd_inacbg selain itu), maks 50 baris seperti form lama. */
    public List<KlaimKoding.Kode> cariIcd(String sistem, String kata, int maks) {
        List<KlaimKoding.Kode> hasil = new ArrayList<KlaimKoding.Kode>();
        boolean im = sistem.endsWith("_IM");
        // kode yang cocok di awalan tampil lebih dulu; "I110" tanpa titik juga menemukan I11.0
        String sql = im
                ? "select CODE,DESCRIPTION,ACCPDX,ASTERISK,VALIDCODE from icd_idrg where SYSTEM=? and (CODE like ? or CODE like ? or DESCRIPTION like ?) "
                  + "order by (CODE like ? or CODE like ?) desc, CODE limit ?"
                : "select CODE,DESCRIPTION,'' ACCPDX,'' ASTERISK,VALIDCODE from icd_inacbg where SYSTEM=? and VALIDCODE='1' and (CODE like ? or CODE like ? or DESCRIPTION like ?) "
                  + "order by (CODE like ? or CODE like ?) desc, CODE limit ?";
        String k = kata == null ? "" : kata.trim();
        String bertitik = k;
        int batas = sistem.startsWith("ICD_10") ? 3 : 2; // ICD-10 A00.0, ICD-9-CM 00.00
        if (!k.contains(".") && k.length() > batas && k.matches("[A-Za-z0-9]+")) bertitik = k.substring(0, batas) + "." + k.substring(batas);
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, sistem);
            ps.setString(2, k + "%");
            ps.setString(3, bertitik + "%");
            ps.setString(4, "%" + k + "%");
            ps.setString(5, k + "%");
            ps.setString(6, bertitik + "%");
            ps.setInt(7, maks);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(kodeMaster(rs));
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.cariIcd : " + e);
        }
        return hasil;
    }

    /** Kode berlaku (VALIDCODE=1) yang diawali {@code awalan} — usulan pengganti kode induk/tidak berlaku. */
    public List<KlaimKoding.Kode> turunanIcd(String sistem, String awalan, int maks) {
        List<KlaimKoding.Kode> hasil = new ArrayList<KlaimKoding.Kode>();
        boolean im = sistem.endsWith("_IM");
        String sql = im
                ? "select CODE,DESCRIPTION,ACCPDX,ASTERISK,VALIDCODE from icd_idrg where SYSTEM=? and CODE like ? and VALIDCODE='1' order by CODE limit ?"
                : "select CODE,DESCRIPTION,'' ACCPDX,'' ASTERISK,VALIDCODE from icd_inacbg where SYSTEM=? and CODE like ? and VALIDCODE='1' order by CODE limit ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, sistem);
            ps.setString(2, (awalan == null ? "" : awalan.trim()) + "%");
            ps.setInt(3, maks);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(kodeMaster(rs));
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.turunanIcd : " + e);
        }
        return hasil;
    }

    /** Info master satu kode; null bila tidak ada di master sistem tersebut. */
    public KlaimKoding.Kode infoIcd(String sistem, String kode) {
        boolean im = sistem.endsWith("_IM");
        String sql = im
                ? "select CODE,DESCRIPTION,ACCPDX,ASTERISK,VALIDCODE from icd_idrg where SYSTEM=? and CODE=? limit 1"
                : "select CODE,DESCRIPTION,'' ACCPDX,'' ASTERISK,VALIDCODE from icd_inacbg where SYSTEM=? and CODE=? limit 1";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, sistem);
            ps.setString(2, kode == null ? "" : kode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return kodeMaster(rs);
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.infoIcd : " + e);
        }
        return null;
    }

    private static KlaimKoding.Kode kodeMaster(ResultSet rs) throws SQLException {
        KlaimKoding.Kode k = new KlaimKoding.Kode(rs.getString(1), rs.getString(2));
        k.accpdx = n(rs.getString(3));
        k.asterisk = n(rs.getString(4));
        k.valid = n(rs.getString(5));
        return k;
    }

    private static String n(String s) {
        return s == null ? "" : s.trim();
    }

    // ------------------------------------------------------------------ koding per SEP (tabel & kolom form lama)

    private static String[] tabelKoding(KlaimKoding k) {
        if (k.diagnosa) return new String[]{k.idrg ? "idrg_diagnosa" : "inacbg_diagnosa", "icd10", "icd10_desc"};
        return new String[]{k.idrg ? "idrg_prosedur" : "inacbg_prosedur", "kd_icd9", "nm_icd9"};
    }

    /** Muat koding tersimpan (urutan simpan). Kode iDRG dilengkapi info master (ACCPDX/VALIDCODE). */
    public void bacaKoding(KlaimKoding k, String noSep) {
        k.daftar.clear();
        String[] t = tabelKoding(k);
        String kolomLain = k.diagnosa ? ",prioritas" : (k.idrg ? ",multiplicity" : "");
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select " + t[1] + "," + t[2] + kolomLain + " from " + t[0] + " where no_sep=?")) {
            ps.setString(1, noSep.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KlaimKoding.Kode x = new KlaimKoding.Kode(rs.getString(1), rs.getString(2));
                    if (k.diagnosa) x.utama = "1".equals(n(rs.getString(3)));
                    else if (k.idrg) x.jumlah = Math.max(1, (int) angka(rs.getString(3)));
                    k.daftar.add(x);
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.bacaKoding : " + e);
        }
        if (k.idrg) lengkapiMaster(k);
    }

    public void lengkapiMaster(KlaimKoding k) {
        for (KlaimKoding.Kode x : k.daftar) {
            KlaimKoding.Kode m = infoIcd(k.sistem(), x.kode);
            if (m != null) {
                x.accpdx = m.accpdx;
                x.valid = m.valid;
                x.asterisk = m.asterisk;
                if (x.nama.isEmpty()) x.nama = m.nama;
            }
        }
    }

    /** Ganti koding tersimpan untuk SEP ini (hapus lalu isi, sama dengan form lama). */
    public void simpanKoding(KlaimKoding k, String noSep) {
        String sep = noSep.trim();
        String[] t = tabelKoding(k);
        ubah("delete from " + t[0] + " where no_sep=?", sep);
        for (KlaimKoding.Kode x : k.daftar) {
            if (k.diagnosa) {
                ubah("insert into " + t[0] + "(no_sep,icd10,icd10_desc,prioritas) values(?,?,?,?)", sep, x.kode, x.nama, x.utama ? "1" : "0");
            } else if (k.idrg) {
                ubah("insert into idrg_prosedur(no_sep,kd_icd9,nm_icd9,multiplicity) values(?,?,?,?)", sep, x.kode, x.nama, String.valueOf(x.jumlah));
            } else {
                ubah("insert into inacbg_prosedur(no_sep,kd_icd9,nm_icd9) values(?,?,?)", sep, x.kode, x.nama);
            }
        }
    }

    /**
     * Koding iDRG dari form Surat Jaminan Pelayanan (data_sjp, diisi dokter dengan kode IDRG): utama lalu sekunder
     * 1..n sesuai urutan kolom. Kosong bila tabel/baris tidak ada. Kode yang tak ada/tak berlaku masuk {@code tidakAda}.
     */
    public KlaimKoding kodingSjp(String noRawat, boolean diagnosa, List<String> tidakAda) {
        KlaimKoding k = new KlaimKoding(diagnosa, true);
        if (!adaTabel("data_sjp")) return k;
        String awalan = diagnosa ? "kd_diagnosa_" : "kd_prosedur_";
        List<String> kode = new ArrayList<String>();
        try (PreparedStatement ps = koneksi.prepareStatement("select * from data_sjp where no_rawat=?")) {
            ps.setString(1, noRawat.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    java.sql.ResultSetMetaData md = rs.getMetaData();
                    String utama = "";
                    java.util.TreeMap<Integer, String> sekunder = new java.util.TreeMap<Integer, String>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        String kol = md.getColumnLabel(i).toLowerCase();
                        if (!kol.startsWith(awalan)) continue;
                        String isi = n(rs.getString(i)).trim();
                        if (kol.equals(awalan + "utama")) utama = isi;
                        else if (kol.startsWith(awalan + "sekunder")) {
                            try {
                                sekunder.put(Integer.parseInt(kol.substring((awalan + "sekunder").length())), isi);
                            } catch (NumberFormatException e) {
                                // kolom lain berawalan sama: abaikan
                            }
                        }
                    }
                    if (!utama.isEmpty()) kode.add(utama);
                    for (String s : sekunder.values()) if (!s.isEmpty()) kode.add(s);
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.kodingSjp : " + e);
        }
        for (String kd : kode) {
            KlaimKoding.Kode m = infoIcd(k.sistem(), kd);
            if (m == null) {
                if (tidakAda != null) tidakAda.add(kd);
                continue;
            }
            m.jumlah = 1;
            String alasan = k.tambah(m);
            if (alasan != null && tidakAda != null && !alasan.contains("sudah ada")) tidakAda.add(kd + " (" + alasan + ")");
        }
        return k;
    }

    /**
     * Koding awal iDRG: dari SJP bila dokter sudah mengisinya untuk sisi ini, selain itu dari diagnosa_pasien /
     * prosedur_pasien. {@code sumber[0]} diisi "SJP" atau "SIMRS".
     */
    public KlaimKoding kodingAwal(String noRawat, boolean diagnosa, List<String> tidakAda, String[] sumber) {
        List<String> tSjp = new ArrayList<String>();
        KlaimKoding k = kodingSjp(noRawat, diagnosa, tSjp);
        if (!k.daftar.isEmpty() || !tSjp.isEmpty()) {
            if (sumber != null) sumber[0] = "SJP";
            if (tidakAda != null) tidakAda.addAll(tSjp);
        } else {
            if (sumber != null) sumber[0] = "SIMRS";
            k = kodingSimrs(noRawat, diagnosa, true, tidakAda);
        }
        if (diagnosa) terapkanKontrol(k, kunjunganKontrol(noRawat));
        return k;
    }

    // ------------------------------------------------------------------ kunjungan kontrol (Z09.x)

    /**
     * Kunjungan kontrol rawat jalan: SEP rawat jalan yang berisi nomor surat kontrol BPJS ({@code bridging_sep.noskdp}).
     * Pola koding RS (produksi Jan–Des 2026, 1.582 klaim rajal): 98% kunjungan bersurat kontrol dikode Z09.x sebagai
     * diagnosa utama — Z09.0 bila kunjungan asal (SEP penerbit surat kontrol) ada operasi, selain itu Z09.8 —
     * sedangkan diagnosa penyakit dokter menjadi sekunder. Tanpa surat kontrol, 99% bukan Z09.
     */
    public static final class Kontrol {
        /** "Z09.0" atau "Z09.8". */
        public String kode = "Z09.8";
        public boolean pascaOperasi, asalRanap, asalDitemukan;
        public String tglAsal = "";

        /** Uraian untuk petugas (tanpa identitas pasien). */
        public String uraian() {
            if (!asalDitemukan) return "Kunjungan kontrol rawat jalan (SEP berisi surat kontrol BPJS; kunjungan asal tidak ditemukan di SIMRS)";
            return "Kunjungan kontrol rawat jalan (surat kontrol BPJS) dari kunjungan " + (asalRanap ? "rawat inap" : "rawat jalan")
                    + (tglAsal.isEmpty() ? "" : " " + tglAsal) + (pascaOperasi ? " yang ada operasi/prosedur bedah" : " tanpa operasi");
        }
    }

    /** @return info kunjungan kontrol, atau null bila bukan kunjungan kontrol rawat jalan (atau tabel/kolom tak ada). */
    public Kontrol kunjunganKontrol(String noRawat) {
        if (noRawat == null || noRawat.trim().isEmpty() || !adaTabel("bridging_sep")) return null;
        boolean adaSurat = adaTabel("bridging_surat_kontrol_bpjs");
        String sql = adaSurat
                ? "select s.noskdp,s0.jnspelayanan,s0.no_rawat,s0.tglsep from bridging_sep s "
                  + "left join bridging_surat_kontrol_bpjs k on k.no_surat=s.noskdp left join bridging_sep s0 on s0.no_sep=k.no_sep "
                  + "where s.no_rawat=? and s.jnspelayanan='2' and s.noskdp<>'' order by s.tglsep desc limit 1"
                : "select s.noskdp,null,null,null from bridging_sep s where s.no_rawat=? and s.jnspelayanan='2' and s.noskdp<>'' "
                  + "order by s.tglsep desc limit 1";
        Kontrol k = null;
        String rawatAsal = null;
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, noRawat.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null && !rs.getString(1).trim().isEmpty()) {
                    k = new Kontrol();
                    rawatAsal = rs.getString(3);
                    k.asalDitemukan = rawatAsal != null;
                    k.asalRanap = "1".equals(rs.getString(2));
                    k.tglAsal = n(rs.getString(4));
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.kunjunganKontrol : " + e); // kolom noskdp tak ada di versi lama → bukan kontrol
            return null;
        }
        if (k != null && rawatAsal != null) {
            k.pascaOperasi = adaOperasi(rawatAsal);
            k.kode = k.pascaOperasi ? "Z09.0" : "Z09.8";
        }
        return k;
    }

    /** Kunjungan punya operasi (tabel operasi) atau prosedur bedah ICD-9-CM 01–86 (prosedur_pasien). */
    private boolean adaOperasi(String noRawat) {
        try (PreparedStatement ps = koneksi.prepareStatement("select count(*) from operasi where no_rawat=?")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) return true;
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.adaOperasi : " + e);
        }
        try (PreparedStatement ps = koneksi.prepareStatement("select kode from prosedur_pasien where no_rawat=?")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) if (prosedurBedah(rs.getString(1))) return true;
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.adaOperasi px : " + e);
        }
        return false;
    }

    /** ICD-9-CM bab 01–86 (operasi/prosedur bedah); 87–99 = diagnostik/terapi lain. */
    static boolean prosedurBedah(String kode) {
        String s = kode == null ? "" : kode.trim();
        if (s.length() < 2 || !Character.isDigit(s.charAt(0)) || !Character.isDigit(s.charAt(1))) return false;
        int bab = Integer.parseInt(s.substring(0, 2));
        return bab >= 1 && bab <= 86;
    }

    /**
     * Kunjungan kontrol: Z09.x dijadikan diagnosa utama, kode lain (diagnosa dokter) tetap sebagai sekunder.
     * Tidak mengubah apa pun bila bukan kontrol atau utama sudah Z09.x.
     * @return true bila daftar diubah
     */
    public boolean terapkanKontrol(KlaimKoding k, Kontrol kontrol) {
        if (k == null || kontrol == null || !k.diagnosa) return false;
        KlaimKoding.Kode u = k.utama();
        if (u != null && u.kode.toUpperCase().startsWith("Z09")) return false;
        KlaimKoding.Kode z = infoIcd(k.sistem(), kontrol.kode);
        if (z == null || "0".equals(z.valid)) return false;
        List<KlaimKoding.Kode> lama = new ArrayList<KlaimKoding.Kode>(k.daftar);
        k.daftar.clear();
        z.jumlah = 1;
        if (k.tambah(z) != null) {
            k.daftar.addAll(lama);
            return false;
        }
        for (KlaimKoding.Kode x : lama) {
            if (x.kode.equalsIgnoreCase(z.kode)) continue;
            x.utama = false;
            k.daftar.add(x);
        }
        return true;
    }

    /**
     * Saran koding dari SIMRS (diagnosa_pasien / prosedur_pasien, urut prioritas). Kode yang tidak ada di master
     * grouper dilewati dan dilaporkan di {@code tidakAda}.
     */
    public KlaimKoding kodingSimrs(String noRawat, boolean diagnosa, boolean idrg, List<String> tidakAda) {
        KlaimKoding k = new KlaimKoding(diagnosa, idrg);
        String sql = diagnosa
                ? "select kd_penyakit,1 from diagnosa_pasien where no_rawat=? order by prioritas"
                : "select kode,jumlah from prosedur_pasien where no_rawat=? order by prioritas";
        List<String[]> baris = new ArrayList<String[]>();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, noRawat.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) baris.add(new String[]{n(rs.getString(1)), n(rs.getString(2))});
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.kodingSimrs : " + e);
        }
        for (String[] b : baris) {
            KlaimKoding.Kode m = infoIcd(k.sistem(), b[0]);
            if (m == null) {
                if (tidakAda != null) tidakAda.add(b[0]);
                continue;
            }
            m.jumlah = Math.max(1, (int) angka(b[1]));
            String alasan = k.tambah(m);
            if (alasan != null && tidakAda != null) tidakAda.add(b[0] + " (" + alasan + ")");
        }
        return k;
    }

    // ------------------------------------------------------------------ hasil grouping & final (tabel form lama)

    public void simpanGrouperIdrg(String noSep, String mdc, String mdcDesc, String drg, String drgDesc) {
        String sep = noSep.trim();
        ubah("delete from idrg_grouper where no_sep=?", sep);
        ubah("insert into idrg_grouper(no_sep,mdc,mdc_desc,drg,drg_desc) values(?,?,?,?,?)", sep, mdc, mdcDesc, drg, drgDesc);
    }

    public boolean adaTopup(String noSep) {
        return hitung("select count(*) from idrg_topup where no_sep=?", noSep.trim()) > 0;
    }

    /** topup = baris {code, description, type, cost_weight}. */
    public void simpanTopup(String noSep, List<String[]> topup) {
        String sep = noSep.trim();
        ubah("delete from idrg_topup where no_sep=?", sep);
        for (String[] t : topup) ubah("insert into idrg_topup(no_sep,code,description,type,cost_weight) values(?,?,?,?,?)", sep, t[0], t[1], t[2], t[3]);
    }

    public void simpanFinalIdrg(String noSep, String coder) {
        String sep = noSep.trim();
        ubah("delete from inacbg_idrg_final where no_sep=?", sep);
        ubah("insert into inacbg_idrg_final(no_sep,coder) values(?,?)", sep, coder);
    }

    /** Edit ulang iDRG: hapus final iDRG & seluruh hasil INACBG (sama dengan editKlaimIDRG lama). */
    public void hapusSetelahEditUlangIdrg(String noSep) {
        String sep = noSep.trim();
        for (String t : new String[]{"inacbg_idrg_final", "inacbg_final", "inacbg_grouping_stage1", "inacbg_grouping_stage2",
            "idrg_grouper", "inacbg_diagnosa", "inacbg_prosedur", "inacbg_selisihbayar"}) {
            ubah("delete from " + t + " where no_sep=?", sep);
        }
    }

    public void hapusFinalIdrgSaja(String noSep) {
        ubah("delete from inacbg_idrg_final where no_sep=?", noSep.trim());
    }

    public void simpanStage1(String noSep, String kodeCbg, String deskripsi, String tarif) {
        String sep = noSep.trim();
        ubah("delete from inacbg_grouping_stage1 where no_sep=?", sep);
        ubah("delete from inacbg_grouping_stage2 where no_sep=?", sep);
        ubah("insert into inacbg_grouping_stage1(no_sep,code_cbg,deskripsi,tarif) values(?,?,?,?)", sep, kodeCbg, deskripsi, tarif);
    }

    public void hapusStage1(String noSep) {
        ubah("delete from inacbg_grouping_stage1 where no_sep=?", noSep.trim());
        ubah("delete from inacbg_grouping_stage2 where no_sep=?", noSep.trim());
    }

    /** cmg = baris {code, deskripsi, tarif, type}. */
    public void simpanStage2(String noSep, List<String[]> cmg) {
        String sep = noSep.trim();
        ubah("delete from inacbg_grouping_stage2 where no_sep=?", sep);
        for (String[] c : cmg) ubah("insert into inacbg_grouping_stage2(no_sep,code_cbg,deskripsi,tarif,type) values(?,?,?,?,?)", sep, c[0], c[1], c[2], c[3]);
    }

    /** baris stage2 tersimpan {code_cbg, deskripsi, tarif, type}. */
    public List<String[]> bacaStage2(String noSep) {
        List<String[]> hasil = new ArrayList<String[]>();
        try (PreparedStatement ps = koneksi.prepareStatement("select code_cbg,deskripsi,tarif,type from inacbg_grouping_stage2 where no_sep=?")) {
            ps.setString(1, noSep.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(new String[]{n(rs.getString(1)), n(rs.getString(2)), n(rs.getString(3)), n(rs.getString(4))});
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.bacaStage2 : " + e);
        }
        return hasil;
    }

    public void simpanFinalInacbg(String noSep, String pembayar, String biaya, String coder) {
        String sep = noSep.trim();
        ubah("delete from inacbg_selisihbayar where no_sep=?", sep);
        ubah("delete from inacbg_final where no_sep=?", sep);
        ubah("insert into inacbg_final(no_sep) values(?)", sep);
        ubah("insert into inacbg_selisihbayar(no_sep,pembayar,biaya,coder) values(?,?,?,?)", sep, pembayar, biaya, coder);
    }

    /** Edit ulang INACBG: hanya status final yang dihapus; koding INACBG tetap (form lama ikut menghapus koding). */
    public void hapusFinalInacbg(String noSep) {
        ubah("delete from inacbg_final where no_sep=?", noSep.trim());
    }

    public void simpanFinalKlaim(String noSep) {
        String sep = noSep.trim();
        ubah("delete from inacbg_grouping_final where no_sep=?", sep);
        ubah("insert into inacbg_grouping_final(no_sep) values(?)", sep);
    }

    public void hapusFinalKlaim(String noSep) {
        ubah("delete from inacbg_grouping_final where no_sep=?", noSep.trim());
    }

    /** Top-up iDRG terpilih: baris {code, description, type, cost_weight}. */
    public List<String[]> bacaTopup(String noSep) {
        List<String[]> hasil = new ArrayList<String[]>();
        try (PreparedStatement ps = koneksi.prepareStatement("select code,description,type,cost_weight from idrg_topup where no_sep=?")) {
            ps.setString(1, noSep.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(new String[]{n(rs.getString(1)), n(rs.getString(2)), n(rs.getString(3)), n(rs.getString(4))});
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.bacaTopup : " + e);
        }
        return hasil;
    }

    /**
     * Isi {@code response_idrg}/{@code response_inacbg} grouper terakhir dari arsip yang memuat {@code kunci}
     * (cost_weight, add_payment_amt — tidak punya kolom di tabel lama). {@code kunci == null} = ambil yang terbaru.
     */
    public org.json.JSONObject responsGrouperTerakhir(String noSep, String grouper, String kunci) {
        if (!adaTabel("idrg_klaim_arsip")) return null;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select respons from idrg_klaim_arsip where no_sep=? and metode='grouper' and permintaan like ? order by id desc limit 10")) {
            ps.setString(1, noSep.trim());
            ps.setString(2, "%\"grouper\":\"" + grouper + "\"%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String s = rs.getString(1);
                    if (s == null || s.trim().isEmpty()) continue;
                    try {
                        org.json.JSONObject o = new org.json.JSONObject(s).optJSONObject("response_" + grouper);
                        if (o != null && (kunci == null || o.has(kunci))) return o;
                    } catch (Exception e) {
                        // arsip rusak/terpotong: lewati
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.responsGrouperTerakhir : " + e);
        }
        return null;
    }

    /** Rincian terbaru dari {@code idrg_klaim_log} untuk satu SEP dan aksi, atau "" bila tidak ada. */
    public String logTerakhir(String noSep, String aksi) {
        if (!adaTabel("idrg_klaim_log") || noSep == null || noSep.trim().isEmpty()) return "";
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select rincian from idrg_klaim_log where no_sep=? and aksi=? order by id desc limit 1")) {
            ps.setString(1, noSep.trim());
            ps.setString(2, aksi);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? n(rs.getString(1)) : "";
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.logTerakhir : " + e);
            return "";
        }
    }

    public String selisihBayar(String noSep) {
        return isi("select biaya from inacbg_selisihbayar where no_sep=?", noSep.trim());
    }

    // ------------------------------------------------------------------ SITB

    /** Simpan nomor SITB tervalidasi: per RM (tabel lama) + per SEP bila migrasi sudah ada. */
    public void simpanSitb(String noRM, String noSep, String noSitb) {
        ubah("delete from inacbg_validasi_tb where no_rkm_medis=?", noRM.trim());
        ubah("insert into inacbg_validasi_tb(no_rkm_medis,no_sitb) values(?,?)", noRM.trim(), noSitb.trim());
        if (adaTabel("inacbg_validasi_sitb")) {
            ubah("delete from inacbg_validasi_sitb where no_sep=?", noSep.trim());
            ubah("insert into inacbg_validasi_sitb(no_sep,no_rkm_medis,no_sitb,waktu) values(?,?,?,now())", noSep.trim(), noRM.trim(), noSitb.trim());
        }
    }

    public void hapusSitb(String noRM, String noSep) {
        ubah("delete from inacbg_validasi_tb where no_rkm_medis=?", noRM.trim());
        if (adaTabel("inacbg_validasi_sitb")) ubah("delete from inacbg_validasi_sitb where no_sep=?", noSep.trim());
    }

    /** SITB sudah tervalidasi untuk SEP ini (per SEP bila tabel ada; bila tidak, per RM). */
    public boolean sitbTervalidasi(String noRM, String noSep) {
        if (adaTabel("inacbg_validasi_sitb")) return hitung("select count(*) from inacbg_validasi_sitb where no_sep=?", noSep.trim()) > 0;
        return hitung("select count(*) from inacbg_validasi_tb where no_rkm_medis=?", noRM.trim()) > 0;
    }

    // ------------------------------------------------------------------ sinkron diagnosa SIMRS (finalINA lama)

    /**
     * Setelah final INACBG: diagnosa_pasien & prosedur_pasien kunjungan ini diganti dengan koding INACBG, jumlah
     * prosedur dijumlahkan dari multiplicity iDRG, lalu resume ranap diperbarui — sama dengan form lama.
     */
    public void sinkronDiagnosaSimrs(String noRawat, boolean ranap, KlaimKoding dx, KlaimKoding px, KlaimKoding pxIdrg) {
        String r = noRawat.trim();
        String status = ranap ? "Ranap" : "Ralan";
        ubah("delete from diagnosa_pasien where no_rawat=?", r);
        int pr = 1;
        KlaimKoding.Kode u = dx.utama();
        if (u != null) ubah("insert into diagnosa_pasien(no_rawat,kd_penyakit,status,prioritas,status_penyakit) values(?,?,?,?,?)", r, u.kode, status, String.valueOf(pr++), "Baru");
        for (KlaimKoding.Kode k : dx.daftar) {
            if (k == u) continue;
            ubah("insert into diagnosa_pasien(no_rawat,kd_penyakit,status,prioritas,status_penyakit) values(?,?,?,?,?)", r, k.kode, status, String.valueOf(pr++), "Baru");
        }
        ubah("delete from prosedur_pasien where no_rawat=?", r);
        pr = 1;
        for (KlaimKoding.Kode k : px.daftar) {
            int jml = 0;
            for (KlaimKoding.Kode i : pxIdrg.daftar) if (i.kode.equals(k.kode)) jml += Math.max(1, i.jumlah);
            ubah("insert into prosedur_pasien(no_rawat,kode,status,prioritas,jumlah) values(?,?,?,?,?)", r, k.kode, status,
                    String.valueOf(pr++), String.valueOf(jml == 0 ? 1 : jml));
        }
        if (ranap) perbaruiResumeRanap(r);
    }

    /** updateResumePasienRanap lama: 11 diagnosa & 19 prosedur dari diagnosa_pasien/prosedur_pasien ke resume_pasien_ranap. */
    private void perbaruiResumeRanap(String r) {
        if (hitung("select count(*) from resume_pasien_ranap where no_rawat=?", r) == 0) return;
        List<String[]> dx = new ArrayList<String[]>();
        try (PreparedStatement ps = koneksi.prepareStatement("select dp.kd_penyakit,p.nm_penyakit from diagnosa_pasien dp inner join penyakit p "
                + "on dp.kd_penyakit=p.kd_penyakit where dp.no_rawat=? and dp.status='Ranap' order by dp.prioritas asc limit 11")) {
            ps.setString(1, r);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) dx.add(new String[]{n(rs.getString(1)), n(rs.getString(2))});
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.resume dx : " + e);
        }
        List<String[]> px = new ArrayList<String[]>();
        try (PreparedStatement ps = koneksi.prepareStatement("select pp.kode,ifnull(i.deskripsi_panjang,'') from prosedur_pasien pp left join icd9 i "
                + "on pp.kode=i.kode where pp.no_rawat=? and pp.status='Ranap' order by pp.prioritas asc limit 19")) {
            ps.setString(1, r);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) px.add(new String[]{n(rs.getString(1)), n(rs.getString(2))});
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.resume px : " + e);
        }
        StringBuilder sql = new StringBuilder("update resume_pasien_ranap set ");
        List<String> p = new ArrayList<String>();
        for (int i = 0; i < 11; i++) {
            String suf = i == 0 ? "utama" : i == 1 ? "sekunder" : "sekunder" + i;
            sql.append("kd_diagnosa_").append(suf).append("=?,diagnosa_").append(suf).append("=?,");
            p.add(i < dx.size() ? dx.get(i)[0] : "");
            p.add(i < dx.size() ? dx.get(i)[1] : "");
        }
        for (int i = 0; i < 19; i++) {
            String suf = i == 0 ? "utama" : i == 1 ? "sekunder" : "sekunder" + i;
            sql.append("kd_prosedur_").append(suf).append("=?,prosedur_").append(suf).append("=?,");
            p.add(i < px.size() ? px.get(i)[0] : "");
            p.add(i < px.size() ? px.get(i)[1] : "");
        }
        sql.setLength(sql.length() - 1);
        sql.append(" where no_rawat=?");
        p.add(r);
        ubah(sql.toString(), p.toArray(new String[0]));
    }

    static double angka(String v) {
        try {
            return Double.parseDouble(v == null ? "" : v.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public Map<String, String> bacaSetting() {
        Map<String, String> hasil = new LinkedHashMap<String, String>();
        if (!adaTabel("idrg_klaim_setting")) return hasil;
        try (PreparedStatement ps = koneksi.prepareStatement("select kunci,nilai from idrg_klaim_setting");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.put(rs.getString(1), rs.getString(2));
        } catch (SQLException e) {
            System.out.println("Notif KlaimRepo.bacaSetting : " + e);
        }
        return hasil;
    }

    public boolean simpanSetting(String kunci, String nilai) {
        if (!adaTabel("idrg_klaim_setting")) return false;
        return ubah("insert into idrg_klaim_setting(kunci,nilai,keterangan) values(?,?,?) "
                + "on duplicate key update nilai=values(nilai)",
                kunci, nilai, KlaimSetting.keterangan(kunci)) >= 0;
    }

    /** Arsip request/response (kriteria 25). Request disimpan sebelum enkripsi — tidak memuat kunci E-Klaim. */
    public void arsip(String noSep, String metode, String kode, String permintaan, String respons) {
        if (!adaTabel("idrg_klaim_arsip")) return;
        ubah("insert into idrg_klaim_arsip(no_sep,waktu,metode,kode_respons,permintaan,respons) values(?,now(),?,?,?,?)",
                noSep == null ? "" : noSep.trim(), metode, kode, permintaan, respons);
    }

    /** Jejak aksi petugas (§7a). */
    public void log(String noSep, String petugas, String aksi, String rincian) {
        if (!adaTabel("idrg_klaim_log")) return;
        String r = rincian == null ? "" : rincian;
        if (r.length() > 1000) r = r.substring(0, 1000);
        ubah("insert into idrg_klaim_log(no_sep,waktu,petugas,aksi,rincian) values(?,now(),?,?,?)",
                noSep == null ? "" : noSep.trim(), petugas == null ? "" : petugas, aksi, r);
    }
}
