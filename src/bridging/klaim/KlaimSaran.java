package bridging.klaim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [juli] Saran kode diagnosa/prosedur iDRG dari data kunjungan — hanya usulan, koder tetap memilih.
 *
 * <p>Sumber (urutan = urutan tampil):
 * <ol>
 *   <li>Diagnosa/prosedur dokter kunjungan ini ({@code diagnosa_pasien}/{@code prosedur_pasien}).</li>
 *   <li>Resume medis rajal/ranap ({@code resume_pasien}, {@code resume_pasien_ranap}, kolom kd_diagnosa_* / kd_prosedur_*).</li>
 *   <li>Riwayat klaim iDRG pasien 12 bulan sebelum kunjungan: hanya menguatkan kode yang sudah disarankan, tidak menambah kode.</li>
 *   <li>Prosedur: aturan kata kunci nama tindakan/radiologi/operasi + riwayat koding RS ({@link KlaimRangkuman}).</li>
 * </ol>
 * Kode yang tidak ada atau tidak berlaku (VALIDCODE=0, mis. O80, E11, A09) di master iDRG tidak disarankan apa adanya;
 * diganti usulan kode turunan yang berlaku. Kode yang sudah ada di daftar koding disaring oleh panel.
 */
public class KlaimSaran {

    private static final int MAKS_TURUNAN = 8;

    private final Connection koneksi;
    private final KlaimRepo repo;

    public KlaimSaran(Connection koneksi, KlaimRepo repo) {
        this.koneksi = koneksi;
        this.repo = repo;
    }

    /** @param idrg true = master iDRG (ICD *_IM); false = INACBG. */
    public List<KlaimKoding.Kode> saran(String noRawat, String noRM, boolean diagnosa, boolean idrg) {
        return saran(noRawat, noRM, diagnosa, idrg, null);
    }

    /** @param d data klaim yang sedang diisi (boleh null): ventilator & kantong darah untuk aturan prosedur. */
    public List<KlaimKoding.Kode> saran(String noRawat, String noRM, boolean diagnosa, boolean idrg, KlaimData d) {
        String sistem = new KlaimKoding(diagnosa, idrg).sistem();
        Map<String, KlaimKoding.Kode> hasil = new LinkedHashMap<String, KlaimKoding.Kode>();
        String rawat = noRawat == null ? "" : noRawat.trim();

        // 0a. kunjungan kontrol rawat jalan (surat kontrol BPJS): pola koding RS → Z09.0/Z09.8 sebagai diagnosa utama
        if (diagnosa && idrg) {
            KlaimRepo.Kontrol kt = repo.kunjunganKontrol(rawat);
            if (kt != null) masuk(hasil, sistem, kt.kode, kt.pascaOperasi ? "Kontrol pasca operasi" : "Kontrol", 1);
        }
        // 0. Surat Jaminan Pelayanan (data_sjp): diisi dokter dengan kode IDRG — sumber utama koding iDRG
        boolean sjpAda = false;
        if (repo.adaTabel("data_sjp")) {
            for (String[] kolom : kolomResume("data_sjp", rawat, diagnosa ? "kd_diagnosa" : "kd_prosedur")) {
                String v = kolom[1] == null ? "" : kolom[1].trim();
                if (v.isEmpty() || v.equals("-")) continue;
                sjpAda = true;
                // kode SJP yang konsisten dibuang koder RS (KlaimPola): tetap disarankan, diberi tanda
                KlaimPola.Koreksi kr = KlaimPola.koreksi(v);
                masuk(hasil, sistem, v, (kolom[0].endsWith("_utama") ? "SJP (utama)" : "SJP")
                        + (kr == null ? "" : "; Koreksi RS " + kr.dibuang + "/" + kr.muncul + (kr.ganti.isEmpty() ? "" : " → " + kr.ganti)), 1);
            }
        }
        // 1. dokter
        if (diagnosa) {
            for (String[] b : baris("select kd_penyakit,prioritas from diagnosa_pasien where no_rawat=? order by prioritas", rawat)) {
                masuk(hasil, sistem, b[0], "1".equals(b[1]) ? "Dx utama dokter" : "Dx dokter", 1);
            }
        } else {
            for (String[] b : baris("select kode,jumlah from prosedur_pasien where no_rawat=? order by prioritas", rawat)) {
                masuk(hasil, sistem, b[0], "Px dokter", (int) Math.max(1, KlaimRepo.angka(b[1])));
            }
        }
        // 2. resume medis
        String awalan = diagnosa ? "kd_diagnosa" : "kd_prosedur";
        for (String t : new String[]{"resume_pasien", "resume_pasien_ranap"}) {
            if (!repo.adaTabel(t)) continue;
            String label = "Resume " + (t.endsWith("ranap") ? "ranap" : "rajal");
            for (String[] kolom : kolomResume(t, rawat, awalan)) {
                masuk(hasil, sistem, kolom[1], label + (kolom[0].endsWith("_utama") ? " (utama)" : ""), 1);
            }
        }
        // 2b. indikasi klinis kunjungan ini: istilah penilaian (A) CPPT → kode (kamus terverifikasi KlaimIndikasi).
        //     Kode yang sudah ada di SJP/dokter mendapat keterangan "didukung CPPT"; yang belum = saran konfirmasi dokter.
        if (diagnosa && idrg) {
            for (String[] s : KlaimIndikasi.saran(koneksi, rawat)) masuk(hasil, sistem, s[0], "Indikasi CPPT: " + s[1], 1);
        }
        // 2c. pola koding RS (KlaimPola, dipelajari dari klaim final produksi): koder mengikuti SJP, jadi pola hanya
        //     MENAMBAH kode bila SJP sisi ini kosong; bila SJP ada, hanya menguatkan kode yang sudah disarankan.
        if (idrg) {
            for (KlaimPola.Aturan a : KlaimPola.saran(KlaimPola.fitur(koneksi, rawat), diagnosa)) {
                String s = "Pola RS " + a.persen() + " " + a.bersama + "/" + a.peluang + ": " + a.uraianFitur().replace(";", ",");
                if (!sjpAda) {
                    masuk(hasil, sistem, a.kode, s, 1);
                } else {
                    KlaimKoding.Kode ada = hasil.get(a.kode.toUpperCase());
                    if (ada != null && !ada.keterangan.contains("Pola RS")) ada.keterangan = ada.keterangan + "; " + s;
                }
            }
        }
        // 3. riwayat klaim iDRG pasien (diagnosa saja)
        // Hanya menguatkan kode yang SUDAH disarankan dokumen kunjungan ini (SJP/dokter/resume/kontrol), tidak menambah
        // kode baru: data produksi 2026 (2.935 klaim) — riwayat yang tidak ada di SJP sekarang dipakai koder 3 dari 1.914
        // (0,2%), termasuk penyakit kronis. Hanya klaim SEBELUM kunjungan ini, 1 tahun ke belakang dari tanggal kunjungan.
        if (diagnosa && idrg && noRM != null && !noRM.trim().isEmpty() && !hasil.isEmpty()) {
            String sql = "select d.icd10,count(*) n,max(r.tgl_registrasi) from idrg_diagnosa d inner join bridging_sep s on s.no_sep=d.no_sep "
                    + "inner join reg_periksa r on r.no_rawat=s.no_rawat "
                    + "inner join reg_periksa ini on ini.no_rawat=? "
                    + "where r.no_rkm_medis=? and r.no_rawat<>ini.no_rawat and r.tgl_registrasi<=ini.tgl_registrasi "
                    + "and r.tgl_registrasi>=date_sub(ini.tgl_registrasi,interval 1 year) group by d.icd10";
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setString(1, rawat);
                ps.setString(2, noRM.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        KlaimKoding.Kode ada = hasil.get(rs.getString(1) == null ? "" : rs.getString(1).trim().toUpperCase());
                        String s = "Riwayat klaim " + rs.getInt(2) + "x";
                        if (ada != null && !ada.keterangan.contains("Riwayat klaim")) ada.keterangan = ada.keterangan + "; " + s;
                    }
                }
            } catch (SQLException e) {
                System.out.println("Notif KlaimSaran riwayat : " + e);
            }
        }
        // 4–5. prosedur: aturan bawaan pada nama tindakan/radiologi/operasi + riwayat koding RS (KlaimRangkuman)
        if (!diagnosa) {
            for (KlaimRangkuman.Usulan u : new KlaimRangkuman(koneksi, repo).usulanProsedur(rawat, d)) {
                masuk(hasil, sistem, u.kode, u.sumber, 1);
            }
        }
        List<KlaimKoding.Kode> l = new ArrayList<KlaimKoding.Kode>(hasil.values());
        if (diagnosa) urutkanKaidah(l);
        return l;
    }

    /**
     * Urutan sesuai kaidah koding INA-CBG/iDRG (stabil, urutan dokter dalam satu kelas dipertahankan):
     * 0 kunjungan kontrol (Z09.x utama) · 1 diagnosa utama dokter (SJP/diagnosa/resume) · 2 diagnosa sekunder
     * terdokumentasi · 3 indikasi klinis CPPT yang belum di SJP (konfirmasi dokter) · 4 kode gejala R bila sudah ada
     * diagnosa pasti · 5 kode yang tidak boleh jadi utama (manifestasi/asterisk, sebab luar V–Y, Z37 hasil persalinan).
     */
    static void urutkanKaidah(List<KlaimKoding.Kode> l) {
        boolean adaPasti = false;
        for (KlaimKoding.Kode k : l) if (!k.kode.toUpperCase().startsWith("R") && kelasSumber(k.keterangan) <= 2) adaPasti = true;
        final boolean pasti = adaPasti;
        l.sort((a, b) -> Integer.compare(kelas(a, pasti), kelas(b, pasti)));
    }

    static int kelas(KlaimKoding.Kode k, boolean adaDiagnosaPasti) {
        String kode = k.kode.toUpperCase();
        String ket = k.keterangan == null ? "" : k.keterangan;
        if (ket.endsWith(" · bukan utama") || "N".equalsIgnoreCase(k.accpdx) || kode.startsWith("Z37")
                || (kode.length() > 0 && "VWXY".indexOf(kode.charAt(0)) >= 0) || "*".equals(k.asterisk) || "1".equals(k.asterisk)) {
            return 5;
        }
        int s = kelasSumber(ket);
        if (kode.startsWith("R") && adaDiagnosaPasti && s >= 1) return 4;
        if (ket.contains("Koreksi RS ") && s >= 1) return 4; // kode SJP yang lazim dibuang koder RS → ke bawah
        return s;
    }

    /** Kelas dari sumber saran; "Ganti X · sumber" mengikuti sumbernya. */
    private static int kelasSumber(String ket) {
        String k = ket == null ? "" : ket;
        if (k.startsWith("Ganti ") && k.contains(" · ")) k = k.substring(k.indexOf(" · ") + 3);
        if (k.startsWith("Kontrol")) return 0;
        if (k.startsWith("SJP (utama)") || k.startsWith("Dx utama dokter") || k.contains("(utama)")) return 1;
        if (k.startsWith("SJP") || k.startsWith("Dx dokter") || k.startsWith("Resume") || k.startsWith("Px dokter")) return 2;
        return 3;
    }

    // ------------------------------------------------------------------ label untuk petugas

    /**
     * Keterangan sumber (kode internal, dipakai logika "Ambil kode SJP") → kalimat yang mudah dibaca petugas.
     * Contoh: "Ganti K01.1 (tak berlaku) · Dx utama dokter" → "Pengganti K01.1 (tidak berlaku di iDRG) ← diagnosa utama dokter".
     */
    public static String labelMudah(String ket) {
        if (ket == null || ket.isEmpty()) return "";
        String catatan = "";
        if (ket.endsWith(" · bukan utama")) {
            ket = ket.substring(0, ket.length() - " · bukan utama".length());
            catatan = "  [tidak boleh jadi diagnosa utama]";
        }
        if (ket.startsWith("Ganti ")) {
            int titik = ket.indexOf(" · ");
            String depan = titik > 0 ? ket.substring(6, titik) : ket.substring(6);
            String asal = titik > 0 ? ket.substring(titik + 3) : "";
            String kode = depan.contains(" ") ? depan.substring(0, depan.indexOf(' ')) : depan;
            String sebab = depan.contains("tak ada") ? "tidak ada di iDRG" : "tidak berlaku di iDRG";
            return "Pengganti " + kode + " (" + sebab + ")" + (asal.isEmpty() ? "" : " ← " + gabungan(asal)) + catatan;
        }
        return gabungan(ket) + catatan;
    }

    /** Penjelasan lengkap untuk tooltip. */
    public static String penjelasan(String ket) {
        if (ket == null) return "";
        if (ket.startsWith("Ganti ")) {
            String depan = ket.indexOf(" · ") > 0 ? ket.substring(6, ket.indexOf(" · ")) : ket.substring(6);
            String kode = depan.contains(" ") ? depan.substring(0, depan.indexOf(' ')) : depan;
            return "<html>Kode asli <b>" + kode + "</b> tidak bisa dipakai di iDRG (ICD-10/ICD-9-CM IM).<br>"
                    + "Sistem menyarankan kode turunannya yang berlaku — pilih SATU yang sesuai dokumentasi.<br>"
                    + "Asal kode asli: " + gabungan(ket.indexOf(" · ") > 0 ? ket.substring(ket.indexOf(" · ") + 3) : "-") + "</html>";
        }
        if (ket.startsWith("Kontrol")) {
            return "<html>Kunjungan rawat jalan ini memakai <b>surat kontrol BPJS</b>.<br>"
                    + "Pola koding RS: kunjungan kontrol dikode <b>Z09.0</b> (kunjungan asal ada operasi) atau <b>Z09.8</b> (tanpa operasi)<br>"
                    + "sebagai diagnosa utama; diagnosa penyakit dari dokter tetap dimasukkan sebagai diagnosa sekunder.<br>"
                    + "Klik ganda / Enter untuk menambahkan.</html>";
        }
        if (ket.startsWith("Indikasi CPPT: ")) {
            return "<html>Penilaian (A) di <b>CPPT kunjungan ini</b> menyebut <b>" + ket.substring(15).split("; ")[0] + "</b>,"
                    + " tetapi kodenya belum ada di SJP / diagnosa dokter.<br>"
                    + "Tambahkan hanya bila dokter memang menegakkan diagnosa itu (kaidah koding: kode harus didukung dokumentasi dokter).<br>"
                    + "Klik ganda / Enter untuk menambahkan.</html>";
        }
        if (ket.contains("Pola RS ") || ket.contains("Koreksi RS ")) {
            return "<html>Disarankan karena: " + gabungan(ket) + "<br>"
                    + "<i>Pola koder RS</i> dipelajari dari klaim final RS Des 2025–Okt 2026: persen = seberapa sering koder memakai kode ini<br>"
                    + "bila tanda tersebut ada. Koder RS hampir selalu mengikuti SJP; pola hanya menambah kode bila SJP kosong.<br>"
                    + "Klik ganda / Enter untuk menambahkan.</html>";
        }
        return "<html>Disarankan karena: " + gabungan(ket) + "<br>Klik ganda / Enter untuk menambahkan.</html>";
    }

    private static String gabungan(String ket) {
        StringBuilder sb = new StringBuilder();
        for (String s : ket.split("; ")) {
            String m = satu(s.trim());
            if (m.isEmpty()) continue;
            if (sb.length() > 0) sb.append(" + ");
            sb.append(m);
        }
        // hanya dari CPPT (belum ada di SJP/diagnosa dokter/resume): kode tak ditulis dokter → perlu konfirmasi
        if (ket.startsWith("Indikasi CPPT: ") && !ket.contains("; SJP") && !ket.contains("; Dx") && !ket.contains("; Resume")) {
            return "indikasi klinis di CPPT (" + ket.substring(15).split("; ")[0] + ") — belum ada di SJP, konfirmasi ke dokter"
                    + (ket.contains("; Riwayat klaim") ? " + " + satu(ket.substring(ket.indexOf("; Riwayat klaim") + 2)) : "");
        }
        // hanya dari pola RS (SJP kosong): bukan dokumentasi dokter → konfirmasi
        if (ket.startsWith("Pola RS ") && !ket.contains("; SJP") && !ket.contains("; Dx") && !ket.contains("; Resume") && !ket.contains("; Px")) {
            return sb + " — SJP kosong, konfirmasi ke dokter/dokumen";
        }
        return sb.toString();
    }

    private static String satu(String s) {
        if (s.equals("Kontrol pasca operasi")) return "kunjungan kontrol pasca operasi (surat kontrol BPJS) → jadikan diagnosa utama";
        if (s.equals("Kontrol")) return "kunjungan kontrol (surat kontrol BPJS) → jadikan diagnosa utama";
        if (s.equals("SJP (utama)")) return "SJP dokter (diagnosa utama)";
        if (s.equals("SJP")) return "SJP dokter";
        if (s.equals("Dx utama dokter")) return "diagnosa utama dokter";
        if (s.equals("Dx dokter")) return "diagnosa dokter";
        if (s.equals("Px dokter")) return "prosedur dokter";
        if (s.startsWith("Resume ")) {
            String r = s.substring(7).replace("rajal", "rawat jalan").replace("ranap", "rawat inap").replace(" (utama)", ", utama");
            return "resume " + r;
        }
        if (s.startsWith("Indikasi CPPT: ")) return "didukung CPPT (" + s.substring(15) + ")";
        if (s.startsWith("Riwayat klaim ")) return "juga pernah diklaim " + s.substring(14) + " (1 tahun sebelum kunjungan ini)";
        if (s.startsWith("Pola RS ")) {
            // "Pola RS 96% 201/209: lab "X"" → "pola koder RS: lab "X" (96% dari 209 klaim)"
            int c = s.indexOf(": ");
            String[] a = s.substring(8, c > 0 ? c : s.length()).split(" ");
            String dari = a.length > 1 && a[1].contains("/") ? a[1].substring(a[1].indexOf('/') + 1) : "";
            return "pola koder RS: " + (c > 0 ? s.substring(c + 2) : "") + " (" + a[0] + (dari.isEmpty() ? "" : " dari " + dari + " klaim") + ")";
        }
        if (s.startsWith("Koreksi RS ")) {
            String isi = s.substring(11);
            String[] nm = (isi.contains(" ") ? isi.substring(0, isi.indexOf(' ')) : isi).split("/");
            String ganti = isi.contains("→") ? isi.substring(isi.indexOf('→') + 1).trim() : "";
            return "PERHATIAN: koder RS biasanya membuang kode ini dari SJP" + (nm.length == 2 ? " (" + nm[0] + " dari " + nm[1] + " klaim)" : "")
                    + (ganti.isEmpty() ? "" : ", diganti " + ganti);
        }
        if (s.startsWith("Aturan: ")) return "tindakan \"" + s.substring(8) + "\"";
        if (s.startsWith("Riwayat RS ")) {
            int c = s.indexOf(':');
            String angka = c > 0 ? s.substring(11, c).trim() : "";
            String nama = c > 0 ? s.substring(c + 1).trim() : "";
            String[] nm = angka.split("/");
            return "biasa dipakai koder RS untuk \"" + nama + "\"" + (nm.length == 2 ? " (" + nm[0] + " dari " + nm[1] + " kunjungan)" : "");
        }
        return s;
    }

    /** Tambah satu saran; kode tidak berlaku → usulan turunan. Sumber berulang digabung. */
    private void masuk(Map<String, KlaimKoding.Kode> hasil, String sistem, String kodeMentah, String sumber, int jumlah) {
        String kode = kodeMentah == null ? "" : kodeMentah.trim();
        if (kode.isEmpty() || kode.equals("-")) return;
        KlaimKoding.Kode m = repo.infoIcd(sistem, kode);
        if (m != null && !"0".equals(m.valid)) {
            m.jumlah = jumlah;
            m.keterangan = sumber + catatanMaster(m);
            gabung(hasil, m, sumber);
            return;
        }
        // tidak ada / tidak berlaku: turunan dari kode itu, atau dari kategori 3 karakter
        List<KlaimKoding.Kode> turunan = repo.turunanIcd(sistem, kode, MAKS_TURUNAN);
        if (turunan.isEmpty() && kode.length() > 3) {
            String kategori = kode.contains(".") ? kode.substring(0, kode.indexOf('.')) : kode.substring(0, 3);
            turunan = repo.turunanIcd(sistem, kategori, MAKS_TURUNAN);
        }
        String sebab = m == null ? "tak ada di iDRG" : "tak berlaku";
        for (KlaimKoding.Kode t : turunan) {
            t.jumlah = jumlah;
            String s = "Ganti " + kode + " (" + sebab + ") · " + sumber;
            t.keterangan = s + catatanMaster(t);
            gabung(hasil, t, s);
        }
    }

    private static void gabung(Map<String, KlaimKoding.Kode> hasil, KlaimKoding.Kode k, String sumber) {
        KlaimKoding.Kode ada = hasil.get(k.kode.toUpperCase());
        if (ada == null) {
            hasil.put(k.kode.toUpperCase(), k);
        } else if (!ada.keterangan.contains(sumber)) {
            ada.keterangan = ada.keterangan + "; " + sumber;
        }
    }

    private static String catatanMaster(KlaimKoding.Kode m) {
        return "N".equalsIgnoreCase(m.accpdx) ? " · bukan utama" : "";
    }

    /** Pasangan {kolom, kode} dari kolom kd_diagnosa_* / kd_prosedur_* resume (kolom dibaca dari metadata, aman beda versi). */
    private List<String[]> kolomResume(String tabel, String noRawat, String awalan) {
        List<String[]> hasil = new ArrayList<String[]>();
        // nama tabel dari daftar tetap di atas, bukan dari input
        try (PreparedStatement ps = koneksi.prepareStatement("select * from " + tabel + " where no_rawat=?")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        String kol = md.getColumnLabel(i).toLowerCase();
                        if (!kol.startsWith(awalan)) continue;
                        String v = rs.getString(i);
                        if (v != null && !v.trim().isEmpty()) hasil.add(new String[]{kol, v.trim()});
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimSaran.resume : " + e);
        }
        return hasil;
    }

    private List<String[]> baris(String sql, String p1) {
        return baris2(sql, p1, null);
    }

    private List<String[]> baris2(String sql, String p1, String p2) {
        List<String[]> hasil = new ArrayList<String[]>();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, p1);
            if (p2 != null) ps.setString(2, p2);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(new String[]{rs.getString(1) == null ? "" : rs.getString(1), rs.getString(2) == null ? "" : rs.getString(2)});
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimSaran : " + e);
        }
        return hasil;
    }
}
