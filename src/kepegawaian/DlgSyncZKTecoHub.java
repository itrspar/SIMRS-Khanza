/*
 * Sinkronisasi pegawai SIMRS ke ZKTeco Attendance Hub (aplikasi presensi sidik jari).
 *
 * Membaca tabel pegawai + departemen SIMRS (hanya baca) lalu mengirimnya ke Hub lewat API
 * (POST /api/v1/pegawai/sinkron) memakai kunci API Hub dengan cakupan "pegawai_tulis".
 * SIMRS tidak pernah ditulis oleh form ini. Pengaturan (HOSTWSZKTECO, KEYWSZKTECO) dibaca dari setting/database.xml
 * seperti GeuLIS. Tahap berikutnya (tarik jadwal dan presensi dari Hub) ditambahkan di form ini.
 */
package kepegawaian;

import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class DlgSyncZKTecoHub extends javax.swing.JDialog {
    private final Connection koneksi = koneksiDB.condb();
    private final JTextField tfUrl = new widget.TextBox();
    private final JPasswordField pfKunci = new JPasswordField();
    private final JCheckBox cbPenuh = new JCheckBox("Nonaktifkan di Hub pegawai asal SIMRS yang sudah tidak ada di SIMRS (sinkron penuh)", true);
    private final JTextArea taLog = new JTextArea();
    private final JLabel lblJumlah = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "NIK", "Nama", "Jenis Kelamin", "Jabatan", "Departemen", "Status SIMRS"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tbl = new JTable(model);
    private final JButton btnSimpan = new JButton("Enkripsi Kunci");
    private final JButton btnUji = new JButton("Uji Koneksi");
    private final JButton btnMuat = new JButton("Muat Ulang Data Pegawai");
    private final JButton btnPratinjau = new JButton("Pratinjau (tanpa menyimpan)");
    private final JButton btnKirim = new JButton("Kirim ke Hub");
    private final List<String[]> data = new ArrayList<String[]>();
    private final SimpleDateFormat jam = new SimpleDateFormat("HH:mm:ss");

    public DlgSyncZKTecoHub(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("::[ Sinkron Pegawai ke ZKTeco Attendance Hub ]::");
        bangunTampilan();
        siapkanTabel();
        muatPengaturan();
        muatPegawai();
    }

    // ---------------------------------------------------------------- tampilan

    private void bangunTampilan() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new GridBagLayout());
        atas.setBorder(BorderFactory.createTitledBorder("Koneksi ke Hub"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0;
        atas.add(new JLabel("Alamat Hub"), g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        atas.add(tfUrl, g);
        tfUrl.setEditable(false);
        pfKunci.setEditable(false);
        tfUrl.setToolTipText("Dari setting/database.xml: HOSTWSZKTECO");
        g.gridx = 0; g.gridy = 1; g.weightx = 0; g.fill = GridBagConstraints.NONE;
        atas.add(new JLabel("Kunci API"), g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        atas.add(pfKunci, g);
        pfKunci.setToolTipText("Dari setting/database.xml: KEYWSZKTECO (terenkripsi). Kunci dibuat di Hub: menu Integrasi, cakupan TULIS pegawai");
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        atas.add(cbPenuh, g);
        JPanel tombolAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tombolAtas.add(btnSimpan);
        tombolAtas.add(btnUji);
        JButton btnJadwal = new JButton("Tarik Jadwal Dinas dari Hub …");
        btnJadwal.setToolTipText("Buka form untuk mengambil jadwal bulanan dari Hub ke Jadwal Pegawai SIMRS (kunci API perlu cakupan jadwal)");
        btnJadwal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                DlgTarikJadwalHub dlg = new DlgTarikJadwalHub(DlgSyncZKTecoHub.this, true);
                dlg.isCek();
                dlg.setVisible(true);
            }
        });
        tombolAtas.add(btnJadwal);
        g.gridy = 3;
        atas.add(tombolAtas, g);

        JPanel tengah = new JPanel(new BorderLayout(4, 4));
        tengah.setBorder(BorderFactory.createTitledBorder("Data pegawai SIMRS yang akan dikirim (hanya baca)"));
        tbl.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tbl.setFillsViewportHeight(true);
        JPanel barisAtasTabel = new JPanel(new BorderLayout());
        barisAtasTabel.add(lblJumlah, BorderLayout.WEST);
        barisAtasTabel.add(btnMuat, BorderLayout.EAST);
        tengah.add(barisAtasTabel, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tbl), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(4, 4));
        bawah.setBorder(BorderFactory.createTitledBorder("Hasil"));
        taLog.setEditable(false);
        taLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        taLog.setLineWrap(true);
        taLog.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(taLog);
        sp.setPreferredSize(new Dimension(100, 150));
        bawah.add(sp, BorderLayout.CENTER);
        JPanel tombolBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        tombolBawah.add(btnPratinjau);
        tombolBawah.add(btnKirim);
        bawah.add(tombolBawah, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);

        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { enkripsiKunci(); }
        });
        btnUji.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { ujiKoneksi(); }
        });
        btnMuat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { muatPegawai(); }
        });
        btnPratinjau.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { kirim(true); }
        });
        btnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) { kirim(false); }
        });
        setSize(900, 640);
    }

    private void siapkanTabel() {
        int[] lebar = {60, 140, 220, 100, 160, 160, 110};
        for (int i = 0; i < lebar.length; i++) {
            tbl.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private void log(String s) {
        taLog.append("[" + jam.format(new Date()) + "] " + s + "\n");
        taLog.setCaretPosition(taLog.getDocument().getLength());
    }

    private void sibuk(boolean ya) {
        for (JButton b : new JButton[]{btnSimpan, btnUji, btnMuat, btnPratinjau, btnKirim}) {
            b.setEnabled(!ya);
        }
        setCursor(ya ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR) : java.awt.Cursor.getDefaultCursor());
    }

    // ---------------------------------------------------------------- pengaturan (tabel set_zkteco_hub)

    // Alamat dan kunci dibaca dari setting/database.xml (HOSTWSZKTECO, KEYWSZKTECO), seperti GeuLIS.
    private void muatPengaturan() {
        String u = koneksiDB.HOSTWSZKTECO();
        String k = koneksiDB.KEYWSZKTECO();
        tfUrl.setText(u == null ? "" : u);
        pfKunci.setText(k == null ? "" : k);
        log(tfUrl.getText().trim().isEmpty() || new String(pfKunci.getPassword()).trim().isEmpty()
                ? "Pengaturan belum lengkap: isi HOSTWSZKTECO dan KEYWSZKTECO di setting/database.xml (kunci dienkripsi: tombol Enkripsi Kunci)."
                : "Pengaturan dibaca dari setting/database.xml.");
    }

    private void enkripsiKunci() {
        String k = JOptionPane.showInputDialog(this, "Tempel kunci API Hub (zkh_...):", "Enkripsi Kunci", JOptionPane.QUESTION_MESSAGE);
        if (k == null || k.trim().isEmpty()) {
            return;
        }
        String enc = AESsecurity.EnkripsiAES.encrypt(k.trim());
        JTextArea t = new JTextArea(enc, 4, 50);
        t.setLineWrap(true);
        t.selectAll();
        JOptionPane.showMessageDialog(this, new JScrollPane(t),
                "Salin teks ini ke setting/database.xml pada KEYWSZKTECO", JOptionPane.PLAIN_MESSAGE);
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

    // ---------------------------------------------------------------- data pegawai SIMRS (hanya baca)

    private void muatPegawai() {
        data.clear();
        model.setRowCount(0);
        int aktif = 0;
        try {
            PreparedStatement ps = koneksi.prepareStatement(
                    "SELECT p.id, p.nik, p.nama, COALESCE(p.jk,''), COALESCE(p.jbtn,''), "
                    + "COALESCE(NULLIF(d.nama,''), p.departemen, ''), COALESCE(p.stts_aktif,'') "
                    + "FROM pegawai p LEFT JOIN departemen d ON d.dep_id = p.departemen ORDER BY p.nama");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String[] r = new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)};
                if (r[1] == null || r[1].trim().isEmpty()) {
                    continue; // tanpa NIK tidak bisa dipakai sebagai kunci di Hub
                }
                data.add(r);
                model.addRow(r);
                if ("AKTIF".equalsIgnoreCase(r[6].trim())) {
                    aktif++;
                }
            }
            rs.close();
            ps.close();
            lblJumlah.setText("Pegawai: " + data.size() + "   (berstatus AKTIF: " + aktif + ")");
        } catch (Exception e) {
            lblJumlah.setText("Gagal membaca pegawai");
            log("Gagal membaca pegawai SIMRS: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- HTTP ke Hub

    private static final class Balasan {
        int kode;
        String isi;
    }

    private Balasan http(String metode, String url, String kunci, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(180000);
        c.setRequestMethod(metode);
        c.setRequestProperty("Authorization", "Bearer " + kunci);
        c.setRequestProperty("Accept", "application/json");
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            OutputStream o = c.getOutputStream();
            o.write(body.getBytes(StandardCharsets.UTF_8));
            o.close();
        }
        Balasan b = new Balasan();
        b.kode = c.getResponseCode();
        InputStream is = b.kode >= 400 ? c.getErrorStream() : c.getInputStream();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        if (is != null) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            is.close();
        }
        b.isi = new String(bos.toByteArray(), StandardCharsets.UTF_8);
        return b;
    }

    private static String js(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder b = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        b.append(String.format("\\u%04x", (int) c));
                    } else {
                        b.append(c);
                    }
            }
        }
        return b.toString();
    }

    private static String angka(String json, String kunci) {
        Matcher m = Pattern.compile("\"" + kunci + "\"\\s*:\\s*(-?\\d+)").matcher(json);
        return m.find() ? m.group(1) : "?";
    }

    private static String teks(String json, String kunci) {
        Matcher m = Pattern.compile("\"" + kunci + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\n", " ") : "";
    }

    private boolean siapKirim() {
        if (urlDasar().length() < 8) {
            JOptionPane.showMessageDialog(this, "Isi alamat Hub, mis. http://192.168.9.98:3000");
            return false;
        }
        if (new String(pfKunci.getPassword()).trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi kunci API Hub (menu Integrasi di Hub).");
            return false;
        }
        return true;
    }

    private void ujiKoneksi() {
        if (!siapKirim()) {
            return;
        }
        final String url = urlDasar() + "/api/v1/ping";
        final String kunci = new String(pfKunci.getPassword()).trim();
        sibuk(true);
        log("Menguji " + url + " …");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                Balasan b = http("GET", url, kunci, null);
                if (b.kode == 200) {
                    return "OK: koneksi dan kunci API sah. Cakupan kunci: " + (b.isi.contains("pegawai_tulis") ? "ada pegawai_tulis (boleh mengirim pegawai)" : "TIDAK ada pegawai_tulis (buat kunci baru dengan cakupan itu)");
                }
                String e = teks(b.isi, "error");
                return "GAGAL (HTTP " + b.kode + "): " + (e.isEmpty() ? b.isi : e);
            }

            @Override
            protected void done() {
                try {
                    log(get());
                } catch (Exception e) {
                    log("GAGAL: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
                }
                sibuk(false);
            }
        }.execute();
    }

    private void kirim(final boolean pratinjau) {
        if (!siapKirim()) {
            return;
        }
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data pegawai untuk dikirim.");
            return;
        }
        if (!pratinjau) {
            int j = JOptionPane.showConfirmDialog(this,
                    "Kirim " + data.size() + " pegawai ke Hub " + urlDasar() + "?\n\n"
                    + (cbPenuh.isSelected() ? "Mode PENUH: pegawai Hub bersumber SIMRS yang tidak ada di daftar ini akan dinonaktifkan.\n(Hub menolak bila lebih dari sepertiga pegawai aktif akan dinonaktifkan sekaligus.)\n\n" : "Mode SEBAGIAN: hanya menambah dan memperbarui.\n\n")
                    + "Disarankan menjalankan Pratinjau dulu.", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (j != JOptionPane.YES_OPTION) {
                return;
            }
        }
        final StringBuilder sb = new StringBuilder(data.size() * 150);
        sb.append("{\"penuh\":").append(cbPenuh.isSelected()).append(",\"dry_run\":").append(pratinjau).append(",\"pegawai\":[");
        boolean pertama = true;
        for (String[] r : data) {
            int id = 0;
            try {
                id = Integer.parseInt(r[0].trim());
            } catch (Exception ignore) {
            }
            if (!pertama) {
                sb.append(',');
            }
            pertama = false;
            sb.append("{\"id\":").append(id)
                    .append(",\"nik\":\"").append(js(r[1].trim()))
                    .append("\",\"nama\":\"").append(js(r[2].trim()))
                    .append("\",\"jk\":\"").append(js(r[3]))
                    .append("\",\"jabatan\":\"").append(js(r[4]))
                    .append("\",\"unit\":\"").append(js(r[5]))
                    .append("\",\"status\":\"").append(js(r[6]))
                    .append("\"}");
        }
        sb.append("]}");
        final String url = urlDasar() + "/api/v1/pegawai/sinkron";
        final String kunci = new String(pfKunci.getPassword()).trim();
        sibuk(true);
        log((pratinjau ? "Pratinjau" : "Mengirim") + " " + data.size() + " pegawai ke " + url + " …");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                Balasan b = http("POST", url, kunci, sb.toString());
                if (b.kode == 200) {
                    return (pratinjau ? "PRATINJAU (tidak ada yang disimpan)" : "SELESAI (tersimpan di Hub)")
                            + "\n    Dibaca dari SIMRS : " + angka(b.isi, "dari_simrs")
                            + "\n    Pegawai baru      : " + angka(b.isi, "baru")
                            + "\n    Diperbarui        : " + angka(b.isi, "berubah")
                            + "\n    Sudah sama        : " + angka(b.isi, "sama")
                            + "\n    Dinonaktifkan     : " + angka(b.isi, "nonaktif")
                            + "\n    Dilewati (manual) : " + angka(b.isi, "dilewati_manual");
                }
                String e = teks(b.isi, "error");
                return "GAGAL (HTTP " + b.kode + "): " + (e.isEmpty() ? b.isi : e);
            }

            @Override
            protected void done() {
                try {
                    log(get());
                } catch (Exception e) {
                    log("GAGAL: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
                }
                sibuk(false);
            }
        }.execute();
    }

    /** Dipanggil menu utama sebelum dialog ditampilkan. */
    public void isCek() {
        btnKirim.setEnabled(true);
    }
}
