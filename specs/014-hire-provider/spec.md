# Especificación de la funcionalidad: CU-04 — Contratar prestador

**Rama**: `feature/CU-04-hire-provider`

**Creada**: 2026-11-21

**Estado**: Borrador

**Issue**: [#14](https://github.com/JoelLoriaA/chambapp-if6100/issues/14)

**Fuentes**: [CU-04](../../docs/03-casos-de-uso/CU-04-contratar-prestador.md) · [RF-05](../../docs/02-requerimientos/funcionales/RF-05-contratar-prestador.md) · [RF-04](../../docs/02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md) · [RS-02](../../docs/02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md) · [escenarios](../../docs/04-pruebas/CU-04-contratar-prestador.feature) · decisiones del issue #34 (el precio final es la tarifa propuesta por el prestador, 4c, y pago solo en efectivo)

## Alcance

**Incluye** (versión sin tarjeta):

- Que el Cliente vea las respuestas que recibió su solicitud pendiente, con la tarifa propuesta de cada prestador y el rango de tarifa estimada de la categoría.
- Contratar a un prestador de esas respuestas: se crea el servicio en estado "Confirmado" con la tarifa propuesta como **tarifa final** y pago en efectivo.
- Al contratar: la respuesta elegida queda aceptada, las demás quedan descartadas y la solicitud deja de estar pendiente.
- Que el Cliente y el Prestador contratado vean los datos de contacto del otro (RS-02) a partir de la confirmación.
- FA-01 (no confirmar), FA-02 (sin respuestas), FA-03 (prestador no disponible) y FA-04 (segunda contratación).
- **Este caso de uso crea la tabla de respuestas del prestador** (`service_request_replies`), que CU-03 reutiliza para registrar las respuestas, y la tabla de servicios (`services`).
- Datos de demostración (un prestador y una respuesta sobre una solicitud de la Cliente de demostración) para probar sin CU-03.

**No incluye**:

- Registrar las respuestas de los prestadores, validar su tarifa contra el rango y mostrarles solicitudes disponibles (CU-03).
- El historial de estados del servicio y sus estados posteriores a "Confirmado" (CU-05).
- La cancelación de un servicio ya confirmado (CU-15), el pago (CU-16) y la liquidación (CU-17).
- Los perfiles de cliente (CU-08) y de prestador (CU-02): cliente y prestador son cuentas de CU-09 con rol Cliente y Prestador de Servicio.
- La calificación promedio del prestador (CU-06) y su disponibilidad (CU-14).
- Mostrar el nombre y el teléfono de las partes: seguimiento **fuera del alcance de esta rama**, cuando existan los perfiles del prestador (CU-02) y del cliente (CU-08).
- Notificaciones push o por correo: el aviso es una lista que se refresca sola (decisión 4e del issue #34).

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Ver las respuestas y contratar a un prestador (Prioridad: P1)

La Cliente abre su solicitud pendiente y ve las respuestas de los prestadores con su tarifa propuesta y el rango de la categoría. Elige una, ve el resumen (prestador, categoría y tarifa) y confirma. El servicio queda "Confirmado" con ese prestador y la tarifa propuesta como tarifa final.

**Por qué esta prioridad**: es la razón de ser del caso de uso (RF-05); sin ella la Cliente no puede cerrar el trato con un prestador.

**Prueba independiente**: con la solicitud de demostración y la respuesta de demostración, contratar al prestador y comprobar que el servicio queda confirmado con la tarifa propuesta.

**Escenarios de aceptación**:

1. **Dado** que SOL-0217 está "Pendiente" y respondieron Luis (₡28 000), Jorge (₡30 000) y Marco (₡22 000), **cuando** Andrea abre la solicitud, **entonces** ve las tres respuestas con su tarifa propuesta y el rango de la categoría "₡20 000 a ₡45 000".
2. **Dado** que Andrea seleccionó a Jorge, **cuando** confirma la contratación, **entonces** se crea el servicio en estado "Confirmado" con Jorge como único prestador, tarifa final ₡30 000 y pago en efectivo.
3. **Dado** que se contrató a Jorge, **cuando** termina la contratación, **entonces** la respuesta de Jorge queda aceptada y las de Luis y Marco quedan descartadas.
4. **Dado** que se contrató a Jorge, **cuando** Andrea consulta sus servicios, **entonces** ve a Jorge con su dato de contacto; y **cuando** Jorge consulta los suyos, **entonces** ve la ubicación exacta de la solicitud de Andrea y su dato de contacto.
5. **Dado** que se contrató a Jorge, **cuando** se consulta la solicitud, **entonces** deja de estar "Pendiente" y no aparece disponible para otros prestadores ni puede cancelarse como solicitud pendiente.

---

### Historia de usuario 2 — Revisar sin contratar y solicitudes sin respuestas (Prioridad: P2)

La Cliente puede volver a la lista sin confirmar (FA-01) y, si nadie ha respondido, ve un aviso y la solicitud sigue pendiente (FA-02).

**Por qué esta prioridad**: protege a la Cliente de contratar por error; no cambia lo que se registra.

**Prueba independiente**: abrir una solicitud sin respuestas y comprobar el aviso; consultar la lista, seleccionar y volver, y comprobar que no se creó ningún servicio.

**Escenarios de aceptación**:

1. **Dado** que Andrea seleccionó a Jorge y ve el resumen, **cuando** vuelve a la lista en lugar de confirmar, **entonces** la solicitud sigue "Pendiente", las tres respuestas siguen pendientes y no se crea ningún servicio.
2. **Dado** que SOL-0220 no tiene respuestas, **cuando** Andrea la abre, **entonces** se le informa que aún no hay prestadores que hayan respondido y la solicitud sigue "Pendiente".

---

### Historia de usuario 3 — Impedir contrataciones inválidas (Prioridad: P1)

El sistema no confirma el servicio si el prestador ya no está disponible (FA-03) y no permite contratar a un segundo prestador en la misma solicitud (FA-04). Tampoco permite contratar en solicitudes ajenas o canceladas.

**Por qué esta prioridad**: protege la regla central de RF-05, un único prestador por solicitud.

**Prueba independiente**: intentar contratar dos veces la misma solicitud y comprobar que solo existe un servicio.

**Escenarios de aceptación**:

1. **Dado** que la respuesta de Jorge ya no está disponible, **cuando** Andrea intenta contratarlo, **entonces** no se confirma el servicio, se informa que el prestador ya no está disponible y la lista muestra a los demás prestadores.
2. **Dado** que el servicio de SOL-0217 está "Confirmado" con Jorge, **cuando** Andrea intenta contratar a Luis, **entonces** se impide, se informa que la solicitud ya tiene un prestador contratado y el servicio sigue con Jorge.
3. **Dado** que una solicitud pertenece a otra Cliente, **cuando** Andrea intenta ver sus respuestas o contratar, **entonces** se informa que la solicitud no existe y no cambia nada.
4. **Dado** que la solicitud está "Cancelada", **cuando** Andrea intenta contratar, **entonces** se informa que solo se puede contratar en una solicitud pendiente.
5. **Dado** que se indica una respuesta que no pertenece a la solicitud, **cuando** Andrea confirma, **entonces** se informa que el prestador ya no está disponible y no se crea ningún servicio.

---

### Historia de usuario 4 — Ver mis servicios confirmados (Prioridad: P3)

El Cliente y el Prestador de Servicio ven la lista de sus servicios confirmados, con el dato de contacto de la otra parte (RS-02). Es la forma en que el prestador se entera de la contratación y ve el contacto del cliente.

**Por qué esta prioridad**: cierra el flujo para el prestador mientras no existe el seguimiento de CU-05.

**Prueba independiente**: tras contratar, consultar la lista con la cuenta del Cliente y con la del prestador.

**Escenarios de aceptación**:

1. **Dado** que Andrea contrató a Jorge, **cuando** Andrea abre sus servicios, **entonces** ve el servicio con el número de solicitud, la categoría, el prestador, la tarifa final, el estado "Confirmado" y el contacto de Jorge; no ve servicios de otras cuentas.
2. **Dado** que Andrea contrató a Jorge, **cuando** Jorge abre sus servicios, **entonces** ve el servicio con la categoría, la tarifa final, el estado y la ubicación exacta y el contacto de Andrea; no ve servicios de otros prestadores.

---

### Casos límite

- Una persona sin sesión, o con un rol distinto de Cliente, intenta ver respuestas o contratar: se le niega el acceso. Solo el Prestador de Servicio ve la lista de sus servicios; el Cliente, la de los suyos.
- Antes de la confirmación no se expone el teléfono ni la ubicación exacta de nadie; las respuestas listadas solo traen los datos de comparación (RS-02).
- Dos contrataciones simultáneas de la misma solicitud: solo una se registra; la otra se informa como solicitud ya contratada.
- La tarifa final es siempre la tarifa propuesta de la respuesta elegida; el Cliente no puede indicar otra.
- Una respuesta ya descartada o aceptada no puede volver a contratarse.
- Las respuestas se conservan después de la contratación (aceptada y descartadas), no se borran.
- Un mismo prestador solo tiene una respuesta por solicitud.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: El sistema DEBE mostrar al Cliente, para su solicitud pendiente, las respuestas pendientes con la tarifa propuesta de cada prestador y el rango de tarifa estimada de la categoría guardado con la solicitud (RF-05, RF-04).
- **FR-002**: Si la solicitud no tiene respuestas, el sistema DEBE informarlo y mantener la solicitud "Pendiente" (FA-02).
- **FR-003**: El sistema DEBE pedir al Cliente la respuesta elegida y registrar la contratación solo cuando el Cliente la confirma; si vuelve a la lista sin confirmar no cambia nada (FA-01).
- **FR-004**: Al confirmar, el sistema DEBE crear el servicio con la solicitud, el Cliente, el prestador de la respuesta elegida, la tarifa final igual a la tarifa propuesta, el pago en efectivo y el estado "Confirmado".
- **FR-005**: El sistema DEBE marcar la respuesta elegida como aceptada y las demás respuestas de la solicitud como descartadas, en la misma operación que crea el servicio.
- **FR-006**: El sistema DEBE sacar la solicitud del estado "Pendiente" al contratar, de modo que deje de estar disponible para los prestadores y no pueda cancelarse como pendiente.
- **FR-007**: El sistema NO DEBE permitir más de un servicio por solicitud ni más de una respuesta por prestador y solicitud, y DEBE protegerlo aunque dos contrataciones lleguen a la vez (RF-05).
- **FR-008**: El sistema NO DEBE confirmar el servicio si la respuesta elegida no está pendiente o no pertenece a la solicitud, e DEBE informar que el prestador ya no está disponible (FA-03).
- **FR-009**: El sistema NO DEBE permitir contratar en una solicitud que ya tiene un prestador contratado, e DEBE informar que ya tiene un prestador contratado (FA-04).
- **FR-010**: El sistema NO DEBE permitir contratar en una solicitud cancelada, e DEBE informar que solo se puede contratar en una solicitud pendiente; tampoco DEBE revelar si una solicitud ajena existe.
- **FR-011**: Después de la confirmación, el Cliente DEBE poder ver el contacto del prestador contratado y el Prestador de Servicio DEBE poder ver la ubicación exacta y el contacto del Cliente; antes de la confirmación ninguno de esos datos DEBE exponerse (RS-02).
- **FR-012**: El sistema DEBE permitir al Cliente y al Prestador de Servicio ver únicamente sus propios servicios, con los datos de la solicitud, la tarifa final y el estado, de más reciente a más antiguo.
- **FR-013**: Las reglas de FR-005 a FR-010 DEBEN aplicarse al confirmar, sin depender de que la pantalla las haya revisado.
- **FR-014**: Solo una persona con sesión iniciada y rol Cliente DEBE poder ver respuestas y contratar; solo con rol Prestador de Servicio, ver sus servicios como prestador (RF-05, RS-03).
- **FR-015**: El sistema DEBE definir el almacenamiento de las respuestas de los prestadores (solicitud, prestador, tarifa propuesta, estado pendiente/aceptada/descartada, fechas) y de los servicios (solicitud, Cliente, prestador, tarifa final, estado, fechas) de forma que CU-03 y CU-05 los reutilicen.
- **FR-016**: Los datos de demostración DEBEN permitir probar la contratación sin CU-03: una solicitud pendiente de la Cliente de demostración, un prestador de demostración y una respuesta de ese prestador, y solo existir cuando se aplica el contexto de demostración.
- **FR-017**: En esta versión, el sistema DEBE usar como dato de comparación y de contacto el correo de la cuenta de cada parte, y como ubicación exacta del Cliente la de su solicitud (cantón y detalle de la dirección). El nombre, la fotografía de perfil, la calificación promedio y el teléfono no se muestran todavía: viven en los perfiles de CU-08, CU-02 y CU-06, de los que esta funcionalidad no depende. Su incorporación es un seguimiento fuera del alcance de esta rama (tarea T034 de `tasks.md`).
- **FR-018**: El aviso de la contratación al Prestador de Servicio DEBE ser una lista dentro de la aplicación que se refresca sola (decisión 4e del issue #34): el prestador ve el servicio en su lista de servicios sin recargar la página. No hay notificaciones push ni correo.
- **FR-019**: El sistema DEBE informar que el prestador seleccionado ya no está disponible cuando su respuesta ya no está pendiente o no pertenece a esa solicitud (FA-03). Es un significado provisional: la comprobación del horario real del prestador queda diferida a CU-14 (brecha 5 de `docs/07-construccion/brechas-de-requerimientos.md`).

### Entidades clave

- **Respuesta del prestador a una solicitud**: oferta de un prestador a una solicitud. Tiene solicitud, cuenta del prestador, tarifa propuesta, estado ("Pendiente", "Aceptada" o "Descartada") y fechas de creación y de última modificación. Una por prestador y solicitud. La registra CU-03; este caso de uso la consulta y cambia su estado.
- **Servicio**: resultado de contratar. Tiene solicitud (única), cuenta del Cliente, cuenta del prestador, tarifa final, estado ("Confirmado" como estado inicial) y fechas. El historial de estados lo define CU-05.
- **Solicitud de servicio**: la de CU-01; al contratar deja de estar pendiente.
- **Cuenta de Cliente** y **cuenta de Prestador de Servicio**: cuentas de CU-09 con su rol.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Una Cliente con respuestas en su solicitud las ve y contrata a un prestador en menos de 2 minutos desde que abre la solicitud.
- **SC-002**: En el 100 % de las contrataciones exitosas existe exactamente un servicio por solicitud, con la tarifa propuesta como tarifa final, una respuesta aceptada y todas las demás descartadas.
- **SC-003**: En el 100 % de los intentos de contratar una solicitud ya contratada, cancelada, ajena, o con una respuesta no disponible, no se crea ningún servicio y se informa el motivo.
- **SC-004**: Antes de la confirmación, ninguna respuesta de la lista expone teléfono ni ubicación exacta; después, solo las dos partes del servicio los ven.
- **SC-005**: Ninguna persona sin rol Cliente puede contratar y ninguna cuenta ve servicios de otra, en las pruebas de acceso.
- **SC-006**: Se cumplen sin excepciones los escenarios del CU-04: flujo principal, FA-01, FA-02, FA-03 y FA-04.

## Supuestos

- La Cliente y el prestador ya iniciaron sesión (CU-09); hasta que existan CU-02 y CU-03 se prueba con las cuentas y la respuesta de demostración.
- **La tarifa final es la tarifa propuesta** por el prestador (decisión 4c del issue #34); el pago es solo en efectivo, igual que en CU-01.
- Al contratar, la solicitud pasa a un estado nuevo "Contratada"; no vuelve a estar pendiente. El servicio nace "Confirmado".
- Las respuestas llegan a la tabla solo por CU-03 (o por los datos de demostración); CU-04 no valida la tarifa propuesta contra el rango.
- Las respuestas descartadas se conservan con estado "Descartada" (eliminación lógica).
- El prestador se entera de la contratación porque su lista de servicios se refresca sola (FR-018, decisión 4e del issue #34); la lista de respuestas de la Cliente también se refresca sola para mostrar las que lleguen mientras la tiene abierta.
- El contacto disponible en esta versión es el que existe sin los perfiles: correo de la cuenta de ambas partes y, para el prestador, la ubicación exacta de la solicitud del Cliente (cantón y detalle de la dirección), según FR-017.
- "Prestador no disponible" tiene el significado provisional de FR-019; el escenario FA-03 del `.feature` queda cubierto de forma provisional hasta CU-14.
- La solicitud de demostración de CU-01 no existe todavía en los changesets (CU-01 solo inserta la Cliente de demostración): el changeset de demostración de este caso de uso crea un prestador de demostración, una solicitud pendiente de `andrea.chaves@correo.cr` y una respuesta pendiente de ese prestador, para poder probar CU-04 sin CU-03.
- La contratación, la tabla de respuestas y el estado de la solicitud no están en CU-01 ni en su `.feature`; hay que dejar documentado en el mismo PR el estado "Contratada" de la solicitud (principio I de la constitución).
- Las preguntas abiertas de la primera versión de este documento (datos de contacto, aviso al prestador y disponibilidad) quedaron resueltas con las respuestas del equipo; no queda ninguna marca de aclaración pendiente.
