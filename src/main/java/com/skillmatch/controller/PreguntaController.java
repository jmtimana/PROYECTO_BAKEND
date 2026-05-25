package com.skillmatch.controller;

import com.skillmatch.dto.request.PreguntaCreateRequest;
import com.skillmatch.dto.request.PreguntaUpdateRequest;
import com.skillmatch.dto.response.PreguntaResponse;
import com.skillmatch.service.PreguntaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PreguntaController {

    private final PreguntaService preguntaService;

    @PostMapping("/evaluaciones/{id}/preguntas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PreguntaResponse> createPregunta(
            @PathVariable Long id,
            @Valid @RequestBody PreguntaCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(preguntaService.createPregunta(id, request));
    }

    @PutMapping("/preguntas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PreguntaResponse> updatePregunta(
            @PathVariable Long id,
            @Valid @RequestBody PreguntaUpdateRequest request) {
        return ResponseEntity.ok(preguntaService.updatePregunta(id, request));
    }

    @DeleteMapping("/preguntas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePregunta(@PathVariable Long id) {
        preguntaService.deletePregunta(id);
        return ResponseEntity.noContent().build();
    }
}
