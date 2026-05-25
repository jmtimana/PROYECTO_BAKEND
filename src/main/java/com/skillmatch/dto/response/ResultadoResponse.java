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
public class ResultadoResponse {
    private Long id;
    private Long userId;
    private Long evaluacionId;
    private String evaluacionTitulo;
    private Double puntajeObtenido;
    private Double puntajeMaximo;
    private Double porcentaje;
    private String estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Integer intentos;
    private Long tiempoTotalSegundos;
}
