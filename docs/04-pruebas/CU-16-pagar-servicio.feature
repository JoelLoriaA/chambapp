Feature: CU-16 — Pagar servicio

  Background:
    Given la categoría "Reparación de urgencia" tiene la tarifa máxima ₡45 000 y la comisión 15 %
    And la categoría "Flete" tiene la tarifa máxima ₡50 000 y la comisión 12 %
    And el procesador de pagos simulado aprueba las reservas de la tarjeta Visa terminada en 4821 y rechaza las de la tarjeta Mastercard terminada en 7710

  Scenario: Flujo Principal — Cliente paga con tarjeta y se cobra la tarifa final
    Given Andrea Chaves Rojas es una Cliente con una sesión iniciada y la tarjeta Visa terminada en 4821 registrada
    And está publicando una solicitud en la categoría "Reparación de urgencia"
    When elige pagar con tarjeta
    And selecciona la tarjeta Visa terminada en 4821
    Then el sistema solicita al procesador de pagos una reserva de ₡45 000
    And la solicitud SOL-0217 se publica con pago con tarjeta y la reserva aprobada de ₡45 000
    When Jorge Brenes Campos completa el servicio de SOL-0217 con la tarifa final ₡30 000
    Then el sistema cobra ₡30 000 a la tarjeta Visa terminada en 4821
    And el sistema libera ₡15 000 de la reserva
    And la comisión de ₡4 500 queda registrada como retenida
    And Andrea recibe la notificación de que se le cobraron ₡30 000

  Scenario: FA-01 — El procesador rechaza la reserva y la Cliente elige otra tarjeta
    Given Andrea Chaves Rojas tiene registradas la tarjeta Mastercard terminada en 7710 y la tarjeta Visa terminada en 4821
    And está publicando una solicitud en la categoría "Reparación de urgencia"
    When elige pagar con tarjeta
    And selecciona la tarjeta Mastercard terminada en 7710
    Then el procesador de pagos rechaza la reserva de ₡45 000
    And el sistema no publica la solicitud
    And el sistema informa que la tarjeta fue rechazada y ofrece elegir otra tarjeta o el pago en efectivo
    When selecciona la tarjeta Visa terminada en 4821
    Then el procesador de pagos aprueba la reserva de ₡45 000
    And la solicitud se publica con pago con la tarjeta Visa terminada en 4821

  Scenario: FA-01 — El procesador rechaza la reserva y la Cliente elige pagar en efectivo
    Given Andrea Chaves Rojas tiene registrada solo la tarjeta Mastercard terminada en 7710
    And está publicando una solicitud en la categoría "Reparación de urgencia"
    And el procesador de pagos rechazó la reserva con la tarjeta Mastercard terminada en 7710
    When elige pagar en efectivo
    Then la solicitud se publica con pago en efectivo
    And no existe ninguna reserva asociada a la solicitud

  Scenario: FA-02 — Cliente sin tarjetas registra una tarjeta en el procesador
    Given Pedro Vargas Ulate es un Cliente con una sesión iniciada y sin tarjetas registradas
    And está publicando una solicitud en la categoría "Flete"
    When elige pagar con tarjeta
    Then el sistema lo dirige al registro de tarjeta del procesador de pagos
    When registra en el procesador de pagos la tarjeta Visa terminada en 3307
    Then el sistema guarda la referencia entregada por el procesador, la marca "Visa" y los dígitos "3307"
    And el sistema no guarda el número completo de la tarjeta
    And Pedro puede seleccionar la tarjeta Visa terminada en 3307 para la reserva de ₡50 000

  Scenario: FA-03 — Cliente paga en efectivo
    Given Carlos Méndez Solano es un Prestador de Servicio de "Flete" con saldo pendiente ₡0
    And Andrea Chaves Rojas está publicando una solicitud en la categoría "Flete"
    When elige pagar en efectivo
    Then la solicitud SOL-0245 se publica con pago en efectivo
    And el sistema no solicita ninguna reserva al procesador de pagos
    When Carlos completa el servicio de SOL-0245 con la tarifa final ₡40 000
    Then el sistema no realiza ningún cobro
    And el saldo pendiente de Carlos Méndez Solano pasa a ₡4 800

  Scenario: FA-04 — El servicio se cancela y se libera la reserva
    Given la solicitud SOL-0250 de Andrea Chaves Rojas tiene una reserva aprobada de ₡45 000 en la tarjeta Visa terminada en 4821
    When el servicio de SOL-0250 pasa a estado "Cancelado"
    Then el sistema libera los ₡45 000 de la reserva
    And no se cobra ningún monto a la tarjeta Visa terminada en 4821
    And no se registra comisión para SOL-0250
