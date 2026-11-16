-- Perbaikan 24 Okt 2026: upstream mengubah enum penilaian_grace_scor (killip & deviasi_st).
-- Jalankan HANYA kalau tabel penilaian_grace_scor sudah dibuat dari script lama (gejala: 'Data truncated for column killip').
-- Data uji lama (nilai 'I','II','Tidak','Ya') tidak bisa dikonversi: hapus dulu bila ada.

SELECT COUNT(*) AS jumlah_data_lama FROM `penilaian_grace_scor`;
-- DELETE FROM `penilaian_grace_scor`;   -- buka komentar ini bila jumlahnya hanya data uji

ALTER TABLE `penilaian_grace_scor`
  MODIFY COLUMN `killip` enum('I : Tidak Ada Ronkhi Di Paru','II : Ronkhi Di Setengah Bawah Paru','III : Ronkhi Hingga Setengah Atas Paru Disertai Edema Paru','IV : Syok Kardiogenik (TD < 90 mmHg)') NOT NULL,
  MODIFY COLUMN `deviasi_st` enum('Tidak Ada Deviasi Signifikan','ST Elevasi Atau ST Depresi > 1 mm') NOT NULL;
