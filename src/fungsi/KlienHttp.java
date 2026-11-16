package fungsi;

import javax.net.ssl.SSLContext;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.DefaultClientTlsStrategy;
import org.apache.hc.client5.http.ssl.HostnameVerificationPolicy;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.core5.util.Timeout;

/**
 * [juli] Tahap 4 keamanan (Java 17 + Spring 7): Spring 6/7 hanya mendukung Apache HttpClient 5,
 * sedangkan kode bridging lama membangun HttpClient 4. Pembuatan klien dipusatkan di sini.
 *
 * Perilaku sama dengan kode lama: SSLContext dari pemanggil (umumnya "percaya semua sertifikat")
 * dan hostname tidak diperiksa (NoopHostnameVerifier), karena beberapa server bridging
 * memakai sertifikat yang tidak cocok dengan nama host.
 *
 * Pakai: factory.setHttpClient(fungsi.KlienHttp.percayaSemua(sslContext));
 *        factory.setHttpClient(fungsi.KlienHttp.percayaSemua(sslContext, 30000)); // timeout ms
 */
public final class KlienHttp {
    private KlienHttp() {}

    public static CloseableHttpClient percayaSemua(SSLContext ctx) {
        return percayaSemua(ctx, 0);
    }

    /** @param timeoutMs batas waktu sambung & baca dalam milidetik; 0 = bawaan HttpClient */
    public static CloseableHttpClient percayaSemua(SSLContext ctx, int timeoutMs) {
        PoolingHttpClientConnectionManagerBuilder cmb = PoolingHttpClientConnectionManagerBuilder.create()
            // CLIENT: hostname hanya diperiksa NoopHostnameVerifier. Bawaan HttpClient 5.4+ (BOTH) juga
            // menyalakan pemeriksaan hostname milik JSSE sehingga sertifikat yang namanya tidak cocok ditolak.
            .setTlsSocketStrategy(new DefaultClientTlsStrategy(ctx, HostnameVerificationPolicy.CLIENT, NoopHostnameVerifier.INSTANCE));
        RequestConfig.Builder rc = RequestConfig.custom();
        if (timeoutMs > 0) {
            Timeout t = Timeout.ofMilliseconds(timeoutMs);
            cmb.setDefaultConnectionConfig(ConnectionConfig.custom().setConnectTimeout(t).setSocketTimeout(t).build());
            rc.setResponseTimeout(t);
        }
        PoolingHttpClientConnectionManager cm = cmb.build();
        return HttpClients.custom().setConnectionManager(cm).setDefaultRequestConfig(rc.build()).build();
    }

    // [juli] Tahap 5 (13 Nov 2026): pengganti commons-httpclient 3.1 (CVE-2012-5783, CVE-2020-13956).
    private static volatile CloseableHttpClient klienBersama;

    private static CloseableHttpClient klienBersama() {
        CloseableHttpClient k = klienBersama;
        if (k == null) {
            synchronized (KlienHttp.class) {
                k = klienBersama;
                if (k == null) {
                    Timeout t = Timeout.ofSeconds(30);
                    PoolingHttpClientConnectionManager cm = PoolingHttpClientConnectionManagerBuilder.create()
                        .setDefaultConnectionConfig(ConnectionConfig.custom().setConnectTimeout(t).setSocketTimeout(t).build())
                        .build();
                    k = HttpClients.custom().setConnectionManager(cm)
                        .setDefaultRequestConfig(RequestConfig.custom().setResponseTimeout(t).build()).build();
                    klienBersama = k;
                }
            }
        }
        return k;
    }

    /**
     * GET sinkron yang hanya menunggu server selesai (isi jawaban dibuang), pengganti pola lama
     * {@code get=new GetMethod(url); http.executeMethod(get);} — mis. memicu generateqrcode.php
     * sebelum gambar QR dirujuk di HTML. Melempar IOException seperti executeMethod lama.
     */
    public static void panggilGet(String url) throws java.io.IOException {
        klienBersama().execute(new org.apache.hc.client5.http.classic.methods.HttpGet(url), jawab -> {
            org.apache.hc.core5.http.io.entity.EntityUtils.consume(jawab.getEntity());
            return null;
        });
    }
}
