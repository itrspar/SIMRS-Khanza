# Rangkuman Perubahan SIMRS Khanza – Versi Juli (RS Parindu)

Diperbarui: 10 November 2026

Dokumen ini merangkum semua perubahan yang sudah dikerjakan di folder kerja `SIMRS-Khanza juli`.
Rincian teknis per file yang berasal dari master (upstream) ada di [CATATAN_CUSTOM_JULI.md](CATATAN_CUSTOM_JULI.md).

> **Status komit:** belum ada yang di-commit. Sesuai kesepakatan, komit dilakukan setelah produksi
> dinyatakan OK, satu komit per rilis dan diberi tag (mis. `rilis-20261103`). Komit itu sekaligus
> menjadi pembanding (basis 3-way) untuk update upstream berikutnya.

---

## 1. Status rilis singkat

| Paket | Isi | Status |
|---|---|---|
| `rilis_20261214b` (Clean & Build 14 Des 12:21, MD5 466258D6) | = rilis_20261214 + **port upstream sebagian 3288c0a57→cb98efd88 TANPA PCRA/ICRA**: escape JSON cache `.iyem` (139 form), kop RS di isi ekspor HTML (±865 form), SATUSEHAT Composition RME Psikologi/Psikologi Klinis/Medis IGD/Bayi Baru Lahir/Terapi Okupasi/Terapi Wicara/Gawat Darurat Psikiatri, report baru rptKegiatanFarmasi4–6. **Migrasi wajib dulu:** `update_port_upstream_20261214.sql` (140 kolom id_*, IF NOT EXISTS; cek no.28). Produksi: salin juga 6 berkas `report/rptKegiatanFarmasi4–6.jasper/.jrxml`. Uji sikgitfeb: kompil 946 java 0 error, [juli] 257=257, 19 form OK (Reg/Kasir/Kamar Inap/DlgUser/Billing/klaim), 17 query Composition OK; diuji pengguna di app dev. **DIPASANG 14 Des:** SQL 20261214 di produksi sik 7/7 OK (140 kolom), rilis + 6 report disalin ke Nextcloud (MD5 cocok), bat produksi RILIS=14b/RILIS_LAMA=14 (cadangan Aplikasi_baru_sebelum_20261214b.bat), Excel baris 315–317. |
| `rilis_20261214` (Clean & Build 14 Des 09:28) | = rilis_20261212e + `KlaimPola` (baru): saran kode cadangan dari pola koding koder RS (agregat 3.365 klaim iDRG final, tanpa data pasien; fitur obat/BHP, lab, radiologi, paket operasi, kata CPPT) + koreksi kode SJP yang lazim dibuang; dipakai `KlaimSaran`, `KlaimRangkuman`, `KlaimDaftarKerja`. Hanya SELECT berparameter. Tanpa SQL baru. md5 62D049E8…. | **DEV 14 Des (sikgitfeb):** 6 form OK (KlaimIDRG, Daftar Kerja, INACBGDataIDRG, DlgUser, Kasir Ralan, Kamar Inap), kirim tiruan 10/10, dialog = analisa 18/18, total 18/18, kasus 37/38 (Aff Implan), salin→kembalikan identik; KlaimPola 138 kunjungan tanpa galat (±2 ms/kunjungan; 0 saran karena master dev beda nama), uji sintetis: aturan & koreksi K05.29→K05.6 benar. **DIPASANG 14 Des** di Nextcloud (RILIS=20261214, LAMA=20261212e; md5 & ukuran cocok, pustaka 99/99, tabel klaim produksi 7/7; cadangan bat = `Aplikasi_baru_sebelum_20261214.bat`). Tanpa migrasi. Excel baris 313–314. |
| `rilis_20261212e` (Clean & Build 12 Des 14:13) | = rilis_20261212d + `DlgUser` Copy Hak Akses: hak akses tujuan dipotret sebelum salin (`bacaHakAkses`), dialog hasil menampilkan jumlah yang berubah + tombol "Batalkan perubahan" (`kembalikanHakAkses`) karena tabel `user` MyISAM tanpa rollback. Tanpa SQL baru. | **DEV 12 Des:** 5 form OK, kirim tiruan 10/10, dialog = analisa 18/18, salin Replace lalu kembalikan → sama persis dengan awal (1266 kolom). md5 jar 4EBF12BC…. **DIPASANG 12 Des sore** di Nextcloud (RILIS=20261212e, LAMA=20261210b; md5 & ukuran cocok, pustaka 99/99; cadangan bat = `Aplikasi_baru_sebelum_20261212e.bat`). Migrasi `migrasi_klaim_idrg_baru_20261210.sql` (7/7) + `migrasi_klaim_belajar_billing_20261212.sql` (1/1) dijalankan di produksi `sik` 12 Des, 7/7 tabel ada. Excel baris 307–312. |
| `rilis_20261212d` (Clean & Build 12 Des 13:45) | = rilis_20261212c + `DlgUser` Copy Hak Akses: klik kanan ikut memilih baris, sumber & tujuan dari id_user baris (bukan isian/indeks kolom), pilihan Replace/Merge, salin langsung di database (`salinHakAkses`, kolom dari metadata, id_user & password tidak disentuh). Tanpa SQL baru. Migrasi klaim 20261210 + 20261212 dijalankan ulang di sikgitfeb (idempoten, semua tabel ada). | **DEV 12 Des (ulang, sikgitfeb):** 5 form OK (DlgUser, KlaimIDRG, Daftar Kerja, Kasir Ralan, Kamar Inap), kirim tiruan 10/10, dialog = analisa 18/18, total 18/18, kasus 37/38, Copy Hak Akses Merge & Replace benar (1266 kolom). Catatan: tabel `user` MyISAM → uji salin tidak bisa di-rollback, 1 user dev ikut tersalin. Uji dev oleh user (belum produksi) |
| `rilis_20261212c` (Clean & Build 12 Des 12:36) | = rilis_20261212b + "Analisa dari Billing" belajar dari koreksi koder (`KlaimBelajarBilling`, tabel baru `idrg_billing_belajar`), item billing status dokter tanpa kata kunci kini = konsultasi (dulu prosedur non bedah), `KlaimIndikasi`. **SQL:** `migrasi_klaim_belajar_billing_20261212.sql` (CREATE TABLE IF NOT EXISTS; sudah ada di sikgitfeb; jar tetap jalan tanpa tabel, fitur belajar nonaktif). | **DEV 12 Des:** 5 form OK, kirim tiruan 10/10, dialog = analisa otomatis 18/18, total 18/18, kasus 37/38 (Aff/Angkat Implan oleh dokter kini konsultasi — akibat aturan baru). Uji dev oleh user (belum produksi) |
| `rilis_20261212b` (Clean & Build 12 Des 10:35) | = rilis_20261212 + "Analisa dari Billing" lewat dialog per item `KlaimDialogBilling` (baca billing dengan PreparedStatement, hanya SELECT; petugas memeriksa/memindahkan komponen, tebakan pasti vs perkiraan, Terapkan ke Tarif). Ubah juga KlaimIDRG, KlaimRangkuman, KlaimRepo, KlaimSaran. Tanpa SQL baru. | **DEV 12 Des:** kasus pemetaan 38/38; uji DB tertahan karena `setting/database.xml` mengarah ke server produksi (db `sik`), harness berhenti tanpa menulis. Uji dev oleh user (belum produksi) |
| `rilis_20261212` (Clean & Build 12 Des 09:28) | = rilis_20261211e + Daftar Kerja: kolom & filter "Tgl Masuk", tanda pasien meninggal (abu-abu tebal + hitungan), menu klik kanan baris (Buka klaim / Generate Berkas Klaim); form klaim: tombol "Berkas Klaim" + Lainnya > Generate Berkas Klaim (`KlaimPembuka`). Hanya paket `bridging/klaim`. Tanpa SQL baru. | **DEV 12 Des:** 5 form terbuka OK di sikgitfeb; uji kirim tiruan 10/10; tarif billing 38/38 + 18/18. md5 jar B6CD7079…. Repo bat RILIS=20261212 / LAMA=20261211e. **Uji dev oleh user (belum produksi)** |
| `rilis_20261211e` (Clean & Build 11 Des 11:15) | = rilis_20261211c + perubahan rilis_20261211d (detail iDRG + log grouper, status DC Kemkes vs BPJS, Hapus klaim, shortcut koding, polish tampilan) + **tarif 18 komponen otomatis dari billing** (`KlaimMuat.analisaTarifBilling`, kata kunci karena tarif RS tak bertag; tombol "Analisa dari Billing" dengan konfirmasi). Hanya paket `bridging/klaim`. Tanpa SQL baru. `rilis_20261211d` dilewati (jar diubah setelah ukuran dicatat → bat menganggap tak lengkap). | **DEV 12 Des:** 5 form terbuka OK di sikgitfeb; uji kirim tiruan 10/10; pemetaan tarif 38/38 kasus + 18/18 kunjungan cocok total. md5 jar 880006FB…. Repo bat RILIS=20261211e / LAMA=20261211c. **Uji dev oleh user (belum produksi)** |
| `rilis_20261211c` (11 Des pagi, Clean & Build 09:30) | = rilis_20261211b + Daftar Kerja: Kirim terpilih memakai kolom centang "Kirim" (hanya baris "Klaim final · belum terkirim") + kotak "Centang semua yang siap kirim" + jumlah di tombol; panel koding: lebar kolom Cari/Saran ikut isi (scroll samping), kolom saran "Alasan disarankan" berbahasa awam (`KlaimSaran`). Hanya paket `bridging/klaim`. Tanpa SQL baru. | **DEV 11 Des:** 5 form terbuka OK di sikgitfeb; uji kirim tiruan 10/10; tanda koneksi "terhubung". md5 jar 7F2114CD…. Repo bat RILIS=20261211c / LAMA=20261211b. **Uji dev oleh user (belum produksi)** |
| `rilis_20261211b` (11 Des pagi, Clean & Build 08:57) | = rilis_20261211 + Daftar Kerja Klaim: **Kirim terpilih** (`send_claim_individual` per baris, banyak baris) & **Kirim kolektif** (`send_claim`, maks 31 hari, konfirmasi semua klaim final ikut), tanda koneksi server E-Klaim (`KlaimIndikatorServer`, Daftar Kerja & form klaim), notifikasi "Encounter SatuSehat belum ada" dimatikan sementara. Hanya paket `bridging/klaim` yang berubah. Tanpa SQL baru. | **DEV 11 Des:** 5 form terbuka OK di sikgitfeb; uji kirim (pengirim tiruan, rollback) 10/10; tanda koneksi "terhubung" 5 ms. md5 jar 0192546C…. Repo bat RILIS=20261211b / LAMA=20261211. **Uji dev oleh user (belum produksi)** |
| `rilis_20261211` (11 Des pagi, Clean & Build 07:54) | = rilis_20261210c + form klaim iDRG baru lanjutan: isian awal kode dari SJP (`data_sjp`), Saran dx/px (`KlaimSaran`), Rangkuman & Analisa (`KlaimRangkuman`), penanganan galat E-Klaim (timeout 90 dtk, anti klik ganda), Proses cepat, ringkasan kanan; menu baru **Daftar Kerja Klaim iDRG** di frmUtama (`KlaimDaftarKerja`, hak akses `inacbg_klaim_baru_manual2` yang sudah ada). Tanpa SQL baru (tetap butuh `migrasi_klaim_idrg_baru_20261210.sql`). | **DEV 11 Des:** KlaimIDRG, KlaimDaftarKerja, INACBGDataIDRG, Kasir Ralan, Kamar Inap terbuka OK di sikgitfeb (form_baru_aktif=2). md5 jar 77F0B397…. Repo bat RILIS=20261211 / LAMA=20261210c. **Uji dev oleh user (belum produksi)** |
| `rilis_20261210c` (10 Des sore, Clean & Build 14:27) | = rilis_20261210b + form klaim iDRG/INACBG baru (paket `bridging.klaim`, 14 kelas; rancangan `RANCANGAN_FORM_KLAIM_IDRG.md`), menu IDRG Kasir Ralan/Kamar Inap lewat `KlaimPembuka` (`idrg_klaim_setting.form_baru_aktif`: 0 = form lama [bawaan], 1 = baru, 2 = tanya), form lama `INACBGDataIDRG`: petunjuk validasi SITB (E2066/E2004, pengingat diagnosa TB A15-A19). **SQL: `migrasi_klaim_idrg_baru_20261210.sql`** (6 tabel baru, idempoten; tanpa migrasi menu tetap form lama). | **DEV 10 Des:** migrasi sudah ada di sikgitfeb (6 tabel, 12 kunci, form_baru_aktif=0); INACBGDataIDRG, KlaimIDRG, Kasir Ralan, Kamar Inap terbuka OK. md5 jar 90045053…. Repo bat RILIS=20261210c / LAMA=20261210b. **Uji dev oleh user (belum produksi)** |
| `rilis_20261210b` (10 Des siang, Clean & Build 10:52) | = rilis_20261210 + label isian Bea Admin di panel Verifikasi Data Penjualan jadi "Bea Admin :" (hanya `DlgCariPenjualan` yang berbeda, dicek per class). Tanpa SQL. | **DEV 10 Des:** Data Penjualan & Penjualan terbuka OK di sikgitfeb. md5 jar 1CF9E518…. Repo bat RILIS=20261210b / LAMA=20261210. **DIPASANG 10 Des siang** di Nextcloud (md5 cocok, simulasi cek 10b & 10 LENGKAP; cadangan bat = `Aplikasi_baru_sebelum_20261210b.bat`); Excel baris 306. Dikomit 92f16bf2b (tag rilis-20261210b) |
| `rilis_20261210` (10 Des, Clean & Build 09:30) | = rilis_20261209 + unggah berkas faktur penerimaan tanpa webcam (`DlgCariPemesanan` + `webapps/penerimaanapotek/pages/unggah.php`), pesan aturan pakai kosong (Cari Penjualan), ganti depo muat ulang stok (`DlgCariObat`/`DlgCariObat2`), Periksa Lab: usulan tanda L/H + tawaran pelaporan kritis + perbaikan kolom tombol Nilai Kritis (`PenandaHasilLab` baru), PPN jual bebas default 0, Bea Admin di verifikasi penjualan + nota apotek (`NotaApotek2.php`, `kop_nota_juli.php`). Tanpa SQL migrasi. | **DEV 10 Des:** 7 form terbuka OK di sikgitfeb; uji parser L/H 9/9. Webapps: NotaApotek/NotaApotek2/kop_nota_juli SUDAH sama di laragon; `unggah.php` + `upload/.htaccess` (paket_webapps_20261209) dipasang ke laragon 10 Des (md5 sama; GET unggah.php 200, daftar folder upload 403 = .htaccess aktif). Uji dev user OK. **DIPASANG 10 Des** di Nextcloud (md5 jar 654D6556…, simulasi cek 10 & 09 LENGKAP; cadangan bat = `Aplikasi_baru_sebelum_20261210.bat`); Excel baris 299-305. Belum komit |
| `rilis_20261209` (Java 25, pustaka `lib_20261124`) | = rilis_20261208b + Antrean MJKN dari Surat Kontrol untuk kontrol pasca rawat inap (SEP ranap, bukti riwayat check-in MJKN 1 tahun, tolak SPRI) + optimasi query awalan PK (`AntreanMJKNSuratKontrol` saja) | **DIPASANG di Nextcloud** 9 Des 2026 pagi (md5 jar cocok; cadangan bat `cadangan_produksi_sebelum_20261124/Aplikasi_baru_sebelum_20261209.bat`; Excel baris 297-298). Paket `paket_produksi_20261209\`: Clean & Build 9 Des 07:19, khanza.jar 85.511.054 byte (md5 594B91E4…), 59.559 entri (0 hilang). Tanpa SQL. Peluncur: RILIS=rilis_20261209, RILIS_LAMA=rilis_20261208b. Belum dipasang |
| `rilis_20261208b` (8 Des sore, Clean & Build 14:44) | = rilis_20261208 + Surat Kontrol VClaim: baris hijau + tooltip untuk pasien yang sudah punya antrean Mobile JKN (Belum/Checkin; cocok no. surat atau pasien+tgl kontrol; asal HP/petugas), label keterangan; Batal Antrean memuat ulang daftar; anti dobel antrean antar PC (`GET_LOCK` per no. surat + cek ulang di transaksi). Tanpa SQL. | **DEV 8 Des:** BPJSSuratKontrol, Registrasi, Kasir Ralan terbuka OK di sikgitfeb; query status MJKN valid (dev tanpa data surat). Repo bat RILIS=20261208b / LAMA=20261208. **DIPASANG 8 Des sore** di Nextcloud (md5 jar 1A33C7BF…, simulasi cek 08b & 08 LENGKAP; cadangan bat = `Aplikasi_baru_sebelum_20261208b.bat`); Excel baris 295-296. Belum komit |
| `rilis_20261208` (8 Des, Clean & Build 07:40) | = rilis_20261207c + label SEP/TB jadi chip berwarna (`widget.ChipStatus` baru) di Registrasi, IGD, Kasir Ralan, Kamar Inap; jenis SEP "RJ Kontrol" bila `noskdp` terisi (`CacheSEP.jenisPelayanan`, query berparameter, cache `bridging_sep_v2.iyem`). Tanpa SQL (migrasi idrg 20261208 sudah terpisah). | **DEV 8 Des:** 6 form terbuka OK di sikgitfeb; uji chip & jenisPelayanan dengan data contoh OK. Repo bat RILIS=20261208 / LAMA=20261207c. **DIPASANG 8 Des** di Nextcloud (md5 jar 77CD7A69…, simulasi cek 08 & 07c LENGKAP; cadangan bat = `Aplikasi_baru_sebelum_20261208.bat`); Excel baris 293-294 (merge A/C292:294). Belum komit |
| `migrasi_idrg_lebar_kolom_20261208.sql` (8 Des, **SQL saja, tanpa jar baru** — ikut rilis berikutnya / dijalankan langsung) | Perbaikan galat "Data too long" saat grouping/Final iDRG: `idrg_diagnosa.icd10` varchar(5) → varchar(10) (kode ICD-10 ber-titik 6–7 karakter: 26.294 dari 40.806 kode > 5) + `idrg_topup.description` 100 → 255 (pencegahan). Kolom lain aman (deskripsi terpanjang ICD-10 ±293 ≤ 500, ICD-9 ±216 ≤ 255). | **DEV 8 Des:** SUDAH dijalankan di sikgitfeb (icd10 varchar(10), description varchar(255)). **PRODUKSI SUDAH 8 Des** (dijalankan petugas, semua statement OK); Excel baris 292. Jar lama ikut membaik. Belum diuji klik Final iDRG di aplikasi |
| `rilis_20261207c` (7 Des sore, Clean & Build 16:54) | = rilis_20261207b + BB terakhir pasien di info pasien 5 form resep (Peresepan Dokter, Resep Obat, Permintaan/Resep Pulang, Input Resep Pulang) — **hanya tampilan**: cetakan Resep Obat & riwayat obat resep pulang memakai nama tanpa BB (`namaTanpaBB()`). Sinkron upstream: semua baris `// [juli]` + pengaman `[juli]` di `sinkron-upstream.php`. Tanpa SQL. | **DEV 7 Des:** 7 form terbuka OK di sikgitfeb; uji DlgResepObat.setNoRm: layar "… \| BB: x kg", nama cetak tanpa BB. Repo bat RILIS=20261207c / LAMA=20261207b. **DIPASANG 7 Des sore** di Nextcloud (md5 jar D0D33ADF…, simulasi cek 07c & 07b LENGKAP; cadangan bat = `Aplikasi_baru_sebelum_20261207c.bat`); Excel baris 291. Belum komit |
| `rilis_20261207b` (7 Des sore, Clean & Build 15:36) | = rilis_20261207 **tanpa** alat Template/Kategori/Kolom baru hak akses (di-rollback, alur membingungkan; `CariKolomHakAkses` tetap) + isian User/Password Setup User ikut baris terpilih (`DlgUser` 1 baris `// [juli]`). Antrean MJKN Surat Kontrol tetap. Tanpa SQL baru (no.25 sudah). | **DEV 7 Des:** buka DlgUser, BPJSSuratKontrol, Kasir Ralan, Registrasi OK di sikgitfeb. Aplikasi_baru.bat repo RILIS=20261207b / LAMA=20261207. **DIPASANG 7 Des sore** di Nextcloud (md5 jar D3344E5B…, simulasi cek 07b & 07 LENGKAP; cadangan bat = `Aplikasi_baru_sebelum_20261207b.bat`); Excel baris 290. Belum komit |
| `rilis_20261207` (Java 25, pustaka `lib_20261124`) | Menu klik kanan Surat Kontrol VClaim "Daftar/Batal Antrean Mobile JKN" (`AntreanMJKNSuratKontrol`, bendera `ANTREANMOBILEJKNSURATKONTROL`, default no) + penjaga Hapus/Ganti/Cek Data VClaim; Setup User: alat cepat hak akses (kolom baru, kategori, template `setting/template_hak_akses.txt`) + isian user ikut baris terpilih | **DIPASANG di Nextcloud** 7 Des 2026 sore (SQL migrasi sudah dijalankan di produksi; md5 jar & template cocok; cadangan bat `cadangan_produksi_sebelum_20261124/Aplikasi_baru_sebelum_20261207.bat`; Excel baris 286-289). Bendera produksi `ANTREANMOBILEJKNSURATKONTROL` belum diisi (= no). Paket `paket_produksi_20261207\` (BACA_DULU.txt + petunjuk petugas): Clean & Build NetBeans 7 Des 13:17, khanza.jar 85.521.262 byte (md5 E2FE54F5…), 59.561 entri (+11 kelas baru, 0 hilang). **SQL wajib dulu:** `migrasi_antrean_surat_kontrol_20261207.sql` (cek no.25). Peluncur: RILIS=rilis_20261207, RILIS_LAMA=rilis_20261205b. **DEV 7 Des:** SQL no.25 SUDAH di sikgitfeb; isi jar rilis = dist 13:17 (CRC semua entri sama); buka DlgUser, BPJSSuratKontrol, Kasir Ralan, Registrasi OK di sikgitfeb. Belum dipasang produksi, belum diuji klik di aplikasi/BPJS |
| `rilis_20261205b` (Java 25, pustaka `lib_20261124`) | = rilis_20261205 + label "Versi: rilis_XXXX" di menu bar sebelah Tentang Program (`frmUtama.pasangLabelVersi()`) | **DIPASANG di Nextcloud** 5 Des 2026 sore: jar rilis_20261205 ditambal kelas `frmUtama*` saja (javac JDK 25; 59.550 entri & manifest identik), 86.381.309 byte; uji label + buka Kasir Ralan/Reg/Rawat Jalan OK di sikgitfeb. Tanpa SQL baru. Peluncur: RILIS=rilis_20261205b, RILIS_LAMA=rilis_20261205. Build NetBeans berikutnya sudah memuat perubahan ini. Belum dikomit |
| `rilis_20261205` (Java 25, pustaka `lib_20261124`) | Port upstream 4 Des (PCRA/ICRA Monitoring + Evaluasi Akhir, kolom SATUSEHAT Composition RME, ekspor massal HTML/WPS/Excel/CSV/Jasper) + port 4 Des sore 3288c0a57 (null-guard cetak, ekspor tanpa kolom P, panggilUrl2, LoadHTML) + tanda SEP BPJS di Kasir Ralan (kolom Jenis Bayar/No.Reg kuning = belum, biru = sudah terbit) | **DIPASANG di Nextcloud** 5 Des 2026 sore (SQL 20261204 sudah di produksi, cek no.24 SUDAH; + 10 report PCRA/ICRA & Apotek BPJS, 4 report lama dicadangkan). Uji dev OK: khanza.jar 85.475.847 byte (build NetBeans 5 Des 13:27, dibangun ulang setelah tanda SEP Kasir Ralan), 99 jar pustaka; uji buka 1059 form di sikgitfeb 1052 OK (6 timeout BPJS web service, 1 NPE lama Mata). **WAJIB SQL sebelum dipakai:** `update_port_upstream_20261204.sql` (cek no.24 `tools/cek_migrasi_produksi.sql`). Peluncur: RILIS=rilis_20261205, RILIS_LAMA=rilis_20261202b. Belum dikomit |
| `rilis_20261116` (Java 25, tahap 7) | Isi `rilis_20261112` + tahap 7 keamanan: iText 5 dibuang (`barcodes-8.0.5`), PDFBox/FontBox 2.0.37, commons-io 2.22.0 | Siap diluncurkan 16 Nov 2026 (khanza.jar 81.560.514 byte = build NetBeans 16 Nov 14:36, 99 jar, manifest = lib; uji tahap 7 lulus 7/7 di jar rilis). Salin ke Nextcloud: `rilis_20261116\`, `Aplikasi_baru.bat` (jre25 tidak berubah). **Tanpa SQL baru.** Cadangan otomatis: `rilis_20261112` (jre25) lalu `rilis_20261110` (jre17) |
| `rilis_20261112` (Java 25) | **Java 25** (folder `jre25`), tab RME Satu Sehat, BISHOP, tahap 5 lib (99 jar), FlatLaf 3.7.2, login baru, Riwayat Perawatan bertahap | Siap diluncurkan 14 Nov 2026 (khanza.jar 81.559.192 byte = build NetBeans 14 Nov 08:30, 99 jar; jre25 363 berkas). Yang disalin ke Nextcloud: `rilis_20261112\`, `jre25\`, `Aplikasi_baru.bat`, `report\rptFormulirPenilaianBishop.*`. DB: lihat bagian 5 |
| `rilis_20261110` (tahap 1–4) | **Java 17 + Spring 7.0.10** (tahap 4), dijalankan dengan JRE bawaan folder `jre17` | Siap diluncurkan (diuji di PC pengembang 10 Nov 2026; khanza.jar 163.608.978 byte, 194 jar; 6 jar tak terpakai dibuang, startup dipercepat) |
| `rilis_20261107` (tahap 1+2+3) | Driver MySQL 8.4 + KompatDriver, optimasi buka form, kalender baru, rapikan setting | Diluncurkan 7 Nov 2026. Kini cadangan otomatis (Java sistem / JDK 14) |
| `rilis_20261103` (tahap 1+2) | Upgrade pustaka rentan tahap 1+2 | Tidak lagi dipakai peluncur |

### Cara kerja `Aplikasi_baru.bat` (sejak 10 Nov 2026)
Ukuran `khanza.jar` dan jumlah jar yang benar dibaca dari `ukuran_jar.txt` di folder rilis
(baris 1 = ukuran dalam byte, baris 2 = jumlah jar). Untuk Java 17, jumlah berkas dan ukuran
`lib\modules` dibaca dari `jre17\ukuran_jre.txt`.

**Setiap kali `khanza.jar`, `lib\` atau `jre17\` diganti** (hasil build baru / patch Java), jalankan
`tools\perbarui_ukuran_rilis.bat` sekali di PC pengembang, lalu biarkan Nextcloud menyinkron.
Kalau langkah ini lupa, PC unit akan menjalankan rilis sebelumnya dengan pesan
"Folder ... belum lengkap". Untuk folder rilis lain, beri namanya sebagai argumen:
`tools\perbarui_ukuran_rilis.bat rilis_xxxx`.

1. Jika `rilis_20261110` **dan** `jre17` lengkap, rilis itu dijalankan dengan `jre17\bin\java.exe` (Java 17).
2. Jika salah satunya belum lengkap (misalnya Nextcloud masih menyinkron), yang dijalankan `rilis_20261107` dengan Java sistem (JDK 14).
3. Jika itu juga belum lengkap, yang dijalankan `khanza.jar` lama di folder induk.

Java 17 **tidak perlu dipasang di PC unit**: Liberica JRE 17.0.21 Full (dengan JavaFX, 368 berkas,
±270 MB) ikut tersinkron lewat Nextcloud di folder `jre17`. Patch Java berikutnya cukup mengganti
isi folder itu lalu menjalankan `tools\perbarui_ukuran_rilis.bat`. Folder `jre17` diabaikan git.

**Yang disalin ke Nextcloud untuk tahap 4:** folder `rilis_20261110\` (khanza.jar, lib, ukuran_jar.txt),
folder `jre17\` (termasuk ukuran_jre.txt), dan `Aplikasi_baru.bat` baru.

**Jendela aplikasi (perbaikan 8 Nov 2026).** Shortcut buatan `Buat_Shortcut_Aplikasi_baru.bat`
dulu disetel "Run: Minimized". Akibatnya jendela SIMRS ikut tersembunyi di taskbar, dan pengguna
mengira aplikasinya belum terbuka. Perbaikannya:
- Console tetap terlihat seperti `Aplikasi.bat` asli (`java -jar`), sehingga pesan "Koneksi Berhasil",
  error, dan "Notifikasi" bisa langsung dibaca untuk analisa. Menutup console juga menutup aplikasi.
- Saat pertama kali dijalankan, bat mengubah sendiri shortcut desktop lama yang menuju
  `Aplikasi_baru.bat` menjadi Normal, satu kali per pengguna. Penandanya ada di
  `%LOCALAPPDATA%\SIMRSKhanza\shortcut_normal.ok`. Shortcut baru langsung dibuat Normal.

**Rollback** ke rilis 7 Nov (JDK 14): salin `_backup_rilis_20261110/Aplikasi_baru.bat.rilis_20261107`
menjadi `Aplikasi_baru.bat`. Ke rilis 3 Nov: `_backup_rilis_20261107/Aplikasi_baru.bat.rilis_20261103`.
Source persis setiap rilis disimpan di `_snapshot_rilis_20261103/`, `_snapshot_rilis_20261107/`
dan `_snapshot_rilis_20261110/`.

**Shortcut di PC yang PowerShell-nya rusak (10 Nov 2026).** Di PC Poli Mata, `Buat_Shortcut_Aplikasi_baru.bat`
gagal dengan *"New-Object is not recognized"*, karena modul bawaan PowerShell tidak termuat (umumnya
variabel `PSModulePath` rusak). Kedua bat kini hanya memakai pemanggilan .NET langsung tanpa cmdlet,
dan sudah diuji pada kondisi modul tidak termuat.

Subproyek (service, antrian, anjungan) **tidak** ikut paket ini dan masih build lama dengan driver
5.1.47. Pengecualiannya `KhanzaHMSAnjunganMandiri`, yang sudah di-build 7 Nov dengan driver 8.4.

### Pustaka bersama `pustaka\lib_XXXX` (sejak 27 Nov 2026, berlaku mulai rilis berikutnya)
Sejak `rilis_20261124`, isi `lib\` setiap rilis identik (99 jar, md5 sama), sehingga setiap rilis
membawa ±83 MB salinan yang sama. Mulai rilis berikutnya, **folder rilis hanya berisi `khanza.jar` +
`ukuran_jar.txt`**. Jar library ada di satu folder bersama `pustaka\lib_XXXX\`, yang juga dipakai
service `_baru` (SatuSehat, Mobile JKN, Aplicare).

```
pustaka\lib_20261124\      99 jar + daftar_md5.txt   (isi TIDAK PERNAH diubah)
rilis_2026xxxx\khanza.jar   Class-Path -> ../pustaka/lib_20261124/...
rilis_2026xxxx\ukuran_jar.txt   baris 1 ukuran jar, baris 2 jumlah jar pustaka, baris 3 pustaka\lib_20261124
```

**Aturan:** folder pustaka yang sudah di produksi tidak boleh diubah. Kalau library berubah
(upgrade, tambah atau buang jar), buat pustaka **baru** (`lib_YYYYMMDD`). Rilis lama tetap memakai
pustaka lamanya, jadi rollback lewat `RILIS_LAMA` tetap aman, dan PC yang sedang menyinkron tidak
pernah memakai jar baru dengan lib setengah lama.

**Langkah rilis (PC pengembang)**, sesudah Clean & Build:
1. Hanya bila library berubah: `tools\buat_pustaka.bat lib_YYYYMMDD` (sumber `dist\lib`). Skrip
   menolak menimpa pustaka yang sudah ada bila isinya berbeda.
2. `tools\buat_rilis.bat rilis_YYYYMMDD lib_XXXX`: menyalin `dist\SIMRSKhanza.jar` menjadi
   `rilis_YYYYMMDD\khanza.jar` dan mengarahkan Class-Path ke pustaka (urutan jar tidak diubah).
   Setiap entri dicek: jar harus ada di pustaka dengan md5 sama seperti `dist\lib`. Kalau tidak,
   skrip berhenti dan meminta pustaka baru. Skrip ini juga menulis `ukuran_jar.txt`, jadi
   `perbarui_ukuran_rilis.bat` hanya perlu dijalankan bila `jre25` diganti (baris 3 tetap dipertahankan).
3. Ubah `RILIS` / `RILIS_LAMA` di `Aplikasi_baru.bat`. Salin ke Nextcloud dengan urutan
   **pustaka dulu, baru rilis + bat**. Kalau pustaka belum lengkap, bat otomatis menjalankan `RILIS_LAMA`.
4. Jangan menjalankan rilis baru langsung dari `dist\` hasil `buat_rilis`: `dist\SIMRSKhanza.jar`
   tetap memakai `dist\lib` seperti biasa, jadi Run di NetBeans tidak berubah.

**Peluncur:**
- `Aplikasi_baru.bat :cek`: bila `ukuran_jar.txt` punya baris 3, jar dihitung di folder pustaka itu.
  Tanpa baris 3 berarti rilis model lama yang membawa `lib\` sendiri (`rilis_20261126` dan sebelumnya
  tetap jalan).
- Service `_baru`: `DAFTAR_LIB=pustaka\lib_20261124 rilis_20261126\lib rilis_20261125b\lib rilis_20261112\lib`.
  Yang dipakai adalah folder pertama yang berisi ke-18 jar. Setelah pustaka ada di produksi,
  service tidak lagi bergantung pada `rilis_20261112`.
- `AntrianLoket2_baru.bat` **belum** pindah. `KhanzaAntrianLoket2.jar` masih memakai set lib lama
  (177 entri Class-Path, 112 di antaranya tidak ada di pustaka 99 jar), jadi tetap memakai
  `rilis_20261107\lib`. Antrian baru bisa pindah setelah dibuild ulang dengan lib dari pustaka.

**Uji 27 Nov 2026 (salinan di folder scratch, jar dan lib dari `rilis_20261126` produksi):**
- `CekPustaka` (URLClassLoader, jre25 produksi): rilis baru membaca 95 jar + 4 tanpa .class, persis
  sama dengan jar asli. Kelas utama, Spring, dan Jasper termuat. Kalau pustaka dihapus, kelas gagal dimuat.
- Isi jar selain manifest identik: 59.000 entri, CRC sama.
- `Aplikasi_baru.bat`: lengkap → rilis baru; 1 jar pustaka hilang, pustaka belum ada, atau khanza.jar
  belum tersinkron → `RILIS_LAMA` (model lama dengan `lib\`).
- Service SatuSehat dan Mobile JKN: pustaka ada → `pustaka\lib_20261124`; pustaka hilang →
  `rilis_20261126\lib`; semuanya hilang → pesan "Belum ada".
- Penolakan pustaka berubah (`buat_pustaka`) dan rilis dengan lib berbeda (`buat_rilis`) berhasil.
- Aplikasi sungguhan (login, laporan) **belum** dijalankan dengan model ini; uji di satu PC sebelum dipakai semua.

---

## 2. Keamanan (Security Self-Assessment BPJS)

### 2.1 Dokumen penilaian
- Dokumen terakhir: `Security Assessment RS Parindu_terisi_v9.docx`.
  - Checklist diganti simbol Wingdings 2 agar tampil di WPS maupun Word.
  - Poin 1.10 (library vulnerable): kalimat Spring diperjelas, yaitu angka 13C/20H = 7C/10H CVE
    yang sama, terhitung dua kali di spring-core dan spring-web. Celahnya ada di modul yang tidak
    disertakan aplikasi. Status: sedang diterapkan.
  - Poin 2.3: hasil uji ulang openssl 4 Nov 2026, server hanya menerima TLS 1.2.
  - Poin 2.5: **NOT PASS** (JDK 14 sudah tidak menerima pembaruan keamanan). Rencana: migrasi
    Java 17.
  - **Masih harus diisi user:** nama PIC TI, 2 tanggal target (Spring/Java 17), dan tanda tangan.

### 2.2 Upgrade pustaka rentan (poin 1.10)
Hasil pindai OWASP Dependency-Check:

| Tahap | Perubahan | Temuan Critical/High |
|---|---|---|
| Awal | 288 jar | 79 / 178 |
| Tahap 1 (3 Nov) | bcprov 1.54 → bcprov+bcutil-jdk18on 1.86, httpclient5 5.6.5, httpcore5(+h2) 5.4.4; karantina ant-1.7.1, itext-1.3.1, poi-excelant | 14 / 32 |
| Tahap 2 (3 Nov) | Karantina 10 jar POI 3.x/examples (poi-4.1.0 tetap dipakai) → 201 jar | 14 / 28 |
| Tahap 3 (4 Nov) | MySQL Connector/J 5.1.47 → 8.4.0 + lapisan `fungsi.KompatDriver` | 13 / 20 (sisa hanya Spring) |
| Tahap 4 (10 Nov) | Java 17 (Liberica 17.0.21) + Spring 5.3.39 → **7.0.10** (+ micrometer-observation/commons 1.16.8, commons-logging 1.3.5, jspecify 1.0.0) | **0 / 0** (sisa 30 Medium) |

Rincian `fungsi.KompatDriver` (dipasang juga di 21 salinan subproyek). Lapisan ini menyamakan
perilaku driver 8.x dengan 5.1:
- tanggal `0000-00-00` dikembalikan sebagai `null`;
- DATETIME diakhiri `.0`;
- angka DOUBLE/FLOAT memakai teks asli dari server;
- `getObject` DATETIME mengembalikan `Timestamp`;
- **(perbaikan 5 Nov)** statement tanpa tipe dibuat `TYPE_SCROLL_INSENSITIVE`, supaya pola
  `rs.last()/beforeFirst()` (dipakai di ±70 file) tidak error *"TYPE_FORWARD_ONLY"*.

Perubahan URL koneksi: ditambah `characterEncoding=Cp1252` (kecuali bridging LIS), dan `&amp;`
diganti `&`.

Hasil uji: paritas data 34 kueri / 593 kolom identik, jalur tulis identik, dan aplikasi
sungguhan dijalankan tanpa error di log.

**Tahap 4 (10 Nov 2026) – Java 17 + Spring 7.** Spring 6.2 dilewati karena dukungan gratisnya
berakhir 30 Jun 2026; Spring 7.0 tetap berbasis Java 17.
- Spring 6/7 hanya mendukung HttpClient 5. Pembuatan klien HTTP dipusatkan di
  `fungsi.KlienHttp.percayaSemua(sslContext[, timeoutMs])` (percaya semua sertifikat, hostname
  tidak dicek, sama seperti kode lama; `HostnameVerificationPolicy.CLIENT` wajib, karena bawaan
  HttpClient 5.4+ ikut memeriksa hostname lewat JSSE).
- 36 file bridging diubah otomatis oleh `_tahap4/ubah_httpclient5.py` (42 pembuatan klien,
  2 dengan timeout, 20 override `createHttpUriRequest` DELETE/GET-dengan-body dibuang karena
  HttpClient 5 mendukung body di semua metode). `ApiSatuSehat.Patch` memakai `HttpPatch` HttpClient 5.
  `DlgCariPermintaanRadiologi`: `setBufferRequestBody` (dihapus di Spring 7) diganti
  `BufferingClientHttpRequestFactory`.
- Classpath diubah oleh `_tahap4/ubah_classpath.py`. Jar Spring 5 tetap ada di `Lib/` karena masih
  dipakai subproyek. Cadangan: `_tahap4/cadangan/` (source 36 file + project.properties lama).
- **Uji:** kompilasi penuh 1.883 file di JDK 17 tanpa error; uji HTTP 9/9 (GET/POST/PUT/DELETE dengan
  body, 404, sertifikat self-signed, hostname tidak cocok, timeout, PATCH); 1.411 laporan Jasper
  (termasuk 128 groovy) hasilnya identik JDK 14 vs 17; 1.622 form dibangun, hasil identik JDK 14 vs 17
  tanpa error baru; aplikasi sungguhan jalan sampai "Koneksi Berhasil" lewat `Aplikasi_baru.bat`.
- **Membangun di NetBeans:** NetBeans 14 berjalan di JDK 14 sehingga tidak bisa mengompilasi
  terhadap Spring 7. Tambahkan platform JDK 17 (*Tools → Java Platforms → Add Platform* →
  `E:\development khanza\jdk-17.0.21.0.3-full`), lalu *Project Properties → Libraries → Java Platform*
  = JDK 17. Karena javac kini berjalan sebagai proses terpisah, `nbproject/project.properties` wajib
  berisi `javac.compilerargs=-J-Xss512m -J-Xmx4g`; tanpa itu Clean & Build gagal *StackOverflowError*
  (rangkaian string panjang di `DlgUser`). Build NetBeans 10 Nov 2026 sudah berhasil, isinya identik
  dengan build uji (58.402 entri, CRC sama), dan dipakai sebagai `rilis_20261110` (163.608.751 byte).
- **Audit pustaka Java 17 (jdeps):** 14 dari 200 jar memakai API internal JDK, tetapi tidak ada yang
  perlu diganti: calendar.jar hanya di UI Motif/Windows (aplikasi memakai FlatLaf), swingx hanya
  `AutoCompleteDecorator`, groovy/spring/webcam memakai `sun.misc` (masih diekspor), dan javafx di lib
  tertutup modul JavaFX bawaan JRE Full.
- **6 jar tak terpakai dibuang dari classpath & rilis (10 Nov 2026):** `rt.jar` (runtime Java 8, 66 MB),
  `editlivejavabean`, `sqleonardo-2009.03.rc1`, `rex-0.8.1`, `rex-20080421`, `jasperreports-1.3.1`.
  Tidak ada referensi di `src`; JAXB/activation tetap tersedia dari `jaxb-api-2.3.0`/`activation-1.1.1`.
  Jar tetap ada di `Lib/` (dipakai/aman untuk subproyek). Uji ulang di jre17: kompilasi 0 error,
  1.411 laporan & 1.622 form identik dengan sebelumnya, aplikasi jalan sampai "Koneksi Berhasil".
  `rilis_20261110` kini 194 jar, khanza.jar 163.608.619 byte (build ant JDK 17); cadangan sebelum
  pembersihan di `E:\development khanza\cadangan_rilis_20261110_sebelum_bersih_jar\`, classpath lama
  di `_tahap4/cadangan/project.properties.sebelum_bersih_jar`.
- **Startup dipercepat (10 Nov 2026):** di `frmUtama`, `DlgPermintaanKonsultasiMedik` dan `INACBGHybrid`
  (JavaFX + WebEngine) tidak lagi dibuat saat aplikasi dibuka, tetapi saat menunya pertama dipakai
  (`getKonsulMedik()`, `getInacbgKlaim()`). `SIMRSKhanza.main` memanggil `Platform.setImplicitExit(false)`
  agar JavaFX tetap hidup seperti sebelumnya. Hasil ukur (selang-seling, 6 putaran): jendela muncul
  0,2 detik lebih cepat, `frmUtama` dibangun ±0,3 detik lebih cepat, RAM saat startup turun ±43 MB.
  Uji: kompilasi 0 error, 1.622 form identik, dialog lazy & JavaFX buka-tutup-buka lulus, aplikasi
  jalan sampai "Koneksi Berhasil". AppCDS dan opsi G1 juga diuji tetapi tidak dipakai (hemat ≤5%,
  tidak sepadan). Cadangan: `_tahap4/cadangan/*.sebelum_lazy`,
  `E:\development khanza\cadangan_rilis_20261110_sebelum_lazy\`. Import `MappingJackson2HttpMessageConverter`
  yang tidak terpakai di `RMRiwayatPerawatan` juga dihapus (peringatan `[removal]` hilang).
- **Tahap 5: sisa Medium (13 Nov 2026, dev, masuk `rilis_20261112`):** scan ulang di Java 25 masih
  0C/0H/33 Medium (16 pustaka), sama dengan Java 17; naik ke Java 25 sendiri tidak membuka upgrade baru.
  - Naik versi (unduh Maven Central, SHA-1 dicek, di `E:\development khanza\unduh_tahap5\`): pdfbox &
    fontbox 2.0.13 → 2.0.36, commons-lang3 3.4 → 3.20.0, commons-codec (4 salinan: 1.10, 1.12,
    `org-apache-commons-codec`, `js_` 1.3) → satu 1.22.0, xercesImpl 2.7.0 → 2.12.2, junit 4.12 → 4.13.2.
  - Dikeluarkan dari classpath & rilis (jar tetap di `Lib/` untuk subproyek): preflight, xmpbox,
    pdfbox-tools, pdfbox-debugger, castor-1.2, commons-javaflow, fluent-hc & httpclient-win 4.5.1,
    jquery-3.3.1.jar, commons-httpclient 3.1 (2 salinan), dan modul desainer iReport
    `com-jaspersoft-ireport(-jasperserver).jar` — manifest kedua jar itu diam-diam menarik castor,
    javaflow, codec 1.3 & httpclient 3 dari `Lib/` ke classpath javac (75 error `encodeBase64String`).
  - Kode: 12 pemanggilan `GetMethod`/`executeMethod` (QR dokter & implan) di `RMRiwayatPerawatan`
    diganti `fungsi.KlienHttp.panggilGet(url)` (HttpClient 5, sinkron, isi dibuang, timeout 30 dtk,
    tetap melempar IOException); field tak terpakai di `RMRiwayatPenunjang` dibuang.
  - Skrip `_tahap5/ubah_classpath.py`, cadangan `_tahap5/cadangan/`,
    `E:\development khanza\cadangan_rilis_20261112_sebelum_tahap5\`.
  - Hasil: **0C/0H/6 Medium (3 pustaka)** di `laporan_dc_tahap5/`; lib 194 → 178 jar, khanza.jar
    163.521.536 byte. Sisa: poi-4.1.0 (3), itextpdf-5.5.13.6 (2, versi iText 5 terakhir), dan
    CVE-2026-33929 di pdfbox-2.0.36 yang sebenarnya untuk contoh `ExtractEmbeddedFiles` paket
    pdfbox-examples (tidak dipakai; perbaikan 2.0.37 belum rilis).
  - Uji (JDK 25): build ant 0 error; 1.411 laporan & 1.627 form hasil identik dengan rilis sebelumnya
    (error yang sama sudah ada sebelumnya); uji khusus 15/15 (merge/render PDFBox, Jasper→PDF→merge,
    JAXP = Xerces 2.12.2, codec, lang3, `panggilGet` 200/404/port mati); QR `generateqrcode.php`
    terbentuk lewat `panggilGet`.
- **Pemeliharaan: rilis ramping + FlatLaf 3.7.2 (13 Nov 2026, dev, masuk `rilis_20261112`):**
  - **79 jar dikeluarkan** dari classpath & rilis (`_tahap6/bersih_lib.py`), hanya yang lolos dua saringan:
    tidak dirujuk `khanza.jar` atau jar terpakai (jdeps -R) **dan** tidak pernah dimuat saat uji 1.411
    laporan + 1.627 form + uji tahap 5 (`-Xlog:class+load`). Isinya alat desainer iReport/SceneBuilder/
    Jasperserver/mondrian, jar javadoc & sources, duplikat JavaFX (sudah ada di jre25), dan pustaka lama tak
    terpakai (jackson 1.x, hsqldb, icepdf, jsch, poi-ooxml, jdt-compiler 3.1.1, xml-apis ganda, dll.).
    Sengaja DIPERTAHANKAN walau tak terdeteksi: jar resource (font Jasper, iTextAsian, resources_en, requirejs),
    groovy & rhino (128 laporan groovy, 44 javascript), RXTX/comm (smslib), activation, jaxb-core/impl.
  - Resource sampah dikecualikan saat build (`build.classes.excludes` += `*.psd, *.zip, *.swf, Thumbs.db,
    *.tmp.*`; berkas di `src` tidak dihapus agar sinkron upstream tidak bentrok).
  - `jar.compress=true`: diukur selang-seling, startup +0,07 s (+2%) dan buka form pertama +0,08 s, tetapi jar
    163,5 → 81,5 MB.
  - FlatLaf 2.6 → **3.7.2** (bukan 3.8 yang baru 9 hari). Tampilan dibandingkan per piksel: menu bar
    1 piksel lebih tinggi, form lain beda 0–0,65% (kotak legenda berkedip).
  - Hasil: folder rilis ±304 → 163 MB (khanza.jar 81.522.906 byte, lib 178 → 99 jar). Laporan & form
    identik dengan rilis sebelumnya; uji tahap 5 15/15; Dependency-Check tetap 0C/0H/6 Medium
    (`laporan_dc_ramping/`). Dua laporan PPI suhu yang dikompilasi saat jalan tetap gagal seperti sebelumnya
    (kini karena ECJ lama tak bisa membaca JDK modular, bukan bentrok jdt) — padahal `.jasper`-nya ada.
    **Diperbaiki 13 Nov:** `pastikanJasper()`/`pastikanJasperGrafik()` di `inventaris/PpiSuhuKulkas` dan
    `PpiSuhuRuangan` kini memakai `.jasper` jadi bila ada (tidak lagi membandingkan tanggal dengan `.jrxml`,
    yang bisa terbalik akibat sinkron Nextcloud) dan hanya mencoba kompilasi bila `.jasper` tidak ada (gagal →
    pesan "Compile Report" + log `Notifikasi`). Diuji 4 laporan × 3 kondisi (jrxml lebih baru / jasper
    hilang / normal); kelas ditambal ke `rilis_20261112\khanza.jar` (82.452.836 byte). Mengubah laporan PPI
    berarti `.jasper` harus dikompilasi ulang di Jaspersoft Studio/iReport dan ikut disalin.
  - Cadangan: `_tahap6/cadangan/`, `E:\development khanza\cadangan_rilis_20261112_sebelum_ramping\`.
- **Tahap 7: 6 Medium → 3 Medium (16 Nov 2026, masuk `rilis_20261116`):**
  - iText 5.5.13.6 (CVE-2022-24196/24197) **dibuang**. Dua pemakainya dipindah ke iText 8 yang sudah ada:
    `GenerateBerkasKlaim.mergePdfFiles` (PdfMerger) & `convertImageToPdf` (layout; tinggi gambar memakai sisa
    ruang nyata karena paragraf iText 8 bermargin), QR `PartografWebCetak.qr` (+ `barcodes-8.0.5.jar`,
    diperbesar nearest-neighbor). Uji 7/7: gabung 3+2 halaman & urutan, gambar→PDF 1 halaman A4 + judul,
    matriks QR iText 8 identik dengan iText 5 (2 kasus, beda 0 modul).
  - PDFBox/FontBox 2.0.36 → **2.0.37** (CVE-2026-33929, perbaikan 2.0.36 belum lengkap).
  - commons-io 1.3.1 → **2.22.0** (src hanya memakai `FileUtils.readFileToByteArray`; commons-compress 1.27
    memang butuh 2.x).
  - **POI tetap 4.1.0.** POI 5.5.1 dicoba lalu dibatalkan: JasperReports 6.8.0 memanggil
    `HSSFFont.getIndex()` bertipe `short` (POI 5: `int`) → `NoSuchMethodError` di **semua** ekspor XLS
    (1.379/1.379 laporan). 3 CVE POI sisa (CVE-2019-12415 XSSFExportToXml, CVE-2022-26336 HMEF,
    CVE-2025-31672 parser OOXML) **tidak dapat dieksploitasi**: kelas yang rentan (poi-ooxml, poi-scratchpad,
    xmlbeans) tidak ada di lib, src tidak memakai POI, dan POI hanya dipakai Jasper untuk *menulis* XLS.
    Menutupnya butuh upgrade JasperReports 6.8 → 6.2x (tahap terpisah, uji 1.412 laporan).
  - Uji: kompilasi 1.898 file 0 error; ekspor XLS 1.412 laporan lama vs baru identik (status, struktur sel,
    teks; beda hanya alamat objek `NativeDate@…` yang memang acak tiap jalan); Dependency-Check
    0C/0H/**3 Medium** (`laporan_dc_tahap7/`, data NVD lokal 13 Nov karena API NVD sedang 503).
  - Lib tetap 99 jar (−itextpdf-5.5.13.6, +barcodes-8.0.5). Alat: `_tahap7/ubah_classpath.py`, cadangan
    `_tahap7/cadangan/project.properties.sebelum_tahap7`. Jar unduhan (SHA-1 cocok Maven Central):
    `E:\development khanza\tahap6_unduh\`.

### 2.3 Server
- **Server lama:** PHP 8.3.36 dikompilasi manual ke `/opt/php83` (22 Okt 2026) untuk menutup
  celah PHP2Shell. Panduan dan cara rollback ada di
  [PANDUAN_PHP83_SERVER_LAMA.md](PANDUAN_PHP83_SERVER_LAMA.md).
- **Server baru:** Mint 22.3 / MariaDB 10.11 / PHP 8.3. Rencananya replikasi memakai
  mysqldump. Masih terbuka: ufw, ssh, unattended-upgrades, dan cutover.

### 2.4 Keamanan webapps (11 Nov 2026)
Hasil audit lengkap: [AUDIT_KEAMANAN_WEBAPPS_20261111.md](AUDIT_KEAMANAN_WEBAPPS_20261111.md).
**Tahap 1 (tanpa dampak ke SIMRS Java, tanpa rilis jar)** diterapkan ke `webapps/` di repo dan ke
webapps dev laragon (`C:\laragon\www\webapps`). **Belum disalin ke server.**
- `upload.php`: hanya menerima folder `berkasrawat/pages/upload/` dan berkas `.pdf` yang
  benar-benar PDF (diawali `%PDF`). Nama berkas di-`basename`; nama yang mengandung `.php` dan
  sejenisnya ditolak (403). Pemakai: BPJSDataSEP dan DlgResepObat.
- `imagefreehand/upload.php`: hanya folder `PenandaanOperasi/imagemarking`,
  `assesmentmedisigd/imagemarking`, `assesmentmedismata/imagemarking`, `tindakanrehab`, dan
  berkas `.png` yang benar-benar PNG. Pemakai: 5 form di `src/freehand/`.
- `*/conf/command.php` (56 modul): `formProtek()` kini membaca `$_REQUEST['act']`, sama dengan
  `actionPages()`, sehingga login tidak bisa lagi dilewati dengan mengirim `act` lewat POST.
  Halaman yang dulu lupa dilindungi ditambahkan: berkasrawat `HomeAdmin`; penggajian `ListPeg`,
  `InputRj`, `DetailTindakanRj`, `InputRiwayatGaji`, `InputRiwayatKinerja`,
  `ListCariRiwayatPencapaian`, `InputRiwayatPencapaian`; presensi `ListArtikel`, `InputArtikel`;
  billing `InputBilling`, `DetailReg` (billing tak punya `index.php`, jadi hanya untuk
  konsistensi). `ListPerpustakaanPenelitian` **sengaja dibiarkan terbuka**, karena dibuka langsung
  oleh `PerpustakaanPenelitian.java`.
- `partograf/partograf_api.php`: CORS `*` diganti dengan same-origin (laragon sudah begitu).
- Pengujian di laragon:
  - akses tanpa login lewat GET dan POST diblokir;
  - akses sesudah login cara SIMRS tetap terbuka (INACBG, berkasrawat, penggajian level admin
    dan user);
  - unggahan sah (PNG; PDF dengan nama gaya SEP/RESEP berisi titik, koma, petik) diterima;
  - `shell.php`, berkas PHP yang dinamai `.png`/`.pdf`, `x.php.png`, dan `doc=../..` ditolak
    (403);
  - PHP lint lolos untuk semua berkas.
- Skrip: `_keamanan_webapps/patch_webapps.py` (idempoten, bisa uji kering). Cadangan:
  `_keamanan_webapps/cadangan/{repo,laragon}/`.
- **Tahap 2 (11 Nov 2026, juga tanpa dampak ke SIMRS Java):**
  - 27 `*/pages/storeImage*.php` (tanda tangan persetujuan/penolakan) kini wajib sesi modul
    (`ses_admin_<modul>` dari `cekUser()`). Tanpa sesi ditolak 403 dengan pesan "Sesi sudah habis
    ..., data TIDAK disimpan".
  - Halaman kamera pemanggilnya diberi ping `../sesi_keepalive.php` tiap 5 menit (berkas baru di
    akar webapps), supaya kios tanda tangan yang lama terbuka tidak kehilangan sesi. Polanya sama
    dengan penyerahanresep.
  - 8 `storeImage` lain sudah mengecek sesi sendiri, jadi tidak diubah.
  - Uji di laragon: tanpa sesi 403; jalur kios `persetujuanumum/login.php?iyem=` → Kamera →
    storeImage tetap diproses; keepalive OK. Tidak ada sisa data uji di DB dev.
  - Skrip `_keamanan_webapps/patch_storeimage.py`.
- **Kunci `iyem` (11 Nov 2026), sudah diganti di laragon dev:**
  - `secret_key`/`secret_iv` di `conf/conf.php` diganti dengan nilai acak. Kunci di salinan server
    `bc202604012330/` masih nilai bawaan Khanza (dicek lewat hash).
  - Uji: token lama ditolak, token baru (dibuat portal) diterima; `antrianfarmasi.php`, `bed5.php`,
    `poli.php`, `jadwaloperasi.php` HTTP 200.
  - TV dashboard (`E:\dashboard\DashboardKiosk.ps1` → `http://192.168.9.9/mlite/webapps/antrianfarmasi.php`)
    tidak memakai `iyem`, jadi tidak terpengaruh. Hanya bookmark `*/login.php?iyem=` atau
    `antrian.php?iyem=` lama yang perlu dibuka ulang lewat portal `webapps/index.php`.
  - Repo `webapps/conf/conf.php` sengaja tidak diubah, karena server punya conf sendiri.
  - Di server (webapps ada di `/var/www/html/mlite/webapps/`), cadangkan dulu lalu ganti:
    ```bash
    sudo cp -p /var/www/html/mlite/webapps/conf/conf.php ~/conf.php.sebelum_kunci_20261111
    sudo env K=$(openssl rand -hex 32) IV=$(openssl rand -hex 32) perl -0pi -e 's/(\$secret_key\s*=\s*)\x27[^\x27]*\x27/$1\x27$ENV{K}\x27/; s/(\$secret_iv\s*=\s*)\x27[^\x27]*\x27/$1\x27$ENV{IV}\x27/' /var/www/html/mlite/webapps/conf/conf.php
    sudo /opt/php83/bin/php -l /var/www/html/mlite/webapps/conf/conf.php
    ```
    Perintah ini hanya mengganti pasangan kunci pertama, yaitu di dalam `encrypt_decrypt()`.
    Fungsi `encrypt()`/`decrypt()` di bawahnya tidak dipakai webapps, jadi dibiarkan. Hasilnya
    sudah diuji pada salinan conf: hanya 2 baris yang berubah, lint OK.
- **Ditunda (berdampak, perlu dijadwalkan):**
  - kredensial hybrid: harus serentak dengan `database.xml` semua PC;
  - login API partograf: perlu ubah `HelperPartograf.java` + rilis jar;
  - password di URL Java, TLS DB.
- **Salinan liar di laragon** (tidak ada di repo; cek apakah ikut ada di server, lalu hapus):
  - `penyerahanresep/pages/storeImage - Copy.php` dan `ajax_handler - Copy - Copy.php`, tanpa
    cek sesi;
  - `kamera - Copy*.php`, `*- Copy*.php`, `*_ori.php`, `lembar2ori.php`.
- **Salinan server `bc202604012330/` (April 2026):**
  - `upload.php` dan `imagefreehand/upload.php` identik dengan versi rentan;
  - ada berkas liar `bed5-ori.php`, `data_antrianfarmasi_old.php`, `data_jadwal_kamar-ori.php`,
    `partograf/lembar2ori.php`, `poliori.php`, yang sebaiknya dihapus di server.
- **Laragon disamakan dengan repo (11 Nov 2026):**
  - `C:\laragon\www\webapps` kini identik dengan `webapps/` repo (versi terakhir yang disinkron),
    kecuali nilai dev di `conf/conf.php` (DB `sikgitfeb`, kredensial hybrid dev, kunci `iyem` baru)
    dan berkas data/gambar.
  - 178 berkas baru, 176 ditimpa; 18 berkas kode khusus laragon dihapus, yaitu salinan `* - Copy*`,
    `*_ori`, `conf2/conf.php`, `antrian2.php`, `dokterdankamar.php`,
    `billing/LaporanBuktiKasKeluar.php`, dan partograf laragon yang lebih baru.
  - Semuanya ada di cadangan penuh `E:\development khanza\cadangan_laragon_webapps_20261111\`.
  - Lint 1.068 PHP lolos; halaman utama HTTP 200. Skrip: `_keamanan_webapps/samakan_laragon.py`.

### 2.5 Partograf: tautan bertanda tangan + sesi (11 Nov 2026, dev)
Kajian: [_keamanan_webapps/KAJIAN_PARTOGRAF.md](_keamanan_webapps/KAJIAN_PARTOGRAF.md). Dipasang di
versi live (repo) dan diuji di laragon. **Jar rilis belum diubah.**

> **DIBATALKAN SEMENTARA (11 Nov):** versi repo ternyata lebih lama dari server. Salinan server
> 21–22 Okt (`E:\bc202610212330`) memakai partograf versi 9 Jul (perbaikan `hapus_data_kala12`).
> `lembar1/2.php` + `partograf_api.php` di repo & laragon dikembalikan ke versi server;
> `sesi_partograf.php`/`ping.php` dilepas. Versi HMAC disimpan di
> `_keamanan_webapps/cadangan/partograf_hmac_20261111/`. Partograf ditahan sampai modul partograf
> RS lain dikaji. Bila dilanjutkan, patch dipasang ulang di atas versi 9 Jul
> (`patch_partograf.py`). `HelperPartograf.java` di repo masih versi HMAC (parameter tambahan
> diabaikan PHP lama, jadi aman), jar belum di-rebuild.
- **Java `HelperPartograf.java`:** semua tautan (`bukaLembar1/2`, `getUrl*`, `getUrlCetak*`) kini
  `&exp=&mode=edit|cetak&sig=`, dengan `sig` = HMAC-SHA256(`no_rawat|nip|exp|mode`, `PASHYBRIDWEB`).
  Tautan edit berlaku 15 menit, tautan cetak (Riwayat Perawatan, Berkas Klaim) 12 jam.
- **`webapps/partograf/sesi_partograf.php` (baru):**
  - verifikasi tautan dan sesi per `no_rawat`; `nip` diambil dari sesi;
  - sesi habis sesudah 2 jam tanpa aktivitas, mode `B` (aktivitas = ketik/klik/gulir; bisa diganti
    `A` = selama halaman terbuka);
  - saklar `PARTOGRAF_WAJIB_TOKEN` (`false` = mode transisi, URL lama masih diterima dan dicatat di
    log PHP).
- **`ping.php` (baru):** dipanggil halaman tiap 5 menit.
- **`lembar1.php`, `lembar2.php`:** penjaga di awal halaman; tautan cetak hanya-baca; skrip ping;
  saat sesi habis muncul pita merah dan isian di layar **tidak dihapus**.
- **`partograf_api.php`:**
  - penjaga di awal (tanpa sesi → 401 `SESI_HABIS`; sesi cetak menulis → 403 `HANYA_BACA`);
  - `nip` di body dipaksa dari sesi;
  - `hapus_semua` dan `hapus_catatan_persalinan` hanya oleh pemilik data.
- **Uji di laragon** (harness Java memakai `HelperPartograf` baru + `database.xml` dev):
  - mode transisi 13/13, mode wajib 7/7;
  - PDF cetak Lembar 1 (landscape) dan Lembar 2 lewat Edge headless berisi partograf; tautan palsu
    menghasilkan halaman penolakan.
- Skrip: `_keamanan_webapps/patch_partograf.py`. Cadangan: `_keamanan_webapps/cadangan/repo/partograf/`.
- **Urutan rilis:**
  1. webapps baru (mode transisi);
  2. jar baru;
  3. sesudah log PHP tidak lagi mencatat "akses TANPA tanda tangan", ubah
     `PARTOGRAF_WAJIB_TOKEN` ke `true`.
- **Catatan DB dev:** tabel `partograf_observasi_kala4` tidak ada di `sikgitfeb` (`load_partograf`
  dan `hapus_semua` error 500). Ini masalah skema dev, bukan patch; cek juga di produksi.
- **Insiden uji (11 Nov):** satu uji awal memanggil `hapus_semua` pada mode transisi (perilaku
  lama) dan menghapus 4 baris partograf satu pasien di DB **dev**. Baris itu dipulihkan dari dump
  `sikgitfeb3.sql` (8 Agu 2026, skema sama). Perubahan sesudah 8 Agu pada pasien itu (bila ada)
  tidak bisa dikembalikan. Uji sesudahnya memakai snapshot dan aksi yang tidak merusak.

---

## 3. Performa & tampilan

### 3.1 Tema FlatLaf "TemaKhanza" (28–29 Sep 2026)
- Tema baru `src/widget/TemaKhanza.java` menggantikan Nimbus. Aksennya teal-biru `#2E6FA0`.
- Widget dirampingkan: Button tanpa kotak, CekBox, ComboBox, ScrollPane, Table, TabPane,
  TextBox, TextArea, dan PasswordBox. Dulu setiap konstruktor widget memanggil `setLookAndFeel`,
  sehingga pembuatan komponen ±3,4x lebih lambat.
- Warna tabel diseragamkan lewat `fungsi/WarnaKhanza`:
  - baris belang memakai zebra netral;
  - warna status tetap dipakai;
  - "Meninggal" berwarna abu-abu tebal;
  - kontras otomatis diuji (54 sel → 0 sel di bawah 4,5).
- Strip keterangan warna (`fungsi/KeteranganWarna`) dipasang di DlgReg, DlgIGD, dan DlgKasirRalan.
- Tampilan login dan dialog Perlindungan Data Pribadi dimodernkan.
- Jebakan FlatLaf yang sudah diperbaiki:
  - menu bar menyatu dengan title bar sehingga 3 menu hilang;
  - tombol bulan/tahun di kalender hilang;
  - garis tabel hilang (perlu `intercellSpacing 1,1`).
- **Login baru untuk FlatLaf 3 (13 Nov 2026):** tata letak dipindah ke kelas baru
  `simrskhanza.TampilanLogin`; komponen & logika tetap di `frmUtama` (captcha, `LoginGuard`, hak akses,
  tombol mata). Kolom ID user/password kini `JPasswordField` standar (dulu `widget.PasswordBox` turunan
  `usu...PasswordBox` yang menggambar kapsul bergaris hitam sendiri; `.form` ikut diubah), dengan ikon,
  teks petunjuk, garis tipis + fokus biru. Tombol mata di dalam kolom password, captcha sebaris
  (gambar 150×40 + ganti kode + kolom), peringatan Caps Lock, footer versi Java + tanggal rilis.
  Pesan galat (ID/password kosong, captcha salah, login gagal, akun dikunci) tampil di dalam kartu,
  bukan JOptionPane, dan hilang saat mengetik lagi. Tombol "Masuk"/"Saya Mengerti" bukan lagi
  `borderless` (FlatLaf 3 tidak menggambar latar tombol borderless). Diuji: render, kosong, captcha
  salah, 3× gagal + kunci (ID uji, baris `login_gagal` dihapus), tanpa dialog yang muncul. Belum diuji:
  login berhasil (perlu akun) dan peringatan Caps Lock di layar nyata. Cadangan
  `_tahap6/cadangan/frmUtama.*.sebelum_login_baru`; skrip `_tahap6/pasang_login_baru.py`.

### 3.2 Optimasi buka form (5 Nov 2026)
Diukur dengan profil JFR, bukan ditebak:

| Perubahan | Hasil |
|---|---|
| `koneksiDB`: 191 getter dulu mem-parse ulang `setting/database.xml` setiap dipanggil. Sekarang di-cache dan dimuat ulang otomatis bila berkas berubah (dicek paling sering tiap 2 detik) | 7 form: 6,5–9,2 s → 0,8–1,1 s; DlgReg 1,45–2,55 s → ~0,15–0,4 s |
| 68 tempat di 62 file lain membaca `database.xml` sendiri, kebanyakan **tanpa buffer** (~90 ms per baca, stream tidak ditutup). Sekarang `prop.putAll(fungsi.koneksiDB.setting())`; `modem.xml`/`noname.xml` diberi buffer | DlgPemberianObat 121 → 22 ms, DlgPenggajian 98 → 7 ms, DlgCariReturBeli 113 → 15 ms; getter folder/apotek `sekuel2` ±98 ms → <1 ms |
| `widget.Tanggal` ditulis ulang: popup kalender lazy dan digambar sendiri (hari/bulan/tahun, bahasa Indonesia, Minggu pertama, tombol "Hari ini") | 3,2–4,1 ms → 1,6 ms per buah (2.561 pemakaian) |

Uji kesamaan: 190 getter setting lama vs baru cocok, 8 getter `sekuel2` cocok, dan perilaku
Tanggal sama dengan versi lama. Hal yang dicoba tapi tidak dipakai: AppCDS JDK 14 (tidak layak).

### 3.3 Riwayat Perawatan tampil bertahap (14 Nov 2026)
`RMRiwayatPerawatan` tab "Riwayat Perawatan": dulu semua kunjungan dibangun jadi satu HTML lalu
dipasang sekaligus (5 kunjungan ±1.259 kueri, layar kosong 1,3–7,9 s di DB lokal). Sekarang tiap
kunjungan dipasang begitu selesai (`kirimBertahap()`; kunjungan berikutnya disisipkan ke tabel
yang sama dengan `HTMLDocument.insertBeforeEnd`). Kunjungan pertama muncul ±0,1–0,4 s
(terberat 1,9 s).
- Hanya jalur tombol Cari (latar, `tampilPerawatanBertahap()`). Pemanggil sinkron (cetak PDF,
  e-sign, sertisign, klik tabel registrasi) tetap memakai `setText` sekali, karena mereka langsung
  membaca `getText()`.
- Fungsi `menampilkanXxx()` tidak disentuh, jadi update upstream bisa masuk tanpa konflik. Ubahan
  hanya di blok awal dan akhir `tampilPerawatan()` + baris `case 2` di `BtnCari1ActionPerformed`.
- Uji: `getText()` lama vs bertahap identik untuk 8 pasien dengan kunjungan terbanyak × R1/R2
  (16/16), dengan kelas hasil kompilasi dan dengan jar rilis.
- Belum dilakukan: "Tahap 2" (lewati bagian kosong per kunjungan). Ditunda karena butuh pemetaan
  bagian→tabel yang harus ikut diperbarui setiap update upstream.
- Cadangan: `_tahap6/cadangan/RMRiwayatPerawatan.java.sebelum_bertahap`,
  `cadangan_rilis_20261112_sebelum_ramping/khanza.jar.sebelum_riwayat_bertahap`.

### 3.4 Jaringan putus saat listrik padam (14 Nov 2026)
Kasus: switch mati beberapa menit, server & PC klien tetap hidup (UPS). Dulu muncul
"Attempted reconnect 3 times. Giving up" lalu "No operations allowed after connection closed" terus
sampai aplikasi ditutup, karena form/`sekuel` memegang objek koneksi lama di field `final`.
- `koneksiDB.condb()` sekarang memberi **satu proxy tetap** (`KompatDriver.bungkusTetap`) yang selalu
  meneruskan ke koneksi asli terbaru → form yang sudah terbuka jalan lagi tanpa restart.
- `fungsi.PenjagaKoneksiDB` (baru): kueri menggantung dilepas (±30 dtk, dulu s.d. 10 menit);
  selama putus simpan gagal seketika; sambung ulang otomatis tiap 3 dtk; sesi lama di server
  di-`KILL` (transaksi setengah jalan dibatalkan, kunci baris dilepas); transaksi terpotong ditolak
  sampai rollback (tidak tersimpan setengah).
- `fungsi.StatusSambunganDB` (baru): pita merah "TERPUTUS (mm:ss)" / hijau "PULIH" di atas layar;
  dialog "data BELUM tersimpan" sekali per kejadian, menggantikan pesan keliru "kemungkinan data sama".
- `koneksiDB`: connectTimeout 100 → 10 dtk, `autoReconnect` dimatikan, login timeout 15 dtk.
  `sekuel`: 79 catch method tulis memanggil `PenjagaKoneksiDB.tangani(e)`.
- Uji: proxy "kabel putus" ke MariaDB lokal (`setting/database1.xml`), 17/17 lulus dengan kelas
  kompilasi dan dengan jar rilis. Belum: uji cabut kabel switch di jaringan nyata.
- Cadangan: `cadangan_rilis_20261112_sebelum_ramping/khanza.jar.sebelum_koneksi_putus`.

### 3.5 Pesan galat database yang dipahami petugas (14 Nov 2026)
Dulu petugas hanya melihat "Ada kesalahan Query" / "Periksa kembali data" / "kemungkinan data sama";
penyebab sebenarnya (mis. `Data too long for column 'pemeriksaan_kebidanan_letak'`) hanya di konsol.
- `fungsi.PesanGalatDB` (baru): kode galat MySQL → kalimat petugas + tombol "Detail untuk IT"
  (waktu, tabel, kode, pesan server; tanpa isi data/query). Terlalu panjang (batas dari
  `information_schema`), wajib isi, format angka/tanggal, di luar batas, pilihan enum, duplikat,
  relasi (masih dipakai / induk tidak ada), tanda petik, tabel/kolom belum ada, data terkunci, hak akses.
- Proxy koneksi (`KompatDriver`) menampilkan galat yang tidak pernah disengaja untuk INSERT/UPDATE/DELETE
  dari EDT, berlaku untuk semua form. Duplikat & relasi hanya lewat `sekuel` (23 pesan generik diganti),
  karena ada form yang sengaja "insert, kalau duplikat lalu update".
- Tidak menumpuk: satu galat sekali; galat sama berulang paling banyak 1 dialog / 10 detik.
- Uji: 18/18 jenis galat ke DB lokal (dengan kelas kompilasi dan jar rilis) + tangkapan dialog.
- Cadangan: `cadangan_rilis_20261112_sebelum_ramping/khanza.jar.sebelum_pesan_galat`.

---

## 4. Fitur & perbaikan modul

### 4.1 BPJS / Mobile JKN / E-Klaim
- **Kirim Ulang Task ID manual**: menu di Antrean Per Tanggal + kelas `TaskIdMobileJKN`
  (taskid 3–7 & 99). Logika waktunya mengikuti service, dengan cadangan sumber waktu.
- **Jam registrasi MJKN** diset ke jam check-in di ketiga jalur check-in.
- **Lama Waktu Pelayanan**: filter sumber, funnel kunjungan MJKN, dan cetak HTML. Laporan Jasper
  lama yang rusak sudah diganti.
- **Cek Kepesertaan**: panel kanan bisa discroll dan data dimuat async (3 lajur paralel).
- **E-Klaim WS 5.10.x (iDRG/INACBG)**:
  - prosedur kosong dikirim `#`;
  - tarif special CMG;
  - naik kelas/VIP;
  - tombol Synchron;
  - KRIS/top-up sesuai revisi 20260623.
  - Masih terbuka: jaminan 71–75 dan lain-lain (lihat memori audit).

### 4.2 SATUSEHAT
- **Mapping radiologi LOINC**: tabel mapping rusak massal (kode deprecated dan salah organ).
  Perbaikannya `fix_mapping_radiologi_loinc_iyem.sql`, dengan acuan `cache/loinc.iyem`.
- **Kirim ImagingStudy lengkap**: radiologi + USG, kolom `jenis`, dan ServiceRequest otomatis.
- **Katalog alergi**: kode ATC/WHOCC dibuang dari picker, katalog diambil dari `alergisatusehat.iyem`,
  dan daftar alergi pasien memakai LEFT JOIN.
- **Mapping diet SNOMED + Kirim NutritionOrder** (instruksi diambil dari Catatan ADIME Gizi).
- **EpisodeOfCare (ANC)**:
  - kunci episode dirombak ke pasien + tipe;
  - kode kunjungan K1–K6;
  - tutup episode di HPHT+308;
  - dialog "Episode ANC Lewat Waktu".
  - **Belum diuji di sandbox.**
- **SSRME v2.0**: peran admisi/poli, hak akses, dan log.
- **Orthanc USG lambat**: perbedaan charset utf8mb4 vs latin1 mematikan index. Sudah ada SQL
  perbaikan + index.

### 4.3 Rekam medis & pelayanan
- Asesmen Perioperatif (RM.24b): Tab A & B dirombak sesuai form PDF.
- Skoring VBAC Flamm-Geiger: form baru + cetak (HTML & Jasper).
- Admisi & Skoring TOLAC, Monitoring TOLAC, dan Hasil Persalinan TOLAC: di-port dari upstream.
- RM Penilaian GRACE & Reaksi Transfusi: di-port dari upstream (23 Okt).
- USG ambil kamera:
  - sesi kamera dipinjam antarpasien;
  - tombol X sekarang benar-benar menutup dialog (`DISPOSE_ON_CLOSE`);
  - resolusi asli 720x480.
- Pindah kamar: ditambah `validasiWaktuPindah()` untuk mencegah bentrok PK ketika jam pindah sama
  dengan jam masuk.
- **Port upstream 17 Nov 2026** (`42a87e326` → `fb751347c`, dev, belum dirilis; SQL
  `update_port_upstream_20261117.sql` **wajib** sebelum jar baru):
  - Form baru: Hasil Pemeriksaan Spirometri, Hasil USG Kepala / Mammae / Testis, Profil Ringkas Rawat
    Jalan, Surat Kesediaan Menunggu di IGD, Surat Pernyataan Bersedia Dirujuk (+ cetak, + 6 modul webapps).
  - Menu: DlgReg, KasirRalan, IGD, KamarInap (item dibuat sekali saat `isCek()` di method terpisah,
    disisipkan sesudah USG Abdomen / Treadmill / akhir submenu Surat & Data RM; `initComponents` tidak
    disentuh karena batas 64KB); tombol di DlgRawatJalan/DlgRawatInap (sesudah BISHOP, tinggi panel ikut);
    7 tombol menu utama frmUtama (kategori, semua, pencarian).
  - Riwayat Perawatan: 4 seksi baru (ikut tampil bertahap) + tab ke-10 "Profil Ringkas Ralan" (data form
    baru; tab PRMRJ juli tetap). Centang dibuat di luar `initComponents`.
  - Hak akses: 7 kolom `user` di akses/DlgUser/DlgUpdateUser.
  - webapps modul baru sudah diberi tambalan keamanan juli (formProtek `$_REQUEST`, sesi wajib di
    `storeImage`). Sampel unggahan/temp upstream (foto tanda tangan, nama orang) tidak diambil.
    `webapps/index.php` (+2 ikon kios surat), CSS (`font-family`) & `validator.js` (perbaikan `<select>`
    khusus macOS) di 57 modul ikut diperbarui. `inacbg/conf/wsinacbg*.php` upstream (kunci E-Klaim RS lain)
    sempat tertimpa lalu DIKEMBALIKAN 18 Nov; kini masuk `tools/zona-dilindungi.txt` bersama temp/upload.
  - Ke server webapps (`/var/www/html/mlite/webapps/`): salin 6 folder modul baru, `index.php`,
    `images/document_6777296.png`, `images/flashcard_5386247.png`, dan `sesi_keepalive.php` (dipakai
    halaman kamera modul baru). Jangan salin `conf/` dan `inacbg/conf/`.
  - Tidak diambil (kosmetik): font `MnFormulir`, tanggal DlgAbout, `validator.js` khusus macOS,
    96 `.jasper` hasil kompilasi ulang upstream yang isinya tak berubah.
  - Skrip & cadangan: `_port_20261117/` (tambah_hak_akses/tambah_menu/tambah_frmutama/tambah_riwayat.py),
    `tools/laporan/cadangan-20261117-162238/`, `_keamanan_webapps/cadangan/port_20261117/`.

### 4.4 Admin & data
- **Transfer Data No.Rawat**: memindahkan data dari no_rawat yang salah ke yang benar
  (pindai, centang, satu transaksi, log).
- **Ganti NIP Pegawai**: `pegawai.nik` + `user.id_user` diganti dalam satu transaksi.
- **DlgUser**: jumlah kolom tabel user dihitung saat runtime (hardcode 1246/1248 dihapus).
- Ringkasan Hutang Vendor: perbaikan jumlah per vendor (dari upstream).

---

## 5. SQL yang wajib dijalankan di DB produksi

**Cara cek (14 Nov 2026):** jalankan `tools/cek_migrasi_produksi.sql` di DB produksi. Isinya hanya
SELECT. Hasil 1 = status SUDAH/BELUM untuk 19 berkas (urut nomor; dibuat ulang dengan
`python tools/buat_cek_migrasi.py .` setiap kali akses.java/daftar migrasi berubah). Hasil 2 = kolom hak akses yang
dibaca `akses.java` (`select * from user`) tapi tidak ada di tabel `user`. Hasil 2 **harus kosong**:
satu kolom hilang membuat semua user gagal login. Skrip dibuat ulang dari `akses.java` oleh
generator (lihat catatan sesi 14 Nov). Di DB dev: 0 kolom hilang, BELUM = perioperatif, index Orthanc.

Berkas yang mengubah `user` (no.2, 3, 4, 6) harus dijalankan **sebelum** jar baru dipakai. Kolom
tambahan tidak mengganggu jar lama. `skoring_vbac_flamm_geiger.sql` dan `pemeriksaan_ralan_sbar.sql`
berisi `DROP TABLE`: jangan dijalankan bila statusnya SUDAH (datanya akan terhapus).
`migrasi_audit_apd_ke_na.sql` dijalankan bersamaan dengan penggantian jar.

| Berkas | Untuk |
|---|---|
| `migrasi_idrg_lebar_kolom_20261208.sql` | iDRG: perlebar `idrg_diagnosa.icd10` (5→10) & `idrg_topup.description` (100→255) – **wajib di produksi** agar Final iDRG tidak "Data too long" (belum ada di pemeriksa; cek manual: SELECT di akhir berkas) |
| `update_port_upstream_20261117.sql` | Port upstream 17 Nov: 15 tabel + 7 kolom `user` – **wajib** sebelum jar yang memuat port ini (no.19 di pemeriksa) |
| `update_penilaian_bishop_20261112.sql` | Penilaian BISHOP Score (tabel + kolom `user`) – **wajib** untuk rilis_20261112 |
| `pemeriksaan_ralan_sbar.sql`, `ssrme_log_hak_akses.sql`, `migrasi_composition_awal_keperawatan_igd.sql`, `migrasi_grace_ubah_enum.sql`, `migrasi_audit_apd_ke_na.sql`, `sql_alter_surat_buta_warna_keperluan.sql`, `update_skrining_tolac_20260927.sql` | SBAR ralan, RME Satu Sehat, Composition IGD, enum GRACE, Audit APD, Surat buta warna, Skrining TOLAC |
| `migrasi_grace_reaksi_transfusi.sql` | **Wajib** sebelum `akses.java` baru dipakai |
| `update_admisi_skoring_tolac_20261008.sql` → `update_monitoring_hasil_tolac_20261015.sql` | TOLAC (baru dijalankan di `sikgitfeb`) |
| `skoring_vbac_flamm_geiger.sql` | Skoring VBAC |
| `alter_satu_sehat_imagingstudy_jenis.sql` | Kirim ImagingStudy |
| `alter_pengiriman_orthanc_usg_index.sql` | Kecepatan menu SR radiologi/USG |
| `fix_mapping_radiologi_loinc_iyem.sql` | Mapping radiologi LOINC |
| `katalog_alergi_satusehat.sql` | Katalog alergi (INSERT IGNORE saja) |
| `master_dan_mapping_diet_snomed.sql` | Mapping diet (tabel `snomed` tidak punya installer) |
| `migration_asesmen_perioperatif_revisi.sql` | Asesmen Perioperatif |

---

## 6. Belum selesai / masih terbuka

- [ ] Uji di aplikasi sungguhan untuk: optimasi 5 Nov (Tanggal baru, cache setting), Transfer
      No.Rawat, Ganti NIP, EpisodeOfCare (sandbox), dan menu TOLAC.
- [ ] Isi dan kirim Security Assessment v9 (PIC, tanggal target, tanda tangan).
- [x] Tahap 4: Java 17 + Spring 7 (10 Nov 2026, 0C/0H). Tinggal diluncurkan ke unit dan dipantau.
- [ ] Subproyek (service MobileJKN/SatuSehat/Aplicare/PCare dll.) masih Spring 5.3.39 + driver 5.1.47;
  bisa dipindah per service memakai `_tahap4/ubah_httpclient5.py` (11 file HttpComponents).
- [ ] Setel platform JDK 17 di NetBeans (lihat 2.2) sebelum Clean & Build berikutnya.
- [ ] Subproyek `Khanza*/` (antrian, service) masih membaca `database.xml` tanpa cache.
- [ ] Pindah kamar: transaksi untuk opsi 1–4.
- [ ] Ganti `JPopupMenu/JMenuItem` → `widget.PopupMenu/MenuItem` (bertahap, jangan regenerate
      form besar di NetBeans karena batas 64KB).
- [ ] Ide web IT management + deteksi downtime pasif (belum ada kode).
- [ ] Komit + tag rilis setelah produksi OK.
- [ ] Keamanan webapps (lihat 2.4):
  - salin patch tahap 1+2 ke server: semua berkas di `_keamanan_webapps/cadangan/repo/` ditambah
    `sesi_keepalive.php` baru (atau jalankan kedua skrip `_keamanan_webapps/patch_*.py` di salinan
    server);
  - ganti kredensial hybrid dan kunci `iyem` (dijadwalkan, lihat 2.4);
  - login API partograf (perlu rilis jar);
  - hapus salinan liar `* - Copy*.php` / `*ori.php` di server;
  - periksa log Apache untuk unggahan mencurigakan.

---

## 6a. Saat update dari upstream (mas-elkhanza)

Alatnya `tools/sinkron-upstream.php` (butuh PHP, dijalankan dari folder proyek):

```bash
php tools/sinkron-upstream.php --fetch
```
Langkah ini hanya membuat laporan, tidak ada file yang diubah. Periksa kategori KONFLIK di laporannya.

```bash
php tools/sinkron-upstream.php --terapkan --kompilasi
```
Langkah ini menerapkan update yang aman, lalu mengompilasi file yang berubah beserta pemanggilnya.

Cara alat ini menjaga perubahan juli:

| Kategori | Perlakuan |
|---|---|
| AMAN / MURNI | File yang tidak pernah kita ubah: diambil utuh dari upstream |
| OTOMATIS | Kita dan upstream sama-sama mengubah, tapi bisa digabung 3 arah. **Baris kita tetap ada** |
| KONFLIK | Bentrok: digabung manual |
| DILINDUNGI | Ada di `tools/zona-dilindungi.txt` (tema, widget, `Tanggal.java`, `akses.java`, dll.): hanya dilaporkan, tidak pernah ditimpa |

**Rapikan setting otomatis (ditambahkan 5 Nov 2026).** Kode upstream masih membaca
`setting/database.xml` dengan cara lama. Akibatnya dua hal:
- Getter baru di `koneksiDB` akan **gagal kompilasi**, karena field `prop` sudah kita hapus.
- File baru akan **lambat** (~90 ms per baca).

Saat `--terapkan`, pola lama di file yang diterapkan diganti otomatis:
- di `koneksiDB.java` menjadi `Properties prop=pengaturan();`;
- di file lain menjadi `prop.putAll(fungsi.koneksiDB.setting());`.

Pola yang tidak bisa diganti otomatis dicetak di bagian **"PERLU DITINJAU MANUAL"**. Untuk file
KONFLIK yang digabung manual, atau fitur yang di-port dengan tangan, jalankan setelahnya:

```bash
php tools/sinkron-upstream.php --rapikan-setting
```

Perintah ini aman diulang. Jika tidak ada yang perlu dirapikan, hasilnya "0 pola diganti".

Setelah semua beres dan sudah diuji, perbarui titik dasarnya:

```bash
git rev-parse upstream/master > tools/BASE_UPSTREAM.txt
```

Setelah itu buat komit + tag rilis. Kalau upstream menambah kolom hak akses baru di tabel `user`,
`DlgUser`/`akses.java` harus disesuaikan manual karena keduanya dilindungi.

---

## 7. Cadangan (untuk rollback)

| Folder/berkas | Isi |
|---|---|
| `_backup_tema_20260928/` | Widget sebelum tema FlatLaf |
| `_backup_tema_20261105/` | `Tanggal.java` & `koneksiDB.java` sebelum optimasi |
| `_backup_rilis_20261107/` | `Aplikasi_baru.bat` versi rilis 3 Nov (untuk rollback) |
| `_snapshot_rilis_20261107/` | Source persis rilis 7 Nov (src, nbproject, subproyek, tools, catatan) |
| `_backup_xmlbuffer_20261105/` | 61 sumber sebelum perbaikan baca tanpa buffer (`sumber_asli.tar`, `daftar.txt`), DlgGantiNIP/DlgTransferNoRawat, `sinkron-upstream.php.sebelum`, `khanza.jar.sebelum` |
| `_backup_lib_20261103/`, `lib_karantina/DAFTAR_DIPINDAH.txt` | Pustaka sebelum upgrade tahap 1–2 |
| `_backup_driver_20261104/` | Driver & `KompatDriver` sebelum tahap 3 / perbaikan scroll |
| `_backup_ssl_20261103/`, `_backup_base64_20261103/` | Cadangan perubahan 3 Nov |
| `_backup_admisi_tolac_20261008/` | Sebelum port Admisi TOLAC |
| `_snapshot_rilis_20261103/` | Kode sumber persis rilis pilot tahap 1+2 |
| `_keamanan_webapps/cadangan/repo/`, `.../laragon/` | Berkas webapps sebelum patch keamanan 11 Nov (path relatif dari `webapps/`) |

---

## 8. Catatan kompilasi

- JDK 14 (Liberica). Gunakan `-encoding UTF-8`.
- Untuk frmUtama/DlgUser/string SQL panjang pakai `javac -J-Xss64m` (atau lebih besar).
- `DlgReg.initComponents` sudah mentok batas 64KB. Menu baru harus ditaruh di method terpisah
  (contoh `initMenuTOLAC()`).
- Hasil build NetBeans sekarang bernama `dist/khanza.jar`. Cara menjalankan:
  `java -Xss2m -Xms32m -Xmx3072m -jar dist/khanza.jar`
