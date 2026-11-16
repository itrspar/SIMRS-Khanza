-- =====================================================================
--  MASTER DIET + PEMETAAN SNOMED CT UNTUK SATUSEHAT NutritionOrder
--  Versi bagi-pakai untuk rumah sakit lain (SIMRS Khanza)
--
--  Dipakai oleh:
--    src/bridging/SatuSehatMapingDiet.java           (form pengisian pemetaan)
--    src/bridging/SatuSehatKirimNutritionOrder.java  (mengisi oralDiet.type)
--
--  ISI BERKAS
--    BAGIAN 1  Tabel satu_sehat_mapping_diet
--    BAGIAN 2  Master jenis diet standar          (OPSIONAL, lihat catatan)
--    BAGIAN 3  Pemetaan diet -> SNOMED berdasarkan NAMA diet
--
--  CATATAN PENTING
--    * Berkas ini TIDAK menyentuh tabel `snomed`. Tombol "Cari SNOMED" di
--      form Mapping Diet memakai SatuSehatReferensiSnomed (baca file
--      cache/snomed.iyem, sama seperti Mapping Radiologi/Lab non-custom),
--      bukan tabel `snomed`. Jadi tidak ada tabel baru yang perlu dibuat
--      selain satu_sehat_mapping_diet.
--    * Bagian 3 mencocokkan berdasarkan NAMA diet, bukan kode. Kode diet
--      (D01, D02, ...) berbeda artinya di tiap RS, jadi mencocokkan kode
--      justru berbahaya. Yang namanya cocok akan dipetakan, sisanya dibiarkan.
--    * Bagian 2 memakai INSERT IGNORE sehingga TIDAK menimpa master diet
--      yang sudah ada. Lewati bagian ini bila master diet Anda sudah rapi.
--    * Semua kode SNOMED diambil dari kamus SNOMED resmi, bukan karangan.
--      Tekstur makanan memakai kerangka IDDSI (International Dysphagia
--      Diet Standardisation Initiative), diet terapeutik memakai konsep
--      diet SNOMED.
--    * Jalankan sekali; aman diulang (idempoten).
--
--  Setelah dijalankan, periksa hasilnya lewat menu Mapping Diet Satu Sehat.
-- =====================================================================


-- ---------------------------------------------------------------------
-- BAGIAN 1 : Tabel pemetaan
--   Catatan: charset dibuat mengikuti tabel `diet` supaya foreign key
--   tidak ditolak (errno 150) di database yang memakai charset berbeda.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `satu_sehat_mapping_diet` (
  `kd_diet` varchar(3) NOT NULL,
  `snomed_code` varchar(20) NOT NULL DEFAULT '',
  `snomed_display` varchar(500) NOT NULL DEFAULT '',
  PRIMARY KEY (`kd_diet`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


-- ---------------------------------------------------------------------
-- BAGIAN 2 : Master jenis diet standar (OPSIONAL)
--   INSERT IGNORE -> tidak menimpa master diet yang sudah ada.
--   Lewati bagian ini bila master diet Anda sudah lengkap dan rapi.
--   Kode DS.. sengaja dipakai agar tidak bentrok dengan kode D01, D02, ...
--   yang umum dipakai RS.
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `diet` (`kd_diet`,`nama_diet`) VALUES
 ('DS1','MB'),          -- Makanan Biasa
 ('DS2','ML'),          -- Makanan Lunak
 ('DS3','MS'),          -- Makanan Saring
 ('DS4','MC'),          -- Makanan Cair
 ('DS5','TIM'),         -- Nasi Tim
 ('DS6','BUBUR'),       -- Bubur Nasi
 ('DS7','BUBUR SARING'),
 ('DS8','BUBUR SUMSUM'),
 ('DS9','SUSU'),
 ('DSA','MB RG'),       -- Rendah Garam
 ('DSB','MB DM'),       -- Diabetes
 ('DSC','MB RS'),       -- Rendah Sisa
 ('DSD','MB TKTP'),     -- Tinggi Kalori Tinggi Protein
 ('DSE','MB CKD'),      -- Ginjal
 ('DSF','ML RG'),
 ('DSG','ML DM'),
 ('DSH','ML TKTP'),
 ('DSI','ML CKD'),
 ('DSJ','MB RENDAH LEMAK'),
 ('DSK','MB RENDAH PURIN');


-- ---------------------------------------------------------------------
-- BAGIAN 3 : Pemetaan diet -> SNOMED, dicocokkan berdasarkan NAMA diet
--   Nama dibandingkan tanpa memperhatikan huruf besar/kecil dan spasi
--   berlebih. Nama yang tidak ada di daftar dibiarkan tidak dipetakan.
-- ---------------------------------------------------------------------
DROP TEMPORARY TABLE IF EXISTS `_map_nama_diet`;
CREATE TEMPORARY TABLE `_map_nama_diet` (
  `nama` varchar(60) NOT NULL,
  `code` varchar(20) NOT NULL,
  `display` varchar(500) NOT NULL,
  PRIMARY KEY (`nama`)
) ENGINE=MEMORY DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

INSERT INTO `_map_nama_diet` VALUES
-- ---- TEKSTUR (IDDSI) ----
 ('MB','1255826006','International Dysphagia Diet Standardisation Initiative Framework - Regular Level 7 food'),
 ('MAKANAN BIASA','1255826006','International Dysphagia Diet Standardisation Initiative Framework - Regular Level 7 food'),
 ('NASI BIASA','1255826006','International Dysphagia Diet Standardisation Initiative Framework - Regular Level 7 food'),
 ('NB','1255826006','International Dysphagia Diet Standardisation Initiative Framework - Regular Level 7 food'),
 ('BIASA','1255826006','International Dysphagia Diet Standardisation Initiative Framework - Regular Level 7 food'),
 ('ML','1255829004','International Dysphagia Diet Standardisation Initiative Framework - Soft and Bite Sized Level 6 food'),
 ('MAKANAN LUNAK','1255829004','International Dysphagia Diet Standardisation Initiative Framework - Soft and Bite Sized Level 6 food'),
 ('LUNAK','1255829004','International Dysphagia Diet Standardisation Initiative Framework - Soft and Bite Sized Level 6 food'),
 ('TIM','1255823003','International Dysphagia Diet Standardisation Initiative Framework - Minced and Moist Level 5 food'),
 ('NASI TIM','1255823003','International Dysphagia Diet Standardisation Initiative Framework - Minced and Moist Level 5 food'),
 ('N TIM','1255823003','International Dysphagia Diet Standardisation Initiative Framework - Minced and Moist Level 5 food'),
 ('B.TIM','1255823003','International Dysphagia Diet Standardisation Initiative Framework - Minced and Moist Level 5 food'),
 ('BUBUR TIM','1255823003','International Dysphagia Diet Standardisation Initiative Framework - Minced and Moist Level 5 food'),
 ('BUBUR','1255825005','International Dysphagia Diet Standardisation Initiative Framework - Pureed Level 4 food'),
 ('BUBUR NASI','1255825005','International Dysphagia Diet Standardisation Initiative Framework - Pureed Level 4 food'),
 ('BUBUR SARING','1255825005','International Dysphagia Diet Standardisation Initiative Framework - Pureed Level 4 food'),
 ('B.SARING','1255825005','International Dysphagia Diet Standardisation Initiative Framework - Pureed Level 4 food'),
 ('MS','1255825005','International Dysphagia Diet Standardisation Initiative Framework - Pureed Level 4 food'),
 ('MAKANAN SARING','1255825005','International Dysphagia Diet Standardisation Initiative Framework - Pureed Level 4 food'),
 ('BUBUR SUMSUM','1255821001','International Dysphagia Diet Standardisation Initiative Framework - Liquidized Level 3 food'),
 ('B.SUMSUM','1255821001','International Dysphagia Diet Standardisation Initiative Framework - Liquidized Level 3 food'),
 ('MC','435751000124101','Full liquid diet'),
 ('MAKANAN CAIR','435751000124101','Full liquid diet'),
 ('SUSU','435751000124101','Full liquid diet'),
 ('CAIR JERNIH','435741000124103','Clear liquid diet'),
-- ---- TERAPEUTIK ----
 ('RG','437421000124105','Decreased sodium diet'),
 ('RENDAH GARAM','437421000124105','Decreased sodium diet'),
 ('MB RG','437421000124105','Decreased sodium diet'),
 ('ML RG','437421000124105','Decreased sodium diet'),
 ('DM','435651000124106','Consistent carbohydrate diet'),
 ('DIABETES','435651000124106','Consistent carbohydrate diet'),
 ('MB DM','435651000124106','Consistent carbohydrate diet'),
 ('ML DM','435651000124106','Consistent carbohydrate diet'),
 ('MB DM RG','435651000124106','Consistent carbohydrate diet'),
 ('DM RG','435651000124106','Consistent carbohydrate diet'),
 ('RS','437001000124107','Decreased fiber diet'),
 ('RENDAH SISA','437001000124107','Decreased fiber diet'),
 ('RENDAH SERAT','437001000124107','Decreased fiber diet'),
 ('MB RS','437001000124107','Decreased fiber diet'),
 ('ML RS','437001000124107','Decreased fiber diet'),
 ('CKD','437471000124106','Decreased protein diet'),
 ('RENDAH PROTEIN','437471000124106','Decreased protein diet'),
 ('MB CKD','437471000124106','Decreased protein diet'),
 ('ML CKD','437471000124106','Decreased protein diet'),
 ('MB CKD RG','437471000124106','Decreased protein diet'),
 ('MB RG CKD','437471000124106','Decreased protein diet'),
 ('RENDAH KALIUM','437401000124100','Decreased potassium diet'),
 ('TKTP','437461000124104','Increased protein diet'),
 ('MB TKTP','437461000124104','Increased protein diet'),
 ('ML TKTP','437461000124104','Increased protein diet'),
 ('NM TKTP','437461000124104','Increased protein diet'),
 ('TINGGI PROTEIN','437461000124104','Increased protein diet'),
 ('TINGGI KALORI','436721000124103','Increased energy diet'),
 ('RENDAH LEMAK','436861000124104','Decreased fat diet'),
 ('MB RENDAH LEMAK','436861000124104','Decreased fat diet'),
 ('RENDAH KOLESTEROL','436711000124106','Decreased cholesterol diet'),
 ('RENDAH PURIN','437471000124106','Decreased protein diet'),
 ('MB RENDAH PURIN','437471000124106','Decreased protein diet');

REPLACE INTO `satu_sehat_mapping_diet` (`kd_diet`,`snomed_code`,`snomed_display`)
SELECT d.`kd_diet`, m.`code`, m.`display`
FROM `diet` d
INNER JOIN `_map_nama_diet` m ON upper(trim(d.`nama_diet`)) = m.`nama`;

DROP TEMPORARY TABLE IF EXISTS `_map_nama_diet`;


-- ---------------------------------------------------------------------
-- PERIKSA HASIL : diet mana yang sudah dan belum terpetakan
-- ---------------------------------------------------------------------
-- SELECT d.kd_diet, d.nama_diet,
--        ifnull(m.snomed_code,'(BELUM DIPETAKAN)') AS snomed_code,
--        ifnull(m.snomed_display,'') AS snomed_display
-- FROM diet d LEFT JOIN satu_sehat_mapping_diet m ON m.kd_diet = d.kd_diet
-- ORDER BY (m.snomed_code IS NULL) DESC, d.kd_diet;
