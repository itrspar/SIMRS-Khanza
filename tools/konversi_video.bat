@echo off
rem Konversi video layar antrean ke format ringan & aman untuk pemutar JavaFX:
rem   MP4 biasa (bukan fragmented), H.264 Main, maks 720p (portrait 720x1280 / landscape 1280x720,
rem   video kecil tidak diperbesar), 30 fps, keyframe tiap 2 detik, kualitas CRF 23 (maks 2,5 Mbps),
rem   audio AAC stereo. CRF: video sederhana tetap kecil, video ramai dibatasi 2,5 Mbps.
rem Mencegah "suara jalan tapi gambar macet" di PC display yang lemah.
rem
rem Pemakaian : tools\konversi_video.bat            (semua video di folder video\)
rem             tools\konversi_video.bat obat.mp4   (satu berkas dari folder video\)
rem Hasil     : folder video_konversi\  (berkas asli TIDAK diubah). Periksa hasilnya, lalu
rem             pindahkan ke video\ menggantikan berkas lama.
rem Perlu ffmpeg: letakkan ffmpeg.exe di tools\ffmpeg\ atau pastikan ada di PATH.
rem Cek dulu video mana yang berisiko: lihat baris "PERINGATAN video" di console Antrian Loket 2.
setlocal
cd /d "%~dp0\.."

set FF=ffmpeg
if exist "tools\ffmpeg\ffmpeg.exe" set FF=tools\ffmpeg\ffmpeg.exe
"%FF%" -version >nul 2>&1
if errorlevel 1 (
  echo ffmpeg tidak ditemukan. Letakkan ffmpeg.exe di tools\ffmpeg\ atau tambahkan ke PATH.
  pause
  goto :eof
)

if not exist "video_konversi" mkdir "video_konversi"
if not "%~1"=="" (
  call :konversi "video\%~1"
) else (
  for %%F in (video\*.mp4 video\*.m4v video\*.mov video\*.mkv video\*.avi video\*.flv) do call :konversi "%%F"
)
echo.
echo Selesai. Hasil ada di folder video_konversi\
pause
goto :eof

:konversi
if not exist "%~1" (echo Berkas %~1 tidak ada. & goto :eof)
echo.
echo === %~nx1
"%FF%" -hide_banner -loglevel warning -stats -y -i "%~1" ^
  -map 0:v:0 -map 0:a:0? ^
  -c:v libx264 -preset medium -profile:v main -level 3.1 -pix_fmt yuv420p ^
  -vf "scale=w='min(iw,if(gt(iw,ih),1280,720))':h='min(ih,if(gt(iw,ih),720,1280))':force_original_aspect_ratio=decrease,scale=trunc(iw/2)*2:trunc(ih/2)*2" ^
  -r 30 -g 60 -keyint_min 60 -sc_threshold 0 ^
  -crf 23 -maxrate 2500k -bufsize 5000k ^
  -c:a aac -b:a 128k -ac 2 -ar 44100 ^
  -movflags +faststart ^
  "video_konversi\%~n1.mp4"
if errorlevel 1 echo GAGAL: %~nx1
goto :eof
