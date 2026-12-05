# -*- coding: utf-8 -*-
"""Buat tools/cek_migrasi_produksi.sql: hanya SELECT, aman dijalankan di DB produksi."""
import re, os, sys
root = sys.argv[1]
akses = open(os.path.join(root, 'src/fungsi/akses.java'), encoding='utf-8', errors='replace').read()
kolom = sorted(set(re.findall(r'getBoolean\("([A-Za-z0-9_]+)"\)', akses)))

def ada_tabel(t):  return "EXISTS(SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='%s')" % t
def ada_kolom(t,k): return "EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='%s' AND COLUMN_NAME='%s')" % (t,k)
def tipe_mirip(t,k,pola): return "EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='%s' AND COLUMN_NAME='%s' AND COLUMN_TYPE LIKE '%s')" % (t,k,pola)
def tipe_tidak(t,k,pola): return "EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='%s' AND COLUMN_NAME='%s' AND COLUMN_TYPE NOT LIKE '%s')" % (t,k,pola)
def ada_index(t,i): return "EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='%s' AND INDEX_NAME='%s')" % (t,i)

# (urutan jalan, berkas, kondisi "sudah", catatan)
M = [
 (1,'update_skrining_tolac_20260927.sql', tipe_mirip('skrining_tolac','jenis_insisi','%Transversal Rendah%'), ''),
 (2,'update_admisi_skoring_tolac_20261008.sql', ada_tabel('admisi_skoring_tolac')+' AND '+ada_kolom('user','admisi_skoring_tolac'), 'ALTER user'),
 (3,'update_monitoring_hasil_tolac_20261015.sql', ada_tabel('hasil_persalinan_tolac')+' AND '+ada_kolom('user','hasil_persalinan_tolac'), 'ALTER user; setelah no.2'),
 (4,'migrasi_grace_reaksi_transfusi.sql', ada_tabel('penilaian_grace_scor')+' AND '+ada_kolom('user','penilaian_grace_scor'), 'ALTER user; setelah no.3'),
 (5,'migrasi_grace_ubah_enum.sql', tipe_mirip('penilaian_grace_scor','deviasi_st','%ST Elevasi Atau ST Depresi > 1 mm%'), 'setelah no.4'),
 (6,'update_penilaian_bishop_20261112.sql', ada_tabel('penilaian_bishop_scor')+' AND '+ada_kolom('user','penilaian_bishop_scor'), 'ALTER user'),
 (7,'skoring_vbac_flamm_geiger.sql', ada_tabel('skoring_vbac_flamm_geiger'), 'ADA DROP TABLE: jangan dijalankan bila SUDAH'),
 (8,'pemeriksaan_ralan_sbar.sql', ada_tabel('pemeriksaan_ralan_sbar')+' AND '+ada_tabel('validasi_pemeriksaan_sbar_ralan'), 'ADA DROP TABLE: jangan dijalankan bila SUDAH'),
 (9,'ssrme_log_hak_akses.sql', ada_tabel('ssrme_log')+' AND '+ada_tabel('ssrme_hak_akses'), ''),
 (10,'migrasi_composition_awal_keperawatan_igd.sql', ada_kolom('penilaian_awal_keperawatan_igd','id_observation_informasi'), ''),
 (11,'migrasi_audit_apd_ke_na.sql', tipe_tidak('audit_kepatuhan_apd','topi','%Tidak Diperlukan%')+' AND '+tipe_mirip('audit_kepatuhan_apd','topi','%NA%'), 'jalankan bersamaan dengan ganti jar'),
 (12,'sql_alter_surat_buta_warna_keperluan.sql', ada_kolom('surat_buta_warna','keperluan'), ''),
 (13,'migration_asesmen_perioperatif_revisi.sql', ada_kolom('asesmen_keperawatan_perioperatif','waktu_simpan_e'), ''),
 (14,'alter_satu_sehat_imagingstudy_jenis.sql', ada_kolom('satu_sehat_imagingstudy','jenis'), ''),
 (15,'alter_pengiriman_orthanc_usg_index.sql', ada_index('pengiriman_orthanc_usg','idx_no_rawat'), ''),
 (16,'master_dan_mapping_diet_snomed.sql', ada_tabel('satu_sehat_mapping_diet'), 'REPLACE/INSERT IGNORE, aman diulang'),
 (17,'katalog_alergi_satusehat.sql', ada_tabel('satu_sehat_ref_allergy_reaction'), 'INSERT IGNORE; aman diulang walau SUDAH'),
 (18,'fix_mapping_radiologi_loinc_iyem.sql', "NOT EXISTS(SELECT 1 FROM satu_sehat_mapping_radiologi WHERE code IN ('30701-3','30703-9','30704-7','30746-8','30752-6','30765-9','30766-7','36588-1','36592-3','36626-9','36647-4','37622-5','37632-4','37634-0','38067-2','38852-4','39468-3','39469-1','69045-1','69155-8'))", 'SUDAH = tidak ada lagi 20 kode LOINC lama yang ditolak SATUSEHAT'),
 (19,'update_port_upstream_20261117.sql', ada_tabel('hasil_pemeriksaan_spirometri')+' AND '+ada_tabel('surat_pernyataan_bersedia_dirujuk_pembuat_pernyataan')+' AND '+ada_kolom('user','surat_kesediaan_menunggu_igd'), 'Spirometri, USG Kepala/Mammae/Testis, Profil Ringkas, 2 surat IGD: 15 tabel + 7 kolom user'),
 (20,'update_port_upstream_20261120.sql', ada_tabel('penilaian_awal_medis_gigi_mulut')+' AND '+ada_tabel('penilaian_awal_medis_gigi_odontogram')+' AND '+ada_kolom('user','penilaian_awal_medis_gigi_mulut'), 'Pengkajian Awal Medis Ralan Gigi: 2 tabel + 1 kolom user'),
 (21,'update_port_upstream_20261127.sql', ada_tabel('laporan_meso')+' AND '+ada_tabel('laporan_meso_obat')+' AND '+ada_kolom('user','laporan_meso')+' AND '+ada_kolom('penilaian_awal_keperawatan_ralan','id_composition')+' AND '+ada_kolom('penilaian_awal_keperawatan_ralan_masalah','id_condition_masalah')+' AND '+ada_kolom('penilaian_awal_keperawatan_ralan_rencana','id_careplan_rencana'), 'Laporan MESO + kolom SATUSEHAT keperawatan ralan (insert posisional!) + FK PCRA cascade'),
 (22,'update_port_upstream_20261130.sql', ada_tabel('alergi_pasien_ringkas')+' AND '+ada_tabel('pcra_icra_pengkajian_risiko_infeksi')+' AND '+ada_kolom('user','pcra_icra_pengkajian_risiko_infeksi')+' AND '+"EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='penilaian_medis_ralan' AND COLUMN_NAME='alergi' AND CHARACTER_MAXIMUM_LENGTH>=80)", 'Alergi per pasien (alergi_pasien) + kolom alergi 25 tabel jadi varchar(80) + PCRA/ICRA Risiko Infeksi: 6 tabel + 3 kolom user'),
 (23,'update_alergi_pasien_ringkas_20261202.sql', ada_tabel('alergi_pasien_ringkas'), '[juli] tabel alergi upstream diganti nama (bentrok alergi_pasien SATUSEHAT juli); wajib sebelum rilis_20261202b'),
 (24,'update_port_upstream_20261204.sql', ada_tabel('pcra_icra_monitoring')+' AND '+ada_tabel('pcra_icra_evaluasi_akhir_item')+' AND '+ada_kolom('user','pcra_icra_evaluasi_akhir')+' AND '+ada_kolom('penilaian_fisioterapi','id_composition'), 'PCRA/ICRA Monitoring + Evaluasi Akhir: 6 tabel + 4 kolom user + kolom id_* Composition RME 14 tabel; setelah no.22'),
]
o = []
o.append("-- Cek migrasi DB produksi SIMRS juli. HANYA SELECT: tidak mengubah apa pun.")
o.append("-- Dibuat otomatis dari akses.java (%d kolom hak akses) + daftar migrasi README bagian 5." % len(kolom))
o.append("-- Jalankan di DB produksi (pilih database-nya dulu), lalu jalankan berkas yang statusnya BELUM, urut no.")
o.append("")
o.append("-- 1) Status tiap berkas migrasi")
rows = ["SELECT %d AS no, '%s' AS berkas, IF(%s,'SUDAH','BELUM') AS status, '%s' AS catatan" % (n,b,k,c.replace("'","''").replace(';',',')) for n,b,k,c in M]
o.append("\nUNION ALL\n".join(rows) + "\nORDER BY no;")
o.append("")
o.append("-- 2) Kolom hak akses yang dibaca akses.java tapi TIDAK ADA di tabel user.")
o.append("--    Harus KOSONG. Satu kolom hilang = semua user gagal login.")
o.append("SELECT k.kolom AS kolom_user_hilang FROM (")
o.append("\nUNION ALL ".join(["SELECT '%s' AS kolom" % x for x in kolom]))
o.append(") k LEFT JOIN information_schema.COLUMNS c ON c.TABLE_SCHEMA=DATABASE() AND c.TABLE_NAME='user' AND c.COLUMN_NAME=k.kolom")
o.append("WHERE c.COLUMN_NAME IS NULL ORDER BY k.kolom;")
o.append("")
tujuan = os.path.join(root, 'tools', 'cek_migrasi_produksi.sql')
tmp = tujuan + '.tmp'
with open(tmp, 'w', encoding='utf-8', newline='\r\n') as f:
    f.write("\n".join(o)); f.flush(); os.fsync(f.fileno())
os.replace(tmp, tujuan)
print(tujuan, len(kolom), 'kolom', len(M), 'migrasi')
