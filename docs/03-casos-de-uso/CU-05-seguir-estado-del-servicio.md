# Caso de Uso

## Título del Caso de Uso
CU-05 — Seguir estado del servicio

## Descripción
Permite al Prestador de Servicio registrar el avance del servicio contratado y al Cliente seguirlo. El estado del servicio es uno de estos: Confirmado, En camino, En ejecución, Completado o Cancelado. El Prestador de Servicio lo actualiza en cada etapa, de "Confirmado" a "En camino", "En ejecución" y "Completado"; cada cambio es visible para ambos y se notifica al Cliente. La cancelación, que lleva el servicio a "Cancelado", se describe en [CU-15](CU-15-cancelar-servicio.md).

Atiende el requerimiento funcional [RF-06](../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) (Registrar y mostrar estado del servicio, Problema 2).

Issue de construcción: [#15](https://github.com/JoelLoriaA/chambapp-if6100/issues/15).

## Actores
- **Primarios**: Cliente, Prestador de Servicio
- **Secundarios**: Ninguno

## Precondiciones
- El Cliente y el Prestador de Servicio tienen una sesión iniciada ([CU-09](CU-09-iniciar-sesion.md)).
- El servicio se encuentra en estado "Confirmado" ([CU-04](CU-04-contratar-prestador.md)).

## Postcondiciones
**Éxito (flujo principal):**
- El servicio queda en estado "Completado", visible para el Cliente y el Prestador de Servicio.
- El Cliente recibió una notificación por cada cambio de estado.
- El Cliente puede calificar el servicio ([CU-06](CU-06-calificar-servicio-recibido.md)).

**Diferido a otros casos de uso:** en la construcción actual el único método de pago es el efectivo y no existe la reserva. Al pasar a "Completado" el evento queda publicado, y estos efectos los atienden sus propios casos de uso:
- Cobro a tarjeta y liberación de la reserva: [CU-16](CU-16-pagar-servicio.md).
- Cálculo y registro de la comisión de la plataforma: [CU-16](CU-16-pagar-servicio.md) y [RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md).
- Generación del comprobante del servicio: [CU-13](CU-13-consultar-comprobante-del-servicio.md).

**Sin cambios (FA-01):**
- El servicio conserva su estado y el Cliente no recibe ninguna notificación.

## Flujo Principal
1. El **Prestador de Servicio** abre el servicio que se encuentra en estado "Confirmado".
2. El sistema muestra al **Prestador de Servicio** el estado actual del servicio.
3. El **Prestador de Servicio** registra el estado "En camino".
4. El sistema muestra el estado "En camino" al **Prestador de Servicio** y al **Cliente**, y notifica el cambio al **Cliente**.
5. El **Cliente** abre el servicio y ve el estado "En camino".
6. El **Prestador de Servicio** registra el estado "En ejecución".
7. El sistema muestra el estado "En ejecución" al **Prestador de Servicio** y al **Cliente**, y notifica el cambio al **Cliente**.
8. El **Prestador de Servicio** registra el estado "Completado".
9. El sistema muestra el estado "Completado" al **Prestador de Servicio** y al **Cliente**, y notifica el cambio al **Cliente**.
10. El **Cliente** ve el estado "Completado" y puede calificar el servicio ([CU-06](CU-06-calificar-servicio-recibido.md)).

## Flujos Alternativos
### FA-01: El Prestador de Servicio intenta registrar un estado fuera de secuencia
1. El **Prestador de Servicio** intenta registrar un estado que no es el siguiente en la secuencia, por ejemplo "Completado" cuando el servicio está en "Confirmado" (paso 3 del flujo principal).
2. El sistema no registra el cambio, informa cuál es el siguiente estado permitido y mantiene el estado actual.
3. El caso de uso continúa en el paso 3 del flujo principal.

Si alguna de las partes cancela el servicio, ver [CU-15](CU-15-cancelar-servicio.md).

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-05.png)

## Requerimientos Especiales
- El sistema registra y muestra cada cambio de estado al Cliente y al Prestador de Servicio en un plazo no mayor a 10 segundos ([RF-06](../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md)).
- El Cliente recibe una notificación ante cada cambio de estado (criterio de aceptación de [RF-06](../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md)).
- Al pasar el servicio a "Completado", el sistema no realiza ningún cobro porque el pago es en efectivo.
- **Diferido a [CU-16](CU-16-pagar-servicio.md):** cuando exista el pago con tarjeta, al pasar a "Completado" el sistema cobrará la tarifa final y liberará la diferencia con la reserva.
- **Diferido a [CU-16](CU-16-pagar-servicio.md) y [RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md):** el cálculo y registro de la comisión de la plataforma al pasar a "Completado".
- **Diferido a [CU-13](CU-13-consultar-comprobante-del-servicio.md):** la generación del comprobante del servicio al pasar a "Completado".

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-05-seguir-estado-del-servicio.feature`](../04-pruebas/CU-05-seguir-estado-del-servicio.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal (1 de 3):** Con el servicio de SOL-0217 "Confirmado", Jorge Brenes Campos registra "En camino". | En menos de 10 segundos, Jorge y Andrea Chaves Rojas ven "En camino" y Andrea recibe una notificación con ese cambio. |
| **Flujo Principal (2 de 3):** Con el servicio de SOL-0217 "En camino", Jorge registra "En ejecución". | En menos de 10 segundos, Jorge y Andrea ven "En ejecución" y Andrea recibe una notificación con ese cambio. |
| **Flujo Principal (3 de 3):** Con el servicio de SOL-0217 "En ejecución", tarifa final ₡30 000 y pago en efectivo, Jorge registra "Completado". | En menos de 10 segundos, Jorge y Andrea ven "Completado" y Andrea recibe la notificación; no se realiza ningún cobro y Andrea puede calificar. |
| **Diferido a CU-16:** Con el servicio de SOL-0217 "En ejecución", tarifa final ₡30 000 y reserva de ₡45 000 en la Visa terminada en 4821, Jorge registra "Completado". | Se cobran ₡30 000 y se liberan ₡15 000. No se prueba mientras no exista el pago con tarjeta. |
| **Diferido a CU-16 / RF-14:** Con el servicio de SOL-0217 "En ejecución", tarifa final ₡30 000 y comisión de la categoría de 15 %, Jorge registra "Completado". | La comisión de ₡4 500 queda registrada. |
| **Diferido a CU-13:** Con el servicio de SOL-0217 "En ejecución", Jorge registra "Completado". | El comprobante de SOL-0217 queda generado. |
| **FA-01:** Jorge intenta registrar "Completado" en el servicio de SOL-0217, que está "Confirmado". | El cambio no se registra, el estado sigue "Confirmado" y el sistema informa que el siguiente estado permitido es "En camino". |

---

**Documento Preparado Por:** Emanuel Bolívar Araya Sanabria  
**Fecha:** 2026-10-25
