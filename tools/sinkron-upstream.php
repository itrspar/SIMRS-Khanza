<?php
/**
 * sinkron-upstream.php - sinkronisasi SIMRS Khanza "juli" dengan upstream mas-elkhanza.
 *
 * Pakai (dari folder proyek):
 *   php tools/sinkron-upstream.php                  laporan saja (tidak mengubah file apa pun)
 *   php tools/sinkron-upstream.php --fetch          ambil upstream dulu (git fetch upstream)
 *   php tools/sinkron-upstream.php --base=<sha>     bandingkan dari titik dasar tertentu
 *   php tools/sinkron-upstream.php --terapkan       terapkan yang AMAN (cadangan dibuat dulu)
 *   php tools/sinkron-upstream.php --terapkan --kompilasi   lalu kompilasi file yang berubah + pemanggilnya
 *   php tools/sinkron-upstream.php --rapikan-setting  hanya rapikan pola baca setting di seluruh src/ (lihat bawah)
 *
 * Rapikan setting (otomatis untuk file yang diterapkan --terapkan): juli membaca setting/database.xml
 * sekali lewat cache fungsi.koneksiDB (5 Nov 2026). Kode upstream masih memakai pola lama yang lambat
 * (~90 ms per baca, tanpa buffer) dan, di koneksiDB, memakai field statis `prop` yang sudah kita hapus
 * (gabungan getter baru akan GAGAL KOMPILASI). Pola itu diganti otomatis:
 *   koneksiDB.java : try (FileInputStream fis=new FileInputStream("setting/database.xml")) { prop.loadFromXML(fis);
 *                    -> try { Properties prop=pengaturan();
 *                    prop.loadFromXML(new FileInputStream("setting/database.xml"));  -> Properties prop=pengaturan();
 *   file lain      : prop.loadFromXML(new FileInputStream("setting/database.xml"));  -> prop.putAll(fungsi.koneksiDB.setting());
 *                    setting/<lain>.xml -> dibungkus BufferedInputStream
 *   Pola try-with-resources di file lain hanya DILAPORKAN (perlu diganti manual).
 *
 * Titik dasar = komit upstream terakhir yang sudah kita sinkronkan (tools/BASE_UPSTREAM.txt).
 * Setelah sinkronisasi selesai dan Anda puas, isi berkas itu dengan SHA upstream yang baru.
 *
 * Kategori laporan (per file yang berubah di upstream sejak titik dasar):
 *   BARU        belum ada di kita
 *   IDENTIK     sudah sama dengan upstream terbaru
 *   AMAN        file kita sama dengan titik dasar (tak pernah kita ubah) -> boleh diambil otomatis
 *   MURNI       cocok dengan tools/zona-upstream-murni.txt -> boleh diambil otomatis
 *   OTOMATIS    kita dan upstream sama-sama mengubah, tetapi git merge-file bisa menggabung tanpa konflik
 *   KONFLIK     kita dan upstream sama-sama mengubah dan bentrok -> ditinjau manual
 *   DILINDUNGI  cocok tools/zona-dilindungi.txt -> hanya dilaporkan, tidak pernah diterapkan
 *   DIHAPUS     dihapus di upstream (hanya dilaporkan)
 */

const BS = "\\";
$ROOT = dirname(__DIR__);
chdir($ROOT);
date_default_timezone_set('Asia/Jakarta');

$opt = ['fetch' => false, 'terapkan' => false, 'kompilasi' => false, 'base' => null, 'baru' => 'upstream/master', 'rapikan' => false];
foreach (array_slice($argv, 1) as $a) {
    if ($a === '--fetch') $opt['fetch'] = true;
    elseif ($a === '--rapikan-setting') $opt['rapikan'] = true;
    elseif ($a === '--terapkan') $opt['terapkan'] = true;
    elseif ($a === '--kompilasi') $opt['kompilasi'] = true;
    elseif (strpos($a, '--base=') === 0) $opt['base'] = substr($a, 7);
    elseif (strpos($a, '--baru=') === 0) $opt['baru'] = substr($a, 7);
    else { fwrite(STDERR, "Opsi tidak dikenal: $a\n"); exit(2); }
}

function sh($cmd) { return shell_exec($cmd); }
function tmpf($n) { return sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'sinkron_' . $n; }
function glob_to_regex($g) {
    $r = ''; $n = strlen($g);
    for ($i = 0; $i < $n; $i++) {
        $c = $g[$i];
        if ($c === '*') { if (($g[$i + 1] ?? '') === '*') { $r .= '.*'; $i++; } else $r .= '[^/]*'; }
        elseif ($c === '?') $r .= '[^/]';
        else $r .= preg_quote($c, '#');
    }
    return '#^' . $r . '$#';
}
function load_globs($file) {
    $o = [];
    if (!is_file($file)) return $o;
    foreach (file($file, FILE_IGNORE_NEW_LINES) as $l) { $l = trim($l); if ($l === '' || $l[0] === '#') continue; $o[] = glob_to_regex($l); }
    return $o;
}
function match_any($regexes, $p) { foreach ($regexes as $r) if (preg_match($r, $p)) return true; return false; }
function is_bin($s) { return strpos(substr($s, 0, 8192), "\0") !== false; }
function lf($s) { return str_replace("\r\n", "\n", $s); }
function blob_of($sha) { $t = tmpf('blob.tmp'); exec('git cat-file blob ' . $sha . ' > ' . escapeshellarg($t)); return file_get_contents($t); }
function tree_map($ref) {
    $m = [];
    foreach (explode("\n", sh('git ls-tree -r ' . escapeshellarg($ref))) as $l) {
        if ($l === '') continue;
        [$meta, $path] = explode("\t", $l, 2); $x = preg_split('/\s+/', $meta);
        if ($x[1] === 'blob') $m[$path] = $x[2];
    }
    return $m;
}
function text_ext($p) { return (bool)preg_match('#\.(java|form|xml|html?|sql|php|js|css|txt|properties|jrxml|md|json|csv|ini|bat|sh|svg)$#i', $p); }

// ---------------------------------------------------------------- rapikan pola baca setting (lihat keterangan di atas)
// Mengembalikan [isi baru, jumlah diganti, daftar catatan yang perlu ditinjau manual].
function rapikan_setting($p, $isi) {
    if (substr($p, -5) !== '.java' || strpos($p, 'src/') !== 0 || strpos($isi, 'loadFromXML') === false) return [$isi, 0, []];
    $n = 0; $catatan = [];
    $DB = 'new\s+FileInputStream\(\s*"setting\/database\.xml"\s*\)';
    if ($p === 'src/fungsi/koneksiDB.java') {
        // bentuk satu baris (upstream 20 Nov 2026): try (FileInputStream fisx = ...) { prop.loadFromXML(fisx); }
        $isi = preg_replace('/try\s*\(\s*(?:final\s+)?FileInputStream\s+(\w+)\s*=\s*' . $DB . '\s*\)\s*\{\s*prop\.loadFromXML\(\s*\1\s*\)\s*;\s*\}/', 'Properties prop=pengaturan();', $isi, -1, $c0);
        $isi = preg_replace('/try\s*\(\s*(?:final\s+)?FileInputStream\s+(\w+)\s*=\s*' . $DB . '\s*\)\s*\{(\s*)prop\.loadFromXML\(\s*\1\s*\)\s*;/', 'try {$2Properties prop=pengaturan();', $isi, -1, $c1);
        $isi = preg_replace('/^(\s*)prop\.loadFromXML\(\s*' . $DB . '\s*\)\s*;/m', '$1Properties prop=pengaturan();', $isi, -1, $c2);
        $n = $c0 + $c1 + $c2;
        if (preg_match_all('/^.*\bprop\.(?:loadFromXML|getProperty)\b.*$/m', $isi, $m)) {
            // getProperty sah bila prop lokal dari pengaturan(); yang tersisa loadFromXML pasti pola lama
            foreach ($m[0] as $l) if (strpos($l, 'loadFromXML') !== false && strpos(ltrim($l), '//') !== 0 && strpos(ltrim($l), '*') !== 0) $catatan[] = trim($l);
        }
        return [$isi, $n, $catatan];
    }
    $isi = preg_replace('/^(\s*)(\w+)\.loadFromXML\(\s*' . $DB . '\s*\)\s*;/m', '$1$2.putAll(fungsi.koneksiDB.setting());', $isi, -1, $c1);
    $isi = preg_replace('/^(\s*)(\w+)\.loadFromXML\(\s*new\s+FileInputStream\(\s*("setting\/[^"]+\.xml")\s*\)\s*\)\s*;/m', '$1$2.loadFromXML(new java.io.BufferedInputStream(new FileInputStream($3)));', $isi, -1, $c2);
    // upstream 20 Nov 2026: try (FileInputStream fisx = new FileInputStream("setting/database.xml")) { prop.loadFromXML(fisx); }  (satu baris)
    $isi = preg_replace('/^(\s*)try\s*\(\s*(?:final\s+)?FileInputStream\s+(\w+)\s*=\s*' . $DB . '\s*\)\s*\{\s*(\w+)\.loadFromXML\(\s*\2\s*\)\s*;\s*\}/m', '$1$3.putAll(fungsi.koneksiDB.setting());', $isi, -1, $c3);
    $n = $c1 + $c2 + $c3;
    if (preg_match_all('/^.*FileInputStream\(\s*"setting\/database\.xml"\s*\).*$/m', $isi, $m)) {
        foreach ($m[0] as $l) { $t = ltrim($l); if (strpos($t, '//') !== 0 && strpos($t, '*') !== 0) $catatan[] = trim($l); }
    }
    return [$isi, $n, $catatan];
}
function rapikan_file($p, &$tot, &$tinjau) {
    $isi = file_get_contents($p);
    [$baru, $n, $cat] = rapikan_setting($p, $isi);
    if ($n > 0) { file_put_contents($p, $baru); $tot += $n; echo "  dirapikan ($n): $p\n"; }
    foreach ($cat as $c) $tinjau[] = "$p: $c";
    return $n > 0;
}
function laporan_rapikan($tot, $tinjau) {
    echo "Rapikan setting: $tot pola diganti.\n";
    if ($tinjau) { echo "PERLU DITINJAU MANUAL (pola baca setting/database.xml yang tidak bisa diganti otomatis):\n"; foreach ($tinjau as $t) echo "  $t\n"; }
}
if ($opt['rapikan']) {
    echo "Merapikan pola baca setting di src/ ...\n";
    $tot = 0; $tinjau = [];
    $it = new RecursiveIteratorIterator(new RecursiveDirectoryIterator('src', FilesystemIterator::SKIP_DOTS));
    foreach ($it as $f) { $q = str_replace(BS, '/', $f->getPathname()); if (substr($q, -5) === '.java') rapikan_file($q, $tot, $tinjau); }
    laporan_rapikan($tot, $tinjau);
    exit(0);
}

// ---------------------------------------------------------------- titik dasar & upstream
if ($opt['fetch']) { echo "Mengambil upstream...\n"; passthru('git fetch upstream 2>&1'); }
$baseFile = __DIR__ . '/BASE_UPSTREAM.txt';
$base = $opt['base'] ?: (is_file($baseFile) ? trim(file_get_contents($baseFile)) : '');
if ($base === '') { fwrite(STDERR, "Titik dasar belum ada: isi tools/BASE_UPSTREAM.txt atau pakai --base=<sha>\n"); exit(2); }
$new = $opt['baru'];
$baseFull = trim(sh('git rev-parse ' . escapeshellarg($base) . ' 2>&1'));
$newFull = trim(sh('git rev-parse ' . escapeshellarg($new) . ' 2>&1'));
if (!preg_match('/^[0-9a-f]{40}$/', $baseFull) || !preg_match('/^[0-9a-f]{40}$/', $newFull)) { fwrite(STDERR, "Komit tidak ditemukan (base=$base baru=$new). Coba --fetch.\n"); exit(2); }

echo "Titik dasar : " . substr($baseFull, 0, 9) . "  (" . trim(sh('git log -1 --format=%ad --date=short ' . $baseFull)) . ")\n";
echo "Upstream    : " . substr($newFull, 0, 9) . "  (" . trim(sh('git log -1 --format=%ad --date=short ' . $newFull)) . ")\n";
$log = trim((string)sh('git log --format=%h%x09%ad%x09%s --date=short ' . $baseFull . '..' . $newFull));
$komit = $log === '' ? [] : explode("\n", $log);
echo "Komit baru  : " . count($komit) . "\n";
if (!$komit) { echo "Tidak ada update dari upstream sejak titik dasar. Selesai.\n"; exit(0); }
$sudahFix = 0;
foreach ($komit as $k) { [$h, $d, $s] = explode("\t", $k, 3); $tag = stripos($s, 'sudah fix') !== false ? '[SUDAH FIX]' : (stripos($s, 'belum fix') !== false ? '[belum fix]' : ''); if ($tag === '[SUDAH FIX]') $sudahFix++; if (count($komit) <= 25) echo "   $h $d $tag " . substr($s, 0, 70) . "\n"; }
[$hT, $dT, $sT] = explode("\t", $komit[0], 3);
if (stripos($sT, 'belum fix') !== false) echo "\n  PERINGATAN: komit terbaru berpesan 'Belum fix'. Sebaiknya tunggu komit 'Sudah fix' sebelum menerapkan.\n";

// ---------------------------------------------------------------- klasifikasi
$dilindungi = load_globs(__DIR__ . '/zona-dilindungi.txt');
$murni = load_globs(__DIR__ . '/zona-upstream-murni.txt');
$abaikan = '#\.class$|^Claude outputs/|^tools/#';
$tBase = tree_map($baseFull); $tNew = tree_map($newFull);
$paths = array_unique(array_merge(array_keys($tBase), array_keys($tNew)));
$kat = ['BARU' => [], 'IDENTIK' => [], 'AMAN' => [], 'MURNI' => [], 'OTOMATIS' => [], 'KONFLIK' => [], 'DILINDUNGI' => [], 'DIHAPUS' => []];
$n = 0; $total = count($paths);
foreach ($paths as $p) {
    $b = $tBase[$p] ?? null; $u = $tNew[$p] ?? null;
    if ($b === $u) continue;                    // tidak berubah di upstream
    if (preg_match($abaikan, $p)) continue;
    if (match_any($dilindungi, $p)) { $kat['DILINDUNGI'][] = $p; continue; }
    if ($u === null) { $kat['DIHAPUS'][] = $p; continue; }
    if (!is_file($p)) { $kat['BARU'][] = $p; continue; }
    $ours = file_get_contents($p);
    $text = text_ext($p) && !is_bin($ours);
    $newb = blob_of($u);
    $eq = function ($x, $y) use ($text) { return $text ? lf($x) === lf($y) : $x === $y; };
    if ($eq($ours, $newb)) { $kat['IDENTIK'][] = $p; continue; }
    $baseb = $b !== null ? blob_of($b) : null;
    if ($baseb !== null && $eq($ours, $baseb)) { $kat['AMAN'][] = $p; continue; }
    if (match_any($murni, $p)) { $kat['MURNI'][] = $p; continue; }
    if ($text && $baseb !== null) {              // simulasi gabungan tiga arah
        file_put_contents(tmpf('o.txt'), lf($ours)); file_put_contents(tmpf('b.txt'), lf($baseb)); file_put_contents(tmpf('n.txt'), lf($newb));
        exec('git merge-file -p --quiet ' . escapeshellarg(tmpf('o.txt')) . ' ' . escapeshellarg(tmpf('b.txt')) . ' ' . escapeshellarg(tmpf('n.txt')) . ' > ' . escapeshellarg(tmpf('m.txt')), $o, $rc);
        // [juli] gabungan tanpa konflik tetap dianggap KONFLIK bila penanda [juli] kita berkurang
        // (mis. upstream menghapus/mengganti blok tempat kustom kita menempel) -> tinjau manual.
        if ($rc === 0 && substr_count((string)file_get_contents(tmpf('m.txt')), '[juli]') >= substr_count(lf($ours), '[juli]')) { $kat['OTOMATIS'][] = $p; continue; }
    }
    $kat['KONFLIK'][] = $p;
}

// ---------------------------------------------------------------- laporan
@mkdir(__DIR__ . '/laporan', 0777, true);
$stamp = date('Ymd-His');
$rep = __DIR__ . "/laporan/sinkron-$stamp.txt";
$out = "Sinkronisasi upstream  dasar " . substr($baseFull, 0, 9) . " -> " . substr($newFull, 0, 9) . "  ($stamp)\nKomit baru: " . count($komit) . " (sudah fix: $sudahFix)\n\n";
echo "\nRingkasan file yang berubah di upstream:\n";
foreach ($kat as $k => $v) { printf("  %-11s %6d\n", $k, count($v)); $out .= sprintf("%-11s %6d\n", $k, count($v)); }
$out .= "\n";
foreach ($kat as $k => $v) { $out .= "=== $k (" . count($v) . ") ===\n" . implode("\n", $v) . "\n\n"; }
file_put_contents($rep, $out);
echo "\nLaporan lengkap: tools/laporan/sinkron-$stamp.txt\n";
if ($kat['KONFLIK']) { echo "\nKONFLIK yang perlu ditinjau manual:\n"; foreach (array_slice($kat['KONFLIK'], 0, 25) as $p) echo "  $p\n"; if (count($kat['KONFLIK']) > 25) echo "  ... (selengkapnya di laporan)\n"; }

// ---------------------------------------------------------------- perbandingan skema sik.sql
function tabel_dari($ref) {
    $m = tree_map($ref); if (!isset($m['sik.sql'])) return [];
    $s = lf(blob_of($m['sik.sql'])); $o = [];
    if (preg_match_all('/^CREATE TABLE `([^`]+)` \((.*?)\n\) ENGINE[^\n]*;/ms', $s, $mm)) foreach ($mm[1] as $i => $nm) $o[$nm] = ['isi' => $mm[2][$i], 'full' => $mm[0][$i]];
    return $o;
}
function kolom_dari($isi) { $c = []; $lain = []; foreach (explode("\n", $isi) as $l) { $l = rtrim($l, ", \t"); if (preg_match('/^  `([^`]+)` (.*)$/', $l, $m)) $c[$m[1]] = $m[2]; elseif (trim($l) !== '') $lain[trim($l)] = true; } return [$c, $lain]; }
if (isset($tBase['sik.sql'], $tNew['sik.sql']) && $tBase['sik.sql'] !== $tNew['sik.sql']) {
    $tb = tabel_dari($baseFull); $tn = tabel_dari($newFull);
    $sql = "-- Perubahan skema upstream " . substr($baseFull, 0, 9) . " -> " . substr($newFull, 0, 9) . " ($stamp)\n-- PERIKSA dulu sebelum dijalankan; nama kolom/tabel dari sik.sql upstream.\n\n";
    $baru = 0; $ubah = 0;
    foreach ($tn as $nm => $d) {
        if (!isset($tb[$nm])) { $sql .= "-- TABEL BARU: $nm\n" . $d['full'] . "\n\n"; $baru++; continue; }
        if ($tb[$nm]['isi'] === $d['isi']) continue;
        [$cb, $lb] = kolom_dari($tb[$nm]['isi']); [$cn, $ln] = kolom_dari($d['isi']);
        $a = [];
        foreach ($cn as $c => $def) { if (!isset($cb[$c])) $a[] = "  ADD COLUMN `$c` $def"; elseif ($cb[$c] !== $def) $a[] = "  MODIFY COLUMN `$c` $def"; }
        $hapus = array_diff(array_keys($cb), array_keys($cn));
        $sql .= "-- TABEL BERUBAH: $nm\n";
        if ($a) $sql .= "ALTER TABLE `$nm`\n" . implode(",\n", $a) . ";\n";
        foreach ($hapus as $c) $sql .= "-- kolom dihapus di upstream (cek manual): `$c`\n";
        foreach (array_diff(array_keys($ln), array_keys($lb)) as $x) $sql .= "-- indeks/kendala baru (cek manual): $x\n";
        foreach (array_diff(array_keys($lb), array_keys($ln)) as $x) $sql .= "-- indeks/kendala dihapus (cek manual): $x\n";
        $sql .= "\n"; $ubah++;
    }
    $f = __DIR__ . "/laporan/skema-$stamp.sql"; file_put_contents($f, $sql);
    echo "\nSKEMA sik.sql: $baru tabel baru, $ubah tabel berubah" . (($baru + $ubah) ? " -> tools/laporan/skema-$stamp.sql  (JALANKAN di database sebelum jar baru dipakai!)" : "") . "\n";
} else echo "\nSKEMA sik.sql: tidak berubah.\n";

// ---------------------------------------------------------------- terapkan yang aman
if (!$opt['terapkan']) { echo "\n(Mode laporan. Tambahkan --terapkan untuk menerapkan kategori AMAN, MURNI, OTOMATIS, dan BARU.)\n"; exit(0); }
$bk = __DIR__ . "/laporan/cadangan-$stamp/";
$set = array_merge($kat['AMAN'], $kat['MURNI'], $kat['OTOMATIS']);
$setFlip = array_flip($set); $diterapkan = []; $lewat = [];
foreach ($set as $p) {                                    // aturan pasangan .java/.form
    if (preg_match('#^(.*)\.(java|form)$#', $p, $m)) {
        $other = $m[1] . '.' . ($m[2] === 'java' ? 'form' : 'java');
        // lewati hanya bila pasangannya JUGA diubah upstream tetapi tidak ikut diterapkan (KONFLIK/DILINDUNGI);
        // pasangan yang tak disentuh upstream tetap cocok dengan versi baru
        $pasanganBerubah = ($tBase[$other] ?? null) !== ($tNew[$other] ?? null);
        if (is_file($other) && $pasanganBerubah && !isset($setFlip[$other]) && !in_array($other, $kat['IDENTIK'], true)) { $lewat[] = $p; continue; }
    }
    $diterapkan[] = $p;
}
foreach ($kat['BARU'] as $p) $diterapkan[] = $p;
echo "\nMenerapkan " . count($diterapkan) . " file (dilewati karena pasangan .java/.form tidak lengkap: " . count($lewat) . ")...\n";
$tn2 = $tNew; $ok = 0; $changedJava = [];
foreach ($diterapkan as $p) {
    $sha = $tn2[$p] ?? null; if ($sha === null) continue;
    if (is_file($p)) { @mkdir(dirname($bk . $p), 0777, true); copy($p, $bk . $p); }
    $newb = blob_of($sha);
    $cur = is_file($p) ? file_get_contents($p) : '';
    if (in_array($p, $kat['OTOMATIS'], true)) {            // hasil gabungan tiga arah
        $baseb = blob_of($tBase[$p]);
        file_put_contents(tmpf('o.txt'), lf($cur)); file_put_contents(tmpf('b.txt'), lf($baseb)); file_put_contents(tmpf('n.txt'), lf($newb));
        exec('git merge-file -p --quiet ' . escapeshellarg(tmpf('o.txt')) . ' ' . escapeshellarg(tmpf('b.txt')) . ' ' . escapeshellarg(tmpf('n.txt')) . ' > ' . escapeshellarg(tmpf('m.txt')));
        $newb = file_get_contents(tmpf('m.txt'));
    }
    if (text_ext($p) && !is_bin($newb)) {                  // samakan akhir baris dengan file yang ada (atau CRLF untuk file baru Windows)
        $crlf = $cur !== '' ? substr_count($cur, "\r\n") * 2 > substr_count($cur, "\n") : false;
        $x = lf($newb); $newb = $crlf ? str_replace("\n", "\r\n", $x) : $x;
    }
    @mkdir(dirname($p), 0777, true); file_put_contents($p, $newb); $ok++;
    if (substr($p, -5) === '.java') $changedJava[] = $p;
}
echo "Diterapkan: $ok file. Cadangan file lama: tools/laporan/cadangan-$stamp/\n";
file_put_contents(__DIR__ . "/laporan/diterapkan-$stamp.txt", implode("\n", $diterapkan) . "\n");

echo "\nMerapikan pola baca setting/database.xml pada file yang diterapkan...\n";
$totR = 0; $tinjauR = [];
foreach ($diterapkan as $p) if (is_file($p)) rapikan_file($p, $totR, $tinjauR);
laporan_rapikan($totR, $tinjauR);
// KONFLIK ditinjau manual: ingatkan bila upstream membawa pola lama di file itu
foreach ($kat['KONFLIK'] as $p) {
    if (substr($p, -5) !== '.java' || !isset($tNew[$p])) continue;
    if (preg_match('/FileInputStream\(\s*"setting\/database\.xml"/', blob_of($tNew[$p]))) echo "  INGAT (KONFLIK): $p versi upstream membaca database.xml langsung; setelah digabung manual jalankan --rapikan-setting\n";
}

// ---------------------------------------------------------------- kompilasi
if ($opt['kompilasi'] && $changedJava) {
    echo "\nMenghitung pemanggil file yang berubah...\n";
    $names = []; foreach ($changedJava as $p) $names[basename($p, '.java')] = true;
    $alt = implode('|', array_map('preg_quote', array_keys($names)));
    $pat = '/(?<![A-Za-z0-9_])(' . $alt . ')(?![A-Za-z0-9_])/';
    $callers = [];
    $it = new RecursiveIteratorIterator(new RecursiveDirectoryIterator('src', FilesystemIterator::SKIP_DOTS));
    foreach ($it as $f) { $q = str_replace(BS, '/', $f->getPathname()); if (substr($q, -5) !== '.java' || in_array($q, $changedJava, true)) continue; if (preg_match($pat, file_get_contents($q))) $callers[] = $q; }
    $files = array_merge($callers, $changedJava);
    $outdir = sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'sinkron_kelas_' . $stamp; @mkdir($outdir, 0777, true);
    $cp = 'lib/commons-codec-1.12.jar;build/classes;lib/*;dist/lib/*';
    $listfile = tmpf('berkas.txt'); file_put_contents($listfile, implode("\n", array_map(function ($f) { return '"' . $f . '"'; }, $files)) . "\n");
    echo "Kompilasi " . count($changedJava) . " berubah + " . count($callers) . " pemanggil (bisa beberapa menit)...\n";
    $log = tmpf('javac.log');
    exec('javac -nowarn -encoding UTF-8 -J-Xmx4g -J-Xss1g -cp ' . escapeshellarg($cp) . ' -d ' . escapeshellarg($outdir) . ' -sourcepath src @' . escapeshellarg($listfile) . ' > ' . escapeshellarg($log) . ' 2>&1', $o, $rc);
    $txt = is_file($log) ? file_get_contents($log) : '';
    $err = preg_match_all('/error:/', $txt);
    echo $err === 0 && $rc === 0 ? "KOMPILASI BERSIH (0 error).\n" : "KOMPILASI: $err error (lihat $log):\n" . substr($txt, 0, 1500) . "\n";
    file_put_contents(__DIR__ . "/laporan/kompilasi-$stamp.log", $txt);
}
echo "\nSelesai. Setelah semua beres dan diuji, perbarui titik dasar:\n  git rev-parse " . $new . " > tools/BASE_UPSTREAM.txt\n";
