-- Migrasi: tambah kolom statusbridging pada tabel kamar
-- Fungsinya sebagai gate terpisah dari statustempattidur: mengontrol apakah kamar ini ikut
-- disinkronkan ke sistem eksternal (BPJS Aplicare via AplicareKetersediaanKamar, dan SatuSehat
-- via SatuSehatMapingLokasi tab "Lokasi Ranap").
-- Diletakkan setelah statustempattidur (kolom terakhir saat ini) agar semua INSERT positional
-- yang sudah ada tinggal append satu value di akhir, tanpa menggeser index kolom lain.
--
-- Backfill otomatis: semua kamar existing akan diisi 'Aktif' oleh DEFAULT saat ALTER dijalankan
-- (tidak mengubah perilaku bridging yang sudah berjalan).
--
-- Jalankan setelah backup tabel kamar, mis:
--   mysqldump -u root sikgitfeb kamar > kamar_backup_sebelum_statusbridging.sql

ALTER TABLE `kamar`
  ADD COLUMN `statusbridging` ENUM('Aktif','Non Aktif') NOT NULL DEFAULT 'Aktif'
  AFTER `statustempattidur`;
