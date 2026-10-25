Feature: CU-06 — Calificar servicio recibido

  Background:
    Given Andrea Chaves Rojas y Daniela Quesada Umaña son Clientes con una sesión iniciada

  Scenario: Flujo Principal — Cliente califica al prestador con puntuación y comentario
    Given el servicio de SOL-0217 de Andrea Chaves Rojas con Jorge Brenes Campos está en estado "Completado"
    And Jorge Brenes Campos tiene un promedio de 4.5 con 4 calificaciones
    When Andrea elige la puntuación 5
    And redacta el comentario "Llegó puntual y resolvió la fuga en menos de una hora."
    And envía la calificación
    Then el sistema registra la calificación de 5 con ese comentario para el servicio de SOL-0217
    And en menos de 5 segundos el promedio de Jorge Brenes Campos pasa a 4.6 con 5 calificaciones
    And Andrea ve la confirmación y el promedio 4.6 en el perfil público de Jorge

  Scenario: FA-01 — Cliente envía la calificación sin puntuación
    Given el servicio de SOL-0217 de Andrea Chaves Rojas con Jorge Brenes Campos está en estado "Completado"
    And Jorge Brenes Campos tiene un promedio de 4.5 con 4 calificaciones
    When Andrea envía la calificación sin elegir una puntuación
    Then el sistema no registra la calificación
    And el sistema informa que debe elegir una puntuación de 1 a 5
    And el promedio de Jorge Brenes Campos sigue en 4.5 con 4 calificaciones

  Scenario: FA-02 — Servicio que no está en estado "Completado"
    Given el servicio de SOL-0218 de Andrea Chaves Rojas con Marco Solís Vega está en estado "En ejecución"
    When Andrea abre el servicio de SOL-0218
    Then el sistema no muestra la opción de calificar
    And el sistema informa que solo se pueden calificar servicios en estado "Completado"

  Scenario: FA-03 — Cliente califica sin comentario
    Given el servicio de SOL-0219 de Daniela Quesada Umaña con Luis Mora Solano está en estado "Completado"
    And Luis Mora Solano tiene un promedio de 4.8 con 5 calificaciones
    When Daniela elige la puntuación 3
    And envía la calificación sin redactar ningún comentario
    Then el sistema registra la calificación de 3 sin comentario para el servicio de SOL-0219
    And en menos de 5 segundos el promedio de Luis Mora Solano pasa a 4.5 con 6 calificaciones

  Scenario: FA-04 — Cliente intenta calificar un servicio que ya calificó
    Given Andrea Chaves Rojas ya calificó con 5 el servicio de SOL-0217, en estado "Completado"
    And Jorge Brenes Campos tiene un promedio de 4.6 con 5 calificaciones
    When Andrea abre nuevamente el servicio de SOL-0217
    Then el sistema informa que el servicio ya fue calificado
    And el sistema muestra la calificación registrada de 5
    And el sistema no permite registrar una segunda calificación
    And el promedio de Jorge Brenes Campos sigue en 4.6 con 5 calificaciones
