package com.mhs.WebCrawler.crawler.helper;

import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

@Component("ExtractProductDetail")
public class ExtractProductDetail {


    public boolean isProduct(Document document){
        Elements metaTag = document.select("meta[property=og:type]");
        return metaTag.attr("content").equalsIgnoreCase("product");
    }

    public String extractProductName(Document document) {
        Elements metaTag = document.select("meta[name=product_name]");
        return metaTag.attr("content");
    }

    public double extractProductPrice(Document document) {
        Elements metaTag = document.select("meta[name=product_price]");
        return Double.parseDouble(metaTag.attr("content"));
    }

    public double extractProductOldPrice(Document document) {
        Elements metaTag = document.select("meta[name=product_price]");
        return Double.parseDouble(metaTag.attr("content"));
    }

    public boolean extractProductAvailability(Document document) {
        Elements metaTag = document.select("meta[name=availability]");
        return Boolean.parseBoolean(metaTag.attr("content"));
    }

}
