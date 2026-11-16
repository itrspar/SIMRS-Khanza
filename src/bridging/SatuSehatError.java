package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Ubah body error SATUSEHAT (biasanya FHIR OperationOutcome) menjadi baris
 * ringkas yang mudah dibaca: menonjolkan <b>DI MANA</b> (expression / location,
 * mis. {@code Specimen.type[0].code}) dan <b>KENAPA</b> (details.text).
 *
 * Contoh input:
 * <pre>{"resourceType":"OperationOutcome","issue":[{"severity":"error",
 *   "details":{"text":"Code not found: '363225009' in system: http://snomed.info/sct (RuleNumber: 10070)"},
 *   "expression":["Specimen.type[0].code"]}]}</pre>
 * Output:
 * <pre>GAGAL @ Specimen.type[0].code : Code not found: '363225009' in system: http://snomed.info/sct (rule 10070)</pre>
 */
public final class SatuSehatError {

    private static final ObjectMapper M = new ObjectMapper()
        .configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);

    private SatuSehatError() {}

    /** @param body isi response 4xx/5xx dari SATUSEHAT. @return ringkasan siap tampil (bisa multi-baris). */
    public static String ringkas(String body) {
        if (body == null || body.trim().isEmpty()) {
            return "GAGAL : server tidak mengirim detail";
        }
        try {
            JsonNode root = M.readTree(body);
            JsonNode issues = root.path("issue");
            if (!"OperationOutcome".equals(root.path("resourceType").asText()) || !issues.isArray() || issues.size() == 0) {
                return "GAGAL : " + rapikan(body);
            }
            StringBuilder sb = new StringBuilder();
            int n = 0, total = issues.size();
            for (JsonNode it : issues) {
                n++;
                String lokasi = gabung(it.path("expression"));
                if (lokasi.isEmpty()) lokasi = gabung(it.path("location"));

                String pesan = it.path("details").path("text").asText();
                if (pesan.isEmpty()) pesan = it.path("diagnostics").asText();
                if (pesan.isEmpty()) pesan = it.path("code").asText();
                if (pesan.isEmpty()) pesan = it.path("severity").asText();
                if (pesan.isEmpty()) pesan = "error";
                pesan = pesan.replace("(RuleNumber: ", "(rule ").replace("RuleNumber:", "rule");

                if (sb.length() > 0) sb.append('\n');
                if (total > 1) sb.append('[').append(n).append('/').append(total).append("] ");
                sb.append("GAGAL");
                if (!lokasi.isEmpty()) sb.append(" @ ").append(lokasi);
                sb.append(" : ").append(pesan);
            }
            return sb.toString();
        } catch (Exception e) {
            return "GAGAL : " + rapikan(body);
        }
    }

    private static String gabung(JsonNode arr) {
        if (arr == null || !arr.isArray() || arr.size() == 0) return "";
        StringBuilder s = new StringBuilder();
        for (JsonNode x : arr) {
            if (s.length() > 0) s.append(", ");
            s.append(x.asText());
        }
        return s.toString();
    }

    private static String rapikan(String s) {
        s = s.replaceAll("\\s+", " ").trim();
        return s.length() > 600 ? s.substring(0, 600) + "..." : s;
    }
}
