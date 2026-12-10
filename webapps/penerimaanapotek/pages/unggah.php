<?php
    // Unggah berkas faktur penerimaan (JPG/PNG/PDF) dari aplikasi desktop tanpa webcam.
    // Auth: header username & password (sama dengan service hybrid lain). Hanya POST JSON.
    require_once('../../conf/conf.php');
    header("X-Robots-Tag: noindex", true);
    header("Content-Type: application/json");

    define('BATAS_BYTE', 5 * 1024 * 1024);

    function balas($kode, $pesan) {
        http_response_code($kode == 200 ? 200 : 201);
        echo json_encode(array('metadata' => array('message' => $pesan, 'code' => $kode)));
        exit;
    }

    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        balas(200, 'Service Unggah Berkas Faktur Penerimaan');
    }

    $header = array();
    foreach (apache_request_headers() as $k => $v) {
        $header[strtolower($k)] = $v;
    }
    if (empty($header['username']) || empty($header['password'])) {
        balas(201, 'Username dan Password wajib diisi');
    }
    if (!hash_equals((string)USERHYBRIDWEB, (string)$header['username']) ||
        !hash_equals((string)PASHYBRIDWEB, (string)$header['password'])) {
        balas(201, 'Username & Password salah..!!');
    }

    $decode = json_decode(trim(file_get_contents("php://input")), true);
    if (!is_array($decode) || empty($decode['file']) || empty($decode['nofaktur'])) {
        balas(201, 'File dan No.Faktur wajib diisi');
    }

    // No.Faktur: hanya huruf/angka/_/-, panjang wajar
    $nofaktur = (string)$decode['nofaktur'];
    if (!preg_match('/^[A-Za-z0-9_\-]{1,20}$/', $nofaktur)) {
        balas(201, 'No.Faktur tidak valid');
    }

    $data = base64_decode((string)$decode['file'], true);
    if ($data === false || strlen($data) < 8) {
        balas(201, 'Format berkas tidak valid');
    }
    if (strlen($data) > BATAS_BYTE) {
        balas(201, 'Ukuran berkas maksimal 5 MB');
    }

    // Jenis ditentukan dari isi berkas, bukan dari nama/ekstensi kiriman
    if (substr($data, 0, 3) === "\xFF\xD8\xFF") {
        $ext = 'jpg';
    } elseif (substr($data, 0, 8) === "\x89PNG\r\n\x1a\n") {
        $ext = 'png';
    } elseif (substr($data, 0, 5) === '%PDF-') {
        $ext = 'pdf';
    } else {
        balas(201, 'Berkas harus JPG, PNG atau PDF');
    }

    $konektor = bukakoneksi();

    $st = mysqli_prepare($konektor, "select 1 from pemesanan where no_faktur=?");
    mysqli_stmt_bind_param($st, "s", $nofaktur);
    mysqli_stmt_execute($st);
    mysqli_stmt_store_result($st);
    if (mysqli_stmt_num_rows($st) === 0) {
        mysqli_close($konektor);
        balas(201, 'No.Faktur tidak ditemukan');
    }
    mysqli_stmt_close($st);

    $folder = __DIR__ . '/upload/';
    foreach (array('jpg', 'jpeg', 'png', 'pdf') as $e) {
        if (is_file($folder . $nofaktur . '.' . $e)) {
            @unlink($folder . $nofaktur . '.' . $e);
        }
    }
    $namafile = $nofaktur . '.' . $ext;
    if (file_put_contents($folder . $namafile, $data) === false) {
        mysqli_close($konektor);
        balas(201, 'Gagal menyimpan berkas, periksa permission folder upload');
    }

    $path = 'pages/upload/' . $namafile;
    $st = mysqli_prepare($konektor, "delete from bukti_pemesanan where no_faktur=?");
    mysqli_stmt_bind_param($st, "s", $nofaktur);
    mysqli_stmt_execute($st);
    mysqli_stmt_close($st);
    $st = mysqli_prepare($konektor, "insert into bukti_pemesanan(no_faktur,photo) values(?,?)");
    mysqli_stmt_bind_param($st, "ss", $nofaktur, $path);
    $ok = mysqli_stmt_execute($st);
    mysqli_stmt_close($st);
    mysqli_close($konektor);

    if (!$ok) {
        balas(201, 'Gagal menyimpan data berkas');
    }
    balas(200, 'Berkas berhasil diunggah');
?>
