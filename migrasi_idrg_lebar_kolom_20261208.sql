-- Perbaikan "Data too long" saat simpan hasil iDRG (Final) -- 8 Des 2026
-- Penyebab: idrg_diagnosa.icd10 varchar(5), padahal kode ICD-10 2010 IM memakai titik
--           (mis. S72.01 = 6 karakter, Y11.24 = 6, S72.001 = 7). 26.294 dari 40.806 kode ICD-10 > 5 karakter.
-- Aman dijalankan berulang (hanya memperlebar kolom, data lama tidak berubah).
-- Jalankan SEBELUM user mencoba grouping/final iDRG lagi.

ALTER TABLE `idrg_diagnosa` MODIFY COLUMN `icd10` varchar(10) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL;

-- Pencegahan (belum terbukti bermasalah; deskripsi top-up dari E-Klaim)
ALTER TABLE `idrg_topup` MODIFY COLUMN `description` varchar(255) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL;

-- Cek (hanya SELECT): idrg_diagnosa.icd10 harus varchar(10), idrg_topup.description varchar(255)
-- SELECT table_name, column_name, column_type FROM information_schema.columns
--  WHERE table_schema=DATABASE() AND ((table_name='idrg_diagnosa' AND column_name='icd10') OR (table_name='idrg_topup' AND column_name='description'));
