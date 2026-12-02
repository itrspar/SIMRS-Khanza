@echo off
rem HANYA dijalankan di PC PENGEMBANG, sesudah Clean & Build SIMRS.
rem Pemakaian:  tools\buat_rilis.bat rilis_YYYYMMDD lib_YYYYMMDD
rem Membuat rilis_YYYYMMDD\khanza.jar (Class-Path -> ..\pustaka\lib_YYYYMMDD) + ukuran_jar.txt.
rem Tidak ada salinan lib di folder rilis. Bila library hasil build tidak sama dengan pustaka,
rem skrip berhenti: buat pustaka baru dulu dengan tools\buat_pustaka.bat.
rem JANGAN dijalankan di PC unit.
cd /d "%~dp0\.."
if "%~2"=="" (echo Pemakaian: tools\buat_rilis.bat rilis_YYYYMMDD lib_YYYYMMDD & pause & goto :eof)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0buat_rilis.ps1" -Rilis "%~1" -Pustaka "%~2"
pause
