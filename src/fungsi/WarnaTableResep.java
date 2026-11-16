package fungsi;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * [juli] Renderer tabel resep. Sorotan pink tebal (ciri khas form resep) dipertahankan,
 * belang mengikuti tema.
 */
public class WarnaTableResep extends DefaultTableCellRenderer {
    public int kolom;

    private static final Color PILIH_RESEP = new Color(255, 182, 193);
    private static final Color KOLOM_KOSONG = new Color(215, 215, 255);
    private static final Color TEKS_KOLOM = new Color(55, 55, 175);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (isSelected) {
            component.setBackground(PILIH_RESEP);
            component.setForeground(Color.BLACK);
            component.setFont(component.getFont().deriveFont(Font.BOLD));
        } else {
            component.setBackground(row % 2 == 1 ? widget.TemaKhanza.ZEBRA : Color.WHITE);

            // Pewarnaan khusus untuk kolom tertentu (kosong = latar lavender tanpa teks)
            if (column == kolom) {
                component.setBackground(KOLOM_KOSONG);
                component.setForeground(Color.WHITE);
                try {
                    if (!table.getValueAt(row, kolom).toString().equals("")) {
                        component.setBackground(Color.WHITE);
                        component.setForeground(TEKS_KOLOM);
                    }
                } catch (Exception e) {
                }
            } else {
                component.setForeground(new Color(70, 70, 70));
            }
        }
        return component;
    }
}
