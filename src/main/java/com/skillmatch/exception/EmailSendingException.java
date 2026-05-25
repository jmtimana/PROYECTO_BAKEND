package com.skillmatch.exception;

public class EmailSendingException extends BusinessException {
    public EmailSendingException(String message) {
        super(message, "EMAIL_SENDING_ERROR");
    }

    public EmailSendingException(String message, Throwable cause) {
        super(message, "EMAIL_SENDING_ERROR", cause);
    }
}
