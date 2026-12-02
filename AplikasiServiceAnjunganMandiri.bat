@echo off
rem Menjalankan Anjungan Mandiri (kiosk layar sentuh, termasuk Frista).
rem 1 Des 2026: jalan di jre25 (Java 25) dengan pustaka bersama SIMRS (pustaka\lib_XXXX) lewat -cp.
rem   - Jar TIDAK berubah: anjunganmobile\KhanzaHMSAnjunganMandiri.jar (build 11 Nov 2026).
rem   - Spring dipakai JasperReports (registry ekstensi saat isi report): spring-core/beans 5.3.39 -> 7.0.10.
rem     commons-codec 1.10 -> 1.22.0, commons-logging 1.2 -> 1.3.5 (versi pustaka).
rem   - Bila jre25 / pustaka belum lengkap (sinkron Nextcloud), dipakai cara lama:
rem     Java sistem + anjunganmobile\lib (18 jar).
rem Setting dan report tetap dari folder ini: setting\database.xml, setting\anjunganmandiri.xml,
rem report\rptAntriLoket.jasper, report\rptBuktiRegister.jasper.
rem Pustaka SIMRS baru: ganti PUSTAKA_DIR (pastikan 17 jar PUSTAKA ada; commons-codec paling depan).
cd /d "%~dp0"
setlocal EnableDelayedExpansion

set FOLDER=anjunganmobile
set JAR=%FOLDER%\KhanzaHMSAnjunganMandiri.jar
set KELAS=khanzaanjunganmandiri.KhanzaHMSAnjunganMandiri
set JAVA=jre25\bin\java.exe
set PUSTAKA_DIR=pustaka\lib_20261124
set PUSTAKA=commons-codec-1.22.0 KhanzaSecurity16bit mysql-connector-j-8.4.0 jasperreports-6.8.0 jasperreports-chart-themes-6.8.0 jasperreports-custom-visualization-6.8.0 jasperreports-functions-6.8.0 jasperreports-htmlcomponent-5.0.1 commons-collections4-4.3 commons-logging-1.3.5 commons-digester-2.1 commons-beanutils-1.11.0 jfreechart-1.0.12 jcommon-1.0.15 joda-time-2.10.1 spring-core-7.0.10 spring-beans-7.0.10
set JUMLAH_JAR=18

rem Kiosk ringan; heap 512 MB cukup. -XX:PermSize/MaxPermSize dibuang (Java 17+ menolak start).
set JVM_OPSI=-Xss2m -Xms32m -Xmx512m

if not exist "%JAR%" goto belumlengkap

rem --- 1) Java 25 + pustaka bersama ---
set ALASAN=
if not exist "%JAVA%" set ALASAN=%JAVA% tidak ada
if not defined ALASAN for %%J in (%PUSTAKA%) do if not exist "%PUSTAKA_DIR%\%%J.jar" set ALASAN=belum ada %PUSTAKA_DIR%\%%J.jar
if not defined ALASAN (
  set CP=%JAR%
  for %%J in (%PUSTAKA%) do set CP=!CP!;%PUSTAKA_DIR%\%%J.jar
  echo Memuat Anjungan Mandiri ^(Java 25, pustaka %PUSTAKA_DIR%^)...
  "%JAVA%" %JVM_OPSI% --enable-native-access=ALL-UNNAMED -cp "!CP!" %KELAS%
  goto :eof
)
echo Java 25 belum bisa dipakai: %ALASAN%

rem --- 2) cara lama: Java sistem + anjunganmobile\lib ---
set N=0
if exist "%FOLDER%\lib" for /f %%A in ('dir /b /a-d "%FOLDER%\lib\*.jar" 2^>nul ^| find /c /v ""') do set N=%%A
if not "%N%"=="%JUMLAH_JAR%" goto belumlengkap
echo Memuat Anjungan Mandiri ^(Java sistem, %FOLDER%\lib^)...
java %JVM_OPSI% -jar "%JAR%"
goto :eof

:belumlengkap
echo Folder %FOLDER% belum lengkap: KhanzaHMSAnjunganMandiri.jar harus ada dan lib harus berisi %JUMLAH_JAR% jar (sekarang %N%), atau jre25 + %PUSTAKA_DIR% lengkap.
echo Tunggu sinkronisasi Nextcloud selesai, lalu jalankan lagi.
pause
