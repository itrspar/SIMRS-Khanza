package widget;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.util.List;

public class MenuItemModel {
    private final String title;
    private final Icon icon;
    private final ActionListener action;
    private final List<MenuItemModel> children;
    private final boolean enabled;
    private final boolean separator;

    // Constructor made private to force use of factory methods
    private MenuItemModel(String title, Icon icon, ActionListener action, 
                        List<MenuItemModel> children, boolean enabled, boolean separator) {
        this.title = title;
        this.icon = icon;
        this.action = action;
        this.children = children;
        this.enabled = enabled;
        this.separator = separator;
    }

    // Factory method for regular menu items
    public static MenuItemModel create(String title, Icon icon, ActionListener action) {
        return new MenuItemModel(title, icon, action, null, true, false);
    }

    // Factory method for disabled items
    public static MenuItemModel createDisabled(String title, Icon icon) {
        return new MenuItemModel(title, icon, null, null, false, false);
    }

    // Factory method for submenus
    public static MenuItemModel createWithChildren(String title, Icon icon, List<MenuItemModel> children) {
        return new MenuItemModel(title, icon, null, children, true, false);
    }

    // Factory method for separators
    public static MenuItemModel createSeparator() {
        return new MenuItemModel("-", null, null, null, false, true);
    }

    // Getters
    public String getTitle() { return title; }
    public Icon getIcon() { return icon; }
    public ActionListener getAction() { return action; }
    public List<MenuItemModel> getChildren() { return children; }
    public boolean isEnabled() { return enabled; }
    public boolean isSeparator() { return separator; }
    public boolean hasChildren() { 
        return children != null && !children.isEmpty(); 
    }
}