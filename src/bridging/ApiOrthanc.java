package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.koneksiDB;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.commons.codec.binary.Base64;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 *
 * @author windiartonugroho
 */
public class ApiOrthanc {
    private HttpHeaders headers ;
    private JsonNode root;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    private SSLContext sslContext;
    private SSLSocketFactory sslFactory;
    private Scheme scheme;
    private HttpComponentsClientHttpRequestFactory factory;
    private String auth,authEncrypt,requestJson;
    private byte[] encodedBytes;
    private int i=1;
    
    public ApiOrthanc(){
        try {
            auth=koneksiDB.USERORTHANC()+":"+koneksiDB.PASSORTHANC();
            encodedBytes = Base64.encodeBase64(auth.getBytes());
            authEncrypt= new String(encodedBytes);
        } catch (Exception ex) {
            System.out.println("Notifikasi : "+ex);
        }
    }
    
    public String Auth(){
        return authEncrypt;
    }
    
    public JsonNode AmbilSeries(String Norm,String Tanggal1,String Tanggal2){
        System.out.println("Percobaan Mengambil Photo Pasien : "+Norm);
        try{
            headers = new HttpHeaders();
            System.out.println("Auth : "+authEncrypt);
            headers.add("Authorization", "Basic "+authEncrypt);
            requestJson = "{"+
                              "\"Level\": \"Study\","+
                              "\"Expand\": true,"+
                              "\"Query\": {"+
                                   "\"StudyDate\": \""+Tanggal1+"-"+Tanggal2+"\","+
                                   "\"PatientID\": \""+Norm+"\""+
                              "}"+
                          "}";
            System.out.println("Request JSON : "+requestJson);
            requestEntity = new HttpEntity(requestJson,headers);
            System.out.println("URL : "+koneksiDB.URLORTHANC()+":"+koneksiDB.PORTORTHANC()+"/tools/find");
            requestJson=getRestDenganTimeout(30).exchange(koneksiDB.URLORTHANC()+":"+koneksiDB.PORTORTHANC()+"/tools/find", HttpMethod.POST, requestEntity, String.class).getBody();
            System.out.println("Result JSON : "+requestJson);
            root = mapper.readTree(requestJson);
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
            JOptionPane.showMessageDialog(null,"Gagal mengambil data dari Orthanc, silahkan hubungi administrator ..!!");
        }
        return root;
    }
    
    /**
     * Daftar study milik pasien pada rentang tanggal, sebagai ringkasan untuk dialog
     * pemilihan manual di modul Imaging Study.
     *
     * @return list of {StudyID, AccessionNumber, StudyDescription, StudyDate}
     */
    public java.util.List<String[]> AmbilDaftarStudy(String Norm, String Tanggal1, String Tanggal2) {
        java.util.List<String[]> hasil = new ArrayList<>();
        try {
            HttpHeaders h = new HttpHeaders();
            h.add("Authorization", "Basic " + authEncrypt);
            String body = "{\"Level\":\"Study\",\"Expand\":true,\"Query\":{"
                    + "\"StudyDate\":\"" + Tanggal1 + "-" + Tanggal2 + "\","
                    + "\"PatientID\":\"" + Norm + "\"}}";
            HttpEntity ent = new HttpEntity(body, h);
            String res = getRestDenganTimeout(30).exchange(
                    koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/tools/find",
                    HttpMethod.POST, ent, String.class).getBody();
            JsonNode arr = mapper.readTree(res);
            if (arr != null && arr.isArray()) {
                for (JsonNode study : arr) {
                    JsonNode tags = study.path("MainDicomTags");
                    hasil.add(new String[]{
                        study.path("ID").asText(),
                        tags.path("AccessionNumber").asText(),
                        tags.path("StudyDescription").asText(),
                        tags.path("StudyDate").asText()
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi AmbilDaftarStudy : " + e);
        }
        return hasil;
    }

    public JsonNode AmbilJpg(String noRawat, String series) {
        return ambilGambarOrthanc(noRawat, series, TipeGambar.JPG);
    }
    
    public JsonNode AmbilJpg2(String Series){
        System.out.println("Percobaan Mengambil Gambar JPG : "+Series+", Series : "+Series);
        try{
            headers = new HttpHeaders();
            System.out.println("Auth : "+authEncrypt);
            headers.add("Authorization", "Basic "+authEncrypt);
            requestEntity = new HttpEntity(headers);
            System.out.println("URL : "+koneksiDB.URLORTHANC()+":"+koneksiDB.PORTORTHANC()+"/series/"+Series);
            requestJson=getRest().exchange(koneksiDB.URLORTHANC()+":"+koneksiDB.PORTORTHANC()+"/series/"+Series, HttpMethod.GET, requestEntity, String.class).getBody();
            System.out.println("Result JSON : "+requestJson);
            root = mapper.readTree(requestJson);
            for(JsonNode list:root.path("Instances")){
                 headers = new HttpHeaders();
                 headers.add("Authorization", "Basic "+authEncrypt);
                 headers.add("Accept","image/jpeg");
                 headers.setAccept(Collections.singletonList(MediaType.APPLICATION_OCTET_STREAM));
                 headers.setAccept(Collections.singletonList(MediaType.IMAGE_JPEG));
                 HttpEntity<String> entity = new HttpEntity<>(headers);
                 ResponseEntity<byte[]> response = getRest().exchange(koneksiDB.URLORTHANC()+":"+koneksiDB.PORTORTHANC()+"/instances/"+list.asText()+"/preview", HttpMethod.GET, entity, byte[].class);
                 Files.write(Paths.get("./gambarradiologi/"+Series+".jpg"),response.getBody());
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
            JOptionPane.showMessageDialog(null,"Gagal mengambil Gambar JPG dari Orthanc, silahkan hubungi administrator ..!!");
        }
        return root;
    }

    public JsonNode AmbilBmp(String noRawat, String series) {
        return ambilGambarOrthanc(noRawat, series, TipeGambar.BMP);
    }

    public JsonNode AmbilPng(String noRawat, String series) {
        return ambilGambarOrthanc(noRawat, series, TipeGambar.PNG);
    }

    public JsonNode AmbilDcm(String noRawat, String series) {
        return ambilGambarOrthanc(noRawat, series, TipeGambar.DCM);
    }
    
    public RestTemplate getRest() throws NoSuchAlgorithmException, KeyManagementException {
        sslContext = SSLContext.getInstance("SSL");
        TrustManager[] trustManagers= {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {return null;}
                public void checkServerTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
                public void checkClientTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
            }
        };
        sslContext.init(null,trustManagers , new SecureRandom());
        sslFactory=new SSLSocketFactory(sslContext,SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        scheme=new Scheme("https",443,sslFactory);
        factory=new HttpComponentsClientHttpRequestFactory();
        factory.setHttpClient(fungsi.KlienHttp.percayaSemua(sslContext));
        return new RestTemplate(factory);
    }

    /**
     * Sama seperti getRest(), TAPI dengan batas waktu koneksi & baca eksplisit -- supaya
     * pengiriman otomatis (ImagingStudy/kirimdicomrouter) gagal cepat & lanjut ke baris
     * berikutnya kalau Orthanc/SATUSEHAT diam, bukan menggantung tanpa batas waktu dan
     * membekukan seluruh antrian pengiriman. Pakai variabel LOKAL (bukan field instance
     * sslContext/sslFactory/scheme/factory yang dipakai getRest()) supaya method ini tidak
     * mengganggu getRest() sama sekali, dalam urutan panggilan apa pun.
     */
    public RestTemplate getRestDenganTimeout(int detikTimeout) throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext ctx = SSLContext.getInstance("SSL");
        TrustManager[] trustManagers = {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {return null;}
                public void checkServerTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
                public void checkClientTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
            }
        };
        ctx.init(null, trustManagers, new SecureRandom());
        SSLSocketFactory sslF = new SSLSocketFactory(ctx, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        Scheme sch = new Scheme("https", 443, sslF);
        HttpComponentsClientHttpRequestFactory f = new HttpComponentsClientHttpRequestFactory();
        f.setHttpClient(fungsi.KlienHttp.percayaSemua(ctx, detikTimeout * 1000));
        f.setReadTimeout(detikTimeout * 1000);
        return new RestTemplate(f);
    }
    
    private Path pilihTempatPenyimpananFile(String defaultName, String extension) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan File Radiologi");

        // default nama file
        chooser.setSelectedFile(new File(defaultName + "." + extension));

        // filter ekstensi
        FileNameExtensionFilter filter =
                new FileNameExtensionFilter(extension.toUpperCase() + " File (*." + extension + ")", extension);
        chooser.setFileFilter(filter);

        int hasil = chooser.showSaveDialog(null);

        if (hasil == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();

            // pastikan ada ekstensi
            if (!file.getName().toLowerCase().endsWith("." + extension)) {
                file = new File(file.getAbsolutePath() + "." + extension);
            }

            // konfirmasi overwrite
            if (file.exists()) {
                int confirm = JOptionPane.showConfirmDialog(
                        null,
                        "File sudah ada.\nApakah ingin menimpa?",
                        "Konfirmasi",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm != JOptionPane.YES_OPTION) {
                    return null;
                }
            }

            return file.toPath();
        }
        return null; // user cancel
    }
    
    private void hapusFolderTemp(Path folderTemp) {
        try {
            if (folderTemp != null && Files.exists(folderTemp)) {
                Files.walk(folderTemp)
                     .sorted(Comparator.reverseOrder())
                     .forEach(p -> {
                         try {
                             Files.deleteIfExists(p);
                         } catch (Exception e) {
                             System.out.println("Gagal hapus: " + p);
                         }
                     });
            }
        } catch (Exception e) {
            System.out.println("Gagal hapus folder temp: " + e);
        }
    }
    
    public enum TipeGambar {
        JPG("jpg", "image/jpeg", "/preview"),
        BMP("bmp", "image/bmp", "/preview"),
        PNG("png", "image/png", "/preview"),
        DCM("dcm", "application/octet-stream", "/file");

        public final String ext;
        public final String mime;
        public final String endpoint;

        TipeGambar(String ext, String mime, String endpoint) {
            this.ext = ext;
            this.mime = mime;
            this.endpoint = endpoint;
        }
    }
    
    private JsonNode ambilGambarOrthanc(
            String noRawat,
            String series,
            TipeGambar tipe
    ) {
        System.out.println("Ambil " + tipe.ext.toUpperCase() +
                " | NoRawat=" + noRawat + " | Series=" + series);

        Path folderTemp = Paths.get(
                System.getProperty("java.io.tmpdir"),
                "orthanc_" + noRawat
        );
        List<Path> fileHasil = new ArrayList<>();

        try {
            Files.createDirectories(folderTemp);

            // === Ambil series info ===
            headers = new HttpHeaders();
            headers.add("Authorization", "Basic " + authEncrypt);
            requestEntity = new HttpEntity(headers);

            requestJson = getRest().exchange(
                    koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC()
                            + "/series/" + series,
                    HttpMethod.GET,
                    requestEntity,
                    String.class
            ).getBody();

            root = mapper.readTree(requestJson);
            i = 1;

            // === Download instances ===
            for (JsonNode inst : root.path("Instances")) {

                headers = new HttpHeaders();
                headers.add("Authorization", "Basic " + authEncrypt);
                headers.setAccept(Collections.singletonList(
                        MediaType.parseMediaType(tipe.mime)
                ));

                HttpEntity<String> entity = new HttpEntity<>(headers);

                ResponseEntity<byte[]> response = getRest().exchange(
                        koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC()
                                + "/instances/" + inst.asText() + tipe.endpoint,
                        HttpMethod.GET,
                        entity,
                        byte[].class
                );

                Path fileTemp = folderTemp.resolve(
                        noRawat + "_" + i + "." + tipe.ext
                );
                Files.write(fileTemp, response.getBody());
                fileHasil.add(fileTemp);
                i++;
            }

            // === Semua sukses → pilih nama file ===
            Path fileTujuan = pilihTempatPenyimpananFile(
                    noRawat + "_Radiologi",
                    tipe.ext
            );

            if (fileTujuan != null) {
                Path folderTujuan = fileTujuan.getParent();
                String baseName = fileTujuan.getFileName()
                        .toString()
                        .replaceAll("(?i)\\." + tipe.ext + "$", "");

                int idx = 1;
                for (Path f : fileHasil) {
                    Files.move(
                            f,
                            folderTujuan.resolve(baseName + "_" + idx + "." + tipe.ext),
                            StandardCopyOption.REPLACE_EXISTING
                    );
                    idx++;
                }

                JOptionPane.showMessageDialog(null,
                        "Pengambilan gambar " + tipe.ext.toUpperCase() +
                                " berhasil.\nDisimpan di:\n" + folderTujuan);
            } else {
                JOptionPane.showMessageDialog(null,
                        "Penyimpanan dibatalkan.\nFile tidak disimpan.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e);
            JOptionPane.showMessageDialog(null,
                    "Gagal mengambil gambar " + tipe.ext.toUpperCase() + " dari Orthanc.");
        } finally {
            hapusFolderTemp(folderTemp);
        }

        return root;
    }
    
    public boolean UbahAccession(String studyId, String accessionBaru) {
        System.out.println("Modify AccessionNumber Study : " + studyId);
        try {
            headers = new HttpHeaders();
            headers.add("Authorization", "Basic " + authEncrypt);
            headers.setContentType(MediaType.APPLICATION_JSON);
            requestJson = "{" +
                              "\"Replace\": {" +
                                  "\"AccessionNumber\": \"" + accessionBaru + "\"" +
                              "}," +
                              "\"KeepSource\": false" +
                          "}";
            System.out.println("Request JSON : " + requestJson);
            requestEntity = new HttpEntity(requestJson, headers);
            System.out.println("URL : " + koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/studies/" + studyId + "/modify");
            String response = getRestDenganTimeout(30).exchange(
                    koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/studies/" + studyId + "/modify",
                    HttpMethod.POST, requestEntity, String.class).getBody();
            System.out.println("Response : " + response);
            return true;
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
            JOptionPane.showMessageDialog(null, "Gagal mengubah Accession Number di Orthanc..!!");
            return false;
        }
    }

    public String kirimKeSatuSehat(String studyId) {
        System.out.println("Kirim Study ke SATUSEHAT : " + studyId);
        try {
            headers = new HttpHeaders();
            headers.add("Authorization", "Basic " + authEncrypt);
            headers.setContentType(MediaType.APPLICATION_JSON);
            requestJson = "[\"" + studyId + "\"]";
            requestEntity = new HttpEntity(requestJson, headers);
            System.out.println("URL : " + koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/modalities/SATUSEHAT/store");
            System.out.println("Request JSON : " + requestJson);
            // Timeout lebih longgar (bukan 30 detik) karena ini transfer DICOM sungguhan --
            // study besar (banyak instance) wajar butuh waktu lebih dari beberapa detik.
            String response = getRestDenganTimeout(180).exchange(
                    koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/modalities/SATUSEHAT/store",
                    HttpMethod.POST, requestEntity, String.class).getBody();
            System.out.println("Response : " + response);
            return response;
        } catch (Exception e) {
            System.out.println("Gagal kirim ke SATUSEHAT : " + e);
            return null;
        }
    }

    public boolean kirimKeModality(String studyId) {
        System.out.println("Kirim Study ke Modality : " + studyId);
        try {
            headers = new HttpHeaders();
            headers.add("Authorization", "Basic " + authEncrypt);
            headers.setContentType(MediaType.APPLICATION_JSON);
            requestJson = "[\"" + studyId + "\"]";
            requestEntity = new HttpEntity(requestJson, headers);
            System.out.println("URL : " + koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/modalities/DICOMROUTER/store");
            System.out.println("Request JSON : " + requestJson);
            String response = getRestDenganTimeout(180).exchange(
                    koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/modalities/DICOMROUTER/store",
                    HttpMethod.POST, requestEntity, String.class).getBody();
            System.out.println("Response : " + response);
            JOptionPane.showMessageDialog(null, "Proses kirim ke Modality selesai..!!");
            return true;
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
            JOptionPane.showMessageDialog(null, "Gagal kirim ke Modality..!!");
            return false;
        }
    }
    
    public String KirimKeOrthanc(String noRawat, String nmPasien, String noRm, String tglLahir,
            String jk, String accession, String fileURL, String tglPasien,
            String studyDesc, String seriesDesc, String modality,
            String instanceNum, String operatorName) {
        System.out.println("Kirim Gambar ke Orthanc: " + fileURL);
        try {
            // 1. Download JPG dari web server ke file temporary
            String fileName = noRawat.replaceAll("/", "") + "_" + System.currentTimeMillis() + ".jpg";
            Path pathTemp = Paths.get(System.getProperty("java.io.tmpdir"), fileName);

            headers = new HttpHeaders();
            requestEntity = new HttpEntity(headers);
            ResponseEntity<byte[]> responseFile = getRest().exchange(
                    fileURL, HttpMethod.GET, requestEntity, byte[].class);
            Files.write(pathTemp, responseFile.getBody());

            // 2. Encode JPG ke Base64
            byte[] fileContent = Files.readAllBytes(pathTemp);
            String encodedString = Base64.encodeBase64String(fileContent);

            // 3. Generate UID unik
            String cleanAccession = accession.replaceAll("[^0-9]", "");
            if (cleanAccession.isEmpty()) cleanAccession = "0";

            String timestamp = new java.text.SimpleDateFormat("yyyyMMddHHmmssSSS")
                    .format(new java.util.Date());

            String studyUID  = "1.2.826.0.1.3680043.2." + cleanAccession + "." + timestamp;
            String seriesUID = studyUID + ".1";
            String sopUID    = seriesUID + "." + instanceNum;

            // 4. Siapkan tag DICOM
            headers = new HttpHeaders();
            headers.add("Authorization", "Basic " + authEncrypt);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String tglLahirDicom = (tglLahir != null) ? tglLahir.replaceAll("-", "") : "";
            String tglStudyDicom = (tglPasien != null) ? tglPasien.replaceAll("-", "") : "";
            String sexDicom      = (jk != null && jk.equalsIgnoreCase("L")) ? "M" : "F";
            String operatorDicom = (operatorName != null) ? operatorName : "";

            // StudyTime dari waktu sekarang
            String studyTime = new java.text.SimpleDateFormat("HHmmss")
                    .format(new java.util.Date());

            // Tentukan SOPClassUID berdasarkan modality
            String sopClassUID;
            switch (modality.toUpperCase()) {
                case "US":
                    sopClassUID = "1.2.840.10008.5.1.4.1.1.6.1";  // US Image Storage
                    break;
                case "CT":
                    sopClassUID = "1.2.840.10008.5.1.4.1.1.2";    // CT Image Storage
                    break;
                case "MR":
                    sopClassUID = "1.2.840.10008.5.1.4.1.1.4";    // MR Image Storage
                    break;
                case "XR":
                case "CR":
                    sopClassUID = "1.2.840.10008.5.1.4.1.1.1";    // CR Image Storage
                    break;
                case "DX":
                    sopClassUID = "1.2.840.10008.5.1.4.1.1.1.1";  // DX Image Storage
                    break;
                default:
                    sopClassUID = "1.2.840.10008.5.1.4.1.1.7";    // Secondary Capture (fallback)
                    break;
            }

            Map<String, Object> tags = new HashMap<>();
            tags.put("PatientID",           noRm);
            tags.put("PatientName",         nmPasien);
            tags.put("PatientBirthDate",    tglLahirDicom);
            tags.put("PatientSex",          sexDicom);
            tags.put("AccessionNumber",     accession);
            tags.put("StudyInstanceUID",    studyUID);
            tags.put("SeriesInstanceUID",   seriesUID);
            tags.put("SOPInstanceUID",      sopUID);
            tags.put("SOPClassUID",         sopClassUID);
            tags.put("StudyID",             accession);
            tags.put("StudyDate",           tglStudyDicom);
            tags.put("StudyTime",           studyTime);
            tags.put("StudyDescription",    studyDesc);
            tags.put("Modality",            modality);
            tags.put("SeriesDescription",   seriesDesc);
            tags.put("SeriesNumber",        "1");
            tags.put("InstanceNumber",      instanceNum);
            tags.put("OperatorsName",       operatorDicom);
            tags.put("Manufacturer",        "Mindray");
            tags.put("InstitutionName",     fungsi.akses.getnamars());

            Map<String, Object> dicomData = new HashMap<>();
            dicomData.put("Tags",    tags);
            dicomData.put("Content", "data:image/jpeg;base64," + encodedString);
            dicomData.put("Force",   true);

            requestJson = mapper.writeValueAsString(dicomData);
            System.out.println("JSON Request Orthanc: " + requestJson);

            // 5. Kirim ke Orthanc /tools/create-dicom
            requestEntity = new HttpEntity(requestJson, headers);
            String response = "";
            try {
                response = getRest().exchange(
                        koneksiDB.URLORTHANC() + ":" + koneksiDB.PORTORTHANC() + "/tools/create-dicom",
                        HttpMethod.POST, requestEntity, String.class).getBody();
            } catch (org.springframework.web.client.HttpClientErrorException e) {
                System.out.println("Detail Error Orthanc (4xx): " + e.getResponseBodyAsString());
                throw e;
            } catch (org.springframework.web.client.HttpServerErrorException e) {
                System.out.println("Detail Error Orthanc (5xx): " + e.getResponseBodyAsString());
                throw e;
            }
            System.out.println("Response Upload Orthanc: " + response);

            // 6. Hapus file temporary
            Files.deleteIfExists(pathTemp);

            JsonNode resp = mapper.readTree(response);
            return resp.path("ID").asText();

        } catch (Exception e) {
            System.out.println("Notifikasi KirimKeOrthanc: " + e);
            return "";
        }
    }    
    
}
