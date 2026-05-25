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
public class PostulacionResponse {
    private Long id;
    private Long userId;
    private String userName;
    private Long ofertaLaboralId;
    private String ofertaTitulo;
    private String estado;
    private String cartaPresentacion;
    private Double userSkillMatchScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
