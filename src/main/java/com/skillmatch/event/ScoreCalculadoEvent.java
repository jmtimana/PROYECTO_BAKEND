package com.skillmatch.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ScoreCalculadoEvent extends ApplicationEvent {
    private final Long userId;
    private final Double nuevoScore;
    private final Long evaluacionId;

    public ScoreCalculadoEvent(Object source, Long userId, Double nuevoScore, Long evaluacionId) {
        super(source);
        this.userId = userId;
        this.nuevoScore = nuevoScore;
        this.evaluacionId = evaluacionId;
    }
}
