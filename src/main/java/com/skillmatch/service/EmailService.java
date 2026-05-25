package com.skillmatch.service;

public interface EmailService {
    void sendWelcomeEmail(String to, String nombre);
    void sendEvaluacionCompletada(String to, String nombre, String evaluacion, Double score);
    void sendMatchEmpresa(String to, String empresaNombre, String ofertaTitulo, int candidatosCount);
    void sendPasswordRecovery(String to, String token);
    void sendEmail(String to, String subject, String htmlContent);
}
