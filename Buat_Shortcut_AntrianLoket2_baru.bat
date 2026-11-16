@echo off
rem Membuat shortcut "Antrian Loket 2 (Baru)" di desktop pengguna ini,
rem menuju AntrianLoket2_baru.bat dengan ikon AntrianLoket2_baru.ico (tiket emas + centang hijau).
rem Jalankan sekali per PC display/loket.
cd /d "%~dp0"
if not exist "AntrianLoket2_baru.bat" (echo AntrianLoket2_baru.bat tidak ditemukan di %~dp0 & pause & goto :eof)
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$d=[Environment]::GetFolderPath('Desktop');" ^
  "$s=(New-Object -ComObject WScript.Shell).CreateShortcut((Join-Path $d 'Antrian Loket 2 (Baru).lnk'));" ^
  "$s.TargetPath='%~dp0AntrianLoket2_baru.bat';" ^
  "$s.WorkingDirectory='%~dp0';" ^
  "$s.IconLocation='%~dp0AntrianLoket2_baru.ico,0';" ^
  "$s.WindowStyle=1;" ^
  "$s.Description='Antrian Loket 2 versi rilis terbaru';" ^
  "$s.Save(); Write-Host ('Shortcut dibuat: ' + (Join-Path $d 'Antrian Loket 2 (Baru).lnk'))"
pause
