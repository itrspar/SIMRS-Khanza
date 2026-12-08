@echo off
rem [juli] 7 Des 2026 - Lengkapi & uji fitur Antrean MJKN Surat Kontrol di DB DEV.
rem Koneksi dari setting\database.xml lokal. Migrasi hanya jalan bila DATABASE()=sikgitfeb.
rem Hasil disimpan juga di tools\uji_antrean_mjkn_sk\hasil_uji.txt
cd /d "%~dp0\..\.."
set J=E:\development khanza\jdk25_unduh\jdk-25.0.5.0.3-full\bin
set U=tools\uji_antrean_mjkn_sk
set CP=%U%\kelas;rilis_20261207\khanza.jar
set H=%U%\hasil_uji.txt
if not exist "%U%\kelas" mkdir "%U%\kelas"
"%J%\javac.exe" -cp rilis_20261207\khanza.jar -d "%U%\kelas" "%U%\Sql.java" || (echo Kompilasi gagal & pause & goto :eof)

echo ===== 1. Identitas DB (baca saja) =====> "%H%"
"%J%\java.exe" -Djava.awt.headless=true -cp "%CP%" Sql "%U%\1_identitas.sql" >> "%H%" 2>&1
type "%H%"
echo.
echo Pastikan baris DB= di atas adalah sikgitfeb (DB dev), BUKAN sik produksi.
choice /c YN /m "Jalankan migrasi_antrean_surat_kontrol_20261207.sql di DB ini"
if errorlevel 2 goto :lewat
echo ===== 2. Migrasi =====>> "%H%"
"%J%\java.exe" -Djava.awt.headless=true -cp "%CP%" Sql migrasi_antrean_surat_kontrol_20261207.sql tulis >> "%H%" 2>&1
echo ===== 3. Verifikasi =====>> "%H%"
"%J%\java.exe" -Djava.awt.headless=true -cp "%CP%" Sql "%U%\3_verifikasi.sql" >> "%H%" 2>&1
echo ===== 4. Uji FK (GAGAL foreign key = benar) =====>> "%H%"
"%J%\java.exe" -Djava.awt.headless=true -cp "%CP%" Sql "%U%\4_uji_fk.sql" tulis >> "%H%" 2>&1
:lewat
echo ===== 5. Kandidat surat kontrol (baca saja) =====>> "%H%"
"%J%\java.exe" -Djava.awt.headless=true -cp "%CP%" Sql "%U%\5_kandidat.sql" >> "%H%" 2>&1
echo ===== 5b. Status MJKN untuk warna baris Surat Kontrol (baca saja) =====>> "%H%"
"%J%\java.exe" -Djava.awt.headless=true -cp "%CP%" Sql "%U%\6_status_mjkn.sql" >> "%H%" 2>&1
echo ===== 6. Bendera setting lokal =====>> "%H%"
findstr /c:"ANTREANMOBILEJKNSURATKONTROL" /c:"ADDANTRIANAPIMOBILEJKN" setting\database.xml >> "%H%"
cls
type "%H%"
echo.
echo Selesai. Hasil: %H%
pause
