# Data Model: CU-05 — Track service status

**Date**: 2026-11-21 (revised after CU-04) | **Plan**: [plan.md](plan.md)

Names are in English and plural (constitution III). CU-05 **reuses** what CU-04 already built ([data-model of CU-04](../014-hire-provider/data-model.md), changesets `014-01` to `014-04`):

| Already exists (CU-04) | Where | CU-05 does |
|------------------------|-------|------------|
| Table `services` (`request_id`, `client_id`, `provider_id`, `final_fee`, `status`, timestamps, `uq_services_request_id`) | `014-02` | Reuses; only widens `ck_services_status` |
| `ServiceEntity`, `ServiceRepository`, enum `ServiceStatus { CONFIRMED }` | `persistence/` | Extends (new states, a transition method) |
| Request status `HIRED` | `014-03` | Nothing |
| Demo provider Jorge, demo client Andrea, a `PENDING` request and Jorge's reply | `014-04` | Nothing; the service is created by hiring Jorge through CU-04 |
| Error codes 5001–5003 (`// Hiring`) | `ErrorCode` | Does not reuse that range |

New in CU-05: one changeset that widens the status check, one table for the status history (row 19 of issue #49), the transition logic and the tracking queries.
No tables for notifications, commissions or receipts (team decisions, issue #34).

---

## Changeset 015-01: widen `ck_services_status`

File `015-01-extend-service-status-check.sql` (the applied changeset `014-02` is not edited, same rule CU-04 followed with `011-02`):

```sql
ALTER TABLE services DROP CONSTRAINT ck_services_status;
ALTER TABLE services
    ADD CONSTRAINT ck_services_status
        CHECK (status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'));
```

`status` is already `VARCHAR(20)`; the longest value (`IN_PROGRESS`, 11) fits. Existing rows (`CONFIRMED`) stay valid.
`CANCELLED` is admitted for CU-15; CU-05 never writes it.
Row 9 of #49 (`final_fee` nullable for cancelled services) changes `ck_services_final_fee` / `final_fee` and belongs to that issue, not to this changeset.

## Changeset 015-02: `service_status_history` (row 19, issue #49)

File `015-02-create-service-status-history-table.sql`. One row per status change.

```sql
CREATE TABLE service_status_history (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    service_id   UUID         NOT NULL,
    from_status  VARCHAR(20)  NOT NULL,
    to_status    VARCHAR(20)  NOT NULL,
    changed_by   UUID         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_status_history PRIMARY KEY (id),
    CONSTRAINT uq_service_status_history_service_id_to_status UNIQUE (service_id, to_status),
    CONSTRAINT fk_service_status_history_service_id FOREIGN KEY (service_id) REFERENCES services (id),
    CONSTRAINT fk_service_status_history_changed_by FOREIGN KEY (changed_by) REFERENCES user_accounts (id),
    CONSTRAINT ck_service_status_history_from_status
        CHECK (from_status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_service_status_history_to_status
        CHECK (to_status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_service_status_history_transition CHECK (from_status <> to_status)
);

CREATE INDEX idx_service_status_history_changed_by ON service_status_history (changed_by);
```

- `created_at` **is** the time of the change (the row is written in the same transaction as the status update); `changed_by` is the author's account (`SessionContextHolder.getSession().id()`). `updated_at` is there only because the constitution asks every table for both columns; rows are never updated.
- `UNIQUE (service_id, to_status)` is also the index of "history of a service" and guards that a service enters each state once (the sequence is linear and has no way back). If CU-15 ever needs to re-enter a state this constraint is revisited there.
- The initial `CONFIRMED` status has **no history row**. It is read from `services.created_at`: CU-04 creates the service already `CONFIRMED` and that column holds the moment. History therefore starts with the first CU-05 transition (`CONFIRMED → ON_THE_WAY`), and `from_status` is `NOT NULL`. CU-04 is not modified. To show the full timeline, a screen takes "Confirmado" at `services.created_at` and appends the history rows in order.
- That the author has the role `SERVICE_PROVIDER` cannot be a constraint; the handler checks it by comparing with `services.provider_id`.
- Transition validity (`CONFIRMED → ON_THE_WAY → ...`) is a business rule and stays in the handler, not in the database (`lineamientos-base-de-datos.md`, section 5).
- No demo changeset: there is nothing to seed. The demo service is obtained by hiring Jorge through CU-04 (`014-04` data) and then advancing it.

---

## Enum (package `cr.ac.ucr.chambapp.persistence.model`) — MODIFIED

CU-04 left `public enum ServiceStatus { CONFIRMED }`. CU-05 completes it:

```java
public enum ServiceStatus {
    CONFIRMED,
    ON_THE_WAY,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public ServiceStatus nextAllowedStatus() {
        return switch (this) {
            case CONFIRMED -> ON_THE_WAY;
            case ON_THE_WAY -> IN_PROGRESS;
            case IN_PROGRESS -> COMPLETED;
            case COMPLETED, CANCELLED -> null;
        };
    }
}
```

`null` means "no next state"; the handler checks `COMPLETED` / `CANCELLED` before asking for it.

## Entity `ServiceEntity` — MODIFIED (CU-04 file)

Existing fields are kept as CU-04 wrote them: `id`, `request` (`ServiceRequestEntity`, column `request_id`), `clientId`, `providerId`, `finalFee`, `status`, `createdAt`, `updatedAt`; public constructor `(request, clientId, providerId, finalFee)` with `status = CONFIRMED`; getters. `status` is already mapped and `updatable` by default.

Add only:

```java
public void advanceTo(ServiceStatus target) { this.status = target; }   // the handler validates before calling
public OffsetDateTime getUpdatedAt() { return updatedAt; }
public boolean isProvidedBy(UUID accountId) { return providerId.equals(accountId); }
public boolean isOwnedBy(UUID accountId)    { return clientId.equals(accountId); }
```

(`@PreUpdate` already refreshes `updatedAt`.) No `canAdvanceTo` on the entity: the sequence check is `target == status.nextAllowedStatus()` in the handler, so the rule lives in one place. There are no `serviceRequest` / `getServiceRequest()` names: CU-04 called the association `request`.

## Entity `ServiceStatusHistoryEntity` (new, same package)

| Java field | Column | Type |
|------------|--------|------|
| `id` | `id` | `UUID` (`@GeneratedValue(strategy = UUID)`) |
| `service` | `service_id` | `@ManyToOne(fetch = LAZY) ServiceEntity` |
| `fromStatus` | `from_status` | `ServiceStatus` (`@Enumerated(STRING)`) |
| `toStatus` | `to_status` | `ServiceStatus` (`@Enumerated(STRING)`) |
| `changedBy` | `changed_by` | `UUID` (plain column, like `providerId`) |
| `createdAt`, `updatedAt` | `created_at`, `updated_at` | `OffsetDateTime` (`@PrePersist` / `@PreUpdate`) |

Public constructor `(ServiceEntity service, ServiceStatus fromStatus, ServiceStatus toStatus, UUID changedBy)`; protected no-arg constructor; getters only; no setters.

## Repositories (package `persistence.repositories`, no `@Repository`)

```java
// ServiceRepository (CU-04): UNCHANGED. Uses the inherited findById.
public interface ServiceStatusHistoryRepository extends JpaRepository<ServiceStatusHistoryEntity, UUID> {
    List<ServiceStatusHistoryEntity> findAllByServiceIdOrderByCreatedAtAsc(UUID serviceId);
}
```

Ownership is checked in the handler on the loaded service (`isProvidedBy`, `isOwnedBy`), so no `findByIdAndProviderId` is added. `UserAccountRepository` is used as is (`findAllById`) to read the e-mail of both parties, exactly as the CU-04 queries do.
For the handler a lock is taken to avoid two simultaneous transitions: `@Lock(PESSIMISTIC_WRITE) Optional<ServiceEntity> findWithLockById(UUID id)` is added to `ServiceRepository` (same pattern as `findWithLockByIdAndClientId` in CU-04). This is the only change to that interface.

---

## Status as `String` outside `impl` (ArchUnit)

The status travels as a `String` (the enum constant name, e.g. `"ON_THE_WAY"`) in every Command, Result, query details record and API DTO. Two ArchUnit rules force it:

- `VALIDATE_HANDLER_CONTRACTS_WITHOUT_ENTITIES`: handler contracts (everything in `handlers.commands..` / `handlers.queries..` outside `impl`) must not depend on `persistence`, where `ServiceStatus` lives.
- The layered rule: `persistence` may only be used by `handlers`, `security` and tests, so `api.request` / `api.responses` cannot use the enum either.

The enum `ServiceStatus` is used **only** in the `impl` classes (`UpdateServiceStatusHandlerImpl`, `GetServiceTrackingQueryImpl`) and in the entities. The handler converts the incoming text with `ServiceStatus.values()` and returns `status.name()`. CU-04 already did the same (`Hired.status` is a `String`).

## Command Contract: `UpdateServiceStatusHandler`

Package: `cr.ac.ucr.chambapp.handlers.commands.services` (next to `HireProviderHandler`)

```java
public interface UpdateServiceStatusHandler {

    Result handle(Command command);

    record Command(UUID providerId, UUID serviceId, String targetStatus) {}

    sealed interface Result {
        record Updated(UUID id, String requestNumber, String previousStatus,
                       String currentStatus, OffsetDateTime updatedAt) implements Result {}
        record MissingField(String field) implements Result {}
        record ServiceNotFound() implements Result {}
        record InvalidStatusTransition(String currentStatus, String allowedNextStatus) implements Result {}
        record ServiceAlreadyCompleted() implements Result {}
        record ServiceCancelled() implements Result {}
    }
}
```

**Handler business logic** (first failure wins, nothing is saved):
1. `targetStatus` null or blank → `MissingField("targetStatus")` (same style as CU-04; `REQUIRED_FIELDS` 1002).
2. `findWithLockById(serviceId)` empty, or `!service.isProvidedBy(providerId)` → `ServiceNotFound`.
3. Status `COMPLETED` → `ServiceAlreadyCompleted`; `CANCELLED` → `ServiceCancelled`.
4. `targetStatus` is not the name of `status.nextAllowedStatus()` → `InvalidStatusTransition(status.name(), status.nextAllowedStatus().name())`. A text that is not a `ServiceStatus` at all (e.g. `"FINISHED"`) falls here too.
5. In one transaction: `previous = status`; `service.advanceTo(target)`; `serviceRepository.saveAndFlush(service)` (so `@PreUpdate` sets the new `updatedAt` before it is returned); save `new ServiceStatusHistoryEntity(service, previous, target, providerId)`.
6. If `target == COMPLETED`, publish `ServiceCompletedEvent` with `ApplicationEventPublisher` (listeners run in the same transaction; a failing listener rolls everything back, FR-010).
7. Return `Updated`.

## Query Contract: `GetServiceTrackingQuery`

Package: `cr.ac.ucr.chambapp.handlers.queries.services`

```java
public interface GetServiceTrackingQuery {

    Result query(Query query);

    record Query(UUID accountId, UUID serviceId) {}

    sealed interface Result {
        record Found(ServiceTrackingDetails details) implements Result {}
        record ServiceNotFound() implements Result {}
    }

    record ServiceTrackingDetails(
            UUID id,
            String requestNumber,
            String categoryName,
            String provinceName,
            String cantonName,
            BigDecimal finalFee,
            String status,
            String allowedNextStatus,        // null when COMPLETED or CANCELLED
            String clientEmail,
            String providerEmail,
            String addressDetail,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {}
}
```

**Query logic**: find by `serviceId`; if absent or `accountId` is neither `service.getProviderId()` nor `service.getClientId()` → `ServiceNotFound` (RS-03, also for a stranger's service). The contact data is what CU-04 already exposes: `clientEmail` and `addressDetail` are filled only when `accountId` is the provider (RS-02: a client never gets the exact address of anyone else; it is their own, so it is simply not needed); `providerEmail` is always filled. Emails come from `UserAccountRepository.findAllById`; province, canton and category come from `service.getRequest()`.

`allowedNextStatus` is `status.nextAllowedStatus().name()` (null when `COMPLETED` / `CANCELLED`).

**API DTOs** (`api.request` / `api.responses`) carry the status as `String` too: `UpdateServiceStatusRequest(String targetStatus)`, `UpdateServiceStatusResponse(..., String previousStatus, String currentStatus, ...)` and `ServiceTrackingResponse(..., String status, String allowedNextStatus, ...)`. The JSON is the same as with the enum (`"ON_THE_WAY"`), so the frontend types below do not change.
The status history is stored but **not** returned by this query (no screen of CU-05 shows it; CU-12 / CU-15 will read it with `findAllByServiceIdOrderByCreatedAtAsc`).
Phone and name are not returned: they do not exist yet (CU-04 FR-017); no placeholder fields.

---

## Domain Event Contract

Package: `cr.ac.ucr.chambapp.handlers.commands.services.events`

```java
public record ServiceCompletedEvent(
        UUID serviceId,
        UUID requestId,
        UUID clientId,
        UUID providerId,
        BigDecimal finalFee
) {}
```

`paymentMethod` and `reservationId` of the first draft are dropped: the only method is `CASH` (`ck_service_requests_payment_method`) and there is no reservation table until CU-16.
Stub listeners (log only) in the same package: `RegisterCommissionCompletedServiceListener` (RF-14) and `GenerateReceiptCompletedServiceListener` (CU-13). The card-charge listener and `PaymentProcessorProvider` of the first draft are removed (CU-16).

---

## Error Codes (`ErrorCode.java`)

New block `// Service tracking 4010 - 4019` (4001–4006 are CU-01's, 5001–5003 are CU-04's; both ranges are untouched):

| Constant | Code | Message |
|----------|------|---------|
| `INVALID_SERVICE_STATUS_TRANSITION` | 4010 | `El estado no corresponde a la secuencia permitida` |
| `SERVICE_NOT_FOUND` | 4011 | `El servicio no existe o no tiene acceso a él` |
| `SERVICE_ALREADY_COMPLETED` | 4012 | `El servicio ya ha sido completado` |
| `SERVICE_ALREADY_CANCELLED` | 4013 | `El servicio ya ha sido cancelado` |

`PAYMENT_CHARGE_FAILED (5002)` of the first draft is **removed**: 5002 is already `SERVICE_REQUEST_NOT_HIREABLE` and the charge belongs to CU-16.

---

## HTTP Endpoints & Mapping

| Endpoint | Method | Role | Result | HTTP Response |
|----------|--------|------|--------|---------------|
| `/api/private/service-provider/services/{id}/status` | PATCH | `SERVICE_PROVIDER` | `Updated` | `200 OK` `UpdateServiceStatusResponse` |
| | | | `MissingField` | `400` `REQUIRED_FIELDS` (1002), `params[0]` = `targetStatus` |
| | | | `InvalidStatusTransition` | `400` 4010 (`params[0]` = `allowedNextStatus`) |
| | | | `ServiceNotFound` | `400` 4011 |
| | | | `ServiceAlreadyCompleted` | `400` 4012 |
| | | | `ServiceCancelled` | `400` 4013 |
| `/api/private/service-provider/services/{id}/tracking` | GET | `SERVICE_PROVIDER` | `Found` | `200 OK` `ServiceTrackingResponse` |
| | | | `ServiceNotFound` | `400` 4011 |
| `/api/private/client/services/{id}/tracking` | GET | `CLIENT` | `Found` | `200 OK` `ServiceTrackingResponse` |
| | | | `ServiceNotFound` | `400` 4011 |

These sit next to CU-04's `GET /api/private/client/services` and `GET /api/private/service-provider/services` (lists); the account id always comes from `SessionContextHolder.getSession().id()`.

---

## Frontend Types (`frontend/src/features/services/types/services.types.ts`)

The CU-04 frontend plan declares `ServiceStatus = 'CONFIRMED'` in its own feature (`service-hiring`). Both features must share one type; whichever lands first defines the five-value union and the other imports it.

```typescript
export type ServiceStatus = 'CONFIRMED' | 'ON_THE_WAY' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface ServiceTracking {
  id: string;
  requestNumber: string;
  categoryName: string;
  provinceName: string;
  cantonName: string;
  finalFee: number;
  status: ServiceStatus;
  allowedNextStatus: ServiceStatus | null;
  clientEmail: string | null;      // only for the provider
  providerEmail: string;
  addressDetail: string | null;    // only for the provider
  createdAt: string;
  updatedAt: string;
}

export interface UpdateServiceStatusRequest {
  targetStatus: ServiceStatus;
}

export interface UpdateServiceStatusResponse {
  id: string;
  requestNumber: string;
  previousStatus: ServiceStatus;
  currentStatus: ServiceStatus;
  updatedAt: string;
}
```
