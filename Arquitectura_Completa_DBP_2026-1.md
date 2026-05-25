# ARQUITECTURA COMPLETA — SkillMatch Platform
## CS 2031 - Desarrollo Basado en Plataforma (DBP 2026-1)
### Versión Final Optimizada — Lista para Implementación Backend

---

## EQUIPO

| Integrante | Código |
|------------|--------|
| Jose Manuel Timana Carmona | 202510502 |
| Mihaela Alessandra Carbajal Inga | 202310649 |
| Saúl Andrés Saavedra Soriano | 202510429 |
| Gabriel Ormachea Mamani | 202510633 |
| Omar Alonso Guzman Harvey | 202510519 |

---

## 1. RESUMEN DEL SISTEMA

**SkillMatch Platform** es una plataforma web que evalúa habilidades técnicas reales de estudiantes mediante pruebas automatizadas ejecutadas en sandbox (Piston) y datos externos (GitHub API), generando un score dinámico ponderado para conectar candidatos verificados con empresas que buscan talento técnico específico.

### Correcciones Aplicadas Respecto al Plan Original

| # | Problema Original | Corrección Aplicada |
|---|---|---|
| 1 | Registro empresa ambiguo (2 endpoints) | Autenticación unificada: tabla `users` con campo `tipo` + perfil extendido |
| 2 | `Empresa` no cubierta por `CustomUserDetailsService` | Único `CustomUserDetailsService` carga por email sin importar tipo |
| 3 | `empresa_roles` innecesaria | Rol asignado automáticamente al registrar por tipo de usuario |
| 4 | Campos `skillMatchScore` y `githubScore` ausentes del modelo | Agregados explícitamente a entidad `User` |
| 5 | Falta `POST /auth/logout` | Endpoint de logout agrega invalidación de refresh token |
| 6 | Falta `PATCH /postulaciones/{id}/estado` | Endpoint agregado con autorización solo a empresa dueña |
| 7 | Falta `DELETE` en endpoints | Agregados para ofertas laborales y evaluaciones |
| 8 | `@EnableScheduling` no mencionado | `SchedulingConfig.java` explícita con `@EnableScheduling` |
| 9 | `PreguntaUpdateRequest` ausente | DTO y endpoint `PUT /preguntas/{id}` agregados |

---

## 2. STACK TECNOLÓGICO JUSTIFICADO

| Tecnología | Versión | Justificación |
|---|---|---|
| **Java** | 17 LTS | Versión LTS estable, Records, Pattern Matching, soporte hasta 2029 |
| **Spring Boot** | 3.2.x | Autoconfiguración, integra Spring Security 6, WebFlux disponible |
| **Spring Data JPA** | incluido | Abstracción repositorio, queries derivadas, Specification para filtros |
| **Spring Security** | 6.x | JWT stateless, @PreAuthorize por método, CORS nativo |
| **PostgreSQL** | 15 | ACID completo, JSONB si se necesita, soporte TestContainers estable |
| **MapStruct** | 1.5.x | Generación en tiempo de compilación, cero reflexión, sin overhead |
| **Piston API** | v2 (self-hosted) | Sandbox real con namespaces/cgroups, gratuito, 60+ lenguajes |
| **Resend** | SDK Java | 100 emails/día gratuito, plantillas HTML, API simple |
| **Stripe** | SDK Java 24.x | Modo test, webhooks, clientSecret para frontend |
| **GitHub API** | v3 REST | Obtención de repositorios, lenguajes, actividad del usuario |
| **WebClient** | Spring WebFlux | Llamadas HTTP no bloqueantes a APIs externas |
| **TestContainers** | 1.19.x | PostgreSQL real en tests de integración, reproducible |
| **JaCoCo** | 0.8.x | Medición de cobertura, meta >80% |
| **Springdoc OpenAPI** | 2.x | Swagger UI en /swagger-ui.html, documentación automática |
| **Docker Compose** | local dev | Levanta PostgreSQL + Piston con un solo comando |

---

## 3. ARQUITECTURA EN CAPAS

```
┌──────────────────────────────────────────────────────────────────────┐
│                           FRONTEND (React)                           │
│                    (No parte de este entregable)                     │
└──────────────────────────────┬───────────────────────────────────────┘
                               │ HTTPS / REST JSON
┌──────────────────────────────▼───────────────────────────────────────┐
│                        CONTROLLER LAYER                               │
│                                                                       │
│  AuthController · UserController · EmpresaController                 │
│  EvaluacionController · PreguntaController · RespuestaController     │
│  ResultadoController · HabilidadController                           │
│  OfertaLaboralController · PostulacionController                     │
│  GithubController · PaymentController                                │
│                                                                       │
│  REGLAS:                                                              │
│  · Solo maneja HTTP (request/response, status codes)                 │
│  · @Valid en todos los @RequestBody                                   │
│  · Delega TODO a servicios — cero lógica de negocio                  │
│  · Retorna ResponseEntity<T> con status codes semánticos             │
│  · @PreAuthorize para control de acceso por rol                      │
└──────────────────────────────┬───────────────────────────────────────┘
                               │
┌──────────────────────────────▼───────────────────────────────────────┐
│                         SERVICE LAYER                                  │
│                                                                       │
│  AuthService · UserService · EmpresaService · EvaluacionService      │
│  PreguntaService · RespuestaService · ResultadoService · ScoreService│
│  HabilidadService · OfertaLaboralService · PostulacionService        │
│  GithubService · EmailService · PistonExecutionService               │
│  NotificationService · StripeService · MatchingService               │
│                                                                       │
│  REGLAS:                                                              │
│  · Toda la lógica de negocio vive aquí                               │
│  · Interfaces + Implementaciones (InversionDeDependencia)            │
│  · Inyección por constructor (@RequiredArgsConstructor)              │
│  · Métodos < 30 líneas, una responsabilidad por servicio             │
│  · @Transactional donde se modifica estado                           │
└──────────────────────────────┬───────────────────────────────────────┘
                               │
┌──────────────────────────────▼───────────────────────────────────────┐
│                       REPOSITORY LAYER                                │
│                                                                       │
│  UserRepository · EvaluacionRepository · PreguntaRepository         │
│  RespuestaRepository · ResultadoRepository · HabilidadRepository    │
│  OfertaLaboralRepository · PostulacionRepository · RoleRepository   │
│  RefreshTokenRepository                                               │
│                                                                       │
│  REGLAS:                                                              │
│  · Extienden JpaRepository<T, Long>                                  │
│  · JpaSpecificationExecutor para filtros dinámicos                   │
│  · Queries derivadas o @Query JPQL — sin SQL nativo salvo necesidad  │
│  · Nunca llamados directamente desde controllers                     │
└──────────────────────────────┬───────────────────────────────────────┘
                               │
┌──────────────────────────────▼───────────────────────────────────────┐
│                       INFRAESTRUCTURA                                 │
│                                                                       │
│  Spring Security 6 (JWT stateless, BCrypt, CORS)                    │
│  @Async + ThreadPoolTaskExecutor (5 core / 10 max / 100 queue)       │
│  ApplicationEventPublisher + @EventListener (desacoplamiento)        │
│  @Scheduled + @EnableScheduling (jobs periódicos)                   │
│  GlobalExceptionHandler @ControllerAdvice (manejo centralizado)      │
│  WebClient (llamadas no bloqueantes a Piston, GitHub, Resend)        │
│  MapStruct (mapeo Entity ↔ DTO en tiempo de compilación)             │
│  TestContainers + JaCoCo (calidad y cobertura de tests)              │
└──────────────────────────────────────────────────────────────────────┘
```

---

## 4. MODELO DE ENTIDADES (BD NORMALIZADA)

### 4.1 Diagrama de Entidades

```
┌─────────────────────────────────────────────────────────────────────┐
│                           users                                      │
│  id (PK) · email (UNIQUE) · password_hash · nombre · apellido       │
│  tipo (ENUM: ESTUDIANTE, EMPRESA) · skill_match_score (Double)      │
│  github_score (Double) · github_username · github_token (encrypted) │
│  github_connected_at · created_at · updated_at                      │
└───────────────┬──────────────────────────┬──────────────────────────┘
                │ 1:1 (si tipo=EMPRESA)    │ 1:N
                ▼                          ▼
┌──────────────────────────┐  ┌──────────────────────────────────────┐
│      empresa_perfiles    │  │           resultados                 │
│  id (PK)                 │  │  id · user_id (FK) · evaluacion_id   │
│  user_id (FK, UNIQUE)    │  │  puntaje_obtenido · puntaje_maximo   │
│  ruc (UNIQUE)            │  │  porcentaje · estado (ENUM)          │
│  razon_social            │  │  fecha_inicio · fecha_fin            │
│  sector · tamano         │  │  intentos · tiempo_total_segundos    │
│  descripcion · web       │  └──────────────────────────────────────┘
│  suscripcion (ENUM)      │
│  stripe_customer_id      │
└──────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                          evaluaciones                                │
│  id · titulo · descripcion · tipo (ENUM: PROGRAMACION, SQL, LOGICA) │
│  dificultad (ENUM: FACIL, MEDIO, DIFICIL) · tiempo_limite_segundos  │
│  puntaje_maximo · activa (Boolean) · created_by (FK users)          │
└───────────────┬──────────────────────────────────────────────────────┘
                │ 1:N
                ▼
┌──────────────────────────────────────────────────────────────────────┐
│                           preguntas                                  │
│  id · evaluacion_id (FK) · enunciado · tipo_pregunta (ENUM)         │
│  lenguaje · codigo_plantilla · solucion_esperada (output esperado)   │
│  casos_de_prueba (JSONB) · puntaje · orden                           │
└───────────────┬──────────────────────────────────────────────────────┘
                │ 1:N
                ▼
┌──────────────────────────────────────────────────────────────────────┐
│                           respuestas                                 │
│  id · user_id (FK) · pregunta_id (FK) · evaluacion_id (FK)          │
│  codigo_enviado · lenguaje · salida_obtenida · es_correcta           │
│  tiempo_ejecucion_ms · memoria_kb · intentos · estado (ENUM)        │
│  created_at                                                           │
└──────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                          habilidades                                 │
│  id · nombre (UNIQUE) · categoria · descripcion                      │
└──────────────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────────────┐
│                        ofertas_laborales                             │
│  id · empresa_user_id (FK → users) · titulo · descripcion           │
│  ubicacion · modalidad (ENUM) · salario_min · salario_max           │
│  score_minimo_requerido · estado (ENUM: ACTIVA, CERRADA, PAUSADA)    │
│  created_at · updated_at                                             │
└───────────────┬──────────────────────────────────────────────────────┘
                │ 1:N
                ▼
┌──────────────────────────────────────────────────────────────────────┐
│                          postulaciones                               │
│  id · user_id (FK) · oferta_laboral_id (FK)                         │
│  estado (ENUM: PENDIENTE, ACEPTADA, RECHAZADA)                       │
│  carta_presentacion · created_at · updated_at                        │
│  UNIQUE(user_id, oferta_laboral_id)                                  │
└──────────────────────────────────────────────────────────────────────┘

--- TABLAS DE JOIN (N:M) ---

user_habilidades:         user_id (FK) · habilidad_id (FK) [PK compuesta]
evaluacion_habilidades:   evaluacion_id (FK) · habilidad_id (FK) [PK compuesta]
oferta_habilidades:       oferta_laboral_id (FK) · habilidad_id (FK) [PK compuesta]

--- SEGURIDAD ---

roles:           id · nombre (ENUM: ROLE_USER, ROLE_EMPRESA, ROLE_ADMIN)
user_roles:      user_id (FK) · role_id (FK) [PK compuesta]
refresh_tokens:  id · token (UUID, UNIQUE) · user_id (FK, UNIQUE) · expires_at · revoked
```

### 4.2 Índices Recomendados

```sql
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_skill_match_score ON users(skill_match_score);
CREATE INDEX idx_users_tipo ON users(tipo);
CREATE INDEX idx_resultados_user_id ON resultados(user_id);
CREATE INDEX idx_resultados_evaluacion_id ON resultados(evaluacion_id);
CREATE INDEX idx_respuestas_user_evaluacion ON respuestas(user_id, evaluacion_id);
CREATE INDEX idx_ofertas_estado ON ofertas_laborales(estado);
CREATE INDEX idx_postulaciones_user_oferta ON postulaciones(user_id, oferta_laboral_id);
```

### 4.3 Entidades JPA — Anotaciones Clave

Cada entidad debe incluir:
- `@Entity`, `@Table(name = "...")` con nombre explícito en snake_case
- `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- `@Column(nullable = false/true, length = N, unique = true/false)` según corresponda
- `@CreationTimestamp`, `@UpdateTimestamp` para auditoría
- `@Enumerated(EnumType.STRING)` para todos los enums (no ordinal, nunca)
- Fetch type `LAZY` por defecto en todas las relaciones `@OneToMany`, `@ManyToMany`
- `@JsonIgnore` o uso de DTOs (preferir DTOs) para evitar ciclos de serialización

---

## 5. DEFINICIÓN COMPLETA DE APIs REST

### 5.1 Convenciones

- Base URL: `/api/v1/`
- Recursos en plural y kebab-case: `/ofertas-laborales`, `/evaluaciones`
- Autenticación: `Authorization: Bearer <access_token>` en header
- Content-Type: `application/json`
- Versionado en URL para compatibilidad futura

### 5.2 Tabla Completa de Endpoints

#### AUTH

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| POST | `/api/v1/auth/register` | Público | `RegisterRequest` | `AuthResponse` | 201 |
| POST | `/api/v1/auth/login` | Público | `LoginRequest` | `AuthResponse` | 200 |
| POST | `/api/v1/auth/refresh` | Público | `RefreshTokenRequest` | `AuthResponse` | 200 |
| POST | `/api/v1/auth/logout` | Autenticado | — | — | 204 |

#### USUARIOS (Estudiantes)

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| GET | `/api/v1/users/me` | Autenticado | — | `UserDetailResponse` | 200 |
| PUT | `/api/v1/users/me` | ROLE_USER | `UserUpdateRequest` | `UserDetailResponse` | 200 |
| GET | `/api/v1/users/{id}` | Autenticado | — | `UserResponse` | 200 |
| GET | `/api/v1/users` | ROLE_ADMIN | — | `Page<UserResponse>` | 200 |
| GET | `/api/v1/users/search` | ROLE_EMPRESA | `ScoreFilterRequest` (params) | `Page<UserResponse>` | 200 |

#### EMPRESAS

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| GET | `/api/v1/empresas/{id}` | Autenticado | — | `EmpresaResponse` | 200 |
| PUT | `/api/v1/empresas/me` | ROLE_EMPRESA | `EmpresaUpdateRequest` | `EmpresaResponse` | 200 |

> Nota: El registro de empresa se hace por `POST /auth/register` con tipo=EMPRESA. No existe endpoint `POST /empresas` separado.

#### EVALUACIONES

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| GET | `/api/v1/evaluaciones` | ROLE_USER | — | `Page<EvaluacionResponse>` | 200 |
| GET | `/api/v1/evaluaciones/{id}` | ROLE_USER | — | `EvaluacionDetailResponse` | 200 |
| POST | `/api/v1/evaluaciones` | ROLE_ADMIN | `EvaluacionCreateRequest` | `EvaluacionResponse` | 201 |
| PUT | `/api/v1/evaluaciones/{id}` | ROLE_ADMIN | `EvaluacionUpdateRequest` | `EvaluacionResponse` | 200 |
| DELETE | `/api/v1/evaluaciones/{id}` | ROLE_ADMIN | — | — | 204 |
| POST | `/api/v1/evaluaciones/{id}/iniciar` | ROLE_USER | — | `ResultadoResponse` | 201 |
| GET | `/api/v1/evaluaciones/{id}/preguntas` | ROLE_USER | — | `List<PreguntaResponse>` | 200 |

#### PREGUNTAS

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| POST | `/api/v1/evaluaciones/{id}/preguntas` | ROLE_ADMIN | `PreguntaCreateRequest` | `PreguntaResponse` | 201 |
| PUT | `/api/v1/preguntas/{id}` | ROLE_ADMIN | `PreguntaUpdateRequest` | `PreguntaResponse` | 200 |
| DELETE | `/api/v1/preguntas/{id}` | ROLE_ADMIN | — | — | 204 |

#### RESPUESTAS Y RESULTADOS

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| POST | `/api/v1/respuestas` | ROLE_USER | `RespuestaSubmitRequest` | `RespuestaResponse` | 201 |
| GET | `/api/v1/resultados` | ROLE_USER | — | `Page<ResultadoResponse>` | 200 |
| GET | `/api/v1/resultados/{id}` | ROLE_USER | — | `ResultadoResponse` | 200 |

#### HABILIDADES

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| GET | `/api/v1/habilidades` | Público | — | `List<HabilidadResponse>` | 200 |
| POST | `/api/v1/habilidades` | ROLE_ADMIN | `HabilidadCreateRequest` | `HabilidadResponse` | 201 |
| DELETE | `/api/v1/habilidades/{id}` | ROLE_ADMIN | — | — | 204 |

#### OFERTAS LABORALES

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| GET | `/api/v1/ofertas-laborales` | Público | — | `Page<OfertaLaboralResponse>` | 200 |
| GET | `/api/v1/ofertas-laborales/{id}` | Público | — | `OfertaLaboralDetailResponse` | 200 |
| POST | `/api/v1/ofertas-laborales` | ROLE_EMPRESA | `OfertaLaboralCreateRequest` | `OfertaLaboralResponse` | 201 |
| PUT | `/api/v1/ofertas-laborales/{id}` | ROLE_EMPRESA | `OfertaLaboralUpdateRequest` | `OfertaLaboralResponse` | 200 |
| DELETE | `/api/v1/ofertas-laborales/{id}` | ROLE_EMPRESA | — | — | 204 |

#### POSTULACIONES

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| POST | `/api/v1/postulaciones` | ROLE_USER | `PostulacionCreateRequest` | `PostulacionResponse` | 201 |
| GET | `/api/v1/postulaciones/mis-postulaciones` | ROLE_USER | — | `Page<PostulacionResponse>` | 200 |
| GET | `/api/v1/postulaciones/oferta/{id}` | ROLE_EMPRESA | — | `Page<PostulacionResponse>` | 200 |
| PATCH | `/api/v1/postulaciones/{id}/estado` | ROLE_EMPRESA | `PostulacionEstadoRequest` | `PostulacionResponse` | 200 |

#### GITHUB

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| POST | `/api/v1/github/connect` | ROLE_USER | `GithubConnectRequest` | `GithubProfileResponse` | 200 |
| GET | `/api/v1/github/profile` | ROLE_USER | — | `GithubProfileResponse` | 200 |

#### PAGOS (Stripe)

| Método | Endpoint | Acceso | Body | Response | Status |
|--------|----------|--------|------|----------|--------|
| POST | `/api/v1/payments/create-intent` | ROLE_EMPRESA | `PaymentIntentRequest` | `PaymentIntentResponse` | 201 |
| POST | `/api/v1/payments/webhook` | Público | Stripe payload | — | 200 |

### 5.3 Códigos de Estado HTTP

| Código | Uso |
|--------|-----|
| 200 OK | GET exitoso, PUT/PATCH exitoso |
| 201 Created | POST exitoso que crea un recurso |
| 204 No Content | DELETE exitoso, logout exitoso |
| 400 Bad Request | Validación fallida (@Valid), operación inválida |
| 401 Unauthorized | Sin token, token inválido o expirado |
| 403 Forbidden | Token válido pero sin permisos para el recurso |
| 404 Not Found | Recurso no existe |
| 409 Conflict | Email duplicado, RUC duplicado, postulación duplicada |
| 429 Too Many Requests | Rate limit excedido (Piston, GitHub) |
| 502 Bad Gateway | Error en servicio externo (Piston, Resend, GitHub) |
| 500 Internal Server Error | Error inesperado — siempre logueado |

---

## 6. ESTRUCTURA DE CARPETAS DEL PROYECTO

```
skillmatch-backend/
│
├── src/main/java/com/skillmatch/
│   ├── SkillmatchApplication.java
│   │
│   ├── config/
│   │   ├── SecurityConfig.java          ← Spring Security, rutas públicas/privadas
│   │   ├── AsyncConfig.java             ← @EnableAsync + ThreadPoolTaskExecutor
│   │   ├── SchedulingConfig.java        ← @EnableScheduling  [NUEVO - CRÍTICO]
│   │   ├── JwtConfig.java               ← Propiedades JWT desde env vars
│   │   ├── WebClientConfig.java         ← Beans WebClient para cada API externa
│   │   ├── CorsConfig.java              ← Orígenes permitidos para frontend
│   │   └── SwaggerConfig.java           ← springdoc-openapi, info del proyecto
│   │
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── UserController.java
│   │   ├── EmpresaController.java
│   │   ├── EvaluacionController.java
│   │   ├── PreguntaController.java
│   │   ├── RespuestaController.java
│   │   ├── ResultadoController.java
│   │   ├── HabilidadController.java
│   │   ├── OfertaLaboralController.java
│   │   ├── PostulacionController.java
│   │   ├── GithubController.java
│   │   └── PaymentController.java
│   │
│   ├── service/
│   │   ├── AuthService.java + AuthServiceImpl.java
│   │   ├── UserService.java + UserServiceImpl.java
│   │   ├── EmpresaService.java + EmpresaServiceImpl.java
│   │   ├── EvaluacionService.java + EvaluacionServiceImpl.java
│   │   ├── PreguntaService.java + PreguntaServiceImpl.java
│   │   ├── RespuestaService.java + RespuestaServiceImpl.java
│   │   ├── ResultadoService.java + ResultadoServiceImpl.java
│   │   ├── ScoreService.java + ScoreServiceImpl.java
│   │   ├── HabilidadService.java + HabilidadServiceImpl.java
│   │   ├── OfertaLaboralService.java + OfertaLaboralServiceImpl.java
│   │   ├── PostulacionService.java + PostulacionServiceImpl.java
│   │   ├── GithubService.java + GithubServiceImpl.java
│   │   ├── EmailService.java + EmailServiceImpl.java
│   │   ├── PistonExecutionService.java + PistonExecutionServiceImpl.java
│   │   ├── NotificationService.java + NotificationServiceImpl.java
│   │   ├── MatchingService.java + MatchingServiceImpl.java
│   │   └── StripeService.java + StripeServiceImpl.java
│   │
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── EvaluacionRepository.java
│   │   ├── PreguntaRepository.java
│   │   ├── RespuestaRepository.java
│   │   ├── ResultadoRepository.java
│   │   ├── HabilidadRepository.java
│   │   ├── OfertaLaboralRepository.java
│   │   ├── PostulacionRepository.java
│   │   ├── RoleRepository.java
│   │   └── RefreshTokenRepository.java
│   │
│   ├── model/
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── EmpresaPerfil.java       ← [NUEVO] perfil extendido para empresa
│   │   │   ├── Evaluacion.java
│   │   │   ├── Pregunta.java
│   │   │   ├── Respuesta.java
│   │   │   ├── Resultado.java
│   │   │   ├── Habilidad.java
│   │   │   ├── OfertaLaboral.java
│   │   │   ├── Postulacion.java
│   │   │   ├── Role.java
│   │   │   └── RefreshToken.java
│   │   └── enums/
│   │       ├── TipoUsuario.java         ← ESTUDIANTE, EMPRESA
│   │       ├── Dificultad.java          ← FACIL, MEDIO, DIFICIL
│   │       ├── EstadoEvaluacion.java    ← EN_PROGRESO, COMPLETADA, ABANDONADA
│   │       ├── EstadoPostulacion.java   ← PENDIENTE, ACEPTADA, RECHAZADA
│   │       ├── TipoPregunta.java        ← CODIGO, SQL, LOGICA
│   │       ├── Modalidad.java           ← REMOTO, PRESENCIAL, HIBRIDO  [NUEVO]
│   │       └── EstadoOferta.java        ← ACTIVA, CERRADA, PAUSADA     [NUEVO]
│   │
│   ├── dto/
│   │   ├── request/
│   │   │   ├── LoginRequest.java
│   │   │   ├── RegisterRequest.java
│   │   │   ├── RefreshTokenRequest.java
│   │   │   ├── UserUpdateRequest.java
│   │   │   ├── EmpresaUpdateRequest.java
│   │   │   ├── EvaluacionCreateRequest.java
│   │   │   ├── EvaluacionUpdateRequest.java
│   │   │   ├── PreguntaCreateRequest.java
│   │   │   ├── PreguntaUpdateRequest.java    ← [NUEVO]
│   │   │   ├── RespuestaSubmitRequest.java
│   │   │   ├── OfertaLaboralCreateRequest.java
│   │   │   ├── OfertaLaboralUpdateRequest.java
│   │   │   ├── PostulacionCreateRequest.java
│   │   │   ├── PostulacionEstadoRequest.java  ← [NUEVO]
│   │   │   ├── HabilidadCreateRequest.java
│   │   │   ├── GithubConnectRequest.java
│   │   │   ├── ScoreFilterRequest.java
│   │   │   └── PaymentIntentRequest.java
│   │   ├── response/
│   │   │   ├── AuthResponse.java
│   │   │   ├── UserResponse.java
│   │   │   ├── UserDetailResponse.java
│   │   │   ├── EmpresaResponse.java
│   │   │   ├── EvaluacionResponse.java
│   │   │   ├── EvaluacionDetailResponse.java
│   │   │   ├── PreguntaResponse.java
│   │   │   ├── RespuestaResponse.java
│   │   │   ├── ResultadoResponse.java
│   │   │   ├── ScoreResponse.java
│   │   │   ├── HabilidadResponse.java
│   │   │   ├── OfertaLaboralResponse.java
│   │   │   ├── OfertaLaboralDetailResponse.java
│   │   │   ├── PostulacionResponse.java
│   │   │   ├── GithubProfileResponse.java
│   │   │   ├── GithubRepoResponse.java
│   │   │   ├── NotificationResponse.java
│   │   │   ├── PaymentIntentResponse.java
│   │   │   ├── ErrorResponse.java
│   │   │   └── PaginatedResponse.java
│   │   └── mapper/
│   │       ├── UserMapper.java
│   │       ├── EmpresaMapper.java
│   │       ├── EvaluacionMapper.java
│   │       ├── PreguntaMapper.java
│   │       ├── RespuestaMapper.java
│   │       ├── ResultadoMapper.java
│   │       ├── HabilidadMapper.java
│   │       ├── OfertaLaboralMapper.java
│   │       └── PostulacionMapper.java
│   │
│   ├── security/
│   │   ├── JwtTokenProvider.java        ← Generar, firmar, validar JWT
│   │   ├── JwtAuthenticationFilter.java ← Extraer token del header por request
│   │   ├── JwtAuthenticationEntryPoint.java ← Responde 401 sin token
│   │   ├── CustomUserDetailsService.java    ← Carga User por email (ambos tipos)
│   │   └── CustomUserDetails.java           ← Adapta User a UserDetails
│   │
│   ├── event/
│   │   ├── EvaluacionEnviadaEvent.java
│   │   ├── EvaluacionCompletadaEvent.java
│   │   ├── ScoreCalculadoEvent.java
│   │   ├── MatchCandidatoEmpresaEvent.java
│   │   ├── UsuarioRegistradoEvent.java
│   │   ├── NotificacionEmailEvent.java
│   │   ├── EvaluacionEventListener.java
│   │   ├── EmailEventListener.java
│   │   └── NotificationEventListener.java
│   │
│   ├── exception/
│   │   ├── BusinessException.java              ← Abstracta, base de jerarquía
│   │   ├── ResourceNotFoundException.java      → 404
│   │   ├── DuplicateResourceException.java     → 409
│   │   ├── InvalidOperationException.java      → 400
│   │   ├── UnauthorizedException.java          → 401
│   │   ├── ForbiddenException.java             → 403
│   │   ├── BadRequestException.java            → 400
│   │   ├── ConflictException.java              → 409
│   │   ├── ValidationException.java            → 400
│   │   ├── ExternalServiceException.java       → 502
│   │   ├── PaymentProcessingException.java     → 402
│   │   ├── CodeExecutionException.java         → 502
│   │   ├── EmailSendingException.java          → 502
│   │   ├── TokenExpiredException.java          → 401
│   │   ├── InvalidTokenException.java          → 401
│   │   ├── RateLimitExceededException.java     → 429
│   │   ├── EvaluacionAlreadyStartedException.java → 400
│   │   └── GlobalExceptionHandler.java         ← @ControllerAdvice
│   │
│   ├── client/
│   │   ├── PistonClient.java            ← WebClient → Piston sandbox
│   │   ├── GithubClient.java            ← WebClient → GitHub API v3
│   │   └── ResendClient.java            ← WebClient → Resend email
│   │
│   ├── scheduler/
│   │   ├── GithubSyncScheduler.java     ← @Scheduled cada 24h  [NUEVO paquete]
│   │   └── MatchingScheduler.java       ← @Scheduled cada 1h   [NUEVO paquete]
│   │
│   ├── specification/
│   │   ├── UserSpecification.java
│   │   ├── OfertaLaboralSpecification.java
│   │   └── EvaluacionSpecification.java
│   │
│   └── util/
│       ├── ScoreCalculator.java
│       ├── PasswordValidator.java
│       ├── DateTimeUtil.java
│       └── Constants.java
│
├── src/test/java/com/skillmatch/
│   ├── unit/
│   │   ├── service/
│   │   │   ├── AuthServiceTest.java
│   │   │   ├── UserServiceTest.java
│   │   │   ├── EvaluacionServiceTest.java
│   │   │   ├── ScoreServiceTest.java
│   │   │   └── EmailServiceTest.java
│   │   └── security/
│   │       ├── JwtTokenProviderTest.java
│   │       └── CustomUserDetailsServiceTest.java
│   ├── integration/
│   │   ├── controller/
│   │   │   ├── AuthControllerTest.java
│   │   │   ├── UserControllerTest.java
│   │   │   ├── EvaluacionControllerTest.java
│   │   │   ├── EmpresaControllerTest.java
│   │   │   └── OfertaLaboralControllerTest.java
│   │   └── repository/
│   │       ├── UserRepositoryTest.java
│   │       ├── EvaluacionRepositoryTest.java
│   │       ├── EmpresaRepositoryTest.java  ← ahora busca en users por tipo
│   │       └── OfertaLaboralRepositoryTest.java
│   └── config/
│       └── TestContainersConfig.java
│
├── src/main/resources/
│   ├── application.properties           ← configuración base compartida (activa perfil)
│   ├── application-dev.properties       ← BD local, Piston local, logs DEBUG, DDL create-drop
│   ├── application-test.properties      ← TestContainers override, H2 no, DDL create-drop
│   ├── application-prod.properties      ← BD cloud, logs WARN, DDL validate, pool tuned
│   └── templates/email/
│       ├── welcome.html
│       ├── evaluacion-completada.html
│       ├── match-empresa.html
│       └── recuperacion-password.html
│
├── .github/workflows/
│   └── ci-cd.yml
│
├── docker-compose.yml           ← PostgreSQL + Piston + App
├── Dockerfile
├── pom.xml
├── postman_collection.json
├── README.md
├── .env                         ← variables locales reales (gitignored)
└── .env.example                 ← plantilla sin valores reales (committed)
```

---

## 7. ESTRATEGIA DE SEGURIDAD

### 7.1 Flujo de Autenticación Unificado

```
Registro:
  POST /auth/register
    Body: { email, password, nombre, apellido, tipo: "ESTUDIANTE"|"EMPRESA", ...datos extra }
    → Crea User con tipo
    → Si tipo=EMPRESA: crea EmpresaPerfil asociado
    → Asigna rol automático: ROLE_USER o ROLE_EMPRESA
    → Genera access token + refresh token
    → Publica UsuarioRegistradoEvent → email de bienvenida
    → Retorna AuthResponse (201)

Login:
  POST /auth/login
    Body: { email, password }
    → CustomUserDetailsService.loadUserByUsername(email) → busca en tabla users
    → BCryptPasswordEncoder.matches(rawPassword, hashedPassword)
    → Si válido: genera nuevo access token + refresh token (reemplaza el anterior)
    → Retorna AuthResponse (200)

Logout:
  POST /auth/logout [Authorization: Bearer token]
    → Extrae userId del token
    → RefreshTokenRepository.revokeByUserId(userId) → marca como revocado
    → Retorna 204

Refresh:
  POST /auth/refresh
    Body: { refreshToken: "uuid" }
    → RefreshTokenRepository.findByToken(uuid)
    → Verifica no revocado y no expirado
    → Genera nuevo access token
    → Retorna nuevo AuthResponse (200)
```

### 7.2 Filtro JWT por Request

```
JwtAuthenticationFilter extends OncePerRequestFilter:
  1. Extrae header: Authorization: Bearer <token>
  2. Si no existe: continúa sin autenticar (las rutas públicas pasan)
  3. Si existe: JwtTokenProvider.validateToken(token)
  4. Si válido: extrae userId, email, roles del token
  5. Crea UsernamePasswordAuthenticationToken con CustomUserDetails
  6. Setea en SecurityContextHolder
  7. Continúa la cadena de filtros
```

### 7.3 Claims del JWT

```json
{
  "sub": "123",
  "email": "usuario@ejemplo.com",
  "roles": ["ROLE_USER"],
  "iat": 1700000000,
  "exp": 1700086400
}
```

### 7.4 Control de Acceso por Endpoint

```java
// Ejemplo de aplicación de @PreAuthorize en controllers

// Solo la empresa dueña de la oferta puede ver sus postulaciones
@GetMapping("/postulaciones/oferta/{id}")
@PreAuthorize("hasRole('EMPRESA')")
public ResponseEntity<Page<PostulacionResponse>> getPostulacionesByOferta(
    @PathVariable Long id, 
    @AuthenticationPrincipal CustomUserDetails currentUser) {
    // El servicio verifica que la oferta pertenezca a currentUser.getId()
}

// Solo el propio usuario puede actualizar su perfil
@PutMapping("/users/me")
@PreAuthorize("hasRole('USER')")
public ResponseEntity<UserDetailResponse> updateProfile(...) { ... }

// Solo admin puede crear evaluaciones
@PostMapping("/evaluaciones")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<EvaluacionResponse> create(...) { ... }
```

### 7.5 Rutas Públicas (SecurityConfig)

```java
.requestMatchers(HttpMethod.POST, "/api/v1/auth/**").permitAll()
.requestMatchers(HttpMethod.GET, "/api/v1/habilidades").permitAll()
.requestMatchers(HttpMethod.GET, "/api/v1/ofertas-laborales").permitAll()
.requestMatchers(HttpMethod.GET, "/api/v1/ofertas-laborales/{id}").permitAll()
.requestMatchers("/api/v1/payments/webhook").permitAll()
.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
.anyRequest().authenticated()
```

### 7.6 Medidas Adicionales

| Vulnerabilidad | Mitigación |
|---|---|
| Inyección SQL | JPA/Hibernate con queries parametrizadas automáticas |
| XSS | DTOs nunca exponen HTML crudo; sanitización en frontend |
| CSRF | Deshabilitado (API stateless con JWT) |
| Passwords expuestos | Nunca en responses, BCrypt irreversible |
| Tokens sensibles | GitHub tokens y Stripe keys en variables de entorno |
| Ciclos de serialización JSON | Uso estricto de DTOs, nunca entidades directas |

---

## 8. EVENTOS Y ASINCRONÍA

### 8.1 Eventos del Sistema (6)

| Evento | Disparado por | Datos que Transporta |
|--------|--------------|----------------------|
| `UsuarioRegistradoEvent` | `AuthServiceImpl.register()` | userId, email, tipo |
| `EvaluacionEnviadaEvent` | `RespuestaServiceImpl.submit()` | respuestaId, preguntaId, código, lenguaje |
| `EvaluacionCompletadaEvent` | `PistonExecutionServiceImpl` (async) | respuestaId, esCorrecta, tiempoMs, memoriaKb |
| `ScoreCalculadoEvent` | `ScoreServiceImpl.recalcular()` | userId, nuevoScore, evaluacionId |
| `MatchCandidatoEmpresaEvent` | `MatchingScheduler.run()` | ofertaId, empresaId, candidatos |
| `NotificacionEmailEvent` | Varios servicios | destinatario, tipo, datos dinámicos |

### 8.2 Listeners y sus Acciones

```
EvaluacionEventListener (@EventListener, @Async):
  EvaluacionEnviadaEvent   → PistonExecutionService.ejecutarAsync(...)
  EvaluacionCompletadaEvent → ResultadoService.actualizarRespuesta(...)
                            → ScoreService.recalcular(userId)

EmailEventListener (@EventListener, @Async):
  UsuarioRegistradoEvent     → enviar welcome.html
  ScoreCalculadoEvent        → enviar evaluacion-completada.html
  MatchCandidatoEmpresaEvent → enviar match-empresa.html
  NotificacionEmailEvent     → enviar template genérico

NotificationEventListener (@EventListener):
  ScoreCalculadoEvent        → crear Notificacion interna en BD
  MatchCandidatoEmpresaEvent → crear Notificacion para empresa
```

### 8.3 ThreadPoolTaskExecutor (AsyncConfig)

```java
@Bean(name = "skillmatchExecutor")
public Executor skillmatchExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(5);
    executor.setMaxPoolSize(10);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("skillmatch-async-");
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
    executor.initialize();
    return executor;
}
```

### 8.4 Schedulers (SchedulingConfig con @EnableScheduling)

```java
// GithubSyncScheduler.java
@Scheduled(fixedDelay = 86400000) // cada 24 horas
public void syncAllGithubUsers() {
    List<User> users = userRepository.findUsersWithGithubToken();
    users.forEach(user -> githubService.syncAsync(user.getId()));
}

// MatchingScheduler.java
@Scheduled(fixedDelay = 3600000) // cada 1 hora
public void runMatching() {
    List<OfertaLaboral> activas = ofertaLaboralRepository.findByEstado(EstadoOferta.ACTIVA);
    activas.forEach(oferta -> matchingService.calcularMatchAsync(oferta.getId()));
}
```

---

## 9. MANEJO DE ERRORES Y ESTÁNDARES DE RESPUESTA

### 9.1 ErrorResponse Estándar

```java
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    // Para errores de validación:
    private Map<String, String> validationErrors; // campo → mensaje
}
```

### 9.2 GlobalExceptionHandler — Cobertura Completa

```java
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 1. Jerarquía propia (todos los hijos de BusinessException)
    @ExceptionHandler(ResourceNotFoundException.class)       // → 404
    @ExceptionHandler(DuplicateResourceException.class)      // → 409
    @ExceptionHandler(InvalidOperationException.class)       // → 400
    @ExceptionHandler(UnauthorizedException.class)           // → 401
    @ExceptionHandler(ForbiddenException.class)              // → 403
    @ExceptionHandler(ConflictException.class)               // → 409
    @ExceptionHandler(ValidationException.class)             // → 400
    @ExceptionHandler(ExternalServiceException.class)        // → 502
    @ExceptionHandler(PaymentProcessingException.class)      // → 402
    @ExceptionHandler(CodeExecutionException.class)          // → 502
    @ExceptionHandler(TokenExpiredException.class)           // → 401
    @ExceptionHandler(RateLimitExceededException.class)      // → 429
    @ExceptionHandler(EvaluacionAlreadyStartedException.class) // → 400

    // 2. Spring/Java estándar
    @Override
    protected handleMethodArgumentNotValid(...)    // Bean Validation → 400
    @ExceptionHandler(HttpMessageNotReadableException.class) // JSON malformado → 400
    @ExceptionHandler(AccessDeniedException.class)           // Spring Security → 403
    @ExceptionHandler(AuthenticationException.class)         // Spring Security → 401
    
    // 3. Fallback
    @ExceptionHandler(Exception.class)                       // Cualquier otro → 500
    // Loguea el stack trace completo con log.error(...)
}
```

### 9.3 Ejemplo de Respuesta de Error

```json
// 409 - Email duplicado
{
  "timestamp": "2026-05-23T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Ya existe un usuario registrado con el email: juan@example.com",
  "path": "/api/v1/auth/register"
}

// 400 - Validación fallida
{
  "timestamp": "2026-05-23T10:31:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Errores de validación en los campos",
  "path": "/api/v1/auth/register",
  "validationErrors": {
    "email": "debe ser un email válido",
    "password": "debe tener mínimo 8 caracteres, 1 mayúscula y 1 número"
  }
}
```

---

## 10. FLUJOS DEL SISTEMA PASO A PASO

### Flujo 1: Registro Unificado (Estudiante o Empresa)

```
1. Cliente → POST /api/v1/auth/register { email, password, nombre, tipo, ...extras }
2. AuthController → @Valid valida campos → AuthService.register(request)
3. AuthService:
   a. userRepository.existsByEmail(email) → si existe: DuplicateResourceException (409)
   b. passwordEncoder.encode(password)
   c. Crea User con tipo asignado
   d. Si tipo=EMPRESA: crea EmpresaPerfil y asocia
   e. Asigna rol automático según tipo
   f. userRepository.save(user)
   g. jwtTokenProvider.generateAccessToken(user)
   h. refreshTokenRepository.save(new RefreshToken(...))
   i. eventPublisher.publishEvent(new UsuarioRegistradoEvent(user))
   j. return AuthResponse { accessToken, refreshToken, userId, email, roles }
4. AuthController → ResponseEntity.status(201).body(authResponse)
5. [Async] EmailEventListener recibe UsuarioRegistradoEvent → envía welcome.html
```

### Flujo 2: Resolución de Prueba Técnica

```
1. GET /api/v1/evaluaciones/{id}/preguntas → Estudiante ve las preguntas
2. POST /api/v1/evaluaciones/{id}/iniciar
   → EvaluacionService.iniciar(evaluacionId, userId)
   → Verifica evaluación existe y está activa
   → Verifica resultado previo (sin uno en progreso)
   → Crea Resultado { estado: EN_PROGRESO, fechaInicio: now() }
   → Retorna ResultadoResponse (201)

3. POST /api/v1/respuestas { preguntaId, evaluacionId, codigo, lenguaje }
   → RespuestaService.submit(request, userId)
   → Valida que Resultado esté EN_PROGRESO
   → Valida que pregunta pertenezca a la evaluación
   → Guarda Respuesta { estado: PENDIENTE }
   → eventPublisher.publishEvent(new EvaluacionEnviadaEvent(...))
   → Retorna RespuestaResponse { id, estado: PENDIENTE } (201)

4. [Async] EvaluacionEventListener recibe EvaluacionEnviadaEvent:
   → PistonExecutionService.ejecutar(codigo, lenguaje, inputDePregunta)
   → WebClient POST a Piston API
   → Piston ejecuta en sandbox aislado (namespace + cgroup)
   → Retorna { stdout, stderr, exitCode, tiempoMs, memoriaKb }

5. PistonExecutionService compara stdout.trim() con pregunta.solucionEsperada:
   → Actualiza Respuesta { esCorrecta, salidaObtenida, tiempoMs, memoriaKb }
   → eventPublisher.publishEvent(new EvaluacionCompletadaEvent(...))

6. [Async] EvaluacionEventListener recibe EvaluacionCompletadaEvent:
   → ResultadoService.verificarCompletitud(evaluacionId, userId)
   → Si todas las preguntas respondidas: ScoreService.calcular(resultadoId)

7. ScoreService.calcular():
   → puntajeBase = suma(puntos de preguntas correctas)
   → bonusVelocidad = +10% si tiempo < 50% del límite, +5% si < 75%
   → penalizacion = -5% por cada intento extra
   → multiplicador = 1.0 / 1.5 / 2.0 según dificultad
   → puntajeFinal = (base + bonus - penalización) × multiplicador
   → Actualiza Resultado { puntajeObtenido, porcentaje, estado: COMPLETADA }
   → Recalcula User.skillMatchScore = 70% evalScore + 30% githubScore
   → eventPublisher.publishEvent(new ScoreCalculadoEvent(...))

8. [Async] EmailEventListener → envía evaluacion-completada.html al estudiante
```

### Flujo 3: Conexión GitHub

```
1. POST /api/v1/github/connect { githubToken }
   → GithubService.connect(userId, token)
   → WebClient GET api.github.com/user → valida token
   → Almacena githubUsername y githubToken (cifrado) en User
   → Llama a GithubService.calcularScore(userId)
   → githubScore = repos*5 + stars*2 + forks*1 + recentRepos*10 + lenguajesMatch*15
   → Actualiza User.githubScore
   → Recalcula User.skillMatchScore
   → Retorna GithubProfileResponse (200)
```

### Flujo 4: Matching y Notificación a Empresa

```
1. [Scheduler] MatchingScheduler.runMatching() cada 1 hora
2. OfertaLaboralRepository.findByEstado(ACTIVA) → lista de ofertas
3. Por cada oferta:
   a. UserRepository.findBySkillMatchScoreGreaterThanEqual(oferta.scoreMinimo)
   b. Filtra usuarios con ≥50% habilidades requeridas
   c. Calcula matchScore (40% habilidades + 30% skillScore + 20% evalRecientes + 10% github)
   d. Filtra candidatos con matchScore ≥ 70%
   e. Si hay candidatos: eventPublisher.publishEvent(MatchCandidatoEmpresaEvent(...))
4. [Async] EmailEventListener → envía match-empresa.html con top 5 candidatos
```

### Flujo 5: Postulación a Oferta

```
1. POST /api/v1/postulaciones { ofertaLaboralId, cartaPresentacion }
   → PostulacionService.postular(request, userId)
   → Verifica oferta existe y está ACTIVA
   → Verifica no hay postulación previa (UNIQUE constraint) → 409 si existe
   → Verifica user.skillMatchScore >= oferta.scoreMinimo → 400 si no cumple
   → Crea Postulacion { estado: PENDIENTE }
   → Notifica a empresa (NotificacionEmailEvent)
   → Retorna PostulacionResponse (201)

2. PATCH /api/v1/postulaciones/{id}/estado { estado: "ACEPTADA"|"RECHAZADA" }
   → PostulacionService.actualizarEstado(id, estado, empresaUserId)
   → Verifica que oferta.empresaUserId == empresaUserId (solo la empresa dueña)
   → Actualiza estado y updatedAt
   → Notifica al estudiante del cambio
   → Retorna PostulacionResponse (200)
```

---

## 11. PLAN DE TESTING COMPLETO

### 11.1 Tests de Repositorio (@DataJpaTest + TestContainers)

| Test | Repositorio | Qué Valida |
|------|-------------|-----------|
| shouldSaveUserWhenValid | UserRepository | Persistencia básica |
| shouldFindByEmailWhenExists | UserRepository | Búsqueda por email |
| shouldReturnEmptyWhenEmailNotExists | UserRepository | Email inexistente retorna Optional vacío |
| shouldFindBySkillMatchScoreGreaterThan | UserRepository | Filtro de score mínimo |
| shouldFindByTipoWhenEmpresa | UserRepository | Filtro por tipo de usuario |
| shouldFindActiveEvaluacionesWhenActiva | EvaluacionRepository | Solo evaluaciones activas |
| shouldFindByHabilidadIdWhenExists | EvaluacionRepository | Filtro por habilidad |
| shouldFindActiveByEmpresaUserIdWhenExists | OfertaLaboralRepository | Ofertas de empresa |
| shouldPreventDuplicatePostulacion | PostulacionRepository | UNIQUE constraint validado |

### 11.2 Tests de Servicio (Mockito)

| Test | Servicio | Qué Valida |
|------|---------|-----------|
| shouldRegisterUserWhenValidRequest | AuthService | Flujo de registro exitoso |
| shouldThrowDuplicateWhenEmailExists | AuthService | Email duplicado → DuplicateResourceException |
| shouldLoginWhenValidCredentials | AuthService | Login exitoso, retorna tokens |
| shouldThrowUnauthorizedWhenBadPassword | AuthService | Password incorrecto → UnauthorizedException |
| shouldRefreshTokenWhenValid | AuthService | Refresh exitoso |
| shouldThrowWhenRefreshTokenRevoked | AuthService | Token revocado → InvalidTokenException |
| shouldStartEvaluacionWhenNotStarted | EvaluacionService | Crear Resultado EN_PROGRESO |
| shouldThrowWhenEvaluacionAlreadyStarted | EvaluacionService | Segunda vez → EvaluacionAlreadyStartedException |
| shouldCalculateScoreWithTimeBonus | ScoreService | Bonus velocidad aplicado correctamente |
| shouldCalculateScoreWithDifficultyMultiplier | ScoreService | Multiplicador DIFICIL × 2.0 |
| shouldUpdateSkillMatchScoreAfterEval | ScoreService | 70/30 ponderación correcta |
| shouldSendEmailAsyncWhenEventPublished | EmailService | Email enviado de forma asíncrona |
| shouldPreventDuplicatePostulacion | PostulacionService | Postulación duplicada → ConflictException |
| shouldThrowWhenScoreBelowMinimum | PostulacionService | Score insuficiente → InvalidOperationException |

### 11.3 Tests de Controlador (@WebMvcTest)

| Test | Controller | Qué Valida |
|------|-----------|-----------|
| shouldReturn201WhenRegister | AuthController | Registro retorna 201 |
| shouldReturn400WhenInvalidEmail | AuthController | Email inválido retorna 400 |
| shouldReturn401WhenBadCredentials | AuthController | Login fallido retorna 401 |
| shouldReturn204WhenLogout | AuthController | Logout retorna 204 |
| shouldReturn200WhenGetProfile | UserController | Perfil propio retorna 200 |
| shouldReturn403WhenNoToken | UserController | Sin token retorna 401 |
| shouldReturn201WhenCreateEvaluacion | EvaluacionController | Admin crea evaluación → 201 |
| shouldReturn403WhenUserCreatesEvaluacion | EvaluacionController | ROLE_USER no puede crear → 403 |
| shouldReturn201WhenPostular | PostulacionController | Postulación exitosa → 201 |
| shouldReturn409WhenAlreadyPostulated | PostulacionController | Duplicado → 409 |

### 11.4 TestContainers (TestContainersConfig.java)

```java
@TestConfiguration
public class TestContainersConfig {
    @Bean
    @ServiceConnection
    public PostgreSQLContainer<?> postgreSQLContainer() {
        return new PostgreSQLContainer<>("postgres:15-alpine")
            .withReuse(true); // reutiliza contenedor entre tests
    }
}
```

---

## 12. TECNOLOGÍAS EXTERNAS — INTEGRACIÓN

### 12.1 Piston (Sandbox de Código)

```
Resolución de la observación del profesor:
"¿Tienen alguna API mapeada para realizar esto?"
→ Piston es la solución adoptada. Es open-source, gratuito y self-hosted.
  Se levanta en Docker Compose junto con la app (puerto 2000).
  No tiene límite de requests al ser auto-gestionado.
  Soporta Python, Java, JavaScript, C++ y SQL (SQLite).

Flujo de llamada:
  POST http://localhost:2000/api/v2/execute
  Body: { language, version, files: [{ name, content }], stdin, run_timeout }
  Response: { run: { stdout, stderr, code, time, memory } }
```

### 12.2 GitHub API v3

```
Uso: Enriquecer perfil técnico del estudiante con datos objetivos.
Auth: Personal Access Token del usuario (almacenado en User.githubToken).
Endpoints usados:
  GET /user                     → perfil básico
  GET /user/repos?per_page=100  → lista de repositorios
  GET /repos/{owner}/{repo}/languages → lenguajes por repo
Actualización: Job @Scheduled cada 24h para todos los usuarios conectados.
```

### 12.3 Resend (Email)

```
SDK Java: implementation("com.resend:resend-java:3.x.x")
Templates: Thymeleaf HTML en src/main/resources/templates/email/
Emails enviados:
  - Registro exitoso (welcome.html)
  - Evaluación completada (evaluacion-completada.html)
  - Match candidato-empresa (match-empresa.html)
  - Confirmación de pago (payment-confirm.html)
Todos los envíos son @Async para no bloquear el hilo principal.
```

### 12.4 Stripe (Pagos)

```
Modo test exclusivamente. Tarjeta de prueba: 4242 4242 4242 4242.
Flujo backend:
  1. POST /payments/create-intent → StripeService crea PaymentIntent
  2. Retorna clientSecret al frontend
  3. Frontend confirma con Stripe.js (no parte de este entregable)
  4. Stripe llama al webhook POST /payments/webhook
  5. Backend verifica firma con STRIPE_WEBHOOK_SECRET
  6. Actualiza EmpresaPerfil.suscripcion = PRO
```

---

## 13. CONFIGURACIÓN DE LA APLICACIÓN

### 13.1 Archivo `.env.example` (raíz del proyecto — committed)

Plantilla sin valores reales. Renombrar a `.env` y completar con credenciales locales.
El `.env` real debe estar en `.gitignore` para evitar exponer secretos.

```dotenv
# =============================================================
# SKILLMATCH PLATFORM — Variables de Entorno
# Copia este archivo a .env y completa con tus valores reales.
# NUNCA commitear el .env con valores reales.
# =============================================================

# -------------------------------------------------------------
# PERFIL ACTIVO DE SPRING
# Valores posibles: dev | test | prod
# -------------------------------------------------------------
SPRING_PROFILES_ACTIVE=dev

# -------------------------------------------------------------
# BASE DE DATOS
# -------------------------------------------------------------
DB_URL=jdbc:postgresql://localhost:5432/skillmatch
DB_USERNAME=postgres
DB_PASSWORD=CHANGE_ME

# Pool de conexiones (HikariCP)
DB_POOL_MIN_IDLE=2
DB_POOL_MAX_SIZE=10
DB_POOL_TIMEOUT_MS=30000

# -------------------------------------------------------------
# JWT
# Usar mínimo 256 bits (32 chars). Generar con:
#   openssl rand -base64 32
# -------------------------------------------------------------
JWT_SECRET=CHANGE_ME_use_at_least_32_random_chars_here
JWT_EXPIRATION_MS=86400000
JWT_REFRESH_EXPIRATION_MS=604800000

# -------------------------------------------------------------
# RESEND (Email Transaccional)
# Obtener en: https://resend.com/api-keys
# -------------------------------------------------------------
RESEND_API_KEY=re_CHANGE_ME
RESEND_FROM_EMAIL=noreply@skillmatch.com
RESEND_FROM_NAME=SkillMatch Platform

# -------------------------------------------------------------
# STRIPE (Pagos — solo modo test)
# Tarjeta de prueba: 4242 4242 4242 4242
# Obtener en: https://dashboard.stripe.com/test/apikeys
# -------------------------------------------------------------
STRIPE_SECRET_KEY=sk_test_CHANGE_ME
STRIPE_WEBHOOK_SECRET=whsec_CHANGE_ME
STRIPE_PRICE_ID_PRO=price_CHANGE_ME

# -------------------------------------------------------------
# GITHUB API
# Obtener en: https://github.com/settings/developers
# -------------------------------------------------------------
GITHUB_CLIENT_ID=CHANGE_ME
GITHUB_CLIENT_SECRET=CHANGE_ME
GITHUB_API_BASE_URL=https://api.github.com

# -------------------------------------------------------------
# PISTON (Sandbox de Ejecución de Código)
# Self-hosted vía Docker Compose (puerto 2000 por defecto)
# -------------------------------------------------------------
PISTON_API_URL=http://localhost:2000/api/v2
PISTON_RUN_TIMEOUT_MS=10000
PISTON_MEMORY_LIMIT_MB=128

# -------------------------------------------------------------
# APLICACIÓN
# -------------------------------------------------------------
APP_NAME=SkillMatch Platform
APP_FRONTEND_URL=http://localhost:5173
APP_PORT=8080

# -------------------------------------------------------------
# ASYNC / THREAD POOL
# -------------------------------------------------------------
ASYNC_CORE_POOL_SIZE=5
ASYNC_MAX_POOL_SIZE=10
ASYNC_QUEUE_CAPACITY=100

# -------------------------------------------------------------
# LOGGING (override por perfil en application-{perfil}.properties)
# -------------------------------------------------------------
LOG_LEVEL_APP=DEBUG
LOG_LEVEL_SECURITY=INFO
LOG_LEVEL_SQL=DEBUG
```

---

### 13.2 `application.properties` (base — siempre cargado)

Contiene únicamente la activación del perfil y propiedades invariantes entre entornos.
Todas las propiedades sensibles o que cambian por entorno se definen en el perfil correspondiente.

```properties
# =============================================================
# application.properties — Configuración base de SkillMatch
# =============================================================

# Perfil activo — se sobreescribe con variable de entorno o argumento JVM
spring.profiles.active=${SPRING_PROFILES_ACTIVE:dev}

# Nombre de la aplicación
spring.application.name=${APP_NAME:SkillMatch Platform}

# Puerto del servidor
server.port=${APP_PORT:8080}

# Encoding
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.enabled=true
server.servlet.encoding.force=true

# Serialización JSON
spring.jackson.serialization.write-dates-as-timestamps=false
spring.jackson.time-zone=America/Lima
spring.jackson.default-property-inclusion=non_null

# Contexto base de la API (sin barra final)
server.servlet.context-path=/

# Springdoc OpenAPI — Swagger UI
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operations-sorter=alpha
springdoc.swagger-ui.tags-sorter=alpha
springdoc.swagger-ui.try-it-out-enabled=true
springdoc.show-actuator=false

# Actuator — solo health expuesto por defecto
management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=when-authorized

# Propiedades custom de la app
app.name=${APP_NAME:SkillMatch Platform}
app.frontend-url=${APP_FRONTEND_URL:http://localhost:5173}

# JWT
app.jwt.secret=${JWT_SECRET}
app.jwt.expiration-ms=${JWT_EXPIRATION_MS:86400000}
app.jwt.refresh-expiration-ms=${JWT_REFRESH_EXPIRATION_MS:604800000}

# Resend Email
app.resend.api-key=${RESEND_API_KEY}
app.resend.from-email=${RESEND_FROM_EMAIL:noreply@skillmatch.com}
app.resend.from-name=${RESEND_FROM_NAME:SkillMatch Platform}

# Stripe
app.stripe.secret-key=${STRIPE_SECRET_KEY}
app.stripe.webhook-secret=${STRIPE_WEBHOOK_SECRET}
app.stripe.price-id-pro=${STRIPE_PRICE_ID_PRO:}

# GitHub
app.github.client-id=${GITHUB_CLIENT_ID}
app.github.client-secret=${GITHUB_CLIENT_SECRET}
app.github.api-base-url=${GITHUB_API_BASE_URL:https://api.github.com}

# Piston
app.piston.api-url=${PISTON_API_URL:http://localhost:2000/api/v2}
app.piston.run-timeout-ms=${PISTON_RUN_TIMEOUT_MS:10000}
app.piston.memory-limit-mb=${PISTON_MEMORY_LIMIT_MB:128}

# Async Thread Pool
app.async.core-pool-size=${ASYNC_CORE_POOL_SIZE:5}
app.async.max-pool-size=${ASYNC_MAX_POOL_SIZE:10}
app.async.queue-capacity=${ASYNC_QUEUE_CAPACITY:100}
```

---

### 13.3 `application-dev.properties` (perfil de desarrollo local)

```properties
# =============================================================
# application-dev.properties — Perfil: DEV
# Base de datos local, logs verbosos, DDL automático.
# =============================================================

# --- Base de Datos (PostgreSQL local) ---
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/skillmatch}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
spring.datasource.driver-class-name=org.postgresql.Driver

# HikariCP
spring.datasource.hikari.minimum-idle=${DB_POOL_MIN_IDLE:2}
spring.datasource.hikari.maximum-pool-size=${DB_POOL_MAX_SIZE:10}
spring.datasource.hikari.connection-timeout=${DB_POOL_TIMEOUT_MS:30000}
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
spring.datasource.hikari.pool-name=SkillMatchHikariCP-Dev

# --- JPA / Hibernate ---
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
spring.jpa.open-in-view=false

# --- Logging ---
logging.level.root=INFO
logging.level.com.skillmatch=${LOG_LEVEL_APP:DEBUG}
logging.level.org.springframework.security=${LOG_LEVEL_SECURITY:DEBUG}
logging.level.org.hibernate.SQL=${LOG_LEVEL_SQL:DEBUG}
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n

# --- Email (dev: no enviar emails reales, loguear en consola) ---
# Comentar la siguiente línea para habilitar envíos reales en dev
app.email.dev-mode=true

# --- Stripe (modo test forzado en dev) ---
app.stripe.test-mode=true

# --- Piston (local vía Docker Compose) ---
app.piston.api-url=${PISTON_API_URL:http://localhost:2000/api/v2}

# --- CORS (permite frontend de Vite en dev) ---
app.cors.allowed-origins=${APP_FRONTEND_URL:http://localhost:5173},http://localhost:3000
app.cors.allowed-methods=GET,POST,PUT,PATCH,DELETE,OPTIONS
app.cors.allowed-headers=*
app.cors.allow-credentials=true
app.cors.max-age=3600
```

---

### 13.4 `application-test.properties` (perfil de tests de integración)

```properties
# =============================================================
# application-test.properties — Perfil: TEST
# Usado por @SpringBootTest + TestContainers.
# La URL real de BD es inyectada por @ServiceConnection de TC.
# =============================================================

# --- Base de Datos (TestContainers sobreescribe la URL) ---
# spring.datasource.url es gestionada automáticamente por @ServiceConnection
spring.datasource.username=test
spring.datasource.password=test
spring.datasource.driver-class-name=org.postgresql.Driver

# HikariCP — pool mínimo para tests
spring.datasource.hikari.minimum-idle=1
spring.datasource.hikari.maximum-pool-size=5
spring.datasource.hikari.pool-name=SkillMatchHikariCP-Test

# --- JPA / Hibernate ---
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
spring.jpa.open-in-view=false

# --- Logging (silenciar ruido en tests) ---
logging.level.root=WARN
logging.level.com.skillmatch=INFO
logging.level.org.springframework.security=WARN
logging.level.org.hibernate.SQL=WARN
logging.level.org.testcontainers=INFO

# --- JWT (secreto fijo y corto para tests) ---
app.jwt.secret=test-secret-key-for-junit-tests-only-32ch
app.jwt.expiration-ms=3600000
app.jwt.refresh-expiration-ms=7200000

# --- Email (deshabilitado en tests) ---
app.email.dev-mode=true

# --- Stripe (mock en tests) ---
app.stripe.test-mode=true
app.stripe.secret-key=sk_test_dummy_for_tests

# --- Piston (mock vía WireMock en tests de integración) ---
app.piston.api-url=http://localhost:9090/piston

# --- GitHub (mock vía WireMock) ---
app.github.api-base-url=http://localhost:9090/github

# --- CORS (permisivo en tests) ---
app.cors.allowed-origins=*
app.cors.allowed-methods=GET,POST,PUT,PATCH,DELETE,OPTIONS
app.cors.allowed-headers=*
app.cors.allow-credentials=false
```

---

### 13.5 `application-prod.properties` (perfil de producción — Railway / Render)

```properties
# =============================================================
# application-prod.properties — Perfil: PROD
# Todos los valores sensibles provienen de variables de entorno.
# DDL: validate (nunca modify schema en producción automáticamente).
# =============================================================

# --- Base de Datos (PostgreSQL cloud) ---
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

# HikariCP — tuneado para producción
spring.datasource.hikari.minimum-idle=${DB_POOL_MIN_IDLE:5}
spring.datasource.hikari.maximum-pool-size=${DB_POOL_MAX_SIZE:20}
spring.datasource.hikari.connection-timeout=${DB_POOL_TIMEOUT_MS:30000}
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
spring.datasource.hikari.connection-test-query=SELECT 1
spring.datasource.hikari.pool-name=SkillMatchHikariCP-Prod

# --- JPA / Hibernate ---
# CRÍTICO: 'validate' verifica esquema sin modificarlo.
# Usar Flyway/Liquibase para migraciones en producción.
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.jdbc.time_zone=UTC
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.jdbc.batch_size=20
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true

# --- Logging ---
logging.level.root=WARN
logging.level.com.skillmatch=${LOG_LEVEL_APP:WARN}
logging.level.org.springframework.security=${LOG_LEVEL_SECURITY:WARN}
logging.level.org.hibernate.SQL=WARN
# Formato JSON para integración con plataformas de observabilidad (Railway logs)
logging.pattern.console=%d{yyyy-MM-dd'T'HH:mm:ss.SSSZ} %-5level [%thread] %logger{36} - %msg%n

# --- Servidor ---
server.compression.enabled=true
server.compression.mime-types=application/json,application/xml,text/html,text/plain
server.compression.min-response-size=1024
server.error.include-stacktrace=never
server.error.include-message=never

# --- Seguridad adicional en prod ---
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.http-only=true

# --- CORS (solo frontend de producción) ---
app.cors.allowed-origins=${APP_FRONTEND_URL}
app.cors.allowed-methods=GET,POST,PUT,PATCH,DELETE,OPTIONS
app.cors.allowed-headers=Authorization,Content-Type,X-Requested-With
app.cors.allow-credentials=true
app.cors.max-age=86400

# --- Actuator (restringido en prod) ---
management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=never
```

---

## 14. DOCKER COMPOSE (DESARROLLO LOCAL)

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: skillmatch
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: secretpassword
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  piston:
    image: ghcr.io/engineer-man/piston
    ports:
      - "2000:2000"
    privileged: true  # necesario para namespaces de Linux

  app:
    build: .
    ports:
      - "8080:8080"
    env_file: .env
    depends_on:
      - postgres
      - piston

volumes:
  postgres_data:
```

---

## 15. ELEMENTOS BONUS Y SU ALINEACIÓN CON RÚBRICA

| Bonus | Implementación | Puntos Esperados |
|-------|---------------|-----------------|
| Swagger/OpenAPI | springdoc-openapi 2.x, /swagger-ui.html | +1 |
| Logging estructurado | SLF4J + Logback, perfiles dev/test/prod | +0.5 |
| Paginación | `Pageable` en todos los GET de listados, `PaginatedResponse<T>` | +1 |
| Filtros avanzados | `JpaSpecificationExecutor`, `UserSpecification`, `OfertaLaboralSpecification` | +0.5 |
| Docker Compose | Levanta todo el stack con `docker-compose up` | +1 |
| CI/CD | GitHub Actions: test → build → deploy en push a main | +1 |
| Cobertura >80% | JaCoCo plugin en pom.xml, verificación en CI | +1 |
| Integración externa real | Piston (código) + GitHub API + Resend (email) + Stripe | +1.5 |

---

## 16. CRONOGRAMA DE IMPLEMENTACIÓN CORREGIDO

| Semana | Fase | Entregables | Criterios de Rúbrica Cubiertos |
|--------|------|-------------|-------------------------------|
| 5 | Fundamentos | pom.xml, 11 entidades JPA con campos corregidos, 18 excepciones, GlobalExceptionHandler, enums, configs base | Entidades (3) · Excepciones (2) |
| 6 | Seguridad | JWT completo, AuthController (con logout), CustomUserDetailsService unificado, roles, BCrypt, CORS | Seguridad (4) |
| 7 | DTOs, Services, Repos | 38 DTOs + 2 nuevos, 9 mappers, 17 servicios, 10 repos con queries derivadas, tests unitarios | DTOs (2) · Arquitectura (2) · Testing repos/servicios (2) |
| 8 | APIs Externas y Eventos | PistonClient, GithubClient, ResendClient, StripeService, 6 eventos + 3 listeners, SchedulingConfig | Eventos/Asincronía (2) |
| 9 | Controllers + Integration Tests | 12 controllers con endpoints corregidos, @WebMvcTest (5), TestContainers, JaCoCo >80% | API REST (2) · Testing controllers (2) |
| 10 | Deploy y Documentación | README.md (1000-2000 palabras), Postman Collection, Docker Compose, CI/CD, deploy Railway/Render | Deployment (2) · GitHub/Docs (1) · Bonus (7) |

---

## 17. PUNTUACIÓN ESPERADA

| Criterio | Máx | Estrategia | Confianza |
|----------|-----|-----------|-----------|
| Entidades y Modelo de Datos | 3 | 11 entidades, campos de score explícitos, índices, constraints, enums STRING | Alta |
| DTOs y Mapeo | 2 | 40 DTOs, MapStruct, sin fugas, validaciones Bean Validation | Alta |
| Arquitectura y Patrones | 2 | Capas limpias, SRP, DI constructor, interfaces, paquetes lógicos | Alta |
| Testing | 4 | Repos + servicios + controllers + TestContainers, BDD naming, JaCoCo | Alta |
| Manejo de Excepciones | 2 | 17 excepciones, jerarquía, GlobalExceptionHandler completo, ErrorResponse | Alta |
| Seguridad y Autenticación | 4 | JWT dual, BCrypt, logout, refresh, @PreAuthorize, CustomUserDetailsService unificado | Alta |
| API REST y Controllers | 2 | Endpoints completos (con PATCH estado, DELETE, logout), status codes, @Valid | Alta |
| Eventos y Asincronía | 2 | 6 eventos, @Async, ThreadPool, @Scheduled con @EnableScheduling explícito | Alta |
| Deployment | 2 | Railway/Render + PostgreSQL cloud, URL pública funcional | Media-Alta |
| GitHub y Documentación | 1 | README 1000-2000 palabras, GitFlow, Postman Collection | Alta |
| **BONUS** | **+7** | Swagger, logging, paginación, filtros, Docker, CI/CD, cobertura >80% | Media-Alta |
| **TOTAL** | **29/20** | **Nota: 20/20 (máximo)** | |

---

*Arquitectura generada para SkillMatch Platform — CS 2031 DBP 2026-1*
*Versión: 3.0 — application.yml → application.properties, .env.example completo*
*Fecha: Mayo 2026*
