package bridging;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pembaca daftar referensi RESMI SATUSEHAT yang dibundel update Khanza:
 *   ./cache/loinc.iyem   -> { "loinc":  [ {"Code","System","Display"}, ... ] }
 *   ./cache/snomed.iyem  -> { "snomed": [ {"Code","System","Display"}, ... ] }
 *   ./cache/kptl.iyem    -> { "kptl":   [ ... ] }
 *
 * Kode yang TIDAK ada di file ini akan ditolak SATUSEHAT
 * (400 "Code not found ... KPTLCodes,LOINCLab" rule 10060 untuk LOINC;
 *  rule 10070 untuk SNOMED Specimen.type).
 *
 * Berbeda dari SatuSehatReferensiLOINC/Snomed bawaan upstream yang mem-parse
 * ulang seluruh file tiap kali cari: di sini
 *   - LOINC (kecil, ~12 MB) di-parse SEKALI lewat streaming lalu di-cache statis.
 *   - SNOMED (besar, ~80 MB) TIDAK di-cache; validasi 1 kode lewat scan streaming
 *     dengan early-exit (hemat memori).
 */
public final class ReferensiIyem {

    private static final JsonFactory JF = new JsonFactory();

    // ---- cache statis per-file (dipakai untuk LOINC) --------------------
    private static final Map<String, ReferensiIyem> CACHE = new HashMap<>();

    private final List<String[]> data = new ArrayList<>();     // {code, system, display}
    private final Map<String, String[]> byCode = new HashMap<>();
    private boolean tersedia = false;

    private ReferensiIyem(String path, String rootKey) {
        File f = new File(path);
        if (!f.isFile()) {
            System.out.println("ReferensiIyem: file tidak ada -> " + path);
            return;
        }
        try (JsonParser p = JF.createParser(f)) {
            if (!majuKeArray(p, rootKey)) return;
            while (p.nextToken() != JsonToken.END_ARRAY && p.getCurrentToken() != null) {
                String[] row = bacaObjek(p);
                if (row != null && !row[0].isEmpty()) {
                    data.add(row);
                    byCode.put(row[0].toUpperCase(), row);
                }
            }
            tersedia = true;
            System.out.println("ReferensiIyem: " + rootKey + " termuat " + data.size() + " entri dari " + path);
        } catch (Throwable e) { // termasuk OutOfMemoryError
            System.out.println("ReferensiIyem: gagal muat " + path + " : " + e);
            data.clear();
            byCode.clear();
            tersedia = false;
        }
    }

    /** Referensi LOINC resmi SATUSEHAT (cache/loinc.iyem), di-cache statis. */
    public static synchronized ReferensiIyem loinc() {
        return CACHE.computeIfAbsent("loinc", k -> new ReferensiIyem("./cache/loinc.iyem", "loinc"));
    }

    public boolean tersedia() { return tersedia; }

    private static final java.util.Set<String> STOP = new java.util.HashSet<>(java.util.Arrays.asList(
        "and", "the", "for", "with", "dan", "dengan", "atau", "proyeksi", "posisi", "views"));
    private static final java.util.Set<String> MODALITAS = new java.util.HashSet<>(java.util.Arrays.asList(
        "xr", "us", "ct", "mr", "mri", "mg", "rf", "nm", "pt"));
    /** Display yang jelas BUKAN prosedur radiologi -> jangan jadi kandidat. */
    private static final String[] BUANG = {
        "phys find", "exam finding", "finding location", " tube ", "inventory", "model #",
        "serial #", "device", "narrative", "impression", "study report", "reason for study"};

    /**
     * Cari kandidat. Peringkat:
     *   - Display == {@code kw} persis           -> teratas (mis. kode Kemenkes X0992xx
     *                                               "XR schedel AP dan lateral nonkontras")
     *   - Code/Display memuat frasa {@code kw} utuh
     *   - modalitas cocok (XR/US/CT/...) + jumlah token bermakna yang cocok
     * Entri non-prosedur (physical finding, tube inventory, dll) dibuang.
     * Presisi akhir tetap diserahkan ke pemanggil (scoreMatchRad()).
     */
    public List<String[]> cari(String kw, int limit) {
        List<String[]> hasil = new ArrayList<>();
        if (kw == null || kw.trim().isEmpty() || !tersedia) return hasil;
        String q = kw.trim().toLowerCase();

        java.util.List<String> tk = new ArrayList<>();
        String modal = null;
        for (String t : q.split("[^a-z0-9]+")) {
            if (t.isEmpty()) continue;
            if (modal == null && MODALITAS.contains(t)) { modal = t.equals("mri") ? "mr" : t; continue; }
            if (t.length() >= 3 && !STOP.contains(t)) tk.add(t);
        }

        java.util.List<int[]> skor = new ArrayList<>(); // {index, skor}
        outer:
        for (int i = 0; i < data.size(); i++) {
            String disp = data.get(i)[2].toLowerCase();
            for (String b : BUANG) if (disp.contains(b)) continue outer;
            String hay = data.get(i)[0].toLowerCase() + " " + disp;

            int s;
            if (disp.equals(q))            s = 100000;
            else if (hay.contains(q))      s = 10000;
            else {
                boolean modalOk = modal == null
                        || disp.startsWith(modal + " ") || disp.startsWith(modal + ".")
                        || hay.contains(" " + modal + " ");
                int c = 0;
                for (String t : tk) if (hay.contains(t)) c++;
                if (c == 0) continue;
                s = c * 10 + (modalOk ? 5 : 0);
                if (!modalOk && c < 2) continue; // token nyasar, modalitas beda -> buang
            }
            skor.add(new int[]{i, s});
        }
        skor.sort((a, b) -> b[1] - a[1]);
        for (int[] x : skor) {
            hasil.add(data.get(x[0]));
            if (hasil.size() >= limit) break;
        }
        return hasil;
    }

    /** {@code {code, system, display}} bila kode ADA (aktif) di referensi; {@code null} bila tidak. */
    public String[] lookup(String code) {
        if (code == null || code.trim().isEmpty() || !tersedia) return null;
        return byCode.get(code.trim().toUpperCase());
    }

    // ---- SNOMED: scan streaming 1 kode, tanpa cache -------------------------

    /**
     * Cek 1 kode SNOMED di cache/snomed.iyem lewat scan streaming (early-exit).
     * @return {@code {code, system, display}} bila ketemu; {@code null} bila tidak
     *         ketemu ATAU file tidak ada / gagal baca (bedakan lewat {@link #snomedTersedia()}).
     */
    public static String[] cekSnomed(String code) {
        return cekStreaming("./cache/snomed.iyem", "snomed", code);
    }

    public static boolean snomedTersedia() {
        return new File("./cache/snomed.iyem").isFile();
    }

    private static String[] cekStreaming(String path, String rootKey, String code) {
        if (code == null || code.trim().isEmpty()) return null;
        File f = new File(path);
        if (!f.isFile()) return null;
        String target = code.trim();
        try (JsonParser p = JF.createParser(f)) {
            if (!majuKeArray(p, rootKey)) return null;
            while (p.nextToken() != JsonToken.END_ARRAY && p.getCurrentToken() != null) {
                String[] row = bacaObjek(p);
                if (row != null && target.equalsIgnoreCase(row[0])) return row;
            }
        } catch (Throwable e) {
            System.out.println("ReferensiIyem.cekStreaming " + path + " : " + e);
        }
        return null;
    }

    // ---- util parser -------------------------------------------------------

    /** Posisikan parser tepat setelah START_ARRAY milik field {@code rootKey}. */
    private static boolean majuKeArray(JsonParser p, String rootKey) throws java.io.IOException {
        while (p.nextToken() != null) {
            if (p.getCurrentToken() == JsonToken.FIELD_NAME && rootKey.equals(p.getCurrentName())) {
                return p.nextToken() == JsonToken.START_ARRAY;
            }
        }
        return false;
    }

    /**
     * Baca satu objek {@code {"Code","System","Display"}}. Dipanggil saat token
     * saat ini adalah START_OBJECT atau tepat sebelum objek (nextToken dipanggil
     * di sini). Mengembalikan {@code {code, system, display}} atau {@code null}
     * bila token bukan objek.
     */
    private static String[] bacaObjek(JsonParser p) throws java.io.IOException {
        JsonToken t = p.getCurrentToken();
        if (t != JsonToken.START_OBJECT) {
            t = p.nextToken();
            if (t != JsonToken.START_OBJECT) return null;
        }
        String code = "", sys = "", disp = "";
        while (p.nextToken() != JsonToken.END_OBJECT) {
            String fn = p.getCurrentName();
            p.nextToken();
            if ("Code".equals(fn))         code = nz(p.getValueAsString());
            else if ("System".equals(fn))  sys  = nz(p.getValueAsString());
            else if ("Display".equals(fn)) disp = nz(p.getValueAsString());
        }
        return new String[]{code, sys, disp};
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
