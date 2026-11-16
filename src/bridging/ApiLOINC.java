package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URLEncoder;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Pencarian &amp; validasi kode LOINC lewat NLM Clinical Table Search Service
 * (gratis, tanpa API key / tanpa login).
 *
 *   GET https://clinicaltables.nlm.nih.gov/api/loinc_items/v3/search
 *       ?terms=&lt;kata atau kode&gt;&amp;df=LOINC_NUM,LONG_COMMON_NAME&amp;maxList=&lt;n&gt;
 *
 * Respons berupa array:
 *   [ total, ["24648-8", ...], null, [["24648-8","XR Chest PA upright"], ...] ]
 *
 * Dipakai modul Mapping Radiologi SatuSehat untuk memastikan kode LOINC yang
 * dipetakan MASIH AKTIF. Kode LOINC yang sudah di-retire ditolak SATUSEHAT:
 *   400 - "Code not found: '&lt;kode&gt;' in system http://loinc.org for element
 *          KPTLCodes,LOINCLab (RuleNumber: 10060)"
 *
 * Sejalan dengan pola {@link ApiSNOMED} (Snowstorm) untuk kode sampel SNOMED.
 */
public class ApiLOINC {

    public static final String LOINC_SYSTEM = "http://loinc.org";
    private static final String BASE_URL =
        "https://clinicaltables.nlm.nih.gov/api/loinc_items/v3/search";

    private final ObjectMapper mapper = new ObjectMapper()
        .configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);

    /** Satu hasil LOINC: kode + nama resmi (LONG_COMMON_NAME). */
    public static class Hit {
        public final String code;
        public final String display;
        public Hit(String code, String display) { this.code = code; this.display = display; }
    }

    public enum Status { AKTIF, TIDAK_DITEMUKAN, GAGAL_KONEKSI }

    /** Hasil validasi satu kode LOINC. */
    public static class CekResult {
        public final Status status;
        public final String displayResmi; // hanya terisi bila AKTIF
        public CekResult(Status s, String d) { this.status = s; this.displayResmi = d; }
    }

    // =====================================================================
    // PENCARIAN
    // =====================================================================

    /**
     * Cari LOINC berdasarkan kata kunci bebas (nama pemeriksaan) ATAU kode.
     * Mengembalikan maksimal {@code limit} hasil; list kosong bila nihil ATAU
     * jaringan gagal (lihat {@link #getLastError()}).
     */
    public List<Hit> search(String keyword, int limit) {
        lastError = null;
        List<Hit> hasil = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) return hasil;
        try {
            String url = BASE_URL
                + "?terms="   + URLEncoder.encode(keyword.trim(), "UTF-8")
                + "&df=LOINC_NUM,LONG_COMMON_NAME"
                + "&maxList="  + Math.max(1, limit);
            System.out.println("NLM LOINC API: " + url);

            HttpHeaders h = new HttpHeaders();
            h.add("Accept", "application/json");
            ResponseEntity<String> resp = getRest().exchange(url, HttpMethod.GET, new HttpEntity<>(h), String.class);

            if (resp.getBody() == null) return hasil;
            JsonNode root = mapper.readTree(resp.getBody());
            if (!root.isArray() || root.size() < 4) return hasil;

            JsonNode rows = root.get(3); // [[code, display], ...]
            if (rows != null && rows.isArray()) {
                for (JsonNode row : rows) {
                    if (row.isArray() && row.size() >= 2) {
                        hasil.add(new Hit(row.get(0).asText(), row.get(1).asText()));
                    }
                }
            }
        } catch (Exception e) {
            lastError = e.getMessage();
            System.out.println("ApiLOINC.search error: " + e);
        }
        return hasil;
    }

    private String lastError = null;
    public String getLastError() { return lastError; }

    // =====================================================================
    // VALIDASI SATU KODE
    // =====================================================================

    /**
     * Cek apakah satu kode LOINC masih ada &amp; aktif di edisi LOINC terkini.
     * <ul>
     *   <li>{@link Status#AKTIF} - kode ada; {@code displayResmi} = LONG_COMMON_NAME.</li>
     *   <li>{@link Status#TIDAK_DITEMUKAN} - kode retired / keliru -&gt; SATUSEHAT tolak.</li>
     *   <li>{@link Status#GAGAL_KONEKSI} - tidak bisa memverifikasi (jaringan).</li>
     * </ul>
     */
    public CekResult cek(String code) {
        if (code == null || code.trim().isEmpty()) {
            return new CekResult(Status.TIDAK_DITEMUKAN, null);
        }
        String c = code.trim();
        List<Hit> hits = search(c, 10);
        if (lastError != null) {
            return new CekResult(Status.GAGAL_KONEKSI, null);
        }
        for (Hit h : hits) {
            if (c.equalsIgnoreCase(h.code)) {
                return new CekResult(Status.AKTIF, h.display);
            }
        }
        return new CekResult(Status.TIDAK_DITEMUKAN, null);
    }

    // =====================================================================
    // CACHE KE TABEL LOKAL `loinc`
    // =====================================================================

    /** Simpan hasil pencarian online ke tabel {@code loinc} (kategori RAD) - INSERT IGNORE. */
    public void cache(Collection<String[]> rows, Connection koneksi) {
        if (rows == null || rows.isEmpty() || koneksi == null) return;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "INSERT IGNORE INTO loinc (code, code_system, display, nama_pemeriksaan, kategori) VALUES (?,?,?,?,'RAD')")) {
            for (String[] r : rows) {
                if (r == null || r.length < 3 || r[0] == null || r[0].isEmpty()) continue;
                ps.setString(1, r[0]);
                ps.setString(2, LOINC_SYSTEM);
                ps.setString(3, r[2]);
                ps.setString(4, r[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (Exception e) {
            System.out.println("ApiLOINC.cache error: " + e);
        }
    }

    /** Cari online lalu simpan ke tabel {@code loinc}; mengembalikan jumlah baris baru. */
    public int syncToLocalDB(String keyword, int limit, Connection koneksi) {
        List<Hit> hits = search(keyword, limit);
        if (hits.isEmpty()) return 0;
        int saved = 0;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "INSERT IGNORE INTO loinc (code, code_system, display, nama_pemeriksaan, kategori) VALUES (?,?,?,?,'RAD')")) {
            for (Hit h : hits) {
                ps.setString(1, h.code);
                ps.setString(2, LOINC_SYSTEM);
                ps.setString(3, h.display);
                ps.setString(4, h.display);
                ps.addBatch();
            }
            int[] res = ps.executeBatch();
            for (int x : res) if (x != 0) saved++;
        } catch (Exception e) {
            System.out.println("ApiLOINC.syncToLocalDB error: " + e);
        }
        return saved;
    }

    // =====================================================================
    // HTTP
    // =====================================================================

    private RestTemplate getRest() throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sslContext = SSLContext.getInstance("SSL");
        TrustManager[] trustManagers = {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return null; }
                public void checkServerTrusted(X509Certificate[] c, String a) throws CertificateException {}
                public void checkClientTrusted(X509Certificate[] c, String a) throws CertificateException {}
            }
        };
        sslContext.init(null, trustManagers, new SecureRandom());
        SSLSocketFactory sslFactory = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        Scheme scheme = new Scheme("https", 443, sslFactory);
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setHttpClient(fungsi.KlienHttp.percayaSemua(sslContext));
        return new RestTemplate(factory);
    }
}
