package com.skillmatch.service.impl;

import com.skillmatch.dto.request.EmpresaUpdateRequest;
import com.skillmatch.dto.request.RegisterRequest;
import com.skillmatch.dto.response.EmpresaResponse;
import com.skillmatch.dto.mapper.EmpresaMapper;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.EmpresaPerfil;
import com.skillmatch.model.entity.User;
import com.skillmatch.repository.EmpresaPerfilRepository;
import com.skillmatch.service.EmpresaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EmpresaServiceImpl implements EmpresaService {

    private final EmpresaPerfilRepository empresaPerfilRepository;
    private final EmpresaMapper empresaMapper;

    @Override
    @Transactional(readOnly = true)
    public EmpresaResponse getEmpresaById(Long id) {
        EmpresaPerfil empresa = empresaPerfilRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmpresaPerfil", "id", id));
        return empresaMapper.toDto(empresa);
    }

    @Override
    @Transactional(readOnly = true)
    public EmpresaResponse getEmpresaByUserId(Long userId) {
        EmpresaPerfil empresa = empresaPerfilRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("EmpresaPerfil", "userId", userId));
        return empresaMapper.toDto(empresa);
    }

    @Override
    public EmpresaResponse updateEmpresa(Long userId, EmpresaUpdateRequest request) {
        EmpresaPerfil empresa = empresaPerfilRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("EmpresaPerfil", "userId", userId));
        empresaMapper.updateEmpresaFromDto(request, empresa);
        empresa = empresaPerfilRepository.save(empresa);
        log.info("Perfil de empresa actualizado: {}", empresa.getId());
        return empresaMapper.toDto(empresa);
    }

    @Override
    public EmpresaPerfil createEmpresaPerfil(User user, RegisterRequest request) {
        EmpresaPerfil empresaPerfil = EmpresaPerfil.builder()
                .user(user)
                .ruc(request.getRuc())
                .razonSocial(request.getRazonSocial())
                .sector(request.getSector())
                .tamano(request.getTamano())
                .descripcion(request.getDescripcion())
                .web(request.getWeb())
                .build();
        empresaPerfil = empresaPerfilRepository.save(empresaPerfil);
        log.info("Perfil de empresa creado para usuario: {}", user.getId());
        return empresaPerfil;
    }
}
