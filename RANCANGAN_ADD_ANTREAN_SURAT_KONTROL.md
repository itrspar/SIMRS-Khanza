# Rancangan: Menu "Daftarkan Antrean Mobile JKN" dari Surat Kontrol VClaim

Status: RANCANGAN v2 (7 Des 2026, setelah verifikasi ke kode). Belum ada kode.
Acuan awal: slide `Logic_Surat_Kontrol_ke_Add_Antrean_MobileJKN.pptx`.

## 0. Fakta dari kode yang menentukan rancangan
| Fakta | Lokasi | Akibat |
|---|---|---|
| Booking MJKN dari aplikasi (WS `ambilantrean`) langsung membuat **`reg_periksa` (stts 'Belum') + `referensi_mobilejkn_bpjs` dengan `no_rawat`**, status 'Belum', statuskirim 'Belum'. Tidak memakai `booking_registrasi`. | `api-bpjsfktl/index.php` ~416-600 | Menu ini harus meniru persis pola itu. Rancangan v1 (no_rawat NULL + booking_registrasi) **salah**: check-in DlgReg, service, dan Referensi Pendaftaran MJKN semua bergantung pada `no_rawat`. |
| Service `KhanzaHMSServiceMobileJKN` Blok A sudah mengirim `/antrean/add` untuk setiap baris `referensi_mobilejkn_bpjs` `statuskirim='Belum'` dengan `tanggalperiksa` dalam rentang hari ini-6 s/d hari ini, lalu set 'Sudah' (code 200/208). | `frmUtama.java` ~302-360 | Kalau kirim langsung gagal, service otomatis mengirim ulang pada hari H. Kode 208 (sudah ada) dianggap sukses. |
| WS menolak booking bila `nomorreferensi` yang sama sudah ada dengan status 'Belum'/'Checkin'. | `index.php` 416 | Setelah menu ini dipakai, pasien tidak bisa booking dobel dari aplikasi dengan surat yang sama (aman). Pemeriksaan yang sama dipakai di menu. |
| no_reg MJKN = `noRegPoli()`: MAX dari `booking_registrasi` vs `reg_periksa` (poli+dokter+tanggal), estimasi 5 menit/antrean, kodebooking YYYYMMDD+6 digit, poli dicari lewat **join `maping_poli_bpjs` x `jadwal`** (RS dengan satu kode BPJS dipetakan ke >1 poli RS). | `conf.php` 104, `index.php` 17, 476 | Hitungan di Java disamakan dengan PHP agar nomor tidak bentrok dengan booking dari aplikasi. |
| `BPJSSuratKontrol` bisa **mengubah** dan **menghapus** surat kontrol (VClaim Update/Delete). | `BPJSSuratKontrol.java` ~2409, ~3135 | Antrean yang sudah dibuat bisa jadi basi atau yatim. Harus dijaga (bagian 5). |
| Simpan surat kontrol bisa membuat `booking_registrasi` bila `JADIKANBOOKINGSURATKONTROLAPIBPJS=yes`. | `isBooking()` ~3160 | Bisa terjadi dua jalur registrasi untuk pasien/tanggal yang sama (bagian 4 langkah 4). |

## 1. Keputusan dibanding slide
| Slide | Rancangan juli |
|---|---|
| Otomatis di `BtnSimpan` | Menu manual klik-kanan baris surat kontrol |
| Hanya `referensi_mobilejkn_bpjs` | `reg_periksa` + `referensi_mobilejkn_bpjs` dalam satu transaksi, meniru WS `ambilantrean` |
| Tanpa cek data | Pra-cek VClaim vs SIMRS wajib lolos |
| Fallback jadwal 08:00-12:00 / kuota 30 | Tolak bila jadwal tidak ada |
| Estimasi 10 menit | 5 menit (sama dengan WS & BPJSCekSKDP) |
| Semua jenis | Fase 1: rawat jalan saja |

## 2. Syarat (semua lolos, kalau tidak: pesan jelas, tanpa hit BPJS)
1. Flag `ANTREANMOBILEJKNSURATKONTROL=yes` dan `ADDANTRIANAPIMOBILEJKN=yes`.
2. Baris punya `no_surat`; SEP asal rawat jalan (`bridging_sep.jnspelayanan='2'`).
3. Bukti pengguna MJKN dari kunjungan asal (berlaku walau surat dibuat H+1 atau lebih):
   `bridging_surat_kontrol_bpjs.no_sep -> bridging_sep.no_rawat -> referensi_mobilejkn_bpjs.no_rawat` dengan `status='Checkin'`.
   Bila tidak ada: konfirmasi "Kunjungan asal bukan MJKN, pastikan pasien punya aplikasi", tercatat nama petugas.
4. `tgl_rencana > hari ini`. Hari ini atau lampau: tolak (pasien lewat loket biasa). Ini juga menjamin tidak ada balapan dengan service, yang hanya memproses tanggal <= hari ini.
5. Belum ada `referensi_mobilejkn_bpjs` dengan `nomorreferensi = no_surat` dan status 'Belum'/'Checkin' (kriteria sama dengan WS).
6. Belum ada `reg_periksa` pasien itu pada `tgl_rencana` di poli+dokter yang sama (kriteria "1 kali per tanggal, dokter, poli" milik WS).
7. Mapping dokter ada; poli ditemukan lewat join `maping_poli_bpjs` x `jadwal` (hari, dokter, jam praktek).
8. Kuota: `count(reg_periksa)` < `jadwal.kuota` pada tanggal itu.
9. Pra-cek VClaim lolos (bagian 3), dilakukan **paling akhir sebelum simpan**, agar data yang dibandingkan adalah data terbaru.

## 3. Pra-cek VClaim vs SIMRS
- Pakai ulang `BPJSSuratKontrolCek` (GET `/RencanaKontrol/noSuratKontrol/{no}`), bandingkan tgl rencana, kode dokter, kode poli, no SEP, no kartu. Tambah `isSama()` + mode senyap.
- Tambahan cek lokal: no kartu di VClaim = `pasien.no_peserta` pasien `NoRM`; NIK pasien tidak kosong (dikirim ke BPJS).
- Selisih apa pun -> batal, tampilkan dialog selisih. Gagal koneksi VClaim -> batal (jangan anggap sama).

## 4. Alur menu
1. Syarat 1-8.
2. Pra-cek VClaim (syarat 9).
3. Konfirmasi ke petugas: ringkasan poli, dokter, tanggal, perkiraan no antrean.
4. Bila ada `booking_registrasi` pasien pada `tgl_rencana` (dari `isBooking()`): pakai `no_reg`-nya dan set statusnya 'Terdaftar', supaya tidak ada dua jalur registrasi.
5. Transaksi (autocommit off):
   - no_reg = aturan `noRegPoli()`; `no_rawat` = tanggal/MAX+1 dengan coba ulang bila PK bentrok;
   - `nobooking` = YYYYMMDD + MAX+1 (6 digit) per `tanggalperiksa`, coba ulang bila PK bentrok;
   - INSERT `reg_periksa` (stts 'Belum', jam_reg = jam mulai jadwal, stts_daftar 'Lama', status_poli dihitung seperti WS);
   - INSERT `referensi_mobilejkn_bpjs` (status 'Belum', statuskirim 'Belum', `jeniskunjungan='3 (Kontrol)'`, `nomorreferensi=no_surat`, `pasienbaru='0'`, estimasi = jam mulai + no_reg x 5 menit dalam epoch ms pada **tgl_rencana**).
   - Gagal mana pun -> rollback semua.
6. `POST /antrean/add` (JSON lewat ObjectMapper). 200/208 -> `statuskirim='Sudah'`. Gagal -> biarkan 'Belum', service mengirim pada hari H; tampilkan pesan BPJS.
7. Tampilkan kode booking dan no antrean untuk disampaikan ke pasien (opsional cetak bukti).

## 5. Penjagaan setelah antrean dibuat
- **Ubah surat kontrol** (`BtnEdit`): bila ada antrean aktif untuk `no_surat` itu, tolak ubah tanggal/poli/dokter dengan pesan "Batalkan antrean MJKN dulu".
- **Hapus surat kontrol**: bila ada antrean aktif -> panggil `/antrean/batal` dan set `status='Batal'`, hapus `reg_periksa` no_rawat itu, isi `referensi_mobilejkn_bpjs_batal` (persis pola WS `batalantrean`, index.php ~851-861; hanya boleh bila status masih 'Belum', sesudah Checkin tidak bisa dibatalkan). Bila batal BPJS gagal -> hapus surat ditunda.
- **Menu tambahan** "Batalkan Antrean MJKN" pada baris yang sama.
- Pasien membatalkan dari aplikasi -> sudah ditangani WS `batalantrean` lewat `kodebooking` (perlu diuji, lihat bagian 7).
- Hari H: pasien check-in seperti booking MJKN biasa (DlgReg `BtnCheckin` / Referensi Pendaftaran MJKN). `jam_reg` dari check-in ([[mjkn_checkin_jamreg]]). SEP kontrol dibuat dari no_rawat yang sudah ada, bukan registrasi baru.

## 6. Database (jalankan sebelum jar baru)
`migrasi_antrean_surat_kontrol_20261207.sql`:
- `ALTER TABLE referensi_mobilejkn_bpjs ADD COLUMN sumber ENUM('app','surat_kontrol') NOT NULL DEFAULT 'app', ADD COLUMN petugas VARCHAR(25) NULL, ADD COLUMN pesan_bpjs VARCHAR(200) NULL;`
  (Default 'app' membuat baris lama tidak berubah. **Wajib dicek**: INSERT di `api-bpjsfktl/index.php` memakai `values(...)` tanpa daftar kolom, sehingga kolom baru akan membuatnya GAGAL. Pilihan: ubah INSERT PHP ke daftar kolom eksplisit (ikut rilis webservice), atau simpan log di tabel terpisah `referensi_mobilejkn_bpjs_sumber(nobooking PK, sumber, petugas, pesan_bpjs, waktu)`. **Disarankan tabel terpisah**: tidak menyentuh WS produksi.)
- Index `referensi_mobilejkn_bpjs(nomorreferensi)`.
- Setting `ANTREANMOBILEJKNSURATKONTROL` (getter `koneksiDB`, default `no`); produksi `databasesrv2.xml` diisi manual.

## 7. Celah yang belum bisa dipastikan dari kode (harus diuji/dikonfirmasi)
1. Apakah antrean yang dibuat RS lewat `/antrean/add` **muncul di aplikasi pasien** dan bisa di-check-in/dibatalkan dari aplikasi. Bila tidak, pasien harus check-in di loket (tetap jalan, hanya kurang nyaman).
2. Apakah BPJS menghitungnya sebagai capaian "Mobile JKN" atau sebagai antrean onsite. Cek di dashboard setelah uji 1 pasien.
3. Batas BPJS untuk tanggal periksa jauh ke depan (H+30 dst). Uji dengan surat kontrol beberapa minggu ke depan.
4. Nilai `JADIKANBOOKINGSURATKONTROLAPIBPJS` di produksi (langkah 4).
5. `bridging_sep.no_rawat` terisi untuk SEP rawat jalan lama (syarat 3).

## 8. File yang diubah
- `src/bridging/BPJSSuratKontrol.java` + `.form` (menu, `daftarAntreanJKN()`, `batalAntreanJKN()`, penjaga Edit/Hapus). Edit manual, `// [juli]`.
- `src/bridging/BPJSSuratKontrolCek.java` (`isSama()`, mode senyap).
- `src/fungsi/koneksiDB.java` (getter flag saja).
- `CATATAN_CUSTOM_JULI.md`.
- Semua query `PreparedStatement`; JSON lewat ObjectMapper.

## 9. Rencana uji (salinan DB, `select database()` = sikgitfeb dulu)
1. Mode kering (bangun JSON + data, rollback, tanpa kirim).
2. Selisih VClaim vs SIMRS -> ditolak. VClaim tidak bisa dihubungi -> ditolak.
3. Surat dibuat H+1 dari kunjungan MJKN -> lolos. Dari kunjungan onsite -> muncul konfirmasi.
4. `tgl_rencana` = hari ini -> ditolak.
5. Klik dua kali -> tidak dobel. Booking dari aplikasi dengan surat yang sama -> ditolak WS.
6. Kirim sungguhan 1 pasien -> cek dashboard dan aplikasi pasien (bagian 7 no.1-2).
7. Ubah surat -> ditolak; hapus surat -> antrean batal di BPJS dan lokal.
8. Hari H: check-in -> satu `reg_periksa`, taskid 3/4/5 terkirim oleh service.

## 10. Fase berikutnya
Rawat inap (surat kontrol pasca rawat inap), kirim massal, otomatis saat simpan.
