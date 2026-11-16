package khanzaanjunganmandiri;

import javax.swing.SwingUtilities;

/**
 * Anjungan Pasien Mandiri (kiosk layar sentuh).
 * Jalankan dari folder utama Khanza (setting/, report/ dibaca relatif).
 */
public class KhanzaHMSAnjunganMandiri {

    public static void main(String[] args) {
        periksaKoneksi();
        Frista.mulaiPengawas(); // hanya bila FRISTA=yes di setting/anjunganmandiri.xml
        SwingUtilities.invokeLater(() -> new frmUtama().setVisible(true));
    }

    /**
     * Memuat koneksi database lebih dulu dan mencetak penyebab bila gagal. Bila kelas koneksi gagal
     * diinisialisasi sekali (mis. mysql-connector tidak ada atau versinya lain), semua pemanggilan
     * berikutnya hanya menampilkan "Could not initialize class" tanpa sebab; di sini sebab pertama terlihat.
     */
    private static void periksaKoneksi() {
        try {
            Class.forName("fungsi.koneksiDB");
            if (fungsi.koneksiDB.condb() == null) {
                System.out.println("[Anjungan] Koneksi database GAGAL: setting/database.xml, alamat server, atau akun database salah.");
            } else {
                System.out.println("[Anjungan] Koneksi database siap.");
            }
        } catch (Throwable t) {
            System.out.println("[Anjungan] Koneksi database GAGAL dimuat: " + t);
            t.printStackTrace();
            System.out.println("[Anjungan] Biasanya library di folder lib tidak lengkap atau versinya lain: pastikan "
                    + "mysql-connector-java-5.1.47.jar dan KhanzaSecurity16bit.jar ada di folder lib di samping jar ini.");
        }
        System.out.println("[Anjungan] Folder kerja: " + new java.io.File(".").getAbsolutePath());
    }
}
