package simrskhanza;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * [juli] Usulan tanda L/H otomatis untuk hasil lab yang diinput MANUAL.
 *
 * Saat petugas menekan Simpan di Periksa Lab, hasil yang di luar nilai rujukan
 * tetapi kolom Keterangan masih kosong ditawarkan untuk ditandai L (rendah) atau
 * H (tinggi). Petugas bisa mengganti usulan menjadi T (kritis) -- nilai rujukan
 * BUKAN batas kritis, jadi T tidak pernah diusulkan otomatis (Tahap 1).
 *
 * Parser sengaja konservatif: format rujukan/hasil yang tidak dikenali dilewati
 * (tanpa usulan), bukan ditebak. Yang dikenali:
 *   "a - b", "a-b", "a s/d b", "a sd b", "a ~ b", "a – b"  (batas inklusif)
 *   "< b", "<= b", "≤ b", "> a", ">= a", "≥ a"
 * dengan koma desimal ("13,5"), satuan/teks di belakang tanpa angka lain.
 * Hasil harus angka murni ("12.5", "12,5", "-2"); "<0.1", "Positif", "+2" dilewati.
 * Angka bergaya ribuan ("4.000", "150.000") hanya dibandingkan bila hasil DAN
 * rujukan sama-sama bergaya itu -- kalau tidak, ambigu (4.000 = 4 atau 4000?) dan dilewati.
 */
public final class PenandaHasilLab {

    private PenandaHasilLab() {}

    public static final String RENDAH = "L", TINGGI = "H", KRITIS = "T";

    /** Satu baris hasil yang diusulkan ditandai. */
    public static final class Usulan {
        public final int baris;
        public final String pemeriksaan, hasil, satuan, rujukan;
        /** Tanda terpilih setelah dialog: "L"/"H"/"T", atau "" bila tidak jadi ditandai. */
        public String tanda;

        public Usulan(int baris, String pemeriksaan, String hasil, String satuan, String rujukan, String tanda) {
            this.baris = baris; this.pemeriksaan = pemeriksaan; this.hasil = hasil;
            this.satuan = satuan; this.rujukan = rujukan; this.tanda = tanda;
        }
    }

    // angka bertanda opsional, desimal titik (sudah dinormalisasi dari koma)
    private static final String ANGKA = "([+-]?\\d+(?:\\.\\d+)?)";
    // hasil: tanpa "+" di depan ("+2" = semi-kuantitatif urin, bukan angka)
    private static final Pattern P_HASIL = Pattern.compile("^(-?\\d+(?:\\.\\d+)?)$");
    private static final Pattern P_RENTANG = Pattern.compile(
        "^" + ANGKA + "\\s*(?:-|–|—|~|s\\s*/\\s*d|sd|sampai|to)\\s*" + ANGKA + "\\s*([^\\d]*)$",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern P_BATAS = Pattern.compile(
        "^(<=|>=|=<|=>|<|>|≤|≥)\\s*" + ANGKA + "\\s*([^\\d]*)$");
    // "4.000" / "150.000" / "1,020" -- 1-3 digit (tidak diawali 0) + titik/koma + tepat 3 digit;
    // "0.125" bukan gaya ribuan
    private static final Pattern P_RIBUAN = Pattern.compile("(?<![\\d.,])[1-9]\\d{0,2}[.,]\\d{3}(?![\\d.,]*\\d)");

    /**
     * Usulan tanda untuk satu hasil: "L", "H", atau null (dalam rentang / tidak bisa dinilai).
     */
    public static String usulkan(String hasil, String rujukan) {
        if (hasil == null || rujukan == null) return null;
        String h = hasil.trim(), r = rujukan.trim();
        if (h.isEmpty() || r.isEmpty()) return null;
        if (P_RIBUAN.matcher(h).find() != P_RIBUAN.matcher(r).find()) return null; // notasi beda -> ambigu
        h = h.replace(',', '.');
        r = r.replace(',', '.').replace(' ', ' ');

        Matcher mh = P_HASIL.matcher(h);
        if (!mh.matches()) return null;
        double x;
        try { x = Double.parseDouble(mh.group(1)); } catch (NumberFormatException e) { return null; }

        Matcher m = P_RENTANG.matcher(r);
        if (m.matches()) {
            double lo, hi;
            try { lo = Double.parseDouble(m.group(1)); hi = Double.parseDouble(m.group(2)); }
            catch (NumberFormatException e) { return null; }
            if (lo > hi) return null; // rujukan aneh, jangan menebak
            if (x < lo) return RENDAH;
            if (x > hi) return TINGGI;
            return null;
        }
        m = P_BATAS.matcher(r);
        if (m.matches()) {
            double b;
            try { b = Double.parseDouble(m.group(2)); } catch (NumberFormatException e) { return null; }
            String op = m.group(1);
            switch (op) {
                case "<":                      return x >= b ? TINGGI : null;
                case "<=": case "=<": case "≤": return x > b ? TINGGI : null;
                case ">":                      return x <= b ? RENDAH : null;
                default: /* >= => ≥ */         return x < b ? RENDAH : null;
            }
        }
        return null;
    }

    /** Hasil dialog: tandai yang dicentang lalu simpan. */
    public static final int TANDAI = 0;
    /** Hasil dialog: simpan tanpa menandai apa pun. */
    public static final int TANPA_TANDA = 1;
    /** Hasil dialog: kembali ke form (tidak jadi simpan). */
    public static final int BATAL = 2;

    /**
     * Tampilkan daftar usulan. Petugas bisa membatalkan centang atau mengganti
     * tanda (L/H/T). Mengembalikan TANDAI / TANPA_TANDA / BATAL; bila TANDAI,
     * field {@code tanda} tiap usulan berisi tanda terpilih ("" = tidak dicentang).
     */
    public static int tampilkan(Component induk, List<Usulan> daftar) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Tandai", "Pemeriksaan", "Hasil", "Satuan", "Nilai Rujukan", "Tanda"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 0 || c == 5; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        };
        for (Usulan u : daftar) {
            model.addRow(new Object[]{Boolean.TRUE, u.pemeriksaan, u.hasil, u.satuan, u.rujukan, u.tanda});
        }
        JTable tabel = new JTable(model);
        tabel.setRowHeight(22);
        tabel.getColumnModel().getColumn(5).setCellEditor(
                new DefaultCellEditor(new JComboBox<String>(new String[]{RENDAH, TINGGI, KRITIS})));
        int[] lebar = {50, 230, 80, 70, 130, 55};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setPreferredSize(new Dimension(640, Math.min(60 + daftar.size() * 22, 320)));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel("<html><b>" + daftar.size() + " hasil di luar nilai rujukan belum diberi tanda.</b><br>"
                + "L = di bawah rujukan, H = di atas rujukan. Hilangkan centang bila tidak perlu ditandai.</html>"),
                BorderLayout.NORTH);
        panel.add(gulir, BorderLayout.CENTER);
        panel.add(new JLabel("<html><font color='#B00020'><b>Ada nilai KRITIS?</b></font> Ganti tandanya menjadi "
                + "<b>T</b> &mdash; setelah tersimpan Anda akan diminta mencatat pelaporannya.</html>"),
                BorderLayout.SOUTH);

        int jawab = JOptionPane.showOptionDialog(induk, panel, "Usulan Tanda Hasil Lab",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                new Object[]{"Tandai & Lanjut Simpan", "Simpan Tanpa Tanda", "Kembali"}, "Tandai & Lanjut Simpan");
        if (tabel.isEditing()) tabel.getCellEditor().stopCellEditing();
        if (jawab == 0) {
            for (int i = 0; i < daftar.size(); i++) {
                boolean centang = Boolean.TRUE.equals(model.getValueAt(i, 0));
                Object t = model.getValueAt(i, 5);
                daftar.get(i).tanda = centang && t != null ? t.toString() : "";
            }
            return TANDAI;
        }
        if (jawab == 1) return TANPA_TANDA;
        return BATAL; // Kembali atau dialog ditutup
    }

    /** Daftar kosong yang aman dipakai pemanggil. */
    public static List<Usulan> daftarBaru() { return new ArrayList<Usulan>(); }
}
