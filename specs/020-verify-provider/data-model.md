# Data Model: CU-10 — Review and verify provider profiles

**Date**: 2026-11-22 | **Plan**: [plan.md](plan.md) | **Owner**: Paolo

Names are in English and plural (constitution III). This feature **adds one changeset** and **extends two classes of CU-02**. It creates **no table**, **no demo data** and **no new entity**: `provider_profiles`, `provider_categories` and `provider_coverage_cantons` come from `012-01` (CU-02, already merged into this branch), and `user_accounts` (`full_name`, `phone`, `email`, `password_hash`, `role`) comes from CU-09 and CU-08. No existing changeset is edited.

---

## Changeset 020-01: decision columns

File `020-01-add-verification-decision-columns.sql`.

```sql
ALTER TABLE provider_profiles
    ADD COLUMN decided_at TIMESTAMPTZ NULL,
    ADD COLUMN decided_by UUID        NULL;

ALTER TABLE provider_profiles
    ADD CONSTRAINT fk_provider_profiles_decided_by
        FOREIGN KEY (decided_by) REFERENCES user_accounts (id);
```

| Column | Type | Why |
|--------|------|-----|
| `decided_at` | `TIMESTAMPTZ NULL` | FR-014: when the Administrator approved or rejected. `NULL` while the profile is `PENDING_VERIFICATION`. |
| `decided_by` | `UUID NULL` | FR-014: which Administrator decided. `NULL` while pending. |

Three reasons for these choices:

- **`NULL`-able, no `DEFAULT`, no `NOT NULL`**: the rows that already exist are pending and have no decision. A `NOT NULL` would need a value the model cannot invent.
- **Foreign key, no `ON DELETE`**: the default (`NO ACTION`) blocks deleting an Administrator account that decided something, which is what an audit column should do. No `ON DELETE SET NULL` either, because forgetting who decided defeats FR-014.
- **No `CHECK` tying `decided_at`, `decided_by`, `status` and `rejection_reason`.** The database could not express it without a status change in the same statement, and a rejected-then-approved row is legal by design; the handlers keep the four columns consistent. It is the same kind of gap that `012-01` already accepts for `rejection_reason` (a rejection reason is not tied to the status by a constraint).

No index: `decided_by` is not filtered or joined by any query of this use case, and `idx_provider_profiles_status` of `012-01` already covers the list.

## `db.changelog-master.xml`

One entry, **at the end** of the file (after `012-01`), so it runs after the table it alters:

```xml
<changeSet id="020-01" author="paolo1698">
    <sqlFile path="db/changelog/020-01-add-verification-decision-columns.sql"/>
</changeSet>
```

---

## `ProviderProfileEntity` (MODIFIED, `persistence.model`)

The entity of CU-02 has getters only and sets `PENDING_VERIFICATION` in its public constructor. This feature adds the two transition methods and their getters; **no setter is added** and the existing fields, constructor and `@ManyToMany` mappings do not change.

```java
private static final int IDENTIFICATION_FIRST_DIGITS = 1;
private static final int IDENTIFICATION_SECOND_DIGITS = 4;
private static final int IDENTIFICATION_THIRD_DIGITS = 4;

@Column(name = "decided_at")
private OffsetDateTime decidedAt;

@Column(name = "decided_by")
private UUID decidedBy;

public boolean isPendingVerification() {
    return status == ProviderProfileStatus.PENDING_VERIFICATION;
}

public void approve(UUID administratorId) {
    status = ProviderProfileStatus.ACTIVE;
    rejectionReason = null;
    registerDecision(administratorId);
}

public void reject(String reason, UUID administratorId) {
    status = ProviderProfileStatus.REJECTED;
    rejectionReason = reason;
    registerDecision(administratorId);
}

private void registerDecision(UUID administratorId) {
    decidedAt = OffsetDateTime.now();
    decidedBy = administratorId;
}

public String formattedIdentificationNumber() {
    return identificationNumber.substring(0, IDENTIFICATION_FIRST_DIGITS) + "-"
            + identificationNumber.substring(IDENTIFICATION_FIRST_DIGITS,
                    IDENTIFICATION_FIRST_DIGITS + IDENTIFICATION_SECOND_DIGITS) + "-"
            + identificationNumber.substring(IDENTIFICATION_FIRST_DIGITS + IDENTIFICATION_SECOND_DIGITS);
}

public OffsetDateTime getDecidedAt() {
    return decidedAt;
}

public UUID getDecidedBy() {
    return decidedBy;
}
```

- **`isPendingVerification()`** lets the handlers return `ProfileNotPending` without knowing the enum values, as section 4 of `lineamientos-backend.md` already describes for CU-10.
- **`approve`** clears `rejectionReason`: an `ACTIVE` profile never shows an old reason.
- **No `updatable = false` on any column the decision writes.** The profile row already exists (CU-02 inserts it) and approving or rejecting is an `UPDATE`, so `status`, `rejection_reason`, `decided_at`, `decided_by` and `updated_at` are all mapped writable and appear in the `UPDATE` Hibernate issues. `updatable = false` stays only where CU-02 already put it (`account_id`, `identification_number`, `created_at`), because those never change after the insert. `decided_at` and `decided_by` are `NULL` in the `INSERT` and get their value in the first decision.
- **`registerDecision`** is private, so `decidedAt` and `decidedBy` cannot be set without a real transition (`MagicNumber` in Checkstyle is satisfied by the three constants; the digit groups are 1, 4 and 4).
- **`formattedIdentificationNumber()`** returns `9-9999-9999` for display only; the stored value keeps the 9 digits of CU-02. It assumes the `CHECK` of `012-01`, so it never sees a shorter string; a defensive `length` guard would be dead code.
- `updated_at` still changes through the existing `@PreUpdate`, so the decision also leaves a trail in the timestamps of CU-02.

`UserAccountEntity` is **used, not modified**: `getFullName()`, `getEmail()` and `getPhone()` already exist and the list only reads them.

## `ProviderProfileRepository` (MODIFIED, `persistence.repositories`)

Two methods added next to the three of CU-02; nothing removed and nothing renamed.

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<ProviderProfileEntity> findWithLockById(UUID id);

@Query("""
       SELECT p FROM ProviderProfileEntity p
         JOIN FETCH p.categories
         JOIN FETCH p.coverageCantons
       WHERE p.status = cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus.PENDING_VERIFICATION
       ORDER BY p.createdAt ASC, p.id ASC
       """)
List<ProviderProfileEntity> findPendingForVerification();
```

- **`findWithLockById`** takes the row lock of the decision (`SELECT … FOR UPDATE`). It is the same shape as `ServiceRequestRepository.findWithLockById` of CU-04 and it is the **only** read the two commands use, so the status check always happens after the lock.
- **`findPendingForVerification`** is the list in one query: `JOIN FETCH` on both `@ManyToMany` sets avoids one extra query per profile, and the order `createdAt ASC, id ASC` is the "oldest first, stable ties" order of the spec.
- The `account_id` of every row is read with the existing `UserAccountRepository.findAllById`; the emails and names never trigger one query per row.

---

## Enums

`ProviderProfileStatus` (CU-02) is reused as it is: `PENDING_VERIFICATION`, `ACTIVE`, `REJECTED`, `@Enumerated(EnumType.STRING)`, matching the `CHECK` of `012-01`. No new enum.

## Command: `ApproveProviderProfileHandler` (`handlers.commands.verification`)

```java
public interface ApproveProviderProfileHandler {

    Result handle(Command command);

    record Command(UUID profileId, UUID administratorId) {
    }

    sealed interface Result {
        record Approved(ProviderProfileSummary profile) implements Result {
        }

        record ProfileNotFound() implements Result {
        }

        record ProfileNotPending(String status) implements Result {
        }
    }

    // Shared shape of the two commands' results; it carries no persistence class.
    record ProviderProfileSummary(UUID id, String fullName, String identificationNumber, String email,
                                  String phone, List<String> categoryNames, List<String> coverageCantons,
                                  String status, String rejectionReason, OffsetDateTime registeredAt,
                                  OffsetDateTime decidedAt) {
    }
}
```

Order (first failure wins, nothing is saved, `@Transactional`): `findWithLockById` empty → `ProfileNotFound`; `!isPendingVerification()` → `ProfileNotPending(status.name())`; `profile.approve(administratorId)` → `Approved(summary)`.

`administratorId` comes from the session, never from the request, and there is no request body for an approval.

## Command: `RejectProviderProfileHandler` (`handlers.commands.verification`)

```java
public interface RejectProviderProfileHandler {

    Result handle(Command command);

    record Command(UUID profileId, UUID administratorId, String reason) {
    }

    sealed interface Result {
        record Rejected(ProviderProfileSummary profile) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record ReasonTooLong(int maxLength) implements Result {
        }

        record ProfileNotFound() implements Result {
        }

        record ProfileNotPending(String status) implements Result {
        }
    }
}
```

Order: `reason` null or blank after `strip()` → `MissingField("reason")` **before any repository call** (FA-02, and it cannot leak whether the profile exists); `reason.length() > MAX_REASON_LENGTH (500)` → `ReasonTooLong(500)`; `findWithLockById` empty → `ProfileNotFound`; `!isPendingVerification()` → `ProfileNotPending(status)`; `profile.reject(reason, administratorId)` → `Rejected(summary)`.

The trimmed reason is the one saved (FR-008 stores the reason that decided the rejection, without the accidental spaces).

## Query: `GetPendingProviderProfilesQuery` (`handlers.queries.verification`)

```java
public interface GetPendingProviderProfilesQuery {

    Result query();

    sealed interface Result {
        record Found(List<PendingProfileItem> profiles) implements Result {
        }
    }

    record PendingProfileItem(UUID id, String fullName, String identificationNumber, String email,
                              String phone, List<String> categoryNames, List<String> coverageCantons,
                              OffsetDateTime registeredAt) {
    }
}
```

**Performance Goals** (plan): the pending list stays one query plus one account lookup for up to 200 profiles, and each decision takes a row lock only on the profile being decided.

The list item carries what FR-003 and the spec's story 1 ask for (name, identification, e-mail, phone, categories and coverage cantons), so the screen never needs a second call per profile.

`@Transactional(readOnly = true)`; `findPendingForVerification()` plus `UserAccountRepository.findAllById`; an empty list is `Found(List.of())`, which is what the screen turns into the FA-03 notice. The item carries **name, identification, e-mail, phone, categories and coverage cantons**, the data the spec says the Administrator compares when there are no photographs (FR-003).

## Query: `GetProviderProfileQuery` (`handlers.queries.verification`)

> The name collides with `handlers.queries.providers.GetProviderProfileQuery` of CU-02 only in the simple name, not in the package, so both compile. They answer different questions: CU-02's returns the provider's own status and IBAN last 4; this one returns the Administrator's review detail. The fully qualified names are used in tests to avoid the confusion.

```java
public interface GetProviderProfileQuery {

    Result query(UUID profileId);

    sealed interface Result {
        record Found(ProviderProfileDetail profile) implements Result {
        }

        record ProfileNotFound() implements Result {
        }
    }

    record ProviderProfileDetail(UUID id, String fullName, String identificationNumber, String email,
                                 String phone, List<String> categoryNames, List<String> coverageCantons,
                                 String status, String rejectionReason, OffsetDateTime registeredAt,
                                 OffsetDateTime decidedAt) {
    }
}
```

`@Transactional(readOnly = true)`; `findById` empty → `ProfileNotFound`; the account missing for an existing profile cannot happen (`fk_provider_profiles_account_id`) and is treated as `ProfileNotFound` instead of throwing. Coverage cantons are formatted `"Provincia, Cantón"` inside the handler, which reads them while the transaction is open. **Not returned**: `bankAccountIban` (FR-018 does not require it to decide), `accountId`, `passwordHash`.

## DTOs

Request (package `api/request`, no annotations):

```java
public record RejectProviderProfileRequest(String reason) {
}
```

Approving has no request body.

Responses (package `api/responses`):

```java
public record PendingProviderProfileResponse(UUID id, String fullName, String identificationNumber,
                                              String email, String phone, List<String> categories,
                                              List<String> coverageCantons, OffsetDateTime registeredAt) {
}

public record ProviderProfileDetailResponse(UUID id, String fullName, String identificationNumber,
                                            String email, String phone, List<String> categories,
                                            List<String> coverageCantons, String status,
                                            String rejectionReason, OffsetDateTime registeredAt,
                                            OffsetDateTime decidedAt) {
}
```

Both decisions answer `200` with `ProviderProfileDetailResponse` of the new state, so the review page shows the result without a second call.

## HTTP mapping

| Endpoint | `Result` | HTTP |
|----------|----------|------|
| `GET /api/private/admin/provider-profiles` | `Found` | `200` `List<PendingProviderProfileResponse>` (possibly empty) |
| `GET /api/private/admin/provider-profiles/{id}` | `Found` | `200` `ProviderProfileDetailResponse` |
| | `ProfileNotFound` | `400` `PROVIDER_PROFILE_NOT_FOUND` (7004) |
| `POST /api/private/admin/provider-profiles/{id}/approval` | `Approved` | `200` `ProviderProfileDetailResponse` |
| | `ProfileNotFound` | `400` 7004 |
| | `ProfileNotPending` | `400` `PROVIDER_PROFILE_NOT_PENDING` (8001) |
| `POST /api/private/admin/provider-profiles/{id}/rejection` | `Rejected` | `200` `ProviderProfileDetailResponse` |
| | `MissingField` | `400` `REQUIRED_FIELDS` (1002) with `params[0]` = `reason` |
| | `ReasonTooLong` | `400` `REASON_TOO_LONG` (8002) with `params[0]` = `500` |
| | `ProfileNotFound` | `400` 7004 |
| | `ProfileNotPending` | `400` 8001 |

`400` for expected outcomes and `403` for another role follow the convention of CU-04 and CU-11; the controller reads the session once and uses its `correlationId()` in every `ErrorResponse`. Every `switch` is exhaustive without `default`.

## New error codes (`ErrorCode`, block `// Provider verification 8000 - 8999`)

| Code | Constant | Message |
|------|----------|---------|
| 8001 | `PROVIDER_PROFILE_NOT_PENDING` | `El perfil ya fue verificado y no se puede aprobar ni rechazar de nuevo` |
| 8002 | `REASON_TOO_LONG` | `El motivo no puede tener más de 500 caracteres` |

Reused: 7004 (CU-02) and 1002 (CU-08). Codes remain unique: the highest existing code is 7003/6005, and 8000–8999 is free.

## Tests (unit, repositories mocked)

| Test class | Cases |
|------------|-------|
| `ApproveProviderProfileHandlerTests` | `pendingProfileIsApprovedAndTheReasonIsCleared`, `approvedProfileKeepsTheDecisionAuthorAndMoment`, `alreadyApprovedProfileIsNotPending`, `alreadyRejectedProfileIsNotPending`, `unknownProfileIsNotFound`, `decisionUsesTheLockQuery` (verifies `findWithLockById`, never `findById`) |
| `RejectProviderProfileHandlerTests` | `missingReasonIsRejectedNamingTheField`, `blankReasonIsRejectedAfterTrimming`, `reasonOfExactlyTheLimitIsAccepted`, `reasonAboveTheLimitIsRejectedWithTheLimit`, `pendingProfileIsRejectedWithTheTrimmedReason`, `rejectedProfileKeepsTheDecisionAuthorAndMoment`, `alreadyDecidedProfileIsNotPending`, `unknownProfileIsNotFound`, `missingReasonIsCheckedBeforeTheLock`, `decisionUsesTheLockQuery` |
| `GetPendingProviderProfilesQueryTests` | `returnsPendingProfilesInRepositoryOrder`, `eachItemCarriesTheNameEmailAndPhoneFromTheAccount`, `eachItemCarriesTheCategoriesAndTheCoverageCantons`, `returnsEmptyListWhenNothingIsPending`, `itemNeverExposesTheBankAccount` |
| `GetProviderProfileQueryTests` | `returnsTheIdentificationFormattedWithHyphens`, `returnsCategoriesAndCantonsWithProvince`, `neverExposesTheBankAccount`, `unknownProfileIsNotFound`, `aProfileOfAnotherStatusIsStillFound` (the detail works for `ACTIVE` and `REJECTED`) |
