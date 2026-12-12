-- =====================================================================================================
-- Migrasi juli 12 Des 2026: "Analisa dari Billing" belajar dari koreksi petugas koder.
--   * Hanya CREATE TABLE IF NOT EXISTS. Tidak ada ALTER/DROP/UPDATE pada tabel lama. Boleh dijalankan ulang.
--   * Jar baru tetap berjalan walau migrasi ini belum dijalankan (fitur belajar otomatis nonaktif).
--   * Isi tabel: nama tarif billing + jenis + komponen pilihan koder + jumlah koreksi. TIDAK berisi data pasien.
-- Charset latin1 = sama dengan billing.nm_perawatan (varchar(200) latin1) agar pencocokan nama tetap sama.
-- =====================================================================================================

CREATE TABLE IF NOT EXISTS idrg_billing_belajar (
  nm_perawatan varchar(200) NOT NULL,
  status varchar(30) NOT NULL,
  komponen varchar(30) NOT NULL COMMENT 'kunci tarif E-Klaim (prosedur_non_bedah, konsultasi, ...) atau - = diabaikan',
  jumlah int NOT NULL DEFAULT 1 COMMENT 'berapa kali petugas memilih komponen ini',
  petugas varchar(20) DEFAULT NULL COMMENT 'kode petugas terakhir yang memilih',
  diperbarui datetime DEFAULT NULL,
  PRIMARY KEY (nm_perawatan, status, komponen)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
