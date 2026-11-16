-- Migrasi: tabel pelacak IHS bayi baru lahir yang didaftarkan ke SATUSEHAT lewat identifier
-- "nik-ibu" (bayi belum punya NIK sendiri, jadi key-nya no_rawat, BUKAN NIK seperti
-- satu_sehat_ihs_patient).
--
-- Dipakai oleh bridging.SatuSehatKirimBayiBaruLahir (menu "Daftar IHS") dan dibaca oleh
-- bridging.SatuSehatCekNIK.ihsPasienAtauBayi() saat mengirim Encounter/Immunization untuk
-- kunjungan bayi yang no_ktp pasien-nya belum benar-benar NIK bayi sendiri.
--
-- Jalankan setelah backup, mis:
--   mysqldump -u root sikgitfeb reg_periksa > reg_periksa_backup_sebelum_bayi_baru_lahir.sql

CREATE TABLE IF NOT EXISTS `satu_sehat_bayi_baru_lahir` (
  `no_rawat` varchar(17) NOT NULL,
  `ihs_bayi` varchar(60) DEFAULT NULL,
  `tgl_kirim` datetime DEFAULT NULL,
  PRIMARY KEY (`no_rawat`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
