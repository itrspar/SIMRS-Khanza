-- ============================================================
-- SQL Migration: Pengkajian Risiko Jatuh (Get Up and Go Test)
-- Form baru, dicontoh dari penilaian_lanjutan_resiko_jatuh_dewasa,
-- isi field dari bagian VI. PENGKAJIAN RESIKO JATUH pada
-- penilaian_awal_keperawatan_ralan.
-- ============================================================

-- 1) Tabel data pengkajian
CREATE TABLE IF NOT EXISTS `pengkajian_risiko_jatuh_getupandgotest` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `cara_jalan_a` enum('Tidak','Ya') DEFAULT NULL,
  `cara_jalan_b` enum('Tidak','Ya') DEFAULT NULL,
  `menopang_duduk` enum('Tidak','Ya') DEFAULT NULL,
  `hasil` varchar(100) DEFAULT NULL,
  `saran` text,
  `lapor_dokter` enum('Tidak','Ya') DEFAULT NULL,
  `jam_lapor` varchar(15) DEFAULT NULL,
  `nip` varchar(20) NOT NULL,
  PRIMARY KEY (`no_rawat`,`tanggal`),
  KEY `nip` (`nip`),
  CONSTRAINT `pengkajian_risiko_jatuh_getupandgotest_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pengkajian_risiko_jatuh_getupandgotest_ibfk_2` FOREIGN KEY (`nip`) REFERENCES `petugas` (`nip`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- 1b) Jika tabel sudah pernah dibuat sebelum kolom `saran` ditambahkan
ALTER TABLE `pengkajian_risiko_jatuh_getupandgotest`
    ADD COLUMN IF NOT EXISTS `saran` text AFTER `hasil`;

-- 1c) Jika tabel sudah pernah dibuat dengan `saran` varchar(500) (versi awal),
--     perbesar jadi TEXT supaya tidak lagi kena "Data too long for column 'saran'"
ALTER TABLE `pengkajian_risiko_jatuh_getupandgotest`
    MODIFY COLUMN `saran` text;

-- 2) Kolom hak akses baru di tabel user (ditambah di akhir)
ALTER TABLE `user`
    ADD COLUMN IF NOT EXISTS `pengkajian_risiko_jatuh_getupandgotest` enum('true','false') DEFAULT NULL;
