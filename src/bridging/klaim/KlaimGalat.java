package bridging.klaim;

import java.util.HashMap;
import java.util.Map;

/**
 * [juli] Kamus kode galat E-Klaim (Manual WS 5.10.x) → penjelasan & saran tindakan dalam Bahasa Indonesia.
 * Pesan asli server tetap ditampilkan berdampingan; kamus ini hanya menambah petunjuk.
 * Galat baru cukup ditambahkan di {@link #KAMUS}.
 */
public final class KlaimGalat {

    private KlaimGalat() {}

    private static final Map<String, String[]> KAMUS = new HashMap<String, String[]>();

    private static void d(String kode, String arti, String saran) {
        KAMUS.put(kode, new String[]{arti, saran});
    }

    static {
        d("E2001", "Method tidak dikenal server.", "Versi E-Klaim server mungkin lebih lama dari yang didukung SIMRS; perbarui E-Klaim atau matikan fitur terkait di Pengaturan Klaim iDRG.");
        d("E2002", "Klaim belum final.", "Finalkan klaim terlebih dahulu.");
        d("E2003", "Nomor SEP terduplikasi.", "SEP sudah dipakai klaim lain di E-Klaim; periksa data di web E-Klaim.");
        d("E2004", "Klaim dengan nomor SEP ini belum ada di E-Klaim.", "Tekan Grouping iDRG agar data klaim dikirim (new_claim). Bila tetap muncul, hapus catatan klaim lokal SEP ini lalu ulangi.");
        d("E2005", "NIK coder masih kosong.", "Daftarkan NIK coder user ini di master Coder NIK INACBG.");
        d("E2006", "NIK coder tidak ditemukan di E-Klaim.", "Pastikan NIK coder terdaftar sebagai coder di web E-Klaim.");
        d("E2007", "Duplikasi klaim.", "Klaim sudah ada; lanjutkan dengan set data klaim, tidak perlu klaim baru.");
        d("E2008", "Nomor RM tidak ditemukan.", "Periksa nomor rekam medis pasien.");
        d("E2009", "Klaim sudah final.", "Lakukan Edit klaim (reedit) bila memang perlu diubah.");
        d("E2010", "Nomor SEP baru sudah terpakai.", "Periksa SEP pengganti.");
        d("E2011", "Klaim tidak bisa diubah.", "Klaim sudah final/terkirim; lakukan Edit klaim bila diizinkan.");
        d("E2012", "Tanggal tidak valid.", "Periksa tanggal masuk dan pulang (pulang tidak boleh sebelum masuk).");
        d("E2013", "Lama rawat tidak valid.", "Periksa tanggal masuk/pulang dan lama rawat ICU/naik kelas.");
        d("E2014", "Kode tarif tidak valid.", "Periksa pengaturan kelas tarif RS (KELASRSEKLAIM).");
        d("E2015", "Kode RS belum disetup di E-Klaim.", "Lengkapi setup rumah sakit di web E-Klaim.");
        d("E2017", "Klaim belum di-grouping.", "Lakukan grouping terlebih dahulu.");
        d("E2018", "Klaim masih belum final.", "Finalkan klaim terlebih dahulu.");
        d("E2020", "Web service BPJS tidak merespons.", "Bukan kesalahan data klaim; coba lagi nanti atau cek koneksi E-Klaim ke BPJS.");
        d("E2027", "Rumah sakit belum terdaftar.", "Periksa setup RS di E-Klaim.");
        d("E2028", "Jenis rawat tidak valid.", "Jenis rawat hanya 1 (rawat inap) atau 2 (rawat jalan); IGD dikirim sebagai rawat jalan.");
        d("E2030", "Parameter tidak lengkap.", "Periksa isian wajib klaim.");
        d("E2031", "Key mismatch.", "Kunci enkripsi E-Klaim di setting SIMRS tidak cocok dengan server; hubungi IT.");
        d("E2033", "Parameter payor_id kosong.", "Pilih jaminan.");
        d("E2051", "Parameter payor_id kosong.", "Pilih jaminan.");
        d("E2053", "Nomor klaim ibu tidak valid.", "Untuk jaminan bayi baru lahir isi nomor kartu ibu dan nomor_kartu_t = klaim_ibu.");
        d("E2054", "Parameter bayi_lahir_status_cd tidak valid.", "Pilih status bayi: 1 tanpa kelainan / 2 dengan kelainan.");
        d("E2062", "Lama rawat kelas upgrade melebihi total lama rawat.", "Perbaiki lama naik kelas.");
        d("E2064", "Pembayar naik kelas masih kosong.", "Pilih pembayar naik kelas.");
        d("E2065", "Naik kelas dari kelas 3 tidak diperkenankan.", "Matikan naik kelas atau periksa hak kelas.");
        d("E2066", "Pasien TB belum divalidasi SITB.", "Isi nomor register SITB lalu tekan Validasi, kemudian ulangi grouping/final.");
        // galat di sisi SIMRS / jaringan (bukan kode server)
        d("KONEKSI", "Server E-Klaim tidak terjangkau.", "Pastikan aplikasi E-Klaim berjalan dan jaringan ke server E-Klaim tersambung, lalu ulangi. Tidak ada data yang berubah.");
        d("TIMEOUT", "E-Klaim terlalu lama menjawab.", "Permintaan mungkin SUDAH diproses server. Tekan \"Sinkron E-Klaim\" untuk melihat status sebenarnya sebelum mengulang.");
        d("KUNCI", "Kunci enkripsi tidak cocok.", "Kunci E-Klaim di setting SIMRS berbeda dengan server (atau URL menunjuk server lain); hubungi IT.");
        d("HTTP", "Alamat/layanan E-Klaim menolak permintaan.", "Periksa URL web service E-Klaim di setting SIMRS dan status server E-Klaim; hubungi IT.");
        d("RESPON", "Jawaban E-Klaim tidak dikenali.", "Server mungkin sedang galat/pemeliharaan atau URL salah. Lihat tombol Respons/arsip, lalu ulangi atau hubungi IT.");
        d("VALIDASI", "Data klaim belum lengkap/valid.", "Perbaiki isian yang disebutkan; belum ada yang dikirim ke E-Klaim.");
        d("E2099","Galat tidak diketahui di server E-Klaim.", "Lihat pesan asli dan log E-Klaim.");
    }

    /** Arti singkat kode; null bila tidak dikenal. */
    public static String arti(String kode) {
        String[] v = kode == null ? null : KAMUS.get(kode.trim());
        return v == null ? null : v[0];
    }

    /** Saran tindakan; null bila tidak dikenal. */
    public static String saran(String kode) {
        String[] v = kode == null ? null : KAMUS.get(kode.trim());
        return v == null ? null : v[1];
    }

    /** Pesan siap tampil: pesan server + arti + saran (bila kode dikenal). */
    public static String pesan(String kode, String pesanServer) {
        StringBuilder sb = new StringBuilder();
        if (pesanServer != null && !pesanServer.trim().isEmpty()) {
            sb.append(pesanServer.trim());
        }
        String[] v = kode == null ? null : KAMUS.get(kode.trim());
        if (v != null) {
            if (sb.length() > 0) sb.append("\n\n");
            sb.append(kode.trim()).append(": ").append(v[0]).append("\nSaran: ").append(v[1]);
        } else if (kode != null && !kode.trim().isEmpty() && sb.indexOf(kode.trim()) < 0) {
            sb.append(" (").append(kode.trim()).append(")");
        }
        return sb.toString();
    }

    /** Pesan galat menandakan hasil grouping tidak valid (ungroupable dsb.) — sama dengan kata kunci form lama. */
    public static boolean tandaTidakValid(String teks) {
        if (teks == null) return false;
        String t = teks.trim().toLowerCase();
        return t.contains("ungroupable") || t.contains("unrelated") || t.contains("gagal")
                || t.contains("error") || t.contains("failed") || t.contains("invalid");
    }

    /**
     * Versi INACBG: deskripsi CBG berbahasa Indonesia ("GAGAL JANTUNG", "GAGAL GINJAL" adalah kelompok sah),
     * jadi kata "gagal" TIDAK dipakai. Form lama juga hanya memeriksa "ungroupable" untuk INACBG.
     */
    public static boolean tandaTidakValidInacbg(String teks) {
        if (teks == null) return false;
        String t = teks.trim().toLowerCase();
        return t.contains("ungroupable") || t.contains("unrelated") || t.contains("error") || t.contains("invalid");
    }
}
