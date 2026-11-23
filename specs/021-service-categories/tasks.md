# Tasks: CU-11 — Service categories (list, create and deactivate)

**Input**: Design documents from `specs/021-service-categories/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md) · [contracts/service-categories.md](contracts/service-categories.md) · [research.md](research.md) · [quickstart.md](quickstart.md)

**Owners**: Joel = backend | Emanuel = frontend

**[P]**: Can run in parallel (different files, no pending dependency)

**No changeset and no schema change in CU-11.** All code in English; user-facing text in Spanish.

## Blockers (external dependencies, not tasks of CU-11)

| Id | Dependency | Blocks |
|----|------------|--------|
| **B-CU09** | `feature/CU-09-login` merged into `main`: `doPost`, `AppRoutes`, `RequireSession`, `RequireRole`, `SessionProvider`, token interceptor | **All frontend tasks (T019–T034)**; also the end-to-end test T018 (needs an `ADMIN` token) |
| **B-36** | Issue #36 (Paolo, branch `refactor/35-36-37-english-skeleton`) merged into `main`: schema renamed to `service_categories` and English columns. Also pending there: `created_at`/`updated_at` and the update of `lineamientos-base-de-datos.md` and `arquitectura.md` | Running the backend against the database: T018 and T034 |

Backend tasks T001–T017 have **no blockers**: they are written and verified with unit tests that mock only the repository.

---

## Phase 1: Setup — shared backend pieces (Joel)

- [X] T001 [Joel] Add two methods to `backend/src/main/java/cr/ac/ucr/chambapp/persistence/repositories/ServiceCategoryRepository.java`: `boolean existsByNameIgnoreCase(String name);` and `List<ServiceCategoryEntity> findAllByOrderByNameAsc();`; keep `countByActiveTrue()`; no `@Query`, no `@Repository` annotation
- [X] T002 [P] [Joel] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`, under a comment `// Service categories 3000 - 3999`: `DUPLICATE_SERVICE_CATEGORY(3001, "El nombre de la categoría ya está en uso")`, `INVALID_MIN_FEE(3002, "La tarifa mínima debe ser mayor que ₡0")`, `INVALID_FEE_RANGE(3003, "La tarifa máxima no puede ser menor que la tarifa mínima")`, `COMMISSION_OUT_OF_RANGE(3004, "El porcentaje de comisión debe estar entre 0 % y 100 %")`, `NAME_TOO_LONG(3005, "El nombre no puede tener más de 80 caracteres")`, `TOO_MANY_DECIMALS(3006, "Las tarifas y el porcentaje de comisión admiten como máximo 2 decimales")`; `REQUIRED_FIELDS (1002)` is reused for missing fields (CU-09 also edits this file: resolve the textual conflict when merging)
- [X] T003 [P] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/responses/ServiceCategoryResponse.java`: `public record ServiceCategoryResponse(UUID id, String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage, boolean active) {}`

**Checkpoint**: repository, error codes and response DTO ready.

---

## Phase 2: US1 — Backend: list categories (P1) 🎯 MVP (Joel)

**Goal**: `GET /api/private/admin/service-categories` returns every category, active and inactive, ordered by name.

**Independent test**: `GetServiceCategoriesQueryTests` pass; against a running backend, scenario 1 of `quickstart.md` (after B-36 and B-CU09).

- [X] T004 [US1] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/handlers/queries/categories/GetServiceCategoriesQuery.java`: `Result query();` with nested `sealed interface Result { record Found(List<ServiceCategory> categories) implements Result {} }` and `record ServiceCategory(UUID id, String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage, boolean active) {}` (no `persistence` class in the contract)
- [X] T005 [US1] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/handlers/queries/categories/impl/GetServiceCategoriesQueryImpl.java`: `@Component`, constructor-injected `ServiceCategoryRepository`, single public method `query()` with `@Transactional(readOnly = true)`; call `findAllByOrderByNameAsc()`, convert each entity to `ServiceCategory` inside the method, return `Found` (empty list is valid) — depends on T001, T004
- [X] T006 [US1] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/ServiceCategoryQueriesController.java`: `@RestController @RequestMapping("/api/private/admin/service-categories")`, one `@GetMapping` method returning `ResponseEntity<List<ServiceCategoryResponse>>`, exhaustive `switch` on `Result` without `default`, `200 OK`; imports nothing from `persistence` — depends on T003, T005
- [X] T007 [US1] [Joel] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/queries/categories/GetServiceCategoriesQueryTests.java` (`@ExtendWith(MockitoExtension.class)`, `@Mock ServiceCategoryRepository`, `@InjectMocks GetServiceCategoriesQueryImpl`, real `ServiceCategoryEntity` objects, `BigDecimal` constants): `returnsAllCategoriesWithTheirStateInRepositoryOrder` (three initial categories plus one inactive, built by setting `active` to `false` with `ReflectionTestUtils.setField`) and `returnsEmptyListWhenThereAreNoCategories` — depends on T005

**Checkpoint**: US1 backend complete and unit-tested.

---

## Phase 3: US2 — Backend: create a category (P1) (Joel)

**Goal**: `POST /api/private/admin/service-categories` creates an active category and answers `200` with it.

**Independent test**: `CreateServiceCategoryHandlerTests` (US2 cases) pass; scenario 2 of `quickstart.md` (after B-36 and B-CU09).

- [X] T008 [P] [US2] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/request/CreateServiceCategoryRequest.java`: `public record CreateServiceCategoryRequest(String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage) {}` — no Bean Validation annotations
- [X] T009 [US2] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/categories/CreateServiceCategoryHandler.java` exactly as in `data-model.md`: `Result handle(Command command);`, `record Command(String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage)`, and `sealed interface Result` with `Created(UUID id, String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage, boolean active)`, `MissingField(String field)`, `NameTooLong()`, `TooManyDecimals()`, `InvalidMinFee()`, `InvalidFeeRange()`, `CommissionOutOfRange()`, `DuplicateName(String name)`
- [X] T010 [US2] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/categories/impl/CreateServiceCategoryHandlerImpl.java`: `@Component`, constructor-injected `ServiceCategoryRepository`, single public method `handle` with `@Transactional`; implement: (1) `strip()` the name (FR-010); (2) if the name is `null` or blank return `MissingField("name")`, then `MissingField("minFee")`, `MissingField("maxFee")`, `MissingField("commissionPercentage")` for `null` numbers, in that order; (9) save `new ServiceCategoryEntity(name, minFee, maxFee, commissionPercentage)` and return `Created` built from the saved entity. Declare constants for later rules (`MAX_NAME_LENGTH = 80`, `MAX_DECIMALS = 2`, `MAX_COMMISSION = 100`) to satisfy Checkstyle `MagicNumber`; compare `BigDecimal` with `compareTo` only — depends on T001, T009
- [X] T011 [US2] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/CreateServiceCategoryController.java`: `@RestController @RequestMapping("/api/private/admin/service-categories")`, one `@PostMapping` method `create(@RequestBody CreateServiceCategoryRequest request)` returning `ResponseEntity<?>`; build the `Command`, call the handler through its interface, exhaustive `switch` without `default` using `SessionContextHolder.getSession().correlationId()`: `Created` → `200 ResponseEntity.ok(ServiceCategoryResponse)`; `MissingField` → `400 ErrorResponse.of(REQUIRED_FIELDS, correlationId, field)`; `NameTooLong` → 3005; `TooManyDecimals` → 3006; `InvalidMinFee` → 3002; `InvalidFeeRange` → 3003; `CommissionOutOfRange` → 3004; `DuplicateName` → `ErrorResponse.of(DUPLICATE_SERVICE_CATEGORY, correlationId, name)`; imports nothing from `persistence` — depends on T002, T003, T008, T009, T010
- [X] T012 [US2] [Joel] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/categories/CreateServiceCategoryHandlerTests.java` (`@ExtendWith(MockitoExtension.class)`, `@Mock ServiceCategoryRepository` only, `@InjectMocks CreateServiceCategoryHandlerImpl`, `BigDecimal` constants; the `save` mock returns its argument; given/when/then): `validCategoryIsSavedActiveAndReturned` (15000, 35000, 12; `save` once; result `Created` with `active` true) and `surroundingSpacesAreRemovedFromTheName` — depends on T010

**Checkpoint**: US2 backend complete; invalid-data and duplicate rules arrive in the next two phases.

---

## Phase 4: US3 — Backend: invalid data is rejected (P2) (Joel)

**Goal**: the handler rejects invalid values with a clear `Result`, saving nothing.

**Independent test**: US3 cases of `CreateServiceCategoryHandlerTests` pass; scenarios 3 to 8 of `quickstart.md`.

- [X] T013 [US3] [Joel] In `CreateServiceCategoryHandlerImpl.java` (same file as T010) add, after the missing-field checks and in this order, each returning its `Result` and never calling `save`: (3) stripped name longer than `MAX_NAME_LENGTH` (80 characters) → `NameTooLong`; (4) any of `minFee`, `maxFee`, `commissionPercentage` with `value.stripTrailingZeros().scale() > MAX_DECIMALS` → `TooManyDecimals`; (5) `minFee` less than or equal to 0 → `InvalidMinFee`; (6) `maxFee` less than `minFee` → `InvalidFeeRange` (equal is valid); (7) `commissionPercentage` less than 0 or greater than `MAX_COMMISSION` (100) → `CommissionOutOfRange` (0 and 100 are valid) — depends on T010
- [X] T014 [US3] [Joel] In `CreateServiceCategoryHandlerTests.java` add tests (same file as T012), each verifying `save` is never called: `maxFeeLowerThanMinFeeIsRejected` (40000 / 30000), `minFeeZeroIsRejected`, `commissionAboveOneHundredIsRejected` (120), `missingMaxFeeIsRejectedNamingTheField` (`MissingField("maxFee")`), and `@ParameterizedTest @CsvSource` boundary tests: name of 80 characters accepted vs 81 `NameTooLong`; fee with 2 decimals (`35000.50`) accepted vs 3 decimals (`35000.555`) `TooManyDecimals`; commission 0 and 100 accepted vs 100.01 and -1 `CommissionOutOfRange`; `maxFee` equal to `minFee` accepted; missing name, `minFee` and `commissionPercentage` (null and blank name) → `MissingField` with the right field — depends on T013, T012

**Checkpoint**: FA-03 (a to f) covered by unit tests.

---

## Phase 5: US4 — Backend: duplicate names are rejected (P2) (Joel)

**Goal**: a name already in use (any case, surrounding spaces ignored, active or inactive) is rejected.

**Independent test**: US4 cases pass; scenario 9 of `quickstart.md`.

- [X] T015 [US4] [Joel] In `CreateServiceCategoryHandlerImpl.java` add rule (8) as the last check before saving: `repository.existsByNameIgnoreCase(name)` with the stripped name → `DuplicateName(name)` and no `save` — depends on T013
- [X] T016 [US4] [Joel] In `CreateServiceCategoryHandlerTests.java` add `duplicateNameIsRejectedWithoutSaving` (`existsByNameIgnoreCase("Flete")` returns `true`; result `DuplicateName("Flete")`; `save` never called) and `duplicateCheckUsesTheNameWithoutSurroundingSpaces` (input `" Flete "`, verify the repository is asked about `"Flete"`) — depends on T015, T014

**Checkpoint**: FA-04 covered by unit tests.

---

## Phase 6: Backend verification (Joel)

- [X] T017 [Joel] Run `.\gradlew.bat build` from `backend/`: Checkstyle, ArchUnit (`StructureValidationTests`) and all tests must pass; fix code, never change the rules
- [X] T018 [Joel] With the database up, the backend running and an `ADMIN` token from CU-09 (`admin@chambapp.cr`), run `quickstart.md` steps 2 to 4 (scenarios 1 to 9 and the security checks: no token → `401`; `CLIENT` token → `403` when a client account exists) and record the results, including failures, as the constitution requires. **Result (2026-11-22):** no token → 401; validation scenarios covered by the handler unit tests and end to end through the UI (T034); duplicate name returns 3001 through the UI.

---

## Phase 7: Frontend foundation (Joel)

**Purpose**: nothing here starts until CU-09 is in `main` and this branch is updated from `main`, so `doPost`, the router and the session are not duplicated.

- [X] T019 [Joel] After merging `main`, confirm these exist and are NOT re-created by CU-11: `doPost` in `frontend/src/services/http.service.ts`, the token interceptor, `frontend/src/stores/SessionProvider.tsx`, `frontend/src/routes/AppRoutes.tsx`, `RequireSession.tsx` and `RequireRole.tsx`. If something is missing, stop and report it instead of adding it
- [X] T020 [P] [Joel] Create `frontend/src/features/service-categories/types/service-categories.types.ts` with `export interface ServiceCategoryResponse { id: string; name: string; minFee: number; maxFee: number; commissionPercentage: number; active: boolean; }` and `export interface CreateServiceCategoryRequest { name: string; minFee: number | null; maxFee: number | null; commissionPercentage: number | null; }` — same fields as the Java DTOs, no `any`
- [X] T021 [P] [Joel] Create `frontend/src/features/service-categories/api/service-categories.service.ts`: `export const getServiceCategories = (): Promise<ServiceCategoryResponse[]> => doGet<ServiceCategoryResponse[]>('/api/private/admin/service-categories')` and `export const createServiceCategory = (request: CreateServiceCategoryRequest): Promise<ServiceCategoryResponse> => doPost<ServiceCategoryResponse>('/api/private/admin/service-categories', request)`; import `doGet`/`doPost` from `@/services/http.service` and types with `import type` — depends on T020

---

## Phase 8: US1 — Frontend: list (P1) (Joel)

**Goal**: the Administrator sees all categories with their state.

**Independent test**: open `/admin/service-categories` logged in as admin and see the categories ordered by name (needs B-36 for real data).

- [X] T022 [US1] [Joel] Create `frontend/src/features/service-categories/hooks/useServiceCategories.ts`: `useQuery({ queryKey: ['service-categories'], queryFn: getServiceCategories, retry: false })` — depends on T021
- [X] T023 [P] [US1] [Joel] Create `frontend/src/features/service-categories/components/ServiceCategoryList/ServiceCategoryList.tsx` and `ServiceCategoryList.module.css`: purely presentational, props `categories: ServiceCategoryResponse[]`; a table with columns Nombre, Tarifa mínima, Tarifa máxima, Comisión and Estado; amounts with `₡` and thousands separator, commission with `%`, status `Activa` / `Inactiva`; `key` = `id`; no API calls, no React Query — depends on T020
- [X] T024 [US1] [Joel] Create `frontend/src/features/service-categories/index.ts` exporting `ServiceCategoryList`, `useServiceCategories` and the types with `export type`; named exports only — depends on T022, T023
- [X] T025 [US1] [Joel] Create `frontend/src/pages/ServiceCategoriesPage/ServiceCategoriesPage.tsx` (container, imports only from `@/features/service-categories`): title `Categorías de servicio`; while loading show `Consultando las categorías...`; on error show `getErrorMessage(error)` in `<p role="alert">`; otherwise render `ServiceCategoryList` — depends on T024
- [X] T026 [US1] [Joel] In `frontend/src/routes/AppRoutes.tsx` (created by CU-09) add the route `/admin/service-categories` → `ServiceCategoriesPage` inside the `RequireRole` guard for `ADMIN` (and therefore inside `RequireSession`) — depends on T025

---

## Phase 9: US2 — Frontend: create form (P1) (Joel)

**Goal**: the Administrator fills the form, confirms, and the new category appears in the list without reloading.

**Independent test**: create `Desatoro de cañerías` (15000, 35000, 12) and see it in the list.

- [X] T027 [US2] [Joel] Create `frontend/src/features/service-categories/hooks/useCreateServiceCategory.ts`: `useMutation({ mutationFn: createServiceCategory, onSuccess })` where `onSuccess` calls `queryClient.invalidateQueries({ queryKey: ['service-categories'] })` — depends on T021
- [X] T028 [P] [US2] [Joel] Create `frontend/src/features/service-categories/components/ServiceCategoryForm/ServiceCategoryForm.tsx` and `ServiceCategoryForm.module.css`: presentational; props: field values, `errors` per field, `isSubmitting: boolean`, `onChange(field, value)`, `onSubmit()`; four labeled fields — Nombre (text), Tarifa mínima (₡), Tarifa máxima (₡), Comisión (%) (the last three `type="number"`); button `Crear categoría` disabled while `isSubmitting`; each error shown under its field; no API calls — depends on T020
- [X] T029 [US2] [Joel] Create `frontend/src/features/service-categories/hooks/useServiceCategoryForm.ts`: local state of the four fields, `errors` per field, `changeField`, `validate(): boolean` (calls `validateServiceCategory`, added in T031) and `reset()`; an empty numeric field becomes `null` in the request — depends on T020
- [X] T030 [US2] [Joel] Update `frontend/src/features/service-categories/index.ts` to also export `ServiceCategoryForm`, `useCreateServiceCategory` and `useServiceCategoryForm`, and wire them in `ServiceCategoriesPage.tsx`: on submit call `validate()`; with errors do not call the backend; otherwise `mutate(request)`; on success `reset()` (the list refreshes by invalidation) — depends on T025, T027, T028, T029

---

## Phase 10: US3 — Frontend: warn before sending (P2) (Joel)

**Goal**: invalid values are flagged under the field without calling the backend (the backend remains the real validation).

- [X] T031 [US3] [Joel] In `useServiceCategoryForm.ts` export the pure function `validateServiceCategory(data)`, applying the rules of `research.md` D-03 in the same order and returning one message per invalid field: missing name `Falta el nombre`; missing min fee `Falta la tarifa mínima`; missing max fee `Falta la tarifa máxima`; missing commission `Falta el porcentaje de comisión`; name over 80 characters `El nombre no puede tener más de 80 caracteres`; more than 2 decimals `Las tarifas y el porcentaje de comisión admiten como máximo 2 decimales`; min fee ≤ 0 `La tarifa mínima debe ser mayor que ₡0`; max fee < min fee `La tarifa máxima no puede ser menor que la tarifa mínima`; commission outside 0–100 `El porcentaje de comisión debe estar entre 0 % y 100 %` — depends on T029

---

## Phase 11: US4 — Frontend: duplicate name message (P2) (Joel)

- [X] T032 [US4] [Joel] In `ServiceCategoriesPage.tsx`, when the mutation fails show `getErrorMessage(error)` in a `<p role="alert">` above the submit button and keep what the Administrator typed (do not call `reset()` on error); this shows the backend message for a repeated name (`El nombre de la categoría ya está en uso`) — depends on T030

---

## Phase 12: Frontend verification (Joel)

- [X] T033 [P] [Joel] Run `npm run build` and `npm run lint` from `frontend/`: no errors and no warnings; `frontend/src/features/service-categories/` imports from no other feature
- [X] T034 [Joel] With the backend running, log in as admin and run `quickstart.md` step 5 on `http://localhost:5173/admin/service-categories`: list ordered by name, errors under the fields without calling the backend, a valid category appears without reloading, a repeated name shows the backend message and keeps the typed values. **Result (2026-11-22):** passed: list ordered by name, field errors without calling the backend, valid category appears without reloading, duplicate name keeps the typed values.

---

## Phase 13: US5 — Backend: deactivate a category (P2) (Joel)

**Branch**: `feature/CU-11-deactivate-category`. **Goal**: the admin list reports pending requests per category, and `PATCH /api/private/admin/service-categories/{id}/deactivate` marks an active category as inactive (FA-02). No changeset.

**Independent test**: `DeactivateServiceCategoryHandlerTests` and `GetServiceCategoriesQueryTests` pass.

- [X] T035 [P] [US5] [Joel] Add `public void deactivate()` (sets `active` to `false`) to `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/ServiceCategoryEntity.java`; no mapping change
- [X] T036 [P] [US5] [Joel] Add `long countByCategoryIdAndStatus(UUID categoryId, RequestStatus status);` to `backend/src/main/java/cr/ac/ucr/chambapp/persistence/repositories/ServiceRequestRepository.java` (derived query, no `@Query`)
- [X] T037 [P] [US5] [Joel] Add to `ErrorCode.java`, in the 3000 range: `SERVICE_CATEGORY_NOT_FOUND(3007, "La categoría no existe")` and `SERVICE_CATEGORY_ALREADY_INACTIVE(3008, "La categoría ya está inactiva")`
- [X] T038 [US5] [Joel] Add `long pendingRequestCount` to `GetServiceCategoriesQuery.ServiceCategory` and to `ServiceCategoryResponse`; in `GetServiceCategoriesQueryImpl` inject `ServiceRequestRepository` and fill it with `countByCategoryIdAndStatus(id, RequestStatus.PENDING)`; map it in `ServiceCategoryQueriesController`; `CreateServiceCategoryController` answers `0` (a new category has no requests) — depends on T036
- [X] T039 [US5] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/categories/DeactivateServiceCategoryHandler.java`: `record Command(UUID categoryId)`; `sealed interface Result` with `Deactivated(UUID id, String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage, boolean active, long pendingRequestCount)`, `NotFound()`, `AlreadyInactive()`
- [X] T040 [US5] [Joel] Create `.../handlers/commands/categories/impl/DeactivateServiceCategoryHandlerImpl.java`: `@Component`, `@Transactional handle`; `findById` → `NotFound`; inactive → `AlreadyInactive` (no `save`); otherwise `deactivate()`, `save`, return `Deactivated` with the pending count — depends on T035, T036, T039
- [X] T041 [US5] [Joel] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/DeactivateServiceCategoryController.java`: `@PatchMapping("/{id}/deactivate")` under `/api/private/admin/service-categories`; exhaustive `switch` without `default`: `Deactivated` → `200 ServiceCategoryResponse`; `NotFound` → `400` 3007; `AlreadyInactive` → `400` 3008; no logic, nothing from `persistence` — depends on T037, T038, T040
- [X] T042 [US5] [Joel] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/categories/DeactivateServiceCategoryHandlerTests.java` (mocks: both repositories; real entity): `activeCategoryIsMarkedInactive`, `deactivationKeepsTheCategoryValues`, `alreadyInactiveCategoryIsRejected`, `unknownCategoryIsNotFound` (the last two verify `save` is never called); in `GetServiceCategoriesQueryTests` add the `ServiceRequestRepository` mock and `eachCategoryIncludesHowManyPendingRequestsUseIt` — depends on T038, T040
- [X] T043 [Joel] Run `.\gradlew.bat build` from `backend/`: Checkstyle, ArchUnit and all tests pass

## Phase 14: US5 — Frontend: deactivate with confirmation (P2) (Joel)

**Goal**: the Administrator deactivates an active category after a confirmation that states how many pending requests use it; cancelling changes nothing (FA-05).

- [X] T044 [P] [US5] [Joel] Add `doPatch<T>(url, body?)` to `frontend/src/services/http.service.ts`, next to `doGet`/`doPost` (there was no PATCH helper)
- [X] T045 [US5] [Joel] Add `pendingRequestCount: number` to `ServiceCategoryResponse` in `service-categories.types.ts`; add `deactivateServiceCategory(id)` (`doPatch` on `…/{id}/deactivate`) to `service-categories.service.ts`; create `hooks/useDeactivateServiceCategory.ts` (`useMutation`, `onSuccess` invalidates `['service-categories']`, which also refreshes the client's active categories of CU-01); export it from `index.ts` — depends on T044
- [X] T046 [US5] [Joel] In `ServiceCategoryList.tsx` add props `onDeactivate(category)` and `isDeactivating`, a column "Acciones" and a "Desactivar" button only on active rows, disabled while a deactivation is in progress — depends on T045
- [X] T047 [US5] [Joel] In `ServiceCategoriesPage.tsx`: `handleDeactivate` asks `window.confirm('¿Desea desactivar la categoría "<name>"? Tiene N solicitud(es) pendiente(s), que la conservarán; dejará de ofrecerse al publicar solicitudes.')`; on `true` call `mutate(id)`, on `false` do nothing (FA-05); show the mutation error with `getErrorMessage` in `<p role="alert">` — depends on T046
- [X] T048 [Joel] Verify CU-01 still offers only active categories: `GetActiveServiceCategoriesQueryImpl` uses `findAllByActiveTrueOrderByNameAsc` and `CreateServiceRequestHandlerImpl` answers `CategoryUnavailable` (4001) for an inactive one. No change needed
- [X] T049 [Joel] Run `npm run build` and `npm run lint` from `frontend/`: no errors
- [X] T050 [Joel] Manual check with the environment up: as `admin@chambapp.cr` deactivate a category that has a pending request of `andrea.chaves@correo.cr` (cancel once, then confirm); the list shows "Inactiva" without reloading; as the client, the category is no longer offered in "Publicar solicitud" and the existing request keeps it; deactivating it again from another tab shows 3008 **Result (2026-11-22):** passed in the browser: the confirmation showed 1 pending request (0 for a category without requests), cancelling changed nothing (FA-05), confirming left "Flete" inactive without reloading, the client no longer sees it in "Publicar solicitud" and SOL-0002 keeps it. Already inactive (3008) is covered by the handler unit test, because the list refreshes when the tab regains focus.

---

## Dependencies & Execution Order

```
Phase 1 Setup [Joel] (T001–T003)            ← no blockers
  ├─ Phase 2 US1 backend (T004–T007)
  └─ Phase 3 US2 backend (T008–T012)
       └─ Phase 4 US3 backend (T013–T014)
            └─ Phase 5 US4 backend (T015–T016)
                 └─ Phase 6 T017 build  ──► T018 end-to-end  [BLOCKED: B-36 + B-CU09]

B-CU09 (CU-09 in main)
  └─ Phase 7 frontend foundation (T019–T021)
       ├─ Phase 8 US1 (T022–T026)
       ├─ Phase 9 US2 (T027–T030)
       ├─ Phase 10 US3 (T031)
       ├─ Phase 11 US4 (T032)
       └─ Phase 12 T033 build/lint ──► T034 manual check [also needs B-36]

Extension (feature/CU-11-deactivate-category)
Phase 13 backend (T035–T043) ──► Phase 14 frontend (T044–T049) ──► T050 manual check
```

### Within phases

- **Phase 1**: T001, T002, T003 are independent files (T002/T003 marked [P]).
- **Phase 2**: T004 → T005 → T006; T007 after T005.
- **Phases 3–5**: `CreateServiceCategoryHandlerImpl.java` and `CreateServiceCategoryHandlerTests.java` are edited by several stories, so T010 → T013 → T015 and T012 → T014 → T016 are sequential. T011 (controller) needs T002, T003, T008, T009, T010.
- **Frontend**: T020/T021 first; T023 and T028 are parallel; `ServiceCategoriesPage.tsx` and `index.ts` are shared, so T025 → T030 → T032 and T024 → T030 are sequential.
- Backend (Joel) and frontend (Emanuel) do not touch the same files.

### Parallel example (Joel, Phase 1)

```
T001 repository      T002 ErrorCode      T003 ServiceCategoryResponse   (three files, in parallel)
```

---

## Implementation Strategy

### MVP (US1 + US2 on the backend, now)

1. Phase 1 (T001–T003).
2. Phase 2 US1 and Phase 3 US2 (T004–T012).
3. **Stop and validate**: `.\gradlew.bat build` passes with the unit tests.
4. Phases 4 and 5 add the validations of US3 and US4 to the same handler.

### Full delivery

1. Backend complete and green (T017) — no external dependency.
2. When **B-CU09** is in `main`: update the branch from `main` and do Phases 7 to 12 (Emanuel).
3. When **B-36** and **B-CU09** are in `main`: end-to-end checks T018 and T034.

---

## Notes

- `[US1]`–`[US4]` trace to the user stories of `spec.md`.
- Stories 3 and 4 are implemented inside the same handler as story 2; they do not need separate handler files.
- Tests follow the pattern of `GetHealthQueryTests` and the CU-09 handler tests: mock only the repository, use the real entity.
- Out of scope (pending in #36, not CU-11): schema rename, `created_at`/`updated_at`, updates of `lineamientos-base-de-datos.md` and `arquitectura.md`.
- Do not commit; the engineer reviews and integrates.
