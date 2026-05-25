package com.skillmatch.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class EvaluacionEnviadaEvent extends ApplicationEvent {
    private final Long respuestaId;
    private final Long preguntaId;
    private final String codigo;
    private final String lenguaje;

    public EvaluacionEnviadaEvent(Object source, Long respuestaId, Long preguntaId, String codigo, String lenguaje) {
        super(source);
        this.respuestaId = respuestaId;
        this.preguntaId = preguntaId;
        this.codigo = codigo;
        this.lenguaje = lenguaje;
    }
}
