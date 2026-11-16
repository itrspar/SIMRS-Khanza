/*
  Dilarang keras menggandakan/mengcopy/menyebarkan/membajak/mendecompile 
  Software ini dalam bentuk apapun tanpa seijin pembuat software
  (Khanza.Soft Media). Bagi yang sengaja membajak softaware ini ta
  npa ijin, kami sumpahi sial 1000 turunan, miskin sampai 500 turu
  nan. Selalu mendapat kecelakaan sampai 400 turunan. Anak pertama
  nya cacat tidak punya kaki sampai 300 turunan. Susah cari jodoh
  sampai umur 50 tahun sampai 200 turunan. Ya Alloh maafkan kami 
  karena telah berdoa buruk, semua ini kami lakukan karena kami ti
  dak pernah rela karya kami dibajak tanpa ijin.
 */

package fungsi;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

public class TextSuggestion {
    private JTextField textField;
    private JPopupMenu suggestionPopup;
    private JList<String> suggestionList;
    private Connection koneksi;
    private String tableName, columnName;
    private String filterColumn = null; // Kolom filter (misal: "judul")
    private String filterValue = null;  // Nilai filter (misal: "Diabetes")

    private boolean selectingFromList = false;

    // Cache dengan auto-expiry setelah 10 menit
    private Cache<String, Integer> searchCache = Caffeine.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    // Timer untuk debounce pencarian
    private Timer debounceTimer = new Timer();

    // Constructor lama (tanpa filter)
    public TextSuggestion(JTextField textField, Connection koneksi, String tableName, String columnName) {
        this.textField = textField;
        this.koneksi = koneksi;
        this.tableName = tableName;
        this.columnName = columnName;
        initialize();
    }

    // Constructor baru (dengan filter tambahan)
    public TextSuggestion(JTextField textField, Connection koneksi, String tableName, String columnName, String filterColumn, String filterValue) {
        this(textField, koneksi, tableName, columnName); // Panggil constructor lama
        this.filterColumn = filterColumn;
        this.filterValue = filterValue;
    }

    private void initialize() {
        // UI Pop-up
        suggestionPopup = new JPopupMenu();
        suggestionList = new JList<>();
        suggestionPopup.setLayout(new BorderLayout());
        suggestionPopup.add(new JScrollPane(suggestionList));

        // Load cache dari file
        loadCacheFromFile();

        // Listener untuk input di text field
        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { handleTextChange(); }
            @Override public void removeUpdate(DocumentEvent e) { handleTextChange(); }
            @Override public void changedUpdate(DocumentEvent e) { handleTextChange(); }
        });

        // Listener untuk memilih suggestion dari daftar
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) selectSuggestion();
            }
        });

        suggestionList.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) selectSuggestion();
            }
        });

        // Sembunyikan popup jika text field kehilangan fokus
        textField.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) {
                SwingUtilities.invokeLater(() -> suggestionPopup.setVisible(false));
            }
        });
    }

    private void handleTextChange() {
        if (selectingFromList) {
            selectingFromList = false;
        } else {
            debounceTimer.cancel();
            debounceTimer = new Timer();
            debounceTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    SwingUtilities.invokeLater(() -> showSuggestions());
                }
            }, 300); // Delay 300ms
        }
    }

    private void selectSuggestion() {
        selectingFromList = true;
        String selectedValue = suggestionList.getSelectedValue();
        if (selectedValue != null) {
            textField.setText(selectedValue);
            updateCache(selectedValue);
            saveCacheToFile();
        }
        suggestionPopup.setVisible(false);
    }

    public void showSuggestions() {
    String input = textField.getText().trim().toLowerCase();
    if (input.isEmpty()) {
        suggestionPopup.setVisible(false);
        return;
    }

    List<String> suggestions = fetchSuggestionsFromCache(input);
    if (suggestions.isEmpty()) {
        suggestions = fetchFromDatabase(input);
    }

    if (suggestions.isEmpty()) {
        suggestionPopup.setVisible(false);
    } else {
        suggestionList.setListData(suggestions.toArray(new String[0]));

        // **Mengatur tinggi popup secara dinamis**
        int itemHeight = suggestionList.getFixedCellHeight() > 0 ? suggestionList.getFixedCellHeight() : 25;
        int visibleItemCount = Math.min(suggestions.size(), 10); // Maksimum 10 item terlihat
        int popupHeight = visibleItemCount * itemHeight;

        // **Menyesuaikan lebar popup berdasarkan teks terpanjang**
        int maxWidth = textField.getWidth();
        FontMetrics fm = textField.getFontMetrics(textField.getFont());
        for (String suggestion : suggestions) {
            int textWidth = fm.stringWidth(suggestion) + 20; // Tambahkan padding
            maxWidth = Math.max(maxWidth, textWidth);
        }

        // **Tentukan posisi popup agar tidak keluar layar**
        Point location = textField.getLocationOnScreen();
        int textFieldHeight = textField.getHeight();
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;
        boolean showAbove = (location.y + textFieldHeight + popupHeight > screenHeight);
        int popupY = showAbove ? location.y - popupHeight : location.y + textFieldHeight;

        // **Terapkan ukuran dan tampilkan popup**
        suggestionPopup.setPopupSize(maxWidth, popupHeight);
        suggestionPopup.setLocation(location.x, popupY);
        suggestionPopup.setVisible(true);
        suggestionList.requestFocus();
    }
}


    private List<String> fetchSuggestionsFromCache(String input) {
        List<String> results = new ArrayList<>();
        for (String key : searchCache.asMap().keySet()) {
            if (key.toLowerCase().startsWith(input)) {
                results.add(key);
            }
        }
        return results;
    }

    private List<String> fetchFromDatabase(String input) {
        List<String> data = new ArrayList<>();
        String query = "SELECT " + columnName + " FROM " + tableName + " WHERE " + columnName + " LIKE ?";

        if (filterColumn != null && filterValue != null) {
            query += " AND " + filterColumn + " = ?";
        }

        query += " LIMIT 10";

        try (PreparedStatement stmt = koneksi.prepareStatement(query)) {
            stmt.setString(1, input + "%");
            if (filterColumn != null && filterValue != null) {
                stmt.setString(2, filterValue);
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String value = rs.getString(columnName);
                data.add(value);
                updateCache(value);
            }
            saveCacheToFile();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    private void updateCache(String keyword) {
        searchCache.put(keyword, searchCache.getIfPresent(keyword) == null ? 1 : searchCache.getIfPresent(keyword) + 1);
    }

    private void saveCacheToFile() {
        try {
            File cacheFile = new File("cache/" + tableName + "_" + columnName + ".iyem");
            cacheFile.getParentFile().mkdirs();
            ObjectMapper objectMapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
            Map<String, Integer> cacheData = new HashMap<>(searchCache.asMap());
            objectMapper.writeValue(cacheFile, cacheData);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadCacheFromFile() {
        try {
            File cacheFile = new File("cache/" + tableName + "_" + columnName + ".iyem");
            if (cacheFile.exists()) {
                ObjectMapper objectMapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
                TypeReference<HashMap<String, Integer>> typeRef = new TypeReference<HashMap<String, Integer>>() {};
                HashMap<String, Integer> cacheData = objectMapper.readValue(cacheFile, typeRef);

                for (Map.Entry<String, Integer> entry : cacheData.entrySet()) {
                    searchCache.put(entry.getKey(), entry.getValue());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
