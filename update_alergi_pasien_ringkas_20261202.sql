-- [juli] 2 Des 2026: perbaikan bentrok nama tabel alergi_pasien.
-- Upstream 28-29 Nov membuat tabel `alergi_pasien` (no_rkm_medis, alergi) untuk isian alergi otomatis di
-- ~33 form pengkajian. Juli SUDAH punya tabel `alergi_pasien` sendiri (alergi SATUSEHAT per no_rawat,
-- 9 kolom; dipakai DlgDataAlergiPasien, RMCariAlergi, SatuSehatKirimAllergyIntollerance), sehingga
-- CREATE TABLE IF NOT EXISTS di update_port_upstream_20261130.sql dilewati dan simpan pengkajian galat
-- 1136 "Column count doesn't match". Versi upstream di juli dinamai `alergi_pasien_ringkas`.
-- Tabel juli `alergi_pasien` TIDAK diubah.
-- WAJIB dijalankan SEBELUM rilis_20261202b dipakai. Aman dijalankan ulang. Tidak menghapus data.

CREATE TABLE IF NOT EXISTS `alergi_pasien_ringkas` (
  `no_rkm_medis` varchar(15) NOT NULL,
  `alergi` varchar(80) DEFAULT NULL,
  PRIMARY KEY (`no_rkm_medis`),
  CONSTRAINT `alergi_pasien_ringkas_ibfk_1` FOREIGN KEY (`no_rkm_medis`) REFERENCES `pasien` (`no_rkm_medis`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- cek: harus 2 kolom (no_rkm_medis, alergi); tabel juli alergi_pasien tetap 9 kolom
SELECT TABLE_NAME, COUNT(*) AS jumlah_kolom FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('alergi_pasien','alergi_pasien_ringkas') GROUP BY TABLE_NAME;
