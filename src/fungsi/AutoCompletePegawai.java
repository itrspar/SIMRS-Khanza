/*
 * Autocomplete nama pegawai/dokter untuk JTextField mana pun: pengguna mengetik beberapa kata kunci (nama, NIK, atau jabatan,
 * boleh lebih dari satu kata) lalu muncul daftar saran dari tabel pegawai. Teks bebas tetap boleh diketik (mis. penerima
 * dari luar rumah sakit); memilih saran hanya mengisi nama dan memanggil listener (mis. untuk mengisi jabatan otomatis).
 *
 * Pemakaian:
 *   AutoCompletePegawai.pasang(tfNama, new AutoCompletePegawai.PilihListener() {
 *       public void dipilih(AutoCompletePegawai.Hasil h) { tfJabatan.setText(h.jabatanLengkap()); }
 *   });
 *
 * Keyboard: panah atas/bawah memilih saran, Enter atau Tab memakai saran terpilih, Esc menutup daftar.
 * Hanya membaca tabel pegawai dan departemen; pegawai berstatus KELUAR / NON AKTIF tidak disarankan.
 */
package fungsi;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AutoCompletePegawai {

    private static final int BATAS = 10;
    private static final int MIN_HURUF = 2;

    /** Satu saran pegawai. */
    public static class Hasil {
        public String nik = "", nama = "", jabatan = "", departemen = "";

        private static String bersih(String s) {
            if (s == null) return "";
            s = s.trim();
            return s.equals("-") ? "" : s; // Khanza memakai "-" untuk kosong
        }

        /** "Jabatan - Departemen" (bagian yang kosong dilewati); cocok untuk kolom jabatan/lokasi. */
        public String jabatanLengkap() {
            String j = bersih(jabatan), d = bersih(departemen);
            if (!j.equals("") && !d.equals("")) return j + " - " + d;
            return j.equals("") ? d : j;
        }

        @Override
        public String toString() {
            return nama;
        }
    }

    public interface PilihListener {
        void dipilih(Hasil h);
    }

    public static void pasang(JTextField tf, PilihListener listener) {
        new Pemasang(tf, listener);
    }

    /** Cari pegawai: tiap kata kunci harus cocok dengan nama, NIK, atau jabatan. */
    public static List<Hasil> cari(String teks, int batas) {
        List<Hasil> hasil = new ArrayList<Hasil>();
        if (teks == null) return hasil;
        String[] kata = teks.trim().split("\\s+");
        List<String> kunci = new ArrayList<String>();
        for (String k : kata) {
            if (!k.equals("") && kunci.size() < 4) kunci.add(k);
        }
        if (kunci.isEmpty()) return hasil;
        StringBuilder sql = new StringBuilder(
            "select p.nik,p.nama,p.jbtn,ifnull(d.nama,'') from pegawai p left join departemen d on d.dep_id=p.departemen "
            + "where p.stts_aktif not in ('KELUAR','NON AKTIF')");
        for (int i = 0; i < kunci.size(); i++) {
            sql.append(" and (p.nama like ? or p.nik like ? or p.jbtn like ?)");
        }
        sql.append(" order by (p.nama like ?) desc, p.nama limit ").append(batas);
        try {
            Connection koneksi = koneksiDB.condb();
            try (PreparedStatement ps = koneksi.prepareStatement(sql.toString())) {
                int n = 1;
                for (String k : kunci) {
                    String pola = "%" + k.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                    ps.setString(n++, pola);
                    ps.setString(n++, pola);
                    ps.setString(n++, pola);
                }
                ps.setString(n, kunci.get(0).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Hasil h = new Hasil();
                        h.nik = rs.getString(1);
                        h.nama = rs.getString(2);
                        h.jabatan = rs.getString(3);
                        h.departemen = rs.getString(4);
                        hasil.add(h);
                    }
                }
            }
        } catch (Throwable e) { // termasuk galat koneksi/driver: saran kosong, form tetap bisa dipakai
            System.out.println("Notif autocomplete pegawai : " + e);
        }
        return hasil;
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static class Pemasang {
        private final JTextField tf;
        private final PilihListener listener;
        private final JPopupMenu popup = new JPopupMenu();
        private final DefaultListModel<Hasil> model = new DefaultListModel<Hasil>();
        private final JList<Hasil> daftar = new JList<Hasil>(model);
        private final Timer tunda;
        private boolean menyetel = false;

        Pemasang(JTextField tf, PilihListener listener) {
            this.tf = tf;
            this.listener = listener;
            popup.setFocusable(false);
            popup.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(120, 120, 120)));
            daftar.setFocusable(false);
            daftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            daftar.setVisibleRowCount(BATAS);
            daftar.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean fok) {
                    super.getListCellRendererComponent(l, v, i, sel, fok);
                    Hasil h = (Hasil) v;
                    String info = h.jabatanLengkap();
                    String nik = Hasil.bersih(h.nik);
                    String abu = sel ? "#ffffff" : "#707070";
                    String s = "<html><b>" + esc(h.nama) + "</b>";
                    if (!info.equals("")) s += " <font color='" + abu + "'>&nbsp;" + esc(info) + "</font>";
                    if (!nik.equals("")) s += " <font color='" + abu + "'>&nbsp;[" + esc(nik) + "]</font>";
                    setText(s + "</html>");
                    setBorder(new EmptyBorder(2, 6, 2, 6));
                    return this;
                }
            });
            daftar.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    int i = daftar.locationToIndex(e.getPoint());
                    if (i >= 0 && daftar.getCellBounds(i, i).contains(e.getPoint())) pilih(model.get(i));
                }
            });
            daftar.addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int i = daftar.locationToIndex(e.getPoint());
                    if (i >= 0) daftar.setSelectedIndex(i);
                }
            });
            popup.add(daftar);

            tunda = new Timer(220, new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    perbarui();
                }
            });
            tunda.setRepeats(false);

            tf.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { ketik(); }
                public void removeUpdate(DocumentEvent e) { ketik(); }
                public void changedUpdate(DocumentEvent e) { ketik(); }
            });
            tf.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    int k = e.getKeyCode();
                    if (k == KeyEvent.VK_DOWN) {
                        if (popup.isVisible()) {
                            int n = model.getSize();
                            daftar.setSelectedIndex(Math.min(n - 1, daftar.getSelectedIndex() + 1));
                        } else if (tf.getText().trim().length() >= MIN_HURUF) {
                            perbarui();
                        }
                        e.consume();
                    } else if (k == KeyEvent.VK_UP && popup.isVisible()) {
                        daftar.setSelectedIndex(Math.max(0, daftar.getSelectedIndex() - 1));
                        e.consume();
                    } else if ((k == KeyEvent.VK_ENTER) && popup.isVisible() && daftar.getSelectedIndex() >= 0) {
                        pilih(daftar.getSelectedValue());
                        e.consume();
                    } else if (k == KeyEvent.VK_TAB && popup.isVisible() && daftar.getSelectedIndex() >= 0) {
                        pilih(daftar.getSelectedValue()); // Tab tetap memindahkan fokus
                    } else if (k == KeyEvent.VK_ESCAPE && popup.isVisible()) {
                        tutup();
                        e.consume();
                    }
                }
            });
            tf.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    tutup();
                }
            });
        }

        private void ketik() {
            if (menyetel) return;
            tunda.restart();
        }

        private void tutup() {
            tunda.stop();
            if (popup.isVisible()) popup.setVisible(false);
        }

        private void perbarui() {
            String teks = tf.getText();
            if (!tf.isShowing() || teks.trim().length() < MIN_HURUF) {
                tutup();
                return;
            }
            List<Hasil> hasil = cari(teks, BATAS);
            model.clear();
            for (Hasil h : hasil) model.addElement(h);
            if (hasil.isEmpty()) {
                tutup();
                return;
            }
            daftar.setSelectedIndex(0);
            int lebar = Math.max(tf.getWidth(), 380);
            int tinggi = Math.min(hasil.size(), BATAS) * 24 + 4;
            daftar.setPreferredSize(new Dimension(lebar, tinggi));
            if (popup.isVisible()) {
                popup.pack();
            } else {
                popup.show(tf, 0, tf.getHeight());
            }
            tf.requestFocusInWindow();
        }

        private void pilih(Hasil h) {
            menyetel = true;
            try {
                tf.setText(h.nama);
                tf.setCaretPosition(tf.getText().length());
            } finally {
                menyetel = false;
            }
            tutup();
            if (listener != null) listener.dipilih(h);
            tf.requestFocusInWindow();
        }
    }
}
