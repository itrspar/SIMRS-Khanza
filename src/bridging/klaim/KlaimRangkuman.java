package bridging.klaim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * [juli] Rangkuman pelayanan satu kunjungan + analisa koding, untuk membantu koder (Tahap 1, tanpa tabel baru).
 *
 * <ul>
 *   <li><b>Rangkuman</b>: CPPT dokter/perawat, resume, tindakan, operasi, lab (termasuk nilai abnormal),
 *       radiologi, obat, kamar — semua dari tabel SIMRS yang sudah ada, hanya-baca.</li>
 *   <li><b>Usulan prosedur</b>: (a) aturan kata kunci bawaan pada nama tindakan/radiologi/operasi dan isian
 *       klaim (ventilator, HD, kantong darah); (b) riwayat koding RS sendiri — tindakan yang sama pada kunjungan lain
 *       paling sering dikode apa. Diteruskan ke {@link KlaimSaran} sehingga tampil di daftar Saran.</li>
 *   <li><b>Analisa</b>: peringatan "pertimbangkan…" bila pelayanan tercatat tetapi kode belum ada (atau sebaliknya).
 *       Tidak ada kode yang ditambahkan otomatis — kode akhir harus didukung dokumentasi dokter.</li>
 * </ul>
 * Semua query PreparedStatement; nama tabel hanya dari daftar tetap di kelas ini.
 */
public class KlaimRangkuman {

    /** Satu kelompok rangkuman. */
    public static class Bagian {
        public final String judul;
        public final List<String> baris = new ArrayList<String>();
        Bagian(String judul) { this.judul = judul; }
    }

    /** Satu peringatan analisa. */
    public static class Peringatan {
        /** Koding / Dokumen (kelengkapan bukti klaim & RM) / Mutu (akreditasi STARKES, INM, PROGNAS). */
        public final String kategori;
        /** true = kemungkinan kode/dokumen tertinggal (penting); false = info/pertimbangan. */
        public final boolean penting;
        public final String teks;
        Peringatan(boolean penting, String teks) { this("Koding", penting, teks); }
        Peringatan(String kategori, boolean penting, String teks) { this.kategori = kategori; this.penting = penting; this.teks = teks; }
    }

    /** Usulan kode mentah (belum dicek master) + sumbernya. */
    public static class Usulan {
        public final String kode;
        public final String sumber;
        Usulan(String kode, String sumber) { this.kode = kode; this.sumber = sumber; }
    }

    public static class Hasil {
        public final List<Bagian> bagian = new ArrayList<Bagian>();
        public final List<Peringatan> peringatan = new ArrayList<Peringatan>();
    }

    /** Fakta pelayanan yang dipakai aturan & analisa. */
    static class Fakta {
        /** {kd, nama, sumber} tindakan dr/pr/drpr rajal & ranap. */
        final List<String[]> tindakan = new ArrayList<String[]>();
        final List<String[]> radiologi = new ArrayList<String[]>();
        final List<String[]> operasi = new ArrayList<String[]>();
        final List<String> obat = new ArrayList<String>();
        final List<String> lab = new ArrayList<String>();
        final List<String> bangsal = new ArrayList<String>();
        /** {teks diagnosa resume, kode (boleh kosong)}. */
        final List<String[]> dxResume = new ArrayList<String[]>();
        final List<String[]> pxResume = new ArrayList<String[]>();
        boolean resumeRajal, resumeRanap, laporanOperasi, soapDokterRanap, labKritis;
        /** Kunjungan kontrol rawat jalan (surat kontrol BPJS); null = bukan. */
        KlaimRepo.Kontrol kontrol;
    }

    // ------------------------------------------------------------------ aturan kata kunci (ICD-9-CM)

    /** {pola nama (regex, huruf kecil), kode ICD-9-CM, keterangan}. Kode dicek ke master; tak berlaku → turunan. */
    private static final String[][] ATURAN = {
        {"\\b(ekg|ecg|elektrokardiogra)", "89.52", "EKG"},
        {"nebul", "93.94", "nebulisasi"},
        {"transfusi", "99.04", "transfusi"},
        {"hemodialis|cuci darah", "39.95", "hemodialisa"},
        {"(pasang|ganti|insersi).*(kateter|dower|folley|foley)|kateter urin", "57.94", "kateter urin"},
        {"\\bngt\\b|sonde|nasogastri", "96.07", "pasang NGT"},
        {"hecting|heacting|jahit luka|hechting", "86.59", "jahit luka"},
        {"rawat luka|perawatan luka|ganti verban|ganti balut", "93.57", "rawat luka"},
        {"debridem", "86.22", "debridemen"},
        {"oksigen|\\bo2\\b", "93.96", "oksigen"},
        {"intubasi|\\bett\\b", "96.04", "intubasi"},
        {"\\bresusitasi|\\brjp\\b|\\bcpr\\b", "99.60", "RJP"},
        {"odontektomi|operkulektomi", "23.19", "odontektomi"},
        {"cabut gigi|ekstraksi gigi|pencabutan gigi|ekstraksi", "23.09", "cabut gigi"},
        {"tambal|restorasi", "23.2", "tambal gigi"},
        {"scaling|skeling", "96.54", "scaling"},
        {"fisioterapi|terapi latihan", "93.39", "fisioterapi"},
        {"\\bctg\\b|kardiotokogra", "75.34", "CTG"},
        {"spirometri", "89.37", "spirometri"},
        {"sirkumsisi|khitan|sunat", "64.0", "sirkumsisi"},
        {"partus spontan|persalinan normal|pertolongan persalinan|partus normal", "73.59", "persalinan spontan"},
        {"episiotomi", "73.6", "episiotomi"},
        {"sectio|\\bsc\\b|caesar|sesar", "74.1", "sectio caesarea"},
        {"kuretase|curettage|kuret", "69.09", "kuretase"},
        {"induksi persalinan|drip oksitosin", "73.4", "induksi persalinan"},
        {"appendi[ck]tomi|apendektomi", "47.09", "apendektomi"},
        {"echo(kardio)?|ekokardio", "88.72", "ekokardiografi"},
        {"usg.*(obstetri|kehamilan|janin|obsgyn|kandungan)|usg kebidanan", "88.78", "USG obstetri"},
        {"usg.*(abdomen|perut|hepar|ginjal|kidney)", "88.76", "USG abdomen"},
        {"usg.*(mamma|payudara)", "88.73", "USG payudara"},
        {"usg.*(tiroid|thyroid|leher)", "88.71", "USG leher"},
        {"(thorax|thoraks|toraks|torak|dada|chest)", "87.44", "foto toraks"},
        {"\\bbno\\b|polos abdomen|abdomen 3 posisi", "88.19", "foto polos abdomen"},
        {"\\bivp\\b|pielografi", "87.73", "IVP"},
        {"ct.?scan.*(kepala|head|brain|otak)|ct kepala", "87.03", "CT kepala"},
        {"ct.?scan.*(abdomen|perut)", "88.01", "CT abdomen"},
        {"ct.?scan.*(thorax|toraks|dada)", "87.41", "CT toraks"},
        {"(foto|x.?ray|rontgen).*(ekstremitas|tangan|kaki|femur|genu|lutut|antebrachii|cruris|humerus)", "88.39", "foto ekstremitas"},
    };

    private static final Pattern OAT = Pattern.compile("rifamp|isoniazid|\\binh\\b|pirazinamid|pyrazinamid|etambutol|ethambutol|\\b4 ?fdc|\\boat\\b|streptomisin");
    private static final Pattern INSULIN = Pattern.compile("insulin|novorapid|lantus|levemir|apidra|humulin|sansulin|ezelin|novomix");
    private static final Pattern ICU = Pattern.compile("\\b(icu|iccu|hcu|nicu|picu|intensif)\\b");

    private final Connection koneksi;
    private final KlaimRepo repo;

    public KlaimRangkuman(Connection koneksi, KlaimRepo repo) {
        this.koneksi = koneksi;
        this.repo = repo;
    }

    // ================================================================== rangkuman

    /**
     * Susun rangkuman + analisa.
     * @param d    data klaim yang sedang diisi (boleh null): ventilator, HD, kantong darah, ICU.
     * @param dx   koding diagnosa yang sedang diisi (untuk analisa); boleh null.
     * @param px   koding prosedur yang sedang diisi; boleh null.
     */
    public Hasil susun(String noRawat, KlaimData d, KlaimKoding dx, KlaimKoding px) {
        String rawat = noRawat == null ? "" : noRawat.trim();
        Hasil h = new Hasil();
        Fakta f = fakta(rawat);

        if (f.kontrol != null) {
            Bagian kunjungan = new Bagian("Kunjungan");
            kunjungan.baris.add(f.kontrol.uraian() + ".");
            kunjungan.baris.add("Pola koding RS untuk kunjungan kontrol: diagnosa utama " + f.kontrol.kode
                    + (f.kontrol.pascaOperasi ? " (tindak lanjut pasca operasi)" : " (tindak lanjut pasca pengobatan)")
                    + ", diagnosa penyakit dari dokter sebagai diagnosa sekunder.");
            tambah(h, kunjungan);
        }

        Bagian cppt = new Bagian("Dokter & perawat (CPPT/SOAP)");
        for (String t : new String[]{"pemeriksaan_ralan", "pemeriksaan_ranap"}) {
            if (!repo.adaTabel(t)) continue;
            for (String[] b : baris4("select concat(tgl_perawatan,' ',jam_rawat),keluhan,pemeriksaan,penilaian,rtl from " + t
                    + " where no_rawat=? order by tgl_perawatan,jam_rawat limit 12", rawat)) {
                StringBuilder sb = new StringBuilder(b[0].length() >= 16 ? b[0].substring(0, 16) : b[0]);
                tempel(sb, "S", b[1]);
                tempel(sb, "O", b[2]);
                tempel(sb, "A", b[3]);
                tempel(sb, "P", b[4]);
                cppt.baris.add(sb.toString());
            }
        }
        tambah(h, cppt);

        Bagian resume = new Bagian("Resume medis");
        for (String[] r : f.dxResume) resume.baris.add("Diagnosa: " + r[0] + (r[1].isEmpty() ? "  [tanpa kode]" : "  [" + r[1] + "]"));
        for (String[] r : f.pxResume) resume.baris.add("Prosedur: " + r[0] + (r[1].isEmpty() ? "  [tanpa kode]" : "  [" + r[1] + "]"));
        tambah(h, resume);

        Bagian tdk = new Bagian("Tindakan");
        Map<String, Integer> hitungTindakan = new LinkedHashMap<String, Integer>();
        for (String[] t : f.tindakan) {
            String k = t[1] + " (" + t[2] + ")";
            hitungTindakan.put(k, hitungTindakan.getOrDefault(k, 0) + 1);
        }
        for (Map.Entry<String, Integer> e : hitungTindakan.entrySet()) tdk.baris.add(e.getKey() + (e.getValue() > 1 ? " ×" + e.getValue() : ""));
        tambah(h, tdk);

        Bagian op = new Bagian("Operasi");
        for (String[] o : f.operasi) op.baris.add(o[1] + (o[3].isEmpty() ? "" : " · anestesi " + o[3]));
        if (repo.adaTabel("laporan_operasi")) {
            for (String[] b : baris4("select diagnosa_preop,diagnosa_postop,jaringan_dieksekusi from laporan_operasi where no_rawat=? order by tanggal", rawat)) {
                StringBuilder sb = new StringBuilder("Laporan operasi");
                tempel(sb, "Dx pra", b[0]);
                tempel(sb, "Dx pasca", b[1]);
                tempel(sb, "Jaringan", b[2]);
                op.baris.add(sb.toString());
            }
        }
        tambah(h, op);

        Bagian lab = new Bagian("Laboratorium");
        if (!f.lab.isEmpty()) lab.baris.add(String.join(", ", f.lab));
        for (String[] b : baris4("select t.Pemeriksaan,d.nilai,d.keterangan,t.satuan from detail_periksa_lab d inner join template_laboratorium t on t.id_template=d.id_template "
                + "where d.no_rawat=? and d.keterangan in ('L','H','LL','HH','*','Tinggi','Rendah','Kritis','T','R') order by d.tgl_periksa,d.jam limit 25", rawat)) {
            lab.baris.add("Abnormal: " + b[0] + " " + b[1] + (b[3].isEmpty() ? "" : " " + b[3]) + " (" + b[2] + ")");
        }
        tambah(h, lab);

        Bagian rad = new Bagian("Radiologi");
        for (String[] r : f.radiologi) rad.baris.add(r[1]);
        for (String[] b : baris("select concat(tgl_periksa,' ',jam),hasil from hasil_radiologi where no_rawat=? order by tgl_periksa,jam limit 6", rawat)) {
            if (!b[1].trim().isEmpty()) rad.baris.add("Hasil: " + ringkas(b[1], 300));
        }
        tambah(h, rad);

        Bagian obat = new Bagian("Obat & BHP (terbanyak)");
        if (!f.obat.isEmpty()) obat.baris.add(String.join(", ", f.obat));
        tambah(h, obat);

        Bagian rawatInap = new Bagian("Rawat & alat");
        for (String[] b : baris4("select b.nm_bangsal,concat(k.tgl_masuk,' s/d ',k.tgl_keluar),k.lama,k.diagnosa_akhir from kamar_inap k inner join kamar m on m.kd_kamar=k.kd_kamar "
                + "inner join bangsal b on b.kd_bangsal=m.kd_bangsal where k.no_rawat=? order by k.tgl_masuk,k.jam_masuk", rawat)) {
            rawatInap.baris.add(b[0] + " · " + b[1] + " · " + b[2] + " hari" + (b[3].trim().replace("-", "").isEmpty() ? "" : " · Dx akhir: " + b[3]));
        }
        if (d != null) {
            if (angka(d.icuLos) > 0) rawatInap.baris.add("ICU " + d.icuLos + " hari");
            if (angka(d.ventilatorHour) > 0) rawatInap.baris.add("Ventilator " + d.ventilatorHour + " jam");
            if (angka(d.kantongDarah) > 0) rawatInap.baris.add("Kantong darah " + d.kantongDarah);
        }
        tambah(h, rawatInap);

        analisa(h, f, d, dx, px);
        return h;
    }

    // ================================================================== analisa

    private void analisa(Hasil h, Fakta f, KlaimData d, KlaimKoding dx, KlaimKoding px) {
        if (dx != null && dx.daftar.isEmpty()) h.peringatan.add(new Peringatan(true, "Belum ada diagnosa. Isi diagnosa utama dulu (lihat Resume / CPPT bagian A)."));
        if (dx != null && !dx.daftar.isEmpty() && dx.utama() == null) h.peringatan.add(new Peringatan(true, "Belum ada diagnosa utama yang ditandai."));

        // kunjungan kontrol rawat jalan → Z09.x utama (pola koding RS 98%; Z09.0 bila kunjungan asal ada operasi)
        KlaimKoding.Kode utama = dx == null ? null : dx.utama();
        String kodeUtama = utama == null ? "" : utama.kode.toUpperCase(Locale.ROOT);
        if (f.kontrol != null && utama != null) {
            if (!kodeUtama.startsWith("Z09")) {
                h.peringatan.add(new Peringatan(true, "Kunjungan kontrol (surat kontrol BPJS) tetapi diagnosa utama " + utama.kode
                        + ". Pola koding RS: diagnosa utama " + f.kontrol.kode + (f.kontrol.pascaOperasi ? " (kunjungan asal ada operasi)" : "")
                        + ", " + utama.kode + " dijadikan diagnosa sekunder."));
            } else if (f.kontrol.asalDitemukan && !kodeUtama.equals(f.kontrol.kode.toUpperCase(Locale.ROOT))) {
                h.peringatan.add(new Peringatan(false, "Diagnosa utama " + utama.kode + "; kunjungan asal surat kontrol "
                        + (f.kontrol.pascaOperasi ? "ada operasi → biasanya Z09.0." : "tanpa operasi → biasanya Z09.8.")));
            }
            if (kodeUtama.startsWith("Z09") && dx.daftar.size() < 2) {
                h.peringatan.add(new Peringatan(true, "Diagnosa utama " + utama.kode + " tanpa diagnosa sekunder — tambahkan penyakit yang dikontrol (lihat SJP / diagnosa dokter)."));
            }
        } else if (f.kontrol == null && kodeUtama.startsWith("Z09") && (d == null || !"1".equals(d.jenisRawat))) {
            h.peringatan.add(new Peringatan(false, "Diagnosa utama " + utama.kode + " (kontrol) tetapi SEP tanpa surat kontrol BPJS — pastikan memang kunjungan kontrol."));
        }

        // kode yang konsisten dibuang koder RS dari SJP (KlaimPola, klaim final Des 2025–Okt 2026)
        for (KlaimKoding k : new KlaimKoding[]{dx, px}) {
            if (k == null) continue;
            for (KlaimKoding.Kode x : k.daftar) {
                KlaimPola.Koreksi kr = KlaimPola.koreksi(x.kode);
                if (kr == null) continue;
                h.peringatan.add(new Peringatan(false, "Kode " + x.kode + " biasanya dibuang koder RS (" + kr.dibuang + " dari " + kr.muncul
                        + " klaim yang SJP-nya memuat kode ini)" + (kr.ganti.isEmpty() ? "" : ", diganti " + kr.ganti)
                        + " — pastikan memang perlu dan didukung dokumentasi."));
            }
        }

        // resume: diagnosa bertulis tanpa kode, atau kode resume belum dikoding
        for (String[] r : f.dxResume) {
            if (r[1].isEmpty()) h.peringatan.add(new Peringatan(false, "Resume menulis diagnosa \"" + ringkas(r[0], 80) + "\" tanpa kode — cari kodenya."));
            else if (dx != null && !adaAwalan(dx, r[1])) h.peringatan.add(new Peringatan(false, "Kode resume " + r[1] + " (" + ringkas(r[0], 60) + ") belum ada di daftar diagnosa."));
        }
        for (String[] r : f.pxResume) {
            if (r[1].isEmpty()) h.peringatan.add(new Peringatan(false, "Resume menulis prosedur \"" + ringkas(r[0], 80) + "\" tanpa kode."));
            else if (px != null && !adaAwalan(px, r[1])) h.peringatan.add(new Peringatan(false, "Kode prosedur resume " + r[1] + " belum ada di daftar prosedur."));
        }

        if (px != null) {
            if (!f.operasi.isEmpty() && !adaRentang(px, 1, 86)) {
                h.peringatan.add(new Peringatan(true, "Ada operasi (" + nama(f.operasi, 2) + ") tetapi belum ada kode prosedur bedah (ICD-9-CM 01–86)."));
            }
            if (!f.radiologi.isEmpty() && !adaAwalan(px, "87") && !adaAwalan(px, "88")) {
                h.peringatan.add(new Peringatan(false, "Ada radiologi/USG (" + nama(f.radiologi, 3) + ") — pertimbangkan kode 87.xx/88.xx bila perlu dikode."));
            }
            if (d != null && angka(d.ventilatorHour) > 0 && !adaAwalan(px, "96.7")) {
                h.peringatan.add(new Peringatan(true, "Ventilator " + d.ventilatorHour + " jam tercatat tetapi belum ada kode 96.7x ("
                        + (angka(d.ventilatorHour) >= 96 ? "≥96 jam → 96.72" : "<96 jam → 96.71") + ")."));
            }
            if (d != null && angka(d.kantongDarah) > 0 && !adaAwalan(px, "99.0")) {
                h.peringatan.add(new Peringatan(true, "Ada " + d.kantongDarah + " kantong darah tetapi belum ada kode transfusi 99.0x."));
            }
            if (adaNama(f.tindakan, "hemodialis|cuci darah") && !adaAwalan(px, "39.95")) {
                h.peringatan.add(new Peringatan(true, "Ada tindakan hemodialisa tetapi kode 39.95 belum ada."));
            }
            if (!f.tindakan.isEmpty() && px.daftar.isEmpty()) {
                h.peringatan.add(new Peringatan(false, "Ada " + f.tindakan.size() + " tindakan tercatat tetapi daftar prosedur kosong — periksa daftar Saran."));
            }
        }
        if (dx != null) {
            String obat = String.join(" ", f.obat).toLowerCase(Locale.ROOT);
            if (OAT.matcher(obat).find() && !adaAwalanSalah(dx, "A15", "A16", "A17", "A18", "A19")) {
                h.peringatan.add(new Peringatan(true, "Ada obat anti TB (OAT) tetapi belum ada diagnosa TB (A15–A19). Bila TB, validasi SITB juga diperlukan."));
            }
            if (INSULIN.matcher(obat).find() && !adaAwalanSalah(dx, "E10", "E11", "E12", "E13", "E14", "O24")) {
                h.peringatan.add(new Peringatan(false, "Ada insulin tetapi belum ada diagnosa diabetes (E10–E14/O24) — pertimbangkan bila didokumentasikan dokter."));
            }
            if (dx.adaTB() && !OAT.matcher(obat).find()) {
                h.peringatan.add(new Peringatan(false, "Ada diagnosa TB tetapi tidak tercatat pemberian OAT pada kunjungan ini — pastikan diagnosa sesuai dokumentasi."));
            }
        }
        if (d != null && angka(d.icuLos) <= 0) {
            for (String b : f.bangsal) {
                if (ICU.matcher(b.toLowerCase(Locale.ROOT)).find()) {
                    h.peringatan.add(new Peringatan(true, "Pasien dirawat di " + b + " tetapi Lama ICU di Langkah 1 kosong."));
                    break;
                }
            }
        }
        // ---- Dokumen: bukti klaim & kelengkapan RM (MRMIK; dokter menulis nama penyakit, koder mengode)
        boolean ranap = d != null && "1".equals(d.jenisRawat);
        if (ranap && !f.resumeRanap) h.peringatan.add(new Peringatan("Dokumen", true, "Resume medis rawat inap belum diisi DPJP — dokumen wajib klaim dan dasar koding (MRMIK)."));
        if (!ranap && !f.resumeRajal && f.dxResume.isEmpty() && (dx == null || dx.daftar.isEmpty()))
            h.peringatan.add(new Peringatan("Dokumen", false, "Belum ada resume/diagnosa dokter untuk kunjungan ini — koding tanpa dokumentasi dokter berisiko ditolak verifikator."));
        if (ranap && !f.soapDokterRanap) h.peringatan.add(new Peringatan("Dokumen", false, "Belum ada SOAP dokter di CPPT rawat inap (verifikasi DPJP, PAP 1.2)."));
        if (!f.operasi.isEmpty() && !f.laporanOperasi) h.peringatan.add(new Peringatan("Dokumen", true, "Ada operasi tetapi laporan operasi belum diisi — bukti prosedur bedah untuk klaim (PAB)."));
        // ---- Mutu: akreditasi STARKES / INM / PROGNAS (pengingat, tidak memengaruhi grouping)
        if (f.labKritis) h.peringatan.add(new Peringatan("Mutu", false, "Ada nilai kritis lab — pastikan pelaporan perawat → DPJP tercatat di CPPT (INM 8)."));
        boolean sc = adaNama(f.operasi, "sectio|\\bsc\\b|caesar|sesar") || (px != null && adaAwalan(px, "74."));
        if (sc) h.peringatan.add(new Peringatan("Mutu", false, "Ada sectio caesarea — bila emergensi, jam keputusan SC harus tercatat (INM 4 waktu tanggap SC)."));
        if (dx != null && dx.adaTB()) h.peringatan.add(new Peringatan("Mutu", false, "Diagnosa TB: pastikan Skrining TBC / Data TB terisi (PROGNAS) dan nomor SITB divalidasi."));
        if (d != null && angka(d.kantongDarah) > 0) h.peringatan.add(new Peringatan("Mutu", false, "Ada transfusi — pastikan Monitoring Reaksi Transfusi terisi (PAP)."));
        h.peringatan.add(new Peringatan(false, "Semua saran hanya pertimbangan: kode akhir harus didukung dokumentasi dokter (hindari upcoding)."));
    }

    // ================================================================== usulan prosedur (untuk KlaimSaran)

    /**
     * Usulan kode prosedur dari aturan bawaan + riwayat koding RS. Kode belum dicek ke master (dilakukan KlaimSaran).
     * @param d data klaim (boleh null) untuk ventilator/kantong darah.
     */
    public List<Usulan> usulanProsedur(String noRawat, KlaimData d) {
        String rawat = noRawat == null ? "" : noRawat.trim();
        Fakta f = fakta(rawat);
        List<Usulan> hasil = new ArrayList<Usulan>();

        // a. aturan kata kunci pada nama tindakan / radiologi / operasi
        List<String[]> semua = new ArrayList<String[]>(f.tindakan);
        semua.addAll(f.radiologi);
        semua.addAll(f.operasi);
        Set<String> sudah = new LinkedHashSet<String>();
        for (String[] t : semua) {
            String nm = t[1].toLowerCase(Locale.ROOT);
            for (String[] a : ATURAN) {
                if (Pattern.compile(a[0]).matcher(nm).find() && sudah.add(a[1] + "|" + t[1])) {
                    hasil.add(new Usulan(a[1], "Aturan: " + ringkas(t[1], 40)));
                    break; // satu aturan pertama yang cocok per tindakan
                }
            }
        }
        if (d != null) {
            double vent = angka(d.ventilatorHour);
            if (vent > 0) hasil.add(new Usulan(vent >= 96 ? "96.72" : "96.71", "Aturan: ventilator " + d.ventilatorHour + " jam"));
            if (angka(d.kantongDarah) > 0) hasil.add(new Usulan("99.04", "Aturan: " + d.kantongDarah + " kantong darah"));
        }

        // b. riwayat koding RS: tindakan yang sama di kunjungan lain (1 tahun) paling sering dikode apa
        for (String[] t : semua) {
            String[] sumber = SUMBER_TINDAKAN.get(t[2]);
            if (sumber == null) continue;
            for (String[] r : riwayatKode(sumber[0], sumber[1], sumber[2], t[0], rawat)) {
                hasil.add(new Usulan(r[0], "Riwayat RS " + r[1] + "/" + r[2] + ": " + ringkas(t[1], 30)));
            }
        }
        return hasil;
    }

    /** jenis tindakan → {tabel, kolom kode, kolom tanggal}. Nama tabel tetap (bukan input). */
    private static final Map<String, String[]> SUMBER_TINDAKAN = new LinkedHashMap<String, String[]>();
    static {
        SUMBER_TINDAKAN.put("dokter rajal", new String[]{"rawat_jl_dr", "kd_jenis_prw", "tgl_perawatan"});
        SUMBER_TINDAKAN.put("perawat rajal", new String[]{"rawat_jl_pr", "kd_jenis_prw", "tgl_perawatan"});
        SUMBER_TINDAKAN.put("dokter+perawat rajal", new String[]{"rawat_jl_drpr", "kd_jenis_prw", "tgl_perawatan"});
        SUMBER_TINDAKAN.put("dokter ranap", new String[]{"rawat_inap_dr", "kd_jenis_prw", "tgl_perawatan"});
        SUMBER_TINDAKAN.put("perawat ranap", new String[]{"rawat_inap_pr", "kd_jenis_prw", "tgl_perawatan"});
        SUMBER_TINDAKAN.put("dokter+perawat ranap", new String[]{"rawat_inap_drpr", "kd_jenis_prw", "tgl_perawatan"});
        SUMBER_TINDAKAN.put("radiologi", new String[]{"periksa_radiologi", "kd_jenis_prw", "tgl_periksa"});
        SUMBER_TINDAKAN.put("operasi", new String[]{"operasi", "kode_paket", "tgl_operasi"});
    }

    /** Batas usulan riwayat: minimal kunjungan pembanding & proporsi. */
    static final int RIWAYAT_MIN_KUNJUNGAN = 2;
    static final double RIWAYAT_MIN_PROPORSI = 0.5;

    /**
     * Kode prosedur (prosedur_pasien) yang paling sering menyertai tindakan {@code kd} pada kunjungan lain 1 tahun terakhir.
     * Pembanding = kunjungan dengan tindakan itu yang sudah punya koding prosedur. Hasil {kode, n, pembanding}.
     */
    List<String[]> riwayatKode(String tabel, String kolomKode, String kolomTgl, String kd, String noRawat) {
        List<String[]> hasil = new ArrayList<String[]>();
        String dasar = "from " + tabel + " t inner join prosedur_pasien p on p.no_rawat=t.no_rawat where t." + kolomKode
                + "=? and t.no_rawat<>? and t." + kolomTgl + ">=date_sub(curdate(),interval 1 year)";
        int pembanding = 0;
        for (String[] b : baris2("select count(distinct t.no_rawat),'' " + dasar, kd, noRawat)) pembanding = (int) angka(b[0]);
        if (pembanding < RIWAYAT_MIN_KUNJUNGAN) return hasil;
        for (String[] b : baris2("select p.kode,count(distinct t.no_rawat) n " + dasar + " group by p.kode order by n desc limit 3", kd, noRawat)) {
            int n = (int) angka(b[1]);
            if (n >= RIWAYAT_MIN_KUNJUNGAN && n >= pembanding * RIWAYAT_MIN_PROPORSI) hasil.add(new String[]{b[0], String.valueOf(n), String.valueOf(pembanding)});
        }
        return hasil;
    }

    // ================================================================== fakta

    Fakta fakta(String rawat) {
        Fakta f = new Fakta();
        String[][] tdk = {
            {"rawat_jl_dr", "jns_perawatan", "dokter rajal"}, {"rawat_jl_pr", "jns_perawatan", "perawat rajal"},
            {"rawat_jl_drpr", "jns_perawatan", "dokter+perawat rajal"}, {"rawat_inap_dr", "jns_perawatan_inap", "dokter ranap"},
            {"rawat_inap_pr", "jns_perawatan_inap", "perawat ranap"}, {"rawat_inap_drpr", "jns_perawatan_inap", "dokter+perawat ranap"},
        };
        for (String[] t : tdk) {
            for (String[] b : baris("select t.kd_jenis_prw,j.nm_perawatan from " + t[0] + " t inner join " + t[1] + " j on j.kd_jenis_prw=t.kd_jenis_prw "
                    + "where t.no_rawat=? order by t.tgl_perawatan,t.jam_rawat", rawat)) {
                f.tindakan.add(new String[]{b[0], b[1], t[2]});
            }
        }
        for (String[] b : baris("select distinct p.kd_jenis_prw,j.nm_perawatan from periksa_radiologi p inner join jns_perawatan_radiologi j on j.kd_jenis_prw=p.kd_jenis_prw where p.no_rawat=?", rawat)) {
            f.radiologi.add(new String[]{b[0], b[1], "radiologi"});
        }
        for (String[] b : baris4("select o.kode_paket,p.nm_perawatan,o.jenis_anasthesi,'' from operasi o inner join paket_operasi p on p.kode_paket=o.kode_paket where o.no_rawat=? order by o.tgl_operasi", rawat)) {
            f.operasi.add(new String[]{b[0], b[1], "operasi", b[2]});
        }
        for (String[] b : baris("select distinct j.nm_perawatan,'' from periksa_lab p inner join jns_perawatan_lab j on j.kd_jenis_prw=p.kd_jenis_prw where p.no_rawat=?", rawat)) {
            f.lab.add(b[0]);
        }
        for (String[] b : baris("select g.nama_brng,sum(o.jml) n from detail_pemberian_obat o inner join databarang g on g.kode_brng=o.kode_brng "
                + "where o.no_rawat=? group by g.kode_brng,g.nama_brng order by n desc limit 20", rawat)) {
            f.obat.add(b[0] + " (" + bulat(b[1]) + ")");
        }
        for (String[] b : baris("select distinct b.nm_bangsal,'' from kamar_inap k inner join kamar m on m.kd_kamar=k.kd_kamar inner join bangsal b on b.kd_bangsal=m.kd_bangsal where k.no_rawat=?", rawat)) {
            f.bangsal.add(b[0]);
        }
        f.kontrol = repo.kunjunganKontrol(rawat);
        // kelengkapan dokumen & mutu (rujukan RINGKASAN_AKREDITASI: MRMIK, PAP 1.2, PAB, INM 8)
        if (repo.adaTabel("laporan_operasi")) f.laporanOperasi = !baris("select no_rawat,'' from laporan_operasi where no_rawat=? limit 1", rawat).isEmpty();
        f.soapDokterRanap = !baris("select p.no_rawat,'' from pemeriksaan_ranap p inner join dokter d on d.kd_dokter=p.nip where p.no_rawat=? limit 1", rawat).isEmpty();
        f.labKritis = !baris("select no_rawat,'' from detail_periksa_lab where no_rawat=? and keterangan in ('LL','HH','Kritis','T','*') limit 1", rawat).isEmpty();
        for (String t : new String[]{"resume_pasien", "resume_pasien_ranap"}) {
            if (repo.adaTabel(t) && !baris("select no_rawat,'' from " + t + " where no_rawat=?", rawat).isEmpty()) {
                if (t.endsWith("ranap")) f.resumeRanap = true; else f.resumeRajal = true;
                bacaResume(t, rawat, f);
            }
        }
        return f;
    }

    /** Pasangan teks diagnosa_* / prosedur_* dengan kd_ nya; kolom dari metadata (aman beda versi). */
    private void bacaResume(String tabel, String rawat, Fakta f) {
        try (PreparedStatement ps = koneksi.prepareStatement("select * from " + tabel + " where no_rawat=?")) {
            ps.setString(1, rawat);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    Map<String, String> kol = new LinkedHashMap<String, String>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        String v = rs.getString(i);
                        kol.put(md.getColumnLabel(i).toLowerCase(Locale.ROOT), v == null ? "" : v.trim());
                    }
                    for (Map.Entry<String, String> e : kol.entrySet()) {
                        String k = e.getKey();
                        boolean dx = k.startsWith("diagnosa_") && !k.equals("diagnosa_awal");
                        boolean px = k.startsWith("prosedur_");
                        if (!dx && !px) continue;
                        String kode = kol.getOrDefault("kd_" + k, "");
                        if (e.getValue().isEmpty() && kode.isEmpty()) continue;
                        String[] isi = {e.getValue().isEmpty() ? kode : e.getValue(), kode};
                        (dx ? f.dxResume : f.pxResume).add(isi);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRangkuman.resume : " + e);
        }
    }

    // ================================================================== bantu

    private static void tambah(Hasil h, Bagian b) {
        if (!b.baris.isEmpty()) h.bagian.add(b);
    }

    private static void tempel(StringBuilder sb, String label, String isi) {
        if (isi == null || isi.trim().isEmpty() || isi.trim().equals("-")) return;
        sb.append("  ·  ").append(label).append(": ").append(ringkas(isi, 220));
    }

    static String ringkas(String s, int maks) {
        String t = s == null ? "" : s.replaceAll("\\s+", " ").trim();
        return t.length() <= maks ? t : t.substring(0, maks - 1) + "…";
    }

    private static String nama(List<String[]> daftar, int maks) {
        List<String> n = new ArrayList<String>();
        for (String[] d : daftar) { if (n.size() >= maks) { n.add("…"); break; } n.add(d[1]); }
        return String.join(", ", n);
    }

    private static boolean adaNama(List<String[]> daftar, String pola) {
        Pattern p = Pattern.compile(pola);
        for (String[] d : daftar) if (p.matcher(d[1].toLowerCase(Locale.ROOT)).find()) return true;
        return false;
    }

    /** Ada kode di daftar yang diawali {@code awalan} (abaikan titik & huruf besar/kecil)? */
    static boolean adaAwalan(KlaimKoding k, String awalan) {
        String a = awalan.replace(".", "").toUpperCase(Locale.ROOT);
        for (KlaimKoding.Kode x : k.daftar) if (x.kode.replace(".", "").toUpperCase(Locale.ROOT).startsWith(a)) return true;
        return false;
    }

    private static boolean adaAwalanSalah(KlaimKoding k, String... awalan) {
        for (String a : awalan) if (adaAwalan(k, a)) return true;
        return false;
    }

    /** Ada prosedur ICD-9-CM dengan bab (2 digit depan) dalam rentang [dari, sampai]? */
    static boolean adaRentang(KlaimKoding k, int dari, int sampai) {
        for (KlaimKoding.Kode x : k.daftar) {
            String s = x.kode.trim();
            int titik = s.indexOf('.');
            String bab = titik > 0 ? s.substring(0, titik) : s.length() >= 2 ? s.substring(0, 2) : s;
            try {
                int n = Integer.parseInt(bab);
                if (n >= dari && n <= sampai) return true;
            } catch (NumberFormatException e) {
                // bukan ICD-9-CM numerik
            }
        }
        return false;
    }

    static double angka(String s) {
        return KlaimRepo.angka(s);
    }

    private static String bulat(String s) {
        double v = angka(s);
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    private List<String[]> baris(String sql, String p1) {
        return baris2(sql, p1, null);
    }

    private List<String[]> baris2(String sql, String p1, String p2) {
        List<String[]> hasil = new ArrayList<String[]>();
        for (String[] b : baris4(sql, p1, p2)) hasil.add(new String[]{b[0], b[1]});
        return hasil;
    }

    private List<String[]> baris4(String sql, String p1) {
        return baris4(sql, p1, null);
    }

    /** Hasil query sampai 5 kolom (kosong bila kurang); galat dicatat, tidak dilempar (tabel opsional antar versi). */
    private List<String[]> baris4(String sql, String p1, String p2) {
        List<String[]> hasil = new ArrayList<String[]>();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, p1);
            if (p2 != null) ps.setString(2, p2);
            try (ResultSet rs = ps.executeQuery()) {
                int n = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    String[] b = {"", "", "", "", ""};
                    for (int i = 0; i < Math.min(n, 5); i++) b[i] = rs.getString(i + 1) == null ? "" : rs.getString(i + 1);
                    hasil.add(b);
                }
            }
        } catch (SQLException e) {
            System.out.println("Notif KlaimRangkuman : " + e.getMessage());
        }
        return hasil;
    }
}
