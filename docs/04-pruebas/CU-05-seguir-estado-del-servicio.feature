Feature: CU-05 — Seguir estado del servicio

  Background:
    Given Andrea Chaves Rojas es Cliente y Jorge Brenes Campos es Prestador de Servicio, ambos con una sesión iniciada
    And Andrea contrató a Jorge para la solicitud SOL-0217 en la categoría "Reparación de urgencia", con comisión de 15 %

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

  Scenario: Flujo Principal (3 de 3) — Prestador registra "Completado" y se cobra el servicio
    Given el servicio de SOL-0217 está en estado "En ejecución" con tarifa final ₡30 000
    And SOL-0217 se publicó con pago con la tarjeta Visa terminada en 4821 y una reserva aprobada de ₡45 000
    When Jorge registra el estado "Completado"
    Then en menos de 10 segundos Jorge y Andrea ven el servicio de SOL-0217 en estado "Completado"
    And Andrea recibe una notificación que informa el cambio a "Completado"
    And el sistema cobra ₡30 000 a la tarjeta Visa terminada en 4821 y libera ₡15 000 de la reserva
    And la comisión de ₡4 500 queda registrada como retenida
    And el comprobante de SOL-0217 queda generado
    And Andrea puede calificar el servicio de SOL-0217

  Scenario: FA-01 — Prestador intenta registrar un estado fuera de secuencia
    Given el servicio de SOL-0217 está en estado "Confirmado"
    When Jorge intenta registrar el estado "Completado"
    Then el sistema no registra el cambio
    And el sistema informa que el siguiente estado permitido es "En camino"
    And el servicio de SOL-0217 sigue en estado "Confirmado"
    And Andrea no recibe ninguna notificación
