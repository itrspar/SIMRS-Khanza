---
name: khanza-ui
description: Pola baku membangun & mengubah tampilan SIMRS Khanza juli (Java Swing + NetBeans .form + widget.* + TemaKhanza). Pakai setiap kali membuat form/dialog/menu baru, menambah tombol/kolom/tabel/isian di form yang ada, membuat form rekam medis (RM*) atau master data (Dlg*), mendaftarkan menu di frmUtama atau menu klik-kanan DlgKasirRalan/DlgKamarInap/DlgIGD/DlgRawatInap, atau menambah hak akses user baru.
---

# Membangun UI SIMRS Khanza (juli)

Baca dulu `CLAUDE.md` proyek (aturan keras) dan bagian terkait di `CATATAN_CUSTOM_JULI.md`.
Contoh rujukan yang bersih dan kecil:
- Master data sederhana: `src/inventory/DlgAturanPakai.java` (+ `.form`)
- Form rekam medis per kunjungan: `src/rekammedis/RMPenilaianDerajatDehidrasi.java` (+ `.form`)
- Form juli kode-saja (tanpa .form): `src/rekammedis/LembarJadwalObat.java`

## 1. Pilih jenis form
| Kebutuhan | Pola | Kelas dasar |
|---|---|---|
| Master data (kode/nama) | `Dlg<Nama>` di paket modul (`inventory`, `setting`, `keuangan`, …) | `javax.swing.JDialog` |
| Isian pasien per no_rawat | `RM<Nama>` di `src/rekammedis/` | `javax.swing.JDialog` |
| Pencarian/pemilih data | `Dlg Cari<Nama>` — klik ganda / Spasi = pilih lalu `dispose()`, sediakan `getTable()` | `javax.swing.JDialog` |

Kerangka bawaan: `widget.InternalFrame` (BorderLayout) berisi
- `PAGE_START`/atas: panel isian `widget.panelisi` dengan `setLayout(null)` + `setBounds(x,y,w,23)`
  (RM: `PanelInput` + `FormInput` + `ChkInput` untuk lipat/buka, ukur ulang di `isForm()`),
- `CENTER`: `widget.ScrollPane` + `widget.Table`,
- `PAGE_END`: `widget.panelisi` FlowLayout LEFT (5,9): Key Word `TCari` 250px, `BtnCari`, `BtnAll`,
  `BtnSimpan`, `BtnBatal`, `BtnHapus`, (`BtnEdit`, `BtnPrint`), label Record + `LCount`, `BtnKeluar`.
- Judul: `TitledBorder` `"::[ Judul Form ]::"`, Tahoma 11, warna teks `new Color(50,50,50)`.

## 2. Widget & tema — wajib
- Pakai komponen `widget.*` (Button, TextBox, TextArea, ComboBox, Label, Table, Tanggal, CekBox,
  RadioButton, ScrollPane, panelisi, InternalFrame, ButtonBig untuk ikon menu utama). Jangan
  `javax.swing.JButton/JTextField` mentah di form baru.
- Tinggi isian/tombol **23 px**, huruf Tahoma 11. Tombol ikon 28×23, ikon `/picture/*.png`
  (Simpan save-16x16, Batal Cancel-2-16x16, Hapus stop_f2, Ganti inventaris, Cetak b_print,
  Keluar exit, Cari accept, Semua Search-16x16).
- Mnemonic & tooltip tetap: Simpan `S`, Batal `B`, Hapus `H`, Ganti `G`, Cetak `T`, Keluar `K`,
  Cari `1`, Semua `2` — tooltip `"Alt+X"`.
- Warna hanya dari `widget.TemaKhanza` (`AKSEN #2E6FA0`, `ZEBRA`, `TEKS`, `BIRU_MUDA`,
  `GARIS_BIRU`, `TOMBOL_*`). Jangan hardcode warna baru; jangan panggil
  `UIManager.setLookAndFeel` (tema dipasang sekali lewat `TemaKhanza.pasang()`).
- Tabel: `setDefaultRenderer(Object.class, new WarnaTable())`, `AUTO_RESIZE_OFF`, lebar kolom
  diatur di loop `TableColumn`, model `DefaultTableModel` dengan `isCellEditable` → false
  (kecuali kolom centang Boolean).
- Batasi panjang input sesuai kolom DB: `X.setDocument(new batasInput((int)N).getKata(X))`.

## 3. Perilaku baku
- Navigasi keyboard: `Valid.pindah(evt, sebelum, sesudah)` di setiap `KeyPressed`; Spasi pada
  tombol = jalankan aksi; Enter di `TCari` = cari; PageUp/PageDown pindah fokus.
- Muat data di latar: pola `runBackground(() -> tampil())` dengan `ExecutorService`
  single-thread + flag `ceksukses` + kursor WAIT, dan `dispose()` memanggil
  `executor.shutdownNow()` (salin dari contoh). Cari cepat: `koneksiDB.CARICEPAT()`.
- Metode publik standar: `emptTeks()`, `isCek()` (aktif/nonaktif tombol dari `akses`),
  `setNoRm(String norawat, Date tgl)` untuk form RM, `getTable()` untuk form pemilih.
- RM: `isRawat()` mengisi identitas dari `reg_periksa`+`pasien`; dokter/petugas login dikunci
  bila `akses.getjml2()>=1`; hormati `TANGGALMUNDUR` (tanggal tak bisa diubah kecuali Admin Utama).
- Validasi isian kosong: `Valid.textKosong(komponen, "Nama Isian")`.
- Pesan ke user Bahasa Indonesia, sopan, jujur bila gagal (jangan "berhasil" kalau gagal).

## 4. Database — aman
- Query baru **wajib** `PreparedStatement` / `Sequel.menyimpantf(tabel, "?,?,…", "Data", n, new String[]{…})`,
  `Sequel.mengedittf(tabel, acuan, "kol=?,…", n, new String[]{…})` (versi berparameter, `src/fungsi/sekuel.java`). Jangan sambung string input user ke SQL.
- Tutup `rs`/`ps` di `finally`. Log error `System.out.println("Notif : "+e)` tanpa data pasien/token.
- Tabel baru: file `migrasi_<fitur>.sql` di root repo (FK ke `reg_periksa(no_rawat)` ON DELETE
  CASCADE untuk form RM, ke `dokter`/`petugas` untuk pengisi). Charset ikuti tabel induk.

## 5. Mendaftarkan form baru (urutan lengkap)
1. **Hak akses** `nama_akses` (snake_case):
   - `migrasi_<fitur>.sql`: `ALTER TABLE user ADD COLUMN nama_akses enum('true','false') DEFAULT 'false';`
   - `src/fungsi/akses.java`: deklarasi `nama_akses=false`, set `true` di blok Admin Utama,
     `rs2.getBoolean("nama_akses")` di blok user biasa, reset `false` di blok logout, getter
     `public static boolean getnama_akses()`. (Ikuti satu entri yang ada, mis.
     `penilaian_derajat_dehidrasi`, di kelima tempatnya.)
   - `src/setting/DlgUser.java` & `DlgUpdateUser.java`: kolom tabel, SELECT, UPDATE, salin hak
     akses — nomor kolom indeks digeser; **edit manual, jangan sed**, file campuran CRLF/LF.
2. **Menu utama** `src/simrskhanza/frmUtama.java`: `btnX = new widget.ButtonBig()` + ikon `/48x48/…`,
   teks, `setPreferredSize(200,90)`, actionPerformed (`isTutup(); DlgHome.dispose();` lalu
   buat form, `isCek()`, `emptTeks()`, ukuran `PanelUtama`, `setVisible(true)`), masukkan ke
   daftar tombol, ke setiap blok kategori `if(akses.getX()) Panelmenu.add(btnX)`, dan ke blok
   pencarian menu (`TCari` contains).
3. **Menu klik-kanan pasien** (bila form RM): `MnX` di `DlgKasirRalan`, `DlgKamarInap`, `DlgIGD`,
   `DlgRawatInap` — buat form `(null,false)`, `isCek()`, ukuran `internalFrame1`, `emptTeks()`,
   `setNoRm(TNoRw.getText(), tanggal)`; `MnX.setEnabled(akses.getX())`.
   Form-form ini dekat batas **64KB per method** — tambah kode di method terpisah, jangan
   regenerate lewat NetBeans; edit `.java` dan `.form` manual dan jaga keduanya sinkron.
4. Cetak (opsional): `report/*.jasper` hasil kompilasi (JasperCompileManager gagal di Java 25).

## 6. Aturan juli
- File bawaan upstream yang diubah: beri komentar `// [juli]` pada baris ubahan dan catat di
  `CATATAN_CUSTOM_JULI.md` (tanggal, file, status baru/ada, ringkasan).
- `.java` dan `.form` harus cocok (nama variabel, urutan `GEN-BEGIN/GEN-END`). Bila menambah
  komponen ke form non-raksasa boleh di `.form` + blok `initComponents` sekaligus; form raksasa
  → komponen dibuat di kode setelah `initComponents()`.
- Java 25: setelah `JTabbedPane.setComponentAt()` panggil `setVisible(true)` pada komponen baru.
- Jangan sentuh `build/`, `dist/`, `*.class` (di-hook).

## 7. Selesai = periksa
- Kompilasi file yang diubah (classpath dari `nbproject/project.properties`, `commons-codec-1.12.jar`
  paling depan; `DlgUser` perlu `-J-Xss1g`).
- Laporkan ke user: file:baris yang berubah, migrasi SQL yang harus dijalankan **sebelum** jar
  baru dipakai, cara uji (menu mana, login user dengan/tanpa hak akses, simpan/ubah/hapus/cari),
  dan sarankan `/code-review` + `/security-review` sebelum rilis.
