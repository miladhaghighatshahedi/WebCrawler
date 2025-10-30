package com.mhs.WebCrawler.crawler.main;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DomainCrawlerController {


    private final DomainCrawler domainCrawler;
    private final Map<String, CrawlingStrategy> strategies;

    public DomainCrawlerController(DomainCrawler domainCrawler, Map<String, CrawlingStrategy> strategies) {
        this.domainCrawler = domainCrawler;
        this.strategies = strategies;
    }

    @GetMapping("/internal/determine")
    public void determineCrawlingStrategy(@RequestParam String url,@RequestParam String strategy){
         CrawlingStrategy crawlingStrategy = strategies.get(strategy);
         domainCrawler.determineCrawlingStrategy(url,crawlingStrategy);
    }


}
