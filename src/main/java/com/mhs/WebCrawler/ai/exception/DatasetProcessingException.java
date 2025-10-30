package com.mhs.WebCrawler.ai.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class DatasetProcessingException extends RuntimeException{

    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "dd-MM-YYYY hh:mm:ss")
    private LocalDateTime localDateTime;
    private String path;
    private String type;


    public DatasetProcessingException() {
        super();
    }

    public DatasetProcessingException(String message) {
        super(message);
    }

    public DatasetProcessingException(String message, Throwable cause) {
        super(message,cause);
    }

}
