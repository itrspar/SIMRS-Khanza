/*
 * Kirim ulang Task ID antrean Mobile JKN secara manual.
 *
 * Logika koreksi waktu mengikuti service KhanzaHMSServiceMobileJKN
 * (mode 1/2/3, jitter deterministik, guard urutan taskid, floor jam_reg,
 * taskid 6 > 5, taskid 7 > 6), TAPI dengan fallback sumber waktu supaya
 * pasien yang datanya di mutasi_berkas tidak lengkap tetap bisa terkirim.
 *
 * Cakupan: taskid 3,4,5,6,7 & 99 (batal). Taskid 1 & 2 (admisi pasien baru)
 * tetap ditangani service.
 *
 * Semua operasi DB di sini hanya SELECT + insert/delete ke
 * referensi_mobilejkn_bpjs_taskid (tabel jejak lokal, bukan perubahan skema).
 */
package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class TaskIdMobileJKN {

    private final sekuel Sequel = new sekuel();
    private final ApiMobileJKN api = new ApiMobileJKN();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final String link;
    private int modeTaskid = 2;

    private static final long MAKS_TUNGGU_MENIT = 60;

    public TaskIdMobileJKN() {
        String l = "";
        try { l = koneksiDB.URLAPIMOBILEJKN(); } catch (Exception e) { System.out.println("TaskIdMobileJKN link: " + e); }
        this.link = l;
        try {
            int m = Integer.parseInt(koneksiDB.MODETASKIDMOBILEJKN().trim());
            if (m >= 1 && m <= 3) { modeTaskid = m; }
        } catch (Exception e) { modeTaskid = 2; }
    }

    public int getMode() { return modeTaskid; }

    /**
     * Proses satu no_rawat. Mengembalikan teks log per taskid.
     */
    public String kirimUlang(String noRawat) {
        StringBuilder log = new StringBuilder();
        if (isEmpty(noRawat)) { return "  [SKIP] no_rawat kosong\n"; }

        String nobooking = Sequel.cariIsi(
            "select nobooking from referensi_mobilejkn_bpjs where no_rawat=? order by validasi desc limit 1", noRawat);
        if (isEmpty(nobooking)) {
            return "  [SKIP] " + noRawat + " : tidak ada nobooking di referensi_mobilejkn_bpjs\n";
        }

        Set<String> ada = taskIdTerkirim(noRawat);

        // ---------- taskid 99 (batal) ----------
        String batal = Sequel.cariIsi(
            "select date_format(now(),'%Y-%m-%d %H:%i:%s') from reg_periksa where stts='Batal' and no_rawat=?", noRawat);
        if (!isEmpty(batal)) {
            kirim(noRawat, nobooking, "99", batal, ada, log);
            return log.toString();
        }

        String jamReg = Sequel.cariIsi(
            "select concat(tgl_registrasi,' ',jam_reg) from reg_periksa where no_rawat=?", noRawat);

        // ---------- sumber waktu (mutasi_berkas -> fallback) ----------
        String t4 = firstNonEmpty(mb(noRawat, "diterima"), pemeriksaanRalanAwal(noRawat));
        String t3 = firstNonEmpty(mb(noRawat, "dikirim"), addSec(t4, -420), addSec(pemeriksaanRalanAwal(noRawat), -600), jamReg);
        String t5 = firstNonEmpty(mb(noRawat, "kembali"), pemeriksaanRalanAkhir(noRawat), resepPeresepan(noRawat), addSec(t4, 900));
        String t6 = resepPermintaan(noRawat);
        String t7 = resepPenyerahan(noRawat);

        // ---------- koreksi taskid 3 mengikuti mode ----------
        if (!isEmpty(t3) && !isEmpty(t4) && modeTaskid != 1) {
            long gap = (parse(t4) - parse(t3)) / 60000L;
            if (gap > MAKS_TUNGGU_MENIT) {
                long tunggu = Math.round(45 + 900.0 / gap);          // 45-60 mnt, kontinu
                t3 = fmt(parse(t4) - tunggu * 60000L + jitter(noRawat, "3", 0, 59) * 1000L);
            }
        }
        if (!isEmpty(t3) && !isEmpty(jamReg) && parse(t3) < parse(jamReg)) { t3 = jamReg; }

        // ---------- jaga urutan naik ----------
        if (!isEmpty(t3) && !isEmpty(t4) && parse(t4) <= parse(t3)) {
            t4 = fmt(parse(t3) + jitter(noRawat, "4n", 45, 105) * 1000L);
        }
        if (!isEmpty(t4) && !isEmpty(t5) && parse(t5) <= parse(t4)) {
            t5 = fmt(parse(t4) + jitter(noRawat, "5n", 45, 105) * 1000L);
        }
        if (!isEmpty(t6) && !isEmpty(t5) && parse(t6) <= parse(t5)) {
            t6 = fmt(parse(t5) + jitter(noRawat, "6n", 45, 105) * 1000L);
        }
        String ref6 = !isEmpty(t6) ? t6 : t5;
        if (!isEmpty(t7) && !isEmpty(ref6) && parse(t7) <= parse(ref6)) {
            t7 = fmt(parse(ref6) + jitter(noRawat, "7n", 45, 105) * 1000L);
        }

        // ---------- kirim berurutan, hormati gate taskid n butuh n-1 ----------
        if (!ada.contains("3")) { kirim(noRawat, nobooking, "3", t3, ada, log); }
        if (ada.contains("3") && !ada.contains("4")) { kirim(noRawat, nobooking, "4", t4, ada, log); }
        if (ada.contains("4") && !ada.contains("5")) { kirim(noRawat, nobooking, "5", t5, ada, log); }
        if (ada.contains("5") && !ada.contains("6") && !isEmpty(t6)) { kirim(noRawat, nobooking, "6", t6, ada, log); }
        if (ada.contains("6") && !ada.contains("7") && !isEmpty(t7)) { kirim(noRawat, nobooking, "7", t7, ada, log); }

        if (log.length() == 0) { log.append("  tidak ada taskid yang perlu dikirim\n"); }
        return log.toString();
    }

    // ------------------------------------------------------------------

    private Set<String> taskIdTerkirim(String noRawat) {
        Set<String> s = new HashSet<>();
        try {
            java.sql.Connection kon = koneksiDB.condb();
            java.sql.PreparedStatement p = kon.prepareStatement(
                "select taskid from referensi_mobilejkn_bpjs_taskid where no_rawat=?");
            p.setString(1, noRawat);
            java.sql.ResultSet r = p.executeQuery();
            while (r.next()) { s.add(r.getString(1)); }
            r.close();
            p.close();
        } catch (Exception e) { System.out.println("taskIdTerkirim: " + e); }
        return s;
    }

    /** Insert jejak lokal dulu, kirim WS, rollback bila code bukan 200/208. */
    private void kirim(String noRawat, String nobooking, String taskid, String waktu, Set<String> ada, StringBuilder log) {
        if (ada.contains(taskid)) { return; }
        if (isEmpty(waktu)) {
            log.append("  taskid ").append(taskid).append(" : sumber waktu kosong, dilewati\n");
            return;
        }
        boolean ins = Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3,
                new String[]{ noRawat, taskid, waktu });
        if (!ins) {
            ada.add(taskid);
            log.append("  taskid ").append(taskid).append(" : baris lokal sudah ada, dianggap terkirim\n");
            return;
        }
        try {
            long epoch = df.parse(waktu).getTime();
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
            String utc = String.valueOf(api.GetUTCdatetimeAsString());
            h.add("x-timestamp", utc);
            h.add("x-signature", api.getHmac(utc));
            h.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
            String json = "{"
                + "\"kodebooking\": \"" + nobooking + "\","
                + "\"taskid\": \"" + taskid + "\","
                + "\"waktu\": \"" + epoch + "\""
                + "}";
            String resp = api.getRest().exchange(link + "/antrean/updatewaktu", HttpMethod.POST,
                    new HttpEntity(json, h), String.class).getBody();
            JsonNode meta = mapper.readTree(resp).path("metadata");
            String code = meta.path("code").asText();
            log.append("  taskid ").append(taskid).append(" @ ").append(waktu)
               .append("  ->  ").append(code).append(" ").append(meta.path("message").asText()).append("\n");
            if (code.equals("200") || code.equals("208")) {
                ada.add(taskid);
            } else {
                Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='" + taskid + "' and no_rawat='" + noRawat + "'");
            }
        } catch (Exception e) {
            Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='" + taskid + "' and no_rawat='" + noRawat + "'");
            log.append("  taskid ").append(taskid).append(" : ERROR ").append(e.getMessage()).append("\n");
        }
    }

    // ---------- sumber waktu ----------

    private String mb(String noRawat, String kolom) {
        return Sequel.cariIsi("select " + kolom + " from mutasi_berkas where no_rawat=? and "
                + kolom + "<>'0000-00-00 00:00:00'", noRawat);
    }

    private String pemeriksaanRalanAwal(String noRawat) {
        return Sequel.cariIsi("select concat(tgl_perawatan,' ',jam_rawat) from pemeriksaan_ralan where no_rawat=? "
                + "and tgl_perawatan<>'0000-00-00' order by tgl_perawatan, jam_rawat limit 1", noRawat);
    }

    private String pemeriksaanRalanAkhir(String noRawat) {
        return Sequel.cariIsi("select concat(tgl_perawatan,' ',jam_rawat) from pemeriksaan_ralan where no_rawat=? "
                + "and tgl_perawatan<>'0000-00-00' order by tgl_perawatan desc, jam_rawat desc limit 1", noRawat);
    }

    private String resepPeresepan(String noRawat) {
        return Sequel.cariIsi("select concat(tgl_peresepan,' ',jam_peresepan) from resep_obat where status='ralan' "
                + "and no_rawat=? and tgl_peresepan<>'0000-00-00' order by tgl_peresepan, jam_peresepan limit 1", noRawat);
    }

    private String resepPermintaan(String noRawat) {
        return Sequel.cariIsi("select concat(tgl_perawatan,' ',jam) from resep_obat where status='ralan' "
                + "and tgl_perawatan<>'0000-00-00' and no_rawat=? order by tgl_perawatan, jam limit 1", noRawat);
    }

    private String resepPenyerahan(String noRawat) {
        return Sequel.cariIsi("select concat(tgl_penyerahan,' ',jam_penyerahan) from resep_obat where status='ralan' "
                + "and no_rawat=? and concat(tgl_penyerahan,' ',jam_penyerahan)<>'0000-00-00 00:00:00' "
                + "order by tgl_penyerahan desc, jam_penyerahan desc limit 1", noRawat);
    }

    // ---------- util waktu ----------

    private long jitter(String noRawat, String taskid, int min, int maks) {
        int rentang = maks - min + 1;
        if (rentang <= 0) { return min; }
        int h = Math.abs((noRawat + "#" + taskid).hashCode());
        return min + (h % rentang);
    }

    private long parse(String s) {
        try { return df.parse(s).getTime(); } catch (Exception e) { return 0L; }
    }

    private String fmt(long millis) {
        return df.format(new Date(millis));
    }

    private String addSec(String s, int detik) {
        if (isEmpty(s)) { return ""; }
        return fmt(parse(s) + detik * 1000L);
    }

    private String firstNonEmpty(String... xs) {
        for (String x : xs) {
            if (!isEmpty(x)) { return x; }
        }
        return "";
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty() || s.startsWith("0000-00-00") || s.equalsIgnoreCase("null");
    }
}
