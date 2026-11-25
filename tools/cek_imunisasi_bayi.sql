-- Diagnosa: kenapa Immunization bayi baru lahir tidak terkirim (18 Nov 2026). HANYA SELECT, tanpa data pasien.
-- Basis: pemberian obat (detail_pemberian_obat) yang barangnya ada di satu_sehat_mapping_vaksin, 90 hari terakhir,
-- pada kunjungan bayi yang lahir di RS (pasien_bayi). Kolom kumulatif mengikuti syarat INNER JOIN di service vaksin();
-- angka yang tiba-tiba jatuh = mata rantai penyebab. Ubah 90 untuk rentang lain.
SELECT
  COUNT(*)                                  AS 1_pemberian_vaksin_bayi,
  SUM(a)                                    AS 2_ada_no_batch,
  SUM(a AND b)                              AS 3_ada_aturan_pakai,
  SUM(a AND b AND c)                        AS 4_poli_kunjungan_dimapping_lokasi,
  SUM(a AND b AND c AND d)                  AS 5_dokter_kunjungan_ber_ktp,
  SUM(a AND b AND c AND d AND e)            AS 6_encounter_bayi_terkirim,
  SUM(a AND b AND c AND d AND e AND f)      AS 7_no_ktp_bayi_terisi,
  SUM(g)                                    AS 8_immunization_sudah_terkirim,
  SUM(NOT f)                                AS info_no_ktp_bayi_kosong,
  SUM(h)                                    AS info_ihs_bayi_terdaftar
FROM (
  SELECT
    (dpo.no_batch<>'') AS a,
    EXISTS(SELECT 1 FROM aturan_pakai ap WHERE ap.no_rawat=dpo.no_rawat AND ap.tgl_perawatan=dpo.tgl_perawatan
           AND ap.jam=dpo.jam AND ap.kode_brng=dpo.kode_brng) AS b,
    EXISTS(SELECT 1 FROM satu_sehat_mapping_lokasi_ralan ml WHERE ml.kd_poli=rp.kd_poli) AS c,
    EXISTS(SELECT 1 FROM pegawai pg WHERE pg.nik=rp.kd_dokter AND IFNULL(pg.no_ktp,'')<>'') AS d,
    EXISTS(SELECT 1 FROM satu_sehat_encounter en WHERE en.no_rawat=rp.no_rawat) AS e,
    (IFNULL(ps.no_ktp,'')<>'') AS f,
    EXISTS(SELECT 1 FROM satu_sehat_immunization im WHERE im.no_rawat=dpo.no_rawat AND im.tgl_perawatan=dpo.tgl_perawatan
           AND im.jam=dpo.jam AND im.kode_brng=dpo.kode_brng) AS g,
    EXISTS(SELECT 1 FROM satu_sehat_bayi_baru_lahir sb WHERE sb.no_rawat=rp.no_rawat AND IFNULL(sb.ihs_bayi,'')<>'') AS h
  FROM detail_pemberian_obat dpo
  INNER JOIN satu_sehat_mapping_vaksin mv ON mv.kode_brng=dpo.kode_brng
  INNER JOIN reg_periksa rp ON rp.no_rawat=dpo.no_rawat
  INNER JOIN pasien ps ON ps.no_rkm_medis=rp.no_rkm_medis
  INNER JOIN pasien_bayi pb ON pb.no_rkm_medis=ps.no_rkm_medis
  WHERE dpo.tgl_perawatan BETWEEN DATE_SUB(CURDATE(), INTERVAL 90 DAY) AND CURDATE()
) x;

-- Mapping vaksin yang ada (kalau 0, tidak ada imunisasi yang bisa terkirim sama sekali)
SELECT COUNT(*) AS jumlah_mapping_vaksin FROM satu_sehat_mapping_vaksin;
