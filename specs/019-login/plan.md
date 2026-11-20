# Implementation Plan: CU-09 — Iniciar sesión

**Branch**: `feature/CU-09-login` | **Date**: 2026-11-20 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/019-login/spec.md`

## Summary

Implementar CU-09 (Iniciar sesión) como una rebanada delgada de punta a punta:
migración de la tabla `user_accounts` + changeset de datos iniciales del Administrador,
comando `IniciarSesionHandler` con lógica de bloqueo (5 intentos / 15 minutos),
controlador `POST /api/public/auth/login` que devuelve un JWT,
y la feature `auth` del frontend con formulario, hook de mutación y contexto de sesión.
Reutiliza `JwtProvider`, `JwtRequestFilter`, `WebSecurityConfig`, `SessionContextHolder`
y `AuthenticatedUser`. La única modificación a código existente de seguridad es hacer
configurable la duración del JWT a través de `jwt.expiration` en `application.yml`.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Security, jjwt (en classpath), BCrypt (bean ya en `WebSecurityConfig`), Liquibase 4.x, React 19, TanStack React Query, Axios

**Storage**: PostgreSQL 16 — tabla nueva `user_accounts`

**Testing**: JUnit 5 + Mockito (backend), `npm run build` + `npm run lint` (frontend)

**Target Platform**: Linux server / Docker (backend), navegador SPA (frontend)

**Project Type**: web-service backend + SPA frontend

**Performance Goals**: inicio de sesión completado en < 5 s bajo carga normal (SC-001 de la spec)

**Constraints**:
- No agregar dependencias nuevas
- No modificar `StructureValidationTests`, `ArchUnitFacadeConstrains`, `GlobalExceptionHandler`
- `WebSecurityConfig` solo se toca mínimamente (agregar `@Value("${jwt.expiration}")` en constructor para pasarlo a `JwtProvider`), lo que está justificado por FR-013

## Constitution Check

| Principio | ¿Cumple? | Nota |
|-----------|----------|------|
| I — Un caso de uso, una spec/branch/PR | ✓ | specs/019-login, feature/CU-09-login |
| II — Capas api → handlers → persistence (ArchUnit) | ✓ | Controlador en `api.controllers`, handler en `handlers.commands.acceso.impl`, entidad en `persistence.model` |
| II — Command/Result como `record`/`sealed interface` | ✓ | `IniciarSesionHandler.Command(record)`, `Result` sellado con 3 variantes |
| II — Solo un método público en `*HandlerImpl` (ArchUnit) | ✓ | Único método público: `handle(Command)` |
| II — Validaciones en el handler, no en Bean Validation | ✓ | Verificación de credenciales y bloqueo son variantes de `Result` |
| II — Entidades no salen de `handlers`; DTOs no entran | ✓ | `UserAccountEntity` solo en `IniciarSesionHandlerImpl`; `IniciarSesionRequest` no cruza a handlers |
| III — Inglés en código, español en producto | ✓ | Paquetes/clases en inglés, mensajes de `ErrorCode` en español |
| IV — Schema solo por Liquibase | ✓ | `003-crear-tabla-user-accounts.sql` y `004-datos-iniciales-admin.sql` como nuevos changesets |
| V — Frontend por features (`features/auth`) | ✓ | Estructura `api/ hooks/ types/ components/ index.ts` |
| VI — Solo lo que pide la spec | ✓ | No se agrega recuperación de contraseña ni registro de administrador por pantalla |
| Security — `/api/public/` solo para login/signup/health | ✓ | `POST /api/public/auth/login` |
| Security — Contraseñas con BCrypt, secreto en env var | ✓ | `PasswordEncoder` ya en `WebSecurityConfig`, `JWT_SECRET` en env, `ADMIN_PASSWORD_HASH` en env |

**Excepción documentada:**
`WebSecurityConfig` recibe un cambio mínimo (un nuevo parámetro `@Value("${jwt.expiration}")` en el constructor para pasarlo a `JwtProvider`). Justificado porque FR-013 de la spec requiere que la duración de la sesión sea configurable sin cambiar el código.

## Project Structure

### Documentation (this feature)

```text
specs/019-login/
├── plan.md         (este archivo)
├── research.md     (Phase 0)
├── data-model.md   (Phase 1)
├── contracts/
│   └── login.md   (Phase 1)
├── quickstart.md   (Phase 1)
└── tasks.md        (/speckit-tasks — todavía no creado)
```

### Source Code

```text
# Backend
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   └── IniciarSesionController.java          (NUEVO)
│   ├── request/
│   │   └── IniciarSesionRequest.java             (NUEVO)
│   └── responses/
│       └── LoginResponse.java                    (NUEVO)
├── handlers/
│   └── commands/
│       └── acceso/
│           ├── IniciarSesionHandler.java         (NUEVO)
│           └── impl/
│               └── IniciarSesionHandlerImpl.java (NUEVO)
├── persistence/
│   ├── model/
│   │   ├── UserRole.java                        (NUEVO — enum CLIENT/SERVICE_PROVIDER/ADMIN)
│   │   └── UserAccountEntity.java               (NUEVO)
│   └── repositories/
│       └── UserAccountRepository.java           (NUEVO)
├── exception/
│   └── ErrorCode.java                           (MODIFICADO: +CREDENCIALES_INVALIDAS 2001, +CUENTA_BLOQUEADA 2002)
└── security/
    ├── JwtProvider.java                         (MODIFICADO: constructor acepta long expiration)
    └── WebSecurityConfig.java                   (MODIFICADO: inyecta jwt.expiration → JwtProvider)

backend/src/main/resources/
├── application.yml                              (MODIFICADO: +jwt.expiration, +spring.liquibase.parameters.admin_password_hash)
└── db/changelog/
    ├── db.changelog-master.xml                  (MODIFICADO: +changeset 3 y 4)
    ├── 003-crear-tabla-user-accounts.sql        (NUEVO)
    └── 004-datos-iniciales-admin.sql            (NUEVO)

backend/src/test/java/cr/ac/ucr/chambapp/
└── tests/handlers/commands/acceso/
    └── IniciarSesionHandlerTests.java           (NUEVO — 7 escenarios del .feature)

# Frontend
frontend/src/
├── features/auth/
│   ├── index.ts                                 (NUEVO)
│   ├── api/auth.service.ts                      (NUEVO)
│   ├── hooks/useIniciarSesion.ts                (NUEVO)
│   ├── types/auth.types.ts                      (NUEVO)
│   └── components/IniciarSesionForm/
│       ├── IniciarSesionForm.tsx                (NUEVO)
│       └── IniciarSesionForm.module.css         (NUEVO)
├── stores/
│   ├── SessionProvider.tsx                      (NUEVO)
│   └── useSession.ts                            (NUEVO)
├── services/
│   └── http.service.ts                         (MODIFICADO: +doPost, +interceptor JWT, +interceptor 401)
├── routes/
│   ├── AppRoutes.tsx                            (NUEVO)
│   └── RequireSession.tsx                       (NUEVO)
└── pages/
    └── LoginPage/
        └── LoginPage.tsx                        (NUEVO)
App.tsx                                          (MODIFICADO: SessionProvider + AppRoutes)
main.tsx                                         (SIN CAMBIOS — QueryClientProvider ya envuelve App)
```

**Structure Decision**: Web application, Option 2 (backend + frontend separados), que ya existe en el repositorio.

## Complexity Tracking

> No hay violaciones adicionales a las ya documentadas en Constitution Check.

| Violación | Por qué se necesita | Alternativa más simple descartada porque |
|-----------|--------------------|-----------------------------------------|
| Modificar `WebSecurityConfig` | FR-013 pide duración configurable del JWT | Dejar `JWT_TOKEN_VALIDITY` hardcodeado en `JwtProvider` incumple el requerimiento funcional |
