package com.mhs.WebCrawler.crawler.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class CrawlerException extends RuntimeException{

    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "dd-MM-YYYY hh:mm:ss")
    private LocalDateTime localDateTime;
    private String path;
    private String type;


    public CrawlerException() {
        super();
    }

    public CrawlerException(String message) {
        super(message);
    }

    public CrawlerException(String message,Throwable cause) {
        super(message,cause);
    }

}
