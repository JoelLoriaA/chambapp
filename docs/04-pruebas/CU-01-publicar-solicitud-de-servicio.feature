Feature: CU-01 — Publicar solicitud de servicio

  Background:
    Given Andrea Chaves Rojas es una Cliente con una sesión iniciada
    And existen las categorías activas:
      | Categoría                  | Tarifa mínima | Tarifa máxima |
      | Limpieza de tanque séptico | ₡60 000       | ₡120 000      |
      | Flete                      | ₡25 000       | ₡50 000       |
      | Reparación de urgencia     | ₡20 000       | ₡45 000       |
    And Andrea tiene registradas la tarjeta Visa terminada en 4821 y la tarjeta Mastercard terminada en 7710
    And el procesador de pagos simulado aprueba las reservas de la tarjeta Visa terminada en 4821 y rechaza las de la tarjeta Mastercard terminada en 7710

  Scenario: Flujo Principal — Cliente publica una solicitud con pago con tarjeta
    Given Jorge Brenes Campos tiene un perfil activo en la categoría "Reparación de urgencia" con zona de cobertura "Cartago, Paraíso y Oreamuno"
    When Andrea selecciona la opción de publicar una nueva solicitud
    Then el sistema muestra las categorías "Limpieza de tanque séptico", "Flete" y "Reparación de urgencia"
    When Andrea elige la categoría "Reparación de urgencia"
    Then en menos de 3 segundos el sistema muestra el rango de tarifa estimada "₡20 000 a ₡45 000"
    When indica la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles"
    And describe "Fuga de agua en la tubería del baño"
    And elige pagar con la tarjeta Visa terminada en 4821
    And confirma la publicación
    Then el sistema solicita una reserva de ₡45 000 en la tarjeta Visa terminada en 4821 y la reserva se aprueba
    And la solicitud SOL-0217 queda registrada en estado "Pendiente", asociada a la cuenta de Andrea, con la categoría "Reparación de urgencia", la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles", la descripción "Fuga de agua en la tubería del baño" y el pago con la tarjeta Visa terminada en 4821
    And Andrea ve la confirmación de la publicación con el estado "Pendiente" y el rango "₡20 000 a ₡45 000"
    And la solicitud SOL-0217 es visible para Jorge Brenes Campos en menos de 30 segundos después de confirmarse
    And Jorge ve la zona "Cartago" pero no la ubicación exacta de la solicitud

  Scenario: FA-01a — Falta la categoría al confirmar la publicación
    Given Andrea indicó la ubicación "Turrialba centro", describió "Traslado de un sofá y una refrigeradora" y eligió pagar en efectivo
    And no eligió ninguna categoría
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que falta la categoría
    And no se registra ninguna solicitud

  Scenario: FA-01b — Falta la ubicación al confirmar la publicación
    Given Andrea eligió la categoría "Flete", describió "Traslado de un sofá y una refrigeradora" y eligió pagar en efectivo
    And no indicó ninguna ubicación
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que falta la ubicación
    And no se registra ninguna solicitud

  Scenario: FA-01c — Falta el método de pago al confirmar la publicación
    Given Andrea eligió la categoría "Flete", indicó la ubicación "Turrialba centro" y describió "Traslado de un sofá y una refrigeradora"
    And no eligió ningún método de pago
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que falta el método de pago
    And no se registra ninguna solicitud

  Scenario: FA-01d — Falta la descripción al confirmar la publicación
    Given Andrea eligió la categoría "Flete", el cantón Turrialba, el detalle de dirección "Turrialba centro" y pagar en efectivo
    And no escribió ninguna descripción
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que falta la descripción
    And no se registra ninguna solicitud

  Scenario: FA-01e — Falta el detalle de la dirección al confirmar la publicación
    Given Andrea eligió la categoría "Flete", el cantón Turrialba, describió "Traslado de un sofá y una refrigeradora" y eligió pagar en efectivo
    And no escribió el detalle de la dirección
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que falta el detalle de la dirección
    And no se registra ninguna solicitud

  Scenario: FA-01f — El cantón no pertenece al catálogo
    Given Andrea eligió la categoría "Flete", escribió el detalle de dirección "Turrialba centro", describió "Traslado de un sofá y una refrigeradora" y eligió pagar en efectivo
    And el cantón enviado no pertenece al catálogo de ubicaciones
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que la ubicación no es válida
    And no se registra ninguna solicitud

  Scenario Outline: FA-01g — Un texto excede su límite
    Given Andrea eligió la categoría "Flete", el cantón Turrialba y pagar en efectivo
    And escribió un <campo> de <largo> caracteres
    When confirma la publicación
    Then el sistema no permite confirmar la solicitud
    And el sistema informa que <mensaje>
    And no se registra ninguna solicitud

    Examples:
      | campo                      | largo | mensaje                                                               |
      | detalle de la dirección    | 201   | el detalle de la dirección no puede tener más de 200 caracteres       |
      | descripción                | 501   | la descripción no puede tener más de 500 caracteres                   |

  Scenario Outline: FA-01h — Un texto de exactamente el máximo es válido
    Given Andrea eligió la categoría "Flete", el cantón Turrialba y pagar en efectivo
    And escribió un <campo> de <largo> caracteres
    When confirma la publicación
    Then la solicitud queda registrada en estado "Pendiente" con pago en efectivo

    Examples:
      | campo                      | largo |
      | detalle de la dirección    | 200   |
      | descripción                | 500   |

  Scenario: FA-02 — Cliente cambia la categoría después de ver la tarifa
    Given Andrea eligió la categoría "Flete" y ve el rango "₡25 000 a ₡50 000"
    When cambia la categoría a "Limpieza de tanque séptico"
    Then en menos de 3 segundos el sistema muestra el rango de tarifa estimada "₡60 000 a ₡120 000"
    And Andrea puede continuar con la ubicación

  Scenario: FA-03 — Cliente cancela la publicación antes de confirmarla
    Given Andrea eligió la categoría "Reparación de urgencia" e indicó la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles"
    When cancela la publicación antes de confirmarla
    Then el sistema no registra ninguna solicitud
    And Andrea no tiene ninguna solicitud nueva en estado "Pendiente"
    And ningún prestador recibe notificación

  Scenario: FA-04 — Cliente publica una solicitud con pago en efectivo
    Given Andrea eligió la categoría "Flete", indicó la ubicación "Turrialba centro" y describió "Traslado de un sofá y una refrigeradora"
    When elige pagar en efectivo
    And confirma la publicación
    Then el sistema no solicita ninguna reserva al procesador de pagos
    And la solicitud SOL-0245 queda registrada en estado "Pendiente" con pago en efectivo
    And Andrea ve la confirmación de la publicación con el rango "₡25 000 a ₡50 000"

  Scenario: FA-05 — La reserva es rechazada y la Cliente elige otra tarjeta
    Given Andrea eligió la categoría "Reparación de urgencia", indicó la ubicación "Cartago, 100 m sur de la Basílica de los Ángeles" y describió "Fuga de agua en la tubería del baño"
    When elige pagar con la tarjeta Mastercard terminada en 7710
    And confirma la publicación
    Then la reserva de ₡45 000 en la tarjeta Mastercard terminada en 7710 es rechazada
    And el sistema no publica la solicitud
    And el sistema informa que la tarjeta fue rechazada y ofrece elegir otra tarjeta registrada o el pago en efectivo
    When selecciona la tarjeta Visa terminada en 4821
    Then la reserva de ₡45 000 en la tarjeta Visa terminada en 4821 se aprueba
    And la solicitud queda registrada en estado "Pendiente" con pago con la tarjeta Visa terminada en 4821

  Scenario: FA-06a — Cliente cancela una solicitud pendiente
    Given Andrea tiene la solicitud SOL-0245 en estado "Pendiente"
    When cancela la solicitud SOL-0245
    Then la solicitud SOL-0245 queda en estado "Cancelada"
    And la solicitud SOL-0245 sigue visible en la lista de solicitudes de Andrea
    And la solicitud SOL-0245 deja de estar disponible para los prestadores

  Scenario: FA-06b — Cliente intenta cancelar una solicitud que no está pendiente
    Given Andrea tiene la solicitud SOL-0245 en estado "Cancelada"
    When intenta cancelar la solicitud SOL-0245
    Then el sistema informa que solo se puede cancelar una solicitud pendiente
    And la solicitud SOL-0245 sigue en estado "Cancelada"

  Scenario: FA-06c — Cliente intenta cancelar la solicitud de otra Cliente
    Given existe una solicitud en estado "Pendiente" que pertenece a otra Cliente
    When Andrea intenta cancelar esa solicitud
    Then el sistema informa que la solicitud no existe
    And la solicitud sigue en estado "Pendiente"

  Scenario: FA-06d — Cliente no puede cancelar una solicitud contratada
    Given la solicitud SOL-0217 de Andrea está en estado "Contratada" con Jorge Brenes Campos
    When Andrea intenta cancelar la solicitud SOL-0217
    Then el sistema no permite la cancelación
    And el sistema informa que solo se puede cancelar una solicitud pendiente
    And la solicitud SOL-0217 sigue en estado "Contratada"
    And el servicio de SOL-0217 sigue en estado "Confirmado" con Jorge Brenes Campos
