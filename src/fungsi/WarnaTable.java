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
public class WarnaTable extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        // [juli] tema: baris terpilih disorot, belang ikut TemaKhanza
        if (isSelected){
            component.setBackground(table.getSelectionBackground());
        }else if (row % 2 == 1){
            component.setBackground(widget.TemaKhanza.ZEBRA);
        }else{
            component.setBackground(table.getBackground());
        }
        return component;
    }

}
