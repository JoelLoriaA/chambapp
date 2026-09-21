Feature: CU-03 — Responder a solicitud disponible

  Scenario: Flujo Principal — Prestador responde a una solicitud disponible con su tarifa
    Given Andrea Chaves Rojas publicó la solicitud SOL-0217 de "Reparación de urgencia" en "Cartago", con la descripción "Fuga de agua en la tubería del baño" y el rango de tarifa estimada "₡20 000 a ₡30 000"
    And Jorge Brenes Campos tiene un perfil activo en "Reparación de urgencia" con zona de cobertura "Cartago, Paraíso y Oreamuno"
    And Kevin Rojas Marín tiene un perfil activo en "Reparación de urgencia" con zona de cobertura "Turrialba"
    When Jorge abre la notificación de la solicitud SOL-0217
    And propone la tarifa "₡25 000"
    And envía su respuesta
    Then Jorge recibió la notificación en menos de 30 segundos después de la publicación de SOL-0217
    And Jorge vio la categoría "Reparación de urgencia", la zona "Cartago", la descripción "Fuga de agua en la tubería del baño" y el rango "₡20 000 a ₡30 000", sin la ubicación exacta ni el teléfono de Andrea
    And la respuesta de Jorge con la tarifa "₡25 000" queda registrada para SOL-0217
    And Jorge ve la confirmación de que su respuesta fue enviada
    And Andrea ve la respuesta de Jorge con la tarifa "₡25 000" entre las respuestas de SOL-0217
    And Kevin Rojas Marín no recibió ninguna notificación de SOL-0217
    And SOL-0217 sigue en estado "Pendiente"

  Scenario: FA-01 — Prestador descarta la solicitud
    Given Andrea Chaves Rojas publicó la solicitud SOL-0217 de "Reparación de urgencia" en "Cartago"
    And Jorge Brenes Campos abrió y revisó la solicitud SOL-0217
    When Jorge descarta la solicitud SOL-0217
    Then el sistema no registra ninguna respuesta de Jorge para SOL-0217
    And SOL-0217 deja de aparecer entre las solicitudes disponibles de Jorge
    And Andrea no ve ninguna respuesta de Jorge en SOL-0217

  Scenario: FA-02 — La solicitud ya no está disponible
    Given Andrea Chaves Rojas ya confirmó a Luis Mora Solano para la solicitud SOL-0217
    And SOL-0217 ya no está en estado "Pendiente"
    And Jorge Brenes Campos tiene sin abrir la notificación de SOL-0217 y no había respondido
    When Jorge abre la solicitud SOL-0217
    Then el sistema informa que la solicitud ya no está disponible
    And el sistema no permite responder a SOL-0217
    And no se registra ninguna respuesta de Jorge

  Scenario: FA-03 — Falta la tarifa propuesta
    Given Andrea Chaves Rojas publicó la solicitud SOL-0217 de "Reparación de urgencia" en "Cartago"
    And Jorge Brenes Campos abrió la solicitud SOL-0217 y no indicó ninguna tarifa
    When Jorge envía su respuesta
    Then el sistema no registra la respuesta
    And el sistema informa que debe indicar la tarifa que propone
    And Andrea no ve ninguna respuesta de Jorge en SOL-0217

  Scenario: FA-04 — Prestador ya respondió a la solicitud
    Given Jorge Brenes Campos ya respondió a la solicitud SOL-0217 con la tarifa "₡25 000"
    When Jorge abre nuevamente la solicitud SOL-0217
    Then el sistema muestra la respuesta registrada de Jorge con la tarifa "₡25 000"
    And el sistema no permite enviar una segunda respuesta
    And SOL-0217 conserva una única respuesta de Jorge
