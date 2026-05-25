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
public class OfertaLaboralUpdateRequest {
    private String titulo;
    private String descripcion;
    private String ubicacion;
    private String modalidad;
    private Double salarioMin;
    private Double salarioMax;
    private Double scoreMinimoRequerido;
    private String estado;
    private Set<Long> habilidadIds;
}
