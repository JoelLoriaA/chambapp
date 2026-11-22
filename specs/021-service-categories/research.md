# Research: CU-11 — Service categories

**Date**: 2026-11-20 | **Plan**: [plan.md](plan.md)

No `NEEDS CLARIFICATION` markers remain in the spec. This file records the decisions that come from crossing the spec with the existing code.

---

## D-01: The schema rename is issue #36, a dependency of CU-11

**Finding**: `ServiceCategoryEntity` has `@Table(name = "service_categories")` and fields `name`, `minFee`, `maxFee`, `commissionPercentage`, `active`, while changesets 1 and 2 on this branch still create and fill `categoria_servicio (nombre, tarifa_minima, tarifa_maxima, porcentaje_comision, activa)`. With `ddl-auto: validate` the backend does not start until the schema matches the entity.

**Decision**: CU-11 adds **no changeset**. The rename of the table, columns and constraints to English is issue #36 (Paolo), on branch `refactor/35-36-37-english-skeleton`. It is a dependency of CU-11, not a task: the backend of CU-11 is written and unit-tested without the database, and its run against the database and end-to-end test wait for #36 in `main`. The update of `lineamientos-base-de-datos.md` and `arquitectura.md` belongs to #35/#36.

**Target names CU-11 relies on** (to be provided by #36): table `service_categories`; columns `name`, `min_fee`, `max_fee`, `commission_percentage`, `active`; the repository methods of this plan are derived from the entity field names, not from column names.

---

## D-02: Timestamps are pending in #36

Constitution III says tables have `created_at` and `updated_at`. The entity and table do not have them, and CU-11 does not need them. Adding them is pending in #36 (schema/entity alignment); CU-11 does not add them.

---

## D-03: Validation order and rules in the handler

Order (first failure wins, `save` is never called) — it matches the spec edge cases:

1. Normalize `name` with `strip()`.
2. Missing: name (null/blank), then `minFee`, `maxFee`, `commissionPercentage` → `MissingField(field)`.
3. Name longer than 80 characters → `NameTooLong`.
4. Any of the three numbers with more than 2 decimals → `TooManyDecimals`. Checked with `value.stripTrailingZeros().scale() > 2`, so `35000.50` and `35000.500` pass and `35000.555` fails.
5. `minFee <= 0` → `InvalidMinFee`.
6. `maxFee < minFee` → `InvalidFeeRange` (equal is valid).
7. `commissionPercentage < 0` or `> 100` → `CommissionOutOfRange` (0 and 100 are valid).
8. `existsByNameIgnoreCase(name)` → `DuplicateName(name)`.
9. Otherwise save a new `ServiceCategoryEntity` (active) and return `Created`.

`BigDecimal` is compared with `compareTo`, never `equals`. Constants (`MAX_NAME_LENGTH = 80`, `MAX_DECIMALS = 2`, `MAX_COMMISSION = 100`) avoid Checkstyle `MagicNumber`.

---

## D-04: Duplicate names ignore case and surrounding spaces

The handler normalizes with `strip()` and the repository uses `existsByNameIgnoreCase`. The database `UNIQUE` constraint is case-sensitive, so it only backs up exact duplicates. The check also covers inactive categories (spec scenario 3 of story 4).

---

## D-05: List order and response

`findAllByOrderByNameAsc()` returns every category (active and inactive). The query converts entities to its own `ServiceCategory` records inside `query`. Creation answers `200 OK` with the created category (guidelines table; FR-014).

---

## D-06: Error codes in the 3000 range

| Constant | Code | Message (shown to users) |
|----------|------|--------------------------|
| `DUPLICATE_SERVICE_CATEGORY` | 3001 | `El nombre de la categoría ya está en uso` |
| `INVALID_MIN_FEE` | 3002 | `La tarifa mínima debe ser mayor que ₡0` |
| `INVALID_FEE_RANGE` | 3003 | `La tarifa máxima no puede ser menor que la tarifa mínima` |
| `COMMISSION_OUT_OF_RANGE` | 3004 | `El porcentaje de comisión debe estar entre 0 % y 100 %` |
| `NAME_TOO_LONG` | 3005 | `El nombre no puede tener más de 80 caracteres` |
| `TOO_MANY_DECIMALS` | 3006 | `Las tarifas y el porcentaje de comisión admiten como máximo 2 decimales` |

A missing field reuses `REQUIRED_FIELDS (1002)` with the field name in `params[0]` (`name`, `minFee`, `maxFee`, `commissionPercentage`). The duplicate error carries the name in `params[0]`.

---

## D-07: Tests use the real entity

Handler tests mock only `ServiceCategoryRepository`. `ServiceCategoryEntity` already has a public constructor `(name, minFee, maxFee, commissionPercentage)` that leaves `active = true`, so it is used as is. The query test builds real entities and checks order and `active`. One parameterized test covers each boundary (80/81 characters, 2/3 decimals, commission 0/100/101, equal fees).

---

## D-08: Frontend waits for CU-09

`doPost`, the router (`AppRoutes`, `RequireSession`), `SessionProvider`, the `Authorization` interceptor and the 401 handling are all added by CU-09. Implementing the CU-11 frontend before they are in `main` would duplicate them and create merge conflicts in `http.service.ts`, `App.tsx` and `AppRoutes.tsx`. The plan therefore starts the frontend only after CU-09 is merged and the CU-11 branch is updated from `main`.

`RequireRole` is frontend infrastructure that ships with CU-09, like `RequireSession`. The frontend of CU-11 depends on it: the `/admin/service-categories` route goes inside `RequireRole` for `ADMIN`. CU-11 does not create it. The backend still enforces the role (`403`), which is the real boundary (frontend guidelines, section 7).

---

## D-09: Frontend naming and validation

English identifiers (constitution III), applied to the structure in `lineamientos-frontend.md`: feature `service-categories`; `getServiceCategories` and `createServiceCategory` in the service; `useServiceCategories`, `useCreateServiceCategory`, `useServiceCategoryForm`; presentational `ServiceCategoryList` and `ServiceCategoryForm`; container `ServiceCategoriesPage`; route `/admin/service-categories`. A pure `validateServiceCategory(data)` mirrors rules 2 to 7 of D-03 so the form warns before calling the backend; the backend remains the real validation (FR-012). Query key `['service-categories']`; the mutation invalidates it on success so the list refreshes (SC-005). Server data is never copied to `useState`.

---

## D-10: Unspecified limits not validated

Amounts that exceed the column size (`NUMERIC(12,2)`, more than 10 integer digits) are not in the spec and would end as a generic database error. Not handled here; noted for the team.
