-- SATUSEHAT Rekam Medis (SSRME): log permintaan + hak akses khusus SSRME.
-- Aplikasi akan membuat tabel ini sendiri saat pertama dipakai bila user DB punya hak CREATE;
-- jalankan skrip ini sekali bila tidak.

CREATE TABLE IF NOT EXISTS `ssrme_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `waktu` datetime NOT NULL,
  `no_rawat` varchar(17) NOT NULL DEFAULT '',
  `no_rkm_medis` varchar(15) NOT NULL DEFAULT '',
  `jenis` enum('PERSETUJUAN','PERSETUJUAN-DARURAT','BUKA-RME') NOT NULL,
  `petugas` varchar(50) NOT NULL DEFAULT '',
  `hasil` enum('Berhasil','Gagal') NOT NULL,
  `kode_hasil` varchar(40) NOT NULL DEFAULT '',
  `pesan` varchar(255) NOT NULL DEFAULT '',
  `request_id` varchar(64) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `waktu` (`waktu`),
  KEY `no_rawat` (`no_rawat`),
  KEY `no_rkm_medis` (`no_rkm_medis`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Hak akses: kolom 'kode' = id user Khanza (Admin Utama selalu boleh keduanya).
CREATE TABLE IF NOT EXISTS `ssrme_hak_akses` (
  `kode` varchar(50) NOT NULL,
  `minta_persetujuan` tinyint(1) NOT NULL DEFAULT 0,
  `buka_rme` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`kode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Hapus log lama dilakukan aplikasi (lama simpan = property SSRMELOGHARI di setting/database.xml,
-- bawaan 90 hari; dijalankan sekali tiap aplikasi dibuka + tombol di Pengaturan SSRME).
-- Alternatif tanpa aplikasi (butuh event_scheduler=ON):
-- CREATE EVENT IF NOT EXISTS `ev_ssrme_log_bersih` ON SCHEDULE EVERY 1 DAY
--   DO DELETE FROM `ssrme_log` WHERE `waktu` < NOW() - INTERVAL 90 DAY;
