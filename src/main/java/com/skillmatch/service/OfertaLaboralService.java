package com.skillmatch.service;

import com.skillmatch.dto.request.OfertaLaboralCreateRequest;
import com.skillmatch.dto.request.OfertaLaboralUpdateRequest;
import com.skillmatch.dto.response.OfertaLaboralDetailResponse;
import com.skillmatch.dto.response.OfertaLaboralResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OfertaLaboralService {
    Page<OfertaLaboralResponse> getAllOfertas(Pageable pageable, String estado, String search);
    OfertaLaboralDetailResponse getOfertaById(Long id);
    OfertaLaboralResponse createOferta(OfertaLaboralCreateRequest request, Long empresaUserId);
    OfertaLaboralResponse updateOferta(Long id, OfertaLaboralUpdateRequest request, Long empresaUserId);
    void deleteOferta(Long id, Long empresaUserId);
}
