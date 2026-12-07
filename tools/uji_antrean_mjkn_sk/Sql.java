import java.nio.file.*;
import java.sql.*;

/** Jalankan berkas SQL ke DB dari setting/database.xml lokal.
 *  Pemakaian: Sql <berkas.sql> [tulis]
 *  Tanpa "tulis" hanya SELECT yang dijalankan. Dengan "tulis" wajib DATABASE()=sikgitfeb. */
public class Sql {
    public static void main(String[] a) throws Exception {
        Connection c = fungsi.koneksiDB.condb();
        String db;
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("select database(), @@hostname")) {
            r.next(); db = r.getString(1); System.out.println("DB=" + db + " host=" + r.getString(2));
        }
        boolean tulis = a.length > 1 && a[1].equals("tulis");
        if (tulis && !"sikgitfeb".equals(db)) { System.out.println("BUKAN sikgitfeb, berhenti."); System.exit(2); }
        String isi = new String(Files.readAllBytes(Paths.get(a[0])), "UTF-8");
        StringBuilder bersih = new StringBuilder();
        for (String l : isi.split("\r?\n")) { if (!l.trim().startsWith("--")) bersih.append(l).append('\n'); }
        for (String q : bersih.toString().split(";")) {
            q = q.trim(); if (q.isEmpty()) continue;
            boolean select = q.toLowerCase().startsWith("select");
            if (!select && !tulis) { System.out.println("LEWATI (bukan SELECT): " + q.split("\n")[0]); continue; }
            System.out.println(">> " + q.split("\n")[0]);
            try (Statement s = c.createStatement()) {
                if (s.execute(q)) {
                    ResultSet r = s.getResultSet(); int n = r.getMetaData().getColumnCount(); int baris = 0;
                    while (r.next() && baris++ < 40) {
                        StringBuilder b = new StringBuilder();
                        for (int k = 1; k <= n; k++) b.append(r.getMetaData().getColumnLabel(k)).append('=').append(r.getString(k)).append(" | ");
                        System.out.println("   " + b);
                    }
                } else System.out.println("   OK, update count " + s.getUpdateCount());
            } catch (Exception e) { System.out.println("   GAGAL: " + e.getMessage()); }
        }
        System.exit(0);
    }
}
