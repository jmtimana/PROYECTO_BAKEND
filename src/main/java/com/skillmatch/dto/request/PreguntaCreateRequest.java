package com.skillmatch.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreguntaCreateRequest {
    @NotBlank
    private String enunciado;

    @NotBlank
    private String tipoPregunta;

    private String lenguaje;

    private String codigoPlantilla;

    private String solucionEsperada;

    private String casosDePrueba;

    @NotNull
    private Integer puntaje;

    private Integer orden;
}
