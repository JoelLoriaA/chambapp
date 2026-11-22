# Implementation Plan: CU-04 — Hire provider

**Branch**: `feature/CU-04-hire-provider` | **Date**: 2026-11-21 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/014-hire-provider/spec.md` (issue #14)

## Summary

A Client sees the replies of the providers to a pending request, picks one and confirms. The hire creates a
`services` row in `CONFIRMED` with the proposed fee as the final fee (decision 4c), accepts the chosen reply,
discards the others and moves the request out of `PENDING`. Both parties then see each other's contact data
(RS-02) through their own list of services, which refreshes itself (decision 4e of #34). The change creates `service_request_replies` (reused by CU-03) and
`services`, plus demo data. Backend: one command (`HireProviderHandler`), three queries (replies of a request,
client services, provider services), four controllers, two tables, one constraint change and four changesets.
Frontend: feature `service-hiring` with the replies list, the hire summary and the services lists.

Sequencing facts:

1. **CU-01 (B-CU01).** `service_requests`, `ServiceRequestEntity`, `ServiceRequestRepository`, `RequestStatus`,
   `ErrorCode` 4001–4006 and the demo client come from `feature/CU-01-publish-request`; this branch already
   contains them (merge `d8f9b32`). The CU-04 frontend opens a request from the CU-01 list page
   (`MyServiceRequestsPage`), which is **not yet in the frontend**: frontend tasks wait for it.
2. **CU-09.** `user_accounts` and the login for `CLIENT` and `SERVICE_PROVIDER` tokens are in the branch.
3. **CU-03 (later).** Writes the replies; until then the demo changeset is the only source of replies.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, React 19, TanStack React Query, Axios, React Router. **No new dependencies.**

**Storage**: PostgreSQL 16; new tables `service_request_replies` and `services`; `ck_service_requests_status` replaced

**Testing**: JUnit 5 + Mockito (mock only repositories; entities are real), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: web service backend + SPA frontend

**Performance Goals**: replies list and hire complete in under 2 min of user time (SC-001); no special load target

**Constraints**: do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` (already protects `/api/private/client/**` and `/api/private/service-provider/**`) or `GlobalExceptionHandler`; no new dependencies; no routes under `/api/public/`

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ⚠ | Spec, branch and issue are consistent. CU-01 and its `.feature` do not mention the new request status `HIRED`; CU-04 does not define the provider-side list of services. Documents updated in the same PR (tasks T031 to T033) |
| II — Layers, handlers, `Result` variants, no Bean Validation | ✓ | One command and three queries as records/sealed `Result`; `*Impl` with one public method; validation as `Result` variants |
| II — Entities never leave handlers | ✓ | Handlers return their own records; controllers map to DTOs |
| III — English code, tables plural `snake_case`, UUID ids, `created_at`/`updated_at` | ✓ | `service_request_replies` and `services` carry both timestamps |
| IV — Schema only through Liquibase, one changeset per change; applied changesets never edited | ✓ | `014-01` to `014-03` schema, `014-04` demo; the status `CHECK` of `service_requests` is replaced by a new changeset, not by editing `011-02` |
| V — Consistent frontend | ✓ | `features/service-hiring/`, pages as containers, server data in React Query |
| VI — Only what the spec asks for | ✓ | No reply creation (CU-03), no status history (CU-05), no payment, no notification mechanism |
| Security — `/api/public/**` only for health, sign-up and login | ✓ | No public route |
| Security — everything else `/api/private/<role>/<resource>` | ✓ | Client routes under `/api/private/client/`, the provider list under `/api/private/service-provider/` |

## Decisions taken in this plan (not in the documents)

1. **Final fee = proposed fee** of the chosen reply (decision 4c of #34). The client sends only the reply id, never a fee.
2. **Request status `HIRED`.** After hiring, the request leaves `PENDING` so CU-03 (which lists pending requests) and CU-01 (cancel only if pending) stop treating it as open. Added to the `CHECK` by changeset `014-03`. Alternative rejected: keeping it `PENDING` and relying on the existence of a service, which every CU-03 query would have to join.
3. **Reply statuses** `PENDING`, `ACCEPTED`, `DISCARDED`; the service starts in `CONFIRMED` and its history is CU-05's.
4. **One service per request and one reply per provider and request**, protected by `UNIQUE` constraints, and the hire loads the request with a pessimistic lock so two simultaneous hires serialize.
5. **FA-02 is not an error.** The replies query returns an empty list; the screen shows the notice.
6. **Unavailable provider (FA-03, FR-019; confirmed provisional meaning).** "No longer available" means the chosen reply does not exist for that request or is not `PENDING`. A reply that belongs to another request answers the same way (nothing is leaked). The real schedule check is deferred to CU-14 and recorded as gap 5 in `docs/07-construccion/brechas-de-requerimientos.md`; the FA-03 scenario of the `.feature` is marked as provisionally covered.
7. **Contact data (FR-017, confirmed).** Without the CU-02 / CU-08 profile tables, the only identifiers are the account email of each party and, for the client, the request location (province, canton, address detail). The provider list of services shows the client's email and the exact address; the client list shows the provider's email. Name, photo, rating and phone are added when those tables exist; no placeholder fields are returned. Showing name and phone is a follow-up **outside the scope of this branch** (task T034).
8. **Notification (FR-018, decision 4e of #34).** Notices are in-app lists that refresh themselves (React Query `refetchInterval`). `GET /api/private/service-provider/services` plays that role for the provider, so the backend needs nothing else; there is no push and no e-mail. The frontend refetches the provider's services list and the client's replies list every 5 seconds (same interval as the frontend guidelines use for RF-06).
9. **Replies list shows only `PENDING` replies**, with the request's saved fee range (`min_fee`, `max_fee`) and the request status, so a discarded or unavailable provider disappears from the list (FA-03 expected result).
10. **Errors.** New block `// Hiring 5000 - 5999`: `SERVICE_REQUEST_ALREADY_HIRED` (5001), `SERVICE_REQUEST_NOT_HIREABLE` (5002), `REPLY_NOT_AVAILABLE` (5003). A missing or foreign request reuses `SERVICE_REQUEST_NOT_FOUND` (4005); a missing reply id reuses `REQUIRED_FIELDS` (1002) with `params[0] = replyId`.
11. **Demo data (confirmed).** CU-01 only inserted the demo client, so there is no demo request. Changeset `014-04` (`context="demo"`) inserts the provider `jorge.brenes@correo.cr` (`SERVICE_PROVIDER`, fixed BCrypt hash already generated; the plain-text password goes only in the PR description), a pending "Reparación de urgencia" request of `andrea.chaves@correo.cr` in Paraíso (Cartago) and one reply of Jorge for ₡30 000. With one reply, the discard of the others is covered only by unit tests.
12. **Hire endpoint** is `POST /api/private/client/service-requests/{id}/hire` with body `{ "replyId": ... }`; it returns the created service. The confirmation summary (step 5) is a screen of the frontend built from the replies list; the backend is called only on confirm.

## Project Structure

### Documentation (this feature)

```text
specs/014-hire-provider/
├── plan.md           (this file)
├── data-model.md
├── tasks.md
└── checklists/requirements.md
```

### Source Code

```text
backend/src/main/java/cr/ac/ucr/chambapp/
├── api/
│   ├── controllers/
│   │   ├── HireProviderController.java                (POST /api/private/client/service-requests/{id}/hire)
│   │   ├── ServiceRequestRepliesQueriesController.java (GET  /api/private/client/service-requests/{id}/replies)
│   │   ├── ClientServiceQueriesController.java        (GET  /api/private/client/services)
│   │   └── ProviderServiceQueriesController.java      (GET  /api/private/service-provider/services)
│   ├── request/HireProviderRequest.java
│   └── responses/{ServiceRequestRepliesResponse,ServiceRequestReplyResponse,ClientServiceResponse,ProviderServiceResponse}.java
├── handlers/
│   ├── commands/services/HireProviderHandler.java            (+ impl/)
│   └── queries/
│       ├── replies/GetServiceRequestRepliesQuery.java        (+ impl/)
│       └── services/{GetClientServicesQuery,GetProviderServicesQuery}.java (+ impl/)
├── persistence/
│   ├── model/{ServiceRequestReplyEntity,ServiceEntity,ReplyStatus,ServiceStatus}.java
│   │   + RequestStatus (MODIFIED: +HIRED), ServiceRequestEntity (MODIFIED: +hire())
│   └── repositories/{ServiceRequestReplyRepository,ServiceRepository}.java
│       + ServiceRequestRepository (MODIFIED: +findWithLockByIdAndClientId), UserAccountRepository (not modified; findAllById)
└── exception/ErrorCode.java                             (MODIFIED: +5001..5003)

backend/src/main/resources/db/changelog/
├── 014-01-create-service-request-replies-table.sql
├── 014-02-create-services-table.sql
├── 014-03-add-hired-status-to-service-requests.sql
├── 014-04-insert-demo-provider-and-reply.sql
└── db.changelog-master.xml                              (MODIFIED: +4 changesets)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/services/HireProviderHandlerTests.java
└── queries/{replies/GetServiceRequestRepliesQueryTests,services/GetClientServicesQueryTests,services/GetProviderServicesQueryTests}.java

# Frontend — after the CU-01 list page exists
frontend/src/
├── features/service-hiring/
│   ├── index.ts
│   ├── types/service-hiring.types.ts
│   ├── api/service-hiring.service.ts
│   ├── hooks/{useServiceRequestReplies,useHireProvider,useClientServices,useProviderServices}.ts
│   └── components/{ReplyList,HireSummary,ServiceList}/(.tsx + .module.css)
├── pages/{ServiceRequestRepliesPage,MyServicesPage,ProviderServicesPage}/…Page.tsx
└── routes/AppRoutes.tsx                                 (MODIFIED: +3 routes)
```

## Sequencing and dependencies

All tasks of CU-04, backend, frontend and documents, are Joel's.

| Part | Depends on | When |
|------|------------|------|
| Entities, repositories, handlers, controllers, unit tests, documents | Nothing (`service_requests` and `user_accounts` already in the branch) | Now |
| Changesets 014-01 to 014-04 written | Nothing to write; to **apply** they need `service_requests` (011-02), `user_accounts` (4) and `cantons` (011-01) in the database | Write now |
| End-to-end test | Changesets applied, including the demo context | After the backend build is green |
| Frontend | The CU-01 frontend (`MyServiceRequestsPage` and the `service-requests` feature) in `main` | After it merges; branch updated first |

Merge notes: `ErrorCode.java` and `db.changelog-master.xml` are edited by other branches too; the branch merged second resolves small textual conflicts. Changeset ids `014-xx` do not collide with existing ones.

## Complexity Tracking

| Exception | Why needed | Simpler alternative rejected because |
|-----------|-----------|--------------------------------------|
| New request status `HIRED` and a new changeset that replaces its `CHECK` | The request must stop being available and cancellable after hiring | Joining `services` in every pending-request query of CU-03 and CU-01 |
| Provider-side list of services in CU-04 | Provider must see the client's contact (postcondition, RS-02) and learn of the hire (step 10) | Leaving the provider with no way to see anything until CU-05 |
| Pessimistic lock when loading the request | FR-007: two simultaneous hires must produce one service | Relying only on the `UNIQUE (request_id)` violation, which surfaces as a generic error |

## Decisiones de implementación

Decisiones del frontend tomadas al implementar (T036–T046) que no estaban en la spec; aprobadas por el ingeniero.

1. **Categoría en el resumen:** la respuesta de `/replies` no trae `categoryName`; `ServiceRequestRepliesPage` lo toma de `useClientServiceRequests`, así `service-hiring` no importa de otra feature.
2. **Solicitud no pendiente:** si `requestStatus !== 'PENDING'`, la página muestra "Esta solicitud ya no admite contratar prestadores." y oculta la lista.
3. **Props de `ServiceList`:** unión discriminada por `perspective` (`'client'` | `'provider'`) en vez de un array de tipo mixto.
4. **Etiqueta del estado de servicio:** `SERVICE_STATUS_LABELS` (`Confirmado`) en `serviceStatusLabels.ts`, con el mismo patrón que `REQUEST_STATUS_LABELS`.
5. **Link "Ver respuestas":** va en el componente `ServiceRequestList` del CU-01 (no en la página), solo en filas pendientes.
6. **Mensaje de error:** se usa `getErrorMessage` (nombre real en `services/apiError.ts`), no `obtenerMensajeDeError`.
7. **Reintento tras error al contratar:** se limpia la selección y se hace refetch de la lista; al seleccionar otra respuesta se borra el error anterior.
8. **Navegación:** no se agregan menús; `/client/services` y `/service-provider/services` se alcanzan solo por URL (`MyServicesPage` enlaza a "Mis solicitudes").
