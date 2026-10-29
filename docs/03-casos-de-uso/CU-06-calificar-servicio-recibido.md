# Caso de Uso

## Título del Caso de Uso
CU-06 — Calificar servicio recibido

## Descripción
Permite al Cliente calificar al Prestador de Servicio con una puntuación de 1 a 5 y un comentario opcional una vez que el servicio está en estado "Completado". La calificación se refleja en el promedio del perfil público del prestador, de modo que futuros clientes conozcan la experiencia de otros.

Atiende el requerimiento funcional [RF-07](../02-requerimientos/funcionales/RF-07-calificar-al-prestador.md) (Calificar al prestador, Problema 1).

Issue de construcción: [#16](https://github.com/JoelLoriaA/chambapp-if6100/issues/16).

## Actores
- **Primarios**: Cliente
- **Secundarios**: Ninguno

## Precondiciones
- El Cliente tiene una sesión iniciada ([CU-09](CU-09-iniciar-sesion.md)).
- El servicio se encuentra en estado "Completado" ([CU-05](CU-05-seguir-estado-del-servicio.md)), salvo en el caso descrito en FA-02.
- El Cliente aún no ha calificado ese servicio (aplica al flujo principal; FA-04 cubre el caso contrario).

## Postcondiciones
**Éxito (flujo principal):**
- La calificación del Cliente, con su puntuación y su comentario, queda registrada para el servicio.
- El promedio de calificación del Prestador de Servicio queda recalculado y visible en su perfil público.

**Éxito (FA-03):**
- La calificación queda registrada solo con la puntuación, sin comentario, y el promedio del Prestador de Servicio queda recalculado.

**Falla o cancelación (FA-02, FA-04):**
- No se registra ninguna calificación nueva y el promedio del Prestador de Servicio no cambia.

## Flujo Principal
1. El **Cliente** abre el servicio en estado "Completado" desde su historial de servicios ([CU-12](CU-12-consultar-historial-de-servicios.md)).
2. El sistema muestra la opción de calificar al **Prestador de Servicio**.
3. El **Cliente** selecciona la opción de calificar.
4. El **Cliente** elige una puntuación de 1 a 5.
5. El **Cliente** redacta un comentario sobre el servicio recibido.
6. El **Cliente** envía la calificación.
7. El sistema registra la calificación y muestra al **Cliente** la confirmación junto con el nuevo promedio del **Prestador de Servicio** en su perfil público.

## Flujos Alternativos
### FA-01: El Cliente envía la calificación sin puntuación
1. El **Cliente** envía la calificación sin haber elegido una puntuación (paso 6 del flujo principal).
2. El sistema no registra la calificación e informa que debe elegir una puntuación de 1 a 5.
3. El **Cliente** elige una puntuación.
4. El caso de uso continúa en el paso 6 del flujo principal.

### FA-02: El servicio no está en estado "Completado"
1. El **Cliente** abre un servicio en estado "Confirmado", "En camino", "En ejecución" o "Cancelado".
2. El sistema no ofrece la opción de calificar e informa que solo se pueden calificar servicios en estado "Completado".
3. El caso de uso termina.

### FA-03: El Cliente omite el comentario
1. El **Cliente** elige una puntuación de 1 a 5 (paso 4 del flujo principal).
2. El **Cliente** no redacta ningún comentario y envía la calificación.
3. El sistema registra la calificación solo con la puntuación y muestra al **Cliente** la confirmación junto con el nuevo promedio del **Prestador de Servicio**.

### FA-04: El Cliente ya calificó el servicio
1. El **Cliente** abre un servicio en estado "Completado" que ya calificó.
2. El sistema informa que el servicio ya fue calificado y muestra la calificación registrada.
3. El sistema no permite registrar una segunda calificación.
4. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-06.png)


## Requerimientos Especiales
- La opción de calificar solo está disponible cuando el estado del servicio es "Completado" (criterio de aceptación de [RF-07](../02-requerimientos/funcionales/RF-07-calificar-al-prestador.md)).
- El promedio de calificación del Prestador de Servicio queda actualizado en un plazo no mayor a 5 segundos después de registrarse cada calificación nueva (criterio de aceptación de [RF-07](../02-requerimientos/funcionales/RF-07-calificar-al-prestador.md)).
- La puntuación es un valor entero entre 1 y 5 y el comentario es opcional ([RF-07](../02-requerimientos/funcionales/RF-07-calificar-al-prestador.md)).
- Cada servicio admite una única calificación del Cliente.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-06-calificar-servicio-recibido.feature`](../04-pruebas/CU-06-calificar-servicio-recibido.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas, con el servicio de SOL-0217 "Completado", califica a Jorge Brenes Campos (promedio previo 4.5 con 4 calificaciones) con 5 y el comentario "Llegó puntual y resolvió la fuga en menos de una hora." | La calificación queda registrada y el promedio de Jorge pasa a 4.6 con 5 calificaciones. |
| **FA-01:** Andrea envía la calificación sin elegir puntuación. | No se registra la calificación, se informa que debe elegir de 1 a 5 y el promedio de Jorge sigue en 4.5. |
| **FA-02:** Andrea abre el servicio de SOL-0218 en estado "En ejecución". | No aparece la opción de calificar y se informa que solo se califican servicios "Completado". |
| **FA-03:** Daniela Quesada Umaña califica con 3, sin comentario, a Luis Mora Solano (promedio previo 4.8 con 5 calificaciones). | La calificación se registra solo con la puntuación y el promedio de Luis pasa a 4.5 con 6 calificaciones. |
| **FA-04:** Andrea abre nuevamente el servicio de SOL-0217 que ya calificó. | Se informa que ya fue calificado, se muestra su calificación de 5 y el promedio de Jorge no cambia. |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25