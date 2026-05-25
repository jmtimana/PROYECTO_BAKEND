package com.skillmatch.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class UsuarioRegistradoEvent extends ApplicationEvent {
    private final Long userId;
    private final String email;
    private final String tipo;

    public UsuarioRegistradoEvent(Object source, Long userId, String email, String tipo) {
        super(source);
        this.userId = userId;
        this.email = email;
        this.tipo = tipo;
    }
}
