Feature: CU-15 — Cancelar servicio

  Background:
    Given Andrea Chaves Rojas es Cliente y Jorge Brenes Campos es Prestador de Servicio, ambos con una sesión iniciada
    And el servicio de la solicitud SOL-0250 en la categoría "Reparación de urgencia" entre Andrea y Jorge está en estado "En camino"
    And SOL-0250 se publicó con pago con la tarjeta Visa terminada en 4821 y una reserva aprobada de ₡45 000

  Scenario: Flujo Principal — La Cliente cancela un servicio pagado con tarjeta
    When Andrea selecciona cancelar el servicio de SOL-0250 a las 9:42 a. m. del 21 de octubre de 2026
    And confirma la cancelación
    Then el servicio de SOL-0250 queda en estado "Cancelado" con la marca de tiempo 2026-10-21 09:42 y cancelado por la Cliente
    And el sistema solicita al procesador de pagos la liberación de los ₡45 000 reservados
    And en menos de 10 segundos Andrea y Jorge ven el servicio en estado "Cancelado"
    And Jorge recibe una notificación de la cancelación
    And no se cobra nada a la tarjeta Visa terminada en 4821
    And no se genera comisión ni comprobante para SOL-0250

  Scenario: FA-01 — El Prestador de Servicio cancela el servicio
    When Jorge selecciona cancelar el servicio de SOL-0250 a las 10:15 a. m. del 21 de octubre de 2026
    And confirma la cancelación
    Then el servicio de SOL-0250 queda en estado "Cancelado" con la marca de tiempo 2026-10-21 10:15 y cancelado por el Prestador de Servicio
    And el sistema solicita al procesador de pagos la liberación de los ₡45 000 reservados
    And Andrea recibe una notificación de la cancelación

  Scenario: FA-02 — Se cancela un servicio pagado en efectivo
    Given Carlos Méndez Solano es Prestador de Servicio
    And el servicio de la solicitud SOL-0252 en la categoría "Flete" entre Andrea y Carlos está en estado "Confirmado" con pago en efectivo
    When Andrea selecciona cancelar el servicio de SOL-0252
    And confirma la cancelación
    Then el servicio de SOL-0252 queda en estado "Cancelado" y cancelado por la Cliente
    And el sistema no solicita ninguna liberación al procesador de pagos
    And Carlos recibe una notificación de la cancelación

  Scenario: FA-03 — El servicio ya está completado
    Given el servicio de la solicitud SOL-0217 entre Andrea y Jorge está en estado "Completado"
    When Andrea abre el servicio de SOL-0217
    Then el sistema no ofrece la opción de cancelar
    And el sistema informa que el servicio ya no se puede cancelar

  Scenario: FA-04 — La Cliente no confirma la cancelación
    When Andrea selecciona cancelar el servicio de SOL-0250
    And no confirma la cancelación
    Then el servicio de SOL-0250 sigue en estado "En camino"
    And Jorge no recibe ninguna notificación

  Scenario: Un usuario que no participa no puede cancelar el servicio
    Given Carlos Méndez Solano es Prestador de Servicio con una sesión iniciada
    When Carlos intenta cancelar el servicio de SOL-0250
    Then el sistema no le permite la cancelación
    And el servicio de SOL-0250 sigue en estado "En camino"
