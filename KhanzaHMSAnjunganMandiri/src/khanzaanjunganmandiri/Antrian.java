package khanzaanjunganmandiri;

import fungsi.koneksiDB;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Pengambilan nomor antrian loket pendaftaran. Cara kerjanya sama dengan
 * KhanzaCetakAntrianLoket: nomor = MAX(nomor) hari ini + 1 (3 digit) pada
 * tabel antriloketcetak, dicoba ulang bila bentrok dengan mesin lain.
 */
public class Antrian {

    private Antrian() {}

    /** @return nomor yang tersimpan (mis. "012"), atau null bila gagal */
    public static String ambil() {
        for (int percobaan = 0; percobaan < 3; percobaan++) {
            String nomor = nomorBerikutnya();
            try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                    "INSERT INTO antriloketcetak (tanggal,jam,nomor,status) "
                    + "VALUES (current_date(),current_time(),?,'belum')")) {
                ps.setString(1, nomor);
                ps.executeUpdate();
                return nomor;
            } catch (Exception e) {
                System.out.println("Antrian.ambil : " + e);
            }
        }
        return null;
    }

    private static String nomorBerikutnya() {
        int terakhir = 0;
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "select ifnull(MAX(CONVERT(antriloketcetak.nomor,signed)),0) from antriloketcetak "
                + "where antriloketcetak.tanggal=current_date()");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                terakhir = rs.getInt(1);
            }
        } catch (Exception e) {
            System.out.println("Antrian.nomorBerikutnya : " + e);
        }
        return String.format("%03d", terakhir + 1);
    }

    /** Cetak nomor ke printer registrasi sesuai pengaturan. */
    public static boolean cetak(String nomor) {
        if (!Pengaturan.aktif("CETAKREGISTRASI", true)) {
            return true;
        }
        System.out.println("Antrian.cetak : nomor " + nomor + ", printer '" + Pengaturan.get("PRINTERREG", "") + "' (kosong = default)");
        String qry = "select date_format(antriloketcetak.tanggal,'%d-%m-%Y') as tanggal,antriloketcetak.nomor,antriloketcetak.jam "
                + "from antriloketcetak where antriloketcetak.tanggal=current_date and antriloketcetak.nomor='" + nomor + "'";
        return Pencetak.cetak(Pengaturan.get("LAPORANANTRIAN", "rptAntriLoket.jasper"), qry,
                Pencetak.paramRS(), Pengaturan.get("PRINTERREG", ""));
    }
}
