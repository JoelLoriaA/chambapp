Feature: CU-04 — Contratar prestador

  Background:
    Given Andrea Chaves Rojas es una Cliente con una sesión iniciada
    And Andrea publicó la solicitud SOL-0217 de "Reparación de urgencia" en Cartago, con el rango de tarifa estimada "₡20 000 a ₡45 000"

  Scenario: Flujo Principal — Cliente compara y contrata a un prestador
    Given SOL-0217 está en estado "Pendiente"
    And respondieron Luis Mora Solano (calificación 4.8, tarifa ₡28 000), Jorge Brenes Campos (calificación 4.5, tarifa ₡30 000) y Marco Solís Vega (calificación 4.2, tarifa ₡22 000)
    And el teléfono y la ubicación exacta de Andrea y de los tres prestadores aparecen enmascarados
    When Andrea abre la solicitud SOL-0217
    Then el sistema muestra el nombre, la fotografía de perfil, la calificación promedio y la tarifa propuesta de Luis, Jorge y Marco, junto con el rango "₡20 000 a ₡45 000"
    When Andrea selecciona a Jorge Brenes Campos
    And confirma la contratación
    Then el servicio de SOL-0217 queda en estado "Confirmado" con Jorge Brenes Campos como único prestador
    And Jorge Brenes Campos recibe la notificación de la contratación
    And las respuestas de Luis Mora Solano y Marco Solís Vega quedan descartadas
    And Andrea ve el teléfono y la ubicación exacta de Jorge Brenes Campos
    And Jorge ve el teléfono y la ubicación exacta de Andrea

  Scenario: FA-01 — Cliente no confirma la contratación
    Given SOL-0217 está en estado "Pendiente" con las respuestas de Luis Mora Solano, Jorge Brenes Campos y Marco Solís Vega
    And Andrea seleccionó a Jorge Brenes Campos y ve el resumen de la contratación
    When Andrea vuelve a la lista en lugar de confirmar
    Then la solicitud SOL-0217 sigue en estado "Pendiente"
    And la lista conserva a los tres prestadores
    And ningún prestador recibe notificación

  Scenario: FA-02 — Ningún prestador ha respondido a la solicitud
    Given Andrea publicó la solicitud SOL-0220 de "Flete" en Turrialba, en estado "Pendiente"
    And ningún prestador ha respondido a SOL-0220
    When Andrea abre la solicitud SOL-0220
    Then el sistema informa que aún no hay prestadores que hayan respondido
    And la solicitud SOL-0220 sigue en estado "Pendiente"

  # Cobertura provisional: "ya no está disponible" equivale a que la respuesta del prestador ya no está pendiente
  # o no pertenece a la solicitud. La comprobación del horario de disponibilidad se difiere a CU-14 (brecha 5).
  Scenario: FA-03 — El prestador seleccionado ya no está disponible
    Given SOL-0217 está en estado "Pendiente" con las respuestas de Luis Mora Solano, Jorge Brenes Campos y Marco Solís Vega
    And Jorge Brenes Campos cambió su disponibilidad a no disponible después de responder
    When Andrea selecciona a Jorge Brenes Campos
    And confirma la contratación
    Then el sistema informa que Jorge Brenes Campos ya no está disponible
    And el servicio no se confirma y la solicitud SOL-0217 sigue en estado "Pendiente"
    And la lista muestra a Luis Mora Solano y Marco Solís Vega

  Scenario: FA-04 — Cliente intenta contratar a un segundo prestador
    Given el servicio de SOL-0217 está en estado "Confirmado" con Jorge Brenes Campos
    When Andrea intenta contratar a Luis Mora Solano para la misma solicitud SOL-0217
    Then el sistema impide la contratación
    And el sistema informa que la solicitud ya tiene un prestador contratado
    And el servicio de SOL-0217 sigue en estado "Confirmado" con Jorge Brenes Campos
    And Luis Mora Solano no recibe ninguna notificación
