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
public class OfertaLaboralDetailResponse {
    private Long id;
    private Long empresaUserId;
    private String empresaNombre;
    private String empresaRazonSocial;
    private String titulo;
    private String descripcion;
    private String ubicacion;
    private String modalidad;
    private Double salarioMin;
    private Double salarioMax;
    private Double scoreMinimoRequerido;
    private String estado;
    private Set<HabilidadResponse> habilidades;
    private Integer postulacionesCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
