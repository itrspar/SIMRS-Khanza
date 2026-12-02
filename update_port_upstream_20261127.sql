-- Port upstream mas-elkhanza fad1e0f8a -> 134782bdd (21-26 Nov 2026), diterapkan ke juli 27 Nov 2026:
-- Laporan MESO (Monitoring Efek Samping Obat), Pengkajian Awal Keperawatan Ralan -> SATUSEHAT (kolom id_*),
-- PCRA/ICRA (FK anak jadi ON DELETE CASCADE).
-- WAJIB dijalankan SEBELUM jar baru dipakai:
--   * akses.java membaca kolom user.laporan_meso (kolom hilang = SEMUA user gagal login);
--   * RMPenilaianAwalKeperawatanRalan menyimpan baris dengan kolom id_* baru (tabel lama = simpan gagal).
-- Aman dijalankan ulang (IF NOT EXISTS / cek information_schema). Tidak menghapus data.
-- Jalankan di sikgitfeb dulu, lalu produksi (setelah backup). Urutan: laporan_meso sebelum laporan_meso_obat.


-- TABEL BARU: laporan_meso
CREATE TABLE IF NOT EXISTS `laporan_meso` (
  `no_laporan` varchar(20) NOT NULL,
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `nip` varchar(20) NOT NULL,
  `berat_badan` varchar(6) NOT NULL,
  `anamnesa` varchar(500) NOT NULL,
  `penyakit_utama` varchar(300) NOT NULL,
  `kesudahan_penyakit` enum('Sembuh','Sembuh Dengan Gejala Sisa','Belum Sembuh','Meninggal','Tidak Tahu') NOT NULL,
  `gangguan_ginjal` enum('Ya','Tidak') NOT NULL,
  `gangguan_hati` enum('Ya','Tidak') NOT NULL,
  `alergi` enum('Ya','Tidak') NOT NULL,
  `kondisi_medis_lain` enum('Ya','Tidak') NOT NULL,
  `faktor_industri` enum('Ya','Tidak') NOT NULL,
  `lain_lain` enum('Ya','Tidak') NOT NULL,
  `ket_lain_lain` varchar(100) NOT NULL,
  `manifestasi_eso` varchar(500) NOT NULL,
  `masalah_mutu` varchar(200) NOT NULL,
  `tgl_mula_eso` date NOT NULL,
  `kesudahan_eso` enum('Sembuh','Sembuh Dengan Gejala Sisa','Belum Sembuh','Meninggal','Tidak Tahu') NOT NULL,
  `tgl_kesudahan_eso` date NOT NULL,
  `riwayat_eso` varchar(300) NOT NULL,
  `keterangan_tambahan` varchar(500) NOT NULL,
  `data_laboratorium` varchar(300) NOT NULL,
  `tgl_pemeriksaan_lab` date NOT NULL,
  `naranjo_1` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_1` tinyint(4) NOT NULL,
  `naranjo_2` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_2` tinyint(4) NOT NULL,
  `naranjo_3` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_3` tinyint(4) NOT NULL,
  `naranjo_4` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_4` tinyint(4) NOT NULL,
  `naranjo_5` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_5` tinyint(4) NOT NULL,
  `naranjo_6` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_6` tinyint(4) NOT NULL,
  `naranjo_7` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_7` tinyint(4) NOT NULL,
  `naranjo_8` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_8` tinyint(4) NOT NULL,
  `naranjo_9` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_9` tinyint(4) NOT NULL,
  `naranjo_10` enum('-','Ya','Tidak','Tidak Diketahui') NOT NULL,
  `skor_naranjo_10` tinyint(4) NOT NULL,
  `skor_naranjo` tinyint(4) NOT NULL,
  `kategori_naranjo` enum('-','Highly Probable','Probable','Possible','Doubtful') NOT NULL,
  PRIMARY KEY (`no_laporan`),
  KEY `no_rawat` (`no_rawat`),
  KEY `nip` (`nip`),
  CONSTRAINT `laporan_meso_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `laporan_meso_ibfk_2` FOREIGN KEY (`nip`) REFERENCES `petugas` (`nip`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- TABEL BARU: laporan_meso_obat
CREATE TABLE IF NOT EXISTS `laporan_meso_obat` (
  `no_laporan` varchar(20) NOT NULL,
  `nama_obat` varchar(100) NOT NULL,
  `bentuk_sediaan` varchar(30) NOT NULL,
  `obat_jkn` enum('Ya','Tidak') NOT NULL,
  `no_batch` varchar(30) NOT NULL,
  `obat_dicurigai` enum('Ya','Tidak') NOT NULL,
  `cara` varchar(30) NOT NULL,
  `dosis_waktu` varchar(50) NOT NULL,
  `tgl_mulai` date NOT NULL,
  `tgl_akhir` date NOT NULL,
  `indikasi` varchar(100) NOT NULL,
  PRIMARY KEY (`no_laporan`,`nama_obat`,`bentuk_sediaan`,`no_batch`,`tgl_mulai`),
  CONSTRAINT `laporan_meso_obat_ibfk_1` FOREIGN KEY (`no_laporan`) REFERENCES `laporan_meso` (`no_laporan`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;








-- TABEL BERUBAH: penilaian_awal_keperawatan_ralan
ALTER TABLE `penilaian_awal_keperawatan_ralan`
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alat_bantu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_prothesa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adl` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_psikologis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hubungan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tinggal_dengan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekonomi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_budaya` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_skrining_gizi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';

-- TABEL BERUBAH: penilaian_awal_keperawatan_ralan_masalah
ALTER TABLE `penilaian_awal_keperawatan_ralan_masalah`
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '';

-- TABEL BERUBAH: penilaian_awal_keperawatan_ralan_rencana
ALTER TABLE `penilaian_awal_keperawatan_ralan_rencana`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '';

-- TABEL BERUBAH: user
ALTER TABLE `user`
  ADD COLUMN IF NOT EXISTS `laporan_meso` enum('true','false') DEFAULT NULL;


UPDATE `user` SET `laporan_meso`='false' WHERE `laporan_meso` IS NULL;

-- PCRA/ICRA: FK tabel anak -> ON DELETE CASCADE (form upstream baru menghapus induk saja).
-- Hanya dijalankan bila tabel ada; FK dibuat ulang (aman diulang).
-- pcra_icra_pengkajian_risiko_prakonstruksi_infeksi (DROP dan ADD dipisah: MariaDB menolak keduanya dalam satu ALTER, errno 121)
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_infeksi' AND CONSTRAINT_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_infeksi_ibfk_1' AND CONSTRAINT_TYPE='FOREIGN KEY')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_infeksi` DROP FOREIGN KEY `pcra_icra_pengkajian_risiko_prakonstruksi_infeksi_ibfk_1`','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_infeksi')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_infeksi` ADD CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_infeksi_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
-- pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran (DROP dan ADD dipisah: MariaDB menolak keduanya dalam satu ALTER, errno 121)
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran' AND CONSTRAINT_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran_ibfk_1' AND CONSTRAINT_TYPE='FOREIGN KEY')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran` DROP FOREIGN KEY `pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran_ibfk_1`','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran` ADD CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
-- pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area (DROP dan ADD dipisah: MariaDB menolak keduanya dalam satu ALTER, errno 121)
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area' AND CONSTRAINT_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area_ibfk_1' AND CONSTRAINT_TYPE='FOREIGN KEY')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area` DROP FOREIGN KEY `pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area_ibfk_1`','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area` ADD CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
-- pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan (DROP dan ADD dipisah: MariaDB menolak keduanya dalam satu ALTER, errno 121)
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan' AND CONSTRAINT_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan_ibfk_1' AND CONSTRAINT_TYPE='FOREIGN KEY')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan` DROP FOREIGN KEY `pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan_ibfk_1`','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan` ADD CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
-- pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian (DROP dan ADD dipisah: MariaDB menolak keduanya dalam satu ALTER, errno 121)
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian' AND CONSTRAINT_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian_ibfk_1' AND CONSTRAINT_TYPE='FOREIGN KEY')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian` DROP FOREIGN KEY `pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian_ibfk_1`','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian` ADD CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
-- pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan (DROP dan ADD dipisah: MariaDB menolak keduanya dalam satu ALTER, errno 121)
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan' AND CONSTRAINT_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan_ibfk_1' AND CONSTRAINT_TYPE='FOREIGN KEY')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan` DROP FOREIGN KEY `pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan_ibfk_1`','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan` ADD CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
-- pcra_icra_pengkajian_risiko_prakonstruksi_utilitas (DROP dan ADD dipisah: MariaDB menolak keduanya dalam satu ALTER, errno 121)
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_utilitas' AND CONSTRAINT_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_utilitas_ibfk_1' AND CONSTRAINT_TYPE='FOREIGN KEY')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_utilitas` DROP FOREIGN KEY `pcra_icra_pengkajian_risiko_prakonstruksi_utilitas_ibfk_1`','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
SET @s=IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_prakonstruksi_utilitas')>0,
  'ALTER TABLE `pcra_icra_pengkajian_risiko_prakonstruksi_utilitas` ADD CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_utilitas_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE','SELECT 1');
PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;
