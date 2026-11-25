-- Port upstream mas-elkhanza fb751347c -> fad1e0f8a (20 Nov 2026), diterapkan ke juli 21 Nov 2026:
-- Pengkajian Awal Medis Rawat Jalan Gigi (+ odontogram). 2 tabel baru + 1 kolom hak akses `user`.
-- WAJIB dijalankan SEBELUM jar baru dipakai (akses.java membaca kolom user ini; kolom hilang = login gagal).
-- Aman dijalankan ulang (IF NOT EXISTS). Tidak menghapus/mengubah data lama. Jalankan di sikgitfeb dulu, lalu produksi.
-- Urutan penting: tabel induk (penilaian_awal_medis_gigi_mulut) sebelum tabel anak (_odontogram).

-- TABEL BARU: penilaian_awal_medis_gigi_mulut
CREATE TABLE IF NOT EXISTS `penilaian_awal_medis_gigi_mulut` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `kd_dokter` varchar(20) NOT NULL,
  `anamnesis` enum('Autoanamnesis','Alloanamnesis') NOT NULL,
  `hubungan` varchar(30) NOT NULL,
  `keluhan_utama` varchar(300) NOT NULL,
  `rps` varchar(500) NOT NULL,
  `rpd` varchar(500) NOT NULL,
  `rpo` varchar(500) NOT NULL,
  `alergi` varchar(100) NOT NULL,
  `riwayat_keluarga` varchar(300) NOT NULL,
  `occlusi` enum('Normal','Cross Bite','Deep Bite') NOT NULL,
  `torus_palatinus` enum('Tidak Ada','Kecil','Sedang','Besar','Multiple') NOT NULL,
  `torus_mandibularis` enum('Tidak Ada','Sisi Kanan','Sisi Kiri','Kedua Sisi') NOT NULL,
  `supernumerary` enum('Tidak Ada','Ada') NOT NULL,
  `ket_supernumerary` varchar(100) NOT NULL,
  `gigi_anomali` enum('Tidak Ada','Ada') NOT NULL,
  `ket_gigi_anomali` varchar(100) NOT NULL,
  `diastema` enum('Tidak Ada','Ada') NOT NULL,
  `ket_diastema` varchar(100) NOT NULL,
  `lain_lain` varchar(200) NOT NULL,
  `data_penunjang` varchar(500) NOT NULL,
  `diagnosa` varchar(500) NOT NULL,
  `masalah_keperawatan` varchar(300) NOT NULL,
  `terapi` varchar(500) NOT NULL,
  PRIMARY KEY (`no_rawat`),
  KEY `kd_dokter` (`kd_dokter`),
  CONSTRAINT `penilaian_awal_medis_gigi_mulut_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `penilaian_awal_medis_gigi_mulut_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: penilaian_awal_medis_gigi_odontogram
CREATE TABLE IF NOT EXISTS `penilaian_awal_medis_gigi_odontogram` (
  `no_rawat` varchar(17) NOT NULL,
  `no_gigi` varchar(2) NOT NULL,
  `kondisi` varchar(100) NOT NULL,
  `keterangan` varchar(100) NOT NULL,
  PRIMARY KEY (`no_rawat`,`no_gigi`),
  CONSTRAINT `penilaian_awal_medis_gigi_odontogram_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `penilaian_awal_medis_gigi_mulut` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BERUBAH: user
ALTER TABLE `user`
  ADD COLUMN IF NOT EXISTS `penilaian_awal_medis_gigi_mulut` enum('true','false') DEFAULT NULL;

UPDATE `user` SET `penilaian_awal_medis_gigi_mulut`='false' WHERE `penilaian_awal_medis_gigi_mulut` IS NULL;
