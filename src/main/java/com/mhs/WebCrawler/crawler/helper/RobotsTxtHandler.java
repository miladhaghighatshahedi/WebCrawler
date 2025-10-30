package com.mhs.WebCrawler.crawler.helper;

import com.mhs.WebCrawler.crawler.jsoup.JSoupPageFetcher;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component("RobotsTxtHandler")
public class RobotsTxtHandler {

    private final JSoupPageFetcher jSoupPageFetcher;
    private static final Map<String, Set<String>> robotsCache = new ConcurrentHashMap<>();

    public RobotsTxtHandler(JSoupPageFetcher jSoupPageFetcher) {
        this.jSoupPageFetcher = jSoupPageFetcher;
    }

    public Set<String> fetchRobotsTxt(String domain){
        Set<String> disallowed = new HashSet<>();
        try {
            String robotsURL = domain + "/robots.txt";
            String response = jSoupPageFetcher.fetchRawText(robotsURL);
            String[] lines = response.split("\\r?\\n");


            for(String line: lines){
                if(line.startsWith("Disallow:")){
                    String path = line.replace("Disallow:", "").trim();
                    if (!path.isEmpty()) disallowed.add(path);
                }
            }

        } catch (IOException e) {
            System.out.println("No robots.txt found for " + domain);
        }
        return disallowed;
    }

    public boolean isCrawlingAllowed(String url,String domain) {
        Set<String> disallowedPaths = robotsCache.computeIfAbsent(domain, this::fetchRobotsTxt);
        for(String disallowedPath:disallowedPaths){
            if (url.startsWith(domain + disallowedPath)) {
                return false;
            }
        }
        return true;
    }

}
