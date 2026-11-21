# Implementation Plan: CU-05 — Track service status

**Branch**: `feature/CU-05-track-service-status` | **Date**: 2026-11-21 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/015-track-service-status/spec.md` (issue #15)

## Summary

Allows a Service Provider to advance the status of a contracted service in strict sequence ("Confirmado" → "En camino" → "En ejecución" → "Completado"), and enables both the Client and Provider to follow the current status and view mutual contact details unmasked in CU-04 (within 5 seconds, per RF-06). Out-of-sequence transitions are rejected with an informative error stating the next allowed status (FA-01). When reaching "Completado", the domain event `ServiceCompletedEvent` is published to delegate final payment, commission, and receipt generation to decoupled event listeners (stubbed if CU-16/CU-13 are not yet integrated). A "Cancelar servicio" button navigates to a temporary placeholder page (`/cancel-service/:id`) until CU-15 is built.

Backend: One command (`UpdateServiceStatusHandler`), one query (`GetServiceTrackingQuery`), three controllers (one provider command controller, two tracking query controllers under `/api/private/service-provider/` and `/api/private/client/`), domain event `ServiceCompletedEvent` with event listener stubs, table `services`, and two Liquibase changesets (`015-01` schema, `015-02` demo service).
Frontend: Feature `services` with status badges, progress bar, contact details section, cancel service button navigating to `/cancel-service/:id`, polling hook (5s interval for client, invalidation on provider mutation), and container pages for both roles.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, React 19, TanStack React Query, Axios, React Router (from CU-09). **No new dependencies.**

**Storage**: PostgreSQL 16; new table `services`

**Testing**: JUnit 5 + Mockito (mock repositories and providers; real entities), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: Web service backend + SPA frontend

**Performance Goals**: Status update reflected to both parties in under 5 seconds (RF-06); client polling every 5000 ms, provider immediate cache invalidation.

**Constraints**: Do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` (already protects `/api/private/client/**` and `/api/private/service-provider/**`) or `GlobalExceptionHandler`. No new dependencies.

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ✓ | Traces directly to CU-05, RF-06, and `CU-05-seguir-estado-del-servicio.feature`. Branch `feature/CU-05-track-service-status` and issue #15. |
| II — Layered backend with handlers, sealed `Result`, no Bean Validation for business rules | ✓ | `UpdateServiceStatusHandler` and `GetServiceTrackingQuery` use sealed `Result`. State machine validations live in handler, returning variants. |
| II — Entities never leave handlers | ✓ | Handlers return immutable record DTOs; controllers map to `api.responses`. |
| III — English code, tables plural `snake_case`, UUID ids, `created_at`/`updated_at` | ✓ | Table `services`, columns `service_request_id`, `provider_id`, `final_fee`, `status`, `created_at`, `updated_at`. UI messages in Spanish. |
| IV — Schema only through Liquibase, one changeset per change | ✓ | Changesets `015-01-create-services-table.sql` and `015-02-insert-demo-services.sql`. No extra tables for notifications, receipts or commissions in this CU. |
| V — Consistent frontend | ✓ | `frontend/src/features/services/`, pages as containers, React Query polling and mutations, no local copying of server state. |
| VI — Only what the spec asks for | ✓ | Cancellation (CU-15) routed to placeholder page; rating (CU-06) remains decoupled. |
| Security — Private routes under `/api/private/<role>/` | ✓ | Routes under `/api/private/service-provider/services/...` (role `SERVICE_PROVIDER`) and `/api/private/client/services/...` (role `CLIENT`). |

## Final Decisions (Resolved Questions)

1. **(PREGUNTA-01) Client notifications**: In-app visual notice using `NotificationsProvider` in Context and React Query polling (`refetchInterval: 5000`). No notification table, push or email services created.
2. **(PREGUNTA-02) Card charge & completion event**: CU-05 publishes `ServiceCompletedEvent` upon transitioning to `COMPLETED`. Real charge is handled by a listener; if CU-16 is not present, the listener logs the event as a stub.
3. **(PREGUNTA-03) Persistence of commissions and receipts**: CU-05 does NOT create tables for commissions or receipts. It only publishes the event. Issues #23 and #26 will define their own schema and migrations.
4. **(PREGUNTA-04) Contact details**: The tracking view includes mutual contact details (client phone and exact address for provider; provider name and phone for client) unmasked in CU-04.
5. **(PREGUNTA-05) Cancellation button**: Tracking pages include a "Cancelar servicio" button navigating to placeholder route `/cancel-service/:id` showing "Funcionalidad en desarrollo (CU-15)".
6. **State machine enforcement**: Strict linear transitions `CONFIRMED` → `ON_THE_WAY` → `IN_PROGRESS` → `COMPLETED`. Any skipped or reverse transition returns `Result.InvalidStatusTransition(currentStatus, allowedNextStatus)`, mapped to HTTP 400 with `ErrorCode.INVALID_SERVICE_STATUS_TRANSITION` (4010).
7. **Access control by ownership**: The command checks that the authenticated session ID matches `service.providerId`. The query checks that the authenticated session ID matches either `service.providerId` or `serviceRequest.clientId`. Violations return `Result.ServiceNotFound`.

---

## Architecture and Logical Design

```text
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   ├── UpdateServiceStatusController.java        (PATCH /api/private/service-provider/services/{id}/status)
│   │   ├── ProviderServiceTrackingController.java    (GET   /api/private/service-provider/services/{id}/tracking)
│   │   └── ClientServiceTrackingController.java      (GET   /api/private/client/services/{id}/tracking)
│   ├── request/
│   │   └── UpdateServiceStatusRequest.java           (record with targetStatus)
│   └── responses/
│       ├── ServiceTrackingResponse.java              (service tracking details + contact data DTO)
│       └── UpdateServiceStatusResponse.java          (transition confirmation DTO)
├── handlers/
│   ├── commands/tracking/
│   │   ├── UpdateServiceStatusHandler.java           (+ impl/UpdateServiceStatusHandlerImpl.java)
│   │   └── events/
│   │       ├── ServiceCompletedEvent.java
│   │       ├── ChargeCompletedServiceListener.java   (stub / delegates to CU-16)
│   │       ├── RegisterCommissionCompletedServiceListener.java (stub / delegates to RF-14)
│   │       └── GenerateReceiptCompletedServiceListener.java    (stub / delegates to CU-13)
│   └── queries/tracking/
│       └── GetServiceTrackingQuery.java              (+ impl/GetServiceTrackingQueryImpl.java)
├── persistence/
│   ├── model/
│   │   ├── ServiceEntity.java
│   │   └── ServiceStatus.java                        (CONFIRMED, ON_THE_WAY, IN_PROGRESS, COMPLETED, CANCELLED)
│   └── repositories/
│       └── ServiceRepository.java
├── providers/
│   ├── PaymentProcessorProvider.java                 (interface)
│   └── impl/SimulatedPaymentProcessorProvider.java   (PC3 simulation)
└── exception/
    └── ErrorCode.java                                (MODIFIED: +4010..4013, 5002)

backend/src/main/resources/
└── db/changelog/
    ├── 015-01-create-services-table.sql
    ├── 015-02-insert-demo-services.sql
    └── db.changelog-master.xml                       (MODIFIED: +2 changesets)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/tracking/UpdateServiceStatusHandlerTests.java
└── queries/tracking/GetServiceTrackingQueryTests.java

# Frontend (after CU-09 and CU-01 in main)
frontend/src/
├── features/services/
│   ├── index.ts
│   ├── types/services.types.ts
│   ├── api/services.service.ts
│   ├── hooks/
│   │   ├── useServiceTracking.ts                     (refetchInterval: 5000 for clients)
│   │   └── useUpdateServiceStatus.ts                 (mutation with cache invalidation)
│   └── components/
│       ├── ServiceStatusBadge/(.tsx + .module.css)
│       ├── ServiceProgressBar/(.tsx + .module.css)
│       ├── ServiceContactInfo/(.tsx + .module.css)
│       └── ServiceActionButtons/(.tsx + .module.css)
├── pages/
│   ├── ClientServiceTrackingPage/ClientServiceTrackingPage.tsx
│   ├── ProviderServiceTrackingPage/ProviderServiceTrackingPage.tsx
│   └── CancelServicePlaceholderPage/CancelServicePlaceholderPage.tsx
└── routes/AppRoutes.tsx                              (MODIFIED: +/client/services/:id/tracking, +/service-provider/services/:id/tracking, +/cancel-service/:id)
```

## Sequencing and Dependencies

All tasks are owned by Jorge Paolo.

| Part | Depends on | When |
|------|------------|------|
| Entities, repository, handlers, listeners, controllers, unit tests | Nothing (repositories & providers mocked) | Now |
| Changesets `015-01` and `015-02` written | Nothing | Now |
| Applying changesets to DB | B-CU09 (`user_accounts`), B-CU01 (`service_requests`) | After both in `main` |
| Frontend implementation | B-CU09 (Router, SessionContext, http service) | After CU-09 in `main` |

External dependencies:
- **B-CU09**: `feature/CU-09-login` (account tables, auth tokens, session context).
- **B-CU01**: `feature/CU-01-publish-request` (`service_requests` table).
- **B-CU04**: `feature/CU-04-contratar-prestador` (creates service initially; bridged by demo changeset 015-02).

## Complexity Tracking

| Exception / Choice | Why needed | Simpler alternative rejected because |
|-------------------|------------|--------------------------------------|
| React Query polling (5 s) instead of WebSockets | RF-06 demands under 5 s update. React Query `refetchInterval` is robust, stateless, requires no new dependencies or socket infrastructure | WebSockets introduce high connection-management complexity and violate Principle VI ("Simple first") |
| Changeset `015-02` demo service insertion | Allows testing CU-05 end-to-end against database without waiting for full CU-04 contracting UI | Blocking CU-05 verification on CU-04 completion halts parallel work |
| Spring ApplicationEventPublisher for completion | Decouples status tracking from payments, commissions and receipts per `lineamientos-backend.md` section 8 | Coupling `UpdateServiceStatusHandler` directly to payment and receipt classes creates high technical debt and violates ArchUnit package boundaries |
| Placeholder route for cancellation | Provides functional continuity in UI without building full CU-15 scope | Omitting the button diverges from low-fi prototype; implementing full cancellation violates single-CU principle |
