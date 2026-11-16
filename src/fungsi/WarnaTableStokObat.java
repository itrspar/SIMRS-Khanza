/*
 * [juli] Renderer stok obat (stok vs stok minimal). Warna dari fungsi.WarnaKhanza.
 */

package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTableStokObat extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        JComponent c = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        try {
            // Ambil nilai stok minimal (kolom index 4) dan stok saat ini (kolom index 5)
            double stokMinimal = Double.parseDouble(table.getValueAt(row, 4).toString());
            double stokSaatIni = Double.parseDouble(table.getValueAt(row, 5).toString());

            if (stokSaatIni == 0 || stokSaatIni < stokMinimal) {
                WarnaKhanza.warnai(c, WarnaKhanza.KURANG);   // habis / di bawah minimal
            } else if (stokSaatIni == stokMinimal) {
                WarnaKhanza.warnai(c, WarnaKhanza.PAS);      // sama dengan minimal
            } else {
                WarnaKhanza.warnai(c, WarnaKhanza.CUKUP);    // di atas minimal
            }
            if (isSelected) {
                // warna stok tetap terlihat saat baris dipilih
                WarnaKhanza.tandaiPilih(c, true);
            }
        } catch (Exception e) {
            c.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            c.setForeground(isSelected ? table.getSelectionForeground() : WarnaKhanza.TEKS);
        }
        return c;
    }
}
