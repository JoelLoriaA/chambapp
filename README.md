# ChambApp

On-demand web marketplace (mobile-friendly) that connects people in Costa Rica with independent providers of urgent home services: septic tank cleaning, small freight (truck with cargo bed) and urgent home repairs.

Course project for **IF-6100 Systems Analysis and Design** at the Universidad de Costa Rica (Sede del Atlántico), II semester 2026. Team of three.

> **Status: course finished (checkpoint PC3, tag `pc3`).** The core of the system is built end to end: 9 of the 17 use cases, with an average progress of 93 % for the core and 49 % for the whole system. The rest of the use cases are specified but not built (see [Project status](#project-status)).

## The problem

Today these services are hired through word of mouth and WhatsApp groups. The documentation splits the problem into four parts ([details, in Spanish](docs/01-inicio/problema-y-vision.md)):

1. **Trust:** clients cannot verify who they are letting into their home.
2. **Pricing and follow-up:** no reference price, no-shows and no receipt.
3. **Intermediaries:** tenants depend on their landlord to hire anyone.
4. **Sustainability:** nobody gets paid for connecting both sides, so providers go days without work.

## Tech stack

| Layer | Technology |
|-------|------------|
| Database | PostgreSQL 16 in Docker (`docker-compose.yml`), schema migrations with Liquibase |
| Backend | Spring Boot 4.1, Java 26, Gradle; Spring Security with JWT, Spring Data JPA |
| Backend quality checks | ArchUnit (layer and naming rules), Checkstyle, JUnit tests |
| Frontend | React 19, TypeScript (strict), Vite, Axios, TanStack Query |
| Process | GitHub Projects board, protected `main` with reviewed pull requests, spec-driven development with [Spec Kit](specs/README.md) |

The backend starts from the course's base project [spring-boot-base-app](https://github.com/leocamachocr/spring-boot-base-app) and keeps its layered architecture with command/query handlers. Code, database and commits are in English; the documentation is in Spanish.

## Getting started

The full guide (in Spanish), including prerequisites, the demo accounts and troubleshooting, is in [docs/06-configuracion/ambiente-de-desarrollo.md](docs/06-configuracion/ambiente-de-desarrollo.md).

**Requirements:** Docker Desktop (or a local PostgreSQL 16), JDK 26, Node.js 22.12+ (or 20.19+).

```bash
# 1. Environment variables (never commit .env)
cp .env.example .env
#    set DB_PASSWORD and a JWT_SECRET of at least 64 bytes in Base64:
openssl rand -base64 64 | tr -d '\n'; echo

# 2. Database
docker compose up -d

# 3. Backend (http://localhost:8080)
cd backend
./gradlew bootRun

# 4. Frontend (http://localhost:5173), in another terminal
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

**Check that it works:** `GET http://localhost:8080/api/public/health` returns `"status": "OK"` with three active service categories. `./gradlew build` (backend) and `npm run build && npm run lint` (frontend) run the checks.

## Project status

The core covers the full life cycle of a service paid in cash: a client publishes a request, providers reply, the client hires one and both follow the service until it is completed. It also includes sign-up and login, provider verification and service category maintenance. The details, in Spanish, are in [estado-de-implementacion.md](docs/07-construccion/estado-de-implementacion.md).

| Use case | Status |
|----------|--------|
| CU-01 Publish service request | Implemented |
| CU-02 Register provider profile | Partial (85 %) |
| CU-03 Reply to an available request | Partial (85 %) |
| CU-04 Hire a provider | Implemented |
| CU-05 Track service status | Implemented |
| CU-08 Register client account | Implemented |
| CU-09 Log in | Implemented |
| CU-10 Verify provider | Partial (85 %) |
| CU-11 Maintain service categories | Partial (85 %) |
| CU-06, CU-07, CU-12 to CU-17 | Not built (card payment, payouts, ratings, history, receipts, availability, cancellation) |

Other deliverables:

- Requirements and design: problem and vision, BPMN models, 17 functional requirements, 17 use cases with Gherkin scenarios and UI prototypes, context diagram, layered architecture, ER model and design guidelines.
- Construction: requirement gaps found while building and how each was handled, design decisions, and the record of how every PC2 review comment was addressed ([cambios-pc2-pc3.md](docs/cambios-pc2-pc3.md)).
- Testing: results of every scenario of the built use cases, with screenshots ([resultados-pruebas.md](docs/08-resultados-de-pruebas/resultados-pruebas.md)).
- AI usage report ([uso-de-ia.md](docs/09-uso-de-ia/uso-de-ia.md)). The team used AI coding agents with Spec Kit; each use case has its spec, plan and tasks in [`specs/`](specs/README.md), and every change went through a reviewed pull request.

Issue and pull request numbers in the documentation and commit messages (for example `#11`) refer to the team's original course repository, which is private.

## Repository structure

```text
docs/
  01-inicio/                problem, vision, BPMN models, context diagram
  02-requerimientos/        functional and supplementary requirements, traceability
  03-casos-de-uso/          actors, use case diagram, 17 use cases, prototypes
  04-pruebas/               Gherkin scenarios, one file per use case
  05-diseno/                architecture, ER model and design guidelines
  06-configuracion/         development environment guide
  07-construccion/          implementation status, requirement gaps, design decisions
  08-resultados-de-pruebas/ test results and evidence
  09-uso-de-ia/             AI usage report
specs/                      Spec Kit spec, plan and tasks for each built use case
backend/                    Spring Boot project
frontend/                   React + TypeScript + Vite project
docker-compose.yml          local PostgreSQL
```

## Team

| Member | Main contributions |
|--------|--------------------|
| Joel Loría Arcia | Team lead (see below) |
| Jorge Paolo Arellano Maroto | Use cases CU-08 to CU-12, CU-16 and CU-17; context diagram; ER model and database guidelines; client sign-up (CU-08) and provider verification backend (CU-10) |
| Emanuel Bolívar Araya Sanabria | Use cases CU-01 to CU-07 and actors; frontend skeleton and guidelines; login and session screens (CU-09), provider profile registration and matching rule (CU-02), replying to requests (CU-03) and the request map |

### My role (Joel Loría Arcia)

- **Team lead:** created and assigned the use case issues and reviewed teammates' pull requests on the protected `main` branch.
- **Requirements and design:** the 3 BPMN models, the functional and supplementary requirements, use cases CU-13 to CU-15, the use case diagram, the architecture and the backend guidelines; applied the PC2 review corrections.
- **Construction:** set up Spec Kit and the pull request and task templates; built publish, list and cancel service requests (CU-01), hiring a provider (CU-04) and service tracking (CU-05) in the backend and frontend, service categories (CU-11), the login endpoint with account lockout (CU-09), the provider verification screens (CU-10) and the visual theme with light and dark modes.
- **Environment:** PostgreSQL in Docker, environment variables, Liquibase migrations and the Spring Boot setup with JWT security.
- **Documentation:** PC3 closing documents (implementation status, test results, AI usage report) and the development environment guide.

## License

The code and documentation written by the team are licensed under the [PolyForm Noncommercial License 1.0.0](LICENSE): free for personal, educational and other noncommercial use; commercial use needs separate permission from the authors.

Third-party material keeps its own license: the MIT-licensed course base project and the CC BY-NC-SA 4.0 course templates by Leonardo Camacho. They are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
