package com.skillmatch.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluacionUpdateRequest {
    private String titulo;
    private String descripcion;
    private String tipo;
    private String dificultad;
    private Integer tiempoLimiteSegundos;
    private Integer puntajeMaximo;
    private Boolean activa;
    private Set<Long> habilidadIds;
}
