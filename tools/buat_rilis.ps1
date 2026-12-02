# HANYA dijalankan di PC PENGEMBANG (lewat tools\buat_rilis.bat), sesudah Clean & Build SIMRS.
# Membuat folder rilis TANPA salinan lib:
#   rilis_XXXX\khanza.jar      = dist\SIMRSKhanza.jar, Class-Path manifest diarahkan ke
#                                ../pustaka/<Pustaka>/  (urutan jar tidak diubah)
#   rilis_XXXX\ukuran_jar.txt  = baris 1 ukuran khanza.jar, baris 2 jumlah jar pustaka,
#                                baris 3 folder pustaka (dibaca Aplikasi_baru.bat)
# Setiap entri Class-Path dicek: jar harus ADA di pustaka dan md5-nya SAMA dengan dist\lib.
# Bila tidak (library berubah), skrip berhenti: buat pustaka baru dulu (tools\buat_pustaka.bat).
param(
    [Parameter(Mandatory = $true)][string]$Rilis,     # mis. rilis_20261127
    [Parameter(Mandatory = $true)][string]$Pustaka,   # mis. lib_20261124
    [string]$Sumber = '',                             # jar hasil build; bawaan <akar>\dist\SIMRSKhanza.jar
    [string]$Akar = ''                                # folder aplikasi; bawaan folder induk tools\
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

if ($Akar -eq '') { $Akar = Split-Path -Parent $PSScriptRoot }
if ($Sumber -eq '') { $Sumber = Join-Path $Akar 'dist\SIMRSKhanza.jar' }
if ($Rilis -notmatch '^rilis_[0-9A-Za-z_]+$') { throw "Nama rilis harus berbentuk rilis_XXXX, bukan: $Rilis" }
if ($Pustaka -notmatch '^lib_[0-9A-Za-z_]+$') { throw "Nama pustaka harus berbentuk lib_XXXX, bukan: $Pustaka" }
$folderPustaka = Join-Path $Akar "pustaka\$Pustaka"
$libBuild = Join-Path (Split-Path -Parent $Sumber) 'lib'
if (-not (Test-Path -LiteralPath $Sumber)) { throw "Belum ada hasil build: $Sumber" }
if (-not (Test-Path -LiteralPath $folderPustaka)) { throw "Folder pustaka tidak ada: $folderPustaka (buat dulu dengan tools\buat_pustaka.bat)" }

$folder = Join-Path $Akar $Rilis
$tujuan = Join-Path $folder 'khanza.jar'
if (Test-Path -LiteralPath (Join-Path $folder 'lib')) { throw "$Rilis\lib sudah ada: folder ini rilis model lama, pakai nama rilis baru." }

function Get-Md5($p) { (Get-FileHash -LiteralPath $p -Algorithm MD5).Hash }

# --- baca manifest jar build ---
$zipBaca = [System.IO.Compression.ZipFile]::OpenRead($Sumber)
try {
    $r = New-Object System.IO.StreamReader($zipBaca.GetEntry('META-INF/MANIFEST.MF').Open())
    $teks = $r.ReadToEnd(); $r.Close()
} finally { $zipBaca.Dispose() }
# buka lipatan baris (baris lanjutan diawali satu spasi)
$teks = ($teks -replace "`r`n", "`n") -replace "`n ", ""
$baris = @($teks -split "`n" | Where-Object { $_ -ne '' })
$cpBaris = @($baris | Where-Object { $_.StartsWith('Class-Path: ') })
if ($cpBaris.Count -ne 1) { throw "Manifest $Sumber tidak punya tepat satu Class-Path." }
$cp = $cpBaris[0].Substring(12).Split(' ', [StringSplitOptions]::RemoveEmptyEntries)

# --- cek setiap entri Class-Path ada di pustaka dengan md5 sama ---
$masalah = New-Object System.Collections.Generic.List[string]
foreach ($c in $cp) {
    if (-not $c.StartsWith('lib/')) { $masalah.Add("entri Class-Path bukan lib/: $c"); continue }
    $nama = $c.Substring(4)
    $p = Join-Path $folderPustaka $nama
    if (-not (Test-Path -LiteralPath $p)) { $masalah.Add("tidak ada di pustaka\$Pustaka : $nama"); continue }
    $b = Join-Path $libBuild $nama
    if ((Test-Path -LiteralPath $b) -and ((Get-Md5 $b) -ne (Get-Md5 $p))) { $masalah.Add("isi berbeda dengan $libBuild : $nama") }
}
if ($masalah.Count -gt 0) {
    $masalah | ForEach-Object { Write-Host "  $_" }
    throw "Library hasil build tidak cocok dengan pustaka\$Pustaka. Buat pustaka baru: tools\buat_pustaka.bat lib_$(Get-Date -Format yyyyMMdd)"
}

# --- salin jar, tulis ulang Class-Path lib/ -> ../pustaka/<Pustaka>/ ---
New-Item -ItemType Directory -Force -Path $folder | Out-Null
Copy-Item -LiteralPath $Sumber -Destination $tujuan -Force
$zip = [System.IO.Compression.ZipFile]::Open($tujuan, 'Update')
try {
    $hasil = New-Object System.Text.StringBuilder
    foreach ($b in $baris) {
        if ($b.StartsWith('Class-Path: ')) {
            $b = 'Class-Path: ' + (($cp | ForEach-Object { "../pustaka/$Pustaka/" + $_.Substring(4) }) -join ' ')
        }
        # lipat ulang: maks 72 byte per baris, lanjutan diawali spasi (nama jar ASCII)
        $bytes = [System.Text.Encoding]::UTF8.GetBytes($b)
        $pos = 0; $pertama = $true
        while ($pos -lt $bytes.Length) {
            $maks = if ($pertama) { 72 } else { 71 }
            $n = [Math]::Min($maks, $bytes.Length - $pos)
            if (-not $pertama) { [void]$hasil.Append(' ') }
            [void]$hasil.Append([System.Text.Encoding]::UTF8.GetString($bytes, $pos, $n)).Append("`r`n")
            $pos += $n; $pertama = $false
        }
    }
    [void]$hasil.Append("`r`n")
    $zip.GetEntry('META-INF/MANIFEST.MF').Delete()
    $w = New-Object System.IO.StreamWriter($zip.CreateEntry('META-INF/MANIFEST.MF').Open(), (New-Object System.Text.UTF8Encoding($false)))
    $w.Write($hasil.ToString()); $w.Close()
} finally { $zip.Dispose() }

# --- catat ukuran untuk cek kelengkapan sinkronisasi di Aplikasi_baru.bat ---
$ukuran = (Get-Item -LiteralPath $tujuan).Length
$nLib = @(Get-ChildItem -LiteralPath $folderPustaka -Filter *.jar -File).Count
Set-Content -LiteralPath (Join-Path $folder 'ukuran_jar.txt') -Value @("$ukuran", "$nLib", "pustaka\$Pustaka") -Encoding ASCII

Write-Host "$Rilis\khanza.jar : $ukuran byte, Class-Path $($cp.Count) entri -> ../pustaka/$Pustaka/"
Write-Host "pustaka\$Pustaka : $nLib jar. Dicatat di $Rilis\ukuran_jar.txt"
Write-Host "Berikutnya: ubah RILIS/RILIS_LAMA di Aplikasi_baru.bat. Jalankan tools\perbarui_ukuran_rilis.bat hanya bila jre25 diganti."
