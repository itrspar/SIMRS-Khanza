package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * [juli] Renderer untuk mewarnai tabel IGD.
 * Adaptasi dari WarnaTableKasirRalan, tanpa pengecekan daftar online.
 * Warna dari fungsi.WarnaKhanza.
 */
public class WarnaTableIGD extends DefaultTableCellRenderer {

    // No. Rawat pasien BPJS IGD yang SEP-nya belum / sudah terbit; diisi DlgIGD tiap daftar dimuat.
    private static volatile java.util.Set<String> belumSEP = java.util.Collections.emptySet();
    private static volatile java.util.Set<String> sudahSEP = java.util.Collections.emptySet();
    public static void setTandaSEP(java.util.Set<String> belum, java.util.Set<String> sudah) {
        belumSEP = belum == null ? java.util.Collections.<String>emptySet() : belum;
        sudahSEP = sudah == null ? java.util.Collections.<String>emptySet() : sudah;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        JComponent c = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Warna belang default
        c.setBackground((row % 2 == 0) ? Color.WHITE : widget.TemaKhanza.ZEBRA);
        c.setForeground(WarnaKhanza.TEKS);
        boolean berstatus = false;

        try {
            String sttsRawat = String.valueOf(table.getValueAt(row, 18)); // Stts Rawat
            String statusBayar = String.valueOf(table.getValueAt(row, 20)); // Status Bayar

            Color warna = null;
            switch (sttsRawat) {
                case "Berkas Diterima": warna = WarnaKhanza.BERKAS_DITERIMA; break;
                case "Sudah":           warna = WarnaKhanza.SUDAH; break;
                case "Batal":           warna = WarnaKhanza.BATAL; break;
                case "Dirawat":         warna = WarnaKhanza.DIRAWAT; break;
                case "Dirujuk":
                case "Pulang Paksa":    warna = WarnaKhanza.DIRUJUK_PULANG_PAKSA; break;
            }
            if ("Sudah Bayar".equalsIgnoreCase(statusBayar)) {
                warna = WarnaKhanza.SUDAH_BAYAR;
            }
            if (warna != null) {
                WarnaKhanza.warnai(c, warna);
                berstatus = true;
            }
            // Meninggal selalu didahulukan (juga di atas "Sudah Bayar")
            if ("Meninggal".equals(sttsRawat)) {
                WarnaKhanza.tandaiMeninggal(c);
                berstatus = true;
            }
        } catch (Exception e) {
            System.err.println("WarnaTableIGD Error: " + e.getMessage());
        }

        // Tanda SEP BPJS pada kolom No.Reg (1) dan Jenis Bayar (17); kolom lain tetap mengikuti status baris
        if ((column == 1 || column == 17) && !(belumSEP.isEmpty() && sudahSEP.isEmpty())) {
            try {
                String noRawat = String.valueOf(table.getValueAt(row, 2));
                if (belumSEP.contains(noRawat)) {
                    c.setBackground(WarnaKhanza.BELUM_SEP_IGD);
                    c.setForeground(WarnaKhanza.TEKS_BELUM_SEP_IGD);
                    c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                } else if (sudahSEP.contains(noRawat)) {
                    c.setBackground(WarnaKhanza.SUDAH_SEP_IGD);
                    c.setForeground(WarnaKhanza.TEKS_SUDAH_SEP_IGD);
                    c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                }
            } catch (Exception ig) { /* baris belum lengkap dimuat: abaikan */ }
        }

        if (isSelected) {
            WarnaKhanza.tandaiPilih(c, berstatus);
        }
        return c;
    }
}
