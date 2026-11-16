# HANYA dijalankan di PC PENGEMBANG (lewat tools\buat_rilis_antrian.bat).
# Menyalin KhanzaAntrianLoket2\dist\KhanzaAntrianLoket2.jar ke folder rilis antrean dan
# mengarahkan Class-Path manifest-nya ke lib milik rilis SIMRS (mis. ..\rilis_20261107\lib),
# sehingga unit tidak perlu menyinkron salinan lib kedua (~214 MB).
# Lalu mencatat ukuran jar & jumlah jar lib ke ukuran_jar.txt untuk cek kelengkapan
# di AntrianLoket2_baru.bat.
param(
    [Parameter(Mandatory = $true)][string]$Rilis,      # mis. rilis_antrian_20261109
    [Parameter(Mandatory = $true)][string]$RilisLib    # mis. rilis_20261107
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$root   = Split-Path -Parent $PSScriptRoot
$sumber = Join-Path $root 'KhanzaAntrianLoket2\dist\KhanzaAntrianLoket2.jar'
$folder = Join-Path $root $Rilis
$lib    = Join-Path $root "$RilisLib\lib"
$tujuan = Join-Path $folder 'KhanzaAntrianLoket2.jar'

if (-not (Test-Path $sumber)) { throw "Belum ada hasil build: $sumber" }
if (-not (Test-Path $lib))    { throw "Folder lib rilis SIMRS tidak ada: $lib" }
New-Item -ItemType Directory -Force -Path $folder | Out-Null
Copy-Item -LiteralPath $sumber -Destination $tujuan -Force

# --- baca manifest, ganti awalan Class-Path "lib/" -> "../<RilisLib>/lib/" ---
$zip = [System.IO.Compression.ZipFile]::Open($tujuan, 'Update')
try {
    $entri = $zip.GetEntry('META-INF/MANIFEST.MF')
    $r = New-Object System.IO.StreamReader($entri.Open())
    $teks = $r.ReadToEnd(); $r.Close()

    # buka lipatan baris (baris lanjutan diawali satu spasi)
    $teks = $teks -replace "`r`n", "`n"
    $teks = $teks -replace "`n ", ""
    $baris = $teks -split "`n" | Where-Object { $_ -ne '' }

    $hasil = New-Object System.Text.StringBuilder
    $jumlahCp = 0
    foreach ($b in $baris) {
        if ($b.StartsWith('Class-Path: ')) {
            $item = $b.Substring(12).Split(' ', [StringSplitOptions]::RemoveEmptyEntries) |
                    ForEach-Object { if ($_.StartsWith('lib/')) { "../$RilisLib/" + $_ } else { $_ } }
            $jumlahCp = @($item).Count
            $b = 'Class-Path: ' + ($item -join ' ')
        }
        # lipat ulang: maks 72 byte per baris, lanjutan diawali spasi
        $bytes = [System.Text.Encoding]::UTF8.GetBytes($b)
        $pos = 0; $pertama = $true
        while ($pos -lt $bytes.Length) {
            $maks = if ($pertama) { 72 } else { 71 }
            $n = [Math]::Min($maks, $bytes.Length - $pos)
            $potong = [System.Text.Encoding]::UTF8.GetString($bytes, $pos, $n)
            if (-not $pertama) { [void]$hasil.Append(' ') }
            [void]$hasil.Append($potong).Append("`r`n")
            $pos += $n; $pertama = $false
        }
    }
    [void]$hasil.Append("`r`n")

    $entri.Delete()
    $baru = $zip.CreateEntry('META-INF/MANIFEST.MF')
    $w = New-Object System.IO.StreamWriter($baru.Open(), (New-Object System.Text.UTF8Encoding($false)))
    $w.Write($hasil.ToString()); $w.Close()
} finally {
    $zip.Dispose()
}

# --- catat ukuran jar & jumlah jar lib untuk cek kelengkapan sinkronisasi ---
$ukuran = (Get-Item -LiteralPath $tujuan).Length
$nLib   = @(Get-ChildItem -LiteralPath $lib -Filter *.jar -File).Count
Set-Content -LiteralPath (Join-Path $folder 'ukuran_jar.txt') -Value @("$ukuran", "$nLib", "$RilisLib") -Encoding ASCII

Write-Host "$Rilis\KhanzaAntrianLoket2.jar : $ukuran byte, Class-Path $jumlahCp entri -> ../$RilisLib/lib/"
Write-Host "lib $RilisLib : $nLib jar. Dicatat di $Rilis\ukuran_jar.txt"
