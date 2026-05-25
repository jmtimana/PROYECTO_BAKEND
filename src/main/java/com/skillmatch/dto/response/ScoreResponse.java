package com.skillmatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoreResponse {
    private Long userId;
    private Double skillMatchScore;
    private Double githubScore;
    private Double totalScore;
    private String nivel;
}
