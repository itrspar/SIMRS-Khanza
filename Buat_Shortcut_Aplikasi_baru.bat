@echo off
rem Membuat shortcut "SIMRS Khanza (Baru)" di desktop pengguna ini,
rem menuju Aplikasi_baru.bat dengan ikon Aplikasi_baru.ico. Jalankan sekali per PC.
cd /d "%~dp0"
if not exist "Aplikasi_baru.bat" (echo Aplikasi_baru.bat tidak ditemukan di %~dp0 & pause & goto :eof)
rem Hanya memakai .NET murni (tanpa cmdlet seperti New-Object/Write-Host), supaya tetap jalan
rem di PC yang modul PowerShell-nya tidak termuat (variabel PSModulePath rusak).
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$d=[Environment]::GetFolderPath('Desktop');" ^
  "$p=[IO.Path]::Combine($d,'SIMRS Khanza (Baru).lnk');" ^
  "$w=[Activator]::CreateInstance([Type]::GetTypeFromProgID('WScript.Shell'));" ^
  "$s=$w.CreateShortcut($p);" ^
  "$s.TargetPath='%~dp0Aplikasi_baru.bat';" ^
  "$s.WorkingDirectory='%~dp0';" ^
  "$s.IconLocation='%~dp0Aplikasi_baru.ico,0';" ^
  "$s.WindowStyle=1;" ^
  "$s.Description='SIMRS Khanza versi rilis terbaru';" ^
  "$s.Save(); [Console]::WriteLine('Shortcut dibuat: ' + $p)"
pause
