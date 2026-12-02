@echo off
rem HANYA dijalankan di PC PENGEMBANG, sesudah Clean & Build KhanzaAntrianLoket2.
rem Pemakaian:  tools\buat_rilis_antrian.bat [folder_rilis_antrian] [folder_rilis_simrs]
rem   bawaan :  rilis_antrian_20261109  rilis_20261107 (model pustaka: rilis_antrian_YYYYMMDD lib_XXXX)
rem Menyalin jar hasil build ke folder rilis antrean, mengarahkan Class-Path ke lib rilis SIMRS
rem (tidak ada salinan lib kedua), lalu menulis ukuran_jar.txt.
rem Jangan lupa: nama folder di AntrianLoket2_baru.bat (RILIS / RILIS_LIB) harus sama.
rem JANGAN dijalankan di PC unit.
cd /d "%~dp0\.."
set RILIS=%~1
if "%RILIS%"=="" set RILIS=rilis_antrian_20261109
set RILIS_LIB=%~2
if "%RILIS_LIB%"=="" set RILIS_LIB=rilis_20261107
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0buat_rilis_antrian.ps1" -Rilis "%RILIS%" -RilisLib "%RILIS_LIB%"
pause
