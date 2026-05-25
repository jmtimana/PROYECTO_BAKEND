package com.skillmatch.service.impl;

import com.skillmatch.dto.response.ResultadoResponse;
import com.skillmatch.dto.mapper.ResultadoMapper;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.Resultado;
import com.skillmatch.model.enums.EstadoEvaluacion;
import com.skillmatch.repository.ResultadoRepository;
import com.skillmatch.service.ResultadoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ResultadoServiceImpl implements ResultadoService {

    private final ResultadoRepository resultadoRepository;
    private final ResultadoMapper resultadoMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ResultadoResponse> getMisResultados(Long userId, Pageable pageable) {
        List<Resultado> resultados = resultadoRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<ResultadoResponse> responses = resultados.stream()
                .map(resultadoMapper::toDto)
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), responses.size());
        List<ResultadoResponse> pageContent = start < end ? responses.subList(start, end) : List.of();

        return new PageImpl<>(pageContent, pageable, responses.size());
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoResponse getResultadoById(Long id, Long userId) {
        Resultado resultado = resultadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resultado", "id", id));

        if (!resultado.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Resultado", "id", id);
        }

        return resultadoMapper.toDto(resultado);
    }

    @Override
    @Transactional(readOnly = true)
    public ResultadoResponse verificarCompletitud(Long evaluacionId, Long userId) {
        Resultado resultado = resultadoRepository.findByEvaluacionIdAndUserId(evaluacionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resultado", "evaluacionId", evaluacionId));

        return resultadoMapper.toDto(resultado);
    }
}
