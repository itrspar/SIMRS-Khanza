/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package fungsi;

import javax.swing.JLabel;
import java.awt.Font;
import java.awt.FontMetrics;

public class MagicHelper {

    public static int adjustFontSize(JLabel label) {
        String text = label.getText();
        if (text == null || text.isEmpty() || label.getWidth() == 0) return 12; // ukuran default aman

        int fontSize = 2; // Mulai dari ukuran kecil
        FontMetrics metrics;

        do {
            Font font = new Font("Tahoma", Font.BOLD, fontSize);
            label.setFont(font);
            metrics = label.getFontMetrics(font);
            fontSize++;
        } while (metrics.stringWidth(text) < (label.getWidth() - 100) && fontSize < 100);

        return fontSize - 1;
    }
}

