# Contract: POST /api/public/auth/login

**Feature**: CU-09 — Iniciar sesión | **Plan**: [plan.md](../plan.md)

---

## Endpoint

| Campo | Valor |
|-------|-------|
| Método | `POST` |
| Ruta | `/api/public/auth/login` |
| Autenticación | Ninguna (ruta pública) |
| Content-Type | `application/json` |

---

## Request body

```json
{
  "email": "andrea.chaves@correo.cr",
  "password": "Chamba2026"
}
```

| Campo | Tipo | Obligatorio | Descripción |
|-------|------|-------------|-------------|
| `email` | `string` | ✓ | Correo electrónico de la cuenta |
| `password` | `string` | ✓ | Contraseña en texto plano (el backend la compara contra el hash BCrypt) |

---

## Responses

### 200 OK — Login exitoso

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJpZCI6IjEyMzQ1Ni..."
}
```

El JWT contiene los claims:

| Claim | Valor de ejemplo | Descripción |
|-------|-----------------|-------------|
| `id` | `"550e8400-e29b-..."` | UUID de la cuenta |
| `username` | `"andrea.chaves@correo.cr"` | Correo electrónico |
| `roles` | `"CLIENTE"` | Authority de Spring Security (`CLIENTE`, `PRESTADOR` o `ADMINISTRADOR`) |
| `iat` | timestamp | Momento de emisión |
| `exp` | timestamp | Momento de expiración (`iat + jwt.expiration`) |

El frontend extrae `id`, `username` y `roles` del payload del JWT decodificando en base64, y los almacena en `SessionUser`.

---

### 400 Bad Request — Credenciales inválidas (FA-01)

Mismo cuerpo cuando el correo no existe en el sistema O cuando la contraseña no coincide. El backend no diferencia cuál de los dos datos es incorrecto.

```json
{
  "message": "Correo electrónico o contraseña incorrectos",
  "code": 2001,
  "correlationId": "7f3a1b2c-...",
  "params": []
}
```

---

### 400 Bad Request — Cuenta bloqueada (FA-02 / FA-03)

```json
{
  "message": "Cuenta bloqueada. Puede intentarlo en {0} minutos",
  "code": 2002,
  "correlationId": "7f3a1b2c-...",
  "params": ["10"]
}
```

`params[0]` es el número de minutos restantes (string). El frontend muestra este mensaje directamente usando `obtenerMensajeDeError` o formatándolo con el valor de `params[0]`.

---

## Comportamiento del contador de intentos

| Situación | Acción del backend |
|-----------|--------------------|
| Login exitoso | `failed_attempts = 0`, `locked_until = null` |
| Login fallido (intentos 1–4) | `failed_attempts++` → 400 `CREDENCIALES_INVALIDAS` |
| Login fallido (5to intento) | `failed_attempts = 5`, `locked_until = now + 15 min` → 400 `CUENTA_BLOQUEADA(15)` |
| Intento con cuenta bloqueada | Sin cambio en DB → 400 `CUENTA_BLOQUEADA(minutos_restantes)` |
| Bloqueo expirado, luego fallo | `failed_attempts = 0` primero (reset por expiración), luego `failed_attempts = 1` → 400 `CREDENCIALES_INVALIDAS` |

---

## Comportamiento por rol tras login exitoso

La respuesta es idéntica (200 + token) para todos los roles. Es el frontend quien, leyendo el claim `roles` del JWT, decide qué pantalla mostrar.

| Rol en JWT | Pantalla inicial |
|-----------|-----------------|
| `CLIENTE` | Pantalla del Cliente (publicar solicitud, etc.) |
| `PRESTADOR` | Pantalla del Prestador (estado del perfil si no está activo; solicitudes disponibles si está activo) |
| `ADMINISTRADOR` | Pantalla del Administrador |

**Nota sobre FA-04 (Prestador con perfil no activo)**: El login en sí siempre responde 200. El estado del perfil (`Pendiente de verificación`, `Rechazado`, `Activo`) se consulta en un endpoint separado (CU-10), no en el login. El frontend navega a la pantalla del Prestador y esta pantalla consulta el estado del perfil.

---

## Frontend: flujo tras 200 OK

```
1. Decodificar payload del JWT (base64 sin verificar firma)
2. Construir SessionUser { id, email, role, token }
3. Guardar en localStorage ("chambapp_session")
4. Actualizar SessionProvider context
5. Navegar a la ruta inicial del rol
```

---

## Frontend: uso del token en requests privadas

El interceptor de request de Axios en `http.service.ts` agrega el header:

```
Authorization: Bearer <token>
```

Solo para rutas que comienzan con `/api/private/`. Las rutas `/api/public/` no llevan token.
