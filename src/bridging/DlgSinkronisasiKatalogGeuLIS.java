package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Sinkronisasi katalog pemeriksaan laboratorium (template_laboratorium) ke
 * GeuLIS lewat endpoint /bridging/test-catalog.
 *
 * Menggantikan cara lama (mapping satu-satu lewat web GeuLIS): Khanza kirim
 * seluruh katalog sekali jalan, GeuLIS otomatis buat/perbarui lab_tests DAN
 * mapping simrs_mappings-nya. Yang tetap milik GeuLIS (tidak pernah ditimpa
 * dari sini): tautan ke alat, nilai kritis. Nilai rujukan: Khanza jadi
 * sumber kebenaran, ikut menimpa punya GeuLIS.
 *
 * Sengaja ditulis sebagai dialog Swing polos (tanpa berkas .form) -- tidak
 * ada perancang visual NetBeans untuk kelas ini, tapi tidak ada perbedaan
 * dari sisi fungsi/kompilasi.
 */
public class DlgSinkronisasiKatalogGeuLIS extends JDialog {

    private Connection koneksi = koneksiDB.condb();
    private String URL = "", ApiKey = "";
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private DefaultTableModel model;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JLabel lblStatus;
    private JTextField txtCari;
    private JCheckBox chkHanyaBisaLIS;
    private javax.swing.JComboBox<String> comboPaket;
    private static final String SEMUA_PAKET = "-- Semua Paket --";

    // Diisi cekStatusGeulis(): id_template -> benar-benar bisa dikerjakan LIS
    // sekarang (terpetakan DAN terhubung ke alat), dipakai filter "hanya
    // yang sudah bisa dilakukan LIS" supaya mapping fokus ke yang berguna.
    private Map<String, Boolean> bisaDilakukanPerIdTemplate = new HashMap<>();

    // Tab kedua: laporan kemampuan alat GeuLIS apa adanya (bukan dari sudut
    // pandang template_laboratorium Khanza) -- supaya kelihatan pemeriksaan
    // yang alat SANGGUP kerjakan tapi belum pernah dipetakan ke SIMRS sama
    // sekali, walau namanya tidak ada di katalog Khanza.
    private DefaultTableModel modelKemampuan;
    private JTable tableKemampuan;
    private TableRowSorter<DefaultTableModel> sorterKemampuan;
    private JTextField txtCariKemampuan;
    private javax.swing.JComboBox<String> comboAlatKemampuan;
    private JLabel lblStatusKemampuan;
    private static final String SEMUA_ALAT = "-- Semua Alat --";

    public DlgSinkronisasiKatalogGeuLIS(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        try {
            URL = koneksiDB.HOSTWSGEULIS();
            ApiKey = koneksiDB.KEYWSGEULIS();
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        setTitle("Sinkronisasi Katalog Pemeriksaan ke GeuLIS");
        setSize(980, 600);
        setLocationRelativeTo(parent);
        initUI();
        muatTemplate();
    }

    private void initUI() {
        getContentPane().setLayout(new BorderLayout());

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Kirim Katalog Khanza -> GeuLIS", buatPanelSinkron());
        tab.addTab("Kemampuan Alat GeuLIS (belum termapping)", buatPanelKemampuan());
        getContentPane().add(tab, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        JButton btnTutup = new JButton("Tutup");
        bawah.add(btnTutup, BorderLayout.EAST);
        getContentPane().add(bawah, BorderLayout.SOUTH);
        btnTutup.addActionListener(e -> dispose());
    }

    private JPanel buatPanelSinkron() {
        JPanel panel = new JPanel(new BorderLayout());

        model = new DefaultTableModel(new Object[]{
            // "Paket" (kolom 9, data) SENGAJA di paling belakang supaya semua
            // kode yang baca kolom lewat indeks angka (kirimTerpilih(), dst.)
            // tidak perlu berubah -- posisi TAMPILannya dipindah ke sebelah
            // "Kirim" lewat moveColumn() di bawah, tanpa mengubah indeks model.
            "Kirim", "id_template", "Pemeriksaan", "Satuan", "L-Dewasa (dikirim)", "L-Anak (dikirim)", "P-Dewasa (dikirim)", "P-Anak (dikirim)", "Status GeuLIS", "Paket"
        }, 0) {
            @Override
            public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
            @Override
            public boolean isCellEditable(int r, int c) { return c == 0; }
        };
        table = new JTable(model);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        // Pindah kolom "Paket" (indeks model 9) ke tampilan tepat setelah
        // "Kirim" -- supaya langsung kelihatan pemeriksaan itu bagian paket
        // mana, penting karena satu nama tes (mis. "Natrium") bisa muncul di
        // beberapa paket/alat berbeda dengan id_template dan nilai rujukan
        // yang beda-beda.
        table.getColumnModel().moveColumn(9, 1);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(9).setPreferredWidth(320); // Status GeuLIS -- teksnya panjang (nama alat + kode tes)
        aktifkanTooltipSel(table);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel atas = new JPanel();
        atas.setLayout(new javax.swing.BoxLayout(atas, javax.swing.BoxLayout.Y_AXIS));

        JPanel barisCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisCari.add(new JLabel("Paket:"));
        comboPaket = new javax.swing.JComboBox<>(new String[]{SEMUA_PAKET});
        comboPaket.setToolTipText("Pilih paket pemeriksaan (mis. E-AGD, Hematologi Rutin) untuk fokus ke isinya saja");
        barisCari.add(comboPaket);
        barisCari.add(new JLabel("Cari:"));
        txtCari = new widget.TextBox(20);
        txtCari.setToolTipText("Cari berdasar nama pemeriksaan atau id_template");
        barisCari.add(txtCari);
        chkHanyaBisaLIS = new JCheckBox("Tampilkan hanya yang sudah bisa dilakukan di GeuLIS (terhubung alat)");
        barisCari.add(chkHanyaBisaLIS);
        atas.add(barisCari);

        // Dipecah jadi DUA baris FlowLayout eksplisit, bukan satu baris yang
        // dibiarkan wrap sendiri -- FlowLayout di dalam BoxLayout punya bug
        // klasik: preferredSize()-nya dihitung seakan semua tombol muat satu
        // baris (tidak memperhitungkan wrap), jadi BoxLayout cuma menyediakan
        // tinggi SATU baris untuk panel ini. Begitu jendela ternyata tidak
        // cukup lebar dan FlowLayout terpaksa wrap ke baris kedua, baris
        // kedua itu KEPOTONG karena tingginya tidak pernah dialokasikan --
        // ini pola bug yang sama yang bikin tombol GeuLIS di FormMenu
        // DlgCariPermintaanLab dulu hilang, cuma di sini jarang ketahuan
        // karena baris kedua bukan hilang total, cuma tidak kelihatan.
        JPanel barisTombol1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel barisTombol2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnMuat = new JButton("Muat Ulang dari Khanza");
        JButton btnPilihSemua = new JButton("Pilih Semua yang Tampil");
        JButton btnBatalSemua = new JButton("Batal Semua");
        JButton btnCek = new JButton("Cek Kemampuan LIS Sekarang");
        JButton btnKirim = new JButton("Kirim yang Dipilih ke GeuLIS");
        JButton btnSyncUlang = new JButton("Sync Ulang yang Sudah Terkirim");
        JButton btnNonaktifkan = new JButton("Nonaktifkan Mapping Terpilih");
        JButton btnHapusPermanen = new JButton("Hapus Permanen Mapping Terpilih");
        barisTombol1.add(btnMuat);
        barisTombol1.add(btnPilihSemua);
        barisTombol1.add(btnBatalSemua);
        barisTombol1.add(btnCek);
        barisTombol2.add(btnKirim);
        barisTombol2.add(btnSyncUlang);
        barisTombol2.add(btnNonaktifkan);
        barisTombol2.add(btnHapusPermanen);
        atas.add(barisTombol1);
        atas.add(barisTombol2);
        panel.add(atas, BorderLayout.NORTH);

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });
        chkHanyaBisaLIS.addActionListener(e -> terapkanFilter());
        comboPaket.addActionListener(e -> terapkanFilter());

        lblStatus = new JLabel(" ");
        panel.add(lblStatus, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muatTemplate());
        btnPilihSemua.addActionListener(e -> setSemuaCentang(true));
        btnBatalSemua.addActionListener(e -> setSemuaCentang(false));
        btnCek.addActionListener(e -> cekStatusGeulis());
        btnKirim.addActionListener(e -> kirimTerpilih());
        btnSyncUlang.addActionListener(e -> syncUlangTerkirim());
        btnNonaktifkan.addActionListener(e -> nonaktifkanTerpilih());
        btnHapusPermanen.addActionListener(e -> hapusPermanenTerpilih());
        return panel;
    }

    private JPanel buatPanelKemampuan() {
        JPanel panel = new JPanel(new BorderLayout());

        modelKemampuan = new DefaultTableModel(new Object[]{
            // "Kirim" (kolom 5, data) ditambahkan di BELAKANG supaya kode lama
            // yang baca kolom 0-4 lewat indeks (bukaPemetaanLangsung, dst.)
            // tidak perlu berubah -- posisi TAMPILannya dipindah ke depan
            // lewat moveColumn() di bawah.
            "Kode LIS", "Nama Pemeriksaan", "Alat", "Kode SIMRS Terpetakan", "Status", "Kirim"
        }, 0) {
            @Override
            public Class<?> getColumnClass(int c) { return c == 5 ? Boolean.class : String.class; }
            @Override
            public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        tableKemampuan = new JTable(modelKemampuan);
        tableKemampuan.getColumnModel().moveColumn(5, 0);
        tableKemampuan.getColumnModel().getColumn(0).setMaxWidth(50);
        aktifkanTooltipSel(tableKemampuan);
        sorterKemampuan = new TableRowSorter<>(modelKemampuan);
        tableKemampuan.setRowSorter(sorterKemampuan);
        tableKemampuan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() != 2) return;
                int viewCol = tableKemampuan.columnAtPoint(evt.getPoint());
                if (tableKemampuan.convertColumnIndexToModel(viewCol) == 5) return; // klik dua kali di kolom Kirim cuma toggle centang, bukan buka dialog
                int viewRow = tableKemampuan.rowAtPoint(evt.getPoint());
                if (viewRow < 0) return;
                int modelRow = tableKemampuan.convertRowIndexToModel(viewRow);
                bukaPemetaanLangsung(modelRow);
            }
        });
        panel.add(new JScrollPane(tableKemampuan), BorderLayout.CENTER);

        JPanel atas = new JPanel();
        atas.setLayout(new javax.swing.BoxLayout(atas, javax.swing.BoxLayout.Y_AXIS));
        JLabel penjelasan = new JLabel("<html>Daftar ini murni dari GeuLIS -- semua pemeriksaan yang alatnya "
            + "sudah terhubung (lihat menu Alat Laboratorium), lepas dari nama itu ada atau tidak di "
            + "template_laboratorium Khanza. Yang <b>BELUM DIPETAKAN</b> tampil di atas -- itu prioritas: "
            + "alat sudah sanggup kirim hasilnya, tapi SIMRS belum bisa terima karena belum ada Kode SIMRS-nya. "
            + "<b>Klik dua kali baris</b> untuk cari &amp; petakan satu-satu, atau <b>centang beberapa lalu "
            + "\"Petakan yang Dicentang\"</b> untuk tinjau semuanya sekaligus sebelum kirim.</html>");
        penjelasan.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        atas.add(penjelasan);

        JPanel barisCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisCari.add(new JLabel("Alat:"));
        comboAlatKemampuan = new javax.swing.JComboBox<>(new String[]{SEMUA_ALAT});
        barisCari.add(comboAlatKemampuan);
        barisCari.add(new JLabel("Cari:"));
        txtCariKemampuan = new widget.TextBox(16);
        barisCari.add(txtCariKemampuan);
        JButton btnMuatKemampuan = new JButton("Tarik Kemampuan Alat dari GeuLIS");
        barisCari.add(btnMuatKemampuan);
        atas.add(barisCari);

        JPanel barisTombolKemampuan = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnPilihSemuaKemampuan = new JButton("Pilih Semua yang Tampil");
        JButton btnBatalSemuaKemampuan = new JButton("Batal Semua");
        JButton btnPetakanTerpilih = new JButton("Petakan yang Dicentang...");
        barisTombolKemampuan.add(btnPilihSemuaKemampuan);
        barisTombolKemampuan.add(btnBatalSemuaKemampuan);
        barisTombolKemampuan.add(btnPetakanTerpilih);
        atas.add(barisTombolKemampuan);
        panel.add(atas, BorderLayout.NORTH);

        txtCariKemampuan.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilterKemampuan(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilterKemampuan(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilterKemampuan(); }
        });
        comboAlatKemampuan.addActionListener(e -> terapkanFilterKemampuan());

        lblStatusKemampuan = new JLabel(" ");
        panel.add(lblStatusKemampuan, BorderLayout.SOUTH);

        btnMuatKemampuan.addActionListener(e -> muatKemampuanAlat());
        btnPilihSemuaKemampuan.addActionListener(e -> setSemuaCentangKemampuan(true));
        btnBatalSemuaKemampuan.addActionListener(e -> setSemuaCentangKemampuan(false));
        btnPetakanTerpilih.addActionListener(e -> petakanTerpilihKemampuan());
        return panel;
    }

    private void setSemuaCentangKemampuan(boolean nilai) {
        if (nilai) {
            for (int viewRow = 0; viewRow < tableKemampuan.getRowCount(); viewRow++) {
                modelKemampuan.setValueAt(true, tableKemampuan.convertRowIndexToModel(viewRow), 5);
            }
        } else {
            for (int i = 0; i < modelKemampuan.getRowCount(); i++) modelKemampuan.setValueAt(false, i, 5);
        }
    }

    private void setSemuaCentang(boolean nilai) {
        if (nilai) {
            // "Pilih Semua yang Tampil" -- hormati kotak cari & filter aktif,
            // supaya bisa fokus mapping/kirim yang relevan saja.
            for (int viewRow = 0; viewRow < table.getRowCount(); viewRow++) {
                model.setValueAt(true, table.convertRowIndexToModel(viewRow), 0);
            }
        } else {
            for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(false, i, 0);
        }
    }

    private void terapkanFilter() {
        final String cari = txtCari.getText().trim().toLowerCase();
        final boolean hanyaBisa = chkHanyaBisaLIS.isSelected();
        final String paketDipilih = (String) comboPaket.getSelectedItem();
        final boolean semuaPaket = paketDipilih == null || paketDipilih.equals(SEMUA_PAKET);
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String idTemplate = String.valueOf(entry.getValue(1));
                String nama = String.valueOf(entry.getValue(2));
                if (!semuaPaket && !paketDipilih.equals(String.valueOf(entry.getValue(9)))) return false;
                if (!cari.isEmpty()) {
                    boolean cocok = nama.toLowerCase().contains(cari) || idTemplate.toLowerCase().contains(cari);
                    if (!cocok) return false;
                }
                if (hanyaBisa) {
                    Boolean bisa = bisaDilakukanPerIdTemplate.get(idTemplate);
                    if (bisa == null || !bisa) return false;
                }
                return true;
            }
        });
    }

    private void terapkanFilterKemampuan() {
        final String cari = txtCariKemampuan.getText().trim().toLowerCase();
        final String alatDipilih = (String) comboAlatKemampuan.getSelectedItem();
        final boolean semuaAlat = alatDipilih == null || alatDipilih.equals(SEMUA_ALAT);

        sorterKemampuan.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (!semuaAlat && !alatDipilih.equals(String.valueOf(entry.getValue(2)))) return false;
                if (cari.isEmpty()) return true;
                for (int c = 0; c < entry.getValueCount(); c++) {
                    if (String.valueOf(entry.getValue(c)).toLowerCase().contains(cari)) return true;
                }
                return false;
            }
        });

        // Progres khusus alat yang sedang dipilih (bukan pengaruh kotak
        // cari) -- supaya kelihatan jelas satu alat itu sudah selesai
        // dipetakan semua atau belum, sebagai target kerja.
        if (!semuaAlat) {
            int sudah = 0, belum = 0;
            for (int i = 0; i < modelKemampuan.getRowCount(); i++) {
                if (!alatDipilih.equals(modelKemampuan.getValueAt(i, 2))) continue;
                if ("Sudah dipetakan".equals(modelKemampuan.getValueAt(i, 4))) sudah++; else belum++;
            }
            int total = sudah + belum;
            lblStatusKemampuan.setText(alatDipilih + ": " + sudah + "/" + total + " terpetakan"
                + (belum == 0 ? " -- SELESAI, semua kemampuan alat ini sudah dipetakan." : " -- " + belum + " lagi."));
        }
    }

    /**
     * Tarik daftar pemeriksaan yang alatnya sudah terhubung di GeuLIS
     * (instrument_linked), lepas dari apakah namanya ada di
     * template_laboratorium Khanza atau tidak -- supaya kelihatan kemampuan
     * alat yang belum sempat dipetakan sama sekali. Yang belum dipetakan
     * ditaruh di atas supaya jadi fokus.
     */
    private void muatKemampuanAlat() {
        if (!pastikanKonfigurasi()) return;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add("x-api-key", ApiKey);
            HttpEntity requestEntity = new HttpEntity(headers);
            String respBody = new RestTemplate().exchange(URL + "/test-catalog", HttpMethod.GET, requestEntity, String.class).getBody();
            JsonNode root = mapper.readTree(respBody);
            JsonNode tests = root.path("tests");

            List<JsonNode> terhubungAlat = new ArrayList<>();
            if (tests.isArray()) {
                for (JsonNode t : tests) {
                    if (t.path("instrument_linked").asBoolean(false)) terhubungAlat.add(t);
                }
            }
            // Yang belum ada Kode SIMRS-nya ditaruh paling atas -- itu yang
            // paling perlu dikerjakan dulu.
            terhubungAlat.sort((a, b) -> {
                boolean aBelum = !a.path("mapped_id_templates").isArray() || a.path("mapped_id_templates").size() == 0;
                boolean bBelum = !b.path("mapped_id_templates").isArray() || b.path("mapped_id_templates").size() == 0;
                if (aBelum != bBelum) return aBelum ? -1 : 1;
                return a.path("name").asText().compareToIgnoreCase(b.path("name").asText());
            });

            modelKemampuan.setRowCount(0);
            java.util.TreeSet<String> daftarAlat = new java.util.TreeSet<>();
            int sudah = 0, belum = 0;
            for (JsonNode t : terhubungAlat) {
                JsonNode ids = t.path("mapped_id_templates");
                StringBuilder kodeSimrs = new StringBuilder();
                if (ids.isArray()) {
                    for (JsonNode idn : ids) {
                        if (kodeSimrs.length() > 0) kodeSimrs.append(", ");
                        kodeSimrs.append(idn.asText());
                    }
                }
                boolean sudahMapping = kodeSimrs.length() > 0;
                String namaAlat = t.path("instrument").asText();
                modelKemampuan.addRow(new Object[]{
                    t.path("lis_code").asText(),
                    t.path("name").asText(),
                    namaAlat,
                    sudahMapping ? kodeSimrs.toString() : "-",
                    sudahMapping ? "Sudah dipetakan" : "⚠ BELUM DIPETAKAN",
                    Boolean.FALSE
                });
                if (!namaAlat.equals("")) daftarAlat.add(namaAlat);
                if (sudahMapping) sudah++; else belum++;
            }

            // Pertahankan pilihan alat sebelumnya kalau masih ada, supaya
            // tidak balik ke "Semua Alat" tiap kali klik tarik ulang.
            Object pilihanSebelumnya = comboAlatKemampuan.getSelectedItem();
            comboAlatKemampuan.removeAllItems();
            comboAlatKemampuan.addItem(SEMUA_ALAT);
            for (String namaAlat : daftarAlat) comboAlatKemampuan.addItem(namaAlat);
            if (pilihanSebelumnya != null && daftarAlat.contains(pilihanSebelumnya)) {
                comboAlatKemampuan.setSelectedItem(pilihanSebelumnya);
            } else {
                comboAlatKemampuan.setSelectedItem(SEMUA_ALAT);
                lblStatusKemampuan.setText(terhubungAlat.size() + " pemeriksaan dari " + daftarAlat.size() + " alat -- "
                    + sudah + " sudah dipetakan ke SIMRS, " + belum + " BELUM (perlu ditambah mapping-nya).");
            }
            terapkanFilterKemampuan();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil kemampuan alat dari GeuLIS: " + e.getMessage());
        }
    }

    /** "Natrium - EDAN i15 Blood Gas" -- dipakai di mana saja nama tes LIS
     *  sendirian bisa ambigu (bisa ada >1 alat mengerjakan tes bernama sama
     *  dengan rentang rujukan yang beda), supaya jelas dari mana hasil itu. */
    private String labelKemampuan(String namaLis, String alat) {
        return alat == null || alat.trim().equals("") ? namaLis : namaLis + " - " + alat;
    }

    /**
     * Dipanggil dari klik-dua-kali baris di tabel Kemampuan Alat. Buka
     * dialog pencarian pemeriksaan Khanza dengan tebakan terbaik di paling
     * atas (dicocokkan dari nama pemeriksaan LIS), supaya user tinggal
     * konfirmasi -- bukan cari dari nol tiap kali.
     */
    private void bukaPemetaanLangsung(int modelRow) {
        String lisCode = String.valueOf(modelKemampuan.getValueAt(modelRow, 0));
        String namaLis = String.valueOf(modelKemampuan.getValueAt(modelRow, 1));
        String alat = String.valueOf(modelKemampuan.getValueAt(modelRow, 2));
        String statusSekarang = String.valueOf(modelKemampuan.getValueAt(modelRow, 4));
        if (!statusSekarang.contains("BELUM")) {
            int lanjut = JOptionPane.showConfirmDialog(this,
                "\"" + labelKemampuan(namaLis, alat) + "\" (" + lisCode + ") sudah pernah dipetakan.\nGanti dengan pemeriksaan Khanza lain?",
                "Sudah Terpetakan", JOptionPane.YES_NO_OPTION);
            if (lanjut != JOptionPane.YES_OPTION) return;
        }

        pilihIdTemplateUntuk(lisCode, namaLis, alat, (idTemplateTerpilih, namaTerpilih) -> {
            int berhasil = 0;
            List<String> semuaKodeMapped = new ArrayList<>();
            for (String idTemplate : idTemplateTerpilih) {
                if (petakanLangsung(lisCode, idTemplate, false)) {
                    berhasil++;
                    semuaKodeMapped.add(idTemplate);
                }
            }
            if (berhasil > 0) {
                String kodeSebelumnya = String.valueOf(modelKemampuan.getValueAt(modelRow, 3));
                if (!kodeSebelumnya.equals("-") && !kodeSebelumnya.trim().equals("")) {
                    semuaKodeMapped.add(0, kodeSebelumnya);
                }
                modelKemampuan.setValueAt(String.join(", ", semuaKodeMapped), modelRow, 3);
                modelKemampuan.setValueAt("Sudah dipetakan", modelRow, 4);
                terapkanFilterKemampuan();
            }
            JOptionPane.showMessageDialog(this, berhasil + " dari " + idTemplateTerpilih.size() + " id_template berhasil dipetakan.");
            return berhasil == idTemplateTerpilih.size();
        });
    }

    /**
     * Dialog pencarian id_template Khanza untuk SATU pemeriksaan LIS --
     * dipakai baik oleh pemetaan langsung (klik dua kali baris, jalur lama,
     * langsung memetakan ke GeuLIS) maupun oleh "Ubah Tebakan" di dialog
     * tinjau-sebelum-kirim (jalur baru, cuma memperbarui tebakan lokal dulu).
     * Bedanya di APA yang dilakukan sesudah user pilih & konfirmasi -- makanya
     * lewat callback (dipanggil dengan (daftar id_template, daftar nama) yang
     * dipilih user; kembalikan true untuk menutup dialog pencarian ini).
     */
    private void pilihIdTemplateUntuk(String lisCode, String namaLis, String alat,
                                        java.util.function.BiFunction<List<String>, List<String>, Boolean> onPilih) {
        String labelDialog = labelKemampuan(namaLis, alat);
        JDialog dlgPilih = new JDialog(this, "Petakan \"" + labelDialog + "\" (" + lisCode + ")", true);
        dlgPilih.setSize(650, 480);
        dlgPilih.setLocationRelativeTo(this);
        dlgPilih.setLayout(new BorderLayout());

        DefaultTableModel modelPilih = new DefaultTableModel(new Object[]{"id_template", "Pemeriksaan Khanza", "Satuan", "Skor cocok", "Paket"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablePilih = new JTable(modelPilih);
        aktifkanTooltipSel(tablePilih);
        // Multi-pilih -- satu pemeriksaan LIS (mis. "HbA1c") lazim punya
        // BANYAK id_template di Khanza sekaligus (satu per panel/kelas
        // rawat/asuransi), jadi semuanya perlu menunjuk ke lis_code yang
        // sama. Ctrl/Shift+klik untuk pilih lebih dari satu baris.
        tablePilih.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        dlgPilih.add(new JScrollPane(tablePilih), BorderLayout.CENTER);

        JPanel atasPilih = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atasPilih.add(new JLabel("Cari:"));
        JTextField txtCariPilih = new widget.TextBox(28);
        atasPilih.add(txtCariPilih);
        JLabel lblInfoAtas = new JLabel("<html>Tebakan terbaik di atas. <b>Ctrl/Shift+klik</b> kalau satu "
            + "pemeriksaan ini punya beberapa id_template Khanza sekaligus (mis. per kelas/panel).</html>");
        atasPilih.add(lblInfoAtas);
        dlgPilih.add(atasPilih, BorderLayout.NORTH);

        JPanel bawahPilih = new JPanel(new BorderLayout());
        JButton btnPetakan = new JButton("Petakan yang Dipilih");
        JButton btnBatal = new JButton("Batal");
        JPanel tombolPilih = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolPilih.add(btnPetakan);
        tombolPilih.add(btnBatal);
        bawahPilih.add(tombolPilih, BorderLayout.EAST);
        dlgPilih.add(bawahPilih, BorderLayout.SOUTH);

        Runnable muatKandidat = () -> {
            modelPilih.setRowCount(0);
            for (Object[] kandidat : cariKandidatKhanza(namaLis, txtCariPilih.getText().trim())) {
                modelPilih.addRow(kandidat);
            }
            if (modelPilih.getRowCount() > 0) tablePilih.setRowSelectionInterval(0, 0);
        };
        muatKandidat.run();

        txtCariPilih.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { muatKandidat.run(); }
            @Override public void removeUpdate(DocumentEvent e) { muatKandidat.run(); }
            @Override public void changedUpdate(DocumentEvent e) { muatKandidat.run(); }
        });

        btnBatal.addActionListener(e -> dlgPilih.dispose());
        btnPetakan.addActionListener(e -> {
            int[] baris = tablePilih.getSelectedRows();
            if (baris.length == 0) {
                JOptionPane.showMessageDialog(dlgPilih, "Pilih dulu satu atau lebih pemeriksaan Khanza.");
                return;
            }
            StringBuilder daftarNama = new StringBuilder();
            List<String> idTemplateTerpilih = new ArrayList<>();
            List<String> namaTerpilih = new ArrayList<>();
            for (int b : baris) {
                idTemplateTerpilih.add(String.valueOf(modelPilih.getValueAt(b, 0)));
                namaTerpilih.add(String.valueOf(modelPilih.getValueAt(b, 1)));
                if (daftarNama.length() > 0) daftarNama.append(", ");
                daftarNama.append(modelPilih.getValueAt(b, 1)).append(" (").append(modelPilih.getValueAt(b, 0)).append(")");
            }
            int konfirmasi = JOptionPane.showConfirmDialog(dlgPilih,
                "Petakan \"" + labelDialog + "\" (" + lisCode + ") ke " + idTemplateTerpilih.size() + " id_template berikut?\n" + daftarNama,
                "Konfirmasi Pemetaan", JOptionPane.YES_NO_OPTION);
            if (konfirmasi != JOptionPane.YES_OPTION) return;

            if (Boolean.TRUE.equals(onPilih.apply(idTemplateTerpilih, namaTerpilih))) dlgPilih.dispose();
        });

        dlgPilih.setVisible(true);
    }

    private void petakanTerpilihKemampuan() {
        List<Integer> baris = new ArrayList<>();
        for (int i = 0; i < modelKemampuan.getRowCount(); i++) {
            if (Boolean.TRUE.equals(modelKemampuan.getValueAt(i, 5))) baris.add(i);
        }
        if (baris.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Centang minimal satu pemeriksaan dulu (kolom Kirim).");
            return;
        }
        bukaTinjauPetakanBanyak(baris);
    }

    /**
     * Tinjau tebakan Khanza untuk BANYAK pemeriksaan LIS sekaligus sebelum
     * benar-benar dikirim -- dipanggil dari "Petakan yang Dicentang...".
     * Tiap baris yang dicentang di tabel Kemampuan Alat diberi tebakan
     * otomatis (skor kecocokan nama tertinggi dari cariKandidatKhanza());
     * baris tanpa kandidat sama sekali (skor 0) DIBIARKAN TIDAK TERCENTANG
     * di sini -- petugas harus klik dua kali untuk cari manual dulu sebelum
     * baris itu ikut terkirim, supaya tidak ada tebakan asal-asalan yang
     * lolos begitu saja.
     */
    private void bukaTinjauPetakanBanyak(List<Integer> barisModelKemampuan) {
        JDialog dlgTinjau = new JDialog(this, "Tinjau Pemetaan (" + barisModelKemampuan.size() + " pemeriksaan)", true);
        dlgTinjau.setSize(800, 480);
        dlgTinjau.setLocationRelativeTo(this);
        dlgTinjau.setLayout(new BorderLayout());

        // Kolom: 0 Kirim, 1 Kode LIS, 2 Pemeriksaan (Alat), 3 id_template
        // tebakan (bisa lebih dari satu, dipisah koma -- lihat catatan
        // multi-id_template di pilihIdTemplateUntuk), 4 Nama Khanza tebakan,
        // 5 Skor. barisAsli[r] menyimpan indeks baris di modelKemampuan yang
        // sejajar dengan baris r di sini, dipakai untuk menulis balik status.
        DefaultTableModel modelTinjau = new DefaultTableModel(new Object[]{
            "Kirim", "Kode LIS", "Pemeriksaan (Alat)", "id_template Khanza", "Nama Khanza (tebakan)", "Skor"
        }, 0) {
            @Override
            public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
            @Override
            public boolean isCellEditable(int r, int c) { return c == 0; }
        };
        List<Integer> barisAsli = new ArrayList<>(barisModelKemampuan);

        for (int barisAsliIdx : barisModelKemampuan) {
            String lisCode = String.valueOf(modelKemampuan.getValueAt(barisAsliIdx, 0));
            String namaLis = String.valueOf(modelKemampuan.getValueAt(barisAsliIdx, 1));
            String alat = String.valueOf(modelKemampuan.getValueAt(barisAsliIdx, 2));
            List<Object[]> kandidat = cariKandidatKhanza(namaLis, "");
            String idTebakan = "", namaTebakan = "", skorTebakan = "-";
            boolean adaTebakan = false;
            if (!kandidat.isEmpty() && (Integer) kandidat.get(0)[3] > 0) {
                idTebakan = String.valueOf(kandidat.get(0)[0]);
                namaTebakan = String.valueOf(kandidat.get(0)[1]);
                skorTebakan = String.valueOf(kandidat.get(0)[3]);
                adaTebakan = true;
            }
            modelTinjau.addRow(new Object[]{ adaTebakan, lisCode, labelKemampuan(namaLis, alat), idTebakan, namaTebakan, skorTebakan });
        }

        JTable tableTinjau = new JTable(modelTinjau);
        tableTinjau.getColumnModel().getColumn(0).setMaxWidth(50);
        aktifkanTooltipSel(tableTinjau);
        tableTinjau.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() != 2) return;
                int viewCol = tableTinjau.columnAtPoint(evt.getPoint());
                if (tableTinjau.convertColumnIndexToModel(viewCol) == 0) return;
                int viewRow = tableTinjau.rowAtPoint(evt.getPoint());
                if (viewRow < 0) return;
                int r = tableTinjau.convertRowIndexToModel(viewRow);
                int barisAsliIdx = barisAsli.get(r);
                String lisCode = String.valueOf(modelTinjau.getValueAt(r, 1));
                String namaLis = String.valueOf(modelKemampuan.getValueAt(barisAsliIdx, 1));
                String alat = String.valueOf(modelKemampuan.getValueAt(barisAsliIdx, 2));
                pilihIdTemplateUntuk(lisCode, namaLis, alat, (idTemplates, namas) -> {
                    modelTinjau.setValueAt(String.join(",", idTemplates), r, 3);
                    modelTinjau.setValueAt(String.join(", ", namas), r, 4);
                    modelTinjau.setValueAt("manual", r, 5);
                    modelTinjau.setValueAt(true, r, 0);
                    return true; // tutup dialog pencarian, balik ke tinjau
                });
            }
        });
        dlgTinjau.add(new JScrollPane(tableTinjau), BorderLayout.CENTER);

        JLabel penjelasanTinjau = new JLabel("<html>Tebakan otomatis berdasar kecocokan nama. "
            + "Baris tanpa tebakan (id_template kosong, tidak dicentang) perlu <b>klik dua kali</b> "
            + "untuk cari manual dulu sebelum ikut dikirim. Periksa semua tebakan sebelum klik "
            + "\"Kirim Semua yang Dicentang\".</html>");
        penjelasanTinjau.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        dlgTinjau.add(penjelasanTinjau, BorderLayout.NORTH);

        JLabel lblStatusTinjau = new JLabel(" ");
        JButton btnKirimSemua = new JButton("Kirim Semua yang Dicentang");
        JButton btnTutupTinjau = new JButton("Tutup");
        JPanel bawahTinjau = new JPanel(new BorderLayout());
        bawahTinjau.add(lblStatusTinjau, BorderLayout.WEST);
        JPanel tombolTinjau = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolTinjau.add(btnKirimSemua);
        tombolTinjau.add(btnTutupTinjau);
        bawahTinjau.add(tombolTinjau, BorderLayout.EAST);
        dlgTinjau.add(bawahTinjau, BorderLayout.SOUTH);

        btnTutupTinjau.addActionListener(e -> dlgTinjau.dispose());
        btnKirimSemua.addActionListener(e -> {
            int berhasil = 0, gagal = 0, dilewati = 0;
            StringBuilder pesanGagal = new StringBuilder();
            for (int r = 0; r < modelTinjau.getRowCount(); r++) {
                if (!Boolean.TRUE.equals(modelTinjau.getValueAt(r, 0))) { dilewati++; continue; }
                String idTemplateGabung = String.valueOf(modelTinjau.getValueAt(r, 3)).trim();
                if (idTemplateGabung.isEmpty()) { dilewati++; continue; }
                String lisCode = String.valueOf(modelTinjau.getValueAt(r, 1));
                int barisAsliIdx = barisAsli.get(r);
                List<String> berhasilMapped = new ArrayList<>();
                boolean semuaSukses = true;
                for (String idTemplate : idTemplateGabung.split("\\s*,\\s*")) {
                    if (idTemplate.isEmpty()) continue;
                    if (petakanLangsung(lisCode, idTemplate, false)) {
                        berhasilMapped.add(idTemplate);
                    } else {
                        semuaSukses = false;
                    }
                }
                if (!berhasilMapped.isEmpty()) {
                    String kodeSebelumnya = String.valueOf(modelKemampuan.getValueAt(barisAsliIdx, 3));
                    List<String> gabung = new ArrayList<>(berhasilMapped);
                    if (!kodeSebelumnya.equals("-") && !kodeSebelumnya.trim().equals("")) gabung.add(0, kodeSebelumnya);
                    modelKemampuan.setValueAt(String.join(", ", gabung), barisAsliIdx, 3);
                    modelKemampuan.setValueAt("Sudah dipetakan", barisAsliIdx, 4);
                    modelKemampuan.setValueAt(false, barisAsliIdx, 5); // sudah terkirim -- lepas centang di tabel utama
                }
                if (semuaSukses) berhasil++; else { gagal++; pesanGagal.append(lisCode).append("\n"); }
            }
            terapkanFilterKemampuan();
            lblStatusTinjau.setText(berhasil + " berhasil, " + gagal + " gagal, " + dilewati + " dilewati (tidak dicentang/tanpa tebakan).");
            if (gagal > 0) {
                JOptionPane.showMessageDialog(dlgTinjau, "Sebagian gagal -- lihat konsol untuk detail pesan error:\n" + pesanGagal, "Ada yang gagal", JOptionPane.WARNING_MESSAGE);
            }
            if (gagal == 0 && berhasil > 0) dlgTinjau.dispose();
        });

        dlgTinjau.setVisible(true);
    }

    /**
     * Cari pemeriksaan Khanza yang paling mirip namanya dengan nama
     * pemeriksaan LIS, diurutkan skor kecocokan (jumlah kata yang sama)
     * tertinggi dulu. Kalau ada kata kunci pencarian manual, dipakai untuk
     * filter LIKE dulu di database, tebakan otomatis tetap berlaku di
     * dalam hasil filter itu.
     */
    private List<Object[]> cariKandidatKhanza(String namaLis, String kataCari) {
        List<Object[]> hasil = new ArrayList<>();
        java.util.Set<String> kataLis = tokenisasi(namaLis);
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // Join ke jns_perawatan_lab supaya nama paketnya ikut tampil --
            // tanpa ini, id_template dengan nama sama (mis. tiga baris "pH"
            // dari URIN LENGKAP/URIN RUTIN/paket lain) tidak bisa dibedakan
            // sama sekali di dialog pemilihan, padahal rentang rujukan &
            // kd_jenis_prw-nya beda-beda.
            String sql = "select template_laboratorium.id_template, template_laboratorium.Pemeriksaan, "
                + "template_laboratorium.satuan, jns_perawatan_lab.nm_perawatan "
                + "from template_laboratorium "
                + "left join jns_perawatan_lab on jns_perawatan_lab.kd_jenis_prw = template_laboratorium.kd_jenis_prw";
            if (!kataCari.equals("")) sql += " where template_laboratorium.Pemeriksaan like ?";
            ps = koneksi.prepareStatement(sql);
            if (!kataCari.equals("")) ps.setString(1, "%" + kataCari + "%");
            rs = ps.executeQuery();
            List<Object[]> sementara = new ArrayList<>();
            while (rs.next()) {
                String nama = rs.getString("Pemeriksaan");
                int skor = hitungSkor(kataLis, tokenisasi(nama));
                sementara.add(new Object[]{ rs.getString("id_template"), nama, rs.getString("satuan"), skor, kosong(rs.getString("nm_perawatan")) });
            }
            sementara.sort((a, b) -> {
                int skorA = (Integer) a[3], skorB = (Integer) b[3];
                if (skorA != skorB) return skorB - skorA;
                return String.valueOf(a[1]).compareToIgnoreCase(String.valueOf(b[1]));
            });
            // Tanpa kata kunci manual, batasi biar dialog tidak memuat semua
            // ribuan baris template_laboratorium sekaligus -- tebakan
            // otomatis (skor tinggi) sudah cukup di 200 teratas.
            int batas = kataCari.equals("") ? 200 : sementara.size();
            for (int i = 0; i < Math.min(batas, sementara.size()); i++) hasil.add(sementara.get(i));
        } catch (Exception e) {
            System.out.println("Notif cari kandidat mapping : " + e);
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
        }
        return hasil;
    }

    private java.util.Set<String> tokenisasi(String s) {
        java.util.Set<String> hasil = new java.util.HashSet<>();
        if (s == null) return hasil;
        for (String kata : s.toLowerCase().split("[^a-z0-9]+")) {
            if (kata.length() >= 2) hasil.add(kata);
        }
        return hasil;
    }

    private int hitungSkor(java.util.Set<String> a, java.util.Set<String> b) {
        int skor = 0;
        for (String kata : a) if (b.contains(kata)) skor++;
        return skor;
    }

    /**
     * Tempelkan lis_code (yang SUDAH ada & terhubung alat di GeuLIS)
     * langsung ke id_template Khanza yang dipilih, lewat endpoint khusus --
     * BUKAN lewat POST /test-catalog biasa, karena itu mencocokkan/membuat
     * lab_tests dari kode yang DITURUNKAN otomatis dari nama, dan hampir
     * pasti tidak akan cocok dengan kode alat asli seperti "BE-ecf"
     * (berisiko membuat entri duplikat, bukan menempel ke yang sudah ada).
     *
     * Endpoint POST /test-catalog/map (commit GeuLIS 882f8e2, diuji end-to-
     * end 5 skenario -- lihat docs/BRIDGING_SIMRS.md):
     *   POST {URL}/test-catalog/map
     *   Body  : {"lis_code": "...", "id_template": "..."}
     *   201/200: {"lis_code": "...", "id_template": "...", "action": "dipetakan"|"diganti"}
     *   404   : lis_code tidak ditemukan di lab_tests (tidak pernah membuat baru)
     *   400   : field kosong
     */
    private boolean petakanLangsung(String lisCode, String idTemplate) {
        return petakanLangsung(lisCode, idTemplate, true);
    }

    /**
     * @param tampilDialogPerItem false saat dipanggil dari loop batch (mis.
     *        multi-select id_template, atau tinjau-banyak) -- satu dialog per
     *        item akan membanjiri user kalau dikirim sekaligus 10-an. Caller
     *        yang tetap wajib tampilkan satu ringkasan di akhir; kegagalan
     *        tetap tercetak ke konsol supaya tidak diam-diam hilang.
     */
    private boolean petakanLangsung(String lisCode, String idTemplate, boolean tampilDialogPerItem) {
        if (!pastikanKonfigurasi()) return false;
        try {
            String body = "{\"lis_code\":\"" + esc(lisCode) + "\",\"id_template\":\"" + esc(idTemplate) + "\"}";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-api-key", ApiKey);
            HttpEntity requestEntity = new HttpEntity(body, headers);
            new RestTemplate().exchange(URL + "/test-catalog/map", HttpMethod.POST, requestEntity, String.class);
            if (tampilDialogPerItem) JOptionPane.showMessageDialog(this, "Berhasil dipetakan: " + lisCode + " -> id_template " + idTemplate);
            return true;
        } catch (HttpClientErrorException e) {
            String pesanErr;
            try {
                JsonNode err = mapper.readTree(e.getResponseBodyAsString());
                String p = err.path("error").asText();
                pesanErr = p.equals("") ? e.getMessage() : p;
            } catch (Exception parseErr) {
                pesanErr = e.getMessage();
            }
            System.out.println("Gagal memetakan " + lisCode + " -> " + idTemplate + ": " + pesanErr);
            if (tampilDialogPerItem) JOptionPane.showMessageDialog(this, "Gagal memetakan: " + pesanErr);
            return false;
        } catch (Exception e) {
            System.out.println("Gagal konek ke GeuLIS saat memetakan " + lisCode + " -> " + idTemplate + ": " + e);
            if (tampilDialogPerItem) JOptionPane.showMessageDialog(this, "Gagal konek ke GeuLIS: " + e.getMessage());
            return false;
        }
    }

    private void muatTemplate() {
        model.setRowCount(0);
        bisaDilakukanPerIdTemplate.clear();
        String paketDipilihSebelumnya = (String) comboPaket.getSelectedItem();
        java.util.Set<String> daftarPaket = new java.util.TreeSet<>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // left join, bukan inner -- template yang kd_jenis_prw-nya tidak
            // ketemu paket manapun (data lama/yatim) tetap tampil, cuma
            // kolom Paket-nya kosong, daripada diam-diam hilang dari daftar.
            ps = koneksi.prepareStatement(
                "select template_laboratorium.id_template, template_laboratorium.Pemeriksaan, template_laboratorium.satuan, "
                + "template_laboratorium.nilai_rujukan_ld, template_laboratorium.nilai_rujukan_la, "
                + "template_laboratorium.nilai_rujukan_pd, template_laboratorium.nilai_rujukan_pa, "
                + "jns_perawatan_lab.nm_perawatan "
                + "from template_laboratorium "
                + "left join jns_perawatan_lab on jns_perawatan_lab.kd_jenis_prw = template_laboratorium.kd_jenis_prw "
                + "order by jns_perawatan_lab.nm_perawatan, template_laboratorium.Pemeriksaan");
            rs = ps.executeQuery();
            int jml = 0;
            while (rs.next()) {
                // Nama kolom Khanza menyesatkan: ld/la/pd/pa BUKAN "dari/akhir"
                // (min/maks), tapi Laki-Dewasa/Laki-Anak/Perempuan-Dewasa/
                // Perempuan-Anak -- tiap kolom SUDAH berisi satu rentang utuh
                // sendiri (mis. "40 - 50"), lihat label di DlgTemplateLaboratorium
                // ("N.Rujukan L.D.", "N.Rujukan L.A.", dst). Jangan digabung.
                String paket = kosong(rs.getString("nm_perawatan"));
                if (!paket.isEmpty()) daftarPaket.add(paket);
                model.addRow(new Object[]{
                    Boolean.FALSE,
                    rs.getString("id_template"),
                    rs.getString("Pemeriksaan"),
                    rs.getString("satuan"),
                    kosong(rs.getString("nilai_rujukan_ld")),
                    kosong(rs.getString("nilai_rujukan_la")),
                    kosong(rs.getString("nilai_rujukan_pd")),
                    kosong(rs.getString("nilai_rujukan_pa")),
                    "",
                    paket
                });
                jml++;
            }
            lblStatus.setText(jml + " pemeriksaan dimuat dari template_laboratorium.");
        } catch (Exception e) {
            lblStatus.setText("Gagal memuat template: " + e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (ps != null) ps.close(); } catch (Exception ignore) {}
        }

        comboPaket.removeAllItems();
        comboPaket.addItem(SEMUA_PAKET);
        for (String p : daftarPaket) comboPaket.addItem(p);
        // Pertahankan pilihan paket sebelumnya kalau masih ada setelah muat
        // ulang -- "Muat Ulang dari Khanza" tidak seharusnya membuang fokus
        // paket yang sedang dilihat petugas.
        if (paketDipilihSebelumnya != null && daftarPaket.contains(paketDipilihSebelumnya)) {
            comboPaket.setSelectedItem(paketDipilihSebelumnya);
        }
    }

    private String kosong(String s) { return s == null ? "" : s.trim(); }

    /**
     * Isi kolom seperti "Status GeuLIS" (nama alat + kode tes) atau "Paket"
     * (nama paket bisa panjang, mis. "HEMATOLOGI DARAH RUTIN ANAK LAKI-LAKI
     * 12 - 16 Thn") sering kepotong kalau kolomnya sempit -- tanpa ini teks
     * penuhnya sama sekali tidak bisa dibaca kecuali lebar kolom ditarik
     * manual satu-satu. Tooltip hover jadi jalan pintas paling murah untuk
     * melihat isi lengkapnya lepas dari lebar kolom.
     */
    private void aktifkanTooltipSel(JTable t) {
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (c instanceof JComponent) {
                    ((JComponent) c).setToolTipText(value == null ? null : value.toString());
                }
                return c;
            }
        });
    }

    /**
     * Pastikan URL/ApiKey terisi sebelum panggil GeuLIS. koneksiDB.java
     * memakai satu field statis (var) yang dipakai bersama SEMUA getter
     * setting Khanza -- kalau kebetulan ada getter lain jalan di thread lain
     * persis di waktu yang sama, hasilnya bisa null sesaat (bukan bug baru
     * di kelas ini). Baca ulang sekali dulu sebelum benar-benar menyerah,
     * dan cek null secara eksplisit -- JANGAN "URL.equals(...)" langsung,
     * itu yang bikin NullPointerException lolos sampai ke EDT.
     */
    private boolean pastikanKonfigurasi() {
        if (URL == null || URL.trim().equals("")) {
            try {
                URL = koneksiDB.HOSTWSGEULIS();
                ApiKey = koneksiDB.KEYWSGEULIS();
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            }
        }
        if (URL == null || URL.trim().equals("")) {
            JOptionPane.showMessageDialog(this, "HOSTWSGEULIS belum diisi di setting/database.xml.");
            return false;
        }
        if (ApiKey == null) ApiKey = "";
        return true;
    }

    // Cocokkan dua angka (boleh minus/desimal) dipisah tanda hubung, dengan
    // atau tanpa spasi -- "40 - 50", "40-50", "-2 - 2", "- 2 - 2" (tanda
    // minus dan angkanya boleh dipisah spasi, mis. Base Excess) semuanya
    // harus terbaca benar. Tanda minus dipisah grup sendiri (1 & 3) dari
    // angkanya (2 & 4) supaya "- 2" (dengan spasi) tetap kebaca sebagai
    // minus dua, bukan keliru dianggap tanda pemisah rentang.
    private static final java.util.regex.Pattern POLA_RENTANG =
        java.util.regex.Pattern.compile("(-)?\\s?(\\d+(?:\\.\\d+)?)\\s*-\\s*(-)?\\s?(\\d+(?:\\.\\d+)?)");

    /** @return {min, max} sebagai String angka, atau {null, null} kalau rentang bukan format angka (mis. kualitatif "Negatif - Negatif"). */
    private String[] ekstrakRentang(String rentang) {
        if (rentang == null || rentang.trim().equals("")) return new String[]{null, null};
        java.util.regex.Matcher m = POLA_RENTANG.matcher(rentang.trim());
        if (m.find()) {
            String min = (m.group(1) == null ? "" : "-") + m.group(2);
            String max = (m.group(3) == null ? "" : "-") + m.group(4);
            return new String[]{min, max};
        }
        return new String[]{null, null};
    }

    // Khanza cuma punya label "Dewasa"/"Anak-Anak" per gender, tanpa angka
    // batas umur eksplisit -- 18 tahun dipakai sebagai batas karena itu
    // konvensi klinis umum (dan juga contoh yang dipakai dokumentasi bridging
    // GeuLIS sendiri untuk kasus T3). Bila RS punya batas lain, sesuaikan
    // konstanta ini saja.
    private static final int BATAS_UMUR_DEWASA_TAHUN = 18;

    /**
     * Menambahkan satu entri reference_ranges (dipisah koma otomatis kalau sb
     * sudah berisi), atau tidak menambahkan apa-apa kalau rentang null (kolom
     * kosong/kualitatif di Khanza).
     *
     * "label" SENGAJA diisi angka rentangnya sendiri ("1.12 - 1.32"), BUKAN
     * nama kategori ("Anak Perempuan") -- GeuLIS mengembalikan label apa
     * adanya sebagai field "reference" di GET /result (lihat
     * docs/BRIDGING_SIMRS.md §4), jadi kalau label diisi nama kategori,
     * petugas lab di Khanza melihat teks "Anak Perempuan" sebagai nilai
     * rujukan alih-alih angka -- tidak berguna untuk interpretasi hasil.
     */
    private void tambahEntriRentang(StringBuilder sb, String gender, boolean batasBawah, String[] rentang) {
        if (rentang[0] == null || rentang[1] == null) return; // kolom kosong atau bukan format angka -- lewati, jangan kirim rentang palsu
        if (sb.length() > 0) sb.append(",");
        String label = rentang[0] + " - " + rentang[1];
        sb.append("{")
            .append("\"label\":\"").append(esc(label)).append("\",")
            .append("\"gender\":\"").append(gender).append("\",")
            .append(batasBawah ? "\"umur_min_nilai\":" : "\"umur_max_nilai\":").append(BATAS_UMUR_DEWASA_TAHUN).append(",")
            .append(batasBawah ? "\"umur_min_satuan\"" : "\"umur_max_satuan\"").append(":\"tahun\",")
            .append("\"ref_min\":").append(rentang[0]).append(",")
            .append("\"ref_max\":").append(rentang[1])
            .append("}");
    }

    private void kirimTerpilih() {
        StringBuilder body = new StringBuilder("{\"tests\":[");
        int jml = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            if (!Boolean.TRUE.equals(model.getValueAt(i, 0))) continue;
            String idTemplate = String.valueOf(model.getValueAt(i, 1));
            String nama = String.valueOf(model.getValueAt(i, 2));
            String satuan = String.valueOf(model.getValueAt(i, 3));
            // Kolom 4/6 (L/P-Dewasa) tetap dikirim sebagai reference_min/max_l/p
            // rata -- itu yang dipakai GeuLIS kalau reference_ranges di bawah
            // tidak ada yang cocok (fallback lama, tidak berubah). Kolom 5/7
            // (L/P-Anak) SEKARANG ikut dikirim lewat reference_ranges bertingkat
            // umur+gender, supaya nilai rujukan anak yang selama ini cuma
            // "info saja" di Khanza betul-betul dipakai GeuLIS saat menarik
            // hasil pasien anak.
            String[] rentangL = ekstrakRentang(String.valueOf(model.getValueAt(i, 4)));
            String[] rentangLA = ekstrakRentang(String.valueOf(model.getValueAt(i, 5)));
            String[] rentangP = ekstrakRentang(String.valueOf(model.getValueAt(i, 6)));
            String[] rentangPA = ekstrakRentang(String.valueOf(model.getValueAt(i, 7)));

            StringBuilder rentangBertingkat = new StringBuilder();
            tambahEntriRentang(rentangBertingkat, "L", true, rentangL);
            tambahEntriRentang(rentangBertingkat, "L", false, rentangLA);
            tambahEntriRentang(rentangBertingkat, "P", true, rentangP);
            tambahEntriRentang(rentangBertingkat, "P", false, rentangPA);

            if (jml > 0) body.append(",");
            body.append("{")
                .append("\"id_template\":\"").append(esc(idTemplate)).append("\",")
                .append("\"name\":\"").append(esc(nama)).append("\",")
                .append("\"unit\":\"").append(esc(satuan)).append("\",")
                .append("\"reference_min_l\":").append(rentangL[0] == null ? "null" : rentangL[0]).append(",")
                .append("\"reference_max_l\":").append(rentangL[1] == null ? "null" : rentangL[1]).append(",")
                .append("\"reference_min_p\":").append(rentangP[0] == null ? "null" : rentangP[0]).append(",")
                .append("\"reference_max_p\":").append(rentangP[1] == null ? "null" : rentangP[1]).append(",")
                .append("\"reference_ranges\":[").append(rentangBertingkat).append("]")
                .append("}");
            jml++;
        }
        body.append("]}");

        if (jml == 0) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu pemeriksaan dulu (centang kolom Kirim).");
            return;
        }
        if (!pastikanKonfigurasi()) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
            "Kirim " + jml + " pemeriksaan ke GeuLIS?\nNilai rujukan dari Khanza (termasuk nilai anak, bila diisi) akan MENIMPA nilai rujukan di GeuLIS untuk pemeriksaan yang sudah pernah dipetakan.",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-api-key", ApiKey);
            HttpEntity requestEntity = new HttpEntity(body.toString(), headers);
            String respBody = new RestTemplate().exchange(URL + "/test-catalog", HttpMethod.POST, requestEntity, String.class).getBody();
            JsonNode root = mapper.readTree(respBody);
            JsonNode hasil = root.path("tests");

            Map<String, JsonNode> perIdTemplate = new HashMap<>();
            if (hasil.isArray()) {
                for (JsonNode h : hasil) perIdTemplate.put(h.path("id_template").asText(), h);
            }
            int berhasil = 0, gagal = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                String idTemplate = String.valueOf(model.getValueAt(i, 1));
                JsonNode h = perIdTemplate.get(idTemplate);
                if (h == null) continue;
                String action = h.path("action").asText();
                JsonNode warn = h.path("warnings");
                String ket = terjemahkanAksi(action);
                if (warn.isArray() && warn.size() > 0) {
                    ket += " ⚠ " + warn.get(0).asText();
                }
                model.setValueAt(ket, i, 8);
                if (action.equals("skipped")) gagal++; else berhasil++;
            }
            lblStatus.setText("Sinkronisasi selesai -- " + berhasil + " berhasil, " + gagal + " dilewati dari " + jml + " yang dikirim.");
        } catch (HttpClientErrorException e) {
            try {
                JsonNode err = mapper.readTree(e.getResponseBodyAsString());
                String pesanErr = err.path("error").asText();
                JOptionPane.showMessageDialog(this, "Gagal: " + (pesanErr.equals("") ? e.getMessage() : pesanErr));
            } catch (Exception parseErr) {
                JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
            }
        } catch (Exception e) {
            if (e.toString().contains("UnknownHostException") || e.toString().contains("ConnectException")) {
                JOptionPane.showMessageDialog(this, "Koneksi ke server GeuLIS terputus...!");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal konek ke GeuLIS: " + e.getMessage());
            }
        }
    }

    /**
     * Ambil daftar id_template yang sedang dicentang di kolom "Kirim" --
     * dipakai bersama oleh kirimTerpilih() (tidak langsung, method sendiri)
     * dan dua aksi hapus mapping di bawah, supaya cara memilih baris konsisten
     * di seluruh tab ini: centang dulu, baru pilih aksi.
     */
    private List<String> idTemplateTerpilih() {
        List<String> daftar = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) daftar.add(String.valueOf(model.getValueAt(i, 1)));
        }
        return daftar;
    }

    /**
     * "Sync Ulang yang Sudah Terkirim" -- centang otomatis semua pemeriksaan
     * yang SUDAH PERNAH terkirim/dipetakan ke GeuLIS sebelumnya (bukan
     * "Belum ada di GeuLIS"), lalu langsung kirim ulang lewat kirimTerpilih()
     * (satu dialog konfirmasi yang sudah ada di sana, tidak diulang di sini).
     *
     * Dipakai kalau ada perubahan yang perlu didorong ke SEMUA pemeriksaan
     * yang sudah pernah disinkron -- mis. perbaikan reference_ranges anak,
     * atau field baru -- tanpa perlu centang manual satu-satu lagi. Status
     * "sudah pernah terkirim" ditentukan dari GeuLIS langsung (cekStatusGeulis(),
     * dipanggil ulang di sini supaya tidak mengandalkan status basi dari
     * pemuatan sebelumnya), bukan dari state lokal Khanza.
     */
    private void syncUlangTerkirim() {
        if (!pastikanKonfigurasi()) return;
        cekStatusGeulis();

        int jml = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            String status = String.valueOf(model.getValueAt(i, 8));
            boolean sudahTerkirim = !status.equals("") && !status.equals("Belum ada di GeuLIS");
            model.setValueAt(sudahTerkirim, i, 0);
            if (sudahTerkirim) jml++;
        }
        if (jml == 0) {
            JOptionPane.showMessageDialog(this, "Belum ada pemeriksaan yang pernah terkirim ke GeuLIS -- tidak ada yang disync ulang.");
            return;
        }
        kirimTerpilih();
    }

    private void nonaktifkanTerpilih() {
        hapusMappingTerpilih(false);
    }

    private void hapusPermanenTerpilih() {
        hapusMappingTerpilih(true);
    }

    /**
     * DELETE /test-catalog/{id_template} per pemeriksaan yang dicentang.
     *
     * permanen=false (default aman): ?mode=deactivate -- mapping cuma
     * dimatikan (is_active=0) di simrs_mappings, GeuLIS tidak menyentuh
     * lab_tests-nya sama sekali. Bisa dihidupkan lagi kapan saja dengan
     * kirim ulang lewat "Kirim yang Dipilih ke GeuLIS" (id_template yang sama
     * otomatis mengaktifkan lagi mapping yang dinonaktifkan).
     *
     * permanen=true: baris simrs_mappings BENAR-BENAR dihapus. Kalau itu
     * satu-satunya mapping yang menunjuk ke kode tes itu (tidak dipakai
     * id_template lain, tidak terhubung alat, tidak punya riwayat hasil),
     * GeuLIS ikut menonaktifkan lab_tests-nya sendiri -- makanya jalur ini
     * dikonfirmasi terpisah dan lebih tegas daripada nonaktifkan biasa.
     */
    private void hapusMappingTerpilih(boolean permanen) {
        List<String> dipilih = idTemplateTerpilih();
        if (dipilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu pemeriksaan dulu (centang kolom Kirim).");
            return;
        }
        if (!pastikanKonfigurasi()) return;

        String pesanKonfirmasi = permanen
            ? "HAPUS PERMANEN mapping untuk " + dipilih.size() + " pemeriksaan terpilih dari GeuLIS?\n\n"
              + "Ini TIDAK sekadar berhenti pakai sementara -- kalau ini satu-satunya mapping yang "
              + "menunjuk ke kode tes itu, kode tesnya sendiri ikut dinonaktifkan di GeuLIS. "
              + "Kalau cuma ingin berhenti pakai sementara (bisa diaktifkan lagi nanti), "
              + "batalkan ini dan pakai \"Nonaktifkan Mapping Terpilih\" saja."
            : "Nonaktifkan mapping untuk " + dipilih.size() + " pemeriksaan terpilih?\n\n"
              + "Reversibel -- bisa diaktifkan lagi kapan saja dengan mengirim ulang lewat "
              + "\"Kirim yang Dipilih ke GeuLIS\".";
        int konfirmasi = JOptionPane.showConfirmDialog(this, pesanKonfirmasi,
            permanen ? "Konfirmasi Hapus Permanen" : "Konfirmasi Nonaktifkan",
            JOptionPane.YES_NO_OPTION, permanen ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        HttpHeaders headers = new HttpHeaders();
        headers.add("x-api-key", ApiKey);
        HttpEntity requestEntity = new HttpEntity(headers);

        int berhasil = 0, gagal = 0;
        StringBuilder pesanGagal = new StringBuilder();
        for (String idTemplate : dipilih) {
            try {
                String url = URL + "/test-catalog/" + idTemplate + (permanen ? "" : "?mode=deactivate");
                new RestTemplate().exchange(url, HttpMethod.DELETE, requestEntity, String.class);
                berhasil++;
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (idTemplate.equals(String.valueOf(model.getValueAt(i, 1)))) {
                        model.setValueAt(permanen ? "Dihapus dari GeuLIS" : "Dinonaktifkan (bisa diaktifkan lagi)", i, 8);
                        break;
                    }
                }
            } catch (HttpClientErrorException e) {
                gagal++;
                String pesanErr;
                try {
                    pesanErr = mapper.readTree(e.getResponseBodyAsString()).path("error").asText();
                } catch (Exception parseErr) {
                    pesanErr = e.getMessage();
                }
                pesanGagal.append(idTemplate).append(": ").append(pesanErr.isEmpty() ? e.getMessage() : pesanErr).append("\n");
            } catch (Exception e) {
                gagal++;
                pesanGagal.append(idTemplate).append(": ").append(e.getMessage()).append("\n");
            }
        }
        lblStatus.setText((permanen ? "Hapus permanen" : "Nonaktifkan") + " selesai -- " + berhasil + " berhasil, " + gagal + " gagal.");
        if (gagal > 0) {
            JOptionPane.showMessageDialog(this, "Sebagian gagal:\n" + pesanGagal, "Ada yang gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String terjemahkanAksi(String action) {
        switch (action) {
            case "created": return "Dibuat baru di GeuLIS";
            case "updated": return "Rujukan diperbarui";
            case "recreated": return "Dibuat ulang (kode lama hilang)";
            case "linked": return "Ditautkan ke tes yang sudah ada";
            case "skipped": return "Dilewati (data tidak lengkap)";
            default: return action;
        }
    }

    private void cekStatusGeulis() {
        if (!pastikanKonfigurasi()) return;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add("x-api-key", ApiKey);
            HttpEntity requestEntity = new HttpEntity(headers);
            String respBody = new RestTemplate().exchange(URL + "/test-catalog", HttpMethod.GET, requestEntity, String.class).getBody();
            JsonNode root = mapper.readTree(respBody);
            JsonNode tests = root.path("tests");

            Map<String, JsonNode> byIdTemplate = new HashMap<>();
            if (tests.isArray()) {
                for (JsonNode t : tests) {
                    JsonNode ids = t.path("mapped_id_templates");
                    if (ids.isArray()) {
                        for (JsonNode idn : ids) byIdTemplate.put(idn.asText(), t);
                    }
                }
            }
            bisaDilakukanPerIdTemplate.clear();
            int bisaDilakukan = 0, terdaftarSaja = 0, belum = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                String idTemplate = String.valueOf(model.getValueAt(i, 1));
                JsonNode t = byIdTemplate.get(idTemplate);
                if (t != null) {
                    boolean terhubungAlat = t.path("instrument_linked").asBoolean(false);
                    String kodeLis = t.path("lis_code").asText();
                    String status;
                    if (terhubungAlat) {
                        String namaAlat = t.path("instrument").asText();
                        status = "✓ Bisa dilakukan di GeuLIS -- " + (namaAlat.equals("") ? "alat terhubung" : namaAlat) + " (" + kodeLis + ")";
                        bisaDilakukan++;
                    } else {
                        status = "Terdaftar di GeuLIS, belum terhubung alat (" + kodeLis + ")";
                        terdaftarSaja++;
                    }
                    bisaDilakukanPerIdTemplate.put(idTemplate, terhubungAlat);
                    model.setValueAt(status, i, 8);
                } else {
                    model.setValueAt("Belum ada di GeuLIS", i, 8);
                    bisaDilakukanPerIdTemplate.put(idTemplate, false);
                    belum++;
                }
            }
            lblStatus.setText("Status diperbarui -- " + bisaDilakukan + " sudah bisa dilakukan di GeuLIS, "
                + terdaftarSaja + " terdaftar tapi belum ke alat, " + belum + " belum ada di GeuLIS.");
            terapkanFilter();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil status dari GeuLIS: " + e.getMessage());
        }
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    /** Pembuka cepat untuk dipanggil dari menu/tombol lain. */
    public static void buka(java.awt.Frame parent) {
        SwingUtilities.invokeLater(() -> {
            DlgSinkronisasiKatalogGeuLIS dlg = new DlgSinkronisasiKatalogGeuLIS(parent, false);
            dlg.setVisible(true);
        });
    }
}
