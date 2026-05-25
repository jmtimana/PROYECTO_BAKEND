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
public class RespuestaSubmitRequest {
    @NotNull
    private Long preguntaId;

    @NotNull
    private Long evaluacionId;

    @NotBlank
    private String codigo;

    @NotBlank
    private String lenguaje;
}
