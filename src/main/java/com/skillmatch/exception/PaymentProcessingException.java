package com.skillmatch.exception;

public class PaymentProcessingException extends BusinessException {
    public PaymentProcessingException(String message) {
        super(message, "PAYMENT_ERROR");
    }

    public PaymentProcessingException(String message, Throwable cause) {
        super(message, "PAYMENT_ERROR", cause);
    }
}
