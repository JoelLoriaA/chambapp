# Data Model: CU-03 — Reply to request

**Date**: 2026-11-21 | **Plan**: [plan.md](plan.md) | **Owner**: Emanuel

Names are in English and plural (constitution III). This feature creates **one table** (`service_request_dismissals`) and **reuses** `user_accounts` (CU-09), `service_requests`, `cantons`, `provinces`, `service_categories` (CU-01) and `service_request_replies` (CU-04, changeset 014-01) without changing them. No existing changeset is edited.

---

## Changeset 013-01: `service_request_dismissals`

File `013-01-create-service-request-dismissals-table.sql`.

```sql
CREATE TABLE service_request_dismissals (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    request_id   UUID         NOT NULL,
    provider_id  UUID         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_request_dismissals PRIMARY KEY (id),
    CONSTRAINT uq_service_request_dismissals_request_id_provider_id UNIQUE (request_id, provider_id),
    CONSTRAINT fk_service_request_dismissals_request_id FOREIGN KEY (request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_service_request_dismissals_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id)
);

CREATE INDEX idx_service_request_dismissals_provider_id ON service_request_dismissals (provider_id);
```

Columns are the decided ones (`id`, `request_id`, `provider_id`, `created_at`, `UNIQUE(request_id, provider_id)`) plus `updated_at`, which every table carries (constitution III, as `service_request_replies` in 014-01). The `UNIQUE` already creates the index on `request_id`, so only `provider_id` needs its own index.

## Changeset 013-02: demo request (context `demo`)

File `013-02-insert-demo-available-request.sql`. CU-04's demo request already has Jorge's reply, so it is not available to him. This adds a second pending request of the demo client, **without replies**, to try CU-03 end to end.

```sql
INSERT INTO service_requests (request_number, client_id, category_id, canton_id, address_detail, description,
                              payment_method, status, min_fee, max_fee, commission_percentage)
SELECT 'SOL-' || LPAD(nextval('service_request_number_seq')::text, 4, '0'),
       (SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr'),
       c.id,
       (SELECT k.id FROM cantons k JOIN provinces p ON p.id = k.province_id
         WHERE p.name = 'Cartago' AND k.name = 'Turrialba'),
       'Barrio San Cayetano, Turrialba',
       'Fuga de agua en la tubería del baño',
       'CASH', 'PENDING', c.min_fee, c.max_fee, c.commission_percentage
FROM service_categories c
WHERE c.name = 'Reparación de urgencia';
```

The client is looked up **by e-mail with a subquery** (`SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr'`), never by a fixed id, because ids change when the database is reset. It needs `user_accounts` with the demo client (011-04), `cantons` (011-03) and the sequence (011-02). It does not insert a provider: it reuses `jorge.brenes@correo.cr` from 014-04, so 013-02 depends on the `demo` context being applied with 011-04 and 014-04 (the master file lists it after 014-04).

## `db.changelog-master.xml`

Add at the **end**, after `014-04` and before `</databaseChangeLog>`:

```xml
<changeSet id="013-01" author="earaya">
    <sqlFile path="db/changelog/013-01-create-service-request-dismissals-table.sql"/>
</changeSet>

<changeSet id="013-02" author="earaya" context="demo">
    <sqlFile path="db/changelog/013-02-insert-demo-available-request.sql"/>
</changeSet>
```

The ids `013-xx` are after `014-xx` in the file by decision; Liquibase runs by file order, not by id.

---

## Enums (package `persistence.model`)

No new enum. `ReplyStatus` and `RequestStatus` exist (CU-04). The reply created here is `PENDING`.

## Entity (package `persistence.model`)

`ServiceRequestDismissalEntity` (`service_request_dismissals`):

| Java field | Column | Type |
|------------|--------|------|
| `id` | `id` | `UUID` (`@GeneratedValue(strategy = UUID)`) |
| `request` | `request_id` | `@ManyToOne(fetch = LAZY) ServiceRequestEntity` (`updatable = false`) |
| `providerId` | `provider_id` | `UUID` (plain column, `updatable = false`) |
| `createdAt`, `updatedAt` | `created_at`, `updated_at` | `OffsetDateTime` (`@PrePersist` / `@PreUpdate`) |

Public constructor `(ServiceRequestEntity request, UUID providerId)`; protected no-arg constructor; getters only.

`ServiceRequestReplyEntity` (CU-04) is used as is: its public constructor `(request, providerId, proposedFee)` already sets `PENDING`. `ServiceRequestEntity` is not modified.

## Repositories (package `persistence.repositories`, no `@Repository`)

```java
// ServiceRequestRepository (existing) gains:
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<ServiceRequestEntity> findWithLockById(UUID id);

@Query("""
       SELECT r FROM ServiceRequestEntity r
       WHERE r.status = cr.ac.ucr.chambapp.persistence.model.RequestStatus.PENDING
         AND NOT EXISTS (SELECT 1 FROM ServiceRequestReplyEntity p
                          WHERE p.request = r AND p.providerId = :providerId)
         AND NOT EXISTS (SELECT 1 FROM ServiceRequestDismissalEntity d
                          WHERE d.request = r AND d.providerId = :providerId)
       ORDER BY r.createdAt DESC
       """)
List<ServiceRequestEntity> findAvailableForProvider(@Param("providerId") UUID providerId);

// ServiceRequestReplyRepository (existing, CU-04) gains:
Optional<ServiceRequestReplyEntity> findByRequestIdAndProviderId(UUID requestId, UUID providerId);

// new:
public interface ServiceRequestDismissalRepository extends JpaRepository<ServiceRequestDismissalEntity, UUID> {
    boolean existsByRequestIdAndProviderId(UUID requestId, UUID providerId);
}
```

`findAvailableForProvider` is the **temporary availability rule** (decision 2): no category, zone or provider-status filter. When CU-02 arrives, the filter is added in this one query. `UserAccountRepository` is not needed (the provider only sees the request data, never the client's e-mail).

---

## Command: `ReplyToRequestHandler` (`handlers.commands.replies`)

```java
public interface ReplyToRequestHandler {
    Result handle(Command command);

    record Command(UUID providerId, UUID requestId, BigDecimal proposedFee) {}

    sealed interface Result {
        record Replied(UUID id, UUID requestId, BigDecimal proposedFee, String status,
                       OffsetDateTime createdAt) implements Result {}
        record MissingField(String field) implements Result {}
        record RequestNotFound() implements Result {}
        record AlreadyReplied() implements Result {}
        record NotAvailable() implements Result {}
        record FeeNotWholeAmount() implements Result {}
        record FeeOutOfRange(BigDecimal minFee, BigDecimal maxFee) implements Result {}
    }
}
```

Order (first failure wins, nothing is saved):

1. `proposedFee` null → `MissingField("proposedFee")` (FA-03).
2. `proposedFee` has decimals (`proposedFee.stripTrailingZeros().scale() > 0`; `30000` and `30000.00` are whole) → `FeeNotWholeAmount` (whole colones only, decided by Joel). It is a pure check, done before any repository call. The column `proposed_fee NUMERIC(12, 2)` of 014-01 is **not** changed.
3. `findWithLockById` empty → `RequestNotFound`.
4. `ServiceRequestReplyRepository.findByRequestIdAndProviderId` present → `AlreadyReplied` (FA-04, also for a double submit).
5. Request not `PENDING` (**re-validated after the lock**, decision 5) → `NotAvailable` (FA-02).
6. `ServiceRequestDismissalRepository.existsByRequestIdAndProviderId` true → `NotAvailable` (the dismissal is definitive, decided by Joel; same code 6001).
7. `proposedFee` < `request.minFee` or > `request.maxFee` → `FeeOutOfRange(minFee, maxFee)` (FA-05; the range saved in the request, decision 4).
8. Save `new ServiceRequestReplyEntity(request, providerId, proposedFee)` → `Replied`.

The lock is taken on the request row, the same row `HireProviderHandler` locks, so a reply and a hire serialize. The handler also injects `ServiceRequestDismissalRepository`.

## Command: `DismissRequestHandler` (`handlers.commands.dismissals`)

```java
public interface DismissRequestHandler {
    Result handle(Command command);

    record Command(UUID providerId, UUID requestId) {}

    sealed interface Result {
        record Dismissed() implements Result {}
        record RequestNotFound() implements Result {}
        record AlreadyReplied() implements Result {}
        record NotAvailable() implements Result {}
    }
}
```

Order: (1) `findWithLockById` empty → `RequestNotFound`; (2) a reply of the provider exists → `AlreadyReplied`; (3) request not `PENDING` (re-validated after the lock) → `NotAvailable`; (4) `existsByRequestIdAndProviderId` true → `Dismissed` without saving (idempotent); (5) save `new ServiceRequestDismissalEntity(request, providerId)` → `Dismissed`. No reply is created.

## Queries

- `GetAvailableServiceRequestsQuery` (`handlers.queries.availablerequests`): `Result query(UUID providerId)` → `Found(List<AvailableRequestItem>)` where `AvailableRequestItem(UUID id, String requestNumber, String categoryName, String provinceName, String cantonName, String description, BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt)`. Uses `findAvailableForProvider`. **No** `addressDetail`, no e-mail, no phone (RS-02).
- `GetAvailableServiceRequestQuery` (`handlers.queries.availablerequests`): `Result query(UUID providerId, UUID requestId)` →
  - `Available(AvailableRequestItem request)` — request `PENDING` and not replied.
  - `AlreadyReplied(AvailableRequestItem request, ReplyItem reply)` with `ReplyItem(UUID id, BigDecimal proposedFee, String status, OffsetDateTime createdAt)` — evaluated **before** the status check (FA-04 wins over FA-02).
  - `NotAvailable` — request not `PENDING` and not replied (FA-02), **or** dismissed by the provider (the dismissal is definitive; the form is not offered).
  - `RequestNotFound` — `findById` empty.
  Order: not found → replied → not `PENDING` → dismissed (`ServiceRequestDismissalRepository.existsByRequestIdAndProviderId`) → `Available`. A provider that already answered the request opens it through this detail (FA-04); there is no "my replies" list (confirmed).

## DTOs

`api/request/ReplyToRequestRequest(BigDecimal proposedFee)` — no annotations (constitution II: no Bean Validation). Responses (package `api/responses`):

- `AvailableServiceRequestResponse(id, requestNumber, categoryName, provinceName, cantonName, description, minFee, maxFee, createdAt)` (same fields as `AvailableRequestItem`).
- `AvailableServiceRequestDetailResponse(AvailableServiceRequestResponse request, ProviderReplyResponse reply)`; `reply` is `null` when the provider has not replied.
- `ProviderReplyResponse(UUID id, UUID requestId, BigDecimal proposedFee, String status, OffsetDateTime createdAt)`; also the body of the reply `201`.

## HTTP mapping (controllers)

Base path `/api/private/service-provider/service-requests` (already protected by `WebSecurityConfig` for `SERVICE_PROVIDER`).

| Endpoint | `Result` | HTTP |
|----------|----------|------|
| `GET ` | `Found` | `200` `List<AvailableServiceRequestResponse>` |
| `GET /{id}` | `Available` | `200` `AvailableServiceRequestDetailResponse` with `reply = null` |
| | `AlreadyReplied` | `200` same body with `reply` filled |
| | `NotAvailable` | `400` 6001 |
| | `RequestNotFound` | `400` 4005 |
| `POST /{id}/replies` | `Replied` | `201` `ProviderReplyResponse` |
| | `MissingField` | `400` `REQUIRED_FIELDS` (1002), `params[0]` = `proposedFee` |
| | `RequestNotFound` | `400` 4005 |
| | `FeeNotWholeAmount` | `400` 6005 |
| | `AlreadyReplied` | `400` 6002 |
| | `NotAvailable` | `400` 6001 (also when the provider dismissed the request) |
| | `FeeOutOfRange` | `400` 6003, `params[0]` = `minFee`, `params[1]` = `maxFee` |
| `POST /{id}/dismissals` | `Dismissed` | `204` no body |
| | `RequestNotFound` | `400` 4005 |
| | `AlreadyReplied` | `400` 6004 |
| | `NotAvailable` | `400` 6001 |

The provider id always comes from `SessionContextHolder.getSession().id()`, never from the body or the path. The 400 convention matches CU-04 (`ErrorResponse.of(...)`); `GlobalExceptionHandler` is not changed.

## `ErrorCode` additions

Block `// Replying 6000 - 6999`, after the CU-04 block (the last constant keeps the `;`):

| Constant | Code | Message |
|----------|------|---------|
| `REQUEST_NOT_AVAILABLE` | 6001 | `La solicitud ya no está disponible` |
| `REPLY_ALREADY_SENT` | 6002 | `Ya respondió a esta solicitud` |
| `FEE_OUT_OF_RANGE` | 6003 | `La tarifa debe estar entre ₡{0} y ₡{1}` |
| `REQUEST_ALREADY_REPLIED` | 6004 | `No se puede descartar una solicitud que ya respondió` |
| `FEE_NOT_WHOLE_AMOUNT` | 6005 | `La tarifa debe ser un monto entero en colones` |

`REQUIRED_FIELDS` (1002) and `SERVICE_REQUEST_NOT_FOUND` (4005) are reused. The message of 6003 uses the `{0}`/`{1}` placeholders as `ACCOUNT_LOCKED` does; the parameters are plain numbers and the frontend formats the amounts with a thousands separator (`₡20 000`).

## Frontend types (feature `service-replies`)

```typescript
export interface AvailableServiceRequest {
  id: string; requestNumber: string; categoryName: string; provinceName: string; cantonName: string;
  description: string; minFee: number; maxFee: number; createdAt: string;
}
export interface ProviderReply { id: string; requestId: string; proposedFee: number; status: string; createdAt: string; }
export interface AvailableServiceRequestDetail { request: AvailableServiceRequest; reply: ProviderReply | null; }
export interface ReplyToRequestRequest { proposedFee: number | null; }
// The fee field accepts only whole numbers (digits, no decimal separator); the server also rejects decimals (6005).
```

Server data lives in React Query; the form value is the only local state (frontend guidelines, section 3).
