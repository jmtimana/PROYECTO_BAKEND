package com.skillmatch.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.Map;

@Getter
public class NotificacionEmailEvent extends ApplicationEvent {
    private final String destinatario;
    private final String tipo;
    private final Map<String, Object> datos;

    public NotificacionEmailEvent(Object source, String destinatario, String tipo, Map<String, Object> datos) {
        super(source);
        this.destinatario = destinatario;
        this.tipo = tipo;
        this.datos = datos;
    }
}
