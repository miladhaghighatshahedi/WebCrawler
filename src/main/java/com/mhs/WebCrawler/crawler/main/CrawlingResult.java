package com.mhs.WebCrawler.crawler.main;

import lombok.*;
import org.jsoup.nodes.Document;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class CrawlingResult {

    private Document document;
    private double[] features;
    private String status;
    private String strategy;
    private boolean success;
}
