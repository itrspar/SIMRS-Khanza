package bridging;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pembaca <b>cache/alergisatusehat.iyem</b> — katalog alergen ber-kode SNOMED
 * dengan kata kunci Bahasa Indonesia (mis. "roti" -&gt; Gluten, "udang" -&gt;
 * Seafood, "penisilin" -&gt; Penicillin).
 *
 * Dipakai {@link SatuSehatCariAllergy} supaya pencarian "Jenis Alergi" tetap
 * mengembalikan kode SNOMED yang DITERIMA SATUSEHAT — menggantikan kode
 * ATC/WHOCC ({@code https://www.whocc.no/atc_ddd_index/}) yang selalu gagal
 * kirim di resource AllergyIntolerance.
 *
 * Skema file:
 * <pre>{ "alergi": [ { "keyword","category","coding_system","coding_code",
 *                      "coding_display","text" }, ... ] }</pre>
 */
public final class ReferensiAlergiIyem {

    private static final JsonFactory JF = new JsonFactory();
    private static ReferensiAlergiIyem instance;

    /** tiap baris: {code, system, display, keyword, category, text} */
    private final List<String[]> data = new ArrayList<>();
    private boolean tersedia = false;

    private ReferensiAlergiIyem() {
        File f = new File("./cache/alergisatusehat.iyem");
        if (!f.isFile()) {
            System.out.println("ReferensiAlergiIyem: ./cache/alergisatusehat.iyem tidak ada");
            return;
        }
        try (JsonParser p = JF.createParser(f)) {
            while (p.nextToken() != null) {
                if (p.getCurrentToken() == JsonToken.FIELD_NAME && "alergi".equals(p.getCurrentName())) {
                    if (p.nextToken() != JsonToken.START_ARRAY) break;
                    while (p.nextToken() != JsonToken.END_ARRAY && p.getCurrentToken() != null) {
                        if (p.getCurrentToken() != JsonToken.START_OBJECT) continue;
                        String code = "", sys = "", disp = "", kw = "", cat = "", txt = "";
                        while (p.nextToken() != JsonToken.END_OBJECT) {
                            String fn = p.getCurrentName();
                            p.nextToken();
                            String v = p.getValueAsString();
                            if (v == null) v = "";
                            if ("coding_code".equals(fn))         code = v;
                            else if ("coding_system".equals(fn))  sys  = v;
                            else if ("coding_display".equals(fn)) disp = v;
                            else if ("keyword".equals(fn))        kw   = v;
                            else if ("category".equals(fn))       cat  = v;
                            else if ("text".equals(fn))           txt  = v;
                        }
                        if (!code.isEmpty()) data.add(new String[]{code, sys, disp, kw, cat, txt});
                    }
                    break;
                }
            }
            tersedia = true;
            System.out.println("ReferensiAlergiIyem: " + data.size() + " entri termuat");
        } catch (Exception e) {
            System.out.println("ReferensiAlergiIyem gagal: " + e);
        }
    }

    public static synchronized ReferensiAlergiIyem get() {
        if (instance == null) instance = new ReferensiAlergiIyem();
        return instance;
    }

    public boolean tersedia() { return tersedia; }

    /**
     * Kode SNOMED di alergisatusehat.iyem yang TIDAK ada di cache/snomed.iyem
     * (referensi resmi SATUSEHAT) -&gt; pasti ditolak, jadi tidak ditampilkan.
     * Cek ulang bila alergisatusehat.iyem diperbarui:
     *   untuk tiap coding_code, cari di cache/snomed.iyem — yang nihil masuk sini.
     */
    private static final Set<String> DITOLAK = new HashSet<>(java.util.Arrays.asList(
        "256440009", // Food preservative
        "84333007",  // Cockroach
        "105824000", // Mold
        "9104001",   // Bee venom protein
        "256464006", // Nickel
        "116797008", // Grass pollen
        "406460000", // Perfume
        "52416002"   // Chlorhexidine
    ));

    /**
     * Cari alergen yang keyword / display / teks-nya memuat {@code kw}
     * (case-insensitive). {@code kw} kosong = semua. Hasil unik per kode,
     * berupa {@code {code, system, display}}. Kode di {@link #DITOLAK} dilewati.
     */
    public List<String[]> cari(String kw) {
        List<String[]> hasil = new ArrayList<>();
        String q = (kw == null ? "" : kw.trim().toLowerCase());
        Set<String> sudah = new HashSet<>();
        for (String[] r : data) {
            if (DITOLAK.contains(r[0])) continue;
            boolean cocok = q.isEmpty()
                    || r[3].toLowerCase().contains(q)   // keyword
                    || r[2].toLowerCase().contains(q)   // coding_display
                    || r[5].toLowerCase().contains(q);  // text
            if (cocok && sudah.add(r[0])) {
                hasil.add(new String[]{r[0], "http://snomed.info/sct", r[2]});
            }
        }
        return hasil;
    }
}
