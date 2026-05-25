package com.skillmatch.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;
import java.util.Map;

@Getter
public class MatchCandidatoEmpresaEvent extends ApplicationEvent {
    private final Long ofertaId;
    private final Long empresaUserId;
    private final List<Map<String, Object>> candidatos;

    public MatchCandidatoEmpresaEvent(Object source, Long ofertaId, Long empresaUserId,
                                       List<Map<String, Object>> candidatos) {
        super(source);
        this.ofertaId = ofertaId;
        this.empresaUserId = empresaUserId;
        this.candidatos = candidatos;
    }
}
