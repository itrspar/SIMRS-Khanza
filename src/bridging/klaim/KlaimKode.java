package bridging.klaim;

/**
 * [juli] Daftar pilihan kode E-Klaim 5.10.x untuk form klaim (format "kode : label").
 * COB disalin apa adanya dari form lama INACBGDataIDRG.
 */
public final class KlaimKode {

    private KlaimKode() {}

    public static final String[] JAMINAN = {
        "3 : JKN", "71 : JAMINAN COVID-19", "72 : JAMINAN KIPI", "73 : JAMINAN BAYI BARU LAHIR",
        "74 : JAMINAN PERPANJANGAN MASA RAWAT", "75 : JAMINAN CO-INSIDENSE", "76 : JAMPERSAL",
        "77 : JAMINAN PEMULIHAN KESEHATAN PRIORITAS"
    };

    /** payor_cd per payor_id (sama dengan switch jaminan di setdataklaim lama). */
    public static String payorCd(String payorId) {
        switch (payorId == null ? "" : payorId.trim()) {
            case "71": return "COVID-19";
            case "72": return "KIPI";
            case "73": return "BBL";
            case "74": return "PMR";
            case "75": return "CO-INS";
            case "76": return "JPS";
            case "77": return "JPKP";
            default: return "JKN";
        }
    }

    public static final String[] COB = { "# : TIDAK COB", "0001 : MANDIRI INHEALTH", "0005 : ASURANSI SINAR MAS", "0006 : ASURANSI TUGU MANDIRI", "0007 : ASURANSI MITRA MAPARYA", "0008 : ASURANSI AXA MANDIRI FINANSIAL SERVICE", "0009 : ASURANSI AXA FINANSIAL INDONESIA", "0010 : LIPPO GENERAL INSURANCE", "0011 : ARTHAGRAHA GENERAL INSURANSE", "0012 : TUGU PRATAMA INDONESIA", "0013 : ASURANSI BINA DANA ARTA", "0014 : ASURANSI JIWA SINAR MAS MSIG", "0015 : AVRIST ASSURANCE", "0016 : ASURANSI JIWA SRAYA", "0017 : ASURANSI JIWA CENTRAL ASIA RAYA", "0018 : ASURANSI TAKAFUL KELUARGA", "0019 : ASURANSI JIWA GENERALI INDONESIA", "0020 : ASURANSI ASTRA BUANA", "0021 : ASURANSI UMUM MEGA", "0022 : ASURANSI MULTI ARTHA GUNA", "0023 : ASURANSI AIA INDONESIA", "0024 : ASURANSI JIWA EQUITY LIFE INDONESIA", "0025 : ASURANSI JIWA RECAPITAL", "0026 : GREAT EASTERN LIFE INDONESIA", "0027 : ASURANSI ADISARANA WANAARTHA", "0028 : ASURANSI JIWA BRINGIN JIWA SEJAHTERA", "0029 : BOSOWA ASURANSI", "0030 : MNC LIFE ASSURANCE", "0031 : ASURANSI AVIVA INDONESIA", "0032 : ASURANSI CENTRAL ASIA RAYA", "0033 : ASURANSI ALLIANZ LIFE INDONESIA", "0034 : ASURANSI BINTANG", "0035 : TOKIO MARINE LIFE INSURANCE INDONESIA", "0036 : MALACCA TRUST WUWUNGAN", "0037 : ASURANSI JASA INDONESIA", "0038 : ASURANSI JIWA MANULIFE INDONESIA", "0039 : ASURANSI BANGUN ASKRIDA", "0040 : ASURANSI JIWA SEQUIS FINANCIAL", "0041 : ASURANSI AXA INDONESIA", "0042 : BNI LIFE", "0043 : ACE LIFE INSURANCE", "0044 : CITRA INTERNATIONAL UNDERWRITERS", "0045 : ASURANSI RELIANCE INDONESIA", "0046 : HANWHA LIFE INSURANCE INDONESIA", "0047 : ASURANSI DAYIN MITRA", "0048 : ASURANSI ADIRA DINAMIKA", "0049 : PAN PASIFIC INSURANCE", "0050 : ASURANSI SAMSUNG TUGU", "0051 : ASURANSI UMUM BUMI PUTERA MUDA 1967", "0052 : ASURANSI JIWA KRESNA", "0053 : ASURANSI RAMAYANA", "0054 : VICTORIA INSURANCE", "0055 : ASURANSI JIWA BERSAMA BUMIPUTERA 1912", "0056 : FWD LIFE INDONESIA", "0057 : ASURANSI TAKAFUL KELUARGA", "0058 : ASURANSI TUGU KRESNA PRATAMA", "0059 : SOMPO INSURANCE" };

    public static final String[] JENIS_RAWAT = {"1 : Rawat inap", "2 : Rawat jalan"};

    public static final String[] KELAS = {"1 : Kelas 1", "2 : Kelas 2", "3 : Kelas 3"};

    public static final String[] CARA_MASUK = {
        "gp : Rujukan FKTP", "hosp-trans : Rujukan FKRTL", "mp : Rujukan Spesialis", "outp : Dari Rawat Jalan",
        "inp : Dari Rawat Inap", "emd : Dari Rawat Darurat", "born : Lahir di RS", "nursing : Rujukan Panti Jompo",
        "psych : Rujukan dari RS Jiwa", "rehab : Rujukan Fasilitas Rehab", "other : Lain-lain"
    };

    public static final String[] STATUS_PULANG = {
        "1 : Atas persetujuan dokter", "2 : Dirujuk", "3 : Atas permintaan sendiri", "4 : Meninggal", "5 : Lain-lain"
    };

    /** vvip tidak berlaku sejak 24 Jan 2024 (KMK 3/2023) — tidak ditawarkan. */
    public static final String[] NAIK_KELAS = {"kelas_1 : Kelas 1", "kelas_2 : Kelas 2", "vip : Di atas kelas 1 (VIP)"};

    public static final String[] PEMBAYAR = {"peserta : Peserta", "pemberi_kerja : Pemberi kerja", "asuransi_tambahan : Asuransi tambahan"};

    public static final String[] DIALIZER = {"0 : Multiple use", "1 : Single use"};

    public static final String[] ONSET = {" : (pilih)", "spontan : Spontan", "induksi : Induksi", "non_spontan_non_induksi : Non spontan non induksi"};

    public static final String[] YA_TIDAK = {" : (tidak dikirim)", "0 : Tidak", "1 : Ya"};

    public static final String[] BAYI_STATUS = {" : (pilih)", "1 : Tanpa kelainan", "2 : Dengan kelainan"};

    public static final String[] NOMOR_KARTU_T = {
        " : (tidak dikirim)", "nik : NIK", "kitas : KITAS/KITAP", "paspor : Paspor", "kartu_jkn : Kartu JKN", "kk : Kartu keluarga",
        "unhcr : Dokumen UNHCR", "kelurahan : Dokumen kelurahan", "dinsos : Dokumen Dinsos", "dinkes : Dokumen Dinkes",
        "sjp : Surat Jaminan Perawatan", "lainnya : Lainnya"
    };

    /** Kode di depan " : ". */
    public static String kode(Object item) {
        if (item == null) return "";
        String s = item.toString();
        int i = s.indexOf(" : ");
        return (i < 0 ? s : s.substring(0, i)).trim();
    }

    /** Indeks item yang kodenya sama; -1 bila tidak ada. */
    public static int cari(String[] daftar, String kode) {
        String k = kode == null ? "" : kode.trim();
        for (int i = 0; i < daftar.length; i++) if (kode(daftar[i]).equals(k)) return i;
        return -1;
    }
}
