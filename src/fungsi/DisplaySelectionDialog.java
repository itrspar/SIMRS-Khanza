package fungsi;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DisplaySelectionDialog extends JDialog {
    private int selectedDisplay = -1;
    private final GraphicsDevice[] screens;

    public DisplaySelectionDialog(Frame parent, GraphicsDevice[] screens, String title) {
        super(parent, "Pilih Display - " + title, true);
        this.screens = screens;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel infoLabel = new JLabel("<html><b>Sistem mendeteksi " + screens.length + " display</b><br>"
                + "Pilih display untuk menampilkan browser internal:</html>");
        infoLabel.setFont(infoLabel.getFont().deriveFont(Font.PLAIN, 12f));
        mainPanel.add(infoLabel, BorderLayout.NORTH);

        JPanel selectionPanel = new JPanel(new GridLayout(screens.length, 1, 8, 8));
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Display yang tersedia:"));

        ButtonGroup buttonGroup = new ButtonGroup();
        JRadioButton[] radioButtons = new JRadioButton[screens.length];

        for (int i = 0; i < screens.length; i++) {
            Rectangle bounds = screens[i].getDefaultConfiguration().getBounds();
            String displayText = "<html><b>Display " + (i + 1) + "</b> - " + bounds.width + "x" + bounds.height;

            if (bounds.x != 0 || bounds.y != 0) {
                displayText += " <i>(Posisi: " + bounds.x + "," + bounds.y + ")</i>";
            } else {
                displayText += " <i>(Primary Display)</i>";
            }
            displayText += "</html>";

            radioButtons[i] = new JRadioButton(displayText);
            radioButtons[i].setActionCommand(String.valueOf(i));
            radioButtons[i].setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            buttonGroup.add(radioButtons[i]);
            selectionPanel.add(radioButtons[i]);
        }

        if (radioButtons.length > 0) {
            radioButtons[0].setSelected(true);
        }

        mainPanel.add(selectionPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        okButton.setPreferredSize(new Dimension(80, 30));
        cancelButton.setPreferredSize(new Dimension(80, 30));

        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                for (int i = 0; i < radioButtons.length; i++) {
                    if (radioButtons[i].isSelected()) {
                        selectedDisplay = i;
                        break;
                    }
                }
                dispose();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedDisplay = -1;
                dispose();
            }
        });

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
        getRootPane().setDefaultButton(okButton);
    }

    public int getSelectedDisplay() {
        return selectedDisplay;
    }
}
