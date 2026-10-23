Feature: CU-10 — Verificar prestador

  Background:
    Given Laura Castro Mora es Administradora de la Plataforma con una sesión iniciada

  Scenario: Flujo Principal — Administradora aprueba un perfil con datos coincidentes
    Given Mario Solís Vega registró el 14 de octubre de 2026 un perfil en la categoría "Flete" con la identificación "1-0000-0002"
    And Daniela Rojas Brenes registró el 16 de octubre de 2026 un perfil en la categoría "Limpieza de tanque séptico"
    And ambos perfiles están en estado "Pendiente de verificación"
    When Laura selecciona la opción de verificar prestadores
    Then el sistema muestra primero el perfil de Mario Solís Vega y después el de Daniela Rojas Brenes
    When Laura selecciona el perfil de Mario Solís Vega
    Then el sistema muestra el nombre "Mario Solís Vega", la identificación "1-0000-0002", la fotografía del documento de identidad y la fotografía de perfil
    When Laura aprueba el perfil
    Then el perfil de Mario Solís Vega queda en estado "Activo"
    And Mario recibe la notificación de que su perfil fue aprobado
    And la lista de pendientes muestra solo el perfil de Daniela Rojas Brenes

  Scenario: FA-01 — Administradora rechaza un perfil con motivo
    Given Daniela Rojas Brenes tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Daniela Rojas Brenes
    When Laura rechaza el perfil
    And indica el motivo "La fotografía del documento de identidad no es legible"
    And confirma el rechazo
    Then el perfil de Daniela Rojas Brenes queda en estado "Rechazado" con el motivo "La fotografía del documento de identidad no es legible"
    And Daniela recibe la notificación del rechazo con el motivo "La fotografía del documento de identidad no es legible"
    And Daniela no aparece en la lista de pendientes

  Scenario: FA-02 — Administradora intenta rechazar un perfil sin motivo
    Given Daniela Rojas Brenes tiene un perfil en estado "Pendiente de verificación"
    And Laura tiene abierto el perfil de Daniela Rojas Brenes
    When Laura rechaza el perfil
    And confirma el rechazo sin indicar ningún motivo
    Then el sistema no registra el rechazo
    And el sistema informa que el motivo del rechazo es obligatorio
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

  Scenario: Un Cliente no puede verificar prestadores
    Given Andrea Chaves Rojas es una Cliente con una sesión iniciada
    When intenta acceder a la verificación de prestadores
    Then el sistema no le permite el acceso
