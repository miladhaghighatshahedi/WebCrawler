package com.mhs.WebCrawler.ai.crawler.jsoup;

import com.mhs.WebCrawler.ai.crawler.helpers.UserAgentUtil;
import com.mhs.WebCrawler.ai.crawler.helpers.SSLSocketFactoryBuilder;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

import java.io.*;

@Component("AIJSoupPageFetcher")
public class AIJSoupPageFetcher {

    private static final int TIMEOUT = 40000;


    public Connection.Response fetchPage(String url) throws IOException {

        String USER_AGENT = UserAgentUtil.getRandomUserAgents();

        return   Jsoup.connect(url)
                .header("Accept-Encoding", "gzip, deflate") // allow GZIP/Brotli
                .referrer("https://www.google.com")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8")
                .header("Accept-Encoding", "gzip, deflate, br")
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Connection", "keep-alive")
                .sslSocketFactory(SSLSocketFactoryBuilder.getInsecureFactory()) // ******important it can pose security risks******

                .followRedirects(true)  // following redirects

                .ignoreContentType(true)
                .ignoreHttpErrors(true) // Prevent crashes on 404/500
                .userAgent(USER_AGENT)
                .timeout(TIMEOUT)
                .execute();
    }

    public String fetchRawText(String url) throws IOException {
        return Jsoup.connect(url)
                .ignoreContentType(true)
                .execute()
                .body();
    }

}
