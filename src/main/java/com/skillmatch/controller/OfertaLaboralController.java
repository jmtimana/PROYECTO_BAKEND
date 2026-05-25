package com.skillmatch.controller;

import com.skillmatch.dto.request.OfertaLaboralCreateRequest;
import com.skillmatch.dto.request.OfertaLaboralUpdateRequest;
import com.skillmatch.dto.response.OfertaLaboralDetailResponse;
import com.skillmatch.dto.response.OfertaLaboralResponse;
import com.skillmatch.security.CustomUserDetails;
import com.skillmatch.service.OfertaLaboralService;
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
@RequestMapping("/api/v1/ofertas-laborales")
@RequiredArgsConstructor
public class OfertaLaboralController {

    private final OfertaLaboralService ofertaLaboralService;

    @GetMapping
    public ResponseEntity<Page<OfertaLaboralResponse>> getAllOfertas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(ofertaLaboralService.getAllOfertas(pageable, estado, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfertaLaboralDetailResponse> getOfertaById(@PathVariable Long id) {
        return ResponseEntity.ok(ofertaLaboralService.getOfertaById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<OfertaLaboralResponse> createOferta(
            @Valid @RequestBody OfertaLaboralCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ofertaLaboralService.createOferta(request, userDetails.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<OfertaLaboralResponse> updateOferta(
            @PathVariable Long id,
            @Valid @RequestBody OfertaLaboralUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ofertaLaboralService.updateOferta(id, request, userDetails.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<Void> deleteOferta(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        ofertaLaboralService.deleteOferta(id, userDetails.getId());
        return ResponseEntity.noContent().build();
    }
}
