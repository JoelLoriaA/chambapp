Feature: CU-09 — Iniciar sesión

  Scenario: Flujo Principal — Cliente inicia sesión con datos correctos
    Given Andrea Chaves Rojas tiene una cuenta de Cliente con el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026"
    And la cuenta tiene 2 intentos fallidos consecutivos registrados
    When indica el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026"
    And confirma el inicio de sesión
    Then la sesión queda iniciada y asociada a la cuenta de Andrea Chaves Rojas
    And Andrea ve la opción de publicar una solicitud de servicio
    And Andrea no tiene acceso a la verificación de prestadores ni a la gestión de categorías
    And la cuenta tiene 0 intentos fallidos consecutivos registrados

  Scenario: FA-01 — Contraseña incorrecta
    Given Andrea Chaves Rojas tiene una cuenta de Cliente con el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026"
    And la cuenta tiene 0 intentos fallidos consecutivos registrados
    When indica el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2025"
    And confirma el inicio de sesión
    Then el sistema no inicia la sesión
    And el sistema informa que el correo electrónico o la contraseña son incorrectos
    And el mensaje no indica cuál de los dos datos es incorrecto
    And la cuenta tiene 1 intento fallido consecutivo registrado

  Scenario: FA-01 — Correo electrónico sin cuenta registrada
    Given no existe ninguna cuenta con el correo "andrea.chaves@gmail.com"
    When una persona indica el correo "andrea.chaves@gmail.com" y la contraseña "Chamba2026"
    And confirma el inicio de sesión
    Then el sistema no inicia la sesión
    And el sistema muestra el mismo mensaje que cuando la contraseña es incorrecta

  Scenario: FA-02 — La cuenta se bloquea en el quinto intento fallido consecutivo
    Given Andrea Chaves Rojas tiene una cuenta de Cliente con el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026"
    And la cuenta tiene 4 intentos fallidos consecutivos registrados
    And son las 9:00 a. m.
    When indica el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2025"
    And confirma el inicio de sesión
    Then el sistema no inicia la sesión
    And la cuenta queda bloqueada hasta las 9:15 a. m.
    And el sistema informa que la cuenta está bloqueada y que faltan 15 minutos para el desbloqueo

  Scenario: FA-03 — Intento de inicio de sesión con la cuenta bloqueada
    Given la cuenta de Andrea Chaves Rojas está bloqueada hasta las 9:15 a. m.
    And son las 9:05 a. m.
    When indica el correo "andrea.chaves@correo.cr" y la contraseña correcta "Chamba2026"
    And confirma el inicio de sesión
    Then el sistema no inicia la sesión
    And el sistema informa que faltan 10 minutos para el desbloqueo

  Scenario: FA-03 — Inicio de sesión después de terminado el bloqueo
    Given la cuenta de Andrea Chaves Rojas estuvo bloqueada hasta las 9:15 a. m.
    And son las 9:16 a. m.
    When indica el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2026"
    And confirma el inicio de sesión
    Then la sesión queda iniciada y asociada a la cuenta de Andrea Chaves Rojas

  Scenario: FA-03 — El contador de intentos fallidos se reinicia al expirar el bloqueo
    Given la cuenta de Andrea Chaves Rojas estuvo bloqueada hasta las 9:15 a. m.
    And son las 9:16 a. m.
    When indica el correo "andrea.chaves@correo.cr" y la contraseña "Chamba2025"
    And confirma el inicio de sesión
    Then el sistema no inicia la sesión
    And la cuenta tiene 1 intento fallido consecutivo registrado

  Scenario: FA-04 — Prestador con perfil pendiente de verificación inicia sesión
    Given Mario Solís Vega tiene un perfil de Prestador de Servicio en estado "Pendiente de verificación" con el correo "mario.solis@correo.cr" y la contraseña "Fletes2026"
    And existe la solicitud SOL-0231 en estado "Pendiente" en la categoría y la zona de Mario
    When indica el correo "mario.solis@correo.cr" y la contraseña "Fletes2026"
    And confirma el inicio de sesión
    Then la sesión queda iniciada y asociada a la cuenta de Mario Solís Vega
    And Mario ve que su perfil está en estado "Pendiente de verificación"
    And Mario no ve la solicitud SOL-0231

  Scenario: FA-04 — Prestador con perfil rechazado inicia sesión
    Given Daniela Rojas Brenes tiene un perfil de Prestador de Servicio en estado "Rechazado" con el motivo "La fotografía del documento de identidad no es legible"
    When inicia sesión con el correo "daniela.rojas@correo.cr" y la contraseña "Septicos2026"
    Then la sesión queda iniciada
    And Daniela ve que su perfil está en estado "Rechazado" con el motivo "La fotografía del documento de identidad no es legible"
    And Daniela no ve solicitudes disponibles
