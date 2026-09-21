Feature: CU-01 — Publicar solicitud de servicio

  Scenario: Flujo Principal — Cliente publica una solicitud con tarifa estimada
    Given Andrea Chaves Rojas es una Cliente con el formulario de solicitud abierto
    And la tarifa estimada configurada para "Reparación de urgencia" en Cartago es "₡20 000 a ₡30 000"
    And Jorge Brenes Campos tiene un perfil activo en la categoría "Reparación de urgencia" con zona de cobertura "Cartago, Paraíso y Oreamuno"
    When Andrea selecciona la categoría "Reparación de urgencia"
    And indica la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles"
    And describe "Fuga de agua en la tubería del baño"
    And confirma la publicación
    Then la solicitud SOL-0217 queda registrada en estado "Pendiente" con la categoría "Reparación de urgencia", la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles" y la descripción "Fuga de agua en la tubería del baño"
    And Andrea vio el rango de tarifa estimada "₡20 000 a ₡30 000" antes de confirmar, en menos de 3 segundos después de ingresar la ubicación
    And Andrea ve la confirmación de la publicación con el estado "Pendiente"
    And la solicitud SOL-0217 es visible para Jorge Brenes Campos en menos de 30 segundos después de confirmarse
    And Jorge ve la zona "Cartago" pero no la ubicación exacta de la solicitud

  Scenario: FA-01a — Falta la categoría al confirmar la publicación
    Given Andrea Chaves Rojas es una Cliente con el formulario de solicitud abierto
    And indicó la ubicación "Turrialba centro" y la descripción "Traslado de un sofá y una refrigeradora"
    And no seleccionó ninguna categoría
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que falta definir la categoría
    And no se registra ninguna solicitud

  Scenario: FA-01b — Falta la ubicación al confirmar la publicación
    Given Andrea Chaves Rojas es una Cliente con el formulario de solicitud abierto
    And seleccionó la categoría "Flete" y describió "Traslado de un sofá y una refrigeradora"
    And no indicó ninguna ubicación
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que falta definir la ubicación
    And no se registra ninguna solicitud

  Scenario: FA-02 — Cliente cambia la ubicación después de ver la tarifa
    Given Andrea Chaves Rojas es una Cliente con el formulario de solicitud abierto
    And la tarifa estimada configurada para "Flete" en Turrialba centro es "₡35 000 a ₡50 000" y en Paraíso centro es "₡28 000 a ₡40 000"
    And seleccionó la categoría "Flete", indicó la ubicación "Turrialba centro" y ve el rango "₡35 000 a ₡50 000"
    When Andrea cambia la ubicación a "Paraíso centro"
    Then el sistema muestra el rango de tarifa estimada actualizado "₡28 000 a ₡40 000" en menos de 3 segundos
    And la categoría sigue siendo "Flete"
    And el campo de descripción está disponible para completarse

  Scenario: FA-03 — Cliente cancela la publicación antes de confirmarla
    Given Andrea Chaves Rojas es una Cliente con el formulario de solicitud abierto
    And seleccionó la categoría "Reparación de urgencia" e indicó la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles"
    When cancela la publicación antes de confirmarla
    Then el sistema no registra ninguna solicitud
    And Andrea no tiene ninguna solicitud en estado "Pendiente"
    And ningún prestador recibe notificación
