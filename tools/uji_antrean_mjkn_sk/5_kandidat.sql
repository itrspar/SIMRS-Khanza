-- Kandidat uji: surat kontrol rawat jalan dengan tgl rencana >= besok, plus hasil tiap syarat menu.
-- Hanya no_surat & tanggal (tanpa nama/NIK/HP). Semua kolom cek = 1 -> menu harus sampai konfirmasi akhir.
select k.no_surat, k.tgl_rencana, if(s.jnspelayanan='1','pasca ranap','ralan') jenis,
 elt(dayofweek(k.tgl_rencana),'AKHAD','SENIN','SELASA','RABU','KAMIS','JUMAT','SABTU') hari,
 (select count(*) from referensi_mobilejkn_bpjs r where r.no_rawat=s.no_rawat and r.status='Checkin')>0 bukti_mjkn,
 ifnull(p.no_peserta,'')=ifnull(s.no_kartu,'') kartu_sama,
 ifnull(p.no_ktp,'') regexp '^[0-9]{16}$' nik_ok,
 length(regexp_replace(ifnull(p.no_tlp,''),'[^0-9]',''))>=9 hp_ok,
 md.kd_dokter is not null mapping_dokter,
 (select count(*) from maping_poli_bpjs m inner join jadwal j on m.kd_poli_rs=j.kd_poli
   where m.kd_poli_bpjs=k.kd_poli_bpjs and j.kd_dokter=md.kd_dokter
   and j.hari_kerja=elt(dayofweek(k.tgl_rencana),'AKHAD','SENIN','SELASA','RABU','KAMIS','JUMAT','SABTU')) jml_jadwal,
 (select count(*) from referensi_mobilejkn_bpjs r2 where r2.nomorreferensi=k.no_surat and r2.status in ('Belum','Checkin')) antrean_aktif
from bridging_surat_kontrol_bpjs k
inner join bridging_sep s on k.no_sep=s.no_sep
left join pasien p on p.no_rkm_medis=s.nomr
left join maping_dokter_dpjpvclaim md on md.kd_dokter_bpjs=k.kd_dokter_bpjs
where s.jnspelayanan in ('1','2') and k.tgl_rencana>curdate()
order by k.tgl_rencana, k.no_surat limit 30;
