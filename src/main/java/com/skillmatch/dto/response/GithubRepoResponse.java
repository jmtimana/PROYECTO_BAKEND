package com.skillmatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GithubRepoResponse {
    private String name;
    private String description;
    private String language;
    private Integer stars;
    private Integer forks;
    private String url;
}
