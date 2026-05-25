package com.skillmatch.controller;

import com.skillmatch.dto.request.PostulacionCreateRequest;
import com.skillmatch.dto.request.PostulacionEstadoRequest;
import com.skillmatch.dto.response.PostulacionResponse;
import com.skillmatch.security.CustomUserDetails;
import com.skillmatch.service.PostulacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/postulaciones")
@RequiredArgsConstructor
public class PostulacionController {

    private final PostulacionService postulacionService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostulacionResponse> postular(
            @Valid @RequestBody PostulacionCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postulacionService.postular(request, userDetails.getId()));
    }

    @GetMapping("/mis-postulaciones")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<PostulacionResponse>> getMisPostulaciones(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Pageable pageable) {
        return ResponseEntity.ok(postulacionService.getMisPostulaciones(userDetails.getId(), pageable));
    }

    @GetMapping("/oferta/{id}")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<Page<PostulacionResponse>> getPostulacionesByOferta(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Pageable pageable) {
        return ResponseEntity.ok(postulacionService.getPostulacionesByOferta(id, userDetails.getId(), pageable));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<PostulacionResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody PostulacionEstadoRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(postulacionService.actualizarEstado(id, request, userDetails.getId()));
    }
}
