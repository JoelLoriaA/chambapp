# Data Model: CU-04 — Hire provider

**Date**: 2026-11-21 | **Plan**: [plan.md](plan.md)

Names are in English and plural (constitution III). The foreign keys point to tables created elsewhere:
`user_accounts` (CU-09, changeset 4) and `service_requests` (CU-01, changeset `011-02`).

---

## Changeset 014-01: `service_request_replies`

File `014-01-create-service-request-replies-table.sql`. CU-03 reuses this table to register replies.

```sql
CREATE TABLE service_request_replies (
    id            UUID           NOT NULL DEFAULT gen_random_uuid(),
    request_id    UUID           NOT NULL,
    provider_id   UUID           NOT NULL,
    proposed_fee  NUMERIC(12, 2) NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_request_replies PRIMARY KEY (id),
    CONSTRAINT uq_service_request_replies_request_id_provider_id UNIQUE (request_id, provider_id),
    CONSTRAINT fk_service_request_replies_request_id FOREIGN KEY (request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_service_request_replies_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_service_request_replies_status CHECK (status IN ('PENDING', 'ACCEPTED', 'DISCARDED')),
    CONSTRAINT ck_service_request_replies_proposed_fee CHECK (proposed_fee > 0)
);

CREATE INDEX idx_service_request_replies_provider_id ON service_request_replies (provider_id);
```

The `UNIQUE (request_id, provider_id)` is also the index of "replies of a request". Whether the proposed fee is
inside the category range is checked by CU-03 when it writes the reply (CU-03 FA-05), not here.
That the account has the role `SERVICE_PROVIDER` cannot be a constraint; CU-03 writes only provider accounts.

## Changeset 014-02: `services`

File `014-02-create-services-table.sql`.

```sql
CREATE TABLE services (
    id           UUID           NOT NULL DEFAULT gen_random_uuid(),
    request_id   UUID           NOT NULL,
    client_id    UUID           NOT NULL,
    provider_id  UUID           NOT NULL,
    final_fee    NUMERIC(12, 2) NOT NULL,
    status       VARCHAR(20)    NOT NULL,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_services PRIMARY KEY (id),
    CONSTRAINT uq_services_request_id UNIQUE (request_id),
    CONSTRAINT fk_services_request_id FOREIGN KEY (request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_services_client_id FOREIGN KEY (client_id) REFERENCES user_accounts (id),
    CONSTRAINT fk_services_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_services_status CHECK (status IN ('CONFIRMED')),
    CONSTRAINT ck_services_final_fee CHECK (final_fee > 0)
);

CREATE INDEX idx_services_client_id ON services (client_id);
CREATE INDEX idx_services_provider_id ON services (provider_id);
```

`UNIQUE (request_id)` is the database guard of "one provider per request" (RF-05). The status history is
**not** defined here: CU-05 creates its own table and extends `ck_services_status` in its own changeset.
`client_id` repeats the request's client so each side lists its services without joining the request.

## Changeset 014-03: request status `HIRED`

File `014-03-add-hired-status-to-service-requests.sql` (the applied changeset `011-02` is not edited):

```sql
ALTER TABLE service_requests DROP CONSTRAINT ck_service_requests_status;
ALTER TABLE service_requests
    ADD CONSTRAINT ck_service_requests_status CHECK (status IN ('PENDING', 'CANCELLED', 'HIRED'));
```

## Changeset 014-04: demo provider, request and reply

File `014-04-insert-demo-provider-and-reply.sql`, with `context="demo"`. The client
`andrea.chaves@correo.cr` comes from changeset `011-04`.

```sql
INSERT INTO user_accounts (email, password_hash, role)
VALUES ('jorge.brenes@correo.cr', '$2a$10$Eq7E6BVSx4RAIW1Tz5VMvO9xtyAmrLPzSIkD2x88rR6j8S1k3FBq2', 'SERVICE_PROVIDER');

INSERT INTO service_requests (request_number, client_id, category_id, canton_id, address_detail, description,
                              payment_method, status, min_fee, max_fee, commission_percentage)
SELECT 'SOL-' || LPAD(nextval('service_request_number_seq')::text, 4, '0'),
       (SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr'),
       c.id,
       (SELECT k.id FROM cantons k JOIN provinces p ON p.id = k.province_id
         WHERE p.name = 'Cartago' AND k.name = 'Paraíso'),
       'Frente a la iglesia de Paraíso',
       'Se averió el tubo principal del baño',
       'CASH', 'PENDING', c.min_fee, c.max_fee, c.commission_percentage
FROM service_categories c
WHERE c.name = 'Reparación de urgencia';

INSERT INTO service_request_replies (request_id, provider_id, proposed_fee, status)
VALUES ((SELECT id FROM service_requests
          WHERE client_id = (SELECT id FROM user_accounts WHERE email = 'andrea.chaves@correo.cr')
            AND status = 'PENDING' ORDER BY created_at DESC LIMIT 1),
        (SELECT id FROM user_accounts WHERE email = 'jorge.brenes@correo.cr'),
        30000, 'PENDING');
```

The hash is a real BCrypt hash (`$2a$10$`, verified with `BCryptPasswordEncoder.matches` against its password) generated on
2026-11-21 outside the repository; the demo password goes only in the PR description, never in the file. The category name must match the one set by `003-rename-service-categories` ("Reparación de urgencia";
verify before writing). ₡30 000 is inside the category range (₡20 000 to ₡45 000).

---

## Enums (package `cr.ac.ucr.chambapp.persistence.model`)

```java
public enum ReplyStatus { PENDING, ACCEPTED, DISCARDED }
public enum ServiceStatus { CONFIRMED }
public enum RequestStatus { PENDING, CANCELLED, HIRED }   // HIRED is new
```

## Entities (same package; business methods, no public setters)

`ServiceRequestReplyEntity` (`service_request_replies`):

| Java field | Column | Type |
|------------|--------|------|
| `id` | `id` | `UUID` (`@GeneratedValue(strategy = UUID)`) |
| `request` | `request_id` | `@ManyToOne(fetch = LAZY) ServiceRequestEntity` |
| `providerId` | `provider_id` | `UUID` (plain column, like `clientId` in `ServiceRequestEntity`) |
| `proposedFee` | `proposed_fee` | `BigDecimal` |
| `status` | `status` | `ReplyStatus` (`@Enumerated(STRING)`) |
| `createdAt`, `updatedAt` | `created_at`, `updated_at` | `OffsetDateTime` (`@PrePersist` / `@PreUpdate`) |

Public constructor `(ServiceRequestEntity request, UUID providerId, BigDecimal proposedFee)` sets
`status = PENDING` (CU-03 uses it). Methods: `accept()` (sets `ACCEPTED`), `discard()` (sets `DISCARDED`),
`isPending()`; getters only.

`ServiceEntity` (`services`):

| Java field | Column | Type |
|------------|--------|------|
| `id` | `id` | `UUID` (`@GeneratedValue(strategy = UUID)`) |
| `request` | `request_id` | `@ManyToOne(fetch = LAZY) ServiceRequestEntity` |
| `clientId` | `client_id` | `UUID` (plain column) |
| `providerId` | `provider_id` | `UUID` (plain column) |
| `finalFee` | `final_fee` | `BigDecimal` |
| `status` | `status` | `ServiceStatus` (`@Enumerated(STRING)`) |
| `createdAt`, `updatedAt` | `created_at`, `updated_at` | `OffsetDateTime` (`@PrePersist` / `@PreUpdate`) |

Public constructor `(ServiceRequestEntity request, UUID clientId, UUID providerId, BigDecimal finalFee)` sets
`status = CONFIRMED`; getters only.

`ServiceRequestEntity` (CU-01, modified): new method `hire()` sets `HIRED`; `isPending()` stays as is.

## Repositories (package `persistence.repositories`, no `@Repository`)

```java
public interface ServiceRequestReplyRepository extends JpaRepository<ServiceRequestReplyEntity, UUID> {
    List<ServiceRequestReplyEntity> findAllByRequestIdAndStatusOrderByCreatedAtAsc(UUID requestId, ReplyStatus status);
    List<ServiceRequestReplyEntity> findAllByRequestId(UUID requestId);
    Optional<ServiceRequestReplyEntity> findByIdAndRequestId(UUID id, UUID requestId);
}
public interface ServiceRepository extends JpaRepository<ServiceEntity, UUID> {
    List<ServiceEntity> findAllByClientIdOrderByCreatedAtDesc(UUID clientId);
    List<ServiceEntity> findAllByProviderIdOrderByCreatedAtDesc(UUID providerId);
}
// ServiceRequestRepository (existing) gains:
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<ServiceRequestEntity> findWithLockByIdAndClientId(UUID id, UUID clientId);
```

`UserAccountRepository` is used as is (`findAllById`) to read the e-mail of the parties.

---

## Command: `HireProviderHandler` (`handlers.commands.services`)

```java
public interface HireProviderHandler {
    Result handle(Command command);

    record Command(UUID clientId, UUID requestId, UUID replyId) {}

    sealed interface Result {
        record Hired(UUID id, UUID requestId, String requestNumber, String categoryName, String providerEmail,
                     BigDecimal finalFee, String status, OffsetDateTime createdAt) implements Result {}
        record MissingField(String field) implements Result {}
        record RequestNotFound() implements Result {}
        record AlreadyHired() implements Result {}
        record NotHireable() implements Result {}
        record ReplyNotAvailable() implements Result {}
    }
}
```

Order (first failure wins, nothing is saved): (1) `replyId` null → `MissingField("replyId")`; (2)
`findWithLockByIdAndClientId` empty (also another client's request) → `RequestNotFound`; (3) request status
`HIRED` → `AlreadyHired` (FA-04); (4) request not `PENDING` (cancelled) → `NotHireable`; (5)
`findByIdAndRequestId` empty or reply not pending → `ReplyNotAvailable` (FA-03); (6) in one transaction:
`reply.accept()`, `discard()` on every other `PENDING` reply of the request (`findAllByRequestId`),
`request.hire()`, save the new `ServiceEntity(request, clientId, reply.providerId, reply.proposedFee)` →
`Hired`. The provider e-mail is read with `UserAccountRepository.findById`.

## Queries

- `GetServiceRequestRepliesQuery` (`handlers.queries.replies`): `Result query(UUID clientId, UUID requestId)` →
  `Found(String requestStatus, BigDecimal minFee, BigDecimal maxFee, List<ReplyItem(id, providerEmail, proposedFee, createdAt)>)`
  or `RequestNotFound` (`ServiceRequestRepository.findByIdAndClientId` empty, also for another client's request). Only `PENDING`
  replies, oldest first. No phone and no location.
- `GetClientServicesQuery` (`handlers.queries.services`): `Result query(UUID clientId)` →
  `Found(List<ClientServiceItem(id, requestNumber, categoryName, provinceName, cantonName, providerEmail, finalFee, status, createdAt)>)`, most recent first.
- `GetProviderServicesQuery` (`handlers.queries.services`): `Result query(UUID providerId)` →
  `Found(List<ProviderServiceItem(id, requestNumber, categoryName, provinceName, cantonName, addressDetail, description, clientEmail, finalFee, status, createdAt)>)`, most recent first.

## DTOs

`HireProviderRequest(UUID replyId)` — no annotations. Responses: `ServiceRequestReplyResponse(id, providerEmail,
proposedFee, createdAt)`, `ServiceRequestRepliesResponse(requestStatus, minFee, maxFee,
List<ServiceRequestReplyResponse> replies)`, `ClientServiceResponse` (same fields as `ClientServiceItem`),
`ProviderServiceResponse` (same fields as `ProviderServiceItem`). The hire answers with a
`ClientServiceResponse`-compatible body built from `Hired` (province and canton come from the request, so
`Hired` also carries `provinceName` and `cantonName`).

## HTTP mapping (controllers)

| Endpoint | `Result` | HTTP |
|----------|----------|------|
| `GET /api/private/client/service-requests/{id}/replies` | `Found` | `200` `ServiceRequestRepliesResponse` |
| | `RequestNotFound` | `400` 4005 |
| `POST /api/private/client/service-requests/{id}/hire` | `Hired` | `200` service body |
| | `MissingField` | `400` `REQUIRED_FIELDS` (1002), `params[0]` = `replyId` |
| | `RequestNotFound` | `400` 4005 |
| | `AlreadyHired` | `400` 5001 |
| | `NotHireable` | `400` 5002 |
| | `ReplyNotAvailable` | `400` 5003 |
| `GET /api/private/client/services` | `Found` | `200` `List<ClientServiceResponse>` |
| `GET /api/private/service-provider/services` | `Found` | `200` `List<ProviderServiceResponse>` |

The account id always comes from `SessionContextHolder.getSession().id()`, never from the request body.

## `ErrorCode` additions

Block `// Hiring 5000 - 5999`:

| Constant | Code | Message |
|----------|------|---------|
| `SERVICE_REQUEST_ALREADY_HIRED` | 5001 | `La solicitud ya tiene un prestador contratado` |
| `SERVICE_REQUEST_NOT_HIREABLE` | 5002 | `Solo se puede contratar en una solicitud pendiente` |
| `REPLY_NOT_AVAILABLE` | 5003 | `El prestador seleccionado ya no está disponible` |

## Frontend types (after the CU-01 list page exists)

```typescript
export type ServiceStatus = 'CONFIRMED';

export interface ServiceRequestReply { id: string; providerEmail: string; proposedFee: number; createdAt: string; }
export interface ServiceRequestReplies {
  requestStatus: string; minFee: number; maxFee: number; replies: ServiceRequestReply[];
}
export interface HireProviderRequest { replyId: string; }
export interface ClientService {
  id: string; requestNumber: string; categoryName: string; provinceName: string; cantonName: string;
  providerEmail: string; finalFee: number; status: ServiceStatus; createdAt: string;
}
export interface ProviderService {
  id: string; requestNumber: string; categoryName: string; provinceName: string; cantonName: string;
  addressDetail: string; description: string; clientEmail: string;
  finalFee: number; status: ServiceStatus; createdAt: string;
}
```

`HireProviderResponse` is `ClientService`. The selected reply is derived in the render with
`replies.find(...)` (frontend guidelines, section 3), never copied to state.
