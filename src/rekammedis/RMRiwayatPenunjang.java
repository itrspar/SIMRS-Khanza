/*
 * Enhanced Medical Record Interface - Java 8 Compatible
 * RMRiwayatPenunjang.java - Improved Layout Version with DICOM Support
 */
package rekammedis;

import bridging.ApiOrthanc;
import bridging.OrthancDICOM;
import fungsi.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.*;
import simrskhanza.DlgCariPasien;
import widget.Button;
import com.fasterxml.jackson.databind.JsonNode;

public final class RMRiwayatPenunjang extends JDialog {
    
    // Enhanced color scheme
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color WARNING_COLOR = new Color(230, 126, 34);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(52, 58, 64);
    private static final Color BORDER_COLOR = new Color(222, 226, 230);

    // Enhanced fonts
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 11);

    // ===== PENGATURAN (sesuaikan per RS) =====
    // Viewer DICOM di server Orthanc. RS Parindu memakai viewer custom:
    //   "/custom-viewer/dicom-viewer.html?series="
    // Khanza resmi / Orthanc standar (plugin Web Viewer):
    //   "/web-viewer/app/viewer.html?series="
    private static final String PATH_VIEWER_DICOM = "/custom-viewer/dicom-viewer.html?series=";
    // Batas tunggu Orthanc (milidetik). PACS mati = paling lama segini sekali per pencarian.
    private static final int TIMEOUT_ORTHANC_MS = 15000;
    // false = RS tidak memakai Orthanc/PACS: gambar DICOM tidak dicari sama sekali
    // (lab & bacaan radiologi tetap tampil, tanpa menunggu PACS).
    private static final boolean PAKAI_ORTHANC = true;

    // Core components
    private validasi Valid = new validasi();
    private PreparedStatement ps, ps2;
    private ResultSet rs, rs2, rs3, rs4;
    private Connection koneksi;
    private boolean dbConnected = false;
    private DlgCariPasien pasien; // [juli] dibuat saat tombol Cari Pasien diklik (dulu tiap buka dialog)
    private javax.swing.SwingWorker<Void, Void> searchWorker;

    // UI Components
    private JPanel mainPanel, headerPanel, contentPanel;
    private JEditorPane htmlDisplay;
    private JScrollPane scrollPane;
    private JTextField txtNoRM, txtNamaPasien, txtJenisKelamin, txtTanggalLahir, txtTempatLahir;
    private JTextField txtAlamat, txtGolDarah, txtAgama, txtTanggalAwal, txtTanggalAkhir, txtNoRawat;
    private JRadioButton rb5Terakhir, rbSemuaRiwayat, rbTanggal, rbNoRawat;
    private JCheckBox chkSemuaData, chkRadiologi, chkLaboratorium;
    private Button btnCari, btnPrint, btnTutup, btnCariPasien;

    public RMRiwayatPenunjang(Frame parent, boolean modal) {
        super(parent, modal);
        
        // Pastikan dialog selalu bisa ditutup meski terjadi error
        this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        // Inisialisasi koneksi DB - tangani jika gagal
        try {
            koneksi = koneksiDB.condb();
            if (koneksi != null && !koneksi.isClosed()) {
                dbConnected = true;
            }
        } catch (Exception e) {
            dbConnected = false;
            System.out.println("Warning: Koneksi database gagal: " + e.getMessage());
        }
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();

        this.setTitle("Riwayat Hasil Lab dan Radiologi"); // [juli]

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int)(screen.width * 0.9);
        int height = (int)(screen.height * 0.9);
        this.setSize(width, height);
        this.setLocationRelativeTo(null);

        this.setBackground(BACKGROUND_COLOR);
        
        // Tambahkan ESC key untuk menutup dialog
        getRootPane().registerKeyboardAction(
            new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    safeDispose();
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        // Tangani window closing event
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                safeDispose();
            }
        });

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                initializeDefaults();
                if (!dbConnected) {
                    showDbConnectionError();
                }
            }
        });
    }

    /**
     * Menutup dialog dengan aman - membatalkan worker yang sedang berjalan terlebih dahulu
     */
    private void safeDispose() {
        // Batalkan search worker jika sedang berjalan
        if (searchWorker != null && !searchWorker.isDone()) {
            searchWorker.cancel(true);
        }
        // Kembalikan cursor ke normal
        setCursor(Cursor.getDefaultCursor());
        dispose();
    }
    
    /**
     * Tampilkan pesan error koneksi DB di area HTML dan notifikasi ringan
     */
    private void showDbConnectionError() {
        if (htmlDisplay != null) {
            htmlDisplay.setText("<html><body style='font-family: Segoe UI; padding: 30px; text-align: center;'>" +
                "<div style='background:#fff3cd; border:2px solid #ffc107; border-radius:10px; padding:30px;'>" +
                "<h2 style='color:#856404;'>⚠️ Koneksi Database Terputus</h2>" +
                "<p style='color:#6c757d; font-size:14px;'>Aplikasi tidak dapat terhubung ke database saat ini.<br>" +
                "Silakan periksa koneksi jaringan atau hubungi administrator sistem.</p>" +
                "<p style='color:#6c757d; font-size:12px;'>Anda tetap dapat menutup jendela ini dengan tombol <strong>Tutup</strong> atau tekan <strong>ESC</strong>.</p>" +
                "</div></body></html>");
        }
        // Nonaktifkan tombol yang butuh koneksi
        if (btnCari != null) btnCari.setEnabled(false);
        if (btnCariPasien != null) btnCariPasien.setEnabled(false);
        if (btnPrint != null) btnPrint.setEnabled(false);
    }
    
    /**
     * Cek dan reconnect jika koneksi DB terputus
     */
    private boolean ensureDbConnected() {
        try {
            if (koneksi == null || koneksi.isClosed()) {
                koneksi = koneksiDB.condb();
                dbConnected = koneksi != null && !koneksi.isClosed();
            }
            return dbConnected;
        } catch (Exception e) {
            dbConnected = false;
            return false;
        }
    }

    private void initializeComponents() {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        headerPanel = createHeaderPanel();
        contentPanel = createContentPanel();
        
        initializePatientFields();
    }

    private void initializePatientFields() {
        txtNoRM = createStyledTextField(10);
        txtNamaPasien = createStyledTextField(20);
        txtJenisKelamin = createStyledTextField(10);
        txtTanggalLahir = createStyledTextField(12);
        txtTempatLahir = createStyledTextField(15);
        txtAlamat = createStyledTextField(30);
        txtGolDarah = createStyledTextField(5);
        txtAgama = createStyledTextField(10);
        
        txtNamaPasien.setEditable(false);
        txtJenisKelamin.setEditable(false);
        txtTanggalLahir.setEditable(false);
        txtTempatLahir.setEditable(false);
        txtAlamat.setEditable(false);
        txtGolDarah.setEditable(false);
        txtAgama.setEditable(false);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        
        JLabel titleLabel = new JLabel("RIWAYAT HASIL LAB DAN RADIOLOGI", SwingConstants.CENTER); // [juli]
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Sistem Informasi Rekam Medis", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(255, 255, 255, 180));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PRIMARY_COLOR);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        panel.add(titlePanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(createCardBorder("Hasil Lab dan Radiologi")); // [juli]
        
        htmlDisplay = new JEditorPane();
        htmlDisplay.setContentType("text/html");
        htmlDisplay.setEditable(false);
        htmlDisplay.setBackground(Color.WHITE);
        htmlDisplay.setFocusable(true);
        
        HTMLEditorKit kit = new HTMLEditorKit();
        htmlDisplay.setEditorKit(kit);
        
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(getEnhancedCSS());
        
        scrollPane = new JScrollPane(htmlDisplay);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getVerticalScrollBar().setBlockIncrement(50);
        
        scrollPane.addMouseWheelListener(new MouseWheelListener() {
            public void mouseWheelMoved(MouseWheelEvent e) {
                JScrollBar vbar = scrollPane.getVerticalScrollBar();
                int scrollAmount = e.getUnitsToScroll() * 15;
                vbar.setValue(vbar.getValue() + scrollAmount);
            }
        });
        
        htmlDisplay.setText(getWelcomeMessage());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private String getWelcomeMessage() {
        return "<html><body style='font-family: Segoe UI; padding: 30px; text-align: center;'>" +
               "<div style='background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%); " +
               "padding: 40px; border-radius: 10px; border: 2px dashed #dee2e6;'>" +
               "<h2 style='color: #495057; margin-bottom: 15px;'>📋 Riwayat Hasil Lab dan Radiologi</h2>" +
               "<p style='color: #6c757d; font-size: 14px; line-height: 1.6;'>" +
               "Masukkan <strong>No. Rekam Medis</strong> pasien di panel pencarian bawah<br>" +
               "atau gunakan tombol <strong>Cari Pasien</strong> untuk memulai.<br><br>" +
               "📬 <em>Radiologi</em> • 🧪 <em>Laboratorium</em><br><br>" +
               "<small style='color: #868e96;'>Identitas pasien akan muncul di sini setelah data ditemukan</small>" +
               "</p>" +
               "</div></body></html>";
    }

    private void setupLayout() {
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerSection = new JPanel(new BorderLayout(10, 10));
        centerSection.setBackground(BACKGROUND_COLOR);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        centerSection.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = createCombinedSearchFilterPanel();
        centerSection.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(centerSection, BorderLayout.CENTER);
        this.add(mainPanel);
        
        setupMouseWheelListenerRecursive(this.getContentPane());
    }
    
    private void setupMouseWheelListenerRecursive(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) comp;
                setupMouseWheelForScrollPane(sp);
            }
            if (comp instanceof Container) {
                setupMouseWheelListenerRecursive((Container) comp);
            }
        }
    }
    
    private void setupMouseWheelForScrollPane(JScrollPane sp) {
        setupMouseWheelToAllComponents(sp, sp);
    }
    
    private void setupMouseWheelToAllComponents(Component comp, JScrollPane targetScrollPane) {
        if (comp instanceof Container) {
            Container container = (Container) comp;
            for (Component child : container.getComponents()) {
                addMouseWheelListener(child, targetScrollPane);
                setupMouseWheelToAllComponents(child, targetScrollPane);
            }
        } else {
            addMouseWheelListener(comp, targetScrollPane);
        }
    }
    
    private void addMouseWheelListener(Component comp, JScrollPane targetScrollPane) {
        comp.addMouseWheelListener(new MouseWheelListener() {
            public void mouseWheelMoved(MouseWheelEvent e) {
                JScrollBar vbar = targetScrollPane.getVerticalScrollBar();
                int scrollAmount = e.getUnitsToScroll() * 15;
                vbar.setValue(vbar.getValue() + scrollAmount);
            }
        });
    }

    private JPanel createCombinedSearchFilterPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBackground(CARD_BACKGROUND);
        wrapperPanel.setBorder(createCardBorder("Pencarian & Filter"));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        gbc.gridx = 0;

        panel.add(createCompactLabel("No.RM:"), gbc);
        gbc.gridx++;
        panel.add(txtNoRM, gbc);
        gbc.gridx++;

        btnCariPasien = new Button();
        btnCariPasien.setText("Cari Pasien");
        btnCariPasien.setBackground(PRIMARY_COLOR);
        btnCariPasien.setForeground(Color.BLACK);
        btnCariPasien.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnCariPasien.setPreferredSize(new Dimension(80, 26));
        panel.add(btnCariPasien, gbc);
        gbc.gridx++;

        ButtonGroup searchGroup = new ButtonGroup();
        rb5Terakhir = createCompactRadioButton("5 Terakhir", true);
        rbSemuaRiwayat = createCompactRadioButton("Semua", false);
        rbTanggal = createCompactRadioButton("Tanggal:", false);
        rbNoRawat = createCompactRadioButton("No.Rawat:", false);

        searchGroup.add(rb5Terakhir);
        searchGroup.add(rbSemuaRiwayat);
        searchGroup.add(rbTanggal);
        searchGroup.add(rbNoRawat);

        panel.add(rb5Terakhir, gbc); gbc.gridx++;
        panel.add(rbSemuaRiwayat, gbc); gbc.gridx++;
        panel.add(rbTanggal, gbc); gbc.gridx++;

        txtTanggalAwal = createCompactTextField(8);
        panel.add(txtTanggalAwal, gbc); gbc.gridx++;
        panel.add(createCompactLabel("s.d"), gbc); gbc.gridx++;
        txtTanggalAkhir = createCompactTextField(8);
        panel.add(txtTanggalAkhir, gbc); gbc.gridx++;
        panel.add(rbNoRawat, gbc); gbc.gridx++;
        txtNoRawat = createCompactTextField(12);
        panel.add(txtNoRawat, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        filterRow.setBackground(CARD_BACKGROUND);

        chkSemuaData = createCompactCheckBox("Semua", true);
        chkRadiologi = createCompactCheckBox("Radiologi", true);
        chkLaboratorium = createCompactCheckBox("Lab", true);

        btnCari = new Button();
        btnCari.setText("Cari Data");
        btnCari.setBackground(SUCCESS_COLOR);
        btnCari.setForeground(Color.BLACK);
        btnCari.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnCari.setPreferredSize(new Dimension(70, 26));

        btnPrint = new Button();
        btnPrint.setText("Cetak");
        btnPrint.setBackground(WARNING_COLOR);
        btnPrint.setForeground(Color.BLACK);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnPrint.setPreferredSize(new Dimension(60, 26));

        btnTutup = new Button();
        btnTutup.setText("Tutup");
        btnTutup.setBackground(DANGER_COLOR);
        btnTutup.setForeground(Color.BLACK);
        btnTutup.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnTutup.setPreferredSize(new Dimension(60, 26));

        filterRow.add(createCompactLabel("Filter:"));
        filterRow.add(chkSemuaData);
        filterRow.add(chkRadiologi);
        filterRow.add(chkLaboratorium);
        filterRow.add(createCompactSeparator());
        filterRow.add(btnCari);
        filterRow.add(btnPrint);
        filterRow.add(btnTutup);

        panel.add(filterRow, gbc);
        wrapperPanel.add(panel, BorderLayout.CENTER);
        return wrapperPanel;
    }

    private void setupEventHandlers() {
        btnCariPasien.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                openPatientSearch();
            }
        });
        
        btnCari.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
        
        btnPrint.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                printReport();
            }
        });
        
        btnTutup.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        chkSemuaData.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                boolean selected = chkSemuaData.isSelected();
                chkRadiologi.setSelected(selected);
                chkLaboratorium.setSelected(selected);
            }
        });
        
        txtNoRM.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loadPatientData();
                }
            }
        });
        
        htmlDisplay.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                JScrollBar vbar = scrollPane.getVerticalScrollBar();
                if (e.getKeyCode() == KeyEvent.VK_UP) {
                    vbar.setValue(vbar.getValue() - 50);
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    vbar.setValue(vbar.getValue() + 50);
                } else if (e.getKeyCode() == KeyEvent.VK_PAGE_UP) {
                    vbar.setValue(vbar.getValue() - vbar.getBlockIncrement(-1));
                } else if (e.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
                    vbar.setValue(vbar.getValue() + vbar.getBlockIncrement(1));
                }
            }
        });
        
        // Add hyperlink listener untuk handle tombol DICOM
        htmlDisplay.addHyperlinkListener(new javax.swing.event.HyperlinkListener() {
            public void hyperlinkUpdate(javax.swing.event.HyperlinkEvent e) {
                if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                    String desc = e.getDescription();
                    if (desc.startsWith("dicom:")) {
                        handleDicomView(desc);
                    }
                }
            }
        });
    }

    private void setupPatientSelectionHandler() {
        pasien.addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                handlePatientSelection();
            }
        });
    }

    private void handlePatientSelection() {
        if (pasien.getTable().getSelectedRow() != -1) {
            int row = pasien.getTable().getSelectedRow();
            
            txtNoRM.setText(pasien.getTable().getValueAt(row, 0).toString());
            txtNamaPasien.setText(pasien.getTable().getValueAt(row, 1).toString());
            txtJenisKelamin.setText(pasien.getTable().getValueAt(row, 3).toString());
            txtTempatLahir.setText(pasien.getTable().getValueAt(row, 4).toString());
            txtTanggalLahir.setText(pasien.getTable().getValueAt(row, 5).toString());
            txtAlamat.setText(pasien.getTable().getValueAt(row, 7).toString());
            txtGolDarah.setText(pasien.getTable().getValueAt(row, 8).toString());
            txtAgama.setText(pasien.getTable().getValueAt(row, 11).toString());
            
            txtNoRM.requestFocus();
        }
    }

    private void initializeDefaults() {
        java.util.Date now = new java.util.Date();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(now);
        
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        txtTanggalAkhir.setText(sdf.format(now));
        
        cal.add(java.util.Calendar.DAY_OF_MONTH, -30);
        txtTanggalAwal.setText(sdf.format(cal.getTime()));
        
        htmlDisplay.setText(getWelcomeMessage());
    }

    // Helper methods for creating styled components
    private JTextField createStyledTextField(int columns) {
        JTextField field = new widget.TextBox();
        field.setColumns(columns); // [juli] konstruktor TextBox(int) tak ada di Khanza resmi
        field.setFont(BODY_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)
        ));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_PRIMARY);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 20));
        return field;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JRadioButton createCompactRadioButton(String text, boolean selected) {
        JRadioButton radio = new JRadioButton(text, selected);
        radio.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        radio.setBackground(CARD_BACKGROUND);
        radio.setForeground(TEXT_PRIMARY);
        return radio;
    }

    private JTextField createCompactTextField(int columns) {
        JTextField field = new widget.TextBox();
        field.setColumns(columns); // [juli] konstruktor TextBox(int) tak ada di Khanza resmi
        field.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)
        ));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_PRIMARY);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 22));
        return field;
    }   
    
    private JPanel createCompactSeparator() {
        JPanel separator = new JPanel();
        separator.setBackground(BORDER_COLOR);
        separator.setPreferredSize(new Dimension(1, 16));
        return separator;
    }

    private JLabel createCompactLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JCheckBox createCompactCheckBox(String text, boolean selected) {
        JCheckBox checkbox = new JCheckBox(text, selected);
        checkbox.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        checkbox.setBackground(CARD_BACKGROUND);
        checkbox.setForeground(TEXT_PRIMARY);
        return checkbox;
    }

    private TitledBorder createCardBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 15, 15, 15)
            ),
            title
        );
        border.setTitleFont(HEADER_FONT);
        border.setTitleColor(PRIMARY_COLOR);
        return border;
    }

    // Core functionality methods
    private void openPatientSearch() {
        try {
            if (hasPatientAccess()) {
                if (pasien == null) {
                    pasien = new DlgCariPasien(null, true);
                    setupPatientSelectionHandler();
                }
                pasien.isCek();
                pasien.emptTeks();
                pasien.setSize(this.getWidth() - 20, this.getHeight() - 20);
                pasien.setLocationRelativeTo(this);
                pasien.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Anda tidak memiliki akses untuk mencari data pasien!", 
                    "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error membuka pencarian pasien: " + e.getMessage());
        }
    }

    private boolean hasPatientAccess() {
        try {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void loadPatientData() {
        if (!ensureDbConnected()) {
            JOptionPane.showMessageDialog(this,
                "Tidak dapat memuat data pasien: koneksi database terputus.",
                "Koneksi Database Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String query = "SELECT p.no_rkm_medis, p.nm_pasien, p.jk, p.tmp_lahir, p.tgl_lahir, " +
                          "p.agama, bp.nama_bahasa, cf.nama_cacat, p.gol_darah, p.nm_ibu, " +
                          "p.stts_nikah, p.pnd, " +
                          "CONCAT(p.alamat, ', ', kel.nm_kel, ', ', kec.nm_kec, ', ', kab.nm_kab) as alamat " +
                          "FROM pasien p " +
                          "INNER JOIN bahasa_pasien bp ON bp.id = p.bahasa_pasien " +
                          "INNER JOIN cacat_fisik cf ON cf.id = p.cacat_fisik " +
                          "INNER JOIN kelurahan kel ON p.kd_kel = kel.kd_kel " +
                          "INNER JOIN kecamatan kec ON p.kd_kec = kec.kd_kec " +
                          "INNER JOIN kabupaten kab ON p.kd_kab = kab.kd_kab " +
                          "WHERE p.no_rkm_medis = ?";
            
            ps = koneksi.prepareStatement(query);
            ps.setString(1, txtNoRM.getText().trim());
            rs = ps.executeQuery();
            
            if (rs.next()) {
                populatePatientFields(rs);
            } else {
                clearPatientFields();
                JOptionPane.showMessageDialog(this, 
                    "Data pasien dengan No. RM " + txtNoRM.getText() + " tidak ditemukan!", 
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error memuat data pasien: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            closeResources();
        }
    }

    private void populatePatientFields(ResultSet rs) throws SQLException {
        txtNoRM.setText(rs.getString("no_rkm_medis"));
        txtNamaPasien.setText(rs.getString("nm_pasien"));
        txtJenisKelamin.setText(rs.getString("jk").equals("L") ? "Laki-laki" : "Perempuan");
        txtTempatLahir.setText(rs.getString("tmp_lahir"));
        txtTanggalLahir.setText(rs.getString("tgl_lahir"));
        txtAlamat.setText(rs.getString("alamat"));
        txtGolDarah.setText(rs.getString("gol_darah"));
        txtAgama.setText(rs.getString("agama"));
    }

    private void clearPatientFields() {
        txtNamaPasien.setText("");
        txtJenisKelamin.setText("");
        txtTempatLahir.setText("");
        txtTanggalLahir.setText("");
        txtAlamat.setText("");
        txtGolDarah.setText("");
        txtAgama.setText("");
    }

    private void performSearch() {
        if (!validateInput()) return;
        
        if (!ensureDbConnected()) {
            showDbConnectionError();
            JOptionPane.showMessageDialog(this,
                "Tidak dapat melakukan pencarian: koneksi database terputus.\nSilakan periksa koneksi dan coba lagi.",
                "Koneksi Database Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (txtNamaPasien.getText().trim().isEmpty()) {
            loadPatientData();
            if (txtNamaPasien.getText().trim().isEmpty()) return;
        }
        
        // Batalkan search sebelumnya jika masih berjalan
        if (searchWorker != null && !searchWorker.isDone()) {
            searchWorker.cancel(true);
        }
        
        showLoadingMessage();
        // Nonaktifkan tombol saat loading
        btnCari.setEnabled(false);
        btnPrint.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        searchWorker = new javax.swing.SwingWorker<Void, Void>() {
            private String resultHtml;
            
            @Override
            protected Void doInBackground() throws Exception {
                StringBuilder html = new StringBuilder();
                html.append("<html><head><style>").append(getEnhancedCSS()).append("</style></head><body>");
                
                html.append("<div class='header-section'>")
                    .append("<h2>RIWAYAT HASIL LAB DAN RADIOLOGI</h2>") // [juli]
                    .append("<p class='subtitle'>Sistem Informasi Rekam Medis</p>")
                    .append("</div>");
                
                html.append("<div class='patient-card'>")
                    .append("<table class='patient-info'>")
                    .append("<tr><td class='label'>No. Rekam Medis:</td><td>").append(safeString(txtNoRM.getText())).append("</td>")
                    .append("<td class='label'>Nama Pasien:</td><td>").append(safeString(txtNamaPasien.getText())).append("</td></tr>")
                    .append("<tr><td class='label'>Jenis Kelamin:</td><td>").append(safeString(txtJenisKelamin.getText())).append("</td>")
                    .append("<td class='label'>Tanggal Lahir:</td><td>").append(safeString(txtTanggalLahir.getText())).append("</td></tr>")
                    .append("<tr><td class='label'>Alamat:</td><td colspan='3'>").append(safeString(txtAlamat.getText())).append("</td></tr>")
                    .append("</table>")
                    .append("</div>");
                
                if (!isCancelled()) {
                    generateMedicalRecords(html);
                }
                
                html.append("</body></html>");
                resultHtml = html.toString();
                return null;
            }
            
            @Override
            protected void done() {
                // Pulihkan UI terlepas dari hasil
                setCursor(Cursor.getDefaultCursor());
                btnCari.setEnabled(true);
                btnPrint.setEnabled(true);
                
                if (isCancelled()) return;
                
                try {
                    get(); // rethrow exception jika ada
                    htmlDisplay.setText(resultHtml);
                    htmlDisplay.setCaretPosition(0);
                } catch (java.util.concurrent.CancellationException ex) {
                    // Normal jika di-cancel
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    htmlDisplay.setText("<html><body><div class='error'>Error: " + 
                        escapeHtml(cause.getMessage()) + "</div></body></html>");
                    JOptionPane.showMessageDialog(RMRiwayatPenunjang.this,
                        "Terjadi kesalahan saat memuat data:\n" + cause.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        searchWorker.execute();
    }

    private boolean validateInput() {
        if (txtNoRM.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No. RM pasien harus diisi!", 
                                        "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNoRM.requestFocus();
            return false;
        }
        
        if (rbTanggal.isSelected()) {
            if (txtTanggalAwal.getText().trim().isEmpty() || txtTanggalAkhir.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Tanggal awal dan akhir harus diisi untuk pencarian berdasarkan tanggal!", 
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        
        if (rbNoRawat.isSelected()) {
            if (txtNoRawat.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No. Rawat harus diisi untuk pencarian berdasarkan nomor rawat!", 
                    "Validasi", JOptionPane.WARNING_MESSAGE);
                txtNoRawat.requestFocus();
                return false;
            }
        }
        
        return true;
    }

    private void showLoadingMessage() {
        htmlDisplay.setText("<html><body><div style='text-align: center; padding: 50px; font-family: Segoe UI;'>" +
                           "<h3 style='color: #2980b9;'>Memuat data riwayat lab dan radiologi...</h3>" +
                           "<p>Mohon tunggu sebentar...</p></div></body></html>");
    }

    // [juli] Optimasi: kunjungan diambil sekali (flag lab/rad lewat EXISTS), Orthanc
    // dipanggil SEKALI per pencarian untuk seluruh rentang tanggal lalu dikelompokkan
    // per StudyDate, noorder USG diambil sekali per pasien. Dulu: 2 COUNT + 2 panggilan
    // Orthanc (timeout 30 dtk + popup bila PACS mati) untuk SETIAP kunjungan.
    private static final class Kunjungan {
        String noRawat, tglRegistrasi, jamReg, nmPoli, nmDokter, pngJawab;
        boolean adaLab, adaRad;
    }

    // Konteks satu pencarian (diisi di thread worker)
    private java.util.Map<String, java.util.List<JsonNode>> studyPerTanggal = new java.util.HashMap<>();
    private java.util.Map<String, java.util.List<String>> noOrderUSGPerRawat = new java.util.HashMap<>();

    private void generateMedicalRecords(StringBuilder html) {
        if (!ensureDbConnected()) {
            html.append("<div class='no-data' style='background:#fff3cd; border-color:#ffc107;'>")
                .append("<p style='color:#856404;'>⚠️ <strong>Koneksi database tidak tersedia.</strong><br>")
                .append("Data tidak dapat ditampilkan. Silakan periksa koneksi dan coba lagi.</p>")
                .append("</div>");
            return;
        }

        boolean pilihRad = chkRadiologi.isSelected();
        boolean pilihLab = chkLaboratorium.isSelected();
        boolean limaTerakhir = rb5Terakhir.isSelected();
        String noRM = txtNoRM.getText().trim();

        try {
            java.util.List<Kunjungan> kandidat = ambilKunjungan(noRM);

            studyPerTanggal = new java.util.HashMap<>();
            noOrderUSGPerRawat = new java.util.HashMap<>();
            if (PAKAI_ORTHANC && pilihRad && !kandidat.isEmpty()) {
                noOrderUSGPerRawat = ambilNoOrderUSG(noRM);
                // kandidat terurut tanggal DESC → rentang = elemen terakhir .. pertama
                String tglAwal  = kandidat.get(kandidat.size() - 1).tglRegistrasi.replaceAll("-", "");
                String tglAkhir = kandidat.get(0).tglRegistrasi.replaceAll("-", "");
                try {
                    studyPerTanggal = ambilStudyOrthanc(noRM, tglAwal, tglAkhir);
                } catch (Exception pacsEx) {
                    System.out.println("Info: PACS tidak tersedia: " + pacsEx.getMessage());
                    html.append("<div class='dicom-warning'>")
                        .append("<p class='warning-text'><strong>⚠️ Server PACS Tidak Tersedia</strong>")
                        .append("Data gambar DICOM tidak dapat ditampilkan saat ini. Hasil lab &amp; bacaan radiologi tetap ditampilkan.</p>")
                        .append("</div>");
                }
            }

            int visitCount = 1;
            for (Kunjungan k : kandidat) {
                // Cek apakah worker di-cancel
                if (searchWorker != null && searchWorker.isCancelled()) {
                    return;
                }

                // Tampilkan kunjungan jika ada data radiologi atau laboratorium yang dipilih
                if ((pilihRad && (k.adaRad || adaDicom(k))) || (pilihLab && k.adaLab)) {
                    generateVisitSection(html, k, visitCount);
                    visitCount++;
                    // "5 Terakhir" = 5 kunjungan terakhir yang PUNYA hasil penunjang
                    if (limaTerakhir && visitCount > 5) break;
                }
            }

            if (visitCount == 1) {
                // Tidak ada data - pesan informatif berdasarkan filter yang dipilih
                String filterInfo = "";
                if (!pilihRad && !pilihLab) {
                    filterInfo = "Tidak ada filter data yang dipilih.";
                } else {
                    StringBuilder filters = new StringBuilder();
                    if (pilihRad) filters.append("Radiologi");
                    if (pilihLab) {
                        if (filters.length() > 0) filters.append(", ");
                        filters.append("Laboratorium");
                    }
                    filterInfo = "Tidak ditemukan data " + filters.toString() + " untuk kriteria pencarian yang dipilih.";
                }
                html.append("<div class='no-data'>")
                    .append("<p>📭 <strong>").append(filterInfo).append("</strong></p>")
                    .append("<p style='font-size:12px; color:#adb5bd;'>Coba ubah filter atau rentang tanggal pencarian.</p>")
                    .append("</div>");
            }

        } catch (Exception e) {
            html.append("<div class='no-data' style='background:#fadbd8; border-color:#e74c3c;'>")
                .append("<p style='color:#c0392b;'>❌ <strong>Gagal memuat data:</strong><br>")
                .append(escapeHtml(e.getMessage())).append("</p>")
                .append("</div>");
        }
    }

    /** Kunjungan pasien sesuai kriteria, terbaru dulu, sekaligus flag ada lab / radiologi. */
    private java.util.List<Kunjungan> ambilKunjungan(String noRM) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT reg_periksa.no_rawat, reg_periksa.tgl_registrasi, reg_periksa.jam_reg, " +
            "dokter.nm_dokter, poliklinik.nm_poli, penjab.png_jawab, " +
            "EXISTS(SELECT 1 FROM periksa_lab pl WHERE pl.no_rawat = reg_periksa.no_rawat AND pl.kategori <> 'PA') AS ada_lab, " +
            "EXISTS(SELECT 1 FROM periksa_radiologi pr WHERE pr.no_rawat = reg_periksa.no_rawat) AS ada_rad " +
            "FROM reg_periksa " +
            "INNER JOIN dokter ON reg_periksa.kd_dokter = dokter.kd_dokter " +
            "INNER JOIN poliklinik ON reg_periksa.kd_poli = poliklinik.kd_poli " +
            "INNER JOIN penjab ON reg_periksa.kd_pj = penjab.kd_pj " +
            "WHERE reg_periksa.stts <> 'Batal' AND reg_periksa.no_rkm_medis = ?");
        if (rbTanggal.isSelected()) {
            sql.append(" AND reg_periksa.tgl_registrasi BETWEEN ? AND ?");
        } else if (rbNoRawat.isSelected()) {
            sql.append(" AND reg_periksa.no_rawat = ?");
        }
        sql.append(" ORDER BY reg_periksa.tgl_registrasi DESC, reg_periksa.jam_reg DESC");

        java.util.List<Kunjungan> hasil = new java.util.ArrayList<>();
        try (PreparedStatement psK = koneksi.prepareStatement(sql.toString())) {
            int i = 1;
            psK.setString(i++, noRM);
            if (rbTanggal.isSelected()) {
                psK.setString(i++, txtTanggalAwal.getText());
                psK.setString(i++, txtTanggalAkhir.getText());
            } else if (rbNoRawat.isSelected()) {
                psK.setString(i++, txtNoRawat.getText().trim());
            }
            try (ResultSet rsK = psK.executeQuery()) {
                while (rsK.next()) {
                    Kunjungan k = new Kunjungan();
                    k.noRawat = rsK.getString("no_rawat");
                    k.tglRegistrasi = rsK.getString("tgl_registrasi");
                    k.jamReg = rsK.getString("jam_reg");
                    k.nmDokter = rsK.getString("nm_dokter");
                    k.nmPoli = rsK.getString("nm_poli");
                    k.pngJawab = rsK.getString("png_jawab");
                    k.adaLab = rsK.getBoolean("ada_lab");
                    k.adaRad = rsK.getBoolean("ada_rad");
                    hasil.add(k);
                }
            }
        }
        return hasil;
    }

    /** Semua noorder USG milik pasien (sekali query), dikelompokkan per no_rawat. */
    private java.util.Map<String, java.util.List<String>> ambilNoOrderUSG(String noRM) {
        java.util.Map<String, java.util.List<String>> peta = new java.util.HashMap<>();
        try (PreparedStatement psU = koneksi.prepareStatement(
                "SELECT u.no_rawat, u.noorder FROM pengiriman_orthanc_usg u " +
                "INNER JOIN reg_periksa r ON r.no_rawat = u.no_rawat WHERE r.no_rkm_medis = ?")) {
            psU.setString(1, noRM);
            try (ResultSet rsU = psU.executeQuery()) {
                while (rsU.next()) {
                    peta.computeIfAbsent(rsU.getString("no_rawat"), x -> new java.util.ArrayList<>())
                        .add(rsU.getString("noorder"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error ambilNoOrderUSG: " + e);
        }
        return peta;
    }

    /**
     * Satu panggilan /tools/find untuk seluruh rentang tanggal; hasil dikelompokkan per
     * StudyDate (yyyyMMdd). Tidak memakai ApiOrthanc.AmbilSeries karena method itu
     * menelan galat dan memunculkan popup (dari thread worker). Memakai HttpURLConnection
     * standar (tanpa method khusus juli) supaya modul bisa dipakai di Khanza RS lain.
     * Melempar exception bila PACS tak terjangkau.
     */
    private java.util.Map<String, java.util.List<JsonNode>> ambilStudyOrthanc(String noRM, String tglAwal, String tglAkhir) throws Exception {
        String body = "{\"Level\":\"Study\",\"Expand\":true,\"Query\":{"
                + "\"StudyDate\":\"" + tglAwal + "-" + tglAkhir + "\","
                + "\"PatientID\":\"" + noRM.replace("\\", "").replace("\"", "") + "\"}}";
        java.net.HttpURLConnection con = (java.net.HttpURLConnection) new java.net.URL(
                koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/tools/find").openConnection();
        if (con instanceof javax.net.ssl.HttpsURLConnection) {
            percayaSemuaSertifikat((javax.net.ssl.HttpsURLConnection) con); // Orthanc https sertifikat sendiri
        }
        con.setConnectTimeout(TIMEOUT_ORTHANC_MS);
        con.setReadTimeout(TIMEOUT_ORTHANC_MS);
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/json");
        con.setRequestProperty("Authorization", "Basic " + new ApiOrthanc().Auth());
        String res;
        try {
            try (OutputStream os = con.getOutputStream()) {
                os.write(body.getBytes("UTF-8"));
            }
            if (con.getResponseCode() >= 300) {
                throw new IOException("Orthanc HTTP " + con.getResponseCode());
            }
            try (InputStream in = con.getInputStream()) {
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                byte[] b = new byte[8192];
                int n;
                while ((n = in.read(b)) > 0) buf.write(b, 0, n);
                res = buf.toString("UTF-8");
            }
        } finally {
            con.disconnect();
        }

        java.util.Map<String, java.util.List<JsonNode>> peta = new java.util.HashMap<>();
        JsonNode arr = new com.fasterxml.jackson.databind.ObjectMapper().readTree(res);
        if (arr != null && arr.isArray()) {
            for (JsonNode study : arr) {
                String tgl = study.path("MainDicomTags").path("StudyDate").asText();
                peta.computeIfAbsent(tgl, x -> new java.util.ArrayList<>()).add(study);
            }
        }
        return peta;
    }

    private static void percayaSemuaSertifikat(javax.net.ssl.HttpsURLConnection con) throws Exception {
        javax.net.ssl.TrustManager[] tm = { new javax.net.ssl.X509TrustManager() {
            public java.security.cert.X509Certificate[] getAcceptedIssuers() { return new java.security.cert.X509Certificate[0]; }
            public void checkClientTrusted(java.security.cert.X509Certificate[] c, String a) {}
            public void checkServerTrusted(java.security.cert.X509Certificate[] c, String a) {}
        }};
        javax.net.ssl.SSLContext ctx = javax.net.ssl.SSLContext.getInstance("TLS");
        ctx.init(null, tm, new java.security.SecureRandom());
        con.setSSLSocketFactory(ctx.getSocketFactory());
        con.setHostnameVerifier((h, s) -> true);
    }

    private java.util.List<JsonNode> studyKunjungan(Kunjungan k) {
        java.util.List<JsonNode> daftar = studyPerTanggal.get(k.tglRegistrasi.replaceAll("-", ""));
        return daftar == null ? java.util.Collections.<JsonNode>emptyList() : daftar;
    }

    /** Logika sama dengan hasDicomData lama, tanpa panggilan jaringan/DB. */
    private boolean adaDicom(Kunjungan k) {
        java.util.List<JsonNode> studies = studyKunjungan(k);
        if (studies.isEmpty()) return false;
        java.util.List<String> daftarNoOrder = noOrderUSGPerRawat.get(k.noRawat);
        if (daftarNoOrder == null || daftarNoOrder.isEmpty()) return true; // data lama tanpa noorder
        for (JsonNode list : studies) {
            String accession = list.path("MainDicomTags").path("AccessionNumber").asText();
            if (daftarNoOrder.contains(accession)) return true;
        }
        return false;
    }

    private void generateVisitSection(StringBuilder html, Kunjungan k, int visitNumber) {
        try {
            html.append("<div class='visit-card'>")
                .append("<div class='visit-header'>")
                .append("<span class='visit-number'>Kunjungan #").append(visitNumber).append("</span>")
                .append("<span class='visit-date'>").append(k.tglRegistrasi).append(" ").append(k.jamReg).append("</span>")
                .append("</div>");

            html.append("<div class='visit-info'>")
                .append("<table class='info-table'>")
                .append("<tr><td class='info-label'>No. Rawat:</td><td class='info-value'>").append(k.noRawat).append("</td>")
                .append("<td class='info-label'>Poliklinik:</td><td class='info-value'>").append(escapeHtml(k.nmPoli)).append("</td></tr>")
                .append("<tr><td class='info-label'>Dokter:</td><td class='info-value'>").append(escapeHtml(k.nmDokter)).append("</td>")
                .append("<td class='info-label'>Cara Bayar:</td><td class='info-value'>").append(escapeHtml(k.pngJawab)).append("</td></tr>")
                .append("</table>")
                .append("</div>");

            // **PERUBAHAN PENTING: Tampilkan DICOM terpisah dari data radiologi**
            if (chkRadiologi.isSelected()) {
                generateDicomSection(html, k);
            }

            if (k.adaRad && chkRadiologi.isSelected()) {
                generateRadiologySection(html, k.noRawat, k.tglRegistrasi);
            }

            if (k.adaLab && chkLaboratorium.isSelected()) {
                generateLaboratorySection(html, k.noRawat);
            }

            html.append("</div>");

        } catch (Exception e) {
            html.append("<div class='error'>Error generating visit section: ").append(e.getMessage()).append("</div>");
        }
    }

    // [juli] Memakai study hasil ambilStudyOrthanc (sekali per pencarian) — tanpa query/HTTP di sini
    private void generateDicomSection(StringBuilder html, Kunjungan k) {
        try {
            String noRawat = k.noRawat;
            String noRM = txtNoRM.getText().trim();

            java.util.List<JsonNode> dicomRoot = studyKunjungan(k);
            if (dicomRoot.isEmpty()) return;

            // Ambil daftar noorder USG milik kunjungan ini
            java.util.List<String> daftarNoOrderUSG = noOrderUSGPerRawat.get(noRawat);
            if (daftarNoOrderUSG == null) daftarNoOrderUSG = java.util.Collections.emptyList();

            // Pisahkan study radiologi dan USG berdasarkan AccessionNumber
            java.util.List<JsonNode> studyRadiologi = new java.util.ArrayList<>();
            java.util.List<JsonNode> studyUSG       = new java.util.ArrayList<>();

            for (JsonNode list : dicomRoot) {
                String accession = list.path("MainDicomTags").path("AccessionNumber").asText();
                if (daftarNoOrderUSG.contains(accession)) {
                    studyUSG.add(list);
                } else {
                    studyRadiologi.add(list);
                }
            }

            // ── Tampilkan section Radiologi DICOM ──
            if (!studyRadiologi.isEmpty()) {
                html.append("<div class='exam-section'>")
                    .append("<h4 class='exam-title'>🖼️ Data DICOM Radiologi</h4>")
                    .append("<div class='dicom-section'>")
                    .append("<p class='dicom-title'><strong>Data Gambar DICOM Tersedia</strong></p>")
                    .append("<table class='dicom-table'>")
                    .append("<tr>")
                    .append("<th style='width:5%'>No</th>")
                    .append("<th style='width:25%'>Patient ID</th>")
                    .append("<th style='width:30%'>Study ID</th>")
                    .append("<th style='width:30%'>Series ID</th>")
                    .append("<th style='width:10%'>Action</th>")
                    .append("</tr>");

                int noDicom = 1;
                for (JsonNode list : studyRadiologi) {
                    String patientID = list.path("PatientMainDicomTags").path("PatientID").asText();
                    String studiesID = list.path("ID").asText();
                    for (JsonNode sublist : list.path("Series")) {
                        String seriesID = sublist.asText();
                        html.append("<tr>")
                            .append("<td>").append(noDicom).append("</td>")
                            .append("<td>").append(escapeHtml(patientID)).append("</td>")
                            .append("<td>").append(escapeHtml(studiesID)).append("</td>")
                            .append("<td>").append(escapeHtml(seriesID)).append("</td>")
                            .append("<td style='text-align:center;'>")
                            .append("<a href='dicom:").append(noRawat).append("|")
                            .append(txtNamaPasien.getText()).append("|")
                            .append(noRM).append("|")
                            .append(seriesID).append("' class='dicom-button'>Lihat</a>")
                            .append("</td>")
                            .append("</tr>");
                        noDicom++;
                    }
                }
                html.append("</table>")
                    .append("<p class='dicom-note'><small>Data DICOM Radiologi tersedia di server PACS.</small></p>")
                    .append("</div></div>");
            }

            // ── Tampilkan section USG DICOM ──
            if (!studyUSG.isEmpty()) {
                html.append("<div class='exam-section'>")
                    .append("<h4 class='exam-title'>🔊 Data DICOM USG</h4>")
                    .append("<div class='dicom-section' style='border-left:4px solid #27ae60;'>")
                    .append("<p class='dicom-title'><strong>Data Gambar USG Tersedia</strong></p>")
                    .append("<table class='dicom-table'>")
                    .append("<tr>")
                    .append("<th style='width:5%'>No</th>")
                    .append("<th style='width:20%'>Patient ID</th>")
                    .append("<th style='width:20%'>No. Order</th>")
                    .append("<th style='width:25%'>Study ID</th>")
                    .append("<th style='width:20%'>Series ID</th>")
                    .append("<th style='width:10%'>Action</th>")
                    .append("</tr>");

                int noUSG = 1;
                for (JsonNode list : studyUSG) {
                    String patientID   = list.path("PatientMainDicomTags").path("PatientID").asText();
                    String studiesID   = list.path("ID").asText();
                    String accession   = list.path("MainDicomTags").path("AccessionNumber").asText();
                    String studyDesc   = list.path("MainDicomTags").path("StudyDescription").asText();
                    for (JsonNode sublist : list.path("Series")) {
                        String seriesID = sublist.asText();
                        html.append("<tr>")
                            .append("<td>").append(noUSG).append("</td>")
                            .append("<td>").append(escapeHtml(patientID)).append("</td>")
                            .append("<td>").append(escapeHtml(accession))
                            .append("<br><small style='color:#7f8c8d;'>").append(escapeHtml(studyDesc)).append("</small></td>")
                            .append("<td>").append(escapeHtml(studiesID)).append("</td>")
                            .append("<td>").append(escapeHtml(seriesID)).append("</td>")
                            .append("<td style='text-align:center;'>")
                            .append("<a href='dicom:").append(noRawat).append("|")
                            .append(txtNamaPasien.getText()).append("|")
                            .append(noRM).append("|")
                            .append(seriesID).append("' class='dicom-button'>Lihat</a>")
                            .append("</td>")
                            .append("</tr>");
                        noUSG++;
                    }
                }
                html.append("</table>")
                    .append("<p class='dicom-note'><small>Data DICOM USG tersedia di server PACS.</small></p>")
                    .append("</div></div>");
            }

        } catch (Exception e) {
            System.out.println("Error loading DICOM data: " + e.getMessage());
        }
    }

    // Method untuk handle klik tombol DICOM
    private void handleDicomView(String description) {
        try {
            // Parse description: dicom:noRawat|namaPasien|noRM|seriesID
            String[] parts = description.substring(6).split("\\|");

            if (parts.length >= 4) {
                String noRawat = parts[0];
                String namaPasien = parts[1];
                String noRM = parts[2];
                String seriesID = parts[3];

                this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

                try {
                    // Test koneksi ke PACS server terlebih dahulu
                    String testUrl = koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC();

                    // Create DICOM viewer dialog
                    OrthancDICOM orthan = new OrthancDICOM(null, false);
                    orthan.setJudul(
                        "::[ DICOM Viewer - Pasien " + namaPasien + ", Series " + seriesID + " ]::",
                        noRM.replaceAll("/", "") + "_" + 
                        namaPasien.replaceAll(" ", "_").replaceAll("/", "").replaceAll(":", "").replaceAll(",", ""),
                        seriesID, "", noRawat
                    );

                    // Build URL for custom viewer
                    String viewerUrl = testUrl + PATH_VIEWER_DICOM + seriesID;

                    System.out.println("========================================");
                    System.out.println("Opening DICOM Viewer");
                    System.out.println("No. Rawat   : " + noRawat);
                    System.out.println("Patient ID  : " + noRM);
                    System.out.println("Patient Name: " + namaPasien);
                    System.out.println("Series ID   : " + seriesID);
                    System.out.println("Viewer URL  : " + viewerUrl);
                    System.out.println("========================================");

                    // Load URL in viewer
                    orthan.loadURL(viewerUrl);

                    // Set size and show
                    orthan.setSize((int)(this.getWidth() * 0.9), (int)(this.getHeight() * 0.9));
                    orthan.setLocationRelativeTo(this);
                    orthan.setVisible(true);

                } catch (Exception viewerEx) {
                    // Error saat membuka viewer
                    this.setCursor(Cursor.getDefaultCursor());

                    JOptionPane.showMessageDialog(
                        this, 
                        "Server PACS tidak dapat diakses saat ini.\n\n" +
                        "Kemungkinan penyebab:\n" +
                        "• Server PACS sedang offline\n" +
                        "• Koneksi jaringan bermasalah\n" +
                        "• URL atau port PACS tidak valid\n\n" +
                        "Silakan hubungi administrator sistem.\n\n" +
                        "Detail error: " + viewerEx.getMessage(), 
                        "PACS Server Tidak Tersedia", 
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                this.setCursor(Cursor.getDefaultCursor());
            }
        } catch (Exception ex) {
            this.setCursor(Cursor.getDefaultCursor());
            System.out.println("Error opening DICOM viewer: " + ex.getMessage());

            JOptionPane.showMessageDialog(
                this, 
                "Terjadi kesalahan saat membuka DICOM viewer.\n\n" +
                "Detail: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void generateRadiologySection(StringBuilder html, String noRawat, String tglRegistrasi) {
        try {
            String query = "SELECT pr.tgl_periksa, pr.jam, pr.kd_jenis_prw, jpr.nm_perawatan, " +
                          "pt.nama, pr.biaya, d.nm_dokter " +
                          "FROM periksa_radiologi pr " +
                          "INNER JOIN jns_perawatan_radiologi jpr ON pr.kd_jenis_prw = jpr.kd_jenis_prw " +
                          "INNER JOIN petugas pt ON pr.nip = pt.nip " +
                          "INNER JOIN dokter d ON pr.kd_dokter = d.kd_dokter " +
                          "WHERE pr.no_rawat = ? ORDER BY pr.tgl_periksa, pr.jam";
            
            // [juli] statement lokal (dulu field ps2/rs2 bersama) dan ditutup di bawah
            PreparedStatement ps2 = koneksi.prepareStatement(query);
            ps2.setString(1, noRawat);
            ResultSet rs2 = ps2.executeQuery();
            
            if (rs2.next()) {
                html.append("<div class='exam-section'>")
                    .append("<h4 class='exam-title'>📬 Pemeriksaan Radiologi</h4>")
                    .append("<table class='exam-table'>")
                    .append("<tr><th style='width:5%'>No</th><th style='width:15%'>Tanggal</th>")
                    .append("<th style='width:30%'>Pemeriksaan</th><th style='width:20%'>Dokter</th>")
                    .append("<th style='width:15%'>Petugas</th><th style='width:15%'>Biaya</th></tr>");
                
                rs2.beforeFirst();
                int no = 1;
                while (rs2.next()) {
                    html.append("<tr>")
                        .append("<td>").append(no).append("</td>")
                        .append("<td>").append(rs2.getString("tgl_periksa")).append(" ").append(rs2.getString("jam")).append("</td>")
                        .append("<td>").append(rs2.getString("nm_perawatan")).append("</td>")
                        .append("<td>").append(rs2.getString("nm_dokter")).append("</td>")
                        .append("<td>").append(rs2.getString("nama")).append("</td>")
                        .append("<td>Rp ").append(String.format("%,.0f", rs2.getDouble("biaya"))).append("</td>")
                        .append("</tr>");
                    no++;
                }
                html.append("</table>");
                
                generateRadiologyResults(html, noRawat);
                html.append("</div>");
            }
            rs2.close();
            ps2.close();

        } catch (Exception e) {
            html.append("<div class='error'>Error loading radiology data: ").append(e.getMessage()).append("</div>");
        }
    }

    private void generateRadiologyResults(StringBuilder html, String noRawat) {
        try {
            String query = "SELECT tgl_periksa, jam, hasil FROM hasil_radiologi " +
                          "WHERE no_rawat = ? ORDER BY tgl_periksa, jam";
            
            PreparedStatement psResult = koneksi.prepareStatement(query);
            psResult.setString(1, noRawat);
            ResultSet rsResult = psResult.executeQuery();
            
            if (rsResult.next()) {
                html.append("<div class='result-box'>")
                    .append("<p class='result-title'>Hasil Pembacaan Radiologi:</p>");
                
                rsResult.beforeFirst();
                int no = 1;
                while (rsResult.next()) {
                    html.append("<div class='result-item'>")
                        .append("<strong>").append(no).append(". ")
                        .append(rsResult.getString("tgl_periksa")).append(" ").append(rsResult.getString("jam"))
                        .append(":</strong><br>")
                        .append(rsResult.getString("hasil").replaceAll("(\r\n|\r|\n|\n\r)", "<br>"))
                        .append("</div>");
                    no++;
                }
                html.append("</div>");
            }
            
            psResult.close();
            rsResult.close();
            
        } catch (Exception e) {
            System.out.println("Error loading radiology results: " + e);
        }
    }

    // [juli] Lab: SATU query per kunjungan (dulu: 1 + sesi + sesi×jenis query), dikelompokkan di Java.
    // Urutan & tampilan sama: sesi tgl/jam DESC, jenis per nm_perawatan, parameter per urut.
    private void generateLaboratorySection(StringBuilder html, String noRawat) {
        String query = "SELECT pl.tgl_periksa, pl.jam, pl.kd_jenis_prw, jpl.nm_perawatan, " +
                      "tl.Pemeriksaan, dpl.nilai, tl.satuan, dpl.nilai_rujukan, dpl.keterangan " +
                      "FROM periksa_lab pl " +
                      "INNER JOIN jns_perawatan_lab jpl ON pl.kd_jenis_prw = jpl.kd_jenis_prw " +
                      "LEFT JOIN detail_periksa_lab dpl ON dpl.no_rawat = pl.no_rawat AND dpl.kd_jenis_prw = pl.kd_jenis_prw " +
                      "AND dpl.tgl_periksa = pl.tgl_periksa AND dpl.jam = pl.jam " +
                      "LEFT JOIN template_laboratorium tl ON dpl.id_template = tl.id_template " +
                      "WHERE pl.kategori <> 'PA' AND pl.no_rawat = ? " +
                      "ORDER BY pl.tgl_periksa DESC, pl.jam DESC, jpl.nm_perawatan, pl.kd_jenis_prw, tl.urut, tl.id_template";

        try (PreparedStatement psLab = koneksi.prepareStatement(query)) {
            psLab.setString(1, noRawat);
            try (ResultSet rsLab = psLab.executeQuery()) {
                String sesiAktif = null, jenisAktif = null;
                boolean tabelTerbuka = false, adaData = false;

                while (rsLab.next()) {
                    String tglPeriksa = rsLab.getString("tgl_periksa");
                    String jam = rsLab.getString("jam");
                    String sesi = tglPeriksa + " " + jam;
                    String jenis = sesi + "|" + rsLab.getString("kd_jenis_prw");

                    if (!adaData) {
                        html.append("<div class='exam-section'>")
                            .append("<h4 class='exam-title'>🧪 Pemeriksaan Laboratorium</h4>");
                        adaData = true;
                    }

                    if (!sesi.equals(sesiAktif)) {
                        if (tabelTerbuka) { html.append("</table>"); tabelTerbuka = false; }
                        if (sesiAktif != null) html.append("</div>");
                        html.append("<div class='lab-session'>")
                            .append("<p class='session-date'><strong>📅 Tanggal: ").append(tglPeriksa).append(" ").append(jam).append("</strong></p>");
                        sesiAktif = sesi;
                        jenisAktif = null;
                    }

                    if (!jenis.equals(jenisAktif)) {
                        if (tabelTerbuka) { html.append("</table>"); tabelTerbuka = false; }
                        html.append("<p class='test-name'><strong>✓ ").append(rsLab.getString("nm_perawatan")).append("</strong></p>");
                        jenisAktif = jenis;
                    }

                    // Baris tanpa detail / template tak dikenal = sama seperti INNER JOIN lama: dilewati
                    String pemeriksaan = rsLab.getString("Pemeriksaan");
                    if (pemeriksaan == null) continue;

                    if (!tabelTerbuka) {
                        html.append("<table class='lab-table'>")
                            .append("<tr><th>Parameter</th><th>Hasil</th><th>Satuan</th><th>Nilai Rujukan</th></tr>");
                        tabelTerbuka = true;
                    }

                    String resultClass = getResultClass(rsLab.getString("keterangan"));
                    html.append("<tr>")
                        .append("<td>").append(pemeriksaan).append("</td>")
                        .append("<td class='").append(resultClass).append("'>").append(rsLab.getString("nilai")).append("</td>")
                        .append("<td>").append(rsLab.getString("satuan")).append("</td>")
                        .append("<td>").append(rsLab.getString("nilai_rujukan")).append("</td>")
                        .append("</tr>");
                }

                if (tabelTerbuka) html.append("</table>");
                if (sesiAktif != null) html.append("</div>");
                if (adaData) html.append("</div>");
            }
        } catch (Exception e) {
            System.out.println("Error generating lab results: " + e);
        }
    }

    private String getResultClass(String keterangan) {
        if (keterangan == null) return "result-normal";
        switch (keterangan.toLowerCase()) {
            case "h": return "result-high";
            case "l": return "result-low";
            default: return "result-normal";
        }
    }

    private void printReport() {
        if (txtNoRM.getText().trim().isEmpty() || txtNamaPasien.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Silakan pilih pasien dan lakukan pencarian data terlebih dahulu!", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            File htmlFile = new File("riwayat_penunjang_" + txtNoRM.getText() + ".html");
            BufferedWriter htmlWriter = new BufferedWriter(new FileWriter(htmlFile));
            
            String htmlContent = htmlDisplay.getText();
            htmlWriter.write(htmlContent);
            htmlWriter.close();
            
            Desktop.getDesktop().browse(htmlFile.toURI());
            
            JOptionPane.showMessageDialog(this, 
                "Laporan berhasil disiapkan untuk pencetakan!\nFile: " + htmlFile.getName(), 
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Tambahkan CSS untuk styling warning message
    private String getEnhancedCSS() {
        return "body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; padding: 15px; background: #fff; color: #343a40; line-height: 1.5; } " +
               ".header-section { background: linear-gradient(135deg, #2980b9 0%, #3498db 100%); color: white; padding: 20px; border-radius: 8px; text-align: center; margin-bottom: 20px; } " +
               ".header-section h2 { margin: 0 0 5px 0; font-size: 24px; } " +
               ".header-section .subtitle { margin: 0; font-size: 12px; opacity: 0.9; } " +
               ".patient-card { background: #f8f9fa; border: 1px solid #dee2e6; border-radius: 8px; padding: 15px; margin-bottom: 20px; } " +
               ".patient-info { width: 100%; border-collapse: collapse; } " +
               ".patient-info td { padding: 8px 12px; border-bottom: 1px solid #dee2e6; font-size: 13px; } " +
               ".patient-info .label { font-weight: bold; color: #495057; width: 150px; background: #e9ecef; } " +
               ".visit-card { background: white; border: 2px solid #dee2e6; border-radius: 8px; padding: 15px; margin-bottom: 15px; page-break-inside: avoid; } " +
               ".visit-header { background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%); color: white; padding: 12px 15px; margin: -15px -15px 15px -15px; border-radius: 6px 6px 0 0; display: flex; justify-content: space-between; align-items: center; } " +
               ".visit-number { font-weight: bold; font-size: 14px; } " +
               ".visit-date { font-size: 12px; opacity: 0.95; } " +
               ".visit-info { margin-bottom: 15px; } " +
               ".info-table { width: 100%; border-collapse: collapse; font-size: 12px; } " +
               ".info-table td { padding: 6px 10px; border: 1px solid #e9ecef; } " +
               ".info-label { font-weight: bold; background: #f8f9fa; width: 25%; } " +
               ".info-value { background: white; } " +
               ".exam-section { background: #f8f9fa; border-left: 4px solid #3498db; padding: 12px; margin: 15px 0; border-radius: 4px; } " +
               ".exam-title { margin: 0 0 12px 0; color: #2980b9; font-size: 13px; font-weight: bold; } " +
               ".exam-table { width: 100%; border-collapse: collapse; background: white; margin-bottom: 12px; font-size: 11px; } " +
               ".exam-table th { background: #34495e; color: white; padding: 8px; text-align: left; font-weight: bold; } " +
               ".exam-table td { padding: 8px; border-bottom: 1px solid #e9ecef; } " +
               ".exam-table tr:nth-child(even) { background: #f8f9fa; } " +
               ".result-box { background: #fff3cd; border: 1px solid #ffeaa7; border-radius: 4px; padding: 12px; margin: 10px 0; } " +
               ".result-title { margin: 0 0 8px 0; font-weight: bold; color: #856404; font-size: 12px; } " +
               ".result-item { margin-bottom: 8px; padding: 8px; background: white; border-radius: 3px; font-size: 11px; } " +
               ".lab-session { background: white; border: 1px solid #dee2e6; border-radius: 4px; padding: 12px; margin: 10px 0; } " +
               ".session-date { margin: 0 0 10px 0; font-size: 12px; color: #495057; } " +
               ".test-name { margin: 8px 0 6px 0; font-size: 12px; color: #27ae60; } " +
               ".lab-table { width: 100%; border-collapse: collapse; background: white; font-size: 11px; margin: 6px 0; } " +
               ".lab-table th { background: #34495e; color: white; padding: 6px; text-align: left; } " +
               ".lab-table td { padding: 6px; border-bottom: 1px solid #e9ecef; } " +
               ".lab-table tr:nth-child(even) { background: #f8f9fa; } " +
               ".result-normal { color: #27ae60; font-weight: bold; } " +
               ".result-high { color: #e74c3c; font-weight: bold; } " +
               ".result-low { color: #3498db; font-weight: bold; } " +
               ".error { color: #e74c3c; font-weight: bold; padding: 15px; background: #fadbd8; border-radius: 4px; } " +
               ".no-data { color: #6c757d; font-size: 14px; padding: 30px; text-align: center; background: #f8f9fa; border-radius: 4px; border: 2px dashed #dee2e6; } " +
               ".dicom-section { background: #e8f4f8; border: 1px solid #b8dce8; border-radius: 4px; padding: 12px; margin: 10px 0 15px 0; } " +
               ".dicom-title { margin: 0 0 8px 0; font-size: 12px; color: #2c3e50; } " +
               ".dicom-note { color: #7f8c8d; font-size: 10px; margin-top: 8px; font-style: italic; } " +
               ".dicom-table { width: 100%; border-collapse: collapse; background: white; font-size: 11px; margin: 6px 0; } " +
               ".dicom-table th { background: #3498db; color: white; padding: 8px; text-align: left; font-weight: bold; } " +
               ".dicom-table td { padding: 8px; border-bottom: 1px solid #e9ecef; } " +
               ".dicom-table tr:nth-child(even) { background: #f8f9fa; } " +
               ".dicom-button { display: inline-block; padding: 4px 12px; background: #3498db; color: white; text-decoration: none; border-radius: 4px; font-size: 10px; font-weight: bold; border: 1px solid #2980b9; } " +
               ".dicom-button:hover { background: #2980b9; } " +
               ".dicom-button:active { background: #21618c; } " +
               ".dicom-warning { background: #fff3cd; border: 1px solid #ffc107; border-radius: 4px; padding: 12px; margin: 10px 0; } " +
               ".warning-text { color: #856404; font-size: 12px; margin: 0; line-height: 1.6; } " +
               ".warning-text strong { display: block; margin-bottom: 8px; font-size: 13px; } ";
    }

    private void closeResources() {
        try {
            if (rs != null) rs.close();
            if (rs2 != null) rs2.close();
            if (rs3 != null) rs3.close();
            if (rs4 != null) rs4.close();
            if (ps != null) ps.close();
            if (ps2 != null) ps2.close();
        } catch (Exception e) {
            System.out.println("Error closing resources: " + e);
        }
    }

    private String safeString(String value) {
        return value == null ? "" : value.trim();
    }

    private String safeString(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }

    public void setNoRm(String norm, String nama) {
        txtNoRM.setText(norm);
        txtNamaPasien.setText(nama);
        loadPatientData();
        performSearch();
    }

    public void refreshData() {
        if (!txtNoRM.getText().trim().isEmpty()) {
            loadPatientData();
            performSearch();
        }
    }

    public void dispose() {
        try {
            // Batalkan worker jika sedang berjalan
            if (searchWorker != null && !searchWorker.isDone()) {
                searchWorker.cancel(true);
            }
            setCursor(Cursor.getDefaultCursor());
            closeResources();
        } catch (Exception e) {
            System.out.println("Error during dispose: " + e.getMessage());
        }
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception e) {
                    System.out.println("Using default Look and Feel");
                }
                
                RMRiwayatPenunjang dialog = new RMRiwayatPenunjang(new JFrame(), true);
                dialog.addWindowListener(new WindowAdapter() {
                    public void windowClosing(WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }
}