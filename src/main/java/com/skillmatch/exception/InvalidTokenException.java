package com.skillmatch.exception;

public class InvalidTokenException extends BusinessException {
    public InvalidTokenException(String message) {
        super(message, "INVALID_TOKEN");
    }
}
