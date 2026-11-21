# Contract: POST /api/public/auth/login

**Feature**: CU-09 — Login | **Plan**: [plan.md](../plan.md)

---

## Endpoint

| Field | Value |
|-------|-------|
| Method | `POST` |
| Path | `/api/public/auth/login` |
| Authentication | None (public route) |
| Content-Type | `application/json` |

---

## Request body

```json
{
  "email": "andrea.chaves@correo.cr",
  "password": "Chamba2026"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `email` | `string` | ✓ | Account email address |
| `password` | `string` | ✓ | Plain-text password (the backend compares it against the stored BCrypt hash) |

---

## Responses

### 200 OK — Successful login

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJpZCI6IjEyMzQ1Ni..."
}
```

The JWT payload contains:

| Claim | Example value | Description |
|-------|--------------|-------------|
| `id` | `"550e8400-e29b-..."` | Account UUID |
| `username` | `"andrea.chaves@correo.cr"` | Account email |
| `roles` | `"CLIENT"` | Spring Security authority — one of `CLIENT`, `SERVICE_PROVIDER`, `ADMIN` |
| `iat` | timestamp | Issued-at |
| `exp` | timestamp | Expiry (`iat + jwt.expiration`) |

The frontend decodes the JWT payload (base64, no signature verification) and builds a `SessionUser` from these claims.

---

### 400 Bad Request — Invalid credentials (FA-01)

Same body when the email does not exist **or** when the password does not match. The backend never reveals which field is wrong.

```json
{
  "message": "Correo electrónico o contraseña incorrectos",
  "code": 2001,
  "correlationId": "7f3a1b2c-...",
  "params": []
}
```

---

### 400 Bad Request — Account locked (FA-02 / FA-03)

```json
{
  "message": "Cuenta bloqueada. Puede intentarlo en {0} minutos",
  "code": 2002,
  "correlationId": "7f3a1b2c-...",
  "params": ["10"]
}
```

`params[0]` is the number of minutes remaining (as a string). The frontend displays this information using `obtenerMensajeDeError` or by substituting `params[0]` into the message template.

---

## Failed-attempt counter behaviour

| Situation | Backend action |
|-----------|---------------|
| Successful login | `failed_attempts = 0`, `locked_until = null` |
| Failed login (attempts 1–4) | `failed_attempts++` → 400 `INVALID_CREDENTIALS` |
| Failed login (5th attempt) | `failed_attempts = 5`, `locked_until = now + 15 min` → 400 `ACCOUNT_LOCKED(15)` |
| Attempt while locked | No DB change → 400 `ACCOUNT_LOCKED(minutes_remaining)` |
| Lock expired, then failed attempt | `failed_attempts = 0` first (reset on expiry), then `failed_attempts = 1` → 400 `INVALID_CREDENTIALS` |

---

## Post-login behaviour by role

The response is identical (200 + token) for all roles. The frontend reads the `roles` claim from the JWT and navigates to the appropriate screen.

| Role in JWT | Initial route | Notes |
|------------|--------------|-------|
| `CLIENT` | `/client/...` | Full client feature set |
| `SERVICE_PROVIDER` | `/service-provider/...` | Shows profile status if not `ACTIVE`; shows available requests only if `ACTIVE` |
| `ADMIN` | `/admin/...` | Full admin feature set |

**FA-04 — Service Provider with inactive profile**: The login endpoint always returns 200 OK for valid credentials. The profile status (`Pending verification`, `Rejected`, `Active`) is fetched by a separate endpoint (CU-10). The frontend navigates to the service-provider screen, which queries and displays the profile state.

---

## Frontend flow after 200 OK

```
1. Decode JWT payload (base64, no signature verification)
2. Build SessionUser { id, email, role, token }
3. Store in localStorage ("chambapp_session")
4. Update SessionProvider context
5. Navigate to role-based initial route
```

---

## JWT usage on private requests

The Axios request interceptor in `http.service.ts` adds:

```
Authorization: Bearer <token>
```

Only for paths starting with `/api/private/`. Public paths (`/api/public/`) do not include the token.

---

## Route guards

| Component | Behaviour |
|-----------|-----------|
| `RequireSession` | Redirects to `/login` if no valid session in context |
| `RequireRole` | Redirects to home if the session role does not match the required role |

Matching authority strings in `WebSecurityConfig`:

| Route prefix | Required authority |
|-------------|-------------------|
| `/api/private/client/**` | `CLIENT` |
| `/api/private/service-provider/**` | `SERVICE_PROVIDER` |
| `/api/private/admin/**` | `ADMIN` |
