-- Migrasi: tabel cache mapping NIK pasien -> IHS number SATUSEHAT.
-- Dipakai oleh bridging.SatuSehatCekNIK (cekIHS/daftarkanPasien/cekIHSAtauBuat), yang hanya
-- dipanggil dari menu Pasien (tombol "IHS" + trigger otomatis sesudah simpan/edit data pasien).
--
-- FK ke pasien.no_ktp: ON DELETE CASCADE supaya mapping ikut hilang saat data pasien dihapus,
-- ON UPDATE CASCADE supaya mapping ikut mengikuti bila no_ktp pasien dikoreksi.
--
-- Jalankan setelah backup, mis:
--   mysqldump -u root sikgitfeb pasien > pasien_backup_sebelum_ihs.sql

CREATE TABLE IF NOT EXISTS `satu_sehat_ihs_patient` (
  `nikpasien` varchar(20) NOT NULL,
  `ihspasien` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`nikpasien`) USING BTREE,
  CONSTRAINT `ihs` FOREIGN KEY (`nikpasien`) REFERENCES `pasien` (`no_ktp`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci ROW_FORMAT=COMPACT;
