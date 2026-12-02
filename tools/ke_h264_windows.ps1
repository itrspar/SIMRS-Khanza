# Ubah video (MP4 apa pun yang bisa dibaca Windows) menjadi MP4 H.264 memakai encoder bawaan Windows.
# Dipakai karena ffmpeg CapCut (C:\Users\admin\AppData\Local\CapCut\Apps\<versi>\ffmpeg.exe) tidak punya libx264 dan h264_mf-nya crash.
# Alur: ffmpeg AVI -> MP4 mpeg4 (-c:v mpeg4 -q:v 2, fps=10) lalu skrip ini -> H.264 Main (siap WhatsApp).
# Contoh: powershell -File tools\ke_h264_windows.ps1 -Masuk C:\x\antara.mp4 -Keluar C:\x\hasil.mp4 -Lebar 1366 -Tinggi 838
param([string]$Masuk, [string]$Keluar, [int]$Lebar = 1366, [int]$Tinggi = 838, [int]$Bitrate = 900000, [int]$Fps = 10)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Runtime.WindowsRuntime
$null = [Windows.Storage.StorageFile, Windows.Storage, ContentType = WindowsRuntime]
$null = [Windows.Media.Transcoding.MediaTranscoder, Windows.Media.Transcoding, ContentType = WindowsRuntime]
$null = [Windows.Media.MediaProperties.MediaEncodingProfile, Windows.Media.MediaProperties, ContentType = WindowsRuntime]

$asTaskGen = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
$asTaskAksiProg = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncActionWithProgress`1' })[0]
function Tunggu($op, [Type]$tipe) {
    $t = $asTaskGen.MakeGenericMethod($tipe).Invoke($null, @($op)); $t.Wait(-1) | Out-Null; $t.Result
}

$fIn = Tunggu ([Windows.Storage.StorageFile]::GetFileFromPathAsync($Masuk)) ([Windows.Storage.StorageFile])
$dir = Tunggu ([Windows.Storage.StorageFolder]::GetFolderFromPathAsync((Split-Path $Keluar))) ([Windows.Storage.StorageFolder])
$fOut = Tunggu ($dir.CreateFileAsync((Split-Path $Keluar -Leaf), [Windows.Storage.CreationCollisionOption]::ReplaceExisting)) ([Windows.Storage.StorageFile])

$prof = [Windows.Media.MediaProperties.MediaEncodingProfile]::CreateMp4([Windows.Media.MediaProperties.VideoEncodingQuality]::HD720p)
$prof.Video.Width = $Lebar; $prof.Video.Height = $Tinggi
$prof.Video.Bitrate = $Bitrate
$prof.Video.FrameRate.Numerator = $Fps; $prof.Video.FrameRate.Denominator = 1
$prof.Video.ProfileId = [Windows.Media.MediaProperties.H264ProfileIds]::Main
$prof.Audio = $null

$tr = New-Object Windows.Media.Transcoding.MediaTranscoder
$tr.HardwareAccelerationEnabled = $false
$siap = Tunggu ($tr.PrepareFileTranscodeAsync($fIn, $fOut, $prof)) ([Windows.Media.Transcoding.PrepareTranscodeResult])
if (-not $siap.CanTranscode) { throw "Tidak bisa transcode: $($siap.FailureReason)" }
$t = $asTaskAksiProg.MakeGenericMethod([double]).Invoke($null, @($siap.TranscodeAsync()))
$t.Wait(-1) | Out-Null
"SELESAI " + (Get-Item $Keluar).Length
