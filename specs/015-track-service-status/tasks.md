# Tasks: CU-05 — Track service status

**Input**: Design documents from `specs/015-track-service-status/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md) · [CU-04 data-model](../014-hire-provider/data-model.md)

**Owners**: Jorge Paolo — all tasks, backend, frontend and documents

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit.

**Reuse rule**: `services`, `ServiceEntity`, `ServiceRepository`, `ServiceStatus` and the demo data already exist from CU-04. Modify them as the tasks say; do not create a second version of any of them and do not edit applied changesets `014-*`.

---

## Blockers (external dependencies, not tasks of CU-05)

| Id | Dependency | Blocks |
|----|------------|--------|
| **B-CU04-FE** | The CU-04 frontend (`features/service-hiring` and the client / provider service lists) merged into `main`: tracking is opened from those lists, and the shared `ServiceStatus` type is defined there or here | Frontend tasks T023–T036 and manual verification T037–T041 |

Resolved since the first draft: **B-CU09** (login, session, `http.service`, `RequireSession` are in the branch) and **B-CU01** backend (`service_requests`). **B-CU04** backend is in the branch.
Backend tasks T001–T022 have **no blockers**: repositories are mocked in tests and entities are real.

---

## Phase 1: Setup — Enum, Entities, Repositories and DTOs (Jorge Paolo)

- [X] T001 [Jorge Paolo] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`, in a new block `// Service tracking 4010 - 4019` after the CU-04 block, keeping `;` only after the last constant:
  - `INVALID_SERVICE_STATUS_TRANSITION(4010, "El estado no corresponde a la secuencia permitida")`
  - `SERVICE_NOT_FOUND(4011, "El servicio no existe o no tiene acceso a él")`
  - `SERVICE_ALREADY_COMPLETED(4012, "El servicio ya ha sido completado")`
  - `SERVICE_ALREADY_CANCELLED(4013, "El servicio ya ha sido cancelado")`
  - `REQUIRED_FIELDS (1002)` is reused. Do **not** add `PAYMENT_CHARGE_FAILED`; 5002 belongs to CU-04.
- [X] T002 [P] [Jorge Paolo] **Modify** `persistence/model/ServiceStatus.java` (today `CONFIRMED`): add `ON_THE_WAY, IN_PROGRESS, COMPLETED, CANCELLED` and `nextAllowedStatus()` (null for `COMPLETED` and `CANCELLED`)
- [X] T003 [P] [Jorge Paolo] **Modify** `persistence/model/ServiceEntity.java`: add `advanceTo(ServiceStatus)`, `getUpdatedAt()`, `isProvidedBy(UUID)` and `isOwnedBy(UUID)`. Keep every existing field, constructor and getter as CU-04 wrote them
- [X] T004 [P] [Jorge Paolo] Create `persistence/model/ServiceStatusHistoryEntity.java` (`@Table(name = "service_status_history")`; fields, protected no-arg constructor and public constructor `(service, fromStatus, toStatus, changedBy)` as in `data-model.md`; `@PrePersist` / `@PreUpdate` timestamps; getters only) — depends on T002
- [X] T005 [Jorge Paolo] In `persistence/repositories/ServiceRepository.java` add only `@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<ServiceEntity> findWithLockById(UUID id);` (existing list methods untouched); create `ServiceStatusHistoryRepository.java` with `findAllByServiceIdOrderByCreatedAtAsc(UUID)`; no `@Repository` — depends on T003, T004
- [X] T006 [P] [Jorge Paolo] Create the DTO records: `api/request/UpdateServiceStatusRequest.java` (`String targetStatus`, no annotations); in `api/responses/`: `UpdateServiceStatusResponse(UUID id, String requestNumber, String previousStatus, String currentStatus, OffsetDateTime updatedAt)` and `ServiceTrackingResponse(UUID id, String requestNumber, String categoryName, String provinceName, String cantonName, BigDecimal finalFee, String status, String allowedNextStatus, String clientEmail, String providerEmail, String addressDetail, OffsetDateTime createdAt, OffsetDateTime updatedAt)`

---

## Phase 2: Database Changesets (Jorge Paolo)

- [X] T007 [Jorge Paolo] Create `backend/src/main/resources/db/changelog/015-01-extend-service-status-check.sql`: drop `ck_services_status` and re-add it with the five states, exactly as in `data-model.md` (do not edit `014-02`)
- [X] T008 [Jorge Paolo] Create `015-02-create-service-status-history-table.sql` with the DDL of `data-model.md` (table, `pk_`, `uq_service_status_history_service_id_to_status`, two foreign keys, three `CHECK` constraints, `idx_service_status_history_changed_by`)
- [X] T009 [Jorge Paolo] Register `015-01` and `015-02` in `db.changelog-master.xml` after `014-04`, `author="jloria"` like the others (no `context`; there is no demo changeset in CU-05) — depends on T007, T008
- [X] T010 [Jorge Paolo] Verify the database builds from scratch with all changesets (`docker compose` + application start), and that hiring Jorge with CU-04 followed by an `UPDATE` to each state is accepted by `ck_services_status` **Result (2026-11-22):** database built from scratch, 15 changesets run, 0 previously run; all states accepted through the UI flow.
  - Partial (2026-11-21): 015-01 and 015-02 applied over the existing local database (no reset), schema checked with `\d` and `pg_get_constraintdef`, and the CU-04 demo service advanced to `COMPLETED` through the API. **Not** yet verified from an empty database.

---

## Phase 3: Domain Commands, Queries and Events (Jorge Paolo)

- [X] T011 [P] [Jorge Paolo] Create `handlers/commands/services/events/ServiceCompletedEvent.java` record (`UUID serviceId, UUID requestId, UUID clientId, UUID providerId, BigDecimal finalFee`)
- [X] T012 [P] [Jorge Paolo] Create log-only listeners in `handlers/commands/services/events/`: `RegisterCommissionCompletedServiceListener.java` (RF-14) and `GenerateReceiptCompletedServiceListener.java` (CU-13), both `@EventListener` on `ServiceCompletedEvent`. They only log; what they stand for is deferred (commission: `@diferido-CU-16 @diferido-RF-14`; receipt: `@diferido-CU-13`, same tags as the `.feature`) and no test asserts a commission or a receipt. No card-charge listener (`@diferido-CU-16`)
- [X] T013 [US1, US2, US3, US4] [Jorge Paolo] Create `handlers/commands/services/UpdateServiceStatusHandler.java` with `Command(UUID providerId, UUID serviceId, String targetStatus)` (status as `String` outside `impl`, see `data-model.md`) and sealed `Result` (`Updated`, `MissingField`, `ServiceNotFound`, `InvalidStatusTransition`, `ServiceAlreadyCompleted`, `ServiceCancelled`)
- [X] T014 [US1, US2, US3, US4] [Jorge Paolo] Implement `handlers/commands/services/impl/UpdateServiceStatusHandlerImpl.java` (`@Component`, `@Transactional`): order and rules exactly as in `data-model.md` (missing target, `findWithLockById` + `isProvidedBy`, completed / cancelled, sequence check, then `advanceTo`, save the `ServiceStatusHistoryEntity` and publish `ServiceCompletedEvent` on `COMPLETED`); a rejected call writes no history and publishes nothing
- [X] T015 [US1, US2, US5] [Jorge Paolo] Create `handlers/queries/services/GetServiceTrackingQuery.java` with `Query(UUID accountId, UUID serviceId)`, sealed `Result` (`Found`, `ServiceNotFound`) and `ServiceTrackingDetails`
- [X] T016 [US1, US2, US5] [Jorge Paolo] Implement `handlers/queries/services/impl/GetServiceTrackingQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`): find the service, accept only `provider_id` or `client_id`, read the e-mails with `UserAccountRepository.findAllById`, fill `clientEmail` and `addressDetail` only for the provider, `providerEmail` always; return `ServiceNotFound` for strangers

---

## Phase 4: API Controllers (Jorge Paolo)

- [X] T017 [US1, US2, US3, US4] [Jorge Paolo] Create `api/controllers/UpdateServiceStatusController.java`: `@RequestMapping("/api/private/service-provider/services")`, `PATCH /{id}/status`; account id from `SessionContextHolder.getSession().id()`; map every `Result` exhaustively to `200` or `400` with `ErrorResponse` per the table in `data-model.md` (4010 carries `allowedNextStatus` in `params`; `MissingField` uses `REQUIRED_FIELDS`)
- [X] T018 [US1, US5] [Jorge Paolo] Create `api/controllers/ProviderServiceTrackingQueriesController.java`: `GET /api/private/service-provider/services/{id}/tracking` → `ServiceTrackingResponse` or `400` 4011
- [X] T019 [US2, US5] [Jorge Paolo] Create `api/controllers/ClientServiceTrackingQueriesController.java`: `GET /api/private/client/services/{id}/tracking` → `ServiceTrackingResponse` or `400` 4011. Existing CU-04 controllers are not edited

---

## Phase 5: Backend Unit Tests (Jorge Paolo)

- [X] T020 [US1, US2] [Jorge Paolo] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/services/UpdateServiceStatusHandlerTests.java`:
  - Confirmado → En camino and En camino → En ejecución return `Updated`, change the status and save one history row with the previous status, the new status and `changedBy = providerId`
- [X] T021 [US3] [Jorge Paolo] Add to the same file: En ejecución → Completado returns `Updated`, publishes exactly one `ServiceCompletedEvent` and saves the history row; the other transitions publish nothing
- [X] T022 [US4] [Jorge Paolo] Add FA-01 tests to the same file (each also verifies that nothing is saved to history and nothing is published):
  - Confirmado → Completado returns `InvalidStatusTransition` with allowed next = `ON_THE_WAY`
  - En camino → Completado returns `InvalidStatusTransition` with allowed next = `IN_PROGRESS`
  - Reverse transition (En camino → Confirmado) returns `InvalidStatusTransition`
  - `COMPLETED` service returns `ServiceAlreadyCompleted`; `CANCELLED` service returns `ServiceCancelled`
  - Service of another provider, and unknown id, return `ServiceNotFound`
  - Null `targetStatus` returns `MissingField("targetStatus")`
- [X] T023 [US1, US2, US5] [Jorge Paolo] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/queries/services/GetServiceTrackingQueryTests.java`:
  - Provider sees the client e-mail and the exact address
  - Client sees the provider e-mail and no `clientEmail` / `addressDetail`
  - Third-party account and unknown id get `ServiceNotFound`
  - `allowedNextStatus` is the next state, and null when `COMPLETED`

---

## Phase 6: Backend Verification (Jorge Paolo)

- [X] T024 [Jorge Paolo] Run `.\gradlew.bat build` from `backend/`: all tests, Checkstyle and ArchUnit pass with zero warnings and zero errors. Re-run the existing CU-04 tests (`HireProviderHandlerTests`, `GetClientServicesQueryTests`, `GetProviderServicesQueryTests`) to confirm the enum and entity changes did not break them

---

## Phase 7: Frontend Types, API Client and Hooks (Jorge Paolo) — **BLOCKED: B-CU04-FE**

- [X] T025 [P] [Jorge Paolo] Create `frontend/src/features/services/types/services.types.ts` with `ServiceStatus` (five values), `ServiceTracking`, `UpdateServiceStatusRequest`, `UpdateServiceStatusResponse`. If `features/service-hiring` already declares `ServiceStatus = 'CONFIRMED'`, move it here (or import it) so there is a single definition
- [X] T026 [P] [Jorge Paolo] Create `frontend/src/features/services/api/services.service.ts` with `fetchClientServiceTracking(id)`, `fetchProviderServiceTracking(id)` and `updateServiceStatus(id, targetStatus)`, using the shared `http.service`
- [X] T027 [US2] [Jorge Paolo] Create `frontend/src/features/services/hooks/useServiceTracking.ts`: `useQuery(['services', id, 'tracking'])` with `refetchInterval: 5000` for the client (RF-06; 10 s limit)
- [X] T028 [US1] [Jorge Paolo] Create `frontend/src/features/services/hooks/useUpdateServiceStatus.ts`: `useMutation` that invalidates `['services', id, 'tracking']` and the provider's service list from CU-04 on success

---

## Phase 8: Frontend Components and Pages (Jorge Paolo) — **BLOCKED: B-CU04-FE**

- [X] T029 [P] [Jorge Paolo] Create `components/ServiceStatusBadge/ServiceStatusBadge.tsx` and `.module.css` ("Confirmado", "En camino", "En ejecución", "Completado", "Cancelado")
- [X] T030 [P] [Jorge Paolo] Create `components/ServiceProgressBar/ServiceProgressBar.tsx` and `.module.css` (timeline of the four steps)
- [X] T031 [P] [US5] [Jorge Paolo] Create `components/ServiceContactInfo/ServiceContactInfo.tsx` and `.module.css`: provider view shows the client e-mail and exact address; client view shows the provider e-mail. No phone or name fields
- [X] T032 [US1, US5] [Jorge Paolo] Create `components/ServiceActionButtons/ServiceActionButtons.tsx` and `.module.css`: provider button to advance to `allowedNextStatus`, "Cancelar servicio" to `/cancel-service/:id`, error alert showing the allowed next status on 4010
- [X] T033 [Jorge Paolo] Export components and hooks in `frontend/src/features/services/index.ts`
- [X] T034 [US5] [Jorge Paolo] Create `pages/CancelServicePlaceholderPage/CancelServicePlaceholderPage.tsx` ("Funcionalidad en desarrollo (CU-15)" and a button back to tracking)
- [X] T035 [US2, US5] [Jorge Paolo] Create `pages/ClientServiceTrackingPage/ClientServiceTrackingPage.tsx`: summary, `ServiceProgressBar`, `ServiceStatusBadge`, `ServiceContactInfo`, a notice through `useNotificaciones` when the polled status changes, "Cancelar servicio", and the rating entry point only when `COMPLETED` (the rating itself is CU-06)
- [X] T036 [US1, US5] [Jorge Paolo] Create `pages/ProviderServiceTrackingPage/ProviderServiceTrackingPage.tsx` (details, progress bar, contact info, `ServiceActionButtons`) and register in `routes/AppRoutes.tsx`: `/client/services/:id/tracking`, `/service-provider/services/:id/tracking` and `/cancel-service/:id`. Use the role guard CU-04's frontend uses; today only `RequireSession` and `roleHomeRoutes` exist, so do not assume a `RequireRole` component: reuse or extend what is in `main`. Link each tracking page from the corresponding CU-04 service list

---

## Phase 9: Frontend Verification & Quality Gates (Jorge Paolo) — **BLOCKED: B-CU04-FE**

- [X] T037 [Jorge Paolo] Run `npm run build` and `npm run lint` from `frontend/`: strict TypeScript, zero lint errors

---

## Phase 10: Manual End-to-End Verification (Jorge Paolo) — **BLOCKED: B-CU04-FE**

Data: start from the CU-04 demo (`014-04`): sign in as Andrea, hire Jorge's reply (creates the `CONFIRMED` service). The request number comes from the sequence and may not be `SOL-0217`.

- [X] T038 [US1] Scenario 1: Jorge registers "En camino"; Andrea sees it within 10 s with the in-app notice; one history row exists with Jorge as author **Result (2026-11-22):** passed in the browser; history rows authored by Jorge.
- [X] T039 [US2] Scenario 2: Jorge registers "En ejecución"; same checks **Result (2026-11-22):** passed in the browser; history rows authored by Jorge.
- [X] T040 [US3] Scenario 3 (cash): Jorge registers "Completado"; both see it, `ServiceCompletedEvent` appears in the log through both stub listeners, three history rows exist. Not verified, deferred with the `.feature` tags: the commission (`@diferido-CU-16 @diferido-RF-14`), the receipt (`@diferido-CU-13`) and the card charge (`@diferido-CU-16`) **Result (2026-11-22):** passed; 3 history rows; ServiceCompletedEvent logged by both stub listeners (CU-13 and RF-14 deferred).
- [X] T041 [US4] Scenario 4 (FA-01): from "Confirmado" the API call to "Completado" returns 4010 with `ON_THE_WAY`; the state, the history and Andrea's notices do not change. A stranger account gets 4011 on both tracking endpoints **Result (2026-11-22):** partial in the UI: 4012 from a stale window and 4011 after a database reset; 4010 from Confirmado covered by the backend e2e test. Finding: on 4011 the page kept showing cached data and polling (fixed in this change).
- [X] T042 [US5] Contact data matches CU-04's lists and "Cancelar servicio" navigates to the placeholder **Result (2026-11-22):** passed; "Cancelar servicio" opens the CU-15 placeholder and "Volver al seguimiento" returns.

---

## Phase 11: Documentation and PR Finalization (Jorge Paolo)

- [ ] T043 [Jorge Paolo] Registrar resultados para el documento de cierre: ejecución de los escenarios del `.feature` y qué quedó diferido, con las etiquetas del `.feature`: cobro con tarjeta y liberación de ₡15 000 (`@diferido-CU-16`), comisión de ₡4 500 (`@diferido-CU-16 @diferido-RF-14`) y comprobante (`@diferido-CU-13`). Sin ruta ni archivo nuevo en `docs/`
- [ ] T044 [Jorge Paolo] Add to `docs/05-diseno/lineamientos-base-de-datos.md` / the ER model (issue #56) the new table `service_status_history` and its constraints, as row 19 of #49 requires ("each constraint appears in the ER model, the guidelines and the changeset"); coordinate with whoever owns #49 so the table is not documented twice
- [X] T045 [Jorge Paolo] `checklists/requirements.md` updated to the revised spec (10-second limit, contact data as in CU-04, reuse of `services`, history table). Still to do at the end: verify every decision of the spec appears in `plan.md` and `data-model.md`

---

## Dependencies & Execution Flow

```
Phase 1 Setup (T001–T006)
  ├─ Phase 2 Changesets (T007–T010)
  ├─ Phase 3 Domain & Handlers (T011–T016)
  │    └─ Phase 4 Controllers (T017–T019)
  │         └─ Phase 5 Unit Tests (T020–T023)
  └─ Phase 6 Gradle Build (T024)

[WAIT FOR B-CU04-FE]
  └─ Phase 7 Frontend API & Hooks (T025–T028)
       └─ Phase 8 Components & Pages (T029–T036)
            └─ Phase 9 Frontend Lint & Build (T037)
                 └─ Phase 10 E2E Verification (T038–T042)
                      └─ Phase 11 Docs (T043–T045)
```
