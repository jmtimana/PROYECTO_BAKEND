package com.skillmatch.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluacionCreateRequest {
    @NotBlank
    private String titulo;

    private String descripcion;

    @NotBlank
    private String tipo;

    @NotBlank
    private String dificultad;

    private Integer tiempoLimiteSegundos;

    private Integer puntajeMaximo;

    private Boolean activa;

    private Set<Long> habilidadIds;
}
