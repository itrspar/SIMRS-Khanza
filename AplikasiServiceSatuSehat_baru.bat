@echo off
rem Service SATUSEHAT versi Java 25 (17 Nov 2026).
rem   - Jalan dengan jre25 milik SIMRS (folder ini).
rem   - Pustaka diambil LANGSUNG dari lib rilis SIMRS lewat -cp: tidak ada salinan lib kedua,
rem     Class-Path di manifest jar tidak dipakai.
rem   - Folder lib dicoba berurutan (DAFTAR_LIB); dipakai yang pertama berisi ke-18 jar lengkap.
rem     Utama: pustaka\lib_XXXX (pustaka bersama SIMRS, 27 Nov 2026); lib rilis lama = cadangan.
rem     18 jar ini identik (md5) di pustaka\lib_20261124, rilis_20261126\lib dan rilis_20261112\lib.
rem   - KhanzaHMSServiceSatuSehat.jar di folder ini HARUS hasil build 17 Nov 2026 atau lebih baru
rem     (Spring 7 + HttpClient 5). Jar lama (Spring 5) tidak jalan dengan pustaka ini.
rem   - Flag -XX:PermSize / -XX:MaxPermSize dari bat lama dibuang: Java 25 menolak start.
rem   - Pustaka SIMRS baru: tambahkan di depan DAFTAR_LIB (pastikan 18 jar masih ada di dalamnya).
cd /d "%~dp0"
setlocal EnableDelayedExpansion

set DAFTAR_LIB=pustaka\lib_20261124 rilis_20261126\lib rilis_20261125b\lib rilis_20261112\lib
set JAVA=jre25\bin\java.exe
set JAR=KhanzaHMSServiceSatuSehat.jar
set KELAS=khanzahmsservicesatusehat.KhanzaHMSServiceSatuSehat
set JVM_OPSI=-Xss2m -Xms32m -Xmx1024m --enable-native-access=ALL-UNNAMED
set PUSTAKA=commons-codec-1.22.0 KhanzaSecurity16bit calendar-src spring-core-7.0.10 spring-beans-7.0.10 spring-web-7.0.10 micrometer-observation-1.16.8 micrometer-commons-1.16.8 commons-logging-1.3.5 jspecify-1.0.0 jackson-core-2.18.12 jackson-databind-2.18.12 jackson-annotations-2.18.12 httpclient5-5.6.5 httpcore5-5.4.4 httpcore5-h2-5.4.4 slf4j-api-1.7.36 mysql-connector-j-8.4.0

if not exist "%JAVA%" (
  echo %JAVA% tidak ditemukan ^(folder jre25 belum tersinkron lengkap?^). Service SATUSEHAT tidak dijalankan.
  pause
  goto :eof
)
if not exist "%JAR%" (
  echo %JAR% tidak ditemukan. Service SATUSEHAT tidak dijalankan.
  pause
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
  echo Sinkron Nextcloud belum selesai? Service SATUSEHAT tidak dijalankan.
  pause
  goto :eof
)

set CP=%JAR%
for %%J in (%PUSTAKA%) do set CP=!CP!;%RILIS_LIB%\%%J.jar

echo Memuat Service SATUSEHAT ^(Java 25, pustaka %RILIS_LIB%^)...
"%JAVA%" %JVM_OPSI% -cp "!CP!" %KELAS%
