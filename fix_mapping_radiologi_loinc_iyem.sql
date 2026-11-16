/*
 ============================================================================
 PERBAIKAN satu_sehat_mapping_radiologi  -  divalidasi ke REFERENSI RESMI
 ============================================================================
 Sumber kebenaran : cache/loinc.iyem  (daftar LOINC resmi SATUSEHAT, 100.592
   entri, dibundel update Khanza; dibrowse lewat menu SatuSehatReferensiLOINC).
 Kode yang TIDAK ada di file ini pasti ditolak:
   400 "Code not found ... KPTLCodes,LOINCLab (RuleNumber: 10060)"

 Hasil cek 104 baris mapping RS terhadap cache/loinc.iyem (2026-09-01):
   80 kode  : ADA di referensi  -> diterima SATUSEHAT
   24 kode  : TIDAK ADA         -> WAJIB diganti (blok di bawah)

 Catatan: sebagian dari 80 "diterima" itu kodenya benar tapi SALAH organ
 (mis. XR Skull AP -> 37540-2 = kode Knee). Itu lolos validasi tapi datanya
 keliru -- lihat BAGIAN B di fix_mapping_radiologi_loinc.sql (opsional,
 mutu data, tidak memblokir kirim).

 Cara pakai:
   1. Jalankan BACKUP.
   2. Jalankan BAGIAN A (24 UPDATE).
   3. Kirim ulang massal per jenis lewat menu Kirim Service Request Radiologi;
      pantau console -> "Result JSON" harus berisi "id".
   Kolom SNOMED sampel_* TIDAK diubah di sini (lihat catatan Specimen terpisah).
 ============================================================================
*/

DROP TABLE IF EXISTS _bak_mapping_radiologi_20260901b;
CREATE TABLE _bak_mapping_radiologi_20260901b AS SELECT * FROM satu_sehat_mapping_radiologi;

-- ============================================================================
-- BAGIAN A (v2) - kode LOINC yang TIDAK ADA di cache/loinc.iyem (referensi
-- resmi SATUSEHAT) -> pasti 400 (rule 10060). Kode & display pengganti
-- diambil PERSIS dari cache/loinc.iyem. Divalidasi 2026-09-01.
-- ============================================================================

UPDATE satu_sehat_mapping_radiologi SET code='36641-9', system='http://loinc.org', display='XR Abd 2V'
 WHERE kd_jenis_prw='XR Abdomen 2 Views';   -- lama 30704-7
UPDATE satu_sehat_mapping_radiologi SET code='26098-4', system='http://loinc.org', display='XR Ankle-L Views'
 WHERE kd_jenis_prw='XR Ankle - left 2 Views';   -- lama 38852-4
UPDATE satu_sehat_mapping_radiologi SET code='37481-9', system='http://loinc.org', display='XR C+T-spine Views'
 WHERE kd_jenis_prw='XR Cervical and thoracic spine Views';   -- lama 30703-9
UPDATE satu_sehat_mapping_radiologi SET code='36669-0', system='http://loinc.org', display='XR C-spine 2V'
 WHERE kd_jenis_prw='XR Cervical spine 2 Views';   -- lama 30701-3
UPDATE satu_sehat_mapping_radiologi SET code='36643-5', system='http://loinc.org', display='XR Chest 2V'
 WHERE kd_jenis_prw='XR Chest 2 Views';   -- lama 30746-8
UPDATE satu_sehat_mapping_radiologi SET code='83019-0', system='http://loinc.org', display='XR Chest+Abd+Pelvis Babygram'
 WHERE kd_jenis_prw='XR Chest and Abdomen and Pelvis View babygram';   -- lama 69155-8
UPDATE satu_sehat_mapping_radiologi SET code='36320-0', system='http://loinc.org', display='XR Chest 4V'
 WHERE kd_jenis_prw='XR Chest AP and Lateral and Right oblique and Left oblique';   -- lama 37622-5
UPDATE satu_sehat_mapping_radiologi SET code='24647-0', system='http://loinc.org', display='XR Chest PA+Lat Upr'
 WHERE kd_jenis_prw='XR Chest PA and Lateral';   -- lama 30746-8
UPDATE satu_sehat_mapping_radiologi SET code='26110-7', system='http://loinc.org', display='XR Elbow-L Views'
 WHERE kd_jenis_prw='XR Elbow - left AP and Lateral';   -- lama 30766-7
UPDATE satu_sehat_mapping_radiologi SET code='26111-5', system='http://loinc.org', display='XR Elbow-R Views'
 WHERE kd_jenis_prw='XR Elbow - right AP and Lateral';   -- lama 30765-9
UPDATE satu_sehat_mapping_radiologi SET code='24700-7', system='http://loinc.org', display='XR Femur+Tib Views for leg length'
 WHERE kd_jenis_prw='XR Femur and Tibia Views for leg length';   -- lama 69045-1
UPDATE satu_sehat_mapping_radiologi SET code='26128-9', system='http://loinc.org', display='XR Foot-L Views'
 WHERE kd_jenis_prw='XR Foot - left AP and Lateral';   -- lama 39469-1
UPDATE satu_sehat_mapping_radiologi SET code='26129-7', system='http://loinc.org', display='XR Foot-R Views'
 WHERE kd_jenis_prw='XR Foot - right AP and Lateral';   -- lama 39468-3
UPDATE satu_sehat_mapping_radiologi SET code='30784-3', system='http://loinc.org', display='XR Foot 2V'
 WHERE kd_jenis_prw='XR Foot AP and Oblique';   -- lama 39469-1
UPDATE satu_sehat_mapping_radiologi SET code='48469-1', system='http://loinc.org', display='XR L-spine 2V or 3V'
 WHERE kd_jenis_prw='XR Lumbar spine 2 or 3 Views';   -- lama 30752-6
UPDATE satu_sehat_mapping_radiologi SET code='36670-8', system='http://loinc.org', display='XR L-spine 2V'
 WHERE kd_jenis_prw='XR Lumbar spine 2 Views';   -- lama 30752-6
UPDATE satu_sehat_mapping_radiologi SET code='24970-6', system='http://loinc.org', display='XR L-spine AP+Lat'
 WHERE kd_jenis_prw='XR Lumbar spine AP and Lateral';   -- lama 30752-6
UPDATE satu_sehat_mapping_radiologi SET code='30775-1', system='http://loinc.org', display='XR L-spine 3V'
 WHERE kd_jenis_prw='XR Lumbar spine AP and Lateral and oblique';   -- lama 36588-1
UPDATE satu_sehat_mapping_radiologi SET code='39340-5', system='http://loinc.org', display='XR L-spine Views Lat W stand+W flx+W ext'
 WHERE kd_jenis_prw='XR Lumbar spine Views W flexion and W extension';   -- lama 36592-3
UPDATE satu_sehat_mapping_radiologi SET code='24829-4', system='http://loinc.org', display='XR Mandible Views'
 WHERE kd_jenis_prw='XR Mandible Views';   -- lama 37632-4
UPDATE satu_sehat_mapping_radiologi SET code='37616-0', system='http://loinc.org', display='XR Pelvis 1V'
 WHERE kd_jenis_prw='XR Pelvis Single view';   -- lama 36647-4
UPDATE satu_sehat_mapping_radiologi SET code='24908-6', system='http://loinc.org', display='XR Should 3V'
 WHERE kd_jenis_prw='XR Shoulder - left AP and Axillary and Y';   -- lama 38067-2
UPDATE satu_sehat_mapping_radiologi SET code='79371-1', system='http://loinc.org', display='XR L-spine+Sacrum GE 2V'
 WHERE kd_jenis_prw='XR Spine Lumbar and Sacrum GE 2 Views';   -- lama 37634-0
UPDATE satu_sehat_mapping_radiologi SET code='38123-6', system='http://loinc.org', display='XR T+L-Spine AP+Lat'
 WHERE kd_jenis_prw='XR thorakolumbal AP, lateral, oblique kanan dan kiri';   -- lama 36626-9

-- ROLLBACK bila perlu:
-- UPDATE satu_sehat_mapping_radiologi m JOIN _bak_mapping_radiologi_20260901b b
--   ON b.kd_jenis_prw=m.kd_jenis_prw
--   SET m.code=b.code, m.system=b.system, m.display=b.display;
