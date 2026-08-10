package com.eddiecwh.url_shortner.exception;

public class ShortCodeInUseException extends RuntimeException {
    public ShortCodeInUseException(String message) {
        super(message);
    }
}
