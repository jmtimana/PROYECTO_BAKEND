package com.skillmatch.service;

import com.skillmatch.dto.request.PostulacionCreateRequest;
import com.skillmatch.dto.request.PostulacionEstadoRequest;
import com.skillmatch.dto.response.PostulacionResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostulacionService {
    PostulacionResponse postular(PostulacionCreateRequest request, Long userId);
    Page<PostulacionResponse> getMisPostulaciones(Long userId, Pageable pageable);
    Page<PostulacionResponse> getPostulacionesByOferta(Long ofertaId, Long empresaUserId, Pageable pageable);
    PostulacionResponse actualizarEstado(Long postulacionId, PostulacionEstadoRequest request, Long empresaUserId);
}
