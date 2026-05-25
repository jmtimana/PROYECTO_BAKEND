package com.skillmatch.service.impl;

import com.skillmatch.client.PistonClient;
import com.skillmatch.event.EvaluacionCompletadaEvent;
import com.skillmatch.exception.CodeExecutionException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.Respuesta;
import com.skillmatch.repository.RespuestaRepository;
import com.skillmatch.service.PistonExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
@RequiredArgsConstructor
public class PistonExecutionServiceImpl implements PistonExecutionService {

    private final PistonClient pistonClient;
    private final RespuestaRepository respuestaRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Async
    public void ejecutarAsync(Long respuestaId) {
        Respuesta respuesta = respuestaRepository.findById(respuestaId)
                .orElseThrow(() -> new ResourceNotFoundException("Respuesta", "id", respuestaId));

        try {
            Map<String, Object> result = ejecutar(
                    respuesta.getCodigoEnviado(),
                    respuesta.getLenguaje(),
                    null);

            String output = "";
            Boolean esCorrecta = false;
            Long tiempoMs = 0L;
            Long memoriaKb = 0L;

            if (result.containsKey("run")) {
                Map<String, Object> runResult = (Map<String, Object>) result.get("run");
                output = (String) runResult.getOrDefault("output", "");
                Number time = (Number) runResult.get("time");
                tiempoMs = time != null ? (long) (time.doubleValue() * 1000) : 0L;
                Number memory = (Number) runResult.get("memory");
                memoriaKb = memory != null ? memory.longValue() : 0L;
            }

            esCorrecta = verificarSolucion(respuesta, output);

            respuesta.setSalidaObtenida(output);
            respuesta.setEsCorrecta(esCorrecta);
            respuesta.setTiempoEjecucionMs(tiempoMs);
            respuesta.setMemoriaKb(memoriaKb);
            respuesta.setEstado(esCorrecta ? "CORRECTA" : "INCORRECTA");
            respuestaRepository.save(respuesta);

            eventPublisher.publishEvent(new EvaluacionCompletadaEvent(
                    this, respuestaId, respuesta.getEvaluacion().getId(),
                    respuesta.getUser().getId(), esCorrecta, tiempoMs, memoriaKb));

            log.info("Código ejecutado para respuesta {}: correcta={}", respuestaId, esCorrecta);

        } catch (Exception e) {
            log.error("Error ejecutando código para respuesta {}: {}", respuestaId, e.getMessage());
            respuesta.setEstado("ERROR");
            respuesta.setSalidaObtenida("Error: " + e.getMessage());
            respuestaRepository.save(respuesta);
        }
    }

    @Override
    public Map<String, Object> ejecutar(String codigo, String lenguaje, String stdin) {
        try {
            String version = obtenerVersion(lenguaje);
            CompletableFuture<Map<String, Object>> future = pistonClient.executeCode(lenguaje, version, codigo, stdin);
            Map<String, Object> result = future.get();
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CodeExecutionException("Ejecución interrumpida: " + e.getMessage());
        } catch (ExecutionException e) {
            throw new CodeExecutionException("Error en ejecución: " + e.getMessage());
        }
    }

    private Boolean verificarSolucion(Respuesta respuesta, String salidaObtenida) {
        String solucionEsperada = respuesta.getPregunta().getSolucionEsperada();
        if (solucionEsperada == null || solucionEsperada.isEmpty()) {
            return false;
        }
        return solucionEsperada.trim().equals(salidaObtenida.trim());
    }

    private String obtenerVersion(String lenguaje) {
        return switch (lenguaje.toLowerCase()) {
            case "javascript" -> "18.15.0";
            case "python" -> "3.10.0";
            case "java" -> "15.0.2";
            case "cpp" -> "10.2.0";
            case "go" -> "1.16.0";
            case "ruby" -> "3.0.1";
            case "rust" -> "1.68.2";
            case "sql" -> "3.36.0";
            default -> "*";
        };
    }
}
