package rekammedis;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/**
 * Isian observasi partograf SEKALIGUS (satu jam, banyak parameter) untuk RMPartografWeb.
 * Menggantikan 11 sub-tab PanelParameterWeb: perawat cukup memilih jam sekali, mengisi kartu parameter
 * yang diperiksa (DJJ, nadi, kontraksi, ...), lalu satu kali Simpan. Kartu yang dikosongkan tidak disentuh.
 *
 * Aturan data TIDAK berubah: definisi parameter, validasi, dan konversi kolom memakai
 * PanelParameterWeb.daftarParameter() (Spec), penyimpanan memakai PartografWebDao (tabel web).
 */
public final class PanelObservasiCepat extends JPanel {

    // ---- warna status (sama dengan warna grafik PartografWebGrafik) ----
    static final Color C_BAIK = new Color(0, 130, 70);
    static final Color C_WASPADA = new Color(215, 120, 0);
    static final Color C_BAHAYA = new Color(200, 0, 0);
    static final Color C_REDUP = new Color(110, 110, 110);
    static final Color BG_WASPADA = new Color(255, 240, 215);
    static final Color BG_BAHAYA = new Color(255, 225, 225);
    static final Color BG_BAIK = new Color(222, 245, 230);

    /** Jadwal pemantauan (menit) per parameter; 0 = tanpa pengingat. */
    static int jadwalMenit(String judul) {
        switch (judul) {
            case "DJJ": case "Kontraksi": case "Tensi & Nadi": return 30;
            case "Suhu": return 120;
            case "Kemajuan Persalinan": case "Urine": return 240;
            default: return 0;
        }
    }

    private static final String[][] KELOMPOK = {
        {"JANIN", "DJJ", "Air Ketuban", "Molase"},
        {"KEMAJUAN PERSALINAN", "Kemajuan Persalinan", "Kontraksi"},
        {"KONDISI IBU", "Tensi & Nadi", "Suhu", "Urine"},
        {"OBAT & CATATAN", "Oksitosin", "Obat & Cairan IV", "Catatan"}
    };

    private final PanelParameterWeb.Konteks ctx;
    private final Runnable keDataAwal;
    private final SimpleDateFormat fTgl = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat fJam = new SimpleDateFormat("HH:mm");
    private final SimpleDateFormat fTampil = new SimpleDateFormat("dd-MM-yyyy HH:mm");

    private final widget.Tanggal spWaktu = new widget.Tanggal();
    private final JLabel lblMenit = new JLabel(" ");
    private final JLabel lblMode = new JLabel(" ");
    private final JLabel lblPesan = new JLabel(" ");
    private final JPanel bannerMulai = new JPanel(new BorderLayout(8, 0));
    private final widget.Button btnSekarang = PanelParameterWeb.tombol("Sekarang", "/picture/clock.png");
    private final widget.Button btnSimpan = PanelParameterWeb.tombol("Simpan Observasi", "/picture/save-16x16.png");
    private final widget.Button btnBatal = PanelParameterWeb.tombol("Kosongkan", "/picture/Cancel-2-16x16.png");
    private final List<Kartu> kartu = new ArrayList<>();

    private Map<String, Object> barisEdit = null;          // null = mode tambah
    private final Set<Kartu> adaSaatEdit = new LinkedHashSet<>();
    private final Map<Kartu, Map<String, String>> awalEdit = new java.util.HashMap<>();   // nilai saat edit dibuka
    private boolean waktuDiisi = false;

    public PanelObservasiCepat(PanelParameterWeb.Konteks ctx, Runnable keDataAwal) {
        this.ctx = ctx;
        this.keDataAwal = keDataAwal;
        setLayout(new BorderLayout(0, 0));
        setBackground(widget.TemaKhanza.ZEBRA);

        // ---------- kepala: judul, jam, mode ----------
        JPanel kepala = new JPanel(new GridBagLayout());
        kepala.setBackground(Color.WHITE);
        kepala.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        JLabel judul = new JLabel("Catat Observasi");
        judul.setFont(new Font("Tahoma", Font.BOLD, 14));
        judul.setForeground(widget.TemaKhanza.AKSEN);
        kepala.add(judul, c);
        c.gridy = 1;
        JLabel sub = new JLabel("<html>Pilih jam pemeriksaan, isi hanya parameter yang diperiksa, lalu <b>Simpan</b> (Ctrl+S).</html>");
        sub.setForeground(C_REDUP);
        kepala.add(sub, c);
        c.gridy = 2; c.gridwidth = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE; c.insets = new Insets(6, 0, 0, 6);
        JLabel lj = new JLabel("Jam periksa");
        lj.setFont(new Font("Tahoma", Font.BOLD, 12));
        kepala.add(lj, c);
        spWaktu.setDisplayFormat("dd-MM-yyyy HH:mm");
        spWaktu.setPreferredSize(new Dimension(150, 23));
        c.gridx = 1; kepala.add(spWaktu, c);
        btnSekarang.setToolTipText("Isi jam periksa dengan waktu sekarang");
        c.gridx = 2; c.weightx = 1; kepala.add(btnSekarang, c);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 3; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(2, 0, 0, 0);
        lblMenit.setForeground(C_REDUP);
        kepala.add(lblMenit, c);
        c.gridy = 4;
        lblMode.setFont(new Font("Tahoma", Font.BOLD, 11));
        kepala.add(lblMode, c);
        c.gridy = 5; c.insets = new Insets(6, 0, 0, 0);
        bannerMulai.setBackground(BG_WASPADA);
        bannerMulai.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(C_WASPADA),
                BorderFactory.createEmptyBorder(5, 8, 5, 5)));
        JLabel tb = new JLabel("<html><b>Waktu mulai observasi belum diisi.</b> Isi dulu sebelum mencatat.</html>");
        bannerMulai.add(tb, BorderLayout.CENTER);
        widget.Button btnKeAwal = PanelParameterWeb.tombol("Isi sekarang", "/picture/edit_f2.png");
        btnKeAwal.addActionListener(e -> { if (keDataAwal != null) keDataAwal.run(); });
        bannerMulai.add(btnKeAwal, BorderLayout.EAST);
        bannerMulai.setVisible(false);
        kepala.add(bannerMulai, c);
        add(kepala, BorderLayout.NORTH);

        // ---------- kartu parameter per kelompok ----------
        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(widget.TemaKhanza.ZEBRA);
        isi.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        Map<String, PanelParameterWeb.Spec> spesifikasi = new LinkedHashMap<>();
        for (PanelParameterWeb.Spec sp : PanelParameterWeb.daftarParameter()) spesifikasi.put(sp.judul, sp);
        for (String[] kel : KELOMPOK) {
            JLabel h = new JLabel(kel[0]);
            h.setFont(new Font("Tahoma", Font.BOLD, 11));
            h.setForeground(widget.TemaKhanza.AKSEN);
            h.setBorder(BorderFactory.createEmptyBorder(10, 2, 4, 0));
            h.setAlignmentX(Component.LEFT_ALIGNMENT);
            isi.add(h);
            for (int i = 1; i < kel.length; i++) {
                PanelParameterWeb.Spec sp = spesifikasi.remove(kel[i]);
                if (sp == null) continue;
                Kartu k = new Kartu(sp);
                kartu.add(k);
                isi.add(k);
                isi.add(javax.swing.Box.createVerticalStrut(6));
            }
        }
        for (PanelParameterWeb.Spec sp : spesifikasi.values()) {   // jaga-jaga bila ada parameter baru
            Kartu k = new Kartu(sp);
            kartu.add(k);
            isi.add(k);
        }
        widget.ScrollPane sc = new widget.ScrollPane();
        sc.setViewportView(new PanelLebarIkut(isi));
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getVerticalScrollBar().setUnitIncrement(18);
        add(sc, BorderLayout.CENTER);

        // ---------- aksi ----------
        JPanel aksi = new JPanel(new BorderLayout(0, 4));
        aksi.setBackground(Color.WHITE);
        aksi.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        JPanel tomb = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tomb.setOpaque(false);
        btnSimpan.putClientProperty("JButton.buttonType", null);
        btnSimpan.putClientProperty("FlatLaf.style", "background: #2E6FA0; foreground: #FFFFFF; font: bold; arc: 10");
        btnSimpan.setPreferredSize(new Dimension(190, 30));
        btnSimpan.setMnemonic('S');
        btnSimpan.setToolTipText("Alt+S / Ctrl+S");
        btnBatal.setMnemonic('B');
        btnBatal.setToolTipText("Alt+B");
        tomb.add(btnSimpan);
        tomb.add(btnBatal);
        aksi.add(tomb, BorderLayout.NORTH);
        lblPesan.setForeground(C_REDUP);
        aksi.add(lblPesan, BorderLayout.SOUTH);
        add(aksi, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> kosongForm(true));
        btnSekarang.addActionListener(e -> spWaktu.setDate(new Date()));
        spWaktu.addItemListener(e -> perbaruiMenit());
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK), "simpanObs");
        getActionMap().put("simpanObs", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { if (btnSimpan.isEnabled()) simpan(); }
        });
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "batalObs");
        getActionMap().put("batalObs", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { if (barisEdit != null) kosongForm(true); }
        });
        tampilMode();
    }

    /** Panel di dalam scroll yang lebarnya mengikuti viewport (tanpa scroll horizontal). */
    private static final class PanelLebarIkut extends JPanel implements javax.swing.Scrollable {
        PanelLebarIkut(JComponent isi) {
            super(new BorderLayout());
            setBackground(widget.TemaKhanza.ZEBRA);
            add(isi, BorderLayout.NORTH);
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return r.height - 40; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    // =====================================================================
    // Kartu satu parameter
    // =====================================================================
    private final class Kartu extends JPanel {
        final PanelParameterWeb.Spec spec;
        final Map<String, JComponent> input = new LinkedHashMap<>();
        final JLabel lblTerakhir = new JLabel(" ");
        final Pil pilJadwal = new Pil();
        final JLabel lblCatatan = new JLabel(" ");
        private final Border bTenang = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(widget.TemaKhanza.GARIS_BIRU),
                BorderFactory.createEmptyBorder(6, 9, 7, 8));
        private final Border bAktif = BorderFactory.createCompoundBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, widget.TemaKhanza.AKSEN), BorderFactory.createEmptyBorder()),
                BorderFactory.createEmptyBorder(6, 6, 7, 8));

        Kartu(PanelParameterWeb.Spec spec) {
            this.spec = spec;
            setLayout(new BorderLayout(0, 4));
            setBackground(Color.WHITE);
            setBorder(bTenang);
            setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel atas = new JPanel(new BorderLayout(6, 0));
            atas.setOpaque(false);
            JLabel jd = new JLabel(spec.judul);
            jd.setFont(new Font("Tahoma", Font.BOLD, 12));
            jd.setForeground(widget.TemaKhanza.TEKS);
            jd.setToolTipText("<html><div style='width:320px'>" + spec.panduan + "</div></html>");
            atas.add(jd, BorderLayout.WEST);
            JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            kanan.setOpaque(false);
            lblTerakhir.setForeground(C_REDUP);
            kanan.add(lblTerakhir);
            kanan.add(pilJadwal);
            atas.add(kanan, BorderLayout.CENTER);
            add(atas, BorderLayout.NORTH);

            JPanel f = new JPanel(new GridBagLayout());
            f.setOpaque(false);
            GridBagConstraints c = new GridBagConstraints();
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(2, 0, 2, 6);
            int kol = 0, baris = 0;
            for (PanelParameterWeb.Isian i : spec.isian) {
                JComponent komp = buatInput(i);
                input.put(i.kunci, komp);
                boolean lebar = i.opsi != null || i.lebar < 0 || segmenUrine(i) || (!i.angka && i.lebar > 12);
                if (lebar && kol > 0) { kol = 0; baris++; }
                JLabel l = new JLabel(i.label + (i.wajib && spec.isian.length > 1 ? " *" : ""));
                l.setForeground(widget.TemaKhanza.TEKS);
                c.gridx = kol * 3; c.gridy = baris; c.gridwidth = 1; c.weightx = 0; c.fill = GridBagConstraints.NONE;
                f.add(l, c);
                c.gridx = kol * 3 + 1;
                if (lebar) {
                    c.gridwidth = 5; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
                }
                if (i.lebar < 0) {
                    widget.ScrollPane sa = new widget.ScrollPane();
                    sa.setViewportView(komp);
                    sa.setPreferredSize(new Dimension(260, -i.lebar * 17 + 8));
                    f.add(sa, c);
                } else {
                    f.add(komp, c);
                }
                if (!lebar) {
                    JLabel s = new JLabel(i.satuan);
                    s.setForeground(C_REDUP);
                    c.gridx = kol * 3 + 2; c.insets = new Insets(2, 0, 2, 14);
                    f.add(s, c);
                    c.insets = new Insets(2, 0, 2, 6);
                    kol++;
                    if (kol == 2) { kol = 0; baris++; }
                } else {
                    baris++;
                }
            }
            c.gridx = 6; c.gridy = 0; c.weightx = 1; c.gridwidth = 1; c.fill = GridBagConstraints.HORIZONTAL;
            f.add(javax.swing.Box.createHorizontalGlue(), c);
            add(f, BorderLayout.CENTER);
            lblCatatan.setFont(new Font("Tahoma", Font.PLAIN, 11));
            add(lblCatatan, BorderLayout.SOUTH);
            lblCatatan.setVisible(false);
        }

        private JComponent buatInput(PanelParameterWeb.Isian i) {
            if (i.opsi != null) {
                Segmen sg = new Segmen(i.opsi, this);
                return sg;
            }
            if (segmenUrine(i)) {
                return new Segmen(new PanelParameterWeb.Opsi[]{new PanelParameterWeb.Opsi("", ""),
                    new PanelParameterWeb.Opsi("-", "-  (negatif)"), new PanelParameterWeb.Opsi("+", "+"),
                    new PanelParameterWeb.Opsi("++", "++"), new PanelParameterWeb.Opsi("+++", "+++")}, this);
            }
            if (i.lebar < 0) {
                widget.TextArea ta = new widget.TextArea(-i.lebar, 30);
                ta.setLineWrap(true);
                ta.setWrapStyleWord(true);
                ta.getDocument().addDocumentListener(new Ubah(this));
                return ta;
            }
            widget.TextBox t = new widget.TextBox(i.angka ? 5 : i.lebar);
            t.setPreferredSize(new Dimension(i.angka ? 80 : Math.max(120, i.lebar * 8), 25));
            t.setMinimumSize(t.getPreferredSize());
            if (i.angka) t.setHorizontalAlignment(SwingConstants.CENTER);
            String ph = i.petunjuk.replace("(", "").replace(")", "").replace(" - ", "–");
            if (ph.length() > 18) {
                t.setToolTipText(i.petunjuk);
                ph = "";
            }
            if (!ph.isEmpty()) t.setPlaceholder(ph);
            t.getDocument().addDocumentListener(new Ubah(this));
            t.addKeyListener(new java.awt.event.KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) KeyboardFocusManager.getCurrentKeyboardFocusManager().focusNextComponent();
                }
            });
            return t;
        }

        boolean terisi() {
            for (JComponent k : input.values()) if (!nilai(k).isEmpty()) return true;
            return false;
        }

        Map<String, String> nilaiForm() {
            Map<String, String> m = new LinkedHashMap<>();
            for (PanelParameterWeb.Isian i : spec.isian) {
                String v = nilai(input.get(i.kunci));
                m.put(i.kunci, i.angka ? v.replace(',', '.') : v);   // koma -> titik hanya untuk angka; teks bebas (catatan, obat) apa adanya
            }
            return m;
        }

        void isiForm(Map<String, String> v) {
            for (PanelParameterWeb.Isian i : spec.isian) setNilai(input.get(i.kunci), v.get(i.kunci) == null ? "" : v.get(i.kunci));
        }

        void kosong() {
            for (JComponent k : input.values()) setNilai(k, "");
        }

        void setAktif(boolean aktif) {
            for (JComponent k : input.values()) k.setEnabled(aktif);
        }

        /** Perbarui garis tepi, tanda nilai tidak lazim, dan catatan di bawah kartu. */
        void cekTampilan() {
            setBorder(terisi() ? bAktif : bTenang);
            List<String> catat = new ArrayList<>();
            boolean bahaya = false;
            for (PanelParameterWeb.Isian i : spec.isian) {
                JComponent k = input.get(i.kunci);
                if (!(k instanceof widget.TextBox) || !i.angka) continue;
                String v = nilai(k).replace(',', '.');
                String outline = null;
                if (!v.isEmpty()) {
                    double d;
                    try {
                        d = Double.parseDouble(v);
                        String klinis = cekKlinis(i.kunci, d);
                        if ((i.min != null && d < i.min) || (i.max != null && d > i.max)) {
                            outline = "error";
                            bahaya = true;
                            catat.add(i.label + " di luar rentang lazim");
                        } else if (klinis != null) {
                            outline = "warning";
                            catat.add(klinis);
                        }
                    } catch (NumberFormatException e) {
                        outline = "error";
                        bahaya = true;
                        catat.add(i.label + " harus angka");
                    }
                }
                k.putClientProperty("JComponent.outline", outline);
            }
            lblCatatan.setVisible(!catat.isEmpty());
            lblCatatan.setText(catat.isEmpty() ? " " : "Perhatian: " + String.join(" · ", catat));
            lblCatatan.setForeground(bahaya ? C_BAHAYA : C_WASPADA);
            revalidate();
            repaint();
            perbaruiTombolSimpan();
        }
    }

    private static boolean segmenUrine(PanelParameterWeb.Isian i) {
        return i.kunci.equals("protein_urin") || i.kunci.equals("aseton");
    }

    /** Peringatan klinis ringan (tidak memblokir), selaras dengan pewarnaan grafik. */
    static String cekKlinis(String kunci, double d) {
        switch (kunci) {
            case "djj": return d < 120 ? "DJJ < 120 (bradikardia)" : d > 160 ? "DJJ > 160 (takikardia)" : null;
            case "suhu": return d >= 37.5 ? "Suhu >= 37,5 °C" : null;
            case "nadi": return d > 100 ? "Nadi > 100" : d < 60 ? "Nadi < 60" : null;
            case "sis": return d >= 140 ? "Sistole >= 140" : d < 90 ? "Sistole < 90" : null;
            case "dia": return d >= 90 ? "Diastole >= 90" : null;
            case "kontraksi_freq": return d > 5 ? "Kontraksi > 5x/10 menit" : null;
            default: return null;
        }
    }

    private final class Ubah implements DocumentListener {
        final Kartu k;
        Ubah(Kartu k) { this.k = k; }
        @Override public void insertUpdate(DocumentEvent e) { k.cekTampilan(); }
        @Override public void removeUpdate(DocumentEvent e) { k.cekTampilan(); }
        @Override public void changedUpdate(DocumentEvent e) { }
    }

    /** Pilihan kode berupa tombol bersambung (klik lagi = batal pilih). */
    private static final class Segmen extends JPanel {
        private final ButtonGroup grup = new ButtonGroup();
        private final Map<String, JToggleButton> tombol = new LinkedHashMap<>();
        private final JLabel ket = new JLabel(" ");
        private final JPanel deret = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        private final Kartu pemilik;
        private JToggleButton sebelum;

        Segmen(PanelParameterWeb.Opsi[] opsi, Kartu pemilik) {
            super(new BorderLayout(0, 2));
            this.pemilik = pemilik;
            setOpaque(false);
            deret.setOpaque(false);
            ((FlowLayout) deret.getLayout()).setAlignOnBaseline(true);
            add(deret, BorderLayout.NORTH);
            for (PanelParameterWeb.Opsi o : opsi) {
                if (o.nilai.isEmpty()) continue;
                tambah(o.nilai, o.teks);
            }
            ket.setForeground(C_REDUP);
            ket.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
            ket.setVisible(false);
            add(ket, BorderLayout.SOUTH);
        }

        private JToggleButton tambah(String nilai, String teks) {
            JToggleButton b = new JToggleButton(nilai);
            b.setToolTipText(teks);
            b.setFocusable(true);
            b.setMargin(new Insets(2, 8, 2, 8));
            b.putClientProperty("FlatLaf.style", "arc: 8; borderWidth: 1; borderColor: #9BCDDA; background: #E9F4F7; hoverBackground: #DCF9F4; selectedBackground: #2E6FA0; selectedForeground: #FFFFFF; font: bold");
            b.setPreferredSize(new Dimension(Math.max(36, b.getPreferredSize().width), 25));
            b.setMinimumSize(b.getPreferredSize());
            b.addActionListener(e -> {
                if (sebelum == b) {           // klik kedua = batal pilih
                    grup.clearSelection();
                    sebelum = null;
                } else {
                    sebelum = b;
                }
                perbaruiKet();
                pemilik.cekTampilan();
            });
            grup.add(b);
            tombol.put(nilai, b);
            deret.add(b);
            deret.revalidate();
            return b;
        }

        private void perbaruiKet() {
            String t = " ";
            for (JToggleButton b : tombol.values()) {
                if (b.isSelected()) {
                    String tt = b.getToolTipText();
                    int p = tt.indexOf(" - ");
                    t = p > 0 ? tt.substring(p + 3) : (tt.equals(b.getText()) ? " " : tt.replace(b.getText(), "").trim());
                }
            }
            ket.setText(t.isEmpty() ? " " : t);
            ket.setVisible(!t.trim().isEmpty());
        }

        String nilai() {
            for (Map.Entry<String, JToggleButton> e : tombol.entrySet()) if (e.getValue().isSelected()) return e.getKey();
            return "";
        }

        void setNilai(String v) {
            grup.clearSelection();
            sebelum = null;
            if (!v.isEmpty()) {
                JToggleButton b = tombol.get(v);
                if (b == null) b = tambah(v, v + " (nilai lama)");   // nilai di luar pilihan tetap dapat dipertahankan
                b.setSelected(true);
                sebelum = b;
            }
            perbaruiKet();
        }

        @Override public void setEnabled(boolean en) {
            super.setEnabled(en);
            for (JToggleButton b : tombol.values()) b.setEnabled(en);
        }
    }

    private static String nilai(JComponent k) {
        if (k instanceof Segmen) return ((Segmen) k).nilai();
        return ((JTextComponent) k).getText().trim();
    }

    private static void setNilai(JComponent k, String v) {
        if (k instanceof Segmen) ((Segmen) k).setNilai(v);
        else ((JTextComponent) k).setText(v);
    }

    /** Label berbentuk pil (sudut bulat) untuk status jadwal / ringkasan. */
    static final class Pil extends JLabel {
        private Color latar = null;

        Pil() {
            setFont(new Font("Tahoma", Font.BOLD, 11));
            setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            setVisible(false);
        }

        void set(String teks, Color fg, Color bg) {
            setText(teks);
            setForeground(fg);
            latar = bg;
            setVisible(teks != null && !teks.isEmpty());
        }

        @Override protected void paintComponent(Graphics g0) {
            if (latar != null) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(latar);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g.dispose();
            }
            super.paintComponent(g0);
        }
    }

    // =====================================================================
    // Data terakhir & pengingat (dipakai juga oleh header RMPartografWeb)
    // =====================================================================
    /** true bila baris benar-benar berisi nilai parameter ini (bukan nilai pengganti 0/0, 0, -). */
    static boolean adaNyata(PanelParameterWeb.Spec sp, Map<String, Object> r) {
        if (!sp.ada(r)) return false;
        for (String v : sp.dariBaris(r).values()) if (v != null && !v.isEmpty()) return true;
        return sp.judul.equals("Urine");   // urine "-" semua = negatif, tetap dihitung diperiksa
    }

    static Map<String, Object> terakhir(PanelParameterWeb.Spec sp, List<Map<String, Object>> baris) {
        Map<String, Object> t = null;
        for (Map<String, Object> r : baris) if (adaNyata(sp, r)) t = r;
        return t;
    }

    /** Ringkasan nilai satu parameter pada satu baris, mis. "120/80, N 88". */
    static String ringkas(PanelParameterWeb.Spec sp, Map<String, Object> r) {
        Map<String, String> v = sp.dariBaris(r);
        switch (sp.judul) {
            case "Tensi & Nadi": {
                String td = v.get("sis").isEmpty() ? "" : v.get("sis") + "/" + v.get("dia");
                String n = v.get("nadi").isEmpty() ? "" : "N " + v.get("nadi");
                return (td + (td.isEmpty() || n.isEmpty() ? "" : ", ") + n);
            }
            case "Kontraksi": return v.get("kontraksi_freq") + "x/10' · " + v.get("kontraksi_durasi") + " dtk";
            case "Kemajuan Persalinan": return v.get("pembukaan_serviks") + " cm · turun " + v.get("penurunan_kepala") + "/5";
            case "Oksitosin": return v.get("oksitosin") + " U/L · " + v.get("oksitosin_tetes") + " tts";
            case "Catatan": {
                String t = v.get("catatan_kala12").replace('\n', ' ');
                return t.length() > 22 ? t.substring(0, 22) + "…" : t;
            }
            default: {
                List<String> b = new ArrayList<>();
                for (PanelParameterWeb.Isian i : sp.isian) {
                    String x = v.get(i.kunci);
                    if (x != null && !x.isEmpty()) b.add(x + (i.satuan.isEmpty() || i.satuan.startsWith("x") ? "" : " " + i.satuan));
                }
                String t = String.join(", ", b);
                return t.length() > 26 ? t.substring(0, 26) + "…" : t;
            }
        }
    }

    /**
     * Sisa menit sampai pemeriksaan berikutnya (negatif = terlambat), atau null bila tanpa jadwal / persalinan
     * tidak sedang berjalan (data lama: observasi terakhir lebih dari 8 jam lalu).
     */
    static Long sisaMenit(PanelParameterWeb.Spec sp, List<Map<String, Object>> baris, Date mulai) {
        int jadwal = jadwalMenit(sp.judul);
        if (jadwal == 0 || mulai == null) return null;
        long kini = System.currentTimeMillis(), akhir = mulai.getTime();
        for (Map<String, Object> r : baris) akhir = Math.max(akhir, ((Date) r.get("tgl_jam")).getTime());
        if (kini - akhir > 8L * 3600000L || kini < mulai.getTime()) return null;
        Map<String, Object> t = terakhir(sp, baris);
        long dasar = t == null ? mulai.getTime() : ((Date) t.get("tgl_jam")).getTime();
        return (dasar + jadwal * 60000L - kini) / 60000L;
    }

    static String teksSisa(long s) {
        if (s < 0) return "terlambat " + durasi(-s);
        if (s <= 10) return "segera (" + s + " mnt)";
        return durasi(s) + " lagi";
    }

    static String durasi(long menit) {
        if (menit < 60) return menit + " mnt";
        return (menit / 60) + " j" + (menit % 60 == 0 ? "" : " " + (menit % 60) + " m");
    }

    // =====================================================================
    // Siklus tampilan
    // =====================================================================
    /** Dipanggil induk setiap data dimuat ulang. */
    public void segarkan() {
        Date mulai = ctx.waktuMulai();
        List<Map<String, Object>> baris = ctx.baris();
        SimpleDateFormat fj = new SimpleDateFormat("HH:mm");
        for (Kartu k : kartu) {
            Map<String, Object> t = terakhir(k.spec, baris);
            if (t == null) {
                k.lblTerakhir.setText("belum ada");
            } else {
                Date w = (Date) t.get("tgl_jam");
                k.lblTerakhir.setText(ringkas(k.spec, t) + "  · " + fj.format(w));
                k.lblTerakhir.setToolTipText("Terakhir dicatat " + fTampil.format(w));
            }
            Long s = sisaMenit(k.spec, baris, mulai);
            if (s == null) k.pilJadwal.set("", null, null);
            else if (s < 0) k.pilJadwal.set(teksSisa(s), C_BAHAYA, BG_BAHAYA);
            else if (s <= 10) k.pilJadwal.set(teksSisa(s), C_WASPADA, BG_WASPADA);
            else k.pilJadwal.set(teksSisa(s), widget.TemaKhanza.AKSEN, widget.TemaKhanza.BIRU_MUDA);
            k.pilJadwal.setToolTipText("Jadwal pemantauan tiap " + durasi(jadwalMenit(k.spec.judul)));
        }
        if (barisEdit != null) {   // baris yang diedit mungkin sudah berubah / terhapus
            Map<String, Object> baru = cariBaris(s(barisEdit.get("tgl")), s(barisEdit.get("jam")));
            if (baru == null) kosongForm(false);
            else barisEdit = baru;
        }
        if (!waktuDiisi && mulai != null) {
            spWaktu.setDate(waktuBawaan(mulai));
            waktuDiisi = true;
        }
        bannerMulai.setVisible(mulai == null);
        boolean aktif = ctx.bolehEdit() && mulai != null;
        for (Kartu k : kartu) k.setAktif(ctx.bolehEdit());
        spWaktu.setEnabled(aktif && barisEdit == null);
        btnSekarang.setEnabled(aktif && barisEdit == null);
        btnBatal.setEnabled(ctx.bolehEdit());
        perbaruiMenit();
        perbaruiTombolSimpan();
        tampilMode();
    }

    private static String s(Object o) { return o == null ? "" : o.toString().trim(); }

    private Map<String, Object> cariBaris(String tgl, String jam) {
        for (Map<String, Object> r : ctx.baris()) {
            if (tgl.equals(s(r.get("tgl"))) && jam.equals(s(r.get("jam")))) return r;
        }
        return null;
    }

    /** Sama dengan versi per-parameter: sekarang bila masih dalam lembar 16 jam, bila tidak 30 menit setelah observasi terakhir. */
    private Date waktuBawaan(Date mulai) {
        long sekarang = System.currentTimeMillis();
        long[] ac = PartografWebGrafik.acuan(mulai, ctx.baris());
        long awalLembar = ac[0] - ac[1] * 60000L;
        if (sekarang >= awalLembar && sekarang <= awalLembar + 16L * 3600000L) return new Date(sekarang);
        long terakhir = mulai.getTime();
        for (Map<String, Object> r : ctx.baris()) terakhir = Math.max(terakhir, ((Date) r.get("tgl_jam")).getTime());
        return new Date(terakhir + 30L * 60000L);
    }

    private void perbaruiMenit() {
        Date mulai = ctx.waktuMulai();
        if (mulai == null) {
            lblMenit.setText(" ");
            return;
        }
        Date w = barisEdit != null ? (Date) barisEdit.get("tgl_jam") : spWaktu.getDate();
        long[] ac = PartografWebGrafik.acuan(mulai, ctx.baris());
        boolean adaKemajuan = false;
        for (Map<String, Object> r : ctx.baris()) if (!s(r.get("pembukaan_serviks")).isEmpty()) { adaKemajuan = true; break; }
        String t;
        if (!adaKemajuan) {
            t = "Belum ada pembukaan serviks: entri Kemajuan Persalinan pertama menjadi titik awal grafik.";
        } else {
            long m = PartografWebGrafik.menit(ac, w);
            t = "Posisi pada grafik: jam ke-" + String.format("%.1f", m / 60.0) + " (menit ke-" + m + ")";
            if (m / 60.0 > 16) t += "  - di luar lembar 16 jam";
        }
        if (w.getTime() > System.currentTimeMillis() + 5L * 60000L) t = "Perhatian: jam periksa di masa depan. " + t;
        lblMenit.setText(t);
    }

    private void perbaruiTombolSimpan() {
        int n = 0;
        for (Kartu k : kartu) if (k.terisi()) n++;
        boolean boleh = ctx.bolehEdit() && ctx.waktuMulai() != null;
        if (barisEdit != null) {
            btnSimpan.setText("Simpan Perubahan");
            btnSimpan.setEnabled(boleh);
        } else {
            btnSimpan.setText(n == 0 ? "Simpan Observasi" : "Simpan " + n + " Parameter");
            btnSimpan.setEnabled(boleh && n > 0);
        }
    }

    private void tampilMode() {
        if (!ctx.bolehEdit()) {
            lblMode.setForeground(C_BAHAYA);
            lblMode.setText("Mode lihat saja - Anda tidak dapat mengubah data ini.");
        } else if (barisEdit != null) {
            lblMode.setForeground(C_WASPADA);
            lblMode.setText("<html>Mengedit observasi " + fTampil.format((Date) barisEdit.get("tgl_jam"))
                    + " (jam dikunci).<br><span style='font-weight:normal'>Kosongkan kartu untuk menghapus parameternya · Esc = batal edit</span></html>");
        } else {
            lblMode.setForeground(widget.TemaKhanza.AKSEN);
            lblMode.setText("+ Observasi baru");
        }
        btnBatal.setText(barisEdit != null ? "Batal Edit" : "Kosongkan");
    }

    private void kosongForm(boolean fokus) {
        barisEdit = null;
        adaSaatEdit.clear();
        for (Kartu k : kartu) {
            k.kosong();
            k.cekTampilan();
        }
        boolean aktif = ctx.bolehEdit() && ctx.waktuMulai() != null;
        spWaktu.setEnabled(aktif);
        btnSekarang.setEnabled(aktif);
        tampilMode();
        perbaruiMenit();
        perbaruiTombolSimpan();
        if (fokus && !kartu.isEmpty()) fokusPertama(kartu.get(0));
    }

    private void fokusPertama(Kartu k) {
        for (JComponent c : k.input.values()) {
            if (c instanceof Segmen) {
                for (Component b : ((Segmen) c).deret.getComponents()) if (b instanceof JToggleButton) { b.requestFocusInWindow(); return; }
            } else {
                c.requestFocusInWindow();
                return;
            }
        }
    }

    /** Muat semua parameter pada baris (satu jam) ke kartu untuk diedit. */
    public void mulaiEdit(Map<String, Object> baris) {
        if (baris == null) return;
        if (!ctx.bolehEdit()) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        boolean adaIsian = false;
        for (Kartu k : kartu) if (k.terisi()) { adaIsian = true; break; }
        if (adaIsian && barisEdit == null && JOptionPane.showConfirmDialog(this,
                "Isian observasi yang belum disimpan akan diganti dengan data jam yang dipilih. Lanjutkan?", "Edit observasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        barisEdit = baris;
        adaSaatEdit.clear();
        awalEdit.clear();
        for (Kartu k : kartu) {
            k.kosong();
            if (adaNyata(k.spec, baris)) {
                k.isiForm(k.spec.dariBaris(baris));
                adaSaatEdit.add(k);
                awalEdit.put(k, k.nilaiForm());
            }
            k.cekTampilan();
        }
        spWaktu.setDate((Date) baris.get("tgl_jam"));
        spWaktu.setEnabled(false);
        btnSekarang.setEnabled(false);
        tampilMode();
        perbaruiMenit();
        perbaruiTombolSimpan();
        lblPesan.setText(" ");
    }

    // =====================================================================
    // Validasi & simpan
    // =====================================================================
    private String validasi(Kartu k, Map<String, String> n, List<String> rentang) {
        for (PanelParameterWeb.Isian i : k.spec.isian) {
            String v = n.get(i.kunci);
            if (v == null || v.isEmpty()) {
                if (i.wajib) return i.label + " harus diisi.";
                continue;
            }
            if (i.angka) {
                double d;
                try {
                    d = Double.parseDouble(v);
                } catch (NumberFormatException e) {
                    return i.label + " harus berupa angka.";
                }
                if (!i.desimal && d != Math.rint(d)) return i.label + " harus bilangan bulat.";
                if ((i.min != null && d < i.min) || (i.max != null && d > i.max)) {
                    rentang.add(k.spec.judul + ": " + i.label + " = " + fmt(d) + " (lazimnya " + fmt(i.min) + " - " + fmt(i.max) + ")");
                }
            }
        }
        return k.spec.validasi(n);
    }

    private static String fmt(Double d) {
        if (d == null) return "";
        return d == Math.rint(d) ? String.valueOf(d.longValue()) : String.valueOf(d);
    }

    private void simpan() {
        if (!ctx.bolehEdit()) {
            JOptionPane.showMessageDialog(this, "Anda tidak berhak mengedit data ini.");
            return;
        }
        if (ctx.noRawat().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pasien belum dipilih...!");
            return;
        }
        if (ctx.waktuMulai() == null) {
            JOptionPane.showMessageDialog(this, "Isi dulu Tanggal & Jam Mulai Observasi.");
            if (keDataAwal != null) keDataAwal.run();
            return;
        }
        List<Kartu> diisi = new ArrayList<>();
        for (Kartu k : kartu) if (k.terisi()) diisi.add(k);
        if (barisEdit == null && diisi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada parameter yang diisi.");
            return;
        }
        List<String> rentang = new ArrayList<>();
        Map<String, String> cols = new LinkedHashMap<>();
        List<String> nama = new ArrayList<>();
        for (Kartu k : diisi) {
            Map<String, String> n = k.nilaiForm();
            // mode edit: kartu yang tidak diubah tidak divalidasi & tidak ditulis ulang, supaya nilai lama
            // (mis. "5,5" atau format web lama) tidak memblokir simpan dan tidak berubah format
            if (barisEdit != null && n.equals(awalEdit.get(k))) continue;
            String err = validasi(k, n, rentang);
            if (err != null) {
                k.scrollRectToVisible(new java.awt.Rectangle(0, 0, k.getWidth(), k.getHeight()));
                fokusPertama(k);
                JOptionPane.showMessageDialog(this, "[" + k.spec.judul + "] " + err, "Periksa isian", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cols.putAll(k.spec.keKolom(n));
            nama.add(k.spec.judul);
        }
        if (!rentang.isEmpty() && JOptionPane.showConfirmDialog(this, "Nilai berikut di luar rentang yang lazim:\n• "
                + String.join("\n• ", rentang) + "\n\nTetap simpan?", "Periksa nilai", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            Connection kon = ctx.koneksi();
            if (barisEdit != null) {
                simpanEdit(kon, diisi, cols);
                return;
            }
            Date w = spWaktu.getDate();
            if (w.getTime() > System.currentTimeMillis() + 5L * 60000L && JOptionPane.showConfirmDialog(this,
                    "Jam periksa " + fTampil.format(w) + " berada di masa depan. Tetap simpan?", "Periksa jam",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            String tgl = fTgl.format(w), jam = fJam.format(w) + ":00";
            Map<String, Object> ada = cariBaris(tgl, jam);
            if (ada != null) {
                List<String> timpa = new ArrayList<>();
                for (Kartu k : diisi) if (adaNyata(k.spec, ada)) timpa.add(k.spec.judul + " (" + ringkas(k.spec, ada) + ")");
                if (!timpa.isEmpty() && JOptionPane.showConfirmDialog(this, "Pada " + fTampil.format(w) + " sudah ada:\n• "
                        + String.join("\n• ", timpa) + "\n\nTimpa dengan nilai baru?", "Konfirmasi",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                // nilai pengganti jangan menimpa data lain pada jam yang sama (mis. isi nadi saja, TD lama tetap)
                if ("0/0".equals(cols.get("tensi"))) cols.remove("tensi");
                if ("0".equals(cols.get("nadi"))) cols.remove("nadi");
            }
            PartografWebDao.simpanKala12(kon, ctx.noRawat(), tgl, jam, ctx.nip(), cols);
            kosongForm(false);
            spWaktu.setDate(new Date(w.getTime() + 30L * 60000L));   // siap catat 30 menit berikutnya
            ctx.segarkan();
            lblPesan.setForeground(C_BAIK);
            lblPesan.setText("Tersimpan " + fTampil.format(w) + ": " + String.join(", ", nama));
        } catch (Exception e) {
            System.out.println("Notif Simpan Observasi Partograf : " + e);
            JOptionPane.showMessageDialog(this, "Gagal menyimpan : " + e.getMessage());
        }
    }

    private void simpanEdit(Connection kon, List<Kartu> diisi, Map<String, String> cols) throws Exception {
        Map<String, Object> b = barisEdit;
        String tgl = s(b.get("tgl")), jam = s(b.get("jam"));
        List<String> hapus = new ArrayList<>();
        List<String> kolomHapus = new ArrayList<>();
        boolean titikAwal = false;
        for (Kartu k : adaSaatEdit) {
            if (diisi.contains(k)) continue;
            hapus.add(k.spec.judul);
            for (String c : k.spec.kolomHapus) kolomHapus.add(c);
            if (k.spec.tampilJamFase && pertamaKemajuan(b) && ctx.baris().size() > 1) titikAwal = true;
        }
        if (cols.isEmpty() && hapus.isEmpty()) {
            kosongForm(false);
            return;
        }
        if (!hapus.isEmpty()) {
            String pesan = "Parameter berikut akan DIHAPUS pada " + fTampil.format((Date) b.get("tgl_jam")) + ":\n• "
                    + String.join("\n• ", hapus) + (cols.isEmpty() ? "" : "\n\nParameter lain yang terisi disimpan sebagai perubahan.");
            if (titikAwal) pesan += "\n\nPERHATIAN: Kemajuan Persalinan ini adalah TITIK AWAL grafik. Menghapusnya menggeser posisi SEMUA data.";
            if (JOptionPane.showConfirmDialog(this, pesan + "\n\nLanjutkan?", "Konfirmasi hapus", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        }
        if (!cols.isEmpty()) PartografWebDao.ubahKala12(kon, ctx.noRawat(), tgl, jam, ctx.nip(), cols);
        if (!kolomHapus.isEmpty()) PartografWebDao.kosongkanKolom(kon, ctx.noRawat(), tgl, jam, kolomHapus.toArray(new String[0]));
        Date w = (Date) b.get("tgl_jam");
        kosongForm(false);
        ctx.segarkan();
        lblPesan.setForeground(C_BAIK);
        lblPesan.setText("Perubahan observasi " + fTampil.format(w) + " tersimpan" + (hapus.isEmpty() ? "" : " (dihapus: " + String.join(", ", hapus) + ")"));
    }

    /** true bila baris ini adalah entri pembukaan serviks paling awal (titik nol grafik). */
    boolean pertamaKemajuan(Map<String, Object> b) {
        for (Map<String, Object> r : ctx.baris()) {
            if (s(r.get("pembukaan_serviks")).isEmpty()) continue;
            return r == b || (s(r.get("tgl")).equals(s(b.get("tgl"))) && s(r.get("jam")).equals(s(b.get("jam"))));
        }
        return false;
    }

    /** Batalkan mode edit bila baris yang sedang diedit dihapus dari luar. */
    public void batalEditBila(Map<String, Object> b) {
        if (barisEdit != null && b != null && s(barisEdit.get("tgl")).equals(s(b.get("tgl"))) && s(barisEdit.get("jam")).equals(s(b.get("jam")))) {
            kosongForm(false);
        }
    }

    public void pesan(String teks, boolean baik) {
        lblPesan.setForeground(baik ? C_BAIK : C_BAHAYA);
        lblPesan.setText(teks);
    }
}
