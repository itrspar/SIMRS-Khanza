package bridging.klaim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * [juli] Saran diagnosa dari INDIKASI KLINIS kunjungan ini: istilah pada penilaian (A) CPPT/SOAP rawat jalan & rawat
 * inap → kode ICD-10 iDRG. Kamus disusun dari pola koder RS (produksi 2026, hanya baca: istilah penilaian vs kode
 * akhir klaim final, 3.512 klaim) dan hanya memuat pasangan yang tepat >= 60% (kategori 3 karakter); pasangan lemah
 * (dehidrasi→E86 18%, anemia→D64.9 17%, TB, stroke, CKD, ISPA, PPOK, dll.) sengaja tidak dimasukkan. Koder RS hampir
 * selalu mengikuti SJP, jadi kode indikasi yang belum ada di SJP ditampilkan sebagai "konfirmasi dokter", tidak otomatis
 * diambil. Tidak menulis apa pun.
 */
public final class KlaimIndikasi {

    private KlaimIndikasi() {
    }

    /**
     * {istilah, kode, keterangan}. Istilah: alternatif dipisah "|", dicocokkan per kata utuh pada teks yang sudah
     * dinormalkan (huruf kecil, selain huruf/angka jadi spasi). "A|B + C|D" = harus ada (A atau B) dan (C atau D).
     */
    static final String[][] ATURAN = {
        // metabolik & endokrin
        {"dm2|dmt2|dm tipe 2|dm tipe ii|diabetes melitus tipe 2|diabetes mellitus tipe 2|niddm|t2dm", "E11.9", "DM tipe 2"},
        {"dm|dm2|dmt2|diabetes + gastropati|gastropaty|gastroparesis", "K31.8", "gastropati diabetik"},
        {"dm|dm2|dmt2|diabetes + neuropati|neuropaty|polineuropati", "G62.9", "neuropati"},
        {"diabetic foot|kaki diabetik|ulkus diabetikum|gangren diabetik", "E11.5", "kaki diabetik"},
        {"thyrotoxicosis|tirotoksikosis|hipertiroid|hyperthyroid", "E05.9", "tirotoksikosis"},
        {"grave|graves", "E05.0", "Graves"},
        // kardiovaskular
        {"ht|hipertensi|hypertensi|hypertension|hipertensi esensial", "I10", "hipertensi"},
        {"udem paru|edema paru|oedem paru|edem paru", "J81", "edema paru"},
        // respirasi
        {"bronkopneumonia|bronchopneumonia|bp|br pneumonia", "J18.0", "bronkopneumonia"},
        {"pneumonia|cap", "J18.9", "pneumonia"},
        {"gagal napas|gagal nafas|respiratory failure", "J96.0", "gagal napas"},
        // pencernaan
        {"gea|gastroenteritis|diare akut|diare", "A09.9", "gastroenteritis"},
        {"hernia", "K40.9", "hernia inguinalis"},
        {"hemoroid|haemorrhoid|hemorrhoid|interna grade", "I84.2", "hemoroid"},
        // infeksi
        {"isk|infeksi saluran kemih|uti", "N39.0", "ISK"},
        {"sepsis|septic|syok septik", "A41.8", "sepsis"},
        {"warning sign|dhf|dbd|demam berdarah", "A90", "dengue"},
        {"typhoid|tifoid|thypoid|demam tifoid", "A01.0", "demam tifoid"},
        // darah, ginjal, saraf, muskuloskeletal
        // obstetri (Z37 = hasil persalinan: selalu sekunder)
        {"riw sc|riwayat sc|bekas sc|post sc sebelumnya|bsc", "O34.2", "riwayat SC"},
        {"sungsang|presbo|presentasi bokong|letak sungsang", "O32.1", "sungsang"},
        {"inpartu|kala 2|kala ii|post partum|partus spontan", "Z37.0", "hasil persalinan (sekunder)"},
    };

    /** Teks penilaian (A) CPPT rawat jalan & rawat inap kunjungan ini, sudah dinormalkan. */
    static String teksKlinis(Connection conn, String noRawat) {
        StringBuilder t = new StringBuilder();
        if (conn == null || noRawat == null) return "";
        for (String sql : new String[]{"select penilaian from pemeriksaan_ralan where no_rawat=?",
            "select penilaian from pemeriksaan_ranap where no_rawat=?"}) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, noRawat.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) t.append(' ').append(rs.getString(1));
                }
            } catch (SQLException e) {
                System.out.println("Notif KlaimIndikasi : " + e);
            }
        }
        return normal(t.toString());
    }

    static String normal(String s) {
        return " " + (s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim()) + " ";
    }

    static boolean cocok(String teksNormal, String[] aturan) {
        for (String bagian : aturan[0].split("\\+")) {
            boolean ada = false;
            for (String istilah : bagian.split("\\|")) {
                if (teksNormal.contains(" " + istilah.trim() + " ")) {
                    ada = true;
                    break;
                }
            }
            if (!ada) return false;
        }
        return true;
    }

    /** @return pasangan {kode, keterangan} yang cocok dengan CPPT kunjungan ini, urut kamus. */
    public static List<String[]> saran(Connection conn, String noRawat) {
        List<String[]> l = new ArrayList<String[]>();
        String teks = teksKlinis(conn, noRawat);
        if (teks.trim().isEmpty()) return l;
        for (String[] a : ATURAN) if (cocok(teks, a)) l.add(new String[]{a[1], a[2]});
        return l;
    }
}
