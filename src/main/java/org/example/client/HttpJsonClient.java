package org.example.client;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.apache.hc.core5.util.Timeout;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;

import javax.net.ssl.SSLContext;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;

public class HttpJsonClient {

    private static final boolean UNSAFE_SSL_DEV = true;

    private static final RequestConfig REQ_CONFIG = RequestConfig.custom()
            .setConnectTimeout(Timeout.ofSeconds(10))
            .setResponseTimeout(Timeout.ofSeconds(15))
            .build();

    private static final CloseableHttpClient httpClient = buildClient();

    private static CloseableHttpClient buildClient() {
        try {
            if (!UNSAFE_SSL_DEV) {
                return HttpClients.custom()
                        .setDefaultRequestConfig(REQ_CONFIG)
                        .build();
            }

            // Trust ALL certificates (DEV ONLY)
            TrustStrategy trustAll = (X509Certificate[] chain, String authType) -> true;

            SSLContext sslContext = SSLContexts.custom()
                    .loadTrustMaterial(null, trustAll)
                    .build();

            return HttpClients.custom()
                    .setDefaultRequestConfig(REQ_CONFIG)
                    .setConnectionManager(
                            PoolingHttpClientConnectionManagerBuilder.create()
                                    .setSSLSocketFactory(
                                            new org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory(
                                                    sslContext,
                                                    org.apache.hc.client5.http.ssl.NoopHostnameVerifier.INSTANCE
                                            )
                                    )
                                    .build()
                    )
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Impossible de construire HttpClient", e);
        }
    }


    public static String get(String url) {
        try {
            HttpGet request = new HttpGet(url);
            request.addHeader("Accept", "application/json");

            return httpClient.execute(request, (ClassicHttpResponse response) -> {
                int status = response.getCode();
                if (status < 200 || status >= 300) {
                    return "";
                }
                if (response.getEntity() == null) return "";
                return new String(response.getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
            });

        } catch (Exception e) {
            throw new RuntimeException("Erreur HTTP GET: " + url, e);
        }
    }
}
