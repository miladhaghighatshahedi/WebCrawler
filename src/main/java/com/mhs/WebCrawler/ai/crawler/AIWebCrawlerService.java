package com.mhs.WebCrawler.ai.crawler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service("AIWebCrawlerService")
public class AIWebCrawlerService {

    private static final Logger logger = LoggerFactory.getLogger(AIWebCrawlerService.class);

    private final AIWebCrawlerFactory aiWebCrawlerFactory;

    public AIWebCrawlerService(AIWebCrawlerFactory aiWebCrawlerFactory) {
        this.aiWebCrawlerFactory = aiWebCrawlerFactory;
    }

    public void connectExtractSaveFeatures(long startDomain, long endDomain, String crawlerType){
        AIWebCrawler webCrawler = aiWebCrawlerFactory.getWebCrawler(crawlerType);
        try {
            webCrawler.connect_extract_save(startDomain,endDomain,crawlerType);
        } catch (Exception e) {
            logger.error("Error processing " + e.getMessage());
        }
    }

    public void connectExtractSaveFeatureById(long id, String crawlerType){
        AIWebCrawler webCrawler = aiWebCrawlerFactory.getWebCrawler(crawlerType);
        try {
            webCrawler.connect_extract_save_by_id(id,crawlerType);
        } catch (Exception e) {
            logger.error("Error processing " + e.getMessage());
        }
    }

    public void connectExtractSaveFeatureByStatus(String status,String crawlerType){
        AIWebCrawler webCrawler = aiWebCrawlerFactory.getWebCrawler(crawlerType);
        try {
        webCrawler.connect_extract_save_by_status(status,crawlerType);
        } catch (Exception e) {
            logger.error("Error processing " + e.getMessage());
        }
    }

}
