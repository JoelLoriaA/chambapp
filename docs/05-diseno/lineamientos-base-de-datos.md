# Lineamientos de la base de datos

Reglas que el equipo sigue al diseñar y construir la base de datos relacional de ChambApp en el PC3. Este documento complementa los [lineamientos de backend](lineamientos-backend.md) y está alineado con la [arquitectura](arquitectura.md) del sistema. Las tablas descritas aquí se representan en el [modelo entidad-relación](diagramas/modelo-er.mmd) (`modelo-er.png`).

## 1. Gestión del esquema y configuración

**Regla:** el esquema de la base de datos está estrictamente controlado por Liquibase, y el backend tiene prohibido alterar estructuras por su cuenta.

- **Motor:** PostgreSQL 16, ejecutado localmente mediante Docker (`docker-compose.yml`).
- **Restricción de Hibernate:** la propiedad `spring.jpa.hibernate.ddl-auto` se configura en `validate`. Esto asegura que Hibernate valide que las entidades JPA coincidan exactamente con el esquema aplicado por Liquibase, fallando el arranque si existe discrepancia.
- **Migraciones:** los cambios se almacenan en `backend/src/main/resources/db/changelog/` como archivos SQL numerados (por ejemplo, `011-01-create-locations-tables.sql`) y se registran en `db.changelog-master.xml`.
- **Inmutabilidad:** un *changeset* que ya ha sido aplicado y fusionado en la rama principal nunca se edita. Si contiene un error o requiere un cambio, se corrige mediante un nuevo *changeset*.

## 2. Convenciones de nombres

**Regla:** todos los objetos de la base de datos se nombran en inglés y en `snake_case`.

- **Tablas:** sustantivo en plural (por ejemplo, `service_categories`, `service_requests`, `user_accounts`). No se permiten nombres en singular.
- **Columnas:** nombres descriptivos y directos (`min_fee`, `commission_percentage`, `address_detail`, `full_name`, `phone`). Las claves foráneas terminan en `_id` (`client_id`, `canton_id`, `profile_id`).

**Prefijos para restricciones e índices:** toda restricción o índice debe tener un nombre explícito con el siguiente formato:

| Tipo | Prefijo | Formato | Ejemplo |
|------|---------|---------|---------|
| Primary key | `pk_` | `pk_<table>` | `pk_service_categories` |
| Foreign key | `fk_` | `fk_<table>_<column>` | `fk_service_requests_client_id` |
| Unique | `uq_` | `uq_<table>_<column(s)>` | `uq_user_accounts_email` |
| Check | `ck_` | `ck_<table>_<rule>` | `ck_commissions_amount` |
| Index | `idx_` | `idx_<table>_<column(s)>` | `idx_service_requests_status` |

## 3. Tipos de datos y estructuras base

**Regla:** utilizar los tipos de datos exactos de PostgreSQL para evitar problemas de precisión numérica, inconsistencias de zona horaria e identificadores secuenciales predecibles.

- **Claves primarias:** tipo `UUID`, delegando su generación a la base de datos con `DEFAULT gen_random_uuid()`.
- **Montos monetarios:** tipo `NUMERIC(12, 2)` para cualquier cifra en colones (tarifas, comisiones).
- **Porcentajes:** tipo `NUMERIC(5, 2)` (por ejemplo, el porcentaje de comisión de la plataforma).
- **Fechas y auditoría:** tipo `TIMESTAMPTZ` (fecha y hora con zona horaria). Las tablas transaccionales y de catálogo llevan `created_at` y `updated_at` con `DEFAULT NOW()` o `DEFAULT CURRENT_TIMESTAMP`. Dado que dicho valor se establece en la inserción, el backend es responsable de actualizar `updated_at` mediante `@UpdateTimestamp` en la entidad correspondiente (salvo tablas iniciales como `service_categories` donde los changesets `001` y `003` no incluyeron columnas de auditoría).
- **Estados:** se almacenan como texto (`VARCHAR(20)` o `VARCHAR(30)`) con el mismo identificador del `enum` de Java en el backend, persistidos mediante `@Enumerated(EnumType.STRING)`, acompañados de una restricción `CHECK` que restringe los valores permitidos.
- **Borrado lógico:** las tablas que admiten desactivación en lugar de borrado físico (por ejemplo, `service_categories` en CU-11, FA-02, y la futura `client_payment_cards` en CU-16, FA-02) emplean una columna `active BOOLEAN NOT NULL DEFAULT TRUE`.
- **Datos sensibles (RS-03):** la contraseña de una cuenta se almacena exclusivamente como un hash criptográfico (BCrypt). Los datos completos de tarjetas de pago nunca se almacenan en la base de datos; solo se conservará la referencia del procesador, la marca y los últimos cuatro dígitos.

**Ejemplo 1 (tabla de catálogo, CU-11):** `service_categories`, creada en la migración `001` y renombrada bajo las convenciones actuales en la migración `003` (sin timestamps de auditoría).

```sql
CREATE TABLE service_categories (
    id                    UUID           NOT NULL DEFAULT gen_random_uuid(),
    name                  VARCHAR(80)    NOT NULL,
    min_fee               NUMERIC(12, 2) NOT NULL,
    max_fee               NUMERIC(12, 2) NOT NULL,
    commission_percentage NUMERIC(5, 2)  NOT NULL,
    active                BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_service_categories PRIMARY KEY (id),
    CONSTRAINT uq_service_categories_name UNIQUE (name),
    CONSTRAINT ck_service_categories_min_fee CHECK (min_fee > 0),
    CONSTRAINT ck_service_categories_fee_range CHECK (max_fee >= min_fee),
    CONSTRAINT ck_service_categories_commission_percentage CHECK (commission_percentage BETWEEN 0 AND 100)
);
```

**Ejemplo 2 (tabla transaccional, CU-04 y CU-05):** el servicio nace cuando el Cliente contrata una oferta de un prestador (CU-04) y su estado progresa a través de cada etapa operativa (CU-05), según lo definido en [RF-06](../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md). En el esquema actual (changeset `014-02`), `final_fee` es `NOT NULL` con restricción `final_fee > 0` (nota: la fila 9 del issue #49 para hacerla nullable cuando un servicio se cancela está pendiente de aplicación). Nótese además que `provider_id` referencia directamente a `user_accounts(id)`.

```sql
CREATE TABLE services (
    id           UUID           NOT NULL DEFAULT gen_random_uuid(),
    request_id   UUID           NOT NULL,
    client_id    UUID           NOT NULL,
    provider_id  UUID           NOT NULL,
    final_fee    NUMERIC(12, 2) NOT NULL,
    status       VARCHAR(20)    NOT NULL,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_services PRIMARY KEY (id),
    CONSTRAINT uq_services_request_id UNIQUE (request_id),
    CONSTRAINT fk_services_request_id FOREIGN KEY (request_id) REFERENCES service_requests (id),
    CONSTRAINT fk_services_client_id FOREIGN KEY (client_id) REFERENCES user_accounts (id),
    CONSTRAINT fk_services_provider_id FOREIGN KEY (provider_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_services_status CHECK (status IN ('CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_services_final_fee CHECK (final_fee > 0)
);
```

La restricción `uq_services_request_id` garantiza que una misma solicitud solo pueda contratarse una única vez (CU-04).

## 4. Reglas de negocio protegidas en la base de datos

**Regla:** la base de datos asegura la integridad referencial y las reglas de validación que dependen exclusivamente de la propia fila o tabla mediante restricciones `CHECK`, `UNIQUE` o `FOREIGN KEY`.

| Regla protegida | Restricción | Caso de uso o RF |
|-----------------|-------------|------------------|
| Nombre de categoría único | `uq_service_categories_name` | CU-11, FA-04 |
| Rango de tarifas de categoría válido (`max_fee >= min_fee`) | `ck_service_categories_fee_range` | RF-12, CU-11 |
| Porcentaje de comisión entre 0 y 100 | `ck_service_categories_commission_percentage` | RF-12, CU-11 |
| Correo electrónico único de cuenta | `uq_user_accounts_email` | CU-08, FA-03 |
| Teléfono único de cuenta | `uq_user_accounts_phone` | CU-08 |
| Roles de cuenta válidos | `ck_user_accounts_role` | CU-08, CU-09 |
| Intentos fallidos no negativos | `ck_user_accounts_attempts` | CU-09 |
| Nombre de provincia único | `uq_provinces_name` | CU-01 |
| Nombre de cantón único dentro de su provincia | `uq_cantons_province_id_name` | CU-01 |
| Número de solicitud único | `uq_service_requests_request_number` | CU-01 |
| Método de pago de solicitud válido (`CASH` en núcleo) | `ck_service_requests_payment_method` | CU-01 |
| Estados de solicitud válidos (`PENDING`, `CANCELLED`, `HIRED`) | `ck_service_requests_status` | CU-01, CU-04 |
| Rango de tarifa en solicitud válido | `ck_service_requests_fee_range` | CU-01 |
| Una única respuesta por prestador en una solicitud | `uq_service_request_replies_request_id_provider_id` | CU-03 |
| Tarifa propuesta positiva | `ck_service_request_replies_proposed_fee` | CU-03 |
| Estados de respuesta válidos (`PENDING`, `ACCEPTED`, `DISCARDED`) | `ck_service_request_replies_status` | CU-03, CU-04 |
| Un prestador descarta una solicitud una sola vez | `uq_service_request_dismissals_request_id_provider_id` | CU-03 |
| Una solicitud se contrata una sola vez | `uq_services_request_id` | CU-04 |
| Tarifa final positiva (esquema actual) | `ck_services_final_fee` | CU-04 |
| Estados de servicio válidos | `ck_services_status` | RF-06, CU-05 |
| Un único registro por par servicio-estado destino en historial | `uq_service_status_history_service_id_to_status` | CU-05 |
| Transición válida entre estados distintos | `ck_service_status_history_transition` | CU-05 |
| Identificación única de prestador | `uq_provider_profiles_identification_number` | CU-02 |
| Un único perfil por cuenta de prestador | `uq_provider_profiles_account_id` | CU-02, CU-09 |
| Una categoría asignada una sola vez por perfil | `uq_provider_categories_profile_id_category_id` | CU-02 |
| Un cantón de cobertura asignado una sola vez por perfil | `uq_provider_coverage_cantons_profile_id_canton_id` | CU-02 |
| Una única decisión de verificación por perfil (planificada, brecha 14) | `uq_provider_verification_notifications_profile_id` | CU-10 |
| Un servicio genera como máximo una comisión (planificada) | `uq_commissions_service_id` | RF-14, CU-07 |
| Monto de comisión positivo (planificada) | `ck_commissions_amount` | RF-14 |

**Índices:** se nombran de acuerdo con la convención y se justifican según el patrón de acceso de los casos de uso:
- `idx_cantons_province_id`: acelera el filtrado de cantones por provincia al publicar solicitudes o registrar perfiles (CU-01, CU-02).
- `idx_service_requests_client_id`: acelera la consulta de solicitudes del cliente autenticado (CU-01).
- `idx_service_requests_status`: acelera la búsqueda de solicitudes abiertas y pendientes por parte de prestadores (CU-03).
- `idx_service_request_replies_provider_id`: optimiza la consulta de postulaciones realizadas por un prestador (CU-03).
- `idx_service_request_dismissals_provider_id`: optimiza la consulta de solicitudes descartadas por un prestador para omitirlas de su bandeja de disponibles (CU-03).
- `idx_services_client_id` y `idx_services_provider_id`: optimizan la consulta de servicios activos e historial tanto para clientes como para prestadores (CU-05, CU-12).
- `idx_service_status_history_changed_by`: acelera auditorías de cambios de estado (CU-05).

## 5. Reglas de negocio delegadas al backend

**Regla:** toda validación dinámica, límite acumulativo, verificación con servicios externos o regla que dependa del cruce de múltiples tablas se delega a la capa de aplicación del backend (*handlers*). No se emplean *triggers* ni procedimientos almacenados en la base de datos para la lógica de negocio.

Ejemplos de lógica delegada al backend:

- **Tarifa propuesta dentro del rango de la categoría (RF-15, CU-03):** la tabla `service_request_replies` solo almacena el monto de `proposed_fee`. El caso de uso consulta la categoría de la solicitud, compara contra `min_fee` y `max_fee`, y retorna `Result.FeeOutOfRange` si la regla se incumple.
- **Límite de saldo acumulado pendiente (RF-03, RF-14):** un prestador cuyo saldo pendiente de comisiones supera ₡30 000 queda inhabilitado para recibir solicitudes en efectivo. Calcular este saldo requiere totalizar comisiones no liquidadas entre múltiples registros, por lo que es una validación de servicio en el backend.
- **Motivo de rechazo de verificación no compuesto solo por espacios (CU-10, FA-01):** la base de datos puede exigir presencia de texto, pero la validación de negocio y el flujo de decisión residen en el handler correspondiente.
- **Máquina de estados del servicio (CU-05, CU-15):** el flujo estricto `CONFIRMED -> ON_THE_WAY -> IN_PROGRESS -> COMPLETED`, la restricción de que `COMPLETED` y `CANCELLED` son terminales, y la autorización de quién puede transicionar o cancelar, son responsabilidad del backend. La base de datos únicamente restringe los valores admisibles con `ck_services_status`.

## 6. Modelo entidad-relación del núcleo

El modelo entidad-relación se encuentra definido en [`diagramas/modelo-er.mmd`](diagramas/modelo-er.mmd), y su versión renderizada en [`diagramas/modelo-er.png`](diagramas/modelo-er.png). Reúne tanto las tablas construidas en el núcleo como las tablas planificadas que completan la visión de la plataforma.

![Modelo entidad-relación del núcleo](diagramas/modelo-er.png)

Archivo editable de origen: [`diagramas/modelo-er.mmd`](diagramas/modelo-er.mmd).

### 6.1 Clasificación de tablas: existentes vs. planificadas

Para reflejar con exactitud la evolución del esquema en el repositorio, las tablas se clasifican de la siguiente manera:

#### Tablas existentes en Liquibase (núcleo implementado)

| Tabla | Migración | Definida por | Propósito |
|-------|-----------|--------------|-----------|
| `service_categories` | `001`, `003` | CU-11 | Catálogo de servicios: nombre, rango de tarifas (`min_fee`, `max_fee`), porcentaje de comisión y estado de activación |
| `user_accounts` | `004`, `005`, `018-02` | CU-08, CU-09 | Cuentas del sistema: nombre completo (`full_name`), correo electrónico, teléfono (`phone`), hash BCrypt, rol (`CLIENT`, `SERVICE_PROVIDER`, `ADMIN`) y control de bloqueo por intentos fallidos |
| `provinces` | `011-01` | CU-01 | División territorial primaria de Costa Rica (7 provincias) |
| `cantons` | `011-01` | CU-01 | Cantones vinculados a su provincia para ubicación estandarizada de solicitudes y cobertura |
| `service_requests` | `011-02`, `014-03` | CU-01 | Solicitudes publicadas: categoría, cantón (`canton_id`), detalle de dirección (`address_detail`), descripción, método de pago en efectivo (`CASH`), estado e instantánea de tarifas |
| `service_request_replies` | `014-01` | CU-03, CU-04 | Ofertas/respuestas de los prestadores a una solicitud, con su tarifa propuesta (`proposed_fee`) y estado (`PENDING`, `ACCEPTED`, `DISCARDED`) |
| `service_request_dismissals` | `013-01` | CU-03 | Descarte de solicitudes por parte de prestadores para omitirlas de su bandeja de solicitudes disponibles |
| `services` | `014-02`, `015-01` | CU-04, CU-05 | Servicios formalizados tras la contratación: solicitud, cliente, prestador, tarifa final acordada (`final_fee`) y estado operativo actual |
| `service_status_history` | `015-02` | CU-05 | Registro inmutable de transiciones de estado del servicio, con autor y marca de tiempo |
| `provider_profiles` | `012-01` | CU-02 | Perfil del prestador (relación 1:1 con `user_accounts` vía `account_id`): cédula física de 9 dígitos (`identification_number`), cuenta IBAN de Costa Rica (`bank_account_iban`, mostrada con los últimos 4 dígitos), estado (`PENDING_VERIFICATION`, `ACTIVE`, `REJECTED`) y motivo de rechazo opcional (`rejection_reason`). Las fotos quedaron diferidas (brecha 12); CU-10 agrega el registro de la decisión |
| `provider_categories` | `012-01` | CU-02 | Categorías de servicio en las que atiende el perfil del prestador (relación N:M entre `provider_profiles` y `service_categories` vía `profile_id` y `category_id`) |
| `provider_coverage_cantons` | `012-01` | CU-02 | Cantones donde el prestador brinda cobertura (relación N:M entre `provider_profiles` y `cantons` vía `profile_id` y `canton_id`) |

#### Tablas planificadas (introducidas en futuros casos de uso)

*Nota:* Los nombres definitivos de las tablas y columnas asociadas al perfil del prestador son establecidos por la **spec 012 del CU-02**.

| Tabla | Estado | Introducida por | Propósito |
|-------|--------|-----------------|-----------|
| `provider_verification_notifications` | Planificada (brecha 14, diferida: hoy el prestador ve el resultado en el estado de su perfil) | **CU-10** | Notificación interna en la plataforma con el veredicto de verificación (`APPROVED` o `REJECTED` con motivo), una por perfil de prestador (spec 020) |
| `client_payment_cards` | Planificada | **CU-16** | Tarjetas de pago registradas por clientes: token del procesador, marca y últimos cuatro dígitos (RS-03 pto. 7) con borrado lógico |
| `commissions` | Planificada | **CU-07** / **RF-14** | Registro contable de comisión deducida por servicio completado (retenida o saldo pendiente según método de pago) |

*Nota sobre alcance:* La tabla `settlements` (liquidaciones semanales de ganancias, CU-17) se mantiene fuera del alcance del núcleo, calculándose periódicamente en el backend sobre los registros completados.

### 6.2 Relaciones y cardinalidades

| Origen | Destino | Cardinalidad | Restricción / Mecanismo |
|--------|---------|--------------|-------------------------|
| `provinces` | `cantons` | 1 : 1..N | `fk_cantons_province_id` |
| `cantons` | `service_requests` | 1 : 0..N | `fk_service_requests_canton_id` |
| `user_accounts` | `provider_profiles` | 1 : 0..1 | `fk_provider_profiles_account_id` + `uq_provider_profiles_account_id` |
| `user_accounts` | `provider_profiles` (decididos) | 1 : 0..N | `fk_provider_profiles_decided_by` |
| `provider_profiles` | `provider_categories` | 1 : 0..N | `fk_provider_categories_profile_id` |
| `service_categories` | `provider_categories` | 1 : 0..N | `fk_provider_categories_category_id` |
| `provider_profiles` | `provider_coverage_cantons` | 1 : 0..N | `fk_provider_coverage_cantons_profile_id` |
| `cantons` | `provider_coverage_cantons` | 1 : 0..N | `fk_provider_coverage_cantons_canton_id` |
| `provider_profiles` | `provider_verification_notifications` (planificada) | 1 : 0..1 | `uq_provider_verification_notifications_profile_id` |
| `user_accounts` | `provider_verification_notifications` (enviadas) | 1 : 0..N | `fk_provider_verification_notifications_administrator_id` |
| `user_accounts` | `client_payment_cards` (planificada) | 1 : 0..N | `fk_client_payment_cards_client_id` |
| `service_categories` | `service_requests` | 1 : 0..N | `fk_service_requests_category_id` |
| `user_accounts` | `service_requests` (publicadas como cliente) | 1 : 0..N | `fk_service_requests_client_id` |
| `service_requests` | `service_request_replies` | 1 : 0..N | `fk_service_request_replies_request_id` |
| `user_accounts` | `service_request_replies` (respuestas de prestador) | 1 : 0..N | `fk_service_request_replies_provider_id` |
| `service_requests` | `service_request_dismissals` | 1 : 0..N | `fk_service_request_dismissals_request_id` |
| `user_accounts` | `service_request_dismissals` (descartes de prestador) | 1 : 0..N | `fk_service_request_dismissals_provider_id` |
| `service_requests` | `services` | 1 : 0..1 | `fk_services_request_id` + `uq_services_request_id` |
| `user_accounts` | `services` (como cliente contratante) | 1 : 0..N | `fk_services_client_id` |
| `user_accounts` | `services` (como prestador asignado) | 1 : 0..N | `fk_services_provider_id` |
| `services` | `service_status_history` | 1 : 0..N | `fk_service_status_history_service_id` |
| `user_accounts` | `service_status_history` (autor de cambio) | 1 : 0..N | `fk_service_status_history_changed_by` |
| `services` | `commissions` (planificada) | 1 : 0..1 | `fk_commissions_service_id` + `uq_commissions_service_id` |
| `user_accounts` | `commissions` (planificada) | 1 : 0..N | `fk_commissions_provider_id` |

### 6.3 Estados de las entidades

```text
RequestStatus      : PENDING | CANCELLED | HIRED

ReplyStatus        : PENDING | ACCEPTED | DISCARDED

ServiceStatus      : CONFIRMED -> ON_THE_WAY -> IN_PROGRESS -> COMPLETED
                     (CONFIRMED, ON_THE_WAY o IN_PROGRESS) -> CANCELLED

ProviderStatus     : PENDING_VERIFICATION -> ACTIVE | REJECTED

VerificationResult : APPROVED | REJECTED

UserRole           : CLIENT | SERVICE_PROVIDER | ADMIN

PaymentMethod      : CASH (en el núcleo actual; CARD previsto con CU-16)

CommissionStatus   : WITHHELD (retenida por tarjeta) | PENDING (pendiente en efectivo)
```

La tabla `service_status_history` registra exclusivamente las **transiciones** de estado subsiguientes, no el estado inicial: el momento del estado inicial `CONFIRMED` corresponde a la inserción del registro en `services.created_at`. El historial comienza con el primer cambio producido en CU-05.

### 6.4 Decisiones clave del modelo

1. **Ubicación estandarizada en `service_requests`.** La solicitud almacena `canton_id` (FK a `cantons`) y `address_detail VARCHAR(200)` en lugar de un campo de texto libre no estructurado (resolución de la brecha #45 en changeset `011-02`).
2. **Asignación directa de `provider_id` a `user_accounts`.** En `services`, `service_request_replies` y `service_request_dismissals`, la clave foránea `provider_id` apunta directamente a `user_accounts.id`. La tabla planificada `provider_profiles` modela el perfil profesional complementario (1:1 vía `account_id`) y no actúa como intermediario referencial de las operaciones transaccionales del servicio.
3. **`final_fee` como `NOT NULL` en el esquema actual.** En el changeset `014-02`, `services.final_fee` es obligatorio con `final_fee > 0`. La fila 9 del issue #49 contempla flexibilizar la columna a nullable para servicios cancelados antes de completarse, cambio que se introducirá mediante un changeset posterior.
4. **El nombre completo y el teléfono de contacto están en `user_accounts`, para clientes y prestadores (changeset `018-02`).** La cuenta centraliza los datos de identidad básica y contacto de cada usuario, garantizando la unicidad del correo (`uq_user_accounts_email`) y del teléfono (`uq_user_accounts_phone`).
5. **Independencia de `commissions`.** La comisión se calcula y registra por servicio finalizado. No se implementa una tabla de liquidaciones (`settlements`): la liquidación periódica (CU-17) suma los saldos de comisiones y los servicios completados en el período correspondiente mediante consultas en el backend.

### 6.5 Changesets pendientes de implementación

El modelo entidad-relación del núcleo representa el diseño objetivo. Aquellas estructuras aún no materializadas en la base de datos se aplicarán en sus respectivos casos de uso:

| Cambio pendiente | Tabla | Caso de uso responsable |
|------------------|-------|--------------------------|
| Creación de perfil profesional y cuenta bancaria IBAN | `provider_profiles` | CU-02 / CU-14 (spec 012) |
| Asociación de categorías de servicio del prestador | `provider_categories` | CU-02 (spec 012) |
| Asociación de cantones de cobertura del prestador | `provider_coverage_cantons` | CU-02 (spec 012) |
| Creación de notificaciones de verificación | `provider_verification_notifications` | CU-10 (spec 020) |
| Creación de tarjetas tokenizadas | `client_payment_cards` | CU-16 |
| Flexibilizar `final_fee` a nullable para cancelados | `services` | CU-15 (issue #49, fila 9) |
| Creación de registro de comisiones | `commissions` | CU-07 / RF-14 |
| Incorporación de método con tarjeta (`CARD`) | `service_requests` | CU-16 |
