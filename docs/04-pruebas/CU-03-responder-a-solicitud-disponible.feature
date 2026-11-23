Feature: CU-03 — Responder a solicitud disponible

  Background:
    Given la categoría "Reparación de urgencia" tiene la tarifa mínima ₡20 000 y la tarifa máxima ₡45 000
    And Jorge Brenes Campos tiene una sesión iniciada y un perfil en estado "Activo" en "Reparación de urgencia" con zona de cobertura "Cartago, Paraíso y Oreamuno"
    And Andrea Chaves Rojas publicó la solicitud SOL-0217 de "Reparación de urgencia" en "Cartago", con la descripción "Fuga de agua en la tubería del baño", en estado "Pendiente"

  # Cobertura provisional: mientras no exista el perfil del prestador (CU-02, brecha 1 ligada a #45), todo prestador
  # ve las solicitudes "Pendiente" que no ha respondido ni descartado, sin filtro de categoría, zona ni estado "Activo".
  # Los pasos de Kevin y Esteban no se pueden probar hasta CU-02. El aviso es la lista que se refresca cada 5 segundos
  # (brecha 8).
  Scenario: Flujo Principal — Prestador responde a una solicitud disponible con su tarifa
    Given Kevin Rojas Marín tiene un perfil en estado "Activo" en "Reparación de urgencia" con zona de cobertura "Turrialba"
    And Esteban Quirós Vargas tiene un perfil en estado "Pendiente de verificación" en "Reparación de urgencia" con zona de cobertura "Cartago"
    When Jorge abre la notificación de la solicitud SOL-0217
    And propone la tarifa ₡30 000
    And envía su respuesta
    Then Jorge recibió la notificación en menos de 30 segundos después de la publicación de SOL-0217
    And Jorge vio la categoría "Reparación de urgencia", la zona "Cartago", la descripción "Fuga de agua en la tubería del baño" y el rango "₡20 000 a ₡45 000", sin la ubicación exacta ni el teléfono de Andrea
    And la respuesta de Jorge con la tarifa ₡30 000 queda registrada para SOL-0217
    And Jorge ve la confirmación de que su respuesta fue enviada
    And Andrea ve la respuesta de Jorge Brenes Campos con la tarifa ₡30 000 entre las respuestas de SOL-0217
    And Kevin Rojas Marín no recibió ninguna notificación de SOL-0217
    And Esteban Quirós Vargas no recibió ninguna notificación de SOL-0217
    And SOL-0217 sigue en estado "Pendiente"

  Scenario: FA-01 — Prestador descarta la solicitud
    Given Jorge abrió y revisó la solicitud SOL-0217
    When Jorge descarta la solicitud SOL-0217
    Then el sistema no registra ninguna respuesta de Jorge para SOL-0217
    And SOL-0217 deja de aparecer entre las solicitudes disponibles de Jorge
    And Andrea no ve ninguna respuesta de Jorge en SOL-0217

  Scenario: FA-02 — La solicitud ya no está disponible
    Given Andrea ya contrató a Luis Mora Solano para la solicitud SOL-0217
    And SOL-0217 ya no está en estado "Pendiente"
    And Jorge no había respondido a SOL-0217
    When Jorge abre la solicitud SOL-0217
    Then el sistema informa que la solicitud ya no está disponible
    And el sistema no permite responder a SOL-0217
    And no se registra ninguna respuesta de Jorge

  Scenario: FA-03 — Falta la tarifa propuesta
    Given Jorge abrió la solicitud SOL-0217 y no indicó ninguna tarifa
    When Jorge envía su respuesta
    Then el sistema no registra la respuesta
    And el sistema informa que debe indicar la tarifa que propone
    And Andrea no ve ninguna respuesta de Jorge en SOL-0217

  Scenario: FA-04 — Prestador ya respondió a la solicitud
    Given Jorge ya respondió a la solicitud SOL-0217 con la tarifa ₡30 000
    When Jorge abre nuevamente la solicitud SOL-0217
    Then el sistema muestra la respuesta registrada de Jorge con la tarifa ₡30 000
    And el sistema no permite enviar una segunda respuesta
    And SOL-0217 conserva una única respuesta de Jorge

  Scenario: FA-05 — Tarifa fuera de rango
    Given Jorge abrió la solicitud SOL-0217
    When Jorge propone la tarifa ₡50 000
    And envía su respuesta
    Then el sistema no registra la respuesta
    And el sistema informa que la tarifa debe estar entre ₡20 000 y ₡45 000
    And Andrea no ve ninguna respuesta de Jorge en SOL-0217

  # Diferido: depende de CU-17 (brecha 7).
  Scenario: Prestador con saldo pendiente mayor a ₡30 000 no recibe solicitudes en efectivo
    Given Carlos Méndez Solano tiene un perfil en estado "Activo" en "Flete" con zona de cobertura "Turrialba" y un saldo pendiente de ₡36 000
    When Andrea publica la solicitud SOL-0245 de "Flete" en "Turrialba centro" con pago en efectivo
    Then Carlos Méndez Solano no recibe la notificación de SOL-0245
