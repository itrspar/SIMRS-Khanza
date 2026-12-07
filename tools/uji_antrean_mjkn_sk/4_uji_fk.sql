-- Uji FK: kode booking yang TIDAK ADA harus DITOLAK (hasil "GAGAL ... foreign key" = BENAR, tidak ada data tersimpan)
insert into referensi_mobilejkn_bpjs_sumber (nobooking,no_surat,sumber,bukti_mjkn,petugas,waktu,pesan_bpjs) values ('UJIFKTIDAKADA','UJI','surat_kontrol','Tidak','uji',now(),'uji');
select count(*) sisa_uji_harus_0 from referensi_mobilejkn_bpjs_sumber where nobooking='UJIFKTIDAKADA';
