-- Migrasi: tambah kolom status (kehadiran dokter, gaya FIDS) pada tabel jadwal
-- Diletakkan setelah jam_selesai (kolom "jam praktek"), sebelum kd_poli.
-- Backfill otomatis: semua baris lama akan diisi 'TERJADWAL' oleh DEFAULT saat ALTER dijalankan.
--
-- Jalankan setelah backup tabel jadwal, mis:
--   mysqldump -u root sikgitfeb jadwal > jadwal_backup_sebelum_status.sql

ALTER TABLE `jadwal`
  ADD COLUMN `status` ENUM(
    'TERJADWAL',
    'HADIR',
    'TERLAMBAT',
    'TIDAK HADIR',
    'CUTI',
    'DIBATALKAN / DIGANTI DOKTER LAIN'
  ) NOT NULL DEFAULT 'TERJADWAL'
  AFTER `jam_selesai`;
