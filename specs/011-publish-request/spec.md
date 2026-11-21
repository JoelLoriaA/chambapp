# Especificación de la funcionalidad: CU-01 — Publicar solicitud de servicio

**Rama**: `feature/CU-01-publish-request`

**Creada**: 2026-11-20

**Estado**: Borrador

**Issue**: [#11](https://github.com/JoelLoriaA/chambapp-if6100/issues/11)

**Fuentes**: [CU-01](../../docs/03-casos-de-uso/CU-01-publicar-solicitud-de-servicio.md) · [RF-01](../../docs/02-requerimientos/funcionales/RF-01-publicar-solicitud-de-servicio.md) · [RF-04](../../docs/02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md) · [escenarios](../../docs/04-pruebas/CU-01-publicar-solicitud-de-servicio.feature) · decisiones del issue #34 (puntos 4a y 4b y pago solo en efectivo)

## Alcance

**Incluye** (versión sin tarjeta):

- Mostrar al Cliente las categorías activas y, al elegir una, su rango de tarifa estimada (RF-04).
- Elegir la ubicación de un catálogo de provincias y cantones de Costa Rica (decisión 4a), más el detalle de la dirección. **Este caso de uso crea el catálogo; CU-02 lo reutiliza** para la zona de cobertura del Prestador.
- Publicar la solicitud con pago en efectivo: el flujo de CU-01 FA-04, que en esta versión es el camino normal.
- FA-01 (falta un dato obligatorio), FA-02 (cambio de categoría) y FA-03 (cancelar antes de confirmar).
- Ver las solicitudes propias y **cancelar una solicitud mientras esté pendiente** (decisión 4b).

**No incluye**:

- El pago con tarjeta, la reserva de la tarifa máxima, el flujo principal con tarjeta y FA-05 (reserva rechazada). Llegan con CU-16. Por eso FA-01c (falta el método de pago) tampoco aplica en esta versión: el único método es efectivo.
- Que los prestadores vean la solicitud y la ubicación enmascarada (CU-03, RS-02) y cualquier notificación.
- El perfil de cliente de CU-08: la solicitud se asocia a la cuenta con rol Cliente de CU-09.
- Modificar una solicitud ya publicada.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Publicar una solicitud pagando en efectivo (Prioridad: P1)

La Cliente abre la opción de publicar una solicitud, elige una categoría y ve su rango de tarifa estimada, elige provincia y cantón, escribe el detalle de la dirección y una descripción, y confirma. La solicitud queda en estado "Pendiente", con pago en efectivo y sin reserva, y la Cliente ve la confirmación con el número de solicitud y el rango.

**Por qué esta prioridad**: es la razón de ser del caso de uso; sin ella los prestadores no tienen trabajo que responder.

**Prueba independiente**: con una cuenta de Cliente, publicar una solicitud de "Flete" en Turrialba y comprobar que queda pendiente y asociada a la cuenta.

**Escenarios de aceptación**:

1. **Dado** que existen las tres categorías iniciales, **cuando** Andrea abre la opción de publicar, **entonces** ve "Limpieza de tanque séptico", "Flete" y "Reparación de urgencia" (solo las activas).
2. **Dado** que Andrea eligió "Flete", **cuando** el sistema muestra la tarifa, **entonces** ve el rango "₡25 000 a ₡50 000" en menos de 3 segundos, igual a la tarifa mínima y máxima vigentes de la categoría.
3. **Dado** que Andrea eligió "Flete", el cantón Turrialba de la provincia Cartago, escribió el detalle "Turrialba centro" y la descripción "Traslado de un sofá y una refrigeradora", **cuando** confirma, **entonces** el sistema registra la solicitud en estado "Pendiente" con pago en efectivo, asociada a la cuenta de Andrea, sin solicitar ninguna reserva, y le muestra un número de solicitud (por ejemplo SOL-0245), el estado "Pendiente" y el rango "₡25 000 a ₡50 000".
4. **Dado** que la solicitud se publicó, **cuando** la tarifa de la categoría cambia después, **entonces** la solicitud conserva el rango que Andrea vio al publicar.

---

### Historia de usuario 2 — Completar los datos obligatorios (Prioridad: P1)

Si falta la categoría, la ubicación (cantón o detalle de la dirección) o la descripción, o un texto excede su límite, el sistema no permite confirmar, informa cuál dato corregir y no registra nada (FA-01).

**Por qué esta prioridad**: evita solicitudes que ningún prestador podría atender.

**Prueba independiente**: intentar confirmar con cada dato faltante y comprobar el aviso y que no se creó ninguna solicitud.

**Escenarios de aceptación**:

1. **Dado** que Andrea indicó ubicación y descripción pero no eligió categoría, **cuando** confirma, **entonces** no se registra la solicitud y se informa que falta la categoría.
2. **Dado** que Andrea eligió "Flete" pero no eligió el cantón, **cuando** confirma, **entonces** no se registra la solicitud y se informa que falta la ubicación.
3. **Dado** que Andrea no escribió el detalle de la dirección, **cuando** confirma, **entonces** no se registra la solicitud y se informa que falta el detalle de la dirección.
4. **Dado** que Andrea eligió categoría, cantón y detalle pero dejó vacía la descripción (o solo escribió espacios), **cuando** confirma, **entonces** no se registra la solicitud y se informa que falta la descripción.
5. **Dado** que el detalle de la dirección tiene más de 200 caracteres o la descripción más de 500, **cuando** confirma, **entonces** no se registra la solicitud y se informa cuál texto excede su límite.
6. **Dado** que la categoría elegida dejó de estar activa o no existe, **cuando** Andrea confirma, **entonces** no se registra la solicitud y se informa que la categoría no está disponible.
7. **Dado** que el cantón no pertenece al catálogo, **cuando** confirma, **entonces** no se registra la solicitud y se informa que la ubicación no es válida.
8. **Dado** que se informó un dato faltante, **cuando** Andrea lo completa y confirma, **entonces** la solicitud se registra.

---

### Historia de usuario 3 — Cambiar de categoría o descartar antes de confirmar (Prioridad: P2)

Antes de confirmar, la Cliente puede cambiar la categoría y ver el rango de la nueva (FA-02), o cancelar y descartar todo (FA-03).

**Por qué esta prioridad**: da control al Cliente, pero no cambia lo que se registra.

**Prueba independiente**: cambiar de "Flete" a "Limpieza de tanque séptico" y comprobar el rango; cancelar y comprobar que no hay solicitudes nuevas.

**Escenarios de aceptación**:

1. **Dado** que Andrea eligió "Flete" y ve "₡25 000 a ₡50 000", **cuando** cambia a "Limpieza de tanque séptico", **entonces** en menos de 3 segundos ve "₡60 000 a ₡120 000" y puede continuar con la ubicación.
2. **Dado** que Andrea eligió categoría y ubicación, **cuando** cancela antes de confirmar, **entonces** no se registra ninguna solicitud y lo escrito se descarta.

---

### Historia de usuario 4 — Ver mis solicitudes y cancelar una pendiente (Prioridad: P3)

La Cliente ve la lista de sus solicitudes con número, categoría, ubicación, estado, fecha y rango, y puede cancelar las que estén "Pendientes". Una solicitud cancelada queda en la lista como "Cancelada" y deja de estar disponible para los prestadores (decisión 4b).

**Por qué esta prioridad**: cierra el ciclo de la solicitud mientras no existen los casos de uso de contratación.

**Prueba independiente**: publicar una solicitud, cancelarla y comprobar que aparece como "Cancelada"; intentar cancelarla de nuevo.

**Escenarios de aceptación**:

1. **Dado** que Andrea tiene la solicitud SOL-0245 pendiente, **cuando** abre sus solicitudes, **entonces** la ve con estado "Pendiente" y los demás datos; no ve solicitudes de otras cuentas.
2. **Dado** que SOL-0245 está pendiente, **cuando** Andrea la cancela, **entonces** queda en estado "Cancelada", sigue visible en su lista y deja de estar disponible para los prestadores.
3. **Dado** que SOL-0245 ya está cancelada, **cuando** Andrea intenta cancelarla otra vez, **entonces** el sistema informa que solo se puede cancelar una solicitud pendiente y no cambia nada.
4. **Dado** que una solicitud pertenece a otra Cliente, **cuando** Andrea intenta cancelarla, **entonces** el sistema informa que la solicitud no existe y no cambia nada.

---

### Casos límite

- Una persona sin sesión, o con otro rol (Prestador o Administrador), intenta publicar, ver o cancelar solicitudes, o consultar las categorías activas del Cliente: se le niega el acceso. Solo el catálogo de ubicaciones es público.
- Si no existe ninguna categoría activa (precondición de CU-01), la Cliente no puede publicar y ve un aviso.
- Dos publicaciones simultáneas de la misma Cliente: ambas se registran con números distintos.
- Descripción vacía o de solo espacios: no es válida; se informa que falta la descripción.
- Detalle de la dirección o descripción de exactamente el máximo (200 y 500 caracteres): válidos; con un carácter más, no.
- Texto con espacios al inicio o al final: se guarda sin ellos.
- La tarifa de la categoría cambia entre que la Cliente elige y confirma: se guarda el rango vigente al confirmar, que es el que se le muestra en la confirmación.
- Un cantón repetido en dos provincias no existe en el catálogo oficial; el cantón se identifica junto con su provincia.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: El sistema DEBE mostrar al Cliente solo las categorías activas, con su nombre y rango de tarifa estimada.
- **FR-002**: El sistema DEBE mostrar el rango de la categoría elegida en menos de 3 segundos y coincidir con la tarifa mínima y máxima vigentes (RF-04).
- **FR-003**: El sistema DEBE ofrecer la ubicación como un catálogo de las provincias de Costa Rica con sus cantones, y el Cliente DEBE elegir un cantón del catálogo.
- **FR-004**: El sistema DEBE pedir el detalle de la dirección como texto libre obligatorio, de máximo 200 caracteres, sin espacios al inicio ni al final.
- **FR-005**: El sistema DEBE pedir la descripción del problema o de la carga como texto obligatorio, de máximo 500 caracteres, sin espacios al inicio ni al final; una descripción vacía o solo de espacios cuenta como faltante.
- **FR-006**: El sistema DEBE registrar el pago como efectivo, sin solicitar ninguna reserva, y no ofrecer otro método en esta versión.
- **FR-007**: Al confirmar, el sistema DEBE registrar la solicitud en estado "Pendiente", asociada a la cuenta del Cliente que la publica, con su categoría, cantón, detalle de dirección, descripción y método de pago.
- **FR-008**: El sistema DEBE asignar a cada solicitud un número único y legible con el formato "SOL-" seguido de cuatro cifras (SOL-0001, SOL-0002...).
- **FR-009**: El sistema DEBE guardar con la solicitud el rango de tarifa y el porcentaje de comisión vigentes al publicar, y un cambio posterior en la categoría NO DEBE alterarlos (CU-11, RF-12).
- **FR-010**: El sistema NO DEBE registrar una solicitud si falta la categoría, el cantón, el detalle de la dirección o la descripción, e DEBE informar cuál dato falta.
- **FR-011**: El sistema NO DEBE registrar una solicitud con una categoría inexistente o inactiva, con un cantón que no esté en el catálogo, ni con un detalle de dirección de más de 200 caracteres o una descripción de más de 500, e DEBE informarlo.
- **FR-012**: Todas las reglas de FR-004, FR-005, FR-010 y FR-011 DEBEN aplicarse al confirmar, sin depender de que la pantalla las haya revisado.
- **FR-013**: Tras publicar, el sistema DEBE mostrar al Cliente el número, el estado "Pendiente" y el rango de tarifa estimada.
- **FR-014**: El Cliente DEBE poder cambiar de categoría antes de confirmar y ver el rango de la nueva (FA-02), y cancelar antes de confirmar sin que se registre nada (FA-03).
- **FR-015**: El sistema DEBE permitir al Cliente ver únicamente sus propias solicitudes, con número, categoría, ubicación, estado, fecha y rango, de la más reciente a la más antigua.
- **FR-016**: El sistema DEBE permitir al Cliente cancelar una solicitud propia en estado "Pendiente", que pasa a "Cancelada", se conserva en su lista y deja de estar disponible para los prestadores.
- **FR-017**: El sistema NO DEBE cancelar una solicitud que no esté pendiente, e DEBE informar que solo se puede cancelar una solicitud pendiente; tampoco DEBE revelar si una solicitud ajena existe.
- **FR-018**: Solo una persona con sesión iniciada y rol Cliente DEBE poder publicar, ver y cancelar solicitudes (RF-01, RS-03).
- **FR-019**: El catálogo de provincias y cantones DEBE poder consultarse sin sesión iniciada, porque CU-02 lo reutiliza en el registro del Prestador de Servicio. Es la única parte de esta funcionalidad abierta a personas sin sesión.

### Entidades clave

- **Solicitud de servicio**: pedido de un Cliente. Tiene número, cuenta del Cliente, categoría, cantón, detalle de dirección (obligatorio), descripción (obligatoria), método de pago (efectivo), estado ("Pendiente" o "Cancelada" en esta versión), el rango de tarifa y la comisión vigentes al publicar, y fechas de creación y de última modificación.
- **Provincia** y **Cantón**: catálogo de ubicaciones de Costa Rica; cada cantón pertenece a una provincia.
- **Categoría de servicio**: la mantiene CU-11; esta funcionalidad solo la consulta.
- **Cuenta de Cliente**: cuenta con rol Cliente de CU-09 a la que se asocia la solicitud.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Una Cliente publica una solicitud válida en menos de 2 minutos desde que abre la opción.
- **SC-002**: En el 100 % de las veces, el rango de tarifa se muestra en menos de 3 segundos después de elegir la categoría.
- **SC-003**: En el 100 % de los intentos con datos faltantes o inválidos no se registra ninguna solicitud y se informa cuál dato corregir.
- **SC-004**: Ninguna Cliente ve ni cancela solicitudes de otra cuenta, y ninguna persona sin rol Cliente puede publicar, en las pruebas de acceso.
- **SC-005**: Toda solicitud cancelada deja de estar pendiente de inmediato y no puede volver a cancelarse.
- **SC-006**: Se cumplen sin excepciones los escenarios del CU-01 dentro de este alcance: FA-04 (efectivo, publicación normal), FA-01a, FA-01b, FA-02 y FA-03.

## Supuestos

- La Cliente ya inició sesión (CU-09); hasta que CU-09 esté integrado, solo se prueba de punta a punta con una cuenta de Cliente de demostración.
- La ubicación del CU-01 se descompone en cantón (del catálogo) y detalle de dirección; la zona que verá el Prestador en CU-03 es el cantón, y la dirección exacta queda enmascarada (RS-02, CU-03).
- El catálogo contiene las 7 provincias y todos los cantones oficiales de Costa Rica.
- Las solicitudes canceladas no se borran; se conservan con estado "Cancelada" (eliminación lógica).
- Cancelar una solicitud pendiente no requiere motivo ni confirmación adicional del sistema (la pantalla puede pedir confirmación).
- La cancelación (decisión 4b), el catálogo de ubicaciones (decisión 4a), la descripción obligatoria y los límites de texto no están todavía en el CU-01 ni en su `.feature`; hay que actualizar esos documentos en el mismo PR (principio I de la constitución). Los lineamientos del frontend dicen que la descripción no es obligatoria; se corrigen en el mismo PR.
- Respuestas del equipo: el detalle de la dirección es obligatorio (máximo 200 caracteres) y la descripción es obligatoria (máximo 500).
- Los prestadores y la notificación a ellos corresponden a CU-03; esta funcionalidad solo deja la solicitud en estado "Pendiente".
