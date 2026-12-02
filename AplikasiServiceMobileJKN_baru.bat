@echo off
rem Service Antrean Mobile JKN BPJS versi Java 25 (18 Nov 2026).
rem   - Jalan dengan jre25 milik SIMRS (folder ini).
rem   - Pustaka diambil LANGSUNG dari lib rilis SIMRS lewat -cp (18 jar, sama persis dengan
rem     service SatuSehat & Aplicare); Class-Path di manifest jar tidak dipakai.
rem   - Folder lib dicoba berurutan (DAFTAR_LIB); dipakai yang pertama berisi ke-18 jar lengkap.
rem     Utama: pustaka\lib_XXXX (pustaka bersama SIMRS, 27 Nov 2026); lib rilis lama = cadangan.
rem   - KhanzaHMSServiceMobileJKN.jar di folder ini HARUS hasil build 18 Nov 2026 atau lebih baru
rem     (Spring 7 + HttpClient 5, batas tunggu poli 45 menit). Jar lama (Spring 5) tidak jalan dengan pustaka ini.
rem   - Flag -XX:PermSize / -XX:MaxPermSize dari bat lama dibuang: Java 25 menolak start.
rem   - Argumen "latar" (dipakai RestartAplikasiJKN_baru.bat): service dibuka di JENDELA CONSOLE
rem     BARU "Service Mobile JKN BPJS" (log tampil seperti bat lama) lalu bat ini selesai. Bila service
rem     berhenti karena galat, console tetap terbuka (pause) agar pesannya terbaca. Galat sebelum start: 20 detik.
rem   - Jar lama (tanpa fungsi/KlienHttp.class) ditolak dengan pesan jelas.
rem   - Pustaka SIMRS baru: tambahkan di depan DAFTAR_LIB (pastikan 18 jar masih ada di dalamnya).
cd /d "%~dp0"
setlocal EnableDelayedExpansion

set DAFTAR_LIB=pustaka\lib_20261124 rilis_20261126\lib rilis_20261125b\lib rilis_20261112\lib
set JAVA=jre25\bin\java.exe
set MODE=%~1
set JAR=KhanzaHMSServiceMobileJKN.jar
set KELAS=khanzahmsservicemobilejkn.KhanzaHMSServiceMobileJKN
rem -Djava.awt.headless=false: Java 17+ di Windows otomatis "headless" bila proses tak punya akses desktop
rem (Task Scheduler "Run whether user is logged on or not", akun SYSTEM, sesi RDP terputus) -> JFrame
rem frmUtama gagal dengan HeadlessException. Java 8 lama tidak memeriksa ini; flag ini mengembalikan perilakunya.
set JVM_OPSI=-Xss2m -Xms32m -Xmx512m --enable-native-access=ALL-UNNAMED -Djava.awt.headless=false
set PUSTAKA=commons-codec-1.22.0 KhanzaSecurity16bit calendar-src spring-core-7.0.10 spring-beans-7.0.10 spring-web-7.0.10 micrometer-observation-1.16.8 micrometer-commons-1.16.8 commons-logging-1.3.5 jspecify-1.0.0 jackson-core-2.18.12 jackson-databind-2.18.12 jackson-annotations-2.18.12 httpclient5-5.6.5 httpcore5-5.4.4 httpcore5-h2-5.4.4 slf4j-api-1.7.36 mysql-connector-j-8.4.0

if not exist "%JAVA%" (
  echo %JAVA% tidak ditemukan ^(folder jre25 belum tersinkron lengkap?^). Service Mobile JKN tidak dijalankan.
  call :tunggu
  goto :eof
)
if not exist "%JAR%" (
  echo %JAR% tidak ditemukan. Service Mobile JKN tidak dijalankan.
  call :tunggu
  goto :eof
)
rem Nama entri di jar tidak pernah dikompres, jadi findstr bisa mengenali jar hasil build Java 25.
findstr /m /c:"fungsi/KlienHttp.class" "%JAR%" >nul 2>&1
if errorlevel 1 (
  echo %JAR% di folder ini masih JAR LAMA ^(Spring 5 / Java 8^), tidak bisa jalan di Java 25.
  echo Salin KhanzaHMSServiceMobileJKN\dist\KhanzaHMSServiceMobileJKN.jar hasil build NetBeans ke:
  echo   %~dp0
  echo Service Mobile JKN tidak dijalankan.
  call :tunggu
  goto :eof
)

set RILIS_LIB=
for %%R in (%DAFTAR_LIB%) do (
  if not defined RILIS_LIB (
    set LENGKAP=1
    for %%J in (%PUSTAKA%) do if not exist "%%R\%%J.jar" set LENGKAP=
    if defined LENGKAP set RILIS_LIB=%%R
  )
)
if not defined RILIS_LIB (
  echo Tidak ada folder lib dengan pustaka lengkap ^(dicoba: %DAFTAR_LIB%^).
  for %%R in (%DAFTAR_LIB%) do for %%J in (%PUSTAKA%) do if not exist "%%R\%%J.jar" echo   Belum ada: %%R\%%J.jar
  echo Sinkron Nextcloud belum selesai? Service Mobile JKN tidak dijalankan.
  call :tunggu
  goto :eof
)

set CP=%JAR%
for %%J in (%PUSTAKA%) do set CP=!CP!;%RILIS_LIB%\%%J.jar

echo Memuat Service Mobile JKN ^(Java 25, pustaka %RILIS_LIB%^)...
if /i "%MODE%"=="latar" (
  rem bat ini dipanggil ulang dalam mode "konsol" di jendela console baru, lalu bat latar selesai
  start "Service Mobile JKN BPJS" cmd /c ""%~f0" konsol"
  goto :eof
)
"%JAVA%" %JVM_OPSI% -cp "!CP!" %KELAS%
if errorlevel 1 (
  echo.
  echo Service Mobile JKN berhenti karena galat ^(lihat pesan di atas^).
  pause
)
goto :eof

:tunggu
if /i "%MODE%"=="latar" (ping -n 21 127.0.0.1 >nul) else (pause)
goto :eof
