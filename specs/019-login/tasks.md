# Tasks: CU-09 — Login

**Input**: Design documents from `specs/019-login/`

**Prerequisites**: [plan.md](plan.md) · [spec.md](spec.md) · [data-model.md](data-model.md) · [contracts/login.md](contracts/login.md) · [research.md](research.md) · [quickstart.md](quickstart.md)

**Owners**: Joel = backend | Emanuel = frontend

**[P]**: Can run in parallel (different files, no pending dependency)

---

## Phase 1: Setup — shared prerequisites

**Purpose**: Changes that must land before any backend or frontend work begins.

- [X] T001 [Joel] Generate a real BCrypt hash for `Admin2026!` using the project's `PasswordEncoder`: write a temporary `@Test` in `backend/src/test/` that calls `new BCryptPasswordEncoder().encode("Admin2026!")`, print the result, copy the 60-char `$2a$12$...` hash, then delete the test; keep the plaintext password and the generated hash on hand for T002 and T006
- [X] T002 [Joel] Add `ADMIN_PASSWORD_HASH=<hash-from-T001>` to `.env.example` at the **repository root** (not inside `backend/`); verify that docker-compose does not expand `$` signs inside the hash by running `docker-compose config` and inspecting the output — if the hash is mangled, wrap the value in single quotes (`ADMIN_PASSWORD_HASH='$2a$12$...'`) so the shell does not interpret `$`
- [X] T003 [P] [Joel] Add `jwt.expiration: 18000000` (5 h in ms) and `spring.liquibase.parameters.admin_password_hash: ${ADMIN_PASSWORD_HASH}` to `backend/src/main/resources/application.yml` (under the existing `jwt:` and `spring.liquibase:` keys respectively)
- [X] T004 [P] [Joel] Modify `backend/src/main/java/cr/ac/ucr/chambapp/security/JwtProvider.java`: remove the `JWT_TOKEN_VALIDITY` constant; add a `long expiration` field; update the constructor to accept `String secret, long expiration`; replace `JWT_TOKEN_VALIDITY` with `this.expiration` in `doGenerateToken`
- [X] T005 [Joel] Modify `WebSecurityConfig.java`: add `@Value("${jwt.expiration}") long jwtExpiration` to the constructor parameters and pass it to `new JwtProvider(secret, jwtExpiration)` inside `jwtProvider()` (depends on T004)
- [ ] T006 [P] [Emanuel] Install React Router in the frontend: run `npm install react-router-dom` from `frontend/`; verify `react-router-dom` appears in `frontend/package.json` dependencies

---

## Phase 2: Backend Foundation (Joel)

**Purpose**: Database layer and persistence — MUST be complete before any handler or controller work.

**⚠️ CRITICAL**: Backend phases 3 and 4 cannot begin until this phase is complete.

- [X] T007 Create `backend/src/main/resources/db/changelog/004-create-user-accounts-table.sql` with the exact DDL from `data-model.md`: table `user_accounts`, columns `id UUID NOT NULL DEFAULT gen_random_uuid()`, `email VARCHAR(255) NOT NULL`, `password_hash VARCHAR(255) NOT NULL`, `role VARCHAR(20) NOT NULL`, `failed_attempts INT NOT NULL DEFAULT 0`, `locked_until TIMESTAMPTZ NULL`, `created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()`, `updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()`; constraints `pk_user_accounts` (PRIMARY KEY), `uq_user_accounts_email` (UNIQUE email), `ck_user_accounts_role` (CHECK role IN ('CLIENT','SERVICE_PROVIDER','ADMIN')), `ck_user_accounts_attempts` (CHECK failed_attempts >= 0)
- [X] T008 Create `backend/src/main/resources/db/changelog/005-insert-admin-account.sql`: `INSERT INTO user_accounts (email, password_hash, role) VALUES ('admin@chambapp.cr', '${admin_password_hash}', 'ADMIN');` — the `${admin_password_hash}` token is replaced at runtime by Liquibase using the value from `spring.liquibase.parameters.admin_password_hash` (configured in T003)
- [X] T009 Add two `<changeSet>` entries to `backend/src/main/resources/db/changelog/db.changelog-master.xml`: changeset id="4" author="jloria" pointing to `db/changelog/004-create-user-accounts-table.sql`, and changeset id="5" author="jloria" pointing to `db/changelog/005-insert-admin-account.sql`
- [X] T010 [P] Create `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/UserRole.java`: `public enum UserRole { CLIENT, SERVICE_PROVIDER, ADMIN }` — no additional methods; `UserRole.name()` returns the string directly (matches `WebSecurityConfig.ROLE_CLIENT = "CLIENT"` etc.)
- [X] T011 [P] Create `backend/src/main/java/cr/ac/ucr/chambapp/persistence/model/UserAccountEntity.java`: `@Entity @Table(name = "user_accounts")`; UUID id with `@GeneratedValue(strategy = UUID)`; String email; String passwordHash; `@Enumerated(EnumType.STRING)` UserRole role; int failedAttempts; `@Column(nullable = true)` OffsetDateTime lockedUntil; OffsetDateTime createdAt; OffsetDateTime updatedAt; `protected` no-arg JPA constructor; `@PrePersist`/`@PreUpdate` to set `updatedAt = OffsetDateTime.now()`; constants `MAX_FAILED_ATTEMPTS = 5` and `LOCK_DURATION_MINUTES = 15`; business methods: `registerFailedAttempt()` (increments counter; if counter reaches MAX sets `lockedUntil = now + 15 min`), `resetCounter()` (sets `failedAttempts = 0` and `lockedUntil = null`), `isLocked()` (`lockedUntil != null && lockedUntil.isAfter(OffsetDateTime.now())`), `lockExpired()` (`lockedUntil != null && !lockedUntil.isAfter(OffsetDateTime.now())`), `minutesUntilUnlock()` (whole minutes to `lockedUntil`, minimum 0)
- [X] T012 Create `backend/src/main/java/cr/ac/ucr/chambapp/persistence/repositories/UserAccountRepository.java`: interface extending `JpaRepository<UserAccountEntity, UUID>` with `Optional<UserAccountEntity> findByEmail(String email)`; no `@Repository` annotation (ArchUnit requires Spring Data interfaces without it) — depends on T010, T011

---

## Phase 3: US1 + US2 + US3 — Backend Login Endpoint (Joel) [P with Phase 3 Frontend]

**Goal**: Fully working `POST /api/public/auth/login` endpoint returning JWT on success (US1), generic error on wrong credentials (US2), and lock details on blocked account (US3).

**Independent test**: All 8 curl scenarios in `quickstart.md` pass against the running backend.

- [X] T013 [P] [US1] Add two new constants to `backend/src/main/java/cr/ac/ucr/chambapp/exception/ErrorCode.java`: `INVALID_CREDENTIALS(2001, "Correo electrónico o contraseña incorrectos")` and `ACCOUNT_LOCKED(2002, "Cuenta bloqueada. Puede intentarlo en {0} minutos")` in the 2000–2999 (access and accounts) range
- [X] T014 [P] [US1] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/request/LoginRequest.java`: `public record LoginRequest(String email, String password) {}` — no Bean Validation annotations; validation is the handler's responsibility
- [X] T015 [P] [US1] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/responses/LoginResponse.java`: `public record LoginResponse(String token) {}`
- [X] T016 [US1] Create `backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/auth/LoginHandler.java`: interface with `Result handle(Command command)`; `record Command(String email, String password)` nested inside; `sealed interface Result` with three variants: `record Success(String token) implements Result`, `record InvalidCredentials() implements Result`, `record AccountLocked(long minutesRemaining) implements Result`
- [X] T017 [US1] Create `backend/src/main/java/cr/ac/ucr/chambapp/handlers/commands/auth/impl/LoginHandlerImpl.java`: `@Component` implementing `LoginHandler`, `@Transactional` on `handle`, constructor-injected `UserAccountRepository`, `PasswordEncoder`, and `JwtProvider`; implement the flow from `data-model.md`: (1) `findByEmail` → empty → `InvalidCredentials`; (2) `lockExpired()` → `resetCounter()` + save; (3) `isLocked()` → `AccountLocked(minutesUntilUnlock())`; (4) `passwordEncoder.matches(command.password(), entity.getPasswordHash())` false → `registerFailedAttempt()` + save → if `failedAttempts >= MAX_FAILED_ATTEMPTS` return `AccountLocked(LOCK_DURATION_MINUTES)` else return `InvalidCredentials`; (5) `resetCounter()` + save → build `AuthenticatedUser(entity.getId(), entity.getEmail(), entity.getEmail(), entity.getPasswordHash(), List.of(new SimpleGrantedAuthority(entity.getRole().name())))` → `jwtProvider.generateToken(user)` → `Success(token)` — depends on T012, T013, T016
- [X] T018 [US1] Create `backend/src/main/java/cr/ac/ucr/chambapp/api/controllers/LoginController.java`: `@RestController @RequestMapping("/api/public/auth/login")`; single `@PostMapping` method `login(@RequestBody LoginRequest request)` returning `ResponseEntity<?>`; call `SessionContextHolder.getSession().correlationId()` for the correlation ID in `ErrorResponse`; exhaustive `switch` on result: `Success` → `200 ResponseEntity.ok(new LoginResponse(token))`; `InvalidCredentials` → `400 ErrorResponse.of(INVALID_CREDENTIALS, correlationId)`; `AccountLocked` → `400 ErrorResponse.of(ACCOUNT_LOCKED, correlationId, String.valueOf(locked.minutesRemaining()))` — depends on T013, T014, T015, T016, T017
- [X] T019 [US1] Create `backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/commands/auth/LoginHandlerTests.java`: `@ExtendWith(MockitoExtension.class)`, `@Mock UserAccountRepository`, `@Mock PasswordEncoder`, `@Mock JwtProvider`, `@InjectMocks LoginHandlerImpl`; one test per `.feature` scenario: `successfulLoginResetsCounter`, `wrongPasswordReturnsInvalidCredentials`, `emailNotRegisteredReturnsInvalidCredentials`, `fifthFailedAttemptLocksAccountFor15Minutes`, `attemptWhileLockedReturnsAccountLocked`, `loginAfterLockExpiresSucceeds`, `counterResetOnLockExpiry` (7 test methods, following the naming convention from `lineamientos-backend.md` section 10) — depends on T016, T017

---

## Phase 3 (parallel): Frontend Foundation (Emanuel) [P with T013–T019]

**Purpose**: Session context, routing infrastructure, and http service extensions — these can be built while Joel works on the backend endpoint.

- [ ] T020 [P] [US1] Add to `frontend/src/services/http.service.ts`: (a) `export const doPost = async <T>(url: string, body: unknown): Promise<T>` posting JSON and returning `response.data`; (b) a request interceptor on `http` that reads `localStorage.getItem('chambapp_session')`, parses the JSON, and if a token exists adds `Authorization: Bearer <token>` to requests whose URL starts with `/api/private/`; (c) a response interceptor that on status 401 clears `localStorage.removeItem('chambapp_session')` and sets `window.location.href = '/login'`
- [ ] T021 [P] [US1] Create `frontend/src/stores/SessionProvider.tsx`: define `SessionUser` interface (import from `auth.types.ts` once T022 exists, or define inline for now); create `SessionContext` with `React.createContext`; `SessionProvider` component reads `localStorage.getItem('chambapp_session')` on mount to initialise state; exposes `session: SessionUser | null`, `login(user: SessionUser): void` (saves to state and localStorage), and `logout(): void` (clears state and localStorage); export `SessionContext` and `SessionProvider`
- [ ] T022 [P] [US1] Create `frontend/src/stores/useSession.ts`: `export const useSession = () => { const ctx = useContext(SessionContext); if (!ctx) throw new Error('useSession must be used inside SessionProvider'); return ctx; }` — depends on T021
- [ ] T023 [P] [US1] Create `frontend/src/routes/RequireSession.tsx`: reads session with `useSession()`; if `session` is null renders `<Navigate to="/login" replace />`; otherwise renders `<Outlet />` — depends on T022
- [ ] T024 [US1] Create `frontend/src/routes/AppRoutes.tsx`: use `<BrowserRouter>`, define `/login` → `<LoginPage />` (lazy or direct import), and a protected subtree under `<RequireSession>` with `/client/*`, `/service-provider/*`, and `/admin/*` placeholder routes; for now stub pages with `<p>Role home</p>` are acceptable — depends on T021, T023
- [ ] T025 [US1] Update `frontend/src/App.tsx`: wrap content with `<SessionProvider>` and render `<AppRoutes />` instead of `<InicioPage />`; `main.tsx` already provides `<QueryClientProvider>` so no changes needed there — depends on T021, T024

---

## Phase 4: US1 + US2 + US3 — Frontend Auth Feature (Emanuel)

**Goal**: Visible login form in the browser; successful login saves the session and navigates to the role-based home; errors from FA-01/FA-02/FA-03 display the backend's Spanish message.

**Independent test**: Open `http://localhost:5173/login`, log in with valid credentials, confirm navigation and session. Try wrong credentials and confirm the Spanish error message.

- [ ] T026 [P] [US1] Create `frontend/src/features/auth/types/auth.types.ts` with `export interface LoginRequest { email: string; password: string; }`, `export interface LoginResponse { token: string; }`, `export type UserRole = 'CLIENT' | 'SERVICE_PROVIDER' | 'ADMIN'`, and `export interface SessionUser { id: string; email: string; role: UserRole; token: string; }`
- [ ] T027 [P] [US1] Create `frontend/src/features/auth/api/auth.service.ts`: `export const iniciarSesion = (request: LoginRequest): Promise<LoginResponse> => doPost<LoginResponse>('/api/public/auth/login', request)` — import `LoginRequest`, `LoginResponse` from `auth.types.ts` and `doPost` from `@/services/http.service`
- [ ] T028 [P] [US1] Create `frontend/src/features/auth/components/LoginForm/LoginForm.tsx`: purely presentational; `LoginFormProps` interface with `onSubmit(email: string, password: string): void`, `isLoading: boolean`, `errorMessage: string | null`; renders email `<input>`, password `<input>`, and a submit `<button>` disabled when `isLoading`; shows `errorMessage` in a `<p role="alert">` when not null; no backend calls; use CSS Modules from `LoginForm.module.css`
- [ ] T029 [P] [US1] Create `frontend/src/features/auth/components/LoginForm/LoginForm.module.css` with baseline styles for the form, inputs, button, and error message
- [ ] T030 [US1] Create `frontend/src/features/auth/hooks/useLogin.ts`: `useMutation` wrapping `iniciarSesion`; on success: decode JWT payload with `JSON.parse(atob(token.split('.')[1]))`, build `SessionUser { id: claims.id, email: claims.username, role: claims.roles as UserRole, token }`, call `login(user)` from `useSession()`, then `navigate` to the role-based route (`/client`, `/service-provider`, or `/admin`); on error: surface the message via `obtenerMensajeDeError` — depends on T021, T022, T026, T027
- [ ] T031 [US1] Create `frontend/src/features/auth/index.ts` exporting `LoginForm` (from `./components/LoginForm/LoginForm`) and `useLogin` (from `./hooks/useLogin`)
- [ ] T032 [US1] Create `frontend/src/pages/LoginPage/LoginPage.tsx`: container page; uses `useLogin()` for `mutate`, `isPending`, and `isError`/`error`; if already authenticated (`session != null`) renders `<Navigate to="/<role-route>" replace />`; renders `<LoginForm onSubmit={(email, password) => mutate({ email, password })} isLoading={isPending} errorMessage={isError ? obtenerMensajeDeError(error) : null} />` — depends on T030, T031

---

## Phase 5: US4 — Service Provider navigation (Emanuel)

**Goal**: After successful login as `SERVICE_PROVIDER`, the user lands on `/service-provider/` and sees the correct screen (profile status, no available requests). The profile status display belongs to CU-10; this phase only verifies correct routing.

**Independent test**: Log in with a SERVICE_PROVIDER account and confirm the browser URL is `/service-provider/` and the page title does not say "Client" or "Admin".

- [ ] T033 [US4] In `frontend/src/routes/AppRoutes.tsx`: confirm `/service-provider/*` route exists and is wrapped by `<RequireSession>`; create `frontend/src/pages/ServiceProviderHomePage/ServiceProviderHomePage.tsx` as a stub (`<main><h1>Prestador de Servicio</h1><p>Estado del perfil — CU-10</p></main>`) and wire it to the `/service-provider` route so the routing already works for manual testing — depends on T024

---

## Phase 6: Verification

**Purpose**: End-to-end confirmation that everything passes before the PR is opened.

- [ ] T034 [Joel] Update `specs/019-login/quickstart.md`: replace the placeholder hash in the "Demo credentials" table and Scenario 7 with the real hash generated in T001; also update `plan.md` and `research.md` if they still reference the placeholder (depends on T001)
- [ ] T035 [Joel] Run `./gradlew build` from `backend/`: must pass Checkstyle, ArchUnit structural rules, and all 7 `LoginHandlerTests` methods; fix any failure before continuing
- [ ] T036 [P] [Emanuel] Run `npm run build` and `npm run lint` from `frontend/`: must finish with no errors and no warnings; fix any TypeScript or lint failure before continuing
- [ ] T037 With docker-compose up, `./gradlew bootRun`, and `npm run dev` running: execute quickstart.md Scenarios 1–7 (curl commands) and confirm expected HTTP status and response body for each scenario
- [ ] T038 Execute quickstart.md security checks: no-token request to `/api/private/client/solicitudes` → 401; CLIENT token to `/api/private/admin/categorias` → 403

---

## Dependencies & Execution Order

### Phase dependencies

```
Phase 1 (Setup)
  └─ Phase 2: Backend Foundation [Joel] ──────┐
       ├─ Phase 3 Backend [Joel]               │  all parallel
       └─ Phase 3 Frontend [Emanuel] ──────────┘  after Phase 1
            └─ Phase 4: Frontend Auth [Emanuel]
                 └─ Phase 5: US4 Routing [Emanuel]
                      └─ Phase 6: Verification [Joel + Emanuel]
```

### Within phases

- **Phase 1**: T001 → T002 (hash must exist before .env.example); T003/T004/T006 are parallel; T005 depends on T004
- **Phase 2**: T007/T008/T010/T011 are parallel; T009 depends on T007/T008; T012 depends on T010/T011
- **Phase 3 Backend**: T013/T014/T015 parallel; T016 after T013; T017 depends on T012/T013/T016; T018 depends on T013–T017; T019 depends on T016/T017
- **Phase 3 Frontend**: T020/T021/T022/T023 parallel; T024 depends on T021/T023; T025 depends on T021/T024
- **Phase 4**: T026/T027/T028/T029 parallel; T030 depends on T021/T022/T026/T027; T031 after T028/T030; T032 depends on T030/T031
- **Phase 5**: T033 depends on T024
- **Phase 6**: T034 depends on T001; T035 depends on all backend tasks; T036 depends on all frontend tasks; T037/T038 depend on T035/T036

---

## Parallel Execution Examples

### Joel (backend) and Emanuel (frontend) after Phase 1

```
Joel                              Emanuel
─────────────────────────────     ─────────────────────────────
T007 migration 004                T020 http.service additions
T008 migration 005                T021 SessionProvider
T009 changelog-master             T022 useSession
T010 UserRole enum                T023 RequireSession
T011 UserAccountEntity            T024 AppRoutes
T012 UserAccountRepository        T025 App.tsx update
T013 ErrorCode                    (then Phase 4 independently)
T014 LoginRequest
T015 LoginResponse
T016 LoginHandler interface
T017 LoginHandlerImpl
T018 LoginController
T019 LoginHandlerTests
```

### Within Phase 3 Backend (single developer)

```
Parallel batch 1: T013 + T014 + T015  (independent files)
Sequential:       T016
Sequential:       T017  (needs T012 + T013 + T016)
Sequential:       T018  (needs T013–T017)
Sequential:       T019  (needs T016 + T017)
```

---

## Implementation Strategy

### MVP (US1 — successful login, end-to-end)

1. Phase 1 (T001–T006)
2. Phase 2 Backend Foundation (T007–T012)
3. Phase 3 Backend (T013–T019) in parallel with Phase 3 Frontend (T020–T025)
4. Phase 4 (T026–T032)
5. **Stop and validate**: `curl POST /api/public/auth/login` returns a JWT; login page in browser works
6. Phase 6 build checks (T035–T036)

US2 (invalid credentials) and US3 (account locking) are delivered by the same `LoginHandlerImpl` — they come for free with the MVP.

### Full delivery

1. MVP (above)
2. Phase 5: US4 routing stub (T033) — allows manual FA-04 browser test
3. Phase 6: Full verification (T034–T038)

---

## Notes

- `[P]` = different files, no pending dependency — safe to run simultaneously
- `[US1]`/`[US2]`/`[US3]`/`[US4]` = traceability to spec user story
- Backend handler tests (T019) follow the same Given/When/Then pattern as `ConsultarSaludQueryTests.java`
- **Never commit** `.env` files; only `.env.example` with the demo hash is tracked
- US2 and US3 are implemented inside `LoginHandlerImpl` (T017) alongside US1; they do not require separate handler files
- FA-04 profile status display belongs to CU-10; T033 only verifies the routing is in place
