Feature: CU-05 — Seguir estado del servicio

  Background:
    Given Andrea Chaves Rojas es Cliente y Jorge Brenes Campos es Prestador de Servicio, ambos con una sesión iniciada
    And Andrea contrató a Jorge para la solicitud SOL-0217 en la categoría "Reparación de urgencia"

  Scenario: Flujo Principal (1 de 3) — Prestador registra "En camino" y la Cliente lo sigue
    Given el servicio de SOL-0217 está en estado "Confirmado"
    When Jorge registra el estado "En camino"
    Then en menos de 10 segundos Jorge y Andrea ven el servicio de SOL-0217 en estado "En camino"
    And Andrea recibe una notificación que informa el cambio a "En camino"

  Scenario: Flujo Principal (2 de 3) — Prestador registra "En ejecución" y la Cliente lo sigue
    Given el servicio de SOL-0217 está en estado "En camino"
    When Jorge registra el estado "En ejecución"
    Then en menos de 10 segundos Jorge y Andrea ven el servicio de SOL-0217 en estado "En ejecución"
    And Andrea recibe una notificación que informa el cambio a "En ejecución"

  Scenario: Flujo Principal (3 de 3) — Prestador registra "Completado" con pago en efectivo
    Given el servicio de SOL-0217 está en estado "En ejecución" con tarifa final ₡30 000
    And SOL-0217 se publicó con pago en efectivo
    When Jorge registra el estado "Completado"
    Then en menos de 10 segundos Jorge y Andrea ven el servicio de SOL-0217 en estado "Completado"
    And Andrea recibe una notificación que informa el cambio a "Completado"
    And el sistema no realiza ningún cobro
    And Andrea puede calificar el servicio de SOL-0217

  # DIFERIDO a CU-16: hoy solo existe el pago en efectivo y no hay reserva.
  # Se activa cuando exista el pago con tarjeta.
  @diferido-CU-16
  Scenario: Flujo Principal (3 de 3, con tarjeta) — Prestador registra "Completado" y se cobra el servicio
    Given el servicio de SOL-0217 está en estado "En ejecución" con tarifa final ₡30 000
    And SOL-0217 se publicó con pago con la tarjeta Visa terminada en 4821 y una reserva aprobada de ₡45 000
    When Jorge registra el estado "Completado"
    Then el sistema cobra ₡30 000 a la tarjeta Visa terminada en 4821 y libera ₡15 000 de la reserva

  # DIFERIDO a CU-16 y RF-14: la comisión se calcula y registra en esos casos de uso.
  @diferido-CU-16 @diferido-RF-14
  Scenario: Flujo Principal (3 de 3, comisión) — Al completarse el servicio se registra la comisión
    Given el servicio de SOL-0217 está en estado "En ejecución" con tarifa final ₡30 000
    And la categoría de SOL-0217 tiene comisión de 15 %
    When Jorge registra el estado "Completado"
    Then la comisión de ₡4 500 queda registrada

  # DIFERIDO a CU-13: el comprobante lo genera ese caso de uso.
  @diferido-CU-13
  Scenario: Flujo Principal (3 de 3, comprobante) — Al completarse el servicio se genera el comprobante
    Given el servicio de SOL-0217 está en estado "En ejecución" con tarifa final ₡30 000
    When Jorge registra el estado "Completado"
    Then el comprobante de SOL-0217 queda generado

  Scenario: FA-01 — Prestador intenta registrar un estado fuera de secuencia
    Given el servicio de SOL-0217 está en estado "Confirmado"
    When Jorge intenta registrar el estado "Completado"
    Then el sistema no registra el cambio
    And el sistema informa que el siguiente estado permitido es "En camino"
    And el servicio de SOL-0217 sigue en estado "Confirmado"
    And Andrea no recibe ninguna notificación
