# Caso de Uso

## Título del Caso de Uso
CU-16 — Pagar servicio

## Descripción
Permite al Cliente elegir cómo pagará un servicio al publicar la solicitud: con una tarjeta registrada o en efectivo. Con tarjeta, el sistema pide al procesador de pagos una reserva por la tarifa máxima de la categoría antes de publicar, y cobra la tarifa final cuando el servicio pasa a estado "Completado", liberando el resto de la reserva. En efectivo, el Cliente le paga directamente al Prestador de Servicio y el sistema no reserva ni cobra nada.

Este caso de uso se ejecuta en dos momentos: la elección del método y la reserva ocurren durante la publicación de la solicitud (CU-01), y el cobro ocurre cuando el servicio se completa (CU-05). Se aclara estrictamente que la interfaz de selección visual corresponde al momento de la publicación del servicio.

Atiende el requerimiento funcional [RF-16](../02-requerimientos/funcionales/RF-16-pagar-servicio.md) (Pagar servicio, Problema 2 y Problema 4).

## Actores
- **Primarios**: Cliente
- **Secundarios**: Procesador de pagos (sistema externo)

## Precondiciones
- El Cliente tiene una sesión iniciada (CU-09).
- El Cliente está publicando una solicitud de servicio (CU-01) y ya eligió la categoría.

## Postcondiciones
**Éxito (flujo principal):**
- La solicitud se publicó con pago con tarjeta y una reserva aprobada por la tarifa máxima de la categoría.
- Al completarse el servicio, se cobró la tarifa final a la tarjeta y se liberó la diferencia entre la reserva y la tarifa final.
- El pago quedó registrado y la comisión del servicio quedó registrada como retenida (CU-07).

**Pago en efectivo (FA-03):**
- La solicitud se publicó con pago en efectivo, sin reserva ni cobro, y al completarse el servicio la comisión se sumó al saldo pendiente del Prestador de Servicio (CU-07).

**Reserva rechazada (FA-01):**
- La solicitud no se publicó con la tarjeta rechazada y se muestra una pantalla o estado visual de error/rechazo por parte del procesador.

**Cancelación (FA-04):**
- La reserva se liberó completa y no se cobró nada.

## Flujo Principal
1. El **Cliente** elige pagar con tarjeta durante la publicación de la solicitud (CU-01).
2. El sistema muestra las tarjetas registradas del **Cliente**, identificadas por su marca, sus últimos cuatro dígitos y una etiqueta clara de selección o estado predeterminado.
3. El **Cliente** selecciona una tarjeta.
4. El sistema solicita al **Procesador de pagos** una reserva por la tarifa máxima de la categoría de la solicitud.
5. El **Procesador de pagos** aprueba la reserva.
6. El sistema registra la reserva en la solicitud y continúa con la publicación (CU-01).
7. El servicio pasa a estado "Completado" (CU-05).
8. El sistema solicita al **Procesador de pagos** el cobro de la tarifa final a la tarjeta y la liberación de la diferencia entre la reserva y la tarifa final.
9. El **Procesador de pagos** confirma el cobro y la liberación.
10. El sistema registra el pago, registra la comisión del servicio como retenida y notifica al **Cliente** el monto cobrado.

## Flujos Alternativos
### FA-01: El Procesador de pagos rechaza la reserva
1. El **Procesador de pagos** rechaza la reserva (paso 5 del flujo principal).
2. El sistema no publica la solicitud con esa tarjeta, despliega una pantalla o estado visual de error indicando que la tarjeta fue rechazada por el procesador, e informa al **Cliente** ofreciéndole elegir otra tarjeta registrada o el pago en efectivo.
3. El **Cliente** selecciona otra tarjeta, y el caso de uso continúa en el paso 4 del flujo principal; o elige el pago en efectivo, y el caso de uso continúa en el paso 1 de FA-03.

### FA-02: El Cliente no tiene tarjetas registradas
1. El sistema detecta en el paso 2 del flujo principal que el **Cliente** no tiene tarjetas registradas.
2. El sistema dirige al **Cliente** al registro de tarjeta del **Procesador de pagos**.
3. El **Cliente** indica los datos de su tarjeta al **Procesador de pagos**.
4. El **Procesador de pagos** registra la tarjeta y entrega al sistema una referencia, junto con su marca y sus últimos cuatro dígitos.
5. El sistema guarda la referencia, la marca y los últimos cuatro dígitos, sin recibir ni guardar el número completo de la tarjeta.
6. El caso de uso continúa en el paso 3 del flujo principal.

### FA-03: El Cliente elige pagar en efectivo
1. El **Cliente** elige pagar en efectivo (paso 1 del flujo principal).
2. El sistema registra el pago en efectivo en la solicitud, sin solicitar reserva, y continúa con la publicación (CU-01).
3. El servicio pasa a estado "Completado" (CU-05) y el **Cliente** le paga la tarifa final directamente al **Prestador de Servicio**.
4. El sistema registra el pago en efectivo y suma la comisión del servicio al saldo pendiente del **Prestador de Servicio**, sin realizar ningún cobro.
5. El caso de uso termina.

### FA-04: El servicio se cancela
1. El servicio pasa a estado "Cancelado" (CU-15) después del paso 6 del flujo principal.
2. El sistema solicita al **Procesador de pagos** la liberación completa de la reserva.
3. El **Procesador de pagos** confirma la liberación.
4. El sistema registra que no se cobró nada y no calcula comisión.
5. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad (incluyendo la vista de publicación y soporte visual para el estado de rechazo por el procesador - FA-01):
![Prototipo](prototipos/CU-16.png)

## Requerimientos Especiales
- La reserva es por la tarifa máxima de la categoría vigente cuando se publicó la solicitud, y como la tarifa propuesta nunca supera ese máximo (CU-03), la reserva siempre cubre el cobro final (criterios de aceptación de RF-16 y RF-15).
- El sistema no publica una solicitud con pago con tarjeta cuando el procesador rechaza la reserva (criterio de aceptación de RF-16).
- Con pago en efectivo, el sistema no solicita ninguna reserva ni realiza ningún cobro (criterio de aceptación de RF-16).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), punto 7: los datos completos de la tarjeta solo los conserva el procesador de pagos; el sistema guarda únicamente la referencia, la marca y los últimos cuatro dígitos.
- En el alcance del curso, el procesador de pagos se simula: aprueba o rechaza las reservas según la tarjeta de prueba utilizada.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-16-pagar-servicio.feature`](../04-pruebas/CU-16-pagar-servicio.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Andrea Chaves Rojas publica SOL-0217 en "Reparación de urgencia" (tarifa máxima ₡45 000) con la tarjeta Visa terminada en 4821; Jorge Brenes Campos la completa con tarifa final ₡30 000. | Se reservan ₡45 000 antes de publicar; al completarse se cobran ₡30 000, se liberan ₡15 000 y la comisión de ₡4 500 queda retenida. |
| **FA-01:** Andrea elige la tarjeta Mastercard terminada en 7710 y el procesador rechaza la reserva (mostrando la pantalla de error correspondiente); luego elige la Visa terminada en 4821. | La solicitud no se publica con la 7710, se despliega el aviso de rechazo del procesador; con la 4821 la reserva se aprueba y la solicitud se publica. |
| **FA-02:** Pedro Vargas Ulate, sin tarjetas, registra una Visa terminada en 3307. | El sistema guarda solo la referencia, la marca y "3307", y Pedro continúa con la reserva. |
| **FA-03:** Andrea publica SOL-0245 en "Flete" en efectivo; Carlos Méndez Solano la completa con tarifa final ₡40 000. | No hay reserva ni cobro, y ₡4 800 de comisión se suman al saldo pendiente de Carlos. |
| **FA-04:** Andrea cancela SOL-0250, con reserva de ₡45 000 en la Visa 4821. | Se liberan los ₡45 000, no se cobra nada y no hay comisión. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19