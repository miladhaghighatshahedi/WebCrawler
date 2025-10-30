package com.mhs.WebCrawler.ai.crawler.selenium;

import com.mhs.WebCrawler.ai.crawler.helpers.UserAgentUtil;
import jakarta.annotation.PreDestroy;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.HasDevTools;

import org.openqa.selenium.devtools.v133.network.Network;
import org.openqa.selenium.devtools.v133.network.model.ResourceType;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Component("AISeleniumPageFetcher")
public class AISeleniumPageFetcher {

    private static final Logger logger = LoggerFactory.getLogger(AISeleniumPageFetcher.class);
    private static final ThreadLocal<WebDriver> webDriverPool = ThreadLocal.withInitial(() ->{
        long start = System.currentTimeMillis();
        WebDriver webDriver = new ChromeDriver(getChromeOptions());
        logger.info("###########INFO:WebDriver created in {} ms", System.currentTimeMillis() - start);
        return webDriver;
    });


    private static ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();

        options.addArguments(
                "--headless=new",                                // New headless mode (Chrome 109+)
                "--incognito",                                   // to prevent session persistence.
                "--disable-application-cache",                   // Prevents caching
                "--disk-cache-size=0",                           // Disables disk cache
                "--disable-blink-features=AutomationControlled", // Avoid bot detection
                "--disable-gpu",
                "--no-sandbox",
                "--window-size=1920,1080",
                "--disable-dev-shm-usage"
        );

        // Disable images
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.managed_default_content_settings.images", 2); // Disable images
        options.setExperimentalOption("prefs", prefs);
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);// Load only DOM, not images/CSS

        options.addArguments("--user-agent=" + UserAgentUtil.getRandomUserAgents());
        return options;
    }

    public Document fetchPage(String url){

        WebDriver driver = webDriverPool.get();
        String originalWindowHandle = driver.getWindowHandle();

        try {
            // open a new isolated window for this request
            driver.switchTo().newWindow(WindowType.WINDOW);
            String newWindowHandle = driver.getWindowHandle();

            // prevents waiting forever for a slow or stuck page (prevents infinite page loads).
           driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
           driver.get(url);

            // check for 404
            if (is404Page(driver)) {
                logger.warn("WARN: 404 detected for url: {}",url);
                return null;
            }


            //  Wait until page is fully loaded
            new WebDriverWait(driver, Duration.ofSeconds(20))
                    .until(d -> ((JavascriptExecutor) d).
                            executeScript("return document.readyState").equals("complete"));



            // Retrieves the fully loaded page source and parse it
            return Jsoup.parse(driver.getPageSource());

        } catch (TimeoutException e) {
            logger.error("ERROR: Timeout loading URL {}: {}", url, e.getMessage());
            throw new TimeoutException("Timeout error",e);
        } catch (WebDriverException e){
            logger.error("ERROR: error fetching page {} with the message {}",url,e.getMessage());
            throw new WebDriverException("WebDriver failure",e);
        }
        finally {
            // programmatic cleanup Before closing the window
            cleanUpBetweenRequest(driver);
            // close the isolated window and switch back to the original
            if(driver.getWindowHandles().size() > 1){
                driver.close(); // close the current window
                driver.switchTo().window(originalWindowHandle); // switch back to the original windows
            }
        }
    }

    public void cleanUpBetweenRequest(WebDriver webDriver){
        try {
            // Clear cookies, storage, and cache
            webDriver.manage().deleteAllCookies();
            ((JavascriptExecutor) webDriver).executeScript("window.localStorage.clear();");
            ((JavascriptExecutor) webDriver).executeScript("window.sessionStorage.clear();");

            // Navigate to a blank page to reset the browsing context
            webDriver.get("about:blank");
        }catch (Exception e){
            logger.warn("WARN: clean up failed between requests: {}", e.getMessage());
        }
    }

    private boolean is404Page(WebDriver driver) { // listen for events without reloading the page.

        try {

            // Get Chrome DevTools Session
            DevTools devTools = ((HasDevTools) driver).getDevTools();
            devTools.createSession();
            // Enable network monitoring
            devTools.send(Network.enable(Optional.empty(), Optional.empty(), Optional.empty()));

            AtomicBoolean is404 = new AtomicBoolean(false);
            // Listen for network responses
            devTools.addListener(Network.responseReceived(), response -> {
                Optional<ResourceType> resourceType = Optional.ofNullable(response.getType());
                if (resourceType.isPresent() &&  resourceType.get() == ResourceType.DOCUMENT && response.getResponse().getStatus() == 404) {
                    is404.set(true);
                }
            });

            // Short delay to capture network events // some websites require more time to send data
            Thread.sleep(5000);
            return is404.get();

        }catch (Exception e){
            logger.warn("404 check failed: {}", e.getMessage());
            return false;
        }

    }

    @PreDestroy  // Spring-managed cleanup
    public void destroy() {
        webDriverPool.get().quit();
        webDriverPool.remove();
    }

    public void closeOriginalWindow() {
        WebDriver driver = webDriverPool.get();
        if (driver != null) {
            driver.quit();  // Closes ALL windows and terminates WebDriver
            webDriverPool.remove(); // Clean up ThreadLocal
        }
    }

}