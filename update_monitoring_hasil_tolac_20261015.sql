-- Monitoring Selama TOLAC & Hasil Persalinan TOLAC -- mengikuti upstream mas-elkhanza (commit 2026-10-10 s/d 2026-10-15)
-- Jalankan SEKALI sebelum membuka menu "Monitoring Selama TOLAC" dan "Hasil Persalinan TOLAC".
-- Prasyarat: update_admisi_skoring_tolac_20261008.sql (kolom user.admisi_skoring_tolac) sudah dijalankan.

-- 1. Tabel data
CREATE TABLE IF NOT EXISTS `monitoring_tolac` (
  `no_rawat` varchar(17) NOT NULL,
  `tgl_perawatan` date NOT NULL,
  `jam_rawat` time NOT NULL,
  `his_frekuensi` varchar(2) DEFAULT NULL,
  `his_durasi_detik` varchar(5) DEFAULT NULL,
  `djj` varchar(5) DEFAULT NULL,
  `nadi` varchar(5) DEFAULT NULL,
  `td` varchar(7) DEFAULT NULL,
  `pembukaan_cm` varchar(2) DEFAULT NULL,
  `tanda_bahaya` enum('Tidak Ada','Ada') DEFAULT NULL,
  `keterangan` varchar(255) DEFAULT NULL,
  `nip` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`no_rawat`,`tgl_perawatan`,`jam_rawat`),
  KEY `nip` (`nip`),
  CONSTRAINT `monitoring_tolac_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `monitoring_tolac_ibfk_2` FOREIGN KEY (`nip`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `hasil_persalinan_tolac` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `awitan_persalinan` enum('Spontan','Induksi') DEFAULT NULL,
  `augmentasi` enum('Tidak','Ya') DEFAULT NULL,
  `ctg_kontinu` enum('Ya','Tidak') DEFAULT NULL,
  `cara_persalinan` enum('VBAC Berhasil','Gagal TOLAC - SC Ulang') DEFAULT NULL,
  `indikasi_gagal` varchar(255) DEFAULT NULL,
  `lama_kala2_menit` varchar(3) DEFAULT NULL,
  `ruptur_uteri` enum('Tidak Ada','Dehisensi','Ruptur Komplit') DEFAULT NULL,
  `jumlah_perdarahan_ml` varchar(5) DEFAULT NULL,
  `transfusi` enum('Tidak','Ya') DEFAULT NULL,
  `histerektomi` enum('Tidak','Ya') DEFAULT NULL,
  `komplikasi_lain` varchar(255) DEFAULT NULL,
  `luaran_perinatal` enum('Hidup','Lahir Mati','Meninggal Neonatal') DEFAULT NULL,
  `bb_lahir_gram` varchar(4) DEFAULT NULL,
  `apgar_1` varchar(2) DEFAULT NULL,
  `apgar_5` varchar(2) DEFAULT NULL,
  `hie` enum('Tidak','Ya') DEFAULT NULL,
  `masuk_nicu` enum('Tidak','Ya') DEFAULT NULL,
  `keterangan` varchar(200) DEFAULT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `hasil_persalinan_tolac_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `hasil_persalinan_tolac_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- 2. Hak akses user (dipakai fungsi.akses & setting.DlgUpdateUser)
--    Kalau kolom sudah ada, baris ini akan error "Duplicate column" -> abaikan.
ALTER TABLE `user` ADD COLUMN `monitoring_tolac` enum('true','false') DEFAULT NULL AFTER `admisi_skoring_tolac`;
ALTER TABLE `user` ADD COLUMN `hasil_persalinan_tolac` enum('true','false') DEFAULT NULL AFTER `monitoring_tolac`;
