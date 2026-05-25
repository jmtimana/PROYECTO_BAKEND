package com.skillmatch.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Constants {

    public static final String API_BASE_PATH = "/api/v1";
    public static final String TOKEN_TYPE = "Bearer";

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_EMPRESA = "ROLE_EMPRESA";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    public static final String TIPO_ESTUDIANTE = "ESTUDIANTE";
    public static final String TIPO_EMPRESA = "EMPRESA";

    public static final int GITHUB_SCORE_REPO_MULTIPLIER = 5;
    public static final int GITHUB_SCORE_STAR_MULTIPLIER = 2;
    public static final int GITHUB_SCORE_FORK_MULTIPLIER = 1;
    public static final int GITHUB_SCORE_RECENT_MULTIPLIER = 10;
    public static final int GITHUB_SCORE_LANGUAGE_MULTIPLIER = 15;

    public static final double SKILL_MATCH_WEIGHT = 0.7;
    public static final double GITHUB_WEIGHT = 0.3;

    public static final double MATCH_HABILIDADES_WEIGHT = 0.4;
    public static final double MATCH_SKILL_SCORE_WEIGHT = 0.3;
    public static final double MATCH_EVAL_RECIENTES_WEIGHT = 0.2;
    public static final double MATCH_GITHUB_WEIGHT = 0.1;

    public static final double MATCH_THRESHOLD = 0.7;

    public static final int MAX_LOGIN_ATTEMPTS = 5;
    public static final long LOCK_DURATION_MINUTES = 15;
}
