package com.mhs.WebCrawler.crawler.selenium;

import com.mhs.WebCrawler.crawler.main.CrawlingResult;
import com.mhs.WebCrawler.crawler.main.CrawlingStrategy;
import com.mhs.WebCrawler.crawler.user.User;
import com.mhs.WebCrawler.crawler.helper.ProductFeatureExtractor;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

@Component("SeleniumCrawlingStrategy")
public class SeleniumCrawlingStrategy implements CrawlingStrategy {

    private final SeleniumPageFetcher seleniumPageFetcher;
    private final ProductFeatureExtractor productFeatureExtractor;

    public SeleniumCrawlingStrategy(SeleniumPageFetcher seleniumPageFetcher,
                                    ProductFeatureExtractor productFeatureExtractor) {
        this.seleniumPageFetcher = seleniumPageFetcher;
        this.productFeatureExtractor = productFeatureExtractor;
    }

    @Override
    public CrawlingResult crawl(User user) throws Exception {

        CrawlingResult result = new CrawlingResult();

        Document doc = seleniumPageFetcher.fetchPage(user.getWebsiteAddress());

        result.setDocument(doc);
        result.setStrategy(getName());

        if (isBlockedPage(doc)) {
            result.setStatus("blocked");
            result.setSuccess(false);
            return result;
        }

        double[] features = productFeatureExtractor.extractFeatures(doc, user.getWebsiteAddress());

        if (features == null) {  // If features are still invalid, mark client as 'unrecognized'
            result.setStatus("unrecognized");
            result.setSuccess(false);
            return result;
        }

        return null;
    }

    @Override
    public String getName() {
        return "SeleniumCrawlingStrategy";
    }


    private boolean isBlockedPage(Document document) {
        String text = document.text().toLowerCase();
        return (text.contains("please verify") || document.text().toLowerCase().contains("access denied") || document.text().toLowerCase().contains("cloudflare"));
    }
}
