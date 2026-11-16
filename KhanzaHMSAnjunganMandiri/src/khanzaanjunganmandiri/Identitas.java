package khanzaanjunganmandiri;

import fungsi.koneksiDB;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Identitas RS dari tabel setting, dibaca sekali lalu disimpan agar layar tidak menunggu database. */
public final class Identitas {
    private static String nama;

    private Identitas() {}

    /** Nama instansi, atau teks kosong bila tidak terbaca. */
    public static synchronized String nama() {
        if (nama == null) {
            nama = "";
            try (PreparedStatement ps = koneksiDB.condb().prepareStatement("select nama_instansi from setting");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null) {
                    nama = rs.getString(1).trim();
                }
            } catch (Throwable e) {
                System.out.println("Identitas.nama : " + e);
                nama = null; // coba lagi pada pemanggilan berikutnya
                return "";
            }
        }
        return nama;
    }
}
