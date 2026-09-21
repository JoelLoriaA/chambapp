Feature: CU-02 — Registrar perfil de prestador

  Scenario: Flujo Principal — Prestador registra su perfil completo
    Given Jorge Brenes Campos es un Prestador de Servicio sin perfil registrado
    When selecciona la categoría "Reparación de urgencia"
    And indica la zona de cobertura "Cartago, Paraíso y Oreamuno"
    And indica la disponibilidad "lunes a sábado, de 6:00 a. m. a 8:00 p. m."
    And confirma el registro
    Then el perfil de Jorge Brenes Campos queda activo
    And el sistema muestra un mensaje de confirmación con la categoría "Reparación de urgencia", la zona "Cartago, Paraíso y Oreamuno" y la disponibilidad "lunes a sábado, de 6:00 a. m. a 8:00 p. m."
    And Jorge Brenes Campos aparece en el catálogo de prestadores de "Reparación de urgencia" para la zona de Cartago

  Scenario: FA-01a — Falta la categoría al confirmar el registro
    Given Jorge Brenes Campos es un Prestador de Servicio sin perfil registrado
    And indicó la zona de cobertura "Cartago, Paraíso y Oreamuno" y la disponibilidad "lunes a sábado, de 6:00 a. m. a 8:00 p. m."
    And no seleccionó ninguna categoría
    When confirma el registro
    Then el sistema no activa el perfil de Jorge Brenes Campos
    And el sistema informa que falta definir la categoría
    And Jorge Brenes Campos no aparece en el catálogo de prestadores

  Scenario: FA-01b — Falta la zona de cobertura al confirmar el registro
    Given Jorge Brenes Campos es un Prestador de Servicio sin perfil registrado
    And seleccionó la categoría "Reparación de urgencia" e indicó la disponibilidad "lunes a sábado, de 6:00 a. m. a 8:00 p. m."
    And no indicó ninguna zona de cobertura
    When confirma el registro
    Then el sistema no activa el perfil de Jorge Brenes Campos
    And el sistema informa que falta definir la zona de cobertura
    And Jorge Brenes Campos no aparece en el catálogo de prestadores

  Scenario: FA-02 — Prestador edita su disponibilidad después del registro
    Given Jorge Brenes Campos tiene un perfil activo con la categoría "Reparación de urgencia", la zona "Cartago, Paraíso y Oreamuno" y la disponibilidad "lunes a viernes, de 8:00 a. m. a 5:00 p. m."
    When cambia su disponibilidad a "lunes a domingo, de 6:00 a. m. a 10:00 p. m." y confirma el cambio
    Then el perfil muestra la disponibilidad "lunes a domingo, de 6:00 a. m. a 10:00 p. m."
    And el perfil sigue activo
    And la categoría sigue siendo "Reparación de urgencia" y la zona sigue siendo "Cartago, Paraíso y Oreamuno"

  Scenario: FA-03 — Prestador abandona el registro antes de confirmarlo
    Given Jorge Brenes Campos es un Prestador de Servicio sin perfil registrado
    And llenó el formulario con la categoría "Reparación de urgencia" y la zona "Cartago"
    When cancela el registro sin confirmarlo
    Then el sistema no crea ningún perfil para Jorge Brenes Campos
    And Jorge Brenes Campos no aparece en el catálogo de prestadores
