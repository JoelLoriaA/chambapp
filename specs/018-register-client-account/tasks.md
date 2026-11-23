# Tasks: CU-08 — Register client account

**Input**: Design documents from `specs/018-register-client-account/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md) · [checklists/requirements.md](checklists/requirements.md)

**Owner**: Paolo (backend, frontend and documents)

**[P]**: Can run in parallel (different files, no pending dependency)

All code in English; user-facing text in Spanish. No new dependencies. Do not commit.

**Scope guard**: Se implementan de FR-001 a FR-012. Las 6 preguntas abiertas han sido resueltas con estándares de la industria (OWASP/NIST) y están integradas en estas tareas.

---

## Blockers (external dependencies, not tasks of CU-08)

| Id | Dependency | Blocks |
|----|------------|--------|
| **B-CU09** | `feature/CU-09-login` merged into `main`: `user_accounts`, `UserRole`, `UserAccountEntity`, `UserAccountRepository`, `doPost`, `AppRoutes`, `RequireSession`, `RequireRole`, `SessionProvider`, `features/auth` skeleton | Changeset **variant B** (`018-02` instead of `018-01`), end-to-end T028, and **all frontend tasks (T019–T027)** |
| **B-36** | Issue #36 merged into `main`: schema in English (`service_categories`) | Nothing in this feature |

Backend code, unit tests and documents (T001–T018, T033) have **no blockers**: repositories and `PasswordEncoder` are mocked.

---

## Phase 1: Setup — backend foundations (Paolo)

- [ ] T001 [Paolo] Add to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`: `FORMATO_CONTRASENA_INVALIDO(1004, "...")`, `FORMATO_TELEFONO_INVALIDO(1005, "...")`, `FORMATO_CORREO_INVALIDO(1006, "...")` in the `// Validaciones generales 1000 - 1999` block. Add `CORREO_EN_USO(2003, "...")`, `TELEFONO_EN_USO(2004, "...")` in the `// Seguridad y cuentas 2000 - 2999` block (keep CU-09's 2001 and 2002).
- [ ] T002 **[BLOCKED: B-CU09]** [Paolo] Check whether `UserAccountEntity.java`, `UserRole.java` and `UserAccountRepository.java` already exist, and choose the changeset variant:
  - **Not in `main` (CU-09 not merged)** → create the three files as in `data-model.md` and use changeset **variant A** (T005).
  - **In `main` (CU-09 merged)** → do **not** re-create them; add the public constructor to `UserAccountEntity` and `existsByEmail`/`existsByPhone` to the repository; use changeset **variant B** (T006).
- [ ] T003 [P] [Paolo] Create `RegisterClientAccountRequest.java` and `RegisterClientAccountResponse.java` exactly as in `data-model.md`. (No Bean Validation annotations).
- [ ] T004 [P] [Paolo] Create `RegisterClientAccountHandler.java` interface with `Command` and `sealed interface Result` including all variants: `Registered`, `MissingField`, `InvalidPasswordFormat`, `InvalidEmailFormat`, `InvalidPhoneFormat`, `EmailAlreadyInUse`, `PhoneAlreadyInUse`.

---

## Phase 2: Changesets (Paolo)

- [ ] T005 [Paolo] **If CU-09 is not in `main`** — create `018-01-create-user-accounts-table.sql` (variant A).
- [ ] T006 [Paolo] **If CU-09 is in `main`** — create `018-02-add-client-profile-columns.sql` (variant B). Register the chosen one in `db.changelog-master.xml`.

---

## Phase 3: US1 — Backend: create the account (P1) 🎯 MVP (Paolo)

**Goal**: `POST /api/public/auth/register` creates a `CLIENT` account with the four data and a BCrypt-hashed password.

- [ ] T007 [US1] [Paolo] Create `RegisterClientAccountHandlerImpl.java`: `@Component`, constructor-injected `UserAccountRepository` and `PasswordEncoder`. Implement the saving path: `trim()` name, `trim().toLowerCase()` email, normalize phone (remove hyphens), `passwordEncoder.encode(password)`, save entity, return `Registered`.
- [ ] T008 [US1] [Paolo] Create `RegisterClientAccountController.java`: Exhaustive `switch` mapping `Registered` to `201 Created`, and the error variants to their respective `400` or `409` codes.
- [ ] T009 [US1] [Paolo] Create `RegisterClientAccountHandlerTests.java`: Valid registration saves a client account with hashed password and returns the created account.
- [ ] T010 [Paolo] Run `.\gradlew.bat build` from `backend/`. Fix errors. **(MVP Checkpoint)**

---

## Phase 4: US2 — Backend: required fields (P2) (Paolo)

- [ ] T011 [US2] [Paolo] In `RegisterClientAccountHandlerImpl.java`, add **before** any lookup or save: `fullName` (after `trim()`), `phone` (after `trim()`), `email` (after `trim()`), `password` (no trim) null/empty checks → `MissingField(fieldName)`.
- [ ] T012 [US2] [Paolo] In tests, add parameterized `@CsvSource` for each missing field (null and empty `""`) and strings with only spaces (`"   "`) asserting `MissingField(...)` and `never().save(any())`.

---

## Phase 5: US3 — Backend: format validations (P2) (Paolo)

- [ ] T013 [US3] [Paolo] In the handler, add after missing field checks:
  - Password: `< 8` characters (counting spaces), or missing letter, or missing digit → `InvalidPasswordFormat()`.
  - Phone: remove hyphens, check exactly 8 digits → `InvalidPhoneFormat()`.
  - Email: check standard RFC 5322 simplified Regex and max 254 chars → `InvalidEmailFormat()`.
- [ ] T014 [US3] [Paolo] In tests, add cases for invalid password (`chamba`, `Chamba1`, `12345678`, `ChambaApp`), valid password (`Chamba12`), invalid phone (`123`, `abcdefgh`, `123456789`), valid phone (`8000-0002`, `80000002`), invalid email (`andrea.correo.cr`, `andrea@`, `a@b.c`), valid email.
- [ ] T015 [Paolo] Run `.\gradlew.bat build`.

---

## Phase 6: US4 — Backend: email/phone already in use (P3) (Paolo)

- [ ] T016 [US4] [Paolo] In the handler, add after format checks: `existsByEmail(normalizedEmail)` → `EmailAlreadyInUse()`. `existsByPhone(normalizedPhone)` → `PhoneAlreadyInUse()`.
- [ ] T017 [US4] [Paolo] In tests, add `emailAlreadyInUseIsRejected` and `phoneAlreadyInUseIsRejected` (mock returns true, assert variant and `never().save(any())`).
- [ ] T018 [Paolo] Run `.\gradlew.bat build`.

---

## Phase 7: US5 — Frontend: register form and confirmation (P3) — **BLOCKED: B-CU09** (Paolo)

**Purpose**: The screen. Everything here needs CU-09 merged.

- [X] T019 [Paolo] **[BLOCKED: B-CU09]** Confirm `doPost`, `AppRoutes`, `SessionProvider`, `features/auth` skeleton exist. If missing, stop.
- [X] T020 [P] [Paolo] **[BLOCKED: B-CU09]** Update `auth.types.ts` with `RegisterClientAccountRequest` and `Response`.
- [X] T021 [Paolo] **[BLOCKED: B-CU09]** Update `auth.service.ts`: `registrarCuenta` using `doPost`.
- [X] T022 [P] [Paolo] **[BLOCKED: B-CU09]** Create `RegisterForm.tsx` and CSS. Inputs for all fields. No API calls.
- [X] T023 [Paolo] **[BLOCKED: B-CU09]** Create `useRegisterClientAccount.ts` (`useMutation` wrapping `registrarCuenta`).
- [X] T024 [Paolo] **[BLOCKED: B-CU09]** Create `useRegisterForm.ts` (local state, `changeField`, `validate`, `reset`).
- [X] T025 [Paolo] **[BLOCKED: B-CU09]** Update `features/auth/index.ts` with named exports.
- [X] T026 [Paolo] **[BLOCKED: B-CU09]** Create `RegisterPage.tsx`. Handle submit, show confirmation or backend errors, handle cancel.
- [X] T027 [Paolo] **[BLOCKED: B-CU09]** Add public route `/register` to `AppRoutes.tsx`.

---

## Phase 8: Verification (Paolo)

- [ ] T028 [Paolo] **[BLOCKED: B-CU09]** With DB up, run quickstart scenarios against `POST /api/public/auth/register`:
  (1) valid → `201`; (2) missing fields → `400 1002`; (3) bad password → `400 1004`; (4) bad phone → `400 1005`; (5) bad email → `400 1006`; (6) duplicate email → `409 2003`; (7) duplicate phone → `409 2004`; (8) cancel → no row.
- [ ] T029 [Paolo] **[BLOCKED: B-CU09]** Security check: public route responds `201` even with a valid token; `/api/private/**` unaffected.
- [X] T030 [Paolo] **[BLOCKED: B-CU09]** Run `npm run build` and `npm run lint`. No errors. `features/auth/` imports from no other feature.
- [ ] T031 [Paolo] **[BLOCKED: B-CU09]** In browser: complete form, see confirmation; submit missing field, see message; cancel and confirm no account created.

---

## Phase 9: Documents (Paolo)

- [ ] T032 [Paolo] Update `docs/04-pruebas/CU-08-registrar-cuenta-de-cliente.feature` adding scenarios for phone-in-use, invalid phone format, invalid email format, and spaces-only fields.
- [ ] T033 [Paolo] Record in `docs/07-construccion/decisiones-de-diseno.md` the decisions made (OWASP/NIST, trim, regex formats, lengths).
- [ ] T034 [Paolo] Update `specs/018-register-client-account/checklists/requirements.md`: mark "No [NEEDS CLARIFICATION] markers remain" as complete.

---

## Execution Strategy

### MVP (US1 backend, now)
1. Phase 1 (T001-T004).
2. Phase 2 (T005 or T006).
3. Phase 3 (T007-T010) and run build. **Stop and validate.**

### Full backend delivery
1. US2 (T011-T012).
2. US3 (T013-T015).
3. US4 (T016-T018).

### Full delivery
1. Backend complete and green.
2. When **B-CU09** is in `main`: update branch, do Phase 7.
3. Run T028-T031 and T032-T034.

---

## Notes
- `[US1]`–`[US5]` trace to the user stories of `spec.md`.
- `FA-04` (cancel) is frontend-only and lives in T026.
- Do not commit; the engineer reviews and integrates.