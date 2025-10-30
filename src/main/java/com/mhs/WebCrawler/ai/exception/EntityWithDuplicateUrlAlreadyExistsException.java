package com.mhs.WebCrawler.ai.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class EntityWithDuplicateUrlAlreadyExistsException extends RuntimeException {

    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "dd-MM-YYYY hh:mm:ss")
    private LocalDateTime localDateTime;
    private String path;
    private String type;


    public EntityWithDuplicateUrlAlreadyExistsException() {
        super();
    }

    public EntityWithDuplicateUrlAlreadyExistsException(String message) {
        super(message);
    }

    public EntityWithDuplicateUrlAlreadyExistsException(String message, Throwable cause) {
        super(message,cause);
    }


}
