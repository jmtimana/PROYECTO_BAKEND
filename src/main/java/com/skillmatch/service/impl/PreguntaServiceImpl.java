package com.skillmatch.service.impl;

import com.skillmatch.dto.request.PreguntaCreateRequest;
import com.skillmatch.dto.request.PreguntaUpdateRequest;
import com.skillmatch.dto.response.PreguntaResponse;
import com.skillmatch.dto.mapper.PreguntaMapper;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.Evaluacion;
import com.skillmatch.model.entity.Pregunta;
import com.skillmatch.repository.EvaluacionRepository;
import com.skillmatch.repository.PreguntaRepository;
import com.skillmatch.service.PreguntaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PreguntaServiceImpl implements PreguntaService {

    private final PreguntaRepository preguntaRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final PreguntaMapper preguntaMapper;

    @Override
    public PreguntaResponse createPregunta(Long evaluacionId, PreguntaCreateRequest request) {
        Evaluacion evaluacion = evaluacionRepository.findById(evaluacionId)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluacion", "id", evaluacionId));

        Pregunta pregunta = preguntaMapper.toEntity(request);
        pregunta.setEvaluacion(evaluacion);

        pregunta = preguntaRepository.save(pregunta);
        log.info("Pregunta creada: {} en evaluación {}", pregunta.getId(), evaluacionId);
        return preguntaMapper.toDto(pregunta);
    }

    @Override
    public PreguntaResponse updatePregunta(Long id, PreguntaUpdateRequest request) {
        Pregunta pregunta = preguntaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pregunta", "id", id));

        preguntaMapper.updatePreguntaFromDto(request, pregunta);
        pregunta = preguntaRepository.save(pregunta);
        log.info("Pregunta actualizada: {}", id);
        return preguntaMapper.toDto(pregunta);
    }

    @Override
    public void deletePregunta(Long id) {
        if (!preguntaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pregunta", "id", id);
        }
        preguntaRepository.deleteById(id);
        log.info("Pregunta eliminada: {}", id);
    }
}
