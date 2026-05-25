package com.skillmatch.exception;

public class RateLimitExceededException extends BusinessException {
    public RateLimitExceededException(String message) {
        super(message, "RATE_LIMIT_EXCEEDED");
    }
}
