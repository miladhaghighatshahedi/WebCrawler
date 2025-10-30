package com.mhs.WebCrawler.crawler.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class EntityNotFoundException extends RuntimeException {

    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "dd-MM-YYYY hh:mm:ss")
    private LocalDateTime localDateTime;
    private String path;
    private String type;


    public EntityNotFoundException() {
        super();
    }

    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String message,Throwable cause) {
        super(message,cause);
    }

}
