
package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpStatusCodeException;

/**
 * [juli] SATUSEHAT Rekam Medis Elektronik (SSRME) v2.0 -- logika saja, tanpa tampilan.
 *
 * Alur (juknis SSRME 1 Sep 2026):
 *  1. token OAuth client_credentials (ApiSatuSehat.TokenSatuSehat)
 *  2. POST /ssrme/v2/ntl/chl -> verificationUrl (halaman tempat petugas mengisi Kode Akses
 *     6 karakter dari SATUSEHAT Mobile pasien; mode darurat: type_medical_summary=EMERGENCY)
 *  3. POST /ssrme/v2/ntl/shl -> shlinkUrl (halaman RME Nasional), hanya sesudah consent tercatat
 *
 * Prinsip keamanan juknis: token & shlinkUrl tidak ditulis ke log; log hanya memuat status HTTP
 * dan request_id. JSON dirakit lewat ObjectMapper (nama berisi tanda kutip tidak merusak body).
 */
public class SatuSehatSSRME {

    /** Hasil satu panggilan API. */
    public static class Hasil {
        public boolean ok;
        public String url = "";
        public String pesan = "";
        /** CONSENT_REQUIRED, dst. -- kosong bila tidak ada. */
        public String kode = "";
        public String requestId = "";
        /** HTTP status bila ditolak server; 0 bila tidak ada. */
        public int status = 0;
        /** true bila kegagalan mungkin sementara (jaringan, 5xx, consent baru dicatat) sehingga layak dicoba ulang. */
        public boolean sementara = false;
    }

    private final sekuel Sequel = new sekuel();
    private final ObjectMapper mapper = new ObjectMapper();

    /** Base URL SSRME. Property URLSSRMESATUSEHAT bila diisi; kalau tidak, diturunkan dari URLAUTHSATUSEHAT. */
    public static String baseUrl() {
        String u = koneksiDB.URLSSRMESATUSEHAT();
        if (u.isEmpty()) {
            u = koneksiDB.URLAUTHSATUSEHAT().replace("/oauth2/v1", "");
            // Juknis hanya menyebut host stg dan prod; host "-dev" tidak punya endpoint SSRME.
            u = u.replace("api-satusehat-dev.", "api-satusehat-stg.");
        }
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        return u;
    }

    /** Langkah 2: minta tautan consent. */
    public Hasil mintaConsent(String noRawat, String noRm, boolean darurat) {
        return panggil("/ssrme/v2/ntl/chl", noRawat, noRm, darurat);
    }

    /** Langkah 3: minta tautan RME Nasional (consent harus sudah tercatat). */
    public Hasil bukaRme(String noRawat, String noRm) {
        Hasil ditolak = periksaHubunganDokter(noRawat, noRm);
        if (ditolak != null) {
            return ditolak;
        }
        // Persetujuan yang baru dicatat kadang belum langsung terbaca server, dan jaringan bisa
        // gagal sesaat: coba ulang otomatis (maks 3x, jeda 2 dtk) hanya untuk kegagalan sementara.
        Hasil h = null;
        for (int i = 1; i <= 3; i++) {
            h = panggil("/ssrme/v2/ntl/shl", noRawat, noRm, false);
            if (h.ok || !h.sementara || i == 3) {
                break;
            }
            System.out.println("SSRME shl percobaan " + i + " gagal sementara, ulangi...");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return h;
    }

    /**
     * Pembatasan buka RME Nasional (kerahasiaan pasien): user harus dokter yang berhubungan dengan kunjungan.
     * Rawat jalan: dokter registrasi. Rawat inap: dokter registrasi atau salah satu DPJP (dpjp_ranap).
     * Tanpa No.Rawat (menu Riwayat) dipakai kunjungan terakhir pasien. Admin Utama dikecualikan (jalur uji).
     * Mengembalikan null bila boleh, atau Hasil penolakan (kode AKSES_DITOLAK, tercatat di ssrme_log oleh pemanggil).
     */
    private Hasil periksaHubunganDokter(String noRawat, String noRm) {
        String kd = akses.getkode();
        if ("Admin Utama".equals(kd)) {
            return null;
        }
        String rawat = noRawat == null ? "" : noRawat.trim();
        if (rawat.isEmpty()) {
            rawat = Sequel.cariIsi("select reg_periksa.no_rawat from reg_periksa where reg_periksa.no_rkm_medis=? "
                    + "and reg_periksa.stts<>'Batal' order by reg_periksa.tgl_registrasi desc, reg_periksa.jam_reg desc limit 1", noRm);
        }
        boolean boleh = false;
        if (!rawat.isEmpty()) {
            String dokterReg = Sequel.cariIsi("select reg_periksa.kd_dokter from reg_periksa where reg_periksa.no_rawat=?", rawat);
            String lanjut = Sequel.cariIsi("select reg_periksa.status_lanjut from reg_periksa where reg_periksa.no_rawat=?", rawat);
            boleh = !kd.isEmpty() && kd.equals(dokterReg);
            if (!boleh && "Ranap".equalsIgnoreCase(lanjut)) {
                boleh = Sequel.cariInteger("select count(*) from dpjp_ranap where dpjp_ranap.no_rawat=? and dpjp_ranap.kd_dokter=?", rawat, kd) > 0;
            }
        }
        if (boleh) {
            return null;
        }
        Hasil h = new Hasil();
        h.kode = "AKSES_DITOLAK";
        h.pesan = "Akses ditolak: rekam medis nasional hanya dapat dibuka oleh dokter yang tercatat pada kunjungan pasien "
                + "(dokter registrasi, atau DPJP untuk rawat inap).";
        System.out.println("SSRME buka RME ditolak: user=" + kd + " no_rawat=" + rawat);
        return h;
    }

    private Hasil panggil(String path, String noRawat, String noRm, boolean darurat) {
        Hasil h = new Hasil();
        try {
            String nik = Sequel.cariIsi("select pasien.no_ktp from pasien where pasien.no_rkm_medis=?", noRm);
            String nmPasien = Sequel.cariIsi("select pasien.nm_pasien from pasien where pasien.no_rkm_medis=?", noRm);
            if (nik.trim().isEmpty()) {
                h.pesan = "NIK pasien kosong di data SIMRS.";
                return h;
            }
            SatuSehatCekNIK cek = new SatuSehatCekNIK();
            String idPasien = cek.tampilIDPasien(nik.trim());
            if (idPasien.isEmpty()) {
                h.sementara = true; // pencarian IHS menelan error jaringan sebagai "kosong"
                h.pesan = "Pasien belum terdaftar di SATUSEHAT (IHS Number tidak ditemukan).";
                return h;
            }

            // Practitioner = user yang login, agar yang tercatat di Kemenkes sesuai pelaku sebenarnya.
            // Pengecualian jalur uji: Admin Utama memakai dokter dari data kunjungan
            // (DPJP rawat inap, lalu dokter registrasi, lalu kunjungan terakhir pasien).
            String kdDokter = akses.getkode();
            if ("Admin Utama".equals(kdDokter)) {
                kdDokter = "";
                if (noRawat != null && !noRawat.trim().isEmpty()) {
                    kdDokter = Sequel.cariIsi("select dpjp_ranap.kd_dokter from dpjp_ranap where dpjp_ranap.no_rawat=? limit 1", noRawat);
                    if (kdDokter.isEmpty()) {
                        kdDokter = Sequel.cariIsi("select reg_periksa.kd_dokter from reg_periksa where reg_periksa.no_rawat=?", noRawat);
                    }
                }
                if (kdDokter.isEmpty()) {
                    kdDokter = Sequel.cariIsi("select reg_periksa.kd_dokter from reg_periksa where reg_periksa.no_rkm_medis=? "
                            + "order by reg_periksa.tgl_registrasi desc, reg_periksa.jam_reg desc limit 1", noRm);
                }
                if (kdDokter.isEmpty()) {
                    h.pesan = "Jalur uji Admin Utama: dokter kunjungan tidak ditemukan.";
                    return h;
                }
            }
            String nikDokter = Sequel.cariIsi("select pegawai.no_ktp from pegawai where pegawai.nik=?", kdDokter);
            String nmDokter = Sequel.cariIsi("select pegawai.nama from pegawai where pegawai.nik=?", kdDokter);
            if (nikDokter.trim().isEmpty()) {
                h.pesan = "NIK " + (nmDokter.isEmpty() ? kdDokter : nmDokter + " (" + kdDokter + ")")
                        + " kosong di data pegawai. Lengkapi NIK pegawai agar dapat dikirim ke SATUSEHAT sebagai Practitioner.";
                return h;
            }
            String idDokter = cek.tampilIDParktisi(nikDokter.trim());
            if (idDokter.isEmpty()) {
                h.sementara = true;
                h.pesan = "Dokter " + nmDokter + " belum terdaftar sebagai Practitioner SATUSEHAT.";
                return h;
            }

            Map<String, String> body = new LinkedHashMap<String, String>();
            body.put("patient_id", idPasien);
            body.put("patient_name", nmPasien);
            body.put("practitioner_id", idDokter);
            body.put("practitioner_name", nmDokter);
            body.put("organization_id", koneksiDB.IDSATUSEHAT());
            body.put("organization_name", akses.getnamars());
            if (darurat) {
                body.put("type_medical_summary", "EMERGENCY");
            }

            ApiSatuSehat api = new ApiSatuSehat();
            String token = api.TokenSatuSehat();
            if (token == null || token.isEmpty()) {
                h.sementara = true;
                h.pesan = "Gagal mendapatkan token SATUSEHAT. Periksa Client ID/Secret dan koneksi internet.";
                return h;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Bearer " + token);
            HttpEntity<String> req = new HttpEntity<String>(mapper.writeValueAsString(body), headers);

            String resp;
            try {
                resp = api.getRest().exchange(baseUrl() + path, HttpMethod.POST, req, String.class).getBody();
            } catch (HttpStatusCodeException ex) {
                Hasil g = galat(ex, path);
                if ("NAKES_BUKAN_ORG".equals(g.kode)) {
                    // sebut nama + asal dokter yang dikirim agar admin tahu siapa yang perlu dikaitkan ke organisasi
                    String asal = kdDokter.equals(akses.getkode()) ? "user yang login" : "DPJP kunjungan";
                    g.pesan = g.pesan.replace("Tenaga kesehatan yang login", "Tenaga kesehatan " + nmDokter + " (" + asal + ")");
                }
                return g;
            }
            JsonNode root = mapper.readTree(resp);
            h.requestId = root.path("request_id").asText();
            JsonNode data = root.path("data");
            h.url = data.path(path.endsWith("/chl") ? "verificationUrl" : "shlinkUrl").asText();
            h.ok = (root.path("success").isMissingNode() || root.path("success").asBoolean()) && !h.url.isEmpty();
            h.pesan = h.ok ? root.path("message").asText() : "Respon SATUSEHAT tidak berisi tautan: " + root.path("message").asText();
            if (h.ok && data.path("partial").asBoolean()) {
                h.pesan += " (data sebagian: " + data.path("warnings").toString() + ")";
            }
            System.out.println("SSRME " + path + " ok=" + h.ok + " request_id=" + h.requestId);
        } catch (Exception e) {
            h.ok = false;
            h.pesan = "Gagal menghubungi SATUSEHAT: " + e.getMessage();
            h.sementara = true;
            System.out.println("SSRME " + path + " gagal: " + e);
        }
        return h;
    }

    /** Menerjemahkan error 4xx/5xx: bentuk success/message/data.code, fault.faultstring, dan 500 berisi message. */
    private Hasil galat(HttpStatusCodeException ex, String path) {
        Hasil h = new Hasil();
        String isi = ex.getResponseBodyAsString();
        int status = ex.getStatusCode().value();
        h.status = status;
        h.sementara = status >= 500 || status == 403 || status == 429;
        String pesan = "";
        try {
            JsonNode n = mapper.readTree(isi);
            h.requestId = n.path("request_id").asText();
            if (h.requestId.isEmpty()) {
                h.requestId = n.path("fault").path("detail").path("request_id").asText();
            }
            h.kode = n.path("data").path("code").asText();
            if (n.path("data").isTextual()) {
                pesan = n.path("data").asText();
            }
            if (pesan.isEmpty()) {
                pesan = n.path("message").asText();
            }
            if (pesan.isEmpty()) {
                pesan = n.path("fault").path("faultstring").asText();
            }
        } catch (Exception ignored) {
        }
        System.out.println("SSRME " + path + " HTTP " + status + " kode=" + h.kode + " request_id=" + h.requestId);

        if ("CONSENT_REQUIRED".equals(h.kode) || (status == 403 && pesan.toLowerCase().contains("consent"))) {
            h.kode = "CONSENT_REQUIRED";
            h.pesan = "Pasien belum memberikan persetujuan. Minta pasien membuat Kode Akses di SATUSEHAT Mobile "
                    + "(wajib sudah KYC), lalu masukkan kodenya di halaman persetujuan.";
        } else if (pesan.toLowerCase().contains("belum dibagikan")) {
            h.kode = "RESUME_BELUM_DIBAGIKAN";
            h.pesan = "Pasien belum mengaktifkan berbagi resume medis. Minta pasien: (1) buka aplikasi SATUSEHAT Mobile, "
                    + "(2) pastikan sudah verifikasi identitas (KYC), (3) aktifkan 'Bagikan Resume Medis' di pengaturan aplikasi, "
                    + "lalu coba lagi.";
        } else if (pesan.toLowerCase().contains("failed to create consent health link")) {
            h.kode = "CHL_GAGAL_SERVER";
            h.pesan = "SATUSEHAT gagal membuat tautan persetujuan (HTTP " + status + "). Kemungkinan pasien belum KYC atau belum "
                    + "mengaktifkan 'Bagikan Resume Medis' di SATUSEHAT Mobile. Bila sudah, coba lagi sebentar lagi atau "
                    + "laporkan ID permintaan ke helpdesk@kemkes.go.id.";
        } else if (pesan.toLowerCase().contains("tidak terdaftar sebagai organization")) {
            h.kode = "NAKES_BUKAN_ORG";
            h.pesan = "Tenaga kesehatan yang login belum terdaftar di organisasi RS pada SATUSEHAT. "
                    + "Hubungi admin SATUSEHAT RS untuk mendaftarkan/mengaitkan NIK-nya ke organisasi RS. Detail server: " + pesan;
        } else if (status == 401) {
            h.pesan = "Token SATUSEHAT tidak valid/kedaluwarsa (401). Periksa Client ID/Secret dan lingkungan (stg/prod).";
        } else if (pesan.toLowerCase().contains("wrong organization")) {
            h.pesan = "Organization ID tidak sesuai dengan credential yang dipakai (wrong organization).";
        } else if (status == 404) {
            h.pesan = "Endpoint SSRME tidak ditemukan (404). Periksa URLSSRMESATUSEHAT di setting/database.xml (harus host stg/prod).";
        } else {
            h.pesan = "SATUSEHAT HTTP " + status + (pesan.isEmpty() ? "" : ": " + pesan);
        }
        return h;
    }

    /**
     * Buka URL di jendela browser TERPISAH (profil sendiri), supaya tidak menempel ke
     * Edge/Chrome yang sedang berjalan (mis. dashboard monitor dinding). Urutan: property
     * BROWSERSSRME (edge|chrome|default); gagal -> browser bawaan sistem.
     */
    public static void bukaDiBrowser(String url) throws Exception {
        String pilih = koneksiDB.BROWSERSSRME(); // edge | chrome | default | (kosong = edge lalu chrome)
        String exe = null;
        if (!pilih.equals("default")) {
            if (pilih.isEmpty() || pilih.equals("edge")) {
                exe = cariBrowser("edge");
            }
            if (exe == null && (pilih.isEmpty() || pilih.equals("chrome"))) {
                exe = cariBrowser("chrome");
            }
        }
        if (exe != null) {
            File profil = new File(System.getProperty("user.home"), ".khanza-ssrme-browser");
            // Ukuran mengikuti area kerja layar (di luar taskbar) agar jendela tidak terpotong.
            int w = 1280, h = 760, x = 20, y = 0;
            try {
                java.awt.Rectangle a = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                w = Math.min(1366, a.width - 20);
                h = a.height - 10;
                x = a.x + (a.width - w) / 2;
                y = a.y;
            } catch (Throwable headless) {
                // tanpa layar grafis: pakai ukuran bawaan di atas
            }
            new ProcessBuilder(exe, "--user-data-dir=" + profil.getAbsolutePath(),
                    "--app=" + url, "--no-first-run", "--no-default-browser-check",
                    "--window-size=" + w + "," + h, "--window-position=" + x + "," + y).start();
            return;
        }
        bukaBawaan(url);
    }

    /** Browser bawaan sistem (tab biasa). Di Linux, Desktop.browse sering tidak tersedia -> xdg-open. */
    private static void bukaBawaan(String url) throws Exception {
        try {
            if (java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
                return;
            }
        } catch (Exception ignored) {
        }
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("mac")) {
            new ProcessBuilder("open", url).start();
        } else if (os.contains("win")) {
            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
        } else {
            new ProcessBuilder("xdg-open", url).start();
        }
    }

    /** Cari berkas jalan Edge/Chrome (basis Chromium; mendukung --app) di Windows, macOS, atau Linux. */
    private static String cariBrowser(String jenis) {
        String os = System.getProperty("os.name", "").toLowerCase();
        boolean edge = jenis.equals("edge");
        if (os.contains("win")) {
            String rel = edge ? "Microsoft/Edge/Application/msedge.exe" : "Google/Chrome/Application/chrome.exe";
            String[] akar = {System.getenv("ProgramFiles(x86)"), System.getenv("ProgramFiles"), System.getenv("LOCALAPPDATA")};
            for (String a : akar) {
                if (a != null && new File(a, rel).isFile()) {
                    return new File(a, rel).getAbsolutePath();
                }
            }
            return null;
        }
        if (os.contains("mac")) {
            String p = edge ? "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge"
                    : "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
            return new File(p).isFile() ? p : null;
        }
        // Linux/Unix: cari di PATH
        String[] nama = edge ? new String[]{"microsoft-edge-stable", "microsoft-edge"}
                : new String[]{"google-chrome-stable", "google-chrome", "chromium", "chromium-browser"};
        String path = System.getenv("PATH");
        if (path != null) {
            for (String dir : path.split(File.pathSeparator)) {
                for (String n : nama) {
                    File f = new File(dir, n);
                    if (f.isFile() && f.canExecute()) {
                        return f.getAbsolutePath();
                    }
                }
            }
        }
        return null;
    }
}
