-- Cek prasyarat DB untuk jar Service SATUSEHAT baru (18 Nov 2026). HANYA SELECT, aman di produksi.
-- Status BELUM = jalankan file migrasi di kolom "berkas" (di root repo) SEBELUM service baru dijalankan.
-- Status SEDIKIT/KOSONG = bukan galat, hanya peringatan data (mapping belum diisi -> resource itu tak terkirim).

SELECT 1 AS no, 'satu_sehat_nutritionorder' AS butuh, 'satu_sehat_nutritionorder.sql' AS berkas,
  IF(EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='satu_sehat_nutritionorder' AND COLUMN_NAME='id_nutritionorder'),'SUDAH','BELUM') AS status,
  'NutritionOrder otomatis di service (baru)' AS untuk
UNION ALL SELECT 2, 'satu_sehat_mapping_diet.code_system + jenis', 'satu_sehat_mapping_diet_terisi.sql',
  IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='satu_sehat_mapping_diet' AND COLUMN_NAME IN ('code_system','jenis'))=2,'SUDAH','BELUM'),
  'jenis/tekstur diet NutritionOrder (tanpa ini hanya jadwal+instruksi)'
UNION ALL SELECT 3, 'satu_sehat_bayi_baru_lahir', 'migration_satu_sehat_bayi_baru_lahir.sql',
  IF(EXISTS(SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='satu_sehat_bayi_baru_lahir'),'SUDAH','BELUM'),
  'IHS bayi baru lahir otomatis (semua resource)'
UNION ALL SELECT 4, 'satu_sehat_imagingstudy.jenis', 'alter_satu_sehat_imagingstudy_jenis.sql',
  IF(EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='satu_sehat_imagingstudy' AND COLUMN_NAME='jenis'),'SUDAH','BELUM'),
  'ImagingStudy radiologi + USG'
UNION ALL SELECT 5, 'pengiriman_orthanc_usg index idx_no_rawat', 'alter_pengiriman_orthanc_usg_index.sql',
  IF(EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='pengiriman_orthanc_usg' AND INDEX_NAME='idx_no_rawat'),'SUDAH','BELUM'),
  'kecepatan query USG'
UNION ALL SELECT 6, 'tabel satu_sehat_*_usg (4)', 'satu_sehat_{servicerequest,specimen,observation,diagnosticreport}_usg.sql',
  IF((SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN
     ('satu_sehat_servicerequest_usg','satu_sehat_specimen_usg','satu_sehat_observation_usg','satu_sehat_diagnosticreport_usg'))=4,'SUDAH','BELUM'),
  'rantai SATUSEHAT USG'
UNION ALL SELECT 7, 'hasil_pemeriksaan_usg_gynecologi', 'hasil_pemeriksaan_usg_gynecologi.sql',
  IF(EXISTS(SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='hasil_pemeriksaan_usg_gynecologi'),'SUDAH','BELUM'),
  'USG gynecologi (specimen/observation/DR)'
UNION ALL SELECT 8, 'kamar_inap index tgl_keluar', '(bawaan Khanza)',
  IF(EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='kamar_inap' AND COLUMN_NAME='tgl_keluar'),'SUDAH','BELUM'),
  'daftar ranap pulang (RANAPKIRIMSAATPULANG)';

-- Peringatan data mapping (jumlah baris; 0 = resource terkait tidak akan terkirim)
SELECT
  (SELECT COUNT(*) FROM satu_sehat_mapping_lab)       AS mapping_lab,
  (SELECT COUNT(*) FROM satu_sehat_mapping_radiologi) AS mapping_radiologi,
  (SELECT COUNT(*) FROM satu_sehat_mapping_lokasi_ralan) AS mapping_lokasi_ralan;
