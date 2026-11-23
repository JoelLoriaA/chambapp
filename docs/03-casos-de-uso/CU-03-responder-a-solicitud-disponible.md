# Caso de Uso

## Título del Caso de Uso
CU-03 — Responder a solicitud disponible

## Descripción
Permite al Prestador de Servicio con perfil activo recibir la notificación de una solicitud publicada que coincide con su categoría y su zona de cobertura, revisar sus datos junto con el rango de tarifa estimada de la categoría, y responder indicando la tarifa que propone, que debe estar dentro de ese rango. La respuesta queda disponible para el Cliente que publicó la solicitud.

Atiende los requerimientos funcionales [RF-03](../02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md) (Notificar solicitudes a prestadores disponibles, Problema 1), [RF-04](../02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md) (Mostrar tarifa estimada, Problema 2) y [RF-15](../02-requerimientos/funcionales/RF-15-responder-a-solicitud-de-servicio.md) (Responder a solicitud de servicio, Problema 1 y Problema 2).

Issue de construcción: [#13](https://github.com/JoelLoriaA/chambapp-if6100/issues/13).

## Actores
- **Primarios**: Prestador de Servicio
- **Secundarios**: Cliente (recibe la respuesta)

## Precondiciones
- El Prestador de Servicio tiene una sesión iniciada ([CU-09](CU-09-iniciar-sesion.md)).
- El perfil del Prestador de Servicio está en estado "Activo", verificado por el Administrador de la Plataforma ([CU-10](CU-10-verificar-prestador.md)).
- Existe una solicitud en estado "Pendiente" ([CU-01](CU-01-publicar-solicitud-de-servicio.md)) cuya categoría y zona coinciden con la categoría y la zona de cobertura del perfil del Prestador de Servicio, salvo en el caso descrito en FA-02.

## Postcondiciones
**Éxito (flujo principal):**
- La respuesta del Prestador de Servicio, con su tarifa propuesta dentro del rango de la categoría, queda registrada para la solicitud.
- El Cliente puede ver la respuesta, con el nombre del Prestador de Servicio y su tarifa propuesta, entre las respuestas de su solicitud ([CU-04](CU-04-contratar-prestador.md)).
- La solicitud continúa en estado "Pendiente" hasta que el Cliente contrate a un prestador.

**Sin respuesta nueva (FA-01, FA-02 y FA-04):**
- No se registra ninguna respuesta nueva del Prestador de Servicio para la solicitud.
- Cuando el Prestador de Servicio descarta la solicitud (FA-01), esta deja de aparecer entre sus solicitudes disponibles.

## Flujo Principal
1. El **Prestador de Servicio** recibe la notificación de una nueva solicitud que coincide con su categoría y su zona de cobertura.
2. El **Prestador de Servicio** abre la solicitud.
3. El sistema muestra al **Prestador de Servicio** la categoría, la zona aproximada, la descripción y el rango de tarifa estimada de la categoría, el mismo que vio el **Cliente**.
4. El **Prestador de Servicio** revisa los datos de la solicitud.
5. El **Prestador de Servicio** selecciona la opción de responder a la solicitud.
6. El **Prestador de Servicio** indica la tarifa que propone, con el traslado incluido.
7. El **Prestador de Servicio** envía su respuesta.
8. El sistema valida que la tarifa propuesta esté dentro del rango de tarifa estimada de la categoría.
9. El sistema registra la respuesta y muestra al **Prestador de Servicio** la confirmación de que su respuesta fue enviada.
10. El **Cliente** ve la respuesta, con el nombre del **Prestador de Servicio** y su tarifa propuesta, entre las respuestas de su solicitud.

## Flujos Alternativos
### FA-01: El Prestador de Servicio descarta la solicitud
1. El **Prestador de Servicio** selecciona la opción de descartar la solicitud (después del paso 4 del flujo principal).
2. El sistema registra el descarte del **Prestador de Servicio** para esa solicitud (tabla `service_request_dismissals`, una fila por solicitud y prestador), la retira de sus solicitudes disponibles y no registra ninguna respuesta.
3. El caso de uso termina.

El descarte es definitivo: si el **Prestador de Servicio** intenta responder después a esa solicitud, el sistema informa que la solicitud ya no está disponible. Una solicitud a la que el prestador ya respondió no se puede descartar.

### FA-02: La solicitud ya no está disponible
1. El **Prestador de Servicio** abre una solicitud que ya no está en estado "Pendiente" (paso 2 del flujo principal).
2. El sistema informa que la solicitud ya no está disponible y no permite responderla.
3. El caso de uso termina.

El sistema vuelve a validar el estado "Pendiente" después de bloquear la solicitud, de modo que una respuesta simultánea a una contratación ([CU-04](CU-04-contratar-prestador.md)) no se registra.

### FA-03: Falta la tarifa propuesta
1. El **Prestador de Servicio** envía su respuesta sin haber indicado una tarifa (paso 7 del flujo principal).
2. El sistema no registra la respuesta e informa que debe indicar la tarifa que propone.
3. El **Prestador de Servicio** indica la tarifa.
4. El caso de uso continúa en el paso 7 del flujo principal.

### FA-04: El Prestador de Servicio ya respondió a la solicitud
1. El **Prestador de Servicio** abre una solicitud a la que ya respondió (paso 2 del flujo principal).
2. El sistema muestra la respuesta registrada, con su tarifa propuesta, y no permite enviar una segunda respuesta.
3. El caso de uso termina.

Este flujo se atiende con el detalle de la solicitud por su identificador; no hay una lista de "mis respuestas". La respuesta se muestra aunque la solicitud ya no esté en estado "Pendiente".

### FA-05: Tarifa fuera de rango
1. El sistema detecta en el paso 8 del flujo principal que la tarifa propuesta es menor que la tarifa mínima o mayor que la tarifa máxima de la categoría, tomadas del rango guardado en la solicitud al publicarla (no de la categoría vigente).
2. El sistema no registra la respuesta e informa el rango dentro del cual debe estar la tarifa.
3. El **Prestador de Servicio** indica una tarifa dentro del rango.
4. El caso de uso continúa en el paso 7 del flujo principal.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-03.png)

## Requerimientos Especiales
- La notificación llega a todos los prestadores con perfil en estado "Activo" que cumplan categoría y zona de cobertura en menos de 30 segundos tras la publicación de la solicitud (criterio de aceptación de [RF-03](../02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md)).
- Un prestador con perfil en estado "Pendiente de verificación" o "Rechazado", o fuera de la zona de cobertura de la solicitud, no recibe la notificación (criterios de aceptación de [RF-03](../02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md)).
- Si el saldo pendiente del Prestador de Servicio supera ₡30 000, no recibe notificaciones de solicitudes con pago en efectivo hasta que su saldo baje de ese límite (criterio de aceptación de [RF-03](../02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md), [CU-17](CU-17-liquidar-ganancias-al-prestador.md)).
- El rango de tarifa estimada es el de la categoría de la solicitud, formado por su tarifa mínima y su tarifa máxima, y es el mismo que vio el Cliente al publicar (criterios de aceptación de [RF-04](../02-requerimientos/funcionales/RF-04-mostrar-tarifa-estimada.md)).
- El sistema no registra una tarifa propuesta menor que la tarifa mínima ni mayor que la tarifa máxima de la categoría, ni una respuesta sin tarifa (criterios de aceptación de [RF-15](../02-requerimientos/funcionales/RF-15-responder-a-solicitud-de-servicio.md)).
- El sistema no permite responder a una solicitud que ya no está en estado "Pendiente", ni que un mismo Prestador de Servicio registre más de una respuesta para la misma solicitud (criterios de aceptación de [RF-15](../02-requerimientos/funcionales/RF-15-responder-a-solicitud-de-servicio.md)).
- [RS-02](../02-requerimientos/suplementarios/RS-02-privacidad-y-retencion-de-contacto-hasta-confirmacion.md): el Prestador de Servicio ve solo la zona aproximada de la solicitud; la ubicación exacta y el teléfono del Cliente permanecen enmascarados hasta que el servicio cambie a estado "Confirmado" ([CU-04](CU-04-contratar-prestador.md)).

## Decisiones de construcción (provisionales)
- **Disponibilidad:** el prestador ve las solicitudes "Pendiente" que no ha respondido ni descartado y que cumplen la regla de coincidencia de [RF-03](../02-requerimientos/funcionales/RF-03-notificar-solicitudes-a-prestadores-disponibles.md): perfil "Activo" ([CU-02](CU-02-registrar-perfil-de-prestador.md)), categoría y cantón de la solicitud entre los de su perfil (brecha 6, cubierta con [#45](https://github.com/JoelLoriaA/chambapp-if6100/issues/45)). La regla también se aplica al abrir, responder y descartar: si no se cumple, el sistema informa que la solicitud no está disponible. Una respuesta ya enviada se sigue mostrando aunque el perfil deje de coincidir (FA-04).
- **Saldo pendiente:** la regla de ₡30 000 se difiere a [CU-17](CU-17-liquidar-ganancias-al-prestador.md).
- **Aviso al prestador:** en lugar de una notificación, la lista de solicitudes disponibles se refresca sola cada 5 segundos (decisión 4e de [#34](https://github.com/JoelLoriaA/chambapp-if6100/issues/34)); el aviso push o por correo queda fuera del núcleo.
- **Identificación:** el prestador y el cliente se identifican por la cuenta de la sesión; el perfil del prestador ([CU-02](CU-02-registrar-perfil-de-prestador.md)) se enlaza a esa cuenta.
- **Tarifa:** solo se aceptan montos enteros en colones.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-03-responder-a-solicitud-disponible.feature`](../04-pruebas/CU-03-responder-a-solicitud-disponible.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Jorge Brenes Campos (perfil activo en "Reparación de urgencia", zona Cartago, Paraíso y Oreamuno) recibe la notificación de la solicitud SOL-0217, la abre, propone ₡30 000 y envía su respuesta. | Ve la categoría "Reparación de urgencia", la zona "Cartago", la descripción y el rango ₡20 000 a ₡45 000, sin la ubicación exacta; su respuesta queda registrada y Andrea Chaves Rojas la ve entre las respuestas de SOL-0217. |
| **FA-01:** Jorge descarta la solicitud SOL-0217 después de revisarla. | No se registra ninguna respuesta y SOL-0217 deja de aparecer entre sus solicitudes disponibles. |
| **FA-02:** Jorge abre SOL-0217 cuando Andrea ya contrató a otro prestador. | Se informa que la solicitud ya no está disponible y no se permite responder. |
| **FA-03:** Jorge envía su respuesta sin indicar tarifa. | No se registra la respuesta y se informa que debe indicar la tarifa que propone. |
| **FA-04:** Jorge abre SOL-0217 después de haber respondido con ₡30 000. | Se muestra su respuesta de ₡30 000 y no se permite enviar otra. |
| **FA-05:** Jorge propone ₡50 000 para SOL-0217 (rango ₡20 000 a ₡45 000). | No se registra la respuesta y se informa que la tarifa debe estar entre ₡20 000 y ₡45 000. |
| **Saldo pendiente:** Carlos Méndez Solano (perfil activo en "Flete", saldo pendiente ₡36 000) coincide con la solicitud SOL-0245, publicada con pago en efectivo. | Carlos no recibe la notificación de SOL-0245. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
