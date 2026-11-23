# Tasks: CU-10 — Review and verify provider profiles

**Input**: Design documents from `specs/020-verify-provider/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md)

**Owner**: Paolo — all tasks, backend, frontend and documents

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit or push.

## Blockers and open questions (not tasks of CU-10)

No open questions. Two blockers outside this branch:

| Id | Blocker | Where it landed |
|----|---------|-----------------|
| **B-CU02-MERGE** | CU-02 (`feature/CU-02-register-provider`) must be in `main` before this PR, or both merge together: `provider_profiles`, `ProviderProfileEntity`, `ProviderProfileStatus` and `ProviderProfileRepository` come from it. The branch already carries the merge commit `6adfb6b` | Engineer's decision; no code change |
| **B-DEMO** | The end-to-end test (T025) needs one `PENDING_VERIFICATION` profile. Either the demo profile of `012-02` (CU-02's next batch) or Mario Solís registered with `POST /api/public/auth/register/service-provider` once CU-02's registration handler is in | T025 |

Backend code, unit tests, the changeset, the documents and the frontend (T001–T041) have **no blockers**. Repositories are mocked and entities are real.

---

## Phase 1: Setup — schema and shared backend pieces (Paolo)

- [ ] T001 [Paolo] Create `backend/src/main/resources/db/changelog/020-01-add-verification-decision-columns.sql` with the `ALTER TABLE` of `data-model.md`: `decided_at TIMESTAMPTZ NULL`, `decided_by UUID NULL` and `fk_provider_profiles_decided_by` → `user_accounts (id)`; no index, no `DEFAULT`
- [ ] T002 [Paolo] Add to the end of `backend/src/main/resources/db/changelog/db.changelog-master.xml`, after `012-01`, the `<changeSet id="020-01" author="paolo1698">` with its `sqlFile path="db/changelog/020-01-add-verification-decision-columns.sql"`; do not edit any existing changeset — depends on T001
- [ ] T003 [P] [Paolo] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`, in a new block `// Provider verification 8000 - 8999` after `// Provider profile 7000 - 7999` (move the `;` to the last constant): `PROVIDER_PROFILE_NOT_PENDING(8001, "El perfil ya fue verificado y no se puede aprobar ni rechazar de nuevo")` and `REASON_TOO_LONG(8002, "El motivo no puede tener más de 500 caracteres")`; `REQUIRED_FIELDS (1002)` and `PROVIDER_PROFILE_NOT_FOUND (7004)` are reused
- [ ] T004 [Paolo] In `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/ProviderProfileEntity.java` add, exactly as in `data-model.md`: the three `IDENTIFICATION_*_DIGITS` constants, the fields `decidedAt` (column `decided_at`) and `decidedBy` (column `decided_by`), `isPendingVerification()`, `approve(UUID)`, `reject(String, UUID)`, the private `registerDecision(UUID)`, `formattedIdentificationNumber()` and the two getters; change nothing already there (constructor, `@ManyToMany`, existing getters) — no setter may be added; **no `updatable = false` on `decided_at` or `decided_by`, nor on `status`, `rejection_reason` or `updated_at`**: the decision is an `UPDATE` over a row CU-02 inserted, so those columns must stay writable, and `updatable = false` stays only where CU-02 already has it (`account_id`, `identification_number`, `created_at`) — depends on T001
- [ ] T005 [Paolo] In `backend/src/main/java/cr/ac/ucr/chambapp/persistence/repositories/ProviderProfileRepository.java` add `findWithLockById(UUID)` with `@Lock(LockModeType.PESSIMISTIC_WRITE)` and `findPendingForVerification()` with the JPQL of `data-model.md` (`JOIN FETCH` on both sets, `ORDER BY p.createdAt ASC, p.id ASC`); keep the three methods of CU-02 — depends on T004

---

## Phase 2: US1 and US2 — Backend: list and detail (P1) 🎯 MVP (Paolo)

**Goal**: the Administrator lists the pending profiles oldest first with name, identification, e-mail, phone, categories and cantons, and opens one profile with its full detail.

**Independent test**: `GetPendingProviderProfilesQueryTests` and `GetProviderProfileQueryTests` pass; with the demo data, `GET /api/private/admin/provider-profiles` returns Mario before Daniela and the detail of Mario shows "1-0000-0002", his e-mail, phone, category and cantons.

- [ ] T006 [P] [US1] [Paolo] Create `api/request/RejectProviderProfileRequest.java` (`record RejectProviderProfileRequest(String reason)`, no annotations) and in `api/responses/`: `PendingProviderProfileResponse` and `ProviderProfileDetailResponse` with the fields of `data-model.md`
- [ ] T007 [US1] [Paolo] Create `handlers/queries/verification/GetPendingProviderProfilesQuery.java` exactly as in `data-model.md` (`Result query();`, `Found(List<PendingProfileItem>)`, the item with id, fullName, formatted identification, email, phone, categoryNames, coverageCantons and registeredAt) — no `persistence` class in the contract
- [ ] T008 [US1] [Paolo] Create `handlers/queries/verification/impl/GetPendingProviderProfilesQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`, `ProviderProfileRepository` and `UserAccountRepository`; one public method): `findPendingForVerification()`; if empty → `Found(List.of())`; `findAllById` **once** with every account id; map each profile with its account; a profile whose account is missing (`fk` prevents it) is skipped rather than throwing; cantons formatted `"Provincia, Cantón"` — depends on T005, T007
- [ ] T009 [US1] [Paolo] Create `api/controllers/PendingProviderProfileQueriesController.java`: `@RestController @RequestMapping("/api/private/admin/provider-profiles")`, one `@GetMapping` returning `ResponseEntity<List<PendingProviderProfileResponse>>`; exhaustive `switch` without `default`; imports nothing from `persistence` — depends on T006, T008
- [ ] T010 [US2] [Paolo] Create `handlers/queries/verification/GetProviderProfileQuery.java` exactly as in `data-model.md` (`Result query(UUID profileId);`, `Found(ProviderProfileDetail)`, `ProfileNotFound`)
- [ ] T011 [US2] [Paolo] Create `handlers/queries/verification/impl/GetProviderProfileQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`): `ProviderProfileRepository.findById`, account with `UserAccountRepository.findById`; missing profile **or** missing account → `ProfileNotFound`; read `getCategories()` and `getCoverageCantons()` inside the transaction; format the identification and the cantons; never call `getBankAccountIban()` — depends on T005, T010
- [ ] T012 [US2] [Paolo] Create `api/controllers/ProviderProfileReviewQueriesController.java` under the same `@RequestMapping`: `@GetMapping("/{id}")`; `Found` → `200` `ProviderProfileDetailResponse`; `ProfileNotFound` → `400` 7004 with the session's `correlationId()` — depends on T006, T011
- [ ] T013 [US1] [Paolo] Create `tests/handlers/queries/verification/GetPendingProviderProfilesQueryTests.java` (mock only the two repositories; real entities, including `UserAccountEntity` with the role constructor): `returnsPendingProfilesInRepositoryOrder`, `eachItemCarriesTheNameEmailAndPhoneFromTheAccount`, `eachItemCarriesTheCategoriesAndTheCoverageCantons`, `returnsEmptyListWhenNothingIsPending`, `itemNeverExposesTheBankAccount` — depends on T008
- [ ] T014 [US2] [Paolo] Create `tests/handlers/queries/verification/GetProviderProfileQueryTests.java` (fully qualified name of this query in the imports, because CU-02 has another `GetProviderProfileQuery` in `handlers.queries.providers`): `returnsTheIdentificationFormattedWithHyphens`, `returnsCategoriesAndCantonsWithProvince`, `returnsTheRejectionReasonOfARejectedProfile`, `neverExposesTheBankAccount`, `unknownProfileIsNotFound`, `aProfileOfAnotherStatusIsStillFound` — depends on T011

**Checkpoint**: US1 and US2 backend complete.

---

## Phase 3: US3 and US4 — Backend: approve and reject (P1) (Paolo)

**Goal**: approving leaves the profile `ACTIVE` and the reason empty; rejecting leaves it `REJECTED` with the trimmed reason; both record who and when and refuse a profile that is not pending.

- [ ] T015 [US3] [Paolo] Create `handlers/commands/verification/ApproveProviderProfileHandler.java` exactly as in `data-model.md` (`Command(UUID profileId, UUID administratorId)`, `Result`: `Approved`, `ProfileNotFound`, `ProfileNotPending`, and the shared `ProviderProfileSummary` record) — no `persistence` class in the contract
- [ ] T016 [US3] [Paolo] Create `handlers/commands/verification/impl/ApproveProviderProfileHandlerImpl.java` (`@Component`, `@Transactional`, `ProviderProfileRepository` and `UserAccountRepository`, one public method `handle`): `findWithLockById` empty → `ProfileNotFound`; `!isPendingVerification()` → `ProfileNotPending(status.name())`; `approve(administratorId)` and build the summary from the entity and its account — depends on T004, T005, T015
- [ ] T017 [US3] [Paolo] Create `api/controllers/ApproveProviderProfileController.java` under `/api/private/admin/provider-profiles`: `@PostMapping("/{id}/approval")` with no body; `Approved` → `200` `ProviderProfileDetailResponse`; `ProfileNotFound` → `400` 7004; `ProfileNotPending` → `400` 8001; administrator id from `SessionContextHolder.getSession().id()` — depends on T003, T006, T016
- [ ] T018 [US4] [Paolo] Create `handlers/commands/verification/RejectProviderProfileHandler.java` exactly as in `data-model.md` (`Command(UUID profileId, UUID administratorId, String reason)`, `Result`: `Rejected`, `MissingField`, `ReasonTooLong`, `ProfileNotFound`, `ProfileNotPending`)
- [ ] T019 [US4] [Paolo] Create `handlers/commands/verification/impl/RejectProviderProfileHandlerImpl.java` (`@Component`, `@Transactional`, one public method, `MAX_REASON_LENGTH = 500`): `reason` null or blank after `strip()` → `MissingField("reason")` **before any repository call** (FA-02); length above the limit → `ReasonTooLong(MAX_REASON_LENGTH)`; `findWithLockById` empty → `ProfileNotFound`; not pending → `ProfileNotPending`; `reject(trimmedReason, administratorId)` → `Rejected` — depends on T004, T005, T018
- [ ] T020 [US4] [Paolo] Create `api/controllers/RejectProviderProfileController.java`: `@PostMapping("/{id}/rejection")` with `@RequestBody RejectProviderProfileRequest`; `Rejected` → `200` `ProviderProfileDetailResponse`; `MissingField` → `400` `REQUIRED_FIELDS` with `params[0]` = the field; `ReasonTooLong` → `400` 8002 with `params[0]` = the limit; `ProfileNotFound` → `400` 7004; `ProfileNotPending` → `400` 8001; exhaustive `switch` — depends on T003, T006, T019
- [ ] T021 [US3] [Paolo] Create `tests/handlers/commands/verification/ApproveProviderProfileHandlerTests.java`: `pendingProfileIsApprovedAndTheReasonIsCleared`, `approvedProfileKeepsTheDecisionAuthorAndMoment`, `alreadyApprovedProfileIsNotPending`, `alreadyRejectedProfileIsNotPending`, `unknownProfileIsNotFound`, `decisionUsesTheLockQuery` (`verify(repository).findWithLockById`, `never()` `findById`) — depends on T016
- [ ] T022 [US4] [Paolo] Create `tests/handlers/commands/verification/RejectProviderProfileHandlerTests.java`: `missingReasonIsRejectedNamingTheField`, `blankReasonIsRejectedAfterTrimming`, `reasonOfExactlyTheLimitIsAccepted`, `reasonAboveTheLimitIsRejectedWithTheLimit`, `pendingProfileIsRejectedWithTheTrimmedReason`, `rejectedProfileKeepsTheDecisionAuthorAndMoment`, `alreadyDecidedProfileIsNotPending`, `unknownProfileIsNotFound`, `missingReasonIsCheckedBeforeTheLock` (`verifyNoInteractions(repository)`), `decisionUsesTheLockQuery` — depends on T019

---

## Phase 4: Backend verification (Paolo)

- [ ] T023 [Paolo] Run `.\gradlew.bat build` from `backend/`: Checkstyle (no magic numbers; constants in handlers and tests), ArchUnit and all tests must pass; fix the code, never change the rules
- [ ] T024 [Paolo] With the database up and the changesets applied, check the schema: `provider_profiles` has `decided_at` and `decided_by`, the foreign key rejects an unknown Administrator id, `012-01` is unchanged, and no other difference appears — record the result
- [ ] T025 [Paolo] With the backend running, run the `.feature` scenarios by hand with an `ADMIN` token: list order, detail, approval, rejection with reason, rejection without a reason (null, empty, only spaces), rejection of a 501-character reason, a second decision on the same profile, an unknown id, a `CLIENT` token → `403`, no token → `401`; record the results, including failures, in `docs/08-resultados-de-pruebas/resultados-pruebas.md` — depends on T023

---

## Phase 5: Frontend (Paolo)

- [ ] T026 [P] [Paolo] Create `frontend/src/features/provider-verification/types/provider-verification.types.ts` with `PendingProviderProfile`, `ProviderProfileDetail` and `RejectProviderProfileRequest` mirroring the DTOs; no `any`
- [ ] T027 [Paolo] Create `features/provider-verification/api/provider-verification.service.ts` with `doGet`/`doPost` of `services/http.service.ts`: `getPendingProviderProfiles()`, `getProviderProfileDetail(id)`, `approveProviderProfile(id)` (`POST …/approval` with no body), `rejectProviderProfile(id, request)` (`POST …/rejection`) — depends on T026
- [ ] T028 [P] [Paolo] Create `hooks/usePendingProviderProfiles.ts` (key `['pending-provider-profiles']`) and `hooks/useProviderProfileDetail.ts` (key `['provider-profile', id]`), both with `retry: false` — depends on T027
- [ ] T029 [P] [Paolo] Create `hooks/useApproveProviderProfile.ts` and `hooks/useRejectProviderProfile.ts` (`useMutation`; on success invalidate `['pending-provider-profiles']` and `['provider-profile', id]`) — depends on T027
- [ ] T030 [P] [Paolo] Create `components/PendingProviderProfileList/PendingProviderProfileList.tsx` and `.module.css`: presentational, props `profiles`; one row per profile with name, formatted identification, e-mail, phone, categories, cantons, registration date and a link to the review; the Spanish empty message of FA-03 when there are none
- [ ] T031 [P] [Paolo] Create `components/ProviderProfileDetail/ProviderProfileDetail.tsx` and `.module.css`: presentational, props `profile`, `onApprove`, `errorMessage`, `children` (the rejection form); shows every field of the detail plus the status and, when rejected, the reason; hides the decision controls when the status is not `PENDING_VERIFICATION`
- [ ] T032 [P] [Paolo] Create `components/RejectionForm/RejectionForm.tsx` and `.module.css`: presentational, props `reason`, `error`, `isSubmitting`, `onChange`, `onCancel`, `onSubmit`; a `textarea` with `maxLength={500}` and a `n/500` counter; server messages (FA-02, 8002) arrive through `error`
- [ ] T033 [Paolo] Create `pages/PendingProviderProfilesPage/PendingProviderProfilesPage.tsx` (container: title `Perfiles pendientes de verificación`, loading and error states with `getErrorMessage`, the list) — depends on T028, T030
- [ ] T034 [Paolo] Create `pages/ProviderProfileReviewPage/ProviderProfileReviewPage.tsx` (container: detail, approve with a confirmation, reject through `RejectionForm`, `isPending`/`isError` states, goes back to the list after a decision) — depends on T029, T031, T032
- [ ] T035 [Paolo] Create `features/provider-verification/index.ts` (named exports, `export type` for the types) and add to `routes/AppRoutes.tsx` the routes `/admin/provider-profiles` and `/admin/provider-profiles/:id` inside the existing `ADMIN` guard; add a link "Perfiles pendientes de verificación" in the `/admin/*` landing — depends on T033, T034

---

## Phase 6: Frontend verification (Paolo)

- [ ] T036 [P] [Paolo] Run `npm run build` and `npm run lint` from `frontend/` (run `npm install` first if `node_modules` is missing): no errors and no warnings; `features/provider-verification/` imports from no other feature
- [ ] T037 [Paolo] With the backend running, log in as the demo Administrator and check in the browser: the link from the home, the list in order with the FA-03 message when empty, a detail with every field, approval (back to the list, profile gone), rejection with a reason, rejection with an empty reason, the counter stopping at 500, and a `CLIENT` session that cannot reach `/admin/provider-profiles`

---

## Phase 7: Documents (Paolo)

- [ ] T038 [Paolo] Update `docs/03-casos-de-uso/CU-10-verificar-prestador.md` with this spec's decisions, keeping its format: the review uses name, identification, e-mail, phone, categories and cantons instead of the photographs, with a note that comparing with the document is provisional (brecha 12); no notification, the provider reads its status (brecha 14); FA-02 extended to a reason of only spaces; the 500-character limit and the trimming; the decision is final (no undo); the pessimistic lock and the "solo un perfil pendiente" rule; the audit of the decision; the postcondition that an approved profile starts matching requests through CU-02 and a rejected one does not
- [ ] T039 [Paolo] Update `docs/04-pruebas/CU-10-verificar-prestador.feature`: replace the steps about the photographs with the declared data (name, identification, e-mail, phone, categories, cantons), add the scenarios of a reason of only spaces, a reason above 500 characters, a second decision by another Administrator and an unknown profile, and add the provisional-coverage comments in the style of CU-04 and CU-03 (`# Cobertura provisional: no hay fotografías (CU-02 no las pide, brecha 12) …` and `# … sin notificación: el resultado se ve en el perfil del prestador (brecha 14)`)
- [ ] T040 [Paolo] Add the two new rows to `docs/07-construccion/brechas-de-requerimientos.md` (the photographs and the notifications, with the numbers the spec cites, 12 and 14) in the style of the existing rows, each with how it was detected, decision "Diferida", justification, issue and artifacts updated; if a number is already taken, renumber and fix the text of T038–T039; do not touch the other rows
- [ ] T041 [Paolo] Update, only if the code changes them: `docs/05-diseno/lineamientos-backend.md` section 9 (`Matriz de permisos rol × ruta`: four new rows for `/api/private/admin/provider-profiles…`) and the sentence that says there are no routes under `/api/private/service-provider/` **only if** CU-02 already added them; nothing else in `docs/05-diseno/`

---

## Implementation Strategy

### MVP (US1 to US4 backend, now)

1. Phase 1 and the code of Phases 2 and 3 (T001–T022), changeset first.
2. **Stop and validate**: `.\gradlew.bat build` passes (T023).
3. Phase 4 against the database (T024–T025) once a `PENDING_VERIFICATION` profile exists.

### Full delivery

1. Backend green and checked.
2. Frontend (Phases 5 and 6).
3. Documents (Phase 7) before the pull request.

---

## Notes

- `[US1]`–`[US4]` trace to the user stories of `spec.md`; FA-02 and the edge cases are covered inside US4.
- Out of scope: photographs, notifications, editing a profile, undoing a decision, re-submitting a rejected profile, IBAN display or validation, availability (CU-14), pagination.
- Not touched: `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig`, `GlobalExceptionHandler`, `.env` files and every existing changeset.
- The two `GetProviderProfileQuery` interfaces (CU-02 and CU-10) are distinct; tests use the fully qualified name when both are in scope.
- Do not commit or push; the engineer reviews and integrates.
