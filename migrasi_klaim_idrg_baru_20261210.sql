-- =====================================================================
-- [juli] Migrasi form klaim iDRG/INACBG baru (bridging.klaim.KlaimIDRG) — 10 Des 2026
-- Rancangan: RANCANGAN_FORM_KLAIM_IDRG.md §8 dan §8a
--
-- AMAN:
--   * Hanya CREATE TABLE IF NOT EXISTS + INSERT IGNORE. Tidak ada ALTER/DROP/UPDATE pada tabel lama.
--   * Boleh dijalankan ulang (idempoten).
--   * Form lama INACBGDataIDRG tidak membaca tabel ini, jadi tidak terpengaruh.
--   * Jar baru tetap berjalan walau migrasi ini belum dijalankan (fitur tambahan otomatis nonaktif).
--
-- SEBELUM MENJALANKAN DI PRODUKSI, cek tipe kunci induk (harus varchar(40) latin1 / varchar(15) latin1):
--   select table_name,column_name,column_type,character_set_name from information_schema.columns
--    where table_schema=database() and ((table_name='bridging_sep' and column_name='no_sep')
--       or (table_name='pasien' and column_name='no_rkm_medis'));
--   Bila berbeda, sesuaikan tipe no_sep di bawah agar FK bisa dibuat (jangan ubah tabel lama).
--
-- Charset: tabel ber-FK ke bridging_sep memakai latin1 (sama dengan induk, agar index join tetap hidup).
-- idrg_klaim_arsip & idrg_klaim_log memakai utf8mb4 karena berisi teks JSON/pesan bebas dan tidak di-join.
-- =====================================================================

-- 1. Saklar manual & parameter tambahan per SEP (§7a)
CREATE TABLE IF NOT EXISTS idrg_klaim_tambahan (
  no_sep varchar(40) NOT NULL,
  kelas_eksekutif enum('0','1') NOT NULL DEFAULT '0',
  alteplase_ind enum('0','1') NULL,
  nomor_kartu_t varchar(20) NULL,
  bayi_lahir_status_cd enum('1','2') NULL,
  bagian_manual varchar(500) NULL COMMENT 'JSON saklar, mis. {"alteplase":"on","icu":"off"}',
  nilai_manual text NULL COMMENT 'JSON isian yang dikoreksi petugas',
  diperbarui datetime NOT NULL,
  diperbarui_oleh varchar(30) NULL,
  PRIMARY KEY (no_sep),
  CONSTRAINT idrg_klaim_tambahan_ibfk_1 FOREIGN KEY (no_sep) REFERENCES bridging_sep (no_sep) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- 2. Rincian kelahiran untuk klaim persalinan (juknis persalinan, fitur_persalinan)
CREATE TABLE IF NOT EXISTS idrg_klaim_persalinan (
  no_sep varchar(40) NOT NULL,
  urutan tinyint NOT NULL,
  cara enum('vaginal','sc') NOT NULL,
  waktu_lahir datetime NOT NULL,
  letak_janin enum('kepala','sungsang','lintang') NOT NULL,
  kondisi enum('livebirth','stillbirth') NOT NULL,
  use_manual enum('0','1') NOT NULL DEFAULT '0',
  use_forcep enum('0','1') NOT NULL DEFAULT '0',
  use_vacuum enum('0','1') NOT NULL DEFAULT '0',
  shk_ambil enum('ya','tidak') NULL,
  shk_lokasi enum('tumit','vena') NULL,
  shk_waktu datetime NULL,
  shk_alasan enum('tidak-dapat','akses-sulit') NULL,
  PRIMARY KEY (no_sep, urutan),
  CONSTRAINT idrg_klaim_persalinan_ibfk_1 FOREIGN KEY (no_sep) REFERENCES bridging_sep (no_sep) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- 3. Validasi SITB per SEP (inacbg_validasi_tb lama per RM tetap ditulis juga)
CREATE TABLE IF NOT EXISTS inacbg_validasi_sitb (
  no_sep varchar(40) NOT NULL,
  no_rkm_medis varchar(15) NOT NULL,
  no_sitb varchar(30) NOT NULL,
  waktu datetime NOT NULL,
  PRIMARY KEY (no_sep),
  KEY no_rkm_medis (no_rkm_medis),
  CONSTRAINT inacbg_validasi_sitb_ibfk_1 FOREIGN KEY (no_sep) REFERENCES bridging_sep (no_sep) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- 4. Jejak aksi petugas; tanpa FK agar jejak tetap ada walau SEP dihapus
CREATE TABLE IF NOT EXISTS idrg_klaim_log (
  id bigint NOT NULL AUTO_INCREMENT,
  no_sep varchar(40) NOT NULL,
  waktu datetime NOT NULL,
  petugas varchar(30) NOT NULL,
  aksi varchar(40) NOT NULL,
  rincian varchar(1000) NULL COMMENT 'ringkas, tanpa kunci/token',
  PRIMARY KEY (id),
  KEY no_sep (no_sep),
  KEY waktu (waktu)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 5. Arsip request/response E-Klaim (kriteria 25). Berisi data pasien: hanya dibaca dari form klaim.
--    Request disimpan sebelum enkripsi dan tidak memuat kunci E-Klaim.
CREATE TABLE IF NOT EXISTS idrg_klaim_arsip (
  id bigint NOT NULL AUTO_INCREMENT,
  no_sep varchar(40) NOT NULL,
  waktu datetime NOT NULL,
  metode varchar(40) NOT NULL,
  kode_respons varchar(10) NULL,
  permintaan mediumtext NULL,
  respons mediumtext NULL,
  PRIMARY KEY (id),
  KEY no_sep_metode (no_sep, metode),
  KEY waktu (waktu)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 6. Pengaturan fitur (§8a); satu baris per kunci
CREATE TABLE IF NOT EXISTS idrg_klaim_setting (
  kunci varchar(40) NOT NULL,
  nilai varchar(200) NOT NULL,
  keterangan varchar(200) NULL,
  PRIMARY KEY (kunci)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- Nilai bawaan = perilaku form lama (sama dengan KlaimSetting.BAWAAN). INSERT IGNORE: nilai yang sudah
-- diubah Admin tidak ditimpa bila migrasi dijalankan ulang.
INSERT IGNORE INTO idrg_klaim_setting (kunci, nilai, keterangan) VALUES
 ('versi_eklaim',           'otomatis', 'otomatis = dari respons server, atau isi mis. 5.10.7'),
 ('form_baru_aktif',        '0',        '0 = menu IDRG membuka form lama; 1 = form baru; 2 = tanya setiap kali'),
 ('fitur_persalinan',       '0',        'kirim persalinan.delivery + SHK'),
 ('fitur_alteplase',        '0',        'kirim alteplase_ind'),
 ('fitur_bayi_73',          '0',        'kirim nomor_kartu_t=klaim_ibu & bayi_lahir_status_cd untuk payor 73'),
 ('fitur_identitas_khusus', '0',        'kirim nomor_kartu_t untuk payor 71-75'),
 ('fitur_eksekutif',        '1',        'kelas 1 untuk rajal eksekutif'),
 ('fitur_sitb_per_sep',     '1',        'simpan/baca validasi SITB per SEP'),
 ('fitur_kris',             'otomatis', 'tampilkan KRIS/total tarif bila dikirim server'),
 ('wajib_encounter',        '0',        '1 = final klaim ditolak bila Encounter SatuSehat belum ada'),
 ('log_respons',            '1',        'simpan request/response ke idrg_klaim_arsip'),
 ('sinkron_diagnosa_simrs', '1',        'final INACBG menimpa diagnosa_pasien/prosedur_pasien & resume ranap (perilaku form lama)');

-- Cek hasil (harus 6 tabel, 12 kunci):
--   select table_name from information_schema.tables where table_schema=database()
--    and table_name in ('idrg_klaim_tambahan','idrg_klaim_persalinan','inacbg_validasi_sitb','idrg_klaim_log','idrg_klaim_arsip','idrg_klaim_setting');
--   select count(*) from idrg_klaim_setting;
--
-- Rollback (HANYA tabel baru; data klaim lama tidak tersentuh). Jalankan hanya bila form baru dibatalkan:
--   DROP TABLE IF EXISTS idrg_klaim_arsip, idrg_klaim_log, idrg_klaim_setting,
--                        idrg_klaim_persalinan, idrg_klaim_tambahan, inacbg_validasi_sitb;
