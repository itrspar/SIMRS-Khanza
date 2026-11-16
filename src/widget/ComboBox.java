package widget;

import java.awt.Color;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.UIManager;

/**
 * ComboBox mengikuti tampilan sistem operasi dengan support custom background.
 * 
 * @author dosen3
 */
public final class ComboBox extends JComboBox {
    private static final long serialVersionUID = 1L;
    private boolean customBackgroundEnabled = false;
    private Color customBackground = null;
    
    public ComboBox() {
        super();
        // Tampilan (huruf, warna, sudut) diatur oleh TemaKhanza; tidak lagi memanggil setLookAndFeel di sini
        setMaximumRowCount(15);
    }
    
    /**
     * Override setBackground untuk support custom color.
     * BACKWARD COMPATIBLE - tidak mengubah behavior untuk form yang sudah ada.
     */
    @Override
    public void setBackground(Color bg) {
        super.setBackground(bg);
        
        // Simpan custom background
        this.customBackground = bg;
        
        // Cek apakah ini custom color (bukan default putih)
        Color defaultBg = new Color(255, 255, 255);
        if (bg != null && !bg.equals(defaultBg) && !bg.equals(UIManager.getColor("ComboBox.background"))) {
            this.customBackgroundEnabled = true;
            applyCustomBackground(bg);
        }
    }
    
    /**
     * Apply custom background ke semua komponen combobox.
     */
    private void applyCustomBackground(final Color bg) {
        // Set editable untuk bisa ubah background area yang terlihat
        boolean wasEditable = isEditable();
        setEditable(true);
        
        // Set background editor (area yang terlihat)
        Component editor = getEditor().getEditorComponent();
        if (editor != null) {
            editor.setBackground(bg);
            
            // Disable editing jika sebelumnya tidak editable
            if (!wasEditable && editor instanceof JTextField) {
                ((JTextField) editor).setEditable(false);
            }
        }
        
        // Set renderer untuk dropdown list
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                
                // Set background untuk item yang tidak dipilih
                if (!isSelected) {
                    label.setBackground(bg);
                }
                label.setOpaque(true);
                return label;
            }
        });
    }
    
    /**
     * Method helper untuk force custom background color.
     * Gunakan ini jika setBackground() biasa tidak bekerja.
     * 
     * @param bg Color yang diinginkan
     */
    public void forceBackground(Color bg) {
        this.customBackgroundEnabled = true;
        this.customBackground = bg;
        super.setBackground(bg);
        applyCustomBackground(bg);
    }
}