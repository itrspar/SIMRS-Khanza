-- ============================================================
-- SQL Migration: Asesmen Keperawatan Perioperatif Revisi
-- Sesuai Formulir RM.24b (Revisi) - PT Kalimantan Medika Nusantara
-- CATATAN: Kolom baru ditambah di AKHIR tabel agar urutan INSERT
--          positional (values ?,?,...) tetap konsisten.
-- ============================================================

-- PERUBAHAN LABEL (kolom DB lama digunakan untuk field baru):
-- bronouderm    -> Chlorhxidine (desinfeksi)
-- pronasi       -> Kidney Posisi
-- trendelenburg -> HIDDEN (tetap di DB, tidak tampil di form baru)
-- perhidrol     -> H2O2 (irigasi luka)
-- aqua_steril   -> HIDDEN (tetap di DB, tidak tampil di form baru)

-- KOLOM BARU yang perlu ditambahkan (di akhir tabel):
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS tipe_pembedahan VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jenis_pembedahan VARCHAR(100) DEFAULT '',
    ADD COLUMN IF NOT EXISTS proses_anestesi VARCHAR(30) DEFAULT '',
    ADD COLUMN IF NOT EXISTS adduksi_tangan VARCHAR(5) DEFAULT 'tidak',
    ADD COLUMN IF NOT EXISTS abduksi_tangan VARCHAR(5) DEFAULT 'tidak',
    ADD COLUMN IF NOT EXISTS lain_posisi_tangan VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS antibiotik_irigasi VARCHAR(5) DEFAULT 'tidak',
    ADD COLUMN IF NOT EXISTS iodine_irigasi VARCHAR(5) DEFAULT 'tidak',
    ADD COLUMN IF NOT EXISTS lokasi_netral_elektroda VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS efek_elektroda VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS torniquet_lokasi VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS torniquet_tekanan VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS pasca_torniquet VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS inplant VARCHAR(5) DEFAULT 'tidak',
    ADD COLUMN IF NOT EXISTS ket_inplant VARCHAR(500) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jml_inplant VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS tampon VARCHAR(5) DEFAULT 'tidak',
    ADD COLUMN IF NOT EXISTS ket_tampon VARCHAR(500) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jml_tampon VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS specimen VARCHAR(5) DEFAULT 'tidak',
    ADD COLUMN IF NOT EXISTS jns_specimen VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS lok_specimen VARCHAR(500) DEFAULT '',
    ADD COLUMN IF NOT EXISTS vital_lokal VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS vital_regional VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS vital_induksi VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nadi_pasca VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS td_pasca VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS masalah_keperawatan_ok TEXT,
    ADD COLUMN IF NOT EXISTS tindakan_keperawatan_ok TEXT;

-- ============================================================
-- SECTION A: Asesmen Pra Bedah di Ruang Rawat Inap
-- tabMode indeks 124-170 (47 kolom)
-- Diisi oleh perawat/bidan ruangan
-- ============================================================
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS tgl_asesmen_a DATE,
    ADD COLUMN IF NOT EXISTS jam_asesmen_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS diagnosis_pra_op_a VARCHAR(500) DEFAULT '',
    ADD COLUMN IF NOT EXISTS rencana_tgl_op VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS rencana_tindakan_a VARCHAR(500) DEFAULT '',
    ADD COLUMN IF NOT EXISTS status_tindakan_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS alergi_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ket_alergi_a VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS bb_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS riwayat_op_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS thn_riwayat_op VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jns_tindakan_op VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS rs_op VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS riwayat_penyakit_a VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS lain_penyakit_a VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS pengobatan_a VARCHAR(300) DEFAULT '',
    ADD COLUMN IF NOT EXISTS dosis_a VARCHAR(100) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jam_obat_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS persiapan_darah_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jml_darah_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS hb_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ureum_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS kalium_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS gula_darah_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS leucosit_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS kreatinin_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS natrium_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS radiologi_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS usg_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ct_scan_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ic_pembedahan_a VARCHAR(30) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ic_anestesi_a VARCHAR(30) DEFAULT '',
    ADD COLUMN IF NOT EXISTS penandaan_area_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ket_penandaan_a VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS pencukuran_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS pencucian_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ngt_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS kateter_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jml_urine_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ivfd_a VARCHAR(100) DEFAULT '',
    ADD COLUMN IF NOT EXISTS puasa_a VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jam_puasa_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS masalah_kep_a TEXT,
    ADD COLUMN IF NOT EXISTS tindakan_kep_a TEXT,
    ADD COLUMN IF NOT EXISTS tindak_lanjut_a TEXT,
    ADD COLUMN IF NOT EXISTS nip_perawat_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nm_perawat_a VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS waktu_simpan_a DATETIME;

-- ============================================================
-- SECTION B: Asesmen Pra Bedah di Kamar Bedah
-- tabMode indeks 171-198 (28 kolom)
-- Diisi oleh perawat OK pra bedah
-- ============================================================
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS tgl_asesmen_b DATE,
    ADD COLUMN IF NOT EXISTS jam_asesmen_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS verifikasi_id_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS alergi_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ket_alergi_b VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS td_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nadi_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS suhu_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS rr_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS status_emosional_b VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS persiapan_darah_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jml_darah_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS pencukuran_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS pencucian_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS penandaan_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ket_penandaan_b VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ngt_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS kateter_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jml_urine_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ivfd_b VARCHAR(100) DEFAULT '',
    ADD COLUMN IF NOT EXISTS puasa_b VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jam_puasa_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS alat_bantu_b TEXT,
    ADD COLUMN IF NOT EXISTS tindakan_kep_b TEXT,
    ADD COLUMN IF NOT EXISTS tindak_lanjut_b TEXT,
    ADD COLUMN IF NOT EXISTS nip_perawat_b VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nm_perawat_b VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS waktu_simpan_b DATETIME;

-- ============================================================
-- SECTION D: Asesmen Keperawatan Pasca Pembedahan
-- tabMode indeks 199-213 (15 kolom)
-- Diisi oleh perawat pemulihan
-- ============================================================
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS tgl_asesmen_d DATE,
    ADD COLUMN IF NOT EXISTS jam_asesmen_d VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS verifikasi_id_d VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS masuk_jam_d VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS kembali_ke_d VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ket_kembali_d VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS metode_anestesi_d VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS masalah_kep_d TEXT,
    ADD COLUMN IF NOT EXISTS tindakan_kep_d TEXT,
    ADD COLUMN IF NOT EXISTS tindak_lanjut_d TEXT,
    ADD COLUMN IF NOT EXISTS nip_perawat_d VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nm_perawat_d VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nip_penerima_d VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nm_penerima_d VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS waktu_simpan_d DATETIME;

-- ============================================================
-- SECTION E: Serah Terima dengan Ruangan
-- tabMode indeks 214-231 (18 kolom)
-- Diisi oleh perawat OK saat serah terima
-- ============================================================
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS tgl_asesmen_e DATE,
    ADD COLUMN IF NOT EXISTS jam_asesmen_e VARCHAR(10) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jam_panggil_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nm_prwt_ruangan_e VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS datang_jam_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jaringan_pa_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ket_jaringan_pa_e VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS diterima_oleh_e VARCHAR(100) DEFAULT '',
    ADD COLUMN IF NOT EXISTS jml_jaringan_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS dokumentasi_e TEXT,
    ADD COLUMN IF NOT EXISTS barang_e TEXT,
    ADD COLUMN IF NOT EXISTS obat_alkes_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ket_obat_e VARCHAR(500) DEFAULT '',
    ADD COLUMN IF NOT EXISTS keadaan_umum_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS kesadaran_e VARCHAR(50) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nip_perawat_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nm_perawat_e VARCHAR(200) DEFAULT '',
    ADD COLUMN IF NOT EXISTS waktu_simpan_e DATETIME;

-- ============================================================
-- TAMBAHAN: Tanda Vital & Status Emosional Seksi A
-- (tabMode indeks 233-237)
-- ============================================================
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS td_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nadi_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS suhu_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS rr_a VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS status_emosional_a VARCHAR(50) DEFAULT '';

-- ============================================================
-- TAMBAHAN: Persetujuan Tindakan / Informed Consent Seksi B
-- (tabMode indeks 238-239)
-- ============================================================
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS ic_pembedahan_b VARCHAR(30) DEFAULT '',
    ADD COLUMN IF NOT EXISTS ic_anestesi_b VARCHAR(30) DEFAULT '';

-- ============================================================
-- TAMBAHAN: Realign Seksi D/E sesuai form asli RM.24b
-- Form asli: Seksi D (Pasca Pembedahan) cuma Verifikasi Identitas +
-- Pemulihan (Masuk Jam/Kembali Ke/Metode Anestesi). Masalah/Tindakan
-- Keperawatan, Tindak Lanjut, dan tanda tangan kedua (penerima) di
-- form asli ternyata masuk Seksi E (Serah Terima), bukan Seksi D.
--
-- Kolom lama TIDAK dihapus (hindari breaking-change/kehilangan data):
--   masalah_kep_d, tindakan_kep_d, tindak_lanjut_d, nip_penerima_d,
--   nm_penerima_d -> tidak dipakai lagi oleh Tab D, digantikan kolom
--   baru di bawah ini untuk Tab E.
-- (tabMode indeks 240-247)
-- ============================================================
ALTER TABLE asesmen_keperawatan_perioperatif
    ADD COLUMN IF NOT EXISTS td_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nadi_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS rr_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS masalah_kep_e TEXT,
    ADD COLUMN IF NOT EXISTS tindakan_kep_e TEXT,
    ADD COLUMN IF NOT EXISTS tindak_lanjut_e TEXT,
    ADD COLUMN IF NOT EXISTS nip_penerima_e VARCHAR(20) DEFAULT '',
    ADD COLUMN IF NOT EXISTS nm_penerima_e VARCHAR(200) DEFAULT '';

-- Verifikasi perubahan
-- SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH
-- FROM INFORMATION_SCHEMA.COLUMNS
-- WHERE TABLE_NAME = 'asesmen_keperawatan_perioperatif'
-- ORDER BY ORDINAL_POSITION;
