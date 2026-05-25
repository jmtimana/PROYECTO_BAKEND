package com.skillmatch.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmpresaUpdateRequest {
    private String ruc;
    private String razonSocial;
    private String sector;
    private String tamano;
    private String descripcion;
    private String web;
}
