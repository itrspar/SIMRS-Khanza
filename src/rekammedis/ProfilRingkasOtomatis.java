package rekammedis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * [juli] Isi otomatis Profil Ringkas Rawat Jalan dari data kunjungan yang sudah ada (hanya SELECT).
 * Sumber per isian:
 *  - Alergi            : pemeriksaan_ralan.alergi terakhir pasien (bukan kosong/"-"), cadangan alergi form pengkajian medis mana pun
 *  - Diagnosis utama   : diagnosa_pasien prioritas terkecil (Ralan), cadangan diagnosis form pengkajian medis mana pun / SOAP "A"
 *  - Diagnosis sekunder: diagnosa_pasien prioritas berikutnya (cadangan: diagnosis2 form pengkajian yang sama)
 *  - Riwayat penyakit  : RPD/RPK/RPO per komponen (pengkajian medis, lalu keperawatan); cadangan diagnosa kunjungan lalu (tanpa kode Z, yang berulang dulu) (>=2 kali); kosong bila tak ada
 *  - Anamnesis         : SOAP "S" (pemeriksaan_ralan.keluhan), cadangan keluhan utama form pengkajian medis mana pun
 *  - Pemeriksaan fisik : TTV SOAP terakhir + SOAP "O"
 *  - Penunjang         : jenis lab (periksa_lab) + radiologi (periksa_radiologi) + hasil radiologi
 *  - Terapi            : obat diberikan (detail_pemberian_obat + aturan_pakai), cadangan resep dokter
 *  - Tindakan          : prosedur ICD-9 + tindakan dokter/perawat rawat jalan
 *  - Tindak lanjut     : Rawat Inap (kamar_inap/status Ranap) > Dirujuk (rujuk) > Kontrol Ulang (SKDP/surat kontrol) > Selesai
 *  - Keterangan        : rawat inap = ruang + tanggal; rujuk = tujuan + tanggal; kontrol = tanggal + poli
 * Panjang tiap isian dipotong sesuai kolom tabel profil_ringkas_rawat_jalan.
 */
public final class ProfilRingkasOtomatis {

    public String alergi = "", diagnosisUtama = "", diagnosisSekunder = "", riwayatPenyakit = "", anamnesis = "",
            pemeriksaanFisik = "", pemeriksaanPenunjang = "", terapi = "", tindakan = "", tindakLanjut = "Selesai", keterangan = "";

    private final Connection koneksi;
    private final String noRawat;

    private ProfilRingkasOtomatis(Connection koneksi, String noRawat) {
        this.koneksi = koneksi;
        this.noRawat = noRawat;
    }

    /** Kumpulkan data kunjungan. Galat per bagian diabaikan (bagian itu kosong) agar bagian lain tetap terisi. */
    public static ProfilRingkasOtomatis ambil(Connection koneksi, String noRawat) {
        ProfilRingkasOtomatis p = new ProfilRingkasOtomatis(koneksi, noRawat);
        p.isiAlergi();
        p.isiDiagnosis();
        p.isiRiwayat();
        p.isiAnamnesisFisik();
        p.isiPenunjang();
        p.isiTerapi();
        p.isiTindakan();
        p.isiTindakLanjut();
        p.alergi = potong(p.alergi, 255);
        p.diagnosisUtama = potong(p.diagnosisUtama, 255);
        p.diagnosisSekunder = potong(p.diagnosisSekunder, 255);
        p.riwayatPenyakit = potong(p.riwayatPenyakit, 500);
        p.anamnesis = potong(p.anamnesis, 500);
        p.pemeriksaanFisik = potong(p.pemeriksaanFisik, 500);
        p.pemeriksaanPenunjang = potong(p.pemeriksaanPenunjang, 500);
        p.terapi = potong(p.terapi, 500);
        p.tindakan = potong(p.tindakan, 255);
        p.keterangan = potong(p.keterangan, 255);
        return p;
    }

    // ------------------------------------------------------------------ bagian

    private void isiAlergi() {
        alergi = satu("select pemeriksaan_ralan.alergi from pemeriksaan_ralan inner join reg_periksa on pemeriksaan_ralan.no_rawat=reg_periksa.no_rawat "
                + "where reg_periksa.no_rkm_medis=(select no_rkm_medis from reg_periksa where no_rawat=?) and trim(pemeriksaan_ralan.alergi) not in ('','-') "
                + "order by pemeriksaan_ralan.tgl_perawatan desc,pemeriksaan_ralan.jam_rawat desc limit 1", noRawat);
        if (alergi.isEmpty()) {
            alergi = pengkajian("alergi")[0];
        }
    }

    private void isiDiagnosis() {
        List<String> d = daftar("select concat(diagnosa_pasien.kd_penyakit,' - ',penyakit.nm_penyakit) from diagnosa_pasien "
                + "inner join penyakit on diagnosa_pasien.kd_penyakit=penyakit.kd_penyakit "
                + "where diagnosa_pasien.no_rawat=? and diagnosa_pasien.status='Ralan' order by diagnosa_pasien.prioritas", noRawat);
        if (!d.isEmpty()) {
            diagnosisUtama = d.get(0);
            diagnosisSekunder = gabung(d.subList(1, d.size()), "; ");
            return;
        }
        // cadangan: diagnosis di form pengkajian medis mana pun (umum/spesialis/IGD/gigi); sekunder = diagnosis2 form yang sama
        String[] dx = pengkajian("diagnosis");
        diagnosisUtama = dx[0];
        if (!dx[1].isEmpty() && kolomPengkajian().getOrDefault(dx[1], new ArrayList<>()).contains("diagnosis2")) {
            diagnosisSekunder = satu("select diagnosis2 from " + dx[1] + " where no_rawat=? and trim(diagnosis2) not in ('','-') limit 1", noRawat);
        }
        if (diagnosisUtama.isEmpty()) {
            diagnosisUtama = satu("select penilaian from pemeriksaan_ralan where no_rawat=? and trim(penilaian)<>'' "
                    + "order by tgl_perawatan desc,jam_rawat desc limit 1", noRawat);
        }
    }

    /**
     * Urutan sumber pengkajian yang dibaca (form pertama yang punya isian RPS/RPD/RPK/RPO untuk kunjungan ini dipakai).
     * Tabel/kolom yang tidak ada di database dilewati (dicek sekali lewat information_schema).
     */
    /** Form pengkajian MEDIS kunjungan rawat jalan (umum lalu spesialis), IGD, gigi -- urutan prioritas. */
    private static final String[] SUMBER_MEDIS = {
        "penilaian_medis_ralan", "penilaian_medis_ralan_kandungan", "penilaian_medis_ralan_anak", "penilaian_medis_ralan_penyakit_dalam",
        "penilaian_medis_ralan_bedah", "penilaian_medis_ralan_mata", "penilaian_medis_ralan_tht", "penilaian_medis_ralan_neurologi",
        "penilaian_medis_ralan_paru", "penilaian_medis_ralan_jantung", "penilaian_medis_ralan_orthopedi", "penilaian_medis_ralan_kulitdankelamin",
        "penilaian_medis_ralan_urologi", "penilaian_medis_ralan_geriatri", "penilaian_medis_ralan_psikiatrik", "penilaian_medis_ralan_rehab_medik",
        "penilaian_medis_ralan_bedah_mulut", "penilaian_medis_ralan_gawat_darurat_psikiatri", "penilaian_awal_medis_gigi_mulut", "penilaian_medis_igd"
    };

    /** Cadangan riwayat: pengkajian keperawatan rawat jalan. */
    private static final String[] SUMBER_KEPERAWATAN = {
        "penilaian_awal_keperawatan_ralan", "penilaian_awal_keperawatan_ralan_geriatri", "penilaian_awal_keperawatan_ralan_bayi",
        "penilaian_awal_keperawatan_mata", "penilaian_awal_keperawatan_igd"
    };

    private static final String KOLOM_PENGKAJIAN = "'rps','rpd','rpk','rpo','diagnosis','diagnosis2','alergi','keluhan_utama'";

    private java.util.Map<String, List<String>> kolomPengkajian;

    /** Tabel pengkajian -> kolom yang ada (dibaca sekali lewat information_schema; tabel/kolom yang tak ada dilewati). */
    private java.util.Map<String, List<String>> kolomPengkajian() {
        if (kolomPengkajian == null) {
            kolomPengkajian = new java.util.HashMap<>();
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "select table_name,column_name from information_schema.columns where table_schema=database() "
                    + "and column_name in (" + KOLOM_PENGKAJIAN + ") and table_name like 'penilaian%' order by table_name,ordinal_position")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        kolomPengkajian.computeIfAbsent(rs.getString(1).toLowerCase(), k -> new ArrayList<>()).add(rs.getString(2).toLowerCase());
                    }
                }
            } catch (Exception e) {
                System.out.println("Notif Profil Ringkas otomatis (pengkajian) : " + e);
            }
        }
        return kolomPengkajian;
    }

    /** Isian kolom dari form pengkajian medis pertama (urutan SUMBER_MEDIS) yang terisi. @return {nilai, tabel} atau {"",""} */
    private String[] pengkajian(String kolom) {
        for (String tabel : SUMBER_MEDIS) {
            List<String> k = kolomPengkajian().get(tabel);
            if (k == null || !k.contains(kolom)) {
                continue;
            }
            String v = satu("select " + kolom + " from " + tabel + " where no_rawat=? and trim(" + kolom + ") not in ('','-') limit 1", noRawat);
            if (!v.isEmpty()) {
                return new String[]{v, tabel};
            }
        }
        return new String[]{"", ""};
    }

    private void isiRiwayat() {
        // Riwayat = masa lalu: RPD/RPK/RPO. Tiap komponen diambil dari sumber pertama yang mengisinya
        // (pengkajian medis dulu, lalu keperawatan). RPS tidak dipakai karena sudah masuk Anamnesis,
        // kecuali tidak ada riwayat lain sama sekali.
        String[] kode = {"rpd", "rpk", "rpo"};
        String[] label = {"Riwayat penyakit dahulu: ", "Riwayat keluarga: ", "Riwayat obat: "};
        String[] nilai = {"", "", ""};
        String rps = "";
        List<String> sumber = new ArrayList<>(java.util.Arrays.asList(SUMBER_MEDIS));
        sumber.addAll(java.util.Arrays.asList(SUMBER_KEPERAWATAN));
        for (String tabel : sumber) {
            List<String> k = new ArrayList<>(kolomPengkajian().getOrDefault(tabel, new ArrayList<>()));
            k.retainAll(java.util.Arrays.asList("rps", "rpd", "rpk", "rpo"));
            if (k.isEmpty()) {
                continue;
            }
            try (PreparedStatement ps = koneksi.prepareStatement("select " + String.join(",", k) + " from " + tabel + " where no_rawat=? limit 1")) {
                ps.setString(1, noRawat);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        for (int i = 0; i < kode.length; i++) {
                            if (nilai[i].isEmpty() && k.contains(kode[i])) {
                                nilai[i] = bersih(rs.getString(kode[i]));
                            }
                        }
                        if (rps.isEmpty() && k.contains("rps")) {
                            rps = bersih(rs.getString("rps"));
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Notif Profil Ringkas otomatis (riwayat " + tabel + ") : " + e);
            }
        }
        List<String> r = new ArrayList<>();
        for (int i = 0; i < kode.length; i++) {
            tambah(r, label[i], nilai[i]);
        }
        if (!r.isEmpty()) {
            riwayatPenyakit = gabung(r, "\n");
            return;
        }
        // cadangan: diagnosa kunjungan SEBELUMNYA (maks 5). Kode Z (kontrol/pemeriksaan lanjutan) dibuang;
        // hanya yang muncul >=2 kali (aktif/kronis, bukan akut sekali lewat), terbanyak dulu, lalu yang terbaru.
        String riwayatDx = gabung(daftar("select concat(diagnosa_pasien.kd_penyakit,' ',penyakit.nm_penyakit,' (',date_format(max(r.tgl_registrasi),'%d-%m-%Y'),"
                + "if(count(distinct r.no_rawat)>1,concat(', ',count(distinct r.no_rawat),'x'),''),')') "
                + "from (select no_rkm_medis,tgl_registrasi from reg_periksa where no_rawat=?) x "
                + "inner join reg_periksa r on r.no_rkm_medis=x.no_rkm_medis and r.tgl_registrasi<x.tgl_registrasi and r.stts<>'Batal' "
                + "inner join diagnosa_pasien on diagnosa_pasien.no_rawat=r.no_rawat and diagnosa_pasien.kd_penyakit not like 'Z%' "
                + "inner join penyakit on diagnosa_pasien.kd_penyakit=penyakit.kd_penyakit "
                + "group by diagnosa_pasien.kd_penyakit,penyakit.nm_penyakit having count(distinct r.no_rawat)>=2 order by count(distinct r.no_rawat) desc,max(r.tgl_registrasi) desc limit 5", noRawat), "; ");
        if (!riwayatDx.isEmpty()) {
            riwayatPenyakit = "Diagnosa kunjungan sebelumnya: " + riwayatDx;
        }
        // bila tetap kosong, dibiarkan kosong agar DPJP mengisi sendiri (RPS sudah ada di Anamnesis)
    }

    private static String bersih(String s) {
        return (s == null || s.trim().isEmpty() || s.trim().equals("-")) ? "" : s.trim();
    }

    private void isiAnamnesisFisik() {
        Set<String> keluhan = new LinkedHashSet<>(), fisik = new LinkedHashSet<>();
        String ttv = "";
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select keluhan,pemeriksaan,tensi,nadi,respirasi,suhu_tubuh,spo2,berat,tinggi,gcs,kesadaran from pemeriksaan_ralan "
                + "where no_rawat=? order by tgl_perawatan,jam_rawat")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tambah(keluhan, rs.getString("keluhan"));
                    tambah(fisik, rs.getString("pemeriksaan"));
                    List<String> t = new ArrayList<>();
                    tambah(t, "TD ", rs.getString("tensi"), " mmHg");
                    tambah(t, "Nadi ", rs.getString("nadi"), " x/mnt");
                    tambah(t, "RR ", rs.getString("respirasi"), " x/mnt");
                    tambah(t, "Suhu ", rs.getString("suhu_tubuh"), " C");
                    tambah(t, "SpO2 ", rs.getString("spo2"), " %");
                    tambah(t, "BB ", rs.getString("berat"), " kg");
                    tambah(t, "TB ", rs.getString("tinggi"), " cm");
                    tambah(t, "GCS ", rs.getString("gcs"), "");
                    tambah(t, "Kesadaran ", rs.getString("kesadaran"), "");
                    if (!t.isEmpty()) {
                        ttv = gabung(t, ", "); // TTV terakhir yang dipakai
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif Profil Ringkas otomatis (SOAP) : " + e);
        }
        anamnesis = gabung(new ArrayList<>(keluhan), "\n");
        if (anamnesis.isEmpty()) {
            anamnesis = pengkajian("keluhan_utama")[0];
        }
        List<String> f = new ArrayList<>();
        if (!ttv.isEmpty()) {
            f.add(ttv);
        }
        f.addAll(fisik);
        pemeriksaanFisik = gabung(f, "\n");
    }

    private void isiPenunjang() {
        List<String> p = new ArrayList<>();
        String lab = gabung(daftar("select distinct jns_perawatan_lab.nm_perawatan from periksa_lab inner join jns_perawatan_lab "
                + "on periksa_lab.kd_jenis_prw=jns_perawatan_lab.kd_jenis_prw where periksa_lab.no_rawat=? order by periksa_lab.tgl_periksa,periksa_lab.jam", noRawat), ", ");
        if (!lab.isEmpty()) {
            p.add("Lab: " + lab);
        }
        String rad = gabung(daftar("select distinct jns_perawatan_radiologi.nm_perawatan from periksa_radiologi inner join jns_perawatan_radiologi "
                + "on periksa_radiologi.kd_jenis_prw=jns_perawatan_radiologi.kd_jenis_prw where periksa_radiologi.no_rawat=? order by periksa_radiologi.tgl_periksa,periksa_radiologi.jam", noRawat), ", ");
        if (!rad.isEmpty()) {
            p.add("Radiologi: " + rad);
        }
        String hasil = gabung(daftar("select hasil from hasil_radiologi where no_rawat=? and trim(hasil) not in ('','-') order by tgl_periksa,jam", noRawat), "; ");
        if (!hasil.isEmpty()) {
            p.add("Hasil radiologi: " + hasil.replaceAll("\\s+", " "));
        }
        pemeriksaanPenunjang = gabung(p, "\n");
    }

    private void isiTerapi() {
        List<String> t = daftar("select concat(databarang.nama_brng,' ',round(sum(detail_pemberian_obat.jml),2)+0e0,if(trim(databarang.kode_sat) in ('','-'),'',concat(' ',databarang.kode_sat)),"
                + "ifnull(concat(' (',(select aturan_pakai.aturan from aturan_pakai where aturan_pakai.no_rawat=detail_pemberian_obat.no_rawat "
                + "and aturan_pakai.kode_brng=detail_pemberian_obat.kode_brng and trim(aturan_pakai.aturan)<>'' limit 1),')'),'')) "
                + "from detail_pemberian_obat inner join databarang on detail_pemberian_obat.kode_brng=databarang.kode_brng "
                + "where detail_pemberian_obat.no_rawat=? group by detail_pemberian_obat.kode_brng,databarang.nama_brng,databarang.kode_sat "
                + "order by min(detail_pemberian_obat.tgl_perawatan),min(detail_pemberian_obat.jam)", noRawat);
        if (t.isEmpty()) {
            // belum diserahkan apotek: pakai resep dokter (non racikan + racikan)
            t = daftar("select concat(databarang.nama_brng,' ',round(resep_dokter.jml,2)+0e0,if(trim(databarang.kode_sat) in ('','-'),'',concat(' ',databarang.kode_sat)),"
                    + "if(trim(resep_dokter.aturan_pakai)<>'',concat(' (',resep_dokter.aturan_pakai,')'),'')) "
                    + "from resep_obat inner join resep_dokter on resep_obat.no_resep=resep_dokter.no_resep "
                    + "inner join databarang on resep_dokter.kode_brng=databarang.kode_brng where resep_obat.no_rawat=? "
                    + "order by resep_obat.tgl_peresepan,resep_obat.jam_peresepan", noRawat);
            t.addAll(daftar("select concat(resep_dokter_racikan.nama_racik,' ',resep_dokter_racikan.jml_dr,"
                    + "if(trim(resep_dokter_racikan.aturan_pakai)<>'',concat(' (',resep_dokter_racikan.aturan_pakai,')'),'')) "
                    + "from resep_obat inner join resep_dokter_racikan on resep_obat.no_resep=resep_dokter_racikan.no_resep "
                    + "where resep_obat.no_rawat=?", noRawat));
        }
        terapi = gabung(t, "\n");
    }

    private void isiTindakan() {
        List<String> t = daftar("select concat(prosedur_pasien.kode,' - ',icd9.deskripsi_pendek) from prosedur_pasien inner join icd9 "
                + "on prosedur_pasien.kode=icd9.kode where prosedur_pasien.no_rawat=? and prosedur_pasien.status='Ralan' order by prosedur_pasien.prioritas", noRawat);
        Set<String> jl = new LinkedHashSet<>();
        for (String tabel : new String[]{"rawat_jl_dr", "rawat_jl_drpr", "rawat_jl_pr"}) {
            jl.addAll(daftar("select distinct jns_perawatan.nm_perawatan from " + tabel + " inner join jns_perawatan on "
                    + tabel + ".kd_jenis_prw=jns_perawatan.kd_jenis_prw where " + tabel + ".no_rawat=?", noRawat));
        }
        t.addAll(jl);
        tindakan = gabung(t, "; ");
    }

    private void isiTindakLanjut() {
        // Keterangan = rincian rencana tindak lanjut (bukan teks SOAP RTL, yang sering berisi obat):
        //  Rawat Inap -> ruang + tanggal masuk; Dirujuk -> tujuan + tanggal; Kontrol -> tanggal + poli.
        String d = satu("select concat(ifnull(bangsal.nm_bangsal,'-'),' (kamar ',kamar_inap.kd_kamar,')|',date_format(kamar_inap.tgl_masuk,'%d-%m-%Y')) "
                + "from kamar_inap inner join kamar on kamar_inap.kd_kamar=kamar.kd_kamar left join bangsal on kamar.kd_bangsal=bangsal.kd_bangsal "
                + "where kamar_inap.no_rawat=? order by kamar_inap.tgl_masuk,kamar_inap.jam_masuk limit 1", noRawat);
        if (!d.isEmpty()) {
            tindakLanjut = "Rawat Inap";
            String[] x = d.split("[|]", 2);
            keterangan = "Dirawat inap di ruang " + x[0] + (x.length > 1 ? " tanggal " + x[1] : "");
            return;
        }
        if (ada("select 1 from reg_periksa where no_rawat=? and status_lanjut='Ranap'")) {
            tindakLanjut = "Rawat Inap";
            keterangan = "Dirawat inap";
            return;
        }
        d = satu("select concat(ifnull(rujuk_ke,''),'|',ifnull(date_format(tgl_rujuk,'%d-%m-%Y'),'')) from rujuk where no_rawat=? "
                + "order by tgl_rujuk desc,jam desc limit 1", noRawat);
        if (!d.isEmpty()) {
            tindakLanjut = "Dirujuk";
            String[] x = d.split("[|]", 2);
            keterangan = "Dirujuk ke " + (x[0].isEmpty() ? "-" : x[0]) + (x.length > 1 && !x[1].isEmpty() ? " tanggal " + x[1] : "");
            return;
        }
        d = satu("select concat(date_format(skdp_bpjs.tanggal_datang,'%d-%m-%Y'),'|',ifnull(poliklinik.nm_poli,'')) from skdp_bpjs "
                + "left join poliklinik on skdp_bpjs.kd_poli=poliklinik.kd_poli where skdp_bpjs.no_rawat=? "
                + "order by skdp_bpjs.tanggal_datang desc limit 1", noRawat);
        if (d.isEmpty()) {
            d = satu("select concat(date_format(bridging_surat_kontrol_bpjs.tgl_rencana,'%d-%m-%Y'),'|',ifnull(bridging_surat_kontrol_bpjs.nm_poli_bpjs,'')) "
                    + "from bridging_surat_kontrol_bpjs inner join bridging_sep on bridging_surat_kontrol_bpjs.no_sep=bridging_sep.no_sep "
                    + "where bridging_sep.no_rawat=? order by bridging_surat_kontrol_bpjs.tgl_rencana desc limit 1", noRawat);
        }
        if (!d.isEmpty() && !d.startsWith("|")) {
            tindakLanjut = "Kontrol Ulang";
            String[] x = d.split("[|]", 2);
            keterangan = "Kontrol tanggal " + x[0] + (x.length > 1 && !x[1].isEmpty() ? " di " + x[1] : "");
        }
    }

    // ------------------------------------------------------------------ bantu

    private boolean ada(String sql) {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("Notif Profil Ringkas otomatis : " + e);
            return false;
        }
    }

    private String satu(String sql, String param) {
        List<String> d = daftar(sql, param);
        return d.isEmpty() ? "" : d.get(0);
    }

    private List<String> daftar(String sql, String param) {
        List<String> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String s = rs.getString(1);
                    if (s != null && !s.trim().isEmpty()) {
                        hasil.add(s.trim());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notif Profil Ringkas otomatis : " + e);
        }
        return hasil;
    }

    private static void tambah(java.util.Collection<String> c, String s) {
        if (s != null && !s.trim().isEmpty() && !s.trim().equals("-")) {
            c.add(s.trim());
        }
    }

    private static void tambah(List<String> c, String awalan, String s) {
        if (s != null && !s.trim().isEmpty() && !s.trim().equals("-")) {
            c.add(awalan + s.trim());
        }
    }

    private static void tambah(List<String> c, String awalan, String s, String satuan) {
        if (s != null && !s.trim().isEmpty() && !s.trim().equals("-")) {
            c.add(awalan + s.trim() + satuan);
        }
    }

    private static String gabung(List<String> d, String pemisah) {
        return String.join(pemisah, d);
    }

    private static String potong(String s, int maks) {
        if (s == null) {
            return "";
        }
        return s.length() <= maks ? s : s.substring(0, maks - 3) + "...";
    }
}
