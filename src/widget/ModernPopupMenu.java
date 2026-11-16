package widget;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Collections;
import javax.swing.Timer;
import java.util.TimerTask;

public class ModernPopupMenu extends JWindow {
    private final JPanel panel;
    private final List<ModernPopupMenu> openSubMenus = Collections.synchronizedList(new ArrayList<>());
    private final Map<JComponent, Timer> hoverTimers = new WeakHashMap<>();
    private final AtomicBoolean isClosing = new AtomicBoolean(false);
    private ModernPopupMenu parentMenu = null;
    private AWTEventListener mouseListener;

    private static final Color BACKGROUND_COLOR = new Color(250, 250, 250);
    private static final Color HOVER_COLOR = new Color(230, 240, 255);
    private static final Color BORDER_COLOR = new Color(210, 210, 210);
    private static final Color TEXT_COLOR = new Color(60, 60, 60);
    private static final Color DISABLED_COLOR = new Color(180, 180, 180);
    private static final Font MENU_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final int MENU_ITEM_HEIGHT = 32;
    private static final int MENU_WIDTH = 220;
    private static final int SUBMENU_OFFSET = 2;
    private static final int CORNER_RADIUS = 6;
    private static final int ARROW_ICON_SIZE = 5;

    public ModernPopupMenu(Window owner) {
        super(owner);
        setBackground(new Color(0, 0, 0, 0));

        panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0, 0, 0, 20));
                g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 2, CORNER_RADIUS, CORNER_RADIUS);

                g2.setColor(BACKGROUND_COLOR);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, CORNER_RADIUS, CORNER_RADIUS);

                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, CORNER_RADIUS, CORNER_RADIUS);
                g2.dispose();
            }
        };

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        setContentPane(panel);
        setFocusableWindowState(true);

        setupEscapeKeyClosing();
        setupWindowFocusHandling();
    }

    private void setupEscapeKeyClosing() {
        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        panel.getActionMap().put("close", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                safelyCloseAllMenus();
            }
        });
    }

    private void setupWindowFocusHandling() {
        addWindowFocusListener(new WindowAdapter() {
            public void windowLostFocus(WindowEvent e) {
                if (!isClosing.get()) {
                    EventQueue.invokeLater(() -> {
                        if (!isFocusOwner() && !isChildWindowFocused()) {
                            safelyCloseAllMenus();
                        }
                    });
                }
            }
        });
    }

    private boolean isChildWindowFocused() {
        for (ModernPopupMenu subMenu : openSubMenus) {
            if (subMenu.isFocusOwner()) {
                return true;
            }
        }
        return false;
    }

    public void setParentMenu(ModernPopupMenu parent) {
        this.parentMenu = parent;
    }

    public void buildMenu(List<MenuItemModel> items) {
        if (items == null) throw new IllegalArgumentException("Menu items cannot be null");

        panel.removeAll();
        closeOpenSubMenus();

        for (MenuItemModel item : items) {
            if (item.isSeparator()) {
                panel.add(createSeparator());
            } else {
                JPanel itemPanel = createMenuItemPanel(item);
                panel.add(itemPanel);
            }
        }

        panel.revalidate();
        panel.repaint();
    }

    private JPanel createMenuItemPanel(MenuItemModel item) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setOpaque(false);
        itemPanel.setMaximumSize(new Dimension(MENU_WIDTH, MENU_ITEM_HEIGHT));
        itemPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));

        JLabel label = new JLabel(item.getTitle());
        label.setFont(MENU_FONT);
        label.setForeground(item.isEnabled() ? TEXT_COLOR : DISABLED_COLOR);
        label.setIcon(item.hasChildren()
                ? new CompoundIcon(item.getIcon(), createArrowIcon())
                : item.getIcon());
        label.setIconTextGap(12);

        itemPanel.add(label, BorderLayout.CENTER);

        if (item.isEnabled()) {
            setupMenuItemHover(item, itemPanel, label);
        }

        return itemPanel;
    }

    private void setupMenuItemHover(MenuItemModel item, JPanel itemPanel, JLabel label) {
        itemPanel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (isClosing.get()) return;

                itemPanel.setOpaque(true);
                itemPanel.setBackground(HOVER_COLOR);
                itemPanel.repaint();

                closeOpenSubMenus();

                Timer timer = new Timer(150, evt -> {
                    if (item.hasChildren() && !isClosing.get()) {
                        showSubMenu(item, itemPanel);
                    }
                });
                timer.setRepeats(false);
                hoverTimers.put(itemPanel, timer);
                timer.start();
            }

            public void mouseExited(MouseEvent e) {
                Point p = SwingUtilities.convertPoint(itemPanel, e.getPoint(), panel);
                if (!panel.contains(p)) {
                    resetHoverState(itemPanel);
                }
            }

            public void mousePressed(MouseEvent e) {
                if (!item.hasChildren() && item.getAction() != null) {
                    item.getAction().actionPerformed(
                            new ActionEvent(label, ActionEvent.ACTION_PERFORMED, item.getTitle()));
                    safelyCloseAllMenus();
                }
            }
        });
    }

    private void resetHoverState(JComponent component) {
        Timer timer = hoverTimers.get(component);
        if (timer != null && timer.isRunning()) timer.stop();
        component.setOpaque(false);
        component.repaint();
    }

    private JSeparator createSeparator() {
        JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
        separator.setForeground(new Color(230, 230, 230));
        separator.setMaximumSize(new Dimension(MENU_WIDTH, 1));
        separator.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        return separator;
    }

    private void showSubMenu(MenuItemModel item, JPanel parentComponent) {
        if (isClosing.get() || item.getChildren() == null || item.getChildren().isEmpty()) return;

        ModernPopupMenu subMenu = new ModernPopupMenu(getOwner());
        subMenu.setParentMenu(this);
        subMenu.buildMenu(item.getChildren());
        subMenu.pack();

        Point loc = parentComponent.getLocationOnScreen();
        Rectangle screenBounds = getScreenBoundsAt(loc);

        int x = loc.x + parentComponent.getWidth() - SUBMENU_OFFSET;
        int y = loc.y;

        if (x + subMenu.getWidth() > screenBounds.x + screenBounds.width) {
            x = loc.x - subMenu.getWidth() + SUBMENU_OFFSET;
        }

        if (y + subMenu.getHeight() > screenBounds.y + screenBounds.height) {
            y = Math.max(screenBounds.y, screenBounds.y + screenBounds.height - subMenu.getHeight());
        }

        subMenu.setLocation(x, y);
        subMenu.setVisible(true);
        openSubMenus.add(subMenu);
    }

    private void closeOpenSubMenus() {
        synchronized (openSubMenus) {
            for (ModernPopupMenu subMenu : openSubMenus) {
                subMenu.safelyCloseAllMenus();
            }
            openSubMenus.clear();
        }
    }

    public void safelyCloseAllMenus() {
        if (isClosing.getAndSet(true)) return;

        EventQueue.invokeLater(() -> {
            try {
                hoverTimers.values().forEach(Timer::stop);
                hoverTimers.clear();

                for (Component comp : panel.getComponents()) {
                    if (comp instanceof JComponent) resetHoverState((JComponent) comp);
                }

                closeOpenSubMenus();

                if (parentMenu != null) {
                    parentMenu.safelyCloseAllMenus();
                } else {
                    dispose();
                }
            } finally {
                isClosing.set(false);
            }
        });
    }

    public void show(Component invoker, int x, int y) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> show(invoker, x, y));
            return;
        }

        pack();
        Rectangle screenBounds = getScreenBoundsAt(new Point(x, y));

        int newX = Math.max(screenBounds.x, x);
        int newY = Math.max(screenBounds.y, y);

        if (newX + getWidth() > screenBounds.x + screenBounds.width) {
            newX = screenBounds.x + screenBounds.width - getWidth();
        }
        if (newY + getHeight() > screenBounds.y + screenBounds.height) {
            newY = screenBounds.y + screenBounds.height - getHeight();
        }

        setLocation(newX, newY);
        setVisible(true);
        setupCloseListener();
    }

    private void setupCloseListener() {
        if (mouseListener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(mouseListener);
        }

        mouseListener = event -> {
            if (!(event instanceof MouseEvent)) return;
            MouseEvent me = (MouseEvent) event;
            if (me.getID() != MouseEvent.MOUSE_PRESSED) return;

            Point p = me.getLocationOnScreen();
            if (!isPointInsideAnyPopup(p)) safelyCloseAllMenus();
        };

        Toolkit.getDefaultToolkit().addAWTEventListener(mouseListener, AWTEvent.MOUSE_EVENT_MASK);
    }

    private boolean isPointInsideAnyPopup(Point p) {
        if (!isDisplayable() || !isVisible()) return false;

        Rectangle bounds = getBounds();
        bounds.setLocation(getLocationOnScreen());
        if (bounds.contains(p)) return true;

        synchronized (openSubMenus) {
            for (ModernPopupMenu subMenu : openSubMenus) {
                if (subMenu.isPointInsideAnyPopup(p)) return true;
            }
        }

        return false;
    }

    private Rectangle getScreenBoundsAt(Point p) {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for (GraphicsDevice device : ge.getScreenDevices()) {
            GraphicsConfiguration gc = device.getDefaultConfiguration();
            Rectangle bounds = gc.getBounds();
            if (bounds.contains(p)) return bounds;
        }
        return ge.getDefaultScreenDevice().getDefaultConfiguration().getBounds();
    }

    private Icon createArrowIcon() {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TEXT_COLOR);

                int[] xs = {x, x, x + ARROW_ICON_SIZE};
                int[] ys = {y, y + ARROW_ICON_SIZE, y + ARROW_ICON_SIZE / 2};
                g2.fillPolygon(xs, ys, 3);
                g2.dispose();
            }

            public int getIconWidth() { return ARROW_ICON_SIZE; }
            public int getIconHeight() { return ARROW_ICON_SIZE; }
        };
    }

    private static class CompoundIcon implements Icon {
        private final Icon base, arrow;

        public CompoundIcon(Icon base, Icon arrow) {
            this.base = base;
            this.arrow = arrow;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            if (base != null) base.paintIcon(c, g, x, y);
            int offsetX = (base != null ? base.getIconWidth() : 0) + 8;
            int offsetY = (getIconHeight() - arrow.getIconHeight()) / 2;
            arrow.paintIcon(c, g, x + offsetX, y + offsetY);
        }

        public int getIconWidth() {
            return (base != null ? base.getIconWidth() : 0) + 8 + arrow.getIconWidth();
        }

        public int getIconHeight() {
            return Math.max(base != null ? base.getIconHeight() : 0, arrow.getIconHeight());
        }
    }
}
