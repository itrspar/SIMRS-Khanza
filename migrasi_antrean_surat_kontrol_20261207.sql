-- [juli] 7 Des 2026 - Menu "Daftar Antrean Mobile JKN" dari Surat Kontrol VClaim
-- Jalankan SEBELUM jar baru dipakai. Aman diulang (IF NOT EXISTS).
-- Tidak mengubah kolom tabel lama (INSERT tanpa daftar kolom di api-bpjsfktl tetap jalan).

-- Log asal antrean yang dibuat dari menu Surat Kontrol (siapa, kapan, bukti MJKN, balasan BPJS)
CREATE TABLE IF NOT EXISTS `referensi_mobilejkn_bpjs_sumber` (
  `nobooking` varchar(15) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `no_surat` varchar(40) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `sumber` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL DEFAULT 'surat_kontrol',
  `bukti_mjkn` enum('Ya','Tidak') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL DEFAULT 'Ya',
  `petugas` varchar(30) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL,
  `waktu` datetime NOT NULL,
  `pesan_bpjs` varchar(200) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL,
  PRIMARY KEY (`nobooking`) USING BTREE,
  INDEX `no_surat`(`no_surat`) USING BTREE,
  CONSTRAINT `referensi_mobilejkn_bpjs_sumber_ibfk_1` FOREIGN KEY (`nobooking`) REFERENCES `referensi_mobilejkn_bpjs` (`nobooking`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = latin1 COLLATE = latin1_swedish_ci;

-- Cek antrean aktif per nomor surat kontrol (dipakai menu & WS ambilantrean)
CREATE INDEX IF NOT EXISTS `nomorreferensi` ON `referensi_mobilejkn_bpjs` (`nomorreferensi`);

-- Pengaturan (setting/database.xml / databasesrv2.xml, BUKAN SQL):
--   <entry key="ANTREANMOBILEJKNSURATKONTROL">no</entry>   -> ubah ke yes untuk mengaktifkan menu
