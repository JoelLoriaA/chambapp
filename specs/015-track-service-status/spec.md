# Especificación de la funcionalidad: CU-05 — Seguir estado del servicio

**Rama**: `feature/CU-05-track-service-status`

**Creada**: 2026-11-21 | **Cerrada**: 2026-11-21 | **Revisada**: 2026-11-21 (alineada con CU-04)

**Estado**: Aprobada

**Issue**: [#15](https://github.com/JoelLoriaA/chambapp-if6100/issues/15)

**Responsable**: Jorge Paolo

**Fuentes**: [CU-05](../../docs/03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) · [RF-06](../../docs/02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) · [escenarios](../../docs/04-pruebas/CU-05-seguir-estado-del-servicio.feature) · [CU-04](../../docs/03-casos-de-uso/CU-04-contratar-prestador.md) · [spec de CU-04](../014-hire-provider/spec.md) · [data-model de CU-04](../014-hire-provider/data-model.md) · [CU-16](../../docs/03-casos-de-uso/CU-16-pagar-servicio.md) · [CU-13](../../docs/03-casos-de-uso/CU-13-consultar-comprobante-del-servicio.md) · [RF-14](../../docs/02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md) · decisiones del grupo en el issue #34 · fila 19 del issue #49 (historial de estados)

---

## Alcance

**Incluye**:

- Visualización del estado actual del servicio tanto para el Prestador de Servicio contratado como para el Cliente que lo contrató.
- Visualización de los datos de contacto mutuos que CU-04 ya expone en esta versión: correo de la cuenta de la otra parte y, para el prestador, la ubicación exacta de la solicitud (cantón y detalle de la dirección). Nombre y teléfono no existen todavía (viven en los perfiles de CU-02 y CU-08) y se agregan cuando esos perfiles existan (FR-017 de CU-04).
- Registro secuencial del avance del servicio por parte del Prestador de Servicio:
  1. De "Confirmado" (`CONFIRMED`) a "En camino" (`ON_THE_WAY`).
  2. De "En camino" (`ON_THE_WAY`) a "En ejecución" (`IN_PROGRESS`).
  3. De "En ejecución" (`IN_PROGRESS`) a "Completado" (`COMPLETED`).
- Registro de cada cambio de estado en una tabla de historial (`service_status_history`) con la hora y la cuenta que lo hizo (fila 19 del issue #49).
- Ampliación de los estados admitidos de la tabla `services` (hoy solo `CONFIRMED`, creada por CU-04) a los cinco de RF-06.
- Rechazo estricto de transiciones fuera de secuencia (FA-01), manteniendo el estado actual e informando cuál es el siguiente estado permitido.
- Actualización y visualización del cambio de estado en un plazo no mayor a 10 segundos para ambas partes (RF-06); las listas se refrescan cada 5 segundos.
- Notificación visual en pantalla (in-app) al Cliente ante cada cambio de estado mediante el proveedor global de notificaciones (`NotificationsProvider` / `useNotificaciones`) y sondeo (`refetchInterval: 5000`).
- Publicación del evento de dominio `ServiceCompletedEvent` al pasar a "Completado" para delegar a listeners desacoplados (cálculo de comisión, RF-14; comprobante, CU-13). Los listeners existen como stubs que solo registran en bitácora: lo que ellos deberían producir (comisión y comprobante) está **diferido** a CU-16 / RF-14 (`@diferido-CU-16 @diferido-RF-14`) y a CU-13 (`@diferido-CU-13`) y no se verifica en CU-05. Habilitación para calificar (CU-06) queda a cargo de ese caso de uso.
- Botón de "Cancelar servicio" en la interfaz de seguimiento que redirige a una pantalla de marcador de posición (`/cancel-service/:id`) indicando "Funcionalidad en desarrollo (CU-15)".

**No incluye**:

- **Crear la tabla `services`, el estado `CONFIRMED` o el servicio de demostración**: ya existen por CU-04 (changesets `014-02` y `014-04`). CU-05 solo extiende la restricción de estados y agrega el historial.
- Comisión (RF-14, `@diferido-CU-16 @diferido-RF-14`) y comprobante (CU-13, `@diferido-CU-13`): los listeners stub existen, pero su resultado no se verifica en CU-05.
- Cobro con tarjeta, reserva y liberación del remanente (CU-16, `@diferido-CU-16`): hoy `service_requests.payment_method` solo admite `CASH` (changeset `011-02`) y no existe tabla de reservas. Los escenarios con la Visa 4821 del `.feature` quedan para cuando CU-16 los habilite.
- Creación de tablas de notificaciones, envío de correos o notificaciones push externas (la notificación es visual in-app).
- Creación de tablas de comisiones o comprobantes en la base de datos (se crean en sus respectivos issues #23 y #26).
- La lógica completa de cancelación del servicio (CU-15), incluido escribir en el historial la transición a `CANCELLED` (el historial queda listo para ello).
- La calificación del servicio y reseña (CU-06).
- La contratación inicial que deja el servicio en "Confirmado" (CU-04, ya construida).
- Mostrar nombre y teléfono de las partes (seguimiento de CU-04 FR-017).

---

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Prestador registra avance a "En camino" y Cliente lo sigue (Prioridad: P1)

El Prestador de Servicio abre un servicio contratado en estado "Confirmado", visualiza los datos de contacto y ubicación de la Cliente y registra el cambio de estado a "En camino". El sistema actualiza el estado, lo muestra tanto al Prestador como a la Cliente en menos de 10 segundos, y la Cliente recibe el aviso visual en pantalla del cambio.

**Por qué esta prioridad**: Es la primera transición operativa del servicio contratado. Da certeza al cliente de que el prestador va rumbo al lugar convenido (Problema 2).

**Prueba independiente**: Con una cuenta de Prestador (Jorge Brenes Campos, `jorge.brenes@correo.cr`), abrir el servicio confirmado de la solicitud de Andrea Chaves Rojas (obtenido al contratar a Jorge con CU-04 sobre los datos demo `014-04`), registrar "En camino" y verificar que el servicio cambia a "En camino", que se refleja para el Prestador y para la Cliente, que la Cliente recibe el aviso visual y que queda una fila en el historial.

**Escenarios de aceptación**:

1. **Dado** que el servicio de SOL-0217 está en estado "Confirmado", **cuando** Jorge registra el estado "En camino", **entonces** en menos de 10 segundos Jorge y Andrea ven el servicio en estado "En camino", Andrea recibe un aviso visual en pantalla que informa el cambio a "En camino" y el historial guarda el cambio de "Confirmado" a "En camino" con la hora y la cuenta de Jorge.

---

### Historia de usuario 2 — Prestador registra avance a "En ejecución" y Cliente lo sigue (Prioridad: P1)

El Prestador de Servicio llega al lugar y registra el inicio de los trabajos cambiando el estado a "En ejecución". El sistema valida que el estado previo sea "En camino", registra el cambio, lo muestra a ambas partes en menos de 10 segundos y notifica visualmente a la Cliente.

**Por qué esta prioridad**: Marca el inicio formal de las labores contratadas y confirma que el prestador se encuentra trabajando in situ.

**Prueba independiente**: Con el servicio en estado "En camino", registrar "En ejecución" con la cuenta de Jorge y verificar la actualización para ambas partes, el aviso a Andrea y la fila en el historial.

**Escenarios de aceptación**:

1. **Dado** que el servicio de SOL-0217 está en estado "En camino", **cuando** Jorge registra el estado "En ejecución", **entonces** en menos de 10 segundos Jorge y Andrea ven el servicio en estado "En ejecución", Andrea recibe un aviso visual en pantalla que informa el cambio a "En ejecución" y el historial guarda el cambio.

---

### Historia de usuario 3 — Prestador completa el servicio y se publica el evento de cierre (Prioridad: P1)

El Prestador de Servicio finaliza las labores y registra el estado "Completado". El sistema valida que el servicio estuviera "En ejecución", actualiza el estado a "Completado", registra el cambio en el historial, emite el evento `ServiceCompletedEvent` y notifica visualmente a la Cliente.

**Por qué esta prioridad**: Es el cierre exitoso del ciclo de vida del servicio. Desencadena la comisión, el comprobante y la reputación en la plataforma.

**Prueba independiente**: Con el servicio en "En ejecución" y tarifa final ₡30 000 (pago en efectivo, el único admitido hoy), registrar "Completado". Verificar que el servicio queda "Completado", que se publica `ServiceCompletedEvent` y que Andrea ve el aviso.

**Escenarios de aceptación**:

1. **Dado** un servicio en "En ejecución" con tarifa final ₡30 000 y pago en efectivo, **cuando** Jorge registra el estado "Completado", **entonces** en menos de 10 segundos Jorge y Andrea ven el servicio en estado "Completado", Andrea recibe el aviso de cambio a "Completado", se publica `ServiceCompletedEvent` (no se realiza cobro a tarjeta; la comisión y el comprobante no se generan en CU-05: quedan diferidos a CU-16 / RF-14 y CU-13) y el historial guarda el cambio.
2. *(Diferido a CU-16)* **Dado** un servicio con pago con tarjeta y reserva aprobada, **cuando** el Prestador registra "Completado", **entonces** se cobra la tarifa final y se libera el remanente. No se puede probar mientras el pago con tarjeta no exista.

---

### Historia de usuario 4 — Rechazar intento de registrar estado fuera de secuencia (FA-01) (Prioridad: P2)

Si el Prestador de Servicio intenta registrar un estado que no corresponde al paso inmediato siguiente en la secuencia permitida (por ejemplo, registrar "Completado" directamente desde "Confirmado"), el sistema rechaza la operación, mantiene el estado actual inalterado, informa cuál es el siguiente estado permitido, no escribe en el historial y no emite notificación de cambio a la Cliente.

**Por qué esta prioridad**: Protege la integridad de la máquina de estados del servicio y evita fraudes o inconsistencias operativas (criterio de aceptación de FA-01).

**Prueba independiente**: Con el servicio en estado "Confirmado", enviar petición para cambiar a "Completado"; verificar que la respuesta indica error, informa que el siguiente permitido es "En camino", el estado sigue "Confirmado", el historial no cambia y no hay avisos.

**Escenarios de aceptación**:

1. **Dado** que el servicio de SOL-0217 está en estado "Confirmado", **cuando** Jorge intenta registrar el estado "Completado", **entonces** el sistema no registra el cambio, informa que el siguiente estado permitido es "En camino", el servicio sigue en estado "Confirmado" y Andrea no recibe ninguna notificación.
2. **Dado** que el servicio está en estado "Completado", **cuando** el Prestador intenta registrar cualquier cambio de estado, **entonces** el sistema rechaza la operación informando que el servicio ya ha sido completado.

---

### Historia de usuario 5 — Visualización de datos de contacto y enlace a cancelación (Prioridad: P2)

Tanto el Cliente como el Prestador ven en la pantalla de seguimiento los datos de contacto de la otra parte que CU-04 ya libera (correo de la cuenta y, para el prestador, la dirección exacta). Asimismo, el usuario tiene a disposición un botón de "Cancelar servicio" que redirige a la pantalla temporal de cancelación.

**Por qué esta prioridad**: Brinda el contexto operativo necesario para coordinar la llegada y provee la salida hacia la cancelación del servicio (CU-15).

**Prueba independiente**: Abrir el servicio como Cliente y como Prestador; comprobar que se visualizan los datos de contacto, y que al hacer clic en "Cancelar servicio" se navega a `/cancel-service/{id}` con el mensaje informativo.

**Escenarios de aceptación**:

1. **Dado** un servicio confirmado o en progreso, **cuando** el Prestador abre la pantalla de seguimiento, **entonces** ve el correo y la dirección exacta de la Cliente.
2. **Dado** un servicio confirmado o en progreso, **cuando** la Cliente abre la pantalla de seguimiento, **entonces** ve el correo del Prestador.
3. **Dado** que el usuario hace clic en "Cancelar servicio", **cuando** la acción se ejecuta, **entonces** el sistema navega a `/cancel-service/:id` mostrando "Funcionalidad en desarrollo (CU-15)".

---

## Requerimientos funcionales

- **FR-001**: El sistema DEBE permitir al Prestador de Servicio contratado consultar el estado actual del servicio en cualquier momento.
- **FR-002**: El sistema DEBE permitir al Cliente que contrató el servicio consultar el estado actual del servicio en cualquier momento.
- **FR-003**: El sistema DEBE restringir la consulta del seguimiento del servicio únicamente al Cliente y al Prestador de Servicio asociados a dicho servicio (`services.client_id` y `services.provider_id`) (RS-03 / Privacidad).
- **FR-004**: El sistema DEBE admitir las siguientes transiciones de estado promovidas por el Prestador de Servicio:
  - De `CONFIRMED` a `ON_THE_WAY`.
  - De `ON_THE_WAY` a `IN_PROGRESS`.
  - De `IN_PROGRESS` a `COMPLETED`.
- **FR-005**: El sistema NO DEBE permitir a ningún usuario con rol Cliente registrar transiciones de estado en este caso de uso.
- **FR-006**: Ante cualquier intento de registrar un estado que no corresponda al siguiente estado en la secuencia válida, el sistema DEBE rechazar la solicitud con un código de error específico (`INVALID_SERVICE_STATUS_TRANSITION`), indicar el siguiente estado permitido y conservar el estado actual (FA-01).
- **FR-007**: El sistema DEBE garantizar que tanto el Prestador de Servicio como el Cliente puedan ver el estado actualizado en un plazo no mayor a 10 segundos tras registrarse el cambio, con listas que se refrescan cada 5 segundos (RF-06).
- **FR-008**: El sistema DEBE mostrar un aviso visual en pantalla (in-app) al Cliente ante cada cambio de estado exitoso, mediante el proveedor global `NotificationsProvider` en combinación con el sondeo de React Query. NO se requiere tabla de base de datos ni envío de correos/push para esta notificación.
- **FR-009**: Al registrar el estado `COMPLETED`, el sistema DEBE publicar el evento de dominio `ServiceCompletedEvent`. El cálculo de comisión y el comprobante se delegan a `@EventListener`s desacoplados que, mientras RF-14 y CU-13 no estén integrados, operan como stubs que registran en bitácora; lo que verifican esos listeners está diferido (comisión: `@diferido-CU-16 @diferido-RF-14`; comprobante: `@diferido-CU-13`, igual que en el `.feature`). El cobro con tarjeta y la reserva (`@diferido-CU-16`) no se implementan aquí porque hoy solo existe el pago en efectivo.
- **FR-010**: Si un listener síncrono del evento falla, la excepción DEBE revertir la transacción para que el servicio no quede `COMPLETED` sin que sus efectos se hayan registrado.
- **FR-011**: Si el servicio ya se encuentra en estado `COMPLETED` o `CANCELLED`, el sistema NO DEBE permitir ninguna actualización de estado.
- **FR-012**: El sistema DEBE mostrar en la vista de seguimiento los datos de contacto que CU-04 libera en esta versión: correo del cliente y dirección exacta (cantón y detalle) para el prestador; correo del prestador para el cliente (FR-017 de CU-04). Nombre y teléfono se agregan cuando existan los perfiles.
- **FR-013**: La interfaz de seguimiento DEBE incluir un botón de "Cancelar servicio" que dirija a `/cancel-service/:id`, mostrando "Funcionalidad en desarrollo (CU-15)".
- **FR-014**: Cada transición exitosa DEBE guardar, en la misma transacción que cambia el estado, una fila en `service_status_history` con el servicio, el estado anterior, el estado nuevo, la cuenta que lo registró y la hora (fila 19 del issue #49). Un intento rechazado no escribe nada.

---

## Entidades clave

- **Servicio (`services`)**: YA EXISTE (CU-04, `014-02`). Contiene identificador, solicitud (`request_id`, único), cliente (`client_id`), prestador (`provider_id`), tarifa final (`final_fee`), estado (`status`) y marcas de tiempo. CU-05 solo amplía la restricción `ck_services_status` y actualiza `status`.
- **Estado del servicio (`ServiceStatus`)**: enum que CU-04 creó con solo `CONFIRMED`; CU-05 lo completa con `ON_THE_WAY` (En camino), `IN_PROGRESS` (En ejecución), `COMPLETED` (Completado) y `CANCELLED` (Cancelado).
- **Historial de estados (`service_status_history`)**: NUEVA. Una fila por cambio de estado: servicio, estado anterior, estado nuevo, cuenta autora y hora.
- **Solicitud de servicio (`service_requests`)**: Registro de la solicitud original (CU-01) con cliente, categoría, cantón, dirección exacta y método de pago. Su estado `HIRED` lo fijó CU-04 y no cambia en CU-05.

---

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: El cambio de estado registrado por el Prestador se refleja en la vista de ambas partes en menos de 10 segundos en el 100% de los casos (RF-06; sondeo cada 5 s).
- **SC-002**: En el 100% de las transiciones exitosas a "En camino", "En ejecución" y "Completado", el Cliente recibe el aviso visual en pantalla correspondiente.
- **SC-003**: En el 100% de los intentos de transición fuera de secuencia (FA-01), el sistema rechaza la operación, el estado persiste inalterado, no se escribe historial y se devuelve el siguiente estado permitido.
- **SC-004**: Ningún usuario ajeno al servicio puede ver ni modificar el estado del servicio en las pruebas de control de acceso (RS-03).
- **SC-005**: Al pasar a "Completado", se publica `ServiceCompletedEvent`; si un listener falla, la transacción se cancela y el estado permanece en "En ejecución".
- **SC-006**: La pantalla de seguimiento muestra los datos de contacto en el 100% de las cargas autorizadas y el botón de cancelación conduce a la vista informativa temporal.
- **SC-007**: Se cumplen sin fallos los escenarios del `.feature` `docs/04-pruebas/CU-05-seguir-estado-del-servicio.feature` que no llevan etiqueta `@diferido-*`: los de avance (incluido el 3 en efectivo) y FA-01. Los etiquetados `@diferido-CU-16`, `@diferido-RF-14` y `@diferido-CU-13` no se ejecutan.
- **SC-008**: Cada transición exitosa deja exactamente una fila en `service_status_history` con autor y hora; la base se crea desde cero con los changesets `014-*` y `015-*`.

---

## Decisiones tomadas (Cierre del análisis)

1. **(PREGUNTA-01) Canal de notificación**: La notificación al Cliente se limita al aviso visual in-app usando `NotificationsProvider` en Context y sondeo (`refetchInterval: 5000`). NO se crea tabla de notificaciones ni se envían correos o notificaciones push externas.
2. **(PREGUNTA-02) Evento de completado**: CU-05 publica el evento `ServiceCompletedEvent` al pasar a `COMPLETED`. Comisión y comprobante se delegan a `@EventListener`s; mientras RF-14 y CU-13 no estén integrados, operan como stubs que registran en bitácora. Diferido, con las etiquetas del `.feature`: comisión (`@diferido-CU-16 @diferido-RF-14`), comprobante (`@diferido-CU-13`) y cobro con tarjeta (`@diferido-CU-16`; hoy solo hay efectivo).
3. **(PREGUNTA-03) Persistencia de comisiones y comprobantes**: CU-05 NO crea las tablas físicas de comisiones ni comprobantes. Los issues #23 (CU-13) y #26 (CU-16 / CU-07) crearán sus tablas y listeners.
4. **(PREGUNTA-04) Datos de contacto en seguimiento**: La pantalla de seguimiento muestra los datos de contacto que CU-04 libera en esta versión (correo y, para el prestador, ubicación exacta), no teléfono ni nombre.
5. **(PREGUNTA-05) Enlace de cancelación**: Se incluye el botón "Cancelar servicio" en la UI de seguimiento, navegando a la ruta placeholder `/cancel-service/:id` que muestra el aviso "Funcionalidad en desarrollo (CU-15)".
6. **(NUEVA) Reutilización de CU-04**: la tabla `services`, el enum `ServiceStatus`, `ServiceEntity`, `ServiceRepository` y los datos demo de `014-04` se reutilizan y se extienden; CU-05 no crea otra tabla `services`. CU-04 ya dejó dicho que el historial y la ampliación de `ck_services_status` son de CU-05.
7. **(NUEVA) Historial de estados**: tabla propia `service_status_history` (fila 19 del #49), escrita por el handler de CU-05 en la misma transacción.
8. **Convenciones técnicas y arquitectura**: Código y nombres de tablas en inglés, columnas en `snake_case`, handlers CQRS (`UpdateServiceStatusHandler`, `GetServiceTrackingQuery`) junto a los de CU-04 en `handlers/.../services`, endpoints protegidos en `/api/private/**` y mensajes de usuario en español.

---

## Supuestos

- El servicio ya fue contratado previamente mediante CU-04 y se encuentra en la base de datos en estado `CONFIRMED`.
- Los datos demo son los de CU-04 (`014-04`: cliente Andrea, prestador Jorge y una solicitud `PENDING` con su respuesta). CU-05 **no** inserta un servicio demo: el servicio se obtiene contratando a Jorge con el flujo de CU-04. Esa solicitud toma su número de la secuencia `service_request_number_seq` y puede no ser `SOL-0217`; el `.feature` usa `SOL-0217` solo como ejemplo.
- La sesión de usuario provee el identificador y rol mediante `SessionContextHolder.getSession()`.
- La cancelación efectiva del servicio se desarrolla en CU-15; este CU solo provee la navegación placeholder hacia ella.
