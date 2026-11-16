package widget;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class TextArea extends JTextArea {
    private JScrollPane scrollPane;
    private int popupFontSize = 16; // Default larger font size for popup

    // penyaring ' dan \ pada ketikan pengguna (butir 1.2 Security Assessment); setText() dikecualikan
    private final fungsi.SqlGuard sqlGuard = new fungsi.SqlGuard();

    public TextArea() {
        super();
        inisialisasi();
    }

    public TextArea(String text) {
        super(text);
        inisialisasi();
    }

    public TextArea(int rows, int columns) {
        super(rows, columns);
        inisialisasi();
    }

    public TextArea(String text, int rows, int columns) {
        super(text, rows, columns);
        inisialisasi();
    }

    private void inisialisasi() {
        initComponents();
        setupKeyBindings();
        sqlGuard.pasang(this);
    }

    @Override
    public void setDocument(javax.swing.text.Document doc) {
        super.setDocument(doc);
        if (sqlGuard != null) {
            sqlGuard.pasang(this);
        }
    }

    @Override
    public void setText(String t) {
        if (sqlGuard == null) {
            super.setText(t);
            return;
        }
        sqlGuard.lewati(true);
        try {
            super.setText(t);
        } finally {
            sqlGuard.lewati(false);
        }
    }

    private void initComponents() {
        // Huruf, warna dan seleksi diatur oleh TemaKhanza
        setLineWrap(true);
        setWrapStyleWord(true);
        setMargin(new Insets(3, 5, 3, 5));
        setFocusTraversalKeysEnabled(false);

        addMouseListeners();
    }

    /** Teks petunjuk abu-abu saat area teks masih kosong. */
    public void setPlaceholder(String teks) {
        putClientProperty("JTextField.placeholderText", teks);
    }

    private void addMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { setScrollPaneBorder(TemaKhanza.AKSEN); }
            @Override public void mouseReleased(MouseEvent e) { setScrollPaneBorder(new Color(0xC5CDD3)); }
            @Override public void mouseExited(MouseEvent e) { setScrollPaneBorder(new Color(0xC5CDD3)); }
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showPopupEditor();
            }
        });
    }

    private void setupKeyBindings() {
        getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"), "insert-break");
        getActionMap().put("insert-break", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                insert("\n", getCaretPosition());
            }
        });
    }

    public JScrollPane createVerticalScrollPane() {
        if (scrollPane == null) {
            scrollPane = new JScrollPane(this);
            scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.setBorder(new LineBorder(new Color(0xC5CDD3)));
        }
        return scrollPane;
    }

    public void setScrollPane(JScrollPane scrollPane) {
        this.scrollPane = scrollPane;
    }

    private void setScrollPaneBorder(Color color) {
        if (scrollPane != null) {
            scrollPane.setBorder(new LineBorder(color));
        }
    }

    public void setPopupFontSize(int size) {
        this.popupFontSize = size;
    }

    public int getPopupFontSize() {
        return popupFontSize;
    }

    private void showPopupEditor() {
        // Get the parent window properly
        Window parentWindow = SwingUtilities.getWindowAncestor(this);

        // Create dialog with proper modality type
        JDialog dialog;
        if (parentWindow instanceof Frame) {
            dialog = new JDialog((Frame)parentWindow, "Edit Teks", true);
        } else if (parentWindow instanceof Dialog) {
            dialog = new JDialog((Dialog)parentWindow, "Edit Teks", true);
        } else {
            dialog = new JDialog((Frame)null, "Edit Teks", true);
            dialog.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
        }

        // Rest of your popup editor code remains the same...
        JTextArea popupArea = new JTextArea(getText(), 20, 50);
        popupArea.setLineWrap(true);
        popupArea.setWrapStyleWord(true);

        // Set larger font for popup
        Font currentFont = getFont();
        popupArea.setFont(new Font(currentFont.getName(), currentFont.getStyle(), popupFontSize));

        
        popupArea.setForeground(getForeground());
        popupArea.setBackground(getBackground());
        popupArea.setCaretColor(getCaretColor());

        JScrollPane popupScroll = new JScrollPane(popupArea);
        popupScroll.setBorder(BorderFactory.createEmptyBorder());

        // Create buttons with fallback to text if icons not available
        widget.Button simpan = createButton("Simpan", "/picture/3131959_checklist_marketing_pointer_target_icon.png");
        widget.Button batal = createButton("Batal", "/picture/7480662_list_check_checklist_checkmark_icon.png");

        simpan.addActionListener(e -> {
            setText(fungsi.SqlGuard.bersihkan(popupArea.getText()));
            dialog.dispose();
        });
        batal.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(simpan);
        buttonPanel.add(batal);
        buttonPanel.setBackground(getBackground());

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(getBackground());
        panel.add(popupScroll, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        
        // Add cleanup on close
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                popupArea.setText(""); // Free memory
            }
        });
        
        dialog.setVisible(true);
    }

    private widget.Button createButton(String text, String iconPath) {
        widget.Button button = new widget.Button();
        button.setText(text);
        
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
            if (icon != null) {
                button.setIcon(icon);
                button.setText(""); // Hide text if icon available
            }
        } catch (Exception e) {
            // Keep text if icon fails to load
        }
        
        button.setPreferredSize(new Dimension(100, 30));
        return button;
    }
}