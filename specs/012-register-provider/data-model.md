# Data Model: CU-02 — Register provider

**Date**: 2026-11-22 | **Plan**: [plan.md](plan.md) | **Owner**: Emanuel

Names are in English and plural (constitution III). This feature creates **three tables** (`provider_profiles`, `provider_categories`, `provider_coverage_cantons`) in one changeset and one demo changeset. It **reuses** `user_accounts` (CU-09, extended by CU-08 with `full_name` and `phone`), `service_categories` and `cantons` / `provinces` without changing them. No existing changeset is edited.

**Dependency not in `main`** (read with `git show origin/feature/CU-08-register-client:<path>`): changeset `018-02` (`full_name` and `phone` `NOT NULL` in `user_accounts`, `UNIQUE (phone)`), `UserAccountEntity` with `fullName` and `phone`, `UserAccountRepository.existsByEmail` / `existsByPhone`, and `ErrorCode` 1004, 1005, 1006, 2003 and 2004.

---

## Changeset 012-01: provider tables

File `012-01-create-provider-profile-tables.sql`.

```sql
CREATE TABLE provider_profiles (
    id                     UUID          NOT NULL DEFAULT gen_random_uuid(),
    account_id             UUID          NOT NULL,
    identification_number  VARCHAR(9)    NOT NULL,
    bank_account_iban      VARCHAR(22)   NOT NULL,
    status                 VARCHAR(30)   NOT NULL DEFAULT 'PENDING_VERIFICATION',
    rejection_reason       VARCHAR(500)  NULL,
    created_at             TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provider_profiles PRIMARY KEY (id),
    CONSTRAINT uq_provider_profiles_account_id UNIQUE (account_id),
    CONSTRAINT uq_provider_profiles_identification_number UNIQUE (identification_number),
    CONSTRAINT fk_provider_profiles_account_id FOREIGN KEY (account_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_provider_profiles_identification_number CHECK (identification_number ~ '^[0-9]{9}$'),
    CONSTRAINT ck_provider_profiles_bank_account_iban CHECK (bank_account_iban ~ '^CR[0-9]{20}$'),
    CONSTRAINT ck_provider_profiles_status CHECK (status IN ('PENDING_VERIFICATION', 'ACTIVE', 'REJECTED'))
);

CREATE INDEX idx_provider_profiles_status ON provider_profiles (status);

CREATE TABLE provider_categories (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    profile_id   UUID         NOT NULL,
    category_id  UUID         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provider_categories PRIMARY KEY (id),
    CONSTRAINT uq_provider_categories_profile_id_category_id UNIQUE (profile_id, category_id),
    CONSTRAINT fk_provider_categories_profile_id FOREIGN KEY (profile_id) REFERENCES provider_profiles (id),
    CONSTRAINT fk_provider_categories_category_id FOREIGN KEY (category_id) REFERENCES service_categories (id)
);

CREATE INDEX idx_provider_categories_category_id ON provider_categories (category_id);

CREATE TABLE provider_coverage_cantons (
    id          UUID         NOT NULL DEFAULT gen_random_uuid(),
    profile_id  UUID         NOT NULL,
    canton_id   UUID         NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_provider_coverage_cantons PRIMARY KEY (id),
    CONSTRAINT uq_provider_coverage_cantons_profile_id_canton_id UNIQUE (profile_id, canton_id),
    CONSTRAINT fk_provider_coverage_cantons_profile_id FOREIGN KEY (profile_id) REFERENCES provider_profiles (id),
    CONSTRAINT fk_provider_coverage_cantons_canton_id FOREIGN KEY (canton_id) REFERENCES cantons (id)
);

CREATE INDEX idx_provider_coverage_cantons_canton_id ON provider_coverage_cantons (canton_id);
```

What the database protects (constitution IV): one profile per account (`uq_..._account_id`), unique identification (FA-02), the 9-digit and IBAN formats (the IBAN has no `UNIQUE`: two providers can share an account), the three states, no duplicated category or canton per profile, and every foreign key. The `UNIQUE (profile_id, ...)` already indexes `profile_id`, so only `category_id` and `canton_id` get their own index.

What it does **not** protect (checked in the handler): that the categories are **active** (the active flag can change later), that the account has the `SERVICE_PROVIDER` role, and the password, phone and e-mail formats. A rejection reason is optional and not tied to the status by a constraint: CU-10 decides when it is filled.

The two relation tables carry `id`, `created_at` and `updated_at` (constitution III) with database defaults, so the entity maps them with `@ManyToMany` + `@JoinTable` without mapping those columns: Hibernate inserts only the two foreign keys and the defaults fill the rest. `ddl-auto: validate` does not reject extra columns.

## Changeset 012-02: demo profile (context `demo`)

File `012-02-insert-demo-provider-profile.sql`. It gives the demo provider of CU-04 an `ACTIVE` profile so that CU-03 and CU-04 demos keep working with the matching rule: category "Reparación de urgencia" and cantons Paraíso (demo 014-04), Turrialba (demo 013-02) and Oreamuno.

```sql
INSERT INTO provider_profiles (account_id, identification_number, bank_account_iban, status)
SELECT id, '100000001', 'CR01510000000012340912', 'ACTIVE'
FROM user_accounts
WHERE email = 'jorge.brenes@correo.cr';

INSERT INTO provider_categories (profile_id, category_id)
SELECT p.id, c.id
FROM provider_profiles p
JOIN user_accounts a ON a.id = p.account_id
JOIN service_categories c ON c.name = 'Reparación de urgencia'
WHERE a.email = 'jorge.brenes@correo.cr';

INSERT INTO provider_coverage_cantons (profile_id, canton_id)
SELECT p.id, k.id
FROM provider_profiles p
JOIN user_accounts a ON a.id = p.account_id
CROSS JOIN cantons k
JOIN provinces pr ON pr.id = k.province_id
WHERE a.email = 'jorge.brenes@correo.cr'
  AND pr.name = 'Cartago'
  AND k.name IN ('Paraíso', 'Oreamuno', 'Turrialba');
```

The account, the category and the cantons are found **by e-mail and by name**, never by a fixed id, because the ids change when the database is reset. The identification "1-0000-0001" is the one of the CU-02 scenarios (stored without hyphens, so the FA-02 scenario "Pablo uses Jorge's identification" works); the IBAN ends in 0912, as in the scenario. It does not create Mario Solís: the main flow is tried by registering him.

Runs after `014-04` (it needs Jorge's account) and after `012-01`. The `INSERT` of the profile inserts nothing if Jorge does not exist (the `SELECT` returns no rows), and the two next inserts then insert nothing either.

## `db.changelog-master.xml`

Two entries, ordered when the pull request is opened (the includes order is decided then; see the plan):

```xml
<changeSet id="012-01" author="earaya">
    <sqlFile path="db/changelog/012-01-create-provider-profile-tables.sql"/>
</changeSet>

<changeSet id="012-02" author="earaya" context="demo">
    <sqlFile path="db/changelog/012-02-insert-demo-provider-profile.sql"/>
</changeSet>
```

---

## Enums (package `persistence.model`)

```java
public enum ProviderProfileStatus { PENDING_VERIFICATION, ACTIVE, REJECTED }
```

Stored with `@Enumerated(EnumType.STRING)` and the same names as the `CHECK`. `UserRole.SERVICE_PROVIDER` already exists.

## Entities (package `persistence.model`)

`ProviderProfileEntity` (`provider_profiles`):

| Java field | Column | Type |
|------------|--------|------|
| `id` | `id` | `UUID` (`@GeneratedValue(strategy = UUID)`) |
| `accountId` | `account_id` | `UUID` (plain column, `updatable = false`) |
| `identificationNumber` | `identification_number` | `String` (`updatable = false`) |
| `bankAccountIban` | `bank_account_iban` | `String` |
| `status` | `status` | `ProviderProfileStatus` |
| `rejectionReason` | `rejection_reason` | `String`, nullable |
| `categories` | `provider_categories` (`profile_id`, `category_id`) | `@ManyToMany(fetch = LAZY) @JoinTable Set<ServiceCategoryEntity>` |
| `coverageCantons` | `provider_coverage_cantons` (`profile_id`, `canton_id`) | `@ManyToMany(fetch = LAZY) @JoinTable Set<CantonEntity>` |
| `createdAt`, `updatedAt` | `created_at`, `updated_at` | `OffsetDateTime` (`@PrePersist` / `@PreUpdate`) |

Public constructor `(UUID accountId, String identificationNumber, String bankAccountIban, Set<ServiceCategoryEntity> categories, Set<CantonEntity> coverageCantons)` that sets `PENDING_VERIFICATION`; protected no-arg constructor; getters only (the status and the reason change in CU-10). A method `bankAccountLast4()` returns the last 4 characters; the full IBAN has a getter used only by the handler that saves, never by a response.

`UserAccountEntity` (CU-08 version) gains a **new public constructor** `(String fullName, String phone, String email, String passwordHash, UserRole role)`; the three existing constructors are not changed.

## Repositories (package `persistence.repositories`, no `@Repository`)

```java
public interface ProviderProfileRepository extends JpaRepository<ProviderProfileEntity, UUID> {

    boolean existsByIdentificationNumber(String identificationNumber);

    Optional<ProviderProfileEntity> findByAccountId(UUID accountId);

    // The matching rule of RF-03 for ONE request, used by detail, reply and dismiss of CU-03.
    @Query("""
           SELECT COUNT(p) > 0 FROM ProviderProfileEntity p
             JOIN p.categories c
             JOIN p.coverageCantons k
           WHERE p.accountId = :providerId
             AND p.status = cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus.ACTIVE
             AND c.id = :categoryId
             AND k.id = :cantonId
           """)
    boolean providerMatchesRequest(@Param("providerId") UUID providerId,
                                   @Param("categoryId") UUID categoryId,
                                   @Param("cantonId") UUID cantonId);
}
```

`UserAccountRepository` gets (if CU-08 has not added them already) `existsByEmail` and `existsByPhone`. `ServiceCategoryRepository` and `CantonRepository` are used as they are (`findAllById` plus the `isActive()` check in the handler).

`ServiceRequestRepository.findAvailableForProvider` (CU-03) **changes**: the temporary rule becomes the real one, in the same single query.

```java
@Query("""
       SELECT r FROM ServiceRequestEntity r
       WHERE r.status = cr.ac.ucr.chambapp.persistence.model.RequestStatus.PENDING
         AND EXISTS (SELECT 1 FROM ProviderProfileEntity pp
                       JOIN pp.categories pc
                       JOIN pp.coverageCantons pk
                      WHERE pp.accountId = :providerId
                        AND pp.status = cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus.ACTIVE
                        AND pc = r.category
                        AND pk = r.canton)
         AND NOT EXISTS (SELECT 1 FROM ServiceRequestReplyEntity p
                          WHERE p.request = r AND p.providerId = :providerId)
         AND NOT EXISTS (SELECT 1 FROM ServiceRequestDismissalEntity d
                          WHERE d.request = r AND d.providerId = :providerId)
       ORDER BY r.createdAt DESC
       """)
List<ServiceRequestEntity> findAvailableForProvider(@Param("providerId") UUID providerId);
```

---

## Command: `RegisterServiceProviderHandler` (`handlers.commands.providers`)

```java
public interface RegisterServiceProviderHandler {
    Result handle(Command command);

    record Command(String fullName, String identificationNumber, String phone, String email,
                   String password, String bankAccountIban,
                   List<UUID> categoryIds, List<UUID> cantonIds) {}

    sealed interface Result {
        record Registered(UUID accountId, UUID profileId, String fullName, String phone, String email,
                          String bankAccountLast4, String status) implements Result {}
        record MissingField(String field) implements Result {}
        record InvalidPasswordFormat() implements Result {}
        record InvalidPhoneFormat() implements Result {}
        record InvalidEmailFormat() implements Result {}
        record InvalidIdentificationFormat() implements Result {}
        record InvalidIbanFormat() implements Result {}
        record CategoryNotAvailable() implements Result {}
        record InvalidLocation() implements Result {}
        record EmailAlreadyInUse() implements Result {}
        record PhoneAlreadyInUse() implements Result {}
        record IdentificationAlreadyInUse() implements Result {}
    }
}
```

Order (first failure wins, nothing is saved; `@Transactional` so the account and the profile are saved together or not at all):

1. Trim `fullName`, `identificationNumber`, `phone`, `email`, `bankAccountIban` (the password is never trimmed, as in CU-08). Empty after trimming, or empty list, is missing, checked in the order of CU-02 FA-01: `fullName`, `identificationNumber`, `phone`, `email`, `password`, `bankAccountIban`, `categoryIds`, `cantonIds` → `MissingField(field)`.
2. Password: length < 8 or no letter or no digit → `InvalidPasswordFormat` (same constants and patterns as CU-08).
3. Phone: remove hyphens, 8 digits → else `InvalidPhoneFormat`.
4. E-mail: lower-case, at most 254 characters, same regex as CU-08 → else `InvalidEmailFormat`.
5. Identification: remove hyphens, `^[0-9]{9}$` → else `InvalidIdentificationFormat`.
6. IBAN: remove spaces, upper-case, `^CR[0-9]{20}$` → else `InvalidIbanFormat`.
7. Categories: remove duplicates, `findAllById`; the number found differs from the number asked, or any is not active → `CategoryNotAvailable`.
8. Cantons: remove duplicates, `findAllById`; number found differs → `InvalidLocation`.
9. `existsByEmail` → `EmailAlreadyInUse`; `existsByPhone` → `PhoneAlreadyInUse`; `existsByIdentificationNumber` → `IdentificationAlreadyInUse`.
10. Save `new UserAccountEntity(fullName, phone, email, passwordEncoder.encode(password), UserRole.SERVICE_PROVIDER)`, then `new ProviderProfileEntity(account.getId(), identification, iban, categories, cantons)` → `Registered`.

`RegisterClientAccountHandlerImpl` is **not** modified; the validations are repeated here (technical debt that Joel records in `decisiones-de-diseno.md`).

## Query: `GetProviderProfileQuery` (`handlers.queries.providers`)

```java
public interface GetProviderProfileQuery {
    Result query(UUID providerId);

    sealed interface Result {
        record Found(String status, String rejectionReason, String bankAccountLast4) implements Result {}
        record NotFound() implements Result {}
    }
}
```

`findByAccountId` empty → `NotFound`. `@Transactional(readOnly = true)`. It never returns the full IBAN or the identification.

## Changes to the CU-03 handlers (same contract, one more rule)

| Handler | Where the rule goes | `Result` |
|---------|---------------------|----------|
| `GetAvailableServiceRequestQueryImpl` | Order: not found → replied (FA-04) → **not pending, or dismissed, or `!providerMatchesRequest(providerId, request.category.id, request.canton.id)`** → available | `NotAvailable` (no new variant) |
| `ReplyToRequestHandlerImpl` | Same step as the "not pending" check (after the lock and after "already replied") | `NotAvailable` (6001) |
| `DismissRequestHandlerImpl` | Same step as the "not pending" check | `NotAvailable` (6001) |
| `GetAvailableServiceRequestsQueryImpl` | No change: the rule is in `findAvailableForProvider` | — |

The three impls inject `ProviderProfileRepository` as one more constructor dependency; no public method changes.

## DTOs

Request (package `api/request`, no annotations):

```java
public record RegisterServiceProviderRequest(String fullName, String identificationNumber, String phone,
                                             String email, String password, String bankAccountIban,
                                             List<UUID> categoryIds, List<UUID> cantonIds) {}
```

Responses (package `api/responses`):

- `RegisterServiceProviderResponse(UUID id, String fullName, String phone, String email, String bankAccountLast4, String status)`.
- `ProviderProfileResponse(String status, String rejectionReason, String bankAccountLast4)`.
- `PublicServiceCategoryResponse(UUID id, String name)` (no fees).

## HTTP mapping

| Endpoint | `Result` | HTTP |
|----------|----------|------|
| `POST /api/public/auth/register/service-provider` | `Registered` | `201` `RegisterServiceProviderResponse` |
| | `MissingField` | `400` `REQUIRED_FIELDS` (1002), `params[0]` = field name |
| | `InvalidPasswordFormat` | `400` 1004 |
| | `InvalidPhoneFormat` | `400` 1005 |
| | `InvalidEmailFormat` | `400` 1006 |
| | `InvalidIdentificationFormat` | `400` 7001 |
| | `InvalidIbanFormat` | `400` 7003 |
| | `CategoryNotAvailable` | `400` `SERVICE_CATEGORY_UNAVAILABLE` (4001) |
| | `InvalidLocation` | `400` `INVALID_LOCATION` (4002) |
| | `EmailAlreadyInUse` | `400` 2003 |
| | `PhoneAlreadyInUse` | `400` 2004 |
| | `IdentificationAlreadyInUse` | `400` 7002 |
| `GET /api/public/service-categories` | `Found` | `200` `List<PublicServiceCategoryResponse>` (active only) |
| `GET /api/public/provinces` | (exists, CU-01) | `200` |
| `GET /api/private/service-provider/profile` | `Found` | `200` `ProviderProfileResponse` |
| | `NotFound` | `400` 7004 |

The `400` convention for expected outcomes is the one of CU-04 and CU-08. Provider id from `SessionContextHolder.getSession()`.

## New error codes (`ErrorCode`, block `// Provider profile 7000 - 7999`)

| Code | Constant | Message |
|------|----------|---------|
| 7001 | `INVALID_IDENTIFICATION_FORMAT` | `El número de cédula debe tener 9 dígitos` |
| 7002 | `IDENTIFICATION_ALREADY_IN_USE` | `El número de identificación ya está registrado` |
| 7003 | `INVALID_IBAN_FORMAT` | `La cuenta IBAN debe iniciar con CR seguido de 20 dígitos` |
| 7004 | `PROVIDER_PROFILE_NOT_FOUND` | `No tiene un perfil de prestador registrado` |

Reused: 1002, 1004, 1005, 1006, 2003, 2004 (CU-08), 4001, 4002 (CU-01) and 6001 (CU-03).
