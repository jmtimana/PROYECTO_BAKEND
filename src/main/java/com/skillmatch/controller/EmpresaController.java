package com.skillmatch.controller;

import com.skillmatch.dto.request.EmpresaUpdateRequest;
import com.skillmatch.dto.response.EmpresaResponse;
import com.skillmatch.security.CustomUserDetails;
import com.skillmatch.service.EmpresaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/empresas")
@RequiredArgsConstructor
public class EmpresaController {

    private final EmpresaService empresaService;

    @GetMapping("/{id}")
    public ResponseEntity<EmpresaResponse> getEmpresaById(@PathVariable Long id) {
        return ResponseEntity.ok(empresaService.getEmpresaById(id));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('EMPRESA')")
    public ResponseEntity<EmpresaResponse> updateEmpresa(
            @Valid @RequestBody EmpresaUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(empresaService.updateEmpresa(userDetails.getId(), request));
    }
}
