package bridging.klaim;

import java.util.ArrayList;
import java.util.List;

/**
 * [juli] Daftar kode diagnosa/prosedur satu grouper (iDRG atau INACBG) + aturan penyusunan string E-Klaim.
 *
 * <ul>
 *   <li>Diagnosa: kode utama di depan, lainnya dipisah '#' (getICD10/diagnosaINA lama).</li>
 *   <li>Prosedur iDRG: {@code kode} atau {@code kode+n} bila multiplicity &gt; 1, dipisah '#' (getICD9 lama).</li>
 *   <li>Prosedur INACBG: kode dipisah '#', kosong = '#' (prosedurINA lama).</li>
 * </ul>
 * Aturan master iDRG (icd_idrg ICD_10_2010_IM): VALIDCODE=0 tidak boleh dipakai; ACCPDX=N tidak boleh jadi
 * diagnosa utama (sama dengan pemeriksaan form lama saat menambah kode).
 */
public class KlaimKoding {

    public static final String SISTEM_DX_IDRG = "ICD_10_2010_IM";
    public static final String SISTEM_PX_IDRG = "ICD_9CM_2010_IM";
    public static final String SISTEM_DX_INACBG = "ICD_10_2010";
    public static final String SISTEM_PX_INACBG = "ICD_9CM_2010";

    public static final class Kode {
        public String kode = "";
        public String nama = "";
        public boolean utama = false;
        /** multiplicity prosedur iDRG (≥1). */
        public int jumlah = 1;
        /** dari master: "Y"/"N" bisa jadi diagnosa utama; "" bila tidak diketahui. */
        public String accpdx = "";
        /** dari master: "1" valid, "0" tidak berlaku; "" bila tidak diketahui. */
        public String valid = "";
        public String asterisk = "";
        /** sumber/alasan saran (hanya tampilan, tidak disimpan). */
        public String keterangan = "";

        public Kode() {}

        public Kode(String kode, String nama) {
            this.kode = kode == null ? "" : kode.trim();
            this.nama = nama == null ? "" : nama.trim();
        }
    }

    public final boolean diagnosa;
    public final boolean idrg;
    public final List<Kode> daftar = new ArrayList<Kode>();

    public KlaimKoding(boolean diagnosa, boolean idrg) {
        this.diagnosa = diagnosa;
        this.idrg = idrg;
    }

    public String sistem() {
        return diagnosa ? (idrg ? SISTEM_DX_IDRG : SISTEM_DX_INACBG) : (idrg ? SISTEM_PX_IDRG : SISTEM_PX_INACBG);
    }

    public boolean ada(String kode) {
        for (Kode k : daftar) if (k.kode.equalsIgnoreCase(kode.trim())) return true;
        return false;
    }

    public Kode utama() {
        for (Kode k : daftar) if (k.utama) return k;
        return null;
    }

    /**
     * Tambah kode. Diagnosa pertama otomatis menjadi utama.
     * @return null bila berhasil, atau alasan penolakan
     */
    public String tambah(Kode k) {
        if (k == null || k.kode.isEmpty()) return "Kode kosong.";
        if (ada(k.kode)) return "Kode " + k.kode + " sudah ada di daftar.";
        if (idrg && "0".equals(k.valid)) return "Kode " + k.kode + " tidak berlaku (IM tidak berlaku) untuk grouping iDRG.";
        if (diagnosa && daftar.isEmpty()) {
            if (idrg && "N".equalsIgnoreCase(k.accpdx)) {
                return "Kode " + k.kode + " tidak dapat dijadikan diagnosa utama iDRG. Tambahkan diagnosa utama lebih dahulu.";
            }
            k.utama = true;
        }
        if (!diagnosa) k.utama = false;
        if (k.jumlah < 1) k.jumlah = 1;
        daftar.add(k);
        return null;
    }

    /** @return null bila berhasil, atau alasan penolakan. */
    public String jadikanUtama(int i) {
        if (!diagnosa || i < 0 || i >= daftar.size()) return null;
        Kode k = daftar.get(i);
        if (idrg && "N".equalsIgnoreCase(k.accpdx)) return "Kode " + k.kode + " tidak dapat dijadikan diagnosa utama iDRG.";
        for (Kode x : daftar) x.utama = false;
        k.utama = true;
        return null;
    }

    public void hapus(int i) {
        if (i < 0 || i >= daftar.size()) return;
        boolean utama = daftar.remove(i).utama;
        if (utama && diagnosa) {
            for (Kode k : daftar) {
                if (!idrg || !"N".equalsIgnoreCase(k.accpdx)) {
                    k.utama = true;
                    break;
                }
            }
        }
    }

    public void geser(int i, int arah) {
        int j = i + arah;
        if (i < 0 || j < 0 || i >= daftar.size() || j >= daftar.size()) return;
        Kode a = daftar.get(i);
        daftar.set(i, daftar.get(j));
        daftar.set(j, a);
    }

    /** String untuk *_diagnosa_set / *_procedure_set. */
    public String teks() {
        StringBuilder sb = new StringBuilder();
        if (diagnosa) {
            Kode u = utama();
            if (u != null) sb.append(u.kode);
            for (Kode k : daftar) {
                if (k == u) continue;
                if (sb.length() > 0) sb.append('#');
                sb.append(k.kode);
            }
        } else {
            for (Kode k : daftar) {
                if (sb.length() > 0) sb.append('#');
                sb.append(k.kode);
                if (idrg && k.jumlah > 1) sb.append('+').append(k.jumlah);
            }
        }
        return sb.toString();
    }

    /** Pemeriksaan sebelum grouping; kosong = siap. */
    public List<String> periksa() {
        List<String> g = new ArrayList<String>();
        if (diagnosa) {
            if (daftar.isEmpty()) g.add("Belum ada diagnosa.");
            else if (utama() == null) g.add("Belum ada diagnosa utama.");
            else if (idrg && "N".equalsIgnoreCase(utama().accpdx)) g.add("Diagnosa utama " + utama().kode + " tidak boleh menjadi diagnosa utama iDRG.");
        }
        if (idrg) for (Kode k : daftar) if ("0".equals(k.valid)) g.add("Kode " + k.kode + " tidak berlaku (IM).");
        return g;
    }

    /** Ada kode TB (A15–A19) — untuk pengingat SITB. */
    public boolean adaTB() {
        if (!diagnosa) return false;
        for (Kode k : daftar) if (k.kode.matches("(?i)^A1[5-9].*")) return true;
        return false;
    }
}
