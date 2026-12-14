# Catatan Custom SIMRS Khanza "juli" (RS Parindu)

Daftar file **bawaan master Khanza** (mas-elkhanza/SIMRS-Khanza) yang sudah kita ubah,
supaya saat mengambil update dari master tidak tertimpa atau membingungkan.

Aturan: di file bawaan master, setiap baris yang kita ubah diberi penanda `// [juli]`.
Cari penanda itu (`grep -rn "\[juli\]" src`) untuk melihat semua perubahan kita.

Acuan master terakhir yang dibandingkan: `007ec26c` (27 Sep 2026, "Update Interface").

---

## 1. Tema tampilan (28 Sep 2026)

Widget memakai FlatLaf (`lib/flatlaf-2.6.jar`), dipasang sekali lewat `widget.TemaKhanza.pasang()`.
Widget tidak boleh lagi memanggil `UIManager.setLookAndFeel` sendiri (dulu dipanggil di setiap
konstruktor → form ~3x lebih lambat dan tampilan Nimbus/Windows saling timpa).

| File | Status di master | Perubahan kita |
|---|---|---|
| `src/widget/TemaKhanza.java` | **baru (juli)** | Semua warna/huruf/ukuran tema, Tahoma 11, kotak 23 px. **Palet diganti 2x atas permintaan user:** (1) 28 Sep siang, warna pendukung dari [Color Hunt "Blue Grey" #1](https://colorhunt.co/palettes/blue-grey); (2) 28 Sep sore, "warna ceria & fresh" — **AKSEN diganti dari `#009CD7` ke `#2E6FA0`** + warna pendukung dari [Color Hunt "Popular" — Teal ke Biru](https://colorhunt.co/palettes/popular) (`#15D8B3 #49A4BB #2E6FA0 #2F39A9`, hue 169-235°, semua sejuk, tidak bentrok merah/kuning status). `#2E6FA0` kontras vs putih 5.39 (naik dari `#009CD7` yg 3.12) — tab underline & fokus tombol lebih jelas. `TEAL_TERANG`/`BIRU_TUA` cadangan, belum dipakai. **Versi sebelum (Blue Grey #1) SUDAH DITIMPA**, tidak ada di histori git — kalau user minta kembali, re-derive dari percakapan atau screenshot `perbandingan_warna_tabel.png`/`toolbar_p1.png` di scratchpad sesi 28 Sep. |
| `src/simrskhanza/SIMRSKhanza.java` | ada | `widget.TemaKhanza.pasang()` di awal `main()` |
| `src/simrskhanza/frmUtama.java` | ada | `main()`: Nimbus diganti `TemaKhanza.pasang()` (+ menu Skrining TOLAC, lihat bagian 3). Method baru `terapkanTemaUtama()` dipanggil setelah `initComponents()`: teks menu Program/Presensi dll jadi gelap (dulu putih → hilang karena FlatLaf menyatukan menu bar ke title bar putih), toolbar putih→biru muda, status bar biru muda→putih, garis pemisah biru (dulu pink/magenta). Warna lama di .form tidak diubah. |
| — (bug FlatLaf, bukan file khusus) | — | **Menu "hilang":** FlatLaf default menyatukan JMenuBar ke title bar dan HANYA memberi lebar sebesar `MenuBar.setPreferredSize()` di .form (227px) → 3 dari 5 menu (Informasi, Anjungan & Antrian, Tentang Program) terpotong habis di luar batas itu. Perbaikan: `TemaKhanza.pasang()` set `TitlePane.menuBarEmbedded=false` — menu bar kembali jadi baris sendiri selebar penuh jendela (title "SIM RS Parindu" pindah ke baris title bar sendiri di kiri atas); sudut membulat & tombol jendela FlatLaf tetap dipakai. Kalau nanti ada JFrame lain dengan JMenuBar sempit, cek dulu lebar `setPreferredSize`-nya sebelum menyalahkan kode menu. |
| `src/widget/Button.java` | ada (juli sudah custom) | Gaya **tanpa kotak** (FlatLaf `borderless`): normal hanya ikon+teks, disorot/ditekan isi biru muda tanpa garis, fokus keyboard isi biru sangat muda (warna `TemaKhanza.TOMBOL_*`); `setGlassColor/setRoundRect/setCornerRadius` tetap ada |
| `src/widget/CekBox.java` | ada | Dirampingkan |
| `src/widget/ComboBox.java` | ada (juli custom) | Hapus `setLookAndFeel`; `forceBackground`/warna latar custom tetap |
| `src/widget/ScrollPane.java` | ada | Dirampingkan (tanpa ViewPortGlass) |
| `src/widget/Table.java` | ada | Dirampingkan (tinggi baris, belang, seleksi dari tema) |
| `src/widget/TabPane.java` | ada | Dirampingkan |
| `src/widget/TextBox.java` | ada | Turunan `usu.widget.TextBox` (bukan TextBoxGlass); tambah `setPlaceholder`, `setError` |
| `src/widget/TextArea.java` | ada (juli custom) | Hanya visual; popup editor & Enter tetap; tambah `setPlaceholder` |

**Catatan update:** master juga merombak widget pada commit `007ec26c` (gaya "Mac", aksen hijau).
Kita **tidak** mengambil widget master. Kalau master mengubah widget lagi, jangan timpa
`src/widget/*` — ambil fitur yang berguna saja dan sesuaikan lewat `TemaKhanza`.

## 2. Warna tabel (renderer `fungsi/WarnaTable*`)

Standar warna status terpusat di `src/fungsi/WarnaKhanza.java` (**baru, juli**):
satu warna = satu arti; warna teks otomatis hitam/putih mengikuti kontras.
Arti warna mengikuti master (mis. "Sudah" = merah).

### 2a. File bawaan master — diubah minimal, bertanda `// [juli]`

| File | Perubahan |
|---|---|
| `WarnaTable.java` (±1396 form) | Belang pink → `TemaKhanza.ZEBRA`; baris terpilih disorot |
| `WarnaTable2.java`, `WarnaTable3.java` | Sama seperti di atas; warna kolom khusus tetap |
| `WarnaTable4.java`, `WarnaTable5.java` | Belang + sorotan baris terpilih |
| `WarnaTablePEWS/PEWSD/MEOWS/EWSNeonatus.java` | Belang + sorotan; **teks hitam** di latar kuning/hijau/oranye (dulu hijau/putih, kontras 1,3–1,6); merah `Color.RED` → `(210,0,0)` agar teks putih terbaca |
| `WarnaTableKelengkapanOperasi.java` | Belang + sorotan; merah → `(210,0,0)` |

Cara menerapkan ulang setelah update master: bandingkan file master baru dengan versi kita,
lalu salin ulang baris-baris bertanda `// [juli]`.

### 2b. File custom juli — bebas diubah, memakai `WarnaKhanza`

`WarnaTable1` (Registrasi/MJKN), `WarnaTableIGD`, `WarnaTableKasirRalan` (asal master, sudah
dirombak total), `WarnaTableKasirRanap`, `WarnaTableMapingDiet`, `WarnaTableResep`,
`WarnaTableStokObat`, dan renderer di `bridging/SatuSehatKirimEpisodeOfCare.java`.

Perilaku baru:
- **Baris terpilih** di tabel berstatus: warna status tetap terlihat + garis ungu atas-bawah + teks tebal.
  Baris tanpa status: latar ungu penuh seperti dulu.
- **MJKN belum check-in**: kedip hijau tua ↔ putih bertulisan hijau tebal
  (dulu fase padam sama persis dengan "MJKN sudah check-in").
- Teks di "Dirawat", "Batal", "Dirujuk/Pulang Paksa", "Berkas Diterima" otomatis gelap agar terbaca.
- **Meninggal** (keputusan RS, 28 Sep 2026): abu-abu KHUSUS meninggal (152,152,156, kesan berkabung)
  + teks tebal, dan **didahulukan di atas "Sudah Bayar"**. **Dirujuk / Pulang Paksa** pindah ke
  biru-abu muda (190,205,225) — di master Khanza ketiganya satu warna abu-abu.
  (IGD & Kasir Ralan; konstanta `WarnaKhanza.MENINGGAL` / `DIRUJUK_PULANG_PAKSA`.)

Hasil uji kontras (standar WCAG ≥ 4,5): sel tidak terbaca turun dari **54 → 0**.

### 2c. Strip keterangan warna (28 Sep 2026)
`src/fungsi/KeteranganWarna.java` (**baru, juli**) — strip "Keterangan warna" di bawah tabel,
warnanya diambil dari `WarnaKhanza` (selalu sama dengan renderer), otomatis turun baris bila layar sempit.
Dipasang lewat kode (bukan .form) dengan **1 baris bertanda `// [juli]`** tepat setelah `initComponents()` di:

| Form | Status di master | Baris |
|---|---|---|
| `src/simrskhanza/DlgReg.java` | ada | `KeteranganWarna.pasangDiBawah(Scroll, untukRegistrasi())` |
| `src/simrskhanza/DlgIGD.java` | ada | `KeteranganWarna.pasangDiBawah(Scroll, untukIGD())` |
| `src/simrskhanza/DlgKasirRalan.java` | ada | `KeteranganWarna.pasangDiBawah(Scroll1, untukKasirRalan())` |

Untuk mencabut strip: hapus baris itu saja.

### 2d. Keputusan kebijakan
- "Sudah" = merah (standar master) **dipertahankan**; di EWS merah berarti bahaya — diperjelas lewat strip keterangan.

## 3. Fitur yang diambil dari master (28 Sep 2026)

| File | Keterangan |
|---|---|
| `src/rekammedis/RMSkriningTOLAC.java/.form` | Versi baru master |
| `src/simrskhanza/frmUtama.java` | Menu Skrining TOLAC (3 tempat daftar menu) |
| `src/fungsi/validasi.java` | Method `LoadTahun2` |
| `src/laporan/DlgRl32/37/38.java`, `report/rptRl37/38.*` | RL 3.2, RL 3.7/3.8 kolom L/P |
| `src/48x48/pregnant-woman_14373989.png` | Ikon menu TOLAC |
| `update_skrining_tolac_20260927.sql` | Migrasi tabel `skrining_tolac` (wajib dijalankan sekali) |

Yang **sengaja tidak diambil** dari master: widget tampilan baru, penggantian `JTabbedPane`
→ `widget.TabPane` di ±200 form, fitur sembunyikan dialog saat minimize.

## 3b. Bug lama (bukan dari tema): ikon status internet/server kosong

`src/fungsi/NetworkMonitorService.java` — `updateInternetStatus`/`updateServerStatus` hanya
memasang ikon `lblInternetStatus`/`lblServerStatus` kalau hasil cek **berubah** dari nilai
sebelumnya. Nilai awalnya `false`; kalau hasil cek PERTAMA kebetulan juga `false`
(internet/DB belum siap sesaat setelah aplikasi dibuka), `false != false` tidak terpenuhi
dan ikon **tidak pernah dipasang sama sekali** — ini bug lama, ada sejak sebelum tema,
ditemukan 28 Sep 2026 lewat laporan user. Fix: tambah penanda `internetIconTerpasang` /
`serverIconTerpasang` supaya cek pertama SELALU memasang ikon apa pun hasilnya.

## 3c. Bug lama (bukan dari tema): indikator internet/server "warning" padahal koneksi normal

`checkInternet()`/`checkServer()` di `NetworkMonitorService.java` dulu memakai
`InetAddress.isReachable()` (ping/ICMP) ke `DNS_IP` (mis. 8.8.8.8, lihat `database.xml`) dan
`SERVER_IP`. Banyak jaringan/router memblokir ping keluar walau browsing normal (port 80/443)
tetap jalan, dan Windows Firewall SECARA DEFAULT memblokir ping masuk ke server — jadi kedua
pengecekan bisa melaporkan "terputus" padahal jaringan sehat. Ditemukan 28 Sep 2026 lewat
laporan user (IPDNS 8.8.8.8 tapi indikator warning, padahal browsing normal).

Fix: ganti jadi sambungan TCP nyata (`bisaKonekTcp`), bukan ping — `checkInternet()` ke
`DNS_IP:53` (port DNS, hampir selalu terbuka di server DNS publik), `checkServer()` ke
`SERVER_IP:DB_PORT`. "Connection refused" (paket sampai, port itu saja tertutup) tetap
dihitung tersambung. Diuji lewat reflection: koneksi ke port terbuka & host yang benar-benar
tidak merespons (timeout) sudah benar; kasus "connection refused" tidak bisa diverifikasi di
sandbox pengembangan ini (jaringannya men-drop paket, bukan menolak aktif seperti Windows
sungguhan) — tapi ini cuma pemanis untuk `checkServer()`, bukan inti perbaikan; laporan asli
user (internet/DNS publik) sudah dipastikan benar dengan tes nyata ke 8.8.8.8:53.

## 3d. Bug lama (terbongkar oleh FlatLaf): tombol naik/turun bulan & tahun di kalender hilang

`widget.Tanggal` (pemilih tanggal) memakai pustaka pihak ketiga `uz.ncipro.calendar` (2003,
`lib/calendar.jar`, tidak ada source aslinya — `calendar-src.jar` ternyata juga bytecode).
Popup kalendernya memilih tampilan dengan mencocokkan NAMA Look and Feel aktif ke string
persis `"Metal"`/`"Motif"`/`"Windows"` — sama sekali tidak mengenal `"FlatLaf"`. Kalau tak ada
yang cocok, `popupEditor` gagal terpasang dan kode aslinya bahkan melempar
`NullPointerException` di dalam `updateUI()` (biasanya "diselamatkan" secara kebetulan oleh
widget lama yang dulu memanggil `setLookAndFeel` berulang-ulang di tiap konstruktor —
sempat membuat LAF aktif menjadi "Windows" persis saat popup dibuat; kebetulan itu hilang
begitu widget dirampingkan). Tombol naik/turun bulan & tahun ternyata sepasang `JScrollBar`
tersembunyi (`uz.ncipro.calendar.JSpinField`) — tema global (`ScrollBar.showButtons=false`,
gaya tipis modern) ikut menyembunyikannya.

Fix di `updateUI()` milik `widget.Tanggal` (override total, tidak panggil `super.updateUI()`):
paksa pakai `MetalJDateTimePickerUI` (murni Java, tidak tergantung LAF aktif) lalu pasang
`FlatLaf.style: showButtons: true` KHUSUS pada kedua JScrollBar di dalam popup kalender ini
saja — scrollbar lain di aplikasi tetap tipis modern. Diuji dengan membuka popup sungguhan
dan menangkap komponennya langsung (bukan tiruan): tombol segitiga naik/turun tampil kembali.

**Diganti total 5 Nov 2026 (optimasi):** popup pustaka itu membangun kalender lengkap (49
`JButton` + 2 spinner) di SETIAP kolom tanggal saat form dibuat (~3,2-4,1 ms per kolom;
dipakai 2.561 kali di form). `widget.Tanggal` sekarang menyimpan tanggalnya sendiri dan
kalender (satu komponen yang digambar sendiri: mode hari/bulan/tahun, roda mouse geser
bulan, tombol "Hari ini", nama hari/bulan Indonesia, minggu mulai hari Minggu seperti dulu)
baru dibuat saat popup pertama dibuka → buat kolom ~1,6 ms (2,3x lebih cepat). Kolom memakai
tampilan FlatLaf seperti `widget.ComboBox` (panah diganti ikon kalender). Tetap turunan
`JDateTimePicker` (`Valid.SetTgl`, `Valid.pindah`, `Sequel.cariIsi` tidak berubah); API &
urutan event ItemListener sama (diuji berdampingan versi lama/baru: setDate, ketik+Enter,
format jam, getFormattedDate; popup memilih tanggal mempertahankan jam). Seperti versi lama,
mengganti tanggal TIDAK memicu propertyChange pada kolom. Versi lama: `_backup_tema_20261105/`.

## 3e. Bug lain terbongkar oleh FlatLaf: garis tabel hilang (mis. Nilai APGAR)

`Table.showHorizontalLines`/`showVerticalLines` sudah di-set `true` di `TemaKhanza`, tapi
garis tabel tetap tidak terlihat di beberapa tabel (dilaporkan lewat tabel Nilai APGAR).
Penyebab: FlatLaf punya default TERSENDIRI `Table.intercellSpacing = 0,0` (gaya modern tanpa
jarak antarsel) yang tidak ikut saya timpa. Garis grid Swing digambar TEPAT di celah antarsel
(intercellSpacing) — kalau celahnya 0, `showHorizontalLines`/`showVerticalLines`=true jadi
percuma karena garisnya tidak punya ruang untuk digambar sama sekali. FlatLaf juga membaca
`Table.intercellSpacing` HANYA SEKALI saat tabel dibuat dan menyimpannya di UI delegate —
memanggil `table.setIntercellSpacing(...)` belakangan pada tabel yang sudah jadi TIDAK
berpengaruh, harus ditimpa di level tema (global) sebelum tabel dibuat.

Fix: `TemaKhanza.pasang()` tambah `d.put("Table.intercellSpacing", "1,1")`. Diuji dengan
tiruan persis tabel Nilai APGAR (kolom, isi, renderer `WarnaTable5`) — garis muncul kembali.

## 3f. Login dimodernkan (28-29 Sep 2026, permintaan user)

`DlgLogin` di `frmUtama.java`: kartu putih flat (360x460, dari 330x310) menggantikan
panel kaca krem (`usu.widget.glass.PanelGlass`, `panelGlass1`) + gradasi pink
(`internalFrame3.setWarnaAtas`) + bingkai timbul (etched border) + tombol bevel timbul.
Label "ID User"/"Password" ditambah di atas tiap kotak (dulu cuma ikon kecil di kiri).
`widget.PasswordBox` (baru, dipakai `edAdmin` & `edPwd`) dirampingkan meniru `widget.TextBox`
+ `setPlaceholder`. `BtnLogin` diberi latar terisi warna aksen (satu-satunya aksi utama di
layar ini, beda dari gaya tanpa-kotak di form lain); `BtnCancel` jadi teks abu-abu polos.

**Perilaku FUNGSIONAL tidak diubah sama sekali** (captcha, validasi kosong, navigasi
fokus/Enter, dan yang terpenting: tombol mata `jToggleButton1` tetap membuka **kedua**
`edAdmin` maupun `edPwd` sekaligus, sesuai permintaan eksplisit user). Yang dihapus HANYA
6 method `edAdmin/edPwd/txtCaptchaFocusGained/Lost` yang dulu membuat kotak transparan saat
tidak fokus (efek kaca lama) — sekarang kotak selalu terlihat, tanda fokus otomatis dari
FlatLaf (garis biru), bodynya jadi kosong/no-op, bukan dihapus totally supaya
GEN-FIRST/GEN-LAST marker NetBeans tetap utuh.

`jLabel4`/`jLabel5` (ikon kecil user/gembok) dan `panelGlass1` sengaja TIDAK dihapus
deklarasinya (masih ada di field & tetap dikonstruksi di awal `initComponents()`) —
cuma tidak lagi ditambahkan ke tampilan (supaya bagian akhir file, blok deklarasi variabel
GEN-BEGIN, tidak perlu disentuh sama sekali; risikonya minimal, cuma beberapa objek yatim
piatu yang tidak pernah tampil).

Diverifikasi dengan merender ULANG PERSIS blok kode yang ditulis ke frmUtama.java (bukan
tiruan desain lain) — hasil identik dengan yang diharapkan.

## 3g. Dialog Perlindungan Data Pribadi dimodernkan (29 Sep 2026)

`DlgNotif`/`internalFrame6` di `frmUtama.java` (dipicu `showPDPDisclaimer()` setelah login
berhasil): kartu putih flat (600x320, dari 600x300) menggantikan panel kuning + tombol
bevel timbul, konsisten dengan gaya login. Kotak isi (`textArea1`) jadi latar abu sangat
muda + border, bukan kuning. `BtnOk` ("Saya Mengerti") diberi latar terisi warna aksen
(sama seperti `BtnLogin`); `BtnCancel1` ("Batal") jadi teks abu-abu polos. Ikon segitiga
peringatan (`attention-icon.png`) dipertahankan apa adanya. **Logika tidak diubah**
(`userAgreed`, `BtnOkActionPerformed`/`BtnCancel1ActionPerformed` dispose `DlgNotif`).
Diverifikasi dengan merender ulang persis blok kode yang ditulis.

**Tambahan (29 Sep 2026):** teks yang diketik di `edAdmin`, `edPwd`, `txtCaptcha` (font
Tahoma) dibuat **tebal** (gaya `1`=BOLD, dari `0`=PLAIN) atas permintaan user. Label caption
"ID User"/"Password" dan judul tidak diubah.

**Tambahan (1 Okt 2026):** urutan Tab login diatur jadi ID User → Password → Captcha → Masuk
→ Batal. `jToggleButton1` (ikon mata) dan `button3` (refresh captcha) diberi
`setFocusable(false)` supaya DILEWATI saat Tab (urutan Tab mengikuti urutan `.add()` di
`initComponents()`; dua tombol ikon itu sebelumnya ada DI TENGAH urutan add antara edPwd dan
txtCaptcha, jadi tanpa ini Tab akan singgah ke keduanya dulu). Keduanya tetap bisa diklik
mouse seperti biasa. Diverifikasi dengan mensimulasikan Tab berulang pada replika kode asli.

## 3h. Sinkron upstream 2 Okt 2026 (2 commit baru: 28-29 Sep, `007ec26c`→`dfa0af2f`)

**Diambil:**
- **Fix `setAutoCreateRowSorter(true)`→`(false)` di 500 file** (tersebar di hampir semua
  modul: bridging, simrskhanza, inventory, keuangan, laporan, dll). Row-sorter aktif bikin
  indeks VIEW tabel berbeda dari indeks MODEL setelah user klik header kolom utk sortir —
  kode Khanza banyak yang langsung pakai `getValueAt(getSelectedRow(),...)` tanpa
  `convertRowIndexToModel`, jadi klik sortir bisa bikin salah ambil/edit baris. Backup di
  `_backup_tema_20260928/rowsorter_fix_20261002/` (500 file asli). Baru DIVERIFIKASI
  kompilasi pada sampel (25 file modul utama) — **belum dikompilasi/diuji menyeluruh**,
  karena repo ini berisi banyak sub-proyek NetBeans terpisah (KhanzaAntrianLoket,
  KhanzaHMSAnjungan, dst, masing2 classpath sendiri) yang tidak semua ikut tercek.
  Masih ada **121 file lain** di juli yang punya `setAutoCreateRowSorter(true)` tapi TIDAK
  termasuk 500 file di atas (tidak disentuh — bisa jadi form custom juli sendiri, belum
  dicek satu-satu).
- **RMSkriningTOLAC.java/.form diperbarui** ke versi upstream terbaru: hapus kolom/field
  "J.K." yang ternyata sisa copy-paste dari form "Skrining Hipertensi" lama (termasuk nama
  menu internal `MnSkriningHipertensi`→`MnSkriningTOLAC`), judul panel jadi
  "Data Skrining TOLAC - Poli Kebidanan", rapikan lebar label & spasi. **Perbaikan ukuran
  panel kita sendiri** (`FormInput` 100x313 → 800x460, dulu kepotong) **dipertahankan**
  (ditimpa ulang manual setelah copy upstream). Backup versi lama di
  `_backup_tema_20260928/tolac_update_20261002/`.
- **Laporan cetak baru** `report/rptFormulirSkriningTOLAC.jasper/.jrxml` ditambahkan (dulu
  belum ada sama sekali saat TOLAC pertama diimpor 27 Sep). Catatan: judul jendela print
  preview di kode upstream masih salah ketik "Formulir Skrining Hipertensi" (bukan TOLAC) —
  SENGAJA tidak saya perbaiki supaya tetap identik dengan upstream untuk sinkron berikutnya.

**TIDAK diambil (sama seperti keputusan sebelumnya):**
- `src/widget/Table.java` — upstream merombak ULANG widget Table versi MEREKA SENDIRI
  (pill seleksi hijau custom-paint, tanpa FlatLaf). Kita sudah punya jalan sendiri
  (FlatLaf + `TemaKhanza`), jadi diabaikan.
- 5 file `JTabbedPane`→`widget.TabPane` (mis. `DlgPasien.java`) — konsisten dgn keputusan
  lama, kita pakai tema FlatLaf sendiri untuk tab.
- `sik.sql`, `nbproject/private/private.xml`, file `.class`/`build.properties` — cuma data
  demo & state IDE lokal upstream, tidak relevan.
- **`KhanzaHMSServiceMobileJKNERM/.../frmUtama.java`** (modul ERM) — upstream
  MENYEDERHANAKAN rumus waktu task ID MobileJKN (hapus perbandingan dgn jam mulai jadwal
  dokter, langsung pakai `jam_reg`). **BELUM diambil** — ini bersinggungan langsung dengan
  kerja custom kita sendiri (lihat [[kirim_ulang_taskid_manual]]/`TaskIdMobileJKN`, yang
  punya logika "fallback" eksplisit). Perlu ditinjau manual dulu supaya tidak menghilangkan
  fallback yang sudah kita bangun. Juga modul ini kemungkinan bukan yang dipakai (lihat
  [[mobilejkn_antrean_service]]: "folder deployed TANPA ERM").

## 3j. Optimasi buka form: cache setting/database.xml (5 Nov 2026)

Profil JFR saat membuat DlgReg/DlgIGD/DlgRawatJalan/DlgKasirRalan (DB dev lokal): ~80% waktu
habis di `FileInputStream.read` -- setiap getter `fungsi.koneksiDB` (191 buah: AKTIFKANTRACKSQL,
PEMBULATANHARGAOBAT, AKTIFKANBILLINGPARSIAL, TANGGALMUNDUR, ...) membuka dan mem-parse ulang
`setting/database.xml`, dan setiap `new sekuel()`/`new validasi()` memanggil beberapa getter
(~95 ms per panggilan di PC dev). Sekarang `koneksiDB.pengaturan()` membaca berkas sekali,
memuat ulang otomatis bila `lastModified` berubah (dicek paling sering tiap 2 detik). Isi getter
tidak berubah kecuali baris pembuka (`try { Properties prop=pengaturan();`); field statis `prop`
dihapus supaya pemakaian yang terlewat gagal kompilasi. 12 getter Orthanc/MWL dulu juga tidak
menutup FileInputStream (bocor handle) -- ikut beres. Uji: 190 getter versi lama vs baru cocok
semua. Hasil (putaran hangat): DlgReg 1.450-2.550 -> 230-430 ms, DlgIGD 1.310-1.950 -> ~150 ms,
DlgRawatJalan 1.420-1.640 -> ~100 ms, 7 form 6,5-9,2 s -> 0,8-1,1 s.
Lanjutan (5 Nov 2026, siang): 60 file lain (66 tempat) masih memanggil
`prop.loadFromXML(new FileInputStream("setting/database.xml"))` sendiri -- TANPA buffer, parser XML
membaca byte per byte (~90 ms per baca vs ~0,5 ms dengan buffer) dan stream tidak ditutup. Diganti
mekanis menjadi `prop.putAll(fungsi.koneksiDB.setting());` (getter publik baru ke cache di atas);
pembacaan awal di cache diberi BufferedInputStream; modem.xml (smsservice) & noname.xml (sekuel2)
cukup diberi buffer. Uji: 8 getter folder/apotek sekuel2 lama vs baru cocok, 40 panggilan
3.906 -> 11 ms; DlgPemberianObat 121 -> 22 ms, DlgPenggajian 98 -> 7 ms, DlgCariReturBeli 113 -> 15 ms.
Sumber asli: `_backup_xmlbuffer_20261105/sumber_asli.tar` (+ daftar.txt). Subproyek Khanza*/ belum disentuh. DlgGantiNIP & DlgTransferNoRawat (try-with-resources) ikut
diganti. UPDATE UPSTREAM: `tools/sinkron-upstream.php --terapkan` kini merapikan pola ini otomatis pada
file yang diterapkan; `--rapikan-setting` untuk seluruh src/ (lihat README_PERUBAHAN_JULI.md bagian 6a).
Versi lama: `_backup_tema_20261105/koneksiDB.java`.

## 3k. Tanda warna data pasien belum lengkap di DlgReg (7 Nov 2026)

Permintaan user: petugas pendaftaran perlu tahu pasien (terutama pasien baru dari Mobile JKN/anjungan)
yang data dirinya belum lengkap. Hanya pengingat, TIDAK menghalangi pendaftaran.
- `src/simrskhanza/DlgReg.java`: 3 titik `[juli]` -- pemanggilan `tandaiKelengkapanPasien()` di `isCekPasien()`
  (setelah nama pasien terisi), `resetTandaKelengkapan()` di `emptTeks()`, dan dua metode baru + satu helper
  (`kolomBelumDiisi`) sebelum `getTextField()`.
- Efek: kotak nama pasien (`TPasien`) jadi merah muda (latar `#FFD6D6`, teks `#8A1C1C`) dengan garis merah
  (`TextBox.setError`), tooltip menyebut kolom yang kurang. Warna asli dipulihkan saat form dikosongkan atau pasien
  berikutnya lengkap.
- Kolom yang dicek (tabel `pasien`): NIK (harus 16 digit, bukan nol semua), no. telepon (minimal 8 digit),
  tempat lahir, nama ibu, alamat, pekerjaan, kelurahan/kecamatan/kabupaten. Kosong, `-`, atau hanya angka nol =
  belum diisi. Daftar kolom ditulis langsung di kode (bukan dari `set_kelengkapan_data_pasien`, karena pengaturan
  itu mewajibkan SEMUA kolom sehingga hampir semua pasien akan tertandai). Ubah daftar di `tandaiKelengkapanPasien()`.
- Kompilasi diuji dengan `javac` ke folder sementara (urutan classpath = `nbproject/project.properties`); tampilan
  warna diuji dengan tema FlatLaf (`widget.TemaKhanza`).
- **Daftar registrasi (7 Nov 2026, lanjutan):** kolom "Nomer RM" dan "Pasien" di tabel `tbPetugas` ikut berwarna
  merah muda + teks tebal merah tua untuk pasien yang datanya belum lengkap; kolom lain tetap mengikuti status baris
  (MJKN dan seterusnya), jadi informasi status tidak hilang.
  - `DlgReg.perbaruiTandaKelengkapanDaftar()` dipanggil dari `done()` di `tampil()` (1 baris `[juli]`): satu kueri
    per 200 No. RM yang tampil, aturan sama dengan `kekuranganDataPasien()` (dipakai bersama kotak nama pasien).
    Join wilayah memakai LEFT JOIN, jadi wilayah yang hilang ikut dihitung belum lengkap.
  - `fungsi/WarnaTable1.java`: `setBelumLengkap(Set<String>)` + pewarnaan kolom 7 dan 8 (kolom Nomer RM dan Pasien).
  - `fungsi/WarnaKhanza.java`: `BELUM_LENGKAP` (`#FFD6D6`) dan `TEKS_BELUM_LENGKAP` (`#8A1C1C`), dipakai bersama
    kotak nama pasien dan daftar. `fungsi/KeteranganWarna.java`: item legenda baru di `untukRegistrasi()`.
  - Baris yang ditambah lewat jalur lain (mis. `tabMode.addRow` langsung setelah simpan) baru berwarna pada
    muat ulang daftar berikutnya.
- **BPJS belum terbit SEP (7 Nov 2026, lanjutan):** kolom "No.Reg" dan "Jenis Bayar" berwarna kuning tua
  (`BELUM_SEP` `#FFE099`, teks `#7A4500` tebal) untuk registrasi yang SEP-nya belum ada.
  - Definisi sama dengan menu "Belum Terbit SEP BPJS": `kd_pj` ada di `password_asuransi` dan `no_rawat` belum
    ada di `bridging_sep`; ditambah `stts<>'Batal'`. Booking MJKN yang belum check-in (baris berkedip) tidak ditandai.
  - Yang dicek adalah SEP sudah TERBIT (ada di `bridging_sep`), bukan sudah dicetak: Khanza tidak menyimpan status cetak.
  - `DlgReg.perbaruiTandaBelumSEPDaftar()` dipanggil dari `done()` di `tampil()` (1 baris `[juli]`), satu kueri per
    200 No. Rawat. `WarnaTable1.setBelumSEP()`, `WarnaKhanza.BELUM_SEP/TEKS_BELUM_SEP`, legenda baru di
    `KeteranganWarna.untukRegistrasi()`. Tanda hilang pada muat ulang daftar setelah SEP terbit.
  - Lanjutan: SEMUA pasien BPJS kini bertanda: kuning tua = SEP belum terbit, biru muda (`SUDAH_SEP` `#D3E8FF`,
    teks `#134F86`) = SEP sudah terbit. Kolom sama (No.Reg, Jenis Bayar). `WarnaTable1.setSudahSEP()`.
    Satu kueri sekaligus menentukan keduanya (count `bridging_sep` per no_rawat).
- **Tanda SEP BPJS di Kasir Ralan (5 Des 2026):** meniru DlgReg. Kolom Jenis Bayar (9) dan No.Reg (14) pasien BPJS
  kuning tua = SEP belum terbit, biru muda = sudah terbit (`WarnaKhanza.BELUM_SEP/SUDAH_SEP`). Batal dan MJKN belum
  check-in tidak ditandai. Definisi kueri sama dengan DlgReg (`password_asuransi` + `bridging_sep`), jalan di `SwingWorker`.
  - `DlgKasirRalan.perbaruiTandaSEPKasir()` dipanggil dari `done()` di `tampilkasir()` (1 baris `[juli]`);
    `WarnaTableKasirRalan.setBelumSEP()/setSudahSEP()`; 2 item legenda baru di `KeteranganWarna.untukKasirRalan()`.
  - Hanya tampil bila `AKTIFKANWARNARALAN`=yes. Tanpa migrasi SQL. Kompil 3 file OK, belum diuji di aplikasi/DB.
- **Kueri tanda dijalankan di thread latar (7 Nov 2026):** `perbaruiTandaKelengkapanDaftar()` dan
  `perbaruiTandaBelumSEPDaftar()` mengambil cuplikan baris di thread antarmuka, menjalankan kueri di `SwingWorker`,
  lalu memasang hasil dan `repaint()` di `done()`. Counter `generasiLengkap`/`generasiSEP` membuang hasil lama bila
  daftar dimuat ulang sebelum kueri selesai. Daftar tampil seperti biasa; warna menyusul sesaat kemudian.
- **Pekerjaan tidak dicek untuk anak (7 Nov 2026):** `kekuranganDataPasien()` melewati kolom pekerjaan bila umur
  pasien < 17 tahun (`timestampdiff(YEAR,tgl_lahir,curdate())` di `SQL_KELENGKAPAN_PASIEN`); tanggal lahir
  kosong/nol dianggap dewasa. Kolom lain tetap dicek. Anjungan tidak terpengaruh: pemblokiran check-in butuh
  tempat lahir, nama ibu, dan pekerjaan kosong sekaligus, jadi anak baru tetap diarahkan ke loket dan lolos
  setelah petugas mengisi tempat lahir atau nama ibu.
- **Tanda SEP BPJS di daftar IGD (7 Nov 2026):** kolom No.Reg (1) dan Jenis Bayar (17) di `DlgIGD` berwarna
  oranye (`BELUM_SEP_IGD` `#FFB066`) = SEP belum terbit, teal (`SUDAH_SEP_IGD` `#9FE0D8`) = sudah terbit. Warna
  sengaja beda dari DlgReg karena seluruh baris IGD sudah berwarna status (kuning Batal, biru pucat Dirujuk).
  Query langsung ke `bridging_sep` (tanpa `CacheSEP`, agar tidak basi), per 200 baris, di `SwingWorker`
  (`DlgIGD.perbaruiTandaSEPDaftar()`, dipanggil dari `done()` di `tampil()`, counter `generasiSEP`). Definisi BPJS =
  `kd_pj` di `password_asuransi`, `stts<>'Batal'`. `WarnaTableIGD.setTandaSEP()`, legenda di `untukIGD()`.
  Label merah `loadLabelPasien()` (CacheSEP) tidak diubah. Usulan tertunda: peringatan serupa di label DlgReg.
- **Label SEP "RJ Kontrol" (8 Des 2026):** `fungsi/CacheSEP` (juli) — SEP rawat jalan dengan `bridging_sep.noskdp`
  terisi (bukan kosong/"-") tampil `(RJ Kontrol)`, mis. `0261R...0126 (RJ Kontrol) Poli: OBG Kelas: 3`, di label
  `loadLabelPasien()` DlgReg/DlgKasirRalan/DlgIGD/DlgKamarInap. Helper `CacheSEP.jenisPelayanan(jns, noskdp)` juga dipakai
  `BPJSDataSEP` saat simpan SEP (`// [juli]`). Fallback DB kini satu `PreparedStatement` (dulu 4 query sambung string).
  File cache diganti `cache/bridging_sep_v2.iyem` agar entri lama "RJ" tak dipakai; file lama boleh dihapus manual.
- **Label SEP/TB jadi chip berwarna (8 Des 2026):** `src/widget/ChipStatus.java` (**baru, juli**) — `Icon` yang
  menggambar chip membulat ke label `nosep`/`Nosep` yang sudah ada (tanpa ubah `.form`): No.SEP (biru + centang),
  jenis (RJ biru `AKSEN`, RJ Kontrol teal tua, RI `BIRU_TUA`), Poli, Kelas; peringatan "BELUM ADA SEP" merah pekat
  (`WarnaKhanza.SUDAH`) dan "PASIEN TB" merah muda. Chip yang tak muat lebar label disembunyikan dari kanan, teks
  lengkap di tooltip. `loadLabelPasien()` + pengosongan label di DlgKasirRalan/DlgIGD/DlgKamarInap/DlgReg memanggil
  `ChipStatus.tampilkan()`/`kosongkan()` (`// [juli]`). DlgReg tetap tanpa peringatan BPJS. `loadLabelPasienOld()`
  di DlgKamarInap tidak dipakai, dibiarkan.
- **Waktu tunggu anjungan diperpanjang (9 Nov 2026):** `IDLEDETIK` 60 -> 90, `FRISTATUNGGU` 60 -> 90 (per percobaan foto),
  `FRISTASIAP` 75 -> 90 di contoh setting. Kunci baru `HASILMINDETIK` (30): layar hasil tidak ditutup otomatis lebih
  cepat dari ini (sebelumnya dikodekan 10/20/25/45 detik); `DlgKiosk.tampilHasil()` memakai `max(detik, HASILMINDETIK)`
  dan menaikkan timer tanpa-sentuhan agar tidak menutup layar hasil lebih dulu. Bawaan kode bila kunci tidak ada:
  `HASILMINDETIK` 0 (perilaku lama), `IDLEDETIK` 60. Jar diperbarui di `anjunganmobile\` dan `dist\`.
- **Frista terkalibrasi dengan pasien asli (9 Nov 2026):** dialog sukses nyata: judul "Hasil Pengenalan Wajah",
  isi "Selamat Datang <NAMA> Anda berhasil verifikasi wajah" -> `SUKSES` lewat kata kunci `berhasil`; `FRISTANOMOR=nik`
  terbukti diterima. Perbaikan: `Frista.memuat()` kini mencocokkan KATA UTUH (nama pasien seperti "SALAHUDIN" tidak lagi
  memicu kata gagal "salah"). Log `[Frista] verifikasi wajah ...` kini menyertakan pesan untuk status selain SUKSES
  (sebelumnya `TIDAK_SIAP` tanpa sebab). Satu uji sempat `TIDAK_SIAP` tepat setelah login: sebabnya belum diketahui.
- **Uji Frista oleh IT + keyboard fisik (9 Nov 2026):**
  - Ikon wajah bulat kecil di pojok kanan bawah layar utama anjungan (`frmUtama.IkonUji`), hanya tampil bila `FRISTA=yes`
    dan `FRISTAPINUJI` (PIN petugas, `setting/anjunganmandiri.xml`) diisi. Warna: abu = belum ada data, hijau = Frista
    merespons pada kejadian terakhir, merah = kejadian terakhir `TIDAK_SIAP`.
  - Menyentuhnya membuka `DlgUjiFrista`: PIN -> `Frista.uji()` (buka Frista, login bila perlu, pastikan jendela utama,
    kecilkan; TIDAK mengetik nomor apa pun) -> hasil + tombol UJI ULANG + riwayat 8 kejadian terakhir.
  - Riwayat (`Frista.catat/riwayat`, 30 terakhir, hanya di memori sejak aplikasi dijalankan) memuat uji petugas dan
    verifikasi pasien (`DlgCheckinMJKN` mencatat No. Rawat, hasil, jumlah foto, durasi). Nama pasien dan teks dialog sukses
    TIDAK disimpan.
  - Uji dua jenis (setelah PIN): "CEK SIAP SAJA" (`Frista.uji`, hanya buka+login+jendela utama; dicatat sebagai
    "Uji petugas (siap)", BUKAN bukti kamera/wajah) dan "UJI LENGKAP DENGAN WAJAH" (petugas mengetik NIK/kartu sendiri di
    papan angka, lalu `Frista.verifikasi` sampai foto; dicatat "Uji petugas (wajah)"; nomor tidak disimpan di log).
  - Pemberitahuan untuk satpam (`Notifikasi.java`): tiap verifikasi wajah selesai (check-in pasien dan uji lengkap)
    berbunyi (lonceng 3 nada = berhasil, 2 nada rendah = perlu dibantu; dibangkitkan lewat javax.sound, tanpa berkas
    suara; kegagalan perangkat audio hanya dicatat di konsol) dan menampilkan spanduk hijau/oranye di layar utama
    (`frmUtama.perbaruiNotif`, tinggi tetap) selama `FRISTANOTIFDETIK` (90). Nama disamarkan ("BUDI S.") bila
    `FRISTANOTIFNAMA=samar` (bawaan); `FRISTACHIME=no` mematikan bunyi. Nama berasal dari data booking di DB, bukan
    dari dialog Frista.
  - Suara rekaman opsional: `FRISTASUARABERHASIL` / `FRISTASUARABANTU` = jalur berkas .wav PCM (absolut, atau relatif ke
    folder bat), diputar setelah nada (`Notifikasi.putarBerkas`, javax.sound Clip). Kosong = hanya nada;
    `FRISTACHIME=no` + kunci suara = suara tanpa nada. Berkas hilang hanya dicatat di konsol. PC dev ini hanya punya
    suara TTS Inggris (Hazel/Zira), tidak ada suara Indonesia. Berkas dibuat SEKALI (9 Nov 2026) dengan `edge-tts`
    (layanan suara online Microsoft Edge, tidak resmi; suara id-ID-GadisNeural = berhasil.wav/bantu.wav, id-ID-ArdiNeural =
    *_laki.wav; kalimat tetap tanpa data pasien) lalu diubah ke WAV PCM 16-bit 44,1 kHz mono dengan ffmpeg dari
    `imageio-ffmpeg` di venv sementara yang sudah dihapus. Anjungan TIDAK memakai internet saat berjalan. Berkas ada di
    `suara\anjungan\` (root dev dan folder modul; folder `suara\` di root sudah berisi mp3 antrian Khanza, jadi sengaja
    dipisah); BUKAN bagian jar, jadi salin folder `suara\anjungan\` ke folder anjungan produksi (sejajar dengan bat). Ucapan: "Verifikasi wajah berhasil." dan "Verifikasi wajah belum berhasil. Mohon bantuan petugas."
    Setting contoh sudah menunjuk ke suara/berhasil.wav dan suara/bantu.wav.
  - Log berkas (keputusan user: tanpa tabel baru): tiap kejadian juga ditulis ke `log\verifikasi_wajah_yyyy-MM-dd.csv`
    di folder kerja anjungan (folder bat), kolom `waktu;jenis;hasil;percobaan;detik;keterangan` dipisah titik koma
    (bisa dibuka Excel). `FRISTALOG` (bawaan yes), `FRISTALOGHARI` (bawaan 90; berkas lebih tua dihapus saat start).
    Saat start, layar uji memuat 30 kejadian terakhir dari log sehingga riwayat bertahan setelah restart. Kegagalan
    menulis log tidak mengganggu check-in. Log hanya ada di PC anjungan (tidak lintas PC).
  - `PapanAngka` kini menerima keyboard fisik: angka 0-9 (termasuk numpad), Backspace/Delete = hapus, Enter = lanjut,
    Esc = kosongkan. Diuji lewat KeyEvent sintetis (12345, hapus, Enter, Esc, huruf diabaikan, batas panjang).
- **Dialog "Peserta telah terdaftar hari ini" = sudah tercatat (10 Nov 2026):** uji di client menunjukkan dialog Frista
  kedua untuk peserta yang sudah diverifikasi hari itu: "Hasil Pengenalan Wajah | Peserta telah terdaftar hari ini."
  Teks ini tidak memuat kata sukses/gagal sehingga dulu jatuh ke `TIDAK_PASTI`, diulang 3 kali, lalu notif "belum berhasil".
  Kini kata `FRISTAKATASUDAH` ("telah terdaftar,sudah terdaftar") dihitung `SUKSES` (diperiksa setelah kata gagal/stop,
  sebelum kata sukses); `Frista.sudahTercatat()` membedakannya: layar pasien "Verifikasi wajah sudah tercatat", spanduk
  satpam "SUDAH tercatat hari ini", layar uji menyarankan memakai peserta lain. Hanya jar yang perlu diganti (bawaan kode).
- **Frista tidak mau muncul pada pasien kedua + muat ulang otomatis (11 Nov 2026):** setelah satu verifikasi, jendela
  Frista dikecilkan (`kecil`), dan pada pasien berikutnya jendelanya tidak tampil (terminimize). Perbaikan:
  - `frista.ps1` `Depan`: bila jendela diminimalkan dipulihkan (SW_RESTORE) lalu ukuran normalnya dibaca dari
    `GetWindowPlacement` (bukan `GetWindowRect`, yang pada jendela minimal berupa kotak kecil di luar layar sehingga
    jendela ikut mengecil), ditaruh topmost di tengah layar, `Paksa()` memakai `AttachThreadInput` supaya
    SetForegroundWindow diterima, dan satu kali ulang bila belum di depan. `depan` kini membalas `terminimize`, `didepan`,
    `ukuran`; `status` membalas `terminimize`.
  - `Frista.angkatFrista()` memanggil `depan` sampai 3 kali dan memeriksa balasannya; dipakai sebelum mengetik nomor, saat
    menunggu foto (jendela turun lagi -> diangkat kembali tanpa digeser), dan pada uji petugas.
  - Muat ulang otomatis: `Frista.verifikasi` membungkus `verifikasiSekali`; bila hasilnya TIDAK_SIAP karena Frista tidak
    dapat diisi / berhenti / tidak merespons (`responding=tidak` > 15 dtk) / jendela tidak tampil, Frista ditutup lalu
    dibuka dan login ulang (`muatUlang`), verifikasi diulang SEKALI. Masalah login/kredensial tidak memicu muat ulang.
  - Dialog sisa (`ada-dialog`) ditutup lalu pengetikan dicoba sekali lagi.
  - Tombol: layar pasien yang gagal punya "COBA LAGI" (maks 2 kali; bila TIDAK_SIAP memanggil `Frista.mintaMuatUlang()`),
    layar uji petugas punya "MUAT ULANG FRISTA" dan uji siap kini juga memunculkan jendela di depan.
  - Diuji dengan Frista tiruan (3 pasien beruntun: normal, setelah dikecilkan, setelah muat ulang paksa; PID berganti).
    Frista asli belum diuji; bila jendela tetap tidak tampil, log memuat `jendela Frista tidak dapat dimunculkan: {...}`
    berisi diagnosis (terminimize/didepan/ukuran). `frista.ps1` ikut di dalam jar.
- **Anjungan menolak check-in pasien baru yang datanya belum lengkap (7 Nov 2026):** WS `jknmobile_v2` menyimpan
  pasien baru MJKN dengan `tmp_lahir`, `nm_ibu`, `pekerjaan` = `-` (dan wilayah bisa kosong). Pasien yang batal
  menghapus `reg_periksa`-nya tetapi `pasien` tetap tersimpan, sehingga tidak pernah tampil di DlgReg.
  Pengamannya: `MobileJKN.cari()` mengisi `Booking.belumLengkap` bila ketiga kolom itu kosong/`-`/0 sekaligus;
  `DlgCheckinMJKN` lalu mengalihkan ke loket (`alihkanKeLoket`, dengan tiket loket) dan `MobileJKN.checkin()`
  menolak sebagai pengaman kedua. Pasien lama dengan sebagian kolom `-` tidak terkena. Matikan lewat
  `CHECKINWAJIBLENGKAP=no` di `setting/anjunganmandiri.xml`. Gangguan baca DB = tidak memblokir.
  Jar baru dipasang di `anjunganmobile\` dan `KhanzaHMSAnjunganMandiri\dist\` (via `jar uf`, ukuran 218.400 byte).

## 3l. Modul baru: KhanzaHMSAnjunganMandiri (anjungan layar sentuh, 7 Nov 2026)

Proyek NetBeans sendiri (`KhanzaHMSAnjunganMandiri/`), tidak memakai `src/` utama. Fitur: ambil antrian loket (urutan sama dengan
`KhanzaCetakAntrianLoket`, tabel `antriloketcetak`), daftar pasien lama (No. RM atau NIK, cara bayar non-BPJS, verifikasi data),
check-in Mobile JKN (tanpa SEP; menandai berkas Sudah Dikirim). Pengaturan: `setting/anjunganmandiri.xml`.
- **Library: hanya 18 jar (14 MB)** di `nbproject/project.properties` (`javac.classpath`): KhanzaSecurity16bit, mysql-connector-j-8.4.0,
  commons-codec-1.10, jasperreports-6.8.0 + 4 ekstensinya, commons-collections4/logging-1.2/digester/beanutils-1.11.0,
  jfreechart/jcommon/joda-time, dan spring-beans/core/jcl-5.3.39 (JasperReports 6.8 butuh Spring untuk memuat ekstensi).
  Sebelumnya 176 jar (206 MB) hasil salinan dari proyek antrian loket. Hasil `dist/lib` kini sekitar 15 MB.
- Salinan `fungsi/akses|sekuel|validasi`, `widget/`, `component/`, `picture/`, `48x48/` dibuang; sisa `fungsi/koneksiDB` dan
  `fungsi/KompatDriver`. Asli ada di `KhanzaCetakAntrianLoket/src`. Cadangan classpath lama: `nbproject/project.properties.bak_20261107`.
- Jar harus dijalankan dari folder yang `lib/`-nya berisi 18 jar itu (bukan dari rilis lama yang masih connector 5.1.47).
  Saat start, kiosk mencetak `[Anjungan] Koneksi database siap` atau penyebab gagalnya.
- **Verifikasi wajah Frista (7 Nov 2026, default MATI: `FRISTA=no` di `setting/anjunganmandiri.xml`):** `Frista.java` + `frista.ps1`.
  Frista (aplikasi Tk, tanpa CLI/API) dikendalikan lewat satu proses PowerShell: pengawas menjaga Frista berjalan dan login
  (kredensial `FRISTAUSER`/`FRISTAPASS` terenkripsi di `setting/database.xml`, diketik lewat keyboard virtual, tidak lewat
  clipboard/argumen/log; maksimal `FRISTALOGINMAKS` percobaan lalu jeda `FRISTAJEDA` menit supaya akun tidak terkunci), lalu pada
  check-in Mobile JKN BPJS kiosk mengisi No. BPJS di Frista, menunggu pasien menekan "Ambil Foto", membaca dialog hasil (UIA) dan
  menutupnya. TIDAK memblokir check-in: gagal/waktu habis -> pasien ke loket SEP.
  **Mode (7 Nov 2026, siang):** `FRISTAMODE=tombol` (bawaan) -- check-in selesai dulu, lalu layar hasil punya tombol "Lanjut
  verifikasi wajah"; Frista baru dibuka dan login otomatis saat tombol ditekan (ukur: jendela login tampil sekitar 7,5 detik
  setelah peluncuran). `FRISTAMODE=siaga` -- pengawas menjaga Frista terbuka dan login sejak kiosk dimulai (verifikasi tercepat).
  `FRISTANOMOR=kartu|nik` memilih nomor yang diketik ke Frista; `FRISTASIAP` batas detik menunggu Frista siap.
  **Kesempatan foto (7 Nov 2026):** `FRISTACOBA` (bawaan 3) -- bila dialog hasil gagal/tidak pasti, pasien boleh menekan Ambil Foto
  lagi; tidak diulang bila waktu habis, Frista bermasalah, atau dialog berisi kata di `FRISTAKATASTOP` ("tidak ditemukan" =
  kesalahan nomor). `FRISTATUNGGU` kini per percobaan (bawaan 60). `FRISTAPROSES` mengganti nama proses (untuk uji dengan program tiruan). Teks dialog dicatat di log
  (`[Frista] dialog hasil:`) untuk mengkalibrasi `FRISTAKATASUKSES`/`FRISTAKATAGAGAL`. Perlu sesi desktop aktif (bukan Windows
  Service), layar tidak terkunci. Pengaman: tidak mengetik bila dialog terbuka atau jendela Frista tidak sedang aktif.
  Diuji hanya dengan aplikasi target buatan sendiri (mengetik Unicode/karakter khusus, membaca dan menutup dialog); login ke
  Frista asli dan hasil verifikasi wajah BELUM diuji.
- **Tata letak deploy (sama di dev dan produksi):** `anjunganmobile/` (jar kiosk + `lib/` 18 jar, hasil `KhanzaHMSAnjunganMandiri/dist`),
  `AplikasiServiceAnjunganMandiri.bat` (cadangan lama: `.bak_20261107`), `setting/anjunganmandiri.xml`, serta `report/rptAntriLoket.jasper`
  dan `report/rptBuktiRegister.jasper` (58 mm). Update produksi: ganti folder `anjunganmobile/` dan bat dari dev; JANGAN menimpa
  `setting/anjunganmandiri.xml` produksi bila sudah diisi nama printer (PRINTERREG) atau pengaturan lain.

## 4. Backup

`_backup_tema_20260928/` — isi `src/widget`, renderer, `SIMRSKhanza.java`, `frmUtama.java`
sebelum perubahan tema & warna (`fungsi_sebelum_perbaikan_warna/` = kondisi sesudah tema,
sebelum perbaikan kontras).

## 5. Catatan kompilasi di luar NetBeans

Urutan classpath harus sama dengan `nbproject/project.properties` (ada `commons-codec` dan
`jasperreports` ganda di `lib/`), dan javac butuh `-J-Xss256m` (string SQL sangat panjang).

### 3i. Admisi & Skoring TOLAC (sync upstream 2026-10-08)
Sumber: upstream `dfa0af2f`→`722b82e3` (3–7 Okt 2026). Diambil HANYA fitur fungsional baru; tampilan baru
(widget.Menu/MenuItem, ComboBox baru) sengaja tidak diambil.
- Baru: `RMAdmisiSkoringTOLAC.java/.form` (widget.MenuItem diganti javax.swing.JMenuItem), `report/rptFormulirAdmisiSkoringTOLAC.jrxml/.jasper`, ikon `48x48/pregnant_4829967.png`.
- Terintegrasi: akses.java, DlgUpdateUser, frmUtama (3 blok menu), DlgReg/DlgKasirRalan/DlgIGD/DlgKamarInap (menu popup), DlgRawatJalan/DlgRawatInap (tombol), RMRiwayatPerawatan (+.form).
- DlgKasirRalan: menu dibuat di `initKasirRalan2()` (tempat menu baru berikutnya) (dipanggil setelah initComponents) karena initComponents sudah mentok batas 64KB bytecode.
- **WAJIB jalankan `update_admisi_skoring_tolac_20261008.sql` SEBELUM deploy build baru** — akses.java membaca kolom `user.admisi_skoring_tolac`; tanpa kolom itu login error.
- DlgUser (grid hak akses lama) TIDAK diubah (struktur custom, kolom set_resep & skrining_tolac juga belum ada di sana) — beri akses lewat DlgUpdateUser.
- Backup file lama: `_backup_admisi_tolac_20261008/`.

---

## 4. SATUSEHAT RME / SSRME v2.0 (19 Okt 2026)

Mengikuti Juknis SSRME 1 Sep 2026. Alur: token -> `POST /ssrme/v2/ntl/chl` (halaman consent, petugas
mengisi Kode Akses 6 karakter dari SATUSEHAT Mobile pasien) -> `POST /ssrme/v2/ntl/shl` (RME Nasional).
Mode darurat: centang "Kondisi darurat" (mengirim `type_medical_summary: EMERGENCY`).

Halaman dibuka di **browser terpisah** (`msedge --app=<url>` dengan profil `~/.khanza-ssrme-browser`),
bukan JavaFX WebView (WebKit 2019 gagal menampilkan halaman verifikasi) dan tidak menyentuh Edge
dashboard monitor dinding.

| File | Status | Keterangan |
|---|---|---|
| `src/bridging/SatuSehatSSRME.java` | **baru (juli)** | Logika API, penerjemah error 4xx (CONSENT_REQUIRED, wrong organization, 401, 404), pembuka browser. Practitioner = DPJP kunjungan (`reg_periksa.kd_dokter`). Log tanpa token/PII. |
| `src/bridging/SatuSehatSSRMEDialog.java` | **baru (juli)** | Dialog 2 langkah + helper `pasangTombol`/`pasangMenu` |
| `src/fungsi/koneksiDB.java` | ada | + `URLSSRMESATUSEHAT()`, `BROWSERSSRME()` (bertanda `[juli]`) |
| `src/simrskhanza/DlgRawatJalan.java`, `DlgRawatInap.java` | ada | 1 baris `[juli]` setelah `initComponents()` (tombol di `panelGlass12`, y=130 / y=170; tinggi panel menyesuaikan) |
| `src/simrskhanza/DlgIGD.java` | ada | 1 baris `[juli]`: tombol logo SSRME di pojok kanan atas panel input (ikut bergeser saat jendela dilebarkan) |
| `setting/database.xml` | config | + `URLSSRMESATUSEHAT` (stg), `BROWSERSSRME` (`edge`/`chrome`/`default`). Kosong = diturunkan dari `URLAUTHSATUSEHAT`, host `-dev` otomatis jadi `-stg`. **Production: ganti ke `https://api-satusehat.kemkes.go.id`.** |

Browser: Windows (Edge/Chrome di Program Files), macOS (/Applications), Linux (PATH: microsoft-edge, google-chrome, chromium); selain itu browser bawaan (tab biasa; Firefox tidak mendukung mode --app).

Logo tombol: `src/picture/satusehat-rekam-medis.png` (tombol resmi juknis; dipakai di 3 form + dialog).

Belum: tab "Satu Sehat RME" di `RMRiwayatPerawatan`.

### 4b. SSRME: peran admisi/poli, hak akses, log (19 Okt 2026)

Persetujuan (langkah 1) boleh di admisi (`DlgReg`, menu klik kanan > Bridging) **atau** di poli/IGD (dialog tindakan);
buka RME Nasional (langkah 2) oleh dokter. Dua hak terpisah, tiap langkah aktif sesuai hak user.

| File | Keterangan |
|---|---|
| `ssrme_log_hak_akses.sql` | Tabel `ssrme_log` (audit: waktu, no_rawat, jenis, petugas, hasil, request_id; tanpa token/URL) dan `ssrme_hak_akses`. Aplikasi membuat sendiri bila user DB boleh CREATE. |
| `src/bridging/SatuSehatSSRMEData.java` | **baru** — log, hak akses (tabel sendiri, TIDAK menambah kolom `user`; tanpa baris = tidak berhak, Admin Utama selalu berhak), hapus log lama |
| `src/bridging/SatuSehatSSRMEPengaturan.java` | **baru** — layar khusus Admin Utama (tombol "Pengaturan" di dialog): centang hak per user + lihat log + hapus log lama |
| `src/bridging/SatuSehatSSRMEDialog.java` | + hak akses, log tiap permintaan, konfirmasi mode darurat, ringkasan "persetujuan diminta oleh X" |
| `src/simrskhanza/DlgReg.java` | 1 baris `[juli]`: tombol logo SSRME di panel input (rata kanan, di bawah kontrol antrian) + garis pemisah polos di sekeliling kontrol antrian |
| `src/fungsi/koneksiDB.java` | + `SSRMELOGHARI()` |

**Hapus log lama:** otomatis sekali tiap aplikasi dibuka (bawaan 90 hari, minimal 7; property `SSRMELOGHARI` di `setting/database.xml`) + tombol manual di Pengaturan.
**Setelah dipasang:** login Admin Utama > buka dialog SSRME > Pengaturan > centang hak user (mis. admisi/perawat: minta persetujuan; dokter: buka RME).
Tombol juga ada di panel pasien `RMRiwayatPerawatan` (`FormInput`, pojok kanan atas; bila panel terlalu sempit turun ke baris baru di kanan bawah; 1 baris `[juli]` setelah `initComponents()`). No. Rawat boleh kosong di sini: dokter diambil dari user yang login.

**21 Nov 2026 — tampil di dalam aplikasi (Registrasi, Rawat Jalan, Rawat Inap, IGD):** dialog 2 langkah tidak lagi membuka browser.
`SatuSehatSSRMEDialog.tampilDiAplikasi()` membuka satu jendela RME (`SatuSehatRMETertanam.bukaJendela()`, WebView + jembatan kripto, pemilik = form asal)
dan memuat halaman persetujuan (langkah 1) lalu RME (langkah 2) di jendela yang sama. `SatuSehatRMETertanam` + `muat(url)`, `lepas()` (halaman dikosongkan saat jendela ditutup).
Browser terpisah tetap jadi cadangan (tombol "Buka di browser", atau otomatis bila WebView gagal). Form pemanggil tidak berubah.

Catatan: Khanza menulis ulang `database.xml` saat pengaturan disimpan lewat aplikasi, property SSRME yang ditambah manual bisa hilang; semuanya punya nilai bawaan jadi tidak wajib diisi.

## Kredensial MWL/Orthanc tanpa nilai bawaan di kode (16 Nov 2026)

| File | Keterangan |
|---|---|
| `src/permintaan/DlgCariPermintaanRadiologi.java` | blok `[juli]`: username/password MWL hanya dari setting (`MWLAPIUSERNAME`/`MWLAPIPASSWORD`); fallback akun bawaan di kode dihapus. URL bawaan `http://localhost:5000` tetap. |
| `src/fungsi/koneksiDB.java` (tidak dilacak git) | `USERAPIORTHANC`, `PASSAPIORTHANC`, `MWLAPIUSERNAME`, `MWLAPIPASSWORD`: `catch` kini mengembalikan `""`, bukan akun bawaan. `USER/PASSAPIORTHANC` tidak dipanggil di mana pun. |

Produksi (`databasesrv2.xml`) sudah berisi ketiga kunci MWL terenkripsi, jadi perilaku tidak berubah. Belum masuk `rilis_20261116` (ikut build berikutnya). Disarankan mengganti password akun MWL/Orthanc karena nilai bawaan lama pernah tertulis di kode.

## Port upstream 17 Nov 2026 (42a87e326 -> fb751347c)

Form baru diambil apa adanya (Spirometri, USG Kepala/Mammae/Testis, Profil Ringkas Rawat Jalan, 2 surat IGD).
Penggabungan di berkas custom juli (ditandai `[juli]` / `Port20261117`):

| File | Keterangan |
|---|---|
| `src/fungsi/akses.java`, `src/setting/DlgUser.java`, `src/setting/DlgUpdateUser.java` | +7 hak akses (pola BISHOP; DlgUser indeks 1254-1260) |
| `src/simrskhanza/DlgReg/DlgKasirRalan/DlgIGD/DlgKamarInap.java` | `pasangMenuPort20261117()` dipanggil di awal `isCek()`: buat item sekali, sisip sesudah acuan |
| `src/simrskhanza/DlgRawatJalan/DlgRawatInap.java` | `pasangTombolPort20261117()` sesudah blok tinggi BISHOP di `isCek()` |
| `src/simrskhanza/frmUtama.java` | 7 tombol (blok upstream verbatim) di 3 tampilan; pembuatan di `initKhanzaPart3()` |
| `src/rekammedis/RMRiwayatPerawatan.java` | `pasangPort20261117(kit)` di konstruktor: 4 centang + tab "Profil Ringkas Ralan" (indeks 9); 4 seksi di loop kunjungan |
| `webapps/hasilpemeriksaan{spirometri,usgkepala,usgmammae,usgtestis}`, `webapps/pernyataanbersedia{dirujuk,menungguigd}` | modul baru + tambalan keamanan juli (patch_webapps/patch_storeimage) |

Saat update upstream berikutnya: item menu/tombol ini TIDAK ada di initComponents juli -> konflik upstream di
blok pembuatan menu boleh diabaikan untuk 7 item ini.

## Port upstream 20 Nov 2026 (fb751347c -> fad1e0f8a, "Medis Gigi")

Diterapkan dev 21 Nov 2026 (kompilasi penuh Java 25: 1908 file, 0 error). SQL: `update_port_upstream_20261120.sql` (2 tabel + 1 kolom user, belum dijalankan di sikgitfeb/produksi).
Isi upstream: form baru Pengkajian Awal Medis Ralan Gigi + odontogram, perbaikan kebocoran (timer jam dihentikan di dispose/addNotify ~150 form, WebView tidak dibuat ulang, executor tertutup, dokumen LoadHTML per panel, stream database.xml & httpClient ditutup), menu Ubah P.J./Perujuk/Petugas di Cari Periksa Lab, 114 jrxml tanpa `language="groovy"`.

| File | Keterangan |
|---|---|
| `src/fungsi/akses.java`, `src/setting/DlgUser.java`, `src/setting/DlgUpdateUser.java` | +1 hak akses `penilaian_awal_medis_gigi_mulut` (pola BISHOP; DlgUser indeks 1261; DlgUpdateUser sesudah Spirometri) |
| `src/simrskhanza/DlgReg.java`, `DlgKasirRalan.java` | item `MnPenilaianAwalMedisRalanGigi` dibuat di `initRegistrasi()`/`initKasirRalan()` (pola upstream, bukan initComponents); deklarasi terpisah ditandai `[juli]` |
| `src/simrskhanza/DlgRawatJalan.java` | tombol `BtnAwalMedisGigi` (pola upstream) ditambahkan ke deklarasi juli; tinggi via blok `tinggi` di isCek |
| `src/simrskhanza/DlgRawatInap.java` | field juli dipertahankan + 3 field jendela tunggal upstream (riwayat/resep/permintaan lab) |
| `src/simrskhanza/frmUtama.java` | tombol Gigi + impor upstream digabung; `btnAdmisiSkoringTOLACActionPerformed` juli dipertahankan |
| `src/rekammedis/RMRiwayatPerawatan.java` | `pasangPort20261120()` (centang runtime, form tak disentuh) + `menampilkanAsuhanMedisRawatJalanGigi` verbatim; dokumen per panel + httpClient ditutup. TIDAK diambil: refaktor `isiHtml`/`muatKunjungan` & tab RME JFX upstream (juli punya Riwayat bertahap & `SatuSehatRMETertanam`) |
| `src/simrskhanza/DlgCariPeriksaLab.java` | digabung dari leluhur sebenarnya `d4352d913` (bukan titik dasar): kustom juli kolom method, tempat/tgl lahir, SIP dokter tetap; menu baru upstream masuk |
| `src/simrskhanza/DlgCariPeriksaLab.form`, `DlgCariPeriksaLabMB.java/.form` | diganti upstream utuh (versi juli = upstream lama, tak pernah dikustom) |
| `src/fungsi/koneksiDB.java` | versi juli + `dontTrackOpenResources=true` di URL JDBC; baca database.xml tetap lewat cache juli |
| `src/bridging/ICareRiwayatPerawatan.java/.form` | DIKEMBALIKAN ke upstream utuh (WebView tertanam; versi browser juli dibuat karena WebView gagal di Java lama, normal di Java 25). Cadangan versi juli: `tools/laporan/cadangan-icare-20261121/` |
| `src/rekammedis/RMHasilPemeriksaanUSG*.java` | versi juli (Orthanc) dipertahankan |
| 60+ file bridging/kepegawaian/perpustakaan | baris baca `database.xml` tetap `koneksiDB.setting()` (upstream: try-with-resources fisx) |
| `report/*` | 28 jrxml custom juli tetap Groovy (jasper juli konsisten, `groovy-all-2.4.21.jar` masih ada); 16 jasper diambil upstream karena jrxml-nya sudah upstream |

Alat: `tools/sinkron-upstream.php` kini mengenali pola satu baris `try (FileInputStream fisx ...)` (rapikan otomatis) dan aturan pasangan .java/.form hanya menahan bila pasangannya juga diubah upstream.

## KhanzaHMSServiceSatuSehat: perbaikan Orthanc + persiapan Java 25 (17 Nov 2026)

Peta custom service vs upstream: semua perbaikan upstream (s.d. 10 Okt 2026) sudah terserap; sisanya custom juli
(cache token, `ihsPasienAtauBayi`, KompatDriver/MySQL 8.4, timer di thread latar, radiologi/USG ImagingStudy, dll).
Method `*ori` di frmUtama = salinan asli (kode mati) — merge baris-per-baris salah sasaran ke situ.

| File | Perubahan |
|---|---|
| `src/fungsi/ApiOrthanc.java` | `AmbilSeries` gagal: popup `JOptionPane` dibuang (memblok thread timer -> `isSending` macet, siklus 4 jam terlewat) dan `root=null` (dulu mengembalikan hasil pasien SEBELUMNYA karena `root` field instance) |
| `src/khanzahmsservicesatusehat/frmUtama.java` | `kirimdicomrouter`: `if(root==null) continue;` sesudah `AmbilSeries` (bagian USG sudah cek null) |
| `nbproject/project.properties` | `javac.source/target` 15->25, `platform.active` JDK_15->JDK_25 (cadangan `.bak-java25`) |
| `AplikasiServiceSatuSehat_baru.bat` (root, baru) | jalan dengan `jre25\bin\java.exe`, TANPA `-XX:PermSize/MaxPermSize` (Java 25 menolak start), + `--enable-native-access=ALL-UNNAMED` |

Uji: javac 25 0 error (hanya deprecation library: SSLSocketFactory/Scheme httpclient, Jackson, Date.getHours);
jre25: 41 kelas termuat, getRest/getRestDenganTimeout + TLS + driver MySQL 8.4 OK; 179 jar classpath ada di `lib\`.
Belum: build jar di NetBeans (platform JDK_25), salin `KhanzaHMSServiceSatuSehat.jar` ke root, uji jalan nyata di PC service.
Jar JDK 25 tidak jalan di Java 14 sistem -> bat lama hanya untuk jar lama.

### Lib service SatuSehat disamakan dengan aplikasi utama (17 Nov 2026, lanjutan)

Spring 5.3.39 -> 7.0.10, HttpClient 4.5.14 -> HttpClient 5.6.5 (httpcore5 5.4.4 + h2), commons-codec 1.10/1.12 -> 1.22.0,
commons-logging -> 1.3.5, + micrometer-observation/commons 1.16.8, jspecify 1.0.0, slf4j-api 1.7.36.
Classpath service dirampingkan **179 -> 18 jar** (hanya yang dipakai kode; jdeps: tak ada kelas hilang).
Entri `file.reference.*` lama masih ada di project.properties tapi tidak dipakai lagi.

| File | Perubahan |
|---|---|
| `src/fungsi/KlienHttp.java` (baru) | salinan persis `src/fungsi/KlienHttp.java` app utama (HttpClient 5, HostnameVerificationPolicy.CLIENT) |
| `src/fungsi/ApiSatuSehat.java`, `src/fungsi/ApiOrthanc.java` | `getRest`/`getRestDenganTimeout` -> `KlienHttp.percayaSemua(ctx[,ms])`; import & field Scheme/SSLSocketFactory (HttpClient 4) dibuang |
| `nbproject/project.properties` | javac.classpath 18 jar (cadangan sebelum ini: `.bak-lib20261117`) |

Uji jre25 (server HTTPS lokal, sertifikat CN tak cocok host): POST/GET OK + header Authorization, 400 -> HttpClientErrorException dgn body,
timeout 2 dtk -> gagal 2,03 dtk. Belum diuji ke SatuSehat/Orthanc/DB sungguhan. Saat start muncul 3 baris "SLF4J: NOP logger" (wajar).
Jika KlienHttp app utama berubah, salin ulang ke service.

### Peluncuran service SatuSehat Java 25 — memakai lib rilis SIMRS (17 Nov 2026)

`AplikasiServiceSatuSehat_baru.bat`: `jre25\bin\java.exe -cp "KhanzaHMSServiceSatuSehat.jar;rilis_20261116\lib\<18 jar>" khanzahmsservicesatusehat.KhanzaHMSServiceSatuSehat`.
Tidak ada salinan lib kedua; Class-Path manifest diabaikan. 18 jar di rilis_20261116\lib identik (md5) dgn yang dipakai build.
Bat menolak jalan (pesan jelas) bila jre25 / jar / salah satu jar lib belum ada (diuji 3 skenario di folder tiruan).
Saat RILIS_LIB diganti ke rilis SIMRS berikutnya: ubah `RILIS_LIB` di bat & pastikan 18 jar masih ada.
Kirim ke Nextcloud: `KhanzaHMSServiceSatuSehat.jar` (root, hasil build baru) + `AplikasiServiceSatuSehat_baru.bat`. Prasyarat: `rilis_20261116\` & `jre25\` sudah tersinkron.
Ikon & shortcut: `AplikasiServiceSatuSehat_baru.ico` (7 ukuran 16-256, struktur sama dgn Aplikasi_baru.ico; simbol resmi SATUSEHAT
dipotong apa adanya dari `src/picture/satusehat-rekam-medis.png` (tombol juknis SSRME) di kotak putih bingkai teal + lencana oranye "Baru";
dibuat ulang: `javac -d out tools/BuatIkonSatuSehat.java tools/BuatIkonSatuSehatLogo.java` lalu
`java -cp out BuatIkonSatuSehatLogo src/picture/satusehat-rekam-medis.png AplikasiServiceSatuSehat_baru.ico pratinjau`) + `Buat_Shortcut_ServiceSatuSehat_baru.bat`
(shortcut desktop "Service SATUSEHAT (Baru)", jalankan sekali di PC service saja).

## CarePlan SatuSehat gagal kirim — perbaikan (17 Nov 2026)

Pembanding: `E:\careplandrsalim10112026\SatuSehatKirimCarePlan (4).java` (RS lain, basis upstream lama). Diambil perbaikannya saja,
diterapkan di `src/bridging/SatuSehatKirimCarePlan.java` (BtnKirim POST + BtnUpdate PUT) dan service
`KhanzaHMSServiceSatuSehat/.../frmUtama.java` method `careplan()` (blok Ralan + Ranap); semua ditandai `[juli]`:
1. `"identifier"` objek -> ARRAY `[{system,value}]` (FHIR CarePlan.identifier 0..*). Upstream fb751347c masih objek -> konflik saat sinkron: pertahankan versi kita.
2. `jsonEscape()` utk description (RTL), subject/encounter/author display.
3. Baris dgn IHS pasien / ID Practitioner kosong dilewati (app: satu popup daftar di akhir; service: dicatat di log).
4. Log galat menyertakan body SatuSehat (`HttpStatusCodeException.getResponseBodyAsString()`).
Tidak diambil dari versi pembanding: filter nota_jalan/nota_inap, combo StatusKirim, JPopupMenu lama.
Uji: kompilasi JDK 25 0 error (service penuh + kelas app); jsonEscape kedua kelas: JSON valid, identifier array, RTL berisi " \ tab CR/LF
kembali utuh; teks sama tanpa escape -> JsonParseException. Belum diuji kirim nyata ke SatuSehat.
Rilis: aplikasi utama perlu build ulang khanza.jar (rilis_20261116 belum memuat ini); service ikut jar service berikutnya.

Pembaruan launcher (17 Nov 2026, sore): `AplikasiServiceSatuSehat_baru.bat` kini mencoba `DAFTAR_RILIS=rilis_20261116 rilis_20261112`
dan memakai folder pertama yang ke-18 jarnya lengkap (18 jar identik md5 di kedua rilis), karena rilis_20261116 belum diluncurkan.
Diuji 3 skenario: 16 kurang -> pakai 12; keduanya lengkap -> pakai 16; keduanya kurang -> berhenti + daftar jar yang belum ada.
Rilis SIMRS baru: tambahkan di depan DAFTAR_RILIS.

## KhanzaHMSServiceAplicare: pindah ke Java 25 (17 Nov 2026)

Pola sama dengan service SatuSehat. Cadangan: `nbproject/*.bak-java25` (project.properties, project.xml, build-impl.xml,
genfiles.properties) + `nbproject/BPJSApiAplicare.java.bak-java25`.

| File | Perubahan |
|---|---|
| `nbproject/project.properties` | javac.source/target 1.8 -> 25, platform.active default -> JDK_25; javac.classpath 173 jar -> 18 jar yang sama dengan service SatuSehat (Spring 7.0.10, HttpClient 5, Jackson 2.18.12, codec 1.22, Connector/J 8.4) |
| `nbproject/project.xml` | + `<explicit-platform explicit-source-supported="true"/>` |
| `nbproject/build-impl.xml` | diambil dari service SatuSehat (punya blok platform JDK_25), nama -> KhanzaHMSServiceAplicare-impl, tetap import build-native.xml; dulu bernama `SIMRSKhanza-impl` sehingga target `run` di build.xml tak cocok. CRC script di genfiles.properties diperbarui (CRC32 isi ber-LF) agar NetBeans tidak menganggapnya diubah tangan |
| `src/fungsi/KlienHttp.java` (baru) | salinan persis dari service SatuSehat / app utama |
| `src/fungsi/BPJSApiAplicare.java` | `getRest()` -> `KlienHttp.percayaSemua(sslContext, 60000)`; Scheme/SSLSocketFactory (HttpClient 4) dibuang. Baru: batas waktu 60 dtk (dulu tanpa batas; Timer Swing jalan di EDT, sambungan macet membekukan jendela) |
| `AplikasiServiceAplicare_baru.bat` (root, baru) | salinan launcher SatuSehat: jre25, `-cp` jar root + 18 jar dari rilis_20261116/rilis_20261112, -Xmx256m, tanpa PermSize |
| `RestartAplikasiAplicare_baru.bat` (root, baru) | **bat harian/otomatis**: hentikan java/javaw yang memuat KhanzaHMSServiceAplicare.jar (wmic, versi lama maupun jre25), jeda 2 dtk, lalu `AplikasiServiceAplicare_baru.bat latar` |
| `AplikasiServiceAplicare_baru.bat` argumen `latar` | jalan dgn `jre25\bin\javaw.exe` lewat `start` (tanpa jendela cmd); bila gagal pesan tampil 20 dtk (`timeout`) lalu tutup sendiri, bukan `pause` |
| `AplikasiServiceAplicare_baru.ico` + `tools/BuatIkonAplicare.java` (baru) | simbol BPJS Kesehatan (dipotong dari `src/picture/bpjs-amiz.png`) di kotak putih bingkai hijau + lencana oranye tempat tidur; 7 ukuran 16-256. Buat ulang: `javac -d out tools/BuatIkonSatuSehat.java tools/BuatIkonAplicare.java` lalu `java -cp out BuatIkonAplicare src/picture/bpjs-amiz.png AplikasiServiceAplicare_baru.ico pratinjau` |
| `Buat_Shortcut_ServiceAplicare_baru.bat` (baru) | shortcut desktop "Service Aplicare BPJS (Baru)" -> RestartAplikasiAplicare_baru.bat, ikon di atas, jendela diperkecil; jalankan sekali di PC service |

Uji: javac JDK 25 0 error (hanya peringatan deprecation Date.getHours & ALLOW_UNQUOTED_CONTROL_CHARS, sama dgn service SatuSehat);
jre25: `new BPJSApiAplicare().getRest()` membangun RestTemplate HttpClient 5 & gagal sambung dgn benar ke port tertutup.
Uji bat (folder tiruan, jar palsu): restart 1 menjalankan javaw jre25 + 18 jar rilis_20261116; restart 2 menghentikan PID lama & menjalankan PID baru; cmd langsung tertutup.
Belum: build NetBeans + salin jar ke root, uji kirim nyata ke Aplicare BPJS. Jar root lama (Spring 5) TIDAK jalan dengan bat _baru.

## Service SatuSehat: NutritionOrder otomatis (17 Nov 2026)

Port dari `src/bridging/SatuSehatKirimNutritionOrder.java` (app utama) ke `KhanzaHMSServiceSatuSehat/.../frmUtama.java`:
- `nutritionorder()` (baru): satu NutritionOrder per pasien per TANGGAL DIET (`detail_beri_diet`), filter Tanggal1..Tanggal2 = tanggal diet
  (bukan tgl_registrasi), hanya yang belum ada di `satu_sehat_nutritionorder` (kunci `yyyy-MM-dd 07:00:00` sama dgn app -> tidak dobel).
  orderer = DPJP ranap (`min(kd_dokter)` dpjp_ranap; opsional, sama dgn app). Pasien via `ihsPasienAtauBayi`.
  Dilewati + dicatat di log: pasien tanpa IHS; oralDiet kosong (FHIR wajib isi diet). Tanpa NIK/Encounter: ditunggu siklus berikutnya.
- `nutritionOralDiet()` (baru): = getOralDietBlock() app (type/texture dari satu_sehat_mapping_diet, schedule HH:mm:ss dari jam_diet_pasien,
  instruction dari ADIME terakhir sebelum/pada tanggal diet).
- Dipanggil setelah `dietgizi()` di timer 4 jam dan di tombol Kirim Manual ("8b").
Uji: kompilasi JDK 25 0 error; query utama valid di DB dev (0 baris karena DB dev tanpa satu_sehat_encounter);
nutritionOralDiet pada 11 pasangan diet nyata DB dev -> 11 JSON valid, schedule benar (type/instruction kosong: DB dev tanpa mapping & ADIME).
Belum diuji kirim nyata ke SatuSehat. Bila menu app & service sama-sama dipakai: aman, keduanya memeriksa satu_sehat_nutritionorder.

## KhanzaHMSServiceMobileJKN: pindah ke Java 25 + batas tunggu 45 menit + optimasi (18 Nov 2026)

Pola sama dengan service Aplicare/SatuSehat. Cadangan: `nbproject/*.bak-java25` (project.properties, project.xml, build-impl.xml,
genfiles.properties, frmUtama.java, ApiMobileJKN.java) + `nbproject/ApiBPJSAplicare.java.bak-java25` (kelas tak dipakai, HttpClient 4).

| File | Perubahan |
|---|---|
| `nbproject/project.properties` | javac.source/target 1.8 -> 25, platform JDK_25; javac.classpath ~170 jar -> 18 jar yang sama dengan service Aplicare/SatuSehat; sisa baris lanjutan classpath lama yatim dibuang |
| `nbproject/project.xml`, `build-impl.xml`, `genfiles.properties` | sama dengan Aplicare (explicit-platform, build-impl JDK_25 nama KhanzaHMSServiceMobileJKN-impl, CRC script e8b701d4) |
| `src/fungsi/KlienHttp.java` (baru) | salinan persis dari service Aplicare |
| `src/fungsi/ApiMobileJKN.java` | `getRest()` -> satu RestTemplate bersama (HttpClient 5 via KlienHttp, timeout 30 dtk). Dulu tiap request membuat SSLContext + connection pool baru yang tidak pernah ditutup dan tanpa batas waktu (satu request macet = `sedangSinkronisasi` tertahan, sinkron berhenti) |
| `frmUtama.java` `MAKS_TUNGGU_MENIT` | 60 -> **45**. Koreksi taskid 3 (mode 2/3) kini `hitungTungguMenit()`: (MAKS-15)+15*MAKS/gap, maks MAKS -> gap>45 mnt dikirim 30..45 mnt (rumus identik versi lama bila MAKS=60). Mode 3: taskid 1&2 di-clamp maks 45 mnt sebelum taskid 4 |
| `frmUtama.java` timer | ganti tanggal tak lagi bergantung timer tepat mengenai 01:01:01 (tanggal kerja = sekarang-61 mnt); siklus sekali per slot 10 menit mulai detik>=1 (dulu harus tepat detik "01"); `hari` dihitung dari Calendar baru (dulu Calendar dibuat sekali saat start -> jadwal non-JKN dicari dengan hari saat service dinyalakan) |
| `frmUtama.java` optimasi | pasien dgn taskid 7/99 terkirim dilewati (`alurSelesai`); `/antrean/farmasi/add` berhenti setelah taskid 6 terkirim (dulu tiap siklus); `/antrean/add` NON JKN tidak dikirim ulang bila sudah ada taskid / sudah 200/208 hari ini (`sudahAddNonJKN`, dulu tiap 10 mnt sepanjang hari); snapshot taskid lewat `ambilTaskIdTerkirim()` (try-with-resources); log JTextArea dibatasi 400 rb karakter |
| `frmUtama.java` | `StringUtils.right` -> `kanan()` (commons-lang3 tidak ada di 18 jar) |
| `AplikasiServiceMobileJKN_baru.bat`, `RestartAplikasiJKN_baru.bat` (root, baru) | salinan pola Aplicare: jre25, 18 jar rilis_20261116/rilis_20261112, -Xmx512m, tanpa PermSize; restart via wmic (pola `%KhanzaHMSServiceMobileJKN.jar%` tidak mengenai ...ERM.jar/...FKTP.jar) |
| Launcher/restart MobileJKN, revisi 18-19 Nov | `latar` = jendela console baru "Service Mobile JKN BPJS" (pause bila galat), jar lama ditolak (cek `fungsi/KlienHttp.class`); restart tutup console lama dulu, cadangan PowerShell bila wmic tak ada, `ping` ganti `timeout` (Task Scheduler tanpa console); `-Djava.awt.headless=false` karena Java 17+ Windows otomatis headless bila proses tanpa akses desktop → HeadlessException di frmUtama |
| `AplikasiServiceMobileJKN_baru.ico` + `tools/BuatIkonMobileJKN.java` (baru) | simbol BPJS Kesehatan + lencana oranye bergambar ponsel berisi daftar antrean (Aplicare: tempat tidur); 7 ukuran 16-256. Buat ulang: `javac -d out tools/BuatIkonSatuSehat.java tools/BuatIkonMobileJKN.java` lalu `java -cp out BuatIkonMobileJKN src/picture/bpjs-amiz.png AplikasiServiceMobileJKN_baru.ico pratinjau` |
| `Buat_Shortcut_ServiceMobileJKN_baru.bat` (baru) | shortcut desktop "Service Mobile JKN BPJS (Baru)" -> RestartAplikasiJKN_baru.bat, ikon di atas, jendela diperkecil; jalankan sekali di PC service |

Uji: javac JDK 25 0 error; jre25 + 18 jar rilis_20261116: POST ke server HTTP lokal OK 3x dengan RestTemplate yang sama, server diam -> putus 30 dtk (ResourceAccessException).
Belum: build NetBeans + salin jar ke root, uji nyata ke BPJS. Jar root lama (Spring 5) TIDAK jalan dengan bat _baru.

Perbaikan launcher Aplicare (18 Nov 2026): keluhan "shortcut diklik, console & jar tidak muncul". Penyebab: jar root masih jar lama
2024 (Spring 5; build baru baru ada di `KhanzaHMSServiceAplicare\dist`), dan mode latar memakai javaw + shortcut minimize sehingga
galat tak terlihat. Kini: mode `latar` membuka bat yang sama dalam mode `konsol` di jendela console baru (log tampil seperti bat
lama; bila service mati karena galat, console menahan `pause`); jar lama dikenali lewat `findstr fungsi/KlienHttp.class` dan
ditolak dengan pesan; Restart juga menutup cmd `...AplikasiServiceAplicare_baru.bat konsol` lama; shortcut WindowStyle normal.
Diuji di folder tiruan berspasi: jar lama -> pesan; restart 2x -> console+java lama hilang, baru jalan; service galat -> console tetap.
(Catatan: `cmd /c ""java" ... || (echo. & ...)"` di dalam `start` gagal diurai -- ". was unexpected" -- jangan dipakai.)

## Penandaan Area Operasi: gagal menggambar & simpan di Java 25 (18 Nov 2026)

Keluhan: di SIMRS lama (Java 14) normal, di rilis Java 25 coretan tidak muncul/hilang dan gambar tidak tersimpan.
Penyebab: (1) coretan digambar langsung ke layar lewat `getGraphics()` dialog memakai koordinat layar
(`getXOnScreen`) -- tidak tersimpan di mana pun, langsung terhapus tiap repaint FlatLaf/HiDPI;
(2) simpan memotret layar dengan `Robot` ke `tmpImageFreehand/` -- folder itu TIDAK ADA di `rilis_20261112`/`rilis_20261116`
sehingga `ImageIO.write` gagal, unggah membaca file kosong, dan galat ditelan diam-diam (dialog tetap tertutup, DB tetap ditulis).

| File | Perubahan kita |
|---|---|
| `src/freehand/KanvasMarking.java` | **baru (juli)**. JComponent dipasang menutupi `PanelWall` (layout null): gambar dasar + coretan di `BufferedImage` (koordinat panel, antialias, ujung bulat). `bersihkan()`, `setWarna()`, `kePNG()`, `unggah()` = PNG dari memori ke `imagefreehand/upload.php` (tanpa Robot/folder tmp), cek HTTP 200, gagal -> pesan. |
| `src/freehand/DlgMarkingImageAreaOperasi.java` | pakai `KanvasMarking`; Simpan: gagal unggah -> `return` (DB tidak ditulis); Hapus Marking -> `bersihkan()`; gambar dimuat ke kanvas; handler mouse lama `PanelWall` dimatikan (`if(true) return;`). `.form` tidak diubah. Satu-satunya form marking yang DIPAKAI (RMPenandaanAreaOperasi). |
| `src/freehand/DlgMarkingImageAssMedisIGD/Mata/Tht.java` | pola sama (Mata/THT: warna dari `PilihWarna`). Catatan: ketiganya TIDAK dipanggil dari form mana pun; Mata/THT merujuk `/picture/matadua.png` & `/picture/medis awal THT-putih.png` yang tidak ada -> konstruktor NPE (bawaan, tidak diubah). |

`DlgTTDCatatanProgramTindakanRehabilitasi` juga tidak dipanggil di mana pun -> dibiarkan.

Gambar pintar (23 Nov 2026): keluhan user "garis tidak lagi otomatis menyesuaikan" -- `smoothLine()` versi lama (Catmull-Rom saat mouse dilepas) terbuang di versi 18 Nov. Dikembalikan dan diperluas di `KanvasMarking` (aktif lewat `setHaluskan(true)`, hanya AreaOperasi):
- saat mouse dilepas kanvas dikembalikan ke keadaan sebelum goresan, lalu goresan dikenali (`kenaliBentuk`): hampir lurus -> garis lurus; melingkar & ujung bertemu -> elips rapi (kotak batas); selain itu dipecah di sudut tajam >70 derajat (`pisahDiSudut`, panah/centang/X tetap tajam), tiap bagian lurus -> garis, lengkung -> getaran diredam (sampel ulang 6 px + rata-rata bergeser, `redamGetaran`) lalu Catmull-Rom (rumus lama).
- Batal: tombol "Batal" (ikon undo.png, dibuat di konstruktor, bukan .form) + Ctrl+Z; riwayat maks 15 salinan kanvas; "Hapus Marking" -> `hapusCoretan()` (bisa dibatalkan); muat gambar baru mengosongkan riwayat.
IGD/Mata/THT tetap tanpa mode pintar (versi lama mereka juga tanpa). Uji tanpa layar: lurus/elips/lengkung/V/centang/panah benar, Batal kembali ke awal.
DIPASANG 23 Nov 2026 (jar uf): `rilis_20261112` Nextcloud & dev -> 82502081 byte, `rilis_20261116` dev -> 82502819 byte, `ukuran_jar.txt` diperbarui; cadangan `E:/development khanza/khanza_rilis_2026111{2,6}_sebelum_pintar.jar`. Kelas termuat -Xverify:all dengan jre25 di ketiga folder.

Muat gambar marking di form utama (23 Nov 2026): keluhan (sudah ada sejak awal) -- pilih data + Spasi mengisi tab input tetapi gambar marking baru muncul setelah tombol Marking Lokalis; pindah pasien masih menampilkan gambar pasien sebelumnya.
| File | Perubahan kita |
|---|---|
| `src/rekammedis/RMPenandaanAreaOperasi.java` | metode baru `tampilMarking()`: langsung ganti ke gambar dasar (`cmbModeActionPerformed`), lalu di thread latar ambil `url_image` milik TNoRw + unduh PNG (`?t=` anti-cache); hasil hanya dipasang bila masih pasien yang sama (penanda urutan `AtomicInteger`). Dipanggil di akhir `getData()`, di `setNoRm()` sesudah `isRawat()`, dan di `windowClosed` dialog Marking (menggantikan kode lama). `imageAssesment()`: img null tidak lagi NPE. |
DIPASANG 23 Nov 2026 (jar uf, 76 kelas rekammedis/RMPenandaanAreaOperasi* + freehand): `rilis_20261112` Nextcloud & dev -> 82498077 byte, `rilis_20261116` dev -> 82498815 byte, `ukuran_jar.txt` diperbarui; cadangan `E:/development khanza/khanza_rilis_2026111{2,6}_sebelum_muat.jar`. Kelas termuat -Xverify:all dengan jre25. Belum diuji dengan DB.

Uji: javac JDK 25 0 error (juga terhadap `rilis_20261112/khanza.jar`+lib); uji kanvas tanpa layar: coretan simulasi -> PNG 878x556 OK.
Belum: uji di aplikasi (gambar, simpan, buka ulang), build jar rilis.
Tambalan produksi DIPASANG 18 Nov 2026: `rilis_20261112/khanza.jar` = jar lama + kelas `freehand/KanvasMarking*` & `DlgMarkingImageAreaOperasi*` (jar uf; 81559776 -> 82497366 byte), `ukuran_jar.txt` diperbarui. Cadangan jar lama: `E:\development khanza\khanza_rilis_20261112_sebelum_marking.jar`. Diverifikasi: kelas termuat dengan -Xverify:all terhadap lib rilis. `rilis_20261116/khanza.jar` juga ditambal dengan cara sama (81560514 -> 82498104 byte, kelas dikompilasi terhadap jar+lib rilis 16), `ukuran_jar.txt` diperbarui, cadangan `E:\development khanza\khanza_rilis_20261116_sebelum_marking.jar`. Build rilis berikutnya dari src sudah otomatis membawa perbaikan ini.

## jre25 diblokir Windows (Smart App Control): DLL tanpa tanda tangan (18 Nov 2026)

Keluhan PC "Loket 1 Pendaftaran": `jre25\bin\freetype.dll: An Application Control policy has blocked this file` -> SIMRS gagal start
(tema FlatLaf gagal, cadangan tampilan sistem juga butuh DLL yang sama).
Penyebab: `jre25` dibuat dengan `jlink`; DLL/EXE di dalam jmod BellSoft TIDAK bertanda tangan (yang ditandatangani hanya JDK lengkap).
67 dari 115 DLL/EXE `jre25` tanpa tanda tangan -> Windows 11 dengan Smart App Control aktif memblokir. PC dengan SAC mati tetap normal.

Perbaikan: 67 file diganti dengan pasangan bertanda tangan BellSoft dari `E:\development khanza\jdk25_unduh\jdk-25.0.5.0.3-full`
(FileVersion sama persis), di `F:\nextcloud\khanza\...\KhanzaHMSWindows\jre25` dan `jre25` repo. Jumlah file (363) dan `lib\modules`
tidak berubah -> `ukuran_jre.txt` tetap cocok; khanza.jar/bat tidak perlu diganti. Cadangan file lama:
`E:\development khanza\cadangan_jre25_tanpa_ttd_20261118\{nextcloud,dev}`.
Uji: 0 dari 115 tidak sah; font (Tahoma, 281 keluarga) dan `TemaKhanza.pasang()` -> FlatLaf Light dengan jre25 + rilis_20261112 Nextcloud.

**Setiap membuat ulang jre25/jre lain lewat jlink: timpa lagi DLL/EXE dengan versi bertanda tangan dari JDK lengkap.**
Cek di PC unit: `tools\cek_blokir_jre25.ps1` (hanya membaca).

## Service SatuSehat: Specimen radiologi & Observation lab tidak pernah terkirim (18 Nov 2026)

Gejala: dashboard SatuSehat DiagnosticReport "-"; user uji manual dari SIMRS: ServiceRequest radiologi terkirim semua,
Specimen radiologi tidak satu pun (kirim manual 1 data langsung OK). Akar (dipindai: kolom yang dibaca rs.getString tapi tak di-SELECT):
1. `specimenradiologi()` 4 query (radiologi Ralan/Ranap, USG, USG gynecologi): `no_rawat` tidak di-SELECT tapi dibaca
   `ihsPasienAtauBayi(..., rs.getString("no_rawat"))` -> SQLException tiap baris, tertangkap & dilewati. (Bug kita sendiri, sejak IHS bayi.)
   Fix: tambah `reg_periksa.no_rawat` / `rp.no_rawat` / `rp2.no_rawat` di SELECT.
2. `observationlabpk()` & `observationlabmb()`: `rs.getString("nm_perawatan")` di display JSON, kolom tak di-SELECT (BUG UPSTREAM juga)
   -> Observation lab tak pernah terkirim -> DiagnosticReport lab juga tidak. Fix: pakai `Pemeriksaan` (= kolom 7 app manual).
Rantai radiologi: Specimen -> Observation -> DiagnosticReport; rantai lab: Observation -> DiagnosticReport -> keduanya kini bisa jalan.
Uji: pemindai kolom bersih (kecuali method *ori, kode mati); kompil JDK 25 0 error; 8 query jalan di DB dev tanpa galat.
Sisa dugaan DR (lihat tools/cek_diagnosticreport.sql): DR lab wajib saran_kesan_lab (INNER JOIN); conclusion belum di-escape.
Saat sinkron upstream: pertahankan fix nm_perawatan->Pemeriksaan (upstream masih salah).

### DiagnosticReport: saran/kesan lab opsional + escape + log alasan (18 Nov 2026, lanjutan)
- `diagnosticreportlabpk/mb` (4 query): `inner join saran_kesan_lab` -> `left join`, kolom `ifnull(saran_kesan_lab.kesan,'') as kesan`.
  `conclusion` hanya dikirim bila kesan diisi (FHIR 0..1); hasil lab tetap terkirim lewat `result` -> Observation. Tanpa teks pengganti.
- `conclusion` di-escape (`jsonEscape`) di 4 query lab + 4 query radiologi aktif (`diagnosticreportradiologi`; radiologi tetap wajib hasil_radiologi).
- Log galat 8 blok DR menyertakan body SatuSehat (alasan penolakan).
Uji: kompil 0 error; pemindai kolom bersih; 8 query DR jalan di DB dev; JSON: kesan kosong -> tanpa conclusion, kesan berisi
kutip/backslash/CRLF/tab -> valid & utuh. Method *ori (kode mati) tidak diubah.
Catatan alat uji: komentar `//` di tengah rakitan SQL boleh untuk Java, tapi pengekstrak SQL scratchpad memotong di ");" -> buang baris komentar dulu.

## Service SatuSehat: Encounter ranap tanpa tunggu closing billing (18 Nov 2026)

Masalah: `encounter()` (timer 4 jam, sama dgn upstream & app) hanya memilih `reg_periksa.status_bayar='Sudah Bayar'`; ranap baru
'Sudah Bayar' setelah kasir closing billing -> kasir tak closing = Encounter ranap tak terkirim = semua resource ranap sesudahnya
(Condition, Observation, Procedure, CarePlan, diet, obat, ...) ikut macet. `encounter2()` hanya pasien yg punya permintaan radiologi.
Perubahan:
- `fungsi/koneksiDB.RANAPKIRIMSAATPULANG()` (baru): baca `setting/database.xml` kunci `RANAPKIRIMSAATPULANG`
  (`aktif` / `nonaktif`; kunci tidak ada = aktif). Dibaca ulang tiap encounter() jalan (tanpa restart).
- `encounter()`: bila aktif, selain jalur asli juga memilih ranap yang SUDAH PULANG: ada kamar_inap dgn stts_pulang bukan '-'/'Pindah Kamar'
  dan tgl_keluar dalam rentang Tanggal1..2, serta tidak ada kamar aktif ('-'). Nonaktif = query asli persis.
- Label status di panel "Mode Pengiriman" (AKTIF/NONAKTIF + nama kunci).
Contoh mematikan (kembali ke asli), di setting/database.xml PC service:
    <entry key="RANAPKIRIMSAATPULANG">nonaktif</entry>
Uji: kompil 0 error; query kedua mode jalan di DB dev (4 vs 2 parameter); DB dev Nov24-Mar25: AKTIF 1 ranap belum closing terpilih, NONAKTIF 0.
Catatan: resource ranap lain (Condition dst.) tetap memfilter tgl_registrasi -> rawat lama perlu mode "1 Minggu"/"1 Bulan" agar ikut.

### Lanjutan: semua resource ranap ikut terkirim saat pasien pulang (18 Nov 2026)
- Helper baru `filterTanggalRawat()` di frmUtama service: pengganti `reg_periksa.tgl_registrasi between ? and ?` di 67 tempat
  (24 method: alergi, careplan, clinicalimpression, condition, diagnosticreport lab/rad, dietgizi, encounter2, medication*,
  observationTTV, observation lab/rad, prosedur, servicerequest lab/rad, specimen lab/rad, vaksin). TIDAK diubah: encounter()
  (logika sendiri), method *ori (kode mati), query USG/resep yang memakai tanggal lain (tgl_permintaan, tgl_peresepan, tanggal diet).
- Bila `RANAPKIRIMSAATPULANG` aktif: `(tgl_registrasi between ? and ? or reg_periksa.no_rawat in (<ranap pulang dalam rentang>))`;
  daftar no_rawat dihitung di Java dari kamar_inap (tgl_keluar dalam rentang, stts_pulang bukan '-'/'Pindah Kamar', tak ada kamar '-'),
  hanya karakter aman. Jumlah parameter ? tetap 2 (setString tidak berubah), index tgl_registrasi tetap terpakai.
  Nonaktif / tak ada yang pulang = filter asli persis.
- Akibatnya di mode "1 Hari": data selama dirawat (Condition, TTV, obat, lab, dll.) terkirim pada hari pasien pulang.
Uji: kompil 0 error; pemindai kolom bersih; 72 query dari 24 method (66 berfilter baru) + query SR radiologi (variabel) jalan di DB dev
tanpa galat; query daftar pulang OK. Penggantian dgn skrip (scratchpad ganti_filter.pl); kalau sinkron upstream menimpa query, ulangi:
ganti literal "reg_periksa.tgl_registrasi between ? and ?" -> "+filterTanggalRawat()+" kecuali encounter()/ *ori.

### Rawat jalan (poli & IGD pulang): kirim saat selesai H+n tanpa tunggu billing (18 Nov 2026)
- `koneksiDB`: `RALANKIRIMSAATSELESAI()` (aktif|nonaktif, bawaan aktif) dan `RALANTUNDAHARI()` (0-30, bawaan 3).
- frmUtama service: `daftarKunjunganTunda()` = SATU sumber aturan "kirim tanpa tunggu billing" (ranap pulang + rajal selesai),
  dipakai `filterTanggalRawat()` (67 query) dan `encounterKunjunganTunda()` (WHERE encounter(): `... between ? and ? or no_rawat in (...)`,
  parameter ? tetap 2; parameter 3-4 ranap lama dihapus). Rajal: status_lanjut='Ralan', stts Sudah/Dirujuk/Meninggal/Pulang Paksa
  (bukan Belum/Batal), tgl_registrasi antara (Tanggal1 - tunda - 7) .. (Tanggal2 - tunda) -> susulan 7 hari bila service mati.
  IGD yang dirawat = status Ranap -> ikut aturan ranap pulang.
- Label panel: "Tanpa tunggu billing: Ranap saat pulang ... | Rajal selesai H+3 ...".
- Ikut menutup celah mode "1 Hari": kunjungan sesudah ~20:01 (lewat jalur billing tidak pernah terambil) kini terkirim di H+n.
Contoh database.xml PC service (semua opsional):
    <entry key="RANAPKIRIMSAATPULANG">aktif</entry>
    <entry key="RALANKIRIMSAATSELESAI">aktif</entry>
    <entry key="RALANTUNDAHARI">3</entry>
Uji DB dev: tgl service 2024-11-21 -> 2 rajal Sudah tgl 14 terpilih; 2025-02-14 -> 2 rajal 5-6 Feb; WHERE encounter valid; kompil 0 error.

### FINAL setting "tanpa tunggu billing" = 2 kunci (18 Nov 2026, permintaan user) — MENGGANTIKAN kunci di 3 bagian di atas
Kunci RANAPKIRIMSAATPULANG / RALANKIRIMSAATSELESAI / RALANTUNDAHARI / RANAPTUNDAHARI TIDAK dipakai lagi. Sekarang:
    <entry key="SATUSEHATTANPABILLING">aktif</entry>   (aktif atau tak ada = hidup; nonaktif = perilaku asli 'Sudah Bayar')
    <entry key="SATUSEHATTUNDAHARI">3</entry>          (0-30, bawaan 3)
- koneksiDB: `SATUSEHATTANPABILLING()` (boolean), `SATUSEHATTUNDAHARI()` (int), helper `bacaSetting()`.
- frmUtama: `daftarKunjunganTunda()` -> ranap: tgl_keluar dalam (T1-n-7)..(T2-n) & sudah pulang; rajal: stts selesai &
  tgl_registrasi dalam rentang yang sama. Dipakai encounterKunjunganTunda() (encounter) + filterTanggalRawat() (67 query).
  Label panel: "Tanpa tunggu billing: AKTIF (ranap H+3 sesudah pulang, rajal H+3 sesudah kunjungan)".
Uji DB dev: 14 Feb 2025 -> ranap pulang 12 Feb BELUM terpilih (H+2), rajal 5-6 Feb terpilih; 15 Feb -> 2 ranap pulang 12 Feb
(terdaftar Des/Jan) + 3 rajal terpilih; nonaktif -> 0. Kompil 0 error, pemindai bersih, 67 filter utuh.
Prasyarat DB produksi: `tools/cek_prasyarat_service_satusehat.sql` (SELECT saja).

## Kirim Medication: filter status kirim + perbaikan mapping obat KFA (21 Nov 2026)
| File | Perubahan |
|---|---|
| `src/bridging/SatuSehatKirimMedication.java` + `.form` | `// [juli]` combo **Status** (Semua / Belum Dikirim / Sudah Dikirim) di panel cari, sebelum Key Word; `TCari` 530->350. `tampil()` menambah syarat `id_medication` kosong/terisi, digabung dengan keyword. Diedit manual (.java + .form), tidak di-regenerate. |
| `mapping_obat_kfa_20261121.sql` (root, baru) | 50 INSERT IGNORE obat aktif yang belum dimapping (6 bertanda CEK farmasi) |
| `perbaikan_mapping_obat_kfa_20261121.sql` (root, baru) | 85 UPDATE + 42 DELETE mapping salah (alkes->obat, kekuatan/bentuk beda); cadangan `satu_sehat_mapping_obat_bak20261121` |
| `tools/laporan/audit_mapping_obat_kfa_20261121.txt` (baru) | hasil audit mapping produksi |
Sesudah SQL dijalankan: obat yang sudah punya id Medication di-"Update" lewat form ini (filter Sudah Dikirim).
Tambahan 21 Nov: `SatuSehatKirimMedication` `// [juli]` `catatGagal`/`pesanGagal`/`tampilkanGagal` -> alasan gagal Kirim/Update (isi OperationOutcome SATUSEHAT) tampil di dialog, sebelumnya hanya ke konsol. SQL perbaikan + bagian C: 42 kode KFA nonaktif/form null (penyebab gagal kirim, mis. Kidyvit, Insulin Aspart 93026816) diganti kode aktif.
Tambahan 21 Nov (2): Kirim Medication -> bila SATUSEHAT menjawab `duplicate` (RuleNumber 20002, Medication sudah ada tapi id lokal hilang),
`cariIdMedicationLama()` memulihkan id: GET `Medication?identifier=<sys medication RS>|kode_brng`, cadangan dari medicationReference
MedicationRequest/Statement/Dispense yang pernah terkirim; id disimpan ke `satu_sehat_medication`, lalu user diminta tekan Update.
Tambahan 21 Nov (3): GET `Medication?identifier=system|value` ditolak SATUSEHAT ("Invalid identifier value") -> dicoba juga `identifier=<kode_brng>`.
Bila id tetap tak ketemu: konfirmasi user -> `kirimIdentifierBaru()` POST ulang dengan identifier `kode_brng-1..3` (Medication lama dibiarkan).

## Profil Ringkas Rawat Jalan: isi otomatis (24 Nov 2026)

| File | Keterangan |
|---|---|
| `src/rekammedis/ProfilRingkasOtomatis.java` | **baru (juli)** — hanya SELECT: alergi (SOAP terakhir pasien, cadangan form pengkajian medis mana pun), diagnosis utama+sekunder (diagnosa_pasien Ralan; cadangan diagnosis/diagnosis2 form pengkajian medis mana pun, lalu SOAP A), riwayat (RPS/RPD/RPK/RPO dari form pengkajian medis umum/spesialis/IGD/gigi pertama yang terisi, cadangan pengkajian keperawatan ralan, lalu 5 diagnosa kunjungan sebelumnya; kolom/tabel yang tak ada dilewati via information_schema), anamnesis (SOAP S; cadangan keluhan utama form pengkajian medis mana pun), pemeriksaan fisik (TTV terakhir + SOAP O), penunjang (lab, radiologi + hasil), terapi (obat diberikan + aturan pakai; cadangan resep dokter + racikan), tindakan (ICD-9 + tindakan dr/pr), tindak lanjut (Rawat Inap > Dirujuk > Kontrol Ulang (SKDP/surat kontrol) > Selesai), keterangan (RTL, tujuan rujuk, tgl kontrol). Panjang dipotong sesuai kolom tabel. |
| `src/rekammedis/RMProfilRingkasRawatJalan.java` (form upstream) | blok `[juli]`: `pasangAmbilOtomatis()` setelah `initComponents()` (tombol "Ambil Data Kunjungan" di FormInput x=800,y=40), `setNoRm()` mengisi otomatis bila kunjungan belum punya profil, `isiOtomatis()` (tombol: konfirmasi bila isian sudah ada). `.form` tidak diubah. |

Sinkron upstream: bila upstream mengubah form ini, pertahankan 3 blok `[juli]` di atas.

## Jadwal Pemberian Obat: lembar isian cepat (24 Nov 2026)

Keluhan perawat: form lama (`DlgPemberianObatPasien`, custom juli) terlalu banyak isian per obat per shift
(6 isian + 10 slot x 3 dropdown jam/menit/detik), klik resep hanya mengisi nama obat.

| File | Keterangan |
|---|---|
| `src/rekammedis/LembarJadwalObat.java` | **baru (juli)**, kode saja (tanpa .form). Model kartu obat: baris = obat, kolom = jam shift (Pagi 07-13, Sore 14-20 / Jumat 11-20, Malam 21-06, sama dengan SetJam form lama). Klik sel = beri/hapus jam (:00), klik kanan = menit + keterangan, kolom Dobel Cek (petugas 1/2, Saya Sendiri, high alert), baris Pelaksana per jam (`pelaksana_pemberian_obat`). Ambil Resep (semua obat sekaligus: nama, kode, aturan pakai -> dosis, jml, tebak jenis/rute dari nama+satuan, opsi 7 hari), + Obat/BHP (databarang atau teks bebas), Salin dari Tanggal (dobel cek tidak ikut kecuali dicentang), Simpan Semua dalam 1 transaksi (PreparedStatement, aman apostrof, pesan gagal jujur), Copy ke CPPT, Notepad, **Cetak** (24 Nov: langsung buka jendela cetak laporan lama `rptCatatanBeriObat` untuk tanggal lembar, semua shift; form lama dibuat tersembunyi lalu di-dispose), Mode Lengkap -> form lama (CPPT, salin pasien lain, cetak dgn filter). API `emptTeks/isCek/setData` sama dgn form lama. |
| `src/rekammedis/DlgPemberianObatPasien.java` (custom juli) | `// [juli]` method publik `bukaJendelaCetak(Date, Component)` sebelum `setData()`: isi tgl/jenis obat Semua/jenis rawat menurut status, tampilkan WindowCetak, dispose form saat jendela cetak ditutup. `kunciDobelCek()` (dipanggil setelah initComponents, emptTeks, getData, chkDobel): isian dobel cek hanya-baca, data lama tetap tampil & tersimpan apa adanya. .form tidak diubah. |
| `src/simrskhanza/DlgKamarInap.java`, `DlgIGD.java`, `DlgKasirRalan.java`, `src/permintaan/DlgBookingOperasi.java` | `// [juli]` import + `new LembarJadwalObat(...)` menggantikan `new DlgPemberianObatPasien(...)` di menu Jadwal Pemberian Obat (2 baris per file). |

Data: format baris `pemberian_obat` SAMA (slot ke-N = jam ke-N shift) -> `rptCatatanBeriObat`, RMRiwayatPerawatan, form lama tetap membaca.
Tanpa SQL migrasi: PK `waktu_simpan` (detik) untuk baris baru diambil dari detik kosong MUNDUR dari `now()`
(form lama selalu `now()`, jadi tak berebut); bentrok 1062 -> ambil detik lain.
High alert = daftar kata kunci `HIGH_ALERT` di kelas (ganti bila RS punya daftar resmi); petugas 1 dobel cek otomatis user login saat obat HA diberi jam.
Tampilan (24 Nov, revisi 2): ikut TemaKhanza (FlatLaf) + pola form Khanza: PanelBiasa isian pasien (TextBox baca-saja), panelGlass toolbar obat + legenda warna, ScrollPane bertajuk petunjuk, bar status BIRU_MUDA, panelGlass tombol (Keluar di kanan). Warna dari palet TemaKhanza; renderer mengosongkan setBackground dulu supaya zebra/seleksi tema tetap. Tombol shift diberi gaya sendiri (tema membuat tombol tanpa garis). Lebar kolom muat 1366 px untuk 10 kolom jam.
Dobel cek (24 Nov, tanpa ubah DB): nama hanya bisa diisi orangnya sendiri -- "Saya Sendiri" (user login; petugas 1 otomatis saat klik jam obat HA) atau "Verifikasi" (petugas mengetik ID user + password Khanza sendiri, dicek seperti akses.java AES nur/windi, hanya SELECT, 3x percobaan). Pilih-dari-daftar dihapus; petugas 1 = 2 ditolak; Salin dari Tanggal tidak lagi menyalin petugas dobel cek. Jejak: 1 baris `trackersql` per verifikasi (`... DOBEL CEK OBAT petugasN=nik (nama) verifikasi=password|login sendiri <jam> | no_rawat=.. waktu_simpan=.. tgl=.. sift=.. obat=..`), ditulis dalam transaksi Simpan, tidak bergantung setting tracker. Data dobel cek lama tidak bisa dibedakan terverifikasi/tidak.
Isi jam (revisi 24 Nov sore, keluhan "klik malah hilang"): klik sel KOSONG = beri jam HH:00; klik sel BERISI atau klik kanan = dialog "Ubah/Isi Jam Pemberian" (pola input jam Khanza: Jam : Menit : Detik + centang "Jam Berjalan" yang ikut jam komputer tiap detik -- otomatis tercentang untuk isian baru pada shift yang sedang berjalan; jam hanya jam shift; keterangan pilihan umum atau ketik bebas; tombol Simpan/Hapus Jam/Batal); klik sel kosong pada kolom jam yang sedang berjalan mencatat jam komputer sebenarnya (HH:mm:ss), kolom lain HH:00 (lembar Malam: kolom 00-06 = dini hari tanggal berikutnya); tombol Del = hapus jam. Klik tidak lagi menghapus jam. Tangkapan `tools/laporan/lembar_dialog_jam.png`.
Ambil Resep (revisi 24 Nov): semua obat awalnya TIDAK dicentang, user memilih sendiri (klik baris = centang/lepas); Pilih Semua hanya obat yang belum ada di lembar; Kosongkan Pilihan; tanpa pilihan -> pesan, dialog tetap terbuka.
Kolom HA (header merah) = centang "Double Check Obat" form lama dan SATU-SATUNYA penentu dobel cek (sesuai SKP 3 / ISMP: dobel cek hanya obat high alert): `cek_dobel`=ya bila HA; obat bukan HA selalu tersimpan petugas "-"; klik Dobel Cek pada obat bukan HA -> tanya "tandai high alert?"; lepas HA saat petugas terisi -> konfirmasi, petugas dikosongkan; centang di dialog Dobel Cek dihapus.
Jml & Sisa = MODEL FREKUENSI (24 Nov, menggantikan hitungan stok apotek; tanpa ubah DB, hanya SELECT). Dasar: data produksi (read-only) menunjukkan perawat memakai jlh_obat = kali per hari & jlh_sisa_obat = sisa kali pemberian hari itu (Meropenem 3x: Pagi 3|2, Sore 3|1, Malam 3|0), tapi maknanya campur; 78% baris tanpa kode barang. Jml disimpan "3x"/"prn" (format baru, beda dari isian lama), dipilih dari combo (1x..24x, prn = pro re nata; masukan "k/p", "p.r.n.", "s.o.s.", "bila perlu", "extra" dikenali sebagai prn). Sumber otomatis (teks miring): pilihan perawat untuk obat sama di lembar -> aturan pakai resep terakhir (kode) -> kolom dosis ("3x10ml", "1 gr / 8 jam", "4-6 x" = prn) -> shift/hari sebelumnya (hanya format baru, 14 hari); tidak ada -> sel kuning "pilih". Isian lama yang bukan format baru tidak dipakai menebak, disimpan apa adanya (jmlLama/sisaLama) bila frekuensi belum dipilih. Sisa = Jml - pemberian hari itu (shift sebelumnya hari sama dari DB + semua baris obat sama di lembar; shift sesudahnya tidak dihitung), tidak bisa diketik; merah = melebihi, oranye = Malam selesai masih sisa (kemungkinan terlewat); prn -> "-". Obat diketik bebas dgn nama persis master -> kode_brng terisi (kodeDariNama, untuk KFA/SATUSEHAT). Status TIDAK DIBERIKAN: tombol "Tidak Diberikan" di dialog jam (atau keterangan alasan) -> jam kosong + alasan di ketN (cek_jamN=tidak), sel "× alasan" oranye, tidak dihitung pemberian. Info penyerahan apotek hanya di tooltip. Petugas pelaksana (24 Nov) = yang memberikan obat: menu isi petugas nonaktif di jam tanpa pemberian obat; memberi jam (klik/dialog) mengisi petugas jam itu = user login bila kosong (bukan admin); hapus jam / tidak diberikan / pindah kolom / hapus obat melepas petugas jam yang tak lagi ada obatnya; saat simpan, petugas di jam tanpa obat (data lama) ditulis "-"; sel samar miring = akan dikosongkan, "isi" oranye = ada obat tanpa petugas; info "N jam belum ada petugas pelaksana". Kelengkapan isian (24 Nov, prinsip 6 benar SKP 3 + MedicationAdministration): rute dirapikan ke rute baku (ruteBaku: PO/oral->Oral, iv->IV, nebu/uap/INH/hirup->Inhalasi, subcutan->SC, dst; dari dosis "1 gr IV" atau jenis) dan combo Rute tidak bisa diketik bebas; "injeksi"/"injk"/kosong -> sel kuning "pilih rute"; dosis kosong -> "isi dosis"; titik status di depan nama obat (hijau lengkap, kuning perlu dilengkapi, merah high alert belum dobel cek); chip ringkasan di atas tabel (merah: high alert/jam tanpa petugas/melebihi; kuning: rute/dosis/frekuensi; oranye: terlewat; hijau: lengkap) klik = lompat ke sel (combo langsung terbuka); Simpan: peringatan lunak (Ya = simpan, Tidak = lompat ke isian pertama). Rute baku tetap di cara_pemberian, tanpa tabel baru. Tampilan banyak obat (24 Nov): kolom Nama Obat beku di kiri (tabelNama = row header, model sama, kolom C_OBAT di tabel utama lebar 0 supaya indeks kolom tetap); baris Petugas Pelaksana selalu terlihat di bawah (tabelKaki + tabelKakiNama, column model bersama, ikut gulir mendatar, pengisi selebar scrollbar); baris dipisah dengan TableRowSorter + RowFilter (indeks model tetap, klik judul tidak mengurutkan); renderer/tooltip memakai convertRowIndexToModel/convertColumnIndexToModel; legenda toolbar disembunyikan bila lebar tidak cukup (layar 1024). Tangkapan tools/laporan/lembar_banyak_obat_1024.png. Copy ke CPPT (24 Nov): dulu hanya akses2.setCopyData (getPasteData tidak dipakai form mana pun, juga menu Copy form lama) -> sekarang juga ke clipboard Windows (Ctrl+V di CPPT); format teksCppt(): "Obat diberikan shift X dd-MM-yyyy:" lalu per obat "- nama dosis rute [high alert, dobel cek A & B], jam HH:mm ket (petugas); tidak diberikan jam HH (alasan)"; dialog pratinjau teks. Video tutorial (25 Nov): tools/laporan/tutorial_jadwal_obat/ (tutorial_jadwal_obat.avi MJPEG 1366x838 2 fps 2:19, .srt caption, naskah .txt, adegan_NN.png) dibuat oleh tools/uji_lembar_jadwal_obat/TutorialJadwalObat.java (pasien contoh tes23 di DB lokal, tanggal 26-11-2026, nama staf disamarkan, TIDAK menyimpan ke DB; argumen: folder keluaran, no_rawat, nip petugas; tanpa ffmpeg). Perbaikan dialog Ambil Resep: petunjuk di baris sendiri (dulu menutupi tombol Pilih Semua di lebar 1000 px). Ambil Resep keyboard (24 Nov): baris pertama tersorot & tabel fokus; panah = pindah, Spasi = obat tersorot langsung masuk lembar (konfirmasi bila sudah ada), Enter = tambahkan yang dicentang, Esc = batal. Form lama/cetakan/riwayat membaca jlh_obat sebagai teks ("3x" aman). Alat analisa produksi read-only: scratchpad q/QP.java & SimFrek.java (bukan bagian repo).
Aturan jam: jam harus termasuk shift aktif (15:20 di Pagi ditolak); jam milik kolom lain dipindah ke kolomnya (08:30 dari kolom 09 -> kolom 08); kolom tujuan terisi -> ditolak. Shift bawaan menurut jam komputer: 07-13 Pagi, 14-20 Sore, 21-23 Malam hari ini, **00:00-06:59 Malam tanggal KEMARIN** (lembar malam = satu tanggal, kolom 21..06; dikonfirmasi user 24 Nov 2026).
Uji: `tools/uji_lembar_jadwal_obat/` (UjiLembarJadwalObat 32/32, UjiLembarSkenario 119/119 (S16 rute baku, kelengkapan & Copy ke CPPT; S15 petugas pelaksana; S14 model frekuensi & tidak diberikan; S13 centang HA; jam berjalan; S12 verifikasi dobel cek; S11 tombol Cetak -> laporan terbuka, tangkapan `tools/laporan/lembar_cetak_laporan.png`): 13 kasus jam, menit 07:05, pindah kolom, Malam lewat tengah malam, Sore Jumat 11-20, ambil resep, salin, pindah shift belum disimpan, form lama membaca). Jalankan dari root repo dengan JDK 25 + classpath proyek (argumen 1 UjiLembarSkenario = folder tangkapan, mis. tools/laporan; tanpa argumen tertulis ke root repo); memakai DB `setting/database.xml` (LOKAL) dan menghapus data uji (nm_unit 'UJI LEMBAR'). Tangkapan `tools/laporan/lembar_jadwal_obat_pagi.png` / `_malam.png`.
Rilis: `rilis_20261125` (Nextcloud 25 Nov siang) memuat LembarJadwalObat versi 10:36. Semua perubahan sesudahnya ada di `rilis_20261125b` (25 Nov 18:31, `ant jar` inkremental, hanya LembarJadwalObat yang berubah; khanza.jar 82329821 byte, lib 99 = sama dengan rilis_20261125, tanpa SQL, tanpa report). Sudah DISALIN ke Nextcloud: Aplikasi_baru.bat RILIS=rilis_20261125b, RILIS_LAMA=rilis_20261125; cadangan bat lama `E:\development khanza\cadangan_produksi_sebelum_20261124\Aplikasi_baru_sebelum_20261125b.bat`.
Obat & petugas UNIT LAIN (27 Nov, tanpa ubah DB): pasien IGD -> rawat inap memakai no_rawat sama; lembar memuat obat per no_rawat+tanggal+shift (semua unit), tapi petugas pelaksana dulu hanya per nm_unit -> jam berisi obat IGD tampil "isi" di rawat inap dan perawat rawat inap terdorong mengisi namanya untuk pemberian IGD. Sekarang: tim = timUnit(nm_unit) (rawat inap mengirim "kd_kamar nm_bangsal", mis. "B.7 Anggrek Kelas 1" -> bangsal "ANGGREK KELAS 1"; IGD/poli apa adanya), sehingga pindah bed satu bangsal tetap satu tim; baris obat tim lain (dariUnitLain) berlabel "[IGD] nama", latar abu, hanya dibaca (sel, klik jam, Del, hapus, HA, dobel cek -> info "Dicatat oleh unit ..."), tidak dinilai kelengkapan (chip abu "N obat dari unit lain (hanya dilihat)"), tidak menghalangi Ambil Resep/Salin obat yang sama; adaObatDiJam hanya obat tim sendiri -> petugas tim lain tidak diminta/diisi otomatis; petugas pelaksana unit lain dimuat (pelaksanaUnitLain) & tampil di baris petugas (abu miring) + tooltip/menu "Unit lain: Nama (IGD)"; jam yang sudah ada petugas catatan tim sama (bed lama) tidak minta "isi"; Sisa tetap menghitung pemberian semua unit; Copy ke CPPT: "- [IGD] obat ..., jam 21:00 (petugas IGD)". Data lama: nama perawat rawat inap yang dulu terisi di jam yang hanya berisi obat IGD dikosongkan ("-") saat lembar itu disimpan lagi. Perbaikan ikut: simpan pelaksana_pemberian_obat baru memakai detik kosong mundur dari now() (PK waktu_simpan+no_rawat bentrok bila IGD & rawat inap menyimpan pasien sama di detik yang sama; dulu now()). Produksi (Okt-Nov, agregat read-only): 266 dari 564 no_rawat punya 2 unit, 60 shift berisi 2 unit. Tangkapan `tools/laporan/lembar_obat_igd_di_ranap.png` (nama disamarkan, data uji dihapus). Uji S17 (20 kasus) -> UjiLembarSkenario 139/139, UjiLembarJadwalObat 32/32 (kompil terhadap rilis_20261126/khanza.jar karena build/classes sedang tidak lengkap).
Belum: uji klik nyata di aplikasi penuh + uji perawat; perubahan unit lain belum masuk jar rilis.

## Setup User: cari/sorot kolom hak akses (24 Nov 2026)

| File | Perubahan |
|---|---|
| `src/setting/CariKolomHakAkses.java` | **file baru juli** (seluruh logika; berdiri sendiri, tak memakai variabel internal form) |
| `src/setting/DlgUser.java` | HANYA satu baris `// [juli]` di konstruktor: `CariKolomHakAkses.pasang(tbUser, panelGlass7, OBJECT_COLUMNS);` (tanpa ubah `.form`) |

Di bar Key Word ditambah isian **Hak Akses** + centang **Yang cocok saja**. Ketik nama menu (mis. `rawat inap`, `[A]Rawat Inap`; koma = beberapa menu sekaligus, spasi = semua kata harus ada): kolom yang cocok disorot kuning (judul tebal, dilebarkan agar terbaca) dan tabel digulir ke kolom pertama. Centang "Yang cocok saja" = kolom hak akses lain disembunyikan (ID/Nama/Jabatan/Password tetap). Esc = kosongkan.
Kolom TIDAK dihapus dari tabel, hanya lebar 0, karena BtnEdit membaca `tbUser.getValueAt(i,N)` per indeks tampilan; untuk alasan yang sama geser urutan kolom (drag header) dimatikan -- sebelumnya drag kolom bisa membuat Ganti menyimpan nilai ke kolom yang salah.
Sinkron upstream: bila DlgUser diganti/di-port ulang, cukup pasang lagi baris di atas (argumen ke-3 = jumlah kolom awal bukan hak akses, di DlgUser = 4). Kolom hak akses baru dari upstream otomatis ikut bisa dicari (dibaca dari judul tabel saat runtime).
Uji: render offscreen (DB lokal, tanpa data user) -- ketik "rawat inap" = 6 kolom tersorot & tabel bergulir ke kolomnya; "Yang cocok saja" = 1252 dari 1258 kolom hak akses tersembunyi; "icd, rawat inap" = 8 kolom; dikosongkan = semua kolom kembali. Belum: uji klik nyata di aplikasi penuh, rilis belum dibangun.

## Setup User: isian User ikut baris terpilih (7 Des 2026)
- `src/setting/DlgUser.java` satu baris `// [juli]` di konstruktor (setelah `CariKolomHakAkses.pasang`): listener seleksi `tbUser` -> `getData()`.
- Sebab: `tbUserKeyPressed` memanggil `getData()` SEBELUM pilihan pindah (panah atas/bawah), sehingga isian User/Password milik baris sebelumnya; Ganti lalu gagal duplikat PK `id_user`. Tanpa .form, tanpa SQL. Sinkron upstream: pasang lagi baris tsb.

## Riwayat Lab dan Radiologi: ganti label + optimasi (25 Nov 2026)

| File | Perubahan |
|---|---|
| `src/simrskhanza/DlgRawatInap.java`, `DlgRawatJalan.java` | `// [juli]` tombol `btnRiwayatPenunjang`: teks "Riwayat Penunjang" -> "Riwayat Lab dan Radiologi", bounds (920,50,180) -> (905,50,195) agar tak terpotong |
| `src/rekammedis/RMRiwayatPenunjang.java` | file custom juli (tak ada di upstream); alur pencarian dirombak, tampilan HTML sama; judul jendela/header/bingkai/laporan "Penunjang Medis" -> "Lab dan Radiologi" (nama kelas & file cetak `riwayat_penunjang_*.html` tetap) |

Optimasi RMRiwayatPenunjang:
- Kunjungan diambil sekali dengan flag `EXISTS` lab/radiologi (dulu 2 `COUNT` per kunjungan); noorder USG sekali per pasien (dulu per kunjungan).
- Orthanc `/tools/find` **sekali per pencarian** untuk rentang tanggal kunjungan, dikelompokkan per StudyDate (dulu `AmbilSeries` sampai 2x per kunjungan, timeout 30 dtk + popup "Gagal mengambil data dari Orthanc" dari thread worker tiap panggilan). PACS mati = satu peringatan di halaman (timeout 15 dtk), lab & bacaan radiologi tetap tampil. `ApiOrthanc` tidak diubah.
- Lab: 1 query per kunjungan (LEFT JOIN detail/template) dikelompokkan di Java (dulu 1 + sesi + sesi x jenis query). Pemecah seri `tl.id_template` ditambahkan (dulu urutan parameter ber-`urut` sama acak).
- "5 Terakhir" kini = 5 kunjungan terakhir yang **punya** hasil lab/radiologi (dulu 5 kunjungan apa pun -> sering kosong).
- `DlgCariPasien` dibuat saat tombol Cari Pasien diklik (dulu setiap dialog dibuka). Statement radiologi lokal & ditutup.
Portabel (25 Nov, untuk dibagikan ke RS lain): Orthanc lewat `HttpURLConnection` (bukan `getRestDenganTimeout` juli), `widget.TextBox()`+`setColumns`, `OrthancDICOM.setJudul` 5 parameter, method mati `generateDicomSectionOld` dibuang. Blok PENGATURAN di atas kelas: `PATH_VIEWER_DICOM` (juli = `/custom-viewer/...`), `TIMEOUT_ORTHANC_MS`, `PAKAI_ORTHANC`. Paket: `paket_share/RiwayatLabRadiologi_20261125(.zip)` (sumber identik kecuali path viewer resmi `/web-viewer/app/viewer.html?series=`, ikon, potongan tombol untuk konstruktor DlgRawatInap/Jalan, `PETUNJUK_PENERAPAN.md`); terkompilasi bersih terhadap upstream fad1e0f8 termasuk DlgRawatInap/DlgRawatJalan yang ditempeli potongan tombol. Bila modul diubah lagi, buat ulang paket.
Uji (DB lokal sikgitfeb, read-only): lab lama vs baru 24 no_rawat -> 18 identik, 6 isi sama (hanya urutan parameter `urut` seri), 0 beda; 16 pasien jumlah kunjungan lab = harapan SQL, 73 ms total; PACS tak terjangkau -> 15,5 dtk sekali, 1 peringatan, kunjungan tetap tampil. Belum: uji di aplikasi penuh dengan PACS hidup, rilis belum dibangun.

## Kirim Service Request Radiologi: filter "Belum Terkirim" per tindakan + mapping 18 tindakan (26 Nov 2026)

| File | Perubahan |
|---|---|
| `src/bridging/SatuSehatKirimServiceRequestRadiologi.java` | `// [juli]` 4 subquery `NOT EXISTS` filter "Belum Terkirim" (`tampilori()` + radiologi/USG Kandungan/USG Gynecologi di jalur tampil gabungan) kini cocok `noorder` **dan** `kd_jenis_prw`. Dulu hanya `noorder` -> begitu 1 tindakan dalam order terkirim, tindakan lain di order yang sama hilang dari daftar (24 order 2026 tertahan). Service SatuSehat sudah benar (LEFT JOIN per kd_jenis_prw), tidak diubah. |
| `mapping_radiologi_belum_2026.sql` (baru, root) | INSERT IGNORE 18 mapping LOINC (kode+display dari `cache/loinc.iyem`) untuk tindakan 2026 yang belum dimapping. Sudah dijalankan di produksi. |

Uji: javac JDK 25 0 error. Query produksi (read-only) daftar Belum Terkirim 2026: 37 -> 60 baris (+23 yang tadinya tersembunyi).
Sisa penyebab belum terkirim (bukan kode ini): 136 order tanpa Encounter (Ranap Jan-Sep "Belum Bayar" di luar jendela susulan
service tanpa-billing; poli U0045/U0043/U0020 tanpa `satu_sehat_mapping_lokasi_ralan`), 1 babygram NIK bayi tak valid.

### Lanjutan: filter "Belum Terkirim" 4 menu Lab PK + mapping lab 2026 (26 Nov 2026)

| File | Perubahan |
|---|---|
| `src/bridging/SatuSehatKirimServiceRequestLabPK.java`, `SatuSehatKirimSpecimenLabPK.java`, `SatuSehatKirimObservationLabPK.java`, `SatuSehatKirimDiagnosticReportLabPK.java` | `// [juli]` subquery `NOT EXISTS` filter "Belum Terkirim" dicocokkan per item `permintaan_detail_permintaan_lab` (noorder + id_template + kd_jenis_prw = PK keempat tabel satu_sehat_*_lab), dulu hanya noorder. DR lab memang disimpan per item (5.247 baris / 918 order). |
| `mapping_lab_belum_2026.sql` (baru, root) | A: INSERT IGNORE 19 template (Eritrosit/Basofil hematologi dewasa, feses rutin 11, Anti HBs, malaria 2, TSH, T4 nmol/L=14921-1). B: spesimen `442166002` (= Before midday serum) di 11 Albumin/TUBEX -> `119364003`. Sudah dijalankan di produksi. |

Uji: javac JDK 25 0 error (4 file). Produksi read-only 2026, item yang tadinya tersembunyi & kini tampil: ServiceRequest 1.082
(1.013 di antaranya template yang baru dimapping), Specimen 37, Observation 3.162, DiagnosticReport 265.

## Captcha login: soal hitungan dasar (26 Nov 2026)

| File | Perubahan |
|---|---|
| `src/fungsi/CaptchaHelper.java` | Soal 5 huruf acak diganti `a+b=?` / `a-b=?` (angka 1–10, hasil tidak negatif). Tetap gambar berdistorsi (noise, garis, gelombang); simbol `+ - = ?` tegak & tebal agar tidak salah baca. Jawaban sekali pakai, kedaluwarsa 2 menit (tidak berubah). |
| `src/simrskhanza/TampilanLogin.java` | Judul kolom "Kode keamanan (hitung hasilnya)", placeholder "Jawaban", tooltip "Ganti soal". |

frmUtama tidak diubah (API `generateCaptcha/cekCaptcha/resetCaptchaInput` tetap). Tanpa migrasi SQL.
Uji: 500 soal acak, semua jawaban benar diterima, 0 hasil negatif, jawaban salah ditolak, soal hangus setelah dicek.

## Program PRB: perbarui SRB lama bila "Program PRB Yang Sama" (26 Nov 2026)

| File | Perubahan |
|---|---|
| `src/bridging/BPJSProgramPRB.java` | `// [juli]` Bila Insert PRB ditolak "Peserta Sudah Mendapatkan Program PRB Yang Sama": cari No.SRB lama (dulu di `bridging_srb_bpjs`+`bridging_sep` per no_kartu+kodeprogram, bila tidak ada → VClaim `GET /prb/tglMulai/../tglAkhir/..` per 30 hari mundur s.d. 12 bulan, saring no kartu+program), tanya petugas, lalu `PUT /PRB/Update` dengan **No.SRB lama + SEP sekarang** + DPJP/keterangan/saran/obat di form. Sukses → simpan ke `bridging_srb_bpjs` & `_obat` atas SEP sekarang (1 transaksi, ganti bila sudah ada), baris dipilih agar langsung Ganti / klik kanan Surat SRB. Baris SEP lama di SIMRS dibiarkan (riwayat). Method baru: `jsonPRB`, `perbaruiSRBLama`, `cariSRBLokal`, `cariSRBVClaim`, `simpanLokalSRB`, `pilihBarisSRB`. |
| (sama) | JSON Insert & Ganti kini disusun `ObjectMapper` (dulu sambung string → kutip/ganti baris di alamat/keterangan/saran merusak JSON). `jmlObat` di Ganti kini bilangan bulat (`SetAngka2`), dulu "5.0". |

Tanpa migrasi SQL, `.form` tidak diubah. SRB buatan RS lain tidak bisa ditemukan (VClaim hanya mengembalikan SRB milik RS ini).
Uji: javac JDK 25 0 error. Belum diuji ke BPJS/DB.

## Port upstream 27 Nov 2026 (fad1e0f8a -> 134782bdd: Medis Gigi lanjutan, Laporan MESO, Pengkajian PCRA)

Diambil dari klon lokal `E:\githubkhanza\git\SIMRS-Khanza` (`git fetch <klon> master:refs/remotes/upstream/master`).
`tools/sinkron-upstream.php --terapkan`: 38 file (9 BARU, 14 AMAN, 15 OTOMATIS); cadangan `tools/laporan/cadangan-20261127-075028/`.
16 file KONFLIK digabung manual (versi juli sebelum gabung: `tools/laporan/cadangan-konflik-20261127/`, EOL dinormalkan LF);
3 `cache/*.iyem` dilewati (data uji upstream). SQL: `update_port_upstream_20261127.sql` (cek no.21).

| File | Keputusan |
|---|---|
| `RMLaporanMESO`, `cachekamarinap`, `cachekasirralan`, report MESO & PCRA (BARU) | diambil utuh |
| `cacherawatinap`, `cacherawatjalan` (AMAN) | upstream: kini menyimpan petugas; daftar pasien pindah ke `cachekamarinap`/`cachekasirralan` |
| `keuangan/Jurnal.java` (AMAN) | perbaikan nyata: debet/kredit dibandingkan `getDouble` (dulu `getInt` membulatkan) |
| `PCRAICRAPengkajianRisikoPraKonstruksi` (AMAN) | dirombak upstream; FK tabel anak jadi ON DELETE CASCADE (SQL) |
| `RMPenilaianAwalKeperawatanRalan` (OTOMATIS) | simpan 85 nilai + masalah/rencana 3 nilai -> butuh kolom SQL dulu (insert posisional) |
| `RMRiwayatPerawatan.java` | `chkLaporanMESO` dibuat runtime di `pasangPort20261127()` (sesudah Pelayanan Informasi Obat), bukan di initComponents (64KB); `menampilkanLaporanMESO` disalin; `.form` tidak diubah |
| `DlgKamarInap`, `DlgIGD`, `DlgKasirRalan`, `DlgReg` | menu "Laporan MESO" dibuat di `pasangMenuPort20261117()` lalu `MnRMFarmasi.add` (baris upstream yang menambah menu sebelum dibuat dibuang: NPE); alur Kamar Inap juli (validasi permintaan_ranap + diagnosa awal) DIPERTAHANKAN; DlgReg/DlgKasirRalan + field `riwayat`/`kamarinap` (jendela tunggal upstream); cache daftar -> `cachekamarinap`/`cachekasirralan` |
| `DlgRawatInap`, `DlgRawatJalan`, `frmUtama` | deklarasi juli + `BtnLaporanMESO`/`btnLaporanMESO`; logout frmUtama reset `cachekasirralan`/`cachekamarinap` |
| `DlgCariPermintaanLab/Radiologi` | tombol "Riwayat Perawatan" upstream masuk; kustom juli (Isi Data DROC, MWL) tetap |
| `RMPenilaianAwalKeperawatanIGD.java` | kustom juli tetap; **simpan Masalah/Rencana Keperawatan IGD kini 3 nilai** (`?,?,''`). Versi juli lama menyimpan 2 nilai ke tabel yang sudah 3 kolom (migrasi no.10) -> ERROR 1136, masalah/rencana tidak tersimpan diam-diam. Cek produksi: `tools/cek_masalah_keperawatan_igd.sql` |
| `akses.java`, `DlgUser` (indeks 1262), `DlgUpdateUser` | hak akses `laporan_meso` "[M]Laporan Monitoring Efek Samping Obat" |

## Nama PT di kop report jadi parameter `namapt` (27 Nov 2026)
Mitigasi ganti nama PT: teks statis `PT KALIMANTAN MEDIKA NUSANTARA` diganti `textField` `$P{namapt}`
(`isStretchWithOverflow`, `isBlankWhenNull`) + deklarasi `<parameter name="namapt">`. Nilai dari `setting.nama_pt`
(isian "Nama PT" di Setting Aplikasi, kolom custom juli yang sudah ada di produksi). Tanpa SQL baru.

| File | Keputusan |
|---|---|
| `fungsi/validasi.java` `isiNamaPT(Map)` | [juli] baru: isi `namapt` otomatis bila pemanggil belum mengirim; dipasang di semua `fillReport` validasi (MyReport*, MyReportqry*, PDF/Upload, reportSmc) |
| `fungsi/validasi2.java`, `rekammedis/GenerateBerkasKlaim.java` | `fillReport(..., validasi.isiNamaPT(param), ...)` `// [juli]` |
| `report/*.jrxml` + `.jasper` (181) | 171 identik produksi + `rptResepPulangTelaah`; 7 yang juli lebih baru (InapPemeriksaan, PenolakanAnjuranMedis2, SuratRujukan, QSofaScore, KeteranganSehat2, KeperawatanRanap, LembarKeluarMasuk3) dikonversi dari versi juli; `rptObatPasien` (custom produksi jauh lebih lengkap) & `SuratJaminanPelayanan3` (tak ada di juli) diambil dari produksi |
| 10 `rptFormulirSkrining*` + `rptSuratPulangAtasPermintaanSendiri2` | juli sudah versi baru tanpa teks PT / sudah namapt -> tidak diubah |
| `paket_produksi_20261127_namapt\` | 191 report berbasis versi PRODUKSI (hanya 7 baris berubah per file) + cadangan asli; lihat BACA_DULU.txt |

Alat: `tools/report_namapt/` (KonversiNamaPT, KompilJasper = JDK 25 + `JRJdk13Compiler` karena jdt gagal di Java 25, UjiIsi).
Jar lama tanpa `isiNamaPT` -> kop PT kosong pada report yang belum dikirimi `namapt` oleh form-nya: pasang report BERSAMA jar baru.

## Partograf Java (Uji) - tampilan baru (28 Nov 2026)
Form uji `RMPartografWeb` (menu "Partograf Java (Uji)" di Kamar Inap / tombol di Rawat Inap) dirombak tampilannya.
Tanpa SQL baru; tabel & aturan data tetap (tabel web `partograf_*`, `PanelParameterWeb.Spec`, `PartografWebDao`).

| File | Keputusan |
|---|---|
| `rekammedis/PanelObservasiCepat.java` (BARU) | isian SATU jam untuk banyak parameter: kartu per parameter (Janin / Kemajuan / Ibu / Obat & Catatan), tombol kode (U/J/M/D/K, molase, protein/aseton urine), tanda nilai tidak lazim, nilai terakhir + pengingat jadwal (DJJ/nadi/kontraksi 30', suhu 2 j, VT & urine 4 j), satu Simpan (Ctrl+S); edit = muat semua parameter jam itu, kosongkan kartu = hapus parameter (konfirmasi + peringatan titik awal) |
| `rekammedis/RMPartografWeb.java` | kepala: pasien + ringkasan (mulai/lama berjalan, pembukaan terakhir, status garis waspada/bertindak, DJJ terakhir, pengingat terlambat), timer 1 menit; tab Observasi = isian kiri + grafik & riwayat kanan (klik = sorot, klik 2x = edit, Hapus Jam Ini); tab Waktu Mulai; tab Catatan Persalinan (tetap) |
| `rekammedis/PanelParameterWeb.java` | tidak diubah; kini hanya sumber definisi parameter (11 sub-tab lama tidak dipakai lagi) |
| `rekammedis/PanelCatatanPersalinanWeb.java` | (28 Nov, lanjutan) Lembar 2 diperbarui: combo Ya/Tidak & pilihan singkat jadi tombol pilih (klik lagi = kosong; nilai lama di luar daftar tetap tampil), judul sub-tab berhitungan kelengkapan "(isi/total)" hijau bila lengkap (isian lanjutan bersyarat tidak dihitung; Kala IV = 6 baris + isian akhir), judul bagian berpita, contoh isian (placeholder), saran pertanyaan 9 dari grafik Lembar 1 + tombol "Pakai jawaban ini", tanda "belum disimpan" + konfirmasi saat Muat Ulang/Keluar, Ctrl+S, Kala IV: saran pukul berikut (+15'/+30') & garis kuning TD/nadi/suhu tidak lazim. Format nilai tersimpan TIDAK berubah (sama dengan lembar2.php) |
| (30 Nov) uji data sampel di DB dev | 3 kasus sintetis + skrip `tools/sampel_partograf_produksi.sql` (SELECT saja, tanpa identitas). Bug diperbaiki: (1) `PanelObservasiCepat.nilaiForm` mengganti koma jadi titik di SEMUA isian -> catatan/obat ikut berubah ("DJJ turun, posisi" -> "DJJ turun. posisi"); kini hanya isian angka. (2) Edit jam: kartu yang tidak diubah tidak divalidasi/ditulis ulang (nilai lama "5,5"/format web tak memblokir simpan). (3) Lembar 2: centang bernilai di luar daftar (mis. pendamping "Bidan", "Perawat") HILANG saat disimpan -> kini tampil sebagai centang tambahan. (4) `PartografWebDao.kala4` urut jam_ke+id (bukan jam) & `simpanKala4` tanggal +1 bila jam mundur (lewat tengah malam). (5) Kepala form: pengingat di baris kedua (dulu terpotong), status "Lengkap - sempat lewat WASPADA/BERTINDAK". (6) Kelengkapan tab: isian opsional (masalah/hasil, rujukan saat Tidak Dirujuk) hanya dihitung bila diisi. (7) Tombol Muat Ulang ganda di Lembar 2 dibuang. |
| (30 Nov) uji sampel produksi (3 kasus, nilai klinis saja) | Pola produksi: web menyimpan `penurunan_kepala`=0 pada baris tanpa periksa dalam (grafik sudah mengabaikannya), oksitosin angka, Kala IV teks bebas huruf kecil ("tepat pusat", "baik", "kosong", "dbn"), 1 kasus Kala IV lewat tengah malam (fix urutan terbukti perlu). Ditambah: riwayat "Jam ke-" = "sblm VT" untuk baris sebelum periksa dalam pertama (dulu tampil 1,0 menumpuk); chip "Cek data: pembukaan turun X -> Y" bila pembukaan mengecil (ditemukan 1 kasus nyata, kemungkinan salah tanggal). Uji: muat-simpan tanpa ubah 0 masalah (6 kasus), simpan ulang 65 kolom identik. |
| (30 Nov) Kala IV pilihan cepat | Tombol kecil di bawah TFU (tepat pusat / 1 / 2 jari bawah pusat), kontraksi (baik/keras/lembek), kandung kemih (kosong/penuh), perdarahan (dbn/sedikit/banyak) - huruf kecil seperti data web; tombol "Salin TFU s/d Perdarahan dari baris terakhir"; tabel Kala IV: TD/nadi/suhu tidak lazim merah tebal; isian masalah/tindakan Kala IV 2 baris agar 6 baris tabel muat. |
| (30 Nov) temuan peragaan di aplikasi (layar 1366x768) | Tab Kala IV: tabel terjepit sampai hanya judul kolom (isian+tombol cepat+isian akhir memakan tinggi) -> isi Kala IV kini digulir (PanelLebar Scrollable), tabel minimal 6 baris. Tanggal persalinan bawaan catatan baru dulu = tgl registrasi (pasien ranap lama bisa jauh sebelum persalinan) -> kini hari pembukaan 10 cm di Lembar 1, lalu hari observasi terakhir, baru tgl registrasi. |

## Port upstream 30 Nov 2026 (134782bdd -> 41fbf3131: "Data Tabel Alergi" + PCRA/ICRA Risiko Infeksi)

`tools/sinkron-upstream.php --terapkan`: 232 file (21 BARU, 78 AMAN, 133 OTOMATIS); cadangan `tools/laporan/cadangan-20261130-120713/`.
5 file KONFLIK digabung manual (versi juli sebelum gabung: `tools/laporan/cadangan-konflik-20261130/`). SQL: `update_port_upstream_20261130.sql` (cek no.22).
Dicek setelah merge: penanda `[juli]` utuh, tak ada method juli hilang, tak ada baris `X.add(MnBaru)` baru di form besar (pelajaran rilis 20261130 / Kasir Ralan NPE).

Isi upstream:
- **Alergi per pasien**: tabel `alergi_pasien` (no_rkm_medis, alergi varchar(80)); ~34 form pengkajian mengisi isian Alergi dari tabel itu saat dibuka dan menyimpannya (`Sequel.menyimpan2`) saat simpan. Batas input alergi jadi 80 karakter; 25 kolom alergi/riwayat_alergi di tabel pengkajian dilebarkan ke varchar(80).
- **PCRA/ICRA**: 3 form baru (Kelas Kewaspadaan, Matriks Kelas Kewaspadaan, Pengkajian Risiko Infeksi) + 3 pencarian + report `rptFormulirPCRAICRAPengkajianRisikoInfeksi`; 6 tabel; 3 hak akses `[R]...ICRA`; menu di frmUtama.
- `htmlContent=null` (bebaskan memori) di beberapa laporan.

| File | Keputusan |
|---|---|
| `SQL` | hanya MEMPERLEBAR kolom alergi (cek panjang saat ini lewat information_schema, tidak pernah mengecilkan/memotong; NOT NULL/DEFAULT dipertahankan) — skema upstream memakai MODIFY mentah yang bisa memotong data bila kolom produksi > 80 |
| `DlgKunjunganRalan.java` | versi juli dipertahankan (13 kolom, kustom); 3 baris `htmlContent=null` upstream tidak dibawa |
| `DlgRawatInap.java` | `TAlergi` batas 80 (upstream); `TGCS` tetap `getOnlyAngka(2)` (kustom juli) |
| `frmUtama.java` | deklarasi juli + 3 tombol PCRA/ICRA |
| `*.form` (RMPenilaianAwalMedisRalanAnak, DlgPasien) | hanya tanggal bawaan NetBeans -> upstream |
| `akses.java`, `DlgUser` (indeks 1263-1265), `DlgUpdateUser` | 3 hak akses `pcra_icra_kelas_kewaspadaan`, `pcra_icra_matriks_kelas_kewaspadaan`, `pcra_icra_pengkajian_risiko_infeksi` |

### Perbaikan 2 Des 2026: petugas user sebelumnya / kosong di Rawat Jalan & Rawat Inap

Sejak port upstream 27 Nov, `cacherawatinap`/`cacherawatjalan` menyimpan petugas (Dilakukan/Petugas) saat form ditutup dan memulihkannya di `formWindowOpened`, yaitu SESUDAH `isCek()` mengisi user login. Cache tidak di-reset saat logout, jadi user B melihat petugas user A, atau kosong bila user A admin. Bug ini juga ada di upstream.

| File | Perubahan `// [juli]` |
|---|---|
| `frmUtama.java` | import + `cacherawatjalan.reset()`/`cacherawatinap.reset()` saat Log Out dan saat Log In |
| `DlgRawatInap.java`, `DlgRawatJalan.java` | `isiCachePetugas()`: nilai cache kosong tidak menimpa isian user login (7 pemulihan per file) |

### PERHATIAN SINKRON: tabel upstream `alergi_pasien` = `alergi_pasien_ringkas` di juli (2 Des 2026)

Upstream 28-29 Nov menambah tabel `alergi_pasien` (no_rkm_medis, alergi). Nama itu sudah dipakai juli untuk alergi SATUSEHAT per kunjungan (9 kolom: DlgDataAlergiPasien, RMCariAlergi, SatuSehatKirimAllergyIntollerance, query `SELECT note FROM alergi_pasien WHERE no_rawat` di DlgRawatJalan/DlgRawatInap). Akibatnya di produksi rilis_20261202 galat 1136 saat simpan pengkajian, dan rilis ditarik.

- 33 file (31 RMPenilaianAwal* + DlgRawatJalan + DlgRawatInap): `left join alergi_pasien on alergi_pasien.no_rkm_medis`, `alergi_pasien.alergi`, `menyimpan2("alergi_pasien","?,?",2` diganti `alergi_pasien_ringkas`.
- SQL: `update_alergi_pasien_ringkas_20261202.sql`; `update_port_upstream_20261130.sql` ikut dibetulkan; pemeriksa no.22/23.
- **Setiap sinkron upstream berikutnya:** cari `alergi_pasien` di file baru/berubah dari upstream dan ganti ke `alergi_pasien_ringkas` (kecuali pola milik juli: kolom no_rawat/allergy_code/note dst.). Uji: `grep -rnE "alergi_pasien\.alergi|join alergi_pasien on|menyimpan2\(\"alergi_pasien\"," src` harus kosong.

### Perbaikan 2 Des 2026: Kirim AllergyIntolerance SATUSEHAT galat sintaks SQL (BELUM dirilis, ikut rilis berikutnya)

`src/bridging/SatuSehatKirimAllergyIntollerance.java` `tampil()`: query terpotong sejak sebelum 3 Nov (`"FROM ..."`, `"between ? and ? ..."`, komentar `setString 4-10 tetap sama`: sisa tempelan potongan kode) -> `SQLSyntaxErrorException ... near '...where'` setiap menu dibuka, daftar alergi selalu kosong. Dipulihkan dari salinan utuh (rsudpmpk2026), ditandai `// [juli]`. Beda dari salinan itu: reaction & petugas memakai LEFT JOIN (alergi tanpa reaksi/petugas tetap tampil). Diuji sintaks di DB dev (dengan & tanpa cari).
- 2 Des 2026: label menu `btnKirimAllergyIntollerance` (frmUtama.java ~54383, form `SatuSehatKirimAllergyIntollerance`, tabel juli `alergi_pasien`) diganti jadi "Kirim Allergy Intollerance Custom" agar beda dari menu upstream "Kirim Allergy Intolerance Satu Sehat" (`SatuSehatKirimAllergyIntolerance`). Hanya label; nama tabel belum diubah (rencana: alergi_pasien -> alergi_pasien_custom, ditunda). BELUM dirilis.

- 4 Des 2026: `webapps/index.php` = versi PRODUKSI (login tabel admin + user, versi server Okt) + 3 ikon kios (Pengajuan Cuti Perawatan, Pernyataan Bersedia Dirujuk, Menunggu IGD). Login tabel `user` adalah custom produksi: jangan ditimpa index.php upstream saat sinkron (gabung manual). `webapps/penyerahanresep/pages/{storeImage,ajax_handler}.php` = versi custom + cek sesi/validasi. Paket server: `paket_webapps_20261204\`.

## Port upstream 41fbf3131 -> f1aef903e (4 Des 2026, belum rilis)
- Ekspor massal upstream (BtnPrint: HTML/WPS/Excel/CSV/Jasper) diadopsi. Di form yang kolom tabelnya diubah juli,
  kolom ekspor DIBANGUN ULANG mengikuti header tabel juli (bukan indeks base upstream): ApotekBPJSMapingObat, DlgJadwal,
  AplicareKetersediaanKamar, RMDataMonitoringReaksiTranfusi (sisip Golongan Darah + Tanggal Kadaluarsa, indeks digeser),
  DlgPetugas, DlgKamar, DlgKunjunganRalan (CSV), RMCatatanAnastesiSedasi, RMDataCatatanCekGDS, RMDataCatatanObservasiIGD,
  RMDataResumePasien(+Ranap), RMHasilPemeriksaanUSG(+Gynecologi), RMPenilaianPreAnastesi, RMPenilaianPreInduksi,
  RMPenilaianRisikoDekubitus, RMSignInSebelumAnastesi, RMSkriningNutrisiDewasa, RMTransferPasienAntarRuang, DlgIKBBayi,
  DlgPasienMati, DlgRujuk, SuratButaWarna, SuratKeteranganCovid, SuratKeteranganRawatInap, SuratKeteranganSehat,
  SuratKontrol, SuratPersetujuanUmum, SuratTidakHamil, RMPelaksanaanInformasiEdukasi, RMDataCatatanObservasiVentilator,
  RMEdukasiPasienKeluargaRawatJalan (cetak juli 77 kolom; label kolom 28-33 lama salah, kini benar).
  Sinkron berikutnya: ekspor form-form ini JANGAN ditimpa upstream begitu saja.
- DlgKunjunganRalan: ekspor custom juli (3 kolom PJ/instansi) dipertahankan + ditambah "Laporan 3 (Excel)"; urutan jadi
  HTML/WPS/Excel/CSV/Jasper.
- DlgKunjunganRanap: method BtnPrint juli dipertahankan utuh (pilihan Jasper / HTML custom dengan tombol Print/PDF);
  ekspor upstream TIDAK dipakai di form ini.
- RMPerencanaanPemulangan: opsi "Form Manual PP" juli tetap ada sesudah 4 opsi upstream.
- DlgUser (kolom dinamis juli): 4 hak akses PCRA baru ditambah manual (label, update, salin, select, getBoolean), indeks 1266-1269.
- Migrasi: update_port_upstream_20261204.sql (6 tabel PCRA Monitoring/Evaluasi, enum keputusan, kolom id_* Composition 14 tabel,
  4 kolom user) - no.24 di tools/cek_migrasi_produksi.sql.
- 5 Des 2026 PemeriksaanTerakhir (src/fungsi, BARU): helper TTV terakhir ralan+ranap (1 baris/tabel, PreparedStatement, tanpa SELECT *).
  Dipakai tombol "ambil data" di RMDataCatatanObservasiRanap, ...Kebidanan, ...PostPartum (dulu ranap saja) dan
  RMPenilaianAwalMedisRalanMata (dulu tanpa ORDER BY = baris acak; kini terbaru). Tanpa migrasi SQL. Ditandai // [juli].
- 5 Des 2026 SuratKeteranganSehat & SuratTidakHamil: setNoRm() mengisi BB/TB/Tensi/Nadi/Suhu otomatis dari PemeriksaanTerakhir (SwingWorker, tidak menimpa bila no rawat sudah berganti). Tanpa migrasi SQL. // [juli]
- 5 Des 2026 Penilaian Awal (34 form RMPenilaianAwalKeperawatan*/RMPenilaianAwalMedis*): setNoRm() memanggil PemeriksaanTerakhir.isiKosong(...) = isi BB/TB/TD/Suhu/Nadi/RR/SpO2/GCS dari pemeriksaan terakhir ralan+ranap, HANYA isian kosong, thread terpisah. Dikecualikan: MedisRalanMata (sudah kotak centang), KeperawatanRanapNeonatus (Fisik*, data bayi), KeperawatanIGD & MedisRalanGigi (tak ada isian TTV). Tanpa migrasi SQL. // [juli]

## Port upstream f1aef903e -> 3288c0a57 (4 Des 2026 sore "Data Tabel Alergi", diterapkan 5 Des, belum rilis)
- 1086 file src: 514 belum diubah juli (diambil utuh dari upstream), 542 gabung bersih, 30 konflik diselesaikan manual. Tanpa perubahan skema sik.sql (tanpa migrasi SQL).
- Isi upstream: null-guard pilihan cetak (batal dialog), ekspor tanpa kolom "P", Desktop.browse -> Valid.panggilUrl2,
  ekspor massal meluas (toko, UTD, LabKesling, dapur, inventory, permintaan lab/radiologi, DlgRawatJalan/Inap, dll).
- Popup juli (javax.swing.JPopupMenu/JMenuItem, tema FlatLaf) DIPERTAHANKAN; hanya komponen LoadHTML upstream yang ditambah
  (DapurCariPengeluaran, DlgBarang, DlgCariPengeluaranApotek, DlgPemberianObat, IPSRSCariPengeluaran, DlgTemporaryPresensi,
  DlgPemberianDiet, UTDDonor).
- DlgRawatInap & DlgRawatJalan (tab pemeriksaan): case "Laporan 5 (Jasper)" memakai query Jasper juli (validasi dokter / data
  pasien lengkap). DlgRawatJalan tab obstetri: case Jasper = pilihan juli Formulir/Pemeriksaan (rptJalanObstetri2/rptJalanObstetri).
- DlgKunjunganRalan/Ranap, RMEdukasiPasienKeluargaRawatJalan, RMPerencanaanPemulangan: versi juli dipertahankan (+null-guard / panggilUrl2).
- Kolom ekspor dibangun ulang ke header juli: SuratPersetujuanRawatInap (Keterangan Pembayaran), SuratPersetujuanPenundaanPelayanan,
  DlgCariPermintaanRadiologi. DlgPasien/DlgReg/DlgRawatJalan: kolom juli hanya ditambah di akhir -> indeks upstream tetap benar.

## Label versi rilis di menu bar (5 Des 2026, rilis_20261205b)
- `frmUtama.pasangLabelVersi()` (baru, dipanggil di akhir `terapkanTemaUtama()`, 1 baris `[juli]`): label abu-abu
  "Versi: rilis_XXXX" di menu bar sebelah "Tentang Program". Versi = nama folder tempat khanza.jar dijalankan
  (dipilih Aplikasi_baru.bat); jar di luar folder `rilis_` = "khanza.jar lama"; dari NetBeans/kelas = "dev".
  Tooltip: lokasi jar, waktu build (tanggal ubah jar), versi Java. Tanpa .form, tanpa SQL.

## Daftar Antrean Mobile JKN dari Surat Kontrol (7 Des 2026, masuk rilis_20261207)
- `src/bridging/AntreanMJKNSuratKontrol.java` (BARU, juli): meniru WS `ambilantrean` api-bpjsfktl (reg_periksa +
  referensi_mobilejkn_bpjs, no_reg ala `noRegPoli()`, 5 mnt/antrean), pra-cek VClaim (RencanaKontrol/noSuratKontrol),
  lalu POST /antrean/add (gagal -> statuskirim 'Belum', dikirim service pada hari H). Batal = pola WS `batalantrean`
  + `referensi_mobilejkn_bpjs_batal`. Hanya SEP rawat jalan, tgl rencana >= besok.
- `BPJSSuratKontrol.java` `[juli]`: menu klik-kanan Daftar/Batal Antrean Mobile JKN (dibuat di kode, `.form` tidak
  berubah), hak akses `bpjs_surat_kontrol`; Hapus surat & Ganti tgl/dokter/poli ditahan bila ada antrean aktif.
- `BPJSSuratKontrolCek.java` `[juli]`: `bolehUbahAntrean()` - tombol Perbaiki Data SIMRS/BPJS yang mengubah tgl
  rencana/dokter/poli minta antrean Mobile JKN aktif dibatalkan dulu (tgl terbit saja tidak ditahan).
- `koneksiDB.ANTREANMOBILEJKNSURATKONTROL()` `[juli]` (default "no").
- SQL: `migrasi_antrean_surat_kontrol_20261207.sql` (tabel log `referensi_mobilejkn_bpjs_sumber` + index nomorreferensi).
- Rancangan: `RANCANGAN_ADD_ANTREAN_SURAT_KONTROL.md`.
- 8 Des 2026 (belum rilis): anti dobel antar PC - `simpan()` memakai `GET_LOCK('antrean_sk_<no_surat>',10)` dan
  `simpanTerkunci()` mengulang cek antrean aktif + reg_periksa pasien/poli/dokter/tanggal di dalam transaksi,
  tepat sebelum insert. Tanpa SQL. Bentrok dengan booking HP di detik yang sama tetap dijaga BPJS (no. referensi ganda).
- 8 Des 2026 (belum rilis): `BPJSSuratKontrol` `[juli]` warna baris pasien yang sudah terdaftar Mobile JKN (mandiri via
  HP atau didaftarkan petugas): `pasangTandaMJKN()` (renderer turunan WarnaTable, warna `WarnaKhanza.MJKN` +
  `TEKS_ONLINE`, tooltip kode booking/asal/status, label keterangan di panelGlass10), `muatStatusMJKN()` dipanggil
  di akhir `tampil()` (1 query per 300 surat: referensi status Belum/Checkin dengan nomorreferensi = no surat ATAU
  norm + tanggalperiksa = tgl rencana; asal dari `referensi_mobilejkn_bpjs_sumber`, tanpa tabel itu tetap ditandai).
  Batal Antrean kini memuat ulang daftar. Kolom tabel tidak ditambah (indeks kolom lama aman). Tanpa SQL.
- 9 Des 2026 (belum rilis): `AntreanMJKNSuratKontrol` menerima juga **kontrol pasca rawat inap** (SEP jnspelayanan 1).
  Bukti MJKN: rawat jalan = kunjungan asal Checkin MJKN, lalu (keduanya) riwayat Checkin MJKN pasien 1 tahun terakhir;
  tidak ada = konfirmasi petugas. Cek VClaim menolak nomor SPRI (`jnsKontrol`=1). Konfirmasi menampilkan jenis kontrol.
- 9 Des 2026 (belum rilis): optimasi query `AntreanMJKNSuratKontrol` (reg_periksa tak punya index tgl_registrasi):
  max no_rawat = `no_rawat like 'yyyy/MM/dd/%'` (PK range), max nobooking = `nobooking like 'yyyyMMdd%'`, kuota &
  no_reg = awalan no_rawat + tgl_registrasi (`awalanRawat()`). Cek dobel per pasien tetap via index no_rkm_medis (tanpa
  awalan, agar registrasi yang tgl-nya beda dari awalan no_rawat tetap tertangkap). Hasil lama = baru di dev (8 tanggal).

## BB (berat badan) pasien di form resep (7 Des 2026, masuk rilis_20261207c)
- Metode baru `tampilBB()` `[juli]` di `inventory/DlgPeresepanDokter`, `DlgResepObat`, `DlgPermintaanResepPulang`,
  `DlgResepPulang`, `simrskhanza/DlgInputResepPulang`: ambil `berat` terakhir (bukan kosong/0) dari
  `pemeriksaan_ralan`/`pemeriksaan_ranap` (urutan sesuai status ralan/ranap, lalu yang lain), tempel ke `TPasien`
  sebagai " | BB: xx kg" / " | BB: belum diukur". Dipanggil di `setNoRm*` dan Enter di no rawat. Tanpa SQL, tanpa `.form`.
- BB HANYA tampilan (permintaan dokter saat meresepkan): `namaTanpaBB()` `[juli]` membuang akhiran BB untuk
  parameter `pasien` 6 cetakan `DlgResepObat` (Lembar Pemberian Obat, Label Daftar Obat, dll.), keterangan
  `Trackobat` di `DlgResepPulang`/`DlgInputResepPulang`, dan nama yang dioper ke `DlgInputResepPulang.setNoRm`.
- Penanda: komentar `// [juli]` di atas `tampilBB()`/`namaTanpaBB()` dan di SETIAP baris pemanggil
  (`tampilBB(); // [juli] ...`, `this.status=status; // [juli] ...`, `namaTanpaBB()` di cetak/Trackobat).
- Sinkron upstream: kelima file sengaja TIDAK dimasukkan `tools/zona-dilindungi.txt` (perbaikan resep dari upstream
  tetap ikut). Penambahan kita bersifat sisipan, jadi `git merge-file` biasanya OTOMATIS; `sinkron-upstream.php`
  kini menurunkan OTOMATIS menjadi KONFLIK bila jumlah `[juli]` hasil gabungan < file kita (7 Des 2026).
  Setelah sinkron/port manual: `grep -c "\[juli\]"` kelima file harus sama dengan sebelumnya; bila upstream
  mengganti `setNoRm`, pasang lagi `this.status=status;` + `tampilBB();` dan ganti `TPasien.getText()` pada
  `param.put("pasien",...)`/`Trackobat` dengan `namaTanpaBB()`.

## Unggah berkas faktur penerimaan tanpa webcam (9 Des 2026)
- `inventory/DlgCariPemesanan` (.java + .form): tombol `btnUnggahPhoto` (Unggah: JFileChooser JPG/PNG/PDF maks 5 MB,
  POST JSON ke `penerimaanapotek/pages/unggah.php` via `java.net.http`, header username/password hybrid) dan
  `btnBukaPhoto` (Buka berkas di aplikasi bawaan); `panggilPhoto()` menampilkan teks untuk berkas `.pdf`. Semua `// [juli]`.
- Server: `webapps/penerimaanapotek/pages/unggah.php` (auth header, jenis dari magic bytes, nama = no.faktur bersih,
  prepared statement, cek faktur ada di `pemesanan`) + `pages/upload/.htaccess` (tanpa eksekusi PHP). Paket: `paket_webapps_20261209/`.
- Tanpa SQL; `bukti_pemesanan.photo` tetap path relatif (data lama aman). Tombol Ambil (webcam) tidak diubah.

## Cari Penjualan: pesan bila aturan pakai kosong (9 Des 2026)
- `inventory/DlgCariPenjualan`: `infoAturanPakaiKosong(nota)` `[juli]` dipanggil di akhir `ppResepObat/1/2ActionPerformed`
  (Cetak Aturan Pakai Model 1/2/3). Bila `detailjual` dan `obat_racikan_jual` tak punya `aturan_pakai` terisi, tampil pesan
  (sebelumnya diam). Tanpa SQL, tanpa `.form`.

## Data Obat (resep ralan): ganti depo otomatis muat ulang stok (9 Des 2026)
- `inventory/DlgCariObat` `BtnGudangActionPerformed` -> `windowClosed` `[juli]`: bila kode depo berubah, panggil `tampilobat()`
  (cache `beriobatralan.iyem` dibangun ulang untuk depo baru: hanya barang `stok>0` di depo itu). Sebelumnya stok baru
  tampil setelah klik kanan "Tampilkan Semua Stok". Tanpa SQL/.form. `DlgCariObat2` dan form lain belum disentuh.
- `inventory/DlgCariObat2` (Data Obat ranap/IGD) `[juli]`: sama seperti `DlgCariObat`; ganti depo -> `tampil()` memuat ulang daftar & stok,
  KECUALI sudah ada jumlah terisi (tombol depo di form ini tidak diblokir; daftar dibiarkan, pakai "Tampilkan Semua Stok").
  `DlgInputResepPulang` sudah otomatis dari sananya; `DlgCariObat3` (retur pasien) dan `ApotekBPJSInputResepObat` tidak diubah (daftar tak bergantung depo).

## Periksa Lab: usulan tanda L/H otomatis + tawaran pelaporan nilai kritis (10 Des 2026, Tahap 1, belum rilis)
- Baru: `simrskhanza/PenandaHasilLab.java` -- `usulkan(hasil, rujukan)` -> "L"/"H"/null (parser konservatif: rentang
  `a - b`/`s/d`/`~`, `<`/`<=`/`>`/`>=`, koma desimal; format lain & hasil non-angka dilewati; angka gaya ribuan hanya
  dibandingkan bila hasil & rujukan sama gayanya) + dialog centang (tanda bisa diganti L/H/T). Uji parser 46/46.
- `simrskhanza/DlgPeriksaLaboratorium` `[juli]` (tanpa `.form`):
  - `BtnSimpanActionPerformed`: setelah validasi, `usulkanTandaHasil()` -- baris dicentang, hasil terisi, Keterangan kosong,
    di luar rujukan -> dialog "Tandai & Lanjut Simpan / Simpan Tanpa Tanda / Kembali" (Kembali = batal simpan).
  - `simpanlab()`: baris bertanda T disalin (`ambilBarisKritis`) sebelum `isReset()`; setelah `AutoComitTrue()`
    `tawarkanPelaporanKritis()` membuka form pelaporan (`PelaporanKritisLab.mintaIsian`, boleh Lapor Nanti) untuk T yang
    belum punya catatan; di luar transaksi hasil lab.
  - PERBAIKAN bug tombol "Nilai Kritis": kolom tabel bergeser satu (kolom 5 = Metode) -> id_template dibaca dari kolom 6
    (Keterangan) dan flag dari kolom 5 (Metode); baris dengan Keterangan kosong ditolak "belum punya nilai". Kini 7 / 6.
- `bridging/PelaporanKritisLab`: `adaCatatanManual(no_rawat, id_template, nilai)` (anti dobel dengan tombol Nilai Kritis).
- Tanpa SQL migrasi. Cek cakupan format rujukan: `tools/cek_format_nilai_rujukan_lab.sql` (SELECT saja).
- Belum: Tahap 2 = master batas kritis per pemeriksaan (usul T otomatis, perlu tabel baru); jalur Ganti hasil di
  `DlgCariPeriksaLab` belum diberi usulan; hasil GeuLIS tidak lewat jalur ini (flag dari LIS).

## Penjualan Obat Bebas: default PPN Obat 0 (10 Des 2026, belum rilis)
- `inventory/DlgPenjualan` `[juli]` (+ `.form`): isian `PersenppnObat` saat form dibuka "11" -> "0"; setelah Simpan juga
  selalu "0" (asli: "11" bila `set_nota.tampilkan_ppnobat_ralan`=Yes). Alasan: RS tidak memungut PPN jual bebas dan
  petugas sering lupa mengosongkan; setting `tampilkan_ppnobat_ralan` tak bisa dipakai (hanya dibaca setelah simpan,
  dan ikut mengatur PPN di nota ralan). PPN tetap bisa diketik manual. Tanpa SQL migrasi.
- Nota yang terlanjur tersimpan dengan PPN: hapus (Data Penjualan > klik kanan > Hapus Penjualan; Sudah Dibayar hanya
  Admin Utama) lalu input ulang.

## Data Penjualan: Bea Admin di panel Verifikasi + baris Bea Admin di nota (10 Des 2026, belum rilis)
- `inventory/DlgCariPenjualan` `[juli]` (+ `.form`): panel Verifikasi (`WindowGantiCaraBayar`, kini 630x110) diberi isian
  `BeaAdmin` (angka, default 0) di bawah Akun Bayar. `BtnSimpan4ActionPerformed` (nota Belum Dibayar saja):
  konfirmasi "tidak dapat diedit kembali" (Tidak = batal), lalu dalam transaksi verifikasi
  `update detailjual set tambahan+=, total+= ... order by kode_brng limit 1` (detailjual tak punya PK) dan
  `ttljual += beaadmin` -> jurnal (masuk akun Penjualan Obat), `tagihan_sadewa`, laporan keuangan & hapus/batal ikut
  karena semuanya memakai `sum(detailjual.total)`. Tanpa SQL migrasi; tidak ada akun jurnal terpisah.
- `webapps/billing/NotaApotek2.php` `[juli]` (nota verifikasi & Cetak Ulang Nota): baris obat = total - tambahan, baris
  "Bea Admin" = jumlah `detailjual.tambahan` (hanya bila > 0), Tagihan = obat saja; Total Bayar tetap.
  Catatan: kolom Tmb yang diisi manual di Input Penjualan juga terbaca sebagai "Bea Admin" di nota ini.
  `NotaApotek.php` (nota saat input, sebelum verifikasi) tidak diubah. Pasang ke webapps server (laragon) bersama jar.
- (10 Des, lanjutan) Kop nota apotek mengikuti kop report: file baru `webapps/billing/kop_nota_juli.php`
  (`kopNotaJuli()`: logo + `setting.nama_pt` besar di kiri, garis, identitas RS di kanan; teks di-escape).
  Dipakai `NotaApotek.php` dan `NotaApotek2.php` `[juli]` (query setting lama dihapus). Butuh kolom `setting.nama_pt`
  (sudah ada di dev & produksi sejak paket namapt 27 Nov). Ketiga file dipasang bersama ke webapps server.

## Klaim iDRG/INACBG: validasi SITB + inti form klaim baru Tahap A (10 Des 2026, belum rilis)
- `src/bridging/INACBGDataIDRG.java` `[juli]`: Validasi SITB ditolak bila SEP belum dikirim ke E-Klaim
  (belum ada `inacbg_klaim_baru`) dengan petunjuk "Grouper iDRG dulu"; galat E2004 menawarkan hapus catatan lokal
  SEP itu; pengingat SITB sebelum Grouping iDRG/INACBG untuk diagnosa A15–A19; galat E2066 saat grouping
  diterjemahkan jadi petunjuk SITB. Tanpa SQL migrasi.
- Paket baru `src/bridging/klaim/` (Tahap A rancangan `RANCANGAN_FORM_KLAIM_IDRG.md`, belum dipakai menu mana pun):
  `KlaimData`, `KlaimJson`, `KlaimLayanan`, `KlaimRepo`, `KlaimStatus`, `KlaimGalat`, `KlaimSetting`.
  Sintaks Java 8 (bisa dibagi ke RS lain), PreparedStatement, JSON lewat org.json. Tabel baru (§8) belum dibuat;
  kode otomatis melewati arsip/log/setting bila tabel belum ada. Diuji 49/49 (JSON identik form lama di 13
  skenario) + status 6/6 SEP di sikgitfeb (baca-saja).
- Tahap B (10 Des 2026): `KlaimMuat` (port `setDiagnosa` + helper: tarif billing/`tarif_data`, cara masuk, status
  pulang, tensi, APGAR, kehamilan, ICU/ventilator, TB, naik kelas dari SEP), `KlaimKode` (daftar pilihan),
  `KlaimIDRG` (form kode-saja: header + chip status, langkah 1–4, ringkasan kanan, Panel Respons, Langkah 1 Data
  klaim + saklar Otomatis/Aktif/Nonaktif per bagian, kunci hanya-baca setelah iDRG final, tombol "Buka form lama").
  `KlaimRepo` + `simpanTarif`/`bacaTambahan`/`simpanTambahan`/`ringkasanGrouping`. Beda disengaja dari form lama:
  klsrawat tak dikenal → kelas 3 + peringatan (lama AssertionError); DPJP ranap tanpa ", " di akhir; onset kontraksi
  wajib dipilih (lama kirim "-"); ventilator kosong = tgl masuk; naik kelas & eksekutif terdeteksi dari SEP.
  Belum didaftarkan di menu.
- Tahap C (10 Des 2026): Langkah 2–4. Baru: `KlaimKoding` (model koding: utama, urutan, multiplicity, aturan
  VALIDCODE/ACCPDX), `KlaimAlur` (alur tanpa GUI: grouping/top-up/final/edit ulang iDRG, SITB, import, grouping
  INACBG + special CMG, final INACBG + sinkron diagnosa SIMRS, final/edit klaim, kirim, cetak, cek status, encounter),
  `KlaimPanelKoding` (cari master `icd_idrg`/`icd_inacbg` + daftar terpilih). `KlaimRepo` + simpan/baca koding,
  hasil grouping, final, SITB, sinkron diagnosa; `KlaimSetting` + `sinkron_diagnosa_simrs` (bawaan 1 = perilaku lama).
  `KlaimGalat.tandaTidakValidInacbg`: CBG "GAGAL JANTUNG/GINJAL" sah (kata "gagal" hanya untuk iDRG, sama form lama).
  Beda disengaja: koding iDRG tersimpan sebagai draf saat grouping; Edit ulang INACBG tidak menghapus koding;
  special CMG lewat tombol "Terapkan"; hasil import: kode IM tak berlaku dilewati + peringatan; cetak membuka PDF
  sementara. Uji (pengirim E-Klaim tiruan, transaksi rollback di sikgitfeb) 47/47. Belum menu, belum uji E-Klaim nyata.
- Tahap D (10 Des 2026): `migrasi_klaim_idrg_baru_20261210.sql` (root) — 6 tabel baru `idrg_klaim_tambahan`,
  `idrg_klaim_persalinan`, `inacbg_validasi_sitb`, `idrg_klaim_log`, `idrg_klaim_arsip`, `idrg_klaim_setting` + 12 kunci
  bawaan (INSERT IGNORE). Hanya CREATE IF NOT EXISTS, tanpa ALTER/DROP tabel lama, aman diulang. Tabel ber-FK ke
  `bridging_sep` latin1; arsip & log utf8mb4 (tidak di-join). Sudah dijalankan di sikgitfeb (2x, idempoten);
  **produksi belum**. Uji ulang dengan tabel terpasang: alur 54/54, JSON 49/49, KlaimMuat 16/16, sisa data uji 0.
- Tahap E (10 Des 2026): menu "IDRG" lewat satu pintu `bridging.klaim.KlaimPembuka.buka(...)` — `DlgKasirRalan.java:14941`
  dan `DlgKamarInap.java:12602` (`// [juli]`, menggantikan 5 baris `new INACBGDataIDRG`). Pilihan form dari
  `idrg_klaim_setting.form_baru_aktif`: 0 = lama (bawaan / migrasi belum jalan / galat), 1 = baru, 2 = tanya tiap buka.
  Cek coder & SEP di pemanggil tidak diubah. Form baru: ukuran baku Khanza `aturUkuran(internalFrame1)` (selebar
  panel pemanggil, min 1000x560); tombol aksi pindah ke bar bawah dan mengikuti langkah (kiri) + Muat ulang/Respons/
  Form lama/Keluar (kanan); baris SITB+hasil iDRG dan CMG dipadatkan; baris peringatan kosong disembunyikan.
- Saran koding iDRG (10 Des 2026): `KlaimSaran` + `KlaimRepo.turunanIcd`; tabel kiri panel koding Langkah 2 menampilkan
  saran saat kotak cari kosong (tombol "Saran"), kolom Sumber: Dx/Px dokter, Resume rajal/ranap, Riwayat klaim
  12 bulan (diagnosa). Kode tidak ada/tidak berlaku di ICD-10/9 IM (mis. K01.1, A09, O80, A00) diganti usulan kode
  turunan yang berlaku. Hanya saran — tidak ada yang ditambahkan otomatis selain isian awal lama dari SIMRS. Uji 28/28.
- Cari kode langsung saat mengetik (10 Des 2026): `KlaimPanelKoding` jeda 300 ms, min 2 karakter, fokus tetap di
  kotak cari, tanpa auto-tambah (Enter tetap: pindah ke hasil / hasil tunggal langsung ditambah). `KlaimRepo.cariIcd`:
  kode cocok awalan di atas; kode tanpa titik dikenali (I110 → I11.0, 8872 → 88.72). Deskripsi master berbahasa
  Inggris (icd_idrg, penyakit, icd9) — cari nama pakai istilah Inggris.
- Tombol "Sinkron E-Klaim" (dulu "Cek status di E-Klaim", hanya di Langkah 4 yang terkunci sampai INACBG final)
  dipindah ke bar kanan bawah: tampil di semua langkah bila klaim sudah terdaftar di E-Klaim (11 Des 2026).
- Panel ringkasan kanan diperkaya (11 Des 2026): cost weight iDRG (arsip respons grouper terakhir), top-up iDRG
  (`idrg_topup`), rincian tarif INACBG = dasar + special CMG (`inacbg_grouping_stage2`), tambahan naik kelas
  (final: `inacbg_selisihbayar`, belum final: `add_payment_amt` arsip grouping). `KlaimRepo.bacaTopup`,
  `responsGrouperTerakhir` (butuh `idrg_klaim_arsip`; tanpa migrasi cost weight tidak tampil). Panel kini bisa digulir.
- Langkah 1 "Bagian khusus" dirapikan (11 Des 2026): kolom label rata kanan sejajar combo saklar, ICU/ventilator,
  APGAR (kepala kolom A-P-G-A-R), persalinan, naik kelas dipecah per baris.
- Penanganan galat E-Klaim (11 Des 2026): `KlaimLayanan.galatPanggil` menggolongkan KONEKSI/TIMEOUT/KUNCI/HTTP/RESPON
  (+ arti & saran di `KlaimGalat`); batas tunggu 90 dtk lewat turunan `ApiINACBG` di `pengirimEklaim` (ApiINACBG
  bawaan TIDAK diubah, form lama tetap tanpa batas); pesan gagal menyebut langkah ("Gagal saat: …"); `aksi()` menolak
  klik ganda selama permintaan berjalan. Uji tiruan 189/189 (data lokal tak berubah bila gagal di tengah alur).
- Tombol "Riwayat Perawatan" di bar kanan bawah form klaim (11 Des 2026): `RMRiwayatPerawatan` non-modal satu
  jendela (pola DlgKasirRalan), hak akses `resume_pasien`, ikut ditutup saat form klaim ditutup.
- Rangkuman & Analisa Koding Tahap 1 (11 Des 2026, tanpa migrasi): `KlaimRangkuman` (rangkuman CPPT/resume/tindakan/
  operasi/lab abnormal/radiologi/obat/kamar + analisa kategori Koding/Dokumen/Mutu; aturan Mutu/Dokumen dari
  `referensi_akreditasi/RINGKASAN_AKREDITASI.md`: MRMIK, PAP 1.2, PAB, INM 4/8, PROGNAS TB, reaksi transfusi),
  `KlaimDialogRangkuman` (jendela non-modal kanan, tombol "Rangkuman & Analisa" di bar Langkah 2/3, hak `resume_pasien`).
  Saran prosedur bertambah: aturan kata kunci nama tindakan → ICD-9-CM (±40 aturan) + riwayat koding RS (tindakan sama,
  1 tahun, ≥2 kunjungan & ≥50%) lewat `KlaimSaran.saran(..., KlaimData)`. Hanya saran; uji 79/79 (sikgitfeb, rollback).
  Tahap 2 (belum): tabel mapping tindakan → ICD-9 dikelola koder (butuh migrasi).
- Koding iDRG dari SJP (11 Des 2026, tanpa migrasi): sumber utama = `data_sjp` (Surat Jaminan Pelayanan, diisi dokter
  dengan kode IDRG; sama dengan centang "Ambil data IDRG" form lama). `KlaimRepo.kodingSjp` / `kodingAwal` (SJP bila
  terisi untuk sisi itu, selain itu `diagnosa_pasien`/`prosedur_pasien`); isian awal Langkah 2 dan tombol panel
  "Ambil dari SJP" (dulu "Ambil dari SIMRS") memakainya; Saran menampilkan sumber "SJP (utama)"/"SJP" paling atas.
- Tombol "Ambil kode dokter" (bar Langkah 2): menambahkan sekaligus kode SJP + diagnosa/prosedur dokter + resume yang
  berlaku di iDRG (utama SJP/dokter jadi utama bila daftar kosong); kode tak berlaku dilaporkan, penggantinya di Saran.
- Tombol "Proses cepat" (bar Langkah 2/3): `KlaimAlur.prosesCepat` = Simpan data & Grouping iDRG → Final iDRG → Import →
  Grouping INACBG; TIDAK PERNAH final INACBG/final klaim/kirim. Berhenti pada pilihan top-up (dialog lalu lanjut
  otomatis tanpa grouping ulang), hasil tidak valid, TB tanpa SITB valid, import kosong, atau galat. Konfirmasi awal
  memuat peringatan penting Rangkuman & Analisa. Uji tiruan 31/31 (sikgitfeb, rollback).
- Daftar Kerja Klaim iDRG (`KlaimDaftarKerja`, baru): kunjungan ber-SEP per tanggal SEP/pulang, saring rawat/status/
  cari, kolom SJP, status klaim berwarna (S0–S5, tidak valid, terkirim dari `idrg_klaim_log`/arsip), catatan analisa
  (di latar). Klik ganda/Enter buka form klaim; setelah ditutup baris diperbarui & pindah ke berikutnya. Hanya baca.
  Menu: `frmUtama` tombol "Daftar Kerja Klaim iDRG" dibuat di kode (`btnKlaimDaftarKerja()`, bukan initComponents),
  ditambahkan di 3 blok `inacbg_klaim_baru_manual2` (kategori, semua menu, pencarian) — baris bertanda `// [juli]`.
- 11 Des 2026 (belum rilis): notifikasi "Encounter SatuSehat belum ada" dimatikan SEMENTARA (`KlaimAlur.finalIdrg` melewati
  `PESAN_TANPA_ENCOUNTER`; konfirmasi Final klaim tanpa baris Perhatian). Status di panel form tetap tampil.
- 11 Des 2026 (belum rilis): Daftar Kerja — kirim online dari daftar (hanya user ber-NIK coder):
  - **Kirim terpilih**: baris boleh dipilih banyak (Ctrl/Shift, Ctrl+A); hanya status "Klaim final · belum terkirim"
    yang dikirim via `send_claim_individual` satu per satu, berhenti bila KONEKSI/TIMEOUT/KUNCI/HTTP; ringkasan gagal.
  - **Kirim kolektif**: `send_claim` (manual WS 5.10.7 no. 22; `KlaimJson.sendClaim`, `KlaimAlur.kirimKolektif`), pilih
    rentang (maks 31 hari), jenis rawat 1/2/3, dasar tanggal pulang/grouping; konfirmasi bahwa SEMUA klaim final di
    E-Klaim pada rentang itu ikut terkirim. Tabel hasil per SEP (kemkes/bpjs sent/unsent).
  - Jejak: `idrg_klaim_log` aksi "Kirim online" rincian "OK" (SEP kemkes=sent / individual sukses) → status terkirim
    di daftar; ringkasan kolektif aksi "Kirim kolektif" (no_sep kosong). Request/response tetap di `idrg_klaim_arsip`.
    Tanpa SQL baru. Uji pengirim tiruan 10/10 di sikgitfeb (rollback).
- 11 Des 2026 (belum rilis): tanda koneksi server E-Klaim `KlaimIndikatorServer` (baru) di bar bawah Daftar Kerja (kiri) dan
  form klaim (sebelum Riwayat): bulatan hijau/merah/abu + teks, cek soket TCP host:port `WSEKLAIM` lewat
  `ApiINACBG.isServerReachable()` (tanpa kirim data/kunci) tiap 30 dtk selama form terbuka; klik = periksa ulang.
- Tabel Cari/Saran panel koding (11 Des 2026): lebar kolom mengikuti teks terpanjang dan muncul scroll ke samping bila
  lebih lebar dari panel (`KlaimPanelKoding.lebarIkutIsi`); tooltip sel tetap menampilkan teks utuh.
- Kolom saran "Sumber" diganti "Alasan disarankan" berbahasa awam (`KlaimSaran.labelMudah`/`penjelasan`): mis.
  "Pengganti K01.1 (tidak berlaku di iDRG) ← diagnosa utama dokter" (baris oranye), "SJP dokter (diagnosa utama)",
  "pernah diklaim 3x (1 tahun terakhir)"; tooltip berisi penjelasan lengkap. Kode keterangan internal tidak berubah.
- Daftar Kerja: Kirim terpilih memakai kolom centang "Kirim" di depan baris (bukan Ctrl/Shift + klik). Centang hanya
  muncul/bisa diklik untuk "Klaim final · belum terkirim"; kotak "Centang semua yang siap kirim"; tombol menampilkan
  jumlah ("Kirim terpilih (n)"). Klik ganda pada kolom centang tidak membuka form. Uji 10/10 (tanpa mengirim).
- Tarif klaim dari billing (11 Des 2026, dimulai Gemini, dilengkapi Claude): `KlaimMuat.analisaTarifBilling` memetakan
  SEMUA baris `billing` ke 18 komponen E-Klaim (form lama hanya menghitung item bertag (PNB)/(KSL)/..., padahal di RS kita
  tak ada tarif bertag → tindakan dokter/perawat tidak terhitung). Urutan: tag eksplisit → status (Operasi/Laborat/
  Radiologi/Obat/Kamar/Registrasi/Service/Administrasi; Ttl*/Potongan/selisih diabaikan) → kata kunci: rehab, tenaga ahli,
  darah, penunjang (EKG/Echo…), sewa alat, oksigen=BMHP, prosedur jelas, keperawatan (rawat luka/aff hecting/oleh perawat),
  konsultasi (konsul/visite/periksa); sisa tindakan dokter = non bedah, sisa paramedis = keperawatan. Obat berakhiran
  "(ALKES HABIS PAKAI)" = BMHP, "(ALKES NON HABIS PAKAI)"/lensa/stent/implan = Alkes. Dipakai otomatis bila `tarif_data`
  kosong + tombol "Analisa dari Billing" (konfirmasi bila isian sudah ada). Uji 38/38 kasus + 18/18 kunjungan sikgitfeb.
- Generate Berkas Klaim dari klaim baru: `KlaimPembuka.bukaBerkasKlaim()` membuka `rekammedis.GenerateBerkasKlaim`
  (tidak diubah; sama dengan menu klik kanan Kasir/Kamar Inap, hak simpan tetap dari isCek()). Dipakai oleh tombol
  "Berkas Klaim" + Lainnya > "Generate Berkas Klaim" di form klaim, dan menu klik kanan baris Daftar Kerja
  (Buka klaim / Generate Berkas Klaim). Tanpa migrasi.
- Daftar Kerja: tanda pasien meninggal seperti Kasir Ralan (`WarnaKhanza.tandaiMeninggal`: abu-abu + tebal, tooltip sumber),
  hitungan "Meninggal n" di ringkasan. Sumber: reg_periksa.stts='Meninggal', kamar_inap.stts_pulang='Meninggal', atau
  pasien_mati.tanggal di rentang kunjungan (tgl SEP s.d. tgl pulang; ralan tanpa tgl pulang = hari SEP). Tanpa migrasi.
- Daftar Kerja: kolom "Tgl Masuk" (reg_periksa.tgl_registrasi = tgl_masuk yang dikirim ke E-Klaim) sebelum Tgl SEP, dan
  pilihan filter "Tanggal masuk" (urut tgl+jam registrasi). Indeks kolom tabel bergeser +1. Tanpa migrasi.
- Analisa dari Billing interaktif: tombol di Langkah 1 kini membuka `KlaimDialogBilling` (modal): daftar item billing satu
  kunjungan, tiap item diarahkan otomatis ke 1 dari 18 komponen tarif (`KlaimMuat.klasifikasiItemBilling`, tidak diubah) dan
  bisa diganti lewat combo "Masuk ke komponen" atau diabaikan. Oranye = perkiraan kata kunci, biru = diubah petugas; panel
  kanan membandingkan hasil dengan isian form. Isian tarif baru terisi setelah "Terapkan ke Tarif" (tersimpan setelah
  Simpan data klaim). Pilihan koreksi belum disimpan (tidak ada tabel baru). Tanpa migrasi.
- KlaimDialogBilling dirombak (lebih mudah dipakai): pil warna per komponen (klik sekali / Enter / klik kanan membuka menu
  pilihan; pilih banyak baris lalu "Pindahkan ke…"), penanda status per baris (otomatis/perlu dicek/diubah/diabaikan),
  filter Semua/Perlu dicek/Diubah + pencarian, "Setujui tebakan", panel hasil dengan batang proporsional + selisih terhadap
  isian form, peringatan bila Terapkan masih ada tebakan belum dicek. Tetap hanya-baca & tanpa migrasi.
- Koding iDRG — kunjungan kontrol (Z09.x), dari analisa data produksi (hanya baca, 3.461 klaim final 2026):
  rajal dengan surat kontrol BPJS (bridging_sep.noskdp) dikode koder Z09.x sebagai utama pada 98% kasus — Z09.0 bila
  kunjungan asal (SEP penerbit surat kontrol) ada operasi/prosedur bedah ICD-9-CM 01–86, selain itu Z09.8; tanpa surat
  kontrol 99% bukan Z09. Diterapkan: `KlaimRepo.kunjunganKontrol/terapkanKontrol` (isian awal Langkah 2: Z09.x utama,
  dx dokter jadi sekunder), `KlaimSaran` (saran "kunjungan kontrol" paling atas), "Ambil kode dokter" menjadikan Z09.x
  utama, `KlaimRangkuman` (bagian "Kunjungan" + peringatan utama bukan Z09 / Z09 tanpa sekunder / Z09 tanpa surat
  kontrol). Akurasi utama isian awal: 84,5% → 96,9% (rajal 70,6% → 97,5%, ranap tetap ±96%). Tanpa migrasi.
- Tombol "Ambil kode dokter" diganti label menjadi "Ambil kode SJP" (permintaan user 12 Des; perilaku sama).
- 12 Des — Saran koding iDRG dari indikasi klinis kunjungan ini (diukur di produksi, hanya baca):
  - BARU `KlaimIndikasi` (21 pasangan istilah penilaian CPPT → ICD-10, tepat 60–94%, ditambang & diverifikasi dari
    3.512 klaim final). Di `KlaimSaran`: kode SJP yang disebut CPPT diberi "didukung CPPT"; kode CPPT yang belum di SJP
    tampil sebagai "konfirmasi ke dokter" (tidak ikut "Ambil kode SJP").
  - Riwayat klaim tidak lagi memunculkan kode baru (yang di luar SJP dipakai koder 3 dari 1.914 = 0,2%); hanya klaim
    SEBELUM kunjungan ini, sebagai keterangan pada kode yang sudah disarankan.
  - Urutan saran menurut kaidah koding (`KlaimSaran.urutkanKaidah`): kontrol Z09 → utama dokter → sekunder
    terdokumentasi → indikasi CPPT → gejala R (bila ada diagnosa pasti) → tidak boleh utama (accpdx N/asterisk/V–Y/Z37).
- 12 Des — Analisa dari Billing: `KlaimMuat.klasifikasiItemBilling` jasa dokter yang tak dikenal → Konsultasi (dulu
  Prosedur non bedah; pola tarif_data produksi), registrasi/administrasi/service jadi "perlu dicek". `KlaimDialogBilling`
  dirombak: label status kata (PASTI/CEK/DIUBAH/DISETUJUI/ABAIKAN), kolom Alasan tebakan, panduan 3 langkah, panel
  kanan "Di form → Sesudah → Perubahan" tanpa batang, ringkasan total dalam kalimat.
- 12 Des — Menu Lainnya: "Generate Berkas Klaim" dihapus (dobel dengan tombol Berkas Klaim).
- 12 Des sore — Analisa dari Billing BELAJAR dari koreksi petugas: BARU `KlaimBelajarBilling` + tabel
  `idrg_billing_belajar` (migrasi_klaim_belajar_billing_20261212.sql, CREATE IF NOT EXISTS, latin1, tanpa data pasien).
  Saat "Terapkan ke Tarif" oleh petugas koder, item yang diubah / tebakannya disetujui disimpan (nama tarif + jenis →
  komponen). Kunjungan berikutnya item itu otomatis memakai koreksi terakhir (label DIINGAT, tidak perlu dicek); juga
  dipakai `KlaimMuat.analisaTarifBilling` (isian tarif otomatis). Tanpa migrasi → fitur diam. Panel kanan "Perubahan
  isian tarif" dibuang (permintaan user), total tarif tetap di bar bawah.

## 12 Des 2026 — DlgUser: perbaikan "Copy Hak Akses"

| File | Perubahan |
|---|---|
| `src/setting/DlgUser.java` | Blok salin hak akses mode Replace (±1.260 baris `tbUser.getValueAt(barisdicopy,N)`) & Merge diganti method `salinHakAkses(sumber,tujuan,gabung)` — `// [juli]` |

- Akar masalah lama: (1) sumber diingat sebagai NOMOR BARIS; setelah cari user tujuan lewat Key Word tabel dimuat
  ulang → baris itu jadi user lain (salah sumber) atau tidak ada (galat ditelan diam-diam, tanpa pesan);
  (2) indeks kolom Replace bergeser: 39 kolom (indeks 1081–1119) salin ke kolom yang salah, 2 kolom
  (`surat_persetujuan_naik_kelas_rawat_inap`, `surat_penetapan_dpjp`) tidak pernah tersalin; (3) klik kanan tidak memilih
  baris → yang disalin user yang terpilih sebelumnya; (4) target `WHERE` memakai field `i` yang juga diubah SwingWorker
  `tampil()`; (5) pesan "berhasil" tetap muncul walau gagal.
- Sekarang: sumber & tujuan = `id_user`; salin langsung di DB (`update user t join user s ... set t.kol=s.kol`), daftar
  kolom dari metadata tabel `user` (kolom hak akses baru dari upstream otomatis ikut — TIDAK perlu lagi menambah baris
  di blok "salin" saat port). Merge = `if(s.kol='true','true',t.kol)`. id_user/password tidak disentuh.
  Klik kanan ikut memilih baris; hanya klik kiri yang memicu tujuan; dialog menampilkan Dari/Ke. Tanpa migrasi.
- Catatan: yang disalin hak akses tersimpan di DB (centang di grid yang belum disimpan tidak ikut).
- Tambahan 12 Des sore: tabel `user` ber-engine **MyISAM** (tanpa transaksi/rollback). Sebelum menyalin, hak akses
  tujuan dipotret (`bacaHakAkses`); dialog hasil menampilkan jumlah hak akses yang berubah + tombol
  "Batalkan perubahan" → `kembalikanHakAkses` (update berparameter dari potret). Potret hanya di memori selama dialog.

## 14 Des 2026 — Daftar Kerja Klaim iDRG: tombol Buka SJP + kolom No. Kartu
- File: `src/bridging/klaim/KlaimDaftarKerja.java` (form baru juli, bukan bawaan master). Tanpa migrasi.
- Tombol **Buka SJP** (bar bawah) + menu klik kanan "Buka SJP (isi / ubah)": membuka `rekammedis.DlgDataSjp`
  untuk no_rawat terpilih (`isCek()` + `setNoRm(no_rawat, hari ini)`); hak simpan tetap dari form SJP
  (`resume_pasien`). Setelah form SJP ditutup, baris dibaca ulang (kolom SJP & catatan analisa diperbarui).
- Kolom **No. Kartu** (bridging_sep.no_kartu) di sebelah No. RM; kotak Cari juga mencari No. Kartu.
  Indeks kolom SJP/Status/Catatan bergeser +1 (renderer ikut disesuaikan).

## 14 Des 2026 — Klaim iDRG: belajar pola koder RS dari klaim final produksi
- Analisa HANYA-BACA produksi (sesi READ ONLY, keluaran agregat) atas 3.976 klaim iDRG final Sep 2025–Okt 2026
  (harness scratchpad `eval/EvalBelajar.java`, `EvalPola.java`). Temuan: koder mengkode dari SJP — utama = SJP 84%
  (+13,5% diganti Z09 kontrol, sudah diatur), prosedur SJP dipakai 99,5%, tambahan di luar SJP ~0,05 prosedur/klaim
  sejak Des 2025. Tindakan dr/pr hampir tak diinput & flag L/H lab kosong di produksi → tak bisa jadi sumber.
- BARU `src/bridging/klaim/KlaimPola.java`: 234 aturan (40 diagnosa, 194 prosedur) fitur→kode (obat/BHP, jenis lab, radiologi, paket operasi,
  kata penilaian CPPT; presisi ≥0,8, ≥20 klaim) + 6 KOREKSI (kode SJP yang konsisten dibuang koder: M47.86, K05.29→K05.6,
  G89.18, R10.48, K01.17, R02). Diagnosa dari obat/BHP/lab untuk A40–A41/J96/J18/R57 dan Z09 tidak dimuat.
  Uji pada klaim tanpa SJP (tak ikut latih): diagnosa presisi 80,7%, prosedur 72,9%.
- `KlaimSaran`: pola hanya MENAMBAH kode bila SJP sisi itu kosong; bila SJP ada hanya menguatkan ("pola koder RS …").
  Kode SJP berstatus koreksi diberi label PERHATIAN dan diurutkan ke bawah. "Ambil kode SJP" tidak mengambil kode pola.
- `KlaimRangkuman.analisa`: info "Kode X biasanya dibuang koder RS (n dari m klaim)…". Tanpa migrasi.
- Belajar ulang: jalankan EvalBelajar … `tulis <file.tsv>` di produksi (hanya-baca), lalu ganti blok DATA KlaimPola.


## 14 Des 2026 — Port upstream sebagian 3288c0a57 → cb98efd88 (TANPA PCRA/ICRA) — rilis_20261214b, DIPASANG produksi 14 Des
- Diambil 3 hal dari 5 komit "Suah fix, CRA" (5–6 Des): (1) escape JSON cache `.iyem` (139 file: billing, dapur, cari obat,
  akun, dll.), (2) kop RS (nama/alamat/kontak dari setting) di dalam isi ekspor HTML ±865 form, (3) SATUSEHAT Composition RME
  untuk Psikologi, Psikologi Klinis, Medis IGD, Bayi Baru Lahir, Terapi Okupasi, Terapi Wicara, Medis Gawat Darurat Psikiatri.
- DITUNDA (sengaja tidak diambil): seluruh `src/pcraicra/**`, report PCRA, `cache/**`, ikon konstruksi, `frmUtama`,
  `akses`/`DlgUser`/`DlgUpdateUser` (hak akses PCRA), dan tabel PCRA `*_konstruksi`/`*_infeksi`. Alasan: upstream
  masih "Belum fix, PCRA" dan mengganti nama tabel `pcra_icra_monitoring` → `_infeksi` (lihat
  tools/laporan/ANALISA_UPSTREAM_20261214.md). Ambil sekaligus setelah upstream menulis "Sudah fix".
- Cara: tools/sinkron-upstream.php `--baru=cb98efd88 --terapkan` dengan zona-dilindungi DITAMBAH SEMENTARA (pola di atas),
  lalu zona-dilindungi.txt dikembalikan. 963 file diterapkan; cadangan file lama: tools/laporan/cadangan-20261214-115431/.
  Ref cadangan git: refs/cadangan/sebelum_port_20261214.
- `[juli]` utuh: 257 penanda sebelum = 257 sesudah. KONFLIK: src/laporan/DlgKunjunganRanap.java TIDAK diubah
  (BtnPrint juli dipertahankan, sesuai catatan 4 Des; kop upstream hanya pindah posisi).
- DIHAPUS upstream (6 SQL lama sql_satusehat/alter_penilaian_awal_keperawatan_*) tidak dihapus di juli.
- Migrasi: `update_port_upstream_20261214.sql` (ALTER ADD COLUMN IF NOT EXISTS, 140 kolom id_* di 7 tabel; tanpa DROP,
  tanpa tabel/kolom user PCRA) — no.28 di tools/cek_migrasi_produksi.sql (ditambah juga no.26–27 klaim).
- BASE_UPSTREAM.txt BELUM dimajukan (tetap 3288c0a57) karena PCRA belum diambil; sinkron berikutnya tetap dari 3288c0a57.