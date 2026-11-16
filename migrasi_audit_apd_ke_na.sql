-- Audit Kepatuhan APD: ikut upstream (nilai 'NA'), data lama 'Tidak Diperlukan' dimigrasi menjadi 'NA'.
-- Aman dijalankan dari kondisi manapun: enum lama ('Ya','Tidak'), kustom ('Ya','Tidak','Tidak Diperlukan'),
-- atau sudah ('Ya','Tidak','NA'); aman diulang. Tidak ada data yang hilang.
-- Jalankan bersamaan dengan penggantian khanza.jar (form lama memakai 'Tidak Diperlukan').
-- Cadangan: CREATE TABLE audit_kepatuhan_apd_bak AS SELECT * FROM audit_kepatuhan_apd;

-- 1) perluas dulu ke himpunan gabungan supaya nilai lama tetap sah
ALTER TABLE `audit_kepatuhan_apd`
  MODIFY COLUMN `topi`         enum('Ya','Tidak','Tidak Diperlukan','NA') DEFAULT NULL,
  MODIFY COLUMN `masker`       enum('Ya','Tidak','Tidak Diperlukan','NA') DEFAULT NULL,
  MODIFY COLUMN `kacamata`     enum('Ya','Tidak','Tidak Diperlukan','NA') DEFAULT NULL,
  MODIFY COLUMN `sarungtangan` enum('Ya','Tidak','Tidak Diperlukan','NA') DEFAULT NULL,
  MODIFY COLUMN `apron`        enum('Ya','Tidak','Tidak Diperlukan','NA') DEFAULT NULL,
  MODIFY COLUMN `sepatu`       enum('Ya','Tidak','Tidak Diperlukan','NA') DEFAULT NULL;

-- 2) pindahkan data
UPDATE `audit_kepatuhan_apd` SET
  `topi`         = IF(`topi`         = 'Tidak Diperlukan', 'NA', `topi`),
  `masker`       = IF(`masker`       = 'Tidak Diperlukan', 'NA', `masker`),
  `kacamata`     = IF(`kacamata`     = 'Tidak Diperlukan', 'NA', `kacamata`),
  `sarungtangan` = IF(`sarungtangan` = 'Tidak Diperlukan', 'NA', `sarungtangan`),
  `apron`        = IF(`apron`        = 'Tidak Diperlukan', 'NA', `apron`),
  `sepatu`       = IF(`sepatu`       = 'Tidak Diperlukan', 'NA', `sepatu`);

-- 3) rapikan ke bentuk upstream
ALTER TABLE `audit_kepatuhan_apd`
  MODIFY COLUMN `topi`         enum('Ya','Tidak','NA') DEFAULT NULL,
  MODIFY COLUMN `masker`       enum('Ya','Tidak','NA') DEFAULT NULL,
  MODIFY COLUMN `kacamata`     enum('Ya','Tidak','NA') DEFAULT NULL,
  MODIFY COLUMN `sarungtangan` enum('Ya','Tidak','NA') DEFAULT NULL,
  MODIFY COLUMN `apron`        enum('Ya','Tidak','NA') DEFAULT NULL,
  MODIFY COLUMN `sepatu`       enum('Ya','Tidak','NA') DEFAULT NULL;

-- Cek: seharusnya 0 baris berisi nilai kosong ('') hasil konversi gagal
SELECT COUNT(*) AS baris_rusak FROM `audit_kepatuhan_apd`
 WHERE `topi`='' OR `masker`='' OR `kacamata`='' OR `sarungtangan`='' OR `apron`='' OR `sepatu`='';
