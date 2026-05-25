package com.skillmatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GithubProfileResponse {
    private String githubUsername;
    private String avatarUrl;
    private String bio;
    private Integer publicRepos;
    private Integer followers;
    private Integer following;
    private Double githubScore;
    private List<GithubRepoResponse> repos;
}
