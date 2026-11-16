/*
 Seed data dasar untuk tabel `loinc`, kategori RAD.

 Sumber: daftar kode yang sudah dipakai kamus kata kunci lokal di
 bridging/SatuSehatMapingRadiologiCustom.java (method getRadiologiMappings()).
 Bukan daftar resmi/lengkap dari LOINC.org — hanya ~50 kode radiologi yang
 paling umum dipakai RS di Indonesia, supaya fitur "Auto Map"/"Map Online"/
 "Update" punya sesuatu untuk dicocokkan sambil menunggu impor data LOINC
 resmi yang lebih lengkap.

 Jalankan SETELAH loinc.sql (butuh tabel `loinc` sudah ada).
*/

INSERT IGNORE INTO `loinc` (`code`, `code_system`, `display`, `nama_pemeriksaan`, `kategori`) VALUES
('36643-5','http://loinc.org','XR Chest 2 views','','RAD'),
('36004-9','http://loinc.org','XR Cervical spine AP and Lateral','','RAD'),
('36089-0','http://loinc.org','XR Thoracic spine AP and Lateral','','RAD'),
('36022-1','http://loinc.org','XR Lumbar spine AP and Lateral','','RAD'),
('36090-8','http://loinc.org','XR Sacrum and Coccyx','','RAD'),
('36645-0','http://loinc.org','XR Skull AP','','RAD'),
('36019-7','http://loinc.org','XR Sinuses','','RAD'),
('36017-1','http://loinc.org','XR Mastoids','','RAD'),
('36023-9','http://loinc.org','XR Temporomandibular joint','','RAD'),
('36016-3','http://loinc.org','XR Nasal bones','','RAD'),
('36020-5','http://loinc.org','XR Shoulder','','RAD'),
('24618-1','http://loinc.org','XR Clavicle','','RAD'),
('36009-8','http://loinc.org','XR Humerus','','RAD'),
('36005-6','http://loinc.org','XR Elbow','','RAD'),
('36003-1','http://loinc.org','XR Forearm','','RAD'),
('36054-4','http://loinc.org','XR Wrist','','RAD'),
('36007-2','http://loinc.org','XR Hand','','RAD'),
('36026-2','http://loinc.org','XR Upper extremity','','RAD'),
('36014-8','http://loinc.org','XR Pelvis','','RAD'),
('36006-4','http://loinc.org','XR Femur','','RAD'),
('36011-4','http://loinc.org','XR Knee','','RAD'),
('36012-2','http://loinc.org','XR Tibia and fibula','','RAD'),
('36002-3','http://loinc.org','XR Ankle','','RAD'),
('36008-0','http://loinc.org','XR Foot','','RAD'),
('36013-0','http://loinc.org','XR Lower extremity','','RAD'),
('36293-9','http://loinc.org','XR Abdomen 3 Views','','RAD'),
('24581-1','http://loinc.org','XR Colon double contrast Barium enema','','RAD'),
('24570-4','http://loinc.org','XR Upper GI tract','','RAD'),
('24573-8','http://loinc.org','XR Small bowel','','RAD'),
('24596-9','http://loinc.org','XR Bladder','','RAD'),
('24597-7','http://loinc.org','XR Urethra','','RAD'),
('24600-9','http://loinc.org','XR Kidney','','RAD'),
('24593-6','http://loinc.org','XR Fistula','','RAD'),
('24605-8','http://loinc.org','XR Uterus and fallopian tube','','RAD'),
('24604-1','http://loinc.org','XR Bile duct and pancreatic duct','','RAD'),
('24606-6','http://loinc.org','MG Breast Screening','','RAD'),
('24647-0','http://loinc.org','XR Hand for bone age','','RAD'),
('24648-8','http://loinc.org','XR Skeleton Survey','','RAD'),
('36642-7','http://loinc.org','XR Spine scoliosis','','RAD'),
('26452-9','http://loinc.org','XR Dental panoramic','','RAD'),
('24725-4','http://loinc.org','CT Head','','RAD'),
('24735-3','http://loinc.org','CT Nasopharynx and Neck','','RAD'),
('24736-1','http://loinc.org','CT Sinuses','','RAD'),
('24734-6','http://loinc.org','CT Orbit','','RAD'),
('24740-3','http://loinc.org','CT Neck','','RAD'),
('24627-2','http://loinc.org','CT Chest','','RAD'),
('24609-1','http://loinc.org','CT Pelvis','','RAD'),
('24775-9','http://loinc.org','CT Shoulder','','RAD'),
('24769-2','http://loinc.org','CT Spine','','RAD'),
('24728-8','http://loinc.org','CT Spine Myelography','','RAD'),
('79065-1','http://loinc.org','CT Colon','','RAD'),
('24610-9','http://loinc.org','CT Angiogram','','RAD'),
('24558-9','http://loinc.org','US Abdomen','','RAD'),
('76700-5','http://loinc.org','US Pelvis','','RAD'),
('24660-5','http://loinc.org','US Thyroid','','RAD'),
('24584-5','http://loinc.org','US Head','','RAD'),
('24656-3','http://loinc.org','US Scrotum','','RAD'),
('24697-7','http://loinc.org','US Musculoskeletal','','RAD'),
('24701-7','http://loinc.org','US Doppler','','RAD');
