package com.skillmatch.service;

import com.skillmatch.dto.request.EmpresaUpdateRequest;
import com.skillmatch.dto.request.RegisterRequest;
import com.skillmatch.dto.response.EmpresaResponse;
import com.skillmatch.model.entity.EmpresaPerfil;
import com.skillmatch.model.entity.User;

public interface EmpresaService {
    EmpresaResponse getEmpresaById(Long id);
    EmpresaResponse getEmpresaByUserId(Long userId);
    EmpresaResponse updateEmpresa(Long userId, EmpresaUpdateRequest request);
    EmpresaPerfil createEmpresaPerfil(User user, RegisterRequest request);
}
