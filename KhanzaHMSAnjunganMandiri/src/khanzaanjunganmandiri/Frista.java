package khanzaanjunganmandiri;

import AESsecurity.EnkripsiAES;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Integrasi verifikasi wajah dengan aplikasi Frista (BPJS Kesehatan). Frista tidak punya antarmuka untuk
 * program lain, jadi kiosk mengendalikan jendelanya lewat satu proses PowerShell (frista.ps1):
 * menjaga Frista tetap berjalan dan login (pengawas), lalu pada check-in mengisi No. BPJS/NIK dan
 * menunggu pasien menekan "Ambil Foto". Hasil dibaca dari kotak dialog yang dimunculkan Frista; teksnya
 * dicatat di log supaya kata kunci sukses/gagal bisa dikalibrasi lewat pengaturan.
 * Username dan password Frista dibaca dari setting/database.xml (FRISTAUSER, FRISTAPASS, terenkripsi seperti
 * kunci lain), didekripsi hanya di memori, dan tidak pernah dicatat.
 * Memerlukan sesi desktop yang aktif (mengetik lewat keyboard virtual); tidak bisa dari Windows Service.
 */
public final class Frista {

    /** NOMOR_SALAH: Frista tidak menemukan nomor itu (FRISTAKATASTOP), jadi mengulang foto tidak menolong. */
    public enum Status { SUKSES, GAGAL, TIDAK_PASTI, WAKTU_HABIS, TIDAK_SIAP, NOMOR_SALAH }

    public static final class Hasil {
        public final Status status;
        public final String pesan;
        /** Jumlah kali pasien mengambil foto (1 sampai FRISTACOBA). */
        public final int percobaan;

        Hasil(Status status, String pesan) {
            this(status, pesan, 1);
        }

        Hasil(Status status, String pesan, int percobaan) {
            this.status = status;
            this.pesan = pesan;
            this.percobaan = percobaan;
        }
    }

    /** Nama proses tanpa .exe; bisa diubah lewat FRISTAPROSES (dipakai pengujian dengan program tiruan). */
    private static final String PROSES = Pengaturan.get("FRISTAPROSES", "frista");
    private static final ExecutorService PEMBACA = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "frista-pembaca");
        t.setDaemon(true);
        return t;
    });

    private static Process ps;
    private static BufferedWriter masuk;
    private static BufferedReader keluar;
    private static Thread pengawas;
    private static volatile boolean siap = false;
    private static volatile boolean sibuk = false;
    private static volatile String alasan = "";

    private Frista() {}

    public static boolean aktif() {
        return Pengaturan.aktif("FRISTA", false);
    }

    /** true bila Frista sudah login dan jendela utamanya tampil. */
    public static boolean siap() {
        return siap;
    }

    public static String alasanTidakSiap() {
        return alasan;
    }

    // ---- riwayat kejadian (di memori, sejak aplikasi dijalankan) dan uji oleh petugas IT ----

    /** Satu kejadian verifikasi/uji. Tidak menyimpan nama pasien; pesan hanya untuk hasil selain SUKSES. */
    public static final class Kejadian {
        public final long waktu;
        public final String jenis;
        public final Status status;
        public final String ringkas;
        public final int percobaan;
        public final long ms;

        Kejadian(String jenis, Status status, String ringkas, int percobaan, long ms) {
            this(System.currentTimeMillis(), jenis, status, ringkas, percobaan, ms);
        }

        Kejadian(long waktu, String jenis, Status status, String ringkas, int percobaan, long ms) {
            this.waktu = waktu;
            this.jenis = jenis;
            this.status = status;
            this.ringkas = ringkas;
            this.percobaan = percobaan;
            this.ms = ms;
        }
    }

    private static final java.util.ArrayDeque<Kejadian> RIWAYAT = new java.util.ArrayDeque<>();

    /** Mencatat hasil verifikasi pasien atau uji petugas ke riwayat (30 terakhir). */
    public static void catat(String jenis, Hasil h, long ms) {
        String ringkas = "";
        if (h.status != Status.SUKSES && h.pesan != null) {
            ringkas = h.pesan.replaceAll("\\s+", " ").trim();
            if (ringkas.length() > 90) {
                ringkas = ringkas.substring(0, 90) + "...";
            }
        }
        Kejadian k = new Kejadian(jenis, h.status, ringkas, h.percobaan, ms);
        synchronized (RIWAYAT) {
            muatRiwayatLama();
            RIWAYAT.addFirst(k);
            while (RIWAYAT.size() > 30) {
                RIWAYAT.removeLast();
            }
        }
        tulisLog(k);
    }

    /** Kejadian terbaru lebih dulu. */
    public static List<Kejadian> riwayat() {
        synchronized (RIWAYAT) {
            muatRiwayatLama();
            return new ArrayList<>(RIWAYAT);
        }
    }

    // ---- log berkas: log/verifikasi_wajah_yyyy-MM-dd.csv (FRISTALOG=yes, disimpan FRISTALOGHARI hari, bawaan 90) ----

    private static final File FOLDER_LOG = new File("log");
    private static final String AWALAN_LOG = "verifikasi_wajah_";
    private static boolean riwayatDimuat = false;

    private static File berkasLog(long waktu) {
        return new File(FOLDER_LOG, AWALAN_LOG + new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(waktu)) + ".csv");
    }

    private static String bersih(String s) {
        return s == null ? "" : s.replace(';', ',').replaceAll("[\\r\\n]+", " ").trim();
    }

    /** Menambah satu baris ke log harian (kolom dipisah titik koma). Kegagalan menulis tidak mengganggu proses. */
    private static void tulisLog(Kejadian k) {
        if (!Pengaturan.aktif("FRISTALOG", true)) {
            return;
        }
        try {
            FOLDER_LOG.mkdirs();
            File f = berkasLog(k.waktu);
            boolean baru = !f.exists();
            try (java.io.Writer w = new OutputStreamWriter(new java.io.FileOutputStream(f, true), StandardCharsets.UTF_8)) {
                if (baru) {
                    w.write("waktu;jenis;hasil;percobaan;detik;keterangan\r\n");
                }
                w.write(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date(k.waktu)) + ";"
                        + bersih(k.jenis) + ";" + k.status + ";" + k.percobaan + ";"
                        + String.format(java.util.Locale.US, "%.1f", k.ms / 1000.0) + ";" + bersih(k.ringkas) + "\r\n");
            }
        } catch (Exception e) {
            log("gagal menulis log riwayat: " + e);
        }
    }

    /**
     * Sekali per jalannya aplikasi: menghapus log yang lebih tua dari FRISTALOGHARI hari dan mengisi riwayat dengan
     * kejadian dari log sebelumnya (maksimal 30), supaya layar uji tetap menampilkan riwayat setelah anjungan restart.
     * Dipanggil di dalam synchronized (RIWAYAT).
     */
    private static void muatRiwayatLama() {
        if (riwayatDimuat) {
            return;
        }
        riwayatDimuat = true;
        try {
            File[] berkas = FOLDER_LOG.listFiles((d, n) -> n.startsWith(AWALAN_LOG) && n.endsWith(".csv"));
            if (berkas == null || berkas.length == 0) {
                return;
            }
            java.util.Arrays.sort(berkas, (a, b) -> b.getName().compareTo(a.getName()));
            long batas = System.currentTimeMillis() - Pengaturan.angka("FRISTALOGHARI", 90) * 86400000L;
            java.text.SimpleDateFormat fw = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            List<Kejadian> lama = new ArrayList<>();
            for (File f : berkas) {
                if (f.lastModified() < batas) {
                    f.delete();
                    continue;
                }
                if (lama.size() >= 30) {
                    continue;
                }
                List<String> baris = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
                for (int i = baris.size() - 1; i >= 1 && lama.size() < 30; i--) {
                    String[] c = baris.get(i).split(";", -1);
                    if (c.length < 6) {
                        continue;
                    }
                    try {
                        lama.add(new Kejadian(fw.parse(c[0]).getTime(), c[1], Status.valueOf(c[2]), c[5],
                                Integer.parseInt(c[3]), Math.round(Double.parseDouble(c[4]) * 1000)));
                    } catch (Exception e) {
                        // baris rusak dilewati
                    }
                }
            }
            for (Kejadian k : lama) {
                RIWAYAT.addLast(k);
            }
        } catch (Exception e) {
            log("gagal memuat log riwayat: " + e);
        }
    }

    /** 0 = belum ada data, 1 = Frista merespons pada kejadian terakhir, 2 = kejadian terakhir TIDAK_SIAP. */
    public static int kesehatan() {
        synchronized (RIWAYAT) {
            muatRiwayatLama();
            if (RIWAYAT.isEmpty()) {
                return 0;
            }
            return RIWAYAT.peekFirst().status == Status.TIDAK_SIAP ? 2 : 1;
        }
    }

    /**
     * Uji oleh petugas IT: membuka Frista dan login bila perlu, memastikan jendela utamanya tampil, lalu mengecilkannya.
     * Tidak mengetik nomor apa pun dan tidak menyentuh data pasien.
     *
     * @return SUKSES bila Frista siap, selain itu TIDAK_SIAP dengan alasannya
     */
    public static Hasil uji(Consumer<String> tahap, Runnable tanda) {
        return uji(tahap, tanda, false);
    }

    /** @param muatUlang true = Frista ditutup dan dibuka ulang dulu (tombol "Muat ulang Frista" petugas IT) */
    public static Hasil uji(Consumer<String> tahap, Runnable tanda, boolean muatUlang) {
        if (!aktif()) {
            return new Hasil(Status.TIDAK_SIAP, "Verifikasi wajah tidak diaktifkan (FRISTA=no)");
        }
        synchronized (Frista.class) {
            if (sibuk) {
                return new Hasil(Status.TIDAK_SIAP, "Frista sedang dipakai pasien, coba lagi sebentar lagi");
            }
            sibuk = true;
        }
        long mulai = System.currentTimeMillis();
        Hasil h;
        try {
            if (muatUlang) {
                kabar(tahap, "Memuat ulang Frista...");
                muatUlang();
            }
            String galat = pastikanSiap(tahap, tanda);
            if (galat == null) {
                // uji juga memunculkan jendelanya di depan, seperti yang dilakukan saat pasien memverifikasi wajah
                kabar(tahap, "Memunculkan jendela Frista...");
                if (!angkatFrista(true)) {
                    galat = "Frista berjalan dan login, tetapi jendelanya tidak mau tampil di depan layar";
                }
            }
            h = galat == null ? new Hasil(Status.SUKSES, "Frista siap: login berhasil, jendela utama terbuka dan dapat dimunculkan di depan")
                    : new Hasil(Status.TIDAK_SIAP, galat);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            h = new Hasil(Status.TIDAK_SIAP, "dibatalkan");
        } finally {
            perintah(15, "kecil", PROSES);
            sibuk = false;
        }
        catat("Uji petugas (siap)", h, System.currentTimeMillis() - mulai);
        log("uji petugas: " + h.status + " (" + h.pesan + ")");
        return h;
    }

    private static void log(String s) {
        System.out.println("[Frista] " + s);
    }

    // ---- proses PowerShell pengendali ----

    private static void mulaiPS() throws IOException {
        if (ps != null && ps.isAlive()) {
            return;
        }
        File skrip = new File(System.getProperty("java.io.tmpdir"), "frista_kiosk.ps1");
        try (InputStream in = Frista.class.getResourceAsStream("frista.ps1")) {
            if (in == null) {
                throw new IOException("frista.ps1 tidak ada di dalam jar");
            }
            Files.copy(in, skrip.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        ProcessBuilder pb = new ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass",
                "-File", skrip.getAbsolutePath());
        pb.redirectErrorStream(true);
        ps = pb.start();
        masuk = new BufferedWriter(new OutputStreamWriter(ps.getOutputStream(), StandardCharsets.UTF_8));
        keluar = new BufferedReader(new InputStreamReader(ps.getInputStream(), StandardCharsets.UTF_8));
    }

    private static void hentikanPS() {
        if (ps != null) {
            ps.destroy();
            ps = null;
        }
    }

    /** Kirim satu perintah ke PowerShell dan tunggu balasannya; galat dilaporkan lewat kunci "galat". */
    private static synchronized Map<String, String> perintah(int timeoutDetik, String aksi, String... arg) {
        Map<String, String> hasil = new HashMap<>();
        try {
            mulaiPS();
            StringBuilder sb = new StringBuilder(aksi);
            for (String a : arg) {
                sb.append(' ').append(Base64.getEncoder().encodeToString(("_" + a).getBytes(StandardCharsets.UTF_8)));
            }
            masuk.write(sb.toString());
            masuk.newLine();
            masuk.flush();
            final BufferedReader pembaca = keluar;
            Future<List<String>> f = PEMBACA.submit(() -> {
                List<String> baris = new ArrayList<>();
                String s;
                while ((s = pembaca.readLine()) != null && !s.equals("##SELESAI##")) {
                    baris.add(s);
                }
                if (s == null) {
                    throw new IOException("PowerShell berhenti");
                }
                return baris;
            });
            for (String s : f.get(timeoutDetik, TimeUnit.SECONDS)) {
                int i = s.indexOf('=');
                if (i > 0) {
                    hasil.put(s.substring(0, i), s.substring(i + 1));
                }
            }
        } catch (Exception e) {
            hasil.put("galat", String.valueOf(e));
            hentikanPS();
        }
        return hasil;
    }

    // ---- pengaturan ----

    private static String judulUtama() {
        return Pengaturan.get("FRISTAJUDUL", "Frista (Face Recognition");
    }

    private static String judulLogin() {
        return Pengaturan.get("FRISTAJUDULLOGIN", "Login Frista");
    }

    /** Posisi relatif (0..1) di dalam jendela, "x,y". */
    private static String[] posisi(String kunci, String bawaan) {
        String[] p = Pengaturan.get(kunci, bawaan).split(",");
        return p.length == 2 ? new String[]{p[0].trim(), p[1].trim()} : bawaan.split(",");
    }

    private static String[] kredensial() {
        try {
            Properties prop = new Properties();
            try (FileInputStream in = new FileInputStream("setting/database.xml")) {
                prop.loadFromXML(in);
            }
            String u = prop.getProperty("FRISTAUSER");
            String s = prop.getProperty("FRISTAPASS");
            if (u == null || s == null || u.isEmpty() || s.isEmpty()) {
                return null;
            }
            return new String[]{EnkripsiAES.decrypt(u), EnkripsiAES.decrypt(s)};
        } catch (Throwable t) {
            log("kredensial tidak dapat dibaca: " + t.getClass().getSimpleName());
            return null;
        }
    }

    // ---- pengawas: menjaga Frista berjalan dan login ----

    /**
     * FRISTAMODE=siaga: pengawas menjaga Frista tetap berjalan dan login sejak kiosk dimulai (verifikasi
     * paling cepat). FRISTAMODE=tombol (bawaan): Frista dibuka dan login baru saat pasien menekan tombol
     * verifikasi wajah, tanpa pengawas.
     */
    public static synchronized void mulaiPengawas() {
        if (!aktif() || pengawas != null || !Pengaturan.get("FRISTAMODE", "tombol").equalsIgnoreCase("siaga")) {
            return;
        }
        pengawas = new Thread(Frista::awasi, "pengawas-frista");
        pengawas.setDaemon(true);
        pengawas.start();
        log("pengawas dimulai");
    }

    private static void jalankanFrista() {
        String exe = Pengaturan.get("FRISTAEXE", "");
        File f = new File(exe);
        if (exe.isEmpty() || !f.isFile()) {
            alasan = "FRISTAEXE belum diisi atau berkas tidak ada: " + exe;
            log(alasan);
            return;
        }
        try {
            new ProcessBuilder(f.getAbsolutePath()).directory(f.getParentFile()).start();
            log("Frista dijalankan");
        } catch (IOException e) {
            alasan = "Frista gagal dijalankan: " + e.getMessage();
            log(alasan);
        }
    }

    /** Memeriksa lewat tasklist (cepat, tanpa PowerShell) apakah frista.exe sedang berjalan. */
    private static boolean fristaBerjalan() {
        try {
            Process p = new ProcessBuilder("tasklist", "/FI", "IMAGENAME eq " + PROSES + ".exe", "/NH").redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String s;
                while ((s = r.readLine()) != null) {
                    if (s.toLowerCase().contains(PROSES.toLowerCase() + ".exe")) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            log("tasklist: " + e);
        }
        return false;
    }

    private static void awasi() {
        boolean sudahCatatTanpaKredensial = false;
        String keadaanTerakhir = "";
        int loginBerturut = 0;
        long loginTerakhir = 0, mulaiTakRespons = 0, jedaSampai = 0, tanpaJendelaSejak = 0, terakhirJalan = 0;
        final int batasLogin = Pengaturan.angka("FRISTALOGINMAKS", 3);
        final String[] pu = posisi("FRISTAPOSUSER", "0.571,0.465");
        final String[] pp = posisi("FRISTAPOSPASS", "0.571,0.592");
        // Percepatan: Frista (paling lambat dimuat, sekitar 15 detik) diluncurkan LEBIH DULU, sambil
        // PowerShell pengendali dipanaskan paralel; polling rapat (1 detik) sampai siap.
        if (!fristaBerjalan()) {
            jalankanFrista();
            terakhirJalan = System.currentTimeMillis();
        }
        perintah(90, "ping");
        while (true) {
            try {
                Thread.sleep(siap ? 4000 : 1000);
                if (sibuk) {
                    continue;
                }
                long kini = System.currentTimeMillis();
                if (kini < jedaSampai) {
                    continue;
                }
                Map<String, String> s = perintah(60, "status", PROSES);
                if (s.containsKey("galat")) {
                    siap = false;
                    alasan = "pengendali jendela bermasalah: " + s.get("galat");
                    log(alasan);
                    Thread.sleep(10000);
                    continue;
                }
                String proses = s.getOrDefault("proses", "tidak");
                String judul = s.getOrDefault("judul", "");
                String keadaan = proses + "|" + judul;
                if (!keadaan.equals(keadaanTerakhir)) {
                    keadaanTerakhir = keadaan;
                    log("keadaan: proses=" + proses + ", judul jendela='" + judul + "'");
                }
                if (proses.equals("tidak")) {
                    siap = false;
                    alasan = "Frista belum berjalan";
                    if (kini - terakhirJalan > 30000) { // jangan meluncurkan dua kali selagi Frista masih dimuat
                        jalankanFrista();
                        terakhirJalan = kini;
                    }
                    continue;
                }
                if (proses.equals("tanpa-jendela")) {
                    siap = false;
                    if (tanpaJendelaSejak == 0) {
                        tanpaJendelaSejak = kini;
                    } else if (kini - tanpaJendelaSejak > 40000) {
                        log("Frista berjalan tanpa jendela terlalu lama, dimuat ulang");
                        perintah(20, "tutup", PROSES);
                        tanpaJendelaSejak = 0;
                    }
                    continue;
                }
                tanpaJendelaSejak = 0;
                if (judul.startsWith(judulLogin())) {
                    siap = false;
                    alasan = "Frista belum login";
                    if (kini - loginTerakhir < 25000) {
                        continue;
                    }
                    String[] k = kredensial();
                    if (k == null) {
                        alasan = "FRISTAUSER/FRISTAPASS belum diisi di database.xml";
                        if (!sudahCatatTanpaKredensial) {
                            sudahCatatTanpaKredensial = true;
                            log("Frista menunggu login: " + alasan + ". Login manual di jendela Frista, atau isi kredensial terenkripsi.");
                        }
                        continue;
                    }
                    if (loginBerturut >= batasLogin) {
                        long menit = Pengaturan.angka("FRISTAJEDA", 30);
                        log("login gagal " + loginBerturut + " kali berturut-turut; berhenti mencoba " + menit
                                + " menit supaya akun tidak terkunci");
                        alasan = "login Frista gagal berulang, menunggu";
                        perintah(20, "tutup", PROSES);
                        loginBerturut = 0;
                        jedaSampai = kini + menit * 60000L;
                        continue;
                    }
                    log("mencoba login (" + (loginBerturut + 1) + "/" + batasLogin + ")");
                    Map<String, String> hasilLogin = perintah(60, "login", PROSES, k[0], k[1], pu[0], pu[1], pp[0], pp[1]);
                    if (!"ok".equals(hasilLogin.get("hasil"))) {
                        log("login tidak dikirim: " + hasilLogin.getOrDefault("hasil", hasilLogin.getOrDefault("galat", "?")));
                    } else {
                        log("login diketik ke Frista, menunggu jendela utama");
                    }
                    loginBerturut++;
                    loginTerakhir = System.currentTimeMillis();
                    continue;
                }
                if (judul.startsWith(judulUtama())) {
                    if (!siap) {
                        log("Frista siap");
                        // sesudah login, kecilkan jendela Frista supaya layar kiosk tampil; Frista
                        // dimunculkan lagi hanya saat verifikasi wajah
                        perintah(15, "kecil", PROSES);
                    }
                    siap = true;
                    alasan = "";
                    loginBerturut = 0;
                    if ("tidak".equals(s.get("responding"))) {
                        if (mulaiTakRespons == 0) {
                            mulaiTakRespons = kini;
                        } else if (kini - mulaiTakRespons > 20000) {
                            log("Frista tidak merespons, dimuat ulang");
                            siap = false;
                            perintah(20, "tutup", PROSES);
                            mulaiTakRespons = 0;
                        }
                    } else {
                        mulaiTakRespons = 0;
                    }
                } else {
                    siap = false;
                    alasan = "jendela Frista tidak dikenali: " + judul;
                }
            } catch (InterruptedException e) {
                return;
            } catch (Throwable t) {
                log("pengawas: " + t);
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    // ---- membuka Frista dan login saat dibutuhkan ----

    private static int loginGagalBerturut = 0;
    private static long jedaLoginSampai = 0;

    private static void kabar(Consumer<String> tahap, String teks) {
        if (tahap != null) {
            tahap.accept(teks);
        }
    }

    /**
     * Memastikan Frista berjalan dan sudah login: meluncurkannya bila belum berjalan, lalu mengetik login
     * (kredensial dari database.xml) bila jendela login tampil. Memanggil terus-menerus tiap detik sampai
     * jendela utama tampil atau batas waktu (FRISTASIAP, bawaan 75 detik).
     *
     * @return null bila siap, selain itu alasan yang bisa ditampilkan ke pasien
     */
    private static String pastikanSiap(Consumer<String> tahap, Runnable tanda) throws InterruptedException {
        if (System.currentTimeMillis() < jedaLoginSampai) {
            return "Login Frista ditunda karena gagal berulang; silakan hubungi petugas";
        }
        final int batasLogin = Pengaturan.angka("FRISTALOGINMAKS", 3);
        final String[] pu = posisi("FRISTAPOSUSER", "0.571,0.465");
        final String[] pp = posisi("FRISTAPOSPASS", "0.571,0.592");
        final long akhir = System.currentTimeMillis() + Pengaturan.angka("FRISTASIAP", 75) * 1000L;
        long terakhirJalan = 0, loginTerakhir = 0, tidakResponsSejak = 0;
        String keadaanTerakhir = "";
        if (!fristaBerjalan()) {
            kabar(tahap, "Membuka Frista...");
            jalankanFrista();
            terakhirJalan = System.currentTimeMillis();
        } else {
            kabar(tahap, "Menyiapkan Frista...");
        }
        while (System.currentTimeMillis() < akhir) {
            if (tanda != null) {
                tanda.run();
            }
            Map<String, String> s = perintah(60, "status", PROSES);
            if (s.containsKey("galat")) {
                return "Pengendali jendela Frista bermasalah";
            }
            String proses = s.getOrDefault("proses", "tidak");
            String judul = s.getOrDefault("judul", "");
            String keadaan = proses + "|" + judul;
            if (!keadaan.equals(keadaanTerakhir)) {
                keadaanTerakhir = keadaan;
                log("keadaan: proses=" + proses + ", judul jendela='" + judul + "'");
            }
            long kini = System.currentTimeMillis();
            if (proses.equals("tidak")) {
                if (kini - terakhirJalan > 30000) { // jangan meluncurkan dua kali selagi Frista masih dimuat
                    jalankanFrista();
                    terakhirJalan = kini;
                }
            } else if (judul.startsWith(judulUtama())) {
                if ("tidak".equals(s.get("responding"))) { // jendela ada tetapi macet: tunggu sebentar, lalu serahkan ke muat ulang
                    if (tidakResponsSejak == 0) {
                        tidakResponsSejak = kini;
                    } else if (kini - tidakResponsSejak > 15000) {
                        siap = false;
                        return "Frista tidak merespons";
                    }
                } else {
                    siap = true;
                    alasan = "";
                    loginGagalBerturut = 0;
                    return null;
                }
            } else if (judul.startsWith(judulLogin()) && kini - loginTerakhir > 20000) {
                String[] k = kredensial();
                if (k == null) {
                    return "Kredensial Frista belum diisi (FRISTAUSER dan FRISTAPASS di database.xml)";
                }
                if (loginGagalBerturut >= batasLogin) {
                    long menit = Pengaturan.angka("FRISTAJEDA", 30);
                    log("login gagal " + loginGagalBerturut + " kali berturut-turut; berhenti mencoba " + menit
                            + " menit supaya akun tidak terkunci");
                    jedaLoginSampai = kini + menit * 60000L;
                    loginGagalBerturut = 0;
                    perintah(20, "tutup", PROSES);
                    return "Login Frista gagal berulang, ditunda";
                }
                kabar(tahap, "Masuk ke Frista...");
                log("mencoba login (" + (loginGagalBerturut + 1) + "/" + batasLogin + ")");
                Map<String, String> hasilLogin = perintah(60, "login", PROSES, k[0], k[1], pu[0], pu[1], pp[0], pp[1]);
                if (!"ok".equals(hasilLogin.get("hasil"))) {
                    log("login tidak dikirim: " + hasilLogin.getOrDefault("hasil", hasilLogin.getOrDefault("galat", "?")));
                } else {
                    log("login diketik ke Frista, menunggu jendela utama");
                }
                loginGagalBerturut++;
                loginTerakhir = System.currentTimeMillis();
            }
            Thread.sleep(1000);
        }
        return "Frista belum siap dalam batas waktu";
    }

    // ---- verifikasi wajah ----

    /**
     * Apakah teks memuat salah satu kata kunci sebagai KATA UTUH (huruf besar-kecil diabaikan). Kata utuh dipakai karena
     * dialog sukses menyebut nama pasien: "Selamat Datang SALAHUDIN ..." tidak boleh dianggap gagal gara-gara "salah".
     */
    /**
     * Dialog "Peserta telah terdaftar hari ini": Frista sudah mencatat verifikasi peserta itu hari ini, jadi dihitung
     * SUKSES (tidak perlu foto ulang). Kata kuncinya bisa diubah lewat FRISTAKATASUDAH.
     */
    private static String KATA_SUDAH() {
        return Pengaturan.get("FRISTAKATASUDAH", "telah terdaftar,sudah terdaftar");
    }

    /** true bila hasil SUKSES itu berasal dari dialog "sudah tercatat hari ini", bukan foto yang baru dikenali. */
    public static boolean sudahTercatat(Hasil h) {
        return h != null && h.status == Status.SUKSES && h.pesan != null && memuat(h.pesan, KATA_SUDAH());
    }

    private static boolean memuat(String teks, String daftar) {
        String t = teks.toLowerCase();
        for (String k : daftar.split(",")) {
            String kata = k.trim().toLowerCase();
            if (!kata.isEmpty() && java.util.regex.Pattern
                    .compile("(?<![\\p{L}\\p{N}])" + java.util.regex.Pattern.quote(kata) + "(?![\\p{L}\\p{N}])").matcher(t).find()) {
                return true;
            }
        }
        return false;
    }

    private static volatile boolean muatUlangDiminta = false;

    /** Permintaan agar verifikasi berikutnya lebih dulu menutup dan membuka ulang Frista (mis. tombol "Coba lagi"). */
    public static void mintaMuatUlang() {
        muatUlangDiminta = true;
    }

    /** Menutup Frista dan menunggu prosesnya hilang; pastikanSiap() lalu membuka dan login lagi. */
    private static void muatUlang() throws InterruptedException {
        log("memuat ulang Frista");
        siap = false;
        perintah(20, "tutup", PROSES);
        for (int i = 0; i < 12 && fristaBerjalan(); i++) {
            Thread.sleep(500);
        }
        loginGagalBerturut = 0;
    }

    /**
     * Memunculkan jendela Frista di atas anjungan dan memastikannya benar-benar tampil: tidak diminimalkan dan
     * menjadi jendela aktif. Mencoba sampai 3 kali; diagnosisnya dicatat bila gagal.
     */
    private static boolean angkatFrista(boolean tengah) throws InterruptedException {
        Map<String, String> r = null;
        for (int i = 1; i <= 3; i++) {
            r = perintah(30, "depan", PROSES, tengah ? "tengah" : "tetap");
            if ("ok".equals(r.get("hasil")) && "tidak".equals(r.get("terminimize")) && "ya".equals(r.get("didepan"))) {
                return true;
            }
            Thread.sleep(600);
        }
        log("jendela Frista tidak dapat dimunculkan: " + r);
        return false;
    }

    /** Hasil TIDAK_SIAP yang layak diperbaiki dengan memuat ulang Frista (bukan masalah login atau konfigurasi). */
    private static boolean layakMuatUlang(Hasil h) {
        String p = h.pesan == null ? "" : h.pesan;
        return p.startsWith("Frista tidak dapat diisi") || p.startsWith("Frista berhenti") || p.contains("tidak merespons")
                || p.contains("tidak tampil");
    }

    /**
     * Mengisi nomor di Frista lalu menunggu pasien menekan "Ambil Foto" dan dialog hasilnya muncul.
     * Frista dimunculkan di atas anjungan; bila bermasalah (tidak merespons, tidak mau tampil, berhenti) Frista
     * dimuat ulang otomatis satu kali dan verifikasi diulang dari awal. Tidak memblokir check-in: pemanggil
     * memutuskan apa yang dilakukan dengan hasilnya.
     *
     * @param nomor nomor kartu BPJS atau NIK
     * @param tanda dipanggil tiap kali polling (mis. untuk menjaga layar kiosk tidak kembali ke beranda)
     */
    public static Hasil verifikasi(String nomor, Consumer<String> tahap, Runnable tanda) {
        if (!aktif()) {
            return new Hasil(Status.TIDAK_SIAP, "Verifikasi wajah tidak diaktifkan");
        }
        sibuk = true;
        try {
            boolean paksa = muatUlangDiminta;
            muatUlangDiminta = false;
            Hasil h = null;
            for (int buka = 1; buka <= 2; buka++) {
                if (paksa || buka == 2) {
                    kabar(tahap, "Memuat ulang Frista...");
                    muatUlang();
                    paksa = false;
                }
                h = verifikasiSekali(nomor, tahap, tanda);
                if (h.status != Status.TIDAK_SIAP || !layakMuatUlang(h)) {
                    break;
                }
                log("Frista bermasalah (" + h.pesan + ")" + (buka == 1 ? ", dimuat ulang otomatis" : ""));
            }
            return h;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Hasil(Status.TIDAK_SIAP, "dibatalkan");
        } finally {
            perintah(15, "kecil", PROSES);
            sibuk = false;
        }
    }

    private static Hasil verifikasiSekali(String nomor, Consumer<String> tahap, Runnable tanda) throws InterruptedException {
        // Frista dibuka dan login bila perlu (mode tombol), atau sekadar dipastikan masih siap (mode siaga)
        String galat = pastikanSiap(tahap, tanda);
        if (galat != null) {
            return new Hasil(Status.TIDAK_SIAP, galat);
        }
        // Kesempatan mengambil foto: bila hasilnya gagal atau tidak pasti, pasien boleh mencoba lagi sampai
        // FRISTACOBA kali (bawaan 3). Tidak diulang bila waktu habis (pasien tidak ada), Frista bermasalah,
        // atau dialog menunjukkan kesalahan nomor (FRISTAKATASTOP, mis. "tidak ditemukan"): mengambil foto
        // lagi tidak akan menolong.
        final int maksCoba = Math.max(1, Pengaturan.angka("FRISTACOBA", 3));
        final String[] pn = posisi("FRISTAPOSNIK", "0.792,0.259");
        Hasil hasil = null;
        for (int ke = 1; ke <= maksCoba; ke++) {
            kabar(tahap, ke == 1
                    ? "Hadapkan wajah ke kamera pada jendela Frista, lalu sentuh Ambil Foto"
                    : "Percobaan ke-" + ke + " dari " + maksCoba + ": hadapkan wajah ke kamera, lalu sentuh Ambil Foto lagi");
            if (!angkatFrista(true)) {
                return new Hasil(Status.TIDAK_SIAP, "Jendela Frista tidak tampil di layar", ke);
            }
            Map<String, String> r = perintah(30, "ketik", PROSES, nomor, pn[0], pn[1]);
            if ("ada-dialog".equals(r.get("hasil"))) { // dialog sisa dari verifikasi sebelumnya: tutup lalu coba sekali lagi
                perintah(15, "tutupdialog", PROSES);
                Thread.sleep(500);
                r = perintah(30, "ketik", PROSES, nomor, pn[0], pn[1]);
            }
            if (r.containsKey("galat") || !"ok".equals(r.get("hasil"))) {
                return new Hasil(Status.TIDAK_SIAP, "Frista tidak dapat diisi: " + r, ke);
            }
            long akhir = System.currentTimeMillis() + Pengaturan.angka("FRISTATUNGGU", 60) * 1000L;
            long tidakResponsSejak = 0;
            boolean sudahDiangkat = false;
            String dialog = "";
            while (System.currentTimeMillis() < akhir) {
                if (tanda != null) {
                    tanda.run();
                }
                Thread.sleep(1500);
                Map<String, String> s = perintah(30, "status", PROSES, "dialog");
                if (s.containsKey("galat") || !"ya".equals(s.get("proses"))) {
                    return new Hasil(Status.TIDAK_SIAP, "Frista berhenti saat verifikasi", ke);
                }
                if ("tidak".equals(s.get("responding"))) {
                    if (tidakResponsSejak == 0) {
                        tidakResponsSejak = System.currentTimeMillis();
                    } else if (System.currentTimeMillis() - tidakResponsSejak > 15000) {
                        return new Hasil(Status.TIDAK_SIAP, "Frista tidak merespons", ke);
                    }
                } else {
                    tidakResponsSejak = 0;
                }
                dialog = s.getOrDefault("dialog", "");
                if (!dialog.isEmpty()) {
                    break;
                }
                if ("ya".equals(s.get("terminimize"))) { // jendela turun lagi: angkat kembali tanpa menggeser
                    if (!sudahDiangkat) {
                        log("jendela Frista terminimize saat menunggu foto, dimunculkan kembali");
                        sudahDiangkat = true;
                    }
                    angkatFrista(false);
                }
            }
            if (dialog.isEmpty()) {
                return new Hasil(Status.WAKTU_HABIS, "Tidak ada hasil dari Frista dalam batas waktu", ke);
            }
            log("dialog hasil (percobaan " + ke + "/" + maksCoba + "): " + dialog);
            if (Pengaturan.aktif("FRISTATUTUPDIALOG", true)) {
                perintah(15, "tutupdialog", PROSES);
            }
            Status st = memuat(dialog, Pengaturan.get("FRISTAKATASTOP", "tidak ditemukan")) ? Status.NOMOR_SALAH
                    : memuat(dialog, Pengaturan.get("FRISTAKATAGAGAL", "gagal,tidak,belum,error,salah")) ? Status.GAGAL
                    : memuat(dialog, KATA_SUDAH()) ? Status.SUKSES // mis. "Peserta telah terdaftar hari ini": sudah tercatat
                    : memuat(dialog, Pengaturan.get("FRISTAKATASUKSES", "berhasil,sukses,success")) ? Status.SUKSES
                    : Status.TIDAK_PASTI;
            hasil = new Hasil(st, dialog, ke);
            if (st == Status.SUKSES || st == Status.NOMOR_SALAH) {
                break;
            }
            if (ke < maksCoba) {
                log("percobaan " + ke + " belum berhasil, memberi kesempatan lagi");
                Thread.sleep(800);
            }
        }
        return hasil;
    }
}
