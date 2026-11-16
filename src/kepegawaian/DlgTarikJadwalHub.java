/*
 * Menarik jadwal dinas bulanan dari ZKTeco Attendance Hub ke tabel jadwal_pegawai SIMRS.
 *
 * Alurnya: pilih bulan dan bagian, ambil dari Hub (GET /api/v1/jadwal, kunci API cakupan "jadwal"), cocokkan kode shift Hub
 * (P, S, M, ...) dengan shift SIMRS (Pagi, Siang, Malam, ...) di tabel pemetaan, periksa pratinjau, lalu simpan.
 * Hub hanya dibaca; yang ditulis hanya jadwal_pegawai (satu baris per pegawai per bulan, menggantikan baris bulan itu) dan
 * tabel kecil pemetaan shift (set_zkteco_hub_shift) agar pemetaan tidak perlu diisi ulang. Pegawai dicocokkan lewat NIK.
 * Kode yang tidak dipetakan (libur, cuti, dll.) disimpan kosong di SIMRS.
 */
package kepegawaian;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.akses;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class DlgTarikJadwalHub extends javax.swing.JDialog {
    private static final String LEWATI = "(lewati: kosong)";
    private static final String[] NAMA_BULAN = {"01 Januari", "02 Februari", "03 Maret", "04 April", "05 Mei", "06 Juni",
        "07 Juli", "08 Agustus", "09 September", "10 Oktober", "11 November", "12 Desember"};

    private final Connection koneksi = koneksiDB.condb();
    private final ObjectMapper mapper = new ObjectMapper();
    private final JTextField tfUrl = new widget.TextBox();
    private final JComboBox<String> cbBulan = new JComboBox<String>(NAMA_BULAN);
    private final JSpinner spTahun;
    private final JComboBox<String> cbBagian = new JComboBox<String>();
    private final JButton btnBagian = new JButton("Muat Daftar Bagian");
    private final JButton btnAmbil = new JButton("Ambil dari Hub");
    private final JButton btnSimpan = new JButton("Simpan ke Jadwal Pegawai SIMRS");
    private final JButton btnJam = new JButton("Sinkron Jam Presensi (Jam Jaga) …");
    private final JLabel lblStatus = new JLabel(" ");
    private final JTextArea taLog = new JTextArea();
    private final DefaultTableModel mdlMap = new DefaultTableModel(new Object[]{"Kode Hub", "Nama di Hub", "Jam di Hub", "Hari", "Shift SIMRS"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 4;
        }
    };
    private final DefaultTableModel mdlPeg = new DefaultTableModel(new Object[]{"NIK", "Nama", "Di SIMRS", "Hari terisi", "Hari dilewati", "Jadwal lama SIMRS"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tblMap = new JTable(mdlMap);
    private final JTable tblPeg = new JTable(mdlPeg);
    private final SimpleDateFormat jam = new SimpleDateFormat("HH:mm:ss");
    private final List<String> opsiShift = new ArrayList<String>();

    private JsonNode hasil;                 // jawaban terakhir dari Hub (data)
    private final Map<String, String[]> idPegawai = new HashMap<String, String[]>(); // nik -> {id, departemen}

    public DlgTarikJadwalHub(java.awt.Window parent, boolean modal) {
        super(parent, modal ? ModalityType.APPLICATION_MODAL : ModalityType.MODELESS);
        setTitle("::[ Tarik Jadwal Dinas dari ZKTeco Attendance Hub ]::");
        Calendar c = Calendar.getInstance();
        spTahun = new JSpinner(new SpinnerNumberModel(c.get(Calendar.YEAR), 2000, 2100, 1));
        spTahun.setEditor(new JSpinner.NumberEditor(spTahun, "#"));
        cbBulan.setSelectedIndex(c.get(Calendar.MONTH));
        bangunTampilan();
        muatOpsiShift();
        String u = koneksiDB.HOSTWSZKTECO();
        tfUrl.setText(u == null ? "" : u);
        log(tfUrl.getText().trim().isEmpty() || kunci().isEmpty()
                ? "Pengaturan belum lengkap: isi HOSTWSZKTECO dan KEYWSZKTECO di setting/database.xml. Kunci API Hub harus bercakupan \"jadwal\"."
                : "Pengaturan dibaca dari setting/database.xml. Klik Muat Daftar Bagian.");
    }

    // ---------------------------------------------------------------- tampilan

    private void bangunTampilan() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel();
        atas.setLayout(new javax.swing.BoxLayout(atas, javax.swing.BoxLayout.Y_AXIS));
        atas.setBorder(BorderFactory.createTitledBorder("Sumber"));
        tfUrl.setEditable(false);
        tfUrl.setColumns(22);
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        baris1.add(new JLabel("Hub"));
        baris1.add(tfUrl);
        baris1.add(btnBagian);
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        baris2.add(new JLabel("Bulan"));
        baris2.add(cbBulan);
        baris2.add(spTahun);
        baris2.add(new JLabel("  Bagian"));
        cbBagian.setPreferredSize(new Dimension(240, 24));
        baris2.add(cbBagian);
        baris2.add(btnAmbil);
        atas.add(baris1);
        atas.add(baris2);

        JPanel petaPanel = new JPanel(new BorderLayout(4, 4));
        petaPanel.setBorder(BorderFactory.createTitledBorder("Pemetaan kode shift Hub ke shift SIMRS (bisa diubah; tersimpan setelah Simpan)"));
        JScrollPane spMap = new JScrollPane(tblMap);
        spMap.setPreferredSize(new Dimension(100, 130));
        petaPanel.add(spMap, BorderLayout.CENTER);

        JPanel pegPanel = new JPanel(new BorderLayout(4, 4));
        pegPanel.setBorder(BorderFactory.createTitledBorder("Pratinjau pegawai"));
        tblPeg.setFillsViewportHeight(true);
        tblPeg.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lb = {150, 230, 200, 90, 100, 150};
        for (int i = 0; i < lb.length; i++) {
            tblPeg.getColumnModel().getColumn(i).setPreferredWidth(lb[i]);
        }
        pegPanel.add(lblStatus, BorderLayout.NORTH);
        pegPanel.add(new JScrollPane(tblPeg), BorderLayout.CENTER);

        taLog.setEditable(false);
        taLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        taLog.setLineWrap(true);
        taLog.setWrapStyleWord(true);
        JScrollPane spLog = new JScrollPane(taLog);
        spLog.setPreferredSize(new Dimension(100, 110));
        JPanel bawah = new JPanel(new BorderLayout(4, 4));
        bawah.setBorder(BorderFactory.createTitledBorder("Hasil"));
        bawah.add(spLog, BorderLayout.CENTER);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnSimpan.setEnabled(false);
        btnJam.setEnabled(false);
        btnJam.setToolTipText("Isi/perbarui Jam Presensi SIMRS (jam masuk dan pulang tiap shift per departemen) dari jam shift di Hub");
        tombol.add(btnJam);
        tombol.add(btnSimpan);
        bawah.add(tombol, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(8, 8));
        tengah.add(petaPanel, BorderLayout.NORTH);
        tengah.add(pegPanel, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnBagian.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { muatBagian(); }
        });
        btnAmbil.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { ambil(); }
        });
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { simpan(); }
        });
        btnJam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { sinkronJam(); }
        });
        setSize(1020, 720);
        setLocationRelativeTo(getOwner());
    }

    private void log(String s) {
        taLog.append("[" + jam.format(new Date()) + "] " + s + "\n");
        taLog.setCaretPosition(taLog.getDocument().getLength());
    }

    private void sibuk(boolean ya) {
        btnBagian.setEnabled(!ya);
        btnAmbil.setEnabled(!ya);
        if (ya) {
            btnSimpan.setEnabled(false);
            btnJam.setEnabled(false);
        }
        setCursor(ya ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR) : java.awt.Cursor.getDefaultCursor());
    }

    // ---------------------------------------------------------------- pengaturan, HTTP

    private String kunci() {
        String k = koneksiDB.KEYWSZKTECO();
        return k == null ? "" : k.trim();
    }

    private String urlDasar() {
        String u = tfUrl.getText().trim();
        if (u.length() > 0 && !u.toLowerCase().startsWith("http://") && !u.toLowerCase().startsWith("https://")) {
            u = "http://" + u;
        }
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        return u;
    }

    private boolean siap() {
        if (urlDasar().length() < 8 || kunci().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi HOSTWSZKTECO dan KEYWSZKTECO di setting/database.xml (kunci API Hub dengan cakupan \"jadwal\").");
            return false;
        }
        return true;
    }

    private String ambilJson(String path) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(urlDasar() + path).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(60000);
        c.setRequestProperty("Authorization", "Bearer " + kunci());
        c.setRequestProperty("Accept", "application/json");
        int kode = c.getResponseCode();
        InputStream is = kode >= 400 ? c.getErrorStream() : c.getInputStream();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        if (is != null) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            is.close();
        }
        String isi = new String(bos.toByteArray(), StandardCharsets.UTF_8);
        if (kode != 200) {
            String e = "";
            try {
                e = txt(mapper.readTree(isi).path("error"));
            } catch (Exception ignore) {
            }
            throw new Exception("HTTP " + kode + ": " + (e.isEmpty() ? isi : e)
                    + (kode == 403 ? " (kunci API perlu cakupan jadwal; buat di menu Integrasi Hub)" : ""));
        }
        return isi;
    }

    /** Teks node, "" bila kosong/tidak ada (asText(String) baru ada di Jackson 2.4 ke atas; di sini mengikuti versi Jackson lama bawaan Khanza). */
    private static String txt(JsonNode n) {
        return n == null || n.isMissingNode() || n.isNull() ? "" : n.asText();
    }

    private static String q(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    // ---------------------------------------------------------------- shift SIMRS & pemetaan

    private void muatOpsiShift() {
        opsiShift.clear();
        opsiShift.add(LEWATI);
        try (Statement st = koneksi.createStatement(); ResultSet rs = st.executeQuery("SHOW COLUMNS FROM jam_jaga LIKE 'shift'")) {
            if (rs.next()) {
                String tipe = rs.getString("Type"); // enum('Pagi','Pagi2',...)
                int a = tipe.indexOf('('), b = tipe.lastIndexOf(')');
                if (a > 0 && b > a) {
                    for (String v : tipe.substring(a + 1, b).split(",")) {
                        v = v.trim();
                        if (v.startsWith("'") && v.endsWith("'") && v.length() >= 2) {
                            opsiShift.add(v.substring(1, v.length() - 1));
                        }
                    }
                }
            }
        } catch (Exception e) {
            log("Gagal membaca daftar shift SIMRS: " + e.getMessage());
        }
        JComboBox<String> cb = new JComboBox<String>(opsiShift.toArray(new String[0]));
        tblMap.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(cb));
        int[] lb = {80, 200, 130, 60, 200};
        for (int i = 0; i < lb.length; i++) {
            tblMap.getColumnModel().getColumn(i).setPreferredWidth(lb[i]);
        }
    }

    private void pastikanTabelPeta() throws Exception {
        try (Statement st = koneksi.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS set_zkteco_hub_shift ("
                    + "kode_hub VARCHAR(10) NOT NULL,"
                    + "shift_simrs VARCHAR(30) NOT NULL DEFAULT '',"
                    + "PRIMARY KEY (kode_hub)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
    }

    private Map<String, String> petaTersimpan() {
        Map<String, String> m = new HashMap<String, String>();
        try {
            pastikanTabelPeta();
            try (Statement st = koneksi.createStatement(); ResultSet rs = st.executeQuery("SELECT kode_hub, shift_simrs FROM set_zkteco_hub_shift")) {
                while (rs.next()) {
                    m.put(rs.getString(1), rs.getString(2));
                }
            }
        } catch (Exception e) {
            log("Pemetaan tersimpan tidak terbaca: " + e.getMessage());
        }
        return m;
    }

    /** Tebakan awal berdasarkan jam shift di Hub: malam (lintas hari / masuk >= 19:00), pagi (05-11), siang (11-19). */
    static String tebakShift(JsonNode sh, List<String> opsi) {
        if (sh == null || !"kerja".equals(txt(sh.path("kategori")))) {
            return LEWATI;
        }
        String jm = txt(sh.path("jam_masuk"));
        if (jm.length() < 2) {
            return LEWATI;
        }
        int h;
        try {
            h = Integer.parseInt(jm.substring(0, 2));
        } catch (Exception e) {
            return LEWATI;
        }
        String nama = sh.path("lintas_hari").asInt(0) == 1 || h >= 19 || h < 4 ? "Malam" : (h < 11 ? "Pagi" : "Siang");
        return opsi.contains(nama) ? nama : LEWATI;
    }

    // ---------------------------------------------------------------- ambil dari Hub

    private String bulanTerpilih() {
        return String.format("%04d-%02d", ((Number) spTahun.getValue()).intValue(), cbBulan.getSelectedIndex() + 1);
    }

    private void muatBagian() {
        if (!siap()) {
            return;
        }
        sibuk(true);
        log("Memuat daftar bagian …");
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                JsonNode d = mapper.readTree(ambilJson("/api/v1/bagian")).path("data");
                List<String> l = new ArrayList<String>();
                for (JsonNode n : d) {
                    l.add(n.path("nama").asText());
                }
                return l;
            }

            @Override
            protected void done() {
                try {
                    List<String> l = get();
                    cbBagian.removeAllItems();
                    for (String s : l) {
                        cbBagian.addItem(s);
                    }
                    log(l.size() + " bagian dimuat.");
                } catch (Exception e) {
                    log("GAGAL: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
                }
                sibuk(false);
            }
        }.execute();
    }

    private void ambil() {
        if (!siap()) {
            return;
        }
        final String bagian = cbBagian.getSelectedItem() == null ? "" : cbBagian.getSelectedItem().toString();
        if (bagian.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih bagian dulu (klik Muat Daftar Bagian).");
            return;
        }
        final String bulan = bulanTerpilih();
        sibuk(true);
        log("Mengambil jadwal " + bagian + " bulan " + bulan + " …");
        new SwingWorker<JsonNode, Void>() {
            @Override
            protected JsonNode doInBackground() throws Exception {
                return mapper.readTree(ambilJson("/api/v1/jadwal?bagian=" + q(bagian) + "&bulan=" + q(bulan))).path("data");
            }

            @Override
            protected void done() {
                try {
                    tampilkan(get(), bulan);
                } catch (Exception e) {
                    hasil = null;
                    log("GAGAL: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
                }
                sibuk(false);
            }
        }.execute();
    }

    private void muatPegawaiSimrs() {
        idPegawai.clear();
        try (Statement st = koneksi.createStatement(); ResultSet rs = st.executeQuery("SELECT id, nik, departemen FROM pegawai")) {
            while (rs.next()) {
                String nik = rs.getString(2);
                if (nik != null && !nik.trim().isEmpty()) {
                    idPegawai.put(nik.trim(), new String[]{rs.getString(1), rs.getString(3)});
                }
            }
        } catch (Exception e) {
            log("Gagal membaca pegawai SIMRS: " + e.getMessage());
        }
    }

    private void tampilkan(JsonNode d, String bulan) {
        hasil = d;
        mdlMap.setRowCount(0);
        mdlPeg.setRowCount(0);
        Map<String, JsonNode> shift = new LinkedHashMap<String, JsonNode>();
        for (JsonNode s : d.path("shift")) {
            shift.put(s.path("kode").asText(), s);
        }
        // kode yang dipakai + jumlah hari
        Map<String, Integer> pakai = new LinkedHashMap<String, Integer>();
        TreeSet<String> urut = new TreeSet<String>();
        for (JsonNode p : d.path("pegawai")) {
            Iterator<String> it = p.path("jadwal").fieldNames();
            while (it.hasNext()) {
                String t = it.next();
                String kode = txt(p.path("jadwal").path(t));
                if (!kode.isEmpty()) {
                    urut.add(kode);
                    Integer n = pakai.get(kode);
                    pakai.put(kode, n == null ? 1 : n + 1);
                }
            }
        }
        Map<String, String> simpan = petaTersimpan();
        for (String kode : urut) {
            JsonNode sh = shift.get(kode);
            String jamHub = sh == null || sh.path("jam_masuk").isNull() ? "-" : (sh.path("jam_masuk").asText().substring(0, 5) + " - " + sh.path("jam_pulang").asText().substring(0, 5));
            String pilih = simpan.containsKey(kode) ? (simpan.get(kode).isEmpty() ? LEWATI : simpan.get(kode)) : tebakShift(sh, opsiShift);
            if (!opsiShift.contains(pilih)) {
                pilih = LEWATI;
            }
            mdlMap.addRow(new Object[]{kode, sh == null ? "" : sh.path("nama").asText(), jamHub, pakai.get(kode), pilih});
        }
        muatPegawaiSimrs();
        refreshPratinjau();
        JsonNode st = d.path("status");
        String pem = st.path("pemeriksaan").isNull() || st.path("pemeriksaan").isMissingNode() ? "belum diperiksa HRD"
                : ("pemeriksaan HRD: " + st.path("pemeriksaan").path("status").asText()
                + (st.path("pemeriksaan").path("valid").asBoolean(false) ? "" : " (perlu diperiksa ulang)"));
        log("Diterima: " + d.path("pegawai").size() + " pegawai, status " + pem + ", " + (st.path("terkunci").asBoolean(false) ? "TERKUNCI" : "belum dikunci") + ".");
        if (!st.path("terkunci").asBoolean(false)) {
            log("Catatan: jadwal bulan ini belum dikunci HRD, bisa masih berubah. Tarik ulang bila ada perubahan.");
        }
        btnSimpan.setEnabled(akses.getjadwal_pegawai() && mdlPeg.getRowCount() > 0);
        btnJam.setEnabled(akses.getjam_masuk() && mdlPeg.getRowCount() > 0);
        if (!akses.getjadwal_pegawai()) {
            log("Akun Anda tidak berhak mengubah Jadwal Pegawai, tombol Simpan dinonaktifkan.");
        }
    }

    private Map<String, String> petaSekarang() {
        Map<String, String> m = new HashMap<String, String>();
        for (int i = 0; i < mdlMap.getRowCount(); i++) {
            String v = String.valueOf(mdlMap.getValueAt(i, 4));
            m.put(String.valueOf(mdlMap.getValueAt(i, 0)), LEWATI.equals(v) ? "" : v);
        }
        return m;
    }

    private String[] hariKePilih(JsonNode p, Map<String, String> peta, int jumlahHari) {
        String[] h = new String[jumlahHari + 1];
        for (int i = 1; i <= jumlahHari; i++) {
            h[i] = "";
        }
        Iterator<String> it = p.path("jadwal").fieldNames();
        while (it.hasNext()) {
            String t = it.next();
            int hari;
            try {
                hari = Integer.parseInt(t.substring(8, 10));
            } catch (Exception e) {
                continue;
            }
            if (hari < 1 || hari > jumlahHari) {
                continue;
            }
            String s = peta.get(txt(p.path("jadwal").path(t)));
            h[hari] = s == null || adaKeteranganSehari(p, t) ? "" : s; // cuti/sakit/izin/dinas luar sehari penuh: tidak dijadwalkan di SIMRS
        }
        return h;
    }

    /** Keterangan HRD yang berlaku sehari penuh (jam kosong) pada tanggal itu. Izin datang terlambat/pulang cepat (ada jam) tidak dihitung. */
    private static boolean adaKeteranganSehari(JsonNode p, String tanggal) {
        for (JsonNode k : p.path("keterangan").path(tanggal)) {
            if (txt(k.path("jam")).trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private int jumlahHariHasil() {
        return hasil == null ? 0 : hasil.path("tanggal").size();
    }

    private void refreshPratinjau() {
        mdlPeg.setRowCount(0);
        if (hasil == null) {
            return;
        }
        Map<String, String> peta = petaSekarang();
        int hari = jumlahHariHasil();
        String bulan = hasil.path("bulan").asText();
        int tahun = Integer.parseInt(bulan.substring(0, 4));
        String bln = bulan.substring(5, 7);
        int cocok = 0, tidak = 0;
        for (JsonNode p : hasil.path("pegawai")) {
            String nik = p.path("nik").asText().trim();
            String[] sim = idPegawai.get(nik);
            String[] h = hariKePilih(p, peta, hari);
            int isi = 0, lewat = 0;
            for (int i = 1; i <= hari; i++) {
                if (!h[i].isEmpty()) {
                    isi++;
                } else if (!txt(p.path("jadwal").path(String.format("%s-%02d", bulan, i))).isEmpty()) {
                    lewat++;
                }
            }
            String lama = "-";
            if (sim != null) {
                cocok++;
                lama = adaJadwalLama(sim[0], tahun, bln) ? "ada (akan diganti)" : "kosong";
            } else {
                tidak++;
            }
            mdlPeg.addRow(new Object[]{nik, p.path("nama").asText(), sim == null ? "TIDAK DITEMUKAN (dilewati)" : "id " + sim[0], isi, lewat, lama});
        }
        lblStatus.setText(" Cocok dengan pegawai SIMRS: " + cocok + "   |   tidak ditemukan: " + tidak + "   |   kode berstatus (lewati) disimpan kosong");
    }

    private boolean adaJadwalLama(String id, int tahun, String bln) {
        try (PreparedStatement ps = koneksi.prepareStatement(
                "SELECT 1 FROM jadwal_pegawai WHERE id=? AND tahun=? AND bulan=?")) {
            ps.setString(1, id);
            ps.setInt(2, tahun);
            ps.setString(3, bln);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- simpan ke SIMRS

    private void simpan() {
        if (hasil == null) {
            return;
        }
        refreshPratinjau();
        int cocok = 0, tidak = 0, ada = 0;
        for (int i = 0; i < mdlPeg.getRowCount(); i++) {
            String s = String.valueOf(mdlPeg.getValueAt(i, 2));
            if (s.startsWith("id ")) {
                cocok++;
            } else {
                tidak++;
            }
            if (String.valueOf(mdlPeg.getValueAt(i, 5)).startsWith("ada")) {
                ada++;
            }
        }
        if (cocok == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada pegawai Hub yang cocok dengan pegawai SIMRS (dicocokkan lewat NIK).");
            return;
        }
        int j = JOptionPane.showConfirmDialog(this,
                "Simpan jadwal " + hasil.path("bagian").asText() + " bulan " + hasil.path("bulan").asText() + " ke SIMRS?\n\n"
                + cocok + " pegawai akan ditulis ke Jadwal Pegawai" + (ada > 0 ? " (" + ada + " di antaranya MENGGANTI jadwal bulan itu yang sudah ada)" : "") + ".\n"
                + (tidak > 0 ? tidak + " pegawai tidak ditemukan di SIMRS dan dilewati.\n" : "")
                + "Hari dengan kode yang tidak dipetakan disimpan kosong.", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (j != JOptionPane.YES_OPTION) {
            return;
        }
        sibuk(true);
        final JsonNode d = hasil;
        final Map<String, String> peta = petaSekarang();
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return tulis(d, peta);
            }

            @Override
            protected void done() {
                try {
                    log(get());
                } catch (Exception e) {
                    log("GAGAL: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
                }
                sibuk(false);
                btnSimpan.setEnabled(akses.getjadwal_pegawai());
                btnJam.setEnabled(akses.getjam_masuk());
                refreshPratinjau();
            }
        }.execute();
    }

    /** Menulis jadwal_pegawai untuk pegawai yang cocok lewat NIK; mengembalikan ringkasan. Boleh dipanggil dari uji. */
    String tulis(JsonNode d, Map<String, String> peta) throws Exception {
        String bulan = d.path("bulan").asText();
        int tahun = Integer.parseInt(bulan.substring(0, 4));
        String bln = bulan.substring(5, 7);
        int hari = d.path("tanggal").size();
        Set<String> jamJaga = new HashSet<String>(); // "dep|shift" yang ada di jam_jaga SIMRS
        try (Statement st = koneksi.createStatement(); ResultSet rs = st.executeQuery("SELECT dep_id, shift FROM jam_jaga")) {
            while (rs.next()) {
                jamJaga.add(rs.getString(1) + "|" + rs.getString(2));
            }
        }
        StringBuilder kol = new StringBuilder("id,tahun,bulan");
        StringBuilder tanya = new StringBuilder("?,?,?");
        StringBuilder upd = new StringBuilder();
        for (int i = 1; i <= 31; i++) {
            kol.append(",h").append(i);
            tanya.append(",?");
            upd.append(i > 1 ? "," : "").append("h").append(i).append("=VALUES(h").append(i).append(")");
        }
        String sql = "INSERT INTO jadwal_pegawai (" + kol + ") VALUES (" + tanya + ") ON DUPLICATE KEY UPDATE " + upd;
        int ditulis = 0, dilewati = 0;
        Set<String> tanpaJamJaga = new TreeSet<String>();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (JsonNode p : d.path("pegawai")) {
                String[] sim = idPegawai.get(p.path("nik").asText().trim());
                if (sim == null) {
                    dilewati++;
                    continue;
                }
                String[] h = hariKePilih(p, peta, hari);
                ps.setString(1, sim[0]);
                ps.setInt(2, tahun);
                ps.setString(3, bln);
                for (int i = 1; i <= 31; i++) {
                    String v = i <= hari ? h[i] : "";
                    ps.setString(3 + i, v);
                    if (!v.isEmpty() && !jamJaga.contains(sim[1] + "|" + v)) {
                        tanpaJamJaga.add(v + " (departemen " + sim[1] + ")");
                    }
                }
                ps.executeUpdate();
                ditulis++;
            }
        }
        pastikanTabelPeta();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "INSERT INTO set_zkteco_hub_shift (kode_hub, shift_simrs) VALUES (?,?) ON DUPLICATE KEY UPDATE shift_simrs=VALUES(shift_simrs)")) {
            for (Map.Entry<String, String> e : peta.entrySet()) {
                ps.setString(1, e.getKey());
                ps.setString(2, e.getValue());
                ps.executeUpdate();
            }
        }
        StringBuilder r = new StringBuilder("SELESAI: " + ditulis + " pegawai ditulis ke Jadwal Pegawai " + bulan + (dilewati > 0 ? ", " + dilewati + " dilewati (NIK tidak ada di SIMRS)" : "") + ".");
        if (!tanpaJamJaga.isEmpty()) {
            r.append("\n    PERHATIAN: shift berikut belum punya jam di Jam Jaga departemen itu (presensi SIMRS butuh itu): ").append(tanpaJamJaga);
        }
        return r.toString();
    }

    // ---------------------------------------------------------------- Jam Presensi (jam_jaga)

    /** Usulan jam untuk satu pasangan departemen + shift SIMRS. */
    static final class UsulJam {
        String dep, shift, masuk, pulang, lama = "", konflik = "";
    }

    /**
     * Jam tiap shift SIMRS per departemen menurut Hub: untuk tiap pegawai yang cocok, tiap hari yang akan ditulis, jam shift Hub-nya
     * dikumpulkan; bila satu pasangan departemen+shift punya beberapa jam berbeda, yang paling sering dipakai menang dan konflik dicatat.
     */
    List<UsulJam> hitungJam(JsonNode d, Map<String, String> peta, Set<String> departemenAda, Map<String, String> jamSekarang, Set<String> tanpaDepartemen) {
        Map<String, JsonNode> shiftHub = new HashMap<String, JsonNode>();
        for (JsonNode sh : d.path("shift")) {
            shiftHub.put(sh.path("kode").asText(), sh);
        }
        Map<String, Map<String, Integer>> acc = new LinkedHashMap<String, Map<String, Integer>>();
        for (JsonNode p : d.path("pegawai")) {
            String[] sim = idPegawai.get(p.path("nik").asText().trim());
            if (sim == null) {
                continue;
            }
            if (sim[1] == null || sim[1].trim().equals("-") || !departemenAda.contains(sim[1])) { // "-" = pegawai belum punya departemen
                tanpaDepartemen.add(p.path("nama").asText());
                continue;
            }
            Iterator<String> it = p.path("jadwal").fieldNames();
            while (it.hasNext()) {
                String t = it.next();
                String kode = txt(p.path("jadwal").path(t));
                String sSimrs = peta.get(kode);
                JsonNode sh = shiftHub.get(kode);
                if (sSimrs == null || sSimrs.isEmpty() || sh == null || sh.path("jam_masuk").isNull() || adaKeteranganSehari(p, t)) {
                    continue;
                }
                String jamStr = sh.path("jam_masuk").asText() + "|" + sh.path("jam_pulang").asText();
                String kunciAcc = sim[1] + "|" + sSimrs;
                Map<String, Integer> m = acc.get(kunciAcc);
                if (m == null) {
                    m = new LinkedHashMap<String, Integer>();
                    acc.put(kunciAcc, m);
                }
                Integer n = m.get(jamStr);
                m.put(jamStr, n == null ? 1 : n + 1);
            }
        }
        List<UsulJam> out = new ArrayList<UsulJam>();
        for (Map.Entry<String, Map<String, Integer>> e : acc.entrySet()) {
            String terbaik = null;
            int maks = -1;
            StringBuilder semua = new StringBuilder();
            for (Map.Entry<String, Integer> j : e.getValue().entrySet()) {
                if (j.getValue() > maks) {
                    maks = j.getValue();
                    terbaik = j.getKey();
                }
                semua.append(semua.length() > 0 ? " / " : "").append(j.getKey().replace("|", "-")).append(" (").append(j.getValue()).append(" hari)");
            }
            UsulJam u = new UsulJam();
            String[] kk = e.getKey().split("\\|");
            u.dep = kk[0];
            u.shift = kk[1];
            String[] jj = terbaik.split("\\|");
            u.masuk = jj[0];
            u.pulang = jj[1];
            String lama = jamSekarang.get(e.getKey());
            u.lama = lama == null ? "" : lama.replace("|", "-");
            if (e.getValue().size() > 1) {
                u.konflik = semua.toString();
            }
            out.add(u);
        }
        return out;
    }

    private void sinkronJam() {
        if (hasil == null) {
            return;
        }
        final JsonNode d = hasil;
        final Map<String, String> peta = petaSekarang();
        final Set<String> departemenAda = new HashSet<String>();
        final Map<String, String> jamSekarang = new HashMap<String, String>();
        try (Statement st = koneksi.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT dep_id FROM departemen")) {
                while (rs.next()) {
                    departemenAda.add(rs.getString(1));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT dep_id, shift, jam_masuk, jam_pulang FROM jam_jaga")) {
                while (rs.next()) {
                    jamSekarang.put(rs.getString(1) + "|" + rs.getString(2), rs.getString(3) + "|" + rs.getString(4));
                }
            }
        } catch (Exception e) {
            log("Gagal membaca Jam Presensi SIMRS: " + e.getMessage());
            return;
        }
        Set<String> tanpaDep = new TreeSet<String>();
        List<UsulJam> usul = hitungJam(d, peta, departemenAda, jamSekarang, tanpaDep);
        StringBuilder sb = new StringBuilder();
        final List<UsulJam> ubah = new ArrayList<UsulJam>();
        int konflik = 0;
        for (UsulJam u : usul) {
            String baru = u.masuk + "-" + u.pulang;
            if (baru.equals(u.lama)) {
                continue;
            }
            ubah.add(u);
            sb.append(u.dep).append(" / ").append(u.shift).append(":  ")
                    .append(u.lama.isEmpty() ? "(belum ada)" : u.lama + " (diganti)").append("  ->  ").append(baru);
            if (!u.konflik.isEmpty()) {
                konflik++;
                sb.append("\n      BENTROK jam di Hub: ").append(u.konflik).append("; dipakai yang terbanyak. Pecah pemetaan bila perlu.");
            }
            sb.append('\n');
        }
        if (!tanpaDep.isEmpty()) {
            log("Dilewati (departemen pegawai tidak terdaftar di SIMRS): " + tanpaDep);
        }
        if (ubah.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Jam Presensi SIMRS sudah sesuai dengan jam shift di Hub untuk pegawai yang cocok. Tidak ada yang perlu diubah.");
            log("Jam Presensi: tidak ada perubahan.");
            return;
        }
        String judul = ubah.size() + " pasangan departemen/shift akan ditulis ke Jam Presensi" + (konflik > 0 ? " (" + konflik + " bentrok)" : "") + ". Lanjutkan?\n\n";
        JTextArea ta = new JTextArea(judul + sb.toString(), 16, 70);
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        int j = JOptionPane.showConfirmDialog(this, new JScrollPane(ta), "Sinkron Jam Presensi", JOptionPane.YES_NO_OPTION);
        if (j != JOptionPane.YES_OPTION) {
            return;
        }
        try (PreparedStatement ps = koneksi.prepareStatement(
                "INSERT INTO jam_jaga (dep_id, shift, jam_masuk, jam_pulang) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE jam_masuk=VALUES(jam_masuk), jam_pulang=VALUES(jam_pulang)")) {
            for (UsulJam u : ubah) {
                ps.setString(1, u.dep);
                ps.setString(2, u.shift);
                ps.setString(3, u.masuk);
                ps.setString(4, u.pulang);
                ps.executeUpdate();
            }
            log("Jam Presensi diperbarui: " + ubah.size() + " pasangan departemen/shift" + (konflik > 0 ? " (" + konflik + " bentrok, dipakai jam terbanyak)" : "") + ".");
        } catch (Exception e) {
            log("GAGAL menulis Jam Presensi: " + e.getMessage());
        }
    }

    /** Dipanggil menu utama sebelum dialog ditampilkan (mengikuti pola dialog lain). */
    public void isCek() {
        btnSimpan.setEnabled(hasil != null && akses.getjadwal_pegawai());
        btnJam.setEnabled(hasil != null && akses.getjam_masuk());
    }
}
