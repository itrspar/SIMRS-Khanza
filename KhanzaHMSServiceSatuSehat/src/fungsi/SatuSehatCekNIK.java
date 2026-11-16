/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package fungsi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

/**
 *
 * @author khanzasoft
 */
public class SatuSehatCekNIK {
    private String link="",json="";
    public String birthDate="",province="",provincename="",city="",cityname="",district="",districtname="",village="",
                  villagename="",rt="",rw="",line="",postalCode="",gender="",noktp="",idpasien="",maritalStatus="",
                  name="",phone="",email="";
    private ApiSatuSehat api=new ApiSatuSehat();
    private HttpHeaders headers ;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private JsonNode root;
    private JsonNode response;
    private FileReader dataPropinsi,dataKabupaten,dataKecamatan,dataKelurahan;
    private sekuel Sequel = new sekuel();
    private final Connection koneksi = koneksiDB.condb();
        
    public SatuSehatCekNIK(){
        super();
        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }  
        
        try {
            dataPropinsi = new FileReader("./cache/propinsi.iyem");
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        } 
        
        try {
            dataKabupaten = new FileReader("./cache/kabupaten.iyem");
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        } 
        
        try {
            dataKecamatan= new FileReader("./cache/kecamatan.iyem");
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        } 
        
        try {
            dataKelurahan= new FileReader("./cache/kelurahan.iyem");
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        } 
    }
    
    public void tampil(String cari) {
        try{
            birthDate="";province="";provincename="";city="";cityname="";district="";districtname="";village="";villagename="";
            rt="";rw="";line="";postalCode="";gender="";noktp="";idpasien="";maritalStatus="";name="";phone="";email="";
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
            requestEntity = new HttpEntity(headers);
            System.out.println("URL : "+link+"/Patient?identifier=https://fhir.kemkes.go.id/id/nik|"+cari);
            json=api.getRest().exchange(link+"/Patient?identifier=https://fhir.kemkes.go.id/id/nik|"+cari, HttpMethod.GET, requestEntity, String.class).getBody();
            System.out.println("JSON : "+json);
            root = mapper.readTree(json);
            for(JsonNode list:root.path("entry")){
                idpasien=list.path("resource").path("id").asText();
                noktp=cari;
                try{
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
                    requestEntity = new HttpEntity(headers);
                    System.out.println("URL : "+link+"/Patient/"+idpasien);
                    json=api.getRest().exchange(link+"/Patient/"+idpasien, HttpMethod.GET, requestEntity, String.class).getBody();
                    System.out.println("JSON : "+json);
                    root = mapper.readTree(json);
                    gender = root.path("gender").asText().toLowerCase().equals("male")?"Laki-laki":"Perempuan";
                    birthDate = root.path("birthDate").asText();
                    maritalStatus = root.path("maritalStatus").path("text").asText().toLowerCase().equals("married")?"Menikah":"Belum Menikah";
                    for(JsonNode listname:root.path("name")){
                        name=listname.path("text").asText();
                    }
                    for(JsonNode listtelecom:root.path("telecom")){
                        if(listtelecom.path("system").asText().equals("phone")){
                            phone=listtelecom.path("value").asText();
                        }else if(listtelecom.path("system").asText().equals("email")){
                            email=listtelecom.path("value").asText();
                        }
                    }
                    for(JsonNode listaddress:root.path("address")){
                        line=listaddress.path("line").get(0).asText();
                        postalCode=listaddress.path("postalCode").asText();
                        for(JsonNode listextension:listaddress.path("extension")){
                            for(JsonNode listextensionextension:listextension.path("extension")){
                                if(listextensionextension.path("url").asText().equals("province")){
                                    province=listextensionextension.path("valueCode").asText();
                                }else if(listextensionextension.path("url").asText().equals("city")){
                                    city=listextensionextension.path("valueCode").asText();
                                }else if(listextensionextension.path("url").asText().equals("district")){
                                    district=listextensionextension.path("valueCode").asText();
                                }else if(listextensionextension.path("url").asText().equals("village")){
                                    village=listextensionextension.path("valueCode").asText();
                                }else if(listextensionextension.path("url").asText().equals("rt")){
                                    rt=listextensionextension.path("valueCode").asText();
                                }else if(listextensionextension.path("url").asText().equals("rw")){
                                    rw=listextensionextension.path("valueCode").asText();
                                }
                            }
                        }
                    }
                }catch(Exception e){
                    System.out.println("Notifikasi : "+e);
                }
                response = mapper.readTree(dataKelurahan).path("kelurahan");
                for(JsonNode listkelurahan:response){
                    if(listkelurahan.path("id").asText().toLowerCase().equals(village)&&listkelurahan.path("id_kecamatan").asText().equals(district)){
                        villagename=listkelurahan.path("nama").asText();
                    }
                }
                response = mapper.readTree(dataKecamatan).path("kecamatan");
                for(JsonNode listkcamatan:response){
                    if(listkcamatan.path("id").asText().toLowerCase().equals(district)&&listkcamatan.path("id_kabupaten").asText().equals(city)){
                        districtname=listkcamatan.path("nama").asText();
                    }
                }
                response = mapper.readTree(dataKabupaten).path("kabupaten");
                for(JsonNode listkabupaten:response){
                    if(listkabupaten.path("id").asText().toLowerCase().equals(city)&&listkabupaten.path("id_propinsi").asText().equals(province)){
                        cityname=listkabupaten.path("nama").asText();
                    }
                }
                response = mapper.readTree(dataPropinsi).path("propinsi");
                for(JsonNode listpropinsi:response){
                    if(listpropinsi.path("id").asText().toLowerCase().equals(province)){
                        provincename=listpropinsi.path("nama").asText();
                    }
                }
            }
            
            if(name.equals("")){
                try{
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
                    requestEntity = new HttpEntity(headers);
                    System.out.println("URL : "+link+"/Patient/"+cari);
                    json=api.getRest().exchange(link+"/Patient/"+cari, HttpMethod.GET, requestEntity, String.class).getBody();
                    System.out.println("JSON : "+json);
                    root = mapper.readTree(json);
                    idpasien=cari;
                    gender = root.path("gender").asText().toLowerCase().equals("male")?"Laki-laki":"Perempuan";
                    birthDate = root.path("birthDate").asText();
                    maritalStatus = root.path("maritalStatus").path("text").asText().toLowerCase().equals("married")?"Menikah":"Belum Menikah";
                    for(JsonNode listname:root.path("name")){
                        name=listname.path("text").asText();
                    }
                    for(JsonNode listtelecom:root.path("telecom")){
                        if(listtelecom.path("system").asText().equals("phone")){
                            phone=listtelecom.path("value").asText();
                        }
                        if(listtelecom.path("system").asText().equals("email")){
                            email=listtelecom.path("value").asText();
                        }
                    }
                    for(JsonNode listnoktp:root.path("identifier")){
                        if(listnoktp.path("system").asText().equals("https://fhir.kemkes.go.id/id/nik")){
                            noktp=listnoktp.path("value").asText();
                        }
                    }
                    for(JsonNode listaddress:root.path("address")){
                        line=listaddress.path("line").get(0).asText();
                        postalCode=listaddress.path("postalCode").asText();
                        for(JsonNode listextension:listaddress.path("extension")){
                            for(JsonNode listextensionextension:listextension.path("extension")){
                                if(listextensionextension.path("url").asText().equals("province")){
                                    province=listextensionextension.path("valueCode").asText();
                                }
                                if(listextensionextension.path("url").asText().equals("city")){
                                    city=listextensionextension.path("valueCode").asText();
                                }
                                if(listextensionextension.path("url").asText().equals("district")){
                                    district=listextensionextension.path("valueCode").asText();
                                }
                                if(listextensionextension.path("url").asText().equals("village")){
                                    village=listextensionextension.path("valueCode").asText();
                                }
                                if(listextensionextension.path("url").asText().equals("rt")){
                                    rt=listextensionextension.path("valueCode").asText();
                                }
                                if(listextensionextension.path("url").asText().equals("rw")){
                                    rw=listextensionextension.path("valueCode").asText();
                                }
                            }
                        }
                    }
                }catch(Exception e){
                    System.out.println("Notifikasi : "+e);
                }
                response = mapper.readTree(dataKelurahan).path("kelurahan");
                for(JsonNode listkelurahan:response){
                    if(listkelurahan.path("id").asText().toLowerCase().equals(village)&&listkelurahan.path("id_kecamatan").asText().equals(district)){
                        villagename=listkelurahan.path("nama").asText();
                    }
                }
                response = mapper.readTree(dataKecamatan).path("kecamatan");
                for(JsonNode listkcamatan:response){
                    if(listkcamatan.path("id").asText().toLowerCase().equals(district)&&listkcamatan.path("id_kabupaten").asText().equals(city)){
                        districtname=listkcamatan.path("nama").asText();
                    }
                }
                response = mapper.readTree(dataKabupaten).path("kabupaten");
                for(JsonNode listkabupaten:response){
                    if(listkabupaten.path("id").asText().toLowerCase().equals(city)&&listkabupaten.path("id_propinsi").asText().equals(province)){
                        cityname=listkabupaten.path("nama").asText();
                    }
                }
                response = mapper.readTree(dataPropinsi).path("propinsi");
                for(JsonNode listpropinsi:response){
                    if(listpropinsi.path("id").asText().toLowerCase().equals(province)){
                        provincename=listpropinsi.path("nama").asText();
                    }
                }
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        
        if(name.equals("")){
            JOptionPane.showMessageDialog(null,"Maaf, Belum Ada data di Server Satu Sehat");
        }
    }
    
    // ====================== IHS BAYI BARU LAHIR (otomatis, TANPA dialog) ======================
    //
    // Service ini jalan lewat Timer tanpa staf yang mengawasi (lihat frmUtama), jadi TIDAK BISA
    // menampilkan dialog konfirmasi seperti menu interaktif bridging.SatuSehatKirimBayiBaruLahir.
    // Bayi yang terdeteksi memenuhi syarat didaftarkan LANGSUNG secara otomatis, sama seperti
    // DlgPasien.cekAtauBuatIhsLatar() sudah lebih dulu mendaftarkan pasien dewasa otomatis tanpa
    // dialog. Kriteria deteksi & keamanannya PERSIS sama dengan versi bridging (menu manual) --
    // dokumentasi lengkap tiap syarat ada di sana; di sini diringkas supaya kedua tempat tidak
    // bisa berbeda pendapat soal "ini bayi atau bukan".
    //
    // Ditambahkan 20 Agt 2026 setelah audit menemukan seluruh 86 pemanggilan tampilIDPasien(NIK)
    // di service ini adalah versi lama yang bisa diam-diam mendaftarkan Encounter/Vaksin/dst bayi
    // ke Patient IBUNYA (kalau no_ktp bayi diisi NIK ibu dan ibunya sudah ber-IHS) -- tanpa ada
    // yang mengawasi untuk menyadarinya, karena service ini jalan otomatis setiap 4 jam/4 menit.

    /** Data pasien bayi yang dibutuhkan untuk mendaftarkannya via identifier nik-ibu. */
    private static class DataBayi {
        String noRawat = "", noRkmMedis = "", namaBayi = "", jk = "", tglLahir = "", nikIbu = "", namaIbu = "";
    }

    /**
     * Sama seperti bridging.SatuSehatCekNIK.ihsPasienAtauBayi() di project utama, TAPI otomatis
     * mendaftarkan bayi kalau memenuhi syarat -- bukan menunggu konfirmasi manual.
     *
     * Urutan: (1) cek satu_sehat_bayi_baru_lahir by no_rawat -- kalau sudah pernah didaftarkan,
     * baik lewat menu manual maupun oleh method ini sebelumnya, langsung dipakai. (2) kalau
     * belum & terdeteksi kandidat bayi (bukti pasien_bayi + nm_ibu cocok persis dengan nama
     * pasien perempuan dewasa ber-NIK sama -- lihat cariKandidatBayi()), coba daftarkan otomatis.
     * (3) kalau bukan kandidat bayi sama sekali, jalan seperti biasa: cari by NIK.
     *
     * Kegagalan mendaftarkan (Rule 10397, ditolak server, gagal jaringan) TIDAK menjatuhkan ke
     * pencarian by-NIK -- itu akan salah nempel ke Patient ibu. Resource ini dibiarkan gagal
     * bersih (idpasien "") supaya kegagalannya kelihatan di log, bukan diam-diam salah alamat.
     */
    public String ihsPasienAtauBayi(String nik, String noRawat) {
        String ihsBayi = Sequel.cariIsi(
                "select ifnull(ihs_bayi,'') from satu_sehat_bayi_baru_lahir where no_rawat=?", noRawat);
        if (ihsBayi != null && !ihsBayi.trim().equals("")) {
            return ihsBayi.trim();
        }

        DataBayi kandidat = cariKandidatBayi(noRawat);
        if (kandidat != null) {
            String ihsBaru = daftarkanBayiOtomatis(kandidat);
            if (ihsBaru != null && !ihsBaru.equals("")) {
                return ihsBaru;
            }
            System.out.println("Notifikasi ihsPasienAtauBayi : No.Rawat " + noRawat
                    + " kandidat bayi tapi gagal didaftarkan otomatis, dilewati (TIDAK jatuh ke IHS ibu).");
            return "";
        }

        return tampilIDPasien((nik == null) ? "" : nik.trim());
    }

    /**
     * Deteksi kandidat bayi: pasien ini punya record pasien_bayi (bukti lahir di RS ini lewat
     * DlgIKBBayi), dan nm_ibu-nya persis sama dengan nama pasien LAIN yang perempuan, lahir >10
     * tahun lalu, dan ber-NIK sama (bukti perempuan itu memang ibunya, bukan sekadar kebetulan
     * NIK sama -- syarat nama ini yang menutup false positive nama umum seperti "SITI"/"NURLAILA"
     * yang kebetulan lahir di tanggal sama, ditemukan 20 Agt 2026). Hanya dianggap kandidat kalau
     * bayi ini belum punya IHS dari kunjungan lain mana pun.
     */
    private DataBayi cariKandidatBayi(String noRawat) {
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            p = koneksi.prepareStatement(
                    "select rp.no_rawat,byp.no_rkm_medis,byp.nm_pasien,byp.jk,byp.tgl_lahir,byp.no_ktp,ibu.nm_pasien as nm_ibu "
                    + "from reg_periksa rp "
                    + "inner join pasien byp on byp.no_rkm_medis=rp.no_rkm_medis "
                    + "inner join pasien_bayi pb on pb.no_rkm_medis=byp.no_rkm_medis "
                    + "inner join pasien ibu on ibu.no_ktp=byp.no_ktp and ibu.no_rkm_medis<>byp.no_rkm_medis "
                    + "     and ibu.jk='P' and ibu.tgl_lahir<date_sub(curdate(), interval 10 year) "
                    + "     and upper(trim(byp.nm_ibu))=upper(trim(ibu.nm_pasien)) "
                    + "where rp.no_rawat=? "
                    + "  and not exists (select 1 from satu_sehat_bayi_baru_lahir sbl "
                    + "                  inner join reg_periksa rp2 on rp2.no_rawat=sbl.no_rawat "
                    + "                  where rp2.no_rkm_medis=byp.no_rkm_medis and ifnull(sbl.ihs_bayi,'')<>'') "
                    + "limit 1");
            p.setString(1, noRawat);
            r = p.executeQuery();
            if (r.next()) {
                DataBayi d = new DataBayi();
                d.noRawat = noRawat;
                d.noRkmMedis = r.getString("no_rkm_medis");
                d.namaBayi = r.getString("nm_pasien");
                d.jk = r.getString("jk");
                d.tglLahir = r.getString("tgl_lahir");
                d.nikIbu = r.getString("no_ktp");
                d.namaIbu = r.getString("nm_ibu");
                return d;
            }
        } catch (Exception e) {
            System.out.println("Notifikasi cariKandidatBayi (No.Rawat=" + noRawat + ") : " + e);
        } finally {
            try { if (r != null) { r.close(); } } catch (Exception e) { /* diabaikan */ }
            try { if (p != null) { p.close(); } } catch (Exception e) { /* diabaikan */ }
        }
        return null;
    }

    /**
     * multipleBirthInteger: 0 kalau tunggal, urutan (1,2,dst berdasarkan no_rkm_medis) kalau
     * terdeteksi sekelahiran -- kriteria PERSIS sama dengan bridging.SatuSehatKirimBayiBaruLahir:
     * nm_ibu + no_ktp + tgl_lahir sama menandakan kembar. NIK ikut dibandingkan (bukan cuma
     * nm_ibu+tanggal) karena pencocokan longgar terbukti salah menandai bayi dari ibu BERBEDA
     * yang kebetulan namanya sama sebagai kembar (insiden nyata 20 Agt 2026, diuji ke data: tiga
     * bayi "NURLAILA" ber-NIK ibu berbeda-beda salah terdeteksi kembar tiga sebelum diperbaiki).
     */
    private int urutanKelahiran(DataBayi d) {
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            p = koneksi.prepareStatement(
                    "select "
                    + "(select count(*) from pasien sx inner join pasien_bayi pbx on pbx.no_rkm_medis=sx.no_rkm_medis "
                    + " where upper(trim(sx.nm_ibu))=upper(trim(?)) and ifnull(sx.no_ktp,'')=? and sx.tgl_lahir=?) as jml, "
                    + "(select count(*) from pasien sy inner join pasien_bayi pby on pby.no_rkm_medis=sy.no_rkm_medis "
                    + " where upper(trim(sy.nm_ibu))=upper(trim(?)) and ifnull(sy.no_ktp,'')=? and sy.tgl_lahir=? "
                    + "   and sy.no_rkm_medis<=?) as urut");
            p.setString(1, d.namaIbu);
            p.setString(2, d.nikIbu);
            p.setString(3, d.tglLahir);
            p.setString(4, d.namaIbu);
            p.setString(5, d.nikIbu);
            p.setString(6, d.tglLahir);
            p.setString(7, d.noRkmMedis);
            r = p.executeQuery();
            if (r.next()) {
                int jml = r.getInt("jml");
                int urut = r.getInt("urut");
                return (jml > 1) ? urut : 0;
            }
        } catch (Exception e) {
            System.out.println("Notifikasi urutanKelahiran (No.RM=" + d.noRkmMedis + ") : " + e);
        } finally {
            try { if (r != null) { r.close(); } } catch (Exception e) { /* diabaikan */ }
            try { if (p != null) { p.close(); } } catch (Exception e) { /* diabaikan */ }
        }
        return 0;
    }

    /**
     * Coba daftarkan bayi otomatis (POST Patient via identifier nik-ibu). Mengembalikan IHS
     * kalau berhasil, "" kalau gagal (Rule 10397, ditolak server, error jaringan, dst) -- dicatat
     * ke konsol, TIDAK melempar exception supaya tidak menghentikan proses kirim resource lain
     * yang sedang berjalan dalam satu putaran service.
     */
    private String daftarkanBayiOtomatis(DataBayi d) {
        try {
            long umurHari;
            try {
                java.time.LocalDate lahir = java.time.LocalDate.parse(d.tglLahir.trim().substring(0, 10));
                umurHari = java.time.temporal.ChronoUnit.DAYS.between(lahir, java.time.LocalDate.now());
            } catch (Exception e) {
                umurHari = 0;
            }
            // Rule 10397: MPI menolak pendaftaran bayi via NIK ibu bila selisih birthDate >60 hari.
            // Disaring di sini supaya tidak menembak API dengan data yang sudah pasti ditolak.
            if (umurHari > 60) {
                System.out.println("Notifikasi daftarkanBayiOtomatis : No.Rawat " + d.noRawat
                        + " dilewati, umur " + umurHari + " hari (>60, Rule 10397). Bayi ini harus "
                        + "didaftarkan manual pakai NIK sendiri setelah akta/KK terbit.");
                return "";
            }

            int urutanLahir = urutanKelahiran(d);
            String jsonBadan = bodyPatientBayi(d, urutanLahir);

            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.add("Authorization", "Bearer " + api.TokenSatuSehat());
            System.out.println("URL : " + link + "/Patient (bayi otomatis, No.Rawat=" + d.noRawat + ")");
            System.out.println("Request JSON : " + jsonBadan);
            HttpEntity req = new HttpEntity(jsonBadan, h);
            String resp = api.getRest().exchange(link + "/Patient", HttpMethod.POST, req, String.class).getBody();
            System.out.println("Result JSON : " + resp);

            JsonNode akar = mapper.readTree(resp);
            String id = akar.path("id").asText();
            if (id.equals("")) {
                System.out.println("Notifikasi daftarkanBayiOtomatis : No.Rawat " + d.noRawat
                        + " gagal, SATUSEHAT tidak mengembalikan IHS. Respons: " + resp);
                return "";
            }

            boolean tersimpan = Sequel.queryu2tf(
                    "replace into satu_sehat_bayi_baru_lahir (no_rawat,ihs_bayi,tgl_kirim) values (?,?,now())",
                    2, new String[]{d.noRawat, id});
            if (!tersimpan) {
                // IHS sudah terbit di SATUSEHAT tapi gagal dicatat lokal -- harus terlihat, karena
                // tanpa catatan itu resource berikutnya untuk bayi ini tidak akan menemukan IHS-nya
                // dan bisa mencoba mendaftarkan ulang (data ganda).
                System.out.println("PENTING: IHS bayi " + id + " sudah terbit untuk No.Rawat "
                        + d.noRawat + " TETAPI GAGAL disimpan lokal ke satu_sehat_bayi_baru_lahir.");
                return "";
            }
            System.out.println("Notifikasi daftarkanBayiOtomatis : No.Rawat " + d.noRawat
                    + " -> IHS " + id + " (multipleBirthInteger=" + urutanLahir + ")");
            return id;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            System.out.println("Notifikasi daftarkanBayiOtomatis (No.Rawat=" + d.noRawat + ") : HTTP "
                    + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            return "";
        } catch (Exception e) {
            System.out.println("Notifikasi daftarkanBayiOtomatis (No.Rawat=" + d.noRawat + ") : " + e);
            return "";
        }
    }

    private String bodyPatientBayi(DataBayi d, int urutanLahir) {
        String jk = "P".equalsIgnoreCase(d.jk) ? "female" : "male";
        String tglLahir = d.tglLahir.trim().substring(0, Math.min(10, d.tglLahir.trim().length()));
        StringBuilder sb = new StringBuilder();
        sb.append("{\"resourceType\":\"Patient\",");
        sb.append("\"meta\":{\"profile\":[\"https://fhir.kemkes.go.id/r4/StructureDefinition/Patient\"]},");
        sb.append("\"identifier\":[{\"use\":\"official\",\"system\":\"https://fhir.kemkes.go.id/id/nik-ibu\",\"value\":\"").append(escJson(d.nikIbu)).append("\"}],");
        sb.append("\"name\":[{\"use\":\"official\",\"text\":\"").append(escJson(d.namaBayi)).append("\"}],");
        sb.append("\"gender\":\"").append(jk).append("\",");
        sb.append("\"birthDate\":\"").append(escJson(tglLahir)).append("\",");
        sb.append("\"multipleBirthInteger\":").append(urutanLahir).append(",");
        sb.append("\"address\":[{\"use\":\"home\",\"line\":[\"-\"],\"city\":\"").append(escJson(koneksiDB.KABUPATENSATUSEHAT())).append("\",")
          .append("\"postalCode\":\"").append(escJson(koneksiDB.KODEPOSSATUSEHAT())).append("\",\"country\":\"ID\",")
          .append("\"extension\":[{\"url\":\"https://fhir.kemkes.go.id/r4/StructureDefinition/administrativeCode\",\"extension\":[")
          .append("{\"url\":\"province\",\"valueCode\":\"").append(escJson(koneksiDB.PROPINSISATUSEHAT())).append("\"},")
          .append("{\"url\":\"city\",\"valueCode\":\"").append(escJson(koneksiDB.KABUPATENSATUSEHAT())).append("\"},")
          .append("{\"url\":\"district\",\"valueCode\":\"").append(escJson(koneksiDB.KECAMATANSATUSEHAT())).append("\"},")
          .append("{\"url\":\"village\",\"valueCode\":\"").append(escJson(koneksiDB.KELURAHANSATUSEHAT())).append("\"}")
          .append("]}]}]}");
        return sb.toString();
    }

    private static String escJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", " ").replace("\n", " ").replace("\t", " ");
    }

    public String tampilIDPasien(String cari) {
        idpasien="";
        try{
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
            requestEntity = new HttpEntity(headers);
            System.out.println("URL : "+link+"/Patient?identifier=https://fhir.kemkes.go.id/id/nik|"+cari);
            json=api.getRest().exchange(link+"/Patient?identifier=https://fhir.kemkes.go.id/id/nik|"+cari, HttpMethod.GET, requestEntity, String.class).getBody();
            System.out.println("JSON : "+json);
            root = mapper.readTree(json);
            for(JsonNode list:root.path("entry")){
                idpasien=list.path("resource").path("id").asText();
            }
        }catch(Exception e){
            idpasien="";
            System.out.println("Notifikasi : "+e);
        }
        return idpasien;
    }
    
    public String tampilIDParktisi(String cari) {
        idpasien="";
        try{
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
            requestEntity = new HttpEntity(headers);
            System.out.println("URL : "+link+"/Practitioner?identifier=https://fhir.kemkes.go.id/id/nik|"+cari);
            json=api.getRest().exchange(link+"/Practitioner?identifier=https://fhir.kemkes.go.id/id/nik|"+cari, HttpMethod.GET, requestEntity, String.class).getBody();
            System.out.println("JSON : "+json);
            root = mapper.readTree(json);
            response = root.path("entry");
            for(JsonNode list:response){
               idpasien=list.path("resource").path("id").asText();
            }
        }catch(Exception e){
            idpasien="";
            System.out.println("Notifikasi : "+e);
        }
        return idpasien;
    }
}
