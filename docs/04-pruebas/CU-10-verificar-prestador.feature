Feature: CU-10 — Verificar prestador

  # Cobertura provisional: no hay fotografías (CU-02 no las pide, brecha 12). La Administradora revisa
  # los datos declarados (nombre, identificación, correo, teléfono, categorías y cantones) en lugar de
  # compararlos con la fotografía del documento de identidad.
  # Resultado sin notificación: el resultado se ve en el perfil del prestador (brecha 14).

  Background:
    Given Laura Castro Mora es Administradora de la Plataforma con una sesión iniciada

  Scenario: Flujo Principal — Administradora aprueba un perfil
    Given Mario Solís Vega registró el 14 de octubre de 2026 un perfil en la categoría "Flete" con la identificación "1-0000-0002"
    And Daniela Rojas Brenes registró el 16 de octubre de 2026 un perfil en la categoría "Limpieza de tanque séptico"
    And ambos perfiles están en estado "Pendiente de verificación"
    When Laura selecciona la opción de verificar prestadores
    Then el sistema muestra primero el perfil de Mario Solís Vega y después el de Daniela Rojas Brenes
    When Laura selecciona el perfil de Mario Solís Vega
    Then el sistema muestra el nombre "Mario Solís Vega", la identificación "1-0000-0002", el correo, el teléfono, la categoría "Flete" y los cantones de cobertura
    And el estado "Pendiente de verificación"
    When Laura aprueba el perfil
    Then el perfil de Mario Solís Vega queda en estado "Activo"
    And Mario ve el estado "Activo" al consultar su perfil
    And la lista de pendientes muestra solo el perfil de Daniela Rojas Brenes

  Scenario: FA-01 — Administradora rechaza un perfil con motivo
    Given Daniela Rojas Brenes tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Daniela Rojas Brenes
    When Laura rechaza el perfil
    And indica el motivo "El número de identificación no corresponde al nombre declarado"
    And confirma el rechazo
    Then el perfil de Daniela Rojas Brenes queda en estado "Rechazado" con el motivo "El número de identificación no corresponde al nombre declarado"
    And Daniela ve el estado "Rechazado" y ese motivo al consultar su perfil
    And Daniela no aparece en la lista de pendientes

  Scenario: FA-02 — Administradora intenta rechazar un perfil sin motivo
    Given Daniela Rojas Brenes tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Daniela Rojas Brenes
    When Laura rechaza el perfil
    And confirma el rechazo sin indicar ningún motivo
    Then el sistema no registra el rechazo
    And el sistema informa que el motivo del rechazo es obligatorio
    And el perfil de Daniela Rojas Brenes sigue en estado "Pendiente de verificación"

  Scenario: FA-02 — Administradora intenta rechazar un perfil con un motivo de solo espacios
    Given Daniela Rojas Brenes tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Daniela Rojas Brenes
    When Laura rechaza el perfil
    And confirma el rechazo con un motivo que solo tiene espacios
    Then el sistema no registra el rechazo
    And el sistema informa que el motivo del rechazo es obligatorio
    And el perfil de Daniela Rojas Brenes sigue en estado "Pendiente de verificación"

  Scenario: Administradora intenta rechazar un perfil con un motivo de más de 500 caracteres
    Given Daniela Rojas Brenes tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Daniela Rojas Brenes
    When Laura rechaza el perfil con un motivo de 501 caracteres
    Then el sistema no registra el rechazo
    And el sistema informa que el motivo no puede tener más de 500 caracteres
    And el perfil de Daniela Rojas Brenes sigue en estado "Pendiente de verificación"

  Scenario: FA-03 — No hay perfiles pendientes de verificación
    Given no existe ningún perfil en estado "Pendiente de verificación"
    When Laura selecciona la opción de verificar prestadores
    Then el sistema informa que no hay perfiles pendientes de verificación

  Scenario: FA-04 — Administradora sale del perfil sin decidir
    Given Mario Solís Vega tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Mario Solís Vega
    When Laura sale del perfil sin aprobarlo ni rechazarlo
    Then el perfil de Mario Solís Vega sigue en estado "Pendiente de verificación"
    And Mario aparece en la lista de pendientes

  Scenario: Otra Administradora ya decidió sobre el perfil
    Given Mario Solís Vega tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Mario Solís Vega
    And otra Administradora de la Plataforma aprueba ese perfil
    When Laura intenta aprobar o rechazar el perfil
    Then el sistema informa que solo se puede decidir un perfil pendiente de verificación
    And el perfil de Mario Solís Vega sigue en estado "Activo" sin cambios

  Scenario: Administradora intenta decidir sobre un perfil que no existe
    Given no existe ningún perfil con el identificador indicado
    When Laura intenta aprobar o rechazar ese perfil
    Then el sistema informa que el perfil no existe
    And nada cambia

  Scenario: Un Cliente no puede verificar prestadores
    Given Andrea Chaves Rojas es una Cliente con una sesión iniciada
    When intenta acceder a la verificación de prestadores
    Then el sistema no le permite el acceso
