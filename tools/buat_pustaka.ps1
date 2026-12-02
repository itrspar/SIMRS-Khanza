# HANYA dijalankan di PC PENGEMBANG (lewat tools\buat_pustaka.bat).
# Membuat folder pustaka bersama  pustaka\<Nama>\*.jar  dari lib hasil build (bawaan dist\lib).
# Folder pustaka dipakai bersama oleh semua rilis SIMRS (khanza.jar) dan service (_baru.bat),
# sehingga folder rilis cukup berisi khanza.jar + ukuran_jar.txt.
#
# ATURAN: folder pustaka yang sudah dipasang di produksi TIDAK PERNAH diubah isinya.
# Bila library berubah (upgrade, tambah/buang jar), buat folder pustaka BARU dengan nama baru
# (mis. lib_20270115). Rilis lama tetap memakai pustaka lamanya, jadi rollback tetap aman.
# Skrip ini menolak menimpa folder pustaka yang sudah ada bila isinya berbeda.
param(
    [Parameter(Mandatory = $true)][string]$Nama,   # mis. lib_20261124
    [string]$Sumber = '',                          # folder lib sumber; bawaan <akar>\dist\lib
    [string]$Akar = ''                             # folder aplikasi; bawaan folder induk tools\
)
$ErrorActionPreference = 'Stop'
if ($Akar -eq '') { $Akar = Split-Path -Parent $PSScriptRoot }
if ($Sumber -eq '') { $Sumber = Join-Path $Akar 'dist\lib' }
if ($Nama -notmatch '^lib_[0-9A-Za-z_]+$') { throw "Nama pustaka harus berbentuk lib_XXXX (huruf/angka/_), bukan: $Nama" }
if (-not (Test-Path -LiteralPath $Sumber)) { throw "Folder lib sumber tidak ada: $Sumber" }

$tujuan = Join-Path $Akar "pustaka\$Nama"
$jarSumber = @(Get-ChildItem -LiteralPath $Sumber -Filter *.jar -File | Sort-Object Name)
if ($jarSumber.Count -eq 0) { throw "Tidak ada jar di $Sumber" }
$berspasi = @($jarSumber | Where-Object { $_.Name -match '\s' })
if ($berspasi.Count -gt 0) { throw "Nama jar berspasi tidak bisa dipakai di Class-Path: $($berspasi.Name -join ', ')" }

function Get-DaftarMd5($jars) {
    $jars | ForEach-Object { '{0}  {1}' -f (Get-FileHash -LiteralPath $_.FullName -Algorithm MD5).Hash.ToLower(), $_.Name }
}
$daftarSumber = @(Get-DaftarMd5 $jarSumber)

if (Test-Path -LiteralPath $tujuan) {
    $jarAda = @(Get-ChildItem -LiteralPath $tujuan -Filter *.jar -File | Sort-Object Name)
    $daftarAda = @(Get-DaftarMd5 $jarAda)
    $beda = @(Compare-Object $daftarSumber $daftarAda)
    if ($beda.Count -eq 0) {
        Write-Host "pustaka\$Nama sudah ada dan isinya SAMA dengan $Sumber ($($jarAda.Count) jar). Tidak ada yang diubah."
        exit 0
    }
    Write-Host "pustaka\$Nama sudah ada tetapi isinya BERBEDA dengan $Sumber :"
    $beda | ForEach-Object { Write-Host ('  {0} {1}' -f $(if ($_.SideIndicator -eq '<=') { 'sumber   ' } else { 'pustaka  ' }), $_.InputObject) }
    throw "Folder pustaka tidak boleh diubah. Buat pustaka dengan NAMA BARU (mis. lib_$(Get-Date -Format yyyyMMdd))."
}

New-Item -ItemType Directory -Force -Path $tujuan | Out-Null
foreach ($j in $jarSumber) { Copy-Item -LiteralPath $j.FullName -Destination (Join-Path $tujuan $j.Name) }
# daftar md5 untuk pemeriksaan (bukan .jar, jadi tidak ikut terhitung)
Set-Content -LiteralPath (Join-Path $tujuan 'daftar_md5.txt') -Value $daftarSumber -Encoding ASCII
$mb = [math]::Round((($jarSumber | Measure-Object Length -Sum).Sum) / 1MB, 1)
Write-Host "pustaka\$Nama dibuat: $($jarSumber.Count) jar, $mb MB (dari $Sumber)."
