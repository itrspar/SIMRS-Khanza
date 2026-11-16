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

public class CacheLabelTB {
    private static final String CACHE_FILE = "cache/label_tb.iyem";
    private static final int MAX_CACHE_SIZE = 200; // Batasi cache
    private static final ObjectMapper objectMapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private static final sekuel Sequel = new sekuel();

    // Inner class untuk menyimpan data TB
    public static class DataTB {
        public String hasilAkhir;
        public String idTB03;
        
        public DataTB() {}
        
        public DataTB(String hasilAkhir, String idTB03) {
            this.hasilAkhir = hasilAkhir;
            this.idTB03 = idTB03;
        }
    }

    // Simpan ke cache dengan pembatasan ukuran & mengganti data lama jika noRM sudah ada
    public static void saveCache(String noRM, String hasilAkhir, String idTB03) {
        try {
            File cacheFile = new File(CACHE_FILE);
            File parentDir = cacheFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            // Gunakan LinkedHashMap agar yang paling lama akan terhapus otomatis
            Map<String, DataTB> cacheData = new LinkedHashMap<>(MAX_CACHE_SIZE, 0.75f, true);
            
            // Baca cache lama dan konversi jika perlu
            if (cacheFile.exists()) {
                try {
                    cacheData = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, DataTB>>() {});
                } catch (Exception e) {
                    // Jika gagal, kemungkinan format lama (String), coba baca sebagai String dulu
                    System.out.println("Migrasi cache format lama ke format baru...");
                    try {
                        Map<String, String> oldCache = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, String>>() {});
                        // Konversi ke format baru
                        for (Map.Entry<String, String> entry : oldCache.entrySet()) {
                            cacheData.put(entry.getKey(), new DataTB(entry.getValue(), ""));
                        }
                        System.out.println("Migrasi cache berhasil: " + oldCache.size() + " data");
                    } catch (Exception ex) {
                        System.out.println("Gagal migrasi cache, mulai cache baru");
                    }
                }
            }

            // Update atau tambah data baru
            cacheData.put(noRM, new DataTB(hasilAkhir, idTB03));

            // Jika ukuran cache melebihi batas, hapus entri tertua
            if (cacheData.size() > MAX_CACHE_SIZE) {
                String firstKey = cacheData.keySet().iterator().next();
                cacheData.remove(firstKey);
            }

            objectMapper.writeValue(cacheFile, cacheData);
        } catch (Exception e) {
            System.out.println("Notif save cache label TB: " + e);
        }
    }

    // Hapus dari cache
    public static void removeCache(String noRM) {
        try {
            File cacheFile = new File(CACHE_FILE);
            if (!cacheFile.exists()) {
                return;
            }

            Map<String, DataTB> cacheData = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, DataTB>>() {});  
            if (cacheData.remove(noRM) != null) {
                objectMapper.writeValue(cacheFile, cacheData);
            }
        } catch (Exception e) {
            System.out.println("Notif remove cache label TB: " + e);
        }
    }

    // Clear semua cache - gunakan saat pindah menu atau logout
    public static void clearAllCache() {
        try {
            File cacheFile = new File(CACHE_FILE);
            if (cacheFile.exists()) {
                cacheFile.delete();
                System.out.println("Cache label TB dibersihkan");
            }
        } catch (Exception e) {
            System.out.println("Notif clear cache label TB: " + e);
        }
    }

    // Ambil status TB dari cache atau database jika tidak ditemukan
    // Return: "" jika tidak ada alert, atau "Alert Pasien TB" jika ada alert
    public static String getCache(String noRM) {
        try {
            File cacheFile = new File(CACHE_FILE);
            Map<String, DataTB> cacheData = new LinkedHashMap<>();
            
            // Baca cache dengan handling untuk format lama
            if (cacheFile.exists()) {
                try {
                    cacheData = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, DataTB>>() {});
                } catch (Exception e) {
                    // Jika gagal, kemungkinan format lama (String)
                    try {
                        Map<String, String> oldCache = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, String>>() {});
                        // Konversi ke format baru
                        for (Map.Entry<String, String> entry : oldCache.entrySet()) {
                            cacheData.put(entry.getKey(), new DataTB(entry.getValue(), ""));
                        }
                    } catch (Exception ex) {
                        System.out.println("Error membaca cache: " + ex.getMessage());
                    }
                }
            }

            // Cek apakah No. RM ada di cache
            if (cacheData.containsKey(noRM)) {
                DataTB data = cacheData.get(noRM);
                return checkStatusAlert(data.hasilAkhir);
            }

            // Jika tidak ditemukan di cache, cari di database
            String hasilAkhirFromDB = Sequel.cariIsi("SELECT hasil_akhir FROM label_tb WHERE no_rkm_medis='" + noRM + "'");
            String idTB03FromDB = Sequel.cariIsi("SELECT id_tb_03 FROM label_tb WHERE no_rkm_medis='" + noRM + "'");

            if (hasilAkhirFromDB != null && !hasilAkhirFromDB.isEmpty()) {
                // Simpan ke cache agar lebih cepat diakses nanti
                saveCache(noRM, hasilAkhirFromDB, idTB03FromDB != null ? idTB03FromDB : "");
                return checkStatusAlert(hasilAkhirFromDB);
            }

            return ""; // Tidak ada data TB atau sudah sembuh
        } catch (Exception e) {
            System.out.println("Notif get cache label TB: " + e);
            return "";
        }
    }

    // Method untuk mengambil data TB lengkap (hasil_akhir dan id_tb_03)
    // Return: DataTB object atau null jika tidak ada data
    public static DataTB getDataTB(String noRM) {
        try {
            File cacheFile = new File(CACHE_FILE);
            Map<String, DataTB> cacheData = new LinkedHashMap<>();
            
            // Baca cache dengan handling untuk format lama
            if (cacheFile.exists()) {
                try {
                    cacheData = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, DataTB>>() {});
                } catch (Exception e) {
                    // Jika gagal, kemungkinan format lama (String)
                    try {
                        Map<String, String> oldCache = objectMapper.readValue(cacheFile, new TypeReference<LinkedHashMap<String, String>>() {});
                        // Konversi ke format baru
                        for (Map.Entry<String, String> entry : oldCache.entrySet()) {
                            cacheData.put(entry.getKey(), new DataTB(entry.getValue(), ""));
                        }
                    } catch (Exception ex) {
                        System.out.println("Error membaca cache: " + ex.getMessage());
                    }
                }
            }

            // Cek apakah No. RM ada di cache
            if (cacheData.containsKey(noRM)) {
                return cacheData.get(noRM);
            }

            // Jika tidak ditemukan di cache, cari di database
            String hasilAkhirFromDB = Sequel.cariIsi("SELECT hasil_akhir FROM label_tb WHERE no_rkm_medis='" + noRM + "'");
            String idTB03FromDB = Sequel.cariIsi("SELECT id_tb_03 FROM label_tb WHERE no_rkm_medis='" + noRM + "'");

            if (hasilAkhirFromDB != null && !hasilAkhirFromDB.isEmpty()) {
                DataTB data = new DataTB(hasilAkhirFromDB, idTB03FromDB != null ? idTB03FromDB : "");
                // Simpan ke cache agar lebih cepat diakses nanti
                saveCache(noRM, data.hasilAkhir, data.idTB03);
                return data;
            }

            return null; // Tidak ada data TB
        } catch (Exception e) {
            System.out.println("Notif get data TB: " + e);
            return null;
        }
    }

    // Method untuk cek apakah status perlu alert
    private static String checkStatusAlert(String hasilAkhir) {
        if (hasilAkhir == null || hasilAkhir.isEmpty()) {
            return "";
        }

        // Cek apakah hasil akhir termasuk yang perlu alert
        if (hasilAkhir.equals("Belum") || 
            hasilAkhir.equals("Lost To Follow Up") || 
            hasilAkhir.equals("Gagal") || 
            hasilAkhir.equals("Pindah")) {
            return "Alert Pasien TB";
        }

        return ""; // Status lain tidak perlu alert
    }

    // Method untuk update data ke database dan cache sekaligus
    public static void updateLabelTB(String noRM, String hasilAkhir, String idTB03) {
        try {
            sekuel Sequel = new sekuel();
            
            // Cek apakah data sudah ada
            String cek = Sequel.cariIsi("SELECT no_rkm_medis FROM label_tb WHERE no_rkm_medis='" + noRM + "'");
            
            if (cek != null && !cek.isEmpty()) {
                // Update data yang sudah ada
                Sequel.mengedit("label_tb", "no_rkm_medis='" + noRM + "'", 
                    "hasil_akhir='" + hasilAkhir + "', id_tb_03='" + idTB03 + "', tanggal_update=NOW()");
                saveCache(noRM, hasilAkhir, idTB03);
                System.out.println("Label TB updated: " + noRM + " = " + hasilAkhir + " (ID TB 03: " + idTB03 + ")");
            } else {
                // Insert data baru
                Sequel.menyimpan("label_tb", "'" + noRM + "','" + hasilAkhir + "','" + idTB03 + "',NOW()", "Label TB");
                saveCache(noRM, hasilAkhir, idTB03);
                System.out.println("Label TB inserted: " + noRM + " = " + hasilAkhir + " (ID TB 03: " + idTB03 + ")");
            }
        } catch (Exception e) {
            System.out.println("Error update label TB: " + e);
        }
    }
}