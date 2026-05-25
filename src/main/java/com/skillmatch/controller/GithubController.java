package com.skillmatch.controller;

import com.skillmatch.dto.request.GithubConnectRequest;
import com.skillmatch.dto.response.GithubProfileResponse;
import com.skillmatch.security.CustomUserDetails;
import com.skillmatch.service.GithubService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/github")
@RequiredArgsConstructor
public class GithubController {

    private final GithubService githubService;

    @PostMapping("/connect")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<GithubProfileResponse> connect(
            @Valid @RequestBody GithubConnectRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(githubService.connect(request, userDetails.getId()));
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<GithubProfileResponse> getProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(githubService.getProfile(userDetails.getId()));
    }
}
