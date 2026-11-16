@echo off
rem HANYA dijalankan di PC PENGEMBANG, sesudah khanza.jar / lib di folder rilis diganti
rem (mis. hasil Clean & Build disalin ke rilis_20261112), atau sesudah folder jre25 diganti.
rem Mencatat:
rem   <rilis>\ukuran_jar.txt : ukuran khanza.jar dan jumlah jar di lib
rem   jre25\ukuran_jre.txt   : jumlah berkas di jre25 dan ukuran jre25\lib\modules
rem Aplikasi_baru.bat di PC unit baru memakai rilis/JRE itu bila isinya sudah cocok
rem (artinya sinkronisasi Nextcloud selesai). JANGAN dijalankan di PC unit.
cd /d "%~dp0\.."
set RILIS=%~1
if "%RILIS%"=="" set RILIS=rilis_20261116
if not exist "%RILIS%\khanza.jar" (echo %RILIS%\khanza.jar tidak ada. & pause & goto :eof)
set N=0
for /f %%A in ('dir /b /a-d "%RILIS%\lib\*.jar" 2^>nul ^| find /c /v ""') do set N=%%A
for %%F in ("%RILIS%\khanza.jar") do set S=%%~zF
> "%RILIS%\ukuran_jar.txt" (
  echo %S%
  echo %N%
)
echo %RILIS%: khanza.jar %S% byte, %N% jar di lib -^> dicatat di %RILIS%\ukuran_jar.txt

if not exist "jre25\bin\java.exe" (echo Folder jre25 tidak ada, ukuran JRE tidak dicatat. & pause & goto :eof)
if exist "jre25\ukuran_jre.txt" del "jre25\ukuran_jre.txt"
set JN=0
for /f %%A in ('dir /s /b /a-d "jre25" 2^>nul ^| find /c /v ""') do set JN=%%A
for %%F in ("jre25\lib\modules") do set JM=%%~zF
rem jumlah dicatat termasuk ukuran_jre.txt sendiri (+1)
set /a JN=JN+1
> "jre25\ukuran_jre.txt" (
  echo %JN%
  echo %JM%
)
echo jre25: %JN% berkas, lib\modules %JM% byte -^> dicatat di jre25\ukuran_jre.txt
pause
