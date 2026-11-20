# Quickstart: CU-09 — Iniciar sesión

**Date**: 2026-11-20 | **Contract**: [contracts/login.md](contracts/login.md)

Guía de validación de punta a punta. Asume que el ambiente de desarrollo está levantado (ver `docs/06-configuracion/ambiente-de-desarrollo.md`).

---

## Prerrequisitos

```bash
# 1. BD corriendo
docker-compose up -d

# 2. Variables de entorno requeridas (además de las ya existentes)
#    Generar un hash BCrypt para la contraseña del admin:
#    Con Python: python3 -c "import bcrypt; print(bcrypt.hashpw(b'Admin2026!', bcrypt.gensalt(12)).decode())"
#    Con htpasswd: htpasswd -bnBC 12 "" Admin2026! | tr -d ':\n'
export ADMIN_PASSWORD_HASH='$2a$12$...'   # hash resultante

# 3. Backend (desde backend/)
./gradlew build           # Checkstyle + ArchUnit + unit tests
./gradlew bootRun

# 4. Frontend (desde frontend/)
npm install               # si falta node_modules
npm run build             # TypeScript check + build
npm run dev
```

---

## Escenario 1: Flujo principal — login exitoso (Cliente)

Precondición: existe una cuenta de Cliente en la BD (creada por CU-08 o por un changeset de datos de prueba).

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2026"}' | jq .
```

**Esperado:**
```json
{ "token": "eyJhbGc..." }
```

Verificar que:
- El campo `token` está presente.
- Decodificando el payload (base64): `roles = "CLIENTE"`, `username = "andrea.chaves@correo.cr"`.
- `failed_attempts` en la BD volvió a 0.

---

## Escenario 2: FA-01 — Contraseña incorrecta

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2025"}' | jq .
```

**Esperado:**
```json
{ "message": "Correo electrónico o contraseña incorrectos", "code": 2001, ... }
```

Verificar que:
- HTTP status = 400.
- El mensaje es idéntico sin importar si el error está en el correo o en la contraseña (mismo texto).
- `failed_attempts` en la BD incrementó en 1.

---

## Escenario 3: FA-01 — Correo inexistente

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"nadie@correo.cr","password":"cualquiera"}' | jq .
```

**Esperado:** mismo cuerpo y code 2001 que el escenario 2.

---

## Escenario 4: FA-02 — Bloqueo en el quinto intento

Enviar 4 intentos fallidos sobre la misma cuenta (escenario 2 cuatro veces), luego un quinto:

```bash
# 5to intento fallido
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"malo"}' | jq .
```

**Esperado:**
```json
{ "message": "Cuenta bloqueada. Puede intentarlo en {0} minutos", "code": 2002, "params": ["15"], ... }
```

Verificar en la BD que `locked_until ≈ now + 15 min`.

---

## Escenario 5: FA-03 — Intento durante el bloqueo

Con la cuenta bloqueada, intentar con la contraseña correcta:

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2026"}' | jq .
```

**Esperado:** HTTP 400, code 2002, `params[0]` ≈ minutos restantes (< 15).

---

## Escenario 6: FA-03 — Reset del contador al expirar el bloqueo

Actualizar `locked_until` en la BD a un timestamp pasado (simular que el bloqueo ya expiró), luego intentar con contraseña incorrecta:

```sql
UPDATE user_accounts
SET locked_until = NOW() - INTERVAL '1 minute'
WHERE email = 'andrea.chaves@correo.cr';
```

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"malo"}' | jq .
```

**Esperado:** HTTP 400, code 2001 (no bloqueada). Verificar que `failed_attempts = 1` en la BD (no 6, confirmando que el contador se reinició al expirar el bloqueo).

---

## Escenario 7: Login del Administrador

```bash
curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@chambapp.cr\",\"password\":\"Admin2026!\"}" | jq .
```

**Esperado:** HTTP 200, token con `roles = "ADMINISTRADOR"`.

---

## Escenario 8: FA-04 — Prestador con perfil no activo (validación frontend)

Precondición: cuenta de Prestador de Servicio con perfil en estado "Pendiente de verificación".

1. Navegar a `http://localhost:5173/login`
2. Ingresar las credenciales del Prestador y confirmar.
3. **Esperado:** sesión iniciada, se navega a la pantalla del Prestador, se muestra el estado "Pendiente de verificación", no hay solicitudes disponibles.

> **Nota:** el backend responde 200 OK igualmente. El estado del perfil se consulta en un endpoint aparte (CU-10, fuera del alcance de este caso de uso).

---

## Verificación de seguridad (RS-03)

```bash
# Sin token — debe devolver 401 en rutas privadas
curl -s -X GET http://localhost:8080/api/private/cliente/solicitudes | jq .

# Token de un Cliente intentando ruta de Admin — debe devolver 403
TOKEN=$(curl -s -X POST http://localhost:8080/api/public/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"andrea.chaves@correo.cr","password":"Chamba2026"}' | jq -r .token)

curl -s -X GET http://localhost:8080/api/private/admin/categorias \
  -H "Authorization: Bearer $TOKEN" | jq .
```

---

## Verificación del build

```bash
# Backend
cd backend && ./gradlew build
# Debe pasar: Checkstyle, ArchUnit, IniciarSesionHandlerTests (7 métodos)

# Frontend
cd frontend && npm run build && npm run lint
# Debe terminar sin errores ni advertencias
```
