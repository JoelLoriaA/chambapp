# Data Model: CU-09 — Iniciar sesión

**Date**: 2026-11-20 | **Plan**: [plan.md](plan.md)

---

## Tabla: `user_accounts`

Changeset: `003-crear-tabla-user-accounts.sql`

```sql
CREATE TABLE user_accounts (
    id               UUID           NOT NULL DEFAULT gen_random_uuid(),
    email            VARCHAR(255)   NOT NULL,
    password_hash    VARCHAR(255)   NOT NULL,
    role             VARCHAR(20)    NOT NULL,
    failed_attempts  INT            NOT NULL DEFAULT 0,
    locked_until     TIMESTAMPTZ    NULL,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_user_accounts           PRIMARY KEY (id),
    CONSTRAINT uq_user_accounts_email     UNIQUE (email),
    CONSTRAINT ck_user_accounts_role      CHECK (role IN ('CLIENT', 'SERVICE_PROVIDER', 'ADMIN')),
    CONSTRAINT ck_user_accounts_attempts  CHECK (failed_attempts >= 0)
);
```

| Columna | Tipo | Nulable | Descripción |
|---------|------|---------|-------------|
| `id` | UUID | NOT NULL | PK generada por la BD |
| `email` | VARCHAR(255) | NOT NULL | Correo electrónico único de la cuenta |
| `password_hash` | VARCHAR(255) | NOT NULL | Hash BCrypt de la contraseña (nunca texto plano) |
| `role` | VARCHAR(20) | NOT NULL | Rol de la cuenta: `CLIENT`, `SERVICE_PROVIDER` o `ADMIN` |
| `failed_attempts` | INT | NOT NULL | Contador de intentos fallidos consecutivos; se reinicia a 0 en login exitoso y al expirar el bloqueo |
| `locked_until` | TIMESTAMPTZ | NULL | Marca de tiempo de desbloqueo; NULL = cuenta no bloqueada |
| `created_at` | TIMESTAMPTZ | NOT NULL | Momento de creación de la cuenta |
| `updated_at` | TIMESTAMPTZ | NOT NULL | Momento de la última modificación (gestionado por JPA `@PreUpdate`) |

---

## Datos iniciales: cuenta ADMIN

Changeset: `004-datos-iniciales-admin.sql`

```sql
INSERT INTO user_accounts (email, password_hash, role)
VALUES ('admin@chambapp.cr', '${admin_password_hash}', 'ADMIN');
```

El parámetro `${admin_password_hash}` lo sustituye Liquibase con el valor de `spring.liquibase.parameters.admin_password_hash`, que a su vez lee `ADMIN_PASSWORD_HASH` del entorno. El valor de la variable de entorno es un hash BCrypt de la contraseña real; nunca se almacena ni transmite la contraseña en texto plano.

---

## Enum: `UserRole`

Paquete: `cr.ac.ucr.chambapp.persistence.model`

```java
public enum UserRole {
    CLIENT, SERVICE_PROVIDER, ADMIN;

    public String toAuthority() {
        return switch (this) {
            case CLIENT -> "CLIENTE";
            case SERVICE_PROVIDER -> "PRESTADOR";
            case ADMIN -> "ADMINISTRADOR";
        };
    }
}
```

Convierte el valor almacenado en la BD al string de autoridad que espera `WebSecurityConfig`. Ver D-01 en `research.md`.

---

## Entidad JPA: `UserAccountEntity`

Paquete: `cr.ac.ucr.chambapp.persistence.model`

Campos relevantes para CU-09:

| Campo Java | Columna | Tipo Java |
|-----------|---------|-----------|
| `id` | `id` | `UUID` |
| `email` | `email` | `String` |
| `passwordHash` | `password_hash` | `String` |
| `role` | `role` | `UserRole` (`@Enumerated(EnumType.STRING)`) |
| `failedAttempts` | `failed_attempts` | `int` |
| `lockedUntil` | `locked_until` | `OffsetDateTime` (nullable) |
| `createdAt` | `created_at` | `OffsetDateTime` |
| `updatedAt` | `updated_at` | `OffsetDateTime` |

Métodos de negocio (no setters públicos):

| Método | Qué hace |
|--------|----------|
| `registrarIntentoFallido()` | Incrementa `failedAttempts`. Si llega a 5, fija `lockedUntil = now + 15 min` |
| `reiniciarContador()` | Pone `failedAttempts = 0` y `lockedUntil = null` |
| `estaBloqueada()` | Devuelve `true` si `lockedUntil != null && lockedUntil.isAfter(now())` |
| `bloqueoExpirado()` | Devuelve `true` si `lockedUntil != null && !lockedUntil.isAfter(now())` |
| `minutosRestantesDeBloqueo()` | Calcula los minutos hasta `lockedUntil` (usado en `Result.CuentaBloqueada`) |

Constante: `MAX_INTENTOS_FALLIDOS = 5`, `MINUTOS_BLOQUEO = 15`

---

## Repositorio: `UserAccountRepository`

Paquete: `cr.ac.ucr.chambapp.persistence.repositories`

```java
public interface UserAccountRepository extends JpaRepository<UserAccountEntity, UUID> {
    Optional<UserAccountEntity> findByEmail(String email);
}
```

---

## Interfaz del handler: `IniciarSesionHandler`

Paquete: `cr.ac.ucr.chambapp.handlers.commands.acceso`

```java
public interface IniciarSesionHandler {

    Result handle(Command command);

    record Command(String email, String password) {}

    sealed interface Result {
        record Exitosa(String token) implements Result {}
        record CredencialesInvalidas() implements Result {}
        record CuentaBloqueada(long minutosRestantes) implements Result {}
    }
}
```

Notas de ArchUnit:
- El contrato (`Command`, `Result`) no usa clases de `persistence`. ✓
- `IniciarSesionHandlerImpl` tiene un único método público: `handle`. ✓

---

## Lógica del handler: `IniciarSesionHandlerImpl`

Flujo (ver también `docs/03-casos-de-uso/CU-09-iniciar-sesion.md`):

```
1. findByEmail(email)
   └─ vacío → CredencialesInvalidas

2. bloqueoExpirado() ?
   └─ sí → reiniciarContador(), save

3. estaBloqueada() ?
   └─ sí → CuentaBloqueada(minutosRestantes)

4. passwordEncoder.matches(password, entity.passwordHash) ?
   └─ no → entity.registrarIntentoFallido(), save
              └─ si failedAttempts >= MAX → CuentaBloqueada(MINUTOS_BLOQUEO)
              └─ si no → CredencialesInvalidas

5. entity.reiniciarContador(), save
   buildAuthenticatedUser → jwtProvider.generateToken(user)
   → Exitosa(token)
```

---

## DTO de entrada: `IniciarSesionRequest`

Paquete: `cr.ac.ucr.chambapp.api.request`

```java
public record IniciarSesionRequest(String email, String password) {}
```

Sin Bean Validation anotado (las validaciones son responsabilidad del handler y producen `Result.CredencialesInvalidas`).

---

## DTO de salida: `LoginResponse`

Paquete: `cr.ac.ucr.chambapp.api.responses`

```java
public record LoginResponse(String token) {}
```

---

## Nuevos `ErrorCode`

| Constante | Código | Mensaje |
|-----------|--------|---------|
| `CREDENCIALES_INVALIDAS` | 2001 | `"Correo electrónico o contraseña incorrectos"` |
| `CUENTA_BLOQUEADA` | 2002 | `"Cuenta bloqueada. Puede intentarlo en {0} minutos"` |

El parámetro `{0}` de `CUENTA_BLOQUEADA` se pasa como `params` en `ErrorResponse` para que el frontend pueda construir el mensaje.

---

## Cambios en `application.yml`

```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration: 18000000     # 5 horas en ms (valor por defecto)

spring:
  liquibase:
    parameters:
      admin_password_hash: ${ADMIN_PASSWORD_HASH}
```

---

## Tipos del frontend: `auth.types.ts`

```typescript
export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
}

export type UserRole = 'CLIENTE' | 'PRESTADOR' | 'ADMINISTRADOR';

export interface SessionUser {
  id: string;
  email: string;
  role: UserRole;
  token: string;
}
```

El `SessionUser` se construye decodificando el payload del JWT (sin verificar la firma — la verificación la hace el backend en cada petición privada).
