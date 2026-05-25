package com.skillmatch.controller;

import com.skillmatch.dto.request.EvaluacionCreateRequest;
import com.skillmatch.dto.request.EvaluacionUpdateRequest;
import com.skillmatch.dto.response.EvaluacionDetailResponse;
import com.skillmatch.dto.response.EvaluacionResponse;
import com.skillmatch.dto.response.PreguntaResponse;
import com.skillmatch.dto.response.ResultadoResponse;
import com.skillmatch.security.CustomUserDetails;
import com.skillmatch.service.EvaluacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/evaluaciones")
@RequiredArgsConstructor
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<EvaluacionResponse>> getAllEvaluaciones(Pageable pageable) {
        return ResponseEntity.ok(evaluacionService.getAllEvaluaciones(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<EvaluacionDetailResponse> getEvaluacionById(@PathVariable Long id) {
        return ResponseEntity.ok(evaluacionService.getEvaluacionById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EvaluacionResponse> createEvaluacion(
            @Valid @RequestBody EvaluacionCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluacionService.createEvaluacion(request, userDetails.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EvaluacionResponse> updateEvaluacion(
            @PathVariable Long id,
            @Valid @RequestBody EvaluacionUpdateRequest request) {
        return ResponseEntity.ok(evaluacionService.updateEvaluacion(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEvaluacion(@PathVariable Long id) {
        evaluacionService.deleteEvaluacion(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/iniciar")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ResultadoResponse> iniciarEvaluacion(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluacionService.iniciarEvaluacion(id, userDetails.getId()));
    }

    @GetMapping("/{id}/preguntas")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<PreguntaResponse>> getPreguntasByEvaluacion(@PathVariable Long id) {
        return ResponseEntity.ok(evaluacionService.getPreguntasByEvaluacion(id));
    }
}
