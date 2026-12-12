# Rancangan Form Klaim iDRG/INACBG Baru — SIMRS Khanza juli

Status: **Tahap A–E selesai** (10 Des 2026; menu lewat `KlaimPembuka`, bawaan tetap form lama sampai `form_baru_aktif` diubah) — `src/bridging/klaim/` (13 kelas) terkompilasi; uji 49/49 + status 6/6
SEP + KlaimMuat 16/16 kunjungan (pemetaan 19/19) + alur Langkah 2–4 54/54 (E-Klaim tiruan, rollback) di sikgitfeb.
Migrasi `migrasi_klaim_idrg_baru_20261210.sql` sudah di sikgitfeb (produksi belum). Form `KlaimIDRG` Langkah 1–4
jalan di dev; belum uji ke E-Klaim nyata. Uji: scratchpad `uji_klaim/`. Menggantikan tampilan `bridging/INACBGDataIDRG`
tanpa mengubah data/tabel lama. Acuan: Manual Web Service E-Klaim 5.10.x (revisi 20260623),
"DO 25 Kriteria Pengembangan Sistem IT Uji Coba iDRG" (Kemenkes), dan perilaku form lama.

---

## 1. Tujuan

1. Alur klaim **terlihat dan bertahap**: Data klaim → Coding iDRG → Coding INACBG → Final & kirim
   (sesuai kriteria Kemenkes no. 5–24).
2. Isian **kontekstual**: bagian TB, persalinan, apgar, alteplase, HD, ICU, bayi baru lahir hanya muncul bila relevan.
3. **Lengkap terhadap manual 5.10.x**: menutup celah audit (jenis rawat IGD, kelas eksekutif,
   `nomor_kartu_t`, `bayi_lahir_status_cd`, `alteplase_ind`, `persalinan.delivery` + SHK, SITB per SEP, escape JSON).
4. **Tidak ada fitur yang hilang** dari form lama (inventaris di §11).
5. **Data lama aman**: tabel lama tidak diubah; klaim lama (termasuk final) terbuka normal.
6. Mudah dirawat & dibagikan ke RS lain: kode-saja (tanpa `.form`), logika terpisah dari tampilan.

## 2. Prinsip teknis

- Form **kode-saja** (pola `rekammedis/LembarJadwalObat`), tanpa NetBeans `.form` → tidak ada batas 64 KB
  `initComponents`, tidak perlu regenerate.
- Komponen `widget.*`, warna hanya dari `widget.TemaKhanza`; tidak memanggil `UIManager.setLookAndFeel`.
- Semua query **PreparedStatement**; JSON dirakit dengan `org.json.JSONObject` (escape otomatis).
- Semua panggilan E-Klaim di **latar** (ExecutorService satu thread) → layar tidak membeku; kursor WAIT + indikator.
- API publik sama dengan form lama → pemanggil (DlgKamarInap, DlgKasirRalan) cukup ganti nama kelas:
  `new KlaimIDRG(Frame, boolean)`, `setDiagnosa(noRawat, noRM, namaPasien)`, `setSize`, `setVisible`.
- Kredensial tetap dari `koneksiDB` (`KEYEKLAIM`, `WSEKLAIM`, `KELASRSEKLAIM`) — tidak disalin ke kode.

## 3. Arsitektur kelas (paket `bridging.klaim`)

| Kelas | Peran |
|---|---|
| `KlaimIDRG` | `JDialog` utama: kerangka, header pasien, stepper, panel kanan, tombol aksi. Menghubungkan panel ↔ layanan. |
| `KlaimData` | Model satu klaim (semua isian `set_claim_data` + coding + hasil). Satu sumber kebenaran untuk tampilan & JSON. |
| `KlaimMuat` | Mengisi `KlaimData` dari SIMRS: SEP, reg_periksa, tarif (`tarif_data`/billing), tensi, ICU/ventilator, apgar, persalinan, TB, status pulang, cara masuk, data tambahan baru. Port dari `setDiagnosa`, `loadTarifData`, `fillTekananDarah`, `checkRawatICU`, dst. |
| `KlaimRepo` | Baca/tulis tabel lokal (`idrg_*`, `inacbg_*`, `tarif_data`, tabel baru) — PreparedStatement. |
| `KlaimLayanan` | Semua method WS E-Klaim via `ApiINACBG.request()`: new_claim, set_claim_data, idrg/inacbg diagnosa/procedure set, grouper stage 1/2, final/reedit, import, claim_final, reedit_claim, send_claim_individual, claim_print, get_claim_data, get_claim_status, sitb_validate/invalidate, satusehat_encounter_set. Mengembalikan objek hasil (ok/kode galat/pesan), bukan dialog. |
| `KlaimJson` | Perakit JSON `set_claim_data` dari `KlaimData` (aturan kontekstual §6). Dapat diuji tanpa GUI. |
| `KlaimStatus` | Mesin status S0–S5 (§5) dari tabel lokal. |
| `PanelLangkah` | Stepper 4 langkah (chip status per langkah). |
| `PanelDataKlaim` | Langkah 1. |
| `PanelKoding` | Tabel diagnosa + prosedur dengan cari cepat; dipakai langkah 2 (iDRG) dan 3 (INACBG) dengan mode berbeda. |
| `PanelKlinis` | Bagian-bagian kontekstual (lipat/buka) di langkah 1. |
| `PanelRingkasan` | Panel kanan: tarif RS, hasil iDRG/INACBG, top-up/special CMG, status klaim, SITB, Encounter. |
| `PanelRespons` | Log respons E-Klaim terakhir (bisa dilipat), menggantikan `System.out` yang tak terlihat user. |
| `KlaimGalat` | Kamus kode galat E-Klaim → pesan Indonesia + saran tindakan (§7). |
| `KlaimSetting` | Baca `idrg_klaim_setting` (+ override per PC), nilai bawaan bila tabel belum ada (§8a). |
| `DlgPengaturanKlaimIDRG` | Menu pengaturan untuk Admin Utama: saklar fitur, versi, uji koneksi E-Klaim. |

`InacbgCariIDRG` (dialog cari kode) tetap bisa dipakai sebagai pencarian lanjutan; pencarian utama
pindah ke kolom cari cepat di `PanelKoding` (query `icd_idrg` / `icd_inacbg`).

## 4. Tata letak

```
┌─ ::[ Klaim iDRG / INACBG ]:: ───────────────────────────────────────────────────────────────┐
│ Nama Pasien · RM · No.Rawat · SEP · Ranap/Rajal · Jaminan        [chip: Belum final]         │
├──────────────────────────────────────────────────────────────────────────────────────────────┤
│ (1 Data klaim ✓) ─ (2 Coding iDRG ▶) ─ (3 Coding INACBG 🔒) ─ (4 Final & kirim 🔒)            │
├───────────────────────────────────────────────────────────┬──────────────────────────────────┤
│ ISI LANGKAH AKTIF (scroll)                                │ RINGKASAN (tetap)                │
│                                                           │  Tarif RS        Rp 7.250.000    │
│  Langkah 1: kartu-kartu isian + bagian kontekstual        │  Hasil iDRG      MDC/DRG, CW     │
│  Langkah 2/3: tabel diagnosa + tabel prosedur             │  Top-up          (pilihan)       │
│  Langkah 4: ringkasan akhir + aksi final/kirim/cetak      │  Hasil INACBG    CBG, tarif      │
│                                                           │  Special CMG     4 combo         │
│  [peringatan di tempat: SITB, kode IM, isian kosong]      │  Selisih bayar   (naik kelas)    │
│                                                           │  ● Klaim di E-Klaim  ● SITB      │
│                                                           │  ● Encounter     ● Status BPJS   │
├───────────────────────────────────────────────────────────┴──────────────────────────────────┤
│ [◀ Sebelumnya] [Simpan data klaim] [Grouping] [Final] [Edit ulang]  ... [Respons ▾] [Keluar]  │
└──────────────────────────────────────────────────────────────────────────────────────────────┘
```

- Tombol bawah berubah sesuai langkah & status (§5); hanya **satu** tombol utama per langkah.
- Langkah yang belum boleh dibuka tampil terkunci dengan alasan (tooltip), mis. "Final iDRG dulu".
- Klaim final → semua isian hanya-baca (kriteria 10, 24).

## 5. Mesin status (dari tabel lokal, sama dengan `tombolinacbg()` lama)

| Status | Kondisi tabel lokal | Langkah aktif | Aksi tersedia |
|---|---|---|---|
| S0 | belum ada `idrg_grouper` | 1–2 | Simpan data klaim, Grouping iDRG |
| S1 | `idrg_grouper` ada, belum `inacbg_idrg_final` | 2 | Grouping ulang, **Final iDRG** (disembunyikan bila ungroupable/unrelated/error — kriteria 7–8), pilih top-up |
| S2 | `inacbg_idrg_final` ada, belum `inacbg_grouping_stage1` | 3 | **Edit ulang iDRG** (kriteria 11), Import iDRG→INACBG (kriteria 13), Grouping INACBG |
| S3 | stage1 ada, belum `inacbg_final` | 3 | Grouping ulang, special CMG (stage 2), selisih bayar, **Final INACBG** (bila valid — kriteria 16–17), Edit ulang iDRG |
| S4 | `inacbg_final` ada, belum `inacbg_grouping_final` | 4 | Edit ulang INACBG (kriteria 19), **Final klaim** (kriteria 20) |
| S5 | `inacbg_grouping_final` ada | 4 (hanya-baca) | **Kirim online**, Cetak, Cek status BPJS, Synchron, Edit klaim (reedit_claim); Edit ulang iDRG/INACBG tidak tampil (kriteria 24) |

Status dihitung ulang setelah setiap aksi; status server dapat dicocokkan lewat **Synchron** (`get_claim_data`)
untuk kriteria 25 (data SIMRS = data E-Klaim).

## 6. Rincian per langkah

### Langkah 1 — Data klaim (`set_claim_data`, + `new_claim` bila belum ada)

| Kelompok | Isian | Sumber otomatis (dapat diubah coder) | Catatan manual 5.10.x |
|---|---|---|---|
| Identitas | No.Rawat, RM, nama, tgl lahir, JK, no kartu, SEP | `bridging_sep`, `pasien` | hanya-baca |
| Jaminan | payor (3, 71–77), COB | default JKN; COB dari daftar | payor 73 → bagian Bayi baru lahir muncul |
| Pelayanan | jenis rawat **1/2 saja**, kelas rawat, eksekutif | SEP `jnspelayanan`, `klsrawat`, `eksekutif` (`'1.Ya'` → eksekutif) | rajal: kelas 3 reguler, **1 bila eksekutif**; SEP tanpa kelas → default 3 + peringatan (bukan error). Fitur eksekutif selalu tersedia: aktif otomatis bila SEP eksekutif, bisa diaktifkan/dimatikan manual (§7a) |
| Waktu | tgl/jam masuk & pulang, cara masuk, cara pulang | `setCaraMasuk`, `setStatusPulang` (port) | pulang ≥ masuk (E2012) dicek sebelum kirim |
| DPJP | nama dokter | SEP/DPJP ranap | |
| Vital | sistole, diastole | `fillTekananDarah` (ralan/ranap) | |
| ADL | sub-acute, chronic | — | tampil hanya ranap |
| Naik kelas | ind, kelas tujuan (kelas_1/kelas_2/vip), lama, pembayar, % VIP | SEP `klsnaik`, `pembiayaan` | 5 parameter dikirim bersamaan |
| Tarif RS | 18 komponen + total | `tarif_data` → billing (`loadTarifData`) | `saveTarifData` tetap; total dihitung otomatis |
| Tarif poli eksekutif | nilai | — | tampil hanya rajal eksekutif |

**Bagian kontekstual (`PanelKlinis`)** — muncul otomatis bila syarat terpenuhi, bisa dibuka manual:

| Bagian | Muncul bila | Isian | Sumber |
|---|---|---|---|
| ICU & ventilator | ada kamar ICU (`checkRawatICU`) | icu_los, ventilator (use_ind, start/stop), ventilator_hour | kamar_inap, catatan_observasi_ventilator |
| Hemodialisa | poli SEP `HDL` | dializer_single_use | SEP |
| Kantong darah | pelayanan darah > 0 / D56.1 / C91–C95 / CBG N-3-15-0 | kantong_darah | billing `(DRH)` |
| Apgar & berat lahir | umur ≤ 1 hari / bayi gabung | apgar menit 1 & 5, birth_weight | `pasien_bayi` (`loadApgarData`) |
| Persalinan | ranap + diagnosa/data persalinan | usia kehamilan, G/P/A, onset kontraksi, **tabel kelahiran** (urutan, cara vaginal/sc, waktu, letak janin, kondisi live/stillbirth, manual/forcep/vakum, **SHK**: diambil ya/tidak, lokasi tumit/vena, waktu, alasan) | `catatan_persalinan`, `penilaian_awal_keperawatan_kebidanan_ranap`, `penilaian_bayi_baru_lahir`, `surat_pernyataan_tidak_shk` (SHK ditolak). Lokasi & waktu sampel SHK **diisi manual** (tidak ada di SIMRS). |
| Alteplase | diagnosa stroke infark / CBG G-4-14-* | alteplase_ind | manual (dikirim hanya bila bagian aktif) |
| Bayi baru lahir (payor 73) | jaminan 73 | `nomor_kartu_t = klaim_ibu`, `bayi_lahir_status_cd` 1/2 | saran dari `pasien_bayi.kelainan` |
| Identitas khusus (payor 71–75) | jaminan 71–75 | `nomor_kartu_t` (nik/kitas/paspor/kartu_jkn/kk/…) | manual |
| TB / SITB | diagnosa A15–A19 **atau** `label_tb` aktif | nomor register SITB, Validasi/Batal, status per **SEP** | `label_tb`, tabel baru `inacbg_validasi_sitb` (§8) |

**Aturan kontekstual JSON**: parameter opsional hanya dikirim bila bagiannya aktif — agar nilai yang
diisi coder di web E-Klaim tidak tertimpa (manual: parameter yang tidak dikirim = tidak berubah).

### Langkah 2 — Coding iDRG

- Tabel diagnosa (ICD-10 2010 IM, `icd_idrg`): kode, nama, utama/sekunder, hapus; cari cepat kode/nama.
- Peringatan di tempat (kriteria 2–3): kode **header/tidak valid** (`VALIDCODE=0`, mis. C64), kode **tidak boleh utama**
  (`ACCPDX≠Y`, mis. D63.8), kode IM turunan (mis. 90.09 → 90.090).
- Tabel prosedur (ICD-9-CM 2010 IM): kode, nama, **multiplicity** (+n), baris berulang untuk **setting** (kriteria 4).
- Tombol "Ambil dari SIMRS" (port `ambilDataDariDataSjp` / `diagnosa_pasien`, `prosedur_pasien`).
- Grouping iDRG = new_claim (bila perlu) → set_claim_data → idrg_diagnosa_set → idrg_procedure_set → grouper stage 1
  → (top-up tersedia → dialog pilih top-up, qty) → stage 2. Galat E2066 → petunjuk SITB (sudah ada di form lama).
- Hasil di panel kanan: MDC, DRG, cost weight (+KRIS, total tarif bila server mengirim), top-up.
- Final iDRG / Edit ulang iDRG sesuai §5.

### Langkah 3 — Coding INACBG

- Import iDRG → INACBG (`idrg_to_inacbg_import`, keseluruhan dulu — kriteria 13), lalu koreksi.
- Tabel diagnosa/prosedur INACBG (`icd_inacbg`); kode **IM tidak berlaku** ditandai merah "tidak berlaku" (kriteria 14).
- Grouping stage 1 → special CMG (procedure, prosthesis, investigation, drugs) → stage 2.
- Selisih bayar naik kelas (`inacbg_selisihbayar`).
- Final INACBG → simpan diagnosa ke `diagnosa_pasien` konsisten + `updateResumePasienRanap` (perilaku lama dipertahankan).

### Langkah 4 — Final & kirim

- Sebelum final: `satusehat_encounter_set` (ringkasan resource SatuSehat, tidak memblokir — sama seperti lama).
- Final klaim (`claim_final`, coder_nik) → Kirim online (`send_claim_individual`) → Cetak (`claim_print` → PDF, pratinjau + cetak, port `PDFPrintable`).
- Cek status BPJS (`get_claim_status`; E2020 = WS BPJS tidak merespons → ditampilkan sebagai info, bukan galat fatal).
- Edit klaim (`reedit_claim`) dengan konfirmasi.
- Semua aksi final/kirim meminta konfirmasi dengan ringkasan (nama, SEP, CBG, tarif).

## 7. Interaksi & kemudahan

- Enter berpindah isian (`Valid.pindah`); Ctrl+S simpan data klaim; Ctrl+G grouping langkah aktif; Esc tutup dialog cari.
- Validasi sebelum kirim (isian wajib, tanggal, coder NIK terdaftar) tampil di tempat + daftar di atas tombol.
- Pesan galat E-Klaim diterjemahkan untuk kode yang sering (E2004 belum ada klaim, E2028 jenis rawat, E2066 SITB,
  E2012 tanggal, E2005/E2006 coder) + teks asli server.
- Panel Respons menampilkan request/response terakhir (tanpa kunci), membantu IT saat ada laporan seperti RS lain.
- Form hanya-baca untuk user tanpa hak koder (cek `inacbg_coder_nik` seperti sekarang).

## 7a. Aktivasi manual & koreksi oleh petugas

Deteksi otomatis bisa keliru (diagnosa belum dikoding, data RM belum lengkap, SEP salah kelas), jadi
**setiap bagian kontekstual punya saklar tiga keadaan** yang bisa diubah koder:

| Keadaan | Arti | Tampilan |
|---|---|---|
| Otomatis | Aktif/tidak mengikuti syarat deteksi (§6) | label abu "otomatis: terdeteksi"/"otomatis: tidak terdeteksi" + alasannya (mis. "diagnosa A15.0") |
| Aktif manual | Dipaksa aktif walau tidak terdeteksi | label biru "diaktifkan petugas" |
| Nonaktif manual | Dipaksa tidak aktif walau terdeteksi | label abu-oranye "dinonaktifkan petugas" |

- Berlaku untuk: Eksekutif, ICU/ventilator, HD, Kantong darah, Apgar, Persalinan, Alteplase, Bayi baru lahir,
  Identitas khusus, TB/SITB, Naik kelas, ADL.
- Pilihan disimpan **per SEP** (`idrg_klaim_tambahan.bagian_manual`, §8) → saat form dibuka lagi tetap sama.
  "Otomatis" tidak disimpan (selalu dihitung ulang).
- Bagian **Nonaktif** → parameternya **tidak dikirim** (nilai di E-Klaim tidak berubah). Untuk *menghapus*
  nilai yang sudah terlanjur terkirim, bagian menyediakan tombol "Kosongkan di E-Klaim" yang mengirim nilai
  netral sesuai manual (mis. `alteplase_ind = 0`, apgar/persalinan tidak dikirim, top-up `#`, COB `#`), dengan konfirmasi.
- Semua nilai yang diisi otomatis **bisa diubah** petugas; tiap bagian punya tombol "Muat ulang dari SIMRS"
  untuk kembali ke data RM terbaru. Nilai yang diubah manual ditandai (ikon pensil) agar jelas mana koreksi petugas.
- Koreksi status (kriteria 25, kasus seperti RS lain):
  - **Sinkronkan dari E-Klaim**: `get_claim_data` → bandingkan status & hasil grouping server dengan tabel lokal →
    tampilkan selisih → petugas memilih "pakai data server" (perbarui tabel lokal) atau "biarkan".
  - **Catatan klaim lokal tanpa klaim di server** (E2004): tawarkan hapus baris `inacbg_klaim_baru` SEP itu agar
    Grouping iDRG mengirim `new_claim` ulang (sudah diterapkan di form lama 10 Des).
  - Langkah terkunci tetap bisa **dibuka untuk dilihat**; aksi yang akan ditolak server (mis. grouping INACBG
    sebelum final iDRG) tetap tidak dijalankan.
- Jejak: setiap aksi aktivasi manual, kosongkan, sinkron, hapus catatan lokal dicatat di `idrg_klaim_log` (§8)
  dengan user dan waktu — membantu audit koder/verifikator.

## 8. Data & migrasi

Tabel lama **tidak diubah**: `idrg_diagnosa`, `idrg_prosedur`, `idrg_grouper`, `idrg_topup`, `inacbg_*`,
`tarif_data`, `inacbg_validasi_tb`.

Tabel baru (latin1, mengikuti tabel klaim yang ada; FK ke `bridging_sep(no_sep)` ON DELETE CASCADE seperti `inacbg_klaim_baru`):

```sql
-- migrasi_klaim_idrg_baru_YYYYMMDD.sql (rancangan)
CREATE TABLE IF NOT EXISTS idrg_klaim_tambahan (
  no_sep varchar(40) NOT NULL PRIMARY KEY,
  kelas_eksekutif enum('0','1') NOT NULL DEFAULT '0',
  alteplase_ind enum('0','1') NULL,
  nomor_kartu_t varchar(20) NULL,
  bayi_lahir_status_cd enum('1','2') NULL,
  bagian_manual varchar(500) NULL,   -- JSON saklar §7a, mis. {"alteplase":"on","icu":"off"}
  nilai_manual text NULL,            -- JSON isian yang dikoreksi petugas (tarif, vital, tanggal, dll.)
  diperbarui datetime NOT NULL,
  diperbarui_oleh varchar(20) NULL,
  CONSTRAINT FOREIGN KEY (no_sep) REFERENCES bridging_sep (no_sep) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS idrg_klaim_persalinan (
  no_sep varchar(40) NOT NULL,
  urutan tinyint NOT NULL,
  cara enum('vaginal','sc') NOT NULL,
  waktu_lahir datetime NOT NULL,
  letak_janin enum('kepala','sungsang','lintang') NOT NULL,
  kondisi enum('livebirth','stillbirth') NOT NULL,
  use_manual enum('0','1') NOT NULL DEFAULT '0',
  use_forcep enum('0','1') NOT NULL DEFAULT '0',
  use_vacuum enum('0','1') NOT NULL DEFAULT '0',
  shk_ambil enum('ya','tidak') NULL,
  shk_lokasi enum('tumit','vena') NULL,
  shk_waktu datetime NULL,
  shk_alasan enum('tidak-dapat','akses-sulit') NULL,
  PRIMARY KEY (no_sep, urutan),
  CONSTRAINT FOREIGN KEY (no_sep) REFERENCES bridging_sep (no_sep) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE IF NOT EXISTS inacbg_validasi_sitb (
  no_sep varchar(40) NOT NULL PRIMARY KEY,
  no_rkm_medis varchar(15) NOT NULL,
  no_sitb varchar(30) NOT NULL,
  waktu datetime NOT NULL,
  KEY (no_rkm_medis),
  CONSTRAINT FOREIGN KEY (no_sep) REFERENCES bridging_sep (no_sep) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- jejak aksi petugas (§7a); tanpa FK agar log tetap ada walau SEP dihapus
CREATE TABLE IF NOT EXISTS idrg_klaim_log (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  no_sep varchar(40) NOT NULL,
  waktu datetime NOT NULL,
  petugas varchar(20) NOT NULL,
  aksi varchar(40) NOT NULL,        -- aktif_manual, nonaktif_manual, kosongkan, sinkron, hapus_lokal, final, kirim, ...
  rincian varchar(1000) NULL,       -- ringkas, tanpa kunci/token
  KEY (no_sep), KEY (waktu)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- arsip request/response E-Klaim (kriteria 25: simpan semua yang dikirim & diterima)
CREATE TABLE IF NOT EXISTS idrg_klaim_arsip (
  id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
  no_sep varchar(40) NOT NULL,
  waktu datetime NOT NULL,
  metode varchar(40) NOT NULL,      -- set_claim_data, grouper, claim_final, ...
  kode_respons varchar(10) NULL,    -- 200 / E20xx
  permintaan mediumtext NULL,       -- JSON request (sebelum enkripsi; tanpa kunci)
  respons mediumtext NULL,          -- JSON response (sesudah dekripsi)
  KEY (no_sep, metode), KEY (waktu)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

-- pengaturan fitur (§8a); satu baris per kunci
CREATE TABLE IF NOT EXISTS idrg_klaim_setting (
  kunci varchar(40) NOT NULL PRIMARY KEY,
  nilai varchar(200) NOT NULL,
  keterangan varchar(200) NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
```

Semua `CREATE TABLE IF NOT EXISTS` → migrasi aman dijalankan ulang, dan **tidak ada `ALTER`/`DROP` pada tabel lama**.
Hak akses: memakai hak yang sudah ada (`inacbg_coder_nik` + menu IDRG); pengaturan §8a hanya untuk Admin Utama —
tidak perlu kolom baru di tabel `user`.

Tipe kunci sudah dicocokkan dengan dump dev: `bridging_sep.no_sep` = varchar(40) latin1, `pasien.no_rkm_medis` = varchar(15) latin1
(catatan: `idrg_grouper.no_sep` lama varchar(30) — tidak diubah). Cek ulang di DB produksi sebelum migrasi dijalankan.
Validasi SITB: tulis ke tabel baru **dan** tetap ke `inacbg_validasi_tb` (agar form lama & laporan lama tetap jalan);
baca: per SEP dulu, lalu fallback per RM.

## 8a. Pengaturan & kesiapan versi juknis

Tujuan: form sudah **siap lengkap sekarang**, tetapi fitur yang bergantung pada versi E-Klaim/juknis dapat
dinyalakan/dimatikan tanpa membuat jar baru — bila server E-Klaim RS belum diperbarui, atau juknis berubah.

**Kunci `idrg_klaim_setting` (nilai bawaan aman = perilaku form lama):**

| Kunci | Bawaan | Fungsi |
|---|---|---|
| `versi_eklaim` | `otomatis` | `otomatis` = baca versi dari respons server (`metadata`/`get_claim_data`); atau isi manual mis. `5.10.7` |
| `form_baru_aktif` | `0` | `1` = menu "IDRG" membuka form baru; `0` = form lama (rollback instan tanpa ganti jar) |
| `fitur_persalinan` | `0` | kirim `persalinan.delivery` + SHK (min. 5.10.x, juknis persalinan) |
| `fitur_alteplase` | `0` | kirim `alteplase_ind` |
| `fitur_bayi_73` | `0` | kirim `nomor_kartu_t`/`bayi_lahir_status_cd` |
| `fitur_identitas_khusus` | `0` | kirim `nomor_kartu_t` untuk payor 71–75 |
| `fitur_eksekutif` | `1` | kelas 1 untuk rajal eksekutif |
| `fitur_sitb_per_sep` | `1` | simpan/baca SITB per SEP |
| `fitur_kris` | `otomatis` | tampilkan KRIS/total tarif bila server mengirim (revisi 20260623) |
| `wajib_encounter` | `0` | `1` = final klaim ditolak bila Encounter SatuSehat belum ada (bawaan: hanya peringatan) |
| `log_respons` | `1` | simpan request/response terakhir di Panel Respons |

- Menu **Pengaturan Klaim iDRG** (Admin Utama) menampilkan tabel ini + tombol "Uji koneksi E-Klaim"
  (memanggil method baca saja) dan versi server yang terdeteksi.
- Bila fitur **mati**, bagiannya tetap tampil sebagai info abu "fitur belum diaktifkan di Pengaturan" — petugas
  tahu ada isian yang belum dikirim; tidak ada parameter yang terkirim.
- Bila fitur **hidup tetapi server menolak** (galat parameter tidak dikenal/versi lama): pesan jelas
  "Server E-Klaim belum mendukung …; matikan fitur X di Pengaturan atau perbarui E-Klaim", klaim tidak rusak
  karena `set_claim_data` gagal utuh dan data lama di server tetap.
- Daftar parameter per versi disimpan di satu tempat (`KlaimJson`, tabel konstanta versi → parameter),
  jadi pembaruan juknis berikutnya = ubah satu kelas + uji JSON (§12), bukan menyisir form.
- Kode galat & pesan terjemahan juga di satu tempat (`KlaimGalat`) agar galat baru mudah ditambah.

**Urutan menyalakan di RS:** jalankan migrasi → pasang jar → `form_baru_aktif=1` di 1–2 PC koder dulu
(pengaturan per PC lewat `setting/database.xml` opsional `IDRGFORMBARU=yes` mengalahkan nilai tabel) →
uji beberapa klaim → nyalakan untuk semua → aktifkan fitur juknis satu per satu setelah diuji di E-Klaim dev.

## 9. Kompatibilitas data lama

| Kasus | Perilaku form baru |
|---|---|
| Klaim lama belum final | Terbuka di langkah sesuai status S0–S4; isian dari SIMRS + tabel lama; isian baru kosong/default |
| Klaim lama final (S5) | Hanya-baca, aksi kirim/cetak/status tetap |
| Klaim lama tanpa baris tabel baru | Dianggap "bagian tidak aktif" → parameter baru tidak dikirim → data E-Klaim tidak berubah |
| Validasi SITB lama (per RM) | Dipakai sebagai saran nomor; status valid hanya bila ada baris per SEP atau setelah Validasi ulang |
| Form lama | Tetap ada sebagai menu "IDRG (lama)" selama transisi; membaca tabel yang sama |
| Klaim dikerjakan bergantian di form lama & baru | Aman: keduanya menulis tabel lama yang sama dengan format sama; isian baru (§8) hanya diabaikan form lama |
| Rollback | `form_baru_aktif=0` → menu kembali ke form lama seketika; tabel baru dibiarkan (tidak dibaca form lama, tidak mengganggu). Rollback jar = pakai `rilis_` sebelumnya; tabel baru tetap aman karena hanya `CREATE IF NOT EXISTS` |
| Migrasi belum dijalankan | Form baru tetap jalan setara form lama: fitur yang butuh tabel baru otomatis nonaktif + pesan "jalankan migrasi_klaim_idrg_baru" (dicek sekali saat buka form) |

**Jaminan "tidak merusak data lama"** — diuji sebelum rilis:
1. Tidak ada `UPDATE`/`DELETE` ke tabel lama selain yang memang dilakukan form lama pada aksi yang sama
   (dibandingkan per method di uji JSON & uji DB).
2. Uji regresi: buka ≥ 20 klaim lama berbagai status (S0–S5) di DB salinan, simpan snapshot isi tabel
   `idrg_*`/`inacbg_*`/`tarif_data` sebelum & sesudah *membuka* form (tanpa aksi) → harus identik.
3. Klaim final lama tidak pernah dikirim `set_claim_data` ulang secara otomatis.

## 10. Keamanan

- PreparedStatement untuk semua query (form lama banyak sambung string, mis. `where no_sep='"+...+"'`).
- JSON lewat `JSONObject` → nama berisi `"`/`\` aman.
- Tidak menampilkan kunci/URL E-Klaim; Panel Respons hanya menampilkan JSON request/response.
- Hapus catatan lokal `inacbg_klaim_baru` (kasus E2004) hanya dengan konfirmasi, hanya baris SEP terkait.
- `idrg_klaim_arsip` berisi data pasien (nama, diagnosa) → hanya dibaca dari form klaim oleh koder/Admin;
  tidak diekspor, tidak ditulis ke log file; tidak pernah menyimpan kunci E-Klaim.
- Disarankan `/security-review` sebelum rilis (modul BPJS + data pasien).

## 11. Inventaris fitur form lama → form baru (tidak ada yang hilang)

| Form lama | Form baru |
|---|---|
| `setDiagnosa` (muat semua data) | `KlaimMuat` + `setDiagnosa` API sama |
| `klaimbaru`, `setdataklaim` | `KlaimLayanan.newClaim/setClaimData` + `KlaimJson` |
| `idrg_diagnosa`, `idrg_prosedur`, `getICD9/10`, multiplicity | Langkah 2 / `PanelKoding` |
| `cekDiagnosaUtama` (wajib satu diagnosa utama dicentang) | Validasi di `PanelKoding` sebelum grouping |
| `handleComboChange`, `getCombinedCodes`, `getSelectedCode` (special CMG) | Combo special CMG di panel kanan (Langkah 3) |
| `grouperidrg`, `grouperidrg2`, `pilihTopupIDRG`, `htmlHasilIDRG` | Langkah 2 + panel kanan |
| `finalklaimIDRG`, `editKlaimIDRG` | Langkah 2 (S1/S2) |
| `Import` / `idrgtoinacbg`, `chkAmbilDataIdrg` | Langkah 3 |
| `diagnosaINA`, `prosedurINA`, `grouper1`, `grouper2`, `buildSpecialCmg`, cmbProc/Pros/Inv/Drugs | Langkah 3 + panel kanan |
| `cmbSelisih`, `inacbg_selisihbayar` | Langkah 3 + panel kanan |
| `finalINA`, `editINA`, `updateResumePasienRanap` | Langkah 3 |
| `finalklaim`, `editKlaim`, `kirimonline`, `CetakKlaim` (`PDFPrintable`) | Langkah 4 |
| `CekStatus` (get_claim_data), `loadStatusKlaim` (get_claim_status) | Langkah 4 + panel kanan |
| `satusehatEncounterSet` | Langkah 4 + chip Encounter |
| `validasi_tb`, `batal_validasi_tb`, `checkDataTB`, petunjuk E2066/E2004 | Bagian TB/SITB |
| `checkRawatICU`, `checkVentilator`, `tampilkanDetailICU` | Bagian ICU |
| `loadApgarData`, `checkAndEnableApgar` | Bagian Apgar |
| `checkAndEnableKehamilan`, `loadDataKehamilanFromKebidanan`, `mapOnsetKontraksi` | Bagian Persalinan |
| `fillTekananDarah`, `setCaraMasuk`, `setStatusPulang` | Langkah 1 |
| `loadTarifData`, `saveTarifData`, `hitungtotalbiaya`, `setupAutoCalculation` | Langkah 1 tarif |
| `ambilDataDariDataSjp`, `ambilDataDariIdrgGrouping` | Tombol "Ambil dari SIMRS" / muat ulang hasil |
| `naik_turun_kelas`, `kelas_eksekutif`, `check_hd`, `kt_darah` | Langkah 1 / bagian kontekstual |
| Tabel cari kode (`tbDiagnosa*`, `tbProsedur*`, `InacbgCariIDRG`) | Cari cepat di `PanelKoding` + dialog lanjutan |

## 12. Rencana uji

1. **Uji JSON tanpa GUI**: untuk beberapa kunjungan dev, bandingkan JSON `set_claim_data` form lama vs `KlaimJson`
   (harus identik kecuali parameter baru yang sengaja ditambahkan).
2. **Harness E-Klaim dev** (perluas `UjiEklaimDev`, hanya method aman; tanpa final/kirim): alur S0→S4.
3. **Checklist 25 kriteria Kemenkes** di form baru (kode uji: C64, Z99, D63.8, 90.09, 86.2, 86.22,
   RI `S73.02#S87.9#E11.9` / `81.53#86.28+2#91.799#86.28+4`, RJ `D56.1`, ungroupable I50.0 & 062).
4. Skenario khusus: TB/SITB, persalinan + SHK, bayi payor 73, stroke + alteplase, HD, ICU+ventilator,
   naik kelas VIP, top-up, special CMG, klaim lama final (hanya-baca).
5. Uji di `sikgitfeb` + E-Klaim dev; berhenti sebelum final/kirim online kecuali skenario yang disetujui.

### 12a. Matriks 25 kriteria Kemenkes → form baru

| No | Kriteria | Pemenuhan di form baru |
|---|---|---|
| 1 | Development environment | Pengembangan & uji di `sikgitfeb` + E-Klaim dev 192.168.9.12; harness menolak URL non-dev |
| 2 | ICD-10 2010 IM | Cari/validasi dari `icd_idrg`; tanda header/invalid & tidak-boleh-utama di tempat |
| 3 | ICD-9-CM 2010 IM | Idem untuk prosedur; kode turunan IM disarankan (90.09 → 90.090) |
| 4 | Multiplicity & setting | Kolom jumlah (+n) dan baris berulang per setting di `PanelKoding` |
| 5 | iDRG paling pertama | Langkah 3 terkunci sebelum final iDRG |
| 6 | Grouping iDRG | Stage 1/2 + top-up; skenario positif/negatif di §12 |
| 7 | Tombol final iDRG setelah grouping valid | Mesin status S1 |
| 8 | Tidak ada final bila ungroupable | Final iDRG tidak tampil (I50.0, 062) + alasan ditampilkan |
| 9 | Final iDRG | `idrg_grouper_final` |
| 10 | Form disabled setelah final iDRG | Langkah 1–2 hanya-baca di S2+ |
| 11 | Edit ulang iDRG menggantikan final | S2/S3 |
| 12 | INACBG hanya setelah final iDRG | S2 membuka Langkah 3; coding INACBG boleh berbeda |
| 13 | Import keseluruhan iDRG → INACBG | `idrg_to_inacbg_import` lalu koreksi |
| 14 | Peringatan IM "tidak berlaku" | Baris merah + ikon + teks "tidak berlaku di INACBG"; grouping diblok sampai diganti/dihapus |
| 15 | Grouping INACBG (+ top-up) | Stage 1/2 + special CMG |
| 16–17 | Final INACBG hanya bila valid | Mesin status S3 |
| 18 | Final INACBG | `inacbg_grouper_final` |
| 19 | Edit ulang INACBG menggantikan final | S4 |
| 20 | Final klaim hanya setelah INACBG final | S4 |
| 21 | Final klaim | `claim_final` + coder NIK |
| 22–23 | Kirim & cetak hanya setelah final klaim | S5 |
| 24 | Edit ulang iDRG/INACBG hilang setelah final klaim | S5 (Edit klaim = `reedit_claim` terpisah) |
| 25 | Data SIMRS sinkron dengan E-Klaim | Tabel lama + `idrg_klaim_arsip` (semua request/response) + Sinkronkan dari E-Klaim (§7a) |

## 13. Tahapan implementasi

| Tahap | Isi | Migrasi |
|---|---|---|
| A | `KlaimData`, `KlaimJson`, `KlaimLayanan`, `KlaimRepo`, `KlaimStatus`, `KlaimGalat`, `KlaimSetting` + uji JSON & harness dev | Tidak |
| B | Kerangka `KlaimIDRG` + Langkah 1 + saklar manual (§7a) + panel kanan | Tidak (saklar disimpan bila tabel ada) |
| C | Langkah 2–4 (fitur setara form lama) → uji 25 kriteria (§12a) | Tidak |
| D | Bagian baru: persalinan+SHK, alteplase, bayi 73, identitas khusus, SITB per SEP, arsip & log, Pengaturan | **Ya** (§8, satu file) |
| E | Menu: "IDRG" dikendalikan `form_baru_aktif`, "IDRG (lama)" cadangan; paket share RS lain | Tidak |
| F | Setelah ≥ 1 bulan stabil: lepas form lama | Tidak |

Satu file migrasi untuk semua tabel baru, dijalankan **sebelum** jar yang memuat form baru dipasang (aturan proyek).
Form baru tetap berfungsi setara form lama walau migrasi belum jalan (§9), jadi urutan yang keliru tidak merusak apa pun.

## 14. Keputusan (ditetapkan 10 Des 2026)

Prinsip: **semua fitur dibuat lengkap**, tetapi yang bergantung data RS/juknis dikendalikan pengaturan (§8a)
dan saklar manual petugas (§7a), sehingga tidak perlu keputusan di muka.

1. **Poli eksekutif**: fitur selalu ada; aktif otomatis dari `bridging_sep.eksekutif='1.Ya'`, bisa diaktifkan manual.
2. **SHK**: diisi di form klaim; saran otomatis dari `penilaian_bayi_baru_lahir`/`surat_pernyataan_tidak_shk`.
   Bila kelak ada form RM SHK, `KlaimMuat` cukup ditambah sumber baru.
3. **Menu**: menu "IDRG" yang ada dikendalikan `form_baru_aktif` (bawaan 0 = form lama) + menu cadangan
   "IDRG (lama)" selama transisi; form lama dilepas (Tahap F) setelah ≥ 1 bulan stabil di produksi.
4. **Skema**: hanya **tabel baru** (§8), tanpa mengubah tabel lama. Tetap perlu persetujuan saat migrasi
   akan dijalankan di produksi (sesuai aturan proyek).
