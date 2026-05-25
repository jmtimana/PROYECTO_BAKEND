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
public class EmpresaResponse {
    private Long id;
    private Long userId;
    private String ruc;
    private String razonSocial;
    private String sector;
    private String tamano;
    private String descripcion;
    private String web;
    private String suscripcion;
    private LocalDateTime createdAt;
}
