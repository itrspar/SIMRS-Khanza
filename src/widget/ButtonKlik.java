package widget;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/**
 * Tombol modern dengan sudut melengkung dan menu popup saat diklik kiri.
 */
public class ButtonKlik extends JButton {

    private static final long serialVersionUID = 1L;

    private int cornerRadius = 12;
    private Color normalColor = Color.WHITE;
    private Color hoverColor = new Color(230, 230, 230);
    private Color oldBackground;
    private JPopupMenu popupMenu;

    public ButtonKlik() {
        super();
        setDefaults();
        setupMouseEffects();
        setupLeftClickPopup();
    }

    private void setDefaults() {
        Font font = UIManager.getFont("Button.font");
        if (font == null || "Dialog".equalsIgnoreCase(font.getName()) || font.isBold()) {
            font = new Font("Tahoma", Font.BOLD, 11);
        }
        setFont(font);
        setForeground(new Color(50, 50, 50));
        setBackground(normalColor);
        setMargin(new Insets(2, 7, 2, 7));
        setIconTextGap(4);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setPreferredSize(new Dimension(100, 35));
    }

    private void setupMouseEffects() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                oldBackground = getBackground();
                setBackground(hoverColor);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setCursor(Cursor.getDefaultCursor());
                setBackground(oldBackground != null ? oldBackground : normalColor);
                repaint();
            }
        });
    }

    private void setupLeftClickPopup() {
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && popupMenu != null) {
                    int x = getWidth(); // kanan tombol
                    int y = 0;          // sejajar atas tombol
                    popupMenu.show(ButtonKlik.this, x, y);
                }
            }
        });
    }

    // ==== Pengaturan Eksternal ====
    public void setGlassColor(Color color) {
        setBackground(color);
    }

    public void setNormalColor(Color color) {
        this.normalColor = color;
        setBackground(color);
    }

    public void setHoverColor(Color color) {
        this.hoverColor = color;
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    public void setPopupMenu(JPopupMenu menu) {
        this.popupMenu = menu;
    }

    // ==== Tampilan Tombol ====
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(isEnabled() ? getBackground() : new Color(220, 220, 220));
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius));

        super.paintComponent(g);
        g2.dispose();
    }
}
