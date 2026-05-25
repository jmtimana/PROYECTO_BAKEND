package com.skillmatch.exception;

public class EvaluacionAlreadyStartedException extends BusinessException {
    public EvaluacionAlreadyStartedException(String message) {
        super(message, "EVALUACION_ALREADY_STARTED");
    }
}
