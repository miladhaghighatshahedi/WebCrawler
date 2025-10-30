package com.mhs.WebCrawler.crawler.main;


import com.mhs.WebCrawler.crawler.user.User;

public interface CrawlingStrategy {

    CrawlingResult crawl(User user) throws Exception;
    String getName();

}
