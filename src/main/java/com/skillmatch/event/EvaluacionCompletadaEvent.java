package com.skillmatch.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class EvaluacionCompletadaEvent extends ApplicationEvent {
    private final Long respuestaId;
    private final Long evaluacionId;
    private final Long userId;
    private final boolean esCorrecta;
    private final Long tiempoMs;
    private final Long memoriaKb;

    public EvaluacionCompletadaEvent(Object source, Long respuestaId, Long evaluacionId, Long userId,
                                      boolean esCorrecta, Long tiempoMs, Long memoriaKb) {
        super(source);
        this.respuestaId = respuestaId;
        this.evaluacionId = evaluacionId;
        this.userId = userId;
        this.esCorrecta = esCorrecta;
        this.tiempoMs = tiempoMs;
        this.memoriaKb = memoriaKb;
    }
}
