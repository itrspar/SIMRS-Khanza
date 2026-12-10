<?php
// [juli] Kop nota bersama, mengikuti layout kop report Jasper:
// logo + nama PT (besar, tebal) di kiri, identitas RS (nama, alamat, kota/propinsi, kontak, email) di kanan.
// Sumber data: tabel setting (Set Aplikasi), termasuk kolom custom juli nama_pt.
if(!function_exists('kopNotaJuli')){
    function kopNotaJuli(){
        $s = mysqli_fetch_array(bukaquery("select setting.nama_instansi,setting.alamat_instansi,setting.kabupaten,setting.propinsi,setting.kontak,setting.email,setting.logo,setting.nama_pt from setting limit 1"));
        $e = function($v){ return htmlspecialchars((string)$v, ENT_QUOTES, 'UTF-8'); };
        $logo = !empty($s['logo']) ? "<img width='60' height='60' src='data:image/jpeg;base64,".base64_encode($s['logo'])."'/>" : "";
        return "<table width='100%' bgcolor='#ffffff' cellpadding='0' cellspacing='0' border='0' class='tbl_form'>
                    <tr>
                        <td width='64' valign='middle'>$logo</td>
                        <td valign='middle' style='padding-left:6px'>
                            <font color='000000' size='4' face='Tahoma'><b>".$e($s['nama_pt'])."</b></font>
                        </td>
                        <td width='30%' valign='middle' style='padding-left:10px'>
                            <font color='000000' size='2' face='Tahoma'><b>".$e($s['nama_instansi'])."</b><br/>
                                ".$e($s['alamat_instansi'])."<br/>
                                ".$e($s['kabupaten']).", ".$e($s['propinsi'])."<br/>
                                ".$e($s['kontak'])."<br/>
                                E-mail : ".$e($s['email'])."
                            </font>
                        </td>
                    </tr>
                </table>";
    }
}
?>
