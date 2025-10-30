package com.mhs.WebCrawler.crawler.helper;

import org.springframework.stereotype.Component;

@Component("NormalizeURLHandler")
public class NormalizeURLHandler {

    public String doNormalizeURL(String url) {
        return url.split("#")[0].split("\\?")[0];
    }

}
