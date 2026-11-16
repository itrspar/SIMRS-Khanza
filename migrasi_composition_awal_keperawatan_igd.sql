-- Adopsi upstream 22 Okt 2026: Composition SATUSEHAT 'Awal Keperawatan IGD'
-- JALANKAN BERSAMAAN dengan penggantian jar di SEMUA komputer (INSERT form posisional: kolom tidak cocok = gagal simpan).
-- Backup dulu: CREATE TABLE penilaian_awal_keperawatan_igd_bak AS SELECT * FROM penilaian_awal_keperawatan_igd;

ALTER TABLE `penilaian_awal_keperawatan_igd`
  ADD COLUMN `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_status_kehamilan` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_gravida` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_para` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_abortus` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_hpht` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_tekanan` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_pupil` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_neurosensorik` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_integumen` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_turgor` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_edema` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_mukosa` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_perdarahan` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_intoksikasi` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_eliminasi` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_psikologis` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_jiwa` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_perilaku` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_hubungan` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_tinggal_dengan` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_budaya` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_pendidikan_pj` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_kemampuan` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_aktifitas` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_alat_bantu` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN `id_composition` varchar(40) DEFAULT '';

-- Opsi "-" di combo
ALTER TABLE `penilaian_awal_keperawatan_igd` MODIFY COLUMN `status_kehamilan` enum('-','Tidak Hamil','Hamil') NOT NULL;
ALTER TABLE `penilaian_awal_keperawatan_igd` MODIFY COLUMN `provokes` enum('-','Proses Penyakit','Benturan','Lain-lain') NOT NULL;
ALTER TABLE `penilaian_awal_keperawatan_igd` MODIFY COLUMN `quality` enum('-','Seperti Tertusuk','Berdenyut','Teriris','Tertindih','Tertiban','Lain-lain') NOT NULL;
