package fungsi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    // === Cache token: hindari POST /accesstoken di setiap panggilan (SatuSehat rate-limit endpoint auth) ===
    private final Object TOKEN_LOCK = new Object();
    private String tokenCache = null;
    private long tokenCacheKedaluwarsaMillis = 0L;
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

                long masaBerlakuDetik = 300;
                String expiresInMentah = root.path("expires_in").asText();
                try {
                    if (!expiresInMentah.equals("")) {
                        masaBerlakuDetik = Long.parseLong(expiresInMentah.trim());
                    }
                } catch (NumberFormatException nfe) {
                    // Biarkan default konservatif di atas.
                }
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
        factory.setHttpClient(org.apache.http.impl.client.HttpClients.custom().setSSLContext(sslContext).setSSLHostnameVerifier(org.apache.http.conn.ssl.NoopHostnameVerifier.INSTANCE).build());
        return new RestTemplate(factory);
    }

    /**
     * Sama seperti getRest(), TAPI dengan batas waktu koneksi & baca eksplisit -- supaya
     * embed/verifikasi ImagingStudy gagal cepat kalau SatuSehat diam, bukan menggantung
     * tanpa batas waktu dan membekukan siklus pengiriman. Variabel LOKAL, tidak menyentuh
     * getRest() (dipakai banyak method lain di service ini).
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
        f.setHttpClient(org.apache.http.impl.client.HttpClients.custom().setSSLContext(ctx).setSSLHostnameVerifier(org.apache.http.conn.ssl.NoopHostnameVerifier.INSTANCE).setDefaultRequestConfig(org.apache.http.client.config.RequestConfig.custom().setConnectTimeout(detikTimeout * 1000).setSocketTimeout(detikTimeout * 1000).build()).build());
        f.setReadTimeout(detikTimeout * 1000);
        return new RestTemplate(f);
    }

}
