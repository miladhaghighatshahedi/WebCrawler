package com.mhs.WebCrawler.crawler.main;

import com.mhs.WebCrawler.crawler.user.User;
import com.mhs.WebCrawler.crawler.helper.RobotsTxtHandler;
import com.mhs.WebCrawler.crawler.user.UserService;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Primary
@Service("DomainCrawler")
public class DomainCrawler {

    private static final Logger logger = LoggerFactory.getLogger(DomainCrawler.class);
    private static final int DELAY = 2000; // Delay in milliseconds (e.g., 2000ms = 2 sec)
    private static final int MAX_RETRIES = 3;

    private final UserService userService;
    private final RobotsTxtHandler robotsTxtHandler;

    private static final Set<String> visitedUrls = new HashSet<>();
    private static final Set<String> restrictedUrls = new HashSet<>();
    private static final int MAX_DEPTH = 1000;
    private int currentDepth = 0;

    public DomainCrawler(UserService userService,
                         RobotsTxtHandler robotsTxtHandler) {
        this.userService = userService;
        this.robotsTxtHandler = robotsTxtHandler;
    }



    public void determineCrawlingStrategy(String url,CrawlingStrategy strategy){
        User user = userService.findByWebsiteAddress(url);

        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);

        executorService.schedule(() -> processClientWithRetry(user,MAX_RETRIES,strategy), DELAY, TimeUnit.MILLISECONDS);

        executorService.shutdown();

        try {
            executorService.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            logger.error("Thread was interrupted while waiting for execution: " + exception.getMessage());

        }
    }

    private void processClientWithRetry(User user, int maxRetries, CrawlingStrategy strategy) {
        for (int attempts = 1; attempts <= maxRetries; attempts++) {
            try {
                logger.info("Processing {} with strategy {} attempt {}", user.getWebsiteAddress(), strategy.getName(), attempts);

                CrawlingResult result = strategy.crawl(user);
                user.setAccountStatus(result.getStatus());
                user.setCrawlingStrategy(result.getStrategy());

                if (result.isSuccess()) {
                    logger.info("Success: {}", user.getWebsiteAddress());
                    userService.updateUser(user);
                    return;
                } else {
                    logger.warn("Failed attempt {} for {} - status: {}", attempts, user.getWebsiteAddress(), result.getStatus());
                }
            }catch (SocketTimeoutException e) {
                logger.error("**ERROR: Timeout while fetching URL: {} (attempts: {})", user.getWebsiteAddress(), attempts);
            } catch (UnknownHostException e) {
                logger.error("**ERROR: Unknown host: {} (attempts: {})", user.getWebsiteAddress(), attempts);
                break; // no need to retry for invalid clients
            } catch (MalformedURLException e) {
                logger.error("**ERROR: Invalid URL format: {}", user.getWebsiteAddress());
                break; // no need to retry for invalid urls
            } catch (TimeoutException e){
                logger.error("**ERROR: Selenium encountered Timeout in url: {} (attempts: {}) (message: {})", user.getWebsiteAddress(),attempts,e.getMessage());
            }catch (WebDriverException e){
                logger.error("**ERROR: Selenium encountered an error in url: {} (attempts: {}) (message: {})", user.getWebsiteAddress(),attempts,e.getMessage());
            } catch (IOException e) {
                logger.error("**ERROR: General I/O error in url: {} (attempts: {}) (message: {})", user.getWebsiteAddress(),attempts,e.getMessage());
            } catch (Exception e) {
                logger.error("**ERROR: Unexpected error in url: {} (message: {})", user.getWebsiteAddress(),e.getMessage());
                break; // Don't retry unknown errors
            }


            try {
                Thread.sleep(5000); // wait before retry
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("**ERROR: Thread interrupted during sleep: {}",e.getMessage());
                break;
            }


            userService.updateUser(user);

        }
    }






    public void fetchRobotTXT(String client) {
        robotsTxtHandler.fetchRobotsTxt(client);
    }

/**
    private void processClientWithRetry(Client client, int maxRetries) {

        for (int attempts = 1; attempts <= maxRetries; attempts++) {

            try {
                logger.info("INFO: processing client: {} (Thread: {}) (attempts: {})", client.getBaseURL(), Thread.currentThread().getName(),attempts);

                // STEP 1: fetch the response with JSoup
                Connection.Response response = jSoupPageFetcher.fetchPage(client.getBaseURL());

                // STEP 2: decompress responseBody if gzip - Brotli - deflate encoding found
                byte[] responseBytes = response.bodyAsBytes();
                Document document = decompressEncoding.decompressResponse(responseBytes);

                if (isHTTPAndHTML404(response,document)) {
                    logger.warn("WARN: 404 code received: {}", client.getBaseURL());
                    client.setStatus("jsoup-404_code");
                    clientService.updateClient(client);
                    return; // stop further processing
                }

                // STEP 3:  check if the page is blocked
                if (isBlockedPage(document)) {
                    logger.info("INFO: Blocked page detected: switching to selenium {}", client.getBaseURL());

                    document = seleniumPageFetcher.fetchPage(client.getBaseURL());

                    if (document == null || isBlockedPage(document)) {
                        logger.warn("WARN: client blocked: {}", client.getBaseURL());
                        client.setStatus("blocked");
                        clientService.updateClient(client);
                        return; // stop further processing
                    }
                }

                // STEP 4: extract HTML features
                double[] features = productFeatureExtractor.extractFeatures(document, client.getBaseURL());

                // STEP 5: Check if the extracted features indicate missing elements (JavaScript needed)
                if (isJavaScriptExecutionNeeded(features)) {
                    logger.info("INFO: Extracted features indicate JavaScript is required, switching to Selenium {}", client.getBaseURL());

                    document = seleniumPageFetcher.fetchPage(client.getBaseURL());// fetch page  with Selenium

                    if (document != null) {
                        features = productFeatureExtractor.extractFeatures(document, client.getBaseURL());
                    }
                    else {
                        logger.warn("WARN: 404 detected Selenium: {}", client.getBaseURL());
                        client.setStatus("selenium-404-code");
                        clientService.updateClient(client);
                        return;
                    }

                    if (features == null) {  // If features are still invalid, mark client as 'unrecognized'
                        logger.warn("WARN: Failed to extract features correctly even with Selenium: {}", client.getBaseURL());
                        client.setStatus("unrecognized");
                        clientService.updateClient(client);
                        return;
                    }

                }

                //STEP 6: save HTML features


                client.setStatus("online");
                clientService.updateClient(client);

                logger.info("INFO: Successfully processed client: {}", client.getBaseURL());
                return; // success - stop the retry loop

            } catch (SocketTimeoutException e) {
                logger.error("**ERROR: Timeout while fetching URL: {} (attempts: {})", client.getBaseURL(), attempts);
            } catch (UnknownHostException e) {
                logger.error("**ERROR: Unknown host: {} (attempts: {})", client.getBaseURL(), attempts);
                break; // no need to retry for invalid clients
            } catch (MalformedURLException e) {
                logger.error("**ERROR: Invalid URL format: {}", client.getBaseURL());
                break; // no need to retry for invalid urls
            } catch (TimeoutException e){
                logger.error("**ERROR: Selenium encountered Timeout in url: {} (attempts: {}) (message: {})",client.getBaseURL(),attempts,e.getMessage());
            }catch (WebDriverException e){
                logger.error("**ERROR: Selenium encountered an error in url: {} (attempts: {}) (message: {})",client.getBaseURL(),attempts,e.getMessage());
            } catch (IOException e) {
                logger.error("**ERROR: General I/O error in url: {} (attempts: {}) (message: {})",client.getBaseURL(),attempts,e.getMessage());
            } catch (Exception e) {
                logger.error("**ERROR: Unexpected error in url: {} (message: {})",client.getBaseURL(),e.getMessage());
                break; // Don't retry unknown errors
            }

            try {
                Thread.sleep(5000); // wait before retry
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("**ERROR: Thread interrupted during sleep: {}",e.getMessage());
                break;
            }

            client.setStatus("offline");
            clientService.updateClient(client);
        }
    }
**/
/**
    public void fetchProducts(String url,String baseURL,int maxRetries) {

        for (int attempts = 1; attempts <= maxRetries; attempts++) {

            // STEP 1: check internal and external restriction
            if (currentDepth > MAX_DEPTH || visitedUrls.contains(url) || restrictedUrls.contains(url) || !urlExtensionHandler.isThisURLExtensionAllowed(url)) {
                return; // stop further processing
            }

            // STEP 2: check if crawling this url is allowed based on robots.txt
            if (!robotsTxtHandler.isCrawlingAllowed(url, baseURL)) {
                logger.warn("WARN: url added to restricted url lists: {}", url);
                restrictedUrls.add(url);
                return; // stop further processing
            }

            // STEP 3: add current url to the visited url list
            logger.info("INFO: current url {} added to the visited url list, (Depth is: {})", url, currentDepth);
            visitedUrls.add(url);
            currentDepth++;

            try {

                // STEP 4: fetch the response with JSoup
                logger.info("INFO: URL ALLOWED -> processing url: {}", url);
                Connection.Response response = jSoupPageFetcher.fetchPage(url);

                // STEP 5: decompress responseBytes if gzip - Brotli - deflate encoding found
                byte[] responseBytes = response.bodyAsBytes();
                Document document = decompressEncoding.decompressResponse(responseBytes);

                // STEP 6: check 404 http and 404 html
                if (isHTTPAndHTML404(response, document)) {
                    logger.warn("WARN: jsoup-404-code error received: {}", url);
                    return; // stop further processing
                }

                // STEP 7: check if the page is blocked
                if (isBlockedPage(document)) {
                    logger.info("INFO: Blocked page detected: switching to selenium {}", url);
                    document = seleniumPageFetcher.fetchPage(url);

                    if (document == null || isBlockedPage(document)) {
                        logger.warn("WARN: client blocked: {}", url);
                        return; // stop further processing
                    }
                }

                // STEP 8: extract HTML Features from the url
                logger.info("INFO: extracting html features from the url: {}", url);
                double[] features = productFeatureExtractor.extractFeatures(document, url);


                // STEP 9: Check if the extracted features indicate missing elements (JavaScript needed)
                if (isJavaScriptExecutionNeeded(features)) {
                    logger.info("INFO: Extracted features indicate JavaScript is required, switching to Selenium {}", url);
                    document = seleniumPageFetcher.fetchPage(url);

                    if (document != null) {
                        features = productFeatureExtractor.extractFeatures(document, url);
                    } else {
                        logger.warn("WARN: selenium-404-code detected Selenium: {}", url);
                        return; //stop further processing
                    }

                    if (features == null) {  // If features are still invalid, mark client as 'unrecognized'
                        logger.warn("WARN: Failed to extract features correctly even with Selenium: {}", url);
                        return; //stop further processing
                    }
                }


                //STEP 10: predict if an url is product url or not


                 // part to predict product from non-product pages using ai model


                logger.info("INFO: finding links in the url {}",url);
                Elements links = document.select("a[href]");


                for (Element link : links) {
                    String absUrl = link.absUrl("href");
                    if (!absUrl.isEmpty()) {

                        if (!urlExtensionHandler.isThisURLExtensionAllowed(absUrl)) {
                            logger.warn("WARN: skipping absolute url {}", absUrl);
                            continue; // stop further processing
                        }

                        // Process plain <a> tags (no class name)
                        if (link.className().isEmpty() || !link.hasClass("page-link")) {
                            String normalizeUrl = normalizeUrlHandler.doNormalizeURL(absUrl);
                            if (normalizeUrl.startsWith(baseURL) && !visitedUrls.contains(normalizeUrl)) {
                                Thread.sleep(200000);
                                fetchProducts(normalizeUrl, baseURL,maxRetries);
                            }
                        }
                        // Process <a> tags with class "page-link"
                        else if (link.hasClass("page-link")) {
                            if (absUrl.startsWith(baseURL) && !visitedUrls.contains(absUrl)) {
                                Thread.sleep(200000);
                                fetchProducts(absUrl, baseURL,maxRetries);
                            }
                        }
                    }
                }
            } catch (SocketTimeoutException socketTimeoutException) {
                logger.error("**ERROR: Timeout while fetching URL: {} ", url);
            } catch (UnknownHostException e) {
                logger.error("**ERROR: Unknown host: {} ", url);
            } catch (MalformedURLException e) {
                logger.error("**ERROR: Invalid URL format: {}", url);
            } catch (TimeoutException e) {
                logger.error("**ERROR: Selenium encountered Timeout in url: {}  (message: {})", url, e.getMessage());
            } catch (WebDriverException e) {
                logger.error("**ERROR: Selenium encountered an error in url: {} (message: {})", url, e.getMessage());
            } catch (IOException e) {
                logger.error("**ERROR: General I/O error in url: {}  (message: {})", url, e.getMessage());
            } catch (Exception e) {
                logger.error("**ERROR: Unexpected error in url: {} (message: {})", url, e.getMessage());
            }

            try {
                Thread.sleep(50000); // wait before retry
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("**ERROR: Thread interrupted during sleep: {}", e.getMessage());
            } finally {
                currentDepth--;
            }
            currentDepth--;
        }
    }
**/


}
