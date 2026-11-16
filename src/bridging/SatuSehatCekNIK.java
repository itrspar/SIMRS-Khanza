/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/**
 *
 * @author khanzasoft
 */
public class SatuSehatCekNIK {
    /**
     * Batas waktu (detik) untuk panggilan HTTP di alur cek/daftar IHS (bundlePatientByNik,
     * postPatient, ambilWilayahDenganRetry429) -- supaya jaringan yang diam-diam mati gagal
     * cepat dengan pesan jelas, bukan menggantung tanpa batas dan menahan antrean IHS_EXECUTOR
     * di DlgPasien/DlgReg/DlgIGD. SENGAJA hanya dipakai di titik-titik itu, BUKAN di
     * tampilIDPasien()/tampilIDParktisi()/tampil() yang dipakai ~30 file bridging lain --
     * lihat ApiSatuSehat.getRestDenganTimeout() untuk penjelasan lengkap isolasinya.
     */
    private static final int TIMEOUT_IHS_DETIK = 20;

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
    private sekuel Sequel = new sekuel();
    private FileReader dataPropinsi,dataKabupaten,dataKecamatan,dataKelurahan;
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

    /**
     * Cari IHS pasien berdasarkan NIK - PENCARIAN SAJA, tidak pernah mendaftarkan pasien baru.
     *
     * Dipakai oleh puluhan kelas bridging (SatuSehatKirim*) untuk melampirkan referensi Patient
     * ke resource FHIR lain (Observation, MedicationRequest, dst), sering di dalam loop per baris
     * tabel. Sengaja TIDAK diubah jadi "cari-atau-daftarkan": alur pendaftaran Patient baru ke
     * SATUSEHAT (efek permanen, tidak bisa dibatalkan dari sisi RS) hanya boleh dipicu dari alur
     * yang disengaja di menu Pasien - lihat {@link #cekIHS(String)}/{@link #cekIHSAtauBuat(String)}
     * yang dipanggil khusus dari situ.
     */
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

    /**
     * Cari IHS Patient untuk satu baris kunjungan — dipakai SatuSehatKirimEncounter/
     * SatuSehatKirimVaksin supaya kunjungan bayi baru lahir (belum ber-NIK sendiri) tetap
     * mereferensikan Patient yang BENAR, bukan Patient/"" yang pasti ditolak SATUSEHAT.
     *
     * SENGAJA cek tabel satu_sehat_bayi_baru_lahir (key no_rawat) LEBIH DULU, baru jatuh ke
     * pencarian by-NIK biasa — bukan sebaliknya seperti pola "kalau NIK kosong baru cek bayi"
     * yang lazim di RS lain. Di SIMRS ini kolom pasien.no_ktp bayi baru lahir justru
     * SERING DIISI NIK IBU (bukan dikosongkan), jadi kalau urutannya dibalik, jalur bayi
     * TIDAK PERNAH kepakai — NIK-nya "kelihatan" valid padahal itu bukan Patient milik si bayi.
     * Mengecek no_rawat lebih dulu tidak bergantung sama sekali pada apa isi kolom no_ktp bayi.
     *
     * Dipilih explicit no_rawat (bukan otomatis dari nik kosong) sehingga hasilnya benar
     * baik pasien.no_ktp bayi dikosongkan MAUPUN diisi NIK ibu — dua-duanya kebiasaan yang
     * sah, tidak perlu diseragamkan di sisi pendaftaran pasien.
     */
    public String ihsPasienAtauBayi(String nik, String noRawat) {
        String ihsBayi = Sequel.cariIsi(
                "select ifnull(ihs_bayi,'') from satu_sehat_bayi_baru_lahir where no_rawat=?", noRawat);
        if (ihsBayi != null && !ihsBayi.trim().equals("")) {
            System.out.println("Notifikasi ihsPasienAtauBayi : IHS bayi baru lahir dipakai untuk "
                    + noRawat + " : " + ihsBayi.trim());
            return ihsBayi.trim();
        }
        return tampilIDPasien((nik == null) ? "" : nik.trim());
    }

    /**
     * true bila baris ini kemungkinan besar bayi baru lahir yang no_ktp-nya diisi NIK IBU (bukan
     * NIK-nya sendiri), dan bayi itu BELUM didaftarkan IHS-nya sendiri lewat menu Kirim Bayi Baru
     * Lahir. Dipakai SatuSehatKirimEncounter sebagai pengaman SEBELUM kirim: daripada diam-diam
     * memakai IHS ibunya lewat fallback tampilIDPasien() di ihsPasienAtauBayi() — Encounter jadi
     * salah nempel ke Patient ibu, bukan ke Patient bayi — petugas diberi tahu dulu supaya
     * mendaftarkan IHS bayi lebih dulu.
     *
     * Kriteria deteksinya PERSIS sama dengan sumber "NIK Pendaftaran" di
     * SatuSehatKirimBayiBaruLahir — sengaja disatukan di sini supaya tidak ada dua tempat yang
     * bisa berbeda pendapat soal "ini bayi atau bukan":
     *   1. Pasien ini punya record pasien_bayi (bukti lahir di RS ini lewat DlgIKBBayi).
     *   2. Ada pasien LAIN — perempuan, lahir >10 tahun lalu, ber-NIK sama — dan nm_ibu pasien
     *      ini persis sama dengan nama pasien lain itu (bukti dia memang ibunya, bukan sekadar
     *      kebetulan NIK sama — lihat catatan di SatuSehatKirimBayiBaruLahir soal false positive
     *      yang tertangkap 20 Agt 2026 kalau syarat ini dilonggarkan).
     *   3. Bayi ini belum punya IHS tersimpan dari kunjungan mana pun.
     *
     * Sengaja "curiga dulu, tidak asal-tebak": kalau kriteria di atas tidak terpenuhi (mis.
     * pasien dewasa biasa, atau bayi yang memang belum pernah didaftarkan lewat DlgIKBBayi),
     * method ini mengembalikan false dan ihsPasienAtauBayi() berjalan normal seperti biasa —
     * tidak ada perubahan perilaku untuk pasien yang bukan kandidat bayi.
     */
    public boolean perluDaftarBayiDulu(String noRawat) {
        Integer jml = Sequel.cariInteger(
                "select count(*) from reg_periksa rp "
                + "inner join pasien byp on byp.no_rkm_medis=rp.no_rkm_medis "
                + "inner join pasien_bayi pb on pb.no_rkm_medis=byp.no_rkm_medis "
                + "inner join pasien ibu on ibu.no_ktp=byp.no_ktp and ibu.no_rkm_medis<>byp.no_rkm_medis "
                + "     and ibu.jk='P' and ibu.tgl_lahir<date_sub(curdate(), interval 10 year) "
                + "     and upper(trim(byp.nm_ibu))=upper(trim(ibu.nm_pasien)) "
                + "where rp.no_rawat=? "
                + "  and not exists (select 1 from satu_sehat_bayi_baru_lahir sbl "
                + "                  inner join reg_periksa rp2 on rp2.no_rawat=sbl.no_rawat "
                + "                  where rp2.no_rkm_medis=byp.no_rkm_medis and ifnull(sbl.ihs_bayi,'')<>'')",
                noRawat);
        return jml != null && jml > 0;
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

    // ====================== CEK IHS PASIEN (khusus menu Pasien) ======================
    //
    // Semua di bawah ini SENGAJA terisolasi: hanya dipanggil dari DlgPasien (tombol "IHS" dan
    // trigger otomatis sesudah simpan/edit data pasien). tampilIDPasien() di atas TIDAK memakai
    // method-method ini, supaya 30-an kelas SatuSehatKirim* yang sudah berjalan tidak mendadak
    // ikut mendaftarkan Patient baru sebagai efek samping dari mengirim data klinis.

    /** Status hasil {@link #cekIHS(String)}. Dipisah supaya pemanggil bisa membedakan
     *  "tidak terdaftar di SATUSEHAT" dari "gagal menghubungi SATUSEHAT" — dua hal yang
     *  penanganannya berbeda (yang pertama perlu registrasi pasien, yang kedua perlu ulangi). */
    public static final String IHS_NIK_TIDAK_VALID  = "NIK_TIDAK_VALID";
    public static final String IHS_DITEMUKAN        = "DITEMUKAN";
    public static final String IHS_CACHE_COCOK      = "CACHE_COCOK";
    public static final String IHS_CACHE_DIPERBAIKI = "CACHE_DIPERBAIKI";
    public static final String IHS_TIDAK_DITEMUKAN  = "TIDAK_DITEMUKAN";
    public static final String IHS_GAGAL            = "GAGAL";

    /**
     * Hasil pencarian IHS pasien: id, status, pesan, plus data Patient APA ADANYA dari respons
     * server. Field data sengaja dibiarkan "" bila SATUSEHAT tidak mengirimkannya — respons
     * pencarian by NIK isinya bisa berbeda-beda, jadi yang ditampilkan ke petugas harus benar-benar
     * yang dibalikkan server, bukan tebakan.
     */
    public static class HasilIHS {
        /** IHS number bila ketemu, "" bila tidak. */
        public String ihs = "";
        /** Salah satu konstanta IHS_*. */
        public String status = "";
        public String pesan = "";
        /** true bila mapping NIK->IHS tersimpan di satu_sehat_ihs_patient setelah pengecekan ini. */
        public boolean tersimpanLokal = false;
        /**
         * true bila SATUSEHAT punya resource Patient untuk NIK ini tapi tidak ada satu pun yang
         * ber-identifier ihs-number (Patient provisional). Bukan "tidak terdaftar": NIK-nya sudah
         * dipakai di server, jadi pembuatan Patient baru harus dibatalkan supaya tidak jadi ganda.
         */
        public boolean adaTanpaIhs = false;

        // ---- data dari resource Patient (kosong bila tidak ada di respons) ----
        public String nama = "";
        public String gender = "";
        public String tglLahir = "";
        /** Nilai identifier NIK persis seperti dibalikkan server — biasanya bertopeng "################". */
        public String nikServer = "";
        /** "Aktif"/"Tidak aktif"/"" bila field active tidak dikirim. */
        public String aktif = "";

        /**
         * true bila IHS ini ditemukan untuk NIK tsb, tapi nama pemiliknya di SATUSEHAT (field
         * nama di atas) TIDAK MIRIP dengan nama pasien yang tersimpan di data pasien SIMRS untuk
         * NIK yang sama. Sinyal kuat NIK-nya salah orang -- mis. typo nomor peserta BPJS yang
         * ditarik lewat MnViaBPJSNoKartuActionPerformed lalu kebetulan menimpa NIK ke milik orang
         * lain yang SUDAH terdaftar di SATUSEHAT dari rumah sakit lain. Kasus ini TIDAK tertangkap
         * validasi server (nama_lengkap TIDAK SESUAI hanya berlaku saat MENDAFTARKAN Patient baru,
         * bukan saat NIK-nya sudah ada dan tinggal dicari) -- makanya perlu dibandingkan sendiri
         * di sini.
         */
        public boolean namaTidakCocok = false;
        /** Nama pasien di data SIMRS untuk NIK ini, dipakai membentuk pesan namaTidakCocok. */
        public String namaLokal = "";

        public boolean ada() {
            return !ihs.equals("");
        }
    }

    /**
     * Cari IHS number pasien berdasarkan NIK, sekaligus rawat cache lokal satu_sehat_ihs_patient.
     * TIDAK PERNAH mendaftarkan pasien baru — hanya {@link #cekIHSAtauBuat(String)}/
     * {@link #daftarkanPasien(String)} yang boleh melakukan itu.
     *
     * Pencarian by NIK ke server SELALU dilakukan dan menjadi satu-satunya sumber kebenaran:
     * cache hanya dipakai untuk tahu apakah mapping lokal sudah benar. Bila cache pernah salah
     * isi, ID milik pasien LAIN bisa lolos selamanya kalau hanya dicek "apakah Patient/{id} ada?".
     * NIK pada resource Patient dikembalikan BERTOPENG ("################") sehingga tidak bisa
     * dipakai memverifikasi — membandingkan id hasil pencarian by NIK adalah satu-satunya cara sahih.
     *
     * Cache TIDAK dihapus bila panggilan ke server gagal: kegagalan jaringan bukan bukti
     * bahwa mapping lokal salah.
     */
    public HasilIHS cekIHS(String nik) {
        HasilIHS hasil = new HasilIHS();
        nik = (nik == null) ? "" : nik.trim();

        // NIK wajib 16 digit numerik; SATUSEHAT selalu balas 400 untuk NIK malformed.
        if (!nik.matches("\\d{16}")) {
            hasil.status = IHS_NIK_TIDAK_VALID;
            hasil.pesan = "NIK harus 16 digit angka.";
            System.out.println("Notifikasi cekIHS : NIK tidak valid = '" + nik + "'");
            return hasil;
        }

        // Efisiensi: kalau mapping NIK->IHS SUDAH tersimpan lokal (satu_sehat_ihs_patient), tidak
        // perlu hit SATUSEHAT lagi. Method ini sekarang dipanggil luas -- tiap simpan/edit pasien,
        // checkin Mobile JKN, sampai batch kirim Encounter -- jadi mengecek ulang ke server untuk
        // NIK yang mapping-nya sudah pasti benar cuma buang kuota permintaan tanpa manfaat nyata,
        // dan menambah risiko kena limit (429) saat batch berjalan.
        //
        // KONSEKUENSI yang disadari: cache yang sudah ada TIDAK lagi divalidasi ulang ke server
        // (tidak ada lagi kesempatan "cache diperbaiki kalau salah"), dan cekKecocokanNama() tidak
        // jalan untuk NIK ini (perlu data nama segar dari server, yang di jalur ini sengaja tidak
        // diambil). Untuk NIK yang BELUM ada di cache, jalur di bawah tetap SELALU cek ke server
        // seperti biasa -- jadi pengaman itu masih penuh berlaku persis di titik yang paling
        // penting: saat mapping-nya baru pertama kali dibuat/ditemukan.
        String idCacheAwal = ambilCacheIhs(nik);
        if (!idCacheAwal.equals("")) {
            hasil.ihs = idCacheAwal;
            idpasien = idCacheAwal;
            hasil.status = IHS_CACHE_COCOK;
            hasil.tersimpanLokal = true;
            hasil.pesan = "IHS ditemukan di data lokal (tidak dicek ulang ke SATUSEHAT).";
            return hasil;
        }

        JsonNode bundle;
        try {
            bundle = bundlePatientByNik(nik);
        } catch (Exception e) {
            hasil.status = IHS_GAGAL;
            hasil.pesan = "Gagal menghubungi SATUSEHAT. Mapping lokal dibiarkan apa adanya."
                    + "\n\nSebabnya:\n" + ringkasError(e);
            System.out.println("Notifikasi cekIHS (NIK=" + nik + ") : " + e);
            return hasil;
        }

        JsonNode patient = pilihPatientBerIhs(bundle);
        if (patient == null && adaEntryPatient(bundle)) {
            hasil.adaTanpaIhs = true;
            System.out.println("Notifikasi cekIHS : NIK=" + nik + " punya entry Patient tapi tidak ada yang "
                    + "ber-identifier ihs-number. Sengaja tidak dipakai supaya id Patient provisional "
                    + "tidak ter-cache, dan pembuatan Patient baru dibatalkan.");
        }

        String idServer = (patient == null) ? "" : patient.path("id").asText();

        // idCacheAwal sudah dipastikan "" untuk sampai ke titik ini (kalau tidak, method ini
        // sudah kembali lebih dulu di short-circuit di atas) -- jadi tidak ada lagi kemungkinan
        // "cache ada tapi salah" untuk ditangani di sini, murni "belum ada cache" atau "sudah ada,
        // barusan disimpan".
        if (idServer.equals("")) {
            hasil.pesan = "Pasien tidak ditemukan di SATUSEHAT.";
            hasil.status = IHS_TIDAK_DITEMUKAN;
            return hasil;
        }

        hasil.ihs = idServer;
        idpasien = idServer;
        isiDataPatient(hasil, patient);
        cekKecocokanNama(hasil, nik);

        hasil.status = IHS_DITEMUKAN;
        hasil.tersimpanLokal = simpanCacheIhs(nik, idServer);
        hasil.pesan = hasil.tersimpanLokal
                ? "IHS ditemukan dan disimpan ke data lokal."
                : "IHS ditemukan, tetapi belum bisa disimpan lokal karena NIK ini belum ada "
                  + "di data pasien. Simpan dulu data pasiennya, lalu cek ulang.";
        return hasil;
    }

    /**
     * Salin data Patient dari respons server ke hasil. Setiap field dibiarkan "" bila tidak
     * dikirim server — tidak ada nilai default supaya petugas tidak salah membaca data kosong
     * sebagai data yang terkonfirmasi.
     */
    static void isiDataPatient(HasilIHS hasil, JsonNode patient) {
        if (patient == null) {
            return;
        }
        for (JsonNode nama : patient.path("name")) {
            String teks = nama.path("text").asText();
            if (!teks.equals("")) {
                hasil.nama = teks;
                break;
            }
        }
        String gender = patient.path("gender").asText();
        if (gender.equalsIgnoreCase("male")) {
            hasil.gender = "Laki-laki";
        } else if (gender.equalsIgnoreCase("female")) {
            hasil.gender = "Perempuan";
        } else {
            hasil.gender = gender;
        }
        hasil.tglLahir = patient.path("birthDate").asText();
        if (patient.has("active")) {
            hasil.aktif = patient.path("active").asBoolean() ? "Aktif" : "Tidak aktif";
        }
        for (JsonNode ident : patient.path("identifier")) {
            if (ident.path("system").asText().endsWith("/nik")) {
                hasil.nikServer = ident.path("value").asText();
                break;
            }
        }
    }

    /**
     * Bandingkan nama pemilik IHS di SATUSEHAT (hasil.nama) dengan nama pasien di data SIMRS
     * untuk NIK yang sama, dan tandai hasil.namaTidakCocok bila jauh berbeda. Dijalankan setiap
     * kali IHS ditemukan (bukan cuma saat mendaftarkan Patient baru) -- lihat catatan di
     * HasilIHS.namaTidakCocok untuk alasan lengkapnya: validasi server SATUSEHAT sendiri
     * ("nama_lengkap TIDAK SESUAI") hanya berlaku saat mendaftarkan Patient BARU, tidak berlaku
     * saat NIK-nya sudah punya Patient dan tinggal dicari -- jadi kasus NIK salah tempel (mis.
     * typo nomor peserta BPJS yang kebetulan menimpa ke NIK milik orang lain yang sudah
     * terdaftar di SATUSEHAT dari RS lain) tidak akan pernah ditolak server, harus dicek sendiri.
     *
     * Ambang batasnya sengaja LONGGAR (bukan exact match): variasi ejaan, gelar, urutan kata,
     * atau nama yang sebagian dipendekkan itu wajar dan BUKAN indikasi salah orang. Yang
     * ditangkap di sini cuma perbedaan yang JAUH -- ciri khas dua nama yang benar-benar berbeda.
     */
    private void cekKecocokanNama(HasilIHS hasil, String nik) {
        if (hasil.nama == null || hasil.nama.trim().equals("")) {
            return; // SATUSEHAT tidak mengirim nama -- tidak ada yang bisa dibandingkan
        }
        String namaLokal = Sequel.cariIsi("select nm_pasien from pasien where no_ktp=? limit 1", nik);
        if (namaLokal == null || namaLokal.trim().equals("")) {
            return; // NIK ini belum ada di data pasien SIMRS -- tidak ada yang bisa dibandingkan
        }
        hasil.namaLokal = namaLokal.trim();

        String a = normalNama(bersihkanGelar(namaLokal));
        String b = normalNama(hasil.nama);
        if (a.equals("") || b.equals("")) {
            return;
        }

        if (b.contains("*")) {
            // SATUSEHAT kadang membalikkan nama TERSAMAR demi privasi (mis. "HA** NO**"), sama
            // seperti NIK yang dibalikkan bertopeng "################". Jarak edit penuh terhadap
            // nama lokal yang utuh SELALU besar untuk nama tersamar ('*' tidak pernah sama dengan
            // huruf apa pun) -- salah tangkap TERUS MENERUS untuk pasien yang datanya justru benar.
            // Untuk kasus ini dibandingkan hanya bagian yang kelihatan (prefiks tiap kata sebelum
            // '*' pertama); kalau tidak bisa dibandingkan per kata dengan aman, tidak dituduh.
            if (!prefiksNamaTersamarCocok(a, b)) {
                hasil.namaTidakCocok = true;
                System.out.println("Notifikasi cekKecocokanNama : NIK=" + nik + " nama SIMRS='" + namaLokal
                        + "' vs nama SATUSEHAT (tersamar)='" + hasil.nama + "' -- prefiks tidak cocok, dicurigai beda orang.");
            }
            return;
        }

        int jarak = jarakEdit(a, b);
        int batasWajar = Math.max(a.length(), b.length()) / 2; // longgar: sampai separuh panjang nama
        if (jarak > batasWajar) {
            hasil.namaTidakCocok = true;
            System.out.println("Notifikasi cekKecocokanNama : NIK=" + nik + " nama SIMRS='" + namaLokal
                    + "' vs nama SATUSEHAT='" + hasil.nama + "' (jarak edit=" + jarak + ") -- dicurigai beda orang.");
        }
    }

    /**
     * true bila tiap kata nama tersamar (mis. "HA** NO**") prefiksnya (bagian sebelum '*' pertama)
     * cocok dengan awalan kata sepadan pada nama lokal -- atau bila jumlah kata TIDAK sepadan
     * sehingga tidak bisa dibandingkan per kata dengan aman (dianggap cocok, tidak dituduh --
     * lebih baik tidak memberi peringatan daripada salah tuduh berulang-ulang).
     */
    private static boolean prefiksNamaTersamarCocok(String namaLokal, String namaTersamar) {
        String[] kataLokal = namaLokal.split(" ");
        String[] kataTersamar = namaTersamar.split(" ");
        if (kataLokal.length != kataTersamar.length) {
            return true;
        }
        for (int i = 0; i < kataTersamar.length; i++) {
            String kata = kataTersamar[i];
            int posBintang = kata.indexOf('*');
            String prefiks = (posBintang < 0) ? kata : kata.substring(0, posBintang);
            if (prefiks.equals("")) {
                continue; // seluruh kata tertutup topeng -- tidak ada yang bisa dibandingkan
            }
            if (!kataLokal[i].startsWith(prefiks)) {
                return false;
            }
        }
        return true;
    }

    /** Mapping NIK->IHS yang tersimpan lokal; "" bila belum ada. */
    private String ambilCacheIhs(String nik) {
        String id = Sequel.cariIsi("select ihspasien from satu_sehat_ihs_patient where nikpasien=?", nik);
        return (id == null) ? "" : id.trim();
    }

    /**
     * Simpan mapping NIK->IHS. Mengembalikan false bila NIK belum ada di master pasien:
     * satu_sehat_ihs_patient.nikpasien punya foreign key ke pasien.no_ktp, jadi insert-nya
     * pasti ditolak constraint — dicek di depan supaya tidak jadi kegagalan diam-diam.
     */
    private boolean simpanCacheIhs(String nik, String ihs) {
        if (Sequel.cariInteger("select count(no_rkm_medis) from pasien where no_ktp=?", nik) <= 0) {
            System.out.println("Notifikasi cekIHS : NIK=" + nik + " belum ada di tabel pasien, "
                    + "mapping IHS tidak disimpan.");
            return false;
        }
        Sequel.queryu2("replace into satu_sehat_ihs_patient (nikpasien,ihspasien) values (?,?)",
                2, new String[]{nik, ihs});
        System.out.println("Notifikasi cekIHS : mapping disimpan. NIK=" + nik + ", IHS=" + ihs);
        return true;
    }

    // ====================== BUAT PATIENT BARU (khusus menu Pasien) ======================

    /** Patient baru berhasil dibuat di SATUSEHAT dan IHS-nya langsung dipakai. */
    public static final String IHS_DIBUAT             = "DIBUAT";
    /** Pembuatan dibatalkan karena data pasien di SIMRS belum layak kirim. */
    public static final String IHS_DATA_BELUM_LENGKAP = "DATA_BELUM_LENGKAP";
    /** Pembuatan sudah dicoba tapi ditolak server. */
    public static final String IHS_GAGAL_BUAT         = "GAGAL_BUAT";

    /**
     * Cari IHS; bila pasien memang belum terdaftar, daftarkan sekalian ke SATUSEHAT.
     *
     * Pembuatan HANYA dilakukan pada status {@link #IHS_TIDAK_DITEMUKAN}, yaitu ketika server
     * sudah menjawab dan jawabannya kosong. Status {@link #IHS_GAGAL} (token/jaringan/HTTP error)
     * sengaja TIDAK pernah memicu pembuatan: kalau tidak, satu gangguan jaringan sesaat akan
     * melahirkan Patient duplikat untuk pasien yang sebenarnya sudah punya IHS.
     */
    public HasilIHS cekIHSAtauBuat(String nik) {
        HasilIHS hasil = cekIHS(nik);
        if (!hasil.status.equals(IHS_TIDAK_DITEMUKAN)) {
            return hasil;
        }
        if (hasil.adaTanpaIhs) {
            hasil.pesan = "NIK ini sudah dipakai Patient provisional di SATUSEHAT (belum ber-IHS). "
                    + "Tidak dibuatkan Patient baru supaya tidak jadi data ganda.";
            return hasil;
        }
        return buatPatient((nik == null) ? "" : nik.trim(), hasil);
    }

    /**
     * Daftarkan pasien ke SATUSEHAT berdasarkan NIK, sumber datanya tabel pasien SIMRS.
     * Mengembalikan IHS number bila berhasil, "" bila tidak.
     *
     * Dipanggil sendiri hanya bila memang ingin memaksa pendaftaran; alur normal cukup lewat
     * {@link #cekIHSAtauBuat(String)} yang sudah memasang semua pengaman urutannya.
     */
    public String createPatientByNIK(String nik) {
        return daftarkanPasien(nik).ihs;
    }

    /**
     * Sama dengan {@link #createPatientByNIK(String)} tapi mengembalikan hasil lengkapnya
     * (status + pesan), supaya pemanggil dari UI bisa memberi tahu petugas apa yang harus
     * dibereskan ketika pendaftaran ditolak.
     */
    public HasilIHS daftarkanPasien(String nik) {
        return buatPatient((nik == null) ? "" : nik.trim(), new HasilIHS());
    }

    /**
     * Ringkasan data pasien SIMRS yang AKAN dikirim ke SATUSEHAT bila petugas menjawab "Ya" pada
     * dialog konfirmasi pendaftaran -- dipakai menampilkan pratinjau SEBELUM tombol itu ditekan,
     * supaya kekeliruan (nama salah ketik, tanggal lahir kosong, alamat belum diisi, dsb) bisa
     * ketahuan dan dibatalkan lebih dulu. Patient yang terlanjur terbit di SATUSEHAT dengan data
     * keliru tidak bisa dihapus dari sisi RS.
     *
     * Memakai ambilPasienLokal() yang sama persis dipakai buatPatient(), supaya yang ditampilkan
     * di sini benar-benar data yang akan dikirim, bukan perkiraan terpisah yang bisa meleset.
     */
    public String ringkasanDataUntukDidaftarkan(String nik) {
        DataPasien d = ambilPasienLokal(nik);
        if (d == null) {
            return "(Data pasien untuk NIK " + nik + " tidak ditemukan di SIMRS.)";
        }
        StringBuilder isi = new StringBuilder();
        isi.append("Nama          : ").append(d.nama.equals("") ? "(kosong)" : d.nama);
        if (!d.namaAsli.trim().equals(d.nama.trim()) && !d.namaAsli.trim().equals("")) {
            isi.append("\n                (tersimpan di SIMRS sebagai: ").append(d.namaAsli.trim()).append(")");
        }
        isi.append("\nNIK           : ").append(nik);
        isi.append("\nJenis Kelamin : ").append(d.jk.equals("P") ? "Perempuan" : d.jk.equals("L") ? "Laki-laki" : "(belum diisi)");
        isi.append("\nTanggal Lahir : ").append(d.tglLahir.equals("") ? "(belum diisi)" : d.tglLahir);
        isi.append("\nAlamat        : ").append(d.alamat.equals("") ? "(belum diisi)" : d.alamat);
        StringBuilder wilayah = new StringBuilder();
        for (String bagian : new String[]{d.namaKel, d.namaKec, d.namaKab, d.namaProp}) {
            if (bagian != null && !bagian.trim().equals("")) {
                if (wilayah.length() > 0) { wilayah.append(", "); }
                wilayah.append(bagian.trim());
            }
        }
        isi.append("\nWilayah       : ").append(wilayah.length() > 0 ? wilayah.toString() : "(belum diisi)");

        String kurang = d.yangKurang();
        if (!kurang.equals("")) {
            isi.append("\n\n!! PERBEDAAN/DATA BELUM LENGKAP: ").append(kurang)
               .append(".\nPendaftaran akan DITOLAK SATUSEHAT sampai ini dilengkapi di menu Pasien.");
        }
        return isi.toString();
    }

    /**
     * true bila NIK ini punya baris data pasien tersimpan di SIMRS (tabel pasien) -- dipakai
     * memutuskan apakah pratinjau pendaftaran ({@link #ringkasanDataUntukDidaftarkan}) punya
     * sesuatu yang bisa ditampilkan, sebelum menawarkan dialog "Daftarkan sekarang?" ke petugas.
     *
     * Perlu khusus untuk tombol "Cek IHS" MANUAL: berbeda dari pemicu otomatis sesudah
     * Simpan/Edit (yang selalu jalan SETELAH data tersimpan), tombol manual bisa ditekan petugas
     * kapan saja -- termasuk saat NIK baru diketik di form pasien BARU yang belum ditekan Simpan.
     * Pada saat itu tabel pasien belum punya barisnya, jadi ambilPasienLokal() akan selalu
     * kembali null biarpun datanya sudah kelihatan lengkap di layar.
     */
    public boolean adaDataLokal(String nik) {
        return ambilPasienLokal(nik) != null;
    }

    private HasilIHS buatPatient(String nik, HasilIHS hasil) {
        if (!nik.matches("\\d{16}")) {
            hasil.status = IHS_NIK_TIDAK_VALID;
            hasil.pesan = "NIK harus 16 digit angka.";
            return hasil;
        }

        DataPasien d = ambilPasienLokal(nik);
        if (d == null) {
            hasil.status = IHS_DATA_BELUM_LENGKAP;
            hasil.pesan = "NIK ini belum ada di data pasien SIMRS, jadi tidak ada yang bisa didaftarkan.";
            System.out.println("Notifikasi buatPatient : NIK=" + nik + " tidak ada di tabel pasien.");
            return hasil;
        }

        String kurang = d.yangKurang();
        if (!kurang.equals("")) {
            hasil.status = IHS_DATA_BELUM_LENGKAP;
            hasil.pesan = "Data pasien belum layak dikirim: " + kurang + ". Lengkapi dulu di menu pasien.";
            System.out.println("Notifikasi buatPatient : NIK=" + nik + " ditolak, " + kurang);
            return hasil;
        }

        KodeWilayah w = petakanWilayah(d);
        if (!w.lengkap()) {
            hasil.status = IHS_DATA_BELUM_LENGKAP;
            hasil.pesan = "Alamat pasien tidak bisa dipetakan ke kode wilayah Kemendagri (" + w.gagalDi
                    + "). Betulkan dulu alamatnya, jangan dikira-kira.";
            System.out.println("Notifikasi buatPatient : NIK=" + nik + " gagal petakan wilayah - " + w.gagalDi);
            return hasil;
        }

        try {
            String id = postPatient(bodyPatient(mapper, nik, d, w));
            if (id.equals("")) {
                hasil.status = IHS_GAGAL_BUAT;
                hasil.pesan = "SATUSEHAT menerima kiriman tapi tidak mengembalikan IHS number.";
                return hasil;
            }
            hasil.ihs = id;
            idpasien = id;
            hasil.status = IHS_DIBUAT;
            hasil.nama = d.nama;
            hasil.gender = d.jk.equals("P") ? "Perempuan" : "Laki-laki";
            hasil.tglLahir = d.tglLahir;
            hasil.tersimpanLokal = simpanCacheIhs(nik, id);
            hasil.pesan = "Pasien berhasil didaftarkan ke SATUSEHAT, IHS " + id + ".";
            System.out.println("Notifikasi buatPatient : NIK=" + nik + " -> IHS=" + id);
            return hasil;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            String badan = e.getResponseBodyAsString();
            hasil.status = IHS_GAGAL_BUAT;
            hasil.pesan = pesanPenolakan(badan, e.getStatusCode().value());
            System.out.println("Notifikasi buatPatient (NIK=" + nik + ") : " + e.getStatusCode()
                    + " - " + badan);
            return hasil;
        } catch (Exception e) {
            hasil.status = IHS_GAGAL_BUAT;
            hasil.pesan = "Gagal mendaftarkan pasien ke SATUSEHAT.\n\nSebabnya:\n" + ringkasError(e);
            System.out.println("Notifikasi buatPatient (NIK=" + nik + ") : " + e);
            return hasil;
        }
    }

    /**
     * Terjemahkan penolakan server jadi pesan yang bisa ditindaklanjuti petugas.
     *
     * Dua penolakan di bawah BUKAN soal payload — keduanya berarti pasien sebenarnya sudah ada,
     * jadi yang benar adalah mencarinya, bukan mengulang POST:
     *  - "Found duplicate ... Patient" (RuleNumber 20002) — NIK sudah punya Patient.
     *  - "Patient data exists..."      — NIK ada di Dukcapil tapi belum ter-index untuk cari by NIK.
     */
    static String pesanPenolakan(String badan, int kode) {
        String b = (badan == null) ? "" : badan;
        if (b.contains("Found duplicate") && b.contains("Patient")) {
            return "NIK ini telah memiliki data Patient di SATUSEHAT, namun\n"
                 + "tidak ditemukan pada saat pencarian berdasarkan NIK.\n\n"
                 + "Mohon lakukan pencarian manual menggunakan nama,\n"
                 + "tanggal lahir, dan jenis kelamin. Pasien tidak perlu\n"
                 + "didaftarkan ulang.";
        }
        if (b.contains("Patient data exists")) {
            return "NIK telah terdaftar di Dukcapil, namun belum dapat\n"
                 + "ditemukan melalui pencarian berdasarkan NIK.\n\n"
                 + "Mohon lakukan pencarian manual menggunakan nama,\n"
                 + "tanggal lahir, dan jenis kelamin. Pasien tidak perlu\n"
                 + "didaftarkan ulang.";
        }
        if (b.contains("Citizen Not Exists")) {
            return "NIK ini tidak ditemukan pada data kependudukan Dukcapil.\n"
                 + "Mohon periksa kembali KTP fisik pasien; kemungkinan\n"
                 + "besar NIK, nama, atau tanggal lahir yang tersimpan di\n"
                 + "SIMRS belum sesuai.\n\n"
                 + "Apabila setelah diperiksa NIK tersebut sudah benar,\n"
                 + "berarti data pasien memang belum tersinkronisasi ke\n"
                 + "Dukcapil pusat dan bukan merupakan hal yang dapat\n"
                 + "diperbaiki melalui aplikasi ini. Mohon tidak mengulangi\n"
                 + "pendaftaran secara berulang.";
        }
        if (b.contains("nama_lengkap TIDAK SESUAI")) {
            // Beda dari Citizen Not Exists: di sini NIK-nya DIKENALI Dukcapil, cuma teks nama
            // yang dikirim tidak persis sama dengan yang tercatat di sana. Sering kejadian pada
            // anak-anak: nama di Akta Kelahiran/KK kadang beda ejaan/urutan/kelengkapan dengan
            // yang diketik di kolom nm_pasien SIMRS.
            return "NIK dikenali oleh Dukcapil, namun nama pasien yang\n"
                 + "dikirimkan belum sesuai dengan nama yang tercatat\n"
                 + "pada data tersebut.\n\n"
                 + "Mohon periksa kembali kesesuaian ejaan nama pasien di\n"
                 + "SIMRS dengan Akta Kelahiran/Kartu Keluarga/KTP,\n"
                 + "terutama urutan kata, gelar, dan kelengkapan nama —\n"
                 + "perbedaan ini cukup sering terjadi pada pasien anak.\n\n"
                 + "Mohon perbaiki data terlebih dahulu pada menu Pasien\n"
                 + "sebelum melakukan pendaftaran kembali.";
        }
        if (b.contains("nik-ibu is not female")) {
            // Khusus pendaftaran bayi baru lahir lewat identifier nik-ibu. SATUSEHAT mengecek NIK
            // itu ke Dukcapil dan menolak bila pemiliknya bukan perempuan. Diverifikasi langsung
            // ke staging 20 Agt 2026: NIK yang secara konvensi "terlihat" perempuan (digit tanggal
            // lahir +40) pun tetap ditolak bila data kependudukan sebenarnya berkata lain — jadi
            // pesan ini tidak bisa disiasati dari bentuk NIK-nya.
            return "NIK yang dipakai sebagai NIK ibu bukan milik seorang\n"
                 + "perempuan menurut data kependudukan Dukcapil.\n\n"
                 + "Kemungkinan penyebabnya:\n"
                 + "1. Yang terisi NIK ayah/wali, bukan NIK ibu kandung.\n"
                 + "2. NIK ibu salah ketik sehingga jatuh ke orang lain.\n"
                 + "3. NIK yang diisi bersifat sementara/tidak sah.\n\n"
                 + "Mohon cocokkan kembali NIK ibu dengan KTP fisiknya,\n"
                 + "perbaiki pada data pasien, lalu daftarkan ulang.";
        }
        return "Pendaftaran ditolak oleh SATUSEHAT (HTTP " + kode + ").\n\n"
                + "Keterangan dari server:\n" + rincianPenolakan(b);
    }

    /**
     * Keterangan penolakan yang bisa dibaca petugas, diambil dari OperationOutcome milik server.
     *
     * Bila balasannya bukan JSON yang dikenal, isinya ditampilkan apa adanya dan dipotong supaya
     * kotak dialog tidak meledak.
     */
    static String rincianPenolakan(String badan) {
        String b = (badan == null) ? "" : badan.trim();
        if (b.equals("")) {
            return "(server tidak mengirim keterangan apa pun)";
        }
        StringBuilder s = new StringBuilder();
        try {
            JsonNode akar = new ObjectMapper().readTree(b);
            for (JsonNode issue : akar.path("issue")) {
                String teks = issue.path("details").path("text").asText();
                if (teks.equals("")) {
                    teks = issue.path("diagnostics").asText();
                }
                if (teks.equals("")) {
                    teks = issue.path("code").asText();
                }
                if (!teks.equals("")) {
                    if (s.length() > 0) {
                        s.append("\n");
                    }
                    s.append("- ").append(teks);
                }
            }
        } catch (Exception e) {
            // Balasan bukan OperationOutcome (mis. halaman error proxy). Bukan keanehan —
            // isinya tetap ditampilkan apa adanya di bawah, jadi tidak perlu dicatat.
        }
        String hasil = (s.length() > 0) ? s.toString() : b;
        return hasil.length() > 600 ? hasil.substring(0, 600) + " ..." : hasil;
    }

    /** Ringkasan exception untuk ditampilkan ke petugas tanpa membuka log. */
    public static String ringkasError(Throwable e) {
        String pesan = (e == null || e.getMessage() == null) ? "" : e.getMessage().trim();
        String jenis = (e == null) ? "Error" : e.getClass().getSimpleName();
        if (pesan.length() > 300) {
            pesan = pesan.substring(0, 300) + " ...";
        }
        return pesan.equals("") ? jenis : (jenis + ": " + pesan);
    }

    // ---------------------------------------------------------------- data lokal

    /** Data pasien dari SIMRS yang dibutuhkan untuk membentuk resource Patient. */
    static class DataPasien {
        String nama = "", jk = "", tglLahir = "", alamat = "", telepon = "", email = "", sttsNikah = "";
        String namaProp = "", namaKab = "", namaKec = "", namaKel = "";
        /** Nama sebelum dibersihkan; dipakai memeriksa bentuk "BY NY <nama ibu>". */
        String namaAsli = "";

        /** Daftar syarat yang belum terpenuhi; "" bila semua sudah beres. */
        String yangKurang() {
            StringBuilder s = new StringBuilder();
            if (nama.equals("")) {
                s.append("nama pasien kosong");
            }
            if (!jk.equals("L") && !jk.equals("P")) {
                if (s.length() > 0) { s.append(", "); }
                s.append("jenis kelamin belum diisi");
            }
            // SATUSEHAT menolak birthDate kosong maupun tanggal nol MySQL (0000-00-00).
            if (!tglLahir.matches("\\d{4}-\\d{2}-\\d{2}") || tglLahir.startsWith("0000")) {
                if (s.length() > 0) { s.append(", "); }
                s.append("tanggal lahir tidak sah");
            }
            if (alamat.equals("")) {
                if (s.length() > 0) { s.append(", "); }
                s.append("alamat kosong");
            }
            return s.toString();
        }
    }

    /**
     * Ambil data pasien lokal untuk satu NIK — dipakai buatPatient() untuk mengisi payload
     * pendaftaran ke SATUSEHAT.
     *
     * NIK bisa dipakai di LEBIH DARI SATU baris pasien: kasus paling umum, bayi baru lahir
     * didaftarkan pakai NIK ibunya sebelum punya NIK sendiri (mis. nm_pasien "BY NY YATI").
     * NIK itu SAH milik ibunya di Dukcapil, bukan milik bayinya. Kalau ada beberapa baris dengan
     * no_ktp yang sama, baris yang namanya TIDAK menunjuk pola "bayi" itulah yang harus dipakai
     * untuk pendaftaran — supaya nama+tanggal lahir+jenis kelamin yang dikirim benar-benar milik
     * pemilik sah NIK-nya, bukan bayinya. Sebelum ada auto-daftar (cekIHSAtauBuat), method ini
     * cuma dipakai lewat tampilIDPasien() yang murni cari (tidak pernah mendaftarkan apa pun),
     * jadi baris mana yang kepilih tidak pernah jadi soal. Sekarang bisa jadi soal: kalau
     * SELECT ... LIMIT 1 tanpa ORDER BY kebetulan mengembalikan baris si bayi, Patient baru akan
     * didaftarkan pakai NIK dewasa yang sah tapi tanggal lahir & jenis kelamin bayi — bisa ditolak
     * Dukcapil ("nama_lengkap TIDAK SESUAI"), atau kalau kebetulan lolos, jadi catatan permanen
     * yang keliru di rekam kesehatan nasional.
     */
    private DataPasien ambilPasienLokal(String nik) {
        DataPasien d = null;
        DataPasien kandidatCadangan = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            p = koneksi.prepareStatement(
                    "select ifnull(p.nm_pasien,'') nm_pasien, ifnull(p.jk,'') jk, "
                    + "ifnull(date_format(p.tgl_lahir,'%Y-%m-%d'),'') tgl_lahir, "
                    + "ifnull(p.alamat,'') alamat, ifnull(p.no_tlp,'') no_tlp, ifnull(p.email,'') email, "
                    + "ifnull(p.stts_nikah,'') stts_nikah, ifnull(pr.nm_prop,'') nm_prop, "
                    + "ifnull(kb.nm_kab,'') nm_kab, ifnull(kc.nm_kec,'') nm_kec, ifnull(kl.nm_kel,'') nm_kel "
                    + "from pasien p "
                    + "left join propinsi pr on pr.kd_prop=p.kd_prop "
                    + "left join kabupaten kb on kb.kd_kab=p.kd_kab "
                    + "left join kecamatan kc on kc.kd_kec=p.kd_kec "
                    + "left join kelurahan kl on kl.kd_kel=p.kd_kel "
                    + "where p.no_ktp=?");
            p.setString(1, nik);
            r = p.executeQuery();
            while (r.next()) {
                DataPasien kandidat = new DataPasien();
                kandidat.namaAsli = r.getString("nm_pasien");
                kandidat.nama = namaUntukKirim(kandidat.namaAsli);
                kandidat.jk = r.getString("jk").trim().toUpperCase();
                kandidat.tglLahir = r.getString("tgl_lahir").trim();
                kandidat.alamat = r.getString("alamat").trim();
                kandidat.telepon = r.getString("no_tlp").trim();
                kandidat.email = r.getString("email").trim();
                kandidat.sttsNikah = r.getString("stts_nikah").trim().toUpperCase();
                kandidat.namaProp = r.getString("nm_prop");
                kandidat.namaKab = r.getString("nm_kab");
                kandidat.namaKec = r.getString("nm_kec");
                kandidat.namaKel = r.getString("nm_kel");

                if (!namaMenunjukIbu(kandidat.namaAsli)) {
                    d = kandidat; // baris pemilik sah NIK ini ketemu, tidak perlu cek baris lain
                    break;
                }
                if (kandidatCadangan == null) {
                    kandidatCadangan = kandidat; // dipakai kalau ternyata SEMUA baris pola bayi
                }
            }
            if (d == null) {
                d = kandidatCadangan;
            }
        } catch (Exception e) {
            System.out.println("Notifikasi ambilPasienLokal (NIK=" + nik + ") : " + e);
            d = null;
        } finally {
            tutup(r, p);
        }
        return d;
    }

    /** Sapaan yang ditempelkan ke nama pasien di SIMRS, bukan bagian nama pada KTP. */
    private static final java.util.Set<String> SAPAAN = new java.util.HashSet<String>(
            java.util.Arrays.asList("NY", "TN", "AN", "NN", "SDR", "SDRI", "BY"));

    /**
     * Buang sapaan yang menempel di nama pasien, karena yang dicocokkan Dukcapil adalah nama
     * pada KTP.
     *
     * Khanza menaruhnya di BELAKANG dipisah koma ("FATIMATUZ ZAHRO,NY"). Sebagian kecil
     * menaruhnya di depan ("Ny. SITI") atau memisahnya dengan spasi saja, jadi ketiga bentuk itu
     * ditangani.
     *
     * Pengupasan hanya jalan bila potongannya PERSIS sapaan yang dikenal. Yang dibandingkan token
     * utuh, bukan akhiran huruf, sehingga nama seperti "IRFAN" atau "RAHMAWATI" tidak tersentuh.
     * Bila hasilnya jadi kosong, nama asli dikembalikan apa adanya — lebih baik mengirim nama
     * bersapaan daripada mengirim nama kosong.
     */
    /**
     * Nama yang dipakai untuk mendaftarkan pasien ke SATUSEHAT.
     *
     * Untuk bayi yang namanya masih menunjuk ibunya ("BY NY ANGGUN RAHMAWATI") sapaannya sengaja
     * TIDAK dikupas. Mengupasnya menyisakan nama ibu, dan nama itu akan menempel pada NIK bayi
     * tanpa terlihat keliru oleh siapa pun. Dikirim utuh, kekeliruannya kasat mata sehingga masih
     * bisa dikenali dan dibetulkan.
     */
    static String namaUntukKirim(String namaAsli) {
        String asli = (namaAsli == null) ? "" : namaAsli.trim();
        if (!namaMenunjukIbu(asli)) {
            return bersihkanGelar(asli);
        }
        String rapi = rapikanTandaBaca(buangPenandaKurung(asli));
        return rapi.equals("") ? asli : rapi;
    }

    /** Penanda administratif dalam kurung bukan bagian nama, mis. "(TIDAK DIPAKAI)", "(BATAL PRIKSA)". */
    private static String buangPenandaKurung(String nama) {
        String s = (nama == null) ? "" : nama.trim();
        s = s.replaceAll("\\s*\\([^)]*\\)", " ");
        // Kurung buka tanpa penutup berarti penandanya terpotong lebar kolom nm_pasien
        // varchar(40), mis. "FAIRUZ ...,AN (TIDAK DIPA". Sisanya ikut dibuang.
        int buka = s.indexOf('(');
        if (buka >= 0) {
            s = s.substring(0, buka);
        }
        return s.replaceAll("\\s+", " ").trim();
    }

    /** Buang pemisah yang menggantung di ujung, mis. "ABDUL AZIS," sesudah penanda dibuang. */
    private static String rapikanTandaBaca(String nama) {
        return nama.replaceAll("^[\\s.,]+", "").replaceAll("[\\s.,]+$", "").trim();
    }

    static String bersihkanGelar(String nama) {
        String asli = (nama == null) ? "" : nama.trim();
        // Dirapikan SEBELUM dan sesudah tiap lapis: koma menggantung ("... , AN,") membuat
        // potongan sesudah koma terakhir jadi kosong sehingga sapaannya lolos tak terkupas.
        String hasil = rapikanTandaBaca(buangPenandaKurung(asli));
        for (int i = 0; i < 3; i++) {
            String sesudah = rapikanTandaBaca(kupasSapaan(hasil));
            if (sesudah.equals("") || sesudah.equals(hasil)) {
                break;
            }
            hasil = sesudah;
        }
        hasil = rapikanTandaBaca(hasil);
        return hasil.equals("") ? asli : hasil;
    }

    /**
     * true bila nama pasien sebenarnya menunjuk IBUNYA ("BY NY SITI"), bukan nama bayi itu sendiri.
     *
     * Bentuk ini tidak boleh dikirim: sesudah sapaan dikupas yang tersisa adalah nama ibu, dan
     * nama itu akan menempel pada NIK bayi di rekam nasional.
     */
    static boolean namaMenunjukIbu(String namaAsli) {
        return normalNama(namaAsli).matches("^BY[\\s.,]+NY[\\s.,]+.*");
    }

    /** Satu lapis pengupasan; mengembalikan teks apa adanya bila tidak ada yang cocok. */
    private static String kupasSapaan(String nama) {
        int koma = nama.lastIndexOf(',');
        if (koma > 0 && sapaanMurni(nama.substring(koma + 1))) {
            return nama.substring(0, koma).trim();
        }
        int spasi = nama.lastIndexOf(' ');
        if (spasi > 0 && sapaanMurni(nama.substring(spasi + 1))) {
            return nama.substring(0, spasi).trim();
        }
        return nama.replaceFirst("(?i)^(NY|TN|NN|AN|SDR|SDRI|BY)\\.?[\\s,]+", "").trim();
    }

    /**
     * true bila potongan teks itu murni sapaan. Titik dan penanda administratif dalam kurung
     * ("NY (TIDAK DIPAKAI)") diabaikan supaya ikut terkupas bersama sapaannya.
     */
    private static boolean sapaanMurni(String bagian) {
        String s = normalNama(bagian).replace(".", "");
        s = s.replaceAll("\\s*\\([^)]*\\)\\s*", " ").trim();
        return SAPAAN.contains(s);
    }

    private void tutup(ResultSet r, PreparedStatement p) {
        try { if (r != null) { r.close(); } } catch (Exception e) { System.out.println("Notif : " + e); }
        try { if (p != null) { p.close(); } } catch (Exception e) { System.out.println("Notif : " + e); }
    }

    // ---------------------------------------------------------------- kode wilayah SATUSEHAT

    /**
     * Kode wilayah 4 tingkat versi SATUSEHAT sendiri. Wajib lengkap: SATUSEHAT menolak Patient yang
     * address.extension administrativeCode-nya tidak utuh.
     *
     * SENGAJA diambil live dari Master Wilayah API SATUSEHAT (masterdata/v1/{provinces,cities,
     * districts,sub-districts}), BUKAN dari ./cache/{propinsi,kabupaten,kecamatan,kelurahan}.iyem
     * yang dipakai fitur lain (Dukcapil/BPJS/dst). Insiden 19 Agt 2026, NIK 6103095311930001:
     * kode kecamatan/kelurahan di .iyem itu adalah kode BPS ("6105140"/"6105140004", persis sama
     * dengan data BPS resmi), tapi SATUSEHAT menjawab "Code not found ... administrative-area" —
     * kode SATUSEHAT sendiri (field "code" di respons Master Wilayah) ternyata berbeda dari
     * "bps_code" untuk level kecamatan ke bawah. Provinsi/kabupaten kebetulan sama sehingga lolos,
     * tapi kecamatan/kelurahan tidak bisa diasumsikan sama. Diperbaiki dengan menembak API-nya
     * langsung supaya kodenya selalu sinkron dengan yang SATUSEHAT sendiri kenali, tanpa mengubah
     * berkas .iyem yang masih dipakai fitur lain.
     */
    static class KodeWilayah {
        String provinsi = "", kabupaten = "", kecamatan = "", kelurahan = "", gagalDi = "";

        boolean lengkap() {
            return !kelurahan.equals("");
        }
    }

    /**
     * Petakan nama wilayah pasien ke kode SATUSEHAT lewat Master Wilayah API mereka.
     *
     * Pencocokannya EXACT dan BERHIERARKI — kabupaten harus anak provinsi yang sudah cocok,
     * kecamatan anak kabupaten, dan seterusnya. Begitu satu tingkat tidak dikenali atau kembar,
     * proses berhenti dan Patient tidak jadi dibuat. Tidak ada "ambil kelurahan pertama": alamat
     * karangan yang terlanjur masuk rekam medis nasional tidak bisa kita hapus sendiri.
     *
     * Satu pengecualian dari "tidak ada penebakan": bila TIDAK ADA yang cocok persis, dicari satu
     * kandidat termirip (jarak edit terkecil) dan PETUGAS DITANYA apakah itu yang dimaksud —
     * lihat {@link #saranWilayahMirip}. Ini bukan tebakan otomatis (tidak pernah dipakai tanpa
     * persetujuan), tapi juga tidak membiarkan typo kecil ("BEDUWAI" vs "Beduai" milik SATUSEHAT,
     * 20 Agt 2026) menggagalkan pendaftaran yang sebenarnya cuma beda satu huruf.
     *
     * Kegagalan JARINGAN (API down/token gagal) ditangkap di sini dan dilaporkan lewat gagalDi,
     * BUKAN dilempar — pemanggil (buatPatient) memperlakukan w.lengkap()==false sama saja baik
     * karena wilayah tidak dikenali maupun API sedang tidak bisa dihubungi, dan itu memang benar:
     * dua-duanya sama-sama alasan sah untuk tidak jadi mendaftarkan Patient.
     */
    KodeWilayah petakanWilayah(DataPasien d) {
        KodeWilayah w = new KodeWilayah();
        try {
            w.provinsi = wilayahCode("provinces", null, new String[]{aliasPropinsi(d.namaProp)});
            if (w.provinsi.equals("")) {
                w.provinsi = saranWilayahMirip("provinces", null, aliasPropinsi(d.namaProp), "Provinsi");
            }
            if (w.provinsi.equals("")) {
                w.gagalDi = "propinsi '" + d.namaProp.trim() + "' tidak dikenali Master Wilayah SATUSEHAT";
                return w;
            }
            // Nama kabupaten telanjang ("SEMARANG") ambigu: ada KABUPATEN dan KOTA dengan nama sama.
            // Karena itu tiap calon dicoba sampai kecamatannya ikut ketemu, bukan berhenti di calon
            // pertama.
            for (String calon : kandidatKabupaten(d.namaKab)) {
                String kodeKab = wilayahCode("cities", w.provinsi, new String[]{calon});
                if (kodeKab.equals("")) {
                    continue;
                }
                if (w.kabupaten.equals("")) {
                    w.kabupaten = kodeKab;      // simpan calon pertama sebagai jawaban terbaik sementara
                }
                String kodeKec = wilayahCode("districts", kodeKab, new String[]{d.namaKec});
                if (!kodeKec.equals("")) {
                    w.kabupaten = kodeKab;
                    w.kecamatan = kodeKec;
                    break;
                }
            }
            if (w.kabupaten.equals("")) {
                w.kabupaten = saranWilayahMirip("cities", w.provinsi, kandidatKabupaten(d.namaKab)[0], "Kabupaten/Kota");
            }
            if (w.kabupaten.equals("")) {
                w.gagalDi = "kabupaten/kota '" + d.namaKab.trim() + "' tidak dikenali Master Wilayah SATUSEHAT";
                return w;
            }
            if (w.kecamatan.equals("")) {
                // Kabupaten baru saja ditemukan lewat saranWilayahMirip di atas, atau kabupaten
                // cocok persis tapi kecamatannya sendiri yang tidak ketemu di bawahnya - coba lagi
                // exact match dulu sebelum menyarankan kemiripan.
                w.kecamatan = wilayahCode("districts", w.kabupaten, new String[]{d.namaKec});
            }
            if (w.kecamatan.equals("")) {
                w.kecamatan = saranWilayahMirip("districts", w.kabupaten, d.namaKec, "Kecamatan");
            }
            if (w.kecamatan.equals("")) {
                w.gagalDi = "kecamatan '" + d.namaKec.trim() + "' tidak ada di bawah "
                        + d.namaKab.trim() + " (Master Wilayah SATUSEHAT)";
                return w;
            }
            w.kelurahan = wilayahCode("sub-districts", w.kecamatan, new String[]{d.namaKel});
            if (w.kelurahan.equals("")) {
                w.kelurahan = saranWilayahMirip("sub-districts", w.kecamatan, d.namaKel, "Kelurahan/Desa");
            }
            if (w.kelurahan.equals("")) {
                w.gagalDi = "kelurahan/desa '" + d.namaKel.trim() + "' tidak ada di bawah kecamatan "
                        + d.namaKec.trim() + " (Master Wilayah SATUSEHAT)";
            }
        } catch (Exception e) {
            w.gagalDi = "gagal menghubungi Master Wilayah SATUSEHAT (" + ringkasError(e) + ")";
            System.out.println("Notifikasi petakanWilayah : " + e);
        }
        return w;
    }

    /** Satu baris Master Wilayah: kode SATUSEHAT, nama apa adanya (untuk ditampilkan ke petugas),
     *  dan kunci yang sudah dinormalkan (untuk dibandingkan). */
    private static class WilayahEntri {
        final String kode;
        final String namaAsli;
        final String kunci;

        WilayahEntri(String kode, String namaAsli, String kunci) {
            this.kode = kode;
            this.namaAsli = namaAsli;
            this.kunci = kunci;
        }
    }

    /**
     * Cache di memori per (tingkat, kode induk), supaya satu proses aplikasi tidak menembak Master
     * Wilayah API berulang-ulang untuk kabupaten/kecamatan yang sama. Dibagi antar instance
     * SatuSehatCekNIK (static) karena datanya bukan spesifik-instance.
     *
     * Lapis kedua (disk, lihat {@link #CACHE_DIR}) menutupi jarak antar proses: begitu aplikasi
     * ditutup lalu dibuka lagi, cache memori ini kosong lagi, tapi disk-nya masih ada — sehingga
     * pendaftaran pasien berikutnya tetap cepat tanpa harus menembak API dari nol lagi.
     */
    private static final Map<String, List<WilayahEntri>> CACHE_WILAYAH_LIVE = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Direktori cache disk KHUSUS Master Wilayah SATUSEHAT — sengaja TERPISAH dari
     * ./cache/{propinsi,kabupaten,kecamatan,kelurahan}.iyem yang dipakai fitur lain (isinya kode
     * BPS, beda dari kode SATUSEHAT — lihat catatan insiden 19 Agt 2026 di atas), supaya kedua
     * cache ini tidak pernah tertukar atau saling menimpa.
     */
    private static final String CACHE_DIR_WILAYAH = "./cache/satusehat_wilayah/";

    /** Wilayah administratif nyaris tidak pernah berubah, jadi cache dibuat awet (30 hari) —
     *  tetap bisa dipulihkan kapan saja dengan menghapus manual folder {@link #CACHE_DIR_WILAYAH}. */
    private static final long CACHE_WILAYAH_UMUR_MS = 30L * 24 * 60 * 60 * 1000;

    private static String berkasCacheWilayah(String tingkat, String indukCode) {
        String induk = (indukCode == null || indukCode.equals("")) ? "root" : indukCode;
        return CACHE_DIR_WILAYAH + tingkat + "_" + induk + ".iyem";
    }

    /**
     * Baca cache disk kalau ada dan belum kedaluwarsa; null kalau tidak ada/rusak/basi — pemanggil
     * tahu harus ambil live dari API bila null. Kegagalan baca TIDAK dianggap error fatal: cache
     * cuma optimisasi kecepatan, bukan sumber kebenaran, jadi cukup jatuh kembali ke API.
     */
    private List<WilayahEntri> bacaCacheWilayahDisk(String tingkat, String indukCode) {
        File berkas = new File(berkasCacheWilayah(tingkat, indukCode));
        if (!berkas.exists()) {
            return null;
        }
        if (System.currentTimeMillis() - berkas.lastModified() > CACHE_WILAYAH_UMUR_MS) {
            return null;
        }
        try {
            JsonNode akar;
            try (FileReader fr = new FileReader(berkas)) {
                akar = mapper.readTree(fr);
            }
            List<WilayahEntri> daftar = new ArrayList<>();
            for (JsonNode baris : akar.path("data")) {
                String kode = baris.path("kode").asText();
                String namaAsli = baris.path("nama").asText();
                String kunci = baris.path("kunci").asText();
                if (!kode.equals("") && !namaAsli.equals("")) {
                    daftar.add(new WilayahEntri(kode, namaAsli, kunci));
                }
            }
            return daftar;
        } catch (Exception e) {
            System.out.println("Notifikasi bacaCacheWilayahDisk : " + e);
            return null;
        }
    }

    /**
     * Simpan hasil live ke disk supaya proses berikutnya (bahkan sesudah aplikasi ditutup-buka
     * lagi) tidak perlu menembak Master Wilayah API dari nol. Kegagalan tulis TIDAK menggagalkan
     * pendaftaran pasien yang sedang berjalan — cache murni optimisasi kecepatan.
     */
    private void simpanCacheWilayahDisk(String tingkat, String indukCode, List<WilayahEntri> daftar) {
        try {
            File dir = new File(CACHE_DIR_WILAYAH);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            com.fasterxml.jackson.databind.node.ObjectNode akar = mapper.createObjectNode();
            com.fasterxml.jackson.databind.node.ArrayNode data = akar.putArray("data");
            for (WilayahEntri e : daftar) {
                com.fasterxml.jackson.databind.node.ObjectNode baris = data.addObject();
                baris.put("kode", e.kode);
                baris.put("nama", e.namaAsli);
                baris.put("kunci", e.kunci);
            }
            try (FileWriter fw = new FileWriter(berkasCacheWilayah(tingkat, indukCode))) {
                fw.write(mapper.writeValueAsString(akar));
            }
        } catch (Exception e) {
            System.out.println("Notifikasi simpanCacheWilayahDisk : " + e);
        }
    }

    /**
     * Base URL Master Wilayah, diturunkan dari URLFHIRSATUSEHAT() supaya otomatis ikut sandbox/
     * production sesuai konfigurasi yang sudah ada — tidak perlu setting baru di koneksiDB.
     * link contoh: https://api-satusehat.kemkes.go.id/fhir-r4/v1 -> .../masterdata/v1
     */
    private String masterdataBase() {
        int idx = link.indexOf("/fhir-r4");
        String host = (idx >= 0) ? link.substring(0, idx) : link;
        return host + "/masterdata/v1";
    }

    /**
     * Panggil GET Master Wilayah dan baca body, dengan penanganan khusus HTTP 429 (rate limit).
     * Spring versi lama di project ini (org.springframework.core-3.2.0.RELEASE, sebelum HttpStatus
     * punya konstanta TOO_MANY_REQUESTS) melempar IllegalArgumentException("No matching constant
     * for [429]") begitu server balas 429, alih-alih respons HTTP biasa — pesannya membingungkan
     * kalau dibiarkan apa adanya (insiden 20 Agt 2026: muncul di tengah pendaftaran pasien, sama
     * sekali tidak menjelaskan bahwa itu rate limit). Dicoba ulang beberapa kali dengan jeda makin
     * panjang (429 pada dasarnya transient), baru menyerah dengan pesan yang jelas.
     */
    private String ambilWilayahDenganRetry429(String url, HttpEntity<String> req) throws Exception {
        for (int percobaan = 1; percobaan <= 3; percobaan++) {
            try {
                return api.getRestDenganTimeout(TIMEOUT_IHS_DETIK).exchange(url, HttpMethod.GET, req, String.class).getBody();
            } catch (IllegalArgumentException e) {
                boolean kena429 = e.getMessage() != null && e.getMessage().contains("No matching constant for [429]");
                if (!kena429) {
                    throw e;
                }
                if (percobaan == 3) {
                    throw new Exception("SATUSEHAT membatasi jumlah permintaan Master Wilayah sesaat "
                            + "(rate limit HTTP 429). Coba lagi beberapa saat lagi.");
                }
                System.out.println("Notifikasi Master Wilayah : kena rate limit (HTTP 429), coba lagi ("
                        + percobaan + "/3)...");
                try {
                    Thread.sleep(800L * percobaan);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new Exception("Dibatalkan saat menunggu rate limit SATUSEHAT.");
                }
            }
        }
        throw new Exception("SATUSEHAT membatasi jumlah permintaan Master Wilayah sesaat "
                + "(rate limit HTTP 429). Coba lagi beberapa saat lagi.");
    }

    /**
     * Ambil (dan cache-kan) daftar satu tingkat wilayah di bawah satu induk, langsung dari Master
     * Wilayah API SATUSEHAT (v1, tidak berpaginasi per dokumentasi resminya). Dipakai baik untuk
     * pencocokan persis ({@link #wilayahCode}) maupun pencarian kemiripan ({@link #saranWilayahMirip}).
     */
    private List<WilayahEntri> daftarWilayahLive(String tingkat, String indukCode) throws Exception {
        String kunciCache = tingkat + "|" + ((indukCode == null) ? "" : indukCode);
        List<WilayahEntri> ada = CACHE_WILAYAH_LIVE.get(kunciCache);
        if (ada != null) {
            return ada;
        }

        List<WilayahEntri> dariDisk = bacaCacheWilayahDisk(tingkat, indukCode);
        if (dariDisk != null) {
            CACHE_WILAYAH_LIVE.put(kunciCache, dariDisk);
            return dariDisk;
        }

        String paramNama = tingkat.equals("cities") ? "province_codes"
                : tingkat.equals("districts") ? "city_codes"
                : tingkat.equals("sub-districts") ? "district_codes" : "";
        String param = (indukCode == null || indukCode.equals("") || paramNama.equals(""))
                ? "" : "?" + paramNama + "=" + indukCode;
        String url = masterdataBase() + "/" + tingkat + param;

        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity<String> req = new HttpEntity<String>(h);
        System.out.println("URL : " + url);
        String body = ambilWilayahDenganRetry429(url, req);
        System.out.println("JSON : " + body);

        List<WilayahEntri> daftar = new ArrayList<>();
        for (JsonNode baris : mapper.readTree(body).path("data")) {
            String kode = baris.path("code").asText().trim();
            String namaAsli = baris.path("name").asText().trim();
            if (kode.equals("") || namaAsli.equals("")) {
                continue;
            }
            daftar.add(new WilayahEntri(kode, namaAsli, kunciWilayah(namaAsli)));
        }
        CACHE_WILAYAH_LIVE.put(kunciCache, daftar);
        simpanCacheWilayahDisk(tingkat, indukCode, daftar);
        return daftar;
    }

    /** Kode dari entri yang kunci-nya persis sama; "" bila tidak ada, atau ada lebih dari satu
     *  kode berbeda dengan kunci yang sama (nama kembar — jangan ditebak, biar ditolak). */
    private static String cariKodePersis(List<WilayahEntri> daftar, String kunciDicari) {
        String cocok = null;
        for (WilayahEntri e : daftar) {
            if (e.kunci.equals(kunciDicari)) {
                if (cocok != null && !cocok.equals(e.kode)) {
                    return "";
                }
                cocok = e.kode;
            }
        }
        return (cocok == null) ? "" : cocok;
    }

    /** Kode wilayah pertama yang cocok persis di bawah satu induk; "" bila tidak ada atau kembar. */
    private String wilayahCode(String tingkat, String indukCode, String[] kandidat) throws Exception {
        List<WilayahEntri> daftar = daftarWilayahLive(tingkat, indukCode);
        for (String c : kandidat) {
            String v = cariKodePersis(daftar, kunciWilayah(c));
            if (!v.equals("")) {
                return v;
            }
        }
        // Jaga-jaga beda spasi ("GUNUNG PATI" vs "GUNUNGPATI"): bandingkan lagi tanpa spasi.
        for (String c : kandidat) {
            String kunciTanpaSpasi = kunciWilayah(c).replace(" ", "");
            for (WilayahEntri e : daftar) {
                if (e.kunci.replace(" ", "").equals(kunciTanpaSpasi)) {
                    return e.kode;
                }
            }
        }
        return "";
    }

    /**
     * Tidak ada yang cocok persis di tingkat ini. Semua entri diurutkan dari yang paling mirip
     * (jarak edit terkecil dari nama pasien):
     *
     * - Beda TIPIS (typo satu-dua huruf, mis. kecamatan "BEDUWAI" vs "Beduai" milik SATUSEHAT,
     *   insiden 20 Agt 2026) → cukup satu dialog konfirmasi Ya/Tidak ke petugas.
     * - Beda JAUH (bukan typo, tapi singkatan/kata berbeda — mis. kelurahan "SEI ILAI" vs
     *   "Sungai Ilai", insiden yang sama hari) → terlalu berisiko ditebak dari jarak edit saja
     *   ("SEI"→"SUNGAI" itu satu dari puluhan singkatan geografis umum yang tidak mungkin
     *   didaftar satu-satu di sini: KP/KAMPUNG, GN/GUNUNG, TG/TANJUNG, dst). Daripada menghafal
     *   pola singkatan, petugas SENDIRI yang tahu geografi setempat diberi daftar SEMUA pilihan di
     *   tingkat ini (terurut termirip dulu) untuk memilih — lihat {@link #pilihWilayahManual}.
     *
     * Kalau petugas menolak/membatalkan, atau daftarnya kosong, dikembalikan "" — sama seperti
     * tidak ketemu sama sekali, TIDAK pernah dipakai diam-diam.
     */
    private String saranWilayahMirip(String tingkat, String indukCode, String namaAsli, String label) throws Exception {
        List<WilayahEntri> daftar = daftarWilayahLive(tingkat, indukCode);
        if (daftar.isEmpty()) {
            return "";
        }
        String acuan = kunciWilayah(namaAsli);
        List<WilayahEntri> terurut = new ArrayList<>(daftar);
        terurut.sort((a, b) -> jarakEdit(acuan, a.kunci) - jarakEdit(acuan, b.kunci));
        WilayahEntri terbaik = terurut.get(0);
        int jarakTerbaik = jarakEdit(acuan, terbaik.kunci);

        if (jarakTerbaik > Math.max(2, acuan.length() / 4)) {
            return pilihWilayahManual(terurut, namaAsli, label);
        }

        int jawaban = JOptionPane.showConfirmDialog(null,
                label + " '" + namaAsli.trim() + "' tidak ditemukan persis di Master\n"
                + "Wilayah SATUSEHAT. Yang paling mendekati:\n\n"
                + "'" + terbaik.namaAsli + "' (kode " + terbaik.kode + ")\n\n"
                + "Gunakan ini sebagai kode wilayahnya?",
                "Kemiripan Nama Wilayah",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (jawaban == JOptionPane.YES_OPTION) {
            System.out.println("Notifikasi saranWilayahMirip : dipakai. " + label + " '" + namaAsli
                    + "' -> '" + terbaik.namaAsli + "' (" + terbaik.kode + "), jarak edit=" + jarakTerbaik);
            return terbaik.kode;
        }
        System.out.println("Notifikasi saranWilayahMirip : ditolak petugas. " + label + " '" + namaAsli
                + "' -> saran '" + terbaik.namaAsli + "' (" + terbaik.kode + ") tidak dipakai.");
        return "";
    }

    /**
     * Tidak ada kandidat yang cukup mirip untuk ditebak otomatis. Semua pilihan di tingkat ini
     * ditampilkan (sudah terurut termirip dulu oleh pemanggil) lewat dropdown bawaan JOptionPane —
     * petugas pilih sendiri, atau batalkan bila memang tidak ada yang cocok.
     */
    private String pilihWilayahManual(List<WilayahEntri> terurut, String namaAsli, String label) {
        String[] pilihan = new String[terurut.size()];
        for (int i = 0; i < terurut.size(); i++) {
            pilihan[i] = terurut.get(i).namaAsli;
        }
        Object dipilih = JOptionPane.showInputDialog(null,
                label + " '" + namaAsli.trim() + "' tidak ditemukan di Master Wilayah\n"
                + "SATUSEHAT dan tidak ada yang cukup mirip untuk disarankan\n"
                + "otomatis.\n\n"
                + "Silakan pilih yang benar dari daftar berikut (diurutkan dari\n"
                + "yang paling mendekati), atau batalkan bila memang tidak ada\n"
                + "yang cocok:",
                "Pilih " + label + " Manual",
                JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[0]);
        if (dipilih == null) {
            System.out.println("Notifikasi pilihWilayahManual : dibatalkan petugas. " + label + " '" + namaAsli + "'.");
            return "";
        }
        for (WilayahEntri e : terurut) {
            if (e.namaAsli.equals(dipilih)) {
                System.out.println("Notifikasi pilihWilayahManual : dipilih petugas. " + label + " '" + namaAsli
                        + "' -> '" + e.namaAsli + "' (" + e.kode + ")");
                return e.kode;
            }
        }
        return "";
    }

    /**
     * Jarak Levenshtein sederhana (jumlah minimal sisip/hapus/ganti huruf) antara dua teks, dipakai
     * {@link #saranWilayahMirip} untuk menilai seberapa mirip dua nama wilayah.
     */
    private static int jarakEdit(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] curr = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            curr[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int biaya = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + biaya);
            }
            int[] tukar = prev;
            prev = curr;
            curr = tukar;
        }
        return prev[b.length()];
    }

    static String normalNama(String s) {
        return (s == null) ? "" : s.trim().toUpperCase().replaceAll("\\s+", " ");
    }

    /**
     * Nama wilayah dinormalkan untuk pencocokan: huruf besar, tanda baca dibuang, spasi dirapikan.
     * Sengaja terpisah dari {@link #normalNama(String)} (dipakai juga membersihkan sapaan pada
     * nama pasien) supaya perubahan di sini tidak menyentuh logika sapaan yang sudah diuji hati-hati.
     */
    private static String normalWilayah(String s) {
        return normalNama(s).replaceAll("[.,]", "").replaceAll("\\s+", " ").trim();
    }

    /**
     * Kunci pencocokan yang tahan terhadap variasi cara menulis prefiks administratif — tanpa
     * perlu mendaftarkan tiap kombinasi satu-satu setiap kali ketemu ejaan baru. "KABUPATEN X",
     * "Kab. X", "KAB X", dan "KABUPATEN ADMINISTRASI X" semuanya dipetakan ke kunci yang sama;
     * begitu juga "KOTA X"/"KOTA ADMINISTRASI X".
     *
     * Diverifikasi 19 Agt 2026: Master Wilayah SATUSEHAT menulis "Kab. Sanggau" sedangkan data
     * pasien SIMRS menulis "KABUPATEN SANGGAU" — dua kunci itu berbeda tanpa normalisasi ini,
     * padahal wilayahnya sama.
     *
     * KAB dan KOTA SENGAJA tidak disatukan jadi satu kunci: nama yang sama ("Semarang") bisa jadi
     * dua wilayah yang benar-benar berbeda (Kabupaten Semarang vs Kota Semarang), jadi prefiksnya
     * tetap bagian dari kunci — hanya cara penulisannya yang diseragamkan.
     */
    private static String kunciWilayah(String nama) {
        String n = normalWilayah(nama);
        n = n.replaceFirst("^KAB(UPATEN)?(\\s+ADMINISTRASI)?\\s+", "KAB ");
        n = n.replaceFirst("^KOTA(\\s+ADMINISTRASI)?\\s+", "KOTA ");
        return n;
    }

    /** Nama propinsi versi SIMRS yang berbeda penulisan dengan daftar Kemendagri. */
    static String aliasPropinsi(String nama) {
        String n = normalNama(nama);
        if (n.equals("DKI JAKARTA") || n.equals("DKI") || n.equals("JAKARTA")) {
            return "DAERAH KHUSUS IBUKOTA JAKARTA";
        }
        if (n.equals("DI YOGYAKARTA") || n.equals("D.I. YOGYAKARTA") || n.equals("DIY")
                || n.equals("YOGYAKARTA")) {
            return "DAERAH ISTIMEWA YOGYAKARTA";
        }
        return n;
    }

    /**
     * Data pasien SIMRS kadang menyimpan nama kabupaten/kota telanjang ("DEMAK") tanpa prefiks
     * KABUPATEN/KOTA. Variasi cara MENULIS prefiksnya sendiri (KABUPATEN vs Kab. vs KAB, dengan/
     * tanpa "ADMINISTRASI") tidak perlu dipikirkan di sini lagi — itu tugas {@link #kunciWilayah}.
     * Yang masih harus diputuskan di sini cuma satu hal yang TIDAK bisa ditebak dari ejaan:
     * apakah nama telanjang itu kabupaten atau kota. Karena tidak tahu, dua-duanya dicoba —
     * kabupaten lebih dulu, sebab kota di SIMRS biasanya sudah ditulis dengan awalan "KOTA".
     */
    static String[] kandidatKabupaten(String nama) {
        String n = normalWilayah(nama).replaceFirst("^KAB\\s+", "KABUPATEN ");
        if (n.startsWith("KABUPATEN ") || n.startsWith("KOTA ")) {
            return new String[]{n};
        }
        return new String[]{"KABUPATEN " + n, "KOTA " + n};
    }

    // ---------------------------------------------------------------- payload & kiriman

    /**
     * Rakit resource Patient. Dibentuk lewat ObjectMapper, bukan sambung string, supaya nama atau
     * alamat yang memuat kutip/backslash/baris baru tidak merusak struktur JSON-nya.
     */
    static ObjectNode bodyPatient(ObjectMapper mapper, String nik, DataPasien d, KodeWilayah w) {
        ObjectNode p = mapper.createObjectNode();
        p.put("resourceType", "Patient");

        ObjectNode ident = p.putArray("identifier").addObject();
        ident.put("use", "usual");
        ident.put("system", "https://fhir.kemkes.go.id/id/nik");
        ident.put("value", nik);

        ObjectNode nama = p.putArray("name").addObject();
        nama.put("use", "official");
        nama.put("text", d.nama);
        String[] bagian = d.nama.split("\\s+", 2);
        nama.putArray("given").add(bagian[0]);
        nama.put("family", bagian.length > 1 ? bagian[1] : bagian[0]);

        // telecom hanya diisi bila datanya benar-benar ada; "-" di SIMRS berarti kosong.
        com.fasterxml.jackson.databind.node.ArrayNode telecom = p.putArray("telecom");
        if (adaIsi(d.telepon)) {
            ObjectNode t = telecom.addObject();
            t.put("system", "phone");
            t.put("value", d.telepon);
            t.put("use", "mobile");
        }
        if (adaIsi(d.email)) {
            ObjectNode t = telecom.addObject();
            t.put("system", "email");
            t.put("value", d.email);
            t.put("use", "home");
        }
        if (telecom.size() == 0) {
            p.remove("telecom");
        }

        p.put("gender", d.jk.equals("P") ? "female" : "male");
        p.put("birthDate", d.tglLahir);

        ObjectNode alamat = p.putArray("address").addObject();
        alamat.put("use", "home");
        alamat.putArray("line").add(d.alamat);
        alamat.put("city", d.namaKab.trim());
        alamat.put("country", "ID");
        ObjectNode ext = alamat.putArray("extension").addObject();
        ext.put("url", "https://fhir.kemkes.go.id/r4/StructureDefinition/administrativeCode");
        com.fasterxml.jackson.databind.node.ArrayNode kode = ext.putArray("extension");
        tambahKode(kode, "province", w.provinsi);
        tambahKode(kode, "city", w.kabupaten);
        tambahKode(kode, "district", w.kecamatan);
        tambahKode(kode, "village", w.kelurahan);

        ObjectNode kawin = p.putObject("maritalStatus").putArray("coding").addObject();
        kawin.put("system", "http://terminology.hl7.org/CodeSystem/v3-MaritalStatus");
        kawin.put("code", kodeStatusNikah(d.sttsNikah));

        ObjectNode wni = p.putArray("extension").addObject();
        wni.put("url", "https://fhir.kemkes.go.id/r4/StructureDefinition/citizenshipStatus");
        wni.put("valueCode", "WNI");

        p.put("multipleBirthInteger", 0);

        ObjectNode bahasa = p.putArray("communication").addObject();
        ObjectNode coding = bahasa.putObject("language").putArray("coding").addObject();
        coding.put("system", "urn:ietf:bcp:47");
        coding.put("code", "id-ID");
        bahasa.put("preferred", true);

        return p;
    }

    private static void tambahKode(com.fasterxml.jackson.databind.node.ArrayNode wadah,
                                   String url, String kode) {
        ObjectNode n = wadah.addObject();
        n.put("url", url);
        n.put("valueCode", kode);
    }

    private static boolean adaIsi(String s) {
        return s != null && !s.trim().equals("") && !s.trim().equals("-");
    }

    /**
     * enum stts_nikah SIMRS -> HL7 v3 MaritalStatus. JANDA dan DUDHA dipetakan ke W (Widowed),
     * bukan D — di HL7 huruf D berarti Divorced, arti yang berbeda dan tidak bisa kita pastikan
     * dari data SIMRS.
     */
    static String kodeStatusNikah(String stts) {
        String s = (stts == null) ? "" : stts.trim().toUpperCase();
        if (s.equals("MENIKAH")) {
            return "M";
        }
        if (s.equals("JANDA") || s.equals("DUDHA") || s.equals("DUDA")) {
            return "W";
        }
        return "S";
    }

    /** POST Patient. Body dikirim sebagai byte UTF-8: Spring versi lama memakai ISO-8859-1
     *  untuk String, yang merusak nama ber-aksen jadi tanda tanya. */
    private String postPatient(ObjectNode body) throws Exception {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity<byte[]> req = new HttpEntity<byte[]>(
                mapper.writeValueAsString(body).getBytes(StandardCharsets.UTF_8), h);
        System.out.println("URL : " + link + "/Patient");
        System.out.println("Request JSON : " + mapper.writeValueAsString(body));
        ResponseEntity<String> respon = api.getRestDenganTimeout(TIMEOUT_IHS_DETIK)
                .exchange(link + "/Patient", HttpMethod.POST, req, String.class);
        System.out.println("Result JSON : " + respon.getBody());
        return mapper.readTree(respon.getBody()).path("id").asText();
    }

    /**
     * Cari Patient di SATUSEHAT berdasarkan NIK, mengembalikan Bundle searchset APA ADANYA.
     * Bundle kosong berarti pasien tidak terdaftar; MELEMPAR exception bila panggilannya sendiri
     * gagal (token/jaringan/HTTP error). Perbedaan itu wajib dipertahankan: "tidak terdaftar" boleh
     * menghapus cache lokal dan boleh memicu pembuatan Patient baru, "gagal menghubungi server"
     * tidak boleh dua-duanya.
     */
    private JsonNode bundlePatientByNik(String nik) throws Exception {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity<String> req = new HttpEntity<String>(h);
        String url = link + "/Patient?identifier=https://fhir.kemkes.go.id/id/nik|" + nik;
        System.out.println("URL : " + url);
        String hasil = api.getRestDenganTimeout(TIMEOUT_IHS_DETIK).exchange(url, HttpMethod.GET, req, String.class).getBody();
        return mapper.readTree(hasil);
    }

    /** true bila Bundle hasil pencarian memuat minimal satu resource Patient ber-id. */
    static boolean adaEntryPatient(JsonNode bundle) {
        for (JsonNode list : bundle.path("entry")) {
            if (!list.path("resource").path("id").asText().equals("")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Pilih resource Patient dari Bundle searchset: HANYA entry yang benar-benar membawa
     * identifier ihs-number. Entry pertama belum tentu Patient definitif — bisa Patient
     * provisional yang tidak punya ihs-number, dan itulah yang bisa mencemari cache NIK->IHS.
     * Mengembalikan null bila tidak ada entry yang memenuhi syarat.
     */
    static JsonNode pilihPatientBerIhs(JsonNode bundle) {
        for (JsonNode list : bundle.path("entry")) {
            JsonNode resource = list.path("resource");
            if (resource.path("id").asText().equals("")) {
                continue;
            }
            for (JsonNode ident : resource.path("identifier")) {
                if (ident.path("system").asText().endsWith("/ihs-number")
                        && !ident.path("value").asText().equals("")) {
                    return resource;
                }
            }
        }
        return null;
    }
}
