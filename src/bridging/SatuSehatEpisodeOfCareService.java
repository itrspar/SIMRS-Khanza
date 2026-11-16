/*
  Titik tunggal untuk memastikan sebuah kunjungan (no_rawat) punya
  EpisodeOfCare Satu Sehat yang valid, menghitung nomor kunjungan ANC
  (K1A/K1M/K2..K6), dan menutup episode.

  Urutan penentuan episode (sesuai playbook ANC SATUSEHAT):
    1. no_rawat sudah punya episode -> pakai.
    2. ada episode lokal "active" untuk pasien + tipe yang sama (dan masih
       dalam rentang satu kehamilan untuk ANC) -> cek statusnya di Satu Sehat;
       kalau masih aktif ditautkan, kalau sudah ditutup (mis. oleh faskes
       tempat persalinan) baris lokal ditandai 'closed'.
    3. cari di Satu Sehat: GET EpisodeOfCare?patient=..&type=..&status=active
       -> episode yang dibuka faskes lain (mis. puskesmas) dipakai, tidak
       membuat episode kedua.
    4. belum ada sama sekali -> POST episode baru.
  Semua tercatat di satu_sehat_episodeofcare_v2 (sumber kebenaran lokal).

  By Khanza HMS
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

/**
 *
 * @author khikiit
 */
public class SatuSehatEpisodeOfCareService {

    public static final String AKSI_SUDAH_ADA = "SUDAH ADA";
    public static final String AKSI_DITAUTKAN = "DITAUTKAN";
    public static final String AKSI_DITAUTKAN_SATUSEHAT = "DITAUTKAN (EPISODE DI SATU SEHAT)";
    public static final String AKSI_DIBUAT = "DIBUAT";

    private final Connection koneksi = koneksiDB.condb();
    private final sekuel Sequel = new sekuel();
    private final ApiSatuSehat api = new ApiSatuSehat();
    private final SatuSehatCekNIK cekViaSatuSehat = new SatuSehatCekNIK();
    private final SatuSehatCekKelanjutanEpisode cekLanjut = new SatuSehatCekKelanjutanEpisode();
    private final ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private final String link = koneksiDB.URLFHIRSATUSEHAT();

    /** Apa yang dilakukan pastikanEpisodeOfCare() terakhir kali (salah satu AKSI_*). */
    private String aksiTerakhir = "";

    public String getAksiTerakhir() {
        return aksiTerakhir;
    }

    /**
     * Pastikan no_rawat ini punya id_episodeofcare yang valid. Return ""
     * kalau kunjungan ini tidak butuh EpisodeOfCare (diagnosa tidak
     * termapping dan bukan poli ANC).
     */
    public String pastikanEpisodeOfCare(String noRawat) throws Exception {
        aksiTerakhir = "";
        String idAda = Sequel.cariIsi(
                "select id_episodeofcare from satu_sehat_episodeofcare_v2 where no_rawat=? limit 1",
                noRawat);
        if (!idAda.isEmpty()) {
            aksiTerakhir = AKSI_SUDAH_ADA;
            return idAda;
        }

        String kodeEpisode = cekLanjut.tentukanTipe(noRawat);
        if (kodeEpisode.isEmpty()) {
            return "";
        }

        // 2. Episode lokal yang masih aktif untuk pasien + tipe yang sama
        SatuSehatCekKelanjutanEpisode.ContinuationInfo info = cekLanjut.cek(noRawat);
        if (info != null) {
            JsonNode remote = null;
            try {
                remote = getEpisode(info.idEpisodeOfCare);
            } catch (Exception e) {
                // Server tidak bisa dicek (jaringan dsb) - tetap tautkan, data lokal bilang masih aktif
                System.out.println("Notif cek status EpisodeOfCare " + info.idEpisodeOfCare + " : " + e);
            }
            if (remote != null && sudahBerakhir(remote.path("status").asText())) {
                // Sudah ditutup di Satu Sehat (mis. oleh faskes tempat persalinan) -> sinkronkan,
                // lalu lanjut cari/buat episode lain untuk kunjungan ini.
                cekLanjut.tandaiClosed(info.idEpisodeOfCare, tanggal(remote.path("period").path("end").asText()));
            } else {
                cekLanjut.simpanKelanjutan(noRawat, kodeEpisode, info.idEpisodeOfCare);
                aksiTerakhir = AKSI_DITAUTKAN;
                return info.idEpisodeOfCare;
            }
        }

        String ktpPasien = Sequel.cariIsi(
                "select pasien.no_ktp from reg_periksa inner join pasien on pasien.no_rkm_medis=reg_periksa.no_rkm_medis " +
                "where reg_periksa.no_rawat=?", noRawat);
        String idpasien = cekViaSatuSehat.tampilIDPasien(ktpPasien);
        if (idpasien == null || idpasien.isEmpty()) {
            throw new Exception("IHS pasien tidak ditemukan untuk NIK " + ktpPasien);
        }

        // 3. Episode aktif di Satu Sehat (bisa dibuka faskes lain)
        String idRemote = cariEpisodeAktifDiSatuSehat(idpasien, kodeEpisode);
        if (!idRemote.isEmpty()) {
            cekLanjut.simpanKelanjutan(noRawat, kodeEpisode, idRemote);
            aksiTerakhir = AKSI_DITAUTKAN_SATUSEHAT;
            return idRemote;
        }

        // 4. Buat baru
        String idBaru = buatEpisodeBaru(noRawat, kodeEpisode, idpasien);
        aksiTerakhir = AKSI_DIBUAT;
        return idBaru;
    }

    private String buatEpisodeBaru(String noRawat, String kodeEpisode, String idpasien) throws Exception {
        String ktpDokter = "", namaPasien = "", namaDokter = "";
        String systemUrl = "", displayEpisode = "", tglRegistrasi = "", idCondition = "";

        try (PreparedStatement ps = koneksi.prepareStatement(
                "select pasien.nm_pasien, pegawai.no_ktp as ktp_dokter, pegawai.nama as nm_dokter, " +
                "ref.system_url, ref.display as display_episode, " +
                "date_format(reg_periksa.tgl_registrasi,'%Y-%m-%d') as tgl_registrasi, " +
                "ifnull((select sc.id_condition from diagnosa_pasien dp " +
                "  inner join satu_sehat_condition sc on sc.no_rawat=dp.no_rawat and sc.kd_penyakit=dp.kd_penyakit " +
                "  where dp.no_rawat=reg_periksa.no_rawat order by dp.prioritas asc limit 1),'') as id_condition " +
                "from reg_periksa " +
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis " +
                "inner join pegawai on pegawai.nik=reg_periksa.kd_dokter " +
                "inner join satu_sehat_ref_episodeofcare_type ref on ref.kode=? " +
                "where reg_periksa.no_rawat=?")) {
            ps.setString(1, kodeEpisode);
            ps.setString(2, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    namaPasien = rs.getString("nm_pasien");
                    ktpDokter = rs.getString("ktp_dokter");
                    namaDokter = rs.getString("nm_dokter");
                    systemUrl = rs.getString("system_url");
                    displayEpisode = rs.getString("display_episode");
                    tglRegistrasi = rs.getString("tgl_registrasi");
                    idCondition = rs.getString("id_condition");
                }
            }
        }
        if (tglRegistrasi.isEmpty()) {
            throw new Exception("Tipe episode " + kodeEpisode + " tidak ada di satu_sehat_ref_episodeofcare_type");
        }

        String iddokter = cekViaSatuSehat.tampilIDParktisi(ktpDokter);

        // Playbook ANC: period.start = HPHT kalau tersedia
        String tglMulai = tglRegistrasi;
        if (kodeEpisode.equals("ANC")) {
            String hpht = cekLanjut.hpht(noRawat);
            if (!hpht.isEmpty()) {
                tglMulai = hpht;
            }
        }

        // diagnosis.condition wajib menurut spesifikasi resource, tapi di alur kita Condition
        // dikirim SETELAH Encounter (Condition butuh id Encounter), sedangkan Encounter sudah
        // butuh id episode - jadi pada kunjungan pertama Condition memang belum ada.
        String diagnosisSection = "";
        if (!idCondition.isEmpty()) {
            diagnosisSection =
                "\"diagnosis\": [{" +
                    "\"condition\": {" +
                        "\"reference\": \"Condition/" + idCondition + "\"" +
                    "}," +
                    "\"role\": {" +
                        "\"coding\": [{" +
                            "\"system\": \"http://terminology.hl7.org/CodeSystem/diagnosis-role\"," +
                            "\"code\": \"AD\"," +
                            "\"display\": \"Admission diagnosis\"" +
                        "}]" +
                    "}," +
                    "\"rank\": 1" +
                "}],";
        }

        // Status selalu "active" saat dibuat: status registrasi (Batal/Dirujuk/dll) adalah status
        // kunjungan, bukan status kehamilan/program.
        String json = "{" +
            "\"resourceType\": \"EpisodeOfCare\"," +
            "\"identifier\": [{" +
                "\"system\": \"http://sys-ids.kemkes.go.id/episode-of-care/" + koneksiDB.IDSATUSEHAT() + "\"," +
                "\"value\": \"" + noRawat + "-" + kodeEpisode + "\"" +
            "}]," +
            "\"status\": \"active\"," +
            "\"statusHistory\": [{" +
                "\"status\": \"active\"," +
                "\"period\": {" +
                    "\"start\": \"" + tglMulai + "T00:00:00+07:00\"" +
                "}" +
            "}]," +
            "\"type\": [{" +
                "\"coding\": [{" +
                    "\"system\": \"" + systemUrl + "\"," +
                    "\"code\": \"" + kodeEpisode + "\"," +
                    "\"display\": \"" + displayEpisode + "\"" +
                "}]" +
            "}]," +
            diagnosisSection +
            "\"patient\": {" +
                "\"reference\": \"Patient/" + idpasien + "\"," +
                "\"display\": \"" + namaPasien + "\"" +
            "}," +
            "\"managingOrganization\": {" +
                "\"reference\": \"Organization/" + koneksiDB.IDSATUSEHAT() + "\"" +
            "}," +
            "\"period\": {" +
                "\"start\": \"" + tglMulai + "T00:00:00+07:00\"" +
            "}," +
            "\"careManager\": {" +
                "\"reference\": \"Practitioner/" + iddokter + "\"," +
                "\"display\": \"" + namaDokter + "\"" +
            "}" +
        "}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity requestEntity = new HttpEntity(json, headers);

        System.out.println("URL : " + link + "/EpisodeOfCare");
        System.out.println("Request JSON : " + json);
        String hasil;
        try {
            hasil = api.getRest().exchange(link + "/EpisodeOfCare", HttpMethod.POST, requestEntity, String.class).getBody();
        } catch (org.springframework.web.client.HttpClientErrorException | org.springframework.web.client.HttpServerErrorException e) {
            System.out.println("ERROR JSON : " + e.getResponseBodyAsString());
            throw new Exception("POST EpisodeOfCare ditolak Satu Sehat: " + e.getResponseBodyAsString());
        }
        System.out.println("Result JSON : " + hasil);

        JsonNode root = mapper.readTree(hasil);
        String idBaru = root.path("id").asText();
        if (idBaru.isEmpty()) {
            throw new Exception("Satu Sehat tidak mengembalikan id EpisodeOfCare");
        }

        Sequel.menyimpan("satu_sehat_episodeofcare_v2", "?,?,?,?,?,?", "EpisodeOfCare", 6, new String[]{
            noRawat, kodeEpisode, tglRegistrasi, idBaru, "active", null
        });

        return idBaru;
    }

    /**
     * Nomor kunjungan ANC untuk Encounter.identifier
     * (system http://terminology.kemkes.go.id/CodeSystem/episodeofcare/ANC):
     * K1M = kontak pertama di trimester 1 (usia kehamilan <= 12 minggu),
     * K1A = kontak pertama setelah trimester 1 / HPHT tidak diketahui,
     * K2..K6 = kunjungan berikutnya (lebih dari 6 tetap K6).
     *
     * Urutan dihitung dari kunjungan di RS ini yang tertaut ke episode yang
     * sama. Kalau episode dibuka faskes lain, kontak pertama sudah terjadi
     * di sana, jadi hitungan mulai dari K2.
     */
    public String kodeKunjunganANC(String noRawat, String idEpisode) {
        int urutan = 1;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select count(*) from satu_sehat_episodeofcare_v2 eoc " +
                "inner join reg_periksa rp on rp.no_rawat=eoc.no_rawat " +
                "inner join reg_periksa ini on ini.no_rawat=? " +
                "where eoc.id_episodeofcare=? and eoc.no_rawat<>ini.no_rawat " +
                "and (rp.tgl_registrasi<ini.tgl_registrasi " +
                "or (rp.tgl_registrasi=ini.tgl_registrasi and rp.jam_reg<ini.jam_reg))")) {
            ps.setString(1, noRawat);
            ps.setString(2, idEpisode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    urutan = rs.getInt(1) + 1;
                }
            }
        } catch (Exception e) {
            System.out.println("Notif kodeKunjunganANC : " + e);
        }

        try {
            JsonNode remote = getEpisode(idEpisode);
            String org = remote.path("managingOrganization").path("reference").asText();
            if (!org.isEmpty() && !org.equals("Organization/" + koneksiDB.IDSATUSEHAT())) {
                urutan++;
            }
        } catch (Exception e) {
            System.out.println("Notif kodeKunjunganANC (cek pemilik episode) : " + e);
        }

        if (urutan >= 6) {
            return "K6";
        }
        if (urutan > 1) {
            return "K" + urutan;
        }
        String hpht = cekLanjut.hpht(noRawat);
        if (!hpht.isEmpty()) {
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "select datediff(tgl_registrasi, ?) from reg_periksa where no_rawat=?")) {
                ps.setString(1, hpht);
                ps.setString(2, noRawat);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) <= 12 * 7 + 6) {
                        return "K1M";
                    }
                }
            } catch (Exception e) {
                System.out.println("Notif kodeKunjunganANC (usia kehamilan) : " + e);
            }
        }
        return "K1A";
    }

    /**
     * Tutup episode di Satu Sehat. Sebelum PATCH, status di server dicek
     * dulu: kalau sudah ditutup (mis. oleh faskes tempat persalinan), tidak
     * di-PATCH ulang supaya tanggal akhir dari faskes itu tidak tertimpa -
     * baris lokal cukup disinkronkan.
     *
     * tglAkhir = tanggal berakhirnya kehamilan/program (yyyy-MM-dd).
     * Return keterangan hasil untuk ditampilkan.
     */
    public String tutupEpisode(String idEpisode, String tglAkhir) throws Exception {
        JsonNode remote = getEpisode(idEpisode);
        String statusRemote = remote.path("status").asText();
        if (sudahBerakhir(statusRemote)) {
            String endRemote = tanggal(remote.path("period").path("end").asText());
            cekLanjut.tandaiClosed(idEpisode, endRemote);
            return "Sudah ditutup di Satu Sehat (status " + statusRemote +
                    (endRemote.isEmpty() ? "" : ", berakhir " + endRemote) + ") - lokal disinkronkan";
        }

        String end = tglAkhir + "T00:00:00+07:00";
        StringBuilder patch = new StringBuilder("[");
        patch.append("{\"op\": \"replace\", \"path\": \"/status\", \"value\": \"finished\"},");
        patch.append("{\"op\": \"add\", \"path\": \"/period/end\", \"value\": \"").append(end).append("\"}");
        // Playbook: statusHistory[].status dan statusHistory[].period.end ikut diubah
        int jumlahHistory = remote.path("statusHistory").size();
        if (jumlahHistory > 0) {
            int idx = jumlahHistory - 1;
            patch.append(",{\"op\": \"replace\", \"path\": \"/statusHistory/").append(idx)
                 .append("/status\", \"value\": \"finished\"}");
            patch.append(",{\"op\": \"add\", \"path\": \"/statusHistory/").append(idx)
                 .append("/period/end\", \"value\": \"").append(end).append("\"}");
        }
        patch.append("]");

        System.out.println("URL : " + link + "/EpisodeOfCare/" + idEpisode + " (Tutup Episode - PATCH)");
        System.out.println("Request JSON : " + patch);
        String hasil = api.Patch(link + "/EpisodeOfCare/" + idEpisode, patch.toString(), "application/json-patch+json");
        System.out.println("Result JSON : " + hasil);

        cekLanjut.tandaiClosed(idEpisode, tglAkhir);
        return "Ditutup, berakhir " + tglAkhir;
    }

    /**
     * Lengkapi EpisodeOfCare.diagnosis (wajib menurut spesifikasi resource)
     * setelah Condition kunjungan ini terkirim. Pada kunjungan pertama
     * episode dibuat tanpa diagnosis karena Condition baru bisa dikirim
     * setelah Encounter (dan Encounter sudah butuh id episode), jadi
     * diagnosis ditambahkan belakangan lewat PATCH.
     *
     * Diutamakan Condition berdiagnosa kehamilan (bab O / Z32-Z39). Tidak
     * melakukan apa-apa kalau no_rawat ini tidak punya episode, Condition
     * belum ada, atau episode di server sudah punya diagnosis.
     */
    public String lengkapiDiagnosis(String noRawat) throws Exception {
        String idEpisode = Sequel.cariIsi(
                "select id_episodeofcare from satu_sehat_episodeofcare_v2 where no_rawat=? limit 1", noRawat);
        if (idEpisode.isEmpty()) {
            return "";
        }
        String idCondition = Sequel.cariIsi(
                "select sc.id_condition from diagnosa_pasien dp " +
                "inner join satu_sehat_condition sc on sc.no_rawat=dp.no_rawat and sc.kd_penyakit=dp.kd_penyakit " +
                "where dp.no_rawat=? " +
                "order by (case when dp.kd_penyakit like 'O%' or dp.kd_penyakit regexp '^Z3[2-9]' then 0 else 1 end), " +
                "dp.prioritas asc limit 1", noRawat);
        if (idCondition.isEmpty()) {
            return "";
        }

        JsonNode remote = getEpisode(idEpisode);
        if (remote.path("diagnosis").size() > 0 || !remote.path("status").asText().equals("active")) {
            return "";
        }

        String patch = "[{\"op\": \"add\", \"path\": \"/diagnosis\", \"value\": [{" +
                "\"condition\": {\"reference\": \"Condition/" + idCondition + "\"}," +
                "\"role\": {\"coding\": [{" +
                    "\"system\": \"http://terminology.hl7.org/CodeSystem/diagnosis-role\"," +
                    "\"code\": \"AD\"," +
                    "\"display\": \"Admission diagnosis\"" +
                "}]}," +
                "\"rank\": 1" +
            "}]}]";
        System.out.println("URL : " + link + "/EpisodeOfCare/" + idEpisode + " (Lengkapi diagnosis - PATCH)");
        System.out.println("Request JSON : " + patch);
        String hasil = api.Patch(link + "/EpisodeOfCare/" + idEpisode, patch, "application/json-patch+json");
        System.out.println("Result JSON : " + hasil);
        return "Diagnosis episode " + idEpisode + " dilengkapi dengan Condition/" + idCondition;
    }

    /**
     * Potongan JSON Encounter untuk kunjungan yang tertaut ke episode ANC:
     * field "episodeOfCare" (diakhiri koma) dan identifier nomor kunjungan
     * (diawali koma, untuk ditempel di dalam array identifier). Return
     * {"", ""} kalau no_rawat ini tidak punya episode lokal. Dipakai saat
     * PUT Encounter supaya tautan episode & K1-K6 yang sudah terkirim tidak
     * terhapus (PUT mengganti resource utuh).
     */
    public String[] potonganEncounterANC(String noRawat) {
        String idEpisode = Sequel.cariIsi(
                "select id_episodeofcare from satu_sehat_episodeofcare_v2 where no_rawat=? and tipe='ANC' limit 1", noRawat);
        if (idEpisode.isEmpty()) {
            return new String[]{"", ""};
        }
        return new String[]{
            "\"episodeOfCare\": [{\"reference\": \"EpisodeOfCare/" + idEpisode + "\"}],",
            ",{\"system\": \"http://terminology.kemkes.go.id/CodeSystem/episodeofcare/ANC\"," +
                "\"value\": \"" + kodeKunjunganANC(noRawat, idEpisode) + "\"}"
        };
    }

    /**
     * Cek status episode di Satu Sehat; kalau sudah berakhir (mis. ditutup
     * faskes tempat persalinan), baris lokal ditandai 'closed'. Return
     * keterangan status untuk ditampilkan.
     */
    public String sinkronStatus(String idEpisode) throws Exception {
        JsonNode remote = getEpisode(idEpisode);
        String status = remote.path("status").asText();
        if (sudahBerakhir(status)) {
            String end = tanggal(remote.path("period").path("end").asText());
            cekLanjut.tandaiClosed(idEpisode, end);
            return "Sudah " + status + (end.isEmpty() ? "" : " (" + end + ")") + " di Satu Sehat - lokal disinkronkan";
        }
        return "Masih " + status + " di Satu Sehat";
    }

    /** Tanggal awal episode (period.start) di Satu Sehat, yyyy-MM-dd. */
    public String tanggalMulaiDiSatuSehat(String idEpisode) throws Exception {
        return tanggal(getEpisode(idEpisode).path("period").path("start").asText());
    }

    private String cariEpisodeAktifDiSatuSehat(String idpasien, String kodeEpisode) throws Exception {
        String url = link + "/EpisodeOfCare?patient=" + idpasien + "&type=" + kodeEpisode + "&status=active";
        System.out.println("URL : " + url);
        JsonNode bundle = mapper.readTree(get(url));
        String idTerbaru = "", startTerbaru = "";
        for (JsonNode entry : bundle.path("entry")) {
            JsonNode res = entry.path("resource");
            if (!res.path("status").asText().equals("active")) {
                continue;
            }
            String start = res.path("period").path("start").asText();
            if (idTerbaru.isEmpty() || start.compareTo(startTerbaru) > 0) {
                idTerbaru = res.path("id").asText();
                startTerbaru = start;
            }
        }
        return idTerbaru;
    }

    private JsonNode getEpisode(String idEpisode) throws Exception {
        return mapper.readTree(get(link + "/EpisodeOfCare/" + idEpisode));
    }

    private String get(String url) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity requestEntity = new HttpEntity(headers);
        try {
            return api.getRest().exchange(url, HttpMethod.GET, requestEntity, String.class).getBody();
        } catch (org.springframework.web.client.HttpClientErrorException | org.springframework.web.client.HttpServerErrorException e) {
            throw new Exception("GET " + url + " ditolak Satu Sehat: " + e.getResponseBodyAsString());
        }
    }

    private static boolean sudahBerakhir(String status) {
        return status.equals("finished") || status.equals("cancelled") || status.equals("entered-in-error");
    }

    private static String tanggal(String waktuFhir) {
        return waktuFhir == null || waktuFhir.length() < 10 ? "" : waktuFhir.substring(0, 10);
    }
}
