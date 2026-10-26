Feature: CU-14 — Editar disponibilidad

  Background:
    Given Jorge Brenes Campos es Prestador de Servicio con una sesión iniciada
    And el perfil de Jorge está en estado "Activo" en la categoría "Reparación de urgencia" con zona de cobertura "Cartago, Paraíso y Oreamuno"
    And la disponibilidad de Jorge es "lunes a sábado, de 7:00 a. m. a 6:00 p. m."

  Scenario: Flujo Principal — El prestador cambia su disponibilidad
    When Jorge selecciona la opción de editar su disponibilidad
    Then el sistema muestra la disponibilidad "lunes a sábado, de 7:00 a. m. a 6:00 p. m."
    When Jorge indica "lunes a domingo, de 6:00 a. m. a 10:00 p. m."
    And confirma el cambio
    Then el perfil de Jorge muestra la disponibilidad "lunes a domingo, de 6:00 a. m. a 10:00 p. m."
    And el perfil de Jorge sigue en estado "Activo" con la categoría "Reparación de urgencia" y la zona "Cartago, Paraíso y Oreamuno"

  Scenario: FA-01 — Un prestador con perfil pendiente intenta editar su disponibilidad
    Given Daniela Rojas Brenes es Prestadora de Servicio con una sesión iniciada
    And el perfil de Daniela está en estado "Pendiente de verificación"
    When Daniela selecciona la opción de editar su disponibilidad
    Then el sistema no permite la edición
    And el sistema informa que la disponibilidad solo se puede modificar con el perfil activo

  Scenario: FA-02 — La hora de fin es anterior a la hora de inicio
    When Jorge selecciona la opción de editar su disponibilidad
    And indica "lunes a viernes, de 6:00 p. m. a 7:00 a. m."
    And confirma el cambio
    Then el sistema no guarda el cambio
    And el sistema indica que la hora de fin debe ser posterior a la hora de inicio
    And la disponibilidad de Jorge sigue siendo "lunes a sábado, de 7:00 a. m. a 6:00 p. m."

  Scenario: FA-02 — No se indica ningún día
    When Jorge selecciona la opción de editar su disponibilidad
    And quita todos los días
    And confirma el cambio
    Then el sistema no guarda el cambio
    And el sistema indica que debe elegir al menos un día

  Scenario: FA-03 — El prestador sale sin confirmar
    When Jorge selecciona la opción de editar su disponibilidad
    And indica "lunes a domingo, de 6:00 a. m. a 10:00 p. m."
    And sale de la edición sin confirmar
    Then la disponibilidad de Jorge sigue siendo "lunes a sábado, de 7:00 a. m. a 6:00 p. m."
