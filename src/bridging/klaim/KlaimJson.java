package bridging.klaim;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * [juli] Perakit JSON request E-Klaim (Manual WS 5.10.x) dari {@link KlaimData}.
 *
 * <p>Isi {@code set_claim_data} disamakan dengan form lama {@code INACBGDataIDRG.setdataklaim()},
 * kecuali perbedaan yang disengaja (RANCANGAN_FORM_KLAIM_IDRG.md):</p>
 * <ol>
 *   <li>Dirakit dengan {@link JSONObject} → nama pasien/dokter berisi tanda kutip tetap JSON sah (audit #6).</li>
 *   <li>{@code jenis_rawat} "3" (IGD) dikirim "2" — nilai 3 ditolak server (E2028, audit #1).</li>
 *   <li>Rajal eksekutif → {@code kelas_rawat} "1" bila fitur eksekutif aktif (audit #2).</li>
 *   <li>Nilai apgar non-angka dikirim 0 (form lama menghasilkan JSON rusak).</li>
 *   <li>Parameter baru (alteplase, nomor_kartu_t, bayi_lahir_status_cd, persalinan.delivery) hanya dikirim
 *       bila fiturnya dinyalakan di {@link KlaimSetting} dan bagiannya tidak dinonaktifkan petugas;
 *       parameter yang tidak dikirim = tidak berubah di E-Klaim.</li>
 * </ol>
 * Kelas ini tidak menyentuh Swing maupun database sehingga dapat diuji langsung.
 */
public final class KlaimJson {

    private KlaimJson() {}

    // ------------------------------------------------------------------ set_claim_data

    public static JSONObject setClaimData(KlaimData d, KlaimSetting s) {
        if (s == null) s = KlaimSetting.bawaan();
        String sep = t(d.noSep);
        JSONObject data = new JSONObject();
        p(data, "nomor_sep", sep);
        p(data, "nomor_kartu", t(d.noKartu));
        p(data, "tgl_masuk", t(d.tglMasuk));
        p(data, "tgl_pulang", t(d.tglPulang));
        p(data, "cara_masuk", t(d.caraMasuk));
        p(data, "jenis_rawat", jenisRawat(d));
        p(data, "kelas_rawat", kelasRawat(d, s));
        p(data, "adl_sub_acute", t(d.adlSubAcute));
        p(data, "adl_chronic", t(d.adlChronic));
        p(data, "icu_indikator", d.icu ? "1" : "0");
        if (d.icu) {
            p(data, "icu_los", t(d.icuLos));
            p(data, "ventilator_hour", t(d.ventilatorHour));
            JSONObject vent = new JSONObject();
            p(vent, "use_ind", d.ventilator ? "1" : "0");
            p(vent, "start_dttm", t(d.ventilatorMulai));
            p(vent, "stop_dttm", t(d.ventilatorSelesai));
            p(data, "ventilator", vent);
        }
        p(data, "upgrade_class_ind", d.naikKelas ? "1" : "0");
        if (d.naikKelas) {
            String kelas = t(d.naikKelasKelas);
            p(data, "upgrade_class_class", kelas);
            p(data, "upgrade_class_los", t(d.naikKelasLos));
            p(data, "upgrade_class_payor", t(d.naikKelasPembayar));
            p(data, "add_payment_pct", kelas.equals("vip") ? t(d.persenVip) : "0");
        }
        p(data, "sistole", t(d.sistole));
        p(data, "diastole", t(d.diastole));
        p(data, "discharge_status", t(d.statusPulang));
        if (d.hemodialisa) {
            p(data, "dializer_single_use", t(d.dializerSingleUse));
        }
        p(data, "kantong_darah", t(d.kantongDarah));
        p(data, "birth_weight", t(d.beratLahir));

        JSONObject tarif = new JSONObject();
        for (String k : KlaimData.KUNCI_TARIF) {
            String v = d.tarif.get(k);
            p(tarif, k, v == null ? "" : v);
        }
        p(data, "tarif_rs", tarif);

        if (d.apgar) {
            JSONObject apgar = new JSONObject();
            p(apgar, "menit_1", apgarMenit(d.apgarMenit1));
            p(apgar, "menit_5", apgarMenit(d.apgarMenit5));
            p(data, "apgar", apgar);
        }
        if (d.persalinan) {
            JSONObject p = new JSONObject();
            p(p, "usia_kehamilan", t(d.usiaKehamilan));
            p(p, "gravida", t(d.gravida));
            p(p, "partus", t(d.partus));
            p(p, "abortus", t(d.abortus));
            p(p, "onset_kontraksi", t(d.onsetKontraksi));
            if (s.aktif(KlaimSetting.FITUR_PERSALINAN)
                    && d.saklar("persalinan") != KlaimData.Saklar.NONAKTIF
                    && !d.kelahiran.isEmpty()) {
                p(p, "delivery", delivery(d.kelahiran));
            }
            p(data, "persalinan", p);
        }

        // parameter baru 5.10.x
        if (s.aktif(KlaimSetting.FITUR_ALTEPLASE)
                && d.saklar("alteplase") != KlaimData.Saklar.NONAKTIF
                && !t(d.alteplaseInd).isEmpty()) {
            p(data, "alteplase_ind", angka(d.alteplaseInd));
        }
        if ("73".equals(t(d.payorId))) {
            if (s.aktif(KlaimSetting.FITUR_BAYI_73) && d.saklar("bayi") != KlaimData.Saklar.NONAKTIF) {
                p(data, "nomor_kartu_t", "klaim_ibu");
                if (!t(d.bayiLahirStatusCd).isEmpty()) {
                    p(data, "bayi_lahir_status_cd", angka(d.bayiLahirStatusCd));
                }
            }
        } else if (payorKhusus(d.payorId)) {
            if (s.aktif(KlaimSetting.FITUR_IDENTITAS_KHUSUS)
                    && d.saklar("identitas_khusus") != KlaimData.Saklar.NONAKTIF
                    && !t(d.nomorKartuT).isEmpty()) {
                p(data, "nomor_kartu_t", t(d.nomorKartuT));
            }
        }

        p(data, "tarif_poli_eks", t(d.tarifPoliEks).isEmpty() ? "0" : t(d.tarifPoliEks));
        p(data, "nama_dokter", t(d.namaDokter));
        p(data, "kode_tarif", t(d.kodeTarif));
        p(data, "payor_id", t(d.payorId));
        p(data, "payor_cd", t(d.payorCd));
        p(data, "cob_cd", t(d.cobCd));
        p(data, "coder_nik", t(d.coderNik));

        JSONObject meta = new JSONObject();
        p(meta, "method", "set_claim_data");
        p(meta, "nomor_sep", sep);
        return bungkus(meta, data);
    }

    /** "3"/IGD → "2"; selain 1 dianggap rawat jalan. */
    public static String jenisRawat(KlaimData d) {
        return "1".equals(t(d.jenisRawat)) ? "1" : "2";
    }

    public static String kelasRawat(KlaimData d, KlaimSetting s) {
        if (!"1".equals(jenisRawat(d)) && d.eksekutif
                && s.aktif(KlaimSetting.FITUR_EKSEKUTIF)
                && d.saklar("eksekutif") != KlaimData.Saklar.NONAKTIF) {
            return "1";
        }
        if (!"1".equals(jenisRawat(d)) && d.saklar("eksekutif") == KlaimData.Saklar.AKTIF
                && s.aktif(KlaimSetting.FITUR_EKSEKUTIF)) {
            return "1";
        }
        String k = t(d.kelasRawat);
        return k.isEmpty() ? "3" : k;
    }

    private static boolean payorKhusus(String payor) {
        String p = t(payor);
        return p.equals("71") || p.equals("72") || p.equals("74") || p.equals("75");
    }

    private static JSONObject apgarMenit(int[] v) {
        JSONObject o = new JSONObject();
        p(o, "appearance", v[0]);
        p(o, "pulse", v[1]);
        p(o, "grimace", v[2]);
        p(o, "activity", v[3]);
        p(o, "respiration", v[4]);
        return o;
    }

    private static JSONArray delivery(List<KlaimData.Kelahiran> daftar) {
        JSONArray arr = new JSONArray();
        for (KlaimData.Kelahiran k : daftar) {
            JSONObject o = new JSONObject();
            p(o, "delivery_sequence", String.valueOf(k.urutan));
            p(o, "delivery_method", t(k.cara));
            p(o, "delivery_dttm", t(k.waktu));
            p(o, "letak_janin", t(k.letakJanin));
            p(o, "kondisi", t(k.kondisi));
            p(o, "use_manual", k.manual ? "1" : "0");
            p(o, "use_forcep", k.forcep ? "1" : "0");
            p(o, "use_vacuum", k.vakum ? "1" : "0");
            String ambil = t(k.shkAmbil);
            if (!ambil.isEmpty()) {
                p(o, "shk_spesimen_ambil", ambil);
                if (ambil.equals("ya")) {
                    p(o, "shk_lokasi", t(k.shkLokasi));
                    p(o, "shk_spesimen_dttm", t(k.shkWaktu));
                } else {
                    p(o, "shk_alasan", t(k.shkAlasan));
                }
            }
            arr.put(o);
        }
        return arr;
    }

    // ------------------------------------------------------------------ validasi sebelum kirim

    /**
     * Pemeriksaan sebelum set_claim_data. Kosong = boleh dikirim.
     * Mencakup pemeriksaan form lama + aturan manual yang sering ditolak server.
     */
    public static List<String> validasi(KlaimData d, KlaimSetting s) {
        if (s == null) s = KlaimSetting.bawaan();
        List<String> galat = new ArrayList<String>();
        if (t(d.noRM).isEmpty() || t(d.noSep).isEmpty() || t(d.noKartu).isEmpty()) {
            galat.add("Nomor rekam medis / nomor SEP / nomor kartu belum terisi.");
        }
        if (d.naikKelas && "vip".equals(t(d.naikKelasKelas)) && !t(d.persenVip).matches("\\d+(\\.\\d+)?")) {
            galat.add("Persentase tambahan biaya VIP harus berupa angka.");
        }
        if (d.naikKelas && t(d.naikKelasPembayar).isEmpty()) {
            galat.add("Pembayar naik kelas belum dipilih (E2064).");
        }
        long masuk = waktu(d.tglMasuk), pulang = waktu(d.tglPulang);
        if (masuk < 0) galat.add("Tanggal masuk tidak valid (format yyyy-MM-dd HH:mm:ss).");
        if (pulang < 0) galat.add("Tanggal pulang tidak valid (format yyyy-MM-dd HH:mm:ss).");
        if (masuk >= 0 && pulang >= 0 && pulang < masuk) {
            galat.add("Tanggal pulang lebih awal dari tanggal masuk (E2012).");
        }
        if (t(d.coderNik).isEmpty()) {
            galat.add("NIK coder belum terdaftar untuk user ini (E2005).");
        }
        if ("73".equals(t(d.payorId)) && s.aktif(KlaimSetting.FITUR_BAYI_73)
                && d.saklar("bayi") != KlaimData.Saklar.NONAKTIF && t(d.bayiLahirStatusCd).isEmpty()) {
            galat.add("Jaminan bayi baru lahir: status bayi (tanpa/dengan kelainan) belum dipilih.");
        }
        if (d.persalinan && s.aktif(KlaimSetting.FITUR_PERSALINAN)) {
            for (KlaimData.Kelahiran k : d.kelahiran) {
                if (waktu(k.waktu) < 0) galat.add("Kelahiran ke-" + k.urutan + ": waktu lahir tidak valid.");
                if ("ya".equals(t(k.shkAmbil)) && (t(k.shkLokasi).isEmpty() || waktu(k.shkWaktu) < 0)) {
                    galat.add("Kelahiran ke-" + k.urutan + ": lokasi/waktu pengambilan SHK belum lengkap.");
                }
                if ("tidak".equals(t(k.shkAmbil)) && t(k.shkAlasan).isEmpty()) {
                    galat.add("Kelahiran ke-" + k.urutan + ": alasan SHK tidak diambil belum dipilih.");
                }
            }
        }
        return galat;
    }

    // ------------------------------------------------------------------ method lain

    public static JSONObject newClaim(KlaimData d) {
        JSONObject data = new JSONObject();
        p(data, "nomor_kartu", t(d.noKartu));
        p(data, "nomor_sep", t(d.noSep));
        p(data, "nomor_rm", t(d.noRM));
        p(data, "nama_pasien", t(d.namaPasien));
        p(data, "tgl_lahir", t(d.tglLahir) + " 00:00:00");
        p(data, "gender", "L".equals(t(d.jenisKelamin)) ? "1" : "2");
        return bungkus(meta("new_claim"), data);
    }

    /** diagnosa iDRG/INACBG: kode dipisah '#'. INACBG kosong dikirim '#' (sama dengan form lama untuk prosedur). */
    public static JSONObject idrgDiagnosaSet(String sep, String kode) {
        return metaSep("idrg_diagnosa_set", sep, "diagnosa", t(kode));
    }

    public static JSONObject idrgProcedureSet(String sep, String kode) {
        return metaSep("idrg_procedure_set", sep, "procedure", t(kode));
    }

    public static JSONObject inacbgDiagnosaSet(String sep, String kode) {
        return metaSep("inacbg_diagnosa_set", sep, "diagnosa", t(kode));
    }

    public static JSONObject inacbgProcedureSet(String sep, String kode) {
        return metaSep("inacbg_procedure_set", sep, "procedure", t(kode).isEmpty() ? "#" : t(kode));
    }

    public static JSONObject grouper(String sep, String grouper, int stage, String tambahanKunci, String tambahanNilai) {
        JSONObject m = meta("grouper");
        p(m, "stage", String.valueOf(stage));
        p(m, "grouper", grouper);
        JSONObject data = new JSONObject();
        p(data, "nomor_sep", t(sep));
        if (tambahanKunci != null) p(data, tambahanKunci, tambahanNilai == null ? "" : tambahanNilai);
        return bungkus(m, data);
    }

    public static JSONObject grouperIdrg1(String sep) { return grouper(sep, "idrg", 1, null, null); }
    public static JSONObject grouperIdrg2(String sep, String topupCodes) { return grouper(sep, "idrg", 2, "topup_codes", topupCodes); }
    public static JSONObject grouperInacbg1(String sep) { return grouper(sep, "inacbg", 1, null, null); }
    public static JSONObject grouperInacbg2(String sep, String specialCmg) { return grouper(sep, "inacbg", 2, "special_cmg", specialCmg); }

    /** Gabungkan kode special CMG terpilih dengan '#', abaikan yang kosong (= buildSpecialCmg lama). */
    public static String specialCmg(String... kode) {
        StringBuilder sb = new StringBuilder();
        for (String k : kode) {
            if (k == null || k.trim().isEmpty() || k.toLowerCase().contains("none")) continue;
            if (sb.length() > 0) sb.append('#');
            sb.append(k.split(":", 2)[0].trim());
        }
        return sb.toString();
    }

    public static JSONObject sepSaja(String method, String sep) {
        JSONObject data = new JSONObject();
        p(data, "nomor_sep", t(sep));
        return bungkus(meta(method), data);
    }

    public static JSONObject idrgGrouperFinal(String sep) { return sepSaja("idrg_grouper_final", sep); }
    public static JSONObject idrgGrouperReedit(String sep) { return sepSaja("idrg_grouper_reedit", sep); }
    public static JSONObject idrgToInacbgImport(String sep) { return sepSaja("idrg_to_inacbg_import", sep); }
    public static JSONObject inacbgGrouperFinal(String sep) { return sepSaja("inacbg_grouper_final", sep); }
    public static JSONObject inacbgGrouperReedit(String sep) { return sepSaja("inacbg_grouper_reedit", sep); }
    public static JSONObject reeditClaim(String sep) { return sepSaja("reedit_claim", sep); }
    public static JSONObject sendClaimIndividual(String sep) { return sepSaja("send_claim_individual", sep); }

    /**
     * send_claim (manual WS 5.10.7 no. 22, kirim kolektif ke data center).
     * @param jenisRawat 1 = ranap, 2 = rajal, 3 = keduanya
     * @param jenisTanggal 1 = tanggal pulang, 2 = tanggal grouping
     */
    public static JSONObject sendClaim(String dari, String sampai, String jenisRawat, String jenisTanggal) {
        JSONObject data = new JSONObject();
        p(data, "start_dt", t(dari));
        p(data, "stop_dt", t(sampai));
        p(data, "jenis_rawat", t(jenisRawat));
        p(data, "date_type", t(jenisTanggal));
        return bungkus(meta("send_claim"), data);
    }
    public static JSONObject claimPrint(String sep) { return sepSaja("claim_print", sep); }
    public static JSONObject getClaimData(String sep) { return sepSaja("get_claim_data", sep); }
    public static JSONObject getClaimStatus(String sep) { return sepSaja("get_claim_status", sep); }
    public static JSONObject sitbInvalidate(String sep) { return sepSaja("sitb_invalidate", sep); }

    public static JSONObject claimFinal(String sep, String coderNik) {
        JSONObject data = new JSONObject();
        p(data, "nomor_sep", t(sep));
        p(data, "coder_nik", t(coderNik));
        return bungkus(meta("claim_final"), data);
    }

    public static JSONObject deleteClaim(String sep, String coderNik) {
        JSONObject data = new JSONObject();
        p(data, "nomor_sep", t(sep));
        p(data, "coder_nik", t(coderNik));
        return bungkus(meta("delete_claim"), data);
    }

    public static JSONObject sitbValidate(String sep, String noSitb) {
        JSONObject data = new JSONObject();
        p(data, "nomor_sep", t(sep));
        p(data, "nomor_register_sitb", t(noSitb));
        return bungkus(meta("sitb_validate"), data);
    }

    public static JSONObject satusehatEncounterSet(String sep, List<String> encounters) {
        JSONObject m = meta("satusehat_encounter_set");
        p(m, "nomor_sep", t(sep));
        JSONObject data = new JSONObject();
        p(data, "encounters", new JSONArray(encounters));
        return bungkus(m, data);
    }

    // ------------------------------------------------------------------ bantu

    /**
     * put tanpa checked exception: Lib/java-json.jar (org.json lama) mendeklarasikan JSONException sebagai
     * checked. Kunci di kelas ini selalu bukan null, jadi galat hanya mungkin untuk angka NaN/Infinity.
     */
    static JSONObject p(JSONObject o, String kunci, Object nilai) {
        try {
            return o.put(kunci, nilai);
        } catch (org.json.JSONException e) {
            throw new IllegalArgumentException("JSON tidak sah pada kunci " + kunci + ": " + e.getMessage(), e);
        }
    }

    private static JSONObject meta(String method) {
        JSONObject m = new JSONObject();
        p(m, "method", method);
        return m;
    }

    private static JSONObject metaSep(String method, String sep, String kunci, String nilai) {
        JSONObject m = meta(method);
        p(m, "nomor_sep", t(sep));
        JSONObject data = new JSONObject();
        p(data, kunci, nilai);
        return bungkus(m, data);
    }

    private static JSONObject bungkus(JSONObject meta, JSONObject data) {
        JSONObject o = new JSONObject();
        p(o, "metadata", meta);
        p(o, "data", data);
        return o;
    }

    private static Object angka(String v) {
        try {
            return Integer.valueOf(t(v));
        } catch (NumberFormatException e) {
            return t(v);
        }
    }

    /** Waktu dalam milidetik, -1 bila format salah. */
    static long waktu(String v) {
        if (v == null || v.trim().isEmpty()) return -1;
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        f.setLenient(false);
        try {
            return f.parse(v.trim()).getTime();
        } catch (ParseException e) {
            return -1;
        }
    }

    static String t(String v) {
        return v == null ? "" : v.trim();
    }
}
