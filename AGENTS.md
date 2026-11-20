# AGENTS.md

Instructions for coding agents in this repository. The rules are in `.specify/memory/constitution.md` and, with their rationale, in `docs/05-diseno/`.

## Project

| Part | Stack | Folder |
| --- | --- | --- |
| Backend | Java 26, Spring Boot 4.1, Gradle wrapper, JPA, Liquibase | `backend/` |
| Frontend | React 19, TypeScript strict, Vite, Axios, TanStack React Query | `frontend/` |
| Database | PostgreSQL 16 in Docker | `docker-compose.yml` |

## Before writing code

1. Read the spec of the task in `specs/<issue>-<name>/`. If there is no spec, or it does not answer a question, ask instead of assuming.
2. Read the use case, requirement and `.feature` the spec cites. Alternative flows are `Result` variants.
3. Read the guidelines of the layer you touch: `docs/05-diseno/lineamientos-backend.md`, `lineamientos-frontend.md`, `lineamientos-base-de-datos.md`.
4. Use existing code as the model: `HealthController` and `GetHealthQuery` in the backend, `features/health` in the frontend.

## Verification

A task is done only when these pass:

```bash
# from backend/  (Windows PowerShell: .\gradlew.bat build)
./gradlew build
# from frontend/  (run npm install first if node_modules is missing)
npm run build
npm run lint
```

If ArchUnit or Checkstyle fail, fix the code; never change the rules.

## Limits

- Do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` or `GlobalExceptionHandler`, and do not create routes under `/api/public/`, unless the spec asks for it.
- Do not add dependencies.
- Do not read or modify `.env` files; never write credentials in code.
- Do not commit or push. The engineer reviews and integrates.
- Stay within the spec. Mention anything out of scope at the end instead of changing it.

## When finished

Report the files created and modified, the verification results, and every decision you took that was not in the spec.
