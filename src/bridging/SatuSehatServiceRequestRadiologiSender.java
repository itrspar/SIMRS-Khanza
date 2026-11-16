/*
  by Mas Elkhanza

  Helper non-GUI untuk memastikan resource ServiceRequest (radiologi / USG) sudah
  terkirim ke Satu Sehat sebelum modul Imaging Study melakukan push DICOM.

  Logika POST ServiceRequest & query datanya meniru
  bridging.SatuSehatKirimServiceRequestRadiologi (BtnKirim + tampil). Duplikasi ini
  disengaja supaya modul Imaging Study tidak perlu mengubah dialog ServiceRequest.
 */
package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class SatuSehatServiceRequestRadiologiSender {

    private final sekuel Sequel = new sekuel();
    private final Connection koneksi = koneksiDB.condb();
    private final ApiSatuSehat api = new ApiSatuSehat();
    private final SatuSehatCekNIK cekViaSatuSehat = new SatuSehatCekNIK();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private String link = "";

    public SatuSehatServiceRequestRadiologiSender() {
        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }
    }

    /**
     * Pastikan ServiceRequest untuk order radiologi/USG ini ada di Satu Sehat.
     *
     * @param noorder    nomor order (permintaan_radiologi / pengiriman_orthanc_usg)
     * @param kdJenisPrw kode jenis perawatan
     * @param jenis      "radiologi" atau "usg"
     * @param pesan      diisi alasan kegagalan bila hasil kosong
     * @return id_servicerequest (kosong bila gagal)
     */
    public String pastikanServiceRequest(String noorder, String kdJenisPrw, String jenis, StringBuilder pesan) {
        // 1. Sudah pernah terkirim?
        String tabel = "usg".equalsIgnoreCase(jenis) ? "satu_sehat_servicerequest_usg" : "satu_sehat_servicerequest_radiologi";
        String idLama = ambilIdTersimpan(tabel, noorder, kdJenisPrw);
        if (!idLama.isEmpty()) {
            return idLama;
        }

        // 2. Ambil data lengkap 1 baris
        Data d = ambilData(noorder, kdJenisPrw, jenis);
        if (d == null) {
            pesan.append("Data order tidak lengkap untuk ServiceRequest");
            return "";
        }
        if (d.idEncounter == null || d.idEncounter.trim().isEmpty()) {
            pesan.append("Encounter belum terkirim");
            return "";
        }

        // 3. ID Satu Sehat pasien & dokter
        String idpasien = cekViaSatuSehat.tampilIDPasien(d.noKtpPasien);
        String iddokter = cekViaSatuSehat.tampilIDParktisi(d.noKtpDokter);
        if (idpasien == null || idpasien.trim().isEmpty()) {
            pesan.append("IHS pasien tidak ditemukan");
            return "";
        }

        // 4. POST ServiceRequest
        try {
            String displayPerformer = noorder.contains("USG") ? "Ruang USG/Petugas USG" : "Ruang Radiologi/Petugas Radiologi";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Bearer " + api.TokenSatuSehat());

            String tglJam = (d.tglPermintaan + " " + d.jamPermintaan).trim();
            String json = "{" +
                    "\"resourceType\": \"ServiceRequest\"," +
                    "\"identifier\": [{" +
                        "\"system\": \"http://sys-ids.kemkes.go.id/acsn/" + koneksiDB.IDSATUSEHAT() + "\"," +
                        "\"value\": \"" + noorder + "\"" +
                    "}]," +
                    "\"status\": \"active\"," +
                    "\"intent\": \"order\"," +
                    "\"category\": [{" +
                        "\"coding\": [{" +
                            "\"system\": \"http://snomed.info/sct\"," +
                            "\"code\": \"363679005\"," +
                            "\"display\": \"Imaging\"" +
                        "}]" +
                    "}]," +
                    "\"code\": {" +
                        "\"coding\": [{" +
                            "\"system\": \"" + n(d.system) + "\"," +
                            "\"code\": \"" + n(d.code) + "\"," +
                            "\"display\": \"" + n(d.display) + "\"" +
                        "}]," +
                        "\"text\": \"" + n(d.nmPerawatan) + "\"" +
                    "}," +
                    "\"subject\": {" +
                        "\"reference\": \"Patient/" + idpasien + "\"" +
                    "}," +
                    "\"encounter\": {" +
                        "\"reference\": \"Encounter/" + d.idEncounter + "\"," +
                        "\"display\": \"Permintaan " + n(d.nmPerawatan) + " atas nama pasien " + n(d.nmPasien) +
                                      " No.RM " + n(d.noRkmMedis) + " No.Rawat " + n(d.noRawat) +
                                      ", pada tanggal " + tglJam + "\"" +
                    "}," +
                    "\"authoredOn\": \"" + tglJam.replaceAll(" ", "T") + "+07:00\"," +
                    "\"requester\": {" +
                        "\"reference\": \"Practitioner/" + iddokter + "\"," +
                        "\"display\": \"" + n(d.namaDokter) + "\"" +
                    "}," +
                    "\"performer\": [{" +
                        "\"reference\": \"Organization/" + koneksiDB.IDSATUSEHAT() + "\"," +
                        "\"display\": \"" + displayPerformer + "\"" +
                    "}]," +
                    "\"reasonCode\": [{" +
                        "\"text\": \"" + n(d.diagnosaKlinis) + "\"" +
                    "}]" +
                "}";

            System.out.println("URL : " + link + "/ServiceRequest");
            System.out.println("Request JSON : " + json);
            HttpEntity requestEntity = new HttpEntity(json, headers);
            String resp = api.getRestDenganTimeout(30).exchange(link + "/ServiceRequest", HttpMethod.POST, requestEntity, String.class).getBody();
            System.out.println("Result JSON : " + resp);

            JsonNode root = mapper.readTree(resp);
            String id = root.path("id").asText();
            if (id.isEmpty()) {
                pesan.append("Response ServiceRequest tanpa id");
                return "";
            }
            Sequel.menyimpantf2(tabel, "?,?,?", "No.Order", 3, new String[]{noorder, kdJenisPrw, id});
            return id;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            String ringkas = bridging.SatuSehatError.ringkas(e.getResponseBodyAsString());
            System.out.println("Notifikasi Bridging ServiceRequest : " + ringkas);
            pesan.append("Gagal kirim ServiceRequest: ").append(ringkas);
            return "";
        } catch (Exception e) {
            System.out.println("Notifikasi Bridging ServiceRequest : " + e);
            pesan.append("Gagal kirim ServiceRequest: ").append(e.getMessage());
            return "";
        }
    }

    private String ambilIdTersimpan(String tabel, String noorder, String kdJenisPrw) {
        String id = "";
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select id_servicerequest from " + tabel + " where noorder=? and kd_jenis_prw=?")) {
            ps.setString(1, noorder);
            ps.setString(2, kdJenisPrw);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString("id_servicerequest") != null) {
                    id = rs.getString("id_servicerequest").trim();
                }
            }
        } catch (Exception e) {
            System.out.println("Notif cek " + tabel + " : " + e);
        }
        return id;
    }

    private Data ambilData(String noorder, String kdJenisPrw, String jenis) {
        String sql;
        if ("usg".equalsIgnoreCase(jenis)) {
            sql = "SELECT ou.no_rawat, rp.no_rkm_medis, p.nm_pasien, p.no_ktp AS ktp_pasien, "
                + "  COALESCE(pegk.nama, pegg.nama) AS nama, COALESCE(pegk.no_ktp, pegg.no_ktp) AS ktp_dokter, "
                + "  sse.id_encounter, ou.tgl_permintaan, ou.jam_permintaan, "
                + "  COALESCE(hk.diagnosa_klinis, hg.diagnosa_klinis) AS diagnosa_klinis, "
                + "  j.nm_perawatan, smr.code, smr.system, smr.display "
                + "FROM pengiriman_orthanc_usg ou "
                + "INNER JOIN reg_periksa rp ON rp.no_rawat = ou.no_rawat "
                + "INNER JOIN pasien p ON p.no_rkm_medis = rp.no_rkm_medis "
                + "LEFT JOIN satu_sehat_encounter sse ON sse.no_rawat = ou.no_rawat "
                + "INNER JOIN jns_perawatan_radiologi j ON j.kd_jenis_prw = ou.kd_jenis_prw "
                + "INNER JOIN satu_sehat_mapping_radiologi smr ON smr.kd_jenis_prw = ou.kd_jenis_prw "
                + "LEFT JOIN hasil_pemeriksaan_usg hk ON hk.no_rawat = ou.no_rawat "
                + "LEFT JOIN pegawai pegk ON pegk.nik = hk.kd_dokter "
                + "LEFT JOIN hasil_pemeriksaan_usg_gynecologi hg ON hg.no_rawat = ou.no_rawat "
                + "LEFT JOIN pegawai pegg ON pegg.nik = hg.kd_dokter "
                + "WHERE ou.noorder = ? AND ou.kd_jenis_prw = ? LIMIT 1";
        } else {
            sql = "SELECT reg_periksa.no_rawat, reg_periksa.no_rkm_medis, pasien.nm_pasien, pasien.no_ktp AS ktp_pasien, "
                + "  pegawai.nama, pegawai.no_ktp AS ktp_dokter, satu_sehat_encounter.id_encounter, "
                + "  permintaan_radiologi.tgl_permintaan, permintaan_radiologi.jam_permintaan, permintaan_radiologi.diagnosa_klinis, "
                + "  jns_perawatan_radiologi.nm_perawatan, satu_sehat_mapping_radiologi.code, "
                + "  satu_sehat_mapping_radiologi.system, satu_sehat_mapping_radiologi.display "
                + "FROM reg_periksa "
                + "INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis "
                + "INNER JOIN pegawai ON pegawai.nik = reg_periksa.kd_dokter "
                + "LEFT JOIN satu_sehat_encounter ON satu_sehat_encounter.no_rawat = reg_periksa.no_rawat "
                + "INNER JOIN permintaan_radiologi ON permintaan_radiologi.no_rawat = reg_periksa.no_rawat "
                + "INNER JOIN permintaan_pemeriksaan_radiologi ON permintaan_pemeriksaan_radiologi.noorder = permintaan_radiologi.noorder "
                + "INNER JOIN jns_perawatan_radiologi ON jns_perawatan_radiologi.kd_jenis_prw = permintaan_pemeriksaan_radiologi.kd_jenis_prw "
                + "INNER JOIN satu_sehat_mapping_radiologi ON satu_sehat_mapping_radiologi.kd_jenis_prw = jns_perawatan_radiologi.kd_jenis_prw "
                + "WHERE permintaan_pemeriksaan_radiologi.noorder = ? AND permintaan_pemeriksaan_radiologi.kd_jenis_prw = ? LIMIT 1";
        }
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, noorder);
            ps.setString(2, kdJenisPrw);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Data d = new Data();
                d.noRawat = rs.getString("no_rawat");
                d.noRkmMedis = rs.getString("no_rkm_medis");
                d.nmPasien = rs.getString("nm_pasien");
                d.noKtpPasien = rs.getString("ktp_pasien");
                d.namaDokter = rs.getString("nama");
                d.noKtpDokter = rs.getString("ktp_dokter");
                d.idEncounter = rs.getString("id_encounter");
                d.tglPermintaan = rs.getString("tgl_permintaan");
                d.jamPermintaan = rs.getString("jam_permintaan");
                d.diagnosaKlinis = rs.getString("diagnosa_klinis");
                d.nmPerawatan = rs.getString("nm_perawatan");
                d.code = rs.getString("code");
                d.system = rs.getString("system");
                d.display = rs.getString("display");
                return d;
            }
        } catch (Exception e) {
            System.out.println("Notif ambilData ServiceRequest : " + e);
            return null;
        }
    }

    private static String n(String s) {
        return s == null ? "" : s.replace("\"", "'").replace("\\", "/");
    }

    private static class Data {
        String noRawat, noRkmMedis, nmPasien, noKtpPasien;
        String namaDokter, noKtpDokter, idEncounter;
        String tglPermintaan, jamPermintaan, diagnosaKlinis, nmPerawatan;
        String code, system, display;
    }
}
