-- =====================================================================
-- Perbaikan mapping obat KFA yang SALAH di produksi (satu_sehat_mapping_obat)
-- Dibuat 21 Nov 2026 dari audit data produksi (hanya SELECT). Belum dijalankan.
--
-- * 85 UPDATE: kode KFA diganti ke obat/kekuatan/bentuk yang benar
--   (2 bertanda "CEK" -> pastikan dengan farmasi).
-- * 42 DELETE: alkes/BMHP yang dipetakan ke obat (mis. NGT -> antasida,
--   ID band -> asam ibandronat) dan obat yang tidak ada padanannya di KFA.
-- * Bagian C (ditambah setelah ada laporan gagal kirim): 42 UPDATE + 3 DELETE
--   untuk kode KFA yang sudah TIDAK AKTIF di KFA / tanpa bentuk sediaan
--   (mis. Kidyvit form null, Insulin Aspart 93026816 nonaktif); 2 bertanda CEK.
-- * Setiap perintah memakai "AND obat_code=<lama>": bila mapping sudah
--   diubah orang lain sejak audit, baris itu tidak disentuh.
-- * Cadangan seluruh tabel dibuat dulu: satu_sehat_mapping_obat_bak20261121.
--   Kembalikan dengan:
--     DELETE FROM satu_sehat_mapping_obat;
--     INSERT INTO satu_sehat_mapping_obat SELECT * FROM satu_sehat_mapping_obat_bak20261121;
--
-- SETELAH dijalankan: obat yang sudah punya id Medication di SATUSEHAT
-- masih memuat kode lama di server SATUSEHAT. Buka menu Kirim Medication,
-- pilih obat-obat ini, lalu tekan tombol "Update" (PUT) agar ikut terkoreksi.
-- =====================================================================

CREATE TABLE IF NOT EXISTS satu_sehat_mapping_obat_bak20261121 AS SELECT * FROM satu_sehat_mapping_obat;

START TRANSACTION;

-- ---------------------------------------------------------------------
-- A. Ganti ke KFA yang benar
-- ---------------------------------------------------------------------
-- B000000008 ALLOPURINOL TAB 100mg
--    lama: 93024025 Allopurinol 300 mg Tablet (SAMPHARINDO PERDANA)
--    baru: 93001687 Allopurinol 100 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93001687',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Allopurinol 100 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000008' AND obat_code='93024025';

-- B000000012 AMLODIPINE TAB 10mg
--    lama: 93020300 Amlodipine Besilate 5 mg Tablet (PHAPROS)
--    baru: 93004204 Amlodipine Besilate 10 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93004204',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Amlodipine Besilate 10 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000012' AND obat_code='93020300';

-- B000000026 BISOPROLOL 5mg TABLET
--    lama: 93010178 Bisoprolol Fumarate 2,5 mg Tablet Salut Selaput (PRATAPA NIRMALA)
--    baru: 93001657 Bisoprolol Fumarate 5 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93001657',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Bisoprolol Fumarate 5 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000026' AND obat_code='93010178';

-- B000000046 GLIMEPIRIDE TAB 1mg
--    lama: 93020390 Glimepiride 2 mg Tablet (PHAPROS)
--    baru: 93017970 Glimepiride 1 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017970',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Glimepiride 1 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000046' AND obat_code='93020390';

-- B000000052 LISINOPRIL TAB 5mg
--    lama: 93000351 Lisinopril Dihydrate 10 mg Tablet (Umum)
--    baru: 93018529 Lisinopril Dihydrate 5 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93018529',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Lisinopril Dihydrate 5 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000052' AND obat_code='93000351';

-- B000000072 REVOLAN 400 MG
--    lama: 93006423 Piracetam 1200 mg Tablet Salut Selaput (REVOLAN)
--    baru: 93002039 Piracetam 400 mg Kapsul (PIRABRAIN)
--    Revolan 400 tidak ada di KFA; dipakai piracetam 400 mg kapsul (PIRABRAIN)
UPDATE satu_sehat_mapping_obat SET obat_code='93002039',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Piracetam 400 mg Kapsul (PIRABRAIN)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000072' AND obat_code='93006423';

-- B000000074 EPISAN SUPENSI SYRUP 60 ML
--    lama: 93005559 Sucralfate 500 mg Tablet (EPISAN)
--    baru: 93006379 Sucralfate 500 mg/5 mL Suspensi (100 mL, EPISAN)
UPDATE satu_sehat_mapping_obat SET obat_code='93006379',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Sucralfate 500 mg/5 mL Suspensi (100 mL, EPISAN)',form_code='BS060',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Suspensi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000074' AND obat_code='93005559';

-- B000000082 Amoxan Dry syrup 60 ml
--    lama: 93008531 Amoxicillin Trihydrate 500 mg Tablet (AMOXAD)
--    baru: 93003966 Amoxicillin Trihydrate 125 mg/5 mL Sirup Kering (AMOXSAN)
--    Amoxan sirup kering tidak ada; dipakai amoxicillin 125 mg/5 mL (AMOXSAN)
UPDATE satu_sehat_mapping_obat SET obat_code='93003966',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Amoxicillin Trihydrate 125 mg/5 mL Sirup Kering (AMOXSAN)',form_code='BS056',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup Kering',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000082' AND obat_code='93008531';

-- B000000084 SANMOL FORTE 650 MG
--    lama: 93005570 Paracetamol 250 mg/5 mL Suspensi (SANMOL FORTE)
--    baru: 93008056 Paracetamol 650 mg Tablet (SANMOL FORTE)
UPDATE satu_sehat_mapping_obat SET obat_code='93008056',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Paracetamol 650 mg Tablet (SANMOL FORTE)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000084' AND obat_code='93005570';

-- B000000085 SANMOL 500 MG
--    lama: 93005570 Paracetamol 250 mg/5 mL Suspensi (SANMOL FORTE)
--    baru: 93021240 Paracetamol 500 mg Tablet (SANMOL)
UPDATE satu_sehat_mapping_obat SET obat_code='93021240',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Paracetamol 500 mg Tablet (SANMOL)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000085' AND obat_code='93005570';

-- B000000094 Lerzin 10 mg
--    lama: 93003638 Cetirizine Hydrochloride 5 mg/5 mL Sirup (ALERZIN)
--    baru: 93009765 Cetirizine Hydrochloride 10 mg Tablet (LERZIN)
UPDATE satu_sehat_mapping_obat SET obat_code='93009765',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cetirizine Hydrochloride 10 mg Tablet (LERZIN)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000094' AND obat_code='93003638';

-- B000000112 SANMOL DRP SYR 15 ML
--    lama: 93005570 Paracetamol 250 mg/5 mL Suspensi (SANMOL FORTE)
--    baru: 93008045 Paracetamol 100 mg/mL Drops (15 mL, SANMOL)
UPDATE satu_sehat_mapping_obat SET obat_code='93008045',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Paracetamol 100 mg/mL Drops (15 mL, SANMOL)',form_code='BS087',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tetes Oral (Oral Drops)',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000112' AND obat_code='93005570';

-- B000000116 SIMVASTATIN 20 MG
--    lama: 93000458 Simvastatin 10 mg Tablet (HEXPHARM JAYA LABORATORIES)
--    baru: 93017531 Simvastatin 20 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017531',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Simvastatin 20 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000116' AND obat_code='93000458';

-- B000000117 SPIRONOLACTON 25 MG
--    lama: 93000354 Spironolactone 100 mg Tablet (DEXA MEDICA)
--    baru: 93017621 Spironolactone 25 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017621',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Spironolactone 25 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000117' AND obat_code='93000354';

-- B000000118 STESOLID 10MG/2,5ML RECTAL
--    lama: 93003906 Diazepam 5 mg Tablet (STESOLID 5)
--    baru: 93004021 Diazepam 10 mg/2,5 mL Enema (STESOLID)
UPDATE satu_sehat_mapping_obat SET obat_code='93004021',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Diazepam 10 mg/2,5 mL Enema (STESOLID)',form_code='BS011',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Enema',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='R',route_system='http://www.whocc.no/atc',route_display='Rektal' WHERE kode_brng='B000000118' AND obat_code='93003906';

-- B000000122 Cendo Timol 0.5% Eye Drop 5 ml
--    lama: 93004176 Chloramphenicol 2,5 mg/mL Tetes Mata (0.6 mL, CENDO FENICOL 0.25%)
--    baru: 93005284 Timolol Maleate 5 mg/mL Tetes Mata (5 mL, TIMOL)
--    KFA: TIMOL 5 mL (bukan merek Cendo)
UPDATE satu_sehat_mapping_obat SET obat_code='93005284',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Timolol Maleate 5 mg/mL Tetes Mata (5 mL, TIMOL)',form_code='BS084',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tetes Mata',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='T',route_system='http://www.whocc.no/atc',route_display='Topikal' WHERE kode_brng='B000000122' AND obat_code='93004176';

-- B000000123 TRIAMCINOLON 4 MG
--    lama: 93000604 Triamcinolone Acetonide 10 mg/mL Injeksi (NOVELL PHARMACEUTICAL LABORATORIES)
--    baru: 93016019 Triamcinolone 4 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93016019',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Triamcinolone 4 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000123' AND obat_code='93000604';

-- B000000126 VITAMIN B6 10 MG
--    lama: 93015725 Ferrous Gluconate 250 mg / Sodium Ascorbate 112,5 mg / DHA 40 mg / Vitamin B3 18 mg / Calc
--    baru: 93020893 Pyridoxine Hydrochloride 10 mg Tablet (KIMIA FARMA)
UPDATE satu_sehat_mapping_obat SET obat_code='93020893',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Pyridoxine Hydrochloride 10 mg Tablet (KIMIA FARMA)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000126' AND obat_code='93015725';

-- B000000128 VITAMINN C 50 MG
--    lama: 93000822 Fructose 60 g / Dextrose Monohydrate 33 g / Xylitol 30 g / Electrolyte / Vitamin Infus (TR
--    baru: 93007658 Ascorbic Acid 50 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93007658',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ascorbic Acid 50 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000128' AND obat_code='93000822';

-- B000000129 ZINC 20 MG
--    lama: 93019344 Natrium Askorbat 562,43 mg / Zinc Picolinate 47,43 mg (PT. LLOYD PHARMA INDONESIA, VITACEE
--    baru: 93017861 Zinc Sulfate Monohydrate 20 mg Tablet Dispersible (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017861',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Zinc Sulfate Monohydrate 20 mg Tablet Dispersible (Umum)',form_code='BS073',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Dispersibel',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000129' AND obat_code='93019344';

-- B000000134 KETOPROFEN 100 MG
--    lama: 93001060 Ketoprofen 50 mg/mL Injeksi (REMATOF)
--    baru: 93001126 Ketoprofen 100 mg Supositoria (PROTOFEN)
--    CEK: ketoprofen 100 mg diasumsikan supositoria; ganti ke 93003436 bila kapsul
UPDATE satu_sehat_mapping_obat SET obat_code='93001126',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ketoprofen 100 mg Supositoria (PROTOFEN)',form_code='BS059',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Supositoria',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='SUPP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='R',route_system='http://www.whocc.no/atc',route_display='Rektal' WHERE kode_brng='B000000134' AND obat_code='93001060';

-- B000000136 VALISANBE 5 MG
--    lama: 93000126 Diazepam 2 mg Tablet (VALISANBE)
--    baru: 93007228 Diazepam 5 mg Tablet (VALISANBE)
UPDATE satu_sehat_mapping_obat SET obat_code='93007228',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Diazepam 5 mg Tablet (VALISANBE)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000136' AND obat_code='93000126';

-- B000000141 CODEIN 20 MG
--    lama: 93000559 Codeine Phosphate Hemihydrate 10 mg Tablet (CODIKAF 10)
--    baru: 93016872 Codeine Phosphate Hemihydrate 20 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93016872',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Codeine Phosphate Hemihydrate 20 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000141' AND obat_code='93000559';

-- B000000149 FIXAM SYR 20 ML
--    lama: 93013699 Cefixime Trihydrate 100 mg Kapsul (FIXAM)
--    baru: 93013700 Cefixime Trihydrate 100 mg/5 mL Sirup Kering (30 mL, FIXAM)
UPDATE satu_sehat_mapping_obat SET obat_code='93013700',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cefixime Trihydrate 100 mg/5 mL Sirup Kering (30 mL, FIXAM)',form_code='BS056',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup Kering',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000149' AND obat_code='93013699';

-- B000000152 FIONVASK 10 MG
--    lama: 93014794 Amlodipine Besilate 5 mg Tablet (FIONVASK)
--    baru: 93021125 Amlodipine Besilate 10 mg Tablet (FIONVASK)
UPDATE satu_sehat_mapping_obat SET obat_code='93021125',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Amlodipine Besilate 10 mg Tablet (FIONVASK)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000152' AND obat_code='93014794';

-- B000000155 SOLFION 8 MG
--    lama: 93004697 Methylprednisolone Sodium Succinate 125 mg Serbuk Injeksi Liofilisasi (SOLFION)
--    baru: 93004714 Methylprednisolone 8 mg Tablet (SOLFION)
UPDATE satu_sehat_mapping_obat SET obat_code='93004714',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Methylprednisolone 8 mg Tablet (SOLFION)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000155' AND obat_code='93004697';

-- B000000156 INBACEF SYR 30 ML
--    lama: 93004823 Cefixime Trihydrate 200 mg Tablet Salut Selaput (INBACEF)
--    baru: 93004826 Cefixime Trihydrate 100 mg/5 mL Sirup Kering (30 mL, INBACEF)
UPDATE satu_sehat_mapping_obat SET obat_code='93004826',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cefixime Trihydrate 100 mg/5 mL Sirup Kering (30 mL, INBACEF)',form_code='BS056',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup Kering',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000156' AND obat_code='93004823';

-- B000000157 WIDOXIL SYR 60 ML
--    lama: 93004906 Cefadroxil Monohydrate 500 mg Kapsul (WIDOXIL)
--    baru: 93021265 Cefadroxil Monohydrate 125 mg/5 mL Sirup Kering (WIDOXIL)
--    CEK: kekuatan diasumsikan 125 mg/5 mL (ada juga 250 mg/5 mL 93021268)
UPDATE satu_sehat_mapping_obat SET obat_code='93021265',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cefadroxil Monohydrate 125 mg/5 mL Sirup Kering (WIDOXIL)',form_code='BS056',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup Kering',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000157' AND obat_code='93004906';

-- B000000158 INFIMYCIN SYR 15  ML
--    lama: 93004834 Azithromycin 500 mg Serbuk Infus (INFIMYCIN)
--    baru: 93004837 Azithromycin 200 mg/5 mL Sirup Kering (INFIMYCIN)
UPDATE satu_sehat_mapping_obat SET obat_code='93004837',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Azithromycin 200 mg/5 mL Sirup Kering (INFIMYCIN)',form_code='BS056',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup Kering',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000158' AND obat_code='93004834';

-- B000000159 VOMIPER 10 MG
--    lama: 93004997 Domperidone Maleate 5 mg/5 mL Suspensi (60 mL, VOMIPER)
--    baru: 93014805 Domperidone Maleate 10 mg Tablet Salut Selaput (VOMIPER)
UPDATE satu_sehat_mapping_obat SET obat_code='93014805',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Domperidone Maleate 10 mg Tablet Salut Selaput (VOMIPER)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000159' AND obat_code='93004997';

-- B000000169 NIFEDIPIN TAB 10mg
--    lama: 93000329 Nifedipine 30 mg Tablet Pelepasan Lambat (ADALAT OROS)
--    baru: 93003879 Nifedipine 10 mg Tablet Salut Selaput (DEXA MEDICA)
UPDATE satu_sehat_mapping_obat SET obat_code='93003879',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Nifedipine 10 mg Tablet Salut Selaput (DEXA MEDICA)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000169' AND obat_code='93000329';

-- B000000171 OMEPRAZOLE INJEKSI 40mg
--    lama: 93015005 Citric Acid Monohydrate 0.5 mg / PEG 400 400 mg / Water for Injection ad 1 mL Cairan Injek
--    baru: 93002431 Omeprazole Sodium 40 mg Serbuk Injeksi (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93002431',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Omeprazole Sodium 40 mg Serbuk Injeksi (Umum)',form_code='BS050',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi Liofilisasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='PWDP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000171' AND obat_code='93015005';

-- B000000180 SALBUTAMOL TAB 4mg
--    lama: 93020736 Salbutamol Sulfate 2 mg Tablet (PHAPROS)
--    baru: 93015107 Salbutamol Sulfate 4 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93015107',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Salbutamol Sulfate 4 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000180' AND obat_code='93020736';

-- B000000184 AXOFEN SIRUP 60ML
--    lama: 93003415 Ibuprofen 400 mg Tablet (AXOFEN)
--    baru: 93021370 Ibuprofen 100 mg/5 mL Suspensi (60 mL, AXOFEN)
UPDATE satu_sehat_mapping_obat SET obat_code='93021370',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ibuprofen 100 mg/5 mL Suspensi (60 mL, AXOFEN)',form_code='BS060',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Suspensi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000184' AND obat_code='93003415';

-- B000000207 D40% @25ML
--    lama: 93026080 Cholecalciferol 4000 IU Tablet Salut Selaput (CURBEX D4000)
--    baru: 93017048 Dextrose Anhydrate 40% Injeksi (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017048',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Dextrose Anhydrate 40% Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000207' AND obat_code='93026080';

-- B000000260 Furosemid 40 mg
--    lama: 93001224 Furosemide 10 mg/mL Injeksi (DEXA MEDICA)
--    baru: 93017732 Furosemide 40 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017732',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Furosemide 40 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000260' AND obat_code='93001224';

-- B000000261 Gabapentin 100mg
--    lama: 93020388 Gabapentin 300 mg Kapsul (PHAPROS)
--    baru: 93006150 Gabapentin 100 mg Kapsul (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93006150',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Gabapentin 100 mg Kapsul (Umum)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000261' AND obat_code='93020388';

-- B000000264 Glucosamine 250 mg
--    lama: 93021897 Glucosamine HCl 200 mg / Chondroitin Sulfate 100 mg / Collagen 100 mg / Turmeric 100 mg / 
--    baru: 93022070 Glucosamine Hydrochloride 250 mg Tablet (HEXPHARM JAYA LABORATORIES)
UPDATE satu_sehat_mapping_obat SET obat_code='93022070',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Glucosamine Hydrochloride 250 mg Tablet (HEXPHARM JAYA LABORATORIES)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000264' AND obat_code='93021897';

-- B000000268 CLINDAMYCIN 150MG
--    lama: 93001373 Clindamycin Hydrochloride 300 mg Kapsul (MERSIFARMA TIRMAKU MERCUSANA)
--    baru: 93016106 Clindamycin Hydrochloride 150 mg Kapsul (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93016106',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Clindamycin Hydrochloride 150 mg Kapsul (Umum)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000268' AND obat_code='93001373';

-- B000000275 Levofloxacin Tab 500mg
--    lama: 93000147 Levofloxacin Hemihydrate 250 mg Tablet Salut Selaput (KIMIA FARMA)
--    baru: 93016110 Levofloxacin 500 mg Tablet Salut Selaput (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93016110',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Levofloxacin 500 mg Tablet Salut Selaput (Umum)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000275' AND obat_code='93000147';

-- B000000288 CETIRIZIN 10MG
--    lama: 93000283 Cetirizine Hydrochloride 5 mg/5 mL Sirup (AFIFARMA)
--    baru: 93016080 Cetirizine Hydrochloride 10 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93016080',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cetirizine Hydrochloride 10 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000288' AND obat_code='93000283';

-- B000000335 Dipenhydramine Injeksi 10mg/ml
--    lama: 93015909 Sodium Citrate Dihydrate 50 mg / Ammonium chloride 125 mg / Pseudoephedrine Hydrochloride 
--    baru: 93001102 Diphenhydramine Hydrochloride 10 mg/mL Injeksi (PHAPROS)
UPDATE satu_sehat_mapping_obat SET obat_code='93001102',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Diphenhydramine Hydrochloride 10 mg/mL Injeksi (PHAPROS)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000335' AND obat_code='93015909';

-- B000000359 MOXIFLOXACIN ED 5MG
--    lama: 93001235 Moxifloxacin 1.6 mg / mL Infus (DEXA MEDICA)
--    baru: 93018794 Moxifloxacin Hydrochloride 0,5% Tetes Mata (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93018794',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Moxifloxacin Hydrochloride 0,5% Tetes Mata (Umum)',form_code='BS084',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tetes Mata',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='T',route_system='http://www.whocc.no/atc',route_display='Topikal' WHERE kode_brng='B000000359' AND obat_code='93001235';

-- B000000376 PTU 100mg
--    lama: 93023248 Camphora 1,875 g ; Menthol 2,4 g ; Methyl Salicylate 4,5 g; Eucalyptus Oil 1,2 g; Clove Oi
--    baru: 93003821 Propylthiouracil 100 mg Tablet (DEXA MEDICA)
UPDATE satu_sehat_mapping_obat SET obat_code='93003821',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Propylthiouracil 100 mg Tablet (DEXA MEDICA)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000376' AND obat_code='93023248';

-- B000000403 IRBESARTAN 300MG
--    lama: 93000164 Irbesartan 150 mg Tablet (Umum)
--    baru: 93000165 Irbesartan 300 mg Tablet Salut Selaput (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93000165',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Irbesartan 300 mg Tablet Salut Selaput (Umum)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000403' AND obat_code='93000164';

-- B000000412 GLIMEPIRIDE 3MG
--    lama: 93020390 Glimepiride 2 mg Tablet (PHAPROS)
--    baru: 93017972 Glimepiride 3 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017972',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Glimepiride 3 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000412' AND obat_code='93020390';

-- B000000413 GLIMEPIRIDE 4MG
--    lama: 93020390 Glimepiride 2 mg Tablet (PHAPROS)
--    baru: 93017996 Glimepiride 4 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017996',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Glimepiride 4 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000413' AND obat_code='93020390';

-- B000000420 meropenem1g  injeksi
--    lama: 93000136 Paclitaxel 6 mg/mL Injeksi (5 mL, PAXOMED)
--    baru: 93000268 Meropenem 1 g Serbuk Injeksi (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93000268',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Meropenem 1 g Serbuk Injeksi (Umum)',form_code='BS049',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='vial',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000420' AND obat_code='93000136';

-- B000000440 CIPROFLOXACIN INF 2mg/ml
--    lama: 93004703 Ciprofloxacin 500 mg Tablet Salut Selaput (INFION)
--    baru: 93016794 Ciprofloxacin Lactate 200 mg/100 mL Infus (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93016794',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ciprofloxacin Lactate 200 mg/100 mL Infus (Umum)',form_code='BS035',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Infus',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000440' AND obat_code='93004703';

-- B000000444 Salbutamol sulfate Inhalasi  (Salbutamol sulfate 1mg/2,5ml)
--    lama: 93000453 Salbutamol 100 mcg Cairan Inhalasi (SUPRASMA)
--    baru: 93015144 Salbutamol Sulfate 1 mg/mL Cairan Inhalasi (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93015144',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Salbutamol Sulfate 1 mg/mL Cairan Inhalasi (Umum)',form_code='BS033',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Inhalasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='Inhal',route_system='http://www.whocc.no/atc',route_display='Inhalasi (dihirup)' WHERE kode_brng='B000000444' AND obat_code='93000453';

-- B000000453 NaCl 1000 mL
--    lama: 93020492 Sodium Chloride 0,9% Infus (250 mL, ECOSOL NaCl)
--    baru: 93018186 Sodium Chloride 0,9% Infus (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93018186',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Sodium Chloride 0,9% Infus (Umum)',form_code='BS035',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Infus',numerator_code='g',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000453' AND obat_code='93020492';

-- B000000462 Metil Prednisolon Injeksi 125mg
--    lama: 93004766 Neostigmine Metilsulfate 0,5 mg/mL Injeksi (PRATAPA NIRMALA)
--    baru: 93018785 Methylprednisolone Sodium Succinate 125 mg Serbuk Injeksi Liofilisasi (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93018785',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Methylprednisolone Sodium Succinate 125 mg Serbuk Injeksi Liofilisasi (Umum)',form_code='BS050',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi Liofilisasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='PWDP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000462' AND obat_code='93004766';

-- B000000497 meloxicam 7,5mg
--    lama: 93002206 Meloxicam 15 mg Tablet (MELOXIN 15)
--    baru: 93018657 Meloxicam 7,5 mg Tablet (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93018657',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Meloxicam 7,5 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000497' AND obat_code='93002206';

-- B000000516 Pumpitor Injeksi 40mg/ml
--    lama: 93005571 Omeprazole 20 mg Kapsul (PUMPITOR)
--    baru: 93005577 Omeprazole Sodium 40 mg Serbuk Injeksi (PUMPITOR)
UPDATE satu_sehat_mapping_obat SET obat_code='93005577',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Omeprazole Sodium 40 mg Serbuk Injeksi (PUMPITOR)',form_code='BS050',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi Liofilisasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='PWDP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000516' AND obat_code='93005571';

-- B000000518 Acran Injeksi 50mg/2ml
--    lama: 93005250 Ranitidine Hydrochloride 150 mg Tablet Salut Selaput (ACRAN 150)
--    baru: 93020182 Ranitidine Hydrochloride 25 mg/mL Injeksi (2 mL, ACRAN)
UPDATE satu_sehat_mapping_obat SET obat_code='93020182',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ranitidine Hydrochloride 25 mg/mL Injeksi (2 mL, ACRAN)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000518' AND obat_code='93005250';

-- B000000523 Levocin Injeksi 500mg/100ml
--    lama: 93000423 Levofloxacin Hemihydrate 5 mg/mL Tetes Mata (LEVOCIN)
--    baru: 93021403 Levofloxacin Hemihydrate 5 mg/mL Infus (FLEXIBAG, LEVOCIN)
UPDATE satu_sehat_mapping_obat SET obat_code='93021403',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Levofloxacin Hemihydrate 5 mg/mL Infus (FLEXIBAG, LEVOCIN)',form_code='BS035',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Infus',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000523' AND obat_code='93000423';

-- B000000556 RATIVOL 30MG/1ML
--    lama: 93008024 Ketorolac Trometamol 10 mg Tablet Salut Selaput (RATIVOL)
--    baru: 93008028 Ketorolac Trometamol 30 mg/mL Injeksi (1 mL, RATIVOL)
UPDATE satu_sehat_mapping_obat SET obat_code='93008028',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ketorolac Trometamol 30 mg/mL Injeksi (1 mL, RATIVOL)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000556' AND obat_code='93008024';

-- B000000577 PULMICORT 0.5MG/ML
--    lama: 93000649 Budesonid 0,25 mg/mL Spray (PULMICORT RESPULES)
--    baru: 93021901 Budesonide 0,5 mg/mL Cairan Inhalasi (PULMICORT RESPULES)
UPDATE satu_sehat_mapping_obat SET obat_code='93021901',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Budesonide 0,5 mg/mL Cairan Inhalasi (PULMICORT RESPULES)',form_code='BS033',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Inhalasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='Inhal',route_system='http://www.whocc.no/atc',route_display='Inhalasi (dihirup)' WHERE kode_brng='B000000577' AND obat_code='93000649';

-- B000000595 SANMOL SYRUP 60 ML
--    lama: 93005570 Paracetamol 250 mg/5 mL Suspensi (SANMOL FORTE)
--    baru: 93021248 Paracetamol 120 mg/5 mL Sirup (SANMOL)
UPDATE satu_sehat_mapping_obat SET obat_code='93021248',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Paracetamol 120 mg/5 mL Sirup (SANMOL)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000595' AND obat_code='93005570';

-- B000000596 CERINI 60 ML SYRUP
--    lama: 93007555 Cetirizine Hydrochloride 10 mg/mL Tetes Oral (CERINI)
--    baru: 93007566 Cetirizine Hydrochloride 5 mg/5 mL Sirup (CERINI)
UPDATE satu_sehat_mapping_obat SET obat_code='93007566',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cetirizine Hydrochloride 5 mg/5 mL Sirup (CERINI)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000596' AND obat_code='93007555';

-- B000000616 SULFADIAZINE 10MG CR
--    lama: 93009222 Sulfadiazine 500 mg Tablet Salut Enterik (IFARS PHARMACEUTICAL LABORATORIES)
--    baru: 93017636 Sulfadiazine Silver 1% Krim (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017636',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Sulfadiazine Silver 1% Krim (Umum)',form_code='BS030',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Krim',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='g',denominator_system='http://unitsofmeasure.org',route_code='D',route_system='http://www.whocc.no/atc',route_display='Dermal' WHERE kode_brng='B000000616' AND obat_code='93009222';

-- B000000628 BISOPROLOL 1,25 MG TABLET
--    lama: 93000461 Bisoprolol Fumarate 10 mg Tablet Salut Selaput (Concor)
--    baru: 93008973 Bisoprolol Fumarate 1,25 mg Tablet Salut Selaput (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93008973',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Bisoprolol Fumarate 1,25 mg Tablet Salut Selaput (Umum)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000628' AND obat_code='93000461';

-- B000000633 Apetic 120mg/5mL
--    lama: 93014951 Paracetamol 100 mg/mL Drops (15 mL, APETIC, STRAWBERRY)
--    baru: 93014957 Paracetamol 120 mg/5 mL Suspensi (60 mL, ANGGUR, APETIC)
UPDATE satu_sehat_mapping_obat SET obat_code='93014957',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Paracetamol 120 mg/5 mL Suspensi (60 mL, ANGGUR, APETIC)',form_code='BS060',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Suspensi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000633' AND obat_code='93014951';

-- B000000641 L-VIT D3 400IU/0.5ML
--    lama: 93023425 Ekstrak Vaccinium myrtillus Fructus 40 mg / Retinol 800 IU / Betacarotene 2,5 mg / D-Alpha
--    baru: 93023017 Cholecalciferol 400 IU/0,5 mL Cairan Obat Dalam (L-VIT D3)
UPDATE satu_sehat_mapping_obat SET obat_code='93023017',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cholecalciferol 400 IU/0,5 mL Cairan Obat Dalam (L-VIT D3)',form_code='BS099',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Cairan Obat Dalam',numerator_code='[iU]',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000641' AND obat_code='93023425';

-- B000000648 ERDOSTEINE 300MG
--    lama: 93019668 Erdosteine 175 mg/5 mL Sirup Kering (ERDOMEX)
--    baru: 93002453 Erdosteine 300 mg Kapsul (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93002453',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Erdosteine 300 mg Kapsul (Umum)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000648' AND obat_code='93019668';

-- B000000696 Levocin 500mg
--    lama: 93000423 Levofloxacin Hemihydrate 5 mg/mL Tetes Mata (LEVOCIN)
--    baru: 93005890 Levofloxacin 500 mg Tablet Salut Selaput (LEVOCIN FCT)
UPDATE satu_sehat_mapping_obat SET obat_code='93005890',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Levofloxacin 500 mg Tablet Salut Selaput (LEVOCIN FCT)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000696' AND obat_code='93000423';

-- B000000702 TILIDON SYR 60 ML
--    lama: 93002071 Domperidone Maleate 10 mg Tablet Salut Selaput (TILIDON)
--    baru: 93002072 Domperidone Maleate 5 mg/5 mL Suspensi (TILIDON)
UPDATE satu_sehat_mapping_obat SET obat_code='93002072',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Domperidone Maleate 5 mg/5 mL Suspensi (TILIDON)',form_code='BS060',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Suspensi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000702' AND obat_code='93002071';

-- B000000704 ANADEX SYR 60ml
--    lama: 93002323 Paracetamol 500 mg / Dextromethorphan Hydrobromide 15 mg / Chlorpheniramine Maleate 1 mg /
--    baru: 93002324 Paracetamol 120 mg / Dextromethorphan Hydrobromide 3,5 mg / Chlorpheniramine Maleate 0,5 mg / Phenylpropanolamine Hydrochloride 3,5 mg/5 mL Sirup (ANADEX)
UPDATE satu_sehat_mapping_obat SET obat_code='93002324',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Paracetamol 120 mg / Dextromethorphan Hydrobromide 3,5 mg / Chlorpheniramine Maleate 0,5 mg / Phenylpropanolamine Hydrochloride 3,5 mg/5 mL Sirup (ANADEX)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000704' AND obat_code='93002323';

-- B000000713 Lasmalin Tab 2,5mg
--    lama: 93020113 Terbutaline Sulfate 1,5 mg/5 mL Sirup (LASMALIN)
--    baru: 93020114 Terbutaline Sulfate 2,5 mg Tablet (LASMALIN)
UPDATE satu_sehat_mapping_obat SET obat_code='93020114',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Terbutaline Sulfate 2,5 mg Tablet (LASMALIN)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000713' AND obat_code='93020113';

-- B000000723 METHYLON injeksi 125mg/2mL
--    lama: 93010498 Methylprednisolone 4 mg Tablet (METHYLON, STRIP)
--    baru: 93010671 Methylprednisolone Sodium Succinate 125 mg Serbuk Injeksi Liofilisasi (METHYLON)
UPDATE satu_sehat_mapping_obat SET obat_code='93010671',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Methylprednisolone Sodium Succinate 125 mg Serbuk Injeksi Liofilisasi (METHYLON)',form_code='BS050',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi Liofilisasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='PWDP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000723' AND obat_code='93010498';

-- B000000725 TAXEGRAM injeksi 1 g
--    lama: 93004981 Cefotaxime Sodium 0,5 g Serbuk Injeksi (TAXEGRAM 0,5)
--    baru: 93004985 Cefotaxime Sodium 1 g Serbuk Injeksi (TAXEGRAM)
UPDATE satu_sehat_mapping_obat SET obat_code='93004985',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cefotaxime Sodium 1 g Serbuk Injeksi (TAXEGRAM)',form_code='BS049',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='vial',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000725' AND obat_code='93004981';

-- B000000729 PAMOL SUPP 125mg
--    lama: 93002312 Paracetamol 120 mg/5 mL Sirup (PAMOL)
--    baru: 93002320 Paracetamol 125 mg Supositoria (PAMOL)
UPDATE satu_sehat_mapping_obat SET obat_code='93002320',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Paracetamol 125 mg Supositoria (PAMOL)',form_code='BS059',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Supositoria',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='SUPP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='R',route_system='http://www.whocc.no/atc',route_display='Rektal' WHERE kode_brng='B000000729' AND obat_code='93002312';

-- B000000735 SIKSTOP 90mg
--    lama: 93004747 Etoricoxib 60 mg Tablet Salut Selaput (SIKSTOP 60)
--    baru: 93004748 Etoricoxib 90 mg Tablet Salut Selaput (SIKSTOP 90)
UPDATE satu_sehat_mapping_obat SET obat_code='93004748',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Etoricoxib 90 mg Tablet Salut Selaput (SIKSTOP 90)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000735' AND obat_code='93004747';

-- B000000737 SIKSTOP 120mg
--    lama: 93004747 Etoricoxib 60 mg Tablet Salut Selaput (SIKSTOP 60)
--    baru: 93004749 Etoricoxib 120 mg Tablet Salut Selaput (SIKSTOP 120)
UPDATE satu_sehat_mapping_obat SET obat_code='93004749',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Etoricoxib 120 mg Tablet Salut Selaput (SIKSTOP 120)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000737' AND obat_code='93004747';

-- B000000754 Cardisan 10mg
--    lama: 93003914 Amlodipine Besilate 5 mg Tablet (CARDISAN 5)
--    baru: 93020704 Amlodipine Besilate 10 mg Tablet (CARDISAN 10)
UPDATE satu_sehat_mapping_obat SET obat_code='93020704',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Amlodipine Besilate 10 mg Tablet (CARDISAN 10)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000754' AND obat_code='93003914';

-- B000000756 Interlac Drops 5 mL
--    lama: 93023306 Limosilactobacillus Reuteri DSM 17938 10^8 CFU Tablet Kunyah (INTERLAC RASA STRAWBERRY)
--    baru: 93023382 Limosilactobacillus Reuteri DSM 17938 10^8 CFU/0,25 mL Cairan Obat Dalam (INTERLAC)
UPDATE satu_sehat_mapping_obat SET obat_code='93023382',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Limosilactobacillus Reuteri DSM 17938 10^8 CFU/0,25 mL Cairan Obat Dalam (INTERLAC)',form_code='BS099',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Cairan Obat Dalam',numerator_code='1',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000756' AND obat_code='93023306';

-- B000000795 Nexium 20 mg
--    lama: 93002739 Esomeprazole Sodium 40 mg Serbuk Injeksi (NEXIUM)
--    baru: 93021263 Esomeprazole Magnesium Trihydrate 20 mg Tablet Salut Selaput (NEXIUM MUPS)
UPDATE satu_sehat_mapping_obat SET obat_code='93021263',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Esomeprazole Magnesium Trihydrate 20 mg Tablet Salut Selaput (NEXIUM MUPS)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000795' AND obat_code='93002739';

-- B000000205 TROVENSIS INJ
--    lama: 93006076 Ondansetron Hydrochloride 4 mg Tablet Salut Selaput (TROVENSIS)
--    baru: 93006438 Ondansetron Hydrochloride 2 mg/mL Injeksi (4 mL, TROVENSIS)
UPDATE satu_sehat_mapping_obat SET obat_code='93006438',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ondansetron Hydrochloride 2 mg/mL Injeksi (4 mL, TROVENSIS)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000205' AND obat_code='93006076';

-- B000000512 Baquinor Injeksi 500mg
--    lama: 93005514 Ciprofloxacin 500 mg Tablet Salut Selaput (BAQUINOR)
--    baru: 93005521 Ciprofloxacin 200 mg Infus (BAQUINOR)
UPDATE satu_sehat_mapping_obat SET obat_code='93005521',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Ciprofloxacin 200 mg Infus (BAQUINOR)',form_code='BS035',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Infus',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000512' AND obat_code='93005514';

-- B000000515 Sanexon Injeksi
--    lama: 93005224 Methylprednisolone 4 mg Tablet (SANEXON 4)
--    baru: 93008038 Methylprednisolone Sodium Succinate 125 mg Serbuk Injeksi Liofilisasi (SANEXON 125)
UPDATE satu_sehat_mapping_obat SET obat_code='93008038',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Methylprednisolone Sodium Succinate 125 mg Serbuk Injeksi Liofilisasi (SANEXON 125)',form_code='BS050',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi Liofilisasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='PWDP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000515' AND obat_code='93005224';

-- B000000203 CALCIUM GLUCONATE INJ 10%
--    lama: 93000939 Isophane Insulin 100 IU/mL Suspensi Injeksi (10 mL, INSULATARD HM)
--    baru: 93003078 Calcium Gluconate 100 mg/mL Injeksi (10 mL, DEXA MEDICA)
UPDATE satu_sehat_mapping_obat SET obat_code='93003078',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Calcium Gluconate 100 mg/mL Injeksi (10 mL, DEXA MEDICA)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000203' AND obat_code='93000939';

-- B000000741 LAPIBAL-500 MCG
--    lama: 93019659 Colchicine 500 mcg Tablet (AR-GOUT)
--    baru: 93020029 Mecobalamin 500 mcg Kapsul (LAPIBAL-500)
UPDATE satu_sehat_mapping_obat SET obat_code='93020029',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Mecobalamin 500 mcg Kapsul (LAPIBAL-500)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mcg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000741' AND obat_code='93019659';

-- B000000751 L-zinc Syr 10mg/5ml
--    lama: 93002068 Levodropropizine 60 mg/10 mL Syrup (LEVOSIF)
--    baru: 93020118 Zinc Sulfate Monohydrate 10 mg/5 mL Sirup (L-ZINC)
UPDATE satu_sehat_mapping_obat SET obat_code='93020118',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Zinc Sulfate Monohydrate 10 mg/5 mL Sirup (L-ZINC)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000751' AND obat_code='93002068';

-- B000000243 Nacl 500ml
--    lama: 93020492 Sodium Chloride 0,9% Infus (250 mL, ECOSOL NaCl)
--    baru: 93018186 Sodium Chloride 0,9% Infus (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93018186',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Sodium Chloride 0,9% Infus (Umum)',form_code='BS035',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Infus',numerator_code='g',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000243' AND obat_code='93020492';

-- B000000257 IODINE POVIDONE 1L
--    lama: 93024726 Vitamin A Palmitate 5000 IU / Vitamin B1 HCl 10 mg / Vitamin B2 10 mg / Vitamin B6 HCl 10 
--    baru: 93017200 Povidone Iodine 10% Cairan Obat Luar (Umum)
UPDATE satu_sehat_mapping_obat SET obat_code='93017200',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Povidone Iodine 10% Cairan Obat Luar (Umum)',form_code='BS062',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Suspensi / Cairan Obat Luar',numerator_code='1',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='D',route_system='http://www.whocc.no/atc',route_display='Dermal' WHERE kode_brng='B000000257' AND obat_code='93024726';

-- ---------------------------------------------------------------------
-- B. Hapus mapping yang keliru (alkes / tidak ada padanan KFA)
-- ---------------------------------------------------------------------
-- B000000796 Nexium 10 mg  (sekarang: 93002739 Esomeprazole Sodium 40 mg Serbuk Injeksi (NEXIUM))  -- Nexium 10 mg tidak ada di KFA lokal
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000796' AND obat_code='93002739';

-- B000000108 PROBIOLAC SACHET  (sekarang: 93002644 Macrogol 4000 118 g Sachet (NIFLEC))  -- Probiolac tidak ada di KFA lokal
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000108' AND obat_code='93002644';

-- B000000110 ONOIWA PLUS SACHET  (sekarang: 93002644 Macrogol 4000 118 g Sachet (NIFLEC))  -- Onoiwa tidak ada di KFA lokal
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000110' AND obat_code='93002644';

-- B000000111 ONOIWA MIX KIDS SACHET  (sekarang: 93002644 Macrogol 4000 118 g Sachet (NIFLEC))  -- Onoiwa tidak ada di KFA lokal
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000111' AND obat_code='93002644';

-- B000000551 Infus D5+1/2 NS  (sekarang: 93000707 Soybean Oil 100 mg / Medium Chain Triglycerides 100 mg/1000 mL Infus (250 mL, LIPOMED))  -- D5 + 1/2 NS tidak ada di KFA lokal
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000551' AND obat_code='93000707';

-- B000000240 Spuit 50cc NGT  (sekarang: 93024432 Ekstrak Echinacea purpurea Herba 1000 mg / Ekstrak Sambucus nigra Fructus 400 mg / Zinc Pi)  -- Alkes: Spuit 50cc NGT
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000240' AND obat_code='93024432';

-- B000000246 Masker Nebu Anak  (sekarang: 93015672 Salbutamol Sulfate 1 mg/mL Cairan Inhalasi (2,5 mL, VENTOLIN NEBULES))  -- Alkes: Masker Nebu Anak
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000246' AND obat_code='93015672';

-- B000000250 Macro set  (sekarang: 93007178 Ondansetron Hydrochloride 2 mg/mL Injeksi (4 mL, NULAB PHARMACEUTICAL INDONESIA))  -- Alkes: Macro set
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000250' AND obat_code='93007178';

-- B000000251 Micro set  (sekarang: 93007178 Ondansetron Hydrochloride 2 mg/mL Injeksi (4 mL, NULAB PHARMACEUTICAL INDONESIA))  -- Alkes: Micro set
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000251' AND obat_code='93007178';

-- B000000273 spuit 50cc syringe pump  (sekarang: 93002308 Pantoprazole Sodium 40 mg Tablet Salut Enterik (PANTOPUMP))  -- Alkes: spuit 50cc syringe pump
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000273' AND obat_code='93002308';

-- B000000308 3-way  (sekarang: 93024620 Vit A  850IU / Vit B1 (as Vit B1 mononitrate) 3mg / Vit B2 2mg / Vit B6 HCl 5mg / Vit B12 )  -- Alkes: 3-way
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000308' AND obat_code='93024620';

-- B000000321 Stomach tube / NGT uk 14  (sekarang: 93002184 Aluminium Hydroxide 300 mg / Magnesium Hydroxide 300 mg / Simethicone 50 mg/5 mL Suspensi )  -- Alkes: Stomach tube / NGT uk 14
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000321' AND obat_code='93002184';

-- B000000322 Stomach tube / NGT uk 8  (sekarang: 93002184 Aluminium Hydroxide 300 mg / Magnesium Hydroxide 300 mg / Simethicone 50 mg/5 mL Suspensi )  -- Alkes: Stomach tube / NGT uk 8
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000322' AND obat_code='93002184';

-- B000000323 Stomach tube / NGT uk 10  (sekarang: 93002184 Aluminium Hydroxide 300 mg / Magnesium Hydroxide 300 mg / Simethicone 50 mg/5 mL Suspensi )  -- Alkes: Stomach tube / NGT uk 10
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000323' AND obat_code='93002184';

-- B000000324 Stomach tube / NGT uk 5  (sekarang: 93002184 Aluminium Hydroxide 300 mg / Magnesium Hydroxide 300 mg / Simethicone 50 mg/5 mL Suspensi )  -- Alkes: Stomach tube / NGT uk 5
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000324' AND obat_code='93002184';

-- B000000326 Masker Nebu Dewasa  (sekarang: 93015672 Salbutamol Sulfate 1 mg/mL Cairan Inhalasi (2,5 mL, VENTOLIN NEBULES))  -- Alkes: Masker Nebu Dewasa
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000326' AND obat_code='93015672';

-- B000000327 Nald Insulin  (sekarang: 93026816 Insulin Aspart 100 U/mL Larutan Injeksi (Umum))  -- Alkes: Nald Insulin
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000327' AND obat_code='93026816';

-- B000000418 Stomach tube / NGT 16  (sekarang: 93002184 Aluminium Hydroxide 300 mg / Magnesium Hydroxide 300 mg / Simethicone 50 mg/5 mL Suspensi )  -- Alkes: Stomach tube / NGT 16
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000418' AND obat_code='93002184';

-- B000000422 handscoon ukuran M  (sekarang: 93012130 Framycetin Sulfate 1% Plester Obat (DARYA-VARIA LABORATORIA, DUS, 10 KASSA STERIL (UKURAN )  -- Alkes: handscoon ukuran M
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000422' AND obat_code='93012130';

-- B000000423 handscoon ukuran s  (sekarang: 93012130 Framycetin Sulfate 1% Plester Obat (DARYA-VARIA LABORATORIA, DUS, 10 KASSA STERIL (UKURAN )  -- Alkes: handscoon ukuran s
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000423' AND obat_code='93012130';

-- B000000424 handscoon ukuran L  (sekarang: 93012130 Framycetin Sulfate 1% Plester Obat (DARYA-VARIA LABORATORIA, DUS, 10 KASSA STERIL (UKURAN )  -- Alkes: handscoon ukuran L
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000424' AND obat_code='93012130';

-- B000000435 PLESTERIN 15X5  (sekarang: 93012130 Framycetin Sulfate 1% Plester Obat (DARYA-VARIA LABORATORIA, DUS, 10 KASSA STERIL (UKURAN )  -- Alkes: PLESTERIN 15X5
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000435' AND obat_code='93012130';

-- B000000436 DERMAFIX TULLE 10 CM x 10 CM  (sekarang: 93019506 Framycetin Sulfate 25 mg Tulle (DARYANT-TULLE, DUS, 10 KASSA STERIL (UKURAN 10 CM X 10 CM))  -- Alkes: DERMAFIX TULLE 10 CM x 10 CM
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000436' AND obat_code='93019506';

-- B000000471 Silk Cam No. 1  (sekarang: 93022641 Menthol 90 mg / Methyl Salicylate 80 mg / Camphor 40 mg/g Salep (10 g, BETET))  -- Alkes: Silk Cam No. 1
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000471' AND obat_code='93022641';

-- B000000472 Silk Cam No. 3/0  (sekarang: 93023307 Silk Fibroin Hydrolysate 300 mg Tablet Salut Selaput (MEMOSILK))  -- Alkes: Silk Cam No. 3/0
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000472' AND obat_code='93023307';

-- B000000473 Silk Cam No. 2/0  (sekarang: 93022899 Ekstrak Campuran dari Zingiber officinale Rhizome 4,5 g, Citrus aurantiifolia Fructus 1,5 )  -- Alkes: Silk Cam No. 2/0
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000473' AND obat_code='93022899';

-- B000000489 VENTILATOR WATER TRAP / VENTI FLOW  (sekarang: 93001684 Water for Injection (Umum))  -- Alkes: VENTILATOR WATER TRAP / VENTI FLOW
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000489' AND obat_code='93001684';

-- B000000496 mouth catheter  (sekarang: 93011464 Povidone Iodine 1% Obat Kumur (100 mL, BETADINE, MOUTHWASH AND GARGLE))  -- Alkes: mouth catheter
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000496' AND obat_code='93011464';

-- B000000498 ID BAND DEWASA BIRU  (sekarang: 93000834 Ibandronic Acid 1 mg/mL Injeksi (NOVELL PHARMACEUTICAL LAB.))  -- Alkes: ID BAND DEWASA BIRU
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000498' AND obat_code='93000834';

-- B000000499 ID BAND PINK DEWASA  (sekarang: 93000834 Ibandronic Acid 1 mg/mL Injeksi (NOVELL PHARMACEUTICAL LAB.))  -- Alkes: ID BAND PINK DEWASA
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000499' AND obat_code='93000834';

-- B000000525 Id Band Kuning  (sekarang: 93025583 Thiamine Hydrochloride 2 mg / Riboflavin 2 mg / Pyridoxine Hydrochloride 2 mg / Calcium Pa)  -- Alkes: Id Band Kuning
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000525' AND obat_code='93025583';

-- B000000528 ID BAND ANAK BIRU  (sekarang: 93000834 Ibandronic Acid 1 mg/mL Injeksi (NOVELL PHARMACEUTICAL LAB.))  -- Alkes: ID BAND ANAK BIRU 
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000528' AND obat_code='93000834';

-- B000000539 ID BAND ANAK PINK  (sekarang: 93000834 Ibandronic Acid 1 mg/mL Injeksi (NOVELL PHARMACEUTICAL LAB.))  -- Alkes: ID BAND ANAK PINK 
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000539' AND obat_code='93000834';

-- B000000542 BACTERIAL FILTER  (sekarang: 93009070 Lyophilized Bacterial Lysates 7 mg Kapsul (BRONCHO VAXOM ADULTS))  -- Alkes: BACTERIAL FILTER
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000542' AND obat_code='93009070';

-- B000000543 BACTERIAL FILTER HMEF  (sekarang: 93009070 Lyophilized Bacterial Lysates 7 mg Kapsul (BRONCHO VAXOM ADULTS))  -- Alkes: BACTERIAL FILTER HMEF
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000543' AND obat_code='93009070';

-- B000000546 MOUTH CHATETER  (sekarang: 93011464 Povidone Iodine 1% Obat Kumur (100 mL, BETADINE, MOUTHWASH AND GARGLE))  -- Alkes: MOUTH CHATETER 
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000546' AND obat_code='93011464';

-- B000000550 VENTILATOR WATER TRIP  (sekarang: 93001684 Water for Injection (Umum))  -- Alkes: VENTILATOR WATER TRIP
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000550' AND obat_code='93001684';

-- B000000584 ID BAND MERAH  (sekarang: 93013941 Methyl Salicylate 20% / Menthol 20% / Capsicum Oleoresin 2% / Ginger Oil 0,5% Balsem Merah)  -- Alkes: ID BAND MERAH 
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000584' AND obat_code='93013941';

-- B000000614 STOMACH TUBE/NGT 18  (sekarang: 93002184 Aluminium Hydroxide 300 mg / Magnesium Hydroxide 300 mg / Simethicone 50 mg/5 mL Suspensi )  -- Alkes: STOMACH TUBE/NGT 18
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000614' AND obat_code='93002184';

-- B000000626 MASKER NEBU BAYI  (sekarang: 93015672 Salbutamol Sulfate 1 mg/mL Cairan Inhalasi (2,5 mL, VENTOLIN NEBULES))  -- Alkes: MASKER NEBU BAYI
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000626' AND obat_code='93015672';

-- B000000719 JET NEBULIZER SET  (sekarang: 93015284 Pertuzumab 420 mg/14 mL Larutan Konsentrat Untuk Infus (PERJETA))  -- Alkes: JET NEBULIZER SET
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000719' AND obat_code='93015284';

-- B000000731 Disposable Needle 18 x 1 1/2  (sekarang: 93011781 Leuprorelin Acetate 3,75 mg Serbuk Injeksi (DIVALIN, DUS, 1 VIAL @ 3,75 MG + 1 AMPUL PELAR)  -- Alkes: Disposable Needle 18 x 1 1/2 
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000731' AND obat_code='93011781';

-- ---------------------------------------------------------------------
-- C. KFA lama TIDAK AKTIF / tanpa bentuk sediaan -> penyebab GAGAL KIRIM (42 ganti, 3 hapus)
-- ---------------------------------------------------------------------
-- B000000017 ANTASIDA DOEN SYR
--    lama: 93001855 Antasida Doen 200 mg Tablet Kunyah (HOLI PHARMA)
--    baru: 93009120 Aluminium Hydroxide 200 mg / Magnesium Hydroxide 200 mg / Simethicone 20 mg/5 mL Suspensi (Umum)
--    KFA lama tidak aktif & salah bentuk (tablet kunyah untuk sirup)
UPDATE satu_sehat_mapping_obat SET obat_code='93009120',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Aluminium Hydroxide 200 mg / Magnesium Hydroxide 200 mg / Simethicone 20 mg/5 mL Suspensi (Umum)',form_code='BS060',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Suspensi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000017' AND obat_code='93001855';

-- B000000018 ANTASIDA DOEN TABLET
--    lama: 93001855 Antasida Doen 200 mg Tablet Kunyah (HOLI PHARMA)
--    baru: 93001692 Aluminium Hydroxide 200 mg / Magnesium Hydroxide 200 mg Tablet Kunyah (Umum)
--    KFA lama (Antasida Doen HOLI) tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93001692',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Aluminium Hydroxide 200 mg / Magnesium Hydroxide 200 mg Tablet Kunyah (Umum)',form_code='BS069',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Kunyah',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CHEWBAR',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000018' AND obat_code='93001855';

-- B000000019 ASAM FOLAT 1 MG TABLET
--    lama: 93022511 Folic Acid 1 mg Tablet (BOTOL, NATURE`S BOSS ASAM FOLAT 1000 MCG)
--    baru: 93016427 Folic Acid 1 mg Tablet (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93016427',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Folic Acid 1 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000019' AND obat_code='93022511';

-- B000000035 CEFADROXIL SYR 125mg/5ml
--    lama: 93000298 Cefadroxil 125 mg/5 mL Sirup Kering (tidak dipakai) (KIMIA FARMA)
--    baru: 93016561 Cefadroxil Monohydrate 125 mg/5 mL Sirup Kering (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93016561',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cefadroxil Monohydrate 125 mg/5 mL Sirup Kering (Umum)',form_code='BS056',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup Kering',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000035' AND obat_code='93000298';

-- B000000045 FLUNARIZINE TAB 5 mg
--    lama: 93001948 Flunarizine 5 mg Tablet (CYMALIUM-5)
--    baru: 93017662 Flunarizine 5 mg Tablet (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93017662',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Flunarizine 5 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000045' AND obat_code='93001948';

-- B000000053 ACETYLSISTEIN 200 MG CAPSUL
--    lama: 92000610 Acetylcysteine 200 mg Kapsul
--    baru: 93001678 Acetylcysteine 200 mg Kapsul (Umum)
--    kode lama tingkat template (92...), diganti produk
UPDATE satu_sehat_mapping_obat SET obat_code='93001678',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Acetylcysteine 200 mg Kapsul (Umum)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000053' AND obat_code='92000610';

-- B000000092 Gastrucid Sirup 60 ml
--    lama: 93013981 Aluminium Hydroxide 325 mg / Magnesium Hydroxide 325 mg / Simethicone 50 mg/5 mL Suspensi 
--    baru: 93016265 Aluminium Hydroxide 325 mg / Magnesium Hydroxide 325 mg / Simethicone 50 mg/5 mL Suspensi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93016265',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Aluminium Hydroxide 325 mg / Magnesium Hydroxide 325 mg / Simethicone 50 mg/5 mL Suspensi (Umum)',form_code='BS060',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Suspensi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000092' AND obat_code='93013981';

-- B000000115 SIMVASTATIN 10 MG
--    lama: 93000458 Simvastatin 10 mg Tablet (HEXPHARM JAYA LABORATORIES)
--    baru: 93013925 Simvastatin 10 mg Tablet (HEXPHARM JAYA LABORATORIES)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93013925',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Simvastatin 10 mg Tablet (HEXPHARM JAYA LABORATORIES)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000115' AND obat_code='93000458';

-- B000000139 ANESFAR INJEKSI 1MG/ML
--    lama: 93012837 Midazolam Hydrochloride 1 mg/mL Injeksi (ANESFAR)
--    baru: 93018931 Midazolam Hydrochloride 1 mg/mL Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018931',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Midazolam Hydrochloride 1 mg/mL Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000139' AND obat_code='93012837';

-- B000000148 SANSULIN RAPID INSULIN RAPID ACTING INJ 100 IU
--    lama: 93021867 Insulin Aspart 100 U/mL Larutan Injeksi (SANSULIN RAPID)
--    baru: 93018225 Insulin Aspart 100 U/mL Larutan Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018225',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Insulin Aspart 100 U/mL Larutan Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000148' AND obat_code='93021867';

-- B000000167 KIDYVIT SYR 60 ML
--    lama: 93025861 KIDYVIT Sirup (Kidyvit Sirup)
--    baru: 93025863 KIDYVIT SIRUP (Kidyvit Sirup)
--    KFA lama tanpa bentuk sediaan (form null) -> gagal kirim
UPDATE satu_sehat_mapping_obat SET obat_code='93025863',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='KIDYVIT SIRUP (Kidyvit Sirup)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000167' AND obat_code='93025861';

-- B000000179 RECO TETES TELINGA
--    lama: 93003412 Chloramphenicol 30 mg/mL Tetes Telinga (Reco Tetes Telinga 3%)
--    baru: 93016732 Chloramphenicol 30 mg/mL Tetes Telinga (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93016732',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Chloramphenicol 30 mg/mL Tetes Telinga (Umum)',form_code='BS086',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tetes Telinga',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='T',route_system='http://www.whocc.no/atc',route_display='Topikal' WHERE kode_brng='B000000179' AND obat_code='93003412';

-- B000000269 CHLORPHENEMINE MALEATE 4MG
--    lama: 92000565 Chlorphenamine Maleate 4 mg Tablet
--    baru: 93016743 Chlorphenamine Maleate 4 mg Tablet (Umum)
--    kode lama tingkat template (92...), diganti produk
UPDATE satu_sehat_mapping_obat SET obat_code='93016743',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Chlorphenamine Maleate 4 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000269' AND obat_code='92000565';

-- B000000282 Metil Prednisolon Tab 8mg
--    lama: 93010528 Methylprednisolone 8 mg Tablet (BLISTER, METILGEN 8)
--    baru: 93010359 Methylprednisolone 8 mg Tablet (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93010359',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Methylprednisolone 8 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000282' AND obat_code='93010528';

-- B000000286 Oxytocin Injeksi 10iu/ml
--    lama: 93001384 Oxytocin 10 IU/mL Injeksi (ETHICA)
--    baru: 93008863 Oxytocin 10 IU/mL Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93008863',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Oxytocin 10 IU/mL Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mL',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000286' AND obat_code='93001384';

-- B000000298 Lavermin-r- Insulin pen
--    lama: 93026816 Insulin Aspart 100 U/mL Larutan Injeksi (Umum)
--    baru: 93018225 Insulin Aspart 100 U/mL Larutan Injeksi (Umum)
--    KFA lama tidak aktif -> gagal kirim. CEK: Lavermin-R diasumsikan insulin aspart
UPDATE satu_sehat_mapping_obat SET obat_code='93018225',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Insulin Aspart 100 U/mL Larutan Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mL',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000298' AND obat_code='93026816';

-- B000000329 Citicolin Injeksi 250mg/2ml
--    lama: 93019781 Citicoline Sodium 125 mg/mL Injeksi (2 mL, Ampul, NEUCITI-250)
--    baru: 93016802 Citicoline Sodium 125 mg/mL Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93016802',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Citicoline Sodium 125 mg/mL Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000329' AND obat_code='93019781';

-- B000000336 Furosemide Injeksi 10mgl/ml
--    lama: 93001224 Furosemide 10 mg/mL Injeksi (DEXA MEDICA)
--    baru: 93017731 Furosemide 10 mg/mL Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93017731',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Furosemide 10 mg/mL Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000336' AND obat_code='93001224';

-- B000000371 LEXACORT TABLET 5MG
--    lama: 93008487 Prednisone 5 mg Tablet (LEXACORT, STRIP)
--    baru: 93017215 Prednisone 5 mg Tablet (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93017215',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Prednisone 5 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000371' AND obat_code='93008487';

-- B000000398 LOPERAMIDE 2MG
--    lama: 93001424 Loperamide 2 mg Tablet (tidak dipakai) (PRIMODIAR)
--    baru: 93018564 Loperamide Hydrochloride 2 mg Tablet (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018564',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Loperamide Hydrochloride 2 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000398' AND obat_code='93001424';

-- B000000426 levofloxacin 500mg/100ml INFUS
--    lama: 93004798 Levofloxacin Hemihydrate 500 mg/100 mL Infus (tidak dipakai) (EVOFION)
--    baru: 93018445 Levofloxacin Hemihydrate 5 mg/mL Infus (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018445',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Levofloxacin Hemihydrate 5 mg/mL Infus (Umum)',form_code='BS035',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Infus',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000426' AND obat_code='93004798';

-- B000000441 METOCLOPRAMIDE INJ 10mg/ml
--    lama: 93001385 Metoclopramide Hydrochloride Monohydrate 5 mg/mL Injeksi (IPHA LABORATORIES)
--    baru: 93018773 Metoclopramide Hydrochloride Monohydrate 5 mg/mL Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018773',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Metoclopramide Hydrochloride Monohydrate 5 mg/mL Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='INJ',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000441' AND obat_code='93001385';

-- B000000455 WATER PRO INJEKSI 10 ML
--    lama: 93024894 Water Pro Injection 10 mL Injeksi (MEPROFARM)
--    baru: 93001684 Water for Injection (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93001684',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Water for Injection (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='1',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000455' AND obat_code='93024894';

-- B000000459 Metamizole Injeksi 500mg/ml
--    lama: 93021650 Metamizole Sodium 500 mg/mL Larutan Injeksi (10 mL, METAMIDON)
--    baru: 93018665 Metamizole Sodium 500 mg/mL Larutan Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018665',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Metamizole Sodium 500 mg/mL Larutan Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000459' AND obat_code='93021650';

-- B000000464 Metoclopramide Injeksi 5mg/ml
--    lama: 93001385 Metoclopramide Hydrochloride Monohydrate 5 mg/mL Injeksi (IPHA LABORATORIES)
--    baru: 93018773 Metoclopramide Hydrochloride Monohydrate 5 mg/mL Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018773',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Metoclopramide Hydrochloride Monohydrate 5 mg/mL Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000464' AND obat_code='93001385';

-- B000000500 METRONIDAZOLE INF 500mg/100ml
--    lama: 93000500 Metronidazole 500 mg/100 mL Infus (100 mL, DARYA-VARIA LABORATORIA (TIDAK DIPAKAI))
--    baru: 93018921 Metronidazole 500 mg/100 mL Infus (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018921',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Metronidazole 500 mg/100 mL Infus (Umum)',form_code='BS035',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Infus',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='IVSOLN',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000500' AND obat_code='93000500';

-- B000000532 COTRIMIXAZOLE 480MG
--    lama: 93002599 Sulfametoksazol 400 mg / Trimetoprim 80 mg Tablet
--    baru: 93017643 Sulfametoksazol 400 mg / Trimetoprim 80 mg Tablet (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93017643',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Sulfametoksazol 400 mg / Trimetoprim 80 mg Tablet (Umum)',form_code='BS066',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000532' AND obat_code='93002599';

-- B000000573 BETAMETHASONE VALERATE 0,1% SALEP
--    lama: 93003752 Betamethasone Valerate 1 mg/g Krim (MORVALE)
--    baru: 93019327 Betamethasone Valerate 1 mg/g Krim (MORVALE)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93019327',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Betamethasone Valerate 1 mg/g Krim (MORVALE)',form_code='BS030',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Krim',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='g',denominator_system='http://unitsofmeasure.org',route_code='D',route_system='http://www.whocc.no/atc',route_display='Dermal' WHERE kode_brng='B000000573' AND obat_code='93003752';

-- B000000594 VeroRab 0,5 mL
--    lama: 93001589 Vaksin Lyssavirus rabies Wistar Strain Pm-1503-3M 3,25 IU Serbuk Injeksi (VERORAB)
--    baru: 93023058 Vaksin Lyssavirus rabies Wistar Strain Pm-1503-3M 3,25 IU Serbuk Injeksi (1, VERORAB)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93023058',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Vaksin Lyssavirus rabies Wistar Strain Pm-1503-3M 3,25 IU Serbuk Injeksi (1, VERORAB)',form_code='BS049',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi',numerator_code='mL',numerator_system='http://unitsofmeasure.org',denominator_code='PWDP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000594' AND obat_code='93001589';

-- B000000599 SANBE KIDS EMULSION SYR 200ML
--    lama: 93005924 Sodium Feredetat (Iron Elemen) 15 mg/ Vitamin B1 1 mg/ Vitamin B2 1 mg/ Vitamin B6 1.5 mg/
--    baru: 93022694 Sodium Feredetat (Iron Elemen) 15 mg/ Vitamin B1 1 mg/ Vitamin B2 1 mg/ Vitamin B6 1.5 mg/ Vitamin B3 15 mg/ Vitamin B7 0.3 mg (BIOSANBE KIDS)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93022694',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Sodium Feredetat (Iron Elemen) 15 mg/ Vitamin B1 1 mg/ Vitamin B2 1 mg/ Vitamin B6 1.5 mg/ Vitamin B3 15 mg/ Vitamin B7 0.3 mg (BIOSANBE KIDS)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='SYRUP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000599' AND obat_code='93005924';

-- B000000600 VOSEDON SIRUP
--    lama: 93005939 Domperidone 5 mg/5 mL Sirup (VOSEDON)
--    baru: 93019976 Domperidone 5 mg/5 mL Sirup (VOSEDON)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93019976',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Domperidone 5 mg/5 mL Sirup (VOSEDON)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000600' AND obat_code='93005939';

-- B000000601 BICORSAN SIRUP
--    lama: 93007490 Procaterol Hydrochloride Hemihydrate 5 mcg / mL (tidak dipakai) (BICORSAN)
--    baru: 93022829 Procaterol Hydrochloride Hemihydrate 25 mcg/5 mL Sirup (BICORSAN)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93022829',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Procaterol Hydrochloride Hemihydrate 25 mcg/5 mL Sirup (BICORSAN)',form_code='BS055',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Sirup',numerator_code='mcg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000601' AND obat_code='93007490';

-- B000000608 VERORAB RABIES VACCINE
--    lama: 93001589 Vaksin Lyssavirus rabies Wistar Strain Pm-1503-3M 3,25 IU Serbuk Injeksi (VERORAB)
--    baru: 93023058 Vaksin Lyssavirus rabies Wistar Strain Pm-1503-3M 3,25 IU Serbuk Injeksi (1, VERORAB)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93023058',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Vaksin Lyssavirus rabies Wistar Strain Pm-1503-3M 3,25 IU Serbuk Injeksi (1, VERORAB)',form_code='BS049',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi',numerator_code='mL',numerator_system='http://unitsofmeasure.org',denominator_code='vial',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000608' AND obat_code='93001589';

-- B000000610 metamizole inj1000mg/2ml
--    lama: 93021650 Metamizole Sodium 500 mg/mL Larutan Injeksi (10 mL, METAMIDON)
--    baru: 93018665 Metamizole Sodium 500 mg/mL Larutan Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018665',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Metamizole Sodium 500 mg/mL Larutan Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='INJ',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000610' AND obat_code='93021650';

-- B000000612 Chiro Rab 1mL  (Rabies Vaksin)
--    lama: 93003763 Vaksin Lyssavirus rabies Strain Flury LEP Inactivated NLT 2,5 IU Serbuk Injeksi (CHIRORAB)
--    baru: 93022865 Vaksin Lyssavirus rabies Strain Flury LEP Inactivated NLT 2,5 IU Serbuk Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93022865',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Vaksin Lyssavirus rabies Strain Flury LEP Inactivated NLT 2,5 IU Serbuk Injeksi (Umum)',form_code='BS049',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi',numerator_code='mL',numerator_system='http://unitsofmeasure.org',denominator_code='PWDP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000612' AND obat_code='93003763';

-- B000000636 Erladerm-n Cream
--    lama: 93010269 Betamethasone Valerate 1 mg/g Krim (5 g, ERLADERM)
--    baru: 93021968 Betamethasone Valerate 1 mg/g Krim (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93021968',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Betamethasone Valerate 1 mg/g Krim (Umum)',form_code='BS030',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Krim',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='g',denominator_system='http://unitsofmeasure.org',route_code='D',route_system='http://www.whocc.no/atc',route_display='Dermal' WHERE kode_brng='B000000636' AND obat_code='93010269';

-- B000000653 Pumpitor Kapsul 20 mg
--    lama: 93005571 Omeprazole 20 mg Kapsul (PUMPITOR)
--    baru: 93018702 Omeprazole 20 mg Kapsul (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93018702',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Omeprazole 20 mg Kapsul (Umum)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000653' AND obat_code='93005571';

-- B000000668 L-ACYS Kapsul 200 mg
--    lama: 93014749 Acetylcysteine 200 mg Kapsul (L-ACYS)
--    baru: 93024268 Acetylcysteine 200 mg Kapsul (L-ACYS)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93024268',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Acetylcysteine 200 mg Kapsul (L-ACYS)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000668' AND obat_code='93014749';

-- B000000670 Tiriz  kaplet
--    lama: 93019778 Cetirizine Hydrochloride 10 mg Kaplet Salut Selaput (TIRIZ)
--    baru: 93016084 Cetirizine Hydrochloride 10 mg Tablet Salut Selaput (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93016084',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Cetirizine Hydrochloride 10 mg Tablet Salut Selaput (Umum)',form_code='BS077',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Tablet Salut Selaput',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='TAB',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000670' AND obat_code='93019778';

-- B000000739 FLUCONAZOLE CAPS 150 MG
--    lama: 93001166 Fluconazole 150 mg Kapsul (KIMIA FARMA Tbk. (Tidak Dipakai))
--    baru: 93017602 Fluconazole 150 mg Kapsul (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93017602',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Fluconazole 150 mg Kapsul (Umum)',form_code='BS019',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Kapsul',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='CAP',denominator_system='http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm',route_code='O',route_system='http://www.whocc.no/atc',route_display='Oral' WHERE kode_brng='B000000739' AND obat_code='93001166';

-- B000000782 Rabbies Vaccine (SPEED) VERO CELL
--    lama: 93002539 Vaksin Varicella Oka-Merck Strain Live Attenuated 3,3 Log PFU/0,5 mL Serbuk Injeksi (Varic
--    baru: 93020790 Vaksin Lyssavirus rabies Pitman-Moore Strain 3218-VERO 2,5 IU Serbuk Injeksi Liofilisasi (Umum)
--    KFA lama = vaksin varicella (salah). CEK: vaksin rabies sel Vero diasumsikan galur Pitman-Moore
UPDATE satu_sehat_mapping_obat SET obat_code='93020790',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Vaksin Lyssavirus rabies Pitman-Moore Strain 3218-VERO 2,5 IU Serbuk Injeksi Liofilisasi (Umum)',form_code='BS050',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Serbuk Injeksi Liofilisasi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='vial',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000782' AND obat_code='93002539';

-- B000000797 Recofol N Injeksi 10 mg/mL
--    lama: 93005698 Propofol 10 mg/mL Injeksi (RECOFOL N)
--    baru: 93013417 Propofol 10 mg/mL Injeksi (Umum)
--    KFA lama tidak aktif
UPDATE satu_sehat_mapping_obat SET obat_code='93013417',obat_system='http://sys-ids.kemkes.go.id/kfa',obat_display='Propofol 10 mg/mL Injeksi (Umum)',form_code='BS034',form_system='http://terminology.kemkes.go.id/CodeSystem/medication-form',form_display='Larutan Injeksi',numerator_code='mg',numerator_system='http://unitsofmeasure.org',denominator_code='mL',denominator_system='http://unitsofmeasure.org',route_code='P',route_system='http://www.whocc.no/atc',route_display='Parenteral' WHERE kode_brng='B000000797' AND obat_code='93005698';

-- B000000256 Alkohol 70% 1L  (sekarang: 83006789 Antiseptika Liquid (20 L, Alkohol 70%, MEDIKA))  -- Alkohol 70% (antiseptik): KFA lama tidak aktif, tak ada pengganti aktif
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000256' AND obat_code='83006789';

-- B000000554 TETAGAM 1 ML (250 IU)  (sekarang: 93000722 Immunoglobulin Human Anti-Tetanus 250 IU/mL Injeksi (TETAGAM P))  -- Tetagam: KFA lama tidak aktif, tak ada pengganti aktif di KFA lokal
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000554' AND obat_code='93000722';

-- B000000745 L-BIO BOTOL  (sekarang: 93014561 Perindopril Arginine 5 mg Tablet Salut Selaput (BIOPREXUM, DUS, 1 BOTOL PLASTIK @ 30 TABLE)  -- L-BIO dipetakan ke Perindopril (salah), L-Bio tidak ada di KFA lokal
DELETE FROM satu_sehat_mapping_obat WHERE kode_brng='B000000745' AND obat_code='93014561';

COMMIT;

-- Cek hasil (obat yang diperbaiki & sudah punya id Medication -> perlu "Update"):
-- SELECT m.kode_brng,d.nama_brng,m.obat_code,m.obat_display,s.id_medication
--   FROM satu_sehat_mapping_obat m JOIN databarang d USING(kode_brng)
--   LEFT JOIN satu_sehat_medication s USING(kode_brng)
--  WHERE m.kode_brng IN ('B000000017','B000000018','B000000019','B000000035','B000000045','B000000053','B000000092','B000000115','B000000139','B000000148','B000000167','B000000179','B000000269','B000000282','B000000286','B000000298','B000000329','B000000336','B000000371','B000000398','B000000426','B000000441','B000000455','B000000459','B000000464','B000000500','B000000532','B000000573','B000000594','B000000599','B000000600','B000000601','B000000608','B000000610','B000000612','B000000636','B000000653','B000000668','B000000670','B000000739','B000000782','B000000797','B000000256','B000000554','B000000745','B000000008','B000000012','B000000026','B000000046','B000000052','B000000072','B000000074','B000000082','B000000084','B000000085','B000000094','B000000112','B000000116','B000000117','B000000118','B000000122','B000000123','B000000126','B000000128','B000000129','B000000134','B000000136','B000000141','B000000149','B000000152','B000000155','B000000156','B000000157','B000000158','B000000159','B000000169','B000000171','B000000180','B000000184','B000000207','B000000260','B000000261','B000000264','B000000268','B000000275','B000000288','B000000335','B000000359','B000000376','B000000403','B000000412','B000000413','B000000420','B000000440','B000000444','B000000453','B000000462','B000000497','B000000516','B000000518','B000000523','B000000556','B000000577','B000000595','B000000596','B000000616','B000000628','B000000633','B000000641','B000000648','B000000696','B000000702','B000000704','B000000713','B000000723','B000000725','B000000729','B000000735','B000000737','B000000754','B000000756','B000000795','B000000205','B000000512','B000000515','B000000203','B000000741','B000000751','B000000243','B000000257','B000000796','B000000108','B000000110','B000000111','B000000551','B000000240','B000000246','B000000250','B000000251','B000000273','B000000308','B000000321','B000000322','B000000323','B000000324','B000000326','B000000327','B000000418','B000000422','B000000423','B000000424','B000000435','B000000436','B000000471','B000000472','B000000473','B000000489','B000000496','B000000498','B000000499','B000000525','B000000528','B000000539','B000000542','B000000543','B000000546','B000000550','B000000584','B000000614','B000000626','B000000719','B000000731');
