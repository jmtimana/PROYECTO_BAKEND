package com.skillmatch.controller;

import com.skillmatch.dto.response.ResultadoResponse;
import com.skillmatch.security.CustomUserDetails;
import com.skillmatch.service.ResultadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/resultados")
@RequiredArgsConstructor
public class ResultadoController {

    private final ResultadoService resultadoService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<ResultadoResponse>> getMisResultados(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Pageable pageable) {
        return ResponseEntity.ok(resultadoService.getMisResultados(userDetails.getId(), pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ResultadoResponse> getResultadoById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(resultadoService.getResultadoById(id, userDetails.getId()));
    }
}
