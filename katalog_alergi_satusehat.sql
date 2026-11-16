-- ============================================================
-- Katalog Alergi SATUSEHAT - katalog_alergi_satusehat.sql (v2)
-- Sumber: cache/alergisatusehat.iyem + kode SNOMED yang DIVALIDASI ke cache/snomed.iyem
-- 94 alergen, 43 reaksi tambahan. Aman diulang (INSERT IGNORE).
-- ============================================================

-- CATATAN: kode ATC/WHOCC di satu_sehat_ref_allergy SENGAJA TIDAK dihapus.
-- Record alergi pasien lama (alergi_pasien.allergy_code) yang ber-kode ATC masih
-- perlu baris referensinya supaya tetap tampil di Data Alergi Pasien (query-nya
-- INNER JOIN ke tabel ini). Kode ATC sudah disembunyikan dari PICKER lewat filter
-- system='http://snomed.info/sct' di SatuSehatCariAllergy, jadi tidak bisa dipilih untuk data baru.

-- 2) Alergen (SNOMED) ke satu_sehat_ref_allergy
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('3822002','http://snomed.info/sct','Suxamethonium');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('18536001','http://snomed.info/sct','House dust mite');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('27658006','http://snomed.info/sct','Amoxicillin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('33396006','http://snomed.info/sct','Nickel');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('44027008','http://snomed.info/sct','Seafood');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('48603004','http://snomed.info/sct','Warfarin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('54808007','http://snomed.info/sct','Cobalt');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('56423005','http://snomed.info/sct','Hydrocortisone');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('57126000','http://snomed.info/sct','Sesame seed');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('58281002','http://snomed.info/sct','Gadolinium');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('59037007','http://snomed.info/sct','Vaccine allergy');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('67866001','http://snomed.info/sct','Insulin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('76068006','http://snomed.info/sct','Soybean');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('84163006','http://snomed.info/sct','House dust mite');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('89811004','http://snomed.info/sct','Gluten');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('102261002','http://snomed.info/sct','Strawberry');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('102262009','http://snomed.info/sct','Chocolate');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('102263004','http://snomed.info/sct','Eggs');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('108537001','http://snomed.info/sct','Amlodipine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('109081006','http://snomed.info/sct','Metformin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('111070004','http://snomed.info/sct','Chromium');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('111088007','http://snomed.info/sct','Latex');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('111095003','http://snomed.info/sct','Formaldehyde');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('116154003','http://snomed.info/sct','Blood product');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('116568000','http://snomed.info/sct','Dexamethasone');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('116593003','http://snomed.info/sct','Methylprednisolone');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('116602009','http://snomed.info/sct','Prednisone');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('227037002','http://snomed.info/sct','Fish');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('227183005','http://snomed.info/sct','Milk protein');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('227493005','http://snomed.info/sct','Cashew nut');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('256245006','http://snomed.info/sct','Latex');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('256259004','http://snomed.info/sct','Pollen');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('256277009','http://snomed.info/sct','Grass pollen');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('256349002','http://snomed.info/sct','Soya bean');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('256350002','http://snomed.info/sct','Almond');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('256353000','http://snomed.info/sct','Hazelnut');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('256440004','http://snomed.info/sct','Wasp venom');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('260152009','http://snomed.info/sct','Cat dander');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('260167008','http://snomed.info/sct','Sesame seed');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('264287008','http://snomed.info/sct','Animal dander');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('278840001','http://snomed.info/sct','Shrimp');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('288328004','http://snomed.info/sct','Bee venom');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('363528007','http://snomed.info/sct','Sulfonamide');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372523007','http://snomed.info/sct','Cetirizine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372602008','http://snomed.info/sct','Metronidazole');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372670001','http://snomed.info/sct','Ceftriaxone');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372682005','http://snomed.info/sct','Diphenhydramine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372687004','http://snomed.info/sct','Cephalosporin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372691009','http://snomed.info/sct','Codeine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372735009','http://snomed.info/sct','Vancomycin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372755005','http://snomed.info/sct','Ranitidine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372756006','http://snomed.info/sct','Warfarin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372810006','http://snomed.info/sct','Theophylline');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372840008','http://snomed.info/sct','Ciprofloxacin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372877000','http://snomed.info/sct','Heparin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372894003','http://snomed.info/sct','Carbamazepine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372897005','http://snomed.info/sct','Salbutamol');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('372914003','http://snomed.info/sct','Chlorpheniramine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('373464007','http://snomed.info/sct','Ketamine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('373508009','http://snomed.info/sct','Aminophylline');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('373529000','http://snomed.info/sct','Morphine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('373531009','http://snomed.info/sct','Gelatin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('384977007','http://snomed.info/sct','Paracetamol');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('386845007','http://snomed.info/sct','Gabapentin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('386858008','http://snomed.info/sct','Tramadol');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387105006','http://snomed.info/sct','Chloramphenicol');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387137007','http://snomed.info/sct','Omeprazole');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387150008','http://snomed.info/sct','Bupivacaine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387160004','http://snomed.info/sct','Captopril');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387207008','http://snomed.info/sct','Ibuprofen');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387220006','http://snomed.info/sct','Phenytoin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387222003','http://snomed.info/sct','Carbamazepine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387423006','http://snomed.info/sct','Propofol');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387458008','http://snomed.info/sct','Aspirin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387467008','http://snomed.info/sct','Metformin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387475002','http://snomed.info/sct','Furosemide');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387480006','http://snomed.info/sct','Lidocaine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('387536009','http://snomed.info/sct','Cefixime');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('406455002','http://snomed.info/sct','Peanut');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('412071004','http://snomed.info/sct','Wheat');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('419604006','http://snomed.info/sct','Weed pollen');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('735006003','http://snomed.info/sct','Squid');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('735029006','http://snomed.info/sct','Shellfish');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('735971005','http://snomed.info/sct','Fish');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('736159005','http://snomed.info/sct','Crab');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('736162008','http://snomed.info/sct','Lobster');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('762766007','http://snomed.info/sct','Iodinated contrast medium');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('762952008','http://snomed.info/sct','Peanut');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('764146007','http://snomed.info/sct','Penicillin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('774482009','http://snomed.info/sct','Allopurinol');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('774590006','http://snomed.info/sct','Ampicillin');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('775354007','http://snomed.info/sct','Codeine');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('776287003','http://snomed.info/sct','Ibuprofen');
INSERT IGNORE INTO satu_sehat_ref_allergy (kode,system,display) VALUES ('442571000124108','http://snomed.info/sct','Tree nut');

-- 3) Manifestasi reaksi (SNOMED) ke satu_sehat_ref_allergy_reaction
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('339008','http://snomed.info/sct','Blister');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('3424008','http://snomed.info/sct','Takikardia');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('4386001','http://snomed.info/sct','Bronchospasm');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('7899002','http://snomed.info/sct','Throat tightness');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('20255002','http://snomed.info/sct','Flushing');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('21522001','http://snomed.info/sct','Nyeri perut');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('25064002','http://snomed.info/sct','Nyeri kepala');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('39579001','http://snomed.info/sct','Anaphylaxis');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('44077006','http://snomed.info/sct','Numbness');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('45007003','http://snomed.info/sct','Hipotensi');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('47725002','http://snomed.info/sct','Maculopapular rash');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('49233005','http://snomed.info/sct','Shortness of breath');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('49727002','http://snomed.info/sct','Cough');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('55012006','http://snomed.info/sct','Exfoliative dermatitis');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('56018004','http://snomed.info/sct','Mengi');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('62315008','http://snomed.info/sct','Diare');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('64305001','http://snomed.info/sct','Urticaria');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('65124004','http://snomed.info/sct','Pembengkakan');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('68235000','http://snomed.info/sct','Nasal congestion');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('70407001','http://snomed.info/sct','Stridor');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('70819003','http://snomed.info/sct','Erythema');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('76067001','http://snomed.info/sct','Sneezing');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('80313002','http://snomed.info/sct','Palpitations');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('139559008','http://snomed.info/sct','Watery eyes');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('139684003','http://snomed.info/sct','Rash');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('200919006','http://snomed.info/sct','Toxic epidermal necrolysis');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('267036007','http://snomed.info/sct','Dyspnea');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('271594007','http://snomed.info/sct','Sinkop (pingsan)');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('271807003','http://snomed.info/sct','Ruam kulit');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('278528006','http://snomed.info/sct','Facial swelling');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('367391008','http://snomed.info/sct','Malaise');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('386661006','http://snomed.info/sct','Demam');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('404640003','http://snomed.info/sct','Dizziness');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('418290006','http://snomed.info/sct','Pruritus (gatal)');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('418363000','http://snomed.info/sct','pruritus');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('419045004','http://snomed.info/sct','Loss of consciousness');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('422400008','http://snomed.info/sct','Muntah');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('422587007','http://snomed.info/sct','Mual');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('442672001','http://snomed.info/sct','Swelling');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('473460002','http://snomed.info/sct','Allergic conjunctivitis');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('722192005','http://snomed.info/sct','Localized swelling');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('786837007','http://snomed.info/sct','Tingling');
INSERT IGNORE INTO satu_sehat_ref_allergy_reaction (kode,system,display) VALUES ('846575004','http://snomed.info/sct','Angioedema');
