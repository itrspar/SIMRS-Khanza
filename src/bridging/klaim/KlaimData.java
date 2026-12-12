package bridging.klaim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [juli] Model satu klaim E-Klaim (iDRG/INACBG) — satu sumber kebenaran untuk tampilan dan JSON.
 * Semua nilai disimpan sebagai teks "siap kirim" (kode, bukan label combo), sehingga
 * {@link KlaimJson} tidak bergantung pada komponen Swing.
 *
 * Ditulis dengan sintaks Java 8 agar bisa dibagikan ke RS lain yang masih memakai JDK lama.
 * Rancangan: RANCANGAN_FORM_KLAIM_IDRG.md §3, §6.
 */
public class KlaimData {

    // ---- identitas & klaim ----
    public String noRawat = "";
    public String noRM = "";
    public String namaPasien = "";
    public String tglLahir = "";          // yyyy-MM-dd
    public String jenisKelamin = "";      // L / P
    public String noKartu = "";
    public String noSep = "";
    public String coderNik = "";
    public String kodeTarif = "";         // koneksiDB.KELASRSEKLAIM()

    // ---- jaminan ----
    public String payorId = "3";          // 3, 71..77
    public String payorCd = "JKN";
    public String cobCd = "#";

    // ---- pelayanan ----
    public String jenisRawat = "1";       // 1 ranap, 2 rajal (3 tidak berlaku di 5.10.x → dinormalkan)
    public String kelasRawat = "3";       // hak kelas 1/2/3
    public boolean eksekutif = false;     // SEP rajal eksekutif
    public String tglMasuk = "";          // yyyy-MM-dd HH:mm:ss
    public String tglPulang = "";
    public String caraMasuk = "";         // kode cara masuk (gp, hosp-trans, mp, ...)
    public String statusPulang = "";      // discharge_status 1..5
    public String namaDokter = "";
    public String sistole = "";
    public String diastole = "";
    public String adlSubAcute = "";
    public String adlChronic = "";

    // ---- ICU & ventilator ----
    public boolean icu = false;
    public String icuLos = "";
    public String ventilatorHour = "";
    public boolean ventilator = false;
    public String ventilatorMulai = "";   // yyyy-MM-dd HH:mm:ss
    public String ventilatorSelesai = "";

    // ---- naik kelas ----
    public boolean naikKelas = false;
    public String naikKelasKelas = "";    // kelas_1 / kelas_2 / vip / vvip
    public String naikKelasLos = "";
    public String naikKelasPembayar = ""; // peserta / pemberi_kerja / asuransi_tambahan
    public String persenVip = "";

    // ---- lain-lain klinis ----
    public boolean hemodialisa = false;
    public String dializerSingleUse = "0"; // 0/1 (indeks combo lama)
    public String kantongDarah = "";
    public String beratLahir = "";
    public String tarifPoliEks = "";

    // ---- apgar ----
    public boolean apgar = false;
    public final int[] apgarMenit1 = new int[5]; // appearance, pulse, grimace, activity, respiration
    public final int[] apgarMenit5 = new int[5];

    // ---- persalinan ----
    public boolean persalinan = false;
    public String usiaKehamilan = "";
    public String gravida = "";
    public String partus = "";
    public String abortus = "";
    public String onsetKontraksi = "";    // spontan / induksi / non_spontan_non_induksi
    public final List<Kelahiran> kelahiran = new ArrayList<Kelahiran>();

    // ---- parameter baru 5.10.x (dikirim hanya bila bagian aktif & fitur dinyalakan) ----
    public String alteplaseInd = "";      // "" = tidak dikirim; "0"/"1"
    public String nomorKartuT = "";       // nik, kitas, paspor, kartu_jkn, kk, unhcr, kelurahan, dinsos, dinkes, sjp, klaim_ibu, lainnya
    public String bayiLahirStatusCd = ""; // 1 tanpa kelainan, 2 dengan kelainan

    // ---- TB / SITB (tidak masuk set_claim_data; dikirim lewat sitb_validate) ----
    public String noSitb = "";
    public String hasilAkhirTB = "";      // dari label_tb (Belum/Gagal/...), kosong bila tidak ada

    // ---- info tampilan (tidak dikirim) ----
    public String statusLanjut = "";      // Ralan / Ranap (reg_periksa)
    public String kdPoliSep = "";         // bridging_sep.kdpolitujuan
    public String noRawatBayi = "";       // ranap_gabung.no_rawat2

    // ---- tarif RS (urutan sama dengan manual) ----
    public final Map<String, String> tarif = new LinkedHashMap<String, String>();

    /** Status bagian kontekstual (§7a): kunci bagian → otomatis/on/off. */
    public final Map<String, Saklar> bagian = new LinkedHashMap<String, Saklar>();

    public enum Saklar { OTOMATIS, AKTIF, NONAKTIF }

    public static final String[] KUNCI_TARIF = {
        "prosedur_non_bedah", "prosedur_bedah", "konsultasi", "tenaga_ahli", "keperawatan",
        "penunjang", "radiologi", "laboratorium", "pelayanan_darah", "rehabilitasi", "kamar",
        "rawat_intensif", "obat", "obat_kronis", "obat_kemoterapi", "alkes", "bmhp", "sewa_alat"
    };

    /** Nama bagian kontekstual yang dikenal (§7a). */
    public static final String[] BAGIAN = {
        "eksekutif", "icu", "hd", "darah", "apgar", "persalinan", "alteplase",
        "bayi", "identitas_khusus", "tb", "naik_kelas", "adl"
    };

    public KlaimData() {
        for (String k : KUNCI_TARIF) {
            tarif.put(k, "0");
        }
    }

    /** Saklar bagian; bagian yang tak pernah disetel = OTOMATIS. */
    public Saklar saklar(String namaBagian) {
        Saklar s = bagian.get(namaBagian);
        return s == null ? Saklar.OTOMATIS : s;
    }

    /** Bagian aktif = dipaksa aktif, atau otomatis dan terdeteksi. */
    public boolean bagianAktif(String namaBagian, boolean terdeteksi) {
        Saklar s = saklar(namaBagian);
        if (s == Saklar.AKTIF) return true;
        if (s == Saklar.NONAKTIF) return false;
        return terdeteksi;
    }

    /** Satu kelahiran untuk persalinan.delivery (manual 5.10.x). */
    public static class Kelahiran {
        public int urutan = 1;
        public String cara = "vaginal";        // vaginal / sc
        public String waktu = "";              // yyyy-MM-dd HH:mm:ss
        public String letakJanin = "kepala";   // kepala / sungsang / lintang
        public String kondisi = "livebirth";   // livebirth / stillbirth
        public boolean manual = false;
        public boolean forcep = false;
        public boolean vakum = false;
        public String shkAmbil = "";           // ya / tidak / "" (tidak dikirim)
        public String shkLokasi = "";          // tumit / vena
        public String shkWaktu = "";
        public String shkAlasan = "";          // tidak-dapat / akses-sulit
    }
}
