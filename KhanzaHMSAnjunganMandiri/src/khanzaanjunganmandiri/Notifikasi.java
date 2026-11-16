package khanzaanjunganmandiri;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Pemberitahuan hasil verifikasi wajah untuk petugas/satpam di dekat anjungan: bunyi lonceng (berhasil) atau dua nada
 * rendah (perlu dibantu), dan satu kabar terbaru yang ditampilkan frmUtama sebagai spanduk di layar utama.
 * Nama pasien disamarkan (FRISTANOTIFNAMA=samar, bawaan) supaya tidak terbaca penuh oleh orang lain.
 */
public final class Notifikasi {

    public static final class Kabar {
        public final long waktu = System.currentTimeMillis();
        public final boolean baik;
        public final String teks;

        Kabar(boolean baik, String teks) {
            this.baik = baik;
            this.teks = teks;
        }
    }

    private static volatile Kabar terbaru;

    private Notifikasi() {}

    /** Dipanggil begitu hasil verifikasi wajah diketahui (dari thread latar). */
    public static void verifikasi(String nama, Frista.Hasil h) {
        boolean baik = h.status == Frista.Status.SUKSES;
        String n = tampilNama(nama);
        terbaru = new Kabar(baik, baik ? (Frista.sudahTercatat(h) ? n + ": verifikasi wajah SUDAH tercatat hari ini"
                : n + " BERHASIL verifikasi wajah")
                : n + ": verifikasi wajah BELUM berhasil, mohon dibantu");
        bunyi(baik);
    }

    /** Kabar yang masih dalam masa tampil (FRISTANOTIFDETIK, bawaan 90), atau null. */
    public static Kabar aktif() {
        Kabar k = terbaru;
        if (k == null || System.currentTimeMillis() - k.waktu > Pengaturan.angka("FRISTANOTIFDETIK", 90) * 1000L) {
            return null;
        }
        return k;
    }

    /** "BUDI SANTOSO" menjadi "BUDI S." bila disamarkan; apa adanya bila FRISTANOTIFNAMA=penuh. */
    static String tampilNama(String nama) {
        String n = nama == null ? "" : nama.trim().replaceAll("\\s+", " ");
        if (n.isEmpty()) {
            return "Pasien";
        }
        if (Pengaturan.get("FRISTANOTIFNAMA", "samar").equalsIgnoreCase("penuh")) {
            return n;
        }
        String[] kata = n.split(" ");
        StringBuilder sb = new StringBuilder(kata[0]);
        for (int i = 1; i < kata.length; i++) {
            sb.append(' ').append(kata[i].charAt(0)).append('.');
        }
        return sb.toString();
    }

    // ---- bunyi (dibangkitkan, tanpa berkas suara) ----

    /**
     * Nada (FRISTACHIME, bawaan yes) lalu rekaman suara bila ada: berkas .wav PCM di FRISTASUARABERHASIL atau
     * FRISTASUARABANTU (jalur absolut atau relatif terhadap folder anjungan). Tanpa kunci suara hanya nada.
     */
    private static void bunyi(boolean baik) {
        final boolean nada = Pengaturan.aktif("FRISTACHIME", true);
        final String suara = Pengaturan.get(baik ? "FRISTASUARABERHASIL" : "FRISTASUARABANTU", "");
        if (!nada && suara.isEmpty()) {
            return;
        }
        Thread t = new Thread(() -> {
            if (nada) {
                chime(baik);
            }
            putarBerkas(suara);
        }, "frista-bunyi");
        t.setDaemon(true);
        t.start();
    }

    private static void putarBerkas(String jalur) {
        if (jalur.isEmpty()) {
            return;
        }
        java.io.File f = new java.io.File(jalur);
        if (!f.isFile()) {
            System.out.println("Notifikasi.suara : berkas tidak ditemukan: " + jalur);
            return;
        }
        try (javax.sound.sampled.AudioInputStream in = AudioSystem.getAudioInputStream(f)) {
            javax.sound.sampled.Clip c = AudioSystem.getClip();
            c.open(in);
            c.start();
            Thread.sleep(c.getMicrosecondLength() / 1000 + 250);
            c.close();
        } catch (Throwable e) {
            System.out.println("Notifikasi.suara : " + e);
        }
    }

    /** Memutar nada di thread pemanggil (sudah berada di thread latar milik bunyi). */
    private static void chime(boolean baik) {
        {
            try {
                AudioFormat f = new AudioFormat(44100f, 16, 1, true, false);
                SourceDataLine line = AudioSystem.getSourceDataLine(f);
                line.open(f);
                line.start();
                if (baik) {
                    nada(line, 880, 140);
                    nada(line, 1175, 140);
                    nada(line, 1568, 380);
                } else {
                    nada(line, 523, 220);
                    nada(line, 392, 420);
                }
                line.drain();
                line.close();
            } catch (Throwable e) {
                System.out.println("Notifikasi.chime : " + e);
            }
        }
    }

    /** Satu nada sinus dengan awal cepat dan peluruhan, seperti lonceng kecil. */
    private static void nada(SourceDataLine line, double hz, int ms) {
        int n = (int) (44100 * ms / 1000.0);
        byte[] b = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double awal = Math.min(1.0, i / 400.0);
            double luruh = Math.pow(1.0 - (double) i / n, 1.6);
            short s = (short) (Math.sin(2 * Math.PI * hz * i / 44100.0) * 0.45 * 32767 * awal * luruh);
            b[2 * i] = (byte) (s & 0xFF);
            b[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
        }
        line.write(b, 0, b.length);
    }
}
