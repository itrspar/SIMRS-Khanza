/*
 * [juli] Renderer tabel Registrasi (DlgReg): penanda MJKN & kedip belum check-in.
 * Warna dari fungsi.WarnaKhanza.
 */

package fungsi;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTable1 extends DefaultTableCellRenderer {

    // Flag kedip di-toggle oleh Timer di DlgReg
    private static volatile boolean blinkOn = false;
    public static void setBlinkOn(boolean b){ blinkOn = b; }
    public static boolean isBlinkOn(){ return blinkOn; }

    // No. RM pasien baru MJKN yang datanya masih perlu dilengkapi; diisi DlgReg tiap daftar dimuat. Kolom 7 (Nomer RM)
    // dan 8 (Pasien) diwarnai merah muda, kolom lain tetap mengikuti status baris (MJKN dan seterusnya).
    private static volatile java.util.Set<String> belumLengkap = java.util.Collections.emptySet();
    public static void setBelumLengkap(java.util.Set<String> noRM){
        belumLengkap = noRM == null ? java.util.Collections.<String>emptySet() : noRM;
    }

    // No. Rawat pasien BPJS yang SEP-nya belum terbit; kolom 1 (No.Reg) dan 12 (Jenis Bayar) diwarnai kuning tua.
    private static volatile java.util.Set<String> belumSEP = java.util.Collections.emptySet();
    public static void setBelumSEP(java.util.Set<String> noRawat){
        belumSEP = noRawat == null ? java.util.Collections.<String>emptySet() : noRawat;
    }

    // No. Rawat pasien BPJS yang SEP-nya sudah terbit; kolom yang sama diwarnai biru muda.
    private static volatile java.util.Set<String> sudahSEP = java.util.Collections.emptySet();
    public static void setSudahSEP(java.util.Set<String> noRawat){
        sudahSEP = noRawat == null ? java.util.Collections.<String>emptySet() : noRawat;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        JComponent c = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        boolean berstatus = false;
        try {
            String statusDaftar = String.valueOf(table.getValueAt(row, 24)); // kolom pendaftaran (MJKN/Onsite)
            String sttsCheckin  = "";
            try { sttsCheckin = String.valueOf(table.getValueAt(row, 25)); } catch (Exception ig) {}

            if ("MJKN".equalsIgnoreCase(statusDaftar) && "Belum".equalsIgnoreCase(sttsCheckin)) {
                // MJKN belum check-in: berkedip hijau tua <-> putih bertulisan hijau tebal
                berstatus = true;
                if (blinkOn) {
                    WarnaKhanza.warnai(c, WarnaKhanza.KEDIP_NYALA);
                } else {
                    c.setBackground(WarnaKhanza.KEDIP_PADAM);
                    c.setForeground(WarnaKhanza.TEKS_KEDIP_PADAM);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
            } else if ("MJKN".equalsIgnoreCase(statusDaftar)) {
                berstatus = true;
                WarnaKhanza.warnai(c, WarnaKhanza.MJKN);
            } else {
                c.setBackground((row % 2 == 1) ? widget.TemaKhanza.ZEBRA : Color.WHITE);
                c.setForeground(WarnaKhanza.TEKS);
            }
        } catch (Exception e) {
            c.setBackground((row % 2 == 1) ? widget.TemaKhanza.ZEBRA : Color.WHITE);
            c.setForeground(WarnaKhanza.TEKS);
        }

        if ((column == 7 || column == 8) && !belumLengkap.isEmpty()) {
            try {
                if (belumLengkap.contains(String.valueOf(table.getValueAt(row, 7)))) {
                    c.setBackground(WarnaKhanza.BELUM_LENGKAP);
                    c.setForeground(WarnaKhanza.TEKS_BELUM_LENGKAP);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
            } catch (Exception ig) { /* baris belum lengkap dimuat: abaikan */ }
        }

        if ((column == 1 || column == 12) && !belumSEP.isEmpty()) {
            try {
                if (belumSEP.contains(String.valueOf(table.getValueAt(row, 2)))) {
                    c.setBackground(WarnaKhanza.BELUM_SEP);
                    c.setForeground(WarnaKhanza.TEKS_BELUM_SEP);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
            } catch (Exception ig) { /* baris belum lengkap dimuat: abaikan */ }
        }

        if ((column == 1 || column == 12) && !sudahSEP.isEmpty()) {
            try {
                if (sudahSEP.contains(String.valueOf(table.getValueAt(row, 2)))) {
                    c.setBackground(WarnaKhanza.SUDAH_SEP);
                    c.setForeground(WarnaKhanza.TEKS_SUDAH_SEP);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
            } catch (Exception ig) { /* baris belum lengkap dimuat: abaikan */ }
        }

        if (isSelected) {
            WarnaKhanza.tandaiPilih(c, berstatus);
        }
        return c;
    }
}
