package com.example.Pixel2PDF.exception;

import org.springframework.http.HttpStatus;

public class ImageUploadException extends RuntimeException {

    private final HttpStatus status;

    public ImageUploadException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public ImageUploadException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
