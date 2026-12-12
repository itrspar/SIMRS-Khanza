package bridging.klaim;

import java.awt.Component;
import java.awt.Cursor;
import javax.swing.JOptionPane;

/**
 * [juli] Satu pintu menu "IDRG" (Kasir Ralan, Kamar Inap): membuka form klaim lama atau baru sesuai pengaturan
 * {@code idrg_klaim_setting.form_baru_aktif}: 0 = form lama (bawaan, juga bila migrasi belum dijalankan),
 * 1 = form baru, 2 = tanya setiap kali dibuka (masa uji coba). Mengganti pengaturan tidak perlu jar baru.
 */
public final class KlaimPembuka {

    private KlaimPembuka() {
    }

    /**
     * Buka "Generate Berkas Klaim" (rekammedis.GenerateBerkasKlaim) untuk satu kunjungan, sama seperti menu klik kanan
     * Kasir Ralan / Kamar Inap: non-modal, hak simpan diatur {@code isCek()} form itu (inacbg_klaim_baru_manual2).
     *
     * @return jendela yang dibuka (pemanggil boleh menutupnya bersama form sendiri), null bila gagal.
     */
    public static javax.swing.JDialog bukaBerkasKlaim(Component pemanggil, Component acuan, String noRawat) {
        if (noRawat == null || noRawat.trim().isEmpty()) {
            JOptionPane.showMessageDialog(pemanggil, "Pilih pasien lebih dahulu.", "Generate Berkas Klaim", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        if (pemanggil != null) pemanggil.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            rekammedis.GenerateBerkasKlaim form = new rekammedis.GenerateBerkasKlaim(null, false);
            form.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            form.isCek();
            int w = acuan != null && acuan.getWidth() > 0 ? acuan.getWidth() - 20 : 1000;
            int h = acuan != null && acuan.getHeight() > 0 ? acuan.getHeight() - 20 : 600;
            form.setSize(Math.max(900, w), Math.max(500, h));
            form.setLocationRelativeTo(acuan);
            form.setVisible(true);
            // tanggal akhir pencarian = hari ini; tanggal awal diisi form dari tgl registrasi (isRawat)
            form.setNoRm(noRawat.trim(), new java.util.Date());
            return form;
        } catch (Exception e) {
            System.out.println("Notif KlaimPembuka berkas klaim : " + e);
            JOptionPane.showMessageDialog(pemanggil, "Generate Berkas Klaim gagal dibuka: " + e.getMessage(), "Generate Berkas Klaim", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            if (pemanggil != null) pemanggil.setCursor(Cursor.getDefaultCursor());
        }
    }

    /** Mode dari pengaturan; galat apa pun = 0 (form lama), agar menu tidak pernah macet. */
    public static String mode() {
        try {
            KlaimRepo repo = new KlaimRepo(fungsi.koneksiDB.condb());
            String m = KlaimSetting.muat(repo).get(KlaimSetting.FORM_BARU_AKTIF);
            return m == null ? "0" : m.trim();
        } catch (Exception e) {
            System.out.println("Notif KlaimPembuka : " + e);
            return "0";
        }
    }

    /**
     * @param pemanggil form pemanggil (untuk kursor tunggu)
     * @param acuan     panel acuan ukuran & posisi, biasanya {@code internalFrame1} pemanggil
     */
    public static void buka(Component pemanggil, Component acuan, String noRawat, String noRM, String nama) {
        String mode = mode();
        boolean baru = "1".equals(mode);
        if ("2".equals(mode)) {
            Object[] pilihan = {"Form baru", "Form lama", "Batal"};
            int p = JOptionPane.showOptionDialog(pemanggil, "Buka klaim iDRG/INACBG pasien " + nama + " dengan form mana?",
                    "Klaim iDRG", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[0]);
            if (p == 2 || p < 0) return;
            baru = p == 0;
        }
        if (pemanggil != null) pemanggil.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            if (baru) {
                KlaimIDRG f = new KlaimIDRG(null, false);
                f.aturUkuran(acuan);
                f.setDiagnosa(noRawat, noRM, nama);
                f.setVisible(true);
            } else {
                bridging.INACBGDataIDRG ina = new bridging.INACBGDataIDRG(null, false);
                ina.setSize(acuan.getWidth(), acuan.getHeight());
                ina.setLocationRelativeTo(acuan);
                ina.setDiagnosa(noRawat, noRM, nama);
                ina.setVisible(true);
            }
        } finally {
            if (pemanggil != null) pemanggil.setCursor(Cursor.getDefaultCursor());
        }
    }
}
