# Quickstart: CU-09 — Login

**Date**: 2026-11-20 | **Contract**: [contracts/login.md](contracts/login.md)

End-to-end validation guide. Assumes the development environment is running (see `docs/06-configuracion/ambiente-de-desarrollo.md`).

---

## Demo credentials

The `.env.example` file includes a pre-generated BCrypt hash for local development:

```
# .env.example (backend)
ADMIN_PASSWORD_HASH=$2a$12$KIp7sHyHHRH1X6b4c3I9WeoaSmzVuD0F4Hq2dkxCILvDe7xZ.LBma
```

| Account | Email | Password |
|---------|-------|----------|
| Admin (changeset 005) | `admin@chambapp.cr` | `Admin2026!` |

> **Development only.** Never use these credentials in a staging or production environment.
> To generate your own hash: `htpasswd -bnBC 12 "" <password> | tr -d ':\n'`

---

## Prerequisites

```bash
# 1. Database running
docker-compose up -d

# 2. Copy .env.example and add missing vars
cp backend/.env.example backend/.env
# ADMIN_PASSWORD_HASH is already set in .env.example

# 3. Backend (from backend/)
./gradlew build           # Checkstyle + ArchUnit + unit tests (includes LoginHandlerTests)
./gradlew bootRun

# 4. Frontend (from frontend/)
npm install               # if node_modules is missing
npm run build             # TypeScript check + build
npm run dev
```

---

## Scenario 1: Main flow — successful login (Client)

Precondition: a Client account exists (created by CU-08 or a test data changeset).

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2026"}' | jq .
```

**Expected:**
```json
{ "token": "eyJhbGc..." }
```

Verify:
- `token` field is present.
- Decoding the JWT payload (base64): `roles = "CLIENT"`, `username = "andrea.chaves@correo.cr"`.
- `failed_attempts` in DB is 0.

---

## Scenario 2: FA-01 — Wrong password

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2025"}' | jq .
```

**Expected:**
```json
{ "message": "Correo electrónico o contraseña incorrectos", "code": 2001, ... }
```

Verify:
- HTTP status 400.
- Message is **identical** whether the error is in the email or the password.
- `failed_attempts` incremented by 1 in DB.

---

## Scenario 3: FA-01 — Email not registered

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"nobody@correo.cr","password":"anything"}' | jq .
```

**Expected:** same body and code 2001 as Scenario 2.

---

## Scenario 4: FA-02 — Account locked on the fifth attempt

Send 4 failed attempts on the same account (Scenario 2 four times), then a fifth:

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"wrong"}' | jq .
```

**Expected:**
```json
{ "message": "Cuenta bloqueada. Puede intentarlo en {0} minutos", "code": 2002, "params": ["15"], ... }
```

Verify in DB: `locked_until ≈ now + 15 min`.

---

## Scenario 5: FA-03 — Attempt while locked

With the account locked, attempt login with the correct password:

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2026"}' | jq .
```

**Expected:** HTTP 400, code 2002, `params[0]` ≈ minutes remaining (< 15).

---

## Scenario 6: FA-03 — Counter resets on lock expiry

Simulate an expired lock by updating `locked_until` to the past, then attempt with a **wrong** password:

```sql
UPDATE user_accounts
SET locked_until = NOW() - INTERVAL '1 minute'
WHERE email = 'andrea.chaves@correo.cr';
```

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"wrong"}' | jq .
```

**Expected:** HTTP 400, code 2001 (not locked). Verify in DB: `failed_attempts = 1` (not 6), confirming the counter was reset on lock expiry.

---

## Scenario 7: Admin login

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@chambapp.cr","password":"Admin2026!"}' | jq .
```

**Expected:** HTTP 200, JWT with `roles = "ADMIN"`.

---

## Scenario 8: FA-04 — Service Provider with inactive profile (frontend validation)

Precondition: a Service Provider account with profile status "Pending verification".

1. Navigate to `http://localhost:5173/login`
2. Enter the Service Provider's credentials and submit.
3. **Expected:** session starts, navigated to the service-provider screen, profile status "Pendiente de verificación" is shown, no available requests listed.

> **Note:** the backend always returns 200 OK for valid credentials. The profile status is fetched by a separate endpoint (CU-10, out of scope here).

---

## Security checks (RS-03)

```bash
# No token — must return 401 on private routes
curl -s -X GET http://localhost:8080/api/private/client/solicitudes | jq .

# Client token attempting admin route — must return 403
TOKEN=$(curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2026"}' | jq -r .token)

curl -s -X GET http://localhost:8080/api/private/admin/categorias \
  -H "Authorization: Bearer $TOKEN" | jq .
```

---

## Build verification

```bash
# Backend — from backend/
./gradlew build
# Must pass: Checkstyle, ArchUnit, LoginHandlerTests (7 test methods)

# Frontend — from frontend/
npm run build && npm run lint
# Must finish with no errors or warnings
```
