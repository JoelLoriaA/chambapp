# Lineamientos de la base de datos

Reglas que el grupo sigue al diseñar y construir la base de datos relacional de ChambApp en el PC3. Este documento complementa los [lineamientos del backend](lineamientos-backend.md) y se alinea con la [arquitectura](arquitectura.md) de ChambApp.

## 1. Gestión del esquema y configuración

**Regla:** el esquema de la base de datos está controlado estrictamente por Liquibase, y el backend tiene prohibido alterar las estructuras automáticamente.

- **Motor:** PostgreSQL 16, levantado localmente con Docker (`docker-compose.yml`).
- **Restricción de Hibernate:** la propiedad `spring.jpa.hibernate.ddl-auto` debe ser siempre `none`.
- **Migraciones:** los cambios se guardan en `backend/src/main/resources/db/changelog/` usando archivos SQL numerados (por ejemplo, `001-crear-tabla-categoria-servicio.sql`) y se registran en `db.changelog-master.xml`.
- **Inmutabilidad:** un *changeset* que ya se aplicó y se subió a la rama principal nunca se edita. Si hay un error, se corrige en un *changeset* nuevo.

## 2. Convenciones de nombres

**Regla:** todos los objetos de la base de datos usan español y `snake_case`.

- **Tablas:** sustantivo en singular (por ejemplo, `categoria_servicio`, `solicitud`, `cuenta`). No se permiten plurales.
- **Columnas:** descriptivas y directas (`tarifa_minima`, `porcentaje_comision`). Las llaves foráneas terminan en `_id` (`cliente_id`).

**Prefijos para restricciones e índices:** toda restricción o índice debe tener un nombre explícito con el siguiente formato:

| Tipo | Prefijo | Formato | Ejemplo |
|------|---------|---------|---------|
| Llave primaria | `pk_` | `pk_<tabla>` | `pk_categoria_servicio` |
| Llave foránea | `fk_` | `fk_<tabla>_<columna>` | `fk_solicitud_cliente_id` |
| Única | `uq_` | `uq_<tabla>_<columna>` | `uq_cuenta_correo` |
| Verificación | `ck_` | `ck_<tabla>_<regla>` | `ck_calificacion_puntaje` |
| Índice | `idx_` | `idx_<tabla>_<columna>` | `idx_solicitud_estado` |

## 3. Tipos de datos y estructuras base

**Regla:** usar los tipos de datos exactos de PostgreSQL para evitar errores de precisión, de zonas horarias y de identificadores predecibles.

- **Llaves primarias:** tipo `UUID`, delegando la generación a la base de datos con `DEFAULT gen_random_uuid()`.
- **Cifras monetarias:** tipo `NUMERIC(12, 2)` para cualquier monto en colones (tarifas, reservas, liquidaciones).
- **Porcentajes:** tipo `NUMERIC(5, 2)` (por ejemplo, la comisión de la plataforma).
- **Fechas y auditoría:** tipo `TIMESTAMPTZ` (fecha y hora con zona horaria). Las tablas transaccionales (`solicitud`, `servicio`, `pago`, `calificacion`) llevan `creado_en` y `actualizado_en` con `DEFAULT CURRENT_TIMESTAMP`. Como este valor solo se llena al insertar, el backend es responsable de actualizar `actualizado_en` usando `@UpdateTimestamp` en la entidad.
- **Estados:** se guardan como texto (`VARCHAR(30)`) con el mismo nombre del `enum` del backend, que los guarda con `@Enumerated(EnumType.STRING)`, y con una restricción `CHECK` que limita los valores permitidos.
- **Eliminación lógica:** las tablas que se desactivan en lugar de borrarse físicamente (por ejemplo, `categoria_servicio` en el CU-11, FA-02) usan una columna `activa BOOLEAN NOT NULL DEFAULT TRUE`.
- **Datos sensibles (RS-03):** la contraseña de la cuenta se guarda únicamente como un *hash* (BCrypt). Los datos de la tarjeta nunca se guardan en la base de datos; solo se guarda la referencia que devuelve el procesador de pagos.

**Ejemplo 1 (tabla de configuración, CU-11):** es la migración `001` que ya está en el repositorio.

```sql
CREATE TABLE categoria_servicio (
    id                  UUID           NOT NULL DEFAULT gen_random_uuid(),
    nombre              VARCHAR(80)    NOT NULL,
    tarifa_minima       NUMERIC(12, 2) NOT NULL,
    tarifa_maxima       NUMERIC(12, 2) NOT NULL,
    porcentaje_comision NUMERIC(5, 2)  NOT NULL,
    activa              BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_categoria_servicio PRIMARY KEY (id),
    CONSTRAINT uq_categoria_servicio_nombre UNIQUE (nombre),
    CONSTRAINT ck_categoria_servicio_tarifa_minima CHECK (tarifa_minima > 0),
    CONSTRAINT ck_categoria_servicio_rango_tarifa CHECK (tarifa_maxima >= tarifa_minima),
    CONSTRAINT ck_categoria_servicio_porcentaje_comision CHECK (porcentaje_comision BETWEEN 0 AND 100)
);
```

**Ejemplo 2 (tabla transaccional, CU-04 y CU-05):** el servicio nace cuando el Cliente contrata a un prestador (CU-04) y su estado cambia en cada etapa (CU-05). Los estados son los que define el [RF-06](../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md). Las columnas están resumidas para mostrar las reglas.

```sql
CREATE TABLE servicio (
    id             UUID           NOT NULL DEFAULT gen_random_uuid(),
    solicitud_id   UUID           NOT NULL,
    prestador_id   UUID           NOT NULL,
    tarifa_final   NUMERIC(12, 2) NOT NULL,
    estado         VARCHAR(30)    NOT NULL,
    creado_en      TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_servicio PRIMARY KEY (id),
    CONSTRAINT fk_servicio_solicitud_id FOREIGN KEY (solicitud_id) REFERENCES solicitud (id),
    CONSTRAINT fk_servicio_prestador_id FOREIGN KEY (prestador_id) REFERENCES prestador (id),
    CONSTRAINT uq_servicio_solicitud_id UNIQUE (solicitud_id),
    CONSTRAINT ck_servicio_tarifa_final CHECK (tarifa_final > 0),
    CONSTRAINT ck_servicio_estado CHECK (estado IN ('CONFIRMADO', 'EN_CAMINO', 'EN_EJECUCION', 'COMPLETADO', 'CANCELADO'))
);
```

`uq_servicio_solicitud_id` asegura que una solicitud se contrata una sola vez (CU-04).

## 4. Reglas de negocio protegidas en la base de datos

**Regla:** la base de datos protege la integridad estructural y las reglas que dependen únicamente de la propia fila o tabla, usando restricciones `CHECK` o `UNIQUE`.

| Regla protegida | Restricción | Caso de uso o RF |
|-----------------|-------------|------------------|
| Nombre de categoría único | `uq_categoria_servicio_nombre` | CU-11, FA-04 |
| Rango de tarifas válido (máxima ≥ mínima) | `ck_categoria_servicio_rango_tarifa` | RF-12, CU-11 |
| Porcentaje de comisión entre 0 y 100 | `ck_categoria_servicio_porcentaje_comision` | RF-12, CU-11 |
| Correo electrónico único | `uq_cuenta_correo` | CU-08, FA-03 |
| Identificación única del prestador | `uq_prestador_identificacion` | CU-02 |
| Una solicitud se contrata una sola vez | `uq_servicio_solicitud_id` | CU-04 |
| Estados válidos del servicio | `ck_servicio_estado` | RF-06, CU-05 |
| Puntaje de calificación entre 1 y 5 | `ck_calificacion_puntaje` | CU-06 |

**Índices:** se nombran según la convención y se justifican por el acceso a datos de un caso de uso. Por ejemplo, `idx_solicitud_estado` se justifica porque en el CU-03 el prestador consulta con frecuencia las solicitudes en estado pendiente.

## 5. Reglas de negocio delegadas al backend

**Regla:** toda validación dinámica, límite acumulativo o regla que dependa de cruzar varias tablas se delega al backend (capa de *handlers*). No se usan *triggers* ni procedimientos almacenados para la lógica de negocio.

Ejemplos de lo que **no** se protege en la base de datos:

- **Tarifa propuesta dentro del rango (RF-15, CU-03):** que la tarifa propuesta por un prestador no sea menor que la `tarifa_minima` ni mayor que la `tarifa_maxima` de su categoría no se valida en la base de datos. La tabla `respuesta` solo guarda el monto. `ResponderSolicitudHandlerImpl` consulta la categoría, compara el rango y, si no se cumple, devuelve la variante `Result.TarifaFueraDeRango`.
- **Límite de saldo pendiente (RF-03, RF-14):** un prestador cuyo saldo pendiente supera ₡30 000 no recibe solicitudes con pago en efectivo. Calcular ese saldo exige sumar comisiones y liquidaciones de varias tablas, así que es una validación del *handler*.
