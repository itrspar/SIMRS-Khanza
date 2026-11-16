# SIMRS Khanza "juli" — RS Parindu

Java Swing (NetBeans/Ant) + MariaDB. Fork custom dari mas-elkhanza/SIMRS-Khanza. Bahasa kerja: Indonesia.

## Build
- JDK 25 (`javac.source/target=25`, `platform.active=JDK_25`), JavaFX ikut di Liberica Full. Build resmi lewat NetBeans/Ant (`build.xml`).
- Cek kompilasi manual: classpath dari `file.reference.*` di `nbproject/project.properties` (JANGAN `lib/*` mentah → error palsu). `lib/commons-codec-1.12.jar` harus paling depan.
- `DlgUser` butuh `-J-Xss1g` saat javac (StackOverflowError).
- Rilis: `rilis_YYYYMMDD\` + `jre25\` + `Aplikasi_baru.bat`. Jangan hapus rilis/jre lama sebelum produksi OK.

## Aturan keras
- **Jangan edit `build/`, `dist/`, `*.class`** (di-hook). Sub-proyek `Khanza*/build` ikut terlacak git — abaikan perubahannya, jangan komit.
- **Custom juli dilindungi.** Upstream read-only: klasifikasi dulu (baru / belum-kita-ubah / overlap / identik), adopsi hanya perbaikan nyata. Tidak ada merge otomatis (tak ada merge base). Detail di memori `upstream-sync-policy`.
- Baris yang kita ubah di file bawaan master diberi `// [juli]`; daftar di `CATATAN_CUSTOM_JULI.md`. `widget.Tanggal` dan `src/widget/*` custom — jangan timpa.
- **Jangan regenerate form besar lewat NetBeans** (DlgReg, DlgKasirRalan, DlgIGD, DlgKamarInap): batas 64KB method. Edit `.java` dan `.form` manual.
- **Jangan `sed -i`** pada file campuran CRLF/LF (DlgUser, DlgKamarInap, DlgReg) — EOL berubah. Pakai Edit.
- Widget jangan memanggil `UIManager.setLookAndFeel`; tema lewat `widget.TemaKhanza.pasang()`.
- `setting/database.xml` lokal ≠ produksi (`databasesrv2.xml`). `sekuel.java` tak dilacak git.
- Komit ditunda sampai produksi OK; komit rilis jadi pembanding sinkron berikutnya.

## Database
- SQL migrasi baru taruh di root repo (`migrasi_*.sql`, `update_*.sql`) dan **wajib dijalankan sebelum jar baru dipakai** (kolom hak akses `user` dihitung runtime dari `akses.java`).
- Cek migrasi di produksi: `tools/cek_migrasi_produksi.sql` (hanya SELECT).
- Data pasien: jangan kirim ke layanan luar; uji hanya di salinan DB / user read-only.
- Join antar tabel: waspadai beda charset (utf8mb4 vs latin1 mematikan index).

## Jebakan Java 25
- `JTabbedPane.setComponentAt()` meninggalkan komponen lama `setVisible(false)` → panggil `setVisible(true)` setelah membungkus.
- `JasperCompileManager.compileReport(jrxml)` gagal (jdt-compiler tak cocok); pakai `.jasper` hasil kompilasi.
- AOT cache gagal start bila jar berubah — bangun ulang bersama jar.

## Peta singkat
- `src/` aplikasi utama (`simrskhanza.SIMRSKhanza`); `Khanza*/` sub-proyek (antrean, service MobileJKN/SatuSehat/PCare, anjungan) — masing-masing proyek NetBeans sendiri.
- `src/bridging/` integrasi BPJS, SatuSehat, dll. `report/` jrxml+jasper. `webapps/` PHP.
- `tools/` skrip bantu: `sinkron-upstream.php` + `zona-dilindungi.txt` (sinkron upstream), `perbarui_ukuran_rilis.bat`, `cek_migrasi_produksi.sql`. Alur rilis: `README_PERUBAHAN_JULI.md`.

Memori sesi (konteks mendalam per modul) ada di folder memory Claude; baca `MEMORY.md` bila menyentuh modul terkait.
