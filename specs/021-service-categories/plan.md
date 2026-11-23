# Implementation Plan: CU-11 — Service categories (list, create and deactivate)

**Branch**: `feature/CU-11-service-categories` | **Date**: 2026-11-20 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/021-service-categories/spec.md` (issue #21)

## Summary

Let the Platform Administrator list all service categories (active and inactive, ordered by name) and
create a new one. Backend: a query `GetServiceCategoriesQuery`, a command `CreateServiceCategoryHandler`
whose invalid-input outcomes are `Result` variants, and two controllers on
`/api/private/admin/service-categories` (role `ADMIN`). Frontend: feature `service-categories` with a
list, a creation form and a container page.

**Extension (2026-11-22, branch `feature/CU-11-deactivate-category`)**: FA-02 (deactivate) and the
cancellation of a deactivation (FA-05). Backend: the admin list adds `pendingRequestCount` per category
(requests in status `PENDING`, counted with a derived query on `ServiceRequestRepository`); a command
`DeactivateServiceCategoryHandler` with `Result` variants `Deactivated`, `NotFound` (3007) and
`AlreadyInactive` (3008), exposed by `DeactivateServiceCategoryController` on
`PATCH /api/private/admin/service-categories/{id}/deactivate`. `ServiceCategoryEntity` gains a
`deactivate()` method; **no schema change**. Frontend: a "Desactivar" button on active rows, a
`window.confirm` that states the number of pending requests (same pattern as cancelling a request in
CU-01), and a mutation that invalidates the categories queries. FA-05 is the `window.confirm` returning
`false`: no request is sent. CU-01 already offers and accepts only active categories
(`GetActiveServiceCategoriesQuery`, `CreateServiceRequestHandler` → `CategoryUnavailable`); nothing changes
there. FA-01 (modify) stays out of scope.

Two sequencing facts shaped the original plan (both are now resolved in `main`):

1. **Backend end-to-end test depends on issue #36.** `ServiceCategoryEntity` maps table
   `service_categories`, but changesets 1 and 2 still create `categoria_servicio`. The rename to English
   (table, columns, constraints) is issue #36 (Paolo), on branch `refactor/35-36-37-english-skeleton`.
   CU-11 adds **no changeset**. The backend can be written and unit-tested now; running it against the
   database waits for #36 (see [research.md](research.md) D-01).
2. **Frontend depends on CU-09.** `doPost`, the router (`AppRoutes`), `RequireSession`, `RequireRole`,
   `SessionProvider` and the token interceptor come with `feature/CU-09-login`. The frontend of CU-11 is
   implemented only after CU-09 is in `main`, so nothing is duplicated.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, React 19, TanStack React Query, Axios, React Router (added by CU-09). **No new dependencies.**

**Storage**: PostgreSQL 16, table `service_categories` (renamed from `categoria_servicio` by issue #36; no schema change in CU-11)

**Testing**: JUnit 5 + Mockito (only the repository is mocked; the entity is real), `./gradlew build`; `npm run build` and `npm run lint` for the frontend

**Target Platform**: Linux server / Docker (backend), browser SPA (frontend)

**Project Type**: web service backend + SPA frontend

**Performance Goals**: create a valid category in under 1 minute from opening the screen (SC-001); the list refreshes without reloading (SC-005)

**Constraints**:
- Do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` (the `/api/private/admin/**` rule for `ADMIN` already exists) or `GlobalExceptionHandler`
- No changeset and no schema change in CU-11 (the rename is #36)
- Frontend work waits for CU-09 in `main`; the end-to-end test of the backend waits for #36

**Scale/Scope**: a handful of categories; one admin screen

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ✓ | `specs/021-service-categories`, `feature/CU-11-service-categories`; sources cited in the spec |
| II — Layers `api → handlers → persistence` | ✓ | Controllers in `api.controllers`; handlers in `handlers.commands.categories` / `handlers.queries.categories`; entity and repository in `persistence` |
| II — Command/Query record, `Result` sealed, `*Impl` with one public method | ✓ | `CreateServiceCategoryHandler.handle`, `GetServiceCategoriesQuery.query` |
| II — Validation in the handler as `Result` variants, no Bean Validation | ✓ | Eight `Result` variants (see [data-model.md](data-model.md)); no `@Valid` |
| II — Controllers: exhaustive `switch` without `default`, `200`/`400` with `ErrorResponse` | ✓ | Creation answers `200` (guidelines table) |
| II — Entities never leave handlers; DTOs never reach handlers | ✓ | Handler returns its own records; controller maps to `ServiceCategoryResponse` |
| III — English code, Spanish product | ✓ | English identifiers and routes; `ErrorCode` messages in Spanish. Note: `lineamientos-frontend.md` still says Spanish names for the domain; the constitution takes precedence |
| III — Plural `snake_case` tables, `created_at`/`updated_at` | ✓ | The table name and columns are brought to English by #36, not by CU-11. `created_at`/`updated_at` are also pending in #36 ([research.md](research.md) D-02) |
| IV — Schema only through Liquibase, applied changesets untouched | ✓ | CU-11 does not touch the schema |
| V — Consistent frontend | ✓ | `features/service-categories/`, page as container, server data in React Query, HTTP through `http.service.ts` |
| VI — Only what the spec asks for | ✓ | No modify (FA-01); no reactivation; no new dependencies |
| Security — `/api/private/admin/**` requires `ADMIN` | ✓ | Already enforced in `WebSecurityConfig`; not modified |

No violations.

## Project Structure

### Documentation (this feature)

```text
specs/021-service-categories/
├── plan.md                         (this file)
├── research.md                     (Phase 0)
├── data-model.md                   (Phase 1)
├── contracts/
│   └── service-categories.md       (Phase 1)
├── quickstart.md                   (Phase 1)
├── checklists/requirements.md
└── tasks.md                        (/speckit-tasks — not yet created)
```

### Source Code

```text
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   ├── CreateServiceCategoryController.java      (NEW — POST)
│   │   └── ServiceCategoryQueriesController.java     (NEW — GET)
│   ├── request/CreateServiceCategoryRequest.java     (NEW)
│   └── responses/ServiceCategoryResponse.java        (NEW)
├── handlers/
│   ├── commands/categories/
│   │   ├── CreateServiceCategoryHandler.java         (NEW)
│   │   └── impl/CreateServiceCategoryHandlerImpl.java (NEW)
│   └── queries/categories/
│       ├── GetServiceCategoriesQuery.java            (NEW)
│       └── impl/GetServiceCategoriesQueryImpl.java   (NEW)
├── persistence/repositories/ServiceCategoryRepository.java  (MODIFIED: +2 methods)
└── exception/ErrorCode.java                          (MODIFIED: +3001..3006)

# Extension FA-02 / FA-05 (deactivate)
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/controllers/DeactivateServiceCategoryController.java          (NEW — PATCH)
├── api/controllers/CreateServiceCategoryController.java              (MODIFIED: pendingRequestCount = 0)
├── api/controllers/ServiceCategoryQueriesController.java             (MODIFIED: pendingRequestCount)
├── api/responses/ServiceCategoryResponse.java                        (MODIFIED: +pendingRequestCount)
├── handlers/commands/categories/DeactivateServiceCategoryHandler.java        (NEW)
├── handlers/commands/categories/impl/DeactivateServiceCategoryHandlerImpl.java (NEW)
├── handlers/queries/categories/GetServiceCategoriesQuery.java        (MODIFIED: +pendingRequestCount)
├── handlers/queries/categories/impl/GetServiceCategoriesQueryImpl.java (MODIFIED: counts PENDING requests)
├── persistence/model/ServiceCategoryEntity.java                      (MODIFIED: +deactivate())
├── persistence/repositories/ServiceRequestRepository.java            (MODIFIED: +countByCategoryIdAndStatus)
└── exception/ErrorCode.java                                          (MODIFIED: +3007, 3008)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/categories/DeactivateServiceCategoryHandlerTests.java    (NEW)
└── queries/categories/GetServiceCategoriesQueryTests.java            (MODIFIED)

frontend/src/
├── services/http.service.ts                                          (MODIFIED: +doPatch)
├── features/service-categories/types/service-categories.types.ts     (MODIFIED: +pendingRequestCount)
├── features/service-categories/api/service-categories.service.ts     (MODIFIED: +deactivateServiceCategory)
├── features/service-categories/hooks/useDeactivateServiceCategory.ts (NEW)
├── features/service-categories/components/ServiceCategoryList/       (MODIFIED: "Desactivar" button)
├── features/service-categories/index.ts                              (MODIFIED)
└── pages/ServiceCategoriesPage/ServiceCategoriesPage.tsx             (MODIFIED: window.confirm + mutation)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/categories/CreateServiceCategoryHandlerTests.java  (NEW)
└── queries/categories/GetServiceCategoriesQueryTests.java      (NEW)

# Frontend — ONLY after CU-09 is in main
frontend/src/
├── features/service-categories/
│   ├── index.ts
│   ├── types/service-categories.types.ts
│   ├── api/service-categories.service.ts
│   ├── hooks/{useServiceCategories,useCreateServiceCategory,useServiceCategoryForm}.ts
│   └── components/{ServiceCategoryList,ServiceCategoryForm}/(.tsx + .module.css)
├── pages/ServiceCategoriesPage/ServiceCategoriesPage.tsx
└── routes/AppRoutes.tsx                              (MODIFIED: +/admin/service-categories)
```

**Not touched by CU-11** (provided by CU-09): `services/http.service.ts` (`doPost`, token interceptor),
`stores/SessionProvider.tsx`, `routes/RequireSession.tsx`, `routes/RequireRole.tsx`, `App.tsx`.
The `/admin/service-categories` route goes inside the `RequireRole` guard for `ADMIN`.

**Structure Decision**: web application (backend + frontend), already established.

## Sequencing and dependencies

| Part | Owner | Depends on | When |
|------|-------|------------|------|
| Repository, `ErrorCode`, handlers, controllers and backend unit tests | Joel | Nothing | Now |
| Backend run against the database and end-to-end test | Joel | Issue #36 (table/column rename, Paolo, branch `refactor/35-36-37-english-skeleton`) and CU-09 (an `ADMIN` token) | After #36 and CU-09 are in `main` |
| Frontend of CU-11 | Emanuel | CU-09 in `main`: `doPost`, router, `RequireSession`, `RequireRole`, session, interceptor | After CU-09 is in `main`; the branch is updated from `main` first |

**External dependencies (not tasks of CU-11):**

- **#36** renames `categoria_servicio` to `service_categories` (columns and constraints) and updates `lineamientos-base-de-datos.md` and `arquitectura.md`. Also pending there: `created_at` / `updated_at`.
- **CU-09** provides the frontend infrastructure and the login that issues the `ADMIN` token.

Merge note: `ErrorCode.java` is also edited by CU-09 (codes 2001 and 2002); whichever branch merges second resolves a small textual conflict.

### Decisions of the extension

- **Pending = `PENDING`.** FA-02 says "solicitudes en curso"; the only in-progress state before hiring is
  `PENDING`. `CANCELLED` and `HIRED` are not counted.
- **Count per category with a derived query** (`countByCategoryIdAndStatus`), one query per category. The
  catalog is a handful of rows, and the guidelines prefer derived queries over `@Query`.
- **Confirmation in the screen.** The count shown in `window.confirm` comes from the list already loaded;
  the backend does not need a "preview" endpoint. FA-05 is a `false` from `window.confirm`.
- **`PATCH` with no body**, answering `200` with the category (same shape as the list).
- **Error codes** `SERVICE_CATEGORY_NOT_FOUND (3007)` and `SERVICE_CATEGORY_ALREADY_INACTIVE (3008)`.
- **No lock** on the category row: two simultaneous deactivations both leave it inactive; the second one may
  answer `200` instead of 3008, which does not change the outcome.

## Complexity Tracking

No exceptions.
