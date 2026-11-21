# Research: CU-09 — Login

**Date**: 2026-11-20 | **Plan**: [plan.md](plan.md)

No `NEEDS CLARIFICATION` markers remained in the spec. This file documents design decisions that arise from crossing the spec with the existing codebase.

---

## D-01: No role mapping needed — JWT carries role values directly

**Decision**: The JWT `roles` claim carries the enum value directly (`CLIENT`, `SERVICE_PROVIDER`, or `ADMIN`). No translation step in the handler.

**Rationale**: `WebSecurityConfig` already defines `ROLE_CLIENT = "CLIENT"`, `ROLE_SERVICE_PROVIDER = "SERVICE_PROVIDER"`, and `ROLE_ADMIN = "ADMIN"`, and enforces them with `hasAuthority(...)`. The DB `CHECK` constraint uses the same strings. `UserRole.name()` returns the string directly — no additional mapping method needed on the enum.

**Where this matters**: `LoginHandlerImpl` builds the `AuthenticatedUser` with `new SimpleGrantedAuthority(entity.getRole().name())`. The JWT `roles` claim then matches what `WebSecurityConfig` checks on private routes.

---

## D-02: JWT duration — `jwt.expiration` in `application.yml`

**Decision**: Add `jwt.expiration: 18000000` (5 hours in ms, equal to the current hardcoded value) as the default in `application.yml`. The `JwtProvider` constructor accepts a second parameter `long expiration`. `WebSecurityConfig.jwtProvider()` injects it with `@Value("${jwt.expiration}")`.

**Rationale**: FR-013 of the spec requires the duration to be configurable without code changes. The current value (5 h) becomes the `application.yml` default; environments that need a different value override it with an env var.

**Alternatives considered**:
- Making `JwtProvider` a `@Component` with `@Value` itself: would conflict with the existing `@Bean` in `WebSecurityConfig`.
- Leaving the value hardcoded: violates FR-013.

---

## D-03: Admin password via Liquibase parameter substitution

**Decision**: Changeset `005-insert-admin-account.sql` uses `${admin_password_hash}` Liquibase substitution syntax. Spring Boot exposes the value via `spring.liquibase.parameters.admin_password_hash: ${ADMIN_PASSWORD_HASH}` in `application.yml`. A demo BCrypt hash of `Admin2026!` is committed to `.env.example` for local development.

**Rationale**: The env var value must be a pre-generated BCrypt hash — never a plain-text password. Liquibase 4.x substitutes `${parameter}` tokens in SQL files referenced by `sqlFile`. Demo value in `.env.example` lets the team start the app immediately without generating a hash.

**Alternatives considered**:
- Hashing in Java at startup if the table is empty: mixes migration logic with application startup, violating single-responsibility.
- XML changeset with `<property>`: more verbose and inconsistent with the project's `.sql` changeset style.

**Setup required by deployer (non-demo environments)**:
1. Generate a BCrypt hash of the chosen password: `htpasswd -bnBC 12 "" <password> | tr -d ':\n' | sed 's/^$//'`
2. Export: `ADMIN_PASSWORD_HASH=<bcrypt-hash>`

---

## D-04: Counter reset on lock expiry (spec decision A)

**Decision**: In `LoginHandlerImpl`, before verifying the password, if `lockedUntil != null && lockedUntil <= now()`, call `entity.resetCounter()` and save. Then continue with credential verification. A subsequent failed attempt counts as the first of a new sequence.

**Rationale**: Decision A agreed by the team (see `spec.md` and `docs/03-casos-de-uso/CU-09-iniciar-sesion.md` FA-03 note). The reset happens on time expiry, independent of whether the next attempt succeeds.

---

## D-05: `correlationId` on the public login endpoint

**Decision**: `JwtRequestFilter` is a `@Component` extending `OncePerRequestFilter`, so Spring Boot registers it as a servlet filter for **all** requests including `/api/public/**`. For requests with no valid token it always creates an anonymous session with `UUID.randomUUID()` as `correlationId`. The `LoginController` can use `SessionContextHolder.getSession().correlationId()` for `ErrorResponse` even though the user is not yet authenticated.

**Rationale**: The filter always runs first. Anonymous sessions always carry a fresh `correlationId`. No need to generate a UUID manually in the controller.

---

## D-06: JWT storage on the frontend — `localStorage`

**Decision**: The JWT is stored in `localStorage` under the key `chambapp_session`. `SessionProvider` initialises the context from `localStorage` on mount and clears it on logout or 401.

**Rationale**: Without `localStorage` persistence, the session is lost on page reload even when the JWT is still valid. `sessionStorage` loses the session when the tab is closed, which is too restrictive.

**Alternatives considered**:
- Context only (no `localStorage`): session lost on every reload.
- `HttpOnly` cookies: more secure against XSS but require backend coordination (out of scope for CU-09).

**Security note**: Token in `localStorage` is accessible to same-origin JS. Acceptable for this scope; can be migrated to cookies in a future iteration.

---

## D-07: 401 interceptor in Axios

**Decision**: `http.service.ts` adds a response interceptor that, on a `401`, clears `localStorage`, calls a `logout` callback provided by `SessionProvider`, and redirects to `/login` via `window.location.href` (not `useNavigate`, since the interceptor lives outside the React tree).

**Rationale**: Frontend guidelines section 5 state that a response interceptor handles 401 and closes the session. `window.location.href` is the correct mechanism from outside a React component.

---

## D-08: `updated_at` — managed by JPA, not a DB trigger

**Decision**: `UserAccountEntity` uses `@PrePersist` and `@PreUpdate` lifecycle callbacks to manage `createdAt` and `updatedAt`. No PostgreSQL trigger is created.

**Rationale**: No existing table in the project uses triggers. JPA lifecycle callbacks are consistent with the project's simple-first approach.

---

## D-09: React Router — approved new dependency

**Decision**: React Router 6 is added to the frontend.

**Rationale**: Approved in issue #34, decision 5. Required for declarative route guards (`RequireSession`, `RequireRole`), role-based navigation after login, and correct browser back-button behavior. Using `window.location.href` throughout would create unmanageable coupling. Documented in `plan.md` Complexity Tracking.
