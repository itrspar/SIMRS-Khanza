package bridging.klaim;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * [juli] Pengaturan fitur klaim iDRG (RANCANGAN_FORM_KLAIM_IDRG.md §8a).
 * Nilai bawaan = perilaku form lama, sehingga bila tabel {@code idrg_klaim_setting} belum ada
 * (migrasi belum dijalankan) form tetap berjalan aman tanpa fitur baru.
 */
public class KlaimSetting {

    public static final String VERSI_EKLAIM = "versi_eklaim";
    public static final String FORM_BARU_AKTIF = "form_baru_aktif";
    public static final String FITUR_PERSALINAN = "fitur_persalinan";
    public static final String FITUR_ALTEPLASE = "fitur_alteplase";
    public static final String FITUR_BAYI_73 = "fitur_bayi_73";
    public static final String FITUR_IDENTITAS_KHUSUS = "fitur_identitas_khusus";
    public static final String FITUR_EKSEKUTIF = "fitur_eksekutif";
    public static final String FITUR_SITB_PER_SEP = "fitur_sitb_per_sep";
    public static final String FITUR_KRIS = "fitur_kris";
    public static final String WAJIB_ENCOUNTER = "wajib_encounter";
    public static final String LOG_RESPONS = "log_respons";
    public static final String SINKRON_DIAGNOSA = "sinkron_diagnosa_simrs";

    private static final Map<String, String[]> BAWAAN = new LinkedHashMap<String, String[]>();

    static {
        BAWAAN.put(VERSI_EKLAIM, new String[]{"otomatis", "otomatis = dari respons server, atau isi mis. 5.10.7"});
        BAWAAN.put(FORM_BARU_AKTIF, new String[]{"0", "0 = menu IDRG membuka form lama; 1 = form baru; 2 = tanya setiap kali"});
        BAWAAN.put(FITUR_PERSALINAN, new String[]{"0", "kirim persalinan.delivery + SHK"});
        BAWAAN.put(FITUR_ALTEPLASE, new String[]{"0", "kirim alteplase_ind"});
        BAWAAN.put(FITUR_BAYI_73, new String[]{"0", "kirim nomor_kartu_t=klaim_ibu & bayi_lahir_status_cd untuk payor 73"});
        BAWAAN.put(FITUR_IDENTITAS_KHUSUS, new String[]{"0", "kirim nomor_kartu_t untuk payor 71-75"});
        BAWAAN.put(FITUR_EKSEKUTIF, new String[]{"1", "kelas 1 untuk rajal eksekutif"});
        BAWAAN.put(FITUR_SITB_PER_SEP, new String[]{"1", "simpan/baca validasi SITB per SEP"});
        BAWAAN.put(FITUR_KRIS, new String[]{"otomatis", "tampilkan KRIS/total tarif bila dikirim server"});
        BAWAAN.put(WAJIB_ENCOUNTER, new String[]{"0", "1 = final klaim ditolak bila Encounter SatuSehat belum ada"});
        BAWAAN.put(LOG_RESPONS, new String[]{"1", "simpan request/response ke idrg_klaim_arsip"});
        BAWAAN.put(SINKRON_DIAGNOSA, new String[]{"1", "final INACBG menimpa diagnosa_pasien/prosedur_pasien & resume ranap (perilaku form lama)"});
    }

    private final Map<String, String> nilai = new LinkedHashMap<String, String>();
    private boolean dariTabel = false;

    /** Pengaturan bawaan saja (tanpa database) — dipakai uji & bila tabel belum ada. */
    public static KlaimSetting bawaan() {
        return new KlaimSetting();
    }

    public KlaimSetting() {
        for (Map.Entry<String, String[]> e : BAWAAN.entrySet()) {
            nilai.put(e.getKey(), e.getValue()[0]);
        }
    }

    /** Muat dari tabel; kunci yang tak ada di tabel memakai nilai bawaan. */
    public static KlaimSetting muat(KlaimRepo repo) {
        KlaimSetting s = new KlaimSetting();
        if (repo != null && repo.adaTabel("idrg_klaim_setting")) {
            Map<String, String> isi = repo.bacaSetting();
            for (Map.Entry<String, String> e : isi.entrySet()) {
                if (e.getValue() != null) s.nilai.put(e.getKey(), e.getValue().trim());
            }
            s.dariTabel = true;
        }
        return s;
    }

    public String get(String kunci) {
        String v = nilai.get(kunci);
        return v == null ? "" : v;
    }

    /** Untuk uji dan menu Pengaturan; tidak menyimpan ke database. */
    public KlaimSetting set(String kunci, String v) {
        nilai.put(kunci, v == null ? "" : v.trim());
        return this;
    }

    public boolean aktif(String kunci) {
        String v = get(kunci).toLowerCase();
        return v.equals("1") || v.equals("ya") || v.equals("yes") || v.equals("true");
    }

    public boolean dariTabel() {
        return dariTabel;
    }

    public Map<String, String> semua() {
        return Collections.unmodifiableMap(nilai);
    }

    public static String keterangan(String kunci) {
        String[] v = BAWAAN.get(kunci);
        return v == null ? "" : v[1];
    }

    public static String nilaiBawaan(String kunci) {
        String[] v = BAWAAN.get(kunci);
        return v == null ? "" : v[0];
    }
}
