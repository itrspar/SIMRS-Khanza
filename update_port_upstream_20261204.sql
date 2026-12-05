-- Port upstream mas-elkhanza 41fbf3131 -> f1aef903e (1-4 Des 2026), diterapkan ke juli 4 Des 2026:
--  * 6 tabel PCRA/ICRA Monitoring + Evaluasi Akhir (2 master item + 4 transaksi) + data master item;
--  * enum pcra_icra_pengkajian_risiko_infeksi.keputusan: 'Disetujui dengan persyaratan' -> 'Disetujui Dengan Persyaratan'
--    (beda huruf besar saja; nilai tersimpan tetap; hanya dijalankan bila masih versi lama);
--  * kolom id_observation_*/id_condition_*/id_careplan_*/id_composition (SATUSEHAT Composition RME) di tabel pengkajian
--    (ADD COLUMN IF NOT EXISTS, varchar(40) DEFAULT '', kolom lama tidak diubah);
--  * 4 kolom hak akses user (pcra_icra_item_monitoring, pcra_icra_monitoring, pcra_icra_item_evaluasi, pcra_icra_evaluasi_akhir).
-- WAJIB dijalankan SEBELUM jar baru dipakai: akses.java membaca kolom user.pcra_icra_* (hilang = SEMUA user gagal login).
-- Butuh update_port_upstream_20261130.sql sudah jalan (FK ke pcra_icra_pengkajian_risiko_infeksi).
-- Aman dijalankan ulang. Tidak menghapus data. Jalankan di sikgitfeb dulu, lalu produksi (setelah backup).

-- TABEL BARU: pcra_icra_item_monitoring
CREATE TABLE IF NOT EXISTS `pcra_icra_item_monitoring` (
  `kode_item` varchar(5) NOT NULL,
  `nama_item` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`kode_item`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_item_evaluasi
CREATE TABLE IF NOT EXISTS `pcra_icra_item_evaluasi` (
  `kode_item` varchar(5) NOT NULL,
  `nama_item` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`kode_item`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_monitoring
CREATE TABLE IF NOT EXISTS `pcra_icra_monitoring` (
  `no_monitoring` varchar(20) NOT NULL,
  `no_icra` varchar(20) NOT NULL,
  `tanggal_monitoring` datetime NOT NULL,
  `lokasi_pengukuran` varchar(100) DEFAULT NULL,
  `partikel` varchar(10) DEFAULT NULL,
  `tekanan_diferensial` varchar(10) DEFAULT NULL,
  `suhu` varchar(10) DEFAULT NULL,
  `kelembapan` varchar(10) DEFAULT NULL,
  `temuan` varchar(250) DEFAULT NULL,
  `tindak_lanjut` varchar(250) DEFAULT NULL,
  `kesimpulan` enum('Patuh','Perlu Perbaikan','Pekerjaan Dihentikan') NOT NULL,
  `pengawas_pelaksana` varchar(50) DEFAULT NULL,
  `nik_ppi` varchar(20) NOT NULL,
  PRIMARY KEY (`no_monitoring`),
  KEY `no_icra` (`no_icra`),
  KEY `nik_ppi` (`nik_ppi`),
  CONSTRAINT `pcra_icra_monitoring_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_monitoring_ibfk_2` FOREIGN KEY (`nik_ppi`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_monitoring_item
CREATE TABLE IF NOT EXISTS `pcra_icra_monitoring_item` (
  `no_monitoring` varchar(20) NOT NULL,
  `kode_item` varchar(5) NOT NULL,
  `hasil` enum('Sesuai','Tidak Sesuai','Tidak Berlaku') NOT NULL,
  `keterangan` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`no_monitoring`,`kode_item`),
  KEY `kode_item` (`kode_item`),
  CONSTRAINT `pcra_icra_monitoring_item_ibfk_1` FOREIGN KEY (`no_monitoring`) REFERENCES `pcra_icra_monitoring` (`no_monitoring`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_monitoring_item_ibfk_2` FOREIGN KEY (`kode_item`) REFERENCES `pcra_icra_item_monitoring` (`kode_item`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_evaluasi_akhir
CREATE TABLE IF NOT EXISTS `pcra_icra_evaluasi_akhir` (
  `no_evaluasi` varchar(20) NOT NULL,
  `no_icra` varchar(20) NOT NULL,
  `tanggal_evaluasi` datetime NOT NULL,
  `jenis_sampel` varchar(50) DEFAULT NULL,
  `hasil_sampel` varchar(100) DEFAULT NULL,
  `temuan` varchar(250) DEFAULT NULL,
  `rekomendasi` varchar(250) DEFAULT NULL,
  `kesimpulan` enum('Layak Dibuka Kembali','Layak Dengan Catatan','Belum Layak') NOT NULL,
  `pengawas_pelaksana` varchar(50) DEFAULT NULL,
  `nik_ppi` varchar(20) NOT NULL,
  `nik_ipsrs` varchar(20) NOT NULL,
  `nik_k3rs` varchar(20) NOT NULL,
  PRIMARY KEY (`no_evaluasi`),
  KEY `no_icra` (`no_icra`),
  KEY `nik_ppi` (`nik_ppi`),
  KEY `nik_ipsrs` (`nik_ipsrs`),
  KEY `nik_k3rs` (`nik_k3rs`),
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_2` FOREIGN KEY (`nik_ppi`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_3` FOREIGN KEY (`nik_ipsrs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_4` FOREIGN KEY (`nik_k3rs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
-- TABEL BARU: pcra_icra_evaluasi_akhir_item
CREATE TABLE IF NOT EXISTS `pcra_icra_evaluasi_akhir_item` (
  `no_evaluasi` varchar(20) NOT NULL,
  `kode_item` varchar(5) NOT NULL,
  `hasil` enum('Sesuai','Tidak Sesuai','Tidak Berlaku') NOT NULL,
  `keterangan` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`no_evaluasi`,`kode_item`),
  KEY `kode_item` (`kode_item`),
  CONSTRAINT `pcra_icra_evaluasi_akhir_item_ibfk_1` FOREIGN KEY (`no_evaluasi`) REFERENCES `pcra_icra_evaluasi_akhir` (`no_evaluasi`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_item_ibfk_2` FOREIGN KEY (`kode_item`) REFERENCES `pcra_icra_item_evaluasi` (`kode_item`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- data master item (INSERT IGNORE: tidak menimpa isian RS)
INSERT IGNORE INTO `pcra_icra_item_monitoring` VALUES ('IM001','Barrier/partisi terpasang utuh dan tanpa celah'),('IM002','Pintu akses kerja tertutup dan terkunci'),('IM003','Matras perekat (sticky mat) terpasang dan bersih'),('IM004','Pekerja memakai APD dan penutup sepatu sesuai ketentuan'),('IM005','Debu terkendali (penyemprotan/vakum HEPA saat bekerja)'),('IM006','Tekanan negatif area kerja terjaga'),('IM007','Jalur pekerja dan material sesuai rute yang ditetapkan'),('IM008','Material dan sampah konstruksi diangkut dalam wadah tertutup'),('IM009','Area kerja dan jalur dibersihkan setiap hari'),('IM010','Saluran/filter HVAC area kerja terlindungi'),('IM011','Tidak ada kebocoran atau genangan air'),('IM012','Area pasien di sekitar pekerjaan bebas debu');
INSERT IGNORE INTO `pcra_icra_item_evaluasi` VALUES ('IE001','Area kerja dibersihkan menyeluruh (pembersihan terminal)'),('IE002','Sisa material dan sampah konstruksi sudah dikeluarkan'),('IE003','Barrier/partisi dibongkar bertahap dengan debu terkendali'),('IE004','Permukaan dan lantai dibersihkan basah dan didisinfeksi'),('IE005','Filter HVAC area kerja diperiksa/diganti'),('IE006','Saluran air dialirkan (flushing) sebelum digunakan kembali'),('IE007','Tidak ada kebocoran, genangan air, atau jamur'),('IE008','Instalasi dan peralatan berfungsi baik dan aman'),('IE009','Tekanan ruangan dan ventilasi sesuai standar'),('IE010','Area pasien di sekitar pekerjaan bebas debu dan kontaminasi');

-- enum keputusan: ubah huruf hanya bila masih versi lama (dibandingkan BINARY)
SET @s=(SELECT 'ALTER TABLE `pcra_icra_pengkajian_risiko_infeksi` MODIFY COLUMN `keputusan` enum(''Disetujui'',''Disetujui Dengan Persyaratan'',''Ditunda'') DEFAULT NULL' FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pcra_icra_pengkajian_risiko_infeksi' AND COLUMN_NAME='keputusan' AND BINARY COLUMN_TYPE LIKE BINARY '%dengan persyaratan%');
SET @s=IFNULL(@s,'SELECT 1'); PREPARE q FROM @s; EXECUTE q; DEALLOCATE PREPARE q;

-- kolom SATUSEHAT Composition RME
ALTER TABLE `penilaian_awal_keperawatan_gigi`
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_riwayat_perawatan_gigi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kebiasaan_sikat_gigi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kebiasaan_lain` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alat_bantu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_prothesa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_psikologis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hubungan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tinggal_dengan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekonomi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_budaya` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan_mulut` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_gigi_masalah`
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_kebidanan`
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lila` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tfu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bjj` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_obstetri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_menstruasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_perkawinan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hpht` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_usia_kehamilan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tp` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_imunisasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gpa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ginekologi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kebiasaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kb` varchar(40) DEFAULT '',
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
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_careplan_tindakan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_bayi`
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lp` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ld` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_urutan_anak` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_riwayat_kelahiran` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tumbuh_kembang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alat_bantu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_prothesa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adl` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_psikologis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hubungan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pengasuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekonomi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_budaya` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_skrining_gizi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_bayi_masalah`
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_geriatri`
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
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi_kebutuhan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_frailty` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_masalah_geriatri`
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_masalah_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rkd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fp` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rh_keluarga` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bunuh_diri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_napza` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_merokok` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kopi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_skrining_gizi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adl` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_aktivitas` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_sk_penampilan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_sk_kognitif` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_sk_persepsi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_rencana_anak`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_rencana_geriatri`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_rencana_gigi`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_rencana_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_fisioterapi`
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan_fisio` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alat_bantu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_prothesa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_deformitas` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adl` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ket_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pengukuran` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana_terapi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';

-- kolom hak akses user
ALTER TABLE `user`
  ADD COLUMN IF NOT EXISTS `pcra_icra_item_monitoring` enum('true','false') DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `pcra_icra_monitoring` enum('true','false') DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `pcra_icra_item_evaluasi` enum('true','false') DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `pcra_icra_evaluasi_akhir` enum('true','false') DEFAULT NULL;
UPDATE `user` SET `pcra_icra_item_monitoring`='false' WHERE `pcra_icra_item_monitoring` IS NULL;
UPDATE `user` SET `pcra_icra_monitoring`='false' WHERE `pcra_icra_monitoring` IS NULL;
UPDATE `user` SET `pcra_icra_item_evaluasi`='false' WHERE `pcra_icra_item_evaluasi` IS NULL;
UPDATE `user` SET `pcra_icra_evaluasi_akhir`='false' WHERE `pcra_icra_evaluasi_akhir` IS NULL;
