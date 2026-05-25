package com.skillmatch.service;

import com.skillmatch.dto.request.GithubConnectRequest;
import com.skillmatch.dto.response.GithubProfileResponse;

public interface GithubService {
    GithubProfileResponse connect(GithubConnectRequest request, Long userId);
    GithubProfileResponse getProfile(Long userId);
    void syncAsync(Long userId);
    Double calcularGithubScore(Long userId);
}
