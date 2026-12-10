-- [juli] Cek cakupan usulan tanda L/H otomatis (simrskhanza.PenandaHasilLab).
-- HANYA SELECT, aman dijalankan di dev maupun produksi (master data, tanpa data pasien).
--
-- Nilai rujukan yang DIKENALI parser: "a - b", "a-b", "a s/d b", "a sd b", "a ~ b",
-- "< b", "<= b", "> a", ">= a" (koma/titik desimal, teks satuan di belakang boleh).
-- Yang tidak dikenali dilewati tanpa usulan (petugas menandai manual seperti biasa).

-- 1) Ringkasan: berapa nilai rujukan yang bisa dinilai otomatis
SELECT kolom,
       COUNT(*) AS jumlah,
       SUM(nilai REGEXP '^[[:space:]]*-?[0-9]+([.,][0-9]+)?[[:space:]]*(-|~|s[[:space:]]*/[[:space:]]*d|sd|sampai|to)[[:space:]]*[+-]?[0-9]+([.,][0-9]+)?[^0-9]*$'
        OR nilai REGEXP '^[[:space:]]*(<=|>=|=<|=>|<|>)[[:space:]]*[+-]?[0-9]+([.,][0-9]+)?[^0-9]*$') AS dikenali
FROM (
    SELECT 'ld' AS kolom, nilai_rujukan_ld AS nilai FROM template_laboratorium WHERE TRIM(nilai_rujukan_ld)<>''
    UNION ALL SELECT 'la', nilai_rujukan_la FROM template_laboratorium WHERE TRIM(nilai_rujukan_la)<>''
    UNION ALL SELECT 'pd', nilai_rujukan_pd FROM template_laboratorium WHERE TRIM(nilai_rujukan_pd)<>''
    UNION ALL SELECT 'pa', nilai_rujukan_pa FROM template_laboratorium WHERE TRIM(nilai_rujukan_pa)<>''
) t
GROUP BY kolom;

-- 2) Daftar format yang TIDAK dikenali (urut terbanyak) -> bahan merapikan master atau memperluas parser
SELECT nilai, COUNT(*) AS jumlah
FROM (
    SELECT nilai_rujukan_ld AS nilai FROM template_laboratorium
    UNION ALL SELECT nilai_rujukan_la FROM template_laboratorium
    UNION ALL SELECT nilai_rujukan_pd FROM template_laboratorium
    UNION ALL SELECT nilai_rujukan_pa FROM template_laboratorium
) t
WHERE TRIM(nilai)<>''
  AND NOT (nilai REGEXP '^[[:space:]]*-?[0-9]+([.,][0-9]+)?[[:space:]]*(-|~|s[[:space:]]*/[[:space:]]*d|sd|sampai|to)[[:space:]]*[+-]?[0-9]+([.,][0-9]+)?[^0-9]*$'
        OR nilai REGEXP '^[[:space:]]*(<=|>=|=<|=>|<|>)[[:space:]]*[+-]?[0-9]+([.,][0-9]+)?[^0-9]*$')
GROUP BY nilai
ORDER BY jumlah DESC
LIMIT 100;
