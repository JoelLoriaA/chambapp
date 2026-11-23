# Implementation Plan: CU-08 — Register client account

**Branch**: `feature/CU-08-register-client` | **Date**: 2026-11-20 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/018-register-client-account/spec.md` (issue #18)

## Summary

A person without a session creates a Client account with full name, phone, email and password.
Backend: one command (`RegisterClientAccountHandler`) that validates the four required fields, the
password format and the uniqueness of email and phone, stores the BCrypt hash and returns the created
account; one controller at `POST /api/public/auth/register`; changeset `018-01` (table) plus
`018-02` (alternative when CU-09 is already in `main`). Frontend: feature `auth` with a presentational
registration form, a mutation hook and a confirmation. Login, session and locking stay in CU-09.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, Spring Security (BCrypt `PasswordEncoder` bean already in `WebSecurityConfig`), React 19, TanStack React Query, Axios, React Router (from CU-09). **No new dependencies.**

**Storage**: PostgreSQL 16 — table `user_accounts`

**Testing**: JUnit 5 + Mockito (mock only repositories and `PasswordEncoder`; entities are real), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: web service backend + SPA frontend

**Performance Goals**: a Client completes the registration in under 2 minutes (SC-001)

**Constraints**: do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` or `GlobalExceptionHandler`; no new dependencies; the route must be `/api/public/**` because sign-up is one of the allowed public flows (constitution, Security)

**Scale/Scope**: one endpoint, one handler, one table, one screen

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ✓ | `specs/018-register-client-account`, `feature/CU-08-register-client`, issue #18 |
| II — Layers `api` → `handlers` → `persistence` (ArchUnit) | ✓ | `RegisterClientAccountController` in `api.controllers`, `RegisterClientAccountHandlerImpl` in `handlers.commands.accounts.impl`, `UserAccountEntity` in `persistence.model` |
| II — Command/`Result` as `record`/`sealed interface` | ✓ | `Command` record and sealed `Result` nested in the interface |
| II — One public method in `*HandlerImpl` (ArchUnit) | ✓ | Only `handle(Command)` |
| II — Validations as `Result` variants, never Bean Validation | ✓ | Missing fields, password format and duplicates are `Result` variants; no annotations on `RegisterClientAccountRequest` |
| II — Entities never leave handlers; DTOs never reach handlers | ✓ | The `Result` carries primitives only; `RegisterClientAccountRequest` stays in `api` |
| II — Password hashing behind an existing bean | ✓ | `PasswordEncoder` bean of `WebSecurityConfig` is injected, not modified |
| III — English code, Spanish product | ✓ | English classes and endpoints; `ErrorCode` messages in Spanish |
| IV — Schema only through Liquibase | ✓ | Changesets `018-01` and `018-02`, registered in `db.changelog-master.xml` |
| V — Consistent frontend (`features/auth`) | ✓ | `api/ hooks/ types/ components/ index.ts`, page as container, server data in React Query |
| VI — Only what the spec asks for | ✓ | No login, no session, no password recovery, no provider registration |
| Security — `/api/public/**` only for health, sign-up and login | ✓ | `POST /api/public/auth/register` |
| Security — passwords with BCrypt, secrets in env | ✓ | `PasswordEncoder` (BCrypt), no credential in code |

**Open questions** (not exceptions): none. All six questions of `spec.md` were answered (see "Decisiones
Resueltas" in `spec.md`) and are implemented here: `trim()` on full name, phone and email (the password is
not trimmed); phone is 8 digits after removing hyphens; email follows an RFC 5322 simplified regex with a
maximum of 254 characters; a phone already in use is rejected with `TELEFONO_EN_USO(2004)`; field lengths
are fixed. The plan adds nothing beyond FR-001 to FR-012.

## Decisions taken in this plan (not in the spec)

1. **Reuse CU-09's `user_accounts`.** CU-08 accounts are `user_accounts` rows with `role = 'CLIENT'`, the
   same table CU-09 reads. `018-01` creates it when CU-09 is not merged yet; `018-02` adds `full_name` and
   `phone` when the table already exists.
2. **Email normalization.** The email is trimmed and lower-cased before the uniqueness check, so
   `Andrea@Correo.cr` and `andrea@correo.cr` are the same account — a technical necessity of the
   uniqueness rule of RF-09.
3. **Uniqueness of phone.** `uq_user_accounts_phone` is a `UNIQUE` constraint (RF-09, main flow step 6).
         The handler also checks it explicitly and returns `PhoneAlreadyInUse()`, mapped to `409` with
   `TELEFONO_EN_USO(2004)`.
4. **Field lengths.** `full_name` `VARCHAR(150)`, `phone` `VARCHAR(20)`, `email` `VARCHAR(255)`,
   `password_hash` `VARCHAR(255)`. They match the decisions of `spec.md` (150 / 20 / 255; the password
   input is capped at 64 characters in the UI).
5. **Trimming and format checks.** `fullName`, `phone` and `email` are trimmed before any validation; a
   value empty after trimming counts as missing (`MissingField`). The password is never trimmed. Phone:
   hyphens removed, then exactly 8 digits (`InvalidPhoneFormat`), stored normalized without hyphens.
   Email: RFC 5322 simplified regex with max 254 characters (`InvalidEmailFormat`), stored trimmed and
   lower-cased.
6. **Password format.** RS-03 point 3 literally: at least 8 characters, at least one letter and at least
   one digit, counted on the raw password (spaces count as normal characters, no trimming).
7. **Error codes.** `REQUIRED_FIELDS` (`1002`) is reused with `params[0]` = the missing field name;
   added: `FORMATO_CONTRASENA_INVALIDO(1004)`, `FORMATO_TELEFONO_INVALIDO(1005)`,
   `FORMATO_CORREO_INVALIDO(1006)`, `CORREO_EN_USO(2003)` and `TELEFONO_EN_USO(2004)`; no response says
   which other account owns the data.
8. **No demo data.** Existing demo accounts (CU-09 admin, CU-01 demo client) are not touched.

## Project Structure

### Documentation (this feature)

```text
specs/018-register-client-account/
├── spec.md
├── plan.md              (this file)
├── data-model.md
├── tasks.md
└── checklists/requirements.md
```

No `research.md`, no `contracts/` and no `quickstart.md`: the interface is one public `POST` whose request
and response are described by `data-model.md`.

### Source Code

```text
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/RegisterClientAccountController.java                  (NEW)
│   ├── request/RegisterClientAccountRequest.java                         (NEW)
│   └── responses/RegisterClientAccountResponse.java                      (NEW)
├── handlers/
│   └── commands/accounts/
│       ├── RegisterClientAccountHandler.java                             (NEW)
│       └── impl/RegisterClientAccountHandlerImpl.java                    (NEW)
├── persistence/
│   ├── model/{UserAccountEntity,UserRole}.java                           (NEW, or reused from CU-09)
│   └── repositories/UserAccountRepository.java                           (NEW, or +methods from CU-09)
└── exception/ErrorCode.java                                              (MODIFIED: +1004, +1005, +1006, +2003, +2004)

backend/src/main/resources/db/changelog/
├── 018-01-create-user-accounts-table.sql                                 (NEW, only if CU-09 is not in main)
├── 018-02-add-client-profile-columns.sql                                 (NEW, only if CU-09 is in main)
└── db.changelog-master.xml                                               (MODIFIED: +changeset(s))

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/accounts/
└── RegisterClientAccountHandlerTests.java                                (NEW)

# Frontend — only after CU-09 is in main (router, session, doPost)
frontend/src/
├── features/auth/
│   ├── types/auth.types.ts                                               (MODIFIED: +register types)
│   ├── api/auth.service.ts                                               (MODIFIED: +registrarCuenta)
│   ├── hooks/useRegisterClientAccount.ts                                 (NEW)
│   ├── components/RegisterForm/{RegisterForm.tsx,RegisterForm.module.css}   (NEW)
│   └── index.ts                                                          (MODIFIED: +exports)
├── pages/RegisterPage/RegisterPage.tsx                                   (NEW)
└── routes/AppRoutes.tsx                                                  (MODIFIED: +/register)
```

**Structure Decision**: web application (backend + frontend), already established in the repository.

## Dependencies

| Dependency | What it provides | Blocks |
|------------|------------------|--------|
| **B-CU09** — `feature/CU-09-login` in `main` | `user_accounts` design (changeset 4), `UserRole`, `UserAccountEntity`, `UserAccountRepository`, `doPost`, `AppRoutes`, `RequireSession`, `SessionProvider`, `features/auth` | Changeset `018-02` instead of `018-01`, the end-to-end test, and **all frontend tasks** |
| Issue #36 | Schema names in English (`service_categories`) | Nothing in this feature (no foreign key to categories) |

Backend code, unit tests and documents have no blockers: repositories and `PasswordEncoder` are mocked.

## Complexity Tracking

| Exception | Why needed | Simpler alternative rejected because |
|-----------|-----------|--------------------------------------|
| Public route `POST /api/public/auth/register` | Sign-up is one of the three flows RS-03 point 1 leaves open; the constitution allows `/api/public/**` for sign-up | Putting it under `/api/private/client/**` would require a session before having an account |
| Two alternative changesets (`018-01` / `018-02`) | `user_accounts` is designed by CU-09 and may or may not be in `main` when this branch merges | A single changeset cannot both create and alter a table that may or may not exist |
