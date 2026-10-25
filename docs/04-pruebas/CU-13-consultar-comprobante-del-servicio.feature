Feature: CU-13 — Consultar comprobante del servicio

  Background:
    Given el servicio de la solicitud SOL-0217 en la categoría "Reparación de urgencia", con porcentaje de comisión de 15 %, está en estado "Completado" desde el 14 de octubre de 2026
    And en SOL-0217 participaron la Cliente Andrea Chaves Rojas y el Prestador de Servicio Jorge Brenes Campos
    And la tarifa final de SOL-0217 fue de ₡30 000, pagada con la tarjeta Visa terminada en 4821

  Scenario: Flujo Principal — La Cliente consulta el comprobante de un servicio completado
    Given Andrea tiene una sesión iniciada
    When Andrea selecciona SOL-0217 en su historial de servicios
    Then el sistema muestra el comprobante con la categoría "Reparación de urgencia", la fecha 14 de octubre de 2026, el prestador "Jorge Brenes Campos", la tarifa final ₡30 000 y el método de pago "Visa •••• 4821"
    And el comprobante no muestra la comisión de la plataforma

  Scenario: FA-01 — El servicio fue cancelado
    Given Andrea tiene una sesión iniciada
    And el servicio de la solicitud SOL-0198 de Andrea quedó en estado "Cancelado" el 2 de octubre de 2026
    When Andrea selecciona SOL-0198 en su historial de servicios
    Then el sistema informa que el servicio fue cancelado y no tiene comprobante

  Scenario: FA-02 — El Prestador de Servicio consulta el comprobante con la comisión
    Given Jorge tiene una sesión iniciada
    When Jorge selecciona SOL-0217 en su historial de servicios
    Then el sistema muestra el comprobante con la categoría "Reparación de urgencia", la fecha 14 de octubre de 2026, la cliente "Andrea Chaves Rojas", la tarifa final ₡30 000 y el método de pago "Visa •••• 4821"
    And el comprobante muestra la comisión de la plataforma de 15 % por ₡4 500
    And el comprobante muestra que a Jorge le corresponden ₡25 500

  Scenario: FA-03 — Un usuario que no participó intenta consultar el comprobante
    Given Carlos Méndez Solano es Prestador de Servicio con una sesión iniciada
    And Carlos no participó en SOL-0217
    When Carlos intenta consultar el comprobante de SOL-0217
    Then el sistema no muestra el comprobante
    And el sistema informa que no tiene acceso a ese servicio

  Scenario: El comprobante está disponible poco después de completarse el servicio
    Given el servicio de la solicitud SOL-0230 entre Andrea y Jorge está en estado "En ejecución"
    When Jorge registra el estado "Completado"
    Then el comprobante de SOL-0230 está disponible en menos de 5 segundos
