package bridging.klaim;

/**
 * [juli] Mesin status klaim S0–S5 (RANCANGAN_FORM_KLAIM_IDRG.md §5), setara {@code tombolinacbg()} form lama,
 * dihitung dari tabel lokal. Menentukan langkah aktif & aksi yang boleh tampil (kriteria Kemenkes 5–24).
 *
 * Perbedaan disengaja dengan form lama:
 * <ul>
 *   <li>Pemeriksaan "tidak valid" hasil INACBG memakai seluruh kata kunci pada deskripsi INACBG
 *       (form lama keliru memakai deskripsi iDRG untuk sebagian kata kunci).</li>
 *   <li>Klaim final (inacbg_grouping_final) selalu S5 walau tidak punya baris idrg_grouper (klaim era sebelum iDRG);
 *       form lama menampilkannya sebagai "belum grouping iDRG" sehingga tombol grouping muncul pada klaim final.</li>
 * </ul>
 */
public final class KlaimStatus {

    public enum Tahap {
        S0_BELUM_GROUPING_IDRG(2, "Belum grouping iDRG"),
        S1_IDRG_GROUPING(2, "iDRG sudah grouping, belum final"),
        S2_IDRG_FINAL(3, "iDRG final, belum grouping INACBG"),
        S3_INACBG_GROUPING(3, "INACBG sudah grouping, belum final"),
        S4_INACBG_FINAL(4, "INACBG final, klaim belum final"),
        S5_KLAIM_FINAL(4, "Klaim final");

        public final int langkah;
        public final String label;

        Tahap(int langkah, String label) {
            this.langkah = langkah;
            this.label = label;
        }
    }

    public final Tahap tahap;
    /** Hasil grouping iDRG valid (bukan ungroupable/error) — syarat tombol Final iDRG (kriteria 7–8). */
    public final boolean idrgValid;
    /** Hasil grouping INACBG valid — syarat tombol Final INACBG (kriteria 16–17). */
    public final boolean inacbgValid;
    public final String deskripsiIdrg;
    public final String deskripsiInacbg;

    public KlaimStatus(boolean adaGrouperIdrg, boolean adaFinalIdrg, boolean adaStage1Inacbg,
                       boolean adaFinalInacbg, boolean adaFinalKlaim,
                       String deskripsiIdrg, String deskripsiInacbg) {
        this.deskripsiIdrg = deskripsiIdrg == null ? "" : deskripsiIdrg;
        this.deskripsiInacbg = deskripsiInacbg == null ? "" : deskripsiInacbg;
        this.idrgValid = adaGrouperIdrg && !KlaimGalat.tandaTidakValid(this.deskripsiIdrg);
        this.inacbgValid = adaStage1Inacbg && !KlaimGalat.tandaTidakValidInacbg(this.deskripsiInacbg);
        // urutan pemeriksaan sama dengan tombolinacbg(): final klaim mengalahkan yang lain
        if (adaFinalKlaim) {
            tahap = Tahap.S5_KLAIM_FINAL;
        } else if (!adaGrouperIdrg) {
            tahap = Tahap.S0_BELUM_GROUPING_IDRG;
        } else if (!adaFinalIdrg) {
            tahap = Tahap.S1_IDRG_GROUPING;
        } else if (!adaStage1Inacbg) {
            tahap = Tahap.S2_IDRG_FINAL;
        } else if (!adaFinalInacbg) {
            tahap = Tahap.S3_INACBG_GROUPING;
        } else {
            tahap = Tahap.S4_INACBG_FINAL;
        }
    }

    // ---- aksi yang boleh tampil (sama dengan visibilitas tombol form lama) ----

    public boolean bolehGroupingIdrg()   { return tahap == Tahap.S0_BELUM_GROUPING_IDRG || tahap == Tahap.S1_IDRG_GROUPING; }
    public boolean bolehFinalIdrg()      { return tahap == Tahap.S1_IDRG_GROUPING && idrgValid; }
    public boolean bolehEditUlangIdrg()  { return tahap == Tahap.S2_IDRG_FINAL || tahap == Tahap.S3_INACBG_GROUPING || tahap == Tahap.S4_INACBG_FINAL; }
    public boolean bolehImport()         { return tahap == Tahap.S2_IDRG_FINAL || tahap == Tahap.S3_INACBG_GROUPING; }
    public boolean bolehGroupingInacbg() { return tahap == Tahap.S2_IDRG_FINAL || tahap == Tahap.S3_INACBG_GROUPING; }
    public boolean bolehFinalInacbg()    { return tahap == Tahap.S3_INACBG_GROUPING && inacbgValid; }
    public boolean bolehEditUlangInacbg(){ return tahap == Tahap.S4_INACBG_FINAL; }
    public boolean bolehFinalKlaim()     { return tahap == Tahap.S4_INACBG_FINAL; }
    public boolean bolehKirim()          { return tahap == Tahap.S5_KLAIM_FINAL; }
    public boolean bolehCetak()          { return tahap == Tahap.S5_KLAIM_FINAL; }
    public boolean bolehEditKlaim()      { return tahap == Tahap.S5_KLAIM_FINAL; }

    /** Data klaim & coding iDRG hanya-baca setelah iDRG final (kriteria 10). */
    public boolean dataKlaimTerkunci()   { return tahap.ordinal() >= Tahap.S2_IDRG_FINAL.ordinal(); }
    /** Coding INACBG hanya-baca setelah INACBG final. */
    public boolean codingInacbgTerkunci(){ return tahap.ordinal() >= Tahap.S4_INACBG_FINAL.ordinal(); }
    /** Langkah INACBG hanya dibuka setelah iDRG final (kriteria 5, 12). */
    public boolean langkahInacbgTerbuka(){ return tahap.ordinal() >= Tahap.S2_IDRG_FINAL.ordinal(); }

    @Override
    public String toString() {
        return tahap.name() + " (idrgValid=" + idrgValid + ", inacbgValid=" + inacbgValid + ")";
    }
}
