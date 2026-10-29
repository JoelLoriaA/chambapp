# Caso de Uso

## Título del Caso de Uso
CU-17 — Liquidar ganancias al prestador

## Descripción
Cada lunes a las 4:00 a. m. el sistema cierra el periodo semanal y calcula la liquidación de cada Prestador de Servicio: suma lo cobrado con tarjeta por sus servicios completados, resta las comisiones retenidas y su saldo pendiente, y solicita al procesador de pagos la transferencia del resultado a la cuenta bancaria del prestador. El Prestador de Servicio recibe la notificación de su liquidación y puede consultar el detalle de esa y de las anteriores.

El flujo principal describe la liquidación de un Prestador de Servicio; el sistema repite los pasos 2 a 7 para cada prestador con servicios completados o con saldo pendiente en el periodo.

Atiende el requerimiento funcional [RF-17](../02-requerimientos/funcionales/RF-17-liquidar-ganancias-al-prestador.md) (Liquidar ganancias al prestador, Problema 4).

Issue de construcción: [#27](https://github.com/JoelLoriaA/chambapp-if6100/issues/27).

## Actores
- **Primarios**: Tiempo (cierre semanal del lunes a las 4:00 a. m.)
- **Secundarios**: Procesador de pagos (sistema externo), Prestador de Servicio

## Precondiciones
- Es lunes a las 4:00 a. m., hora de Costa Rica.
- El periodo que se liquida va del lunes anterior a las 4:00 a. m. hasta este lunes a las 4:00 a. m.
- Las comisiones de los servicios completados en el periodo ya están calculadas (RF-14, CU-07).

## Postcondiciones
**Éxito (flujo principal):**
- La liquidación del Prestador de Servicio queda registrada con el detalle de sus servicios, comisiones y saldo descontado.
- El monto de la liquidación quedó transferido a la cuenta bancaria del Prestador de Servicio y su saldo pendiente quedó en ₡0.
- El Prestador de Servicio fue notificado del monto transferido.

**Liquidación negativa (FA-01):**
- No se hizo ninguna transferencia y la diferencia quedó como saldo pendiente para el siguiente periodo.

**Transferencia sin confirmar (FA-02):**
- La liquidación queda en estado "En proceso" hasta que el procesador de pagos confirme la transferencia.

## Flujo Principal
1. El **Tiempo** marca el lunes a las 4:00 a. m., hora de cierre del periodo semanal.
2. El sistema reúne los servicios que el **Prestador de Servicio** completó durante el periodo, con su método de pago, su tarifa final y su comisión.
3. El sistema calcula el monto de la liquidación: lo cobrado con tarjeta, menos las comisiones retenidas, menos el saldo pendiente del **Prestador de Servicio**.
4. El sistema registra la liquidación con el detalle de los servicios, el total cobrado con tarjeta, las comisiones retenidas, el saldo pendiente descontado y el monto resultante.
5. El sistema solicita al **Procesador de pagos** la transferencia del monto a la cuenta bancaria registrada en el perfil del **Prestador de Servicio** (CU-02).
6. El **Procesador de pagos** confirma la transferencia.
7. El sistema marca la liquidación como "Transferida", deja el saldo pendiente del **Prestador de Servicio** en ₡0 y le notifica el monto transferido.
8. El **Prestador de Servicio** consulta el detalle de la liquidación, con la cuenta bancaria de destino identificada por sus últimos cuatro dígitos.

## Flujos Alternativos
### FA-01: La liquidación resulta negativa
1. El sistema obtiene en el paso 3 del flujo principal un monto negativo, porque el saldo pendiente y las comisiones superan lo cobrado con tarjeta.
2. El sistema registra la liquidación sin transferencia y deja la diferencia como saldo pendiente del **Prestador de Servicio** para el siguiente periodo.
3. El sistema notifica al **Prestador de Servicio** que no hubo transferencia y cuál es su nuevo saldo pendiente.
4. El caso de uso continúa en el paso 8 del flujo principal.

### FA-02: El Procesador de pagos no confirma la transferencia
1. El **Procesador de pagos** no confirma la transferencia en el paso 6 del flujo principal.
2. El sistema marca la liquidación como "En proceso".
3. El **Procesador de pagos** confirma la transferencia más tarde.
4. El caso de uso continúa en el paso 7 del flujo principal.

### FA-03: El Prestador de Servicio no tiene movimientos en el periodo
1. El sistema no encuentra servicios completados del **Prestador de Servicio** en el periodo y su saldo pendiente es ₡0 (paso 2 del flujo principal).
2. El sistema no registra ninguna liquidación para ese **Prestador de Servicio**.
3. El caso de uso termina para ese **Prestador de Servicio**.

### FA-04: El Prestador de Servicio consulta liquidaciones anteriores
1. El **Prestador de Servicio** selecciona la opción de consultar sus liquidaciones (en cualquier momento después del paso 7 del flujo principal).
2. El sistema muestra sus liquidaciones de la más reciente a la más antigua, con el periodo que cubre cada una, el monto transferido y el estado de la transferencia.
3. El **Prestador de Servicio** selecciona una liquidación.
4. El caso de uso continúa en el paso 8 del flujo principal.

## Prototipos
Pantallas del prototipo de baja fidelidad:
![Prototipo](prototipos/CU-17.png)

## Requerimientos Especiales
- La liquidación se calcula cada lunes a las 4:00 a. m., hora de Costa Rica, y cubre los servicios completados desde el lunes anterior a la misma hora (criterio de aceptación de RF-17).
- Monto de la liquidación = cobrado con tarjeta − comisiones retenidas − saldo pendiente (criterio de aceptación de RF-17).
- Las comisiones y el saldo pendiente se calculan según RF-14 (CU-07): la comisión de un servicio pagado con tarjeta queda retenida y la de un servicio pagado en efectivo se suma al saldo pendiente.
- Mientras el saldo pendiente supere ₡30 000, el Prestador de Servicio solo recibe solicitudes con pago con tarjeta (RF-03, CU-03).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), puntos 1 y 2: cada Prestador de Servicio consulta únicamente sus propias liquidaciones.
- El retiro anticipado de ganancias antes del cierre semanal queda fuera del alcance de este entregable.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-17-liquidar-ganancias-al-prestador.feature`](../04-pruebas/CU-17-liquidar-ganancias-al-prestador.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Lunes 19 de octubre de 2026, 4:00 a. m. Jorge Brenes Campos completó en el periodo SOL-0217 (tarjeta, ₡30 000), SOL-0222 (tarjeta, ₡25 000) y SOL-0226 (efectivo, ₡28 000). | Cobrado con tarjeta ₡55 000, comisiones retenidas ₡8 250, saldo pendiente descontado ₡4 200, transferidos ₡42 550 a la cuenta terminada en 0912; saldo pendiente ₡0. |
| **FA-01:** Carlos Méndez Solano tiene ₡36 000 de saldo pendiente y completó en el periodo un servicio con tarjeta de ₡30 000 (comisión ₡3 600). | No hay transferencia y su saldo pendiente queda en ₡9 600. |
| **FA-02:** El procesador no confirma la transferencia de ₡42 550 de Jorge al momento del cierre. | La liquidación queda "En proceso" y pasa a "Transferida" cuando el procesador confirma. |
| **FA-03:** Mario Solís Vega no completó servicios en el periodo y su saldo pendiente es ₡0. | No se registra liquidación para Mario. |
| **FA-04:** Jorge consulta sus liquidaciones del 12 y del 19 de octubre. | Las ve de la más reciente a la más antigua y abre el detalle de la del 19. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-21
