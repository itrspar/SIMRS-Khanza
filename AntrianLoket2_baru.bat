@echo off
rem Menjalankan Antrian Loket 2 versi rilis terbaru.
rem   rilis_antrian_20261201 : jar sama dengan 20261109, kini jalan di jre25 (Java 25 + JavaFX) dan
rem                            memakai pustaka bersama SIMRS (pustaka\lib_XXXX) - tidak bergantung
rem                            lagi pada lib rilis_20261107 (1 Des 2026).
rem   rilis_antrian_20261109 : pemutar video baru (anti macet), panggilan antar loket tidak hilang,
rem                            panel operator baru (minimize, F1-F4), riwayat panggilan di display.
rem                            Cadangan: Java sistem + lib rilis_20261107.
rem Setting (setting\database.xml), suara\ dan video\ tetap dari folder ini.
rem Pengaturan per PC (loket, monitor, volume) ada di %APPDATA%\KhanzaAntrianLoket2\.
rem
rem Urutan: 1) RILIS dengan jre25 + PUSTAKA_DIR bila jre25, jar (ukuran sama dengan ukuran_jar.txt)
rem         dan 8 jar pustaka lengkap; 2) RILIS_LAMA dengan Java sistem bila lib rilis_20261107
rem         lengkap; 3) KhanzaAntrianLoket2.jar lama di folder ini.
rem SETELAH BUILD ULANG: tools\buat_rilis_antrian.bat rilis_antrian_YYYYMMDD lib_XXXX (PC pengembang).
rem Pustaka SIMRS baru: ganti PUSTAKA_DIR (pastikan 8 jar PUSTAKA ada di dalamnya; commons-codec harus paling depan).
cd /d "%~dp0"
setlocal EnableDelayedExpansion

set RILIS=rilis_antrian_20261201
set PUSTAKA_DIR=pustaka\lib_20261124
set JAVA=jre25\bin\java.exe
set KELAS=khanzaantrianloket2.KhanzaAntrianLoket2
set PUSTAKA=commons-codec-1.22.0 mysql-connector-j-8.4.0 UsuLibrary TimingFramework-1.0 KhanzaSecurity16bit calendar-src jl1.0 flatlaf-3.7.2

set RILIS_LAMA=rilis_antrian_20261109
set RILIS_LIB=rilis_20261107

rem -XX:PermSize/MaxPermSize (ada di AntrianLoket2.bat lama) dibuang: diabaikan sejak Java 8
rem dan membuat Java 17+ gagal start.
set JVM_OPSI=-Xss2m -Xms32m -Xmx1024m

call :cek_baru
if "%LENGKAP%"=="1" (
  set CP=%RILIS%\KhanzaAntrianLoket2.jar
  for %%J in (%PUSTAKA%) do set CP=!CP!;%PUSTAKA_DIR%\%%J.jar
  echo Memuat Antrian Loket 2 ^(%RILIS%, Java 25^), mohon tunggu...
  rem console tetap terbuka agar pesan error terlihat (menutup console = menutup aplikasi)
  "%JAVA%" %JVM_OPSI% --enable-native-access=ALL-UNNAMED -cp "!CP!" %KELAS%
  goto :eof
)
echo %RILIS% belum bisa dipakai: %ALASAN%

call :cek_lama
if "%LENGKAP%"=="1" (
  echo Memuat Antrian Loket 2 ^(%RILIS_LAMA%^), mohon tunggu...
  java %JVM_OPSI% -jar "%RILIS_LAMA%\KhanzaAntrianLoket2.jar"
  goto :eof
)
echo Folder %RILIS_LAMA% belum lengkap (jar %S% dari %HARUS_S% byte, lib %N% dari %HARUS_N% jar).
echo Menjalankan versi lama...
java %JVM_OPSI% -jar KhanzaAntrianLoket2.jar
goto :eof

:cek_baru
set LENGKAP=0
set ALASAN=
set S=0
set HARUS_S=?
if not exist "%JAVA%" (set ALASAN=%JAVA% tidak ada& goto :eof)
if not exist "%RILIS%\ukuran_jar.txt" (set ALASAN=%RILIS%\ukuran_jar.txt tidak ada& goto :eof)
< "%RILIS%\ukuran_jar.txt" set /p HARUS_S=
if exist "%RILIS%\KhanzaAntrianLoket2.jar" for %%F in ("%RILIS%\KhanzaAntrianLoket2.jar") do set S=%%~zF
if not "%S%"=="%HARUS_S%" (set ALASAN=jar %S% dari %HARUS_S% byte& goto :eof)
for %%J in (%PUSTAKA%) do if not exist "%PUSTAKA_DIR%\%%J.jar" set ALASAN=belum ada %PUSTAKA_DIR%\%%J.jar
if defined ALASAN goto :eof
set LENGKAP=1
goto :eof

:cek_lama
set LENGKAP=0
set N=0
set S=0
set HARUS_S=?
set HARUS_N=?
if not exist "%RILIS_LAMA%\ukuran_jar.txt" goto :eof
< "%RILIS_LAMA%\ukuran_jar.txt" (
  set /p HARUS_S=
  set /p HARUS_N=
)
if exist "%RILIS_LIB%\lib" for /f %%A in ('dir /b /a-d "%RILIS_LIB%\lib\*.jar" 2^>nul ^| find /c /v ""') do set N=%%A
if exist "%RILIS_LAMA%\KhanzaAntrianLoket2.jar" for %%F in ("%RILIS_LAMA%\KhanzaAntrianLoket2.jar") do set S=%%~zF
if "%N%"=="%HARUS_N%" if "%S%"=="%HARUS_S%" set LENGKAP=1
goto :eof
