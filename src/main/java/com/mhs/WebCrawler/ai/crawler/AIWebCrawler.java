package com.mhs.WebCrawler.ai.crawler;


public interface AIWebCrawler {

    void connect_extract_save(long startDomain,long endDomain,String crawlerType);

    void connect_extract_save_by_id(long id,String crawlerType);

    void connect_extract_save_by_status(String status,String crawlerType);

}
