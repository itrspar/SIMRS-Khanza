package widget;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.ui.FlatComboBoxUI;
import com.formdev.flatlaf.util.UIScale;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.beans.PropertyChangeEvent;
import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import javax.swing.ComboBoxEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import uz.ncipro.calendar.JDateTimePicker;

/**
 * Kolom tanggal Khanza.
 *
 * [juli] Ditulis ulang 5 Nov 2026. Pustaka asli (uz.ncipro.calendar, 2003) membangun kalender
 * popup lengkap -- 49 JButton + 2 spinner -- di SETIAP kolom tanggal saat form dibuat, padahal
 * popup jarang dibuka (~3,5-5 ms per kolom, dipakai di 2.561 tempat). Sekarang tanggal disimpan
 * di sini, dan kalender (satu komponen yang digambar sendiri) baru dibuat saat popup pertama kali
 * dibuka. Kelas tetap turunan JDateTimePicker dan API publiknya sama (getDate/setDate/
 * setDisplayFormat/getSelectedItem/setFormats/getFormattedDate), termasuk urutan event
 * ItemListener saat tanggal berubah (removeAllItems + addItem seperti aslinya).
 * Kolom memakai tampilan FlatLaf yang sama dengan widget.ComboBox. Versi lama: _backup_tema_20261105.
 */
public final class Tanggal extends JDateTimePicker {

    // Catatan: field di bawah sengaja TANPA nilai awal. Konstruktor JDateTimePicker sudah memanggil
    // updateUI() dan setDisplayFormat() sebelum field kelas ini diinisialisasi; nilai awal eksplisit
    // akan menimpa hasilnya lagi setelah super() selesai.
    private DateFormat dateFormat;  // format untuk getFormattedDate(), dibuat saat pertama dipakai
    private Calendar nilai;         // tanggal terpilih (dulu disimpan di JCalendar popup)
    private SimpleDateFormat sdf;   // format tampilan (displayFormat)
    private String pola;
    private Locale lokal;

    public Tanggal() {
        super();
        setForeground(new Color(0, 156, 215));
        setBackground(new Color(255, 255, 255));
        setFont(new Font("Tahoma", 0, 11));
        setSize(WIDTH, 23);
        setOpaque(true);
    }

    @Override
    public void updateUI() {
        // [juli] jangan panggil super.updateUI(): versi pustaka mencocokkan nama Look and Feel ke
        // "Metal"/"Motif"/"Windows" dan gagal (NPE) di FlatLaf
        if (UIManager.getLookAndFeel() instanceof FlatLaf) {
            setUI(new UIFlat());
        } else {
            setUI(new UIBiasa());
        }
    }

    private Calendar kal() {
        if (nilai == null) {
            nilai = Calendar.getInstance();
        }
        return nilai;
    }

    private SimpleDateFormat fmt() {
        if (sdf == null) {
            sdf = new SimpleDateFormat();
        }
        return sdf;
    }

    private void tampilkan() {
        removeAllItems();
        addItem(fmt().format(kal().getTime()));
    }

    @Override
    public Date getDate() {
        return kal().getTime();
    }

    @Override
    public void setDate(Date date) {
        kal().setTime(date);
        tampilkan();
    }

    @Override
    public String getDisplayFormat() {
        return pola;
    }

    @Override
    public void setDisplayFormat(String displayFormat) {
        String lama = pola;
        pola = displayFormat;
        fmt().applyPattern(displayFormat);
        tampilkan();
        firePropertyChange("displayFormat", lama, displayFormat);
    }

    @Override
    public Locale getLocale() {
        return lokal != null ? lokal : super.getLocale();
    }

    @Override
    public void setLocale(Locale l) {
        // versi pustaka meneruskan ke JCalendar popup (yang kini dibuat belakangan)
        Locale lama = getLocale();
        lokal = l;
        firePropertyChange("locale", lama, l);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // sama dengan JComboBox.actionPerformed + JDateTimePicker: teks yang diketik diurai jadi tanggal
        ComboBoxEditor editor = getEditor();
        if (editor != null && e != null && (editor == e.getSource() || editor.getEditorComponent() == e.getSource())) {
            setPopupVisible(false);
            getModel().setSelectedItem(editor.getItem());
            String perintah = getActionCommand();
            setActionCommand("comboBoxEdited");
            fireActionEvent();
            setActionCommand(perintah);
        }
        try {
            setDate(fmt().parse(String.valueOf(getSelectedItem())));
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent e) {
        // dulu menerima perubahan dari JCalendar popup; sekarang popup memanggil setDate langsung
    }

    /** Mengambil tanggal yang diformat sebagai String. */
    public String getFormattedDate() {
        if (dateFormat == null) {
            // format pengaturan sistem operasi; dibuat saat pertama dipakai (jarang), bukan di konstruktor
            dateFormat = SimpleDateFormat.getDateInstance(DateFormat.SHORT, Locale.getDefault());
        }
        if (getDate() != null) {
            return dateFormat.format(getDate());
        } else {
            return "";
        }
    }

    /** Method untuk mengatur format yang digunakan oleh komponen ini. */
    public void setFormats(DateFormat format) {
        this.dateFormat = format;
    }

    public Object getDateEditor() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /** Hanya untuk uji tampilan: panel kalender seperti saat popup dibuka. */
    public JComponent panelKalenderUntukUji() {
        PanelKalender p = new PanelKalender(this, null);
        p.mulai();
        return p;
    }

    /** Tampilan kolom = FlatLaf (sama dengan widget.ComboBox), panah diganti ikon kalender kecil. */
    private static final class UIFlat extends FlatComboBoxUI {
        @Override
        protected ComboPopup createPopup() {
            return new PopupKalender(comboBox);
        }

        @Override
        protected JButton createArrowButton() {
            return new FlatComboBoxButton() {
                @Override
                protected void paintArrow(Graphics2D g) {
                    gambarIkonKalender(g, getWidth(), getHeight(), getArrowColor());
                }
            };
        }
    }

    /** Cadangan bila tema FlatLaf gagal dipasang (tampilan sistem). */
    private static final class UIBiasa extends BasicComboBoxUI {
        @Override
        protected ComboPopup createPopup() {
            return new PopupKalender(comboBox);
        }
    }

    static void gambarIkonKalender(Graphics2D g, int w, int h, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        float s = UIScale.scale(1f);
        float lebar = 11 * s, tinggi = 10 * s;
        float x = (w - lebar) / 2f, y = (h - tinggi) / 2f + 0.5f * s;
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.1f * s));
        g2.draw(new RoundRectangle2D.Float(x, y, lebar, tinggi, 2.5f * s, 2.5f * s));
        g2.fill(new RoundRectangle2D.Float(x, y, lebar, 3 * s, 2.5f * s, 2.5f * s));
        g2.setStroke(new BasicStroke(1.3f * s, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Float cincin = new Path2D.Float();
        cincin.moveTo(x + 3 * s, y - 1.5f * s);
        cincin.lineTo(x + 3 * s, y + 1 * s);
        cincin.moveTo(x + lebar - 3 * s, y - 1.5f * s);
        cincin.lineTo(x + lebar - 3 * s, y + 1 * s);
        g2.draw(cincin);
        float t = 1.6f * s;
        for (int r = 0; r < 2; r++) {
            for (int k = 0; k < 3; k++) {
                g2.fill(new Rectangle.Float(x + 2.2f * s + k * 2.6f * s, y + 4.6f * s + r * 2.4f * s, t, t));
            }
        }
        g2.dispose();
    }

    /** Popup combo yang berisi kalender; isinya baru dibuat saat pertama kali ditampilkan. */
    private static final class PopupKalender extends BasicComboPopup {
        private PanelKalender panel;

        PopupKalender(JComboBox combo) {
            super(combo);
        }

        @Override
        protected void configurePopup() {
            setLayout(new BorderLayout());
            setBorderPainted(true);
            setBorder(UIManager.getBorder("PopupMenu.border"));
            setOpaque(true);
            setDoubleBuffered(true);
            setFocusable(false);
            setRequestFocusEnabled(false);
        }

        @Override
        public void show() {
            if (!(comboBox instanceof Tanggal)) {
                return;
            }
            if (panel == null) {
                panel = new PanelKalender((Tanggal) comboBox, this);
                add(panel, BorderLayout.CENTER);
            }
            // teks yang sedang diketik ikut dipakai, seperti versi lama
            Tanggal t = (Tanggal) comboBox;
            Object ketik = t.isEditable() && t.getEditor() != null ? t.getEditor().getItem() : null;
            if (ketik != null && !String.valueOf(ketik).equals(String.valueOf(t.getSelectedItem()))) {
                t.actionPerformed(new ActionEvent(t.getEditor().getEditorComponent(), ActionEvent.ACTION_PERFORMED, ""));
            }
            panel.mulai();
            Dimension d = getPreferredSize();
            Rectangle r = computePopupBounds(0, comboBox.getHeight(), d.width, d.height);
            setLightWeightPopupEnabled(comboBox.isLightWeightPopupEnabled());
            show(comboBox, r.x, r.y);
        }
    }

    /**
     * Kalender yang digambar sendiri dalam satu komponen (bukan 49 tombol): mode hari, bulan dan
     * tahun. Klik judul untuk naik ke pilihan bulan lalu tahun (cepat untuk tanggal lahir),
     * roda mouse untuk geser bulan, "Hari ini" untuk tanggal sekarang.
     */
    private static final class PanelKalender extends JComponent {
        private static final Locale ID = new Locale("id", "ID");
        private static final String[] HARI;
        private static final String[] BULAN;
        private static final String[] BULAN_PENDEK;

        static {
            DateFormatSymbols s = new DateFormatSymbols(ID);
            String[] h = s.getShortWeekdays(); // indeks 1=Minggu ... 7=Sabtu
            HARI = new String[7];
            for (int i = 0; i < 7; i++) {
                HARI[i] = h[i + 1];
            }
            BULAN = s.getMonths();
            BULAN_PENDEK = s.getShortMonths();
        }

        private static final Color MERAH = new Color(0xD64545);
        private static final Color ABU = new Color(0x8A949C);
        private static final Color ABU_MUDA = new Color(0xC3CAD0);
        private static final Color GARIS = new Color(0xEEF1F3);

        private static final int HARI_MODE = 0, BULAN_MODE = 1, TAHUN_MODE = 2;
        // area yang bisa diklik (selain sel): -2 judul, -3 mundur, -4 maju, -5 hari ini
        private static final int JUDUL = -2, MUNDUR = -3, MAJU = -4, HARI_INI = -5;

        private final Tanggal tanggal;
        private final BasicComboPopup popup;
        private int mode, tahunLihat, bulanLihat, tahunAwal, sorot = -1;

        PanelKalender(Tanggal tanggal, BasicComboPopup popup) {
            this.tanggal = tanggal;
            this.popup = popup;
            setOpaque(true);
            setBackground(Color.WHITE);
            setFont(new Font("Tahoma", Font.PLAIN, 11));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int s = area(e.getX(), e.getY());
                    if (s != sorot) {
                        sorot = s;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sorot = -1;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    klik(area(e.getX(), e.getY()));
                }

                @Override
                public void mouseWheelMoved(MouseWheelEvent e) {
                    geser(e.getWheelRotation() > 0 ? 1 : -1);
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
            addMouseWheelListener(m);
        }

        private static int s(int v) {
            return UIScale.scale(v);
        }

        void mulai() {
            Calendar c = tanggal.kal();
            tahunLihat = c.get(Calendar.YEAR);
            bulanLihat = c.get(Calendar.MONTH);
            mode = HARI_MODE;
            sorot = -1;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(s(8 + 7 * 30 + 8), s(8 + 28 + 20 + 6 * 26 + 6 + 26 + 4));
        }

        // ---- geometri ----
        private Rectangle kotakMundur() {
            return new Rectangle(s(8), s(8), s(26), s(24));
        }

        private Rectangle kotakMaju() {
            return new Rectangle(getWidth() - s(34), s(8), s(26), s(24));
        }

        private Rectangle kotakJudul() {
            return new Rectangle(s(38), s(8), getWidth() - s(76), s(24));
        }

        private int atasIsi() {
            return s(8 + 28);
        }

        private Rectangle kotakHariIni() {
            int y = atasIsi() + s(20 + 6 * 26 + 6);
            return new Rectangle(s(8), y, getWidth() - s(16), s(24));
        }

        private Rectangle kotakSel(int i) {
            if (mode == HARI_MODE) {
                return new Rectangle(s(8) + (i % 7) * s(30), atasIsi() + s(20) + (i / 7) * s(26), s(30), s(26));
            }
            int lebar = (getWidth() - s(16)) / 3, tinggi = s(20 + 6 * 26) / 4;
            return new Rectangle(s(8) + (i % 3) * lebar, atasIsi() + (i / 3) * tinggi, lebar, tinggi);
        }

        private int jumlahSel() {
            return mode == HARI_MODE ? 42 : 12;
        }

        private int area(int x, int y) {
            if (kotakMundur().contains(x, y)) return MUNDUR;
            if (kotakMaju().contains(x, y)) return MAJU;
            if (kotakJudul().contains(x, y)) return mode == TAHUN_MODE ? -1 : JUDUL;
            if (kotakHariIni().contains(x, y)) return HARI_INI;
            for (int i = 0; i < jumlahSel(); i++) {
                if (kotakSel(i).contains(x, y)) return i;
            }
            return -1;
        }

        /** Tanggal untuk sel ke-i di mode hari (minggu dimulai hari Minggu, seperti versi lama). */
        private Calendar tanggalSel(int i) {
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(tahunLihat, bulanLihat, 1);
            int geserAwal = c.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
            c.add(Calendar.DAY_OF_MONTH, i - geserAwal);
            return c;
        }

        // ---- aksi ----
        private void geser(int arah) {
            if (mode == HARI_MODE) {
                bulanLihat += arah;
                if (bulanLihat < 0) {
                    bulanLihat = 11;
                    tahunLihat--;
                } else if (bulanLihat > 11) {
                    bulanLihat = 0;
                    tahunLihat++;
                }
            } else if (mode == BULAN_MODE) {
                tahunLihat += arah;
            } else {
                tahunAwal += 12 * arah;
            }
            repaint();
        }

        private void klik(int a) {
            if (a == MUNDUR || a == MAJU) {
                geser(a == MAJU ? 1 : -1);
            } else if (a == JUDUL) {
                if (mode == HARI_MODE) {
                    mode = BULAN_MODE;
                } else {
                    mode = TAHUN_MODE;
                    tahunAwal = tahunLihat - 4;
                }
                sorot = -1;
                repaint();
            } else if (a == HARI_INI) {
                tanggal.setDate(new Date());
                tutup();
            } else if (a >= 0) {
                if (mode == HARI_MODE) {
                    Calendar c = tanggalSel(a);
                    Calendar baru = (Calendar) tanggal.kal().clone(); // jam tetap
                    baru.set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
                    tanggal.setDate(baru.getTime());
                    tutup();
                } else if (mode == BULAN_MODE) {
                    bulanLihat = a;
                    mode = HARI_MODE;
                    sorot = -1;
                    repaint();
                } else {
                    tahunLihat = tahunAwal + a;
                    mode = BULAN_MODE;
                    sorot = -1;
                    repaint();
                }
            }
        }

        private void tutup() {
            if (popup != null) {
                popup.hide();
            }
        }

        // ---- gambar ----
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Object petunjuk = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
            if (petunjuk instanceof Map) {
                g.addRenderingHints((Map<?, ?>) petunjuk);
            }
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());

            Font biasa = getFont().deriveFont((float) s(11));
            Font tebal = biasa.deriveFont(Font.BOLD, (float) s(12));

            // tombol mundur/maju
            panah(g, kotakMundur(), true, sorot == MUNDUR);
            panah(g, kotakMaju(), false, sorot == MAJU);

            // judul
            String judul = mode == HARI_MODE ? BULAN[bulanLihat] + " " + tahunLihat
                : mode == BULAN_MODE ? String.valueOf(tahunLihat)
                : tahunAwal + " - " + (tahunAwal + 11);
            Rectangle kj = kotakJudul();
            if (sorot == JUDUL) {
                isiBulat(g, kj, TemaKhanza.TOMBOL_SOROT, s(6));
            }
            g.setFont(tebal);
            g.setColor(sorot == JUDUL ? TemaKhanza.AKSEN : TemaKhanza.TEKS);
            tulisTengah(g, judul, kj);

            Calendar pilih = tanggal.kal();
            Calendar kini = Calendar.getInstance();
            g.setFont(biasa);
            if (mode == HARI_MODE) {
                for (int k = 0; k < 7; k++) {
                    g.setColor(k == 0 ? MERAH : ABU);
                    tulisTengah(g, HARI[k], new Rectangle(s(8) + k * s(30), atasIsi(), s(30), s(20)));
                }
                for (int i = 0; i < 42; i++) {
                    Calendar c = tanggalSel(i);
                    Rectangle r = kotakSel(i);
                    Rectangle bulat = new Rectangle(r.x + (r.width - s(24)) / 2, r.y + (r.height - s(24)) / 2, s(24), s(24));
                    boolean bulanIni = c.get(Calendar.MONTH) == bulanLihat;
                    boolean terpilih = sama(c, pilih);
                    boolean hariIni = sama(c, kini);
                    if (terpilih) {
                        isiBulat(g, bulat, TemaKhanza.AKSEN, s(24));
                    } else if (sorot == i) {
                        isiBulat(g, bulat, TemaKhanza.TOMBOL_SOROT, s(24));
                    }
                    if (hariIni && !terpilih) {
                        g.setColor(TemaKhanza.AKSEN);
                        g.setStroke(new BasicStroke(UIScale.scale(1.2f)));
                        g.draw(new RoundRectangle2D.Float(bulat.x + 0.6f, bulat.y + 0.6f, bulat.width - 1.2f, bulat.height - 1.2f, bulat.width, bulat.height));
                    }
                    g.setFont(terpilih || hariIni ? biasa.deriveFont(Font.BOLD) : biasa);
                    g.setColor(terpilih ? Color.WHITE
                        : !bulanIni ? ABU_MUDA
                        : c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY ? MERAH
                        : TemaKhanza.TEKS);
                    tulisTengah(g, String.valueOf(c.get(Calendar.DAY_OF_MONTH)), r);
                }
            } else {
                for (int i = 0; i < 12; i++) {
                    Rectangle r = kotakSel(i);
                    Rectangle isi = new Rectangle(r.x + s(4), r.y + s(6), r.width - s(8), r.height - s(12));
                    boolean terpilih = mode == BULAN_MODE
                        ? tahunLihat == pilih.get(Calendar.YEAR) && i == pilih.get(Calendar.MONTH)
                        : tahunAwal + i == pilih.get(Calendar.YEAR);
                    boolean sekarang = mode == BULAN_MODE
                        ? tahunLihat == kini.get(Calendar.YEAR) && i == kini.get(Calendar.MONTH)
                        : tahunAwal + i == kini.get(Calendar.YEAR);
                    if (terpilih) {
                        isiBulat(g, isi, TemaKhanza.AKSEN, s(8));
                    } else if (sorot == i) {
                        isiBulat(g, isi, TemaKhanza.TOMBOL_SOROT, s(8));
                    }
                    if (sekarang && !terpilih) {
                        g.setColor(TemaKhanza.AKSEN);
                        g.setStroke(new BasicStroke(UIScale.scale(1.2f)));
                        g.draw(new RoundRectangle2D.Float(isi.x + 0.6f, isi.y + 0.6f, isi.width - 1.2f, isi.height - 1.2f, s(8), s(8)));
                    }
                    g.setFont(terpilih ? biasa.deriveFont(Font.BOLD, (float) s(12)) : biasa.deriveFont((float) s(12)));
                    g.setColor(terpilih ? Color.WHITE : TemaKhanza.TEKS);
                    tulisTengah(g, mode == BULAN_MODE ? BULAN_PENDEK[i] : String.valueOf(tahunAwal + i), r);
                }
            }

            // garis + "Hari ini"
            Rectangle kh = kotakHariIni();
            g.setColor(GARIS);
            g.fillRect(s(8), kh.y - s(4), getWidth() - s(16), Math.max(1, s(1)));
            if (sorot == HARI_INI) {
                isiBulat(g, kh, TemaKhanza.TOMBOL_SOROT, s(6));
            }
            g.setFont(biasa.deriveFont(Font.BOLD));
            g.setColor(TemaKhanza.AKSEN);
            tulisTengah(g, "Hari ini", kh);
            g.dispose();
        }

        private static boolean sama(Calendar a, Calendar b) {
            return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
        }

        private static void isiBulat(Graphics2D g, Rectangle r, Color warna, int busur) {
            g.setColor(warna);
            g.fill(new RoundRectangle2D.Float(r.x, r.y, r.width, r.height, busur, busur));
        }

        private void panah(Graphics2D g, Rectangle r, boolean kiri, boolean disorot) {
            if (disorot) {
                isiBulat(g, r, TemaKhanza.TOMBOL_SOROT, s(6));
            }
            float cx = r.x + r.width / 2f, cy = r.y + r.height / 2f, u = UIScale.scale(3.5f);
            Path2D.Float p = new Path2D.Float();
            p.moveTo(cx + (kiri ? u / 2 : -u / 2), cy - u);
            p.lineTo(cx + (kiri ? -u / 2 : u / 2), cy);
            p.lineTo(cx + (kiri ? u / 2 : -u / 2), cy + u);
            g.setColor(disorot ? TemaKhanza.AKSEN : TemaKhanza.TEKS);
            g.setStroke(new BasicStroke(UIScale.scale(1.6f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
        }

        private static void tulisTengah(Graphics2D g, String teks, Rectangle r) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(teks, r.x + (r.width - fm.stringWidth(teks)) / 2, r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent());
        }
    }
}
