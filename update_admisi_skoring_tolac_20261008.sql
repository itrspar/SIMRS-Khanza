-- Admisi & Skoring TOLAC (Flamm-Geiger) -- mengikuti upstream mas-elkhanza (commit 2026-10-03 s/d 2026-10-07)
-- Jalankan SEKALI sebelum membuka menu "Admisi & Skoring TOLAC".

-- 1. Tabel data
CREATE TABLE IF NOT EXISTS `admisi_skoring_tolac` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime DEFAULT NULL,
  `his_frekuensi` varchar(2) DEFAULT NULL,
  `his_durasi_detik` varchar(5) DEFAULT NULL,
  `djj` varchar(5) DEFAULT NULL,
  `pembukaan_cm` varchar(2) DEFAULT NULL,
  `pendataran_persen` varchar(3) DEFAULT NULL,
  `penurunan_kepala` varchar(20) DEFAULT NULL,
  `pilihan_usia` enum('< 40 Tahun','>= 40 Tahun') DEFAULT NULL,
  `skor_usia` varchar(1) DEFAULT NULL,
  `pilihan_riwayat_pervaginam` enum('Sebelum & Sesudah SC','Sesudah SC Saja','Sebelum SC Saja','Tidak Pernah') DEFAULT NULL,
  `skor_riwayat_pervaginam` varchar(1) DEFAULT NULL,
  `pilihan_indikasi_sc` enum('Bukan Kegagalan Kemajuan Persalinan','Kegagalan Kemajuan Persalinan / CPD-distosia') DEFAULT NULL,
  `skor_indikasi_sc` varchar(1) DEFAULT NULL,
  `pilihan_pendataran` enum('>75%','25–75%','<25%') DEFAULT NULL,
  `skor_pendataran` varchar(1) DEFAULT NULL,
  `pilihan_pembukaan` enum('>=4 cm','<4 cm') DEFAULT NULL,
  `skor_pembukaan` varchar(1) DEFAULT NULL,
  `total_skor` varchar(2) DEFAULT NULL,
  `peluang_vbac` varchar(6) NOT NULL,
  `keputusan` enum('Lanjut TOLAC','Lakukan SC') DEFAULT NULL,
  `keterangan` varchar(100) DEFAULT NULL,
  `kd_dokter` varchar(15) DEFAULT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `admisi_skoring_tolac_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `admisi_skoring_tolac_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- 2. Hak akses user (dipakai fungsi.akses & setting.DlgUpdateUser)
--    Kalau kolom sudah ada, baris ini akan error "Duplicate column" -> abaikan.
ALTER TABLE `user` ADD COLUMN `admisi_skoring_tolac` enum('true','false') DEFAULT NULL AFTER `skrining_tolac`;
