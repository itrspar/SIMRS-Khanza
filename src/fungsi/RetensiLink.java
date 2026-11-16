package fungsi;

import java.net.URLEncoder;

/**
 * Sel HTML "File Retensi" untuk Riwayat Perawatan: nama berkas sebagai tautan yang dibuka di browser.
 * Kelas milik juli (bukan upstream) supaya perubahan di RMRiwayatPerawatan cukup satu baris.
 */
public final class RetensiLink {

    private RetensiLink() {
    }

    /**
     * @param base   alamat folder modul web, mis. http://host:port/webapps/medrec/
     * @param ukuran lebar=tinggi gambar (piksel) untuk berkas gambar, seperti bawaan upstream
     * @param lokasi isi kolom retensi_pasien.lokasi_pdf, mis. pages/upload/BROSUR_RS.pdf
     * @return JPG/JPEG/PNG: gambar tampil langsung (klik = buka di browser); selain itu (PDF dll): nama file sebagai tautan; "-" bila lokasi kosong
     */
    public static String sel(String base, String lokasi, int ukuran) {
        if (lokasi == null || lokasi.trim().isEmpty()) {
            return "<td valign='top' align='left'>-</td>";
        }
        String path = lokasi.trim().replace('\\', '/');
        String nama = path.substring(path.lastIndexOf('/') + 1);
        StringBuilder url = new StringBuilder(base);
        String[] bagian = path.split("/");
        for (int i = 0; i < bagian.length; i++) {
            if (bagian[i].isEmpty() || bagian[i].equals("..")) {
                continue;
            }
            if (url.charAt(url.length() - 1) != '/') {
                url.append('/');
            }
            url.append(encode(bagian[i]));
        }
        String ext = nama.contains(".") ? nama.substring(nama.lastIndexOf('.') + 1).toLowerCase() : "";
        if (ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png")) {
            return "<td valign='top' align='center'><a href='" + url + "'><img alt='" + escapeHtml(nama) + "' src='" + url
                    + "' width='" + ukuran + "' height='" + ukuran + "'/></a></td>";
        }
        return "<td valign='top' align='left'><a href='" + url + "'>" + escapeHtml(nama) + "</a></td>";
    }

    private static String encode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return s;
        }
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&#39;");
    }
}
