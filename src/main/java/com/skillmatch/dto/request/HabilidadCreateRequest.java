package com.skillmatch.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HabilidadCreateRequest {
    @NotBlank
    private String nombre;

    private String categoria;

    private String descripcion;
}
