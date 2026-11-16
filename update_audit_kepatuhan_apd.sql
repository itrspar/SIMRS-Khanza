-- ============================================================
-- Update: Tambah nilai 'Tidak Diperlukan' pada tabel audit_kepatuhan_apd
-- Database: MySQL (SIMRS Khanza)
-- Tanggal: 2026-06-30
-- Keterangan: Tidak menghapus data lama, hanya memperluas ENUM
-- ============================================================

ALTER TABLE `audit_kepatuhan_apd`
    MODIFY COLUMN `topi`          ENUM('Ya','Tidak','Tidak Diperlukan') DEFAULT NULL,
    MODIFY COLUMN `masker`        ENUM('Ya','Tidak','Tidak Diperlukan') DEFAULT NULL,
    MODIFY COLUMN `kacamata`      ENUM('Ya','Tidak','Tidak Diperlukan') DEFAULT NULL,
    MODIFY COLUMN `sarungtangan`  ENUM('Ya','Tidak','Tidak Diperlukan') DEFAULT NULL,
    MODIFY COLUMN `apron`         ENUM('Ya','Tidak','Tidak Diperlukan') DEFAULT NULL,
    MODIFY COLUMN `sepatu`        ENUM('Ya','Tidak','Tidak Diperlukan') DEFAULT NULL;

-- Verifikasi hasil ALTER
DESCRIBE `audit_kepatuhan_apd`;
