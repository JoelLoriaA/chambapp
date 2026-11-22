# Data Model: CU-01 — Publish service request

**Date**: 2026-11-20 | **Plan**: [plan.md](plan.md)

Names are in English and plural (constitution III). The foreign keys point to tables created elsewhere:
`user_accounts` (CU-09, changeset 4) and `service_categories` (renamed by issue #36).

---

## Changeset 011-01: `provinces` and `cantons`

File `011-01-create-locations-tables.sql`.

```sql
CREATE TABLE provinces (
    id          UUID         NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(50)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provinces PRIMARY KEY (id),
    CONSTRAINT uq_provinces_name UNIQUE (name)
);

CREATE TABLE cantons (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    province_id  UUID         NOT NULL,
    name         VARCHAR(80)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_cantons PRIMARY KEY (id),
    CONSTRAINT fk_cantons_province_id FOREIGN KEY (province_id) REFERENCES provinces (id),
    CONSTRAINT uq_cantons_province_id_name UNIQUE (province_id, name)
);

CREATE INDEX idx_cantons_province_id ON cantons (province_id);
```

## Changeset 011-02: `service_requests` and its number sequence

File `011-02-create-service-requests-table.sql`.

```sql
CREATE SEQUENCE service_request_number_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE service_requests (
    id                     UUID           NOT NULL DEFAULT gen_random_uuid(),
    request_number         VARCHAR(20)    NOT NULL,
    client_id              UUID           NOT NULL,
    category_id            UUID           NOT NULL,
    canton_id              UUID           NOT NULL,
    address_detail         VARCHAR(200)   NOT NULL,
    description            VARCHAR(500)   NOT NULL,
    payment_method         VARCHAR(20)    NOT NULL,
    status                 VARCHAR(20)    NOT NULL,
    min_fee                NUMERIC(12, 2) NOT NULL,
    max_fee                NUMERIC(12, 2) NOT NULL,
    commission_percentage  NUMERIC(5, 2)  NOT NULL,
    created_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_service_requests PRIMARY KEY (id),
    CONSTRAINT uq_service_requests_request_number UNIQUE (request_number),
    CONSTRAINT fk_service_requests_client_id FOREIGN KEY (client_id) REFERENCES user_accounts (id),
    CONSTRAINT fk_service_requests_category_id FOREIGN KEY (category_id) REFERENCES service_categories (id),
    CONSTRAINT fk_service_requests_canton_id FOREIGN KEY (canton_id) REFERENCES cantons (id),
    CONSTRAINT ck_service_requests_payment_method CHECK (payment_method IN ('CASH')),
    CONSTRAINT ck_service_requests_status CHECK (status IN ('PENDING', 'CANCELLED')),
    CONSTRAINT ck_service_requests_fee_range CHECK (max_fee >= min_fee AND min_fee > 0),
    CONSTRAINT ck_service_requests_commission CHECK (commission_percentage BETWEEN 0 AND 100)
);

CREATE INDEX idx_service_requests_client_id ON service_requests (client_id);
CREATE INDEX idx_service_requests_status ON service_requests (status);
```

`idx_service_requests_client_id` serves "my requests"; `idx_service_requests_status` serves the pending lookup
of CU-03. `address_detail` (200, required) and `description` (500, required) are the limits answered by the team.

## Changeset 011-03: catalog data

File `011-03-insert-provinces-and-cantons.sql`: the 7 provinces (San José, Alajuela, Cartago, Heredia,
Guanacaste, Puntarenas, Limón) and every official canton of each, inserted with the province looked up by
name. Reference data, not demo data.

## Changeset 011-04: demo client

File `011-04-insert-demo-client.sql`, with `context="demo"`:

```sql
INSERT INTO user_accounts (email, password_hash, role)
VALUES ('andrea.chaves@correo.cr', '<BCRYPT-HASH-OF-DEMO-PASSWORD>', 'CLIENT');
```

The hash is generated at implementation time and the demo password is documented in the PR description,
never in the changeset.

---

## Enums (package `cr.ac.ucr.chambapp.persistence.model`)

```java
public enum RequestStatus { PENDING, CANCELLED }
public enum PaymentMethod { CASH }
```

## Entities (same package; business methods, no public setters)

- `ProvinceEntity` (`provinces`): `id`, `name`; getters only.
- `CantonEntity` (`cantons`): `id`, `name`, `@ManyToOne(fetch = LAZY) province`; getters only.
- `ServiceRequestEntity` (`service_requests`):

| Java field | Column | Type |
|------------|--------|------|
| `id` | `id` | `UUID` (`@GeneratedValue(strategy = UUID)`) |
| `requestNumber` | `request_number` | `String` |
| `clientId` | `client_id` | `UUID` (plain column; no relation to `UserAccountEntity`, which lives in CU-09) |
| `category` | `category_id` | `@ManyToOne(fetch = LAZY) ServiceCategoryEntity` |
| `canton` | `canton_id` | `@ManyToOne(fetch = LAZY) CantonEntity` |
| `addressDetail` | `address_detail` | `String` |
| `description` | `description` | `String` (required) |
| `paymentMethod` | `payment_method` | `PaymentMethod` (`@Enumerated(STRING)`) |
| `status` | `status` | `RequestStatus` (`@Enumerated(STRING)`) |
| `minFee`, `maxFee` | `min_fee`, `max_fee` | `BigDecimal` |
| `commissionPercentage` | `commission_percentage` | `BigDecimal` |
| `createdAt`, `updatedAt` | `created_at`, `updated_at` | `OffsetDateTime` (`@PrePersist` / `@PreUpdate`) |

Constructor (public): `ServiceRequestEntity(String requestNumber, UUID clientId, ServiceCategoryEntity category, CantonEntity canton, String addressDetail, String description)`. It sets `paymentMethod = CASH`, `status = PENDING` and copies `minFee`, `maxFee` and `commissionPercentage` from the category. Methods: `cancel()` (sets `CANCELLED`), `isPending()`, `isOwnedBy(UUID clientId)`.

## Repositories (package `persistence.repositories`, no `@Repository`)

```java
public interface ProvinceRepository extends JpaRepository<ProvinceEntity, UUID> {
    List<ProvinceEntity> findAllByOrderByNameAsc();
}
public interface CantonRepository extends JpaRepository<CantonEntity, UUID> {
    List<CantonEntity> findAllByProvinceIdOrderByNameAsc(UUID provinceId);   // used to build the provinces query
}
public interface ServiceRequestRepository extends JpaRepository<ServiceRequestEntity, UUID> {
    List<ServiceRequestEntity> findAllByClientIdOrderByCreatedAtDesc(UUID clientId);
    Optional<ServiceRequestEntity> findByIdAndClientId(UUID id, UUID clientId);
    @Query(value = "SELECT nextval('service_request_number_seq')", nativeQuery = true)
    long nextRequestNumber();
}
// ServiceCategoryRepository (existing) gains:
List<ServiceCategoryEntity> findAllByActiveTrueOrderByNameAsc();
```

---

## Command: `CreateServiceRequestHandler` (`handlers.commands.requests`)

```java
public interface CreateServiceRequestHandler {
    Result handle(Command command);

    record Command(UUID clientId, UUID categoryId, UUID cantonId, String addressDetail, String description) {}

    sealed interface Result {
        record Created(UUID id, String requestNumber, String categoryName, String provinceName,
                       String cantonName, String addressDetail, String description, String status,
                       BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt) implements Result {}
        record MissingField(String field) implements Result {}
        record AddressTooLong() implements Result {}
        record DescriptionTooLong() implements Result {}
        record CategoryUnavailable() implements Result {}
        record InvalidLocation() implements Result {}
    }
}
```

Order (first failure wins, nothing is saved): (1) `categoryId` null → `MissingField("categoryId")`;
(2) `cantonId` null → `MissingField("cantonId")`; (3) `addressDetail` null/blank after `strip()` →
`MissingField("addressDetail")`; (4) `description` null/blank after `strip()` →
`MissingField("description")`; (5) detail over 200 chars → `AddressTooLong`; (6) description over 500 →
`DescriptionTooLong`; (7) category missing or not active → `CategoryUnavailable`; (8) canton missing →
`InvalidLocation`; (9) save with
`requestNumber = "SOL-" + String.format("%04d", nextRequestNumber())` → `Created`. Constants
`MAX_ADDRESS_LENGTH = 200`, `MAX_DESCRIPTION_LENGTH = 500`, `REQUEST_NUMBER_PREFIX = "SOL-"`.

## Command: `CancelServiceRequestHandler`

```java
public interface CancelServiceRequestHandler {
    Result handle(Command command);
    record Command(UUID clientId, UUID requestId) {}
    sealed interface Result {
        record Cancelled(UUID id, String requestNumber, String categoryName, String provinceName,
                         String cantonName, String addressDetail, String description, String status,
                         BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt) implements Result {}
        record NotFound() implements Result {}
        record NotCancellable() implements Result {}
    }
}
```

`findByIdAndClientId` empty → `NotFound` (also for another client's request); not pending → `NotCancellable`;
otherwise `cancel()`, save, `Cancelled`.

## Queries

- `GetActiveServiceCategoriesQuery` (`handlers.queries.categories`): `Result query()` → `Found(List<ActiveCategory(id, name, minFee, maxFee)>)`, from `findAllByActiveTrueOrderByNameAsc()`.
- `GetProvincesQuery` (`handlers.queries.locations`): `Result query()` → `Found(List<Province(id, name, List<Canton(id, name)>)>)`, provinces and cantons ordered by name. Served on the public route `GET /api/public/provinces` so CU-02 can reuse it in the provider sign-up (constitution exception, see plan Complexity Tracking).
- `GetClientServiceRequestsQuery` (`handlers.queries.requests`): `Result query(UUID clientId)` → `Found(List<ServiceRequestItem(id, requestNumber, categoryName, provinceName, cantonName, addressDetail, description, status, minFee, maxFee, createdAt)>)`, most recent first.

## DTOs

`CreateServiceRequestRequest(UUID categoryId, UUID cantonId, String addressDetail, String description)` — no annotations. Responses: `ServiceRequestResponse` (same fields as `ServiceRequestItem`, used by create, cancel and list), `ClientServiceCategoryResponse(id, name, minFee, maxFee)`, `ProvinceResponse(id, name, List<CantonResponse>)`, `CantonResponse(id, name)`.

## HTTP mapping (controllers)

| Endpoint | `Result` | HTTP |
|----------|----------|------|
| `POST /api/private/client/service-requests` | `Created` | `200` `ServiceRequestResponse` |
| | `MissingField` | `400` `REQUIRED_FIELDS` (1002), `params[0]` = field |
| | `AddressTooLong` / `DescriptionTooLong` | `400` 4003 / 4004 |
| | `CategoryUnavailable` / `InvalidLocation` | `400` 4001 / 4002 |
| `POST /api/private/client/service-requests/{id}/cancel` | `Cancelled` | `200` `ServiceRequestResponse` |
| | `NotFound` / `NotCancellable` | `400` 4005 / 4006 |
| `GET /api/private/client/service-requests` | `Found` | `200` list |
| `GET /api/private/client/service-categories` | `Found` | `200` list |
| `GET /api/public/provinces` (**public**, no session) | `Found` | `200` list |

The `clientId` always comes from `SessionContextHolder.getSession().id()`, never from the request body.

## `ErrorCode` additions

Block `// Service requests 4000 - 4999`:

| Constant | Code | Message |
|----------|------|---------|
| `SERVICE_CATEGORY_UNAVAILABLE` | 4001 | `La categoría elegida no está disponible` |
| `INVALID_LOCATION` | 4002 | `La ubicación elegida no es válida` |
| `ADDRESS_TOO_LONG` | 4003 | `El detalle de la dirección no puede tener más de 200 caracteres` |
| `DESCRIPTION_TOO_LONG` | 4004 | `La descripción no puede tener más de 500 caracteres` |
| `SERVICE_REQUEST_NOT_FOUND` | 4005 | `La solicitud no existe` |
| `SERVICE_REQUEST_NOT_CANCELLABLE` | 4006 | `Solo se puede cancelar una solicitud pendiente` |

Missing data reuses `REQUIRED_FIELDS` (1002) with `params[0]` = `categoryId`, `cantonId`, `addressDetail` or `description`.

## Frontend types (after CU-09 is in `main`)

```typescript
export type RequestStatus = 'PENDING' | 'CANCELLED';

export interface ActiveServiceCategory { id: string; name: string; minFee: number; maxFee: number; }
export interface Canton { id: string; name: string; }
export interface Province { id: string; name: string; cantons: Canton[]; }
export interface CreateServiceRequestRequest {
  categoryId: string | null; cantonId: string | null; addressDetail: string; description: string;
}
export interface ServiceRequestResponse {
  id: string; requestNumber: string; categoryName: string; provinceName: string; cantonName: string;
  addressDetail: string; description: string; status: RequestStatus;
  minFee: number; maxFee: number; createdAt: string;
}
```

`CreateServiceRequestResponse` is `ServiceRequestResponse`. The fee range of the chosen category is derived
in the render with `categories.find(...)` (frontend guidelines, section 3), never copied to state.
