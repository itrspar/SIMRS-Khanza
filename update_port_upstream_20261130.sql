-- Port upstream mas-elkhanza 134782bdd -> 41fbf3131 (28-29 Nov 2026, "Data Tabel Alergi"), diterapkan ke juli 30 Nov 2026:
--  * tabel alergi_pasien_ringkas (di upstream: alergi_pasien; alergi per pasien; terisi otomatis di ~34 form pengkajian, tersimpan saat simpan);
--  * kolom alergi/riwayat_alergi 25 tabel pengkajian DIPERLEBAR ke varchar(80) (hanya bila saat ini < 80;
--    kolom yang sudah >= 80 TIDAK diubah, jadi tidak pernah memotong data; NOT NULL/DEFAULT dipertahankan);
--  * 5 tabel PCRA/ICRA Risiko Infeksi + Kelas Kewaspadaan + Matriks (3 form baru);
--  * 3 kolom hak akses user (pcra_icra_*).
-- WAJIB dijalankan SEBELUM jar baru dipakai: akses.java membaca kolom user.pcra_icra_* (hilang = SEMUA user gagal login),
-- form pengkajian membaca/menulis alergi_pasien_ringkas, dan batas input alergi jadi 80 karakter.
-- Aman dijalankan ulang. Tidak menghapus data. Jalankan di sikgitfeb dulu, lalu produksi (setelah backup).

-- TABEL BARU: alergi_pasien_ringkas ([juli] 2 Des 2026: upstream menamainya alergi_pasien = BENTROK dengan tabel SATUSEHAT juli)
CREATE TABLE IF NOT EXISTS `alergi_pasien_ringkas` (
  `no_rkm_medis` varchar(15) NOT NULL,
  `alergi` varchar(80) DEFAULT NULL,
  PRIMARY KEY (`no_rkm_medis`),
  CONSTRAINT `alergi_pasien_ringkas_ibfk_1` FOREIGN KEY (`no_rkm_medis`) REFERENCES `pasien` (`no_rkm_medis`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_kelas_kewaspadaan
CREATE TABLE IF NOT EXISTS `pcra_icra_kelas_kewaspadaan` (
  `kode_kewaspadaan` varchar(3) NOT NULL,
  `nama_kewaspadaan` varchar(30) DEFAULT NULL,
  `perlu_izin` enum('Ya','Tidak') DEFAULT NULL,
  PRIMARY KEY (`kode_kewaspadaan`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_matriks_kelas_kewaspadaan
CREATE TABLE IF NOT EXISTS `pcra_icra_matriks_kelas_kewaspadaan` (
  `kode_aktivitas` varchar(5) NOT NULL,
  `kode_kelas` varchar(3) NOT NULL,
  `kode_kewaspadaan` varchar(3) DEFAULT NULL,
  PRIMARY KEY (`kode_aktivitas`,`kode_kelas`),
  KEY `kode_kelas` (`kode_kelas`),
  KEY `kode_kewaspadaan` (`kode_kewaspadaan`),
  CONSTRAINT `pcra_icra_matriks_kelas_kewaspadaan_ibfk_1` FOREIGN KEY (`kode_aktivitas`) REFERENCES `pcra_icra_jenis_aktivitas_proyek` (`kode_aktivitas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_matriks_kelas_kewaspadaan_ibfk_2` FOREIGN KEY (`kode_kelas`) REFERENCES `pcra_icra_kelas_risiko_pencegahan` (`kode_kelas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_matriks_kelas_kewaspadaan_ibfk_3` FOREIGN KEY (`kode_kewaspadaan`) REFERENCES `pcra_icra_kelas_kewaspadaan` (`kode_kewaspadaan`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_pengkajian_risiko_infeksi
CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_infeksi` (
  `no_icra` varchar(20) NOT NULL,
  `no_pcra` varchar(20) NOT NULL,
  `tanggal_pengkajian` datetime NOT NULL,
  `lokasi_sekitar` varchar(100) DEFAULT NULL,
  `rute_pekerja` varchar(150) DEFAULT NULL,
  `jam_mulai` time DEFAULT NULL,
  `jam_selesai` time DEFAULT NULL,
  `waktu_kerja` enum('Siang','Malam','24 Jam') DEFAULT NULL,
  `area_tetap_beroperasi` enum('Ya','Tidak','Sebagian') DEFAULT NULL,
  `keterangan_operasi` varchar(100) DEFAULT NULL,
  `kode_kelas_risiko` varchar(3) DEFAULT NULL,
  `kode_aktivitas` varchar(5) DEFAULT NULL,
  `kode_kewaspadaan` varchar(3) DEFAULT NULL,
  `alasan_kelas` varchar(250) DEFAULT NULL,
  `keputusan` enum('Disetujui','Disetujui dengan persyaratan','Ditunda') DEFAULT NULL,
  `persyaratan` varchar(250) DEFAULT NULL,
  `nik_pemohon` varchar(20) DEFAULT NULL,
  `nik_ipsrs` varchar(20) DEFAULT NULL,
  `nik_k3rs` varchar(20) DEFAULT NULL,
  `nik_ppi` varchar(20) DEFAULT NULL,
  `nik_manajemen` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`no_icra`),
  KEY `no_pcra` (`no_pcra`),
  KEY `kode_kelas_risiko` (`kode_kelas_risiko`),
  KEY `kode_aktivitas` (`kode_aktivitas`),
  KEY `kode_kewaspadaan` (`kode_kewaspadaan`),
  KEY `nik_pemohon` (`nik_pemohon`),
  KEY `nik_ipsrs` (`nik_ipsrs`),
  KEY `nik_k3rs` (`nik_k3rs`),
  KEY `nik_ppi` (`nik_ppi`),
  KEY `nik_manajemen` (`nik_manajemen`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_2` FOREIGN KEY (`kode_kelas_risiko`) REFERENCES `pcra_icra_kelas_risiko_pencegahan` (`kode_kelas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_3` FOREIGN KEY (`kode_aktivitas`) REFERENCES `pcra_icra_jenis_aktivitas_proyek` (`kode_aktivitas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_4` FOREIGN KEY (`kode_kewaspadaan`) REFERENCES `pcra_icra_kelas_kewaspadaan` (`kode_kewaspadaan`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_5` FOREIGN KEY (`nik_pemohon`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_6` FOREIGN KEY (`nik_ipsrs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_7` FOREIGN KEY (`nik_k3rs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_8` FOREIGN KEY (`nik_ppi`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_9` FOREIGN KEY (`nik_manajemen`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_pengkajian_risiko_infeksi_area
CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_infeksi_area` (
  `no_icra` varchar(20) NOT NULL,
  `kode_area` varchar(4) NOT NULL,
  `keterangan` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`no_icra`,`kode_area`),
  KEY `kode_area` (`kode_area`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_area_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_area_ibfk_2` FOREIGN KEY (`kode_area`) REFERENCES `pcra_icra_lokasi_kelompok_risiko_area` (`kode_area`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_pengkajian_risiko_infeksi_pengendalian
CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_infeksi_pengendalian` (
  `no_icra` varchar(20) NOT NULL,
  `kode_pengendalian` varchar(5) NOT NULL,
  `rencana` varchar(200) DEFAULT NULL,
  `pic` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`no_icra`,`kode_pengendalian`),
  KEY `kode_pengendalian` (`kode_pengendalian`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_pengendalian_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_pengendalian_ibfk_2` FOREIGN KEY (`kode_pengendalian`) REFERENCES `pcra_icra_tindakan_pengendalian` (`kode_pengendalian`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- kolom hak akses user
ALTER TABLE `user`
  ADD COLUMN IF NOT EXISTS `pcra_icra_kelas_kewaspadaan` enum('true','false') DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `pcra_icra_matriks_kelas_kewaspadaan` enum('true','false') DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `pcra_icra_pengkajian_risiko_infeksi` enum('true','false') DEFAULT NULL;
UPDATE `user` SET `pcra_icra_kelas_kewaspadaan`='false' WHERE `pcra_icra_kelas_kewaspadaan` IS NULL;
UPDATE `user` SET `pcra_icra_matriks_kelas_kewaspadaan`='false' WHERE `pcra_icra_matriks_kelas_kewaspadaan` IS NULL;
UPDATE `user` SET `pcra_icra_pengkajian_risiko_infeksi`='false' WHERE `pcra_icra_pengkajian_risiko_infeksi` IS NULL;

-- alergi: perlebar ke varchar(80) bila masih < 80 (tidak pernah mengecilkan)
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_gigi' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_kebidanan_ranap' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_mata' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_ralan' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_ralan_bayi' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_ralan_geriatri' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_ranap' AND COLUMN_NAME='riwayat_alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_awal_keperawatan_ranap_bayi' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_bedah' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_bedah_mulut' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_gawat_darurat_psikiatri' AND COLUMN_NAME='riwayat_alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_geriatri' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_jantung' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_mata' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_neurologi' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_orthopedi' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_paru' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_penyakit_dalam' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_psikiatrik' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_rehab_medik' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_tht' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan_urologi' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ranap_jantung' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=(SELECT CONCAT('ALTER TABLE `',TABLE_NAME,'` MODIFY COLUMN `',COLUMN_NAME,'` varchar(80)',IF(IS_NULLABLE='NO',' NOT NULL',' NULL'),IF(COLUMN_DEFAULT IS NULL,IF(IS_NULLABLE='YES',' DEFAULT NULL',''),CONCAT(' DEFAULT ',COLUMN_DEFAULT))) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ranap_psikiatrik' AND COLUMN_NAME='alergi' AND DATA_TYPE='varchar' AND CHARACTER_MAXIMUM_LENGTH<80);
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
