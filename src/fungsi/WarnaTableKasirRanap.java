/*
 * [juli] Renderer tabel kasir Ranap. Warna dari fungsi.WarnaKhanza.
 */

package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTableKasirRanap extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(
        JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JComponent c = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        c.setBackground((row % 2 == 1) ? widget.TemaKhanza.ZEBRA : Color.WHITE);
        c.setForeground(WarnaKhanza.TEKS);
        boolean berstatus = false;
        try {
            if ("Sudah Bayar".equals(table.getValueAt(row, 20).toString())) {
                WarnaKhanza.warnai(c, WarnaKhanza.SUDAH_BAYAR);
                berstatus = true;
            }
        } catch (Exception e) {
            System.err.println("WarnaTableKasirRanap Error: " + e.getMessage());
        }

        if (isSelected) {
            WarnaKhanza.tandaiPilih(c, berstatus);
        }
        return c;
    }
}
