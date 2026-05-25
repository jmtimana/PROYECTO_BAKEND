package com.skillmatch.service.impl;

import com.skillmatch.dto.request.RespuestaSubmitRequest;
import com.skillmatch.dto.response.RespuestaResponse;
import com.skillmatch.dto.mapper.RespuestaMapper;
import com.skillmatch.event.EvaluacionEnviadaEvent;
import com.skillmatch.exception.InvalidOperationException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.Evaluacion;
import com.skillmatch.model.entity.Pregunta;
import com.skillmatch.model.entity.Respuesta;
import com.skillmatch.model.entity.Resultado;
import com.skillmatch.model.entity.User;
import com.skillmatch.model.enums.EstadoEvaluacion;
import com.skillmatch.repository.EvaluacionRepository;
import com.skillmatch.repository.PreguntaRepository;
import com.skillmatch.repository.RespuestaRepository;
import com.skillmatch.repository.ResultadoRepository;
import com.skillmatch.repository.UserRepository;
import com.skillmatch.service.RespuestaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RespuestaServiceImpl implements RespuestaService {

    private final RespuestaRepository respuestaRepository;
    private final PreguntaRepository preguntaRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final ResultadoRepository resultadoRepository;
    private final UserRepository userRepository;
    private final RespuestaMapper respuestaMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public RespuestaResponse submitRespuesta(RespuestaSubmitRequest request, Long userId) {
        Pregunta pregunta = preguntaRepository.findById(request.getPreguntaId())
                .orElseThrow(() -> new ResourceNotFoundException("Pregunta", "id", request.getPreguntaId()));

        Evaluacion evaluacion = evaluacionRepository.findById(request.getEvaluacionId())
                .orElseThrow(() -> new ResourceNotFoundException("Evaluacion", "id", request.getEvaluacionId()));

        Resultado resultado = resultadoRepository.findByEvaluacionIdAndUserIdAndEstado(
                        request.getEvaluacionId(), userId, EstadoEvaluacion.EN_PROGRESO)
                .orElseThrow(() -> new InvalidOperationException("No hay una evaluación en progreso"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        int nuevoIntento = respuestaRepository.findByPreguntaIdAndUserIdAndEvaluacionId(
                request.getPreguntaId(), userId, request.getEvaluacionId())
                .map(r -> r.getIntentos() + 1)
                .orElse(1);

        resultado.setIntentos(resultado.getIntentos() != null ? resultado.getIntentos() + 1 : 1);
        resultadoRepository.save(resultado);

        Respuesta respuesta = Respuesta.builder()
                .user(user)
                .pregunta(pregunta)
                .evaluacion(evaluacion)
                .codigoEnviado(request.getCodigo())
                .lenguaje(request.getLenguaje())
                .estado("PENDIENTE")
                .intentos(nuevoIntento)
                .build();

        respuesta = respuestaRepository.save(respuesta);

        eventPublisher.publishEvent(new EvaluacionEnviadaEvent(
                this, respuesta.getId(), pregunta.getId(), request.getCodigo(), request.getLenguaje()));

        log.info("Respuesta enviada: {} por usuario {}", respuesta.getId(), userId);
        return respuestaMapper.toDto(respuesta);
    }
}
