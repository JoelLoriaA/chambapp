Feature: CU-05 — Seguir estado del servicio

  Scenario: Flujo Principal (1 de 3) — Prestador registra "En camino" y el Cliente lo sigue
    Given el servicio SRV-0217 entre el Cliente Andrea Chaves Rojas y el Prestador de Servicio Jorge Brenes Campos está en estado "Confirmado"
    When Jorge registra el estado "En camino"
    Then en menos de 5 segundos Jorge y Andrea ven el servicio SRV-0217 en estado "En camino"
    And Andrea recibe una notificación que informa el cambio a "En camino"

  Scenario: Flujo Principal (2 de 3) — Prestador registra "En ejecución" y el Cliente lo sigue
    Given el servicio SRV-0217 entre el Cliente Andrea Chaves Rojas y el Prestador de Servicio Jorge Brenes Campos está en estado "En camino"
    When Jorge registra el estado "En ejecución"
    Then en menos de 5 segundos Jorge y Andrea ven el servicio SRV-0217 en estado "En ejecución"
    And Andrea recibe una notificación que informa el cambio a "En ejecución"

  Scenario: Flujo Principal (3 de 3) — Prestador registra "Completado" y el Cliente lo sigue
    Given el servicio SRV-0217 entre el Cliente Andrea Chaves Rojas y el Prestador de Servicio Jorge Brenes Campos, con tarifa final acordada de ₡25 000, está en estado "En ejecución"
    When Jorge registra el estado "Completado"
    Then en menos de 5 segundos Jorge y Andrea ven el servicio SRV-0217 en estado "Completado"
    And Andrea recibe una notificación que informa el cambio a "Completado"
    And el comprobante de SRV-0217 está disponible en menos de 5 segundos después del cambio a "Completado"

  Scenario: FA-01 — Cliente cancela el servicio
    Given el servicio SRV-0217 entre Andrea Chaves Rojas y Jorge Brenes Campos está en estado "En camino"
    When Andrea cancela el servicio a las 9:42 a. m. del 20 de setiembre de 2026
    And confirma la cancelación
    Then el servicio SRV-0217 queda en estado "Cancelado" con la marca de tiempo 2026-09-20 09:42
    And Andrea y Jorge ven el servicio en estado "Cancelado"
    And Jorge recibe una notificación de la cancelación
    And no se genera comisión ni comprobante para SRV-0217

  Scenario: FA-02 — Prestador de Servicio cancela el servicio
    Given el servicio SRV-0230 entre Andrea Chaves Rojas y Jorge Brenes Campos está en estado "Confirmado"
    When Jorge cancela el servicio a las 2:15 p. m. del 20 de setiembre de 2026
    And confirma la cancelación
    Then el servicio SRV-0230 queda en estado "Cancelado" con la marca de tiempo 2026-09-20 14:15
    And Jorge y Andrea ven el servicio en estado "Cancelado"
    And Andrea recibe una notificación de la cancelación
    And no se genera comisión ni comprobante para SRV-0230

  Scenario: FA-03 — Prestador intenta registrar un estado fuera de secuencia
    Given el servicio SRV-0217 entre Andrea Chaves Rojas y Jorge Brenes Campos está en estado "Confirmado"
    When Jorge intenta registrar el estado "Completado"
    Then el sistema no registra el cambio
    And el sistema informa que el siguiente estado permitido es "En camino"
    And el servicio SRV-0217 sigue en estado "Confirmado"
    And Andrea no recibe ninguna notificación
