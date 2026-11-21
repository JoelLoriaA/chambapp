# Implementation Plan: CU-01 — Publish service request

**Branch**: `feature/CU-01-publish-request` | **Date**: 2026-11-20 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/011-publish-request/spec.md` (issue #11)

## Summary

A Client publishes a service request paying in cash, sees the fee range of the chosen category, picks a
location from a catalog of provinces and cantons (created here, reused by CU-02), and can list and cancel
their own pending requests. Backend: two commands (`CreateServiceRequestHandler`,
`CancelServiceRequestHandler`), three queries (active categories, provinces with cantons, own requests),
five controllers (four under `/api/private/client/` and one public catalog route), three tables and four changesets. Frontend: feature
`service-requests` with a publish form, a confirmation and a list with cancel.

Sequencing facts (same pattern as CU-11):

1. **CU-09 (B-CU09).** The `user_accounts` table (changeset 4) and the login that issues a `CLIENT` token
   come from `feature/CU-09-login`; the foreign key of the request and the demo client need that table. All
   frontend infrastructure (`doPost`, router, `RequireSession`, `RequireRole`, session, interceptor) also
   comes with CU-09. The CU-01 frontend is implemented only after CU-09 is in `main`.
2. **Issue #36 (B-36).** The foreign key to the categories table and the existing `ServiceCategoryEntity`
   need the rename to `service_categories` that #36 does. CU-01 adds no rename.

Backend code and unit tests do not depend on either; the changesets are written now and applied (and the
end-to-end test run) after B-36 and B-CU09.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, React 19, TanStack React Query, Axios, React Router (from CU-09). **No new dependencies.**

**Storage**: PostgreSQL 16; new tables `provinces`, `cantons`, `service_requests`; new sequence `service_request_number_seq`

**Testing**: JUnit 5 + Mockito (mock only repositories; entities are real), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: web service backend + SPA frontend

**Performance Goals**: fee range visible in under 3 s after choosing a category (comes with the category list, so no extra call); publish in under 2 min (SC-001)

**Constraints**: do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` (already protects `/api/private/client/**` for `CLIENT`) or `GlobalExceptionHandler`; no new dependencies

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ⚠ | Spec, branch and issue are consistent. The CU-01 document, its `.feature`, RF-01 and `lineamientos-frontend.md` do not yet contain decisions 4a (catalog), 4b (cancel), the required description and the text limits; they are updated in the same PR (tasks T036, T037 and T057) |
| II — Layers, handlers, `Result` variants, no Bean Validation | ✓ | Commands and queries as records/sealed `Result`; `*Impl` with one public method; validation as `Result` variants |
| II — Entities never leave handlers | ✓ | Handlers return their own records; controllers map to DTOs |
| III — English code, tables plural `snake_case`, UUID ids, `created_at`/`updated_at` | ✓ | `provinces`, `cantons`, `service_requests` carry both timestamps |
| IV — Schema only through Liquibase, one changeset per change | ✓ | Changesets `011-01` to `011-04`; demo data apart |
| V — Consistent frontend | ✓ | `features/service-requests/`, pages as containers, server data in React Query |
| VI — Only what the spec asks for | ✓ | No card payment, no provider visibility, no editing of a published request |
| Security — `/api/public/**` only for health, sign-up and login | ⚠ | Exception: `GET /api/public/provinces` (location catalog reused by CU-02 before sign-in). Justified in Complexity Tracking and recorded in `docs/07-construccion/decisiones-de-diseno.md` (T058) |
| Security — everything else `/api/private/<role>/<resource>` | ✓ | The other four routes are under `/api/private/client/`; `WebSecurityConfig` needs no change (it only secures `/api/private/**`) |

## Decisions taken in this plan (not in the documents)

1. **Location = canton + detail.** The request stores the canton (from the catalog, linked to its province) and a free-text address detail. The zone shown to providers in CU-03 is the canton.
2. **Payment.** `payment_method` is stored (only `CASH` allowed by a `CHECK`); the client sends nothing about payment in this version. CU-16 extends the `CHECK` in its own changeset.
3. **Request number.** `SOL-` + 4 digits from a database sequence (`SOL-0001`...). Format is unspecified in the documents beyond the examples.
4. **Fee snapshot.** `min_fee`, `max_fee` and `commission_percentage` are copied into the request at publication (CU-11 requires requests to keep the values in force).
5. **Categories and locations.** The admin endpoint of CU-11 is admin-only, so CU-01 adds `GET /api/private/client/service-categories` (active only). The location catalog is **public**: `GET /api/public/provinces`, no session, because CU-02 reuses it in the provider sign-up (team decision, recorded as an exception in Complexity Tracking).
6. **Text rules (team answers).** Address detail required, at most 200 characters; description **required**, at most 500; blank counts as missing. `lineamientos-frontend.md`, which says the description is not required, is corrected in the same PR.
7. **Cancel** is `POST /api/private/client/service-requests/{id}/cancel`; a request of another client answers "not found".
8. **Demo client.** Changeset `011-04` inserts `andrea.chaves@correo.cr` (`CLIENT`) with a fixed BCrypt hash of a demo password and `context="demo"`; `application.yml` sets `spring.liquibase.contexts` to `${LIQUIBASE_CONTEXTS:default,demo}` so production can omit it.
9. **Catalog data** is reference data (not demo) and lives in its own changeset `011-03`.

## Project Structure

### Documentation (this feature)

```text
specs/011-publish-request/
├── plan.md           (this file)
├── data-model.md
├── tasks.md
└── checklists/requirements.md
```

### Source Code

```text
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   ├── CreateServiceRequestController.java        (POST   /api/private/client/service-requests)
│   │   ├── CancelServiceRequestController.java        (POST   /api/private/client/service-requests/{id}/cancel)
│   │   ├── ServiceRequestQueriesController.java       (GET    /api/private/client/service-requests)
│   │   ├── ClientServiceCategoryQueriesController.java (GET   /api/private/client/service-categories)
│   │   └── LocationQueriesController.java             (GET    /api/public/provinces — public, no session)
│   ├── request/CreateServiceRequestRequest.java
│   └── responses/{ServiceRequestResponse,ClientServiceCategoryResponse,ProvinceResponse,CantonResponse}.java
├── handlers/
│   ├── commands/requests/{CreateServiceRequestHandler,CancelServiceRequestHandler}.java  (+ impl/)
│   └── queries/
│       ├── categories/GetActiveServiceCategoriesQuery.java        (+ impl/)
│       ├── locations/GetProvincesQuery.java                       (+ impl/)
│       └── requests/GetClientServiceRequestsQuery.java            (+ impl/)
├── persistence/
│   ├── model/{ProvinceEntity,CantonEntity,ServiceRequestEntity,RequestStatus,PaymentMethod}.java
│   └── repositories/{ProvinceRepository,CantonRepository,ServiceRequestRepository}.java
│       + ServiceCategoryRepository (MODIFIED: findAllByActiveTrueOrderByNameAsc)
└── exception/ErrorCode.java                             (MODIFIED: +4001..4006)

backend/src/main/resources/
├── application.yml                                      (MODIFIED: spring.liquibase.contexts)
└── db/changelog/
    ├── 011-01-create-locations-tables.sql
    ├── 011-02-create-service-requests-table.sql
    ├── 011-03-insert-provinces-and-cantons.sql
    ├── 011-04-insert-demo-client.sql
    └── db.changelog-master.xml                          (MODIFIED: +4 changesets)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/requests/{CreateServiceRequestHandlerTests,CancelServiceRequestHandlerTests}.java
└── queries/{categories/GetActiveServiceCategoriesQueryTests,locations/GetProvincesQueryTests,requests/GetClientServiceRequestsQueryTests}.java

# Frontend — ONLY after CU-09 is in main
frontend/src/
├── features/service-requests/
│   ├── index.ts
│   ├── types/service-requests.types.ts
│   ├── api/service-requests.service.ts
│   ├── hooks/{useActiveServiceCategories,useProvinces,useCreateServiceRequest,useCancelServiceRequest,useClientServiceRequests,useServiceRequestForm}.ts
│   └── components/{ServiceRequestForm,ServiceRequestConfirmation,ServiceRequestList}/(.tsx + .module.css)
├── pages/{PublishServiceRequestPage,MyServiceRequestsPage}/…Page.tsx
└── routes/AppRoutes.tsx                                 (MODIFIED: +/client/service-requests/new, +/client/service-requests)
```

**Not touched by CU-01** (from CU-09): `http.service.ts`, `SessionProvider.tsx`, `RequireSession.tsx`, `RequireRole.tsx`, `App.tsx`.

## Sequencing and dependencies

All tasks of CU-01, backend and frontend, are Joel's.

| Part | Depends on | When |
|------|------------|------|
| Entities, repositories, handlers, controllers, unit tests, documents | Nothing | Now |
| Changesets 011-01 to 011-04 written | Nothing to write; to **apply**: B-CU09 (`user_accounts`) and B-36 (`service_categories`) | Write now |
| Backend run against the database, end-to-end | B-36 and B-CU09 | After both are in `main` |
| Frontend | B-CU09 | After CU-09 is in `main`; branch updated from `main` first |

External dependencies (not tasks of CU-01): **B-CU09** = `feature/CU-09-login` in `main`; **B-36** = issue #36 (Paolo) in `main`.

Merge notes: `ErrorCode.java`, `application.yml` and `db.changelog-master.xml` are also edited by CU-09 and CU-11; the branch merged second resolves small textual conflicts. Changeset ids `011-xx` do not collide with the numeric ids used elsewhere.

## Complexity Tracking

| Exception | Why needed | Simpler alternative rejected because |
|-----------|-----------|--------------------------------------|
| Public route `GET /api/public/provinces` (the constitution limits `/api/public/**` to health, sign-up and login) | CU-02 needs the province/canton catalog in the provider sign-up, before any session exists; the catalog is non-sensitive reference data | Making it private would force CU-02 to duplicate the catalog or to sign the provider in before registering. Recorded as an exception in `docs/07-construccion/decisiones-de-diseno.md` |
| Cancel and list-own-requests endpoints in CU-01 | Decision 4b requires the client to cancel a pending request; cancelling needs the list | Leaving requests uncancellable contradicts 4b |
| `liquibase.contexts` setting for the demo client | Keeps demo credentials out of production | Always applying the demo client everywhere |
