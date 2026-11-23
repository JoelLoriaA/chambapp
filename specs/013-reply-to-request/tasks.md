# Tasks: CU-03 — Reply to request

**Input**: Design documents from `specs/013-reply-to-request/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md)

**Owners**: Emanuel — all tasks, backend, frontend and documents

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit or push.

## Blockers and open questions (not tasks of CU-03)

No open questions and no blockers. Joel answered the three questions of the first version:

| Id | Answer | Where it landed |
|----|--------|-----------------|
| **Q-DECIMALS** | The fee accepts only whole colones, checked in the handler; the frontend field accepts only integers; the column is not changed | T031, T038 |
| **Q-DISMISSED** | A dismissal is definitive: replying afterwards gives 6001 | T032 |
| **Q-ANSWERED-LIST** | FA-04 is covered by the detail by id; no "my replies" list | T011, T017 |

Backend code, unit tests, changesets, documents and frontend (T001–T043) have **no blockers**: `user_accounts`, `service_requests`, `service_request_replies`, `HireProviderHandler`, the login and the frontend features `service-requests` and `service-hiring` are already in the branch. Repositories are mocked and entities are real.

Deferred, not a task: the scenario "Prestador con saldo pendiente mayor a ₡30 000" (depends on CU-17) and the profile filter by category, zone and `Active` status (CU-02, gap tied to #45).

---

## Phase 1: Setup — shared backend pieces (Emanuel)

- [X] T001 [Emanuel] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`, in a new block `// Replying 6000 - 6999` after the CU-04 block (`// Hiring 5000 - 5999`; move the `;` to the last constant): `REQUEST_NOT_AVAILABLE(6001, "La solicitud ya no está disponible")`, `REPLY_ALREADY_SENT(6002, "Ya respondió a esta solicitud")`, `FEE_OUT_OF_RANGE(6003, "La tarifa debe estar entre ₡{0} y ₡{1}")`, `REQUEST_ALREADY_REPLIED(6004, "No se puede descartar una solicitud que ya respondió")`, `FEE_NOT_WHOLE_AMOUNT(6005, "La tarifa debe ser un monto entero en colones")`; `REQUIRED_FIELDS (1002)` and `SERVICE_REQUEST_NOT_FOUND (4005)` are reused
- [X] T002 [P] [Emanuel] Create `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/ServiceRequestDismissalEntity.java` (`@Table(name = "service_request_dismissals")`; fields exactly as in `data-model.md`: `@ManyToOne(fetch = LAZY)` to `ServiceRequestEntity` (`request_id`, `updatable = false`), `providerId`, `createdAt` and `updatedAt` set in `@PrePersist` / `@PreUpdate`; public constructor `(request, providerId)`; protected no-arg constructor; getters only)
- [X] T003 [Emanuel] Repositories (no `@Repository`): create `persistence/repositories/ServiceRequestDismissalRepository.java` (`existsByRequestIdAndProviderId(UUID, UUID)`); add to `ServiceRequestRepository.java` `findWithLockById(UUID)` with `@Lock(LockModeType.PESSIMISTIC_WRITE)` and `findAvailableForProvider(UUID providerId)` with the `@Query` of `data-model.md`; add to `ServiceRequestReplyRepository.java` `findByRequestIdAndProviderId(UUID, UUID)` — depends on T002
- [X] T004 [P] [Emanuel] Create the DTO records without annotations: `api/request/ReplyToRequestRequest.java` (`BigDecimal proposedFee`) and in `api/responses/`: `AvailableServiceRequestResponse`, `AvailableServiceRequestDetailResponse`, `ProviderReplyResponse` with the fields of `data-model.md`

---

## Phase 2: Changesets (Emanuel) — written now

- [X] T005 [P] [Emanuel] Create `backend/src/main/resources/db/changelog/013-01-create-service-request-dismissals-table.sql` with the exact DDL of `data-model.md` (table with `created_at` and `updated_at`, `pk_`, `uq_service_request_dismissals_request_id_provider_id`, the two foreign keys, `idx_service_request_dismissals_provider_id`)
- [X] T006 [P] [Emanuel] Create `013-02-insert-demo-available-request.sql` as in `data-model.md`: one pending request of `andrea.chaves@correo.cr` (Reparación de urgencia, Cartago / Turrialba, no replies); no new account; the client is found by e-mail with the subquery `(SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr')`, **never by a fixed id**, because the id changes when the database is reset
- [X] T007 [Emanuel] Add two `<changeSet>` entries (author `earaya`, ids `013-01` and `013-02`, each with its `sqlFile` path under `db/changelog/`, the second with `context="demo"`) at the **end** of `backend/src/main/resources/db/changelog/db.changelog-master.xml`, after `014-04`; do not edit any existing changeset — depends on T005, T006

---

## Phase 3: US1 — Backend: list, open and reply (P1) 🎯 MVP (Emanuel)

**Goal**: the provider lists the pending requests it has not answered or dismissed, opens one and replies with a fee inside the saved range; the reply is a `PENDING` row of `service_request_replies`.

**Independent test**: the handler and query tests pass; with the backend running and the demo data, Jorge lists the demo request of `013-02`, replies, and the demo client sees the reply in CU-04's list.

- [X] T008 [US1] [Emanuel] Create `handlers/queries/availablerequests/GetAvailableServiceRequestsQuery.java` (`Result query(UUID providerId);` with `sealed interface Result { record Found(List<AvailableRequestItem> requests) }` and `record AvailableRequestItem(UUID id, String requestNumber, String categoryName, String provinceName, String cantonName, String description, BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt)`) — no address detail, no e-mail
- [X] T009 [US1] [Emanuel] Create `.../impl/GetAvailableServiceRequestsQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`, `ServiceRequestRepository.findAvailableForProvider`, one public method) — depends on T003, T008
- [X] T010 [US1] [Emanuel] Create `handlers/queries/availablerequests/GetAvailableServiceRequestQuery.java` (`Result query(UUID providerId, UUID requestId);` with `Available(AvailableRequestItem request)`, `AlreadyReplied(AvailableRequestItem request, ReplyItem reply)`, `NotAvailable`, `RequestNotFound`; `record ReplyItem(UUID id, BigDecimal proposedFee, String status, OffsetDateTime createdAt)`)
- [X] T011 [US1] [Emanuel] Create `.../impl/GetAvailableServiceRequestQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`): `findById` empty → `RequestNotFound`; `findByRequestIdAndProviderId` present → `AlreadyReplied` **before** the status check (FA-04 over FA-02); request not `PENDING` → `NotAvailable`; dismissed by the provider (`ServiceRequestDismissalRepository.existsByRequestIdAndProviderId`) → `NotAvailable` (the dismissal is definitive); otherwise `Available`; a request the provider already answered is opened through this detail (FA-04), there is no "my replies" list — depends on T003, T010
- [X] T012 [US1] [Emanuel] Create `api/controllers/AvailableServiceRequestQueriesController.java`: `@RequestMapping("/api/private/service-provider/service-requests")`, `@GetMapping` (list → `200`) and `@GetMapping("/{id}")` (`Available` → `200` with `reply = null`; `AlreadyReplied` → `200` with `reply`; `NotAvailable` → `400` 6001; `RequestNotFound` → `400` 4005); provider id from `SessionContextHolder.getSession().id()`; exhaustive `switch` without `default`; imports nothing from `persistence` — depends on T001, T004, T009, T011
- [X] T013 [US1] [Emanuel] Create `handlers/commands/replies/ReplyToRequestHandler.java` exactly as in `data-model.md` (`Command(UUID providerId, UUID requestId, BigDecimal proposedFee)`; `Result`: `Replied`, `MissingField`, `RequestNotFound`, `AlreadyReplied`, `NotAvailable`, `FeeOutOfRange`)
- [X] T014 [US1] [Emanuel] Create `handlers/commands/replies/impl/ReplyToRequestHandlerImpl.java`: `@Component`, constructor-injected `ServiceRequestRepository`, `ServiceRequestReplyRepository` and `ServiceRequestDismissalRepository`, `@Transactional`, single public method `handle`; happy path: `findWithLockById`, no earlier reply, request `PENDING`, `save(new ServiceRequestReplyEntity(request, providerId, proposedFee))` → `Replied` with status `PENDING`; the request is **not** modified — depends on T003, T013
- [X] T015 [US1] [Emanuel] Create `api/controllers/ReplyToRequestController.java`: `@RequestMapping("/api/private/service-provider/service-requests")`, `@PostMapping("/{id}/replies")`; `Replied` → `201` `ProviderReplyResponse`; `MissingField` → `400` `REQUIRED_FIELDS` with `params[0]` = `proposedFee`; `FeeNotWholeAmount` → `400` 6005; `RequestNotFound` → `400` 4005; `AlreadyReplied` → `400` 6002; `NotAvailable` → `400` 6001; `FeeOutOfRange` → `400` 6003 with `params` = min and max; exhaustive `switch` without `default` — depends on T001, T004, T014
- [X] T016 [US1] [Emanuel] Create `tests/handlers/queries/availablerequests/GetAvailableServiceRequestsQueryTests.java` (mock only repositories, real entities): `returnsTheRepositoryRowsWithZoneAndFeeRange`, `returnsEmptyListWhenNothingIsAvailable`, `itemNeverExposesTheAddressDetail` (the record has no such field; assert the mapped zone and range)
- [X] T017 [US1] [Emanuel] Create `tests/handlers/queries/availablerequests/GetAvailableServiceRequestQueryTests.java`: `pendingUnansweredRequestIsAvailable`, `answeredRequestShowsTheReply` (FA-04), `answeredRequestThatIsNoLongerPendingStillShowsTheReply`, `notPendingUnansweredRequestIsNotAvailable` (FA-02), `dismissedRequestIsNotAvailable`, `unknownRequestIsNotFound`
- [X] T018 [US1] [Emanuel] Create `tests/handlers/commands/replies/ReplyToRequestHandlerTests.java` (mock the two repositories; real entities; `save` returns its argument): `replySavesAPendingReplyWithTheProposedFee`, `replyDoesNotChangeTheRequestStatus`, `feeEqualToTheMinimumIsAccepted`, `feeEqualToTheMaximumIsAccepted`

**Checkpoint**: US1 backend complete.

---

## Phase 4: US2 + US3 — Backend: invalid replies (P1) (Emanuel)

**Goal**: nothing is saved in the FA-02, FA-03, FA-04 and FA-05 cases.

- [X] T019 [US2] [Emanuel] In `ReplyToRequestHandlerImpl.java` (same file as T014) add, in this order and never calling `save`: `proposedFee` null → `MissingField("proposedFee")` (FA-03, before touching the repositories); fee with decimals → `FeeNotWholeAmount` (T031); `findWithLockById` empty → `RequestNotFound`; reply of the provider exists → `AlreadyReplied`; request not `PENDING` after the lock → `NotAvailable` (FA-02); dismissal of the provider exists → `NotAvailable` (T032); fee < `request.getMinFee()` or > `request.getMaxFee()` → `FeeOutOfRange(minFee, maxFee)` (FA-05; the range saved in the request, never the category) — depends on T014
- [X] T020 [US2] [Emanuel] In `ReplyToRequestHandlerTests.java` (same file as T018; mock also `ServiceRequestDismissalRepository`) add: `missingFeeIsRejectedNamingTheField` (FA-03), `feeAboveTheMaximumIsRejectedWithTheRange` (₡50 000 over ₡20 000–₡45 000, FA-05), `feeBelowTheMinimumIsRejectedWithTheRange`, `rangeComesFromTheRequestNotFromTheCategory` (category fees changed after the request was created), `nothingIsSavedWhenTheFeeIsInvalid` — depends on T019
- [X] T021 [US3] [Emanuel] In the same test file add: `notPendingRequestIsNotAvailableAndSavesNothing` (hired and cancelled, FA-02), `statusIsCheckedAfterTheLock` (the lock method is the one called, `findById` never), `secondReplyOfTheSameProviderIsRejectedAndKeepsTheFirst` (FA-04), `unknownRequestIsNotFound` — depends on T019

---

## Phase 5: US4 — Backend: dismiss a request (P2) (Emanuel)

- [X] T022 [US4] [Emanuel] Create `handlers/commands/dismissals/DismissRequestHandler.java` exactly as in `data-model.md` (`Command(UUID providerId, UUID requestId)`; `Result`: `Dismissed`, `RequestNotFound`, `AlreadyReplied`, `NotAvailable`)
- [X] T023 [US4] [Emanuel] Create `handlers/commands/dismissals/impl/DismissRequestHandlerImpl.java` (`@Component`, `@Transactional`, `ServiceRequestRepository`, `ServiceRequestReplyRepository`, `ServiceRequestDismissalRepository`; single public method): in order `findWithLockById` empty → `RequestNotFound`; reply of the provider exists → `AlreadyReplied`; request not `PENDING` after the lock → `NotAvailable`; `existsByRequestIdAndProviderId` → `Dismissed` without saving; otherwise `save(new ServiceRequestDismissalEntity(request, providerId))` → `Dismissed`; never creates a reply — depends on T003, T022
- [X] T024 [US4] [Emanuel] Create `api/controllers/DismissRequestController.java`: `@PostMapping("/{id}/dismissals")` under `/api/private/service-provider/service-requests`; `Dismissed` → `204`; `RequestNotFound` → `400` 4005; `AlreadyReplied` → `400` 6004; `NotAvailable` → `400` 6001 — depends on T001, T023
- [X] T025 [US4] [Emanuel] Create `tests/handlers/commands/dismissals/DismissRequestHandlerTests.java`: `dismissSavesOneDismissalAndNoReply` (FA-01), `dismissingTwiceKeepsOneDismissal`, `answeredRequestCannotBeDismissed`, `notPendingRequestCannotBeDismissed`, `statusIsCheckedAfterTheLock`, `unknownRequestIsNotFound`, `dismissalDoesNotChangeTheRequestStatus`

---

## Phase 6: Backend verification (Emanuel)

- [X] T026 [Emanuel] Run `.\gradlew.bat build` from `backend/`: Checkstyle (no magic numbers: use constants in handlers and tests), ArchUnit and all tests must pass; fix code, never change the rules
- [X] T027 [Emanuel] With the database up and the changesets applied (including the demo context), run the backend and check with the demo accounts (`POST /api/public/auth/login` as `jorge.brenes@correo.cr` and as `andrea.chaves@correo.cr`): the list of Jorge shows the request of `013-02` and not the one he already answered (014-04); the detail has no address; the reply with ₡30 000 returns `201` and Andrea sees it in `GET …/service-requests/{id}/replies`; ₡50 000 and no fee are rejected; a second reply is rejected; dismissing removes the request from the list; a client token gets `403` on every route — record the result
- [X] T028 [Emanuel] Check the applied schema: `UNIQUE (request_id, provider_id)` on `service_request_dismissals` rejects a duplicate, both foreign keys reject unknown ids, and `service_request_replies` and `service_requests` are unchanged — record the result

---

## Phase 7: Documents (Emanuel) — no blockers

- [X] T029 [Emanuel] Update with this spec's decisions, following the existing format of each file, and check the three agree: (a) `docs/03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md`: availability without the provider profile (any category and zone) as provisional, FA-01 with the dismissal table and the rule that an answered request cannot be dismissed, FA-05 validated against the range saved in the request, FA-02 with the status re-validated after the lock, the balance case deferred to CU-17, the notice as a list that refreshes itself every 5 seconds (decision 4e of #34), provider and client identified by e-mail until the profile exists, the fee in whole colones, the dismissal as definitive (a later reply gives "La solicitud ya no está disponible"), FA-04 covered by the detail by id without a "my replies" list; (b) `docs/04-pruebas/CU-03-responder-a-solicitud-disponible.feature`: a provisional-coverage comment on the main-flow scenario (Kevin and Esteban cannot be tested until CU-02) in the style of CU-04's FA-03 comment (`# Cobertura provisional: …`) and a `# Diferido: depende de CU-17` comment on the balance scenario; (c) `docs/07-construccion/brechas-de-requerimientos.md`: a new row for the temporary availability rule, linked to #45, with decision "Diferida" and the justification, a new row for the deferred balance scenario (CU-17), and a new row for the notice to the provider (RF-03 asks for a notification in under 30 seconds; the construction uses the list that refreshes itself every 5 seconds, decision 4e of #34, with push or e-mail outside the core), each with its decision, justification, issue and artifacts updated, in the same style as the existing rows; do not touch the other rows
- [X] T030 [Emanuel] Update `docs/05-diseno/` only if the code changes the design: add `service_request_dismissals` to the data documents that list the tables and the new routes to the architecture document, following the existing format

---

## Phase 8: Frontend (Emanuel) — no blockers

- [X] T033 [P] [Emanuel] Create `frontend/src/features/service-replies/types/service-replies.types.ts` with the types of `data-model.md`; no `any`
- [X] T034 [Emanuel] Create `frontend/src/features/service-replies/api/service-replies.service.ts` using `doGet`/`doPost` of `services/http.service.ts` (do not re-create them): `getAvailableServiceRequests()`, `getAvailableServiceRequest(id)`, `replyToRequest(id, request)` (`POST …/replies`), `dismissRequest(id)` (`POST …/dismissals`) — depends on T033
- [X] T035 [P] [Emanuel] Create `hooks/useAvailableServiceRequests.ts` (`useQuery`, key `['available-requests']`, `refetchInterval: 5000` so new requests appear without reloading: this list is the provider's notice) and `hooks/useAvailableServiceRequest.ts` (key `['available-requests', id]`) — depends on T034
- [X] T036 [P] [Emanuel] Create `hooks/useReplyToRequest.ts` and `hooks/useDismissRequest.ts` (`useMutation`; on success invalidate `['available-requests']`) — depends on T034
- [X] T037 [P] [Emanuel] Create `components/AvailableRequestList/AvailableRequestList.tsx` and `.module.css`: presentational; props `requests`; row with number, category, zone ("provincia, cantón"), description, range `₡20 000 a ₡45 000` and a link to the detail; Spanish empty message when there are none; no address detail
- [X] T038 [P] [Emanuel] Create `components/ReplyForm/ReplyForm.tsx` and `.module.css`: presentational; props `request`, `reply`, `isSubmitting`, `error`, `onSubmit(fee)`, `onDismiss()`; shows category, zone, description and the range; with `reply = null` a fee field plus "Enviar respuesta" and "Descartar solicitud"; with a reply it shows "Ya respondió con ₡30 000" and no form (FA-04); the fee field accepts only whole numbers (`inputMode="numeric"`, digits only, no decimal separator; anything else is not typed or pasted), and the other validations are the server's (FA-03, FA-05 and 6005 messages come from the API)
- [X] T039 [Emanuel] Create `frontend/src/pages/AvailableServiceRequestsPage/AvailableServiceRequestsPage.tsx` (container for `SERVICE_PROVIDER`, title `Solicitudes disponibles`, loading and error states with `getErrorMessage`) and `pages/AvailableServiceRequestPage/AvailableServiceRequestPage.tsx` (container: detail, reply, dismiss; after sending shows "Su respuesta fue enviada"; after dismissing goes back to the list; a 6001 error shows the unavailable message with a link back); both import only from `@/features/service-replies` — depends on T035–T038
- [X] T040 [Emanuel] Create `features/service-replies/index.ts` (named exports, `export type` for types) and add to `routes/AppRoutes.tsx` the routes `/service-provider/available-requests` and `/service-provider/available-requests/:id` with the provider role guard; add a link "Solicitudes disponibles" in `ServiceProviderHomePage.tsx` — depends on T039
- [X] T041 [Emanuel] Show the amounts as `₡` with a space as thousands separator (reuse the existing formatter of `service-hiring` through a shared util if one exists in `utils/`; otherwise a small local function; `service-replies` imports from no other feature)

## Phase 9: Frontend verification (Emanuel)

- [X] T042 [P] [Emanuel] Run `npm run build` and `npm run lint` from `frontend/` (run `npm install` first if `node_modules` is missing): no errors and no warnings; `features/service-replies/` imports from no other feature
- [X] T043 [Emanuel] With the backend running, log in as the demo provider and check in the browser: the list with the demo request, the detail without address, a fee out of range (message with the range), an empty fee (message), the field refusing decimals, a reply to a dismissed request opened by its address (unavailable message), a valid reply (confirmation, request leaves the list), the already-answered view, dismiss, and the list refreshing when a request is created from the client account

---

## Tasks from Joel's answers (no blockers)

- [X] T031 [US2] [Emanuel] Whole colones only (FR-020): in `ReplyToRequestHandlerImpl.java` reject a fee with decimals (`proposedFee.stripTrailingZeros().scale() > 0`; `30000` and `30000.00` are accepted) with `Result.FeeNotWholeAmount` before any repository call and right after the missing-fee check, never calling `save`; the `NUMERIC(12, 2)` column is not changed; tests in `ReplyToRequestHandlerTests.java`: `feeWithDecimalsIsRejectedAndSavesNothing` (₡30 000,50), `wholeFeeWithTrailingZerosIsAccepted` (`30000.00`) — depends on T001 (6005), T019
- [X] T032 [US4] [Emanuel] Definitive dismissal (FR-021): in `ReplyToRequestHandlerImpl.java` return `NotAvailable` (6001) when `ServiceRequestDismissalRepository.existsByRequestIdAndProviderId` is true, after the status check and before the range check, never calling `save`; the detail query already returns `NotAvailable` for a dismissed request (T011); tests: `replyAfterDismissalIsNotAvailableAndSavesNothing` in `ReplyToRequestHandlerTests.java` and `dismissedRequestIsNotAvailable` in `GetAvailableServiceRequestQueryTests.java` (T017) — depends on T003, T019

---

## Implementation Strategy

### MVP (US1 + US2 + US3 backend, now)

1. Phase 1 and the code of Phases 3 and 4 (T001–T021, plus T031 and T032); changesets (T005–T007) in parallel.
2. **Stop and validate**: `.\gradlew.bat build` passes (T026).
3. Phase 5 (US4), the end-to-end test (T027–T028) and Phase 7 next.

### Full delivery

1. Backend and documents complete and green.
2. Frontend (Phases 8 and 9).
3. T031 and T032 (already unblocked) are done with the backend, before T026.

---

## Notes

- `[US1]`–`[US4]` trace to the user stories of `spec.md`.
- Out of scope: the profile filter (CU-02, gap tied to #45), the pending-balance rule (CU-17, deferred), hiring and the service (CU-04), editing or withdrawing a reply, undoing a dismissal, a "my replies" list, push or e-mail notices, name and phone of the parties.
- Not touched: `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig`, `GlobalExceptionHandler`, `.env` files and every existing changeset.
- Do not commit or push; the engineer reviews and integrates.
