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
public class UserDetailResponse {
    private Long id;
    private String email;
    private String nombre;
    private String apellido;
    private String tipo;
    private Double skillMatchScore;
    private Double githubScore;
    private String githubUsername;
    private LocalDateTime githubConnectedAt;
    private Set<HabilidadResponse> habilidades;
    private EmpresaResponse empresaPerfil;
    private LocalDateTime createdAt;
}
