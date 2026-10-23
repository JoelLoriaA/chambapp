Feature: CU-08 — Registrar cuenta de cliente

  Scenario: Flujo Principal — Cliente registra su cuenta con datos válidos
    Given Andrea Chaves Rojas no tiene una cuenta registrada
    And no existe ninguna cuenta con el correo "andrea.chaves@correo.cr" ni con el teléfono "8000-0002"
    When indica el nombre completo "Andrea Chaves Rojas", el teléfono "8000-0002" y el correo "andrea.chaves@correo.cr"
    And define la contraseña "Chamba2026"
    And confirma el registro
    Then la cuenta de Cliente queda registrada con el nombre "Andrea Chaves Rojas", el teléfono "8000-0002" y el correo "andrea.chaves@correo.cr"
    And Andrea ve la confirmación de la creación de su cuenta
    And la contraseña "Chamba2026" no se puede leer en los datos almacenados de la cuenta

  Scenario: FA-01 — Falta el teléfono al confirmar el registro
    Given Andrea Chaves Rojas no tiene una cuenta registrada
    And indicó el nombre completo "Andrea Chaves Rojas", el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026"
    And no indicó ningún teléfono
    When confirma el registro
    Then el sistema no registra la cuenta
    And el sistema informa que falta el teléfono

  Scenario: FA-02 — La contraseña no cumple el formato requerido
    Given Andrea Chaves Rojas no tiene una cuenta registrada
    And indicó el nombre completo "Andrea Chaves Rojas", el teléfono "8000-0002" y el correo "andrea.chaves@correo.cr"
    And definió la contraseña "chamba"
    When confirma el registro
    Then el sistema no registra la cuenta
    And el sistema informa que la contraseña debe tener al menos 8 caracteres e incluir al menos una letra y un número

  Scenario: FA-03 — El correo electrónico ya pertenece a otra cuenta
    Given existe una cuenta registrada con el correo "andrea.chaves@correo.cr"
    And una persona indicó el nombre completo "Andrea Chaves Rojas", el teléfono "8000-0003", el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026"
    When confirma el registro
    Then el sistema no registra la cuenta
    And el sistema informa que el correo electrónico ya está en uso
    And el sistema ofrece la opción de iniciar sesión

  Scenario: FA-04 — Cliente cancela el registro antes de confirmarlo
    Given Andrea Chaves Rojas no tiene una cuenta registrada
    And indicó el nombre completo "Andrea Chaves Rojas" y el correo "andrea.chaves@correo.cr"
    When cancela el registro
    Then el sistema no registra ninguna cuenta
    And no existe ninguna cuenta con el correo "andrea.chaves@correo.cr"
