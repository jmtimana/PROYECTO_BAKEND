package com.skillmatch.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ScoreCalculator {

    public double calcularPuntajeFinal(double puntajeBase, double tiempoUsado, double tiempoLimite,
                                        int intentos, String dificultad) {
        double bonusVelocidad = 0;
        double proporcionTiempo = tiempoUsado / tiempoLimite;

        if (proporcionTiempo < 0.5) {
            bonusVelocidad = puntajeBase * 0.10;
        } else if (proporcionTiempo < 0.75) {
            bonusVelocidad = puntajeBase * 0.05;
        }

        double penalizacion = (intentos - 1) * puntajeBase * 0.05;
        if (penalizacion < 0) penalizacion = 0;

        double multiplicador = switch (dificultad.toUpperCase()) {
            case "FACIL" -> 1.0;
            case "MEDIO" -> 1.5;
            case "DIFICIL" -> 2.0;
            default -> 1.0;
        };

        return Math.max(0, (puntajeBase + bonusVelocidad - penalizacion) * multiplicador);
    }

    public double calcularGithubScore(int repos, int stars, int forks, int recentRepos, int lenguajesMatch) {
        return repos * 5 + stars * 2 + forks * 1 + recentRepos * 10 + lenguajesMatch * 15;
    }

    public double calcularSkillMatchScore(Double promedioEvalScore, Double githubScore) {
        double eval = promedioEvalScore != null ? promedioEvalScore : 0;
        double github = githubScore != null ? githubScore : 0;
        return eval * 0.7 + github * 0.3;
    }

    public double calcularMatchScore(double habilidadesMatch, double skillScore, double evalRecientes, double githubScore) {
        return habilidadesMatch * 0.4 + skillScore * 0.3 + evalRecientes * 0.2 + githubScore * 0.1;
    }
}
