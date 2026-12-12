package bridging.klaim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [juli] Mengisi {@link KlaimData} dari data SIMRS — port logika muat form lama
 * {@code INACBGDataIDRG.setDiagnosa()} beserta helper-nya (loadTarifData, setCaraMasuk, setStatusPulang,
 * fillTekananDarah, checkRawatICU/checkVentilator, checkAndEnableApgar/loadApgarData,
 * checkAndEnableKehamilan/loadDataKehamilanFromKebidanan, checkDataTB).
 *
 * <p>Hanya SELECT, semua berparameter. Tidak menampilkan dialog: peringatan dikumpulkan di
 * {@link Hasil#peringatan}, alasan deteksi tiap bagian di {@link Hasil#deteksi}.</p>
 *
 * Perbedaan disengaja dengan form lama:
 * <ul>
 *   <li>klsrawat SEP tak dikenal → kelas 3 + peringatan (form lama: AssertionError, form gagal dibuka).</li>
 *   <li>DPJP ranap tanpa koma di akhir; bila dpjp_ranap kosong memakai dokter registrasi.</li>
 *   <li>onset_kontraksi kosong (form lama mengirim "-", bukan nilai manual); wajib dipilih coder.</li>
 *   <li>ICU tanpa ventilator: waktu intubasi/ekstubasi diisi tanggal masuk (form lama: tanggal hari ini).</li>
 *   <li>Nomor SITB: per SEP (bila tabel baru ada) → per RM → id_tb_03 label TB aktif.</li>
 *   <li>Naik kelas & eksekutif terdeteksi dari SEP (klsnaik/pembiayaan/eksekutif); form lama selalu manual.</li>
 * </ul>
 */
public class KlaimMuat {

    /** Kode poli IGD RS (form lama: IGDK / U0042) untuk cara masuk "emd". */
    public static final String[] POLI_IGD = {"IGDK", "U0042"};

    public static class Hasil {
        public final KlaimData data = new KlaimData();
        /** bagian → terdeteksi otomatis? */
        public final Map<String, Boolean> terdeteksi = new LinkedHashMap<String, Boolean>();
        /** bagian → alasan deteksi (untuk label "otomatis: ..."). */
        public final Map<String, String> deteksi = new LinkedHashMap<String, String>();
        public final List<String> peringatan = new ArrayList<String>();
        public boolean ditemukan = false;

        void tandai(String bagian, boolean ada, String alasan) {
            terdeteksi.put(bagian, ada);
            deteksi.put(bagian, alasan);
        }

        public boolean terdeteksi(String bagian) {
            Boolean b = terdeteksi.get(bagian);
            return b != null && b;
        }
    }

    private final Connection c;

    public KlaimMuat(Connection koneksi) {
        this.c = koneksi;
    }

    /**
     * Muat klaim untuk satu kunjungan.
     * @param kodeUser akses.getkode() — untuk NIK coder
     * @param adminUtama akses Admin Utama (memakai coder pertama, sama dengan form lama)
     */
    public Hasil muat(String noRawat, String noRM, String namaPasien, String kodeUser, boolean adminUtama) {
        Hasil h = new Hasil();
        KlaimData d = h.data;
        d.noRawat = t(noRawat);
        d.noRM = t(noRM);
        d.namaPasien = t(namaPasien);
        d.kodeTarif = kodeTarif();

        KlaimRepo repo = new KlaimRepo(c);
        d.coderNik = repo.coderNik(kodeUser, adminUtama);
        if (d.coderNik.isEmpty()) h.peringatan.add("Anda belum terdaftar sebagai coder klaim (NIK coder kosong); data tidak dapat dikirim.");

        String jnsPelayanan = "", klsRawat = "", kdPoliTujuan = "", eksekutif = "", klsNaik = "", pembiayaan = "";
        String asalRujukan = "", ppkRujukan = "", ppkPelayanan = "";
        try (PreparedStatement ps = c.prepareStatement(
                "select no_sep,no_kartu,jkel,tanggal_lahir,jnspelayanan,klsrawat,kdpolitujuan,eksekutif,klsnaik,pembiayaan,"
                + "asal_rujukan,kdppkrujukan,kdppkpelayanan from bridging_sep where no_rawat=?")) {
            ps.setString(1, d.noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                // form lama memakai baris terakhir bila ada lebih dari satu SEP
                while (rs.next()) {
                    h.ditemukan = true;
                    d.noSep = s(rs, "no_sep");
                    d.noKartu = s(rs, "no_kartu");
                    d.jenisKelamin = s(rs, "jkel");
                    d.tglLahir = s(rs, "tanggal_lahir");
                    jnsPelayanan = s(rs, "jnspelayanan");
                    klsRawat = s(rs, "klsrawat");
                    kdPoliTujuan = s(rs, "kdpolitujuan");
                    eksekutif = s(rs, "eksekutif");
                    klsNaik = s(rs, "klsnaik");
                    pembiayaan = s(rs, "pembiayaan");
                    asalRujukan = s(rs, "asal_rujukan");
                    ppkRujukan = s(rs, "kdppkrujukan");
                    ppkPelayanan = s(rs, "kdppkpelayanan");
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat SEP : " + e);
        }
        if (!h.ditemukan) {
            h.peringatan.add("Kunjungan ini tidak memiliki SEP.");
            return h;
        }
        if (d.tglLahir.length() > 10) d.tglLahir = d.tglLahir.substring(0, 10);
        d.kdPoliSep = kdPoliTujuan;

        // ---- jenis & kelas rawat ----
        d.jenisRawat = "1".equals(jnsPelayanan) ? "1" : "2";
        if ("2".equals(jnsPelayanan)) {
            d.kelasRawat = "3";
        } else if (klsRawat.equals("1") || klsRawat.equals("2") || klsRawat.equals("3")) {
            d.kelasRawat = klsRawat;
        } else {
            d.kelasRawat = "3";
            h.peringatan.add("Hak kelas SEP tidak dikenal ('" + klsRawat + "'); dipakai Kelas 3, periksa kembali.");
        }
        d.eksekutif = eksekutif.startsWith("1");
        h.tandai("eksekutif", d.eksekutif && "2".equals(d.jenisRawat), d.eksekutif ? "SEP eksekutif" : "SEP bukan eksekutif");

        // ---- HD ----
        d.hemodialisa = "HDL".equals(kdPoliTujuan);
        d.dializerSingleUse = "0";
        h.tandai("hd", d.hemodialisa, d.hemodialisa ? "poli SEP HDL" : "poli SEP bukan HDL");

        // ---- tarif ----
        if (!muatTarifTersimpan(d)) muatTarifBilling(d);
        d.kantongDarah = isi("select jumlah from billing where nm_perawatan like '%(DRH)%' and no_rawat=?", d.noRawat);
        boolean adaDarah = angka(d.kantongDarah) > 0 || angka(d.tarif.get("pelayanan_darah")) > 0;
        h.tandai("darah", adaDarah, adaDarah ? "ada pelayanan darah (DRH) di billing" : "tidak ada pelayanan darah");

        // ---- bayi gabung ----
        d.noRawatBayi = isi("select no_rawat2 from ranap_gabung where no_rawat=?", d.noRawat);
        d.beratLahir = isi("select pasien_bayi.berat_badan from pasien_bayi inner join reg_periksa on reg_periksa.no_rkm_medis=pasien_bayi.no_rkm_medis where reg_periksa.no_rawat=?", d.noRawatBayi);

        // ---- registrasi, waktu, DPJP ----
        String tglReg = "", jamReg = "", dokterReg = "", kdPoli = "";
        try (PreparedStatement ps = c.prepareStatement(
                "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.status_lanjut,reg_periksa.kd_poli,dokter.nm_dokter "
                + "from reg_periksa inner join dokter on reg_periksa.kd_dokter=dokter.kd_dokter where reg_periksa.no_rawat=?")) {
            ps.setString(1, d.noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tglReg = s(rs, "tgl_registrasi");
                    jamReg = s(rs, "jam_reg");
                    d.statusLanjut = s(rs, "status_lanjut");
                    kdPoli = s(rs, "kd_poli");
                    dokterReg = s(rs, "nm_dokter");
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat reg : " + e);
        }
        String jamMenitReg = jamReg.length() >= 5 ? jamReg.substring(0, 5) : "00:00";
        d.tglMasuk = tglReg + " " + jamMenitReg + ":00";

        if ("Ralan".equals(d.statusLanjut)) {
            d.tglPulang = d.tglMasuk;
            d.namaDokter = dokterReg + isi("select concat(', ',dokter.nm_dokter) from konsultasi_medik inner join dokter "
                    + "on konsultasi_medik.kd_dokter_dikonsuli=dokter.kd_dokter where konsultasi_medik.no_rawat=?", d.noRawat);
        } else {
            if ("2".equals(jnsPelayanan)) {
                h.peringatan.add("SEP tercatat RAWAT JALAN, namun registrasi menunjukkan RAWAT INAP. Periksa kembali data SEP.");
            }
            String keluar = isi("select distinct(concat(tgl_keluar,' ',jam_keluar)) from kamar_inap where no_rawat=? "
                    + "and tgl_keluar<>'0000-00-00' order by tgl_masuk desc limit 1", d.noRawat);
            if (keluar.length() >= 16) {
                d.tglPulang = keluar.substring(0, 16) + ":00";
            } else {
                d.tglPulang = d.tglMasuk;
                h.peringatan.add("Pasien belum dipulangkan; tanggal pulang sementara = tanggal masuk.");
            }
            StringBuilder dpjp = new StringBuilder();
            try (PreparedStatement ps = c.prepareStatement(
                    "select dokter.nm_dokter from dpjp_ranap inner join dokter on dpjp_ranap.kd_dokter=dokter.kd_dokter where dpjp_ranap.no_rawat=?")) {
                ps.setString(1, d.noRawat);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (dpjp.length() > 0) dpjp.append(", ");
                        dpjp.append(t(rs.getString(1)));
                    }
                }
            } catch (SQLException e) {
                System.out.println("Notif KlaimMuat dpjp : " + e);
            }
            d.namaDokter = dpjp.length() > 0 ? dpjp.toString() : dokterReg;
        }

        // ---- cara masuk (setCaraMasuk) ----
        d.caraMasuk = caraMasuk(asalRujukan, ppkRujukan, ppkPelayanan, kdPoli);

        // ---- status pulang (setStatusPulang) ----
        String stts = "";
        if ("Ranap".equals(d.statusLanjut)) {
            stts = isi("select stts_pulang from kamar_inap where no_rawat=? order by tgl_keluar desc,jam_keluar desc limit 1", d.noRawat);
        } else if ("Ralan".equals(d.statusLanjut)) {
            stts = isi("select stts from reg_periksa where no_rawat=?", d.noRawat);
        }
        d.statusPulang = statusPulang(stts);

        // ---- apgar (checkAndEnableApgar) — tanggal masuk = tanggal lahir ----
        boolean bayiBaru = tglReg.length() >= 10 && d.tglLahir.length() >= 10 && tglReg.substring(0, 10).equals(d.tglLahir.substring(0, 10));
        h.tandai("apgar", bayiBaru, bayiBaru ? "tanggal masuk = tanggal lahir" : "bukan bayi baru lahir");
        if (bayiBaru) {
            d.caraMasuk = "born";
            d.apgar = true;
            if (!muatApgar(d)) h.peringatan.add("Data APGAR pasien bayi tidak ditemukan; isi manual.");
        }

        // ---- tensi (fillTekananDarah) ----
        String tensi = "1".equals(d.jenisRawat)
                ? isi("select tekanan_darah from data_triase_igd where no_rawat=? limit 1", d.noRawat)
                : isi("select tensi from pemeriksaan_ralan where no_rawat=? order by tgl_perawatan asc,jam_rawat asc limit 1", d.noRawat);
        String[] sd = tensi(tensi);
        d.sistole = sd[0];
        d.diastole = sd[1];

        if (!"Ralan".equals(d.statusLanjut)) {
            // ---- persalinan ----
            boolean salin = hitung("select count(*) from catatan_persalinan where no_rawat=?", d.noRawat) > 0;
            h.tandai("persalinan", salin, salin ? "ada catatan persalinan" : "tidak ada catatan persalinan");
            if (salin) {
                d.persalinan = true;
                muatKehamilan(d);
                muatKelahiran(d);
            }
            // ---- ICU & ventilator ----
            muatICU(d, h);
        } else {
            h.tandai("persalinan", false, "rawat jalan");
            h.tandai("icu", false, "rawat jalan");
        }

        // ---- naik kelas dari SEP ----
        String kelasNaik = kelasNaik(klsNaik);
        boolean naik = "1".equals(d.jenisRawat) && !kelasNaik.isEmpty();
        h.tandai("naik_kelas", naik, naik ? "SEP naik kelas (" + kelasNaik + ")" : "SEP tidak naik kelas");
        if (naik) {
            d.naikKelasKelas = kelasNaik;
            d.naikKelasPembayar = pembayar(pembiayaan);
            d.naikKelasLos = String.valueOf(Math.max(1, lamaHari(d.tglMasuk, d.tglPulang)));
            d.persenVip = "0";
        }

        // ---- TB (checkDataTB) ----
        muatTB(d, h);

        // ---- bagian yang dideteksi setelah grouping / jaminan ----
        h.tandai("alteplase", false, "dideteksi setelah grouping (CBG G-4-14)");
        h.tandai("bayi", false, "aktif bila jaminan 73 dipilih");
        h.tandai("identitas_khusus", false, "aktif bila jaminan 71-75 dipilih");
        h.tandai("adl", "1".equals(d.jenisRawat), "1".equals(d.jenisRawat) ? "rawat inap" : "rawat jalan");

        // ---- terapkan deteksi ke data (semua saklar OTOMATIS saat baru dimuat; form menerapkan saklar tersimpan) ----
        d.icu = h.terdeteksi("icu");
        d.naikKelas = h.terdeteksi("naik_kelas");
        return h;
    }

    // ------------------------------------------------------------------ bagian

    private boolean muatTarifTersimpan(KlaimData d) {
        try (PreparedStatement ps = c.prepareStatement("select * from tarif_data where no_rawat=?")) {
            ps.setString(1, d.noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double total = 0;
                    for (String k : KlaimData.KUNCI_TARIF) {
                        String val = nol(rs.getString(k));
                        d.tarif.put(k, val);
                        total += angka(val);
                    }
                    return total > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat tarif_data : " + e);
        }
        return false;
    }

    /** Pemetaan billing → 18 komponen tarif: hormati tag eksplisit (PNB/KSL/...) lalu analisa status + kata kunci E-Klaim. */
    private void muatTarifBilling(KlaimData d) {
        d.tarif.putAll(analisaTarifBilling(c, d.noRawat));
    }

    /**
     * Analisa baris tabel {@code billing} untuk satu {@code no_rawat} menjadi 18 komponen tarif E-Klaim.
     * Tag eksplisit ({@code (PNB)}, {@code (KSL)}, dst.) diprioritaskan; item tanpa tag diklasifikasikan
     * berdasarkan {@code status} dan kata kunci {@code nm_perawatan} sesuai definisi manual E-Klaim.
     */
    public static java.util.Map<String, String> analisaTarifBilling(Connection conn, String noRawat) {
        java.util.Map<String, Double> sum = new java.util.LinkedHashMap<String, Double>();
        for (String k : KlaimData.KUNCI_TARIF) sum.put(k, 0.0);
        if (conn == null || noRawat == null || noRawat.trim().isEmpty()) return formatTarif(sum);
        // koreksi petugas yang diingat (KlaimBelajarBilling) mengalahkan aturan bawaan, sama dengan dialog Analisa
        java.util.Map<String, KlaimBelajarBilling.Ingatan> ingatan = KlaimBelajarBilling.baca(conn);

        try (PreparedStatement ps = conn.prepareStatement(
                "select nm_perawatan, status, totalbiaya from billing where no_rawat=?")) {
            ps.setString(1, noRawat.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nama = rs.getString(1) == null ? "" : rs.getString(1).trim();
                    String status = rs.getString(2) == null ? "" : rs.getString(2).trim();
                    double biaya = rs.getDouble(3);
                    if (biaya == 0 || nama.isEmpty()) continue;
                    KlaimBelajarBilling.Ingatan ig = ingatan.get(KlaimBelajarBilling.kunci(nama, status));
                    String kunci = ig != null && ig.jumlah > 0 ? ig.komponen : klasifikasiItemBilling(nama, status);
                    if (kunci != null && sum.containsKey(kunci)) {
                        sum.put(kunci, sum.get(kunci) + biaya);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat analisaTarifBilling : " + e);
        }
        return formatTarif(sum);
    }

    private static java.util.Map<String, String> formatTarif(java.util.Map<String, Double> sum) {
        java.util.Map<String, String> hasil = new java.util.LinkedHashMap<String, String>();
        for (java.util.Map.Entry<String, Double> e : sum.entrySet()) {
            long nilai = Math.max(0L, Math.round(e.getValue()));
            hasil.put(e.getKey(), String.valueOf(nilai));
        }
        return hasil;
    }

    static String klasifikasiItemBilling(String namaAsli, String statusAsli) {
        String n = namaAsli.toLowerCase(java.util.Locale.ROOT);
        String st = statusAsli.toLowerCase(java.util.Locale.ROOT);

        // Abaikan baris judul/separator/potongan/selisih/subtotal (Ttl...) yang bukan komponen tarif RS
        if ("potongan".equals(st) || st.startsWith("tagihan") || "-".equals(st) || st.startsWith("ttl")) return null;
        if ("tambahan".equals(st) && n.contains("selisih")) return null;

        // 1. Tag eksplisit bawaan Khanza (prioritas tertinggi agar kompatibel dengan setup RS yang sudah bertag)
        if (n.contains("(pnb)")) return "prosedur_non_bedah";
        if (n.contains("(ksl)")) return "konsultasi";
        if (n.contains("(tdp)") || n.contains("(psb)")) return "keperawatan";
        if (n.contains("(png)")) return "penunjang";
        if (n.contains("(drh)")) return "pelayanan_darah";
        if (n.contains("(bmhp)")) return "bmhp";
        if (n.contains("(alm)")) return "sewa_alat";
        if (n.contains("(hrp)")) return "kamar";
        if (n.contains("(alkes)")) return "alkes";
        if (n.contains("(kronis)") || ("obat".equals(st) && n.contains("kronis"))) return "obat_kronis";
        if (n.contains("(kemo)") || ("obat".equals(st) && n.contains("kemo"))) return "obat_kemoterapi";

        // 2. Status pasti dari billing Khanza
        if ("operasi".equals(st)) return "prosedur_bedah";
        if ("radiologi".equals(st)) return "radiologi";
        if ("laborat".equals(st)) return "laboratorium";
        if ("obat".equals(st) || "retur obat".equals(st) || "resep pulang".equals(st)) {
            // nama barang di billing berakhiran "(nama jenis)", mis. "(ALKES HABIS PAKAI)" / "(ALKES NON HABIS PAKAI)"
            if (mengandung(n, "non habis pakai", "lensa", "stent", "implan")) return "alkes";
            if (mengandung(n, "habis pakai", "(bhp", "(bmhp")) return "bmhp";
            if (n.contains("(alkes") || n.contains("(alat kesehatan")) return "alkes";
            return "obat";
        }
        if ("kamar".equals(st) || "harian".equals(st) || "service".equals(st) || "registrasi".equals(st)
                || "administrasi".equals(st)) {
            if ("kamar".equals(st) && mengandung(n, "icu", "iccu", "nicu", "picu", "hcu", "intensif")) {
                return "rawat_intensif";
            }
            return "kamar";
        }

        // 3. Analisa tindakan dokter/paramedis & tambahan berdasarkan definisi 18 komponen E-Klaim
        if (st.contains("dokter") || st.contains("paramedis") || "tambahan".equals(st)) {
            if (mengandung(n, "fisioterapi", "rehab", "okupasi", "wicara", "terapi latihan", "diatermi")) {
                return "rehabilitasi";
            }
            if (mengandung(n, "gizi", "nutrisionis", "dietisien", "psikolog", "apoteker", "farmasi klinis")) {
                return "tenaga_ahli";
            }
            if (mengandung(n, "transfusi", "kantong darah", "pelayanan darah", "prc", "crossmatch")) {
                return "pelayanan_darah";
            }
            if (mengandung(n, "ekg", "ecg", "echo", "holter", "ctg", "kardiotokogra", "spirometri",
                    "eeg", "emg", "audiometri", "treadmill", "endoskopi", "bronkoskopi", "kolonoskopi")) {
                return "penunjang";
            }
            if (mengandung(n, "sewa", "ventilator", "nebulizer", "syringe pump", "infuse pump",
                    "inkubator", "cpap", "fototerapi", "phototherapy")) {
                return "sewa_alat";
            }
            if (mengandung(n, "oksigen")) return "bmhp";   // definisi BMHP E-Klaim: pemakaian oksigen
            // prosedur yang jelas non-bedah apa pun pelaksananya
            if (mengandung(n, "kateterisasi jantung", "hemodialisa", "cuci darah", "intubasi", "resusitasi",
                    "rjp", "cpr", "kardioversi", "defibrilasi", "partus", "persalinan", "biopsi", "punksi", "pungsi",
                    "sirkumsisi", "khitan", "odontektomi", "ekstraksi", "cabut gigi", "wsd", "kuret",
                    "bilas lambung", "lavage", "kumbah lambung")) {
                return "prosedur_non_bedah";
            }
            // definisi keperawatan E-Klaim: buka jahitan, perawatan luka, dll.; juga tindakan "oleh perawat/bidan"
            if (mengandung(n, "rawat luka", "perawatan luka", "ganti balut", "ganti verban", "buka jahit",
                    "angkat jahit", "aff hecting", "aff heacting", "aff jahit", "aff infus", "pasang infus",
                    "oleh perawat", "oleh bidan", "askep", "asuhan keperawatan", "observasi")) {
                return "keperawatan";
            }
            if (mengandung(n, "konsul", "visite", "visit ", "pemeriksaan", "periksa", "pemfis", "jasa dokter",
                    "kunjungan")) {
                return "konsultasi";
            }
            if ("tambahan".equals(st)) return "penunjang";
            if (mengandung(n, "debridem", "hecting", "heacting", "jahit", "insisi", "eksisi", "ekstirpasi",
                    "nekrotomi", "pasang ngt", "pasang kateter", "insersi", "irigasi", "tambal", "scaling")) {
                return "prosedur_non_bedah";
            }
            // jasa dokter lain (mis. "DOKTER SPESIALIS PENYAKIT DALAM", "DOKTER UMUM") = konsultasi: pola koder RS
            // (tarif_data produksi 2026: konsultasi rajal Rp124 jt & ranap Rp739 jt vs prosedur non bedah Rp3 jt & Rp31 jt)
            if (st.contains("dokter")) return "konsultasi"; // [juli] dulu prosedur_non_bedah
            return "keperawatan";
        }
        return null;
    }

    private static boolean mengandung(String teks, String... kata) {
        for (String k : kata) {
            if (teks.contains(k)) return true;
        }
        return false;
    }

    private boolean muatApgar(KlaimData d) {
        try (PreparedStatement ps = c.prepareStatement(
                "select berat_badan,f1,u1,t1,r1,w1,f5,u5,t5,r5,w5 from pasien_bayi where trim(no_rkm_medis)=?")) {
            ps.setString(1, d.noRM);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    d.beratLahir = rs.getString("berat_badan") != null ? rs.getString("berat_badan") : "0";
                    // urutan KlaimData: appearance(w), pulse(f), grimace(r), activity(t), respiration(u)
                    String[] m1 = {"w1", "f1", "r1", "t1", "u1"}, m5 = {"w5", "f5", "r5", "t5", "u5"};
                    for (int i = 0; i < 5; i++) {
                        d.apgarMenit1[i] = bulat(rs.getString(m1[i]));
                        d.apgarMenit5[i] = bulat(rs.getString(m5[i]));
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat apgar : " + e);
        }
        return false;
    }

    private void muatKehamilan(KlaimData d) {
        try (PreparedStatement ps = c.prepareStatement(
                "select riwayat_hamil_usiahamil,riwayat_persalinan_g,riwayat_persalinan_p,riwayat_persalinan_a "
                + "from penilaian_awal_keperawatan_kebidanan_ranap where no_rawat=?")) {
            ps.setString(1, d.noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    d.usiaKehamilan = s(rs, "riwayat_hamil_usiahamil");
                    d.gravida = s(rs, "riwayat_persalinan_g");
                    d.partus = s(rs, "riwayat_persalinan_p");
                    d.abortus = s(rs, "riwayat_persalinan_a");
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat kehamilan : " + e);
        }
        d.onsetKontraksi = "";
    }

    /** Saran data kelahiran (persalinan.delivery) dari catatan persalinan + penilaian bayi baru lahir + SHK. */
    private void muatKelahiran(KlaimData d) {
        d.kelahiran.clear();
        try (PreparedStatement ps = c.prepareStatement(
                "select mulai,selesai,status_lahir from catatan_persalinan where no_rawat=? order by selesai")) {
            ps.setString(1, d.noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                int urut = 1;
                while (rs.next()) {
                    KlaimData.Kelahiran k = new KlaimData.Kelahiran();
                    k.urutan = urut++;
                    String waktu = s(rs, "selesai").isEmpty() ? s(rs, "mulai") : s(rs, "selesai");
                    k.waktu = waktu.length() >= 19 ? waktu.substring(0, 19) : waktu;
                    k.kondisi = "Mati".equals(s(rs, "status_lahir")) ? "stillbirth" : "livebirth";
                    d.kelahiran.add(k);
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat kelahiran : " + e);
        }
        if (d.kelahiran.isEmpty() || d.noRawatBayi.isEmpty()) return;
        KlaimData.Kelahiran k = d.kelahiran.get(0);
        try (PreparedStatement ps = c.prepareStatement(
                "select letak_bayi,macam_persalinan from penilaian_bayi_baru_lahir where no_rawat=? order by tanggal desc limit 1")) {
            ps.setString(1, d.noRawatBayi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String macam = s(rs, "macam_persalinan");
                    k.cara = macam.startsWith("Sectio") ? "sc" : "vaginal";
                    k.forcep = macam.equals("Porceps");
                    k.vakum = macam.equals("Vacum");
                    String letak = s(rs, "letak_bayi").toLowerCase();
                    k.letakJanin = letak.contains("sungsang") || letak.contains("bokong") ? "sungsang"
                            : letak.contains("lintang") ? "lintang" : "kepala";
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat bayi baru lahir : " + e);
        }
        if (hitung("select count(*) from surat_pernyataan_tidak_shk where no_rawat=?", d.noRawatBayi) > 0) {
            k.shkAmbil = "tidak"; // alasan dipilih coder (tidak-dapat / akses-sulit)
        }
    }

    private void muatICU(KlaimData d, Hasil h) {
        int hari = hitung("select ifnull(sum(kamar_inap.lama),0) from kamar_inap inner join kamar on kamar_inap.kd_kamar=kamar.kd_kamar "
                + "inner join bangsal on kamar.kd_bangsal=bangsal.kd_bangsal where kamar_inap.no_rawat=? and (bangsal.nm_bangsal like '%ICU%' "
                + "or bangsal.nm_bangsal like '%ICCU%' or bangsal.nm_bangsal like '%NICU%' or bangsal.nm_bangsal like '%PICU%' "
                + "or bangsal.kd_bangsal like '%ICU%')", d.noRawat);
        boolean icu = hari > 0;
        h.tandai("icu", icu, icu ? "rawat di bangsal ICU " + hari + " hari" : "tidak ada rawat ICU");
        d.icu = icu;
        d.icuLos = icu ? String.valueOf(hari) : "0";
        d.ventilator = false;
        d.ventilatorHour = "0";
        d.ventilatorMulai = d.tglMasuk;
        d.ventilatorSelesai = d.tglMasuk;
        if (!icu) return;
        try (PreparedStatement ps = c.prepareStatement(
                "select min(concat(tgl_perawatan,' ',jam_rawat)),max(concat(tgl_perawatan,' ',jam_rawat)) from catatan_observasi_ventilator where no_rawat=?")) {
            ps.setString(1, d.noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null && rs.getString(2) != null) {
                    d.ventilator = true;
                    d.ventilatorMulai = rs.getString(1).substring(0, 16) + ":00";
                    d.ventilatorSelesai = rs.getString(2).substring(0, 16) + ":00";
                    long menit = (KlaimJson.waktu(d.ventilatorSelesai) - KlaimJson.waktu(d.ventilatorMulai)) / 60000L;
                    d.ventilatorHour = String.valueOf((long) Math.ceil(menit / 60.0));
                }
            }
        } catch (Exception e) {
            System.out.println("Notif KlaimMuat ventilator : " + e);
        }
    }

    private void muatTB(KlaimData d, Hasil h) {
        String hasil = "", id03 = "";
        try (PreparedStatement ps = c.prepareStatement("select hasil_akhir,id_tb_03 from label_tb where no_rkm_medis=?")) {
            ps.setString(1, d.noRM);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    hasil = s(rs, "hasil_akhir");
                    id03 = s(rs, "id_tb_03");
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat label_tb : " + e);
        }
        d.hasilAkhirTB = hasil;
        boolean labelAktif = hasil.equals("Belum") || hasil.equals("Lost To Follow Up") || hasil.equals("Gagal") || hasil.equals("Pindah");
        boolean diagTB = hitung("select count(*) from idrg_diagnosa where no_sep=? and icd10 regexp '^A1[5-9]'", d.noSep) > 0
                || hitung("select count(*) from diagnosa_pasien where no_rawat=? and kd_penyakit regexp '^A1[5-9]'", d.noRawat) > 0;
        String alasan = diagTB ? "diagnosa A15-A19" : labelAktif ? "label TB: " + hasil : "tidak ada diagnosa/label TB";
        h.tandai("tb", diagTB || labelAktif, alasan);

        String sitb = "";
        KlaimRepo repo = new KlaimRepo(c);
        if (repo.adaTabel("inacbg_validasi_sitb")) {
            sitb = isi("select no_sitb from inacbg_validasi_sitb where no_sep=?", d.noSep);
        }
        if (sitb.isEmpty()) sitb = isi("select no_sitb from inacbg_validasi_tb where no_rkm_medis=?", d.noRM);
        if (sitb.isEmpty() && labelAktif) sitb = id03;
        d.noSitb = sitb;
    }

    // ------------------------------------------------------------------ pemetaan (dapat diuji tanpa DB)

    /** setCaraMasuk() lama. */
    public static String caraMasuk(String asalRujukan, String ppkRujukan, String ppkPelayanan, String kdPoli) {
        if ("1. Faskes 1".equals(asalRujukan)) return "gp";
        if ("2. Faskes 2(RS)".equals(asalRujukan)) {
            if (ppkRujukan == null || ppkPelayanan == null || ppkRujukan.isEmpty() && ppkPelayanan.isEmpty()) return "other";
            if (!ppkRujukan.equals(ppkPelayanan)) return "hosp-trans";
            for (String p : POLI_IGD) if (p.equals(kdPoli)) return "emd";
            return "outp";
        }
        return "other";
    }

    /** mapStatusToCombobox() lama → kode discharge_status. */
    public static String statusPulang(String status) {
        String s = status == null ? "" : status.toLowerCase().trim();
        if (s.isEmpty()) return "1";
        if (s.equals("rujuk") || s.equals("dirujuk")) return "2";
        if (s.equals("aps") || s.equals("atas permintaan sendiri") || s.equals("pulang paksa")) return "3";
        if (s.equals("+") || s.equals("meninggal")) return "4";
        if (s.equals("-") || s.equals("pindah kamar") || s.equals("status belum lengkap") || s.equals("isoman")
                || s.equals("lain-lain") || s.equals("belum") || s.equals("batal") || s.equals("berkas diterima")
                || s.equals("dirawat")) return "5";
        return "1";
    }

    /** parseTensiData() lama: "120/80" → {120, 80}; selain itu kosong. */
    public static String[] tensi(String v) {
        String[] kosong = {"", ""};
        if (v == null || !v.contains("/")) return kosong;
        String[] p = v.trim().split("/");
        if (p.length < 2) return kosong;
        try {
            Integer.parseInt(p[0].trim());
            Integer.parseInt(p[1].trim());
            return new String[]{p[0].trim(), p[1].trim()};
        } catch (NumberFormatException e) {
            return kosong;
        }
    }

    /** bridging_sep.klsnaik (kode BPJS) → upgrade_class_class. */
    public static String kelasNaik(String klsNaik) {
        String k = klsNaik == null ? "" : klsNaik.trim();
        if (k.equals("3")) return "kelas_1";
        if (k.equals("4")) return "kelas_2";
        if (k.equals("1") || k.equals("2") || k.equals("8")) return "vip";
        return "";
    }

    /** bridging_sep.pembiayaan → upgrade_class_payor. */
    public static String pembayar(String pembiayaan) {
        String p = pembiayaan == null ? "" : pembiayaan.trim();
        if (p.equals("2")) return "pemberi_kerja";
        if (p.equals("3")) return "asuransi_tambahan";
        return "peserta";
    }

    /** Hari rawat medis (form lama hitungLamaRawat): selisih tanggal + 1. */
    public static int lamaHari(String masuk, String pulang) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
            long a = f.parse(masuk.substring(0, 10)).getTime(), b = f.parse(pulang.substring(0, 10)).getTime();
            return (int) ((b - a) / 86400000L) + 1;
        } catch (Exception e) {
            return 0;
        }
    }

    // ------------------------------------------------------------------ bantu

    private String kodeTarif() {
        try {
            return t(fungsi.koneksiDB.KELASRSEKLAIM());
        } catch (Throwable e) {
            return "";
        }
    }

    private String isi(String sql, String... p) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setString(i + 1, p[i]);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1) == null ? "" : rs.getString(1);
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimMuat : " + e);
        }
        return "";
    }

    private String jumlah(String sql, String... p) {
        return nol(isi(sql, p));
    }

    private int hitung(String sql, String... p) {
        return (int) angka(isi(sql, p));
    }

    private static String s(ResultSet rs, String kol) throws SQLException {
        String v = rs.getString(kol);
        return v == null ? "" : v.trim();
    }

    private static String t(String v) {
        return v == null ? "" : v.trim();
    }

    private static String nol(String v) {
        return v == null || v.trim().isEmpty() ? "0" : v.trim();
    }

    static double angka(String v) {
        try {
            return Double.parseDouble(v == null ? "" : v.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static int bulat(String v) {
        try {
            return Integer.parseInt(v == null ? "" : v.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
