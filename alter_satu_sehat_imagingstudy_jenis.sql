/*
 Migrasi tabel satu_sehat_imagingstudy untuk modul "Kirim Imaging Study (DICOM) Satu Sehat"

 - Melepas foreign key ke permintaan_radiologi & reg_periksa supaya noorder USG
   (pola NNNUSGddMMyyyy, tersimpan di pengiriman_orthanc_usg, tidak ada di permintaan_radiologi)
   bisa ikut disimpan.
 - Menambah kolom `jenis` ('radiologi' / 'usg') sebagai pembeda sumber order.
 - Menambah kolom `embed_status` untuk mencatat status penyisipan referensi ImagingStudy
   ke Observation & DiagnosticReport.

 Aman dijalankan berulang (pakai IF EXISTS / IF NOT EXISTS - MariaDB 10.0+).
*/

SET FOREIGN_KEY_CHECKS = 0;

ALTER TABLE `satu_sehat_imagingstudy` DROP FOREIGN KEY IF EXISTS `satu_sehat_imagingstudy_ibfk_1`;
ALTER TABLE `satu_sehat_imagingstudy` DROP FOREIGN KEY IF EXISTS `satu_sehat_imagingstudy_ibfk_2`;

ALTER TABLE `satu_sehat_imagingstudy`
  ADD COLUMN IF NOT EXISTS `jenis` varchar(15) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL DEFAULT 'radiologi' AFTER `no_rawat`;

ALTER TABLE `satu_sehat_imagingstudy`
  ADD COLUMN IF NOT EXISTS `embed_status` varchar(150) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL AFTER `response_kirim`;

SET FOREIGN_KEY_CHECKS = 1;
