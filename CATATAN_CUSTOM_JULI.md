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

Catatan: Khanza menulis ulang `database.xml` saat pengaturan disimpan lewat aplikasi, property SSRME yang ditambah manual bisa hilang; semuanya punya nilai bawaan jadi tidak wajib diisi.

## Kredensial MWL/Orthanc tanpa nilai bawaan di kode (16 Nov 2026)

| File | Keterangan |
|---|---|
| `src/permintaan/DlgCariPermintaanRadiologi.java` | blok `[juli]`: username/password MWL hanya dari setting (`MWLAPIUSERNAME`/`MWLAPIPASSWORD`); fallback akun bawaan di kode dihapus. URL bawaan `http://localhost:5000` tetap. |
| `src/fungsi/koneksiDB.java` (tidak dilacak git) | `USERAPIORTHANC`, `PASSAPIORTHANC`, `MWLAPIUSERNAME`, `MWLAPIPASSWORD`: `catch` kini mengembalikan `""`, bukan akun bawaan. `USER/PASSAPIORTHANC` tidak dipanggil di mana pun. |

Produksi (`databasesrv2.xml`) sudah berisi ketiga kunci MWL terenkripsi, jadi perilaku tidak berubah. Belum masuk `rilis_20261116` (ikut build berikutnya). Disarankan mengganti password akun MWL/Orthanc karena nilai bawaan lama pernah tertulis di kode.
