package khanzaanjunganmandiri;

import fungsi.koneksiDB;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Check-in pasien Mobile JKN. Mengikuti BtnCheckin di DlgReg (aplikasi utama):
 * reg_periksa sudah dibuat saat booking, jadi check-in hanya menandai booking
 * 'Checkin' (validasi=now()), menghapus catatan batal, dan memperbarui jam_reg.
 * Pengiriman task ID dikerjakan KhanzaHMSServiceMobileJKN dari kolom
 * status/validasi tersebut, bukan dari kiosk.
 */
public class MobileJKN {

    public static class Booking {
        public String noBooking, noRawat, noReg, noRM, nama, poli, dokter, noAntrean, jam, jenis, nomorKartu, nik;
        public boolean bpjs;
        public boolean sudahCheckin;
        public boolean sudahSEP;
        /** Pasien baru dari Mobile JKN yang data dirinya belum dilengkapi petugas (lihat dataBelumLengkap). */
        public boolean belumLengkap;
    }

    /**
     * Pasien baru dari Mobile JKN disimpan WS dengan tempat lahir, nama ibu, dan pekerjaan berisi "-". Bila ketiganya
     * masih belum diisi, pasien harus ke loket pendaftaran dulu untuk melengkapi data; check-in di anjungan ditolak.
     * Pasien lama yang sebagian kolomnya "-" tidak terkena karena ketiganya harus kosong sekaligus.
     * Gangguan membaca data tidak memblokir pasien (dianggap lengkap); check-in sendiri tetap memeriksa databasenya.
     */
    private static boolean dataBelumLengkap(String noRM) {
        if (!Pengaturan.aktif("CHECKINWAJIBLENGKAP", true) || noRM == null || noRM.isEmpty()) {
            return false;
        }
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "select nm_ibu,tmp_lahir,pekerjaan from pasien where no_rkm_medis=?")) {
            ps.setString(1, noRM);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && kosong(rs.getString(1)) && kosong(rs.getString(2)) && kosong(rs.getString(3));
            }
        } catch (Exception e) {
            System.out.println("MobileJKN.dataBelumLengkap : " + e);
            return false;
        }
    }

    private static boolean kosong(String isi) {
        return isi == null || isi.trim().matches("[-.\\s0]*");
    }

    private MobileJKN() {}

    /**
     * Cari booking hari ini berdasarkan nomor kartu BPJS, NIK, No. RM, atau nomor booking.
     * NIK dicocokkan ke data booking dan juga ke NIK di data pasien (pasien.no_ktp).
     * @return booking, atau null bila tidak ditemukan
     */
    public static Booking cari(String kunci) {
        String sql = "select r.nobooking,ifnull(r.no_rawat,'') no_rawat,ifnull(rp.no_reg,'') no_reg,ifnull(nullif(r.norm,''),ifnull(p2.no_rkm_medis,'')) norm,"
                + "ifnull(p.nm_pasien,ifnull(p2.nm_pasien,'')) nama,ifnull(pl.nm_poli,'') poli,ifnull(d.nm_dokter,'') dokter,"
                + "r.nomorantrean,r.jampraktek,r.jeniskunjungan,ifnull(r.nomorkartu,'') nomorkartu,r.status,"
                + "ifnull(nullif(r.nik,''),ifnull(p.no_ktp,ifnull(p2.no_ktp,''))) nik_pasien "
                + "from referensi_mobilejkn_bpjs r "
                + "left join reg_periksa rp on rp.no_rawat=r.no_rawat "
                + "left join pasien p on p.no_rkm_medis=r.norm "
                + "left join pasien p2 on p2.no_peserta=r.nomorkartu and r.nomorkartu<>'' "
                + "left join maping_poli_bpjs mp on mp.kd_poli_bpjs=r.kodepoli "
                + "left join poliklinik pl on pl.kd_poli=mp.kd_poli_rs "
                + "left join dokter d on d.kd_dokter=r.kodedokter "
                + "where r.tanggalperiksa=current_date() and r.status in ('Belum','Checkin') "
                + "and (r.nomorkartu=? or r.norm=? or r.nik=? or r.nobooking=? or p.no_ktp=? or p2.no_ktp=?) "
                + "order by (r.status='Belum') desc limit 1";
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, kunci);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Booking b = new Booking();
                b.noBooking = rs.getString("nobooking");
                b.noRawat = rs.getString("no_rawat");
                b.noReg = rs.getString("no_reg");
                b.noRM = rs.getString("norm");
                b.nama = rs.getString("nama");
                b.poli = rs.getString("poli");
                b.dokter = rs.getString("dokter");
                b.noAntrean = rs.getString("nomorantrean");
                b.jam = rs.getString("jampraktek");
                b.jenis = rs.getString("jeniskunjungan");
                b.nomorKartu = rs.getString("nomorkartu");
                b.nik = rs.getString("nik_pasien");
                b.bpjs = !b.nomorKartu.isEmpty();
                b.sudahCheckin = rs.getString("status").equals("Checkin");
                b.belumLengkap = dataBelumLengkap(b.noRM);
                b.sudahSEP = !b.noRawat.isEmpty() && ada("select count(bridging_sep.no_sep) from bridging_sep where bridging_sep.no_rawat=?", b.noRawat);
                return b;
            }
        } catch (Exception e) {
            System.out.println("MobileJKN.cari : " + e);
            return null;
        }
    }

    /**
     * Check-in. @return null bila berhasil, selain itu pesan untuk pasien.
     */
    public static String checkin(Booking b) {
        if (b.belumLengkap) {
            return "Data diri Anda perlu dilengkapi petugas. Silakan menuju loket pendaftaran.";
        }
        if (b.noRawat.isEmpty()) {
            return "Data pendaftaran Anda belum lengkap. Silakan menuju loket pendaftaran.";
        }
        try {
            int ubah;
            try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                    "update referensi_mobilejkn_bpjs set status='Checkin',validasi=now() "
                    + "where no_rawat=? and nobooking=? and status='Belum' and tanggalperiksa=current_date()")) {
                ps.setString(1, b.noRawat);
                ps.setString(2, b.noBooking);
                ubah = ps.executeUpdate();
            }
            if (ubah == 0) {
                return "Check-in tidak dapat diproses. Silakan menuju loket pendaftaran.";
            }
            try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                    "delete from referensi_mobilejkn_bpjs_batal where nobooking=?")) {
                ps.setString(1, b.noBooking);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                    "update reg_periksa set jam_reg=current_time() where no_rawat=?")) {
                ps.setString(1, b.noRawat);
                ps.executeUpdate();
            }
            berkasDikirim(b.noRawat);
            return null;
        } catch (Exception e) {
            System.out.println("MobileJKN.checkin : " + e);
            return "Terjadi gangguan. Silakan menuju loket pendaftaran.";
        }
    }

    /**
     * Menandai berkas 'Sudah Dikirim' di mutasi_berkas, seperti jawaban Ya pada konfirmasi kirim berkas
     * di DlgReg. Hanya bila belum ada catatan: status yang sudah maju (diterima, kembali, dan seterusnya)
     * tidak diubah. Kegagalan di sini tidak membatalkan check-in yang sudah tersimpan.
     */
    private static void berkasDikirim(String noRawat) {
        String nol = "'0000-00-00 00:00:00'";
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "insert into mutasi_berkas (no_rawat,status,dikirim,diterima,kembali,tidakada,ranap) "
                + "select ?,'Sudah Dikirim',now()," + nol + "," + nol + "," + nol + "," + nol + " from dual "
                + "where not exists (select 1 from mutasi_berkas where mutasi_berkas.no_rawat=?)")) {
            ps.setString(1, noRawat);
            ps.setString(2, noRawat);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("MobileJKN.berkasDikirim : " + e);
        }
    }

    private static boolean ada(String sql, String arg) {
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(sql)) {
            ps.setString(1, arg);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.out.println("MobileJKN.ada : " + e);
            return false;
        }
    }
}
