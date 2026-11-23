# Implementation Plan: CU-02 — Register provider

**Branch**: `feature/CU-02-register-provider` | **Date**: 2026-11-22 | **Spec**: [spec.md](spec.md) | **Owner**: Emanuel

**Input**: Feature specification from `specs/012-register-provider/spec.md` (issue #12)

## Summary

A person without an account registers as a service provider in one public request: the backend creates, in a single transaction, the `user_accounts` row (role `SERVICE_PROVIDER`, with full name, phone, e-mail and hashed password) and the `provider_profiles` row in `PENDING_VERIFICATION`, with one or more active categories and one or more coverage cantons. Validations match CU-08 (same codes and messages) plus the cédula (9 digits) and the Costa Rican IBAN format. The same change closes the matching rule of RF-03 (gap 6, #45): `findAvailableForProvider` and the detail, reply and dismiss validations of CU-03 now require an `ACTIVE` profile whose categories include the request category and whose cantons include the request canton. A provider with a pending or rejected profile sees its status (and the rejection reason) on `ServiceProviderHomePage` and no requests (FA-04 of CU-09). Backend: one command, one query, three controllers, three tables in one changeset, one demo changeset. Frontend: feature `provider-profile` with the public registration form, a public route `/register/service-provider` linked from the login, and the status on the provider home.

Sequencing facts:

1. **CU-09.** `user_accounts`, the login for `SERVICE_PROVIDER`, `SessionProvider`, `RequireSession` and `RequireRole` are in `main`.
2. **CU-01.** The catalog (`provinces`, `cantons`), `service_requests` and `GET /api/public/provinces` (its comment says CU-02 reuses it) are in `main`.
3. **CU-11.** `service_categories` with the `active` flag and `GetActiveServiceCategoriesQuery` are in `main`.
4. **CU-03 and CU-04.** `ServiceRequestRepository.findAvailableForProvider`, the reply, dismiss and detail handlers, the demo provider `jorge.brenes@correo.cr` and the demos `013-02` and `014-04` are in `main`.
5. **CU-08 (NOT in `main`).** Branch `origin/feature/CU-08-register-client` (#75): changeset `018-02` (`full_name`, `phone` `NOT NULL` in `user_accounts`, `UNIQUE (phone)`), `UserAccountEntity` with `fullName` and `phone`, `existsByEmail` / `existsByPhone`, `RegisterClientAccountHandlerImpl` and `ErrorCode` 1004, 1005, 1006, 2003 and 2004. It was read with `git show`; nothing was merged. The registration code of this plan needs it (see "Sequencing").
6. **CU-10 depends on `provider_profiles`.** CU-02 owns the table `provider_profiles` and `GET /api/private/service-provider/profile`; CU-10 (Paolo) uses that table to approve or reject, and its spec adjusts to this one. This plan does not read or change the CU-10 spec.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, Spring Security (`PasswordEncoder` bean of `WebSecurityConfig`), React 19, TanStack React Query, Axios, React Router. **No new dependencies.**

**Storage**: PostgreSQL 16; three new tables (`provider_profiles`, `provider_categories`, `provider_coverage_cantons`); `user_accounts`, `service_categories`, `cantons`, `provinces` reused unchanged

**Testing**: JUnit 5 + Mockito (mock only repositories and the `PasswordEncoder`; entities are real), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: web service backend + SPA frontend

**Performance Goals**: registration in under 5 minutes of user time (SC-001); the available list stays one query

**Constraints**: do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` or `GlobalExceptionHandler`; no new dependencies; the public routes are the ones the spec asks for (see decision 4); no existing changeset is modified; `RegisterClientAccountHandlerImpl` is not modified; do not read or edit `.env` files

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ⚠ | Spec, branch and issue are consistent. CU-02, RF-02, RF-03, the `.feature`, the gap register and the note of #45 do not record the decisions of this spec (deferred photos, IBAN, cédula, matching rule); they are updated in the same PR (task T040) |
| II — Layers, handlers, `Result` variants, no Bean Validation | ✓ | One command and one query as records/sealed `Result`; `*Impl` with one public method; alternative flows are `Result` variants; no annotations in the DTOs |
| II — Entities never leave handlers | ✓ | Handlers return records; controllers map to DTOs; the full IBAN is never in a `Result` |
| III — English code, tables plural `snake_case`, UUID ids, `created_at`/`updated_at` | ✓ | Three tables with the timestamps; relation tables carry them with database defaults |
| IV — Schema only through Liquibase, one changeset per change | ✓ | `012-01` schema, `012-02` demo; no existing changeset edited |
| IV — Rules the database can protect are constraints | ✓ | `UNIQUE`, `CHECK` for the formats and the status, `FOREIGN KEY`s |
| V — Consistent frontend | ✓ | `features/provider-profile/`, pages as containers, server data in React Query, no imports from other features |
| VI — Only what the spec asks for | ✓ | No photos, no availability, no DIMEX, no CU-10 list, no profile editing |
| Security — `/api/public/**` only for health, sign-up and login | ⚠ | `POST /api/public/auth/register/service-provider` is sign-up. `GET /api/public/service-categories` is a read-only catalog needed by the public form (precedent: `GET /api/public/provinces`); recorded in `decisiones-de-diseno.md` (T040) |
| Security — everything else `/api/private/<role>/<resource>` | ✓ | `GET /api/private/service-provider/profile` |
| Security — secrets never in code | ✓ | Password hashed with the existing `PasswordEncoder`; the demo uses the hash already in `014-04` |

## Decisions already taken by the team (not re-opened here)

1. **Public registration in one transaction** (account with role `SERVICE_PROVIDER`, `full_name`, `phone`, `email`, `password_hash`, plus the profile in `PENDING_VERIFICATION`). `UserAccountEntity` gets a constructor that receives the role; the existing ones do not change.
2. **Validations equal to CU-08** (RS-03 password, 8-digit phone, e-mail format, e-mail and phone unique) with codes 1004, 1005, 1006, 2003, 2004. `RegisterClientAccountHandlerImpl` is not modified; the repeated validations are a technical debt that Joel records in `decisiones-de-diseno.md` (this spec does not write it).
3. **Identification**: only a physical cédula, 9 digits, accepted with or without hyphens and stored without hyphens, unique among profiles. DIMEX deferred (gap 13).
4. **Bank account**: Costa Rican IBAN (`CR` + 20 digits), format validation only, stored complete, shown only with the last 4.
5. **Categories**: one or more active (`provider_categories`). **Zone**: one or more cantons of the catalog (`provider_coverage_cantons`).
6. **Photos deferred**: not requested and not stored; recorded as gap 12 and FA-03 of the CU-02 `.feature` marked deferred.
7. **Availability** out of CU-02 (CU-14, gap 5); not required.
8. **Matching rule for RF-03** (closes #45 and gap 6): "a request reaches a provider if its profile is Active, the request category is among its categories and the request canton is among its coverage cantons". Applied in `findAvailableForProvider` and in the detail, reply and dismiss validations of CU-03 (a provider that does not match gets 6001).
9. **Minimum of FA-04 of CU-09**: the pending or rejected provider sees the status on entering (`ServiceProviderHomePage`) and no requests. Optional `rejection_reason` in the profile to show it; CU-10 fills it. The Admin's pending list is CU-10.
10. **Demo data**: a changeset gives `jorge.brenes@correo.cr` an `ACTIVE` profile with "Reparación de urgencia" and the cantons Paraíso, Oreamuno and Turrialba, found by e-mail and by name with subqueries. The main flow is tried with Mario Solís, who has no account.
11. **Frontend**: public route `/register/service-provider` linked from the login, like `/register` of CU-08. No file upload.
12. **Changesets** `012-01-…`, `012-02-…`; new error codes in the 7000 range. The `<changeSet>` entries of `db.changelog-master.xml` are ordered when the pull request is opened (this plan does not edit that file).

## Decisions taken in this plan (not in the documents or in the decisions above)

1. **Profile table name `provider_profiles`**, status enum `ProviderProfileStatus` (`PENDING_VERIFICATION`, `ACTIVE`, `REJECTED`). Confirmed by Joel: CU-02 owns this table (English names, no photo columns, optional `rejection_reason`) and CU-10 depends on it.
2. **Where each datum lives.** Full name, phone, e-mail and password hash live in `user_accounts` (as the group decided); the profile holds only what is specific to the provider: cédula, IBAN, status, reason. No duplicated columns.
3. **Relation tables** map as `@ManyToMany` + `@JoinTable` on `ProviderProfileEntity`. They still carry `id`, `created_at` and `updated_at` (constitution III) with database defaults, so Hibernate only writes the two foreign keys. The alternative (one entity per relation row) adds two entities and two repositories for no behavior.
4. **Public catalog of categories.** The form is public and the existing categories endpoint is `/api/private/client/...`. A new `GET /api/public/service-categories` returns active categories with **id and name only** (no fees), reusing `GetActiveServiceCategoriesQuery`. It is the same kind of exception as `GET /api/public/provinces` (CU-01) and is recorded in `decisiones-de-diseno.md`. Provinces and cantons use the existing public endpoint.
5. **Route of the registration:** `POST /api/public/auth/register/service-provider` (the client one is `POST /api/public/auth/register`). The response is `201` with the created account data, the status and the IBAN last 4.
6. **Reused error codes.** Unavailable or unknown category → `SERVICE_CATEGORY_UNAVAILABLE` (4001); unknown canton → `INVALID_LOCATION` (4002); missing field → `REQUIRED_FIELDS` (1002) with the field in `params[0]`. New in 7000: 7001 invalid cédula, 7002 cédula already in use, 7003 invalid IBAN, 7004 no profile. Expected outcomes answer `400` (convention of CU-04 and CU-08).
7. **Order of checks** (first failure wins): required fields in the order of CU-02 FA-01 (name, identification, phone, e-mail, password, bank account, categories, cantons) → password → phone → e-mail → cédula → IBAN → categories → cantons → uniqueness (e-mail, phone, cédula). Format errors come before the repository lookups, as in CU-08.
8. **Normalization.** Same as CU-08 for name, phone (hyphens removed) and e-mail (trimmed, lower case, ≤ 254 characters); cédula without hyphens; IBAN trimmed, without spaces and in upper case. The password is never trimmed. Duplicated category and canton ids count once.
9. **Matching rule in CU-03.** `ProviderProfileRepository.providerMatchesRequest(providerId, categoryId, cantonId)` is one boolean query used by the detail query, the reply handler and the dismiss handler, in the same step as the "not pending" check (→ `NotAvailable`, 6001, no new `Result` variant). It comes **after** the "already replied" check: a provider that answered a request keeps seeing its reply even if it no longer matches (FA-04 of CU-03 over FA-02, as already decided there). The list uses an `EXISTS` inside `findAvailableForProvider`, so the rule stays in one query.
10. **Profile query.** `GET /api/private/service-provider/profile` returns status, rejection reason and IBAN last 4 only; never the cédula or the full IBAN. A provider without a profile gets 7004. The detail/list for a pending or rejected provider needs no extra check: the rule already excludes them.
11. **Frontend.** New feature `provider-profile` (registration form, hooks, public catalogs, status block). It does **not** import from other features: it has its own `getProvinces` against `/api/public/provinces` and its own categories call. Categories are checkboxes; cantons are checkboxes grouped by province. `ServiceProviderHomePage` shows the status and hides the link "Solicitudes disponibles" unless the status is `ACTIVE`. The registration page redirects a user with session to the home of the role, like `RegisterPage` of CU-08.
12. **Mario's example data** (cédula 1-0000-0003, phone 8000-0004, IBAN ending in 4471, category "Flete", cantons Cartago and Paraíso) are invented for the `.feature` and the manual test; CU-09 already uses `mario.solis@correo.cr` / `Fletes2026`.
13. **Changeset author** `earaya`.
14. **No handling of a concurrent duplicate.** The handler checks uniqueness and the constraints protect it; two simultaneous registrations with the same data leave one registration and an unexpected error for the other (the transaction rolls back both rows). CU-08 behaves the same way and the spec only requires that nothing is left half done.
15. **Bank account is not unique.** No `UNIQUE` on `bank_account_iban`: two providers can register the same account (for example, a family business). There is no error code or check for it.

## Open questions

None.

## Project Structure

### Documentation (this feature)

```text
specs/012-register-provider/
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
│   │   ├── RegisterServiceProviderController.java       (POST /api/public/auth/register/service-provider)
│   │   ├── PublicServiceCategoryQueriesController.java  (GET  /api/public/service-categories)
│   │   └── ProviderProfileQueriesController.java        (GET  /api/private/service-provider/profile)
│   ├── request/RegisterServiceProviderRequest.java
│   └── responses/{RegisterServiceProviderResponse,ProviderProfileResponse,PublicServiceCategoryResponse}.java
├── handlers/
│   ├── commands/providers/RegisterServiceProviderHandler.java      (+ impl/)
│   ├── queries/providers/GetProviderProfileQuery.java              (+ impl/)
│   ├── commands/replies/impl/ReplyToRequestHandlerImpl.java        (MODIFIED: matching rule)
│   ├── commands/dismissals/impl/DismissRequestHandlerImpl.java     (MODIFIED: matching rule)
│   └── queries/availablerequests/impl/GetAvailableServiceRequestQueryImpl.java (MODIFIED: matching rule)
├── persistence/
│   ├── model/{ProviderProfileEntity,ProviderProfileStatus}.java
│   ├── model/UserAccountEntity.java                  (MODIFIED: +constructor with role)
│   └── repositories/ProviderProfileRepository.java
│       + ServiceRequestRepository (MODIFIED: findAvailableForProvider)
│       + UserAccountRepository (existsByEmail / existsByPhone: from CU-08)
└── exception/ErrorCode.java                          (MODIFIED: +7001..7004)

backend/src/main/resources/db/changelog/
├── 012-01-create-provider-profile-tables.sql
├── 012-02-insert-demo-provider-profile.sql
└── db.changelog-master.xml                           (MODIFIED: +2 changesets, order set when the PR opens)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/providers/RegisterServiceProviderHandlerTests.java
├── queries/providers/GetProviderProfileQueryTests.java
├── commands/replies/ReplyToRequestHandlerTests.java            (MODIFIED)
├── commands/dismissals/DismissRequestHandlerTests.java         (MODIFIED)
└── queries/availablerequests/GetAvailableServiceRequestQueryTests.java (MODIFIED)

frontend/src/
├── features/provider-profile/
│   ├── index.ts
│   ├── types/provider-profile.types.ts
│   ├── api/provider-profile.service.ts
│   ├── hooks/{useRegisterServiceProvider,useRegisterProviderForm,usePublicServiceCategories,usePublicProvinces,useProviderProfile}.ts
│   └── components/{ProviderRegistrationForm,ProviderProfileStatus}/(.tsx + .module.css)
├── pages/RegisterServiceProviderPage/RegisterServiceProviderPage.tsx
├── pages/LoginPage/LoginPage.tsx                       (MODIFIED: link)
├── pages/ServiceProviderHomePage/ServiceProviderHomePage.tsx (MODIFIED: status, link only if active)
└── routes/AppRoutes.tsx                                (MODIFIED: +1 public route)

docs/                                                   (MODIFIED by task T040)
```

## Sequencing and dependencies

All tasks of CU-02, backend, frontend and documents, are Emanuel's.

| Part | Depends on | When |
|------|------------|------|
| Changesets, `ProviderProfile*`, `ProviderProfileRepository`, matching rule in the CU-03 files, the profile query, the public categories endpoint, documents | Nothing outside `main` | Now |
| `RegisterServiceProviderHandlerImpl`, its controller and tests, `UserAccountEntity` constructor, `ErrorCode` 1004–1006 and 2003–2004 reuse | **CU-08 in `main`** (or the engineer merging `origin/feature/CU-08-register-client` into this branch): `UserAccountEntity.fullName/phone`, `existsByEmail/existsByPhone`, `018-02` | When CU-08 merges; the code compiles against the CU-08 version of the entity |
| End-to-end test | Changesets applied (`018-02`, `014-04`, `013-02`, `012-01`, `012-02`) and the demo context | After the backend build is green |
| Frontend | The backend contract (data-model.md); the login link also edits `LoginPage`, which CU-08 edits too | After the backend contract is fixed |

Merge notes: `ErrorCode.java`, `UserAccountEntity.java`, `UserAccountRepository.java`, `db.changelog-master.xml`, `LoginPage.tsx`, `ServiceProviderHomePage.tsx` and `AppRoutes.tsx` are edited by other branches too (CU-08, CU-09 follow-ups, CU-10); the branch merged second resolves small textual conflicts. `012-xx` ids do not collide with existing ones; the include order is set when the PR opens.

## Complexity Tracking

| Exception | Why needed | Simpler alternative rejected because |
|-----------|-----------|--------------------------------------|
| Three tables | Profile, categories and cantons are three different facts; categories and cantons are many-to-many | Storing lists in one text column, which the matching query and the foreign keys could not protect |
| `GET /api/public/service-categories` | The registration form is public and must list the active categories | Reusing the private client endpoint, which needs a session the person does not have |
| `providerMatchesRequest` (boolean query) used by three handlers | One definition of the rule for detail, reply and dismiss | Loading the profile and comparing sets in each handler, which repeats the rule three times |
| Validations repeated from CU-08 | `RegisterClientAccountHandlerImpl` must not change | Extracting a shared component now, which edits a file of another branch (technical debt noted by Joel in `decisiones-de-diseno.md`) |
