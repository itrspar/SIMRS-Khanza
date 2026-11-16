package khanzaantrianloket2;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

/**
 * Pemeriksa ringan berkas MP4 untuk layar antrean (hanya membaca header box, tidak men-decode).
 * Menandai video yang berisiko "suara jalan tapi gambar macet" di pemutar JavaFX, terutama di
 * PC display yang lemah:
 *  - keyframe jarang (decoder yang tertinggal tidak bisa menyusul sampai keyframe berikutnya)
 *  - fragmented MP4 (hasil unduhan YouTube/medsos: moof/mdat)
 *  - codec video bukan H.264 (avc1/avc3)
 *  - resolusi / bitrate tinggi (berat di-decode)
 * Saran perbaikan: konversi ke MP4 H.264 720p, keyframe tiap 2 detik (tools\konversi_video.bat).
 */
public final class CekVideo {

    private CekVideo() {}

    /** @return daftar peringatan (kosong = aman). Tidak pernah melempar exception. */
    public static List<String> periksa(File f) {
        List<String> w = new ArrayList<>();
        if (!f.getName().toLowerCase().endsWith(".mp4") && !f.getName().toLowerCase().endsWith(".m4v")) {
            w.add("bukan MP4 (" + f.getName().substring(f.getName().lastIndexOf('.') + 1) + "), sering tidak didukung");
            return w;
        }
        try (RandomAccessFile r = new RandomAccessFile(f, "r")) {
            long ukuran = r.length();
            boolean fragmented = false;
            long[] moov = null;
            for (long[] b : anak(r, 0, ukuran)) {
                String t = tipe(b);
                if ("moof".equals(t)) fragmented = true;
                if ("moov".equals(t)) moov = b;
            }
            if (fragmented) w.add("format fragmented MP4 (hasil unduhan web)");
            if (moov == null) {
                w.add("header moov tidak ditemukan (berkas rusak/belum lengkap tersinkron?)");
                return w;
            }
            for (long[] trak : cari(r, moov, "trak")) {
                long[] hdlr = satu(r, trak, "mdia", "hdlr");
                if (hdlr == null) continue;
                r.seek(hdlr[1] + 8);
                if (!"vide".equals(baca4(r))) continue;

                long[] stsd = satu(r, trak, "mdia", "minf", "stbl", "stsd");
                if (stsd == null) continue;
                r.seek(stsd[1] + 12);
                String codec = baca4(r);
                r.seek(stsd[1] + 8 + 32);
                int lebar = r.readUnsignedShort(), tinggi = r.readUnsignedShort();

                long[] mdhd = satu(r, trak, "mdia", "mdhd");
                double detik = 0;
                if (mdhd != null) {
                    r.seek(mdhd[1]);
                    int ver = r.read();
                    r.seek(mdhd[1] + (ver == 1 ? 20 : 12));
                    long ts = r.readInt() & 0xffffffffL;
                    long dur = ver == 1 ? r.readLong() : (r.readInt() & 0xffffffffL);
                    if (ts > 0) detik = (double) dur / ts;
                }
                if (detik <= 0) continue; // track sampul/kosong (mis. fragmented: sampel ada di moof)

                if (!"avc1".equals(codec) && !"avc3".equals(codec)) {
                    w.add("codec video " + codec.trim() + " (gunakan H.264)");
                }
                if ((long) lebar * tinggi > 1280L * 720 * 3 / 2) {
                    w.add("resolusi tinggi " + lebar + "x" + tinggi + " (berat di PC display)");
                }
                double mbps = ukuran * 8 / detik / 1e6;
                if (mbps > 6) w.add(String.format("bitrate tinggi %.1f Mbps", mbps));

                long[] stss = satu(r, trak, "mdia", "minf", "stbl", "stss");
                if (stss != null) {
                    r.seek(stss[1] + 4);
                    long keyframe = r.readInt() & 0xffffffffL;
                    double jarak = detik / Math.max(1, keyframe);
                    if (jarak > 10) w.add(String.format("keyframe jarang (tiap %.0f dtk, %d untuk %.0f dtk)", jarak, keyframe, detik));
                }
            }
        } catch (Exception e) {
            w.add("tidak bisa dibaca: " + e.getMessage());
        }
        return w;
    }

    // ── pembaca box MP4 ──────────────────────────────────────────────────────
    /** box = {awalBox, awalIsi, akhirBox, tipe sebagai int} */
    private static List<long[]> anak(RandomAccessFile r, long awal, long akhir) throws IOException {
        List<long[]> hasil = new ArrayList<>();
        long pos = awal;
        long batas = Math.min(akhir, r.length());
        while (pos + 8 <= batas) {
            r.seek(pos);
            long size = r.readInt() & 0xffffffffL;
            int tipe = r.readInt();
            long hl = 8;
            if (size == 1) { size = r.readLong(); hl = 16; }
            else if (size == 0) size = batas - pos;
            if (size < hl) break;
            hasil.add(new long[]{pos, pos + hl, Math.min(pos + size, batas), tipe});
            pos += size;
        }
        return hasil;
    }

    private static String tipe(long[] b) {
        int t = (int) b[3];
        return new String(new char[]{(char) ((t >> 24) & 255), (char) ((t >> 16) & 255), (char) ((t >> 8) & 255), (char) (t & 255)});
    }

    private static List<long[]> cari(RandomAccessFile r, long[] induk, String nama) throws IOException {
        List<long[]> h = new ArrayList<>();
        for (long[] b : anak(r, induk[1], induk[2])) if (nama.equals(tipe(b))) h.add(b);
        return h;
    }

    private static long[] satu(RandomAccessFile r, long[] induk, String... jalur) throws IOException {
        long[] b = induk;
        for (String j : jalur) {
            List<long[]> l = cari(r, b, j);
            if (l.isEmpty()) return null;
            b = l.get(0);
        }
        return b;
    }

    private static String baca4(RandomAccessFile r) throws IOException {
        byte[] b = new byte[4];
        r.readFully(b);
        return new String(b, java.nio.charset.StandardCharsets.ISO_8859_1);
    }

    /** Uji dari baris perintah: java -cp ... khanzaantrianloket2.CekVideo video */
    public static void main(String[] a) {
        File d = new File(a.length > 0 ? a[0] : "video");
        File[] fs = d.isDirectory() ? d.listFiles() : new File[]{d};
        if (fs == null) return;
        for (File f : fs) {
            if (!f.isFile()) continue;
            List<String> w = periksa(f);
            System.out.println((w.isEmpty() ? "OK      " : "RISIKO  ") + f.getName() + (w.isEmpty() ? "" : "  -> " + String.join("; ", w)));
        }
    }
}
