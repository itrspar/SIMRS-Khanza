package bridging.klaim;

import java.util.List;
import org.json.JSONObject;

/**
 * [juli] Pemanggil web service E-Klaim 5.10.x untuk form klaim baru.
 *
 * <ul>
 *   <li>Tidak menampilkan dialog: setiap panggilan mengembalikan {@link Hasil} (ok, kode, pesan, respons),
 *       tampilan diputuskan oleh form.</li>
 *   <li>Request/response diarsipkan ke {@code idrg_klaim_arsip} bila tabel ada dan {@code log_respons}=1 (kriteria 25).</li>
 *   <li>Pengiriman lewat {@link Pengirim} sehingga dapat diganti tiruan saat uji (tanpa server).</li>
 *   <li>Panggil dari thread latar, bukan EDT.</li>
 * </ul>
 */
public class KlaimLayanan {

    /** Pengirim request JSON (belum terenkripsi) → respons JSON (sudah didekripsi). */
    public interface Pengirim {
        JSONObject kirim(String requestJson) throws Exception;
    }

    /** Batas tunggu jawaban E-Klaim (grouper bisa lambat); bawaan ApiINACBG tanpa batas → form bisa menunggu selamanya. */
    static final int BATAS_TUNGGU_MS = 90000;

    /** Pengirim bawaan: {@code bridging.ApiINACBG} (kunci & URL dari koneksiDB, tidak disalin ke sini). */
    public static Pengirim pengirimEklaim() {
        return new Pengirim() {
            // turunan hanya untuk memasang batas waktu; enkripsi/URL/kunci tetap milik ApiINACBG (file bawaan tidak diubah)
            private final bridging.ApiINACBG api = new bridging.ApiINACBG() {
                @Override
                public org.springframework.web.client.RestTemplate getRest()
                        throws java.security.NoSuchAlgorithmException, java.security.KeyManagementException {
                    javax.net.ssl.SSLContext ctx = javax.net.ssl.SSLContext.getInstance("TLS");
                    ctx.init(null, new javax.net.ssl.TrustManager[]{new javax.net.ssl.X509TrustManager() {
                        public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkServerTrusted(java.security.cert.X509Certificate[] c, String a) { }
                        public void checkClientTrusted(java.security.cert.X509Certificate[] c, String a) { }
                    }}, new java.security.SecureRandom());
                    org.springframework.http.client.HttpComponentsClientHttpRequestFactory f =
                            new org.springframework.http.client.HttpComponentsClientHttpRequestFactory();
                    f.setHttpClient(fungsi.KlienHttp.percayaSemua(ctx, BATAS_TUNGGU_MS));
                    return new org.springframework.web.client.RestTemplate(f);
                }
            };

            @Override
            public JSONObject kirim(String requestJson) throws Exception {
                if (!bridging.ApiINACBG.isServerReachable()) {
                    throw new java.net.ConnectException("Server E-Klaim tidak dapat dijangkau. Pastikan aplikasi E-Klaim berjalan, lalu coba kembali.");
                }
                return api.request(requestJson);
            }
        };
    }

    /** Hasil satu panggilan. */
    public static class Hasil {
        public final String metode;
        public final boolean ok;
        /** "200" bila sukses; kode galat server (E20xx) bila ada; "KONEKSI"/"GALAT" untuk galat di sisi SIMRS. */
        public final String kode;
        public final String pesan;
        public final JSONObject respons;

        Hasil(String metode, boolean ok, String kode, String pesan, JSONObject respons) {
            this.metode = metode;
            this.ok = ok;
            this.kode = kode == null ? "" : kode;
            this.pesan = pesan == null ? "" : pesan;
            this.respons = respons;
        }

        /** Objek "response" dari server, atau objek kosong. */
        public JSONObject data() {
            return respons != null && respons.optJSONObject("response") != null
                    ? respons.optJSONObject("response") : new JSONObject();
        }

        /** Pesan untuk ditampilkan: pesan server + penjelasan & saran dari {@link KlaimGalat}. */
        public String pesanTampil() {
            return ok ? pesan : KlaimGalat.pesan(kode, pesan);
        }

        @Override
        public String toString() {
            return metode + " → " + (ok ? "OK" : "GAGAL") + " [" + kode + "] " + pesan;
        }
    }

    private final Pengirim pengirim;
    private final KlaimRepo repo;
    private final KlaimSetting setting;

    public KlaimLayanan(Pengirim pengirim, KlaimRepo repo, KlaimSetting setting) {
        this.pengirim = pengirim;
        this.repo = repo;
        this.setting = setting == null ? KlaimSetting.bawaan() : setting;
    }

    private volatile String permintaanTerakhir = "";
    private volatile String responsTerakhir = "";

    /** JSON request terakhir (tanpa kunci) — untuk Panel Respons. */
    public String permintaanTerakhir() { return permintaanTerakhir; }

    /** JSON response terakhir — untuk Panel Respons. */
    public String responsTerakhir() { return responsTerakhir; }

    /** Kirim satu request (sudah dirakit oleh {@link KlaimJson}). */
    public Hasil kirim(JSONObject request) {
        JSONObject meta = request.optJSONObject("metadata");
        String metode = meta == null ? "" : meta.optString("method", "");
        String sep = sepDari(request);
        String req = request.toString();
        permintaanTerakhir = req;
        responsTerakhir = "";
        JSONObject resp = null;
        Hasil h;
        try {
            resp = pengirim.kirim(req);
            h = tafsir(metode, resp);
        } catch (Exception e) {
            System.out.println("Notif KlaimLayanan " + metode + " : " + e);
            h = galatPanggil(metode, e);
        }
        responsTerakhir = resp == null ? h.kode + " " + h.pesan : resp.toString();
        if (repo != null && setting.aktif(KlaimSetting.LOG_RESPONS)) {
            repo.arsip(sep, metode, h.kode, req, resp == null ? h.pesan : resp.toString());
        }
        return h;
    }

    /**
     * Golongkan galat pemanggilan (bukan galat dari server) menjadi kode yang dijelaskan {@link KlaimGalat}:
     * KONEKSI, TIMEOUT, KUNCI, HTTP, RESPON, GALAT. Pesan teknis asli tetap dicatat di log/arsip.
     */
    static Hasil galatPanggil(String metode, Throwable e) {
        Throwable t = e;
        for (int i = 0; i < 6 && t != null; i++) {
            if (t instanceof java.net.SocketTimeoutException || t instanceof java.util.concurrent.TimeoutException
                    || t.getClass().getSimpleName().contains("Timeout")) {
                return new Hasil(metode, false, "TIMEOUT", "E-Klaim tidak menjawab dalam " + (BATAS_TUNGGU_MS / 1000) + " detik.", null);
            }
            if (t instanceof java.net.ConnectException || t instanceof java.net.UnknownHostException
                    || t instanceof java.net.NoRouteToHostException) {
                return new Hasil(metode, false, "KONEKSI", "Server E-Klaim tidak dapat dijangkau.", null);
            }
            if (t instanceof org.springframework.web.client.HttpStatusCodeException) {
                int s = ((org.springframework.web.client.HttpStatusCodeException) t).getStatusCode().value();
                return new Hasil(metode, false, "HTTP", "Server E-Klaim menjawab HTTP " + s + ".", null);
            }
            String m = t.getMessage() == null ? "" : t.getMessage();
            if (m.contains("SIGNATURE_NOT_MATCH") || m.contains("Decryption error") || m.contains("256-bit key")) {
                return new Hasil(metode, false, "KUNCI", "Respons E-Klaim tidak dapat dibuka dengan kunci enkripsi SIMRS.", null);
            }
            if (m.contains("Malformed response") || m.contains("not valid Base64") || m.contains("Empty response")
                    || t instanceof org.json.JSONException) {
                return new Hasil(metode, false, "RESPON", "Respons E-Klaim tidak dikenali (bukan data terenkripsi yang sah).", null);
            }
            t = t.getCause();
        }
        String m = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        return new Hasil(metode, false, "GALAT", "Gagal memanggil E-Klaim: " + m, null);
    }

    /** Baca metadata respons: code 200 = sukses; galat dari metadata.error_no. */
    static Hasil tafsir(String metode, JSONObject resp) {
        JSONObject m = resp == null ? null : resp.optJSONObject("metadata");
        if (m == null) {
            return new Hasil(metode, false, "GALAT", "Respons E-Klaim tidak memuat metadata.", resp);
        }
        int code = m.optInt("code", -1);
        String pesan = m.optString("message", "");
        if (code == 200) {
            return new Hasil(metode, true, "200", pesan, resp);
        }
        String errorNo = m.optString("error_no", "");
        return new Hasil(metode, false, errorNo.isEmpty() ? String.valueOf(code) : errorNo, pesan, resp);
    }

    private static String sepDari(JSONObject request) {
        JSONObject meta = request.optJSONObject("metadata");
        JSONObject data = request.optJSONObject("data");
        if (meta != null && meta.has("nomor_sep")) return meta.optString("nomor_sep");
        if (data != null && data.has("nomor_sep")) return data.optString("nomor_sep");
        return "";
    }

    // ------------------------------------------------------------------ alur gabungan

    /**
     * new_claim lalu catat id ke inacbg_klaim_baru (sama dengan klaimbaru() lama).
     * Galat "Duplikasi" (E2007) dianggap sukses: klaim memang sudah ada di server.
     */
    public Hasil newClaim(KlaimData d) {
        Hasil h = kirim(KlaimJson.newClaim(d));
        if (h.ok && repo != null) {
            JSONObject r = h.data();
            if (r.has("patient_id")) {
                repo.catatKlaimBaru(d.noSep, r.opt("patient_id") + "", r.opt("admission_id") + "",
                        r.opt("hospital_admission_id") + "");
            }
        }
        if (!h.ok && (h.kode.equals("E2007") || h.pesan.contains("Duplikasi"))) {
            return new Hasil(h.metode, true, h.kode, h.pesan, h.respons);
        }
        return h;
    }

    /**
     * set_claim_data setelah validasi lokal. Bila validasi gagal tidak ada yang dikirim.
     * Sukses → inacbg_data_terkirim diperbarui (sama dengan form lama).
     */
    public Hasil setClaimData(KlaimData d) {
        List<String> galat = KlaimJson.validasi(d, setting);
        if (!galat.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String g : galat) sb.append("- ").append(g).append('\n');
            return new Hasil("set_claim_data", false, "VALIDASI", sb.toString().trim(), null);
        }
        Hasil h = kirim(KlaimJson.setClaimData(d, setting));
        if (h.ok && repo != null) {
            repo.catatDataTerkirim(d.noSep, d.coderNik);
        }
        return h;
    }

    // ------------------------------------------------------------------ method tunggal

    public Hasil idrgDiagnosaSet(String sep, String kode)     { return kirim(KlaimJson.idrgDiagnosaSet(sep, kode)); }
    public Hasil idrgProcedureSet(String sep, String kode)    { return kirim(KlaimJson.idrgProcedureSet(sep, kode)); }
    public Hasil grouperIdrg1(String sep)                      { return kirim(KlaimJson.grouperIdrg1(sep)); }
    public Hasil grouperIdrg2(String sep, String topup)        { return kirim(KlaimJson.grouperIdrg2(sep, topup)); }
    public Hasil idrgGrouperFinal(String sep)                  { return kirim(KlaimJson.idrgGrouperFinal(sep)); }
    public Hasil idrgGrouperReedit(String sep)                 { return kirim(KlaimJson.idrgGrouperReedit(sep)); }
    public Hasil idrgToInacbgImport(String sep)                { return kirim(KlaimJson.idrgToInacbgImport(sep)); }
    public Hasil inacbgDiagnosaSet(String sep, String kode)   { return kirim(KlaimJson.inacbgDiagnosaSet(sep, kode)); }
    public Hasil inacbgProcedureSet(String sep, String kode)  { return kirim(KlaimJson.inacbgProcedureSet(sep, kode)); }
    public Hasil grouperInacbg1(String sep)                    { return kirim(KlaimJson.grouperInacbg1(sep)); }
    public Hasil grouperInacbg2(String sep, String cmg)        { return kirim(KlaimJson.grouperInacbg2(sep, cmg)); }
    public Hasil inacbgGrouperFinal(String sep)                { return kirim(KlaimJson.inacbgGrouperFinal(sep)); }
    public Hasil inacbgGrouperReedit(String sep)               { return kirim(KlaimJson.inacbgGrouperReedit(sep)); }
    public Hasil claimFinal(String sep, String coderNik)       { return kirim(KlaimJson.claimFinal(sep, coderNik)); }
    public Hasil deleteClaim(String sep, String coderNik)      { return kirim(KlaimJson.deleteClaim(sep, coderNik)); }
    public Hasil reeditClaim(String sep)                       { return kirim(KlaimJson.reeditClaim(sep)); }
    public Hasil sendClaimIndividual(String sep)               { return kirim(KlaimJson.sendClaimIndividual(sep)); }
    public Hasil sendClaim(String dari, String sampai, String jenisRawat, String jenisTanggal) {
        return kirim(KlaimJson.sendClaim(dari, sampai, jenisRawat, jenisTanggal));
    }
    public Hasil claimPrint(String sep)                        { return kirim(KlaimJson.claimPrint(sep)); }
    public Hasil getClaimData(String sep)                      { return kirim(KlaimJson.getClaimData(sep)); }
    public Hasil getClaimStatus(String sep)                    { return kirim(KlaimJson.getClaimStatus(sep)); }
    public Hasil sitbValidate(String sep, String noSitb)       { return kirim(KlaimJson.sitbValidate(sep, noSitb)); }
    public Hasil sitbInvalidate(String sep)                    { return kirim(KlaimJson.sitbInvalidate(sep)); }

    /** satusehat_encounter_set; tanpa encounter → tidak dikirim (kode "TANPA_ENCOUNTER"). */
    public Hasil satusehatEncounterSet(String sep, List<String> encounters) {
        if (encounters == null || encounters.isEmpty()) {
            return new Hasil("satusehat_encounter_set", false, "TANPA_ENCOUNTER", "Encounter SatuSehat belum ada.", null);
        }
        return kirim(KlaimJson.satusehatEncounterSet(sep, encounters));
    }
}
