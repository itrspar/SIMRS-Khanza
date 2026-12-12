package bridging.klaim;

import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * [juli] Urutan aksi klaim (Langkah 2–4) tanpa GUI: panggil E-Klaim lewat {@link KlaimLayanan}, lalu simpan
 * hasil ke tabel lokal lewat {@link KlaimRepo} dengan baris yang sama dengan form lama INACBGDataIDRG.
 * Dialog (konfirmasi, pilih top-up, pilih special CMG) tetap di form.
 */
public class KlaimAlur {

    private final KlaimLayanan layanan;
    private final KlaimRepo repo;
    private final KlaimSetting setting;

    public KlaimAlur(KlaimLayanan layanan, KlaimRepo repo, KlaimSetting setting) {
        this.layanan = layanan;
        this.repo = repo;
        this.setting = setting == null ? KlaimSetting.bawaan() : setting;
    }

    /** Hasil aksi: hasil panggilan terakhir + data terurai + catatan untuk petugas. */
    public static class Hasil {
        public KlaimLayanan.Hasil terakhir;
        public final List<String> catatan = new ArrayList<String>();
        // iDRG
        public String mdc = "", mdcDesc = "", drg = "", drgDesc = "", costWeight = "";
        public JSONArray topupOpsi;
        public boolean idrgValid;
        // INACBG
        public String cbg = "", cbgDesc = "";
        public double tarif, tarifDasar, tambahanBayar;
        public JSONArray specialCmgOpsi;
        public boolean inacbgValid;
        public List<String[]> specialCmg = new ArrayList<String[]>();
        // import
        public KlaimKoding dx, px;
        // cetak
        public byte[] pdf;
        // status
        public String statusKlaim = "", statusIdrg = "", statusInacbg = "", dcKemkes = "", statusBpjs = "";
        // proses cepat
        public String berhenti = "";
        public final List<String> langkahSelesai = new ArrayList<String>();

        public boolean ok() {
            return terakhir != null && terakhir.ok;
        }

        public String pesan() {
            if (terakhir == null) return "";
            String langkah = terakhir.ok ? null : namaLangkah(terakhir.metode);
            return (langkah == null ? "" : "Gagal saat: " + langkah + "\n\n") + terakhir.pesanTampil();
        }

        static Hasil dari(KlaimLayanan.Hasil h) {
            Hasil r = new Hasil();
            r.terakhir = h;
            return r;
        }
    }

    // ================================================================== Proses cepat

    /** Alasan Proses cepat berhenti sebelum selesai (selain galat E-Klaim). */
    public static final String BERHENTI_TOPUP = "topup", BERHENTI_IDRG_TIDAK_VALID = "idrg_tidak_valid",
            BERHENTI_SITB = "sitb", BERHENTI_INACBG_TIDAK_VALID = "inacbg_tidak_valid", BERHENTI_IMPORT_KOSONG = "import_kosong",
            SELESAI = "selesai";

    /**
     * Proses cepat: mulai dari tahap klaim sekarang, jalankan Grouping iDRG → Final iDRG → Import ke INACBG →
     * Grouping INACBG; <b>tidak pernah</b> Final INACBG / Final klaim / Kirim. Berhenti pada keputusan yang harus diambil
     * koder (pilihan top-up, hasil tidak valid, SITB belum valid) atau galat — hasil {@link Hasil#berhenti} +
     * {@link Hasil#langkahSelesai}. Konfirmasi final iDRG diminta form sebelum memanggil ini.
     *
     * @param dxIdrg/pxIdrg koding iDRG yang sedang diisi (dipakai bila iDRG belum final).
     */
    public Hasil prosesCepat(KlaimData d, KlaimKoding dxIdrg, KlaimKoding pxIdrg, String coder) {
        return prosesCepat(d, dxIdrg, pxIdrg, coder, false);
    }

    /**
     * @param lanjutSetelahTopup true hanya untuk kelanjutan langsung setelah koder memilih top-up pada Proses cepat yang
     *                           sama: grouping iDRG barusan dipakai, tidak diulang (grouping ulang memunculkan pilihan
     *                           top-up lagi).
     */
    public Hasil prosesCepat(KlaimData d, KlaimKoding dxIdrg, KlaimKoding pxIdrg, String coder, boolean lanjutSetelahTopup) {
        String sep = d.noSep;
        Hasil r = new Hasil();
        KlaimStatus st = repo.status(sep);
        KlaimStatus.Tahap t = st.tahap;
        // 1. grouping iDRG selalu dijalankan (perubahan Langkah 1 & coding ikut terkirim), kecuali kelanjutan setelah top-up
        if (t.ordinal() < KlaimStatus.Tahap.S2_IDRG_FINAL.ordinal()) {
            boolean pakaiGroupingAda = lanjutSetelahTopup && t == KlaimStatus.Tahap.S1_IDRG_GROUPING;
            if (!pakaiGroupingAda) {
                Hasil g = groupingIdrg(d, dxIdrg, pxIdrg);
                salinIdrg(g, r);
                r.terakhir = g.terakhir;
                r.catatan.addAll(g.catatan);
                if (!g.ok()) return r;
                r.langkahSelesai.add("Grouping iDRG: " + g.drg + " " + g.drgDesc);
                if (g.topupOpsi != null && g.topupOpsi.length() > 0) return berhenti(r, BERHENTI_TOPUP);
                if (!g.idrgValid) return berhenti(r, BERHENTI_IDRG_TIDAK_VALID);
            } else {
                r.langkahSelesai.add("Grouping iDRG + top-up terpilih");
                if (!st.idrgValid) return berhenti(r, BERHENTI_IDRG_TIDAK_VALID);
            }
            if (dxIdrg.adaTB() && !repo.sitbTervalidasi(d.noRM, sep)) return berhenti(r, BERHENTI_SITB);
            Hasil f = finalIdrg(d, dxIdrg, pxIdrg, coder);
            r.terakhir = f.terakhir;
            r.catatan.addAll(f.catatan);
            if (!f.ok()) return r;
            r.langkahSelesai.add("Final iDRG");
            t = KlaimStatus.Tahap.S2_IDRG_FINAL;
        }
        // 2. import iDRG → INACBG lalu grouping INACBG (sampai sebelum final INACBG)
        if (t.ordinal() < KlaimStatus.Tahap.S4_INACBG_FINAL.ordinal()) {
            Hasil im = importIdrg(sep);
            r.terakhir = im.terakhir;
            r.catatan.addAll(im.catatan);
            if (!im.ok()) return r;
            r.dx = im.dx;
            r.px = im.px;
            r.langkahSelesai.add("Import ke INACBG: " + im.dx.daftar.size() + " diagnosa, " + im.px.daftar.size() + " prosedur");
            if (im.dx.daftar.isEmpty()) return berhenti(r, BERHENTI_IMPORT_KOSONG);
            Hasil gi = groupingInacbg(sep, im.dx, im.px);
            r.terakhir = gi.terakhir;
            r.catatan.addAll(gi.catatan);
            r.cbg = gi.cbg; r.cbgDesc = gi.cbgDesc; r.tarif = gi.tarif; r.tarifDasar = gi.tarifDasar;
            r.tambahanBayar = gi.tambahanBayar; r.specialCmgOpsi = gi.specialCmgOpsi; r.inacbgValid = gi.inacbgValid;
            if (!gi.ok()) return r;
            r.langkahSelesai.add("Grouping INACBG: " + gi.cbg + " " + gi.cbgDesc);
            if (!gi.inacbgValid) return berhenti(r, BERHENTI_INACBG_TIDAK_VALID);
        }
        return berhenti(r, SELESAI);
    }

    /** Berhenti dengan alasan; bila belum ada panggilan E-Klaim, hasil tetap dianggap berhasil (bukan galat). */
    private static Hasil berhenti(Hasil r, String alasan) {
        r.berhenti = alasan;
        if (r.terakhir == null) r.terakhir = new KlaimLayanan.Hasil("proses_cepat", true, "200", "", null);
        return r;
    }
    private static void salinIdrg(Hasil dari, Hasil ke) {
        ke.mdc = dari.mdc; ke.mdcDesc = dari.mdcDesc; ke.drg = dari.drg; ke.drgDesc = dari.drgDesc;
        ke.costWeight = dari.costWeight; ke.topupOpsi = dari.topupOpsi; ke.idrgValid = dari.idrgValid;
    }

    /** Nama langkah yang dimengerti petugas untuk method E-Klaim; null bila tidak dikenal. */
    static String namaLangkah(String metode) {
        if (metode == null) return null;
        switch (metode) {
            case "new_claim": return "membuat klaim baru (new_claim)";
            case "set_claim_data": return "mengirim data klaim (set_claim_data)";
            case "idrg_diagnosa_set": return "mengirim diagnosa iDRG";
            case "idrg_procedure_set": return "mengirim prosedur iDRG";
            case "inacbg_diagnosa_set": return "mengirim diagnosa INACBG";
            case "inacbg_procedure_set": return "mengirim prosedur INACBG";
            case "grouper": return "grouping";
            case "idrg_grouper_final": return "final iDRG";
            case "idrg_grouper_reedit": return "edit ulang iDRG";
            case "idrg_to_inacbg_import": return "import koding iDRG ke INACBG";
            case "inacbg_grouper_final": return "final INACBG";
            case "inacbg_grouper_reedit": return "edit ulang INACBG";
            case "claim_final": return "final klaim";
            case "reedit_claim": return "edit ulang klaim";
            case "send_claim_individual": return "kirim online";
            case "send_claim": return "kirim online kolektif";
            case "get_claim_data": return "membaca status klaim (get_claim_data)";
            case "get_claim_status": return "cek status BPJS (get_claim_status)";
            case "delete_claim": return "hapus klaim (delete_claim)";
            case "sitb_validate": return "validasi SITB";
            case "sitb_invalidate": return "batal validasi SITB";
            default: return null;
        }
    }

    // ================================================================== Langkah 2: iDRG

    /** new_claim bila SEP belum tercatat; null bila sudah ada/berhasil. */
    private KlaimLayanan.Hasil pastikanKlaim(KlaimData d) {
        if (repo.adaKlaimBaru(d.noSep)) return null;
        KlaimLayanan.Hasil h = layanan.newClaim(d);
        return h.ok ? null : h;
    }

    /**
     * Tombol Grouping iDRG (BtnGrouperIDRG lama): new_claim bila perlu → set_claim_data → diagnosa/prosedur iDRG →
     * grouper iDRG stage 1. Hasil disimpan ke idrg_grouper; koding iDRG disimpan sebagai draf (form lama baru
     * menyimpan saat final). Pilihan top-up (bila ada) dikembalikan di {@link Hasil#topupOpsi}.
     */
    public Hasil groupingIdrg(KlaimData d, KlaimKoding dx, KlaimKoding px) {
        Hasil r = new Hasil();
        List<String> galat = dx.periksa();
        galat.addAll(px.periksa());
        if (!galat.isEmpty()) {
            r.terakhir = gagalLokal("grouper", galat);
            return r;
        }
        KlaimLayanan.Hasil h = pastikanKlaim(d);
        if (h != null) { r.terakhir = h; return r; }
        h = layanan.setClaimData(d);
        if (!h.ok) { r.terakhir = h; return r; }
        repo.simpanTarif(d);
        h = layanan.idrgDiagnosaSet(d.noSep, dx.teks());
        if (!h.ok) { r.terakhir = h; return r; }
        String p = px.teks();
        h = layanan.idrgProcedureSet(d.noSep, p.isEmpty() ? "#" : p);
        if (!h.ok) { r.terakhir = h; return r; }
        h = layanan.grouperIdrg1(d.noSep);
        r.terakhir = h;
        if (!h.ok) return r;
        JSONObject idrg = h.respons == null ? null : h.respons.optJSONObject("response_idrg");
        if (idrg == null) {
            r.terakhir = gagalLokal("grouper", "Respons grouper iDRG tidak memuat response_idrg.");
            return r;
        }
        bacaIdrg(r, idrg);
        repo.simpanGrouperIdrg(d.noSep, r.mdc, r.mdcDesc, r.drg, r.drgDesc);
        repo.simpanKoding(dx, d.noSep);
        repo.simpanKoding(px, d.noSep);
        r.topupOpsi = idrg.optJSONArray("topup_options");
        if ((r.topupOpsi == null || r.topupOpsi.length() == 0) && repo.adaTopup(d.noSep)) {
            // top-up lama tetap tersimpan di E-Klaim sampai direset dengan "#"
            Hasil t = topupIdrg(d.noSep, "#");
            if (!t.ok()) r.catatan.add("Top-up iDRG sebelumnya belum dapat dibatalkan: " + t.pesan());
        } else {
            repo.simpanTopup(d.noSep, new ArrayList<String[]>());
        }
        if (dx.adaTB() && !repo.sitbTervalidasi(d.noRM, d.noSep)) {
            r.catatan.add("Ada diagnosa TB (A15–A19) tetapi nomor SITB belum divalidasi. Validasi SITB sebelum final.");
        }
        return r;
    }

    /** iDRG stage 2 (top-up). "#" = batalkan top-up sebelumnya. */
    public Hasil topupIdrg(String sep, String kode) {
        KlaimLayanan.Hasil h = layanan.grouperIdrg2(sep, kode);
        Hasil r = Hasil.dari(h);
        if (!h.ok) return r;
        JSONObject idrg = h.respons == null ? null : h.respons.optJSONObject("response_idrg");
        if (idrg == null) return r;
        bacaIdrg(r, idrg);
        List<String[]> baris = new ArrayList<String[]>();
        JSONArray t = idrg.optJSONArray("topup");
        for (int i = 0; t != null && i < t.length(); i++) {
            JSONObject o = t.optJSONObject(i);
            if (o != null) baris.add(new String[]{o.optString("code", ""), o.optString("description", ""), o.optString("type", ""), o.optString("cost_weight", "")});
        }
        repo.simpanTopup(sep, baris);
        return r;
    }

    private static void bacaIdrg(Hasil r, JSONObject idrg) {
        r.mdc = idrg.optString("mdc_number", "-");
        r.mdcDesc = idrg.optString("mdc_description", "-");
        r.drg = idrg.optString("drg_code", "-");
        r.drgDesc = idrg.optString("drg_description", "-");
        r.costWeight = idrg.optString("cost_weight", "");
        r.idrgValid = !KlaimGalat.tandaTidakValid(r.mdcDesc) && !KlaimGalat.tandaTidakValid(r.drgDesc);
    }

    /** Final iDRG (kriteria 7–8): encounter SatuSehat dikirim lebih dulu (tidak memblokir), lalu idrg_grouper_final. */
    public Hasil finalIdrg(KlaimData d, KlaimKoding dx, KlaimKoding px, String coder) {
        Hasil r = new Hasil();
        String enc = encounter(d.noRawat, d.noSep);
        // sementara (permintaan RS 11 Des 2026): encounter belum ada tidak dimunculkan sebagai notifikasi,
        // agar Final iDRG / Proses cepat tidak terganggu; status tetap terlihat di panel form
        if (!enc.isEmpty() && !PESAN_TANPA_ENCOUNTER.equals(enc)) r.catatan.add(enc);
        r.terakhir = layanan.idrgGrouperFinal(d.noSep);
        if (r.ok()) {
            repo.simpanFinalIdrg(d.noSep, coder);
            repo.simpanKoding(dx, d.noSep);
            repo.simpanKoding(px, d.noSep);
        }
        return r;
    }

    /** Edit ulang iDRG (kriteria 11): seluruh hasil INACBG lokal ikut dihapus, sama dengan form lama. */
    public Hasil editUlangIdrg(String sep) {
        Hasil r = Hasil.dari(layanan.idrgGrouperReedit(sep));
        if (r.ok()) repo.hapusSetelahEditUlangIdrg(sep);
        return r;
    }

    // ================================================================== SITB

    /** sitb_validate. Klaim wajib sudah ada di E-Klaim (dibuat saat grouping iDRG). */
    public Hasil validasiSitb(KlaimData d, String noSitb) {
        if (!repo.adaKlaimBaru(d.noSep)) {
            return Hasil.dari(gagalLokal("sitb_validate", "Klaim belum dikirim ke E-Klaim. Jalankan Grouping iDRG lebih dahulu, lalu validasi SITB."));
        }
        if (noSitb == null || noSitb.trim().isEmpty()) return Hasil.dari(gagalLokal("sitb_validate", "Nomor SITB belum diisi."));
        KlaimLayanan.Hasil h = layanan.sitbValidate(d.noSep, noSitb.trim());
        Hasil r = Hasil.dari(h);
        if (!h.ok) return r;
        JSONObject res = h.data();
        if ("VALID".equalsIgnoreCase(res.optString("status", ""))) {
            repo.simpanSitb(d.noRM, d.noSep, noSitb);
        } else {
            r.terakhir = new KlaimLayanan.Hasil("sitb_validate", false, "SITB", res.optString("detail", "Nomor SITB tidak valid."), h.respons);
        }
        return r;
    }

    public Hasil batalSitb(KlaimData d) {
        Hasil r = Hasil.dari(layanan.sitbInvalidate(d.noSep));
        if (r.ok()) repo.hapusSitb(d.noRM, d.noSep);
        return r;
    }

    // ================================================================== Langkah 3: INACBG

    /** idrg_to_inacbg_import (kriteria 13–14): kode tidak berlaku dilewati & dilaporkan. Hasil disimpan seperti form lama. */
    public Hasil importIdrg(String sep) {
        KlaimLayanan.Hasil h = layanan.idrgToInacbgImport(sep);
        Hasil r = Hasil.dari(h);
        r.dx = new KlaimKoding(true, false);
        r.px = new KlaimKoding(false, false);
        if (!h.ok || h.respons == null) return r;
        JSONObject data = h.respons.optJSONObject("data");
        if (data == null) return r;
        uraiImport(data.optJSONObject("diagnosa"), r.dx, "DIAGNOSA", r.catatan);
        uraiImport(data.optJSONObject("procedure"), r.px, "PROSEDUR", r.catatan);
        repo.simpanKoding(r.dx, sep);
        repo.simpanKoding(r.px, sep);
        return r;
    }

    private static void uraiImport(JSONObject o, KlaimKoding k, String jenis, List<String> catatan) {
        JSONArray ex = o == null ? null : o.optJSONArray("expanded");
        for (int i = 0; ex != null && i < ex.length(); i++) {
            JSONObject x = ex.optJSONObject(i);
            if (x == null) continue;
            String kode = x.optString("code", ""), nama = x.optString("display", "");
            if ("0".equals(x.optString("validcode", "1"))) {
                catatan.add(jenis + " " + kode + " " + nama + " (IM tidak berlaku) — tidak diimpor.");
                continue;
            }
            k.tambah(new KlaimKoding.Kode(kode, nama));
        }
    }

    /** Grouping INACBG stage 1 (BtnGrouperINA lama): prosedur → diagnosa → grouper. */
    public Hasil groupingInacbg(String sep, KlaimKoding dx, KlaimKoding px) {
        Hasil r = new Hasil();
        List<String> galat = dx.periksa();
        if (!galat.isEmpty()) {
            r.terakhir = gagalLokal("grouper", galat);
            return r;
        }
        KlaimLayanan.Hasil h = layanan.inacbgProcedureSet(sep, px.teks());
        if (!h.ok) { r.terakhir = h; return r; }
        h = layanan.inacbgDiagnosaSet(sep, dx.teks());
        if (!h.ok) { r.terakhir = h; return r; }
        h = layanan.grouperInacbg1(sep);
        r.terakhir = h;
        if (!h.ok) return r;
        JSONObject ina = h.respons == null ? null : h.respons.optJSONObject("response_inacbg");
        if (ina == null) {
            r.terakhir = gagalLokal("grouper", "Respons grouper INACBG tidak memuat response_inacbg.");
            return r;
        }
        JSONObject cbg = ina.optJSONObject("cbg");
        r.cbg = cbg == null ? "" : cbg.optString("code", "");
        r.cbgDesc = cbg == null ? "" : cbg.optString("description", "");
        r.tambahanBayar = ina.optDouble("add_payment_amt", 0);
        if (ina.has("tariff")) {
            r.tarif = ina.optDouble("tariff", 0);
            r.tarifDasar = r.tarif;
            r.inacbgValid = !KlaimGalat.tandaTidakValidInacbg(r.cbgDesc);
            repo.simpanStage1(sep, r.cbg, r.cbgDesc, String.valueOf(r.tarif));
        } else {
            r.inacbgValid = false;
            r.catatan.add("Grouper INACBG tidak menghasilkan tarif (" + r.cbg + " " + r.cbgDesc + ").");
        }
        repo.simpanKoding(dx, sep);
        repo.simpanKoding(px, sep);
        r.specialCmgOpsi = h.respons.optJSONArray("special_cmg_option");
        return r;
    }

    /** Grouping INACBG stage 2 dengan special CMG terpilih (kode dipisah '#'; kosong = tanpa CMG). */
    public Hasil specialCmg(String sep, String kode, java.util.Map<String, String> deskripsiPerKode) {
        KlaimLayanan.Hasil h = layanan.grouperInacbg2(sep, kode == null ? "" : kode);
        Hasil r = Hasil.dari(h);
        if (!h.ok || h.respons == null) return r;
        JSONObject ina = h.respons.optJSONObject("response_inacbg");
        if (ina == null) return r;
        JSONArray cmg = ina.optJSONArray("special_cmg");
        for (int i = 0; cmg != null && i < cmg.length(); i++) {
            JSONObject o = cmg.optJSONObject(i);
            if (o == null) continue;
            String c = o.optString("code", "");
            String desk = deskripsiPerKode != null && deskripsiPerKode.containsKey(c) ? deskripsiPerKode.get(c) : c + " : " + o.optString("description", "");
            r.specialCmg.add(new String[]{c, desk, String.valueOf(o.optDouble("tariff", 0)), o.optString("type", "")});
        }
        repo.simpanStage2(sep, r.specialCmg);
        r.tarifDasar = ina.optDouble("base_tariff", 0);
        r.tarif = ina.optDouble("tariff", 0);
        return r;
    }

    /** Final INACBG (kriteria 16–17); diagnosa SIMRS disinkronkan bila pengaturan sinkron_diagnosa_simrs = 1. */
    public Hasil finalInacbg(KlaimData d, KlaimKoding dx, KlaimKoding px, KlaimKoding pxIdrg, String pembayar, String biaya, String coder) {
        Hasil r = Hasil.dari(layanan.inacbgGrouperFinal(d.noSep));
        if (!r.ok()) return r;
        repo.simpanFinalInacbg(d.noSep, pembayar, biaya, coder);
        if (setting.aktif(KlaimSetting.SINKRON_DIAGNOSA)) {
            repo.sinkronDiagnosaSimrs(d.noRawat, "1".equals(d.jenisRawat), dx, px, pxIdrg);
            r.catatan.add("Diagnosa & prosedur SIMRS kunjungan ini diperbarui dari koding INACBG.");
        }
        return r;
    }

    public Hasil editUlangInacbg(String sep) {
        Hasil r = Hasil.dari(layanan.inacbgGrouperReedit(sep));
        if (r.ok()) repo.hapusFinalInacbg(sep);
        return r;
    }

    // ================================================================== Langkah 4: klaim

    public Hasil finalKlaim(KlaimData d, String coder) {
        if (setting.aktif(KlaimSetting.WAJIB_ENCOUNTER) && !repo.adaEncounter(d.noRawat)) {
            return Hasil.dari(gagalLokal("claim_final", "Encounter SatuSehat kunjungan ini belum ada; pengaturan mewajibkan encounter sebelum final klaim."));
        }
        Hasil r = Hasil.dari(layanan.claimFinal(d.noSep, coder));
        if (r.ok()) repo.simpanFinalKlaim(d.noSep);
        return r;
    }

    public Hasil editUlangKlaim(String sep) {
        Hasil r = Hasil.dari(layanan.reeditClaim(sep));
        if (r.ok()) repo.hapusFinalKlaim(sep);
        return r;
    }

    public Hasil kirimOnline(String sep) {
        return kirimOnline(sep, "");
    }

    public Hasil kirimOnline(String sep, String petugas) {
        KlaimLayanan.Hasil h = layanan.sendClaimIndividual(sep);
        if (h.ok) repo.log(sep, petugas, AKSI_KIRIM_ONLINE, "OK");
        return Hasil.dari(h);
    }

    /** Aksi jejak kirim online; daftar kerja menganggap SEP terkirim bila ada log aksi ini dengan rincian "OK". */
    public static final String AKSI_KIRIM_ONLINE = "Kirim online";
    /** Aksi jejak status verifikasi BPJS dari get_claim_status / get_claim_data. */
    public static final String AKSI_STATUS_BPJS = "Status BPJS";

    /** Hapus klaim di E-Klaim (delete_claim) dan bersihkan data klaim lokal untuk SEP ini. */
    public Hasil hapusKlaim(String sep, String coderNik, String petugas) {
        KlaimLayanan.Hasil h = layanan.deleteClaim(sep, coderNik);
        if (h.ok || "E2004".equals(h.kode)) {
            repo.hapusSemuaLokalKlaim(sep);
            repo.log(sep, petugas, "Hapus klaim", h.ok ? "OK" : "Lokal (E2004)");
            Hasil r = new Hasil();
            r.terakhir = new KlaimLayanan.Hasil("delete_claim", true, h.ok ? "200" : h.kode,
                    h.ok ? "Klaim berhasil dihapus di E-Klaim dan data lokal dibersihkan."
                         : "Klaim tidak ada di E-Klaim (E2004); data klaim lokal dibersihkan.", h.respons);
            return r;
        }
        return Hasil.dari(h);
    }

    /** Cek status klaim di BPJS (get_claim_status). */
    public Hasil cekStatusBpjs(String sep, String petugas) {
        KlaimLayanan.Hasil h = layanan.getClaimStatus(sep);
        Hasil r = Hasil.dari(h);
        if (!h.ok) return r;
        JSONObject data = h.data();
        String st = ambil(data, "status_cd");
        if (st.isEmpty()) st = ambil(data, "bpjs_klaim_status_cd");
        if (st.isEmpty()) st = ambil(data, "klaim_status_cd");
        String msg = ambil(data, "message");
        r.statusBpjs = st + (msg.isEmpty() ? "" : " (" + msg + ")");
        if (!r.statusBpjs.trim().isEmpty()) {
            repo.log(sep, petugas, AKSI_STATUS_BPJS, r.statusBpjs.trim());
        }
        return r;
    }

    /** Hasil kirim kolektif: hasil panggilan + status per SEP {sep, tgl_pulang, kemkes, bpjs}. */
    public static final class HasilKolektif {
        public KlaimLayanan.Hasil terakhir;
        public final List<String[]> baris = new ArrayList<String[]>();
        public int terkirim;

        public boolean ok() {
            return terakhir != null && terakhir.ok;
        }
    }

    /**
     * send_claim (kolektif): E-Klaim mengirim SEMUA klaim final pada rentang tanggal itu, termasuk yang difinalkan di
     * luar form ini. SEP yang kemkes_dc_status = sent dicatat sebagai terkirim (log aksi {@link #AKSI_KIRIM_ONLINE}).
     */
    public HasilKolektif kirimKolektif(String dari, String sampai, String jenisRawat, String jenisTanggal, String petugas) {
        HasilKolektif r = new HasilKolektif();
        r.terakhir = layanan.sendClaim(dari, sampai, jenisRawat, jenisTanggal);
        if (!r.terakhir.ok) return r;
        JSONArray data = r.terakhir.data().optJSONArray("data");
        if (data == null && r.terakhir.respons != null) data = r.terakhir.respons.optJSONArray("response");
        for (int i = 0; data != null && i < data.length(); i++) {
            JSONObject o = data.optJSONObject(i);
            if (o == null) continue;
            String sep = ambil(o, "SEP"), kemkes = ambil(o, "kemkes_dc_status"), bpjs = ambil(o, "bpjs_dc_status");
            if (sep.isEmpty()) sep = ambil(o, "nomor_sep");
            r.baris.add(new String[]{sep, ambil(o, "tgl_pulang"), kemkes, bpjs});
            if ("sent".equalsIgnoreCase(kemkes) && !sep.isEmpty()) {
                r.terkirim++;
                repo.log(sep, petugas, AKSI_KIRIM_ONLINE, "OK");
            }
        }
        repo.log("", petugas, "Kirim kolektif", dari + " s.d. " + sampai + " rawat=" + jenisRawat + " tgl=" + jenisTanggal
                + " : " + r.baris.size() + " SEP, terkirim " + r.terkirim);
        return r;
    }

    /** Nilai kunci tanpa membedakan huruf besar/kecil (manual menulis "kemkes_dc_Status"). */
    private static String ambil(JSONObject o, String kunci) {
        java.util.Iterator<?> it = o.keys();
        while (it.hasNext()) {
            String k = String.valueOf(it.next());
            if (k.equalsIgnoreCase(kunci)) return o.optString(k, "").trim();
        }
        return "";
    }

    /** claim_print: PDF base64 di "data". */
    public Hasil cetak(String sep) {
        KlaimLayanan.Hasil h = layanan.claimPrint(sep);
        Hasil r = Hasil.dari(h);
        if (h.ok && h.respons != null && h.respons.has("data")) {
            try {
                r.pdf = java.util.Base64.getMimeDecoder().decode(h.respons.optString("data", ""));
            } catch (IllegalArgumentException e) {
                r.terakhir = gagalLokal("claim_print", "Data PDF dari E-Klaim tidak dapat dibaca.");
            }
        }
        return r;
    }

    /**
     * Sinkron status (CekStatus lama): get_claim_data; bila lokal final tetapi server sudah di-edit ulang,
     * tabel lokal disesuaikan.
     */
    public Hasil sinkronStatus(String sep) {
        KlaimLayanan.Hasil h = layanan.getClaimData(sep);
        Hasil r = Hasil.dari(h);
        if (!h.ok) return r;
        JSONObject data = h.data().optJSONObject("data");
        if (data == null) {
            r.terakhir = gagalLokal("get_claim_data", "Data klaim dari E-Klaim kosong.");
            return r;
        }
        r.statusKlaim = data.optString("klaim_status_cd", "");
        r.dcKemkes = ambil(data, "kemenkes_dc_status_cd");
        if (r.dcKemkes.isEmpty()) r.dcKemkes = ambil(data, "kemkes_dc_status");
        r.statusBpjs = ambil(data, "bpjs_klaim_status_cd");
        if (r.statusBpjs.isEmpty()) r.statusBpjs = ambil(data, "bpjs_dc_status");
        if ("sent".equalsIgnoreCase(r.dcKemkes) && !"OK".equalsIgnoreCase(repo.logTerakhir(sep, AKSI_KIRIM_ONLINE))) {
            repo.log(sep, "", AKSI_KIRIM_ONLINE, "OK");
        }
        if (!r.statusBpjs.isEmpty()) repo.log(sep, "", AKSI_STATUS_BPJS, r.statusBpjs);
        JSONObject g = data.optJSONObject("grouper");
        JSONObject ri = g == null ? null : g.optJSONObject("response_idrg");
        JSONObject rc = g == null ? null : g.optJSONObject("response_inacbg");
        r.statusIdrg = ri == null ? "" : ri.optString("status_cd", "");
        r.statusInacbg = rc == null ? "" : rc.optString("status_cd", "");
        KlaimStatus lokal = repo.status(sep);
        boolean berubah = false;
        if (lokal.tahap == KlaimStatus.Tahap.S5_KLAIM_FINAL && !"final".equalsIgnoreCase(r.statusKlaim)) {
            repo.hapusFinalKlaim(sep);
            berubah = true;
        }
        if (lokal.tahap.ordinal() >= KlaimStatus.Tahap.S4_INACBG_FINAL.ordinal() && !"final".equalsIgnoreCase(r.statusInacbg)) {
            repo.hapusFinalInacbg(sep);
            berubah = true;
        }
        if (lokal.tahap.ordinal() >= KlaimStatus.Tahap.S2_IDRG_FINAL.ordinal() && !"final".equalsIgnoreCase(r.statusIdrg)) {
            repo.hapusFinalIdrgSaja(sep);
            berubah = true;
        }
        if (berubah && rc == null) repo.hapusStage1(sep);
        if (berubah) r.catatan.add("Status di E-Klaim berbeda (klaim sudah di-edit ulang di E-Klaim); data lokal disesuaikan.");
        return r;
    }

    public static final String PESAN_TANPA_ENCOUNTER = "Encounter SatuSehat belum ada untuk kunjungan ini.";

    /** satusehat_encounter_set; mengembalikan ringkasan untuk ditampilkan ("" bila tidak ada yang perlu disampaikan). */
    public String encounter(String noRawat, String sep) {
        if (!repo.adaKlaimBaru(sep)) return "";
        List<String> enc = repo.encounters(noRawat);
        KlaimLayanan.Hasil h = layanan.satusehatEncounterSet(sep, enc);
        if (!h.ok) {
            return "TANPA_ENCOUNTER".equals(h.kode) ? PESAN_TANPA_ENCOUNTER : "Encounter SatuSehat: " + h.pesanTampil();
        }
        int valid = 0, tidak = 0;
        JSONArray data = h.respons == null ? null : h.respons.optJSONArray("data");
        for (int i = 0; data != null && i < data.length(); i++) {
            JSONObject o = data.optJSONObject(i);
            if (o != null && o.optBoolean("valid", false)) valid++;
            else tidak++;
        }
        repo.catatEncounter(sep, enc);
        return tidak > 0 ? "Encounter SatuSehat: " + valid + " valid, " + tidak + " tidak valid." : "";
    }

    // ================================================================== bantu

    private static KlaimLayanan.Hasil gagalLokal(String metode, String pesan) {
        return new KlaimLayanan.Hasil(metode, false, "VALIDASI", pesan, null);
    }

    private static KlaimLayanan.Hasil gagalLokal(String metode, List<String> pesan) {
        StringBuilder sb = new StringBuilder();
        for (String p : pesan) sb.append("- ").append(p).append('\n');
        return gagalLokal(metode, sb.toString().trim());
    }
}
