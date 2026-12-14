@echo off
rem Menjalankan SIMRS versi rilis terbaru.
rem   rilis_20261214b: = rilis_20261214 + port upstream sebagian s.d. cb98efd88 tanpa PCRA (escape cache .iyem, kop RS di ekspor HTML, Composition RME 7 form; WAJIB update_port_upstream_20261214.sql dulu) (14 Des 2026 12:21), jre25
rem   rilis_20261214 : = rilis_20261212e + KlaimPola (saran kode dari pola koding koder RS: obat/BHP, lab, radiologi, paket operasi, CPPT; koreksi kode SJP yang lazim dibuang) di Saran/Rangkuman/Daftar Kerja (14 Des 2026 09:28), jre25
rem   rilis_20261212e: = rilis_20261212d + Copy Hak Akses: potret hak akses tujuan + tombol "Batalkan perubahan" (tabel user MyISAM tanpa rollback) (12 Des 2026 14:13), jre25
rem   rilis_20261212d: = rilis_20261212c + DlgUser Copy Hak Akses: sumber/tujuan dari id_user baris terpilih, pilihan Replace/Merge, salin langsung di database (12 Des 2026 13:45), jre25
rem   rilis_20261212c: = rilis_20261212b + Analisa Billing belajar dari koreksi koder (KlaimBelajarBilling, tabel idrg_billing_belajar via migrasi_klaim_belajar_billing_20261212.sql), jasa dokter lain = konsultasi, KlaimIndikasi (12 Des 2026 12:36), jre25
rem   rilis_20261212b: = rilis_20261212 + Analisa dari Billing kini lewat dialog per item (KlaimDialogBilling: periksa/pindahkan komponen, tebakan pasti vs perkiraan, Terapkan ke Tarif) (12 Des 2026 10:35), jre25
rem   rilis_20261212: = rilis_20261211e + Daftar Kerja: kolom & filter Tgl Masuk, tanda pasien meninggal, menu klik kanan (Buka klaim / Generate Berkas Klaim); form klaim: tombol Berkas Klaim (12 Des 2026 pagi), jre25
rem   rilis_20261211e: = isi rilis_20261211d (Clean & Build 11:15) + tarif 18 komponen otomatis dari billing (kata kunci, tombol Analisa dari Billing + konfirmasi) (11 Des 2026 siang), jre25. rilis_20261211d dilewati (jar diubah setelah ukuran dicatat).
rem   rilis_20261211d: = rilis_20261211c + KlaimIDRG & KlaimPanelKoding: detail iDRG (DRG CW/NBR/Total Klaim) + Log grouper, status DC Kemkes vs BPJS (Cek status BPJS), Hapus klaim (delete_claim), shortcut koding (Alt+Atas/Bawah, Spasi/U, +/-) + polish FlatLaf (primary CTA, pill badge, kartu, Lainnya, placeholder & clear button) (11 Des 2026 pagi), jre25
rem   rilis_20261211c: = rilis_20261211b + Daftar Kerja: kolom centang "Kirim" + "Centang semua yang siap kirim"; panel koding: lebar kolom ikut isi, saran "Alasan disarankan" bahasa awam (11 Des 2026 pagi), jre25
rem   rilis_20261211b: = rilis_20261211 + Daftar Kerja Klaim: Kirim terpilih & Kirim kolektif (send_claim), tanda koneksi E-Klaim, notifikasi encounter belum ada dimatikan sementara (11 Des 2026 pagi), jre25
rem   rilis_20261211 : = rilis_20261210c + form klaim iDRG baru: kode dari SJP, Saran, Rangkuman & Analisa, galat E-Klaim, Proses cepat, menu Daftar Kerja Klaim iDRG (akses inacbg_klaim_baru_manual2); tanpa SQL baru (11 Des 2026), jre25
rem   rilis_20261210c: = rilis_20261210b + form klaim iDRG/INACBG baru (bridging.klaim, aktif lewat idrg_klaim_setting.form_baru_aktif; bawaan form lama) + petunjuk validasi SITB di form lama; WAJIB migrasi_klaim_idrg_baru_20261210.sql (10 Des 2026 sore), jre25
rem   rilis_20261210b: = rilis_20261210 + label isian "Bea Admin :" di panel Verifikasi Data Penjualan (10 Des 2026 siang), jre25
rem   rilis_20261210 : = rilis_20261209 + unggah faktur penerimaan (JPG/PNG/PDF), info aturan pakai kosong, ganti depo muat ulang stok, usulan tanda L/H lab + tawaran pelaporan kritis, PPN jual bebas default 0, Bea Admin verifikasi penjualan (10 Des 2026), jre25
rem   rilis_20261209 : = rilis_20261208b + Antrean MJKN dari Surat Kontrol pasca rawat inap + optimasi query (9 Des 2026), jre25
rem   rilis_20261208b: = rilis_20261208 + Surat Kontrol VClaim: baris hijau pasien sudah terdaftar Mobile JKN, anti dobel antrean antar PC (8 Des 2026 sore), jre25
rem   rilis_20261208 : = rilis_20261207c + label SEP/TB jadi chip berwarna (Registrasi, IGD, Kasir Ralan, Kamar Inap), jenis "RJ Kontrol" untuk SEP surat kontrol (8 Des 2026), jre25
rem   rilis_20261207c: = rilis_20261207b + BB (berat badan) terakhir pasien di info pasien form resep/peresepan/resep pulang (7 Des 2026 sore), jre25
rem   rilis_20261207b: = rilis_20261207 tanpa alat Template/Kategori/Kolom baru hak akses (di-rollback), isian User/Password ikut baris terpilih di Setup User (7 Des 2026 sore), jre25
rem   rilis_20261207 : Daftar/Batal Antrean Mobile JKN dari Surat Kontrol, alat hak akses Setup User (7 Des 2026), jre25
rem   rilis_20261205b: = rilis_20261205 + label "Versi: rilis_XXXX" di menu bar sebelah Tentang Program (5 Des 2026 sore), jre25
rem   rilis_20261205 : port upstream 4 Des pagi+sore (PCRA/ICRA Monitoring + Evaluasi Akhir, ekspor massal, null-guard cetak), tanda SEP BPJS Kasir Ralan (5 Des 2026), jre25
rem   rilis_20261202b: = rilis_20261202 + tabel alergi upstream diganti alergi_pasien_ringkas (bentrok alergi_pasien SATUSEHAT juli) (2 Des 2026), jre25
rem   rilis_20261202 : DITARIK (galat 1136 alergi_pasien) - port upstream 28-29 Nov (alergi_pasien, PCRA/ICRA Risiko Infeksi), perbaikan petugas user sebelumnya/kosong di Rawat Jalan/Inap; model pustaka (lib dari pustaka\lib_20261124) (2 Des 2026), jre25
rem   rilis_20261130b: perbaikan Kasir Ralan tidak bisa dibuka (NPE menu) dari 20261130 (30 Nov 2026), jre25
rem   rilis_20261130 : port upstream 27 Nov (MESO, PCRA), report kop PT (namapt), Partograf Java baru, masalah/rencana keperawatan IGD (30 Nov 2026), jre25
rem   rilis_20261125b: Lembar Jadwal Pemberian Obat - Jml/hr frekuensi + prn, Tidak Diberikan, petugas hanya di jam ada obat, kelengkapan isian, Copy ke CPPT (25 Nov 2026 sore), jre25
rem   rilis_20261125 : Profil Ringkas isi otomatis, Lembar Jadwal Pemberian Obat, cari kolom hak akses Setup User, Riwayat Lab dan Radiologi dioptimasi (25 Nov 2026), jre25 - cadangan 1
rem   rilis_20261124 : port upstream 17+20 Nov (Spirometri, USG, Profil Ringkas, Medis Gigi), RME SATUSEHAT di dalam aplikasi, marking pintar (24 Nov 2026), jre25 - cadangan 1
rem   rilis_20261112 : Java 25 (folder jre25) + tab RME Satu Sehat tertanam (12 Nov 2026) - cadangan lama (jre25)
rem   rilis_20261110 : tahap 4 keamanan - Java 17 (folder jre17) + Spring 7 (10 Nov 2026) - cadangan 2 (jre17)
rem Setting, report, dan berkas lain tetap dari folder ini.
rem Folder rilis dianggap lengkap bila jumlah jar di lib\ dan ukuran khanza.jar sama dengan isi
rem berkas ukuran_jar.txt di folder rilis itu (baris 1 = ukuran byte, baris 2 = jumlah jar).
rem Rilis model baru (tools\buat_rilis.bat) TIDAK membawa lib\: baris 3 ukuran_jar.txt menyebut
rem folder pustaka bersama (mis. pustaka\lib_20261124) yang jumlah jar-nya diperiksa, dan
rem Class-Path khanza.jar menunjuk ke ..\pustaka\lib_XXXX\. Isi folder pustaka tidak pernah diubah.
rem Folder jre25 dianggap lengkap bila jumlah berkas dan ukuran lib\modules sama dengan
rem jre25\ukuran_jre.txt (baris 1 = jumlah berkas, baris 2 = ukuran lib\modules).
rem SETELAH MENGGANTI khanza.jar / lib / jre25: jalankan tools\perbarui_ukuran_rilis.bat di PC pengembang.
rem Selama sinkronisasi Nextcloud belum lengkap, rilis sebelumnya yang dijalankan (Java sistem);
rem jika itu juga belum lengkap, versi lama (khanza.jar).
rem
rem Shortcut harus "Run: Normal". Bila "Minimized", jendela SIMRS ikut tersembunyi di taskbar;
rem shortcut lama diperbaiki otomatis oleh :perbaiki_shortcut.
cd /d "%~dp0"

set RILIS=rilis_20261214b
set JRE=jre25
set RILIS_LAMA=rilis_20261214
set RILIS_JRE17=rilis_20261110

rem Memori sama dengan Aplikasi.bat produksi (heap maks 3 GB).
rem Untuk PC dengan RAM fisik 3-4 GB, ganti -Xmx3072m menjadi -Xmx768m.
set JVM_DASAR=-Xss2m -Xms32m -Xmx3072m
set JVM_OPSI=%JVM_DASAR% --enable-native-access=ALL-UNNAMED

set LOGDIR=%LOCALAPPDATA%\SIMRSKhanza
if "%LOCALAPPDATA%"=="" set LOGDIR=%TEMP%\SIMRSKhanza
if not exist "%LOGDIR%" mkdir "%LOGDIR%" >nul 2>&1
call :perbaiki_shortcut

call :cek_jre
call :cek "%RILIS%"
if "%LENGKAP%"=="1" if "%JRE_OK%"=="1" (
  call :jalan "%JRE%\bin\java.exe" "%RILIS%\khanza.jar"
  goto :eof
)
if not "%LENGKAP%"=="1" echo Folder %RILIS% belum lengkap (jar %N% dari %HARUS_N%, ukuran %S% dari %HARUS_S%).
if not "%JRE_OK%"=="1" echo Folder %JRE% belum lengkap (berkas %JN% dari %HARUS_JN%, modules %JM% dari %HARUS_JM%).

rem rilis_20261112 butuh Java 25: hanya dipakai bila jre25 lengkap
call :cek "%RILIS_LAMA%"
if "%LENGKAP%"=="1" if "%JRE_OK%"=="1" (
  echo Menjalankan rilis sebelumnya ^(%RILIS_LAMA%^)...
  call :jalan "%JRE%\bin\java.exe" "%RILIS_LAMA%\khanza.jar"
  goto :eof
)
call :cek "%RILIS_JRE17%"
if "%LENGKAP%"=="1" (
  echo Menjalankan rilis cadangan ^(%RILIS_JRE17%^)...
  set JVM_OPSI=%JVM_DASAR%
  set JAVA_LAMA=java
  if exist "jre17\bin\java.exe" set JAVA_LAMA=jre17\bin\java.exe
  call :jalan "%JAVA_LAMA%" "%RILIS_JRE17%\khanza.jar"
  goto :eof
)
echo Folder %RILIS_JRE17% juga belum lengkap (jar %N% dari %HARUS_N%, ukuran %S% dari %HARUS_S%). Menjalankan versi lama...
set JVM_OPSI=%JVM_DASAR%
call :jalan "java" "khanza.jar"
goto :eof

:jalan
rem %1 = program java, %2 = jar
echo Memuat SIMRS Khanza, mohon tunggu...
rem console tetap terbuka seperti Aplikasi.bat asli agar pesan error terlihat
rem (menutup jendela console ini juga menutup aplikasi)
"%~1" %JVM_OPSI% -jar "%~2"
goto :eof

:perbaiki_shortcut
rem Shortcut lama dibuat "Run: Minimized" (WindowStyle 7): jendela SIMRS ikut tersembunyi.
rem Ubah sekali per pengguna menjadi Normal (1); tanda selesai disimpan di %LOGDIR%.
if exist "%LOGDIR%\shortcut_normal.ok" goto :eof
rem .NET murni tanpa cmdlet, supaya tetap jalan walau modul PowerShell tidak termuat (PSModulePath rusak)
powershell -NoProfile -ExecutionPolicy Bypass -Command "$w=[Activator]::CreateInstance([Type]::GetTypeFromProgID('WScript.Shell')); foreach($d in @([Environment]::GetFolderPath('Desktop'),[Environment]::GetFolderPath('CommonDesktopDirectory'))){ try{ $f=[IO.Directory]::GetFiles($d,'*.lnk') }catch{ $f=@() }; foreach($l in $f){ try{ $s=$w.CreateShortcut($l); if($s.TargetPath -like '*Aplikasi_baru.bat' -and $s.WindowStyle -ne 1){ $s.WindowStyle=1; $s.Save() } }catch{} } }" >nul 2>&1
echo ok> "%LOGDIR%\shortcut_normal.ok"
goto :eof

:cek_jre
set JRE_OK=0
set JN=0
set JM=0
set HARUS_JN=?
set HARUS_JM=?
if not exist "%JRE%\bin\java.exe" goto :eof
if not exist "%JRE%\ukuran_jre.txt" goto :eof
< "%JRE%\ukuran_jre.txt" (
  set /p HARUS_JN=
  set /p HARUS_JM=
)
for /f %%A in ('dir /s /b /a-d "%JRE%" 2^>nul ^| find /c /v ""') do set JN=%%A
if exist "%JRE%\lib\modules" for %%F in ("%JRE%\lib\modules") do set JM=%%~zF
if "%JN%"=="%HARUS_JN%" if "%JM%"=="%HARUS_JM%" set JRE_OK=1
goto :eof

:cek
set LENGKAP=0
set N=0
set S=0
set HARUS_S=?
set HARUS_N=?
set PUSTAKA=
if not exist "%~1\ukuran_jar.txt" goto :eof
< "%~1\ukuran_jar.txt" (
  set /p HARUS_S=
  set /p HARUS_N=
  set /p PUSTAKA=
)
rem [juli] baris 3 ukuran_jar.txt = folder pustaka bersama (rilis tanpa lib\, dibuat tools\buat_rilis.bat);
rem tanpa baris 3 = rilis model lama yang membawa lib\ sendiri.
if defined PUSTAKA (
  if exist "%PUSTAKA%" for /f %%A in ('dir /b /a-d "%PUSTAKA%\*.jar" 2^>nul ^| find /c /v ""') do set N=%%A
  goto :cek_jar
)
if exist "%~1\lib" for /f %%A in ('dir /b /a-d "%~1\lib\*.jar" 2^>nul ^| find /c /v ""') do set N=%%A
:cek_jar
if exist "%~1\khanza.jar" for %%F in ("%~1\khanza.jar") do set S=%%~zF
if "%N%"=="%HARUS_N%" if "%S%"=="%HARUS_S%" set LENGKAP=1
goto :eof
