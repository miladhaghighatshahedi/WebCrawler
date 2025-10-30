package com.mhs.WebCrawler.crawler.main;

import com.mhs.WebCrawler.crawler.helper.DecompressEncoding;
import com.mhs.WebCrawler.crawler.helper.ProductFeatureExtractor;
import com.mhs.WebCrawler.crawler.jsoup.JSoupPageFetcher;
import org.jsoup.Connection;
import org.jsoup.nodes.Document;

import java.io.IOException;

public class MainTest {


    public static void main(String[] args) {
        JSoupPageFetcher jSoupPageFetcher = new JSoupPageFetcher();
        try {
            Connection.Response response = jSoupPageFetcher.fetchPage("https://chehape.ir");
            byte[] responseBytes = response.bodyAsBytes();
            DecompressEncoding decompressEncoding = new DecompressEncoding();
            Document document = decompressEncoding.decompressResponse(responseBytes);

            int button = document.select("button, a[type=button]").size();
            System.out.println(button);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
