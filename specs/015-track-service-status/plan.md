# Implementation Plan: CU-05 — Track service status

**Branch**: `feature/CU-05-track-service-status` | **Date**: 2026-11-21 (revised after CU-04) | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/015-track-service-status/spec.md` (issue #15)

## Summary

Allows a Service Provider to advance the status of a contracted service in strict sequence ("Confirmado" → "En camino" → "En ejecución" → "Completado"), and enables both the Client and Provider to follow the current status and the contact data CU-04 already releases (within 10 seconds, lists refreshed every 5, per RF-06). Out-of-sequence transitions are rejected with an informative error stating the next allowed status (FA-01). Every successful transition is also written to a status history table (row 19 of issue #49). When reaching "Completado", the domain event `ServiceCompletedEvent` is published so commission and receipt listeners (stubs until RF-14 / CU-13 exist) react. A "Cancelar servicio" button navigates to a temporary placeholder page (`/cancel-service/:id`) until CU-15 is built.

**Reuse from CU-04** (branch already contains it): the `services` table (`014-02`), `ServiceEntity`, `ServiceRepository`, the `ServiceStatus` enum (today only `CONFIRMED`), the demo provider/client/request (`014-04`), the error range 5001–5003 and the handlers' package layout. CU-05 does **not** create `services` or a demo service; it widens `ck_services_status`, adds `service_status_history`, completes the enum and adds one command, one query and three controllers.

Backend: one command (`UpdateServiceStatusHandler`), one query (`GetServiceTrackingQuery`), three controllers, event `ServiceCompletedEvent` with two stub listeners, entity `ServiceStatusHistoryEntity`, two Liquibase changesets (`015-01` widen status check, `015-02` history table).
Frontend: feature `services` with status badge, progress bar, contact section, cancel button, polling hook (5 s) and one container page per role. It is reached from the service lists of the CU-04 frontend.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, React 19, TanStack React Query, Axios, React Router. **No new dependencies.**

**Storage**: PostgreSQL 16; existing table `services` (check widened) and new table `service_status_history`

**Testing**: JUnit 5 + Mockito (mock repositories; real entities), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: Web service backend + SPA frontend

**Performance Goals**: Status change visible to both parties within 10 seconds (RF-06); client lists refetch every 5000 ms, provider invalidates its cache on the mutation.

**Constraints**: Do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` (already protects `/api/private/client/**` and `/api/private/service-provider/**`) or `GlobalExceptionHandler`. No new dependencies. Applied changesets (`014-*`) are not edited.

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ✓ | Traces to CU-05, RF-06 and `CU-05-seguir-estado-del-servicio.feature`; branch and issue #15. Row 19 of #49 is the only schema item shared with another issue; it is cited. |
| II — Layered backend with handlers, sealed `Result`, no Bean Validation for business rules | ✓ | `UpdateServiceStatusHandler` and `GetServiceTrackingQuery` use sealed `Result`; the state machine lives in the handler. |
| II — Entities never leave handlers | ✓ | Handlers return immutable records; controllers map to `api.responses`. |
| III — English code, tables plural `snake_case`, UUID ids, `created_at`/`updated_at` | ✓ | `service_status_history` follows it; UI messages in Spanish. |
| IV — Schema only through Liquibase, one changeset per change | ✓ | `015-01` (widen check) and `015-02` (history); applied `014-02` untouched. No tables for notifications, receipts or commissions. |
| V — Consistent frontend | ✓ | `frontend/src/features/services/`, pages as containers, React Query polling, no local copy of server state. |
| VI — Only what the spec asks for | ✓ | Cancellation (CU-15), card charge (CU-16) and rating (CU-06) stay out. |
| Security — Private routes under `/api/private/<role>/` | ✓ | `/api/private/service-provider/services/...` and `/api/private/client/services/...`. |

## Final Decisions (Resolved Questions)

1. **(PREGUNTA-01) Client notifications**: In-app visual notice using `NotificationsProvider` / `useNotificaciones` and React Query polling (`refetchInterval: 5000`). No notification table, push or e-mail.
2. **(PREGUNTA-02) Completion event**: CU-05 publishes `ServiceCompletedEvent` upon `COMPLETED`; commission and receipt are handled by listeners (stubs that log until RF-14 / CU-13). Card charge is CU-16 (today only `CASH` exists, `011-02`).
3. **(PREGUNTA-03) Commissions and receipts**: No tables here; issues #23 and #26 define them.
4. **(PREGUNTA-04) Contact details**: what CU-04 releases today (FR-017 of CU-04): account e-mail of the other party and, for the provider, the exact request address. Name and phone are added with the CU-02 / CU-08 profiles.
5. **(PREGUNTA-05) Cancellation button**: placeholder route `/cancel-service/:id` ("Funcionalidad en desarrollo (CU-15)").
6. **State machine**: strict linear `CONFIRMED` → `ON_THE_WAY` → `IN_PROGRESS` → `COMPLETED`; any other target returns `Result.InvalidStatusTransition(currentStatus, allowedNextStatus)`, HTTP 400, `ErrorCode.INVALID_SERVICE_STATUS_TRANSITION` (4010).
7. **Access control by ownership**: the command accepts only the account in `services.provider_id`; the query accepts the account in `services.provider_id` or `services.client_id` (CU-04 already stores both, no join with the request). Anyone else gets `ServiceNotFound`.
8. **Concurrency**: the command reads the service with a pessimistic lock (`findWithLockById`), same pattern CU-04 uses for the request.
9. **History (row 19 of #49)**: `service_status_history` written in the same transaction as the status update; the initial `CONFIRMED` is not a row (`services.created_at` holds it); rejected attempts write nothing.
10. **Error codes**: new block 4010–4013. The first draft's `PAYMENT_CHARGE_FAILED (5002)` collided with CU-04's `SERVICE_REQUEST_NOT_HIREABLE (5002)` and is removed.

---

## Architecture and Logical Design

`+` new, `~` modified (CU-04 or shared file), unmarked = already exists and is only used.

```text
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   ├── + UpdateServiceStatusController.java             (PATCH /api/private/service-provider/services/{id}/status)
│   │   ├── + ProviderServiceTrackingQueriesController.java  (GET   /api/private/service-provider/services/{id}/tracking)
│   │   ├── + ClientServiceTrackingQueriesController.java    (GET   /api/private/client/services/{id}/tracking)
│   │   ├── ClientServiceQueriesController.java              (CU-04, list; untouched)
│   │   └── ProviderServiceQueriesController.java            (CU-04, list; untouched)
│   ├── request/
│   │   └── + UpdateServiceStatusRequest.java                (record with targetStatus)
│   └── responses/
│       ├── + ServiceTrackingResponse.java
│       └── + UpdateServiceStatusResponse.java
├── handlers/
│   ├── commands/services/                                   (package of HireProviderHandler)
│   │   ├── + UpdateServiceStatusHandler.java
│   │   ├── impl/+ UpdateServiceStatusHandlerImpl.java
│   │   └── events/
│   │       ├── + ServiceCompletedEvent.java
│   │       ├── + RegisterCommissionCompletedServiceListener.java  (stub / RF-14)
│   │       └── + GenerateReceiptCompletedServiceListener.java     (stub / CU-13)
│   └── queries/services/                                    (package of GetClientServicesQuery)
│       ├── + GetServiceTrackingQuery.java
│       └── impl/+ GetServiceTrackingQueryImpl.java
├── persistence/
│   ├── model/
│   │   ├── ~ ServiceStatus.java                             (CONFIRMED + ON_THE_WAY, IN_PROGRESS, COMPLETED, CANCELLED)
│   │   ├── ~ ServiceEntity.java                             (+ advanceTo, getUpdatedAt, isProvidedBy, isOwnedBy)
│   │   └── + ServiceStatusHistoryEntity.java
│   └── repositories/
│       ├── ~ ServiceRepository.java                         (+ findWithLockById)
│       └── + ServiceStatusHistoryRepository.java
└── exception/
    └── ~ ErrorCode.java                                     (+4010..4013)

backend/src/main/resources/db/changelog/
├── + 015-01-extend-service-status-check.sql
├── + 015-02-create-service-status-history-table.sql
└── ~ db.changelog-master.xml                                (+ 015-01, 015-02, both without context)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/services/+ UpdateServiceStatusHandlerTests.java
└── queries/services/+ GetServiceTrackingQueryTests.java
```

Removed from the first draft: `ServiceEntity`/`ServiceRepository`/`ServiceStatus` as new files, `ChargeCompletedServiceListener`, `PaymentProcessorProvider`, `SimulatedPaymentProcessorProvider` (the `providers/` package) and the demo changeset `015-02-insert-demo-services.sql`.

```text
frontend/src/
├── features/services/
│   ├── index.ts
│   ├── types/services.types.ts            (ServiceStatus shared with service-hiring; see data-model)
│   ├── api/services.service.ts
│   ├── hooks/
│   │   ├── useServiceTracking.ts          (refetchInterval: 5000 for the client)
│   │   └── useUpdateServiceStatus.ts      (mutation + cache invalidation)
│   └── components/
│       ├── ServiceStatusBadge/(.tsx + .module.css)
│       ├── ServiceProgressBar/(.tsx + .module.css)
│       ├── ServiceContactInfo/(.tsx + .module.css)
│       └── ServiceActionButtons/(.tsx + .module.css)
├── pages/
│   ├── ClientServiceTrackingPage/ClientServiceTrackingPage.tsx
│   ├── ProviderServiceTrackingPage/ProviderServiceTrackingPage.tsx
│   └── CancelServicePlaceholderPage/CancelServicePlaceholderPage.tsx
└── routes/AppRoutes.tsx                   (MODIFIED: tracking routes per role, /cancel-service/:id)
```

## Sequencing and Dependencies

All tasks are owned by Jorge Paolo.

| Part | Depends on | When |
|------|------------|------|
| Backend (enum, entities, repositories, handlers, listeners, controllers, unit tests, changesets) | Nothing: `user_accounts`, `service_requests`, `services` and the CU-04 handlers are already in the branch; repositories are mocked in tests | Now |
| Frontend | The CU-04 frontend (`features/service-hiring` and the service lists it adds) in `main`: tracking is opened from those lists; the session, `http.service`, `RequireSession` and login already exist | After the CU-04 frontend merges |

Resolved since the first draft: B-CU09 (login, session, Axios are in the branch) and B-CU01 backend (`service_requests`). B-CU04 backend is in the branch (merge `99fa71c`). Still open: the CU-04 frontend.

## Complexity Tracking

| Exception / Choice | Why needed | Simpler alternative rejected because |
|-------------------|------------|--------------------------------------|
| React Query polling (5 s) instead of WebSockets | RF-06 allows 10 s; `refetchInterval` is stateless and needs no new dependency | WebSockets add connection management and violate Principle VI |
| `service_status_history` table | Row 19 of #49 asks for hour and author of each change; `services.updated_at` loses that | Only `services.status` cannot answer "who changed it and when" |
| Spring `ApplicationEventPublisher` for completion | Decouples tracking from commission and receipt per `lineamientos-backend.md` section 8 | Calling those classes from the handler breaks ArchUnit package boundaries |
| Pessimistic lock on the service | Two simultaneous requests from the same provider must not both pass the sequence check | Relying on the UI to disable the button does not protect the API |
| Placeholder route for cancellation | UI continuity without building CU-15 | Omitting the button diverges from the prototype; building cancellation breaks single-CU |
