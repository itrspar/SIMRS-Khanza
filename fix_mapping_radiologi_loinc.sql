/*
 ============================================================================
 PERBAIKAN satu_sehat_mapping_radiologi  -  RS Parindu
 ============================================================================
 Tanggal audit : 2026-09-01
 Sumber kode   : NLM Clinical Table Search Service (LOINC aktif terkini)
                 https://clinicaltables.nlm.nih.gov/api/loinc_items/v3/search

 LATAR BELAKANG
 --------------
 Pengiriman ServiceRequest Radiologi ke SATUSEHAT gagal 400 dengan pesan:
   "Code not found: '<kode>' in system http://loinc.org for element
    KPTLCodes,LOINCLab (RuleNumber: 10060)"
 SATUSEHAT mem-bind ServiceRequest.code ke ValueSet LOINC edisi mereka.
 Kode LOINC yang sudah di-retire / tidak ada di edisi tsb -> ditolak.

 Hasil audit seluruh tabel (106 baris):
   - +-20 kode  : DEPRECATED / tidak ada di LOINC  -> hard 400 (BLOKIR kirim)
   - +-45 kode  : LOINC valid TAPI SALAH organ/modalitas (mis. kode mammografi
                  dipakai untuk klavikula, kode CT untuk foto polos, kode lab
                  untuk USG). Ini LOLOS ke SATUSEHAT -> data klinis salah
                  masuk ke rekam medis nasional pasien.
   - sisanya    : sudah benar.

 Pola penyebab: kode LOINC tampak di-assign dengan mencocokkan daftar kode
 urut-nomor terhadap daftar nama pemeriksaan urut-abjad, sehingga sebagian
 besar pemeriksaan ber-sisi (left/right/bilateral) mendapat kode yang keliru.

 CARA PAKAI
 ----------
 1. Jalankan blok BACKUP.
 2. Jalankan BAGIAN A (deprecated) -> ini yang membuka blokir pengiriman.
 3. Jalankan BAGIAN B (kode salah organ) -> perbaikan mutu data.
 4. Baris bertanda  -- VERIFIKASI : cek manual di tool "Cari LOINC" sebelum
    dipakai untuk pasien (kode pengganti terbaik yang tersedia, tapi belum
    dites kirim).
 5. Kolom sampel_code / SNOMED bodySite TIDAK diubah di sini (tidak memblokir
    pengiriman). Audit terpisah menyusul.
 6. Setelah UPDATE: kirim ulang lewat menu "Kirim Service Request Radiologi"
    per jenis, pantau console -> "Result JSON" harus berisi "id".
 ============================================================================
*/

-- ========================= BACKUP =========================================
DROP TABLE IF EXISTS _bak_mapping_radiologi_20260901;
CREATE TABLE _bak_mapping_radiologi_20260901 AS
SELECT * FROM satu_sehat_mapping_radiologi;


-- =========================================================================
-- BAGIAN A  -  KODE DEPRECATED (penyebab langsung 400, prioritas utama)
-- =========================================================================

UPDATE satu_sehat_mapping_radiologi SET code='36641-9', system='http://loinc.org', display='XR Abdomen 2 Views'
 WHERE kd_jenis_prw='XR Abdomen 2 Views';                       -- 30704-7 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='37481-9', system='http://loinc.org', display='XR Cervical and thoracic spine Views'
 WHERE kd_jenis_prw='XR Cervical and thoracic spine Views';     -- 30703-9 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='36669-0', system='http://loinc.org', display='XR Cervical spine 2 Views'
 WHERE kd_jenis_prw='XR Cervical spine 2 Views';                -- 30701-3 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='36643-5', system='http://loinc.org', display='XR Chest 2 Views'
 WHERE kd_jenis_prw='XR Chest 2 Views';                         -- 30746-8 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='24647-0', system='http://loinc.org', display='XR Chest PA and Lateral upright'
 WHERE kd_jenis_prw='XR Chest PA and Lateral';                  -- 30746-8 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='36320-0', system='http://loinc.org', display='XR Chest 4 Views'
 WHERE kd_jenis_prw='XR Chest AP and Lateral and Right oblique and Left oblique'; -- 37622-5 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='83019-0', system='http://loinc.org', display='XR Chest and Abdomen and Pelvis View babygram'
 WHERE kd_jenis_prw='XR Chest and Abdomen and Pelvis View babygram'; -- 69155-8 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='26110-7', system='http://loinc.org', display='XR Elbow - left Views'
 WHERE kd_jenis_prw='XR Elbow - left AP and Lateral';           -- 30766-7 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='26111-5', system='http://loinc.org', display='XR Elbow - right Views'
 WHERE kd_jenis_prw='XR Elbow - right AP and Lateral';          -- 30765-9 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='24700-7', system='http://loinc.org', display='XR Femur and Tibia Views for leg length'
 WHERE kd_jenis_prw='XR Femur and Tibia Views for leg length';  -- 69045-1 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='26128-9', system='http://loinc.org', display='XR Foot - left Views'
 WHERE kd_jenis_prw='XR Foot - left AP and Lateral';            -- 39469-1 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='30784-3', system='http://loinc.org', display='XR Foot 2 Views'
 WHERE kd_jenis_prw='XR Foot AP and Oblique';                   -- 39469-1 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='26129-7', system='http://loinc.org', display='XR Foot - right Views'
 WHERE kd_jenis_prw='XR Foot - right AP and Lateral';           -- 39468-3 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='36635-1', system='http://loinc.org', display='XR Knee - bilateral Views'
 WHERE kd_jenis_prw='XR Knee - bilateral AP W standing';        -- 38837-5 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='48469-1', system='http://loinc.org', display='XR Lumbar spine 2 or 3 Views'
 WHERE kd_jenis_prw='XR Lumbar spine 2 or 3 Views';             -- 30752-6 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='36670-8', system='http://loinc.org', display='XR Lumbar spine 2 Views'
 WHERE kd_jenis_prw='XR Lumbar spine 2 Views';                  -- 30752-6 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='24970-6', system='http://loinc.org', display='XR Lumbar spine AP and Lateral'
 WHERE kd_jenis_prw='XR Lumbar spine AP and Lateral';           -- 30752-6 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='30775-1', system='http://loinc.org', display='XR Lumbar spine 3 Views'
 WHERE kd_jenis_prw='XR Lumbar spine AP and Lateral and oblique'; -- 36588-1 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='30775-1', system='http://loinc.org', display='XR Lumbar spine 3 Views'
 WHERE kd_jenis_prw='XR Lumbar spine Views W flexion and W extension'; -- 36592-3 (retired) -- VERIFIKASI

UPDATE satu_sehat_mapping_radiologi SET code='24829-4', system='http://loinc.org', display='XR Mandible Views'
 WHERE kd_jenis_prw='XR Mandible Views';                        -- 37632-4 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='37616-0', system='http://loinc.org', display='XR Pelvis Single view'
 WHERE kd_jenis_prw='XR Pelvis Single view';                    -- 36647-4 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='24908-6', system='http://loinc.org', display='XR Shoulder 3 Views'
 WHERE kd_jenis_prw='XR Shoulder - left AP and Axillary and Y'; -- 38067-2 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='79371-1', system='http://loinc.org', display='XR Spine Lumbar and Sacrum GE 2 Views'
 WHERE kd_jenis_prw='XR Spine Lumbar and Sacrum GE 2 Views';    -- 37634-0 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='38123-6', system='http://loinc.org', display='XR Thoracic and lumbar spine AP and Lateral'
 WHERE kd_jenis_prw='XR thorakolumbal AP, lateral, oblique kanan dan kiri'; -- 36626-9 (retired)

UPDATE satu_sehat_mapping_radiologi SET code='26098-4', system='http://loinc.org', display='XR Ankle - left Views'
 WHERE kd_jenis_prw='XR Ankle - left 2 Views';                  -- 38852-4 (retired)


-- =========================================================================
-- BAGIAN B  -  KODE LOINC VALID TAPI SALAH ORGAN / MODALITAS
--              (lolos ke SATUSEHAT tapi datanya keliru -> WAJIB dibetulkan)
-- =========================================================================

-- ---- USG (kode lama = kode LAB / dokumen, sama sekali bukan pencitraan) ---
UPDATE satu_sehat_mapping_radiologi SET code='11525-3', system='http://loinc.org', display='US for pregnancy'
 WHERE kd_jenis_prw='USG Kandungan';        -- lama 55115-0 = "Requested imaging studies information Document" -- VERIFIKASI

UPDATE satu_sehat_mapping_radiologi SET code='24869-0', system='http://loinc.org', display='US Pelvis'
 WHERE kd_jenis_prw='USG Gyne';             -- lama 55179-6 = "Sodium urate crystals [Presence] ... Light microscopy" -- VERIFIKASI

-- ---- Chest ----
UPDATE satu_sehat_mapping_radiologi SET code='24637-1', system='http://loinc.org', display='XR Chest AP left lateral-decubitus'
 WHERE kd_jenis_prw='XR Chest AP left lateral-decubitus';       -- lama 42268-3 = "CT Extremity WO and W contrast IV"

UPDATE satu_sehat_mapping_radiologi SET code='39051-8', system='http://loinc.org', display='XR Chest Lateral'
 WHERE kd_jenis_prw='XR Chest Lateral';                         -- lama 37362-1 = "XR Bones Bone age Views"

-- ---- Clavicle ----
UPDATE satu_sehat_mapping_radiologi SET code='97347-9', system='http://loinc.org', display='XR Clavicle - left AP'
 WHERE kd_jenis_prw='XR Clavicle - left AP';                    -- lama 37553-5 = "MG Breast - left Spot Views compression"

UPDATE satu_sehat_mapping_radiologi SET code='26107-3', system='http://loinc.org', display='XR Clavicle - left Views'
 WHERE kd_jenis_prw='XR Clavicle - left Views';                 -- lama 37553-5 (mammografi)

-- ---- Femur (kode lama semua = kode PELVIS) ----
UPDATE satu_sehat_mapping_radiologi SET code='26118-0', system='http://loinc.org', display='XR Femur - bilateral Views'
 WHERE kd_jenis_prw='XR Femur - bilateral Views';               -- lama 37621-0 = "XR Pelvis AP and Oblique"

UPDATE satu_sehat_mapping_radiologi SET code='36654-2', system='http://loinc.org', display='XR Femur - left 2 Views'
 WHERE kd_jenis_prw='XR Femur - left 2 Views';                  -- lama 37620-2 = "XR Pelvis AP and Lateral"

UPDATE satu_sehat_mapping_radiologi SET code='26120-6', system='http://loinc.org', display='XR Femur - left Views'
 WHERE kd_jenis_prw='XR Femur - left Views';                    -- lama 26122-2 = "XR Femur - RIGHT Views"

UPDATE satu_sehat_mapping_radiologi SET code='37690-5', system='http://loinc.org', display='XR Femur - right 2 Views'
 WHERE kd_jenis_prw='XR Femur - right 2 Views';                 -- lama 37618-6 = "XR Pelvis AP and Inlet"

UPDATE satu_sehat_mapping_radiologi SET code='26122-2', system='http://loinc.org', display='XR Femur - right Views'
 WHERE kd_jenis_prw='XR Femur - right AP and Lateral';          -- lama 37618-6 = "XR Pelvis AP and Inlet"

UPDATE satu_sehat_mapping_radiologi SET code='36652-6', system='http://loinc.org', display='XR Femur 2 Views'
 WHERE kd_jenis_prw='XR Femur 2 Views';                         -- lama 37621-0 = "XR Pelvis AP and Oblique"

-- ---- Foot ----
UPDATE satu_sehat_mapping_radiologi SET code='30784-3', system='http://loinc.org', display='XR Foot 2 Views'
 WHERE kd_jenis_prw='XR Foot 2 Views';                          -- lama 37613-7 = "XR Orbit - bilateral Waters"

-- ---- Hand ----
UPDATE satu_sehat_mapping_radiologi SET code='36630-2', system='http://loinc.org', display='XR Hand - left Views'
 WHERE kd_jenis_prw='XR Hand - left AP and Lateral';            -- lama 37631-9 = "XR Pelvis Outlet"

UPDATE satu_sehat_mapping_radiologi SET code='39079-9', system='http://loinc.org', display='XR Hand PA and Oblique'
 WHERE kd_jenis_prw='XR Hand PA and Oblique';                   -- lama 37625-1 = "XR Pelvis Ferguson"

-- ---- Humerus ----
UPDATE satu_sehat_mapping_radiologi SET code='37062-7', system='http://loinc.org', display='XR Humerus - bilateral Views'
 WHERE kd_jenis_prw='XR Humerus - bilateral Views';             -- lama 37590-7 = "RFA Common carotid artery - right ..."

-- ---- Knee (kode lama = kode WRIST / SACROILIAC JOINT) ----
UPDATE satu_sehat_mapping_radiologi SET code='36635-1', system='http://loinc.org', display='XR Knee - bilateral Views'
 WHERE kd_jenis_prw='XR Knee - bilateral 2 Views';              -- lama 37648-3 = "XR Sacroiliac Joint 3 Views"

UPDATE satu_sehat_mapping_radiologi SET code='36636-9', system='http://loinc.org', display='XR Knee - left Views'
 WHERE kd_jenis_prw='XR Knee - left 2 Views';                   -- lama 37645-9 = "XR Wrist - right Ulnar deviation"

UPDATE satu_sehat_mapping_radiologi SET code='36636-9', system='http://loinc.org', display='XR Knee - left Views'
 WHERE kd_jenis_prw='XR Knee - left Views';                     -- lama 37645-9 (wrist)

UPDATE satu_sehat_mapping_radiologi SET code='36636-9', system='http://loinc.org', display='XR Knee - left Views'
 WHERE kd_jenis_prw='XR Knee - left AP and Lateral W standing'; -- lama 37644-2 = "XR tomography Wrist - right" -- VERIFIKASI

UPDATE satu_sehat_mapping_radiologi SET code='37758-0', system='http://loinc.org', display='XR Knee - right Views'
 WHERE kd_jenis_prw='XR Knee - right 2 Views';                  -- lama 37643-4 = "XR Wrist - right Oblique Views"

UPDATE satu_sehat_mapping_radiologi SET code='24806-2', system='http://loinc.org', display='XR Knee 2 Views'
 WHERE kd_jenis_prw='XR Knee 1 or 2 Views';                     -- lama 37649-1 = "XR Sacroiliac Joint AP and Oblique"

UPDATE satu_sehat_mapping_radiologi SET code='24806-2', system='http://loinc.org', display='XR Knee 2 Views'
 WHERE kd_jenis_prw='XR Knee 2 Views';                          -- lama 37649-1 (sacroiliac)

-- ---- Lumbar spine (kode lama = kode ANKLE / FACIAL BONES) ----
UPDATE satu_sehat_mapping_radiologi SET code='30778-5', system='http://loinc.org', display='XR Lumbar spine Oblique'
 WHERE kd_jenis_prw='XR Lumbar spine Oblique';                  -- lama 36551-0 = "XR Ankle Single view"

UPDATE satu_sehat_mapping_radiologi SET code='30773-6', system='http://loinc.org', display='XR Lumbar spine Single view'
 WHERE kd_jenis_prw='XR Lumbar spine Single view';              -- lama 36551-0 = "XR Ankle Single view"

UPDATE satu_sehat_mapping_radiologi SET code='24970-6', system='http://loinc.org', display='XR Lumbar spine AP and Lateral'
 WHERE kd_jenis_prw='XR Lumbar spine Lateral';                  -- lama 36297-0 = "XR Facial bones 3 Views" -- VERIFIKASI

-- ---- Mandible (kode lama = kode WRIST) ----
UPDATE satu_sehat_mapping_radiologi SET code='43521-4', system='http://loinc.org', display='XR Mandible 1 or 2 Views'
 WHERE kd_jenis_prw='XR Mandible 1 or 2 Views';                 -- lama 37544-4 = "XR Wrist - bilateral Oblique Views"

UPDATE satu_sehat_mapping_radiologi SET code='36711-0', system='http://loinc.org', display='XR Mandible AP and Lateral'
 WHERE kd_jenis_prw='XR Mandible AP and Lateral';               -- lama 37544-4 (wrist)

UPDATE satu_sehat_mapping_radiologi SET code='36754-0', system='http://loinc.org', display='XR Mandible PA and Lateral'
 WHERE kd_jenis_prw='XR Mandible PA and Lateral';               -- lama 37544-4 (wrist)

-- ---- Radius/Ulna (kode lama = arthrogram / bladder / spine contrast) ----
UPDATE satu_sehat_mapping_radiologi SET code='26146-1', system='http://loinc.org', display='XR Radius and Ulna - bilateral Views'
 WHERE kd_jenis_prw='XR Radius and Ulna - bilateral Views';     -- lama 37571-7 = "RF Wrist - left Arthrogram"

UPDATE satu_sehat_mapping_radiologi SET code='36698-9', system='http://loinc.org', display='XR Radius and Ulna AP and Lateral'
 WHERE kd_jenis_prw='XR Radius and Ulna - right AP and Lateral'; -- lama 37569-1 = "RF Urinary bladder Views W contrast ..."

UPDATE satu_sehat_mapping_radiologi SET code='36658-3', system='http://loinc.org', display='XR Radius and Ulna 2 Views'
 WHERE kd_jenis_prw='XR Radius and Ulna 2 Views';               -- lama 37572-5 = "RF Spine Views W contrast IT"

-- ---- Scapula ----
UPDATE satu_sehat_mapping_radiologi SET code='26156-0', system='http://loinc.org', display='XR Scapula - right Views'
 WHERE kd_jenis_prw='XR Scapula - right Views';                 -- lama 37575-8 = "XR Gallbladder Views W contrast and fatty meal PO"

-- ---- Shoulder ----
UPDATE satu_sehat_mapping_radiologi SET code='26158-6', system='http://loinc.org', display='XR Shoulder - left Views'
 WHERE kd_jenis_prw='XR Shoulder - left AP';                    -- lama 37622-8 = "XR Pelvis AP"

-- ---- Skull (kode lama = MAMMOGRAFI / KNEE) ----
UPDATE satu_sehat_mapping_radiologi SET code='24918-5', system='http://loinc.org', display='XR Skull 3 Views'
 WHERE kd_jenis_prw='XR Skull 3 Views';                         -- lama 37542-8 = "MG Breast Magnification Views"

UPDATE satu_sehat_mapping_radiologi SET code='69269-9', system='http://loinc.org', display='XR Skull AP'
 WHERE kd_jenis_prw='XR Skull AP';                              -- lama 37540-2 = "XR Knee - bilateral Holmblad Views W standing"

-- ---- Lumbosacral / thoracolumbar (kode lama = CHEST SINGLE / CT FOOT / TMJ) ----
UPDATE satu_sehat_mapping_radiologi SET code='48473-3', system='http://loinc.org', display='XR Spine Lumbar and Sacrum 4 Views'
 WHERE kd_jenis_prw='XR Spine Lumbar and Sacrum 4 Views';       -- lama 36554-4 = "XR Chest Single view"

UPDATE satu_sehat_mapping_radiologi SET code='39049-2', system='http://loinc.org', display='XR Thoracic and lumbar spine AP'
 WHERE kd_jenis_prw='XR Thoracic and lumbar spine AP';          -- lama 36468-7 = "CT Foot - left WO contrast"

UPDATE satu_sehat_mapping_radiologi SET code='42692-4', system='http://loinc.org', display='XR Thoracic and lumbar spine Views'
 WHERE kd_jenis_prw='XR thorakolumbal oblique';                 -- lama 36468-7 = "CT Foot - left WO contrast"

UPDATE satu_sehat_mapping_radiologi SET code='30752-0', system='http://loinc.org', display='XR Thoracic spine AP'
 WHERE kd_jenis_prw='XR Thoracic spine AP';                     -- lama 37546-9 = "XR Temporomandibular joint - bilateral Open and Closed mouth"

-- ---- Tibia/Fibula (kode lama = ACROMIOCLAVICULAR JOINT / PELVIS-HIP) ----
UPDATE satu_sehat_mapping_radiologi SET code='36672-4', system='http://loinc.org', display='XR Tibia and Fibula - left 2 Views'
 WHERE kd_jenis_prw='XR Tibia and Fibula - left 2 Views';       -- lama 37582-4 = "XR Acromioclavicular Joint Views WO weight"

UPDATE satu_sehat_mapping_radiologi SET code='37815-8', system='http://loinc.org', display='XR Tibia and Fibula - right 2 Views'
 WHERE kd_jenis_prw='XR Tibia and Fibula - right 2 Views';      -- lama 37581-6 = "XR Acromioclavicular joint - left Views WO and W weight"

UPDATE satu_sehat_mapping_radiologi SET code='37895-0', system='http://loinc.org', display='XR Tibia and Fibula 2 Views'
 WHERE kd_jenis_prw='XR Tibia and Fibula Views';                -- lama 37583-2 = "XR Pelvis and Hip - bilateral Views and Lateral frog"

-- ---- Wrist (kode lama = ARTHROGRAM / RENAL RFA / NECK) ----
UPDATE satu_sehat_mapping_radiologi SET code='37925-5', system='http://loinc.org', display='XR Wrist 2 Views'
 WHERE kd_jenis_prw='XR Wrist - bilateral 2 Views';             -- lama 37641-8 = "RF Wrist - right Arthrogram"

UPDATE satu_sehat_mapping_radiologi SET code='26170-1', system='http://loinc.org', display='XR Wrist - left Views'
 WHERE kd_jenis_prw='XR Wrist - left 2 Views';                  -- lama 37640-0 = "RFA Renal vessels Views W contrast"

UPDATE satu_sehat_mapping_radiologi SET code='30793-4', system='http://loinc.org', display='XR Wrist AP and Lateral'
 WHERE kd_jenis_prw='XR Wrist - left AP and Lateral';           -- lama 37640-0 = "RFA Renal vessels Views W contrast"

UPDATE satu_sehat_mapping_radiologi SET code='26171-9', system='http://loinc.org', display='XR Wrist - right Views'
 WHERE kd_jenis_prw='XR Wrist - right AP and Lateral';          -- lama 37639-2 = "XR Neck Views"

UPDATE satu_sehat_mapping_radiologi SET code='37925-5', system='http://loinc.org', display='XR Wrist 2 Views'
 WHERE kd_jenis_prw='XR Wrist 2 Views';                         -- lama 37642-6 = "XR Wrist - right Limited Views"

-- ---- Ankle (kode lama = US GUIDANCE EYE) ----
UPDATE satu_sehat_mapping_radiologi SET code='26387-1', system='http://loinc.org', display='XR Ankle - right 2 Views'
 WHERE kd_jenis_prw='XR Ankle - right 2 Views';                 -- lama 37608-7 = "US Guidance for localization of foreign body of Eye"

UPDATE satu_sehat_mapping_radiologi SET code='26099-2', system='http://loinc.org', display='XR Ankle - right Views'
 WHERE kd_jenis_prw='XR Ankle - right AP and Lateral';          -- lama 37608-7 = "US Guidance ... Eye"


-- =========================================================================
-- VERIFIKASI
-- =========================================================================
-- 1) Pastikan tidak ada lagi baris yang belum diperbaiki dengan kode lama:
--    (jalankan cek per kode di NLM:
--     https://clinicaltables.nlm.nih.gov/api/loinc_items/v3/search?terms=<kode>&df=LOINC_NUM,LONG_COMMON_NAME )
SELECT kd_jenis_prw, code, display
FROM satu_sehat_mapping_radiologi
WHERE code IN ('30704-7','30703-9','30701-3','30746-8','37622-5','69155-8','30766-7','30765-9',
               '69045-1','39469-1','39468-3','38837-5','30752-6','36588-1','36592-3','37632-4',
               '36647-4','38067-2','37634-0','36626-9','38852-4','30738-6','30745-1',
               '55115-0','55179-6','42268-3','37362-1','37553-5','37621-0','37620-2','37618-6',
               '37613-7','37631-9','37625-1','37590-7','37648-3','37645-9','37644-2','37643-4',
               '37649-1','36551-0','36297-0','37544-4','37571-7','37569-1','37572-5','37575-8',
               '37542-8','37540-2','36554-4','36468-7','37546-9','37582-4','37581-6','37583-2',
               '37641-8','37640-0','37639-2','37642-6','37608-7')
ORDER BY kd_jenis_prw;

-- 2) Baris yang masih dipakai order tapi belum pernah terkirim (pantau setelah kirim ulang):
-- SELECT m.kd_jenis_prw, m.code, COUNT(*) total,
--        SUM(ssr.id_servicerequest IS NOT NULL) terkirim
-- FROM permintaan_pemeriksaan_radiologi ppr
-- JOIN permintaan_radiologi pr ON pr.noorder=ppr.noorder
-- JOIN reg_periksa rp ON rp.no_rawat=pr.no_rawat
-- JOIN satu_sehat_mapping_radiologi m ON m.kd_jenis_prw=ppr.kd_jenis_prw
-- LEFT JOIN satu_sehat_servicerequest_radiologi ssr
--        ON ssr.noorder=ppr.noorder AND ssr.kd_jenis_prw=ppr.kd_jenis_prw
-- WHERE pr.tgl_sampel<>'0000-00-00' AND rp.tgl_registrasi BETWEEN '2026-01-01' AND '2026-12-31'
-- GROUP BY m.kd_jenis_prw, m.code HAVING terkirim=0 AND total>0 ORDER BY total DESC;

-- ROLLBACK bila perlu:
-- UPDATE satu_sehat_mapping_radiologi m
--   JOIN _bak_mapping_radiologi_20260901 b ON b.kd_jenis_prw=m.kd_jenis_prw
--   SET m.code=b.code, m.system=b.system, m.display=b.display;
