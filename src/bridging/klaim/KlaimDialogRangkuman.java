package bridging.klaim;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import widget.TemaKhanza;

/**
 * [juli] Jendela "Rangkuman & Analisa Koding" (non-modal) — dibuka dari Langkah 2/3 form klaim, berdampingan dengan
 * tabel koding. Isi dari {@link KlaimRangkuman}; tombol Segarkan membaca ulang (mis. setelah menambah kode).
 * Hanya menampilkan; tidak mengubah data.
 */
public class KlaimDialogRangkuman extends JDialog {

    private final JEditorPane isi = new JEditorPane("text/html", "");
    private final widget.Button btnSegarkan = new widget.Button();
    private final widget.Button btnTutup = new widget.Button();
    private Supplier<KlaimRangkuman.Hasil> sumber;
    private String judulPasien = "";

    public KlaimDialogRangkuman(Window pemilik) {
        super(pemilik, "Rangkuman & Analisa Koding", ModalityType.MODELESS);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        widget.InternalFrame bingkai = new widget.InternalFrame();
        bingkai.setLayout(new BorderLayout());
        bingkai.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TemaKhanza.GARIS_BIRU),
                "::[ Rangkuman Pelayanan & Analisa Koding ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50)));
        isi.setEditable(false);
        isi.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        isi.setFont(new java.awt.Font("Tahoma", 0, 11));
        widget.ScrollPane gulir = new widget.ScrollPane();
        gulir.setViewportView(isi);
        bingkai.add(gulir, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 9));
        bawah.setOpaque(false);
        btnSegarkan.setText("Segarkan");
        btnSegarkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png")));
        btnSegarkan.setToolTipText("Baca ulang rangkuman & analisa (setelah menambah/menghapus kode)");
        btnSegarkan.addActionListener(e -> muat());
        btnTutup.setText("Tutup");
        btnTutup.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png")));
        btnTutup.addActionListener(e -> dispose());
        bawah.add(btnSegarkan);
        bawah.add(btnTutup);
        bingkai.add(bawah, BorderLayout.SOUTH);
        getContentPane().add(bingkai);
    }

    /** @param pasien teks judul (nama/RM) — data pasien hanya tampil di layar ini. */
    public void tampilkan(String pasien, Supplier<KlaimRangkuman.Hasil> sumber) {
        this.judulPasien = pasien == null ? "" : pasien;
        this.sumber = sumber;
        muat();
    }

    public void muat() {
        if (sumber == null) return;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnSegarkan.setEnabled(false);
        isi.setText("<html><body style='font-family:Tahoma;font-size:11pt;color:#6b6b6b'>Menyusun rangkuman…</body></html>");
        new Thread(() -> {
            String html;
            try {
                html = html(sumber.get());
            } catch (Exception e) {
                System.out.println("Notif KlaimDialogRangkuman : " + e);
                html = "<html><body style='font-family:Tahoma'>Rangkuman gagal disusun: " + esc(String.valueOf(e.getMessage())) + "</body></html>";
            }
            final String h = html;
            SwingUtilities.invokeLater(() -> {
                isi.setText(h);
                isi.setCaretPosition(0);
                btnSegarkan.setEnabled(true);
                setCursor(Cursor.getDefaultCursor());
            });
        }, "klaim-rangkuman").start();
    }

    String html(KlaimRangkuman.Hasil h) {
        StringBuilder sb = new StringBuilder("<html><body style='font-family:Tahoma;font-size:10pt;color:#323232;margin:6px'>");
        sb.append("<div style='font-size:11pt'><b>").append(esc(judulPasien)).append("</b></div>");

        sb.append("<h3 style='color:#2E6FA0;margin:8px 0 2px 0'>Analisa</h3>");
        for (String kat : new String[]{"Koding", "Dokumen", "Mutu"}) {
            boolean judul = false;
            for (KlaimRangkuman.Peringatan p : h.peringatan) {
                if (!kat.equals(p.kategori)) continue;
                if (!judul) {
                    sb.append("<div style='margin-top:4px;color:#6b6b6b'><b>").append(kat).append(kat.equals("Mutu") ? " (akreditasi)" : "").append("</b></div><ul style='margin:0 0 0 16px'>");
                    judul = true;
                }
                String warna = p.penting ? "#B4500A" : kat.equals("Mutu") ? "#2E7D32" : "#323232";
                sb.append("<li style='color:").append(warna).append("'>").append(p.penting ? "<b>! </b>" : "").append(esc(p.teks)).append("</li>");
            }
            if (judul) sb.append("</ul>");
        }

        sb.append("<h3 style='color:#2E6FA0;margin:10px 0 2px 0'>Rangkuman pelayanan</h3>");
        if (h.bagian.isEmpty()) sb.append("<div style='color:#6b6b6b'>Belum ada data pelayanan tercatat untuk kunjungan ini.</div>");
        for (KlaimRangkuman.Bagian b : h.bagian) {
            sb.append("<div style='margin-top:6px'><b>").append(esc(b.judul)).append("</b></div><ul style='margin:0 0 0 16px'>");
            for (String s : b.baris) sb.append("<li>").append(esc(s)).append("</li>");
            sb.append("</ul>");
        }
        sb.append("<div style='margin-top:8px;color:#6b6b6b'>Saran kode prosedur dari aturan & riwayat koding RS tampil di daftar <b>Saran</b> panel prosedur (kolom Sumber).</div>");
        return sb.append("</body></html>").toString();
    }

    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
