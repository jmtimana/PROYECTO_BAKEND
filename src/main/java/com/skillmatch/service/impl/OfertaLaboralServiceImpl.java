package com.skillmatch.service.impl;

import com.skillmatch.dto.request.OfertaLaboralCreateRequest;
import com.skillmatch.dto.request.OfertaLaboralUpdateRequest;
import com.skillmatch.dto.response.OfertaLaboralDetailResponse;
import com.skillmatch.dto.response.OfertaLaboralResponse;
import com.skillmatch.dto.mapper.OfertaLaboralMapper;
import com.skillmatch.exception.ForbiddenException;
import com.skillmatch.exception.InvalidOperationException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.Habilidad;
import com.skillmatch.model.entity.OfertaLaboral;
import com.skillmatch.model.entity.User;
import com.skillmatch.model.enums.EstadoOferta;
import com.skillmatch.repository.HabilidadRepository;
import com.skillmatch.repository.OfertaLaboralRepository;
import com.skillmatch.repository.PostulacionRepository;
import com.skillmatch.repository.UserRepository;
import com.skillmatch.service.OfertaLaboralService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OfertaLaboralServiceImpl implements OfertaLaboralService {

    private final OfertaLaboralRepository ofertaLaboralRepository;
    private final UserRepository userRepository;
    private final HabilidadRepository habilidadRepository;
    private final PostulacionRepository postulacionRepository;
    private final OfertaLaboralMapper ofertaLaboralMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<OfertaLaboralResponse> getAllOfertas(Pageable pageable, String estado, String search) {
        Specification<OfertaLaboral> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (estado != null && !estado.isEmpty()) {
                try {
                    predicates.add(cb.equal(root.get("estado"), EstadoOferta.valueOf(estado.toUpperCase())));
                } catch (IllegalArgumentException e) {
                    log.warn("Estado de oferta inválido en filtro: {}", estado);
                }
            }
            if (search != null && !search.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("titulo")), "%" + search.toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return ofertaLaboralRepository.findAll(spec, pageable).map(ofertaLaboralMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public OfertaLaboralDetailResponse getOfertaById(Long id) {
        OfertaLaboral oferta = ofertaLaboralRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OfertaLaboral", "id", id));
        return ofertaLaboralMapper.toDetailDto(oferta);
    }

    @Override
    public OfertaLaboralResponse createOferta(OfertaLaboralCreateRequest request, Long empresaUserId) {
        User empresaUser = userRepository.findById(empresaUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", empresaUserId));

        OfertaLaboral oferta = ofertaLaboralMapper.toEntity(request);
        oferta.setEmpresaUser(empresaUser);
        oferta.setEstado(EstadoOferta.ACTIVA);

        if (request.getHabilidadIds() != null && !request.getHabilidadIds().isEmpty()) {
            Set<Habilidad> habilidades = new HashSet<>(habilidadRepository.findAllById(request.getHabilidadIds()));
            oferta.setHabilidades(habilidades);
        }

        oferta = ofertaLaboralRepository.save(oferta);
        log.info("Oferta laboral creada: {} por empresa {}", oferta.getId(), empresaUserId);
        return ofertaLaboralMapper.toDto(oferta);
    }

    @Override
    public OfertaLaboralResponse updateOferta(Long id, OfertaLaboralUpdateRequest request, Long empresaUserId) {
        OfertaLaboral oferta = ofertaLaboralRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OfertaLaboral", "id", id));

        if (!oferta.getEmpresaUser().getId().equals(empresaUserId)) {
            throw new ForbiddenException("No tienes permisos para modificar esta oferta");
        }

        ofertaLaboralMapper.updateOfertaFromDto(request, oferta);

        if (request.getEstado() != null) {
            try {
                oferta.setEstado(EstadoOferta.valueOf(request.getEstado().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new InvalidOperationException("Estado de oferta inválido: " + request.getEstado()
                        + ". Valores permitidos: ACTIVA, CERRADA, PAUSADA");
            }
        }
        if (request.getHabilidadIds() != null) {
            Set<Habilidad> habilidades = new HashSet<>(habilidadRepository.findAllById(request.getHabilidadIds()));
            oferta.setHabilidades(habilidades);
        }

        oferta = ofertaLaboralRepository.save(oferta);
        log.info("Oferta laboral actualizada: {}", id);
        return ofertaLaboralMapper.toDto(oferta);
    }

    @Override
    public void deleteOferta(Long id, Long empresaUserId) {
        OfertaLaboral oferta = ofertaLaboralRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OfertaLaboral", "id", id));

        if (!oferta.getEmpresaUser().getId().equals(empresaUserId)) {
            throw new ForbiddenException("No tienes permisos para eliminar esta oferta");
        }

        if (postulacionRepository.existsByOfertaLaboralId(id)) {
            throw new InvalidOperationException(
                    "No se puede eliminar la oferta porque tiene postulaciones activas. Cámbiala a estado CERRADA.");
        }

        ofertaLaboralRepository.deleteById(id);
        log.info("Oferta laboral eliminada: {}", id);
    }
}
