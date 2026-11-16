package rekammedis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Penyusun HTML Partograf (Lembar 1 + Lembar 2) dari TABEL WEB untuk Riwayat Perawatan.
 * Grafik ditempel sebagai PNG hitam-putih (PartografWebGrafik, aturan sama dengan lembar1.php).
 */
public final class PartografWebHTML {

    private PartografWebHTML() {}

    /** true bila ada data partograf web untuk kunjungan ini. */
    public static boolean ada(Connection k, String noRawat) {
        return hitung(k, "partograf_identitas", noRawat) + hitung(k, "partograf_kala12", noRawat)
                + hitung(k, "partograf_catatan_persalinan", noRawat) + hitung(k, "partograf_observasi_kala4", noRawat) > 0;
    }

    private static int hitung(Connection k, String tabel, String noRawat) {
        try (PreparedStatement ps = k.prepareStatement("select count(*) from " + tabel + " where no_rawat=?")) {
            ps.setString(1, noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (Exception e) {
            return 0;   // tabel belum ada di database ini
        }
    }

    /**
     * Isi HTML (tanpa tag html/body).
     * @param kelasTabel class CSS tabel milik halaman pemanggil (mis. "tbl_form")
     * @param warnaJudul warna latar sel judul kolom (mis. "#FFFAF8")
     * @param folderGambar folder sementara untuk PNG grafik
     * @param lebarGambar lebar gambar grafik (px)
     */
    public static String html(Connection k, String noRawat, String kelasTabel, String warnaJudul, String folderGambar, int lebarGambar) {
        StringBuilder h = new StringBuilder();
        String tbl = "<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='" + kelasTabel + "'>";
        String th = "<td valign='middle' align='center' bgcolor='" + warnaJudul + "'>";
        SimpleDateFormat fTampil = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        try {
            PartografWebDao.Identitas id = PartografWebDao.identitas(k, noRawat);
            List<Map<String, Object>> baris = PartografWebDao.kala12(k, noRawat);
            Map<String, String> c = PartografWebDao.catatan(k, noRawat);
            List<Map<String, String>> k4 = PartografWebDao.kala4(k, noRawat);
            java.util.Date mulai = PartografWebDao.waktuMulai(id, baris);

            // ================= LEMBAR 1 =================
            h.append("<b>I. PARTOGRAF WHO (LEMBAR 1)</b>").append(tbl);
            if (id != null || mulai != null) {
                h.append("<tr><td width='50%'>Waktu mulai observasi : ").append(e(mulai == null ? "-" : fTampil.format(mulai)))
                 .append("</td><td width='50%'>Petugas : ").append(e(id == null ? "" : id.nip + " " + PartografWebDao.namaPetugas(k, id.nip)))
                 .append("</td></tr><tr><td>Ketuban pecah sejak : ").append(e(id == null || id.ketubanPecah.isEmpty() ? "-" : tglWaktu(id.ketubanPecah)))
                 .append("</td><td>Mulas sejak : ").append(e(id == null || id.mulesSejak.isEmpty() ? "-" : tglWaktu(id.mulesSejak)))
                 .append("</td></tr>");
                if (id != null && !id.catatan.isEmpty()) h.append("<tr><td colspan='2'>Keterangan : ").append(e(id.catatan)).append("</td></tr>");
            } else {
                h.append("<tr><td>Data waktu mulai observasi belum diisi.</td></tr>");
            }
            h.append("</table>");

            PartografWebGrafik.Data d = PartografWebGrafik.bentuk(mulai, baris);
            if (!d.obs.isEmpty()) {
                String img = simpanGambar(d, noRawat, folderGambar);
                if (!img.isEmpty()) {
                    int tinggi = (int) Math.round(lebarGambar * PartografWebGrafik.H / (double) PartografWebGrafik.W);
                    h.append(tbl).append("<tr><td align='center'><img src='").append(img).append("' width='").append(lebarGambar)
                     .append("' height='").append(tinggi).append("'></td></tr></table>");
                }
                if (d.jamTerakhir() > 16) h.append("<i>Observasi melewati 16 jam; titik setelah jam ke-16 tidak tergambar pada grafik.</i>");

                h.append(tbl).append("<tr>")
                 .append(th).append("No.</td>").append(th).append("Waktu</td>").append(th).append("Menit</td>").append(th).append("DJJ</td>")
                 .append(th).append("Air<br>Ketuban</td>").append(th).append("Molase</td>").append(th).append("Pembukaan<br>(cm)</td>")
                 .append(th).append("Turun<br>Kepala</td>").append(th).append("Kontraksi</td>").append(th).append("Nadi</td>")
                 .append(th).append("TD</td>").append(th).append("Suhu</td>").append(th).append("Oksitosin<br>U/L (tts)</td>")
                 .append(th).append("Urine<br>Prot/Ase/Vol</td>").append(th).append("Obat &amp;<br>Cairan IV</td>")
                 .append(th).append("Petugas</td></tr>");
                int no = 1;
                for (Map<String, Object> r : baris) {
                    java.util.Date w = (java.util.Date) r.get("tgl_jam");
                    long menit = PartografWebGrafik.menit(PartografWebGrafik.acuan(mulai, baris), w);
                    String freq = s(r, "kontraksi_freq"), pemb = s(r, "pembukaan_serviks"), td = s(r, "tensi");
                    h.append("<tr>").append(c(String.valueOf(no++))).append("<td valign='top'>").append(e(fTampil.format(w))).append("</td>")
                     .append(c(String.valueOf(menit))).append(c(s(r, "djj"))).append(c(s(r, "air_ketuban"))).append(c(s(r, "moulage")))
                     .append(c(pemb)).append(c(pemb.isEmpty() ? "" : s(r, "penurunan_kepala") + "/5"))
                     .append(c(freq.isEmpty() ? "" : freq + "x " + s(r, "kontraksi_durasi") + " dtk")).append(c(s(r, "nadi")))
                     .append(c(td.equals("0/0") ? "" : td)).append(c(s(r, "suhu")))
                     .append(c(s(r, "oksitosin").isEmpty() ? "" : s(r, "oksitosin") + " (" + s(r, "oksitosin_tetes") + ")"))
                     .append(c(gabung("/", s(r, "protein_urin"), s(r, "aseton"), s(r, "volume_urin"))))
                     .append("<td valign='top'>").append(e(gabung(" ", s(r, "obat_lain"), s(r, "cairan_iv")))).append("</td>")
                     .append("<td valign='top'>").append(e(s(r, "nama_petugas"))).append("</td></tr>");
                }
                h.append("</table>");
                boolean adaCatatan = false;
                StringBuilder ct = new StringBuilder(tbl);
                ct.append("<tr>").append(th).append("Waktu</td>").append(th).append("Catatan Tambahan Persalinan</td></tr>");
                for (Map<String, Object> r : baris) {
                    if (!s(r, "catatan_kala12").isEmpty()) {
                        adaCatatan = true;
                        ct.append("<tr>").append(c(s(r, "jam").substring(0, 5))).append("<td valign='top'>").append(e(s(r, "catatan_kala12"))).append("</td></tr>");
                    }
                }
                if (adaCatatan) h.append(ct).append("</table>");
            } else {
                h.append(tbl).append("<tr><td>Belum ada observasi partograf.</td></tr></table>");
            }

            // ================= LEMBAR 2 =================
            h.append("<br><b>II. CATATAN PERSALINAN (LEMBAR 2)</b>").append(tbl);
            if (c == null) {
                h.append("<tr><td>Catatan persalinan belum diisi.</td></tr>");
                String t4 = tabelKala4(k4, kelasTabel, warnaJudul);
                if (!t4.isEmpty()) h.append("<tr><td><b>KALA IV</b>").append(t4).append("</td></tr>");
            } else {
                Map<String, String> m = new LinkedHashMap<>();
                judul(h, "DATA UMUM PERSALINAN");
                m.put("1. Tanggal Persalinan", tglId(c.get("tgl")));
                m.put("2. Nama Bidan Penanggung Jawab", c.get("nama_petugas"));
                m.put("Gravida / Para / Abortus", gabung(" / ", c.get("gravida"), c.get("para"), c.get("abortus")));
                m.put("3. Tempat Persalinan", c.get("tempat_persalinan"));
                m.put("4. Alamat Tempat Bersalin", c.get("alamat_tempat_bersalin"));
                m.put("5. Catatan Rujukan Kala", c.get("catatan_rujukan_kala"));
                m.put("6. Alasan Merujuk", c.get("alasan_merujuk"));
                m.put("7. Tempat Rujukan", c.get("tempat_merujuk"));
                m.put("8. Pendamping Saat Merujuk", c.get("pendamping_saat_merujuk"));
                isi(h, m);

                judul(h, "KALA I");
                m = new LinkedHashMap<>();
                m.put("9. Partograf Melewati Garis Waspada", c.get("garis_waspada"));
                m.put("10. Masalah Lain", c.get("masalah_kala1"));
                m.put("11. Penatalaksanaan Masalah Tersebut", c.get("penatalaksanaan_kala1"));
                m.put("12. Hasilnya", c.get("hasil_kala1"));
                isi(h, m);

                judul(h, "KALA II");
                m = new LinkedHashMap<>();
                m.put("13. Episiotomi", ket(c.get("episiotomi"), "Indikasi", c.get("indikasi_episiotomi")));
                m.put("14. Pendamping Saat Persalinan", c.get("pendamping"));
                m.put("15. Gawat Janin", ket(c.get("gawat_janin"), "Tindakan", daftar(c.get("tindakan_gawat_janin"))));
                m.put("16. Distosia Bahu", ket(c.get("distosia_bahu"), "Tindakan", daftar(c.get("tindakan_distosia"))));
                m.put("17. Masalah Lain", c.get("masalah_kala2"));
                m.put("18. Penatalaksanaan Masalah Tersebut", c.get("penatalaksanaan_kala2"));
                m.put("19. Hasilnya", c.get("hasil_kala2"));
                isi(h, m);

                judul(h, "KALA III");
                m = new LinkedHashMap<>();
                m.put("20. Lama Kala III", satuan(c.get("lama_kala3"), "menit"));
                m.put("21. Pemberian Oksitosin 10 IU", gabung(", ", c.get("oksitosin_100"),
                        s(c.get("waktu_oksitosin_100")).isEmpty() ? "" : "waktu " + c.get("waktu_oksitosin_100") + " menit",
                        s(c.get("alasan_tidak_oksitosin_100")).isEmpty() ? "" : "alasan: " + c.get("alasan_tidak_oksitosin_100")));
                m.put("22. Pemberian Ulang Oksitosin (2x)", ket(c.get("oksitosin_lain"), "Alasan", c.get("alasan_tidak_oksitosin_lain")));
                m.put("23. Penegangan Tali Pusat Terkendali", ket(c.get("penegang_tali"), "Alasan", c.get("alasan_tidak_penegang")));
                m.put("24. Masase Fundus Uteri", ket(c.get("masase_fundus"), "Alasan", c.get("alasan_tidak_masase")));
                m.put("25. Plasenta Lahir Lengkap", ket(c.get("plasenta_lengkap"), "Tindakan", daftar(c.get("tindakan_plasenta_tidak_lengkap"))));
                m.put("26. Plasenta Tidak Lahir > 30 Menit", ket(c.get("plasenta_tidak_lahir_30"), "Tindakan", daftar(c.get("tindakan_plasenta_tidak_lahir"))));
                m.put("27. Laserasi", ket(c.get("laserasi"), "Lokasi", c.get("lokasi_laserasi")));
                m.put("28. Derajat Laserasi Perineum", c.get("derajat_laserasi"));
                m.put("29. Atonia Uteri", ket(c.get("atonia_uteri"), "Tindakan", daftar(c.get("tindakan_atonia"))));
                m.put("30. Jumlah Perdarahan", satuan(c.get("jumlah_perdarahan"), "ml"));
                m.put("31. Masalah Lainnya", c.get("masalah_kala3"));
                m.put("32. Penatalaksanaan Masalah Tersebut", c.get("penatalaksanaan_kala3"));
                m.put("33. Hasilnya", c.get("hasil_kala3"));
                isi(h, m);

                judul(h, "BAYI BARU LAHIR");
                m = new LinkedHashMap<>();
                String lk = s(c.get("lingkar_kepala"));
                try { if (!lk.isEmpty()) lk = String.valueOf(Double.parseDouble(lk)).replaceAll("\\.0$", ""); } catch (Exception ex) { }
                m.put("34-35. Berat / Panjang / Lingkar Kepala", gabung(" / ", satuan(c.get("berat_badan_bayi"), "gr"), satuan(c.get("panjang_badan_bayi"), "cm"), satuan(lk, "cm")));
                String jk = s(c.get("jenis_kelamin_bayi"));
                m.put("36. Jenis Kelamin", jk.equals("L") ? "Laki-laki" : jk.equals("P") ? "Perempuan" : jk);
                m.put("37. Penilaian Bayi Baru Lahir", c.get("penilaian_bayi"));
                String lahir = s(c.get("bayi_lahir"));
                m.put("38. Bayi Lahir", ket(lahir, "Tindakan", lahir.equals("Asfiksia")
                        ? gabung(", ", c.get("tindakan_asfiksia"), c.get("tindakan_asfiksia_lain")) : c.get("tindakan_bayi")));
                m.put("Cacat Bawaan", c.get("cacat_bawaan"));
                m.put("Hipotermi, Tindakan", daftar(c.get("hipotermi_tindakan")));
                m.put("39. Pemberian ASI", gabung(", ", c.get("pemberian_asi"),
                        s(c.get("waktu_pemberian_asi")).isEmpty() ? "" : "waktu " + c.get("waktu_pemberian_asi") + " jam setelah lahir",
                        s(c.get("alasan_tidak_asi")).isEmpty() ? "" : "alasan: " + c.get("alasan_tidak_asi")));
                m.put("40. Masalah Lain", c.get("masalah_lain_bayi"));
                m.put("Hasilnya", c.get("hasilnya_bayi"));
                isi(h, m);

                judul(h, "KALA IV");
                String t4 = tabelKala4(k4, kelasTabel, warnaJudul);
                if (!t4.isEmpty()) h.append("<tr><td colspan='2'>").append(t4).append("</td></tr>");
                m = new LinkedHashMap<>();
                m.put("Masalah Kala IV", c.get("masalah_kala4"));
                m.put("Penatalaksanaan", c.get("penatalaksanaan_kala4"));
                m.put("Hasil Akhir Kala IV", c.get("hasilnya_kala4"));
                isi(h, m);
                h.append("<tr><td colspan='2'>Bidan : ").append(e(c.get("nip"))).append(" ").append(e(c.get("nama_petugas"))).append("</td></tr>");
            }
            h.append("</table>");
        } catch (Exception ex) {
            System.out.println("Notif Partograf Web HTML : " + ex);
            h.append("<font color='red'>Gagal memuat partograf: ").append(e(ex.getMessage())).append("</font>");
        }
        return h.toString();
    }

    private static String tabelKala4(List<Map<String, String>> k4, String kelasTabel, String warnaJudul) {
        if (k4.isEmpty()) return "";
        String th = "<td valign='middle' align='center' bgcolor='" + warnaJudul + "'>";
        StringBuilder h = new StringBuilder("<table width='100%' border='0' align='center' cellpadding='3px' cellspacing='0' class='" + kelasTabel + "'><tr>");
        h.append(th).append("Jam Ke</td>").append(th).append("Waktu</td>").append(th).append("Tekanan Darah</td>").append(th).append("Nadi</td>")
         .append(th).append("Suhu</td>").append(th).append("Tinggi Fundus Uteri</td>").append(th).append("Kontraksi Uterus</td>")
         .append(th).append("Kandung Kemih</td>").append(th).append("Perdarahan</td></tr>");
        int n = 1;
        for (Map<String, String> b : k4) {
            h.append("<tr>").append(c(String.valueOf(n++))).append(c(b.get("waktu"))).append(c(b.get("tekanan_darah"))).append(c(b.get("nadi")))
             .append(c(b.get("suhu"))).append(c(b.get("tfu"))).append(c(b.get("kontraksi_uterus"))).append(c(b.get("kandung_kemih")))
             .append(c(b.get("perdarahan"))).append("</tr>");
        }
        return h.append("</table>").toString();
    }

    /** Simpan grafik hitam-putih sebagai PNG; kembalikan URI file atau "" bila gagal. */
    private static String simpanGambar(PartografWebGrafik.Data d, String noRawat, String folderGambar) {
        try {
            java.io.File folder = new java.io.File(folderGambar);
            if (!folder.exists()) folder.mkdirs();
            java.io.File file = new java.io.File(folder, "partografweb_" + noRawat.replaceAll("[^A-Za-z0-9]", "") + ".png");
            javax.imageio.ImageIO.write(PartografWebGrafik.gambar(d, 2), "png", file);
            return file.toURI().toString();
        } catch (Exception ex) {
            System.out.println("Notif Grafik Partograf Web HTML : " + ex);
            return "";
        }
    }

    // ---------- helper ----------
    private static void judul(StringBuilder h, String t) {
        h.append("<tr><td colspan='2'><b>").append(t).append("</b></td></tr>");
    }

    private static void isi(StringBuilder h, Map<String, String> m) {
        for (Map.Entry<String, String> x : m.entrySet()) {
            String v = x.getValue() == null ? "" : x.getValue().trim();
            h.append("<tr><td width='30%' valign='top'>").append(e(x.getKey())).append("</td><td valign='top'>: ")
             .append(v.isEmpty() ? "-" : e(v)).append("</td></tr>");
        }
    }

    private static String daftar(String v) {
        if (v == null || v.trim().isEmpty()) return "";
        String[] p = v.split("\\|");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.length; i++) {
            if (p[i].trim().isEmpty()) continue;
            if (sb.length() > 0) sb.append("; ");
            sb.append((char) ('a' + i)).append(". ").append(p[i].trim());
        }
        return sb.toString();
    }

    private static String satuan(String v, String sat) {
        return v == null || v.trim().isEmpty() ? "" : v.trim() + " " + sat;
    }

    private static String ket(String nilai, String label, String keterangan) {
        String n = nilai == null ? "" : nilai.trim(), k = keterangan == null ? "" : keterangan.trim();
        return k.isEmpty() ? n : (n.isEmpty() ? "" : n + ", ") + label + ": " + k;
    }

    private static String gabung(String sep, String... v) {
        StringBuilder b = new StringBuilder();
        for (String x : v) {
            if (x == null || x.trim().isEmpty()) continue;
            if (b.length() > 0) b.append(sep);
            b.append(x.trim());
        }
        return b.toString();
    }

    private static String s(String v) {
        return v == null ? "" : v.trim();
    }

    private static String s(Map<String, Object> r, String k) {
        Object o = r.get(k);
        return o == null ? "" : o.toString().trim();
    }

    private static String tglId(String v) {
        v = v == null ? "" : v.trim();
        return v.matches("\\d{4}-\\d{2}-\\d{2}") ? v.substring(8, 10) + "-" + v.substring(5, 7) + "-" + v.substring(0, 4) : v;
    }

    private static String tglWaktu(String v) {
        v = v.replace('T', ' ');
        return v.length() >= 16 && v.charAt(4) == '-' ? tglId(v.substring(0, 10)) + v.substring(10) : v;
    }

    private static String c(String v) {
        return "<td valign='top' align='center'>" + e(v) + "</td>";
    }

    /** escape HTML (isian bebas petugas) */
    private static String e(String v) {
        if (v == null) return "";
        StringBuilder b = new StringBuilder(v.length() + 8);
        for (char ch : v.toCharArray()) {
            switch (ch) {
                case '<': b.append("&lt;"); break;
                case '>': b.append("&gt;"); break;
                case '&': b.append("&amp;"); break;
                case '\'': b.append("&#39;"); break;
                case '"': b.append("&quot;"); break;
                case '\n': b.append("<br>"); break;
                case '\r': break;
                default: b.append(ch);
            }
        }
        return b.toString();
    }
}
