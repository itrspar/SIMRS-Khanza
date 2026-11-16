package widget;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

public class ButtonBig extends JButton {
    private static final long serialVersionUID = 1L;
    private int cornerRadius = 8;
    private Color normalColor = new Color(240, 240, 240, 10);
    private Color hoverColor = new Color(255, 220, 204);
    private transient RoundRectangle2D shape;

    public ButtonBig() {
        super();
        setDefaults();
        addMouseEffects();
    }

    private void setDefaults() {
        setForeground(new Color(50, 50, 50));
        setFont(UIManager.getFont("Button.font"));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        setBackground(normalColor);
        setOpaque(false);
    }

    private void addMouseEffects() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(hoverColor);
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(normalColor);
                    repaint();
                }
            }
        });
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (shape == null || shape.getWidth() != getWidth() || shape.getHeight() != getHeight()) {
            shape = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        }
        
        g2.setColor(getBackground());
        g2.fill(shape);
        
        super.paintComponent(g);
        
        if (isFocusOwner()) {
            g2.setColor(new Color(0, 120, 215));
            g2.draw(new RoundRectangle2D.Float(1, 1, getWidth()-2, getHeight()-2, cornerRadius, cornerRadius));
        }
        
        g2.dispose();
    }
}