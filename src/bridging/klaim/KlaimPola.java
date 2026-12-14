package bridging.klaim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * [juli] Pola koding koder RS, dipelajari dari klaim iDRG final produksi era SJP (Des 2025 – Okt 2026, 3.365 klaim;
 * analisa hanya-baca 14 Des 2026, harness EvalBelajar). Isi hanya agregat: nama master (obat/BHP, lab, radiologi,
 * paket operasi, kata penilaian CPPT) → kode, presisi & jumlah klaim. Tanpa data pasien.
 *
 * <p>Temuan yang mendasari:
 * <ul>
 *   <li>Koder mengkode dari SJP: utama = SJP 84% (+13,5% diganti Z09 kontrol), prosedur SJP dipakai 99,5%; tambahan di
 *       luar SJP ~0,05 prosedur/klaim. Maka pola ini hanya CADANGAN saat SJP sisi tersebut kosong
 *       (uji pada klaim tanpa SJP: prosedur presisi 74%, diagnosa 78% pada ambang 0,8).</li>
 *   <li>KOREKSI: kode SJP yang konsisten dibuang/diganti koder (uji Sep–Okt: presisi 87,5%).</li>
 * </ul>
 * Diagnosa dari obat/BHP/lab untuk kode berisiko (sepsis A40–A41, gagal napas J96, pneumonia J18, syok R57) dan Z09
 * (sudah aturan kontrol) sengaja tidak dimuat — diagnosa harus dari dokumentasi dokter.
 */
public final class KlaimPola {

    private KlaimPola() {}

    /** jenis|fitur|kode (tanpa titik)|presisi|bersama|peluang ; KOREKSI|kode|ganti|dibuang|muncul| */
    private static final String[] DATA = {
        "DX|C:THYROTOXICOSIS|E059|1.00|98|98",
        "DX|B:SELANG SUCTION UK 8|Z370|0.99|88|89",
        "DX|B:OXYTOCIN INJEKSI 10IU/ML|Z370|0.96|101|105",
        "DX|B:UMBILICAL|Z370|0.97|93|96",
        "DX|B:METFORMIN 500 MG TABLET|E119|0.85|163|192",
        "DX|C:PARTUM|Z370|0.99|79|80",
        "DX|C:PATOLOGIS|Z370|1.00|68|68",
        "DX|C:PARTUM PATOLOGIS|Z370|1.00|67|67",
        "DX|C:KALA|Z370|0.97|62|64",
        "DX|B:GLIMEPIRIDE 4MG|E119|0.93|64|69",
        "DX|C:PATOLOGIS|O809|0.90|61|68",
        "DX|L:FESES RUTIN|A099|0.84|81|96",
        "DX|B:GAMMEX 6,5|Z370|0.92|55|60",
        "DX|C:PARTUM PATOLOGIS|O809|0.90|60|67",
        "DX|C:PARTUM|O809|0.86|69|80",
        "DX|C:KALA|O809|0.89|57|64",
        "DX|C:INPARTU KALA|Z370|0.95|38|40",
        "DX|C:INPARTU KALA|O631|0.93|37|40",
        "DX|C:KALA|O631|0.83|53|64",
        "DX|O:SECTIO CAESAREA|Z370|1.00|26|26",
        "DX|C:RESPIRATORY|A418|0.94|30|32",
        "DX|C:RESPIRATORY FAILURE|A418|0.94|30|32",
        "DX|C:NEUROPATI|G629|0.85|41|48",
        "DX|C:ISK DYSPEPSIA|N390|1.00|23|23",
        "DX|C:INPARTU KALA|O809|0.88|35|40",
        "DX|C:GRAVE|E050|0.93|28|30",
        "DX|B:GLIMEPIRIDE 3MG|E119|0.86|32|37",
        "DX|C:INPARTU|Z370|0.81|39|48",
        "DX|B:HOLIZINC SIRUP 20MG/5ML|A099|0.84|31|37",
        "DX|B:GLIMEPIRIDE TAB 1MG|E119|0.87|27|31",
        "DX|C:FAILURE|A418|0.83|30|36",
        "DX|B:METILERGOMETRI INJEKSI 0,2MG/ML|Z370|0.86|24|28",
        "DX|C:GASTROPATY|K318|0.83|25|30",
        "DX|C:WARNING SIGN|A90|0.85|22|26",
        "DX|C:SIGN|A90|0.85|22|26",
        "DX|O:SECTIO CAESAREA|O829|0.85|22|26",
        "DX|C:WARNING|A90|0.85|22|26",
        "DX|C:KOMPLIKASI GASTROPATI|K318|0.87|20|23",
        "DX|C:KOMPLIKASI GASTROPATI|E116|0.87|20|23",
        "DX|C:GASTROPATY|E116|0.80|24|30",
        "PX|L:PEWARNAAN GRAM|8744|0.96|258|269",
        "PX|R:XR THORAX AP|8744|0.89|360|406",
        "PX|C:EFEKTIF|8744|0.85|441|517",
        "PX|C:NAFAS|8744|0.85|439|517",
        "PX|L:MIKROBIOLOGI BTA|8744|0.95|231|244",
        "PX|L:URIN RUTIN|9139|0.80|517|645",
        "PX|C:JALAN|8744|0.85|328|387",
        "PX|C:BRONKOPNEUMONIA|8744|0.94|187|199",
        "PX|C:BERSIHAN|8744|0.85|325|384",
        "PX|C:BERSIHAN JALAN|8744|0.85|324|383",
        "PX|C:JALAN NAFAS|8744|0.85|317|375",
        "PX|B:AZITHROMYCIN TAB 500MG|8744|0.85|310|363",
        "PX|C:POLA NAFAS|8744|0.89|220|248",
        "PX|C:POLA|8744|0.88|233|264",
        "PX|C:PARU|8744|0.92|154|167",
        "PX|C:DYSPNEU|8744|0.88|174|197",
        "PX|O:INSISI DRAINASE SAMPAI DASAR OTOT|8309|0.97|100|103",
        "PX|B:SALBUTAMOL SULFATE INHALASI (SALBUTAMOL SULFATE 1MG/2,5ML)|9394|0.81|227|279",
        "PX|L:MIKROBIOLOGI BTA|9049|0.82|199|244",
        "PX|C:PATOLOGIS|7359|1.00|68|68",
        "PX|C:PARTUM PATOLOGIS|7359|1.00|67|67",
        "PX|C:PARTUM|7359|0.96|77|80",
        "PX|B:FUROSEMIDE INJEKSI 10MGL/ML|8744|0.83|146|175",
        "PX|L:E-AGD|9396|0.97|66|68",
        "PX|C:KALA|7359|0.98|63|64",
        "PX|B:MEROPENEM INJEKSI 1GRAM|9921|1.00|52|52",
        "PX|B:MEROPENEM INJEKSI 1GRAM|9396|1.00|52|52",
        "PX|O:APPENDEKTOMI|4709|0.98|56|57",
        "PX|L:E-AGD|8744|0.94|64|68",
        "PX|C:LETAK|8878|0.89|80|90",
        "PX|B:MASKER NEBU ANAK|9394|0.92|66|72",
        "PX|L:E-AGD|8952|0.93|63|68",
        "PX|C:KRISIS|8952|0.80|122|152",
        "PX|C:ODONTEKTOMI|9789|1.00|46|46",
        "PX|B:BREATHING CIRCUIT|9921|1.00|46|46",
        "PX|B:BREATHING CIRCUIT|9396|1.00|46|46",
        "PX|C:GANGGUAN BERSIHAN|8744|0.85|89|105",
        "PX|B:3-WAY|9396|0.96|53|55",
        "PX|B:SPUIT 50CC SYRINGE PUMP|9396|0.96|53|55",
        "PX|C:DYSPNEA|8744|0.89|72|81",
        "PX|C:GANGGUAN POLA|8744|0.90|65|72",
        "PX|B:MEROPENEM INJEKSI 1GRAM|8744|0.96|50|52",
        "PX|B:CVC|9921|1.00|41|41",
        "PX|B:CVC|9396|1.00|41|41",
        "PX|B:MEZATRIN 500|8744|0.93|54|58",
        "PX|B:PERFUSOR|9396|0.96|46|48",
        "PX|B:MEROPENEM INJEKSI 1GRAM|8952|0.94|49|52",
        "PX|B:3-WAY|8744|0.93|51|55",
        "PX|B:MIDAZOLAM INJEKSI 1MG/ML|8744|0.83|78|94",
        "PX|B:CAPTOPRIL 50MG TABLET|8952|0.85|70|82",
        "PX|L:E-AGD|9605|0.88|60|68",
        "PX|C:NAPAS|8744|0.85|69|81",
        "PX|C:INPARTU KALA|7359|0.98|39|40",
        "PX|C:RESTI INFEKSI|9921|1.00|36|36",
        "PX|C:NAFAS EFEKTIF|8744|0.87|60|69",
        "PX|B:3-WAY|8952|0.91|50|55",
        "PX|B:SPUIT 50CC SYRINGE PUMP|8744|0.91|50|55",
        "PX|B:MASKER N95|8744|0.95|41|43",
        "PX|B:BREATHING CIRCUIT|8952|0.93|43|46",
        "PX|B:BREATHING CIRCUIT|8744|0.93|43|46",
        "PX|B:KETAMIN INJEKSI 100MG/ML|8744|0.85|61|72",
        "PX|C:OBLIQ|8878|0.95|39|41",
        "PX|B:CVC|8744|0.95|39|41",
        "PX|C:RESPIRATORY|9921|1.00|32|32",
        "PX|C:RESPIRATORY|9396|1.00|32|32",
        "PX|C:RESPIRATORY FAILURE|9921|1.00|32|32",
        "PX|C:RESPIRATORY FAILURE|9396|1.00|32|32",
        "PX|C:FAILURE|9396|0.97|35|36",
        "PX|B:MASKER N95|9396|0.93|40|43",
        "PX|B:PERFUSOR|8744|0.90|43|48",
        "PX|B:CVC|8952|0.93|38|41",
        "PX|B:MEROPENEM INJEKSI 1GRAM|9605|0.88|46|52",
        "PX|B:SPUIT 50CC SYRINGE PUMP|8952|0.87|48|55",
        "PX|C:DGN LETAK|8878|1.00|28|28",
        "PX|C:RESPIRATORY|8744|0.97|31|32",
        "PX|C:RESPIRATORY|9605|0.97|31|32",
        "PX|C:RESPIRATORY FAILURE|8744|0.97|31|32",
        "PX|C:RESPIRATORY FAILURE|9605|0.97|31|32",
        "PX|C:LETAK OBLIQ|8878|0.94|34|36",
        "PX|B:BREATHING CIRCUIT|9605|0.89|41|46",
        "PX|C:EFEKTIF GANGGUAN|8744|0.97|30|31",
        "PX|B:LEVOFLOXACIN 750MG INFUS|9921|1.00|27|27",
        "PX|B:PERFUSOR|8952|0.88|42|48",
        "PX|C:SEPSIS|9396|0.88|42|48",
        "PX|B:NOREPINEPHRINE INJEKSI|9921|1.00|26|26",
        "PX|O:SECTIO CAESAREA|741|1.00|26|26",
        "PX|C:PENKES|9396|0.94|32|34",
        "PX|B:SPUIT 50CC NGT|9396|0.86|44|51",
        "PX|C:EFUSI|8744|0.92|34|37",
        "PX|B:ATRACURIUM INJEKSI 25MG/2,5ML|9921|1.00|25|25",
        "PX|C:FAILURE|8952|0.92|33|36",
        "PX|C:RESPIRATORY|8952|0.94|30|32",
        "PX|C:RESPIRATORY FAILURE|8952|0.94|30|32",
        "PX|B:TRANFUSI SET|9903|0.81|51|63",
        "PX|B:CAT GUT CHROMIC NO 2/0|7359|0.81|51|63",
        "PX|B:AMINOPHYLLINE INJ 24MG/ML|8744|1.00|24|24",
        "PX|B:MASKER NRM DEWASA|9396|0.96|27|28",
        "PX|C:PULMO|8744|1.00|23|23",
        "PX|B:ENDOTRACHEAL TUBE (ETT) SIZE 7.5 MM|9921|1.00|23|23",
        "PX|B:ENDOTRACHEAL TUBE (ETT) SIZE 7.5 MM|9396|1.00|23|23",
        "PX|B:CAPTOPRIL TAB 25MG|8952|0.93|28|30",
        "PX|C:EFUSI PLEURA|8744|0.91|30|33",
        "PX|B:NOREPINEPHRINE INJEKSI|8952|0.96|25|26",
        "PX|B:NOREPINEPHRINE INJEKSI|9396|0.96|25|26",
        "PX|C:UDEM PARU|8744|0.96|25|26",
        "PX|C:FAILURE|8744|0.89|32|36",
        "PX|C:JALAN NAPAS|8744|0.87|34|39",
        "PX|C:SEPSIS|8744|0.83|40|48",
        "PX|C:INPARTU|7359|0.83|40|48",
        "PX|B:METIL PREDNISOLON INJEKSI 125MG|8744|0.84|38|45",
        "PX|B:BACTERIAL FILTER|9921|1.00|21|21",
        "PX|B:BACTERIAL FILTER|9396|1.00|21|21",
        "PX|B:FENTANYL CITRTATE 500MCG/10ML|8952|1.00|21|21",
        "PX|B:FENTANYL CITRTATE 500MCG/10ML|9921|1.00|21|21",
        "PX|B:FENTANYL CITRTATE 500MCG/10ML|9396|1.00|21|21",
        "PX|B:LEVOFLOXACIN 500MG/100ML INFUS|9921|1.00|21|21",
        "PX|B:MASKER NRM DEWASA|8952|0.93|26|28",
        "PX|B:MASKER NRM DEWASA|8744|0.93|26|28",
        "PX|B:SPUIT 50CC SYRINGE PUMP|9605|0.80|44|55",
        "PX|B:CVC|9605|0.85|35|41",
        "PX|B:SELANG SUCTION UK 14|9396|0.96|23|24",
        "PX|B:AMINOPHYLLINE INJ 24MG/ML|9396|0.96|23|24",
        "PX|C:UDEM|8744|0.90|28|31",
        "PX|B:INFUS D5%|8744|0.90|28|31",
        "PX|B:STOMACH TUBE / NGT 16|8744|0.85|34|40",
        "PX|C:BRONKOPNEUMONIA ISK|9921|1.00|20|20",
        "PX|C:PLEURA|8744|0.86|32|37",
        "PX|B:SPUIT 50CC NGT|8952|0.80|41|51",
        "PX|B:ENDOTRACHEAL TUBE (ETT) SIZE 7.5 MM|9605|0.96|22|23",
        "PX|C:SUNGSANG|8878|0.96|22|23",
        "PX|C:POLA NAPAS|8744|0.88|29|33",
        "PX|C:FAILURE|9605|0.86|31|36",
        "PX|B:BLOOD LANCETS SIZE 26|9917|0.82|36|44",
        "PX|C:PERIODONTAL|8915|0.88|28|32",
        "PX|C:PERIODONTAL ABSES|8915|0.90|26|29",
        "PX|B:NOREPINEPHRINE INJEKSI|8744|0.92|24|26",
        "PX|B:ATRACURIUM INJEKSI 25MG/2,5ML|8744|0.92|23|25",
        "PX|C:PENURUNAN|8744|0.84|31|37",
        "PX|C:DGN KOMPLIKASI|9139|0.84|31|37",
        "PX|C:EFEKTIF GANGGUAN|9396|0.87|27|31",
        "PX|C:UDEM|8952|0.87|27|31",
        "PX|B:VENTASAL (SALBUTAMOL SULFATE 2,5MG/2,5ML)|8744|0.89|25|28",
        "PX|B:VENTASAL (SALBUTAMOL SULFATE 2,5MG/2,5ML)|9396|0.89|25|28",
        "PX|B:VENTASAL (SALBUTAMOL SULFATE 2,5MG/2,5ML)|9394|0.89|25|28",
        "PX|C:PENKES|8952|0.85|29|34",
        "PX|B:BACTERIAL FILTER|8952|0.95|20|21",
        "PX|B:LEVOFLOXACIN 500MG/100ML INFUS|8744|0.95|20|21",
        "PX|C:ARITMIA|8952|0.85|28|33",
        "PX|C:ARITMIA|8744|0.85|28|33",
        "PX|B:LEVOFLOXACIN 750MG INFUS|9396|0.89|24|27",
        "PX|B:LASALCOM 2,5 ML|8744|0.95|19|20",
        "PX|B:LASALCOM 2,5 ML|9396|0.95|19|20",
        "PX|B:METOCLOPRAMIDE INJ 10MG/ML|8744|0.95|19|20",
        "PX|B:CVC|5794|0.80|33|41",
        "PX|B:STOMACH TUBE / NGT 16|9396|0.80|32|40",
        "PX|B:ENDOTRACHEAL TUBE (ETT) SIZE 7.5 MM|8744|0.91|21|23",
        "PX|C:RESPIRATORY|5794|0.84|27|32",
        "PX|C:RESPIRATORY FAILURE|5794|0.84|27|32",
        "PX|O:SECTIO CAESAREA|8878|0.88|23|26",
        "PX|C:UDEM PARU|8952|0.88|23|26",
        "PX|C:EFUSI|8952|0.81|30|37",
        "PX|C:GAGAL|8952|0.86|24|28",
        "PX|B:LASAL NEBU 2.5MG/2,5ML|9394|0.86|24|28",
        "PX|C:PENKES|9605|0.82|28|34",
        "PX|C:SEREBRAL|9396|0.91|20|22",
        "PX|B:ATRACURIUM INJEKSI 25MG/2,5ML|9396|0.88|22|25",
        "PX|B:ISDN 5 MG TABLET|8952|0.88|22|25",
        "PX|C:EFUSI PLEURA|8952|0.82|27|33",
        "PX|C:DGN RIW|8878|0.88|21|24",
        "PX|B:SELANG SUCTION UK 14|8952|0.88|21|24",
        "PX|B:SELANG SUCTION UK 14|8744|0.88|21|24",
        "PX|B:AMINOPHYLLINE INJ 24MG/ML|8952|0.88|21|24",
        "PX|B:LEVOFLOXACIN 750MG INFUS|8744|0.85|23|27",
        "PX|B:BACTERIAL FILTER|8744|0.90|19|21",
        "PX|B:FENTANYL CITRTATE 500MCG/10ML|8744|0.90|19|21",
        "PX|C:PERFUSI|9396|0.81|26|32",
        "PX|B:FARGOXIN 0,25 MG|8744|0.83|24|29",
        "PX|C:MINGGU DGN|7359|0.81|25|31",
        "PX|B:ENDOTRACHEAL TUBE (ETT) SIZE 7.5 MM|8952|0.87|20|23",
        "PX|C:ISK DYSPEPSIA|9139|0.87|20|23",
        "PX|B:LASALCOM 2,5 ML|9394|0.90|18|20",
        "PX|R:XR VERTEBRA LUMBOSAKRAL AP|8724|0.90|18|20",
        "PX|C:GAGAL|9396|0.82|23|28",
        "PX|B:ATRACURIUM INJEKSI 25MG/2,5ML|8952|0.84|21|25",
        "PX|B:SELANG SUCTION UK 14|9605|0.83|20|24",
        "PX|B:AMINOPHYLLINE INJ 24MG/ML|9394|0.83|20|24",
        "PX|B:FENTANYL CITRTATE 500MCG/10ML|9605|0.86|18|21",
        "PX|B:LEVOFLOXACIN 500MG/100ML INFUS|9396|0.86|18|21",
        "PX|B:NOREPINEPHRINE INJEKSI|9605|0.81|21|26",
        "PX|B:GAMMEX 7.5|8952|0.81|21|26",
        "PX|B:ATRACURIUM INJEKSI 25MG/2,5ML|5794|0.80|20|25",
        "PX|B:BACTERIAL FILTER|5794|0.81|17|21",
        "PX|B:BACTERIAL FILTER|9605|0.81|17|21",
        "PX|B:LEVOFLOXACIN 500MG/100ML INFUS|8952|0.81|17|21",
        "KOREKSI|R1048||7|7|",
        "KOREKSI|G8918||8|8|",
        "KOREKSI|R02||5|8|",
        "KOREKSI|K0529|K056|23|23|",
        "KOREKSI|K0117||5|5|",
        "KOREKSI|M4786||33|33|",
    };

    /** Satu aturan fitur → kode. */
    public static final class Aturan {
        public final boolean diagnosa;
        public final String fitur, kode;
        public final double presisi;
        public final int bersama, peluang;
        Aturan(boolean diagnosa, String fitur, String kode, double presisi, int bersama, int peluang) {
            this.diagnosa = diagnosa; this.fitur = fitur; this.kode = kode; this.presisi = presisi; this.bersama = bersama; this.peluang = peluang;
        }
        /** "obat/BHP \"X\"", "lab \"X\"", ... */
        public String uraianFitur() { return uraian(fitur); }
        public String persen() { return String.format(Locale.ROOT, "%.0f%%", presisi * 100); }
    }

    /** Kode SJP yang lazim dibuang koder RS. */
    public static final class Koreksi {
        public final String kode, ganti;
        public final int dibuang, muncul;
        Koreksi(String kode, String ganti, int dibuang, int muncul) { this.kode = kode; this.ganti = ganti; this.dibuang = dibuang; this.muncul = muncul; }
    }

    private static final List<Aturan> ATURAN = new ArrayList<Aturan>();
    private static final Map<String, Koreksi> KOREKSI = new HashMap<String, Koreksi>();

    static {
        for (String s : DATA) {
            String[] p = s.split("\\|", -1);
            try {
                if ("KOREKSI".equals(p[0])) {
                    KOREKSI.put(p[1], new Koreksi(bertitik(p[1], true), p[2].isEmpty() ? "" : bertitik(p[2], true), Integer.parseInt(p[3]), Integer.parseInt(p[4])));
                } else {
                    boolean dx = "DX".equals(p[0]);
                    ATURAN.add(new Aturan(dx, p[1], bertitik(p[2], dx), Double.parseDouble(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5])));
                }
            } catch (RuntimeException e) {
                System.out.println("Notif KlaimPola data : " + s);
            }
        }
    }

    /** Kode tanpa titik → bertitik: ICD-10 setelah 3 karakter, ICD-9-CM setelah 2. */
    static String bertitik(String k, boolean icd10) {
        String s = k == null ? "" : k.trim().toUpperCase().replace(".", "");
        int pos = icd10 ? 3 : 2;
        return s.length() > pos ? s.substring(0, pos) + "." + s.substring(pos) : s;
    }

    static String tanpaTitik(String k) { return k == null ? "" : k.trim().toUpperCase().replace(".", ""); }

    static String uraian(String fitur) {
        String nama = fitur.length() > 2 ? fitur.substring(fitur.indexOf(':') + 1) : fitur;
        if (fitur.startsWith("B:")) return "obat/BHP \"" + nama + "\"";
        if (fitur.startsWith("L:")) return "lab \"" + nama + "\"";
        if (fitur.startsWith("R:")) return "radiologi \"" + nama + "\"";
        if (fitur.startsWith("O:")) return "operasi \"" + nama + "\"";
        if (fitur.startsWith("C:")) return "CPPT menyebut \"" + nama.toLowerCase(Locale.ROOT) + "\"";
        return nama;
    }

    /** Koreksi untuk kode (bertitik/tanpa titik); null bila kode tidak lazim dibuang. */
    public static Koreksi koreksi(String kode) {
        return KOREKSI.get(tanpaTitik(kode));
    }

    /**
     * Saran kode dari fitur kunjungan: per kode diambil aturan berpresisi tertinggi (urut presisi lalu dukungan).
     */
    public static List<Aturan> saran(Set<String> fitur, boolean diagnosa) {
        Map<String, Aturan> terbaik = new HashMap<String, Aturan>();
        for (Aturan a : ATURAN) {
            if (a.diagnosa != diagnosa || !fitur.contains(a.fitur)) continue;
            Aturan ada = terbaik.get(a.kode);
            if (ada == null || a.presisi > ada.presisi || (a.presisi == ada.presisi && a.bersama > ada.bersama)) terbaik.put(a.kode, a);
        }
        List<Aturan> l = new ArrayList<Aturan>(terbaik.values());
        l.sort((x, y) -> x.presisi != y.presisi ? Double.compare(y.presisi, x.presisi) : y.bersama - x.bersama);
        return l;
    }

    private static final Set<String> STOP = new HashSet<String>(Arrays.asList(
            "DENGAN", "PADA", "YANG", "DARI", "UNTUK", "TIDAK", "ADA", "DAN", "ATAU", "PASIEN", "DALAM", "SUDAH", "BELUM", "KELUHAN",
            "HARI", "SAAT", "INI", "ITU", "JAM", "POST", "PERBAIKAN", "BAIK", "LEMAS", "STABIL", "KONDISI", "UMUM", "OBS", "OBSERVASI",
            "MASALAH", "TERATASI", "SEBAGIAN", "LANJUT", "INTERVENSI", "KEADAAN", "SEDANG", "CUKUP"));

    /** Fitur kunjungan dengan normalisasi yang sama dengan saat belajar (prefix B/L/R/O/C). */
    public static Set<String> fitur(Connection koneksi, String noRawat) {
        Set<String> f = new LinkedHashSet<String>();
        String r = noRawat == null ? "" : noRawat.trim();
        if (r.isEmpty()) return f;
        isi(koneksi, f, "B:", "select distinct j.nama_brng from detail_pemberian_obat t inner join databarang j on j.kode_brng=t.kode_brng where t.no_rawat=?", r);
        isi(koneksi, f, "L:", "select distinct j.nm_perawatan from periksa_lab t inner join jns_perawatan_lab j on j.kd_jenis_prw=t.kd_jenis_prw where t.no_rawat=?", r);
        isi(koneksi, f, "R:", "select distinct j.nm_perawatan from periksa_radiologi t inner join jns_perawatan_radiologi j on j.kd_jenis_prw=t.kd_jenis_prw where t.no_rawat=?", r);
        isi(koneksi, f, "O:", "select distinct j.nm_perawatan from operasi t inner join paket_operasi j on j.kode_paket=t.kode_paket where t.no_rawat=?", r);
        for (String tb : new String[]{"pemeriksaan_ralan", "pemeriksaan_ranap"}) {
            try (PreparedStatement ps = koneksi.prepareStatement("select penilaian from " + tb + " where no_rawat=?")) {
                ps.setString(1, r);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) token(f, rs.getString(1));
                }
            } catch (SQLException e) {
                System.out.println("Notif KlaimPola cppt : " + e);
            }
        }
        return f;
    }

    /** Kata & pasangan kata penilaian CPPT (sama dengan EvalBelajar). */
    static void token(Set<String> f, String teks) {
        if (teks == null) return;
        String t = KlaimIndikasi.normal(teks).toUpperCase(Locale.ROOT);
        String sebelum = null;
        for (String w : t.split("[^A-Z0-9]+")) {
            if (w.length() < 3 || STOP.contains(w) || w.matches("\\d+")) { sebelum = null; continue; }
            f.add("C:" + w);
            if (sebelum != null) f.add("C:" + sebelum + " " + w);
            sebelum = w;
        }
    }

    private static void isi(Connection koneksi, Set<String> f, String prefix, String sql, String r) {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, r);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String v = rs.getString(1);
                    if (v != null && !v.trim().isEmpty()) f.add(prefix + v.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", " "));
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimPola fitur " + prefix + " : " + e);
        }
    }

    /** Jumlah aturan (untuk uji). */
    static int jumlahAturan() { return ATURAN.size(); }
    static int jumlahKoreksi() { return KOREKSI.size(); }
    static List<Aturan> semua() { return Collections.unmodifiableList(ATURAN); }
}
