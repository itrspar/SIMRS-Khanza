select database() db, @@hostname host, @@version ver;
select count(*) tabel_sumber from information_schema.TABLES where TABLE_SCHEMA=database() and TABLE_NAME='referensi_mobilejkn_bpjs_sumber';
select INDEX_NAME, COLUMN_NAME from information_schema.STATISTICS where TABLE_SCHEMA=database() and TABLE_NAME='referensi_mobilejkn_bpjs';
select COLUMN_NAME, COLUMN_TYPE, CHARACTER_SET_NAME, COLUMN_KEY from information_schema.COLUMNS where TABLE_SCHEMA=database() and TABLE_NAME='referensi_mobilejkn_bpjs' and COLUMN_NAME in ('nobooking','nomorreferensi');
select count(*) baris_referensi_sebelum from referensi_mobilejkn_bpjs;
select ENGINE, TABLE_COLLATION from information_schema.TABLES where TABLE_SCHEMA=database() and TABLE_NAME='referensi_mobilejkn_bpjs';
