/*
 Percepat semua menu USG SatuSehat (ServiceRequest, Specimen, Observation,
 DiagnosticReport, Imaging Study) yang JOIN ke pengiriman_orthanc_usg.

 Masalah:
 1. Tidak ada index di no_rawat (dipakai JOIN) maupun tgl_permintaan (dipakai WHERE)
    -> full scan tabel ini.
 2. Kolom teksnya utf8mb4, sedangkan tabel lawan JOIN (hasil_pemeriksaan_usg,
    hasil_pemeriksaan_usg_gynecologi, jns_perawatan_radiologi,
    satu_sehat_mapping_radiologi, satu_sehat_servicerequest_usg, reg_periksa)
    semuanya latin1. Karena charset beda, MariaDB mengonversi sisi latin1 dan
    index tabel-tabel itu TIDAK terpakai (EXPLAIN: possible_keys = NULL,
    "Using join buffer (BNL join)"). Akibatnya menu ServiceRequest Radiologi
    "berputar-putar" lama saat rentang tanggal panjang (mis. Januari - sekarang).

 Isi no_rawat / noorder / kd_jenis_prw semuanya ASCII, jadi aman diubah ke latin1.
 Aman dijalankan berulang (IF NOT EXISTS - MariaDB 10.x).
*/

ALTER TABLE `pengiriman_orthanc_usg`
  MODIFY `no_rawat` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  MODIFY `noorder` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  MODIFY `kd_jenis_prw` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL,
  ADD INDEX IF NOT EXISTS `idx_no_rawat` (`no_rawat`),
  ADD INDEX IF NOT EXISTS `idx_tgl_permintaan` (`tgl_permintaan`);
