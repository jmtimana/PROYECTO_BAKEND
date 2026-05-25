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
public class RespuestaResponse {
    private Long id;
    private Long userId;
    private Long preguntaId;
    private Long evaluacionId;
    private String codigoEnviado;
    private String lenguaje;
    private String salidaObtenida;
    private Boolean esCorrecta;
    private Long tiempoEjecucionMs;
    private Long memoriaKb;
    private Integer intentos;
    private String estado;
    private LocalDateTime createdAt;
}
