package fungsi;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

public class ApiMobileJKN {        
    private String Key,Consid;
    private String salt;
    private String generateHmacSHA256Signature;
    private byte[] hmacData;
    private Mac mac;
    private long millis;
    private SSLContext sslContext;
    private SecretKeySpec secretKey;
    private HttpComponentsClientHttpRequestFactory factory;
    private ApiBPJSAesKeySpec mykey;
    
    public ApiMobileJKN(){
        try {
            Key = koneksiDB.SECRETKEYAPIMOBILEJKN();
            Consid = koneksiDB.CONSIDAPIMOBILEJKN();
        } catch (Exception ex) {
            System.out.println("Notifikasi : "+ex);
        }
    }

    public String getHmac(String utc) {               
        salt = Consid +"&"+utc;
	generateHmacSHA256Signature = null;
	try {
	    generateHmacSHA256Signature = generateHmacSHA256Signature(salt,Key);
	} catch (GeneralSecurityException e) {
	    // TODO Auto-generated catch block
            System.out.println("Error Signature : "+e);
	    e.printStackTrace();
	}
	return generateHmacSHA256Signature;
    }
    
    public String generateHmacSHA256Signature(String data, String key)throws GeneralSecurityException {
        hmacData = null;
	try {
            secretKey = new SecretKeySpec(key.getBytes("UTF-8"),"HmacSHA256");
	    mac = Mac.getInstance("HmacSHA256");
	    mac.init(secretKey);
	    hmacData = mac.doFinal(data.getBytes("UTF-8"));
	    return java.util.Base64.getEncoder().encodeToString(hmacData);
	} catch (UnsupportedEncodingException e) {
            System.out.println("Error Generate HMac: e");
	    throw new GeneralSecurityException(e);
	}
    }
        
    public long GetUTCdatetimeAsString(){    
        millis = System.currentTimeMillis();   
        return millis/1000;
    }
    
    public String Decrypt(String data,String utc)throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        System.out.println(data);
        mykey = ApiBPJSEnc.generateKey(Consid+Key+utc);
        data=ApiBPJSEnc.decrypt(data, mykey.getKey(), mykey.getIv());
        data=ApiBPJSLZString.decompressFromEncodedURIComponent(data);
        return data;
    }
    
    // [juli] Java 25 (18 Nov 2026): Spring 7 + HttpClient 5 lewat fungsi.KlienHttp.
    // Dulu tiap panggilan membuat SSLContext + connection pool baru yang tidak pernah ditutup
    // (bocor koneksi/thread pada service yang jalan berhari-hari) dan tanpa batas waktu
    // (satu request macet = sinkronisasi berikutnya tak pernah jalan). Kini satu RestTemplate
    // dipakai ulang (keep-alive ke BPJS) dengan batas waktu sambung/baca 30 detik.
    private static final int TIMEOUT_MS = 30000;
    private static volatile RestTemplate restBersama;

    public RestTemplate getRest() throws NoSuchAlgorithmException, KeyManagementException {
        RestTemplate r = restBersama;
        if (r == null) {
            synchronized (ApiMobileJKN.class) {
                r = restBersama;
                if (r == null) {
                    sslContext = SSLContext.getInstance("TLS");
                    TrustManager[] trustManagers= {
                        new X509TrustManager() {
                            public X509Certificate[] getAcceptedIssuers() {return new X509Certificate[0];}
                            public void checkServerTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
                            public void checkClientTrusted(X509Certificate[] arg0, String arg1)throws CertificateException {}
                        }
                    };
                    sslContext.init(null,trustManagers , new SecureRandom());
                    factory=new HttpComponentsClientHttpRequestFactory();
                    factory.setHttpClient(KlienHttp.percayaSemua(sslContext, TIMEOUT_MS));
                    r = new RestTemplate(factory);
                    restBersama = r;
                }
            }
        }
        return r;
    }

}
