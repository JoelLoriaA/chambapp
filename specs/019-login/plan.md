# Implementation Plan: CU-09 — Login

**Branch**: `feature/CU-09-login` | **Date**: 2026-11-20 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/019-login/spec.md`

## Summary

Implement CU-09 (Login) as a thin vertical slice:
Liquibase migrations for `user_accounts` table (changeset 004) and admin seed data (changeset 005),
`LoginHandler` command with account-lock logic (5 attempts / 15 minutes),
`LoginController` at `POST /api/public/auth/login` returning a JWT,
and the `auth` frontend feature with form, mutation hook, and session context.
Reuses `JwtProvider`, `JwtRequestFilter`, `WebSecurityConfig`, `SessionContextHolder`,
and `AuthenticatedUser`. The only modification to existing security code is making the
JWT duration configurable through `jwt.expiration` in `application.yml`.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Security, jjwt (already in classpath), BCrypt (bean already in `WebSecurityConfig`), Liquibase 4.x, React 19, TanStack React Query, Axios, React Router 6 (approved — see Complexity Tracking)

**Storage**: PostgreSQL 16 — new table `user_accounts`

**Testing**: JUnit 5 + Mockito (backend), `npm run build` + `npm run lint` (frontend)

**Target Platform**: Linux server / Docker (backend), browser SPA (frontend)

**Project Type**: web-service backend + SPA frontend

**Performance Goals**: login completed in < 5 s under normal load (SC-001)

**Constraints**:
- No new dependencies beyond React Router (already approved, issue #34, decision 5)
- Do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `GlobalExceptionHandler`
- `WebSecurityConfig` receives only a minimal change (`@Value("${jwt.expiration}")` in constructor to pass to `JwtProvider`), justified by FR-013

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ✓ | specs/019-login, feature/CU-09-login |
| II — Layers api → handlers → persistence (ArchUnit) | ✓ | `LoginController` in `api.controllers`, `LoginHandlerImpl` in `handlers.commands.auth.impl`, entity in `persistence.model` |
| II — Command/Result as `record`/`sealed interface` | ✓ | `LoginHandler.Command(record)`, sealed `Result` with 3 variants |
| II — Single public method in `*HandlerImpl` (ArchUnit) | ✓ | Only public method: `handle(Command)` |
| II — Validations in handler as Result variants, not Bean Validation | ✓ | Credential check and lock logic are `Result` variants |
| II — Entities don't leave handlers; DTOs don't reach handlers | ✓ | `UserAccountEntity` only in `LoginHandlerImpl`; `LoginRequest` does not cross into handlers |
| III — English code, Spanish product | ✓ | All class/package names in English; `ErrorCode` messages in Spanish |
| IV — Schema only via Liquibase | ✓ | Changesets 004 and 005 |
| V — Consistent frontend (features/auth) | ✓ | Structure `api/ hooks/ types/ components/ index.ts` |
| VI — Only what the spec asks for | ✓ | No password recovery, no admin registration screen |
| Security — `/api/public/` only for login/signup/health | ✓ | `POST /api/public/auth/login` |
| Security — Passwords with BCrypt, secret in env var | ✓ | `PasswordEncoder` bean already in `WebSecurityConfig`, `JWT_SECRET` in env, `ADMIN_PASSWORD_HASH` in env |

**Documented exception:**
`WebSecurityConfig` receives a minimal constructor change to pass `jwt.expiration` to `JwtProvider`.
Justified because FR-013 of the spec requires configurable session duration, and AGENTS.md allows changes "when the spec asks for it."

## Project Structure

### Documentation (this feature)

```text
specs/019-login/
├── plan.md         (this file)
├── research.md     (Phase 0)
├── data-model.md   (Phase 1)
├── contracts/
│   └── login.md   (Phase 1)
├── quickstart.md   (Phase 1)
└── tasks.md        (/speckit-tasks — not yet created)
```

### Source Code

```text
# Backend
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   └── LoginController.java                  (NEW)
│   ├── request/
│   │   └── LoginRequest.java                     (NEW)
│   └── responses/
│       └── LoginResponse.java                    (NEW)
├── handlers/
│   └── commands/
│       └── auth/
│           ├── LoginHandler.java                 (NEW)
│           └── impl/
│               └── LoginHandlerImpl.java         (NEW)
├── persistence/
│   ├── model/
│   │   ├── UserRole.java                        (NEW — enum CLIENT/SERVICE_PROVIDER/ADMIN)
│   │   └── UserAccountEntity.java               (NEW)
│   └── repositories/
│       └── UserAccountRepository.java           (NEW)
├── exception/
│   └── ErrorCode.java                           (MODIFIED: +INVALID_CREDENTIALS 2001, +ACCOUNT_LOCKED 2002)
└── security/
    ├── JwtProvider.java                         (MODIFIED: constructor accepts long expiration)
    └── WebSecurityConfig.java                   (MODIFIED: inject jwt.expiration → JwtProvider)

backend/src/main/resources/
├── application.yml                              (MODIFIED: +jwt.expiration, +spring.liquibase.parameters.admin_password_hash)
└── db/changelog/
    ├── db.changelog-master.xml                  (MODIFIED: +changeset 4 and 5)
    ├── 004-create-user-accounts-table.sql       (NEW)
    └── 005-insert-admin-account.sql             (NEW)

backend/.env.example                             (MODIFIED: +ADMIN_PASSWORD_HASH demo value)

backend/src/test/java/cr/ac/ucr/chambapp/
└── tests/handlers/commands/auth/
    └── LoginHandlerTests.java                   (NEW — 7 scenarios from .feature)

# Frontend
frontend/src/
├── features/auth/
│   ├── index.ts                                 (NEW)
│   ├── api/auth.service.ts                      (NEW)
│   ├── hooks/useLogin.ts                        (NEW)
│   ├── types/auth.types.ts                      (NEW)
│   └── components/LoginForm/
│       ├── LoginForm.tsx                        (NEW)
│       └── LoginForm.module.css                 (NEW)
├── stores/
│   ├── SessionProvider.tsx                      (NEW)
│   └── useSession.ts                            (NEW)
├── services/
│   └── http.service.ts                         (MODIFIED: +doPost, +JWT request interceptor, +401 response interceptor)
├── routes/
│   ├── AppRoutes.tsx                            (NEW)
│   └── RequireSession.tsx                       (NEW)
└── pages/
    └── LoginPage/
        └── LoginPage.tsx                        (NEW)
App.tsx                                          (MODIFIED: SessionProvider + AppRoutes)
```

**Structure Decision**: Web application (backend + frontend), already established in the repository.

## Complexity Tracking

| Exception | Why needed | Simpler alternative rejected because |
|-----------|-----------|--------------------------------------|
| Modify `WebSecurityConfig` | FR-013 requires configurable JWT duration | Leaving `JWT_TOKEN_VALIDITY` hardcoded in `JwtProvider` violates the functional requirement |
| React Router (new dependency) | Navigation between login page, role-based home screens, and route guards (`RequireSession`) | Approved in issue #34, decision 5 — managing history via `window.location.href` throughout the app creates unmanageable coupling and breaks browser back-button behavior |
