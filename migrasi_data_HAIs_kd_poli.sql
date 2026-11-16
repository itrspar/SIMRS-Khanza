-- Migrasi tambah kolom kd_poli ke tabel data_HAIs (untuk Data HAIs Rawat Jalan/IGD)
-- PENTING: jalankan SATU-PER-SATU (blok per blok), jangan seluruh file sekaligus.
-- Kalau salah satu ALTER sebelumnya sudah sempat berhasil, cukup lanjutkan dari
-- baris yang belum berhasil (cek dulu dengan DESCRIBE data_HAIs;).

-- Langkah 0: cek dulu kolom apa saja yang sudah ada
DESCRIBE data_HAIs;

-- Langkah 1: tambah kolom (jalankan ini dulu, sendirian)
ALTER TABLE data_HAIs ADD COLUMN kd_poli char(5) DEFAULT NULL;

-- Langkah 2: cek lagi setelah langkah 1 sukses
DESCRIBE data_HAIs;

-- Langkah 3: tambah index (jalankan sendirian setelah langkah 1 sukses)
ALTER TABLE data_HAIs ADD KEY kd_poli (kd_poli);

-- Langkah 4: tambah foreign key (jalankan sendirian setelah langkah 3 sukses)
ALTER TABLE data_HAIs ADD CONSTRAINT data_HAIs_ibfk_3 FOREIGN KEY (kd_poli) REFERENCES poliklinik (kd_poli) ON DELETE CASCADE ON UPDATE CASCADE;

-- Langkah 5: verifikasi akhir, harus terlihat kolom kd_poli + FK-nya
SHOW CREATE TABLE data_HAIs;
