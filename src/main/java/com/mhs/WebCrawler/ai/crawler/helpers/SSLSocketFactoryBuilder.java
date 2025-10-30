package com.mhs.WebCrawler.ai.crawler.helpers;

import javax.net.ssl.*;
import java.security.cert.X509Certificate;

public class SSLSocketFactoryBuilder {

    public static SSLSocketFactory getInsecureFactory() {
            try {
                TrustManager[] trustAllCertificates = new TrustManager[]{
                        new X509TrustManager() {
                            public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                            public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                            public X509Certificate[] getAcceptedIssuers() { return null; }
                        }
                };

                SSLContext sslContext = SSLContext.getInstance("TLS");
                sslContext.init(null, trustAllCertificates, new java.security.SecureRandom());
                return sslContext.getSocketFactory();
            } catch (Exception e) {
                throw new RuntimeException("Failed to create SSL factory", e);
            }
        }

}
