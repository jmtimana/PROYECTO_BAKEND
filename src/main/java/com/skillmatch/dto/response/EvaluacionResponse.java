package com.skillmatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluacionResponse {
    private Long id;
    private String titulo;
    private String descripcion;
    private String tipo;
    private String dificultad;
    private Integer tiempoLimiteSegundos;
    private Integer puntajeMaximo;
    private Boolean activa;
    private Long createdBy;
    private Set<HabilidadResponse> habilidades;
    private LocalDateTime createdAt;
}
