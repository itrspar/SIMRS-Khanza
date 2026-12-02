@echo off
rem Menjalankan SIMRS seperti Aplikasi_baru.bat, tetapi:
rem   - jendela TIDAK menutup sendiri (menunggu tombol) supaya pesan error terbaca
rem   - semua keluaran disimpan ke %LOCALAPPDATA%\SIMRSKhanza\debug_terakhir.txt (kirim berkas ini bila perlu)
rem   - mencetak info lingkungan (Java, folder rilis, ukuran jar, OS) di bagian atas log
rem Pakai di PC yang SIMRS-nya tertutup sendiri; jangan dijadikan shortcut harian.
cd /d "%~dp0"
set LOGDIR=%LOCALAPPDATA%\SIMRSKhanza
if "%LOCALAPPDATA%"=="" set LOGDIR=%TEMP%\SIMRSKhanza
if not exist "%LOGDIR%" mkdir "%LOGDIR%" >nul 2>&1
set LOG=%LOGDIR%\debug_terakhir.txt

> "%LOG%" echo ===== DEBUG SIMRS %DATE% %TIME% =====
>> "%LOG%" echo Folder  : %CD%
>> "%LOG%" ver
>> "%LOG%" echo --- jre25 ---
if exist "jre25\bin\java.exe" (
  >> "%LOG%" 2>&1 "jre25\bin\java.exe" -version
) else (
  >> "%LOG%" echo jre25\bin\java.exe TIDAK ADA - folder jre25 belum lengkap/terhapus
)
>> "%LOG%" echo --- java sistem ---
>> "%LOG%" 2>&1 java -version
>> "%LOG%" echo --- rilis ---
for /d %%D in (rilis_2026*) do (
  if exist "%%D\khanza.jar" for %%F in ("%%D\khanza.jar") do >> "%LOG%" echo %%D\khanza.jar %%~zF byte
  if exist "%%D\ukuran_jar.txt" >> "%LOG%" (echo ukuran_jar.txt %%D: & type "%%D\ukuran_jar.txt")
)
>> "%LOG%" echo --- jumlah jar di lib rilis dan pustaka bersama ---
for /d %%D in (rilis_2026*) do if exist "%%D\lib" for /f %%A in ('dir /b /a-d "%%D\lib\*.jar" 2^>nul ^| find /c /v ""') do >> "%LOG%" echo %%D\lib: %%A jar
for /d %%D in (pustaka\lib_*) do for /f %%A in ('dir /b /a-d "%%D\*.jar" 2^>nul ^| find /c /v ""') do >> "%LOG%" echo %%D: %%A jar
>> "%LOG%" echo --- setting\database.xml ---
if exist "setting\database.xml" (>> "%LOG%" echo ada) else (>> "%LOG%" echo TIDAK ADA)
>> "%LOG%" echo.
>> "%LOG%" echo ===== KELUARAN APLIKASI =====

echo Menjalankan SIMRS (mode debug). Jendela ini akan menunggu tombol setelah aplikasi berhenti.
echo Log: %LOG%
echo.
call "%~dp0Aplikasi_baru.bat" >> "%LOG%" 2>&1
set KODE=%ERRORLEVEL%
>> "%LOG%" echo.
>> "%LOG%" echo ===== SELESAI, kode keluar %KODE% =====

cls
echo ================= ISI LOG =================
type "%LOG%"
echo ===========================================
echo Log tersimpan di: %LOG%
echo.
pause
