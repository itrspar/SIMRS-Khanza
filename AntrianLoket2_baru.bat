@echo off
rem Menjalankan Antrian Loket 2 versi rilis terbaru.
rem   rilis_antrian_20261109 : pemutar video baru (anti macet), panggilan antar loket tidak hilang,
rem                            panel operator baru (minimize, F1-F4), riwayat panggilan di display.
rem Jar rilis memakai lib milik rilis SIMRS (RILIS_LIB) - tidak ada salinan lib kedua.
rem Setting (setting\database.xml), suara\ dan video\ tetap dari folder ini.
rem Pengaturan per PC (loket, monitor, volume) ada di %APPDATA%\KhanzaAntrianLoket2\.
rem
rem Versi baru dipakai bila ukuran jar dan jumlah jar di RILIS_LIB\lib sama dengan isi
rem %RILIS%\ukuran_jar.txt (artinya sinkronisasi Nextcloud selesai); bila belum, versi lama
rem KhanzaAntrianLoket2.jar di folder ini yang dijalankan.
rem SETELAH BUILD ULANG: jalankan tools\buat_rilis_antrian.bat di PC pengembang (bukan di unit).
cd /d "%~dp0"

set RILIS=rilis_antrian_20261109
set RILIS_LIB=rilis_20261107

rem -XX:PermSize/MaxPermSize (ada di AntrianLoket2.bat lama) dibuang: diabaikan sejak Java 8
rem dan membuat Java 17 gagal start.
set JVM_OPSI=-Xss2m -Xms32m -Xmx1024m

call :cek
if "%LENGKAP%"=="1" (
  echo Memuat Antrian Loket 2 ^(%RILIS%^), mohon tunggu...
  rem console tetap terbuka agar pesan error terlihat (menutup console = menutup aplikasi)
  java %JVM_OPSI% -jar "%RILIS%\KhanzaAntrianLoket2.jar"
  goto :eof
)
echo Folder %RILIS% belum lengkap (jar %S% dari %HARUS_S% byte, lib %N% dari %HARUS_N% jar).
echo Menjalankan versi lama...
java %JVM_OPSI% -jar KhanzaAntrianLoket2.jar
goto :eof

:cek
set LENGKAP=0
set N=0
set S=0
set HARUS_S=?
set HARUS_N=?
if not exist "%RILIS%\ukuran_jar.txt" goto :eof
< "%RILIS%\ukuran_jar.txt" (
  set /p HARUS_S=
  set /p HARUS_N=
)
if exist "%RILIS_LIB%\lib" for /f %%A in ('dir /b /a-d "%RILIS_LIB%\lib\*.jar" 2^>nul ^| find /c /v ""') do set N=%%A
if exist "%RILIS%\KhanzaAntrianLoket2.jar" for %%F in ("%RILIS%\KhanzaAntrianLoket2.jar") do set S=%%~zF
if "%N%"=="%HARUS_N%" if "%S%"=="%HARUS_S%" set LENGKAP=1
goto :eof
