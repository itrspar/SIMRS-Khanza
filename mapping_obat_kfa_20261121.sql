-- =====================================================================
-- Mapping obat -> KFA SATUSEHAT (satu_sehat_mapping_obat)
-- Dibuat 21 Nov 2026 dari data produksi (hanya SELECT), dicocokkan ke
-- tabel satu_sehat_kfa_terbaru. Belum dijalankan di DB mana pun.
--
-- * INSERT IGNORE: obat yang sudah ada mapping-nya tidak disentuh.
-- * Bagian A (44 obat): cocok merek/kandungan/kekuatan/bentuk.
-- * Bagian B (6 obat): PERIKSA DULU dengan farmasi; hapus baris yang
--   tidak sesuai sebelum dijalankan.
-- * Alkes/BMHP (spuit, kateter, masker, dll.) sengaja TIDAK dimapping:
--   KFA lokal hanya berisi produk farmasi, dan Medication SATUSEHAT
--   memang untuk obat.
-- * Pola kolom (form/numerator/denominator/route) mengikuti mapping
--   yang sudah ada di produksi.
-- =====================================================================

START TRANSACTION;

-- ---------------------------------------------------------------------
-- A. Cocok (44)
-- ---------------------------------------------------------------------
-- B000000210 NACL INFUS 0,9% 500ml (dipakai 664x/6 bln)  ->  KFA 93018186 Sodium Chloride 0,9% Infus (Umum)
--    catatan: NaCl generik (Sanbe tidak ada di KFA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000210','93018186','http://sys-ids.kemkes.go.id/kfa','Sodium Chloride 0,9% Infus (Umum)','BS035','http://terminology.kemkes.go.id/CodeSystem/medication-form','Infus','g','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000706 N-Ace (Acetylsistein) (dipakai 79x/6 bln)  ->  KFA 93013985 Acetylcysteine 200 mg Kapsul (N-ACE)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000706','93013985','http://sys-ids.kemkes.go.id/kfa','Acetylcysteine 200 mg Kapsul (N-ACE)','BS019','http://terminology.kemkes.go.id/CodeSystem/medication-form','Kapsul','mg','http://unitsofmeasure.org','CAP','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000804 Primodiar 2 Mg Tablet (dipakai 34x/6 bln)  ->  KFA 93021693 Loperamide Hydrochloride 2 mg Tablet (PRIMODIAR)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000804','93021693','http://sys-ids.kemkes.go.id/kfa','Loperamide Hydrochloride 2 mg Tablet (PRIMODIAR)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000854 ASAM TRANEXAMAT 50/ml INJEKSI (dipakai 28x/6 bln)  ->  KFA 93017753 Tranexamic Acid 50 mg/mL Injeksi (Umum)
--    catatan: generik (IPHA tidak ada di KFA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000854','93017753','http://sys-ids.kemkes.go.id/kfa','Tranexamic Acid 50 mg/mL Injeksi (Umum)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000675 ASAM TRANEXAMAT 100/ml INJEKSI (dipakai 23x/6 bln)  ->  KFA 93017750 Tranexamic Acid 100 mg/mL Injeksi (Umum)
--    catatan: generik (IPHA tidak ada di KFA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000675','93017750','http://sys-ids.kemkes.go.id/kfa','Tranexamic Acid 100 mg/mL Injeksi (Umum)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000189 ISDN 5 MG TABLET (dipakai 28x/6 bln)  ->  KFA 93007540 Isosorbide Dinitrate 5 mg Tablet Sublingual (YARINDO FARMATAMA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000189','93007540','http://sys-ids.kemkes.go.id/kfa','Isosorbide Dinitrate 5 mg Tablet Sublingual (YARINDO FARMATAMA)','BS078','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet Sublingual','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','SL','http://www.whocc.no/atc','Sublingual');

-- B000000291 Metilergometri Injeksi 0,2MG/ML (dipakai 20x/6 bln)  ->  KFA 93023163 Methylergometrine Maleate 0,2 mg/mL Injeksi (DEXA MEDICA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000291','93023163','http://sys-ids.kemkes.go.id/kfa','Methylergometrine Maleate 0,2 mg/mL Injeksi (DEXA MEDICA)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000803 MEGAZING (dipakai 16x/6 bln)  ->  KFA 93026574 Megazing Tablet Salut Selaput (MEGAZING)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000803','93026574','http://sys-ids.kemkes.go.id/kfa','Megazing Tablet Salut Selaput (MEGAZING)','BS077','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet Salut Selaput','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000833 GASTRIDIN INJEKSI 25mg/ml (dipakai 13x/6 bln)  ->  KFA 93002360 Ranitidine Hydrochloride 25 mg/mL Injeksi (GASTRIDIN)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000833','93002360','http://sys-ids.kemkes.go.id/kfa','Ranitidine Hydrochloride 25 mg/mL Injeksi (GASTRIDIN)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000585 ACYCLOVIR CR 5% (dipakai 7x/6 bln)  ->  KFA 93007009 Aciclovir 50 mg/g Krim (Umum)
--    catatan: generik
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000585','93007009','http://sys-ids.kemkes.go.id/kfa','Aciclovir 50 mg/g Krim (Umum)','BS030','http://terminology.kemkes.go.id/CodeSystem/medication-form','Krim','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000846 METFORMIN HCL XR 500MG (dipakai 7x/6 bln)  ->  KFA 93009137 Metformin Hydrochloride 500 mg Tablet Pelepasan Lambat (Umum)
--    catatan: generik
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000846','93009137','http://sys-ids.kemkes.go.id/kfa','Metformin Hydrochloride 500 mg Tablet Pelepasan Lambat (Umum)','BS071','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet Pelepasan Lambat','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000392 EPEDRINE INJEKSI 50MG/ML (dipakai 6x/6 bln)  ->  KFA 93017439 Ephedrine Hydrochloride 50 mg/mL Injeksi (Umum)
--    catatan: generik (Phapros tidak ada di KFA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000392','93017439','http://sys-ids.kemkes.go.id/kfa','Ephedrine Hydrochloride 50 mg/mL Injeksi (Umum)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000173 ORALIT SASET (dipakai 5x/6 bln)  ->  KFA 93018184 Sodium Chloride 0,52 g / Sodium Citrate Dihydrate 0,58 g / Dextrose Anhydrate 2,70 g / Potassium Chloride 0,30 g Serbuk Oral (Umum)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000173','93018184','http://sys-ids.kemkes.go.id/kfa','Sodium Chloride 0,52 g / Sodium Citrate Dihydrate 0,58 g / Dextrose Anhydrate 2,70 g / Potassium Chloride 0,30 g Serbuk Oral (Umum)','BS047','http://terminology.kemkes.go.id/CodeSystem/medication-form','Serbuk Oral','g','http://unitsofmeasure.org','g','http://unitsofmeasure.org','O','http://www.whocc.no/atc','Oral');

-- B000000843 Ryzodeg Flex touch INSULIN (dipakai 4x/6 bln)  ->  KFA 93001322 Insulin Degludec 70 U / Insulin Aspart 30 U Larutan Injeksi (RYZODEG)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000843','93001322','http://sys-ids.kemkes.go.id/kfa','Insulin Degludec 70 U / Insulin Aspart 30 U Larutan Injeksi (RYZODEG)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','1','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000850 Arkine 2 mg tablet (dipakai 3x/6 bln)  ->  KFA 93019438 Trihexyphenidyl Hydrochloride 2 mg Tablet (ARKINE)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000850','93019438','http://sys-ids.kemkes.go.id/kfa','Trihexyphenidyl Hydrochloride 2 mg Tablet (ARKINE)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000848 BUDESONIDE 0,5MG/ML INHALASI (dipakai 3x/6 bln)  ->  KFA 93000183 Budesonide 0,5 mg/mL Suspensi Inhalasi (PRATAPA NIRMALA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000848','93000183','http://sys-ids.kemkes.go.id/kfa','Budesonide 0,5 mg/mL Suspensi Inhalasi (PRATAPA NIRMALA)','BS097','http://terminology.kemkes.go.id/CodeSystem/medication-form','Suspensi Inhalasi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','Inhal','http://www.whocc.no/atc','Inhalasi (dihirup)');

-- B000000835 DIAGIT TABLET (dipakai 3x/6 bln)  ->  KFA 93001907 Attapulgite 600 mg / Pectin 50 mg Tablet (DIAGIT)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000835','93001907','http://sys-ids.kemkes.go.id/kfa','Attapulgite 600 mg / Pectin 50 mg Tablet (DIAGIT)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000813 ERYSANBE 500 (dipakai 3x/6 bln)  ->  KFA 93006440 Erythromycin Stearate 500 mg Tablet Salut Selaput (ERYSANBE)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000813','93006440','http://sys-ids.kemkes.go.id/kfa','Erythromycin Stearate 500 mg Tablet Salut Selaput (ERYSANBE)','BS077','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet Salut Selaput','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000697 Laxon Sach (dipakai 3x/6 bln)  ->  KFA 93021959 Macrogol 3350 17 g Sachet (LAXON)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000697','93021959','http://sys-ids.kemkes.go.id/kfa','Macrogol 3350 17 g Sachet (LAXON)','BS047','http://terminology.kemkes.go.id/CodeSystem/medication-form','Serbuk Oral','g','http://unitsofmeasure.org','g','http://unitsofmeasure.org','O','http://www.whocc.no/atc','Oral');

-- B000000812 DIGENTA SALEP (dipakai 2x/6 bln)  ->  KFA 93002023 Betamethasone Dipropionate 0,5 mg / Gentamicin Sulfate 1 mg/g Krim (DIGENTA)
--    catatan: KFA bentuk krim
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000812','93002023','http://sys-ids.kemkes.go.id/kfa','Betamethasone Dipropionate 0,5 mg / Gentamicin Sulfate 1 mg/g Krim (DIGENTA)','BS030','http://terminology.kemkes.go.id/CodeSystem/medication-form','Krim','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000845 DIGENTA SALEP 10g (dipakai 1x/6 bln)  ->  KFA 93002023 Betamethasone Dipropionate 0,5 mg / Gentamicin Sulfate 1 mg/g Krim (DIGENTA)
--    catatan: KFA bentuk krim
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000845','93002023','http://sys-ids.kemkes.go.id/kfa','Betamethasone Dipropionate 0,5 mg / Gentamicin Sulfate 1 mg/g Krim (DIGENTA)','BS030','http://terminology.kemkes.go.id/CodeSystem/medication-form','Krim','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000810 Erlamycetin (Chloramphenicol tetes telinga 1%) (dipakai 2x/6 bln)  ->  KFA 93007986 Chloramphenicol 10 mg/mL Tetes Telinga (ERLAMYCETIN)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000810','93007986','http://sys-ids.kemkes.go.id/kfa','Chloramphenicol 10 mg/mL Tetes Telinga (ERLAMYCETIN)','BS086','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tetes Telinga','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','T','http://www.whocc.no/atc','Topikal');

-- B000000840 Erlamycetin (Chloramphenicol tetes mata ) (dipakai 0x/6 bln)  ->  KFA 93008275 Chloramphenicol 5 mg/mL Tetes Mata (ERLAMYCETIN)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000840','93008275','http://sys-ids.kemkes.go.id/kfa','Chloramphenicol 5 mg/mL Tetes Mata (ERLAMYCETIN)','BS084','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tetes Mata','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','T','http://www.whocc.no/atc','Topikal');

-- B000000837 Mefurosan cr (dipakai 2x/6 bln)  ->  KFA 93006300 Mometasone Furoate 1 mg/g Krim (10 g, MEFUROSAN)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000837','93006300','http://sys-ids.kemkes.go.id/kfa','Mometasone Furoate 1 mg/g Krim (10 g, MEFUROSAN)','BS030','http://terminology.kemkes.go.id/CodeSystem/medication-form','Krim','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000834 PANTOPUMP  TABLET 40mg (dipakai 2x/6 bln)  ->  KFA 93002308 Pantoprazole Sodium 40 mg Tablet Salut Enterik (PANTOPUMP)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000834','93002308','http://sys-ids.kemkes.go.id/kfa','Pantoprazole Sodium 40 mg Tablet Salut Enterik (PANTOPUMP)','BS076','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet Salut Enterik','mg','http://unitsofmeasure.org','ENTAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000855 PANTOPUMP INJEKSI (dipakai 0x/6 bln)  ->  KFA 93002311 Pantoprazole Sodium Sesquihydrate 40 mg Serbuk Injeksi Liofilisasi (PANTOPUMP)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000855','93002311','http://sys-ids.kemkes.go.id/kfa','Pantoprazole Sodium Sesquihydrate 40 mg Serbuk Injeksi Liofilisasi (PANTOPUMP)','BS049','http://terminology.kemkes.go.id/CodeSystem/medication-form','Serbuk Injeksi','mg','http://unitsofmeasure.org','vial','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000832 DOHIXAT 100MG (dipakai 1x/6 bln)  ->  KFA 93009374 Doxycycline Hyclate 100 mg Kapsul (DOHIXAT)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000832','93009374','http://sys-ids.kemkes.go.id/kfa','Doxycycline Hyclate 100 mg Kapsul (DOHIXAT)','BS019','http://terminology.kemkes.go.id/CodeSystem/medication-form','Kapsul','mg','http://unitsofmeasure.org','CAP','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000844 INERSON SALEP 15g (dipakai 1x/6 bln)  ->  KFA 93002042 Desoximetasone 0,25% Salep (INERSON)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000844','93002042','http://sys-ids.kemkes.go.id/kfa','Desoximetasone 0,25% Salep (INERSON)','BS042','http://terminology.kemkes.go.id/CodeSystem/medication-form','Salep','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000811 LAPIBION (Thiamin hcl, pyridoxine hcl, Cyanobalamin) (dipakai 1x/6 bln)  ->  KFA 93020035 Thiamine Hydrochloride 100 mg / Pyridoxine Hydrochloride 200 mg / Cyanocobalamin 0,2 mg Tablet Salut Selaput (LAPIBION)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000811','93020035','http://sys-ids.kemkes.go.id/kfa','Thiamine Hydrochloride 100 mg / Pyridoxine Hydrochloride 200 mg / Cyanocobalamin 0,2 mg Tablet Salut Selaput (LAPIBION)','BS023','http://terminology.kemkes.go.id/CodeSystem/medication-form','Kaplet Salut Selaput','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000805 LORATADIN (dipakai 1x/6 bln)  ->  KFA 93007718 Loratadine 10 mg Tablet (HEXPHARM JAYA LABORATORIES)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000805','93007718','http://sys-ids.kemkes.go.id/kfa','Loratadine 10 mg Tablet (HEXPHARM JAYA LABORATORIES)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000839 URESIX TABLET (dipakai 1x/6 bln)  ->  KFA 93021892 Furosemide 40 mg Tablet (STRIP, URESIX)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000839','93021892','http://sys-ids.kemkes.go.id/kfa','Furosemide 40 mg Tablet (STRIP, URESIX)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000847 GASTRIDIN TABLET (dipakai 1x/6 bln)  ->  KFA 93002358 Ranitidine Hydrochloride 150 mg Tablet Salut Selaput (GASTRIDIN)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000847','93002358','http://sys-ids.kemkes.go.id/kfa','Ranitidine Hydrochloride 150 mg Tablet Salut Selaput (GASTRIDIN)','BS077','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet Salut Selaput','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000007 ACYCLOVIR TAB 200mg (dipakai 0x/6 bln)  ->  KFA 93014752 Aciclovir 200 mg Tablet (INDOFARMA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000007','93014752','http://sys-ids.kemkes.go.id/kfa','Aciclovir 200 mg Tablet (INDOFARMA)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000836 Borraginol-n Antihemoroid (dipakai 0x/6 bln)  ->  KFA 93023931 Extract Lithospermi Radix  0,09 mg / Ethyl Aminobenzoat 10 mg / Dibucaine Hydrochloride 0,25 mg / Diphenhydramine Hydrochloride 0,25 mg / Cetrimide 1,25 mg (BORRAGINOL-N)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000836','93023931','http://sys-ids.kemkes.go.id/kfa','Extract Lithospermi Radix  0,09 mg / Ethyl Aminobenzoat 10 mg / Dibucaine Hydrochloride 0,25 mg / Diphenhydramine Hydrochloride 0,25 mg / Cetrimide 1,25 mg (BORRAGINOL-N)','BS042','http://terminology.kemkes.go.id/CodeSystem/medication-form','Salep','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000752 Borraginol-s Antihemoroid (dipakai 0x/6 bln)  ->  KFA 93023932 Extract of Lithospermi Radix 0.1 mg/ Prednisolone 0.5 mg/Lidocaine 7.5 mg/ Ethyl Aminobenzoate 10 mg/ Cetrimide 1.25 mg (BORRAGINOL-S)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000752','93023932','http://sys-ids.kemkes.go.id/kfa','Extract of Lithospermi Radix 0.1 mg/ Prednisolone 0.5 mg/Lidocaine 7.5 mg/ Ethyl Aminobenzoate 10 mg/ Cetrimide 1.25 mg (BORRAGINOL-S)','BS042','http://terminology.kemkes.go.id/CodeSystem/medication-form','Salep','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000342 COLCHISINE (dipakai 0x/6 bln)  ->  KFA 93019787 Colchicine 500 mcg Tablet (LAPI LABORATORIES)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000342','93019787','http://sys-ids.kemkes.go.id/kfa','Colchicine 500 mcg Tablet (LAPI LABORATORIES)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mcg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000856 FLUNARIZIN 10 MG (dipakai 0x/6 bln)  ->  KFA 93022191 Flunarizine 10 mg Tablet (NULAB PHARMACEUTICAL INDONESIA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000856','93022191','http://sys-ids.kemkes.go.id/kfa','Flunarizine 10 mg Tablet (NULAB PHARMACEUTICAL INDONESIA)','BS066','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tablet','mg','http://unitsofmeasure.org','TAB','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000199 INDUKSIN INJ (dipakai 0x/6 bln)  ->  KFA 93008863 Oxytocin 10 IU/mL Injeksi (Umum)
--    catatan: generik oksitosin 10 IU/mL
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000199','93008863','http://sys-ids.kemkes.go.id/kfa','Oxytocin 10 IU/mL Injeksi (Umum)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mL','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000849 Meylon 84-B.P 25 ML (dipakai 0x/6 bln)  ->  KFA 93008707 Sodium Bicarbonate 8,4% Injeksi (MEYLON 84-BP)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000849','93008707','http://sys-ids.kemkes.go.id/kfa','Sodium Bicarbonate 8,4% Injeksi (MEYLON 84-BP)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000838 SAGESTAM 40 INJEKSI (dipakai 0x/6 bln)  ->  KFA 93006841 Gentamicin Sulfate 40 mg/mL Injeksi (SAGESTAM)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000838','93006841','http://sys-ids.kemkes.go.id/kfa','Gentamicin Sulfate 40 mg/mL Injeksi (SAGESTAM)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B00000064 SCABICID SALEP 5% (dipakai 0x/6 bln)  ->  KFA 93022878 Permethrin 5% Krim (KIMIA FARMA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B00000064','93022878','http://sys-ids.kemkes.go.id/kfa','Permethrin 5% Krim (KIMIA FARMA)','BS030','http://terminology.kemkes.go.id/CodeSystem/medication-form','Krim','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000522 Texegram Injeksi 1 gram (dipakai 0x/6 bln)  ->  KFA 93004985 Cefotaxime Sodium 1 g Serbuk Injeksi (TAXEGRAM)
--    catatan: KFA: TAXEGRAM
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000522','93004985','http://sys-ids.kemkes.go.id/kfa','Cefotaxime Sodium 1 g Serbuk Injeksi (TAXEGRAM)','BS049','http://terminology.kemkes.go.id/CodeSystem/medication-form','Serbuk Injeksi','mg','http://unitsofmeasure.org','vial','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000521 Vomentraz Injeksi 8mg/4ml (dipakai 0x/6 bln)  ->  KFA 93005650 Ondansetron Hydrochloride 2 mg/mL Injeksi (4 mL, VOMETRAZ)
--    catatan: KFA: VOMETRAZ 4 mL
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000521','93005650','http://sys-ids.kemkes.go.id/kfa','Ondansetron Hydrochloride 2 mg/mL Injeksi (4 mL, VOMETRAZ)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000851 VERONA (Curcuma xanthorriza Rhizoma Extractum Siccum, Silybum marianum Fructus E (dipakai 0x/6 bln)  ->  KFA 93026110 Ekstrak Curcuma zanthorrhiza Rhizome 20 mg / Ekstrak Silybum marianum Fructus 70 mg / Lecithin 100 mg Kapsul (VERONA)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000851','93026110','http://sys-ids.kemkes.go.id/kfa','Ekstrak Curcuma zanthorrhiza Rhizome 20 mg / Ekstrak Silybum marianum Fructus 70 mg / Lecithin 100 mg Kapsul (VERONA)','BS019','http://terminology.kemkes.go.id/CodeSystem/medication-form','Kapsul','mg','http://unitsofmeasure.org','CAP','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- ---------------------------------------------------------------------
-- B. PERLU DICEK FARMASI (6) — hapus yang tidak sesuai
-- ---------------------------------------------------------------------
-- B000000427 ASAM TRANEXAMAT 250/ml INJEKSI (dipakai 16x/6 bln)  ->  KFA 93017753 Tranexamic Acid 50 mg/mL Injeksi (Umum)
--    catatan: nama lokal "250/ml": diasumsikan 250 mg/5 mL = 50 mg/mL
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000427','93017753','http://sys-ids.kemkes.go.id/kfa','Tranexamic Acid 50 mg/mL Injeksi (Umum)','BS034','http://terminology.kemkes.go.id/CodeSystem/medication-form','Larutan Injeksi','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','P','http://www.whocc.no/atc','Parenteral');

-- B000000814 VIP ALBUMIN (dipakai 17x/6 bln)  ->  KFA 93022381 Ekstrak Ophiocephalus striatus Pisces 500 mg Kapsul (Umum)
--    catatan: VIP Albumin = ekstrak ikan gabus 500 mg (generik)
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000814','93022381','http://sys-ids.kemkes.go.id/kfa','Ekstrak Ophiocephalus striatus Pisces 500 mg Kapsul (Umum)','BS019','http://terminology.kemkes.go.id/CodeSystem/medication-form','Kapsul','mg','http://unitsofmeasure.org','CAP','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000603 SANBE-B PLEX DROPS (dipakai 9x/6 bln)  ->  KFA 93023863 Vitamin A 5000 IU / Vitamin D3 400 IU / Vitamin B1 1 mg / Vitamin B2 1.2 mg / Vitamin B6 1 mg / Nicotinamide 10 mg / Dexpanthenol 5 mg / Vitamin C 50 mg Sirup (SAN-B PLEX BABY DROPS)
--    catatan: KFA: SAN-B PLEX BABY DROPS
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000603','93023863','http://sys-ids.kemkes.go.id/kfa','Vitamin A 5000 IU / Vitamin D3 400 IU / Vitamin B1 1 mg / Vitamin B2 1.2 mg / Vitamin B6 1 mg / Nicotinamide 10 mg / Dexpanthenol 5 mg / Vitamin C 50 mg Sirup (SAN-B PLEX BABY DROPS)','BS087','http://terminology.kemkes.go.id/CodeSystem/medication-form','Tetes Oral (Oral Drops)','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','O','http://www.whocc.no/atc','Oral');

-- B000000852 BURNAZIN CREAM 10 GRAM (dipakai 5x/6 bln)  ->  KFA 93019999 Sulfadiazine Silver 1% Krim (BURNAZIN, DARYA-VARIA LABORATORIA TBK, Dus, tube @ 35 g)
--    catatan: KFA hanya tube 35 g / pot 500 g; lokal 10 g
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000852','93019999','http://sys-ids.kemkes.go.id/kfa','Sulfadiazine Silver 1% Krim (BURNAZIN, DARYA-VARIA LABORATORIA TBK, Dus, tube @ 35 g)','BS030','http://terminology.kemkes.go.id/CodeSystem/medication-form','Krim','mg','http://unitsofmeasure.org','g','http://unitsofmeasure.org','D','http://www.whocc.no/atc','Dermal');

-- B000000853 INBION (dipakai 1x/6 bln)  ->  KFA 93022477 Ferrous Gluconate 259 mg / Manganese Sulfate 0,2 mg / Cupric Sulfate 0,2 mg / Ascorbic Acid 50 mg / Folic Acid 0,8 mg / Cyanocobalamin 7,5 mcg Kapsul (DAILYMORE INBION)
--    catatan: KFA: DAILYMORE INBION
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000853','93022477','http://sys-ids.kemkes.go.id/kfa','Ferrous Gluconate 259 mg / Manganese Sulfate 0,2 mg / Cupric Sulfate 0,2 mg / Ascorbic Acid 50 mg / Folic Acid 0,8 mg / Cyanocobalamin 7,5 mcg Kapsul (DAILYMORE INBION)','BS019','http://terminology.kemkes.go.id/CodeSystem/medication-form','Kapsul','mg','http://unitsofmeasure.org','CAP','http://terminology.hl7.org/CodeSystem/v3-orderableDrugForm','O','http://www.whocc.no/atc','Oral');

-- B000000163 YOSIMOX DRY SYR 60 ml (dipakai 0x/6 bln)  ->  KFA 93008563 Amoxicillin Trihydrate 125 mg/5 mL Sirup Kering (YUSIMOX)
--    catatan: KFA: YUSIMOX 125 mg/5 mL; pastikan kekuatan
INSERT IGNORE INTO satu_sehat_mapping_obat VALUES ('B000000163','93008563','http://sys-ids.kemkes.go.id/kfa','Amoxicillin Trihydrate 125 mg/5 mL Sirup Kering (YUSIMOX)','BS056','http://terminology.kemkes.go.id/CodeSystem/medication-form','Sirup Kering','mg','http://unitsofmeasure.org','mL','http://unitsofmeasure.org','O','http://www.whocc.no/atc','Oral');

COMMIT;

-- Cek hasil:
-- SELECT d.kode_brng,d.nama_brng,m.obat_code,m.obat_display
--   FROM databarang d LEFT JOIN satu_sehat_mapping_obat m USING(kode_brng)
--  WHERE d.status='1' AND d.kode_brng IN (
--    'B000000210',
--    'B000000706',
--    'B000000804',
--    'B000000854',
--    'B000000675',
--    'B000000427',
--    'B000000189',
--    'B000000291',
--    'B000000814',
--    'B000000803',
--    'B000000833',
--    'B000000603',
--    'B000000585',
--    'B000000846',
--    'B000000392',
--    'B000000852',
--    'B000000173',
--    'B000000843',
--    'B000000850',
--    'B000000848',
--    'B000000835',
--    'B000000813',
--    'B000000697',
--    'B000000812',
--    'B000000845',
--    'B000000810',
--    'B000000840',
--    'B000000837',
--    'B000000834',
--    'B000000855',
--    'B000000832',
--    'B000000853',
--    'B000000844',
--    'B000000811',
--    'B000000805',
--    'B000000839',
--    'B000000847',
--    'B000000007',
--    'B000000836',
--    'B000000752',
--    'B000000342',
--    'B000000856',
--    'B000000199',
--    'B000000849',
--    'B000000838',
--    'B00000064',
--    'B000000522',
--    'B000000521',
--    'B000000163',
--    'B000000851'
--  );

-- ---------------------------------------------------------------------
-- C. Tidak ditemukan di KFA lokal — cari lewat tombol "Mapping Online"
--    / "Update Online" di menu Mapping Obat, atau tanya farmasi isinya:
--    B000000732 RENAX (Interbat)            B000000063 ONOGATE 500 MG
--    B000000068 ONOIWA                      B000000793 RILLUS (Kalbe)
--    B000000740 Glisodin Caps               B000000809 L-BIO
--    B000000655 Laktafit tablet             B000000062 NORIT
--    B000000107 CURBION SYRUP               B000000350SA SANBERT (NASAL DROP)
--    Gas medik (Oksigen 1-15 LPM, tabung): bisa ke KFA 93018902
--    "Oxygen 95% Gas (Umum)" bila memang mau dikirim — belum dibuatkan.
-- ---------------------------------------------------------------------
