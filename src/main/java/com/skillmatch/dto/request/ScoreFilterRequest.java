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
public class ScoreFilterRequest {
    private Double scoreMin;
    private Double scoreMax;
    private Set<Long> habilidadIds;
    private String githubUsername;
}
