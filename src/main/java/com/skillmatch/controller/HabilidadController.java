package com.skillmatch.controller;

import com.skillmatch.dto.request.HabilidadCreateRequest;
import com.skillmatch.dto.response.HabilidadResponse;
import com.skillmatch.service.HabilidadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/habilidades")
@RequiredArgsConstructor
public class HabilidadController {

    private final HabilidadService habilidadService;

    @GetMapping
    public ResponseEntity<List<HabilidadResponse>> getAllHabilidades() {
        return ResponseEntity.ok(habilidadService.getAllHabilidades());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HabilidadResponse> createHabilidad(
            @Valid @RequestBody HabilidadCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(habilidadService.createHabilidad(request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteHabilidad(@PathVariable Long id) {
        habilidadService.deleteHabilidad(id);
        return ResponseEntity.noContent().build();
    }
}
