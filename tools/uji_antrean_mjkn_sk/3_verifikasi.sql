-- Verifikasi sesudah migrasi (harus: tabel_sumber=1, index_noref=1, fk=1)
select
 (select count(*) from information_schema.TABLES where TABLE_SCHEMA=database() and TABLE_NAME='referensi_mobilejkn_bpjs_sumber') tabel_sumber,
 (select count(*) from information_schema.STATISTICS where TABLE_SCHEMA=database() and TABLE_NAME='referensi_mobilejkn_bpjs' and INDEX_NAME='nomorreferensi') index_noref,
 (select count(*) from information_schema.REFERENTIAL_CONSTRAINTS where CONSTRAINT_SCHEMA=database() and CONSTRAINT_NAME='referensi_mobilejkn_bpjs_sumber_ibfk_1') fk;
-- Data lama utuh: jumlah baris referensi (bandingkan dengan sebelum migrasi di 1_identitas)
select count(*) baris_referensi, sum(status='Belum') belum, sum(status='Checkin') checkin, sum(status='Batal') batal from referensi_mobilejkn_bpjs;
-- Index benar-benar dipakai (key = nomorreferensi)
explain select nobooking from referensi_mobilejkn_bpjs where nomorreferensi='X' and status in ('Belum','Checkin');
