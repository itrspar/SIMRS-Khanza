package fungsi;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import fungsi.DisplaySelectionDialog;

public class DisplaySelection {

    public static void openInternalBrowser(Component parent, String url) {
        openInternalBrowser(parent, url, "Web Browser");
    }

    public static void openInternalBrowser(Component parent, String url, String title) {
        if (parent instanceof JFrame || parent instanceof JDialog) {
            ((Container) parent).setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] screens = ge.getScreenDevices();

            if (screens.length > 1) {
                int selectedDisplay = showDisplaySelectionDialog(parent, screens, title);
                if (selectedDisplay != -1) {
                    SwingUtilities.invokeLater(() -> createInternalBrowserWindow(url, title, selectedDisplay));
                }
            } else {
                SwingUtilities.invokeLater(() -> createInternalBrowserWindow(url, title, 0));
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error membuka browser: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (parent instanceof JFrame || parent instanceof JDialog) {
                ((Container) parent).setCursor(Cursor.getDefaultCursor());
            }
        }
    }

    private static void createInternalBrowserWindow(String url, String title, int displayIndex) {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] screens = ge.getScreenDevices();

        if (displayIndex >= 0 && displayIndex < screens.length) {
            GraphicsConfiguration gc = screens[displayIndex].getDefaultConfiguration();
            Rectangle bounds = gc.getBounds();

            JFrame browserFrame = new JFrame(gc);
            browserFrame.setTitle(title + " - Display " + (displayIndex + 1));
            browserFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            int width = (int) (bounds.width * 0.9);
            int height = (int) (bounds.height * 0.9);
            browserFrame.setSize(width, height);

            int x = bounds.x + (bounds.width - width) / 2;
            int y = bounds.y + (bounds.height - height) / 2;
            browserFrame.setLocation(x, y);

            JFXPanel fxPanel = new JFXPanel();
            browserFrame.add(fxPanel);

            browserFrame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    Platform.runLater(() -> fxPanel.setScene(null));
                }
            });

            browserFrame.setVisible(true);
            browserFrame.toFront();
            browserFrame.requestFocus();

            Platform.runLater(() -> {
                WebView webView = new WebView();
                WebEngine webEngine = webView.getEngine();
                webEngine.load(url);

                Scene scene = new Scene(webView);
                fxPanel.setScene(scene);
            });
        } else {
            JOptionPane.showMessageDialog(null, "Display index tidak valid: " + displayIndex, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int showDisplaySelectionDialog(Component parent, GraphicsDevice[] screens, String title) {
        DisplaySelectionDialog dialog = new DisplaySelectionDialog(
            (Frame) SwingUtilities.getWindowAncestor(parent), screens, title
        );
        dialog.setVisible(true);
        return dialog.getSelectedDisplay();
    }
}
