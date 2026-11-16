package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

/**
 * Pemulihan otomatis untuk error <b>"Found duplicate" (RuleNumber 20002)</b> SATUSEHAT.
 *
 * Duplikat muncul saat resource sudah PERNAH ter-POST sukses ke SATUSEHAT
 * (SATUSEHAT dedup berdasarkan {@code identifier}), TAPI id-nya belum/gagal
 * tersimpan di tabel tracking lokal — mis. respons POST pertama putus di
 * jaringan, {@code menyimpantf2} gagal, atau baris tracking lokal kena CASCADE
 * saat order/hasil diedit ulang. Akibatnya sender mengira belum terkirim lalu
 * POST lagi -> 400 duplikat.
 *
 * Solusi: GET resource yang sudah ada lewat identifier, ambil id-nya, simpan
 * lokal. Idempoten & aman diulang.
 */
public final class SatuSehatRecovery {

    private static final ObjectMapper M = new ObjectMapper()
        .configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);

    private SatuSehatRecovery() {}

    /** true bila body error menandakan duplikat (RuleNumber 20002). */
    public static boolean duplikat(String body) {
        if (body == null) return false;
        String b = body.toLowerCase();
        return b.contains("20002") || b.contains("found duplicate");
    }

    /**
     * GET {@code {baseUrl}/{resourceType}?identifier={identifierSystem}|{identifierValue}}
     * lalu ambil id resource pertama.
     *
     * @param baseUrl   mis. {@code koneksiDB.URLFHIRSATUSEHAT()} ("https://.../fhir-r4/v1")
     * @return id resource yang sudah ada di SATUSEHAT, atau {@code ""} bila tidak
     *         ketemu / gagal.
     */
    public static String idByIdentifier(ApiSatuSehat api, String baseUrl, String resourceType,
                                        String identifierSystem, String identifierValue) {
        try {
            HttpHeaders h = new HttpHeaders();
            h.add("Authorization", "Bearer " + api.TokenSatuSehat());
            String url = baseUrl + "/" + resourceType + "?identifier="
                    + identifierSystem + "|"
                    + java.net.URLEncoder.encode(identifierValue, "UTF-8");
            System.out.println("Recovery GET : " + url);
            String json = api.getRest()
                    .exchange(url, HttpMethod.GET, new HttpEntity<>(h), String.class).getBody();
            JsonNode root = M.readTree(json);
            for (JsonNode e : root.path("entry")) {
                String id = e.path("resource").path("id").asText();
                if (id != null && !id.isEmpty()) return id;
            }
        } catch (Exception ex) {
            System.out.println("SatuSehatRecovery.idByIdentifier gagal : " + ex);
        }
        return "";
    }
}
