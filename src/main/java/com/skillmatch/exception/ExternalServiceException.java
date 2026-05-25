package com.skillmatch.exception;

public class ExternalServiceException extends BusinessException {
    public ExternalServiceException(String message) {
        super(message, "EXTERNAL_SERVICE_ERROR");
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, "EXTERNAL_SERVICE_ERROR", cause);
    }
}
