-- =====================================================================
-- Mapping SATUSEHAT Laboratorium (PK) - tindakan 2026 yang BELUM dimapping
-- Sumber daftar : DB produksi (read-only, 26 Nov 2026): permintaan_detail_permintaan_lab 2026 (tgl_sampel terisi)
--                 yang id_template-nya tidak ada di satu_sehat_mapping_lab -> 20 template, 1.423 item.
-- Sumber kode   : cache/loinc.iyem (LOINC yang diterima SATUSEHAT) - semua kode di bawah ADA di iyem.
--                 Eritrosit/Basofil/TSH: disalin persis dari template saudara yang sudah dimapping & sudah terkirim.
-- Spesimen      : cache/snomed.iyem (119297000 Blood, 119339001 Stool, 119364003 Serum, 122592007 Serum/plasma).
-- Dilewati      : 3701 URIN LENGKAP (nama pemeriksaan kosong = baris judul, bukan hasil).
-- Aman diulang  : BAGIAN A INSERT IGNORE (tidak menimpa). Tanpa ubah skema.
-- =====================================================================

-- ---------------- BAGIAN A: 19 template baru ----------------
INSERT IGNORE INTO satu_sehat_mapping_lab
  (id_template, code, system, display, sampel_code, sampel_system, sampel_display)
VALUES
  -- Hematologi (salin dari saudara: 789-8 / 706-2 sudah dipakai 10-11 template lain)
  (3603, '789-8',   'http://loinc.org', 'Erythrocytes [#/volume] in Blood by Automated count',  '119297000', 'http://snomed.info/sct', 'Blood specimen'),
  (3609, '706-2',   'http://loinc.org', 'Basophils/100 leukocytes in Blood by Automated count', '119297000', 'http://snomed.info/sct', 'Blood specimen'),
  (3640, '706-2',   'http://loinc.org', 'Basophils/100 leukocytes in Blood by Automated count', '119297000', 'http://snomed.info/sct', 'Blood specimen'),
  -- Malaria mikroskopis (hasil positif/negatif)
  (3486, '51587-4', 'http://loinc.org', 'Plasmodium Bld Ql Smear',  '119297000', 'http://snomed.info/sct', 'Blood specimen'),
  (3617, '51587-4', 'http://loinc.org', 'Plasmodium Bld Ql Smear',  '119297000', 'http://snomed.info/sct', 'Blood specimen'),
  -- Feses rutin (LAB.FR.01)
  (3310, '9397-1',  'http://loinc.org', 'Color Stl',                '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3311, '11029-6', 'http://loinc.org', 'Consistency Stl',          '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3312, '42524-9', 'http://loinc.org', 'Mucous Threads Stl Ql Micro', '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3313, '2335-8',  'http://loinc.org', 'Hemoccult Stl Ql',         '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3314, '10704-5', 'http://loinc.org', 'O+P Stl Micro',            '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3315, '87998-1', 'http://loinc.org', 'Amoeba Stl Wet Prep',      '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3316, '33668-5', 'http://loinc.org', 'RBC Stl Ql',               '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3317, '51770-6', 'http://loinc.org', 'WBC #/area Stl HPF',       '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3318, '55221-6', 'http://loinc.org', 'Carbohydrates Stl Ql',     '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3319, '2270-7',  'http://loinc.org', 'Fat Stl Ql',               '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  (3320, '2605-4',  'http://loinc.org', 'Meat Fibers Stl Ql Micro', '119339001', 'http://snomed.info/sct', 'Stool specimen'),
  -- Imunoserologi
  (3332, '10900-9', 'http://loinc.org', 'HBV surface Ab Ser Ql IA', '119364003', 'http://snomed.info/sct', 'Serum specimen'),
  -- Tiroid (TSH salin saudara; T4 template ini satuan nmol/L -> kode Moles/volume, bukan 3026-2 Mass/volume)
  (3765, '3016-3',  'http://loinc.org', 'Thyrotropin [Units/volume] in Serum or Plasma', '122592007', 'http://snomed.info/sct', 'Acellular blood (serum or plasma) specimen'),
  (3766, '14921-1', 'http://loinc.org', 'T4 SerPl-sCnc',            '122592007', 'http://snomed.info/sct', 'Acellular blood (serum or plasma) specimen');

-- ---------------- BAGIAN B: spesimen salah konsep (11 baris) ----------------
-- 442166002 di snomed.iyem = "Before midday serum specimen" (serum pagi), tapi diberi label "Serum specimen".
-- Dipakai Albumin (10 kelompok umur) + TUBEX. Ganti ke 119364003 Serum specimen.
-- Data yang SUDAH terkirim tetap membawa kode lama (perlu Update bila ingin dikoreksi di SATUSEHAT).
UPDATE satu_sehat_mapping_lab
   SET sampel_code = '119364003', sampel_display = 'Serum specimen'
 WHERE sampel_code = '442166002';

-- ---------------- VERIFIKASI ----------------
-- 1) Harus tinggal 1 baris (3701 URIN LENGKAP, baris judul):
SELECT DISTINCT d.id_template, t.Pemeriksaan
FROM permintaan_detail_permintaan_lab d
JOIN permintaan_lab pl ON pl.noorder = d.noorder
JOIN template_laboratorium t ON t.id_template = d.id_template
LEFT JOIN satu_sehat_mapping_lab m ON m.id_template = d.id_template
WHERE pl.tgl_permintaan >= '2026-01-01' AND pl.tgl_sampel != '0000-00-00' AND m.id_template IS NULL;
-- 2) Harus 0:
SELECT COUNT(*) FROM satu_sehat_mapping_lab WHERE sampel_code = '442166002';
