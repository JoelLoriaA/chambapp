# Especificación de la funcionalidad: CU-11 — Mantener categorías de servicio (listar y crear)

**Rama**: `feature/CU-11-service-categories`

**Creada**: 2026-11-20

**Estado**: Borrador

**Issue**: [#21](https://github.com/JoelLoriaA/chambapp-if6100/issues/21)

**Fuentes**: [CU-11](../../docs/03-casos-de-uso/CU-11-mantener-categorias-de-servicio.md) · [RF-12](../../docs/02-requerimientos/funcionales/RF-12-mantener-categorias-de-servicio.md) · [escenarios](../../docs/04-pruebas/CU-11-mantener-categorias-de-servicio.feature) · [RS-03](../../docs/02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 2 · decisiones aprobadas por el equipo en la especificación de la investigación (`docs/specs/CU-11-categorias.md`, rama `origin/investigacion/corrida-b-con-contexto`)

## Alcance

**Incluye** (pasos 1 a 7 del flujo principal del CU-11):

- Listar **todas** las categorías de servicio, activas e inactivas, con su estado.
- Crear una categoría nueva, que queda activa.
- FA-03: faltan datos o los valores no son válidos.
- FA-04: el nombre ya pertenece a otra categoría.

**No incluye**:

- FA-01 (modificar), FA-02 (desactivar) y FA-05 (cancelar una modificación o desactivación). Sin desactivar, hoy ninguna categoría puede quedar inactiva desde esta pantalla, pero la lista debe mostrar el estado de las que ya lo estén.
- La disponibilidad de las categorías para publicar solicitudes (CU-01) y registrar perfiles (CU-02): esas pantallas no existen todavía. La categoría nueva queda activa, que es la condición que esos casos usarán.
- El inicio de sesión (CU-09) y la gestión de la sesión.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Ver las categorías con su estado (Prioridad: P1)

La Administradora de la Plataforma abre la opción de mantener categorías de servicio y ve la lista completa de categorías con su nombre, tarifa mínima, tarifa máxima, porcentaje de comisión y estado (activa o inactiva).

**Por qué esta prioridad**: es el punto de entrada del caso de uso y deja ver el catálogo vigente antes de crear algo nuevo; además se puede probar sola.

**Prueba independiente**: con las tres categorías iniciales, abrir la opción y comprobar que aparecen las tres, ordenadas por nombre, con sus valores y estado.

**Escenarios de aceptación**:

1. **Dado** que existen las tres categorías iniciales, **cuando** la Administradora abre la opción de mantener categorías, **entonces** ve las tres con nombre, tarifa mínima, tarifa máxima, porcentaje de comisión y estado "Activa", ordenadas alfabéticamente por nombre.
2. **Dado** que existe una categoría inactiva, **cuando** la Administradora abre la lista, **entonces** esa categoría también aparece, con estado "Inactiva".
3. **Dado** que no existe ninguna categoría, **cuando** la Administradora abre la lista, **entonces** ve la lista vacía y puede crear una categoría.

---

### Historia de usuario 2 — Crear una categoría nueva (Prioridad: P1)

La Administradora selecciona crear una categoría, indica nombre, tarifa mínima, tarifa máxima y porcentaje de comisión, y confirma. La categoría queda registrada como activa y aparece en la lista.

**Por qué esta prioridad**: es el flujo principal del caso de uso y lo que permite ampliar el catálogo de servicios sin intervención técnica.

**Prueba independiente**: crear "Desatoro de cañerías" con tarifa mínima ₡15 000, máxima ₡35 000 y comisión 12 % y comprobar que queda activa y aparece en la lista.

**Escenarios de aceptación**:

1. **Dado** que no existe "Desatoro de cañerías", **cuando** la Administradora la crea con tarifa mínima ₡15 000, tarifa máxima ₡35 000 y comisión 12 % y confirma, **entonces** la categoría queda registrada en estado activo con esos valores y la lista muestra 4 categorías activas.
2. **Dado** que la categoría se creó, **cuando** la Administradora vuelve a ver la lista, **entonces** la nueva categoría aparece en el orden alfabético que le corresponde.

---

### Historia de usuario 3 — Recibir aviso claro cuando los datos no son válidos (Prioridad: P2)

Si faltan datos o los valores no cumplen las reglas, el sistema no guarda la categoría e informa cuál dato es incorrecto, para que la Administradora lo corrija y confirme de nuevo (FA-03).

**Por qué esta prioridad**: protege el catálogo de valores inconsistentes que afectarían la tarifa estimada y la comisión de otros casos de uso.

**Prueba independiente**: intentar crear "Mudanza local" con cada valor inválido y comprobar el mensaje y que el catálogo no cambia.

**Escenarios de aceptación**:

1. **Dado** que la tarifa mínima es ₡40 000 y la máxima ₡30 000, **cuando** la Administradora confirma, **entonces** no se guarda y se informa que la tarifa máxima no puede ser menor que la tarifa mínima.
2. **Dado** que la tarifa mínima es ₡0, **cuando** confirma, **entonces** no se guarda y se informa que la tarifa mínima debe ser mayor que ₡0.
3. **Dado** que la comisión es 120 %, **cuando** confirma, **entonces** no se guarda y se informa que el porcentaje de comisión debe estar entre 0 % y 100 %.
4. **Dado** que falta la tarifa máxima, **cuando** confirma, **entonces** no se guarda y se informa que falta la tarifa máxima.
5. **Dado** que falta el nombre, la tarifa mínima o la comisión, **cuando** confirma, **entonces** no se guarda y se informa cuál dato falta.
6. **Dado** que el nombre tiene 81 caracteres, **cuando** confirma, **entonces** no se guarda y se informa que el nombre no puede tener más de 80 caracteres.
7. **Dado** que la tarifa máxima es ₡35 000,555, **cuando** confirma, **entonces** no se guarda y se informa que las tarifas y el porcentaje de comisión admiten como máximo 2 decimales.
8. **Dado** que se informó un dato incorrecto, **cuando** la Administradora lo corrige y confirma, **entonces** la categoría se guarda si ahora cumple todas las reglas.

---

### Historia de usuario 4 — Evitar nombres de categoría repetidos (Prioridad: P2)

Si el nombre indicado ya pertenece a otra categoría, el sistema no guarda la nueva e informa que el nombre ya está en uso (FA-04).

**Por qué esta prioridad**: evita dos categorías indistinguibles para Clientes y Prestadores.

**Prueba independiente**: intentar crear "Flete" con otros valores y comprobar que "Flete" conserva los suyos.

**Escenarios de aceptación**:

1. **Dado** que existe "Flete", **cuando** la Administradora intenta crear "Flete" con tarifa mínima ₡30 000, máxima ₡60 000 y comisión 10 %, **entonces** no se guarda, se informa que el nombre "Flete" ya está en uso y "Flete" conserva ₡25 000, ₡50 000 y 12 %.
2. **Dado** que existe "Flete", **cuando** intenta crear "flete" o " Flete " (con espacios al inicio o al final), **entonces** también se rechaza como nombre repetido.
3. **Dado** que el nombre pertenece a una categoría inactiva, **cuando** intenta crear una con ese nombre, **entonces** también se rechaza.

---

### Casos límite

- Tarifa máxima igual a la mínima: es válida.
- Comisión de 0 % o de 100 %: son válidas; menor que 0 % o mayor que 100 % no.
- Nombre formado solo por espacios: se trata como nombre faltante.
- Espacios al inicio o al final del nombre: se ignoran al guardar y al comparar.
- Un nombre de exactamente 80 caracteres es válido; uno de 81 no. Una tarifa o comisión con hasta 2 decimales es válida (por ejemplo ₡35 000,50); con 3 o más no.
- Si varios datos son inválidos a la vez, se informa un solo error por intento, en este orden: nombre faltante, tarifa mínima faltante, tarifa máxima faltante, comisión faltante, nombre demasiado largo, decimales en exceso, tarifa mínima menor o igual a ₡0, tarifa máxima menor que la mínima, comisión fuera de rango, nombre repetido.
- Dos personas crean el mismo nombre al mismo tiempo: solo una categoría queda guardada; la otra recibe un error genérico.
- Un usuario que no es Administrador de la Plataforma (o no tiene sesión) intenta ver o crear categorías: se le niega el acceso y el catálogo no cambia.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: El sistema DEBE mostrar al Administrador de la Plataforma todas las categorías, activas e inactivas, con nombre, tarifa mínima, tarifa máxima, porcentaje de comisión y estado.
- **FR-002**: El sistema DEBE ordenar la lista alfabéticamente por nombre, de forma ascendente.
- **FR-003**: El sistema DEBE permitir crear una categoría indicando nombre, tarifa mínima, tarifa máxima y porcentaje de comisión.
- **FR-004**: El sistema DEBE registrar la categoría nueva en estado activo y mostrarla en la lista.
- **FR-005**: El sistema NO DEBE guardar una categoría a la que le falte el nombre, la tarifa mínima, la tarifa máxima o el porcentaje de comisión, e DEBE informar cuál dato falta.
- **FR-006**: El sistema NO DEBE guardar una categoría con tarifa mínima menor o igual a ₡0, e DEBE informar que la tarifa mínima debe ser mayor que ₡0.
- **FR-007**: El sistema NO DEBE guardar una categoría con tarifa máxima menor que la mínima, e DEBE informar que la tarifa máxima no puede ser menor que la mínima.
- **FR-008**: El sistema NO DEBE guardar una categoría con porcentaje de comisión menor que 0 % o mayor que 100 %, e DEBE informar que debe estar entre 0 % y 100 %.
- **FR-009**: El sistema NO DEBE guardar una categoría cuyo nombre ya pertenezca a otra categoría, activa o inactiva, e DEBE informar que el nombre ya está en uso. La comparación ignora mayúsculas, minúsculas y espacios al inicio y al final.
- **FR-010**: El sistema DEBE guardar el nombre sin espacios al inicio ni al final.
- **FR-011**: Cuando una validación falla, el sistema DEBE dejar el catálogo sin cambios y conservar lo que la Administradora escribió para que pueda corregirlo.
- **FR-012**: Todas las reglas de validación (FR-005 a FR-009) DEBEN aplicarse al confirmar la creación, sin depender de que la pantalla las haya revisado antes.
- **FR-013**: Solo el Administrador de la Plataforma DEBE poder ver y crear categorías (RS-03, punto 2); cualquier otra persona, o quien no tenga sesión iniciada, queda sin acceso.
- **FR-014**: El sistema DEBE confirmar la creación exitosa devolviendo la categoría creada con todos sus datos, incluido su estado.
- **FR-015**: El sistema NO DEBE guardar una categoría cuyo nombre (sin los espacios al inicio ni al final) tenga más de 80 caracteres, e DEBE informar que el nombre no puede tener más de 80 caracteres.
- **FR-016**: El sistema NO DEBE guardar una categoría cuyas tarifas o porcentaje de comisión tengan más de 2 decimales, e DEBE informar que las tarifas y el porcentaje de comisión admiten como máximo 2 decimales.

### Entidades clave

- **Categoría de servicio**: tipo de servicio que ofrece la plataforma. Tiene nombre único, tarifa mínima, tarifa máxima, porcentaje de comisión y estado (activa o inactiva). Las categorías activas son las que eligen Clientes y Prestadores (CU-01, CU-02); sus tarifas forman el rango de tarifa estimada y su porcentaje se usa para la comisión (CU-07).
- **Administrador de la Plataforma**: persona con sesión iniciada y rol de administración; única que puede ver y crear categorías.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: La Administradora puede crear una categoría válida en menos de 1 minuto desde que abre la opción.
- **SC-002**: En el 100 % de los intentos con datos inválidos o nombre repetido, el catálogo no cambia y se informa cuál dato corregir.
- **SC-003**: Los 9 escenarios del CU-11 dentro de este alcance (flujo principal, FA-03a a FA-03f y FA-04, más la lista) se cumplen sin excepciones.
- **SC-004**: Ninguna persona sin rol de Administrador de la Plataforma logra ver ni crear categorías en las pruebas de acceso.
- **SC-005**: Tras crear una categoría, la lista la muestra de inmediato, sin que la Administradora recargue la página.

## Supuestos

- La Administradora ya inició sesión (CU-09). Hasta que el inicio de sesión esté integrado, la funcionalidad solo se puede probar de punta a punta con una sesión de administrador preparada.
- Las tres categorías iniciales existen en el sistema (precondición del CU-11).
- La moneda de las tarifas es el colón costarricense (₡).
- Las categorías no se eliminan; solo se desactivarán en una funcionalidad posterior (FA-02).
- Las decisiones de la investigación aprobadas por el equipo (validaciones en el sistema y no solo en la pantalla, nombre repetido sin distinguir mayúsculas ni espacios, orden por nombre, respuesta de éxito igual a la de una consulta) se adoptan tal cual.
- La prueba de seguridad de RS-03 (un Cliente recibe acceso denegado) se puede automatizar cuando exista el inicio de sesión.
