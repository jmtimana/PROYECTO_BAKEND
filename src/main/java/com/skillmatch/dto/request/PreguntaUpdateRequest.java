package com.skillmatch.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreguntaUpdateRequest {
    private String enunciado;
    private String tipoPregunta;
    private String lenguaje;
    private String codigoPlantilla;
    private String solucionEsperada;
    private String casosDePrueba;
    private Integer puntaje;
    private Integer orden;
}
