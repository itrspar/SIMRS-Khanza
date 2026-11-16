/*
  by Mas Elkhanza

  Menyisipkan (embed) referensi ImagingStudy ke resource Observation & DiagnosticReport
  radiologi/USG yang SUDAH terkirim lebih dulu ke Satu Sehat (sebelum ImagingStudy ada),
  serta memverifikasi apakah tautan tersebut sudah ada.

  Pendekatan: GET resource yang sudah ada -> tambah field derivedFrom / imagingStudy ->
  PUT kembali. Tidak membangun ulang payload dari nol supaya minim risiko divergensi.
 */
package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.koneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class SatuSehatEmbedImagingStudy {

    private final Connection koneksi = koneksiDB.condb();
    private final ApiSatuSehat api = new ApiSatuSehat();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private String link = "";

    public SatuSehatEmbedImagingStudy() {
        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }
    }

    /** Sisipkan referensi ImagingStudy ke Observation & DiagnosticReport yang sudah terkirim. */
    public String embed(String noorder, String jenis, String idImaging) {
        return proses(noorder, jenis, idImaging, true);
    }

    /** Verifikasi tautan tanpa mengubah apa pun (GET only). */
    public String cekEmbed(String noorder, String jenis, String idImaging) {
        return proses(noorder, jenis, idImaging, false);
    }

    private String proses(String noorder, String jenis, String idImaging, boolean tulis) {
        if (idImaging == null || idImaging.trim().isEmpty()) {
            return "ID ImagingStudy kosong";
        }
        boolean usg = "usg".equalsIgnoreCase(jenis);
        String tObs = usg ? "satu_sehat_observation_usg" : "satu_sehat_observation_radiologi";
        String tDr  = usg ? "satu_sehat_diagnosticreport_usg" : "satu_sehat_diagnosticreport_radiologi";

        List<String> obsIds = ambilId(tObs, "id_observation", noorder);
        List<String> drIds  = ambilId(tDr, "id_diagnosticreport", noorder);

        if (obsIds.isEmpty() && drIds.isEmpty()) {
            return "Belum ada Observation/DiagnosticReport";
        }

        int obsTaut = 0, obsGagal = 0, drTaut = 0, drGagal = 0;
        for (String id : obsIds) {
            int r = tulis ? tambahReferensi("Observation", id, "derivedFrom", idImaging)
                          : cekReferensi("Observation", id, "derivedFrom", idImaging);
            if (r < 0) obsGagal++;
            else if (tulis ? (r == 0 || r == 1) : (r == 1)) obsTaut++;
        }
        for (String id : drIds) {
            int r = tulis ? tambahReferensi("DiagnosticReport", id, "imagingStudy", idImaging)
                          : cekReferensi("DiagnosticReport", id, "imagingStudy", idImaging);
            if (r < 0) drGagal++;
            else if (tulis ? (r == 0 || r == 1) : (r == 1)) drTaut++;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Obs ").append(obsTaut).append("/").append(obsIds.size());
        if (obsGagal > 0) sb.append(" (").append(obsGagal).append(" gagal)");
        sb.append(", DR ").append(drTaut).append("/").append(drIds.size());
        if (drGagal > 0) sb.append(" (").append(drGagal).append(" gagal)");

        boolean lengkap = obsTaut == obsIds.size() && drTaut == drIds.size() && obsGagal == 0 && drGagal == 0;
        return (lengkap ? "Tertaut " : "Sebagian ") + sb.toString();
    }

    private List<String> ambilId(String tabel, String kolom, String noorder) {
        List<String> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi.prepareStatement("select " + kolom + " from " + tabel + " where noorder=?")) {
            ps.setString(1, noorder);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String v = rs.getString(kolom);
                    if (v != null && !v.trim().isEmpty()) hasil.add(v.trim());
                }
            }
        } catch (Exception e) {
            System.out.println("Notif ambilId " + tabel + " : " + e);
        }
        return hasil;
    }

    /** @return 1 = berhasil di-update, 0 = referensi sudah ada, -1 = gagal */
    private int tambahReferensi(String resourceType, String id, String field, String idImaging) {
        try {
            HttpHeaders h = headers();
            String body = api.getRestDenganTimeout(30).exchange(link + "/" + resourceType + "/" + id,
                    HttpMethod.GET, new HttpEntity(h), String.class).getBody();
            JsonNode root = mapper.readTree(body);
            if (!root.isObject()) return -1;
            ObjectNode obj = (ObjectNode) root;
            obj.remove("meta");
            obj.remove("text");

            String refWanted = "ImagingStudy/" + idImaging;
            ArrayNode arr;
            if (obj.has(field) && obj.get(field).isArray()) {
                arr = (ArrayNode) obj.get(field);
                for (JsonNode n : arr) {
                    if (refWanted.equals(n.path("reference").asText())) return 0;
                }
            } else {
                obj.remove(field);
                arr = obj.putArray(field);
            }
            arr.addObject().put("reference", refWanted);

            String putBody = mapper.writeValueAsString(obj);
            api.getRestDenganTimeout(30).exchange(link + "/" + resourceType + "/" + id,
                    HttpMethod.PUT, new HttpEntity(putBody, h), String.class).getBody();
            System.out.println(">>> [EMBED] " + resourceType + "/" + id + " + " + refWanted);
            return 1;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            System.out.println("Notif embed " + resourceType + "/" + id + " : "
                    + bridging.SatuSehatError.ringkas(e.getResponseBodyAsString()));
            return -1;
        } catch (Exception e) {
            System.out.println("Notif embed " + resourceType + "/" + id + " : " + e);
            return -1;
        }
    }

    /** @return 1 = sudah tertaut, 0 = belum tertaut, -1 = gagal cek */
    private int cekReferensi(String resourceType, String id, String field, String idImaging) {
        try {
            String body = api.getRestDenganTimeout(30).exchange(link + "/" + resourceType + "/" + id,
                    HttpMethod.GET, new HttpEntity(headers()), String.class).getBody();
            JsonNode root = mapper.readTree(body);
            String refWanted = "ImagingStudy/" + idImaging;
            for (JsonNode n : root.path(field)) {
                if (refWanted.equals(n.path("reference").asText())) return 1;
            }
            return 0;
        } catch (Exception e) {
            System.out.println("Notif cek embed " + resourceType + "/" + id + " : " + e);
            return -1;
        }
    }

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.add("Authorization", "Bearer " + api.TokenSatuSehat());
        return h;
    }
}
