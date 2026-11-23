# Implementation Plan: CU-10 — Review and verify provider profiles

**Branch**: `feature/CU-10-review-provider-profiles` | **Date**: 2026-11-22 | **Spec**: [spec.md](spec.md) | **Owner**: Paolo

**Input**: Feature specification from `specs/020-verify-provider/spec.md` (issue #20)

## Summary

The Administrator opens the list of profiles in `PENDING_VERIFICATION` (oldest first), opens one profile to read the provider's name, e-mail, phone, identification number, categories and coverage cantons, and decides: approving moves the profile to `ACTIVE`, rejecting moves it to `REJECTED` with a mandatory reason of at most 500 characters. Both decisions record who decided and when and take a pessimistic write lock on the profile row, and both re-check that the profile is still `PENDING_VERIFICATION` after the lock, so two Administrators cannot decide the same profile twice. The provider sees the outcome on `ServiceProviderHomePage` through the `GET /api/private/service-provider/profile` of CU-02 (which already returns `status` and `rejectionReason`); there are **no** photographs and **no** notifications (gaps 12 and 14, both "Diferida").: two commands, two queries, four routes under `/api/private/admin/provider-profiles` (role `ADMIN`), one changeset, two new error codes. Frontend: feature `provider-verification` with `PendingProviderProfilesPage` and `ProviderProfileReviewPage`, and the link from the Administrator home.

The base table `provider_profiles` already exists in the branch: `feature/CU-02-register-provider` was merged into `feature/CU-10-review-provider-profiles` (merge commit `6adfb6b`). This plan adds one changeset and the transition methods the entity of CU-02 deliberately left out.

Sequencing facts:

1. **CU-02 is in the branch** (merge `6adfb6b`): changeset `012-01` with `provider_profiles` (`status` enum, `rejection_reason VARCHAR(500) NULL`, `identification_number VARCHAR(9)` with a 9-digit `CHECK`, `bank_account_iban` with no `UNIQUE`), `provider_categories`, `provider_coverage_cantons`; `ProviderProfileEntity` (getters only, `PENDING_VERIFICATION` in the public constructor), `ProviderProfileStatus`, `ProviderProfileRepository`. It is **not** in `main` yet, so this branch cannot open its PR before CU-02 merges, or both are merged together. The demo profile of Jorge (`012-02`) and the registration handlers arrive in CU-02's next batch.
2. **CU-09 is in `main`**: `user_accounts`, login, `SessionProvider`, `RequireSession`, `RequireRole`, `SessionContextHolder`, the `ADMIN` role seed and `WebSecurityConfig` (it already restricts `/api/private/admin/**` to `ROLE_ADMIN`; it is **not** modified).
3. **CU-08 is in `main`** (merged with CU-02): `user_accounts.full_name`, `phone` and the `UNIQUE (phone)`, so the profile of a provider always has a full name and a phone.
4. **CU-11 is in `main`**: `GET`/`POST /api/private/admin/service-categories` and the Administrator page pattern (`/admin/service-categories`), which this plan copies.
5. **CU-03, CU-04 and CU-05 are in `main`**: `providerMatchesRequest` and `findAvailableForProvider` already filter by `ACTIVE`, so an approved profile starts matching requests with no further work, and `UpdateServiceStatusHandlerImpl`/`HireProviderHandlerImpl` do not change.
6. **The old spec of this folder was replaced.** The spec, the checklist and this plan are the only documents of the feature; the branch name stays `feature/CU-10-review-provider-profiles`.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, React 19, TanStack React Query, Axios, React Router. **No new dependencies.**

**Storage**: PostgreSQL 16; one new changeset on the existing `provider_profiles` table; `user_accounts`, `provider_categories`, `provider_coverage_cantons`, `service_categories`, `cantons` and `provinces` reused unchanged

**Testing**: JUnit 5 + Mockito (mock only repositories; entities are real), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: web service backend + SPA frontend

**Performance Goals**: the pending list stays at two queries (profiles plus accounts) for up to 200 pending profiles; a decision locks one row and answers in 2 s under normal load.

The list item carries name, identification, e-mail, phone, categories and coverage cantons (FR-003); the detail adds the status, the rejection reason and the decision audit.

**Constraints**: do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` or `GlobalExceptionHandler`; no new dependencies; no route under `/api/public/`; no existing changeset is edited; the CU-02 files that already exist are **extended**, not rewritten; do not read or edit `.env` files

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ⚠ | Spec, branch and issue #20 are consistent, but the old spec of the folder was replaced and the coverage of the `.feature` loses the photographs. Brechas 12 and 14 are registered in the gap table, CU-10 `.feature` and CU with the provisional-coverage note in the same PR (T041) |
| II — Layers, handlers, `Result` variants, no Bean Validation | ✓ | Two commands and two queries, each a `record`/`sealed interface` nested in its interface; `*Impl` with one public method; FA-01 to FA-04 are `Result` variants (`MissingField`, `ProfileNotPending`, `ProfileNotFound`); no annotations in the DTOs |
| II — Entities never leave handlers | ✓ | Handlers return records; the controller maps to DTOs; no `ProviderProfileEntity` in a `Result` or a `Response` |
| II — One command *or* one query, never both | ✓ | Approve and reject are two commands, because the group decided separate transactions and separate endpoints; the list and the detail are two queries |
| III — English code, tables plural `snake_case`, UUID ids, `created_at`/`updated_at` | ✓ | New columns `decided_at`, `decided_by` on an existing plural table; no new table |
| IV — Schema only through Liquibase, one changeset per change | ✓ | `020-01-add-verification-decision-columns.sql` on `provider_profiles`; `012-01` is not edited; no demo data is needed (the demo profile arrives with CU-02) |
| IV — Rules the database can protect are constraints | ✓ | `fk_provider_profiles_decided_by` → `user_accounts(id)`; the `CHECK` of `status` already restricts the three states; the 500-character limit is the `VARCHAR(500)` of CU-02 |
| V — Consistent frontend | ✓ | `features/provider-verification/`, pages as containers, presentational components, server data in React Query, no imports from another feature |
| VI — Only what the spec asks for | ✓ | No photographs, no notifications, no undo, no editing, no document upload, no pagination |
| Security — `/api/public/**` only for health, sign-up and login | ✓ | No new public route |
| Security — everything else `/api/private/<role>/<resource>` | ✓ | Four routes under `/api/private/admin/provider-profiles`; `WebSecurityConfig` already maps the prefix to `ROLE_ADMIN` |
| Security — secrets never in code | ✓ | Nothing secret is touched |

## Decisions already taken by the team (not re-opened here)

1. **Routes**: `GET /api/private/admin/provider-profiles` (list), `GET /api/private/admin/provider-profiles/{id}` (detail), `POST /api/private/admin/provider-profiles/{id}/approval` and `POST /api/private/admin/provider-profiles/{id}/rejection`, all restricted to `ADMIN` by the `/api/private/admin/**` prefix of `WebSecurityConfig`. Complementary resources in the path, as `/cancel` of CU-01.
2. **Two commands, not one**: `ApproveProviderProfileHandler` and `RejectProviderProfileHandler`, so each has a single reason to change, its own `Result` and its own endpoint.
3. **Concurrency**: both handlers read the profile with a pessimistic write lock (`@Lock(PESSIMISTIC_WRITE)` in the repository) and, **after** the lock, re-check `PENDING_VERIFICATION`. Two simultaneous decisions leave one decision and one `PROVIDER_PROFILE_NOT_PENDING`.
4. **Queries**: `GetPendingProviderProfilesQuery` and `GetProviderProfileQuery`.
5. **Errors**: `8001 PROVIDER_PROFILE_NOT_PENDING`, `1002 REQUIRED_FIELDS` with `params = ["reason"]` for FA-02, `7004 PROVIDER_PROFILE_NOT_FOUND` (already defined in CU-02) for a detail of an unknown profile.
6. **Frontend**: feature `provider-verification` with `PendingProviderProfilesPage` and `ProviderProfileReviewPage`; the Administrator home (`/admin`) links to `/admin/provider-profiles`, which today only renders the temporary text `Inicio del Administrador de la Plataforma`.
7. **No notifications** (brecha 14, Diferida): the provider reads its status with the query of CU-02.
8. **No photographs** (brecha 12, Diferida): the review compares name and identification number only.
9. **Audit of the decision** (FR-014): `decided_at` and `decided_by` on `provider_profiles`, set by the entity.
10. **Approving clears the reason**: an earlier rejection reason never survives an approval. It is harmless today because a decided profile cannot be decided again, but it keeps the two facts consistent.
11. **The decision is final**: no undo (the spec does not ask for it).

## Decisions taken in this plan (not in the documents or in the decisions above)

1. **Package**: `handlers.commands.verification` and `handlers.queries.verification`, the component `Verificación de prestadores` that already lists CU-10 in `lineamientos-backend.md` section 1. The interface names are the ones the team fixed.
2. **Pessimistic lock with a derived query.** `ProviderProfileRepository` gets:
   ```java
   @Lock(LockModeType.PESSIMISTIC_WRITE)
   Optional<ProviderProfileEntity> findWithLockById(UUID id);
   ```
   Same style as `ServiceRequestRepository.findWithLockById` of CU-04.
3. **List query in one JPQL, ordered oldest first.**
   ```java
   @Query("""
          SELECT p FROM ProviderProfileEntity p
            JOIN FETCH p.categories
            JOIN FETCH p.coverageCantons
          WHERE p.status = cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus.PENDING_VERIFICATION
          ORDER BY p.createdAt ASC, p.id ASC
          """)
   List<ProviderProfileEntity> findPendingForVerification();
   ```
   `JOIN FETCH` avoids one query per profile for categories and cantons (the relation sets are `LAZY`). `p.id` breaks ties so two profiles created in the same instant keep a stable order (spec edge case). The `account_id` of each row is resolved with `UserAccountRepository.findAllById` **in one call**, so the list is two queries in total, never one per row.
4. **Categories and cantons of the detail are resolved in the entity mapping**, not with N+1 queries: the detail uses `findById` (a lazy entity is enough inside the `@Transactional(readOnly = true)` method) and the handler reads `getCategories()` and `getCoverageCantons()` while the transaction is open.
5. **The identification is formatted for display.** The number is stored without hyphens (CU-02) and the response shows it as `9-9999-9999`: `identificationNumber.substring(0, 1) + "-" + substring(1, 5) + "-" + substring(5)`. Only display; the stored data does not change. The formatting lives in a private method of the two impls (`VerificationFormat` is not worth a shared class for two call sites and would be a third file to test).
6. **What the responses carry.** List item: `id`, `fullName`, `identificationNumber` (formatted), `email`, `phone`, `categories` (names), `coverageCantons` (as `"Provincia, Cantón"`) and `registeredAt`, which is exactly FR-003 and the data the Administrator compares when there are no photographs. Detail: the same plus `status`, `rejectionReason`, `decidedAt`. **Never** `bankAccountIban` (FR-018), never the password hash, never `accountId`.
7. **Order of checks in the commands** (first failure wins, nothing is saved): approve → `findWithLockById` empty → `ProfileNotFound`; status not `PENDING_VERIFICATION` → `ProfileNotPending`; otherwise `approve`. Reject → **missing reason first** (before touching the database, so FA-02 is cheap and cannot leak whether the profile exists), then the lock, then not-found, then the status, then `reject(reason)`. The reason is trimmed before checking it; a reason of only spaces is `MissingField("reason")`, consistent with CU-02's trimming of `fullName`.
8. **The reason above 500 characters gets its own code**: FR-008 fixes the limit and the column is `VARCHAR(500)`, so the handler checks `reason.length() > 500` and returns `Result.ReasonTooLong()`, mapped to `8002 REASON_TOO_LONG` (`"El motivo no puede tener más de 500 caracteres"`) in the same 8000 block. Reusing 1002 would tell the user that a required field is missing, and 8001 is about the status, not about the text.
9. **`decided_at` and `decided_by` are set on approve and on reject**, and the administrator id comes from `SessionContextHolder.getSession().id()` in the controller, never from the body.
10. **`decided_by` is `NULL`-able with a foreign key and no `ON DELETE`**: if an Administrator account were ever deleted the row would block the deletion, which is the desired behaviour for an audit column.
11. **Nothing the decision writes is `updatable = false`.** The profile is created by CU-02 and approving or rejecting is an `UPDATE`: `status`, `rejection_reason`, `decided_at`, `decided_by` and `updated_at` stay writable and appear in the `UPDATE` Hibernate issues. `updatable = false` remains only on `account_id`, `identification_number` and `created_at`, which CU-02 already marks so because they never change after the insert.
12. **Repository additions only, no CU-02 file rewritten**: `ProviderProfileEntity` gains four methods and no setter; `ProviderProfileRepository` gains two methods. The controllers of CU-02 are untouched.
13. **Error code block `// Provider verification 8000 - 8999`** appended after `// Provider profile 7000 - 7999`.
14. **The frontend does not re-implement the 500-character rule**: the textarea gets `maxLength={500}` and a counter (FR-008), and the server messages are shown through `getErrorMessage` and `getErrorResponse` as in CU-11.
15. **After a decision the page returns to the list** and invalidates `['pending-provider-profiles']`; the detail invalidates `['provider-profile', id]` too. Approving or rejecting removes the profile from the pending list on the next fetch, which is the "el sistema retira el perfil de la lista" of the main flow.
16. **CI/PR note**: the branch needs CU-02 in `main` (or a combined PR) because `provider_profiles` and the entity come from it; this is recorded for the engineer, not a code change.

## Open questions

None for the code. Two points belong to the engineer, not to this plan:

1. **Merge order**: CU-02 must reach `main` before (or together with) this PR. The branch already carries the merge commit, so a rebase is not needed, but the PR description has to say it.
2. **Status code of a successful rejection**: the plan answers `200` with the updated profile, as the detail of the main flow does, so the screen can show the final state without a second call. The spec does not fix it; `204` would be equally valid.

## Project Structure

### Documentation (this feature)

```text
specs/020-verify-provider/
├── plan.md           (this file)
├── data-model.md
├── tasks.md
├── spec.md
└── checklists/requirements.md
```

### Source Code

```text
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   ├── PendingProviderProfileQueriesController.java  (GET /api/private/admin/provider-profiles)
│   │   ├── ProviderProfileReviewQueriesController.java   (GET /api/private/admin/provider-profiles/{id})
│   │   ├── ApproveProviderProfileController.java         (POST .../{id}/approval)
│   │   └── RejectProviderProfileController.java          (POST .../{id}/rejection)
│   ├── request/RejectProviderProfileRequest.java
│   └── responses/{PendingProviderProfileResponse,ProviderProfileDetailResponse}.java
├── handlers/
│   ├── commands/verification/
│   │   ├── ApproveProviderProfileHandler.java       (+ impl/)
│   │   └── RejectProviderProfileHandler.java        (+ impl/)
│   └── queries/verification/
│       ├── GetPendingProviderProfilesQuery.java     (+ impl/)
│       └── GetProviderProfileQuery.java             (+ impl/)
├── persistence/
│   ├── model/ProviderProfileEntity.java             (MODIFIED: transitions and getters)
│   └── repositories/ProviderProfileRepository.java  (MODIFIED: +2 queries)
└── exception/ErrorCode.java                         (MODIFIED: +8001, +8002)

backend/src/main/resources/db/changelog/
├── 020-01-add-verification-decision-columns.sql
└── db.changelog-master.xml                          (MODIFIED: +1 changeset at the end)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/verification/ApproveProviderProfileHandlerTests.java
├── commands/verification/RejectProviderProfileHandlerTests.java
├── queries/verification/GetPendingProviderProfilesQueryTests.java
└── queries/verification/GetProviderProfileQueryTests.java

frontend/src/
├── features/provider-verification/
│   ├── index.ts
│   ├── types/provider-verification.types.ts
│   ├── api/provider-verification.service.ts
│   ├── hooks/{usePendingProviderProfiles,useProviderProfileDetail,useApproveProviderProfile,useRejectProviderProfile}.ts
│   └── components/{PendingProviderProfileList,ProviderProfileDetail,RejectionForm}/(.tsx + .module.css)
├── pages/PendingProviderProfilesPage/PendingProviderProfilesPage.tsx
├── pages/ProviderProfileReviewPage/ProviderProfileReviewPage.tsx
└── routes/AppRoutes.tsx                             (MODIFIED: +2 admin routes)

docs/                                                (MODIFIED by task T041)
```

## Sequencing and dependencies

All tasks of CU-10, backend, frontend and documents, are Paolo's.

| Part | Depends on | When |
|------|------------|------|
| Changeset `020-01`, entity transitions, repository queries, `ErrorCode` 8001/8002 | Nothing outside the branch (CU-02 already merged) | Now |
| Handlers, controllers and their unit tests | The changeset and the repository queries | After T002–T005 |
| End-to-end test against the database | A `PENDING_VERIFICATION` profile: the demo profile of `012-02` (CU-02's next batch) or Mario Solís registered with `POST /api/public/auth/register/service-provider` | After the backend build is green and CU-02's registration is in |
| Frontend | The backend contract of `data-model.md` | After T020 |
| Documents | Nothing | Any time |

Merge notes: `ErrorCode.java`, `db.changelog-master.xml`, `AppRoutes.tsx` and `ServiceProviderHomePage.tsx` are edited by other branches too (CU-02, CU-03, CU-05); this branch merged CU-02 already, so the master changelog and `ErrorCode` conflicts appear only if CU-02 changes them again. The `020-xx` id does not collide with existing ones.

## Complexity Tracking

| Exception | Why needed | Simpler alternative rejected because |
|-----------|-----------|--------------------------------------|
| Two commands instead of one `DecideProviderProfileHandler` | The team fixed separate handlers; approve and reject have different inputs (the reason) and different failure messages | One command with a nullable reason and an `if` on the decision, which mixes two transactions' worth of rules in one method |
| Two queries instead of one with a filter | The list excludes other statuses and the detail needs any status; the shapes differ (list item vs full detail); they run from two different pages | One query with a `onlyPending` flag, which returns a list to a caller that wants one profile |
| Two new error codes in 8000 | `PROVIDER_PROFILE_NOT_PENDING` is not a validation and 7004 means "not found"; the reason length needs its own message | Reusing 1002 for the length, which would tell the user a required field is missing |
| `decided_at`/`decided_by` columns | FR-014 asks to know who decided and when; no existing column holds it | A log file, which the spec rules out as "the record of the decision" |
