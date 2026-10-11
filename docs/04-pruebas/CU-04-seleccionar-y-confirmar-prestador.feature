Feature: CU-04 — Seleccionar y confirmar prestador

  Scenario: Flujo Principal — Cliente selecciona y confirma a un prestador
    Given Andrea Chaves Rojas publicó la solicitud SOL-0217 de "Reparación de urgencia" en Cartago, en estado "Pendiente"
    And respondieron Luis Mora Solano (calificación 4.8, tarifa ₡28 000), Jorge Brenes Campos (calificación 4.5, tarifa ₡25 000) y Marco Solís Vega (calificación 4.2, tarifa ₡22 000)
    And el teléfono y la ubicación exacta de Andrea y de los tres prestadores aparecen enmascarados
    When Andrea selecciona a Jorge Brenes Campos
    And confirma la selección
    Then el servicio SRV-0217 queda en estado "Confirmado" con Jorge Brenes Campos como único prestador
    And Jorge Brenes Campos recibe la notificación de confirmación
    And las respuestas de Luis Mora Solano y Marco Solís Vega quedan descartadas
    And Andrea ve el teléfono y la ubicación exacta de Jorge Brenes Campos
    And Jorge ve el teléfono y la ubicación exacta de Andrea

  Scenario: FA-01 — Cliente no confirma la selección
    Given Andrea Chaves Rojas tiene la solicitud SOL-0217 en estado "Pendiente" con las respuestas de Luis Mora Solano, Jorge Brenes Campos y Marco Solís Vega
    And Andrea seleccionó a Jorge Brenes Campos y ve el resumen de la selección
    When Andrea vuelve en lugar de confirmar
    Then la solicitud SOL-0217 sigue en estado "Pendiente"
    And la lista conserva a los tres prestadores
    And ningún prestador recibe notificación

  Scenario: FA-02 — Ningún prestador ha respondido a la solicitud
    Given Andrea Chaves Rojas publicó la solicitud SOL-0220 de "Flete" en Turrialba, en estado "Pendiente"
    And ningún prestador ha respondido a SOL-0220
    When Andrea abre la solicitud SOL-0220
    Then el sistema informa que aún no hay prestadores que hayan respondido
    And la solicitud SOL-0220 sigue en estado "Pendiente"

  Scenario: FA-03 — El prestador seleccionado ya no está disponible
    Given Andrea Chaves Rojas tiene la solicitud SOL-0217 en estado "Pendiente" con las respuestas de Luis Mora Solano, Jorge Brenes Campos y Marco Solís Vega
    And Jorge Brenes Campos cambió su disponibilidad a no disponible después de responder
    When Andrea selecciona a Jorge Brenes Campos
    And confirma la selección
    Then el sistema informa que Jorge Brenes Campos ya no está disponible
    And el servicio no se confirma y la solicitud SOL-0217 sigue en estado "Pendiente"
    And la lista muestra a Luis Mora Solano y Marco Solís Vega

  Scenario: FA-04 — Cliente intenta confirmar un segundo prestador
    Given el servicio SRV-0217 de Andrea Chaves Rojas está en estado "Confirmado" con Jorge Brenes Campos
    When Andrea intenta confirmar a Luis Mora Solano para la misma solicitud SOL-0217
    Then el sistema impide la confirmación
    And el sistema informa que la solicitud ya tiene un prestador confirmado
    And el servicio SRV-0217 sigue en estado "Confirmado" con Jorge Brenes Campos
    And Luis Mora Solano no recibe ninguna notificación
