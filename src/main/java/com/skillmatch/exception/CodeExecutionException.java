package com.skillmatch.exception;

public class CodeExecutionException extends BusinessException {
    public CodeExecutionException(String message) {
        super(message, "CODE_EXECUTION_ERROR");
    }

    public CodeExecutionException(String message, Throwable cause) {
        super(message, "CODE_EXECUTION_ERROR", cause);
    }
}
