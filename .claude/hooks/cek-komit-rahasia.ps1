# Hook PreToolUse (Bash|PowerShell): sebelum `git commit`, tolak bila file kredensial ikut ter-stage.
$raw = [Console]::In.ReadToEnd()
try { $cmd = (ConvertFrom-Json $raw).tool_input.command } catch { exit 0 }
if (-not $cmd -or $cmd -notmatch 'git\s+commit') { exit 0 }

$staged = git diff --cached --name-only 2>$null
if (-not $staged) { exit 0 }

$pola = @(
    '(^|/)setting/database[^/]*\.xml$',
    '(^|/)setting/databasesrv[^/]*\.xml$',
    '(^|/)src/fungsi/koneksiDB\.java$',
    '(^|/)src/fungsi/sekuel\.java$',
    '(^|/)webapps/conf/conf\.php$',
    '\.(pem|p12|pfx|key|jks)$',
    '(^|/)\.env$'
)
$kena = @()
foreach ($f in $staged) {
    $n = $f -replace '\\', '/'
    foreach ($p in $pola) { if ($n -match $p) { $kena += $f; break } }
}
if ($kena.Count -gt 0) {
    [Console]::Error.WriteLine("Diblokir: file kredensial ikut ter-stage untuk komit: " + ($kena -join ', ') + ". Keluarkan dengan 'git restore --staged <file>' lalu ulangi. Bila memang disengaja, pengguna yang komit sendiri.")
    exit 2
}
exit 0
