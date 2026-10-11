# Plantilla de Caso de Uso
 
## Título del Caso de Uso
CU-03 — Responder a solicitud disponible
 
## Descripción
Permite al Prestador de Servicio recibir la notificación de una solicitud publicada que coincide con su categoría y zona de cobertura, revisar sus datos junto con el rango de tarifa estimada, y responder indicando la tarifa que propone. La respuesta queda visible para el Cliente que publicó la solicitud.
 
Atiende los requerimientos funcionales RF-03 (Notificar solicitudes a prestadores disponibles, Problema 1) y RF-04 (Mostrar tarifa estimada, Problema 2).
 
## Actores
- **Primarios**: Prestador de Servicio
- **Secundarios**: Cliente
## Precondiciones
- El Prestador de Servicio tiene un perfil activo (CU-02).
- Existe una solicitud en estado "Pendiente" (CU-01) cuya categoría y zona coinciden con la categoría y la zona de cobertura del perfil del Prestador de Servicio.
## Postcondiciones
**Éxito (flujo principal):**
- La respuesta del Prestador de Servicio, con su tarifa propuesta, queda registrada para la solicitud.
- El Cliente puede ver la respuesta entre las respuestas de su solicitud (CU-04).
- La solicitud continúa en estado "Pendiente" hasta que el Cliente confirme a un prestador.
**Falla o cancelación (FA-01, FA-02, FA-04):**
- No se registra ninguna respuesta nueva del Prestador de Servicio para la solicitud.
- Cuando el Prestador de Servicio descarta la solicitud (FA-01), esta deja de aparecer entre sus solicitudes disponibles.
## Flujo Principal
1. El Prestador de Servicio recibe la notificación de una nueva solicitud que coincide con su categoría y su zona de cobertura.
2. El Prestador de Servicio abre la solicitud.
3. El sistema muestra al Prestador de Servicio la categoría, la zona aproximada, la descripción y el rango de tarifa estimada de la solicitud.
4. El Prestador de Servicio revisa los datos de la solicitud.
5. El Prestador de Servicio selecciona la opción de responder a la solicitud.
6. El Prestador de Servicio indica la tarifa que propone.
7. El Prestador de Servicio envía su respuesta.
8. El sistema registra la respuesta y muestra al Prestador de Servicio la confirmación de que su respuesta fue enviada.
9. El Cliente ve la respuesta del Prestador de Servicio entre las respuestas de su solicitud.
## Flujos Alternativos
### FA-01: El Prestador de Servicio descarta la solicitud
1. El Prestador de Servicio selecciona la opción de descartar la solicitud (después del paso 4 del flujo principal).
2. El sistema retira la solicitud de las solicitudes disponibles del Prestador de Servicio y no registra ninguna respuesta.
3. El caso de uso termina.
### FA-02: La solicitud ya no está disponible
1. El Prestador de Servicio abre una solicitud que ya no está en estado "Pendiente" (paso 2 del flujo principal).
2. El sistema informa que la solicitud ya no está disponible y no permite responderla.
3. El caso de uso termina.
### FA-03: Falta la tarifa propuesta
1. El Prestador de Servicio envía su respuesta sin haber indicado una tarifa (paso 7 del flujo principal).
2. El sistema no registra la respuesta e informa que debe indicar la tarifa que propone.
3. El Prestador de Servicio indica la tarifa.
4. El caso de uso continúa en el paso 7 del flujo principal.
### FA-04: El Prestador de Servicio ya respondió a la solicitud
1. El Prestador de Servicio abre una solicitud a la que ya respondió (paso 2 del flujo principal).
2. El sistema muestra la respuesta registrada, con su tarifa propuesta, y no permite enviar una segunda respuesta.
3. El caso de uso termina.
## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-03.png)
 

 
## Requerimientos Especiales
- La notificación llega a todos los prestadores activos que cumplan categoría y radio de cobertura en menos de 30 segundos tras la publicación de la solicitud (criterio de aceptación de RF-03).
- Un prestador fuera de la zona de cobertura de la solicitud no recibe la notificación (criterio de aceptación de RF-03).
- El rango de tarifa estimada se calcula según la categoría del servicio y la distancia (RF-04).
- RS-02: el Prestador de Servicio ve solo la zona aproximada de la solicitud; la ubicación exacta y el teléfono del Cliente permanecen enmascarados hasta que el servicio cambie a estado "Confirmado" (CU-04).
- RS-01: la plataforma mantiene un tiempo de actividad mínimo del 99.0 % entre las 6:00 a. m. y las 10:00 p. m., hora de Costa Rica.
## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-03-responder-a-solicitud-disponible.feature`](../04-pruebas/CU-03-responder-a-solicitud-disponible.feature).
 
| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Jorge Brenes Campos (perfil activo en "Reparación de urgencia", zona Cartago, Paraíso y Oreamuno) recibe la notificación de la solicitud SOL-0217, la abre, propone ₡25 000 y envía su respuesta. | Ve la categoría "Reparación de urgencia", la zona "Cartago", la descripción y el rango ₡20 000 a ₡30 000, sin la ubicación exacta; su respuesta queda registrada y Andrea Chaves Rojas la ve entre las respuestas de SOL-0217. |
| **FA-01:** Jorge descarta la solicitud SOL-0217 después de revisarla. | No se registra ninguna respuesta y SOL-0217 deja de aparecer entre sus solicitudes disponibles. |
| **FA-02:** Jorge abre SOL-0217 cuando ya tiene un prestador confirmado. | Se informa que la solicitud ya no está disponible y no se permite responder. |
| **FA-03:** Jorge envía su respuesta sin indicar tarifa. | No se registra la respuesta y se informa que debe indicar la tarifa que propone. |
| **FA-04:** Jorge abre SOL-0217 después de haber respondido con ₡25 000. | Se muestra su respuesta de ₡25 000 y no se permite enviar otra. |
 
---
 
**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-09-19