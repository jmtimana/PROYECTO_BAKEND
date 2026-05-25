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
public class OfertaLaboralCreateRequest {
    @NotBlank
    private String titulo;

    @NotBlank
    private String descripcion;

    private String ubicacion;

    private String modalidad;

    private Double salarioMin;

    private Double salarioMax;

    private Double scoreMinimoRequerido;

    private Set<Long> habilidadIds;
}
