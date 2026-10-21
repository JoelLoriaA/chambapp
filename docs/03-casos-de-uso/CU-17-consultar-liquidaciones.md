# Caso de Uso

## Título del Caso de Uso
CU-17 — Consultar liquidaciones

## Descripción
Permite al Prestador de Servicio consultar sus liquidaciones semanales: cuánto se cobró con tarjeta por sus servicios completados, cuánto se le descontó en comisiones y en saldo pendiente, y cuánto se le transfirió a su cuenta bancaria. El sistema calcula cada liquidación los lunes y solicita la transferencia al procesador de pagos; este caso de uso es la forma en que el prestador comprueba ese cálculo.

Atiende el requerimiento funcional [RF-17](../02-requerimientos/funcionales/RF-17-liquidar-ganancias-al-prestador.md) (Liquidar ganancias al prestador, Problema 4).

## Actores
- **Primarios**: Prestador de Servicio
- **Secundarios**: Procesador de pagos (sistema externo, confirma las transferencias)

## Precondiciones
- El Prestador de Servicio tiene una sesión iniciada (CU-09) y su perfil está en estado "Activo" (CU-10).
- Cada lunes, el sistema calculó la liquidación de la semana anterior, de lunes a domingo, según las reglas de la sección Requerimientos Especiales.

## Postcondiciones
- El Prestador de Servicio consultó sus liquidaciones, el listado general de semanas y el detalle de la seleccionada.
- La consulta no modifica ninguna liquidación ni el saldo pendiente.

## Flujo Principal
1. El **Prestador de Servicio** selecciona la opción de consultar sus liquidaciones.
2. El sistema muestra una vista con el listado general de liquidaciones del **Prestador de Servicio**, ordenadas de la más reciente a la más antigua, indicando para cada una la semana que cubre, el monto transferido y el estado de la transferencia.
3. El **Prestador de Servicio** selecciona una liquidación específica de la lista.
4. El sistema muestra los servicios completados de esa semana con su fecha, su método de pago, su tarifa final y su comisión.
5. El sistema muestra el total cobrado con tarjeta, el total de comisiones retenidas, el saldo pendiente descontado y el monto resultante.
6. El sistema muestra la cuenta bancaria de destino, identificada por sus últimos cuatro dígitos, y el estado "Transferida" confirmado por el **Procesador de pagos**.

## Flujos Alternativos
### FA-01: La liquidación resultó negativa
1. El sistema detecta en el paso 5 del flujo principal que el monto resultante de la liquidación es negativo.
2. El sistema despliega un estado visual o wireframe complementario que muestra que no se hizo ninguna transferencia y que la diferencia quedó como saldo pendiente para la siguiente liquidación.
3. El caso de uso termina.

### FA-02: La transferencia todavía no está confirmada
1. El sistema detecta en el paso 6 del flujo principal que el **Procesador de pagos** todavía no confirmó la transferencia.
2. El sistema muestra un estado visual alternativo indicando la transferencia en estado "En proceso".
3. El caso de uso termina.

### FA-03: El Prestador de Servicio no tiene liquidaciones
1. El sistema no encuentra liquidaciones del **Prestador de Servicio** (paso 2 del flujo principal).
2. El sistema informa que todavía no tiene liquidaciones y le muestra su saldo pendiente actual.
3. El caso de uso termina.

## Prototipos
Pantallas del prototipo de baja fidelidad (incluyendo la vista de listado general para la navegación entre semanas, el detalle de éxito, y los estados visuales complementarios para FA-01 y FA-02):
![Prototipo](prototipos/CU-17.png)

## Requerimientos Especiales
Reglas del cálculo semanal (criterios de aceptación de RF-17):
- La liquidación se calcula cada lunes y cubre los servicios completados entre el lunes y el domingo anteriores.
- Monto de la liquidación = cobrado con tarjeta − comisiones retenidas − saldo pendiente.
- Cuando el monto es positivo, el sistema solicita al procesador de pagos la transferencia a la cuenta bancaria registrada en el perfil (CU-02) y el saldo pendiente queda en ₡0.
- Cuando el monto is negativo, no se hace ninguna transferencia y la diferencia queda como saldo pendiente.

Otras condiciones:
- Las comisiones y el saldo pendiente se calculan según RF-14 (CU-07): la comisión de un servicio pagado con tarjeta queda retenida y la de un servicio pagado en efectivo se suma al saldo pendiente.
- Mientras el saldo pendiente supere ₡30 000, el Prestador de Servicio solo recibe solicitudes con pago con tarjeta (RF-03, CU-03).
- [RS-03](../02-requerimientos/suplementarios/RS-03-identificacion-y-autenticacion.md), puntos 1 y 2: cada Prestador de Servicio consulta únicamente sus propias liquidaciones.

## Escenarios de Prueba
Detalle Gherkin en [`../04-pruebas/CU-17-consultar-liquidaciones.feature`](../04-pruebas/CU-17-consultar-liquidaciones.feature).

| Entrada | Salida Esperada |
|---------|-----------------|
| **Flujo Principal:** Jorge Brenes Campos navega por el listado general y consulta la liquidación del lunes 19 de octubre de 2026, con SOL-0217 (tarjeta, ₡30 000), SOL-0222 (tarjeta, ₡25 000) y SOL-0226 (efectivo, ₡28 000). | Visualiza el listado general de semanas, y al seleccionar el detalle ve: cobrado con tarjeta ₡55 000, comisiones retenidas ₡8 250, saldo pendiente descontado ₡4 200, transferidos ₡42 550 a la cuenta terminada en 0912. |
| **FA-01:** Carlos Méndez Solano consulta su liquidación, con ₡30 000 cobrados con tarjeta, ₡3 600 de comisión retenida y ₡36 000 de saldo pendiente. | El sistema despliega el estado visual complementario indicando que no hubo transferencia y que quedan ₡9 600 como saldo pendiente. |
| **FA-02:** Jorge consulta la liquidación el lunes antes de que el procesador confirme la transferencia. | El sistema muestra el estado visual alternativo con la transferencia de ₡42 550 en estado "En proceso". |
| **FA-03:** Mario Solís Vega, aprobado esta semana, consulta sus liquidaciones. | Se informa que todavía no tiene liquidaciones y su saldo pendiente es ₡0. |

---

**Documento Preparado Por:** Jorge Paolo Arellano Maroto  
**Fecha:** 2026-10-19