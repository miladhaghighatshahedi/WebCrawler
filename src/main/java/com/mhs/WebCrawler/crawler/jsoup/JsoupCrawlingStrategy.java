package com.mhs.WebCrawler.crawler.jsoup;


import com.mhs.WebCrawler.crawler.main.CrawlingResult;
import com.mhs.WebCrawler.crawler.main.CrawlingStrategy;
import com.mhs.WebCrawler.crawler.user.User;
import com.mhs.WebCrawler.crawler.helper.DecompressEncoding;
import com.mhs.WebCrawler.crawler.helper.ProductFeatureExtractor;
import org.jsoup.Connection;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

@Component("JsoupCrawlingStrategy")
public class JsoupCrawlingStrategy implements CrawlingStrategy {

    private final JSoupPageFetcher jSoupPageFetcher;
    private final DecompressEncoding decompressEncoding;
    private final ProductFeatureExtractor productFeatureExtractor;

    public JsoupCrawlingStrategy(JSoupPageFetcher jSoupPageFetcher,
                                 DecompressEncoding decompressEncoding,
                                 ProductFeatureExtractor productFeatureExtractor) {
        this.jSoupPageFetcher = jSoupPageFetcher;
        this.decompressEncoding = decompressEncoding;
        this.productFeatureExtractor = productFeatureExtractor;
    }

    @Override
    public CrawlingResult crawl(User user) throws Exception {

        CrawlingResult result = new CrawlingResult();

        Connection.Response response = jSoupPageFetcher.fetchPage(user.getWebsiteName());

        byte[] responseBytes = response.bodyAsBytes();
        Document doc = decompressEncoding.decompressResponse(responseBytes);

        result.setDocument(doc);
        result.setStrategy(getName());

        if (isHTTPAndHTML404(response,doc)) {
            result.setStatus("jsoup-404_code");
            result.setSuccess(false);
            return result;
        }

        if (isBlockedPage(doc)) {
            result.setStatus("blocked");
            result.setSuccess(false);
            return result;
        }

        double[] features = productFeatureExtractor.extractFeatures(doc, user.getWebsiteAddress());

        if (isJavaScriptExecutionNeeded(features)) {
            result.setStatus("js-required");
            result.setSuccess(false);
            return result;
        }

        result.setFeatures(features);
        result.setStatus("online");
        result.setSuccess(true);

        return result;
    }

    @Override
    public String getName() {
        return "JsoupCrawlingStrategy";
    }


    private boolean isHTTPAndHTML404(Connection.Response response,Document document){
        boolean isHTTP404 = response.statusCode() == 404;
        boolean isHTML404 = isHTML404Page(document);

        return  isHTTP404 && isHTML404;
    }

    private static boolean isHTML404Page(Document document){
        String title = document.title().toLowerCase();
        String bodyText = document.body().text().toLowerCase();

        return title.matches(".*\\b404\\b.*") ||
                bodyText.contains("به زودی برمیگردیم") ||
                bodyText.contains("به زودی برمی\u200Cگردیم") ||
                bodyText.contains("page is not found") ||
                bodyText.contains("ارور 404") ||
                bodyText.contains("this product is no longer available") ||
                bodyText.contains("oops! something went wrong");

    }

    private boolean isBlockedPage(Document document) {
        String text = document.text().toLowerCase();
        return (text.contains("please verify") || document.text().toLowerCase().contains("access denied") || document.text().toLowerCase().contains("cloudflare"));
    }

    private boolean isJavaScriptExecutionNeeded(double[] features){
        // If no features extracted, JavaScript might be required
        if(features == null || features.length == 0){
            return true;
        }

        int imagesCountIndex = 18;
        int buttonCountIndex = 19;
        int linkCountIndex = 20;
        int scriptsCountIndex = 21;
        int textLengthIndex = 23;
        int wordCountIndex = 24;

        System.out.println(features[imagesCountIndex]);
        System.out.println(features[buttonCountIndex]);
        System.out.println(features[linkCountIndex]);
        System.out.println(features[scriptsCountIndex]);
        System.out.println(features[textLengthIndex]);
        System.out.println(features[wordCountIndex]);

        return  features[imagesCountIndex] <= 2 ||
                features[buttonCountIndex] == 0 ||
                features[linkCountIndex] == 0 ||
                features[scriptsCountIndex] == 0 ||
                features[textLengthIndex] <= 100 ||
                features[wordCountIndex] <= 100;
    }

}
