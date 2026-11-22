# Quickstart: CU-11 — Service categories

**Plan**: [plan.md](plan.md) | **Contract**: [contracts/service-categories.md](contracts/service-categories.md)

## Prerequisites

- Docker running the database (`docker compose up -d`) and a `.env` at the repository root with `JWT_SECRET`, `DB_PASSWORD` and `ADMIN_PASSWORD_HASH` (see `.env.example`).
- **For the end-to-end steps (2 onward):** issue #36 in `main` (schema renamed to match the entity) and CU-09 in `main` (`POST /api/public/auth/login` returns an `ADMIN` token). Before that, only step 1 can be run.

## 1. Automated checks (no login needed)

```powershell
cd backend
.\gradlew.bat build
```

Expected: Checkstyle, ArchUnit and the tests of `CreateServiceCategoryHandlerTests` and `GetServiceCategoriesQueryTests` pass. Frontend (after CU-09 is in `main`):

```powershell
cd frontend
npm run build
npm run lint
```

## 2. Get an admin token

```powershell
$login = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/public/auth/login -ContentType 'application/json' -Body '{"email":"admin@chambapp.cr","password":"Admin2026!"}'
$h = @{ Authorization = "Bearer $($login.token)" }
```

## 3. Scenarios against the running backend

Replace the body for each scenario (see the traceability table in the contract). Use `-SkipHttpErrorCheck` to read `400` bodies.

| # | Scenario | Command body | Expected |
|---|----------|--------------|----------|
| 1 | List | `GET /api/private/admin/service-categories` | `200`, the 3 initial categories ordered by name |
| 2 | Main flow | `POST` `{"name":"Desatoro de cañerías","minFee":15000,"maxFee":35000,"commissionPercentage":12}` | `200`, `active: true`; a new `GET` shows 4 categories |
| 3 | FA-03a | `minFee 40000, maxFee 30000` | `400`, code 3003 |
| 4 | FA-03b | `minFee 0` | `400`, code 3002 |
| 5 | FA-03c | `commissionPercentage 120` | `400`, code 3004 |
| 6 | FA-03d | no `maxFee` | `400`, code 1002, `params[0] = "maxFee"` |
| 7 | FA-03e | `name` of 81 characters | `400`, code 3005 |
| 8 | FA-03f | `maxFee 60000.555` | `400`, code 3006 |
| 9 | FA-04 | `name "flete"` (lower case) | `400`, code 3001; `Flete` keeps 25000 / 50000 / 12 |

Example:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/private/admin/service-categories -Headers $h -ContentType 'application/json' -Body '{"name":"Desatoro de cañerías","minFee":15000,"maxFee":35000,"commissionPercentage":12}'
```

## 4. Security checks (RS-03, point 2)

| Request | Expected |
|---------|----------|
| `GET /api/private/admin/service-categories` without token | `401` |
| Same request with a `CLIENT` token | `403`, and the catalog does not change after a `POST` with that token |

The `CLIENT` token needs a client account; until CU-08 exists, this check is left pending.

## 5. Screen (after CU-09 is in `main`)

With `npm run dev`, log in as the admin and open `http://localhost:5173/admin/service-categories`.

- The list shows the categories with name, fees, commission and status, ordered by name.
- Submitting the form with a missing or invalid value shows the error under the field without calling the backend.
- A valid category appears in the list without reloading; a repeated name shows the backend message and keeps what was typed.
