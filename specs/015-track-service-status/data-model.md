# Data Model: CU-05 — Track service status

**Date**: 2026-11-21 | **Plan**: [plan.md](plan.md)

Names are in English and plural (constitution III). Foreign keys point to `service_requests` (CU-01) and `user_accounts` (CU-09).
Per team decisions, NO tables are created in this CU for notifications, commissions or receipts.

---

## Changeset 015-01: `services` table

File `015-01-create-services-table.sql`.

```sql
CREATE TABLE services (
    id                  UUID           NOT NULL DEFAULT gen_random_uuid(),
    service_request_id  UUID           NOT NULL,
    provider_id         UUID           NOT NULL,
    final_fee           NUMERIC(12, 2) NOT NULL,
    status              VARCHAR(30)    NOT NULL,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_services PRIMARY KEY (id),
    CONSTRAINT uq_services_service_request_id UNIQUE (service_request_id),
    CONSTRAINT fk_services_service_request_id FOREIGN KEY (service_request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_services_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_services_final_fee CHECK (final_fee > 0),
    CONSTRAINT ck_services_status CHECK (status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_services_provider_id ON services (provider_id);
CREATE INDEX idx_services_status ON services (status);
```

`uq_services_service_request_id` enforces that a request is contracted exactly once (CU-04 / RF-05).
`ck_services_status` restricts the lifecycle states per RF-06 and `lineamientos-base-de-datos.md`.

---

## Changeset 015-02: Demo service for SOL-0217

File `015-02-insert-demo-services.sql`, with `context="demo"`.

Inserts the confirmed service for testing the scenarios in `CU-05-seguir-estado-del-servicio.feature`:
- Request: SOL-0217 (published by client Andrea Chaves Rojas, category "Reparación de urgencia", commission 15%).
- Provider: Jorge Brenes Campos.
- Final fee: ₡30 000.00.
- Status: `CONFIRMED`.

```sql
-- Seed demo service SOL-0217 in CONFIRMED state between Andrea and Jorge
INSERT INTO services (id, service_request_id, provider_id, final_fee, status)
SELECT 
    'f47ac10b-58cc-4372-a567-0e02b2c3d479'::uuid,
    sr.id,
    ua.id,
    30000.00,
    'CONFIRMED'
FROM service_requests sr
JOIN user_accounts ua ON ua.email = 'jorge.brenes@correo.cr'
WHERE sr.request_number = 'SOL-0217'
ON CONFLICT (service_request_id) DO NOTHING;
```

---

## Enums (package `cr.ac.ucr.chambapp.persistence.model`)

```java
package cr.ac.ucr.chambapp.persistence.model;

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

    public boolean canTransitionTo(ServiceStatus target) {
        if (target == null) {
            return false;
        }
        return target == nextAllowedStatus();
    }
}
```

---

## Entity: `ServiceEntity` (package `cr.ac.ucr.chambapp.persistence.model`)

```java
package cr.ac.ucr.chambapp.persistence.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "services")
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_request_id", nullable = false)
    private ServiceRequestEntity serviceRequest;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "final_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal finalFee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ServiceStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected ServiceEntity() {
    }

    public ServiceEntity(ServiceRequestEntity serviceRequest, UUID providerId, BigDecimal finalFee) {
        this.serviceRequest = serviceRequest;
        this.providerId = providerId;
        this.finalFee = finalFee;
        this.status = ServiceStatus.CONFIRMED;
    }

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    // Business methods
    public boolean canAdvanceTo(ServiceStatus next) {
        return this.status.canTransitionTo(next);
    }

    public void advanceStatus(ServiceStatus target) {
        if (!canAdvanceTo(target)) {
            throw new IllegalStateException("Transición de estado no permitida");
        }
        this.status = target;
    }

    public ServiceStatus getAllowedNextStatus() {
        return this.status.nextAllowedStatus();
    }

    public boolean isAssignedTo(UUID providerId) {
        return this.providerId != null && this.providerId.equals(providerId);
    }

    // Getters
    public UUID getId() { return id; }
    public ServiceRequestEntity getServiceRequest() { return serviceRequest; }
    public UUID getProviderId() { return providerId; }
    public BigDecimal getFinalFee() { return finalFee; }
    public ServiceStatus getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
```

---

## Repository: `ServiceRepository` (package `cr.ac.ucr.chambapp.persistence.repositories`)

```java
package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRepository extends JpaRepository<ServiceEntity, UUID> {

    Optional<ServiceEntity> findByIdAndProviderId(UUID id, UUID providerId);

    Optional<ServiceEntity> findByServiceRequestId(UUID serviceRequestId);
}
```

---

## Command Contract: `UpdateServiceStatusHandler`

Package: `cr.ac.ucr.chambapp.handlers.commands.tracking`

```java
public interface UpdateServiceStatusHandler {

    Result handle(Command command);

    record Command(UUID providerId, UUID serviceId, ServiceStatus targetStatus) {}

    sealed interface Result {
        record Updated(UUID id, String requestNumber, ServiceStatus previousStatus,
                       ServiceStatus currentStatus, OffsetDateTime updatedAt) implements Result {}
        record ServiceNotFound() implements Result {}
        record InvalidStatusTransition(ServiceStatus currentStatus, ServiceStatus allowedNextStatus) implements Result {}
        record ServiceAlreadyCompleted() implements Result {}
        record ServiceCancelled() implements Result {}
    }
}
```

**Handler Business Logic**:
1. Check `findById(command.serviceId())`. If absent or `!service.isAssignedTo(command.providerId())`, return `ServiceNotFound`.
2. If `service.getStatus() == COMPLETED`, return `ServiceAlreadyCompleted`.
3. If `service.getStatus() == CANCELLED`, return `ServiceCancelled`.
4. If `!service.canAdvanceTo(command.targetStatus())`, return `InvalidStatusTransition(service.getStatus(), service.getAllowedNextStatus())`.
5. Capture `previousStatus = service.getStatus()`.
6. Advance status: `service.advanceStatus(command.targetStatus())`.
7. If target status is `COMPLETED`, publish `ServiceCompletedEvent` to coordinate payment, commission and receipt listeners (listeners act as stubs logging the event if related use cases are not yet present).
8. Save and return `Updated`.

---

## Query Contract: `GetServiceTrackingQuery`

Package: `cr.ac.ucr.chambapp.handlers.queries.tracking`

```java
public interface GetServiceTrackingQuery {

    Result query(Query query);

    record Query(UUID userId, UUID serviceId) {}

    sealed interface Result {
        record Found(ServiceTrackingDetails details) implements Result {}
        record ServiceNotFound() implements Result {}
    }

    record ServiceTrackingDetails(
            UUID serviceId,
            UUID serviceRequestId,
            String requestNumber,
            String categoryName,
            String addressDetail,
            String cantonName,
            String provinceName,
            BigDecimal finalFee,
            String paymentMethod,
            ServiceStatus status,
            ServiceStatus allowedNextStatus,
            String clientName,
            String clientPhone,
            String providerName,
            String providerPhone,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {}
}
```

**Query Business Logic**:
1. Find service by `serviceId`. If not found, return `ServiceNotFound`.
2. Check authorization: `userId` must match `service.getProviderId()` OR `service.getServiceRequest().getClientId()`. If not, return `ServiceNotFound` (RS-03).
3. Retrieve mutual contact data unmasked in CU-04 (client phone/location and provider phone/name).
4. Map to `ServiceTrackingDetails` and return `Found`.

---

## Domain Event Contract

Package: `cr.ac.ucr.chambapp.handlers.commands.tracking.events`

```java
public record ServiceCompletedEvent(
        UUID serviceId,
        UUID providerId,
        UUID clientId,
        BigDecimal finalFee,
        String paymentMethod,
        UUID reservationId
) {}
```

---

## Error Codes (`ErrorCode.java`)

Block `// Service tracking & status 4010 - 4019`:

| Constant | Code | Message |
|----------|------|---------|
| `INVALID_SERVICE_STATUS_TRANSITION` | 4010 | `El estado no corresponde a la secuencia permitida` |
| `SERVICE_NOT_FOUND` | 4011 | `El servicio no existe o no tiene acceso a él` |
| `SERVICE_ALREADY_COMPLETED` | 4012 | `El servicio ya ha sido completado` |
| `SERVICE_ALREADY_CANCELLED` | 4013 | `El servicio ya ha sido cancelado` |
| `PAYMENT_CHARGE_FAILED` | 5002 | `El cobro del servicio ha fallado` |

---

## HTTP Endpoints & Mapping

| Endpoint | Method | Role | Result | HTTP Response |
|----------|--------|------|--------|---------------|
| `/api/private/service-provider/services/{id}/status` | PATCH | `SERVICE_PROVIDER` | `Updated` | `200 OK` `UpdateServiceStatusResponse` |
| | | | `InvalidStatusTransition` | `400 Bad Request` (4010, params: `allowedNextStatus`) |
| | | | `ServiceNotFound` | `400 Bad Request` (4011) |
| | | | `ServiceAlreadyCompleted` | `400 Bad Request` (4012) |
| | | | `ServiceCancelled` | `400 Bad Request` (4013) |
| `/api/private/service-provider/services/{id}/tracking` | GET | `SERVICE_PROVIDER` | `Found` | `200 OK` `ServiceTrackingResponse` |
| | | | `ServiceNotFound` | `400 Bad Request` (4011) |
| `/api/private/client/services/{id}/tracking` | GET | `CLIENT` | `Found` | `200 OK` `ServiceTrackingResponse` |
| | | | `ServiceNotFound` | `400 Bad Request` (4011) |

---

## Frontend Types (`frontend/src/features/services/types/services.types.ts`)

```typescript
export type ServiceStatus = 'CONFIRMED' | 'ON_THE_WAY' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface ServiceTrackingResponse {
  serviceId: string;
  serviceRequestId: string;
  requestNumber: string;
  categoryName: string;
  addressDetail: string;
  cantonName: string;
  provinceName: string;
  finalFee: number;
  paymentMethod: string;
  status: ServiceStatus;
  allowedNextStatus: ServiceStatus | null;
  clientName: string;
  clientPhone: string;
  providerName: string;
  providerPhone: string;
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
