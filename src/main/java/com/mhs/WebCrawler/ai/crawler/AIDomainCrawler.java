package com.mhs.WebCrawler.ai.crawler;

import com.mhs.WebCrawler.ai.crawler.helpers.AIDecompressEncoding;
import com.mhs.WebCrawler.ai.crawler.helpers.AIProductFeatureExtractor;
import com.mhs.WebCrawler.ai.crawler.jsoup.AIJSoupPageFetcher;
import com.mhs.WebCrawler.ai.crawler.selenium.AISeleniumPageFetcher;
import com.mhs.WebCrawler.ai.domain.AIDomain;
import com.mhs.WebCrawler.ai.domain.DomainService;
import com.mhs.WebCrawler.ai.feature.AIProductFeature;
import com.mhs.WebCrawler.ai.feature.AIProductFeatureService;
import org.jsoup.Connection;
import org.jsoup.nodes.Document;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;

@Primary
@Component("AIDomainCrawler")
public class AIDomainCrawler implements AIWebCrawler {

    private static final Logger logger = LoggerFactory.getLogger(AIDomainCrawler.class);
    private static final int DELAY = 2000; // Delay in milliseconds (e.g., 2000ms = 2 sec)


    private final AIJSoupPageFetcher aijSoupPageFetcher;
    private final AISeleniumPageFetcher aiSeleniumPageFetcher;
    private final AIDecompressEncoding AIDecompressEncoding;
    private final DomainService domainService;
    private final AIProductFeatureService AIProductFeatureService;
    private final AIProductFeatureExtractor AIProductFeatureExtractor;

    public AIDomainCrawler(AIJSoupPageFetcher aijSoupPageFetcher,
                           AISeleniumPageFetcher aiSeleniumPageFetcher,
                           AIDecompressEncoding AIDecompressEncoding,
                           DomainService domainService,
                           AIProductFeatureService AIProductFeatureService,
                           AIProductFeatureExtractor AIProductFeatureExtractor) {
        this.aijSoupPageFetcher = aijSoupPageFetcher;
        this.aiSeleniumPageFetcher = aiSeleniumPageFetcher;
        this.AIDecompressEncoding = AIDecompressEncoding;
        this.domainService = domainService;
        this.AIProductFeatureService = AIProductFeatureService;
        this.AIProductFeatureExtractor = AIProductFeatureExtractor;
    }

    @Override
    public void connect_extract_save(long startDomain, long endDomain, String crawlerType) {

        List<AIDomain> domainsBetweenStartAndEnd = domainService.findDomainsBetweenStartAndEnd(startDomain, endDomain);

        //Ensures only one thread takes a domain at a time. Prevents race conditions without locks.
        ConcurrentLinkedDeque<AIDomain> AIDomainQueue = new ConcurrentLinkedDeque<>(domainsBetweenStartAndEnd);

        int poolSize  = Math.min(20, Runtime.getRuntime().availableProcessors() / 2);
        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(poolSize);
        logger.info("INFO:  the Thread pool size is: {}",poolSize);

        //  submit recurring tasks based on pool size
        for (int i = 0; i < poolSize; i++) {
            executorService.scheduleWithFixedDelay(() -> {
                while (!AIDomainQueue.isEmpty()) {
                    AIDomain AIDomain = AIDomainQueue.poll();
                    if (AIDomain != null) {
                        Instant start = Instant.now();
                        processDomainWithRetry(AIDomain, 3);
                        long durationInMillis = Duration.between(start, Instant.now()).toMillis();
                        logger.info("INFO: Processed domain {} in {} ms *******************************", AIDomain.getUrl(), durationInMillis);
                    }
                }
            },0,DELAY,TimeUnit.MILLISECONDS);
        }

        executorService.shutdown(); // Trigger thread termination
        aiSeleniumPageFetcher.closeOriginalWindow();

        try {
            executorService.awaitTermination(30, TimeUnit.MINUTES); //Waits for tasks to finish (up to 30 minutes).
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            logger.error("ERROR: Thread was interrupted while waiting for execution: {} ",exception.getMessage());

        }

    }

    @Override
    public void connect_extract_save_by_id(long id, String crawlerType) {

        AIDomain AIDomain = domainService.findById(id);

        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);

        executorService.schedule(() -> processDomainWithRetry(AIDomain, 3), DELAY, TimeUnit.MILLISECONDS);

        executorService.shutdown();

        aiSeleniumPageFetcher.closeOriginalWindow();

        try {
            executorService.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            logger.error("Thread was interrupted while waiting for execution: " + exception.getMessage());

        }

    }

    @Override
    public void connect_extract_save_by_status(String status, String crawlerType) {
        List<AIDomain> AIDomainList = domainService.findAllByStatus(status);

        int poolSize = Math.min(20, Runtime.getRuntime().availableProcessors() / 2);
        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(poolSize);
        logger.info("INFO:  the Thread pool size is: {}",poolSize);

        ConcurrentLinkedDeque<AIDomain> AIDomainQueue = new ConcurrentLinkedDeque<>(AIDomainList);

        for (int i = 0; i < poolSize; i++) {
            executorService.scheduleWithFixedDelay(() -> {
                while (!AIDomainQueue.isEmpty()) {
                    AIDomain AIDomain = AIDomainQueue.poll();

                    if (AIDomain != null) {
                        Instant start = Instant.now();
                        processDomainWithRetry(AIDomain, 3);
                        long durationInMillis = Duration.between(start, Instant.now()).toMillis();
                        logger.info("INFO: Processed domain {} in {} ms *******************************", AIDomain.getUrl(), durationInMillis);
                    }
                }
            }, 0, DELAY, TimeUnit.MILLISECONDS);
        }

        executorService.shutdown();
        aiSeleniumPageFetcher.closeOriginalWindow();

        try {
            executorService.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            logger.error("Thread was interrupted while waiting for execution: {}" , exception.getMessage());

        }
    }




    private void processDomainWithRetry(AIDomain AIDomain, int maxRetries) {

        for (int attempts = 1; attempts <= maxRetries; attempts++) {

            try {
                logger.info("INFO: processing domain: {} (Thread: {})", AIDomain.getUrl(), Thread.currentThread().getName());
                logger.info("INFO: Processing domain: {} (attempts: {})", AIDomain.getUrl(), attempts);
                // STEP 1: fetch the response with JSoup
                Connection.Response response = aijSoupPageFetcher.fetchPage(AIDomain.getUrl());

                // STEP 2: decompress responseBody if gzip - Brotli - deflate encoding found
                byte[] responseBytes = response.bodyAsBytes();
                Document document = AIDecompressEncoding.decompressResponse(responseBytes);

                if (isHTTPAndHTML404(response,document)) {
                    logger.warn("WARN: 404 code received: {}", AIDomain.getUrl());
                    AIDomain.setStatus("jsoup-404_code");
                    domainService.updateDomain(AIDomain);
                    return; // stop further processing
                }

                // STEP 3:  check if the page is blocked
                if (isBlockedPage(document)) {
                    logger.info("INFO: Blocked page detected: switching to selenium {}", AIDomain.getUrl());

                    document = aiSeleniumPageFetcher.fetchPage(AIDomain.getUrl());

                    if (document == null || isBlockedPage(document)) {
                        logger.warn("WARN: domain blocked: {}", AIDomain.getUrl());
                        AIDomain.setStatus("blocked");
                        domainService.updateDomain(AIDomain);
                        return; // stop further processing
                    }
                }

                // STEP 4: extract HTML features
                double[] features = AIProductFeatureExtractor.extractFeatures(document, AIDomain.getUrl());

                // STEP 5: Check if the extracted features indicate missing elements (JavaScript needed)
                if (isJavaScriptExecutionNeeded(features)) {
                    logger.info("INFO: Extracted features indicate JavaScript is required, switching to Selenium {}", AIDomain.getUrl());

                    document = aiSeleniumPageFetcher.fetchPage(AIDomain.getUrl());// fetch page  with Selenium

                    if (document != null) {
                        features = AIProductFeatureExtractor.extractFeatures(document, AIDomain.getUrl());
                    }else {
                        logger.warn("WARN: 404 detected Selenium: {}", AIDomain.getUrl());
                        AIDomain.setStatus("selenium-404-code");
                        domainService.updateDomain(AIDomain);
                        return;
                    }

                    if (features == null) {  // If features are still invalid, mark domain as 'unrecognized'
                        logger.warn("WARN: Failed to extract features correctly even with Selenium: {}", AIDomain.getUrl());
                        AIDomain.setStatus("unrecognized");
                        domainService.updateDomain(AIDomain);
                        return;
                    }
                }

                //STEP 6: save HTML features
                AIProductFeature AIProductFeature = AIProductFeatureService.createProductFeature(features, AIDomain.getClassLabel());
                AIDomain.setAIProductFeature(AIProductFeature);
                AIDomain.setStatus("online");
                domainService.updateDomain(AIDomain);

                logger.info("INFO: Successfully processed domain: {}", AIDomain.getUrl());
                return; // success - stop the retry loop

            } catch (SocketTimeoutException e) {
                logger.error("**ERROR: Timeout while fetching URL: {} (attempts: {})", AIDomain.getUrl(), attempts);
            } catch (UnknownHostException e) {
                logger.error("**ERROR: Unknown host: {} (attempts: {})", AIDomain.getUrl(), attempts);
                break; // no need to retry for invalid domains
            } catch (MalformedURLException e) {
                logger.error("**ERROR: Invalid URL format: {}", AIDomain.getUrl());
                break; // no need to retry for invalid urls
            } catch (TimeoutException e){
                logger.error("**ERROR: Selenium encountered Timeout in url: {} (attempts: {}) (message: {})", AIDomain.getUrl(),attempts,e.getMessage());
            }catch (WebDriverException e){
                logger.error("**ERROR: Selenium encountered an error in url: {} (attempts: {}) (message: {})", AIDomain.getUrl(),attempts,e.getMessage());
            } catch (IOException e) {
                logger.error("**ERROR: General I/O error in url: {} (attempts: {}) (message: {})", AIDomain.getUrl(),attempts,e.getMessage());
            } catch (Exception e) {
                logger.error("**ERROR: Unexpected error in url: {} (message: {})", AIDomain.getUrl(),e.getMessage());
                break; // Don't retry unknown errors
            }

            try {
                    Thread.sleep(5000); // wait before retry
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.error("**ERROR: Thread interrupted during sleep: {}",e.getMessage());
                    break;
               }

            AIDomain.setStatus("offline");
            domainService.updateDomain(AIDomain);
        }
    }

    private boolean isBlockedPage(Document document) {
        String text = document.text().toLowerCase();
        return (text.contains("please verify") || document.text().toLowerCase().contains("access denied") || document.text().toLowerCase().contains("cloudflare"));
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

        return  features[imagesCountIndex] <= 2 ||
                features[buttonCountIndex] == 0 ||
                features[linkCountIndex] == 0 ||
                features[scriptsCountIndex] == 0 ||
                features[textLengthIndex] <= 100 ||
                features[wordCountIndex] <= 100;
    }

}
