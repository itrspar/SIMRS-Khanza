# Cek kenapa Windows memblokir DLL jre25 (mis. freetype.dll: "An Application Control policy has blocked this file").
# HANYA MEMBACA, tidak mengubah apa pun. Jalankan di PC unit dari folder khanza:
#   powershell -ExecutionPolicy Bypass -File tools\cek_blokir_jre25.ps1
#   (boleh juga ditaruh langsung di folder khanza, sebelah jre25)
$akar = @((Split-Path -Parent $PSScriptRoot), $PSScriptRoot, (Get-Location).Path) |
        Where-Object { Test-Path (Join-Path $_ "jre25\bin") } | Select-Object -First 1
if (-not $akar) { "Folder jre25 tidak ditemukan. Taruh skrip di folder khanza (sebelah jre25) atau di subfolder tools-nya."; return }
"Folder khanza: $akar"
$dll  = Join-Path $akar "jre25\bin\freetype.dll"
$hashAsli = "D19619AD3057FF915A2912BC2D6012B76C3EA7903729B87ACBC90F113A30FE8C"   # freetype.dll jre25 di PC pengembang (564008 byte)

"== 1. freetype.dll"
if (Test-Path $dll) {
    $i = Get-Item $dll
    "Ukuran : $($i.Length) byte (asli 564008)"
    "Atribut: $($i.Attributes)   (ada Offline/RecallOnDataAccess = file Nextcloud belum diunduh)"
    try { $h = (Get-FileHash $dll -Algorithm SHA256).Hash; if ($h -eq $hashAsli) { "Hash   : SAMA dengan asli" } else { "Hash   : BEDA -> file rusak/belum lengkap, sinkron ulang" } } catch { "Hash   : gagal dibaca ($_)" }
    $s = Get-AuthenticodeSignature $dll
    "TTD    : $($s.Status) $($s.SignerCertificate.Subject)"
} else { "freetype.dll TIDAK ADA" }

"== 2. Tanda tangan DLL/EXE jre25 yang TIDAK sah"
$buruk = Get-ChildItem (Join-Path $akar "jre25") -Recurse -Include *.dll,*.exe | Where-Object { (Get-AuthenticodeSignature $_.FullName).Status -ne 'Valid' }
if ($buruk) { $buruk | ForEach-Object { "  " + $_.FullName.Substring($akar.Length) } } else { "  semua sah" }

"== 3. Smart App Control (0=mati, 1=aktif/memblokir, 2=evaluasi)"
try { (Get-ItemProperty "HKLM:\SYSTEM\CurrentControlSet\Control\CI\Policy" -ErrorAction Stop).VerifiedAndReputablePolicyState } catch { "  tidak ada (bukan Windows 11 22H2+)" }

"== 4. Kejadian blokir CodeIntegrity terakhir"
try {
    Get-WinEvent -LogName "Microsoft-Windows-CodeIntegrity/Operational" -MaxEvents 200 -ErrorAction Stop |
        Where-Object { $_.Id -in 3033,3034,3076,3077,3089 -and $_.Message -match 'jre25' } |
        Select-Object -First 5 | ForEach-Object { "[$($_.TimeCreated)] id $($_.Id): " + ($_.Message -split "`n")[0] }
} catch { "  log tidak bisa dibaca ($_)" }
