package fungsi;

import widget.MenuItemModel;
import widget.ModernPopupMenu;

import javax.swing.*;
import javax.swing.plaf.basic.BasicMenuItemUI;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class PopupMenuHelper {

    // ---- Palet tampilan popup (Usulan aman) ----
    private static final Color ITEM_FG    = new Color(0x3C, 0x3C, 0x3C);
    private static final Color DANGER_FG  = new Color(0xA3, 0x2D, 0x2D);
    private static final Color HOVER_BG   = new Color(0xE6, 0xF1, 0xFB);
    private static final Color HOVER_FG   = new Color(0x18, 0x5F, 0xA5);
    private static final Color BORDER_CLR = new Color(0xDC, 0xDC, 0xDC);
    private static final Font  ITEM_FONT  = new Font("Segoe UI", Font.PLAIN, 11);

    public static void showFromJPopupMenu(JPopupMenu popup, Component invoker, MouseEvent evt) {
        if (popup == null || invoker == null || evt == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        // Hindari tampil dua kali pada gesture yang sama (mousePressed + mouseReleased)
        if (popup.isVisible()) {
            return;
        }

        stylePopup(popup);
        installAutoClose(popup, invoker);
        popup.show(invoker, evt.getX(), evt.getY());
    }

    // =====================================================================
    // Penutupan otomatis yang andal
    // =====================================================================
    private static void installAutoClose(final JPopupMenu popup, final Component invoker) {
        // Pasang listener hanya sekali per popup
        if (Boolean.TRUE.equals(popup.getClientProperty("autoCloseInstalled"))) {
            return;
        }
        popup.putClientProperty("autoCloseInstalled", Boolean.TRUE);

        popup.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                // 1) Tutup saat klik di luar popup (mouse press di dalam aplikasi)
                final AWTEventListener mouseCloser = new AWTEventListener() {
                    @Override
                    public void eventDispatched(AWTEvent event) {
                        if (!(event instanceof MouseEvent)) return;
                        MouseEvent me = (MouseEvent) event;
                        if (me.getID() != MouseEvent.MOUSE_PRESSED) return;

                        Point p = me.getLocationOnScreen();
                        if (containsScreen(popup, p)) return;     // klik di dalam popup utama
                        if (isInsidePathPopup(p)) return;          // klik di dalam submenu
                        hide(popup);
                    }
                };
                Toolkit.getDefaultToolkit().addAWTEventListener(mouseCloser, AWTEvent.MOUSE_EVENT_MASK);
                popup.putClientProperty("mouseCloser", mouseCloser);

                // 2) Tutup saat jendela kehilangan fokus (klik ke aplikasi/jendela lain)
                Window w = SwingUtilities.getWindowAncestor(invoker);
                if (w != null) {
                    WindowFocusListener wfl = new WindowAdapter() {
                        @Override
                        public void windowLostFocus(WindowEvent we) {
                            hide(popup);
                        }
                    };
                    w.addWindowFocusListener(wfl);
                    popup.putClientProperty("focusCloser", wfl);
                    popup.putClientProperty("focusCloserWindow", w);
                }
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                cleanup(popup);
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                cleanup(popup);
            }
        });
    }

    private static void cleanup(JPopupMenu popup) {
        Object mc = popup.getClientProperty("mouseCloser");
        if (mc instanceof AWTEventListener) {
            Toolkit.getDefaultToolkit().removeAWTEventListener((AWTEventListener) mc);
        }
        popup.putClientProperty("mouseCloser", null);

        Object fc = popup.getClientProperty("focusCloser");
        Object fw = popup.getClientProperty("focusCloserWindow");
        if (fc instanceof WindowFocusListener && fw instanceof Window) {
            ((Window) fw).removeWindowFocusListener((WindowFocusListener) fc);
        }
        popup.putClientProperty("focusCloser", null);
        popup.putClientProperty("focusCloserWindow", null);
    }

    private static void hide(final JPopupMenu popup) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                popup.setVisible(false);
                MenuSelectionManager.defaultManager().clearSelectedPath();
            }
        });
    }

    private static boolean containsScreen(Component c, Point screenPt) {
        if (c == null || !c.isShowing()) return false;
        try {
            return new Rectangle(c.getLocationOnScreen(), c.getSize()).contains(screenPt);
        } catch (IllegalComponentStateException ignored) {
            return false;
        }
    }

    private static boolean isInsidePathPopup(Point screenPt) {
        MenuElement[] path = MenuSelectionManager.defaultManager().getSelectedPath();
        for (MenuElement element : path) {
            Component c = element.getComponent();
            if (c instanceof JPopupMenu && containsScreen(c, screenPt)) {
                return true;
            }
        }
        return false;
    }

    // =====================================================================
    // Styling tampilan (idempotent, hanya menyentuh popup yang diberikan)
    // =====================================================================
    private static void stylePopup(JPopupMenu popup) {
        if (Boolean.TRUE.equals(popup.getClientProperty("styled"))) {
            return;
        }
        popup.putClientProperty("styled", Boolean.TRUE);

        popup.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));

        for (Component c : popup.getComponents()) {
            styleItem(c);
        }
    }

    private static void styleItem(Component c) {
        if (c instanceof JMenu) {
            JMenu m = (JMenu) c;
            decorate(m, isDanger(m.getText()), false);
            for (Component sub : m.getMenuComponents()) {
                styleItem(sub);
            }
        } else if (c instanceof JMenuItem) {
            decorate((JMenuItem) c, isDanger(((JMenuItem) c).getText()), true);
        }
    }

    private static void decorate(JMenuItem item, boolean danger, boolean swapUI) {
        // JMenu tetap memakai UI bawaan (agar panah submenu tetap tampil);
        // JMenuItem biasa memakai UI lembut agar warna hover bisa disetel per-item.
        if (swapUI) {
            item.setUI(new SoftMenuItemUI(danger));
        }
        item.setFont(ITEM_FONT);
        item.setIconTextGap(8);
        item.setForeground(danger ? DANGER_FG : ITEM_FG);
        item.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        // Reset ukuran fixed (210x26) agar tinggi & lebar menyesuaikan font baru
        item.setPreferredSize(null);
    }

    private static boolean isDanger(String text) {
        if (text == null) return false;
        return text.toLowerCase().contains("hapus");
    }

    /** UI menu item dengan warna sorotan (hover) lembut, disetel per-item. */
    private static class SoftMenuItemUI extends BasicMenuItemUI {
        private final boolean danger;

        SoftMenuItemUI(boolean danger) {
            this.danger = danger;
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            selectionBackground = HOVER_BG;
            selectionForeground = danger ? DANGER_FG : HOVER_FG;
        }
    }

    // =====================================================================
    // API lama (tetap dipertahankan)
    // =====================================================================
    public static void showPopup(Component invoker, List<MenuItemModel> menuItems) {
        if (invoker == null || menuItems == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> showPopup(invoker, menuItems));
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(invoker);
        ModernPopupMenu menu = new ModernPopupMenu(owner);
        menu.buildMenu(menuItems);
        menu.show(invoker, 0, invoker.getHeight());
    }

    public static MenuItemModel createMenuItem(String text, Icon icon, ActionListener action) {
        return MenuItemModel.create(text, icon, action);
    }

    public static MenuItemModel createMenuWithChildren(String text, Icon icon, List<MenuItemModel> children) {
        return MenuItemModel.createWithChildren(text, icon, children);
    }

    public static MenuItemModel createSeparator() {
        return MenuItemModel.createSeparator();
    }

    public static MenuItemModel createDisabledItem(String text, Icon icon) {
        return MenuItemModel.createDisabled(text, icon);
    }
}
