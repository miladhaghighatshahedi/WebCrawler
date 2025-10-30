package com.mhs.WebCrawler.ai.crawler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("AIWebCrawlerFactory")
public class AIWebCrawlerFactory {

    private static final Logger logger = LoggerFactory.getLogger(AIWebCrawlerFactory.class);

    private final Map<String, AIWebCrawler> crawlers;


    public AIWebCrawlerFactory(List<AIWebCrawler> crawlerList) {
        this.crawlers = crawlerList.stream().collect(Collectors.toMap(c -> c.getClass().getSimpleName().split("\\$\\$")[0], c->c));
        logger.info("Available ai Crawlers: " + crawlers.keySet()); // Debugging

    }

    public AIWebCrawler getWebCrawler(String type){
        return crawlers.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(type))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(crawlers.get("AIDomainCrawler"));
    }


}
