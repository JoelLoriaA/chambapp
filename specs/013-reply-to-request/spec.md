# Especificación de la funcionalidad: CU-03 — Responder a solicitud disponible

**Rama**: `feature/CU-03-reply-to-request`

**Creada**: 2026-11-21

**Estado**: Borrador

**Issue**: [#13](https://github.com/JoelLoriaA/chambapp-if6100/issues/13)

**Responsable**: Emanuel

**Fuentes**: [CU-03](../../docs/03-casos-de-uso/CU-03-responder-a-solicitud-disponible.md) · [RF-15](../../docs/02-requerimientos/funcionales/RF-15-responder-a-solicitud-de-servicio.md) · [RF-03](../../docs/02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md) · [RF-04](../../docs/02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md) · [RS-02](../../docs/02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md) · [escenarios](../../docs/04-pruebas/CU-03-responder-a-solicitud-disponible.feature) · decisiones del issue #34 y decisiones del grupo para esta rama (ver Supuestos)

## Alcance

**Incluye**:

- Que el Prestador de Servicio vea la lista de solicitudes disponibles: las solicitudes "Pendiente" que no ha respondido ni descartado (regla temporal, ver Supuestos).
- Abrir una solicitud y ver su categoría, la zona aproximada (provincia y cantón), la descripción y el rango de tarifa estimada guardado con la solicitud.
- Responder con una tarifa propuesta (flujo principal), con las validaciones FA-03 (falta la tarifa) y FA-05 (tarifa fuera de rango).
- FA-01: descartar una solicitud; **crea la tabla `service_request_dismissals`**.
- FA-02: informar que la solicitud ya no está disponible; FA-04: mostrar la respuesta ya registrada y no permitir una segunda.
- Que la respuesta quede disponible para el Cliente en la lista de respuestas de CU-04 (se reutiliza `service_request_replies`).
- El aviso de solicitudes nuevas al prestador como lista dentro de la aplicación que se refresca sola, igual que en CU-04 (FR-014).
- Un dato de demostración: una solicitud pendiente sin respuestas para probar sin CU-01 ni CU-02.

**No incluye**:

- Filtrar las solicitudes por categoría, zona de cobertura y estado "Activo" del perfil del prestador: el perfil llega con CU-02 (brecha ligada al issue #45).
- El escenario "Prestador con saldo pendiente mayor a ₡30 000": **diferido**, depende de CU-17, que quedó fuera del núcleo.
- El perfil del prestador (CU-02), su verificación (CU-10) y el perfil del Cliente (CU-08): prestador y Cliente son cuentas de CU-09 identificadas por correo.
- Contratar al prestador, aceptar o descartar respuestas y crear el servicio (CU-04).
- Editar o retirar una respuesta ya enviada, o deshacer un descarte: no están en el CU-03.
- Notificaciones push o por correo (decisión 4e del issue #34).
- El nombre y el teléfono de las partes: seguimiento cuando existan los perfiles (ver CU-04, tarea T034).

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Ver solicitudes disponibles y responder con mi tarifa (Prioridad: P1)

El prestador ve las solicitudes pendientes disponibles, abre una, revisa sus datos y el rango de tarifa, propone su tarifa y la envía. La respuesta queda registrada y la Cliente la ve entre las respuestas de su solicitud.

**Por qué esta prioridad**: es la razón de ser del caso de uso (RF-15) y alimenta a CU-04; sin respuestas la Cliente no puede comparar ni contratar.

**Prueba independiente**: con la solicitud de demostración, iniciar sesión como prestador de demostración, responder con una tarifa dentro del rango y comprobar que la Cliente ve la respuesta.

**Escenarios de aceptación**:

1. **Dado** que SOL-0217 está "Pendiente" y Jorge no la ha respondido ni descartado, **cuando** Jorge abre sus solicitudes disponibles, **entonces** ve SOL-0217 con su categoría, la zona "Cartago", la descripción y el rango "₡20 000 a ₡45 000", sin la dirección exacta ni el teléfono de Andrea.
2. **Dado** que Jorge abrió SOL-0217, **cuando** propone ₡30 000 y envía, **entonces** la respuesta queda registrada con la tarifa ₡30 000 y se le confirma que fue enviada.
3. **Dado** que Jorge respondió, **cuando** Andrea abre las respuestas de SOL-0217, **entonces** ve la respuesta de Jorge con ₡30 000.
4. **Dado** que Jorge respondió, **cuando** se consulta SOL-0217, **entonces** sigue en estado "Pendiente".
5. **Dado** que Jorge respondió a SOL-0217, **cuando** abre sus solicitudes disponibles, **entonces** SOL-0217 ya no aparece en la lista.
6. **Dado** que se publica una solicitud nueva mientras Jorge tiene abierta la lista, **cuando** pasan unos segundos, **entonces** la lista la muestra sin recargar la página.

---

### Historia de usuario 2 — Tarifa faltante o fuera de rango (Prioridad: P1)

El sistema no registra la respuesta si no se indica tarifa (FA-03) o si está fuera del rango guardado con la solicitud (FA-05), e informa el motivo.

**Por qué esta prioridad**: protege la regla de transparencia de tarifa (RF-15, RF-04).

**Prueba independiente**: enviar sin tarifa, con ₡50 000 y con ₡10 000 y comprobar que no se registra nada.

**Escenarios de aceptación**:

1. **Dado** que Jorge abrió SOL-0217, **cuando** envía sin indicar la tarifa, **entonces** no se registra la respuesta y se informa que debe indicar la tarifa que propone.
2. **Dado** que el rango de SOL-0217 es ₡20 000 a ₡45 000, **cuando** Jorge propone ₡50 000, **entonces** no se registra la respuesta y se informa que la tarifa debe estar entre ₡20 000 y ₡45 000.
3. **Dado** el mismo rango, **cuando** Jorge propone ₡10 000, **entonces** se rechaza con el mismo aviso.
4. **Dado** que la categoría cambió su rango después de publicar SOL-0217, **cuando** Jorge propone una tarifa, **entonces** se valida contra el rango guardado en la solicitud, no contra el actual de la categoría.
5. **Dado** el mismo rango, **cuando** Jorge propone exactamente ₡20 000 o exactamente ₡45 000, **entonces** la respuesta se registra.
6. **Dado** que se rechazó una respuesta, **cuando** Andrea consulta las respuestas de SOL-0217, **entonces** no ve ninguna respuesta de Jorge.
7. **Dado** que Jorge propone una tarifa con decimales (por ejemplo ₡30 000,50), **cuando** envía, **entonces** no se registra la respuesta y se informa que la tarifa debe ser un monto entero en colones.
8. **Dado** que Jorge escribe en el campo de tarifa de la pantalla, **cuando** teclea, **entonces** el campo solo acepta dígitos enteros.

---

### Historia de usuario 3 — Solicitud no disponible o ya respondida (Prioridad: P1)

Si la solicitud ya no está pendiente (FA-02) el sistema no permite responderla; si el prestador ya respondió (FA-04) ve su respuesta y no puede enviar otra.

**Por qué esta prioridad**: protege que una solicitud contratada o cancelada no reciba respuestas y que haya una respuesta por prestador (RF-15).

**Prueba independiente**: abrir una solicitud contratada y otra ya respondida y comprobar el comportamiento; enviar dos respuestas a la vez y comprobar que solo queda una.

**Escenarios de aceptación**:

1. **Dado** que Andrea ya contrató a otro prestador en SOL-0217 y Jorge no había respondido, **cuando** Jorge la abre, **entonces** se informa que la solicitud ya no está disponible y no se permite responder.
2. **Dado** que SOL-0217 está "Cancelada", **cuando** Jorge intenta responder, **entonces** se informa que la solicitud ya no está disponible y no se registra nada.
3. **Dado** que Jorge respondió con ₡30 000, **cuando** abre otra vez SOL-0217, **entonces** ve su respuesta de ₡30 000 y no puede enviar otra; la solicitud conserva una única respuesta suya.
4. **Dado** que Jorge ya respondió, **cuando** intenta enviar una segunda respuesta, **entonces** se rechaza y la primera se conserva.
5. **Dado** que la solicitud pasa a "Contratada" justo mientras Jorge envía, **cuando** el sistema registra, **entonces** no queda ninguna respuesta nueva sobre una solicitud ya contratada.
6. **Dado** un identificador de solicitud que no existe, **cuando** Jorge intenta abrirla o responderla, **entonces** se informa que la solicitud no existe.

---

### Historia de usuario 4 — Descartar una solicitud (Prioridad: P2)

El prestador descarta una solicitud que no le interesa y esta deja de aparecer entre sus solicitudes disponibles (FA-01), sin registrar respuesta.

**Por qué esta prioridad**: ordena la lista del prestador; no cambia lo que ve la Cliente.

**Prueba independiente**: descartar SOL-0217 con la cuenta de Jorge y comprobar que desaparece de su lista y de nadie más.

**Escenarios de aceptación**:

1. **Dado** que Jorge revisó SOL-0217, **cuando** la descarta, **entonces** no se registra ninguna respuesta y SOL-0217 deja de aparecer entre sus solicitudes disponibles.
2. **Dado** que Jorge descartó SOL-0217, **cuando** Andrea ve las respuestas de SOL-0217, **entonces** no ve ninguna de Jorge.
3. **Dado** que Jorge descartó SOL-0217, **cuando** otro prestador abre sus solicitudes disponibles, **entonces** SOL-0217 sigue apareciendo para él.
4. **Dado** que Jorge ya respondió a SOL-0217, **cuando** intenta descartarla, **entonces** se rechaza, se informa el motivo y la respuesta se conserva.
5. **Dado** que SOL-0217 ya no está "Pendiente", **cuando** Jorge intenta descartarla, **entonces** se informa que la solicitud ya no está disponible y no se registra el descarte.
6. **Dado** que Jorge ya descartó SOL-0217, **cuando** la descarta otra vez, **entonces** no se duplica el descarte.
7. **Dado** que Jorge descartó SOL-0217, **cuando** intenta responderla (por ejemplo abriéndola por su dirección), **entonces** se informa que la solicitud ya no está disponible y no se registra ninguna respuesta; el descarte es definitivo.

---

### Casos límite

- Una persona sin sesión, o con un rol distinto de Prestador de Servicio, intenta ver solicitudes disponibles, responder o descartar: se le niega el acceso.
- Antes de la contratación (RS-02) el prestador no ve la dirección exacta (`address_detail`), el correo ni el teléfono del Cliente; solo la zona aproximada.
- Dos respuestas del mismo prestador a la vez: solo se registra una.
- La respuesta o el descarte y la contratación a la vez sobre la misma solicitud: se serializan y la segunda operación revalida el estado "Pendiente".
- La tarifa propuesta siempre es la que indica el prestador; no hay tarifa por defecto.
- Una solicitud descartada por un prestador no desaparece para los demás.
- Las respuestas registradas se reutilizan por CU-04 sin cambios; no se crea otro estado en `service_request_replies`: el estado "descartada" de ese caso significa "no elegida" y no se usa para el descarte del prestador.
- La tarifa propuesta solo admite colones enteros; una tarifa con decimales se rechaza.
- El descarte es definitivo: si el prestador descartó una solicitud y luego intenta responderla, se le informa que la solicitud ya no está disponible.
- Un prestador que ya respondió una solicitud la encuentra por su detalle (FA-04); no hay una lista de "mis respuestas".

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: El sistema DEBE mostrar al Prestador de Servicio las solicitudes en estado "Pendiente" que no ha respondido ni descartado, de cualquier categoría y zona (regla temporal, brecha ligada al #45), de la más reciente a la más antigua.
- **FR-002**: Cada solicitud disponible DEBE mostrar número, categoría, provincia y cantón (zona aproximada), descripción, rango de tarifa estimada guardado con la solicitud y fecha de publicación; NO DEBE mostrar la dirección exacta, el correo ni el teléfono del Cliente (RS-02).
- **FR-003**: Al abrir una solicitud pendiente que el prestador no ha respondido, el sistema DEBE mostrar sus datos y permitir responder o descartar (flujo principal, pasos 2 a 5).
- **FR-004**: El sistema DEBE registrar la respuesta con la solicitud, la cuenta del prestador, la tarifa propuesta y el estado pendiente, y DEBE dejar la solicitud en "Pendiente" (flujo principal, postcondición).
- **FR-005**: El sistema DEBE confirmar al prestador que su respuesta fue enviada y la respuesta DEBE quedar visible para el Cliente en la lista de respuestas de CU-04, con el correo del prestador y su tarifa propuesta.
- **FR-006**: El sistema NO DEBE registrar la respuesta si falta la tarifa propuesta e DEBE informar que debe indicar la tarifa que propone (FA-03).
- **FR-007**: El sistema NO DEBE registrar la respuesta si la tarifa es menor que la tarifa mínima o mayor que la máxima guardadas en la solicitud, e DEBE informar el rango válido (FA-05). Los extremos del rango son válidos.
- **FR-008**: El sistema NO DEBE permitir responder ni descartar una solicitud que ya no está "Pendiente", e DEBE informar que ya no está disponible (FA-02). Después de bloquear la solicitud, el sistema DEBE volver a validar que siga "Pendiente" antes de registrar la respuesta o el descarte.
- **FR-009**: El sistema NO DEBE permitir más de una respuesta de un mismo prestador para la misma solicitud, aunque dos envíos lleguen a la vez, e DEBE mostrar la respuesta ya registrada al abrir una solicitud ya respondida (FA-04).
- **FR-010**: El sistema DEBE permitir descartar una solicitud pendiente: guarda el descarte del prestador, no registra ninguna respuesta y deja de mostrar la solicitud al prestador (FA-01). El descarte solo afecta al prestador que lo hace.
- **FR-011**: El sistema NO DEBE permitir descartar una solicitud que el prestador ya respondió, e DEBE informar el motivo.
- **FR-012**: Un mismo descarte NO DEBE duplicarse: descartar dos veces la misma solicitud deja un solo descarte.
- **FR-013**: Las reglas FR-006 a FR-009, FR-011, FR-020 y FR-021 DEBEN aplicarse al enviar, sin depender de que la pantalla las haya revisado.
- **FR-014**: El aviso de solicitudes nuevas al prestador DEBE ser una lista dentro de la aplicación que se refresca sola (misma decisión que CU-04, 4e del issue #34); no hay notificaciones push ni correo.
- **FR-015**: Solo una persona con sesión iniciada y rol Prestador de Servicio DEBE poder ver solicitudes disponibles, responder y descartar; la cuenta del prestador sale siempre de la sesión.
- **FR-016**: El sistema DEBE identificar al prestador y al Cliente por el correo de su cuenta mientras no existan los perfiles (CU-02, CU-08).
- **FR-017**: Si la solicitud indicada no existe, el sistema DEBE informar que la solicitud no existe.
- **FR-018**: El sistema DEBE definir el almacenamiento de los descartes (solicitud, prestador, fecha; un descarte por prestador y solicitud) y DEBE reutilizar el almacenamiento de respuestas de CU-04 sin cambiar su estructura.
- **FR-019**: Los datos de demostración DEBEN incluir una solicitud pendiente sin respuestas, y solo existir cuando se aplica el contexto de demostración. La solicitud se asocia a la Cliente de demostración por su correo, nunca por un identificador fijo.
- **FR-020**: La tarifa propuesta DEBE ser un monto entero en colones. El sistema NO DEBE registrar una tarifa con decimales e DEBE informar que debe ser un monto entero; la pantalla solo admite enteros en el campo de tarifa. El almacenamiento de la tarifa no cambia.
- **FR-021**: El descarte es definitivo: el sistema NO DEBE permitir responder una solicitud que el prestador descartó e DEBE informar que la solicitud ya no está disponible. Al abrir esa solicitud por su dirección tampoco DEBE ofrecer el formulario de respuesta.

### Entidades clave

- **Solicitud de servicio** (CU-01): la que el prestador consulta; solo se leen sus datos y su estado "Pendiente". Su rango de tarifa guardado (mínima y máxima) es el de la validación.
- **Respuesta del prestador a una solicitud** (CU-04): oferta con tarifa propuesta; CU-03 la crea en estado pendiente, una por prestador y solicitud.
- **Descarte de solicitud** (nueva): marca que un prestador descartó una solicitud. Tiene solicitud, cuenta del prestador y fecha de creación; uno por prestador y solicitud. Es independiente de la respuesta.
- **Cuenta de Prestador de Servicio** y **cuenta de Cliente**: cuentas de CU-09 con su rol.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Un prestador ve una solicitud disponible, la revisa y envía su respuesta en menos de 2 minutos.
- **SC-002**: En el 100 % de los envíos válidos queda exactamente una respuesta pendiente del prestador para la solicitud, con la tarifa indicada, y la solicitud sigue "Pendiente".
- **SC-003**: En el 100 % de los envíos sin tarifa, fuera de rango, repetidos, sobre solicitudes no pendientes o inexistentes, no se registra ninguna respuesta y se informa el motivo.
- **SC-004**: Un prestador nuevo en la lista ve una solicitud recién publicada en menos de 30 segundos sin recargar la página.
- **SC-005**: Ninguna respuesta, lista o detalle del prestador expone la dirección exacta, el correo ni el teléfono del Cliente.
- **SC-006**: Se cumplen sin excepciones los escenarios del CU-03: flujo principal, FA-01, FA-02, FA-03, FA-04 y FA-05; el escenario de saldo pendiente queda diferido.
- **SC-007**: Ninguna persona sin rol Prestador de Servicio puede responder o descartar, en las pruebas de acceso.

## Supuestos

- Decisiones del grupo para esta rama (acordadas con Joel y el issue #34), no están en los documentos originales:
  1. **Descarte**: tabla nueva `service_request_dismissals`; no se usa el estado "descartada" de las respuestas.
  2. **Regla temporal de disponibilidad**: sin perfil de prestador (CU-02), el prestador ve las solicitudes pendientes que no respondió ni descartó, de cualquier categoría y zona. Se registra como brecha ligada al #45 y como cobertura provisional en el `.feature`.
  3. **Saldo pendiente mayor a ₡30 000**: escenario diferido hasta CU-17 (fuera del núcleo).
  4. **Tarifa**: se valida contra `min_fee` y `max_fee` guardados en la solicitud, no contra la categoría actual.
  5. **Concurrencia**: se agrega `findWithLockById` a `ServiceRequestRepository`; tras el bloqueo se revalida "Pendiente".
  6. **Identificación**: prestador y Cliente se identifican por correo (como `providerEmail` en CU-04).
  7. **Errores**: códigos nuevos en el rango 6000 de `ErrorCode`.
- El aviso de solicitudes nuevas sigue lo decidido en CU-04: lista en la aplicación que se refresca sola cada 5 segundos, sin push ni correo (decisión 4e del issue #34). Eso cumple el plazo de 30 segundos del RF-03 para el prestador que tiene la lista abierta.
- La Cliente y el prestador ya iniciaron sesión (CU-09). Hasta que exista CU-02 se prueba con el prestador de demostración de CU-04 (`jorge.brenes@correo.cr`).
- Si el prestador abre una solicitud ya respondida, se le muestra su respuesta aunque la solicitud ya no esté pendiente (FA-04 prevalece sobre FA-02).
- Descartar dos veces la misma solicitud no es un error: queda un solo descarte.
- El rango se muestra como en CU-01 y CU-04: valores de `min_fee` y `max_fee` de la solicitud.
- Respuestas de Joel a las preguntas abiertas: la tarifa solo admite colones enteros (FR-020); el descarte es definitivo (FR-021); FA-04 se cubre con el detalle por identificador, sin lista de "mis respuestas"; el aviso al prestador es la lista que se refresca cada 5 segundos y se registra como brecha en el registro de brechas (tarea T029).
- Cobertura provisional: el escenario de zona y categoría del flujo principal ("Kevin no recibió la notificación", "Esteban no recibió la notificación") no se cumple hasta CU-02; queda marcado en el `.feature` (tarea de documentos de `tasks.md`).
- Hay que actualizar en el mismo PR el CU-03, su `.feature` y el registro de brechas con estas decisiones (principio I de la constitución); está en `tasks.md`.
