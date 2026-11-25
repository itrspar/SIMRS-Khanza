-- Diagnosa: kenapa DiagnosticReport lab & radiologi tidak terkirim (18 Nov 2026).
-- HANYA SELECT. Jalankan di DB produksi (atau salinannya). Tidak menampilkan data pasien, hanya jumlah.
-- Tiap kolom = berapa permintaan yang LOLOS sampai mata rantai itu (kumulatif), mengikuti persis
-- syarat INNER JOIN di service (diagnosticreportlab*/diagnosticreportradiologi). Angka yang tiba-tiba
-- jatuh ke 0 = mata rantai penyebab DiagnosticReport tidak pernah terpilih untuk dikirim.
-- Ubah 60 untuk rentang hari lain.

-- ===================== LABORATORIUM (PK) =====================
SELECT 'LAB' AS jenis,
  COUNT(*)                                             AS 1_permintaan_dgn_encounter,
  SUM(a)                                               AS 2_ada_mapping_lab,
  SUM(a AND b)                                         AS 3_servicerequest_terkirim,
  SUM(a AND b AND c)                                   AS 4_specimen_terkirim,
  SUM(a AND b AND c AND d)                             AS 5_periksa_lab_cocok_tgl_jam_perujuk,
  SUM(a AND b AND c AND d AND e)                       AS 6_ada_saran_kesan_lab,
  SUM(a AND b AND c AND d AND e AND f)                 AS 7_observation_terkirim,
  SUM(a AND b AND c AND d AND e AND f AND g)           AS 8_dokter_lab_ber_ktp,
  SUM(h)                                               AS 9_diagnosticreport_sudah_terkirim,
  SUM(a AND b AND c AND d AND NOT e AND f AND g)       AS X_lolos_KECUALI_saran_kesan
FROM (
  SELECT
    EXISTS(SELECT 1 FROM satu_sehat_mapping_lab m WHERE m.id_template=pd.id_template) AS a,
    EXISTS(SELECT 1 FROM satu_sehat_servicerequest_lab sr WHERE sr.noorder=pd.noorder AND sr.id_template=pd.id_template AND sr.kd_jenis_prw=pd.kd_jenis_prw) AS b,
    EXISTS(SELECT 1 FROM satu_sehat_specimen_lab sp WHERE sp.noorder=pd.noorder AND sp.id_template=pd.id_template AND sp.kd_jenis_prw=pd.kd_jenis_prw) AS c,
    EXISTS(SELECT 1 FROM periksa_lab p WHERE p.no_rawat=pl.no_rawat AND p.tgl_periksa=pl.tgl_hasil AND p.jam=pl.jam_hasil AND p.dokter_perujuk=pl.dokter_perujuk) AS d,
    EXISTS(SELECT 1 FROM periksa_lab p INNER JOIN saran_kesan_lab s ON s.no_rawat=p.no_rawat AND s.tgl_periksa=p.tgl_periksa AND s.jam=p.jam
           WHERE p.no_rawat=pl.no_rawat AND p.tgl_periksa=pl.tgl_hasil AND p.jam=pl.jam_hasil AND p.dokter_perujuk=pl.dokter_perujuk) AS e,
    EXISTS(SELECT 1 FROM satu_sehat_observation_lab ob WHERE ob.noorder=pd.noorder AND ob.id_template=pd.id_template AND ob.kd_jenis_prw=pd.kd_jenis_prw) AS f,
    EXISTS(SELECT 1 FROM periksa_lab p INNER JOIN pegawai g ON g.nik=p.kd_dokter AND IFNULL(g.no_ktp,'')<>''
           WHERE p.no_rawat=pl.no_rawat AND p.tgl_periksa=pl.tgl_hasil AND p.jam=pl.jam_hasil AND p.dokter_perujuk=pl.dokter_perujuk) AS g,
    EXISTS(SELECT 1 FROM satu_sehat_diagnosticreport_lab dr WHERE dr.noorder=pd.noorder AND dr.id_template=pd.id_template AND dr.kd_jenis_prw=pd.kd_jenis_prw) AS h
  FROM permintaan_lab pl
  INNER JOIN permintaan_detail_permintaan_lab pd ON pd.noorder=pl.noorder
  INNER JOIN reg_periksa r ON r.no_rawat=pl.no_rawat
  INNER JOIN satu_sehat_encounter en ON en.no_rawat=r.no_rawat
  WHERE r.tgl_registrasi BETWEEN DATE_SUB(CURDATE(), INTERVAL 60 DAY) AND CURDATE()
) x;

-- ===================== RADIOLOGI =====================
SELECT 'RADIOLOGI' AS jenis,
  COUNT(*)                                             AS 1_permintaan_dgn_encounter,
  SUM(a)                                               AS 2_ada_mapping_radiologi,
  SUM(a AND b)                                         AS 3_servicerequest_terkirim,
  SUM(a AND b AND c)                                   AS 4_specimen_terkirim,
  SUM(a AND b AND c AND d)                             AS 5_periksa_radiologi_cocok_tgl_jam_perujuk,
  SUM(a AND b AND c AND d AND e)                       AS 6_ada_hasil_radiologi,
  SUM(a AND b AND c AND d AND e AND f)                 AS 7_observation_terkirim,
  SUM(a AND b AND c AND d AND e AND f AND g)           AS 8_dokter_rad_ber_ktp,
  SUM(h)                                               AS 9_diagnosticreport_sudah_terkirim
FROM (
  SELECT
    EXISTS(SELECT 1 FROM satu_sehat_mapping_radiologi m WHERE m.kd_jenis_prw=pp.kd_jenis_prw) AS a,
    EXISTS(SELECT 1 FROM satu_sehat_servicerequest_radiologi sr WHERE sr.noorder=pp.noorder AND sr.kd_jenis_prw=pp.kd_jenis_prw) AS b,
    EXISTS(SELECT 1 FROM satu_sehat_specimen_radiologi sp WHERE sp.noorder=pp.noorder AND sp.kd_jenis_prw=pp.kd_jenis_prw) AS c,
    EXISTS(SELECT 1 FROM periksa_radiologi p WHERE p.no_rawat=pr.no_rawat AND p.tgl_periksa=pr.tgl_hasil AND p.jam=pr.jam_hasil AND p.dokter_perujuk=pr.dokter_perujuk) AS d,
    EXISTS(SELECT 1 FROM periksa_radiologi p INNER JOIN hasil_radiologi hr ON hr.no_rawat=p.no_rawat AND hr.tgl_periksa=p.tgl_periksa AND hr.jam=p.jam
           WHERE p.no_rawat=pr.no_rawat AND p.tgl_periksa=pr.tgl_hasil AND p.jam=pr.jam_hasil AND p.dokter_perujuk=pr.dokter_perujuk) AS e,
    EXISTS(SELECT 1 FROM satu_sehat_observation_radiologi ob WHERE ob.noorder=pp.noorder AND ob.kd_jenis_prw=pp.kd_jenis_prw) AS f,
    EXISTS(SELECT 1 FROM periksa_radiologi p INNER JOIN pegawai g ON g.nik=p.kd_dokter AND IFNULL(g.no_ktp,'')<>''
           WHERE p.no_rawat=pr.no_rawat AND p.tgl_periksa=pr.tgl_hasil AND p.jam=pr.jam_hasil AND p.dokter_perujuk=pr.dokter_perujuk) AS g,
    EXISTS(SELECT 1 FROM satu_sehat_diagnosticreport_radiologi dr WHERE dr.noorder=pp.noorder AND dr.kd_jenis_prw=pp.kd_jenis_prw) AS h
  FROM permintaan_radiologi pr
  INNER JOIN permintaan_pemeriksaan_radiologi pp ON pp.noorder=pr.noorder
  INNER JOIN reg_periksa r ON r.no_rawat=pr.no_rawat
  INNER JOIN satu_sehat_encounter en ON en.no_rawat=r.no_rawat
  WHERE r.tgl_registrasi BETWEEN DATE_SUB(CURDATE(), INTERVAL 60 DAY) AND CURDATE()
) x;

-- Total isi tabel hasil kirim (sepanjang waktu)
SELECT
  (SELECT COUNT(*) FROM satu_sehat_observation_lab)            AS observation_lab,
  (SELECT COUNT(*) FROM satu_sehat_diagnosticreport_lab)       AS diagnosticreport_lab,
  (SELECT COUNT(*) FROM satu_sehat_observation_radiologi)      AS observation_radiologi,
  (SELECT COUNT(*) FROM satu_sehat_diagnosticreport_radiologi) AS diagnosticreport_radiologi;
