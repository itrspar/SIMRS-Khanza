package widget;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import javax.swing.UIManager;

/**
 * Tema tampilan SIMRS Khanza berbasis FlatLaf.
 * Dipasang SEKALI di awal aplikasi (SIMRSKhanza.main) sebelum form apa pun dibuat.
 * Widget tidak boleh lagi memanggil UIManager.setLookAndFeel sendiri; semua warna,
 * huruf dan ukuran diatur di sini. Ukuran disetel untuk komponen setinggi 23 px
 * (standar form Khanza) sehingga posisi komponen di form tidak perlu diubah.
 */
public final class TemaKhanza {
    // [juli] Tema "fresh" — diturunkan dari Color Hunt "Popular", palet Teal-Biru
    // (https://colorhunt.co/palettes/popular, #15D8B3/#49A4BB/#2E6FA0/#2F39A9), semua hue
    // sejuk (169-235 derajat) jadi tidak bentrok dengan merah/kuning status (Sudah/Batal).
    // AKSEN diganti dari #009CD7 -> #2E6FA0: kontras vs putih naik dari 3.12 ke 5.39,
    // jadi garis tab & fokus tombol lebih jelas terlihat, bukan cuma soal selera.
    public static final Color AKSEN = new Color(0x2E6FA0);
    /** Warna baris belang tabel (dipakai juga oleh fungsi.WarnaTable*). */
    public static final Color ZEBRA = new Color(0xF7F9FA);
    public static final Color TEKS  = new Color(0x323232);

    /** Biru-tosca sangat muda untuk toolbar/status bar. */
    public static final Color BIRU_MUDA = new Color(0xE9F4F7);
    /** Tombol tanpa kotak: isi saat disorot mouse, ditekan, dan saat fokus keyboard. */
    public static final Color TOMBOL_SOROT = new Color(0xDCF9F4);
    public static final Color TOMBOL_TEKAN = new Color(0xC8E4EB);
    public static final Color TOMBOL_FOKUS = new Color(0xDCF9F4);
    /** Garis pemisah tombol di toolbar. */
    public static final Color GARIS_BIRU = new Color(0x9BCDDA);
    /** Hijau-tosca terang & biru tua dari palet (cadangan: sorotan khusus, mode gelap — belum dipakai). */
    public static final Color TEAL_TERANG = new Color(0x15D8B3);
    public static final Color BIRU_TUA    = new Color(0x2F39A9);

    private static boolean terpasang = false;

    private TemaKhanza() {}

    private static String hex(Color c) {
        return String.format("#%06X", c.getRGB() & 0xFFFFFF);
    }

    public static synchronized void pasang() {
        if (terpasang) return;
        terpasang = true;
        String a = String.format("#%06X", AKSEN.getRGB() & 0xFFFFFF);
        Map<String, String> d = new HashMap<>();
        d.put("@accentColor", a);
        d.put("defaultFont", "11 Tahoma");

        // sudut & fokus: fokus digambar di DALAM kotak supaya tinggi 23 px tidak berkurang
        d.put("Component.arc", "6");
        d.put("TextComponent.arc", "6");
        d.put("Button.arc", "6");
        d.put("CheckBox.arc", "4");
        d.put("Component.focusWidth", "0");
        d.put("Component.innerFocusWidth", "1");
        d.put("Component.borderColor", "#C5CDD3");
        d.put("Component.disabledBorderColor", "#DDE2E6");
        d.put("TextField.margin", "2,6,2,6");
        d.put("ComboBox.padding", "1,6,1,6");
        d.put("Button.margin", "2,7,2,7");
        d.put("TextComponent.selectionBackground", "lighten(" + a + ",40%)");
        d.put("TextComponent.selectionForeground", "#1A1A1A");

        // tombol "tanpa kotak" (widget.Button = borderless): diatur SEKALI di sini, bukan per tombol,
        // supaya pembuatan form tetap ringan
        d.put("Button.toolbar.hoverBackground", hex(TOMBOL_SOROT));
        d.put("Button.toolbar.pressedBackground", hex(TOMBOL_TEKAN));
        d.put("Button.borderWidth", "0");
        d.put("Button.focusedBorderColor", hex(TOMBOL_FOKUS));

        // tabel: baris belang, garis tipis, seleksi jelas
        d.put("Table.rowHeight", "24");
        d.put("Table.showHorizontalLines", "true");
        d.put("Table.showVerticalLines", "true");
        // [juli] FlatLaf membaca Table.intercellSpacing SEKALI saat tabel dibuat, lalu menyimpannya
        // di dalam UI delegate -- mengubahnya lewat table.setIntercellSpacing() belakangan TIDAK
        // berpengaruh lagi. Defaultnya 0,0 (gaya modern tanpa garis); showHorizontalLines/
        // showVerticalLines=true saja TIDAK CUKUP tanpa jarak sel ini, karena garis digambar
        // di celah antarsel -- kalau celahnya 0, garisnya tidak punya ruang untuk digambar sama
        // sekali. Ini yang membuat garis tabel "hilang" (mis. tabel Nilai APGAR).
        d.put("Table.intercellSpacing", "1,1");
        d.put("Table.gridColor", "#E9EDF0");
        d.put("Table.alternateRowColor", "#F7F9FA");
        d.put("Table.selectionBackground", "lighten(" + a + ",36%)");
        d.put("Table.selectionForeground", "#111111");
        d.put("Table.selectionInactiveBackground", "lighten(" + a + ",40%)");
        d.put("Table.selectionInactiveForeground", "#111111");
        d.put("TableHeader.height", "26");
        d.put("TableHeader.background", "#F1F4F6");
        d.put("TableHeader.separatorColor", "#DDE3E8");
        d.put("TableHeader.bottomSeparatorColor", "#CFD7DD");

        // scrollbar tipis ala Windows 11
        d.put("ScrollBar.width", "10");
        d.put("ScrollBar.thumbArc", "999");
        d.put("ScrollBar.thumbInsets", "2,2,2,2");
        d.put("ScrollBar.showButtons", "false");
        d.put("ScrollBar.track", "#F4F6F8");

        // [juli] FlatLaf secara default menyatukan menu bar ke title bar dan hanya memberinya
        // lebar sebesar MenuBar.getPreferredSize() (227px di frmUtama.form) -> 3 dari 5 menu
        // (Informasi, Anjungan & Antrian, Tentang Program) terpotong habis. Menu bar dikembalikan
        // jadi baris sendiri selebar penuh jendela; dekorasi jendela (sudut membulat, tombol
        // tutup) tetap dipakai.
        d.put("TitlePane.menuBarEmbedded", "false");

        // tab
        d.put("TabbedPane.tabHeight", "28");
        d.put("TabbedPane.selectedBackground", "#FFFFFF");
        d.put("TabbedPane.underlineColor", a);
        d.put("TabbedPane.inactiveUnderlineColor", a);
        d.put("TabbedPane.tabSelectionHeight", "3");
        d.put("TabbedPane.hoverColor", "lighten(" + a + ",50%)");

        try {
            FlatLaf.setGlobalExtraDefaults(d);
            if (FlatLightLaf.setup()) return;
        } catch (Throwable e) {
            System.out.println("Notif : Tema FlatLaf gagal dipasang, pakai tampilan sistem : " + e);
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Notif : " + e);
        }
    }
}
