/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Owner
 */
public class WarnaTableKelengkapanOperasi extends DefaultTableCellRenderer {
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        // [juli] tema: baris terpilih disorot, belang ikut TemaKhanza
        if (isSelected){
            component.setBackground(table.getSelectionBackground());
            component.setForeground(table.getSelectionForeground());
        }else if (row % 2 == 1){
            component.setBackground(widget.TemaKhanza.ZEBRA);
            component.setForeground(new Color(50,50,50));
        }else{
            component.setBackground(table.getBackground());
            component.setForeground(new Color(50,50,50));
        }
        if (column == 12){
            if(table.getValueAt(row,12).toString().equals("Lengkap")){
                component.setBackground(Color.GREEN);
                component.setForeground(Color.BLUE);
            }else if(table.getValueAt(row,12).toString().equals("Tidak Lengkap")){
                component.setBackground(Color.YELLOW);
                component.setForeground(Color.BLUE);
            }else if(table.getValueAt(row,12).toString().equals("Tidak Dikerjakan")){
                component.setBackground(new Color(210,0,0)); // [juli] merah sedikit lebih tua agar teks putih terbaca
                component.setForeground(Color.WHITE);
            }
        }
   
        return component;
    }

}
