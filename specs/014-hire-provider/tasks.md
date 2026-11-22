# Tasks: CU-04 — Hire provider

**Input**: Design documents from `specs/014-hire-provider/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md)

**Owners**: Joel — all tasks, backend, frontend and documents

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit.

## Blockers (external dependencies, not tasks of CU-04)

| Id | Dependency | Blocks |
|----|------------|--------|
| **B-CU01-FE** | The CU-01 frontend (`features/service-requests`, `MyServiceRequestsPage`, its routes) merged into `main`: the replies page opens from the request list | Frontend tasks T036–T046 |

Backend code, unit tests, changesets and documents (T001–T027, T031–T032) have **no blockers**: `service_requests`, `user_accounts`, the CU-01 handlers and the login are already in the branch; repositories are mocked and entities are real.

Decisions confirmed by the team (2026-11-21): contact data is the account e-mail and the exact request address (FR-017); the provider's notice is an in-app list that refreshes itself (FR-018, decision 4e of #34); "not available" means the reply is no longer pending or does not belong to the request (FR-019, real schedule check deferred to CU-14, gap 5).

---

## Phase 1: Setup — shared backend pieces (Joel)

- [X] T001 [Joel] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`, in a new block `// Hiring 5000 - 5999` after the CU-01 block: `SERVICE_REQUEST_ALREADY_HIRED(5001, "La solicitud ya tiene un prestador contratado")`, `SERVICE_REQUEST_NOT_HIREABLE(5002, "Solo se puede contratar en una solicitud pendiente")`, `REPLY_NOT_AVAILABLE(5003, "El prestador seleccionado ya no está disponible")`; keep the `;` only after the last constant; `REQUIRED_FIELDS (1002)` and `SERVICE_REQUEST_NOT_FOUND (4005)` are reused
- [X] T002 [P] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/ReplyStatus.java` (`PENDING, ACCEPTED, DISCARDED`) and `ServiceStatus.java` (`CONFIRMED`) as plain enums; add `HIRED` to `RequestStatus.java`
- [X] T003 [Joel] Create `persistence/model/ServiceRequestReplyEntity.java` (`@Table(name = "service_request_replies")`; fields, constructor and methods exactly as in `data-model.md`: `@ManyToOne(fetch = LAZY)` to `ServiceRequestEntity` (`request_id`), `providerId` plain `UUID`, `BigDecimal proposedFee`, `@Enumerated(EnumType.STRING)` `ReplyStatus`, `OffsetDateTime createdAt/updatedAt` with `@PrePersist`/`@PreUpdate`, protected no-arg constructor, public constructor `(request, providerId, proposedFee)` with `status = PENDING`, `accept()`, `discard()`, `isPending()`, getters) — depends on T002
- [X] T004 [Joel] Create `persistence/model/ServiceEntity.java` (`@Table(name = "services")`; fields as in `data-model.md`; public constructor `(request, clientId, providerId, finalFee)` with `status = CONFIRMED`; protected no-arg constructor; getters) — depends on T002
- [X] T005 [P] [Joel] Add to `persistence/model/ServiceRequestEntity.java` the method `hire()` that sets `status = RequestStatus.HIRED` — depends on T002
- [X] T006 [Joel] Create `persistence/repositories/ServiceRequestReplyRepository.java` (`findAllByRequestIdAndStatusOrderByCreatedAtAsc(UUID, ReplyStatus)`, `findAllByRequestId(UUID)`, `findByIdAndRequestId(UUID, UUID)`) and `ServiceRepository.java` (`findAllByClientIdOrderByCreatedAtDesc(UUID)`, `findAllByProviderIdOrderByCreatedAtDesc(UUID)`); add to `ServiceRequestRepository.java` `@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<ServiceRequestEntity> findWithLockByIdAndClientId(UUID id, UUID clientId);`; no `@Repository` annotation — depends on T003, T004
- [X] T007 [P] [Joel] Create the DTO records: `api/request/HireProviderRequest.java` (`UUID replyId`, no annotations) and in `api/responses/`: `ServiceRequestReplyResponse(UUID id, String providerEmail, BigDecimal proposedFee, OffsetDateTime createdAt)`, `ServiceRequestRepliesResponse(String requestStatus, BigDecimal minFee, BigDecimal maxFee, List<ServiceRequestReplyResponse> replies)`, `ClientServiceResponse(UUID id, String requestNumber, String categoryName, String provinceName, String cantonName, String providerEmail, BigDecimal finalFee, String status, OffsetDateTime createdAt)`, `ProviderServiceResponse(UUID id, String requestNumber, String categoryName, String provinceName, String cantonName, String addressDetail, String description, String clientEmail, BigDecimal finalFee, String status, OffsetDateTime createdAt)`

---

## Phase 2: Changesets (Joel) — written now

- [X] T008 [P] [Joel] Create `backend/src/main/resources/db/changelog/014-01-create-service-request-replies-table.sql` with the exact DDL of `data-model.md` (table, `pk_`, `uq_service_request_replies_request_id_provider_id`, the two foreign keys, the two `CHECK` constraints and `idx_service_request_replies_provider_id`)
- [X] T009 [P] [Joel] Create `014-02-create-services-table.sql` with the exact DDL of `data-model.md` (table, `uq_services_request_id`, three foreign keys, `ck_services_status`, `ck_services_final_fee`, two indexes)
- [X] T010 [P] [Joel] Create `014-03-add-hired-status-to-service-requests.sql`: drop `ck_service_requests_status` and add it again with `'PENDING', 'CANCELLED', 'HIRED'`; do **not** edit `011-02`
- [X] T011 [Joel] Create `014-04-insert-demo-provider-and-reply.sql` as in `data-model.md`: provider `jorge.brenes@correo.cr` (`SERVICE_PROVIDER`) with the real BCrypt hash already generated and recorded in `data-model.md` (no temporary test needed; the demo password goes only in the PR description), a pending "Reparación de urgencia" request of `andrea.chaves@correo.cr` in Paraíso, Cartago, with fees copied from the category and the number from `service_request_number_seq`, and one pending reply of Jorge for 30000; check the category name in `003-rename-service-categories` and the canton in `011-03` first
- [X] T012 [Joel] Add four `<changeSet>` entries (author `jloria`, ids `014-01`, `014-02`, `014-03`, `014-04`, each with its `sqlFile` path under `db/changelog/`, the last one with `context="demo"`) to `backend/src/main/resources/db/changelog/db.changelog-master.xml`, after `011-04` — depends on T008–T011

---

## Phase 3: US1 — Backend: see the replies and hire (P1) 🎯 MVP (Joel)

**Goal**: the Client lists the pending replies of a pending request and hires one; a `CONFIRMED` service is created with the proposed fee, the chosen reply is accepted and the others discarded.

**Independent test**: the handler and query tests pass; against a running backend with the demo data, hiring Jorge on the demo request returns the confirmed service.

- [X] T013 [US1] [Joel] Create `handlers/queries/replies/GetServiceRequestRepliesQuery.java` (`Result query(UUID clientId, UUID requestId);` with `sealed interface Result { record Found(String requestStatus, BigDecimal minFee, BigDecimal maxFee, List<ReplyItem> replies); record RequestNotFound() }` and `record ReplyItem(UUID id, String providerEmail, BigDecimal proposedFee, OffsetDateTime createdAt)`)
- [X] T014 [US1] [Joel] Create `handlers/queries/replies/impl/GetServiceRequestRepliesQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`, `ServiceRequestRepository.findByIdAndClientId`, `findAllByRequestIdAndStatusOrderByCreatedAtAsc(requestId, PENDING)`, e-mails with `UserAccountRepository.findAllById`, convert inside `query`; no phone and no location) — depends on T006, T013
- [X] T015 [US1] [Joel] Create `api/controllers/ServiceRequestRepliesQueriesController.java`: `@RequestMapping("/api/private/client/service-requests")`, `@GetMapping("/{id}/replies")`, client id from the session, exhaustive `switch` without `default`: `Found` → `200` `ServiceRequestRepliesResponse`, `RequestNotFound` → `400` 4005; imports nothing from `persistence` — depends on T001, T007, T014
- [X] T016 [US1] [Joel] Create `handlers/commands/services/HireProviderHandler.java` exactly as in `data-model.md` (`Command(UUID clientId, UUID requestId, UUID replyId)`; `Result`: `Hired`, `MissingField`, `RequestNotFound`, `AlreadyHired`, `NotHireable`, `ReplyNotAvailable`; `Hired` also carries `provinceName` and `cantonName`)
- [X] T017 [US1] [Joel] Create `handlers/commands/services/impl/HireProviderHandlerImpl.java`: `@Component`, constructor-injected `ServiceRequestRepository`, `ServiceRequestReplyRepository`, `ServiceRepository`, `UserAccountRepository`; single public method `handle` with `@Transactional`; implement the saving path: load the request with `findWithLockByIdAndClientId`, load the reply with `findByIdAndRequestId`, `reply.accept()`, `discard()` on the other pending replies from `findAllByRequestId`, `request.hire()`, save `new ServiceEntity(request, clientId, reply.getProviderId(), reply.getProposedFee())` and return `Hired` built from the saved entity; the validation order of T021 goes in the same file — depends on T005, T006, T016
- [X] T018 [US1] [Joel] Create `api/controllers/HireProviderController.java`: `@RequestMapping("/api/private/client/service-requests")`, `@PostMapping("/{id}/hire") hire(@PathVariable UUID id, @RequestBody HireProviderRequest request)` returning `ResponseEntity<?>`; client id from `SessionContextHolder.getSession().id()`, never from the body; exhaustive `switch` without `default` using `session.correlationId()`: `Hired` → `200` `ClientServiceResponse`; `MissingField` → `400` `REQUIRED_FIELDS` with `params[0]` = field; `RequestNotFound` → 4005; `AlreadyHired` → 5001; `NotHireable` → 5002; `ReplyNotAvailable` → 5003 — depends on T001, T007, T017
- [X] T019 [US1] [Joel] Create `tests/handlers/queries/replies/GetServiceRequestRepliesQueryTests.java` (mock only repositories, real entities): `returnsOnlyPendingRepliesWithTheSavedFeeRange`, `returnsEmptyListWhenThereAreNoReplies` (FA-02), `anotherClientsRequestIsNotFound`, `unknownRequestIsNotFound` — depends on T014
- [X] T020 [US1] [Joel] Create `tests/handlers/commands/services/HireProviderHandlerTests.java` (mock the four repositories; real entities; `save` returns its argument): `hireCreatesConfirmedServiceWithTheProposedFee` (status `CONFIRMED`, final fee equal to the reply's, provider and client ids), `hireAcceptsTheChosenReplyAndDiscardsTheOthers`, `hireMovesTheRequestToHired`, `onlyPendingRepliesAreDiscarded` — depends on T017

**Checkpoint**: US1 backend complete.

---

## Phase 4: US2 + US3 — Backend: invalid hires and no-confirmation (P1/P2) (Joel)

**Goal**: nothing is saved in any of the FA-01, FA-03 and FA-04 cases.

- [X] T021 [US3] [Joel] In `HireProviderHandlerImpl.java` (same file as T017) add, before saving and in this order, each returning its `Result` and never calling `save`: `replyId` null → `MissingField("replyId")`; request not found for the client → `RequestNotFound`; request status `HIRED` → `AlreadyHired`; request status not `PENDING` → `NotHireable`; reply not found for the request, or not pending → `ReplyNotAvailable` — depends on T017
- [X] T022 [US3] [Joel] In `HireProviderHandlerTests.java` (same file as T020) add: `missingReplyIdIsRejectedNamingTheField`, `anotherClientsRequestIsNotFound`, `unknownRequestIsNotFound`, `alreadyHiredRequestIsRejectedAndKeepsTheFirstProvider` (FA-04), `cancelledRequestIsNotHireable`, `replyOfAnotherRequestIsNotAvailable`, `discardedReplyIsNotAvailable` (FA-03), `acceptedReplyIsNotAvailable`; each verifies `save` is never called and no reply changed status — depends on T021, T020
- [X] T023 [US2] [Joel] Add to `GetServiceRequestRepliesQueryTests.java` (same file as T019) `listingDoesNotChangeAnyStatus` (nothing is saved when the client lists and goes back, FA-01) — depends on T019

---

## Phase 5: US4 — Backend: my services (P3) (Joel)

- [X] T024 [US4] [Joel] Create `handlers/queries/services/GetClientServicesQuery.java` (`Result query(UUID clientId);` with `Found(List<ClientServiceItem> services)` and `record ClientServiceItem` with the fields of `ClientServiceResponse`) and `GetProviderServicesQuery.java` (`Result query(UUID providerId);` with `Found(List<ProviderServiceItem> services)` and `record ProviderServiceItem` with the fields of `ProviderServiceResponse`)
- [X] T025 [US4] [Joel] Create `handlers/queries/services/impl/GetClientServicesQueryImpl.java` and `GetProviderServicesQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`; `findAllByClientIdOrderByCreatedAtDesc` / `findAllByProviderIdOrderByCreatedAtDesc`; read request, category, canton and province and the other party's e-mail with `UserAccountRepository.findAllById`; convert inside `query`; the client item carries the provider's e-mail and the provider item the exact address and the client's e-mail) — depends on T006, T024
- [X] T026 [US4] [Joel] Create `api/controllers/ClientServiceQueriesController.java` (`@RequestMapping("/api/private/client/services")`, `@GetMapping`, client id from the session, `200` `List<ClientServiceResponse>`) and `ProviderServiceQueriesController.java` (`@RequestMapping("/api/private/service-provider/services")`, `@GetMapping`, provider id from the session, `200` `List<ProviderServiceResponse>`) — depends on T007, T025
- [X] T027 [US4] [Joel] Create `tests/handlers/queries/services/GetClientServicesQueryTests.java` and `GetProviderServicesQueryTests.java` (`returnsOnlyTheAccountsServicesMostRecentFirst`, `returnsEmptyListWhenThereAreNoServices`, and in the provider test `includesTheExactAddressAndTheClientEmail`) — depends on T025

---

## Phase 6: Backend verification (Joel)

- [X] T028 [Joel] Run `.\gradlew.bat build` from `backend/`: Checkstyle (no magic numbers: use constants in handlers and tests), ArchUnit and all tests must pass; fix code, never change the rules
- [X] T029 [Joel] With the database up and the changesets applied (including the demo context), run the backend and check with the demo accounts (`POST /api/public/auth/login` as `andrea.chaves@correo.cr` and as `jorge.brenes@correo.cr`): `GET …/service-requests/{id}/replies` (1 reply, ₡30 000, range of the category, no phone or location); `POST …/hire` with Jorge's reply (200, `CONFIRMED`, final fee 30000); the request is no longer `PENDING` (`GET service-requests`) and `POST …/cancel` on it answers 4006; second `POST …/hire` (400 5001); `GET client/services` (provider e-mail) and `GET service-provider/services` (client e-mail and exact address); `POST …/hire` without `replyId` (400 1002); another client's request (400 4005); security: the endpoints without a token → `401`, `client/**` with a provider token and `service-provider/services` with a client token → `403`; record the results, including failures
- [X] T030 [Joel] Check the applied schema in the database: `UNIQUE` on `services (request_id)` and on `service_request_replies (request_id, provider_id)` reject duplicates, and the new `CHECK` of `service_requests` accepts `HIRED` — record the result

---

## Phase 7: Documents (Joel) — no blockers

- [ ] T031 [Joel] Update `docs/05-diseno/` if the code changes the design: add the two tables and the `HIRED` status to the data documents that list the tables, and the new routes to the architecture document, following the existing format of those files
- [X] T032 [Joel] Update `docs/03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md` and its `.feature` only to add that a hired request leaves "Pendiente" and can no longer be cancelled as pending (state "Contratada"); keep the rest as is
- [X] T033 [Joel] Update the CU-04 documents with the team's answers: `docs/03-casos-de-uso/CU-04-contratar-prestador.md` (provisional contact data, in-app refreshing list as the notice, state "Contratada", provisional FA-03 note), `docs/04-pruebas/CU-04-contratar-prestador.feature` (FA-03 marked as provisionally covered) and a new row 5 (Diferida, to CU-14) in `docs/07-construccion/brechas-de-requerimientos.md`; the issue of the gap is still to be created with the label `brecha` (the table says "Por crear")

---

## Phase 8: Frontend foundation (Joel) — **BLOCKED: B-CU01-FE**

- [X] T036 [Joel] **[BLOCKED: B-CU01-FE]** After merging `main`, confirm these exist and are NOT re-created: `doGet`/`doPost` in `frontend/src/services/http.service.ts`, `routes/AppRoutes.tsx`, `RequireSession.tsx`, the role guard, `features/service-requests` and `MyServiceRequestsPage`; if something is missing, stop and report it — all present except the role guard (`RequireRole`); by the engineer's decision `RequireSession` is used, with the same TODO (RequireRole) as CU-01, written in `AppRoutes.tsx`
- [X] T037 [P] [Joel] **[BLOCKED: B-CU01-FE]** Create `frontend/src/features/service-hiring/types/service-hiring.types.ts` with the types of `data-model.md`; no `any`
- [X] T038 [Joel] **[BLOCKED: B-CU01-FE]** Create `frontend/src/features/service-hiring/api/service-hiring.service.ts`: `getServiceRequestReplies(requestId)` (`doGet('/api/private/client/service-requests/${requestId}/replies')`), `hireProvider(requestId, request)` (`doPost('/api/private/client/service-requests/${requestId}/hire', request)`), `getClientServices()` (`doGet('/api/private/client/services')`), `getProviderServices()` (`doGet('/api/private/service-provider/services')`) — depends on T037

---

## Phase 9: US1 + US2 + US3 — Frontend: compare and hire (P1) — **BLOCKED: B-CU01-FE** (Joel)

**Independent test**: logged in as the demo client, open the demo request, see Jorge's reply, hire and see the confirmed service.

- [X] T039 [P] [US1] [Joel] **[BLOCKED: B-CU01-FE]** Create `hooks/useServiceRequestReplies.ts` (`useQuery`, key `['service-requests', requestId, 'replies']`, `refetchInterval: 5000` so new replies appear without reloading) and `hooks/useHireProvider.ts` (`useMutation`; `onSuccess` invalidates `['service-requests']` and `['services']`) under `frontend/src/features/service-hiring/` — depends on T038
- [X] T040 [P] [US1] [Joel] **[BLOCKED: B-CU01-FE]** Create `components/ReplyList/ReplyList.tsx` and `.module.css`: presentational; props `replies`, `minFee`, `maxFee`, `onSelect(replyId)`; one row per reply with the provider e-mail and the proposed fee, the range `₡20 000 a ₡45 000` once above the list, a `Seleccionar` button per row; empty state text `Aún no hay prestadores que hayan respondido` (FA-02); `key` = `id`
- [X] T041 [P] [US1] [Joel] **[BLOCKED: B-CU01-FE]** Create `components/HireSummary/HireSummary.tsx` and `.module.css`: presentational; props `reply`, `categoryName`, `isSubmitting`, `onConfirm()`, `onBack()`; shows provider, category and proposed fee, payment `Efectivo`, buttons `Confirmar contratación` (disabled while `isSubmitting`) and `Volver a la lista`
- [X] T042 [US1] [Joel] **[BLOCKED: B-CU01-FE]** Create `frontend/src/pages/ServiceRequestRepliesPage/ServiceRequestRepliesPage.tsx` (container, imports only from `@/features/service-hiring`): the selected reply id in local state and the selected reply derived with `replies.find(...)`; `onBack` clears the selection without calling the backend (FA-01); on confirm `mutate`; on success navigate to `/client/services`; on error (`REPLY_NOT_AVAILABLE`, `SERVICE_REQUEST_ALREADY_HIRED`, `SERVICE_REQUEST_NOT_HIREABLE`) show the backend message in `<p role="alert">` via `getErrorMessage`, clear the selection and refetch the list (FA-03, FA-04); loading text `Consultando las respuestas...` — depends on T039–T041
- [X] T043 [US1] [Joel] **[BLOCKED: B-CU01-FE]** Create `frontend/src/features/service-hiring/index.ts` exporting the components, hooks and types (`export type` for types; named exports only), and add the route `/client/service-requests/:id/replies` → `ServiceRequestRepliesPage` in `AppRoutes.tsx` inside the client role guard; add a `Ver respuestas` link on pending rows of the CU-01 list page `MyServiceRequestsPage` — depends on T042

---

## Phase 10: US4 — Frontend: my services (P3) — **BLOCKED: B-CU01-FE** (Joel)

- [X] T044 [P] [US4] [Joel] **[BLOCKED: B-CU01-FE]** Create `hooks/useClientServices.ts` (`useQuery`, key `['services', 'client']`), `hooks/useProviderServices.ts` (key `['services', 'provider']`, `refetchInterval: 5000`: this list is the provider's notice of a hire, decision 4e of #34) and `components/ServiceList/ServiceList.tsx` + `.module.css`: presentational; props `services`, `perspective` (`'client'` or `'provider'`); a table with number, category, location (`cantón, provincia`), fee, state (`Confirmado`) and the other party's contact (the provider's e-mail for the client; the client's e-mail and the exact address for the provider); `key` = `id`
- [X] T045 [US4] [Joel] **[BLOCKED: B-CU01-FE]** Create `frontend/src/pages/MyServicesPage/MyServicesPage.tsx` (container for `CLIENT`, title `Mis servicios`) and `ProviderServicesPage/ProviderServicesPage.tsx` (container for `SERVICE_PROVIDER`, title `Servicios contratados`), each with loading text and the backend error in `<p role="alert">`; add the routes `/client/services` and `/service-provider/services` in `AppRoutes.tsx` inside their role guards; export the new pieces in `index.ts` — depends on T044

---

## Phase 11: Frontend verification (Joel) — **BLOCKED: B-CU01-FE**

- [X] T046 [P] [Joel] **[BLOCKED: B-CU01-FE]** Run `npm run build` and `npm run lint` from `frontend/`: no errors and no warnings; `features/service-hiring/` imports from no other feature
- [X] T047 [Joel] With the backend running, log in as the demo client and check in the browser: the replies list with range, select and go back (nothing changes), hire and the service appears, the error message when hiring again, and the provider's list of services with the demo provider account; record the results, including failures. **Result (2026-11-21):** all checks passed; hiring again shows "Esta solicitud ya no admite contratar prestadores." and hides the list. Gap: `/client` has no navigation links yet (pending CU-09 integration).

---

## Follow-up — OUTSIDE THE SCOPE OF THIS BRANCH

- [ ] T034 [Joel] **[OUT OF SCOPE OF THIS BRANCH — do not do it in `feature/CU-04-hire-provider`]** When the profile tables of CU-08 (client) and CU-02 (service provider) exist, add the full name and the phone of each party to the contact data shown after a hire (`ClientServiceItem`, `ProviderServiceItem` and their responses and screens), and the name to the replies list; the profile photo and the average rating of CU-02 and CU-06 for the comparison (RF-05) follow the same way. Own issue and branch; the account e-mail stays as the fallback identifier

---

## Dependencies & Execution Order

```
Phase 1 Setup (T001–T007)                      ← no blockers
  ├─ Phase 2 Changesets (T008–T012)              written now; applied for T029
  ├─ Phase 3 US1 backend (T013–T020)
  │    └─ Phase 4 US2/US3 backend (T021–T023)
  └─ Phase 5 US4 backend (T024–T027)
       └─ Phase 6 T028 build ──► T029–T030 end-to-end
Phase 7 Documents (T031–T033)                   ← no blockers (T033 done; T034 is outside this branch)

B-CU01-FE (CU-01 frontend in main)
  └─ Phase 8 (T036–T038)
       ├─ Phase 9 US1/US2/US3 (T039–T043)
       └─ Phase 10 US4 (T044–T045)
            └─ Phase 11 T046 ──► T047
```

### Within phases

- `HireProviderHandlerImpl.java` and its tests are edited by two stories: T017 → T021 and T020 → T022 are sequential.
- `GetServiceRequestRepliesQueryTests.java` is edited by T019 and T023: sequential.
- T012 (master changelog) waits for the four SQL files.
- Frontend: `index.ts`, `AppRoutes.tsx` are shared across stories: T043 → T045 are sequential.

### Parallel example (Joel, Phase 1)

```
T002 enums     T005 hire()     T007 DTOs      (T003 and T004 after T002)
```

---

## Implementation Strategy

### MVP (US1 + US3 backend, now)

1. Phase 1 and the code of Phase 3 and Phase 4 (T001–T023); changesets (T008–T012) written in parallel.
2. **Stop and validate**: `.\gradlew.bat build` passes (T028).
3. Phase 5 (US4), the end-to-end test (T029–T030) and Phase 7 next.

### Full delivery

1. Backend and documents complete and green.
2. When **B-CU01-FE** is in `main`: update the branch from `main` and do Phases 8 to 11.

---

## Notes

- `[US1]`–`[US4]` trace to the user stories of `spec.md`; the "no confirmation" scenario (US2, FA-01) has no backend write: it is covered by T023 and by the frontend going back (T042).
- Out of scope: creating replies (CU-03), validating the proposed fee against the range (CU-03), the status history (CU-05), cancelling a confirmed service (CU-15), payment (CU-16), profile data (CU-02, CU-08, CU-06) and availability (CU-14).
- Confirmed provisional parts: contact data (FR-017, follow-up T034) and the meaning of "not available" (FR-019, deferred to CU-14, gap 5). The notice to the provider is a self-refreshing list (FR-018).
- Do not commit; the engineer reviews and integrates.
