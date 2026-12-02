-- Cek (HANYA SELECT) apakah Masalah/Rencana Keperawatan IGD ikut tersimpan.
-- Form IGD juli lama menyimpan 2 nilai ke tabel yang sudah 3 kolom -> simpan masalah/rencana gagal diam-diam.
-- 1) Jumlah kolom tabel (3 = sudah ada kolom id SATUSEHAT)
SELECT TABLE_NAME, COUNT(*) AS jumlah_kolom FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('penilaian_awal_keperawatan_igd_masalah','penilaian_awal_keperawatan_ralan_rencana_igd')
GROUP BY TABLE_NAME;
-- 2) Pengkajian IGD 30 hari terakhir vs yang punya masalah/rencana tersimpan
SELECT COUNT(*) AS pengkajian_igd,
       SUM(EXISTS(SELECT 1 FROM penilaian_awal_keperawatan_igd_masalah m WHERE m.no_rawat=p.no_rawat)) AS ada_masalah,
       SUM(EXISTS(SELECT 1 FROM penilaian_awal_keperawatan_ralan_rencana_igd r WHERE r.no_rawat=p.no_rawat)) AS ada_rencana,
       MAX((SELECT MAX(p2.tanggal) FROM penilaian_awal_keperawatan_igd p2 WHERE EXISTS(SELECT 1 FROM penilaian_awal_keperawatan_igd_masalah m2 WHERE m2.no_rawat=p2.no_rawat))) AS terakhir_masalah_tersimpan
FROM penilaian_awal_keperawatan_igd p WHERE p.tanggal >= NOW() - INTERVAL 30 DAY;
