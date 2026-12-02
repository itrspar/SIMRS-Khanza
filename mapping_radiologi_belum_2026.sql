-- =====================================================================
-- Mapping SATUSEHAT untuk tindakan radiologi 2026 yang BELUM dimapping
-- Sumber daftar : dashboard Evaluasi Mapping Radiologi (DB produksi, read-only, 26 Nov 2026)
--                 periksa_radiologi + permintaan_radiologi tgl >= 2026-01-01
--                 yang tidak punya baris di satu_sehat_mapping_radiologi (18 tindakan)
-- Sumber kode   : cache/loinc.iyem (daftar LOINC yang diterima SATUSEHAT) - Code & Display persis.
--                 kd_jenis_prw RS = Long Common Name LOINC, jadi cocok 1:1.
-- Sampel        : 119376003 Tissue specimen (sama dengan baris mapping radiologi lain).
-- Aman diulang  : INSERT IGNORE (baris yang sudah ada tidak ditimpa). Tanpa ubah skema.
-- =====================================================================

INSERT IGNORE INTO satu_sehat_mapping_radiologi
  (kd_jenis_prw, code, system, display, sampel_code, sampel_system, sampel_display)
VALUES
  ('XR Skull Views',                          '28564-3', 'http://loinc.org', 'XR Skull Views',            '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Skull 2 Views',                        '37867-9', 'http://loinc.org', 'XR Skull 2V',               '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Skull AP and Lateral',                 '24919-3', 'http://loinc.org', 'XR Skull AP+Lat',           '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Skull Waters',                         '24921-9', 'http://loinc.org', 'XR Skull Waters',           '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Skull base Views',                     '48697-7', 'http://loinc.org', 'XR Skull.base Views',       '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Calcaneus - right Lateral',            '98303-1', 'http://loinc.org', 'XR Heel-R Lat',             '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Calcaneus - left Lateral',             '98311-4', 'http://loinc.org', 'XR Heel-L Lat',             '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Hand - bilateral 2 Views',             '26388-9', 'http://loinc.org', 'XR Hand-Bl 2V',             '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Hand 2 Views',                         '24721-3', 'http://loinc.org', 'XR Hand 2V',                '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Toe GE 2 Views',                       '79373-7', 'http://loinc.org', 'XR Toe GE 2V',              '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Wrist - bilateral Views',              '26169-3', 'http://loinc.org', 'XR Wrist-Bl Views',         '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Lumbar spine Greater than 4 views and (Greater than 1 view W R-bending and W L-bending)',
                                              '83038-0', 'http://loinc.org', 'XR L-spine GE 5V+GE 1V W R-bend+L-bend', '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Neck AP',                              '42439-0', 'http://loinc.org', 'XR Neck AP',                '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Neck Lateral',                         '24843-5', 'http://loinc.org', 'XR Neck Lat',               '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Shoulder - bilateral 2 Views',         '36667-4', 'http://loinc.org', 'XR Shoulder-Bl 2V',         '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Shoulder - right AP and Axillary and Y','38783-7','http://loinc.org', 'XR Should-R AP+Ax+Y',       '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Shoulder Single view',                 '30748-8', 'http://loinc.org', 'XR Should 1V',              '119376003', 'http://snomed.info/sct', 'Tissue specimen'),
  ('XR Abdomen AP left lateral-decubitus',    '24561-3', 'http://loinc.org', 'XR Abd AP L-lat decub',     '119376003', 'http://snomed.info/sct', 'Tissue specimen');

-- VERIFIKASI: harus 0 baris (semua tindakan radiologi 2026 sudah punya mapping)
SELECT j.kd_jenis_prw, j.nm_perawatan
FROM jns_perawatan_radiologi j
LEFT JOIN satu_sehat_mapping_radiologi m ON m.kd_jenis_prw = j.kd_jenis_prw
WHERE (m.code IS NULL OR TRIM(m.code) = '')
  AND (j.kd_jenis_prw IN (SELECT kd_jenis_prw FROM periksa_radiologi WHERE tgl_periksa >= '2026-01-01')
    OR j.kd_jenis_prw IN (SELECT pp.kd_jenis_prw FROM permintaan_pemeriksaan_radiologi pp
                          JOIN permintaan_radiologi pr ON pr.noorder = pp.noorder
                          WHERE pr.tgl_permintaan >= '2026-01-01'));
