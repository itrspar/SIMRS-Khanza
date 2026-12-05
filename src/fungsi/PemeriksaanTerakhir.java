package fungsi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Mengambil data pemeriksaan terbaru (tab Pemeriksaan) dari pemeriksaan_ralan
 * dan pemeriksaan_ranap untuk satu no rawat. Dipakai bersama oleh banyak form.
 *
 * Ringan: tiap tabel hanya mengambil 1 baris terbaru lewat primary key
 * (no_rawat,tgl_perawatan,jam_rawat), lalu digabung. Tanpa SELECT *.
 * Aman: PreparedStatement, ResultSet/Statement selalu ditutup, tidak pernah
 * melempar exception ke pemanggil dan tidak pernah mengembalikan null.
 * Koneksi bersama (condb) sengaja tidak ditutup.
 *
 * Contoh:
 *   PemeriksaanTerakhir p=PemeriksaanTerakhir.ambil(TNoRw.getText());
 *   if(p.ada()){ Suhu.setText(p.getSuhu()); TD.setText(p.getTensi()); }
 */
public final class PemeriksaanTerakhir {
    private static final String KOLOM =
        "tgl_perawatan,jam_rawat,berat,tinggi,tensi,suhu_tubuh,nadi,respirasi,spo2,gcs,kesadaran";
    private static final String SQL =
        "select x.* from (" +
        "(select " + KOLOM + " from pemeriksaan_ralan where no_rawat=? order by tgl_perawatan desc,jam_rawat desc limit 1) " +
        "union all " +
        "(select " + KOLOM + " from pemeriksaan_ranap where no_rawat=? order by tgl_perawatan desc,jam_rawat desc limit 1)" +
        ") x order by x.tgl_perawatan desc,x.jam_rawat desc limit 1";
    private static final PemeriksaanTerakhir KOSONG = new PemeriksaanTerakhir(null);

    private final boolean ada;
    private final String berat, tinggi, tensi, suhu, nadi, respirasi, spo2, gcs, kesadaran;

    private PemeriksaanTerakhir(ResultSet rs) {
        String[] v = new String[9];
        boolean ok = false;
        if (rs != null) {
            try {
                v[0] = rs.getString("berat");
                v[1] = rs.getString("tinggi");
                v[2] = rs.getString("tensi");
                v[3] = rs.getString("suhu_tubuh");
                v[4] = rs.getString("nadi");
                v[5] = rs.getString("respirasi");
                v[6] = rs.getString("spo2");
                v[7] = rs.getString("gcs");
                v[8] = rs.getString("kesadaran");
                ok = true;
            } catch (Exception e) {
                System.out.println("Notifikasi : " + e);
            }
        }
        ada = ok;
        berat = bersih(v[0]);
        tinggi = bersih(v[1]);
        tensi = bersih(v[2]);
        suhu = bersih(v[3]);
        nadi = bersih(v[4]);
        respirasi = bersih(v[5]);
        spo2 = bersih(v[6]);
        gcs = bersih(v[7]);
        kesadaran = bersih(v[8]);
    }

    private static String bersih(String s) {
        return s == null ? "" : s.trim();
    }

    /** Selalu mengembalikan objek (tidak null); cek ada() untuk tahu apakah data ditemukan. */
    public static PemeriksaanTerakhir ambil(String noRawat) {
        if (noRawat == null || noRawat.trim().equals("")) {
            return KOSONG;
        }
        String no = noRawat.trim();
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(SQL)) {
            ps.setQueryTimeout(10);
            ps.setString(1, no);
            ps.setString(2, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PemeriksaanTerakhir(rs);
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        return KOSONG;
    }

    /**
     * Isi otomatis kolom TTV dari pemeriksaan terakhir TANPA menimpa isian yang sudah ada.
     * Query jalan di thread terpisah (tidak menahan UI); hasil diabaikan bila no rawat
     * di form sudah berganti. Komponen boleh null (dilewati). Aman dipanggil dari EDT.
     */
    public static void isiKosong(final javax.swing.text.JTextComponent noRw,
            final javax.swing.text.JTextComponent berat, final javax.swing.text.JTextComponent tinggi,
            final javax.swing.text.JTextComponent tensi, final javax.swing.text.JTextComponent suhu,
            final javax.swing.text.JTextComponent nadi, final javax.swing.text.JTextComponent respirasi,
            final javax.swing.text.JTextComponent spo2, final javax.swing.text.JTextComponent gcs) {
        if (noRw == null) {
            return;
        }
        final String no = noRw.getText() == null ? "" : noRw.getText().trim();
        if (no.equals("")) {
            return;
        }
        new javax.swing.SwingWorker<PemeriksaanTerakhir, Void>() {
            @Override
            protected PemeriksaanTerakhir doInBackground() {
                return ambil(no);
            }

            @Override
            protected void done() {
                try {
                    PemeriksaanTerakhir p = get();
                    if (!p.ada() || !no.equals(noRw.getText().trim())) {
                        return;
                    }
                    isi(berat, p.getBerat());
                    isi(tinggi, p.getTinggi());
                    isi(tensi, p.getTensi());
                    isi(suhu, p.getSuhu());
                    isi(nadi, p.getNadi());
                    isi(respirasi, p.getRespirasi());
                    isi(spo2, p.getSpo2());
                    isi(gcs, p.getGcs());
                } catch (Exception e) {
                    System.out.println("Notifikasi : " + e);
                }
            }
        }.execute();
    }

    private static void isi(javax.swing.text.JTextComponent c, String nilai) {
        if (c != null && !nilai.equals("") && c.getText().trim().equals("")) {
            c.setText(nilai);
        }
    }

    public boolean ada() { return ada; }
    public String getBerat() { return berat; }
    public String getTinggi() { return tinggi; }
    public String getTensi() { return tensi; }
    public String getSuhu() { return suhu; }
    public String getNadi() { return nadi; }
    public String getRespirasi() { return respirasi; }
    public String getSpo2() { return spo2; }
    public String getGcs() { return gcs; }
    public String getKesadaran() { return kesadaran; }
}
