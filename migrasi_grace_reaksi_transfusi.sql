-- Migrasi dari upstream (mas-elkhanza) 22 Okt 2026: GRACE + Reaksi Transfusi
CREATE TABLE `laporan_reaksi_transfusi` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `diagnosis_klinis` varchar(255) DEFAULT NULL,
  `indikasi_transfusi` varchar(255) DEFAULT NULL,
  `komponen_darah` enum('WB','PRC','WRC','TC','WE','Lainnya') DEFAULT NULL,
  `komponen_lainnya` varchar(50) DEFAULT NULL,
  `volume_cc` varchar(4) DEFAULT NULL,
  `nokantong` varchar(25) DEFAULT NULL,
  `jenis_reaksi` varchar(500) DEFAULT NULL,
  `penanganan` varchar(500) DEFAULT NULL,
  `nip` varchar(20) NOT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  PRIMARY KEY (`no_rawat`,`tanggal`),
  KEY `nip` (`nip`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `laporan_reaksi_transfusi_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `laporan_reaksi_transfusi_ibfk_2` FOREIGN KEY (`nip`) REFERENCES `petugas` (`nip`) ON UPDATE CASCADE,
  CONSTRAINT `laporan_reaksi_transfusi_ibfk_3` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE `penilaian_grace_scor` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `usia` tinyint(3) unsigned NOT NULL,
  `skor_usia` tinyint(3) unsigned NOT NULL,
  `denyut_jantung` smallint(5) unsigned NOT NULL,
  `skor_denyut_jantung` tinyint(3) unsigned NOT NULL,
  `sistolik` smallint(5) unsigned NOT NULL,
  `skor_sistolik` tinyint(3) unsigned NOT NULL,
  `kreatinin` decimal(4,2) NOT NULL,
  `skor_kreatinin` tinyint(3) unsigned NOT NULL,
  `killip` enum('I : Tidak Ada Ronkhi Di Paru','II : Ronkhi Di Setengah Bawah Paru','III : Ronkhi Hingga Setengah Atas Paru Disertai Edema Paru','IV : Syok Kardiogenik (TD < 90 mmHg)') NOT NULL,
  `skor_killip` tinyint(3) unsigned NOT NULL,
  `deviasi_st` enum('Tidak Ada Deviasi Signifikan','ST Elevasi Atau ST Depresi > 1 mm') NOT NULL,
  `skor_deviasi_st` tinyint(3) unsigned NOT NULL,
  `troponin` enum('Tidak','Ya') NOT NULL,
  `skor_troponin` tinyint(3) unsigned NOT NULL,
  `henti_jantung` enum('Tidak','Ya') NOT NULL,
  `skor_henti_jantung` tinyint(3) unsigned NOT NULL,
  `skor` smallint(5) unsigned NOT NULL,
  `kategori` enum('Low Risk','Intermediate Risk','High Risk') NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `penilaian_grace_scor_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `penilaian_grace_scor_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


-- Hak akses (WAJIB dijalankan SEBELUM akses.java baru dipakai; kalau tidak login user non-admin gagal)
ALTER TABLE `user` ADD COLUMN `laporan_reaksi_transfusi` enum('true','false') DEFAULT NULL AFTER `hasil_persalinan_tolac`;
ALTER TABLE `user` ADD COLUMN `penilaian_grace_scor` enum('true','false') DEFAULT NULL AFTER `laporan_reaksi_transfusi`;
