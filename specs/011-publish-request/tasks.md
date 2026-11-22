# Tasks: CU-01 — Publish service request

**Input**: Design documents from `specs/011-publish-request/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md)

**Owners**: Joel — all tasks, backend, frontend and documents

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit.

## Blockers (external dependencies, not tasks of CU-01)

| Id | Dependency | Blocks |
|----|------------|--------|
| **B-CU09** | `feature/CU-09-login` merged into `main`: `user_accounts` table, login that issues a `CLIENT` token, `doPost`, `AppRoutes`, `RequireSession`, `RequireRole`, `SessionProvider`, token interceptor | **All frontend tasks (T038–T056)**; applying changesets 011-02 and 011-04; the end-to-end test T035 |
| **B-36** | Issue #36 (Paolo) merged into `main`: schema renamed to `service_categories` | Applying changeset 011-02 (foreign key); the end-to-end test T035 |

Backend code, unit tests and documents (T001–T006, T013–T034, T036–T037, T057–T058) have **no blockers**: repositories are mocked and entities are real.

---

## Phase 1: Setup — shared backend pieces (Joel)

- [X] T001 [Joel] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`, under `// Service requests 4000 - 4999`: `SERVICE_CATEGORY_UNAVAILABLE(4001, "La categoría elegida no está disponible")`, `INVALID_LOCATION(4002, "La ubicación elegida no es válida")`, `ADDRESS_TOO_LONG(4003, "El detalle de la dirección no puede tener más de 200 caracteres")`, `DESCRIPTION_TOO_LONG(4004, "La descripción no puede tener más de 500 caracteres")`, `SERVICE_REQUEST_NOT_FOUND(4005, "La solicitud no existe")`, `SERVICE_REQUEST_NOT_CANCELLABLE(4006, "Solo se puede cancelar una solicitud pendiente")`; `REQUIRED_FIELDS (1002)` is reused (CU-09 and CU-11 also edit this file: resolve the textual conflict when merging)
- [X] T002 [P] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/RequestStatus.java` (`PENDING, CANCELLED`) and `PaymentMethod.java` (`CASH`) as plain enums
- [X] T003 [P] [Joel] Add `List<ServiceCategoryEntity> findAllByActiveTrueOrderByNameAsc();` to `backend/src/main/java/cr/ac/ucr/chambapp/persistence/repositories/ServiceCategoryRepository.java` (CU-11 also adds methods to this file: keep both)
- [X] T004 [P] [Joel] Create `persistence/model/ProvinceEntity.java` (`@Table(name = "provinces")`: UUID `id`, `String name`, getters only, protected no-arg constructor) and `persistence/model/CantonEntity.java` (`@Table(name = "cantons")`: UUID `id`, `String name`, `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "province_id") ProvinceEntity province`, getters only), plus `persistence/repositories/ProvinceRepository.java` (`List<ProvinceEntity> findAllByOrderByNameAsc();`) and `CantonRepository.java` (`List<CantonEntity> findAllByOrderByNameAsc();`); no `@Repository` annotation
- [X] T005 [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/ServiceRequestEntity.java` exactly as in `data-model.md` (`@Table(name = "service_requests")`; `clientId` as a plain `UUID` column; `@ManyToOne(fetch = LAZY)` to `ServiceCategoryEntity` (`category_id`) and `CantonEntity` (`canton_id`); `@Enumerated(EnumType.STRING)` `PaymentMethod` and `RequestStatus`; `OffsetDateTime createdAt/updatedAt` with `@PrePersist`/`@PreUpdate`; protected no-arg constructor; public constructor `(String requestNumber, UUID clientId, ServiceCategoryEntity category, CantonEntity canton, String addressDetail, String description)` that sets `paymentMethod = CASH`, `status = PENDING` and copies `minFee`, `maxFee`, `commissionPercentage` from the category; methods `cancel()`, `isPending()`, `isOwnedBy(UUID)`; getters), and `persistence/repositories/ServiceRequestRepository.java` with `findAllByClientIdOrderByCreatedAtDesc(UUID)`, `Optional<ServiceRequestEntity> findByIdAndClientId(UUID, UUID)` and `@Query(value = "SELECT nextval('service_request_number_seq')", nativeQuery = true) long nextRequestNumber();` — depends on T002, T004
- [X] T006 [P] [Joel] Create the DTO records: `api/request/CreateServiceRequestRequest.java` (`UUID categoryId, UUID cantonId, String addressDetail, String description`, no annotations) and in `api/responses/`: `ServiceRequestResponse` (`UUID id, String requestNumber, String categoryName, String provinceName, String cantonName, String addressDetail, String description, String status, BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt`), `ClientServiceCategoryResponse(UUID id, String name, BigDecimal minFee, BigDecimal maxFee)`, `ProvinceResponse(UUID id, String name, List<CantonResponse> cantons)`, `CantonResponse(UUID id, String name)`

---

## Phase 2: Changesets (Joel) — written now, **applied after B-CU09 and B-36**

- [X] T007 [P] [Joel] Create `backend/src/main/resources/db/changelog/011-01-create-locations-tables.sql` with the exact DDL of `data-model.md` (`provinces`, `cantons`, constraints `pk_provinces`, `uq_provinces_name`, `pk_cantons`, `fk_cantons_province_id`, `uq_cantons_province_id_name`, index `idx_cantons_province_id`)
- [X] T008 [P] [Joel] Create `011-02-create-service-requests-table.sql` with the exact DDL of `data-model.md` (sequence `service_request_number_seq`; table `service_requests` with `address_detail VARCHAR(200) NOT NULL`, `description VARCHAR(500) NOT NULL`, `payment_method VARCHAR(20) NOT NULL`, `status VARCHAR(20) NOT NULL`, the three fee columns copied from the category, foreign keys to `user_accounts`, `service_categories` and `cantons`, the four `CHECK` constraints and the two indexes)
- [X] T009 [Joel] Create `011-03-insert-provinces-and-cantons.sql`: the 7 provinces (San José, Alajuela, Cartago, Heredia, Guanacaste, Puntarenas, Limón) and all 84 official cantons (San José 20, Alajuela 16, Cartago 8, Heredia 10, Guanacaste 11, Puntarenas 13, Limón 6), each canton inserted with `(SELECT id FROM provinces WHERE name = '…')`; check the names against the official division and keep accents (for example `San José`, `Limón`); depends on T007
- [X] T010 [Joel] Create `011-04-insert-demo-client.sql` inserting into `user_accounts (email, password_hash, role)` the client `andrea.chaves@correo.cr` with role `CLIENT` and a BCrypt hash of a demo password: generate the hash with a temporary `@Test` that calls `new BCryptPasswordEncoder().encode(<demo password>)`, copy it, **delete the test**, and put the demo password only in the PR description, never in the file
- [X] T011 [Joel] Add four `<changeSet>` entries (author `jloria`, ids `011-01`, `011-02`, `011-03`, `011-04`, each with its `sqlFile` path under `db/changelog/`, the last one with `context="demo"`) to `backend/src/main/resources/db/changelog/db.changelog-master.xml`, after CU-09's changesets 4 and 5 once they are in `main` — depends on T007–T010
- [X] T012 [P] [Joel] In `backend/src/main/resources/application.yml` add `contexts: ${LIQUIBASE_CONTEXTS:default,demo}` under `spring.liquibase`, and a commented `# LIQUIBASE_CONTEXTS=default` line in `.env.example` (production omits the demo client)

---

## Phase 3: US1 — Backend: publish a request in cash (P1) 🎯 MVP (Joel)

**Goal**: the Client lists active categories with their ranges, the provinces with their cantons, and publishes a request that is saved `PENDING` with cash payment.

**Independent test**: the handler and query tests pass; against a running backend, a request of "Flete" in Turrialba is saved and returned (after B-36 and B-CU09).

- [X] T013 [US1] [Joel] Create `handlers/queries/categories/GetActiveServiceCategoriesQuery.java` (`Result query();` with `sealed interface Result { record Found(List<ActiveCategory> categories) }` and `record ActiveCategory(UUID id, String name, BigDecimal minFee, BigDecimal maxFee)`)
- [X] T014 [US1] [Joel] Create `handlers/queries/categories/impl/GetActiveServiceCategoriesQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`, uses `findAllByActiveTrueOrderByNameAsc()`, converts inside `query`) — depends on T003, T013
- [X] T015 [US1] [Joel] Create `api/controllers/ClientServiceCategoryQueriesController.java`: `@RequestMapping("/api/private/client/service-categories")`, one `@GetMapping`, exhaustive `switch`, `200` with `List<ClientServiceCategoryResponse>`; imports nothing from `persistence` — depends on T006, T014
- [X] T016 [US1] [Joel] Create `tests/handlers/queries/categories/GetActiveServiceCategoriesQueryTests.java` (mock only `ServiceCategoryRepository`, real entities): `returnsOnlyWhatTheRepositoryReturnsInOrder` with name and fee range mapped, and `returnsEmptyListWhenThereAreNoActiveCategories` — depends on T014
- [X] T017 [US1] [Joel] Create `handlers/queries/locations/GetProvincesQuery.java` (`Result query();` with `Found(List<Province> provinces)`, `record Province(UUID id, String name, List<Canton> cantons)`, `record Canton(UUID id, String name)`)
- [X] T018 [US1] [Joel] Create `handlers/queries/locations/impl/GetProvincesQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`, `ProvinceRepository.findAllByOrderByNameAsc()` and `CantonRepository.findAllByOrderByNameAsc()`, group the cantons by province id inside `query`; provinces and cantons ordered by name) — depends on T004, T017
- [X] T019 [US1] [Joel] Create `api/controllers/LocationQueriesController.java`: `@RequestMapping("/api/public/provinces")`, one `@GetMapping`, `200` with `List<ProvinceResponse>`; this is a **public route** (no session) because CU-02 reuses the catalog in the provider sign-up: a documented exception to the `/api/public/**` rule (plan, Complexity Tracking; T058), and `WebSecurityConfig` needs no change — depends on T006, T018
- [X] T020 [US1] [Joel] Create `tests/handlers/queries/locations/GetProvincesQueryTests.java`: `groupsCantonsUnderTheirProvince` and `returnsEmptyListWhenThereAreNoProvinces`; real `ProvinceEntity` and `CantonEntity` built with `ReflectionTestUtils` for the fields without constructor — depends on T018
- [X] T021 [US1] [Joel] Create `handlers/commands/requests/CreateServiceRequestHandler.java` exactly as in `data-model.md`; `Created` carries the same fields as `ServiceRequestResponse` (`id, requestNumber, categoryName, provinceName, cantonName, addressDetail, description, status, minFee, maxFee, createdAt`)
- [X] T022 [US1] [Joel] Create `handlers/commands/requests/impl/CreateServiceRequestHandlerImpl.java`: `@Component`, constructor-injected `ServiceRequestRepository`, `ServiceCategoryRepository`, `CantonRepository`; single public method `handle` with `@Transactional`; implement the saving path: `strip()` the address detail and the description, load the category and canton, build `new ServiceRequestEntity("SOL-" + String.format("%04d", repository.nextRequestNumber()), clientId, category, canton, addressDetail, description)` with constants `REQUEST_NUMBER_PREFIX`, save and return `Created` built from the saved entity; declare `MAX_ADDRESS_LENGTH = 200` and `MAX_DESCRIPTION_LENGTH = 500` for T025 — depends on T005, T021
- [X] T023 [US1] [Joel] Create `api/controllers/CreateServiceRequestController.java`: `@RequestMapping("/api/private/client/service-requests")`, `@PostMapping create(@RequestBody CreateServiceRequestRequest request)` returning `ResponseEntity<?>`; the client id comes from `SessionContextHolder.getSession().id()`, never from the body; exhaustive `switch` without `default` using `SessionContextHolder.getSession().correlationId()`: `Created` → `200` `ServiceRequestResponse`; `MissingField` → `400` `REQUIRED_FIELDS` with `params[0]` = field; `AddressTooLong` → 4003; `DescriptionTooLong` → 4004; `CategoryUnavailable` → 4001; `InvalidLocation` → 4002 — depends on T001, T006, T022
- [X] T024 [US1] [Joel] Create `tests/handlers/commands/requests/CreateServiceRequestHandlerTests.java` (mock `ServiceRequestRepository`, `ServiceCategoryRepository`, `CantonRepository`; real entities; `save` returns its argument; `nextRequestNumber` returns 245): `validRequestIsSavedPendingWithCashAndRangeSnapshot` (status `PENDING`, payment `CASH`, number `SOL-0245`, fees equal to the category's), `textsAreStripped`, `requestKeepsTheRangeEvenIfTheCategoryChangesLater` — depends on T022

**Checkpoint**: US1 backend complete.

---

## Phase 4: US2 — Backend: required data and valid values (P1) (Joel)

- [X] T025 [US2] [Joel] In `CreateServiceRequestHandlerImpl.java` (same file as T022) add, before saving and in this order, each returning its `Result` and never calling `save`: `categoryId` null → `MissingField("categoryId")`; `cantonId` null → `MissingField("cantonId")`; detail null/blank after `strip()` → `MissingField("addressDetail")`; description null/blank after `strip()` → `MissingField("description")` (the description is required); detail longer than `MAX_ADDRESS_LENGTH` → `AddressTooLong`; description longer than `MAX_DESCRIPTION_LENGTH` → `DescriptionTooLong`; category not found or not active → `CategoryUnavailable`; canton not found → `InvalidLocation` — depends on T022
- [X] T026 [US2] [Joel] In `CreateServiceRequestHandlerTests.java` (same file as T024) add: `missingCategoryIsRejectedNamingTheField`, `missingCantonIsRejectedNamingTheField`, `missingAddressDetailIsRejected`, a parameterized `@CsvSource` test `missingDescriptionIsRejectedNamingTheField` with `null`, empty and spaces-only descriptions (`MissingField("description")`), parameterized boundaries (`@CsvSource`) for 200/201 characters of detail and 500/501 of description, `inactiveCategoryIsRejected`, `unknownCategoryIsRejected`, `unknownCantonIsRejected`; each verifies `save` is never called — depends on T025, T024

---

## Phase 5: US4 — Backend: my requests and cancel (P3) (Joel)

- [X] T027 [US4] [Joel] Create `handlers/queries/requests/GetClientServiceRequestsQuery.java` (`Result query(UUID clientId);` with `Found(List<ServiceRequestItem> requests)` and `record ServiceRequestItem` with the same fields as `ServiceRequestResponse`)
- [X] T028 [US4] [Joel] Create `handlers/queries/requests/impl/GetClientServiceRequestsQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`, `findAllByClientIdOrderByCreatedAtDesc(clientId)`, convert inside `query` reading category, canton and province names) — depends on T005, T027
- [X] T029 [US4] [Joel] Create `api/controllers/ServiceRequestQueriesController.java`: `@RequestMapping("/api/private/client/service-requests")`, `@GetMapping`, client id from the session, `200` with `List<ServiceRequestResponse>` — depends on T006, T028
- [X] T030 [US4] [Joel] Create `handlers/commands/requests/CancelServiceRequestHandler.java` exactly as in `data-model.md` (`Command(UUID clientId, UUID requestId)`; `Result`: `Cancelled(id, requestNumber, status)`, `NotFound`, `NotCancellable`)
- [X] T031 [US4] [Joel] Create `handlers/commands/requests/impl/CancelServiceRequestHandlerImpl.java` (`@Component`, `@Transactional`, `findByIdAndClientId` empty → `NotFound` (also for another client's request); not pending → `NotCancellable`; otherwise `cancel()`, save, `Cancelled`) — depends on T005, T030
- [X] T032 [US4] [Joel] Create `api/controllers/CancelServiceRequestController.java`: `@RequestMapping("/api/private/client/service-requests")`, `@PostMapping("/{id}/cancel")`, client id from the session; `Cancelled` → `200` `ServiceRequestResponse`-compatible body; `NotFound` → `400` 4005; `NotCancellable` → `400` 4006 — depends on T001, T006, T031
- [X] T033 [US4] [Joel] Create `tests/handlers/queries/requests/GetClientServiceRequestsQueryTests.java` (`returnsOnlyTheClientRequestsMostRecentFirst`, `returnsEmptyListWhenTheClientHasNoRequests`) and `tests/handlers/commands/requests/CancelServiceRequestHandlerTests.java` (`pendingRequestIsCancelled`, `alreadyCancelledRequestIsNotCancellable`, `anotherClientsRequestIsNotFound`, `unknownRequestIsNotFound`; `save` verified only on success) — depends on T028, T031

---

## Phase 6: Backend verification (Joel)

- [X] T034 [Joel] Run `.\gradlew.bat build` from `backend/`: Checkstyle (no magic numbers: use constants in handlers and tests), ArchUnit and all tests must pass; fix code, never change the rules
- [X] T035 [Joel] With the database up and changesets applied, run the backend, log in as the demo client (`POST /api/public/auth/login`) and check: `GET service-categories` (3 active), `GET /api/public/provinces` **without a token** (200, 7 provinces, 84 cantons), `POST service-requests` for "Flete" in Turrialba (200, `PENDING`, number `SOL-0001`), each missing/invalid case (400 with its code), `GET service-requests` (only the client's), `POST …/{id}/cancel` (200 then 400 4006); security: `GET service-categories` and the request endpoints without a token → `401`, with an `ADMIN` token → `403`; record the results, including failures. **Result (2026-11-22):** passed through the browser with the demo client, on a database built from scratch: active categories, provinces and cantons, publish "Flete" in Turrialba (SOL-0001, PENDING), missing-field and disabled-category (4001) errors, only the client's requests listed, cancel (CANCELLED); an ADMIN session opening the client routes is redirected to /admin.

---

## Phase 7: Documents (Joel) — no blockers

- [X] T036 [Joel] Update `docs/03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md` with decisions 4a and 4b, the required fields and the cash-only version: the location is chosen from the province/canton catalog plus a required address detail of at most 200 characters (step 5), the description is required with at most 500 characters (step 6) and its absence is part of FA-01, a new alternative flow FA-06 "El Cliente cancela una solicitud pendiente", the postcondition for cancelled requests, and a note that card payment (main flow, FA-05) arrives with CU-16; add the rows to the "Entrada / Salida Esperada" table
- [X] T037 [Joel] Update `docs/04-pruebas/CU-01-publicar-solicitud-de-servicio.feature` with scenarios for: **description empty** (FA-01d: "no escribió ninguna descripción" → the system does not allow confirming and informs that the description is missing), missing address detail, invalid canton, text over the limit (200 and 500), and FA-06 (cancel a pending request, cancel a non-pending one, another client's request); update the acceptance criteria of `docs/02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md` with the required description and the text limits

---

## Phase 8: Frontend foundation (Joel) — **BLOCKED: B-CU09**

> **TODO (RequireRole):** `RequireRole` does not exist yet in `feature/CU-09-login`. The routes of T047 and T053 are protected only with `RequireSession` (any logged-in role can open them; the backend still answers `403` to non-`CLIENT` tokens). When the CU-09 PR that adds `RequireRole` is merged, wrap `/client/service-requests/new` and `/client/service-requests` in `RequireRole` for `CLIENT` in `frontend/src/routes/AppRoutes.tsx`.

- [X] T038 [Joel] **[BLOCKED: B-CU09]** After merging `main`, confirm these exist and are NOT re-created: `doPost` in `frontend/src/services/http.service.ts`, the token interceptor, `stores/SessionProvider.tsx`, `routes/AppRoutes.tsx`, `RequireSession.tsx`, `RequireRole.tsx`; if something is missing, stop and report it — all present except `RequireRole.tsx`; reported, and by the engineer's decision `RequireSession` is used meanwhile (see the TODO above)
- [X] T039 [P] [Joel] **[BLOCKED: B-CU09]** Create `frontend/src/features/service-requests/types/service-requests.types.ts` with the types of `data-model.md` (`RequestStatus`, `ActiveServiceCategory`, `Canton`, `Province`, `CreateServiceRequestRequest`, `ServiceRequestResponse`); no `any`
- [X] T040 [Joel] **[BLOCKED: B-CU09]** Create `frontend/src/features/service-requests/api/service-requests.service.ts`: `getActiveServiceCategories()` (`doGet('/api/private/client/service-categories')`), `getProvinces()` (`doGet('/api/public/provinces')`; public route, the interceptor adds no token), `createServiceRequest(request)` (`doPost('/api/private/client/service-requests', request)`), `getClientServiceRequests()` (`doGet('/api/private/client/service-requests')`), `cancelServiceRequest(id)` (`doPost('/api/private/client/service-requests/${id}/cancel', {})`) — depends on T039

---

## Phase 9: US1 — Frontend: publish (P1) — **BLOCKED: B-CU09** (Joel)

**Independent test**: logged in as the demo client, publish a request and see the confirmation with number, "Pendiente" and range.

- [X] T041 [P] [US1] [Joel] **[BLOCKED: B-CU09]** Create `hooks/useActiveServiceCategories.ts` (`useQuery`, key `['service-categories', 'client']`), `hooks/useProvinces.ts` (key `['provinces']`) and `hooks/useCreateServiceRequest.ts` (`useMutation`; `onSuccess` invalidates `['service-requests']`) under `frontend/src/features/service-requests/` — depends on T040
- [X] T042 [P] [US1] [Joel] **[BLOCKED: B-CU09]** Create `components/ServiceRequestForm/ServiceRequestForm.tsx` and `.module.css`: presentational; props: categories, provinces, field values, `errors` per field, `selectedRange` (min and max or `null`), `isSubmitting`, `onChange(field, value)`, `onSubmit()`, `onCancel()`; a category select, a fee-range line `₡25 000 a ₡50 000` when a category is chosen, a province select and a dependent canton select, an address-detail text input, a required description textarea, the payment shown as fixed text `Efectivo`, buttons `Publicar solicitud` (disabled while `isSubmitting`) and `Cancelar`; each error under its field; no API calls
- [X] T043 [P] [US1] [Joel] **[BLOCKED: B-CU09]** Create `components/ServiceRequestConfirmation/ServiceRequestConfirmation.tsx` and `.module.css`: presentational; props `request: ServiceRequestResponse`, `onViewRequests()`; shows the number, state `Pendiente`, the range and the location
- [X] T044 [US1] [Joel] **[BLOCKED: B-CU09]** Create `hooks/useServiceRequestForm.ts`: local state of category id, province id, canton id, detail and description; the selected range derived in the render with `categories.find(...)` (never copied to state); `changeField`, `validate(): boolean`, `reset()`; the canton resets when the province changes — depends on T039
- [X] T045 [US1] [Joel] **[BLOCKED: B-CU09]** Create `frontend/src/features/service-requests/index.ts` exporting the components, hooks and types (`export type` for types; named exports only) — depends on T041–T044
- [X] T046 [US1] [Joel] **[BLOCKED: B-CU09]** Create `frontend/src/pages/PublishServiceRequestPage/PublishServiceRequestPage.tsx` (container, imports only from `@/features/service-requests`): loading text `Consultando las categorías...`, backend error in `<p role="alert">` via `obtenerMensajeDeError`; on submit call `validate()`, then `mutate`; on success show `ServiceRequestConfirmation` — depends on T045
- [X] T047 [US1] [Joel] **[BLOCKED: B-CU09]** Add the route `/client/service-requests/new` → `PublishServiceRequestPage` in `frontend/src/routes/AppRoutes.tsx`, inside `RequireRole` for `CLIENT` — depends on T046 — **done inside `RequireSession`; see the TODO (RequireRole) in Phase 8**

---

## Phase 10: US2 — Frontend: warn before sending (P1) — **BLOCKED: B-CU09** (Joel)

- [X] T048 [US2] [Joel] **[BLOCKED: B-CU09]** In `useServiceRequestForm.ts` export the pure function `validateServiceRequest(data)` returning one message per invalid field: no category `Falta la categoría`; no canton `Falta la ubicación`; empty detail `Falta el detalle de la dirección`; empty or spaces-only description `Falta la descripción`; detail over 200 `El detalle de la dirección no puede tener más de 200 caracteres`; description over 500 `La descripción no puede tener más de 500 caracteres`; `validate()` uses it, and when the mutation fails the page keeps what was typed and shows the backend message — depends on T044

---

## Phase 11: US3 — Frontend: change category, cancel before confirming (P2) — **BLOCKED: B-CU09** (Joel)

- [X] T049 [US3] [Joel] **[BLOCKED: B-CU09]** In `PublishServiceRequestPage.tsx` wire `onCancel` to `reset()` and navigate to `/client` without calling the backend (FA-03: nothing is registered), and check that changing the category updates the displayed range through the derived `selectedRange` (FA-02) — depends on T046

---

## Phase 12: US4 — Frontend: my requests and cancel (P3) — **BLOCKED: B-CU09** (Joel)

- [X] T050 [P] [US4] [Joel] **[BLOCKED: B-CU09]** Create `hooks/useClientServiceRequests.ts` (`useQuery`, key `['service-requests']`) and `hooks/useCancelServiceRequest.ts` (`useMutation`; `onSuccess` invalidates `['service-requests']`) — depends on T040
- [X] T051 [P] [US4] [Joel] **[BLOCKED: B-CU09]** Create `components/ServiceRequestList/ServiceRequestList.tsx` and `.module.css`: presentational; props `requests`, `onCancel(id)`, `isCancelling`; a table with number, category, location (`cantón, provincia`), state (`Pendiente` / `Cancelada`), date and range; a `Cancelar solicitud` button only on pending rows; `key` = `id`
- [X] T052 [US4] [Joel] **[BLOCKED: B-CU09]** Export the new pieces in `features/service-requests/index.ts` and create `frontend/src/pages/MyServiceRequestsPage/MyServiceRequestsPage.tsx` (container): title `Mis solicitudes`, loading text, backend error in `<p role="alert">`, a confirmation before cancelling, the backend message when cancelling fails — depends on T050, T051
- [X] T053 [US4] [Joel] **[BLOCKED: B-CU09]** Add the route `/client/service-requests` → `MyServiceRequestsPage` in `AppRoutes.tsx` inside `RequireRole` for `CLIENT` — depends on T052 — **done inside `RequireSession`; see the TODO (RequireRole) in Phase 8**

---

## Phase 13: Frontend verification (Joel) — **BLOCKED: B-CU09**

- [X] T054 [P] [Joel] **[BLOCKED: B-CU09]** Run `npm run build` and `npm run lint` from `frontend/`: no errors and no warnings; `features/service-requests/` imports from no other feature
- [X] T055 [Joel] **[BLOCKED: B-CU09 and B-36]** With the backend running, log in as the demo client and check in the browser: categories with range, range updating on category change, province→canton, validation messages without calling the backend, publish and confirmation, my requests list, cancel, and the cancelled row without a button
- [X] T056 [Joel] **[BLOCKED: B-CU09]** Confirm FA-03 in the browser: cancelling the form registers nothing (the list does not grow)

---

## Phase 14: Documents, continued (Joel) — no blockers

- [X] T057 [Joel] Correct `docs/05-diseno/lineamientos-frontend.md` (section 4, the `useSolicitudForm` / `validarSolicitud` example, which says the description is not required): the description is required (maximum 500 characters), so `validarSolicitud` also reports a missing description; keep the rest of the example
- [X] T058 [Joel] Record in `docs/07-construccion/decisiones-de-diseno.md` (create it with a short heading if it does not exist) the exception to the public-routes rule: `GET /api/public/provinces` is public because CU-02 reuses the location catalog in the provider sign-up, before any session; list the reason and that it exposes only non-sensitive reference data

---

## Dependencies & Execution Order

```
Phase 1 Setup [Joel] (T001–T006)             ← no blockers
  ├─ Phase 2 Changesets (T007–T012)            written now; applied after B-CU09 + B-36
  ├─ Phase 3 US1 backend (T013–T024)
  │    └─ Phase 4 US2 backend (T025–T026)
  └─ Phase 5 US4 backend (T027–T033)
       └─ Phase 6 T034 build ──► T035 end-to-end [BLOCKED: B-CU09 + B-36]
Phase 7 Documents (T036–T037) + Phase 14 (T057–T058)   ← no blockers

B-CU09 (CU-09 in main)
  └─ Phase 8 (T038–T040)
       ├─ Phase 9 US1 (T041–T047)
       │    ├─ Phase 10 US2 (T048)
       │    └─ Phase 11 US3 (T049)
       └─ Phase 12 US4 (T050–T053)
            └─ Phase 13 T054 ──► T055–T056 [T055 also needs B-36]
```

### Within phases

- `CreateServiceRequestHandlerImpl.java` and its tests are edited by two stories: T022 → T025 and T024 → T026 are sequential.
- T011 (master changelog) waits for the four SQL files; place the entries after CU-09's changesets 4 and 5 once merged.
- Frontend: `index.ts`, `useServiceRequestForm.ts`, `PublishServiceRequestPage.tsx` and `AppRoutes.tsx` are shared across stories: T044 → T048, T046 → T049, T047 → T053 are sequential.
- Backend (Joel) and frontend (Joel) do not touch the same files.

### Parallel example (Joel, Phase 1)

```
T002 enums     T003 repository method     T004 province/canton entities     T006 DTOs
```

---

## Implementation Strategy

### MVP (US1 + US2 backend, now)

1. Phase 1 and the code of Phase 3 and Phase 4 (T001–T026); changesets (T007–T012) written in parallel.
2. **Stop and validate**: `.\gradlew.bat build` passes (T034).
3. Phase 5 (US4) and Phase 7 (documents) next; neither depends on B-CU09 or B-36.

### Full delivery

1. Backend and documents complete and green.
2. When **B-CU09** is in `main`: update the branch from `main` and do Phases 8 to 13 (Joel).
3. When **B-CU09** and **B-36** are in `main`: apply changesets and run T035 and T055.

---

## Notes

- `[US1]`–`[US4]` trace to the user stories of `spec.md`; US3 has no backend work.
- Team answers: the address detail is required (200 characters) and the description is required (500 characters); no open questions remain.
- `GET /api/public/provinces` is the only public route of CU-01; the other endpoints require a `CLIENT` token.
- Out of scope: card payment, provider visibility and notification (CU-03), editing a published request, the customer profile of CU-08.
- Pending in #36, not CU-01: renaming `categoria_servicio` and its columns, and the updates to the database guidelines and `arquitectura.md`.
- Do not commit; the engineer reviews and integrates.
