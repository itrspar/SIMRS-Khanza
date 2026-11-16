/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package fungsi;

import fungsi.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class TabelPemeriksaanPMI extends DefaultTableCellRenderer {

    public TabelPemeriksaanPMI(JTable table) {
        // Atur header tabel saat renderer ini dipasang
        setHeaderStyle(table);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Alternating row color (zebra)
        if (!isSelected) {
            if (row % 2 == 1) {
                component.setBackground(new Color(235, 245, 255)); // biru muda
            } else {
                component.setBackground(Color.WHITE);
            }
        }

        // Ambil status dari kolom 19 (pastikan sesuai kebutuhan)
        String status = (table.getValueAt(row, 19) != null) ? table.getValueAt(row, 19).toString() : "";

        // Warna khusus berdasarkan status
        switch (status) {
            case "Belum":
                component.setBackground(new Color(255, 128, 128)); // merah muda
                break;
            case "Proses":
                component.setBackground(new Color(255, 255, 128)); // kuning muda
                break;
            case "Sudah":
                component.setBackground(new Color(0, 204, 102));   // hijau
                break;
            case "Konfirmasi":
                component.setBackground(new Color(255, 230, 128)); // kuning pucat
                break;
        }

        return component;
    }

    // Atur style header agar LAF tidak override warna
    private void setHeaderStyle(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(new Color(35, 155, 167)); // biru modern
                lbl.setForeground(Color.WHITE);             // teks putih
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 13f));
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }
        });
    }
}


