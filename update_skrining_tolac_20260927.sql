-- Update struktur tabel skrining_tolac mengikuti upstream mas-elkhanza (commit 2026-09-24 s/d 2026-09-27)
-- Jalankan SEKALI sebelum memakai form Skrining TOLAC versi baru.
-- Nilai enum lama dikonversi ke nilai baru agar data yang sudah tersimpan tidak hilang.

-- 1. Longgarkan dulu ke varchar supaya nilai lama bisa diubah
ALTER TABLE `skrining_tolac`
  MODIFY `jenis_insisi` varchar(30) DEFAULT NULL,
  MODIFY `riwayat_pervaginam` varchar(30) DEFAULT NULL;

-- 2. Konversi nilai lama -> nilai baru
UPDATE `skrining_tolac` SET `jenis_insisi`='Transversal Rendah' WHERE `jenis_insisi`='transversal_rendah';
UPDATE `skrining_tolac` SET `jenis_insisi`='Klasik'             WHERE `jenis_insisi`='klasik';
UPDATE `skrining_tolac` SET `jenis_insisi`='Tidak Diketahui'    WHERE `jenis_insisi`='tidak_diketahui';
UPDATE `skrining_tolac` SET `riwayat_pervaginam`='Sebelum & Sesudah SC' WHERE `riwayat_pervaginam`='sebelum_sesudah';
UPDATE `skrining_tolac` SET `riwayat_pervaginam`='Sesudah SC Saja'      WHERE `riwayat_pervaginam`='sesudah_saja';
UPDATE `skrining_tolac` SET `riwayat_pervaginam`='Sebelum SC Saja'      WHERE `riwayat_pervaginam`='sebelum_saja';
UPDATE `skrining_tolac` SET `riwayat_pervaginam`='Tidak Pernah'         WHERE `riwayat_pervaginam`='tidak_pernah';

-- 3. Struktur final sesuai upstream
ALTER TABLE `skrining_tolac`
  MODIFY `jenis_insisi` enum('-','Transversal Rendah','Klasik','Tidak Diketahui') DEFAULT NULL,
  MODIFY `riwayat_pervaginam` enum('Sebelum & Sesudah SC','Sesudah SC Saja','Sebelum SC Saja','Tidak Pernah') DEFAULT NULL,
  MODIFY `presentasi_janin` varchar(30) DEFAULT NULL,
  ADD COLUMN `keterangan` varchar(100) NOT NULL DEFAULT '' AFTER `edukasi_diberikan`;
