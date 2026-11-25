package fungsi;

/**
 * Kebijakan kompleksitas password (Security Assessment Faskes butir 1.7):
 * minimal 8 karakter, memuat huruf besar, huruf kecil, angka, dan karakter khusus.
 */
public class PasswordPolicy {
    public static final int PANJANG_MINIMAL = 8;
    public static final String ATURAN = "Password minimal " + PANJANG_MINIMAL + " karakter dan harus memuat\n"
            + "huruf besar, huruf kecil, angka, dan karakter khusus (misal * # $ ! &).";

    /**
     * @return null jika password memenuhi aturan, selain itu pesan kekurangannya
     */
    public static String validasi(String password) {
        if (password == null || password.length() < PANJANG_MINIMAL) {
            return "Password kurang dari " + PANJANG_MINIMAL + " karakter.\n" + ATURAN;
        }
        boolean besar = false, kecil = false, angka = false, khusus = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                besar = true;
            } else if (Character.isLowerCase(c)) {
                kecil = true;
            } else if (Character.isDigit(c)) {
                angka = true;
            } else if (!Character.isWhitespace(c)) {
                khusus = true;
            }
        }
        if (!(besar && kecil && angka && khusus)) {
            return "Password belum memenuhi kompleksitas minimal.\n" + ATURAN;
        }
        return null;
    }
}
