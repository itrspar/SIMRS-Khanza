package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.koneksiDB;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

public class ApiSatuSehat {
    private String key,clientid,urlauth,token;
    private long millis;
    /**
     * Cache token AKSES, dibagi (static) antar semua instance ApiSatuSehat di aplikasi. Sebelum
     * ini, TokenSatuSehat() meminta token baru ke SATUSEHAT di SETIAP panggilan API — untuk satu
     * batch 40 pasien (menu "Cek IHS" di SatuSehatKirimEncounter) itu bisa ratusan permintaan
     * token beruntun, dan insiden nyata 21 Agt 2026 menunjukkan itu memicu SATUSEHAT menolak
     * (HTTP 401) di tengah batch — reda sendiri begitu batch dicoba ulang beberapa saat kemudian,
     * ciri khas kena pembatasan sesaat. Token dipakai ulang sampai mendekati kedaluwarsanya
     * (dari expires_in respons OAuth), bukan diminta baru tiap kali.
     */
    private static volatile String tokenCache;
    private static volatile long tokenCacheKedaluwarsaMillis = 0L;
    private static final Object TOKEN_LOCK = new Object();
    private SSLContext sslContext;
    private SSLSocketFactory sslFactory;
    private Scheme scheme;
    private HttpComponentsClientHttpRequestFactory factory;
    private ApiBPJSAesKeySpec mykey;
    private HttpHeaders header ;
    private JsonNode root;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper().configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    
    public ApiSatuSehat(){
        try {
            key = koneksiDB.SECRETKEYSATUSEHAT();
            clientid = koneksiDB.CLIENTIDSATUSEHAT();
            urlauth = koneksiDB.URLAUTHSATUSEHAT();
        } catch (Exception ex) {
            System.out.println("Notifikasi : "+ex);
        }
    }

    public String TokenSatuSehat(){
        synchronized (TOKEN_LOCK) {
            long sekarang = System.currentTimeMillis();
            if (tokenCache != null && sekarang < tokenCacheKedaluwarsaMillis) {
                token = tokenCache;
                return token;
            }
            try {
                header = new HttpHeaders();
                header.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
                requestEntity = new HttpEntity("client_id="+clientid+"&client_secret="+key,header);
                root = mapper.readTree(getRest().exchange(urlauth+"/accesstoken?grant_type=client_credentials", HttpMethod.POST, requestEntity, String.class).getBody());
                token=root.path("access_token").asText();

                // Default konservatif kalau expires_in tidak ada/gagal diuraikan: cache pendek
                // (5 menit) tetap jauh lebih baik daripada minta token baru di setiap panggilan.
                long masaBerlakuDetik = 300;
                String expiresInMentah = root.path("expires_in").asText();
                try {
                    if (!expiresInMentah.equals("")) {
                        masaBerlakuDetik = Long.parseLong(expiresInMentah.trim());
                    }
                } catch (NumberFormatException nfe) {
                    // Biarkan default konservatif di atas.
                }
                // Jeda aman 60 detik sebelum kedaluwarsa sungguhan, supaya panggilan yang
                // kebetulan mepet waktu kedaluwarsa tidak sempat memakai token yang sudah basi.
                long jedaAmanDetik = Math.max(30, masaBerlakuDetik - 60);

                if (!token.equals("")) {
                    tokenCache = token;
                    tokenCacheKedaluwarsaMillis = sekarang + jedaAmanDetik * 1000L;
                }
            } catch (Exception ex) {
                System.out.println("Notifikasi : "+ex);
            }
            return token;
        }
    }
        
    public long GetUTCdatetimeAsString(){    
        millis = System.currentTimeMillis();   
        return millis/1000;
    }
    
    public String Decrypt(String data,String utc)throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        System.out.println(data);
        mykey = ApiBPJSEnc.generateKey(clientid+key+utc);
        data=ApiBPJSEnc.decrypt(data, mykey.getKey(), mykey.getIv());
        data=ApiBPJSLZString.decompressFromEncodedURIComponent(data);
        System.out.println(data);
        return data;
    }
    
    public RestTemplate getRest() throws NoSuchAlgorithmException, KeyManagementException {
        sslContext = SSLContext.getInstance("TLSv1.2");
        TrustManager[] trustManagers = {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {return null;}
                public void checkServerTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
                public void checkClientTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
            }
        };
        sslContext.init(null, trustManagers, new SecureRandom());
        sslFactory = new SSLSocketFactory(sslContext, SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
        scheme = new Scheme("https", 443, sslFactory);
        factory = new HttpComponentsClientHttpRequestFactory();
        factory.setHttpClient(fungsi.KlienHttp.percayaSemua(sslContext));
        return new RestTemplate(factory);
    }

    /**
     * Sama seperti getRest(), TAPI dengan batas waktu koneksi & baca eksplisit -- supaya
     * panggilan yang jaringannya diam-diam mati (paket dibuang, bukan langsung ditolak) gagal
     * cepat dengan pesan jelas, bukan menggantung tanpa batas waktu.
     *
     * Method BARU dan TERPISAH dari getRest() -- sengaja memakai variabel LOKAL, bukan field
     * instance (sslContext/sslFactory/scheme/factory) yang dipakai getRest()/Patch(), supaya
     * method ini tidak menyentuh ATAU dipengaruhi keduanya sama sekali, dalam urutan panggilan
     * apa pun. getRest() sendiri sengaja TIDAK diubah karena dipakai ~250 file bridging lain di
     * project ini -- perubahan timeout di sana bisa berdampak luas dan belum diminta. Dipakai
     * KHUSUS oleh alur cek/daftar IHS (SatuSehatCekNIK.cekIHS/daftarkanPasien) untuk sekarang.
     */
    public RestTemplate getRestDenganTimeout(int detikTimeout) throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext ctx = SSLContext.getInstance("TLSv1.2");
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

    /**
     * Kirim request HTTP PATCH (mis. JSON Patch ke Satu Sehat). Tidak pakai
     * org.springframework.http.HttpMethod.PATCH karena jar Spring lama
     * (org.springframework.web-3.1.0.M2.jar, sebelum era PATCH ditambahkan)
     * lebih dulu ketemu di classpath project ini dan menutupi jar Spring
     * baru yang sebenarnya punya PATCH - jadi HttpMethod.PATCH tidak bisa
     * dipakai di sini. HttpClient versi lama yang dipakai project ini
     * (4.1) juga belum punya kelas HttpPatch bawaan, jadi dibuat manual.
     */
    public String Patch(String url, String jsonBody, String contentType) throws Exception {
        getRest(); // pastikan factory (dengan bypass SSL) sudah terbentuk
        // [juli] tahap 4: HttpClient 5 (Spring 7) sudah punya HttpPatch bawaan
        org.apache.hc.client5.http.classic.methods.HttpPatch request =
            new org.apache.hc.client5.http.classic.methods.HttpPatch(url);
        request.setHeader("Authorization", "Bearer " + TokenSatuSehat());
        request.setHeader("Content-Type", contentType);
        request.setEntity(new org.apache.hc.core5.http.io.entity.StringEntity(jsonBody, java.nio.charset.StandardCharsets.UTF_8));

        final String[] hasil = new String[3];
        factory.getHttpClient().execute(request, response -> {
            hasil[0] = String.valueOf(response.getCode());
            hasil[1] = response.getReasonPhrase();
            hasil[2] = response.getEntity() == null ? "" :
                org.apache.hc.core5.http.io.entity.EntityUtils.toString(response.getEntity(), java.nio.charset.StandardCharsets.UTF_8);
            return null;
        });
        int status = Integer.parseInt(hasil[0]);
        String body = hasil[2];
        if (status >= 400) {
            throw new Exception("HTTP " + status + " " + hasil[1] + " - " + body);
        }
        return body;
    }

}
