package com.mhs.WebCrawler.crawler.helper;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component("URLExtensionHandler")
public class URLExtensionHandler {

    private static final Set<String> EXCLUDED_EXTENSIONS = Set.of(".webp", ".jpg",".jpeg", ".png", ".gif", ".tiff",".bmp", ".xml",".pdf");

        public boolean isThisURLExtensionAllowed(String url){
        return EXCLUDED_EXTENSIONS.stream().noneMatch(url.toLowerCase()::endsWith);
    }

}
