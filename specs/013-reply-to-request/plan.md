# Implementation Plan: CU-03 — Reply to request

**Branch**: `feature/CU-03-reply-to-request` | **Date**: 2026-11-21 | **Spec**: [spec.md](spec.md) | **Owner**: Emanuel

**Input**: Feature specification from `specs/013-reply-to-request/spec.md` (issue #13)

## Summary

A provider sees the pending requests it has neither answered nor dismissed, opens one and either replies with a
proposed fee inside the range saved with the request, or dismisses it. The reply is a `service_request_replies`
row in `PENDING` (table of CU-04), which the client already sees in CU-04's list. The dismissal is a row of the new
`service_request_dismissals`. Both commands lock the request row (`findWithLockById`) and re-check that it is still
`PENDING`, so they serialize with CU-04's hire. Backend: two commands (`ReplyToRequestHandler`,
`DismissRequestHandler`), two queries (available list, available detail), one controller per handler, one new table,
two changesets (one demo). Frontend: feature `service-replies` with the list, the detail with the fee form and the
dismiss button.

Sequencing facts:

1. **CU-09.** `user_accounts` and the login for `SERVICE_PROVIDER` are in the branch.
2. **CU-01.** `service_requests`, the catalog (`provinces`, `cantons`), `ServiceRequestEntity` and `ServiceRequestRepository` are in the branch.
3. **CU-04.** `service_request_replies`, `ServiceRequestReplyEntity`, `ServiceRequestReplyRepository`, `HireProviderHandler` (which locks the request with `findWithLockByIdAndClientId`) and the demo provider `jorge.brenes@correo.cr` are in the branch, as is the frontend `service-hiring` that shows the replies.
4. **CU-02 (later).** The provider profile (category, zone, `Active` status) is not built; until then the available rule is temporary (decision 2 below) and gap tied to #45.
5. **CU-17 (outside the core).** The pending-balance scenario is deferred.

## Technical Context

**Language/Version**: Java 26 (backend), TypeScript strict (frontend)

**Primary Dependencies**: Spring Boot 4.1, Spring Data JPA, Liquibase, React 19, TanStack React Query, Axios, React Router. **No new dependencies.**

**Storage**: PostgreSQL 16; one new table `service_request_dismissals`; `service_request_replies` and `service_requests` reused unchanged

**Testing**: JUnit 5 + Mockito (mock only repositories; entities are real), `./gradlew build`; `npm run build` and `npm run lint`

**Target Platform**: Linux server / Docker, browser SPA

**Project Type**: web service backend + SPA frontend

**Performance Goals**: a new request appears in an open provider list in under 30 seconds (refetch every 5 seconds, RF-03 time limit); reply in under 2 min of user time (SC-001)

**Constraints**: do not modify `StructureValidationTests`, `ArchUnitFacadeConstrains`, `backend/config/`, `build.gradle.kts`, `package.json`, `WebSecurityConfig` (already protects `/api/private/service-provider/**`) or `GlobalExceptionHandler`; no new dependencies; no routes under `/api/public/`; no existing changeset is modified; do not read or edit `.env` files

## Constitution Check

| Principle | Status | Note |
|-----------|--------|------|
| I — One use case, one spec/branch/PR | ⚠ | Spec, branch and issue are consistent. The CU-03 text and its `.feature` do not record the temporary availability rule, the dismissal table, the range saved in the request or the deferred balance scenario; they are updated in the same PR (task T029) |
| II — Layers, handlers, `Result` variants, no Bean Validation | ✓ | Two commands and two queries as records/sealed `Result`; `*Impl` with one public method; alternative flows are `Result` variants; no annotations in the DTOs |
| II — Entities never leave handlers | ✓ | Handlers return their own records; controllers map to DTOs |
| III — English code, tables plural `snake_case`, UUID ids, `created_at`/`updated_at` | ✓ | `service_request_dismissals` carries both timestamps, like `service_request_replies` |
| IV — Schema only through Liquibase, one changeset per change; applied changesets never edited | ✓ | `013-01` schema, `013-02` demo; no existing changeset edited |
| V — Consistent frontend | ✓ | `features/service-replies/`, pages as containers, server data in React Query |
| VI — Only what the spec asks for | ✓ | No profile filter (CU-02), no balance (CU-17), no hire (CU-04), no push or e-mail, no list of "my replies" |
| Security — `/api/public/**` only for health, sign-up and login | ✓ | No public route |
| Security — everything else `/api/private/<role>/<resource>` | ✓ | All under `/api/private/service-provider/service-requests` |

## Decisions already taken by the team (not re-opened here)

1. **Dismissal (FA-01):** new table `service_request_dismissals (id, request_id, provider_id, created_at, UNIQUE(request_id, provider_id))`. A request the provider already answered cannot be dismissed. The `DISCARDED` reply status is not used (in CU-04 it means "not chosen").
2. **Temporary availability rule:** the provider sees `PENDING` requests it has neither answered nor dismissed, of any category and zone, because the profile (category, zone, `Active`) arrives with CU-02. Recorded as a gap tied to #45 in `docs/07-construccion/brechas-de-requerimientos.md` and as provisional coverage in the `.feature`, in the style of CU-04's FA-03 comment.
3. **Pending balance over ₡30 000:** deferred (depends on CU-17, outside the core). Marked in the `.feature` and in the gap register.
4. **FA-05:** the fee is validated against the `min_fee` and `max_fee` saved in the request, not against the current category.
5. **FA-02 / concurrency:** `findWithLockById` in `ServiceRequestRepository`; after the lock the `PENDING` status is checked again before saving the reply or the dismissal.
6. **Identification:** provider and client by e-mail (like `providerEmail` in CU-04) until the profile exists.
7. **Errors:** new codes in the 6000 range of `ErrorCode`.
8. **Changesets:** named `013-01-…`, `013-02-…`; their includes go at the end of `db.changelog-master.xml`, after `014-04`.
9. **Notice to the provider:** same as CU-04 (decision 4e of #34): an in-app list that refreshes itself every 5 seconds; no push, no e-mail. It applies here, and Joel asked to record it as a gap in `docs/07-construccion/brechas-de-requerimientos.md` (RF-03 asks for a notification in under 30 seconds; the list replaces it), included in task T029.
10. **Fee in whole colones (Joel):** the proposed fee accepts only whole colones, checked in the handler; `proposed_fee NUMERIC(12, 2)` of 014-01 is not changed. The frontend field accepts only integers. A fee with decimals is rejected with a new code (decision 5 below, 6005).
11. **Definitive dismissal (Joel):** if the provider dismissed the request and then tries to reply, the answer is 6001 `La solicitud ya no está disponible`.
12. **FA-04 without a "my replies" list (Joel, confirmed):** the detail by id shows the existing reply.
13. **Demo data (Joel):** `013-02` finds `andrea.chaves@correo.cr` by e-mail with a subquery, never by a fixed id, because the id changes when the database is reset.

## Decisions taken in this plan (not in the documents or in the decisions above)

1. **Routes** under `/api/private/service-provider/service-requests`: `GET` (list), `GET /{id}` (detail), `POST /{id}/replies`, `POST /{id}/dismissals`. The reply answers `201` with the created reply; the dismissal answers `204`.
2. **Order of checks when opening or replying:** "already replied" is checked **before** "not pending", so a provider that answered a request that was later hired still sees its reply (FA-04 over FA-02). A request that is not pending and was never answered gives `REQUEST_NOT_AVAILABLE`.
3. **`service_request_dismissals` carries `created_at` and `updated_at`** (constitution III), on top of the decided columns. The `UNIQUE` constraint doubles as the index on `request_id`; an extra index covers `provider_id`.
4. **Idempotent dismissal:** dismissing twice is not an error; `existsByRequestIdAndProviderId` avoids a second row and the response is `204` again.
5. **Error mapping.** `6001 REQUEST_NOT_AVAILABLE` (FA-02), `6002 REPLY_ALREADY_SENT` (second reply), `6003 FEE_OUT_OF_RANGE` with the range as parameters (FA-05), `6004 REQUEST_ALREADY_REPLIED` (dismissing an answered request), `6005 FEE_NOT_WHOLE_AMOUNT` (fee with decimals; proposed here because no existing code fits). A missing fee reuses `REQUIRED_FIELDS` (1002) with `params[0] = proposedFee`; a missing request reuses `SERVICE_REQUEST_NOT_FOUND` (4005). The 400 convention is CU-04's.
6. **Two repository methods added to existing files:** `ServiceRequestRepository.findAvailableForProvider(providerId)` (the temporary rule in one query, so CU-02 changes only that query) and `ServiceRequestReplyRepository.findByRequestIdAndProviderId(...)`. Both the reply handler and the detail query also read `ServiceRequestDismissalRepository.existsByRequestIdAndProviderId`. `ServiceRequestEntity` and `ServiceRequestReplyEntity` are not modified.
7. **What the provider sees (RS-02):** number, category, province and canton, description, saved fee range and date. Never `address_detail`, client e-mail or phone. The reply response shows only the provider's own reply.
8. **Refresh.** The list refetches every 5 seconds (same interval as CU-04). The detail does not refetch on a timer.
9. **Demo data.** `013-02` (context `demo`) inserts a pending "Reparación de urgencia" request of `andrea.chaves@correo.cr` in Turrialba without replies. It reuses the demo provider of CU-04, so no new account and no new password.
10. **Changeset author** `earaya` (the CU-04 ones use `jloria`).
11. **Entry point for the provider:** a link to the available requests in `ServiceProviderHomePage` (the page has only a placeholder). No other menu.
12. **Amount format on screen:** `₡` with a space as thousands separator, from the plain numbers the API returns (the message of 6003 carries the numbers as parameters).

## Open questions

None. The three questions of the first version were answered by Joel and are decisions 10, 11 and 12 above.

## Project Structure

### Documentation (this feature)

```text
specs/013-reply-to-request/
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
│   │   ├── AvailableServiceRequestQueriesController.java  (GET  /api/private/service-provider/service-requests[/{id}])
│   │   ├── ReplyToRequestController.java                  (POST /api/private/service-provider/service-requests/{id}/replies)
│   │   └── DismissRequestController.java                  (POST /api/private/service-provider/service-requests/{id}/dismissals)
│   ├── request/ReplyToRequestRequest.java
│   └── responses/{AvailableServiceRequestResponse,AvailableServiceRequestDetailResponse,ProviderReplyResponse}.java
├── handlers/
│   ├── commands/
│   │   ├── replies/ReplyToRequestHandler.java        (+ impl/)
│   │   └── dismissals/DismissRequestHandler.java     (+ impl/)
│   └── queries/availablerequests/{GetAvailableServiceRequestsQuery,GetAvailableServiceRequestQuery}.java (+ impl/)
├── persistence/
│   ├── model/ServiceRequestDismissalEntity.java
│   └── repositories/ServiceRequestDismissalRepository.java
│       + ServiceRequestRepository (MODIFIED: +findWithLockById, +findAvailableForProvider)
│       + ServiceRequestReplyRepository (MODIFIED: +findByRequestIdAndProviderId)
└── exception/ErrorCode.java                          (MODIFIED: +6001..6004)

backend/src/main/resources/db/changelog/
├── 013-01-create-service-request-dismissals-table.sql
├── 013-02-insert-demo-available-request.sql
└── db.changelog-master.xml                           (MODIFIED: +2 changesets at the end, after 014-04)

backend/src/test/java/cr/ac/ucr/chambapp/tests/handlers/
├── commands/replies/ReplyToRequestHandlerTests.java
├── commands/dismissals/DismissRequestHandlerTests.java
└── queries/availablerequests/{GetAvailableServiceRequestsQueryTests,GetAvailableServiceRequestQueryTests}.java

frontend/src/
├── features/service-replies/
│   ├── index.ts
│   ├── types/service-replies.types.ts
│   ├── api/service-replies.service.ts
│   ├── hooks/{useAvailableServiceRequests,useAvailableServiceRequest,useReplyToRequest,useDismissRequest}.ts
│   └── components/{AvailableRequestList,ReplyForm}/(.tsx + .module.css)
├── pages/{AvailableServiceRequestsPage,AvailableServiceRequestPage}/…Page.tsx
├── pages/ServiceProviderHomePage/ServiceProviderHomePage.tsx  (MODIFIED: link)
└── routes/AppRoutes.tsx                              (MODIFIED: +2 routes)

docs/                                                 (MODIFIED by task T029: CU-03, .feature, gap register)
```

## Sequencing and dependencies

All tasks of CU-03, backend, frontend and documents, are Emanuel's.

| Part | Depends on | When |
|------|------------|------|
| Entity, repositories, handlers, controllers, unit tests, documents | Nothing (everything it reuses is already in the branch) | Now |
| Changesets 013-01 and 013-02 written | Nothing to write; to **apply** they need `service_requests` (011-02), cantons (011-01, 011-03), the demo client (011-04) and the replies table (014-01) | Write now |
| End-to-end test | Changesets applied, including the demo context, and CU-04's `014-04` | After the backend build is green |
| Frontend | `service-requests` and `service-hiring` features (already in the branch), the login | After the backend contract is fixed |

Merge notes: `ErrorCode.java` and `db.changelog-master.xml` are edited by other branches too; the branch merged second resolves small textual conflicts. `013-xx` ids do not collide with existing ones.

## Complexity Tracking

| Exception | Why needed | Simpler alternative rejected because |
|-----------|-----------|--------------------------------------|
| Table `service_request_dismissals` | The provider's dismissal is not a reply and must not use `DISCARDED` (CU-04 meaning "not chosen") | Reusing `service_request_replies.status`, which would mix two meanings and break CU-04's list |
| Pessimistic lock on the request in both commands | FR-008: a reply or dismissal must not land on a request being hired | Relying on a check without lock, which a simultaneous hire could invalidate |
| Query `findAvailableForProvider` with `NOT EXISTS` | The temporary rule in one place that CU-02 will extend | Filtering in the handler, which loads every pending request |
