package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.akses;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;

/**
 * Bridging ke GeuLIS (Sistem Informasi Laboratorium).
 *
 * Mengikuti pola ApiMEDQLAB/ApiLICA di paket yang sama: satu class per LIS,
 * dipanggil dari tombol di DlgCariPermintaanLab, hasil ditaruh di
 * temporary_permintaan_lab lalu dibaca DlgPeriksaLaboratorium.
 *
 * Kontrak API ada di GeuLIS: docs/BRIDGING_SIMRS.md dan
 * backend/src/routes/bridging.js. Beda dari MEDQLAB, GeuLIS pakai autentikasi
 * x-api-key sederhana (bukan HMAC signature), dan tests dikirim sebagai
 * daftar id_template mentah -- GeuLIS sendiri yang memetakannya lewat
 * simrs_mappings.
 */
public class ApiGEULIS {
    private Connection koneksi = koneksiDB.condb();
    private String URL = "", ApiKey = "";
    private PreparedStatement ps, ps2;
    private ResultSet rs, rs2;
    private String requestJson = "", testsJson = "";
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private JsonNode root;
    private sekuel Sequel = new sekuel();
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private int i = 0;

    // Disimpan dari ambil() supaya verifikasiSemua() bisa dipanggil belakangan
    // tanpa harus tarik ulang GET /result -- "LIS sebagai layanan latar
    // belakang": petugas ambil hasil, verifikasi kalau perlu, semua dari sini.
    private JsonNode hasilTerakhir = null;
    private String noorderTerakhir = "";

    // Jalur cadangan notifikasi kritis (§6b BRIDGING_SIMRS.md): GeuLIS
    // sebenarnya mendorong webhook real-time ke SIMRS begitu ada nilai
    // kritis, tapi itu butuh Khanza jadi server penerima -- di luar
    // arsitektur Khanza yang sekarang (aplikasi desktop per PC). Sebagai
    // gantinya, timer alarm yang sudah ada di Khanza (jam() di
    // DlgCariPermintaanLab) memanggil cekKritisBaru() secara berkala.
    // Set ini mencegah alarm yang sama berbunyi ulang tiap siklus polling.
    private Set<String> resultIdSudahDialarm = new HashSet<String>();

    // Order yang TERKONFIRMASI ada di GeuLIS pada sesi ini (baru dikirim
    // lewat kirim(), atau berhasil ditarik lewat ambil()) -- cekKritisBaru()
    // cuma poll order yang ada di sini, supaya tidak percuma nanya ke GeuLIS
    // untuk order yang memang belum pernah dikirim (404 terus, cuma bikin
    // log ramai tanpa guna). Catatan: di-reset tiap Khanza restart -- order
    // dari sesi sebelumnya baru ikut dicek lagi setelah disentuh (kirim/
    // ambil) sekali di sesi baru ini.
    private Set<String> noorderTerkonfirmasiDiGeulis = new HashSet<String>();

    /**
     * Bangun URI ke {@code URL + "/result/" + <segmen berikutnya>}, dengan
     * satu segmen path (biasanya noorder/result_id) di-encode PERSIS SEKALI.
     *
     * Riwayat dua percobaan yang salah sebelum ini:
     *  1. Concat manual "URL+String" lalu encode manual -> RestTemplate
     *     meng-encode ULANG seluruh string (dia anggap String url = template
     *     mentah), jadi "%2F" ikut ter-encode lagi jadi "%252F".
     *  2. Pindah ke {placeholder}+uriVariables -> ternyata Spring TIDAK
     *     meng-encode '/' di dalam nilai variabel path sama sekali (setelah
     *     nilai disisipkan, dia encode satu string utuh dan '/' dianggap sah
     *     di posisi manapun), jadi balik ke masalah semula: '/' mentah,
     *     server baca sebagai banyak segmen path, 404.
     *
     * Solusi yang benar: encode SATU KALI pakai UriUtils.encodePathSegment
     * (utilitas Spring yang memang untuk satu segmen path, meng-encode '/'
     * jadi %2F dengan benar), lalu bungkus jadi objek java.net.URI dan
     * panggil exchange(URI, ...) -- bukan exchange(String, ...) -- supaya
     * RestTemplate memakainya apa adanya, tanpa proses encode ulang.
     */
    private java.net.URI uriResult(String segmenAkhir, String akhiranPath) {
        String segmenTerenkode;
        try {
            segmenTerenkode = UriUtils.encodePathSegment(segmenAkhir, "UTF-8");
        } catch (Exception e) {
            segmenTerenkode = segmenAkhir;
        }
        return java.net.URI.create(URL + "/result/" + segmenTerenkode + (akhiranPath == null ? "" : akhiranPath));
    }

    public ApiGEULIS() {
        try {
            URL = koneksiDB.HOSTWSGEULIS();
            ApiKey = koneksiDB.KEYWSGEULIS();
        } catch (Exception ex) {
            System.out.println("Notifikasi : " + ex);
        }
    }

    private String esc(String s) {
        // Escape minimal untuk nilai string di dalam JSON manual (pola sama
        // seperti requestJson di ApiMEDQLAB, tapi ditambah escaping supaya
        // nama pasien/dokter yang mengandung kutip tidak merusak JSON).
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    private String escHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String hitungUmur(String tglLahir) {
        try {
            if (tglLahir == null || tglLahir.trim().length() < 10) return "";
            java.time.LocalDate lahir = java.time.LocalDate.parse(tglLahir.trim().substring(0, 10));
            java.time.Period p = java.time.Period.between(lahir, java.time.LocalDate.now());
            if (p.getYears() >= 1) return p.getYears() + " th";
            if (p.getMonths() >= 1) return p.getMonths() + " bln";
            return p.getDays() + " hr";
        } catch (Exception e) {
            return "";
        }
    }

    private String jkLengkap(String jk) {
        if (jk == null) return "";
        String j = jk.trim().toUpperCase();
        if (j.equals("L") || j.startsWith("LAKI")) return "Laki-laki";
        if (j.equals("P") || j.startsWith("PEREMP")) return "Perempuan";
        return jk.trim();
    }

    /**
     * Tampilkan dialog instruksi setelah order berhasil terkirim (blok
     * "instructions" dari balasan GeuLIS). Khanza tidak perlu tahu pemetaan
     * alat -- semuanya dari GeuLIS, ikut berubah otomatis kalau pemetaannya
     * berubah.
     */
    private void tampilInstruksi(JsonNode ins, String jk, String tglLahir) {
        String sampleId = ins.path("sample_id").asText();
        if (sampleId.equals("")) sampleId = ins.path("medical_record_no").asText();

        JsonNode pasien = ins.path("patient");
        String namaPasien = pasien.path("name").asText();
        String rm = pasien.path("medical_record_no").asText();
        if (rm.equals("")) rm = ins.path("medical_record_no").asText();

        // umur & jenis kelamin langsung dari data pasien Khanza (yang memang
        // dikirim ke GeuLIS), tidak perlu baca ulang dari balasan.
        String kelamin = jkLengkap(jk);
        String umur = hitungUmur(tglLahir);

        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:Tahoma;font-size:11px;width:430px;'>");
        html.append("<b style='color:#008800;font-size:12px;'>&#10003; Order terkirim ke GeuLIS</b><br><br>");
        // Judul TIDAK menyebut nama field spesifik lagi -- beda alat beda
        // nama kolom fisik di layarnya (mis. EDAN pakai "Sample ID", iChroma
        // pakai "Patient ID"), jadi disebutkan per alat di bawah, bukan satu
        // judul generik yang keliru untuk sebagian alat.
        html.append("Di alat lab, <b>KETIK / SCAN</b> nomor ini sesuai kolom yang disebut di bawah untuk masing-masing alat:<br>");
        html.append("<div style='margin:6px 0 8px 0;padding:8px;border:2px solid #333333;text-align:center;font-size:18px;font-weight:bold;letter-spacing:2px;'>")
            .append(escHtml(sampleId)).append("</div>");
        html.append("Pasien : <b>").append(escHtml(namaPasien)).append("</b>");
        if (!rm.equals("")) html.append(" (RM ").append(escHtml(rm)).append(")");
        StringBuilder demo = new StringBuilder();
        if (!kelamin.equals("")) demo.append(escHtml(kelamin));
        if (!umur.equals("")) { if (demo.length() > 0) demo.append(" &middot; "); demo.append(escHtml(umur)); }
        if (demo.length() > 0) html.append("<br>").append(demo);
        html.append("<br><br>");

        JsonNode instruments = ins.path("instruments");
        if (instruments.isArray() && instruments.size() > 0) {
            for (JsonNode alat : instruments) {
                // "input_field" -- nama kolom fisik yang benar untuk alat
                // ini (mis. "Sample ID" untuk EDAN, "Patient ID" untuk
                // iChroma II). Fallback ke "Sample ID" kalau GeuLIS versi
                // lama belum mengirim field ini -- tetap aman, cuma belum
                // sedetail versi baru.
                String inputField = alat.path("input_field").asText();
                if (inputField.equals("")) inputField = "Sample ID";
                html.append("&#9654; <b>").append(escHtml(alat.path("name").asText())).append("</b>")
                    .append(" &mdash; isi sebagai <b>").append(escHtml(inputField)).append("</b>");
                JsonNode tes = alat.path("tests");
                if (tes.isArray() && tes.size() > 0) {
                    html.append("&nbsp;&nbsp;&rarr;&nbsp;&nbsp;");
                    StringBuilder tl = new StringBuilder();
                    for (JsonNode t : tes) {
                        if (tl.length() > 0) tl.append(", ");
                        tl.append(escHtml(t.asText()));
                    }
                    html.append(tl);
                }
                html.append("<br>");
            }
        }

        JsonNode tanpaAlat = ins.path("tests_tanpa_alat");
        if (tanpaAlat.isArray() && tanpaAlat.size() > 0) {
            html.append("<br><b style='color:#cc6600;'>&#9888; Tes berikut belum dipetakan ke alat &mdash; hasil harus diinput manual:</b><br>");
            for (JsonNode t : tanpaAlat) {
                html.append("&nbsp;&nbsp;&nbsp;- ").append(escHtml(t.asText())).append("<br>");
            }
        }

        String catatan = ins.path("catatan").asText();
        if (!catatan.equals("")) {
            html.append("<br><span style='color:#666666;font-size:10px;'>").append(escHtml(catatan)).append("</span>");
        }

        html.append("</body></html>");
        JOptionPane.showMessageDialog(null, html.toString(), "Order Terkirim - GeuLIS", JOptionPane.INFORMATION_MESSAGE);
    }

    private List<String> kumpulkanTests(String noorder) {
        // Kode paket (kd_jenis_prw) HANYA dikirim untuk paket yang memang
        // tidak punya breakdown detail sama sekali (mis. paket atomik satu
        // tes seperti "LAB.TS.01") -- itu satu-satunya kasus GeuLIS perlu
        // tahu id di level paket. Untuk paket yang sudah punya breakdown
        // (id_template per parameter, mis. Hematologi 20 komponen), kirim
        // id_template-nya saja; mengirim kd_jenis_prw juga di situ cuma
        // noise -- tidak pernah cocok mapping apa pun, dan berisiko rancu
        // kalau suatu saat ada yang memetakannya manual di GeuLIS padahal
        // itu kode PAKET, bukan kode satu parameter hasil.
        java.util.LinkedHashSet<String> kode = new java.util.LinkedHashSet<String>();
        try {
            java.util.LinkedHashSet<String> semuaPaket = new java.util.LinkedHashSet<String>();
            ps2 = koneksi.prepareStatement(
                "select kd_jenis_prw from permintaan_pemeriksaan_lab where noorder=?");
            try {
                ps2.setString(1, noorder);
                rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    String v = rs2.getString("kd_jenis_prw");
                    if (v != null && !v.trim().equals("")) semuaPaket.add(v.trim());
                }
            } finally {
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
            }

            java.util.Set<String> paketPunyaDetail = new java.util.HashSet<String>();
            ps2 = koneksi.prepareStatement(
                "select permintaan_detail_permintaan_lab.id_template, template_laboratorium.kd_jenis_prw "+
                "from permintaan_detail_permintaan_lab "+
                "inner join template_laboratorium on template_laboratorium.id_template=permintaan_detail_permintaan_lab.id_template "+
                "where permintaan_detail_permintaan_lab.noorder=?");
            try {
                ps2.setString(1, noorder);
                rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    String v = rs2.getString("id_template");
                    if (v != null && !v.trim().equals("")) kode.add(v.trim());
                    String paket = rs2.getString("kd_jenis_prw");
                    if (paket != null && !paket.trim().equals("")) paketPunyaDetail.add(paket.trim());
                }
            } finally {
                if (rs2 != null) rs2.close();
                if (ps2 != null) ps2.close();
            }

            for (String paket : semuaPaket) {
                if (!paketPunyaDetail.contains(paket)) kode.add(paket); // atomik, tanpa breakdown -- kirim kode paketnya
            }
        } catch (Exception e) {
            System.out.println("Notif tests : " + e);
        }
        return new ArrayList<String>(kode);
    }

    private String testsKeJson(List<String> daftar) {
        StringBuilder sb = new StringBuilder();
        for (String k : daftar) {
            if (sb.length() > 0) sb.append(",");
            sb.append("\"").append(esc(k)).append("\"");
        }
        return sb.toString();
    }

    private void kirim(String noorder, String noRm, String namaPasien, String jk, String tglLahir,
                        String prioritas, String catatan, String namaDokter, String unit,
                        String tglSampel, String jamSampel, String tglPermintaan, String jamPermintaan) {
        List<String> daftarTests = kumpulkanTests(noorder);
        try {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-api-key", ApiKey);

            String collectedAt = "";
            if (tglSampel != null && !tglSampel.trim().equals("") && !tglSampel.trim().equals("0000-00-00")) {
                collectedAt = tglSampel.trim() + " " + ((jamSampel == null || jamSampel.trim().equals("")) ? "00:00:00" : jamSampel.trim());
            }
            // Waktu permintaan SEBENARNYA dari Khanza (permintaan_lab.tgl_permintaan
            // + jam_permintaan) -- bisa lebih awal dari saat panggilan POST /order
            // ini benar-benar sampai ke GeuLIS. Tanpa ini GeuLIS selalu mencatat
            // "sekarang" sebagai waktu permintaan, keliru untuk perhitungan TAT.
            String requestedAt = "";
            if (tglPermintaan != null && !tglPermintaan.trim().equals("") && !tglPermintaan.trim().equals("0000-00-00")) {
                requestedAt = tglPermintaan.trim() + " " + ((jamPermintaan == null || jamPermintaan.trim().equals("")) ? "00:00:00" : jamPermintaan.trim());
            }

            requestJson = "{" +
                    "\"simrs_order_id\": \"" + esc(noorder) + "\"," +
                    "\"medical_record_no\": \"" + esc(noRm) + "\"," +
                    "\"patient_name\": \"" + esc(namaPasien) + "\"," +
                    "\"gender\": \"" + esc(jk) + "\"," +
                    "\"birth_date\": \"" + esc(tglLahir) + "\"," +
                    "\"priority\": \"" + (prioritas != null && prioritas.toLowerCase().contains("cito") ? "urgent" : "normal") + "\"," +
                    "\"notes\": \"" + esc(catatan) + "\"," +
                    "\"clinician_name\": \"" + esc(namaDokter) + "\"," +
                    "\"clinician_unit\": \"" + esc(unit) + "\"," +
                    "\"collected_at\": " + (collectedAt.equals("") ? "null" : "\"" + collectedAt + "\"") + "," +
                    "\"requested_at\": " + (requestedAt.equals("") ? "null" : "\"" + requestedAt + "\"") + "," +
                    "\"tests\": [" + testsKeJson(daftarTests) + "]" +
                    "}";
            System.out.println("URL : " + URL + "/order");
            System.out.println("JSON : " + requestJson);
            requestEntity = new HttpEntity(requestJson, headers);
            root = mapper.readTree(new RestTemplate().exchange(URL + "/order", HttpMethod.POST, requestEntity, String.class).getBody());
            noorderTerkonfirmasiDiGeulis.add(noorder); // sukses -- boleh dipoll cekKritisBaru() mulai sekarang
            JsonNode ins = root.path("instructions");
            if (ins.isObject()) {
                tampilInstruksi(ins, jk, tglLahir);
            } else {
                String pesan = root.path("message").asText();
                JOptionPane.showMessageDialog(null, pesan.equals("") ? "Proses kirim berhasil.." : pesan);
            }

            // unmapped_tests -- beda dari kasus 400 total di catch di bawah:
            // order ini SUDAH sukses (minimal satu tes cocok), tapi ada yang
            // dikirim SIMRS tanpa ketemu mapping/lab_tests sama sekali di
            // GeuLIS (bukan tests_tanpa_alat -- itu sudah termapping, cuma
            // belum ke alat). Tanpa ini, tes itu diam-diam tidak ikut
            // tercatat di order, dan hasilnya tidak akan pernah bisa ditarik
            // karena lab_request_item-nya memang tidak pernah tercipta.
            JsonNode belumTerpetakan = root.path("data").path("unmapped_tests");
            // Setting belum tentu ada di database.xml instalasi lama --
            // getProperty() balikin null (bukan exception) kalau key tidak
            // ada, jadi jangan langsung .trim() nilai baliknya.
            String peringatanUnmapped = koneksiDB.PERINGATANUNMAPPEDGEULIS();
            boolean tampilkanPeringatanUnmapped = peringatanUnmapped == null || !"no".equalsIgnoreCase(peringatanUnmapped.trim());
            if (tampilkanPeringatanUnmapped && belumTerpetakan.isArray() && belumTerpetakan.size() > 0) {
                List<String> kodeBelum = new ArrayList<String>();
                for (JsonNode u : belumTerpetakan) kodeBelum.add(u.asText());
                JOptionPane.showMessageDialog(null,
                    kodeBelum.size() + " pemeriksaan TIDAK ikut terkirim ke GeuLIS pada order ini "
                    + "karena belum dikenali sama sekali:\n" + String.join(", ", kodeBelum)
                    + "\n\nOrder tetap berhasil untuk pemeriksaan lain. Kalau dipetakan sekarang, "
                    + "pemetaan berlaku untuk order BERIKUTNYA saja -- order ini sendiri sudah "
                    + "terkirim dan tidak berubah, jadi hasil pemeriksaan yang hilang ini nanti "
                    + "perlu diisi manual.",
                    "Sebagian Tidak Terkirim", JOptionPane.WARNING_MESSAGE);
                tanganiKodeBelumTerpetakan(kodeBelum);
            }
        } catch (HttpClientErrorException e) {
            try {
                JsonNode err = mapper.readTree(e.getResponseBodyAsString());
                if (e.getStatusCode() == HttpStatus.CONFLICT) {
                    JOptionPane.showMessageDialog(null, "Permintaan ini sudah pernah dikirim ke GeuLIS sebelumnya.");
                } else {
                    String pesanErr = err.path("error").asText();
                    // "Tidak ada kode tes yang valid" -- BUKAN cuma tampilkan
                    // error, tapi tawarkan petakan kode-kode yang kita kirim
                    // tadi sekarang juga, lalu kirim ulang otomatis. Aman
                    // di-retry karena order belum pernah berhasil dibuat
                    // (baru gagal di sini), tidak akan bentrok 409.
                    if (e.getStatusCode() == HttpStatus.BAD_REQUEST && !daftarTests.isEmpty()) {
                        boolean adaYangDipetakan = tanganiKodeBelumTerpetakan(daftarTests);
                        if (adaYangDipetakan) {
                            int kirimUlang = JOptionPane.showConfirmDialog(null,
                                "Kirim ulang permintaan ini sekarang?", "Kirim Ulang",
                                JOptionPane.YES_NO_OPTION);
                            if (kirimUlang == JOptionPane.YES_OPTION) {
                                kirim(noorder, noRm, namaPasien, jk, tglLahir, prioritas, catatan, namaDokter, unit, tglSampel, jamSampel, tglPermintaan, jamPermintaan);
                            }
                            return;
                        }
                    }
                    JOptionPane.showMessageDialog(null, "Pengiriman gagal: " + (pesanErr.equals("") ? e.getMessage() : pesanErr));
                }
            } catch (Exception parseErr) {
                JOptionPane.showMessageDialog(null, "Pengiriman gagal: " + e.getMessage());
            }
            System.out.println("Notif : " + e);
        } catch (Exception e) {
            System.out.println("Notif : " + e);
            if (e.toString().contains("UnknownHostException") || e.toString().contains("ConnectException") || e.toString().contains("404")) {
                JOptionPane.showMessageDialog(null, "Koneksi ke server GeuLIS terputus...!");
            } else {
                JOptionPane.showMessageDialog(null, "Pengiriman gagal, silahkan hubungi Administrator...!\n" + e);
            }
        }
    }

    /**
     * Untuk tiap kode tes yang gagal dikenali GeuLIS: kalau ada kandidat
     * pemeriksaan GeuLIS yang masuk akal (lihat adaKandidatMasukAkal()),
     * tanyakan apakah mau dipetakan sekarang, cari &amp; petakan lewat POST
     * /test-catalog/map -- kalau tidak ada kandidat sama sekali, dilewati
     * diam-diam (LIS memang belum bisa mengerjakan pemeriksaan ini, tidak
     * ada gunanya menawarkan pencarian). Nama lokalnya dicari dari
     * template_laboratorium (id_template) dulu, kalau tidak ketemu coba
     * jns_perawatan_lab (kd_jenis_prw) -- kumpulkanTests() memang kirim dua
     * level sekaligus.
     *
     * @return true kalau minimal satu kode berhasil dipetakan (jadi kirim
     *         ulang order ada gunanya).
     */
    private boolean tanganiKodeBelumTerpetakan(List<String> kodeBelum) {
        if (kodeBelum == null || kodeBelum.isEmpty()) return false;
        // Ambil katalog SEKALI, dipakai ulang untuk semua kode -- sebelumnya
        // pilihKodeGeulis() fetch GET /test-catalog sendiri tiap kode, jadi
        // kalau ada 5 kode yang belum terpetakan itu 5x panggilan percuma.
        List<JsonNode> katalog = ambilKatalogGeulis();
        boolean adaYangDipetakan = false;
        for (String kode : kodeBelum) {
            String namaLokal = cariNamaLokal(kode);
            // Jangan tawarkan "cari & petakan" kalau memang tidak ada
            // kandidat yang masuk akal di GeuLIS -- kalau LIS belum punya
            // alat yang mengerjakan pemeriksaan sejenis sama sekali, dialog
            // pencarian cuma bikin petugas capek scroll tanpa hasil, dan
            // menyiratkan seolah ada sesuatu untuk dipetakan padahal tidak.
            // Dilewati DIAM-DIAM (bukan popup info) -- ringkasan awal di
            // kirim() sudah menyebutkan kode ini termasuk yang tidak
            // terkirim, popup lagi di sini cuma mengulang info yang sama.
            if (!adaKandidatMasukAkal(namaLokal, katalog)) {
                System.out.println("Kode " + kode + " (" + namaLokal + ") -- tidak ada kandidat instrumen di GeuLIS, dilewati (isi manual).");
                continue;
            }
            int tanya = JOptionPane.showConfirmDialog(null,
                "Kode \"" + kode + "\"" + (namaLokal.equals("") ? "" : " (" + namaLokal + ")")
                    + " belum dikenali GeuLIS.\nCari & petakan ke pemeriksaan GeuLIS sekarang?",
                "Kode Belum Dipetakan", JOptionPane.YES_NO_OPTION);
            if (tanya != JOptionPane.YES_OPTION) continue;
            String lisCode = pilihKodeGeulis(kode, namaLokal, katalog);
            if (lisCode == null) continue;
            if (petakanKeGeulis(lisCode, kode)) {
                adaYangDipetakan = true;
                JOptionPane.showMessageDialog(null, "Berhasil dipetakan: " + kode + " -> " + lisCode);
            }
        }
        return adaYangDipetakan;
    }

    /**
     * "Masuk akal" = ada minimal satu pemeriksaan GeuLIS yang namanya
     * tumpang-tindih kata (skor &gt; 0) dengan namaLokal DAN sudah terhubung
     * ke alat -- kalau cuma cocok nama tapi belum ada alatnya, LIS juga
     * belum bisa benar-benar mengerjakan, jadi tetap tidak dianggap kandidat
     * yang berguna untuk ditawarkan sekarang.
     */
    private boolean adaKandidatMasukAkal(String namaLokal, List<JsonNode> katalog) {
        if (namaLokal == null || namaLokal.trim().equals("") || katalog == null) return false;
        java.util.Set<String> kataLokal = tokenKata(namaLokal);
        if (kataLokal.isEmpty()) return false;
        for (JsonNode t : katalog) {
            if (!t.path("instrument_linked").asBoolean(false)) continue;
            if (skorKataSama(kataLokal, tokenKata(t.path("name").asText())) > 0) return true;
        }
        return false;
    }

    private List<JsonNode> ambilKatalogGeulis() {
        List<JsonNode> daftarTes = new ArrayList<JsonNode>();
        if (URL == null || URL.trim().equals("")) return daftarTes;
        try {
            HttpHeaders h = new HttpHeaders();
            h.add("x-api-key", ApiKey);
            HttpEntity req = new HttpEntity(h);
            String body = new RestTemplate().exchange(URL + "/test-catalog", HttpMethod.GET, req, String.class).getBody();
            JsonNode rootKatalog = mapper.readTree(body);
            JsonNode tests = rootKatalog.path("tests");
            if (tests.isArray()) for (JsonNode t : tests) daftarTes.add(t);
        } catch (Exception e) {
            System.out.println("Notif ambil katalog GeuLIS : " + e);
        }
        return daftarTes;
    }

    private String cariNamaLokal(String kode) {
        PreparedStatement psNama = null;
        ResultSet rsNama = null;
        try {
            psNama = koneksi.prepareStatement("select Pemeriksaan from template_laboratorium where id_template=?");
            psNama.setString(1, kode);
            rsNama = psNama.executeQuery();
            if (rsNama.next()) return rsNama.getString(1);
        } catch (Exception e) {
            System.out.println("Notif cari nama (template) : " + e);
        } finally {
            try { if (rsNama != null) rsNama.close(); } catch (Exception ignore) {}
            try { if (psNama != null) psNama.close(); } catch (Exception ignore) {}
        }
        try {
            psNama = koneksi.prepareStatement("select nm_perawatan from jns_perawatan_lab where kd_jenis_prw=?");
            psNama.setString(1, kode);
            rsNama = psNama.executeQuery();
            if (rsNama.next()) return rsNama.getString(1);
        } catch (Exception e) {
            System.out.println("Notif cari nama (jenis perawatan) : " + e);
        } finally {
            try { if (rsNama != null) rsNama.close(); } catch (Exception ignore) {}
            try { if (psNama != null) psNama.close(); } catch (Exception ignore) {}
        }
        return "";
    }

    /**
     * Dialog cari pemeriksaan GeuLIS yang cocok untuk satu kode Khanza --
     * kebalikan arah dari DlgSinkronisasiKatalogGeuLIS (yang cari dari
     * Khanza untuk satu kode GeuLIS). Tebakan terbaik (skor kata sama
     * terbanyak dengan namaLokal) ditaruh paling atas.
     *
     * @return lis_code yang dipilih, atau null kalau dibatalkan/katalog kosong.
     */
    private String pilihKodeGeulis(String kodeLokal, String namaLokal, List<JsonNode> daftarTesSumber) {
        if (URL == null || URL.trim().equals("") || daftarTesSumber == null || daftarTesSumber.isEmpty()) return null;
        List<JsonNode> daftarTes = new ArrayList<JsonNode>(daftarTesSumber);

        final java.util.Set<String> kataLokal = tokenKata(namaLokal);
        java.util.Collections.sort(daftarTes, new java.util.Comparator<JsonNode>() {
            @Override
            public int compare(JsonNode a, JsonNode b) {
                int skorA = skorKataSama(kataLokal, tokenKata(a.path("name").asText()));
                int skorB = skorKataSama(kataLokal, tokenKata(b.path("name").asText()));
                if (skorA != skorB) return skorB - skorA;
                return a.path("name").asText().compareToIgnoreCase(b.path("name").asText());
            }
        });

        DefaultTableModel modelPilih = new DefaultTableModel(new Object[]{"Kode LIS", "Nama GeuLIS", "Satuan", "Terhubung Alat"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (JsonNode t : daftarTes) {
            modelPilih.addRow(new Object[]{
                t.path("lis_code").asText(),
                t.path("name").asText(),
                t.path("unit").asText(),
                t.path("instrument_linked").asBoolean(false) ? "Ya" : "-"
            });
        }
        JTable tablePilih = new JTable(modelPilih);
        if (modelPilih.getRowCount() > 0) tablePilih.setRowSelectionInterval(0, 0);

        JPanel panel = new JPanel(new java.awt.BorderLayout(0, 6));
        panel.add(new JLabel("Kode Khanza \"" + kodeLokal + "\"" + (namaLokal.equals("") ? "" : " (" + namaLokal + ")")
            + " -- pilih pemeriksaan GeuLIS yang cocok (tebakan terbaik di atas):"), java.awt.BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tablePilih);
        scroll.setPreferredSize(new java.awt.Dimension(580, 320));
        panel.add(scroll, java.awt.BorderLayout.CENTER);

        int pilih = JOptionPane.showConfirmDialog(null, panel, "Petakan \"" + kodeLokal + "\"", JOptionPane.OK_CANCEL_OPTION);
        if (pilih != JOptionPane.OK_OPTION) return null;
        int sel = tablePilih.getSelectedRow();
        if (sel < 0) return null;
        return String.valueOf(modelPilih.getValueAt(sel, 0));
    }

    private java.util.Set<String> tokenKata(String s) {
        java.util.Set<String> hasil = new java.util.HashSet<String>();
        if (s == null) return hasil;
        for (String kata : s.toLowerCase().split("[^a-z0-9]+")) {
            if (kata.length() >= 2) hasil.add(kata);
        }
        return hasil;
    }

    private int skorKataSama(java.util.Set<String> a, java.util.Set<String> b) {
        int skor = 0;
        for (String kata : a) if (b.contains(kata)) skor++;
        return skor;
    }

    /** Tempelkan lis_code ke kode Khanza lewat POST /test-catalog/map (lihat DlgSinkronisasiKatalogGeuLIS untuk kontrak lengkapnya). */
    private boolean petakanKeGeulis(String lisCode, String kodeLokal) {
        try {
            String body = "{\"lis_code\":\"" + esc(lisCode) + "\",\"id_template\":\"" + esc(kodeLokal) + "\"}";
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("x-api-key", ApiKey);
            HttpEntity req = new HttpEntity(body, h);
            new RestTemplate().exchange(URL + "/test-catalog/map", HttpMethod.POST, req, String.class);
            return true;
        } catch (HttpClientErrorException e) {
            String pesanErr;
            try {
                JsonNode err = mapper.readTree(e.getResponseBodyAsString());
                String p = err.path("error").asText();
                pesanErr = p.equals("") ? e.getMessage() : p;
            } catch (Exception parseErr) {
                pesanErr = e.getMessage();
            }
            JOptionPane.showMessageDialog(null, "Gagal memetakan \"" + kodeLokal + "\": " + pesanErr);
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal konek ke GeuLIS: " + e.getMessage());
            return false;
        }
    }

    public void kirimRalan(String nopermintaan) {
        try {
            ps = koneksi.prepareStatement(
                "select permintaan_lab.noorder,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,"+
                "permintaan_lab.informasi_tambahan,permintaan_lab.diagnosa_klinis,permintaan_lab.dokter_perujuk,dokter.nm_dokter,"+
                "poliklinik.nm_poli,permintaan_lab.status,"+
                "if(permintaan_lab.tgl_sampel='0000-00-00','',permintaan_lab.tgl_sampel) as tgl_sampel,"+
                "if(permintaan_lab.jam_sampel='00:00:00','',permintaan_lab.jam_sampel) as jam_sampel,"+
                "if(permintaan_lab.tgl_permintaan='0000-00-00','',permintaan_lab.tgl_permintaan) as tgl_permintaan,"+
                "if(permintaan_lab.jam_permintaan='00:00:00','',permintaan_lab.jam_permintaan) as jam_permintaan "+
                "from permintaan_lab "+
                "inner join reg_periksa on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                "inner join dokter on permintaan_lab.dokter_perujuk=dokter.kd_dokter "+
                "inner join poliklinik on reg_periksa.kd_poli=poliklinik.kd_poli "+
                "where permintaan_lab.noorder=?");
            try {
                ps.setString(1, nopermintaan);
                rs = ps.executeQuery();
                if (rs.next()) {
                    // Jangan kirim sebelum sampel benar-benar diambil --
                    // tanpa ini, collected_at yang dikirim ke GeuLIS jadi
                    // null (perilaku lama, dianggap "sekarang"), padahal
                    // spesimennya sendiri belum ada di tangan lab. GeuLIS
                    // juga langsung set status 'collected' begitu
                    // collected_at terisi (lihat docs/BRIDGING_SIMRS.md),
                    // jadi kirim lebih awal bikin GeuLIS mengira sampel
                    // sudah diambil padahal belum.
                    if (rs.getString("tgl_sampel").trim().equals("")) {
                        JOptionPane.showMessageDialog(null,
                            "Sampel untuk permintaan ini belum diambil (Tgl/Jam Sampel masih kosong).\n"
                            + "Catat pengambilan sampel dulu di menu Permintaan Laboratorium, "
                            + "baru kirim ke GeuLIS.");
                        return;
                    }
                    String catatan = "[ralan] " + rs.getString("nm_poli") + " - " + rs.getString("nm_dokter") +
                            (rs.getString("diagnosa_klinis") != null && !rs.getString("diagnosa_klinis").trim().equals("") ? " - " + rs.getString("diagnosa_klinis") : "");
                    kirim(rs.getString("noorder"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien"),
                          rs.getString("jk"), rs.getString("tgl_lahir"), rs.getString("informasi_tambahan"),
                          catatan, rs.getString("nm_dokter"), rs.getString("nm_poli"),
                          rs.getString("tgl_sampel"), rs.getString("jam_sampel"),
                          rs.getString("tgl_permintaan"), rs.getString("jam_permintaan"));
                } else {
                    JOptionPane.showMessageDialog(null, "Data permintaan tidak ditemukan.");
                }
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi : " + ex);
            JOptionPane.showMessageDialog(null, "Gagal menyiapkan data untuk dikirim...!\n" + ex);
        }
    }

    public void kirimRanap(String nopermintaan) {
        try {
            ps = koneksi.prepareStatement(
                "select permintaan_lab.noorder,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.tgl_lahir,"+
                "permintaan_lab.informasi_tambahan,permintaan_lab.diagnosa_klinis,permintaan_lab.dokter_perujuk,dokter.nm_dokter,"+
                "bangsal.nm_bangsal,permintaan_lab.status,"+
                "if(permintaan_lab.tgl_sampel='0000-00-00','',permintaan_lab.tgl_sampel) as tgl_sampel,"+
                "if(permintaan_lab.jam_sampel='00:00:00','',permintaan_lab.jam_sampel) as jam_sampel,"+
                "if(permintaan_lab.tgl_permintaan='0000-00-00','',permintaan_lab.tgl_permintaan) as tgl_permintaan,"+
                "if(permintaan_lab.jam_permintaan='00:00:00','',permintaan_lab.jam_permintaan) as jam_permintaan "+
                "from permintaan_lab "+
                "inner join reg_periksa on permintaan_lab.no_rawat=reg_periksa.no_rawat "+
                "inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                "inner join dokter on permintaan_lab.dokter_perujuk=dokter.kd_dokter "+
                "inner join kamar_inap on reg_periksa.no_rawat=kamar_inap.no_rawat "+
                "inner join kamar on kamar_inap.kd_kamar=kamar.kd_kamar "+
                "inner join bangsal on kamar.kd_bangsal=bangsal.kd_bangsal "+
                "where permintaan_lab.noorder=? group by permintaan_lab.noorder");
            try {
                ps.setString(1, nopermintaan);
                rs = ps.executeQuery();
                if (rs.next()) {
                    // Sama seperti kirimRalan() -- jangan kirim sebelum
                    // sampel benar-benar diambil.
                    if (rs.getString("tgl_sampel").trim().equals("")) {
                        JOptionPane.showMessageDialog(null,
                            "Sampel untuk permintaan ini belum diambil (Tgl/Jam Sampel masih kosong).\n"
                            + "Catat pengambilan sampel dulu di menu Permintaan Laboratorium, "
                            + "baru kirim ke GeuLIS.");
                        return;
                    }
                    String catatan = "[ranap] " + rs.getString("nm_bangsal") + " - " + rs.getString("nm_dokter") +
                            (rs.getString("diagnosa_klinis") != null && !rs.getString("diagnosa_klinis").trim().equals("") ? " - " + rs.getString("diagnosa_klinis") : "");
                    kirim(rs.getString("noorder"), rs.getString("no_rkm_medis"), rs.getString("nm_pasien"),
                          rs.getString("jk"), rs.getString("tgl_lahir"), rs.getString("informasi_tambahan"),
                          catatan, rs.getString("nm_dokter"), rs.getString("nm_bangsal"),
                          rs.getString("tgl_sampel"), rs.getString("jam_sampel"),
                          rs.getString("tgl_permintaan"), rs.getString("jam_permintaan"));
                } else {
                    JOptionPane.showMessageDialog(null, "Data permintaan tidak ditemukan.");
                }
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception ex) {
            System.out.println("Notifikasi : " + ex);
            JOptionPane.showMessageDialog(null, "Gagal menyiapkan data untuk dikirim...!\n" + ex);
        }
    }

    /**
     * @return true kalau ada hasil yang layak ditampilkan di form input
     *         (DlgPeriksaLaboratorium) -- caller (DlgCariPermintaanLab)
     *         cuma buka form itu kalau true, supaya petugas tidak diseret ke
     *         form kosong saat order masih menunggu verifikasi di GeuLIS
     *         sama sekali (tetap di form daftar permintaan, sesuai
     *         permintaan user).
     */
    public boolean ambil(String nopermintaan) {
        noorderTerakhir = nopermintaan;
        // Bersihkan dulu SEBELUM mencoba ambil apa pun -- bukan cuma pada
        // jalur sukses. Kalau ini dilewati (404, koneksi putus, belum ada
        // hasil, dst.) tapi baris sisa dari order LAIN yang berhasil ditarik
        // sebelumnya masih ada di sini, DlgPeriksaLaboratorium.tampilGEULIS()
        // akan menampilkan hasil order yang salah tanpa gejala apa pun --
        // petugas mengira itu hasil order yang baru diminta ini. Order yang
        // memang tidak ditemukan harus tampil KOSONG, bukan tampil punya
        // order lain.
        Sequel.queryu("delete from temporary_permintaan_lab where temp37='" + akses.getalamatip() + "'");
        try {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-api-key", ApiKey);
            System.out.println("URL : " + URL + "/result/" + nopermintaan);
            requestEntity = new HttpEntity(headers);
            // Pakai {placeholder} + uriVariable, BUKAN concat manual dengan
            // urlEnc() -- RestTemplate meng-encode ULANG string URL yang
            // diberi apa adanya, jadi hasil urlEnc() ("%2F") malah ikut
            // ter-encode lagi jadi "%252F" (double-encoding -> 404 terus).
            // Lewat uriVariable, RestTemplate sendiri yang encode SEKALI
            // dengan benar, termasuk '/' di dalam nopermintaan.
            requestJson = new RestTemplate().exchange(uriResult(nopermintaan, null), HttpMethod.GET, requestEntity, String.class).getBody();
            System.out.println("Result : " + requestJson);
            root = mapper.readTree(requestJson);

            // orphan_candidates -- hasil "yatim" GeuLIS (request_id NULL,
            // lihat commit efcc394/8d4af43 GeuLIS) yang order INI salah satu
            // kandidat permintaannya. Ditawarkan tautkan dari sini SEBELUM
            // cek results biasa -- order bisa saja belum punya results sama
            // sekali tapi ADA kandidat yatim yang menunggu ditautkan.
            JsonNode kandidatYatim = root.path("orphan_candidates");
            if (kandidatYatim.isArray() && kandidatYatim.size() > 0) {
                if (tawarkanTautkanYatim(nopermintaan, kandidatYatim)) {
                    return ambil(nopermintaan); // ambil ulang -- hasil yang baru ditautkan langsung ikut
                }
            }

            JsonNode results = root.path("results");
            if (!results.isArray() || results.size() == 0) {
                JOptionPane.showMessageDialog(null, "Belum ada hasil yang bisa diambil dari GeuLIS.");
                hasilTerakhir = null;
                return false;
            }

            // Simpan mentah dulu -- dipakai verifikasiSemua() walau belum ada
            // satu pun yang completed, karena itu justru kasus yang perlu
            // diverifikasi sekarang, bukan ditolak.
            hasilTerakhir = results;
            noorderTerkonfirmasiDiGeulis.add(nopermintaan); // order ini nyata ada di GeuLIS -- boleh dipoll cekKritisBaru()

            int jmlSelesai = 0, jmlBelum = 0;
            for (JsonNode r : results) {
                String st = r.path("status").asText();
                if (st.equals("completed")) jmlSelesai++;
                else if (st.equals("preliminary")) jmlBelum++;
            }
            // needs_report_count dari GeuLIS (§ GET /result) -- subset dari
            // yang preliminary yang WAJIB isi "dilaporkan ke siapa" dulu di
            // verifikasiSemua() karena kritis/abnormal/delta mencurigakan.
            // Dipakai cuma untuk kalimat peringatan lebih tegas di sini,
            // bukan dihitung ulang manual dari results[].
            // Dihitung sendiri dari yang masih preliminary: sejak gerbang
            // verifikasi dilepas, needs_report_count/report_pending_count dari
            // GeuLIS ikut menghitung hasil yang SUDAH diverifikasi tapi belum
            // dilaporkan -- bukan itu yang dimaksud pesan "menunggu verifikasi".
            int needsReportCount = 0;
            for (JsonNode r : results) {
                if (!"preliminary".equals(r.path("status").asText())) continue;
                if (r.path("report_pending").asBoolean(r.path("needs_report_before_verify").asBoolean(false))) needsReportCount++;
            }
            if (jmlSelesai == 0) {
                // Tawarkan langsung di sini -- bukan cuma info pasif yang
                // menyuruh klik tombol lain, lalu klik "Ambil Hasil" lagi
                // sesudahnya. Kalau petugas pilih Ya, verifikasiSemua()
                // menangani semuanya (termasuk form PMK 43/2013 kalau perlu)
                // dan otomatis ambil ulang di dalamnya -- hasil pemanggilan
                // itu yang menentukan apakah form input akhirnya dibuka.
                int pilihan = JOptionPane.showConfirmDialog(null,
                    jmlBelum + " hasil dari alat sudah siap diverifikasi di GeuLIS"
                    + (needsReportCount > 0 ? " (" + needsReportCount + " di antaranya KRITIS/ABNORMAL, wajib dilaporkan)" : "")
                    + ".\n\nVerifikasi sekarang?",
                    "Verifikasi Hasil", JOptionPane.YES_NO_OPTION);
                if (pilihan == JOptionPane.YES_OPTION) {
                    return verifikasiSemua();
                }
                return false; // belum ada yang completed -- jangan buka form input, tidak ada apa pun untuk ditampilkan
            }

            // (sudah dibersihkan di awal method, sebelum panggilan GET)
            i = 0;
            for (JsonNode r : results) {
                String status = r.path("status").asText();
                // pending -- alat belum kasih hasil sama sekali, tidak ada
                // apa pun untuk ditampilkan. completed dan preliminary
                // (menunggu verifikasi) keduanya tetap dicatat di sini
                // supaya tampilGEULIS() bisa membedakan tes yang memang
                // belum ada progres dari yang sudah ada hasil tapi masih
                // menunggu diverifikasi -- keduanya kalau tidak dicatat
                // sama sekali akan tampak SAMA (kosong polos) di grid Khanza,
                // padahal beda jauh: satu tinggal diverifikasi, satu belum
                // dikerjakan alat sama sekali.
                if (!status.equals("completed") && !status.equals("preliminary")) {
                    continue;
                }
                String codeSimrs = r.path("code_simrs").isNull() ? "" : r.path("code_simrs").asText();
                if (codeSimrs.trim().equals("")) {
                    continue; // tidak terpetakan ke id_template, tidak bisa dicocokkan ke template_laboratorium
                }
                String namaTes = r.path("test_name").isNull() ? "" : r.path("test_name").asText();
                String nilai, flag, referensi;
                if (status.equals("completed")) {
                    nilai = r.path("result_value").isNull() ? "" : r.path("result_value").asText();
                    flag = r.path("flag").isNull() ? "" : r.path("flag").asText();
                    referensi = r.path("reference").isNull() ? "" : r.path("reference").asText();
                } else {
                    // preliminary -- SENGAJA nilai dikosongkan (bukan masuk
                    // rekam medis sebelum diverifikasi), flag GeuLIS (mis.
                    // "critical") juga tidak ditampilkan tanpa nilainya --
                    // cuma tandai statusnya di kolom Keterangan.
                    nilai = "";
                    flag = "Menunggu Verifikasi GeuLIS";
                    referensi = "";
                }

                Sequel.menyimpan(
                    "temporary_permintaan_lab","'"+i+"','"+codeSimrs+"','"+namaTes+"','"+nilai+"','"+flag+"','"+referensi+"','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','','"+akses.getalamatip()+"'","Periksa Lab"
                );
                i++;
            }
            if (i == 0) {
                JOptionPane.showMessageDialog(null, "Hasil sudah terverifikasi tapi belum ada pemeriksaan yang terpetakan (cek menu Mapping SIMRS).");
            } else if (jmlBelum > 0) {
                // Sebagian sudah tercatat ke Khanza (form tetap dibuka
                // apa pun jawabannya di sini, sudah ada isinya), tapi masih
                // ada yang preliminary -- tawarkan verifikasi sisanya
                // sekarang juga, bukan cuma info pasif. Kalau petugas pilih
                // Ya, verifikasiSemua() akan ambil ulang sendiri di dalamnya
                // sehingga form yang terbuka nanti sudah memuat hasil
                // terbaru, bukan cuma yang tercatat sebelum verifikasi ini.
                int pilihan = JOptionPane.showConfirmDialog(null,
                    "Sebagian hasil tercatat ke Khanza. " + jmlBelum + " hasil lain masih menunggu "
                    + "verifikasi di GeuLIS"
                    + (needsReportCount > 0 ? " (" + needsReportCount + " di antaranya KRITIS/ABNORMAL, wajib dilaporkan)" : "")
                    + ".\n\nVerifikasi sisanya sekarang?",
                    "Verifikasi Hasil", JOptionPane.YES_NO_OPTION);
                if (pilihan == JOptionPane.YES_OPTION) {
                    verifikasiSemua(); // ambil ulang otomatis di dalamnya kalau berhasil -- hasilnya diabaikan di sini karena form tetap dibuka (sudah ada i>0 completed)
                }
            }
            tawarkanLaporKritisTertunda(results);
            return true;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                JOptionPane.showMessageDialog(null, "Data order tidak ditemukan di GeuLIS.");
            } else {
                JOptionPane.showMessageDialog(null, "Gagal mengambil hasil dari GeuLIS: " + e.getMessage());
            }
            System.out.println("Notif : " + e);
            return false;
        } catch (Exception ex) {
            System.out.println("Notifikasi : " + ex);
            if (ex.toString().contains("UnknownHostException") || ex.toString().contains("ConnectException") || ex.toString().contains("404")) {
                JOptionPane.showMessageDialog(null, "Koneksi ke server GeuLIS terputus...!");
            } else {
                JOptionPane.showMessageDialog(null, "Gagal mengambil hasil, silahkan hubungi Administrator...!\n" + ex);
            }
            return false;
        }
    }

    /**
     * Tampilkan dialog daftar hasil "yatim" (lihat GeuLIS commit efcc394/
     * 8d4af43) yang order ini salah satu kandidat permintaannya, biarkan
     * petugas pilih mana yang benar-benar mau ditautkan -- SENGAJA tidak
     * auto-tautkan meski skornya "rm_persis", supaya keputusan identitas
     * pasien/hasil tetap di tangan petugas (pelajaran yang sama seperti
     * yang sudah ditulis GeuLIS sendiri soal auto-tautkan).
     *
     * @return true kalau minimal satu berhasil ditautkan (jadi ambil ulang
     *         ada gunanya).
     */
    private boolean tawarkanTautkanYatim(String noorder, JsonNode kandidatYatim) {
        JDialog dlg = new JDialog((java.awt.Frame) null, "Hasil Belum Cocok -- Tautkan ke Order Ini?", true);
        dlg.setSize(700, 380);
        dlg.setLocationRelativeTo(null);
        dlg.setLayout(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(new Object[]{
            "Tautkan", "Tes", "Nilai", "Satuan", "Alat", "ID Terkirim di Alat", "Diterima", "Kecocokan"
        }, 0) {
            @Override
            public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
            @Override
            public boolean isCellEditable(int r, int c) { return c == 0; }
        };
        for (JsonNode k : kandidatYatim) {
            // Cuma kecocokan "rm_persis" (RM pasien sama persis dengan ID
            // yang diketik di alat) yang otomatis tercentang -- kecocokan
            // lain (mirip/tes cocok) masih perlu petugas periksa dulu
            // sebelum ditautkan, jangan asal centang semua.
            boolean skorTinggi = "rm_persis".equals(k.path("skor_kecocokan").asText());
            model.addRow(new Object[]{
                skorTinggi, k.path("test_name").asText(), k.path("result_value").asText(), k.path("unit").asText(),
                k.path("instrument_name").asText(), k.path("sample_id_terkirim").asText(),
                k.path("received_at").asText(), k.path("skor_kecocokan").asText()
            });
        }
        JTable table = new JTable(model);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        dlg.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel penjelasan = new JLabel("<html>GeuLIS menemukan hasil dari alat yang belum pasti milik permintaan mana, "
            + "dan order ini salah satu kandidatnya. Periksa dulu sebelum menautkan -- "
            + "\"ID Terkirim di Alat\" adalah nilai mentah yang diketik/di-scan petugas (bisa saja salah).</html>");
        penjelasan.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        dlg.add(penjelasan, BorderLayout.NORTH);

        JButton btnTautkan = new JButton("Tautkan yang Dicentang");
        JButton btnBatal = new JButton("Batal");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnTautkan);
        tombol.add(btnBatal);
        dlg.add(tombol, BorderLayout.SOUTH);

        boolean[] adaYangTertaut = {false};
        btnBatal.addActionListener(e -> dlg.dispose());
        btnTautkan.addActionListener(e -> {
            int berhasil = 0, gagal = 0;
            StringBuilder pesanGagal = new StringBuilder();
            for (int i = 0; i < model.getRowCount(); i++) {
                if (!Boolean.TRUE.equals(model.getValueAt(i, 0))) continue;
                long resultId = kandidatYatim.get(i).path("result_id").asLong();
                String namaTes = String.valueOf(model.getValueAt(i, 1));
                if (tautkanHasilYatim(resultId, noorder)) {
                    berhasil++;
                    adaYangTertaut[0] = true;
                } else {
                    gagal++;
                    pesanGagal.append(namaTes).append("\n");
                }
            }
            if (berhasil == 0 && gagal == 0) {
                JOptionPane.showMessageDialog(dlg, "Centang minimal satu hasil dulu.");
                return;
            }
            JOptionPane.showMessageDialog(dlg, berhasil + " berhasil ditautkan, " + gagal + " gagal."
                + (gagal > 0 ? "\n\nGagal:\n" + pesanGagal : ""));
            dlg.dispose();
        });

        dlg.setVisible(true);
        return adaYangTertaut[0];
    }

    /**
     * Hasil kritis yang SUDAH diverifikasi tapi belum dilaporkan (report_pending
     * di GET /result) dan belum punya catatan apa pun di Khanza -- mis. diverifikasi
     * langsung dari LIS -- ditawarkan dilaporkan dari sini. Yang sudah punya
     * catatan lokal (termasuk MENYUSUL) dilewati: sudah diingatkan lewat
     * tombol "Nilai Kritis" di form hasil, jangan diulang.
     */
    private void tawarkanLaporKritisTertunda(JsonNode results) {
        List<JsonNode> belumLapor = new ArrayList<JsonNode>();
        for (JsonNode r : results) {
            if (!"completed".equals(r.path("status").asText())) continue;
            if (!r.path("report_pending").asBoolean(false)) continue;
            String rid = r.path("result_id").asText();
            if (rid.equals("") || PelaporanKritisLab.adaCatatan(rid)) continue;
            belumLapor.add(r);
        }
        if (belumLapor.isEmpty()) return;

        StringBuilder rt = new StringBuilder("<html><b>Hasil kritis yang sudah diverifikasi tapi belum dilaporkan:</b><br>");
        for (JsonNode r : belumLapor) {
            rt.append("&nbsp;&nbsp;&bull; ").append(escHtml(r.path("test_name").asText())).append(": <b>")
                .append(escHtml(r.path("result_value").asText())).append(" ").append(escHtml(r.path("unit").asText()))
                .append("</b><br>");
        }
        rt.append("</html>");
        PelaporanKritisLab.Isian isian = PelaporanKritisLab.mintaIsian(rt.toString(), true);
        if (isian == null) return; // batal -- akan ditawarkan lagi saat Ambil Hasil berikutnya
        String petugas = PelaporanKritisLab.namaPetugasLogin(akses.getkode());
        for (JsonNode r : belumLapor) {
            String rid = r.path("result_id").asText();
            if (!isian.tunda && !laporkan(rid, isian)) continue;
            PelaporanKritisLab.simpan(noorderTerakhir, "", r.path("code_simrs").asText(), rid, r.path("test_name").asText(),
                r.path("result_value").asText(), r.path("unit").asText(), r.path("flag").asText(),
                r.path("result_time").asText(), isian, petugas);
        }
    }

    /**
     * POST /result/{result_id}/report -- lengkapi pelaporan nilai kritis di
     * GeuLIS (jalur "lapor menyusul", lihat docs/BRIDGING_SIMRS.md).
     * 409 (sudah pernah dilaporkan) dianggap berhasil -- tujuannya tercapai,
     * jangan bikin petugas mengulang terus.
     */
    public boolean laporkan(String resultId, PelaporanKritisLab.Isian isian) {
        String simrsUserId = akses.getkode();
        if (simrsUserId == null || simrsUserId.trim().equals("")) {
            JOptionPane.showMessageDialog(null, "Tidak terdeteksi user yang sedang login. Silahkan login ulang.");
            return false;
        }
        try {
            String body = "{\"simrs_user_id\":\"" + esc(simrsUserId) + "\",\"reported_to\":\"" + esc(isian.dilaporkanKe)
                + "\",\"reported_via\":\"" + esc(isian.via) + "\",\"readback\":" + isian.readback
                + ",\"note\":\"" + esc(susunCatatanLapor(isian)) + "\"" + bagianReportedAt(isian) + "}";
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("x-api-key", ApiKey);
            new RestTemplate().exchange(uriResult(resultId, "/report"), HttpMethod.POST, new HttpEntity(body, h), String.class);
            return true;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) return true;
            String pesanErr;
            try {
                String p = mapper.readTree(e.getResponseBodyAsString()).path("error").asText();
                pesanErr = p.equals("") ? e.getMessage() : p;
            } catch (Exception parseErr) {
                pesanErr = e.getMessage();
            }
            JOptionPane.showMessageDialog(null, "Gagal melaporkan ke GeuLIS (hasil #" + resultId + "): " + pesanErr
                + (e.getStatusCode() == HttpStatus.FORBIDDEN ? "\nMinta admin LIS memetakan user Anda di menu Mapping SIMRS." : "") + petunjukWaktu(pesanErr));
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal konek ke GeuLIS saat melaporkan hasil #" + resultId + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Potongan JSON ,"reported_at":"yyyy-MM-dd HH:mm:ss" -- waktu melapor SEBENARNYA yang diisi petugas
     * (GeuLIS >= c2aa2de; server lama mengabaikan field ini). "" kalau waktu tidak diisi.
     */
    private String bagianReportedAt(PelaporanKritisLab.Isian isian) {
        if (isian.waktuLapor == null || isian.waktuLapor.trim().equals("")) return "";
        return ",\"reported_at\":\"" + esc(isian.waktuLapor.trim()) + "\"";
    }

    /** Petunjuk tambahan kalau GeuLIS menolak reported_at (400). */
    private String petunjukWaktu(String pesanErr) {
        return pesanErr != null && pesanErr.contains("reported_at")
            ? "\nPerbaiki \"Waktu melapor\" di form (tidak boleh di masa depan, dan tidak boleh lebih awal dari waktu hasil tersedia)." : "";
    }

    /** Catatan pelaporan untuk GeuLIS (kolom note maks. 500 karakter di sana). */
    private String susunCatatanLapor(PelaporanKritisLab.Isian isian) {
        StringBuilder catatan = new StringBuilder();
        if (!isian.jabatanPenerima.equals("")) catatan.append("Jabatan penerima: ").append(isian.jabatanPenerima).append(". ");
        if (!isian.kronologi.equals("")) catatan.append("Kronologi: ").append(isian.kronologi).append(". ");
        if (!isian.instruksi.equals("")) catatan.append("Instruksi: ").append(isian.instruksi).append(". ");
        if (!isian.kondisi.equals("")) catatan.append("Kondisi pasien: ").append(isian.kondisi).append(". ");
        if (!isian.catatan.equals("")) catatan.append(isian.catatan);
        String s = catatan.toString().trim();
        return s.length() > 500 ? s.substring(0, 500) : s;
    }

    /**
     * POST /result/{result_id}/report/correct -- koreksi catatan pelaporan yang
     * SUDAH tercatat di GeuLIS (alasan wajib; nilai lama disimpan GeuLIS di
     * riwayatnya). Butuh hak results.correct pada akun GeuLIS yang terpetakan.
     * 409 = di GeuLIS ternyata belum pernah dilaporkan -> jatuh ke /report biasa.
     * Pesan galat ditampilkan di sini; pemanggil cukup membaca hasilnya.
     */
    public boolean koreksiLaporan(String resultId, PelaporanKritisLab.Isian isian, String alasan, boolean kirimWaktu) {
        String simrsUserId = akses.getkode();
        if (simrsUserId == null || simrsUserId.trim().equals("")) {
            JOptionPane.showMessageDialog(null, "Tidak terdeteksi user yang sedang login. Silahkan login ulang.");
            return false;
        }
        String alasanAman = alasan == null ? "" : alasan.trim();
        if (alasanAman.length() > 255) alasanAman = alasanAman.substring(0, 255);
        try {
            String body = "{\"simrs_user_id\":\"" + esc(simrsUserId) + "\",\"reported_to\":\"" + esc(isian.dilaporkanKe)
                + "\",\"reported_via\":\"" + esc(isian.via) + "\",\"readback\":" + isian.readback
                + ",\"note\":\"" + esc(susunCatatanLapor(isian)) + "\",\"reason\":\"" + esc(alasanAman) + "\""
                + (kirimWaktu ? bagianReportedAt(isian) : "") + "}";
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("x-api-key", ApiKey);
            new RestTemplate().exchange(uriResult(resultId, "/report/correct"), HttpMethod.POST, new HttpEntity(body, h), String.class);
            return true;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) return laporkan(resultId, isian);
            String pesanErr;
            try {
                String p = mapper.readTree(e.getResponseBodyAsString()).path("error").asText();
                pesanErr = p.equals("") ? e.getMessage() : p;
            } catch (Exception parseErr) {
                pesanErr = e.getMessage();
            }
            JOptionPane.showMessageDialog(null, "Koreksi belum terkirim ke GeuLIS (hasil #" + resultId + "): " + pesanErr
                + (e.getStatusCode() == HttpStatus.FORBIDDEN
                    ? "\nMinta admin LIS memetakan user Anda di menu Mapping SIMRS dan memberi hak \"Perbaiki/Hapus Hasil\"."
                    : e.getStatusCode() == HttpStatus.NOT_FOUND ? "\nGeuLIS di server ini mungkin belum versi terbaru (belum ada /report/correct); update GeuLIS dulu." : "") + petunjukWaktu(pesanErr));
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal konek ke GeuLIS saat mengirim koreksi hasil #" + resultId + ": " + e.getMessage());
            return false;
        }
    }

    /** POST /result/{result_id}/match -- lihat spesifikasi orphan_candidates di docs/BRIDGING_SIMRS.md. */
    private boolean tautkanHasilYatim(long resultId, String noorder) {
        String simrsUserId = akses.getkode();
        if (simrsUserId == null || simrsUserId.trim().equals("")) {
            JOptionPane.showMessageDialog(null, "Tidak terdeteksi user yang sedang login. Silahkan login ulang.");
            return false;
        }
        try {
            String body = "{\"simrs_order_id\":\"" + esc(noorder) + "\",\"simrs_user_id\":\"" + esc(simrsUserId) + "\"}";
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("x-api-key", ApiKey);
            HttpEntity req = new HttpEntity(body, h);
            new RestTemplate().exchange(uriResult(String.valueOf(resultId), "/match"), HttpMethod.POST, req, String.class);
            return true;
        } catch (HttpClientErrorException e) {
            String pesanErr;
            try {
                JsonNode err = mapper.readTree(e.getResponseBodyAsString());
                String p = err.path("error").asText();
                pesanErr = p.equals("") ? e.getMessage() : p;
            } catch (Exception parseErr) {
                pesanErr = e.getMessage();
            }
            System.out.println("Gagal menautkan hasil yatim #" + resultId + " ke " + noorder + ": " + pesanErr);
            return false;
        } catch (Exception e) {
            System.out.println("Gagal konek ke GeuLIS saat menautkan hasil yatim #" + resultId + ": " + e);
            return false;
        }
    }

    /**
     * Verifikasi semua hasil "preliminary" dari pengambilan terakhir (lihat
     * ambil()) langsung dari Khanza -- petugas tidak perlu buka GeuLIS.
     *
     * Untuk hasil kritis/abnormal/delta mencurigakan yang belum pernah
     * dilaporkan (needs_report_before_verify), form pelaporan (PMK 43/2013)
     * ditanyakan SEKALI di depan dan dipakai untuk semua hasil sejenis dalam
     * batch ini -- bukan diloncati hanya karena jalurnya lebih cepat.
     *
     * Setelah semua terverifikasi, otomatis ambil ulang supaya hasilnya
     * langsung tercatat ke temporary_permintaan_lab Khanza.
     *
     * @return true kalau ambil ulang sesudah verifikasi menemukan hasil yang
     *         layak ditampilkan (lihat ambil()) -- dipakai ambil() sendiri
     *         saat menawarkan "Verifikasi sekarang?" langsung dari dialog
     *         menunggu-verifikasi, supaya form input otomatis terbuka tanpa
     *         petugas perlu klik "Ambil Hasil" lagi secara manual.
     */
    public boolean verifikasiSemua() {
        if (hasilTerakhir == null || !hasilTerakhir.isArray() || hasilTerakhir.size() == 0) {
            JOptionPane.showMessageDialog(null, "Belum ada hasil yang diambil. Klik \"Ambil Hasil dari GeuLIS\" dulu.");
            return false;
        }

        // akses.getnamauser() TIDAK dipakai -- field itu tidak pernah diisi
        // di jalur login manapun (setnamauser() tidak pernah dipanggil di
        // seluruh kode), jadi selalu kosong untuk akun apa pun. akses.kode
        // yang benar-benar diisi saat login (lihat akses.java, cabang
        // login user biasa maupun "Admin Utama").
        String simrsUserId = akses.getkode();
        if (simrsUserId == null || simrsUserId.trim().equals("")) {
            JOptionPane.showMessageDialog(null, "Tidak terdeteksi user yang sedang login. Silahkan login ulang.");
            return false;
        }

        List<JsonNode> daftarVerif = new ArrayList<JsonNode>();
        boolean adaPerluLapor = false;
        for (JsonNode r : hasilTerakhir) {
            JsonNode ridNode = r.path("result_id");
            if (ridNode.isMissingNode() || ridNode.isNull()) continue; // belum ada hasil sama sekali
            if (!"preliminary".equals(r.path("status").asText())) continue; // sudah completed, atau belum ada hasil
            daftarVerif.add(r);
            if (r.path("needs_report_before_verify").asBoolean(false)) adaPerluLapor = true;
        }
        if (daftarVerif.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Tidak ada hasil berstatus menunggu verifikasi (preliminary) saat ini.");
            return false;
        }

        String reportedTo = "", reportedVia = "", note = "", jabatanPenerima = "", kronologi = "", instruksi = "", kondisi = "";
        boolean readback = false;
        PelaporanKritisLab.Isian isianLapor = null;
        if (adaPerluLapor) {
            // Ringkasan hasil yang sedang dilaporkan di atas form, supaya
            // petugas tidak perlu menengok layar lain untuk tahu nilai apa
            // yang memicu dialog ini. Satu form berlaku untuk SEMUA hasil
            // needs_report_before_verify dalam batch, jadi semuanya didaftar
            // (bukan satu hasil saja).
            StringBuilder ringkasanLapor = new StringBuilder("<html>Ada hasil kritis/abnormal/delta mencurigakan yang belum pernah dilaporkan.<br><b>Hasil yang dilaporkan:</b><br>");
            for (JsonNode r : daftarVerif) {
                if (!r.path("needs_report_before_verify").asBoolean(false)) continue;
                String flagLapor = r.path("flag").asText();
                String labelFlag = flagLapor.equals("critical") ? "KRITIS"
                    : flagLapor.equals("abnormal") ? "ABNORMAL"
                    : "PERLU DILAPORKAN" + (flagLapor.equals("") ? "" : " (" + escHtml(flagLapor) + ")");
                ringkasanLapor.append("&nbsp;&nbsp;&bull; ").append(escHtml(r.path("test_name").asText())).append(": <b>")
                    .append(escHtml(r.path("result_value").asText())).append(" ").append(escHtml(r.path("unit").asText()))
                    .append("</b> &mdash; <font color='#cc0000'><b>").append(labelFlag).append("</b></font><br>");
            }
            ringkasanLapor.append("</html>");
            isianLapor = PelaporanKritisLab.mintaIsian(ringkasanLapor.toString(), true);
            if (isianLapor == null) return false;
            reportedTo = isianLapor.dilaporkanKe;
            reportedVia = isianLapor.via;
            readback = isianLapor.readback;
            note = isianLapor.catatan;
            jabatanPenerima = isianLapor.jabatanPenerima;
            kronologi = isianLapor.kronologi;
            instruksi = isianLapor.instruksi;
            kondisi = isianLapor.kondisi;
            // "Lapor Nanti": verifikasi dikirim TANPA reported_to (GeuLIS tidak
            // lagi menahan verifikasi demi pelaporan kritis). Pelaporannya
            // menyusul lewat POST /result/{id}/report saat dilengkapi di
            // Khanza (PelaporanKritisLab.lengkapi).
        }

        // GeuLIS cuma punya satu kolom catatan bebas -- jabatan penerima &
        // upaya gagal digabung ke sana supaya tidak hilang di sisi LIS.
        // Salinan terstruktur lengkapnya disimpan di Khanza (PelaporanKritisLab).
        StringBuilder noteGeulis = new StringBuilder();
        if (!jabatanPenerima.equals("")) noteGeulis.append("Jabatan penerima: ").append(jabatanPenerima).append(". ");
        if (!kronologi.equals("")) noteGeulis.append("Kronologi: ").append(kronologi).append(". ");
        if (!instruksi.equals("")) noteGeulis.append("Instruksi: ").append(instruksi).append(". ");
        if (!kondisi.equals("")) noteGeulis.append("Kondisi pasien: ").append(kondisi).append(". ");
        if (!note.equals("")) noteGeulis.append(note);
        String petugasPelapor = PelaporanKritisLab.namaPetugasLogin(simrsUserId);

        int berhasil = 0, gagal = 0;
        StringBuilder ringkasan = new StringBuilder();
        for (JsonNode r : daftarVerif) {
            String resultId = r.path("result_id").asText();
            boolean perluLaporIni = r.path("needs_report_before_verify").asBoolean(false);
            String namaTesRaw = r.path("test_name").asText();
            String namaTes = namaTesRaw.equals("") ? resultId : namaTesRaw;
            try {
                StringBuilder body = new StringBuilder("{");
                body.append("\"simrs_user_id\":\"").append(esc(simrsUserId)).append("\"");
                if (perluLaporIni && isianLapor != null && !isianLapor.tunda) {
                    body.append(",\"reported_to\":\"").append(esc(reportedTo)).append("\"");
                    body.append(",\"reported_via\":\"").append(esc(reportedVia)).append("\"");
                    body.append(",\"readback\":").append(readback);
                    body.append(",\"note\":\"").append(esc(noteGeulis.toString().trim())).append("\"");
                }
                body.append("}");

                HttpHeaders headersVerif = new HttpHeaders();
                headersVerif.setContentType(MediaType.APPLICATION_JSON);
                headersVerif.add("x-api-key", ApiKey);
                HttpEntity reqVerif = new HttpEntity(body.toString(), headersVerif);
                new RestTemplate().exchange(uriResult(resultId, "/verify"), HttpMethod.POST, reqVerif, String.class);
                berhasil++;
                ringkasan.append("- OK: ").append(namaTes).append("\n");
                if (perluLaporIni && isianLapor != null) {
                    PelaporanKritisLab.simpan(noorderTerakhir, "", r.path("code_simrs").asText(), resultId, namaTesRaw,
                        r.path("result_value").asText(), r.path("unit").asText(), r.path("flag").asText(),
                        r.path("result_time").asText(), isianLapor, petugasPelapor);
                }
            } catch (HttpClientErrorException e) {
                gagal++;
                String pesanErr;
                try {
                    JsonNode err = mapper.readTree(e.getResponseBodyAsString());
                    String pesanErrRaw = err.path("error").asText();
                    pesanErr = pesanErrRaw.equals("") ? e.getMessage() : pesanErrRaw;
                } catch (Exception parseErr) {
                    pesanErr = e.getMessage();
                }
                // 400 requires_report padahal petugas memilih "Lapor Nanti": server GeuLIS
                // masih versi sebelum gerbang pelaporan dilepas (commit 3b9fce5) --
                // jelaskan penyebab sebenarnya, jangan cuma "gagal".
                if (e.getStatusCode() == HttpStatus.BAD_REQUEST && isianLapor != null && isianLapor.tunda
                        && e.getResponseBodyAsString() != null && e.getResponseBodyAsString().contains("requires_report")) {
                    JOptionPane.showMessageDialog(null,
                        "Server GeuLIS ini masih versi lama: hasil kritis belum bisa diverifikasi tanpa pelaporan.\n\n"
                        + "Pilihan: (1) update GeuLIS ke versi terbaru supaya \"Lapor Nanti\" berfungsi, atau\n"
                        + "(2) ulangi verifikasi dan isi pelaporan sekarang.\n\n"
                        + "Hasil BELUM terverifikasi, jadi belum masuk ke Khanza.");
                    return false;
                }
                ringkasan.append("- GAGAL: ").append(namaTes).append(" -- ").append(pesanErr).append("\n");
                if (e.getStatusCode() == HttpStatus.FORBIDDEN) {
                    JOptionPane.showMessageDialog(null,
                        "User \"" + simrsUserId + "\" belum dipetakan ke akun GeuLIS.\n"
                        + "Minta admin LIS memetakan lewat menu Mapping SIMRS → Pemetaan User SIMRS ↔ GeuLIS.\n\n"
                        + ringkasan);
                    return false;
                }
                System.out.println("Notif verifikasi : " + e);
            } catch (Exception e) {
                gagal++;
                ringkasan.append("- GAGAL: ").append(namaTes).append(" -- ").append(e.getMessage()).append("\n");
                System.out.println("Notifikasi verifikasi : " + e);
            }
        }

        JOptionPane.showMessageDialog(null, "Verifikasi selesai: " + berhasil + " berhasil, " + gagal + " gagal.\n\n" + ringkasan);

        if (berhasil > 0 && !noorderTerakhir.equals("")) {
            return ambil(noorderTerakhir); // tarik ulang supaya hasil yang baru diverifikasi langsung tercatat ke Khanza, teruskan hasilnya ke caller
        }
        return false;
    }

    /**
     * Cek berkala ke GeuLIS apakah ada nilai kritis baru pada daftar order
     * yang diberikan (jalur cadangan untuk §6b -- lihat komentar di
     * resultIdSudahDialarm). Dipanggil dari timer alarm Khanza, BUKAN dari
     * tombol; tidak menampilkan dialog sendiri supaya aman dipanggil dari
     * background thread -- caller yang memutuskan cara memberitahu petugas
     * (mis. bunyikan alarm.mp3 + popup) berdasarkan teks yang dikembalikan.
     *
     * @return teks gabungan nilai kritis yang BARU ditemukan (belum pernah
     *         dialarm sebelumnya di sesi ini), atau "" kalau tidak ada.
     *         Order yang belum pernah dikirim ke GeuLIS / gagal dihubungi
     *         dilewati diam-diam -- ini memang cuma jalur cadangan.
     */
    public String cekKritisBaru(List<String> daftarNoorder) {
        StringBuilder pesan = new StringBuilder();
        if (daftarNoorder == null || URL == null || URL.trim().equals("")) return "";
        for (String noorder : daftarNoorder) {
            if (noorder == null || noorder.trim().equals("")) continue;
            // Order yang belum pernah terkonfirmasi ada di GeuLIS (belum
            // pernah berhasil dikirim/diambil di sesi ini) dilewati tanpa
            // panggilan HTTP sama sekali -- tidak ada gunanya menanyakan
            // status order yang memang tidak akan pernah ditemukan.
            if (!noorderTerkonfirmasiDiGeulis.contains(noorder)) continue;
            try {
                HttpHeaders headersCek = new HttpHeaders();
                headersCek.add("x-api-key", ApiKey);
                HttpEntity reqCek = new HttpEntity(headersCek);
                String bodyCek = new RestTemplate().exchange(uriResult(noorder, null), HttpMethod.GET, reqCek, String.class).getBody();
                JsonNode rootCek = mapper.readTree(bodyCek);
                String namaPasien = rootCek.path("patient").path("name").asText();
                JsonNode hasilCek = rootCek.path("results");
                if (!hasilCek.isArray()) continue;
                for (JsonNode r : hasilCek) {
                    if (!"critical".equals(r.path("flag").asText())) continue;
                    JsonNode ridNode = r.path("result_id");
                    if (ridNode.isMissingNode() || ridNode.isNull()) continue;
                    String resultId = ridNode.asText();
                    if (resultIdSudahDialarm.contains(resultId)) continue;
                    resultIdSudahDialarm.add(resultId);
                    pesan.append("KRITIS -- ").append(namaPasien).append(" (").append(noorder).append("): ")
                         .append(r.path("test_name").asText()).append(" = ")
                         .append(r.path("result_value").asText()).append(" ")
                         .append(r.path("unit").asText()).append("\n");
                }
            } catch (Exception e) {
                // Best-effort: order ini mungkin belum pernah dikirim ke
                // GeuLIS, atau server sedang tidak bisa dihubungi. Lewati
                // diam-diam, jangan ganggu siklus alarm lokal yang lain.
            }
        }
        return pesan.toString();
    }
}
