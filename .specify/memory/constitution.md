# ChambApp Constitution

ChambApp is a platform that connects clients with informal service providers in Costa Rica. It is a layered monolith: Spring Boot backend, React frontend and PostgreSQL. Detailed rules live in `docs/05-diseno/`; this constitution lists the non-negotiable ones.

## Core Principles

### I. One use case, one unit of work
Every feature traces to a use case (`docs/03-casos-de-uso/CU-XX-*.md`), its requirement (`docs/02-requerimientos/`) and its scenarios (`docs/04-pruebas/CU-XX-*.feature`). One use case is one issue, one spec in `specs/<issue>-<name>/`, one branch `feature/CU-XX-<name>` and one pull request. If the spec needs something those documents do not say, it is recorded as a gap (`brecha`) before implementing it.

### II. Layered backend with handlers (NON-NEGOTIABLE)
- Packages: `api` → `handlers` → `persistence`, plus `exception`, `security`, `session` and `providers`. No layer skips another; ArchUnit enforces it.
- Each use case is a command (`handlers.commands.<VerbSubject>Handler`, `Result handle(Command)`) or a query (`handlers.queries.<VerbSubject>Query`, `Result query(...)`), never both. The `Command`/`Query` is a `record` and the `Result` a `sealed interface`, nested in the same interface. The `*Impl` is a `@Component` with exactly one public method and `@Transactional` (`readOnly = true` for queries).
- Expected outcomes, including invalid input, are `Result` variants returned by the handler. Validation lives in the handler, never in Bean Validation. `BusinessException` is only for rolling back an operation already in progress.
- Controllers only build the `Command`/`Query`, call the handler through its interface and map the `Result` to HTTP with an exhaustive `switch` without `default`. Expected outcomes answer `200` or `400` with `ErrorResponse` and an `ErrorCode`.
- Entities never leave `handlers`; DTOs never reach `handlers`. Mapping is explicit.
- External systems (the simulated payment processor) sit behind an interface in `providers`.

### III. English code, Spanish product
Classes, packages, tables, columns, endpoints, branches and commit messages are in English. Text shown to users and the documentation in `docs/` are in Spanish. Tables are plural `snake_case` with `UUID` ids, `created_at` and `updated_at`.

### IV. Schema only through migrations
The schema is created only by Liquibase (`ddl-auto: validate`). An applied changeset is never edited; every change is a new changeset registered in `db.changelog-master.xml`. Demo data lives in a separate changeset. Rules the database can protect are constraints (`NOT NULL`, `UNIQUE`, `CHECK`, `FOREIGN KEY`).

### V. Consistent frontend
Every screen follows `docs/05-diseno/lineamientos-frontend.md`: code by feature in `frontend/src/features/<feature>/`, pages as containers, presentational components receiving props, server data in React Query, and all HTTP calls through `services/http.service.ts`. TypeScript `strict`, no `any`, no `@ts-ignore`, named exports.

### VI. Simple first
Only what the spec asks for. No new dependencies, layers or patterns without a named problem; any exception is recorded in `docs/07-construccion/decisiones-de-diseno.md`.

## Security and Configuration
- Routes: `/api/public/**` only for health, sign-up and login. Everything else is `/api/private/<role>/<resource>` with roles `client`, `service-provider` and `admin`, enforced in `WebSecurityConfig`.
- The current user comes from `SessionContextHolder.getSession()`.
- Secrets and credentials come from environment variables; nothing real is committed. Business parameters live in `application.yml` with environment overrides.

## Development Workflow and Quality Gates
- No direct pushes to `main`. Every pull request cites its issue (`Closes #N`), lists the documents it updated and is approved by another team member.
- Commits follow Conventional Commits in English.
- Before a pull request: `./gradlew build` in `backend/` (Checkstyle, ArchUnit and unit tests) and `npm run build` and `npm run lint` in `frontend/` pass. Rules are fixed in the code, never disabled.
- Each endpoint is checked against the scenarios of its `.feature`; results, including failures, go to `docs/08-resultados-de-pruebas/resultados-pruebas.md`.
- If the code changes the design, the document changes in the same pull request.

## Governance
This constitution and the guidelines in `docs/05-diseno/` take precedence over any agent output. Amendments are made by pull request approved by the team and recorded in `docs/07-construccion/decisiones-de-diseno.md`.

**Version**: 1.0.0 | **Ratified**: 2026-11-20 | **Last Amended**: 2026-11-20
