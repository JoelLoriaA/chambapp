# Tasks: CU-05 — Track service status

**Input**: Design documents from `specs/015-track-service-status/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md)

**Owners**: Jorge Paolo — all tasks, backend, frontend and documents

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit.

---

## Blockers (external dependencies, not tasks of CU-05)

| Id | Dependency | Blocks |
|----|------------|--------|
| **B-CU09** | `feature/CU-09-login` merged into `main`: `user_accounts` table, login issuing tokens, `AppRoutes`, `RequireSession`, `RequireRole`, `SessionProvider`, Axios interceptors | Applying changesets to DB; all frontend tasks (T026–T040); end-to-end integration |
| **B-CU01** | `feature/CU-01-publish-request` merged into `main`: `service_requests` table, SOL-0217 published request | Applying changeset 015-01 (foreign key) and 015-02 (SOL-0217 reference) |

*Note: Backend unit tests and handler logic (T001–T025) have **no blockers**: repositories and external providers are mocked and entities are real.*

---

## Phase 1: Setup — Enums, Entity, Repository and DTOs (Jorge Paolo)

- [ ] T001 [Jorge Paolo] Add error codes to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java` under `// Service tracking & status 4010 - 4019`:
  - `INVALID_SERVICE_STATUS_TRANSITION(4010, "El estado no corresponde a la secuencia permitida")`
  - `SERVICE_NOT_FOUND(4011, "El servicio no existe o no tiene acceso a él")`
  - `SERVICE_ALREADY_COMPLETED(4012, "El servicio ya ha sido completado")`
  - `SERVICE_ALREADY_CANCELLED(4013, "El servicio ya ha sido cancelado")`
  - Under `// Pagos 5000 - 5999`: `PAYMENT_CHARGE_FAILED(5002, "El cobro del servicio ha fallado")`
- [ ] T002 [P] [Jorge Paolo] Create `cr.ac.ucr.chambapp.persistence.model.ServiceStatus.java` enum with values `CONFIRMED, ON_THE_WAY, IN_PROGRESS, COMPLETED, CANCELLED` and helper methods `nextAllowedStatus()` and `canTransitionTo(ServiceStatus target)`
- [ ] T003 [P] [Jorge Paolo] Create `cr.ac.ucr.chambapp.persistence.model.ServiceEntity.java` with `@Table(name = "services")`: UUID `id`, `@ManyToOne ServiceRequestEntity serviceRequest`, UUID `providerId`, BigDecimal `finalFee`, `@Enumerated(EnumType.STRING) ServiceStatus status`, timestamps `createdAt` and `updatedAt`, business methods `canAdvanceTo`, `advanceStatus`, `getAllowedNextStatus`, `isAssignedTo`, and getters
- [ ] T004 [P] [Jorge Paolo] Create `cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository.java` extending `JpaRepository<ServiceEntity, UUID>` with `findByIdAndProviderId(UUID, UUID)` and `findByServiceRequestId(UUID)`
- [ ] T005 [P] [Jorge Paolo] Create DTO records in `cr.ac.ucr.chambapp.api.request.UpdateServiceStatusRequest.java` (`ServiceStatus targetStatus`), `cr.ac.ucr.chambapp.api.responses.UpdateServiceStatusResponse.java` (`UUID id, String requestNumber, ServiceStatus previousStatus, ServiceStatus currentStatus, OffsetDateTime updatedAt`), and `ServiceTrackingResponse.java` (`UUID serviceId, UUID serviceRequestId, String requestNumber, String categoryName, String addressDetail, String cantonName, String provinceName, BigDecimal finalFee, String paymentMethod, ServiceStatus status, ServiceStatus allowedNextStatus, String clientName, String clientPhone, String providerName, String providerPhone, OffsetDateTime createdAt, OffsetDateTime updatedAt`)

---

## Phase 2: Database Changesets (Jorge Paolo)

- [ ] T006 [Jorge Paolo] Create `backend/src/main/resources/db/changelog/015-01-create-services-table.sql` with `CREATE TABLE services` and constraints `pk_services`, `fk_services_service_request_id`, `fk_services_provider_id`, `ck_services_final_fee`, `ck_services_status`, `uq_services_service_request_id`, and indexes on `provider_id` and `status`
- [ ] T007 [Jorge Paolo] Create `backend/src/main/resources/db/changelog/015-02-insert-demo-services.sql` with `context="demo"` seeding SOL-0217 in `CONFIRMED` status with Jorge Brenes Campos as provider and ₡30 000.00 final fee
- [ ] T008 [Jorge Paolo] Register changesets `015-01` and `015-02` in `backend/src/main/resources/db/changelog/db.changelog-master.xml`

---

## Phase 3: Domain Commands, Queries and Events (Jorge Paolo)

- [ ] T009 [P] [Jorge Paolo] Create `cr.ac.ucr.chambapp.handlers.commands.tracking.events.ServiceCompletedEvent.java` record (`UUID serviceId, UUID providerId, UUID clientId, BigDecimal finalFee, String paymentMethod, UUID reservationId`)
- [ ] T010 [P] [Jorge Paolo] Create event listener stubs in `cr.ac.ucr.chambapp.handlers.commands.tracking.events`:
  - `ChargeCompletedServiceListener.java`: listens to `ServiceCompletedEvent`; logs the charge event or delegates to CU-16 payment service
  - `RegisterCommissionCompletedServiceListener.java`: listens to `ServiceCompletedEvent`; logs platform commission recording (RF-14)
  - `GenerateReceiptCompletedServiceListener.java`: listens to `ServiceCompletedEvent`; logs receipt generation trigger (CU-13)
- [ ] T011 [US1, US2, US3, US4] [Jorge Paolo] Create `cr.ac.ucr.chambapp.handlers.commands.tracking.UpdateServiceStatusHandler.java` interface with `Command(UUID providerId, UUID serviceId, ServiceStatus targetStatus)` and sealed `Result` variants (`Updated`, `ServiceNotFound`, `InvalidStatusTransition`, `ServiceAlreadyCompleted`, `ServiceCancelled`)
- [ ] T012 [US1, US2, US3, US4] [Jorge Paolo] Implement `cr.ac.ucr.chambapp.handlers.commands.tracking.impl.UpdateServiceStatusHandlerImpl.java` (`@Component`, `@Transactional`): validates ownership, verifies valid sequential transition via `service.canAdvanceTo`, advances state, dispatches `ServiceCompletedEvent` on `COMPLETED`, saves entity, and returns appropriate `Result`
- [ ] T013 [US1, US2, US5] [Jorge Paolo] Create `cr.ac.ucr.chambapp.handlers.queries.tracking.GetServiceTrackingQuery.java` interface with `Query(UUID userId, UUID serviceId)` and sealed `Result` variants (`Found`, `ServiceNotFound`)
- [ ] T014 [US1, US2, US5] [Jorge Paolo] Implement `cr.ac.ucr.chambapp.handlers.queries.tracking.impl.GetServiceTrackingQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`): finds service, verifies that `userId` matches either provider or client, retrieves mutual unmasked contact info, maps to `Found`

---

## Phase 4: API Controllers & Security (Jorge Paolo)

- [ ] T015 [US1, US2, US3, US4] [Jorge Paolo] Create `cr.ac.ucr.chambapp.api.controllers.UpdateServiceStatusController.java`:
  - `@RestController`, `@RequestMapping("/api/private/service-provider/services")`
  - `PATCH /{id}/status`: obtains provider session, calls `UpdateServiceStatusHandler.handle(...)`, exhaustively maps `Result` to HTTP 200 or 400 with `ErrorResponse`
- [ ] T016 [US1, US5] [Jorge Paolo] Create `cr.ac.ucr.chambapp.api.controllers.ProviderServiceTrackingController.java`:
  - `@RestController`, `@RequestMapping("/api/private/service-provider/services")`
  - `GET /{id}/tracking`: calls `GetServiceTrackingQuery.query(...)`, returns `ServiceTrackingResponse` or 400 with `SERVICE_NOT_FOUND`
- [ ] T017 [US2, US5] [Jorge Paolo] Create `cr.ac.ucr.chambapp.api.controllers.ClientServiceTrackingController.java`:
  - `@RestController`, `@RequestMapping("/api/private/client/services")`
  - `GET /{id}/tracking`: calls `GetServiceTrackingQuery.query(...)`, returns `ServiceTrackingResponse` or 400 with `SERVICE_NOT_FOUND`

---

## Phase 5: Backend Unit Tests (Jorge Paolo)

- [ ] T018 [US1] [Jorge Paolo] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/tracking/UpdateServiceStatusHandlerTests.java`:
  - Test Scenario 1: Confirmado → En camino updates status and returns `Updated`
  - Test Scenario 2: En camino → En ejecución updates status and returns `Updated`
- [ ] T019 [US3] [Jorge Paolo] Add Scenario 3 tests to `UpdateServiceStatusHandlerTests.java`:
  - En ejecución → Completado updates status, dispatches `ServiceCompletedEvent`, and returns `Updated`
- [ ] T020 [US4] [Jorge Paolo] Add FA-01 tests to `UpdateServiceStatusHandlerTests.java`:
  - Attempting Confirmado → Completado returns `InvalidStatusTransition` with next allowed = `ON_THE_WAY`
  - Attempting En camino → Completado returns `InvalidStatusTransition` with next allowed = `IN_PROGRESS`
  - Attempting transition on already `COMPLETED` service returns `ServiceAlreadyCompleted`
  - Attempting transition on non-owned service returns `ServiceNotFound`
- [ ] T021 [US1, US2, US5] [Jorge Paolo] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/queries/tracking/GetServiceTrackingQueryTests.java`:
  - Provider can query assigned service tracking and sees client contact info
  - Client can query their contracted service tracking and sees provider contact info
  - Third-party user cannot query service tracking (`ServiceNotFound`)

---

## Phase 6: Backend Verification (Jorge Paolo)

- [ ] T022 [Jorge Paolo] Run `.\gradlew.bat build` from `backend/`: ensure all unit tests, Checkstyle, and ArchUnit tests pass with zero warnings and zero errors

---

## Phase 7: Frontend Types, API Client and Hooks (Jorge Paolo) — **BLOCKED: B-CU09**

- [ ] T023 [P] [Jorge Paolo] Create `frontend/src/features/services/types/services.types.ts`:
  - `ServiceStatus` (`'CONFIRMED' | 'ON_THE_WAY' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'`)
  - `ServiceTrackingResponse`, `UpdateServiceStatusRequest`, `UpdateServiceStatusResponse`
- [ ] T024 [P] [Jorge Paolo] Create `frontend/src/features/services/api/services.service.ts`:
  - `fetchClientServiceTracking(serviceId: string): Promise<ServiceTrackingResponse>`
  - `fetchProviderServiceTracking(serviceId: string): Promise<ServiceTrackingResponse>`
  - `updateServiceStatus(serviceId: string, targetStatus: ServiceStatus): Promise<UpdateServiceStatusResponse>`
- [ ] T025 [US2] [Jorge Paolo] Create `frontend/src/features/services/hooks/useServiceTracking.ts`:
  - Wraps `useQuery(['services', serviceId, 'tracking'])`
  - Sets `refetchInterval: role === 'CLIENT' ? 5000 : false` to ensure client updates within 5s (RF-06)
- [ ] T026 [US1] [Jorge Paolo] Create `frontend/src/features/services/hooks/useUpdateServiceStatus.ts`:
  - Wraps `useMutation`
  - On success, invalidates `['services', serviceId, 'tracking']` for instant UI update

---

## Phase 8: Frontend Components and Pages (Jorge Paolo) — **BLOCKED: B-CU09**

- [ ] T027 [P] [Jorge Paolo] Create `frontend/src/features/services/components/ServiceStatusBadge/ServiceStatusBadge.tsx` and `.module.css`:
  - Displays localized text ("Confirmado", "En camino", "En ejecución", "Completado", "Cancelado") with status badge styling
- [ ] T028 [P] [Jorge Paolo] Create `frontend/src/features/services/components/ServiceProgressBar/ServiceProgressBar.tsx` and `.module.css`:
  - Visual timeline showing progress across "Confirmado", "En camino", "En ejecución" and "Completado"
- [ ] T029 [P] [US5] [Jorge Paolo] Create `frontend/src/features/services/components/ServiceContactInfo/ServiceContactInfo.tsx` and `.module.css`:
  - Displays client phone and exact address (for provider view) or provider name and phone (for client view)
- [ ] T030 [US1, US5] [Jorge Paolo] Create `frontend/src/features/services/components/ServiceActionButtons/ServiceActionButtons.tsx` and `.module.css`:
  - Action button for Provider to advance to `allowedNextStatus`
  - "Cancelar servicio" button that navigates to `/cancel-service/:id`
  - Error alert for invalid transitions
- [ ] T031 [Jorge Paolo] Export feature components and hooks in `frontend/src/features/services/index.ts`
- [ ] T032 [US5] [Jorge Paolo] Create placeholder page `frontend/src/pages/CancelServicePlaceholderPage/CancelServicePlaceholderPage.tsx`:
  - Displays "Funcionalidad en desarrollo (CU-15)" and a button to return to tracking
- [ ] T033 [US2, US5] [Jorge Paolo] Create `frontend/src/pages/ClientServiceTrackingPage/ClientServiceTrackingPage.tsx`:
  - Container page for client: displays service summary, `ServiceProgressBar`, `ServiceStatusBadge`, `ServiceContactInfo`, real-time in-app notification banner via `useNotificaciones`, "Cancelar servicio" button, and rating link when status is `COMPLETED`
- [ ] T034 [US1, US5] [Jorge Paolo] Create `frontend/src/pages/ProviderServiceTrackingPage/ProviderServiceTrackingPage.tsx`:
  - Container page for provider: displays service details, `ServiceProgressBar`, `ServiceContactInfo`, and `ServiceActionButtons`
- [ ] T035 [Jorge Paolo] Register routes in `frontend/src/routes/AppRoutes.tsx`:
  - `/client/services/:id/tracking` protected by `RequireRole(CLIENT)`
  - `/service-provider/services/:id/tracking` protected by `RequireRole(SERVICE_PROVIDER)`
  - `/cancel-service/:id` protected by `RequireSession`

---

## Phase 9: Frontend Verification & Quality Gates (Jorge Paolo) — **BLOCKED: B-CU09**

- [ ] T036 [Jorge Paolo] Run `npm run build` and `npm run lint` from `frontend/`: ensure strict TypeScript compliance, zero linter errors, and clean imports

---

## Phase 10: Manual End-to-End Verification (Jorge Paolo) — **BLOCKED: B-CU09, B-CU01**

- [ ] T037 [US1] [Jorge Paolo] Test Scenario 1 in browser: Provider Jorge Brenes registers "En camino"; verify Andrea sees "En camino" in under 5s
- [ ] T038 [US2] [Jorge Paolo] Test Scenario 2 in browser: Provider Jorge Brenes registers "En ejecución"; verify Andrea sees "En ejecución" in under 5s
- [ ] T039 [US3] [Jorge Paolo] Test Scenario 3 in browser: Provider registers "Completado"; verify completion and rating button enabled for Andrea
- [ ] T040 [US4] [Jorge Paolo] Test Scenario 4 in browser: Out-of-sequence attempt is rejected with next allowed status alert, without changing state
- [ ] T041 [US5] [Jorge Paolo] Test Scenario 5 in browser: Contact details are visible and "Cancelar servicio" button navigates to placeholder page

---

## Phase 11: Documentation and PR Finalization (Jorge Paolo)

- [ ] T042 [Jorge Paolo] Update `docs/08-resultados-de-pruebas/resultados-pruebas.md` with execution results of the 4 scenarios of `CU-05.feature`
- [ ] T043 [Jorge Paolo] Verify that all 5 resolved questions and design decisions are referenced and complete in `spec.md`, `plan.md`, `data-model.md`, and `checklists/requirements.md`

---

## Dependencies & Execution Flow

```
Phase 1 Setup (T001–T005)
  ├─ Phase 2 Changesets (T006–T008)
  ├─ Phase 3 Domain & Handlers (T009–T014)
  │    └─ Phase 4 Controllers (T015–T017)
  │         └─ Phase 5 Unit Tests (T018–T021)
  └─ Phase 6 Gradle Build (T022) [PASSES INDEPENDENTLY]

[WAIT FOR B-CU09 / B-CU01]
  └─ Phase 7 Frontend API & Hooks (T023–T026)
       └─ Phase 8 Components & Pages (T027–T035)
            └─ Phase 9 Frontend Lint & Build (T036)
                 └─ Phase 10 E2E Verification (T037–T041)
                      └─ Phase 11 Docs (T042–T043)
```
