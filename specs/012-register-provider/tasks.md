# Tasks: CU-02 — Register provider

**Input**: Design documents from `specs/012-register-provider/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md)

**Owners**: Emanuel — all tasks, backend, frontend and documents

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit or push.

## Blockers (not tasks of CU-02)

| Id | Item | Blocks |
|----|------|--------|
| **B-CU08** | CU-08 (`origin/feature/CU-08-register-client`, #75) is not in `main`. Needed: changeset `018-02`, `UserAccountEntity` with `fullName` and `phone`, `UserAccountRepository.existsByEmail` / `existsByPhone`, and `ErrorCode` 1004, 1005, 1006, 2003, 2004. Do **not** merge from this spec run; the engineer merges CU-08 into `main` (or into this branch) first | T015–T026 (registration), T028 (end-to-end), T029 |

Tasks that do **not** depend on CU-08 (T001–T014, T020, T027 for those parts, T030–T041) can start now: `user_accounts`, `service_requests`, the catalog, `service_categories`, CU-03's handlers and the login are already in `main`. Repositories are mocked and entities are real in unit tests.

CU-10 (Paolo) depends on `provider_profiles` and on `GET /api/private/service-provider/profile`, both owned by CU-02.

Deferred, not tasks: photos (gap 12), availability (CU-14, gap 5), DIMEX (gap 13), the Admin's pending list and the approval or rejection of the profile (CU-10), editing the profile, the pending-balance filter (CU-17).

---

## Phase 1: Setup — shared backend pieces (Emanuel)

- [x] T001 [Emanuel] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`, in a new block `// Provider profile 7000 - 7999` after the last block (move the `;` to the last constant): `INVALID_IDENTIFICATION_FORMAT(7001, "El número de cédula debe tener 9 dígitos")`, `IDENTIFICATION_ALREADY_IN_USE(7002, "El número de identificación ya está registrado")`, `INVALID_IBAN_FORMAT(7003, "La cuenta IBAN debe iniciar con CR seguido de 20 dígitos")`, `PROVIDER_PROFILE_NOT_FOUND(7004, "No tiene un perfil de prestador registrado")`. The 1004–1006 and 2003–2004 codes come from CU-08 (B-CU08): do not define them here
- [x] T002 [P] [Emanuel] Create in `persistence/model/` `ProviderProfileStatus.java` (`PENDING_VERIFICATION`, `ACTIVE`, `REJECTED`) and `ProviderProfileEntity.java` (`@Table(name = "provider_profiles")`; fields exactly as in `data-model.md`: `accountId` and `identificationNumber` with `updatable = false`, `@ManyToMany(fetch = LAZY) @JoinTable` for `categories` (`provider_categories`: `profile_id`, `category_id`) and `coverageCantons` (`provider_coverage_cantons`: `profile_id`, `canton_id`), `createdAt` and `updatedAt` in `@PrePersist` / `@PreUpdate`; public constructor sets `PENDING_VERIFICATION`; protected no-arg constructor; getters only; `bankAccountLast4()` returns the last 4 characters; no setter for status or reason: CU-10 adds the behavior)
- [x] T003 [Emanuel] Repositories (no `@Repository`): create `persistence/repositories/ProviderProfileRepository.java` (`existsByIdentificationNumber`, `findByAccountId`, `providerMatchesRequest` with the `@Query` of `data-model.md`); replace the `@Query` of `ServiceRequestRepository.findAvailableForProvider(UUID)` with the one of `data-model.md` (adds the `EXISTS` of the active profile with the category and the canton; keeps the `NOT EXISTS` of replies and dismissals and the order) — depends on T002
- [x] T004 [P] [Emanuel] Create the DTO records without annotations: `api/request/RegisterServiceProviderRequest.java` and in `api/responses/`: `RegisterServiceProviderResponse`, `ProviderProfileResponse`, `PublicServiceCategoryResponse` with the fields of `data-model.md`

---

## Phase 2: Changesets (Emanuel) — written now

- [x] T005 [P] [Emanuel] Create `backend/src/main/resources/db/changelog/012-01-create-provider-profile-tables.sql` with the exact DDL of `data-model.md` (three tables with `created_at` and `updated_at`, `pk_`, the `uq_`, `fk_` and `ck_` constraints, and the indexes `idx_provider_profiles_status`, `idx_provider_categories_category_id`, `idx_provider_coverage_cantons_canton_id`)
- [x] T006 [P] [Emanuel] Create `012-02-insert-demo-provider-profile.sql` as in `data-model.md`: an `ACTIVE` profile for `jorge.brenes@correo.cr` (cédula `100000001`, IBAN `CR01510000000012340912`), the category "Reparación de urgencia" and the cantons Paraíso, Oreamuno and Turrialba of Cartago; account, category and cantons found by e-mail and by name with joins or subqueries, **never by a fixed id**, because the ids change when the database is reset; it does not create Mario Solís
- [x] T007 [Emanuel] Add two `<changeSet>` entries (author `earaya`, ids `012-01` and `012-02`, each with its `sqlFile` path under `db/changelog/`, the second with `context="demo"`) to `backend/src/main/resources/db/changelog/db.changelog-master.xml`; do not edit any existing changeset. **The order of the includes in the file is set when the pull request is opened**, after the other branches' changesets are known (the demo needs `014-04` before it and `012-01` before it) — depends on T005, T006

---

## Phase 3: US4 + US5 — Backend: matching rule and profile status (P1) (Emanuel)

**Goal**: only an `ACTIVE` provider whose categories and cantons include the request's sees it, opens it, answers it or dismisses it; the provider can read its own profile status.

**Independent test**: the handler and query tests pass; with the demo data Jorge still lists, answers and dismisses the demo requests of `013-02` and `014-04`, and a provider without a profile gets nothing.

- [x] T008 [US5] [Emanuel] In `handlers/queries/availablerequests/impl/GetAvailableServiceRequestQueryImpl.java` inject `ProviderProfileRepository` and, in the step of "not pending or dismissed", also return `NotAvailable` when `!providerMatchesRequest(providerId, request.getCategory().getId(), request.getCanton().getId())`; the order stays: not found → replied (FA-04, shows the reply) → not available → available; no new `Result` variant — depends on T003
- [x] T009 [US5] [Emanuel] In `handlers/commands/replies/impl/ReplyToRequestHandlerImpl.java` inject `ProviderProfileRepository` and add the same condition to the "not pending or dismissed" step, after the lock and after "already replied", before the range check; never calling `save` — depends on T003
- [x] T010 [US5] [Emanuel] In `handlers/commands/dismissals/impl/DismissRequestHandlerImpl.java` inject `ProviderProfileRepository` and add the same condition to the "not pending" step (after the lock and after "already replied") → `NotAvailable`; never saving — depends on T003
- [x] T011 [US4] [US5] [Emanuel] Update the CU-03 tests (mock `ProviderProfileRepository`; in the existing tests make `providerMatchesRequest` return `true` so they keep passing): in `GetAvailableServiceRequestQueryTests` add `requestOutsideTheProviderProfileIsNotAvailable` and `answeredRequestThatNoLongerMatchesStillShowsTheReply`; in `ReplyToRequestHandlerTests` add `providerThatDoesNotMatchGetsNotAvailableAndSavesNothing` (pending profile, rejected profile, other category and other canton are all `false` from the repository) and `matchIsCheckedAfterAlreadyReplied`; in `DismissRequestHandlerTests` add `providerThatDoesNotMatchCannotDismissAndSavesNothing`
- [x] T012 [US4] [Emanuel] Create `handlers/queries/providers/GetProviderProfileQuery.java` (`Result query(UUID providerId);` with `sealed interface Result { Found(String status, String rejectionReason, String bankAccountLast4), NotFound }`) and `.../impl/GetProviderProfileQueryImpl.java` (`@Component`, `@Transactional(readOnly = true)`, `findByAccountId`; one public method; never returns the cédula or the full IBAN) — depends on T003
- [x] T013 [US4] [Emanuel] Create `api/controllers/ProviderProfileQueriesController.java`: `@RequestMapping("/api/private/service-provider/profile")`, `@GetMapping`; `Found` → `200` `ProviderProfileResponse`; `NotFound` → `400` `PROVIDER_PROFILE_NOT_FOUND` (7004); provider id from `SessionContextHolder.getSession()`; exhaustive `switch` without `default` — depends on T001, T012
- [x] T014 [US4] [Emanuel] Create `tests/handlers/queries/providers/GetProviderProfileQueryTests.java`: `pendingProfileReturnsStatusAndNoReason`, `rejectedProfileReturnsStatusAndReason`, `rejectedProfileWithoutReasonReturnsNullReason`, `activeProfileReturnsActive`, `returnsOnlyTheLastFourDigitsOfTheIban`, `providerWithoutProfileIsNotFound`

**Checkpoint**: matching rule and status backend complete.

---

## Phase 4: US1 + US2 + US3 — Backend: register the provider (P1) 🎯 MVP (Emanuel)

**Goal**: `POST /api/public/auth/register/service-provider` creates, in one transaction, the `SERVICE_PROVIDER` account and the `PENDING_VERIFICATION` profile with its categories and cantons, or nothing.

**Independent test**: with CU-08 merged and the changesets applied, register Mario Solís and log in; then try each invalid case and check that nothing is created.

- [x] T015 [US1] [Emanuel] In `persistence/model/UserAccountEntity.java` (CU-08 version) add a **new public constructor** `(String fullName, String phone, String email, String passwordHash, UserRole role)`; the three existing constructors do not change
- [x] T016 [US1] [Emanuel] In `UserAccountRepository.java` add `boolean existsByEmail(String email)` and `boolean existsByPhone(String phone)` only if CU-08 has not already added them (check first; do not duplicate)
- [x] T017 [US1] [Emanuel] Create `handlers/commands/providers/RegisterServiceProviderHandler.java` exactly as in `data-model.md` (`Command` record, sealed `Result` with `Registered`, `MissingField`, `InvalidPasswordFormat`, `InvalidPhoneFormat`, `InvalidEmailFormat`, `InvalidIdentificationFormat`, `InvalidIbanFormat`, `CategoryNotAvailable`, `InvalidLocation`, `EmailAlreadyInUse`, `PhoneAlreadyInUse`, `IdentificationAlreadyInUse`)
- [x] T018 [US1] [Emanuel] Create `handlers/commands/providers/impl/RegisterServiceProviderHandlerImpl.java`: `@Component`, constructor-injected `UserAccountRepository`, `ProviderProfileRepository`, `ServiceCategoryRepository`, `CantonRepository` and `PasswordEncoder`; `@Transactional`; single public method `handle`; implement the **whole order** of `data-model.md` (required fields → password → phone → e-mail → cédula → IBAN → categories → cantons → uniqueness → save account, then profile) with constants for the lengths and the `Pattern`s (Checkstyle: no magic numbers); the regexes and the 8 / 254 limits are the ones of `RegisterClientAccountHandlerImpl` (copied, not shared: technical debt noted by Joel in `decisiones-de-diseno.md`); never calls `save` before every check passed — depends on T001, T015, T016, T017
- [x] T019 [US1] [Emanuel] Create `api/controllers/RegisterServiceProviderController.java`: `@RequestMapping("/api/public/auth")`, `@PostMapping("/register/service-provider")`; `Registered` → `201` `RegisterServiceProviderResponse`; `MissingField` → `400` `REQUIRED_FIELDS` with `params[0]` = the field; `InvalidPasswordFormat` → 1004; `InvalidPhoneFormat` → 1005; `InvalidEmailFormat` → 1006; `InvalidIdentificationFormat` → 7001; `InvalidIbanFormat` → 7003; `CategoryNotAvailable` → 4001; `InvalidLocation` → 4002; `EmailAlreadyInUse` → 2003; `PhoneAlreadyInUse` → 2004; `IdentificationAlreadyInUse` → 7002; exhaustive `switch` without `default`; no response says who owns a duplicated datum — depends on T001, T004, T018
- [x] T020 [P] [US1] [Emanuel] Create `api/controllers/PublicServiceCategoryQueriesController.java`: `@RequestMapping("/api/public/service-categories")`, `@GetMapping` → `200` `List<PublicServiceCategoryResponse>` (id and name only, **no fees**) from the existing `GetActiveServiceCategoriesQuery`; add a comment that it is a public read-only catalog for the provider sign-up (precedent: `LocationQueriesController`) — depends on T004
- [x] T021 [US1] [Emanuel] Create `tests/handlers/commands/providers/RegisterServiceProviderHandlerTests.java` (mock the repositories and the `PasswordEncoder`; real entities; `save` returns its argument): `validRegistrationSavesAServiceProviderAccountAndAPendingProfile`, `passwordIsStoredHashed`, `cedulaWithHyphensIsStoredWithoutThem` ("1-0000-0003" → "100000003"), `phoneIsStoredWithoutHyphens`, `emailIsStoredLowerCaseAndTrimmed`, `ibanIsStoredCompleteUpperCaseWithoutSpaces`, `resultShowsOnlyTheLastFourDigitsOfTheIban`, `profileKeepsAllCategoriesAndCantons`, `duplicatedCategoryAndCantonIdsCountOnce`, `accountHasTheServiceProviderRole`, `profileIsCreatedAfterTheAccountWithItsId`
- [x] T022 [US2] [Emanuel] In the same test file add (`@ParameterizedTest` with null, `""` and `"   "`): one case per field → `MissingField(field)` and `never()` calls to `save` of both repositories (`fullName`, `identificationNumber`, `phone`, `email`, `password`, `bankAccountIban`), empty `categoryIds`, empty `cantonIds`; and `bankAccountMissingIsReportedWhenEverythingElseIsComplete` (FA-01 of the `.feature`) and `missingFieldsAreReportedInTheOrderOfTheUseCase`
- [x] T023 [US2] [Emanuel] In the same file add format cases, each asserting nothing is saved: password too short, without letter, without digit (1004 variant); phone with 7 and 9 digits and with letters; e-mail without `@`, with spaces inside and longer than 254; cédula with 8 and 10 digits and with letters; IBAN without `CR`, with 19 and 21 digits, with letters; a password with spaces at the ends is not trimmed
- [x] T024 [US2] [Emanuel] In the same file add: `inactiveCategoryIsNotAvailable`, `unknownCategoryIsNotAvailable`, `unknownCantonIsAnInvalidLocation`, `checkOrderIsFormatsBeforeCategoriesBeforeUniqueness` — depends on T018
- [x] T025 [US3] [Emanuel] In the same file add: `emailAlreadyInUseIsRejected` (also when the e-mail belongs to a client account), `phoneAlreadyInUseIsRejected`, `identificationAlreadyInUseIsRejected` (FA-02), `identificationWithHyphensMatchesTheStoredOneWithout` (the handler asks `existsByIdentificationNumber("100000001")` for "1-0000-0001"), `duplicateRejectionNeverSavesAnything`, `emailCheckComesBeforePhoneAndPhoneBeforeIdentification`
- [x] T026 [US1] [Emanuel] In the same file add `accountIsNotSavedWhenAnyCheckFails` (every rejection case leaves both repositories untouched) and a check that `RegisterServiceProviderHandlerImpl.handle` carries `@Transactional` (reflection on the method), since a unit test cannot exercise the rollback; the rollback of a failing profile is checked in T028

**Checkpoint**: US1–US3 backend complete once CU-08 is in.

---

## Phase 5: Backend verification (Emanuel)

- [x] T027 [Emanuel] Run `.\gradlew.bat build` from `backend/`: Checkstyle (constants, no magic numbers), ArchUnit and all tests must pass; fix code, never change the rules. Parts that depend on CU-08 can only be built after B-CU08
- [x] T028 [Emanuel] — With the database up and the changesets applied (including the demo context), run the backend and check, with the `.feature` data: register Mario Solís Vega (`POST /api/public/auth/register/service-provider`, cédula "1-0000-0003", phone "8000-0004", e-mail "mario.solis@correo.cr", password "Fletes2026", IBAN `CR` + 20 digits ending in 4471, category "Flete", cantons Cartago and Paraíso) → `201` with status `PENDING_VERIFICATION` and the IBAN last 4; log in as Mario (`POST /api/public/auth/login`) → `GET /api/private/service-provider/profile` shows the pending status and `GET /api/private/service-provider/service-requests` is empty even with a pending "Flete" request in Cartago; its detail, reply and dismissal by id answer `400` 6001; log in as Jorge: the list shows the `013-02` request (Turrialba) and the `014-04` one he already answered does not appear; his reply and dismissal still work; Pablo with Jorge's cédula (with and without hyphens) → `400` 7002; repeated e-mail → 2003; repeated phone → 2004; each invalid format → its code and no new rows in `user_accounts` or `provider_profiles`; a request of another category or another canton does not reach Jorge; a private route without session or with the client role → `401`/`403` — record results, including failures
- [x] T029 [Emanuel] — Check the applied schema: `uq_provider_profiles_identification_number` and `uq_provider_profiles_account_id` reject a duplicate, `ck_provider_profiles_bank_account_iban` and `ck_provider_profiles_identification_number` reject bad formats, `ck_provider_profiles_status` rejects an unknown state, the foreign keys reject unknown ids, the relation tables reject a repeated pair, and `user_accounts`, `service_categories`, `cantons` and `service_requests` are unchanged by `012-01`; force a failure after the account insert (for example a profile with a repeated cédula inside the same transaction) and check that the account is not left behind — record the result

---

## Phase 6: Frontend (Emanuel) — can start once the contract is fixed

- [x] T030 [P] [Emanuel] Create `frontend/src/features/provider-profile/types/provider-profile.types.ts` with the types of `data-model.md` (`RegisterServiceProviderRequest`, `RegisterServiceProviderResponse`, `ProviderProfile` with `status: 'PENDING_VERIFICATION' | 'ACTIVE' | 'REJECTED'`, `PublicServiceCategory`, `Province`, `Canton`); no `any`
- [x] T031 [Emanuel] Create `features/provider-profile/api/provider-profile.service.ts` using `doGet` / `doPost` of `services/http.service.ts` (do not re-create them): `registerServiceProvider(request)` (`POST /api/public/auth/register/service-provider`), `getPublicServiceCategories()` (`GET /api/public/service-categories`), `getProvinces()` (`GET /api/public/provinces`; own copy, the feature imports from no other feature), `getProviderProfile()` (`GET /api/private/service-provider/profile`) — depends on T030
- [x] T032 [P] [Emanuel] Create hooks: `useRegisterServiceProvider.ts` (`useMutation`, exposes `errorMessage` with `getErrorMessage` as `useRegisterClientAccount` of CU-08 does), `usePublicServiceCategories.ts` (key `['public-service-categories']`), `usePublicProvinces.ts` (key `['public-provinces']`), `useProviderProfile.ts` (key `['provider-profile']`) — depends on T031
- [x] T033 [Emanuel] Create `hooks/useRegisterProviderForm.ts`: state for the eight fields (`categoryIds` and `cantonIds` as arrays), `changeField`, `toggleCategory`, `toggleCanton`, `validate()` (missing data in the order of the use case with Spanish messages "Falta el nombre completo", "Falta el número de identificación", "Falta el teléfono", "Falta el correo electrónico", "Falta la contraseña", "Falta la cuenta bancaria", "Debe elegir al menos una categoría", "Debe elegir al menos un cantón"; password format with the same message as CU-08; cédula 9 digits after removing hyphens; IBAN `CR` + 20 digits) and `reset()` (FA-04); the server revalidates everything
- [x] T034 [P] [Emanuel] Create `components/ProviderRegistrationForm/ProviderRegistrationForm.tsx` and `.module.css`: presentational; props `values`, `errors`, `categories`, `provinces`, `isSubmitting`, `onChange`, `onToggleCategory`, `onToggleCanton`, `onSubmit`, `onCancel`; text fields (name, cédula, phone, e-mail, password, IBAN), checkboxes for the categories and checkboxes for the cantons grouped under each province; buttons "Registrarme" and "Cancelar"; no file input and no availability field; messages in Spanish
- [x] T035 [P] [Emanuel] Create `components/ProviderProfileStatus/ProviderProfileStatus.tsx` and `.module.css`: presentational; props `profile`; "Su perfil está pendiente de verificación. Recibirá solicitudes cuando el Administrador de la Plataforma lo apruebe." / "Su perfil está activo." / "Su perfil fue rechazado." plus "Motivo: …" only when the reason exists; the account as "Cuenta bancaria terminada en 0912"
- [x] T036 [Emanuel] Create `frontend/src/pages/RegisterServiceProviderPage/RegisterServiceProviderPage.tsx` (container): redirects a user with session to `ROLE_HOME_ROUTES[session.role]` as `RegisterPage` of CU-08 does; loading and error states for the two catalogs; `validate()` before `mutate`; after success shows "Perfil registrado", the name and e-mail, the account "terminada en ····" with the last 4 digits, the message that it will receive requests when the Administrador approves the profile, and a link "Iniciar sesión"; "Cancelar" calls `reset()` and goes to `/login` (FA-04); server errors shown with `errorMessage`
- [x] T037 [Emanuel] Create `features/provider-profile/index.ts` (named exports, `export type` for types); add the public route `/register/service-provider` in `routes/AppRoutes.tsx` (outside `RequireSession`, next to `/login`); add the link "Registrarme como prestador" in `pages/LoginPage/LoginPage.tsx`, next to the one CU-08 adds for `/register` — depends on T036
- [x] T038 [Emanuel] Modify `pages/ServiceProviderHomePage/ServiceProviderHomePage.tsx`: replace the placeholder "Estado del perfil — CU-10" with `useProviderProfile` and `ProviderProfileStatus` (loading and error states; a provider without a profile sees "No tiene un perfil de prestador registrado"); render the link "Solicitudes disponibles" **only** when the status is `ACTIVE` — depends on T035, T032
- [x] T039 [P] [Emanuel] Run `npm run build` and `npm run lint` from `frontend/` (run `npm install` first if `node_modules` is missing): no errors and no warnings; `features/provider-profile/` imports from no other feature. With the backend running (B-CU08 done), check in the browser: the link on the login, the registration of Mario with the cédula with hyphens, a missing field per field, each invalid format, a repeated cédula, cancel (the form is empty on returning), the login of Mario shows "pendiente de verificación" and no link to requests, Jorge shows "activo" and the link

---

## Phase 7: Documents (Emanuel) — no blockers

- [x] T040 [Emanuel] Update with this spec's decisions, following the existing format of each file, and check that all agree (constitution I and the closing of #45): (a) `docs/03-casos-de-uso/CU-02-registrar-perfil-de-prestador.md`: photos deferred (steps 4, 9 and FA-03 marked "diferido", the postcondition and the special requirements without photos), the availability out of the registration (CU-14), cédula física only, IBAN of Costa Rica shown with the last 4, one or more cantons of the catalog as the coverage zone, the account created together with the profile, Mario Solís Vega in the main flow; (b) `docs/02-requerimientos/funcionales/RF-02-registrar-perfil-de-prestador.md`: the same decisions in the description and the acceptance criteria (the photo and availability criteria marked deferred); (c) `docs/02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md`: the matching rule "a request reaches a provider if its profile is Active, the request category is among its categories and the request canton is among its coverage cantons"; (d) `docs/04-pruebas/CU-02-registrar-perfil-de-prestador.feature`: FA-03 marked deferred (comment, scenario kept), Mario Solís Vega with no account in the main flow, FA-01 and FA-04 moved to Mario (Jorge now has a demo profile), FA-02 keeps Jorge as owner of the cédula "1-0000-0001", categories and zone as in the decisions, no availability, no photos; (e) `docs/04-pruebas/CU-03-responder-a-solicitud-disponible.feature` and `docs/03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md`: remove the provisional-coverage notes of the availability rule now that it is real; (f) `docs/07-construccion/brechas-de-requerimientos.md`: **close gap 6** (Cubierta, #45, with CU-02 and the rule), **gap 12** for the deferred photos (issue "Por crear", label `brecha`, artifacts CU-02, RF-02 and the `.feature`), **gap 13** for the cédula física only with DIMEX deferred (same format, artifacts CU-02, RF-02 and the `.feature`), and leave gap 5 as it is; gap 1 (#45) points to the rule now defined; (g) `docs/07-construccion/decisiones-de-diseno.md` (only the route; the technical debt of the repeated CU-08 validations is written by Joel, not here): the new public route `GET /api/public/service-categories` as an exception to "public only for sign-up and login", like `GET /api/public/provinces`; (h) the note for issue **#45** (the closing note, to be posted by the engineer; `gh` is not available in this environment): the rule, where it is applied and the documents updated; (i) `docs/02-requerimientos/trazabilidad-rf-cu.md` only if the scenario list of CU-02 changes
- [x] T041 [Emanuel] Update `docs/05-diseno/` only if the code changes the design: add `provider_profiles`, `provider_categories` and `provider_coverage_cantons` to the data documents that list the tables, and the new routes to the architecture document, following the existing format

---

## Implementation Strategy

### MVP (US4 + US5 backend, now)

1. Phase 1, Phase 2 and Phase 3 (T001–T014): the matching rule, the profile status and the changesets, none of which needs CU-08.
2. **Stop and validate**: `.\gradlew.bat build` passes for the parts that compile without CU-08.
3. T020 (public categories) and the documents (T040–T041) in parallel.

### After CU-08 reaches `main`

1. T015–T026: registration, handler, controller and tests.
2. T027–T029: full build, end-to-end test and schema check.
3. Frontend (T030–T039) once the contract is fixed; the login link and the home page share files with CU-08 (small merge conflicts).

---

## Notes

- `[US1]`–`[US6]` trace to the user stories of `spec.md`: US1 registration, US2 data and formats, US3 duplicates, US4 status and no requests for pending or rejected, US5 matching rule, US6 abandon (frontend T033, T036).
- Out of scope: photos (deferred, gap 12), availability (CU-14, gap 5), DIMEX (gap 13), the Admin's pending list and approval or rejection (CU-10), editing or correcting the profile, a shared validation component (technical debt noted by Joel), notifications push or by e-mail, the pending-balance rule (CU-17), checking the profile when hiring (CU-04).
- Not touched: `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig`, `GlobalExceptionHandler`, `RegisterClientAccountHandlerImpl`, `.env` files and every existing changeset.
- Do not commit or push; the engineer reviews and integrates.
