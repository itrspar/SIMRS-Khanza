package khanzaanjunganmandiri;

import java.io.FileInputStream;
import java.util.Properties;

/**
 * Pengaturan kiosk dari setting/anjunganmandiri.xml. Nilai bawaan dipakai
 * bila berkas atau kuncinya tidak ada.
 */
public class Pengaturan {
    private static final Properties prop = new Properties();

    static {
        try (FileInputStream in = new FileInputStream("setting/anjunganmandiri.xml")) {
            prop.loadFromXML(in);
        } catch (Exception e) {
            System.out.println("Pengaturan : " + e);
        }
    }

    private Pengaturan() {}

    public static String get(String kunci, String bawaan) {
        String nilai = prop.getProperty(kunci);
        return nilai == null ? bawaan : nilai.trim();
    }

    public static boolean aktif(String kunci, boolean bawaan) {
        return get(kunci, bawaan ? "yes" : "no").equalsIgnoreCase("yes");
    }

    public static int angka(String kunci, int bawaan) {
        try {
            return Integer.parseInt(get(kunci, String.valueOf(bawaan)));
        } catch (NumberFormatException e) {
            return bawaan;
        }
    }
}
