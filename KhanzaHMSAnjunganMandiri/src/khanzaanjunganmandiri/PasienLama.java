package khanzaanjunganmandiri;

import fungsi.koneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * Pendaftaran mandiri pasien lama (rawat jalan, cara bayar umum).
 * Aturan mengikuti DlgReg di aplikasi utama: nomor registrasi mengikuti
 * BASENOREG/URUTNOREG, nomor rawat yyyy/MM/dd/NNNNNN, biaya dari poliklinik
 * (registrasi untuk hari pendaftaran pasien, registrasilama selain itu).
 */
public class PasienLama {

    public static class Pasien {
        public String noRM, nama, alamat, namaKeluarga, hubungan, status, tglLahir;
        public int umur;
        public String sttsUmur;
    }

    public static class Pilihan {
        public final String kode, nama, ket;

        public Pilihan(String kode, String nama, String ket) {
            this.kode = kode;
            this.nama = nama;
            this.ket = ket;
        }
    }

    private PasienLama() {}

    private static Connection db() {
        return koneksiDB.condb();
    }

    /**
     * Cari pasien dari nomor yang diketik di kiosk: 16 digit dianggap NIK (pasien.no_ktp),
     * selain itu No. RM (nol di depan ditambahkan bila kurang dari 6 digit).
     * Paling banyak dua baris dikembalikan: kosong = tidak ada, dua = data ganda.
     */
    public static List<Pasien> cariKunci(String kunci) {
        if (kunci.length() == 16) {
            return baca("pasien.no_ktp=?", kunci);
        }
        List<Pasien> hasil = baca("pasien.no_rkm_medis=?", kunci);
        if (hasil.isEmpty() && kunci.length() < 6) {
            hasil = baca("pasien.no_rkm_medis=?", String.format("%06d", Long.parseLong(kunci)));
        }
        return hasil;
    }

    private static List<Pasien> baca(String kondisi, String arg) {
        List<Pasien> hasil = new ArrayList<>();
        String sql = "select pasien.no_rkm_medis,pasien.nm_pasien,date_format(pasien.tgl_lahir,'%d-%m-%Y') lahir,concat(pasien.alamat,', ',kelurahan.nm_kel,', ',kecamatan.nm_kec,', ',kabupaten.nm_kab) asal,"
                + "pasien.namakeluarga,pasien.keluarga,if(pasien.tgl_daftar=current_date(),'Baru','Lama') as daftar,"
                + "TIMESTAMPDIFF(YEAR, pasien.tgl_lahir, CURDATE()) as tahun,"
                + "(TIMESTAMPDIFF(MONTH, pasien.tgl_lahir, CURDATE()) - ((TIMESTAMPDIFF(MONTH, pasien.tgl_lahir, CURDATE()) div 12) * 12)) as bulan,"
                + "TIMESTAMPDIFF(DAY, DATE_ADD(DATE_ADD(pasien.tgl_lahir,INTERVAL TIMESTAMPDIFF(YEAR, pasien.tgl_lahir, CURDATE()) YEAR),"
                + " INTERVAL TIMESTAMPDIFF(MONTH, pasien.tgl_lahir, CURDATE()) - ((TIMESTAMPDIFF(MONTH, pasien.tgl_lahir, CURDATE()) div 12) * 12) MONTH), CURDATE()) as hari "
                + "from pasien inner join kelurahan on pasien.kd_kel=kelurahan.kd_kel "
                + "inner join kecamatan on pasien.kd_kec=kecamatan.kd_kec "
                + "inner join kabupaten on pasien.kd_kab=kabupaten.kd_kab "
                + "where " + kondisi + " limit 2";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, arg);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                Pasien p = new Pasien();
                p.noRM = rs.getString("no_rkm_medis");
                p.nama = rs.getString("nm_pasien");
                p.tglLahir = rs.getString("lahir");
                p.alamat = rs.getString("asal");
                p.namaKeluarga = rs.getString("namakeluarga");
                p.hubungan = rs.getString("keluarga");
                p.status = rs.getString("daftar");
                if (rs.getInt("tahun") > 0) {
                    p.umur = rs.getInt("tahun");
                    p.sttsUmur = "Th";
                } else if (rs.getInt("bulan") > 0) {
                    p.umur = rs.getInt("bulan");
                    p.sttsUmur = "Bl";
                } else {
                    p.umur = rs.getInt("hari");
                    p.sttsUmur = "Hr";
                }
                hasil.add(p);
                }
            }
        } catch (Exception e) {
            System.out.println("PasienLama.baca : " + e);
        }
        return hasil;
    }

    private static final String HARI_INI
            = "ELT(DAYOFWEEK(CURDATE()),'AKHAD','SENIN','SELASA','RABU','KAMIS','JUMAT','SABTU')";
    private static final String JADWAL_AKTIF
            = "jadwal.hari_kerja=" + HARI_INI + " and poliklinik.status='1' "
            + "and jadwal.status not in ('CUTI','TIDAK HADIR','DIBATALKAN / DIGANTI DOKTER LAIN') "
            + "and (jadwal.jam_selesai is null or jadwal.jam_selesai>=current_time())";

    /** Poliklinik yang punya jadwal dokter hari ini. */
    public static List<Pilihan> daftarPoli() {
        List<Pilihan> hasil = new ArrayList<>();
        String sql = "select distinct poliklinik.kd_poli,poliklinik.nm_poli from jadwal "
                + "inner join poliklinik on jadwal.kd_poli=poliklinik.kd_poli where " + JADWAL_AKTIF
                + " order by poliklinik.nm_poli";
        try (PreparedStatement ps = db().prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pilihan(rs.getString(1), rs.getString(2), ""));
            }
        } catch (Exception e) {
            System.out.println("PasienLama.daftarPoli : " + e);
        }
        return hasil;
    }

    /** Dokter yang praktek hari ini di poli tertentu, lengkap dengan jamnya. */
    public static List<Pilihan> daftarDokter(String kdPoli) {
        List<Pilihan> hasil = new ArrayList<>();
        String sql = "select dokter.kd_dokter,dokter.nm_dokter,"
                + "concat(left(jadwal.jam_mulai,5),' - ',ifnull(left(jadwal.jam_selesai,5),'selesai')) as jam "
                + "from jadwal inner join dokter on jadwal.kd_dokter=dokter.kd_dokter "
                + "inner join poliklinik on jadwal.kd_poli=poliklinik.kd_poli "
                + "where jadwal.kd_poli=? and dokter.status='1' and " + JADWAL_AKTIF
                + " order by jadwal.jam_mulai,dokter.nm_dokter";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, kdPoli);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pilihan(rs.getString(1), rs.getString(2), rs.getString(3)));
                }
            }
        } catch (Exception e) {
            System.out.println("PasienLama.daftarDokter : " + e);
        }
        return hasil;
    }

    /** Syarat penanggung yang boleh dipilih di kiosk: aktif, bukan BPJS, bukan baris kosong ("-"). */
    private static final String SYARAT_PENJAB = "penjab.status='1' and penjab.kd_pj<>'-' and penjab.png_jawab<>'-' "
            + "and penjab.kd_pj<>'BPJ' and penjab.png_jawab not like '%bpjs%' and ifnull(penjab.nama_perusahaan,'') not like '%bpjs%'";

    /**
     * Cara bayar yang boleh dipilih pasien: Umum dahulu, lalu asuransi, perusahaan, dan lainnya.
     * Yang mengandung kata BPJS tidak ditampilkan. Kode di pengaturan PJSEMBUNYI (dipisah koma) disembunyikan.
     */
    public static List<Pilihan> daftarPenjab() {
        List<Pilihan> hasil = new ArrayList<>();
        String umum = kodeUmum();
        String sembunyi = "," + Pengaturan.get("PJSEMBUNYI", "").replace(" ", "") + ",";
        String sql = "select penjab.kd_pj,penjab.png_jawab,ifnull(penjab.nama_perusahaan,'') from penjab where " + SYARAT_PENJAB
                + " order by (penjab.kd_pj=?) desc,penjab.png_jawab";
        try (PreparedStatement ps = db().prepareStatement(sql)) {
            ps.setString(1, umum == null ? "" : umum);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kd = rs.getString(1), nama = rs.getString(2);
                    if (sembunyi.contains("," + kd + ",")) {
                        continue;
                    }
                    // nama "UMUM" ganda: hanya kode Umum resmi yang ditampilkan
                    if (nama.trim().equalsIgnoreCase("umum") && !kd.equals(umum)) {
                        continue;
                    }
                    // nama perusahaan tidak ditampilkan: isinya sering "-" atau data tidak rapi
                    hasil.add(new Pilihan(kd, nama.trim(), ""));
                }
            }
        } catch (Exception e) {
            System.out.println("PasienLama.daftarPenjab : " + e);
        }
        return hasil;
    }

    /** true bila kode adalah cara bayar Umum. */
    public static boolean umum(String kdPj) {
        String umum = kodeUmum();
        return umum != null && umum.equals(kdPj);
    }

    /** Hasil pendaftaran: noRawat terisi bila berhasil, selain itu pesan untuk pasien. */
    public static class Hasil {
        public String noRawat, noReg, pesan;
    }

    public static Hasil daftar(Pasien p, String kdPoli, String kdDokter, String kdPj) {
        Hasil h = new Hasil();
        try {
            if (cari(db(), "select count(reg_periksa.no_rawat) from reg_periksa where reg_periksa.no_rkm_medis=? "
                    + "and reg_periksa.kd_poli=? and reg_periksa.kd_dokter=? and reg_periksa.tgl_registrasi=current_date() "
                    + "and reg_periksa.stts<>'Batal'", p.noRM, kdPoli, kdDokter) > 0) {
                h.pesan = "Anda sudah terdaftar hari ini pada dokter dan poli yang sama.";
                return h;
            }
            int kuota = kuotaDokter(kdDokter, kdPoli);
            if (kuota > 0 && cari(db(), "select count(reg_periksa.no_rawat) from reg_periksa where reg_periksa.kd_dokter=? "
                    + "and reg_periksa.tgl_registrasi=current_date() and reg_periksa.stts<>'Batal'", kdDokter) >= kuota) {
                h.pesan = "Mohon maaf, kuota dokter hari ini sudah penuh.";
                return h;
            }
            // pastikan penanggung yang dipilih memang boleh (bukan BPJS), walau layar sudah menyaring
            if (kdPj == null || cari(db(), "select count(penjab.kd_pj) from penjab where penjab.kd_pj=? and " + SYARAT_PENJAB, kdPj) == 0) {
                h.pesan = "Cara bayar tidak dapat dipakai di anjungan. Silakan menuju loket pendaftaran.";
                return h;
            }
            double biaya = biaya(kdPoli, p.status);
            String statusPoli = cari(db(), "select count(reg_periksa.no_rkm_medis) from reg_periksa where "
                    + "reg_periksa.no_rkm_medis=? and reg_periksa.kd_poli=?", p.noRM, kdPoli) > 0 ? "Lama" : "Baru";

            for (int percobaan = 0; percobaan < 3; percobaan++) {
                String noReg = nomorReg(kdDokter, kdPoli);
                String noRawat = nomorRawat();
                try (PreparedStatement ps = db().prepareStatement(
                        "insert into reg_periksa values(?,?,current_date(),current_time(),?,?,?,?,?,?,?,'Belum',?,'Ralan',?,?,?,'Belum Bayar',?)")) {
                    ps.setString(1, noReg);
                    ps.setString(2, noRawat);
                    ps.setString(3, kdDokter);
                    ps.setString(4, p.noRM);
                    ps.setString(5, kdPoli);
                    ps.setString(6, nz(p.namaKeluarga));
                    ps.setString(7, p.alamat);
                    ps.setString(8, nz(p.hubungan));
                    ps.setDouble(9, biaya);
                    ps.setString(10, p.status);
                    ps.setString(11, kdPj);
                    ps.setInt(12, p.umur);
                    ps.setString(13, p.sttsUmur);
                    ps.setString(14, statusPoli);
                    ps.executeUpdate();
                    h.noRawat = noRawat;
                    h.noReg = noReg;
                    return h;
                } catch (Exception e) {
                    System.out.println("PasienLama.daftar (percobaan " + (percobaan + 1) + ") : " + e);
                }
            }
            h.pesan = "Pendaftaran gagal. Silakan menuju loket pendaftaran.";
        } catch (Exception e) {
            System.out.println("PasienLama.daftar : " + e);
            h.pesan = "Terjadi gangguan. Silakan menuju loket pendaftaran.";
        }
        return h;
    }

    /** Cetak bukti register ke printer registrasi sesuai pengaturan. */
    public static boolean cetak(String noRawat) {
        if (!Pengaturan.aktif("CETAKREGISTRASI", true)) {
            return true;
        }
        String qry = "select reg_periksa.no_reg,reg_periksa.no_rawat,reg_periksa.tgl_registrasi,reg_periksa.jam_reg,pasien.no_tlp,"
                + "reg_periksa.kd_dokter,dokter.nm_dokter,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.jk,pasien.umur as umur,poliklinik.nm_poli,"
                + "reg_periksa.p_jawab,reg_periksa.almt_pj,reg_periksa.hubunganpj,reg_periksa.biaya_reg,reg_periksa.stts_daftar,penjab.png_jawab "
                + "from reg_periksa inner join dokter inner join pasien inner join poliklinik inner join penjab "
                + "on reg_periksa.kd_dokter=dokter.kd_dokter and reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                + "and reg_periksa.kd_pj=penjab.kd_pj and reg_periksa.kd_poli=poliklinik.kd_poli "
                + "where reg_periksa.no_rawat='" + noRawat.replace("'", "") + "'";
        return Pencetak.cetak("rptBuktiRegister.jasper", qry, Pencetak.paramRS(), Pengaturan.get("PRINTERREG", ""));
    }

    // ---- penomoran, mengikuti DlgReg.isNumber() ----

    static String nomorReg(String kdDokter, String kdPoli) {
        boolean booking = koneksiDB.BASENOREG().equals("booking");
        String urut = koneksiDB.URUTNOREG();
        String kondReg, kondBooking;
        switch (urut) {
            case "poli":
                kondReg = "kd_poli='" + kdPoli + "'";
                break;
            case "dokter + poli":
                kondReg = "kd_dokter='" + kdDokter + "' and kd_poli='" + kdPoli + "'";
                break;
            default: // "dokter" dan bawaan
                kondReg = "kd_dokter='" + kdDokter + "'";
                break;
        }
        kondBooking = kondReg;
        int maks = cari(db(), "select ifnull(MAX(CONVERT(no_reg,signed)),0) from reg_periksa where " + kondReg
                + " and tgl_registrasi=current_date()");
        if (booking) {
            maks = Math.max(maks, cari(db(), "select ifnull(MAX(CONVERT(no_reg,signed)),0) from booking_registrasi where "
                    + kondBooking + " and tanggal_periksa=current_date()"));
        }
        return String.format("%03d", maks + 1);
    }

    static String nomorRawat() {
        int maks = cari(db(), "select ifnull(MAX(CONVERT(RIGHT(no_rawat,6),signed)),0) from reg_periksa where tgl_registrasi=current_date()");
        String awal = "";
        try (PreparedStatement ps = db().prepareStatement("select date_format(current_date(),'%Y/%m/%d')");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                awal = rs.getString(1);
            }
        } catch (Exception e) {
            System.out.println("PasienLama.nomorRawat : " + e);
        }
        return awal + "/" + String.format("%06d", maks + 1);
    }

    // ---- bantu ----

    private static double biaya(String kdPoli, String statusDaftar) {
        String kolom = statusDaftar.equals("Lama") ? "registrasilama" : "registrasi";
        try (PreparedStatement ps = db().prepareStatement("select poliklinik." + kolom + " from poliklinik where kd_poli=?")) {
            ps.setString(1, kdPoli);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (Exception e) {
            System.out.println("PasienLama.biaya : " + e);
        }
        return 0;
    }

    private static int kuotaDokter(String kdDokter, String kdPoli) {
        try (PreparedStatement ps = db().prepareStatement(
                "select ifnull(max(jadwal.kuota),0) from jadwal where jadwal.kd_dokter=? and jadwal.kd_poli=? and jadwal.hari_kerja=" + HARI_INI)) {
            ps.setString(1, kdDokter);
            ps.setString(2, kdPoli);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (Exception e) {
            System.out.println("PasienLama.kuotaDokter : " + e);
            return 0;
        }
    }

    /** Kode cara bayar umum: pengaturan KDPJUMUM, atau penjab bernama "Umum". */
    private static String kodeUmum() {
        String dariSetting = Pengaturan.get("KDPJUMUM", "");
        if (!dariSetting.isEmpty()) {
            return dariSetting;
        }
        try (PreparedStatement ps = db().prepareStatement("select kd_pj from penjab where png_jawab like '%Umum%' and status='1' limit 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        } catch (Exception e) {
            System.out.println("PasienLama.kodeUmum : " + e);
            return null;
        }
    }

    private static int cari(Connection c, String sql, String... arg) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < arg.length; i++) {
                ps.setString(i + 1, arg[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (Exception e) {
            System.out.println("PasienLama.cari : " + e);
            return 0;
        }
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
