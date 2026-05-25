package com.skillmatch.service.impl;

import com.skillmatch.event.MatchCandidatoEmpresaEvent;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.Habilidad;
import com.skillmatch.model.entity.OfertaLaboral;
import com.skillmatch.model.entity.User;
import com.skillmatch.repository.OfertaLaboralRepository;
import com.skillmatch.repository.UserRepository;
import com.skillmatch.service.MatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchingServiceImpl implements MatchingService {

    private final OfertaLaboralRepository ofertaLaboralRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Async
    public void calcularMatchAsync(Long ofertaId) {
        List<Map<String, Object>> matches = calcularMatch(ofertaId);
        OfertaLaboral oferta = ofertaLaboralRepository.findById(ofertaId)
                .orElseThrow(() -> new ResourceNotFoundException("OfertaLaboral", "id", ofertaId));
        eventPublisher.publishEvent(new MatchCandidatoEmpresaEvent(
                this, ofertaId, oferta.getEmpresaUser().getId(), matches));
        log.info("Match async completado para oferta: {} con {} candidatos", ofertaId, matches.size());
    }

    @Override
    public List<Map<String, Object>> calcularMatch(Long ofertaId) {
        OfertaLaboral oferta = ofertaLaboralRepository.findById(ofertaId)
                .orElseThrow(() -> new ResourceNotFoundException("OfertaLaboral", "id", ofertaId));

        Set<Long> ofertaHabilidadIds = oferta.getHabilidades().stream()
                .map(Habilidad::getId)
                .collect(Collectors.toSet());

        Double scoreMinimo = oferta.getScoreMinimoRequerido() != null
                ? oferta.getScoreMinimoRequerido() : 0.0;

        List<User> candidatos = userRepository.findAll().stream()
                .filter(u -> u.getTipo().name().equals("ESTUDIANTE"))
                .filter(u -> u.getSkillMatchScore() != null && u.getSkillMatchScore() >= scoreMinimo)
                .filter(u -> {
                    if (ofertaHabilidadIds.isEmpty()) return true;
                    Set<Long> userHabilidadIds = u.getHabilidades().stream()
                            .map(Habilidad::getId)
                            .collect(Collectors.toSet());
                    return userHabilidadIds.stream().anyMatch(ofertaHabilidadIds::contains);
                })
                .collect(Collectors.toList());

        return candidatos.stream()
                .map(user -> {
                    Map<String, Object> match = new HashMap<>();
                    match.put("userId", user.getId());
                    match.put("nombre", user.getNombre() + " " + user.getApellido());
                    match.put("email", user.getEmail());
                    match.put("skillMatchScore", user.getSkillMatchScore());
                    match.put("githubScore", user.getGithubScore());
                    match.put("githubUsername", user.getGithubUsername());

                    double matchScore = calcularMatchScore(user, oferta);
                    match.put("matchScore", Math.round(matchScore * 100.0) / 100.0);

                    return match;
                })
                .sorted(Comparator.<Map<String, Object>>comparingDouble(
                        m -> (Double) m.get("matchScore")).reversed())
                .collect(Collectors.toList());
    }

    private double calcularMatchScore(User user, OfertaLaboral oferta) {
        double scorePeso = 0.6;
        double habilidadPeso = 0.4;

        double scoreNormalizado = user.getSkillMatchScore() != null ? user.getSkillMatchScore() : 0.0;

        Set<Long> ofertaHabilidadIds = oferta.getHabilidades().stream()
                .map(Habilidad::getId)
                .collect(Collectors.toSet());
        Set<Long> userHabilidadIds = user.getHabilidades().stream()
                .map(Habilidad::getId)
                .collect(Collectors.toSet());

        double habilidadMatch = 0.0;
        if (!ofertaHabilidadIds.isEmpty()) {
            long matchCount = userHabilidadIds.stream().filter(ofertaHabilidadIds::contains).count();
            habilidadMatch = (double) matchCount / ofertaHabilidadIds.size();
        }

        return (scoreNormalizado * scorePeso) + (habilidadMatch * habilidadPeso);
    }
}
