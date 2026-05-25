package com.skillmatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreguntaResponse {
    private Long id;
    private Long evaluacionId;
    private String enunciado;
    private String tipoPregunta;
    private String lenguaje;
    private String codigoPlantilla;
    private Integer puntaje;
    private Integer orden;
    private LocalDateTime createdAt;
}
