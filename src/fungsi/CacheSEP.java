/*
  Dilarang keras menggandakan/mengcopy/menyebarkan/membajak/mendecompile 
  Software ini dalam bentuk apapun tanpa seijin pembuat software
  (Khanza.Soft Media). Bagi yang sengaja membajak softaware ini ta
  npa ijin, kami sumpahi sial 1000 turunan, miskin sampai 500 turu
  nan. Selalu mendapat kecelakaan sampai 400 turunan. Anak pertama
  nya cacat tidak punya kaki sampai 300 turunan. Susah cari jodoh
  sampai umur 50 tahun sampai 200 turunan. Ya Alloh maafkan kami 
  karena telah berdoa buruk, semua ini kami lakukan karena kami ti
  dak pernah rela karya kami dibajak tanpa ijin.
 */

package fungsi;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CacheSEP {
    // [juli] v2: label "RJ Kontrol"; cache lama (bridging_sep.iyem) tidak dipakai lagi agar tak tampil "RJ" basi
    private static final String CACHE_FILE = "cache/bridging_sep_v2.iyem";
    private static final int MAX_CACHE_SIZE = 100; // Batasi cache agar tidak membengkak
    private static final ObjectMapper objectMapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);

    // Simpan ke cache dengan pembatasan ukuran & mengganti data lama jika noRw sudah ada
    public static void saveCache(String noSep, String noRw, String jenisPelayanan, String kdPoli, String klsRawat) {
        try {
            File cacheFile = new File(CACHE_FILE);
            File parentDir = cacheFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs(); // Buat folder jika belum ada
            }

            // Gunakan LinkedHashMap agar yang paling lama akan terhapus otomatis
            Map<String, String> cacheData = cacheFile.exists() ? 
                objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, String>>() {}) 
                : new LinkedHashMap<>(MAX_CACHE_SIZE, 0.75f, true);

            // Hapus data lama jika noRw sudah ada
            String existingKey = null;
            for (Map.Entry<String, String> entry : cacheData.entrySet()) {
                if (entry.getValue().split(";")[0].equals(noRw)) {
                    existingKey = entry.getKey();
                    break;
                }
            }
            if (existingKey != null) {
                cacheData.remove(existingKey);
            }

            // Simpan data baru dengan format: "noRw;JenisPelayanan;KdPoli;KlsRawat"
            cacheData.put(noSep, noRw + ";" + jenisPelayanan + ";" + kdPoli + ";" + klsRawat);

            // Jika ukuran cache melebihi batas, hapus entri tertua
            if (cacheData.size() > MAX_CACHE_SIZE) {
                String firstKey = cacheData.keySet().iterator().next();
                cacheData.remove(firstKey);
            }

            objectMapper.writeValue(cacheFile, cacheData);
        } catch (Exception e) {
            System.out.println("Notif save cache: " + e);
        }
    }

    // Hapus dari cache
    public static void removeCache(String noSep) {
        try {
            File cacheFile = new File(CACHE_FILE);
            if (!cacheFile.exists()) {
                return;
            }

            Map<String, String> cacheData = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, String>>() {});  
            if (cacheData.remove(noSep) != null) {
                objectMapper.writeValue(cacheFile, cacheData);
            }
        } catch (Exception e) {
            System.out.println("Notif remove cache: " + e);
        }
    }

    // Clear semua cache - gunakan saat pindah menu atau logout
    public static void clearAllCache() {
        try {
            File cacheFile = new File(CACHE_FILE);
            if (cacheFile.exists()) {
                cacheFile.delete();
                System.out.println("Cache SEP dibersihkan");
            }
        } catch (Exception e) {
            System.out.println("Notif clear cache SEP: " + e);
        }
    }

    // Ambil No. SEP dari cache atau database jika tidak ditemukan
    public static String getCache(String noRw) {
        try {
            File cacheFile = new File(CACHE_FILE);
            Map<String, String> cacheData = cacheFile.exists() ? 
                objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, String>>() {}) 
                : new LinkedHashMap<>();

            // Cek apakah No. SEP ada di cache
            for (Map.Entry<String, String> entry : cacheData.entrySet()) {
                String[] valueParts = entry.getValue().split(";");
                if (valueParts.length >= 2 && valueParts[0].equals(noRw)) {
                    String jenisPelayanan = valueParts[1];
                    String kdPoli = (valueParts.length > 2 && !jenisPelayanan.equals("RI")) ? " Poli: " + valueParts[2] : "";
                    String klsRawat = (valueParts.length > 3) ? " HaK Kelas: " + valueParts[3] : "";
                    return entry.getKey() + " (" + jenisPelayanan + ")" + kdPoli + klsRawat;
                }
            }

            // Jika tidak ditemukan di cache, cari di database
            // [juli] satu query berparameter; RJ dengan no. surat kontrol (noskdp) ditandai "RJ Kontrol"
            String noSepFromDB = "", jenisPelayanan = "", kdPoli = "", klsRawat = "";
            try (java.sql.PreparedStatement ps = koneksiDB.condb().prepareStatement(
                    "SELECT no_sep, jnspelayanan, noskdp, kdpolitujuan, klsrawat FROM bridging_sep WHERE no_rawat=? LIMIT 1")) {
                ps.setString(1, noRw);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        noSepFromDB = rs.getString("no_sep");
                        jenisPelayanan = jenisPelayanan(rs.getString("jnspelayanan"), rs.getString("noskdp"));
                        kdPoli = rs.getString("kdpolitujuan");
                        klsRawat = rs.getString("klsrawat");
                    }
                }
            }

            if (noSepFromDB != null && !noSepFromDB.isEmpty()) {
                // Simpan ke cache agar lebih cepat diakses nanti
                saveCache(noSepFromDB, noRw, jenisPelayanan, kdPoli, klsRawat);

                // Format output
                String poliText = (!jenisPelayanan.equals("RI") && kdPoli != null && !kdPoli.isEmpty()) ? " Poli: " + kdPoli : "";
                String kelasText = (klsRawat != null && !klsRawat.isEmpty()) ? " Kelas: " + klsRawat : "";
                return noSepFromDB + " (" + jenisPelayanan + ")" + poliText + kelasText;
            }

            return "Data tidak ditemukan";
        } catch (Exception e) {
            System.out.println("Notif get cache: " + e);
            return "Error membaca cache";
        }
    }

    // [juli] Label jenis pelayanan: "RI", "RJ", atau "RJ Kontrol" (RJ yang memakai surat kontrol/SKDP)
    public static String jenisPelayanan(String jnsPelayanan, String noSuratKontrol) {
        if ("1".equals(jnsPelayanan)) {
            return "RI";
        }
        String skdp = noSuratKontrol == null ? "" : noSuratKontrol.trim();
        return (skdp.isEmpty() || skdp.equals("-")) ? "RJ" : "RJ Kontrol";
    }
}
