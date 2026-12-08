-- Uji query penanda warna Surat Kontrol VClaim (baca saja): surat kontrol 30 hari terakhir yang pasiennya terdaftar MJKN
select database() db;
select x.no_surat, x.nobooking, x.status, x.sumber, x.tanggalperiksa from (
select k.no_surat,r.nobooking,r.status,r.tanggalperiksa,if(sb.nobooking is null,'mandiri via HP','didaftarkan petugas') sumber
from bridging_surat_kontrol_bpjs k inner join bridging_sep sp on sp.no_sep=k.no_sep
inner join referensi_mobilejkn_bpjs r on r.nomorreferensi=k.no_surat
left join referensi_mobilejkn_bpjs_sumber sb on sb.nobooking=r.nobooking
where k.tgl_rencana>=curdate()-interval 30 day and r.status in ('Belum','Checkin')
union all
select k.no_surat,r.nobooking,r.status,r.tanggalperiksa,if(sb.nobooking is null,'mandiri via HP','didaftarkan petugas')
from bridging_surat_kontrol_bpjs k inner join bridging_sep sp on sp.no_sep=k.no_sep
inner join referensi_mobilejkn_bpjs r on r.norm=sp.nomr and r.tanggalperiksa=k.tgl_rencana
left join referensi_mobilejkn_bpjs_sumber sb on sb.nobooking=r.nobooking
where k.tgl_rencana>=curdate()-interval 30 day and r.status in ('Belum','Checkin')
) x order by x.tanggalperiksa desc limit 15;
select count(*) surat_30_hari from bridging_surat_kontrol_bpjs where tgl_rencana>=curdate()-interval 30 day;
