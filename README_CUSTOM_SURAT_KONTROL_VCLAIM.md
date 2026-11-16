# Custom: Data & Cek Surat Kontrol VClaim (RS Parindu, "juli")

Tanggal pengerjaan: 29-31 Okt 2026. Tidak ada SQL / skema DB baru. Hak akses memakai
`bpjs_surat_kontrol` yang sudah ada.

## Latar belakang

Data surat kontrol (rencana kontrol) kadang berbeda antara SIMRS (`bridging_surat_kontrol_bpjs`)
dan server VClaim BPJS, terutama pada kasus **edit** (ganti tanggal rencana). Alur simpan di
`BPJSSuratKontrol` hanya mengecek `metaData.code == 200` lalu menyimpan nilai dari form ke SIMRS,
tanpa membaca balik dari BPJS. Daftar di form itu juga diambil dari DB lokal, jadi selisih tidak
terlihat sampai pasien datang. Custom ini menambah cara melihat data langsung dari BPJS dan
memperbaiki salah satu sisi.

## Isi custom

### 1. Dialog "Data Surat Kontrol" (menu baru di menu bridging & pencarian menu)

| File | Status di master | Keterangan |
|---|---|---|
| `src/bridging/BPJSSuratKontrolData.java` + `.form` | **baru (juli)** | Dialog daftar surat kontrol langsung dari BPJS: `RencanaKontrol/ListRencanaKontrol/tglAwal/{a}/tglAkhir/{b}/filter/2` (filter 2 = tanggal rencana kontrol). Kolom: no surat, jenis pelayanan/kontrol, tgl rencana/terbit, SEP asal, poli asal/tujuan, tgl SEP, dokter, no kartu, nama. Cari kata kunci disaring di sisi klien. Menu klik kanan "Copy No Surat Kontrol". Tombol Hapus: `RencanaKontrol/Delete` lalu `Sequel.meghapus("bridging_surat_kontrol_bpjs","no_surat",...)`; aktif hanya jika `akses.getbpjs_surat_kontrol()`. Tombol Cetak lewat laporan baru (di bawah). |
| `report/rptBridgingSuratKontrolData.jrxml` + `.jasper` | **baru (juli)** | Laporan landscape 14 kolom, sumber tabel `temporary` (`temp1..temp14`, `temp37` = IP). `.jasper` dikompilasi dengan JasperReports 6.8.0 memakai `JRJdk13Compiler` (jar JDT di `lib/` bentrok versi). Kalau jrxml diubah, kompilasi ulang dengan cara yang sama atau lewat Jaspersoft Studio 6.8. |
| `src/simrskhanza/frmUtama.java` | ada | Tambah tombol `btnBPJSSuratKontrolData` ("Data Surat Kontrol VClaim"): `import bridging.BPJSSuratKontrolData`, deklarasi field (di daftar `widget.ButtonBig`, tepat setelah `btnBPJSSuratKontrol`), pembuatan tombol (setelah blok `btnBPJSSuratKontrol`), handler `btnBPJSSuratKontrolDataActionPerformed`, dan 3 tempat `Panelmenu.add` (menu bridging per hak akses, daftar penuh, dan pencarian `TCari`) — semuanya di dalam `if(akses.getbpjs_surat_kontrol()==true)` yang sama dengan tombol Surat Kontrol. Cari: `grep -n "btnBPJSSuratKontrolData" src/simrskhanza/frmUtama.java`. |

Pola performa dialog: form dibuka tanpa memanggil BPJS; pencarian berjalan di thread terpisah
(`executor` + `runBackground`), tabel diisi sekali di EDT; `Hapus` belum di thread terpisah.

### 2. Cek Data VClaim per surat (menu klik kanan di form Surat Kontrol VClaim)

| File | Status di master | Keterangan |
|---|---|---|
| `src/bridging/BPJSSuratKontrolCek.java` | **baru (juli)** | Dialog perbandingan SIMRS vs BPJS untuk satu `no_surat`, memanggil `RencanaKontrol/noSuratKontrol/{no}` (GET). Tabel Data / SIMRS / VClaim BPJS / Status; merah = beda pada bidang penting (tgl rencana, kode dokter, kode poli, No. SEP, No. Kartu), kuning = beda nama saja. Peringatan popup ke petugas bila ada beda penting. |
| `src/bridging/BPJSSuratKontrol.java` + `.form` | ada | Tambah item popup `MnCekVClaim` ("Cek Data VClaim") di `jPopupMenu1` + handler `MnCekVClaimActionPerformed` (membaca kolom `tbObat` index 1,2,4,8-14, membuka `BPJSSuratKontrolCek`, lalu `runBackground(tampil)` bila data SIMRS diperbaiki). Perubahan di `.java` (blok GEN-BEGIN initComponents + deklarasi variabel) dan `.form` dibuat konsisten supaya NetBeans tidak menghapusnya. Alur simpan/edit/hapus **tidak diubah**. |

Dua tombol perbaikan di dialog Cek (aktif hanya bila ada selisih **dan** `akses.getbpjs_surat_kontrol()`):

- **Perbaiki Data SIMRS** — BPJS dianggap benar. `UPDATE bridging_surat_kontrol_bpjs` hanya kolom yang berbeda: `tgl_rencana`, `tgl_surat` (= tglTerbit BPJS), `kd/nm_dokter_bpjs`, `kd/nm_poli_bpjs` (nama dipotong 50/40 karakter). **No. SEP dan No. Kartu tidak pernah diubah otomatis.** `booking_registrasi` **tidak** ikut diubah. Ada konfirmasi nilai lama -> baru. Tercatat di `trackersql` bila `AKTIFKANTRACKSQL=yes`.
- **Perbaiki Data BPJS** — SIMRS dianggap benar. Kirim `RencanaKontrol/Update` (PUT) dengan `noSuratKontrol, noSEP, kodeDokter, poliKontrol, tglRencanaKontrol, user`. Hanya tgl rencana, dokter, poli yang bisa dikirim. **Surat PRB (`status_prb` terisi) ditolak** karena butuh `formPRB` (arahkan ke tombol Ganti di form Surat Kontrol). Setelah BPJS membalas 200, data **dibaca ulang dari BPJS** dan dibandingkan lagi — jika masih beda berarti BPJS membalas 200 tanpa menerapkan perubahan (dugaan penyebab selisih pada kasus edit).

## Hal yang BELUM terbukti / perlu diverifikasi

- Endpoint `RencanaKontrol/noSuratKontrol/{no}` **belum pernah dipakai di kode lain** dan belum diuji ke server BPJS. Struktur respons (`tglRencanaKontrol, tglTerbit, kodeDokter, namaDokter, poliTujuan, namaPoliTujuan, namaJnsKontrol, sep{noSep,peserta{noKartu,nama}}`) ditulis dari pengetahuan umum VClaim. Bila beda, sesuaikan `BPJSSuratKontrolCek.bandingkan()`. Cadangan: daftar per rentang tanggal seperti `BPJSSuratKontrolData.ambilData()`.
- Tombol "Perbaiki Data BPJS" belum diuji ke BPJS; coba dulu di surat uji.
- Kompilasi `javac` bersih (kelas baru + `BPJSSuratKontrol` + `frmUtama`); logika bandingkan diuji dengan JSON contoh (semua baris "Sama"; satu kolom beda terdeteksi). Tombol Perbaiki (SIMRS/BPJS) belum dijalankan di UI. Tabel surat kontrol di DB lokal `sikgitfeb` kosong.
- Cetak: laporan sudah di-render ke PDF dengan 40 baris contoh (2 halaman), tampilan visual belum dilihat.

## Catatan teknis

- DB lokal dev: `sikgitfeb` ada di **Laragon MariaDB 10.5** (`C:\laragon\data\mariadb-10.5`), bukan XAMPP. Konfigurasi aplikasi `localhost:3306`, user `root`. Tabel `bridging_surat_kontrol_bpjs` (PK `no_surat`, FK `no_sep` -> `bridging_sep`) dan `temporary` (38 kolom) sudah dicek cocok.
- Tabel `temporary` bukan transaksional (rollback tidak berlaku).
- `ApiBPJSAplicare` dipakai untuk header/signature/dekripsi (sama seperti form BPJS lain).
- Saat menjalankan uji manual dari luar IDE, pakai `java -cp ...;dist/khanza.jar` agar urutan versi jar (jackson, commons-codec, jasperreports) benar; `lib/*` mentah bentrok.

## Saat mengambil update dari master

- `BPJSSuratKontrolData.*`, `BPJSSuratKontrolCek.java`, `rptBridgingSuratKontrolData.*` file baru juli — master tidak punya; jangan ditimpa/hapus.
- `frmUtama.java` dan `BPJSSuratKontrol.java/.form` adalah file bawaan master: perubahan juli di sini **tidak** memakai penanda `// [juli]`. Cari lewat `btnBPJSSuratKontrolData` (frmUtama) dan `MnCekVClaim` / `BPJSSuratKontrolCek` (BPJSSuratKontrol) dan pertahankan saat merge 3-way.

## Ide lanjutan (belum dibuat)

1. Setelah Edit berhasil di `BPJSSuratKontrol`, baca ulang dari BPJS (pakai logika `BPJSSuratKontrolCek`) dan peringatkan petugas bila beda; simpan nilai dari BPJS, bukan dari form.
2. Catat niat sebelum kirim ke BPJS (tabel antrean kecil) agar gangguan listrik/jaringan di tengah proses tetap meninggalkan jejak; "Periksa tertunda" saat dialog dibuka.
3. Kolom status rekonsiliasi (bandingkan daftar BPJS dengan tabel lokal) di dialog Data.
4. Ubah tombol Hapus di dialog Data agar jalan di thread terpisah; saring Cari Cepat dari memori tanpa memanggil BPJS ulang.
