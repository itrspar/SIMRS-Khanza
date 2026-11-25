-- MIGRASI PRODUKSI untuk rilis_20261118 (SIMRS Khanza juli, Java 25).
-- Gabungan: (1) Penilaian BISHOP Score (12 Nov), (2) port upstream 17 Nov (Spirometri, USG Kepala/Mammae/Testis,
-- Profil Ringkas Rawat Jalan, Surat Kesediaan Menunggu IGD, Surat Pernyataan Bersedia Dirujuk).
-- WAJIB dijalankan SEBELUM jar baru dipakai (akses.java membaca kolom `user` baru; kolom hilang = login gagal).
-- Aman dijalankan ulang (IF NOT EXISTS), tidak menghapus/mengubah data lama.
-- Cara: backup DB -> jalankan berkas ini -> jalankan tools/cek_migrasi_produksi.sql (hanya SELECT, semua harus SUDAH).
-- Sudah diuji di sikgitfeb (dev); produksi belum.

-- ===================== BAGIAN 1: BISHOP (update_penilaian_bishop_20261112.sql) =====================
-- Penilaian BISHOP Score (upstream 10 Nov 2026) - tabel + hak akses user. Aman dijalankan ulang (IF NOT EXISTS).
-- Untuk produksi: jalankan di sikgitfeb dulu, lalu produksi. Tidak menghapus data.

CREATE TABLE IF NOT EXISTS `penilaian_bishop_scor` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `pembukaan` enum('0 cm (Tertutup)','1-2 cm','3-4 cm','>= 5 cm') NOT NULL,
  `skor_pembukaan` tinyint(3) unsigned NOT NULL,
  `pendataran` enum('0-30 %','40-50 %','60-70 %','>= 80 %') NOT NULL,
  `skor_pendataran` tinyint(3) unsigned NOT NULL,
  `station` enum('-3','-2','-1 Atau 0','+1 Atau +2') NOT NULL,
  `skor_station` tinyint(3) unsigned NOT NULL,
  `konsistensi` enum('Keras','Sedang','Lunak') NOT NULL,
  `skor_konsistensi` tinyint(3) unsigned NOT NULL,
  `posisi` enum('Posterior','Tengah','Anterior') NOT NULL,
  `skor_posisi` tinyint(3) unsigned NOT NULL,
  `skor` tinyint(3) unsigned NOT NULL,
  `kategori` enum('Belum Matang','Menengah','Matang') NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `penilaian_bishop_scor_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `penilaian_bishop_scor_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `penilaian_bishop_scor` enum('true','false') DEFAULT NULL;
UPDATE `user` SET `penilaian_bishop_scor`='false' WHERE `penilaian_bishop_scor` IS NULL;

-- ===================== BAGIAN 2: PORT UPSTREAM 17 NOV (update_port_upstream_20261117.sql) =====================
-- Port upstream mas-elkhanza 42a87e326 -> fb751347c (16 Nov 2026), diterapkan ke juli 17 Nov 2026:
-- Spirometri, USG Kepala/Mammae/Testis, Profil Ringkas Rawat Jalan, Surat Kesediaan Menunggu IGD,
-- Surat Pernyataan Bersedia Dirujuk. 15 tabel baru + 7 kolom hak akses `user`.
-- WAJIB dijalankan SEBELUM jar baru dipakai (akses.java membaca kolom user ini; kolom hilang = login gagal).
-- Aman dijalankan ulang (IF NOT EXISTS). Tidak menghapus/mengubah data lama. Jalankan di sikgitfeb dulu, lalu produksi.
-- Urutan penting: tabel induk sebelum tabel anak (_gambar / _pembuat_pernyataan).

-- TABEL BARU: antrikesediaanmenungguigd
CREATE TABLE IF NOT EXISTS `antrikesediaanmenungguigd` (
  `no_surat` varchar(20) DEFAULT NULL,
  `no_rawat` varchar(17) NOT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: antripernyataanbersediadirujuk
CREATE TABLE IF NOT EXISTS `antripernyataanbersediadirujuk` (
  `no_surat` varchar(20) DEFAULT NULL,
  `no_rawat` varchar(17) NOT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_spirometri
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_spirometri` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  `diagnosa_klinis` varchar(50) NOT NULL,
  `kiriman_dari` varchar(50) NOT NULL,
  `tinggi_badan` varchar(6) NOT NULL,
  `berat_badan` varchar(6) NOT NULL,
  `etnis` enum('Asia Tenggara','Asia Timur Laut','Kaukasia','Afrika-Amerika','Lainnya/Campuran') NOT NULL,
  `persamaan_referensi` varchar(50) NOT NULL,
  `suhu_ruangan` varchar(5) NOT NULL,
  `tekanan_barometrik` varchar(6) NOT NULL,
  `obat_dikonsumsi` varchar(200) NOT NULL,
  `bronkodilator` varchar(100) NOT NULL,
  `fvc_pre` varchar(10) NOT NULL,
  `fvc_pred` varchar(10) NOT NULL,
  `fvc_lln` varchar(10) NOT NULL,
  `fvc_persen` varchar(10) NOT NULL,
  `fvc_z` varchar(10) NOT NULL,
  `fvc_post` varchar(10) NOT NULL,
  `fvc_post_persen` varchar(10) NOT NULL,
  `fvc_perubahan` varchar(10) NOT NULL,
  `fev1_pre` varchar(10) NOT NULL,
  `fev1_pred` varchar(10) NOT NULL,
  `fev1_lln` varchar(10) NOT NULL,
  `fev1_persen` varchar(10) NOT NULL,
  `fev1_z` varchar(10) NOT NULL,
  `fev1_post` varchar(10) NOT NULL,
  `fev1_post_persen` varchar(10) NOT NULL,
  `fev1_perubahan` varchar(10) NOT NULL,
  `rasio_pre` varchar(10) NOT NULL,
  `rasio_pred` varchar(10) NOT NULL,
  `rasio_lln` varchar(10) NOT NULL,
  `rasio_persen` varchar(10) NOT NULL,
  `rasio_z` varchar(10) NOT NULL,
  `rasio_post` varchar(10) NOT NULL,
  `rasio_post_persen` varchar(10) NOT NULL,
  `rasio_perubahan` varchar(10) NOT NULL,
  `pef_pre` varchar(10) NOT NULL,
  `pef_pred` varchar(10) NOT NULL,
  `pef_lln` varchar(10) NOT NULL,
  `pef_persen` varchar(10) NOT NULL,
  `pef_z` varchar(10) NOT NULL,
  `pef_post` varchar(10) NOT NULL,
  `pef_post_persen` varchar(10) NOT NULL,
  `pef_perubahan` varchar(10) NOT NULL,
  `fef2575_pre` varchar(10) NOT NULL,
  `fef2575_pred` varchar(10) NOT NULL,
  `fef2575_lln` varchar(10) NOT NULL,
  `fef2575_persen` varchar(10) NOT NULL,
  `fef2575_z` varchar(10) NOT NULL,
  `fef2575_post` varchar(10) NOT NULL,
  `fef2575_post_persen` varchar(10) NOT NULL,
  `fef2575_perubahan` varchar(10) NOT NULL,
  `manuver_pre` varchar(2) NOT NULL,
  `grade_fvc_pre` enum('-','A','B','C','D','E','U','F') NOT NULL,
  `grade_fev1_pre` enum('-','A','B','C','D','E','U','F') NOT NULL,
  `manuver_post` varchar(2) NOT NULL,
  `grade_fvc_post` enum('-','A','B','C','D','E','U','F') NOT NULL,
  `grade_fev1_post` enum('-','A','B','C','D','E','U','F') NOT NULL,
  `operator` varchar(50) NOT NULL,
  `catatan_pelaksanaan` varchar(300) NOT NULL,
  `pola_gangguan` enum('Normal','Obstruksi','Restriksi (dugaan)','Campuran (dugaan)','Non-spesifik') NOT NULL,
  `derajat` enum('-','Ringan','Sedang','Berat') NOT NULL,
  `respons_bronkodilator` enum('Tidak Dilakukan','Tidak Signifikan','Signifikan') NOT NULL,
  `kesimpulan` varchar(300) NOT NULL,
  `rekomendasi` varchar(200) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `hasil_pemeriksaan_spirometri_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `hasil_pemeriksaan_spirometri_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_spirometri_gambar
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_spirometri_gambar` (
  `no_rawat` varchar(20) NOT NULL,
  `photo` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`no_rawat`),
  CONSTRAINT `hasil_pemeriksaan_spirometri_gambar_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `hasil_pemeriksaan_spirometri` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_usg_kepala
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_usg_kepala` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  `diagnosa_klinis` varchar(50) NOT NULL,
  `kiriman_dari` varchar(50) NOT NULL,
  `sistem_ventrikel` varchar(200) NOT NULL,
  `perdarahan_ivh` varchar(200) NOT NULL,
  `parenkim_otak` varchar(200) NOT NULL,
  `garis_tengah` varchar(200) NOT NULL,
  `fossa_posterior` varchar(200) NOT NULL,
  `ruang_ekstra_aksial` varchar(200) NOT NULL,
  `doppler_ri` varchar(200) NOT NULL,
  `kesimpulan` varchar(300) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `hasil_pemeriksaan_usg_kepala_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `hasil_pemeriksaan_usg_kepala_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_usg_kepala_gambar
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_usg_kepala_gambar` (
  `no_rawat` varchar(20) NOT NULL,
  `photo` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`no_rawat`),
  CONSTRAINT `hasil_pemeriksaan_usg_kepala_gambar_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `hasil_pemeriksaan_usg_kepala` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_usg_mammae
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_usg_mammae` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  `diagnosa_klinis` varchar(50) NOT NULL,
  `kiriman_dari` varchar(50) NOT NULL,
  `komposisi_jaringan` varchar(100) NOT NULL,
  `mammae_kanan` varchar(200) NOT NULL,
  `mammae_kiri` varchar(200) NOT NULL,
  `kulit_puting` varchar(200) NOT NULL,
  `aksila_kanan` varchar(200) NOT NULL,
  `aksila_kiri` varchar(200) NOT NULL,
  `kesimpulan` varchar(300) NOT NULL,
  `kategori_birads` enum('0','1','2','3','4A','4B','4C','5','6') NOT NULL,
  `rekomendasi` varchar(200) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `hasil_pemeriksaan_usg_mammae_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `hasil_pemeriksaan_usg_mammae_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_usg_mammae_gambar
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_usg_mammae_gambar` (
  `no_rawat` varchar(20) NOT NULL,
  `photo` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`no_rawat`),
  CONSTRAINT `hasil_pemeriksaan_usg_mammae_gambar_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `hasil_pemeriksaan_usg_mammae` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_usg_testis
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_usg_testis` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  `diagnosa_klinis` varchar(50) NOT NULL,
  `kiriman_dari` varchar(50) NOT NULL,
  `testis_kanan` varchar(200) NOT NULL,
  `testis_kiri` varchar(200) NOT NULL,
  `epididimis_kanan` varchar(200) NOT NULL,
  `epididimis_kiri` varchar(200) NOT NULL,
  `hidrokel` varchar(200) NOT NULL,
  `varikokel` varchar(200) NOT NULL,
  `dinding_skrotum` varchar(200) NOT NULL,
  `kesimpulan` varchar(300) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `hasil_pemeriksaan_usg_testis_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `hasil_pemeriksaan_usg_testis_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: hasil_pemeriksaan_usg_testis_gambar
CREATE TABLE IF NOT EXISTS `hasil_pemeriksaan_usg_testis_gambar` (
  `no_rawat` varchar(20) NOT NULL,
  `photo` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`no_rawat`),
  CONSTRAINT `hasil_pemeriksaan_usg_testis_gambar_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `hasil_pemeriksaan_usg_testis` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: profil_ringkas_rawat_jalan
CREATE TABLE IF NOT EXISTS `profil_ringkas_rawat_jalan` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `alergi` varchar(255) DEFAULT NULL,
  `diagnosis_utama` varchar(255) NOT NULL,
  `diagnosis_sekunder` varchar(255) DEFAULT NULL,
  `riwayat_penyakit` varchar(500) DEFAULT NULL,
  `anamnesis` varchar(500) NOT NULL,
  `pemeriksaan_fisik` varchar(500) NOT NULL,
  `pemeriksaan_penunjang` varchar(500) DEFAULT NULL,
  `terapi` varchar(500) NOT NULL,
  `tindakan` varchar(255) DEFAULT NULL,
  `tindak_lanjut` enum('Kontrol Ulang','Dirujuk','Rawat Inap','Selesai') NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `profil_ringkas_rawat_jalan_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `profil_ringkas_rawat_jalan_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: surat_kesediaan_menunggu_igd
CREATE TABLE IF NOT EXISTS `surat_kesediaan_menunggu_igd` (
  `no_surat` varchar(20) NOT NULL,
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` date NOT NULL,
  `nama_pj` varchar(50) NOT NULL,
  `no_ktppj` varchar(20) NOT NULL,
  `tempat_lahirpj` varchar(20) NOT NULL,
  `lahirpj` date NOT NULL,
  `jkpj` enum('L','P') NOT NULL,
  `alamatpj` varchar(100) NOT NULL,
  `hubungan` enum('Diri Sendiri','Suami','Istri','Anak','Ayah','Ibu','Saudara','Keponakan') NOT NULL,
  `no_telp` varchar(30) NOT NULL,
  `nip` varchar(20) NOT NULL,
  PRIMARY KEY (`no_surat`),
  KEY `nip` (`nip`),
  KEY `no_rawat` (`no_rawat`),
  CONSTRAINT `surat_kesediaan_menunggu_igd_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `surat_kesediaan_menunggu_igd_ibfk_2` FOREIGN KEY (`nip`) REFERENCES `petugas` (`nip`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: surat_kesediaan_menunggu_igd_pembuat_pernyataan
CREATE TABLE IF NOT EXISTS `surat_kesediaan_menunggu_igd_pembuat_pernyataan` (
  `no_surat` varchar(20) NOT NULL,
  `photo` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`no_surat`),
  CONSTRAINT `surat_kesediaan_menunggu_igd_pembuat_pernyataan_ibfk_1` FOREIGN KEY (`no_surat`) REFERENCES `surat_kesediaan_menunggu_igd` (`no_surat`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: surat_pernyataan_bersedia_dirujuk
CREATE TABLE IF NOT EXISTS `surat_pernyataan_bersedia_dirujuk` (
  `no_surat` varchar(20) NOT NULL,
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` date NOT NULL,
  `nama_pj` varchar(50) NOT NULL,
  `no_ktppj` varchar(20) NOT NULL,
  `tempat_lahirpj` varchar(20) NOT NULL,
  `lahirpj` date NOT NULL,
  `jkpj` enum('L','P') NOT NULL,
  `alamatpj` varchar(100) NOT NULL,
  `hubungan` enum('Diri Sendiri','Suami','Istri','Anak','Ayah','Ibu','Saudara','Keponakan') NOT NULL,
  `no_telp` varchar(30) NOT NULL,
  `nip` varchar(20) NOT NULL,
  PRIMARY KEY (`no_surat`),
  KEY `nip` (`nip`),
  KEY `no_rawat` (`no_rawat`),
  CONSTRAINT `surat_pernyataan_bersedia_dirujuk_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `surat_pernyataan_bersedia_dirujuk_ibfk_2` FOREIGN KEY (`nip`) REFERENCES `petugas` (`nip`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: surat_pernyataan_bersedia_dirujuk_pembuat_pernyataan
CREATE TABLE IF NOT EXISTS `surat_pernyataan_bersedia_dirujuk_pembuat_pernyataan` (
  `no_surat` varchar(20) NOT NULL,
  `photo` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`no_surat`),
  CONSTRAINT `surat_pernyataan_bersedia_dirujuk_pembuat_pernyataan_ibfk_1` FOREIGN KEY (`no_surat`) REFERENCES `surat_pernyataan_bersedia_dirujuk` (`no_surat`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- hak akses (default 'false'; Admin Utama tetap berhak semua lewat akses.java)
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `profil_ringkas_rawat_jalan` enum('true','false') DEFAULT NULL;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `hasil_usg_testis` enum('true','false') DEFAULT NULL;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `hasil_usg_kepala` enum('true','false') DEFAULT NULL;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `hasil_usg_mammae` enum('true','false') DEFAULT NULL;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `hasil_spirometri` enum('true','false') DEFAULT NULL;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `surat_pernyataan_bersedia_dirujuk` enum('true','false') DEFAULT NULL;
ALTER TABLE `user` ADD COLUMN IF NOT EXISTS `surat_kesediaan_menunggu_igd` enum('true','false') DEFAULT NULL;
UPDATE `user` SET `profil_ringkas_rawat_jalan`='false' WHERE `profil_ringkas_rawat_jalan` IS NULL;
UPDATE `user` SET `hasil_usg_testis`='false' WHERE `hasil_usg_testis` IS NULL;
UPDATE `user` SET `hasil_usg_kepala`='false' WHERE `hasil_usg_kepala` IS NULL;
UPDATE `user` SET `hasil_usg_mammae`='false' WHERE `hasil_usg_mammae` IS NULL;
UPDATE `user` SET `hasil_spirometri`='false' WHERE `hasil_spirometri` IS NULL;
UPDATE `user` SET `surat_pernyataan_bersedia_dirujuk`='false' WHERE `surat_pernyataan_bersedia_dirujuk` IS NULL;
UPDATE `user` SET `surat_kesediaan_menunggu_igd`='false' WHERE `surat_kesediaan_menunggu_igd` IS NULL;
