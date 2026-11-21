# Caso de Uso

## Título del Caso de Uso
CU-15 — Cancelar servicio

## Descripción
Permite al Cliente o al Prestador de Servicio cancelar un servicio contratado antes de que esté completado. El sistema registra la cancelación con la fecha, la hora y quién la originó, notifica a la otra parte y, si el pago era con tarjeta, libera la reserva completa. Un servicio cancelado no genera cobro, comisión ni comprobante.

Atiende el requerimiento funcional [RF-06](../02-requerimientos/funcionales/RF-06-registrar-y-mostrar-estado-del-servicio.md) (Registrar y mostrar estado del servicio, Problema 2).

Issue de construcción: [#25](https://github.com/JoelLoriaA/chambapp-if6100/issues/25).

## Actores
- **Primarios**: Cliente, Prestador de Servicio
- **Secundarios**: Procesador de pagos (sistema externo, libera la reserva cuando el pago era con tarjeta)

## Precondiciones
- El usuario tiene una sesión iniciada (CU-09).
- El usuario participa como Cliente o como Prestador de Servicio en un servicio en estado "Confirmado", "En camino" o "En ejecución" (CU-04, CU-05), salvo en el caso descrito en FA-03.

## Postcondiciones
**Éxito (flujo principal, FA-01 y FA-02):**
- El servicio queda en estado "Cancelado" con la fecha, la hora y la parte que originó la cancelación.
- La otra parte fue notificada de la cancelación.
- Si el pago era con tarjeta, la reserva se liberó completa (CU-16).
- No se cobró nada, no se calculó comisión y no se generó comprobante.

**Sin cambios (FA-03 y FA-04):**
- El servicio conserva su estado.

## Flujo Principal
1. El **Cliente** abre un servicio en estado "Confirmado", "En camino" o "En ejecución".
2. El **Cliente** selecciona la opción de cancelar el servicio.
3. El sistema solicita la confirmación de la cancelación.
4. El **Cliente** confirma la cancelación.
5. El sistema registra el estado "Cancelado" con la fecha, la hora y que la canceló el **Cliente**.
6. El sistema solicita al **Procesador de pagos** la liberación completa de la reserva de la tarjeta.
7. El **Procesador de pagos** confirma la liberación.
8. El sistema muestra el servicio en estado "Cancelado" al **Cliente** y al **Prestador de Servicio**, y notifica la cancelación al **Prestador de Servicio**.

## Flujos Alternativos
### FA-01: El Prestador de Servicio cancela el servicio
1. El **Prestador de Servicio** abre el servicio y selecciona la opción de cancelarlo (pasos 1 y 2 del flujo principal).
2. El sistema solicita la confirmación de la cancelación.
3. El **Prestador de Servicio** confirma la cancelación.
4. El sistema registra el estado "Cancelado" con la fecha, la hora y que la canceló el **Prestador de Servicio**.
5. El caso de uso continúa en el paso 6 del flujo principal, y la notificación del paso 8 la recibe el **Cliente**.

### FA-02: El servicio se pagaba en efectivo
1. El servicio que se cancela se publicó con pago en efectivo (paso 6 del flujo principal).
2. El sistema no solicita ninguna liberación, porque no hay reserva.
3. El caso de uso continúa en el paso 8 del flujo principal.

### FA-03: El servicio ya está completado o cancelado
1. El usuario abre un servicio en estado "Completado" o "Cancelado" (paso 1 del flujo principal).
2. El sistema no ofrece la opción de cancelar e informa que el servicio ya no se puede cancelar.
3. El caso de uso termina.

### FA-04: El usuario no confirma la cancelación
1. El usuario no confirma la cancelación (paso 4 del flujo principal).
2. El sistema conserva el estado del servicio y no notifica a la otra parte.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-15.png)

## Requerimientos Especiales
- Toda cancelación, sin importar quién la origine, queda registrada con marca de tiempo (criterio de aceptación de RF-06).
- El cambio a "Cancelado" se muestra a ambas partes en un plazo no mayor a 10 segundos (RF-06).
- Un servicio cancelado no genera comprobante (criterio de aceptación de RF-08) ni comisión ([RF-14](../02-requerimientos/funcionales/RF-14-calcular-comision-de-la-plataforma.md)).
- Si el pago era con tarjeta, la reserva se libera completa ([CU-16](CU-16-pagar-servicio.md), FA-04).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md): solo el Cliente y el Prestador de Servicio que participan en el servicio pueden cancelarlo.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-15-cancelar-servicio.feature`](../04-pruebas/CU-15-cancelar-servicio.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas cancela a las 9:42 a. m. del 21 de octubre de 2026 el servicio de SOL-0250 (Reparación de urgencia, "En camino" con Jorge Brenes Campos), con reserva de ₡45 000 en la Visa terminada en 4821, y confirma. | El servicio queda "Cancelado" el 2026-10-21 a las 9:42 a. m., cancelado por la Cliente; se liberan los ₡45 000; Jorge recibe la notificación; no hay cobro, comisión ni comprobante. |
| **FA-01:** Jorge cancela el servicio de SOL-0250 y confirma. | El servicio queda "Cancelado", cancelado por el Prestador; se liberan los ₡45 000 y Andrea recibe la notificación. |
| **FA-02:** Andrea cancela el servicio de SOL-0252 (Flete, pago en efectivo, "Confirmado" con Carlos Méndez Solano). | El servicio queda "Cancelado" sin ninguna liberación de reserva, y Carlos recibe la notificación. |
| **FA-03:** Andrea abre el servicio de SOL-0217, ya "Completado". | No se ofrece la opción de cancelar y se informa que ya no se puede cancelar. |
| **FA-04:** Andrea selecciona cancelar el servicio de SOL-0250 y no confirma. | El servicio sigue "En camino" y Jorge no recibe ninguna notificación. |

---

**Documento Preparado Por:** Joel Loría Arcia  
**Fecha:** 2026-10-24
