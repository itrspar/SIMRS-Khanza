package fungsi;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * [juli] Renderer tabel kasir Ralan (dirombak dari versi master Khanza).
 * Termasuk highlight pasien daftar online (setDataOnline) dan kedip MJKN belum check-in.
 * Warna dari fungsi.WarnaKhanza.
 */
public class WarnaTableKasirRalan extends DefaultTableCellRenderer {

    // Set data no_rawat pasien online
    private static final Set<String> daftarOnline = new HashSet<>();

    // Set data no_rawat pasien MJKN yang BELUM Check-in (untuk baris berkedip)
    private static final Set<String> belumCheckin = new HashSet<>();

    // [juli] No. Rawat pasien BPJS: SEP belum terbit (kuning tua) / sudah terbit (biru muda); kolom Jenis Bayar & No.Reg.
    private static volatile Set<String> belumSEP = java.util.Collections.emptySet();
    private static volatile Set<String> sudahSEP = java.util.Collections.emptySet();

    public static void setBelumSEP(Set<String> noRawat) {
        belumSEP = noRawat == null ? java.util.Collections.<String>emptySet() : noRawat;
    }

    public static void setSudahSEP(Set<String> noRawat) {
        sudahSEP = noRawat == null ? java.util.Collections.<String>emptySet() : noRawat;
    }

    // Flag kedip di-toggle oleh Timer di DlgKasirRalan
    private static volatile boolean blinkOn = false;

    public static void setDataOnline(Set<String> data) {
        daftarOnline.clear();
        daftarOnline.addAll(data);
    }

    public static void clearDataOnline() {
        daftarOnline.clear();
    }

    public static void setDataBelumCheckin(Set<String> data) {
        belumCheckin.clear();
        if (data != null) belumCheckin.addAll(data);
    }

    public static void clearDataBelumCheckin() {
        belumCheckin.clear();
    }

    public static void setBlinkOn(boolean b) { blinkOn = b; }
    public static boolean isBlinkOn() { return blinkOn; }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        JComponent c = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Warna belang default
        c.setBackground((row % 2 == 0) ? Color.WHITE : widget.TemaKhanza.ZEBRA);
        c.setForeground(WarnaKhanza.TEKS);
        boolean berstatus = false;

        try {
            String status10 = String.valueOf(table.getValueAt(row, 10));
            String status15 = String.valueOf(table.getValueAt(row, 15));
            String noRawat = String.valueOf(table.getValueAt(row, 11));

            // Pendaftaran online yang belum dilayani
            if (daftarOnline.contains(noRawat) && "Belum".equalsIgnoreCase(status10)) {
                c.setBackground(WarnaKhanza.ONLINE_BELUM);
                c.setForeground(WarnaKhanza.TEKS_ONLINE);
                berstatus = true;
            }

            // Status layanan
            Color warna = warnaStatus(status10);
            if (warna != null) {
                WarnaKhanza.warnai(c, warna);
                berstatus = true;
            }

            // Status bayar
            if ("Sudah Bayar".equalsIgnoreCase(status15)) {
                WarnaKhanza.warnai(c, WarnaKhanza.SUDAH_BAYAR);
                berstatus = true;
            }

            // Pasien MJKN belum Check-in -> baris berkedip
            if (belumCheckin.contains(noRawat)) {
                berstatus = true;
                if (blinkOn) {
                    WarnaKhanza.warnai(c, WarnaKhanza.KEDIP_NYALA);
                } else {
                    c.setBackground(WarnaKhanza.KEDIP_PADAM);
                    c.setForeground(WarnaKhanza.TEKS_KEDIP_PADAM);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
            }

            // [juli] Tanda SEP BPJS pada kolom Jenis Bayar (9) dan No.Reg (14)
            if ((column == 9 || column == 14) && !belumCheckin.contains(noRawat)) {
                if (belumSEP.contains(noRawat)) {
                    c.setBackground(WarnaKhanza.BELUM_SEP);
                    c.setForeground(WarnaKhanza.TEKS_BELUM_SEP);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    berstatus = true;
                } else if (sudahSEP.contains(noRawat)) {
                    c.setBackground(WarnaKhanza.SUDAH_SEP);
                    c.setForeground(WarnaKhanza.TEKS_SUDAH_SEP);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    berstatus = true;
                }
            }

            // Meninggal selalu didahulukan (juga di atas "Sudah Bayar")
            if ("Meninggal".equals(status10)) {
                WarnaKhanza.tandaiMeninggal(c);
                berstatus = true;
            }
        } catch (Exception e) {
            System.err.println("WarnaTableKasirRalan Error: " + e.getMessage());
        }

        if (isSelected) {
            WarnaKhanza.tandaiPilih(c, berstatus);
        }
        return c;
    }

    private static Color warnaStatus(String status) {
        switch (status) {
            case "Berkas Diterima": return WarnaKhanza.BERKAS_DITERIMA;
            case "Sudah":           return WarnaKhanza.SUDAH;
            case "Batal":           return WarnaKhanza.BATAL;
            case "Dirawat":         return WarnaKhanza.DIRAWAT;
            case "Dirujuk":
            case "Pulang Paksa":    return WarnaKhanza.DIRUJUK_PULANG_PAKSA;
            default:                return null;
        }
    }
}
