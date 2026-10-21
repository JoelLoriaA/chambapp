Feature: CU-17 — Liquidar ganancias al prestador

  Background:
    Given la categoría "Reparación de urgencia" tiene la comisión 15 %
    And la categoría "Flete" tiene la comisión 12 %
    And el periodo que se liquida va del lunes 12 de octubre de 2026 a las 4:00 a. m. al lunes 19 de octubre de 2026 a las 4:00 a. m.

  Scenario: Flujo Principal — Cierre semanal con transferencia al prestador
    Given Jorge Brenes Campos es un Prestador de Servicio activo con la cuenta bancaria terminada en 0912 y saldo pendiente ₡0 al inicio del periodo
    And en el periodo completó los servicios:
      | Solicitud | Fecha      | Método de pago | Tarifa final | Comisión |
      | SOL-0217  | 2026-10-14 | Tarjeta        | ₡30 000      | ₡4 500   |
      | SOL-0222  | 2026-10-16 | Tarjeta        | ₡25 000      | ₡3 750   |
      | SOL-0226  | 2026-10-17 | Efectivo       | ₡28 000      | ₡4 200   |
    And el procesador de pagos simulado confirma las transferencias
    When son las 4:00 a. m. del lunes 19 de octubre de 2026
    Then el sistema registra la liquidación de Jorge con el total cobrado con tarjeta ₡55 000, las comisiones retenidas ₡8 250 y el saldo pendiente descontado ₡4 200
    And el sistema solicita al procesador de pagos la transferencia de ₡42 550 a la cuenta terminada en 0912
    And la liquidación queda en estado "Transferida"
    And el saldo pendiente de Jorge Brenes Campos es ₡0
    And Jorge recibe la notificación de que se le transfirieron ₡42 550
    When Jorge consulta el detalle de la liquidación
    Then ve los servicios SOL-0217, SOL-0222 y SOL-0226 con su fecha, método de pago, tarifa final y comisión

  Scenario: Un servicio completado después del cierre pasa al siguiente periodo
    Given Jorge Brenes Campos completó SOL-0229, pagado con tarjeta, el lunes 19 de octubre de 2026 a las 7:30 a. m.
    When son las 4:00 a. m. del lunes 19 de octubre de 2026
    Then la liquidación de Jorge del 19 de octubre no incluye SOL-0229
    And SOL-0229 se incluye en la liquidación del lunes 26 de octubre de 2026

  Scenario: FA-01 — La liquidación resulta negativa
    Given Carlos Méndez Solano es un Prestador de Servicio activo con saldo pendiente ₡36 000 al inicio del periodo
    And en el periodo completó solo SOL-0247, pagado con tarjeta, con tarifa final ₡30 000 y comisión ₡3 600
    When son las 4:00 a. m. del lunes 19 de octubre de 2026
    Then el sistema registra la liquidación de Carlos sin transferencia
    And el sistema no solicita ninguna transferencia al procesador de pagos
    And el saldo pendiente de Carlos Méndez Solano es ₡9 600
    And Carlos recibe la notificación de que no hubo transferencia y de que su saldo pendiente es ₡9 600

  Scenario: FA-02 — El procesador de pagos confirma la transferencia más tarde
    Given Jorge Brenes Campos tiene una liquidación de ₡42 550 calculada a las 4:00 a. m. del lunes 19 de octubre de 2026
    And el procesador de pagos no confirmó la transferencia
    Then la liquidación de Jorge está en estado "En proceso"
    When el procesador de pagos confirma la transferencia
    Then la liquidación de Jorge pasa a estado "Transferida"
    And Jorge recibe la notificación de que se le transfirieron ₡42 550

  Scenario: FA-03 — Prestador sin movimientos en el periodo
    Given Mario Solís Vega es un Prestador de Servicio activo con saldo pendiente ₡0
    And no completó servicios en el periodo
    When son las 4:00 a. m. del lunes 19 de octubre de 2026
    Then el sistema no registra ninguna liquidación para Mario Solís Vega

  Scenario: FA-04 — Prestador consulta sus liquidaciones anteriores
    Given Jorge Brenes Campos es un Prestador de Servicio con una sesión iniciada
    And tiene las liquidaciones del 12 de octubre de 2026 por ₡68 200 y del 19 de octubre de 2026 por ₡42 550, ambas transferidas
    When selecciona la opción de consultar sus liquidaciones
    Then el sistema muestra primero la liquidación del 19 de octubre y después la del 12 de octubre, con su periodo, monto y estado
    When selecciona la liquidación del 19 de octubre
    Then ve el detalle con el total cobrado con tarjeta ₡55 000, las comisiones retenidas ₡8 250, el saldo pendiente descontado ₡4 200 y la cuenta terminada en 0912

  Scenario: Un prestador no ve las liquidaciones de otro
    Given Carlos Méndez Solano es un Prestador de Servicio con una sesión iniciada
    When consulta sus liquidaciones
    Then el sistema no muestra ninguna liquidación de Jorge Brenes Campos
