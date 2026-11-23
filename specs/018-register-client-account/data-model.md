# Data Model: CU-08 — Registrar cuenta de cliente

**Feature**: `specs/018-register-client-account` | **Branch**: `feature/CU-08-register-client` | **Date**: 2026-11-20

**Spec**: [spec.md](spec.md) · **Plan**: [plan.md](plan.md)

Todo el esquema se aplica solo con Liquibase (principio IV). `hibernate.ddl-auto` es `none`, así que las entidades deben coincidir exactamente con los changesets.

---

## 1. Esquema (`user_accounts`)

La tabla `user_accounts` la diseña CU-09. Por eso existen **dos variantes mutuamente excluyentes**: se elige una según si `feature/CU-09-login` ya está en `main` cuando se integra esta rama (T002 de `tasks.md`).

### Variante A — CU-09 no está en `main`

`backend/src/main/resources/db/changelog/018-01-create-user-accounts-table.sql`

```sql
--liquibase formatted sql

--changeset chambapp:018-01-create-user-accounts-table
CREATE TABLE user_accounts (
    id                    UUID          NOT NULL,
    full_name             VARCHAR(150)  NOT NULL,
    phone                 VARCHAR(20)   NOT NULL,
    email                 VARCHAR(255)  NOT NULL,
    password_hash         VARCHAR(255)  NOT NULL,
    role                  VARCHAR(30)   NOT NULL,
    failed_login_attempts INTEGER       NOT NULL DEFAULT 0,
    blocked               BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at            TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_accounts PRIMARY KEY (id),
    CONSTRAINT uq_user_accounts_email UNIQUE (email),
    CONSTRAINT uq_user_accounts_phone UNIQUE (phone),
    CONSTRAINT ck_user_accounts_role CHECK (role IN ('CLIENT', 'SERVICE_PROVIDER', 'ADMIN')),
    CONSTRAINT ck_user_accounts_attempts CHECK (failed_login_attempts >= 0)
);
--rollback DROP TABLE user_accounts;
```

### Variante B — CU-09 ya está en `main`

`backend/src/main/resources/db/changelog/018-02-add-client-profile-columns.sql`

```sql
--liquibase formatted sql

--changeset paolo1698:018-02
ALTER TABLE user_accounts ADD COLUMN full_name VARCHAR(150);
ALTER TABLE user_accounts ADD COLUMN phone VARCHAR(20);

WITH existing_accounts AS (
    SELECT id, email, ROW_NUMBER() OVER (ORDER BY email) AS account_number
    FROM user_accounts
)
UPDATE user_accounts AS account
SET full_name = CASE account.email
        WHEN 'admin@chambapp.cr' THEN 'Administrador de la Plataforma'
        WHEN 'andrea.chaves@correo.cr' THEN 'Andrea Chaves Rojas'
        WHEN 'jorge.brenes@correo.cr' THEN 'Jorge Brenes'
        ELSE 'Cuenta existente'
    END,
    phone = CASE account.email
        WHEN 'admin@chambapp.cr' THEN '80000000'
        WHEN 'andrea.chaves@correo.cr' THEN '80000002'
        WHEN 'jorge.brenes@correo.cr' THEN '80000003'
        ELSE LPAD((60000000 + existing_accounts.account_number)::TEXT, 8, '0')
    END
FROM existing_accounts
WHERE account.id = existing_accounts.id;

ALTER TABLE user_accounts ALTER COLUMN full_name SET NOT NULL;
ALTER TABLE user_accounts ALTER COLUMN phone     SET NOT NULL;

ALTER TABLE user_accounts ADD CONSTRAINT uq_user_accounts_phone UNIQUE (phone);
--rollback ALTER TABLE user_accounts DROP CONSTRAINT uq_user_accounts_phone;
--rollback ALTER TABLE user_accounts DROP COLUMN phone;
--rollback ALTER TABLE user_accounts DROP COLUMN full_name;
```

**Registro en `db.changelog-master.xml`** (solo la variante elegida):

```xml
<changeSet id="018-01-create-user-accounts-table" author="chambapp">
    <sqlFile path="db/changelog/018-01-create-user-accounts-table.sql"
             relativeToChangelogFile="false" splitStatements="true" endDelimiter=";"/>
</changeSet>
<!-- o -->
<changeSet id="018-02" author="paolo1698">
    <sqlFile path="db/changelog/018-02-add-client-profile-columns.sql"
             relativeToChangelogFile="false" splitStatements="true" endDelimiter=";"/>
</changeSet>
```

### Columnas (comunes a ambas variantes)

| Columna | Tipo | Nulo | Origen | Nota |
|---------|------|------|--------|------|
| `id` | `UUID` | no | PK `pk_user_accounts` | se genera en la entidad |
| `full_name` | `VARCHAR(150)` | no | CU-08 | capacidad máxima (Decisión 5) |
| `phone` | `VARCHAR(20)` | no | CU-08 | único (`uq_user_accounts_phone`, RF-009) |
| `email` | `VARCHAR(255)` | no | CU-09 | único (`uq_user_accounts_email`), se normaliza a minúsculas |
| `password_hash` | `VARCHAR(255)` | no | CU-09 | BCrypt (RS-03 punto 5) |
| `role` | `VARCHAR(30)` | no | CU-09 | CU-08 siempre escribe `'CLIENT'` |
| `failed_login_attempts` | `INTEGER` | no | CU-09 | solo lo escribe CU-09 |
| `blocked` | `BOOLEAN` | no | CU-09 | solo lo escribe CU-09 |
| `created_at` | `TIMESTAMP` | no | CU-09 | solo lo escribe CU-09 |

---

## 2. Entidades

### `UserRole` (enum, `persistence.model`)

```java
public enum UserRole {
    CLIENT,
    SERVICE_PROVIDER,
    ADMIN
}
```

CU-09 lo define; si no existe en `main`, se crea aquí con estos tres valores (el `CHECK` de la tabla los exige).

### `UserAccountEntity` (`persistence.model`)

```java
@Entity
@Table(name = "user_accounts")
public class UserAccountEntity {

    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private UserRole role;

    // ... campos de CU-09 (failed_login_attempts, blocked, created_at) si existen ...

    protected UserAccountEntity() {
        // requerido por JPA
    }

    public UserAccountEntity(String fullName, String phone, String email, String passwordHash) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = UserRole.CLIENT;
    }

    public UUID getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public UserRole getRole() { return role; }
}
```

- El constructor público recibe el **hash**, nunca la contraseña en texto plano: el hashing ocurre en el handler.
- `role` se fija en `CLIENT` dentro del constructor: CU-08 solo registra Clientes (CU-02 registra Prestadores).
- La entidad no sale del handler; el `Result` solo lleva primitivos (principio II).

### `UserAccountRepository` (`persistence.repositories`)

```java
public interface UserAccountRepository extends JpaRepository<UserAccountEntity, UUID> {

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    Optional<UserAccountEntity> findByEmail(String email); // CU-09
}
```

- `existsByEmail` / `existsByPhone` son de CU-08.
- `findByEmail` es de CU-09; si no existe en `main`, no se agrega aquí (fuera de alcance).

---

## 3. Contrato del caso de uso

### `RegisterClientAccountHandler` (`handlers.commands.accounts`)

```java
public interface RegisterClientAccountHandler {

    Result handle(Command command);

    record Command(String fullName, String phone, String email, String password) {
    }

    sealed interface Result {

        record Registered(UUID id, String fullName, String phone, String email) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record InvalidEmailFormat() implements Result {
        }

        record InvalidPhoneFormat() implements Result {
        }

        record InvalidPasswordFormat() implements Result {
        }

        record EmailAlreadyInUse() implements Result {
        }

        record PhoneAlreadyInUse() implements Result {
        }
    }
}
```

- `Command` lleva la contraseña **en texto plano** (llega desde el DTO); el handler la hashea y no la devuelve.
- `Registered` no incluye la contraseña ni el hash (RS-03 punto 5).
- `MissingField` es un dato del `Result`, no una excepción (constitución, FR-002).
- `EmailAlreadyInUse` provoca además que la UI ofrezca iniciar sesión (FR-005).

### Orden de validación en `RegisterClientAccountHandlerImpl.handle(Command)`

Se aplica en este orden exacto y se devuelve la primera variante que falla. **Nota:** Los campos `fullName`, `phone` y `email` sufren un `trim()` previo a cualquier validación.

| # | Validación | Variante devuelta | FR |
|---|-----------|-------------------|----|
| 1 | `fullName` (trim) nulo o vacío | `MissingField("fullName")` | FR-002 |
| 2 | `phone` (trim) nulo o vacío | `MissingField("phone")` | FR-002 |
| 3 | `email` (trim) nulo o vacío | `MissingField("email")` | FR-002 |
| 4 | `password` nulo o vacío (sin trim) | `MissingField("password")` | FR-002 |
| 5 | contraseña: ≥ 8 caracteres y al menos una letra y un dígito | `InvalidPasswordFormat()` | FR-003 |
| 6 | `phone` (normalizado sin guiones) tiene 8 dígitos | `InvalidPhoneFormat()` | FR-004 (implícito) |
| 7 | `email` cumple regex estándar y ≤ 254 caracteres | `InvalidEmailFormat()` | FR-004 (implícito) |
| 8 | `email` (normalizado a minúsculas) ya existe | `EmailAlreadyInUse()` | FR-004, FR-005 |
| 9 | `phone` (normalizado sin guiones) ya existe | `PhoneAlreadyInUse()` | FR-004, FR-005 |
| 10 | guardar con hash BCrypt y rol `CLIENT` | `Registered(...)` | FR-007, FR-009 |

- La contraseña se valida sin `trim()`: los espacios cuentan para los 8 caracteres.
- El teléfono se normaliza eliminando guiones (ej. `8000-0002` se guarda como `80000002`) antes de validar y guardar.

---

## 4. API

| Atributo | Valor |
|----------|-------|
| Método y ruta | `POST /api/public/auth/register` |
| Autenticación | ninguna (RS-03 punto 1, FR-012) |
| Content-Type | `application/json` |
| Éxito | `201 Created` con `RegisterClientAccountResponse` |
| Faltan campos | `400 Bad Request` con `ErrorResponse` código `1002`, `params[0]` = campo faltante |
| Contraseña inválida | `400 Bad Request` con `ErrorResponse` código `1004` |
| Correo en uso | `400 Bad Request` con `ErrorResponse` código `2003` |
| Teléfono en uso | `400 Bad Request` con `ErrorResponse` código `2004` |
| Error inesperado | el que ya define `GlobalExceptionHandler` |

### `RegisterClientAccountRequest` (`api.request`)

```java
public record RegisterClientAccountRequest(
        String fullName,
        String phone,
        String email,
        String password) {
}
```

Sin anotaciones de validación: todas las validaciones son variantes del `Result` (principio II).

### `RegisterClientAccountResponse` (`api.responses`)

```java
public record RegisterClientAccountResponse(
        UUID id,
        String fullName,
        String phone,
        String email) {
}
```

Nunca incluye `password` ni `passwordHash` (RS-03 punto 5).

### Controlador

```java
@RestController
@RequestMapping("/api/public/auth")
public class RegisterClientAccountController {

    private final RegisterClientAccountHandler handler;

    public RegisterClientAccountController(RegisterClientAccountHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/register")
    public ResponseEntity<Object> register(@RequestBody RegisterClientAccountRequest request) {
        var result = handler.handle(new RegisterClientAccountHandler.Command(
                request.fullName(),
                request.phone(),
                request.email(),
                request.password()));

        return switch (result) {
            case RegisterClientAccountHandler.Result.Registered registered ->
                    ResponseEntity.status(HttpStatus.CREATED)
                            .body(new RegisterClientAccountResponse(
                                    registered.id(),
                                    registered.fullName(),
                                    registered.phone(),
                                    registered.email()));
            case RegisterClientAccountHandler.Result.MissingField missingField ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.CAMPOS_REQUERIDOS, missingField.field());
            case RegisterClientAccountHandler.Result.InvalidEmailFormat ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.FORMATO_CORREO_INVALIDO);
            case RegisterClientAccountHandler.Result.InvalidPhoneFormat ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.FORMATO_TELEFONO_INVALIDO);
            case RegisterClientAccountHandler.Result.InvalidPasswordFormat ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.FORMATO_CONTRASENA_INVALIDO);
            case RegisterClientAccountHandler.Result.EmailAlreadyInUse ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.CORREO_EN_USO);
            case RegisterClientAccountHandler.Result.PhoneAlreadyInUse ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.TELEFONO_EN_USO);
        };
    }

    // ... helper errorResponse(...) construyendo ErrorResponse ...
}
```

El `switch` es exhaustivo sobre la `sealed interface`: si se agrega una variante, no compila hasta atenderla.

---

## 5. Códigos de error (`ErrorCode`)

Se **reutiliza** `CAMPOS_REQUERIDOS(1002)` y se agregan cinco códigos, cada uno en su bloque:

```java
// Validaciones generales 1000 - 1999
ERROR_NO_IDENTIFICADO(1001, "Error no identificado"),
CAMPOS_REQUERIDOS(1002, "Faltan campos obligatorios"),
ERROR_DESCONOCIDO(1003, "Error desconocido"),
FORMATO_CONTRASENA_INVALIDO(1004,
        "La contraseña debe tener al menos 8 caracteres e incluir al menos una letra y un número"),
FORMATO_TELEFONO_INVALIDO(1005,
        "El número de teléfono debe tener 8 dígitos"),
FORMATO_CORREO_INVALIDO(1006,
        "El correo electrónico no tiene un formato válido"),

// Seguridad 2000 - 2999
NO_AUTORIZADO(401, "No autorizado"),
CORREO_EN_USO(2003, "El correo electrónico ya está en uso"),
TELEFONO_EN_USO(2004, "El número de teléfono ya está en uso");
```

| Código | Constante | Mensaje | Usado por |
|--------|-----------|---------|-----------|
| `1002` | `CAMPOS_REQUERIDOS` | "Faltan campos obligatorios" | CU-08 (FA-01), con `params[0]` = campo |
| `1004` | `FORMATO_CONTRASENA_INVALIDO` | formato de contraseña de RS-03 punto 3 | CU-08 (FA-02) |
| `1005` | `FORMATO_TELEFONO_INVALIDO` | "El número de teléfono debe tener 8 dígitos" | CU-08 |
| `1006` | `FORMATO_CORREO_INVALIDO` | "El correo electrónico no tiene un formato válido" | CU-08 |
| `2003` | `CORREO_EN_USO` | "El correo electrónico ya está en uso" | CU-08 (FA-03) |
| `2004` | `TELEFONO_EN_USO` | "El número de teléfono ya está en uso" | CU-08 (FA-03) |

- `2001` y `2002` pertenecen a CU-09; este changeset no los toca.
- Los mensajes van en español y se muestran tal cual (constitución, principio III).

---

## 6. Tipos del frontend (`features/auth/types/auth.types.ts`)

```typescript
export interface RegisterClientAccountRequest {
  fullName: string;
  phone: string;
  email: string;
  password: string;
}

export interface RegisterClientAccountResponse {
  id: string;
  fullName: string;
  phone: string;
  email: string;
}
```

- `id` es `string` porque el JSON trae el UUID como texto.
- No hay tipo de respuesta con contraseña: la contraseña no vuelve del servidor.
- El formulario conserva los valores ingresados cuando el servidor responde FA-01 o FA-03 (FR-011), y los
  limpia al cancelar (FR-010, FA-04).

---

## 7. Trazabilidad

| Requisito | Elemento del modelo |
|-----------|---------------------|
| FR-001, FR-012 | `POST /api/public/auth/register`, sin autenticación |
| FR-002 | `MissingField(field)`, `CAMPOS_REQUERIDOS(1002)` |
| FR-003 | `InvalidPasswordFormat()`, `FORMATO_CONTRASENA_INVALIDO(1004)` |
| FR-004 | `InvalidEmailFormat()`, `InvalidPhoneFormat()`, `EmailAlreadyInUse()`, `PhoneAlreadyInUse()`, `uq_user_accounts_email`, `uq_user_accounts_phone` |
| FR-005 | `EmailAlreadyInUse()` / `PhoneAlreadyInUse()` → respuesta `400` y enlace a iniciar sesión en la UI |
| FR-006 | validaciones dentro de `handle`, no en el cliente |
| FR-007 | constructor de `UserAccountEntity` con `role = CLIENT` |
| FR-008 | `RegisterClientAccountResponse` y confirmación en la UI |
| FR-009 | `password_hash` BCrypt; `Registered` y la respuesta sin contraseña |
| FR-010 | no hay petición al cancelar; el formulario se limpia |
| FR-011 | FA-01/FA-03 mantienen los valores; FA-02 pide nueva contraseña |