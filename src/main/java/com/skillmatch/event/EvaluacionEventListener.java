package com.skillmatch.event;

import com.skillmatch.service.PistonExecutionService;
import com.skillmatch.service.ResultadoService;
import com.skillmatch.service.ScoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EvaluacionEventListener {

    private final PistonExecutionService pistonExecutionService;
    private final ResultadoService resultadoService;
    private final ScoreService scoreService;

    @Async
    @EventListener
    public void handleEvaluacionEnviada(EvaluacionEnviadaEvent event) {
        log.info("Procesando evaluación enviada: respuestaId={}", event.getRespuestaId());
        pistonExecutionService.ejecutarAsync(event.getRespuestaId());
    }

    @Async
    @EventListener
    public void handleEvaluacionCompletada(EvaluacionCompletadaEvent event) {
        log.info("Evaluación completada: respuestaId={}, esCorrecta={}", event.getRespuestaId(), event.isEsCorrecta());
        resultadoService.verificarCompletitud(event.getEvaluacionId(), event.getUserId());
        scoreService.recalcular(event.getUserId());
    }
}
