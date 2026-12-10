package bridging;

import fungsi.koneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Catatan pelaporan nilai kritis laboratorium (salinan di sisi Khanza).
 *
 * Isinya mengikuti unsur dokumentasi yang lazim dipakai kebijakan pelaporan
 * nilai kritis: identitas hasil (tes, nilai, satuan, flag), waktu hasil
 * tersedia, waktu lapor, kepada siapa & jabatannya, lewat apa, read-back,
 * upaya yang gagal tersambung/eskalasi, dan petugas yang melapor.
 *
 * Status SELESAI = sudah dilaporkan & diisi lengkap. Status MENYUSUL = petugas
 * memilih "Lapor Nanti" (hasil dirilis dulu, rincian pelaporan diisi
 * belakangan) -- baris itu tetap tercatat supaya tidak terlupa, dan
 * waktu_lapor baru terisi saat dilengkapi.
 *
 * Sumber utama pelaporan jalur LIS tetap GeuLIS (POST /result/{id}/verify);
 * tabel ini salinan supaya bisa dilihat/dicetak dari Khanza.
 */
public class PelaporanKritisLab {

    public static final String SELESAI = "SELESAI";
    public static final String MENYUSUL = "MENYUSUL";

    private static boolean tabelSiap = false;

    /** Isian form pelaporan -- dipakai bersama jalur GeuLIS (verifikasiSemua) dan jalur manual (tombol di form input hasil). */
    public static class Isian {
        public String dilaporkanKe = "", jabatanPenerima = "", via = "", kronologi = "", instruksi = "", kondisi = "", catatan = "";
        public boolean readback = false;
        /** Alasan koreksi (wajib saat mengubah catatan SELESAI); dikirim sebagai "reason" ke GeuLIS /report/correct. */
        public String alasanKoreksi = "";
        /** true = petugas memilih "Lapor Nanti"; field penerima boleh kosong dan diisi belakangan. */
        public boolean tunda = false;
        /**
         * Waktu SEBENARNYA melapor ke penerima ("yyyy-MM-dd HH:mm:ss"), diisi petugas
         * (default: saat form dibuka). Bukan waktu input -- kalau lapor lewat telepon
         * lalu dicatat belakangan, jeda hasil->lapor yang tercatat harus jeda yang nyata.
         * null = pakai waktu saat disimpan.
         */
        public String waktuLapor = null;
    }

    private static final java.text.SimpleDateFormat FMT_TAMPIL = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm");
    private static final java.text.SimpleDateFormat FMT_DB = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /** Satu baris catatan untuk daftar riwayat / edit. */
    public static class Baris {
        public long id;
        public String noorder, noRawat, noRm, pasien, namaTes, nilai, satuan, status, dilaporkanKe, jabatan, via,
            kronologi, instruksi, kondisi, petugas, catatan, riwayatUbah, resultIdLis, pelaporKode;
        public boolean readback;
        public Timestamp waktuDicatat, waktuLapor, waktuHasil;
    }

    /** Satu baris pelaporan yang masih menyusul. */
    public static class Tertunda {
        public long id;
        public String namaTes, nilai, satuan, resultIdLis;
    }

    /**
     * Dialog form pelaporan nilai kritis. @param ringkasanHtml blok HTML hasil
     * yang dilaporkan, ditampilkan di atas form (boleh kosong).
     * @param bolehTunda tampilkan tombol "Lapor Nanti" (tidak perlu saat
     *        melengkapi pelaporan yang memang sudah ditunda sebelumnya).
     * @return isian yang sudah divalidasi, atau null kalau dibatalkan / "Dilaporkan ke" kosong (kecuali ditunda).
     */
    /** Area teks beberapa baris untuk isian panjang; Tab/Shift+Tab memindahkan fokus (bukan menyisipkan tab). */
    private static javax.swing.JTextArea buatArea() {
        javax.swing.JTextArea ta = new widget.TextArea(3, 36);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        java.awt.KeyboardFocusManager fm = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager();
        ta.setFocusTraversalKeys(java.awt.KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, fm.getDefaultFocusTraversalKeys(java.awt.KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS));
        ta.setFocusTraversalKeys(java.awt.KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, fm.getDefaultFocusTraversalKeys(java.awt.KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS));
        return ta;
    }

    private static javax.swing.JScrollPane bungkusArea(javax.swing.JTextArea ta) {
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(ta, javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setPreferredSize(new java.awt.Dimension(420, 66));
        return sp;
    }

    private static void tambahBaris(javax.swing.JPanel p, java.awt.Component c, double bobotY) {
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.gridx = 0;
        g.gridy = java.awt.GridBagConstraints.RELATIVE;
        g.weightx = 1;
        g.weighty = bobotY;
        g.fill = bobotY > 0 ? java.awt.GridBagConstraints.BOTH : java.awt.GridBagConstraints.HORIZONTAL;
        g.anchor = java.awt.GridBagConstraints.NORTHWEST;
        g.insets = new java.awt.Insets(c instanceof javax.swing.JLabel ? 6 : 0, 0, 2, 0);
        p.add(c, g);
    }

    private static String pilihanVia(javax.swing.JRadioButton[] rb, String[] nama) {
        for (int i = 0; i < rb.length; i++) if (rb[i].isSelected()) return nama[i];
        return "";
    }

    public static Isian mintaIsian(String ringkasanHtml, boolean bolehTunda) {
        return mintaIsian(ringkasanHtml, bolehTunda, null, null);
    }

    /**
     * @param awal        isian awal untuk diedit (null = form kosong; waktu lapor default sekarang)
     * @param labelSimpan teks tombol simpan (null = "Simpan Pelaporan")
     * Kalau validasi gagal ("Dilaporkan ke" kosong / waktu salah format) form dibuka lagi
     * dengan isian terakhir -- petugas tidak perlu mengetik ulang dari awal.
     */
    public static Isian mintaIsian(String ringkasanHtml, boolean bolehTunda, Isian awal, String labelSimpan) {
        return mintaIsian(ringkasanHtml, bolehTunda, awal, labelSimpan, false);
    }

    /** @param mintaAlasan tampilkan kolom "Alasan koreksi" (wajib) -- dipakai saat mengubah catatan yang sudah SELESAI. */
    public static Isian mintaIsian(String ringkasanHtml, boolean bolehTunda, Isian awal, String labelSimpan, boolean mintaAlasan) {
        Isian isi = awal;
        while (true) {
            boolean[] galat = new boolean[1];
            Isian hasil = tampilkanForm(ringkasanHtml, bolehTunda, isi, labelSimpan == null ? "Simpan Pelaporan" : labelSimpan, galat, mintaAlasan);
            if (hasil == null) return null;
            if (!galat[0]) return hasil;
            isi = hasil;
        }
    }

    private static Isian tampilkanForm(String ringkasanHtml, boolean bolehTunda, Isian awal, String labelSimpan, boolean[] galat, boolean mintaAlasan) {
        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridBagLayout());
        javax.swing.JTextField tKe = new widget.TextBox();
        javax.swing.JTextField tJabatan = new widget.TextBox();
        // cara melapor: pilihan baku supaya penulisannya seragam; "Lainnya" membuka kolom isian sendiri
        final String[] caraBaku = {"Telepon", "WA", "Tatap Muka", "Lainnya"};
        javax.swing.JRadioButton[] rVia = new javax.swing.JRadioButton[caraBaku.length];
        javax.swing.ButtonGroup gVia = new javax.swing.ButtonGroup();
        javax.swing.JPanel pVia = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        for (int i = 0; i < caraBaku.length; i++) {
            rVia[i] = new javax.swing.JRadioButton(caraBaku[i]);
            gVia.add(rVia[i]);
            pVia.add(rVia[i]);
        }
        rVia[0].setSelected(true);
        final javax.swing.JTextField tViaLain = new widget.TextBox(14);
        tViaLain.setEnabled(false);
        rVia[3].addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent e) {
                tViaLain.setEnabled(e.getStateChange() == java.awt.event.ItemEvent.SELECTED);
                if (tViaLain.isEnabled()) tViaLain.requestFocusInWindow();
            }
        });
        pVia.add(tViaLain);
        javax.swing.JCheckBox cReadback = new javax.swing.JCheckBox("Read-back: penerima sudah mengulang hasil & dikonfirmasi benar");
        // kronologi/upaya dan catatan bisa panjang dan beberapa baris: pakai area teks, bukan satu baris
        javax.swing.JTextArea tUpaya = buatArea();
        javax.swing.JTextArea tInstruksi = buatArea();
        javax.swing.JTextField tKondisi = new widget.TextBox();
        // ketik beberapa huruf nama/NIK/jabatan -> saran dari data pegawai; memilih saran mengisi jabatan/lokasi otomatis
        // (teks bebas tetap boleh, mis. penerima dari luar rumah sakit)
        // diisi SEBELUM autocomplete dipasang supaya mengisi awal tidak memunculkan popup saran
        if (awal != null) tKe.setText(awal.dilaporkanKe);
        fungsi.AutoCompletePegawai.pasang(tKe, new fungsi.AutoCompletePegawai.PilihListener() {
            public void dipilih(fungsi.AutoCompletePegawai.Hasil h) {
                if (tJabatan.getText().trim().equals("")) tJabatan.setText(h.jabatanLengkap());
            }
        });
        tambahBaris(panel, new javax.swing.JLabel("Dilaporkan ke (wajib): ketik nama/NIK, lalu pilih dari data pegawai"), 0);
        tambahBaris(panel, tKe, 0);
        tambahBaris(panel, new javax.swing.JLabel("Jabatan/lokasi penerima (mis. dr. DPJP, perawat IGD):"), 0);
        tambahBaris(panel, tJabatan, 0);
        // Waktu sebenarnya melapor (default sekarang; ubah kalau melapor lebih dulu & dicatat belakangan)
        final javax.swing.JTextField tWaktu = new widget.TextBox();
        String waktuAwal = FMT_TAMPIL.format(new java.util.Date());
        if (awal != null) {
            tJabatan.setText(awal.jabatanPenerima);
            tUpaya.setText(awal.kronologi);
            tInstruksi.setText(awal.instruksi);
            tKondisi.setText(awal.kondisi);
            cReadback.setSelected(awal.readback);
            if (awal.waktuLapor != null && !awal.waktuLapor.trim().equals("")) {
                try { waktuAwal = FMT_TAMPIL.format(FMT_DB.parse(awal.waktuLapor)); } catch (Exception ignore) { }
            }
            String v = awal.via == null ? "" : awal.via.trim();
            boolean baku = false;
            for (int i = 0; i < 3; i++) if (caraBaku[i].equalsIgnoreCase(v)) { rVia[i].setSelected(true); baku = true; }
            if (!baku && !v.equals("")) { rVia[3].setSelected(true); tViaLain.setText(v); }
        }
        tWaktu.setText(waktuAwal);
        tambahBaris(panel, new javax.swing.JLabel("Waktu melapor ke penerima (dd-MM-yyyy HH:mm) -- isi waktu sebenarnya:"), 0);
        tambahBaris(panel, tWaktu, 0);
        tambahBaris(panel, new javax.swing.JLabel("Dilaporkan lewat:"), 0);
        tambahBaris(panel, pVia, 0);
        tambahBaris(panel, cReadback, 0);
        tambahBaris(panel, new javax.swing.JLabel("Kronologi (jam & urutan, termasuk upaya gagal/eskalasi), mis. 11.00 WA ke dr. X:"), 0);
        tambahBaris(panel, bungkusArea(tUpaya), 1);
        tambahBaris(panel, new javax.swing.JLabel("Instruksi tindak lanjut dari penerima (mis. transfusi, cek ulang 6 jam):"), 0);
        tambahBaris(panel, bungkusArea(tInstruksi), 1);
        tambahBaris(panel, new javax.swing.JLabel("Kondisi pasien saat dilaporkan (opsional, mis. sadar, TTV stabil):"), 0);
        tambahBaris(panel, tKondisi, 0);
        final javax.swing.JTextField tAlasan = new widget.TextBox();
        if (mintaAlasan) {
            if (awal != null && awal.alasanKoreksi != null) tAlasan.setText(awal.alasanKoreksi);
            tambahBaris(panel, new javax.swing.JLabel("Alasan koreksi (wajib, tercatat di riwayat & dikirim ke GeuLIS), mis. salah ketik nama penerima:"), 0);
            tambahBaris(panel, tAlasan, 0);
        }

        javax.swing.JPanel isi = new javax.swing.JPanel(new java.awt.BorderLayout(0, 8));
        if (ringkasanHtml != null && !ringkasanHtml.equals("")) {
            isi.add(new javax.swing.JLabel(ringkasanHtml), java.awt.BorderLayout.NORTH);
        }
        isi.add(panel, java.awt.BorderLayout.CENTER);

        Object[] pilihan = bolehTunda ? new Object[]{labelSimpan, "Lapor Nanti", "Batal"} : new Object[]{labelSimpan, "Batal"};
        int pilih = javax.swing.JOptionPane.showOptionDialog(null, isi, "Pelaporan Nilai Kritis (PMK 43/2013)",
            javax.swing.JOptionPane.DEFAULT_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE, null, pilihan, pilihan[0]);
        boolean tunda = bolehTunda && pilih == 1;
        boolean simpan = pilih == 0;
        if (!simpan && !tunda) return null;

        Isian r = new Isian();
        r.tunda = tunda;
        r.dilaporkanKe = tKe.getText().trim();
        r.jabatanPenerima = tJabatan.getText().trim();
        r.via = rVia[3].isSelected() ? tViaLain.getText().trim() : pilihanVia(rVia, caraBaku);
        r.readback = cReadback.isSelected();
        r.kronologi = tUpaya.getText().trim().replace('\t', ' ');
        r.instruksi = tInstruksi.getText().trim().replace('\t', ' ');
        r.kondisi = tKondisi.getText().trim().replace('\t', ' ');
        r.alasanKoreksi = tAlasan.getText().trim();

        // Waktu melapor: dibaca dari kolomnya; tidak berlaku untuk "Lapor Nanti" (belum melapor).
        if (!tunda) {
            try {
                java.util.Date w = FMT_TAMPIL.parse(tWaktu.getText().trim());
                if (w.getTime() > System.currentTimeMillis() + 5 * 60 * 1000L) {
                    javax.swing.JOptionPane.showMessageDialog(null, "Waktu melapor tidak boleh di masa depan.");
                    galat[0] = true;
                    return r;
                }
                r.waktuLapor = FMT_DB.format(w);
            } catch (Exception e) {
                javax.swing.JOptionPane.showMessageDialog(null, "Format waktu melapor harus dd-MM-yyyy HH:mm, mis. 12-10-2026 14:05.");
                galat[0] = true;
                return r;
            }
        }
        if (simpan && mintaAlasan && r.alasanKoreksi.equals("")) {
            javax.swing.JOptionPane.showMessageDialog(null, "Alasan koreksi wajib diisi.");
            galat[0] = true;
            return r;
        }
        if (simpan && r.dilaporkanKe.equals("")) {
            javax.swing.JOptionPane.showMessageDialog(null, "\"Dilaporkan ke\" wajib diisi. Kalau belum sempat melapor, pilih \"Lapor Nanti\".");
            galat[0] = true;
            return r;
        }
        return r;
    }

    private static synchronized void pastikanTabel(Connection koneksi) {
        if (tabelSiap) return;
        try (Statement st = koneksi.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS pelaporan_nilai_kritis_lab ("
                + "id BIGINT NOT NULL AUTO_INCREMENT,"
                + "noorder VARCHAR(40) NOT NULL,"
                + "no_rawat VARCHAR(17) NULL,"
                + "result_id_lis VARCHAR(20) NULL,"
                + "id_template VARCHAR(15) NULL,"
                + "nama_tes VARCHAR(200) NULL,"
                + "nilai VARCHAR(100) NULL,"
                + "satuan VARCHAR(50) NULL,"
                + "flag VARCHAR(20) NULL,"
                + "waktu_hasil DATETIME NULL,"
                + "waktu_dicatat DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "status_lapor VARCHAR(10) NOT NULL DEFAULT 'SELESAI',"
                + "waktu_lapor DATETIME NULL,"
                + "dilaporkan_ke VARCHAR(100) NULL,"
                + "jabatan_penerima VARCHAR(100) NULL,"
                + "via VARCHAR(50) NULL,"
                + "readback TINYINT(1) NOT NULL DEFAULT 0,"
                + "kronologi TEXT NULL,"
                + "petugas_pelapor VARCHAR(100) NULL,"
                + "instruksi TEXT NULL,"
                + "kondisi_pasien TEXT NULL,"
                + "catatan TEXT NULL,"
                + "pelapor_kode VARCHAR(100) NULL,"
                + "diubah_oleh VARCHAR(100) NULL,"
                + "diubah_pada DATETIME NULL,"
                + "riwayat_ubah TEXT NULL,"
                + "PRIMARY KEY (id),"
                + "KEY idx_noorder (noorder),"
                + "KEY idx_no_rawat (no_rawat),"
                + "KEY idx_status (status_lapor)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            // Migrasi untuk tabel versi awal (sebelum ada "Lapor Nanti"):
            // tiap perintah dicoba terpisah, error "kolom sudah ada / sudah
            // nullable" diabaikan.
            String[] migrasi = {
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN waktu_dicatat DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP",
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN status_lapor VARCHAR(10) NOT NULL DEFAULT 'SELESAI'",
                "ALTER TABLE pelaporan_nilai_kritis_lab MODIFY waktu_lapor DATETIME NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab MODIFY dilaporkan_ke VARCHAR(100) NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab CHANGE upaya_gagal kronologi TEXT NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN instruksi TEXT NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN kondisi_pasien TEXT NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN pelapor_kode VARCHAR(100) NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN diubah_oleh VARCHAR(100) NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN diubah_pada DATETIME NULL",
                "ALTER TABLE pelaporan_nilai_kritis_lab ADD COLUMN riwayat_ubah TEXT NULL"
            };
            for (String m : migrasi) {
                try { st.executeUpdate(m); } catch (Exception ignore) { }
            }
            tabelSiap = true;
        } catch (Exception e) {
            System.out.println("Notif buat tabel pelaporan_nilai_kritis_lab : " + e);
        }
    }

    /** Parse "2026-09-17 11:32:42" / "2026-09-17T11:32:42.000Z"; null kalau tidak terbaca. */
    private static Timestamp parseWaktu(String s) {
        if (s == null) return null;
        String t = s.trim().replace('T', ' ');
        if (t.endsWith("Z")) t = t.substring(0, t.length() - 1);
        int titik = t.indexOf('.');
        if (titik > 0) t = t.substring(0, titik);
        try {
            return Timestamp.valueOf(t);
        } catch (Exception e) {
            return null;
        }
    }

    /** Waktu lapor yang diisi petugas; kalau kosong/tak terbaca, waktu sekarang. */
    private static Timestamp waktuLaporTs(Isian isian) {
        Timestamp t = parseWaktu(isian.waktuLapor);
        return t != null ? t : new Timestamp(System.currentTimeMillis());
    }

    /**
     * @param noRawatLangsung diisi untuk input manual (tanpa order); kosong = dicari dari permintaan_lab lewat noorder.
     * @param isian isian form (jika isian.tunda, status MENYUSUL dan waktu_lapor dikosongkan sampai dilengkapi).
     */
    public static boolean simpan(String noorder, String noRawatLangsung, String idTemplate, String resultIdLis, String namaTes,
                                 String nilai, String satuan, String flag, String waktuHasil,
                                 Isian isian, String petugasPelapor) {
        Connection koneksi = koneksiDB.condb();
        pastikanTabel(koneksi);
        String noRawat = noRawatLangsung == null ? "" : noRawatLangsung;
        if (noRawat.equals("") && noorder != null && !noorder.equals("")) {
            try (PreparedStatement ps = koneksi.prepareStatement("select no_rawat from permintaan_lab where noorder=?")) {
                ps.setString(1, noorder);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) noRawat = rs.getString(1);
                }
            } catch (Exception e) {
                System.out.println("Notif cari no_rawat pelaporan kritis : " + e);
            }
        }
        boolean tunda = isian.tunda;
        try (PreparedStatement ps = koneksi.prepareStatement(
                "insert into pelaporan_nilai_kritis_lab (noorder,no_rawat,result_id_lis,id_template,nama_tes,nilai,satuan,flag,"
                + "waktu_hasil,status_lapor,waktu_lapor,dilaporkan_ke,jabatan_penerima,via,readback,kronologi,petugas_pelapor,catatan,instruksi,kondisi_pasien,pelapor_kode) "
                + "values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, noorder == null ? "" : noorder);
            ps.setString(2, noRawat.equals("") ? null : noRawat);
            ps.setString(3, resultIdLis);
            ps.setString(4, idTemplate);
            ps.setString(5, namaTes);
            ps.setString(6, nilai);
            ps.setString(7, satuan);
            ps.setString(8, flag);
            ps.setTimestamp(9, parseWaktu(waktuHasil));
            ps.setString(10, tunda ? MENYUSUL : SELESAI);
            ps.setTimestamp(11, tunda ? null : waktuLaporTs(isian));
            ps.setString(12, tunda ? null : isian.dilaporkanKe);
            ps.setString(13, tunda ? null : isian.jabatanPenerima);
            ps.setString(14, tunda ? null : isian.via);
            ps.setInt(15, !tunda && isian.readback ? 1 : 0);
            ps.setString(16, isian.kronologi);
            ps.setString(17, petugasPelapor);
            ps.setString(18, isian.catatan);
            ps.setString(19, isian.instruksi);
            ps.setString(20, isian.kondisi);
            ps.setString(21, kodeLogin());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Notif simpan pelaporan nilai kritis : " + e);
            return false;
        }
    }

    private static final String SELECT_BARIS =
        "select k.*, p.no_rkm_medis as rm_pasien, p.nm_pasien as nama_pasien from pelaporan_nilai_kritis_lab k "
        + "left join reg_periksa r on r.no_rawat=k.no_rawat left join pasien p on p.no_rkm_medis=r.no_rkm_medis ";

    private static Baris dariRs(ResultSet rs) throws java.sql.SQLException {
        Baris b = new Baris();
        b.id = rs.getLong("id");
        b.noorder = rs.getString("noorder");
        b.noRawat = rs.getString("no_rawat");
        b.noRm = rs.getString("rm_pasien");
        b.pasien = rs.getString("nama_pasien");
        b.resultIdLis = rs.getString("result_id_lis");
        b.namaTes = rs.getString("nama_tes");
        b.nilai = rs.getString("nilai");
        b.satuan = rs.getString("satuan");
        b.status = rs.getString("status_lapor");
        b.dilaporkanKe = rs.getString("dilaporkan_ke");
        b.jabatan = rs.getString("jabatan_penerima");
        b.via = rs.getString("via");
        b.readback = rs.getInt("readback") == 1;
        b.kronologi = rs.getString("kronologi");
        b.instruksi = rs.getString("instruksi");
        b.kondisi = rs.getString("kondisi_pasien");
        b.petugas = rs.getString("petugas_pelapor");
        b.catatan = rs.getString("catatan");
        b.riwayatUbah = rs.getString("riwayat_ubah");
        b.pelaporKode = rs.getString("pelapor_kode");
        b.waktuDicatat = rs.getTimestamp("waktu_dicatat");
        b.waktuLapor = rs.getTimestamp("waktu_lapor");
        b.waktuHasil = rs.getTimestamp("waktu_hasil");
        return b;
    }

    /**
     * Daftar catatan untuk layar riwayat. @param dari/sampai tanggal dicatat (yyyy-MM-dd, boleh null = tanpa batas).
     * @param kata cari di no_rawat, no. RM, nama pasien, nama tes, dilaporkan ke (boleh kosong).
     */
    public static List<Baris> cari(String dari, String sampai, String kata, boolean hanyaMenyusul) {
        return cari(dari, sampai, kata, hanyaMenyusul, 500);
    }

    /** @param batas jumlah baris maksimum; 0 atau kurang = tanpa batas (untuk rekap/ekspor). */
    public static List<Baris> cari(String dari, String sampai, String kata, boolean hanyaMenyusul, int batas) {
        List<Baris> hasil = new ArrayList<Baris>();
        Connection koneksi = koneksiDB.condb();
        pastikanTabel(koneksi);
        StringBuilder sql = new StringBuilder(SELECT_BARIS + "where 1=1 ");
        List<String> param = new ArrayList<String>();
        if (dari != null && !dari.equals("")) { sql.append("and date(k.waktu_dicatat)>=? "); param.add(dari); }
        if (sampai != null && !sampai.equals("")) { sql.append("and date(k.waktu_dicatat)<=? "); param.add(sampai); }
        if (hanyaMenyusul) sql.append("and k.status_lapor='" + MENYUSUL + "' ");
        if (kata != null && !kata.trim().equals("")) {
            sql.append("and (k.no_rawat like ? or p.no_rkm_medis like ? or p.nm_pasien like ? or k.nama_tes like ? or k.dilaporkan_ke like ?) ");
            for (int i = 0; i < 5; i++) param.add("%" + kata.trim() + "%");
        }
        sql.append("order by k.id desc");
        if (batas > 0) sql.append(" limit " + batas);
        try (PreparedStatement ps = koneksi.prepareStatement(sql.toString())) {
            for (int i = 0; i < param.size(); i++) ps.setString(i + 1, param.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(dariRs(rs));
            }
        } catch (Exception e) {
            System.out.println("Notif cari riwayat pelaporan kritis : " + e);
        }
        return hasil;
    }

    public static Baris ambil(long id) {
        Connection koneksi = koneksiDB.condb();
        pastikanTabel(koneksi);
        try (PreparedStatement ps = koneksi.prepareStatement(SELECT_BARIS + "where k.id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return dariRs(rs);
            }
        } catch (Exception e) {
            System.out.println("Notif ambil pelaporan kritis : " + e);
        }
        return null;
    }

    /** Kode akun yang sedang login (akses.kode); dipakai sebagai identitas pembuat catatan. */
    private static String kodeLogin() {
        String k = fungsi.akses.getkode();
        return k == null ? "" : k.trim();
    }

    /**
     * Catatan hanya boleh DIUBAH oleh pembuatnya -- akun yang terakhir mengisi
     * isi pelaporan (menyimpan, atau melengkapi yang tadinya "Lapor Nanti").
     * Catatan lama tanpa pelapor_kode dicocokkan lewat nama petugas pelapor.
     */
    public static boolean bolehUbah(Baris b) {
        String kode = kodeLogin();
        if (kode.equals("") || b == null) return false;
        if (b.pelaporKode != null && !b.pelaporKode.trim().equals("")) return b.pelaporKode.trim().equalsIgnoreCase(kode);
        String nama = namaPetugasLogin(kode);
        return b.petugas != null && (b.petugas.trim().equalsIgnoreCase(nama.trim()) || b.petugas.trim().equalsIgnoreCase(kode));
    }

    private static String ubahLog(String label, String lama, String baru) {
        String l = lama == null ? "" : lama.trim();
        String b = baru == null ? "" : baru.trim();
        return l.equals(b) ? "" : label + ": '" + l + "' -> '" + b + "'; ";
    }

    /**
     * Ubah catatan yang SUDAH selesai dilaporkan. Perubahan dicatat di
     * riwayat_ubah (siapa, kapan, nilai lama -> baru) -- catatan pelaporan
     * adalah dokumen, jadi koreksinya harus terlacak, bukan menimpa diam-diam.
     * Pelapor asli (petugas_pelapor) dan waktu dicatat TIDAK berubah.
     * Untuk hasil dari LIS, koreksi dikirim juga ke GeuLIS (POST /result/{id}/report/correct,
     * alasan wajib); kalau gagal, salinan lokal tetap tersimpan dan riwayat ditandai TANDA_BELUM_SINKRON.
     *
     * @return 1 = tersimpan (dan terkirim ke GeuLIS bila hasil LIS), 2 = tersimpan lokal tapi GeuLIS belum menerima,
     *         0 = tidak ada yang berubah, -1 = gagal, -2 = bukan pembuat catatan
     */
    public static int ubah(long id, Isian baru, String petugas) {
        Baris lama = ambil(id);
        if (lama == null) return -1;
        if (!bolehUbah(lama)) return -2; // dicek di sini juga, bukan hanya di layar -- jangan bergantung pada UI
        Timestamp tsBaru = waktuLaporTs(baru);
        StringBuilder diff = new StringBuilder();
        diff.append(ubahLog("dilaporkan ke", lama.dilaporkanKe, baru.dilaporkanKe));
        diff.append(ubahLog("jabatan", lama.jabatan, baru.jabatanPenerima));
        diff.append(ubahLog("via", lama.via, baru.via));
        diff.append(ubahLog("read-back", lama.readback ? "ya" : "tidak", baru.readback ? "ya" : "tidak"));
        diff.append(ubahLog("kronologi", lama.kronologi, baru.kronologi));
        diff.append(ubahLog("instruksi", lama.instruksi, baru.instruksi));
        diff.append(ubahLog("kondisi pasien", lama.kondisi, baru.kondisi));
        diff.append(ubahLog("waktu lapor", lama.waktuLapor == null ? "" : FMT_TAMPIL.format(lama.waktuLapor), FMT_TAMPIL.format(tsBaru)));
        if (diff.length() == 0) return 0;
        String alasan = baru.alasanKoreksi == null ? "" : baru.alasanKoreksi.trim();
        String baris = "[" + FMT_TAMPIL.format(new java.util.Date()) + " oleh " + petugas + "] "
            + (alasan.equals("") ? "" : "alasan: " + alasan + "; ") + diff.toString().trim();
        Connection koneksi = koneksiDB.condb();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "update pelaporan_nilai_kritis_lab set dilaporkan_ke=?, jabatan_penerima=?, via=?, readback=?, kronologi=?, instruksi=?, "
                + "kondisi_pasien=?, waktu_lapor=?, diubah_oleh=?, diubah_pada=now(), "
                + "riwayat_ubah=concat(ifnull(riwayat_ubah,''), ?, '\n') where id=?")) {
            ps.setString(1, baru.dilaporkanKe);
            ps.setString(2, baru.jabatanPenerima);
            ps.setString(3, baru.via);
            ps.setInt(4, baru.readback ? 1 : 0);
            ps.setString(5, baru.kronologi);
            ps.setString(6, baru.instruksi);
            ps.setString(7, baru.kondisi);
            ps.setTimestamp(8, tsBaru);
            ps.setString(9, petugas);
            ps.setString(10, baris);
            ps.setLong(11, id);
            if (ps.executeUpdate() <= 0) return -1;
        } catch (Exception e) {
            System.out.println("Notif ubah pelaporan nilai kritis : " + e);
            return -1;
        }
        // Hasil dari LIS: kirim koreksi ke GeuLIS juga. Salinan lokal sudah tersimpan;
        // kalau GeuLIS gagal, ditandai di riwayat supaya bisa dikirim ulang dari layar Riwayat.
        if (lama.resultIdLis != null && !lama.resultIdLis.trim().equals("")) {
            // reported_at hanya dikirim kalau waktunya memang diubah -- kalau tidak, GeuLIS mempertahankan waktu lapor aslinya.
            boolean waktuBerubah = lama.waktuLapor == null || !FMT_TAMPIL.format(lama.waktuLapor).equals(FMT_TAMPIL.format(tsBaru));
            if (new ApiGEULIS().koreksiLaporan(lama.resultIdLis.trim(), baru, alasan, waktuBerubah)) {
                tambahRiwayat(id, "[" + FMT_TAMPIL.format(new java.util.Date()) + " oleh " + petugas + "] koreksi terkirim ke GeuLIS");
            } else {
                tambahRiwayat(id, "[" + FMT_TAMPIL.format(new java.util.Date()) + " oleh " + petugas + "] " + TANDA_BELUM_SINKRON
                    + " (alasan: " + alasan + ")");
                return 2;
            }
        }
        return 1;
    }

    /** Penanda di riwayat_ubah: koreksi lokal sudah tersimpan tapi GeuLIS belum menerimanya. */
    public static final String TANDA_BELUM_SINKRON = "GEULIS BELUM TERSINKRON";

    private static void tambahRiwayat(long id, String baris) {
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement(
                "update pelaporan_nilai_kritis_lab set riwayat_ubah=concat(ifnull(riwayat_ubah,''), ?, '\n') where id=?")) {
            ps.setString(1, baris);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Notif catat riwayat pelaporan nilai kritis : " + e);
        }
    }

    /** true kalau catatan ini hasil LIS dan entri riwayat TERAKHIR-nya menandai koreksi yang belum sampai ke GeuLIS. */
    public static boolean perluSinkronUlang(Baris b) {
        if (b == null || b.resultIdLis == null || b.resultIdLis.trim().equals("")) return false;
        if (!SELESAI.equals(b.status) || b.riwayatUbah == null) return false;
        String[] baris = b.riwayatUbah.trim().split("\n");
        return baris.length > 0 && baris[baris.length - 1].contains(TANDA_BELUM_SINKRON);
    }

    /** Isian dari data tersimpan -- dipakai mengirim ulang koreksi ke GeuLIS tanpa membuka form. */
    public static Isian isianDari(Baris b) {
        Isian i = new Isian();
        i.dilaporkanKe = b.dilaporkanKe == null ? "" : b.dilaporkanKe;
        i.jabatanPenerima = b.jabatan == null ? "" : b.jabatan;
        i.via = b.via == null ? "" : b.via;
        i.readback = b.readback;
        i.kronologi = b.kronologi == null ? "" : b.kronologi;
        i.instruksi = b.instruksi == null ? "" : b.instruksi;
        i.kondisi = b.kondisi == null ? "" : b.kondisi;
        i.catatan = b.catatan == null ? "" : b.catatan;
        i.waktuLapor = b.waktuLapor == null ? null : FMT_DB.format(b.waktuLapor);
        return i;
    }

    /** Kirim ulang koreksi ke GeuLIS memakai isi catatan sekarang. @return true kalau GeuLIS menerima. */
    public static boolean sinkronUlang(Baris b, String alasan, String petugas) {
        if (!bolehUbah(b)) return false;
        if (!new ApiGEULIS().koreksiLaporan(b.resultIdLis.trim(), isianDari(b), alasan, true)) return false;
        tambahRiwayat(b.id, "[" + FMT_TAMPIL.format(new java.util.Date()) + " oleh " + petugas + "] koreksi terkirim ke GeuLIS (kirim ulang; alasan: " + alasan + ")");
        return true;
    }

    /** Pelaporan yang masih MENYUSUL untuk order (atau no_rawat, untuk input manual tanpa order) ini. */
    public static List<Tertunda> daftarTertunda(String noorder, String noRawat) {
        List<Tertunda> hasil = new ArrayList<Tertunda>();
        Connection koneksi = koneksiDB.condb();
        pastikanTabel(koneksi);
        boolean adaOrder = noorder != null && !noorder.equals("");
        String sql = "select id,nama_tes,nilai,satuan,result_id_lis from pelaporan_nilai_kritis_lab where status_lapor='" + MENYUSUL + "' and "
            + (adaOrder ? "noorder=?" : "(noorder='' and no_rawat=?)") + " order by id";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, adaOrder ? noorder : (noRawat == null ? "" : noRawat));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tertunda t = new Tertunda();
                    t.id = rs.getLong(1);
                    t.namaTes = rs.getString(2);
                    t.nilai = rs.getString(3);
                    t.satuan = rs.getString(4);
                    t.resultIdLis = rs.getString(5);
                    hasil.add(t);
                }
            }
        } catch (Exception e) {
            System.out.println("Notif daftar pelaporan tertunda : " + e);
        }
        return hasil;
    }

    /** Lengkapi pelaporan yang tadinya MENYUSUL: isi penerima dst., waktu_lapor = sekarang, status SELESAI. */
    public static int lengkapi(List<Tertunda> daftar, Isian isian, String petugasPelapor) {
        int ok = 0;
        Connection koneksi = koneksiDB.condb();
        ApiGEULIS geulis = null;
        for (Tertunda t : daftar) {
            // Hasil dari LIS: laporkan ke GeuLIS DULU (POST /result/{id}/report);
            // kalau gagal, baris tetap MENYUSUL supaya bisa dicoba lagi, bukan
            // ditandai selesai di Khanza padahal GeuLIS masih menunggu.
            if (t.resultIdLis != null && !t.resultIdLis.trim().equals("")) {
                if (geulis == null) geulis = new ApiGEULIS();
                if (!geulis.laporkan(t.resultIdLis, isian)) continue;
            }
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "update pelaporan_nilai_kritis_lab set status_lapor=?, waktu_lapor=?, dilaporkan_ke=?, jabatan_penerima=?, via=?, "
                    + "readback=?, kronologi=?, petugas_pelapor=?, catatan=?, instruksi=?, kondisi_pasien=?, pelapor_kode=? where id=? and status_lapor=?")) {
                ps.setString(1, SELESAI);
                ps.setTimestamp(2, waktuLaporTs(isian));
                ps.setString(3, isian.dilaporkanKe);
                ps.setString(4, isian.jabatanPenerima);
                ps.setString(5, isian.via);
                ps.setInt(6, isian.readback ? 1 : 0);
                ps.setString(7, isian.kronologi);
                ps.setString(8, petugasPelapor);
                ps.setString(9, isian.catatan);
                ps.setString(10, isian.instruksi);
                ps.setString(11, isian.kondisi);
                ps.setString(12, kodeLogin());
                ps.setLong(13, t.id);
                ps.setString(14, MENYUSUL);
                if (ps.executeUpdate() > 0) ok++;
            } catch (Exception e) {
                System.out.println("Notif lengkapi pelaporan nilai kritis : " + e);
            }
        }
        return ok;
    }

    /**
     * Teks pelaporan nilai kritis untuk dicetak di hasil lab (parameter
     * "kritis" template Model 9). Hanya yang SELESAI -- pelaporan yang masih
     * MENYUSUL belum terdokumentasi, jadi tidak dicetak seolah sudah dilaporkan.
     *
     * @param noRawat     no_rawat hasil lab yang dicetak
     * @param tglPeriksa  tanggal hasil, format yyyy-MM-dd (mencocokkan hari hasil kritisnya)
     * @return teks beberapa baris, atau "" kalau tidak ada (blok di template otomatis hilang)
     */
    public static String teksCetak(String noRawat, String tglPeriksa) {
        if (noRawat == null || noRawat.trim().equals("")) return "";
        Connection koneksi = koneksiDB.condb();
        pastikanTabel(koneksi);
        StringBuilder sb = new StringBuilder();
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select nama_tes,nilai,satuan,dilaporkan_ke,jabatan_penerima,via,readback,kronologi,instruksi,kondisi_pasien,petugas_pelapor,"
                + "date_format(waktu_lapor,'%d-%m-%Y %H:%i') as wl from pelaporan_nilai_kritis_lab "
                + "where no_rawat=? and status_lapor='" + SELESAI + "' and (waktu_hasil is null or date(waktu_hasil)=?) order by id")) {
            ps.setString(1, noRawat);
            ps.setString(2, tglPeriksa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // satu hasil = satu blok; tiap keterangan di barisnya sendiri supaya mudah dibaca
                    if (sb.length() == 0) sb.append("PELAPORAN NILAI KRITIS (PMK 43/2013)");
                    sb.append("\n• ").append(rs.getString("nama_tes")).append(" : ").append(rs.getString("nilai"));
                    if (rs.getString("satuan") != null) sb.append(" ").append(rs.getString("satuan"));
                    String penerima = rs.getString("dilaporkan_ke");
                    String jab = rs.getString("jabatan_penerima");
                    if (jab != null && !jab.trim().equals("")) penerima += " (" + jab.trim() + ")";
                    // Rata kolom pakai TAB (tab stop diatur di template Model 9), bukan
                    // spasi pengisi -- font Tahoma tidak lebar-tetap, jadi spasi tidak
                    // pernah menyejajarkan titik dua.
                    sb.append("\n\tDilaporkan ke\t: ").append(penerima);
                    String via = rs.getString("via");
                    sb.append("\n\tWaktu / cara\t: ").append(rs.getString("wl"));
                    if (via != null && !via.trim().equals("")) sb.append(", via ").append(via.trim());
                    sb.append("\n\tRead-back\t: ").append(rs.getInt("readback") == 1 ? "Ya" : "Tidak");
                    tambahBarisCetak(sb, "Kronologi", rs.getString("kronologi"));
                    tambahBarisCetak(sb, "Instruksi", rs.getString("instruksi"));
                    tambahBarisCetak(sb, "Kondisi pasien", rs.getString("kondisi_pasien"));
                    tambahBarisCetak(sb, "Pelapor", rs.getString("petugas_pelapor"));
                }
            }
        } catch (Exception e) {
            System.out.println("Notif teks cetak pelaporan kritis : " + e);
        }
        return sb.toString();
    }

    /** Satu baris keterangan di teks cetak; isi beberapa baris dijajarkan di bawahnya. Kosong = dilewati. */
    private static void tambahBarisCetak(StringBuilder sb, String label, String isi) {
        if (isi == null || isi.trim().equals("")) return;
        // isi beberapa baris: baris lanjutan dimulai di kolom nilai (dua tab + selebar ": ")
        sb.append("\n\t").append(label).append("\t: ").append(isi.trim().replaceAll("\\s*\\r?\\n\\s*", "\n\t\t  "));
    }

    /** Apakah sudah ada catatan (status apa pun) untuk hasil GeuLIS ini -- dipakai supaya pengingat tidak mengulang yang sudah ditangani. */
    public static boolean adaCatatan(String resultIdLis) {
        Connection koneksi = koneksiDB.condb();
        pastikanTabel(koneksi);
        try (PreparedStatement ps = koneksi.prepareStatement("select 1 from pelaporan_nilai_kritis_lab where result_id_lis=? limit 1")) {
            ps.setString(1, resultIdLis);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("Notif cek catatan pelaporan : " + e);
            return true; // gagal cek -> jangan memunculkan pengingat yang mungkin keliru
        }
    }

    /**
     * Apakah hasil input MANUAL ini (no_rawat + id_template + nilai, tanpa result_id_lis) sudah punya
     * catatan pelaporan -- supaya tawaran setelah Simpan tidak mendobel yang sudah dicatat lewat tombol Nilai Kritis.
     */
    public static boolean adaCatatanManual(String noRawat, String idTemplate, String nilai) {
        Connection koneksi = koneksiDB.condb();
        pastikanTabel(koneksi);
        try (PreparedStatement ps = koneksi.prepareStatement(
                "select 1 from pelaporan_nilai_kritis_lab where no_rawat=? and id_template=? and nilai=? "
                + "and (result_id_lis is null or result_id_lis='') limit 1")) {
            ps.setString(1, noRawat);
            ps.setString(2, idTemplate);
            ps.setString(3, nilai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("Notif cek catatan pelaporan manual : " + e);
            return false; // gagal cek -> tetap tawarkan; petugas bisa memilih Batal
        }
    }

    /** Nama petugas dari akun yang login (tabel petugas, nip = kode login); fallback ke kode itu sendiri. */
    public static String namaPetugasLogin(String kodeLogin) {
        if (kodeLogin == null || kodeLogin.trim().equals("")) return "";
        try (PreparedStatement ps = koneksiDB.condb().prepareStatement("select nama from petugas where nip=?")) {
            ps.setString(1, kodeLogin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null && !rs.getString(1).trim().equals("")) return rs.getString(1);
            }
        } catch (Exception e) {
            System.out.println("Notif nama petugas : " + e);
        }
        return kodeLogin;
    }
}
