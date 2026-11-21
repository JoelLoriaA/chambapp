# Especificación de la funcionalidad: CU-05 — Seguir estado del servicio

**Rama**: `feature/CU-05-track-service-status`

**Creada**: 2026-11-21 | **Cerrada**: 2026-11-21

**Estado**: Aprobada

**Issue**: [#15](https://github.com/JoelLoriaA/chambapp-if6100/issues/15)

**Responsable**: Jorge Paolo

**Fuentes**: [CU-05](../../docs/03-casos-de-uso/CU-05-seguir-estado-del-servicio.md) · [RF-06](../../docs/02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) · [escenarios](../../docs/04-pruebas/CU-05-seguir-estado-del-servicio.feature) · [CU-04](../../docs/03-casos-de-uso/CU-04-contratar-prestador.md) · [CU-16](../../docs/03-casos-de-uso/CU-16-pagar-servicio.md) · [CU-13](../../docs/03-casos-de-uso/CU-13-consultar-comprobante-del-servicio.md) · [RF-14](../../docs/02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md) · decisiones del grupo en el issue #34

---

## Alcance

**Incluye**:

- Visualización del estado actual del servicio tanto para el Prestador de Servicio contratado como para el Cliente que lo contrató.
- Visualización de los datos de contacto mutuos liberados tras la contratación en CU-04 (teléfono y ubicación exacta del cliente para el prestador; teléfono y nombre del prestador para el cliente).
- Registro secuencial del avance del servicio por parte del Prestador de Servicio:
  1. De "Confirmado" (`CONFIRMED`) a "En camino" (`ON_THE_WAY`).
  2. De "En camino" (`ON_THE_WAY`) a "En ejecución" (`IN_PROGRESS`).
  3. De "En ejecución" (`IN_PROGRESS`) a "Completado" (`COMPLETED`).
- Rechazo estricto de transiciones fuera de secuencia (FA-01), manteniendo el estado actual e informando cuál es el siguiente estado permitido.
- Actualización y visualización del cambio de estado en un plazo no mayor a 5 segundos para ambas partes (RF-06).
- Notificación visual en pantalla (in-app) al Cliente ante cada cambio de estado mediante el proveedor global de notificaciones (`NotificationsProvider`) y sondeo (`refetchInterval: 5000`).
- Publicación del evento de dominio `ServiceCompletedEvent` al pasar a "Completado" para delegar a listeners desacoplados:
  - Cobro de tarifa final y liberación del remanente de reserva (CU-16).
  - Cálculo y registro de comisión de la plataforma (RF-14).
  - Generación de comprobante del servicio (CU-13).
  - Habilitación para calificar el servicio recibido (CU-06).
- Botón de "Cancelar servicio" en la interfaz de seguimiento que redirige a una pantalla de marcador de posición (`/cancel-service/:id`) indicando "Funcionalidad en desarrollo (CU-15)".

**No incluye**:

- Creación de tablas de notificaciones, envío de correos o notificaciones push externas (la notificación es visual in-app).
- Creación de tablas de comisiones o comprobantes en la base de datos (se crean en sus respectivos issues #23 y #26).
- La lógica completa de cancelación del servicio (CU-15).
- La calificación del servicio y reseña (CU-06).
- La gestión de la reserva inicial y selección del método de pago (CU-01 / CU-16).
- La contratación inicial que deja el servicio en "Confirmado" (CU-04).

---

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia de usuario 1 — Prestador registra avance a "En camino" y Cliente lo sigue (Prioridad: P1)

El Prestador de Servicio abre un servicio contratado en estado "Confirmado", visualiza los datos de contacto y ubicación de la Cliente y registra el cambio de estado a "En camino". El sistema actualiza el estado, lo muestra tanto al Prestador como a la Cliente en menos de 5 segundos, y la Cliente recibe el aviso visual en pantalla del cambio.

**Por qué esta prioridad**: Es la primera transición operativa del servicio contratado. Da certeza al cliente de que el prestador va rumbo al lugar convenido (Problema 2).

**Prueba independiente**: Con una cuenta de Prestador (Jorge Brenes Campos), abrir el servicio confirmado SOL-0217, registrar "En camino" y verificar que el servicio cambia a "En camino", que se refleja para el Prestador y para la Cliente (Andrea Chaves Rojas), y que la Cliente recibe el aviso visual.

**Escenarios de aceptación**:

1. **Dado** que el servicio de SOL-0217 está en estado "Confirmado", **cuando** Jorge registra el estado "En camino", **entonces** en menos de 5 segundos Jorge y Andrea ven el servicio en estado "En camino", y Andrea recibe un aviso visual en pantalla que informa el cambio a "En camino".

---

### Historia de usuario 2 — Prestador registra avance a "En ejecución" y Cliente lo sigue (Prioridad: P1)

El Prestador de Servicio llega al lugar y registra el inicio de los trabajos cambiando el estado a "En ejecución". El sistema valida que el estado previo sea "En camino", registra el cambio, lo muestra a ambas partes en menos de 5 segundos y notifica visualmente a la Cliente.

**Por qué esta prioridad**: Marca el inicio formal de las labores contratadas y confirma que el prestador se encuentra trabajando in situ.

**Prueba independiente**: Con el servicio SOL-0217 en estado "En camino", registrar "En ejecución" con la cuenta de Jorge y verificar la actualización inmediata para ambas partes y el aviso a Andrea.

**Escenarios de aceptación**:

1. **Dado** que el servicio de SOL-0217 está en estado "En camino", **cuando** Jorge registra el estado "En ejecución", **entonces** en menos de 5 segundos Jorge y Andrea ven el servicio de SOL-0217 en estado "En ejecución", y Andrea recibe un aviso visual en pantalla que informa el cambio a "En ejecución".

---

### Historia de usuario 3 — Prestador completa el servicio, se cobra y se generan comprobante y comisión (Prioridad: P1)

El Prestador de Servicio finaliza las labores y registra el estado "Completado". El sistema valida que el servicio estuviera "En ejecución", actualiza el estado a "Completado", emite el evento `ServiceCompletedEvent`, notifica visualmente a la Cliente y habilita la opción de calificar el servicio.

**Por qué esta prioridad**: Es el cierre exitoso del ciclo de vida del servicio. Desencadena la liquidación financiera, la comprobación fiscal y la reputación en la plataforma.

**Prueba independiente**: Con SOL-0217 en "En ejecución", tarifa final ₡30 000 y reserva aprobada de ₡45 000 en tarjeta Visa 4821, registrar "Completado". Verificar que el servicio queda "Completado", se dispara el evento `ServiceCompletedEvent` procesando el cobro/liberación vía listener, y Andrea ve habilitado el botón para calificar.

**Escenarios de aceptación**:

1. **Dado** que el servicio de SOL-0217 está en estado "En ejecución" con tarifa final ₡30 000, publicado con pago con tarjeta Visa terminada en 4821 y reserva aprobada de ₡45 000, **cuando** Jorge registra el estado "Completado", **entonces** en menos de 5 segundos Jorge y Andrea ven el servicio en estado "Completado", Andrea recibe el aviso de cambio a "Completado", el evento de dominio procesa el cobro de ₡30 000 y liberación de ₡15 000, y Andrea puede calificar el servicio.
2. **Dado** un servicio en "En ejecución" con pago en efectivo, **cuando** el Prestador registra "Completado", **entonces** el servicio pasa a "Completado", no se realiza cobro a tarjeta, la comisión se gestiona como saldo pendiente y Andrea puede calificar.

---

### Historia de usuario 4 — Rechazar intento de registrar estado fuera de secuencia (FA-01) (Prioridad: P2)

Si el Prestador de Servicio intenta registrar un estado que no corresponde al paso inmediato siguiente en la secuencia permitida (por ejemplo, registrar "Completado" directamente desde "Confirmado"), el sistema rechaza la operación, mantiene el estado actual inalterado, informa cuál es el siguiente estado permitido y no emite notificación de cambio a la Cliente.

**Por qué esta prioridad**: Protege la integridad de la máquina de estados del servicio y evita fraudes o inconsistencias operativas (criterio de aceptación de FA-01).

**Prueba independiente**: Con el servicio SOL-0217 en estado "Confirmado", enviar petición para cambiar a "Completado"; verificar que la respuesta indica error, informa que el siguiente permitido es "En camino", el estado sigue "Confirmado" y no hay avisos.

**Escenarios de aceptación**:

1. **Dado** que el servicio de SOL-0217 está en estado "Confirmado", **cuando** Jorge intenta registrar el estado "Completado", **entonces** el sistema no registra el cambio, el sistema informa que el siguiente estado permitido es "En camino", el servicio sigue en estado "Confirmado" y Andrea no recibe ninguna notificación.
2. **Dado** que el servicio está en estado "Completado", **cuando** el Prestador intenta registrar cualquier cambio de estado, **entonces** el sistema rechaza la operación informando que el servicio ya ha sido completado.

---

### Historia de usuario 5 — Visualización de datos de contacto y enlace a cancelación (Prioridad: P2)

Tanto el Cliente como el Prestador ven en la pantalla de seguimiento los datos de contacto mutuos liberados en CU-04 (teléfono y dirección exacta). Asimismo, el usuario tiene a disposición un botón de "Cancelar servicio" que redirige a la pantalla temporal de cancelación.

**Por qué esta prioridad**: Brinda el contexto operativo necesario para coordinar la llegada y provee la salida hacia la cancelación del servicio (CU-15).

**Prueba independiente**: Abrir el servicio como Cliente y como Prestador; comprobar que se visualizan teléfono y dirección, y que al hacer clic en "Cancelar servicio" se navega a `/cancel-service/{id}` con el mensaje informativo.

**Escenarios de aceptación**:

1. **Dado** un servicio confirmado o en progreso, **cuando** el Prestador abre la pantalla de seguimiento, **entonces** ve el teléfono y la dirección exacta de la Cliente.
2. **Dado** un servicio confirmado o en progreso, **cuando** la Cliente abre la pantalla de seguimiento, **entonces** ve el nombre y teléfono del Prestador.
3. **Dado** que el usuario hace clic en "Cancelar servicio", **cuando** la acción se ejecuta, **entonces** el sistema navega a `/cancel-service/:id` mostrando "Funcionalidad en desarrollo (CU-15)".

---

## Requerimientos funcionales

- **FR-001**: El sistema DEBE permitir al Prestador de Servicio contratado consultar el estado actual del servicio en cualquier momento.
- **FR-002**: El sistema DEBE permitir al Cliente que contrató el servicio consultar el estado actual del servicio en cualquier momento.
- **FR-003**: El sistema DEBE restringir la consulta del seguimiento del servicio únicamente al Cliente y al Prestador de Servicio asociados a dicho servicio (RS-03 / Privacidad).
- **FR-004**: El sistema DEBE admitir las siguientes transiciones de estado promovidas por el Prestador de Servicio:
  - De `CONFIRMED` a `ON_THE_WAY`.
  - De `ON_THE_WAY` a `IN_PROGRESS`.
  - De `IN_PROGRESS` a `COMPLETED`.
- **FR-005**: El sistema NO DEBE permitir a ningún usuario con rol Cliente registrar transiciones de estado en este caso de uso.
- **FR-006**: Ante cualquier intento de registrar un estado que no corresponda al siguiente estado en la secuencia válida, el sistema DEBE rechazar la solicitud con un código de error específico (`INVALID_SERVICE_STATUS_TRANSITION`), indicar el siguiente estado permitido y conservar el estado actual (FA-01).
- **FR-007**: El sistema DEBE garantizar que tanto el Prestador de Servicio como el Cliente puedan ver el estado actualizado en un plazo no mayor a 5 segundos tras registrarse el cambio (RF-06).
- **FR-008**: El sistema DEBE mostrar un aviso visual en pantalla (in-app) al Cliente ante cada cambio de estado exitoso, mediante el proveedor global `NotificationsProvider` en combinación con el sondeo de React Query. NO se requiere tabla de base de datos ni envío de correos/push para esta notificación.
- **FR-009**: Al registrar el estado `COMPLETED`, el sistema DEBE publicar el evento de dominio `ServiceCompletedEvent`. La ejecución del cobro con tarjeta, cálculo de comisión y comprobante se delega a `@EventListener`s desacoplados (si CU-16 no está integrado, el listener opera como un stub que registra en bitácora).
- **FR-010**: Si el listener de cobro a tarjeta falla al completar el servicio, DEBE lanzar `BusinessException` para revertir la transacción, impidiendo que el servicio quede registrado como completado sin haberse efectuado el cobro.
- **FR-011**: Si el servicio ya se encuentra en estado `COMPLETED` o `CANCELLED`, el sistema NO DEBE permitir ninguna actualización de estado.
- **FR-012**: El sistema DEBE mostrar en la vista de seguimiento los datos de contacto mutuos liberados en CU-04: teléfono y dirección exacta del cliente para el prestador; nombre y teléfono del prestador para el cliente.
- **FR-013**: La interfaz de seguimiento DEBE incluir un botón de "Cancelar servicio" que dirija a `/cancel-service/:id`, mostrando "Funcionalidad en desarrollo (CU-15)".

---

## Entidades clave

- **Servicio (`services`)**: Representa la relación contractual establecida entre el Cliente y el Prestador de Servicio para una solicitud específica. Contiene identificador único, referencia a la solicitud de servicio (`service_request_id`), referencia al prestador (`provider_id`), tarifa final pactada (`final_fee`), estado actual (`status`), y marcas de tiempo de creación y actualización.
- **Estado del servicio (`ServiceStatus`)**: Enum con los valores admisibles: `CONFIRMED` (Confirmado), `ON_THE_WAY` (En camino), `IN_PROGRESS` (En ejecución), `COMPLETED` (Completado) y `CANCELLED` (Cancelado).
- **Solicitud de servicio (`service_requests`)**: Registro de la solicitud original (CU-01) que contiene cliente, categoría, cantón, dirección exacta, método de pago y reserva.

---

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: El cambio de estado registrado por el Prestador se refleja en la vista de ambas partes en menos de 5 segundos en el 100% de los casos (RF-06).
- **SC-002**: En el 100% de las transiciones exitosas a "En camino", "En ejecución" y "Completado", el Cliente recibe el aviso visual en pantalla correspondiente.
- **SC-003**: En el 100% de los intentos de transición fuera de secuencia (FA-01), el sistema rechaza la operación, el estado persiste inalterado y se devuelve el siguiente estado permitido.
- **SC-004**: Ningún usuario ajeno al servicio puede ver ni modificar el estado del servicio en las pruebas de control de acceso (RS-03).
- **SC-005**: Al pasar a "Completado", se publica `ServiceCompletedEvent`; si el cobro falla, la transacción se cancela y el estado permanece en "En ejecución".
- **SC-006**: La pantalla de seguimiento muestra los datos de contacto en el 100% de las cargas autorizadas y el botón de cancelación conduce a la vista informativa temporal.
- **SC-007**: Se cumplen sin fallos los 4 escenarios de prueba de `docs/04-pruebas/CU-05-seguir-estado-del-servicio.feature`.

---

## Decisiones tomadas (Cierre del análisis)

1. **(PREGUNTA-01) Canal de notificación**: La notificación al Cliente se limita al aviso visual in-app usando `NotificationsProvider` en Context y sondeo (`refetchInterval: 5000`). NO se crea tabla de notificaciones ni se envían correos o notificaciones push externas.
2. **(PREGUNTA-02) Cobro de tarjeta y evento de completado**: CU-05 publica el evento `ServiceCompletedEvent` al pasar a `COMPLETED`. El cobro real se delega a un `@EventListener`. Mientras CU-16 no esté integrado, el listener opera como un stub que registra en bitácora.
3. **(PREGUNTA-03) Persistencia de comisiones y comprobantes**: CU-05 NO crea las tablas físicas de comisiones ni comprobantes. Solo publica el evento. Los issues correspondientes (#23 para CU-13 y #26 para CU-16 / CU-07) crearán sus tablas y listeners respectivos.
4. **(PREGUNTA-04) Datos de contacto en seguimiento**: La pantalla de seguimiento SÍ muestra los datos de contacto (teléfono y ubicación exacta) liberados en CU-04 junto a la barra de progreso.
5. **(PREGUNTA-05) Enlace de cancelación**: Se incluye el botón "Cancelar servicio" en la UI de seguimiento, navegando a la ruta placeholder `/cancel-service/:id` que muestra el aviso "Funcionalidad en desarrollo (CU-15)".
6. **Convenciones técnicas y arquitectura**: Código y nombres de tablas en inglés (`services`), columnas en `snake_case`, handlers CQRS (`UpdateServiceStatusHandler`, `GetServiceTrackingQuery`), endpoints protegidos en `/api/private/**` y mensajes de usuario en español.

---

## Supuestos

- El servicio ya fue contratado previamente mediante CU-04 y se encuentra en la base de datos en estado `CONFIRMED`.
- Se incluye un changeset con datos de prueba (`context="demo"`) que inserta el servicio SOL-0217 en estado `CONFIRMED` entre el cliente demo (Andrea Chaves Rojas) y el prestador demo (Jorge Brenes Campos).
- La sesión de usuario provee el identificador y rol mediante `SessionContextHolder.getSession()`.
- La cancelación efectiva del servicio se desarrolla en CU-15; este CU solo provee la navegación placeholder hacia ella.
