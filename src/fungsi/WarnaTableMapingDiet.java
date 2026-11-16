/*
 * [juli] Renderer form Maping Diet SATUSEHAT. Warna dari fungsi.WarnaKhanza.
 */

package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Renderer tabel untuk form Maping Diet SATUSEHAT.
 * Baris yang jenis dietnya BELUM dipetakan ke SNOMED (kolom "SNOMED Code"
 * kosong) diberi latar merah muda supaya mudah terlihat petugas.
 *
 * Urutan kolom tabel: 0=Kd.Diet, 1=Nama Diet, 2=SNOMED Code, 3=SNOMED Display.
 */
public class WarnaTableMapingDiet extends DefaultTableCellRenderer {

    /** Index kolom "SNOMED Code" pada model tabel Maping Diet. */
    private static final int KOL_SNOMED_CODE = 2;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JComponent c = (JComponent) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        boolean belumMaping = false;
        try {
            Object kode = table.getValueAt(row, KOL_SNOMED_CODE);
            belumMaping = (kode == null || kode.toString().trim().isEmpty());
        } catch (Exception e) {
            belumMaping = false;
        }

        if (belumMaping) {
            WarnaKhanza.warnai(c, WarnaKhanza.KURANG);
        } else {
            c.setBackground(row % 2 == 1 ? widget.TemaKhanza.ZEBRA : Color.WHITE);
            c.setForeground(WarnaKhanza.TEKS);
        }

        if (isSelected) {
            if (belumMaping) {
                // tetap merah muda supaya status "belum dimapping" tidak hilang saat dipilih
                WarnaKhanza.tandaiPilih(c, true);
            } else {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            }
        }
        return c;
    }
}
