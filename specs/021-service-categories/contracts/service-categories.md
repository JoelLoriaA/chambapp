# Contract: `/api/private/admin/service-categories`

**Feature**: CU-11 — Service categories | **Plan**: [plan.md](../plan.md)

Both operations require a valid token with the `ADMIN` authority. Without a token the response is `401`;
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

```json
[
  { "id": "550e8400-e29b-41d4-a716-446655440000", "name": "Flete",
    "minFee": 25000.00, "maxFee": 50000.00, "commissionPercentage": 12.00, "active": true },
  { "id": "6f1d0c9a-2b7e-4d3a-9c55-0a1b2c3d4e5f", "name": "Limpieza de tanque séptico",
    "minFee": 60000.00, "maxFee": 120000.00, "commissionPercentage": 10.00, "active": true }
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
  "commissionPercentage": 12, "active": true }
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

---

## Frontend access (after CU-09 is in `main`)

Service functions `getServiceCategories()` and `createServiceCategory(request)` call `doGet` / `doPost`
(from CU-09) on this path; the request interceptor adds the `Authorization` header because the path starts
with `/api/private/`. Screen route: `/admin/service-categories`.
