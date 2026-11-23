# Contract: `/api/private/admin/service-categories`

**Feature**: CU-11 — Service categories | **Plan**: [plan.md](../plan.md)

All operations require a valid token with the `ADMIN` authority. Without a token the response is `401`;
with another role it is `403` (both already produced by `WebSecurityConfig`, not by CU-11).

---

## GET — List categories

| Field | Value |
|-------|-------|
| Method / path | `GET /api/private/admin/service-categories` |
| Controller | `ServiceCategoryQueriesController` |
| Handler | `GetServiceCategoriesQuery` |

### 200 OK

All categories, active and inactive, ordered by `name` ascending. Empty list when there are none.
`pendingRequestCount` is the number of service requests in status `PENDING` that use the category
(cancelled and hired requests are not counted).

```json
[
  { "id": "550e8400-e29b-41d4-a716-446655440000", "name": "Flete",
    "minFee": 25000.00, "maxFee": 50000.00, "commissionPercentage": 12.00, "active": true,
    "pendingRequestCount": 2 },
  { "id": "6f1d0c9a-2b7e-4d3a-9c55-0a1b2c3d4e5f", "name": "Limpieza de tanque séptico",
    "minFee": 60000.00, "maxFee": 120000.00, "commissionPercentage": 10.00, "active": true,
    "pendingRequestCount": 0 }
]
```

---

## POST — Create a category

| Field | Value |
|-------|-------|
| Method / path | `POST /api/private/admin/service-categories` |
| Controller | `CreateServiceCategoryController` |
| Handler | `CreateServiceCategoryHandler` |
| Content-Type | `application/json` |

### Request body

```json
{ "name": "Desatoro de cañerías", "minFee": 15000, "maxFee": 35000, "commissionPercentage": 12 }
```

| Field | Type | Rule |
|-------|------|------|
| `name` | string | Required; surrounding spaces ignored; at most 80 characters; unique ignoring case |
| `minFee` | number | Required; at most 2 decimals; greater than 0 |
| `maxFee` | number | Required; at most 2 decimals; not less than `minFee` |
| `commissionPercentage` | number | Required; at most 2 decimals; from 0 to 100 inclusive |

### 200 OK — created

```json
{ "id": "…", "name": "Desatoro de cañerías", "minFee": 15000, "maxFee": 35000,
  "commissionPercentage": 12, "active": true, "pendingRequestCount": 0 }
```

### 400 Bad Request

Body is always `ErrorResponse { message, code, correlationId, params }`. The first failing rule (order in
[research.md](../research.md) D-03) decides the answer; nothing is saved.

| Situation | `code` | `params` | `message` |
|-----------|--------|----------|-----------|
| A required field is missing | 1002 | `["name" \| "minFee" \| "maxFee" \| "commissionPercentage"]` | `Faltan campos obligatorios` |
| Name longer than 80 characters | 3005 | `[]` | `El nombre no puede tener más de 80 caracteres` |
| More than 2 decimals | 3006 | `[]` | `Las tarifas y el porcentaje de comisión admiten como máximo 2 decimales` |
| `minFee` ≤ 0 | 3002 | `[]` | `La tarifa mínima debe ser mayor que ₡0` |
| `maxFee` < `minFee` | 3003 | `[]` | `La tarifa máxima no puede ser menor que la tarifa mínima` |
| Commission < 0 or > 100 | 3004 | `[]` | `El porcentaje de comisión debe estar entre 0 % y 100 %` |
| Name already used (any case, active or inactive) | 3001 | `["<normalized name>"]` | `El nombre de la categoría ya está en uso` |

---

## PATCH — Deactivate a category (FA-02)

| Field | Value |
|-------|-------|
| Method / path | `PATCH /api/private/admin/service-categories/{id}/deactivate` |
| Controller | `DeactivateServiceCategoryController` |
| Handler | `DeactivateServiceCategoryHandler` |
| Body | none |

Marks the category as inactive; name, fees and commission do not change. Service requests that already
use the category keep it. The confirmation with the number of pending requests (FA-02 step 2) and the
cancellation (FA-05) happen in the screen, using `pendingRequestCount` from the list; a cancelled
confirmation sends no request.

### 200 OK — deactivated

```json
{ "id": "…", "name": "Desatoro de cañerías", "minFee": 15000.00, "maxFee": 35000.00,
  "commissionPercentage": 12.00, "active": false, "pendingRequestCount": 1 }
```

### 400 Bad Request

| Situation | `code` | `params` | `message` |
|-----------|--------|----------|-----------|
| No category with that `id` | 3007 | `[]` | `La categoría no existe` |
| The category is already inactive | 3008 | `[]` | `La categoría ya está inactiva` |

A malformed `id` (not a UUID) is answered by `GlobalExceptionHandler`, not by CU-11.

---

## Traceability to the scenarios

| `.feature` scenario | Request | Expected |
|---------------------|---------|----------|
| Main flow | `Desatoro de cañerías`, 15000, 35000, 12 | `200`, `active: true` |
| FA-03a | `Mudanza local`, 40000, 30000, 12 | `400`, 3003 |
| FA-03b | `Mudanza local`, 0, 30000, 12 | `400`, 3002 |
| FA-03c | `Mudanza local`, 30000, 60000, 120 | `400`, 3004 |
| FA-03d | `Mudanza local`, 30000, no `maxFee`, 12 | `400`, 1002, `params[0] = "maxFee"` |
| FA-03e | name of 81 characters, 30000, 60000, 12 | `400`, 3005 |
| FA-03f | `Mudanza local`, 30000, 60000.555, 12 | `400`, 3006 |
| FA-04 | `Flete`, 30000, 60000, 10 | `400`, 3001, `params[0] = "Flete"`; `Flete` unchanged |
| FA-02 | `PATCH …/{id of Desatoro de cañerías}/deactivate` | `200`, `active: false`; `GET /api/private/client/service-categories` no longer lists it |
| FA-02, already inactive | same `PATCH` again | `400`, 3008 |
| FA-05 (deactivation) | confirmation cancelled in the screen | no request; category unchanged |

---

## Frontend access (after CU-09 is in `main`)

Service functions `getServiceCategories()`, `createServiceCategory(request)` and
`deactivateServiceCategory(id)` call `doGet` / `doPost` / `doPatch`
(from CU-09) on this path; the request interceptor adds the `Authorization` header because the path starts
with `/api/private/`. Screen route: `/admin/service-categories`.
