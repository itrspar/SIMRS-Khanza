@echo off
rem HANYA dijalankan di PC PENGEMBANG, sesudah Clean & Build SIMRS, bila library berubah.
rem Pemakaian:  tools\buat_pustaka.bat lib_YYYYMMDD [folder_lib_sumber]
rem   bawaan sumber: dist\lib
rem Membuat pustaka\lib_YYYYMMDD\ (jar bersama SIMRS + service). Folder pustaka yang sudah
rem dipasang di produksi tidak pernah diubah; library berubah = nama pustaka baru.
rem JANGAN dijalankan di PC unit.
cd /d "%~dp0\.."
if "%~1"=="" (echo Pemakaian: tools\buat_pustaka.bat lib_YYYYMMDD [folder_lib_sumber] & pause & goto :eof)
if "%~2"=="" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0buat_pustaka.ps1" -Nama "%~1"
) else (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0buat_pustaka.ps1" -Nama "%~1" -Sumber "%~2"
)
pause
