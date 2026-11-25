<?php
/**
 * snapshot-srs2.php - membuat komit snapshot proyek untuk repo cadangan privat `srs2`
 * (https://github.com/itrspar/srs2), dengan KREDENSIAL DIKOSONGKAN otomatis.
 *
 *   php tools/snapshot-srs2.php            bangun komit saja (tidak mengirim apa pun)
 *   php tools/snapshot-srs2.php --push     bangun lalu kirim sebagai fast-forward ke master srs2 (TANPA --force)
 *

 * - Akhir baris diperlakukan seperti `git add` biasa (autocrlf) agar konsisten dengan snapshot sebelumnya.
 * - Tidak menyentuh folder kerja maupun branch aktif (memakai indeks sementara).
 * - Induk komit = srs2/master, jadi riwayat snapshot berlanjut dan ukuran push kecil.
 * - File setting/database*.xml: semua nilai <entry> dikosongkan (kunci dipertahankan).
 * - Dikecualikan: JAR/ZIP di root, bc2026*, video/, dump besar, _backup_*, .claude/, *.bak, output.log, tools/laporan/.
 * - Berhenti (tidak membuat komit) bila di pohon hasil masih ada file setting/ berisi kredensial.
 */
ini_set('memory_limit', '3G');
chdir(dirname(__DIR__));
date_default_timezone_set('Asia/Jakarta');
$push = in_array('--push', $argv, true);
$baru = in_array('--baru', $argv, true);   // komit AKAR tanpa induk (riwayat dimulai ulang); tidak pernah mengirim, push dilakukan manual setelah diperiksa
$T = sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'snapshot_srs2_'; $t0 = time();
function sh($c) { return shell_exec($c); }

if ($baru) { $parent = ''; echo "Mode --baru: komit akar tanpa induk (tidak dikirim).\n"; }
else {
echo "Mengambil srs2/master (dangkal)...\n";
passthru('git fetch srs2 --depth=1 master 2>&1');
$parent = trim((string)sh('git rev-parse refs/remotes/srs2/master 2>&1'));
if (!preg_match('/^[0-9a-f]{40}$/', $parent)) { fwrite(STDERR, "srs2/master tidak ditemukan. Pastikan remote srs2 ada dan Anda sudah login GitHub.\n"); exit(2); }
echo "Induk: " . substr($parent, 0, 9) . "\n";
}

// Di setiap folder setting/ HANYA database.xml yang disertakan; varian lain (database2.xml, database - Copy.xml, databasesrv*.xml, database.ini, dst) dikecualikan.
$exclude = '#^_backup_|^bc2026|^video/|^[^/]+\.(jar|zip)$|^satu_sehat_kfa_master_detail\.sql$|^\.claude/|\.bak$|\.bak-[^/]*$|\.rar$|^output\.log$|^tools/laporan/|(^|/)setting/database(?!\.xml$)[^/]*$|(^|/)setting/anjunganmandiri\.xml$|^_snapshot_|^_tahap[0-9]*/|^_keamanan_webapps/|^report/src/#';
// webapps: hanya SATU folder (webapps/), kode + aset UI. 'webapps old/' dibuang. Data pengguna (unggahan foto/berkas pasien, cache, PDF, dst) dibuang.
$exclude .= '';
function webapps_ditolak($p) {
    // Di GitHub cukup SATU berkas SQL: sik.sql. Skrip SQL lain (migrasi, dump, referensi) tidak disertakan.
    if (preg_match('#\.sql$#i', $p) && !preg_match('#^(src|lib)/#', $p) && $p !== 'sik.sql') return 'SQL selain sik.sql';
    // varian webapps lain & folder data tingkat atas
    if (preg_match('#^(webapps old|webapps update[^/]*|tempfile|gambarradiologi|berkasklaim)/#', $p)) return 'folder data/varian webapps';
    if (preg_match('#^report/berkas_klaim_#', $p)) return 'PDF klaim pasien';
    if (preg_match('#(^|/)FPTemp\.BMP$|\.dcm$#i', $p)) return 'sidik jari/DICOM';
    // gambar penandaan pasien (nama berisi nomor rawat); templat kosongnya tetap disertakan
    if (strpos($p, 'imagefreehand/') === 0 && preg_match('#[0-9]{10,}[^/]*\.(jpe?g|png|gif)$#i', $p)) return 'gambar penandaan pasien';
    // unggahan di semua aplikasi web (kecuali kode Java)
    if (!preg_match('#^(src|lib)/#', $p) && preg_match('#/(upload|uploads)/#i', $p)) return 'unggahan';
    // aplikasi web: cache/temp, berkas data, gambar di luar aset UI
    if (!preg_match('#^(webapps|epasien|edokter|emcu|eeksekutif|wearable)/#', $p)) return false;
    if (preg_match('#/(upload|uploads|temp|tmp|cache|backup|backups)(/|$)#i', $p)) return 'cache/temp aplikasi web';
    if (preg_match('#(~|\.bak|\.log|\.dat|\.zip|\.rar|\.pdf|\.docx?|\.xlsx?|\.sql)$#i', $p)) return 'berkas data/cadangan';
    if (preg_match('#\.(jpe?g|png|gif|bmp|webp|tiff?)$#i', $p) && !preg_match('#/(assets|images|img|icons?|plugins|css|dist|fonts?|themes?|vendor|skins?)/#i', $p)
        && !preg_match('#^(webapps|epasien|edokter|emcu|eeksekutif|wearable)/[^/]+\.(jpe?g|png|gif)$#i', $p)) return 'gambar di luar aset UI';   // gambar tema di akar aplikasi web (mis. header-kanan.jpg) tetap disertakan
    return false;
}
// Aturan berbasis ISI: berkas data di luar src/lib yang memuat identitas pasien dibuang.
function pii_ditolak($p) {
    if (preg_match('#^(src|lib)/#', $p)) return false;
    if (!preg_match('#\.(html?|csv|wps|txt|iyem|json|sql|xlsx?)$#i', $p)) return false;
    $ukuran = @filesize($p); if ($ukuran === false || $ukuran > 120 * 1048576) return false;
    $s = file_get_contents($p);
    if (preg_match('/INSERT INTO [`"]?(pasien|reg_periksa|kamar_inap|resume_pasien|periksa_lab|pemeriksaan_ralan|rawat_jl_dr|diagnosa_pasien)[`"]?/i', $s)) return 'dump data pasien';
    $rawat = preg_match_all('#(?<![0-9])20[0-9]{2}/[0-9]{2}/[0-9]{2}/[0-9]{6}(?![0-9])#', $s);
    $nik = preg_match_all('#(?<![0-9])[0-9]{16}(?![0-9])#', $s);
    if (($rawat + $nik) === 0) return false;
    if (pii_publik_upstream($p, $s)) return false;                // identik dengan upstream = sudah publik di sana
    if (preg_match('#\.sql$#i', $p)) {                            // skrip SQL kecil: hapus INSERT berisi identitas, pertahankan CREATE TABLE
        if ($ukuran > 500 * 1024) {                                   // dump besar (mis. sik.sql): hapus per BARIS yang berupa INSERT berisi identitas
            $pol = '#^INSERT INTO\b.*(?:(?<![0-9])20[0-9]{2}/[0-9]{2}/[0-9]{2}/[0-9]{6}(?![0-9])|(?<![0-9])[0-9]{16}(?![0-9]))#';
            $eol = strpos($s, "\r\n") !== false ? "\r\n" : "\n"; $keep = []; $buang = 0;
            foreach (explode($eol, $s) as $ln) { if (preg_match($pol, $ln)) { $buang++; continue; } $keep[] = $ln; }
            $b2 = implode($eol, $keep);
            if (preg_match('#(?<![0-9])20[0-9]{2}/[0-9]{2}/[0-9]{2}/[0-9]{6}(?![0-9])#', $b2)) return 'SQL besar berisi identitas pasien';
            $GLOBALS['ganti_isi'][$p] = $b2; return 'SQL-dibersihkan';
        }
        $bersih = preg_replace('/^INSERT INTO\b[^;]*?(?:20[0-9]{2}\/[0-9]{2}\/[0-9]{2}\/[0-9]{6}|(?<![0-9])[0-9]{16}(?![0-9]))[^;]*;[ \t]*\r?\n?/ms', '', $s);
        if (preg_match('#(?<![0-9])20[0-9]{2}/[0-9]{2}/[0-9]{2}/[0-9]{6}(?![0-9])#', $bersih) || preg_match('#(?<![0-9])[0-9]{16}(?![0-9])#', $bersih)) return 'SQL berisi identitas pasien';
        $GLOBALS['ganti_isi'][$p] = $bersih; return 'SQL-dibersihkan';
    }
    return 'ekspor berisi identitas pasien';
}
function pii_publik_upstream($p, $s) {
    static $up = null; if ($up === null) $up = tree_up();
    if (!isset($up[$p])) return false;
    $t = sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'snapshot_srs2_up.tmp'; exec('git cat-file blob ' . $up[$p] . ' > ' . escapeshellarg($t));
    return str_replace("\r\n", "\n", (string)file_get_contents($t)) === str_replace("\r\n", "\n", $s);
}
// sik.sql untuk GitHub = struktur database LENGKAP: sik.sql upstream terbaru + tabel milik RS yang tidak ada di upstream,
// dengan baris INSERT berisi identitas pasien disaring (sisa data = data contoh/referensi).
function susun_sik_sql() {
    $T = sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'snapshot_srs2_sik.tmp';
    exec('git cat-file blob upstream/master:sik.sql > ' . escapeshellarg($T));
    $up = (string)file_get_contents($T);
    $eol = strpos($up, "\r\n") !== false ? "\r\n" : "\n";
    $pol = '#^INSERT INTO\b.*(?:(?<![0-9])20[0-9]{2}/[0-9]{2}/[0-9]{2}/[0-9]{6}(?![0-9])|(?<![0-9])[0-9]{16}(?![0-9]))#';
    $keep = []; foreach (explode($eol, $up) as $ln) { if (preg_match($pol, $ln)) continue; $keep[] = $ln; }
    $hasil = implode($eol, $keep);
    $cre = '/^CREATE TABLE `([^`]+)` \((.*?)\n\) ENGINE[^\n]*;/ms';
    $ada = []; if (preg_match_all($cre, str_replace("\r\n", "\n", $up), $m)) foreach ($m[1] as $n) $ada[$n] = true;
    $tambah = [];
    $sumber = array_merge(['sik.sql'], array_filter(glob('*.sql'), function ($f) { return $f !== 'sik.sql' && filesize($f) < 3000000; }));
    foreach ($sumber as $f) {
        $s = str_replace("\r\n", "\n", (string)file_get_contents($f));
        if (preg_match_all($cre, $s, $mm)) foreach ($mm[1] as $i => $n) if (!isset($ada[$n]) && !isset($tambah[$n])) $tambah[$n] = [$f, $mm[0][$i]];
    }
    if ($tambah) {
        $hasil .= $eol . $eol . '-- ===== Tabel tambahan milik RS (di luar upstream mas-elkhanza); struktur saja =====' . $eol;
        foreach ($tambah as $n => [$f, $ddl]) $hasil .= $eol . '-- sumber: ' . $f . $eol . str_replace("\n", $eol, $ddl) . $eol;
    }
    $sisa = preg_match_all('#(?<![0-9])20[0-9]{2}/[0-9]{2}/[0-9]{2}/[0-9]{6}(?![0-9])#', $hasil);
    echo "sik.sql disusun: " . count($ada) . " tabel upstream + " . count($tambah) . " tabel RS; pola nomor rawat tersisa: $sisa\n";
    if ($sisa > 0) { fwrite(STDERR, "BERHENTI: sik.sql hasil susunan masih memuat nomor rawat.\n"); exit(4); }
    return $hasil;
}
function tree_up() { $m = []; foreach (explode("\n", (string)sh('git ls-tree -r upstream/master')) as $l) { if ($l === '') continue; [$meta, $path] = explode("\t", $l, 2); $x = preg_split('/\s+/', $meta); if ($x[1] === 'blob') $m[$path] = $x[2]; } return $m; }
$raw = sh('git ls-files -z -c -o --exclude-standard'); $list = []; $tolak = []; $tolakContoh = []; $ganti_isi = [];
foreach (explode("\0", (string)$raw) as $p) {
    if ($p === '' || !is_file($p) || preg_match($exclude, $p)) continue;
    if ($p === 'sik.sql') { $ganti_isi[$p] = susun_sik_sql(); $tolak['sik.sql disusun ulang (struktur lengkap)'] = 1; $list[] = $p; continue; }
    $w = webapps_ditolak($p); if ($w === false) $w = pii_ditolak($p);
    if ($w === 'SQL-dibersihkan') { $tolak[$w] = ($tolak[$w] ?? 0) + 1; $tolakContoh[] = $p . '  (INSERT identitas dihapus, struktur dipertahankan)'; $list[] = $p; continue; }
    if ($w !== false) { $tolak[$w] = ($tolak[$w] ?? 0) + 1; if (strpos($w, 'identitas') !== false || strpos($w, 'dump') !== false) $tolakContoh[] = $p; continue; }
    $list[] = $p;
}
echo "File yang disertakan: " . count($list) . "\n";
if ($tolak) { echo "Dikecualikan:"; foreach ($tolak as $k => $v) echo "  [$k: $v]"; echo "\n"; }
if ($tolakContoh) { @mkdir(__DIR__ . '/laporan', 0777, true); file_put_contents(__DIR__ . '/laporan/dikecualikan-pasien.txt', implode("\n", $tolakContoh) . "\n"); echo "Daftar berkas berisi identitas pasien yang dibuang: tools/laporan/dikecualikan-pasien.txt (" . count($tolakContoh) . ")\n"; }
file_put_contents($T . 'list.txt', implode("\n", $list) . "\n");
$shas = explode("\n", trim((string)sh('git hash-object -w --stdin-paths < ' . escapeshellarg($T . 'list.txt'))));
if (count($shas) !== count($list)) { fwrite(STDERR, "Hash batch tidak cocok.\n"); exit(1); }

$blank = 0; $ipMask = 0; $entries = [];
foreach ($list as $i => $p) {
    $sha = $shas[$i];
    if (isset($ganti_isi[$p])) { file_put_contents($T . 'ganti.tmp', $ganti_isi[$p]); $sha = trim((string)sh('git hash-object -w ' . escapeshellarg($T . 'ganti.tmp'))); }
    if (preg_match('#(^|/)setting/(database[^/]*|databasesrv[^/]*)\.xml$#i', $p)) {
        $s = file_get_contents($p);
        $b = preg_replace('#(<entry key="[^"]*">)[^<]*(</entry>)#', '$1$2', $s);
        if ($b !== $s) { file_put_contents($T . 'blank.tmp', $b); $sha = trim((string)sh('git hash-object -w ' . escapeshellarg($T . 'blank.tmp'))); $blank++; }
    }
    // webapps: konfigurasi yang memuat kredensial -> nilai dikosongkan, struktur tetap
    if (preg_match('#^webapps/(conf/conf|inacbg/conf/wsinacbg[0-9]*)\.php$#', $p)) {
        $s = file_get_contents($p); $b = $s;
        $b = preg_replace('/(\$db_(?:hostname|username|password)\s*=\s*)(["\'])[^"\']*\2/', '$1""', $b);       // koneksi database
        $b = preg_replace('/(define\(\s*["\'][A-Za-z0-9_]+["\']\s*,\s*)(["\'])[^"\']*\2(\s*\))/', '$1""$3', $b);    // define('USERHYBRIDWEB', '...') dst
        $b = preg_replace('/(\$(?:keyRS|UrlWS)\s*=\s*)(["\'])[^"\']*\2/', '$1""', $b);                              // kunci & URL INA-CBG
        if ($b !== $s) { file_put_contents($T . 'blank.tmp', $b); $sha = trim((string)sh('git hash-object -w ' . escapeshellarg($T . 'blank.tmp'))); $blank++; }
    }
    // Alamat IP privat jaringan RS disamarkan (192.0.2.1 = rentang dokumentasi) pada berkas teks yang belum diubah di atas.
    if ($sha === $shas[$i] && preg_match('#\.(java|php|py|md|bat|cmd|ps1|txt|xml|properties|sh|js|json|ini|form|jrxml|html?|iyem|yml|conf|css)$#i', $p) && !preg_match('#^lib/#', $p)) {
        $s = (string)file_get_contents($p);
        $b = preg_replace('/(?<![0-9.])(?:10\.[0-9]{1,3}|192\.168|172\.(?:1[6-9]|2[0-9]|3[01])|169\.254)\.[0-9]{1,3}\.[0-9]{1,3}(?![0-9])/', '192.0.2.1', $s, -1, $nIP);
        if ($nIP > 0) { file_put_contents($T . 'blank.tmp', $b); $sha = trim((string)sh('git hash-object -w ' . escapeshellarg($T . 'blank.tmp'))); $ipMask++; }
    }
    $entries[] = "100644 $sha\t$p";
}
echo "File konfigurasi yang dikosongkan: $blank\n";
file_put_contents($T . 'idx.txt', implode("\n", $entries) . "\n");
putenv('GIT_INDEX_FILE=' . $T . 'index'); @unlink($T . 'index');
sh('git update-index --add --index-info < ' . escapeshellarg($T . 'idx.txt'));
$tree = trim((string)sh('git write-tree'));

// Pemindaian kebocoran: kunci kredensial yang masih berisi nilai di file setting/
$bocor = [];
foreach (explode("\n", trim((string)sh('git ls-tree -r --name-only ' . $tree))) as $p) {
    if (preg_match('#^webapps/(conf/conf|inacbg/conf/wsinacbg[0-9]*)\.php$#', $p)) {       // konfigurasi webapps harus sudah kosong
        $s = (string)sh('git show ' . escapeshellarg($tree . ':' . $p));
        if (preg_match('/\$db_(?:hostname|username|password)\s*=\s*["\'][^"\']+["\']|\$(?:keyRS|UrlWS)\s*=\s*["\'][^"\']+["\']|define\(\s*["\'][A-Za-z0-9_]+["\']\s*,\s*["\'][^"\']+["\']\s*\)/', $s) || preg_match('/["\'][0-9a-f]{32,}["\']/i', $s)) $bocor[] = $p;
        continue;
    }
    if (!preg_match('#(^|/)setting/[^/]+\.(xml|ini|properties)$#i', $p)) continue;
    $s = (string)sh('git show ' . escapeshellarg($tree . ':' . $p));
    if (preg_match('#<entry key="[^"]*(PAS|PASS|PASSWORD|SECRET|TOKEN|KEY|USER|CONSID)[^"]*">[^<]+</entry>#i', $s)) $bocor[] = $p;
    elseif (preg_match('#^(host|user|pass|password|passwd|secret|token|apikey|key)[a-z_]*[ \t]*=[ \t]*[^ \t\r\n]#mi', $s)) $bocor[] = $p;   // format .ini / .properties
}
putenv('GIT_INDEX_FILE');
if ($bocor) {
    fwrite(STDERR, "BERHENTI: masih ada kredensial berisi nilai di " . count($bocor) . " file setting/ (tidak dibuat komit):\n");
    foreach (array_slice($bocor, 0, 15) as $p) fwrite(STDERR, "  $p\n");
    fwrite(STDERR, "Tambahkan polanya ke bagian pengosongan di skrip ini atau ke daftar pengecualian.\n"); exit(3);
}
// Pemindaian pola: tidak boleh ada nilai kredensial MWL/Orthanc tertanam di kode (dulu admin/admin123 di DlgCariPermintaanRadiologi).
file_put_contents($T . 'pola.txt', "(MWL_API_(USERNAME|PASSWORD)|MWLAPI(USERNAME|PASSWORD)|(USER|PASS)APIORTHANC)[^;]*= *[\"][^\"]{2,}[\"]\n");
$ada = trim((string)sh('git grep -I -l -E -f ' . escapeshellarg($T . 'pola.txt') . ' ' . $tree . ' 2>&1'));
if ($ada !== '') { fwrite(STDERR, "BERHENTI: kredensial MWL/Orthanc tertanam di kode, atau pemindai gagal:\n" . $ada . "\n"); exit(5); }
echo "Pemindaian kredensial MWL/Orthanc di kode: bersih.\n";
$msg = "Snapshot " . date('d M Y') . ": SIMRS Khanza juli (tanpa kredensial)\n\nDibuat oleh tools/snapshot-srs2.php. File setting/database*.xml dikosongkan nilainya.\n";
file_put_contents($T . 'msg.txt', $msg);
$commit = trim((string)sh('git commit-tree ' . $tree . ' ' . ($parent === '' ? '' : '-p ' . $parent . ' ') . '-F ' . escapeshellarg($T . 'msg.txt')));
echo "Komit snapshot: " . substr($commit, 0, 9) . "  (" . (time() - $t0) . " detik)\n";
sh('git branch -f snapshot-srs2 ' . $commit);
echo "Branch lokal 'snapshot-srs2' menunjuk ke komit ini.\n";
if (!$push) { echo "\nBelum dikirim. Untuk mengirim (fast-forward, tanpa force):\n  php tools/snapshot-srs2.php --push\natau: git push srs2 $commit:refs/heads/master\n"; exit(0); }
echo "\nMengirim ke srs2/master (fast-forward)...\n";
passthru('git push srs2 ' . $commit . ':refs/heads/master 2>&1', $rc);
echo $rc === 0 ? "BERHASIL dikirim.\n" : "GAGAL (kode $rc). Tidak ada yang ditimpa.\n";
